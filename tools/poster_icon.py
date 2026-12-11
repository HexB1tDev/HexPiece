#!/usr/bin/env python3
# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""4.5.2: the Wanted Poster's icon (textures/item/wanted_poster.png, 16 x 16): a sheet of old parchment, its edges darker and a corner
curled, "WANTED" as a dark band across its top, a picture framed under it (a face's shape in sepia), the bounty's line of ink under
that and a pin at the top; and an enlarged view to judge it by (OUT, if given).

Usage: python3 tools/poster_icon.py [PREVIEW.png]
"""
import os
import sys

from PIL import Image

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
OUT = os.path.join(ROOT, "src", "main", "resources", "assets", "hexhaki", "textures", "item", "wanted_poster.png")

PAPER = (232, 215, 174, 255)
PAPER_DARK = (201, 176, 126, 255)
EDGE = (138, 106, 60, 255)
INK = (53, 38, 26, 255)
PHOTO = (191, 167, 122, 255)
FACE = (214, 170, 128, 255)
EYE = (40, 28, 20, 255)
HAIR = (70, 50, 34, 255)
PIN = (184, 50, 42, 255)


def main():
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    p = img.load()
    x0, y0, x1, y1 = 2, 1, 13, 15
    for y in range(y0, y1 + 1):
        for x in range(x0, x1 + 1):
            edge = x in (x0, x1) or y in (y0, y1)
            p[x, y] = EDGE if edge else PAPER
    # the paper darker toward its edges, a stain
    for y in range(y0 + 1, y1):
        p[x0 + 1, y] = PAPER_DARK
        p[x1 - 1, y] = PAPER_DARK if y % 3 else PAPER
    for x in range(x0 + 1, x1):
        p[x, y1 - 1] = PAPER_DARK
    # the curled corner (bottom right)
    p[x1, y1] = (0, 0, 0, 0)
    p[x1 - 1, y1] = EDGE
    p[x1, y1 - 1] = EDGE
    p[x1 - 1, y1 - 1] = PAPER_DARK
    # WANTED: a dark band of letters across the top
    for x in range(x0 + 2, x1 - 1):
        p[x, y0 + 2] = INK
        p[x, y0 + 3] = INK if x % 3 else PAPER_DARK
    # the picture: a frame, a face (hair, two eyes)
    fx0, fx1, fy0, fy1 = x0 + 2, x1 - 2, y0 + 5, y0 + 10
    for y in range(fy0, fy1 + 1):
        for x in range(fx0, fx1 + 1):
            p[x, y] = EDGE if x in (fx0, fx1) or y in (fy0, fy1) else PHOTO
    for x in range(fx0 + 1, fx1):
        p[x, fy0 + 1] = HAIR
        for y in range(fy0 + 2, fy1):
            p[x, y] = FACE if fx0 + 1 < x < fx1 - 1 or y > fy0 + 2 else HAIR
    p[fx0 + 2, fy0 + 3] = EYE
    p[fx1 - 2, fy0 + 3] = EYE
    # the bounty's line
    for x in range(x0 + 3, x1 - 2):
        p[x, y0 + 12] = INK if x % 3 else PAPER_DARK
    # the pin
    p[(x0 + x1) // 2, y0] = PIN
    img.save(OUT)
    if len(sys.argv) > 1:
        img.resize((256, 256), Image.NEAREST).save(sys.argv[1])
    print("wrote", OUT)


if __name__ == "__main__":
    main()
