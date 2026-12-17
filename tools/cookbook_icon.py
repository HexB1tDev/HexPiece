#!/usr/bin/env python3
# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""The cookbook's icon (textures/item/cookbook.png): 6.4.3, the cover HexB1tDev's Sea Living pack gives the book (64 x 64, a dark teal
captain's journal with a gold compass clasp), taken as it is from input/sea_living/Sea-Living.zip; it replaces the first, drawn icon.

Usage: python3 tools/cookbook_icon.py
"""
import os
import zipfile

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
PACK = os.path.join(ROOT, "input", "sea_living", "Sea-Living.zip")
COVER = "Sea-Living/resources/assets/hexhaki/textures/item/cookbook.png"
OUT = os.path.join(ROOT, "src", "main", "resources", "assets", "hexhaki", "textures", "item", "cookbook.png")


def main():
    with zipfile.ZipFile(PACK) as z:
        data = z.read(COVER)
    with open(OUT, "wb") as h:
        h.write(data)
    print(OUT)


if __name__ == "__main__":
    main()
