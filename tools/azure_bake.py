#!/usr/bin/env python3
# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""6.2.4: HexB1tDev's Azure Dragon (input/dragon/Azure_Dragon.bbmodel, a Blockbench project kept unaltered; its second making, the
first replaced whole) packed for the game as the
Uo Uo no Mi's one and only dragon: the model file dragon/DragonModel reads (assets/hexhaki/dragon/seiryu.sry) and its atlas
(assets/hexhaki/textures/piece/dragon/seiryu.png). Pure Python (no numpy): the build runs it and caches the result.

The project is saved compressed: "<lz>" followed by LZUTF8's StorageBinaryString (as Blockbench writes it); it is decoded here.

The model is drawn as Blockbench draws it, so it is in game exactly as in its maker's renders:
  - every cube's corners rotated about its pivot by its rotation (degrees, Euler order ZYX, as three.js applies it in Blockbench),
    each face mapped by its own UV rectangle the way Blockbench and Minecraft's block models map a face;
  - the bones at their pivots, each cube moved by the bone that holds it (a rigid skin: one bone, full weight);
  - the clips sampled at 30 frames a second, each bone's rotation and position added to its rest as Blockbench shows them
    (clip_signs: a Blockbench 4 project's x and y turned the other way, a Blockbench 5 project's as keyed).
One unit of the file is one block in game: the project's pixels scaled by SCALE.

Format: see dragon/DragonModel.read (version 1): bones (name, parent, rest t / q / s, inverse bind 3 x 4), parts (vertices: position as
shorts over EXTENT, uv as chars, normal as bytes, four bones and weights), clips (fps, frames, channels: rotation quaternions as shorts,
translations and scales as floats).

Usage: python3 tools/azure_bake.py <Azure_Dragon.bbmodel> <out dir>   (writes seiryu.sry and seiryu.png)
"""
import base64
import gzip
import io
import json
import math
import struct
import sys
from pathlib import Path

# the project's pixels to blocks: a body segment (29.3 pixels) comes to 2.66 blocks, as long as the dragon it replaces
SCALE = 1.0 / 11.0
# dragon/DragonModel.EXTENT: the packed positions' range (blocks)
EXTENT = 128.0
FPS = 30.0
# the project's clips under the names the game asks for (dragon/DragonForm: "idle", "form", "unform"); the rest under their own. The
# hover is the "source" set's own idle: the transformation ends on its first frame and the way back starts from it
CLIP_NAMES = {
    "animation.seiryu.coiled_hover": "coiled_hover",
    "animation.seiryu.source_form": "form",
    "animation.seiryu.source_unform": "unform",
    "animation.seiryu.long_flight": "long_flight",
    "animation.seiryu.jaw_display": "jaw_display",
    "animation.seiryu.blast_charge": "blast_charge",
    "animation.seiryu.source_idle": "idle",
    "animation.seiryu.source_stun": "stun",
    "animation.seiryu.source_down": "down",
    "animation.seiryu.snap_bite": "snap_bite",
    "animation.seiryu.blast_release": "blast_release",
    "animation.seiryu.sky_hover": "sky_hover",
}
CUTOUT = 1


# ----------------------------------------------------------------------------------------------------------- the project decoded

def lzutf8_storage_decode(text):
    """LZUTF8's StorageBinaryString to bytes: 15 bits a character, 0x8002 standing for 0, 32768 | 1 marking an odd length."""
    text = text.replace("耂", "\0")
    out = bytearray()
    remainder = 0
    state = 0
    for ch in text:
        value = ord(ch)
        if value >= 32768:
            if value == (32768 | 1):
                del out[-1]
            state = 0
            continue
        if state == 0:
            remainder = value
        else:
            word = (remainder << state) | (value >> (15 - state))
            out.append((word >> 8) & 255)
            out.append(word & 255)
            remainder = value & ((1 << (15 - state)) - 1)
        state = 0 if state == 15 else state + 1
    return bytes(out)


def lzutf8_decompress(data):
    """LZUTF8's decompression: a byte of 11xxxxxx followed by a byte under 128 starts a match (length, then a 1 or 2 byte distance)."""
    out = bytearray()
    i = 0
    n = len(data)
    while i < n:
        value = data[i]
        if value >> 6 != 3 or i + 1 >= n or data[i + 1] >> 7 == 1:
            out.append(value)
            i += 1
            continue
        length = value & 31
        if value >> 5 == 6:
            distance = data[i + 1]
            i += 2
        else:
            distance = (data[i + 1] << 8) | data[i + 2]
            i += 3
        start = len(out) - distance
        for k in range(length):
            out.append(out[start + k])
    return bytes(out)


def load(path):
    raw = Path(path).read_bytes().decode("utf-8")
    if raw.startswith("<lz>"):
        raw = lzutf8_decompress(lzutf8_storage_decode(raw[4:])).decode("utf-8")
    return json.loads(raw)


# ----------------------------------------------------------------------------------------------------------- the math

def euler_zyx(rx, ry, rz):
    """The quaternion (x, y, z, w) of three.js's Euler (rx, ry, rz) radians in order ZYX: Rz * Ry * Rx."""
    cx, sx = math.cos(rx / 2), math.sin(rx / 2)
    cy, sy = math.cos(ry / 2), math.sin(ry / 2)
    cz, sz = math.cos(rz / 2), math.sin(rz / 2)
    # three.js Quaternion.setFromEuler, order "ZYX"
    x = sx * cy * cz - cx * sy * sz
    y = cx * sy * cz + sx * cy * sz
    z = cx * cy * sz - sx * sy * cz
    w = cx * cy * cz + sx * sy * sz
    return (x, y, z, w)


def qrot(q, v):
    x, y, z, w = q
    vx, vy, vz = v
    # v + 2w (q x v) + 2 q x (q x v)
    cx = y * vz - z * vy
    cy = z * vx - x * vz
    cz = x * vy - y * vx
    cx2 = y * cz - z * cy
    cy2 = z * cx - x * cz
    cz2 = x * cy - y * cx
    return (vx + 2 * (w * cx + cx2), vy + 2 * (w * cy + cy2), vz + 2 * (w * cz + cz2))


def num(value):
    if isinstance(value, (int, float)):
        return float(value)
    text = str(value).strip()
    return float(text) if text else 0.0


# ----------------------------------------------------------------------------------------------------------- the rig

def rig(project):
    """The bones in order (every parent before its children): name, parent index, pivot (pixels), rest rotation (degrees), cube ids.
    Blockbench 4 keeps each group whole in the outliner; Blockbench 5 keeps the groups in their own list and only their ids and
    children in the outliner: both are read."""
    bones = []
    groups = {g["uuid"]: g for g in project.get("groups", []) if isinstance(g, dict)}

    def walk(nodes, parent):
        for node in nodes:
            if not isinstance(node, dict):
                continue
            group = dict(groups.get(node["uuid"], {}))
            group.update({k: v for k, v in node.items() if k != "children"})
            index = len(bones)
            cubes = [c for c in node.get("children", []) if isinstance(c, str)]
            bones.append({"name": group["name"], "uuid": node["uuid"], "parent": parent,
                          "origin": [num(v) for v in group.get("origin", [0, 0, 0])],
                          "rotation": [num(v) for v in group.get("rotation", [0, 0, 0])], "cubes": cubes})
            walk(node.get("children", []), index)

    walk(project.get("outliner", []), -1)
    return bones


# The six faces of a cube from (x0, y0, z0) to (x1, y1, z1): their corners top-left, top-right, bottom-right, bottom-left as seen from
# outside (the corners its UV rectangle's corners land on, Minecraft's block-model convention Blockbench keeps) and their normals.
def faces(x0, y0, z0, x1, y1, z1):
    return {
        "north": ([(x1, y1, z0), (x0, y1, z0), (x0, y0, z0), (x1, y0, z0)], (0, 0, -1)),
        "south": ([(x0, y1, z1), (x1, y1, z1), (x1, y0, z1), (x0, y0, z1)], (0, 0, 1)),
        "east": ([(x1, y1, z1), (x1, y1, z0), (x1, y0, z0), (x1, y0, z1)], (1, 0, 0)),
        "west": ([(x0, y1, z0), (x0, y1, z1), (x0, y0, z1), (x0, y0, z0)], (-1, 0, 0)),
        "up": ([(x0, y1, z0), (x1, y1, z0), (x1, y1, z1), (x0, y1, z1)], (0, 1, 0)),
        "down": ([(x0, y0, z1), (x1, y0, z1), (x1, y0, z0), (x0, y0, z0)], (0, -1, 0)),
    }


def pack(path):
    """{file name: bytes}: seiryu.sry and seiryu.png."""
    project = load(path)
    bones = rig(project)
    by_uuid = {b["uuid"]: i for i, b in enumerate(bones)}
    texture = project["textures"][0]
    tw = num(texture.get("uv_width", project["resolution"]["width"]))
    th = num(texture.get("uv_height", project["resolution"]["height"]))
    png = base64.b64decode(texture["source"].split(",", 1)[1])
    elements = {e["uuid"]: e for e in project["elements"]}

    # rest: bone pivots (blocks); the rest rotation as Blockbench shows a group's own rotation (all zero in this project)
    rest_q = []
    rest_t = []
    world_q = []
    world_t = []
    for b in bones:
        r = b["rotation"]
        q = euler_zyx(math.radians(r[0]), math.radians(r[1]), math.radians(r[2]))
        o = [v * SCALE for v in b["origin"]]
        if b["parent"] < 0:
            t = o
            wq = q
            wt = o
        else:
            p = bones[b["parent"]]
            po = [v * SCALE for v in p["origin"]]
            t = [o[k] - po[k] for k in range(3)]
            pq = world_q[b["parent"]]
            wq = qmul(pq, q)
            rt = qrot(pq, t)
            wt = [world_t[b["parent"]][k] + rt[k] for k in range(3)]
        rest_q.append(q)
        rest_t.append(t)
        world_q.append(wq)
        world_t.append(wt)

    # every bone's cubes into one part, posed at rest (the bone's world rest transform is where its cubes already are)
    parts = []
    for bi, b in enumerate(bones):
        verts = []
        quads = []
        for cid in b["cubes"]:
            e = elements.get(cid)
            if e is None or e.get("type", "cube") != "cube" or e.get("visibility") is False:
                continue
            inflate = num(e.get("inflate", 0))
            f = [num(v) - inflate for v in e["from"]]
            t = [num(v) + inflate for v in e["to"]]
            pivot = [num(v) for v in e.get("origin", [0, 0, 0])]
            r = [num(v) for v in e.get("rotation", [0, 0, 0])]
            cq = euler_zyx(math.radians(r[0]), math.radians(r[1]), math.radians(r[2]))
            for name, (corners, normal) in faces(f[0], f[1], f[2], t[0], t[1], t[2]).items():
                face = e.get("faces", {}).get(name)
                if not face or face.get("texture") is None or face.get("texture") is False:
                    continue
                u1, v1, u2, v2 = [num(v) for v in face["uv"]]
                uvs = [(u1, v1), (u2, v1), (u2, v2), (u1, v2)]
                turn = int(num(face.get("rotation", 0))) // 90 % 4
                n = qrot(cq, normal)
                base = len(verts)
                for k, corner in enumerate(corners):
                    rel = [corner[a] - pivot[a] for a in range(3)]
                    rr = qrot(cq, rel)
                    p = [(rr[a] + pivot[a]) * SCALE for a in range(3)]
                    u, v = uvs[(k - turn) % 4]
                    verts.append((p, (u / tw, v / th), n))
                quads.append((base, base + 1, base + 2, base + 3))
        if quads:
            parts.append((b["name"], bi, verts, quads))

    # the clips
    sx, sy = clip_signs(project)
    clips = []
    for animation in project.get("animations", []):
        name = CLIP_NAMES.get(animation["name"])
        if name is None:
            continue
        length = num(animation.get("length", 0))
        frames = max(2, int(round(length * FPS)) + 1)
        channels = []
        for uuid, animator in (animation.get("animators") or {}).items():
            bi = by_uuid.get(uuid)
            if bi is None:
                continue
            keys = {"rotation": [], "position": [], "scale": []}
            for k in animator.get("keyframes", []):
                if k["channel"] in keys:
                    point = k["data_points"][0]
                    keys[k["channel"]].append((num(k["time"]), [num(point.get(a, 0)) for a in "xyz"], k.get("interpolation", "linear")))
            for channel in keys.values():
                channel.sort(key=lambda kf: kf[0])
            if keys["rotation"]:
                values = []
                r0 = bones[bi]["rotation"]
                for i in range(frames):
                    a = sample(keys["rotation"], i / FPS)
                    # added to the rest as the project's Blockbench shows it (signs: see clip_signs)
                    q = euler_zyx(math.radians(r0[0] + sx * a[0]), math.radians(r0[1] + sy * a[1]), math.radians(r0[2] + a[2]))
                    values.append(q)
                channels.append((bi, 0, values))
            if keys["position"]:
                values = []
                for i in range(frames):
                    a = sample(keys["position"], i / FPS)
                    values.append([rest_t[bi][0] + sx * a[0] * SCALE, rest_t[bi][1] + a[1] * SCALE, rest_t[bi][2] + a[2] * SCALE])
                channels.append((bi, 1, values))
            if keys["scale"]:
                values = []
                for i in range(frames):
                    a = sample(keys["scale"], i / FPS, default=1.0)
                    values.append(a)
                channels.append((bi, 2, values))
        clips.append((name, frames, channels))

    out = io.BytesIO()
    w = out.write
    w(b"SRY1")
    w(struct.pack(">i", 1))
    w(struct.pack(">i", len(bones)))
    for i, b in enumerate(bones):
        utf(w, b["name"])
        w(struct.pack(">h", b["parent"]))
        w(struct.pack(">3f", *rest_t[i]))
        w(struct.pack(">4f", *rest_q[i]))
        w(struct.pack(">3f", 1.0, 1.0, 1.0))
        w(struct.pack(">12f", *inverse(world_q[i], world_t[i])))
    w(struct.pack(">i", len(parts)))
    for name, bi, verts, quads in parts:
        utf(w, name)
        w(struct.pack(">b", CUTOUT))
        w(struct.pack(">i", len(verts)))
        w(struct.pack(">i", len(quads)))
        for p, uv, n in verts:
            for c in p:
                if abs(c) > EXTENT:
                    raise SystemExit(f"{name}: a corner {c:.1f} blocks out, past the packed range")
                w(struct.pack(">h", int(round(c / EXTENT * 32767))))
            w(struct.pack(">HH", clamp16(uv[0]), clamp16(uv[1])))
            w(struct.pack(">3b", *[max(-127, min(127, int(round(c * 127)))) for c in n]))
            w(struct.pack(">4B", bi, 0, 0, 0))
            w(struct.pack(">4B", 255, 0, 0, 0))
        for q in quads:
            w(struct.pack(">4H", *q))
    w(struct.pack(">i", len(clips)))
    for name, frames, channels in clips:
        utf(w, name)
        w(struct.pack(">f", FPS))
        w(struct.pack(">i", frames))
        w(struct.pack(">i", len(channels)))
        for bi, kind, values in channels:
            w(struct.pack(">h", bi))
            w(struct.pack(">b", kind))
            for v in values:
                if kind == 0:
                    w(struct.pack(">4h", *[int(round(max(-1.0, min(1.0, c)) * 32767)) for c in v]))
                else:
                    w(struct.pack(">3f", *v))
    return {"seiryu.sry": gzip.compress(out.getvalue(), mtime=0), "seiryu.png": png}


def clip_signs(project):
    """How a clip's x and y are added to a bone as the project's Blockbench shows it: a Blockbench 4 project keeps a Bedrock clip's
    values as Bedrock does (x and y turned the other way on screen, and a position's x); a Blockbench 5 project keeps them as the model
    shows them (the dragon's second making: its hover's neck rises as keyed only this way)."""
    major = int(str(project.get("meta", {}).get("format_version", "4")).split(".")[0])
    return (1.0, 1.0) if major >= 5 else (-1.0, -1.0)


def sample(keys, t, default=0.0):
    """A channel's value at {t} seconds: held before its first key and after its last, linear between (step keys held)."""
    if not keys:
        return [default] * 3
    if t <= keys[0][0]:
        return list(keys[0][1])
    for i in range(1, len(keys)):
        if t <= keys[i][0]:
            t0, a, kind = keys[i - 1]
            t1, b, _ = keys[i]
            if kind == "step" or t1 <= t0:
                return list(a)
            u = (t - t0) / (t1 - t0)
            return [a[k] + (b[k] - a[k]) * u for k in range(3)]
    return list(keys[-1][1])


def qmul(a, b):
    ax, ay, az, aw = a
    bx, by, bz, bw = b
    return (aw * bx + ax * bw + ay * bz - az * by, aw * by - ax * bz + ay * bw + az * bx, aw * bz + ax * by - ay * bx + az * bw,
            aw * bw - ax * bx - ay * by - az * bz)


def inverse(q, t):
    """The inverse of the rigid transform (q, t) as 3 x 4 rows."""
    x, y, z, w = q
    # the rotation's transpose
    m = [[1 - 2 * (y * y + z * z), 2 * (x * y - z * w), 2 * (x * z + y * w)],
         [2 * (x * y + z * w), 1 - 2 * (x * x + z * z), 2 * (y * z - x * w)],
         [2 * (x * z - y * w), 2 * (y * z + x * w), 1 - 2 * (x * x + y * y)]]
    rt = [[m[c][r] for c in range(3)] for r in range(3)]
    tt = [-(rt[r][0] * t[0] + rt[r][1] * t[1] + rt[r][2] * t[2]) for r in range(3)]
    return [rt[0][0], rt[0][1], rt[0][2], tt[0], rt[1][0], rt[1][1], rt[1][2], tt[1], rt[2][0], rt[2][1], rt[2][2], tt[2]]


def clamp16(v):
    return max(0, min(65535, int(round(v * 65535))))


def utf(w, text):
    data = text.encode("utf-8")
    w(struct.pack(">H", len(data)))
    w(data)


def main():
    if len(sys.argv) < 3:
        raise SystemExit(__doc__)
    out = Path(sys.argv[2])
    out.mkdir(parents=True, exist_ok=True)
    for name, data in pack(sys.argv[1]).items():
        (out / name).write_bytes(data)
        print(name, len(data))


if __name__ == "__main__":
    main()
