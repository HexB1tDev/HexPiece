#!/usr/bin/env python3
"""5.3.3: Napoleon's slash (sword/CrescentCut) rendered off-game as the game draws it (tools/preview/CrescentDump: the same quads):
alpha blended, sorted far to near, depth tested against the one struck (a plain player figure), from the striker's eye, the side
and three-quarters, over its life. Usage: python3 tools/crescent_preview.py --classes <compile of src/main/java> out.png [colourHex]
"""
import argparse
import math
import os
import subprocess
import sys

import numpy as np
from PIL import Image, ImageDraw

W, H = 420, 360
AGES = [0.6, 1.3, 2.2, 4.5, 6.5, 8.2]
SKY, GRASS = (0.55, 0.68, 0.85), (0.36, 0.52, 0.28)
# the one struck: legs, body, arms and head as boxes (blocks), the player model's own proportions
FIGURE = [((-0.25, 0.0, -0.125), (0.25, 0.75, 0.125), (0.24, 0.26, 0.48)),
          ((-0.25, 0.75, -0.125), (0.25, 1.5, 0.125), (0.0, 0.62, 0.62)),
          ((-0.5, 0.75, -0.125), (-0.25, 1.5, 0.125), (0.78, 0.6, 0.47)),
          ((0.25, 0.75, -0.125), (0.5, 1.5, 0.125), (0.78, 0.6, 0.47)),
          ((-0.25, 1.5, -0.25), (0.25, 2.0, 0.25), (0.78, 0.6, 0.47))]


def dump(classes, colour, height):
    root = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
    out = os.path.join(classes, "..", "crescent_preview")
    os.makedirs(out, exist_ok=True)
    subprocess.run(["javac", "-proc:none", "-cp", classes, "-d", out, os.path.join(root, "tools", "preview", "CrescentDump.java")],
                   check=True)
    text = subprocess.run(["java", "-cp", out + os.pathsep + classes, "CrescentDump", colour, str(height)] + [str(a) for a in AGES],
                          check=True, capture_output=True, text=True).stdout
    frames, cur = [], None
    for line in text.splitlines():
        if line.startswith("t "):
            cur = []
            frames.append(cur)
            continue
        v = line.split()
        xyz = np.array([float(x) for x in v[:12]]).reshape(4, 3)
        cols = []
        for c in v[12:16]:
            c = int(c)
            cols.append(((c >> 16 & 255) / 255, (c >> 8 & 255) / 255, (c & 255) / 255, (c >> 24 & 255) / 255))
        cur.append((xyz, np.array(cols)))
    return frames


def camera(eye, target):
    f = np.array(target, float) - eye
    f /= np.linalg.norm(f)
    r = np.cross(f, [0, 1, 0])
    r /= np.linalg.norm(r)
    return np.array(eye, float), f, r, np.cross(r, f)


def project(cam, p):
    eye, f, r, u = cam
    q = p - eye
    z = q @ f
    k = (H / 2) / math.tan(math.radians(35))
    return np.array([W / 2 + (q @ r) * k / z, H / 2 - (q @ u) * k / z, z])


def triangle(img, zbuf, pts, cols, write):
    xs, ys = pts[:, 0], pts[:, 1]
    x0, x1 = int(max(0, math.floor(xs.min()))), int(min(W - 1, math.ceil(xs.max())))
    y0, y1 = int(max(0, math.floor(ys.min()))), int(min(H - 1, math.ceil(ys.max())))
    if x1 < x0 or y1 < y0:
        return
    (ax, ay), (bx, by), (cx, cy) = pts[0, :2], pts[1, :2], pts[2, :2]
    den = (by - cy) * (ax - cx) + (cx - bx) * (ay - cy)
    if abs(den) < 1e-9:
        return
    yy, xx = np.mgrid[y0:y1 + 1, x0:x1 + 1] + 0.5
    l0 = ((by - cy) * (xx - cx) + (cx - bx) * (yy - cy)) / den
    l1 = ((cy - ay) * (xx - cx) + (ax - cx) * (yy - cy)) / den
    l2 = 1 - l0 - l1
    inside = (l0 >= 0) & (l1 >= 0) & (l2 >= 0)
    z = l0 * pts[0, 2] + l1 * pts[1, 2] + l2 * pts[2, 2]
    sub = zbuf[y0:y1 + 1, x0:x1 + 1]
    ok = inside & (z < sub)
    col = l0[..., None] * cols[0] + l1[..., None] * cols[1] + l2[..., None] * cols[2]
    reg = img[y0:y1 + 1, x0:x1 + 1]
    a = (col[..., 3] * ok)[..., None]
    reg[:] = reg * (1 - a) + col[..., :3] * a
    if write:
        sub[ok] = z[ok]


def box_quads(lo, hi, rgb):
    (x0, y0, z0), (x1, y1, z1) = lo, hi
    c = [np.array(p, float) for p in ((x0, y0, z0), (x1, y0, z0), (x1, y1, z0), (x0, y1, z0), (x0, y0, z1), (x1, y0, z1), (x1, y1, z1),
                                       (x0, y1, z1))]
    faces = [(0, 1, 2, 3, 0.8), (5, 4, 7, 6, 0.8), (4, 0, 3, 7, 0.6), (1, 5, 6, 2, 0.6), (3, 2, 6, 7, 1.0), (4, 5, 1, 0, 0.5)]
    return [(np.array([c[a], c[b], c[cc], c[d]]), np.array([[*(np.array(rgb) * s), 1.0]] * 4)) for a, b, cc, d, s in faces]


def render(quads, cam, label):
    img = np.zeros((H, W, 3))
    img[:] = SKY
    zbuf = np.full((H, W), 1e9)
    horizon = project(cam, cam[0] + np.array([cam[1][0], 0, cam[1][2]]) * 1000.0)[1]
    img[int(max(0, min(H, horizon))):] = GRASS
    for lo, hi, rgb in FIGURE:
        for xyz, cols in box_quads(lo, hi, rgb):
            p = np.array([project(cam, v) for v in xyz])
            triangle(img, zbuf, p[[0, 1, 2]], cols[[0, 1, 2]], True)
            triangle(img, zbuf, p[[0, 2, 3]], cols[[0, 2, 3]], True)
    order = sorted(quads, key=lambda q: -((q[0].mean(axis=0) - cam[0]) @ cam[1]))
    for xyz, cols in order:
        p = np.array([project(cam, v) for v in xyz])
        if (p[:, 2] < 0.05).any():
            continue
        triangle(img, zbuf, p[[0, 1, 2]], cols[[0, 1, 2]], False)
        triangle(img, zbuf, p[[0, 2, 3]], cols[[0, 2, 3]], False)
    im = Image.fromarray((np.clip(img, 0, 1) * 255).astype(np.uint8))
    ImageDraw.Draw(im).text((6, 6), label, fill=(0, 0, 0))
    return im


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--classes", required=True)
    ap.add_argument("out")
    ap.add_argument("colour", nargs="?", default="0")
    ap.add_argument("--height", type=float, default=1.8)
    args = ap.parse_args()
    frames = dump(args.classes, args.colour, args.height)
    views = {"striker": camera([0.35, 1.75, -3.4], [0, 1.0, 0]), "side": camera([3.6, 1.3, 0.0], [0, 1.0, 0]),
             "three-quarter": camera([2.5, 1.7, -2.6], [0, 1.0, 0])}
    sheet = Image.new("RGB", (W * len(AGES), H * len(views)))
    for j, (name, cam) in enumerate(views.items()):
        for i, (age, quads) in enumerate(zip(AGES, frames)):
            sheet.paste(render(quads, cam, f"{name} t={age}"), (i * W, j * H))
    sheet.save(args.out)


if __name__ == "__main__":
    sys.exit(main())
