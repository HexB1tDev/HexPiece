#!/usr/bin/env python3
"""4.0.4: a dragon-format model (dragon/DragonModel: versions 1 to 3) drawn at rest from a few sides, flat-lit, its colours and atlas as
the game gives them, to judge a bake (tools/itsumade_rig_bake.py) before anything poses it.

Usage: python3 tools/sry_view.py model.sry atlas.png out.png [--views front,side,back,top,three] [--size 520]
"""
import gzip
import math
import struct
import sys

import numpy as np
from PIL import Image, ImageDraw


def read(path):
    data = gzip.decompress(open(path, "rb").read())
    off = 0

    def take(fmt):
        nonlocal off
        v = struct.unpack_from(fmt, data, off)
        off += struct.calcsize(fmt)
        return v

    def utf():
        nonlocal off
        (n,) = take(">H")
        s = data[off:off + n].decode("utf-8")
        off += n
        return s

    assert data[:4] == b"SRY1"
    off = 4
    (version,) = take(">i")
    (nb,) = take(">i")
    bones = []
    for _ in range(nb):
        name = utf()
        (parent,) = take(">h")
        t = take(">3f")
        take(">4f")
        take(">3f")
        take(">12f")
        bones.append((name, parent, t))
    (np_,) = take(">i")
    parts = []
    for _ in range(np_):
        name = utf()
        (kind,) = take(">b")
        nv, nq = take(">ii")
        pos = np.zeros((nv, 3))
        uv = np.zeros((nv, 2))
        col = np.ones((nv, 3))
        for v in range(nv):
            pos[v] = np.array(take(">3h")) / 32767.0 * 128.0
            uv[v] = np.array(take(">2H")) / 65535.0
            take(">3b")
            take(">4H" if version >= 3 else ">4B")
            take(">4B")
            if version >= 2:
                col[v] = np.array(take(">3B")) / 255.0
        quads = np.array([take(">4H") for _ in range(nq)], dtype=np.int64).reshape(-1, 4)
        parts.append((name, kind, pos, uv, col, quads))
    return bones, parts


VIEWS = {"front": (0.0, 0.0), "three": (35.0, 10.0), "side": (90.0, 0.0), "back": (180.0, 0.0), "top": (0.0, 70.0),
         "threeback": (145.0, 15.0)}


def render(parts, atlas, yaw, pitch, size):
    tris, cols, depth = [], [], []
    ay, ap = math.radians(yaw), math.radians(pitch)
    cy, sy, cp, sp = math.cos(ay), math.sin(ay), math.cos(ap), math.sin(ap)
    light = np.array([0.35, 0.8, -0.45])
    light /= np.linalg.norm(light)
    allp = np.concatenate([p[2] for p in parts])
    centre = (allp.max(0) + allp.min(0)) / 2
    span = (allp.max(0) - allp.min(0)).max()
    ah, aw, _ = atlas.shape
    for name, kind, pos, uv, col, quads in parts:
        p = pos - centre
        # turn about +y by yaw (the face toward -z seen from the front), then tilt
        x = p[:, 0] * cy + p[:, 2] * sy
        z = -p[:, 0] * sy + p[:, 2] * cy
        y = p[:, 1] * cp - z * sp
        z = p[:, 1] * sp + z * cp
        q = quads[:, :3]
        a, b, c = np.stack([x, y, z], 1)[q[:, 0]], np.stack([x, y, z], 1)[q[:, 1]], np.stack([x, y, z], 1)[q[:, 2]]
        n = np.cross(b - a, c - a)
        nl = np.linalg.norm(n, axis=1, keepdims=True)
        nl[nl == 0] = 1
        n /= nl
        wn = np.cross(pos[q[:, 1]] - pos[q[:, 0]], pos[q[:, 2]] - pos[q[:, 0]])
        wl = np.linalg.norm(wn, axis=1, keepdims=True)
        wl[wl == 0] = 1
        shade = 0.55 + 0.45 * np.abs((wn / wl) @ light)
        mu = uv[q].mean(1)
        tex = atlas[np.clip((mu[:, 1] * ah).astype(int), 0, ah - 1), np.clip((mu[:, 0] * aw).astype(int), 0, aw - 1)] / 255.0
        cc = col[q].mean(1) * tex * shade[:, None]
        if kind == 2:
            cc = np.clip(cc * 1.15, 0, 1)
        for i in range(len(q)):
            tris.append((a[i], b[i], c[i]))
            cols.append(cc[i])
            depth.append(a[i][2] + b[i][2] + c[i][2])
    order = np.argsort(depth)[::-1]
    img = Image.new("RGB", (size, size), (196, 206, 214))
    d = ImageDraw.Draw(img)
    s = size * 0.9 / span
    for i in order:
        t = tris[i]
        pts = [(size / 2 + v[0] * s * -1, size / 2 - v[1] * s) for v in t]
        cc = cols[i]
        d.polygon(pts, fill=(int(cc[0] * 255), int(cc[1] * 255), int(cc[2] * 255)))
    return img


def main():
    model, atlas_path, out = sys.argv[1:4]
    opts = dict(zip(sys.argv[4::2], sys.argv[5::2]))
    views = opts.get("--views", "front,three,side,back").split(",")
    size = int(opts.get("--size", 520))
    bones, parts = read(model)
    atlas = np.asarray(Image.open(atlas_path).convert("RGB"), np.float32)
    sheet = Image.new("RGB", (size * len(views), size), (0, 0, 0))
    for i, v in enumerate(views):
        yaw, pitch = VIEWS[v]
        sheet.paste(render(parts, atlas, yaw, pitch, size), (i * size, 0))
    sheet.save(out)
    print(f"{len(bones)} bones, {len(parts)} parts, {sum(len(p[5]) for p in parts)} faces -> {out}")


if __name__ == "__main__":
    main()
