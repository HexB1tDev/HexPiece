#!/usr/bin/env python3
# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""5.4.6: a giant sea beast drawn as the game draws it: the owner's GeckoLib geo and texture (input/seabeasts/HexPiece_Giant_Sea_Beasts.zip),
its bones laid by the game's own beast/BeastPose (run by tools/preview/BeastDump.java) and moved by GeckoLib's bone math (as
tools/fleet_view.py draws the fleet). Its model frame: blocks, +Y up, the head toward -Z, its feet at the origin. Faces textured (cut
into pieces of --fine texture pixels, the cut-out ones left out); cyan dots are the boxes its body is hit at (npc/SeaBeastPart), the red
dot its mouth (where a bite lands); --water=W draws the sea's surface W blocks over its feet (where it lies at the surface).

Usage: python3 tools/beast_view.py OUT.png KIND [seconds pace turn mode modeAge action actionAge hurtAge deathAge]
       [--views=a,b,..] [--water=W] [--fine=2] [--boxes=1]
KIND: lordofthecoast, sea_cow, sea_lion, sea_zebra. mode: 0 under, 1 surface, 2 dive; action: 0 bite, 1 lunge, 2 breach, 3 roar,
4 horn_ram, 5 head_toss, -1 none. Views as tools/fleet_view.py's (port, starboard, bow, stern, top, three, deck, low).
Run python3 build.py first (it compiles build/classes), or the game's beast classes are compiled from src here.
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
import fleet_view  # noqa: E402

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
ZIP = os.path.join(ROOT, "input", "seabeasts", "HexPiece_Giant_Sea_Beasts.zip")
MODELS = {"lordofthecoast": "lord_of_the_coast", "sea_cow": "sea_cow", "sea_lion": "sea_lion", "sea_zebra": "sea_zebra"}


def pack(model):
    with zipfile.ZipFile(ZIP) as z:
        geo = json.loads(z.read(f"assets/hexpiece/geo/{model}.geo.json"))
        tex = Image.open(io.BytesIO(z.read(f"assets/hexpiece/textures/entity/{model}.png"))).convert("RGBA")
    return geo["minecraft:geometry"][0], np.asarray(tex).astype(np.float32) / 255.0


def resources():
    """The pack's geos and clips where the game's classes look for them (/assets/hexpiece/...)."""
    out = os.path.join(ROOT, "build", "preview", "beast-res")
    with zipfile.ZipFile(ZIP) as z:
        for name in z.namelist():
            if name.startswith("assets/hexpiece/") and name.endswith(".json"):
                path = os.path.join(out, name)
                data = z.read(name)
                if not os.path.exists(path) or open(path, "rb").read() != data:
                    os.makedirs(os.path.dirname(path), exist_ok=True)
                    with open(path, "wb") as h:
                        h.write(data)
    return out


def dump(kind, state):
    classes = os.path.join(ROOT, "build", "classes")
    preview = os.path.join(ROOT, "build", "preview", "beast")
    os.makedirs(preview, exist_ok=True)
    src = os.path.join(ROOT, "src", "main", "java", "com", "hexhaki", "piece")
    files = [os.path.join(src, "beast", n) for n in sorted(os.listdir(os.path.join(src, "beast"))) if n.endswith(".java")]
    files += [os.path.join(src, "fleet", "ShipClips.java"), os.path.join(src, "fleet", "MiniJson.java"),
              os.path.join(ROOT, "tools", "preview", "BeastDump.java")]
    if os.environ.get("BEAST_COMPILED") != "1":  # set it to draw several at once from one compile
        subprocess.run(["javac", "-nowarn", "-cp", classes, "-d", preview] + files, check=True, stderr=subprocess.DEVNULL)
    out = subprocess.run(["java", "-cp", os.pathsep.join((preview, classes, resources())), "BeastDump", kind] + [str(x) for x in state],
                         check=True, capture_output=True, text=True, cwd=ROOT).stdout
    bones, mouth, parts = {}, None, []
    for line in out.splitlines():
        p = line.split()
        if p[0] == "B":
            bones[p[1]] = [float(x) for x in p[2:]]
        elif p[0] == "M":
            mouth = np.array([float(x) for x in p[1:4]])
        elif p[0] == "P":
            parts.append((p[1], np.array([float(x) for x in p[2:5]]), float(p[5]), float(p[6])))
    return bones, mouth, parts


def faces_of(geo, tex, bones, fine):
    """Every face, textured: fleet_view.triangles with every bone's faces cut as its sails' are."""
    out = []
    shown = fleet_view.triangles(geo, tex, bones, (), 0)
    if fine <= 0:
        return shown
    # again, cut finely (fleet_view.triangles cuts only sails and flags): its own matrices, every face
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
        m = parent @ fleet_view.tr(-p[3] / 16.0, p[4] / 16.0, p[5] / 16.0) @ fleet_view.tr(*pv) @ fleet_view.rz(rot[2]) \
            @ fleet_view.ry(rot[1]) @ fleet_view.rx(rot[0]) @ fleet_view.sc(p[6], p[7], p[8]) @ fleet_view.tr(*-pv)
        mats[name] = m
        return m

    for name, b in names.items():
        m = matrix(name)
        for c in b.get("cubes", []):
            o, s = np.array(c["origin"], float), np.array(c["size"], float)
            origin = np.array([-(o[0] + s[0]), o[1], o[2]]) / 16.0
            size = s / 16.0
            corners = np.array([
                origin, origin + [0, 0, size[2]], origin + [0, size[1], 0], origin + [0, size[1], size[2]],
                origin + [size[0], size[1], 0], origin + size, origin + [size[0], 0, 0], origin + [size[0], 0, size[2]]])
            cm = np.eye(4)
            if "rotation" in c:
                cp = np.array(c.get("pivot", [0, 0, 0]), float)
                cp = np.array([-cp[0], cp[1], cp[2]]) / 16.0
                r = c["rotation"]
                cm = fleet_view.tr(*cp) @ fleet_view.rz(np.radians(r[2])) @ fleet_view.ry(np.radians(-r[1])) \
                    @ fleet_view.rx(np.radians(-r[0])) @ fleet_view.tr(*-cp)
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
    out, kind = args[0], args[1]
    state = args[2:] or ["0", "1", "0", "0", "99", "-1", "0", "-1", "-1"]
    views = opts.get("views", "port,three,bow,top").split(",")
    geo, tex = pack(MODELS[kind])
    bones, mouth, parts = dump(kind, state)
    faces = faces_of(geo, tex, bones, float(opts.get("fine", "2")))
    water = float(opts["water"]) if "water" in opts else None
    if water is not None:  # the sea's surface at y 0: the beast lowered by W
        faces = [(q - np.array([0.0, water, 0.0]), c, n) for q, c, n in faces]
    shift = np.array([0.0, water or 0.0, 0.0])
    marks = []
    if mouth is not None:
        marks.append(("muzzle", mouth - shift, None))
    sheets = []
    lines = []
    if opts.get("boxes") == "1":
        for name, c, w, h in parts:
            c = c - shift
            lo = c - np.array([w / 2, h / 2, w / 2])
            hi = c + np.array([w / 2, h / 2, w / 2])
            corners = [np.array([x, y, z]) for x in (lo[0], hi[0]) for y in (lo[1], hi[1]) for z in (lo[2], hi[2])]
            for i in range(8):
                for j in range(i + 1, 8):
                    if bin(i ^ j).count("1") == 1:
                        lines.append((corners[i], corners[j], (0.1, 0.9, 0.95)))
    tiles = [fleet_view.render(faces, marks, v, sea=water is not None, sheets=sheets, lines=lines) for v in views]
    cols = 2 if len(tiles) > 1 else 1
    rows = (len(tiles) + cols - 1) // cols
    tw, th = tiles[0].size
    sheet = Image.new("RGB", (tw * cols, th * rows), (255, 255, 255))
    for i, t in enumerate(tiles):
        ImageDraw.Draw(t).text((8, 6), f"{kind} {views[i]}  state {' '.join(state)}", fill=(0, 0, 0))
        sheet.paste(t, ((i % cols) * tw, (i // cols) * th))
    sheet.save(out)
    print(out)


if __name__ == "__main__":
    main()
