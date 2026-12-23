#!/usr/bin/env python3
# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""The heads of the sea's men, painted one pixel to a skin unit in the manner of art/swim/bikini.png: flat, warm shades that turn towards
red as they darken, a fringe that stands off the face, and as little else as a face needs. (The women's: tools/girls.py.)

PEOPLE gives each man's look its cut, eyes, mouth and what else he wears on his face; COLOURS his skin and hair. tools/npc_skins.py dresses him.
Beside each head, its shut eyes: the lids' skin and one dark line an eye.
"""
import os
import sys

from PIL import Image

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from blink_lines import LASH  # noqa: E402

HEAD = {"top": (8, 0, 16, 8), "bottom": (16, 0, 24, 8), "right": (0, 8, 8, 16), "front": (8, 8, 16, 16), "left": (16, 8, 24, 16),
        "back": (24, 8, 32, 16)}
HAT = {k: (a + 32, b, c + 32, d) for k, (a, b, c, d) in HEAD.items()}
EYES = {"brown": ("4e2416", "b4703c"), "blue": ("1c3f96", "5cb8f4"), "green": ("145238", "5ecb7c"), "grey": ("38425e", "a4b6cc"),
        "amber": ("8a3c10", "f4b43c"), "hazel": ("4c4216", "b8a44c"), "violet": ("44248c", "b48af0"), "black": ("1c1418", "6a4a42"),
        "red": ("7a1424", "ec5a54"), "teal": ("0e5060", "4cd0c8"), "pink": ("8c1e54", "f484b4")}

# Each cut: how far down each of the face's eight columns its fringe comes; the sides, from the face's edge to the back of the head; the back;
# then what else it has (mane: down over the back; bun; sleek: nothing stands off the head; close: cropped).
CUTS = {
    "tousled": ((4, 2, 3, 2, 3, 2, 2, 4), (4, 3, 3, 3, 4, 5, 5, 6), (6, 5, 6, 6, 5, 6, 6, 5), ""),
    "part": ((5, 3, 2, 1, 1, 2, 3, 5), (5, 4, 3, 3, 4, 5, 6, 6), (6, 6, 7, 6, 6, 7, 6, 6), ""),
    "swoop": ((3, 1, 1, 2, 2, 3, 3, 5), (4, 3, 2, 3, 4, 5, 5, 5), (5, 5, 5, 6, 6, 5, 5, 5), ""),
    "spiky": ((4, 2, 1, 3, 1, 2, 3, 3), (4, 3, 2, 3, 4, 4, 5, 6), (6, 5, 6, 5, 6, 5, 6, 5), ""),
    "slick": ((3, 2, 1, 1, 1, 1, 2, 3), (3, 2, 2, 3, 4, 5, 6, 6), (6, 6, 7, 7, 7, 7, 6, 6), "sleek"),
    "crop": ((3, 2, 2, 1, 1, 2, 2, 3), (3, 2, 2, 3, 3, 4, 4, 4), (4, 4, 4, 5, 5, 4, 4, 4), "close"),
    "mane": ((7, 4, 2, 1, 1, 2, 3, 7), (7, 7, 7, 7, 8, 8, 8, 8), (8,) * 8, "mane"),
    "knot": ((4, 2, 1, 1, 1, 1, 2, 4), (4, 2, 2, 3, 4, 4, 4, 4), (4, 4, 5, 5, 5, 5, 4, 4), "bun sleek"),
    "curls": ((4, 3, 2, 3, 2, 3, 2, 4), (5, 4, 3, 4, 5, 5, 6, 6), (6, 7, 6, 6, 7, 6, 7, 6), ""),
}
# how the hair's locks lie round the head, column by column: lighter and darker ones
LOCKS = (0.1, 0.7, -0.5, 0.4, 0.9, -0.7, 0.2, 0.6, -0.4, 0.8, 0.0, -0.8, 0.5, 0.9, -0.3, 0.3)

# Each look's own: cut, eyes, their kind, the mouth, and what else its face has.
PEOPLE = {
    "pirate": {0: ("tousled", "brown", "keen", "half", "stubble scar"), 1: ("crop", "grey", "keen", "line", "goatee earring"),
              4: ("mane", "red", "keen", "half", "earring stubble"), 6: ("slick", "blue", "stern", "line", "beard scar"),
              8: ("spiky", "blue", "keen", "half", "patch stubble"), 10: ("part", "green", "keen", "half", "beard earring")},
    "marine": {0: ("crop", "blue", "keen", "line", ""), 1: ("swoop", "grey", "keen", "half", "stubble"),
              4: ("tousled", "green", "keen", "half", ""), 6: ("slick", "grey", "stern", "line", "beard"),
              8: ("spiky", "green", "keen", "line", "scar"), 10: ("part", "teal", "keen", "half", "stubble")},
    "civilian": {0: ("curls", "blue", "keen", "half", "stubble"), 2: ("part", "green", "keen", "half", ""),
                4: ("tousled", "amber", "keen", "grin", "earring"), 6: ("knot", "grey", "stern", "line", "beard"),
                8: ("tousled", "hazel", "keen", "half", "stubble"), 10: ("crop", "brown", "stern", "half", "goatee"),
                12: ("slick", "brown", "keen", "half", "stubble"), 14: ("part", "violet", "sly", "half", "goatee"),
                16: ("slick", "grey", "stern", "line", "beard glasses"), 18: ("mane", "amber", "keen", "half", "stubble"),
                20: ("swoop", "blue", "keen", "half", ""), 21: ("mane", "amber", "sly", "half", "stubble"),
                22: ("curls", "green", "keen", "grin", ""), 23: ("slick", "teal", "sly", "half", "earring"),
                24: ("spiky", "brown", "keen", "half", ""), 25: ("knot", "hazel", "keen", "line", "beard"),
                32: ("slick", "red", "sly", "half", "goatee"), 33: ("part", "grey", "sly", "line", "beard")},
}

# Each look's skin and hair.
COLOURS = {
    "pirate": {0: "e8b48c 5c3422", 1: "b97c54 2a2230", 4: "f0c8a8 8c2430", 6: "c98c60 d8d4dc", 8: "e2aa7e e8c060",
              10: "e8b890 3a2420"},
    "marine": {0: "e8b890 e0b45c", 1: "f2ccb0 50586c", 4: "b47850 2c2028", 6: "e0a880 c8ccd8", 8: "e2aa80 a84028",
              10: "c88c62 3c2a24"},
    "civilian": {0: "d99c6c 6c4024", 2: "f0c8a8 3a4a70", 4: "c88a5e f0d488", 6: "a8704a 241c24", 8: "e0a87c 86542c",
                10: "8c5a3c 281e22", 12: "eec09c 4c3024", 14: "f4d4bc 5a3c78", 16: "e0b08c dcdce4", 18: "d89a6c a04c28",
                20: "f2ccae f0c870", 21: "e2ac82 34243c", 22: "b87c52 3a2620", 23: "f6d8c4 d8dcec", 24: "c08258 1e1a26",
                25: "ecba94 7a3a24", 32: "f0cab0 5c1c28", 33: "ecc4a8 c4c0cc"},
}

# The looks that go under a hat, a cap or a scarf: their crown lies flat.
HATTED = {"pirate": {0, 1, 6, 8}, "marine": set(), "civilian": {0, 4, 6, 8, 12, 14, 16, 18}}


def rgb(code):
    return tuple(int(code[i:i + 2], 16) for i in (0, 2, 4))


def mix(a, b, t):
    return tuple(int(round(a[i] + (b[i] - a[i]) * t)) for i in range(3))


def shade(c, d, cool=False):
    """{c}, {d} steps lighter, or darker when under 0: a shadow turns towards red and violet, a light towards the sun's yellow."""
    if d < 0:
        grey = max(c) - min(c) < 34 and max(c) > 60
        dark = (0.83, 0.82, 0.87) if grey else (0.88, 0.80, 0.90) if cool else (0.91, 0.80, 0.84)
        return tuple(max(0, min(255, int(round(v * f ** -d)))) for v, f in zip(c, dark))
    sun = (196, 206, 244) if max(c) < 90 else (255, 246, 214)
    return mix(c, sun, 1.0 - (0.90 if max(c) < 90 else 0.80) ** d)


def flesh(c, d):
    """The skin's own shades: a shadow on it is warmer than one on cloth."""
    if d < 0:
        return tuple(max(0, min(255, int(round(v * f ** -d)))) for v, f in zip(c, (0.955, 0.85, 0.82)))
    return mix(c, (255, 242, 226), 1.0 - 0.72 ** d)


class Art:
    """A skin sheet, one pixel to a unit; {sheet} is it at the skins' own size."""

    def __init__(self):
        self.img = Image.new("RGBA", (64, 64), (0, 0, 0, 0))
        self.px = self.img.load()
        self.fine = []

    def small(self, x, y, c):
        """A detail half a unit across, over everything else: at x and y in halves of a unit."""
        self.fine.append((int(x), int(y), tuple(c[:3]) + (255,)))

    def put(self, x, y, c):
        self.px[int(x), int(y)] = tuple(c[:3]) + (255,)

    def clear(self, part, rows=None):
        for x0, y0, x1, y1 in part.values():
            for y in range(y0, y1) if rows is None else range(y0 + rows[0], y0 + rows[1]):
                for x in range(x0, x1):
                    self.px[x, y] = (0, 0, 0, 0)

    def sheet(self, k=2):
        whole = self.img.resize((64 * k, 64 * k), Image.NEAREST)
        for x, y, c in self.fine:
            whole.paste(c, (x * k // 2, y * k // 2, (x + 1) * k // 2, (y + 1) * k // 2))
        return whole


def colours(side, look):
    """The skin's tone and the hair's colour of {side}'s {look}."""
    return tuple(rgb(c) for c in COLOURS[side][look].split())


def strand(hair, u, r, d=0.0):
    """The hair's colour {u} columns round the head and {r} rows down from the crown."""
    lock = LOCKS[u % len(LOCKS)]
    d += lock * 0.75 + (0.9 if r == 1 and lock > 0 else 0.35 if r == 2 and lock > 0.5 else 0.0) - 0.10 * max(0, r - 4)
    return shade(hair, d)


def hair_on(art, hair, cut, flat):
    front, sides, back, extra = CUTS[cut]
    extra = extra.split()
    sleek = "sleek" in extra or "close" in extra
    for layer, off in ((HEAD, False), (HAT, True)):
        if off and "close" in extra:
            continue
        d = 0.15 if off else -0.9 if not sleek else 0.0
        x0, y0, _, _ = layer["top"]
        if not (off and flat):
            for y in range(8):
                for x in range(8):
                    ring = max(abs(x - 3.5), abs(y - 3.5))
                    art.put(x0 + x, y0 + y, shade(hair, d + LOCKS[(x * 3 + (y > 3)) % 16] * 0.55 + (0.5 if ring == 2.5 else -0.35 if ring < 1 else 0.0)))
        for side, lengths, round_at in (("right", sides, 0), ("back", back, 24), ("left", sides, 16)):
            x0, y0, _, _ = layer[side]
            for i in range(8):
                n = lengths[7 - i if side == "right" else i]
                if off and sleek and side != "back":
                    n -= 1
                for r in range(n):
                    art.put(x0 + i, y0 + r, strand(hair, round_at + i, r, d - (0.6 if r == n - 1 and n < 8 else 0.0)))
        x0, y0, _, _ = layer["front"]
        for i, n in enumerate(front):
            for r in range(n if off or sleek else max(1, n)):
                if off and sleek and i not in (0, 7):
                    continue
                art.put(x0 + i, y0 + r, strand(hair, 8 + i, r, d - (0.5 if r == n - 1 and n < 8 else 0.0)))
    if "bun" in extra and not flat:
        x0, y0, _, _ = HAT["back"]
        for r in range(0, 4):
            for x in range(2, 6):
                edge = x in (2, 5) or r == 3
                art.put(x0 + x, y0 + r, shade(hair, -1.2 if edge else 1.2 if r == 1 else 0.5))
        x0, y0, _, _ = HAT["top"]
        for r in range(4):
            for x in range(2, 6):
                art.put(x0 + x, y0 + r, shade(hair, -1.0 if x in (2, 5) or r == 3 else 0.9))


def face(art, tone, hair, person):
    cut, eyes, kind, mouth, extras = person
    extras = extras.split()
    ox, oy, _, _ = HEAD["front"]
    front = CUTS[cut][0]

    def dot(x, y, c, over=False):
        if over or y >= front[x]:
            art.put(ox + x, oy + y, c)

    def pair(x, y, c, over=False):
        dot(x, y, c, over)
        dot(7 - x, y, c, over)

    dark, light = (rgb(c) for c in EYES[eyes])
    white, dim = (250, 240, 234), (206, 184, 190)
    pale = max(hair) - min(hair) < 34 and max(hair) > 170
    brow = mix(hair, (84, 66, 74), 0.66) if pale else shade(hair, -2.4) if max(hair) > 90 else shade(hair, -0.6)
    # the skin: lit in the middle, the shade of the fringe on the brow, the jaw's at the corners
    for y in range(8):
        for x in range(8):
            d = 0.25 if x in (3, 4) and y in (2, 6) else -0.45 if x in (0, 7) else 0.0
            d += -0.8 if y == front[x] else 0.0
            d += -0.5 if y == 7 else 0.0
            if y == 7 and x in (0, 7):
                d -= 0.3
            dot(x, y, flesh(tone, d))
    for x in (3, 4):  # the bridge of the nose, warm between the eyes
        dot(x, 5, flesh(tone, -0.55 if x == 3 else -0.85))
    line = mix(flesh(tone, -2.0), (112, 50, 50), 0.30)
    line = mix(line, tone, 0.22)
    dot(3, 6, line)
    dot(4, 6, line)
    if mouth in ("half", "grin"):
        dot(5, 6, flesh(tone, -1.1))
    if mouth == "grin":
        dot(3, 6, white)
        dot(4, 6, white)
        dot(5, 6, line)
    pair(1, 6, flesh(tone, -0.45))
    pair(1, 3, brow, True)
    pair(2, 3, brow, True)
    if kind == "stern":
        pair(3, 3, mix(brow, tone, 0.45))
    if kind == "sly":  # one brow up, the lids low
        dot(6, 3, flesh(tone, -0.4), True)
        dot(5, 3, flesh(tone, -0.4), True)
        dot(6, 2, brow, True)
        dot(5, 2, brow, True)
    pair(1, 4, white if kind != "stern" else dim)
    pair(2, 4, mix(dark, light, 0.35), True)
    pair(1, 5, flesh(tone, -0.7))
    pair(2, 5, flesh(tone, -0.5))
    grey = hair
    if "stubble" in extras:
        cloud = mix(tone, shade(hair, -1.5), 0.30)
        for x in range(8):
            dot(x, 7, cloud)
        pair(0, 6, cloud)
        pair(2, 6, mix(tone, cloud, 0.6))
    if "goatee" in extras:
        for x in (2, 5):
            dot(x, 7, mix(tone, shade(grey, -0.4), 0.6))
        for x in (3, 4):
            dot(x, 7, shade(grey, -0.3))
    if "beard" in extras:
        for y, xs in ((5, (0, 7)), (6, (0, 1, 2, 5, 6, 7)), (7, range(8))):
            for x in xs:
                dot(x, y, shade(grey, -0.3 + LOCKS[(x * 3 + y) % 16] * 0.5), True)
        for i in (0, 1):
            for r in (5, 6, 7):
                art.put(HEAD["right"][0] + 7 - i, HEAD["right"][1] + r, shade(grey, -0.5 + 0.3 * i))
                art.put(HEAD["left"][0] + i, HEAD["left"][1] + r, shade(grey, -0.5 + 0.3 * i))
    hx, hy = HAT["front"][0] * 2, HAT["front"][1] * 2
    if "scar" in extras:
        for x, y in ((12, 4), (12, 5), (13, 6), (13, 10), (13, 11), (12, 12), (12, 13)):
            art.small(hx + x, hy + y, mix(tone, (186, 62, 60), 0.66))
    if "patch" in extras:
        for x, y in ((1, 4), (2, 4), (1, 5), (2, 5), (1, 3), (2, 3)):
            dot(x, y, (58, 44, 54) if (x, y) == (1, 4) else (34, 24, 32), True)
        for i, y in enumerate((5, 4, 3, 2, 1, 0)):  # its string, over the hair
            for x in (6 + 2 * i, 7 + 2 * i):
                if x < 16:
                    art.small(hx + x, hy + y, (34, 24, 32))
        for y in (8, 9):
            art.small(hx + 1, hy + y, (34, 24, 32))
            art.small(hx, hy + y - 1, (34, 24, 32))
    if "glasses" in extras:
        rim = (74, 60, 66)
        top, low = 7, 12
        for x0 in (1, 9):
            for x in range(x0, x0 + 6):
                art.small(hx + x, hy + low, rim)
                art.small(hx + x, hy + top, rim)
            for y in range(top, low):
                art.small(hx + x0 - (x0 == 1), hy + y, rim)
                art.small(hx + x0 + 5 + (x0 == 9), hy + y, rim)
        for x in (7, 8):
            art.small(hx + x, hy + 9, rim)
    if "earring" in extras:
        for side, i in (("right", 5), ("left", 2)):
            for part in (HEAD, HAT):
                x0, y0, _, _ = part[side]
                if part is HEAD or CUTS[cut][1][2] > 6:
                    art.put(x0 + i, y0 + 6, rgb("ffd45c"))
                    art.put(x0 + i, y0 + 7, rgb("d8923a"))


def ears(art, tone, cut):
    """An ear on each side of the head, where the hair leaves it clear."""
    if CUTS[cut][1][2] > 4:
        return
    for side, xs in (("right", (4, 5)), ("left", (3, 2))):
        x0, y0, _, _ = HEAD[side]
        for r in (4, 5):
            art.put(x0 + xs[0], y0 + r, flesh(tone, -0.2 if r == 4 else -0.7))
            art.put(x0 + xs[1], y0 + r, flesh(tone, -1.5 if r == 4 else -0.4))
            for x in xs:
                hx, hy, _, _ = HAT[side]
                art.px[hx + x, hy + r] = (0, 0, 0, 0)


def shut_eyes(tone, person, k=2):
    """The lids' skin over the eyes and one dark line across each (none under a patch)."""
    img = Image.new("RGBA", (64 * k, 64 * k), (0, 0, 0, 0))
    ox, oy, _, _ = HEAD["front"]
    line = 4 * k + k // 2
    for x in ((1, 2) if "patch" not in person[4] else ()) + (5, 6):
        for i in range(k):
            for y in range(4 * k, line):
                img.putpixel(((ox + x) * k + i, oy * k + y), flesh(tone, -0.35) + (255,))
            for y in range(line, line + k):
                img.putpixel(((ox + x) * k + i, oy * k + y), LASH)
    return img


def locks(art, side, look, jacket):
    """Long hair down over the back, on the torso's outer layer."""
    cut, hair = PEOPLE[side][look][0], colours(side, look)[1]
    if "mane" in CUTS[cut][3].split():
        bx, by, _, _ = jacket["back"]
        for i, n in enumerate((2, 3, 3, 2, 3, 3, 3, 2)):
            for r in range(n):
                art.put(bx + i, by + r, strand(hair, 24 + i, 8 + r, 0.0))


def paint(art, side, look):
    """The head of {side}'s {look}; its shut eyes."""
    person = PEOPLE[side][look]
    tone, hair = colours(side, look)
    for name, (x0, y0, x1, y1) in HEAD.items():
        for y in range(y0, y1):
            for x in range(x0, x1):
                art.put(x, y, flesh(tone, -1.0 if name == "bottom" else -0.5 if name in ("right", "left") else -0.2))
    hair_on(art, hair, person[0], look in HATTED[side])
    ears(art, tone, person[0])
    face(art, tone, hair, person)
    return shut_eyes(tone, person)
