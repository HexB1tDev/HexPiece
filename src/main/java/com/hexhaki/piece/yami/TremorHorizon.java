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

import com.hexhaki.piece.dragon.FireMesh;

/**
 * Horizon Breaker as it is drawn: the air is taken hold of like a cloth, its cracks running up from the fist and out over everything ahead
 * ({@link #seized}), and ripped down: the whole of it falls, the near end first, great plates of it with it, and every plate bursts on the land
 * it meets ({@link #torn}). Nothing of it runs along the ground: the cracks are gone before they are down, the plates burst where they land.
 * Everything is on {@link Glass}' picture, off the eye, with the Conqueror's lightning in it and no darkness. Pure: no game class.
 */
public final class TremorHorizon {
    private static final double TURN = Math.PI * 2.0;
    /** How many cracks run out ahead, and where the others run across from one to the next (of the way out). */
    private static final int SPOKES = 9;
    private static final double[] STEPS = {0.0, 0.10, 0.25, 0.46, 0.72, 1.0};
    private static final double[] THREADS = {0.18, 0.42, 0.74};
    /** The plates: how far out (of the whole way), and how far to the side (of the spread). */
    private static final double[][] PLATES = {{0.34, 0.0}, {0.58, -0.52}, {0.62, 0.46}, {0.86, -0.78}, {0.90, -0.10}, {0.84, 0.74}};
    private static final int PIECES = 90;
    /** How long after the rip the last piece of it is gone. */
    public static final int LIFE = 46;

    private TremorHorizon() {
    }

    private static double rand(int seed, int i) {
        return FireMesh.rand(seed, i);
    }

    public static int plates() {
        return PLATES.length;
    }

    /** Where plate {@code i} comes down, off the feet: x and z, for a rip along the flat unit ({@code wx}, {@code wz}). */
    public static double[] plate(int i, double wx, double wz, double reach, double spread) {
        double a = PLATES[i][1] * spread;
        double far = PLATES[i][0] * reach;
        return new double[] {(wx * Math.cos(a) - wz * Math.sin(a)) * far, (wz * Math.cos(a) + wx * Math.sin(a)) * far};
    }

    /** How big plate {@code i} is, from its middle to its sides. */
    private static double size(int i, double reach, int seed) {
        return reach * (0.17 + 0.07 * PLATES[i][0] + 0.05 * rand(seed + 60 + i, 1));
    }

    /** How far down ({@code 0} to {@code 1}) the air {@code f} of the way out is, {@code age} ticks after the rip: the near end first, faster and faster. */
    public static double fallen(double f, double age) {
        return Math.pow(Math.max(0.0, Math.min(1.0, (age - 0.55 * f * TremorClock.TEAR_OVER) / (2.6 + 2.0 * f))), 1.7);
    }

    /** Where spoke {@code i} is {@code f} of the way out: steep up from the fist, and then flat under the sky. */
    private static double[] spoke(double[] fist, double[] feet, double wx, double wz, double reach, double spread, double high, int i, double f, int seed) {
        int own = seed + 7000 + i * 37;
        double a = ((i + 0.55 * (rand(own, 1) - 0.5)) * 2.0 / (SPOKES - 1.0) - 1.0) * spread * 1.06;
        double r = reach * (0.84 + 0.34 * rand(own, 2));
        double ex = feet[0] + (wx * Math.cos(a) - wz * Math.sin(a)) * r;
        double ez = feet[2] + (wz * Math.cos(a) + wx * Math.sin(a)) * r;
        double ey = feet[1] + high * (0.84 + 0.36 * rand(own, 3));
        double hung = Math.pow(f, 0.58);
        double wry = 0.045 * reach * Math.sin(f * 8.0 + i * 1.7) * f * (1.0 - f) * 2.4;
        return new double[] {fist[0] + (ex - fist[0]) * f - wz * wry, fist[1] + (ey - fist[1]) * hung, fist[2] + (ez - fist[2]) * f + wx * wry};
    }

    private static double off(double[] a) {
        return Math.sqrt(a[0] * a[0] + a[1] * a[1] + a[2] * a[2]);
    }

    /** How much of what falls past the eye is seen there: nothing of it right before it. */
    private static double past(double[] a, double[] b, double age) {
        return age <= 0.0 ? 1.0 : TremorArt.ramp(Math.min(off(a), off(b)), 1.5, 5.0);
    }

    private static void between(Glass glass, double[] a, double[] b, double wide, double alpha, int seed) {
        double dx = b[0] - a[0];
        double dy = b[1] - a[1];
        double dz = b[2] - a[2];
        double l = Math.sqrt(dx * dx + dy * dy + dz * dz);
        double near = Math.min(off(a), off(b));
        if (l > 0.05 && alpha > 0.004) {
            TremorArt.crack(glass, a[0], a[1], a[2], dx / l, dy / l, dz / l, l, Math.min(wide, 0.08 + 0.13 * near), 1.0, 0.03 * (rand(seed, 6) * 2.0 - 1.0), alpha, seed);
        }
    }

    // ------------------------------------------------------------------------------------------------------ held

    /**
     * The air in the hand, {@code age} ticks after it shut on it: what of it is drawn tight grows with {@code k} (0 to 1). {@code fist} and
     * {@code feet} off the eye, ({@code wx}, {@code wz}) the flat unit they look along.
     */
    public static void seized(TremorHaki haki, Glass glass, double[] fist, double[] feet, double wx, double wz, double k, double age, double time, int seed) {
        if (age <= 0.0) {
            return;
        }
        double reach = TremorClock.torn(k);
        double spread = TremorClock.spread(k);
        double high = TremorClock.sheet(k);
        double grown = TremorArt.snap(age, 9.0) * (0.50 + 0.50 * k);
        double beat = 0.84 + 0.16 * Math.sin(time * 1.7);
        cracks(haki, glass, fist, feet, wx, wz, reach, spread, high, grown, beat, 0.0, 0.0, time, seed);
        for (int i = 0; i < PLATES.length; i += 2) { // and the sky between them crazed already, where it is going to give first
            double f = PLATES[i][0];
            double there = TremorArt.ramp(grown, 0.45 * f, 0.45 * f + 0.4) * (0.35 + 0.45 * k) * beat;
            if (there > 0.01) {
                double[] on = plate(i, wx, wz, reach, spread);
                double r = size(i, reach, seed + 1100 + i * 61) * (0.55 + 0.45 * k);
                TremorArt.web(glass, Glass.CRACKS, feet[0] + on[0], feet[1] + high * (0.45 + 0.50 * Math.pow(f, 0.58)), feet[2] + on[1], 0.0, -1.0, 0.0, r, 0.18 * r, (seed + 1100 + i * 61) * 0.9, there);
            }
        }
        // drawn together in the fist, the air about it is crazed, and gives a little at every pull
        double pulls = 0.5 + 0.5 * Math.sin(time * 2.3);
        double near = off(fist);
        double r = Math.min(0.75 + 0.55 * k + 0.08 * pulls, 0.34 * near) * TremorArt.snap(age, 3.0); // (small in one's own fist)
        double tilt = 0.55;
        double flat = Math.sqrt(1.0 - tilt * tilt);
        TremorArt.web(glass, Glass.CRACKS, fist[0] + wx * 0.22, fist[1] + 0.14, fist[2] + wz * 0.22, wx * flat, tilt, wz * flat, r, -0.45 * r, seed * 0.9, 0.95);
        if (age < 9.0) { // the moment it shuts
            TremorArt.ring(glass, fist[0], fist[1], fist[2], wx * flat, tilt, wz * flat, 0.3 + Math.min(3.2, 0.9 * near) * TremorArt.snap(age, 9.0), Math.min(1.0, 0.3 * near), Math.min(0.4, 0.12 * near), 0.9 * (1.0 - TremorArt.ramp(age, 2.0, 9.0)), seed + 9);
            TremorArt.flash(glass, fist[0], fist[1], fist[2], Math.min(0.5 + 0.14 * age, 0.5 * near), 1.0 - TremorArt.ramp(age, 0.5, 4.5), seed + (int) age);
        }
    }

    /**
     * The cracks from the fist out, {@code grown} of the way, {@code lit} of them there: where they hang, or, {@code age} ticks into the fall, as far
     * down to {@code floor} as they are by then; each is gone before it is down.
     */
    private static void cracks(TremorHaki haki, Glass glass, double[] fist, double[] feet, double wx, double wz, double reach, double spread, double high, double grown, double lit, double age, double floor,
                               double time, int seed) {
        for (int i = 0; i < SPOKES; i++) {
            int own = seed + 7400 + i * 41;
            double head = Math.min(1.0, grown * (0.86 + 0.34 * rand(own, 1)));
            for (int n = 0; n + 1 < STEPS.length && head > STEPS[n]; n++) {
                double there = lit * Math.min(1.0, (head - STEPS[n]) / (STEPS[n + 1] - STEPS[n])) * stands(STEPS[n + 1], age);
                double[] a = drop(spoke(fist, feet, wx, wz, reach, spread, high, i, STEPS[n], seed), STEPS[n], age, floor);
                double[] b = drop(spoke(fist, feet, wx, wz, reach, spread, high, i, STEPS[n + 1], seed), STEPS[n + 1], age, floor);
                between(glass, a, b, 0.22 + 0.042 * reach * STEPS[n + 1], there * past(a, b, age), own + n);
            }
            for (int n = 0; n < THREADS.length && i + 1 < SPOKES; n++) {
                double f = THREADS[n] + 0.07 * (rand(own, 10 + n) - 0.5);
                double g = (head - f) / 0.12;
                if (g > 0.0 && rand(own, 20 + n) < 0.88) {
                    double next = THREADS[n] + 0.07 * (rand(seed + 7400 + (i + 1) * 41, 10 + n) - 0.5);
                    between(glass, drop(spoke(fist, feet, wx, wz, reach, spread, high, i, f, seed), f, age, floor), drop(spoke(fist, feet, wx, wz, reach, spread, high, i + 1, next, seed), next, age, floor),
                        0.16 + 0.034 * reach * f, lit * 0.85 * Math.min(1.0, g) * stands(f, age), own + 60 + n);
                }
            }
        }
        int many = 3 + (int) Math.round(6.0 * grown);
        for (int i = 0; i < many; i++) { // the will's lightning runs along them, a stretch at a time
            int own = seed + 8200 + i * 53 + (int) Math.floor(time / 4.0 + i * 0.37) * 17;
            int which = (int) (rand(own, 1) * SPOKES);
            double a = grown * 0.7 * rand(own, 2);
            double b = Math.min(grown, a + 0.2 + 0.2 * rand(own, 3));
            double there = lit * stands(b, age);
            if (b - a > 0.08 && there > 0.05) {
                double[] p = drop(spoke(fist, feet, wx, wz, reach, spread, high, which, a, seed), a, age, floor);
                double[] q = drop(spoke(fist, feet, wx, wz, reach, spread, high, which, b, seed), b, age, floor);
                haki.strike(p[0], p[1], p[2], q[0], q[1], q[2], Math.min(0.05 + 0.16 * b, 0.02 + 0.02 * Math.min(off(p), off(q))), there, time + i * 1.9, own);
            }
        }
    }

    /** How much of a crack {@code f} of the way out is left as it falls: none of it by the time it is down. */
    private static double stands(double f, double age) {
        return 1.0 - TremorArt.ramp(fallen(f, age), 0.45, 0.86);
    }

    private static double[] drop(double[] p, double f, double age, double floor) {
        p[1] += (floor - p[1]) * fallen(f, age);
        return p;
    }

    // ------------------------------------------------------------------------------------------------------ ripped down

    /**
     * The air ripped down {@code age} ticks ago by whoever's {@code feet} are there, off the eye, along the flat unit ({@code wx}, {@code wz}), {@code reach}
     * far, {@code spread} to either side (radians), from {@code high} over them. {@code floors}: the land under each plate, off the eye (NaN: none there,
     * and the plate goes to pieces in the air).
     */
    public static void torn(TremorHaki haki, Glass glass, double[] feet, double wx, double wz, double reach, double spread, double high, double[] floors, double age, double time, int seed) {
        if (age < 0.0 || age > LIFE) {
            return;
        }
        double floor = feet[1];
        double[] hand = {feet[0] + wx * 0.45 + wz * 0.5, feet[1] + 2.3, feet[2] + wz * 0.45 - wx * 0.5};
        double k = Math.max(0.0, Math.min(1.0, (reach - TremorClock.torn(0.0)) / (TremorClock.torn(1.0) - TremorClock.torn(0.0))));
        if (age < 12.0) {
            cracks(haki, glass, hand, feet, wx, wz, reach, spread, high, 1.0, 1.0, age, floor, time, seed);
        }
        if (age < 8.0) { // where the hand was as it came down
            TremorArt.burst(haki, glass, hand[0] + wx * 1.1, hand[1] + 0.3, hand[2] + wz * 1.1, Math.min(0.9 + 0.4 * k, 0.30 * off(hand)), 5.0, age, seed + 3);
            TremorArt.ring(glass, hand[0] + wx * 1.1, hand[1] + 0.3, hand[2] + wz * 1.1, wx * 0.8, 0.6, wz * 0.8, 0.5 + 4.5 * TremorArt.snap(age + 0.3, 8.0), 1.4, 0.6, 1.0 - TremorArt.ramp(age, 1.5, 8.0), seed + 9);
        }
        for (int i = 0; i < PLATES.length; i++) {
            fall(haki, glass, feet, wx, wz, reach, spread, high, floors[i], k, i, age, time, seed + 1100 + i * 61);
        }
        for (int i = 0; i < PIECES; i++) { // out of the sheet as it goes, the near ones first
            int own = seed + 10400 + i * 31;
            double f = 0.10 + 0.90 * Math.sqrt(rand(own, 1));
            double since = age - 0.55 * f * TremorClock.TEAR_OVER - 1.2 * rand(own, 8);
            double life = 12.0 + 16.0 * rand(own, 9);
            if (since <= 0.0 || since > life) {
                continue;
            }
            double a = (2.0 * rand(own, 2) - 1.0) * spread;
            double out = f * reach + 0.10 * since * rand(own, 4);
            double from = high * (0.45 + 0.55 * Math.pow(f, 0.58)) * (0.35 + 0.65 * rand(own, 5));
            double py = floor + from - (0.9 + 0.7 * rand(own, 6)) * since - 0.045 * since * since;
            if (py > floor + 0.15) {
                TremorArt.shard(glass, feet[0] + (wx * Math.cos(a) - wz * Math.sin(a)) * out, py, feet[2] + (wz * Math.cos(a) + wx * Math.sin(a)) * out, (0.25 + 0.028 * reach) * (0.5 + 1.3 * Math.pow(rand(own, 7), 2.0)),
                    since * 0.22, Math.min(1.0, since / 1.5) * (1.0 - TremorArt.ramp(since, life * 0.6, life)), own);
            }
        }
    }

    /** One plate of it: down, turning over toward whoever pulls it, and to pieces on the land. */
    private static void fall(TremorHaki haki, Glass glass, double[] feet, double wx, double wz, double reach, double spread, double high, double land, double k, int i, double age, double time, int seed) {
        double f = PLATES[i][0];
        double[] on = plate(i, wx, wz, reach, spread);
        double x = feet[0] + on[0];
        double z = feet[2] + on[1];
        boolean lands = !Double.isNaN(land);
        double to = lands ? land : feet[1] - 6.0;
        double from = feet[1] + high * (0.45 + 0.50 * Math.pow(f, 0.58));
        double down = fallen(f, age);
        double r = size(i, reach, seed);
        double y = from + (to + 0.5 + 0.22 * r - from) * down; // (its belly hangs under it: that is what meets the land)
        double since = age - (0.55 * f * TremorClock.TEAR_OVER + 2.6 + 2.0 * f); // (since it met the land)
        double lean = 0.50 * (1.0 - down);
        double level = Math.sqrt(1.0 - lean * lean);
        double l = Math.max(0.01, Math.hypot(on[0], on[1]));
        double nx = -on[0] / l * lean;
        double nz = -on[1] / l * lean;
        if (since < 0.0) {
            double there = Math.min(1.0, (age + 0.6) / 1.2) * (lands ? 1.0 : 1.0 - TremorArt.ramp(down, 0.35, 0.95));
            TremorArt.web(glass, (seed + i) % 3, x, y, z, nx, -level, nz, r, r * 0.22, seed * 0.9, there);
            TremorArt.web(glass, Glass.CRACKS, x, y + 0.35 * r, z, nx, -level, nz, r * 1.25, r * 0.16, seed * 0.5, there * 0.7);
            double wide = 0.95 * r; // what it drives before it
            TremorArt.ring(glass, x, y - 0.5 + 2.2 * down, z, nx, -level, nz, wide, wide * 0.5, wide * 0.8 * down, there * 0.8 * down, seed + 20);
            if (lands && down > 0.2) {
                int own = seed + 400 + (int) Math.floor(time * 0.5) * 7;
                double a = rand(own, 1) * TURN;
                haki.strike(x + Math.cos(a) * r * 0.4, y, z + Math.sin(a) * r * 0.4, x + Math.cos(a) * r * (0.2 + 0.7 * rand(own, 2)), to + 0.2, z + Math.sin(a) * r * (0.2 + 0.7 * rand(own, 3)), 0.10 + 0.05 * k, there, time + i, own);
            }
            return;
        }
        if (!lands) {
            return;
        }
        if (since < 9.0) {
            TremorArt.burst(haki, glass, x, to + 0.9, z, r * 0.62, 8.0, since, seed + 5);
            TremorArt.flash(glass, x, to + 0.8, z, r * (0.34 + 0.04 * since), 1.0 - TremorArt.ramp(since, 0.5, 5.0), seed + (int) since);
        }
        if (since < 7.0) { // thrown up off it, not out over the ground
            TremorArt.ring(glass, x, to + 0.8 + 0.34 * since, z, 0.0, 1.0, 0.0, r * (0.35 + 0.45 * TremorArt.snap(since + 0.5, 7.0)), r * 0.30, 0.55 * r, 0.8 * (1.0 - TremorArt.ramp(since, 1.0, 7.0)), seed + 30);
        }
        double stays = 1.0 - TremorArt.ramp(since, 5.0, 11.0);
        if (stays > 0.0) {
            for (int n = 0; n < 2; n++) { // the will out of every burst of it
                int own = seed + 500 + n * 29 + (int) Math.floor(time * 0.5) * 5;
                double a = (n + rand(own, 1)) * TURN / 2.0;
                double out = r * (0.7 + 0.6 * rand(own, 2));
                haki.strike(x, to + 0.7, z, x + Math.cos(a) * out, to + 0.4 + r * (0.45 + 0.55 * rand(own, 3)), z + Math.sin(a) * out, 0.05 + 0.022 * out, stays, time + n, own);
            }
        }
        for (int n = 0; n < 10; n++) { // and its pieces up again, and down
            int own = seed + 700 + n * 19;
            double a = n * 2.39996;
            double go = (0.05 + 0.11 * rand(own, 1)) * Math.sqrt(r);
            double up = 0.34 + 0.50 * rand(own, 2);
            double py = to + 0.4 + up * since - 0.040 * since * since;
            if (py > to) {
                double out = r * 0.25 + go * since * 1.6;
                TremorArt.shard(glass, x + Math.cos(a) * out, py, z + Math.sin(a) * out, r * (0.07 + 0.17 * rand(own, 3) * rand(own, 4)), since * 0.3, 1.0 - TremorArt.ramp(since, 10.0, 22.0), own);
            }
        }
    }
}
