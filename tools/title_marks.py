# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""
What stands on either side of a title over a name: one mark for each metal (legend/Titles.Metal), in shades of grey that the metal's own
colours are laid over (legend/TitleArt), and beside it the stones and sparks set in it, tinted on their own. Drawn for the left; the
right is its mirror. Written to assets/hexhaki/textures/piece/title_marks.png, a row a metal: 24 by 16 of the letters' own pixels a mark,
four of the texture's to each.

Usage: python3 tools/title_marks.py            writes the texture
       python3 tools/title_marks.py OUT.png    also draws it enlarged, tinted, to judge
"""
import math
import pathlib
import sys

from PIL import Image, ImageChops, ImageDraw, ImageFilter

ROOT = pathlib.Path(__file__).resolve().parent.parent
OUT = ROOT / "src/main/resources/assets/hexhaki/textures/piece/title_marks.png"
W, H, SCALE, OVER = 24, 16, 4, 6
K = SCALE * OVER


def layer():
    return Image.new("L", (W * K, H * K), 0)


def bezier(p, n=40):
    out = []
    for i in range(n + 1):
        t = i / n
        q = [tuple(a) for a in p]
        while len(q) > 1:
            q = [(a[0] + (b[0] - a[0]) * t, a[1] + (b[1] - a[1]) * t) for a, b in zip(q, q[1:])]
        out.append(q[0])
    return out


def blade(path, width, tip=0.0, full=0.45):
    """The outline of something along `path`, `width` at its widest (at `full` of its length), pointed at the end."""
    left, right = [], []
    n = len(path) - 1
    for i, (x, y) in enumerate(path):
        a, b = path[max(0, i - 1)], path[min(n, i + 1)]
        l = math.hypot(b[0] - a[0], b[1] - a[1]) or 1.0
        nx, ny = -(b[1] - a[1]) / l, (b[0] - a[0]) / l
        t = i / n
        w = width / 2 * (math.sin(math.pi / 2 * min(1.0, t / full + 0.25)) if t < full else tip + (1 - tip) * math.cos(math.pi / 2 * (t - full) / (1 - full)) ** 0.8)
        left.append((x + nx * w, y + ny * w))
        right.append((x - nx * w, y - ny * w))
    return left, right


class Mark:
    """A picture in the making: its light and what it covers."""

    def __init__(self):
        self.light = layer()
        self.cover = layer()

    def poly(self, points, light, grow=0.0):
        shape = layer()
        ImageDraw.Draw(shape).polygon([(x * K, y * K) for x, y in points], fill=255)
        if grow:
            shape = shape.filter(ImageFilter.MaxFilter(int(grow * K) * 2 + 1))
        self.light.paste(light, (0, 0), shape)
        self.cover = ImageChops.lighter(self.cover, shape)

    def dot(self, x, y, r, light):
        shape = layer()
        ImageDraw.Draw(shape).ellipse([(x - r) * K, (y - r) * K, (x + r) * K, (y + r) * K], fill=255)
        self.light.paste(light, (0, 0), shape)
        self.cover = ImageChops.lighter(self.cover, shape)

    def feather(self, path, width, low=120, high=255, rim=0.38, tip=0.0, full=0.45):
        """One leaf, feather or blade: a dark rim, its far side in shade, its near side in the light, a vein between."""
        path = bezier(path)
        left, right = blade(path, width, tip, full)
        self.poly(left + right[::-1], 26, rim)
        self.poly(left + right[::-1], (low + high) // 2)
        self.poly(left + path[::-1], high)
        self.poly(right + path[::-1], low)

    def picture(self):
        small = (W * SCALE, H * SCALE)
        light, cover = self.light.resize(small, Image.BOX), self.cover.resize(small, Image.BOX)
        # the shades where nothing stands follow the nearest: no dark fringe as it is drawn smaller
        spread = Image.composite(light, Image.new("L", small, 30), cover.point(lambda a: 255 if a > 8 else 0))
        return Image.merge("LA", (spread, cover))


def bronze():
    m, s = Mark(), Mark()
    m.feather([(23.0, 8.0), (18.0, 8.0), (12.5, 8.0), (7.0, 8.0)], 2.2, 130, 235, 0.35, 0.0, 0.2)
    m.feather([(21.5, 7.2), (19.0, 3.8), (15.0, 3.6), (13.4, 5.4)], 1.5, 120, 230, 0.3)
    m.feather([(21.5, 8.8), (19.0, 12.2), (15.0, 12.4), (13.4, 10.6)], 1.5, 110, 215, 0.3)
    m.dot(21.6, 8.0, 1.9, 26)
    m.dot(21.6, 8.0, 1.5, 190)
    m.dot(21.3, 7.6, 0.8, 255)
    return m, s


def silver():
    m, s = Mark(), Mark()
    m.feather([(22.0, 10.4), (17.5, 12.6), (13.0, 12.6), (9.5, 11.0)], 2.2, 120, 225)
    m.feather([(22.0, 9.2), (16.5, 10.6), (10.5, 9.8), (6.0, 6.8)], 2.6, 125, 240)
    m.feather([(22.2, 8.0), (16.0, 8.2), (9.5, 6.0), (5.5, 1.6)], 3.0, 130, 255)
    m.dot(21.8, 9.0, 2.2, 26)
    m.dot(21.8, 9.0, 1.7, 215)
    s.dot(21.8, 9.0, 1.1, 210)
    s.dot(21.5, 8.6, 0.45, 255)
    return m, s


def gold():
    m, s = Mark(), Mark()
    stem = bezier([(23.0, 11.2), (15.0, 12.2), (7.8, 9.8), (7.4, 3.4)], 60)
    left, right = blade(stem, 0.9, 0.4, 0.2)
    m.poly(left + right[::-1], 26, 0.25)
    m.poly(left + right[::-1], 190)
    for k in range(5):
        t = 0.1 + 0.185 * k
        i = int(t * 60)
        x, y = stem[i]
        a, b = stem[max(0, i - 2)], stem[min(60, i + 2)]
        way = math.atan2(b[1] - a[1], b[0] - a[0])
        long = 5.6 - 0.35 * k
        for side in (1, -1):
            g = way + side * 1.05
            h = way + side * 0.62
            m.feather([(x, y), (x + math.cos(g) * long * 0.5, y + math.sin(g) * long * 0.5), (x + math.cos(h) * long, y + math.sin(h) * long)], 1.75,
                      130 if side > 0 else 105, 255 if side > 0 else 225, 0.28)
    m.feather([(7.4, 4.2), (7.4, 2.5), (8.2, 0.6)], 1.6, 130, 255, 0.28)
    for t in (0.2, 0.42, 0.64):
        x, y = stem[int(t * 60)]
        m.dot(x, y, 0.95, 26)
        s.dot(x, y, 0.75, 200)
        s.dot(x - 0.2, y - 0.25, 0.32, 255)
    return m, s


def crimson():
    m, s = Mark(), Mark()
    m.feather([(22.6, 9.6), (15.0, 15.8), (7.4, 14.8), (4.2, 10.6)], 2.6, 105, 205, 0.35, 0.0, 0.3)
    m.feather([(18.6, 10.0), (15.4, 8.4), (14.0, 5.0), (15.4, 1.0)], 2.6, 110, 235, 0.35, 0.0, 0.3)
    m.feather([(14.2, 10.6), (11.4, 9.2), (10.0, 6.4), (11.0, 3.0)], 2.2, 110, 235, 0.35, 0.0, 0.3)
    m.feather([(22.8, 7.6), (15.6, 11.6), (8.2, 9.8), (6.6, 0.8)], 4.0, 120, 255, 0.4, 0.0, 0.38)
    m.poly([(21.4, 5.4), (23.6, 8.6), (21.4, 11.8), (19.2, 8.6)], 26, 0.2)
    m.poly([(21.4, 5.8), (23.2, 8.6), (21.4, 11.4), (19.6, 8.6)], 215)
    s.poly([(21.4, 6.8), (22.6, 8.6), (21.4, 10.4), (20.2, 8.6)], 190)
    s.poly([(21.4, 6.8), (21.4, 8.6), (20.2, 8.6)], 255)
    return m, s


def legend():
    m, s = Mark(), Mark()
    tips = [((9.0, 15.4), (15.5, 14.6)), ((5.0, 13.8), (13.0, 14.0)), ((1.8, 11.0), (10.5, 12.8)), ((0.6, 7.4), (9.0, 10.8)), ((1.2, 3.8), (9.0, 8.4)), ((3.8, 0.7), (11.0, 6.0))]
    for k, (tip, by) in enumerate(tips):
        m.feather([(21.6, 9.4), (by[0] + 3.0, by[1] - 0.6), by, tip], 2.7, 105 + 8 * k, 215 + 7 * k, 0.32, 0.0, 0.55)
    for tip, by in (((13.0, 12.2), (17.0, 12.0)), ((11.0, 9.8), (16.0, 10.6)), ((11.4, 6.6), (16.0, 8.6))):
        m.feather([(22.0, 9.2), (19.4, 10.0), by, tip], 2.3, 150, 255, 0.3, 0.0, 0.5)
    m.dot(21.4, 8.8, 2.5, 26)
    m.dot(21.4, 8.8, 2.05, 235)
    star = []
    for i in range(8):
        r = 1.75 if i % 2 == 0 else 0.6
        star.append((21.4 + math.sin(i * math.pi / 4) * r, 8.8 - math.cos(i * math.pi / 4) * r))
    s.dot(21.4, 8.8, 1.5, 120)
    s.poly(star, 255)
    for x, y, r in ((6.6, 1.5, 0.9), (2.6, 13.6, 0.7), (13.6, 2.6, 0.65)):
        s.poly([(x + (r if i % 2 == 0 else r * 0.25) * math.sin(i * math.pi / 4), y - (r if i % 2 == 0 else r * 0.25) * math.cos(i * math.pi / 4)) for i in range(8)], 255)
    return m, s


def main():
    sheet = Image.new("LA", (2 * W * SCALE, 5 * H * SCALE), (30, 0))
    for row, make in enumerate((bronze, silver, gold, crimson, legend)):
        for column, mark in enumerate(make()):
            sheet.paste(mark.picture(), (column * W * SCALE, row * H * SCALE))
    OUT.parent.mkdir(parents=True, exist_ok=True)
    sheet.convert("RGBA").save(OUT, optimize=True)
    print(OUT.relative_to(ROOT), sheet.size)
    if len(sys.argv) > 1:
        big = Image.new("RGB", (W * SCALE * 2 * 4, H * SCALE * 5 * 2), (30, 36, 54))
        tint = [((255, 214, 170), (150, 92, 48)), ((255, 255, 255), (128, 148, 178)), ((255, 244, 170), (196, 122, 16)), ((255, 150, 130), (170, 16, 52)), ((240, 224, 255), (96, 60, 220))]
        gems = [(255, 255, 255), (140, 220, 255), (255, 70, 80), (255, 190, 70), (140, 240, 255)]
        for row in range(5):
            for column in range(2):
                c = sheet.crop((column * W * SCALE, row * H * SCALE, (column + 1) * W * SCALE, (row + 1) * H * SCALE)).resize((W * SCALE * 2, H * SCALE * 2), Image.LANCZOS)
                l, a = c.split()
                rgb = []
                for ch in range(3):
                    ramp = Image.new("L", (1, c.height))
                    for y in range(c.height):
                        v = y / (c.height - 1)
                        ramp.putpixel((0, y), gems[row][ch] if column else int(tint[row][0][ch] * (1 - v) + tint[row][1][ch] * v))
                    rgb.append(ImageChops.multiply(l, ramp.resize(c.size)))
                big.paste(Image.merge("RGB", rgb), (0, row * H * SCALE * 2), a)
                big.paste(Image.merge("RGB", rgb).transpose(Image.FLIP_LEFT_RIGHT), (W * SCALE * 4, row * H * SCALE * 2), a.transpose(Image.FLIP_LEFT_RIGHT))
        big.save(sys.argv[1])


if __name__ == "__main__":
    main()
