#!/usr/bin/env python3
# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""6.6.7: the Ryu Ryu no Mi, Model: Allosaurus's inventory icon (32 x 32, the original fruits' style as tools/uo_icon.py and
tools/ito_icon.py draw them: a shaded fruit, a dark outline): a round fruit in the allosaurus's own teal, its skin swirled all over in deep
green, a short dark stem and a curved leaf hooked like a claw. Pillow.

Since 6.7.5 the fruit's icon is HexB1tDev's own 64 x 64 icon (input/fruit_icons, allosaurus_no_mi.png): this tool drew the first one and is kept
for reference only; running it would overwrite HexB1tDev's icon.

Usage: python3 tools/ryu_icon.py src/main/resources/assets/hexhaki/textures/item/ryu_ryu_no_mi.png [preview.png]
"""
import math
import sys

from PIL import Image

N = 32
BASE = (46, 150, 140)
DARK = (22, 84, 82)
LIGHT = (150, 228, 210)
OUTLINE = (14, 22, 24)
SWIRL = (12, 58, 56)
STEM = (92, 62, 38)
LEAF = (120, 196, 72)
LEAF_DARK = (62, 124, 40)


def mix(a, b, t):
    return tuple(int(round(a[i] + (b[i] - a[i]) * t)) for i in range(3))


def fruit(x, y):
    """Inside the fruit: a slightly flattened ball (its middle at 16, 19), a dip where the stem goes in."""
    dx = x - 16.0
    dy = (y - 19.0) * 1.08
    r = 10.6 - 1.4 * max(0.0, 1.0 - abs(dx) / 3.0) * (1.0 if y < 12.0 else 0.0)
    return math.hypot(dx, dy) < r and y < 30.4


def icon():
    img = Image.new("RGBA", (N, N), (0, 0, 0, 0))
    px = img.load()
    inside = {}
    for y in range(N):
        for x in range(N):
            if fruit(x + 0.5, y + 0.5):
                ux, uy = (x + 0.5 - 16.0) / 10.6, (y + 0.5 - 19.0) / 10.6
                z = math.sqrt(max(0.0, 1.0 - ux * ux - uy * uy))
                lit = max(0.0, -0.55 * ux - 0.55 * uy + 0.6 * z)
                inside[(x, y)] = lit
    for (x, y), lit in inside.items():
        step = math.floor(min(1.0, 0.3 + lit * 0.85) * 4.0) / 4.0
        col = mix(DARK, BASE, step)
        if lit > 0.82:
            col = mix(col, LIGHT, 0.65)
        px[x, y] = col + (255,)
    # the swirls: fat spirals of deep green spread over the whole skin (the Devil Fruit pattern), each with a pale edge on its lit side
    centres = [(12.0, 12.5), (20.5, 12.0), (8.5, 19.0), (16.0, 19.0), (23.5, 19.5), (11.5, 25.5), (20.0, 25.5)]
    dark = set()
    for n, (cx, cy) in enumerate(centres):
        turns = 1.2
        size = 3.3
        steps = 90
        for k in range(steps):
            a = turns * 2 * math.pi * k / steps + n * 1.7
            r = size * k / steps
            x = int(round(cx + math.cos(a) * r - 0.5))
            y = int(round(cy + math.sin(a) * r * 0.9 - 0.5))
            if (x, y) in inside:
                dark.add((x, y))
    for x, y in dark:
        px[x, y] = mix(SWIRL, DARK, inside[(x, y)] * 0.6) + (255,)
    for x, y in dark:
        q = (x - 1, y - 1)
        if q in inside and q not in dark and inside[q] > 0.35:
            px[q[0], q[1]] = mix(px[q[0], q[1]][:3], LIGHT, 0.45) + (255,)
    for y in range(N):
        for x in range(N):
            if (x, y) in inside:
                continue
            if any((x + ox, y + oy) in inside for ox, oy in ((1, 0), (-1, 0), (0, 1), (0, -1))):
                px[x, y] = OUTLINE + (255,)
    # the stem, short and dark, and a leaf hooked like a claw off to the left
    top = min(y for (x, y) in inside if x == 16)
    stem = [(16, top - 1), (16, top - 2), (17, top - 3), (17, top - 4)]
    leaf = [(15, top - 3), (14, top - 3), (13, top - 4), (12, top - 4), (11, top - 5), (14, top - 4), (13, top - 5), (12, top - 5),
            (11, top - 6), (10, top - 6), (10, top - 5)]
    for x, y in stem:
        if 0 <= y < N:
            px[x, y] = STEM + (255,)
    for i, (x, y) in enumerate(leaf):
        if 0 <= y < N:
            px[x, y] = (LEAF if y >= top - 4 and i % 2 == 0 else LEAF_DARK if i % 3 == 0 else LEAF) + (255,)
    drawn = set(stem) | set(leaf)
    for x, y in drawn:
        for ox, oy in ((1, 0), (-1, 0), (0, -1), (0, 1)):
            q = (x + ox, y + oy)
            if 0 <= q[1] < N and 0 <= q[0] < N and q not in drawn and q not in inside and px[q[0], q[1]][3] == 0:
                px[q[0], q[1]] = OUTLINE + (255,)
    return img


if __name__ == "__main__":
    image = icon()
    image.save(sys.argv[1])
    if len(sys.argv) > 2:
        image.resize((256, 256), Image.NEAREST).save(sys.argv[2])
