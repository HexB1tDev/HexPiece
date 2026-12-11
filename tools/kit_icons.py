#!/usr/bin/env python3
# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""5.1.1: the fittings' kit icons (fleet/FittingKitItem), 16 x 16 pixel art drawn here by hand, one row of pixels a string: a deck cannon
on its carriage, a triple turret's three barrels on their ring, a berth's rolled blanket and pillow, a cargo crate bound in iron; 5.1.8 the
cannonball (three iron balls stacked); 5.4.3 the crate spear (a barbed harpoon,
lashed with hemp); 5.4.9 the boarding hook (an iron grapnel on its rope).
Written to src/main/resources/assets/hexhaki/textures/item/fleet/<kind>.png (in the item atlas).

Usage: python3 tools/kit_icons.py [--preview OUT.png]
"""
import os
import sys

from PIL import Image

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
OUT = os.path.join(ROOT, "src", "main", "resources", "assets", "hexhaki", "textures", "item", "fleet")

PALETTE = {
    ".": None,
    "k": (24, 24, 28), "d": (52, 54, 60), "m": (84, 88, 96), "l": (128, 134, 142), "w": (190, 196, 204),
    "B": (58, 36, 20), "b": (98, 62, 34), "o": (140, 92, 52), "y": (182, 128, 74),
    "R": (110, 24, 28), "r": (168, 40, 40), "p": (214, 84, 72), "c": (236, 228, 210), "C": (200, 190, 168),
    "g": (200, 160, 60), "G": (150, 110, 36),
    "H": (112, 86, 50), "h": (170, 136, 86), "e": (214, 182, 128),
}

ICONS = {
    # 5.4.9: the boarding hook (fleet/BoardingHookItem): a forged iron grapnel, its eye at the top with its hemp rope run through it,
    # three prongs curling up from its crown (the middle one toward the eye), points worn bright
    "boarding_hook": [
        ".......kk.....eh",
        "......kllk..eh..",
        ".....kmkkdkh....",
        ".....hmhede.....",
        "....e.kmdk......",
        "...kh.kmlk..k...",
        "..kwk.kmlk.kwk..",
        ".kwlk.kmlk.kmwk.",
        "kmlk..kmlk..kmdk",
        "kmlk..kmlk..kmdk",
        "kmlk..kmlk..kmdk",
        ".kmlkkkmlkkkmdk.",
        "..kdmmmllmmddk..",
        "...kkkddddkkk...",
        "......klwk......",
        ".......kk.......",
    ],
    # 5.4.3: the crate spear (fleet/CrateSpearItem): a barbed iron harpoon head on an ash shaft, hemp lashed round its butt, its line's end
    "crate_spear": [
        "................",
        "............kkk.",
        "...........kwwk.",
        "..........kwlmk.",
        "......kk.kwlmk..",
        "......klkkwlmk..",
        ".......klwlmk...",
        "........kdmmk...",
        ".......kydkkmk..",
        "......kyok..kk..",
        ".....kehk.......",
        "....khHek.......",
        "...kehHk........",
        "..kyok.h........",
        ".kyok..H........",
        ".kkk...h........",
    ],
    "deck_cannon_kit": [
        "................",
        "................",
        "................",
        "...........kk...",
        ".........kkdmk..",
        ".......kkdmlmk..",
        ".....kkdmlwmk...",
        "...kkdmlmmdk....",
        "..kdmmmmdkk.....",
        "..kddkkkk.......",
        "..BbbooobbbB....",
        ".BbyyoooyyobB...",
        ".BkkkbbbbbkkkB..",
        ".kdmdk...kdmdk..",
        ".kmlmk...kmlmk..",
        "..kkk.....kkk...",
    ],
    "triple_turret_kit": [
        "................",
        "...kk..kk..kk...",
        "...km..km..km...",
        "...km..km..km...",
        "...kl..kl..kl...",
        "...kl..kl..kl...",
        "...kd..kd..kd...",
        "..kkkkkkkkkkkk..",
        ".kmmmmmmmmmmmmk.",
        ".kwllllllllllwk.",
        ".kmmmmmmmmmmmmk.",
        ".kddddgdddgdddk.",
        "..kddddddddddk..",
        "...kkkkkkkkkk...",
        "................",
        "................",
    ],
    "berth_kit": [
        "................",
        "................",
        "................",
        "................",
        "....kkkkkkk.....",
        "...kcccccCCk....",
        "...kcccccCCkkk..",
        "..kkkkkkkkkrrrk.",
        ".kRrrrprrrrrrpRk",
        ".kRrrprrrrrrprRk",
        ".kRrrrrrrrrrrrRk",
        ".kRRrrrrrrrrrRRk",
        "..kRRRRRRRRRRRk.",
        "...kkkkkkkkkkk..",
        "................",
        "................",
    ],
    "cargo_chest_kit": [
        "................",
        "................",
        "..kkkkkkkkkkkk..",
        ".kyyyoooooooyyk.",
        ".kddmmmmmmmmddk.",
        ".koyyoooooyyook.",
        ".kooyoooooyoook.",
        ".kddmmmgGmmmddk.",
        ".kooyooGgoyoook.",
        ".koyyoooooyyook.",
        ".kooyoooooyoook.",
        ".kddmmmmmmmmddk.",
        ".kbBbbbbbbbbBbk.",
        "..kkkkkkkkkkkk..",
        "................",
        "................",
    ],
}


# 5.1.8: the cannonball (fleet/CannonballItem): three iron balls stacked, lit from the upper left; the top ball behind the two below
BALL = [
    "..kkk..",
    ".kdmdk.",
    "kdmwmdk",
    "kdlmddk",
    "kddddkk",
    ".kdkkk.",
    "..kkk..",
]


def stack(balls):
    grid = [["."] * 16 for _ in range(16)]
    for x0, y0 in balls:
        for y, row in enumerate(BALL):
            for x, ch in enumerate(row):
                if ch != ".":
                    grid[y0 + y][x0 + x] = ch
    return ["".join(r) for r in grid]


ICONS["cannonball"] = stack([(4, 3), (1, 8), (8, 8)])


def image(rows):
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    for y, row in enumerate(rows):
        assert len(row) == 16, (row, len(row))
        for x, ch in enumerate(row):
            c = PALETTE[ch]
            if c:
                img.putpixel((x, y), c + (255,))
    return img


def main():
    os.makedirs(OUT, exist_ok=True)
    imgs = {}
    for kind, rows in ICONS.items():
        assert len(rows) == 16, kind
        imgs[kind] = image(rows)
        imgs[kind].save(os.path.join(OUT, kind + ".png"))
    if "--preview" in sys.argv:
        out = sys.argv[sys.argv.index("--preview") + 1]
        sheet = Image.new("RGBA", (len(imgs) * 144, 144), (139, 139, 139, 255))
        for i, img in enumerate(imgs.values()):
            sheet.alpha_composite(img.resize((128, 128), Image.NEAREST), (i * 144 + 8, 8))
        sheet.save(out)
    print(OUT)


if __name__ == "__main__":
    main()
