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
package com.hexhaki.piece.magu;

import com.hexhaki.piece.dragon.FireMesh;
import com.hexhaki.piece.matter.Clouds;
import com.hexhaki.piece.matter.Matter;
import com.hexhaki.piece.blackleg.LegFire;

/**
 * Meigo, the Magma fruit's fist through somebody, from one clock both sides keep: the arm turns to magma from the shoulder down
 * ({@link #WIND}), is driven through them, holds them on it while the magma runs down it into the fist ({@link #HOLD}), and the fist bursts
 * out of their back; what is left of the arm sets black and crumbles off ({@link #COOL}). The arm and the fist are slabs of crust over the
 * melt as Dai Funka's fist is (MaguArt.block), the fire on them Black Leg's (LegFire, FireMesh.puff), the smoke solid billows that shrink
 * away. Nothing of it lies on the ground.
 */
public final class MeigoArt {
    /** Ticks from the key to the lunge, from the blow to the burst, from the burst until the arm is an arm again. */
    public static final int WIND = 4;
    public static final int HOLD = 9;
    public static final int COOL = 12;
    /** How far past the struck middle the fist comes out (blocks), and its size there, from its middle to its knuckles. */
    public static final double THROUGH = 1.15;
    public static final double FIST = 0.6;
    public static final double PIERCE_LIFE = 18.0;
    public static final double BLAST_LIFE = 32.0;

    private static final double TURN = Math.PI * 2.0;
    /** Magma's smoke, brown-black, and the same with the fire still in it. */
    private static final Matter SOOT = new Matter(0x120C0A, 0x1E1512, 0x2C201C, 0x3C2D27, 0x4E3C34, 0x624D43, 0x796156, 0x957B6D, 0xB59C8C);
    private static final Matter LIT = new Matter(0x1C0B06, 0x3A130A, 0x641D0C, 0x962C10, 0xC64416, 0xEC6A22, 0xFF9638, 0xFFC466, 0xFFEBB0);
    private static final double[] PTS = new double[6 * 3];
    private static final double[] B = new double[6];

    private MeigoArt() {
    }

    /** How much of the arm is magma {@code age} ticks after the key (0 to 1), {@code since} after the blow (under 0: not yet struck). */
    public static double grown(double age, double since) {
        double on = MaguArt.smooth(age / WIND);
        return since <= HOLD ? on : on * (1.0 - MaguArt.smooth((since - HOLD - 3.0) / (COOL - 3.0)));
    }

    /** How hot it is: glowing, hotter as the burst comes, black after it. */
    public static double hot(double since) {
        return since < 0.0 ? 0.6 : since <= HOLD ? 0.6 + 0.26 * since / HOLD : 0.5 - 0.42 * MaguArt.smooth((since - HOLD) / 6.0);
    }

    /** How far the fist is from the hand (0) to where it comes out of their back (1). */
    public static double out(double since) {
        return since < 0.0 ? 0.0 : since <= HOLD ? MaguArt.ease(since / 1.6) : 1.0 - MaguArt.smooth((since - HOLD) / 3.5);
    }

    /** The fist's size: a glove of magma on the hand, grown as it is driven through, swelling before it bursts, gone with the burst. */
    public static double size(double since) {
        if (since < 0.0) {
            return 0.36;
        }
        if (since > HOLD) {
            return 0.3;
        }
        double swell = MaguArt.smooth((since - 3.0) / (HOLD - 3.0));
        return 0.36 + (FIST - 0.36) * MaguArt.ease(since / 1.6) + 0.16 * swell * swell + 0.02 * Math.sin(since * 2.6) * swell;
    }

    /** The arm's way: shoulder, elbow, the fist's middle; its two lengths; then a point of it and which way it runs there. */
    private static final double[] LIMB = new double[9];
    private static final double[] BONE = new double[2];
    private static final double[] ON = new double[6];

    /** {@link #ON}: the point {@code at} blocks down the arm from its shoulder, and the way it runs there (unit), bent round the elbow. */
    private static void on(double at) {
        int k = at <= BONE[0] && BONE[0] > 1.0E-6 || BONE[1] < 1.0E-6 ? 0 : 1;
        double length = Math.max(1.0E-6, BONE[k]);
        double d = at - (k == 0 ? 0.0 : BONE[0]);
        for (int i = 0; i < 3; i++) {
            ON[3 + i] = (LIMB[3 * k + 3 + i] - LIMB[3 * k + i]) / length;
            ON[i] = LIMB[3 * k + i] + ON[3 + i] * d;
        }
    }

    /**
     * The arm of magma from the shoulder ({@code sx}, {@code sy}, {@code sz}) round the elbow ({@code ex}, {@code ey}, {@code ez}) to the middle
     * of its fist ({@code tx}, {@code ty}, {@code tz}): {@code grown} how much of it has turned (0 to 1, from the shoulder down), {@code scale}
     * its thickness (1 on a body), {@code size} its fist's, {@code hot} its heat, {@code lit} how much burns on it. Slabs of crust run down it
     * into the fist, swelling as they go.
     */
    public static void arm(FireMesh.Sink sink, double sx, double sy, double sz, double ex, double ey, double ez, double tx, double ty, double tz, double grown, double scale, double size,
                           double hot, double lit, double time, int seed) {
        double[] ends = {sx, sy, sz, ex, ey, ez, tx, ty, tz};
        System.arraycopy(ends, 0, LIMB, 0, 9);
        BONE[0] = Math.sqrt((ex - sx) * (ex - sx) + (ey - sy) * (ey - sy) + (ez - sz) * (ez - sz));
        BONE[1] = Math.sqrt((tx - ex) * (tx - ex) + (ty - ey) * (ty - ey) + (tz - ez) * (tz - ez));
        double length = BONE[0] + BONE[1];
        if (grown < 0.02 || length < 0.02) {
            return;
        }
        FireMesh.shell(sink, tx, ty, tz, size * (1.7 + 0.1 * Math.sin(time * 1.4)), MaguArt.GLOW, 0.3 * lit * grown, 0.0);
        double step = 0.3 * scale;
        double end = length - size * 0.55;
        double run = time * 0.16;
        int first = (int) Math.floor(run);
        int most = (int) Math.min(16, Math.ceil(length / step) + 1);
        for (int i = 0; i < most; i++) {
            double at = (i - 0.5 + run - first) * step;
            if (at > end || at > length * grown * 1.05) {
                break;
            }
            int s = seed + (i - first) * 37;
            double part = Math.max(0.0, at / length);
            // knots of melt pressed down the arm into the fist
            double knot = Math.pow(0.5 + 0.5 * Math.sin(TURN * (at / scale * 0.55 - time * 0.11)), 4.0);
            double r = scale * (0.185 + 0.09 * part + 0.045 * knot * lit) * Math.min(1.0, 0.4 + at / (0.3 * scale)) * (0.55 + 0.45 * grown);
            double aside = (MaguArt.rand(s, 1) - 0.5) * 0.22;
            double over = (MaguArt.rand(s, 2) - 0.5) * 0.22;
            on(at);
            MaguArt.frame(ON[0], ON[1], ON[2], ON[3], ON[4], ON[5], r);
            MaguArt.block(sink, 0.0, over, aside, step * 0.62 / r, 0.94 + 0.16 * MaguArt.rand(s, 3), 0.98 + 0.16 * MaguArt.rand(s, 4), 0.2, hot + 0.14 * knot * lit, 0.86, s);
        }
        if (grown > 0.6) {
            double fist = size * (grown - 0.6) / 0.4;
            on(length);
            MaguArt.hand(sink, tx, ty, tz, ON[3], ON[4], ON[5], fist, hot + 0.04 * Math.sin(time * 1.1), seed);
        }
        if (lit < 0.03) {
            return;
        }
        // Black Leg's fire along the top of it, the last of it on the fist
        for (int k = 0; k < 5; k++) {
            on(Math.min(length, (0.3 + 0.7 * k / 4.0) * length * grown));
            PTS[k * 3] = ON[0];
            PTS[k * 3 + 1] = ON[1] + (k == 4 ? size * 0.4 : scale * 0.16);
            PTS[k * 3 + 2] = ON[2];
        }
        LegFire.flames(sink, PTS, 5, scale * 0.15 + size * 0.05, lit * grown, time, FireMesh.BAND, 0.8, 0xFFC25A, seed + 9);
        // drops off its underside
        for (int k = 0; k < 4; k++) {
            double turn = time / 9.0 + k * 0.27;
            int s = seed + 5 * k + 11 * (int) turn;
            double t = turn - Math.floor(turn);
            double r = scale * (0.05 + 0.035 * MaguArt.rand(s, 2)) * (1.0 - 0.5 * t) * Math.min(1.0, t * 6.0) * lit;
            on(length * grown * (0.25 + 0.75 * MaguArt.rand(s, 1)));
            MaguArt.lump(sink, ON[0], ON[1] - scale * 0.2 - 1.5 * scale * t * t, ON[2], r, 0.0, -1.0, 0.0, 0.9 * t, 0.85 - 0.35 * t, 1.0, time, s);
        }
        // black smoke boiling off its back
        for (int k = 0; k < 4; k++) {
            double turn = time / 15.0 + k * 0.25;
            int s = seed + 7 * k + 13 * (int) turn;
            double t = turn - Math.floor(turn);
            double r = scale * (0.13 + 0.27 * t) * MaguArt.smooth(t * 5.0);
            on(length * grown * (0.1 + 0.8 * MaguArt.rand(s, 1)));
            smoke(sink, ON[0] - ON[3] * scale * 0.5 * t, ON[1] + scale * (0.28 + 1.1 * t), ON[2] - ON[5] * scale * 0.5 * t, r, t * 2.0, 0.85 * lit, time, s);
        }
    }

    /** A billow of smoke, {@code t} of its life gone (0 to 1): the fire goes out of it first, then it tears apart. */
    private static void smoke(FireMesh.Sink sink, double x, double y, double z, double r, double t, double alpha, double time, int seed) {
        Clouds.cloud(t < 0.16 ? LIT : SOOT, sink, x, y, z, r, 0.95, t < 0.16 ? 5.6 - 12.0 * t : 3.6, MaguArt.smooth((t - 0.38) / 0.62), alpha, time * 0.8, seed);
    }

    /** The {@code k}th of {@code n} ways out of a cone round ({@code ux}, {@code uy}, {@code uz}), {@code wide} (0 a line, 1 a half ball), into {@code way}. */
    private static void fan(double ux, double uy, double uz, int k, int n, double wide, int seed, double[] way) {
        double turn = 2.399963 * k + TURN * MaguArt.rand(seed, 200);
        double lean = wide * Math.PI * 0.5 * Math.sqrt((k + 0.6 * MaguArt.rand(seed, 210 + k)) / n);
        double c = Math.cos(lean);
        double s = Math.sin(lean);
        double a = Math.cos(turn) * s;
        double b = Math.sin(turn) * s;
        way[0] = ux * c + B[0] * a + B[3] * b;
        way[1] = uy * c + B[1] * a + B[4] * b;
        way[2] = uz * c + B[2] * a + B[5] * b;
    }

    private static final double[] WAY = new double[3];

    /**
     * Chunks of magma flung out of a cone, each tumbling on its own arc: white-hot as it leaves, setting black, down to {@code floor}, where it
     * breaks up; {@code fast} blocks a tick, {@code big} the largest.
     */
    private static void chunks(FireMesh.Sink sink, double x, double y, double z, double ux, double uy, double uz, int most, double wide, double fast, double big, double age, double life,
                               double floor, int seed) {
        int n = (int) Math.max(4, most * Math.min(1.0, FireMesh.quality + 0.2));
        for (int k = 0; k < n; k++) {
            fan(ux, uy, uz, k, n, wide, seed, WAY);
            double speed = fast * (0.55 + 0.75 * MaguArt.rand(seed, 300 + k));
            double far = speed * (1.0 - Math.pow(0.93, age)) / 0.07; // (the air holds them back)
            double fall = 0.028 * age * age;
            double py = y + WAY[1] * far + 0.12 * age - fall;
            double own = life * (0.6 + 0.4 * MaguArt.rand(seed, 340 + k));
            double left = 1.0 - MaguArt.smooth((age - own * 0.55) / (own * 0.45));
            if (py < floor + 0.05) {
                left *= 1.0 - MaguArt.clamp((floor + 0.05 - py) / 0.8);
                py = floor + 0.05;
            }
            double r = big * (0.35 + 0.65 * MaguArt.rand(seed, 380 + k)) * left;
            if (r < 0.02) {
                continue;
            }
            double sink1 = 0.12 - 0.056 * age;
            MaguArt.lump(sink, x + WAY[0] * far, py, z + WAY[2] * far, r, WAY[0], WAY[1] + sink1, WAY[2], 0.9 * Math.max(0.0, 1.0 - age / 12.0),
                0.92 - 0.6 * MaguArt.clamp(age / own), 1.0, age, seed + k);
        }
    }

    /**
     * The fist coming out of their back at the struck middle ({@code x}, {@code y}, {@code z}) along ({@code ux}, {@code uy}, {@code uz}) (unit): a
     * flash, rings of shock square to the blow, magma thrown out ahead of it and a little back at the one who struck, fire at both wounds while
     * they hang on the arm; {@code floor} the ground's height.
     */
    public static void pierce(FireMesh.Sink sink, double x, double y, double z, double ux, double uy, double uz, double strength, double age, double floor, int seed) {
        if (age < 0.0 || age > PIERCE_LIFE) {
            return;
        }
        FireMesh.basis(ux, uy, uz, B);
        double bx = x + ux * 0.3;
        double by = y + uy * 0.3;
        double bz = z + uz * 0.3;
        if (age < 7.0) {
            double u = age / 7.0;
            FireMesh.shell(sink, bx, by, bz, strength * (0.6 + 0.9 * MaguArt.ease(u * 1.6)), 0xFFF0B8, 0.95 * MaguArt.clamp(1.0 - age / 3.5), 0.0);
            for (int k = 0; k < 2; k++) {
                double r = (age - 1.4 * k) / 6.0;
                if (r > 0.0 && r < 1.0) {
                    FireMesh.ring(sink, bx + ux * (0.3 + 1.0 * r), by + uy * (0.3 + 1.0 * r), bz + uz * (0.3 + 1.0 * r), ux, uy, uz, strength * (0.4 + (1.9 - 0.6 * k) * MaguArt.ease(r)),
                        0.22 * strength, 0.1 * strength, k == 0 ? 0xFFE0A0 : 0xFF9A3C, 0.9 * (1.0 - r));
                }
            }
        }
        chunks(sink, bx, by, bz, ux, uy, uz, 13, 0.5, 0.42 * strength, 0.2 * strength, age, PIERCE_LIFE, floor, seed);
        FireMesh.basis(-ux, -uy, -uz, B);
        chunks(sink, x - ux * 0.3, y - uy * 0.3, z - uz * 0.3, -ux, -uy, -uz, 6, 0.75, 0.16 * strength, 0.1 * strength, age, PIERCE_LIFE * 0.7, floor, seed + 41);
        double burns = MaguArt.smooth(age / 2.0) * (1.0 - MaguArt.smooth((age - HOLD) / 3.0));
        for (int k = 0; k < 2; k++) {
            double d = k == 0 ? -0.24 : 0.28;
            for (int i = 0; i < 2; i++) {
                PTS[(k * 2 + i) * 3] = x + ux * d + B[3] * 0.16 * (2 * i - 1);
                PTS[(k * 2 + i) * 3 + 1] = y + uy * d + 0.12;
                PTS[(k * 2 + i) * 3 + 2] = z + uz * d + B[5] * 0.16 * (2 * i - 1);
            }
        }
        LegFire.flames(sink, PTS, 4, 0.14 * strength, burns, age, FireMesh.BAND, 0.85, 0xFFC25A, seed + 3);
        FireMesh.shell(sink, x, y, z, 1.05 * strength, MaguArt.GLOW, 0.32 * burns, 0.0);
    }

    /**
     * The fist bursting at ({@code x}, {@code y}, {@code z}), thrown on along ({@code ux}, {@code uy}, {@code uz}) (unit), {@code radius} blocks: a
     * flash, chunky fire rolling out ahead in a cone and turning to black smoke that billows up and shrinks away, chunks of magma flung out of it.
     */
    public static void blast(FireMesh.Sink sink, double x, double y, double z, double ux, double uy, double uz, double radius, double age, double floor, int seed) {
        if (age < 0.0 || age > BLAST_LIFE) {
            return;
        }
        FireMesh.basis(ux, uy, uz, B);
        if (age < 9.0) {
            double u = age / 9.0;
            FireMesh.shell(sink, x, y, z, radius * (0.3 + 0.35 * MaguArt.ease(u * 2.0)), 0xFFF6D0, MaguArt.clamp(1.0 - age / 3.0), 0.0);
            FireMesh.shell(sink, x + ux * radius * 0.4 * u, y + uy * radius * 0.4 * u, z + uz * radius * 0.4 * u, radius * (0.8 + 0.7 * MaguArt.ease(u)), MaguArt.GLOW, 0.5 * (1.0 - u), 0.0);
            FireMesh.ring(sink, x, y, z, ux, uy, uz, radius * (0.3 + 1.35 * MaguArt.ease(u)), 0.3 + 0.06 * radius, 0.12 * radius, 0xFFD28A, 0.9 * (1.0 - u));
            double v = (age - 1.5) / 7.5;
            if (v > 0.0) {
                double on = radius * 0.9 * MaguArt.ease(v);
                FireMesh.ring(sink, x + ux * on, y + uy * on, z + uz * on, ux, uy, uz, radius * (0.2 + 0.85 * MaguArt.ease(v)), 0.26, 0.1 * radius, 0xFF8A2A, 0.8 * (1.0 - v));
            }
        }
        // the smoke first, behind the fire it comes of
        int puffs = (int) Math.max(7, 17 * Math.min(1.0, FireMesh.quality + 0.2));
        for (int k = 0; k < puffs; k++) {
            fan(ux, uy, uz, k, puffs, 0.95, seed + 60, WAY);
            double t = (age - 2.0 - 4.0 * MaguArt.rand(seed, 400 + k)) / (BLAST_LIFE - 6.0 - 11.0 * MaguArt.rand(seed, 420 + k));
            if (t <= 0.0 || t >= 1.0) {
                continue;
            }
            double far = radius * (0.35 + 0.95 * MaguArt.rand(seed, 440 + k)) * MaguArt.ease(t * 2.2);
            double r = radius * (0.13 + 0.13 * MaguArt.rand(seed, 460 + k)) * (0.4 + 0.6 * MaguArt.ease(t * 3.0)) * (1.0 + 0.35 * t);
            double on = radius * 0.7 * t; // (blown on the way the fist went, off whoever threw it)
            double py = Math.max(floor + r * 0.5, y + WAY[1] * far + radius * 0.65 * t);
            smoke(sink, x + WAY[0] * far + ux * on, py, z + WAY[2] * far + uz * on, r, t, 0.95, age, seed + 70 + k);
        }
        int fires = (int) Math.max(10, 30 * Math.min(1.0, FireMesh.quality + 0.2));
        for (int k = 0; k < fires; k++) {
            fan(ux, uy, uz, k, fires, 0.8, seed, WAY);
            double own = 8.0 + 6.0 * MaguArt.rand(seed, 480 + k);
            double t = (age - 0.8 * MaguArt.rand(seed, 500 + k)) / own;
            if (t <= 0.0 || t >= 1.0) {
                continue;
            }
            double out = MaguArt.rand(seed, 520 + k); // (the farther out, the redder)
            double far = radius * (0.2 + 1.15 * out) * MaguArt.ease(t * 1.5);
            double r = radius * (0.12 + 0.13 * MaguArt.rand(seed, 540 + k)) * (1.15 - 0.4 * out) * (0.45 + 0.55 * MaguArt.ease(t * 3.0)) * (1.0 - MaguArt.smooth((t - 0.45) / 0.55));
            double py = Math.max(floor + r * 0.4, y + WAY[1] * far + radius * 0.22 * t * t);
            FireMesh.puff(sink, x + WAY[0] * far, py, z + WAY[2] * far, r, WAY[0], WAY[1] + 0.4 * t, WAY[2], 0.9 * (1.0 - t), 0.85, 0.96 - 0.4 * out - 0.55 * t, 0.4, true, 1.0, age, seed + 20 + k);
        }
        chunks(sink, x, y, z, ux, uy, uz, 26, 0.85, 0.2 * radius, 0.11 * radius, age, 26.0, floor, seed + 90);
        MaguArt.embers(sink, x + ux * radius * 0.4, y, z + uz * radius * 0.4, radius * 1.1, radius * 0.9, 22, age, BLAST_LIFE * 0.8, seed + 7);
    }
}
