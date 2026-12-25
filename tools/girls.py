#!/usr/bin/env python3
# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""The women's hair, faces and clothes from the skins in art/girls (SOURCES.txt), made ready for the game's people.

Each skin is read at two pixels to a unit, a wide-armed one made slim. What changes: the face gets open eyes, two units tall under the skin's own
line of lashes (most are drawn with their eyes shut or lost under the fringe, and would have nothing to blink with), the fringe a unit
shorter to make room for them; skin drawn grey or white takes a living tone; a printed brand or picture on a shirt or a cap becomes plain cloth. The
hair, which falls from the head over the breast and the back, can be taken off by itself (Girl.hair) and dyed another colour, for a woman in the
clothes of her trade, in a pirate's, in a Marine's or in swimwear (tools/npc_skins.py, tools/swim_skins.py).
Before the shoulders it lies as the skin has it; down the back it is drawn anew (mane), in one piece as far as its tips, over clothes as over bare
skin.
"""
import os
import random
import sys

from PIL import Image

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from adult_heads import EYES, HAT, HEAD, flesh, mix, rgb, shade  # noqa: E402
from blink_lines import LASH  # noqa: E402

SOURCE = os.path.join(os.path.dirname(os.path.dirname(os.path.abspath(__file__))), "art/girls/girl_%d.png")
COUNT = 51
# the last is art/swim/bikini.png: her face is as it came
OWN_FACE = 51
K = 2
BODY = {"top": (20, 16, 28, 20), "bottom": (28, 16, 36, 20), "right": (16, 20, 20, 32), "front": (20, 20, 28, 32), "left": (28, 20, 32, 32),
        "back": (32, 20, 40, 32)}
JACKET = {k: (a, b + 16, c, d + 16) for k, (a, b, c, d) in BODY.items()}
LIMBS = {"r_arm": (40, 16, 3), "l_arm": (32, 48, 3), "r_leg": (0, 16, 4), "l_leg": (16, 48, 4)}
OVER = {"r_arm": (40, 32, 3), "l_arm": (48, 48, 3), "r_leg": (0, 32, 4), "l_leg": (0, 48, 4)}
# each one's eyes, one letter a girl
IRIS = dict(b="blue", g="green", h="hazel", n="brown", v="violet", t="teal", a="amber", r="red", y="grey", p="pink")
EYE = "tvrvh" "nybrt" "gvbpr" "vbbgb" "nrgvh" "aygnh" "vpbgn" "rnbab" "vnyhg" "nparb"
# skins with a print to take off: (rectangles in units, the unit whose cloth goes over it)
PRINTS = {
    29: [((20, 20, 28, 30), (21, 30)), ((20, 36, 28, 46), None)],
    40: [((20, 20, 28, 32), (17, 25)), ((20, 36, 28, 48), None)],
}

# whose hair over the clothes stands for hers: 0, it ends at the neck
FALLS = {1: 41, 2: 0, 3: 13, 5: 0, 6: 0, 8: 31, 9: 45, 10: 31, 12: 31, 14: 27, 15: 41, 16: 31, 18: 45, 17: 45, 19: 21, 22: 41, 23: 21, 24: 31, 29: 0, 33: 31,
         34: 28, 36: 43, 37: 28, 38: 31, 40: 0, 42: 28, 44: 28, 46: 50, 48: 28, 49: 45, 13: 45, 51: 28}
# how far down before the shoulders the hair comes, column by column of the torso's front
LOCKS = (8, 6, 1, 0, 0, 1, 5, 7)
# every woman but the townswomen who are the girls themselves: {look: whose head and hair, its dye, her skin, her eyes}
WOMEN = {
    "pirate": {2: (30, "a82c2c", "f4d2b8", "green"), 3: (35, "d8a850", "d99e70", "amber"), 5: (45, "5a3470", "f8dcc8", "violet"),
               7: (31, "2c1c28", "f8e0d0", "red"), 9: (43, "2a6c78", "c08458", "teal"), 11: (39, "ecc470", "f2ccae", "hazel")},
    "marine": {2: (16, "d88a48", "f6d8c0", "teal"), 3: (6, "8cb0d8", "f8dccc", "blue"), 5: (27, "a888c8", "f8e0d2", "violet"),
               7: (41, "d8d4e0", "a87050", "amber"), 9: (29, "a8485c", "f4d0b4", "blue"), 11: (11, "34484c", "f6d6be", "green")},
    "civilian": {1: (39, "c86434", "f2cbaa", "green"), 3: (45, "7a3e72", "f8dcca", "violet"), 5: (35, "e48c98", "f4cfb0", "blue"),
                 7: (31, "9c3428", "f6d4ba", "green"), 9: (30, "e8c070", "f8dec8", "teal"), 11: (43, "d898b8", "f8e0d0", "teal"),
                 13: (27, "b87840", "f6d2b4", "amber"), 15: (50, "ecd49c", "fae4d6", "blue"), 17: (21, "b8a8d0", "f6dccc", "violet"),
                 19: (41, "6aa8c0", "e8b48e", "blue"), 26: (30, "ecd084", "f8dac6", "blue"), 27: (45, "a82c40", "fae2d6", "red"),
                 28: (43, "34344c", "a86e4a", "grey"), 29: (35, "7c4830", "f4ccac", "hazel"), 30: (39, "33222a", "8a5638", "green"),
                 31: (31, "3c8c90", "f2cdb2", "teal")},
}
# a skin of her own for one who came with another's face (the 10th's, the 36th's)
SKIN = {16: "bd8a66", 43: "f3d3bd"}
# the first of the townswomen's looks who are the girls themselves, in the order of their numbers (npc/CivilianRules.GIRLS)
FIRST = 34


def light(c):
    return 0.3 * c[0] + 0.59 * c[1] + 0.11 * c[2]


def rect_faces(u, v, w, h=12, d=4):
    return {"top": (u + d, v, u + d + w, v + d), "bottom": (u + d + w, v, u + d + 2 * w, v + d), "right": (u, v + d, u + d, v + d + h),
            "front": (u + d, v + d, u + d + w, v + d + h), "left": (u + d + w, v + d, u + 2 * d + w, v + d + h),
            "back": (u + 2 * d + w, v + d, u + 2 * d + 2 * w, v + d + h)}


class Girl:
    """One of them; {tone}: with skin of that colour, {eyes}: with eyes of that one (adult_heads.EYES)."""

    def __init__(self, n, tone=None, eyes=None, dye=None):
        self.n = n
        self.worn = dye
        self.given = tone
        self.iris = eyes or IRIS[EYE[n - 1]] if n != OWN_FACE else None
        img = Image.open(SOURCE % n if n != OWN_FACE else os.path.join(os.path.dirname(SOURCE), "../swim/bikini.png")).convert("RGBA")
        img = img.resize((64 * K, 64 * K), Image.NEAREST)
        # the game draws a pixel whole or, below a tenth, not at all
        img.putalpha(img.getchannel("A").point(lambda a: 255 if a >= 26 else 0))
        img = Image.composite(img, Image.new("RGBA", img.size, (0, 0, 0, 0)), img.getchannel("A"))
        self.img = self.slim(img) if self.wide(img) else img
        self.px = self.img.load()
        self.prints()
        self.find()
        self.live()
        if n != OWN_FACE:
            self.lashes()
            self.look()

    # --- the skin as it came ---
    @staticmethod
    def wide(img):
        return img.getpixel((55 * K, 21 * K))[3] > 200 and img.getpixel((55 * K, 30 * K))[3] > 200

    @staticmethod
    def slim(img):
        """A unit out of the front, the back, the top and the bottom of each arm."""
        out = img.copy()
        for u, v in ((40, 16), (40, 32), (32, 48), (48, 48)):
            out.paste((0, 0, 0, 0), (u * K, v * K, (u + 16) * K, (v + 16) * K))
            wide, thin = rect_faces(u, v, 4), rect_faces(u, v, 3)
            for face, (x0, y0, x1, y1) in wide.items():
                a, b, _, _ = thin[face]
                if x1 - x0 == 4 and face in ("front", "back", "top", "bottom"):
                    for part, (s, e) in enumerate(((0, 2), (3, 4))):
                        out.paste(img.crop(((x0 + s) * K, y0 * K, (x0 + e) * K, y1 * K)), ((a + 2 * part) * K, b * K))
                else:
                    out.paste(img.crop((x0 * K, y0 * K, x1 * K, y1 * K)), (a * K, b * K))
        return out

    def prints(self):
        if self.n == 20:  # a chain's yellow letters
            for y in range(64 * K):
                for x in range(64 * K):
                    r, g, b, a = self.px[x, y]
                    if a and r > 150 and g > 110 and b < 110 and r - b > 90:
                        self.px[x, y] = (34, 32, 34, 255) if y >= 16 * K else (204, 48, 46, 255)
        for (x0, y0, x1, y1), cloth in PRINTS.get(self.n, ()):
            c = self.px[cloth[0] * K, cloth[1] * K] if cloth else None
            for y in range(y0 * K, y1 * K):
                for x in range(x0 * K, x1 * K):
                    if self.px[x, y][3] and (cloth or not self.hairy(self.px[x, y])):
                        near = (x // K * 7 + y // K * 13) % 11
                        self.px[x, y] = shade(c, -0.3 if near == 0 else 0.0) + (255,) if cloth else (0, 0, 0, 0)

    def hairy(self, c):
        """Whether {c} is one of her hair's colours: the fringe's and the locks' beside the face, or next to one of them."""
        if not hasattr(self, "tress"):
            spots = [(HAT["front"], range(8), (4, 8)), (HEAD["front"], (0, 7), (4, 8))]
            self.tress = {self.px[(at[0] + x) * K + i, y] for at, xs, (a, b) in spots for x in xs for i in range(K)
                          for y in range((at[1] + a) * K, (at[1] + b) * K) if self.px[(at[0] + x) * K + i, y][3]}
            self.near = {}
        if c not in self.near:
            self.near[c] = c[3] > 0 and any(sum(abs(c[i] - t[i]) for i in range(3)) < 26 for t in self.tress)
        return self.near[c]

    # --- what is hair and what is skin ---
    def find(self):
        px = self.px
        x0, y0, _, _ = HEAD["front"]
        at = [(3, 5), (4, 5), (3, 6), (4, 6), (3, 7), (4, 7), (2, 7), (5, 7)]
        seen = [px[(x0 + x) * K + i, (y0 + y) * K + j] for x, y in at for i in range(K) for j in range(K)]
        most = sorted(light(c) for c in seen)[len(seen) // 2]
        self.bare = {c for c in seen if light(c) > most * 0.55}
        mean = [sum(c[i] for c in seen if c in self.bare) / max(1, sum(1 for c in seen if c in self.bare)) for i in range(3)]
        self.grey = max(mean) - min(mean) < 34 or light(mean) > 236
        self.base = light(mean)
        self.tone = tuple(int(v) for v in mean)
        if self.grey:
            self.tone = rgb("f9e3d6" if self.base > 200 else "f3d6c4" if self.base > 150 else "c99a7e" if self.base > 105 else "8f6048")
        if self.given:
            self.tone, self.grey = self.given, True
        self.hairy((0, 0, 0, 0))
        self.tress -= self.bare
        self.near = {}
        shades = sorted(self.tress, key=light)
        self.dye = shades[len(shades) // 2][:3] if shades else (40, 36, 40)

    def living(self, c):
        return flesh(self.tone, max(-2.2, min(1.0, (light(c) - self.base) / 16.0))) + (255,)

    def live(self):
        """Skin drawn grey or white, in a living tone: on the face, the arms, and the legs down to whatever they wear."""
        if not self.grey:
            return
        px = self.px
        near = lambda c: c[3] and (c in self.bare or self.base < 200 and max(c[:3]) - min(c[:3]) < 40 and abs(light(c) - self.base) < 26)  # noqa: E731
        for x0, y0, x1, y1 in (HEAD["front"], HEAD["bottom"]):
            for y in range(y0 * K, y1 * K):
                for x in range(x0 * K, x1 * K):
                    if px[x, y] in self.bare or y >= (y0 + 5) * K and near(px[x, y]) and px[x, y] not in self.tress:
                        px[x, y] = self.living(px[x, y])
        white = lambda c: self.base > 200 and c[3] and min(c[:3]) > 236  # noqa: E731
        for name, (u, v, w) in LIMBS.items():
            for face, (x0, y0, x1, y1) in rect_faces(u, v, w).items():
                for x in range(x0 * K, x1 * K):
                    begun, gap = False, 0
                    for y in range(y0 * K, y1 * K):
                        if near(px[x, y]) or "leg" in name and white(px[x, y]):
                            px[x, y], begun, gap = self.living(px[x, y]), True, 0
                        elif begun and "leg" in name:
                            gap += 1
                            if gap > K:  # more than a garter: socks, shoes
                                break

    # --- the face ---
    def lashes(self):
        """The fringe a unit shorter: the row over the lashes goes, so that the eyes have two."""
        for part in (HEAD, HAT):
            x0, y0, x1, y1 = part["front"]
            box = lambda a, b: (x0 * K, (y0 + a) * K, x1 * K, (y0 + b) * K)  # noqa: E731
            rows = self.img.crop(box(4, 7))
            self.img.paste(rows, box(3, 4)[:2])
        # a thick dark line of lashes over the eyes reads as a frown: the hair's own shade, a little deeper
        for part in (HEAD, HAT):
            x0, y0, _, _ = part["front"]
            for x in range(x0 * K, (x0 + 8) * K):
                for y in range((y0 + 3) * K, (y0 + 4) * K):
                    c = self.px[x, y]
                    if c[3] and c not in self.bare and light(c) < light(self.dye) * 0.72:
                        above = self.px[x, (y0 + 2) * K]
                        self.px[x, y] = shade(above if above[3] and self.hairy(above) else self.dye, -0.75) + (255,)

    def look(self):
        px = self.px
        fx, fy, _, _ = HEAD["front"]
        hx, hy, _, _ = HAT["front"]

        def unit(x, y, c):
            for i in range(K):
                for j in range(K):
                    px[(fx + x) * K + i, (fy + y) * K + j] = tuple(c[:3]) + (255,)

        def clear(x, y):
            for i in range(K):
                for j in range(K):
                    px[(hx + x) * K + i, (hy + y) * K + j] = (0, 0, 0, 0)

        def half(x, y, c):
            """A row of a unit at {y} half units down."""
            for i in range(K):
                px[(fx + x) * K + i, fy * K + y] = tuple(c[:3]) + (255,)

        dark, pale = (rgb(c) for c in EYES[self.iris])
        hair = self.worn or self.dye
        line = mix(shade(hair, -2.6) if light(hair) > 70 else hair, (38, 20, 26), 0.72)
        white = (250, 240, 236)
        for side in (0, 1):
            at = (lambda x: x) if side == 0 else (lambda x: 7 - x)
            for y in (4, 5, 6):
                for x in (1, 2, 3):
                    clear(at(x), y)
            clear(at(2), 7)
            clear(at(3), 7)
            for x in (1, 2):  # the shade of the fringe, and one fine line of lashes under it
                half(at(x), 8, mix(shade(hair, -0.9), flesh(self.tone, -1.2), 0.35))
                half(at(x), 9, line)
            unit(at(3), 4, flesh(self.tone, -0.9 if side == 0 else -1.1))
            for x, column in ((1, (mix(white, (150, 110, 130), 0.4), white, white, None)), (2, (dark, dark, pale, None))):
                for i, c in enumerate(column):
                    half(at(x), 10 + i, c or flesh(self.tone, -0.75 if x == 1 else -0.55))
            unit(at(3), 5, flesh(self.tone, -0.3 - 0.2 * side))
            unit(at(3), 6, flesh(self.tone, 0.1 if side == 0 else -0.25))
            unit(at(1), 7, mix(flesh(self.tone, -0.3), (228, 104, 104), 0.24))
            unit(at(2), 7, flesh(self.tone, -0.25))
            unit(at(3), 7, flesh(self.tone, -0.1))
            # the lash drawn out at the corner, on the hair beside the eye
            px[(fx + at(0)) * K + (K - 1 if side == 0 else 0), (fy + 4) * K + 1] = line + (255,)

    def shut(self):
        """Her shut eyes: the lids' skin and one dark line across each."""
        img = Image.new("RGBA", (64 * K, 64 * K), (0, 0, 0, 0))
        x0, y0, _, _ = HEAD["front"]
        low = 14 if self.n == OWN_FACE else 13
        for x in (1, 2, 5, 6):
            for i in range(K):
                for y in range(10, low):
                    img.putpixel(((x0 + x) * K + i, y0 * K + y), flesh(self.tone, -0.35) + (255,) if y < low - 2 else LASH)
        return img

    # --- the hair by itself ---
    def falls(self):
        """Where the hair lies over the breast, the shoulders and the back: its own colours, unbroken from the top down."""
        out = {}
        for part in (BODY, JACKET):
            for face in ("front", "back", "right", "left"):
                x0, y0, x1, y1 = part[face]
                for x in range(x0 * K, x1 * K):
                    gap = 0
                    for y in range(y0 * K, y1 * K):
                        c = self.px[x, y]
                        if self.hairy(c):
                            out[x, y if part is JACKET else y + 16 * K] = c
                            gap = 0
                        elif c[3] or part is BODY:
                            gap += 1
                            if gap > K:
                                break
        return out

    def tint(self, c, colour):
        lights = sorted(light(t) for t in self.tress)
        low, high = lights[0], lights[-1]
        middle = light(self.dye)
        d = (light(c) - middle) / max(10.0, high - low) * 3.0
        return shade(colour, max(-2.0, min(1.3, d))) + (255,)

    def head(self, sheet, colour=None):
        """Her head on {sheet}, both layers; {colour}: the hair of that one, and whatever she wears in it with it."""
        own = self.img.copy()
        if colour:
            px = own.load()
            fx, fy, _, _ = HEAD["front"]
            for part in (HEAD, HAT):
                for face, (x0, y0, x1, y1) in part.items():
                    for y in range(y0 * K, y1 * K):
                        for x in range(x0 * K, x1 * K):
                            face_itself = part is HEAD and (face == "bottom" or face == "front" and (y >= (fy + 4) * K and fx * K <= x < (fx + 8) * K
                                                                                                 and (0 < x // K - fx < 7 or not self.hairy(px[x, y]))
                                                                                                 or px[x, y] in self.bare))
                            if px[x, y][3] and not face_itself:
                                px[x, y] = self.tint(px[x, y], colour)
        for part in (HEAD, HAT):
            for x0, y0, x1, y1 in part.values():
                sheet.paste(own.crop((x0 * K, y0 * K, x1 * K, y1 * K)), (x0 * K, y0 * K))

    def half(self, right):
        """The colour of one half of her hair (one may be dyed)."""
        x0, y0, _, _ = HAT["front"]
        seen = sorted((self.img.getpixel(((x0 + x) * K, y * K)) for x in (range(4) if right else range(4, 8)) for y in range(y0 + 3, y0 + 8)), key=light)
        seen = [c[:3] for c in seen if c[3] and self.hairy(c)]
        return seen[len(seen) // 2] if seen else self.dye

    def hair(self, sheet, colour=None):
        """Her hair over the clothes on {sheet}, on the torso's outer layer: as her skin has it, or, where that shows too little of it (under a
        hood, black on black), as another of them wears hers (FALLS), in her own colours."""
        other = FALLS.get(self.n)
        if other == 0:
            return
        lender = Girl(other) if other else self
        halves = [colour or self.half(True), colour or self.half(False)] if other or colour else None
        falls = lender.combed()
        for (x, y), (c, d) in falls.items():
            u = x // K
            right = u < JACKET["front"][0] + 4 or u >= JACKET["back"][0] + 4
            c = lender.tint(c, halves[0 if right else 1]) if halves else c
            sheet.putpixel((x, y), shade(c, d) + (255,) if d else c)

    def combed(self):
        """Her hair as it lies: down the back in one piece, with a deeper strand where the cloth shows through it; before the shoulders in two
        locks, so that what she wears is seen."""
        out = {}
        falls = self.falls()
        x0, y0, x1, _ = JACKET["back"]
        for x in range(x0 * K, x1 * K):
            rows = [y for (u, y) in falls if u == x]
            for y in range(y0 * K, max(rows) + 1 if rows else 0):
                if (x, y) in falls:
                    out[x, y] = falls[x, y], 0.0
                    continue
                beside = [falls[x + d * i, y] for i in range(1, 7) for d in (-1, 1) if (x + d * i, y) in falls]
                if beside:
                    out[x, y] = beside[0], -0.7
        for name in ("front", "right", "left"):
            x0, y0, x1, _ = JACKET[name]
            for (x, y), c in falls.items():
                u, v = x // K - x0, y // K - y0
                if x0 <= x // K < x1 and 0 <= v < 12 and (name != "front" or v < LOCKS[u]):
                    out[x, y] = c, 0.0
        return out


# how far down the back (units) the hair comes, column by column from the spine out to the side: long and full, long to a point, to the middle of
# the back, to the shoulder blades
CUTS = ((10.0, 9.5, 8.5, 6.0), (9.5, 8.0, 6.0, 3.5), (7.5, 7.0, 6.0, 4.0), (5.5, 5.5, 4.5, 3.0))
# lighter and darker strands across the back, column by column (pixels)
STRANDS = (-0.55, -0.1, 0.2, -0.25, 0.3, 0.0, -0.35, 0.15, -0.15, 0.35, 0.05, -0.3, 0.25, -0.2, 0.0, -0.5)


def nape(img, girl, dye):
    """The hair's tone where it leaves the head, column by column (pixels) of the back: the middle one of what the head has there, or her hair's
    own under a hood or a hat."""
    px = img.load()
    (hx, hy, _, _), (tx, ty, _, _) = HEAD["back"], HAT["back"]
    out = []
    for x in range(8 * K):
        seen = []
        for y in range(4 * K, 8 * K):
            c = px[tx * K + x, ty * K + y]
            c = c if c[3] > 200 else px[hx * K + x, hy * K + y]
            if c[3] > 200 and (dye or girl.hairy(c)):
                seen.append(c[:3])
        seen.sort(key=light)
        out.append(seen[len(seen) // 2] if len(seen) > 2 else None)
    half = [dye or girl.half(False), dye or girl.half(True)]  # (seen from behind her left is on the left)
    return [c or half[x // (4 * K)] for x, c in enumerate(out)]


def mane(img, girl, dye, look):
    """The hair down the back, over clothes or bare skin: out of the head in its own colours, in one piece as far as its tips, which end one below the other, narrower the
    further down; a sheen across it under the nape, darker towards the tips, and its shade on what is below it."""
    px = img.load()
    rng = random.Random(7700 + look)
    x0, y0, _, _ = JACKET["back"]
    bx, by, _, _ = BODY["back"]
    cut = CUTS[rng.randrange(len(CUTS))]
    tones = nape(img, girl, dye)
    ends = []
    for x in range(8 * K):
        out = abs(x + 0.5 - 4 * K) / K  # units from the spine
        i = min(3, int(out))
        tip = cut[i] + (rng.random() - 0.5) * 1.2 - (0.5 if x % 3 == 2 else 0.0)
        ends.append(max(2, int(round(tip * K))))
    ends[0], ends[-1] = min(ends[0], ends[1] - 1), min(ends[-1], ends[-2] - 1)
    for x, end in enumerate(ends):
        for y in range(end):
            down = y / end
            d = STRANDS[x] * (0.5 + 0.7 * down) - 0.9 * max(0.0, down - 0.55) / 0.45
            wave = y - 2.5 * K + abs(x + 0.5 - 4 * K) * 0.35
            d += 0.75 * max(0.0, 1.0 - abs(wave) / K)
            px[x0 * K + x, y0 * K + y] = shade(tones[x], max(-1.6, min(1.1, d))) + (255,)
        for y in range(end, min(12 * K, end + K)):  # its shade
            at = (x0 * K + x, y0 * K + y) if px[x0 * K + x, y0 * K + y][3] else (bx * K + x, by * K + y)
            r, g, b, a = px[at]
            k = 0.84 if y == end else 0.93
            px[at] = (int(r * k), int(g * k), int(b * k), a)


def of(side, look):
    """The girl {side}'s {look} is, and the dye of her hair (none: her own)."""
    if side == "civilian" and look >= FIRST:
        n = look - FIRST + 1
        return Girl(n, rgb(SKIN[n]) if n in SKIN else None), None
    n, dye, tone, eyes = WOMEN[side][look]
    return Girl(n, rgb(tone), eyes, rgb(dye)), rgb(dye)
