#!/usr/bin/env python3
# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""Paints the sea's people, the pirates, the Marines and the townsfolk, in what each of them wears.

The women's heads and hair, and the townswomen with no trade as they are, clothes and all, come from the skins in art/girls (tools/girls.py). The rest
is painted here. Each is a slim-armed player skin painted one pixel to a unit in the manner of art/swim/bikini.png, saved at twice that (its small details
are half a unit): a head of its own (a man's: tools/adult_heads.py), the bare skin of its body shaded as skin is, and over it the pieces of
an outfit (WEAR and OWN), each a function here: tops, coats, skirts, boots, hats. Cloth is flat colour in a few steps, lit from
the front and turning towards violet in its folds. Beside each skin, <side>_<look>_closed.png: the same face's shut eyes, laid over the skin when it
blinks; and for a townsperson with a trade <side>_<look>_own.png, the same person in clothes of their own.

The Marines wear the Marine outfit (armor) over the skin, so theirs is the uniform under it with nothing on the outer layer where the outfit goes:
that layer stands off the body, outside the outfit's shirt, and would show through it.

Skin, the shaded cloth at twice the size, paints the warlords (tools/warlord_skins.py).

Writes src/main/resources/assets/hexhaki/textures/piece/npc/, the looks in SeaRules.LOOKS' and CivilianRules.LOOKS' order (rank or trade, female).
Usage: python3 tools/npc_skins.py [FOLDER]
"""
import os
import random
import sys

from PIL import Image

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import adult_heads  # noqa: E402
import girls  # noqa: E402
from adult_heads import flesh, shade  # noqa: E402

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
OUT = os.path.join(ROOT, "src/main/resources/assets/hexhaki/textures/piece/npc")
K = 2  # pixels per skin unit (a 128 px skin)

# Regions of a 64-unit skin, slim (Alex) arms: part -> {face: (x0, y0, x1, y1)}; outer layers listed separately.
HEAD = {"top": (8, 0, 16, 8), "bottom": (16, 0, 24, 8), "right": (0, 8, 8, 16), "front": (8, 8, 16, 16), "left": (16, 8, 24, 16),
        "back": (24, 8, 32, 16)}
HAT = {k: (a + 32, b, c + 32, d) for k, (a, b, c, d) in HEAD.items()}
BODY = {"top": (20, 16, 28, 20), "bottom": (28, 16, 36, 20), "right": (16, 20, 20, 32), "front": (20, 20, 28, 32), "left": (28, 20, 32, 32),
        "back": (32, 20, 40, 32)}
JACKET = {k: (a, b + 16, c, d + 16) for k, (a, b, c, d) in BODY.items()}
R_ARM = {"top": (44, 16, 47, 20), "bottom": (47, 16, 50, 20), "right": (40, 20, 44, 32), "front": (44, 20, 47, 32), "left": (47, 20, 51, 32),
         "back": (51, 20, 54, 32)}
L_ARM = {"top": (36, 48, 39, 52), "bottom": (39, 48, 42, 52), "right": (32, 52, 36, 64), "front": (36, 52, 39, 64), "left": (39, 52, 43, 64),
         "back": (43, 52, 46, 64)}
R_SLEEVE = {k: (a, b + 16, c, d + 16) for k, (a, b, c, d) in R_ARM.items()}
L_SLEEVE = {k: (a + 16, b, c + 16, d) for k, (a, b, c, d) in L_ARM.items()}
R_LEG = {"top": (4, 16, 8, 20), "bottom": (8, 16, 12, 20), "right": (0, 20, 4, 32), "front": (4, 20, 8, 32), "left": (8, 20, 12, 32),
         "back": (12, 20, 16, 32)}
L_LEG = {"top": (20, 48, 24, 52), "bottom": (24, 48, 28, 52), "right": (16, 52, 20, 64), "front": (20, 52, 24, 64), "left": (24, 52, 28, 64),
         "back": (28, 52, 32, 64)}
R_PANTS = {k: (a, b + 16, c, d + 16) for k, (a, b, c, d) in R_LEG.items()}
L_PANTS = {k: (a - 16, b, c - 16, d) for k, (a, b, c, d) in L_LEG.items()}
SIDES = ("right", "front", "left", "back")

# the looks (SeaRules.LOOKS): rank, female; each one's head and hair: tools/adult_heads.py
# (the last four of each side: a man and a woman grunt, a man and a woman officer)
LOOKS = [(0, 0), (0, 0), (0, 1), (0, 1), (1, 0), (1, 1), (2, 0), (2, 1), (0, 0), (0, 1), (1, 0), (1, 1)]
CIV_LOOKS = [(0, 0), (0, 1), (1, 0), (1, 1), (2, 0), (2, 1), (3, 0), (4, 1), (5, 0), (5, 1), (6, 0), (7, 1), (8, 0), (8, 1),
             (9, 0), (9, 1), (10, 0), (10, 1), (11, 0), (11, 1)] + [(12, 0)] * 6 + [(12, 1)] * 6 + [(13, 0)] * 2 + [(12, 1)] * 51
# the trade of those who have none
PLAIN = 12


def rgb(hexcode):
    hexcode = hexcode.lstrip("#")
    return tuple(int(hexcode[i:i + 2], 16) for i in (0, 2, 4))


def mul(c, k):
    return tuple(max(0, min(255, int(round(v * k)))) for v in c[:3])


def mix(a, b, t):
    return tuple(int(round(a[i] + (b[i] - a[i]) * t)) for i in range(3))


class Skin:
    def __init__(self, seed):
        self.img = Image.new("RGBA", (64 * K, 64 * K), (0, 0, 0, 0))
        self.px = self.img.load()
        self.rng = random.Random(seed)

    # --- painting in skin units (64 across); every unit is K pixels ---
    def put(self, x, y, c, a=255):
        if 0 <= x < 64 * K and 0 <= y < 64 * K:
            self.px[x, y] = tuple(c[:3]) + (a,)

    def get(self, x, y):
        return self.px[x, y]

    def clear(self, rect):
        x0, y0, x1, y1 = rect
        for y in range(y0 * K, y1 * K):
            for x in range(x0 * K, x1 * K):
                self.px[x, y] = (0, 0, 0, 0)

    def cloth(self, rect, c, rows=None, top=1.06, bottom=0.9, noise=0.035, a=255):
        """Fill {rect} (or its rows r0..r1 in units) with cloth: lit from above, darker down it, a fine weave of noise."""
        x0, y0, x1, y1 = rect
        r0, r1 = (y0, y1) if rows is None else (y0 + rows[0], y0 + rows[1])
        h = max(1, (y1 - y0) * K - 1)
        for y in range(int(r0 * K), int(r1 * K)):
            t = (y - y0 * K) / h
            k = top + (bottom - top) * t
            for x in range(x0 * K, x1 * K):
                n = 1.0 + (self.rng.random() - 0.5) * 2 * noise
                self.put(x, y, mul(c, k * n), a)

    def rect(self, box, c):
        """A plain patch ({box} in units, half ones too)."""
        x0, y0, x1, y1 = (int(round(v * K)) for v in box)
        for y in range(y0, max(y1, y0 + 1)):
            for x in range(x0, max(x1, x0 + 1)):
                self.put(x, y, c)

    def hline(self, rect, row, c, k=1.0, thick=1):
        """A line across {rect} at unit row {row} (a seam, a hem, a belt edge), {thick} pixels."""
        x0, y0, x1, y1 = rect
        for y in range(int((y0 + row) * K), int((y0 + row) * K) + thick):
            for x in range(x0 * K, x1 * K):
                self.put(x, y, mul(c, k))

    def vline(self, rect, col, c, rows=None, k=1.0, thick=1):
        x0, y0, x1, y1 = rect
        r0, r1 = (y0, y1) if rows is None else (y0 + rows[0], y0 + rows[1])
        for x in range(int((x0 + col) * K), int((x0 + col) * K) + thick):
            for y in range(int(r0 * K), int(r1 * K)):
                self.put(x, y, mul(c, k))

    def folds(self, rect, c, count, rows=None, length=(3, 6)):
        """Creases: short darker strokes running down and a little across, a lit pixel beside each."""
        x0, y0, x1, y1 = rect
        r0, r1 = (y0, y1) if rows is None else (y0 + rows[0], y0 + rows[1])
        for _ in range(count):
            x = self.rng.uniform(x0 * K + 1, x1 * K - 2)
            y = self.rng.uniform(r0 * K, r1 * K - 2)
            dx = self.rng.choice((-0.5, -0.35, 0.35, 0.5, 0.0))
            for i in range(self.rng.randint(*length)):
                xi, yi = int(x + dx * i), int(y + i)
                if x0 * K <= xi < x1 * K - 1 and r0 * K <= yi < r1 * K:
                    self.put(xi, yi, mul(c, 0.8))
                    self.put(xi + 1, yi, mul(c, 1.1))

    def dot(self, x, y, c, size=1):
        for j in range(size):
            for i in range(size):
                self.put(int(x * K) + i, int(y * K) + j, c)


# --- the wardrobe ---------------------------------------------------------------------------------------------------------------------

ARMS = (R_ARM, L_ARM)
SLEEVES = (R_SLEEVE, L_SLEEVE)
LEGS = (R_LEG, L_LEG)
PANTS = (R_PANTS, L_PANTS)
# how the light falls across a face eight, four or three columns wide, and how much of it each side of the body has
ACROSS = {8: (-0.8, -0.1, 0.45, 0.15, 0.15, 0.45, -0.1, -0.8), 4: (-0.55, 0.25, 0.25, -0.55), 3: (-0.3, 0.4, -0.3)}
ROUND = {"front": 0.0, "right": -0.3, "left": -0.3, "back": -0.2}
GOLD = rgb("e8b84c")


class Dresser(adult_heads.Art):
    """A person being dressed: each method below a piece, over those put on before it. Colours are given as six hex digits."""

    def __init__(self, tone, hair, female):
        super().__init__()
        self.tone, self.hair, self.female = tone, hair, female

    # --- cloth and skin ---
    def cell(self, part, side, x, y, c, d=0.0):
        x0, y0, _, _ = part[side]
        self.put(x0 + x, y0 + y, shade(c, d))

    def bare(self, part, side, x, y, d=0.0):
        x0, y0, _, _ = part[side]
        self.put(x0 + x, y0 + y, flesh(self.tone, d))

    def wrap(self, part, frm, to, c, d=0.0, sides=SIDES, cols=None, hem=True, stripes=None, pleats=False):
        """Cloth round a part, from one row to another: lit in the middle, creased here and there, its hem in shade."""
        for side in sides:
            x0, _, x1, _ = part[side]
            for x in cols if cols is not None else range(x1 - x0):
                for y in range(frm, to):
                    fold = (x * 7 + y * 13 + len(side) * 5) % 11
                    e = d + ROUND[side] + ACROSS[x1 - x0][x] + (-0.55 if fold == 0 else 0.3 if fold == 5 else 0.0)
                    e += 0.35 if y == frm else -0.6 if hem and y == to - 1 else 0.0
                    if pleats:
                        e += 0.45 if (x + (side in ("left", "back"))) % 2 else -0.55
                    self.cell(part, side, x, y, stripes if stripes and y % 2 else c, e * 0.8)

    def band(self, part, row, c, d=0.0, sides=SIDES):
        for side in sides:
            x0, _, x1, _ = part[side]
            for x in range(x1 - x0):
                self.cell(part, side, x, row, c, d + ROUND[side] + ACROSS[x1 - x0][x] * 0.6)

    def lid(self, part, name, c, d=0.0):
        x0, y0, x1, y1 = part[name]
        for y in range(y0, y1):
            for x in range(x0, x1):
                self.put(x, y, shade(c, d))

    def figure(self):
        """The bare body under everything: a woman's collarbones, the hollow between, her waist; a man's chest and belly."""
        for part in (BODY,) + ARMS + LEGS:
            for side, (x0, y0, x1, y1) in part.items():
                for y in range(y1 - y0):
                    for x in range(x1 - x0):
                        d = {"top": 0.2, "bottom": -1.2}.get(side)
                        if d is None:
                            d = (ROUND[side] + ACROSS[x1 - x0][x]) * 0.7 - (0.3 if part is not BODY and y in (5, 6) else 0.0)
                            d -= 0.35 if part is not BODY and y == 11 else 0.0
                        self.bare(part, side, x, y, d)
        if self.female:
            marks = {(3, 0): 0.4, (4, 0): 0.4, (1, 1): 0.5, (6, 1): 0.5, (2, 1): -0.5, (5, 1): -0.5, (3, 2): -0.7, (4, 2): -0.5, (3, 3): -1.1, (4, 3): -0.8,
                     (3, 4): -0.9, (4, 4): -0.6, (1, 6): -0.9, (2, 6): -0.8, (5, 6): -0.8, (6, 6): -0.9, (3, 7): 0.4, (4, 7): 0.4, (3, 9): -1.1,
                     (0, 7): -1.3, (7, 7): -1.3, (0, 8): -1.3, (7, 8): -1.3, (1, 11): -0.7, (6, 11): -0.7}
        else:
            marks = {(2, 0): -0.5, (5, 0): -0.5, (3, 1): -0.4, (4, 1): -0.4, (1, 2): 0.6, (2, 2): 0.6, (5, 2): 0.6, (6, 2): 0.6, (3, 3): -0.8, (4, 3): -0.5,
                     (1, 4): -1.2, (2, 4): -1.2, (5, 4): -1.2, (6, 4): -1.2, (3, 5): -0.6, (3, 6): -0.7, (2, 7): -0.7, (5, 7): -0.7, (3, 8): -0.7, (2, 9): -0.6,
                     (5, 9): -0.6, (3, 10): -0.9, (1, 11): -0.7, (6, 11): -0.7}
        for (x, y), d in marks.items():
            self.bare(BODY, "front", x, y, d)
        for y in range(1, 11):  # the line of the back
            self.bare(BODY, "back", 3, y, -0.7)
        for leg in LEGS:
            self.bare(leg, "front", 1, 6, 0.35)
            self.bare(leg, "front", 2, 7, -0.7)

    # --- tops ---
    def shirt(self, c, neck=2, sleeves=4, frm=0, to=12, stripes=None, collar=None, cuffs=None, open=0, puff=0):
        """A shirt: its neck so many rows deep, its sleeves so many long; open: unbuttoned down to that row."""
        self.wrap(BODY, frm, to, c, stripes=stripes, hem=to < 12)
        if frm == 0:
            self.lid(BODY, "top", c, 0.3)
        keep = {(x, y) for y in range(max(neck, open)) for x in range(8)
                if abs(x - 3.5) < (neck - y + 0.6 if y < neck else 0) or y < open and abs(x - 3.5) < 2.6 - y * 1.6 / open}
        self.reveal(keep)
        for x, y in keep:
            for side_x in (x - 1, x + 1):
                if (side_x, y) not in keep and 0 <= side_x < 8 and y >= frm:
                    self.cell(BODY, "front", side_x, y, collar or c, 0.8 if not collar else 0.2)
        self.sleeves(c, sleeves, stripes, cuffs, puff)

    def reveal(self, cells):
        """The skin again at these places of the breast, as {figure} had it."""
        under = Dresser(self.tone, self.hair, self.female)
        under.figure()
        x0, y0, _, _ = BODY["front"]
        for x, y in cells:
            self.px[x0 + x, y0 + y] = under.px[x0 + x, y0 + y]

    def sleeves(self, c, to, stripes=None, cuffs=None, puff=0, frm=0):
        for arm, over in zip(ARMS, SLEEVES):
            if to > frm:
                self.wrap(arm, frm, to, c, stripes=stripes)
                if frm == 0:
                    self.lid(arm, "top", c, 0.4)
                if cuffs:
                    self.band(arm, to - 1, cuffs, 0.3)
            if puff:
                self.wrap(over, frm, frm + puff, c, 0.3)
                if frm == 0:
                    self.lid(over, "top", c, 0.6)

    def tied(self, c, trim=None):
        """A short shirt tied under the breast, its sleeves rolled."""
        self.wrap(BODY, 0, 6, c)
        self.lid(BODY, "top", c, 0.3)
        self.reveal({(x, y) for y in range(5) for x in range(8) if abs(x - 3.5) < (1, 2, 2, 1, 1)[y]})
        for x in (2, 5):
            self.cell(BODY, "front", x, 0, c, 1.0)
        for y in (1, 2):
            for x in (1, 6):
                self.cell(BODY, "front", x, y, c, 0.9)
        for x, y, d in ((3, 5, 0.6), (4, 5, -0.2), (3, 6, 0.2), (4, 6, -0.7), (2, 7, -0.4)):
            self.cell(JACKET, "front", x, y, trim or c, d)
        self.sleeves(c, 4, cuffs=trim or c)

    def bustier(self, c, trim, to=7, lace=None, frm=2):
        """A fitted top with bare shoulders, cut like a heart, to under the breast or to the hips."""
        self.wrap(BODY, frm, to, c)
        self.reveal({(3, frm), (4, frm), (0, frm), (7, frm)})
        for x in (1, 2, 5, 6):
            self.cell(BODY, "front", x, frm, trim, 0.4)
        for x in (3, 4):
            self.cell(BODY, "front", x, frm + 1, trim, -0.2)
        for y in range(3, 6):
            self.cell(BODY, "front", 3, y, c, -1.3)
        self.band(BODY, to - 1, trim, -0.1)
        if lace:
            for y in range(frm + 2, to - 1):
                self.small(46 + (0 if y % 2 else 1), (20 + y) * 2, lace)
                self.small(48 + (1 if y % 2 else 0), (20 + y) * 2 + 1, lace)

    def corset(self, c, trim, frm=6, to=11, lace=None):
        """Over a blouse: bones, a lace down the front, the waist drawn in."""
        self.wrap(BODY, frm, to, c)
        for y in range(frm, to):
            for x in (0, 7):
                self.cell(BODY, "front", x, y, c, -1.7)
            for x in (2, 5):
                self.cell(BODY, "front", x, y, c, 0.9)
        self.band(BODY, frm, trim, 0.2)
        self.band(BODY, to - 1, trim, -0.2)
        for y in range(frm + 1, to - 1):
            for half in (0, 1):
                self.small(46 + (half if y % 2 else 1 - half), (20 + y) * 2 + half, lace or trim)
                self.small(48 + (1 - half if y % 2 else half), (20 + y) * 2 + half, lace or trim)

    def blouse(self, c, sleeves=8, frm=2):
        """Off the shoulders: a soft edge across the breast and full sleeves from under them."""
        self.wrap(BODY, frm, 12, c, 0.15)
        self.reveal({(3, frm), (4, frm)})
        for side in SIDES:
            x0, _, x1, _ = BODY[side]
            for x in range(x1 - x0):
                self.cell(JACKET, side, x, frm + (side == "front" and x in (3, 4)), c, 0.9 if x % 2 else -0.1)
        for arm, over in zip(ARMS, SLEEVES):
            self.wrap(arm, 2, sleeves, c)
            self.wrap(over, 2, 5, c, 0.4)
            self.wrap(over, sleeves - 2, sleeves, c, 0.3)

    def straps(self, c):
        for x in (1, 6):
            for y in (0, 1, 2):
                self.cell(BODY, "front", x, y, c, 0.2)
                self.cell(BODY, "back", x, y, c, -0.2)
            for y in range(4):
                self.put(BODY["top"][0] + x, BODY["top"][1] + y, shade(c, 0.4))

    def halter(self, c, trim, to=6):
        """Tied behind the neck, the back bare."""
        self.wrap(BODY, 3, to, c, sides=("front", "right", "left"))
        for x, y in ((2, 0), (5, 0), (2, 1), (5, 1), (1, 2), (2, 2), (5, 2), (6, 2)):
            self.cell(BODY, "front", x, y, c, 0.5)
        for y in range(3, to):
            self.cell(BODY, "front", 3, y, c, -1.0)
        self.reveal({(3, 3), (0, 3), (7, 3)})
        self.band(BODY, to - 1, trim, 0.0)
        for x in (3, 4):
            self.cell(BODY, "back", x, 0, trim, 0.2)

    def dress(self, c, trim, frm=2):
        """The top of a dress: a round neck, the waist taken in."""
        self.wrap(BODY, frm, 12, c, hem=False)
        self.reveal({(3, frm), (4, frm)} | {(x, y) for y in range(frm) for x in range(8)})
        for x in (1, 2, 5, 6):
            self.cell(BODY, "front", x, frm, trim, 0.5)
        for x in (3, 4):
            self.cell(BODY, "front", x, frm + 1, trim, 0.1)
        for x, y in ((1, 6), (2, 6), (5, 6), (6, 6)):
            self.cell(BODY, "front", x, y, c, -1.0)
        for y in (7, 8):
            for x in (0, 7):
                self.cell(BODY, "front", x, y, c, -1.8)

    def girdle(self, c):
        """A ribbon round the waist of a dress."""
        self.band(BODY, 8, c, 0.1)

    def robe(self, c, trim, sleeves=8, deep=5, to=12):
        """Crossed at the breast, left over right, its edge another colour, its sleeves wide."""
        self.wrap(BODY, 0, to, c, hem=False)
        self.lid(BODY, "top", c, 0.3)
        self.reveal({(x, y) for y in range(deep) for x in range(8) if abs(x - 3.5) < 2.6 - y * 2.2 / deep})
        for y in range(deep + 2):
            for x in range(8):
                if abs(x - (0.9 + y * 2.4 / deep)) < 0.55 or y < deep and abs(x - (6.1 - y * 2.4 / deep)) < 0.55:
                    self.cell(BODY, "front", x, y, trim, 0.3 if x < 4 else -0.2)
        for x in range(8):
            self.cell(BODY, "back", x, 0, trim, 0.0)
        for arm, over in zip(ARMS, SLEEVES):
            self.wrap(arm, 0, sleeves, c)
            self.lid(arm, "top", c, 0.4)
            self.wrap(over, max(0, sleeves - 5), sleeves, c, 0.1)
            self.band(over, sleeves - 1, trim, 0.2)

    def knit(self, c, sleeves=11, frm=0, neck=0):
        """Ribbed wool, close to the body."""
        self.wrap(BODY, frm, 12, c, pleats=False)
        if frm == 0:
            self.lid(BODY, "top", c, 0.3)
        for y in range(frm + 5, 10, 2):
            for x in (1, 3, 5):
                self.cell(BODY, "front", x, y, c, -0.6)
        for x in range(8):
            for side in ("front", "back"):
                self.cell(BODY, side, x, 11, c, -0.9 if x % 2 else 0.1)
        if frm or neck:
            self.reveal({(x, y) for y in range(neck) for x in range(8) if abs(x - 3.5) < neck - y + 0.6} | ({(3, frm), (4, frm)} if frm else set()))
        self.sleeves(c, sleeves, frm=2 if frm else 0)
        if frm:
            for over in SLEEVES:
                self.wrap(over, 2, 4, c, 0.5)

    # --- over them ---
    def vest(self, c, trim, gap=2, to=11):
        """Open down the front, on the outer layer."""
        for side in ("right", "left", "back"):
            self.wrap(JACKET, 0, to, c, sides=(side,))
        left = [x for x in range(8) if abs(x - 3.5) > gap]
        self.wrap(JACKET, 0, to, c, 0.1, sides=("front",), cols=left)
        edge = [x for x in left if abs(x - 3.5) < gap + 1]
        for y in range(to):
            for x in edge:
                self.cell(JACKET, "front", x, y, trim, 0.2 if y < to - 1 else -0.4)
        x0, y0, _, _ = JACKET["top"]
        for x in left:
            for y in range(4):
                self.put(x0 + x, y0 + y, shade(c, 0.4))

    def coat(self, c, trim, tails=6, sleeves=11, gap=2, lapel=None, buttons=None, epaulettes=None, cape=0, cuffs=None):
        """A long coat open over what is under it; cape: only laid over the shoulders."""
        self.vest(c, trim, gap, 12)
        if lapel:
            for x, y in ((1, 0), (1, 1), (1, 2), (1, 3), (0, 1), (0, 2), (6, 0), (6, 1), (6, 2), (6, 3), (7, 1), (7, 2)):
                if gap < 3 or x in (0, 7):
                    self.cell(JACKET, "front", x, y, lapel, 0.5 if y < 2 else -0.1)
        if buttons:
            for y in (5, 7, 9):
                for x in ((20 + 1) * 2, (20 + 6) * 2 + 1):
                    self.small(x, (36 + y) * 2, buttons)
        if cape:
            for over in SLEEVES:
                self.wrap(over, 0, cape, c, 0.1)
                self.lid(over, "top", c, 0.5)
                self.band(over, cape - 1, trim, 0.1)
        elif sleeves:
            for over in SLEEVES:
                self.wrap(over, 0, sleeves, c, 0.1)
                self.lid(over, "top", c, 0.5)
                self.band(over, sleeves - 1, trim, 0.2)
                if cuffs:
                    self.band(over, sleeves - 2, cuffs, 0.0)
                    self.band(over, sleeves - 3, cuffs, 0.4)
        if epaulettes:
            for over in SLEEVES:
                self.lid(over, "top", epaulettes, 0.5)
                self.band(over, 0, epaulettes, 0.6)
                for side in SIDES:
                    x0, _, x1, _ = over[side]
                    for x in range(0, x1 - x0, 2):
                        self.cell(over, side, x, 1, epaulettes, -0.6)
        for pants, inner in zip(PANTS, ("left", "right")):
            for side in ("back", "right" if inner == "left" else "left"):
                self.wrap(pants, 0, tails, c, -0.1, sides=(side,), hem=False)
                self.band(pants, tails - 1, trim, 0.0, sides=(side,))
            x = 0 if inner == "left" else 3
            for y in range(tails):
                self.cell(pants, "front", x, y, trim if y == tails - 1 else c, -0.1)

    def apron(self, c, frm=6, legs=5, bib=0):
        for x in range(1, 7):
            for y in range(frm, 12):
                self.cell(JACKET, "front", x, y, c, ACROSS[8][x] + (0.4 if y == frm else 0.0))
        for y in range(bib, frm):
            for x in range(2, 6):
                self.cell(JACKET, "front", x, y, c, ACROSS[8][x] + 0.1)
        for pants, cols in zip(PANTS, ((1, 2, 3), (0, 1, 2))):
            for x in cols:
                for y in range(legs):
                    self.cell(pants, "front", x, y, c, (-0.8 if y == legs - 1 else 0.0) - 0.1 * (y % 3))
        self.band(JACKET, frm, c, -0.5, sides=("right", "left", "back"))
        for x in (3, 4):
            for y in range(frm - 1, frm + 3):
                self.cell(JACKET, "back", x, y, c, 0.4 if x == 3 else -0.3)

    def overalls(self, c, buckle):
        self.wrap(BODY, 5, 12, c, hem=False)
        for y in range(2, 5):
            for x in range(2, 6):
                self.cell(BODY, "front", x, y, c, 0.3 if y == 2 else ACROSS[8][x])
        for x in (1, 6):
            for y in range(0, 5):
                self.cell(BODY, "front", x, y, c, 0.2)
                self.cell(BODY, "back", x, y, c, -0.1)
        self.cell(BODY, "front", 1, 2, buckle, 0.4)
        self.cell(BODY, "front", 6, 2, buckle, 0.4)
        self.cell(BODY, "front", 3, 6, c, -1.0)
        self.cell(BODY, "front", 4, 6, c, -1.0)

    def braces(self, c):
        for x in (1, 6):
            for y in range(0, 10):
                self.cell(BODY, "front", x, y, c, 0.2 if y < 5 else -0.2)
                self.cell(BODY, "back", x, y, c, -0.2)

    def sash(self, c, tail=4, row=9):
        self.wrap(JACKET, row, row + 2, c, 0.2)
        if tail:
            for i, x in enumerate((2, 3)):
                for y in range(tail - i):
                    self.cell(R_PANTS, "front", x, y, c, 0.5 - 0.5 * i - (0.7 if y == tail - i - 1 else 0.0))
            for x in (2, 3):
                self.cell(JACKET, "front", x, row + 1, c, 0.9 if x == 2 else -0.6)

    def belt(self, c, buckle, row=10):
        self.band(BODY, row, c, 0.1)
        for x in (3, 4):
            self.cell(BODY, "front", x, row, buckle, 0.6 if x == 3 else 0.0)

    def scarf(self, c):
        """A kerchief round the neck, its knot on the breast."""
        self.lid(JACKET, "top", c, 0.3)
        self.band(JACKET, 0, c, 0.3)
        for x, y, d in ((2, 1, 0.2), (3, 1, 0.6), (4, 1, -0.4), (5, 1, -0.1), (3, 2, 0.0), (4, 2, -0.8)):
            self.cell(JACKET, "front", x, y, c, d)

    def necklace(self, c, drop=None):
        for x, y in ((4, 0), (5, 1), (6, 2), (11, 0), (10, 1), (9, 2), (7, 3), (8, 3)):
            self.small(40 + x, 40 + y, c)
        if drop:
            for x in (7, 8):
                self.small(40 + x, 44, drop)

    def tie(self, c):
        for x, y, d in ((3, 1, 0.4), (4, 1, 0.0), (3, 2, 0.1), (4, 2, -0.4), (3, 3, 0.1), (4, 3, -0.4), (3, 4, -0.2)):
            self.cell(BODY, "front", x, y, c, d)

    def tattoo(self, c):
        for x, y in ((1, 2), (2, 2), (1, 3), (2, 4), (1, 5), (2, 5), (1, 6)):
            x0, y0, _, _ = L_ARM["left"]
            self.put(x0 + x, y0 + y, tuple(int(a + (b - a) * 0.62) for a, b in zip(flesh(self.tone, -0.3), c)))

    def gloves(self, c, frm=9, trim=None):
        for arm in ARMS:
            self.wrap(arm, frm, 12, c)
            self.lid(arm, "bottom", c, -0.8)
            self.band(arm, frm, trim or c, 0.6)

    def bands(self, c, frm=8, to=10):
        for arm in ARMS:
            self.wrap(arm, frm, to, c, 0.2)

    # --- below ---
    def trousers(self, c, to=12, loose=0, stripe=None):
        self.wrap(BODY, 11, 12, c, hem=False)
        for leg, over, outside in zip(LEGS, PANTS, ("right", "left")):
            self.wrap(leg, 0, to, c)
            self.lid(leg, "top", c, -0.6)
            for y in (5, 6):  # the knee
                self.cell(leg, "front", 1 if y == 5 else 2, y, c, 0.5 if y == 5 else -0.8)
            if loose:
                self.wrap(over, 0, loose, c, 0.1)
            if stripe:
                for y in range(to):
                    self.cell(over if y < loose else leg, outside, 1, y, stripe, 0.0)
                    self.cell(over if y < loose else leg, outside, 2, y, stripe, -0.2)

    def shorts(self, c, to=2):
        self.wrap(BODY, 10, 12, c, hem=False)
        for leg, outside in zip(LEGS, ("right", "left")):
            self.wrap(leg, 0, to, c)
            self.lid(leg, "top", c, -0.6)
            for x in (1, 2):
                self.cell(leg, outside, x, to - 1, c, 0.7)

    def skirt(self, c, trim, to=5, slit=0, pleats=False, dots=None, frm=9):
        """From the waist over the hips, standing off the legs; slit: open that far up before the left leg."""
        self.wrap(BODY, frm, 12, c, hem=False, pleats=pleats)
        self.wrap(JACKET, frm + 1, 12, c, 0.1, hem=False, pleats=pleats)
        for leg, over, n in zip(LEGS, PANTS, (to, to)):
            self.lid(leg, "top", c, -1.0)
            inner = "left" if leg is R_LEG else "right"
            for side in SIDES:
                self.wrap(leg, 0, min(12, max(1, n - 1)), c, -0.9, sides=(side,), hem=False)
                self.wrap(over, 0, n, c, 0.1 if side != inner else -0.7, sides=(side,), pleats=pleats)
                self.band(over, n - 1, trim, 0.1, sides=(side,))
            if dots:
                for side in SIDES:
                    x0, y0, x1, _ = over[side]
                    for y in range(1, n - 1, 2):
                        self.put(x0 + (y // 2 + len(side)) % (x1 - x0), y0 + y, dots)
        if slit:
            under = Dresser(self.tone, self.hair, self.female)
            under.figure()
            for side, cols in (("front", (1, 2, 3)), ("left", (0, 1))):
                x0, y0, _, _ = L_PANTS[side]
                bx, by, _, _ = L_LEG[side]
                for y in range(slit, to):
                    for x in cols:
                        self.px[x0 + x, y0 + y] = (0, 0, 0, 0)
                        self.px[bx + x, by + y] = under.px[bx + x, by + y]
                    self.cell(L_PANTS, side, 0 if side == "front" else 2, y, c, -0.75)  # the edges of the cloth, folded back

    def stockings(self, c, frm=3, garter=None):
        for leg in LEGS:
            self.wrap(leg, frm, 12, c, hem=False)
            self.band(leg, frm, garter or c, 0.5)
            if garter:
                self.cell(leg, "front", 1, frm - 1, garter, 0.0)

    def boots(self, c, frm=7, cuff=None, lace=None, sole=None):
        for leg, over in zip(LEGS, PANTS):
            self.wrap(leg, frm, 12, c, hem=False)
            self.lid(leg, "bottom", c, -1.5)
            self.band(leg, 11, sole or c, -1.4 if not sole else -0.2)
            if cuff:
                self.wrap(over, frm, frm + 1, cuff, 0.4, hem=False)
                self.wrap(over, frm + 1, frm + 2, cuff, -0.4, hem=False)
            self.cell(leg, "front", 1, 10, c, 0.9)
            if lace:
                for y in range(frm + 1, 10):
                    x0 = leg["front"][0]
                    self.small((x0 + 1) * 2 + (y % 2) + 1, (leg["front"][1] + y) * 2, lace)

    def heels(self, c, strap=1):
        """Low shoes, a strap round the ankle."""
        for leg in LEGS:
            self.wrap(leg, 11, 12, c, hem=False)
            self.lid(leg, "bottom", c, -1.2)
            for x in (1, 2):
                self.bare(leg, "front", x, 10, 0.2)
            if strap:
                self.band(leg, 9, c, 0.2)

    def sandals(self, c):
        for leg in LEGS:
            self.lid(leg, "bottom", c, -1.0)
            for x, y in ((0, 9), (3, 9), (1, 10), (2, 10)):
                self.cell(leg, "front", x, y, c, 0.2)
            for side in ("right", "left", "back"):
                self.band(leg, 9, c, 0.0, sides=(side,))
                self.band(leg, 11, c, -0.6, sides=(side,))

    # --- on the head ---
    def crown(self, c, rows=2, d=0.0, brim=None, top=0.5):
        x0, y0, _, _ = HAT["top"]
        for y in range(8):
            for x in range(8):
                ring = max(abs(x - 3.5), abs(y - 3.5))
                self.put(x0 + x, y0 + y, shade(c, d + top - (0.6 if ring > 3 else 0.0) + (0.4 if (x, y) in ((2, 2), (3, 2), (2, 3)) else 0.0)))
        for side in SIDES:
            for x in range(8):
                for y in range(rows):
                    self.cell(HAT, side, x, y, brim if brim and y == rows - 1 else c, d + ROUND[side] + ACROSS[8][x] * 0.7 - (0.4 if y == rows - 1 else 0.0))

    def bandana(self, c, dots=None, tails=1):
        self.crown(c, 2)
        for i, y in ((0, 2), (7, 2)):
            for side in ("right", "left"):
                self.cell(HAT, side, i, y, c, -0.7)
        if dots:
            for side in SIDES:
                for x in range(len(side) % 2, 8, 2):
                    self.cell(HAT, side, x, (x // 2) % 2, dots)
            for x, y in ((1, 1), (4, 1), (2, 3), (6, 3), (1, 5), (4, 6), (6, 6)):
                self.put(HAT["top"][0] + x, HAT["top"][1] + y, dots)
        if tails:
            for x, y, d in ((3, 2, 0.6), (4, 2, -0.5), (2, 3, 0.2), (5, 3, -0.2), (2, 4, -0.2), (5, 4, -0.7), (5, 5, -0.9)):
                self.cell(HAT, "back", x, y, c, d)

    def tricorn(self, c, trim, emblem=None, feather=None):
        self.crown(c, 3, top=0.6)
        for side in SIDES:
            for x in range(8):
                self.cell(HAT, side, x, 0, trim if x in (0, 7) else c, 0.3)
                self.cell(HAT, side, x, 1 if 1 < x < 6 else 0, trim, 0.4 - abs(x - 3.5) * 0.1)
                self.cell(HAT, side, x, 2, c, -0.6)
        if emblem:
            for x, y in ((14, 2), (15, 2), (16, 2), (17, 2), (14, 3), (17, 3), (15, 4), (16, 4)):
                self.small(80 + x - 8, 16 + y - 1, emblem)
        if feather:
            for x, y, d in ((6, 0, 0.6), (5, 0, 0.2), (4, 1, 0.8), (3, 1, 0.0), (2, 0, -0.4), (5, 1, -0.6)):
                self.cell(HAT, "left", x, y, feather, d)

    def straw(self, c, band):
        self.crown(c, 3, top=0.5)
        for side in SIDES:
            for x in range(8):
                self.cell(HAT, side, x, 0, c, 0.3 if x % 2 else -0.3)
                self.cell(HAT, side, x, 1, band, 0.2 + ACROSS[8][x] * 0.5)
                self.cell(HAT, side, x, 2, c, 0.7 if x % 2 else 0.1)
        for y in range(8):
            for x in range(8):
                if (x + y) % 2:
                    self.put(HAT["top"][0] + x, HAT["top"][1] + y, shade(c, -0.3))

    def beanie(self, c):
        self.crown(c, 3)
        for side in SIDES:
            for x in range(8):
                self.cell(HAT, side, x, 2, c, 0.7 if x % 2 else -0.3)

    def cap(self, c, band, peak):
        """A round cap with a peak."""
        self.crown(c, 2)
        self.band(HAT, 1, band, 0.1)
        for x in range(1, 7):
            self.cell(HAT, "front", x, 2, peak, 0.4 if x in (2, 3) else -0.2)

    def tophat(self, c, band):
        self.crown(c, 3)
        self.band(HAT, 1, band, 0.2)
        self.band(HAT, 2, c, 0.7)

    def toque(self, c):
        self.crown(c, 2, 0.3)
        for side in SIDES:
            for x in range(8):
                self.cell(HAT, side, x, 0, c, 0.5 if x % 3 else -0.7)
                self.cell(HAT, side, x, 1, c, -0.4)

    def widehat(self, c, band, flower=None):
        self.crown(c, 3, top=0.5)
        self.band(HAT, 1, band, 0.2)
        self.band(HAT, 2, c, 0.6)
        if flower:
            self.blossom(flower, "left", 1, 1)

    def ribbon(self, c, bow=1):
        """A band over the hair, a bow to one side."""
        x0, y0, _, _ = HAT["top"]
        for x in range(8):
            self.put(x0 + x, y0 + 5, shade(c, 0.5 - abs(x - 3.5) * 0.15))
        for side, x in (("right", 5), ("left", 2)):
            for y in range(3):
                self.cell(HAT, side, x, y, c, 0.2 - 0.3 * y)
        if bow:
            for x, y, d in ((1, 0, 0.6), (3, 0, 0.6), (2, 1, -0.8), (1, 1, -0.1), (3, 1, -0.1)):
                self.cell(HAT, "left", x, y, c, d)

    def blossom(self, c, side="left", x=1, y=1):
        for i, j, d in ((0, 0, 0.4), (1, 0, 0.9), (0, 1, -0.2), (1, 1, 0.3)):
            self.cell(HAT, side, x + i, y + j, c, d)
        x0, y0, _, _ = HAT[side]
        self.small((x0 + x) * 2 + 1, (y0 + y) * 2 + 1, GOLD)
        self.small((x0 + x) * 2 + 2, (y0 + y) * 2 + 2, GOLD)

    def tiara(self, c, gem):
        for x in range(1, 7):
            self.cell(HAT, "front", x, 1 if x in (3, 4) else 0, c, 0.6)
        self.small(80 + 7, 16 + 3, gem)
        self.small(80 + 8, 16 + 3, gem)

    def wear(self, outfit):
        """Put on {outfit}: "piece colour colour name=value; piece ..." in order."""
        for piece in outfit.split(";"):
            words = piece.split()
            if not words:
                continue
            given, named = [], {}
            for word in words[1:]:
                name, _, value = word.rpartition("=")
                value = rgb(value) if len(value) == 6 else int(value)
                if name:
                    named[name] = value
                else:
                    given.append(value)
            getattr(self, words[0])(*given, **named)


# What each look wears, in the order of its side's looks. A townsperson's is what they wear for their trade.
WEAR = {
    "pirate": [
        # the hands: a striped shirt and a sash; a waistcoat on a bare chest; a tied shirt, short trousers and tall boots; a bustier under a short jacket
        "trousers 3a3a48 loose=6; shirt f4ecdc neck=2 sleeves=5 stripes=2c5a9c open=5; sash c83440; boots 5a3826 frm=8 cuff=7a5034; bandana c8323c dots=f8ece0",
        "trousers a48a60 loose=7; vest 6c4028 c89848 gap=2; bands 4a2c1e; belt 3c2418 e0b44c; tattoo 2a3a5a; boots 3a261c frm=8; bandana 3f7c4c",
        "shorts 2c2834 to=2; tied fbf4ea c83440; belt 7a4826 e8b84c; necklace e8b84c c83440; stockings 2c2430 frm=5 garter=c83440; boots 6e3c24 frm=7 cuff=a4683c lace=e8c878; bandana b8283c",
        "shorts 6c5a48 to=3; bustier 3468a8 f4ecdc to=7 lace=f4ecdc; vest 5c3826 d8a04c gap=2 to=7; belt 4a2c1e e8b84c; bands e0a03c; boots 4a3024 frm=6 cuff=7c5438; bandana 2f64b0 dots=f4f0e8",
        # an officer: a long green coat over an open shirt
        "trousers 26262e; shirt f4eee2 neck=3 sleeves=10 open=7; belt 5c3420 e8b84c; necklace e8b84c; coat 24503f d8ac4c tails=8 lapel=3a6c58 buttons=f0cc6c; boots 2a1e1a frm=5 cuff=4c3428",
        # an officer: a violet coat laid over the shoulders of a laced bustier
        "trousers 2a2230; bustier f8f0e8 d8ac4c to=11 lace=7a3a7c; belt 3a2430 e8b84c row=10; coat 5a2a62 e0b450 tails=8 gap=3 cape=7 lapel=7c4488 epaulettes=e8b84c; necklace e8b84c b48af0; gloves 2a2230 frm=8 trim=e0b450; boots 241a22 frm=4 cuff=5a2a62 lace=e0b450",
        # the captains
        "trousers 22202a; shirt f0e8dc neck=3 sleeves=10 open=6; sash 2a2226 tail=0; belt 2a2226 f0c85c; coat a81e2a f0c45c tails=10 lapel=2a2226 epaulettes=f0c45c buttons=ffe08c cuffs=2a2226; boots 1c181c frm=5 cuff=3a3238; tricorn 221e26 e8bc54 emblem=f8f4ec",
        "stockings 241c26 frm=3 garter=c82c40; skirt 1e1a22 c82c40 to=4 pleats=1; bustier c82c40 f0c45c to=10 lace=f0c45c; belt 1e1a22 f0c45c; coat 221e28 f0c45c tails=10 gap=3 cape=8 lapel=c82c40 epaulettes=f0c45c; necklace e8b84c f0c45c; gloves 1e1a22 frm=7 trim=f0c45c; boots 1a161c frm=5 cuff=c82c40 lace=f0c45c; tricorn 221e28 f0c45c emblem=f8f4ec feather=e0344c",
        # more hands
        "trousers 6c4c34 loose=6; belt b89a64 e0c890; bands 3a3040; tattoo 3a2a4a; necklace c8a060 f4ecdc; boots 2e2018 frm=8 cuff=54392a; bandana 26222a dots=e4dccc",
        "trousers 201e28; blouse f6ead4 sleeves=7; corset 5c2a78 e0b450 lace=f6ead4; sash c83440 row=10; necklace e0b450 4cd0c8; boots 34201a frm=5 cuff=6c402a lace=e0b450; bandana 6a3488",
        "trousers 302c34; shirt 9c2430 neck=3 sleeves=10 open=5; belt 2c1c14 d8a848; coat 744628 3e2618 tails=8 lapel=4a2e1c buttons=d8a848; boots 201612 frm=5 cuff=4a2e1c",
        "trousers e8e0d0; bustier 1f6468 e4e8f0 to=11 lace=e4e8f0; belt 221c22 e4e8f0; coat 1c5054 e4e8f0 tails=8 gap=3 lapel=2f7c80 buttons=f4f8ff cuffs=2f7c80; necklace e8b84c f4c050; boots 201a1e frm=4 cuff=1c5054 lace=e4e8f0",
    ],
    "civilian": [
        # the fishers
        "trousers 7c7c84 loose=6; shirt 4c78ac neck=2 sleeves=5 open=4; vest ecb830 a87c1c gap=2; boots 2c4438 frm=7 cuff=48685a; straw e8cc84 a83428",
        "shorts 4a78b0 to=3; bustier fbf4ea d84a3c to=6; overalls 3e6ea8 f0c85c; sleeves fbf4ea 4 frm=2 stripes=d84a3c; boots 2c4438 frm=6 cuff=ecb830; bandana ecb830 dots=fff4d0",
        # the merchants
        "trousers b49c74; shirt f6eedc neck=2 sleeves=10; vest 2e6444 d8ac4c gap=1 to=10; belt 40281a e0b450; coat 84583a 4c321e tails=7 lapel=5e3c26 buttons=e0b450; tie b83440; boots 4c301e frm=8",
        "skirt 7a2038 e0b450 to=9 slit=3; blouse fbf2e4 sleeves=9; corset 4a1a2c e0b450 lace=f4d88c; necklace e0b450 c83440; gloves 4a1a2c frm=9 trim=e0b450; boots 34181e frm=6 lace=e0b450",
        # the sailors
        "trousers f0ece0 loose=8; shirt f4f4f4 neck=2 sleeves=4 stripes=28427c; sash 28427c tail=3; scarf d03840; bands 28427c; boots 40302a frm=10",
        "skirt 28427c f4f4f4 to=3 pleats=1; shirt f6f6f4 neck=3 sleeves=3 to=7 collar=28427c cuffs=28427c; scarf d03840; stockings f4f4f4 frm=6 garter=28427c; boots 5c3826 frm=9; ribbon d03840",
        # the shipwright
        "trousers 6c4c36; shirt a4a098 neck=2 sleeves=0; apron 885830 legs=5 bib=2; belt 40281a c8c8cc; gloves 5c3c28 frm=9; tattoo 2a3040; boots 30221a frm=8 cuff=54392a; beanie 48607c",
        # the innkeeper
        "skirt 9c2c34 f0dcb0 to=8; blouse fdf6ea sleeves=6; corset 2e6444 e8cc8c lace=fdf6ea; apron fbf4ea frm=9 legs=6; necklace e8b84c e8b84c; boots 3a2218 frm=9 lace=e8cc8c",
        # the farmers
        "trousers 40669c; shirt c44434 neck=2 sleeves=5 stripes=8c2820 open=3; overalls 40669c e4e4e4; boots 644028 frm=8 cuff=84583a; straw ecd08c 2e5234",
        "skirt f0c850 fdf6ea to=5 dots=fff0c0; dress f0c850 fdf6ea; straps fdf6ea; apron fdf6ea frm=9 legs=4; sandals 8c5a34; straw ecd08c d04438; blossom f07890 y=0",
        # the dockhand
        "trousers 60646c loose=6; bandana b42c34; braces 643c24; belt 40281a a4a4a8; bands e4dccc; tattoo 241c24; boots 30221a frm=8",
        # the doctor
        "stockings 34303c frm=4; skirt 3c4458 d8a4b8 to=4; knit d87c94 sleeves=10 neck=2; coat fbfaf6 d0d0d0 tails=9 gap=2 sleeves=10 lapel=ffffff; necklace a4b4c4 c8d4e4; heels 34303c",
        # the cooks
        "trousers 3c3c46; shirt fbf8f2 neck=1 sleeves=6 cuffs=2a5a8c; scarf 2a5a8c; apron fdfaf4 legs=6 bib=3; boots 26222a frm=9; toque ffffff",
        "skirt d85a48 fdf6ea to=5 pleats=1; shirt fdfaf4 neck=3 sleeves=3 puff=2 collar=d85a48; apron fdfaf4 legs=4 bib=3; stockings fdfaf4 frm=6; heels 6c3828; ribbon d85a48",
        # the nobles
        "trousers f0e8dc; shirt fbf6ee neck=2 sleeves=11; vest 4c2c70 f0c45c gap=1 to=10; coat 34205c f0c45c tails=9 lapel=5c3c8c buttons=ffe08c epaulettes=f0c45c cuffs=5c3c8c; tie fbf6ee; boots 1e1a22 frm=6; tophat 241c34 f0c45c",
        "skirt 2c4c98 f0c45c to=11 slit=4; bustier 3a62b8 f0c45c to=11 lace=f8ecc8; necklace f0c45c 5cb8f4; gloves f8f4ec frm=4 trim=f0c45c; heels f0c45c; tiara f0c45c 5cb8f4",
        # the mayors
        "trousers 34343e; shirt fbf6ee neck=1 sleeves=11; vest 8c2430 e8b84c gap=1 to=10; coat 262832 e8b84c tails=8 lapel=3c4050 buttons=e8b84c; necklace f0c45c f0c45c; boots 1c181c frm=9; tophat 262832 8c2430",
        "skirt 6c4c94 e8d8f4 to=10 slit=5; dress 6c4c94 e8d8f4; vest 48306c f0c45c gap=2 to=8; necklace f0c45c b48af0; gloves f4ecf8 frm=8; heels 48306c; widehat 48306c f0c45c flower=f4a8d0",
        # the traveling merchants
        "trousers 6c5a48 loose=5; robe c8884c 7c3c28 sleeves=7 deep=6; sash 2c6468; necklace e8d8b4 2c6468; bands 4c3020; boots 4c3020 frm=7 cuff=84583a; widehat 8c6438 2c6468",
        "shorts 5c4838 to=3; bustier f4e4c4 2c7478 to=8; vest 2c7478 e8b84c gap=2 to=9; belt 5c3824 e8b84c; scarf d86c3c; gloves 5c3824 frm=8; stockings 403038 frm=5; boots 5c3824 frm=6 cuff=8c5c3c lace=e8c878; widehat 8c6438 d86c3c",
        # those with no trade: see OWN
    ] + [None] * 12 + [
        # the Devil Fruit Dealers
        "trousers 241e2c; shirt 3c1c4c neck=3 sleeves=10 open=5; coat 1e1828 b05cd8 tails=11 lapel=3c1c4c buttons=d890f8 cuffs=3c1c4c; necklace e8b84c d04cf0; gloves 141018 frm=9; boots 141018 frm=6; widehat 1e1828 b05cd8",
        "trousers 2c241c; vest 1c4038 e8b84c gap=1 to=10; coat 142c28 e8b84c tails=11 gap=2 cape=9 lapel=1c4038; necklace e8b84c 4cf0a8; bands e8b84c; boots 1c1814 frm=6 cuff=1c4038; tophat 142c28 e8b84c",
    ],
}

# What they go about in with no trade, or off work: a man's, a woman's.
OWN = {
    False: [
        "trousers 34405c; shirt f8f0e2 neck=3 sleeves=5 open=8; sash c03844; necklace e8b84c f4ecdc; boots 3c261c frm=8 cuff=5c3c2a",
        "trousers 3c3a42; vest 2f6480 e0ac4c gap=2 to=10; belt 40281a e0ac4c; bands 5c3824; tattoo 243850; boots 30221a frm=7 cuff=4c3426",
        "trousers 2a3c68 loose=7; robe 2f5490 f0e8d4 sleeves=7 deep=8; sash c84440 tail=5; sandals 6c4c30",
        "trousers 34343e; shirt f4ece0 neck=3 sleeves=10 open=6; belt 2a1e1a e8b84c; coat 84283a e8b84c tails=9 lapel=5c1c2c buttons=f0cc6c; boots 241c1a frm=6 cuff=4c2c2a",
        "trousers 4c5c74; shirt e0d4b8 neck=3 sleeves=5; braces 6c4028; belt 6c4028 e0b450; boots 3a281c frm=8 cuff=5c402c",
        "trousers 6c5c44; shirt 2c2e3c neck=3 sleeves=5 open=8; sash e0ac4c; necklace c8ccd8; boots 2c1e18 frm=7 cuff=4c3426",
        "trousers 2e3a4c; vest 7c3040 d8ac4c gap=2 to=10; belt 2c1e18 d8ac4c; bands 2c1e18; necklace d8ac4c 7ad0c0; boots 2c1e18 frm=7",
        "trousers 2f5444 loose=7; robe 44785e f4ecd8 sleeves=7 deep=7; sash d8903c tail=5; sandals 60462e",
        "trousers 4c4238; shirt f0e8d8 neck=3 sleeves=10 open=5; belt 241c18 d8ac4c; coat 2c5450 d8ac4c tails=9 lapel=1e3c3a buttons=f0cc6c; boots 241c18 frm=6 cuff=40342a",
        "trousers 5c4c3e; shirt 4478a0 neck=2 sleeves=4; braces 4c3426; belt 4c3426 c8ccd4; bands 4c3426; boots 30221a frm=8 cuff=4c3426",
    ],
    True: [
        # a blouse off the shoulders, a laced bodice, a skirt open at one side
        "stockings f4e8dc frm=6; skirt 9c3c54 f0c878 to=6 slit=2; blouse fdf6ea sleeves=7; corset 642840 f0c45c lace=fdf6ea; necklace e8b84c f0c45c; boots 40281c frm=7 cuff=6c4430 lace=f0c878; blossom f8a0b8",
        # a summer dress with bare shoulders
        "skirt 4498c4 fdf6ea to=5 dots=fdf6ea; dress 4498c4 fdf6ea; straps fdf6ea; girdle fdf6ea; necklace f0c45c; sandals a87040; blossom fdf6ea",
        # a short red jacket over a halter, short trousers, tall boots
        "shorts 30364a to=2; halter fbf4ea f0c45c; coat b43c40 f0c45c tails=0 gap=3 sleeves=9 lapel=d86058; belt 40281c f0c45c; stockings 2c2832 frm=4; boots 40281c frm=6 cuff=6c4430 lace=f0c878",
        # a wrapped dress with a wide sash, open over one leg
        "skirt 8450a8 f8dcf4 to=9 slit=2; robe 8450a8 f8dcf4 sleeves=6 deep=4; sash f0bc4c tail=0 row=8; heels 583470; blossom f8b0dc",
        # a knit off the shoulders, a short pleated skirt, stockings
        "stockings 34303e frm=3; skirt 4c6494 e07888 to=3 pleats=1; knit f4e0d4 sleeves=11 frm=2; necklace e8b84c e07888; boots 40281f frm=8 cuff=6c4a3a; ribbon e07888",
        # red, laced, short
        "skirt dc4c54 fff0dc to=4 pleats=1; bustier dc4c54 fff0dc to=11 lace=fff0dc; straps fff0dc; necklace f0c45c fff0dc; gloves fff0dc frm=9; heels a8303c",
        # blue silk, high on one side
        "skirt 2c5c7c e0bc64 to=10 slit=2; bustier 3c7ca0 e0bc64 to=11; necklace e8b84c e0bc64; bands e0bc64 frm=8 to=9; heels e0bc64; blossom 9ae0f8",
        # a tied shirt, short trousers, a belt with a sash
        "shorts 5c4438 to=2; tied 38908c f8e8c8; belt 40281c f0c45c; sash f0c45c tail=5 row=10; necklace f0c45c 7cf0e0; bands f0c45c frm=9 to=10; boots 40281c frm=7 cuff=6c4430",
        # crimson and cream
        "skirt d0485c ffe8d8 to=6 slit=2; robe d0485c ffe8d8 sleeves=5 deep=5; corset 7c2034 f8c860 frm=7 to=10; stockings 34202a frm=7; heels 7c2034; blossom ffd8c8",
        # a green knit, a cream skirt
        "skirt f0e4cc e0a050 to=5; knit 5c8c70 sleeves=8 neck=3; belt 5c3c28 e8b84c; necklace e8b84c; boots 5c3c28 frm=6 cuff=84603f lace=f0e4cc; ribbon e0a050",
    ],
}


def marine(s):
    """The uniform under the Marine outfit (cap, shirt, trousers, boots are the armor): a white shirt with short sleeves, navy trousers, black
    boots. Nothing on the outer layer but the head's (the outfit is drawn just outside the body)."""
    navy = rgb("2c4a90")
    s.trousers(rgb("2c4078"), to=9)
    s.shirt(rgb("f6f7f8"), neck=3 if s.female else 2, sleeves=4, collar=navy, cuffs=navy)
    s.belt(rgb("26242a"), rgb("d8dce4"))
    s.boots(rgb("222026"), frm=8)


def build(side, look, own=False):
    """A look's skin and its shut eyes; {own}: in everyday clothes, not dressed for a trade. A woman's head and hair are one of the girls'."""
    female = (CIV_LOOKS if side == "civilian" else LOOKS)[look][1] == 1
    girl, dye = girls.of(side, look) if female else (None, None)
    if girl and dye is None:
        return girl.img.copy(), girl.shut()
    s = Dresser(*((girl.tone, dye) if girl else adult_heads.colours(side, look)), female)
    s.figure()
    shut = girl.shut() if girl else adult_heads.paint(s, side, look)
    if side == "marine":
        marine(s)
    elif own:
        s.wear(OWN[female][look // 2 if look < 20 else (look - 20) % 6 if look < 32 else look - 26])
    else:
        s.wear(WEAR[side][look])
    if not girl:
        if side != "marine":  # (a Marine's coat goes over the skin: nothing on its outer layer)
            adult_heads.locks(s, side, look, JACKET)
        return s.sheet(K), shut
    sheet = s.sheet(K)
    hat = Image.new("RGBA", sheet.size, (0, 0, 0, 0))
    for region in (HEAD, HAT):
        for x0, y0, x1, y1 in region.values():
            box = (x0 * K, y0 * K, x1 * K, y1 * K)
            hat.paste(sheet.crop(box), box[:2])
    girl.head(sheet, dye)
    if side != "marine":
        over = Image.new("RGBA", sheet.size, (0, 0, 0, 0))
        girl.hair(over, dye)
        box = tuple(v * K for v in JACKET["front"])
        front = over.crop(box)
        sheet.paste(front, box[:2], front)
        girls.mane(sheet, girl, dye, look)
    sheet.alpha_composite(hat)
    return sheet, shut


def main():
    out = sys.argv[1] if len(sys.argv) > 1 else OUT
    os.makedirs(out, exist_ok=True)
    for side in ("pirate", "marine", "civilian"):
        for look in range(len(CIV_LOOKS if side == "civilian" else LOOKS)):
            plain = side == "civilian" and CIV_LOOKS[look][0] == PLAIN
            skin, shut = build(side, look, own=plain)
            skin.save(os.path.join(out, f"{side}_{look}.png"), optimize=True)
            if side == "civilian" and not plain:
                # off work: married, or with no trade any more
                build(side, look, own=True)[0].save(os.path.join(out, f"{side}_{look}_own.png"), optimize=True)
            shut.save(os.path.join(out, f"{side}_{look}_closed.png"), optimize=True)


if __name__ == "__main__":
    main()
