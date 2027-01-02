#!/usr/bin/env python3
# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""The homies of the Soru Soru no Mi out of HexB1tDev's own model pack (input/homies_v5/HexPiece-Homies-V5.zip: six Blockbench models, their
textures and their clips) into what the mod reads:

- src/main/resources/assets/hexhaki/soru/homies.rig (soru/HomieRig): the bones, the cubes and the clips of all six, gzipped;
- src/main/resources/assets/hexhaki/textures/piece/homies/<form>.png: each one's texture. Napoleon's two are his fixed layer with the grey
  of his felt laid in it, so that the felt takes its colour (his own pink, or a dye) from the vertex.

The pack's models face -z in Blockbench's mirrored space; here they face +z, their left at +x, as everything of the fruit does: (x, y, z) of
the file is (x, y, -z), a turn (a, b, c) is (a, -b, -c). Each form's own frame (its middle or its guard, its size, for the sword the turn
that stands it upright in the fist) is PLACE below, the numbers soru/NapoleonRules and soru/SoruRules are made for.

Usage: python3 -I tools/homies_bake.py [the pack's zip]
"""
import gzip
import io
import json
import math
import os
import struct
import sys
import zipfile

from PIL import Image

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
sys.path.insert(0, os.path.join(ROOT, "tools"))
import napoleon_blade  # noqa: E402

PACK = os.path.join(ROOT, "input", "homies_v5", "HexPiece-Homies-V5.zip")
ASSETS = os.path.join(ROOT, "src", "main", "resources", "assets", "hexhaki")
CLIP = "animation.homie."

# form: the pack's stem, units per pixel, what becomes the middle (pixels of the file), the turn about z (degrees)
PLACE = {
    "prometheus_calm": ("prometheus_calm", 0.132, (0.0, 14.0, 0.0), 0.0),
    "prometheus_enraged": ("prometheus_enraged", 0.170, (0.0, 15.0, 0.0), 0.0),
    "zeus_calm": ("zeus_calm", 0.163, (0.0, 14.6, 0.0), 0.0),
    "zeus_enraged": ("zeus_enraged", 0.170, (0.0, 14.1, 0.0), 0.0),
    "napoleon_hat": ("napoleon_bicorne", 1.0, (0.0, 0.0, 0.0), 0.0),
    "napoleon_sword": ("napoleon_sword", 1.0, (0.0, 0.0, 0.0), 0.0),
}
# the sword's blade is not the pack's cubes but ground to an edge (tools/napoleon_blade.py), painted on a sheet beside his own texture
FORGED = {"napoleon_sword": ("blade", "blade_upper", "blade_jaw")}
SHEET = 514
PLAIN, DYE, BRIGHT, STEEL = 0, 1, 2, 3
FACES = ("north", "south", "east", "west", "up", "down")
CHANNELS = ("rotation", "position", "scale")


def kind(form, bone):
    """What a bone's cubes are: the felt that takes a dye, the lightning that lights itself, the blade that takes the Armament coat."""
    if bone == "dye_felt":
        return DYE
    if bone.startswith("bolt_"):
        return BRIGHT
    if form == "napoleon_sword" and bone in ("blade", "blade_upper", "blade_jaw"):
        return STEEL
    return PLAIN


def text(out, s):
    b = s.encode("utf-8")
    out.write(struct.pack(">H", len(b)) + b)


def floats(out, *values):
    out.write(struct.pack(">%df" % len(values), *values))


def turn(v):
    return (v[0], -v[1], -v[2])


def place(v):
    return (v[0], v[1], -v[2])


def sheet(form, wide, tall):
    """A form's texture's size: the sword's has the blade's painting beside it."""
    if form not in FORGED:
        return wide, tall
    blade = napoleon_blade.paint()
    return SHEET + blade.width, max(tall, blade.height)


def bake(pack, form, out):
    stem, size, middle, lean = PLACE[form]
    base = "resources/assets/hexpiece/"
    geo = json.loads(pack.read(f"{base}geo/homies/{stem}.geo.json"))["minecraft:geometry"][0]
    clips = json.loads(pack.read(f"{base}animations/homies/{stem}.animation.json"))["animations"]
    wide, tall = sheet(form, geo["description"]["texture_width"], geo["description"]["texture_height"])
    text(out, form)
    floats(out, size, *place(middle), lean)
    bones = geo["bones"]
    index = {b["name"]: i for i, b in enumerate(bones)}
    forged = FORGED.get(form, ())
    out.write(struct.pack(">i", len(bones)))
    for b in bones:
        text(out, b["name"])
        parent = index[b["parent"]] if b.get("parent") else -1
        if parent >= index[b["name"]]:
            raise SystemExit(f"{form}: {b['name']} comes before its parent")
        out.write(struct.pack(">hb", parent, kind(form, b["name"])))
        floats(out, *place(b["pivot"]), *turn(b.get("rotation", (0, 0, 0))))
    cubes = [(index[b["name"]], c) for b in bones if b["name"] not in forged for c in b.get("cubes", ())]
    out.write(struct.pack(">i", len(cubes)))
    for bone, c in cubes:
        x, y, z = c["origin"]
        w, h, d = c["size"]
        grow = c.get("inflate", 0.0)
        out.write(struct.pack(">h", bone))
        floats(out, x - grow, y - grow, -z - d - grow, w + 2 * grow, h + 2 * grow, d + 2 * grow)
        floats(out, *place(c.get("pivot", (0, 0, 0))), *turn(c.get("rotation", (0, 0, 0))))
        mask = sum(1 << i for i, f in enumerate(FACES) if f in c["uv"])
        out.write(struct.pack(">b", mask))
        for f in FACES:
            if f in c["uv"]:
                u = c["uv"][f]
                floats(out, u["uv"][0] / wide, u["uv"][1] / tall, u["uv_size"][0] / wide, u["uv_size"][1] / tall)
    faces = napoleon_blade.pieces() if forged else []
    out.write(struct.pack(">i", len(faces)))
    for bone, corners, uv, normal in faces:
        out.write(struct.pack(">h", index[bone]))
        floats(out, *(v for c in corners for v in c), *(v for u in uv for v in ((u[0] + SHEET) / wide, u[1] / tall)), *normal)
    out.write(struct.pack(">i", len(clips)))
    for name, clip in clips.items():
        text(out, name[len(CLIP):])
        floats(out, clip["animation_length"] * 20.0)
        out.write(struct.pack(">b", 1 if clip.get("loop") is True else 0))
        tracks = [(index[b], CHANNELS.index(ch), keys) for b, chs in clip["bones"].items() for ch, keys in chs.items()]
        out.write(struct.pack(">i", len(tracks)))
        for bone, channel, keys in tracks:
            keys = sorted((float(t), v) for t, v in keys.items())
            out.write(struct.pack(">hbi", bone, channel, len(keys)))
            for t, v in keys:
                v = turn(v) if channel == 0 else place(v) if channel == 1 else v
                floats(out, t * 20.0, *v)
    print(f"{form}: {len(bones)} bones, {len(cubes)} cubes, {len(faces)} faces, {len(clips)} clips")


def texture(pack, form):
    stem = PLACE[form][0]
    if form.startswith("napoleon"):
        fixed, tint = (Image.open(io.BytesIO(pack.read(f"dye/{stem}_{layer}.png"))).convert("RGBA") for layer in ("fixed", "tint"))
        fixed.paste(tint, (0, 0), tint.getchannel("A").point(lambda a: 255 if a else 0))
        if form in FORGED:
            whole = Image.new("RGBA", sheet(form, *fixed.size))
            whole.paste(fixed, (0, 0))
            whole.paste(napoleon_blade.paint(), (SHEET, 0))
            return whole
        return fixed
    return Image.open(io.BytesIO(pack.read(f"resources/assets/hexpiece/textures/entity/homies/{stem}.png"))).convert("RGBA")


def main():
    path = sys.argv[1] if len(sys.argv) > 1 else PACK
    out = io.BytesIO()
    out.write(b"HRIG" + struct.pack(">ii", 1, len(PLACE)))
    textures = os.path.join(ASSETS, "textures", "piece", "homies")
    os.makedirs(textures, exist_ok=True)
    with zipfile.ZipFile(path) as pack:
        for form in PLACE:
            bake(pack, form, out)
            texture(pack, form).save(os.path.join(textures, form + ".png"), optimize=True)
    with open(os.path.join(ASSETS, "soru", "homies.rig"), "wb") as f:
        f.write(gzip.compress(out.getvalue(), 9, mtime=0))
    print("homies.rig", len(out.getvalue()), "bytes,", os.path.getsize(f.name), "packed")


if __name__ == "__main__":
    main()
