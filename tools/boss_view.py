#!/usr/bin/env python3
# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""5.6.2: a legendary boss drawn as the game draws it: its GeckoLib geo and texture (the packs build.py BOSS_PACKS packs), its bones laid
by the game's own boss/BossPose (run by tools/preview/BossDump.java), moved by GeckoLib's bone math (tools/beast_view.faces_of). Model
frame: blocks, +Y up, the head toward -Z, its feet at the origin; the red dot is the mark bone (where a blow lands). 6.5.9: Pyrrhax's
charged fireball, while it gathers, is drawn as a ball (its core, boss/BossRules.chargeRadius) where the game lays it.

Usage: python3 tools/boss_view.py OUT.png MODEL CLIP SECONDS [MARK] [--views=a,b] [--water=W] [--fine=2] [--classes=DIR] [--label=0]
       [--measure=1]  (--label=0: no caption; --measure=1: the charged fireball's clearance alone)
MODEL: kraken, kraken_tentacle, red_dragon.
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
PACKS = {"kraken": "kraken", "kraken_tentacle": "kraken", "red_dragon": "red_dragon"}
# as build.py BOSS_PACKS: a zip, or a zip and the zip inside it
ZIPS = {"kraken": (os.path.join(ROOT, "input", "kraken", "HexPiece_-_Kraken_-_GeckoLib_Rotation_Fix.zip"), None),
        "red_dragon": (os.path.join(ROOT, "input", "bosses", "Bosses-Rework.zip"), "Pyrax-HexPiece-v5.zip")}


def open_pack(model):
    """The pack the game packs for {@code model} (build.py BOSS_PACKS), opened."""
    outer, inner = ZIPS[PACKS[model]]
    if inner is None:
        return zipfile.ZipFile(outer)
    with zipfile.ZipFile(outer) as z:
        return zipfile.ZipFile(io.BytesIO(z.read(inner)))


def pack(model):
    with open_pack(model) as z:
        geo = json.loads(z.read(f"assets/hexpiece/geo/{model}.geo.json"))
        tex = Image.open(io.BytesIO(z.read(f"assets/hexpiece/textures/entity/{PACKS[model]}.png"))).convert("RGBA")
    return geo["minecraft:geometry"][0], np.asarray(tex).astype(np.float32) / 255.0


def resources(model):
    out = os.path.join(ROOT, "build", "preview", "boss-res")
    with open_pack(model) as z:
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
    bones, mark, ball = {}, None, None
    for line in out.splitlines():
        p = line.split()
        if p[0] == "B":
            bones[p[1]] = [float(x) for x in p[2:]]
        elif p[0] == "M":
            mark = np.array([float(x) for x in p[1:4]])
        elif p[0] == "S":
            ball = [float(x) for x in p[1:5]]
    return bones, mark, ball


BALL_REACH = 1.2  # boss/BossRules.CHARGE_FLAMES


def sphere(centre, radius, out, rows=14, cols=24):
    """A ball of fire (its core) as quads: hot yellow facing up, deep orange below."""
    c = np.array(centre)
    for i in range(rows):
        t0, t1 = np.pi * i / rows, np.pi * (i + 1) / rows
        for j in range(cols):
            p0, p1 = 2 * np.pi * j / cols, 2 * np.pi * (j + 1) / cols

            def at(t, p):
                return c + radius * np.array([np.sin(t) * np.cos(p), np.cos(t), np.sin(t) * np.sin(p)])

            quad = np.array([at(t0, p0), at(t0, p1), at(t1, p1), at(t1, p0)])
            n = quad.mean(axis=0) - c
            n = n / max(1e-9, np.linalg.norm(n))
            k = 0.5 + 0.5 * n[1]
            out.append((quad, np.array([1.0, 0.45 + 0.45 * k, 0.08 + 0.3 * k]), n))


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
    bones, mark, ball = dump(model, args[2:], classes)
    faces = faces_ordered(geo, tex, bones, float(opts.get("fine", "2")), opts.get("order", "zyx"))
    if ball is not None:
        # its clearance: from the fire's reach (its tongues of flame, about 1.2 times its core: mera/MeraArt.sun) to the nearest of the body
        pts = np.concatenate([q for q, _, _ in faces])
        clear = np.linalg.norm(pts - np.array(ball[:3]), axis=1).min() - ball[3] * BALL_REACH
        print(f"ball radius {ball[3]:.2f}, clearance {clear:.2f}")
        if opts.get("measure") == "1":
            return
        sphere(ball[:3], ball[3] * BALL_REACH, faces)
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
        if opts.get("label", "1") != "0":
            ImageDraw.Draw(t).text((8, 6), f"{model} {views[i]}  {' '.join(args[2:])}", fill=(0, 0, 0))
        sheet.paste(t, ((i % cols) * tw, (i // cols) * th))
    sheet.save(out)
    print(out)


if __name__ == "__main__":
    main()
