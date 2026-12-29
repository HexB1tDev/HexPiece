# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""
The bullets' icon (hexhaki:bullet, gun/BulletItem): small round lead balls in a little pile, as the cannonballs' (tools/kit_icons.py) but
smaller, in the 32 px pixel art of the guns' own icons. Each ball is shaded as a sphere lit from the upper left, in a few steps of its metal.
Written to src/main/resources/assets/hexhaki/textures/item/gun/bullet_icon.png (in the item atlas).

Usage: python3 tools/bullet_icon.py [--preview OUT.png]
"""
import math
import os
import sys

from PIL import Image

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
OUT = os.path.join(ROOT, "src", "main", "resources", "assets", "hexhaki", "textures", "item", "gun", "bullet_icon.png")
SIZE = 32
EDGE = (22, 22, 27, 255)
LEAD = [(44, 46, 54), (68, 71, 81), (96, 100, 112), (132, 138, 151), (178, 185, 197), (228, 233, 240)]
# a ball's half width (px) and the places of the balls, the ones in front last
HALF = 4.6
BALLS = [(11.0, 13.0), (20.5, 12.5), (6.5, 20.5), (16.0, 20.0), (25.5, 20.5)]


def drawn():
    image = Image.new("RGBA", (SIZE, SIZE), (0, 0, 0, 0))
    px = image.load()
    for cx, cy in BALLS:
        own = {}
        for y in range(SIZE):
            for x in range(SIZE):
                dx, dy = (x + 0.5 - cx) / HALF, (y + 0.5 - cy) / HALF
                far = dx * dx + dy * dy
                if far <= 1.0:
                    lit = max(0.0, -0.5 * dx - 0.6 * dy + 0.62 * math.sqrt(1.0 - far))
                    step = 5 if lit > 0.965 else 4 if lit > 0.86 else 3 if lit > 0.66 else 2 if lit > 0.4 else 1 if lit > 0.14 else 0
                    own[(x, y)] = LEAD[step] + (255,)
        for x, y in own:
            for ox, oy in ((1, 0), (-1, 0), (0, 1), (0, -1)):
                at = (x + ox, y + oy)
                if at not in own and 0 <= at[0] < SIZE and 0 <= at[1] < SIZE:
                    px[at] = EDGE
        for at, colour in own.items():
            px[at] = colour
    return image


if __name__ == "__main__":
    icon = drawn()
    icon.save(OUT)
    if "--preview" in sys.argv:
        # beside the cannonballs' own icon, large and at the size of a slot
        sheet = Image.new("RGBA", (32 * 20 + 50, 32 * 10), (139, 139, 139, 255))
        other = Image.open(os.path.join(os.path.dirname(OUT), "..", "fleet", "cannonball.png")).convert("RGBA")
        for k, one in enumerate((icon, other)):
            big = one.resize((320, 320), 0)
            sheet.paste(big, (320 * k, 0), big)
            small = one.resize((32, 32), 0)
            sheet.paste(small, (32 * 20 + 9, 20 + 50 * k), small)
        sheet.save(sys.argv[sys.argv.index("--preview") + 1])
