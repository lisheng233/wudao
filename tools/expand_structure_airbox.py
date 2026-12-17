#!/usr/bin/env python3
"""把结构模板的"清方块空腔"向上加高，并补齐模板里漏掉的格子。

为什么需要：
  Jigsaw 结构在 chunk 的 FEATURES 阶段按 `step` 顺序放置；`surface_structures`（第 5 步）
  比 `vegetal_decoration`（第 10 步，树/草/花）早，所以结构先做好、树和草随后长进院子里。
  把结构改到 `top_layer_modification`（第 11 步）后，模板里的 air 格子会在树/草之后把
  它们清掉；但模板的 air 只到包围盒顶（武馆 13 高、大武馆 18 高），比树矮就没清干净。
  所以再往上补 `extra` 层 air（武馆 / 大武馆 +16；山寨在丛林里，树能到 30+，+30）。

另外 `xuanming_shrine.nbt` 的 blocks 只列了 6989 / 7500 个格子（少 511 个），
缺的格子不会被放置——那里会留下原地形方块。缺的是建筑外侧上部的空气位，
这里统一用 palette 里的 air 补成完整体积。

用法：
    python tools/expand_structure_airbox.py --dry-run
    python tools/expand_structure_airbox.py
退出码：0 = 成功；1 = 解析/校验失败。
"""

from __future__ import annotations

import argparse
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
import patch_wuguan_lighting as nbt  # noqa: E402  复用 NBT 读写与 Tag

REPO = Path(__file__).resolve().parent.parent
STRUCTURES = REPO / "src/main/resources/data/wudao/structure"

# 每个模板往上补多少层 air（从 1.21.1 的群系/树种高度估算）
EXTRA = {
    "wuguan": 16,
    "wuguan_large": 16,
    "shanzhai": 30,
    "shanzhai_large": 30,
    "xuanming_shrine": 16,
}


def air_index(palette) -> int:
    for i, st in enumerate(palette):
        name, _ = nbt.state_name_props(st)
        if name == "minecraft:air":
            return i
    raise ValueError("palette 里没有 minecraft:air")


def ints3(tag):
    vals = nbt.ints(tag)
    if len(vals) != 3:
        raise ValueError(f"expected 3 ints, got {vals}")
    return vals


def process(name: str, dry_run: bool) -> bool:
    path = STRUCTURES / f"{name}.nbt"
    if not path.exists():
        print(f"FAIL: {path} missing")
        return False
    root = nbt.read_root(path)
    kv = root.value
    sx, sy, sz = ints3(kv["size"])
    palette = kv["palette"].value[1]
    air = air_index(palette)
    blocks = kv["blocks"].value[1]

    have = set()
    for b in blocks:
        have.add(tuple(ints3(b.value["pos"])))
    missing = [(x, y, z) for x in range(sx) for y in range(sy) for z in range(sz)
               if (x, y, z) not in have]
    extra = EXTRA[name]

    print(f"{name}: size={[sx, sy, sz]} listed={len(blocks)} vol={sx * sy * sz} "
          f"missing={len(missing)} extra_air={extra}")
    if dry_run:
        return True

    pos_elem = blocks[0].value["pos"].tag

    def pos_tag(x, y, z):
        if pos_elem == nbt.TAG_LIST:
            return nbt.Tag(nbt.TAG_LIST, (nbt.TAG_INT, [nbt.Tag(nbt.TAG_INT, x),
                                                           nbt.Tag(nbt.TAG_INT, y),
                                                           nbt.Tag(nbt.TAG_INT, z)]))
        return nbt.Tag(nbt.TAG_INT_ARRAY, [x, y, z])

    def add_air(x, y, z):
        blocks.append(nbt.Tag(nbt.TAG_COMPOUND, {
            "pos": pos_tag(x, y, z),
            "state": nbt.Tag(nbt.TAG_INT, air),
        }))

    for (x, y, z) in missing:
        add_air(x, y, z)
    for y in range(sy, sy + extra):
        for x in range(sx):
            for z in range(sz):
                add_air(x, y, z)

    kv["size"].value = (kv["size"].value[0], [nbt.Tag(nbt.TAG_INT, sx),
                                               nbt.Tag(nbt.TAG_INT, sy + extra),
                                               nbt.Tag(nbt.TAG_INT, sz)])
    kv["blocks"].value = (kv["blocks"].value[0], blocks)
    nbt.write_root(path, root)

    # 回读校验：体积完整、尺寸已改、palette 引用的确实是 air
    check = nbt.read_root(path)
    csx, csy, csz = ints3(check.value["size"])
    cpal = check.value["palette"].value[1]
    cblocks = check.value["blocks"].value[1]
    cells = {tuple(ints3(b.value["pos"])) for b in cblocks}
    ok = (csx, csy, csz) == (sx, sy + extra, sz) and len(cells) == csx * csy * csz \
        and all(0 <= b.value["state"].value < len(cpal) for b in cblocks)
    bad_air = [b for b in cblocks if nbt.state_name_props(cpal[b.value["state"].value])[0]
               not in ("minecraft:air",) and tuple(ints3(b.value["pos"]))[1] >= sy]
    print(f"  -> new size={[csx, csy, csz]} listed={len(cblocks)} unique={len(cells)} "
          f"volume_ok={len(cells) == csx * csy * csz} non_air_above_old_top={len(bad_air)}")
    return ok and not bad_air


def main() -> int:
    parser = argparse.ArgumentParser()
    parser.add_argument("--dry-run", action="store_true")
    args = parser.parse_args()
    for name in EXTRA:
        if not process(name, args.dry_run):
            return 1
    print("OK")
    return 0


if __name__ == "__main__":
    sys.exit(main())
