#!/usr/bin/env python3
# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""
The warlords' own looks (npc/WarlordRules): each one's skin, painted here from the face to the boots, the same face with its eyes shut, and
what stands off the body as boxes of its own (a straw hat, horns, a crown, a mantle of fur, a cape), drawn over the player's model by
client/npc/WarlordRenderer and moved with the part each hangs from. Every one of them is a character of HexPiece's own.

Writes src/main/resources/assets/hexhaki/textures/piece/npc/warlord_<key>.png, _closed.png and _gear.png, and
src/main/java/com/hexhaki/piece/npc/WarlordGear.java, the boxes' table.

Usage: python3 tools/warlord_skins.py [PREVIEW.png [KEY...]]
"""
import math
import os
import random
import sys

from PIL import Image

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import npc_skins as ns  # noqa: E402
from blink_lines import lash  # noqa: E402
from npc_skins import BODY, HAT, HEAD, JACKET, K, L_LEG, L_PANTS, R_LEG, R_PANTS, mix, mul, rgb  # noqa: E402

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
JAVA = os.path.join(ROOT, "src/main/java/com/hexhaki/piece/npc/WarlordGear.java")
KEYS = ("sojin", "seraphine", "halvard", "rashomaru", "valeria", "steele", "hale", "blackmaw")
# the wide arms' regions (the giants'); the others have npc_skins' slim ones
WIDE_R = {"top": (44, 16, 48, 20), "bottom": (48, 16, 52, 20), "right": (40, 20, 44, 32), "front": (44, 20, 48, 32), "left": (48, 20, 52, 32),
          "back": (52, 20, 56, 32)}
WIDE_L = {"top": (36, 48, 40, 52), "bottom": (40, 48, 44, 52), "right": (32, 52, 36, 64), "front": (36, 52, 40, 64), "left": (40, 52, 44, 64),
          "back": (44, 52, 48, 64)}
SIDES = ("right", "front", "left", "back")


def arms(wide):
    return (WIDE_R, WIDE_L) if wide else (ns.R_ARM, ns.L_ARM)


def sleeves(wide):
    r, l = arms(wide)
    return {k: (a, b + 16, c, d + 16) for k, (a, b, c, d) in r.items()}, {k: (a + 16, b, c + 16, d) for k, (a, b, c, d) in l.items()}


# ------------------------------------------------------------------------------------------------------------- the head
def hair(s, c, front, sides=16, back=16, rng=None, tips=None):
    """The hair on the head's own layer: over the top, down the sides and the back so many pixels, and the forehead's locks, one length
    a column of the face's sixteen ({front})."""
    rng = rng or s.rng

    def strand(x, y, t):
        k = 0.86 + 0.24 * ((x * 7 + 3) % 5) / 4.0 - 0.10 * t
        k += (rng.random() - 0.5) * 0.06
        base = mix(c, tips, max(0.0, t * 1.6 - 0.6)) if tips else c
        return mul(base, k)

    x0, y0, x1, y1 = HEAD["top"]
    for y in range(y0 * K, y1 * K):
        for x in range(x0 * K, x1 * K):
            s.put(x, y, strand(x, y, 0.0))
    for side, rows in (("right", sides), ("left", sides), ("back", back)):
        x0, y0, x1, y1 = HEAD[side]
        for x in range(x0 * K, x1 * K):
            n = min(16, rows + (-1 if (x * 5) % 3 == 0 and rows < 16 else 0))
            for r in range(n):
                s.put(x, y0 * K + r, strand(x, r, r / 16.0))
    x0, y0, _, _ = HEAD["front"]
    for i, n in enumerate(front):
        for r in range(n):
            s.put(x0 * K + i, y0 * K + r, strand(x0 * K + i, r, r / 16.0))


def head_skin(s, tone):
    for name, rect in HEAD.items():
        s.cloth(rect, tone, noise=0.012, top=1.02, bottom=0.94)


def face(s, at, rows):
    """Pixels on the face: rows of the sixteen from the {at}-th down; a letter's colour by the table, '.' left alone."""
    table = rows[0]
    x0, y0, _, _ = HEAD["front"]
    for r, row in enumerate(rows[1:]):
        for i, ch in enumerate(row):
            if ch != ".":
                s.put(x0 * K + i, y0 * K + at + r, table[ch])


def shut(s, tone, at, lid, columns):
    """The face with its eyes shut, as a layer of its own: the skin over them and the lids' line."""
    img = Image.new("RGBA", s.img.size, (0, 0, 0, 0))
    x0, y0, _, _ = HEAD["front"]
    for i in columns:
        for r in range(at[0], at[1] + 1):
            img.putpixel((x0 * K + i, y0 * K + r), mul(tone, 0.96) + (255,))
        img.putpixel((x0 * K + i, y0 * K + at[1]), tuple(lid) + (255,))
    return img


def bare(s, rects, tone, rows=(0, 12)):
    for rect in rects:
        x0, y0, x1, y1 = rect
        if y1 - y0 < 12:
            s.cloth(rect, tone, noise=0.012)
        else:
            s.cloth(rect, tone, rows=rows, noise=0.012, top=1.03, bottom=0.93)


def limb(part):
    return [part[k] for k in ("top", "bottom") + SIDES]


def muscles(s, tone, dark=0.86):
    """A bare chest: the breast's two plates, the belly's six, the back's."""
    x0, y0, _, _ = BODY["front"]
    d, lit = mul(tone, dark), mul(tone, 1.07)
    for x in range(1, 15):
        y = 7 - (1 if x in (1, 14) else 0) + (1 if x in (7, 8) else 0)
        s.put(x0 * K + x, y0 * K + y, d)
        s.put(x0 * K + x, y0 * K + y - 2, lit)
    for y in range(1, 20):
        s.put(x0 * K + 7, y0 * K + y, mul(tone, dark + 0.04))
        s.put(x0 * K + 8, y0 * K + y, mul(tone, dark + 0.08))
    for y in (11, 14, 17):
        for x in range(4, 12):
            s.put(x0 * K + x, y0 * K + y, d)
    x0, y0, _, _ = BODY["back"]
    for y in range(2, 20):
        s.put(x0 * K + 7, y0 * K + y, d)
        s.put(x0 * K + 8, y0 * K + y, d)
    for x in range(2, 14):
        s.put(x0 * K + x, y0 * K + 8 + (abs(x - 8) // 3), d)


def draw(s, rect, rows, table):
    """Pixels on a face of the skin, from its corner."""
    x0, y0, _, _ = rect
    for r, row in enumerate(rows):
        for i, ch in enumerate(row):
            if ch in table:
                s.put(x0 * K + i, y0 * K + r, table[ch])


def boots(s, c, frm, trim=None):
    for leg in (R_LEG, L_LEG):
        for side in SIDES:
            s.cloth(leg[side], c, rows=(frm, 12))
            s.hline(leg[side], frm, trim or c, 1.0 if trim else 1.25)
            s.hline(leg[side], 11.5, c, 0.6)
        s.cloth(leg["bottom"], mul(c, 0.6))


def trousers(s, c, folds=3):
    for leg in (R_LEG, L_LEG):
        for side in SIDES:
            s.cloth(leg[side], c)
            s.folds(leg[side], c, folds, rows=(1, 11))
        s.cloth(leg["top"], c)
        s.cloth(leg["bottom"], mul(c, 0.7))


def torso(s, c, part=BODY, rows=None):
    for side in SIDES:
        s.cloth(part[side], c, rows=rows)
    if rows is None:
        s.cloth(part["top"], c)
        s.cloth(part["bottom"], c)


# ------------------------------------------------------------------------------------------------------------- each of them
def sojin():
    """A ronin who burned his own banner: an ash-grey kimono scorched at its hems, his arms bound, a straw hat over a scarred face."""
    s = ns.Skin(901)
    tone = rgb("d9a884")
    ash, soot, ember = rgb("8b8680"), rgb("2b2826"), rgb("ff7a2a")
    head_skin(s, tone)
    hair(s, rgb("d8d4cc"), [11, 10, 7, 6, 5, 4, 5, 3, 4, 5, 4, 6, 5, 8, 10, 12], sides=16, back=16)
    t = {"b": rgb("5e5a55"), "l": rgb("1c1614"), "w": rgb("f1ece4"), "i": rgb("5fb7ff"), "I": rgb("2c6fd0"), "n": mul(tone, 0.84), "m": mul(tone, 0.6),
         "s": rgb("b0604a"), "S": rgb("8e4636"), "g": mul(tone, 0.72)}
    face(s, 6, [t,
                "..bbbb....bbbb..",
                "...bbbb..bbbs...",
                "...llll..llsl...",
                "...wIIl..lSIw...",
                "...wiin..sniw...",
                "......n.ns......",
                "......nnSn......",
                ".......s........",
                ".....mmmmmm.....",
                "....gggggggg...."])
    # the kimono, crossed at the breast, a sash low on it
    torso(s, ash)
    for side in SIDES:
        s.folds(BODY[side], ash, 4, rows=(0, 8))
    x0, y0, _, _ = BODY["front"]
    for r in range(0, 14):
        w = max(0, 5 - r // 2)
        for x in range(8 - w, 8 + w):
            s.put(x0 * K + x, y0 * K + r, mul(tone, 0.96 if abs(x - 7.5) > 1 else 0.88))
        for x, c in ((8 - w - 1, soot), (8 - w - 2, rgb("d8d2c8")), (8 + w, soot), (8 + w + 1, rgb("d8d2c8"))):
            s.put(x0 * K + x, y0 * K + r, c)
    for side in SIDES:
        s.cloth(BODY[side], soot, rows=(8, 10.5))
        s.hline(BODY[side], 9, rgb("a13a22"), 1.0, 2)
    # the haori's wide sleeves, scorched, and the arms bound under them
    r_arm, l_arm = arms(False)
    for arm in (r_arm, l_arm):
        for side in SIDES:
            s.cloth(arm[side], ash, rows=(0, 7))
            s.folds(arm[side], ash, 2, rows=(0, 6))
            s.cloth(arm[side], rgb("d6cbb8"), rows=(7, 12))
            for q in range(7, 12):
                s.hline(arm[side], q, rgb("b5a88f"))
            x0, y0, x1, _ = arm[side]
            for x in range(x0 * K, x1 * K):
                up = 1 + (x * 13 % 4)
                for q in range(up):
                    s.put(x, (y0 + 7) * K - 1 - q, ember if q == up - 1 else soot)
        s.cloth(arm["top"], ash)
        s.cloth(arm["bottom"], tone)
    # the hakama, black, pleated, its hem still glowing
    trousers(s, soot, 0)
    for leg in (R_LEG, L_LEG):
        for side in SIDES:
            x0, y0, x1, _ = leg[side]
            for x in range(x0 * K, x1 * K, 2):
                s.vline(leg[side], (x - x0 * K) / K, soot, rows=(0, 10), k=0.7)
            for x in range(x0 * K, x1 * K):
                up = 1 + (x * 11 % 5)
                for q in range(up):
                    s.put(x, (y0 + 10) * K - 1 - q, mix(ember, soot, q / 5.0))
            s.cloth(leg[side], tone, rows=(10, 12))
            s.hline(leg[side], 11, rgb("7a4a2c"), 1.0, 2)
        s.cloth(leg["bottom"], rgb("7a5636"))
    straw, dark = "straw", "straw_dark"
    gear = []
    for r, y in ((9, -8), (7, -9), (5, -10), (3, -11), (1, -12)):
        gear.append(box("head", -r, y, -r, 2 * r, 1, 2 * r, straw if r > 1 else dark, rot=(7, 0, 0), pivot=(0, 0, 0), grow=0.02 * r))
    gear += [box("body", -5, -1, -3, 10, 3, 6, "scarf"),
             box("cape", -4, 1, 0, 3, 13, 1, "scarf", rot=(4, 0, 6)), box("cape", 0, 1, 0, 3, 10, 1, "scarf", rot=(7, 0, -5)),
             box("body", -5, 8, -3, 10, 3, 6, "sash", grow=-0.4)]
    return s, shut(s, tone, (8, 10), t["l"], [3, 4, 5, 6, 9, 10, 11, 12]), gear, False


def seraphine():
    """An admiral with starlight in her hair: a navy coat of two rows of gold buttons, white breeches, black boots to the knee."""
    s = ns.Skin(902)
    tone = rgb("f6d3b8")
    navy, gold, white = rgb("1f2f5c"), rgb("e9b949"), rgb("f2f0ea")
    head_skin(s, tone)
    hair(s, rgb("f3cf6b"), [16, 14, 9, 7, 6, 5, 4, 3, 3, 4, 5, 6, 6, 8, 13, 16], tips=rgb("fff3c4"))
    t = {"b": rgb("b98a34"), "l": rgb("3a2418"), "w": rgb("ffffff"), "i": rgb("ffd76a"), "I": rgb("b5761a"), "n": mul(tone, 0.88), "m": rgb("c2574f"),
         "M": rgb("e58a7f"), "c": rgb("f3b39c"), "p": rgb("fff6d8")}
    face(s, 6, [t,
                "...bbb....bbb...",
                "..lllll..lllll..",
                "..lwIIl..lIIwl..",
                "...wIpi..pIiw...",
                "...wiii..iiiw...",
                "..cc..nnnn..cc..",
                "..cc...nn...cc..",
                ".......n........",
                "......mmmm......",
                ".......MM......."])
    torso(s, navy)
    for side in SIDES:
        s.folds(BODY[side], navy, 3, rows=(2, 9))
    x0, y0, _, _ = BODY["front"]
    for r in range(0, 6):  # the white of her shirt, a cravat, the coat's lapels
        w = 3 - r // 2
        for x in range(8 - w, 8 + w):
            s.put(x0 * K + x, y0 * K + r, white if (x + r) % 5 else mul(white, 0.9))
        s.put(x0 * K + 8 - w - 1, y0 * K + r, gold)
        s.put(x0 * K + 8 + w, y0 * K + r, gold)
    for r in range(8, 18, 3):
        for x in (4, 11):
            s.put(x0 * K + x, y0 * K + r, gold)
            s.put(x0 * K + x, y0 * K + r + 1, mul(gold, 0.7))
    for r in range(6, 24):
        s.put(x0 * K + 8, y0 * K + r, mul(navy, 0.6))
    draw(s, BODY["front"], [""] * 8 + [".........." + "..g.", "............ggg", ".............g"], {"g": rgb("ffe9a8")})
    for side in SIDES:
        s.cloth(BODY[side], white, rows=(9, 10))
        s.hline(BODY[side], 9, gold, 1.0)
        s.hline(BODY[side], 11.5, gold, 0.9)
    s.rect((x0 + 3.5, y0 + 9, x0 + 4.5, y0 + 10), gold)
    r_arm, l_arm = arms(False)
    for arm in (r_arm, l_arm):
        for side in SIDES:
            s.cloth(arm[side], navy, rows=(0, 9))
            s.folds(arm[side], navy, 2, rows=(1, 8))
            s.cloth(arm[side], white, rows=(9, 12))
            for q in (7.5, 8.5):
                s.hline(arm[side], q, gold)
        s.cloth(arm["top"], navy)
        s.cloth(arm["bottom"], mul(white, 0.9))
    trousers(s, white, 2)
    boots(s, rgb("22202a"), 5.5, gold)
    gear = [box("head", -5, -11, -5, 10, 3, 10, "white"), box("head", -4, -8, -4, 8, 1, 8, "navy_gold", grow=0.75),
            box("head", -4, 0, -3, 8, 1, 3, "black_gold", rot=(14, 0, 0), pivot=(0, -7.6, -4.2)),
            box("head", -1, -10, -6, 2, 2, 1, "gold", grow=0.1),
            box("head", -4, -2, 0, 8, 13, 1, "hair_gold", rot=(5, 0, 0), pivot=(0, -1, 3.4)),
            box("right_arm", -3, -3, -3, 5, 1, 6, "gold", grow=0.1), box("left_arm", -2, -3, -3, 5, 1, 6, "gold", grow=0.1),
            box("right_arm", -3, -2, -3, 1, 2, 6, "fringe", grow=0.12), box("left_arm", 2, -2, -3, 1, 2, 6, "fringe", grow=0.12),
            box("cape", -7, 0, 0, 14, 21, 1, "coat"), box("body", -6, -1, 1, 12, 2, 2, "white_gold")]
    return s, shut(s, tone, (8, 10), t["l"], [2, 3, 4, 5, 6, 9, 10, 11, 12, 13]), gear, False


def halvard():
    """A jarl as big as his doors: copper hair and a braided beard under an iron helm, storm runes in blue on his bare chest."""
    s = ns.Skin(903)
    tone = rgb("e0a583")
    copper, blue, hide = rgb("b4522a"), rgb("3f8fd0"), rgb("4b3626")
    head_skin(s, tone)
    hair(s, copper, [16, 13, 8, 6, 5, 4, 4, 4, 4, 4, 4, 5, 6, 8, 13, 16])
    t = {"b": mul(copper, 0.8), "l": rgb("2a1810"), "w": rgb("f4efe6"), "i": rgb("7fd0ff"), "I": rgb("2a7ab8"), "n": mul(tone, 0.82), "h": copper,
         "H": mul(copper, 0.82), "s": rgb("c47b62"), "m": rgb("6d2c20"), "u": blue}
    face(s, 6, [t,
                "..bbbbb..bbbbb..",
                "..bbbbbb.bbbbb..",
                "...lll....lll...",
                "...wIIl..lIIw...",
                "u..wiin..niiw..u",
                "uu....nnnn....uu",
                "hu...nnnnnn...uh",
                "hhhHhhhnnhhhHhhh",
                "hHhhhhHhhHhhhhHh",
                "hhhHhmmmmmmhHhhh"])
    r_arm, l_arm = arms(True)
    torso(s, tone)
    muscles(s, tone)
    glow = {"u": blue, "U": rgb("7cc4ff")}
    draw(s, BODY["front"], ["", ".uu..........uu.", "u..u........u..u", "u..uu..UU..uu..u", ".uu..uUuuUu..uu.", "......UuuU......", ".....u.UU.u.....", "....u..UU..u....",
                            ".......UU.......", "......u..u......", ".....u....u....."], glow)
    draw(s, BODY["back"], ["", ".......uu.......", "......u..u......", "..uuuu....uuuu..", ".u....uuuu....u.", ".u..uu....uu..u.", "..uu...uu...uu..", ".....uu..uu.....",
                           "....u......u....", ".....uuuuuu....."], glow)
    for side in SIDES:
        s.cloth(BODY[side], hide, rows=(9, 12))
        s.hline(BODY[side], 9, rgb("d9a441"), 0.9)
        s.hline(BODY[side], 11, hide, 0.6)
    x0, y0, _, _ = BODY["front"]
    s.rect((x0 + 2.5, y0 + 9, x0 + 5.5, y0 + 11.5), rgb("d9a441"))
    s.rect((x0 + 3.5, y0 + 9.7, x0 + 4.5, y0 + 10.8), blue)
    for arm in (r_arm, l_arm):
        bare(s, limb(arm), tone)
        for side in SIDES:
            s.hline(arm[side], 2.5, blue)
            s.hline(arm[side], 3.5, blue)
            for x in range(arm[side][0] * K, arm[side][2] * K, 2):
                s.put(x, int((arm[side][1] + 3) * K), rgb("7cc4ff"))
            s.cloth(arm[side], hide, rows=(7.5, 12))
            for q in (8, 9.5, 11):
                s.hline(arm[side], q, rgb("8d8f98"), 1.0, 1)
        s.cloth(arm["bottom"], mul(tone, 0.9))
    trousers(s, rgb("33404f"), 3)
    for leg in (R_LEG, L_LEG):
        for side in SIDES:
            s.cloth(leg[side], hide, rows=(7, 12))
            for q in (7.5, 9, 10.5):
                s.hline(leg[side], q, rgb("a88a62"))
        s.cloth(leg["bottom"], mul(hide, 0.6))
    gear = [box("head", -5, -10, -5, 10, 5, 10, "iron", grow=-0.2), box("head", -4, -11, -4, 8, 1, 8, "iron"),
            box("head", -1, -12, -5, 2, 7, 10, "bronze", grow=0.05), box("head", -1, -6, -6, 2, 4, 1, "bronze"),
            box("head", -5, -5, -5, 1, 5, 3, "iron", grow=0.05), box("head", 4, -5, -5, 1, 5, 3, "iron", grow=0.05),
            # iron wings at the temples
            box("head", 0, -6, 0, 1, 7, 4, "wing", rot=(-28, 0, -14), pivot=(-5.2, -7, 0)), box("head", -1, -6, 0, 1, 7, 4, "wing", rot=(-28, 0, 14), pivot=(5.2, -7, 0)),
            box("head", 0, -5, 2, 1, 5, 4, "wing", rot=(-44, 0, -14), pivot=(-5.4, -6, 0)), box("head", -1, -5, 2, 1, 5, 4, "wing", rot=(-44, 0, 14), pivot=(5.4, -6, 0)),
            # his beard, braided
            box("head", -4, -2, -6, 8, 4, 2, "beard"), box("head", -3, 2, -6, 2, 5, 2, "braid"), box("head", 1, 2, -6, 2, 5, 2, "braid"),
            box("head", -1, 2, -6, 2, 3, 2, "beard"),
            box("body", -7, -2, -4, 14, 4, 8, "fur", grow=0.35), box("right_arm", -5, -3, -3, 6, 4, 6, "fur", grow=0.2), box("left_arm", -1, -3, -3, 6, 4, 6, "fur", grow=0.2),
            box("cape", -8, 1, 1, 16, 20, 1, "storm")]
    return s, shut(s, tone, (8, 10), t["l"], [3, 4, 5, 6, 9, 10, 11, 12]), gear, True


def rashomaru():
    """The ogre of the old tales: red hide, a white mane, two horns, tusks, a sacred rope round his waist and a tiger's skin under it."""
    s = ns.Skin(904)
    tone = rgb("b23a2a")
    black, white = rgb("2a0f0e"), rgb("ece6da")
    head_skin(s, tone)
    hair(s, white, [13, 9, 5, 3, 2, 2, 1, 1, 1, 1, 2, 2, 3, 5, 9, 13])
    t = {"b": white, "l": black, "w": rgb("ffd84a"), "i": rgb("fff2b0"), "I": rgb("2a0f0e"), "n": mul(tone, 0.72), "m": rgb("3a0d0b"), "t": rgb("f4ecd8"),
         "k": black, "h": white}
    face(s, 5, [t,
                ".bbb........bbb.",
                "..bbbb.nn.bbbb..",
                "...lbbbnnbbbl...",
                "...lwwI..Iwwl...",
                "...lwiI..Iiwl...",
                ".kk.lll..lll.kk.",
                ".kkk..nnnn..kkk.",
                "..kk.nnnnnn.kk..",
                "...mmmmmmmmmm...",
                "...mttmttmttm...",
                "h...mmmmmmmm...h"])
    r_arm, l_arm = arms(True)
    torso(s, tone)
    muscles(s, tone, 0.78)
    flame = {"k": black}
    draw(s, BODY["front"], ["kk............kk", "kkk..........kkk", ".kkk........kkk.", "k.kk........kk.k", "kk..k......k..kk", ".k............k."], flame)
    draw(s, BODY["back"], ["......kkkk......", ".kk..kk..kk..kk.", "..kk.k.kk.k.kk..", "...kkk.kk.kkk...", "..kk.k.kk.k.kk..", ".kk..kk..kk..kk.", "......kkkk......",
                           ".......kk.......", ".......kk......."], flame)
    for arm in (r_arm, l_arm):
        bare(s, limb(arm), tone)
        for side in SIDES:
            x0, y0, x1, _ = arm[side]
            for x in range(x0 * K, x1 * K):
                for q in range(4 + (x * 7 % 5)):
                    if (x + q) % 4 < 2:
                        s.put(x, y0 * K + 2 + q, black)
            s.cloth(arm[side], rgb("3b3a40"), rows=(8, 11))
            s.hline(arm[side], 8, rgb("d9a441"))
            s.hline(arm[side], 10.5, rgb("d9a441"))
        s.cloth(arm["bottom"], mul(tone, 0.8))
    for leg in (R_LEG, L_LEG):
        bare(s, limb(leg), tone)
        for side in SIDES:
            tiger(s, leg[side], (0, 5))
            s.cloth(leg[side], rgb("d8ccb0"), rows=(8, 11))
            for q in (8.5, 9.5, 10.5):
                s.hline(leg[side], q, rgb("a89a78"))
    gear = []
    for side in (-1, 1):  # the horns: three lengths, each turned back in a little
        x, y, roll = 3.0 * side, -7.0, 48.0 * side
        for w, h, turn, m in ((3, 4, -20, "horn_low"), (2, 5, -26, "horn"), (1, 4, 0, "horn_tip")):
            gear.append(box("head", -w / 2.0, -h, -w / 2.0, w, h, w, m, rot=(10, 0, roll), pivot=(x, y, -2.0), grow=0.25 if w < 3 else 0.1))
            a = math.radians(roll)
            x += math.sin(a) * (h - 0.4)
            y -= math.cos(a) * (h - 0.4)
            roll += turn * side
    gear += [box("head", -5, -9, 1, 10, 12, 4, "mane", rot=(8, 0, 0)), box("head", -4, 2, 2, 8, 6, 3, "mane", rot=(14, 0, 0)),
             box("body", -5, 9, -3, 10, 2, 6, "rope", grow=0.15), box("body", 3, 8, -4, 3, 4, 1, "rope"), box("body", -4, 11, -4, 1, 4, 1, "paper", grow=-0.2),
             box("body", -1, 11, -4, 1, 5, 1, "paper", grow=-0.2), box("body", 2, 11, -4, 1, 4, 1, "paper", grow=-0.2),
             # his beads, below the chin, and the tusks out of the lower jaw
             box("body", -5, 0.4, -3.6, 10, 2, 1, "beads"), box("body", -6, 0.4, -3, 1, 2, 6, "beads"), box("body", 5, 0.4, -3, 1, 2, 6, "beads"),
             box("body", -5, 0.4, 2.6, 10, 2, 1, "beads"), box("body", -2, 2.4, -3.6, 4, 2, 1, "beads"),
             box("head", -3, -3.2, -4.7, 1, 2, 1, "tusk", grow=-0.12), box("head", 2, -3.2, -4.7, 1, 2, 1, "tusk", grow=-0.12),
             box("right_leg", -3, -1, -3, 5, 6, 6, "tiger"), box("left_leg", -2, -1, -3, 5, 6, 6, "tiger")]
    return s, shut(s, tone, (8, 11), black, [2, 3, 4, 5, 6, 9, 10, 11, 12, 13]), gear, True


def tiger(s, rect, rows):
    c, k = rgb("e0962c"), rgb("26180f")
    s.cloth(rect, c, rows=rows)
    x0, y0, x1, _ = rect
    for x in range(x0 * K, x1 * K):
        for y in range(int((y0 + rows[0]) * K), int((y0 + rows[1]) * K)):
            if (y + int(1.5 * math.sin(x * 0.9))) % 4 == 0 and (x * 3 + y) % 7:
                s.put(x, y, k)


def valeria():
    """The night queen: a pale face, black hair that ends in crimson, a corset laced with it, a high collar and a crown of thorns."""
    s = ns.Skin(905)
    tone = rgb("f3dcd2")
    black, blood, silver = rgb("1b161f"), rgb("a3122f"), rgb("c9cad6")
    head_skin(s, tone)
    hair(s, rgb("28202e"), [16, 16, 13, 9, 7, 5, 3, 2, 3, 4, 6, 8, 10, 13, 16, 16], tips=rgb("8e1230"))
    t = {"b": rgb("2a1f2c"), "l": rgb("1a1018"), "w": rgb("ffffff"), "i": rgb("ff4a5e"), "I": rgb("a30f2c"), "n": mul(tone, 0.9), "m": rgb("8e0f2a"),
         "M": rgb("c8203f"), "c": rgb("efc0b8"), "p": rgb("ffd0d4"), "d": rgb("5b2438")}
    face(s, 6, [t,
                "...bbb....bbb...",
                "..llllll.lllll..",
                ".llwIIl..lIIwll.",
                "..dwIpi..pIiwd..",
                "...dwii..iiwd...",
                "......n..n......",
                ".......nn.......",
                "......n..n......",
                "......mmmm..l...",
                ".......MM......."])
    torso(s, black)
    x0, y0, _, _ = BODY["front"]
    for r in range(0, 7):  # her throat and shoulders
        for x in range(3, 13):
            if r < 3 or abs(x - 7.5) < 6.5 - r * 0.7:
                s.put(x0 * K + x, y0 * K + r, mul(tone, 1.0 if r < 5 else 0.93))
    draw(s, BODY["front"], ["", "", "......r..r......", ".......rr.......", ".......RR.......", ".......rr......."], {"r": silver, "R": blood})
    for side in SIDES:
        s.cloth(BODY[side], blood, rows=(7, 10.5))
        s.hline(BODY[side], 7, silver)
        s.hline(BODY[side], 10.5, silver)
        s.folds(BODY[side], blood, 2, rows=(7, 10))
    for r in range(15, 21):
        s.put(x0 * K + 7 + r % 2, y0 * K + r, silver)
    for r in range(7, 14):
        for x in (3, 12):
            s.put(x0 * K + x, y0 * K + r, mix(black, blood, 0.6))
    r_arm, l_arm = arms(False)
    for arm in (r_arm, l_arm):
        bare(s, limb(arm), tone)
        for side in SIDES:
            s.cloth(arm[side], black, rows=(4.5, 12))
            s.hline(arm[side], 4.5, silver)
            s.hline(arm[side], 9, blood)
            s.folds(arm[side], black, 1, rows=(5, 11))
        s.cloth(arm["bottom"], black)
    trousers(s, black, 2)
    boots(s, rgb("2a1f2c"), 4, silver)
    for leg in (R_LEG, L_LEG):
        for r in range(5, 11):
            s.put(leg["front"][0] * K + 3 + r % 2, (leg["front"][1] + r) * K, blood)
    gear = [box("head", -5, -9, -5, 10, 1, 10, "onyx", grow=-0.25)]
    for x, h in ((-4, 2), (-2, 3), (0, 5), (2, 3), (4, 2)):
        gear.append(box("head", x - 0.5, -9 - h, -5, 1, h, 1, "onyx" if h < 5 else "ruby", grow=0.05))
    for z in (-3, 0, 3):
        gear += [box("head", -5, -11, z, 1, 2, 1, "onyx"), box("head", 4, -11, z, 1, 2, 1, "onyx")]
    gear += [box("head", -4, -1, 0, 8, 14, 1, "hair_night", rot=(4, 0, 0), pivot=(0, -1, 3.4)),
             box("body", -5, -6, 0, 10, 7, 1, "collar", rot=(-16, 0, 0), pivot=(0, 0, 2.4)),
             box("body", 0, -5, -3, 1, 6, 5, "collar", rot=(0, 0, -20), pivot=(-5.2, 0, 0.6)), box("body", -1, -5, -3, 1, 6, 5, "collar", rot=(0, 0, 20), pivot=(5.2, 0, 0.6)),
             box("cape", -7, 0, 0, 14, 22, 1, "night"),
             box("right_arm", -3, -3, -3, 4, 3, 6, "onyx_plate", grow=0.1), box("left_arm", -1, -3, -3, 4, 3, 6, "onyx_plate", grow=0.1),
             box("right_arm", -5, -4, -1, 3, 1, 2, "ruby", rot=(0, 0, 24)), box("left_arm", 2, -4, -1, 3, 1, 2, "ruby", rot=(0, 0, -24)),
             # the coat's skirts, open before her
             box("right_leg", -3, -1, -2, 1, 10, 5, "night", grow=0.05), box("left_leg", 2, -1, -2, 1, 10, 5, "night", grow=0.05)]
    return s, shut(s, tone, (8, 10), t["l"], [1, 2, 3, 4, 5, 6, 9, 10, 11, 12, 13, 14]), gear, False


def suit(s, c, shirt, tie, buttons, wide, cuff):
    """A buttoned suit under an admiral's coat: jacket, shirt and tie, sleeves to the cuffs."""
    torso(s, c)
    for side in SIDES:
        s.folds(BODY[side], c, 3, rows=(2, 9))
    x0, y0, _, _ = BODY["front"]
    for r in range(0, 9):
        w = 4 - r // 2
        for x in range(8 - w, 8 + w):
            s.put(x0 * K + x, y0 * K + r, shirt if (x + r) % 4 else mul(shirt, 0.92))
        for x in (8 - w - 1, 8 + w):
            s.put(x0 * K + x, y0 * K + r, mul(c, 1.35))
    for r in range(1, 9):
        for x in (7, 8):
            s.put(x0 * K + x, y0 * K + r, mul(tie, 0.8 if (r + x) % 3 == 0 else 1.0))
    for r in range(9, 24):
        s.put(x0 * K + 8, y0 * K + r, mul(c, 0.6))
    for r in range(10, 18, 3):
        for x in (4, 11):
            s.put(x0 * K + x, y0 * K + r, buttons)
            s.put(x0 * K + x, y0 * K + r + 1, mul(buttons, 0.7))
    for side in SIDES:
        s.cloth(BODY[side], mul(c, 0.55), rows=(9.5, 10.5))
    s.rect((x0 + 3.5, y0 + 9.5, x0 + 4.5, y0 + 10.5), buttons)
    for arm in arms(wide):
        for side in SIDES:
            s.cloth(arm[side], c, rows=(0, 9))
            s.folds(arm[side], c, 2, rows=(1, 8))
            s.hline(arm[side], 8.5, cuff)
        s.cloth(arm["top"], c)


def steele():
    """The Marines' iron admiral: a jaw like an anvil, cropped iron-grey hair, a scar through his brow, his fists in black steel."""
    s = ns.Skin(911)
    tone = rgb("b98362")
    iron, navy, gold, steel = rgb("8f959e"), rgb("22305a"), rgb("e9b949"), rgb("2a2d36")
    head_skin(s, tone)
    hair(s, iron, [9, 7, 4, 3, 3, 2, 2, 2, 2, 2, 2, 3, 3, 4, 7, 9], sides=6, back=8, tips=rgb("6b7078"))
    stubble = mul(tone, 0.74)
    t = {"b": rgb("5f646c"), "l": rgb("20140f"), "w": rgb("f2efe8"), "i": rgb("9fd0f0"), "I": rgb("3c6f98"), "n": mul(tone, 0.82), "m": rgb("6b342a"),
         "g": stubble, "G": mul(tone, 0.66), "s": rgb("e3b79b"), "k": mul(tone, 0.6)}
    face(s, 5, [t,
                "............s...",
                "..bbbbb..bbsbb..",
                "..bbbbbk.kbsbbb.",
                "...llll..llsll..",
                "...wIil..liIw...",
                "...kiin..niik...",
                "......nnnnn.....",
                ".g...nnnnnn...g.",
                "gg....kkkk....gg",
                "ggGgmmmmmmmmgGgg",
                "gGgggggGGgggggGg"])
    suit(s, navy, rgb("f2f0ea"), rgb("8e1f2a"), gold, True, gold)
    r_arm, l_arm = arms(True)
    for arm in (r_arm, l_arm):  # the gauntlets
        for side in SIDES:
            s.cloth(arm[side], steel, rows=(8, 12))
            s.hline(arm[side], 8, rgb("7d8592"))
            s.hline(arm[side], 10, rgb("565d6b"))
            s.hline(arm[side], 11, mul(steel, 0.6))
        s.cloth(arm["bottom"], mul(steel, 0.9))
    trousers(s, rgb("1b2648"), 2)
    boots(s, rgb("17161c"), 7.5, rgb("4a4d57"))
    gear = [box("body", -5, -2, -3, 10, 3, 6, "admiral", grow=0.1), box("body", -5, -4, 1, 10, 4, 2, "admiral", rot=(-12, 0, 0), pivot=(0, 0, 2)),
            box("right_arm", -5, -3, -3, 6, 5, 6, "admiral", grow=0.15), box("left_arm", -1, -3, -3, 6, 5, 6, "admiral", grow=0.15),
            box("right_arm", -6, -4, -3, 6, 1, 6, "gold", grow=0.1), box("left_arm", 0, -4, -3, 6, 1, 6, "gold", grow=0.1),
            box("right_arm", -6, -3, -3, 1, 3, 6, "fringe", grow=0.12), box("left_arm", 5, -3, -3, 1, 3, 6, "fringe", grow=0.12),
            box("right_arm", -4, 6, -3, 6, 5, 6, "gauntlet", grow=0.05), box("left_arm", -2, 6, -3, 6, 5, 6, "gauntlet", grow=0.05),
            box("cape", -9, -1, 0, 18, 23, 1, "admiral_back"),
            box("head", -0.5, -0.5, -2.7, 1, 1, 3, "cigar", rot=(8, -14, 0), pivot=(1.5, -1.6, -4))]
    return s, shut(s, tone, (8, 10), t["l"], [3, 4, 5, 6, 9, 10, 11, 12]), gear, True


def hale():
    """The Marines' white gale: long and pale, silver hair blown back, ice in his eyes, a cap low over them and a coat like a snowdrift."""
    s = ns.Skin(912)
    tone = rgb("ecc9b4")
    silver, ice, gold, navy = rgb("dfe6ee"), rgb("7fb6dc"), rgb("e9b949"), rgb("26365f")
    head_skin(s, tone)
    hair(s, silver, [16, 13, 9, 7, 5, 4, 4, 3, 3, 4, 5, 5, 8, 10, 14, 16], sides=16, back=16, tips=rgb("a9c4dc"))
    t = {"b": rgb("b4bfcc"), "l": rgb("2c2a34"), "w": rgb("ffffff"), "i": rgb("bfeaff"), "I": rgb("3f8fc4"), "n": mul(tone, 0.86), "m": rgb("a8645a"),
         "k": mul(tone, 0.78)}
    face(s, 6, [t,
                "...bbb....bbb...",
                "..bbbbb..bbbbb..",
                "...llll..llll...",
                "...wIil..liIw...",
                "...kiin..niik...",
                "......n.........",
                "......nn........",
                "................",
                "......mmmmm.....",
                "........kk......"])
    suit(s, rgb("4b7ba6"), rgb("f6f7f9"), navy, silver, False, silver)
    for arm in arms(False):  # white gloves
        for side in SIDES:
            s.cloth(arm[side], rgb("f4f5f7"), rows=(9, 12))
            s.hline(arm[side], 9, rgb("c3ccd6"))
        s.cloth(arm["bottom"], rgb("dfe3e8"))
    trousers(s, rgb("e9ebee"), 2)
    boots(s, rgb("22242e"), 6, silver)
    gear = [box("head", -5, -10, -5, 10, 3, 10, "white"), box("head", -4, -8, -4, 8, 1, 8, "navy_gold", grow=0.75),
            box("head", -4, 0, -3, 8, 1, 3, "black_gold", rot=(16, 0, 0), pivot=(0, -7.2, -4.2)), box("head", -1, -9, -6, 2, 2, 1, "gold", grow=0.1),
            box("head", -4, -2, 0, 8, 5, 2, "hair_silver", rot=(16, 0, 0), pivot=(0, -1, 3.2)),
            box("body", -5, -3, 1, 10, 4, 2, "pale_fur", grow=0.32), box("body", -5, -2, -3, 3, 3, 5, "pale_fur", grow=0.32), box("body", 2, -2, -3, 3, 3, 5, "pale_fur", grow=0.32),
            box("right_arm", -4, -3, -3, 5, 5, 6, "admiral", grow=0.15), box("left_arm", -1, -3, -3, 5, 5, 6, "admiral", grow=0.15),
            box("right_arm", -5, -4, -3, 5, 1, 6, "gold", grow=0.1), box("left_arm", 0, -4, -3, 5, 1, 6, "gold", grow=0.1),
            box("right_arm", -5, -3, -3, 1, 2, 6, "fringe", grow=0.12), box("left_arm", 4, -3, -3, 1, 2, 6, "fringe", grow=0.12),
            box("cape", -8, -1, 0, 16, 23, 1, "admiral_back"),
            box("right_leg", -3, -1, -2, 1, 9, 5, "admiral", grow=0.05), box("left_leg", 2, -1, -2, 1, 9, 5, "admiral", grow=0.05)]
    return s, shut(s, tone, (8, 10), t["l"], [3, 4, 5, 6, 9, 10, 11, 12]), gear, False


def blackmaw():
    """The scourge of the East Blue: a shaven skull, a jaw inked black with a beast's teeth over it, one dead eye, a red coat lined with fur."""
    s = ns.Skin(913)
    tone = rgb("a8744f")
    ink, bone, gold = rgb("1d1716"), rgb("efe6cf"), rgb("e0a93a")
    head_skin(s, tone)
    x0, y0, x1, y1 = HEAD["top"]
    for x in range(x0 * K + 6, x0 * K + 10):  # a strip of hair left down the middle
        for y in range(y0 * K, y1 * K):
            s.put(x, y, mul(ink, 1.0 + 0.4 * ((x + y) % 3)))
    for y in range(0, 10):
        for x in range(6, 10):
            s.put(HEAD["back"][0] * K + x, y0 * K + 16 + y, mul(ink, 1.0 + 0.4 * ((x + y) % 3)))
    t = {"b": rgb("2a1c16"), "l": rgb("1a100c"), "w": rgb("f0e6d6"), "i": rgb("ff8a3a"), "I": rgb("a83a12"), "n": mul(tone, 0.78), "k": ink, "t": bone,
         "d": rgb("c9d2d6"), "D": rgb("9aa4aa"), "s": rgb("7d4632"), "h": ink}
    face(s, 4, [t,
                "......hhhh......",
                "..........s.....",
                "..bbbbb..bbsbb..",
                "...bbbbn.nbsb...",
                "...llll..lslll..",
                "...wIil..lDds...",
                "...niin..nddsn..",
                "k.....nnnn....sk",
                "kk...nnnnnn...kk",
                "kkkktkktkktkkkkk",
                "kktkttkttkttktkk",
                "kkkkkkkkkkkkkkkk"])
    for side in ("right", "left"):  # the ink runs back along the jaw
        x0, y0, _, _ = HEAD[side]
        for x in range(16):
            at = 11 + abs(x - 15 if side == "right" else x) // 3
            for y in range(at, 16):
                s.put(x0 * K + x, y0 * K + y, ink)
    r_arm, l_arm = arms(True)
    torso(s, tone)
    muscles(s, tone, 0.8)
    claw = {"k": ink, "r": rgb("7d4632")}
    draw(s, BODY["front"], ["", ".k............k.", "..kk........kk..", "...kkk....kkk...", "..k.kkk..kkk.k..", "...k..k..k..k...", "....r...........", ".....rr.........",
                            ".......rr.......", ".........rr....."], claw)
    for side in SIDES:
        s.cloth(BODY[side], rgb("3a2a22"), rows=(9, 12))
        s.hline(BODY[side], 9, gold)
    x0, y0, _, _ = BODY["front"]
    s.rect((x0 + 2.5, y0 + 9, x0 + 5.5, y0 + 11.5), gold)
    s.rect((x0 + 3.2, y0 + 9.7, x0 + 4.8, y0 + 10.8), ink)
    for arm in (r_arm, l_arm):
        bare(s, limb(arm), tone)
        for side in SIDES:
            s.cloth(arm[side], rgb("7c1f1c"), rows=(0, 5))
            s.folds(arm[side], rgb("7c1f1c"), 2, rows=(0, 5))
            s.cloth(arm[side], rgb("d9ccb2"), rows=(8.5, 12))
            for q in (9, 10, 11):
                s.hline(arm[side], q, rgb("a8987a"))
        s.cloth(arm["top"], rgb("7c1f1c"))
        s.cloth(arm["bottom"], mul(tone, 0.85))
    trousers(s, rgb("3b3f4a"), 3)
    boots(s, rgb("33231a"), 6, gold)
    gear = [box("body", -4, 0, -4, 4, 4, 8, "dark_fur", rot=(0, 0, -8), pivot=(-2.5, 0, 0), grow=0.3), box("body", 0, 0, -4, 4, 4, 8, "dark_fur", rot=(0, 0, 8), pivot=(2.5, 0, 0), grow=0.3),
            box("body", -5, -3, 2, 10, 4, 3, "dark_fur", grow=0.35),
            box("right_arm", -5, -3, -3, 6, 5, 6, "crimson", grow=0.2), box("left_arm", -1, -3, -3, 6, 5, 6, "crimson", grow=0.2),
            box("right_arm", -6, -4, -3, 6, 1, 6, "gold", grow=0.05), box("left_arm", 0, -4, -3, 6, 1, 6, "gold", grow=0.05),
            box("right_arm", -7, -7, -1, 1, 4, 2, "tusk"), box("left_arm", 6, -7, -1, 1, 4, 2, "tusk"),
            box("right_arm", -5, -6, -2, 1, 3, 1, "tusk"), box("left_arm", 4, -6, -2, 1, 3, 1, "tusk"),
            box("cape", -9, 0, 1, 18, 21, 1, "crimson_back"),
            box("body", -4, 3, -3, 8, 1, 1, "gold", grow=-0.1), box("body", -3, 4, -3, 6, 1, 1, "gold", grow=-0.1), box("body", -1, 5, -4, 2, 2, 1, "gold"),
            box("head", -5, -3, -1, 1, 2, 1, "gold", grow=0.05), box("head", 4, -3, -1, 1, 2, 1, "gold", grow=0.05)]
    return s, shut(s, tone, (8, 10), t["l"], [3, 4, 5, 6, 9, 10, 11, 12]), gear, True


WARLORDS = {"sojin": sojin, "seraphine": seraphine, "halvard": halvard, "rashomaru": rashomaru, "valeria": valeria, "steele": steele, "hale": hale,
            "blackmaw": blackmaw}


# ------------------------------------------------------------------------------------------------------------- the boxes
PARTS = ("head", "body", "right_arm", "left_arm", "right_leg", "left_leg", "cape")
SHEET = 128  # the gear sheet's units a side, K pixels each


def box(part, x, y, z, w, h, d, material, rot=(0, 0, 0), pivot=(0, 0, 0), grow=0.0):
    return {"part": part, "at": (x, y, z), "size": (int(w), int(h), int(d)), "material": material, "rot": rot, "pivot": pivot, "grow": grow}


def pack(gear):
    """A place for each box's six faces on the sheet, in rows, the tallest first."""
    x = y = row = 0
    for b in sorted(gear, key=lambda b: -(b["size"][1] + b["size"][2])):
        w, h, d = b["size"]
        across, down = 2 * (w + d), h + d
        if x + across > SHEET:
            x, y, row = 0, y + row, 0
        if y + down > SHEET:
            raise SystemExit("the gear does not fit its sheet")
        b["uv"] = (x, y)
        x += across
        row = max(row, down)


# the marks on two of the coats' backs, a cell a pixel: an anchor, and a beast's open jaws
ANCHOR = ("......##......", ".....#..#.....", ".....#..#.....", "......##......", "...########...", "......##......", "......##......", "......##......",
          "......##......", "#.....##.....#", "##....##....##", "###...##...###", ".###..##..###.", "..##########..", "....######....", "......##......")
MAW = ("..##......##..", ".####....####.", "##############", "###o##..##o###", "##############", ".############.", ".#.##.##.##.#.", "..#..#..#..#..",
       "..............", "..#..#..#..#..", ".#.##.##.##.#.", ".############.", "..##########..", "....######....")


def emblem(base, rows, ink, down, ends=None):
    """A cloth with a mark on its back ({down} pixels from the top), of the cells of {rows}; a ragged one's edges stop at {ends}."""
    def colour(u, v, x, y, f):
        if ends is not None and (f == "bottom" or f in ("right", "left") and y > ends):
            return None
        c = base(u, v, x, y, f)
        if f != "back" or c is None:
            return c
        wide = round(x / u - 0.5 / u) if u else 0
        i, j = x - (wide - len(rows[0])) // 2, y - down
        return mul(ink, 1.0 - 0.1 * v) if 0 <= j < len(rows) and 0 <= i < len(rows[0]) and rows[j][i] == "#" else c
    return colour


def material(name, rng):
    """name -> colour of a pixel: (across 0..1, down 0..1, column, row, face) of a box's face."""
    n = lambda a: 1.0 + (rng.random() - 0.5) * 2 * a  # noqa: E731
    gold = rgb("e9b949")

    def metal(c):
        return lambda u, v, x, y, f: mul(c, (1.25 if y == 0 or x == 0 else 1.02 - 0.3 * v) * n(0.04))

    def hairy(c, tip=None):
        return lambda u, v, x, y, f: mul(mix(c, tip or c, max(0.0, v * 1.5 - 0.5)), 0.82 + 0.3 * ((x * 7 + y // 5 * 3) % 5) / 4.0 + 0.03 * n(0.5))

    def cloth(c, trim=None, inside=None, ragged=0):
        def colour(u, v, x, y, f):
            if ragged and f in ("front", "back") and y > ragged[0] - (x * 7 + x // 3 * 5) % ragged[1]:
                return None
            base = inside if inside and f == "front" else c
            fold = 0.92 + 0.12 * math.sin(x * 1.1) * min(1.0, v * 1.6 + 0.25)
            if trim and f in ("front", "back") and (u < 0.06 or u > 0.94 or v > 0.95):
                return mul(trim, n(0.04))
            return mul(base, fold * (1.04 - 0.16 * v) * n(0.03))
        return colour

    straw = rgb("c9a45c")
    table = {
        "straw": lambda u, v, x, y, f: mul(straw, (0.72 if (x if f in ("top", "bottom") else y) % 3 == 0 else 1.05 if (x + y) % 5 else 0.9)
                                           * (0.62 if f == "bottom" else 1.0) * n(0.05)),
        "straw_dark": lambda u, v, x, y, f: mul(straw, 0.7 * n(0.05)),
        "scarf": cloth(rgb("9c2f1f"), ragged=(23, 4)), "sash": cloth(rgb("2b2826")),
        "white": cloth(rgb("f4f2ec")), "white_gold": cloth(rgb("f4f2ec"), gold),
        "navy_gold": lambda u, v, x, y, f: gold if y == 1 else mul(rgb("1f2f5c"), n(0.04)),
        "black_gold": lambda u, v, x, y, f: gold if (f == "front" or f in ("top", "bottom") and v < 0.2) else mul(rgb("17161c"), 1.3 - 0.5 * v),
        "gold": metal(gold), "fringe": lambda u, v, x, y, f: mul(gold, 0.7 if x % 2 else 1.1),
        "hair_gold": hairy(rgb("f3cf6b"), rgb("fff3c4")), "hair_night": hairy(rgb("28202e"), rgb("a3122f")),
        "coat": cloth(rgb("f4f2ec"), gold, rgb("24386e")),
        "iron": metal(rgb("8a93a0")), "bronze": metal(rgb("b98a3e")), "wing": lambda u, v, x, y, f: mul(rgb("aeb8c6"), (0.75 if y % 3 == 2 else 1.08) * n(0.03)),
        "beard": hairy(rgb("b4522a")), "braid": lambda u, v, x, y, f: gold if y in (7, 8) else mul(rgb("b4522a"), 0.75 if (x + y) % 4 == 0 else 1.05),
        "fur": lambda u, v, x, y, f: mul(mix(rgb("5d5148"), rgb("cfc4b2"), ((x * 5 + y * 3) % 7) / 6.0 * 0.6 + 0.25 * rng.random()), 1.05 - 0.25 * v),
        "storm": cloth(rgb("2b5f93"), None, rgb("1b3a5c"), ragged=(39, 6)),
        "horn_low": lambda u, v, x, y, f: gold if y in (1, 2) else mul(rgb("8b7a5e"), (0.85 if y % 3 == 0 else 1.05) * n(0.04)),
        "horn": lambda u, v, x, y, f: mul(mix(rgb("efe4c8"), rgb("8b7a5e"), v), (0.88 if y % 3 == 0 else 1.04) * n(0.03)),
        "horn_tip": lambda u, v, x, y, f: mul(mix(rgb("2a2320"), rgb("efe4c8"), v), n(0.03)),
        "tusk": metal(rgb("f4ecd8")),
        "mane": hairy(rgb("ece6da"), rgb("bdb4a4")),
        "rope": lambda u, v, x, y, f: mul(rgb("d8c08a"), (0.7 if (x + y) % 4 == 0 else 1.05) * n(0.04)),
        "paper": lambda u, v, x, y, f: mul(rgb("f6f3ea"), 0.86 if (y // 2 + x) % 2 else 1.0),
        "beads": lambda u, v, x, y, f: mul(rgb("3a1512") if x // 4 % 3 else rgb("d9a441"), (0.6 if x % 4 == 0 else 1.25 if x % 4 == 1 and y == 1 else 1.0)),
        "tiger": lambda u, v, x, y, f: None if y > 10 + (x * 5) % 3 and f in SIDES else mul(rgb("26180f"), 1.0)
        if (y + int(1.5 * math.sin(x * 0.9))) % 4 == 0 and (x * 3 + y) % 7 else mul(rgb("e0962c"), n(0.05)),
        "onyx": metal(rgb("2c2733")), "onyx_plate": lambda u, v, x, y, f: rgb("c9cad6") if y == 5 or f == "top" and x in (0, 1) else mul(rgb("2c2733"), 1.3 - 0.4 * v),
        "ruby": metal(rgb("d01f3f")), "collar": cloth(rgb("1b161f"), rgb("c9cad6"), rgb("a3122f")),
        "night": cloth(rgb("1b161f"), rgb("8e1230"), rgb("a3122f")),
        "admiral": cloth(rgb("f3f1ea"), gold),
        "admiral_back": emblem(cloth(rgb("f3f1ea"), gold, rgb("22305a")), ANCHOR, rgb("22305a"), 12),
        "gauntlet": lambda u, v, x, y, f: mul(rgb("3a3f4b"), (1.7 if y % 4 == 0 else 1.0 - 0.25 * v) * n(0.05)),
        "cigar": lambda u, v, x, y, f: rgb("ff7a2a") if f == "front" else mul(rgb("6b4426"), n(0.08)),
        "hair_silver": hairy(rgb("dfe6ee"), rgb("a9c4dc")),
        "pale_fur": lambda u, v, x, y, f: mul(mix(rgb("c7d3de"), rgb("ffffff"), ((x * 5 + y * 3) % 7) / 6.0 * 0.6 + 0.3 * rng.random()), 1.02 - 0.2 * v),
        "dark_fur": lambda u, v, x, y, f: mul(mix(rgb("241c1a"), rgb("6a5648"), ((x * 5 + y * 3) % 7) / 6.0 * 0.6 + 0.3 * rng.random()), 1.05 - 0.25 * v),
        "crimson": cloth(rgb("7c1f1c"), rgb("e0a93a")),
        "crimson_back": emblem(cloth(rgb("7c1f1c"), None, rgb("2a1614"), ragged=(39, 6)), MAW, rgb("1d1716"), 8, 32),
    }
    return table[name]


def faces(w, h, d):
    """Where vanilla's box lays its faces on a sheet, from its corner: name -> (x, y, w, h)."""
    return {"right": (0, d, d, h), "front": (d, d, w, h), "left": (d + w, d, d, h), "back": (2 * d + w, d, w, h), "top": (d, 0, w, d), "bottom": (d + w, 0, w, d)}


def sheet(gear, seed):
    img = Image.new("RGBA", (SHEET * K, SHEET * K), (0, 0, 0, 0))
    rng = random.Random(seed)
    for b in gear:
        colour = material(b["material"], rng)
        for name, (fx, fy, fw, fh) in faces(*b["size"]).items():
            for y in range(fh * K):
                for x in range(fw * K):
                    c = colour((x + 0.5) / (fw * K), (y + 0.5) / (fh * K), x, y, name)
                    if c is not None:
                        img.putpixel(((b["uv"][0] + fx) * K + x, (b["uv"][1] + fy) * K + y), tuple(int(v) for v in c[:3]) + (255,))
    return img


def number(v):
    return ("%.3f" % v).rstrip("0").rstrip(".") + "F"


def java(made):
    rows = []
    for key in KEYS:
        gear, wide = made[key][2], made[key][3]
        rows.append("        // " + key)
        rows.append("        {")
        for b in gear:
            cells = [PARTS.index(b["part"])] + list(b["at"]) + list(b["size"]) + [b["grow"]] + list(b["uv"]) + list(b["pivot"]) + list(b["rot"])
            rows.append("            {" + ", ".join(number(float(c)) for c in cells) + "},")
        rows.append("        },")
    body = """package com.hexhaki.piece.npc;

/**
 * What stands off the warlords' bodies, pure (tools/warlord_skins.py paints and writes it): each one's boxes, by npc/WarlordRules.Who's
 * order: the part it hangs from ({@link #PARTS}), its corner, its size and how far it is grown (model pixels, y down, the front toward -z),
 * its place on the sheet ({@link #SHEET} units a side), the point it turns about and its turn (degrees).
 */
public final class WarlordGear {
    /** The parts by number: the player model's, and a cape that hangs from the body's shoulders and swings. */
    public static final String[] PARTS = {%s};
    public static final int CAPE = %d;
    public static final int SHEET = %d;
    /** Whether each has a man's broad arms (else the slim ones). */
    public static final boolean[] WIDE = {%s};

    private static final float[][][] BOXES = {
%s
    };

    private WarlordGear() {
    }

    public static float[][] of(WarlordRules.Who who) {
        return BOXES[who.ordinal()];
    }
}
""" % (", ".join('"%s"' % p for p in PARTS), PARTS.index("cape"), SHEET, ", ".join("true" if made[k][3] else "false" for k in KEYS), "\n".join(rows))
    head = open(os.path.join(ROOT, "src/main/java/com/hexhaki/piece/npc/WarlordRules.java")).read().split("package ")[0]
    with open(JAVA, "w") as f:
        f.write(head + body)


def main():
    made = {}
    for i, key in enumerate(KEYS):
        s, closed, gear, wide = WARLORDS[key]()
        pack(gear)
        made[key] = (s.img, closed, gear, wide, sheet(gear, 7000 + i))
    if len(sys.argv) > 1:
        import warlord_preview
        warlord_preview.sheet({k: v for k, v in made.items() if k in (sys.argv[2:] or KEYS)}, sys.argv[1])
        return
    for key, (skin, closed, gear, wide, gears) in made.items():
        skin.save(os.path.join(ns.OUT, "warlord_%s.png" % key))
        lash(closed).save(os.path.join(ns.OUT, "warlord_%s_closed.png" % key))
        gears.save(os.path.join(ns.OUT, "warlord_%s_gear.png" % key))
        print("%s: %d boxes" % (key, len(gear)))
    java(made)


if __name__ == "__main__":
    main()
