#!/usr/bin/env python3
# HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
# Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
#
# HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
# characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
# material and claims no rights to it.
# NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
# See LICENSE, LEGAL.md and CREDITS.md.
"""4.8.1 (the owner, item 27: "I want like the letters to be more detailed. I didn't want a Minecraft font"): bakes the clash cut-in's
lettering (ui/ClashCutInView) from a display font into one atlas and its metrics.

The font: Bangers (Google Fonts, SIL Open Font License 1.1; https://github.com/google/fonts/tree/main/ofl/bangers), a bold comic face
for an anime cut-in. Its licence goes with the atlas (textures/gui/clash_font_OFL.txt).

Every glyph is drawn twice, white on clear: once with a thick stroke (the dark rim, tinted when drawn) in the atlas's top half and once
plain (the fill, tinted the ink) at the same place in its bottom half, so the two line up exactly.

Writes src/main/resources/assets/hexhaki/textures/gui/clash_font.png and src/main/java/com/hexhaki/piece/ui/ClashFont.java.
Usage: python3 tools/clash_font.py <Bangers-Regular.ttf> <OFL.txt>
"""
import os
import shutil
import sys

from PIL import Image, ImageDraw, ImageFont
from notice import JAVA_HEADER  # noqa: E402  (HexPiece's authorship and disclaimer notice)

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
PNG = os.path.join(ROOT, "src/main/resources/assets/hexhaki/textures/gui/clash_font.png")
LICENCE = os.path.join(ROOT, "src/main/resources/assets/hexhaki/textures/gui/clash_font_OFL.txt")
JAVA = os.path.join(ROOT, "src/main/java/com/hexhaki/piece/ui/ClashFont.java")
SIZE = 56
STROKE = 4
ATLAS = 1024
HALF = ATLAS // 2
PAD = 2
CHARS = "".join(chr(c) for c in range(32, 127)) + "—’…é"


def main():
    font = ImageFont.truetype(sys.argv[1], SIZE)
    image = Image.new("RGBA", (ATLAS, ATLAS), (255, 255, 255, 0))
    draw = ImageDraw.Draw(image)
    x, y, row = PAD, PAD, 0
    rows = []
    for ch in CHARS:
        x0, y0, x1, y1 = font.getbbox(ch, anchor="ls", stroke_width=STROKE)
        w, h = x1 - x0, y1 - y0
        if ch == " ":
            w, h = 1, 1
        if x + w + PAD > ATLAS:
            x, y, row = PAD, y + row + PAD, 0
        if y + h + PAD > HALF:
            raise SystemExit("atlas too small")
        if ch != " ":
            draw.text((x - x0, y - y0), ch, font=font, anchor="ls", fill=(255, 255, 255, 255), stroke_width=STROKE,
                      stroke_fill=(255, 255, 255, 255))
            draw.text((x - x0, y - y0 + HALF), ch, font=font, anchor="ls", fill=(255, 255, 255, 255))
        rows.append((ch, x, y, w, h, x0, y0, font.getlength(ch)))
        x += w + PAD
        row = max(row, h)
    image.save(PNG)
    shutil.copyfile(sys.argv[2], LICENCE)
    cap = -font.getbbox("H", anchor="ls")[1]

    def arr(values, fmt):
        return ", ".join(fmt.format(v) for v in values)

    codes = ", ".join(str(ord(r[0])) for r in rows)
    java = f'''package com.hexhaki.piece.ui;

/**
 * 4.8.1 (the owner, item 27: "I want like the letters to be more detailed. I didn't want a Minecraft font"): the clash cut-in's lettering,
 * Bangers (Google Fonts, SIL Open Font License 1.1: textures/gui/clash_font_OFL.txt) baked by tools/clash_font.py into
 * textures/gui/clash_font.png: each glyph white on clear, outlined in the atlas's top half (the rim) and plain at the same place in its
 * bottom half ({{@link #FILL_V}} lower: the fill). GENERATED: do not edit, run tools/clash_font.py.
 */
public final class ClashFont {{
    public static final String TEXTURE = "hexhaki:textures/gui/clash_font.png";
    public static final int ATLAS = {ATLAS};
    public static final int FILL_V = {HALF};
    /** The height of a capital above the baseline, and the rim's width (atlas pixels). */
    public static final float CAP = {cap}F;
    public static final float STROKE = {STROKE}F;
    /** The characters it has, as code points (not escapes: Java reads a backslash-u quote as the string's end). */
    static final String CHARS = new String(new int[] {{{codes}}}, 0, {len(rows)});
    static final int[] U = {{{arr([r[1] for r in rows], "{}")}}};
    static final int[] V = {{{arr([r[2] for r in rows], "{}")}}};
    static final int[] W = {{{arr([r[3] for r in rows], "{}")}}};
    static final int[] H = {{{arr([r[4] for r in rows], "{}")}}};
    /** Where the glyph's box sits from the pen on the baseline (atlas pixels: + right, + down). */
    static final int[] X = {{{arr([r[5] for r in rows], "{}")}}};
    static final int[] Y = {{{arr([r[6] for r in rows], "{}")}}};
    static final float[] ADVANCE = {{{arr([r[7] for r in rows], "{:.2f}F")}}};

    private ClashFont() {{
    }}

    /** The glyph of {{@code c}} (a question mark for one it lacks). */
    public static int index(char c) {{
        int i = CHARS.indexOf(c);
        return i >= 0 ? i : CHARS.indexOf('?');
    }}

    /** How wide {{@code text}} is (atlas pixels). */
    public static float width(String text) {{
        float w = 0.0F;
        for (int i = 0; i < text.length(); i++) {{
            w += ADVANCE[index(text.charAt(i))];
        }}
        return w;
    }}

    public static int u(int glyph) {{
        return U[glyph];
    }}

    public static int v(int glyph) {{
        return V[glyph];
    }}

    public static int w(int glyph) {{
        return W[glyph];
    }}

    public static int h(int glyph) {{
        return H[glyph];
    }}

    public static int x(int glyph) {{
        return X[glyph];
    }}

    public static int y(int glyph) {{
        return Y[glyph];
    }}

    public static float advance(int glyph) {{
        return ADVANCE[glyph];
    }}
}}
'''
    with open(JAVA, "w", encoding="utf-8") as handle:
        handle.write(JAVA_HEADER + java)
    print(f"{len(rows)} glyphs, cap {cap}, atlas rows used to y={y + row}")


if __name__ == "__main__":
    main()
