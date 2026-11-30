#!/usr/bin/env python3
"""4.4.3: the Cannonball's icon (textures/item/cannonball.png, 16 x 16): a round shot of black cast iron, lit from the top left (a pale
glint, a grey rim of light), its shadow side near black, outlined dark; and an enlarged view to judge it by (OUT, if given).

Usage: python3 tools/cannonball_icon.py [PREVIEW.png]
"""
import math
import os
import sys

from PIL import Image

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
OUT = os.path.join(ROOT, "src", "main", "resources", "assets", "hexhaki", "textures", "item", "cannonball.png")
CX, CY, R = 7.5, 8.0, 5.6
LIGHT = (-0.55, -0.6, 0.58)  # from the top left, toward the eye


def main():
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    lx, ly, lz = LIGHT
    ln = math.sqrt(lx * lx + ly * ly + lz * lz)
    lx, ly, lz = lx / ln, ly / ln, lz / ln
    for y in range(16):
        for x in range(16):
            dx = (x + 0.5 - CX) / R
            dy = (y + 0.5 - CY) / R
            d2 = dx * dx + dy * dy
            if d2 > 1.0:
                continue
            nz = math.sqrt(1.0 - d2)
            lam = max(0.0, dx * lx + dy * ly + nz * lz)
            spec = max(0.0, (2 * lam * nz - lz)) ** 12
            v = 18 + 70 * lam + 150 * spec
            # a little cast-iron grain
            v += ((x * 7 + y * 13) % 5 - 2) * 2
            edge = d2 > 0.78
            if edge:
                v = 10 + 20 * lam
            c = int(max(6, min(235, v)))
            img.putpixel((x, y), (c, c, int(c * 1.05) if c < 230 else c, 255))
    img.save(OUT)
    if len(sys.argv) > 1:
        big = Image.new("RGBA", (16 * 24 + 48, 16 * 24), (70, 70, 80, 255))
        big.paste(img.resize((16 * 24, 16 * 24), Image.NEAREST), (0, 0), img.resize((16 * 24, 16 * 24), Image.NEAREST))
        big.paste(img, (16 * 24 + 16, 16), img)
        big.save(sys.argv[1])
    print(OUT)


if __name__ == "__main__":
    main()
