#!/usr/bin/env python3
# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""The Kaku hybrid (the Ushi Ushi no Mi, Model: Giraffe) drawn as the game draws it: its GeckoLib geo and texture baked by
tools/animals_bake.py kaku_assets from HexB1tDev's model (input/kaku), its bones laid by the game's own ushi/KakuRig (run by
tools/preview/KakuDump.java) and moved by GeckoLib's bone math (tools/beast_view.py faces_of). Model frame: blocks, +Y up, the front
toward -Z, the feet at the origin. Coloured dots are the points the server strikes from at that moment (the fists, the nose, the
kicking hoof, the axe kick's heel); --box=1 draws the hitbox.

Usage: python3 tools/kaku_view.py OUT.png SECONDS SPEED [CLIP TIME [WEIGHT]] [--views=bow,port,three,top,behind] [--fine=2] [--box=1]
       [--marks=fist_l,fist_r]
CLIP: one_two_punch, bigan_nose_pistol, neck_sweep, rankyaku_kick, axe_kick ("-" for none). Compile first: the game's classes in
--classes=DIR (default build/classes).
"""
import os
import subprocess
import sys

import numpy as np
from PIL import Image, ImageDraw

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import animals_bake  # noqa: E402
import beast_view  # noqa: E402
import fleet_view  # noqa: E402

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
# the game's own third-person camera behind the hybrid (client/ushi/UshiFx.camera: behind its eyes, a little above as the look tips down)
fleet_view.VIEWS.setdefault("behind", (0, 18))
COLOURS = {"fist_l": (40, 220, 60), "fist_r": (230, 40, 40), "nose": (250, 210, 30), "hoof_r": (40, 120, 250), "heel_l": (230, 60, 230)}


def resources():
    """The baked model where the game's classes look for it (/assets/hexhaki/...)."""
    out = os.path.join(ROOT, "build", "preview", "kaku-res")
    for name, data in animals_bake.kaku_assets().items():
        path = os.path.join(out, name)
        if not os.path.exists(path) or open(path, "rb").read() != data:
            os.makedirs(os.path.dirname(path), exist_ok=True)
            with open(path, "wb") as h:
                h.write(data)
    return out


def dump(args, classes):
    preview = os.path.join(ROOT, "build", "preview", "kaku")
    os.makedirs(preview, exist_ok=True)
    if os.environ.get("KAKU_COMPILED") != "1":
        subprocess.run(["javac", "-nowarn", "-cp", classes, "-d", preview, os.path.join(ROOT, "tools", "preview", "KakuDump.java")],
                       check=True, stderr=subprocess.DEVNULL)
    out = subprocess.run(["java", "-cp", os.pathsep.join((preview, classes, resources())), "KakuDump"] + args, check=True,
                         capture_output=True, text=True, cwd=ROOT).stdout
    bones, marks, box = {}, {}, None
    for line in out.splitlines():
        p = line.split()
        if p[0] == "B":
            bones[p[1]] = [float(x) for x in p[2:]]
        elif p[0] == "M":
            marks[p[1]] = np.array([float(x) for x in p[2:5]])
        elif p[0] == "H":
            box = [float(x) for x in p[1:4]]
    return bones, marks, box


def main():
    args = [a for a in sys.argv[1:] if not a.startswith("--")]
    opts = dict(a[2:].split("=", 1) for a in sys.argv[1:] if a.startswith("--") and "=" in a)
    out = args[0]
    state = args[1:] or ["0", "0"]
    views = opts.get("views", "bow,port,three,top").split(",")
    classes = opts.get("classes", os.path.join(ROOT, "build", "classes"))
    data = animals_bake.kaku_project()
    geo = animals_bake.geo(data, "kaku", animals_bake.KAKU_LEAVE_OUT)["minecraft:geometry"][0]
    tex = np.asarray(Image.open(__import__("io").BytesIO(animals_bake.texture(data))).convert("RGBA")).astype(np.float32) / 255.0
    bones, marks, box = dump(state, classes)
    faces = beast_view.faces_of(geo, tex, bones, float(opts.get("fine", "2")))
    shown = opts.get("marks", ",".join(marks)).split(",")
    lines = []
    if opts.get("box") == "1" and box:
        h, w = box[0], box[1] / 2
        corners = [np.array([x, y, z]) for x in (-w, w) for y in (0.0, h) for z in (-w, w)]
        for i in range(8):
            for j in range(i + 1, 8):
                if bin(i ^ j).count("1") == 1:
                    lines.append((corners[i], corners[j], (0.1, 0.9, 0.95)))
    tiles = []
    for v in views:
        tile = fleet_view.render(faces, [], v, size=(520, 620), lines=lines)
        draw = ImageDraw.Draw(tile)
        allp = np.concatenate([f[0] for f in faces])
        pr = fleet_view.project(allp, v)
        lo, hi = pr.min(axis=0), pr.max(axis=0)
        scale = min((520 - 20) / max(1e-6, hi[0] - lo[0]), (620 - 20) / max(1e-6, hi[1] - lo[1]))
        ox = 520 / 2 - (lo[0] + hi[0]) / 2 * scale
        oy = 620 / 2 + (lo[1] + hi[1]) / 2 * scale
        for label in shown:
            if label in marks:
                q = fleet_view.project(np.array([marks[label]]), v)[0]
                sx, sy = ox + q[0] * scale, oy - q[1] * scale
                draw.ellipse([sx - 5, sy - 5, sx + 5, sy + 5], outline=COLOURS.get(label, (0, 0, 0)), width=3)
        draw.text((8, 6), f"kaku {v}  {' '.join(state)}", fill=(0, 0, 0))
        tiles.append(tile)
    cols = min(4, len(tiles))
    rows = (len(tiles) + cols - 1) // cols
    tw, th = tiles[0].size
    sheet = Image.new("RGB", (tw * cols, th * rows), (255, 255, 255))
    for i, t in enumerate(tiles):
        sheet.paste(t, ((i % cols) * tw, (i // cols) * th))
    sheet.save(out)
    print(out)


if __name__ == "__main__":
    main()
