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
package com.hexhaki.piece.ruin;

/**
 * Which block shape a stone takes for the eight eighths of its cell a sculpture fills (pure): full, a slab, or stairs turned and cornered
 * as the game has them, so that a sculpture's skin is worked twice as fine as the blocks it is made of. Eighths: bit x + 2z + 4y (0 the
 * west, north and bottom one).
 */
public final class Chisel {
    public static final int AIR = 0;
    public static final int FULL = 1;
    public static final int SLAB = 2;
    public static final int SLAB_TOP = 3;
    /** From here on stairs: STAIRS + facing (0 north, 1 east, 2 south, 3 west) + 4 * shape (0 straight, 1 outer left, 2 inner left) + 12 * upside down. */
    public static final int STAIRS = 4;
    public static final int COUNT = STAIRS + 24;
    private static final String[] FACING = {"north", "east", "south", "west"};
    private static final String[] SHAPE = {"straight", "outer_left", "inner_left"};
    /** The eighths each kind fills, and the kind for every eight. */
    private static final int[] FILLS = new int[COUNT];
    private static final byte[] KIND = new byte[256];

    static {
        FILLS[FULL] = 255;
        FILLS[SLAB] = 15;
        FILLS[SLAB_TOP] = 240;
        for (int f = 0; f < 4; f++) {
            int ahead = half(f);
            int left = half((f + 3) & 3);
            int[] tops = {ahead, ahead & left, ahead | left};
            for (int s = 0; s < 3; s++) {
                FILLS[STAIRS + f + 4 * s] = 15 | tops[s] << 4;
                FILLS[STAIRS + f + 4 * s + 12] = 240 | tops[s];
            }
        }
        for (int m = 0; m < 256; m++) {
            // a shape is worked only where it is all but the one asked for; an upright half (no block is one) is laid whole, or left out
            int best = Integer.bitCount(m) >= 4 ? FULL : AIR;
            double least = best == FULL ? 1.3 : 1.2;
            for (int k = 0; k < COUNT; k++) {
                double off = Integer.bitCount(FILLS[k] & ~m) + 1.1 * Integer.bitCount(m & ~FILLS[k]) + (k >= STAIRS ? 0.05 : 0.0);
                if (off < least) {
                    least = off;
                    best = k;
                }
            }
            KIND[m] = (byte) best;
        }
    }

    private Chisel() {
    }

    /** The bottom four eighths' half toward {@code facing}. */
    private static int half(int facing) {
        int m = 0;
        for (int i = 0; i < 4; i++) {
            int x = i & 1;
            int z = i >> 1;
            if (facing == 0 && z == 0 || facing == 1 && x == 1 || facing == 2 && z == 1 || facing == 3 && x == 0) {
                m |= 1 << i;
            }
        }
        return m;
    }

    /** The kind nearest to the eighths {@code mask}. */
    public static int kind(int mask) {
        return KIND[mask & 255];
    }

    /** The eighths {@code kind} fills. */
    public static int fills(int kind) {
        return FILLS[kind];
    }

    /** The state's properties for {@code kind} ("" for a full block). */
    public static String state(int kind) {
        if (kind == SLAB || kind == SLAB_TOP) {
            return kind == SLAB ? "[type=bottom]" : "[type=top]";
        }
        if (kind < STAIRS) {
            return "";
        }
        int k = kind - STAIRS;
        return "[facing=" + FACING[k & 3] + ",half=" + (k >= 12 ? "top" : "bottom") + ",shape=" + SHAPE[k / 4 % 3] + "]";
    }
}
