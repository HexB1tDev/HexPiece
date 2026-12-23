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
EYES = {"brown": ("5a3018", "a0683a"), "blue": ("2458a8", "6cb4f0"), "green": ("1f7044", "6cc880"), "grey": ("4a5870", "a0b4c8"),
        "amber": ("a05e10", "f0b03c"), "hazel": ("5e5420", "a8984a"), "violet": ("5a3c9c", "a888e0"), "black": ("241c1c", "5a4640"), "red": ("8e1e28", "e0585a"), "teal": ("1a6a74", "58c8c4")}

# The forehead's locks: how far down each of the face's sixteen columns the hair comes; how far down the sides and the back; how much of
# the fringe stands off the head (the outer layer's: 0 none, 1 all of it).
CUTS = {
    "crop": ([8, 6, 5, 4, 5, 5, 4, 5, 4, 5, 4, 4, 5, 5, 6, 8], 7, 11, 1.0),
    "part": ([11, 9, 7, 6, 6, 5, 4, 3, 2, 3, 4, 5, 6, 7, 9, 11], 10, 14, 1.0),
    "slick": ([8, 6, 4, 3, 3, 2, 3, 2, 2, 2, 3, 6, 5, 4, 6, 8], 9, 15, 1.0),
    "shaggy": ([12, 11, 7, 5, 6, 7, 5, 4, 5, 6, 4, 5, 7, 6, 10, 12], 13, 16, 1.0),
    "receding": ([8, 6, 4, 2, 2, 1, 1, 1, 1, 1, 1, 2, 2, 4, 6, 8], 9, 12, 0.0),
    "shaved": ([3, 2, 2, 1, 1, 1, 1, 1, 1, 1, 1, 1, 1, 2, 2, 3], 5, 8, 0.0),
    "curls": ([10, 9, 6, 5, 6, 5, 4, 5, 5, 4, 5, 6, 5, 7, 9, 10], 11, 15, 1.0),
    "long": ([16, 15, 11, 8, 6, 5, 5, 4, 3, 4, 5, 6, 8, 11, 15, 16], 16, 16, 1.0),
    "swept": ([16, 14, 9, 7, 7, 6, 6, 5, 5, 4, 3, 3, 4, 7, 13, 16], 16, 16, 1.0),
    "bob": ([15, 14, 7, 5, 5, 6, 5, 5, 4, 5, 5, 6, 5, 7, 14, 15], 14, 13, 1.0),
    "bun": ([14, 11, 6, 5, 5, 4, 4, 3, 2, 3, 3, 4, 5, 6, 10, 13], 8, 9, 0.5),
    "bangs": ([16, 13, 6, 6, 5, 6, 6, 5, 6, 5, 6, 6, 5, 6, 13, 16], 16, 16, 1.0),
    "tail": ([14, 11, 7, 6, 6, 5, 5, 4, 3, 4, 4, 5, 6, 7, 11, 14], 9, 13, 1.0),
    "waves": ([16, 15, 11, 7, 6, 6, 5, 4, 5, 6, 6, 7, 8, 12, 16, 16], 16, 16, 1.0),
    "drape": ([16, 16, 14, 13, 13, 12, 10, 7, 5, 4, 3, 4, 5, 8, 14, 16], 16, 16, 1.0),
}

# The eyes' shapes, the left one's (columns 0 to 7 of the face, the right one is its mirror), from the brow's row down: b the brow, l the
# lashes, d the lid's shadow, w the white, I and i the iris, dark and light, p the light in it, e the shade under it.
SHAPES = {
    # a woman's
    "soft": (5, ["..bbb...", "........", ".lllll..", ".lwIIw..", "..wIpw..", "...ii..."]),
    "cat": (5, [".bbbb...", "........", "l.llll..", ".llIIl..", "..wIpw..", "...ii..."]),
    "heavy": (5, ["..bbbb..", "........", "..dddd..", ".lllll..", "..wIIw..", "..wipw.."]),
    "sharp": (5, [".bb.....", "...bbb..", ".lllll..", "..wIIl..", "..wIpw.."]),
    # a man's
    "keen": (5, [".bbb....", "..bbbb..", "..llll..", "..wIIl..", "..wIpw.."]),
    "calm": (5, ["..bbbb..", "........", "..llll..", "..wIIw..", "..wIpw.."]),
    "hard": (6, [".bbbbb..", "..llll..", "..wIpw..", "..eeee.."]),
    "narrow": (5, ["..bbbb..", "........", "..dddd..", "..llll..", "..wIpw.."]),
}

# The mouths, the whole face's sixteen columns from the row given: m the line or the lip, M the lower lip, c its
# corners, t teeth.
MOUTHS = {
    "lips": (13, ["......mmmm......", ".......MM......."]),
    "smile": (12, [".....c....c.....", "......mmmm......", ".......MM......."]),
    "smirk": (12, ["..........c.....", "......mmmm......", ".......MM......."]),
    "line": (13, ["......mmmm......"]),
    "set": (13, [".....mmmmmm....."]),
    "grin": (12, [".....c....c.....", "......tttt......", "......cccc......"]),
    "half": (12, ["..........c.....", "......mmmm......"]),
}

# Each look's own: cut, eyes, their shape, the mouth, age (0 young grown-up, 1 in the prime, 2 older), and what else its face has.
PEOPLE = {
    "pirate": [("shaggy", "brown", "keen", "half", 1, "stubble scar"), ("crop", "grey", "calm", "line", 1, "goatee"),
               ("swept", "green", "cat", "smirk", 1, "beauty"), ("tail", "amber", "sharp", "smile", 1, "scar"),
               ("part", "red", "keen", "half", 1, "earring"), ("waves", "violet", "cat", "smirk", 1, "earring"),
               ("receding", "blue", "hard", "line", 2, "beard scar"), ("long", "red", "heavy", "smirk", 1, "earring"),
               ("shaggy", "blue", "keen", "grin", 1, "patch stubble"), ("bob", "teal", "heavy", "smirk", 1, "earring"),
               ("part", "green", "keen", "half", 1, "beard"), ("long", "amber", "cat", "smirk", 1, "patch")],
    "marine": [("crop", "blue", "keen", "line", 1, ""), ("part", "grey", "calm", "half", 1, "stubble"), ("bun", "teal", "soft", "lips", 1, ""),
               ("bob", "blue", "sharp", "smile", 1, "beauty"), ("shaggy", "green", "keen", "line", 1, ""),
               ("tail", "violet", "heavy", "lips", 1, ""), ("receding", "black", "hard", "set", 2, "beard"),
               ("drape", "amber", "sharp", "lips", 1, "scar"), ("crop", "green", "keen", "line", 1, "scar"),
               ("swept", "violet", "cat", "smile", 1, ""), ("slick", "teal", "keen", "half", 1, "stubble"),
               ("bangs", "green", "soft", "lips", 1, "glasses")],
    "civilian": [("shaggy", "blue", "calm", "line", 1, "stubble"), ("tail", "brown", "soft", "smile", 1, "freckles"),
                 ("part", "green", "calm", "half", 1, ""), ("waves", "violet", "heavy", "lips", 1, "beauty"),
                 ("curls", "brown", "keen", "half", 1, "stubble"), ("bob", "blue", "sharp", "smirk", 1, ""),
                 ("shaved", "grey", "hard", "set", 1, "beard"), ("bun", "green", "soft", "smile", 2, ""),
                 ("shaggy", "hazel", "calm", "half", 1, "stubble"), ("long", "teal", "soft", "smile", 1, "freckles"),
                 ("crop", "red", "hard", "line", 1, "goatee"), ("bun", "teal", "sharp", "lips", 1, "glasses"),
                 ("crop", "brown", "calm", "half", 1, "stubble"), ("bangs", "amber", "soft", "smile", 1, ""),
                 ("part", "violet", "narrow", "half", 2, "goatee"), ("swept", "blue", "heavy", "smirk", 1, "beauty"),
                 ("receding", "grey", "calm", "line", 2, "moustache glasses"), ("bun", "violet", "heavy", "lips", 2, "earring"),
                 ("shaggy", "amber", "keen", "half", 1, "beard"), ("tail", "blue", "cat", "smirk", 1, "scar"),
                 ("part", "amber", "keen", "half", 1, ""), ("part", "amber", "keen", "half", 1, "stubble"),
                 ("curls", "green", "calm", "half", 1, "stubble"), ("slick", "blue", "keen", "half", 1, ""),
                 ("shaggy", "brown", "calm", "half", 1, ""), ("receding", "hazel", "calm", "half", 2, "stubble glasses"),
                 ("waves", "brown", "heavy", "smile", 1, ""), ("long", "red", "cat", "smirk", 1, "beauty"),
                 ("bob", "grey", "sharp", "lips", 1, "earring"), ("bangs", "hazel", "soft", "smile", 1, "freckles"),
                 ("drape", "green", "heavy", "lips", 1, ""), ("tail", "teal", "sharp", "smile", 1, "earring"),
                 ("slick", "red", "keen", "half", 1, "goatee"), ("part", "grey", "calm", "line", 2, "beard")],
}

# Hair of two colours: what its ends turn to.
TIPS = {
    "pirate": {2: "d8f070", 5: "f0a0c0", 7: "ffb8d8", 8: "c0a0f0", 9: "78c8d8", 11: "ffe8b0"},
    "marine": {2: "a8f0dc", 5: "f0d8f8", 7: "e8fff0", 9: "d0fbff", 11: "58a8b8"},
    "civilian": {3: "d890d8", 5: "f0a090", 9: "a8e0f0", 11: "f8d8e8", 13: "e8a0dc", 15: "ffe8c0", 17: "f4e8ff", 19: "d0fbff", 27: "f0a0c8",
                 30: "c8f098", 31: "a0f0e0"},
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


def strand(hair, u, r, rng, lift=1.0, tips=None):
    """The hair's colour {u} pixels round the head and {r} down from the crown: locks two or three pixels wide, a band of light across
    them, their ends darker, or turned to the colour of the {tips}."""
    lock = (u * 5 // 13) * 7 % 5
    k = 0.90 + 0.045 * lock - (0.10 if u * 5 % 13 < 5 else 0.0)
    shine = 3 + lock % 3
    k += 0.17 if r == shine else 0.09 if abs(r - shine) == 1 else 0.0
    k -= 0.011 * max(0, r - 6)
    base = mix(hair, tips, max(0.0, min(1.0, (r - 7) / 7.0))) if tips else hair
    if sum(hair) < 130:  # black hair: the light on it is cool, or none would show
        base = mix(base, (92, 98, 128), max(0.0, k - 0.94) * 1.1)
    return mul(base, (k + (rng.random() - 0.5) * 0.025) * lift)


def paint_hair(s, hair, cut, female, tips=None):
    front, sides, back, stands = CUTS[cut]
    rng = s.rng
    round_at = {"right": 0, "front": 16, "left": 32, "back": 48}
    for rect in HAT.values():
        s.clear(rect)
    for name, layer in (("head", HEAD), ("hat", HAT)):
        hat = name == "hat"
        lift = 1.05 if hat else 1.0
        if hat and cut == "shaved":
            continue
        # the top: from the crown out, the same light round it
        x0, y0, _, _ = layer["top"]
        for y in range(16):
            for x in range(16):
                if hat and cut in ("receding", "slick") and y >= 13 and 2 <= x < 14:
                    continue
                ring = max(abs(x - 7.5), abs(y - 6.5))
                s.put(x0 * K + x, y0 * K + y, strand(hair, x + (3 if y < 6 else 0), 3 if 4.0 < ring < 6.0 else 9 if ring < 2 else 1, rng, lift))
        for side, rows in (("right", sides), ("left", sides), ("back", back)):
            x0, y0, x1, _ = layer[side]
            for i in range(16):
                near = i if side == "left" else 15 - i  # 0 at the face's edge
                n = rows
                if side != "back" and rows < 12:
                    n = rows - 2 if 4 <= near <= 8 else rows + (2 if near > 9 else 0)  # the ear stands clear of short hair
                u = round_at[side] + i
                n -= (u * 5 // 13) % 3 if n < 16 or hat else 0
                for r in range(max(0, min(16, n))):
                    s.put(x0 * K + i, y0 * K + r, strand(hair, u, r, rng, lift * (0.86 if r == n - 1 and n < 16 else 1.0), tips))
    for i, n in enumerate(front):
        u = 16 + i
        for r in range(n):
            s.put(FRONT[0] * K + i, FRONT[1] * K + r, strand(hair, u, r, rng, 0.88 if r == n - 1 and n < 16 else 1.0, tips))
        if stands and (stands >= 1.0 or (u * 5 // 13) % 2):
            for r in range(n if i in (0, 1, 14, 15) else n - 1):
                s.put((FRONT[0] + 32) * K + i, FRONT[1] * K + r, strand(hair, u, r, rng, 1.05 if r < n - 2 else 0.94, tips))
    if cut == "bun":
        x0, y0, _, _ = HAT["top"]
        for y in range(3, 10):
            for x in range(4, 12):
                edge = x in (4, 11) or y in (3, 9)
                s.put(x0 * K + x, y0 * K + y, mul(hair, 0.74 if edge else 1.2 if y in (5, 6) and 5 < x < 10 else 1.04))
        x0, y0, _, _ = HAT["back"]
        for r in range(1, 7):
            for x in range(4, 12):
                edge = x in (4, 11) or r in (1, 6)
                s.put(x0 * K + x, y0 * K + r, mul(hair, 0.74 if edge else 1.2 if r in (2, 3) and 5 < x < 10 else 1.0))


def paint_face(s, tone, hair, person, female, low):
    """The face; {low}: its features so many pixels lower, clear of a hat's brim."""
    cut, eyes, shape, mouth, age, extras = person
    extras = extras.split()
    ox, oy = FRONT[0] * K, FRONT[1] * K
    front = CUTS[cut][0]

    def dot(x, y, c, over=False):
        y += low
        if 0 <= x < 16 and 0 <= y < 16 and (over or y >= front[x]):
            s.put(ox + x, oy + y, c)

    def pair(x, y, c, over=False):
        dot(x, y, c, over)
        dot(15 - x, y, c, over)

    dark, light = (rgb(c) for c in EYES[eyes])
    shade, deep = mul(tone, 0.91), mul(tone, 0.82)
    white = (246, 243, 240)
    pale = sum(hair) > 480
    brow = mul(hair, 0.62) if pale else mul(hair, 0.72) if sum(hair) > 200 else mix(hair, (30, 24, 24), 0.4)
    lash = mix((34, 22, 24), hair, 0.12)
    grey = mix(hair, (196, 194, 190), 0.4) if age >= 2 else hair
    # the shade the hair throws, and a jaw: a man's square, a woman's narrow
    for i in range(16):
        if front[i] < 15:
            s.put(ox + i, oy + front[i], mul(tone, 0.90))
    for r in ((13, 14, 15) if female else (14, 15)):
        pair(0, r - low, deep)
    pair(1, 15 - low, deep if female else shade)
    if female:
        pair(2, 15 - low, shade)
        pair(1, 11, mix(tone, (238, 116, 108), 0.30))
        pair(2, 11, mix(tone, (238, 116, 108), 0.22))
    else:
        pair(1, 11, mul(tone, 0.95))
        pair(1, 12, mul(tone, 0.95))
    # the nose: its shade alone
    for x in ((7, 8) if female else (6, 7, 8, 9)):
        dot(x, 11, mul(tone, 0.90 if x in (7, 8) else 0.95))
    if not female:
        dot(8, 10, mul(tone, 0.94))
    # the mouth
    lip = mix((190, 72, 78), tone, 0.18) if female else mul(tone, 0.62)
    at, rows = MOUTHS[mouth]
    for r, row in enumerate(rows):
        for x, ch in enumerate(row):
            if ch != "." and (female or ch != "M"):
                dot(x, at + r, {"m": lip, "M": mix((228, 126, 122), tone, 0.3), "c": mix(lip, tone, 0.55 if female else 0.4), "t": (246, 242, 234)}[ch])
    # the years: a line beside the mouth, one under each eye
    if age >= 2:
        pair(4, 12, mul(tone, 0.88))
        pair(3, 11, mul(tone, 0.90))
    if "stubble" in extras:
        cloud = mix(tone, mul(hair, 0.7), 0.24)
        for r in range(12, 16):
            for x in range(16):
                if (r >= 14 or x < 3 or x > 12 or (r == 13 and (x < 5 or x > 10))) and (x * 3 + r * 5) % 7:
                    dot(x, r - low if r == 15 else r, cloud)
    if "beard" in extras:
        for r in range(9, 16):
            for x in range(16):
                cheek = (1, 1, 2, 3, 8, 8, 8)[r - 9]
                if min(x, 15 - x) < cheek and not (r == 13 and 6 <= x <= 9):
                    dot(x, r - low if r == 15 else r, mul(grey, 0.80 + 0.07 * ((x * 5 // 13 * 7 + r // 3) % 4)))
        for x in range(5, 11):
            dot(x, 12, mul(grey, 0.96 if x in (5, 6, 9, 10) else 0.84))
        for x in range(6, 10):
            dot(x, 13, mul(tone, 0.62))
    if "goatee" in extras:
        for x, r in ((5, 12), (6, 12), (9, 12), (10, 12), (5, 13), (10, 13), (6, 14), (7, 14), (8, 14), (9, 14), (7, 15), (8, 15)):
            dot(x, r - low if r == 15 else r, mul(grey, 0.78 if r < 14 else 0.92))
    if "moustache" in extras:
        for x in range(4, 12):
            dot(x, 12, mul(grey, 0.92 if x in (5, 6, 9, 10) else 0.74))
        pair(4, 13, mul(grey, 0.8))
    if "freckles" in extras:
        for x, r in ((3, 11), (2, 10), (4, 12)):
            pair(x, r, mix(tone, (176, 96, 60), 0.35))
    if "beauty" in extras:
        dot(12, 13, mix((62, 36, 36), tone, 0.15))
    # the eyes, over the fringe where it falls that far
    at, rows = SHAPES[shape]
    colour = {"b": brow, "l": lash, "d": mix(tone, (150, 70, 90) if female else mul(tone, 0.7), 0.35), "w": white, "I": dark, "i": light,
              "p": mix(light, (255, 255, 255), 0.55), "e": deep}
    for r, row in enumerate(rows):
        for x, ch in enumerate(row):
            if ch != ".":
                pair(x, at + r, colour[ch], ch != "b" or not pale)
    if "scar" in extras:
        for x, r in ((12, 5), (12, 6), (13, 10), (13, 11), (12, 12)):
            dot(x, r, mix(tone, (186, 74, 66), 0.62))
    if "patch" in extras:
        for x in range(1, 7):
            for r in range(6, 11):
                if not (r in (6, 10) and x in (1, 6)):
                    dot(x, r, (52, 46, 52) if r == 7 and 2 < x < 5 else (28, 24, 30), True)
        for i, r in enumerate(range(5, 1, -1)):
            for x in (7 + 2 * i, 8 + 2 * i):
                dot(x, r, (36, 30, 34), True)
    if "glasses" in extras:
        rim = (66, 48, 44)
        for x in range(1, 7):
            pair(x, 11, rim, True)
        for r in (8, 9, 10):
            pair(1, r, rim, True)
            pair(6, r, rim, True)
        dot(7, 8, rim, True)
        dot(8, 8, rim, True)
    if "earring" in extras:
        for side, i in (("right", 8), ("left", 7)):
            x0, y0, _, _ = HEAD[side]
            for r, c in ((11, "ffd860"), (12, "c89030")):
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


def shut_eyes(tone, person, low):
    """The lids' skin over the eyes and one dark line across each (none under a patch)."""
    extras = person[5].split()
    img = Image.new("RGBA", (64 * K, 64 * K), (0, 0, 0, 0))
    at, rows = SHAPES[person[2]]
    lid = min(r for r, row in enumerate(rows) if "l" in row or "d" in row)
    ox, oy = FRONT[0] * K, FRONT[1] * K + low
    line = at + len(rows) - 1 if len(rows) + at < 11 else 9
    for r in range(at + lid, at + len(rows)):
        for x, ch in enumerate(rows[r - at]):
            for side in (x, 15 - x):
                if ch != "." and not ("patch" in extras and side < 8):
                    img.putpixel((ox + side, oy + r), mul(tone, 0.97) + (255,))
    for x in ((2, 3, 4, 5) if "patch" not in extras else ()) + (10, 11, 12, 13):
        img.putpixel((ox + x, oy + line), LASH)
    return img


def colours(side, look):
    """The skin's tone and the hair's colour of {side}'s {look}."""
    return tuple(rgb(c) for c in COLOURS[side][look].split())


def locks(s, side, look, body, jacket):
    """Long hair down over the clothes: two locks before the shoulders and a fall down the back, on the torso's outer layer."""
    cut, hair, tips = PEOPLE[side][look][0], colours(side, look)[1], TIPS[side].get(look)
    tips = tips and mix(hair, rgb(tips), 0.85)
    if cut not in ("long", "swept", "waves", "drape"):
        return
    rng = s.rng
    x0, y0, _, _ = jacket["front"]
    for i in (0, 1, 2, 13, 14, 15):
        n = 9 - 2 * min(i, 15 - i) + rng.randint(0, 2)
        for r in range(n):
            s.put(x0 * K + i, y0 * K + r, strand(tips or hair, i, 7 + r // 2, rng, 1.04))
    x0, y0, _, _ = jacket["back"]
    for i in range(1, 15):
        n = 13 - abs(i - 7.5) * 0.7 + rng.randint(0, 2)
        for r in range(int(n)):
            s.put(x0 * K + i, y0 * K + r, strand(tips or hair, 48 + i, 7 + r // 2, rng, 1.04))


def paint(s, side, look, tone, hair, female):
    """The head of {side}'s {look} on the skin {s}; its shut eyes."""
    person = PEOPLE[side][look]
    cut = person[0]
    tips = TIPS[side].get(look)
    for rect in HEAD.values():
        s.cloth(rect, tone, noise=0.01, top=1.02, bottom=0.95)
    paint_hair(s, hair, cut, female, tips and rgb(tips))
    ears(s, tone, cut)
    low = 1 if look in HATTED[side] else 0
    paint_face(s, tone, hair, person, female, low)
    return shut_eyes(tone, person, low)
