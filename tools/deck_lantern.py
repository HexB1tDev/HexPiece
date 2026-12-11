#!/usr/bin/env python3
# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""5.2.5 (the owner, testing 5.2.2: "these ship lights that you put in the decoration, they shouldn't be added like instantaneously to the
ship ... They are a thing that also needs to be crafted and placed. And this is not this is a requirement"): her deck lantern as a piece
of furniture, made of the flagships' own rail lantern (the Vermilion Wyrm's `lantern_0_0` bone in the owner's pack: a post 1.84 x 29.6 x
1.84 px, a collar, two caps and the glass between them), crafted and placed on her squares like every other piece.

Its cubes are lifted to the origin (the post's middle at x = z = 0, its foot at y = 0) and stood on a foot plate cut from the collar's own
swatch, so it reads as set on her planks; the regions of the Wyrm's atlas its faces show are packed into a 32 x 32 texture of its own
(the cabin collection's atlas, textures/dockyard.png, has no room left), every face's UV moved with its region.

Usage (from tools/dockyard_assets.py): lantern(wyrm_geo_bytes, wyrm_texture_bytes) -> (model dict, PNG bytes, bounds [[x,y,z],[x,y,z]]).
   or: python3 tools/deck_lantern.py OUT_DIR   (from the fleet pack: deck_lantern.geo.json, deck_lantern.png and its icon)
"""
import io
import json
import os
import re
import sys
import zipfile

from PIL import Image

BONE = "lantern_0_0"
SIZE = 32
GEOMETRY = "geometry.hexpiece.deck_lantern"
# the foot plate (px): wide as the collar is, a little wider, under the post
FOOT = (4.48, 1.28)


def _box(face):
    (u, v), (w, h) = face["uv"], face["uv_size"]
    return (min(u, u + w), min(v, v + h), max(u, u + w), max(v, v + h))


def lantern(geo_bytes, tex_bytes, bone=BONE):
    geo = json.loads(geo_bytes)["minecraft:geometry"][0]
    found = [b for b in geo["bones"] if b["name"] == bone]
    if not found or len(found[0].get("cubes", [])) < 3:
        raise RuntimeError(f"Deck lantern: the Wyrm's model has no {bone} with its post, caps and glass")
    cubes = found[0]["cubes"]
    if any(c.get("rotation") for c in cubes):
        raise RuntimeError("Deck lantern: a turned cube in the lantern (its foot would not stand level)")
    post = max(cubes, key=lambda c: c["size"][1])
    if post["size"][1] < 20:
        raise RuntimeError("Deck lantern: no post (a cube taller than 20 px) in the lantern")
    cx = post["origin"][0] + post["size"][0] / 2
    cz = post["origin"][2] + post["size"][2] / 2
    y0 = min(c["origin"][1] for c in cubes)
    collar = min((c for c in cubes if c is not post), key=lambda c: c["size"][0] * c["size"][2])
    foot = json.loads(json.dumps(collar))
    w, h = FOOT
    foot["origin"] = [cx - w / 2, y0 - h, cz - w / 2]
    foot["size"] = [w, h, w]
    for side in ("north", "south", "east", "west"):
        # the collar's swatch, its sides a texel tall as the plate is thin (its top and bottom as the collar's)
        f = foot["uv"][side]
        f["uv_size"] = [f["uv_size"][0], 1.0 if f["uv_size"][1] > 0 else -1.0]
    cubes = [foot] + cubes
    y0 -= h

    # its regions of her atlas: each face's box, overlapping or nested ones merged into blocks
    blocks = []
    for r in sorted({_box(f) for c in cubes for f in c["uv"].values()}):
        for i, b in enumerate(blocks):
            if r[0] < b[2] and b[0] < r[2] and r[1] < b[3] and b[1] < r[3] or (b[0] <= r[0] and r[2] <= b[2] and b[1] <= r[1] and r[3] <= b[3]):
                blocks[i] = (min(r[0], b[0]), min(r[1], b[1]), max(r[2], b[2]), max(r[3], b[3]))
                break
        else:
            blocks.append(r)
    tex = Image.open(io.BytesIO(tex_bytes)).convert("RGBA")
    out = Image.new("RGBA", (SIZE, SIZE), (0, 0, 0, 0))
    at = {}
    x = 0
    for b in blocks:
        bw, bh = int(b[2] - b[0]), int(b[3] - b[1])
        if x + bw > SIZE or bh > SIZE:
            raise RuntimeError(f"Deck lantern: its regions do not fit a {SIZE} x {SIZE} texture")
        out.paste(tex.crop((int(b[0]), int(b[1]), int(b[2]), int(b[3]))), (x, 0))
        at[b] = (x - b[0], -b[1])
        x += bw + 1

    new = []
    for c in cubes:
        n = json.loads(json.dumps(c))
        n["origin"] = [round(c["origin"][0] - cx, 4), round(c["origin"][1] - y0, 4), round(c["origin"][2] - cz, 4)]
        for f in n["uv"].values():
            box = _box(f)
            b = next(b for b in blocks if b[0] <= box[0] and box[2] <= b[2] and b[1] <= box[1] and box[3] <= b[3])
            dx, dy = at[b]
            f["uv"] = [f["uv"][0] + dx, f["uv"][1] + dy]
        new.append(n)
    model = {"format_version": "1.12.0", "minecraft:geometry": [{
        "description": {"identifier": GEOMETRY, "texture_width": SIZE, "texture_height": SIZE},
        "bones": [{"name": "deck_lantern", "pivot": [0, 0, 0], "cubes": new}]}]}
    xs = [v for c in new for v in (c["origin"][0], c["origin"][0] + c["size"][0])]
    ys = [v for c in new for v in (c["origin"][1], c["origin"][1] + c["size"][1])]
    zs = [v for c in new for v in (c["origin"][2], c["origin"][2] + c["size"][2])]
    # GeckoLib mirrors x (-(o + s)..-o): symmetric here, its bounds as the game reads them
    bounds = [[round(-max(xs) / 16, 4), round(min(ys) / 16, 4), round(min(zs) / 16, 4)],
              [round(-min(xs) / 16, 4), round(max(ys) / 16, 4), round(max(zs) / 16, 4)]]
    buf = io.BytesIO()
    out.save(buf, "PNG")
    return model, buf.getvalue(), bounds


LANTERN_BONE = re.compile(r"lantern_\d+_\d+")


def unlit(geo_bytes):
    """5.2.5: a ship's model with her own rail lanterns taken out (the flagships' eight `lantern_N_M` bones emptied of their cubes, the
    bones kept: her clips and her look's choices may name them): her lights are the lanterns she is given, crafted and placed. Returns
    (bytes, how many bones were emptied)."""
    root = json.loads(geo_bytes)
    n = 0
    for b in root["minecraft:geometry"][0]["bones"]:
        if LANTERN_BONE.fullmatch(b["name"]) and b.get("cubes"):
            b["cubes"] = []
            n += 1
    return (json.dumps(root, separators=(",", ":")).encode("utf-8") if n else geo_bytes), n


def main():
    sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
    import furniture_icons
    root = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
    with zipfile.ZipFile(os.path.join(root, "input", "fleet", "HexPiece_Modular_Fleet.zip")) as z:
        geo = z.read("HexPiece_Fleet/assets/hexpiece/geo/vermilion_wyrm.geo.json")
        tex = z.read("HexPiece_Fleet/assets/hexpiece/textures/entity/ship/vermilion_wyrm.png")
    model, png, bounds = lantern(geo, tex)
    out = sys.argv[1]
    os.makedirs(out, exist_ok=True)
    with open(os.path.join(out, "deck_lantern.geo.json"), "w") as h:
        json.dump(model, h, indent=1)
    with open(os.path.join(out, "deck_lantern.png"), "wb") as h:
        h.write(png)
    furniture_icons.render(model, Image.open(io.BytesIO(png)), size=256, scale=2).save(os.path.join(out, "deck_lantern_icon.png"))
    print("bounds", bounds)
    for c in model["minecraft:geometry"][0]["bones"][0]["cubes"]:
        print(c["origin"], c["size"], {k: (f["uv"], f["uv_size"]) for k, f in c["uv"].items() if k in ("north", "up")})


if __name__ == "__main__":
    main()
