import json
import shutil
from pathlib import Path

import nbtlib
from nbtlib import Byte, Compound, Double, File, Float, Int, List, String

ROOT = Path('src/main/resources/data/wudao/structure')
BACKUP = Path('vibe_images/structure_backup')
DATA_VERSION = 3955

STONE = 'minecraft:stone_bricks'
PLANKS = 'minecraft:dark_oak_planks'
SPRUCE = 'minecraft:spruce_planks'
LOG = 'minecraft:dark_oak_log'
WALL = 'minecraft:white_terracotta'
TRIM = 'minecraft:red_terracotta'
GLASS = 'minecraft:cyan_stained_glass'
LANTERN = 'minecraft:lantern'
BOOKSHELF = 'minecraft:bookshelf'
CHEST = 'minecraft:chest'
DIRT = 'minecraft:coarse_dirt'
FENCE = 'minecraft:dark_oak_fence'
OAK_FENCE = 'minecraft:oak_fence'
CAMPFIRE = 'minecraft:campfire'
WOOL_WHITE = 'minecraft:white_wool'
WOOL_BROWN = 'minecraft:brown_wool'
WOOL_RED = 'minecraft:red_wool'
BARREL = 'minecraft:barrel'
IRON_BARS = 'minecraft:iron_bars'


class Structure:
    def __init__(self, width, height, depth):
        self.width = width
        self.height = height
        self.depth = depth
        self.cells = {}
        self.palette = []
        self.palette_index = {}
        self.entities = []
        self.air = self.palette_id('minecraft:air')

    def palette_id(self, name, props=None):
        props = props or {}
        key = (name, tuple(sorted(props.items())))
        if key not in self.palette_index:
            entry = {'Name': String(name)}
            if props:
                entry['Properties'] = Compound({k: String(v) for k, v in props.items()})
            self.palette_index[key] = len(self.palette)
            self.palette.append(Compound(entry))
        return self.palette_index[key]

    def set(self, x, y, z, name, props=None, nbt=None):
        if not (0 <= x < self.width and 0 <= y < self.height and 0 <= z < self.depth):
            return
        self.cells[(x, y, z)] = (self.palette_id(name, props), nbt)

    def fill(self, x1, y1, z1, x2, y2, z2, name, props=None):
        for y in range(min(y1, y2), max(y1, y2) + 1):
            for z in range(min(z1, z2), max(z1, z2) + 1):
                for x in range(min(x1, x2), max(x1, x2) + 1):
                    self.set(x, y, z, name, props)

    def clear(self, x1, y1, z1, x2, y2, z2):
        self.fill(x1, y1, z1, x2, y2, z2, 'minecraft:air')

    def box(self, x1, y1, z1, x2, y2, z2, name, props=None):
        self.fill(x1, y1, z1, x2, y1, z2, name, props)
        self.fill(x1, y2, z1, x2, y2, z2, name, props)
        self.fill(x1, y1, z1, x1, y2, z2, name, props)
        self.fill(x2, y1, z1, x2, y2, z2, name, props)
        self.fill(x1, y1, z1, x2, y2, z1, name, props)
        self.fill(x1, y1, z2, x2, y2, z2, name, props)

    def door(self, x, y, z, width=3, height=3):
        self.clear(x - width // 2, y, z, x + width // 2, y + height - 1, z)

    def entity(self, entity_id, x, y, z, rotation=180.0, extra=None):
        nbt = {
            'id': String(entity_id),
            'Pos': List[Double]([Double(x), Double(y), Double(z)]),
            'Rotation': List[Float]([Float(rotation), Float(0.0)]),
            'PersistenceRequired': Byte(1),
        }
        if extra:
            nbt.update(extra)
        self.entities.append(Compound({
            'pos': List[Double]([Double(x), Double(y), Double(z)]),
            'blockPos': List[Int]([Int(int(x)), Int(int(y)), Int(int(z))]),
            'nbt': Compound(nbt),
        }))

    def trainer(self, x, y, z, name, realm=24, rotation=180.0):
        self.entity('wudao:trainer', x, y, z, rotation, {
            'WudaoNpcRealm': Int(realm),
            'WudaoNpcName': String(name),
        })

    def dummy(self, x, y, z, variant, rotation=0.0):
        self.entity('wudao:training_dummy', x, y, z, rotation, {
            'WudaoTrainingVariant': Int(variant),
            'WudaoStructureDummy': Byte(1),
            'NoAI': Byte(1),
            'NoGravity': Byte(1),
        })

    def bandit(self, x, y, z, name, realm=10, rotation=0.0):
        self.entity('wudao:bandit', x, y, z, rotation, {
            'WudaoNpcRealm': Int(realm),
            'WudaoNpcName': String(name),
        })

    def chest(self, x, y, z, loot_table):
        self.set(x, y, z, CHEST, nbt=Compound({
            'id': String('minecraft:chest'),
            'LootTable': String(loot_table),
        }))

    def save(self, path):
        for y in range(self.height):
            for z in range(self.depth):
                for x in range(self.width):
                    self.cells.setdefault((x, y, z), (self.air, None))
        blocks = []
        for (x, y, z) in sorted(self.cells):
            state, nbt = self.cells[(x, y, z)]
            block = {
                'pos': List[Int]([Int(x), Int(y), Int(z)]),
                'state': Int(state),
            }
            if nbt is not None:
                block['nbt'] = nbt
            blocks.append(Compound(block))
        data = {
            'DataVersion': Int(DATA_VERSION),
            'size': List[Int]([Int(self.width), Int(self.height), Int(self.depth)]),
            'palette': List[Compound](self.palette),
            'blocks': List[Compound](blocks),
            'entities': List[Compound](self.entities),
        }
        path.parent.mkdir(parents=True, exist_ok=True)
        File(data).save(path, gzipped=True)


def stairs(facing):
    return {'facing': facing, 'half': 'bottom', 'shape': 'straight', 'waterlogged': 'false'}


def slab(top=False):
    return {'type': 'top' if top else 'bottom', 'waterlogged': 'false'}


def hut(s, x1, z1, x2, z2, wall, roof, door_x):
    s.fill(x1, 1, z1, x2, 1, z2, PLANKS)
    s.fill(x1, 2, z1, x2, 4, z2, wall)
    s.clear(x1 + 1, 2, z1 + 1, x2 - 1, 4, z2 - 1)
    s.clear(door_x, 2, z2, door_x + 1, 3, z2)
    s.fill(x1, 5, z1, x2, 5, z2, roof)
    for x, z in ((x1, z1), (x2, z1), (x1, z2), (x2, z2)):
        s.set(x, 2, z, LOG)
        s.set(x, 3, z, LOG)
        s.set(x, 4, z, LOG)


def wuguan_small():
    s = Structure(27, 13, 24)
    s.fill(0, 0, 0, 26, 0, 23, STONE)
    s.fill(1, 1, 1, 25, 1, 22, PLANKS)
    s.fill(12, 1, 1, 14, 1, 7, STONE)
    s.fill(5, 1, 3, 21, 1, 6, DIRT)
    # courtyard wall with front gate
    for x in range(1, 26):
        if 12 <= x <= 14:
            continue
        s.fill(x, 1, 1, x, 2, 1, STONE)
        s.fill(x, 3, 1, x, 3, 1, FENCE)
    for z in range(2, 23):
        s.fill(1, 1, z, 1, 2, z, STONE)
        s.fill(25, 1, z, 25, 2, z, STONE)
        if 2 <= z < 23:
            s.set(1, 3, z, FENCE)
            s.set(25, 3, z, FENCE)
    # training posts
    for x in (7, 13, 19):
        s.set(x, 2, 6, LOG)
        s.set(x, 3, 6, LOG)
        s.set(x, 4, 6, LOG)
    # main hall
    x1, x2, z1, z2 = 4, 22, 8, 22
    s.fill(x1, 1, z1, x2, 1, z2, PLANKS)
    s.fill(x1, 2, z1, x2, 7, z1, WALL)
    s.fill(x1, 2, z2, x2, 7, z2, WALL)
    s.fill(x1, 2, z1, x1, 7, z2, WALL)
    s.fill(x2, 2, z1, x2, 7, z2, WALL)
    s.clear(12, 2, z1, 14, 4, z1)
    # door frame and windows
    s.fill(11, 2, z1, 11, 4, z1, LOG)
    s.fill(15, 2, z1, 15, 4, z1, LOG)
    for z in (11, 14, 17, 20):
        s.set(x1, 4, z, GLASS)
        s.set(x1, 5, z, GLASS)
        s.set(x2, 4, z, GLASS)
        s.set(x2, 5, z, GLASS)
    for x in (7, 9, 17, 19):
        s.set(x, 4, z1, GLASS)
        s.set(x, 5, z1, GLASS)
    for x, z in ((x1, z1), (x2, z1), (x1, z2), (x2, z2), (5, 14), (21, 14)):
        s.fill(x, 2, z, x, 8, z, LOG)
    s.fill(x1, 2, 14, x2, 2, 14, TRIM)
    s.fill(x1, 7, 14, x2, 7, 14, TRIM)
    # roof
    s.fill(3, 8, 7, 23, 8, 23, PLANKS)
    for x in range(3, 24):
        s.set(x, 8, 7, 'minecraft:dark_oak_stairs', stairs('south'))
        s.set(x, 8, 23, 'minecraft:dark_oak_stairs', stairs('north'))
    for z in range(7, 24):
        s.set(3, 8, z, 'minecraft:dark_oak_stairs', stairs('east'))
        s.set(23, 8, z, 'minecraft:dark_oak_stairs', stairs('west'))
    s.fill(3, 9, 8, 23, 9, 22, 'minecraft:dark_oak_slab', slab(True))
    s.fill(4, 10, 10, 22, 10, 20, 'minecraft:dark_oak_slab', slab(True))
    s.fill(5, 11, 12, 21, 11, 18, TRIM)
    # interior furniture
    s.fill(18, 2, 20, 20, 3, 21, BOOKSHELF)
    s.fill(8, 2, 20, 10, 3, 21, BOOKSHELF)
    s.chest(6, 2, 19, 'wudao:chests/wuguan_small')
    s.fill(6, 2, 14, 6, 3, 14, IRON_BARS)
    for x, z in ((4, 8), (22, 8), (7, 7), (19, 7)):
        s.set(x, 3, z, LANTERN)
    # courtyard lanterns and decorations
    for x, z in ((3, 3), (23, 3), (3, 7), (23, 7)):
        s.set(x, 2, z, LOG)
        s.set(x, 3, z, LANTERN)
    s.fill(10, 1, 2, 16, 1, 2, WOOL_RED)
    # entities
    s.trainer(13.5, 2.0, 17.5, '李长风', 24)
    s.dummy(7.5, 2.0, 5.5, 0, 0.0)
    s.dummy(13.5, 2.0, 5.5, 1, 0.0)
    s.dummy(19.5, 2.0, 5.5, 2, 0.0)
    return s


def wuguan_large():
    s = Structure(43, 18, 38)
    s.fill(0, 0, 0, 42, 0, 37, STONE)
    s.fill(1, 1, 1, 41, 1, 36, PLANKS)
    s.fill(20, 1, 1, 23, 1, 8, STONE)
    s.fill(6, 1, 3, 36, 1, 18, DIRT)
    # outer compound wall
    for x in range(1, 42):
        if 20 <= x <= 22:
            continue
        s.fill(x, 1, 1, x, 3, 1, STONE)
        s.set(x, 4, 1, FENCE)
    for z in range(2, 37):
        s.fill(1, 1, z, 1, 3, z, STONE)
        s.fill(41, 1, z, 41, 3, z, STONE)
        s.set(1, 4, z, FENCE)
        s.set(41, 4, z, FENCE)
    for z in range(2, 37):
        if z not in (2, 3, 4, 33, 34, 35):
            continue
        for x in (1, 41):
            s.fill(x, 1, z, x, 7, z, LOG)
            s.set(x, 8, z, LANTERN)
    # courtyard training rows
    for x in (7, 13, 19, 25, 31, 37):
        s.fill(x, 1, 5, x, 1, 12, DIRT)
        for z in (5, 9, 13):
            s.set(x, 2, z, LOG)
            s.set(x, 3, z, LANTERN if z == 9 else FENCE)
    s.fill(19, 1, 2, 24, 1, 2, WOOL_RED)
    # side wings
    for (x1, x2, z1, z2) in ((2, 12, 3, 18), (30, 40, 3, 18)):
        s.fill(x1, 1, z1, x2, 1, z2, SPRUCE)
        s.fill(x1, 2, z1, x2, 6, z1, WALL)
        s.fill(x1, 2, z2, x2, 6, z2, WALL)
        s.fill(x1, 2, z1, x1, 6, z2, WALL)
        s.fill(x2, 2, z1, x2, 6, z2, WALL)
        s.clear((x1 + x2) // 2 - 1, 2, z2, (x1 + x2) // 2 + 1, 4, z2)
        for x in (x1 + 2, x1 + 5, x1 + 8):
            s.set(x, 4, z1, GLASS)
            s.set(x, 4, z2, GLASS)
        s.fill(x1, 7, z1, x2, 7, z2, PLANKS)
        s.fill(x1, 8, z1 + 1, x2, 8, z2 - 1, 'minecraft:dark_oak_slab', slab(True))
        for x in (x1, x2):
            s.fill(x, 2, z1, x, 7, z1, LOG)
            s.fill(x, 2, z2, x, 7, z2, LOG)
    # main hall
    x1, x2, z1, z2 = 8, 34, 19, 35
    s.fill(x1, 1, z1, x2, 1, z2, SPRUCE)
    s.fill(x1, 2, z1, x2, 8, z1, WALL)
    s.fill(x1, 2, z2, x2, 8, z2, WALL)
    s.fill(x1, 2, z1, x1, 8, z2, WALL)
    s.fill(x2, 2, z1, x2, 8, z2, WALL)
    s.clear(19, 2, z1, 23, 5, z1)
    for x in (18, 24):
        s.fill(x, 2, z1, x, 6, z1, LOG)
    for z in (22, 26, 30, 34):
        s.set(x1, 4, z, GLASS)
        s.set(x1, 5, z, GLASS)
        s.set(x2, 4, z, GLASS)
        s.set(x2, 5, z, GLASS)
    for x in (12, 16, 26, 30):
        s.set(x, 4, z1, GLASS)
        s.set(x, 5, z1, GLASS)
    for x, z in ((x1, z1), (x2, z1), (x1, z2), (x2, z2), (14, 27), (28, 27)):
        s.fill(x, 2, z, x, 9, z, LOG)
    s.fill(x1, 2, 27, x2, 2, 27, TRIM)
    s.fill(x1, 8, 27, x2, 8, 27, TRIM)
    # central dais and inner rooms
    s.fill(18, 2, 30, 24, 2, 33, STONE)
    s.fill(19, 3, 31, 23, 3, 32, TRIM)
    s.fill(14, 2, 20, 14, 7, 26, WALL)
    s.fill(28, 2, 20, 28, 7, 26, WALL)
    s.clear(14, 2, 22, 14, 4, 24)
    s.clear(28, 2, 22, 28, 4, 24)
    s.fill(19, 2, 35, 23, 4, 35, BOOKSHELF)
    s.chest(10, 2, 33, 'wudao:chests/wuguan_large')
    s.chest(32, 2, 33, 'wudao:chests/wuguan_large')
    # hall roof
    s.fill(x1 - 2, 9, z1 - 2, x2 + 2, 9, z2 + 1, PLANKS)
    for x in range(x1 - 2, x2 + 3):
        s.set(x, 9, z1 - 2, 'minecraft:dark_oak_stairs', stairs('south'))
        s.set(x, 9, z2 + 1, 'minecraft:dark_oak_stairs', stairs('north'))
    for z in range(z1 - 2, z2 + 2):
        s.set(x1 - 2, 9, z, 'minecraft:dark_oak_stairs', stairs('east'))
        s.set(x2 + 2, 9, z, 'minecraft:dark_oak_stairs', stairs('west'))
    s.fill(x1 - 1, 10, z1 - 1, x2 + 1, 10, z2, 'minecraft:dark_oak_slab', slab(True))
    s.fill(x1 + 2, 11, z1 + 2, x2 - 2, 11, z2 - 2, 'minecraft:dark_oak_slab', slab(True))
    s.fill(x1 + 4, 12, z1 + 5, x2 - 4, 12, z2 - 5, TRIM)
    # decorations
    for x, z in ((4, 20), (38, 20), (4, 33), (38, 33)):
        s.set(x, 2, z, LANTERN)
    for x in (19, 23):
        s.fill(x, 1, 1, x, 5, 1, LOG)
        s.set(x, 6, 1, LANTERN)
    # entities
    s.trainer(16.5, 2.0, 28.5, '李长风', 24)
    s.trainer(27.5, 2.0, 28.5, '陈定山', 31)
    s.dummy(8.5, 2.0, 8.5, 0)
    s.dummy(13.5, 2.0, 8.5, 1)
    s.dummy(19.5, 2.0, 8.5, 2)
    s.dummy(30.5, 2.0, 8.5, 0)
    s.dummy(36.5, 2.0, 8.5, 1)
    s.dummy(16.5, 2.0, 23.5, 2)
    s.dummy(27.5, 2.0, 23.5, 0)
    return s


def shanzhai_small():
    s = Structure(27, 12, 24)
    s.fill(0, 0, 0, 26, 0, 23, DIRT)
    s.fill(1, 1, 1, 25, 1, 22, DIRT)
    # palisade
    for x in range(1, 26):
        if 12 <= x <= 14:
            continue
        s.fill(x, 1, 1, x, 4, 1, LOG if x % 3 == 0 else FENCE)
    for z in range(2, 23):
        s.fill(1, 1, z, 1, 4, z, LOG if z % 3 == 0 else FENCE)
        s.fill(25, 1, z, 25, 4, z, LOG if z % 3 == 0 else FENCE)
    for x in range(1, 26):
        s.fill(x, 1, 22, x, 4, 22, LOG if x % 4 == 0 else FENCE)
    # gate towers
    for x in (1, 25):
        s.fill(x, 5, 1, x, 7, 1, LOG)
        s.set(x, 8, 1, WOOL_RED)
    # tents / huts
    hut(s, 4, 5, 11, 11, SPRUCE, WOOL_WHITE, 7)
    hut(s, 16, 5, 22, 11, PLANKS, WOOL_BROWN, 18)
    hut(s, 5, 15, 10, 20, PLANKS, WOOL_RED, 7)
    # fences / camp
    for x in (4, 6, 8, 10, 16, 18, 20, 22):
        s.set(x, 2, 3, OAK_FENCE)
    s.fill(12, 1, 13, 15, 1, 16, DIRT)
    s.set(13, 2, 14, CAMPFIRE)
    s.chest(8, 2, 18, 'wudao:chests/shanzhai_small')
    s.set(6, 2, 18, BARREL)
    s.set(10, 2, 18, BARREL)
    s.fill(3, 2, 13, 3, 3, 13, IRON_BARS)
    # entities
    s.bandit(6.5, 2.0, 7.5, '赵虎', 8)
    s.bandit(10.5, 2.0, 9.5, '钱豹', 10)
    s.bandit(18.5, 2.0, 7.5, '孙狼', 12)
    s.bandit(21.5, 2.0, 9.5, '李鹰', 14)
    s.bandit(8.5, 2.0, 17.5, '周熊', 16)
    return s


def shanzhai_large():
    s = Structure(43, 15, 38)
    s.fill(0, 0, 0, 42, 0, 37, DIRT)
    s.fill(1, 1, 1, 41, 1, 36, DIRT)
    # outer palisade
    for x in range(1, 42):
        if 20 <= x <= 22:
            continue
        s.fill(x, 1, 1, x, 5, 1, LOG if x % 4 == 0 else FENCE)
    for z in range(2, 37):
        s.fill(1, 1, z, 1, 5, z, LOG if z % 4 == 0 else FENCE)
        s.fill(41, 1, z, 41, 5, z, LOG if z % 4 == 0 else FENCE)
    for x in range(1, 42):
        s.fill(x, 1, 36, x, 5, 36, LOG if x % 4 == 0 else FENCE)
    # corner watch towers
    for x, z in ((1, 1), (41, 1), (1, 36), (41, 36)):
        s.fill(x - 1, 1, z - 1, x + 1, 4, z + 1, LOG)
        s.fill(x - 1, 5, z - 1, x + 1, 5, z + 1, PLANKS)
        s.fill(x - 1, 6, z - 1, x + 1, 6, z + 1, FENCE)
        s.set(x, 7, z, LANTERN)
    # main camp huts
    hut(s, 5, 7, 15, 16, SPRUCE, WOOL_WHITE, 9)
    hut(s, 27, 7, 37, 16, PLANKS, WOOL_BROWN, 31)
    hut(s, 5, 21, 15, 31, PLANKS, WOOL_RED, 9)
    hut(s, 27, 21, 37, 31, SPRUCE, WOOL_WHITE, 31)
    # central fire and loot
    s.fill(17, 1, 17, 26, 1, 21, DIRT)
    s.set(20, 2, 18, CAMPFIRE)
    s.set(22, 2, 18, CAMPFIRE)
    s.chest(18, 2, 23, 'wudao:chests/shanzhai_large')
    s.chest(24, 2, 23, 'wudao:chests/shanzhai_large')
    s.chest(10, 2, 28, 'wudao:chests/shanzhai_large')
    s.chest(32, 2, 28, 'wudao:chests/shanzhai_large')
    for x, z in ((8, 20), (16, 20), (26, 20), (34, 20)):
        s.set(x, 2, z, BARREL)
        s.set(x, 3, z, LANTERN)
    for x in (16, 18, 22, 24):
        s.set(x, 2, 4, OAK_FENCE)
    # entities
    s.bandit(7.5, 2.0, 9.5, '赵虎', 8)
    s.bandit(13.5, 2.0, 13.5, '钱豹', 10)
    s.bandit(18.5, 2.0, 8.5, '孙狼', 12)
    s.bandit(25.5, 2.0, 10.5, '李鹰', 14)
    s.bandit(30.5, 2.0, 13.5, '周熊', 16)
    s.bandit(34.5, 2.0, 9.5, '吴虎', 18)
    s.bandit(8.5, 2.0, 25.5, '郑狼', 20)
    s.bandit(34.5, 2.0, 25.5, '王豹', 20)
    return s


def main():
    BACKUP.mkdir(parents=True, exist_ok=True)
    for name in ('wuguan', 'shanzhai'):
        old = ROOT / f'{name}.nbt'
        if old.exists():
            shutil.copy2(old, BACKUP / f'{name}_old.nbt')
    wuguan_small().save(ROOT / 'wuguan.nbt')
    wuguan_large().save(ROOT / 'wuguan_large.nbt')
    shanzhai_small().save(ROOT / 'shanzhai.nbt')
    shanzhai_large().save(ROOT / 'shanzhai_large.nbt')
    for name in ('wuguan', 'wuguan_large', 'shanzhai', 'shanzhai_large'):
        f = nbtlib.load(ROOT / f'{name}.nbt')
        print(name, list(f['size']), 'blocks', len(f['blocks']), 'entities', len(f['entities']))


if __name__ == '__main__':
    main()