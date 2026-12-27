#!/usr/bin/env python3
# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""What the painters of people share: where a skin's head is, the colours of eyes, how a colour goes into the shade and into the light, and the skin
and hair of the men met since the first villages (COLOURS). The men: tools/men.py. The women: tools/girls.py. Who wears what: tools/npc_skins.py.
"""
from PIL import Image

HEAD = {"top": (8, 0, 16, 8), "bottom": (16, 0, 24, 8), "right": (0, 8, 8, 16), "front": (8, 8, 16, 16), "left": (16, 8, 24, 16),
        "back": (24, 8, 32, 16)}
HAT = {k: (a + 32, b, c + 32, d) for k, (a, b, c, d) in HEAD.items()}
EYES = {"brown": ("4e2416", "b4703c"), "blue": ("1c3f96", "5cb8f4"), "green": ("145238", "5ecb7c"), "grey": ("38425e", "a4b6cc"),
        "amber": ("8a3c10", "f4b43c"), "hazel": ("4c4216", "b8a44c"), "violet": ("44248c", "b48af0"), "black": ("1c1418", "6a4a42"),
        "red": ("7a1424", "ec5a54"), "teal": ("0e5060", "4cd0c8"), "pink": ("8c1e54", "f484b4")}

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
