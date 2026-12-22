#!/usr/bin/env python3
# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""Hexes as they lie on the ground (hexes/HexItem): a few coins, a handful and a full pouch, 16 by 16, each drawn here letter by letter
(CC0 like the rest of the mod's own drawings), and the item model that picks among them by CustomModelData."""
import json
import os
import sys

from PIL import Image

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
ASSETS = os.path.join(ROOT, "src", "main", "resources", "assets", "hexhaki")

INK = {
    ".": (0, 0, 0, 0),
    "o": (92, 58, 14, 255),      # the outline
    "y": (214, 158, 46, 255),    # gold in the shade
    "Y": (246, 200, 84, 255),    # gold
    "C": (255, 236, 160, 255),   # gold in the light
    "n": (140, 92, 24, 255),     # the H struck into it
    "b": (74, 44, 26, 255),      # the leather's outline
    "l": (128, 80, 46, 255),     # leather in the shade
    "L": (166, 110, 66, 255),    # leather
    "H": (198, 144, 94, 255),    # leather in the light
    "r": (176, 52, 48, 255),     # the cord
    "R": (222, 88, 78, 255),
}

COINS = """
................
................
.....oooo.......
....oCCCYo......
...oCYnYnYo.....
...oCYnnnYo.....
...oYYnYnyo.....
....oYYyyo......
.....oooo.......
.........oooo...
..oooo..oCCCYo..
.oCCCYooCYnYnYo.
oCYnYnYoCYnnnYo.
oCYnnnYoYYnYnyo.
oYYnYnyo.oYyyo..
.oooooo...ooo...
"""

HANDFUL = """
................
......oooo......
.....oCCCYo.....
....oCYnYnYo....
....oCYnnnYo....
....oYYnYnyo....
.....oYyyyo.....
...oooooooooo...
..oCCYYoCCYYyo..
..oyyyyoyyyyyo..
.oCCYYYoCCYYYyo.
.oyyyyyoyyyyyyo.
oCCYYYoCCYYYoCYo
oyyyyyoyyyyyoyyo
.ooooooooooooooo
................
"""

POUCH = """
.....bb..bb.....
....bHLbbLlb....
....bHLLLLlb....
.....bLLLlb.....
.....rRRRRr.....
....bbLLLlbb....
...bHLLLLLLlb...
..bHLLooooLLlb..
..bHLoCCCYoLlb..
.bHLoCYnYnYoLlb.
.bHLoCYnnnYoLlb.
.bLLoYYnYnyoLlb.
.bLLLoYYyyoLllb.
.bLLLLoooolllob.
..blllllllloCYo.
...bbbbbbbbbooo.
"""


def picture(text):
    rows = text.strip("\n").split("\n")
    if len(rows) != 16 or any(len(r) != 16 for r in rows):
        raise SystemExit("a drawing is not 16 by 16: " + str([len(r) for r in rows]))
    im = Image.new("RGBA", (16, 16))
    for y, row in enumerate(rows):
        for x, ch in enumerate(row):
            im.putpixel((x, y), INK[ch])
    return im


def main():
    names = ["hexes_few", "hexes_handful", "hexes_pouch"]
    for name, text in zip(names, (COINS, HANDFUL, POUCH)):
        picture(text).save(os.path.join(ASSETS, "textures", "item", name + ".png"))
        model = {"parent": "minecraft:item/generated", "textures": {"layer0": "hexhaki:item/" + name}}
        write(name, model)
    write("hexes", {"parent": "minecraft:item/generated", "textures": {"layer0": "hexhaki:item/hexes_few"},
                    "overrides": [{"predicate": {"custom_model_data": k + 1}, "model": "hexhaki:item/" + n} for k, n in enumerate(names)]})
    if len(sys.argv) > 1:
        sheet = Image.new("RGBA", (3 * 200, 200), (40, 48, 60, 255))
        for k, n in enumerate(names):
            im = Image.open(os.path.join(ASSETS, "textures", "item", n + ".png")).resize((176, 176), Image.NEAREST)
            sheet.paste(im, (k * 200 + 12, 12), im)
        sheet.save(sys.argv[1])


def write(name, model):
    with open(os.path.join(ASSETS, "models", "item", name + ".json"), "w") as out:
        json.dump(model, out, indent=2)
        out.write("\n")


if __name__ == "__main__":
    main()
