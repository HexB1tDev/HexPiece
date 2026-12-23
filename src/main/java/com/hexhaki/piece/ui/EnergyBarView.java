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
 * The Energy bar, drawn over the food bar (client/EnergyBar): what every Haki burns. A slanted yellow bar filling out leftward from a small
 * thunderbolt at its right end, the hunger bar's way; the fill cel-lit (a light band on top, a dark one under), light sliding through it,
 * notches every fifth. While a Haki burns it, sparks jump along the fill and the bolt flickers. What was just spent stays white a moment
 * before it drains away; low, it blinks; something refused for want of Energy flashes the frame red and shakes it. Pure: GUI pixels into
 * a {@link UiCanvas}, previewed by tools/preview/UiPreview exactly as the game draws it.
 */
public final class EnergyBarView {
    private EnergyBarView() {
    }

    /** The bar's size (GUI pixels): as wide as the food row, the thunderbolt's box. */
    public static final int WIDTH = 81;
    public static final int HEIGHT = 7;
    public static final int SLANT = 3;
    public static final int EMBLEM = 11;
    /** Its yellow. */
    public static final int COLOUR = 0xFFC61E;

    static int argb(int alpha, int rgb) {
        return (Math.max(0, Math.min(255, alpha)) << 24) | (rgb & 0xFFFFFF);
    }

    static int mix(int a, int b, double t) {
        double u = Math.max(0.0, Math.min(1.0, t));
        int r = (int) Math.round(((a >> 16) & 255) * (1 - u) + ((b >> 16) & 255) * u);
        int g = (int) Math.round(((a >> 8) & 255) * (1 - u) + ((b >> 8) & 255) * u);
        int bl = (int) Math.round((a & 255) * (1 - u) + (b & 255) * u);
        return r << 16 | g << 8 | bl;
    }

    /** A slanted band from x0 to x1 (the bar's own slant), rows y0 to y1, its left edge leaning {@code SLANT} over its height. */
    static void band(UiCanvas c, float x0, float x1, float y0, float y1, float top, int argb) {
        if (x1 - x0 <= 0.01F || y1 <= y0) {
            return;
        }
        float k = SLANT / (float) HEIGHT;
        float lt = x0 + (y0 - top) * -k + SLANT;
        float lb = x0 + (y1 - top) * -k + SLANT;
        float rt = x1 + (y0 - top) * -k + SLANT;
        float rb = x1 + (y1 - top) * -k + SLANT;
        c.polygon(new float[] {lt, rt, rb, lb}, new float[] {y0, y0, y1, y1}, argb);
    }

    /** The thunderbolt, a letter a pixel: k its dark edge, C its light, Y its yellow, y its shade. */
    private static final String[] BOLT = {
        "....kkkkk",
        "...kCYYyk",
        "..kCYYyk.",
        "..kCYyk..",
        ".kCYYkkkk",
        ".kCYYYYyk",
        ".kkkkYyk.",
        "...kYyk..",
        "..kYyk...",
        "..kyk....",
        "..kk....."};

    /**
     * The bar with its right end (the bolt's middle) at ({@code right}, {@code top}): {@code fill} 0 to 1 the Energy, {@code chip} 0 to 1
     * what it was a moment ago (shown in white past the fill), {@code time} in ticks (the light's slide, the blink), {@code denied} 0 to 1
     * a refusal's flash (1 just refused), {@code burning}: a Haki burns it now.
     */
    public static void draw(UiCanvas c, int right, int top, double fill, double chip, double time, double denied, boolean burning) {
        int shake = denied > 0.5 ? (((int) (time * 2.0)) % 2 == 0 ? 1 : -1) : 0;
        float x0 = right - WIDTH + shake;
        float x1 = right - EMBLEM / 2.0F + shake;
        float y0 = top;
        float y1 = top + HEIGHT;
        boolean low = fill < 0.25;
        boolean blink = low && ((int) (time / 6.0)) % 2 == 0;
        int frame = denied > 0.0 ? mix(0x101522, 0xE02A2A, denied) : blink ? 0x3A1218 : 0x101522;
        // the frame and the dark track inside it
        band(c, x0 - 1, x1 + 1, y0 - 1, y1 + 1, y0, argb(235, frame));
        band(c, x0, x1, y0, y1, y0, argb(220, 0x1C2333));
        band(c, x0, x1, y0, y0 + 1, y0, argb(220, 0x262E42));
        float span = x1 - x0;
        float filled = (float) (span * Math.max(0.0, Math.min(1.0, fill)));
        float chipped = (float) (span * Math.max(0.0, Math.min(1.0, chip)));
        // what a move just cost: white, draining away
        if (chipped > filled + 0.5F) {
            band(c, x1 - chipped, x1 - filled, y0, y1, y0, argb(230, 0xF4F7FF));
        }
        if (filled > 0.5F) {
            int base = blink ? mix(COLOUR, 0xFF4040, 0.45) : COLOUR;
            float fx = x1 - filled;
            band(c, fx, x1, y0, y1, y0, argb(255, mix(base, 0xE08A00, 0.15)));
            band(c, fx, x1, y0, y0 + 2, y0, argb(255, mix(base, 0xFFFBD0, 0.6)));
            band(c, fx, x1, y1 - 2, y1, y0, argb(255, mix(base, 0x8A4A00, 0.5)));
            // light sliding through the fill (thin leaning bands), quicker while it burns
            float slide = (float) ((time * (burning ? 0.9 : 0.35)) % 9.0);
            for (float sx = fx - 9 + slide; sx < x1; sx += 9.0F) {
                float a = Math.max(fx, sx);
                float b = Math.min(x1, sx + 2.0F);
                band(c, a, b, y0 + 2, y1 - 2, y0, argb(110, 0xFFFFFF));
            }
            if (burning && filled > 8) {
                // sparks along the fill: short jagged strokes, new ones every other tick
                java.util.Random random = new java.util.Random((long) (time / 2.0) * 7919L);
                for (int k = 0; k < 3; k++) {
                    float sx = fx + 2 + random.nextFloat() * (filled - 8);
                    float sy = y0 + 1 + random.nextInt(3);
                    c.fill(Math.round(sx), Math.round(sy), Math.round(sx) + 2, Math.round(sy) + 1, 0xFFFFFFFF);
                    c.fill(Math.round(sx) + 2, Math.round(sy) + 1, Math.round(sx) + 3, Math.round(sy) + 2, 0xFFFFFFFF);
                    c.fill(Math.round(sx) + 3, Math.round(sy) + 2, Math.round(sx) + 5, Math.round(sy) + 3, 0xFFFFFFFF);
                }
            }
            // its leading edge: a bright line
            band(c, fx, Math.min(x1, fx + 1.0F), y0, y1, y0, argb(230, mix(base, 0xFFFFFF, 0.7)));
        }
        // notches every fifth
        for (int k = 1; k < 5; k++) {
            float nx = x1 - span * k / 5.0F;
            band(c, nx, nx + 1.0F, y0 + 1, y1, y0, argb(140, 0x0A0D14));
        }
        bolt(c, right + shake, top + HEIGHT / 2, time, frame, burning, fill <= 0.01);
    }

    /** The thunderbolt round ({@code cx}, {@code cy}): bright, flickering while it burns, grey when the bar is empty. */
    static void bolt(UiCanvas c, int cx, int cy, double time, int frame, boolean burning, boolean empty) {
        boolean flash = burning && (int) (time / 3.0) % 4 == 0;
        int x0 = cx - 4;
        int y0 = cy - BOLT.length / 2;
        for (int y = 0; y < BOLT.length; y++) {
            for (int x = 0; x < BOLT[y].length(); x++) {
                int rgb = switch (BOLT[y].charAt(x)) {
                    case 'k' -> frame;
                    case 'C' -> 0xFFF8C8;
                    case 'Y' -> flash ? 0xFFF08A : 0xFFD42A;
                    case 'y' -> flash ? 0xFFD42A : 0xE59A12;
                    default -> -1;
                };
                if (rgb >= 0) {
                    c.fill(x0 + x, y0 + y, x0 + x + 1, y0 + y + 1, argb(255, empty && rgb != frame ? mix(rgb, 0x4A4F5C, 0.8) : rgb));
                }
            }
        }
    }
}
