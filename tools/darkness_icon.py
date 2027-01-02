# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""The icon of being held by the darkness (assets/hexhaki/textures/mob_effect/darkness_held.png, 18 x 18, as the game's own effect icons): a
black vortex, its arms torn, a pale edge round it so that it reads on any background, closing on a small light that goes out in its middle.
Drawn pixel by pixel here. Run: python3 tools/darkness_icon.py [out.png]"""
import math
import os
import sys

from PIL import Image

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
OUT = os.path.join(ROOT, "src/main/resources/assets/hexhaki/textures/mob_effect/darkness_held.png")
BLACK = (6, 6, 9, 255)
DEEP = (24, 24, 32, 255)
GLEAM = (88, 90, 108, 255)
RIM = (176, 180, 198, 255)
LIGHT = (196, 150, 232, 255)


def dark(x, y):
    """Whether the vortex covers a point: a round middle and three arms that lean the way it turns."""
    dx, dy = x - 9.0, y - 9.0
    r = math.hypot(dx, dy)
    if r < 4.3:
        return True
    a = math.atan2(dy, dx) + r * 0.5
    blade = math.cos(a * 3.0)
    return r < 8.3 and blade > -0.2 + (r - 4.3) * 0.22


def main():
    out = sys.argv[1] if len(sys.argv) > 1 else OUT
    img = Image.new("RGBA", (18, 18), (0, 0, 0, 0))
    px = img.load()
    inside = [[sum(dark(x + (i + 0.5) / 4, y + (k + 0.5) / 4) for i in range(4) for k in range(4)) >= 8 for x in range(18)] for y in range(18)]
    for y in range(18):
        for x in range(18):
            if inside[y][x]:
                r = math.hypot(x + 0.5 - 9.0, y + 0.5 - 9.0)
                turn = math.cos((math.atan2(y + 0.5 - 9.0, x + 0.5 - 9.0) + r * 0.5) * 3.0)
                px[x, y] = GLEAM if 2.4 < r < 5.4 and turn > 0.86 else DEEP if r > 3.0 and turn > 0.45 else BLACK
            elif any(0 <= x + i < 18 and 0 <= y + k < 18 and inside[y + k][x + i] for i, k in ((1, 0), (-1, 0), (0, 1), (0, -1))):
                px[x, y] = RIM
    px[8, 8] = px[9, 9] = LIGHT
    px[9, 8] = (236, 214, 250, 255)
    px[8, 9] = (150, 104, 190, 255)
    os.makedirs(os.path.dirname(out), exist_ok=True)
    img.save(out)


if __name__ == "__main__":
    main()
