#!/usr/bin/env python3
# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""5.4.4: the treasure maps' icons (treasure/TreasureMapItem, hexhaki:treasure_map_<rank>), 16 x 16 pixel art drawn here by hand, one row
of pixels a string: a chart unrolled between its two rods, an island on it with the X in red and the dotted way to it, sealed in wax. Its
rank is in its rods (its chest's metal, fleet/ChestArt's bands: iron, copper, sapphire steel, gold, diamond) and its seal (its chest's gem:
plain red wax for a common one, then emerald, sapphire, ruby, amethyst-pink), so the five tell apart in a hotbar slot.
Written to src/main/resources/assets/hexhaki/textures/item/treasure/<rank>.png (in the item atlas).

Usage: python3 tools/treasure_icons.py [--preview OUT.png]
"""
import os
import sys

from PIL import Image

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
OUT = os.path.join(ROOT, "src", "main", "resources", "assets", "hexhaki", "textures", "item", "treasure")
RANKS = ["common", "uncommon", "rare", "legendary", "mythical"]

# the chart: k outline, P paper, p paper light, q paper shade, g land, G land's edge, x the X, r the way; b/A/a the rods (light, dark,
# their ends), s/S/h the seal (wax, its shadow, its shine)
ICON = [
    "kak..........kak",
    "kbAkkkkkkkkkkbAk",
    "kbApppppppppqbAk",
    "kbApPPPPGGPPqbAk",
    "kbApPPPGggGPqbAk",
    "kbApPGGgggGPqbAk",
    "kbApGggxgxGPqbAk",
    "kbApGgggxgGPqbAk",
    "kbApPGgxgxgGqbAk",
    "kbApPGgggggGqbAk",
    "kbApPPGgGGGPqbAk",
    "kbApPrPGPPPshbAk",
    "kbAprPPPPPshhsAk",
    "kbAqqqqqqqsssSAk",
    "kbAkkkkkkkkSSSAk",
    "kak..........kak",
]

PAPER = {
    "k": (58, 38, 22), "P": (222, 198, 148), "p": (236, 218, 174), "q": (190, 160, 110),
    "g": (131, 147, 117), "G": (99, 115, 98), "x": (179, 38, 30), "r": (151, 78, 66),
}

# by rank: the rods (light, dark, ends) and the seal (wax, shadow, shine)
RODS = [
    ((150, 156, 166), (81, 85, 92), (58, 60, 66)),       # iron
    ((226, 154, 98), (184, 112, 58), (122, 70, 34)),     # copper
    ((238, 243, 248), (185, 195, 207), (120, 130, 144)), # sapphire steel
    ((255, 236, 140), (210, 152, 30), (138, 92, 12)),    # gold
    ((214, 250, 246), (110, 214, 214), (46, 126, 158)),  # diamond
]
SEALS = [
    ((168, 50, 42), (108, 26, 22), (214, 104, 92)),      # plain red wax
    ((70, 190, 110), (30, 110, 60), (150, 236, 170)),    # emerald
    ((47, 107, 255), (26, 56, 160), (140, 176, 255)),    # sapphire
    ((208, 32, 58), (120, 14, 30), (255, 128, 140)),     # ruby
    ((224, 75, 216), (130, 30, 128), (250, 170, 246)),   # amethyst-pink
]


def icon(rank):
    pal = dict(PAPER)
    rod, seal = RODS[rank], SEALS[rank]
    pal.update({"b": rod[0], "A": rod[1], "a": rod[2], "s": seal[0], "S": seal[1], "h": seal[2]})
    img = Image.new("RGBA", (16, 16), (0, 0, 0, 0))
    for y, row in enumerate(ICON):
        assert len(row) == 16, (y, row)
        for x, ch in enumerate(row):
            if ch != ".":
                img.putpixel((x, y), pal[ch] + (255,))
    return img


def main():
    os.makedirs(OUT, exist_ok=True)
    icons = [icon(r) for r in range(len(RANKS))]
    for name, img in zip(RANKS, icons):
        img.save(os.path.join(OUT, name + ".png"))
    if "--preview" in sys.argv:
        out = sys.argv[sys.argv.index("--preview") + 1]
        sheet = Image.new("RGBA", (len(icons) * 140 + 20, 220), (139, 139, 139, 255))
        for i, img in enumerate(icons):
            sheet.alpha_composite(img.resize((128, 128), Image.NEAREST), (20 + i * 140, 10))
            slot = Image.new("RGBA", (36, 36), (55, 55, 55, 255))
            slot.alpha_composite(img.resize((32, 32), Image.NEAREST), (2, 2))
            sheet.alpha_composite(slot, (20 + i * 140, 150))
            sheet.alpha_composite(img, (70 + i * 140, 160))
        sheet.save(out)
        print(out)


if __name__ == "__main__":
    main()
