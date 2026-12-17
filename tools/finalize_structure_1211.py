#!/usr/bin/env python3
"""合并「玩家/BuilderMCP 重导出」的结构模板：只补 air 体积、补回实体，不改玩家的方块。

背景（2026-12-17）：
  用外部工具（模板里带 BuilderMCP 标记）重新导出结构后，模板有两个特点：
    1. blocks 只列非空气方块（没有 minecraft:air）→ 结构放置时不会清掉原地形，
       树/草仍然留在结构里（step=top_layer_modification 也救不了，因为模板里没有 air 格）；
    2. entities 是空列表 → 结构生成后没有教习/练功桩/山匪。
  本脚本在保留玩家全部方块改动的前提下：
    - 给 palette 补上 minecraft:air 状态；
    - 把包围盒补齐成完整体积（缺失格填 air），并向上补 air 到目标高度（盖住高树冠）；
    - 从 git 引用（默认 HEAD）取回该模板的 entities；若原实体位置在新布局里被占，
      就近找一个「脚下实心、自体与头顶为空」的格子放过去（优先同一地面材质）。

用法：
    python tools/finalize_structure_1211.py --dry-run
    python tools/finalize_structure_1211.py
    python tools/finalize_structure_1211.py --entities-from origin/main
退出码：0 = 成功；1 = 校验失败。
"""

from __future__ import annotations

import argparse
import subprocess
import sys
import tempfile
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent))
import patch_wuguan_lighting as nbt  # noqa: E402

REPO = Path(__file__).resolve().parent.parent
STRUCTURES = REPO / "src/main/resources/data/wudao/structure"

# 只处理玩家重导出的 4 个模板；xuanming_shrine 本轮没被改过，保持原样。
TARGET_TOP = {
    "wuguan": 29,          # 玩家版 13 层 → 29（+16，盖住深色橡树树冠）
    "wuguan_large": 30,    # 玩家版 14 层 → 30（+16）
    "shanzhai": 39,        # 玩家版 9 层  → 39（+30，丛林里树更高）
    "shanzhai_large": 38,  # 玩家版 8 层  → 38（+30）
}


def ints(tag):
    return [x.value for x in tag.value[1]] if tag.tag == nbt.TAG_LIST else list(tag.value)


def state_names(palette):
    return [nbt.state_name_props(st)[0] for st in palette]


def block_pos(t) -> list:
    return ints(t.value["pos"])


def read_git_bytes(ref: str, path: str) -> bytes:
    return subprocess.check_output(["git", "show", f"{ref}:{path}"], cwd=REPO)


def load_bytes(data: bytes):
    tmp = tempfile.NamedTemporaryFile(delete=False, suffix=".nbt")
    tmp.write(data)
    tmp.close()
    try:
        return nbt.read_root(Path(tmp.name))
    finally:
        Path(tmp.name).unlink(missing_ok=True)


def find_relocation(grid, sx, sy, sz, bp, original_below):
    x0, y0, z0 = bp

    def class_of(p):
        v = grid.get(p)
        return None if v == "minecraft:air" else v

    cands = []
    for dist in range(1, 12):
        for dx in range(-dist, dist + 1):
            for dz in range(-dist, dist + 1):
                if max(abs(dx), abs(dz)) != dist:
                    continue
                for dy in (0, 1, -1, 2):
                    x, y, z = x0 + dx, y0 + dy, z0 + dz
                    if not (0 <= x < sx and 0 <= y < sy and 0 <= z < sz):
                        continue
                    if class_of((x, y, z)) is not None:
                        continue
                    if class_of((x, y + 1, z)) is not None:
                        continue
                    below = class_of((x, y - 1, z))
                    if below is None:
                        continue
                    score = (0 if below == original_below else 1, dist, abs(dz), abs(dx), abs(dy))
                    cands.append((score, (x, y, z)))
        if cands:
            break
    if not cands:
        return None
    cands.sort()
    return cands[0][1]


def process(name: str, entities_from: str, dry_run: bool) -> bool:
    path = STRUCTURES / f"{name}.nbt"
    rel = str(path.relative_to(REPO)).replace("\\", "/")
    cur_bytes = path.read_bytes()
    root = nbt.read_root(path)
    kv = root.value

    sx, sy, sz = ints(kv["size"])
    top = TARGET_TOP[name]
    if top < sy:
        print(f"FAIL {name}: current height {sy} > target {top}")
        return False

    palette = kv["palette"].value[1]
    names = state_names(palette)
    if "minecraft:air" not in names:
        palette.append(nbt.Tag(nbt.TAG_COMPOUND, {"Name": nbt.Tag(nbt.TAG_STRING, "minecraft:air")}))
        names = state_names(palette)
    air_idx = names.index("minecraft:air")

    blocks = kv["blocks"].value[1]
    pos_elem = blocks[0].value["pos"].tag

    # 记录玩家的非空气方块（坐标 → state 索引），后面做逐格比对
    work_nonair = {}
    dup = 0
    for b in blocks:
        p = tuple(block_pos(b))
        st = b.value["state"].value
        if names[st] != "minecraft:air":
            if p in work_nonair:
                dup += 1
            work_nonair[p] = st

    existing = {tuple(block_pos(b)) for b in blocks}

    def pos_tag(x, y, z):
        if pos_elem == nbt.TAG_LIST:
            return nbt.Tag(nbt.TAG_LIST, (nbt.TAG_INT, [nbt.Tag(nbt.TAG_INT, x),
                                                          nbt.Tag(nbt.TAG_INT, y),
                                                          nbt.Tag(nbt.TAG_INT, z)]))
        return nbt.Tag(nbt.TAG_INT_ARRAY, [x, y, z])

    def add_air(x, y, z):
        blocks.append(nbt.Tag(nbt.TAG_COMPOUND, {
            "pos": pos_tag(x, y, z),
            "state": nbt.Tag(nbt.TAG_INT, air_idx),
        }))

    # 1) 把 [0,sx)×[0,sy)×[0,sz) 里没列出的格子补成 air（老工具只列非空气）
    filled = 0
    for x in range(sx):
        for y in range(sy):
            for z in range(sz):
                if (x, y, z) not in existing:
                    add_air(x, y, z)
                    filled += 1
    # 2) 往上补到目标高度
    added_top = 0
    for y in range(sy, top):
        for x in range(sx):
            for z in range(sz):
                add_air(x, y, z)
                added_top += 1

    kv["size"].value = (kv["size"].value[0], [nbt.Tag(nbt.TAG_INT, sx),
                                               nbt.Tag(nbt.TAG_INT, top),
                                               nbt.Tag(nbt.TAG_INT, sz)])
    kv["blocks"].value = (kv["blocks"].value[0], blocks)

    # 3) 实体：从 git 引用取回
    head_root = load_bytes(read_git_bytes(entities_from, rel))
    head_entities = head_root.value.get("entities")
    head_list = head_entities.value[1] if head_entities is not None else []
    cur_entities = kv.get("entities")
    cur_list = cur_entities.value[1] if cur_entities is not None else []
    print(f"== {name}: size before={[sx, sy, sz]} targetY={top} | work_nonair={len(work_nonair)} "
          f"air_filled={filled} air_added_top={added_top} | entities work={len(cur_list)} from_{entities_from}={len(head_list)}")
    if cur_list:
        print("   (work 里已有 entities，不覆盖)")
    else:
        if head_entities is None:
            print("   FAIL: 源模板也没有 entities")
            return False
        # 用与当前模板一致的方式存 entities（TAG_List<compound>）；直接复用源 Tag 结构
        kv["entities"] = head_entities
        # 逐个检查 / 必要时挪位置
        grid = {p: names[st] for p, st in work_nonair.items()}

        def gv(p):
            return grid.get(p, "minecraft:air")

        moved = []
        for e in kv["entities"].value[1]:
            d = e.value
            bp = tuple(ints(d["blockPos"]))
            orig_below = gv((bp[0], bp[1] - 1, bp[2]))
            at = gv(bp)
            above = gv((bp[0], bp[1] + 1, bp[2]))
            if at == "minecraft:air" and above == "minecraft:air" and orig_below != "minecraft:air":
                continue
            new_bp = find_relocation(grid, sx, top, sz, bp, orig_below)
            if new_bp is None:
                print(f"   FAIL: cannot relocate entity at {bp}")
                return False
            dx, dy, dz = new_bp[0] - bp[0], new_bp[1] - bp[1], new_bp[2] - bp[2]
            # outer blockPos (TAG_LIST<INT> 或 INT_ARRAY) 与 outer pos（TAG_LIST<DOUBLE>）
            bp_tag = d["blockPos"]
            if bp_tag.tag == nbt.TAG_LIST:
                bp_tag.value = (nbt.TAG_INT, [nbt.Tag(nbt.TAG_INT, c) for c in new_bp])
            else:
                bp_tag.value = list(new_bp)
            for key in ("pos",):
                pos_tag_ = d.get(key)
                if pos_tag_ is not None and pos_tag_.tag == nbt.TAG_LIST:
                    et, items = pos_tag_.value
                    vals = [it.value for it in items]
                    vals[0] += dx
                    vals[1] += dy
                    vals[2] += dz
                    if et == nbt.TAG_DOUBLE:
                        pos_tag_.value = (et, [nbt.Tag(et, v) for v in vals])
                    else:
                        pos_tag_.value = (et, [nbt.Tag(et, v) for v in vals])
            inner = d.get("nbt")
            if inner is not None:
                ptag = inner.value.get("Pos")
                if ptag is not None and ptag.tag == nbt.TAG_LIST:
                    et, items = ptag.value
                    vals = [it.value for it in items]
                    vals[0] += dx
                    vals[1] += dy
                    vals[2] += dz
                    ptag.value = (et, [nbt.Tag(et, v) for v in vals])
            moved.append((bp, new_bp, orig_below))
        if moved:
            print("   relocated entities:")
            for a, b, below in moved:
                print(f"     {a} -> {b} (原地面 {below})")

    if dry_run:
        return True

    nbt.write_root(path, root)

    # ---------- 回读校验 ----------
    chk = nbt.read_root(path)
    ckv = chk.value
    csx, csy, csz = ints(ckv["size"])
    cpal = ckv["palette"].value[1]
    cnames = state_names(cpal)
    cblocks = ckv["blocks"].value[1]
    cells = {}
    for b in cblocks:
        p = tuple(block_pos(b))
        cells[p] = cnames[b.value["state"].value]
    ok = True
    # 1) 体积完整
    if len(cells) != csx * csy * csz:
        print(f"   FAIL: volume incomplete {len(cells)} != {csx}*{csy}*{csz}")
        ok = False
    # 2) 玩家的非空气方块逐格不变
    lost = 0
    changed = 0
    for p, st in work_nonair.items():
        if p not in cells:
            lost += 1
        elif cells[p] != names[st]:
            changed += 1
    if lost or changed:
        print(f"   FAIL: work blocks lost={lost} changed={changed}")
        ok = False
    # 3) 新增高度层里不允许有非空气
    bad_top = [p for p, v in cells.items() if p[1] >= sy and v != "minecraft:air"]
    if bad_top:
        print(f"   FAIL: non-air above old top: {len(bad_top)}")
        ok = False
    # 4) 实体验证
    ents = ckv.get("entities")
    el = ents.value[1] if ents is not None else []
    bad_ent = []
    for e in el:
        d = e.value
        bp = tuple(ints(d["blockPos"]))
        if cells.get(bp) != "minecraft:air" or cells.get((bp[0], bp[1] + 1, bp[2])) != "minecraft:air" \
                or cells.get((bp[0], bp[1] - 1, bp[2])) in (None, "minecraft:air"):
            bad_ent.append(bp)
    if bad_ent:
        print(f"   FAIL: entities with bad support: {bad_ent}")
        ok = False
    lanterns = sum(1 for v in cells.values() if v == "minecraft:lantern")
    print(f"   verify: size={[csx, csy, csz]} volume_ok={len(cells) == csx * csy * csz} "
          f"work_blocks_preserved={lost == 0 and changed == 0} nonair={sum(1 for v in cells.values() if v != 'minecraft:air')} "
          f"lanterns={lanterns} entities={len(el)} entity_support_ok={not bad_ent}")
    return ok


def main() -> int:
    ap = argparse.ArgumentParser()
    ap.add_argument("--dry-run", action="store_true")
    ap.add_argument("--entities-from", default="HEAD", help="从哪个 git 引用取回 entities（默认 HEAD）")
    args = ap.parse_args()
    for name in TARGET_TOP:
        if not process(name, args.entities_from, args.dry_run):
            return 1
    print("OK")
    return 0


if __name__ == "__main__":
    sys.exit(main())
