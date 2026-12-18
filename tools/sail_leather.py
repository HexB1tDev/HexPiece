#!/usr/bin/env python3
# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""The flagships' banner sails' back (client/fleet/SailBacks): warm brown leather, one image across a whole sail.

A flagship's banner sail spans her atlas's 256 x 256 cloth tile in a grid of 5 x 4 faces (51.2 x 64 pixels each), so the leather is
256 x 256 at the same density: hides stitched together along the sail's own seams (where its faces meet), each hide a touch its own
tone, a pebbled grain, worn lighter where it rubs and darker low down, and a hemmed border all round. Seeded: the same file each run.

Usage: python3 tools/sail_leather.py [out.png]   (default: the mod's src/main/resources/assets/hexhaki/textures/piece/fleet/sail_leather.png)
"""
import math
import os
import random
import sys

from PIL import Image

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
OUT = os.path.join(ROOT, "src", "main", "resources", "assets", "hexhaki", "textures", "piece", "fleet", "sail_leather.png")
SIZE = 256
COLUMNS, ROWS = 5, 4
BASE = (98, 57, 32)         # warm dark brown
STITCH = (184, 140, 92)     # waxed thread, aged
SEAM = (58, 32, 18)


def value_noise(rng, cells, size):
    """Smooth noise: a cells x cells lattice of randoms, bilinearly smoothed (wrapping)."""
    lattice = [[rng.random() for _ in range(cells)] for _ in range(cells)]
    out = [[0.0] * size for _ in range(size)]
    step = size / cells
    for y in range(size):
        fy = y / step
        y0 = int(fy) % cells
        y1 = (y0 + 1) % cells
        ty = fy - int(fy)
        ty = ty * ty * (3 - 2 * ty)
        for x in range(size):
            fx = x / step
            x0 = int(fx) % cells
            x1 = (x0 + 1) % cells
            tx = fx - int(fx)
            tx = tx * tx * (3 - 2 * tx)
            a = lattice[y0][x0] + (lattice[y0][x1] - lattice[y0][x0]) * tx
            b = lattice[y1][x0] + (lattice[y1][x1] - lattice[y1][x0]) * tx
            out[y][x] = a + (b - a) * ty
    return out


def seams():
    xs = [round(SIZE * k / COLUMNS) for k in range(1, COLUMNS)]
    ys = [round(SIZE * k / ROWS) for k in range(1, ROWS)]
    return xs, ys


def make():
    rng = random.Random(0x5A11)
    big = value_noise(rng, 6, SIZE)       # broad wear and tone
    mid = value_noise(rng, 24, SIZE)      # the pebbled grain
    fine = value_noise(rng, 96, SIZE)     # the pores
    xs, ys = seams()
    edges_x = [0] + xs + [SIZE]
    edges_y = [0] + ys + [SIZE]
    tone = {}
    for i in range(COLUMNS):
        for j in range(ROWS):
            tone[(i, j)] = 1.0 + rng.uniform(-0.11, 0.11)
    img = Image.new("RGBA", (SIZE, SIZE))
    px = img.load()
    for y in range(SIZE):
        j = max(k for k in range(ROWS) if edges_y[k] <= y)
        for x in range(SIZE):
            i = max(k for k in range(COLUMNS) if edges_x[k] <= x)
            k = tone[(i, j)]
            k *= 0.90 + 0.22 * big[y][x]
            grain = mid[y][x]
            k *= 0.86 + 0.18 * (1.0 if grain > 0.45 else grain / 0.45)  # pebbles: flat tops, darker hollows
            k *= 0.93 + 0.11 * fine[y][x]
            k *= 1.04 - 0.10 * (y / SIZE)  # darker low down
            # each hide's edge rounded off a little toward its seam
            dx = min(x - edges_x[i], edges_x[i + 1] - 1 - x)
            dy = min(y - edges_y[j], edges_y[j + 1] - 1 - y)
            d = min(dx, dy)
            if d < 4:
                k *= 0.84 + 0.04 * d
            r, g, b = (min(255, int(c * k)) for c in BASE)
            px[x, y] = (r, g, b, 255)
    # the seams between hides: a dark groove, thread running in and out a little to each side
    def stitch(x, y):
        if 0 <= x < SIZE and 0 <= y < SIZE:
            px[x, y] = STITCH + (255,)

    for sx in xs:
        for y in range(SIZE):
            px[sx, y] = SEAM + (255,)
            if sx - 1 >= 0:
                px[sx - 1, y] = tuple(int(c * 0.75) for c in px[sx - 1, y][:3]) + (255,)
        for y in range(2, SIZE - 2, 6):
            for off in (-3, 3):
                stitch(sx + off, y)
                stitch(sx + off, y + 1)
                stitch(sx + off, y + 2)
    for sy in ys:
        for x in range(SIZE):
            px[x, sy] = SEAM + (255,)
            if sy - 1 >= 0:
                px[x, sy - 1] = tuple(int(c * 0.75) for c in px[x, sy - 1][:3]) + (255,)
        for x in range(2, SIZE - 2, 6):
            for off in (-3, 3):
                stitch(x, sy + off)
                stitch(x + 1, sy + off)
                stitch(x + 2, sy + off)
    # the hem: a rolled, darker border with a running stitch inside it
    for t in range(SIZE):
        for d in range(5):
            shade = 0.58 + 0.07 * d
            for x, y in ((t, d), (t, SIZE - 1 - d), (d, t), (SIZE - 1 - d, t)):
                r, g, b, _ = px[x, y]
                px[x, y] = (int(r * shade), int(g * shade), int(b * shade), 255)
    for t in range(4, SIZE - 4, 6):
        for k in range(3):
            stitch(t + k, 7)
            stitch(t + k, SIZE - 8)
            stitch(7, t + k)
            stitch(SIZE - 8, t + k)
    # stains: a few darker blots, oil and salt
    for _ in range(9):
        cx, cy = rng.randrange(10, SIZE - 10), rng.randrange(10, SIZE - 10)
        rad = rng.uniform(3.0, 9.0)
        for y in range(int(cy - rad), int(cy + rad) + 1):
            for x in range(int(cx - rad), int(cx + rad) + 1):
                if 0 <= x < SIZE and 0 <= y < SIZE:
                    e = ((x - cx) ** 2 + (y - cy) ** 2) / (rad * rad) + 0.35 * (big[y][x] - 0.5)
                    if e < 1.0:
                        r, g, b, a = px[x, y]
                        if (r, g, b) != STITCH:
                            k = 1.0 - 0.16 * (1.0 - e)
                            px[x, y] = (int(r * k), int(g * k), int(b * k), a)
    # scuffs: a few soft lighter rubs where the sail meets the yard and the rigging
    for _ in range(14):
        cx, cy = rng.randrange(12, SIZE - 12), rng.randrange(12, SIZE - 12)
        rad = rng.uniform(4.0, 11.0)
        for y in range(int(cy - rad), int(cy + rad) + 1):
            for x in range(int(cx - rad * 1.6), int(cx + rad * 1.6) + 1):
                if 0 <= x < SIZE and 0 <= y < SIZE:
                    e = ((x - cx) / (rad * 1.6)) ** 2 + ((y - cy) / rad) ** 2
                    if e < 1.0:
                        lift = 1.0 + 0.12 * (1.0 - e) * (0.6 + 0.4 * fine[y][x])
                        r, g, b, a = px[x, y]
                        if (r, g, b) != STITCH:
                            px[x, y] = (min(255, int(r * lift)), min(255, int(g * lift)), min(255, int(b * lift)), a)
    return img


def main():
    out = sys.argv[1] if len(sys.argv) > 1 else OUT
    os.makedirs(os.path.dirname(out), exist_ok=True)
    make().save(out)
    print(out)


if __name__ == "__main__":
    main()
