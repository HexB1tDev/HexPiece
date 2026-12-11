#!/usr/bin/env python3
# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""5.6.2: a legendary boss drawn as the game draws it: the owner's GeckoLib geo and texture (input/kraken, input/dragon), its bones laid by
the game's own boss/BossPose (run by tools/preview/BossDump.java), moved by GeckoLib's bone math (tools/beast_view.faces_of). Model
frame: blocks, +Y up, the head toward -Z, its feet at the origin; the red dot is the mark bone (where a blow lands).

Usage: python3 tools/boss_view.py OUT.png MODEL CLIP SECONDS [MARK] [SLAP] [--views=a,b] [--water=W] [--fine=2] [--classes=DIR]
MODEL: kraken, kraken_tentacle, red_dragon, red_dragon_flame.
"""
import io
import json
import os
import subprocess
import sys
import zipfile

import numpy as np
from PIL import Image, ImageDraw

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import beast_view  # noqa: E402
import fleet_view  # noqa: E402

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
PACKS = {"kraken": ("kraken", "kraken"), "kraken_tentacle": ("kraken", "kraken"), "red_dragon": ("dragon", "red_dragon"),
         "red_dragon_flame": ("dragon", "red_dragon")}


ZIPS = {"kraken": "HexPiece_-_Kraken_-_GeckoLib_Rotation_Fix.zip", "dragon": "HexPiece_-_Pyrrhax_Rework.zip"}


def zip_of(model):
    """The pack the game packs (build.py BOSS_PACKS): the owner's GeckoLib rotation fixes, 2026-12-10."""
    return os.path.join(ROOT, "input", PACKS[model][0], ZIPS[PACKS[model][0]])


def pack(model):
    with zipfile.ZipFile(zip_of(model)) as z:
        geo = json.loads(z.read(f"assets/hexpiece/geo/{model}.geo.json"))
        tex = Image.open(io.BytesIO(z.read(f"assets/hexpiece/textures/entity/{PACKS[model][1]}.png"))).convert("RGBA")
    return geo["minecraft:geometry"][0], np.asarray(tex).astype(np.float32) / 255.0


def resources(model):
    out = os.path.join(ROOT, "build", "preview", "boss-res")
    with zipfile.ZipFile(zip_of(model)) as z:
        for name in z.namelist():
            if name.startswith("assets/hexpiece/") and name.endswith(".json"):
                path = os.path.join(out, name)
                os.makedirs(os.path.dirname(path), exist_ok=True)
                with open(path, "wb") as h:
                    h.write(z.read(name))
    return out


def dump(model, args, classes):
    preview = os.path.join(ROOT, "build", "preview", "boss")
    os.makedirs(preview, exist_ok=True)
    if os.environ.get("BOSS_COMPILED") != "1":
        subprocess.run(["javac", "-nowarn", "-cp", classes, "-d", preview, os.path.join(ROOT, "tools", "preview", "BossDump.java")],
                       check=True, stderr=subprocess.DEVNULL)
    out = subprocess.run(["java", "-cp", os.pathsep.join((preview, classes, resources(model))), "BossDump", model] + args,
                         check=True, capture_output=True, text=True, cwd=ROOT).stdout
    bones, mark = {}, None
    for line in out.splitlines():
        p = line.split()
        if p[0] == "B":
            bones[p[1]] = [float(x) for x in p[2:]]
        elif p[0] == "M":
            mark = np.array([float(x) for x in p[1:4]])
    return bones, mark


def turn(x, y, z, order):
    """A turn by (x, y, z) radians: GeckoLib's Rz Ry Rx ("zyx"), or Rx Ry Rz ("xyz")."""
    if order == "xyz":
        return fleet_view.rx(x) @ fleet_view.ry(y) @ fleet_view.rz(z)
    return fleet_view.rz(z) @ fleet_view.ry(y) @ fleet_view.rx(x)


def faces_ordered(geo, tex, bones, fine, order):
    """beast_view.faces_of with every bone's and cube's turn in Euler order {@code order} (its signs GeckoLib's: x and y mirrored)."""
    out = []
    names = {b["name"]: b for b in geo["bones"]}
    mats = {}

    def matrix(name):
        if name in mats:
            return mats[name]
        b = names[name]
        parent = matrix(b["parent"]) if b.get("parent") else np.eye(4)
        px, py, pz = b.get("pivot", [0, 0, 0])
        pv = np.array([-px, py, pz]) / 16.0
        rest = b.get("rotation", [0, 0, 0])
        p = bones.get(name, [0, 0, 0, 0, 0, 0, 1, 1, 1])
        rot = (np.radians(-rest[0]) + p[0], np.radians(-rest[1]) + p[1], np.radians(rest[2]) + p[2])
        m = parent @ fleet_view.tr(-p[3] / 16.0, p[4] / 16.0, p[5] / 16.0) @ fleet_view.tr(*pv) @ turn(rot[0], rot[1], rot[2], order) \
            @ fleet_view.sc(p[6], p[7], p[8]) @ fleet_view.tr(*-pv)
        mats[name] = m
        return m

    for name, b in names.items():
        m = matrix(name)
        for c in b.get("cubes", []):
            o, s_ = np.array(c["origin"], float), np.array(c["size"], float)
            origin = np.array([-(o[0] + s_[0]), o[1], o[2]]) / 16.0
            size = s_ / 16.0
            corners = np.array([
                origin, origin + [0, 0, size[2]], origin + [0, size[1], 0], origin + [0, size[1], size[2]],
                origin + [size[0], size[1], 0], origin + size, origin + [size[0], 0, 0], origin + [size[0], 0, size[2]]])
            cm = np.eye(4)
            if "rotation" in c:
                cp = np.array(c.get("pivot", [0, 0, 0]), float)
                cp = np.array([-cp[0], cp[1], cp[2]]) / 16.0
                r = c["rotation"]
                cm = fleet_view.tr(*cp) @ turn(np.radians(-r[0]), np.radians(-r[1]), np.radians(r[2]), order) @ fleet_view.tr(*-cp)
            full = m @ cm
            pts = (full @ np.c_[corners, np.ones(8)].T).T[:, :3]
            for face, (idx, n) in fleet_view.FACES.items():
                uv = c["uv"].get(face) if isinstance(c["uv"], dict) else None
                if uv is None:
                    continue
                normal = full[:3, :3] @ np.array(n, float)
                ln = np.linalg.norm(normal)
                if ln < 1e-9:
                    continue
                fleet_view.textured(pts, fleet_view.BAKED[face], uv, tex, fine, normal / ln, out)
    return out


def main():
    args = [a for a in sys.argv[1:] if not a.startswith("--")]
    opts = dict(a[2:].split("=", 1) for a in sys.argv[1:] if a.startswith("--") and "=" in a)
    out, model = args[0], args[1]
    classes = opts.get("classes", os.path.join(ROOT, "build", "classes"))
    views = opts.get("views", "port,three").split(",")
    geo, tex = pack(model)
    bones, mark = dump(model, args[2:], classes)
    faces = faces_ordered(geo, tex, bones, float(opts.get("fine", "2")), opts.get("order", "zyx"))
    water = float(opts["water"]) if "water" in opts else None
    if water is not None:
        faces = [(q - np.array([0.0, water, 0.0]), c, n) for q, c, n in faces]
    shift = np.array([0.0, water or 0.0, 0.0])
    marks = [("muzzle", mark - shift, None)] if mark is not None else []
    tiles = [fleet_view.render(faces, marks, v, sea=water is not None, sheets=[], lines=[]) for v in views]
    cols = 2 if len(tiles) > 1 else 1
    rows = (len(tiles) + cols - 1) // cols
    tw, th = tiles[0].size
    sheet = Image.new("RGB", (tw * cols, th * rows), (255, 255, 255))
    for i, t in enumerate(tiles):
        ImageDraw.Draw(t).text((8, 6), f"{model} {views[i]}  {' '.join(args[2:])}", fill=(0, 0, 0))
        sheet.paste(t, ((i % cols) * tw, (i // cols) * th))
    sheet.save(out)
    print(out)


if __name__ == "__main__":
    main()
