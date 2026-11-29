import random
from pathlib import Path

import nbtlib
from nbtlib import Byte, Compound, Double, Float, Int, IntArray, List, Short, String

ROOT = Path('src/main/resources/data/wudao')
random.seed(20261128)


class Builder:
    def __init__(self, sx, sy, sz):
        self.sx, self.sy, self.sz = sx, sy, sz
        self.blocks = {}

    def set(self, x, y, z, name, props=None, nbt=None):
        if 0 <= x < self.sx and 0 <= y < self.sy and 0 <= z < self.sz:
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

    def chest(self, x, y, z, loot_table, facing='north'):
        self.set(x, y, z, 'minecraft:chest', {'facing': facing, 'type': 'single'},
                 Compound({'id': String('minecraft:chest'), 'LootTable': String(loot_table)}))

    def save(self, path):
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
            block = {'pos': List[Int]([Int(x), Int(y), Int(z)]),
                     'state': Int(index[key])}
            if nbt is not None:
                block['nbt'] = nbt
            blocks.append(Compound(block))
        root = {
            'size': List[Int]([Int(self.sx), Int(self.sy), Int(self.sz)]),
            'entities': List[Compound]([]),
            'blocks': List[Compound](blocks),
            'palette': List[Compound](palette),
            'DataVersion': Int(3955),
        }
        path.parent.mkdir(parents=True, exist_ok=True)
        nbtlib.File(root).save(str(path), gzipped=True)
        print('saved', path, len(blocks), 'blocks')


def shrine():
    b = Builder(25, 12, 25)
    # frozen stone floor and entrance path
    b.fill(0, 0, 0, 24, 0, 24, 'minecraft:deepslate_tiles')
    b.fill(10, 0, -2, 14, 0, 2, 'minecraft:packed_ice')
    b.fill(4, 1, 4, 20, 1, 20, 'minecraft:polished_deepslate')
    b.fill(6, 1, 6, 18, 1, 18, 'minecraft:deepslate_tiles')
    b.fill(8, 1, 8, 16, 1, 16, 'minecraft:blue_ice')
    b.fill(11, 1, 11, 13, 1, 13, 'minecraft:blackstone')
    b.set(12, 2, 12, 'wudao:xuanming_coffin', {'facing': 'south'})
    for x, z in ((10, 10), (14, 10), (10, 14), (14, 14)):
        b.set(x, 2, z, 'minecraft:crying_obsidian')
        b.set(x, 1, z, 'minecraft:chiseled_deepslate')
    # outer walls with a south entrance
    for y in range(1, 7):
        for x in range(0, 25):
            if x in (11, 12, 13):
                continue
            b.set(x, y, 0, 'minecraft:deepslate_bricks')
            b.set(x, y, 24, 'minecraft:deepslate_bricks')
        for z in range(1, 24):
            b.set(0, y, z, 'minecraft:deepslate_bricks')
            b.set(24, y, z, 'minecraft:deepslate_bricks')
    # entrance pillars and arch
    for x in (10, 14):
        b.fill(x, 1, 0, x, 6, 0, 'minecraft:chiseled_deepslate')
        b.set(x, 6, 0, 'minecraft:soul_lantern', {'hanging': 'false'})
    b.fill(10, 7, 0, 14, 7, 0, 'minecraft:deepslate_bricks')
    b.fill(11, 7, 0, 13, 7, 0, 'minecraft:blackstone')
    # four inner pillars
    for x, z in ((3, 3), (21, 3), (3, 21), (21, 21)):
        b.fill(x, 1, z, x, 7, z, 'minecraft:deepslate_bricks')
        b.set(x, 4, z, 'minecraft:gilded_blackstone')
        b.set(x, 8, z, 'minecraft:soul_lantern', {'hanging': 'false'})
        b.fill(x - 1, 8, z, x + 1, 8, z, 'minecraft:deepslate_tiles')
        b.fill(x, 8, z - 1, x, 8, z + 1, 'minecraft:deepslate_tiles')
    # side braziers
    for x, z in ((5, 12), (19, 12), (12, 5), (12, 19)):
        b.set(x, 1, z, 'minecraft:polished_blackstone_brick_wall')
        b.set(x, 2, z, 'minecraft:soul_fire')
    # loot chests
    b.chest(19, 2, 19, 'wudao:chests/xuanming_shrine', 'west')
    b.chest(5, 2, 19, 'wudao:chests/xuanming_shrine_cache', 'east')
    # snow and ice decoration
    for x, z in ((4, 10), (20, 10), (10, 4), (14, 20)):
        b.set(x, 1, z, 'minecraft:snow_block')
        b.set(x, 2, z, 'minecraft:snow')
    # clear interior air, preserving the placed blocks
    b.air_out(1, 1, 1, 23, 11, 23)
    # a small frozen roof ring above the arena
    for y in range(9, 11):
        for x in range(2, 23):
            b.set(x, y, 2, 'minecraft:deepslate_tiles')
            b.set(x, y, 22, 'minecraft:deepslate_tiles')
        for z in range(2, 23):
            b.set(2, y, z, 'minecraft:deepslate_tiles')
            b.set(22, y, z, 'minecraft:deepslate_tiles')
    b.save(ROOT / 'structure/xuanming_shrine.nbt')


shrine()
