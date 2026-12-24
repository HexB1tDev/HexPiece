# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""The blanket and the pillow of the scenes in bed (cosy/CosyBlanket): textures/piece/cosy/blanket.png, a quilt in greys that takes the bed's
colour, stitched squares with a heart on every other one, its turned-down hem in the top eighth; pillow.png, white linen with a seam."""
import os
import random

from PIL import Image, ImageDraw

OUT = os.path.join(os.path.dirname(os.path.dirname(os.path.abspath(__file__))), "src/main/resources/assets/hexhaki/textures/piece/cosy")
HEART = ("..........", ".##.##....", "#######...", "#######...", ".#####....", "..###.....", "...#......")


def main():
    os.makedirs(OUT, exist_ok=True)
    rng = random.Random(1207)
    quilt = Image.new("RGBA", (64, 64))
    for y in range(64):
        for x in range(64):
            if y < 8:  # the hem: the sheet folded over
                v = 244 - (10 if y in (0, 7) else 0) - (14 if y == 5 and x % 2 == 0 else 0) - rng.randrange(5)
                quilt.putpixel((x, y), (v, v, min(255, v + 3), 255))
                continue
            row, col = (y - 8) // 8, x // 8
            v = 206 if (row + col) % 2 == 0 else 178
            py, px = (y - 8) % 8, x % 8
            if py == 0 or px == 0:  # a seam, stitched
                v -= 34 if (x + y) % 2 == 0 else 18
            elif py == 1 or px == 1:
                v += 12
            if (row + col) % 2 == 0 and py < 7 and px < 7:
                heart = HEART[py][px] if px < 7 else "."
                if heart == "#":
                    v = 250
            v = max(0, min(255, v - rng.randrange(7)))
            quilt.putpixel((x, y), (v, v, v, 255))
    quilt.save(os.path.join(OUT, "blanket.png"), optimize=True)
    pillow = Image.new("RGBA", (16, 16))
    for y in range(16):
        for x in range(16):
            v = 246 - rng.randrange(6)
            if x in (0, 15) or y in (0, 15):
                v = 214
            elif x in (1, 14) or y in (1, 14):
                v = 230 if (x + y) % 2 else 238
            pillow.putpixel((x, y), (v, v, min(255, v + 4), 255))
    pillow.save(os.path.join(OUT, "pillow.png"), optimize=True)


# ---------------------------------------------------------------------------------------------------- the bed HUD's icons (ui/CosyHudView)

INK = (74, 32, 44, 255)
YOU = ((96, 148, 206), (64, 104, 164), (246, 206, 172))
THEM = ((226, 108, 136), (178, 70, 104), (250, 214, 186))
SKIN = ((250, 212, 180), (222, 168, 138))
ROSE = ((236, 92, 116), (190, 52, 84), (255, 178, 186))
GOLD = ((250, 206, 96), (216, 152, 52), (255, 240, 178))
CREAM = ((252, 244, 228), (222, 204, 184), (255, 255, 255))


class Icon:
    """A 16x16 picture: flat shapes, no smoothing, inked all round at the end."""

    def __init__(self):
        self.im = Image.new("RGBA", (16, 16))
        self.d = ImageDraw.Draw(self.im)

    def dots(self, colour, *at):
        for x, y in at:
            if 0 <= x < 16 and 0 <= y < 16:
                self.im.putpixel((x, y), tuple(colour[:3]) + (255,))
        return self

    def rows(self, colour, x, y, *rows):
        for j, row in enumerate(rows):
            for i, ch in enumerate(row):
                if ch == "#":
                    self.dots(colour, (x + i, y + j))
        return self

    def box(self, colour, x0, y0, x1, y1):
        self.d.rectangle((x0, y0, x1, y1), fill=tuple(colour[:3]) + (255,))
        return self

    def round(self, colour, x0, y0, x1, y1):
        self.d.ellipse((x0, y0, x1, y1), fill=tuple(colour[:3]) + (255,))
        return self

    def done(self):
        out = self.im.copy()
        for y in range(16):
            for x in range(16):
                if self.im.getpixel((x, y))[3] == 0:
                    near = [(x + dx, y + dy) for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1))]
                    if any(0 <= a < 16 and 0 <= b < 16 and self.im.getpixel((a, b))[3] for a, b in near):
                        out.putpixel((x, y), INK)
        return out


BIG_HEART = (".###...###.", "#####.#####", "###########", "###########", "###########", ".#########.", "..#######..", "...#####...", "....###....", ".....#.....")


def heart(i, x, y, c=ROSE):
    i.rows(c[0], x, y, *BIG_HEART)
    i.rows(c[1], x, y, "...........", "...........", "..........#", ".........##", "........###", ".......###.", "......###..", ".....###...", "....###....", ".....#.....")
    return i.dots(c[2], (x + 2, y + 1), (x + 1, y + 2), (x + 2, y + 2), (x + 3, y + 1))


def lying(i, who, x, y, down, face=0):
    """Somebody in bed from above: a head, and a body under it to row {down}; {face}: -1 or 1 to a side."""
    i.box(who[0], x, y + 4, x + 3, down).box(who[1], x + 3 if face <= 0 else x, y + 4, x + 3 if face <= 0 else x, down)
    i.box(who[1], x, y, x + 3, y + 3).box(who[2], x + (0 if face < 0 else 1), y + 1, x + (3 if face > 0 else 2), y + 2)
    return i


def icons():
    out = {}
    # a hand down through hair
    i = Icon()
    for k, x in enumerate((2, 5, 8, 11)):
        i.box(((176, 110, 62), (150, 88, 48))[k % 2], x, 6, x + 2, 14).dots((206, 146, 92), (x, 7), (x, 8), (x + 1, 10))
    i.box(SKIN[0], 4, 2, 11, 6).box(SKIN[0], 4, 7, 5, 9).box(SKIN[0], 7, 7, 8, 10).box(SKIN[0], 10, 7, 11, 9).box(SKIN[1], 6, 3, 6, 6).box(SKIN[1], 9, 3, 9, 6)
    i.box(YOU[0], 4, 1, 11, 2)
    out["hair"] = i
    # arms about a heart
    i = heart(Icon(), 2, 1)
    i.box(YOU[0], 1, 8, 3, 12).box(YOU[0], 3, 11, 8, 13).box(YOU[1], 3, 13, 8, 13).box(SKIN[0], 8, 11, 9, 13)
    i.box(THEM[0], 12, 8, 14, 12).box(THEM[0], 10, 10, 12, 12).box(SKIN[0], 8, 9, 9, 10)
    out["hold"] = i
    # lips
    i = Icon()
    i.rows(ROSE[0], 1, 4, "...###..###...", ".############.", "##############", ".............." )
    i.rows(ROSE[1], 1, 7, "##############", "..............", "..............")
    i.rows(ROSE[0], 1, 8, "..##########..", "..##########..", "...########...", ".....####.....")
    i.dots(ROSE[2], (4, 5), (5, 5), (5, 9), (6, 9), (7, 9))
    out["kiss"] = i
    # two hands laced
    i = Icon()
    i.box(YOU[0], 1, 9, 4, 13).box(THEM[0], 11, 9, 14, 13).box(SKIN[0], 3, 6, 8, 11).box(SKIN[1], 8, 6, 12, 11)
    for k, y in enumerate((4, 6, 8, 10)):
        i.box(SKIN[0] if k % 2 == 0 else SKIN[1], 5, y, 10, y + 1)
    i.box(YOU[1], 1, 13, 4, 13).box(THEM[1], 11, 13, 14, 13).dots(ROSE[0], (7, 1), (9, 1), (7, 2), (8, 2), (9, 2), (8, 3))
    out["hands"] = i
    # a feather
    i = Icon()
    for k in range(11):
        w = (1, 2, 3, 3, 3, 3, 2, 2, 1, 0, 0)[k]
        x, y = 12 - k, 2 + k
        i.box((250, 232, 190) if k % 3 else (236, 200, 140), x - w, y - (w > 1), x + w // 2, y)
    for k in range(13):
        i.dots(GOLD[1], (13 - k, 1 + k))
    out["tickle"] = i
    # turning over
    i = Icon()
    i.box(CREAM[0], 4, 6, 11, 10).box(CREAM[1], 4, 10, 11, 10).box(CREAM[2], 5, 6, 7, 6)
    i.rows(ROSE[0], 1, 1, "...#..........", "..##########..", "...#.......#..", "...........#..")
    i.rows(YOU[0], 1, 11, "..#...........", "..#.......#...", "..##########..", "..........#...")
    out["pose"] = i
    # the morning
    i = Icon()
    i.round(GOLD[0], 4, 5, 11, 12).box(CREAM[0], 1, 11, 14, 13).box(CREAM[1], 1, 13, 14, 13).dots(GOLD[2], (6, 7), (7, 6), (6, 8))
    i.dots(GOLD[0], (7, 2), (8, 2), (7, 3), (8, 3), (2, 5), (3, 6), (13, 5), (12, 6), (1, 9), (2, 9), (13, 9), (14, 9))
    out["up"] = i
    # the ways of lying, from above
    out["back"] = lying(lying(Icon(), YOU, 3, 2, 13), THEM, 9, 2, 13)
    out["spoon"] = lying(lying(Icon(), YOU, 4, 2, 13, 1), THEM, 8, 3, 13, 1).box(YOU[0], 6, 8, 10, 9).box(SKIN[0], 11, 8, 11, 9)
    out["face"] = lying(lying(Icon(), YOU, 3, 2, 13, 1), THEM, 9, 2, 13, -1).box(YOU[0], 6, 8, 9, 8)
    i = lying(Icon(), YOU, 4, 1, 13)
    out["chest"] = i.box(THEM[0], 9, 8, 12, 13).box(THEM[1], 6, 6, 9, 9).box(THEM[2], 6, 7, 7, 8).box(THEM[0], 9, 9, 11, 10)
    i = Icon()
    i.box(THEM[0], 7, 6, 11, 12).box(THEM[1], 7, 1, 11, 5).box(THEM[2], 7, 3, 9, 5).box(THEM[0], 3, 11, 11, 13).box(THEM[1], 3, 13, 11, 13)
    out["lap"] = i.box(YOU[1], 5, 7, 8, 10).box(YOU[2], 5, 7, 6, 9).box(YOU[0], 1, 8, 4, 10)
    # words
    out["love"] = heart(Icon(), 2, 3)
    i = Icon().box(CREAM[0], 2, 2, 13, 9).box(CREAM[1], 2, 9, 13, 9).box(CREAM[0], 4, 10, 6, 11).dots(CREAM[0], (4, 12))
    out["day"] = i.box(GOLD[1], 4, 4, 11, 4).box(GOLD[1], 4, 6, 9, 6)
    i = Icon().round(CREAM[0], 2, 1, 13, 9).box(CREAM[0], 4, 11, 5, 12).dots(CREAM[0], (2, 14))
    out["think"] = i.rows(ROSE[0], 5, 3, ".#.#.", "#####", "#####", ".###.", "..#..")
    i = Icon().box(SKIN[0], 2, 3, 6, 11).box(SKIN[1], 4, 5, 5, 8).box(SKIN[0], 3, 12, 5, 13)
    out["whisper"] = i.dots(ROSE[0], (9, 6), (9, 7), (9, 8), (11, 4), (11, 5), (12, 6), (12, 7), (12, 8), (11, 9), (11, 10))
    i = Icon().box((150, 126, 214), 6, 2, 13, 4).box((150, 126, 214), 6, 2, 7, 11).box((150, 126, 214), 12, 2, 13, 9)
    out["hum"] = i.round((186, 164, 240), 2, 9, 7, 13).round((186, 164, 240), 8, 7, 13, 11)
    i = Icon().round(GOLD[2], 2, 2, 12, 12)
    i.d.ellipse((6, 0, 15, 9), fill=(0, 0, 0, 0))
    out["sleep"] = i.dots((190, 210, 255), (10, 2), (11, 2), (12, 2), (11, 3), (10, 4), (11, 4), (12, 4), (13, 6), (14, 6), (13, 7))
    i = Icon().rows(CREAM[0], 2, 3, "....#.......", "...##.......", "..#########.", ".##########.", "..#########.", "...##...###.", "....#...###.", "......#####.", "......####..")
    out["return"] = i
    # a cradle, a heart over it
    i = Icon().box((176, 124, 74), 2, 8, 13, 11).box((142, 94, 54), 2, 11, 13, 11).box((206, 156, 100), 2, 7, 3, 7).box((206, 156, 100), 12, 5, 13, 7)
    i.box(CREAM[0], 4, 7, 11, 8).box(THEM[2], 9, 6, 11, 7).box((142, 94, 54), 3, 12, 4, 12).box((142, 94, 54), 11, 12, 12, 12)
    i.box((176, 124, 74), 2, 13, 3, 13).box((176, 124, 74), 12, 13, 13, 13).box((142, 94, 54), 4, 14, 11, 14)
    out["baby"] = i.dots(ROSE[0], (5, 1), (7, 1), (4, 2), (5, 2), (6, 2), (7, 2), (8, 2), (5, 3), (6, 3), (7, 3), (6, 4)).dots(ROSE[2], (5, 2))
    # three stars and the stroke through them
    i = Icon()
    for x0, y0, x1, y1 in ((3, 11, 7, 4), (7, 4, 12, 10)):
        i.d.line((x0, y0, x1, y1), fill=(150, 178, 232, 255))
    for x, y in ((3, 11), (7, 4), (12, 10)):
        i.dots(GOLD[0], (x - 1, y), (x + 1, y), (x, y - 1), (x, y + 1)).dots(GOLD[2], (x, y))
    out["trace"] = i
    # one that falls
    i = Icon()
    for k in range(7):
        i.dots((150, 178, 232) if k > 3 else (206, 222, 252), (8 + k, 7 - k))
        if k < 5:
            i.dots((178, 202, 244), (9 + k, 8 - k), (7 + k, 6 - k))
    i.box(GOLD[0], 3, 8, 7, 12).dots(GOLD[0], (5, 6), (5, 7), (1, 10), (2, 10), (8, 10), (9, 10), (5, 13), (5, 14)).box(GOLD[2], 4, 9, 6, 11)
    out["wish"] = i.dots(GOLD[1], (3, 12), (7, 12), (7, 8), (3, 8))
    # an eye
    i = Icon().rows(CREAM[0], 1, 4, "....######....", "..##########..", ".############.", "##############", ".############.", "..##########..", "....######....")
    i.round((106, 146, 214), 5, 4, 10, 10).box((44, 34, 62), 7, 6, 8, 8).dots(CREAM[2], (6, 5), (7, 5))
    out["look"] = i
    # one head on the other's chest
    i = lying(Icon(), YOU, 4, 2, 14, 1)
    i.box(THEM[1], 8, 5, 11, 8).box(THEM[2], 7, 6, 9, 7).box(THEM[0], 8, 9, 11, 14).box(THEM[1], 11, 9, 11, 14).box(THEM[0], 5, 9, 8, 10)
    out["closer"] = i
    return out


ORDER = ("hair", "hold", "kiss", "hands", "tickle", "pose", "up", "back", "spoon", "face", "chest", "lap", "love", "day", "think", "whisper", "hum", "sleep", "return", "baby", "trace", "wish", "look", "closer")


def hud():
    sheet = Image.new("RGBA", (128, 64))
    made = icons()
    for n, name in enumerate(ORDER):
        sheet.alpha_composite(made[name].done(), (n % 8 * 16, n // 8 * 16))
    full = heart(Icon(), 1, 2)
    empty = heart(Icon(), 1, 2, ((92, 52, 62), (74, 40, 50), (118, 72, 82)))
    sheet.alpha_composite(full.done(), (0, 48))
    sheet.alpha_composite(empty.done(), (16, 48))
    sheet.save(os.path.join(OUT, "hud.png"), optimize=True)


# ---------------------------------------------------------------------------------------------------- the staring contest's (ui/StareHudView)

FACE = ((250, 214, 138), (226, 172, 88), (255, 238, 186))


def head(i, tilt=0):
    """A round little face, nothing on it yet."""
    i.round(FACE[1], 1, 1, 14, 14).round(FACE[0], 1, 1, 13, 13)
    return i.dots(FACE[2], (4, 3), (5, 2), (6, 2), (3, 4))


def stares():
    dark = (74, 32, 44)
    out = {}
    # an eye narrowed against the wind
    i = Icon().rows(CREAM[0], 1, 6, "..##########..", "##############", ".############.")
    i.box((106, 146, 214), 6, 6, 9, 8).box((44, 34, 62), 7, 6, 8, 8)
    i.box(dark, 2, 5, 13, 5).box(dark, 1, 6, 2, 6).box(dark, 13, 6, 14, 6).box(dark, 3, 9, 12, 9)
    i.dots((178, 216, 244), (2, 2), (3, 2), (4, 2), (5, 1), (9, 3), (10, 3), (11, 2), (12, 2), (4, 12), (5, 12), (6, 13), (10, 12), (11, 13), (12, 13))
    out["squint"] = i
    # a lip bitten
    i = head(Icon()).box(dark, 4, 5, 5, 7).box(dark, 9, 5, 10, 7)
    out["bite"] = i.box(ROSE[1], 4, 10, 10, 11).box(CREAM[2], 6, 10, 8, 10).dots(ROSE[2], (4, 11), (10, 11))
    # a deep breath
    i = Icon().rows((150, 206, 236), 1, 3, ".......###....", "......#...#...", "..........#...", "##########....", "..............", "############..", "............#.", "......##....#.",
                    "........#.##..", ".....##.#.....", ".......#......")
    out["breathe"] = i.dots((222, 242, 252), (1, 6), (2, 6), (3, 6), (1, 8), (2, 8), (3, 8), (4, 8))
    # the tongue out
    i = head(Icon()).box(dark, 4, 5, 5, 6).dots(dark, (9, 5), (10, 6), (10, 5), (9, 6), (8, 5), (11, 5))
    out["silly"] = i.box(dark, 4, 9, 10, 9).box((240, 96, 124), 6, 10, 9, 13).box((206, 62, 96), 7, 10, 7, 12)
    # one eye shut
    i = head(Icon()).box(dark, 4, 5, 5, 7).box(dark, 8, 6, 11, 6).dots(dark, (8, 7), (11, 7)).box(dark, 5, 10, 9, 10).dots(dark, (4, 9), (10, 9))
    out["wink"] = i.rows(ROSE[0], 10, 0, ".#.#.", "#####", ".###.", "..#..")
    # nose to nose
    i = Icon().round(YOU[1], 0, 3, 7, 12).round(YOU[0], 0, 3, 6, 11).round(THEM[1], 8, 3, 15, 12).round(THEM[0], 9, 3, 15, 11)
    i.dots(dark, (4, 6), (4, 7), (11, 6), (11, 7)).box(SKIN[0], 6, 7, 7, 8).box(SKIN[2] if len(SKIN) > 2 else SKIN[0], 8, 7, 9, 8)
    out["lean"] = i.dots(ROSE[0], (7, 1), (9, 1), (7, 2), (8, 2), (9, 2), (8, 3))
    # a word behind a hand
    i = head(Icon()).box(dark, 3, 5, 4, 7).box(dark, 8, 5, 9, 7).box(dark, 5, 10, 7, 11)
    out["secret"] = i.box(SKIN[0], 10, 6, 13, 13).box(SKIN[1], 11, 6, 11, 11).box(SKIN[1], 13, 7, 13, 12).box(YOU[0], 10, 13, 14, 15)
    # a star with a smile for somebody
    i = Icon().rows(GOLD[0], 1, 1, "......##......", "......##......", ".....####.....", ".....####.....", "##############", ".############.", "..##########..", "...########...",
                    "...########...", "..####..####..", "..###....###..", "..#........#..")
    out["praise"] = i.dots(GOLD[2], (7, 3), (7, 4), (6, 5), (5, 6), (4, 5)).dots(dark, (6, 6), (6, 7), (9, 6), (9, 7)).box(dark, 7, 9, 8, 9)
    return out


STARES = ("squint", "bite", "breathe", "silly", "wink", "lean", "secret", "praise")


def stare():
    sheet = Image.new("RGBA", (128, 16))
    made = stares()
    for n, name in enumerate(STARES):
        sheet.alpha_composite(made[name].done(), (n * 16, 0))
    sheet.save(os.path.join(OUT, "stare.png"), optimize=True)


# ---------------------------------------------------------------------------------------------------- hand in hand (ui/NearHudView)


def two(i, x=0, y=3):
    """Two heads from the side, face to face."""
    i.box(YOU[1], 1 + x, y, 6 + x, y + 6).box(YOU[2], 4 + x, y + 2, 6 + x, y + 6)
    return i.box(THEM[1], 9 - x, y, 14 - x, y + 6).box(THEM[2], 9 - x, y + 2, 11 - x, y + 6)


def nears():
    dark = (74, 32, 44)
    out = {"stroke": icons()["hair"], "hug": icons()["hold"], "whisper": icons()["whisper"], "back": icons()["return"]}
    # one behind the other, an arm round
    i = Icon().box(YOU[1], 2, 1, 7, 6).box(YOU[2], 5, 3, 7, 6).box(YOU[0], 2, 7, 6, 14).box(THEM[1], 8, 3, 13, 8).box(THEM[2], 11, 5, 13, 8).box(THEM[0], 8, 9, 12, 14)
    out["behind"] = i.box(YOU[0], 5, 9, 11, 10).box(SKIN[0], 12, 9, 13, 10)
    # nose to nose
    i = two(Icon(), 0, 4).dots(dark, (4, 7), (11, 7)).box(SKIN[0], 7, 8, 8, 9)
    out["noses"] = i.dots(ROSE[0], (6, 0), (8, 0), (5, 1), (6, 1), (7, 1), (8, 1), (9, 1), (6, 2), (7, 2), (8, 2), (7, 3))
    # a finger on a nose
    i = Icon().box(THEM[1], 8, 2, 14, 11).box(THEM[2], 8, 5, 12, 11).box(dark, 10, 6, 10, 7).box(SKIN[1], 7, 8, 8, 9)
    i.box(YOU[0], 0, 9, 1, 13).box(SKIN[0], 1, 9, 4, 12).box(SKIN[0], 4, 9, 6, 9).box(SKIN[1], 2, 12, 4, 12)
    out["boop"] = i.dots(GOLD[0], (5, 4), (6, 6), (4, 6), (3, 5))
    # cheeks between two hands
    i = Icon().box(THEM[1], 4, 2, 11, 4).box(THEM[2], 4, 5, 11, 12).box(dark, 5, 6, 6, 6).box(dark, 9, 6, 10, 6).dots(dark, (7, 10), (8, 10), (7, 9), (8, 9))
    i.box(SKIN[0], 1, 7, 4, 11).box(SKIN[0], 11, 7, 14, 11).box(SKIN[1], 1, 11, 4, 11).box(SKIN[1], 11, 11, 14, 11).box(YOU[0], 1, 12, 3, 14).box(YOU[0], 12, 12, 14, 14)
    out["squish"] = i.dots(ROSE[0], (5, 8), (10, 8))
    # round and round
    i = Icon().box(THEM[1], 6, 1, 9, 4).box(THEM[2], 7, 3, 8, 4).box(THEM[0], 6, 5, 9, 8).rows(THEM[0], 3, 9, "..######..", ".########.", "##########")
    i.box(SKIN[0], 3, 5, 5, 6).box(SKIN[0], 10, 5, 12, 6)
    out["twirl"] = i.rows(GOLD[0], 1, 12, "#............#", "##..........##", "..##########..")
    # lips on a cheek
    i = Icon().box(YOU[1], 5, 2, 14, 4).box(YOU[2], 5, 5, 14, 13).box(dark, 12, 6, 12, 8).dots(ROSE[2], (12, 10), (13, 10))
    out["cheek"] = i.rows(ROSE[0], 2, 7, ".##.##..", "#######.", "#######.", ".#####..", "..###...").rows(ROSE[1], 2, 9, "#######.")
    # ... on a brow
    i = Icon().box(THEM[1], 2, 1, 13, 4).box(THEM[2], 3, 5, 12, 13).box(dark, 4, 10, 6, 10).box(dark, 9, 10, 11, 10)
    out["brow"] = i.rows(ROSE[0], 5, 4, ".#..#.", "######", "######", ".####.").rows(ROSE[1], 5, 6, "######")
    # laid back over an arm
    i = Icon().box(YOU[1], 5, 1, 9, 5).box(YOU[2], 4, 3, 6, 5).box(YOU[0], 8, 6, 12, 14)
    i.box(THEM[1], 0, 6, 4, 9).box(THEM[2], 2, 5, 4, 7).box(THEM[0], 4, 8, 9, 10).box(THEM[0], 9, 10, 11, 14)
    out["dip"] = i.box(YOU[0], 4, 11, 8, 12).box(SKIN[0], 3, 10, 4, 11)
    # up off the ground
    i = Icon().box(YOU[1], 2, 6, 6, 10).box(YOU[2], 5, 7, 6, 10).box(YOU[0], 2, 11, 6, 15).box(THEM[1], 8, 1, 12, 5).box(THEM[2], 8, 3, 9, 5).box(THEM[0], 8, 6, 12, 11)
    out["lift"] = i.box(YOU[0], 6, 11, 11, 12).box(SKIN[0], 11, 10, 12, 11).dots(GOLD[0], (10, 14), (9, 13), (10, 13), (11, 13), (14, 8), (14, 9))
    # more of it
    out["more"] = heart(Icon(), 0, 1).box(GOLD[0], 12, 9, 13, 14).box(GOLD[0], 10, 11, 15, 12)
    return out


# npc/NearGame.KEYS row by row, then what turns to the other row and back
NEARS = ("stroke", "hug", "behind", "noses", "boop", "squish", "whisper", "twirl", "cheek", "brow", "dip", "lift", "more", "back")


def near():
    sheet = Image.new("RGBA", (128, 32))
    made = nears()
    for n, name in enumerate(NEARS):
        sheet.alpha_composite(made[name].done(), (n % 8 * 16, n // 8 * 16))
    sheet.save(os.path.join(OUT, "near.png"), optimize=True)


# ---------------------------------------------------------------------------------------------------- two at a ship's decoration (ui/DuoHudView)

CHINA = ((250, 246, 236), (206, 200, 192), (92, 136, 190))
TEA = ((176, 104, 48), (208, 140, 76))
CRUST = ((190, 122, 60), (150, 90, 42), (246, 224, 176))
LEAF = ((104, 168, 76), (72, 128, 58))
TOWEL = ((248, 246, 240), (214, 220, 224), (127, 179, 200))
HAIR = ((150, 92, 52), (118, 70, 38), (190, 130, 82))


def cup(i, x, y, handle=1):
    """A little cup, its handle to a side."""
    i.box(CHINA[0], x, y, x + 5, y + 4).box(CHINA[1], x + 1, y + 5, x + 4, y + 5).box(CHINA[1], x + 5, y + 1, x + 5, y + 4).box(CHINA[2], x, y + 2, x + 5, y + 2)
    i.box(TEA[0], x + 1, y, x + 4, y)
    hx = x + 6 if handle > 0 else x - 1
    return i.dots(CHINA[1], (hx, y + 1), (hx, y + 3)).dots(CHINA[1], (hx + handle, y + 2))


def slice_of(i, x, y, bite=False):
    """A slice of bread."""
    i.box(CRUST[0], x, y, x + 7, y + 7).box(CRUST[2], x + 1, y + 1, x + 6, y + 6).box(CRUST[1], x, y + 7, x + 7, y + 7).dots(CRUST[0], (x + 3, y + 3), (x + 5, y + 5), (x + 2, y + 5))
    if bite:
        for dx, dy in ((7, 0), (6, 0), (7, 1), (6, 1), (5, 0), (7, 2)):
            i.im.putpixel((x + dx, y + dy), (0, 0, 0, 0))
    return i


def flower(i, x, y, c=ROSE, stem=0):
    """A flower's head, five petals round a golden middle, on a stem so long."""
    if stem:
        i.box(LEAF[1], x + 2, y + 4, x + 2, y + 4 + stem).dots(LEAF[0], (x + 3, y + 3 + stem), (x + 4, y + 2 + stem), (x + 1, y + 2 + stem))
    i.box(c[0], x + 1, y, x + 3, y + 4).box(c[0], x, y + 1, x + 4, y + 3).dots(c[1], (x + 4, y + 3), (x + 3, y + 4), (x + 1, y + 4)).dots(c[2], (x + 1, y + 1), (x + 2, y))
    return i.dots(GOLD[0], (x + 2, y + 2))


def face(i, x, y, who=None, shut=False, hair=HAIR):
    """A head from the front, eight by eight."""
    who = who or SKIN
    i.box(who[0], x, y + 2, x + 7, y + 7).box(who[1], x, y + 7, x + 7, y + 7).box(hair[0], x, y, x + 7, y + 2).box(hair[0], x, y + 3, x, y + 5).box(hair[1], x + 7, y + 1, x + 7, y + 5)
    if shut:
        return i.box((92, 52, 48), x + 1, y + 5, x + 2, y + 5).box((92, 52, 48), x + 5, y + 5, x + 6, y + 5)
    return i.dots((60, 60, 96), (x + 2, y + 4), (x + 5, y + 4), (x + 2, y + 5), (x + 5, y + 5))


def duos():
    out = {}
    # cups that meet, a spark between them
    i = cup(cup(Icon(), 1, 7, -1), 9, 7, 1)
    out["clink"] = i.dots(GOLD[0], (7, 4), (8, 4), (7, 5), (8, 5), (7, 2), (8, 1), (5, 4), (4, 3), (10, 4), (11, 3)).dots(GOLD[2], (7, 4))
    # a cup, its steam
    i = cup(Icon(), 4, 8)
    out["sip"] = i.box(CHINA[1], 3, 14, 10, 14).dots((232, 240, 248), (5, 5), (5, 4), (6, 3), (6, 2), (8, 6), (8, 5), (9, 4), (9, 3), (8, 2))
    # one cup to the other's lips
    i = face(Icon(), 7, 2, shut=True)
    out["treat"] = cup(i, 1, 8, -1).dots(ROSE[0], (8, 8), (13, 8))
    # a slice held out
    i = slice_of(Icon(), 6, 2)
    out["feed"] = i.box(SKIN[0], 3, 8, 7, 11).box(SKIN[1], 3, 11, 7, 11).box(YOU[0], 1, 10, 3, 14).box(SKIN[0], 6, 7, 8, 8)
    # a slice with a bite out of it
    i = slice_of(Icon(), 2, 3, True)
    out["fed"] = i.box(SKIN[0], 8, 9, 12, 12).box(SKIN[1], 8, 12, 12, 12).box(THEM[0], 12, 11, 14, 14).box(SKIN[0], 7, 8, 9, 9)
    # a finger at the corner of a mouth
    i = face(Icon(), 2, 2)
    out["crumb"] = i.dots(CRUST[0], (8, 8), (9, 8)).box(SKIN[0], 9, 9, 10, 12).box(SKIN[0], 10, 11, 13, 14).box(YOU[0], 13, 12, 14, 14).box(ROSE[1], 5, 8, 6, 8)
    # a flower over the ear
    out["tuck"] = flower(face(Icon(), 3, 5, shut=True), 9, 2)
    # a flower to the nose
    i = face(Icon(), 6, 1, shut=True)
    out["smell"] = flower(i, 2, 7, stem=3).dots((255, 214, 224), (8, 9), (9, 11), (11, 10))
    # a flower given
    i = flower(Icon(), 6, 1, stem=6)
    out["give"] = i.box(SKIN[0], 2, 9, 7, 12).box(SKIN[1], 2, 12, 7, 12).box(YOU[0], 1, 11, 2, 14).box(SKIN[0], 8, 11, 12, 13).box(SKIN[1], 8, 13, 12, 13).box(THEM[0], 12, 12, 14, 14)
    # a towel over a head
    i = face(Icon(), 4, 6)
    i.box(TOWEL[0], 2, 2, 13, 6).box(TOWEL[0], 2, 7, 4, 12).box(TOWEL[0], 11, 7, 13, 12).box(TOWEL[1], 13, 3, 13, 12).box(TOWEL[2], 2, 11, 4, 11).box(TOWEL[2], 11, 11, 13, 11)
    out["ruffle"] = i.dots((150, 206, 240), (1, 4), (14, 1), (0, 9), (15, 8))
    # a towel about the shoulders
    i = face(Icon(), 4, 1, shut=True)
    i.box(TOWEL[0], 2, 9, 13, 14).box(TOWEL[1], 8, 10, 8, 14).box(TOWEL[2], 2, 12, 7, 12).box(TOWEL[2], 9, 12, 13, 12)
    out["wrap"] = i.dots(ROSE[0], (5, 7), (10, 7))
    # the towel on the player's own, the partner's hands on it
    i = face(Icon(), 4, 6, hair=((74, 62, 72), (54, 44, 54), (98, 86, 98)))
    i.box(TOWEL[0], 3, 2, 12, 6).box(TOWEL[1], 3, 6, 12, 6).box(TOWEL[2], 3, 4, 12, 4)
    out["dried"] = i.box(SKIN[0], 1, 2, 3, 4).box(SKIN[0], 12, 2, 14, 4).box(THEM[0], 0, 0, 2, 1).box(THEM[0], 13, 0, 15, 1)
    # two, swaying
    i = Icon()
    i.box(YOU[1], 3, 2, 6, 5).box(YOU[0], 3, 6, 6, 12).box(THEM[1], 9, 3, 12, 6).box(THEM[0], 9, 7, 12, 13).box(YOU[0], 6, 8, 11, 9).box(SKIN[0], 11, 8, 12, 9)
    out["sway"] = i.dots(GOLD[0], (0, 5), (1, 4), (1, 6), (15, 5), (14, 4), (14, 6), (8, 0), (7, 1), (8, 2))
    # a comb through hair
    i = Icon().box(HAIR[0], 1, 7, 8, 14).box(HAIR[1], 3, 7, 3, 14).box(HAIR[1], 6, 7, 6, 14).box(HAIR[2], 1, 8, 1, 11)
    i.box(GOLD[1], 6, 3, 14, 5).box(GOLD[0], 6, 3, 14, 3)
    for x in (6, 8, 10, 12, 14):
        i.box(GOLD[1], x, 6, x, 8)
    out["comb"] = i
    # two fingers up behind a head
    i = face(Icon(), 4, 7)
    i.box(SKIN[0], 5, 1, 6, 6).box(SKIN[0], 9, 1, 10, 6).box(SKIN[1], 6, 2, 6, 6).box(SKIN[1], 10, 2, 10, 6)
    out["ears"] = i
    # a hand that points out to sea
    i = Icon().box((106, 172, 214), 0, 11, 15, 14).box((160, 210, 236), 0, 11, 15, 11).dots((160, 210, 236), (3, 13), (4, 13), (10, 13), (11, 13))
    out["point"] = i.box(YOU[0], 1, 5, 4, 9).box(SKIN[0], 5, 5, 8, 9).box(SKIN[0], 9, 5, 13, 6).box(SKIN[1], 5, 9, 8, 9)
    # the spyglass, a hand under it
    i = Icon()
    for k in range(10):
        w = 1 if k < 4 else 2 if k < 7 else 3
        i.box(GOLD[1] if k in (3, 4, 7, 9) else (128, 78, 48), 2 + k, 10 - k // 2 - w, 3 + k, 10 - k // 2 + w - 1)
    out["steady"] = i.box(SKIN[0], 5, 10, 8, 12).box(SKIN[1], 5, 12, 8, 12).box(YOU[0], 4, 12, 7, 14).box((190, 230, 242), 12, 3, 12, 7)
    # a face in the spyglass's round
    i = Icon().round(GOLD[1], 1, 1, 14, 14).round((190, 230, 242), 2, 2, 13, 13)
    out["peek"] = face(i, 4, 5).dots(ROSE[0], (12, 2), (14, 2), (12, 3), (13, 3), (14, 3), (13, 4))
    # one head on the other's shoulder
    i = Icon().box(YOU[1], 3, 2, 7, 6).box(YOU[2], 4, 4, 7, 6).box(YOU[0], 2, 7, 8, 13).box(THEM[1], 8, 4, 12, 8).box(THEM[2], 8, 6, 10, 8).box(THEM[0], 9, 9, 13, 13)
    out["rest"] = i.box((190, 70, 66), 0, 14, 15, 15).box((232, 190, 96), 0, 15, 15, 15)
    # a head in a lap, a hand on it
    i = Icon().box(YOU[0], 9, 4, 13, 12).box(YOU[1], 9, 0, 13, 3).box(YOU[2], 9, 2, 11, 3).box((84, 92, 122), 4, 11, 13, 13).box(THEM[1], 4, 7, 8, 10).box(THEM[2], 5, 9, 7, 10)
    out["stroke"] = i.box(THEM[0], 0, 10, 3, 13).box(SKIN[0], 5, 5, 8, 6).box(YOU[0], 8, 5, 9, 7)
    # the ones the bed has as well
    bed = icons()
    out["hold"], out["close"], out["kiss"], out["whisper"] = bed["hands"], bed["hold"], bed["kiss"], bed["whisper"]
    return out


# duo/DuoMove's, by their pictures' numbers
DUOS = ("clink", "sip", "treat", "feed", "fed", "crumb", "tuck", "smell", "give", "ruffle", "wrap", "dried", "sway", "comb", "ears", "point", "steady", "peek", "rest", "stroke", "hold", "close",
        "kiss", "whisper")


def duo():
    sheet = Image.new("RGBA", (128, 48))
    made = duos()
    for n, name in enumerate(DUOS):
        sheet.alpha_composite(made[name].done(), (n % 8 * 16, n // 8 * 16))
    sheet.save(os.path.join(OUT, "duo.png"), optimize=True)


if __name__ == "__main__":
    main()
    duo()
    near()
    hud()
    stare()
