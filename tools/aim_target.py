#!/usr/bin/env python3
# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""Paints the straw target of a shooting lesson (aim/Butt): its face with ten rings (aim/Lesson.RING), its back and rim of bound straw, its
wooden legs, a ball's hole and the ring that shows where the sight is.

Usage: python3 tools/aim_target.py
"""
import math
import os
import random

from PIL import Image

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
OUT = os.path.join(ROOT, "src/main/resources/assets/hexhaki/textures/piece/gun/target.png")
FACE = 0.65
ROUND = 0.705
RINGS = [(232, 224, 204), (222, 213, 192), (54, 52, 58), (68, 66, 72), (62, 116, 158), (78, 134, 176), (184, 58, 50), (204, 76, 62), (224, 178, 64), (240, 200, 88)]


def shade(c, by):
    return tuple(max(0, min(255, round(v * by))) for v in c)


def straw(rnd, i):
    base = (206, 170, 96) if i % 4 else (170, 132, 66)
    return shade(base, 0.9 + 0.2 * rnd.random())


def main():
    rnd = random.Random(7)
    img = Image.new("RGBA", (128, 128), (0, 0, 0, 0))
    px = img.load()
    for side in (0, 64):
        for y in range(64):
            for x in range(64):
                dx, dy = (x - 31.5) / 32.0 * ROUND, (y - 31.5) / 32.0 * ROUND
                r = math.hypot(dx, dy)
                if r > ROUND + 0.008:
                    continue
                turn = int((math.atan2(dy, dx) / math.pi + 1) * 11 + r * 30)
                if side == 0 and r < FACE:
                    ring = min(9, int(10 - r / 0.065))
                    c = shade(RINGS[ring], 0.95 + 0.07 * rnd.random())
                    if rnd.random() < 0.05:  # the straw through the worn paint
                        c = shade(straw(rnd, 1), 0.95)
                    if abs(r / 0.065 - round(r / 0.065)) < 0.16 and ring in (1, 3, 5, 7):
                        c = shade(c, 0.86)
                else:
                    c = straw(rnd, turn)
                    if side and int(r * 14) % 3 == 0:
                        c = shade(c, 0.8)
                px[side + x, y] = c + (255,)
    for x in range(64):  # the rim: straw laid round, two cords about it
        for y in range(12):
            c = straw(rnd, x // 2 + y)
            if y in (3, 8):
                c = shade((120, 78, 44), 0.9 + 0.2 * rnd.random())
            px[x, 64 + y] = c + (255,)
    for x in range(64):  # the bar
        for y in range(5):
            grain = 0.82 + 0.1 * math.sin(x * 0.35 + y) + 0.08 * rnd.random()
            px[x, 80 + y] = shade((132, 92, 56), grain * (1.08 if y == 0 else 0.86 if y == 4 else 1.0)) + (255,)
    for x in range(16):  # the legs
        for y in range(48):
            grain = 0.8 + 0.12 * math.sin(y * 0.4 + (x % 4) * 1.7) + 0.08 * rnd.random()
            px[64 + x, 80 + y] = shade((126, 86, 52), grain) + (255,)
    for x in range(8):
        for y in range(8):
            r = math.hypot(x - 3.5, y - 3.5)
            if r < 3.9:
                px[64 + x, 64 + y] = ((22, 16, 12) if r < 2.4 else (96, 74, 46)) + (255,)
            if r < 3.2:
                px[72 + x, 64 + y] = (255, 255, 255, 255)
    for x in range(32):
        for y in range(32):
            r = math.hypot(x - 15.5, y - 15.5)
            if 12.6 < r < 15.6:
                px[80 + x, 64 + y] = (255, 255, 255, 255)
            elif 11.8 < r <= 12.6 or 15.6 <= r < 16.2:
                px[80 + x, 64 + y] = (20, 22, 28, 255)
    os.makedirs(os.path.dirname(OUT), exist_ok=True)
    img.save(OUT, optimize=True)


if __name__ == "__main__":
    main()
