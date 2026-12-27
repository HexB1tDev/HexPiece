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
package com.hexhaki.piece.fist;

/**
 * Where the two stand all through a meeting of fists (pure, tested): one level line through both, its middle ({@code mx}, {@code mz}), its
 * way ({@code ux}, {@code uz}, unit) from A to B, and the height of the feet along it ({@code heights}, evenly from A's furthest place back
 * to B's). The server lays it (server/FistClash) and sends it once; every client places both bodies by it and the shared clock, so they run
 * at each other the same on every screen.
 *
 * @param fromA how far out of the middle A stood as it began, {@code backA} after the leap back, {@code restA} with the fists together; B's alike
 * @param run   how long they run (ticks)
 */
public record MeetPath(double mx, double mz, double ux, double uz, double fromA, double backA, double restA, double fromB, double backB, double restB,
                       int run, float[] heights) {
    /** How many heights are kept along the line. */
    public static final int HEIGHTS = 17;

    /** The ticks from the start to the fists' touch. */
    public int meets() {
        return MeetRules.GATHER + this.run;
    }

    /** How far along the line a side's feet are (blocks from the middle, toward B), {@code age} ticks in, the bar at {@code v}. */
    public double along(boolean a, double age, double v) {
        double given = age < this.meets() ? 0.0 : MeetRules.given(v);
        return a ? given - MeetRules.out(age, this.fromA, this.backA, this.run, this.restA) : given + MeetRules.out(age, this.fromB, this.backB, this.run, this.restB);
    }

    /** The place of the {@code k}th height along the line (blocks from the middle, toward B). */
    public static double place(int k, double backA, double backB) {
        return -backA + (backA + backB) * k / (HEIGHTS - 1);
    }

    /** The height of the feet {@code along} the line. */
    public double height(double along) {
        double whole = this.backA + this.backB;
        double u = whole < 1.0E-6 ? 0.0 : Math.max(0.0, Math.min(1.0, (along + this.backA) / whole)) * (this.heights.length - 1);
        int k = Math.min(this.heights.length - 2, (int) u);
        double f = u - k;
        return this.heights[k] + (this.heights[k + 1] - this.heights[k]) * f;
    }

    /** A side's feet {@code age} ticks in, into {@code out} (x, y, z). */
    public void feet(boolean a, double age, double v, double[] out) {
        double along = this.along(a, age, v);
        out[0] = this.mx + this.ux * along;
        out[1] = this.height(along) + (a ? MeetRules.leap(age, this.backA - this.fromA) : MeetRules.leap(age, this.backB - this.fromB));
        out[2] = this.mz + this.uz * along;
    }

    /** Which way a side faces (degrees, the game's yaw). */
    public float yaw(boolean a) {
        double s = a ? 1.0 : -1.0;
        return (float) Math.toDegrees(Math.atan2(-this.ux * s, this.uz * s));
    }
}
