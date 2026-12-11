#!/usr/bin/env python3
# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""5.0.1: each fleet ship's deed icon (the owner: "we also need an icon for the ships that is like simple"): one 16 by 16 pixel-art
ship, the same drawing for every ship, in her own colours: her hull, her trim (her railings), her sails, her masts and her flags,
each the mean colour her model's texture gives those bones' faces (so a new ship, or a new model of one, gets her icon by herself).
build.py makes them (fleet_assets); this also writes a large preview: python3 tools/fleet_icon.py OUT.png [zip]
"""
import io
import json
import os
import sys
import zipfile

import numpy as np
from PIL import Image

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
ZIP = os.path.join(ROOT, "input", "fleet", "HexPiece_Modular_Fleet.zip")

# The drawing (bow to the right): . clear, o outline, H hull, h hull's shadow, T trim, S sail, s sail's shade, M mast, F flag.
SHIP = [
    "......F.....F...",
    "......MF....MF..",
    "....ssMss.ssMss.",
    "...sSSMSSsSSMSSs",
    "...SSSMSSSSSMSSS",
    "...SSSMSSSSSMSSS",
    "...sSSMSSsSSMSSs",
    "....ssMss.ssMss.",
    ".TT...M.....M..M",
    ".TTTTTTTTTTTTTTM",
    "..oHHHHHHHHHHHo.",
    "..ohHHHHHHHHHo..",
    "...ohhhhhhhho...",
    "....oooooooo....",
    "................",
    "................",
]


def face_colours(geo, tex, names):
    """The mean texture colour of the faces of the bones named {@code names} or name_..., their own cubes only (a mast's sails and flag
    are its children, not it)."""

    def under(b):
        return any(b["name"] == n or b["name"].startswith(n + "_") for n in names)

    h, w = tex.shape[:2]
    acc = []
    for b in geo["bones"]:
        if not under(b):
            continue
        for c in b.get("cubes", []):
            uv = c.get("uv")
            if not isinstance(uv, dict):
                continue
            for face in uv.values():
                u0, v0 = face["uv"]
                su, sv = face["uv_size"]
                a0, a1 = sorted((int(np.floor(u0)), int(np.ceil(u0 + su))))
                b0, b1 = sorted((int(np.floor(v0)), int(np.ceil(v0 + sv))))
                a0, b0 = max(0, min(w - 1, a0)), max(0, min(h - 1, b0))
                a1, b1 = max(a0 + 1, min(w, a1)), max(b0 + 1, min(h, b1))
                region = tex[b0:b1, a0:a1].reshape(-1, 3)
                acc.append((region.mean(axis=0), region.shape[0]))
    if not acc:
        return None
    total = sum(n for _, n in acc)
    return sum(c * n for c, n in acc) / total


def palette(geo, tex):
    """Her colours for the drawing (0..255 RGB)."""
    def pick(names, fallback):
        c = face_colours(geo, tex, names)
        return np.array(fallback, float) if c is None else c * 255.0

    hull = pick(["hull"], (110, 60, 40))
    trim = pick(["railings", "armor_plating"], (200, 160, 80))
    sail = pick(["sail"], (230, 225, 210))
    mast = pick(["mast"], (110, 80, 50))
    flag = pick(["flag"], (200, 40, 40))
    # sails a touch lighter than their mean (their shading darkens it), each colour kept readable on a slot
    sail = np.clip(sail * 1.12 + 8, 0, 255)
    return {
        "H": hull, "h": hull * 0.68, "T": trim, "S": sail, "s": sail * 0.8, "M": mast * 0.8, "F": flag,
        "o": np.minimum(hull * 0.35, 60),
    }


def icon(geo, tex):
    """Her 16 by 16 icon (RGBA)."""
    pal = palette(geo, tex)
    out = np.zeros((16, 16, 4), np.uint8)
    for y, row in enumerate(SHIP):
        for x, ch in enumerate(row):
            if ch == ".":
                continue
            out[y, x, :3] = np.clip(pal[ch], 0, 255).astype(np.uint8)
            out[y, x, 3] = 255
    return Image.fromarray(out, "RGBA")


def ship_files(pack):
    """Her geo (the model's first geometry) and texture (0..1 RGB) from a pack zip, by ship id."""
    out = {}
    names = pack.namelist()
    for name in names:
        if name.startswith("HexPiece_Fleet/assets/hexpiece/geo/") and name.endswith(".geo.json"):
            ship = name.rsplit("/", 1)[1][:-len(".geo.json")]
            tex = f"HexPiece_Fleet/assets/hexpiece/textures/entity/ship/{ship}.png"
            if tex not in names:
                continue
            geo = json.loads(pack.read(name))["minecraft:geometry"][0]
            img = np.asarray(Image.open(io.BytesIO(pack.read(tex))).convert("RGB")).astype(np.float32) / 255.0
            out[ship] = (geo, img)
    return out


def icon_png(geo, tex):
    buf = io.BytesIO()
    icon(geo, tex).save(buf, "PNG")
    return buf.getvalue()


def main():
    out = sys.argv[1]
    zpath = sys.argv[2] if len(sys.argv) > 2 else ZIP
    with zipfile.ZipFile(zpath) as pack:
        ships = ship_files(pack)
    tiles = []
    for ship, (geo, tex) in sorted(ships.items()):
        im = icon(geo, tex)
        slot = Image.new("RGBA", (18, 18), (139, 139, 139, 255))
        slot.alpha_composite(im, (1, 1))
        tiles.append(slot.resize((18 * 12, 18 * 12), Image.NEAREST))
    sheet = Image.new("RGBA", (len(tiles) * 18 * 12 + (len(tiles) - 1) * 12, 18 * 12), (255, 255, 255, 255))
    for i, t in enumerate(tiles):
        sheet.paste(t, (i * (18 * 12 + 12), 0))
    sheet.save(out)
    print(out, sorted(ships))


if __name__ == "__main__":
    main()
