# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""The Rage effect's icon (assets/hexhaki/textures/mob_effect/rage.png, 18 x 18, as the game's own effect icons): a heart torn in two by
the Conqueror's lightning, black with a white-hot edge, outlined dark as the game's icons are. Drawn pixel by pixel here.
Run: python3 tools/rage_icon.py [out.png]"""
import os
import sys

from PIL import Image

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
OUT = os.path.join(ROOT, "src/main/resources/assets/hexhaki/textures/mob_effect/rage.png")

COLOURS = {
    "o": (30, 6, 12, 255),  # outline
    "d": (112, 12, 24, 255),
    "m": (176, 18, 28, 255),
    "l": (226, 52, 48, 255),
    "h": (255, 150, 128, 255),
    "k": (16, 6, 14, 255),  # the lightning's core
    "w": (255, 236, 214, 255),  # its edge
}

ART = [
    "..........oo......",
    ".........okwo.....",
    "...ooo..okwo.oo...",
    "..olllookwoollmo..",
    ".olhhlokkwolllmmo.",
    ".olhlmokwollmmmmo.",
    ".ollmokkwolmmmmdo.",
    ".olmmokkkwwommmdo.",
    ".ommmmookkkwommdo.",
    "..ommmmmokkwomdo..",
    "..odmmmokkwommdo..",
    "...odmmokwommdo...",
    "....odokkwomdo....",
    ".....okkwoddo.....",
    ".....okwoodo......",
    "....okwo.oo.......",
    "....oko...........",
    ".....o............",
]


def main():
    out = sys.argv[1] if len(sys.argv) > 1 else OUT
    img = Image.new("RGBA", (18, 18), (0, 0, 0, 0))
    px = img.load()
    for y, row in enumerate(ART):
        assert len(row) == 18, (y, len(row))
        for x, c in enumerate(row):
            if c != ".":
                px[x, y] = COLOURS[c]
    img.save(out)
    print(out)


if __name__ == "__main__":
    main()
