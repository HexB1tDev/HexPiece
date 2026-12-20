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
package com.hexhaki.piece.haki;

/**
 * 2.3.4: which pixels of a player's skin are the hand that Armament blackens, and how dark (pure, tested in {@code RyouTests}). The
 * owner: "it's not the actual skin blackening, look at Nika, how the skin turns white, why not use that for haki?": as the original
 * turns the skin white for Nika (its Gear 5 skin, recoloured pixel by pixel), Armament turns the hand's own pixels black, the arm's
 * base layer and its sleeve layer, so the model itself is drawn with black hands (client/haki/HakiSkin).
 * 2.4.7: it spreads pixel by pixel as the Haki comes on, the fist first ({@link #reveal}, {@link #at}), and draws back as it goes off.
 *
 * <p>The hand is the lowest part of each arm (2.1.9: the hands, never the whole arm): on the arm's 12
 * rows of sides, the last three black, fading up over the three above (the wrist); the fist's end all black. The arm boxes lie where
 * the player model takes them on a 64-wide skin (scaled for a larger one): the right arm at (40, 16), the left at (32, 48), their
 * sleeves at (40, 32) and (48, 48); a box's sides run 2 x (depth + width) across from {@code u}, 12 rows down from {@code v} + depth,
 * its bottom face (the fist's end) width x depth at ({@code u} + depth + width, {@code v}); slim arms are 3 wide, wide ones 4. An old
 * 64 x 32 skin has the right arm only (the left is drawn from it).
 */
public final class HandCoat {
    /** The arm boxes' corners (u, v) on a 64-wide skin: the right arm, the left, the right sleeve, the left sleeve. */
    static final int[][] ARMS = {{40, 16}, {32, 48}, {40, 32}, {48, 48}};
    /** How black each of the arm's 12 rows of sides was, from the shoulder down (until 3.6.0: the hand and the wrist only). */
    static final float[] ROWS = {0, 0, 0, 0, 0, 0, 0.15F, 0.45F, 0.8F, 1, 1, 1};
    /**
     * 3.6.0: the coat climbs higher up the arm, unevenly, its edge ragged: the coat reaches past the elbow (row 6), its edge a different row in every column
     * round the arm (between {@link #EDGE_HIGH} and {@link #EDGE_LOW}), a pixel of fade above it and now and then a tongue of black
     * reaching one row higher.
     */
    static final int EDGE_HIGH = 2;
    static final int EDGE_LOW = 5;

    /** 3.6.0: how black row {@code row} of column {@code column} round the arm is (the ragged edge: the same on every skin). */
    static float coat(int column, int row) {
        int h = column * 0x9E3779B1 ^ 0x5BD1E995;
        h ^= h >>> 15;
        h *= 0x2C1B3C6D;
        h ^= h >>> 12;
        int n = column + 1;
        int g = n * 0x27D4EB2D;
        g ^= g >>> 15;
        // the edge wanders round the arm: a column's edge near its neighbour's, now and then a step
        double wave = 0.5 + 0.35 * Math.sin(column * 1.9 + 0.7) + 0.15 * ((h & 255) / 255.0 - 0.5) * 2.0;
        int edge = EDGE_HIGH + (int) Math.round(Math.max(0.0, Math.min(1.0, wave)) * (EDGE_LOW - EDGE_HIGH));
        if (row > edge) {
            return 1.0F;
        }
        if (row == edge) {
            return 0.7F;
        }
        if (row == edge - 1 && (g & 3) == 0) {
            return 0.45F; // a tongue of black above the edge
        }
        return 0.0F;
    }
    static final int DEPTH = 4;
    static final int HEIGHT = 12;

    private HandCoat() {
    }

    /** How black pixel ({@code x}, {@code y}) of a {@code width} x {@code height} skin is (0 untouched, 1 black). */
    public static float amount(int x, int y, int width, int height, boolean slim) {
        int scale = width / 64;
        if (scale <= 0 || x < 0 || y < 0 || x >= width || y >= height) {
            return 0.0F;
        }
        int px = x / scale;
        int py = y / scale;
        int arms = height * 2 == width ? 1 : ARMS.length;
        int w = slim ? 3 : 4;
        float best = 0.0F;
        for (int i = 0; i < arms; i++) {
            int u = ARMS[i][0];
            int v = ARMS[i][1];
            if (px >= u && px < u + 2 * DEPTH + 2 * w && py >= v + DEPTH && py < v + DEPTH + HEIGHT) {
                best = Math.max(best, coat(px - u, py - v - DEPTH));
            }
            if (px >= u + DEPTH + w && px < u + DEPTH + 2 * w && py >= v && py < v + DEPTH) {
                best = 1.0F;
            }
        }
        return best;
    }

    /** 2.4.7: how long a pixel takes to turn, in progress (0..1 over the whole coat). */
    public static final float SPREAD = 0.18F;

    /**
     * 2.4.7: the skin itself turns black, slowly and pixel by pixel, as the Nika fruit turns it white: the progress (0..1) at which pixel ({@code x}, {@code y}) starts turning black, as the original
     * turns Nika's skin white ({@code GearJacketPattern}: each pixel its own moment, by its row, a little out of step with its
     * neighbours): the fist's end first, then up the hand from the knuckles to the wrist, every pixel jittered by its own hash. Past the
     * coat (where {@link #amount} is 0) it is 1.
     */
    public static float reveal(int x, int y, int width, int height, boolean slim) {
        int scale = width / 64;
        if (amount(x, y, width, height, slim) <= 0.0F || scale <= 0) {
            return 1.0F;
        }
        int px = x / scale;
        int py = y / scale;
        int arms = height * 2 == width ? 1 : ARMS.length;
        int w = slim ? 3 : 4;
        float row = 0.0F;
        for (int i = 0; i < arms; i++) {
            int u = ARMS[i][0];
            int v = ARMS[i][1];
            if (px >= u && px < u + 2 * DEPTH + 2 * w && py >= v + DEPTH && py < v + DEPTH + HEIGHT) {
                // the sides: the lowest row (11) first, up past the elbow (3.6.0: to its ragged edge, row 2 at the highest)
                row = Math.max(row, (HEIGHT - 1 - (py - v - DEPTH)) / 9.0F);
            }
        }
        int h = (x * 73856093) ^ (y * 19349663);
        h ^= h >>> 13;
        h *= 0x5BD1E995;
        h ^= h >>> 15;
        float jitter = (h & 0xFFFF) / 65535.0F;
        return 0.04F + Math.min(1.0F, row) * 0.58F + jitter * 0.14F;
    }

    /** 2.4.7: how black pixel ({@code x}, {@code y}) is at {@code progress} (0 untouched, 1 its full {@link #amount}). */
    public static float at(int x, int y, int width, int height, boolean slim, float progress) {
        float amount = amount(x, y, width, height, slim);
        if (amount <= 0.0F) {
            return 0.0F;
        }
        float t = Math.max(0.0F, Math.min(1.0F, (progress - reveal(x, y, width, height, slim)) / SPREAD));
        return amount * t * t * (3.0F - 2.0F * t);
    }

    /**
     * {@code pixel} as the coat finishes it at {@code amount} (0..1 of its full black): the black alone ({@link #coat}). The coat
     * carries no highlight, gloss or reflection of any kind: a set coat is one flat, pure black, its alpha untouched.
     */
    public static int finish(int pixel, int x, int y, int width, int height, boolean slim, float amount) {
        return coat(pixel, amount);
    }

    /**
     * {@code pixel} (four 8-bit channels, alpha the top byte; the colour channels in either order) {@code amount} of the way to black.
     * The full coat is pure black, nothing of the skin's colour or shading left under it, so it reads far darker than any skin it
     * covers; its alpha untouched (a sleeve's empty pixels stay empty).
     */
    public static int coat(int pixel, float amount) {
        float a = Math.max(0.0F, Math.min(1.0F, amount));
        int out = pixel & 0xFF000000;
        for (int shift = 0; shift < 24; shift += 8) {
            int c = (pixel >> shift) & 255;
            out |= Math.round(c * (1.0F - a)) << shift;
        }
        return out;
    }
}
