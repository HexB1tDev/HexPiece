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
package com.hexhaki.piece.soru;

import com.hexhaki.piece.dragon.FireMesh;
import com.hexhaki.piece.dragon.UoFire;

/**
 * Maser Cannon's look, pure (client/soru/MaserFx and tools/preview/SoulShots draw the same quads; coordinates relative to the eye). Prometheus's fire,
 * chunky torn puffs out of his mouth, and Zeus's lightning, jagged and deep purple out of his, strike Napoleon's blade from both sides and run along it
 * to the front of its curve, where it gathers; one breath draws it all in to a point; then the beam: a white needle, and when it swells a white-hot
 * core in gold and violet, the fire and the black of the thundercloud torn out along its skin in puffs, lightning leaping along it, rings of shock
 * racing out; where it strikes, fire and cloud thrown back out of it over and over.
 */
public final class MaserMesh {
    public static final int CORE = 0xFFFFFF;
    public static final int HEART = 0xF6EAFF;
    public static final int VIOLET = 0xC98BFF;
    public static final int GOLD = 0xFFC24A;
    /** Zeus's thundercloud, cut in bands as the fire is: near black, deep purple, his lightning's light. */
    public static final int[] CLOUD = {0x0E0716, 0x170B26, 0x22103A, 0x321452, 0x4A1A7C, 0x6A12D8, 0x9B3BFF, 0xE3C8FF};
    /** Steps along the beam's length for its tubes (blocks out of the blade). */
    static final double[] CUT = {0.0, 0.7, 1.5, 2.6, 4.0, 6.0, 8.5, 11.5, 16.0, 23.0, 33.0, 46.0, 64.0, 88.0, 118.0, 155.0, 205.0};

    private MaserMesh() {
    }

    public static double clamp(double x) {
        return Math.max(0.0, Math.min(1.0, x));
    }

    // ------------------------------------------------------------------------------------------------------ what the two blast him with

    /** Where on the blade what {@code prometheus} (else Zeus) blasts strikes {@code age} ticks into the move (MaserRules.along's u): sweeping along it. */
    public static double struck(boolean prometheus, double age) {
        return 0.58 + 0.22 * Math.sin(age * 0.21 + (prometheus ? 0.0 : 2.4));
    }

    /** Prometheus's fire out of his mouth ({@code mx}, {@code my}, {@code mz}) into the blade at ({@code bx}, {@code by}, {@code bz}). */
    public static void blaze(FireMesh.Sink sink, double mx, double my, double mz, double bx, double by, double bz, double strength, double age, int seed) {
        double st = clamp(strength);
        if (st <= 0.02) {
            return;
        }
        double dx = bx - mx;
        double dy = by - my;
        double dz = bz - mz;
        double far = Math.max(1.0E-3, Math.sqrt(dx * dx + dy * dy + dz * dz));
        double ux = dx / far;
        double uy = dy / far;
        double uz = dz / far;
        double[] bb = new double[6];
        FireMesh.basis(ux, uy, uz, bb);
        double q = Math.max(0.4, FireMesh.quality);
        UoFire.glow(sink, mx + dx * 0.5, my + dy * 0.5, mz + dz * 0.5, 1.5, 0xFF8A20, 0.2 * st);
        FireMesh.tube(sink, mx, my, mz, bx, by, bz, 0.07 * st, 0.17 * st, 0xFFFBE8, 0xFFE9A0, 0xFFC040, 0.4, 0.95 * st, 0.3, age * 3.0, seed + 3);
        // the blast: puffs torn out of his mouth, swelling on their way
        int n = Math.max(8, (int) Math.round(15 * q));
        for (int j = 0; j < n; j++) {
            double u = (j + FireMesh.rand(seed, j) * 0.6 + age * 2.6) / n % 1.0;
            int s = seed * 31 + j;
            double a = FireMesh.rand(s, 1) * Math.PI * 2.0;
            double wide = 0.2 * u * FireMesh.rand(s, 2);
            double px = mx + dx * u + (bb[0] * Math.cos(a) + bb[3] * Math.sin(a)) * wide;
            double py = my + dy * u + (bb[1] * Math.cos(a) + bb[4] * Math.sin(a)) * wide;
            double pz = mz + dz * u + (bb[2] * Math.cos(a) + bb[5] * Math.sin(a)) * wide;
            FireMesh.puff(sink, px, py, pz, (0.1 + 0.2 * u) * (0.8 + 0.5 * FireMesh.rand(s, 3)) * st, ux, uy, uz, 1.1, 0.5, 1.0 - 0.42 * u, 0.68, u > 0.55, st,
                age * 2.0 + j, s);
        }
        // splashing off the steel
        int splash = Math.max(3, (int) Math.round(7 * q));
        for (int j = 0; j < splash; j++) {
            double t = (age * 0.16 + j / (double) splash) % 1.0;
            int s = seed * 57 + j + 11 * (int) (age * 0.16 + j / (double) splash);
            double a = FireMesh.rand(s, 1) * Math.PI * 2.0;
            double ox = (bb[0] * Math.cos(a) + bb[3] * Math.sin(a)) * 0.9 - ux * 0.5;
            double oy = (bb[1] * Math.cos(a) + bb[4] * Math.sin(a)) * 0.9 - uy * 0.5 + 0.35;
            double oz = (bb[2] * Math.cos(a) + bb[5] * Math.sin(a)) * 0.9 - uz * 0.5;
            double out = 0.1 + 0.75 * t;
            FireMesh.puff(sink, bx + ox * out, by + oy * out, bz + oz * out, 0.2 * (1.0 - t * t) * st, ox, oy, oz, 1.0, 0.5, 0.95 - 0.6 * t, 0.68, t > 0.4, st,
                age * 2.0 + j, s);
        }
    }

    /** Zeus's lightning out of his mouth ({@code mx}, {@code my}, {@code mz}) into the blade at ({@code bx}, {@code by}, {@code bz}). */
    public static void thunder(FireMesh.Sink sink, double mx, double my, double mz, double bx, double by, double bz, double strength, double age, int seed) {
        double st = clamp(strength);
        if (st <= 0.02) {
            return;
        }
        UoFire.glow(sink, (mx + bx) * 0.5, (my + by) * 0.5, (mz + bz) * 0.5, 1.5, SoruArt.STORM_CORE, 0.2 * st);
        for (int k = 0; k < 4; k++) {
            // each its own bolt for two ticks, then another
            int beat = (int) ((age + k * 0.5) / 2.0);
            int s = seed * 41 + k * 1009 + beat * 7919;
            double spread = k == 0 ? 0.0 : 0.34;
            bolt(sink, mx, my, mz, bx + spread * (FireMesh.rand(s, 1) - 0.5) * 2.0, by + spread * (FireMesh.rand(s, 2) - 0.5) * 2.0,
                bz + spread * (FireMesh.rand(s, 3) - 0.5) * 2.0, (k == 0 ? 0.075 : 0.04) * st, 0.34, st, s);
        }
        SoulMotes.arcs(sink, bx, by, bz, 0.5, 5, age, st, seed + 9);
        UoFire.glow(sink, bx, by, bz, 0.7, SoruArt.STORM_CORE, 0.35 * st);
        FireMesh.shell(sink, bx, by, bz, 0.13 * st * (1.0 + 0.3 * Math.sin(age * 2.7)), HEART, 0.9 * st, 0.0);
    }

    /** One jagged bolt from a to b, {@code thick} at its middle, straying up to {@code stray} of a run off its line: white-violet in deep purple. */
    static void bolt(FireMesh.Sink sink, double ax, double ay, double az, double bx, double by, double bz, double thick, double stray, double alpha, int seed) {
        double dx = bx - ax;
        double dy = by - ay;
        double dz = bz - az;
        double far = Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (far < 0.05) {
            return;
        }
        double[] bb = new double[6];
        FireMesh.basis(dx / far, dy / far, dz / far, bb);
        int runs = Math.max(3, Math.min(12, (int) Math.round(far / 0.42)));
        double step = far / runs;
        double px = ax;
        double py = ay;
        double pz = az;
        double r0 = thick * 0.6;
        for (int i = 1; i <= runs; i++) {
            double u = i / (double) runs;
            double a = FireMesh.rand(seed, i * 3) * Math.PI * 2.0;
            double off = i == runs ? 0.0 : stray * step * (0.5 + FireMesh.rand(seed, i * 3 + 1)) * (i % 2 == 0 ? 1.0 : -1.0);
            double nx = ax + dx * u + (bb[0] * Math.cos(a) + bb[3] * Math.sin(a)) * off;
            double ny = ay + dy * u + (bb[1] * Math.cos(a) + bb[4] * Math.sin(a)) * off;
            double nz = az + dz * u + (bb[2] * Math.cos(a) + bb[5] * Math.sin(a)) * off;
            double r1 = thick * (0.55 + 0.45 * Math.sin(Math.PI * u));
            FireMesh.tube(sink, px, py, pz, nx, ny, nz, r0 * 2.3, r1 * 2.3, SoruArt.STORM, SoruArt.STORM, 0x2A0650, 0.5, 0.5 * alpha, 0.0, 0.0, seed);
            FireMesh.tube(sink, px, py, pz, nx, ny, nz, r0, r1, HEART, HEART, VIOLET, 0.35, alpha, 0.0, 0.0, seed);
            px = nx;
            py = ny;
            pz = nz;
            r0 = r1;
        }
    }

    // ------------------------------------------------------------------------------------------------------ the blade filling

    /**
     * The power in Napoleon's blade, from its foot {@code hilt} to the front of its curve {@code front} ({@code charge} 0 to 1, {@code breath} 0 to 1: all
     * of it drawn in to a point before the let-go): fire and lightning running along the steel to the front, where the heart gathers.
     */
    public static void charge(FireMesh.Sink sink, double[] hilt, double[] front, double charge, double breath, double age, int seed) {
        double c = clamp(charge);
        if (c <= 0.01) {
            return;
        }
        double b = clamp(breath);
        double[] p = new double[3];
        double[] n = new double[3];
        // what has gone into the steel running along it to its front, gold and violet
        int runs = Math.max(6, (int) Math.round(20 * Math.max(0.4, FireMesh.quality)));
        for (int j = 0; j < runs; j++) {
            double u = (j / (double) runs + age * (0.05 + 0.05 * c)) % 1.0;
            MaserRules.along(hilt, front, u, p);
            MaserRules.along(hilt, front, Math.min(1.0, u + 0.06), n);
            double a = FireMesh.rand(seed, j) * Math.PI * 2.0 + age * 0.3;
            double off = 0.13 + 0.07 * Math.sin(age * 0.5 + j);
            FireMesh.streak(sink, p[0] + Math.cos(a) * off, p[1] + Math.sin(a) * off, p[2] + Math.cos(a) * off, n[0] - p[0], n[1] - p[1], n[2] - p[2],
                0.3 + 0.35 * c, 0.028 + 0.016 * c, j % 2 == 0 ? GOLD : VIOLET, c * (1.0 - 0.6 * b) * Math.sin(Math.PI * Math.min(1.0, u + 0.08)));
        }
        for (int j = 1; j < 5; j++) {
            MaserRules.along(hilt, front, j / 5.0, p);
            UoFire.glow(sink, p[0], p[1], p[2], 0.55 + 0.35 * c, j % 2 == 0 ? 0xFF8A20 : SoruArt.STORM_CORE, 0.2 * c * (1.0 - 0.5 * b));
        }
        double x = front[0];
        double y = front[1];
        double z = front[2];
        double beat = 1.0 + 0.14 * Math.sin(age * 2.3) * c;
        double heart = (0.06 + 0.34 * c) * beat * (1.0 - 0.72 * b);
        UoFire.glow(sink, x, y, z, (0.5 + 0.9 * c) * (1.0 - 0.4 * b), 0x9B3BFF, 0.2 * c);
        UoFire.glow(sink, x, y, z, (0.3 + 0.5 * c) * (1.0 - 0.3 * b), GOLD, 0.3 * c);
        FireMesh.shell(sink, x, y, z, heart * 1.5, VIOLET, 0.45 * c, 0.0);
        FireMesh.shell(sink, x, y, z, heart, HEART, 0.9 * c, 0.0);
        FireMesh.shell(sink, x, y, z, heart * 0.55, CORE, c, 0.0);
        SoulMotes.arcs(sink, x, y, z, 0.4 + 0.5 * c, 4, age, c, seed + 403);
        SoulMotes.drawn(sink, x, y, z, 2.2 + 3.2 * b, age * (1.0 + 1.5 * b), c * (0.5 + 0.5 * b), SoulMotes.VOLT, SoulMotes.GOLD, 16 + 44 * b, seed + 401);
        if (b > 0.0) {
            // the breath: rings of it closing in, and the gleam the moment before
            double dx = front[0] - hilt[0];
            double dy = front[1] - hilt[1];
            double dz = front[2] - hilt[2];
            double l = Math.max(1.0E-3, Math.sqrt(dx * dx + dy * dy + dz * dz));
            for (int k = 0; k < 3; k++) {
                double t = clamp(b * 1.5 - k * 0.25);
                FireMesh.ring(sink, x, y, z, dx / l, dy / l, dz / l, 0.15 + 2.9 * (1.0 - t), 0.2 * (1.0 - t) + 0.04, -0.2, k == 1 ? GOLD : VIOLET,
                    0.7 * Math.sin(Math.PI * Math.min(1.0, t)));
            }
            SoulMotes.glint(sink, x, y, z, 1.9 * Math.max(0.0, b - 0.45) / 0.55, age * 0.3, 0xFFFFFF, b);
        }
    }

    // ------------------------------------------------------------------------------------------------------ the beam

    /**
     * The beam off the front of Napoleon's blade ({@code x}, {@code y}, {@code z}) along ({@code ux}, {@code uy}, {@code uz}) (unit), its front
     * {@code front} blocks out, striking at {@code reach} (when the front gets there), {@code fired} ticks since it left (MaserRules.radius: the needle, its
     * swelling, the beam, its end), {@code fade} 0 to 1 over it all.
     */
    public static void beam(FireMesh.Sink sink, double x, double y, double z, double ux, double uy, double uz, double front, double reach,
                            double fired, double fade, int seed) {
        double st = clamp(fade) * MaserRules.strength(MaserRules.CHARGE + fired);
        if (st <= 0.01 || front <= 0.05) {
            return;
        }
        double q = Math.max(0.35, FireMesh.quality);
        double[] bb = new double[6];
        FireMesh.basis(ux, uy, uz, bb);
        double since = fired - MaserRules.NEEDLE;
        double open = clamp(MaserRules.swell(fired, 0.0));
        // its tubes: the needle's violet light or the beam's gold and violet, and the white core
        for (int i = 1; i < CUT.length && CUT[i - 1] < front; i++) {
            double d0 = CUT[i - 1];
            double d1 = Math.min(CUT[i], front);
            double w0 = MaserRules.radius(fired, d0);
            double w1 = MaserRules.radius(fired, d1);
            double s0 = clamp(MaserRules.swell(fired, d0));
            double ax = x + ux * d0;
            double ay = y + uy * d0;
            double az = z + uz * d0;
            double bx = x + ux * d1;
            double by = y + uy * d1;
            double bz = z + uz * d1;
            double k = 1.0 - (1.0 - MaserRules.CORE) * s0;
            if (s0 < 0.5) {
                FireMesh.tube(sink, ax, ay, az, bx, by, bz, w0 * 2.4, w1 * 2.4, SoruArt.STORM_CORE, SoruArt.STORM_CORE, SoruArt.STORM, 0.4, 0.16 * st, 0.0, fired, seed + 40 + i);
                FireMesh.tube(sink, ax, ay, az, bx, by, bz, w0, w1, CORE, CORE, CORE, 0.2, 1.0, 0.0, fired, seed + i);
                continue;
            }
            // a rim of light round it, only where it is seen edge on: the white of it is never dimmed by what is before it
            rim(sink, ax, ay, az, bx, by, bz, w0, w1, 0x7A2BE8, 0.85 * st, 0.08, d0, fired * 1.6, seed + 40);
            if (d0 < 40.0) {
                // (two more within it, where they can be told apart)
                rim(sink, ax, ay, az, bx, by, bz, w0 * 0.9, w1 * 0.9, 0xFF8A1E, 0.95 * st, 0.08, d0, fired * 2.0, seed + 20);
                rim(sink, ax, ay, az, bx, by, bz, w0 * 0.8, w1 * 0.8, 0xFFD048, st, 0.06, d0, fired * 2.0, seed + 60);
            } else {
                rim(sink, ax, ay, az, bx, by, bz, w0 * 0.86, w1 * 0.86, 0xFFA828, st, 0.08, d0, fired * 2.0, seed + 20);
            }
            FireMesh.tube(sink, ax, ay, az, bx, by, bz, w0 * k, w1 * k, CORE, CORE, 0xFFF3C4, 0.3, 1.0, 0.0, fired, seed);
        }
        // where it leaves the blade
        UoFire.glow(sink, x, y, z, 0.5 + 1.4 * open, 0xF0DCFF, 0.3 * st);
        SoulMotes.burst(sink, x, y, z, (0.8 + 1.4 * open) * st, fired % 6.0, 6.0, 0xFFFFFF, SoulMotes.VOLT, 10 + 14 * open, seed + 412 + (int) (fired / 6.0));
        if (since < 0.0) {
            // the needle: a gleam where it leaves, one thin ring, and lights torn along it
            SoulMotes.glint(sink, x, y, z, 1.5 * Math.max(0.0, 1.0 - fired / 5.0), fired * 0.3, 0xFFFFFF, 1.0);
            FireMesh.ring(sink, x, y, z, ux, uy, uz, 0.3 + 2.2 * clamp(fired / 6.0), 0.12, 0.1, 0xFFFFFF, 0.8 * Math.max(0.0, 1.0 - fired / 6.0));
            SoulMotes.along(sink, x, y, z, x + ux * Math.min(front, 60.0), y + uy * Math.min(front, 60.0), z + uz * Math.min(front, 60.0), 0.3, 0.05,
                SoulMotes.VOLT, SoulMotes.GOLD, 24, fired, st, seed + 411);
            return;
        }
        if (since < 9.0) {
            // it bursts open: a flash at the blade, rings of shock thrown out round it
            double t = since / 9.0;
            FireMesh.shell(sink, x + ux, y + uy, z + uz, 0.6 + 2.6 * Math.sqrt(t), 0xFFFFFF, 0.5 * (1.0 - t) * (1.0 - t), 0.7 * (1.0 - t));
            for (int k = 0; k < 3; k++) {
                double d = 0.5 + k * 2.4 + 5.0 * t;
                FireMesh.ring(sink, x + ux * d, y + uy * d, z + uz * d, ux, uy, uz, 0.8 + (5.6 - k) * Math.sqrt(t), 0.7 * (1.0 - t) + 0.08, 0.5, k == 1 ? GOLD : 0xFFFFFF,
                    0.9 * (1.0 - t));
            }
        }
        // the fire and the thundercloud torn out along its skin: nearest the blade the thickest, sparser and bigger far out; small where they pass between
        // the eye and its white heart, which is never hidden
        double off = x * ux + y * uy + z * uz;
        double vx = x - ux * off;
        double vy = y - uy * off;
        double vz = z - uz * off;
        double vl = Math.max(1.0E-6, Math.sqrt(vx * vx + vy * vy + vz * vz));
        int puffs = Math.max(18, (int) Math.round(80 * q));
        for (int j = 0; j < puffs; j++) {
            int s = seed * 17 + j * 3;
            // swept out along it faster and faster: thick at the blade, sparse far out
            double lane = (j / (double) puffs + fired * (0.035 + 0.02 * FireMesh.rand(s, 1))) % 1.0;
            double d = 0.8 + 110.0 * lane * lane * (0.35 + 0.65 * lane);
            if (d > front - 0.5) {
                continue;
            }
            double w = MaserRules.radius(fired, d);
            if (w < 0.25) {
                continue;
            }
            double a = FireMesh.rand(s, 3) * Math.PI * 2.0;
            double rad = w * (0.84 + 0.2 * FireMesh.rand(s, 4));
            double ox = bb[0] * Math.cos(a) + bb[3] * Math.sin(a);
            double oy = bb[1] * Math.cos(a) + bb[4] * Math.sin(a);
            double oz = bb[2] * Math.cos(a) + bb[5] * Math.sin(a);
            double face = clamp(-(ox * vx + oy * vy + oz * vz) / vl * 1.6);
            double size = (0.085 + 0.1 * FireMesh.rand(s, 5)) * (0.25 + w) * (1.0 + d / 45.0) * (1.0 - 0.72 * face * clamp(vl / w));
            boolean cloud = j % 4 == 0;
            if (cloud) {
                FireMesh.palette(CLOUD);
            }
            FireMesh.puff(sink, x + ux * d + ox * rad, y + uy * d + oy * rad, z + uz * d + oz * rad, size, ux + ox * 0.2, uy + oy * 0.2, uz + oz * 0.2, 2.8, 0.65,
                cloud ? 0.3 + 0.2 * FireMesh.rand(s, 6) : 0.86 - 0.42 * FireMesh.rand(s, 6), cloud ? 0.72 : 0.68, !cloud, st, fired * 2.4 + j, s);
            if (cloud) {
                FireMesh.palette(FireMesh.BAND);
            }
        }
        // lightning leaping along it
        int bolts = Math.max(4, (int) Math.round(8 * q));
        for (int k = 0; k < bolts; k++) {
            int s = seed * 61 + k * 997 + 7919 * (int) ((fired + k * 0.4) / 2.0);
            double d = 1.0 + Math.pow(FireMesh.rand(s, 1), 1.6) * Math.max(0.0, Math.min(front, 70.0) - 8.0);
            double run = 3.0 + 6.0 * FireMesh.rand(s, 2);
            if (d + run > front) {
                continue;
            }
            double a = FireMesh.rand(s, 3) * Math.PI * 2.0;
            double to = a + 1.6 * (FireMesh.rand(s, 4) - 0.5);
            double r0 = MaserRules.radius(fired, d) * 1.02;
            double r1 = MaserRules.radius(fired, d + run) * (1.05 + 0.4 * FireMesh.rand(s, 5));
            bolt(sink, x + ux * d + (bb[0] * Math.cos(a) + bb[3] * Math.sin(a)) * r0, y + uy * d + (bb[1] * Math.cos(a) + bb[4] * Math.sin(a)) * r0,
                z + uz * d + (bb[2] * Math.cos(a) + bb[5] * Math.sin(a)) * r0, x + ux * (d + run) + (bb[0] * Math.cos(to) + bb[3] * Math.sin(to)) * r1,
                y + uy * (d + run) + (bb[1] * Math.cos(to) + bb[4] * Math.sin(to)) * r1, z + uz * (d + run) + (bb[2] * Math.cos(to) + bb[5] * Math.sin(to)) * r1,
                0.028 + 0.016 * Math.min(4.0, r0), 0.6, st, s);
        }
        SoulMotes.along(sink, x, y, z, x + ux * Math.min(front, 90.0), y + uy * Math.min(front, 90.0), z + uz * Math.min(front, 90.0), MaserRules.WIDTH * 1.15,
            0.07, SoulMotes.VOLT, SoulMotes.GOLD, 46, fired, st * open, seed + 411);
        // rings of shock racing out along it
        for (int k = 0; k < 5; k++) {
            double d = (since * 7.0 + k * 19.0) % 95.0;
            if (d < 3.0 || d > front) {
                continue;
            }
            double w = MaserRules.radius(fired, d);
            FireMesh.ring(sink, x + ux * d, y + uy * d, z + uz * d, ux, uy, uz, w * (1.12 + 0.3 * FireMesh.rand(seed, 60 + k)), 0.16 * w, -0.3 * w,
                k % 2 == 0 ? 0xFFFFFF : VIOLET, 0.55 * st * Math.sin(Math.PI * d / 95.0));
        }
        if (front >= reach - 0.5) {
            strike(sink, x + ux * reach, y + uy * reach, z + uz * reach, ux, uy, uz, Math.max(0.6, MaserRules.radius(fired, reach)), st, fired, bb, seed);
        }
    }

    /** Sides of the rims' tubes, and the two rings of points and colours between which each run is drawn (the render thread's alone). */
    private static final int ROUND = 12;
    private static final double[][] RINGS = new double[2][ROUND * 3];
    private static final int[][] HUES = new int[2][ROUND];

    /**
     * The rim of a tube of light from A to B ({@code ra} round at A, {@code rb} at B) in {@code rgb}: {@code alpha} along its outline as the eye has it,
     * clear between (from straight behind it too), so that what is inside it keeps its own colour. It ripples by {@code wobble} of its radius, {@code at}
     * blocks along the beam at A, {@code time} running: the next run goes on where this one ends.
     */
    private static void rim(FireMesh.Sink sink, double ax, double ay, double az, double bx, double by, double bz, double ra, double rb, int rgb, double alpha,
                            double wobble, double at, double time, int seed) {
        double dx = bx - ax;
        double dy = by - ay;
        double dz = bz - az;
        double len = Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (len < 1.0E-4 || alpha < 0.004) {
            return;
        }
        double ux = dx / len;
        double uy = dy / len;
        double uz = dz / len;
        double[] b = new double[6];
        FireMesh.basis(ux, uy, uz, b);
        // the way to the eye across its line: what lies that way is its face, what lies off it its outline
        double on = ax * ux + ay * uy + az * uz;
        double vx = ax - ux * on;
        double vy = ay - uy * on;
        double vz = az - uz * on;
        double vl = Math.max(1.0E-6, Math.sqrt(vx * vx + vy * vy + vz * vz));
        int along = Math.max(1, Math.min(8, (int) (len / 1.5)));
        for (int j = 0; j <= along; j++) {
            double[] cur = RINGS[j & 1];
            int[] hue = HUES[j & 1];
            double t = j / (double) along;
            double r = ra + (rb - ra) * t;
            double d = (at + t * len) * 0.42 - time * 0.5;
            for (int i = 0; i < ROUND; i++) {
                double a = Math.PI * 2.0 * i / ROUND;
                double ox = b[0] * Math.cos(a) + b[3] * Math.sin(a);
                double oy = b[1] * Math.cos(a) + b[4] * Math.sin(a);
                double oz = b[2] * Math.cos(a) + b[5] * Math.sin(a);
                double rr = r * (1.0 + wobble * (Math.sin(d * 2.1 + a * 3.0 + seed) + Math.sin(d * 3.7 - a * 2.0 + seed * 1.7)) * 0.7);
                cur[i * 3] = ax + dx * t + ox * rr;
                cur[i * 3 + 1] = ay + dy * t + oy * rr;
                cur[i * 3 + 2] = az + dz * t + oz * rr;
                double e = 1.0 - Math.min(1.0, Math.abs(ox * vx + oy * vy + oz * vz) / vl);
                hue[i] = (int) Math.round(255.0 * clamp(alpha * Math.pow(e, 1.8))) << 24 | rgb & 0xFFFFFF;
            }
            if (j == 0) {
                continue;
            }
            double[] prev = RINGS[j - 1 & 1];
            int[] was = HUES[j - 1 & 1];
            for (int i = 0; i < ROUND; i++) {
                int k = (i + 1) % ROUND;
                if ((was[i] >>> 24) + (was[k] >>> 24) + (hue[i] >>> 24) + (hue[k] >>> 24) < 8) {
                    continue; // clear
                }
                sink.quad(new double[] {prev[i * 3], prev[i * 3 + 1], prev[i * 3 + 2], prev[k * 3], prev[k * 3 + 1], prev[k * 3 + 2], cur[k * 3], cur[k * 3 + 1],
                    cur[k * 3 + 2], cur[i * 3], cur[i * 3 + 1], cur[i * 3 + 2]}, new int[] {was[i], was[k], hue[k], hue[i]});
            }
        }
    }

    /** Where it strikes ({@code w} round there): the white of it against what it bores into, fire and cloud thrown back out of it. */
    private static void strike(FireMesh.Sink sink, double ex, double ey, double ez, double ux, double uy, double uz, double w, double st, double age, double[] bb,
                               int seed) {
        UoFire.glow(sink, ex, ey, ez, w * 3.4, 0x9B3BFF, 0.35 * st);
        UoFire.glow(sink, ex, ey, ez, w * 2.2, 0xFFD470, 0.45 * st);
        FireMesh.shell(sink, ex, ey, ez, w * 1.1 * (1.0 + 0.1 * Math.sin(age * 3.1)), 0xFFF3CC, 0.85 * st, 0.0);
        SoulMotes.burst(sink, ex, ey, ez, w * 2.4 * st, age % 8.0, 8.0, SoulMotes.GOLD, SoulMotes.VOLT, 34, seed + 421 + (int) (age / 8.0));
        SoulMotes.arcs(sink, ex, ey, ez, w * 1.6, 7, age, st, seed + 422);
        int n = Math.max(6, (int) Math.round(15 * Math.max(0.35, FireMesh.quality)));
        double cycle = 9.0;
        for (int k = 0; k < n; k++) {
            double at = age + k * cycle / n;
            double t = at % cycle / cycle;
            int s = seed * 97 + k + (int) (at / cycle) * n;
            double a = FireMesh.rand(s, 0) * Math.PI * 2.0;
            double b = 0.6 + FireMesh.rand(s, 1);
            double ox = (bb[0] * Math.cos(a) + bb[3] * Math.sin(a)) * b - ux * 0.8;
            double oy = (bb[1] * Math.cos(a) + bb[4] * Math.sin(a)) * b - uy * 0.8 + 0.4;
            double oz = (bb[2] * Math.cos(a) + bb[5] * Math.sin(a)) * b - uz * 0.8;
            double out = w * (0.5 + 2.2 * t);
            boolean cloud = k % 3 == 0;
            if (cloud) {
                FireMesh.palette(CLOUD);
            }
            FireMesh.puff(sink, ex + ox * out, ey + oy * out + t * w * 0.8, ez + oz * out, w * (0.42 + 0.34 * t) * (1.0 - t * t) * st, ox, oy, oz, 0.9, 0.5,
                cloud ? 0.45 - 0.3 * t : 1.0 - 0.72 * t, 0.66, t > 0.4 && !cloud, 1.0, age * 1.5 + k, s);
            if (cloud) {
                FireMesh.palette(FireMesh.BAND);
            }
        }
    }

    /**
     * Where a lightning coil wound round the beam is {@code i} steps along (client/soru/MaserFx throws Zeus's bolts between these):
     * {@code d0} blocks out, turning {@code turn} radians a step and running {@code run} blocks a step, at {@code radius} round it, from
     * angle {@code a0}; into {@code out} (relative to the point, along ({@code ux}, {@code uy}, {@code uz}) unit).
     */
    public static void coil(double ux, double uy, double uz, double d0, double a0, double turn, double run, double radius, int i, double[] out) {
        double[] bb = new double[6];
        FireMesh.basis(ux, uy, uz, bb);
        double a = a0 + turn * i;
        double d = d0 + run * i;
        out[0] = ux * d + (bb[0] * Math.cos(a) + bb[3] * Math.sin(a)) * radius;
        out[1] = uy * d + (bb[1] * Math.cos(a) + bb[4] * Math.sin(a)) * radius;
        out[2] = uz * d + (bb[2] * Math.cos(a) + bb[5] * Math.sin(a)) * radius;
    }
}
