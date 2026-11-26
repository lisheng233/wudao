import json
import random
from pathlib import Path

import nbtlib
from nbtlib import Byte, Compound, Double, Float, Int, IntArray, List, Short, String

ROOT = Path('src/main/resources/data/wudao')
STRUCT_DIR = ROOT / 'structure'
random.seed(20261126)


class Builder:
    def __init__(self, sx, sy, sz):
        self.sx, self.sy, self.sz = sx, sy, sz
        self.blocks = {}
        self.entities = []

    def set(self, x, y, z, name, props=None, nbt=None):
        if not (0 <= x < self.sx and 0 <= y < self.sy and 0 <= z < self.sz):
            return
        self.blocks[(x, y, z)] = (name, props or {}, nbt)

    def fill(self, x1, y1, z1, x2, y2, z2, name, props=None):
        for x in range(min(x1, x2), max(x1, x2) + 1):
            for y in range(min(y1, y2), max(y1, y2) + 1):
                for z in range(min(z1, z2), max(z1, z2) + 1):
                    self.set(x, y, z, name, props)

    def clear(self, x1, y1, z1, x2, y2, z2):
        for x in range(min(x1, x2), max(x1, x2) + 1):
            for y in range(min(y1, y2), max(y1, y2) + 1):
                for z in range(min(z1, z2), max(z1, z2) + 1):
                    self.blocks.pop((x, y, z), None)

    def air_out(self, x1, y1, z1, x2, y2, z2):
        for x in range(min(x1, x2), max(x1, x2) + 1):
            for y in range(min(y1, y2), max(y1, y2) + 1):
                for z in range(min(z1, z2), max(z1, z2) + 1):
                    if (x, y, z) not in self.blocks:
                        self.blocks[(x, y, z)] = ('minecraft:air', {}, None)

    def entity(self, entity_id, x, y, z, yaw=0.0, extra=None):
        nbt = {
            'id': String(entity_id),
            'Pos': List[Double]([Double(x + 0.5), Double(y), Double(z + 0.5)]),
            'Motion': List[Double]([Double(0), Double(0), Double(0)]),
            'Rotation': List[Float]([Float(yaw), Float(0.0)]),
            'FallDistance': Float(0.0),
            'Fire': Short(-1),
            'Air': Short(300),
            'OnGround': Byte(1),
            'Invulnerable': Byte(0),
            'PortalCooldown': Int(0),
            'PersistenceRequired': Byte(1),
            'UUID': IntArray([random.randint(-2**31, 2**31 - 1) for _ in range(4)]),
        }
        if extra:
            for key, value in extra.items():
                if isinstance(value, int):
                    nbt[key] = Int(value)
                else:
                    nbt[key] = String(str(value))
        self.entities.append(Compound({
            'pos': List[Double]([Double(x + 0.5), Double(y), Double(z + 0.5)]),
            'blockPos': List[Int]([Int(x), Int(y), Int(z)]),
            'nbt': Compound(nbt),
        }))

    def chest(self, x, y, z, loot_table, facing='north'):
        self.set(x, y, z, 'minecraft:chest', {'facing': facing, 'type': 'single'},
                 Compound({'id': String('minecraft:chest'), 'LootTable': String(loot_table)}))

    def save(self, path, entities=True):
        palette = []
        index = {}
        blocks = []
        for (x, y, z), (name, props, nbt) in sorted(self.blocks.items()):
            key = (name, tuple(sorted(props.items())))
            if key not in index:
                index[key] = len(palette)
                entry = {'Name': String(name)}
                if props:
                    entry['Properties'] = Compound({k: String(v) for k, v in props.items()})
                palette.append(Compound(entry))
            block = {
                'pos': List[Int]([Int(x), Int(y), Int(z)]),
                'state': Int(index[key]),
            }
            if nbt is not None:
                block['nbt'] = nbt
            blocks.append(Compound(block))
        root = {
            'size': List[Int]([Int(self.sx), Int(self.sy), Int(self.sz)]),
            'entities': List[Compound](self.entities if entities else []),
            'blocks': List[Compound](blocks),
            'palette': List[Compound](palette),
            'DataVersion': Int(3955),
        }
        path.parent.mkdir(parents=True, exist_ok=True)
        nbtlib.File(root).save(str(path), gzipped=True)
        print('saved', path, len(blocks), 'blocks', len(self.entities), 'entities')


def wuguan():
    b = Builder(17, 11, 15)
    # foundation and floors
    b.fill(0, 0, 0, 16, 0, 14, 'minecraft:stone_bricks')
    b.fill(1, 1, 1, 15, 1, 5, 'minecraft:stone_bricks')
    b.fill(1, 1, 6, 15, 1, 14, 'minecraft:spruce_planks')
    b.fill(8, 1, 6, 8, 1, 12, 'minecraft:red_wool')
    # hall walls
    for y in range(2, 7):
        for x in range(1, 16):
            if x not in (1, 5, 9, 13, 15):
                b.set(x, y, 14, 'minecraft:white_terracotta')
        for z in range(6, 14):
            if z not in (6, 10, 14):
                b.set(1, y, z, 'minecraft:white_terracotta')
                b.set(15, y, z, 'minecraft:white_terracotta')
        for x in list(range(2, 6)) + list(range(11, 15)):
            b.set(x, y, 6, 'minecraft:white_terracotta')
        for x in range(6, 11):
            b.set(x, 6, 6, 'minecraft:dark_oak_planks')
    # windows
    for x in (3, 7, 11):
        b.set(x, 4, 14, 'minecraft:glass_pane')
    for z in (8, 12):
        b.set(1, 4, z, 'minecraft:glass_pane')
        b.set(15, 4, z, 'minecraft:glass_pane')
    # pillars
    for x in (1, 5, 9, 13, 15):
        b.fill(x, 2, 6, x, 6, 6, 'minecraft:dark_oak_log')
        b.fill(x, 2, 14, x, 6, 14, 'minecraft:dark_oak_log')
    for z in (10, 14):
        b.fill(1, 2, z, 1, 6, z, 'minecraft:dark_oak_log')
        b.fill(15, 2, z, 15, 6, z, 'minecraft:dark_oak_log')
    # bookshelves and trainer
    for x in (6, 10):
        b.fill(x, 2, 13, x, 3, 13, 'minecraft:bookshelf')
    b.entity('wudao:trainer', 8, 2, 12, 180.0,
             {'WudaoNpcRealm': 24, 'WudaoNpcName': '陈渊'})
    # roof
    b.fill(0, 7, 4, 16, 7, 15, 'minecraft:dark_oak_planks')
    b.fill(2, 8, 6, 14, 8, 13, 'minecraft:dark_oak_planks')
    b.fill(3, 8, 6, 3, 8, 6, 'minecraft:red_terracotta')
    b.fill(13, 8, 6, 13, 8, 6, 'minecraft:red_terracotta')
    b.fill(3, 8, 13, 3, 8, 13, 'minecraft:red_terracotta')
    b.fill(13, 8, 13, 13, 8, 13, 'minecraft:red_terracotta')
    b.fill(3, 9, 8, 13, 9, 11, 'minecraft:dark_oak_planks')
    b.fill(4, 9, 9, 12, 9, 10, 'minecraft:red_terracotta')
    # lanterns under the eaves
    for x in (4, 12):
        b.set(x, 6, 7, 'minecraft:lantern', {'hanging': 'true'})
    # courtyard lanterns
    b.set(2, 2, 1, 'minecraft:lantern', {'hanging': 'false'})
    b.set(14, 2, 1, 'minecraft:lantern', {'hanging': 'false'})
    # wooden dummy frame center (4, 2, 3)
    for x, z in ((3, 3), (5, 3)):
        b.fill(x, 2, z, x, 3, z, 'minecraft:oak_log')
    b.fill(3, 4, 3, 5, 4, 3, 'minecraft:oak_log')
    b.clear(4, 2, 3, 4, 3, 3)
    b.entity('wudao:training_dummy', 4, 2, 3, 0.0,
             {'WudaoTrainingVariant': 0, 'NoAI': 1, 'NoGravity': 1})
    # advanced dummy frame center (12, 2, 3)
    for x, z in ((11, 3), (13, 3)):
        b.fill(x, 2, z, x, 3, z, 'minecraft:iron_bars')
    b.fill(11, 4, 3, 13, 4, 3, 'minecraft:iron_bars')
    b.clear(12, 2, 3, 12, 3, 3)
    b.entity('wudao:training_dummy', 12, 2, 3, 0.0,
             {'WudaoTrainingVariant': 2, 'NoAI': 1, 'NoGravity': 1})
    b.air_out(0, 2, 0, 16, 10, 14)
    b.save(STRUCT_DIR / 'wuguan.nbt')


def shanzhai():
    b = Builder(17, 9, 15)
    # trampled ground
    b.fill(0, 0, 0, 16, 0, 14, 'minecraft:coarse_dirt')
    b.fill(1, 1, 1, 15, 1, 13, 'minecraft:coarse_dirt')
    # palisade
    for x in range(0, 17):
        for z in (0, 14):
            if z == 0 and 7 <= x <= 9:
                continue
            if x % 3 == 0:
                b.fill(x, 1, z, x, 3, z, 'minecraft:dark_oak_log')
            else:
                b.fill(x, 1, z, x, 2, z, 'minecraft:dark_oak_fence')
    for z in range(1, 14):
        for x in (0, 16):
            if z % 3 == 0:
                b.fill(x, 1, z, x, 3, z, 'minecraft:dark_oak_log')
            else:
                b.fill(x, 1, z, x, 2, z, 'minecraft:dark_oak_fence')
    # gate posts
    b.fill(6, 1, 0, 6, 3, 0, 'minecraft:dark_oak_log')
    b.fill(10, 1, 0, 10, 3, 0, 'minecraft:dark_oak_log')
    # left tent
    for x, z in ((2, 3), (5, 3), (2, 6), (5, 6)):
        b.fill(x, 2, z, x, 3, z, 'minecraft:oak_fence')
    b.fill(2, 4, 3, 5, 4, 6, 'minecraft:white_wool')
    b.fill(3, 3, 3, 4, 3, 3, 'minecraft:red_wool')
    # right tent
    for x, z in ((11, 3), (14, 3), (11, 6), (14, 6)):
        b.fill(x, 2, z, x, 3, z, 'minecraft:oak_fence')
    b.fill(11, 4, 3, 14, 4, 6, 'minecraft:brown_wool')
    b.fill(12, 3, 3, 13, 3, 3, 'minecraft:red_wool')
    # back hut
    b.fill(5, 2, 13, 11, 2, 13, 'minecraft:dark_oak_planks')
    b.fill(5, 3, 13, 11, 3, 13, 'minecraft:dark_oak_planks')
    b.fill(5, 2, 10, 5, 3, 13, 'minecraft:dark_oak_planks')
    b.fill(11, 2, 10, 11, 3, 13, 'minecraft:dark_oak_planks')
    b.fill(6, 2, 10, 7, 3, 10, 'minecraft:dark_oak_planks')
    b.fill(9, 2, 10, 10, 3, 10, 'minecraft:dark_oak_planks')
    b.clear(8, 2, 10, 8, 3, 10)
    b.fill(5, 4, 10, 11, 4, 13, 'minecraft:dark_oak_planks')
    b.chest(8, 2, 12, 'wudao:chests/bandit_camp', 'south')
    b.set(6, 2, 11, 'minecraft:barrel', {'facing': 'up'})
    b.set(10, 2, 11, 'minecraft:barrel', {'facing': 'up'})
    # campfire and seats
    b.set(8, 2, 7, 'minecraft:campfire', {'lit': 'true', 'signal_fire': 'false'})
    b.set(7, 2, 8, 'minecraft:dark_oak_log', {'axis': 'x'})
    b.set(9, 2, 8, 'minecraft:dark_oak_log', {'axis': 'x'})
    # bandits
    b.entity('wudao:bandit', 4, 2, 5, 180.0, {'WudaoNpcRealm': 8, 'WudaoNpcName': '赵七'})
    b.entity('wudao:bandit', 12, 2, 5, 0.0, {'WudaoNpcRealm': 10, 'WudaoNpcName': '钱九'})
    b.entity('wudao:bandit', 6, 2, 8, 90.0, {'WudaoNpcRealm': 12, 'WudaoNpcName': '孙五'})
    b.entity('wudao:bandit', 8, 2, 11, 0.0, {'WudaoNpcRealm': 20, 'WudaoNpcName': '黑风'})
    b.air_out(0, 2, 0, 16, 8, 14)
    b.save(STRUCT_DIR / 'shanzhai.nbt')


wuguan()
shanzhai()