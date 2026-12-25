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
 * The heat on the HUD (pure: the game draws it through client/ui/GuiCanvas, the previews through their own canvas), at the top right: a
 * flame that burns the higher the hotter it is, and a gauge beside it in five parts that fills from amber to red. A crime makes it flare.
 * A small warship under it says one is on her way; a boot beside her that her Marines are ashore. Away from the island the flame is a wisp
 * of smoke, and the gauge runs out as the island forgets.
 */
public final class WantedView {
    /** The gauge: its parts, one's breadth and height, the gap between two (pixels). */
    static final int PARTS = 5;
    static final int PART = 13;
    static final int HIGH = 7;
    static final int GAP = 2;
    public static final int MARGIN = 6;
    /** The flame's box beside it. */
    static final int FLAME = 13;
    static final int[] COLOUR = {0xFFFFC548, 0xFFFFA22E, 0xFFFF7A22, 0xFFF9501E, 0xFFE62A1C};
    static final int[] LIGHT = {0xFFFFE49A, 0xFFFFCB78, 0xFFFFAE66, 0xFFFF8A5C, 0xFFFF6A52};
    static final int BACK = 0xB4140F0C;
    static final int EDGE = 0xFF0C0806;
    static final int EMPTY = 0xFF2E2622;
    static final int SMOKE = 0xFF9A948C;

    /** A warship under sail (15 x 12): '#' her hull and her mast, '+' her sails, 'o' her flag. */
    static final String[] SHIP = {
        ".......#ooo....",
        ".......#oo.....",
        "......+#+......",
        ".....++#++.....",
        "....+++#+++....",
        "...++++#++++...",
        "..+++++#+++++..",
        ".......#.......",
        "##.....#.....##",
        ".#############.",
        ".#############.",
        "..###########..",
    };
    /** A boot (9 x 9): '#' its leather, '+' its cuff, 'o' its sole. */
    static final String[] BOOT = {
        ".++++....",
        ".####....",
        ".####....",
        ".####....",
        ".#####...",
        ".#######.",
        ".########",
        ".ooo.oooo",
        ".........",
    };

    /** An anchor (12 x 12), for a shore closed off: '#' its iron, '+' the light on it, 'o' its ring. */
    static final String[] ANCHOR = {
        "....ooo.....",
        "....o.o.....",
        "....ooo.....",
        "..+######...",
        ".....#......",
        ".....#......",
        "#....#....#.",
        "##...#...##.",
        "#.#..#..#.#.",
        ".##..#..##..",
        "..##.#.##...",
        "...#####....",
    };
    /** A round shell with a fuse (12 x 13): '#' its iron, '+' the light on it, 'o' the spark. */
    static final String[] BOMB = {
        ".......o.o..",
        "......+.o...",
        ".....+.o.o..",
        "....###.....",
        "..#######...",
        ".##++#####..",
        ".#++######..",
        ".#+#######..",
        ".#########..",
        ".#########..",
        "..#######...",
        "....###.....",
    };

    private WantedView() {
    }

    /** Its breadth, the flame's with it. */
    public static int breadth() {
        return FLAME + 3 + PARTS * PART + (PARTS - 1) * GAP;
    }

    /** Where it begins on a {@code width}-wide screen. */
    public static int left(int width) {
        return width - MARGIN - breadth();
    }

    /**
     * {@code shown} is what the gauge has eased to (percent) of {@code heat}; {@code away} and {@code cooled} (0..1) as S2CWanted has them;
     * {@code ship} LandingRules' NONE, SIGHTED, ASHORE, with RINGED and SHELLED added to it; {@code rose} seconds since the last crime (negative: never); {@code time} seconds.
     */
    public static void draw(UiCanvas cv, int width, double shown, int heat, int away, double cooled, int ship, double rose, double time) {
        if (heat <= 0 && away <= 0) {
            return;
        }
        boolean here = heat > 0;
        double full = here ? Math.max(1.0, Math.min(100.0, shown)) : away * (1.0 - Math.max(0.0, Math.min(1.0, cooled)));
        int x0 = left(width);
        int y0 = MARGIN;
        double flare = here && rose >= 0.0 && rose < 0.6 ? Math.sin(Math.PI * rose / 0.6) : 0.0;
        int gx = x0 + FLAME + 3;
        int gy = y0 + 4;
        cv.fill(gx - 2, gy - 2, gx + PARTS * PART + (PARTS - 1) * GAP + 2, gy + HIGH + 2, BACK);
        for (int i = 0; i < PARTS; i++) {
            int x = gx + i * (PART + GAP);
            cv.fill(x - 1, gy - 1, x + PART + 1, gy + HIGH + 1, EDGE);
            cv.fill(x, gy, x + PART, gy + HIGH, EMPTY);
            int lit = (int) Math.round(Math.max(0.0, Math.min(1.0, full / 20.0 - i)) * PART);
            if (lit <= 0) {
                continue;
            }
            int colour = here ? COLOUR[i] : SMOKE;
            int light = here ? LIGHT[i] : 0xFFC9C4BC;
            cv.gradient(x, gy, x + lit, gy + HIGH, light, colour);
            cv.fill(x, gy, x + lit, gy + 1, mix(light, 0xFFFFFFFF, 0.35 + 0.5 * flare));
            if (flare > 0.0) {
                cv.fill(x, gy, x + lit, gy + HIGH, (int) (110 * flare) << 24 | 0xFFF2D0);
            }
        }
        if (here) {
            flame(cv, x0 + FLAME / 2.0F, y0 + 15.0F, (float) (0.62 + 0.38 * full / 100.0 + 0.3 * flare), full / 100.0, time);
        } else {
            smoke(cv, x0 + FLAME / 2.0F, y0 + 13.0F, time);
        }
        int landed = ship & 3;
        int right = width - MARGIN - 15;
        int below = gy + HIGH + 5;
        if (here && (ship & com.hexhaki.piece.landing.LandingRules.SHELLED) != 0) {
            // a shell with its fuse alight, throbbing
            boolean lit = Math.floorMod((long) Math.floor(time * 5.0), 2L) == 0;
            cv.push();
            cv.translate(right + 3, below - 1 + (lit ? 0 : 1));
            sprite(cv, BOMB, lit ? 0xFF4A4D55 : 0xFF6B3A34, 0xFF9BA1AC, lit ? 0xFFFFD257 : 0xFFFF7A22);
            cv.pop();
            right -= 18;
        }
        if (here && (ship & com.hexhaki.piece.landing.LandingRules.RINGED) != 0) {
            cv.push();
            cv.translate(right + 2, below);
            sprite(cv, ANCHOR, 0xFFB9C4D2, 0xFFEFF4FA, 0xFFFFD257);
            cv.pop();
            right -= 18;
        }
        if (here && landed > 0) {
            int sx = right;
            int sy = below;
            float bob = (float) Math.sin(time * 2.2) * 0.6F;
            cv.push();
            cv.translate(sx, sy + bob);
            sprite(cv, SHIP, 0xFF5E93CC, 0xFFFFFFFF, 0xFFFFD257);
            cv.pop();
            if (landed >= 2) {
                boolean step = Math.floorMod((long) Math.floor(time * 2.0), 2L) == 0;
                cv.push();
                cv.translate(sx - 24, sy + 1 - (step ? 1 : 0));
                sprite(cv, BOOT, 0xFF9A7148, 0xFFF2F4F6, 0xFF5A3E28);
                cv.pop();
                cv.push();
                cv.translate(sx - 13, sy + 1 - (step ? 0 : 1));
                sprite(cv, BOOT, 0xFF9A7148, 0xFFF2F4F6, 0xFF5A3E28);
                cv.pop();
            }
        }
    }

    /** A flame standing on (x, y), {@code size} of its full height, licking up: red without, amber within, its heart nearly white. */
    static void flame(UiCanvas cv, float x, float y, float size, double heat, double time) {
        int[] colours = {mix(0xFFF28A1E, 0xFFD92316, heat), mix(0xFFFFC24A, 0xFFFF7A22, heat), 0xFFFFF0B4};
        double[] wide = {5.6, 3.7, 1.9};
        double[] high = {15.0, 10.0, 5.4};
        for (int k = 0; k < 3; k++) {
            int n = 9;
            float[] xs = new float[n * 2 + 1];
            float[] ys = new float[n * 2 + 1];
            for (int i = 0; i <= n * 2; i++) {
                double u = i / (double) (n * 2); // up one side and down the other
                double v = u < 0.5 ? u * 2.0 : 2.0 - u * 2.0; // 0 at its foot, 1 at its tip
                double w = wide[k] * size * Math.pow(Math.sin(Math.PI * Math.min(1.0, 0.28 + v * 0.72)), 0.8) * (1.0 - v * 0.25);
                double lick = (Math.sin(time * 7.0 + v * 4.2 + k) * 1.5 + Math.sin(time * 11.3 + v * 7.0) * 0.6) * v * v * size;
                xs[i] = (float) (x + (u < 0.5 ? -w : w) + lick);
                ys[i] = (float) (y - v * high[k] * size * (1.0 + 0.06 * Math.sin(time * 9.0 + k)));
            }
            cv.shape(xs, ys, colours[k]);
        }
    }

    /** What is left of it: a wisp of smoke. */
    static void smoke(UiCanvas cv, float x, float y, double time) {
        for (int i = 0; i < 4; i++) {
            double t = (time * 0.45 + i * 0.25) % 1.0;
            float r = (float) (1.5 + 1.9 * t);
            float cx = (float) (x + Math.sin(t * 5.0 + i) * 1.8);
            float cy = (float) (y - t * 12.0);
            float[] xs = new float[8];
            float[] ys = new float[8];
            for (int k = 0; k < 8; k++) {
                xs[k] = cx + r * (float) Math.cos(Math.PI * k / 4.0);
                ys[k] = cy + r * (float) Math.sin(Math.PI * k / 4.0);
            }
            cv.shape(xs, ys, (int) (235 * (1.0 - t * t)) << 24 | (i % 2 == 0 ? 0x8E8880 : 0xA8A29A));
        }
    }

    /** A little picture with its dark edge: '#' {@code body}, '+' {@code light}, 'o' {@code third}. */
    static void sprite(UiCanvas cv, String[] rows, int body, int light, int third) {
        for (int pass = 0; pass < 2; pass++) {
            for (int r = 0; r < rows.length; r++) {
                for (int c = 0; c < rows[r].length(); c++) {
                    char ch = rows[r].charAt(c);
                    if (ch == '.') {
                        continue;
                    }
                    if (pass == 0) {
                        cv.fill(c - 1, r - 1, c + 2, r + 2, EDGE);
                    } else {
                        cv.fill(c, r, c + 1, r + 1, ch == '#' ? body : ch == '+' ? light : third);
                    }
                }
            }
        }
    }

    /** Between two colours, {@code t} of the way from {@code a} to {@code b}. */
    static int mix(int a, int b, double t) {
        double k = Math.max(0.0, Math.min(1.0, t));
        int out = 0;
        for (int s = 0; s <= 24; s += 8) {
            int from = a >>> s & 255;
            out |= (int) Math.round(from + ((b >>> s & 255) - from) * k) << s;
        }
        return out;
    }
}
