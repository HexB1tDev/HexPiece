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

Usage: python3 tools/swim_skins.py [FOLDER]
"""
import math
import os
import random
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import adult_heads  # noqa: E402
import girls  # noqa: E402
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


def tints(part_name):
    """The source's bare skin at every pixel of a part's faces, by its own middle tone, channel by channel; 1 where it is dressed or its hair
    falls over it."""
    src = Image.open(SOURCE).convert("RGBA")
    part = {"body": ns.BODY, "right_arm": ns.R_ARM, "left_arm": ns.L_ARM, "right_leg": ns.R_LEG, "left_leg": ns.L_LEG}[part_name]
    out = {}
    for side, (x0, y0, x1, y1) in part.items():
        for y in range(y0, y1):
            for x in range(x0, x1):
                r, g, b, a = src.getpixel((x, y))
                bare = a > 200 and 0.02 < (r - g) / 255.0 < 0.2 and 0.02 < (g - b) / 255.0 < 0.16 and r > 200 and b > 140
                bare = bare and not ("arm" in part_name and y - y0 > 6)  # (its sleeves)
                out[side, x - x0, y - y0] = tuple(c / m for c, m in zip((r, g, b), BARE)) if bare else (1.0, 1.0, 1.0)
    return out


def bare(side, look):
    """A look's person ready for the water: the head as ever, the body the source's in its own skin, on the outer layer only the hair that falls
    over it."""
    skin, _ = ns.build(side, look, own=side == "civilian")
    s = ns.Skin(9000 + look)
    for region in (ns.HEAD, ns.HAT):
        for x0, y0, x1, y1 in region.values():
            box = (x0 * K, y0 * K, x1 * K, y1 * K)
            s.img.paste(skin.crop(box), box[:2])
    s.px = s.img.load()
    female = (ns.CIV_LOOKS if side == "civilian" else ns.LOOKS)[look][1] == 1
    girl, dye = girls.of(side, look) if female else (None, None)
    tone = girl.tone if girl else adult_heads.colours(side, look)[0]
    for name, part in (("body", ns.BODY), ("right_arm", ns.R_ARM), ("left_arm", ns.L_ARM), ("right_leg", ns.R_LEG), ("left_leg", ns.L_LEG)):
        for (face, dx, dy), tint in tints(name).items():
            x0, y0, _, _ = part[face]
            c = tuple(max(0, min(255, int(round(t * k)))) for t, k in zip(tone, tint))
            for i in range(K * K):
                s.put((x0 + dx) * K + i % K, (y0 + dy) * K + i // K, c)
    if girl:
        girl.hair(s.img, dye)
        closed(s.img)
    return s.img


# the row of the back (in units) by which hair falling over the top's band has parted into strands, never before
PARTS = 5


def closed(img):
    """The hair down the back whole as far as below the top's band, so that the band never shows as spots between the strands: every gap
    with hair to both sides of it is filled, a shade darker than the strand beside it, and each a little further down or less than the next."""
    px = img.load()
    x0, y0, x1, _ = ns.JACKET["back"]
    for y in range(y0 * K, (y0 + PARTS) * K + K):
        row = [x for x in range(x0 * K, x1 * K) if px[x, y][3] > 0]
        for x in range(row[0], row[-1]) if row else ():
            gap = (x - x0 * K) // K
            if px[x, y][3] or y >= (y0 + PARTS) * K + (gap * 5 % 3) * K // 2:
                continue
            r, g, b, _ = px[max(i for i in row if i < x), y]
            px[x, y] = (int(r * 0.86), int(g * 0.86), int(b * 0.88), 255)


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


def halter(s, pattern=None, trim=None):
    """The source's own top, pixel for pixel, its dark cloth lifted to greys so that it takes any colour; the band closed behind. {pattern}: on
    its cloth, {trim}: the lowest row's tone."""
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
                    k = max(0.5, min(1.0, 0.5 + (light - 41) / 74))
                    for i in range(K * K):
                        of = pattern(x - x0 + i % K / K, y - y0 + i // K / K) if pattern and side == "front" else 1.0
                        s.grey(x * K + i % K, y * K + i // K, trim if trim and side == "front" and y - y0 == 5 else min(1.0, k * 1.08) * of)
    s.fill(ns.BODY["back"], (4, 5), 0.66)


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


def sheet(n):
    s = Sheet(5000 + n)
    if n == 0:  # as the source has it
        halter(s), hips(s, plain, top=10, leg=1.5)
    elif n == 1:  # with a light edge
        halter(s, trim=1.0), hips(s, 0.7, top=10, leg=1.5, hem=False)
        for side in SIDES:
            s.fill(ns.BODY[side], (10, 10.5), 1.0)
    elif n == 2:
        halter(s, stripes), hips(s, stripes, top=10, leg=1.5)
    elif n == 3:
        halter(s, dots), hips(s, dots, top=10, leg=1.5)
    elif n == 4:
        halter(s, flowers), hips(s, flowers, top=10, leg=1.5)
    elif n == 5:  # a little pleated skirt over it
        halter(s), hips(s, plain, top=10)
        for part in PANTS:
            for side in SIDES:
                s.fill(part[side], (0, 3), lambda c, r: 0.96 if int(c * 2) % 2 else 0.78)
                s.fill(part[side], (2.5, 3), 1.0)
        for side in SIDES:
            s.fill(ns.JACKET[side], (10, 12), lambda c, r: 0.96 if int(c * 2) % 2 else 0.8)
    elif n == 6:  # a wrap round the hips
        halter(s), hips(s, 0.6, top=10)
        for side in SIDES:
            s.fill(ns.JACKET[side], (9.5, 12), flowers)
        for part, cut in zip(PANTS, (7.0, 3.5)):
            for side in SIDES:
                s.fill(part[side], (0, cut), flowers)
                s.fill(part[side], (cut - 0.5, cut), 1.0)
    elif n == 7:  # a swimmer's shorts
        halter(s, trim=0.62), shorts(s, plain, 3)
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


def main(out=ns.OUT):
    for side in ("pirate", "marine", "civilian"):
        for look in range(len(ns.CIV_LOOKS if side == "civilian" else ns.LOOKS)):
            bare(side, look).save(os.path.join(out, f"{side}_{look}_swim.png"), optimize=True)
    for n in range(WOMEN + MEN):
        sheet(n).save(os.path.join(out, f"swim_{n}.png"), optimize=True)
    print("swimwear:", WOMEN, "women's,", MEN, "men's")


if __name__ == "__main__":
    main(*sys.argv[1:2])
