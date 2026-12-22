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
package com.hexhaki.piece.gear;

/** Gum-Gum Gigante's numbers (pure: server/GiantRules, client/gear/NikaKeys; tested in {@code GearFiveTests}). */
public final class NikaGiant {
    /** The giant's size (the original's GearBodyDeformer and GiantGrab.scale). */
    public static final double SIZE = 4.0;
    /** How much of its user's pace the weight takes. */
    public static final double SLOW = 0.55;
    /** How far its fist reaches from its own eye, and how wide the fist is (its half, blocks). */
    public static final double REACH = 13.0;
    public static final double FIST = 1.6;
    /** Ticks between two of its blows at least. */
    public static final int EVERY = 5;
    /** What a body beside the one struck takes of the same fist, before a giant's strength (2.2 times). */
    public static final float BESIDE = 4.0F;
    /** How hard it throws what it strikes (blocks a tick), and the size of the burst where it lands. */
    public static final double THROW = 1.35;
    public static final double BANG = 2.4;

    private NikaGiant() {
    }

    /**
     * How far along the look (from the eye, blocks) the fist meets a body of this width and height with its feet at (bx, by, bz), or -1
     * when it passes it by: the body's own box grown by the fist.
     */
    public static double along(double ex, double ey, double ez, double lx, double ly, double lz, double bx, double by, double bz, double wide, double high) {
        double from = 0.0;
        double to = REACH;
        double half = wide * 0.5 + FIST;
        double[] eye = {ex, ey, ez};
        double[] look = {lx, ly, lz};
        double[] low = {bx - half, by - FIST, bz - half};
        double[] top = {bx + half, by + high + FIST, bz + half};
        for (int k = 0; k < 3; k++) {
            if (Math.abs(look[k]) < 1.0E-9) {
                if (eye[k] < low[k] || eye[k] > top[k]) {
                    return -1.0;
                }
                continue;
            }
            double a = (low[k] - eye[k]) / look[k];
            double b = (top[k] - eye[k]) / look[k];
            from = Math.max(from, Math.min(a, b));
            to = Math.min(to, Math.max(a, b));
        }
        return from <= to ? from : -1.0;
    }
}
