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
package com.hexhaki.piece.landing;

/**
 * A squad on the march (pure): its leader in front, the others behind in two files. Only the leader looks for the way; the others walk where
 * he has walked, each a set distance behind him along his own footsteps ({@link #place}), so a squad costs one search for a path however
 * many march in it, and goes round every corner as he did.
 */
public final class Column {
    /** Between two rows, and each file's distance from the middle (blocks). */
    public static final double ROW = 1.45;
    public static final double FILE = 0.62;
    /** The first row behind the leader (blocks). */
    public static final double FIRST = 1.7;
    /** A footstep is kept every so far (blocks), and so many of them. */
    static final double STEP = 0.5;
    static final int KEPT = 64;
    /** The leader's pace (blocks a tick, about), and what each step out of place adds to or takes from a follower's. */
    public static final double PACE = 0.13;
    static final double CATCH_UP = 0.45;

    private final double[][] steps = new double[KEPT][3];
    private int count;
    private int last = -1;

    /** The leader is at (x, y, z). */
    public void led(double x, double y, double z) {
        if (this.count > 0) {
            double[] p = this.steps[this.last];
            if (Math.hypot(x - p[0], z - p[2]) < STEP) {
                return;
            }
            if (Math.hypot(x - p[0], z - p[2]) > 6.0) {
                this.count = 0; // set down somewhere else: his old steps lead nowhere
            }
        }
        this.last = (this.last + 1) % KEPT;
        this.steps[this.last][0] = x;
        this.steps[this.last][1] = y;
        this.steps[this.last][2] = z;
        this.count = Math.min(KEPT, this.count + 1);
    }

    public boolean started() {
        return this.count > 0;
    }

    /** How far behind the leader the {@code i}th of the others marches (0 the first), and on which side: -1 left, 1 right. */
    public static double behind(int i) {
        return FIRST + (i / 2) * ROW;
    }

    public static int file(int i) {
        return i % 2 == 0 ? -1 : 1;
    }

    /**
     * Where the {@code i}th of the others belongs now, the leader at (x, y, z): into {@code out} x, y, z and the way he faces (dx, dz).
     * Past the leader's oldest footstep his place is on the straight line back from it.
     */
    public void place(int i, double x, double y, double z, double[] out) {
        double left = behind(i);
        double ax = x;
        double ay = y;
        double az = z;
        double dx = 0.0;
        double dz = 1.0;
        for (int k = 0; k < this.count; k++) {
            double[] b = this.steps[Math.floorMod(this.last - k, KEPT)];
            double l = Math.hypot(ax - b[0], az - b[2]);
            if (l < 1e-6) {
                continue;
            }
            dx = (ax - b[0]) / l;
            dz = (az - b[2]) / l;
            if (left <= l) {
                double t = left / l;
                this.beside(ax + (b[0] - ax) * t, ay + (b[1] - ay) * t, az + (b[2] - az) * t, dx, dz, i, out);
                return;
            }
            left -= l;
            ax = b[0];
            ay = b[1];
            az = b[2];
        }
        this.beside(ax - dx * left, ay, az - dz * left, dx, dz, i, out);
    }

    private void beside(double x, double y, double z, double dx, double dz, int i, double[] out) {
        // (his left as he marches along (dx, dz): Minecraft's axes, x east and z south)
        double lx = dz;
        double lz = -dx;
        int file = -file(i);
        out[0] = x + lx * FILE * file;
        out[1] = y;
        out[2] = z + lz * FILE * file;
        out[3] = dx;
        out[4] = dz;
    }

    /** A follower's pace as a share of the leader's, {@code off} blocks short of his place (negative: past it). */
    public static double pace(double off) {
        return Math.max(0.0, Math.min(1.9, 1.0 + off * CATCH_UP));
    }

    /** The phase of everybody's step at {@code time} (ticks), as the game counts a walk at {@link #PACE}: one step for all of them. */
    public static float stride(double time) {
        return (float) (time * PACE * 4.0 % (Math.PI * 2.0 / 0.6662 * 64.0));
    }
}
