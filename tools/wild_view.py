#!/usr/bin/env python3
# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""A wild animal drawn as the game draws it: its GeckoLib geo and texture baked by tools/animals_bake.py, its bones laid by the game's
own client/wild/WildPose (run by tools/preview/WildDump.java) and moved by GeckoLib's bone math (tools/beast_view.py faces_of). Each
argument after OUT.png is one tile, "species:seconds:speed[:action:time][@view]" (speed as a share of its pace; action: attack, warn,
rest, display, death, hurt; view: bow, port, three, top, behind). --box=1 draws its hitbox.

Usage: python3 tools/wild_view.py OUT.png frostfang:0.4:1 frostfang:0:0:display:1.2@three [--box=1] [--classes=DIR] [--cols=4]
"""
import io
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
fleet_view.VIEWS.setdefault("behind", (0, 18))
_RES = {}


def resources(species):
    """{species}' baked clips where the game's classes look for them (/assets/hexhaki/animations/wild/)."""
    out = os.path.join(ROOT, "build", "preview", "wild-res")
    data = animals_bake.project(species)
    path = os.path.join(out, "assets", "hexhaki", "animations", "wild", species + ".animation.json")
    blob = __import__("json").dumps(animals_bake.animations(data, species), separators=(",", ":")).encode("utf-8")
    if not os.path.exists(path) or open(path, "rb").read() != blob:
        os.makedirs(os.path.dirname(path), exist_ok=True)
        with open(path, "wb") as h:
            h.write(blob)
    _RES[species] = data
    return out


def dump(args, classes):
    preview = os.path.join(ROOT, "build", "preview", "wild")
    os.makedirs(preview, exist_ok=True)
    if not os.path.exists(os.path.join(preview, "WildDump.class")):
        subprocess.run(["javac", "-nowarn", "-cp", classes, "-d", preview, os.path.join(ROOT, "tools", "preview", "WildDump.java")],
                       check=True, stderr=subprocess.DEVNULL)
    res = resources(args[0])
    out = subprocess.run(["java", "-cp", os.pathsep.join((preview, classes, res)), "WildDump"] + args, check=True,
                         capture_output=True, text=True, cwd=ROOT).stdout
    bones, box = {}, None
    for line in out.splitlines():
        p = line.split()
        if p and p[0] == "B":
            bones[p[1]] = [float(x) for x in p[2:]]
        elif p and p[0] == "H":
            box = [float(x) for x in p[1:3]]
    return bones, box


def tile(spec, classes, box_on):
    view = "three"
    if "@" in spec:
        spec, view = spec.split("@", 1)
    parts = spec.split(":")
    species = parts[0]
    bones, box = dump(parts, classes)
    data = _RES[species]
    geo = animals_bake.geo(data, species)["minecraft:geometry"][0]
    tex = np.asarray(Image.open(io.BytesIO(animals_bake.texture(data))).convert("RGBA")).astype(np.float32) / 255.0
    faces = beast_view.faces_of(geo, tex, bones, 2.0)
    lines = []
    if box_on and box:
        w, h = box[0] / 2, box[1]
        corners = [np.array([x, y, z]) for x in (-w, w) for y in (0.0, h) for z in (-w, w)]
        for i in range(8):
            for j in range(i + 1, 8):
                if bin(i ^ j).count("1") == 1:
                    lines.append((corners[i], corners[j], (0.1, 0.9, 0.95)))
    img = fleet_view.render(faces, [], view, size=(520, 420), lines=lines)
    ImageDraw.Draw(img).text((8, 6), f"{spec} {view}", fill=(0, 0, 0))
    return img


def main():
    args = [a for a in sys.argv[1:] if not a.startswith("--")]
    opts = dict(a[2:].split("=", 1) for a in sys.argv[1:] if a.startswith("--") and "=" in a)
    classes = opts.get("classes", os.path.join(ROOT, "build", "classes"))
    tiles = [tile(s, classes, opts.get("box") == "1") for s in args[1:]]
    cols = min(int(opts.get("cols", "4")), len(tiles))
    rows = (len(tiles) + cols - 1) // cols
    tw, th = tiles[0].size
    sheet = Image.new("RGB", (tw * cols, th * rows), (255, 255, 255))
    for i, t in enumerate(tiles):
        sheet.paste(t, ((i % cols) * tw, (i // cols) * th))
    sheet.save(args[0])
    print(args[0])


if __name__ == "__main__":
    main()
