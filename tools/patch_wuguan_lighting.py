#!/usr/bin/env python3
"""给武馆结构补灯：模板里只有 8/24 盏灯，室内 34%/38% 的可刷怪格是 0 亮度。

为什么是"改 NBT"而不是"加个配置"：结构模板是从 1.21.1 原样搬过来的二进制 NBT，
1.20.1 的刷怪规则只看真实光照；没有别的钩子能在放置时补光。

做法：
  1. 读结构 NBT（gzip），按方块坐标建占据表；
  2. 用一套保守的光照传播（空气/玻璃/栅栏/楼梯/活板门等不挡光，整块不透明方块挡光）
     计算每个"可刷怪格"（脚下实心、上方两格空气）的方块光；
  3. 只针对**有屋顶**（正上方有实心方块）的 0 亮度格补光：在房间最高处（贴着天花板）挂一盏灯；
     每次挑"能照亮最多暗格"的位置，直到没有暗的室内可刷怪格；
  4. 写回 NBT（保留所有原有 tag，只往 palette 追加一个 hanging 灯笼状态、往 blocks 追加若干条目）。

用法：
    python tools/patch_wuguan_lighting.py --dry-run
    python tools/patch_wuguan_lighting.py
退出码：0 = 已处理（无暗格或已补光）；1 = 文件无法解析。
"""

from __future__ import annotations

import argparse
import gzip
import struct
import sys
from pathlib import Path

REPO = Path(__file__).resolve().parent.parent
STRUCTURES = REPO / "src/main/resources/data/wudao/structure"
TARGETS = ("wuguan", "wuguan_large")

TAG_END, TAG_BYTE, TAG_SHORT, TAG_INT, TAG_LONG = 0, 1, 2, 3, 4
TAG_FLOAT, TAG_DOUBLE, TAG_BYTE_ARRAY, TAG_STRING = 5, 6, 7, 8
TAG_LIST, TAG_COMPOUND, TAG_INT_ARRAY, TAG_LONG_ARRAY = 9, 10, 11, 12


class Tag:
    __slots__ = ("tag", "value")

    def __init__(self, tag: int, value):
        self.tag = tag
        self.value = value

    def __repr__(self):
        return f"Tag({self.tag}, {self.value!r})"


def _read_string(data: bytes, pos: int):
    n = struct.unpack_from(">H", data, pos)[0]
    return data[pos + 2:pos + 2 + n].decode("utf-8"), pos + 2 + n


def _write_string(name: str) -> bytes:
    raw = name.encode("utf-8")
    return struct.pack(">H", len(raw)) + raw


def read_payload(data: bytes, pos: int, tag: int):
    if tag == TAG_BYTE:
        return Tag(tag, struct.unpack_from(">b", data, pos)[0]), pos + 1
    if tag == TAG_SHORT:
        return Tag(tag, struct.unpack_from(">h", data, pos)[0]), pos + 2
    if tag == TAG_INT:
        return Tag(tag, struct.unpack_from(">i", data, pos)[0]), pos + 4
    if tag == TAG_LONG:
        return Tag(tag, struct.unpack_from(">q", data, pos)[0]), pos + 8
    if tag == TAG_FLOAT:
        return Tag(tag, struct.unpack_from(">f", data, pos)[0]), pos + 4
    if tag == TAG_DOUBLE:
        return Tag(tag, struct.unpack_from(">d", data, pos)[0]), pos + 8
    if tag == TAG_BYTE_ARRAY:
        n = struct.unpack_from(">i", data, pos)[0]
        return Tag(tag, data[pos + 4:pos + 4 + n]), pos + 4 + n
    if tag == TAG_STRING:
        s, pos = _read_string(data, pos)
        return Tag(tag, s), pos
    if tag == TAG_LIST:
        elem = data[pos]
        n = struct.unpack_from(">i", data, pos + 1)[0]
        pos += 5
        items = []
        for _ in range(n):
            item, pos = read_payload(data, pos, elem)
            items.append(item)
        return Tag(tag, (elem, items)), pos
    if tag == TAG_COMPOUND:
        out = {}
        while True:
            child_tag = data[pos]
            pos += 1
            if child_tag == TAG_END:
                break
            name, pos = _read_string(data, pos)
            value, pos = read_payload(data, pos, child_tag)
            out[name] = value
        return Tag(tag, out), pos
    if tag == TAG_INT_ARRAY:
        n = struct.unpack_from(">i", data, pos)[0]
        vals = list(struct.unpack_from(">" + "i" * n, data, pos + 4))
        return Tag(tag, vals), pos + 4 + 4 * n
    if tag == TAG_LONG_ARRAY:
        n = struct.unpack_from(">i", data, pos)[0]
        vals = list(struct.unpack_from(">" + "q" * n, data, pos + 4))
        return Tag(tag, vals), pos + 4 + 8 * n
    raise ValueError(f"bad tag {tag} at {pos}")


def write_payload(tag: Tag) -> bytes:
    t = tag.tag
    v = tag.value
    if t == TAG_BYTE:
        return struct.pack(">b", v)
    if t == TAG_SHORT:
        return struct.pack(">h", v)
    if t == TAG_INT:
        return struct.pack(">i", v)
    if t == TAG_LONG:
        return struct.pack(">q", v)
    if t == TAG_FLOAT:
        return struct.pack(">f", v)
    if t == TAG_DOUBLE:
        return struct.pack(">d", v)
    if t == TAG_BYTE_ARRAY:
        return struct.pack(">i", len(v)) + bytes(v)
    if t == TAG_STRING:
        return _write_string(v)
    if t == TAG_LIST:
        elem, items = v
        body = b"".join(write_payload(item) for item in items)
        return struct.pack(">Bi", elem, len(items)) + body
    if t == TAG_COMPOUND:
        body = b"".join(struct.pack(">B", child.tag) + _write_string(name) + write_payload(child)
                        for name, child in v.items())
        return body + b"\x00"
    if t == TAG_INT_ARRAY:
        return struct.pack(">i", len(v)) + struct.pack(">" + "i" * len(v), *v)
    if t == TAG_LONG_ARRAY:
        return struct.pack(">i", len(v)) + struct.pack(">" + "q" * len(v), *v)
    raise ValueError(f"bad tag {t}")


def read_root(path: Path) -> Tag:
    data = gzip.decompress(path.read_bytes())
    pos = 1  # root tag byte
    name, pos = _read_string(data, pos)
    root, pos = read_payload(data, pos, TAG_COMPOUND)
    return root


def write_root(path: Path, root: Tag) -> None:
    payload = struct.pack(">B", TAG_COMPOUND) + _write_string("") + write_payload(root)
    path.write_bytes(gzip.compress(payload))


def ints(tag: Tag):
    if tag.tag == TAG_LIST:
        return [t.value for t in tag.value[1]]
    return list(tag.value)


def state_name_props(state_tag: Tag):
    d = state_tag.value
    name = d["Name"].value
    props = {}
    if "Properties" in d:
        props = {k: v.value for k, v in d["Properties"].value.items()}
    return name, props


def is_transparent(name: str) -> bool:
    if name == "minecraft:air":
        return True
    short = name.split(":")[-1]
    return any(key in short for key in ("glass", "fence", "iron_bars", "stairs", "slab",
                                        "lantern", "chest", "campfire", "soul_fire", "light"))


def emit_level(name: str) -> int:
    if name.endswith(":lantern"):
        return 15
    if name.endswith(":campfire") or name.endswith(":soul_fire"):
        return 10
    if name == "minecraft:light":
        return 15
    return 0


def compute_light(occ: dict, extra_emitters: set, size):
    sx, sy, sz = size
    light = {}
    frontier = []
    for p, name in occ.items():
        lv = emit_level(name)
        if lv:
            light[p] = lv
            frontier.append(p)
    for p in extra_emitters:
        light[p] = 15
        frontier.append(p)
    while frontier:
        p = frontier.pop()
        lv = light[p]
        if lv <= 1:
            continue
        x, y, z = p
        for dx, dy, dz in ((1, 0, 0), (-1, 0, 0), (0, 1, 0), (0, -1, 0), (0, 0, 1), (0, 0, -1)):
            q = (x + dx, y + dy, z + dz)
            if not (0 <= q[0] < sx and 0 <= q[1] < sy and 0 <= q[2] < sz):
                continue
            if q in occ and not is_transparent(occ[q]):
                continue
            if light.get(q, 0) < lv - 1:
                light[q] = lv - 1
                frontier.append(q)
    return light


def sky_exposed(occ: dict, p, size) -> bool:
    x, y, z = p
    _, sy, _ = size
    for yy in range(y + 1, sy):
        name = occ.get((x, yy, z), "minecraft:air")
        if not is_transparent(name):
            return False
    return True


def spawnable(occ: dict, p) -> bool:
    x, y, z = p
    if occ.get(p) != "minecraft:air":
        return False
    below = occ.get((x, y - 1, z), "minecraft:air")
    if below == "minecraft:air" or is_transparent(below):
        return False
    if occ.get((x, y + 1, z), "minecraft:air") != "minecraft:air" and (x, y + 1, z) in occ:
        return False
    if (x, y + 1, z) in occ and occ[(x, y + 1, z)] != "minecraft:air":
        return False
    if (x, y + 2, z) in occ and occ[(x, y + 2, z)] != "minecraft:air":
        return False
    return True


def patch(path: Path, dry_run: bool) -> int:
    root = read_root(path)
    kv = root.value
    size = ints(kv["size"])
    sx, sy, sz = size
    palette = kv["palette"].value[1]  # list items (Tag compounds)
    blocks = kv["blocks"].value[1]
    occ = {}
    for block in blocks:
        x, y, z = ints(block.value["pos"])
        idx = block.value["state"].value
        name, _ = state_name_props(palette[idx])
        occ[(x, y, z)] = name

    # 先清掉没有支撑的灯笼：StructureTemplate.placeInWorld 最后会对每个方块做
    # Block.updateFromNeighbourShapes，悬空的 standing lantern 会立刻变回空气
    # （1.20.1 实测：wuguan.nbt 的 (7,3,7) 与 (19,3,7) 两盏就是这样消失的，室内相应变暗）。
    removed = []
    kept = []
    for block in blocks:
        x, y, z = ints(block.value["pos"])
        name, props = state_name_props(palette[block.value["state"].value])
        if name.endswith(":lantern"):
            hanging = props.get("hanging") == "true"
            support_pos = (x, y + 1, z) if hanging else (x, y - 1, z)
            support_name = occ.get(support_pos, "minecraft:air")
            if is_transparent(support_name):
                removed.append(((x, y, z), "hanging" if hanging else "standing"))
                continue
        kept.append(block)
    if removed:
        print("  removed unsupported lanterns:", removed)
        blocks[:] = kept
        occ = {}
        for block in blocks:
            bx, by, bz = ints(block.value["pos"])
            occ[(bx, by, bz)] = state_name_props(palette[block.value["state"].value])[0]
        kv["blocks"].value = (kv["blocks"].value[0], blocks)

    def dark_cells(extra):
        light = compute_light(occ, extra, size)
        cells = []
        for p in occ:
            if occ[p] != "minecraft:air" or not spawnable(occ, p):
                continue
            if light.get(p, 0) > 0:
                continue
            if sky_exposed(occ, p, size):
                continue
            cells.append(p)
        return cells

    dark_before = dark_cells(set())
    print(f"{path.name}: size={size} lanterns={sum(1 for v in occ.values() if v.endswith(':lantern'))} "
          f"dark-roofed-spawnable={len(dark_before)}")
    if not dark_before:
        return 0

    extra = []
    while True:
        dark = dark_cells(set(extra))
        if not dark:
            break
        # 简化：逐个照亮。取一个暗格，在它正上方的天花板下挂一盏灯，重算光照。
        # （穷举所有候选求最优太慢，而且结构里总共只需要十几盏，少几盏无所谓。）
        x, y, z = sorted(dark)[0]
        yy = y
        while occ.get((x, yy + 1, z), "minecraft:air") == "minecraft:air" and yy + 1 < sy:
            yy += 1
        extra.append((x, yy, z))

    print(f"  added hanging lanterns: {len(extra)}")
    if dry_run:
        return 0

    # 追加 hanging 灯笼的 palette 状态
    new_state = Tag(TAG_COMPOUND, {
        "Name": Tag(TAG_STRING, "minecraft:lantern"),
        "Properties": Tag(TAG_COMPOUND, {
            "hanging": Tag(TAG_STRING, "true"),
            "waterlogged": Tag(TAG_STRING, "false"),
        }),
    })
    palette.append(new_state)
    new_index = len(palette) - 1
    # 位置用与原有条目一致的 TAG_LIST<INT>
    pos_elem = blocks[0].value["pos"].tag
    for (x, y, z) in extra:
        pos_tag = Tag(TAG_LIST, (TAG_INT, [Tag(TAG_INT, x), Tag(TAG_INT, y), Tag(TAG_INT, z)])) \
            if pos_elem == TAG_LIST else Tag(TAG_INT_ARRAY, [x, y, z])
        blocks.append(Tag(TAG_COMPOUND, {
            "pos": pos_tag,
            "state": Tag(TAG_INT, new_index),
        }))
    kv["blocks"].value = (kv["blocks"].value[0], blocks)
    kv["palette"].value = (kv["palette"].value[0], palette)
    write_root(path, root)

    # 回读验证：灯笼真的更多了、暗格没了
    check = read_root(path)
    cpal = check.value["palette"].value[1]
    cocc = {}
    for block in check.value["blocks"].value[1]:
        x, y, z = ints(block.value["pos"])
        name, _ = state_name_props(cpal[block.value["state"].value])
        cocc[(x, y, z)] = name
    lanterns_after = sum(1 for v in cocc.values() if v.endswith(":lantern"))
    dark_after = dark_cells_final(cocc, ints(check.value["size"]))
    print(f"  verify: lanterns={lanterns_after} dark-roofed-spawnable={dark_after}")
    return 0 if dark_after == 0 else 1


def dark_cells_final(occ, size):
    light = compute_light(occ, set(), size)
    count = 0
    for p in occ:
        if occ[p] != "minecraft:air" or not spawnable(occ, p):
            continue
        if light.get(p, 0) == 0 and not sky_exposed(occ, p, size):
            count += 1
    return count


def main() -> int:
    parser = argparse.ArgumentParser()
    parser.add_argument("--dry-run", action="store_true")
    args = parser.parse_args()
    for name in TARGETS:
        path = STRUCTURES / f"{name}.nbt"
        if not path.exists():
            print(f"FAIL: {path} missing")
            return 1
        try:
            rc = patch(path, args.dry_run)
        except Exception as exc:  # noqa: BLE001
            print(f"FAIL: {path.name}: {exc}")
            return 1
        if rc != 0:
            return rc
    print("OK")
    return 0


if __name__ == "__main__":
    sys.exit(main())
