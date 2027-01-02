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
package com.hexhaki.piece.yami;

import java.util.ArrayList;
import java.util.List;

/**
 * What a quake does to the ground: it breaks into pieces of uneven shape, each a few blocks across, which sink and tip against each other over a
 * trench that deepens away from the feet, rolls in swells, gapes between some of them, and is heaved up round its edge. {@link #at} says how far
 * every column of the real ground moves (server/GroundBend moves it); {@link #pieces} says which of the same pieces are thrown up first, turning
 * over whole and slamming down where they broke out, and which single blocks fly off the blow (client/yami/TremorGround draws both out of the
 * world's own blocks). Nothing of it is a spike, and all of it is ground that was there. Pure: no game class.
 */
public final class TremorBend {
    /** How wide a piece of the broken ground is, about. */
    public static final double CELL = 4.6;
    /** The most columns thrown up by one blow, and the most blocks drawn in a frame. */
    public static final int MOST = 300;
    public static final int DRAWN = 680;
    /** How near the feet of whoever strikes the ground stays as it is. */
    public static final double NEAR = 1.7;
    /** The deepest and the highest a column goes. */
    public static final int SINKS = 9;
    public static final int LIFTS = 4;
    /** How fast what is thrown up falls (blocks a tick, every tick). */
    private static final double FALL = 0.09;
    /** From how deep a blow on the ground is thrown up a second time as it settles. */
    private static final double TWICE = 5.0;
    private static final double TURN = Math.PI * 2.0;

    private TremorBend() {
    }

    /**
     * One blow: along the flat ({@code dx}, {@code dz}), {@code reach} far, {@code spread} radians to either side (from 3 on all round), {@code deep}
     * at its deepest, its front {@code speed} blocks a tick fast.
     */
    public record Blow(double dx, double dz, double reach, double spread, double deep, double speed, int seed) {
        public Blow {
            double l = Math.sqrt(dx * dx + dz * dz);
            dx = l < 1.0E-6 ? 0.0 : dx / l;
            dz = l < 1.0E-6 ? 1.0 : dz / l;
        }

        boolean round() {
            return this.spread >= 3.0;
        }

        /** How near its own place the ground stays as it is: under the feet of whoever strikes, and not at all under what falls out of the sky. */
        double near() {
            return this.round() && this.deep > 3.0 ? 0.0 : NEAR;
        }
    }

    /**
     * Something thrown up: its columns (x, z after x, z), the middle of them, thrown {@code amp} high from {@code delay} ticks on, turned over
     * about the flat axis ({@code ax}, {@code az}) by {@code tilt} radians at its highest, and off its place by ({@code outX}, {@code outZ}) a
     * tick: a single block alone goes anywhere and keeps turning.
     */
    public record Piece(int[] columns, double x, double z, double amp, double ax, double az, double tilt, double outX, double outZ, double delay) {
        public boolean single() {
            return this.outX != 0.0 || this.outZ != 0.0;
        }

        /** How long it is in the air. */
        public double flight() {
            return 2.0 * Math.sqrt(2.0 * this.amp / FALL);
        }

        /** How long it bounces once it is down. */
        double bounce() {
            return this.single() ? 0.0 : 0.34 * this.flight();
        }

        public boolean there(double t) {
            return t > this.delay && t < this.delay + this.flight() + this.bounce();
        }

        /** How far through the air it is at {@code t}, 0 to 1. */
        public double flown(double t) {
            return Math.max(0.0, Math.min(1.0, (t - this.delay) / this.flight()));
        }

        /** How high over its place it is {@code t} ticks after the blow. */
        public double lift(double t) {
            double u = this.flown(t);
            if (u < 1.0) {
                return 4.0 * this.amp * u * (1.0 - u);
            }
            double v = (t - this.delay - this.flight()) / Math.max(1.0E-6, this.bounce());
            return v >= 1.0 ? 0.0 : 0.46 * this.amp * v * (1.0 - v);
        }

        /** How far it is turned over. */
        public double tip(double t) {
            double u = this.flown(t);
            if (this.single()) {
                return this.tilt * (t - this.delay);
            }
            if (u < 1.0) {
                return this.tilt * Math.sin(Math.PI * Math.pow(u, 0.85));
            }
            double v = (t - this.delay - this.flight()) / Math.max(1.0E-6, this.bounce());
            return v >= 1.0 ? 0.0 : -0.16 * this.tilt * Math.sin(Math.PI * v);
        }
    }

    // ------------------------------------------------------------------------------------------------------ the pieces' shapes

    private static double rand(int seed, long i, long j, int k) {
        long h = seed * 0x9E3779B97F4A7C15L ^ i * 0xC2B2AE3D27D4EB4FL ^ j * 0x165667B19E3779F9L ^ k * 0x27D4EB2F165667C5L;
        h = (h ^ h >>> 30) * 0xBF58476D1CE4E5B9L;
        h = (h ^ h >>> 27) * 0x94D049BB133111EBL;
        return ((h ^ h >>> 31) >>> 11) * 0x1.0p-53;
    }

    private static double middleX(int seed, long i, long j) {
        return (i + 0.5 + 0.84 * (rand(seed, i, j, 1) - 0.5)) * CELL;
    }

    private static double middleZ(int seed, long i, long j) {
        return (j + 0.5 + 0.84 * (rand(seed, i, j, 2) - 0.5)) * CELL;
    }

    /** Which piece ({@code x}, {@code z}) belongs to, how far off its middle that is, and how much nearer to it than to the next one: i, j, off, gap, the next one's i, j. */
    private static double[] piece(int seed, double x, double z) {
        long ci = (long) Math.floor(x / CELL);
        long cj = (long) Math.floor(z / CELL);
        double[] out = {0, 0, 1.0E9, 1.0E9, 0, 0};
        for (long i = ci - 1; i <= ci + 1; i++) {
            for (long j = cj - 1; j <= cj + 1; j++) {
                double d = Math.hypot(middleX(seed, i, j) - x, middleZ(seed, i, j) - z);
                if (d < out[2]) {
                    out[3] = out[2];
                    out[4] = out[0];
                    out[5] = out[1];
                    out[0] = i;
                    out[1] = j;
                    out[2] = d;
                } else if (d < out[3]) {
                    out[3] = d;
                    out[4] = i;
                    out[5] = j;
                }
            }
        }
        out[3] -= out[2];
        return out;
    }

    /** Whether the piece whose middle is ({@code x}, {@code z}) off the blow breaks: whole pieces do, so its edge is as ragged as they are. */
    private static boolean breaks(Blow b, double x, double z, double own) {
        double d = Math.hypot(x, z);
        if (d > b.reach * (0.84 + 0.16 * own)) {
            return false;
        }
        double along = x * b.dx + z * b.dz;
        return b.round() || along > 0.0 && Math.atan2(Math.abs(x * b.dz - z * b.dx), along) <= b.spread + 1.1 / Math.max(1.5, d);
    }

    private static double smooth(double from, double to, double v) {
        double t = Math.max(0.0, Math.min(1.0, (v - from) / (to - from)));
        return t * t * (3.0 - 2.0 * t);
    }

    /** How many blocks the column of ground at block ({@code x}, {@code z}) goes up (or, under 0, down) under {@code b} struck at ({@code ox}, {@code oz}). */
    public static int at(Blow b, double ox, double oz, int x, int z) {
        double px = x + 0.5 - ox;
        double pz = z + 0.5 - oz;
        double d = Math.hypot(px, pz);
        double along = px * b.dx + pz * b.dz;
        if (d > b.reach + 6.0 || d < b.near() || !b.round() && along < -1.0) {
            return 0;
        }
        double[] p = piece(b.seed, x + 0.5, z + 0.5);
        long i = (long) p[0];
        long j = (long) p[1];
        double mx = middleX(b.seed, i, j);
        double mz = middleZ(b.seed, i, j);
        double own = rand(b.seed, i, j, 3);
        double angle = b.round() ? 0.0 : Math.atan2(Math.abs(px * b.dz - pz * b.dx), along);
        double by = b.near() == 0.0 ? 1.0 : smooth(NEAR, NEAR + 2.5, d);
        double h;
        if (breaks(b, mx - ox, mz - oz, own)) {
            double q = b.round() ? 0.0 : Math.min(1.0, angle / b.spread);
            double run = b.round() ? Math.pow(Math.max(0.0, 1.0 - Math.pow(d / (b.reach * 1.04), 2.0)), 0.7)
                : smooth(NEAR - 1.0, 0.30 * b.reach, d) * (1.0 - 0.72 * smooth(0.55 * b.reach, b.reach, d)) * (1.0 - 0.6 * q * q);
            h = -b.deep * run;
            double rough = b.near() == 0.0 ? smooth(4.6, 9.0, d) : 1.0; // (what falls out of the sky beats the middle of it flat)
            h += rough * 0.30 * b.deep * Math.sin(TURN * (d / 7.5 + rand(b.seed, 0, 0, 9))) * Math.min(1.0, 0.35 + run); // it rolls
            double uneven = rough * Math.min(1.0, b.deep / 3.0);
            h += rough * (own - 0.5) * Math.min(4.0, 0.5 + 0.75 * b.deep); // one higher than the next
            h += uneven * 0.8 * ((rand(b.seed, i, j, 4) - 0.5) * (x + 0.5 - mx) + (rand(b.seed, i, j, 5) - 0.5) * (z + 0.5 - mz)); // and each of them tipped
            long other = (long) p[4] * 31L + (long) p[5];
            if (p[3] < 0.8 && rand(b.seed, i * 31L + j + other, 7, 6) > 0.42) { // gaping where it parted from the next
                h -= rough * (0.8 + 0.35 * b.deep);
            }
        } else {
            double off = b.round() ? d - 0.92 * b.reach : angle < b.spread ? d - 0.9 * b.reach : Math.max(d * Math.sin(Math.min(Math.PI / 2.0, angle - b.spread)), d - b.reach);
            if (off > 5.0) {
                return 0;
            }
            h = (0.35 + 0.42 * b.deep) * (0.55 + 0.75 * own) * Math.exp(-Math.pow((off - 0.8) / 2.1, 2.0)) * (b.round() ? 1.0 : smooth(NEAR, 0.3 * b.reach, d));
        }
        return (int) Math.max(-SINKS, Math.min(LIFTS, Math.round(h * by)));
    }

    // ------------------------------------------------------------------------------------------------------ what is thrown up

    /** What {@code b} throws up, struck at ({@code ox}, {@code oz}): the nearest first. */
    public static List<Piece> pieces(Blow b, double ox, double oz) {
        List<long[]> cells = new ArrayList<>();
        int r = (int) Math.ceil(b.reach / CELL) + 1;
        long ci = (long) Math.floor(ox / CELL);
        long cj = (long) Math.floor(oz / CELL);
        for (long i = ci - r; i <= ci + r; i++) {
            for (long j = cj - r; j <= cj + r; j++) {
                double x = middleX(b.seed, i, j) - ox;
                double z = middleZ(b.seed, i, j) - oz;
                if (breaks(b, x, z, rand(b.seed, i, j, 3)) && (b.near() == 0.0 || Math.hypot(x, z) > NEAR + 1.0)) {
                    cells.add(new long[] {i, j});
                }
            }
        }
        cells.sort((p, q) -> Double.compare(rand(b.seed, p[0], p[1], 10), rand(b.seed, q[0], q[1], 10)));
        List<Piece> out = new ArrayList<>();
        int columns = 0;
        for (long[] c : cells) {
            if (columns >= MOST) {
                break;
            }
            Piece piece = thrown(b, ox, oz, c[0], c[1]);
            if (piece != null) {
                columns += piece.columns.length / 2;
                out.add(piece);
                if (b.deep >= TWICE && rand(b.seed, c[0], c[1], 11) < 0.55) { // it has hardly come down when the ground heaves again
                    out.add(new Piece(piece.columns, piece.x, piece.z, 0.45 * piece.amp, piece.az, -piece.ax, 0.7 * piece.tilt, 0.0, 0.0,
                        piece.delay + piece.flight() + 1.0 + 5.0 * rand(b.seed, c[0], c[1], 12)));
                }
            }
        }
        int singles = (int) Math.round(5.0 + 6.0 * b.deep);
        for (int k = 0; k < singles; k++) {
            double a = (b.round() ? Math.PI : b.spread) * (2.0 * rand(b.seed, k, 1, 20) - 1.0);
            double d = NEAR + (b.reach * 0.9 - NEAR) * Math.sqrt(rand(b.seed, k, 2, 20));
            double wx = b.dx * Math.cos(a) - b.dz * Math.sin(a);
            double wz = b.dz * Math.cos(a) + b.dx * Math.sin(a);
            double go = 0.06 + 0.20 * rand(b.seed, k, 3, 20);
            double turn = TURN * rand(b.seed, k, 4, 20);
            int x = (int) Math.floor(ox + wx * d);
            int z = (int) Math.floor(oz + wz * d);
            out.add(new Piece(new int[] {x, z}, x + 0.5, z + 0.5, (1.0 + 1.35 * b.deep) * (0.45 + 0.55 * rand(b.seed, k, 5, 20)), Math.cos(turn), Math.sin(turn),
                0.12 + 0.26 * rand(b.seed, k, 6, 20), wx * go, wz * go, d / b.speed + rand(b.seed, k, 7, 20)));
        }
        out.sort((p, q) -> Double.compare(p.delay, q.delay));
        return out;
    }

    private static Piece thrown(Blow b, double ox, double oz, long i, long j) {
        double mx = middleX(b.seed, i, j);
        double mz = middleZ(b.seed, i, j);
        int wide = (int) Math.ceil(CELL);
        int[] found = new int[(2 * wide + 1) * (2 * wide + 1) * 2];
        int n = 0;
        double sumX = 0.0;
        double sumZ = 0.0;
        for (int x = (int) Math.floor(mx) - wide; x <= (int) Math.floor(mx) + wide; x++) {
            for (int z = (int) Math.floor(mz) - wide; z <= (int) Math.floor(mz) + wide; z++) {
                double[] p = piece(b.seed, x + 0.5, z + 0.5);
                if ((long) p[0] == i && (long) p[1] == j && p[3] > 0.35 && Math.hypot(x + 0.5 - ox, z + 0.5 - oz) >= b.near()) {
                    found[n++] = x;
                    found[n++] = z;
                    sumX += x + 0.5;
                    sumZ += z + 0.5;
                }
            }
        }
        if (n < 8) {
            return null;
        }
        double x = sumX * 2.0 / n;
        double z = sumZ * 2.0 / n;
        double d = Math.max(0.5, Math.hypot(x - ox, z - oz));
        double amp = (0.5 + 1.1 * b.deep) * (0.40 + 0.60 * rand(b.seed, i, j, 7)) * (1.0 - 0.35 * d / b.reach)
            * (b.round() ? 1.0 : 0.30 + 0.70 * smooth(2.0, 3.0 + 1.4 * b.deep, d)); // (low where they would stand between the blow and whoever struck it)
        double turn = Math.atan2(z - oz, x - ox) + Math.PI / 2.0 + 1.5 * (rand(b.seed, i, j, 8) - 0.5); // over, the way of the blow, more or less
        double tilt = Math.toRadians(16.0 + Math.min(74.0, 13.0 * b.deep) * (0.35 + 0.65 * rand(b.seed, i, j, 9)));
        return new Piece(java.util.Arrays.copyOf(found, n), x, z, amp, -Math.cos(turn), -Math.sin(turn), tilt, 0.0, 0.0, d / b.speed);
    }

    /** Where dust goes up off {@code pieces} of {@code b}, and how: x, z, on which tick, how far out it drives, how tall: at the feet first, then along the way. */
    public static List<double[]> dusts(Blow b, List<Piece> pieces) {
        List<double[]> out = new ArrayList<>();
        int most = b.deep < 1.1 ? 0 : b.deep > 4.0 ? 7 : 3;
        double last = -9.0;
        for (Piece p : pieces) {
            if (out.size() < most && !p.single() && p.delay - last > 1.2) {
                last = p.delay;
                out.add(new double[] {p.x, p.z, p.delay + 0.5, 2.2 + 0.9 * b.deep, 1.0 + 0.5 * b.deep});
            }
        }
        return out;
    }

    /** How long it is until the last of {@code pieces} lies still. */
    public static double life(List<Piece> pieces) {
        double last = 0.0;
        for (Piece p : pieces) {
            last = Math.max(last, p.delay + p.flight() + p.bounce());
        }
        return last;
    }
}
