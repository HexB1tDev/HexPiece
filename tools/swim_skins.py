#!/usr/bin/env python3
# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""The people's swimwear (npc/Swim, client/npc/SwimWear): for every grown look of tools/npc_skins.py the same person bare-armed and
bare-legged in their own skin tone (<side>_<look>_swim.png: their own head and hair on a plain body, shaded as art/swim/bikini.png shades
one), and the swimwear itself as sheets in greys (swim_<n>.png: a woman's 0 to 7, a man's 8 to 11), laid over the body in the wearer's own
colour. A woman's top sits where art/swim/bikini.png has it, on the rows of the bust (FemaleBody.BUST_TOP to BUST_BOTTOM), and every
bottom covers the hips on all sides. The unused corner of each sheet holds the towel they lie on.

Usage: python3 tools/swim_skins.py [preview.png]
"""
import math
import os
import random
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import adult_heads  # noqa: E402
import npc_skins as ns  # noqa: E402
from PIL import Image  # noqa: E402

K = ns.K
SOURCE = os.path.join(ns.ROOT, "art/swim/bikini.png")
SIDES = ns.SIDES
LEGS = (ns.R_LEG, ns.L_LEG)
PANTS = (ns.R_PANTS, ns.L_PANTS)
ARMS = (ns.R_ARM, ns.L_ARM)
WOMEN = 8
MEN = 4
# where the towel is on a sheet (skin units): a slim skin leaves it unused
TOWEL = (56, 16, 64, 48)
# the source's own bare skin, by which its shading is measured
BARE = (237, 209, 186)


def shades(part_name):
    """How light the source is at every pixel of a part's faces, of its bare skin; 1 where it is dressed or its hair falls over it."""
    src = Image.open(SOURCE).convert("RGBA")
    part = {"body": ns.BODY, "right_arm": ns.R_ARM, "left_arm": ns.L_ARM, "right_leg": ns.R_LEG, "left_leg": ns.L_LEG}[part_name]
    out = {}
    for side, (x0, y0, x1, y1) in part.items():
        for y in range(y0, y1):
            for x in range(x0, x1):
                r, g, b, a = src.getpixel((x, y))
                k = 1.0
                if a > 200:
                    bare = 0.02 < (r - g) / 255.0 < 0.2 and 0.02 < (g - b) / 255.0 < 0.16 and r > 200 and b > 140
                    k = (r + g + b) / sum(BARE) if bare else 1.0
                out[side, x - x0, y - y0] = max(0.86, min(1.04, k))
    return out


def bare(side, look):
    """A look's person ready for the water: the head as ever, the body its own skin, on the outer layer only the hair that falls over it."""
    skin, _ = ns.build(side, look, own=side == "civilian")
    tone, hair = adult_heads.colours(side, look)
    s = ns.Skin(9000 + look)
    for region in (ns.HEAD, ns.HAT):
        for x0, y0, x1, y1 in region.values():
            box = (x0 * K, y0 * K, x1 * K, y1 * K)
            s.img.paste(skin.crop(box), box[:2])
    s.px = s.img.load()
    for name, part in (("body", ns.BODY), ("right_arm", ns.R_ARM), ("left_arm", ns.L_ARM), ("right_leg", ns.R_LEG), ("left_leg", ns.L_LEG)):
        for (face, dx, dy), k in shades(name).items():
            x0, y0, _, _ = part[face]
            for j in range(K):
                for i in range(K):
                    s.put((x0 + dx) * K + i, (y0 + dy) * K + j, ns.mul(tone, k * (1.0 + (s.rng.random() - 0.5) * 0.012)))
    adult_heads.locks(s, hair, adult_heads.PEOPLE[side][look][0], ns.BODY, ns.JACKET)
    return s.img


class Sheet(ns.Skin):
    """One swimsuit in greys: 1 is the wearer's colour itself."""

    def grey(self, x, y, k):
        v = max(0, min(255, int(round(255 * k * (1.0 + (self.rng.random() - 0.5) * 0.03)))))
        self.put(x, y, (v, v, v))

    def fill(self, rect, rows, tone, cols=None):
        """Rows (in units, halves too) of a face, or some of its columns, in {tone}: a number, or a function of (column, row) in units."""
        x0, y0, x1, y1 = rect
        c0, c1 = cols if cols else (0, x1 - x0)
        for y in range(int(round((y0 + rows[0]) * K)), int(round((y0 + rows[1]) * K))):
            for x in range(int(round((x0 + c0) * K)), int(round((x0 + c1) * K))):
                self.grey(x, y, tone((x / K) - x0, (y / K) - y0) if callable(tone) else tone)


def plain(col, row):
    return 0.93 - 0.02 * (row % 2)


def stripes(col, row):
    return 0.98 if int(row * 2) % 4 < 2 else 0.55


def dots(col, row):
    return 1.0 if int(col * 2) % 4 == (0 if int(row * 2) % 4 == 0 else 2) and int(row * 2) % 2 == 0 else 0.62


def flowers(col, row):
    c, r = int(col * 2) % 5, int(row * 2) % 5
    return 1.0 if (c, r) in ((1, 0), (0, 1), (2, 1), (1, 2)) else 0.8 if (c, r) == (1, 1) else 0.6


def straps(s, tone=0.8):
    """Over the shoulders and round the neck, where the source has them."""
    for col in (1, 6):
        s.fill(ns.BODY["front"], (0, 2), tone, (col, col + 1))
        s.fill(ns.BODY["top"], (0, 4), tone, (col, col + 1))
        s.fill(ns.BODY["back"], (0, 4), tone, (col, col + 1))


def band(s, tone, rows=(3.5, 5)):
    for side in ("right", "left", "back"):
        s.fill(ns.BODY[side], rows, tone)


def halter(s):
    """The source's own top, pixel for pixel, its dark cloth lifted to greys so that it takes any colour; the band closed behind."""
    src = Image.open(SOURCE).convert("RGBA")
    for part, rows in ((ns.BODY, 6), (ns.JACKET, 5)):
        for side in ("front", "right", "left", "back", "top"):
            x0, y0, x1, y1 = part[side]
            for y in range(y0, min(y1, y0 + rows)):
                for x in range(x0, x1):
                    r, g, b, a = src.getpixel((x, y))
                    light = (r + g + b) / 3
                    if a < 200 or light > 95:
                        continue  # nothing, or skin
                    for i in range(K * K):
                        s.grey(x * K + i % K, y * K + i // K, max(0.5, min(1.0, 0.5 + (light - 41) / 74)))
    s.fill(ns.BODY["back"], (4, 5), 0.66)


def cups(s, tone):
    """A cut after the source's: on the rows of the bust, a dip between, a firm band under it."""
    front = ns.BODY["front"]
    s.fill(front, (2.5, 5.5), tone)
    s.fill(front, (1.5, 2.5), tone, (0.5, 3.5))
    s.fill(front, (1.5, 2.5), tone, (4.5, 7.5))
    s.fill(front, (5.5, 6), 0.62)


def hips(s, tone, top=9.5, leg=2.0, hem=True):
    """The bottoms: round the hips, under them, and over the top of each leg, a little higher to the outside in front."""
    for side in SIDES:
        s.fill(ns.BODY[side], (top, 12), tone)
        s.fill(ns.BODY[side], (top, top + 0.5), 0.66)
    s.fill(ns.BODY["bottom"], (0, 4), 0.7)
    for leg_part, outside in zip(LEGS, ("right", "left")):
        s.fill(leg_part["top"], (0, 4), 0.75)
        for side in SIDES:
            s.fill(leg_part[side], (0, leg if side != outside else max(0.5, leg - 0.5)), tone)
            if hem:
                end = leg if side != outside else max(0.5, leg - 0.5)
                s.fill(leg_part[side], (end - 0.5, end), 0.68)


def shorts(s, tone, leg, top=9.5):
    for side in SIDES:
        s.fill(ns.BODY[side], (top, 12), tone)
        s.fill(ns.BODY[side], (top, top + 1), 0.6)
    s.fill(ns.BODY["bottom"], (0, 4), 0.7)
    for part in LEGS:
        s.fill(part["top"], (0, 4), 0.75)
        for side in SIDES:
            s.fill(part[side], (0, leg), tone)
            s.fill(part[side], (leg - 0.5, leg), 0.6)
    s.fill(ns.BODY["front"], (top + 0.5, top + 2), 1.0, (3.5, 4))  # the cord
    s.fill(ns.BODY["front"], (top + 0.5, top + 2), 1.0, (4.5, 5))


def torso(s, tone, front_top=1.5, back_top=2.5):
    s.fill(ns.BODY["front"], (front_top, 12), tone)
    for side in ("right", "left"):
        s.fill(ns.BODY[side], (3, 12), tone)
    s.fill(ns.BODY["back"], (back_top, 12), tone)


def sheet(n):
    s = Sheet(5000 + n)
    if n == 0:
        halter(s), hips(s, plain)
    elif n == 1:  # a bandeau
        s.fill(ns.BODY["front"], (1.5, 5.5), plain)
        s.fill(ns.BODY["front"], (1.5, 5.5), 0.66, (3.75, 4.25))
        band(s, plain, (2, 5)), hips(s, plain)
    elif n == 2:  # a swimmer's top and shorts
        s.fill(ns.BODY["front"], (1, 6.5), plain)
        band(s, plain, (1.5, 6.5))
        for side in SIDES:
            s.fill(ns.BODY[side], (6, 6.5), 0.6)
        straps(s, 0.93), shorts(s, plain, 3)
    elif n == 3:  # a one-piece
        torso(s, plain), straps(s, 0.93), hips(s, plain, top=11)
        s.fill(ns.BODY["front"], (6, 6.5), 0.68)
    elif n == 4:  # a sailor's one-piece
        torso(s, stripes), straps(s, 0.55), hips(s, stripes, top=11)
    elif n == 5:  # dots
        cups(s, dots), band(s, 0.62, (4, 5)), straps(s, 0.62), hips(s, dots)
    elif n == 6:  # a frilled one with a little skirt
        cups(s, plain), band(s, plain, (3, 5)), straps(s), hips(s, plain)
        s.fill(ns.JACKET["front"], (4.5, 6), lambda c, r: 1.0 if int(c * 2) % 2 else 0.74)
        for part in PANTS:
            for side in SIDES:
                s.fill(part[side], (0, 3), lambda c, r: 0.96 if int(c * 2) % 2 else 0.78)
                s.fill(part[side], (2.5, 3), 1.0)
        for side in SIDES:
            s.fill(ns.JACKET[side], (9.5, 12), lambda c, r: 0.96 if int(c * 2) % 2 else 0.8)
    elif n == 7:  # flowers, with a wrap round the hips
        cups(s, flowers), band(s, 0.6, (4, 5)), straps(s, 0.6), hips(s, 0.6)
        for side in SIDES:
            s.fill(ns.JACKET[side], (9, 12), flowers)
        for part, cut in zip(PANTS, (7.0, 3.5)):
            for side in SIDES:
                s.fill(part[side], (0, cut), flowers)
                s.fill(part[side], (cut - 0.5, cut), 1.0)
    elif n == 8:
        shorts(s, plain, 5)
    elif n == 9:
        shorts(s, stripes, 6)
    elif n == 10:
        shorts(s, flowers, 7)
    else:  # a band down each side
        shorts(s, plain, 5.5)
        for part, outside in zip(LEGS, ("right", "left")):
            s.fill(part[outside], (0, 5), 0.55, (1.25, 2.75))
        for side in ("right", "left"):
            s.fill(ns.BODY[side], (10.5, 12), 0.55, (1.25, 2.75))
    towel(s, n)
    return s.img


def towel(s, n):
    """Three weaves: broad stripes along it, bands across it, a border."""
    x0, y0, x1, y1 = TOWEL
    w, h = (x1 - x0) * K, (y1 - y0) * K
    for y in range(h):
        for x in range(w):
            kind = n % 3
            if kind == 0:
                k = 1.0 if x // (w // 8) % 2 else 0.7
            elif kind == 1:
                k = 0.68 if min(y, h - 1 - y) // 3 in (1, 3) else 0.97
            else:
                k = 0.66 if min(x, w - 1 - x) in (2, 3) or min(y, h - 1 - y) in (3, 4) else 0.95
            if min(y, h - 1 - y) == 0:
                k = 1.0 if x % 2 else 0.8  # the fringe
            s.grey(x0 * K + x, y0 * K + y, k)


def main():
    for side in ("pirate", "marine", "civilian"):
        for look in range(len(ns.CIV_LOOKS if side == "civilian" else ns.LOOKS)):
            bare(side, look).save(os.path.join(ns.OUT, f"{side}_{look}_swim.png"), optimize=True)
    for n in range(WOMEN + MEN):
        sheet(n).save(os.path.join(ns.OUT, f"swim_{n}.png"), optimize=True)
    print("swimwear:", WOMEN, "women's,", MEN, "men's")


if __name__ == "__main__":
    main()
