#!/usr/bin/env python3
# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""The men of HexPiece, painted: heads with hair in locks that stand off the face, bodies with muscle under the skin and under tight cloth, and
clothes with folds in them. The women's pictures are tools/girls.py's; these are drawn to stand beside them, in the same quiet colours.

A part of the body (head, torso, an arm, a leg) is painted as one strip round it, back to front along its outer side, across the front, along
the inner side, across the back, at two pixels to a unit, so that a fold, a strap or a lock runs on round a corner. A limb is painted once, as the
right one, and turned over for the left. Light comes from above: a tone is a number of steps from a colour, down to a shadow or up to a light
(adult_heads.shade, flesh), rounded to half steps.

MEN is who they are: skin, hair and eyes, the cut, what else the face has, and what he wears, piece by piece in the order he put it on.
tools/npc_skins.py writes them; `python3 tools/men.py FOLDER` the men alone, for a look at them.
"""
import os
import random
import sys

import numpy as np
from PIL import Image

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import adult_heads  # noqa: E402
from adult_heads import EYES, flesh, mix, rgb  # noqa: E402
from blink_lines import LASH  # noqa: E402

K = 2
# each part: where its box begins on the sheet, its width, depth and height (units), and where its outer layer's does
PARTS = {"head": ((0, 0), (32, 0), 8, 8, 8), "torso": ((16, 16), (16, 32), 8, 4, 12), "arm": ((40, 16), (40, 32), 3, 4, 12),
         "leg": ((0, 16), (0, 32), 4, 4, 12)}
LEFT = {"arm": ((32, 48), (48, 48)), "leg": ((16, 48), (0, 48))}

# Muscle, a row of digits a row of pixels: 5 the skin's own tone, each step up a light, each step down a shadow.
# the chest, from its side to its middle
CHEST = """55666544 66667653 54445542 56677664 67888774 67888775 67887764 56777663 45666552 33444332 42344442 53566652
           52577653 53466542 53344432 53566652 53577653 43466542 42344432 42566652 43566653 44356553 54345553 55434444"""
# the back, from its side to the spine
SPINE = """55677765 56777775 66667774 67765663 67776552 66777642 56677642 45566652 44455552 55444452 66544442 66654442
           56665542 55666552 45566652 44566652 34556653 33456763 33456763 33456763 34456762 44456652 44455542 44444443"""
# the side of the ribs, from the back forward
RIBS = """44444444 44444444 34444443 44555444 45565454 45566545 45566454 45565545 44565454 44555545 44455454 44455555
          44454566 44455566 44445566 44445565 44445555 44445544 44455654 44455665 44456665 44456654 44455544 44444444"""
# an arm: its outer side from the back forward, the front from the outer edge in, the inner side from the front back, the back from the inner edge
ARM = """66777766 667665 54444444 456676
         67888876 677765 54444444 456777
         67888876 677765 43444444 456777
         67888876 677664 43344444 456776
         56788765 577654 43344444 445666
         45777654 466543 43344444 445655
         34566543 344543 33444444 345554
         54456345 456654 44555444 456654
         65445456 467765 55665444 467765
         66544566 467765 55665444 467765
         66544566 467765 55655444 456765
         55644565 456754 44554444 455654
         44554454 345543 44444444 445544
         54444445 444444 44444444 444444
         55566555 456654 44555444 445554
         56677655 566765 45566544 455665
         56677654 566764 45566544 455665
         55667654 466654 44555444 445654
         45566554 456654 44555444 445554
         45555554 455554 44444444 445544
         44555544 445544 44444444 444444
         55566555 555554 44555444 455554
         55656565 565654 44545444 456565
         45454545 454543 33434343 344545"""
LEG = """55555555 45566554 44444444 45566554
         55666655 56677664 44444444 45677654
         55666655 56677664 44444444 45677654
         55666655 56677664 44444444 45677654
         55666655 56677664 44444444 45566654
         55566555 56666654 44444444 45566654
         55566555 45666654 44444444 45566654
         55566555 45566654 44444444 45566654
         55555555 45565554 44444444 44555544
         44555544 44566544 44444444 44455444
         44555544 45677654 44444444 43444434
         44555544 45677654 44444444 43444434
         45555554 45566554 44444444 44555544
         55665554 44555544 44444444 45677654
         56676554 45666554 44444444 56788765
         56676554 45676554 44444444 56788765
         56676554 45676554 44444444 56777765
         55666554 45676554 44444444 45666654
         45565554 45666554 44444444 45555554
         44555554 45565554 44444444 44555544
         44455554 45565554 44444444 44455444
         44455554 45555554 44444444 44455444
         45566555 55666655 44444444 45555554
         55666666 66777766 44444444 55555555"""


def shade(c, d):
    """Cloth and hair in the shade or in the light: pale and grey cloth keeps its own colour in the dark, where adult_heads.shade reddens it."""
    if d < 0 and max(c) - min(c) < 62 and max(c) > 60:
        k = 1.0 - (max(c) - min(c)) / 200.0
        dark = (0.855, 0.79 + 0.045 * k, 0.80 + 0.055 * k)
        return tuple(max(0, min(255, int(round(v * f ** -d)))) for v, f in zip(c, dark))
    return adult_heads.shade(c, d)


def grid(text, width):
    rows = np.array([int(c) for c in "".join(text.split())], float).reshape(24, -1)
    assert rows.shape[1] == width, rows.shape
    return (rows - 5) * 0.46


def torso_muscle():
    front, back, side = grid(CHEST, 8), grid(SPINE, 8), grid(RIBS, 8)
    return np.concatenate([side, front, front[:, ::-1], side[:, ::-1], back, back[:, ::-1]], 1)


MUSCLE = {"torso": torso_muscle(), "arm": grid(ARM, 28), "leg": grid(LEG, 32)}


class Man:
    """One man's sheet, and the shut eyes that go over it."""

    def __init__(self, seed, tone, hair, eyes, brawn=1.0):
        self.rng = random.Random(seed)
        self.tone, self.dye, self.eyes, self.brawn = tone, hair, eyes, brawn
        self.side, self.lid, self.sole = {}, {}, {}
        for part, (_, _, w, d, h) in PARTS.items():
            for layer in (0, 1):
                self.side[part, layer] = np.zeros((h * K, 2 * (w + d) * K, 4), np.uint8)
                self.lid[part, layer] = np.zeros((d * K, w * K, 4), np.uint8)
                self.sole[part, layer] = np.zeros((d * K, w * K, 4), np.uint8)
        self.waist = None  # the colour of the trousers
        self.one = {}  # what only one of the two limbs has: (part, layer, left) to paint on it after it is turned over
        self.bare()

    # --- painting ---
    @staticmethod
    def dyed(target, mask, colour, tone, kind=shade):
        """{colour} at {tone} steps wherever {mask} is."""
        steps = np.round(np.broadcast_to(np.asarray(tone, float), mask.shape) * 2) / 2
        for step in np.unique(steps[mask]):
            target[mask & (steps == step)] = tuple(kind(colour, float(step))) + (255,)

    def at(self, part):
        """The strip's columns and rows (pixels)."""
        h, w, _ = self.side[part, 0].shape
        y, x = np.mgrid[0:h, 0:w]
        return x, y

    def across(self, part):
        """How far (pixels) each column is from the middle of the front, or of the back; which of the two it is on."""
        x, _ = self.at(part)
        d, w = PARTS[part][3] * K, PARTS[part][2] * K
        front = (x >= d) & (x < d + w)
        back = x >= 2 * d + w
        return np.where(front, np.abs(x - (d + w / 2 - 0.5)), np.where(back, np.abs(x - (2 * d + w + w / 2 - 0.5)), 99.0)), front, back

    def drape(self, part, folds=6, seed=0, fall=0.8):
        """How cloth lies on a part: lighter above, darker below and round the sides, with folds."""
        x, y = self.at(part)
        h, w = x.shape
        d = 0.3 - fall * y / h
        off, front, back = self.across(part)
        d = d - np.where(front | back, np.clip(off - PARTS[part][2] * K * 0.32, 0, 9) * 0.14, 0.3)
        rng = random.Random(f"{self.rng.random()}{seed}")
        for _ in range(folds):
            at, top, long, lean = rng.randrange(w), rng.randrange(-2, h - 4), rng.randrange(4, 10), rng.choice((-0.5, -0.3, 0.0, 0.3, 0.5))
            for i in range(long):
                r = top + i
                if 0 <= r < h:
                    c = int(at + lean * i) % w
                    d[r, c] -= 0.75 if 0 < i < long - 1 else 0.4
                    d[r, (c + 1) % w] += 0.45
        return d

    def cloth(self, part, layer, mask, colour, folds=6, fit=0.0, extra=0.0, pattern=None, fall=0.8):
        """{colour} cloth on a part's strip; {fit} (0 to 1): how much of the muscle under it shows."""
        d = self.drape(part, folds, layer, fall) * (1.0 - 0.6 * fit) + extra
        if fit and part in MUSCLE:
            d = d + MUSCLE[part] * fit * self.brawn
        target = self.side[part, layer]
        self.dyed(target, mask, colour, d)
        if pattern:
            other, where, step = pattern(*self.at(part))
            self.dyed(target, mask & where, other if other else colour, d + step)

    def rim(self, part, layer, mask, colour, up=0.35):
        """A border inside {mask}'s cloth."""
        self.dyed(self.side[part, layer], mask, colour, self.drape(part, 0) * 0.6 + up)

    def ends(self, part, layer, colour, top=None, bottom=None):
        """The part's own top and bottom faces."""
        for tone, faces in ((top, self.lid), (bottom, self.sole)):
            if tone is not None:
                face = faces[part, layer]
                self.dyed(face, np.ones(face.shape[:2], bool), colour, tone)

    # --- the body ---
    def bare(self):
        for part in ("torso", "arm", "leg"):
            h, w, _ = self.side[part, 0].shape
            self.dyed(self.side[part, 0], np.ones((h, w), bool), self.tone, MUSCLE[part] * (0.45 + 0.55 * self.brawn) - 0.1, flesh)
            for faces, d in ((self.lid, 0.4), (self.sole, -0.9)):
                face = faces[part, 0]
                self.dyed(face, np.ones(face.shape[:2], bool), self.tone, d, flesh)

    def tattoo(self, colour, where="arm", kind=0, left=None):
        """Ink in the skin: bands and points down an arm, or a sun on the chest."""
        x, y = self.at("torso" if where != "arm" else "arm")
        if where == "arm":
            a = (y % 6 == 1) | ((y % 6 == 3) & (x % 4 < 2)) | ((y % 6 == 4) & (x % 4 == 1))
            b = ((x + y) % 5 == 0) | ((x - y) % 7 == 0)
            c = ((x // 2 + y // 3) % 3 == 0) & (y % 3 != 2)
            on = (a, b, c)[kind % 3] & (y > 1) & (y < (13 if kind % 2 else 20))
            part = "arm"
        else:
            off, front, back = self.across("torso")
            side = front if where == "chest" else back
            r = np.hypot(off, (y - 7) * 1.0)
            on = side & (((r > 3.2) & (r < 4.3)) | ((r > 5) & (r < 7) & ((x + 2 * y) % 4 == 0)) | (r < 1.2))
            part = "torso"
        def ink(target):
            old = target[on][:, :3].astype(float)
            target[on, :3] = np.round(old * 0.38 + np.array(colour) * 0.62).astype(np.uint8)
        if part == "arm" and left is not None:
            self.one.setdefault((part, 0, left), []).append(ink)
        else:
            ink(self.side[part, 0])

    def scar(self, where="chest"):
        """An old wound, paler than the skin, a deeper line under it."""
        cells = {"chest": [(11 + i, 4 + i // 1) for i in range(9)], "belly": [(19 - i, 13 + i // 2) for i in range(7)]}[where]
        for i, (x, y) in enumerate(cells):
            self.side["torso", 0][y, x] = tuple(flesh(mix(self.tone, (206, 96, 88), 0.42), 0.2)) + (255,)
            self.side["torso", 0][y + 1, x] = tuple(flesh(mix(self.tone, (150, 60, 60), 0.35), -0.8)) + (255,)

    # --- on the body itself ---
    def tank(self, c, neck=5, wide=4, to=24, fit=0.8):
        """A sleeveless shirt, close to the body."""
        x, y = self.at("torso")
        off, front, back = self.across("torso")
        cut = front & (y < neck) & (off < wide + 0.5 - y * 0.3) | back & (y < 3) & (off < wide)
        arms = (off > 90) & (y < 6) | (front | back) & (off > 6) & (y < 5)
        mask = ~cut & ~arms & (y < to)
        self.cloth("torso", 0, mask, c, 3, fit)
        edge = np.zeros_like(mask)
        edge[:-1] = mask[1:] & ~mask[:-1]
        self.dyed(self.side["torso", 0], edge, self.tone, -0.9, flesh)
        self.ends("torso", 0, c, None, -1.2)

    def tee(self, c, neck=3, wide=3, sleeves=9, fit=0.55, cuff=None, pattern=None, to=24, collar=None):
        """A shirt pulled on over the head; {neck}: how deep (pixels) it is open, {sleeves}: how far down the arm it comes."""
        x, y = self.at("torso")
        off, front, back = self.across("torso")
        cut = front & (y < neck) & (off < wide + 0.5 - (y * wide / max(1, neck)) * 0.6)
        self.cloth("torso", 0, ~cut & (y < to), c, 6, fit, pattern=pattern)
        under = np.zeros_like(cut)
        under[1:] = cut[:-1] & ~cut[1:]
        self.rim("torso", 0, under | (front & (y <= neck) & ~cut & (off < wide + 1.5 - (y * wide / max(1, neck)) * 0.6)), collar or c, 0.75 if collar is None else 0.3)
        self.ends("torso", 0, c, 0.2, -1.2)
        self.sleeve(0, c, sleeves, fit, cuff, pattern)

    def sleeve(self, layer, c, to, fit=0.4, cuff=None, pattern=None, folds=5):
        if to <= 0:
            return
        x, y = self.at("arm")
        self.cloth("arm", layer, y < to, c, folds, fit, pattern=pattern)
        self.dyed(self.side["arm", layer], (y >= to - 2) & (y < to), cuff or c, -0.2 if cuff else -0.7)
        self.dyed(self.side["arm", layer], y == to - 2, cuff or c, 0.6)
        if to < 24 and layer == 0:
            self.dyed(self.side["arm", 0], y == to, self.tone, -0.9, flesh)
        self.ends("arm", layer, c, 0.4, None if to < 24 else -1.0)

    def shirt(self, c, open=10, wide=3, sleeves=20, fit=0.35, cuff=None, pattern=None, to=24, collar=None):
        """A shirt with a collar, open as far down as {open}, {wide} to either side of the middle at the top."""
        x, y = self.at("torso")
        off, front, back = self.across("torso")
        reach = wide + 0.6 - y * (wide / max(1.0, open)) * 0.75
        cut = front & (y < open) & (off < reach)
        self.cloth("torso", 0, ~cut & (y < to), c, 7, fit, pattern=pattern)
        self.dyed(self.side["torso", 0], cut & (off > reach - 1.0), self.tone, -0.9, flesh)
        edge = front & (y < open) & (off >= reach) & (off < reach + 1.0)
        self.rim("torso", 0, edge, collar or c, 0.8)
        self.dyed(self.side["torso", 0], front & (y >= open) & (off < 1) & (x == 15) & (y < to), c, -0.9)
        for r in range(open + 2, to, 4):
            self.side["torso", 0][r, 16] = tuple(shade(c, -2.4)) + (255,)
        self.rim("torso", 1, (y < 2) & ~(front & (off < reach + 0.5)), collar or c, 0.5)
        self.ends("torso", 0, c, 0.2, -1.2)
        self.sleeve(0, c, sleeves, fit, cuff, pattern)

    def robe(self, c, trim, deep=15, sleeves=16, off_shoulder=0, pattern=None):
        """Crossed over the chest, held by a sash; {off_shoulder}: one arm out of it."""
        x, y = self.at("torso")
        off, front, back = self.across("torso")
        left, right = 15.5 + 4.0 - y * 5.5 / deep, 15.5 - 4.0 + y * 1.9 / deep
        cut = front & (x > right) & (x < left) & (y < deep)
        mask = ~cut
        if off_shoulder:
            line = 2 + (x - 6) * 0.75
            gone = (x >= 0) & (x < 26) & (y < np.where(x < 6, 17, 17 - (x - 6) * 0.85)) | (x >= 38) & (y < (x - 38) * 1.6 + 1)
            mask = mask & ~gone
            hem = np.zeros_like(mask)
            hem[1:] = ~mask[:-1] & mask[1:]
            self.cloth("torso", 0, mask, c, 8, 0.1, pattern=pattern)
            self.rim("torso", 0, hem | np.roll(hem, 1, 0) & mask, trim)
        else:
            self.cloth("torso", 0, mask, c, 8, 0.1, pattern=pattern)
            self.rim("torso", 0, front & (y < deep + 1) & ((x >= left) & (x < left + 2) | (x <= right) & (x > right - 2)), trim)
            self.rim("torso", 1, (y < 2) & back & (off < 5), trim)
        self.ends("torso", 0, c, 0.2 if not off_shoulder else None, -1.2)
        strip = self.side["arm", 1]
        ax, ay = self.at("arm")
        self.cloth("arm", 1, ay < sleeves, c, 6, 0.0, pattern=pattern)
        self.dyed(strip, (ay >= sleeves - 2) & (ay < sleeves), trim, 0.0)
        self.ends("arm", 1, c, 0.3)
        self.cloth("arm", 0, ay < sleeves - 3, c, 0, 0.0, -1.4)
        if off_shoulder:
            def none(target):
                target[...] = 0
            def skin(target):
                self.dyed(target, np.ones(target.shape[:2], bool), self.tone, MUSCLE["arm"] * (0.45 + 0.55 * self.brawn) - 0.1, flesh)
            self.one.setdefault(("arm", 1, False), []).append(none)
            self.one.setdefault(("arm", 0, False), []).append(skin)
            self.bare_top = True

    def wrap(self, part, frm, to, c, layer=0, slant=2):
        """Bandages wound round a part."""
        x, y = self.at(part)
        mask = (y >= frm) & (y < to)
        line = (y + (x // 3) % slant) % 3
        self.dyed(self.side[part, layer], mask, c, np.where(line == 0, -0.9, np.where(line == 1, 0.45, 0.0)) - 0.2)

    def trousers(self, c, to=24, fit=0.25, stripe=None, patch=None, pattern=None, folds=7):
        x, y = self.at("leg")
        self.cloth("leg", 0, y < to, c, folds, fit, pattern=pattern, fall=0.9)
        self.dyed(self.side["leg", 0], (x >= 16) & (x < 24) & (y < to), c, -0.9)
        self.dyed(self.side["leg", 0], (y < to) & (y > 1) & (x == 7), c, -0.6)  # the seam
        if stripe:
            self.rim("leg", 0, (x >= 3) & (x < 5) & (y < to), stripe, 0.2)
        if patch:
            self.dyed(self.side["leg", 0], (x >= 9) & (x < 13) & (y >= 9) & (y < 13), patch, np.where((x == 9) | (y == 9), -0.8, 0.1))
        if to < 24:
            self.dyed(self.side["leg", 0], y == to - 1, c, 0.4)
            self.dyed(self.side["leg", 0], y == to, self.tone, -0.9, flesh)
        self.waist = c
        tx, ty = self.at("torso")
        self.cloth("torso", 0, ty >= 20, c, 0, 0.0, 0.3)
        self.ends("torso", 0, c, None, -1.4)
        self.ends("leg", 0, c, -0.6)

    def torn(self, c):
        """Holes at the knees, threads across them."""
        for x, y in ((9, 9), (10, 9), (11, 9), (12, 9), (10, 11), (11, 11), (12, 11), (9, 14), (10, 14), (11, 14)):
            self.side["leg", 0][y, x] = tuple(flesh(self.tone, -0.6)) + (255,)
        for x, y in ((9, 10), (10, 10), (11, 10), (12, 10)):
            self.side["leg", 0][y, x] = tuple(shade(c, 1.2)) + (255,)

    def hakama(self, c, to=20, trim=None):
        """Wide pleated trousers, on both layers."""
        x, y = self.at("leg")
        pleat = np.where(x % 4 == 0, -1.0, np.where(x % 4 == 1, 0.5, 0.0)) * np.clip(y / 5.0, 0.2, 1.0)
        self.cloth("leg", 0, y < to, c, 2, 0.0, pleat - 0.3)
        self.cloth("leg", 1, y < to, c, 3, 0.0, pleat)
        self.dyed(self.side["leg", 1], (y >= to - 1) & (y < to), trim or c, -0.4)
        self.waist = c
        tx, ty = self.at("torso")
        self.cloth("torso", 0, ty >= 18, c, 0, 0.0, 0.2)
        self.ends("torso", 0, c, None, -1.4)
        self.ends("leg", 0, c, -0.6)

    def boots(self, c, frm=14, cuff=None, laces=None, straps=None):
        x, y = self.at("leg")
        d = np.where(y >= 22, -0.9, 0.35 - (y - frm) * 0.09) - np.where((x >= 16) & (x < 24), 0.5, 0.0)
        d = d + np.where((x >= 8) & (x < 16) & (y >= 19) & (y < 22), 0.5, 0.0)
        self.dyed(self.side["leg", 0], y >= frm, c, d)
        if laces:
            self.dyed(self.side["leg", 0], (x >= 10) & (x < 14) & (y >= frm + 1) & (y < 20) & (y % 2 == 1), laces, np.where((x == 10) | (x == 13), -0.9, 0.2))
        self.dyed(self.side["leg", 0], y == frm - 1, c, -2.0)
        if cuff:
            self.rim("leg", 1, (y >= frm - 2) & (y < frm + 2), cuff, 0.1)
            self.dyed(self.side["leg", 1], y == frm + 1, cuff, -0.8)
        if straps:
            for r in (frm + 3, 20):
                self.rim("leg", 1, (y == r) | (y == r - 1) & (x == 4), straps, 0.1)
        self.ends("leg", 0, c, None, -1.6)

    def sandals(self, c, wraps=None):
        x, y = self.at("leg")
        if wraps:
            self.wrap("leg", 14, 22, wraps)
        self.dyed(self.side["leg", 0], y == 23, c, -0.4)
        self.dyed(self.side["leg", 0], (y == 21) & (x >= 8) & (x < 16) | (y == 22) & ((x == 9) | (x == 14) | (x < 8) & (x > 4)), c, 0.1)
        self.ends("leg", 0, c, None, -1.2)

    # --- over it ---
    def vest(self, c, trim=None, gap=4, to=22, lapel=0, pattern=None, folds=4):
        """No sleeves, open in front {gap} to either side of the middle."""
        x, y = self.at("torso")
        off, front, back = self.across("torso")
        edge = gap + 0.6 + np.clip(4 - y, 0, 4) * 0.35
        mask = ~(front & (off < edge)) & (y < to) & ~((off > 90) & (y < 5))
        self.cloth("torso", 1, mask, c, folds, 0.25, pattern=pattern)
        if trim:
            self.rim("torso", 1, mask & (front & (off < edge + 1) | (y == to - 1)), trim, 0.2)
        if lapel:
            self.rim("torso", 1, mask & front & (y < 9) & (off < edge + 3 - y * 0.3), lapel, 0.1)
        shade_in = front & (off < edge) & (off >= edge - 1) & (y < to)
        self.deepen("torso", shade_in)
        self.dyed(self.lid["torso", 1], self.shoulders(4), c, 0.3)

    @staticmethod
    def shoulders(gap):
        y, x = np.mgrid[0:8, 0:16]
        return np.abs(x - 7.5) > gap

    def deepen(self, part, mask, k=0.72):
        """A shadow on what is painted already."""
        target = self.side[part, 0]
        target[mask, :3] = np.round(target[mask][:, :3] * np.array([k, k * 0.97, k * 1.02])).astype(np.uint8)

    def coat(self, c, trim=None, gap=4, tails=16, sleeves=23, lapel=None, buttons=None, cuff=None, collar=None, lining=None, pattern=None,
             ragged=False, belted=None, loose=False):
        """A long coat, open in front; {tails}: how far it falls down the legs (pixels). {loose}: over the shoulders, the arms out of it."""
        x, y = self.at("torso")
        off, front, back = self.across("torso")
        edge = gap + 0.6 - np.clip(y - 8, 0, 16) * 0.04
        mask = ~(front & (off < edge))
        self.cloth("torso", 1, mask, c, 7, 0.15, pattern=pattern)
        self.deepen("torso", front & (off < edge) & (off >= edge - 1.4))
        if lapel:
            self.rim("torso", 1, mask & front & (y < 13) & (off < edge + 4 - y * 0.3), lapel, 0.15)
            self.dyed(self.side["torso", 1], mask & front & (y < 13) & (np.abs(off - (edge + 4 - y * 0.3)) < 0.5), c, -1.6)
        if trim:
            self.rim("torso", 1, mask & front & (off < edge + 1), trim, 0.2)
        if collar:
            self.rim("torso", 1, (y < 3) & ~(front & (off < edge)), collar, 0.4)
            self.dyed(self.side["torso", 1], (y == 3) & ~(front & (off < edge)), c, -1.4)
        if buttons:
            for r in range(8, 24, 4):
                for col in (10, 21):
                    self.side["torso", 1][r, col] = tuple(buttons) + (255,)
                    self.side["torso", 1][r + 1, col] = tuple(shade(buttons, -1.6)) + (255,)
        self.dyed(self.side["torso", 1], back & (off < 1) & (x == 40) & (y > 6), c, -0.9)
        if belted:
            self.rim("torso", 1, mask & (y >= 18) & (y < 20), belted, 0.0)
        self.dyed(self.lid["torso", 1], self.shoulders(3), c, 0.4)
        if sleeves and not loose:
            self.sleeve(1, c, sleeves, 0.0, cuff, pattern, 7)
            ax, ay = self.at("arm")
            self.cloth("arm", 0, ay < sleeves - 1, c, 0, 0.0, -1.2)
            if cuff:
                self.rim("arm", 1, (ay >= sleeves - 5) & (ay < sleeves), cuff, 0.1)
                self.dyed(self.side["arm", 1], ay == sleeves - 6, c, -1.0)
        if tails:
            lx, ly = self.at("leg")
            # open in front: from the outer edge of the front a few columns in, round the side and the back
            on = (lx < 8 + max(1, 4 - gap // 2)) | (lx >= 24)
            hem = tails - (np.array([(i * 7) % 5 for i in range(32)])[lx] if ragged else 0)
            on = on & (ly < hem)
            self.cloth("leg", 1, on, c, 6, 0.0, -0.15, pattern=pattern)
            if trim:
                self.rim("leg", 1, on & ((lx == 8 + max(1, 4 - gap // 2) - 1) | (ly >= tails - 1) & (not ragged)), trim, 0.1)
            if lining:
                self.dyed(self.side["leg", 1], (lx >= 22) & (lx < 24) & (ly < hem), lining, -0.6)

    def cloak(self, c, trim=None, to=20, arms=14, ragged=True, clasp=None, hood=False):
        """Over the shoulders and round the body, its hem uneven."""
        for part, reach in (("torso", to), ("arm", arms)):
            x, y = self.at(part)
            off, front, back = self.across(part)
            hem = reach - (np.array([(i * 5 + i // 3) % 4 for i in range(x.shape[1])])[x] if ragged else 0)
            mask = (y < hem)
            if part == "torso":
                mask = mask & ~(front & (off < (y - 5) * 0.35)) & ~(front & (y < 2) & (off < 3))
                reach_back = back
                mask = mask | back
            self.cloth(part, 1, mask, c, 9, 0.0, pattern=None)
            low = np.zeros_like(mask)
            low[:-1] = mask[:-1] & ~mask[1:]
            self.dyed(self.side[part, 1], low, trim or c, 0.2 if trim else -1.0)
            self.deepen(part, np.roll(low, 1, 0) & ~mask, 0.7)
        self.dyed(self.lid["torso", 1], np.ones((8, 16), bool), c, 0.4)
        self.dyed(self.lid["arm", 1], np.ones((8, 6), bool), c, 0.4)
        if clasp:
            for i, x in enumerate((14, 15, 16, 17)):
                self.side["torso", 1][3, x] = tuple(shade(clasp, 0.4 - 0.4 * i)) + (255,)

    def cape(self, c, trim=None, to=24, tails=18, lining=None):
        """Down the back from the shoulders."""
        x, y = self.at("torso")
        off, front, back = self.across("torso")
        mask = back | (x < 3) & (y < 24) | (x >= 29) & (x < 32) | (y < 4) & ~(front & (off < 3))
        self.cloth("torso", 1, mask, c, 8, 0.0)
        lx, ly = self.at("leg")
        self.cloth("leg", 1, (lx >= 24) & (ly < tails) | (lx < 2) & (ly < tails), c, 5, 0.0, -0.2)
        ax, ay = self.at("arm")
        self.cloth("arm", 1, ((ax >= 22) | (ax < 3)) & (ay < 24) | (ay < 4), c, 4, 0.0)
        self.dyed(self.lid["arm", 1], np.ones((8, 6), bool), c, 0.4)
        self.dyed(self.lid["torso", 1], np.ones((8, 16), bool), c, 0.4)
        if trim:
            self.rim("torso", 1, mask & (y == 3) & (front | (off > 90)), trim, 0.2)
            self.rim("arm", 1, (ay == 3), trim, 0.2)
            self.rim("leg", 1, (lx >= 24) & (ly >= tails - 2) & (ly < tails), trim, 0.0)

    def fur(self, c, rows=5):
        """A thick collar over the shoulders, its tufts of different lengths."""
        for part in ("torso", "arm"):
            x, y = self.at(part)
            off, front, back = self.across(part)
            length = rows - 1 + np.array([(i * 7 + i // 2) % 3 for i in range(x.shape[1])])[x]
            mask = (y < length) & ~((part == "torso") & front & (off < 3 - y * 0.2))
            tone = np.where((x * 3 + y * 5) % 7 < 2, -1.0, np.where((x + y * 2) % 5 == 0, 0.9, 0.1)) - y * 0.12
            self.dyed(self.side[part, 1], mask, c, tone)
        for part, shape in (("torso", (8, 16)), ("arm", (8, 6))):
            y, x = np.mgrid[0:shape[0], 0:shape[1]]
            self.dyed(self.lid[part, 1], (np.abs(x - 7.5) > 3.6) | (part == "arm"), c, np.where((x * 3 + y * 5) % 7 < 2, -0.8, 0.5))

    def tucked(self, row):
        """What is worn above goes into the trousers: from {row} down they are seen."""
        if self.waist:
            self.cloth("torso", 0, self.at("torso")[1] >= row, self.waist, 0, 0.0, 0.3)

    def belt(self, c, buckle=None, row=19, pouch=None):
        self.tucked(row + 2)
        x, y = self.at("torso")
        self.dyed(self.side["torso", 0], (y >= row) & (y < row + 2), c, np.where(y == row, 0.5, -0.5))
        self.deepen("torso", y == row + 2, 0.8)
        if buckle:
            self.dyed(self.side["torso", 0], (y >= row) & (y < row + 2) & (x >= 14) & (x < 18), buckle, np.where((x + y) % 2 == 0, 0.6, -0.3))
        if pouch:
            self.dyed(self.side["torso", 1], (x >= 24) & (x < 30) & (y >= row + 1) & (y < 24), pouch, np.where(y == row + 1, 0.5, np.where(y == row + 3, -1.0, -0.2)))

    def sash(self, c, tail=10, row=17, rows=4):
        self.tucked(row + rows)
        x, y = self.at("torso")
        self.dyed(self.side["torso", 0], (y >= row) & (y < row + rows), c, np.where((y - row + x // 5) % 3 == 0, -0.8, 0.2))
        self.deepen("torso", y == row + rows, 0.8)
        if tail:
            lx, ly = self.at("leg")
            def hang(target):
                self.dyed(target, (lx >= 10) & (lx < 13) & (ly < tail - (lx - 10)), c, np.where(lx == 12, -0.9, 0.1) - ly * 0.04)
            self.one.setdefault(("leg", 1, True), []).append(hang)
            self.dyed(self.side["torso", 1], (x >= 18) & (x < 22) & (y >= row) & (y < 24), c, np.where((x == 21) | (y == row + 2), -0.8, 0.3))

    def strap(self, c, buckle=None, both=False, layer=1):
        """A strap from the shoulder to the hip, front and back; {both}: crossed with another."""
        x, y = self.at("torso")
        off, front, back = self.across("torso")
        for turned in ((False, True) if both else (False,)):
            along = (x - 8) if not turned else (23 - x)
            behind = (47 - x) if not turned else (x - 32)
            line = np.where(front, along - y * 0.7, np.where(back, behind - y * 0.7, 99))
            on = (line >= -0.5) & (line < 2.5) & (y < 23)
            self.dyed(self.side["torso", layer], on, c, np.where(line < 0.5, 0.6, np.where(line >= 1.5, -0.8, -0.1)))
            shadow = (line >= 2.5) & (line < 3.5) & (y < 23)
            self.deepen("torso", shadow, 0.82)
        if buckle:
            for r, col in ((9, 14), (9, 15), (10, 14), (10, 15), (9, 16), (10, 16)) if both else ((7, 13), (7, 14), (8, 13), (8, 14)):
                self.side["torso", layer][r, col] = tuple(shade(buckle, 0.4 if r in (7, 9) else -0.8)) + (255,)

    def braces(self, c):
        x, y = self.at("torso")
        off, front, back = self.across("torso")
        self.dyed(self.side["torso", 0], (front | back) & (off > 3.6) & (off < 5.6) & (y < 20), c, np.where(off < 4.6, 0.3, -0.6))

    def apron(self, c, bib=6, legs=10, pocket=True):
        x, y = self.at("torso")
        off, front, back = self.across("torso")
        self.cloth("torso", 1, front & (y >= bib) & (off < 6.6) | front & (y < bib) & (off > 3) & (off < 4.6), c, 5, 0.1)
        self.rim("torso", 1, front & (y == bib) & (off < 6.6), c, 0.8)
        self.rim("torso", 1, (y >= 17) & (y < 19) & ~front, c, -0.4)
        lx, ly = self.at("leg")
        self.cloth("leg", 1, (lx >= 8) & (lx < 16) & (ly < legs) | (lx >= 6) & (lx < 8) & (ly < legs - 2), c, 3, 0.0, -0.1)
        self.dyed(self.side["leg", 1], (lx >= 8) & (lx < 16) & (ly == legs - 1), c, -0.9)
        if pocket:
            self.dyed(self.side["torso", 1], front & (y == 18) & (off < 4), c, -1.2)

    def gloves(self, c, frm=18, fingers=True, cuff=None):
        x, y = self.at("arm")
        self.dyed(self.side["arm", 0], (y >= frm) & (y < (24 if fingers else 22)), c, 0.2 + MUSCLE["arm"] * 0.7)
        self.dyed(self.side["arm", 0], y == frm, cuff or c, 0.6)
        if fingers:
            self.ends("arm", 0, c, None, -1.0)

    def bracers(self, c, frm=14, to=21, stud=None):
        x, y = self.at("arm")
        self.dyed(self.side["arm", 1], (y >= frm) & (y < to), c, np.where(y == frm, 0.7, np.where(y == to - 1, -1.0, MUSCLE["arm"] * 0.6)))
        for r in (frm + 2, to - 3):
            self.dyed(self.side["arm", 1], (y == r) & (x % 2 == 0), stud or c, 0.6 if stud else -1.0)

    def pauldron(self, c, trim=None, left=True):
        x, y = self.at("arm")
        def plate(target):
            self.dyed(target, (y < 8) & ((x < 14) | (x >= 22)), c, np.where(y % 4 == 3, -1.4, 0.7 - (y % 4) * 0.4) - np.where((x >= 8), 0.3, 0.0))
            if trim:
                self.dyed(target, (y == 7) & ((x < 14) | (x >= 22)), trim, 0.1)
        self.one.setdefault(("arm", 1, left), []).append(plate)

    def necklace(self, c, gem=None, drop=5):
        for i, (x, y) in enumerate(((11, 0), (11, 1), (12, 2), (12, 3), (13, 4), (14, 5), (15, 6))[:drop + 2]):
            for col in (x, 31 - x):
                self.side["torso", 0][y, col] = tuple(shade(c, 0.4 if i % 2 else -0.7)) + (255,)
        if gem:
            for x, y, d in ((15, 6, 0.8), (16, 6, 0.0), (15, 7, -0.2), (16, 7, -1.0)):
                self.side["torso", 0][y, x] = tuple(shade(gem, d)) + (255,)

    def scarf(self, c, tail=12, rows=4, stripe=None):
        x, y = self.at("torso")
        off, front, back = self.across("torso")
        self.dyed(self.side["torso", 1], (y < rows) & (off < 7), c, np.where((x + 2 * y) % 5 == 0, -1.0, 0.35 - y * 0.2))
        self.dyed(self.lid["torso", 1], np.ones((8, 16), bool) & ~self.shoulders(6), c, 0.3)
        self.dyed(self.side["head", 1], (self.at("head")[1] >= 14), c, np.where((self.at("head")[0]) % 6 == 0, -1.0, 0.2))
        if tail:
            on = back & (x >= 34) & (x < 38) & (y >= rows - 1) & (y < rows + tail)
            self.dyed(self.side["torso", 1], on, c, np.where(x == 37, -0.9, 0.2) - (y - rows) * 0.04)
            if stripe:
                self.dyed(self.side["torso", 1], on & (y >= rows + tail - 3) & (y < rows + tail - 1), stripe, 0.0)

    def tie(self, c):
        for y in range(3, 17):
            for x in ((15, 16) if y < 14 else (14, 15, 16, 17) if y < 16 else (15, 16)):
                self.side["torso", 0][y, x] = tuple(shade(c, 0.3 if x < 16 else -0.7)) + (255,)

    def pads(self, c):
        """Leather at the knees."""
        x, y = self.at("leg")
        self.dyed(self.side["leg", 1], (x >= 8) & (x < 16) & (y >= 8) & (y < 14), c, np.where(y == 8, 0.7, np.where(y == 13, -1.0, 0.0)))
        self.dyed(self.side["leg", 1], ((y == 9) | (y == 12)) & ((x < 8) | (x >= 16)), c, -0.6)

    def holster(self, c, metal, left=False):
        x, y = self.at("leg")
        def on(target):
            self.dyed(target, (y == 5) | (y == 9), c, -0.3)
            self.dyed(target, (x >= 2) & (x < 7) & (y >= 2) & (y < 11), c, np.where(x == 2, 0.6, 0.0) - np.where(y == 10, 0.9, 0.0))
            self.dyed(target, (x >= 3) & (x < 6) & (y >= 1) & (y < 4), metal, np.where(x == 3, 0.5, -0.4))
        self.one.setdefault(("leg", 1, left), []).append(on)

    def epaulettes(self, c):
        x, y = self.at("arm")
        self.dyed(self.side["arm", 1], (y < 2) | (y < 5) & (x % 2 == 0), c, np.where(y < 2, 0.5, -0.4 - y * 0.1))
        self.dyed(self.lid["arm", 1], np.ones((8, 6), bool), c, 0.4)


# The cuts. For each of the head's sides, how far down (units, 8 the chin) the hair comes at points along it: the side from the face's edge to
# the back, the front from the temple by one eye to the other, the back from side to side; how far a lock's length strays from it, how its
# locks lean, and what else it has:
# shaved: cropped close at the sides; sleek: nothing stands off it; mane: on down the back (units); bun, tail; parted: where; wild: how much of the
# crown stands up.
CUTS = {
    "messy": dict(front=(4.4, 3.4, 4.2, 3.0, 4.0, 3.4, 4.4), side=(5.0, 4.2, 5.4), back=(6.0, 6.6, 6.2, 6.6, 6.0), stray=1.0, lean=0.35, wild=3),
    "curtain": dict(front=(6.4, 4.6, 2.4, 0.8, 2.4, 4.6, 6.4), side=(5.6, 4.6, 6.0), back=(6.6, 7.0, 6.8, 7.0, 6.6), stray=0.5, lean=0.0, wild=1, parted=8),
    "wolf": dict(front=(5.0, 3.6, 3.0, 3.8, 3.0, 3.8, 5.4), side=(6.6, 5.6, 8.0), back=(8.0,) * 5, stray=1.0, lean=0.2, wild=3, mane=(2.0, 3.2, 2.4)),
    "swept": dict(front=(2.0, 2.4, 2.8, 3.4, 4.2, 5.0, 5.8), side=(4.6, 3.8, 5.0), back=(5.6, 6.0, 5.8, 6.0, 5.6), stray=0.6, lean=-0.8, wild=1),
    "undercut": dict(front=(1.0, 1.6, 2.6, 3.4, 4.2, 4.6, 4.8), side=(2.4, 2.0, 2.2), back=(2.6, 2.8, 2.6, 2.8, 2.6), stray=0.6, lean=-0.9, wild=2, shaved=True),
    "spikes": dict(front=(3.4, 2.0, 3.6, 1.6, 3.4, 2.0, 3.4), side=(4.6, 3.8, 5.2), back=(5.6, 6.6, 5.6, 6.6, 5.6), stray=1.2, lean=0.0, wild=6),
    "back": dict(front=(3.0, 2.2, 1.9, 1.7, 1.9, 2.2, 3.0), side=(3.6, 3.2, 5.6), back=(6.4, 6.8, 6.8, 6.8, 6.4), stray=0.4, lean=0.0, wild=0, sleek=True),
    "long": dict(front=(7.2, 4.2, 1.8, 0.8, 1.6, 3.8, 7.2), side=(8.0, 8.0, 8.0), back=(8.0,) * 5, stray=0.4, lean=0.0, wild=1, parted=7, mane=(5.0, 7.0, 6.0), falls=4),
    "tied": dict(front=(4.4, 2.8, 2.2, 1.7, 2.0, 2.8, 5.2), side=(3.8, 3.0, 4.6), back=(5.0, 5.4, 5.6, 5.4, 5.0), stray=0.5, lean=0.0, wild=0, sleek=True, tail=9),
    "knot": dict(front=(2.6, 2.0, 1.8, 1.6, 1.8, 2.0, 2.6), side=(2.6, 2.4, 3.0), back=(3.6, 3.8, 4.0, 3.8, 3.6), stray=0.3, lean=0.0, wild=0, sleek=True, bun=True, shaved=True),
    "curls": dict(front=(4.0, 3.2, 3.8, 3.0, 3.8, 3.2, 4.0), side=(5.2, 4.8, 5.6), back=(6.2, 6.8, 6.4, 6.8, 6.2), stray=0.8, lean=0.0, wild=4, curl=True),
    "crop": dict(front=(2.8, 2.2, 2.6, 2.1, 2.6, 2.2, 2.8), side=(2.8, 2.4, 3.2), back=(4.0, 4.2, 4.2, 4.2, 4.0), stray=0.4, lean=0.2, wild=0, sleek=True, shaved=True),
    "locs": dict(front=(5.4, 3.6, 4.6, 2.6, 4.4, 3.4, 5.6), side=(7.4, 7.0, 8.0), back=(8.0,) * 5, stray=1.0, lean=0.0, wild=2, rope=True, mane=(2.5, 4.0, 3.0)),
    "fringe": dict(front=(5.6, 4.6, 4.4, 4.8, 4.2, 4.6, 5.6), side=(6.0, 5.2, 6.2), back=(6.8, 7.0, 7.0, 7.0, 6.8), stray=0.5, lean=0.15, wild=1),
    "crest": dict(front=(0.0, 0.6, 2.6, 3.6, 3.0, 0.6, 0.0), side=(1.2, 1.0, 1.0), back=(1.0, 2.0, 6.6, 2.0, 1.0), stray=0.8, lean=0.0, wild=4, shaved=True, crest=True),
    "bald": dict(front=(0,) * 7, side=(0, 0, 0), back=(0,) * 5, stray=0.0, lean=0.0, wild=0, sleek=True),
}


def spread(points, n):
    return np.interp(np.linspace(0, len(points) - 1, n), range(len(points)), points)


class Head(Man):
    """... and his head."""

    def hair(self, cut, tips=None, streak=None, flat=0):
        """{flat}: this many rows of the crown lie under a hat."""
        how = CUTS[cut]
        self.cut = how
        self.front = spread(how["front"], 16) * K
        rng = random.Random(self.rng.random())
        hem = np.concatenate([spread(how["side"][::-1], 16), spread(how["front"], 16), spread(how["side"], 16), spread(how["back"], 16)]) * K
        x, y = self.at("head")
        self.dyed(self.side["head", 0], np.ones(x.shape, bool), self.tone, self.jaw(x, y), flesh)
        for faces, d in ((self.lid, 0.3), (self.sole, -1.0)):
            face = faces["head", 0]
            self.dyed(face, np.ones(face.shape[:2], bool), self.tone, d, flesh)
        if cut == "bald":
            self.dyed(self.side["head", 0], (y < 7) & ((x < 16) | (x >= 32)), mix(self.tone, shade(self.dye, -1), 0.16), -0.1, flesh)
            face = self.lid["head", 0]
            self.dyed(face, np.ones(face.shape[:2], bool), mix(self.tone, shade(self.dye, -1), 0.1), 0.4, flesh)
            self.ears()
            return
        if how.get("shaved"):
            down = np.concatenate([spread((9.5, 7.5, 8.5), 16), np.zeros(16), spread((8.5, 7.5, 9.5), 16), spread((9.5, 10, 10.5, 10, 9.5), 16)])
            crop = y < down[x]
            fade = np.clip((down[x] - y) / 5.0, 0.25, 0.8)
            for step in np.unique(np.round(fade[crop] * 5) / 5):
                on = crop & (np.round(fade * 5) / 5 == step)
                self.dyed(self.side["head", 0], on, mix(self.tone, shade(self.dye, -1.2), float(step)), np.where((x + y * 3) % 4 == 0, -0.4, 0.1), flesh)
        # the locks, from three to five pixels wide, each to its own length, narrower towards its tip
        locks, at = [], 0
        while at < 64:
            wide = min(64 - at, rng.choice((3, 3, 4, 4, 5)) if not how.get("rope") else 2 + at % 2)
            locks.append((at, wide, (rng.random() - 0.5) * 2 * how["stray"] * K, rng.choice((-0.55, -0.2, 0.0, 0.2, 0.45)), rng.random() < 0.2))
            at += wide
        which = np.zeros(64, int)
        for i, (a, w, *_rest) in enumerate(locks):
            which[a:a + w] = i
        for layer in (0, 1):
            if how.get("sleek") and layer == 1:
                continue
            target = self.side["head", layer]
            for col in range(64):
                for row in range(16):
                    lean = how["lean"] if 16 <= col < 32 else how["lean"] * 0.4 * (1 if col < 32 else -1)
                    root = int(round(col - lean * row)) % 64
                    a, w, stray, tone, lit = locks[which[root]]
                    i = root - a
                    taper = abs(i - (w - 1) / 2) * (1.5 if not how.get("rope") else 0.5)
                    end = hem[col] + (0 if hem[col] >= 16 else stray - taper) - (0 if layer else 1.0)
                    if hem[col] < 0.6 or row >= end:
                        continue
                    d = tone + (0.35 if i == 0 else -0.55 if i == w - 1 else 0.0)
                    shine = row - 3.2 - 1.2 * np.sin(root * 0.55)
                    d += 0.95 * max(0.0, 1.0 - abs(shine) / 1.6) - 0.055 * row
                    if end - row < 2.2 and hem[col] < 16:
                        d -= 0.35
                    if how.get("curl"):
                        d += (0.7, 0.0, -0.9, -0.2)[(root + row * 2 + (row // 3) * 2) % 4]
                    if how.get("rope"):
                        d += -0.8 if (row + root // 2) % 3 == 0 else 0.2
                    if layer == 0:
                        d -= 0.9
                    colour = self.dye
                    if tips and end - row < 4.5:
                        colour = tips
                    if streak and lit:
                        colour = streak
                    target[row, col] = tuple(shade(colour, round(max(-3.0, min(1.6, d)) * 2) / 2)) + (255,)
        self.crown(how, locks, which, rng, flat, streak)
        if how["side"][1] < 4.2:
            self.ears()
        if how.get("mane"):
            self.mane(how, rng, tips)
        if how.get("tail"):
            self.tail(how["tail"], rng)

    def jaw(self, x, y):
        """The skin of the head: the shade of the hair on the brow, the cheeks' and the jaw's edges."""
        d = np.zeros(x.shape)
        face = (x >= 16) & (x < 32)
        edge = np.minimum(np.abs(x - 16), np.abs(x - 31))
        d -= np.where(face & (edge < 2), 0.5, 0.0) + np.where(face & (y >= 14), 0.45, 0.0) + np.where(face & (y >= 14) & (edge < 4), 0.45, 0.0)
        d -= np.where(~face, 0.45, 0.0) + np.where(~face & (y > 12), 0.35, 0.0)
        return d

    def crown(self, how, locks, which, rng, flat, streak):
        y, x = np.mgrid[0:16, 0:16]
        cx, cy = (how.get("parted", 8) - 0.5, 4.0)
        turn = np.arctan2(y - cy, (x - cx) * 1.1)
        spoke = ((turn + np.pi) / (2 * np.pi) * 22).astype(int)
        tones = np.array([rng.choice((-0.5, -0.2, 0.0, 0.25, 0.5)) for _ in range(23)])
        r = np.hypot(x - cx, y - cy)
        d = tones[spoke] + np.where(np.abs(r - 5.5) < 1.2, 0.6, 0.0) - np.where(r < 1.4, 1.0, 0.0)
        if how.get("parted"):
            d = np.where((np.abs(x - cx) < 0.8) & (y > 3), -1.4, d)
        if how.get("curl"):
            d = d + np.array([0.6, 0.0, -0.8, -0.2])[(x + y * 2) % 4]
        every = np.ones((16, 16), bool)
        if how.get("crest"):
            on = np.abs(x - 7.5) < 3
            face = self.lid["head", 0]
            self.dyed(face, every, mix(self.tone, shade(self.dye, -1.2), 0.5), 0.1, flesh)
            self.dyed(face, on, self.dye, d)
            self.dyed(self.lid["head", 1], on, self.dye, d + 0.3)
        else:
            self.dyed(self.lid["head", 0], every, self.dye, d - 0.5)
            if not how.get("sleek"):
                # the outer layer's rim broken by the gaps between the locks, so that the head is no box
                rim = np.minimum(np.minimum(x, 15 - x), np.minimum(y, 15 - y))
                gaps = np.zeros((16, 16), bool)
                for _ in range(2 + how["wild"] * 2):
                    a, b = rng.randrange(2, 13), rng.randrange(4)
                    long = rng.choice((1, 2, 2, 3)) if how["wild"] > 1 else 1
                    for i in range(2):
                        for j in range(long):
                            p = (j, a + i) if b == 0 else (15 - j, a + i) if b == 1 else (a + i, j) if b == 2 else (a + i, 15 - j)
                            gaps[min(15, p[0]), min(15, p[1])] = True
                    if long > 1 or how["wild"] > 1:  # and on down the side it opens on
                        col = {0: 48 + 15 - a, 1: 16 + a, 2: a, 3: 32 + 15 - a}[b]
                        for i in range(2):
                            c = col - i if b in (0, 3) else col + i
                            if long > 1 and flat == 0:
                                self.side["head", 1][:rng.choice((1, 2)), min(63, max(0, c))] = 0
                on = ~gaps
                self.dyed(self.lid["head", 1], on, self.dye, d + np.where(rim == 0, -0.2, 0.15))
        if how.get("bun"):
            for face in (self.lid["head", 1],):
                r = np.hypot(x - 7.5, y - 5.5)
                self.dyed(face, r < 4.3, self.dye, np.where(r > 3.2, -1.4, np.where((x + y) % 3 == 0, -0.5, 0.6)))
            bx, by = self.at("head")
            self.dyed(self.side["head", 1], (by < 2) & (np.abs(bx - 55.5) < 3.6), self.dye, np.where(by == 1, -0.8, 0.4))

    def mane(self, how, rng, tips):
        """On down the back, over whatever he wears; {falls}: two locks before the shoulders."""
        down = spread(how["mane"] + how["mane"][::-1], 16) * K
        x0 = 32
        for col in range(16):
            end = down[col] + rng.choice((-1.5, 0, 0, 1.5)) - (1 if col % 4 == 3 else 0)
            for row in range(24):
                if row < end:
                    d = (0.35, 0.0, -0.1, -0.7)[(col + row // 6) % 4] - 0.05 * row - (0.5 if end - row < 2 else 0.0)
                    if how.get("rope"):
                        d += -0.8 if (row + col // 2) % 3 == 0 else 0.2
                    c = tips if tips and end - row < 5 else self.dye
                    self.side["torso", 1][row, x0 + col] = tuple(shade(c, round(d * 2) / 2)) + (255,)
        for i in range(how.get("falls", 0)):
            for col, end in ((8 + i, 11 - 2 * i), (23 - i, 12 - 2 * i)):
                for row in range(end):
                    d = (0.3, -0.1, -0.6, 0.1)[i] - 0.05 * row
                    self.side["torso", 1][row, col] = tuple(shade(self.dye, round(d * 2) / 2)) + (255,)

    def tail(self, long, rng):
        """Tied at the back of the head."""
        for row in range(5, 16):
            for col in range(53, 59):
                if row < 8 and col in (53, 58):
                    continue
                d = (-0.6, 0.3, 0.1, -0.2, 0.2, -0.7)[col - 53] - (1.2 if row == 5 else 0.0) + (0.5 if row in (7, 8) else 0.0)
                self.side["head", 1][row, col] = tuple(shade(self.dye, round(d * 2) / 2)) + (255,)
        for row in range(long):
            for col in range(37, 43):
                if long - row < abs(col - 39.5):
                    continue
                d = (-0.6, 0.2, 0.0, -0.3, 0.1, -0.8)[col - 37] - 0.06 * row
                self.side["torso", 1][row, col] = tuple(shade(self.dye, round(d * 2) / 2)) + (255,)

    def ears(self):
        for cols in ((8, 9, 10), (39, 38, 37)):
            for row in range(8, 12):
                for i, col in enumerate(cols):
                    d = 0.35 if i == 0 or row == 8 else -1.3 if (i == 1 and row in (9, 10)) else -0.3
                    if row == 11 and i == 0:
                        continue
                    self.side["head", 0][row, col] = tuple(flesh(self.tone, d)) + (255,)
                    self.side["head", 1][row, col] = 0

    # --- the face ---
    def face(self, mood="calm", brow=None):
        """Eyes a line of lashes over them, brows where the hair leaves them clear."""
        dark, pale = (rgb(c) for c in EYES[self.eyes])
        skin, over = self.side["head", 0], self.side["head", 1]
        grey = max(self.dye) - min(self.dye) < 40 and max(self.dye) > 150
        brows = mix(self.dye, (70, 56, 66), 0.6) if grey else shade(self.dye, -2.0) if max(self.dye) > 80 else shade(self.dye, -0.4)
        line = mix(shade(self.dye, -2.6) if max(self.dye) > 90 else self.dye, (34, 20, 26), 0.75)
        white, dim = (246, 238, 236), (196, 176, 186)
        tall = mood == "young"
        def put(col, row, c, clear=True):
            skin[row, col] = tuple(c[:3]) + (255,)
            if clear:
                over[row, col] = 0
        for s in (0, 1):
            col = (lambda i: 16 + i) if s == 0 else (lambda i: 31 - i)  # noqa: E731
            # what hangs before the eyes is drawn aside
            for row in range(8, 13):
                for i in range(2, 7):
                    over[row, col(i)] = 0
            for i in range(6, 8):
                over[9:16, col(i)] = 0
            if self.front[2:6].min() < 13:
                # the brow: a dash that falls towards the nose
                fall = {"calm": 0, "young": 0, "stern": 1, "sly": 1 if s == 0 else 0, "tired": -1}[mood]
                for i in range(2, 7):
                    row = 6 + (1 if fall > 0 and i > 3 else 1 if fall < 0 and i < 4 else 0) - (1 if mood == "sly" and s else 0)
                    put(col(i), row, brows if i > 2 else mix(brows, self.tone, 0.35), over[row, col(i), 3] == 0 or self.front[i] < 7)
            for i in range(2, 7):
                skin[7, col(i)] = tuple(flesh(self.tone, -0.6 if self.front[i] < 7 else -1.0)) + (255,)
                skin[8, col(i)] = tuple(flesh(self.tone, -0.9 if i > 2 else -0.6)) + (255,)
            for i in range(2, 6):
                put(col(i), 9, line)
            put(col(1), 9 if mood != "tired" else 10, mix(line, self.tone, 0.25))
            for row, (w, iris) in enumerate(((mix(white, dim, 0.7), dark), (white, mix(dark, pale, 0.45)), (white, pale))):
                if row == 2 and not tall:
                    for i in range(2, 6):
                        put(col(i), 12, mix(flesh(self.tone, -1.3), line, 0.12))
                    continue
                put(col(2), 10 + row, w)
                put(col(3), 10 + row, w if mood != "sly" else mix(w, dim, 0.4))
                put(col(4), 10 + row, iris)
                put(col(5), 10 + row, iris if row else shade(dark, -0.8))
            put(col(6), 10, flesh(self.tone, -0.9 if s == 0 else -1.1))
            put(col(6), 11, flesh(self.tone, -0.5))
            put(col(7), 11, flesh(self.tone, -0.2))
            if tall:
                for i in range(2, 6):
                    put(col(i), 13, flesh(self.tone, -0.7))
        for col, d in ((23, -0.45), (24, -0.95)):  # the nose, by its shade alone
            put(col, 12, flesh(self.tone, d + 0.35))
            put(col, 13, flesh(self.tone, d))
        self.low = 13 if tall else 12

    def mouth(self, kind="line"):
        skin = self.side["head", 0]
        c = mix(flesh(self.tone, -2.2), (120, 52, 52), 0.3)
        for col in {"line": (22, 23, 24, 25), "smirk": (22, 23, 24, 25, 26)}[kind]:
            skin[15 if kind == "line" else 15 if col < 26 else 14, col] = tuple(mix(c, self.tone, 0.35)) + (255,)

    def strands(self, x, y):
        """The tones of a beard's hair: strands two to four pixels long, side by side."""
        rng = random.Random(f"{self.tone}{self.dye}")
        starts = np.array([rng.randrange(4) for _ in range(64)])
        lights = np.array([rng.choice((-0.9, -0.5, 0.0, 0.0, 0.5)) for _ in range(64 * 12)])
        return lights[(x % 64) * 12 + ((y + starts[x % 64]) // 3) % 12]

    def beard(self, kind="full", c=None):
        c = c or self.dye
        skin, over = self.side["head", 0], self.side["head", 1]
        x, y = self.at("head")
        i = np.abs(x - 23.5)
        front = (x >= 16) & (x < 32)
        if kind == "stubble":
            on = front & (y >= 13) & ((i > 4) | (y >= 14)) & ~((y == 14) & (i < 2)) | ~front & (y >= 13) & ((x >= 12) & (x < 16) | (x >= 32) & (x < 36))
            old = skin[on][:, :3].astype(float)
            speck = ((x + y * 3) % 3 != 0)[on][:, None]
            skin[on, :3] = np.round(old + (np.array(shade(c, -1.4)) - old) * np.where(speck, 0.34, 0.2)).astype(np.uint8)
            return
        tone = self.strands(x, y) - 0.06 * (y - 12)
        if kind == "goatee":
            on = front & ((y >= 14) & (i < 3) & ~((y == 14) & (i < 1.2)) | (y == 13) & (i > 1) & (i < 3))
            self.dyed(skin, on, c, tone)
            self.dyed(over, front & (y >= 15) & (i < 2), c, tone)
        elif kind == "moustache":
            self.dyed(skin, front & (y == 13) & (i < 4.6), c, tone)
            self.dyed(over, front & ((y == 13) & (i < 3.6) & (i > 0.6) | (y == 14) & (i > 2) & (i < 5)), c, tone + 0.2)
        else:
            on = front & ((y >= 14) | (y == 13) & (i > 0.6) & (i < 4.6) | (i > 5.4) & (y >= 10) | (i > 4.4) & (y >= 12)) & ~((y == 14) & (i < 1.4))
            sides = ~front & (((x >= 11) & (x < 16) | (x >= 32) & (x < 37)) & (y >= 13) | ((x >= 13) & (x < 16) | (x >= 32) & (x < 35)) & (y >= 7))
            self.dyed(skin, on | sides, c, tone)
            self.dyed(over, front & ((y >= 14) & ~((y == 14) & (i < 2.4)) | (y == 13) & (i > 6)) | sides & (y >= 12), c, tone + 0.25)
            under = self.sole["head", 0]
            self.dyed(under, np.mgrid[0:16, 0:16][0] > 9, c, -1.2)
            if kind == "long":
                tx, ty = self.at("torso")
                off, tfront, _ = self.across("torso")
                on = tfront & (off < 5.0 - ty * 0.62) & (ty < 8)
                self.dyed(self.side["torso", 1], on, c, self.strands(tx, ty + 5) - 0.08 * ty)

    def shut(self):
        img = Image.new("RGBA", (64 * K, 64 * K), (0, 0, 0, 0))
        for s in (0, 1):
            if getattr(self, "patched", None) == s:
                continue
            for i in range(2, 6):
                col = 16 + i if s == 0 else 31 - i
                for row in range(9, self.low + 1):
                    img.putpixel((col, 16 + row), flesh(self.tone, -0.5) + (255,) if row < self.low - 1 else LASH if row == self.low - 1 else flesh(self.tone, -0.8) + (255,))
        return img

    # --- on the head ---
    def headband(self, c, row=5, rows=3, tails=6, plate=None):
        x, y = self.at("head")
        self.dyed(self.side["head", 1], (y >= row) & (y < row + rows), c, np.where(y == row, 0.5, np.where((x + 2 * y) % 9 == 0, -0.9, -0.1)))
        if plate:
            self.dyed(self.side["head", 1], (y >= row) & (y < row + rows) & (x >= 19) & (x < 29), plate, np.where(y == row, 0.6, np.where(y == row + rows - 1, -0.8, 0.0)))
        for i in range(tails):
            for col, d in ((53 - i // 3, 0.1), (54 - i // 3, -0.7), (57 + i // 3, 0.1), (58 + i // 3, -0.6)):
                self.side["head", 1][min(15, row + rows + i), col] = tuple(shade(c, d - 0.1 * i)) + (255,)

    def bandana(self, c, dots=None, rows=6):
        x, y = self.at("head")
        hem = rows + np.where((x >= 48) & (np.abs(x - 55.5) < 5), 2, 0)
        on = y < hem
        self.dyed(self.side["head", 1], on, c, np.where((x + 2 * y) % 11 == 0, -0.9, 0.35 - 0.12 * y))
        self.dyed(self.side["head", 1], y == hem - 1, c, -0.8)
        gy, gx = np.mgrid[0:16, 0:16]
        self.dyed(self.lid["head", 1], np.ones((16, 16), bool), c, np.where((gx + gy * 2) % 9 == 0, -0.6, 0.4))
        if dots:
            self.dyed(self.side["head", 1], on & (y % 4 == 1) & ((x + (y // 4) * 2) % 5 == 0), dots, 0.0)
            self.dyed(self.lid["head", 1], (gx % 5 == 2) & (gy % 5 == 2), dots, 0.0)
        for i in range(6):
            for col, d in ((52 - i // 2, 0.2), (53 - i // 2, -0.6), (57 + i // 3, 0.2), (58 + i // 3, -0.6)):
                self.side["head", 1][min(15, rows + 1 + i), col] = tuple(shade(c, d - 0.1 * i)) + (255,)

    def hat(self, c, band=None, rows=6, brim=None, peak=None, weave=False, top=0.5, emblem=None, high=0):
        """A crown round the head; {brim}: the row under it, darker, the hat's own shade on the hair."""
        x, y = self.at("head")
        weft = np.where((x // 2 + y) % 2 == 0, 0.35, -0.35) if weave else np.where((x * 3 + y) % 13 == 0, -0.6, 0.0)
        self.dyed(self.side["head", 1], y < rows, c, weft + 0.3 - 0.08 * y)
        gy, gx = np.mgrid[0:16, 0:16]
        r = np.maximum(np.abs(gx - 7.5), np.abs(gy - 7.5))
        self.dyed(self.lid["head", 1], np.ones((16, 16), bool), c, (np.where((gx // 2 + gy // 2) % 2 == 0, 0.35, -0.25) if weave else np.where(r > 6.6, -0.5, 0.0)) + top)
        if band:
            self.dyed(self.side["head", 1], (y >= rows - 4) & (y < rows - 1), band, np.where(y == rows - 4, 0.4, -0.2))
        self.dyed(self.side["head", 1], y == rows - 1, brim or c, 0.6 if brim else -1.2)
        if brim:
            self.dyed(self.side["head", 1], y == rows, brim, -0.9)
        if peak:
            self.dyed(self.side["head", 1], (x >= 17) & (x < 31) & (y >= rows - 1) & (y < rows + 1), peak, np.where(y == rows - 1, 0.6, -0.8))
        if emblem:
            for col, row, d in ((23, 1, 0.5), (24, 1, 0.0), (22, 2, 0.5), (23, 2, 0.3), (24, 2, 0.0), (25, 2, -0.6), (23, 3, 0.0), (24, 3, -0.6)):
                self.side["head", 1][row, col] = tuple(shade(emblem, d)) + (255,)
        # the hair under it lies flat
        self.dyed(self.side["head", 0], y < rows - 1, c, -1.8)

    def hood(self, c, trim=None):
        x, y = self.at("head")
        i = np.abs(x - 23.5)
        front = (x >= 16) & (x < 32)
        on = ~front | (y < 3) | (i > 6) & (y < 6) | (i > 7)
        self.dyed(self.side["head", 1], on, c, np.where((x + 2 * y) % 9 == 0, -0.9, 0.2 - 0.05 * y))
        self.rim_head(front & on & ((y == 2) & (i < 6.5) | (i > 7) | (i > 6) & (y == 5)), trim or c, 0.7)
        gy, gx = np.mgrid[0:16, 0:16]
        self.dyed(self.lid["head", 1], np.ones((16, 16), bool), c, np.where(np.abs(gx - 7.5) < 1, 0.7, np.where((gx + gy * 2) % 9 == 0, -0.6, 0.2)))

    def rim_head(self, mask, c, d):
        self.dyed(self.side["head", 1], mask, c, d)

    def goggles(self, c, glass, row=3):
        """Pushed up on the hair."""
        x, y = self.at("head")
        self.dyed(self.side["head", 1], (y >= row) & (y < row + 2), c, np.where(y == row, 0.2, -0.7))
        for a in (18, 25):
            lens = (x >= a) & (x < a + 5) & (y >= row - 1) & (y < row + 3)
            self.dyed(self.side["head", 1], lens, c, 0.4)
            self.dyed(self.side["head", 1], (x >= a + 1) & (x < a + 4) & (y >= row) & (y < row + 2), glass, np.where((x == a + 1) & (y == row), 1.4, np.where(y == row, 0.3, -0.5)))

    def glasses(self, c=(60, 52, 58), tint=None):
        over = self.side["head", 1]
        for a in (17, 25):
            for col in range(a, a + 6):
                over[8, col] = tuple(c) + (255,)
                over[13, col] = tuple(c) + (255,) if not tint else over[13, col]
                if tint:
                    for row in range(9, 13):
                        over[row, col] = tuple(shade(tint, 0.9 if (col - a, row) in ((1, 9), (2, 9), (1, 10)) else 0.0 if row < 11 else -0.4)) + (255,)
            if not tint:
                for row in range(9, 13):
                    over[row, a if a == 17 else a + 5] = tuple(c) + (255,)
        for col in (23, 24):
            over[9, col] = tuple(c) + (255,)
        for col in list(range(10, 16)) + list(range(32, 38)):
            over[9, col] = tuple(c) + (255,)

    def patch(self, c=(30, 26, 34), s=0):
        over = self.side["head", 1]
        self.patched = s
        for row in range(8, 13):
            for i in range(1, 7):
                if (row == 12 and i in (1, 6)) or (row == 8 and i == 6):
                    continue
                over[row, 16 + i if s == 0 else 31 - i] = tuple(shade(c, 0.9 if (i, row) in ((2, 9), (3, 9)) else 0.0)) + (255,)
        for i in range(8):
            col = 23 + i if s == 0 else 24 - i
            over[max(0, 7 - i), col] = tuple(c) + (255,)

    def slash(self, s=1, where="eye"):
        """A scar down over an eye, or across the nose."""
        skin = self.side["head", 0]
        c = mix(self.tone, (188, 74, 70), 0.55)
        cells = [(16 + 4, r) for r in (4, 5, 6, 7, 8)] + [(16 + 3, r) for r in (12, 13, 14)] if where == "eye" else [(19 + i, 12 + (i % 3 == 1)) for i in range(10)]
        for col, row in cells:
            skin[row, col if s == 0 else 47 - col] = tuple(c) + (255,)
            if self.front[min(15, max(0, (col if s == 0 else 47 - col) - 16))] < row + 1:
                self.side["head", 1][row, col if s == 0 else 47 - col] = 0

    def earring(self, c=(232, 190, 90), both=False):
        for col in (9, 38) if both else (38,):
            for layer in (0, 1):
                self.side["head", layer][12, col] = tuple(shade(c, 0.8)) + (255,)
                self.side["head", layer][13, col] = tuple(shade(c, -0.8)) + (255,)

    def mask(self, c, trim=None):
        """Cloth over the nose and the mouth."""
        x, y = self.at("head")
        self.dyed(self.side["head", 1], (x >= 10) & (x < 38) & (y >= 12) & ~((x >= 22) & (x < 26) & (y == 12) & False), c, np.where((x + 2 * y) % 7 == 0, -0.8, 0.3 - 0.2 * (y - 12)))
        if trim:
            self.dyed(self.side["head", 1], (x >= 16) & (x < 32) & (y == 12), trim, 0.2)

    # --- the sheet ---
    def sheet(self):
        out = np.zeros((64 * K, 64 * K, 4), np.uint8)
        for part, (inner, outer, w, d, h) in PARTS.items():
            for layer, at in ((0, inner), (1, outer)):
                for left in ((False, True) if part in LEFT else (False,)):
                    u, v = LEFT[part][layer] if left else at
                    side = self.side[part, layer].copy()
                    lid, sole = self.lid[part, layer].copy(), self.sole[part, layer].copy()
                    for own in self.one.get((part, layer, left), ()):
                        own(side)
                        if layer == 1 and not side.any():
                            lid[...] = 0
                    if left:
                        side = np.roll(side[:, ::-1], -w * K, 1)
                        lid, sole = lid[:, ::-1], sole[:, ::-1]
                    a, b = u * K, v * K
                    out[b + d * K:b + (d + h) * K, a:a + side.shape[1]] = side
                    out[b:b + d * K, a + d * K:a + (d + w) * K] = lid
                    out[b:b + d * K, a + (d + w) * K:a + (d + 2 * w) * K] = sole
        return Image.fromarray(out)


# Who they are: "skin hair eyes muscle mood", what is on the head, what he wears. A piece is its name, then colours, then name=value.
FIRST_MAN = 85  # MEN's first number among the townsfolk's looks (npc/CivilianRules.MEN)
MEN = [
    # a swordsman off the road: one arm out of his robe, a wrapped waist
    ("e2b088 23262c grey 1.0 stern", "hair cut=messy", "scar; robe 26343a b9a57c deep=15 sleeves=16 off_shoulder=1; hakama 23252b; sash 7c2f34 tail=12; sandals 5b4330 wraps=c9bfa9"),
    # a deckhand with rolled sleeves
    ("d79f72 6b4630 hazel 0.8 calm", "hair cut=curtain; stubble", "shirt e4ddcd open=12 wide=4 sleeves=11; trousers 3b3a40; belt 4a3224 b9965a; boots 2c2320 frm=13 cuff=4a372a; necklace 8d7a55"),
    # leather over a bare chest
    ("b9825a 1f1c20 amber 1.1 calm", "hair cut=undercut; earring", "vest 3a2b26 gap=5 lapel=4c3a32; trousers 2a2b30 stripe=463a34; belt 201a1a a9a9b2; bracers 3a2b26 stud=a9a9b2; boots 1d1a1c frm=12 straps=4c3a32; necklace a9a9b2 7c2f34"),
    # a long black coat, a white shirt
    ("f0cfb4 d9d6d8 blue 0.8 sly", "hair cut=swept; earring both=1", "tee dcd8d2 neck=5 fit=0.6; trousers 24252b; coat 24252c gap=4 tails=18 lapel=33353e trim=3f424d buttons=b7b2a4 cuff=33353e; belt 17161a b7b2a4; boots 17161a frm=12"),
    # the smith
    ("a86f4a 2b2220 brown 1.2 stern", "hair cut=crop; full", "tank 4b4a4c fit=1.0; trousers 3b332f; apron 5a4334 bib=7 legs=14; gloves 3a2b24 frm=17; boots 241d1b frm=14"),
    # a hunter of the coast: fur at the neck
    ("dda67c 8a4a2c green 1.0 calm", "hair cut=wolf; stubble", "tank 3d4238 neck=6 fit=0.9; trousers 4a4035; coat 4a4d3e gap=5 tails=9 sleeves=0; fur 8f7f68; strap 33261f b0a084; belt 33261f b0a084 pouch=4d3a2d; bracers 33261f; boots 2d2420 frm=11 straps=4d3a2d"),
    # a scholar from the harbour
    ("f2d3b9 3c3240 violet 0.4 young", "hair cut=fringe; glasses", "tee 38404f neck=2 wide=4 sleeves=23 fit=0.2; vest 6d6a72 gap=2 to=20 trim=858189; trousers 34343b; belt 2a2325 9c8f7a; boots 2a2325 frm=16"),
    # a black hood and a cloak
    ("caa07e 2a2a30 red 0.8 stern", "hair cut=messy; hood 2b2d33 trim=3d4048; mask 1d1e23", "tee 2f3137 neck=2 sleeves=20; trousers 25262b; cloak 2b2d33 trim=3d4048 to=18 arms=12; belt 1b1b1f 8c8c94; gloves 1b1b1f fingers=0; boots 1b1b1f frm=12 straps=3d4048"),
    # a fisher in a striped shirt
    ("cf9468 a9835a teal 0.9 calm", "hair cut=curls; stubble", "tee d8d2c4 neck=4 wide=5 sleeves=10 fit=0.7 pattern=stripes:33465a; trousers 45505c to=20; braces 5b4634; belt 5b4634 a4977c; boots 39473f frm=15 cuff=4a5a50"),
    # tight black, white hair tied back
    ("e8c1a0 cfcdd2 red 1.1 stern", "hair cut=tied; earring", "tee 22232a neck=1 wide=4 sleeves=23 fit=1.0; trousers 2c2d35; belt 17161b 6f7079 pouch=2a2422; strap 17161b 6f7079 both=1; holster 2a2422 6f7079; pads 2a2422; boots 17161b frm=12 straps=2a2422"),
    # a prince of the hot islands
    ("9c6440 1d1a1e amber 1.0 sly", "hair cut=long; earring c=d2a955 both=1", "tattoo 1c1a22 where=chest; vest d8cdb6 c39a4c gap=6; hakama d8cdb6 to=21 trim=c39a4c; sash 6a2f3c tail=11; bracers c39a4c frm=16 to=20; necklace c39a4c 3c8f86; sandals 6a4a30"),
    # a boxer
    ("7c4d33 1b1819 brown 1.25 stern", "hair cut=crop; goatee", "tattoo 14131a kind=2 left=1; trousers 5c2a2e to=22 stripe=cfc4b0; sash 1f1d22 tail=0 rows=3; gloves c9c0ad frm=15 fingers=0; boots 1f1d22 frm=17"),
    # a thief with a scarf
    ("eec6a4 a58c66 green 0.7 sly", "hair cut=spikes; earring", "tee 3c3f3b neck=2 sleeves=12; trousers 2e2b2c; coat 5a4c3c gap=5 tails=0 sleeves=16 trim=74634d; scarf 4d6a63 tail=16; belt 2a2120 b59b62 pouch=4a3528; gloves 2a2120 fingers=0; boots 2a2120 frm=13"),
    # the captain of a merchantman
    ("d6a078 b9b6bc grey 0.8 calm", "hair cut=back; full", "shirt e6dfd0 open=6 sleeves=23; vest 6b2e33 b69350 gap=2; trousers 2b2d36; coat 2b3547 trim=b69350 gap=5 tails=17 buttons=c9a661 cuff=1f2734 collar=1f2734; belt 1d1a1c c9a661; boots 1d1a1c frm=9 cuff=332a28"),
    # a gardener
    ("ecc3a0 c8a25e blue 0.6 young", "hair cut=messy; goggles 4a3a30 7fa9a4", "tee c9c1ae neck=3 sleeves=10; trousers 5a6a52 patch=6d7d62; braces 4d5a47; belt 4a3a30; gloves 6a5340 frm=19; boots 4a3a30 frm=14 cuff=5f4a3c"),
    # a monk of the hill temples
    ("c68d64 2a2424 brown 1.1 calm", "hair cut=bald; earring c=b59b62 both=1", "robe 8a5a34 3a2c28 deep=17 sleeves=12 off_shoulder=1; hakama 3a2c28 to=21; sash c4a566 tail=9; necklace 5c2f28 5c2f28; sandals 5b4330 wraps=b9ad97"),
    # torn sleeves, both arms inked
    ("d9a57e 34506a blue 1.05 sly", "hair cut=undercut; patch", "tattoo 26303c kind=1; tee 27282d neck=5 wide=4 sleeves=3 fit=0.95; trousers 3f4650; belt 1c1a1e a9a9b2; strap 1c1a1e a9a9b2; bracers 1c1a1e frm=17 to=21; boots 1c1a1e frm=13 laces=6a6a72"),
    # a musician
    ("a87248 2a2026 violet 0.6 calm", "hair cut=locs; headband 6b3a5a rows=2 tails=0", "shirt 4c3a52 open=14 wide=4 sleeves=16 collar=6a5270; trousers 2f2a33; sash b28a4c tail=10; necklace b28a4c 7a5aa0; boots 241f26 frm=13 cuff=3a3040"),
    # an old sailor
    ("d99f78 d5d3d0 blue 0.9 tired", "hair cut=back; bandana 32455c; beard kind=long", "tee c8c0ae neck=3 sleeves=20 fit=0.4; vest 4a3a30 gap=4; trousers 39404a; belt 2d2422 a98d55; boots 2d2422 frm=13 cuff=46382f"),
    # a dancer with blades
    ("f1cdb0 b7a4c8 violet 0.8 sly", "hair cut=long; earring c=c9cbd4", "tank 2c2a35 neck=9 wide=5 to=16 fit=1.0; trousers 2c2a35; coat 4a4560 gap=6 tails=20 sleeves=20 trim=8a84a8 lining=2c2a35; belt 1c1a22 c9cbd4; boots 1c1a22 frm=10 cuff=4a4560"),
    # a lumberman
    ("d9a27a 6e3d26 green 1.2 calm", "hair cut=undercut; full", "shirt 7a3431 open=7 wide=3 sleeves=12 fit=0.6 pattern=plaid:3a2b2c; trousers 4a4a4e; braces 33261f; belt 33261f b0a084; boots 3a2c24 frm=12 laces=9a8a6a"),
    # a wave-patterned coat over bare skin
    ("e6b790 20242e teal 1.05 calm", "hair cut=tied; earring", "tattoo 1f2730 where=back; trousers 2a2e3a to=21; coat 3d5f73 gap=5 tails=9 sleeves=17 trim=d8d2c2 pattern=waves:d8d2c2; sash d8d2c2 tail=8; necklace 8a7a5a; sandals 5b4330 wraps=c9bfa9"),
    # a courier in short trousers
    ("f0c9a8 d0a068 hazel 0.6 young", "hair cut=curls; earring", "tee 7d8f86 neck=3 sleeves=9 fit=0.3; trousers 5a4a3c to=13; strap 3e3027 b0a084; belt 3e3027 pouch=6a5340; boots 3e3027 frm=17 cuff=c9bfa9"),
    # a gentleman thief
    ("ecc5a8 1f1d24 blue 0.7 sly", "hair cut=back; glasses c=b08d4a", "shirt cfc6d2 open=4 sleeves=23; vest 2b2b33 gap=2 trim=55525f; tie 6b2f3c; trousers 2b2b33; coat 33303c gap=6 tails=14 loose=1 lapel=4a4656; belt 17161a b08d4a; gloves e2dccf frm=20; boots 17161a frm=17"),
    # a desert walker
    ("a9744c 3a2a22 amber 0.9 tired", "hair cut=curtain; stubble; headband 8a5b3a rows=2 tails=4", "tee b79e78 neck=2 sleeves=22 fit=0.2; trousers 7d6a50; cloak 9b6f45 trim=c9a878 to=20 arms=13; belt 4a3426 b59b62 pouch=5a4331; wrap leg 12 20 b9ad97; boots 5a4331 frm=20"),
    # ice-blond, dark furs
    ("f4dac6 e6dcc2 blue 1.0 stern", "hair cut=wolf; goatee", "tee 3a3f49 neck=2 sleeves=23 fit=0.8; trousers 33363d; coat 2f333b gap=4 tails=15 trim=4a505a; fur d2cdc4 rows=6; belt 22201f 9aa0a8; gloves 22201f; boots 22201f frm=11 cuff=8f8a80"),
    # a brawler with a mohawk
    ("cb8f66 8c2f38 red 1.2 stern", "hair cut=crest; earring both=1; stubble", "scar where=belly; vest 2a2629 gap=6 trim=7a2f36 folds=2; tattoo 1c1a22 kind=1 left=1; trousers 4b4a52; torn 4b4a52; belt 1c1a1e a9a9b2; strap 1c1a1e layer=0; bracers 1c1a1e stud=a9a9b2 frm=16; boots 1c1a1e frm=12 straps=7a2f36"),
    # the net-mender
    ("c98e64 8a8788 grey 0.8 tired", "hair cut=crop; full; hat 3d4a4c rows=6", "tee 6d7a78 neck=2 sleeves=22 fit=0.3 collar=54605e; trousers 4a443c to=21; braces 33302c; belt 33302c 8a7a5a; boots 37443f frm=14"),
    # a green robe, a long braid
    ("efc7a4 2c3a2e green 0.8 calm", "hair cut=tied; headband 2b3a30 rows=2 tails=5 plate=8f9488", "robe 5b7a62 d6cfb8 deep=13 sleeves=20 pattern=leaves:4a6650; hakama 2e352f; sash 2e352f tail=0; bracers 3a3028 frm=17 to=22; sandals 5b4330 wraps=8a8672"),
    # a cook off his shift
    ("dcaa82 b0522e brown 0.9 sly", "hair cut=swept; goatee", "shirt 9fb2bb open=9 wide=3 sleeves=12 pattern=stripes:8198a4; trousers 24262d; belt 17161a b39a5e; boots 17161a frm=17; necklace b39a5e"),
    # a night watchman
    ("8d5a3b 201d20 amber 1.05 stern", "hair cut=locs; stubble", "tee 33323a neck=2 wide=4 sleeves=23 fit=0.9; trousers 2b2a30; coat 4a3b33 gap=5 tails=18 collar=2f2622 lapel=5c4a40; belt 1c1a1c a08d5e; strap 1c1a1c; boots 1c1a1c frm=11 laces=5c4a40"),
    # rose hair, a soft shirt
    ("f6d6c2 c98a90 pink 0.5 young", "hair cut=fringe; earring c=c9cbd4", "shirt efe6dc open=8 wide=3 sleeves=23 collar=dfd2c6; trousers 6a5560; sash 3f3440 tail=9; boots 3f3440 frm=14"),
    # a duellist
    ("e3b691 4a2f26 hazel 0.9 stern", "hair cut=curtain; moustache; slash s=0", "shirt d9d0c0 open=8 sleeves=23; vest 54302f gap=3 trim=a5834c lapel=6a3d3a; trousers 3a3032; belt 1f1a1b c0a060; strap 1f1a1b c0a060; gloves 2a2224; boots 1f1a1b frm=9 cuff=3a2c28"),
    # a giant of a stevedore
    ("b67a52 2b2426 brown 1.3 calm", "hair cut=bald; full", "tank 8d8a80 neck=6 wide=5 fit=1.0; trousers 4a5260 patch=5d6675; belt 2f2622 9c8f7a row=18; wrap arm 16 22 c9c0ad; boots 2f2622 frm=13 laces=8a7a5a"),
    # a sleepless mapmaker
    ("eac0a0 5a5f6e grey 0.5 tired", "hair cut=messy; glasses c=8a8d96; goggles 3a3432 8fa6b0 row=1", "shirt b9b4a4 open=5 sleeves=14 cuff=a49e8c; vest 4c5648 gap=3; trousers 3f3a3a; strap 4a382c; belt 4a382c pouch=5c4738; boots 4a382c frm=16"),
    # a dark robe with pale leaves
    ("f0ccb0 1c1a20 red 0.9 stern", "hair cut=long", "robe 2d2a38 8a86a0 deep=12 sleeves=20 pattern=leaves:6f6a86; hakama 211f29; sash 8a86a0 tail=13; gloves 1a181d frm=19 fingers=0; sandals 2a2224 wraps=5a565e"),
    # a harpooner
    ("c4875c 2f4a5a teal 1.15 calm", "hair cut=knot; goatee", "tattoo 1d2a34 kind=0; tattoo 1d2a34 where=chest; trousers 565046 to=20; belt 3a2c24 c9bfa9; strap 6f6552 layer=1; bracers 3a2c24 frm=15 to=21; necklace d9d2c0 d9d2c0; sandals 4a382c"),
    # a stable hand
    ("e0ac84 a3562f green 0.8 young", "hair cut=messy; bandana 6b4a3a rows=5", "tee a5a192 neck=3 sleeves=8 fit=0.6; vest 5f4a38 gap=5; trousers 5d6470 patch=74603f; belt 3a2c24 b0a084; gloves 4d3a2c frm=20 fingers=0; boots 3a2c24 frm=11 cuff=54402f"),
    # silver and midnight
    ("d9ae90 aeb4c4 violet 0.9 calm", "hair cut=swept tips=6a7294; earring both=1 c=c9cbd4", "tee 23242e neck=1 wide=4 sleeves=23 fit=0.9; trousers 2a2c38; coat 343a52 gap=3 tails=20 collar=23242e trim=8e94ac buttons=c9cbd4 cuff=23242e belted=17171e; boots 17171e frm=10"),
    # a red scarf, a brown jacket
    ("ce9870 3d2a22 brown 1.0 calm", "hair cut=spikes; stubble; goggles 2b2625 b88a4a row=2", "tee c4bba8 neck=2 fit=0.7; trousers 40403f; coat 5b4032 gap=5 tails=0 sleeves=22 collar=8a7a62 cuff=4a3328; scarf 8c3a35 tail=0; belt 2b2220 b59b62; holster 4a3328 6f7079; boots 2b2220 frm=12 straps=5b4032"),
]

# The men who were met before them, each in his own skin and hair (adult_heads.COLOURS): "eyes muscle mood", the head, the clothes of his trade or his
# crew, and, for a townsman with a trade, his own.
KNOWN = {
    "civilian": {
        0: ("blue 0.9 calm", "hair cut=curls; stubble; hat d0b277 band=3b5870 rows=6 weave=1",
            "tee 5a7694 neck=5 wide=4 sleeves=10 fit=0.6; vest b4913f gap=4 trim=8a6a2c; trousers 5c5c60; belt 4a3426; boots 39483f frm=14 cuff=4d5f54",
            "tee 5a7694 neck=5 wide=4 sleeves=10 fit=0.6; trousers 4a4a50; belt 4a3426 b59b62; necklace 8d7a55; boots 3a2c24 frm=14 cuff=54402f"),
        2: ("green 0.6 calm", "hair cut=curtain",
            "shirt e6dfd0 open=4 sleeves=23; vest 41594a gap=2 trim=b0904e; tie 7a3431; trousers 8a7a5e; coat 5d4634 gap=5 tails=12 lapel=6f5642 buttons=b0904e; belt 33261f b0904e; boots 33261f frm=16",
            "shirt e6dfd0 open=8 sleeves=14; vest 41594a gap=4 trim=6d7d62; trousers 5d4634; belt 33261f b0904e; boots 33261f frm=14"),
        4: ("amber 0.9 sly", "hair cut=messy; earring; headband b9473f rows=3 tails=6",
            "tee e6e2d8 neck=4 wide=5 sleeves=9 fit=0.7 pattern=stripes:33496b; trousers d8d2c4 to=22; sash 33496b tail=10; scarf a5403c tail=0 rows=3; boots 3b2f2a frm=18",
            "tank e6e2d8 neck=6 wide=5 fit=0.9 to=24; trousers 33496b to=21; sash a5403c tail=9; necklace 8d7a55; sandals 5b4330"),
        6: ("grey 1.2 stern", "hair cut=tied; full; hat 47576a rows=6",
            "tank 8b8880 neck=5 fit=1.0; tattoo 23262e kind=0; trousers 57432f; apron 7a5638 bib=6 legs=10; belt 33261f a9a9b2; gloves 4a3426 frm=18; boots 2c231f frm=13 cuff=4a382c",
            "tee 6a6a68 neck=4 sleeves=8 fit=0.95; tattoo 23262e kind=0; trousers 3b3a3e; belt 33261f a9a9b2; boots 2c231f frm=13 cuff=4a382c"),
        8: ("hazel 0.9 calm", "hair cut=messy; stubble; hat d0b277 band=3c5a44 rows=6 weave=1",
            "shirt 8a4238 open=5 sleeves=10 fit=0.5 pattern=plaid:5e2c28; trousers 48617e; braces 48617e; apron 48617e bib=7 legs=0 pocket=0; belt 3a2c24; boots 54402f frm=14 cuff=6a523c",
            "shirt 8a4238 open=9 wide=3 sleeves=10 fit=0.5 pattern=plaid:5e2c28; trousers 45505c; belt 3a2c24 b0a084; boots 54402f frm=14"),
        10: ("brown 1.25 stern", "hair cut=crop; goatee; bandana 7c3034",
             "tattoo 191519 kind=1; trousers 565a62; braces 4a3426; belt 33261f 9c9ca4; wrap arm 16 21 c9c0ad; boots 2c231f frm=13 cuff=4a382c",
             "tank 3a3a40 neck=6 wide=5 fit=1.0; tattoo 191519 kind=1; trousers 565a62; belt 33261f 9c9ca4; necklace 9c9ca4; boots 2c231f frm=13"),
        12: ("brown 0.7 calm", "hair cut=back; stubble; hat e9e5dc rows=7 top=0.8",
             "shirt eeeae1 open=2 sleeves=14 cuff=40607c; trousers 34343b; apron f2efe8 bib=7 legs=12; scarf 40607c tail=0 rows=3; boots 26222a frm=18",
             "shirt 8ea3ae open=9 wide=3 sleeves=12; trousers 34343b; belt 26222a b39a5e; boots 26222a frm=17"),
        14: ("violet 0.6 sly", "hair cut=curtain; goatee; hat 2b2438 band=b7934a rows=7",
             "shirt ece5da open=3 sleeves=23; vest 4b3863 gap=2 trim=b7934a; tie ece5da; trousers 2b2438; coat 3a2f50 gap=5 tails=18 trim=b7934a lapel=55446f buttons=d2b063 cuff=55446f; epaulettes b7934a; boots 1f1b24 frm=12",
             "shirt ece5da open=8 sleeves=23; vest 4b3863 gap=3 trim=8a7ab0; trousers 2b2438; belt 1f1b24 b7934a; boots 1f1b24 frm=13"),
        16: ("grey 0.6 stern", "hair cut=back; full; glasses c=b08d4a; hat 2b2d35 band=7a3036 rows=7",
             "shirt ece6da open=2 sleeves=23; vest 73303a gap=2 trim=b7934a; trousers 34343e; coat 2b2d35 gap=5 tails=16 trim=b7934a lapel=3d404a buttons=b7934a; necklace b7934a b7934a drop=5; boots 1c1a1e frm=17",
             "shirt ece6da open=6 sleeves=20; vest 55525a gap=3 trim=75727a; trousers 34343e; belt 1c1a1e b7934a; boots 1c1a1e frm=16"),
        18: ("amber 0.9 calm", "hair cut=wolf; stubble; hat 7a5a3a band=355a5c rows=6",
             "robe b0793f 6a3a2a deep=12 sleeves=14; trousers 5c4c3e; sash 355a5c tail=9; necklace d2c3a4 355a5c; wrap arm 16 21 5a4331; boots 4a3426 frm=13 cuff=6a4f38",
             "shirt d2c3a4 open=11 wide=4 sleeves=13; trousers 5c4c3e; sash 355a5c tail=9; necklace d2c3a4 355a5c; boots 4a3426 frm=13"),
        20: ("blue 0.95 calm", "hair cut=swept; earring", "shirt ece4d6 open=13 wide=4 sleeves=11 fit=0.4; trousers 34405a; sash 93383c tail=11; necklace b59b62; boots 3b2b22 frm=14 cuff=54402f"),
        21: ("amber 1.05 sly", "hair cut=long; stubble", "vest 35566a gap=5 trim=b0904e; tattoo 23262e kind=1 left=1; trousers 34333a; belt 33261f b0904e; bracers 4a3426; boots 2c231f frm=13 cuff=463429"),
        22: ("green 0.9 young", "hair cut=curls", "robe 36568a e0d8c6 deep=15 sleeves=13; hakama 2c3e62 to=21; sash 93383c tail=10; sandals 5b4330"),
        23: ("teal 0.7 sly", "hair cut=back; earring both=1", "shirt e8dfd0 open=8 wide=3 sleeves=23; trousers 2f2e37; coat 6e2a37 gap=5 tails=17 trim=b0904e lapel=541f2b; belt 211d1f b0904e; boots 211d1f frm=11 cuff=3b2b2c"),
        24: ("brown 1.0 calm", "hair cut=spikes", "tee cfc4a6 neck=5 wide=4 sleeves=9 fit=0.75; trousers 4c5a6e; braces 5b4030; belt 5b4030 b0904e; boots 35271f frm=13 cuff=54402f"),
        25: ("hazel 1.15 calm", "hair cut=knot; full", "shirt 2d2f3a open=14 wide=5 sleeves=11 fit=0.5; trousers 665941; sash b28a4c tail=9; necklace b4b8c2; boots 2c231f frm=13 cuff=463429"),
        32: ("red 0.7 sly", "hair cut=back; goatee; earring; hat 201c28 band=8a4aa8 rows=7",
             "shirt 34214a open=9 wide=3 sleeves=23; trousers 241e2c; coat 1f1a28 gap=5 tails=21 trim=8a4aa8 lapel=34214a buttons=b67ad0 cuff=34214a; necklace b59b62 a040c0; gloves 141118; boots 141118 frm=14",
             "shirt 34214a open=9 wide=3 sleeves=20; trousers 241e2c; belt 141118 b59b62; necklace b59b62 a040c0; boots 141118 frm=14"),
        33: ("grey 0.8 sly", "hair cut=long; full; hat 1b2e2a band=b0904e rows=7",
             "vest 24443c gap=4 trim=b0904e; trousers 2c2620; coat 1b2e2a gap=6 tails=21 loose=1 trim=b0904e; necklace b59b62 45b088; bracers b0904e frm=17 to=21; boots 1c1916 frm=12 cuff=24443c",
             "shirt 24443c open=9 wide=3 sleeves=20; trousers 2c2620; belt 1c1916 b0904e; necklace b59b62 45b088; boots 1c1916 frm=13"),
    },
    "pirate": {
        0: ("brown 0.9 sly", "hair cut=messy; stubble; slash s=1; bandana 93302f dots=e4dccc",
            "tee dfd8c8 neck=5 wide=5 sleeves=9 fit=0.7 pattern=stripes:33496b; trousers 33323c; sash 93302f tail=11; boots 3b2a22 frm=13 cuff=54402f"),
        1: ("grey 1.2 stern", "hair cut=crop; goatee; earring; bandana 3a5a44",
            "vest 4a3326 gap=5 trim=8a6a3c; tattoo 23262e kind=0; trousers 7a6a4e; belt 2c211c b0904e; bracers 3a2a22; boots 2a1f1b frm=13"),
        4: ("red 0.9 sly", "hair cut=long; earring; stubble",
            "shirt e4dccc open=12 wide=4 sleeves=23; trousers 26262e; belt 4a3222 b0904e; coat 2a4a42 gap=5 tails=17 trim=a88a4a lapel=39605a buttons=c2a35e; necklace b0904e; boots 241b18 frm=10 cuff=3b2b24"),
        6: ("blue 1.0 stern", "hair cut=back; full; slash s=0; hat 22202a band=b0904e rows=6 emblem=e4ded0",
            "shirt dcd4c4 open=9 wide=3 sleeves=23; trousers 22202a; sash 2a2428 tail=0; belt 2a2226 c2a35e; coat 7c2630 gap=5 tails=20 trim=b0904e lapel=2a2428 buttons=d2b063 cuff=2a2428 collar=2a2428; epaulettes b0904e; boots 1b181b frm=10 cuff=332d33"),
        8: ("blue 1.15 sly", "hair cut=spikes; stubble; patch; bandana 26242b dots=cfc6b4",
            "scar; tattoo 2a2438 kind=2 left=0; trousers 57432f; belt 8a7a5a b0904e; wrap arm 15 21 3a3040; necklace a08a5a d9d2c0; boots 2a1f1a frm=13 cuff=463429"),
        10: ("green 1.0 stern", "hair cut=wolf; full; earring",
             "shirt 73282e open=11 wide=3 sleeves=23; trousers 302c34; belt 2a1c17 b0904e; coat 5c4030 gap=5 tails=17 lapel=453024 buttons=b0904e cuff=453024; strap 2a1c17; boots 1f1613 frm=10 cuff=3a2a22"),
    },
    "marine": {
        0: ("blue 0.9 calm", "hair cut=crop", ""), 1: ("grey 1.0 calm", "hair cut=undercut; stubble", ""),
        4: ("green 0.9 calm", "hair cut=curls", ""), 6: ("grey 1.0 stern", "hair cut=back; full", ""),
        8: ("green 1.0 stern", "hair cut=spikes; slash s=1", ""), 10: ("teal 1.0 calm", "hair cut=curtain; stubble", ""),
    },
}
# The tradesmen past the first of each trade: the trade (npc/SeaTalk.Trade's number), "skin hair eyes muscle mood", the head, his trade's clothes, his own.
FIRST_TRADE = 165
TRADESMEN = [
    # fishers
    (0, "b57c52 2a2224 brown 1.0 calm", "hair cut=crop; full; hat c9ab70 band=5b4634 rows=6 weave=1",
     "tank a8a294 neck=5 wide=4 fit=0.9; trousers 4d5a4c; braces 33302c; belt 33302c; boots 6a6a4a frm=12 cuff=7d7d5a; wrap arm 17 21 c9c0ad",
     "shirt 6f7f6a open=10 wide=3 sleeves=11; trousers 45423e; belt 33302c 8a7a5a; boots 3a2c24 frm=14"),
    (0, "eec3a0 a6602f teal 0.8 young", "hair cut=curls; bandana 4d6a6e",
     "tee e2ddd0 neck=4 wide=4 sleeves=8 fit=0.6 pattern=stripes:8a4238; trousers 5c5a52 to=20; apron 39483f bib=9 legs=12; boots 39483f frm=16",
     "tee 8a4238 neck=4 wide=4 sleeves=8 fit=0.6; trousers 5c5a52 to=21; belt 4a3426 b0a084; sandals 5b4330"),
    # merchants
    (1, "c78e66 221f25 amber 0.7 sly", "hair cut=back; moustache; earring",
     "shirt d8cfc0 open=5 sleeves=23; vest 6a4a2e gap=3 trim=b0904e; sash 4c3a5a tail=9; trousers 3f3a44; coat 4c3a5a gap=6 tails=15 sleeves=20 trim=b0904e cuff=5e4a6e; necklace b0904e; boots 2a2228 frm=12",
     "shirt d8cfc0 open=9 wide=3 sleeves=15; trousers 3f3a44; sash 4c3a5a tail=9; boots 2a2228 frm=13"),
    (1, "f1d0b6 8d8a8c blue 0.5 tired", "hair cut=curtain; full; glasses c=8a8d96",
     "shirt ece6da open=3 sleeves=23; tie 3a4a5c; vest 4a5a6c gap=2; trousers 3a3d46; apron 8a7a5e bib=20 legs=8 pocket=0; belt 26242a b0904e pouch=5a4331; boots 26242a frm=17",
     "shirt ece6da open=6 sleeves=14; vest 4a5a6c gap=4; trousers 3a3d46; belt 26242a b0904e; boots 26242a frm=17"),
    # sailors
    (2, "d29a70 1f1d22 grey 1.1 calm", "hair cut=undercut; stubble; earring; hat e2ded2 band=33496b rows=5",
     "shirt e6e2d8 open=7 wide=4 sleeves=9 fit=0.6 collar=33496b cuff=33496b; trousers 2f3c58; sash 7c3034 tail=0 rows=3; tattoo 23303c kind=0; boots 2a2428 frm=17",
     "tee 33496b neck=3 sleeves=8 fit=0.8; tattoo 23303c kind=0; trousers 4a4a4e; belt 2a2428 9c9ca4; boots 2a2428 frm=14"),
    (2, "8a593b 1c1a1d green 1.0 young", "hair cut=locs; headband 3f6a72 rows=3 tails=6",
     "tank dcd6c6 neck=7 wide=5 fit=0.9; vest 33496b gap=6; trousers dcd6c6 to=20; belt 5b4330 b0904e; necklace 8a7a55; sandals 5b4330",
     "shirt 3f6a72 open=12 wide=4 sleeves=10; trousers dcd6c6 to=20; belt 5b4330 b0904e; sandals 5b4330"),
    # shipwrights
    (3, "ecc09a b58a4a blue 1.2 calm", "hair cut=tied; stubble; goggles 3a2f28 8fb0a8 row=1",
     "tank 4a5a66 neck=5 wide=4 fit=1.0; trousers 5c4a36; belt 33261f b0904e pouch=6a4f38; apron 6a4a30 bib=20 legs=9; bracers 33261f; pads 33261f; boots 2c231f frm=13 laces=9a8a6a",
     "tee 4a5a66 neck=3 sleeves=9 fit=0.85; trousers 5c4a36; belt 33261f b0904e; boots 2c231f frm=13 laces=9a8a6a"),
    (3, "a26a45 cfcac4 amber 1.15 stern", "hair cut=knot; full",
     "vest 5e4430 gap=5 trim=8a6a44; tattoo 2a2622 where=chest; trousers 3d4248; belt 2a211c a9a9b2 pouch=5e4430; gloves 4a3426 frm=17 fingers=0; boots 2a211c frm=12 cuff=4a382c",
     "robe 3d4a54 c9bfa9 deep=14 sleeves=14; hakama 2f3238; sash c9bfa9 tail=8; sandals 5b4330"),
    # farmers
    (5, "d8a47a 7a4a2c green 1.1 calm", "hair cut=messy; stubble; bandana 8a5a3a",
     "tank b8ae94 neck=5 wide=4 fit=0.95; braces 3f5068; trousers 3f5068 patch=5b6e86; gloves 7a6244 frm=19; boots 5a4230 frm=13 cuff=6e543e",
     "tee 9a5a40 neck=3 sleeves=9 fit=0.7; trousers 3f5068; belt 3a2c24 b0a084; boots 5a4230 frm=13"),
    (5, "f0caa6 cfa45c hazel 0.7 young", "hair cut=fringe; hat d6bb80 band=5e6e44 rows=6 weave=1",
     "shirt c9c4a8 open=6 sleeves=12; vest 6e6a42 gap=5; trousers 6a5a42 patch=8a7a5a; belt 4a3a2a; boots 4a3a2a frm=12 cuff=5f4c38",
     "shirt 7a8a5c open=8 sleeves=12; trousers 6a5a42; belt 4a3a2a b0a084; boots 4a3a2a frm=14"),
    # dockhands
    (6, "e0aa80 8c3f2c blue 1.25 sly", "hair cut=undercut; full; earring",
     "tank 6b3236 neck=6 wide=5 fit=1.0; trousers 4a4d44; belt 2f2622 9c8f7a; strap 6f6552; tattoo 26303c kind=0; gloves 4a3426 frm=17 fingers=0; boots 2f2622 frm=13 straps=5a4331",
     "shirt 3a3f4a open=10 wide=4 sleeves=9 fit=0.8; trousers 4a4d44; tattoo 26303c kind=0; belt 2f2622 9c8f7a; boots 2f2622 frm=13"),
    (6, "74492f 191719 amber 1.3 calm", "hair cut=bald; goatee; earring both=1",
     "vest 3c4a5c gap=6; trousers 6a5f4c; sash 8a5a34 tail=0; wrap arm 15 21 c9c0ad; necklace 9c9ca4; boots 2a211d frm=14 laces=8a7a5a",
     "tee 3c4a5c neck=4 wide=4 sleeves=8 fit=1.0; trousers 6a5f4c; belt 2a211d 9c9ca4; boots 2a211d frm=14"),
    # cooks
    (8, "c98f68 2b2326 green 1.0 sly", "hair cut=tied; goatee; earring; bandana dcd8ce",
     "tee e6e2d8 neck=2 sleeves=9 fit=0.7; apron 3b3e48 bib=6 legs=13; trousers 4a4a52; wrap arm 18 21 c9c0ad; boots 26222a frm=18",
     "tank 3b3e48 neck=6 wide=5 fit=0.95; trousers 4a4a52; sash 8a3f38 tail=9; boots 26222a frm=16"),
    (8, "f3d2b8 dcd6cc blue 0.8 calm", "hair cut=back; moustache; hat eeeae0 rows=7 top=0.8",
     "shirt eeeae1 open=2 sleeves=22 cuff=8a3f38; trousers 40404a; apron eeeae1 bib=9 legs=14; tie 8a3f38; boots 26222a frm=18",
     "shirt eeeae1 open=6 sleeves=14; vest 5a4a44 gap=3; trousers 40404a; belt 26222a b39a5e; boots 26222a frm=17"),
    # innkeepers
    (4, "d6a27c 5a3324 brown 1.0 calm", "hair cut=swept; full",
     "shirt d9d0be open=5 sleeves=12 fit=0.5; vest 3f5048 gap=3 trim=8a7a4e; trousers 3a3532; apron cfc8b6 bib=20 legs=12; belt 2a211d; boots 2a211d frm=16",
     "shirt d9d0be open=9 sleeves=12 fit=0.5; trousers 3a3532; belt 2a211d b0904e; boots 2a211d frm=15"),
    (4, "9a623f c9c6c2 hazel 0.9 sly", "hair cut=curls; moustache; earring",
     "tee 6e3a34 neck=3 sleeves=14 fit=0.6; vest 2f2a2c gap=4 trim=b0904e; trousers 57503f; sash cfc8b6 tail=10; boots 2f2622 frm=14 cuff=43362e",
     "shirt cfc8b6 open=10 wide=3 sleeves=12; trousers 57503f; sash 6e3a34 tail=10; boots 2f2622 frm=14"),
    # doctors
    (7, "f0cdb2 2a2c38 grey 0.7 tired", "hair cut=messy; glasses c=8a8d96; stubble",
     "shirt aebcc4 open=3 sleeves=23; tie 34404c; trousers 34363e; coat e6e6e2 gap=5 tails=16 lapel=f0f0ec; belt 222026 a9a9b2; boots 222026 frm=17",
     "tee 5a6a76 neck=2 sleeves=20 fit=0.5; trousers 34363e; belt 222026 a9a9b2; boots 222026 frm=16"),
    (7, "7f5238 1d1a1c amber 0.9 calm", "hair cut=crop; full; glasses c=b08d4a",
     "tee 3a4f4c neck=2 wide=4 sleeves=23 fit=0.7; trousers 4c4640; coat dedcd2 gap=4 tails=14 sleeves=19 cuff=cfccc0; strap 5a4331; boots 2f2622 frm=15",
     "tee 3a4f4c neck=2 wide=4 sleeves=10 fit=0.7; trousers 4c4640; belt 2f2622 b08d4a; boots 2f2622 frm=15"),
]
# The jewelers (npc/SeaTalk.Trade): dark velvet, gold thread, a lens on a gold rim.
FIRST_JEWELER = 197
JEWELERS = [
    (14, "e6b894 b9b4ae amber 0.7 sly", "hair cut=back; goatee; glasses c=d8b24e",
     "shirt efe7d8 open=3 sleeves=23 cuff=d8b24e; tie 7a1f3a; vest 3a1f4e gap=2 trim=d8b24e; trousers 26222e; apron 5a3a26 bib=20 legs=7 pocket=0; belt 1f1a1e d8b24e pouch=5a3a26; boots 1f1a1e frm=17",
     "shirt efe7d8 open=8 wide=3 sleeves=15; trousers 26222e; sash 3a1f4e tail=9; necklace d8b24e; boots 1f1a1e frm=15"),
    (14, "8f5f3e 1a171b green 0.9 calm", "hair cut=crop; full; hat 14423c band=d8b24e rows=5",
     "shirt e9e0cc open=6 sleeves=23; vest 14423c gap=3 trim=d8b24e; trousers 2b2a30; coat 1c5a50 gap=6 tails=15 sleeves=20 trim=d8b24e cuff=14423c lapel=14423c; belt 211c1e d8b24e; boots 211c1e frm=14",
     "tee 14423c neck=4 wide=4 sleeves=9 fit=0.7; trousers 2b2a30; belt 211c1e d8b24e; boots 211c1e frm=14"),
]
# Those of the crews past the first twelve looks (npc/SeaRules): "skin hair eyes muscle mood", the head, a pirate's clothes.
CREW = {
    "pirate": {
        12: ("e6b48c b88a4c green 1.0 young", "hair cut=curls; headband 5a6a44 rows=3 tails=7",
             "tank c8bfa8 neck=7 wide=5 fit=0.9; vest 5a6a44 gap=5; trousers 45382e to=21; sash 8a5a34 tail=9; strap 2f241e b0904e; sandals 5b4330"),
        13: ("8a5638 1a181c amber 1.25 stern", "hair cut=bald; full; earring both=1",
             "tattoo c9a878 where=chest; tattoo 14121a kind=0; trousers 3c3a40; belt 211b1c b0904e; strap 211b1c b0904e both=1; bracers 211b1c stud=9c9ca4; boots 211b1c frm=12 straps=4a3a2e"),
        14: ("f0caa8 3a4660 grey 0.8 sly", "hair cut=undercut; slash s=1; bandana 3a3f4e rows=5",
             "shirt 8f9aa0 open=12 wide=4 sleeves=12; trousers 2f2d34; sash 5c3a4c tail=11; holster 2a2220 8c8c94; boots 2a2220 frm=13 cuff=463a34"),
        18: ("d8a47c c9c6cc teal 1.0 sly", "hair cut=long; earring; stubble; hat 2a2c36 rows=5 brim=8a8d96",
             "shirt 3a3a46 open=11 wide=4 sleeves=23; trousers 4a4a50; coat 2f4a5c gap=6 tails=18 trim=8a8d96 lapel=3f5f74 cuff=3f5f74; belt 1d1a1e 8a8d96; necklace 8a8d96 3c8f86; boots 1d1a1e frm=10 cuff=332d33"),
        19: ("b07a50 5a2e22 brown 1.2 stern", "hair cut=crest; full; slash s=0",
             "vest 4a3a4e gap=5 trim=8a6a8a lapel=5e4a62; tattoo 1c1a22 kind=1; trousers 35313a; sash 9a7a3c tail=12; bracers 2a2228 stud=9a7a3c; boots 2a2228 frm=11 cuff=463a4a"),
        22: ("e2ae86 2a2630 violet 1.1 stern", "hair cut=wolf; goatee; earring c=c9cbd4; hat 241f2c band=8a8d96 rows=6 emblem=e4ded0",
             "tank 241f2c neck=8 wide=5 fit=1.0; trousers 2c2833; coat 4c3a68 gap=6 tails=21 trim=a8a4b8 lapel=2c2833 cuff=2c2833; fur 8a8490; belt 17151a a8a4b8; gloves 17151a fingers=0; boots 17151a frm=10 straps=4c3a68"),
    },
    "marine": {
        12: ("d9a57e 6a4a34 hazel 1.0 calm", "hair cut=swept", ""), 13: ("7f5238 1b191c brown 1.1 calm", "hair cut=crop; stubble", ""),
        14: ("f2d0b4 c8a060 teal 0.9 young", "hair cut=messy", ""), 18: ("c08860 2a2a34 grey 1.0 stern", "hair cut=back; goatee", ""),
        19: ("eac0a0 8a3f2c green 1.1 calm", "hair cut=undercut; full", ""), 22: ("e0ac84 9aa0ae blue 1.1 stern", "hair cut=back; moustache; slash s=0", ""),
    },
}
# Under the Marines' outfit (their cap, shirt, trousers and boots are armour): nothing on the outer layer but the head's.
UNIFORM = "tee e6e6e4 neck=3 wide=3 sleeves=9 fit=0.7 collar=33496b cuff=33496b; trousers 2f4166; belt 26242a a9aeb8; boots 222026 frm=16"

HEAD_WORDS = {"stubble": "beard", "full": "beard", "goatee": "beard", "moustache": "beard"}


def stripes(colour, every=4, thick=2):
    return lambda x, y: (colour, y % every < thick, 0.0)


def plaid(colour):
    return lambda x, y: (colour, (y % 6 < 2) | (x % 6 < 2), np.where((y % 6 < 2) & (x % 6 < 2), -0.8, 0.0))


def checks(colour):
    return lambda x, y: (colour, (x // 3 + y // 3) % 2 == 0, 0.0)


def waves(colour):
    return lambda x, y: (colour, ((x % 6 - 2.5) ** 2 + (y % 4) ** 2 > 7) & ((x % 6 - 2.5) ** 2 + (y % 4) ** 2 < 13), 0.0)


def leaves(colour):
    return lambda x, y: (colour, ((x + 3 * (y // 6)) % 8 < 2) & (y % 6 < 3) | ((x + 3 * (y // 6)) % 8 == 2) & (y % 6 == 1), 0.0)


PATTERNS = {"stripes": stripes, "plaid": plaid, "checks": checks, "waves": waves, "leaves": leaves}


def value(word):
    if ":" in word:
        name, colour = word.split(":")
        return PATTERNS[name](rgb(colour))
    if len(word) == 6 and all(c in "0123456789abcdef" for c in word):
        return rgb(word)
    try:
        return float(word) if "." in word else int(word)
    except ValueError:
        return word


# what is under everything else, whatever the order it is written in
FIRST = ("tattoo", "scar", "trousers", "torn", "hakama", "boots", "sandals", "wrap")


def put_on(man, pieces):
    """"piece colour colour name=value; piece ..." in order, what lies under a coat before it."""
    order = [p.strip() for p in pieces.split(";") if p.strip()]
    order.sort(key=lambda p: FIRST.index(p.split()[0]) if p.split()[0] in FIRST else len(FIRST))
    for piece in order:
        words = piece.split()
        if not words:
            continue
        name, given, named = words[0], [], {}
        for word in words[1:]:
            key, _, v = word.rpartition("=")
            if key:
                named[key] = value(v)
            else:
                given.append(value(v))
        if name in HEAD_WORDS:
            named["kind"], name = name, "beard"
        getattr(man, name)(*given, **named)


HATS = ("hat", "bandana", "hood")


def person(who, head, wear, seed, bare=False):
    """One man in his clothes; {bare}: without what he has on his head."""
    tone, dye, eyes, brawn, mood = who.split()
    man = Head(9100 + seed * 7, rgb(tone), rgb(dye), eyes, float(brawn))
    pieces = [p.strip() for p in head.split(";") if not bare or p.split()[0] not in HATS]
    put_on(man, wear)
    man.rng = random.Random(4100 + seed * 13)  # (the head is the same whatever he wears)
    hair = next(p for p in pieces if p.startswith("hair"))
    man.hair(**{k: value(v) for k, v in (w.split("=") for w in hair.split()[1:])}, flat=any(p.split()[0] in HATS for p in pieces))
    man.face(mood)
    put_on(man, "; ".join(p for p in pieces if p != hair))
    return man


def of(side, look, own=False, swim=False):
    """The man of {side}'s {look}; {own}: in his own clothes, not his trade's; {swim}: in none, and nothing on his head."""
    who, head, wear, seed, bare = given(side, look, own)
    return person(who, head, "" if swim else wear, seed, bare or swim)


def given(side, look, own):
    if side == "civilian" and FIRST_MAN <= look < FIRST_MAN + len(MEN):
        return (*MEN[look - FIRST_MAN], look, False)
    if side == "civilian" and FIRST_TRADE <= look < FIRST_TRADE + len(TRADESMEN):
        _, who, head, work, plain = TRADESMEN[look - FIRST_TRADE]
        return who, head, plain if own else work, look, own
    if side == "civilian" and FIRST_JEWELER <= look < FIRST_JEWELER + len(JEWELERS):
        _, who, head, work, plain = JEWELERS[look - FIRST_JEWELER]
        return who, head, plain if own else work, look, own
    if look in CREW.get(side, ()):
        who, head, work = CREW[side][look]
        return who, head, UNIFORM if side == "marine" else work, look + (400 if side == "pirate" else 0), False
    who, head, *wear = KNOWN[side][look]
    tone, dye = adult_heads.COLOURS[side][look].split()
    bare = own and len(wear) > 1
    return f"{tone} {dye} {who}", head, UNIFORM if side == "marine" else wear[-1 if own else 0], look + (400 if side == "pirate" else 0), bare


def main():
    out = sys.argv[1]
    os.makedirs(out, exist_ok=True)
    looks = [("civilian", FIRST_MAN + i) for i in range(len(MEN))] + [("civilian", FIRST_TRADE + i) for i in range(len(TRADESMEN))] + [("civilian", FIRST_JEWELER + i) for i in range(len(JEWELERS))] + [(side, look) for side in KNOWN for look in KNOWN[side]] + [(side, look) for side in CREW for look in CREW[side]]
    for side, look in looks:
        for own in (False, True) if side == "civilian" and (look < 20 or 31 < look < 34 or look >= FIRST_TRADE) else (False,):
            man = of(side, look, own)
            man.sheet().save(os.path.join(out, f"{side}_{look}{'_own' if own else ''}.png"))
        man.shut().save(os.path.join(out, f"{side}_{look}_closed.png"))


if __name__ == "__main__":
    main()
