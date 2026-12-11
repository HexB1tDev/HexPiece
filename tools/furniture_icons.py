#!/usr/bin/env python3
# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""5.1.5: the cabin collection's furniture as inventory icons (the owner's input/fleet/addon/HexPiece_Cabin_Collection.zip): each item's
GeckoLib model drawn with its own texture (textures/dockyard.png) from three-quarters front, as GeckoLib lays it (its BakedModelFactory
and GeoQuad, 1.20.1 Forge sources: x mirrored, each face's vertices and UV corners in GeckoLib's order, a cube's rotation about its pivot
Z then Y then X with x and y negated), z-buffered, shaded by a fixed sun, drawn at 4x and brought down to 64 x 64.

Usage (from build.py): icon_png(geo_json_bytes, texture_rgba_image) -> PNG bytes.
   or: python3 tools/furniture_icons.py OUT_DIR   (every item of the collection, and a contact sheet OUT_DIR/sheet.png)
"""
import io
import json
import math
import os
import sys
import zipfile

import numpy as np
from PIL import Image

SIZE = 64
SCALE = 4


def rot_matrix(rx, ry, rz):
    """GeckoLib's cube rotation: (-x, -y, z) degrees, applied Z then Y then X (M = Rz Ry Rx)."""
    ax, ay, az = math.radians(-rx), math.radians(-ry), math.radians(rz)
    cx, sx, cy, sy, cz, sz = math.cos(ax), math.sin(ax), math.cos(ay), math.sin(ay), math.cos(az), math.sin(az)
    Rx = np.array([[1, 0, 0], [0, cx, -sx], [0, sx, cx]])
    Ry = np.array([[cy, 0, sy], [0, 1, 0], [-sy, 0, cy]])
    Rz = np.array([[cz, -sz, 0], [sz, cz, 0], [0, 0, 1]])
    return Rz @ Ry @ Rx


def faces(cube):
    """A cube's faces as GeckoLib builds them: (direction, 4 vertices (Java space, blocks), 4 uv corners (pixels))."""
    o = cube["origin"]
    s = cube["size"]
    inflate = cube.get("inflate", 0) / 16.0
    x0 = -(o[0] + s[0]) / 16.0 - inflate
    x1 = x0 + s[0] / 16.0 + 2 * inflate
    y0 = o[1] / 16.0 - inflate
    y1 = y0 + s[1] / 16.0 + 2 * inflate
    z0 = o[2] / 16.0 - inflate
    z1 = z0 + s[2] / 16.0 + 2 * inflate
    blb, brb, tlb, trb = (x0, y0, z0), (x0, y0, z1), (x0, y1, z0), (x0, y1, z1)
    tlf, trf, blf, brf = (x1, y1, z0), (x1, y1, z1), (x1, y0, z0), (x1, y0, z1)
    quads = {
        "west": [trb, tlb, blb, brb], "east": [tlf, trf, brf, blf], "north": [tlb, tlf, blf, blb],
        "south": [trf, trb, brb, brf], "up": [trb, trf, tlf, tlb], "down": [blb, blf, brf, brb],
    }
    normals = {"west": (-1, 0, 0), "east": (1, 0, 0), "north": (0, 0, -1), "south": (0, 0, 1), "up": (0, 1, 0), "down": (0, -1, 0)}
    rot = cube.get("rotation")
    m = rot_matrix(*rot) if rot else None
    pivot = cube.get("pivot", [0, 0, 0])
    p = np.array([-pivot[0] / 16.0, pivot[1] / 16.0, pivot[2] / 16.0])
    out = []
    for name, uvf in (cube.get("uv") or {}).items():
        if not isinstance(uvf, dict) or name not in quads:
            continue
        u, v = uvf["uv"]
        us, vs = uvf["uv_size"]
        uvs = [(u + us, v), (u, v), (u, v + vs), (u + us, v + vs)]
        verts = np.array(quads[name], dtype=float)
        n = np.array(normals[name], dtype=float)
        if m is not None:
            verts = (verts - p) @ m.T + p
            n = m @ n
        out.append((verts, uvs, n))
    return out


def render(geo, tex, size=SIZE, scale=SCALE):
    """The model drawn three-quarters front, size x size RGBA: its front (the collection's pieces face north, -z: a stove's door, a
    chest's lock, a chair's seat before its back) toward the eye, a side and its top seen. (5.1.9: till then the eye stood behind
    every piece, its back drawn.)"""
    g = geo["minecraft:geometry"][0]
    tw = g["description"].get("texture_width", tex.width)
    th = g["description"].get("texture_height", tex.height)
    t = np.asarray(tex.convert("RGBA")).astype(np.float32)
    yaw, pitch = math.radians(145.0), math.radians(28.0)
    # camera: right and up in model space; the eye looks along -fwd
    fwd = np.array([math.sin(yaw) * math.cos(pitch), math.sin(pitch), math.cos(yaw) * math.cos(pitch)])
    right = np.cross(np.array([0.0, 1.0, 0.0]), fwd)
    right /= np.linalg.norm(right)
    up = np.cross(fwd, right)
    sun = np.array([0.45, 0.85, 0.6])
    sun /= np.linalg.norm(sun)
    tris = []
    for bone in g["bones"]:
        for cube in bone.get("cubes", []):
            for verts, uvs, n in faces(cube):
                if np.dot(n, fwd) <= 0:
                    continue  # facing away
                light = 0.55 + 0.45 * max(0.0, float(np.dot(n, sun)))
                tris.append((verts, uvs, light))
    if not tris:
        return Image.new("RGBA", (size, size))
    pts = np.concatenate([v for v, _, _ in tris])
    sx = pts @ right
    sy = pts @ up
    span = max(sx.max() - sx.min(), sy.max() - sy.min()) * 1.08
    W = size * scale
    k = W / span
    cxm = (sx.max() + sx.min()) / 2
    cym = (sy.max() + sy.min()) / 2
    img = np.zeros((W, W, 4), np.float32)
    depth = np.full((W, W), -1e9)
    for verts, uvs, light in tris:
        P = np.c_[(verts @ right - cxm) * k + W / 2, -(verts @ up - cym) * k + W / 2]
        D = verts @ fwd
        for a, b, c in ((0, 1, 2), (0, 2, 3)):
            tri = P[[a, b, c]]
            x0, y0 = np.floor(tri.min(0)).astype(int)
            x1, y1 = np.ceil(tri.max(0)).astype(int)
            x0, y0, x1, y1 = max(x0, 0), max(y0, 0), min(x1, W - 1), min(y1, W - 1)
            if x1 < x0 or y1 < y0:
                continue
            xs, ys = np.meshgrid(np.arange(x0, x1 + 1) + 0.5, np.arange(y0, y1 + 1) + 0.5)
            (ax_, ay_), (bx, by), (cx_, cy_) = tri
            den = (by - cy_) * (ax_ - cx_) + (cx_ - bx) * (ay_ - cy_)
            if abs(den) < 1e-9:
                continue
            l1 = ((by - cy_) * (xs - cx_) + (cx_ - bx) * (ys - cy_)) / den
            l2 = ((cy_ - ay_) * (xs - cx_) + (ax_ - cx_) * (ys - cy_)) / den
            l3 = 1 - l1 - l2
            inside = (l1 >= -1e-6) & (l2 >= -1e-6) & (l3 >= -1e-6)
            if not inside.any():
                continue
            d = l1 * D[a] + l2 * D[b] + l3 * D[c]
            u = l1 * uvs[a][0] + l2 * uvs[b][0] + l3 * uvs[c][0]
            v = l1 * uvs[a][1] + l2 * uvs[b][1] + l3 * uvs[c][1]
            tu = np.clip((u / tw * t.shape[1]).astype(int), 0, t.shape[1] - 1)
            tv = np.clip((v / th * t.shape[0]).astype(int), 0, t.shape[0] - 1)
            col = t[tv, tu]
            win = inside & (col[..., 3] > 8) & (d > depth[y0:y1 + 1, x0:x1 + 1])
            region = img[y0:y1 + 1, x0:x1 + 1]
            region[win, :3] = col[win, :3] * light
            region[win, 3] = 255
            depth[y0:y1 + 1, x0:x1 + 1][win] = d[win]
    big = Image.fromarray(np.clip(img, 0, 255).astype(np.uint8), "RGBA")
    return big.resize((size, size), Image.BOX)


def icon_png(geo_bytes, tex):
    out = io.BytesIO()
    render(json.loads(geo_bytes), tex).save(out, "PNG")
    return out.getvalue()


def main():
    root = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
    out = sys.argv[1]
    os.makedirs(out, exist_ok=True)
    with zipfile.ZipFile(os.path.join(root, "input", "fleet", "addon", "HexPiece_Cabin_Collection.zip")) as z:
        tex = Image.open(io.BytesIO(z.read("assets/hexpiece/textures/dockyard.png")))
        items = json.loads(z.read("data/hexpiece/dockyard/items.json"))
        icons = []
        for it in items:
            geo = z.read("assets/hexpiece/geo/dockyard/" + it["id"] + ".geo.json")
            im = render(json.loads(geo), tex)
            im.save(os.path.join(out, it["id"] + ".png"))
            icons.append(im)
    cols = 10
    sheet = Image.new("RGBA", (cols * 68, ((len(icons) + cols - 1) // cols) * 68), (70, 70, 70, 255))
    for i, im in enumerate(icons):
        sheet.alpha_composite(im, ((i % cols) * 68 + 2, (i // cols) * 68 + 2))
    sheet.save(os.path.join(out, "sheet.png"))


if __name__ == "__main__":
    main()
