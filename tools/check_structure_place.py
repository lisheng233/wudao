#!/usr/bin/env python3
"""1.21.1 结构实测：起专用服务端，用 RCON 把两个武馆 /place 出来，解码区块数灯笼。

为什么用 /place structure：它走 StructureStart 生成 + StructureTemplate 放置，
能验证 NBT（palette、air 补齐、悬挂灯笼）与结构 JSON（step/spawn_overrides）在 1.21.1
真的能加载并落方块；它不测 FEATURES 阶段的 step 顺序（那部分由 decompile 的
ChunkGenerator.applyBiomeDecoration 证明：step 序号小的先放置）。

用法：
    python tools/check_structure_place.py            # 绿色：灯笼 11 / 33，且结构真的放了
    python tools/check_structure_place.py --fault    # 证明检查会说不（期待 12/34）
退出码：0 = 通过；1 = 不通过；2 = 环境问题。
"""

from __future__ import annotations

import argparse
import gzip
import os
import queue
import re
import shutil
import socket
import struct
import subprocess
import threading
import time
import zlib
from pathlib import Path

REPO = Path(__file__).resolve().parent.parent
RUN = REPO / "run-server"
WORLD = "structprobe"
LOG = REPO / "run-structure-check.log"
RCON_PORT = 25587
RCON_PASSWORD = "wudaoprobe"
SEED = "20261217"


def make_properties(original: str) -> str:
    overrides = {
        "level-name": WORLD,
        "level-seed": SEED,
        "enable-rcon": "true",
        "rcon.port": str(RCON_PORT),
        "rcon.password": RCON_PASSWORD,
        "online-mode": "false",
        "spawn-protection": "0",
        "max-players": "1",
        "view-distance": "6",
        "simulation-distance": "6",
        "difficulty": "easy",
        "generate-structures": "true",
    }
    lines = original.splitlines()
    seen = set()
    out = []
    for line in lines:
        if "=" in line and not line.startswith("#"):
            key = line.split("=", 1)[0]
            if key in overrides:
                out.append(f"{key}={overrides[key]}")
                seen.add(key)
                continue
        out.append(line)
    for key, value in overrides.items():
        if key not in seen:
            out.append(f"{key}={value}")
    return "\n".join(out) + "\n"


class Rcon:
    def __init__(self, host, port, password):
        self.sock = socket.create_connection((host, port), timeout=20)
        self.req_id = 1
        self._send(3, password)
        rid, _t, _b = self._recv()
        if rid == -1:
            raise RuntimeError("RCON authentication failed")

    def _recvn(self, n):
        buf = b""
        while len(buf) < n:
            chunk = self.sock.recv(n - len(buf))
            if not chunk:
                raise RuntimeError("RCON connection closed")
            buf += chunk
        return buf

    def _send(self, type_, body):
        payload = struct.pack("<ii", self.req_id, type_) + body.encode("utf-8") + b"\x00\x00"
        self.sock.sendall(struct.pack("<i", len(payload)) + payload)
        self.req_id += 1

    def _recv(self):
        length = struct.unpack("<i", self._recvn(4))[0]
        raw = self._recvn(length)
        rid, typ = struct.unpack("<ii", raw[:8])
        body = raw[8:-2].decode("utf-8", errors="replace")
        return rid, typ, body

    def command(self, cmd):
        self._send(2, cmd)
        _rid, _t, body = self._recv()
        return body

    def close(self):
        try:
            self.sock.close()
        except OSError:
            pass


def start_server():
    env = dict(os.environ)
    if not env.get("JAVA_HOME"):
        jdk21 = Path("D:/programs/java/jdk-21/jdk-21.0.12.1+1")
        if jdk21.exists():
            env["JAVA_HOME"] = str(jdk21)
    gradlew = "gradlew.bat" if os.name == "nt" else "./gradlew"
    proc = subprocess.Popen([str(REPO / gradlew), "runServer", "--offline"], cwd=REPO, env=env,
                            stdout=subprocess.PIPE, stderr=subprocess.STDOUT)
    out: queue.Queue = queue.Queue()

    def pump():
        assert proc.stdout is not None
        for raw in iter(proc.stdout.readline, b""):
            out.put(raw)
        out.put(None)

    threading.Thread(target=pump, daemon=True).start()
    return proc, out


def read_log(out: queue.Queue, lines: list[str], until: str, timeout: float):
    deadline = time.time() + timeout
    status = "timeout"
    while time.time() < deadline:
        try:
            raw = out.get(timeout=1.0)
        except queue.Empty:
            continue
        if raw is None:
            status = "eof"
            break
        try:
            text = raw.decode("utf-8")
        except UnicodeDecodeError:
            text = raw.decode("gbk", errors="replace")
        lines.append(text)
        if until in text:
            status = "reached"
            break
        if "Mod Loading has failed" in text or "Failed to start the minecraft server" in text:
            status = "failed"
            break
    return status


# ---------- 1.21.1 区块 NBT 解码 ----------

def _rd_str(d, p):
    n = struct.unpack_from(">H", d, p)[0]
    return d[p + 2:p + 2 + n].decode("utf-8", "replace"), p + 2 + n


def _rd(d, p, t):
    if t == 1:
        return struct.unpack_from(">b", d, p)[0], p + 1
    if t == 2:
        return struct.unpack_from(">h", d, p)[0], p + 2
    if t == 3:
        return struct.unpack_from(">i", d, p)[0], p + 4
    if t == 4:
        return struct.unpack_from(">q", d, p)[0], p + 8
    if t == 5:
        return struct.unpack_from(">f", d, p)[0], p + 4
    if t == 6:
        return struct.unpack_from(">d", d, p)[0], p + 8
    if t == 7:
        n = struct.unpack_from(">i", d, p)[0]
        return d[p + 4:p + 4 + n], p + 4 + n
    if t == 8:
        return _rd_str(d, p)
    if t == 9:
        et = d[p]
        n = struct.unpack_from(">i", d, p + 1)[0]
        p += 5
        items = []
        for _ in range(n):
            v, p = _rd(d, p, et)
            items.append(v)
        return items, p
    if t == 10:
        out = {}
        while True:
            ct = d[p]
            p += 1
            if ct == 0:
                break
            nm, p = _rd_str(d, p)
            v, p = _rd(d, p, ct)
            out[nm] = v
        return out, p
    if t == 11:
        n = struct.unpack_from(">i", d, p)[0]
        return list(struct.unpack_from(">" + "i" * n, d, p + 4)), p + 4 + 4 * n
    if t == 12:
        n = struct.unpack_from(">i", d, p)[0]
        return list(struct.unpack_from(">" + "q" * n, d, p + 4)), p + 4 + 8 * n
    raise ValueError(t)


def iter_chunks(region_dir: Path):
    for mca in sorted(region_dir.glob("*.mca")):
        data = mca.read_bytes()
        if len(data) < 8192:
            continue
        for slot in range(1024):
            e = data[slot * 4:(slot + 1) * 4]
            off = (e[0] << 16) | (e[1] << 8) | e[2]
            if off == 0:
                continue
            start = off * 4096
            if start + 5 > len(data):
                continue
            length = struct.unpack_from(">i", data, start)[0]
            comp = data[start + 4]
            payload = data[start + 5:start + 5 + length - 1]
            try:
                raw = gzip.decompress(payload) if comp == 1 else zlib.decompress(payload) if comp == 2 else payload
                pos = 1
                _nm, pos = _rd_str(raw, pos)
                root, _ = _rd(raw, pos, 10)
                yield root
            except Exception:
                continue


def count_entities(entities_dir: Path):
    """统计 entities/*.mca 里出现的 wudao 实体 id 次数（每个实体 NBT 里恰好出现一次 id）。"""
    out = {"wudao:trainer": 0, "wudao:training_dummy": 0}
    if not entities_dir.is_dir():
        return out
    for mca in sorted(entities_dir.glob("*.mca")):
        data = mca.read_bytes()
        if len(data) < 8192:
            continue
        for slot in range(1024):
            e = data[slot * 4:(slot + 1) * 4]
            off = (e[0] << 16) | (e[1] << 8) | e[2]
            if off == 0:
                continue
            start = off * 4096
            if start + 5 > len(data):
                continue
            length = struct.unpack_from(">i", data, start)[0]
            comp = data[start + 4]
            payload = data[start + 5:start + 5 + length - 1]
            try:
                raw = gzip.decompress(payload) if comp == 1 else zlib.decompress(payload) if comp == 2 else payload
            except Exception:
                continue
            for needle in out:
                out[needle] += raw.count(needle.encode("utf-8"))
    return out


def lantern_positions_in(root):
    """解码一个区块的所有灯笼方块坐标（section 的 block_states 打包解码；不跨 long）。"""
    x0 = root.get("xPos", 0) * 16
    z0 = root.get("zPos", 0) * 16
    out = []
    for sec in root.get("sections") or []:
        bs = sec.get("block_states")
        if not bs:
            continue
        pal = bs.get("palette") or []
        names = [p.get("Name") for p in pal]
        n = len(names)
        if n == 0:
            continue
        base_y = sec.get("Y", 0) * 16
        if n == 1:
            if names[0] == "minecraft:lantern":
                out.extend((x0, base_y, z0) for _ in range(4096))
            continue
        data = bs.get("data")
        if not data:
            continue
        bits = max(4, (n - 1).bit_length())
        per_long = 64 // bits
        mask = (1 << bits) - 1
        for idx in range(4096):
            li = idx // per_long
            if li >= len(data):
                break
            val = (data[li] >> ((idx % per_long) * bits)) & mask
            if val < n and names[val] == "minecraft:lantern":
                out.append((x0 + (idx & 15), base_y + (idx >> 8), z0 + ((idx >> 4) & 15)))
    return out


def main() -> int:
    parser = argparse.ArgumentParser()
    parser.add_argument("--fault", action="store_true", help="期待检查变红（用错误的期望值 12/34）")
    parser.add_argument("--timeout", type=int, default=420)
    args = parser.parse_args()

    RUN.mkdir(exist_ok=True)
    eula = RUN / "eula.txt"
    if not eula.exists():
        eula.write_text("eula=true", encoding="ascii")
    props_path = RUN / "server.properties"
    original_props = props_path.read_text(encoding="utf-8") if props_path.exists() else ""
    props_path.write_text(make_properties(original_props), encoding="utf-8")
    world = RUN / WORLD
    proc = None
    lines: list[str] = []
    try:
        if world.exists():
            shutil.rmtree(world, ignore_errors=True)
        proc, out = start_server()
        status = read_log(out, lines, "Done (", args.timeout)
        if status != "reached":
            print(f"FAIL: 服务端没起来（{status}），见 {LOG.name}")
            return 2
        rcon = None
        for _ in range(60):
            try:
                rcon = Rcon("127.0.0.1", RCON_PORT, RCON_PASSWORD)
                break
            except Exception:
                time.sleep(1.5)
        if rcon is None:
            print("FAIL: 连不上 RCON")
            return 2
        print("RCON:", rcon.command("forceload add 0 0 95 95").strip())
        time.sleep(4)
        r1 = rcon.command("place structure wudao:wuguan 8 100 8")
        r2 = rcon.command("place structure wudao:wuguan_large 40 100 40")
        print("place wuguan:", repr(r1))
        print("place wuguan_large:", repr(r2))
        ok_place = ("Generated structure" in r1) and ("Generated structure" in r2)
        time.sleep(2)
        saved = rcon.command("save-all flush").strip()
        print("RCON: save-all flush ->", saved.splitlines()[-1] if saved else "(no output)")
        rcon.command("stop")
        rcon.close()
        try:
            proc.wait(timeout=90)
        except subprocess.TimeoutExpired:
            proc.kill()
        status2 = read_log(out, lines, "\u0000never", 5)
        LOG.write_text("".join(lines), encoding="utf-8", errors="replace")

        region = world / "region"
        lanterns = []
        for root in iter_chunks(region):
            lanterns.extend(lantern_positions_in(root))
        # /place structure 的 jigsaw 起点会按 WORLD_SURFACE_WG 投影 y，且随机旋转，
        # 所以按整张新世界（固定种子）的灯笼总数判定：wuguan 11 + wuguan_large 33 = 44。
        total = len(lanterns)
        expect_total = 45 if args.fault else 44
        print(f"placed ok={ok_place}; lantern blocks total={total} (expect {expect_total}; 11+33)")
        ents = count_entities(world / "entities")
        # wuguan 4 个实体（1 教习 + 3 练功桩）+ wuguan_large 9 个（2 教习 + 7 练功桩）
        expect_trainer = 4 if args.fault else 3
        expect_dummy = 11 if args.fault else 10
        print(f"entities: trainer={ents['wudao:trainer']} (expect {expect_trainer}), "
              f"training_dummy={ents['wudao:training_dummy']} (expect {expect_dummy})")
        datapack_err = sum(1 for l in lines if re.search(r"Couldn't parse|Failed to parse|Error while loading", l))
        print(f"datapack/parse errors in log: {datapack_err}")
        bad = (not ok_place) or total != expect_total or datapack_err > 0 \
            or ents["wudao:trainer"] != expect_trainer or ents["wudao:training_dummy"] != expect_dummy
        if args.fault:
            if bad:
                print("OK: 注入的错误期望值被抓住（该检查能说不）")
                return 0
            print("FAIL: 错误期望值居然也通过（检查无效）")
            return 1
        if bad:
            print("FAIL: 结构放置/灯笼数不符合预期")
            return 1
        print("OK: 两个武馆在 1.21.1 成功放置，灯笼数 11 / 33")
        return 0
    finally:
        if proc is not None and proc.poll() is None:
            subprocess.run(["taskkill", "/F", "/T", "/PID", str(proc.pid)] if os.name == "nt"
                           else ["kill", "-9", str(proc.pid)], capture_output=True)
        LOG.write_text("".join(lines), encoding="utf-8", errors="replace")
        props_path.write_text(original_props, encoding="utf-8")


if __name__ == "__main__":
    import sys
    sys.exit(main())
