#!/usr/bin/env python3
# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""The Tori Tori no Mi, Model: Phoenix drawn as the game draws it: HexB1tDev's GeckoLib model and texture (tools/phoenix_pack.py), its
bones laid by the game's own phoenix/PhoenixRig (run by tools/preview/PhoenixDump.java) and moved by GeckoLib's bone math
(tools/fleet_view.py). The full phoenix at its size in the world beside a player's figure (blocks, +Y up, the front toward -Z, the
feet at the origin); with --semi the half form: the player's figure wearing the model's own wings and tails at the shoulder blades and
the lower back, as client/phoenix/PhoenixClient draws them. Coloured dots are the points the server strikes from (the talon, the beak,
the mouth where Morning Sun gathers, the chest).

Usage: python3 tools/phoenix_view.py OUT.png SECONDS SPEED CLIMB AIR [CLIP TIME [WEIGHT]] [--semi] [--views=bow,port,three,top]
       [--fine=0] [--figure=1] [--frames=CLIP:N] [--classes=DIR]
--frames=CLIP:N draws N moments of CLIP across one row per view (the clip's length shared out), instead of one moment.
"""
import io
import json
import os
import subprocess
import sys

import numpy as np
from PIL import Image, ImageDraw

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import beast_view  # noqa: E402
import fleet_view  # noqa: E402
import phoenix_pack  # noqa: E402

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
fleet_view.VIEWS.setdefault("behind", (0, 18))
fleet_view.VIEWS.setdefault("front", (180, 12))
fleet_view.VIEWS.setdefault("side", (-90, 8))
fleet_view.VIEWS.setdefault("under", (-150, -30))
COLOURS = {"talon": (230, 40, 40), "beak": (250, 210, 30), "mouth": (240, 120, 20), "chest": (40, 220, 60), "root": (200, 60, 230)}
# the player's figure (pixels of its model: x its right, y up from the feet, z toward its back), as the game sizes it (0.9375)
FIGURE = [((-4, 24, -4), (4, 32, 4), (0.86, 0.68, 0.52)),    # head
          ((-4, 12, -2), (4, 24, 2), (0.22, 0.42, 0.72)),     # body
          ((4, 12, -2), (8, 24, 2), (0.86, 0.68, 0.52)),      # right arm
          ((-8, 12, -2), (-4, 24, 2), (0.86, 0.68, 0.52)),    # left arm
          ((0, 0, -2), (4, 12, 2), (0.24, 0.24, 0.42)),       # right leg
          ((-4, 0, -2), (0, 12, 2), (0.24, 0.24, 0.42))]      # left leg


def resources():
    return phoenix_pack.write(os.path.join(ROOT, "build", "preview", "phoenix-res"))


def dump(args, classes):
    preview = os.path.join(ROOT, "build", "preview", "phoenix")
    os.makedirs(preview, exist_ok=True)
    if os.environ.get("PHOENIX_COMPILED") != "1":
        subprocess.run(["javac", "-nowarn", "-cp", classes, "-d", preview, os.path.join(ROOT, "tools", "preview", "PhoenixDump.java")],
                       check=True, stderr=subprocess.DEVNULL)
    out = subprocess.run(["java", "-cp", os.pathsep.join((preview, classes, resources())), "PhoenixDump"] + args, check=True,
                         capture_output=True, text=True, cwd=ROOT).stdout
    bones, marks, scale, drawn = {}, {}, 1.0, []
    for line in out.splitlines():
        p = line.split()
        if p[0] == "B":
            bones[p[1]] = [float(x) for x in p[2:]]
        elif p[0] == "M":
            marks[p[1]] = np.array([float(x) for x in p[2:5]])
        elif p[0] == "S":
            scale = float(p[1])
        elif p[0] == "D":
            drawn.append(p[1])
    return bones, marks, scale, drawn


def figure_faces(offset=(0.0, 0.0, 0.0)):
    out = []
    k = 0.9375 / 16.0
    for lo, hi, colour in FIGURE:
        lo = np.array(lo, float) * k + offset
        hi = np.array(hi, float) * k + offset
        x0, y0, z0 = lo
        x1, y1, z1 = hi
        quads = [((x0, y0, z0), (x1, y0, z0), (x1, y1, z0), (x0, y1, z0), (0, 0, -1)),
                 ((x0, y0, z1), (x1, y0, z1), (x1, y1, z1), (x0, y1, z1), (0, 0, 1)),
                 ((x0, y0, z0), (x0, y0, z1), (x0, y1, z1), (x0, y1, z0), (-1, 0, 0)),
                 ((x1, y0, z0), (x1, y0, z1), (x1, y1, z1), (x1, y1, z0), (1, 0, 0)),
                 ((x0, y1, z0), (x1, y1, z0), (x1, y1, z1), (x0, y1, z1), (0, 1, 0)),
                 ((x0, y0, z0), (x1, y0, z0), (x1, y0, z1), (x0, y0, z1), (0, -1, 0))]
        for a, b, c, d, n in quads:
            out.append((np.array([a, b, c, d]), colour, np.array(n, float)))
    return out


def semi_place(p):
    """A model point (blocks) placed on the player (client/phoenix/PhoenixClient.semi: the wings' root at the shoulder blades)."""
    k = 0.9375
    attach = np.array([0.0, (24.0 - 4.5) / 16.0 * k, 2.4 / 16.0 * k])
    root = np.array([0.0, 32.0, -5.7]) / 16.0
    return attach + k * SEMI_SCALE[0] * (p - root)


SEMI_SCALE = [0.45]


def faces(geo, tex, bones, scale, fine, semi, drawn):
    if semi:
        hidden = [b["name"] for b in geo["bones"] if b["name"] not in drawn and not any(
            d for d in drawn if _ancestor(geo, b["name"], d))]
        keep = {b["name"]: b for b in geo["bones"]}
        g = dict(geo)
        # the bones not drawn keep their children (the root, the torso): their own cubes left out
        g["bones"] = [dict(b, cubes=[]) if b["name"] not in drawn else b for b in geo["bones"] if b["name"] not in hidden]
        out = beast_view.faces_of(g, tex, bones, fine) if fine > 0 else fleet_view.triangles(g, tex, bones, (), 0)
        SEMI_SCALE[0] = scale
        placed = [(np.array([semi_place(q) for q in quad]), colour, normal) for quad, colour, normal in out]
        return placed
    out = beast_view.faces_of(geo, tex, bones, fine) if fine > 0 else fleet_view.triangles(geo, tex, bones, (), 0)
    return [(quad * scale, colour, normal) for quad, colour, normal in out]


def _ancestor(geo, name, child):
    parents = {b["name"]: b.get("parent") for b in geo["bones"]}
    p = parents.get(child)
    while p:
        if p == name:
            return True
        p = parents.get(p)
    return False


def main():
    args = [a for a in sys.argv[1:] if not a.startswith("--")]
    opts = dict(a[2:].split("=", 1) for a in sys.argv[1:] if a.startswith("--") and "=" in a)
    semi = "--semi" in sys.argv
    out = args[0]
    state = args[1:] or ["0", "0", "0", "1"]
    views = opts.get("views", "bow,port,three,top").split(",")
    classes = opts.get("classes", os.path.join(ROOT, "build", "classes"))
    fine = float(opts.get("fine", "0"))
    files = phoenix_pack.assets()
    geo = json.loads(files[phoenix_pack.GEO])["minecraft:geometry"][0]
    tex = np.asarray(Image.open(io.BytesIO(files[phoenix_pack.TEXTURE])).convert("RGBA")).astype(np.float32) / 255.0
    moments = []
    if "frames" in opts:
        clip, n = opts["frames"].split(":")
        n = int(n)
        length = float(opts.get("length", "0")) or None
        for i in range(n):
            moments.append((clip, i))
    else:
        moments.append((None, 0))
    rows = []
    for v in views:
        tiles = []
        for clip, i in moments:
            st = list(state)
            if clip is not None:
                n = len(moments)
                length = float(opts.get("length", "1.4"))
                t = length * i / max(1, n - 1)
                st = st[:4] + [clip, f"{t:.3f}"]
            dump_args = st + (["semi"] if semi else [])
            bones, marks, scale, drawn = dump(dump_args, classes)
            os.environ["PHOENIX_COMPILED"] = "1"
            fs = faces(geo, tex, bones, scale, fine, semi, drawn)
            fs += figure_faces((0.0, 0.0, 0.0) if semi else (2.6, 0.0, 0.0)) if opts.get("figure", "1") == "1" else []
            tw0, th0 = (int(x) for x in opts.get("tile", "520x460").split("x"))
            tile = fleet_view.render(fs, [], v, size=(tw0, th0))
            draw = ImageDraw.Draw(tile)
            allp = np.concatenate([f[0] for f in fs])
            pr = fleet_view.project(allp, v)
            lo, hi = pr.min(axis=0), pr.max(axis=0)
            sc = min((tw0 - 20) / max(1e-6, hi[0] - lo[0]), (th0 - 20) / max(1e-6, hi[1] - lo[1]))
            ox = tw0 / 2 - (lo[0] + hi[0]) / 2 * sc
            oy = th0 / 2 + (lo[1] + hi[1]) / 2 * sc
            if not semi:
                for label, p in marks.items():
                    q = fleet_view.project(np.array([p * scale]), v)[0]
                    sx, sy = ox + q[0] * sc, oy - q[1] * sc
                    draw.ellipse([sx - 4, sy - 4, sx + 4, sy + 4], outline=COLOURS.get(label, (0, 0, 0)), width=2)
            label = f"{'semi' if semi else 'full'} {v} " + " ".join(dump_args[:4]) + (f" {dump_args[4]} {dump_args[5]}" if len(dump_args) > 5
                                                                                      and dump_args[4] != "semi" else "")
            draw.text((8, 6), label, fill=(0, 0, 0))
            tiles.append(tile)
        rows.append(tiles)
    cols = max(len(r) for r in rows) if len(moments) > 1 else min(4, len(views))
    if len(moments) == 1:
        flat = [t[0] for t in rows]
        rows = [flat[i:i + cols] for i in range(0, len(flat), cols)]
    tw, th = rows[0][0].size
    sheet = Image.new("RGB", (tw * cols, th * len(rows)), (255, 255, 255))
    for r, tiles in enumerate(rows):
        for c, t in enumerate(tiles):
            sheet.paste(t, (c * tw, r * th))
    sheet.save(out)
    print(out)


if __name__ == "__main__":
    main()
