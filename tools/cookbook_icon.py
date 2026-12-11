#!/usr/bin/env python3
# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""5.4.7: the cookbook's icon (textures/item/cookbook.png, 32 x 32, beside the owner's 64 x 64 foods): a leather-bound book, a little
turned, its cream pages showing along its right and bottom edges; a gold frame pressed into the cover, a gold fish in it and a gold title
band over the fish; a red ribbon hanging from between the pages; and an enlarged view to judge it by (PREVIEW, if given).

Usage: python3 tools/cookbook_icon.py [PREVIEW.png]
"""
import os
import sys

from PIL import Image

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
OUT = os.path.join(ROOT, "src", "main", "resources", "assets", "hexhaki", "textures", "item", "cookbook.png")

OUTLINE = (40, 24, 14, 255)
LEATHER = (110, 66, 36, 255)
LEATHER_LIGHT = (140, 88, 50, 255)
LEATHER_DARK = (82, 48, 26, 255)
SPINE = (66, 38, 20, 255)
SPINE_LIGHT = (96, 58, 32, 255)
GOLD = (214, 170, 72, 255)
GOLD_LIGHT = (246, 214, 120, 255)
GOLD_DARK = (150, 110, 40, 255)
PAGE = (240, 228, 196, 255)
PAGE_LINE = (204, 186, 146, 255)
RIBBON = (176, 46, 40, 255)
RIBBON_DARK = (120, 28, 26, 255)

# the fish on the cover, its head to the right: '#' gold, '+' its light, 'o' its eye, '-' its dark (fins, tail's edge)
FISH = [
    ".....--...",
    "#..######.",
    "##.+++++o#",
    ".##########"[:10],
    "##.######.",
    "#..#####..",
    "......-...",
]


def book():
    img = Image.new("RGBA", (32, 32), (0, 0, 0, 0))
    p = img.load()
    # the cover {x0..x1, y0..y1}; the pages show to its right (x1+1, x1+2) and under it (y1+1, y1+2), the book being a little turned
    x0, y0, x1, y1 = 4, 2, 25, 26
    # the pages' block behind the cover: right edge and bottom edge, lined
    for y in range(y0 + 2, y1 + 3):
        for x in range(x1 + 1, x1 + 4):
            p[x, y] = PAGE_LINE if (y % 2 == 0 and x < x1 + 3) else PAGE
    for x in range(x0 + 3, x1 + 4):
        for y in range(y1 + 1, y1 + 4):
            p[x, y] = PAGE_LINE if (x % 2 == 0 and y < y1 + 3) else PAGE
    # the back cover's edge under the pages
    for y in range(y0 + 3, y1 + 5):
        p[x1 + 4, y] = OUTLINE
    for x in range(x0 + 3, x1 + 5):
        p[x, y1 + 4] = OUTLINE
    for y in range(y0 + 2, y1 + 4):
        if p[x1 + 3, y][3] == 0:
            p[x1 + 3, y] = OUTLINE
    p[x1 + 4, y0 + 2] = (0, 0, 0, 0)
    p[x1 + 1, y0 + 1] = OUTLINE
    p[x1 + 2, y0 + 2] = OUTLINE
    p[x1 + 3, y0 + 2] = OUTLINE
    # the cover
    for y in range(y0, y1 + 1):
        for x in range(x0, x1 + 1):
            edge = x in (x0, x1) or y in (y0, y1)
            p[x, y] = OUTLINE if edge else LEATHER
    # rounded corners
    for (cx, cy) in ((x0, y0), (x1, y0), (x0, y1), (x1, y1)):
        p[cx, cy] = (0, 0, 0, 0) if (cx, cy) != (x1, y1) else OUTLINE
    p[x0 + 1, y0 + 1] = OUTLINE
    p[x1 - 1, y0 + 1] = OUTLINE
    p[x0 + 1, y1 - 1] = OUTLINE
    # the spine: a darker band along the left, with its two raised bands
    for y in range(y0 + 1, y1):
        p[x0 + 1, y] = SPINE if y not in (y0 + 1, y1 - 1) else OUTLINE
        p[x0 + 2, y] = SPINE_LIGHT
        p[x0 + 3, y] = SPINE
    for by in (y0 + 5, y1 - 5):
        for x in range(x0 + 1, x0 + 4):
            p[x, by] = GOLD_DARK
            p[x, by + 1] = GOLD
    # light on the cover's top and left, shade on its bottom and right
    for x in range(x0 + 4, x1):
        p[x, y0 + 1] = LEATHER_LIGHT
        p[x, y1 - 1] = LEATHER_DARK
    for y in range(y0 + 1, y1):
        p[x0 + 4, y] = LEATHER_LIGHT if y < y1 - 1 else LEATHER_DARK
        p[x1 - 1, y] = LEATHER_DARK
    # the gold frame pressed into the cover
    fx0, fy0, fx1, fy1 = x0 + 5, y0 + 3, x1 - 2, y1 - 3
    for x in range(fx0, fx1 + 1):
        p[x, fy0] = GOLD
        p[x, fy1] = GOLD_DARK
        p[x, fy0 + 1] = LEATHER_DARK
    for y in range(fy0, fy1 + 1):
        p[fx0, y] = GOLD
        p[fx1, y] = GOLD_DARK
    p[fx0, fy0] = GOLD_LIGHT
    p[fx1, fy1] = GOLD_DARK
    # the title band: two gold lines of lettering
    tx0, tx1 = fx0 + 3, fx1 - 3
    for x in range(tx0, tx1 + 1):
        p[x, fy0 + 3] = GOLD if (x - tx0) % 4 != 3 else LEATHER
    for x in range(tx0 + 2, tx1 - 1):
        p[x, fy0 + 5] = GOLD_DARK if (x - tx0) % 3 != 2 else LEATHER
    # the fish, centred in the frame under the title
    fw, fh = len(FISH[0]), len(FISH)
    ox = (fx0 + fx1 + 1 - fw) // 2
    oy = fy0 + 8
    for j, row in enumerate(FISH):
        for i, ch in enumerate(row):
            colour = {"#": GOLD, "+": GOLD_LIGHT, "o": OUTLINE, "-": GOLD_DARK}.get(ch)
            if colour:
                p[ox + i, oy + j] = colour
    # a little line of gold under the fish
    for x in range(fx0 + 4, fx1 - 3):
        p[x, fy1 - 2] = GOLD_DARK if x % 2 else LEATHER
    # the ribbon hanging from between the pages, at the bottom
    rx = x1 - 6
    for y in range(y1 + 1, y1 + 6):
        if y >= 32:
            break
        p[rx, y] = RIBBON
        p[rx + 1, y] = RIBBON_DARK
    p[rx, 31] = RIBBON_DARK
    p[rx + 1, 31] = (0, 0, 0, 0)
    return img


def main():
    img = book()
    os.makedirs(os.path.dirname(OUT), exist_ok=True)
    img.save(OUT)
    if len(sys.argv) > 1:
        big = Image.new("RGBA", (32 * 12 + 16 * 8 + 48 * 2, 32 * 12), (139, 139, 139, 255))
        enlarged = img.resize((32 * 12, 32 * 12), Image.NEAREST)
        big.paste(enlarged, (0, 0), enlarged)
        # at its sizes in game (16, 32 and 48 pixels, as the hotbar, the cookbook's ribbons and its page draw it)
        x = 32 * 12 + 16
        for size in (16, 32, 48):
            big.paste(img.resize((size, size), Image.NEAREST), (x, 40), img.resize((size, size), Image.NEAREST))
            x += size + 16
        big.save(sys.argv[1])
    print(f"cookbook icon -> {OUT}")


if __name__ == "__main__":
    main()
