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
 * 4.2.9 (the owner: "a wanted system like in GTA with like the stars, like somewhere in the menu"): the wanted stars on the HUD (pure: the
 * game draws it through client/ui/GuiCanvas, the previews through their own canvas). Five stars at the top right: lit gold for each
 * star the player has where they are, dark for the rest; a star just won pops (grows and settles); away from the island they are wanted on,
 * that island's stars blink and a thin bar under them runs out as they cool.
 */
public final class WantedView {
    /** A star (11 x 11 pixels): '#' its body, '+' its light (top left). */
    static final String[] STAR = {
        ".....#.....",
        "....+##....",
        "....+##....",
        "++++#######",
        ".+########.",
        "..#######..",
        "..#######..",
        ".####.####.",
        ".###...###.",
        ".##.....##.",
        "...........",
    };
    public static final int SIZE = 11;
    public static final int GAP = 3;
    public static final int MARGIN = 6;
    static final int GOLD = 0xFFFFC93A;
    static final int GOLD_LIGHT = 0xFFFFF0A8;
    static final int GOLD_DARK = 0xFFC88A12;
    static final int OUTLINE = 0xFF241A10;
    static final int EMPTY = 0x99303030;
    static final int EMPTY_EDGE = 0xAA101010;
    static final int BAR = 0xFFFFC93A;
    static final int BAR_BACK = 0x88000000;

    private WantedView() {
    }

    /** Where the first (leftmost) star is drawn on a {@code width}-wide screen. */
    public static int left(int width) {
        return width - MARGIN - 5 * SIZE - 4 * GAP;
    }

    /**
     * The stars: {@code stars} lit where the player is; away from where they are wanted ({@code stars} 0), that island's {@code away}
     * stars blinking and {@code cooled} (0..1) of the bar run out; {@code popAge} seconds since the last star was won (it pops in its first
     * half second); {@code time} in seconds (the blink).
     */
    public static void draw(UiCanvas cv, int width, int height, int stars, int away, double cooled, double popAge, double time) {
        if (stars <= 0 && away <= 0) {
            return;
        }
        int x0 = left(width);
        int y0 = MARGIN;
        boolean blinkOn = Math.floorMod((long) Math.floor(time * 2.5), 2L) == 0;
        for (int i = 0; i < 5; i++) {
            int x = x0 + i * (SIZE + GAP);
            boolean lit = i < stars || stars <= 0 && i < away && blinkOn;
            float scale = 1.0F;
            if (stars > 0 && i == stars - 1 && popAge >= 0.0 && popAge < 0.5) {
                double t = popAge / 0.5;
                scale = (float) (1.0 + 0.6 * Math.sin(Math.PI * t) * (1.0 - t * 0.4));
            }
            cv.push();
            cv.translate(x + SIZE / 2.0F, y0 + SIZE / 2.0F);
            cv.scale(scale);
            cv.translate(-SIZE / 2.0F, -SIZE / 2.0F);
            star(cv, 0, 0, lit);
            cv.pop();
        }
        if (stars <= 0 && away > 0) {
            // cooling: the bar runs out as they lie low away from the island
            int w = 5 * SIZE + 4 * GAP;
            int y = y0 + SIZE + 3;
            cv.fill(x0, y, x0 + w, y + 2, BAR_BACK);
            int left = (int) Math.round(w * (1.0 - Math.max(0.0, Math.min(1.0, cooled))));
            cv.fill(x0, y, x0 + left, y + 2, BAR);
        }
    }

    /** One star at (x, y): outlined, gold and lit from the top left, or dark. */
    static void star(UiCanvas cv, int x, int y, boolean lit) {
        for (int r = 0; r < SIZE; r++) {
            for (int c = 0; c < SIZE; c++) {
                if (STAR[r].charAt(c) == '.') {
                    continue;
                }
                // the outline: every star pixel's empty neighbours
                for (int[] d : new int[][] {{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) {
                    int rr = r + d[1];
                    int cc = c + d[0];
                    if (rr < 0 || rr >= SIZE || cc < 0 || cc >= SIZE || STAR[rr].charAt(cc) == '.') {
                        cv.fill(x + cc, y + rr, x + cc + 1, y + rr + 1, lit ? OUTLINE : EMPTY_EDGE);
                    }
                }
            }
        }
        for (int r = 0; r < SIZE; r++) {
            for (int c = 0; c < SIZE; c++) {
                char ch = STAR[r].charAt(c);
                if (ch == '.') {
                    continue;
                }
                int colour = !lit ? EMPTY : ch == '+' ? GOLD_LIGHT : r >= 7 || c >= 8 ? GOLD_DARK : GOLD;
                cv.fill(x + c, y + r, x + c + 1, y + r + 1, colour);
            }
        }
    }
}
