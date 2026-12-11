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
package com.hexhaki.piece.fleet;

/**
 * 5.3.8 (the owner's sea exploration list: "enemy pirate crews with randomized ships, different randomized flags"): the flags the sea's
 * own ships fly, drawn on the flag canvas (fleet/ShipLook: 32 x 16 cells, a cell's value a dye 1..16, 0 the cloth). Pure, from a seed:
 * every pirate crew its own Jolly Roger (a skull of one of several shapes, with or without a hat, a bandana, horns or an eye patch, over
 * crossed bones, crossed swords or a single bone, white or bone-yellow on black, red or another dark field), every marine ship the
 * Marines' own: a gull with its wings spread over the word MARINE (blue on white, or white on blue). tools/sea_flag_preview.py draws a
 * sheet of them.
 */
public final class SeaFlags {
    private SeaFlags() {
    }

    /** The dyes (ShipLook.PALETTE's order, a cell's value). */
    static final byte WHITE = 1;
    static final byte LIGHT_GREY = 2;
    static final byte GREY = 3;
    static final byte BLACK = 4;
    static final byte BROWN = 5;
    static final byte RED = 6;
    static final byte ORANGE = 7;
    static final byte YELLOW = 8;
    static final byte GREEN = 10;
    static final byte BLUE = 13;
    static final byte PURPLE = 14;

    static final int W = ShipLook.FLAG_W;
    static final int H = ShipLook.FLAG_H;

    /** A pirate crew's flag for {@code seed}. */
    public static byte[] pirate(long seed) {
        java.util.Random r = new java.util.Random(seed * 0x5DEECE66DL + 11L);
        byte[] f = ShipLook.blankFlag();
        // the field: mostly black, sometimes red, now and then another dark cloth
        double fieldRoll = r.nextDouble();
        byte field = fieldRoll < 0.6 ? BLACK : fieldRoll < 0.82 ? RED : fieldRoll < 0.9 ? PURPLE : fieldRoll < 0.96 ? GREEN : BROWN;
        fillAll(f, field);
        // the emblem: white bone, or a yellowed one
        byte ink = r.nextDouble() < 0.78 ? WHITE : YELLOW;
        int behind = r.nextInt(4); // 0 crossed bones, 1 crossed swords, 2 a bone under the jaw, 3 crossed bones
        String[] skull = SKULLS[r.nextInt(SKULLS.length)];
        int wear = r.nextInt(7); // 0, 1 bare; 2 tricorne; 3 bandana; 4 horns; 5 a straw brim; 6 an eye patch
        boolean scar = wear != 6 && r.nextInt(5) == 0;
        int sx = 10;
        int sy = wear >= 2 && wear <= 5 ? 4 : 3;
        if (behind == 0 || behind == 3) {
            bones(f, ink);
        } else if (behind == 1) {
            swords(f, ink, field);
        } else {
            bone(f, 6, 14, 25, ink);
        }
        // the skull, kept apart from what is behind it by a cell of the field all round
        stamp(f, skull, sx, sy, field, ink, field, true);
        if (wear == 6) {
            block(f, sx + 2, sy + 3, 3, 2, field == BLACK ? GREY : BLACK);
            line(f, sx, sy + 2, sx + 11, sy + 1, field == BLACK ? GREY : BLACK);
        }
        if (scar) {
            line(f, sx + 7, sy + 1, sx + 9, sy + 5, field);
        }
        switch (wear) {
            case 2 -> stamp(f, TRICORNE, sx - 2, sy - 3, field, field == BLACK ? GREY : BLACK, ink == YELLOW ? RED : YELLOW, false);
            case 3 -> stamp(f, BANDANA, sx - 1, sy - 2, field, field == RED ? BLACK : RED, WHITE, false);
            case 4 -> stamp(f, HORNS, sx - 2, sy - 4, field, ink, ink, false);
            case 5 -> stamp(f, STRAW, sx - 2, sy - 3, field, YELLOW, field == RED ? BLACK : RED, false);
            default -> {
            }
        }
        return f;
    }

    /** A marine ship's flag for {@code seed}: the gull over MARINE, blue on white (most) or white on blue. */
    public static byte[] marine(long seed) {
        java.util.Random r = new java.util.Random(seed * 0x5DEECE66DL + 29L);
        byte[] f = ShipLook.blankFlag();
        boolean inverse = r.nextInt(4) == 0;
        byte field = inverse ? BLUE : WHITE;
        byte ink = inverse ? WHITE : BLUE;
        fillAll(f, field);
        stamp(f, GULL, 3, 1, field, ink, ink, false);
        word(f, "MARINE", -1, 9, ink);
        return f;
    }

    /**
     * 5.5.1: a passenger ship's flag for {@code seed}: a merchant's: a white field, a band of one colour top and bottom, an anchor in the
     * middle in the band's colour (never red or black: no crew's colours). Every cell drawn, so it is all of her ensign and her sails'
     * emblem (ShipLook.compose: a blank flag would leave her hull's own skull or MARINE showing).
     */
    public static byte[] civilian(long seed) {
        java.util.Random r = new java.util.Random(seed * 0x5DEECE66DL + 47L);
        byte[] f = ShipLook.blankFlag();
        byte[] inks = {BLUE, GREEN, ORANGE, YELLOW, PURPLE};
        byte ink = inks[r.nextInt(inks.length)];
        fillAll(f, WHITE);
        block(f, 0, 0, W, 2, ink);
        block(f, 0, H - 2, W, 2, ink);
        stamp(f, ANCHOR, (W - ANCHOR[0].length()) / 2, 3, WHITE, ink, ink, false);
        return f;
    }

    /** The merchants' anchor, 11 x 10. */
    static final String[] ANCHOR = {
        "....XXX....",
        "....X.X....",
        "....XXX....",
        "..XXXXXXX..",
        ".....X.....",
        ".....X.....",
        "X....X....X",
        "XX...X...XX",
        ".XX..X..XX.",
        "..XXXXXXX..",
    };

    /** The flag of a ship of the sea's own, {@code pirate} or a marine, for {@code seed}. */
    public static byte[] of(boolean pirate, long seed) {
        return pirate ? pirate(seed) : marine(seed);
    }

    // ------------------------------------------------------------------------------------------------------------ the pictures

    /** The skulls, 12 x 10: X the bone, o a hollow (the field shows through). */
    static final String[][] SKULLS = {
        {
            "...XXXXXX...",
            ".XXXXXXXXXX.",
            "XXXXXXXXXXXX",
            "XXooXXXXooXX",
            "XXoooXXoooXX",
            "XXXXXXXXXXXX",
            ".XXXXooXXXX.",
            "..XXXXXXXX..",
            "...XoXXoX...",
            "...XXXXXX...",
        },
        {
            "..XXXXXXXX..",
            ".XXXXXXXXXX.",
            "XXXXXXXXXXXX",
            "XXoooXXoooXX",
            "XXoooXXoooXX",
            "XXXXXooXXXXX",
            ".XXXXXXXXXX.",
            "..XoXoXoXo..",
            "..XXXXXXXX..",
            "............",
        },
        {
            "...XXXXXX...",
            "..XXXXXXXX..",
            ".XXXXXXXXXX.",
            ".XXooXXooXX.",
            ".XoooXXoooX.",
            ".XXXXXXXXXX.",
            "..XXXooXXX..",
            "...XXXXXX...",
            "...XoXXoX...",
            "....XXXX....",
        },
    };

    /** A tricorne over the skull, 16 x 4: X its felt, Y its band. */
    static final String[] TRICORNE = {
        ".....XXXXXX.....",
        "X...XXXXXXXX...X",
        "XX..YYYYYYYY..XX",
        "XXXXXXXXXXXXXXXX",
    };

    /** A bandana tied on, 14 x 4: X the cloth, Y its spots. */
    static final String[] BANDANA = {
        "...XXXXXXXX...",
        "..XXYXXXXYXXX.",
        ".XXXXXXYXXXXXX",
        "............XX",
    };

    /** Horns, 16 x 5. */
    static final String[] HORNS = {
        "X..............X",
        "X..............X",
        "XX............XX",
        ".XX..........XX.",
        "..XX........XX..",
    };

    /** A straw brim, 16 x 4: X the straw, Y its band. */
    static final String[] STRAW = {
        "....XXXXXXXX....",
        "....YYYYYYYY....",
        "XXXXXXXXXXXXXXXX",
        ".XXXXXXXXXXXXXX.",
    };

    /** The Marines' gull, its wings spread, 26 x 7. */
    static final String[] GULL = {
        "XXX....................XXX",
        ".XXXX................XXXX.",
        "..XXXXX....XXXX....XXXXX..",
        "...XXXXXX.XXXXXX.XXXXXX...",
        ".....XXXXXXXXXXXXXXXX.....",
        "........XXXXXXXXXX........",
        "...........XXXX...........",
    };

    /** The word's capitals, 5 rows each (M five wide, N four, the rest three). */
    static final java.util.Map<Character, String[]> FONT = java.util.Map.of(
        'M', new String[] {"X...X", "XX.XX", "X.X.X", "X...X", "X...X"},
        'A', new String[] {".X.", "X.X", "XXX", "X.X", "X.X"},
        'R', new String[] {"XX.", "X.X", "XX.", "X.X", "X.X"},
        'I', new String[] {"XXX", ".X.", ".X.", ".X.", "XXX"},
        'N', new String[] {"X..X", "XX.X", "X.XX", "X..X", "X..X"},
        'E', new String[] {"XXX", "X..", "XX.", "X..", "XXX"});

    static void word(byte[] f, String text, int x, int y, byte ink) {
        int width = 0;
        for (int i = 0; i < text.length(); i++) {
            width += FONT.get(text.charAt(i))[0].length() + (i > 0 ? 1 : 0);
        }
        int at = x < 0 ? (W - width) / 2 : x;
        for (int i = 0; i < text.length(); i++) {
            String[] g = FONT.get(text.charAt(i));
            for (int gy = 0; gy < g.length; gy++) {
                for (int gx = 0; gx < g[gy].length(); gx++) {
                    if (g[gy].charAt(gx) == 'X') {
                        set(f, at + gx, y + gy, ink);
                    }
                }
            }
            at += g[0].length() + 1;
        }
    }

    /**
     * A picture at (x, y): X in {@code ink}, Y in {@code second}, o (a hollow) in {@code field}; with {@code ring}, every cell beside
     * the picture first set to the field (it stands apart from what is behind it).
     */
    static void stamp(byte[] f, String[] pic, int x, int y, byte field, byte ink, byte second, boolean ring) {
        if (ring) {
            for (int py = 0; py < pic.length; py++) {
                for (int px = 0; px < pic[py].length(); px++) {
                    if (pic[py].charAt(px) != '.') {
                        for (int dy = -1; dy <= 1; dy++) {
                            for (int dx = -1; dx <= 1; dx++) {
                                set(f, x + px + dx, y + py + dy, field);
                            }
                        }
                    }
                }
            }
        }
        for (int py = 0; py < pic.length; py++) {
            for (int px = 0; px < pic[py].length(); px++) {
                char c = pic[py].charAt(px);
                if (c == 'X') {
                    set(f, x + px, y + py, ink);
                } else if (c == 'Y') {
                    set(f, x + px, y + py, second);
                } else if (c == 'o') {
                    set(f, x + px, y + py, field);
                }
            }
        }
    }

    /** Two bones crossed behind the skull, their knobbed ends at the flag's corners. */
    static void bones(byte[] f, byte ink) {
        line(f, 5, 3, 26, 13, ink);
        line(f, 5, 4, 26, 14, ink);
        line(f, 5, 13, 26, 3, ink);
        line(f, 5, 14, 26, 4, ink);
        for (int[] k : new int[][] {{4, 2}, {27, 2}, {4, 15}, {27, 15}, {3, 4}, {28, 4}, {3, 13}, {28, 13}}) {
            set(f, k[0], k[1], ink);
        }
        block(f, 3, 2, 2, 2, ink);
        block(f, 27, 2, 2, 2, ink);
        block(f, 3, 14, 2, 2, ink);
        block(f, 27, 14, 2, 2, ink);
    }

    /** A bone lying across under the jaw, from x0 to x1 on row y. */
    static void bone(byte[] f, int x0, int y, int x1, byte ink) {
        line(f, x0, y, x1, y, ink);
        block(f, x0 - 2, y - 1, 2, 3, ink);
        block(f, x1 + 1, y - 1, 2, 3, ink);
    }

    /** Two cutlasses crossed behind the skull, their points up at the top corners, their hilts at the bottom ones. */
    static void swords(byte[] f, byte ink, byte field) {
        byte steel = ink == YELLOW ? LIGHT_GREY : ink;
        line(f, 7, 13, 26, 1, steel);
        line(f, 7, 12, 25, 1, steel);
        line(f, 24, 13, 5, 1, steel);
        line(f, 24, 12, 6, 1, steel);
        byte guard = YELLOW;
        line(f, 5, 12, 8, 14, guard);
        line(f, 26, 12, 23, 14, guard);
        block(f, 4, 14, 2, 2, BROWN);
        block(f, 26, 14, 2, 2, BROWN);
    }

    // ------------------------------------------------------------------------------------------------------------ drawing

    static void fillAll(byte[] f, byte v) {
        java.util.Arrays.fill(f, v);
    }

    static void block(byte[] f, int x, int y, int w, int h, byte v) {
        for (int dy = 0; dy < h; dy++) {
            for (int dx = 0; dx < w; dx++) {
                set(f, x + dx, y + dy, v);
            }
        }
    }

    static void line(byte[] f, int x0, int y0, int x1, int y1, byte v) {
        int dx = Math.abs(x1 - x0);
        int dy = -Math.abs(y1 - y0);
        int sx = x0 < x1 ? 1 : -1;
        int sy = y0 < y1 ? 1 : -1;
        int err = dx + dy;
        while (true) {
            set(f, x0, y0, v);
            if (x0 == x1 && y0 == y1) {
                return;
            }
            int e2 = 2 * err;
            if (e2 >= dy) {
                err += dy;
                x0 += sx;
            }
            if (e2 <= dx) {
                err += dx;
                y0 += sy;
            }
        }
    }

    static void set(byte[] f, int x, int y, byte v) {
        if (x >= 0 && y >= 0 && x < W && y < H) {
            f[y * W + x] = v;
        }
    }
}
