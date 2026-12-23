#!/usr/bin/env python3
# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""The grown-ups' heads: every adult pirate, Marine and townsperson's own face and hair, painted here and shared with nobody.

A head is painted on the skin's own head layer and its hair's volume on the outer one, sixteen pixels a side: a grown face (level brows,
narrow eyes under a lid, the nose's bridge and tip, a mouth, cheekbones and a jaw in shade; for some a beard, stubble, laugh lines, a
scar, glasses, an eye patch) under a haircut of its own. PEOPLE names each look's, COLOURS its skin
and hair; tools/npc_skins.py dresses it. Beside each head, its shut eyes: the lids' skin and one dark line.
"""
import os
import sys

from PIL import Image

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from blink_lines import LASH  # noqa: E402

K = 2
FRONT = (8, 8)
HEAD = {"top": (8, 0, 16, 8), "bottom": (16, 0, 24, 8), "right": (0, 8, 8, 16), "front": (8, 8, 16, 16), "left": (16, 8, 24, 16),
        "back": (24, 8, 32, 16)}
HAT = {k: (a + 32, b, c + 32, d) for k, (a, b, c, d) in HEAD.items()}
EYES = {"brown": ("5a3520", "8a5a34"), "blue": ("2c5a9a", "6aa6dc"), "green": ("2f6a44", "6fb07a"), "grey": ("4c5866", "93a3b2"),
        "amber": ("8a5a18", "d09a3c"), "hazel": ("5c5226", "94854a"), "violet": ("54407e", "8f78b8"), "black": ("241c1c", "4a3a36")}

# The forehead's locks: how far down each of the face's sixteen columns the hair comes; the sides' and the back's length; the outer
# layer's (its fringe, its sides from the front edge back, its back), 0 for none.
CUTS = {
    "crop": ([7, 5, 4, 3, 3, 3, 3, 3, 3, 3, 3, 3, 3, 4, 5, 7], 7, 10),
    "part": ([9, 7, 5, 4, 3, 2, 2, 2, 3, 3, 4, 4, 5, 5, 7, 9], 9, 13),
    "slick": ([6, 4, 3, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 3, 4, 6], 9, 16),
    "shaggy": ([11, 10, 6, 5, 6, 4, 5, 4, 5, 4, 5, 6, 5, 6, 10, 11], 13, 16),
    "receding": ([8, 6, 4, 2, 1, 1, 1, 1, 1, 1, 1, 1, 2, 4, 6, 8], 9, 11),
    "shaved": ([3, 2, 2, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 2, 2, 3], 5, 8),
    "curls": ([10, 8, 5, 4, 5, 4, 3, 4, 3, 4, 5, 4, 5, 6, 8, 10], 10, 14),
    "long": ([16, 14, 8, 5, 4, 3, 2, 2, 2, 2, 3, 4, 5, 8, 14, 16], 16, 16),
    "swept": ([16, 13, 9, 7, 6, 5, 4, 3, 3, 2, 2, 3, 4, 6, 10, 14], 16, 16),
    "bob": ([14, 13, 7, 5, 5, 4, 4, 4, 4, 4, 4, 5, 5, 7, 13, 14], 13, 13),
    "bun": ([8, 5, 4, 3, 2, 2, 2, 2, 2, 2, 2, 2, 3, 4, 5, 8], 8, 11),
    "bangs": ([15, 12, 5, 5, 5, 5, 4, 5, 5, 4, 5, 5, 5, 5, 12, 15], 15, 16),
    "tail": ([10, 7, 5, 4, 3, 3, 2, 2, 2, 3, 4, 5, 6, 7, 9, 11], 9, 12),
    "waves": ([16, 15, 9, 6, 5, 5, 4, 3, 4, 5, 6, 7, 8, 10, 15, 16], 16, 16),
}

# Each look's own: cut, eyes, age (0 young grown-up, 1 in the prime, 2 older), and what else its face has.
PEOPLE = {
    "pirate": [("shaggy", "brown", 1, "stubble scar"), ("crop", "grey", 1, "goatee"), ("swept", "green", 0, "freckles"),
               ("tail", "amber", 1, "beauty"), ("slick", "black", 1, "moustache earring"), ("waves", "violet", 1, "earring"),
               ("receding", "blue", 2, "beard scar"), ("long", "amber", 1, "scar earring"), ("curls", "hazel", 0, "stubble patch"),
               ("bob", "brown", 0, "earring"), ("part", "green", 1, "beard"), ("bangs", "grey", 1, "patch")],
    "marine": [("crop", "blue", 0, ""), ("part", "brown", 1, "stubble"), ("bun", "green", 1, ""), ("bob", "blue", 0, "freckles"),
               ("slick", "grey", 1, "moustache"), ("tail", "hazel", 1, ""), ("receding", "black", 2, "beard"), ("bun", "amber", 2, "scar"),
               ("shaved", "hazel", 1, "scar stubble"), ("swept", "violet", 0, ""), ("crop", "green", 2, "moustache"),
               ("bangs", "brown", 1, "glasses")],
    "civilian": [("receding", "blue", 2, "beard"), ("tail", "brown", 1, "freckles"), ("part", "green", 1, "moustache"),
                 ("waves", "hazel", 1, "beauty"), ("curls", "brown", 0, "stubble"), ("bob", "blue", 0, ""), ("shaved", "grey", 1, "beard"),
                 ("bun", "green", 2, ""), ("shaggy", "hazel", 1, "stubble"), ("long", "brown", 1, "freckles"), ("crop", "black", 1, "goatee"),
                 ("bun", "grey", 1, "glasses"), ("slick", "brown", 2, "moustache"), ("bangs", "amber", 1, ""),
                 ("part", "violet", 2, "goatee"), ("swept", "blue", 1, "beauty"), ("receding", "grey", 2, "moustache glasses"),
                 ("bun", "violet", 2, "earring"), ("shaggy", "amber", 1, "beard"), ("tail", "green", 1, "scar"),
                 ("part", "hazel", 1, ""), ("crop", "amber", 1, "beard"), ("curls", "green", 2, "moustache"), ("slick", "blue", 1, "stubble"),
                 ("shaved", "brown", 1, "goatee"), ("receding", "hazel", 2, "stubble glasses"), ("waves", "brown", 1, ""),
                 ("bob", "hazel", 2, "glasses"), ("swept", "green", 1, "freckles"), ("bangs", "hazel", 1, "earring"), ("long", "grey", 1, "beauty"),
                 ("tail", "black", 1, "earring"), ("slick", "black", 1, "goatee"), ("shaved", "amber", 2, "beard")],
}

# Each look's skin and hair.
COLOURS = {
    "pirate": [
        "f6ded2 181010", "efb082 204040", "e6bea0 68b050", "e6bea0 404038", "fcdec6 284838", "fcd8c6 984868",
        "eacc96 202020", "e6bea0 b05080", "e4c096 8068b8", "fcdecc d8c8b0", "e2a172 083028", "fcd8d2 f8b078",
    ],
    "marine": [
        "e2a172 081028", "f6ded2 181010", "e6bea0 489888", "fcd8c6 608840", "e2a172 082818", "fcd8b4 b8a8c8",
        "eacc96 202020", "fceacc 98d0a8", "e6bea0 305018", "fcd8d2 74c4cc", "eacc96 202020", "e6bea0 264251",
    ],
    "civilian": [
        "e2a172 102808", "e6bea0 b07f50", "e6bea0 183050", "fcd8c6 804088", "f6ded2 0c1b16", "e6bea0 b05057",
        "efb082 351f40", "fcd8b4 9fb7d0", "e2a172 150827", "e6bea0 488098", "f6ded2 160c1b", "fceacc d097b6",
        "fcdec6 284838", "fcd8c6 98488f", "e2a172 072a30", "fcd8d2 f8b078", "eacc96 2b2014", "fcd8b4 b8a8c8",
        "e2a172 082818", "fcd8d2 74c4cc", "e2a172 081028", "eacc96 202020", "e6bea0 305018", "f6ded2 181010",
        "eacc96 202020", "efb082 204040", "fcdecc d8c8b0", "e6bea0 b05080", "e6bea0 404038", "f3cdb0 7a4a30",
        "e6bea0 68b050", "e6bea0 489888", "eacc96 202020", "f6ded2 181010",
    ],
}

# The looks that go under a hat, a cap or a scarf: their features sit a pixel lower, clear of its edge.
HATTED = {"pirate": {0, 1, 2, 3, 6, 7, 8, 9}, "marine": set(), "civilian": {0, 1, 4, 6, 8, 9, 10, 12, 13, 14, 15, 16, 18, 19}}


def rgb(code):
    return tuple(int(code[i:i + 2], 16) for i in (0, 2, 4))


def mul(c, k):
    return tuple(max(0, min(255, int(round(v * k)))) for v in c[:3])


def mix(a, b, t):
    return tuple(int(round(a[i] + (b[i] - a[i]) * t)) for i in range(3))


def strand(hair, x, r, rng, lift=1.0):
    k = 0.84 + 0.26 * ((x * 7 + 3) % 5) / 4.0 - 0.012 * r + (rng.random() - 0.5) * 0.05
    return mul(hair, k * lift)


def paint_hair(s, hair, cut, female):
    front, sides, back = CUTS[cut]
    rng = s.rng
    for name, layer in (("head", HEAD), ("hat", HAT)):
        lift = 1.0 if name == "head" else 1.06
        for rect in layer.values():
            if name == "hat":
                s.clear(rect)
        if name == "hat" and cut == "shaved":
            continue
        x0, y0, x1, y1 = layer["top"]
        for y in range(y0 * K, y1 * K):
            for x in range(x0 * K, x1 * K):
                if name == "head" or not (cut == "receding" and y >= (y1 - 3) * K and (x0 + 1) * K <= x < (x1 - 1) * K):
                    s.put(x, y, strand(hair, x, 0, rng, lift))
        for side, rows in (("right", sides), ("left", sides), ("back", back)):
            x0, y0, x1, _ = layer[side]
            for i in range((x1 - x0) * K):
                # the ear stands clear of short hair: the side's middle ends higher than its back
                near = i if side == "left" else 15 - i  # 0 at the face's edge
                n = rows
                if side != "back" and rows < 12:
                    n = rows - 2 if 4 <= near <= 8 else rows + (2 if near > 9 else 0)
                if name == "hat":
                    n = n - 1 - (i * 5 % 3) if n < 16 else 16 - (i * 7 % 3 if not female else 0)
                for r in range(max(0, min(16, n))):
                    s.put(x0 * K + i, y0 * K + r, strand(hair, x0 * K + i, r, rng, lift))
    # the forehead's locks, and on the outer layer the same a pixel shorter, broken into strands
    for i, n in enumerate(front):
        for r in range(n):
            s.put(FRONT[0] * K + i, FRONT[1] * K + r, strand(hair, 16 + i, r, rng))
        if cut not in ("shaved", "receding", "slick", "bun") and (i * 5 + 1) % 4:
            for r in range(max(0, n - 1)):
                s.put((FRONT[0] + 32) * K + i, FRONT[1] * K + r, strand(hair, 16 + i, r, rng, 1.06))
    # the root of the hair throws a soft shade on the forehead
    if cut == "bun":
        x0, y0, _, _ = HAT["top"]
        for y in range(5, 11):
            for x in range(5, 11):
                s.put(x0 * K + x, y0 * K + y, mul(hair, 0.78 if x in (5, 10) or y in (5, 10) else 1.18))


def paint_face(s, tone, hair, cut, eyes, age, extras, female, low):
    """The face; {low}: its features so many pixels lower, clear of a hat's brim."""
    ox, oy = FRONT[0] * K, FRONT[1] * K
    front = CUTS[cut][0]

    def edge(x, y, c):
        for at in (x, 15 - x):
            if y >= front[at]:
                s.put(ox + at, oy + y, c)

    def dot(x, y, c, over=False):
        y += low
        if 0 <= x < 16 and 0 <= y < 16 and (over or y >= front[x]):
            s.put(ox + x, oy + y, c)

    def pair(x, y, c, over=False):
        dot(x, y, c, over)
        dot(15 - x, y, c, over)

    dark, light = (rgb(c) for c in EYES[eyes])
    shade, deep, lit = mul(tone, 0.9), mul(tone, 0.78), mul(tone, 1.05)
    white = mix((244, 240, 234), tone, 0.12)
    brow = mul(hair, 0.62) if sum(hair) > 200 else mul(hair, 0.9)
    lid = mix(LASH[:3], hair, 0.15)
    for i in range(16):  # the shade under the hair, and the jaw's
        edge(i, front[i], mul(tone, 0.92))
    for r in range(11, 16):
        edge(0, r, deep if r > 12 else shade)
        edge(1, r, shade if r > 12 else mul(tone, 0.95))
    edge(1, 15, deep)
    edge(2, 15, shade)
    pair(2, 11, lit if female else mul(tone, 0.96))
    pair(3, 11, lit)
    pair(2, 12, mul(tone, 0.95 if female else 0.9))
    # the brows
    if female:
        for x, t in ((2, 0.55), (3, 0.2), (4, 0.2), (5, 0.4)):
            pair(x, 5, mix(brow, tone, t))
    else:
        for x in (2, 3, 4, 5):
            pair(x, 6, brow)
        for x in (3, 4):
            pair(x, 5, mix(brow, tone, 0.72))
    # the eyes: a lid's line over them, the iris and the white, the lower lid in shade
    for x in (2, 3, 4, 5):
        pair(x, 7, lid if female or x > 2 else mix(lid, tone, 0.35), True)
    if female:
        pair(1, 8, lid, True)
    for x, c in ((2, white), (3, dark), (4, light), (5, white)):
        dot(x, 8, c, True)
    for x, c in ((10, white), (11, light), (12, dark), (13, white)):
        dot(x, 8, c, True)
    if female:
        for x, c in ((2, mix(white, tone, 0.35)), (3, mul(dark, 0.9)), (4, dark), (5, mix(white, tone, 0.35))):
            pair(x, 9, c, True)
    else:
        for x in (2, 3, 4, 5):
            pair(x, 9, mul(tone, 0.84))
    # the nose
    for r in (8, 9, 10):
        dot(7, r, mul(tone, 1.03))
        dot(8, r, mul(tone, 0.93))
    for x, c in ((6, shade), (7, lit), (8, lit), (9, shade)):
        dot(x, 11, c)
    dot(7, 12, mul(tone, 0.85))
    dot(8, 12, mul(tone, 0.85))
    # the mouth
    if female:
        lip = mix((176, 74, 72), tone, 0.18)
        for x in (6, 7, 8, 9):
            dot(x, 13, mul(lip, 0.9))
        for x in (7, 8):
            dot(x, 14, mix(lip, tone, 0.3))
    else:
        for x in range(5, 11):
            dot(x, 13, mul(tone, 0.6) if 5 < x < 10 else mul(tone, 0.74))
        for x in (7, 8):
            dot(x, 14, mul(tone, 0.88))
    # the years: lines from the nose to the mouth, at the eyes' corners, across the forehead
    if age >= 1:
        pair(5, 12, mul(tone, 0.89))
    if age >= 2:
        pair(4, 13, mul(tone, 0.84))
        pair(1, 9, mul(tone, 0.82))
        pair(3, 10, mul(tone, 0.87))
        pair(4, 10, mul(tone, 0.87))
        for x in range(5, 11):
            dot(x, 4, mul(tone, 0.88))
    grey = mix(hair, (190, 188, 184), 0.35) if age >= 2 else hair
    if "stubble" in extras:
        for r in range(11, 16):
            for x in range(16):
                if (r - low > 12 or x < 4 or x > 11 or r - low == 12) and not (r - low == 13 and 5 <= x <= 10):
                    dot(x, r - low, mix(s.px[ox + x, oy + r][:3], mul(hair, 0.6), 0.12 + 0.13 * s.rng.random()))
    if "beard" in extras:
        for r in range(10 - low, 16 - low):
            for x in range(16):
                cheek = 1 if r <= 10 else 2 if r == 11 else 4 if r == 12 else 8
                if min(x, 15 - x) < cheek and not (r == 13 and 6 <= x <= 9):
                    dot(x, r, mul(grey, 0.74 + 0.22 * ((x * 5 + r * 3) % 4) / 3.0))
        for x in range(5, 11):
            dot(x, 12, mul(grey, 0.84))
    if "goatee" in extras:
        for x, r in ((5, 12), (6, 12), (9, 12), (10, 12), (5, 13), (10, 13), (5, 14), (6, 14), (7, 14), (8, 14), (9, 14), (10, 14), (6, 15), (7, 15),
                     (8, 15), (9, 15)):
            dot(x, r, mul(grey, 0.78 + 0.14 * ((x + r) % 2)))
    if "moustache" in extras:
        for x in range(4, 12):
            dot(x, 12, mul(grey, 0.8 + 0.14 * (x % 2)))
        pair(4, 13, mul(grey, 0.78))
    if "freckles" in extras:
        for x, r in ((3, 10), (5, 11), (2, 11), (4, 12)):
            pair(x, r, mul(tone, 0.86))
    if "beauty" in extras:
        dot(11, 13, mul(tone, 0.45))
    if "scar" in extras:
        for x, r in ((12, 5), (12, 6), (13, 9), (13, 10), (13, 11), (12, 12)):
            dot(x, r, mix(tone, (176, 84, 74), 0.6))
    if "patch" in extras:
        for x in range(1, 7):
            for r in range(6, 10):
                if not (r == 6 and x in (1, 6) or r == 9 and x in (1, 6)):
                    dot(x, r, (30, 26, 28) if (x + r) % 3 else (48, 42, 44), True)
        for i, r in enumerate(range(5, 1, -1)):
            for x in (7 + 2 * i, 8 + 2 * i):
                dot(x, r, (36, 30, 32), True)
    if "glasses" in extras:
        rim = (58, 46, 40)
        for x in range(1, 7):
            pair(x, 7, rim, True)
            pair(x, 10, rim, True)
        for r in (8, 9):
            pair(1, r, rim, True)
            pair(6, r, rim, True)
        dot(7, 8, rim, True)
        dot(8, 8, rim, True)
    if "earring" in extras:
        for side, i in (("right", 8), ("left", 7)):
            x0, y0, _, _ = HEAD[side]
            for r, c in ((11, "f0c850"), (12, "b8862a")):
                s.put(x0 * K + i, y0 * K + r, rgb(c))


def ears(s, tone, cut):
    """An ear on each side of the head, where the hair leaves it clear."""
    if CUTS[cut][1] >= 12:
        return
    for side, i in (("right", 7), ("left", 6)):
        x0, y0, _, _ = HEAD[side]
        for r in range(7, 11):
            for x in (0, 1, 2):
                s.put(x0 * K + i + x, y0 * K + r, mul(tone, 0.8 if x == 1 and r in (8, 9) else 1.02))
                hx, hy, _, _ = HAT[side]
                s.px[hx * K + i + x, hy * K + r] = (0, 0, 0, 0)


def shut_eyes(tone, extras, low):
    """The lids' skin over the eyes and one dark line across each (none under a patch)."""
    img = Image.new("RGBA", (64 * K, 64 * K), (0, 0, 0, 0))
    ox, oy = FRONT[0] * K, FRONT[1] * K + low
    for x in ((2, 3, 4, 5) if "patch" not in extras else ()) + (10, 11, 12, 13):
        for r in (7, 8, 9):
            img.putpixel((ox + x, oy + r), mul(tone, 0.96 if r < 9 else 0.92) + (255,))
        img.putpixel((ox + x, oy + 9), LASH)
    if "glasses" in extras:
        for x in (2, 3, 4, 5, 10, 11, 12, 13):
            img.putpixel((ox + x, oy + 7), (58, 46, 40, 255))
    return img


def colours(side, look):
    """The skin's tone and the hair's colour of {side}'s {look}."""
    return tuple(rgb(c) for c in COLOURS[side][look].split())


def locks(s, hair, cut, body, jacket):
    """Long hair down over the clothes: two locks before the shoulders and a fall down the back, on the torso's outer layer."""
    if cut not in ("long", "swept", "waves"):
        return
    rng = s.rng
    x0, y0, _, _ = jacket["front"]
    for i in (0, 1, 2, 13, 14, 15):
        n = 9 - 2 * min(i, 15 - i) + rng.randint(0, 2)
        for r in range(n):
            s.put(x0 * K + i, y0 * K + r, strand(hair, i, r, rng, 1.04))
    x0, y0, _, _ = jacket["back"]
    for i in range(1, 15):
        n = 13 - abs(i - 7.5) * 0.7 + rng.randint(0, 2)
        for r in range(int(n)):
            s.put(x0 * K + i, y0 * K + r, strand(hair, i, r, rng, 1.02 - 0.012 * r))


def paint(s, side, look, tone, hair, female):
    """The head of {side}'s {look} on the skin {s}; its shut eyes."""
    cut, eyes, age, extras = PEOPLE[side][look]
    extras = extras.split()
    for rect in HEAD.values():
        s.cloth(rect, tone, noise=0.01, top=1.02, bottom=0.95)
    paint_hair(s, hair, cut, female)
    ears(s, tone, cut)
    low = 1 if look in HATTED[side] else 0
    paint_face(s, tone, hair, cut, eyes, age, extras, female, low)
    return shut_eyes(tone, extras, low)
