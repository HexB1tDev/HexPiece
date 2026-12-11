#!/usr/bin/env python3
# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""5.3.7: the Block Homies' faces (soru/BlockHomieRules OPEN .. DOZE), pixel art laid over the front of any block: 16 x 16 a frame,
4 across; rows 0-1 the dark-ink set (for light and middle blocks: dirt, stone, sand, planks, gold), rows 2-3 the same faces in pale ink
(for dark blocks: obsidian, coal, blackstone; client/soru/BlockHomieRenderer picks the set by the block's map colour).
Out: src/main/resources/assets/hexhaki/textures/piece/soru/block_homie_face.png (64 x 64).

Usage: python3 tools/block_homie_face.py [out.png] [--big]
"""
import os
import sys

from PIL import Image

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
OUT = os.path.join(ROOT, "src/main/resources/assets/hexhaki/textures/piece/soru/block_homie_face.png")

INK = (30, 21, 21, 255)
PALE = (238, 230, 222, 255)
WHITE = (248, 246, 242, 255)
GLINT = (255, 255, 255, 255)
MOUTH = (92, 24, 28, 255)
TONGUE = (222, 104, 110, 255)
BLUSH = (236, 120, 130, 150)  # cheeks, half see-through: the block shows under them

DARK_SET = {"line": INK, "eye": INK, "glint": GLINT}
PALE_SET = {"line": PALE, "eye": PALE, "glint": None}


def frame(draw, pal):
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    px = img.load()

    def put(x, y, c):
        if c is not None and 0 <= x < 16 and 0 <= y < 16:
            px[x, y] = c

    draw(put, pal)
    return img


# x: 0 the left of the front as one looks at it (the homie's right eye), y: 0 the top. Eyes at x 4-5 and 10-11, rows 5-7.
EYES = (4, 10)


def eye_open(put, pal, x0):
    for x in (x0, x0 + 1):
        for y in (5, 6, 7):
            put(x, y, pal["eye"])
    put(x0, 5, pal["glint"])


def eye_closed(put, pal, x0, droop=False):
    """A closed eye: a blink is a happy curve (its ends up), asleep a flat lid."""
    put(x0 - 1, 7 if droop else 6, pal["line"])
    put(x0, 7, pal["line"])
    put(x0 + 1, 7, pal["line"])
    put(x0 + 2, 7 if droop else 6, pal["line"])


def caret(put, pal, x0):
    """^ : an eye squeezed shut in a laugh."""
    put(x0 - 1, 7, pal["line"])
    put(x0, 6, pal["line"])
    put(x0 + 1, 6, pal["line"])
    put(x0 + 2, 7, pal["line"])


def smile(put, pal):
    put(5, 10, pal["line"])
    put(10, 10, pal["line"])
    for x in range(6, 10):
        put(x, 11, pal["line"])


def cheeks(put):
    for x, y in ((2, 9), (3, 9), (12, 9), (13, 9)):
        put(x, y, BLUSH)


def open_face(put, pal):
    for x0 in EYES:
        eye_open(put, pal, x0)
    smile(put, pal)


def blink_face(put, pal):
    for x0 in EYES:
        eye_closed(put, pal, x0)
    smile(put, pal)


def laugh_face(put, pal):
    for x0 in EYES:
        caret(put, pal, x0)
    # a big open mouth: upper teeth, the dark inside, a tongue
    for x in range(5, 11):
        put(x, 9, pal["line"])
        put(x, 10, WHITE)
        put(x, 11, MOUTH)
        put(x, 12, pal["line"])
    for y in (10, 11):
        put(4, y, pal["line"])
        put(11, y, pal["line"])
    put(7, 11, TONGUE)
    put(8, 11, TONGUE)
    cheeks(put)


def angry_face(put, pal):
    # brows slanting down to the middle
    for x, y in ((2, 4), (3, 4), (4, 5), (5, 5)):
        put(x, y, pal["line"])
    for x, y in ((10, 5), (11, 5), (12, 4), (13, 4)):
        put(x, y, pal["line"])
    for x0 in EYES:
        for x in (x0, x0 + 1):
            put(x, 6, pal["eye"])
            put(x, 7, pal["eye"])
    # gritted teeth
    for x in range(5, 11):
        put(x, 10, pal["line"])
        put(x, 12, pal["line"])
        put(x, 11, WHITE)
    put(4, 11, pal["line"])
    put(11, 11, pal["line"])
    put(7, 11, INK)  # the gaps between the teeth dark in both sets
    put(9, 11, INK)


def hurt_face(put, pal):
    # > <
    for x, y in ((3, 5), (4, 6), (5, 6), (3, 7)):
        put(x, y, pal["line"])
    for x, y in ((12, 5), (11, 6), (10, 6), (12, 7)):
        put(x, y, pal["line"])
    # a wobbly mouth
    for x, y in ((5, 11), (6, 10), (7, 11), (8, 10), (9, 11), (10, 10)):
        put(x, y, pal["line"])


def sleepy_face(put, pal):
    # heavy lids over half-open eyes
    for x0 in EYES:
        put(x0 - 1, 6, pal["line"])
        put(x0, 6, pal["line"])
        put(x0 + 1, 6, pal["line"])
        put(x0 + 2, 6, pal["line"])
        put(x0, 7, pal["eye"])
        put(x0 + 1, 7, pal["eye"])
    # a small yawn
    put(7, 10, pal["line"])
    put(8, 10, pal["line"])
    put(6, 11, pal["line"])
    put(9, 11, pal["line"])
    put(7, 11, MOUTH)
    put(8, 11, MOUTH)
    put(7, 12, pal["line"])
    put(8, 12, pal["line"])


def grin_face(put, pal):
    # a cheeky wink and a wide grin
    eye_open(put, pal, EYES[0])
    caret(put, pal, EYES[1])
    put(4, 10, pal["line"])
    put(11, 10, pal["line"])
    for x in range(5, 11):
        put(x, 11, pal["line"])
    for x in range(6, 10):
        put(x, 10, WHITE)
    cheeks(put)


def doze_face(put, pal):
    for x0 in EYES:
        eye_closed(put, pal, x0, droop=True)
    put(7, 11, pal["line"])
    put(8, 11, pal["line"])


FACES = [open_face, blink_face, laugh_face, angry_face, hurt_face, sleepy_face, grin_face, doze_face]


def sheet():
    out = Image.new("RGBA", (64, 64), (0, 0, 0, 0))
    for s, pal in enumerate((DARK_SET, PALE_SET)):
        for i, f in enumerate(FACES):
            out.paste(frame(f, pal), ((i % 4) * 16, (i // 4 + 2 * s) * 16))
    return out


def main():
    args = [a for a in sys.argv[1:] if not a.startswith("--")]
    path = args[0] if args else OUT
    os.makedirs(os.path.dirname(path), exist_ok=True)
    img = sheet()
    img.save(path)
    if "--big" in sys.argv:
        img.resize((64 * 8, 64 * 8), Image.NEAREST).save(path.replace(".png", "_big.png"))
    print("wrote", path)


if __name__ == "__main__":
    main()
