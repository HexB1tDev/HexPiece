#!/usr/bin/env python3
# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""
HexPiece's own symbols for the chat and the menus: a font of small coloured pictures, nine pixels to a side as Minecraft's own letters are
drawn, so they stay crisp at every GUI scale (assets/hexhaki/font/glyphs.json, textures/font/glyphs.png). chat/Glyph names them in this
order; ChatTests holds the two together.

Usage: python3 tools/glyphs.py            writes the texture and the font
       python3 tools/glyphs.py OUT.png    also draws them all enlarged, to judge
"""
import json
import pathlib
import sys

from PIL import Image

ROOT = pathlib.Path(__file__).resolve().parent.parent
ASSETS = ROOT / "src/main/resources/assets/hexhaki"
FIRST = 0xE7A0
COLUMNS = 16
CELL = 9

# one letter a colour; each symbol may give its own meaning to a letter
INK = {
    "W": "FFFFFF", "w": "D9DEE8", "g": "9AA3B5", "G": "5E6678", "k": "2A2D38", "K": "14151C",
    "R": "F2404F", "r": "B31D35", "P": "FF7FBC", "p": "D94A93", "L": "FFD3E8",
    "O": "FF9A3C", "o": "D4661C", "Y": "FFD84F", "y": "E0A021", "C": "FFF3B0",
    "B": "5AA5FF", "b": "2C66C9", "S": "A8DCFF", "T": "46D3C4", "t": "1F8F95",
    "N": "C08A52", "n": "8A5A30", "M": "F2DDB0", "m": "D9B97C", "V": "B77BFF", "v": "7B3FD1",
    "E": "6FD66B", "e": "35994A", "F": "C9F5A8",
}

GLYPHS = [
    ("HEART_PINK", """
.PP...PP.
PLLP.PPPP
PLPPPPPPp
PPPPPPPPp
PPPPPPPpp
.PPPPPpp.
..PPPpp..
...Ppp...
....p...."""),
    ("HEART_RED", """
.RR...RR.
RLLR.RRRR
RLRRRRRRr
RRRRRRRRr
RRRRRRRrr
.RRRRRrr.
..RRRrr..
...Rrr...
....r...."""),
    ("HEART_BROKEN", """
.gg...gg.
gwwg.gggG
gwgG.gggG
ggggG.ggG
gggG.gggG
.ggggG.G.
..ggG.G..
...ggG...
....G...."""),
    ("SKULL", """
w..WWW..w
.wWWWWWw.
.WWWWWWW.
.WkkWkkW.
.WkkWkkw.
.wWWkWWw.
..wWWWw..
.w.wkw.w.
w..w.w..w"""),
    ("ANCHOR", """
...BSB...
...B.B...
...BBB...
.SBBBBBb.
....B....
B...B...b
BB..B..bb
.BBBBbbb.
...Bbb..."""),
    ("FLAG", """
NRR......
NRRRRR...
NRRWRRRR.
NRRRWRRRR
NRRWRRRr.
NRRRrr...
Nrr......
N........
n........"""),
    ("EVENT", """
....Y....
.Y..O..Y.
..OOOOO..
..OWWWO..
YOOWWWOOY
..OoWoO..
..OOWOO..
.Y..O..Y.
....Y...."""),
    ("BOSS", """
W.......W
Ww.RRR.wW
.wRRRRRw.
.RRRRRRR.
.RYkRkYr.
.RYYRYYr.
.rRRkRRr.
..RWRWr..
..r.r.r.."""),
    ("SCROLL", """
mMMMMMMm.
mNMMMMMNm
.NMnnnMN.
..MMMMMM.
..MnnnnM.
..MMMMMM.
.NMnnMMN.
mNMMMMRNm
mMMMMMMm."""),
    ("STAR", """
....Y....
....Y....
...YCY...
YYYCCYYYy
.YYCYYYy.
..YYYYy..
..YYYYy..
.YYy.yYy.
.Yy...yy."""),
    ("ARROW_UP", """
....Y....
...YCY...
..YCCYy..
.YCCYYYy.
YCCYYYYyy
..YCYYy..
..YCYYy..
..YCYYy..
..yyyyy.."""),
    ("SWORDS", """
W.......W
WS.....SW
.WS...SW.
..WS.SW..
...WSW...
.y.SWS.y.
..yS.Sy..
..ny.yn..
.n.y.y.n."""),
    ("WHEEL", """
....N....
.N.NNN.N.
..Nn.nN..
.Nn.N.nN.
NN.NYN.NN
.Nn.N.nN.
..Nn.nN..
.N.NNN.N.
....n...."""),
    ("POSTER", """
MMMMMMMm.
MnnnnnMm.
MMMMMMMm.
MGGGGGMm.
MGGwGGMm.
MGwwwGMm.
MMMMMMMm.
MRRRRRMm.
.mmmmmmm."""),
    ("HAKI", """
....VVV..
...VWVv..
..VWVv...
.VWWVVVv.
.vVVWWVv.
....VWVv.
...VWVv..
..VVVv...
..Vv....."""),
    ("FRUIT", """
....ne...
...nEEe..
.VVVnVVv.
VLVVvVVVv
VVvVVVvVv
VVVvVVVVv
vVVVVvVvv
.vVvVVvv.
..vvvvv.."""),
    ("CANDLE", """
....O....
....Y....
...YCY...
...OYO...
....k....
...www...
...wwg...
...wwg...
..Ggggg.."""),
    ("CHEST", """
.nNNNNNn.
nNNNNNNNn
nNNNNNNNn
yyyyyyyyy
nNNYCYNNn
nNNYkYNNn
nNNNYNNNn
nNNNNNNNn
.nnnnnnn."""),
    ("HEX", """
..yYYYy..
.yYCCCYy.
yYYCYCYYy
YCYnYnYYy
YCYnnnYYy
YCYnYnYyy
yYYnYnYyy
.yYYYyyy.
..yyyyy.."""),
    ("BANK", """
....W....
..WWwWW..
WWwwYwwWW
wwwwwwwwg
.W.W.W.w.
.W.W.W.w.
.W.W.W.w.
wwwwwwwwg
WWWWWWWWg"""),
    ("CROWN", """
....R....
Y..YYY..Y
YY.YCY.YY
YCYCCCYYy
YCCCYYYYy
YRYYBYYRy
YYYYYYYyy
yyyyyyyyy
........."""),
    ("ISLAND", """
.EE.EEe..
EeEEEeEe.
E..nEe.e.
...n.Ee..
...N.....
..MNMM...
.MMMMMMm.
SBBBBBBBB
.bBBSBBb."""),
    ("MAP", """
MM.mMM.mM
MMmMMMmmM
MEmMMMmMM
EEmMRMmMM
MEmRMMmnM
MMmMMMmMn
MBmBMMmMM
BBmBBMmMM
.B.mBB.mM"""),
    ("BELL", """
....Y....
...YYy...
..YCYYy..
..YCYYy..
..YCYYy..
.YCYYYYy.
YYYYYYYYy
...yYy...
....y...."""),
    ("GIFT", """
..RR.RR..
.R.RRR.r.
..RRRRr..
SSSRRSSSb
SSSRRSSSb
.BBRRBBb.
.BBRRBBb.
.BBRRBBb.
.bbrrbbb."""),
    ("HOUSE", """
....R.nn.
...RRRnn.
..RRRRrn.
.RRRRRRr.
RRRRRRRrr
.MMMMMMm.
.MSMnnMm.
.MSMnnMm.
.MMMnnMm."""),
    ("NOTE", """
.SSSSSSS.
SWWWWWWWS
SWgWgWgWS
SWWWWWWWS
SWWWWWWWS
.SSSWSSS.
...SWS...
...SS....
...S....."""),
    ("LOCK", """
..www....
.w...w...
.w...w...
.w...w...
YYYYYYYy.
YCYkYYYy.
YCYkYYYy.
YYYYYYYy.
yyyyyyyy."""),
    ("CHECK", """
.........
.......EE
......EEe
.....EEe.
EE..EEe..
EEEEEe...
.EEEe....
..Ee.....
........."""),
    ("STRENGTH", """
.........
.gg...gg.
gWg...gWg
gWg...gWg
gWgwwwgWG
gwGgggGwG
gwG...GwG
.GG...GG.
........."""),
    ("SHIELD", """
.wwwwwww.
wSSSBBBBw
wSSSBBBBw
wSSSBBBBw
wBBBSSSbw
wBBBSSSbw
.wBBSSbw.
..wBSbw..
...www..."""),
    ("GAUNTLET", """
.VVVVVVV.
VGkGkGkGV
VGkGkGkGV
VkkkkkkkV
VgGGGkkkV
VkkkkkkkV
.VGkkkkV.
.VGkkkkV.
.VVVVVVV."""),
    ("EYE", """
..BBBBB..
.BWWWWWB.
BWWSBSWWB
BWSBkBSWB
BWBkkkBWB
BWSBkBSWB
BWWSBSWWB
.BWWWWWB.
..BBBBB.."""),
    ("TOOLS", """
.wwwwwgg.
wWWWWwggg
wwwwwgggg
.gg.NN.gg
....Nn...
....Nn...
....Nn...
....Nn...
....nn..."""),
    ("PLUS", """
.........
...YYy...
...YCy...
.YYYYYYy.
.YCCCCYy.
.yyYYyyy.
...YYy...
...yyy...
........."""),
    ("BOLT", """
....YYYy.
...YCYy..
..YCYy...
.YCYYYYy.
.YYYCYy..
...YYy...
..YYy....
..Yy.....
.Yy......"""),
    ("CLOCK", """
..ggggg..
.gWWkWWg.
gWWWkWWWg
gWWWkWWWg
gWWWkkkWg
gWWWWWWWg
gwWWWWWwg
.gwwwwwg.
..ggggg.."""),
    ("FLAME", """
....R....
...ROR...
...ROR.R.
..ROOR.RR
.ROOOORRR
.ROYYOOOR
.ROYCYOOR
..ROCYOR.
...RRRR.."""),
    ("WIND", """
...SSS...
..B..SS..
.....SS..
SSSSSSB..
.......SS
BSSSSSSSB
.....S...
..B..SB..
...SSB..."""),
    ("RINGS", """
..PPPPP..
.P.....P.
P..RRR..P
P.R...R.P
P.R.W.R.P
P.R...R.P
P..RRR..P
.P.....P.
..PPPPP.."""),
    ("SPARKLE", """
....Y....
....Y....
...YCY...
..YCWCY..
YYCWWWCYY
..YCWCY..
...YCY...
....Y....
....Y...."""),
]


def main():
    rows = (len(GLYPHS) + COLUMNS - 1) // COLUMNS
    sheet = Image.new("RGBA", (COLUMNS * CELL, rows * CELL), (0, 0, 0, 0))
    for i, (name, art) in enumerate(GLYPHS):
        lines = art.strip("\n").split("\n")
        if len(lines) != CELL or any(len(line) != CELL for line in lines):
            raise SystemExit(f"{name} is not {CELL} by {CELL}: {[len(line) for line in lines]}")
        for y, line in enumerate(lines):
            for x, letter in enumerate(line):
                if letter != ".":
                    rgb = bytes.fromhex(INK[letter])
                    sheet.putpixel((i % COLUMNS * CELL + x, i // COLUMNS * CELL + y), (*rgb, 255))
    (ASSETS / "textures/font").mkdir(parents=True, exist_ok=True)
    (ASSETS / "font").mkdir(parents=True, exist_ok=True)
    sheet.save(ASSETS / "textures/font/glyphs.png", optimize=True)
    chars = ["".join(chr(FIRST + r * COLUMNS + c) if r * COLUMNS + c < len(GLYPHS) else "\0" for c in range(COLUMNS)) for r in range(rows)]
    # the Hexes' coin is a finer picture of its own (textures/font/hexes_coin.png: input/hexes/Hexes-64x64-H.zip), as high as the others
    coin = chr(FIRST + [name for name, _ in GLYPHS].index("HEX"))
    chars = [row.replace(coin, "\0") for row in chars]
    font = {"providers": [{"type": "bitmap", "file": "hexhaki:font/hexes_coin.png", "ascent": 8, "height": CELL, "chars": [coin]},
                          {"type": "bitmap", "file": "hexhaki:font/glyphs.png", "ascent": 8, "height": CELL, "chars": chars}]}
    (ASSETS / "font/glyphs.json").write_text(json.dumps(font, indent=2) + "\n")
    print(f"{len(GLYPHS)} symbols: " + " ".join(name for name, _ in GLYPHS))
    if len(sys.argv) > 1:
        big = Image.new("RGBA", sheet.size, (24, 26, 34, 255))
        big.alpha_composite(sheet)
        big.resize((sheet.width * 10, sheet.height * 10), Image.NEAREST).save(sys.argv[1])


if __name__ == "__main__":
    main()
