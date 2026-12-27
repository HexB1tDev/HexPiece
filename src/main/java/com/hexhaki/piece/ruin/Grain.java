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

/** The grain of old stone (pure): soft noise from a seed, the same wherever and in whatever order it is asked. */
public final class Grain {
    private Grain() {
    }

    public static long mix(long seed, long a, long b, long c) {
        long h = seed ^ 0x9E3779B97F4A7C15L;
        h = (h ^ a * 0xC2B2AE3D27D4EB4FL) * 0x165667B19E3779F9L;
        h = (h ^ b * 0x27D4EB2F165667C5L ^ h >>> 29) * 0x85EBCA77C2B2AE63L;
        h = (h ^ c * 0x9E3779B185EBCA87L ^ h >>> 31) * 0xBF58476D1CE4E5B9L;
        return h ^ h >>> 30;
    }

    /** 0 to 1, by a whole place. */
    public static double at(long seed, long a, long b, long c) {
        return (mix(seed, a, b, c) >>> 11) * 0x1.0p-53;
    }

    /** Soft noise, -1 to 1, of about one block's grain; ask it at x / size for a coarser one. */
    public static double soft(long seed, double x, double y, double z) {
        long xi = (long) Math.floor(x);
        long yi = (long) Math.floor(y);
        long zi = (long) Math.floor(z);
        double fx = ease(x - xi);
        double fy = ease(y - yi);
        double fz = ease(z - zi);
        double a = lerp(fx, at(seed, xi, yi, zi), at(seed, xi + 1, yi, zi));
        double b = lerp(fx, at(seed, xi, yi + 1, zi), at(seed, xi + 1, yi + 1, zi));
        double c = lerp(fx, at(seed, xi, yi, zi + 1), at(seed, xi + 1, yi, zi + 1));
        double d = lerp(fx, at(seed, xi, yi + 1, zi + 1), at(seed, xi + 1, yi + 1, zi + 1));
        return lerp(fz, lerp(fy, a, b), lerp(fy, c, d)) * 2.0 - 1.0;
    }

    private static double ease(double t) {
        return t * t * (3.0 - 2.0 * t);
    }

    private static double lerp(double t, double a, double b) {
        return a + (b - a) * t;
    }
}
