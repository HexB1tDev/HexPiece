#!/usr/bin/env python3
# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""The named treasures' icons and item models (textures/item/trove_*.png, 64x64; models/item/trove_*.json), taken from their own meshes
(jewel/TroveArt) as tools/preview/TroveIcons draws them, large, on black and on white: cut out, fitted, brought down and outlined as
tools/ancient_icons.py does the cannons'.

    python3 tools/trove_icons.py DRAWN/ SHEET.png        (tools/dev/trove_icons.sh does both steps)
"""
import json
import os
import sys

import numpy as np
from PIL import Image, ImageEnhance

import ancient_icons as cannons

SIZE = 64
MODELS = os.path.join(os.path.dirname(os.path.dirname(os.path.abspath(__file__))), "src/main/resources/assets/hexhaki/models/item")
EDGE = {"halo": (70, 40, 6), "eye": (38, 8, 10), "tide": (8, 34, 40), "kasa": (30, 20, 14), "star": (44, 28, 8), "pelt": (24, 26, 34),
        "mask": (30, 6, 10), "wings": (22, 8, 34), "krakenling": (40, 10, 22), "horns": (30, 6, 8)}


def icon(folder, key):
    inner = SIZE - 2
    art = cannons.small(cannons.cut(folder, key), inner)
    rgb = ImageEnhance.Contrast(ImageEnhance.Color(Image.fromarray(art[:, :, :3])).enhance(1.12)).enhance(1.08)
    out = np.zeros((SIZE, SIZE, 4), np.uint8)
    out[1:-1, 1:-1, :3] = np.asarray(rgb)
    out[1:-1, 1:-1, 3] = art[:, :, 3]
    solid = out[:, :, 3] > 0
    near = np.zeros_like(solid)
    near[1:] |= solid[:-1]
    near[:-1] |= solid[1:]
    near[:, 1:] |= solid[:, :-1]
    near[:, :-1] |= solid[:, 1:]
    out[near & ~solid] = EDGE[key] + (255,)
    return Image.fromarray(out)


def main():
    drawn, sheet = sys.argv[1], Image.new("RGB", (5 * 200, 2 * 200), (139, 139, 139))
    for k, key in enumerate(EDGE):
        made = icon(drawn, key)
        made.save(os.path.join(cannons.ROOT, "trove_" + key + ".png"), optimize=True)
        with open(os.path.join(MODELS, "trove_" + key + ".json"), "w", encoding="utf-8") as h:
            h.write(json.dumps({"parent": "minecraft:item/generated", "textures": {"layer0": "hexhaki:item/trove_" + key}}, indent=2) + "\n")
        big = made.resize((192, 192), Image.NEAREST)
        sheet.paste(big, (k % 5 * 200 + 4, k // 5 * 200 + 4), big)
    sheet.save(sys.argv[2])


if __name__ == "__main__":
    main()
