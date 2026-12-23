#!/usr/bin/env python3
# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""The people's skins: pirates, marines and townspeople.

Each skin is a 128 px Alex (slim-armed) player skin: the head and hair are a HexGhoul villager's (art/npc/human_NN.png, see
art/npc/SOURCES.txt), the clothes are painted here, shaded cloth with folds, seams, belts and boots; the bare forearms and hands take the
face's own skin tone. Beside each skin, <side>_<look>_closed.png: the same face's shut eyes (HexGhoul's hand-boxed overlay of it), laid
over the skin when it blinks.

Pirates: bandanas and headscarves, striped shirts, open vests, sashes, baggy trousers, boots; their officers long coats; their captains a
red or black captain's coat with gold, a tricorn with the skull. Marines: they wear the Marine outfit (armor) over the skin, so
theirs is the uniform under it (white shirt, navy trousers, black boots) with nothing in the skin's outer layer where the outfit goes:
vanilla's outer layer stands 0.25 px off the body, outside the outfit's tight shirt, and would show through it.

Writes src/main/resources/assets/hexhaki/textures/piece/npc/<side>_<n>.png and <side>_<n>_closed.png, the looks in SeaRules.LOOKS order
(rank, female): two men and two women grunts, an officer man and woman, a captain man and woman.
Usage: python3 tools/npc_skins.py
"""
import colorsys
import os
import random
import sys

from PIL import Image

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from blink_lines import lash  # noqa: E402

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
OUT = os.path.join(ROOT, "src/main/resources/assets/hexhaki/textures/piece/npc")
ART = os.path.join(ROOT, "art/npc")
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

# the looks (SeaRules.LOOKS): rank, female; and each one's head
# (the last four of each side: a man and a woman grunt, a man and a woman officer); a face used twice has its hair turned to another
# colour (head, degrees of hue)
LOOKS = [(0, 0), (0, 0), (0, 1), (0, 1), (1, 0), (1, 1), (2, 0), (2, 1), (0, 0), (0, 1), (1, 0), (1, 1)]
HEADS = {
    "pirate": ["human_19", "human_22", "human_15", "human_03", "human_23", "human_14", "human_08", "human_02", "human_07", "human_01",
               "human_18", "human_04"],
    "marine": ["human_05", "human_25", "human_16", "human_13", "human_06", "human_10", "human_20", "human_12", "human_09", "human_11",
               "human_21", ("human_03", 140)],
    # the civilians (CivilianRules.LOOKS: trade, female): fisher m f, merchant m f, sailor m f, shipwright m, innkeeper f, farmer m f,
    # dockhand m, doctor f
    "civilian": ["human_17", ("human_02", 60), "human_24", ("human_13", 200), ("human_19", 160), ("human_15", 250), ("human_22", 100),
                 ("human_10", 300), ("human_05", 40), ("human_16", 30), ("human_25", 280), ("human_12", 190),
                 # 5.4.7: the cooks, a man and a woman
                 "human_23", ("human_14", 330),
                 # a town's nobles and mayors, a man and a woman each
                 ("human_18", 20), ("human_04", 0), ("human_08", 30), ("human_10", 0),
                 # the traveling merchants, a man and a woman
                 "human_06", "human_11",
                 # the plain townsfolk, six men and six women, in clothes of their own
                 "human_05", "human_08", "human_09", "human_19", "human_20", "human_22",
                 "human_01", "human_02", "human_03", "human_13", "human_15", "human_16",
                 # the Devil Fruit Dealers, two men
                 "human_21", "human_25"],
}
CIV_LOOKS = [(0, 0), (0, 1), (1, 0), (1, 1), (2, 0), (2, 1), (3, 0), (4, 1), (5, 0), (5, 1), (6, 0), (7, 1), (8, 0), (8, 1),
             (9, 0), (9, 1), (10, 0), (10, 1), (11, 0), (11, 1)] + [(12, 0)] * 6 + [(12, 1)] * 6 + [(13, 0)] * 2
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


def resample(img, size):
    """A HexGhoul head (64 to 1024 px skins) at our size: box-filtered down, or kept crisp up."""
    if img.width == size:
        return img
    if img.width < size:
        return img.resize((size, size), Image.NEAREST)
    return img.resize((size, size), Image.BOX)


def skin_tone(head):
    """The face's own skin: the commonest colour of its cheeks and chin (the lower face, under the eyes, away from the hair)."""
    k = head.width // 64
    counts = {}
    for y in range(int(14.5 * k), 16 * k):
        for x in range(9 * k, 15 * k):
            r, g, b, a = head.getpixel((x, y))
            if a < 250:
                continue
            h, l, s = colorsys.rgb_to_hls(r / 255, g / 255, b / 255)
            if not (0.02 <= h <= 0.12 and 0.35 <= l <= 0.92 and s > 0.12):
                continue  # not skin (a mouth line, a shadow, hair)
            key = (r // 6 * 6, g // 6 * 6, b // 6 * 6)
            counts[key] = counts.get(key, 0) + 1
    if not counts:
        return (230, 190, 160)
    return max(counts, key=counts.get)


# --- the clothes -------------------------------------------------------------------------------------------------------------------

def bare_arm(s, arm, tone, rows):
    """Skin on an arm's rows (a forearm under a short or rolled sleeve), the hand a touch darker at its end."""
    for side in SIDES:
        s.cloth(arm[side], tone, rows=rows, top=1.04, bottom=0.94, noise=0.015)
    s.cloth(arm["bottom"], mul(tone, 0.9), noise=0.015)


def sleeve(s, arm, c, rows, cuff=None, rolled=False, stripes=None):
    for side in SIDES:
        s.cloth(arm[side], c, rows=rows)
        if stripes:
            stripe_rows(s, arm[side], stripes, rows)
        s.folds(arm[side], c, 1, rows=rows, length=(2, 4))
        if cuff is not None:
            s.hline(arm[side], rows[1] - 1, cuff, thick=K)
        if rolled:
            s.hline(arm[side], rows[1] - 1, mul(c, 1.08), thick=K)
            s.hline(arm[side], rows[1] - 1, mul(c, 0.75), thick=1)
    s.cloth(arm["top"], mul(c, 1.05))


def stripe_rows(s, rect, stripes, rows):
    """Horizontal stripes (a sailor's): every other band in the second colour."""
    c2, every = stripes
    x0, y0, x1, y1 = rect
    for y in range(int((y0 + rows[0]) * K), int((y0 + rows[1]) * K)):
        if (y // every) % 2 == 1:
            for x in range(x0 * K, x1 * K):
                r, g, b, a = s.get(x, y)
                lum = (r + g + b) / (3 * 255)
                s.put(x, y, mul(c2, 0.7 + 0.5 * lum))


def trousers(s, leg, c, boots, boot_from, cuffs=False):
    for side in SIDES:
        s.cloth(leg[side], c, rows=(0, boot_from), top=1.0, bottom=0.88)
        s.folds(leg[side], c, 2, rows=(0, boot_from), length=(3, 6))
    s.cloth(leg["top"], mul(c, 0.95))
    boot(s, leg, boots, boot_from, cuffs)


def boot(s, leg, c, frm, cuff=False):
    for side in SIDES:
        s.cloth(leg[side], c, rows=(frm, 12), top=1.1, bottom=0.82, noise=0.025)
        s.hline(leg[side], 11.5, mul(c, 0.45), thick=K // 2 + 1)  # the sole
        if cuff:
            s.hline(leg[side], frm, mul(c, 1.25), thick=K)
            s.hline(leg[side], frm + 1, mul(c, 0.7), thick=1)
        if side == "front":
            s.hline(leg[side], frm + (12 - frm) * 0.55, mul(c, 1.35), thick=1)  # a lit toe crease
    s.cloth(leg["bottom"], mul(c, 0.45))


def torso_shirt(s, c, stripes=None, collar=None, open_neck=None, tone=None):
    for side in SIDES:
        s.cloth(BODY[side], c, top=1.05, bottom=0.92)
        if stripes:
            stripe_rows(s, BODY[side], stripes, (0, 12))
        s.folds(BODY[side], c, 2 if side in ("front", "back") else 1, rows=(4, 12))
    s.cloth(BODY["top"], mul(c, 1.05))
    s.cloth(BODY["bottom"], mul(c, 0.85))
    if open_neck and tone:
        # a V of bare chest at the collar
        x0, y0, _, _ = BODY["front"]
        for i in range(open_neck * K):
            for x in range(int((x0 + 4) * K - (open_neck * K - i) // 2), int((x0 + 4) * K + (open_neck * K - i) // 2)):
                s.put(x, y0 * K + i, mul(tone, 0.96))
    if collar:
        s.hline(BODY["front"], 0, collar, thick=K)
        s.hline(BODY["back"], 0, collar, thick=K)


def vest(s, c, gap=2, trim=None):
    """An open vest: down both sides of the front, the whole back and sides."""
    x0, y0, x1, y1 = BODY["front"]
    for side in ("right", "left", "back"):
        s.cloth(BODY[side], c, rows=(0, 10), top=1.08, bottom=0.86)
        s.folds(BODY[side], c, 1, rows=(0, 10))
    left = (x0, y0, x0 + 4 - gap // 2, y1)
    right = (x0 + 4 + (gap + 1) // 2, y0, x1, y1)
    for half in (left, right):
        s.cloth(half, c, rows=(0, 10), top=1.08, bottom=0.86)
    if trim:
        s.vline(BODY["front"], 4 - gap // 2 - 0.5, trim, rows=(0, 10), thick=1)
        s.vline(BODY["front"], 4 + (gap + 1) // 2, trim, rows=(0, 10), thick=1)


def sash(s, c, knot=True):
    for side in SIDES:
        s.cloth(BODY[side], c, rows=(9, 11.5), top=1.15, bottom=0.8, noise=0.02)
        s.hline(BODY[side], 10, mul(c, 0.75), thick=1)
    if knot:
        x0, y0, _, _ = BODY["front"]
        for j in range(3 * K):
            for i in range(K + (j // 2)):
                s.put((x0 + 6) * K + i, (y0 + 10) * K + j, mul(c, 0.9 - 0.05 * (j % 2)))


def belt(s, c, buckle):
    for side in SIDES:
        s.cloth(BODY[side], c, rows=(10, 11.5), top=1.1, bottom=0.85, noise=0.015)
    x0, y0, _, _ = BODY["front"]
    for j in range(int(1.5 * K)):
        for i in range(2 * K):
            edge = i in (0, 2 * K - 1) or j in (0, int(1.5 * K) - 1)
            s.put((x0 + 3) * K + i, (y0 + 10) * K + j, buckle if edge else mul(c, 0.7))


def coat(s, c, trim, tails=6, gold=None, buttons=None):
    """A long coat open down the front: on the torso's outer layer, the sleeves' outer layer, and on the legs' outer layer as tails."""
    x0, y0, x1, y1 = JACKET["front"]
    for side in ("right", "left", "back"):
        s.cloth(JACKET[side], c, top=1.06, bottom=0.88)
        s.folds(JACKET[side], c, 2)
    for half in ((x0, y0, x0 + 3, y1), (x0 + 5, y0, x1, y1)):
        s.cloth(half, c, top=1.06, bottom=0.88)
    s.vline(JACKET["front"], 3, trim, thick=K // 2 + 1)
    s.vline(JACKET["front"], 5 - 0.5, trim, thick=K // 2 + 1)
    s.cloth(JACKET["top"], mul(c, 1.05))
    if buttons:
        for row in (2, 5, 8):
            s.dot(x0 + 2.5, y0 + row, buttons)
            s.dot(x0 + 5.5, y0 + row, buttons)
    if gold:
        # epaulettes: the coat's shoulders on the sleeves' tops, a fringe down their outsides
        for arm, side in ((R_SLEEVE, "right"), (L_SLEEVE, "left")):
            s.cloth(arm["top"], gold, top=1.2, bottom=0.9)
            s.cloth(arm[side], gold, rows=(0, 1.5), top=1.25, bottom=0.8)
            x0a, y0a, x1a, _ = arm[side]
            for x in range(x0a * K, x1a * K, 2):
                s.put(x, int((y0a + 1.5) * K), mul(gold, 0.7))
    # the tails on the legs' outer layer: the outsides and back of each leg, open between them in front
    for pants, outside in ((R_PANTS, "right"), (L_PANTS, "left")):
        for side in (outside, "back"):
            s.cloth(pants[side], c, rows=(0, tails), top=0.95, bottom=0.82)
            s.folds(pants[side], c, 1, rows=(0, tails))
            s.hline(pants[side], tails - 0.5, trim, thick=K // 2 + 1)
        fx0, fy0, fx1, fy1 = pants["front"]
        third = (fx0, fy0, fx0 + 2, fy1) if outside == "right" else (fx1 - 2, fy0, fx1, fy1)
        s.cloth(third, c, rows=(0, tails), top=0.95, bottom=0.82)
        s.hline(third, tails - 0.5, trim, thick=K // 2 + 1)


def coat_sleeves(s, c, cuff):
    for arm in (R_SLEEVE, L_SLEEVE):
        for side in SIDES:
            s.cloth(arm[side], c, rows=(0, 10))
            s.folds(arm[side], c, 1, rows=(1, 9))
            s.hline(arm[side], 8.5, cuff, thick=int(1.5 * K))
        s.cloth(arm["top"], mul(c, 1.05))


def bandana(s, c, dots=None, knot_tails=True):
    """A scarf tied over the top of the head: on the hat layer's top and the upper rows of its sides, knotted at the back."""
    s.cloth(HAT["top"], c, top=1.12, bottom=0.92)
    for side in SIDES:
        s.clear((HAT[side][0], HAT[side][1], HAT[side][2], HAT[side][1] + 3))
        s.cloth(HAT[side], c, rows=(0, 2.5), top=1.1, bottom=0.82)
        s.hline(HAT[side], 2.5, mul(c, 0.6), thick=1)
    if dots:
        x0, y0, x1, y1 = HAT["top"]
        for j in range(y0 * K + 1, y1 * K - 1, 4):
            for i in range(x0 * K + 1 + (j // 4 % 2) * 2, x1 * K - 1, 4):
                s.put(i, j, dots)
        for side in SIDES:
            x0, y0, x1, _ = HAT[side]
            for i in range(x0 * K + 2, x1 * K - 1, 4):
                s.put(i, y0 * K + 2, dots)
    if knot_tails:
        x0, y0, _, _ = HAT["back"]
        for j in range(5 * K):
            for i in range(-(j // 3), K + (j // 3)):
                s.put((x0 + 4) * K + i - 1, (y0 + 2) * K + j, mul(c, 0.95 - 0.05 * (j % 3 == 0)))


def tricorn(s, c, trim, emblem=None, feather=None):
    """A captain's tricorn on the hat layer: the crown over the top, the brim turned up round the sides with a gold edge."""
    s.cloth(HAT["top"], c, top=1.15, bottom=0.9)
    for side in SIDES:
        s.clear((HAT[side][0], HAT[side][1], HAT[side][2], HAT[side][1] + 4))
        s.cloth(HAT[side], c, rows=(0, 3.5), top=1.15, bottom=0.8)
        s.hline(HAT[side], 3.5, trim, thick=K // 2 + 1)
        s.hline(HAT[side], 0, mul(c, 1.3), thick=1)
    if emblem:
        # the skull and crossbones on the front
        x0, y0, _, _ = HAT["front"]
        cx, cy = (x0 + 4) * K, (y0 + 1.6) * K
        skull = ["  ###  ", " ##### ", " #.#.# ", "  ###  ", "#  #  #", " #   # "]
        for j, row in enumerate(skull):
            for i, ch in enumerate(row):
                if ch == "#":
                    s.put(int(cx - 3 + i), int(cy - 3 + j), emblem)
                elif ch == ".":
                    s.put(int(cx - 3 + i), int(cy - 3 + j), mul(c, 0.6))
    if feather:
        x0, y0, _, _ = HAT["left"]
        for j in range(6):
            s.put(x0 * K + 10 - j, y0 * K + j, mul(feather, 1.1 - j * 0.06))
            s.put(x0 * K + 11 - j, y0 * K + j, mul(feather, 0.85))


# --- the outfits ----------------------------------------------------------------------------------------------------------------------

def pirate(s, look, tone):
    rank, female = LOOKS[look]
    if look == 0:
        # a sailor's stripes, sleeves rolled, black trousers, a red sash, a red spotted bandana
        torso_shirt(s, rgb("f2ece0"), stripes=(rgb("1f3f8a"), 3))
        for arm in (R_ARM, L_ARM):
            sleeve(s, arm, rgb("f2ece0"), (0, 6), rolled=True, stripes=(rgb("1f3f8a"), 3))
            bare_arm(s, arm, tone, (6, 12))
        sash(s, rgb("b8262b"))
        for leg in (R_LEG, L_LEG):
            trousers(s, leg, rgb("2b2a30"), rgb("5a3a22"), 8)
        bandana(s, rgb("c0282f"), dots=rgb("f0e6dc"))
    elif look == 1:
        # an open leather vest over a loose shirt, brown belt, sand trousers, a green headscarf
        torso_shirt(s, rgb("e6dcc4"), open_neck=4, tone=tone)
        vest(s, rgb("6b4426"), gap=3, trim=rgb("3c2615"))
        for arm in (R_ARM, L_ARM):
            sleeve(s, arm, rgb("e6dcc4"), (0, 7), rolled=True)
            bare_arm(s, arm, tone, (7, 12))
        belt(s, rgb("3a2416"), rgb("c9a646"))
        for leg in (R_LEG, L_LEG):
            trousers(s, leg, rgb("a08a62"), rgb("2e2018"), 7, cuffs=True)
        bandana(s, rgb("3f7a3a"), knot_tails=True)
    elif look == 2:
        # a white blouse, a laced black bodice, deep red trousers, tall boots, a red headscarf
        torso_shirt(s, rgb("f4efe6"), open_neck=3, tone=tone)
        vest(s, rgb("1e1b22"), gap=1, trim=rgb("8a6a3a"))
        x0, y0, _, _ = BODY["front"]
        for row in (3, 5, 7):
            s.dot(x0 + 3.5, y0 + row, rgb("d6c08a"))
            s.dot(x0 + 4.5, y0 + row, rgb("d6c08a"))
        for arm in (R_ARM, L_ARM):
            sleeve(s, arm, rgb("f4efe6"), (0, 9), cuff=rgb("d8d0c4"))
            bare_arm(s, arm, tone, (9, 12))
        for leg in (R_LEG, L_LEG):
            trousers(s, leg, rgb("7a1f26"), rgb("231c1c"), 5, cuffs=True)
        bandana(s, rgb("a3252c"), knot_tails=True)
    elif look == 3:
        # blue and white stripes, a short brown vest, rolled sleeves, grey trousers, a blue bandana
        torso_shirt(s, rgb("eef0f4"), stripes=(rgb("2a5aa8"), 2))
        vest(s, rgb("7a5232"), gap=3)
        for arm in (R_ARM, L_ARM):
            sleeve(s, arm, rgb("eef0f4"), (0, 5), rolled=True, stripes=(rgb("2a5aa8"), 2))
            bare_arm(s, arm, tone, (5, 12))
        sash(s, rgb("d18f2a"))
        for leg in (R_LEG, L_LEG):
            trousers(s, leg, rgb("4a4d55"), rgb("4a3020"), 7)
        bandana(s, rgb("2b5fb0"), dots=rgb("eef0f4"))
    elif look == 4:
        # the officer: a long dark green coat open over a white shirt, a brown sword belt, black trousers, tall boots
        torso_shirt(s, rgb("f1ece2"))
        belt(s, rgb("4a2c18"), rgb("caa548"))
        for arm in (R_ARM, L_ARM):
            sleeve(s, arm, rgb("f1ece2"), (0, 10))
            bare_arm(s, arm, tone, (10, 12))
        coat(s, rgb("24453a"), rgb("b8963e"), tails=7, buttons=rgb("d2b25a"))
        coat_sleeves(s, rgb("24453a"), rgb("b8963e"))
        for leg in (R_LEG, L_LEG):
            trousers(s, leg, rgb("22232a"), rgb("1c1714"), 5, cuffs=True)
    elif look == 5:
        # the officer: a plum coat over a white shirt, a wide black belt, cream trousers, tall boots
        torso_shirt(s, rgb("f4efe6"), open_neck=3, tone=tone)
        belt(s, rgb("1c1a1e"), rgb("c9a646"))
        for arm in (R_ARM, L_ARM):
            sleeve(s, arm, rgb("f4efe6"), (0, 10))
            bare_arm(s, arm, tone, (10, 12))
        coat(s, rgb("4b2546"), rgb("c9a646"), tails=6, buttons=rgb("d6b55a"))
        coat_sleeves(s, rgb("4b2546"), rgb("c9a646"))
        for leg in (R_LEG, L_LEG):
            trousers(s, leg, rgb("d9cfb8"), rgb("221a18"), 5, cuffs=True)
    elif look == 6:
        # the captain: the red captain's coat with gold, epaulettes, black trousers, black boots, a tricorn with the skull
        torso_shirt(s, rgb("efe8da"))
        sash(s, rgb("1f1b1c"), knot=False)
        belt(s, rgb("1f1b1c"), rgb("e0bf55"))
        for arm in (R_ARM, L_ARM):
            sleeve(s, arm, rgb("efe8da"), (0, 10))
            bare_arm(s, arm, tone, (10, 12))
        coat(s, rgb("9c1b22"), rgb("e0bf55"), tails=9, gold=rgb("e7c55a"), buttons=rgb("efd170"))
        coat_sleeves(s, rgb("9c1b22"), rgb("e0bf55"))
        for leg in (R_LEG, L_LEG):
            trousers(s, leg, rgb("1d1c22"), rgb("141214"), 5, cuffs=True)
        tricorn(s, rgb("1b1a1e"), rgb("d6b452"), emblem=rgb("f2efe8"))
    elif look == 8:
        # 4.1.9: a deckhand: a sleeveless grey shirt, bare arms, a rope belt, patched brown trousers, a black bandana
        torso_shirt(s, rgb("8a8a86"), open_neck=2, tone=tone)
        for arm in (R_ARM, L_ARM):
            sleeve(s, arm, rgb("8a8a86"), (0, 2))
            bare_arm(s, arm, tone, (2, 12))
        belt(s, rgb("b09a6a"), rgb("8a7448"))
        for leg in (R_LEG, L_LEG):
            trousers(s, leg, rgb("6a4a30"), rgb("2a1e16"), 8)
        bandana(s, rgb("1e1c20"), dots=rgb("d8d2c6"))
    elif look == 9:
        # 4.1.9: a gunner: a loose cream shirt, a purple corset vest, a cutlass sash, black trousers, tall boots, a purple headscarf
        torso_shirt(s, rgb("efe6d2"), open_neck=3, tone=tone)
        vest(s, rgb("4a2458"), gap=1, trim=rgb("c9a646"))
        for arm in (R_ARM, L_ARM):
            sleeve(s, arm, rgb("efe6d2"), (0, 8), rolled=True)
            bare_arm(s, arm, tone, (8, 12))
        sash(s, rgb("c0282f"))
        for leg in (R_LEG, L_LEG):
            trousers(s, leg, rgb("1e1d22"), rgb("2a1a14"), 5, cuffs=True)
        bandana(s, rgb("5a2c6e"), knot_tails=True)
    elif look == 10:
        # 4.1.9: the officer: a long brown leather coat, a grey waistcoat, a crimson shirt, dark trousers, tall boots
        torso_shirt(s, rgb("8c2026"), open_neck=2, tone=tone)
        vest(s, rgb("55585e"), gap=2, trim=rgb("2c2e32"))
        belt(s, rgb("2a1a10"), rgb("b89240"))
        for arm in (R_ARM, L_ARM):
            sleeve(s, arm, rgb("8c2026"), (0, 10))
            bare_arm(s, arm, tone, (10, 12))
        coat(s, rgb("6a4126"), rgb("3a2414"), tails=7, buttons=rgb("b89240"))
        coat_sleeves(s, rgb("6a4126"), rgb("3a2414"))
        for leg in (R_LEG, L_LEG):
            trousers(s, leg, rgb("2c2a2e"), rgb("1a1412"), 5, cuffs=True)
    elif look == 11:
        # 4.1.9: the officer: a teal coat with silver, a white shirt, a black belt, grey trousers, tall boots
        torso_shirt(s, rgb("f2eee6"), open_neck=3, tone=tone)
        belt(s, rgb("1c1a1e"), rgb("c8ccd4"))
        for arm in (R_ARM, L_ARM):
            sleeve(s, arm, rgb("f2eee6"), (0, 10))
            bare_arm(s, arm, tone, (10, 12))
        coat(s, rgb("1f5a5c"), rgb("c8ccd4"), tails=6, buttons=rgb("dfe2e8"))
        coat_sleeves(s, rgb("1f5a5c"), rgb("c8ccd4"))
        for leg in (R_LEG, L_LEG):
            trousers(s, leg, rgb("6a6c72"), rgb("1a1618"), 5, cuffs=True)
    else:
        # the captain: a black captain's coat with gold, a red shirt, white trousers, black boots, a tricorn with a red plume
        torso_shirt(s, rgb("b8242b"), open_neck=3, tone=tone)
        belt(s, rgb("1c1a1e"), rgb("e0bf55"))
        for arm in (R_ARM, L_ARM):
            sleeve(s, arm, rgb("b8242b"), (0, 10))
            bare_arm(s, arm, tone, (10, 12))
        coat(s, rgb("1c1b21"), rgb("e0bf55"), tails=8, gold=rgb("e7c55a"), buttons=rgb("efd170"))
        coat_sleeves(s, rgb("1c1b21"), rgb("e0bf55"))
        for leg in (R_LEG, L_LEG):
            trousers(s, leg, rgb("ece6dc"), rgb("141214"), 5, cuffs=True)
        tricorn(s, rgb("1b1a1e"), rgb("d6b452"), emblem=rgb("f2efe8"), feather=rgb("c4252d"))


def marine(s, look, tone):
    """The uniform under the Marine outfit (cap, shirt, trousers, boots are the armor): a white shirt with short sleeves, bare forearms,
    navy trousers, black boots. Nothing in the outer layer but the head's (the outfit is drawn just outside the body)."""
    torso_shirt(s, rgb("f3f4f6"), collar=rgb("2a4a8c"))
    for arm in (R_ARM, L_ARM):
        sleeve(s, arm, rgb("f3f4f6"), (0, 5), cuff=rgb("2a4a8c"))
        bare_arm(s, arm, tone, (5, 12))
    belt(s, rgb("1f1f24"), rgb("c9cdd6"))
    for leg in (R_LEG, L_LEG):
        trousers(s, leg, rgb("27386b"), rgb("17171b"), 9)


# --- the civilians -------------------------------------------------------------------------------------------------------------------

def apron(s, c, rows=(5, 12), legs=4):
    """An apron over the front: the torso's lower front on the outer layer, on down the front of the legs; ties round the sides."""
    x0, y0, x1, y1 = JACKET["front"]
    s.cloth((x0 + 1, y0, x1 - 1, y1), c, rows=rows, top=1.08, bottom=0.92, noise=0.02)
    s.hline(JACKET["front"], rows[0], mul(c, 0.8), thick=1)
    for side in ("right", "left", "back"):
        s.cloth(JACKET[side], mul(c, 0.9), rows=(rows[0], rows[0] + 1), top=1.0, bottom=0.9, noise=0.01)
    for pants in (R_PANTS, L_PANTS):
        s.cloth(pants["front"], c, rows=(0, legs), top=0.98, bottom=0.88, noise=0.02)
        s.hline(pants["front"], legs - 0.5, mul(c, 0.75), thick=1)


def straw_hat(s, c, band):
    """A straw hat on the hat layer: the crown over the top, a wide brim round the sides, a band above it."""
    s.cloth(HAT["top"], c, top=1.12, bottom=0.95, noise=0.06)
    for side in SIDES:
        s.clear((HAT[side][0], HAT[side][1], HAT[side][2], HAT[side][1] + 3))
        s.cloth(HAT[side], c, rows=(0, 2.5), top=1.1, bottom=0.9, noise=0.06)
        s.hline(HAT[side], 1.5, band, thick=K)
        s.hline(HAT[side], 2.5, mul(c, 0.7), thick=1)
    x0, y0, x1, y1 = HAT["top"]
    for j in range(y0 * K, y1 * K, 3):
        for i in range(x0 * K, x1 * K):
            if (i + j) % 5 == 0:
                s.put(i, j, mul(c, 0.82))


def knit_cap(s, c):
    """A knitted cap snug over the top of the head, a rolled edge."""
    s.cloth(HAT["top"], c, top=1.08, bottom=0.92, noise=0.05)
    for side in SIDES:
        s.clear((HAT[side][0], HAT[side][1], HAT[side][2], HAT[side][1] + 3))
        s.cloth(HAT[side], c, rows=(0, 2.5), top=1.05, bottom=0.9, noise=0.05)
        s.hline(HAT[side], 2.0, mul(c, 1.2), thick=K)
        for x in range(HAT[side][0] * K, HAT[side][2] * K, 2):
            s.put(x, HAT[side][1] * K + 1, mul(c, 0.8))


def overalls(s, c, buckle):
    """Bib overalls: the bib up the front, straps over the shoulders, down the back, the legs whole."""
    x0, y0, x1, y1 = BODY["front"]
    s.cloth((x0 + 1, y0 + 3, x1 - 1, y1), c, top=1.04, bottom=0.92)
    s.cloth(BODY["back"], c, rows=(7, 12), top=1.0, bottom=0.9)
    for side in ("right", "left"):
        s.cloth(BODY[side], c, rows=(7, 12), top=1.0, bottom=0.9)
    for col in (1.5, 5.5):
        s.vline(BODY["front"], col, mul(c, 0.85), rows=(0, 3), thick=K)
        s.vline(BODY["back"], col, mul(c, 0.85), rows=(0, 7), thick=K)
        s.dot(x0 + col + 0.25, y0 + 3, buckle)
    s.hline(BODY["front"], 6, mul(c, 0.8), thick=1)


def toque(s, c):
    """5.4.7: a cook's toque: white over the top of the head and down the hat layer's sides, pleated, a band at its foot."""
    s.cloth(HAT["top"], mul(c, 1.04), top=1.06, bottom=0.96, noise=0.02)
    for side in SIDES:
        s.clear((HAT[side][0], HAT[side][1], HAT[side][2], HAT[side][1] + 4))
        s.cloth(HAT[side], c, rows=(0, 3.5), top=1.06, bottom=0.92, noise=0.02)
        x0, y0, x1, _ = HAT[side]
        for x in range(x0 * K + 1, x1 * K, 3):
            for y in range(y0 * K, int((y0 + 2.5) * K)):
                s.put(x, y, mul(c, 0.86))
        s.hline(HAT[side], 2.75, mul(c, 0.8), thick=int(0.75 * K) + 1)


def checks(s, rect, rows, c2, every=2):
    """5.4.7: a cook's checked trousers: every other square in the second colour, shaded as the cloth under it."""
    x0, y0, x1, y1 = rect
    for y in range(int((y0 + rows[0]) * K), int((y0 + rows[1]) * K)):
        for x in range(x0 * K, x1 * K):
            if ((x // every) + (y // every)) % 2 == 0:
                r, g, b, a = s.get(x, y)
                lum = (r + g + b) / (3 * 255)
                s.put(x, y, mul(c2, 0.75 + 0.6 * lum))


def chef(s, tone, female):
    """5.4.7: a cook: a white double-breasted chef's jacket (its stand collar, two rows of buttons, long sleeves with cuffs), a waist
    apron, checked trousers (his) or dark ones (hers), black shoes, a white toque; his a red neckerchief."""
    white = rgb("f2f0ea")
    torso_shirt(s, white, collar=rgb("b8262b") if not female else rgb("dedad0"))
    # the jacket's front crossed over: its edge down the right of the front, the two rows of buttons
    s.vline(BODY["front"], 5.5, mul(white, 0.82), rows=(0.5, 12), thick=1)
    x0, y0, _, _ = BODY["front"]
    for row in (2, 4.5, 7):
        s.dot(x0 + 1.75, y0 + row, rgb("2a2a2a") if not female else rgb("8a2430"))
        s.dot(x0 + 6.25, y0 + row, rgb("2a2a2a") if not female else rgb("8a2430"))
    if female:
        # her jacket's piping: a thin red line down the crossed edge
        s.vline(BODY["front"], 5.25, rgb("9a2a34"), rows=(0.5, 8), thick=1)
    for arm in (R_ARM, L_ARM):
        sleeve(s, arm, white, (0, 10), cuff=mul(white, 0.86))
        bare_arm(s, arm, tone, (10, 12))
    if female:
        for leg in (R_LEG, L_LEG):
            trousers(s, leg, rgb("26262c"), rgb("141416"), 10)
        apron(s, rgb("7a2430"), rows=(8, 12), legs=7)
    else:
        for leg in (R_LEG, L_LEG):
            trousers(s, leg, rgb("2c2c30"), rgb("141416"), 10)
            for side in SIDES:
                checks(s, leg[side], (0, 10), rgb("8a8a90"))
        apron(s, rgb("2e3e5a"), rows=(8, 12), legs=7)
    toque(s, rgb("f6f4ee"))


def cravat(s, c, pin):
    """A silk cravat at the throat, folded into the shirt, with a pin."""
    x0, y0, x1, _ = BODY["front"]
    s.rect((x0 + 2.75, y0, x0 + 5.25, y0 + 1.5), c)
    s.rect((x0 + 3.25, y0 + 1.5, x0 + 4.75, y0 + 3.25), mul(c, 0.92))
    s.vline(BODY["front"], 4, mul(c, 0.72), rows=(0.5, 3), thick=1)
    s.dot(x0 + 3.75, y0 + 1.25, pin)


def noble(s, tone, female):
    """The rich of a town: his a plum velvet coat to the knee with a gold edge over a brocade waistcoat, white breeches and buckled shoes,
    a top hat; hers a teal silk gown with a gold front panel, long gloves and a wide feathered hat."""
    gold = rgb("e0b84e")
    if female:
        silk = rgb("1f6f78")
        torso_shirt(s, silk, open_neck=2, tone=tone)
        for row in (3, 5, 7):
            s.dot(BODY["front"][0] + 3.75, BODY["front"][1] + row, gold)
        vest(s, mul(silk, 1.12), gap=2, trim=gold)
        for arm in (R_ARM, L_ARM):
            sleeve(s, arm, silk, (0, 5), cuff=gold)
            bare_arm(s, arm, tone, (5, 7))
            sleeve(s, arm, rgb("f4f0e6"), (7, 12))
        for leg in (R_LEG, L_LEG):
            trousers(s, leg, mul(silk, 0.94), rgb("e0b84e"), 11)
        apron(s, rgb("d9c48a"), rows=(8, 12), legs=10)
        belt(s, gold, rgb("fff0c0"))
        tricorn(s, rgb("17525a"), gold, feather=rgb("f4f0e6"))
    else:
        torso_shirt(s, rgb("f6f2ea"))
        vest(s, rgb("c8a24a"), gap=1, trim=rgb("8a6a24"))
        cravat(s, rgb("f6f2ea"), rgb("d8404a"))
        for arm in (R_ARM, L_ARM):
            sleeve(s, arm, rgb("f6f2ea"), (0, 11))
            bare_arm(s, arm, tone, (11, 12))
        coat(s, rgb("4a1f56"), gold, tails=8, gold=gold, buttons=gold)
        coat_sleeves(s, rgb("4a1f56"), gold)
        for leg in (R_LEG, L_LEG):
            trousers(s, leg, rgb("ece6d8"), rgb("17131a"), 10)
        top_hat(s, rgb("201826"), rgb("7a3a8a"))


def mayor(s, tone, female):
    """The mayor: a sober black (his) or navy (hers) coat, a red sash of office from the shoulder to the hip, a gold chain with its
    medal; his grey trousers and a bowler, her long grey skirt and her hair as it is."""
    dark = rgb("22242c") if not female else rgb("22315a")
    gold = rgb("e6bd4c")
    torso_shirt(s, rgb("f4f1ea"), collar=rgb("f4f1ea"))
    vest(s, rgb("5a5e68"), gap=1, trim=rgb("3a3d46"))
    for arm in (R_ARM, L_ARM):
        sleeve(s, arm, rgb("f4f1ea"), (0, 11))
        bare_arm(s, arm, tone, (11, 12))
    coat(s, dark, mul(dark, 1.35), tails=6 if not female else 9, buttons=gold)
    coat_sleeves(s, dark, mul(dark, 1.35))
    # the sash of office over the coat, front and back, and the chain with the town's medal
    for face, way in (("front", 1), ("back", -1)):
        x0, y0, x1, y1 = JACKET[face]
        for step in range(int((y1 - y0) * K)):
            across = step / ((y1 - y0) * K)
            left = (x0 + across * 5.5) if way > 0 else (x1 - 2.5 - across * 5.5)
            shade = 0.88 if step % 4 == 0 else 1.0
            s.rect((left, y0 + step / K, left + 2.5, y0 + (step + 1) / K), mul(rgb("b8232e"), shade))
            s.rect((left, y0 + step / K, left + 1.0 / K, y0 + (step + 1) / K), gold)
            s.rect((left + 2.5 - 1.0 / K, y0 + step / K, left + 2.5, y0 + (step + 1) / K), gold)
    x0, y0, _, _ = JACKET["front"]
    for px, py in ((1.5, 0.5), (2, 1.5), (2.5, 2.5), (3, 3.5), (6, 0.5), (5.5, 1.5), (5, 2.5), (4.5, 3.5)):
        s.dot(x0 + px, y0 + py, gold)
    s.rect((x0 + 3.25, y0 + 4, x0 + 4.75, y0 + 5.5), gold)
    s.dot(x0 + 3.75, y0 + 4.5, rgb("fff3c4"))
    for leg in (R_LEG, L_LEG):
        trousers(s, leg, rgb("60646e") if not female else rgb("4a4e5a"), rgb("15151a"), 10)
    if not female:
        bowler(s, rgb("1c1d24"), rgb("b8232e"))


def cloak(s, c, trim, length=5):
    """A road cloak: closed at the throat with a brooch, parted down the front, whole over the back and the shoulders."""
    dark = mul(c, 0.72)
    x0, y0, x1, y1 = JACKET["front"]
    s.clear(JACKET["front"])
    for step in range(int((y1 - y0) * K)):
        # the two edges fall away from the throat to the hips
        open_by = 0.25 + 2.35 * min(1.0, step / (9.0 * K))
        for a, b in ((x0, x0 + 4 - open_by), (x0 + 4 + open_by, x1)):
            s.rect((a, y0 + step / K, b, y0 + (step + 1) / K), mul(c, 1.1 - 0.24 * step / ((y1 - y0) * K)))
        s.rect((x0 + 4 - open_by - 0.5, y0 + step / K, x0 + 4 - open_by, y0 + (step + 1) / K), trim)
        s.rect((x0 + 4 + open_by, y0 + step / K, x0 + 4 + open_by + 0.5, y0 + (step + 1) / K), trim)
    for side in ("right", "left", "back"):
        s.cloth(JACKET[side], c, top=1.08, bottom=0.8, noise=0.05)
    for fold in (1.5, 3.5, 5, 6.5):
        s.vline(JACKET["back"], fold, dark, rows=(2, 12), thick=1)
    # the hood lying on the shoulders
    s.cloth(JACKET["back"], mul(c, 0.86), rows=(0, 3), top=1.1, bottom=0.85, noise=0.04)
    s.hline(JACKET["back"], 3, dark, thick=1)
    for sleeve_box in (R_SLEEVE, L_SLEEVE):
        for side in SIDES:
            s.cloth(sleeve_box[side], c, rows=(0, 5), top=1.1, bottom=0.88, noise=0.05)
            s.hline(sleeve_box[side], 4.5, trim, thick=1)
        s.cloth(sleeve_box["top"], c, top=1.12, bottom=1.0, noise=0.04)
    for pants in (R_PANTS, L_PANTS):
        s.cloth(pants["back"], c, rows=(0, length), top=0.86, bottom=0.72, noise=0.05)
        s.hline(pants["back"], length - 0.5, trim, thick=1)


def pack(s, leather, roll):
    """What the road asks for, drawn on the back and the chest: a leather pack with its flap and buckles, a rolled blanket over it, its
    straps down the front and a pouch at the belt."""
    x0, y0, x1, y1 = JACKET["back"]
    s.cloth((x0 + 1, y0, x1 - 1, y1), leather, rows=(3, 11), top=1.12, bottom=0.82, noise=0.05)
    s.cloth((x0 + 1, y0, x1 - 1, y1), mul(leather, 1.18), rows=(3, 6.5), top=1.08, bottom=0.96, noise=0.04)
    s.hline((x0 + 1, y0, x1 - 1, y1), 6.5, mul(leather, 0.6), thick=1)
    for col in (2.25, 5.25):
        s.vline(JACKET["back"], col, mul(leather, 0.62), rows=(3, 9), thick=1)
        s.rect((x0 + col - 0.25, y0 + 7, x0 + col + 0.75, y0 + 8), rgb("d6b45a"))
    s.cloth((x0, y0, x1, y1), roll, rows=(1, 3), top=1.15, bottom=0.8, noise=0.03)
    for col in (1.5, 6):
        s.vline(JACKET["back"], col, mul(leather, 0.7), rows=(1, 3), thick=1)
    fx, fy, _, _ = JACKET["front"]
    for col in (1.5, 6):
        s.vline(JACKET["front"], col, leather, rows=(0, 8), thick=K)
        s.dot(fx + col, fy + 4, rgb("d6b45a"))


def traveler(s, tone, female):
    """The traveling merchant: a road cloak (his moss green, hers rust red) over plain clothes, a pack with a rolled blanket on the back, a
    purse at the belt, worn boots and a wide straw hat."""
    c, trim, roll = (rgb("7e3a24"), rgb("d9b26a"), rgb("3f6a78")) if female else (rgb("4c5a34"), rgb("c9a35a"), rgb("8a3a2c"))
    shirt = rgb("e9dfc6")
    torso_shirt(s, shirt, open_neck=2, tone=tone)
    for arm in (R_ARM, L_ARM):
        sleeve(s, arm, shirt, (0, 9), cuff=rgb("c8b890"))
        bare_arm(s, arm, tone, (9, 12))
    belt(s, rgb("4a2e1a"), rgb("d6b45a"))
    for leg in (R_LEG, L_LEG):
        trousers(s, leg, rgb("6a5238") if female else rgb("5a4a3a"), rgb("4a2e1c"), 7, cuffs=True)
    cloak(s, c, trim)
    pack(s, rgb("7a4c28"), roll)
    # the purse at the belt
    x0, y0, _, _ = R_PANTS["front"]
    s.rect((x0 + 0.5, y0, x0 + 2.5, y0 + 2.25), rgb("a87a3a"))
    s.rect((x0 + 0.5, y0, x0 + 2.5, y0 + 0.5), rgb("6a4420"))
    s.dot(x0 + 1.25, y0 + 1, rgb("f0d070"))
    straw_hat(s, rgb("d2b272"), mul(c, 1.1))


# a Devil Fruit's swirl, a pixel a character
SWIRL = [" ##### ",
         "#     #",
         "# ### #",
         "# # # #",
         "#   # #",
         " #### #",
         "     # "]


def swirl(s, x, y, c):
    """A Devil Fruit's swirl, its upper left corner at (x, y) in units."""
    for j, row in enumerate(SWIRL):
        for i, ch in enumerate(row):
            if ch == "#":
                s.put(int(x * K) + i, int(y * K) + j, c)


def dealer(s, look, tone):
    """The Devil Fruit Dealer: a long coat (violet, or a deep sea green) with a fruit's swirls in gold on its back and its tails, a black
    shirt under a brocade waistcoat, a gold chain, black gloves, a broad-brimmed hat and round dark glasses."""
    violet = look % 2 == 0
    c = rgb("4b2476") if violet else rgb("12564f")
    silk = rgb("9a5bd0") if violet else rgb("b0367e")
    gold = rgb("e8bf52")
    torso_shirt(s, rgb("26222e"), collar=rgb("35303e"))
    vest(s, mul(silk, 0.78), gap=1, trim=gold)
    x0, y0, _, _ = BODY["front"]
    for row in (3, 5.5, 8):
        s.dot(x0 + 3.75, y0 + row, gold)
    # the chain from one side of the waistcoat to the other
    for px, py in ((2.5, 5), (3, 5.75), (3.5, 6.25), (4, 6.5), (4.5, 6.25), (5, 5.75), (5.25, 5)):
        s.dot(x0 + px, y0 + py, mul(gold, 1.1))
    for arm in (R_ARM, L_ARM):
        sleeve(s, arm, rgb("26222e"), (0, 10))
        for side in SIDES:
            s.cloth(arm[side], rgb("17151b"), rows=(9.5, 12), top=1.3, bottom=0.95, noise=0.02)
        s.cloth(arm["bottom"], rgb("17151b"))
    for leg in (R_LEG, L_LEG):
        trousers(s, leg, rgb("2b2733"), rgb("120f15"), 9.5)
        s.dot(leg["front"][0] + 1.5, leg["front"][1] + 10, gold, size=2)
    belt(s, rgb("17131a"), gold)
    coat(s, c, gold, tails=9, buttons=gold)
    coat_sleeves(s, c, gold)
    # worn open wider than a captain's, for the waistcoat to be seen
    x0, y0, _, y1 = JACKET["front"]
    s.clear((x0 + 2, y0, x0 + 6, y1))
    s.vline(JACKET["front"], 1.5, gold, thick=1)
    s.vline(JACKET["front"], 6, gold, thick=1)
    x0, y0, _, _ = JACKET["back"]
    swirl(s, x0 + 2.25, y0 + 2.5, gold)
    swirl(s, x0 + 0.25, y0 + 7.5, mul(silk, 1.15))
    swirl(s, x0 + 4.25, y0 + 7.5, mul(silk, 1.15))
    for pants, side in ((R_PANTS, "right"), (L_PANTS, "left")):
        swirl(s, pants["back"][0] + 0.25, pants["back"][1] + 2.5, gold)
        swirl(s, pants[side][0] + 0.25, pants[side][1] + 3.5, mul(silk, 1.15))
    # the fruit pinned to the lapel, a leaf on it
    x0, y0, _, _ = JACKET["front"]
    s.rect((x0 + 6.5, y0 + 2.5, x0 + 8, y0 + 4), mul(silk, 1.3))
    s.dot(x0 + 7, y0 + 3, mul(silk, 0.7))
    s.dot(x0 + 7.5, y0 + 3.5, mul(silk, 0.7))
    s.dot(x0 + 7, y0 + 2, rgb("5fd06a"))
    broad_hat(s, mul(c, 0.55), silk, gold)
    # the glasses: two round dark panes with a glint, a gold bridge, the arms back along the head
    x0, y0, _, _ = HAT["front"]
    for left in (0.75, 4.75):
        s.rect((x0 + left, y0 + 4.5, x0 + left + 2.5, y0 + 7), rgb("16121c"))
        s.hline((int(x0 + left), y0, int(x0 + left) + 3, y0 + 8), 4, gold, thick=1)
        s.dot(x0 + left + 0.5, y0 + 5, rgb("8d86a4"))
        s.dot(x0 + left + 1, y0 + 4.5, rgb("55506a"))
    s.rect((x0 + 3.25, y0 + 5, x0 + 4.75, y0 + 5.5), gold)
    for side in ("right", "left"):
        s.rect((HAT[side][0] + (4 if side == "right" else 0), HAT[side][1] + 5,
                HAT[side][2] - (0 if side == "right" else 4), HAT[side][1] + 5.5), gold)


def broad_hat(s, c, band, pin):
    """A felt hat with a dent in its crown, a silk band with a pin, and a broad brim pulled down in front."""
    s.cloth(HAT["top"], c, top=1.5, bottom=1.15)
    x0, y0, x1, y1 = HAT["top"]
    s.vline(HAT["top"], 3.75, mul(c, 0.7), rows=(1, 7), thick=K)
    for side in SIDES:
        s.clear((HAT[side][0], HAT[side][1], HAT[side][2], HAT[side][1] + 4))
        s.cloth(HAT[side], c, rows=(0, 3.5), top=1.45, bottom=0.95)
        s.hline(HAT[side], 1.5, band, thick=K)
        s.hline(HAT[side], 2.5, mul(c, 1.9), thick=1)
        s.hline(HAT[side], 3, mul(c, 0.8), thick=1)
    s.rect((HAT["left"][0] + 1.5, HAT["left"][1] + 1, HAT["left"][0] + 2.5, HAT["left"][1] + 2.5), pin)


def bowler(s, c, band):
    """A round low hat: its crown over the head's top, a band, a narrow brim round it."""
    s.cloth(HAT["top"], c, top=1.5, bottom=1.1)
    for side in SIDES:
        s.clear((HAT[side][0], HAT[side][1], HAT[side][2], HAT[side][1] + 3))
        s.cloth(HAT[side], c, rows=(0, 3), top=1.35, bottom=0.9)
        s.hline(HAT[side], 1.5, band, thick=K // 2)
        s.hline(HAT[side], 2.5, mul(c, 1.7), thick=1)


def top_hat(s, c, band):
    """A silk hat: a tall crown with a band at its foot and a brim, shining down its front."""
    s.cloth(HAT["top"], c, top=1.6, bottom=1.2)
    for side in SIDES:
        s.clear((HAT[side][0], HAT[side][1], HAT[side][2], HAT[side][1] + 4))
        s.cloth(HAT[side], c, rows=(0, 3.5), top=1.4, bottom=0.95)
        s.hline(HAT[side], 2, band, thick=K // 2 + 1)
        s.hline(HAT[side], 3, mul(c, 1.9), thick=1)
    x0, y0, _, _ = HAT["front"]
    for row in range(int(1.5 * K)):
        s.put(int((x0 + 2) * K), y0 * K + row, mul(c, 2.8))
        s.put(int((x0 + 2) * K) + 1, y0 * K + row, mul(c, 2.0))


def civilian(s, look, tone):
    trade, female = CIV_LOOKS[look]
    if trade in (9, 10, 11):
        {9: noble, 10: mayor, 11: traveler}[trade](s, tone, female)
        return
    if trade == 13:
        dealer(s, look, tone)
        return
    if look == 0:
        # a fisher: a yellow oilskin vest over a blue shirt, rolled sleeves, rolled grey trousers, rubber boots, a straw hat
        torso_shirt(s, rgb("4a6a9a"))
        vest(s, rgb("e0b02a"), gap=2, trim=rgb("9a7414"))
        for arm in (R_ARM, L_ARM):
            sleeve(s, arm, rgb("4a6a9a"), (0, 6), rolled=True)
            bare_arm(s, arm, tone, (6, 12))
        for leg in (R_LEG, L_LEG):
            trousers(s, leg, rgb("76767a"), rgb("2a3a30"), 7)
        straw_hat(s, rgb("d8bc78"), rgb("7a2a22"))
    elif look == 1:
        # a fisher: a red and white striped shirt, an oilskin apron, brown trousers, rubber boots, a blue headscarf
        torso_shirt(s, rgb("f0ece4"), stripes=(rgb("b8322a"), 2))
        for arm in (R_ARM, L_ARM):
            sleeve(s, arm, rgb("f0ece4"), (0, 7), rolled=True, stripes=(rgb("b8322a"), 2))
            bare_arm(s, arm, tone, (7, 12))
        for leg in (R_LEG, L_LEG):
            trousers(s, leg, rgb("6a5038"), rgb("2a3a30"), 7)
        apron(s, rgb("d8a826"), rows=(6, 12), legs=5)
        bandana(s, rgb("3a6aa8"), knot_tails=True)
    elif look == 2:
        # a merchant: a long brown coat with brass buttons, a green waistcoat, a cream shirt, tan trousers, brown boots
        torso_shirt(s, rgb("efe6d0"))
        vest(s, rgb("2e5a3a"), gap=1, trim=rgb("c9a646"))
        belt(s, rgb("3a2414"), rgb("c9a646"))
        for arm in (R_ARM, L_ARM):
            sleeve(s, arm, rgb("efe6d0"), (0, 10))
            bare_arm(s, arm, tone, (10, 12))
        coat(s, rgb("7a5030"), rgb("4a3018"), tails=6, buttons=rgb("d6b45a"))
        coat_sleeves(s, rgb("7a5030"), rgb("4a3018"))
        for leg in (R_LEG, L_LEG):
            trousers(s, leg, rgb("b8a07a"), rgb("4a2e1c"), 8)
    elif look == 3:
        # a merchant: a burgundy coat with gold, a cream blouse, a dark skirt to the boots
        torso_shirt(s, rgb("f2ead8"), open_neck=2, tone=tone)
        belt(s, rgb("2a1a14"), rgb("d6b45a"))
        for arm in (R_ARM, L_ARM):
            sleeve(s, arm, rgb("f2ead8"), (0, 10))
            bare_arm(s, arm, tone, (10, 12))
        coat(s, rgb("6e1e2a"), rgb("d6b45a"), tails=5, buttons=rgb("e2c46a"))
        coat_sleeves(s, rgb("6e1e2a"), rgb("d6b45a"))
        for leg in (R_LEG, L_LEG):
            trousers(s, leg, rgb("2e2632"), rgb("1e1416"), 10)
    elif look == 4:
        # a sailor: a navy and white striped shirt, a red neckerchief, white trousers, a knit cap
        torso_shirt(s, rgb("eef0f4"), stripes=(rgb("1e2e5a"), 2), collar=rgb("b8262b"))
        for arm in (R_ARM, L_ARM):
            sleeve(s, arm, rgb("eef0f4"), (0, 9), stripes=(rgb("1e2e5a"), 2))
            bare_arm(s, arm, tone, (9, 12))
        sash(s, rgb("1e2e5a"), knot=False)
        for leg in (R_LEG, L_LEG):
            trousers(s, leg, rgb("e8e4da"), rgb("3a2a20"), 9, cuffs=True)
        knit_cap(s, rgb("8a2a26"))
    elif look == 5:
        # a sailor: a sky-blue shirt, a dark blue vest, a white sash, navy trousers rolled, bare feet in boots
        torso_shirt(s, rgb("8ab8de"), open_neck=2, tone=tone)
        vest(s, rgb("1e3458"), gap=2)
        for arm in (R_ARM, L_ARM):
            sleeve(s, arm, rgb("8ab8de"), (0, 6), rolled=True)
            bare_arm(s, arm, tone, (6, 12))
        sash(s, rgb("eeeae0"))
        for leg in (R_LEG, L_LEG):
            trousers(s, leg, rgb("2a3a6a"), rgb("4a3020"), 8, cuffs=True)
    elif look == 6:
        # a shipwright: a leather apron over a grey shirt, rolled sleeves, a tool belt, brown trousers, heavy boots, a knit cap
        torso_shirt(s, rgb("9a9890"))
        for arm in (R_ARM, L_ARM):
            sleeve(s, arm, rgb("9a9890"), (0, 5), rolled=True)
            bare_arm(s, arm, tone, (5, 12))
        for leg in (R_LEG, L_LEG):
            trousers(s, leg, rgb("5a4030"), rgb("2a1c14"), 8)
        apron(s, rgb("7a4e2a"), rows=(2, 12), legs=6)
        belt(s, rgb("3a2414"), rgb("a8a8a8"))
        knit_cap(s, rgb("4a5a6a"))
    elif look == 7:
        # an innkeeper: a white blouse, a green laced bodice, a white apron, a long red skirt
        torso_shirt(s, rgb("f6f2ea"), open_neck=3, tone=tone)
        vest(s, rgb("2e5a32"), gap=1, trim=rgb("d6c08a"))
        for arm in (R_ARM, L_ARM):
            sleeve(s, arm, rgb("f6f2ea"), (0, 8), cuff=rgb("e4dccc"))
            bare_arm(s, arm, tone, (8, 12))
        for leg in (R_LEG, L_LEG):
            trousers(s, leg, rgb("8a2a26"), rgb("2a1a14"), 11)
        apron(s, rgb("f2eee4"), rows=(7, 12), legs=8)
    elif look == 8:
        # a farmer: blue bib overalls over a checked red shirt, brown boots, a straw hat
        torso_shirt(s, rgb("b83a2a"), stripes=(rgb("7a1e16"), 2))
        for arm in (R_ARM, L_ARM):
            sleeve(s, arm, rgb("b83a2a"), (0, 6), rolled=True, stripes=(rgb("7a1e16"), 2))
            bare_arm(s, arm, tone, (6, 12))
        overalls(s, rgb("3a5a8a"), rgb("d0d0d0"))
        for leg in (R_LEG, L_LEG):
            trousers(s, leg, rgb("3a5a8a"), rgb("5a3a22"), 9)
        straw_hat(s, rgb("dcc07a"), rgb("2a4a2a"))
    elif look == 9:
        # a farmer: a yellow dress (blouse and skirt), a white apron, brown boots, a straw hat with a red band
        torso_shirt(s, rgb("e8c44a"), open_neck=2, tone=tone)
        for arm in (R_ARM, L_ARM):
            sleeve(s, arm, rgb("e8c44a"), (0, 4))
            bare_arm(s, arm, tone, (4, 12))
        for leg in (R_LEG, L_LEG):
            trousers(s, leg, rgb("d8b03a"), rgb("5a3a22"), 10)
        apron(s, rgb("f2eee4"), rows=(6, 12), legs=7)
        straw_hat(s, rgb("dcc07a"), rgb("b8322a"))
    elif look == 10:
        # a dockhand: a sleeveless white undershirt, bare arms, braces, grey trousers, work boots, a red bandana
        torso_shirt(s, rgb("e8e6e0"))
        for arm in (R_ARM, L_ARM):
            sleeve(s, arm, rgb("e8e6e0"), (0, 1))
            bare_arm(s, arm, tone, (1, 12))
        for col in (2, 6):
            s.vline(BODY["front"], col, rgb("5a3a22"), rows=(0, 10), thick=K)
            s.vline(BODY["back"], col, rgb("5a3a22"), rows=(0, 10), thick=K)
        belt(s, rgb("3a2414"), rgb("8a8a8a"))
        for leg in (R_LEG, L_LEG):
            trousers(s, leg, rgb("5a5c62"), rgb("2a1e16"), 8)
        bandana(s, rgb("a8262b"), knot_tails=True)
    elif look in (12, 13):
        chef(s, tone, look == 13)
    else:
        # a doctor: a long white coat over a blue shirt, grey trousers, black shoes
        torso_shirt(s, rgb("6a8ac0"), collar=rgb("f2f2ee"))
        for arm in (R_ARM, L_ARM):
            sleeve(s, arm, rgb("6a8ac0"), (0, 10))
            bare_arm(s, arm, tone, (10, 12))
        coat(s, rgb("f2f2ee"), rgb("c8c8c4"), tails=7, buttons=rgb("a8a8a8"))
        coat_sleeves(s, rgb("f2f2ee"), rgb("c8c8c4"))
        for leg in (R_LEG, L_LEG):
            trousers(s, leg, rgb("6a6a70"), rgb("1c1c1e"), 10)


def recolour_hair(img, hair, degrees, body=False):
    """A face used twice: its hair (pixels near the hair's colour in the head and hat regions) turned {degrees} round the hue wheel;
    {body}: the locks that fall over the clothes too."""
    if not degrees:
        return
    px = img.load()
    for region in (HEAD, HAT) + ((BODY, JACKET, R_ARM, L_ARM, R_SLEEVE, L_SLEEVE) if body else ()):
        for name, (x0, y0, x1, y1) in region.items():
            for y in range(y0 * K, y1 * K):
                for x in range(x0 * K, x1 * K):
                    r, g, b, a = px[x, y]
                    if a < 20 or sum((v - h) ** 2 for v, h in zip((r, g, b), hair)) ** 0.5 > 70:
                        continue
                    if region is HEAD and name == "front" and y >= (y0 + 3) * K and (not body or max(
                            abs(v - h) for v, h in zip((r, g, b), hair)) > 34):
                        continue  # the face itself (eyes, cheeks) never; with no hat over it, the fringe down to the last lock
                    h, l, sat = colorsys.rgb_to_hls(r / 255, g / 255, b / 255)
                    h = (h + degrees / 360.0) % 1.0
                    sat = max(sat, 0.35)
                    rr, gg, bb = colorsys.hls_to_rgb(h, l, sat)
                    px[x, y] = (int(rr * 255), int(gg * 255), int(bb * 255), a)


def hair_colour(head):
    """The hair's colour: the commonest of the head's top (both layers), and a darker and a lighter shade of it."""
    counts = {}
    for region in (HEAD["top"], HAT["top"]):
        x0, y0, x1, y1 = region
        for y in range(y0 * K, y1 * K):
            for x in range(x0 * K, x1 * K):
                r, g, b, a = head.getpixel((x, y))
                if a > 200:
                    key = (r // 8 * 8, g // 8 * 8, b // 8 * 8)
                    counts[key] = counts.get(key, 0) + 1
    base = max(counts, key=counts.get) if counts else (60, 40, 30)
    return base


def hair_back(s, hair, long_hair, rng):
    """The back of the head in the face's own hair (2.3.2: the villagers' heads wear flower crowns and bows, and from behind they read as a
    face): strands down the base layer's back, and on the outer layer the same, down to the nape (a man's) or the whole way (a woman's)."""
    for region, rows in ((HEAD["back"], 8), (HAT["back"], 8 if long_hair else 6)):
        x0, y0, x1, y1 = region
        s.clear(region)
        for x in range(x0 * K, x1 * K):
            strand = 0.82 + 0.3 * rng.random()
            end = rows * K - (0 if long_hair or region is HEAD["back"] else rng.randint(0, 2))
            for y in range(y0 * K, y0 * K + end):
                t = (y - y0 * K) / (8 * K)
                k = strand * (1.12 - 0.3 * t) * (1.0 + (rng.random() - 0.5) * 0.06)
                s.put(x, y, mul(hair, k))


def clean_sides(s, hair):
    """Off-colour things in the hair's outer layer (flowers, bows, horns): turned into hair of their own brightness."""
    for side in ("right", "left", "top"):
        x0, y0, x1, y1 = HAT[side]
        for y in range(y0 * K, y1 * K):
            for x in range(x0 * K, x1 * K):
                r, g, b, a = s.get(x, y)
                if a < 20:
                    continue
                far = sum((v - h) ** 2 for v, h in zip((r, g, b), hair)) ** 0.5
                if far > 110:
                    lum = (r + g + b) / (3 * max(1, sum(hair) / 3))
                    s.put(x, y, mul(hair, max(0.7, min(1.25, lum))), a)


def head_of(name):
    """A HexGhoul villager's head and hair (the skin's head and hat regions), at our size; its shut eyes likewise."""
    src = Image.open(os.path.join(ART, name + ".png")).convert("RGBA")
    closed = Image.open(os.path.join(ART, name + "_closed.png")).convert("RGBA")
    return src, resample(src, 64 * K), resample(closed, 64 * K)


# the clothes with a mark of some make on them, and where: the back of the hoodies, the front of the checked shirt
MARKED = {"human_05": "back", "human_06": "back", "human_17": "back", "human_18": "back", "human_22": "front"}


def unmarked(img, name):
    """No maker's mark on anyone's clothes: its white painted over in the cloth of its own row."""
    side = MARKED.get(name)
    if side is None:
        return img
    px = img.load()
    for part in (BODY, JACKET):
        x0, y0, x1, y1 = part[side]
        for y in range(y0 * K, y1 * K):
            row = [px[x, y] for x in range(x0 * K, x1 * K)]
            cloth = sorted((c for c in row if c[3] > 200 and min(c[:3]) < 236), key=sum)
            for x, c in zip(range(x0 * K, x1 * K), row):
                if c[3] > 0 and min(c[:3]) >= 236:
                    px[x, y] = cloth[len(cloth) // 2] if cloth else (0, 0, 0, 0)  # (alone on the outer layer: off it)
    if name == "human_22":
        # its left arm's back has a bare white edge
        for part in (L_ARM, L_SLEEVE):
            x0, y0, x1, y1 = part["back"]
            for y in range(y0 * K, y1 * K):
                cloth = [px[x, y] for x in range(x0 * K, x1 * K) if px[x, y][3] and min(px[x, y][:3]) < 200]
                for x in range(x0 * K, x1 * K):
                    if px[x, y][3] and min(px[x, y][:3]) >= 200:
                        px[x, y] = cloth[0] if cloth else (0, 0, 0, 0) if part is L_SLEEVE else px[x, y - 1]
    return img


def build(side, look, own=False):
    """A look's skin and its shut eyes; {own}: in the everyday clothes its face came with, not dressed for a trade."""
    spec = HEADS[side][look]
    name, hue = (spec, 0) if isinstance(spec, str) else spec
    src, head, closed = head_of(name)
    tone = skin_tone(src)
    s = Skin({"pirate": 0, "marine": 100, "civilian": 200}[side] + look)
    # the head and its hair (both layers) as they are
    for region in (HEAD, HAT):
        for rect in region.values():
            x0, y0, x1, y1 = rect
            s.img.paste(head.crop((x0 * K, y0 * K, x1 * K, y1 * K)), (x0 * K, y0 * K))
    if own:
        s.img.paste(unmarked(resample(src, 64 * K), name), (0, 0))
    s.px = s.img.load()
    hair = hair_colour(head)
    female = (CIV_LOOKS if side == "civilian" else LOOKS)[look][1] == 1
    hair_back(s, hair, female, random.Random(look * 7 + {"pirate": 0, "marine": 50, "civilian": 90}[side]))
    clean_sides(s, hair)
    recolour_hair(s.img, hair, hue, own)
    if not own:
        {"pirate": pirate, "marine": marine, "civilian": civilian}[side](s, look, tone)
    # the shut eyes: only the head's front, from the same face's overlay
    shut = Image.new("RGBA", s.img.size, (0, 0, 0, 0))
    x0, y0, x1, y1 = HEAD["front"]
    shut.paste(closed.crop((x0 * K, y0 * K, x1 * K, y1 * K)), (x0 * K, y0 * K))
    return s.img, lash(shut)


def main():
    os.makedirs(OUT, exist_ok=True)
    for side in ("pirate", "marine", "civilian"):
        for look in range(len(CIV_LOOKS if side == "civilian" else LOOKS)):
            plain = side == "civilian" and CIV_LOOKS[look][0] == PLAIN
            skin, shut = build(side, look, own=plain)
            skin.save(os.path.join(OUT, f"{side}_{look}.png"))
            if side == "civilian" and not plain:
                # off work: married, or with no trade any more
                build(side, look, own=True)[0].save(os.path.join(OUT, f"{side}_{look}_own.png"))
            shut.save(os.path.join(OUT, f"{side}_{look}_closed.png"))
            print(f"{side}_{look}: {HEADS[side][look]}")


if __name__ == "__main__":
    main()
