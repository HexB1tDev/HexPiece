#!/usr/bin/env python3
# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""4.2.6: the Love Kibble's icon (textures/item/love_kibble.png, 16 x 16): a heart-shaped biscuit, lit from the top left, a pink heart
of glaze on it with its shine, a few crumbs baked in; and an enlarged view to judge it by (OUT, if given).

Usage: python3 tools/kibble_icon.py [PREVIEW.png]
"""
import os
import sys

from PIL import Image

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
OUT = os.path.join(ROOT, "src", "main", "resources", "assets", "hexhaki", "textures", "item", "love_kibble.png")

HEART = [
    "................",
    "................",
    "...###....###...",
    "..#####..#####..",
    ".##############.",
    ".##############.",
    ".##############.",
    "..############..",
    "...##########...",
    "....########....",
    ".....######.....",
    "......####......",
    ".......##.......",
    "................",
    "................",
    "................",
]
# the glaze: a small heart in the middle, its shine (s)
GLAZE = {
    (5, 5): "g", (6, 5): "s", (9, 5): "g", (10, 5): "s",
    (4, 6): "g", (5, 6): "s", (6, 6): "g", (7, 6): "g", (8, 6): "g", (9, 6): "g", (10, 6): "g", (11, 6): "g",
    (5, 7): "g", (6, 7): "g", (7, 7): "g", (8, 7): "g", (9, 7): "g", (10, 7): "g",
    (6, 8): "g", (7, 8): "g", (8, 8): "g", (9, 8): "g",
    (7, 9): "g", (8, 9): "g",
}
CRUMBS = [(3, 4), (12, 5), (4, 8), (11, 8), (8, 11)]
OUTLINE = (74, 38, 18, 255)
LIGHT = (234, 178, 112, 255)
MID = (204, 140, 78, 255)
SHADOW = (156, 96, 46, 255)
CRUMB = (120, 70, 32, 255)
GLAZE_C = (240, 84, 150, 255)
GLAZE_DARK = (196, 50, 112, 255)
SHINE = (255, 200, 225, 255)


def inside(x, y):
    return 0 <= x < 16 and 0 <= y < 16 and HEART[y][x] == "#"


def icon():
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    px = img.load()
    for y in range(16):
        for x in range(16):
            if not inside(x, y):
                continue
            edge = not all(inside(x + dx, y + dy) for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)))
            if edge:
                px[x, y] = OUTLINE
                continue
            # lit from the top left: a pixel by the outline up or left is light, down or right is shadow
            up_left = not inside(x - 1, y) or not inside(x, y - 1) or not inside(x - 2, y) or not inside(x, y - 2)
            down_right = not inside(x + 1, y) or not inside(x, y + 1) or not inside(x + 1, y + 1)
            px[x, y] = SHADOW if down_right else LIGHT if up_left else MID
    for (x, y) in CRUMBS:
        if inside(x, y):
            px[x, y] = CRUMB
    for (x, y), kind in GLAZE.items():
        px[x, y] = SHINE if kind == "s" else GLAZE_C
    # the glaze's own shadow on its lower right edge
    for (x, y), kind in GLAZE.items():
        if kind == "g" and (x + 1, y) not in GLAZE and (x, y + 1) not in GLAZE:
            px[x, y] = GLAZE_DARK
    return img


def main():
    img = icon()
    img.save(OUT)
    if len(sys.argv) > 1:
        # judged as it shows: in a slot (the inventory's grey) and in the hand's size, enlarged
        view = Image.new("RGBA", (16 * 20 + 40, 16 * 20 + 40), (139, 139, 139, 255))
        view.alpha_composite(img.resize((320, 320), Image.NEAREST), (20, 20))
        small = Image.new("RGBA", (420 + 20, 360), (198, 198, 198, 255))
        small.alpha_composite(view, (0, 0))
        for i, s in enumerate((2, 3, 4)):
            small.alpha_composite(img.resize((16 * s, 16 * s), Image.NEAREST), (370, 20 + i * 80))
        small.convert("RGB").save(sys.argv[1])
    print("wrote", OUT)


if __name__ == "__main__":
    main()
