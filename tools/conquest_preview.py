#!/usr/bin/env python3
# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""Conquest of the Sea (soru/ConquestMesh; 5.3.7's drill) off-game, as the game draws it (debugQuads: alpha blended, sorted far to near),
over a sea, a player-sized post at the thrower's place, from four views (behind the thrower, the side, above, from its point back).
Usage: python3 tools/conquest_preview.py --classes <compile of src/main/java> out.png radius ages(comma)"""
import math, os, subprocess, sys
import numpy as np
from PIL import Image, ImageDraw

W, H = 400, 300
HEAD = np.array([0.0, 1.5, 6.0])


ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))


def compiled(classes):
    out = os.path.join(classes, "..", "conquest_preview")
    os.makedirs(out, exist_ok=True)
    subprocess.run(["javac", "-proc:none", "-cp", classes, "-d", out, os.path.join(ROOT, "tools", "preview", "ConquestDump.java")],
                   check=True, capture_output=True)
    return out + os.pathsep + classes


def dump(cp, radius, age, eye):
    text = subprocess.run(["java", "-cp", cp, "ConquestDump", str(radius), str(age), *map(str, eye)], check=True,
                          capture_output=True, text=True).stdout
    quads = []
    for line in text.splitlines():
        v = line.split()
        xyz = np.array([float(x) for x in v[:12]]).reshape(4, 3)
        cols = np.array([[(int(c) >> 16 & 255) / 255, (int(c) >> 8 & 255) / 255, (int(c) & 255) / 255, (int(c) >> 24 & 255) / 255]
                         for c in v[12:16]])
        quads.append((xyz, cols))
    return quads


def post(eye):
    """The thrower: a dark post 0.6 wide and 1.8 tall at the origin (camera-relative, as the dump's quads are)."""
    e = np.array(eye, float)
    out = []
    for (a, b) in (((-0.3, -0.3), (0.3, -0.3)), ((0.3, -0.3), (0.3, 0.3)), ((0.3, 0.3), (-0.3, 0.3)), ((-0.3, 0.3), (-0.3, -0.3))):
        xyz = np.array([[a[0], 0.0, a[1]], [b[0], 0.0, b[1]], [b[0], 1.8, b[1]], [a[0], 1.8, a[1]]]) - e
        out.append((xyz, np.array([[0.15, 0.12, 0.1, 1.0]] * 4)))
    return out


def camera(eye, target):
    f = np.array(target, float) - eye
    f /= np.linalg.norm(f)
    r = np.cross(f, [0, 1, 0]); r /= np.linalg.norm(r)
    return np.array(eye, float), f, r, np.cross(r, f)


def project(cam, p):
    eye, f, r, u = cam
    q = p - eye
    z = q @ f
    k = (H / 2) / math.tan(math.radians(35))
    return np.array([W / 2 + (q @ r) * k / z, H / 2 - (q @ u) * k / z, z])


def tri(img, pts, cols):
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
    ok = (l0 >= 0) & (l1 >= 0) & (l2 >= 0)
    col = l0[..., None] * cols[0] + l1[..., None] * cols[1] + l2[..., None] * cols[2]
    reg = img[y0:y1 + 1, x0:x1 + 1]
    a = (col[..., 3] * ok)[..., None]
    reg[:] = reg * (1 - a) + col[..., :3] * a


def render(quads, cam, label):
    img = np.zeros((H, W, 3))
    img[:] = (0.45, 0.85, 0.9)
    horizon = project(cam, cam[0] + np.array([cam[1][0], 0, cam[1][2]]) * 1000.0 - np.array([0, cam[0][1], 0]))[1]
    img[int(max(0, min(H, horizon))):] = (0.16, 0.55, 0.55)
    eye = cam[0]
    order = sorted(quads, key=lambda q: -((q[0].mean(axis=0) - eye) @ (q[0].mean(axis=0) - eye)))
    for xyz, cols in order:
        p = np.array([project(cam, v) for v in xyz])
        if (p[:, 2] < 0.05).any():
            continue
        tri(img, p[[0, 1, 2]], cols[[0, 1, 2]])
        tri(img, p[[0, 2, 3]], cols[[0, 2, 3]])
    im = Image.fromarray((np.clip(img, 0, 1) * 255).astype(np.uint8))
    ImageDraw.Draw(im).text((5, 5), label, fill=(0, 0, 0))
    return im


def main():
    if len(sys.argv) != 6 or sys.argv[1] != "--classes":
        raise SystemExit(__doc__)
    cp = compiled(sys.argv[2])
    out, radius, ages = sys.argv[3], float(sys.argv[4]), [float(a) for a in sys.argv[5].split(",")]
    what = "drill"
    views = {"thrower": ([1.2, 3.0, -6.0], [0, 2.0, 12.0]), "side": ([26.0, 6.0, 14.0], [0, 2.0, 16.0]),
             "above": ([14.0, 30.0, 4.0], [0, 1.5, 18.0]), "far": ([4.0, 3.5, 52.0], [0, 2.0, 10.0])}
    sheet = Image.new("RGB", (W * len(ages), H * len(views)))
    for j, (name, (eye, tgt)) in enumerate(views.items()):
        cam = camera(np.array(eye, float), tgt)
        for i, age in enumerate(ages):
            sheet.paste(render(dump(cp, radius, age, eye) + post(eye), cam, f"{what} {name} t={age}"), (i * W, j * H))
    sheet.save(out)


if __name__ == "__main__":
    main()
