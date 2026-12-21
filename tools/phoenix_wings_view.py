#!/usr/bin/env python3
# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""The Tori Tori no Mi's half form in flight drawn as the game draws it (client/phoenix/PhoenixFx.wings and PhoenixFlight): HexB1tDev's
model's wings laid down the player's arms, each arm turned by phoenix/SemiFlight.wing for the body's lean and the moment of the beat, the
tails on the lower back, the whole body leaned along its flight about the middle of the body (PhoenixFlight.lean). Blocks, +Y up, the
front toward -Z, the feet at the origin; the player's figure without its arms (the form hides them).

Usage: python3 tools/phoenix_wings_view.py OUT.png lean:beat:pace [lean:beat:pace ...] [--views=front,behind,side,top] [--classes=DIR]
       (each moment a column, each view a row)
"""
import io
import json
import os
import subprocess
import sys

import numpy as np
from PIL import Image, ImageDraw

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import fleet_view  # noqa: E402
import phoenix_pack  # noqa: E402
import phoenix_view  # noqa: E402

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
fleet_view.VIEWS.setdefault("behind", (0, 18))
fleet_view.VIEWS.setdefault("front", (180, 12))
fleet_view.VIEWS.setdefault("side", (-90, 8))
fleet_view.VIEWS.setdefault("chase", (0, 32))
fleet_view.VIEWS.setdefault("ahead", (180, 32))
# the wings' root on the arm (pixels, GeckoLib's frame: the geo's x mirrored; PhoenixRig.ARM_WING_ROOT); the tails' comes from the dump
# (PhoenixRules.semiTailRoot)
ARM_WING_ROOT = np.array([5.4, 32.0, -5.7])
ARM_PIVOT = {"right": np.array([-5.0, 2.0, 0.0]), "left": np.array([5.0, 2.0, 0.0])}
PIVOT = 0.9


def rx(a):
    c, s = np.cos(a), np.sin(a)
    return np.array([[1, 0, 0], [0, c, -s], [0, s, c]])


def ry(a):
    c, s = np.cos(a), np.sin(a)
    return np.array([[c, 0, s], [0, 1, 0], [-s, 0, c]])


def rz(a):
    c, s = np.cos(a), np.sin(a)
    return np.array([[c, -s, 0], [s, c, 0], [0, 0, 1]])


FLIP = np.diag([-1.0, -1.0, 1.0])


def dump(classes, moments):
    preview = os.path.join(ROOT, "build", "preview", "phoenix-wings")
    os.makedirs(preview, exist_ok=True)
    subprocess.run(["javac", "-nowarn", "-cp", classes, "-d", preview, os.path.join(ROOT, "tools", "preview", "PhoenixWingDump.java")],
                   check=True)
    res = phoenix_pack.write(os.path.join(ROOT, "build", "preview", "phoenix-res"))
    out = subprocess.run(["java", "-cp", os.pathsep.join((preview, classes, res)), "PhoenixWingDump", "0"] + moments, check=True,
                         capture_output=True, text=True, cwd=ROOT).stdout
    bones, drawn, arms, k = {}, {"right": [], "left": [], "tails": []}, [], None
    for line in out.splitlines():
        p = line.split()
        if p[0] == "B":
            bones[p[1]] = [float(x) for x in p[2:]]
        elif p[0] == "D":
            drawn[p[1]].append(p[2])
        elif p[0] == "A":
            arms.append([float(x) for x in p[1:]])
        elif p[0] == "K":
            k = [float(x) for x in p[1:]]
    return bones, drawn, arms, k


def part_faces(geo, tex, bones, names):
    hidden = [b["name"] for b in geo["bones"] if b["name"] not in names and not any(
        d for d in names if phoenix_view._ancestor(geo, b["name"], d))]
    g = dict(geo)
    g["bones"] = [dict(b, cubes=[]) if b["name"] not in names else b for b in geo["bones"] if b["name"] not in hidden]
    return fleet_view.triangles(g, tex, bones, (), 0)


def to_world(v_model, lean):
    """A point of the player's model frame (blocks, y down, front -z) to the world (the renderer's flip and size, then the lean)."""
    w = FLIP @ (0.9375 * (v_model + np.array([0.0, -1.501, 0.0])))
    q = w - np.array([0.0, PIVOT, 0.0])
    return rx(-np.radians(lean)) @ q + np.array([0.0, PIVOT, 0.0])


def placed(faces, chain, lean):
    out = []
    for quad, colour, normal in faces:
        pts = np.array([to_world(chain(p), lean) for p in quad])
        n = to_world(chain(quad[0] + normal), lean) - pts[0]
        out.append((pts, colour, n / max(1e-9, np.linalg.norm(n))))
    return out


def figure(lean):
    """The player's figure (no arms) leaned with the body."""
    faces = []
    for lo, hi, colour in phoenix_view.FIGURE:
        if lo[0] in (4, -8):
            continue
        for quad, c, n in box(lo, hi, colour):
            pts = np.array([rx(-np.radians(lean)) @ (p - [0, PIVOT, 0]) + [0, PIVOT, 0] for p in quad])
            faces.append((pts, c, rx(-np.radians(lean)) @ n))
    return faces


def box(lo, hi, colour):
    k = 0.9375 / 16.0
    lo = np.array(lo, float) * k
    hi = np.array(hi, float) * k
    x0, y0, z0 = lo
    x1, y1, z1 = hi
    quads = [((x0, y0, z0), (x1, y0, z0), (x1, y1, z0), (x0, y1, z0), (0, 0, -1)),
             ((x0, y0, z1), (x1, y0, z1), (x1, y1, z1), (x0, y1, z1), (0, 0, 1)),
             ((x0, y0, z0), (x0, y0, z1), (x0, y1, z1), (x0, y1, z0), (-1, 0, 0)),
             ((x1, y0, z0), (x1, y0, z1), (x1, y1, z1), (x1, y1, z0), (1, 0, 0)),
             ((x0, y1, z0), (x1, y1, z0), (x1, y1, z1), (x0, y1, z1), (0, 1, 0)),
             ((x0, y0, z0), (x1, y0, z0), (x1, y0, z1), (x0, y0, z1), (0, -1, 0))]
    return [(np.array([a, b, c, d]), colour, np.array(n, float)) for a, b, c, d, n in quads]


def scene(geo, tex, bones, drawn, arm, k):
    lean, beat, pace, ax, ay, az = arm
    scale, out_px, down_px, tail_down, tail_back, turn = k[:6]
    tail_root = np.array(k[6:9]) / 16.0
    faces = figure(lean)
    for side in ("right", "left"):
        right = side == "right"
        root = ARM_WING_ROOT * ([1, 1, 1] if right else [-1, 1, 1]) / 16.0
        t = np.radians(-turn if right else turn)
        sgn = 1.0 if right else -1.0
        r_arm = rz(sgn * az) @ ry(sgn * ay) @ rx(ax)
        offset = np.array([(-out_px if right else out_px) / 16.0, down_px / 16.0, 0.0])
        pivot = ARM_PIVOT[side] / 16.0

        def chain(v, root=root, t=t, r_arm=r_arm, offset=offset, pivot=pivot):
            a = FLIP @ (rz(t) @ (scale * (v - root)))
            return r_arm @ (a + offset) + pivot
        faces += placed(part_faces(geo, tex, bones, drawn[side]), chain, lean)
    def tails(v):
        # rooted on the lower back and turned about that root against the lean (PhoenixFx.wings)
        return rx(-np.radians(lean)) @ (FLIP @ (scale * (v - tail_root))) + np.array([0.0, tail_down / 16.0, tail_back / 16.0])
    faces += placed(part_faces(geo, tex, bones, drawn["tails"]), tails, lean)
    return faces


def main():
    args = [a for a in sys.argv[1:] if not a.startswith("--")]
    opts = dict(a[2:].split("=", 1) for a in sys.argv[1:] if a.startswith("--") and "=" in a)
    out, moments = args[0], args[1:]
    views = opts.get("views", "front,behind,side,top").split(",")
    classes = opts.get("classes", os.path.join(ROOT, "build", "classes"))
    files = phoenix_pack.assets()
    geo = json.loads(files[phoenix_pack.GEO])["minecraft:geometry"][0]
    tex = np.asarray(Image.open(io.BytesIO(files[phoenix_pack.TEXTURE])).convert("RGBA")).astype(np.float32) / 255.0
    bones, drawn, arms, k = dump(classes, moments)
    tw, th = (int(x) for x in opts.get("tile", "360x300").split("x"))
    sheet = Image.new("RGB", (tw * len(arms), th * len(views)), (255, 255, 255))
    for c, arm in enumerate(arms):
        fs = scene(geo, tex, bones, drawn, arm, k)
        for r, v in enumerate(views):
            tile = fleet_view.render(fs, [], v, size=(tw, th))
            ImageDraw.Draw(tile).text((6, 4), f"{v} lean {arm[0]:g} beat {arm[1]:g} pace {arm[2]:g}", fill=(0, 0, 0))
            sheet.paste(tile, (c * tw, r * th))
    sheet.save(out)
    print(out)


if __name__ == "__main__":
    main()
