/*
 * HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
 * Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
 *
 * HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
 * characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
 * material and claims no rights to it.
 * NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
 * See LICENSE, LEGAL.md and CREDITS.md.
 */
package com.hexhaki.piece.ui;

/**
 * 4.8.1 (the owner, item 27: "I want like the letters to be more detailed. I didn't want a Minecraft font"): the clash cut-in's lettering,
 * Bangers (Google Fonts, SIL Open Font License 1.1: textures/gui/clash_font_OFL.txt) baked by tools/clash_font.py into
 * textures/gui/clash_font.png: each glyph white on clear, outlined in the atlas's top half (the rim) and plain at the same place in its
 * bottom half ({@link #FILL_V} lower: the fill). GENERATED: do not edit, run tools/clash_font.py.
 */
public final class ClashFont {
    public static final String TEXTURE = "hexhaki:textures/gui/clash_font.png";
    public static final int ATLAS = 1024;
    public static final int FILL_V = 512;
    /** The height of a capital above the baseline, and the rim's width (atlas pixels). */
    public static final float CAP = 41F;
    public static final float STROKE = 4F;
    /** The characters it has, as code points (not escapes: Java reads a backslash-u quote as the string's end). */
    static final String CHARS = new String(new int[] {32, 33, 34, 35, 36, 37, 38, 39, 40, 41, 42, 43, 44, 45, 46, 47, 48, 49, 50, 51, 52, 53, 54, 55, 56, 57, 58, 59, 60, 61, 62, 63, 64, 65, 66, 67, 68, 69, 70, 71, 72, 73, 74, 75, 76, 77, 78, 79, 80, 81, 82, 83, 84, 85, 86, 87, 88, 89, 90, 91, 92, 93, 94, 95, 96, 97, 98, 99, 100, 101, 102, 103, 104, 105, 106, 107, 108, 109, 110, 111, 112, 113, 114, 115, 116, 117, 118, 119, 120, 121, 122, 123, 124, 125, 126, 8212, 8217, 8230, 233}, 0, 99);
    static final int[] U = {2, 5, 38, 80, 129, 168, 224, 268, 298, 335, 371, 408, 439, 463, 496, 519, 567, 607, 640, 681, 721, 760, 799, 839, 875, 918, 959, 984, 2, 34, 65, 95, 134, 202, 240, 280, 319, 358, 394, 431, 473, 514, 542, 577, 621, 649, 700, 742, 784, 822, 864, 903, 942, 979, 2, 40, 91, 134, 174, 214, 250, 289, 324, 360, 395, 425, 463, 503, 542, 581, 617, 654, 696, 737, 763, 798, 842, 870, 921, 963, 2, 40, 82, 121, 160, 197, 237, 275, 326, 369, 409, 449, 480, 508, 538, 575, 617, 647, 700};
    static final int[] V = {2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 2, 70, 70, 70, 70, 70, 70, 70, 70, 70, 70, 70, 70, 70, 70, 70, 70, 70, 70, 70, 70, 70, 70, 70, 70, 70, 70, 125, 125, 125, 125, 125, 125, 125, 125, 125, 125, 125, 125, 125, 125, 125, 125, 125, 125, 125, 125, 125, 125, 125, 125, 125, 125, 185, 185, 185, 185, 185, 185, 185, 185, 185, 185, 185, 185, 185, 185, 185, 185, 185, 185, 185};
    static final int[] W = {1, 31, 40, 47, 37, 54, 42, 28, 35, 34, 35, 29, 22, 31, 21, 46, 38, 31, 39, 38, 37, 37, 38, 34, 41, 39, 23, 25, 30, 29, 28, 37, 66, 36, 38, 37, 37, 34, 35, 40, 39, 26, 33, 42, 26, 49, 40, 40, 36, 40, 37, 37, 35, 38, 36, 49, 41, 38, 38, 34, 37, 33, 34, 33, 28, 36, 38, 37, 37, 34, 35, 40, 39, 24, 33, 42, 26, 49, 40, 40, 36, 40, 37, 37, 35, 38, 36, 49, 41, 38, 38, 29, 26, 28, 35, 40, 28, 51, 34};
    static final int[] H = {1, 52, 52, 50, 58, 53, 50, 52, 66, 66, 46, 37, 24, 31, 19, 53, 49, 49, 49, 50, 50, 49, 49, 50, 50, 50, 41, 41, 50, 37, 49, 50, 49, 50, 50, 49, 49, 50, 49, 51, 49, 50, 51, 51, 50, 50, 50, 50, 50, 53, 50, 49, 49, 50, 51, 51, 50, 50, 48, 53, 51, 53, 57, 14, 58, 50, 50, 49, 49, 50, 49, 51, 49, 50, 51, 51, 50, 50, 51, 50, 50, 53, 50, 49, 49, 50, 51, 51, 50, 50, 48, 49, 53, 50, 35, 31, 52, 19, 70};
    /** Where the glyph's box sits from the pen on the baseline (atlas pixels: + right, + down). */
    static final int[] X = {-4, -5, -4, -4, -4, -4, -4, -4, -4, -8, -4, -4, -6, -4, -5, -5, -4, -4, -4, -4, -4, -4, -4, -4, -4, -4, -4, -4, -4, -4, -4, -4, -4, -6, -5, -4, -4, -4, -4, -4, -4, -5, -6, -4, -4, -6, -4, -4, -5, -4, -4, -4, -4, -4, -4, -4, -7, -4, -4, -4, -4, -6, -4, -7, -4, -6, -5, -4, -4, -4, -4, -4, -4, -4, -6, -4, -4, -6, -4, -4, -5, -4, -4, -4, -4, -4, -4, -4, -7, -4, -4, -4, -4, -4, -4, -4, -4, -4, -4};
    static final int[] Y = {-4, -47, -48, -46, -50, -47, -46, -48, -54, -54, -42, -33, -14, -27, -14, -47, -45, -45, -45, -45, -45, -45, -45, -46, -46, -46, -37, -36, -46, -33, -45, -45, -44, -46, -46, -45, -45, -45, -45, -46, -45, -45, -47, -47, -46, -46, -46, -46, -45, -46, -45, -45, -45, -46, -46, -46, -45, -46, -44, -48, -47, -47, -53, -4, -54, -46, -46, -45, -45, -45, -45, -46, -45, -45, -47, -47, -46, -46, -46, -46, -45, -46, -45, -45, -45, -46, -46, -46, -45, -46, -44, -45, -47, -46, -31, -27, -48, -14, -65};
    static final float[] ADVANCE = {10.92F, 14.73F, 23.58F, 35.06F, 24.75F, 44.75F, 29.95F, 11.31F, 18.70F, 18.53F, 23.69F, 18.48F, 11.03F, 20.16F, 11.70F, 30.86F, 26.55F, 17.92F, 26.16F, 25.64F, 25.70F, 25.20F, 26.77F, 18.98F, 29.02F, 27.39F, 10.92F, 14.67F, 17.70F, 19.59F, 16.12F, 24.53F, 55.27F, 24.25F, 23.97F, 23.19F, 24.70F, 19.09F, 19.09F, 27.94F, 24.75F, 11.20F, 15.62F, 25.88F, 16.91F, 34.66F, 25.38F, 27.61F, 21.22F, 29.41F, 24.86F, 24.08F, 20.27F, 23.47F, 21.22F, 33.66F, 23.02F, 21.50F, 24.14F, 17.86F, 28.56F, 17.53F, 22.41F, 22.45F, 20.05F, 24.25F, 23.97F, 23.19F, 24.70F, 19.09F, 19.09F, 27.94F, 24.70F, 11.31F, 15.62F, 25.88F, 16.91F, 34.66F, 25.31F, 27.61F, 21.22F, 29.41F, 24.86F, 24.08F, 20.27F, 23.47F, 21.22F, 33.66F, 23.02F, 21.50F, 24.14F, 15.73F, 13.89F, 15.28F, 23.58F, 29.12F, 11.31F, 43.17F, 19.09F};

    private ClashFont() {
    }

    /** The glyph of {@code c} (a question mark for one it lacks). */
    public static int index(char c) {
        int i = CHARS.indexOf(c);
        return i >= 0 ? i : CHARS.indexOf('?');
    }

    /** How wide {@code text} is (atlas pixels). */
    public static float width(String text) {
        float w = 0.0F;
        for (int i = 0; i < text.length(); i++) {
            w += ADVANCE[index(text.charAt(i))];
        }
        return w;
    }

    public static int u(int glyph) {
        return U[glyph];
    }

    public static int v(int glyph) {
        return V[glyph];
    }

    public static int w(int glyph) {
        return W[glyph];
    }

    public static int h(int glyph) {
        return H[glyph];
    }

    public static int x(int glyph) {
        return X[glyph];
    }

    public static int y(int glyph) {
        return Y[glyph];
    }

    public static float advance(int glyph) {
        return ADVANCE[glyph];
    }
}
