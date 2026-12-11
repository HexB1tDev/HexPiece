#!/usr/bin/env python3
# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""4.4.0: a Minecraft block model (assets/<ns>/models/block/*.json: elements, their rotations, faces, uvs, textures) drawn as the game
draws it (each face its texture, nearest-texel, the game's face shading: up 1.0, down 0.5, north/south 0.8, east/west 0.6; a depth
buffer), from any side: to judge a block's model without the game (the Ship's Helm).

Vanilla textures cannot ship with the mod: give a folder holding the ones the model names (minecraft:block/<name> -> DIR/<name>.png; for a
preview they can be fetched from the InventivetalentDev/minecraft-assets 1.20.1 branch on GitHub raw into the scratchpad, never committed).

Usage: python3 tools/block_model_view.py MODEL.json TEXTURE_DIR OUT.png [--views=yaw:pitch[:y],...] [--size=N] [--y-rot=DEG]
(a view's y: the blockstate's own y turn for that view, as "facing=east": y 90; --y-rot sets it for every view)
"""
import json
import math
import os
import sys

import numpy as np
from PIL import Image

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
SHADE = {"up": 1.0, "down": 0.5, "north": 0.8, "south": 0.8, "east": 0.6, "west": 0.6}
BACK = (54, 58, 66)


def corners(face, f, t):
    """A face's four corners (top-left, top-right, bottom-right, bottom-left as seen from outside) in model px."""
    (x0, y0, z0), (x1, y1, z1) = f, t
    return {
        "north": [(x1, y1, z0), (x0, y1, z0), (x0, y0, z0), (x1, y0, z0)],
        "south": [(x0, y1, z1), (x1, y1, z1), (x1, y0, z1), (x0, y0, z1)],
        "west": [(x0, y1, z0), (x0, y1, z1), (x0, y0, z1), (x0, y0, z0)],
        "east": [(x1, y1, z1), (x1, y1, z0), (x1, y0, z0), (x1, y0, z1)],
        "up": [(x0, y1, z0), (x1, y1, z0), (x1, y1, z1), (x0, y1, z1)],
        "down": [(x0, y0, z1), (x1, y0, z1), (x1, y0, z0), (x0, y0, z0)],
    }[face]


def default_uv(face, f, t):
    """The game's own uv for a face with none given (BlockElement.uvsByFace)."""
    (x0, y0, z0), (x1, y1, z1) = f, t
    return {
        "down": [x0, 16 - z1, x1, 16 - z0],
        "up": [x0, z0, x1, z1],
        "north": [16 - x1, 16 - y1, 16 - x0, 16 - y0],
        "south": [x0, 16 - y1, x1, 16 - y0],
        "west": [z0, 16 - y1, z1, 16 - y0],
        "east": [16 - z1, 16 - y1, 16 - z0, 16 - y0],
    }[face]


def rotate(p, rot):
    """An element's rotation (origin, axis, angle in degrees) applied to a point."""
    if not rot:
        return p
    o = np.array(rot["origin"], float)
    a = math.radians(rot["angle"])
    c, s = math.cos(a), math.sin(a)
    v = np.array(p, float) - o
    x, y, z = v
    if rot["axis"] == "x":
        v = np.array([x, y * c - z * s, y * s + z * c])
    elif rot["axis"] == "y":
        v = np.array([x * c + z * s, y, -x * s + z * c])
    else:
        v = np.array([x * c - y * s, x * s + y * c, z])
    return v + o


def load(model_path, tex_dir):
    model = json.load(open(model_path))
    textures = dict(model.get("textures", {}))
    images = {}

    def image(ref):
        while ref.startswith("#"):
            ref = textures[ref[1:]]
        name = ref.split(":")[-1].split("/")[-1]
        if name not in images:
            images[name] = np.asarray(Image.open(os.path.join(tex_dir, name + ".png")).convert("RGBA"), float) / 255.0
        return images[name]

    faces = []
    for e in model["elements"]:
        f, t = e["from"], e["to"]
        for name, face in e["faces"].items():
            uv = face.get("uv") or default_uv(name, f, t)
            pts = [rotate(p, e.get("rotation")) for p in corners(name, f, t)]
            u0, v0, u1, v1 = uv
            uvs = [(u0, v0), (u1, v0), (u1, v1), (u0, v1)]
            k = (face.get("rotation", 0) // 90) % 4
            uvs = uvs[k:] + uvs[:k]
            normal = np.cross(np.array(pts[1]) - pts[0], np.array(pts[3]) - pts[0])
            faces.append((np.array(pts), uvs, image(face["texture"]), SHADE[name], normal))
    return faces


def render(faces, yaw, pitch, size, y_rot=0.0):
    """An orthographic view: the block turned by its blockstate's y, then seen from yaw (degrees about +Y) and pitch (down)."""
    ss = 2
    n = size * ss
    img = np.zeros((n, n, 3))
    img[:] = np.array(BACK) / 255.0
    depth = np.full((n, n), -1e9)
    yr = math.radians(-y_rot)
    a, b = math.radians(yaw), math.radians(pitch)
    # the view: world -> camera (x right, y up, z toward the eye)
    ry = np.array([[math.cos(a), 0, -math.sin(a)], [0, 1, 0], [math.sin(a), 0, math.cos(a)]])
    rx = np.array([[1, 0, 0], [0, math.cos(b), -math.sin(b)], [0, math.sin(b), math.cos(b)]])
    by = np.array([[math.cos(yr), 0, math.sin(yr)], [0, 1, 0], [-math.sin(yr), 0, math.cos(yr)]])
    view = rx @ ry
    scale = n / 26.0
    for pts, uvs, tex, shade, normal in faces:
        p = (pts - 8.0) @ by.T @ view.T
        nn = normal @ by.T @ view.T
        if nn[2] <= 0:
            continue  # the game culls back faces
        sx = p[:, 0] * scale + n / 2
        sy = -p[:, 1] * scale + n / 2
        for tri in ((0, 1, 2), (0, 2, 3)):
            xs, ys = sx[list(tri)], sy[list(tri)]
            x0, x1 = int(max(0, math.floor(xs.min()))), int(min(n - 1, math.ceil(xs.max())))
            y0, y1 = int(max(0, math.floor(ys.min()))), int(min(n - 1, math.ceil(ys.max())))
            if x1 < x0 or y1 < y0:
                continue
            gx, gy = np.meshgrid(np.arange(x0, x1 + 1) + 0.5, np.arange(y0, y1 + 1) + 0.5)
            (ax, ay), (bx, by_), (cx, cy) = zip(xs, ys)
            den = (by_ - cy) * (ax - cx) + (cx - bx) * (ay - cy)
            if abs(den) < 1e-9:
                continue
            w0 = ((by_ - cy) * (gx - cx) + (cx - bx) * (gy - cy)) / den
            w1 = ((cy - ay) * (gx - cx) + (ax - cx) * (gy - cy)) / den
            w2 = 1 - w0 - w1
            inside = (w0 >= -1e-6) & (w1 >= -1e-6) & (w2 >= -1e-6)
            if not inside.any():
                continue
            z = w0 * p[tri[0], 2] + w1 * p[tri[1], 2] + w2 * p[tri[2], 2]
            u = w0 * uvs[tri[0]][0] + w1 * uvs[tri[1]][0] + w2 * uvs[tri[2]][0]
            v = w0 * uvs[tri[0]][1] + w1 * uvs[tri[1]][1] + w2 * uvs[tri[2]][1]
            h, w = tex.shape[:2]
            tu = np.clip((u / 16.0 * w).astype(int), 0, w - 1)
            tv = np.clip((v / 16.0 * h).astype(int), 0, h - 1)
            col = tex[tv, tu]
            ok = inside & (col[..., 3] > 0.1)
            sub = depth[y0:y1 + 1, x0:x1 + 1]
            ok &= z > sub
            sub[ok] = z[ok]
            img[y0:y1 + 1, x0:x1 + 1][ok] = col[..., :3][ok] * shade
    out = Image.fromarray((np.clip(img, 0, 1) * 255).astype(np.uint8))
    return out.resize((size, size), Image.LANCZOS)


def main():
    args = sys.argv[1:]
    if len(args) < 3:
        print(__doc__)
        sys.exit(1)
    model, tex_dir, out = args[:3]
    views = [(35, 30), (0, 0), (90, 0), (215, 25), (0, 89)]
    size = 320
    y_rot = 0.0
    for a in args[3:]:
        if a.startswith("--views="):
            views = [tuple(float(x) for x in v.split(":")) for v in a[8:].split(",")]
        elif a.startswith("--size="):
            size = int(a[7:])
        elif a.startswith("--y-rot="):
            y_rot = float(a[8:])
    faces = load(model, tex_dir)
    sheet = Image.new("RGB", (size * len(views), size), BACK)
    for i, view in enumerate(views):
        yaw, pitch = view[0], view[1]
        sheet.paste(render(faces, yaw, pitch, size, view[2] if len(view) > 2 else y_rot), (i * size, 0))
    sheet.save(out)
    print(out)


if __name__ == "__main__":
    main()
