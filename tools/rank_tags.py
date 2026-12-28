# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""
The little tags beside a name, as a font of small pictures nine pixels high (assets/hexhaki/font/tags.json, textures/font/tags.png), crisp at
every GUI scale: how rare a thing is, a bright plate for each of the five ranks, and what rank a pirate holds, a dark plate with bright letters
for each of the eight, the Yonko's and the King's in gold; and the plate before an ancient cannon's name. chat/RankTag names them in this order; JewelTests holds the two together.

Usage: python3 tools/rank_tags.py            writes the texture and the font
       python3 tools/rank_tags.py OUT.png    also draws them enlarged, to judge
"""
import json
import pathlib
import sys

from PIL import Image

ASSETS = pathlib.Path(__file__).resolve().parent.parent / "src/main/resources/assets/hexhaki"
FIRST = 0xE800
ANCIENT = 0xE808
PIRATES = 0xE810
HIGH = 9
# five rows of letter in the middle of the plate
LETTERS = {
    " ": ("0", "0", "0", "0", "0"), "-": ("000", "000", "111", "000", "000"), "K": ("101", "101", "110", "101", "101"),
    "P": ("110", "101", "110", "100", "100"), "S": ("011", "100", "010", "001", "110"), "V": ("101", "101", "101", "010", "010"),
    "W": ("10001", "10001", "10101", "11011", "10001"),
    "A": ("010", "101", "111", "101", "101"), "C": ("011", "100", "100", "100", "011"), "D": ("110", "101", "101", "101", "110"),
    "E": ("111", "100", "110", "100", "111"), "G": ("011", "100", "101", "101", "011"), "H": ("101", "101", "111", "101", "101"),
    "I": ("111", "010", "010", "010", "111"), "L": ("100", "100", "100", "100", "111"), "M": ("10001", "11011", "10101", "10001", "10001"),
    "N": ("1001", "1101", "1011", "1001", "1001"), "O": ("010", "101", "101", "101", "010"), "R": ("110", "101", "110", "101", "101"),
    "T": ("111", "010", "010", "010", "010"), "U": ("101", "101", "101", "101", "111"), "Y": ("101", "101", "010", "010", "010"),
}
# rim light, plate top, plate foot, rim dark, letters, their shade
PLATES = [
    ("COMMON", "B9C0CC", "7D8596", "666E80", "3E4454", "FFFFFF", "4A5162"),
    ("UNCOMMON", "9BEB8E", "45A84C", "358F40", "1D5628", "FFFFFF", "22602C"),
    ("RARE", "9CC4FF", "3F78E0", "3163C6", "1B3A86", "FFFFFF", "20428F"),
    ("LEGENDARY", "FFE08A", "F0A126", "D9821A", "8A4A0C", "FFFFFF", "95520F"),
    ("MYTHICAL", "FFB0F4", "D34BD8", "8F3BE0", "4B1A86", "FFFFFF", "5B2296"),
]
# before the name of a weapon of the lost age, whatever its rank: weathered bronze, letters of old gold
AGES = [
    ("ANCIENT", "D9A94E", "1F5A55", "123A3C", "7A5418", "FFE7A6", "06201F"),
]
# the same for a pirate's rank, from a deck hand's to the King's
RANKS = [
    ("GRUNT", "6E6A66", "2B2A2C", "222124", "45423F", "C9C4BC", "17161A"),
    ("NOVICE", "A8764A", "3A2718", "2C1D12", "6B4A2E", "F0BE8C", "1B110A"),
    ("ROOKIE", "4FA85C", "16351F", "102817", "2F6B3A", "9BF29A", "08170D"),
    ("DANGEROUS", "4C86D8", "152A50", "10203E", "2C5290", "A5CBFF", "081226"),
    ("SUPER-NOVA", "F07A34", "4A1D0C", "381508", "9A481A", "FFC07A", "200B03"),
    ("WARLORD", "B565F0", "341450", "270E3E", "6E3796", "E7B8FF", "160624"),
    ("YONKO", "FFD25E", "A01420", "7A0C18", "B07A1E", "FFE9A8", "3E050B"),
    ("PIRATE KING", "FFF6C8", "FFC93C", "E79A17", "9A5A08", "3A1A04", "FFE58A"),
]


def ink(code):
    return tuple(bytes.fromhex(code)) + (255,)


def mix(a, b, t):
    return tuple(round(x + (y - x) * t) for x, y in zip(ink(a), ink(b)))


def plate(word, light, top, foot, dark, white, shade):
    wide = sum(len(LETTERS[c][0]) + 1 for c in word) - 1 + 6
    im = Image.new("RGBA", (wide, HIGH), (0, 0, 0, 0))
    for y in range(HIGH):
        for x in range(wide):
            corner = x in (0, wide - 1) and y in (0, HIGH - 1)
            if corner:
                continue
            rim = x in (0, wide - 1) or y in (0, HIGH - 1)
            im.putpixel((x, y), (ink(light) if y == 0 or x == 0 and y < HIGH - 1 else ink(dark)) if rim else mix(top, foot, (y - 1) / (HIGH - 3)))
    x = 3
    for c in word:
        rows = LETTERS[c]
        for pass_ in (0, 1):
            for j, row in enumerate(rows):
                for i, on in enumerate(row):
                    if on == "1":
                        if pass_ == 0:
                            im.putpixel((x + i, 2 + j + 1), ink(shade))
                        else:
                            im.putpixel((x + i, 2 + j), ink(white))
        x += len(rows[0]) + 1
    return im


def main():
    plates = [plate(*p) for p in PLATES + AGES + RANKS]
    chars = [chr(FIRST + k) for k in range(len(PLATES))] + [chr(ANCIENT + k) for k in range(len(AGES))] + [chr(PIRATES + k) for k in range(len(RANKS))]
    wide = max(p.width for p in plates)
    sheet = Image.new("RGBA", (wide, HIGH * len(plates)), (0, 0, 0, 0))
    for k, p in enumerate(plates):
        sheet.paste(p, (0, k * HIGH))
    sheet.save(ASSETS / "textures/font/tags.png", optimize=True)
    font = {"providers": [{"type": "bitmap", "file": "hexhaki:font/tags.png", "ascent": 8, "height": HIGH, "chars": chars}]}
    (ASSETS / "font/tags.json").write_text(json.dumps(font, indent=2) + "\n")
    print(f"{len(plates)} tags, {wide} by {HIGH}")
    if len(sys.argv) > 1:
        big = Image.new("RGBA", (sheet.width + 8, sheet.height + 4 * len(plates) + 4), (22, 8, 34, 255))
        for k, p in enumerate(plates):
            big.alpha_composite(p, (4, 4 + k * (HIGH + 4)))
        big.resize((big.width * 10, big.height * 10), Image.NEAREST).save(sys.argv[1])


if __name__ == "__main__":
    main()
