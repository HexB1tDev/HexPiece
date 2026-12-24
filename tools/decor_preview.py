#!/usr/bin/env python3
# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""The ship's decorations in use, drawn from their own models and moved by the game's own code (fleet/Decor through tools/preview/DecorDump).

Usage: python3 tools/decor_preview.py OUT.png PIECE[:arg[:mark[:time[:turned]]]] ... [--at=-1,6,12,20,30] [--size=220] [--view=25,18] [--classes=DIR]
One row a piece, one column a time (ticks since it was used; -1 at rest). OUT ending in "/": a picture a time instead, for a GIF.
"""
import os
import subprocess
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import json  # noqa: E402
import zipfile  # noqa: E402

import decor_parts  # noqa: E402
import fleet_view as fv  # noqa: E402
import numpy as np  # noqa: E402
from PIL import Image  # noqa: E402

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))


def poses(classes, piece, times, extra):
    out = os.path.join(ROOT, "build", "preview")
    os.makedirs(out, exist_ok=True)
    subprocess.run(["javac", "-nowarn", "-cp", classes, "-d", out, os.path.join(ROOT, "tools", "preview", "DecorDump.java")], check=True,
                   stderr=subprocess.DEVNULL)
    text = subprocess.run(["java", "-cp", out + os.pathsep + classes, "DecorDump", piece, ",".join(times)] + extra, check=True,
                          capture_output=True, text=True).stdout
    frames = []
    for line in text.splitlines():
        p = line.split()
        if p[0] == "F":
            frames.append({})
        else:
            v = [float(x) for x in p[2:]]
            # GeckoLib's shift along x runs the other way
            frames[-1][p[1]] = [np.radians(v[0]), np.radians(v[1]), np.radians(v[2]), -v[3], v[4], v[5], v[6], v[7], v[8]]
    return frames


def main():
    opts = dict(a[2:].split("=", 1) for a in sys.argv[1:] if a.startswith("--"))
    out, *pieces = [a for a in sys.argv[1:] if not a.startswith("--")]
    times = opts.get("at", "-1,6,12,20,30").split(",")
    size = int(opts.get("size", "220"))
    yaw, pitch = (float(x) for x in opts.get("view", "25,18").split(","))
    fv.VIEWS["piece"] = (180.0 + yaw, pitch)  # from the front (the models face -z), a little to a side and over it
    classes = opts.get("classes", os.path.expanduser("~/hexwork/quick/classes"))
    rows = []
    with zipfile.ZipFile(fv.jar()) as z:
        for spec in pieces:
            pid, *extra = spec.split(":")
            geo = json.loads(z.read(f"assets/hexpiece/geo/dockyard/{pid}.geo.json"))
            if len(geo["minecraft:geometry"][0]["bones"]) == 1:
                geo = decor_parts.split(pid, geo)
            geo = geo["minecraft:geometry"][0]
            tex = fv.piece_texture(z, pid, "RGBA")
            rest = fv.triangles(geo, tex, {})
            points = np.concatenate([q for q, _, _ in rest])
            middle = (points.min(axis=0) + points.max(axis=0)) / 2 + np.array([0.0, 0.08, 0.0])
            span = max(0.7, float((points.max(axis=0) - points.min(axis=0)).max()) * 1.5)
            row = []
            for pose in poses(classes, pid, times, extra):
                faces = [(q - middle, c, n) for q, c, n in fv.triangles(geo, tex, pose, fine=float(opts.get("fine", "3")))]
                row.append(fv.render(faces, [], "piece", size=(size, size), span=span, centre=(0.0, 0.0, 0.0)))
            rows.append(row)
    if out.endswith("/"):
        os.makedirs(out, exist_ok=True)
        for i in range(len(times)):
            sheet = Image.new("RGB", (size * len(rows), size))
            for k, row in enumerate(rows):
                sheet.paste(row[i], (k * size, 0))
            sheet.save(f"{out}{i:03d}.png")
        return
    sheet = Image.new("RGB", (size * len(times), size * len(rows)))
    for r, row in enumerate(rows):
        for c, picture in enumerate(row):
            sheet.paste(picture, (c * size, r * size))
    sheet.save(out)
    print(sheet.size)


if __name__ == "__main__":
    main()
