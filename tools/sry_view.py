#!/usr/bin/env python3
# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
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
        nrm = np.zeros((nv, 3))
        for v in range(nv):
            pos[v] = np.array(take(">3h")) / 32767.0 * 128.0
            uv[v] = np.array(take(">2H")) / 65535.0
            nrm[v] = np.array(take(">3b"), float)
            take(">4H" if version >= 3 else ">4B")
            take(">4B")
            if version >= 2:
                col[v] = np.array(take(">3B")) / 255.0
        quads = np.array([take(">4H") for _ in range(nq)], dtype=np.int64).reshape(-1, 4)
        nl = np.linalg.norm(nrm, axis=1, keepdims=True)
        nl[nl < 1e-3] = 1.0
        parts.append((name, kind, pos, uv, col, quads, nrm / nl))
    return bones, parts


VIEWS = {"front": (0.0, 0.0), "three": (35.0, 10.0), "side": (90.0, 0.0), "back": (180.0, 0.0), "top": (0.0, 70.0),
         "threeback": (145.0, 15.0)}


def render(parts, atlas, yaw, pitch, size, ss=2):
    """4.0.5: drawn as the game draws it: every quad whole (both its triangles: the tubes' quads are true quads), hidden by a depth
    buffer (not painted back to front: that showed the rows of feathers through each other), each corner its own colour times the
    atlas, shaded as client/itsumade/ItsuFx shades it (the body by its normal against the light, the fire and the ribbon unshaded),
    drawn {ss} times finer and averaged."""
    ay, ap = math.radians(yaw), math.radians(pitch)
    cy, sy, cp, sp = math.cos(ay), math.sin(ay), math.cos(ap), math.sin(ap)
    light = np.array([0.35, 0.8, -0.45])
    light /= np.linalg.norm(light)
    allp = np.concatenate([p[2] for p in parts])
    centre = (allp.max(0) + allp.min(0)) / 2
    span = (allp.max(0) - allp.min(0)).max()
    ah, aw, _ = atlas.shape
    n = size * ss
    img = np.empty((n, n, 3), np.float32)
    img[:] = np.array([196, 206, 214], np.float32) / 255.0
    zbuf = np.full((n, n), np.inf, np.float32)
    k = n * 0.9 / span
    for name, kind, pos, uv, col, quads, nrm in parts:
        p = pos - centre
        x = p[:, 0] * cy + p[:, 2] * sy
        z = -p[:, 0] * sy + p[:, 2] * cy
        y = p[:, 1] * cp - z * sp
        z = p[:, 1] * sp + z * cp
        sx = n / 2 - x * k
        sy_ = n / 2 - y * k
        tex = atlas[np.clip((uv[:, 1] * ah).astype(int), 0, ah - 1), np.clip((uv[:, 0] * aw).astype(int), 0, aw - 1)] / 255.0
        # a part painted from the atlas (the head's face) is sampled per pixel as the game samples it; the rest are corner colours
        painted = bool(np.any(np.abs(uv - uv[0]) > 1e-4))
        if kind in (2, 3):
            lit = np.full(len(pos), 1.1 if kind == 2 else 1.0)
        else:
            lit = 0.55 + 0.45 * np.clip((nrm @ light) / 1.035, 0, 1)
        vc = np.clip(col * (1.0 if painted else tex) * lit[:, None], 0, 1)
        tris = [quads[:, [0, 1, 2]], quads[:, [0, 2, 3]][quads[:, 3] != quads[:, 2]]]
        for t in np.concatenate(tris):
            xa, ya, za = sx[t], sy_[t], z[t]
            x0, x1 = int(max(0, math.floor(xa.min()))), int(min(n - 1, math.ceil(xa.max())))
            y0, y1 = int(max(0, math.floor(ya.min()))), int(min(n - 1, math.ceil(ya.max())))
            if x1 < x0 or y1 < y0:
                continue
            area = (xa[1] - xa[0]) * (ya[2] - ya[0]) - (ya[1] - ya[0]) * (xa[2] - xa[0])
            if abs(area) < 1e-9:
                continue
            gx, gy = np.meshgrid(np.arange(x0, x1 + 1) + 0.5, np.arange(y0, y1 + 1) + 0.5)
            w0 = ((xa[1] - gx) * (ya[2] - gy) - (ya[1] - gy) * (xa[2] - gx)) / area
            w1 = ((xa[2] - gx) * (ya[0] - gy) - (ya[2] - gy) * (xa[0] - gx)) / area
            w2 = 1.0 - w0 - w1
            inside = (w0 >= 0) & (w1 >= 0) & (w2 >= 0)
            if not inside.any():
                continue
            zz = w0 * za[0] + w1 * za[1] + w2 * za[2]
            zb = zbuf[y0:y1 + 1, x0:x1 + 1]
            m = inside & (zz < zb)
            if not m.any():
                continue
            zb[m] = zz[m]
            c = w0[..., None] * vc[t[0]] + w1[..., None] * vc[t[1]] + w2[..., None] * vc[t[2]]
            if painted:
                u_ = w0 * uv[t[0], 0] + w1 * uv[t[1], 0] + w2 * uv[t[2], 0]
                v_ = w0 * uv[t[0], 1] + w1 * uv[t[1], 1] + w2 * uv[t[2], 1]
                c = c * atlas[np.clip((v_ * ah).astype(int), 0, ah - 1), np.clip((u_ * aw).astype(int), 0, aw - 1)] / 255.0
            img[y0:y1 + 1, x0:x1 + 1][m] = c[m]
    out = (np.clip(img, 0, 1) * 255).astype(np.uint8).reshape(size, ss, size, ss, 3).mean(axis=(1, 3)).astype(np.uint8)
    return Image.fromarray(out)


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
