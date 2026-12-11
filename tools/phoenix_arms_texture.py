#!/usr/bin/env python3
# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""After 4.8.2 (the owner: "use these wings for the untransformed states, make the entire kit graceful and beautiful"): the phoenix's atlas
(textures/piece/phoenix/marco.png, tools/phoenix_bake.py) taken to the fire's blue for the wings the human's arms become
(client/phoenix/PhoenixFx.armWings): textures/piece/phoenix/marco_arms.png. Was the atlas multiplied by a blue (PhoenixLook.ARM_BLUE):
its painted gold streaks came out olive green. Now each texel by its brightness along a ramp from deep blue to the fire's blue to a pale
blue, and its gold (warmth: red over blue) toward a white-hot blue: the streaks the hottest part of the wing. The pure white cells (the
painted feathers' base, their colour their vertices') are kept, those colours taken the same way in the game (PhoenixLook.armBlue, the
same numbers as here).

Usage: python3 tools/phoenix_arms_texture.py   (run by tools/phoenix_bake.py after it writes the atlas)
"""
import os

from PIL import Image

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
SRC = os.path.join(ROOT, "src/main/resources/assets/hexhaki/textures/piece/phoenix/marco.png")
OUT = os.path.join(ROOT, "src/main/resources/assets/hexhaki/textures/piece/phoenix/marco_arms.png")

# PhoenixLook.ARM_DEEP, ARM_MID, ARM_PALE, ARM_HOT, ARM_KNEE, ARM_WARM, ARM_HEAT (sRGB, 0 to 1)
DEEP = (0.03, 0.25, 0.55)
MID = (0.19, 0.69, 0.84)
PALE = (0.62, 0.9, 1.0)
HOT = (0.8, 0.95, 1.0)
KNEE = 0.85
WARM = 2.5
HEAT = 0.85


def lerp(a, b, t):
    return tuple(a[i] + (b[i] - a[i]) * t for i in range(3))


def smooth(t):
    t = max(0.0, min(1.0, t))
    return t * t * (3.0 - 2.0 * t)


def arm_blue(r, g, b):
    """As PhoenixLook.armBlue: a colour (sRGB 0 to 1) taken to the arms' blue."""
    lum = 0.3 * r + 0.59 * g + 0.11 * b
    base = lerp(DEEP, MID, smooth(lum / KNEE)) if lum < KNEE else lerp(MID, PALE, smooth((lum - KNEE) / (1.0 - KNEE)))
    warm = max(0.0, min(1.0, (r - b) * WARM))
    return lerp(base, HOT, warm * HEAT)


def main():
    img = Image.open(SRC).convert("RGBA")
    px = img.load()
    w, h = img.size
    cache = {}
    for y in range(h):
        for x in range(w):
            r, g, b, a = px[x, y]
            if r >= 250 and g >= 250 and b >= 250:
                continue
            key = (r, g, b)
            if key not in cache:
                c = arm_blue(r / 255.0, g / 255.0, b / 255.0)
                cache[key] = tuple(int(round(255 * v)) for v in c)
            px[x, y] = cache[key] + (a,)
    img.save(OUT, optimize=True)
    print("phoenix arms texture:", OUT, img.size)


if __name__ == "__main__":
    main()
