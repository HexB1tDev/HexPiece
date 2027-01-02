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
 * World's End as it is drawn from the leap to the last piece of the sky ({@link TremorScenes} has its beats): the rings of air torn open on the
 * way up, the cracks that run from the fist to the horizon and are drawn down after it, the Conqueror's lightning along them, the air that gives
 * way before the fall, the pane the fist goes into, and all of it coming down. What becomes of the ground is {@link TremorBend}'s, what bursts on
 * it {@link TremorArt#end}'s. Everything is on {@link Glass}' picture, off the eye. Pure: no game class.
 */
public final class TremorSky {
    private static final double TURN = Math.PI * 2.0;
    /** How many cracks run to the horizon, and where the others run across from one to the next (of the way out). */
    private static final int SPOKES = 13;
    private static final double[] THREADS = {0.16, 0.34, 0.56, 0.80};
    /** How far off their ends are: near enough to be drawn, far enough to be the horizon. */
    private static final double NEAR = 62.0;
    private static final double MORE = 30.0;
    /** How many pieces of it come down, and how long that takes. */
    private static final int PIECES = 170;
    public static final int FALLS = 104;
    /** How far under the feet of whoever is head down the fist is. */
    private static final double FIST = 0.5;

    private TremorSky() {
    }

    private static double rand(int seed, int i) {
        return FireMesh.rand(seed, i);
    }

    /** Everything of it {@code t} ticks in but the fist and the ground: the scene's origin, the place it falls on, and the fist, each off the eye; {@code high} over the origin. */
    public static void draw(TremorHaki haki, Glass glass, double[] from, double[] on, double[] fist, double high, boolean grounded, double t, double time, int seed) {
        leapt(haki, glass, from, on, high, grounded, t - TremorScenes.END_LEAPS, seed);
        double sky = from[1] + high + 3.0;
        double given = t - TremorScenes.END_BREAKS;
        double grown = TremorScenes.cracked(t);
        if (grown > 0.01 && given < 24.0) { // (once it gives, what the fist drew down flies back up, and goes to pieces there)
            double[] drawn = given < 0.0 ? fist : new double[] {on[0], on[1] + meets(sky, on) + (sky - on[1] - meets(sky, on)) * TremorArt.ramp(given, 0.0, 9.0), on[2]};
            web(haki, glass, drawn, on, sky, grown, 1.0 - TremorArt.ramp(given, 5.0, 24.0), t, time, seed);
        }
        if (t > TremorScenes.END_DROPS + 3 && t < TremorScenes.END_STRIKES) {
            plunge(glass, fist, (t - TremorScenes.END_DROPS) / (TremorScenes.END_STRIKES - TremorScenes.END_DROPS), t, seed);
        }
        met(haki, glass, fist, on, meets(sky, on), t - TremorScenes.END_STRIKES, time, seed);
        if (given >= 0.0) {
            down(haki, glass, on, sky, given, time, seed);
        }
    }

    /** How high over the place the fist met the air. */
    private static double meets(double sky, double[] on) {
        return TremorScenes.meets(sky - 3.0 - on[1]);
    }

    /** The air torn open where they went up through it, ring after ring. */
    private static void leapt(TremorHaki haki, Glass glass, double[] from, double[] on, double high, boolean grounded, double age, int seed) {
        if (age < 0.0 || age > 34.0) {
            return;
        }
        double dx = on[0] - from[0];
        double dz = on[2] - from[2];
        double l = Math.sqrt(dx * dx + high * high + dz * dz);
        double[] way = l < 0.1 ? new double[] {0.0, 1.0, 0.0} : new double[] {dx / l, high / l, dz / l};
        TremorArt.burst(haki, glass, from[0], from[1] + 0.6, from[2], 3.4, 7.0, age, seed + 3);
        if (grounded) {
            for (int i = 0; i < 2; i++) {
                double since = age - i * 4.0;
                if (since > 0.0) {
                    TremorArt.sweep(glass, from[0], from[1], from[2], 15.0 * TremorArt.snap(since, 15.0), 15.2, seed + i * 7);
                }
            }
        }
        double rises = TremorScenes.END_TOP - TremorScenes.END_LEAPS;
        for (int i = 0; i < 6; i++) {
            double at = 0.05 + 0.15 * i;
            double since = age - rises * (1.0 - Math.sqrt(1.0 - at)); // (when they were there)
            if (since > 0.0 && since < 20.0) {
                double r = (2.2 + 1.1 * i) * (0.25 + 1.2 * TremorArt.snap(since, 18.0));
                double far = l * at;
                TremorArt.ring(glass, from[0] + way[0] * far, from[1] + way[1] * far, from[2] + way[2] * far, way[0], way[1], way[2], r, r * 0.5, r * 0.55, 0.9 * (1.0 - TremorArt.ramp(since, 6.0, 20.0)), seed + 40 + i);
            }
        }
    }

    /** Where spoke {@code i} is {@code f} of the way out from the fist: its end stays where it is in the sky, and the fist draws the rest of it down. */
    private static double[] spoke(double[] fist, double[] on, double sky, int i, double f, double flat, int seed) {
        int own = seed + 7000 + Math.floorMod(i, SPOKES) * 37;
        double a = (i + 0.55 * (rand(own, 1) - 0.5)) * TURN / SPOKES;
        double r = NEAR + MORE * rand(own, 2);
        double ex = on[0] + Math.cos(a) * r;
        double ez = on[2] + Math.sin(a) * r;
        double ey = sky + 7.0 * (rand(own, 3) - 0.3);
        double hung = Math.pow(f, flat); // (it is drawn down steeply by the fist and lies flat far out; pressed on, it is stretched flat round it)
        double wry = 1.6 * Math.sin(f * 9.0 + i * 1.7) * f * (1.0 - f) * 4.0;
        return new double[] {fist[0] + (ex - fist[0]) * f - Math.sin(a) * wry, fist[1] + (ey - fist[1]) * hung, fist[2] + (ez - fist[2]) * f + Math.cos(a) * wry};
    }

    private static void between(Glass glass, double[] a, double[] b, double wide, double grown, double alpha, int seed) {
        double dx = b[0] - a[0];
        double dy = b[1] - a[1];
        double dz = b[2] - a[2];
        double l = Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (l > 0.1) {
            double off = Math.sqrt(Math.min(a[0] * a[0] + a[1] * a[1] + a[2] * a[2], Math.min(b[0] * b[0] + b[1] * b[1] + b[2] * b[2],
                0.25 * ((a[0] + b[0]) * (a[0] + b[0]) + (a[1] + b[1]) * (a[1] + b[1]) + (a[2] + b[2]) * (a[2] + b[2])))));
            wide = Math.min(wide, 0.10 + 0.13 * off); // (right before the eye a crack is a crack, and no beam)
            TremorArt.crack(glass, a[0], a[1], a[2], dx / l, dy / l, dz / l, l, wide, grown, 0.03 * (rand(seed, 6) * 2.0 - 1.0), alpha, seed);
        }
    }

    /** The sky cracked round the fist, from one end of it to the other, {@code grown} of the way; {@code stands} of it there. */
    private static void web(TremorHaki haki, Glass glass, double[] fist, double[] on, double sky, double grown, double stands, double t, double time, int seed) {
        double flat = 0.62 + 0.9 * TremorArt.ramp(t, TremorScenes.END_STRIKES - 1.0, TremorScenes.END_STRIKES + 14.0);
        double lit = stands * (0.66 + 0.34 * TremorScenes.notched(t));
        double[] steps = {0.0, 0.08, 0.17, 0.28, 0.41, 0.56, 0.76, 1.0};
        for (int i = 0; i < SPOKES; i++) {
            int own = seed + 7400 + i * 41;
            double head = Math.min(1.0, grown * (0.85 + 0.35 * rand(own, 1)) + (grown > 0.98 ? 0.2 : 0.0));
            for (int k = 0; k + 1 < steps.length && head > steps[k]; k++) {
                double wide = 0.5 + 3.4 * steps[k + 1];
                between(glass, spoke(fist, on, sky, i, steps[k], flat, seed), spoke(fist, on, sky, i, steps[k + 1], flat, seed), wide, 1.0, lit * Math.min(1.0, (head - steps[k]) / (steps[k + 1] - steps[k])), own + k); // (a stretch at a time, out of nothing)
            }
            for (int k = 0; k < THREADS.length; k++) { // and across, from this one to the next
                double f = THREADS[k] + 0.07 * (rand(own, 10 + k) - 0.5);
                double g = (head - f) / 0.14;
                if (g > 0.0 && rand(own, 20 + k) < 0.86) {
                    double next = THREADS[k] + 0.07 * (rand(seed + 7400 + (i + 1) % SPOKES * 41, 10 + k) - 0.5);
                    between(glass, spoke(fist, on, sky, i, f, flat, seed), spoke(fist, on, sky, i + 1, next, flat, seed), 0.4 + 2.6 * f, 1.0, lit * 0.85 * Math.min(1.0, g), own + 60 + k);
                }
            }
        }
        int many = 3 + (int) Math.round(11.0 * grown);
        for (int i = 0; i < many; i++) { // the will's lightning runs along them, a stretch at a time
            int beat = (int) Math.floor(time / 5.0 + i * 0.37);
            int own = seed + 8200 + i * 53 + beat * 17;
            int which = (int) (rand(own, 1) * SPOKES);
            double a = grown * 0.75 * rand(own, 2);
            double b = Math.min(grown, a + 0.22 + 0.22 * rand(own, 3));
            if (b - a > 0.08) {
                double[] p = spoke(fist, on, sky, which, a, flat, seed);
                double[] q = spoke(fist, on, sky, which, (a + b) * 0.5, flat, seed);
                double[] r = spoke(fist, on, sky, which, b, flat, seed);
                haki.strike(p[0], p[1], p[2], q[0], q[1], q[2], 0.08 + 0.34 * b, stands, time + i * 1.9, own);
                haki.strike(q[0], q[1], q[2], r[0], r[1], r[2], 0.08 + 0.34 * b, stands, time + i * 1.9, own + 7);
            }
        }
    }

    /** The air gives way before the fall: fronts of it standing off the fist, wider the farther up they have been left. */
    private static void plunge(Glass glass, double[] fist, double k, double t, int seed) {
        for (int i = 0; i < 4; i++) {
            double gone = (t * 0.22 + i * 0.25) % 1.0;
            double r = 0.5 + 2.9 * gone;
            TremorArt.ring(glass, fist[0], fist[1] - 0.5 + 5.2 * gone, fist[2], 0.0, -1.0, 0.0, r, r * 0.55, 1.4 * r * 0.55, 0.75 * k * Math.sin(Math.PI * Math.min(1.0, gone + 0.12)), seed + 90 + i);
        }
    }

    /**
     * The fist in the air over them all: it goes in like a pane, {@code age} ticks ago, and with every notch it is pressed on by
     * ({@link TremorScenes#PRESSES}) the pane is wider and bent deeper round it, a shock goes out over the land, and the cracks come down farther
     * toward the ground ({@code meets} under it).
     */
    private static void met(TremorHaki haki, Glass glass, double[] fist, double[] on, double meets, double age, double time, int seed) {
        double holds = TremorScenes.END_BREAKS - TremorScenes.END_STRIKES;
        if (age < 0.0 || age > holds + 8.0) {
            return;
        }
        double done = TremorScenes.notched(age + TremorScenes.END_STRIKES);
        double stays = 1.0 - TremorArt.ramp(age, holds, holds + 5.0);
        double tight = age < holds ? (0.04 + 0.10 * done) * Math.sin(age * 9.0) : 0.0;
        boolean gone = age >= holds; // (the air is where it broke; the fist is through it)
        double x = gone ? on[0] : fist[0];
        double z = gone ? on[2] : fist[2];
        double y = gone ? on[1] + meets - TremorScenes.depth(meets) - FIST : fist[1] - 0.25;
        double wide = Math.min(1.0, 0.3 + meets / TremorScenes.END_MEETS);
        double off = Math.sqrt(x * x + y * y + z * z);
        double near = 0.34 + 0.66 * TremorArt.ramp(off, 6.0, 30.0); // (close by, the light leaves whoever is in it to be seen)
        for (int i = 0; i < TremorScenes.PRESSES.length; i++) {
            double since = age - TremorScenes.PRESSES[i];
            if (since < 0.0 || since > 16.0) {
                continue;
            }
            TremorArt.burst(haki, glass, x, y, z, (3.0 + 0.7 * i) * near, 9.0, since, seed + 11 + i * 5);
            TremorArt.flash(glass, x, y, z, (1.6 + 0.35 * i + 0.5 * since) * near, 1.0 - TremorArt.ramp(since, 0.5, 5.0), seed + i * 3 + (int) since);
            double out = (14.0 + 5.0 * i) * wide * TremorArt.snap(since + 0.5, 15.0);
            TremorArt.ring(glass, x, y - 0.4, z, 0.0, 1.0, 0.0, out, out * 0.30, out * 0.10, 0.85 * (1.0 - TremorArt.ramp(since, 4.0, 15.0)), seed + 60 + i * 7);
        }
        double across = 9.0;
        for (int i = 1; i < TremorScenes.PRESSES.length; i++) {
            across += 3.6 * TremorArt.snap(Math.max(0.0, age - TremorScenes.PRESSES[i]), 3.0);
        }
        for (int i = 2; i >= 0; i--) {
            double r = across * wide * (1.0 - 0.27 * i) * TremorArt.snap(age + 0.7, 2.6);
            TremorArt.web(glass, (seed + i) % 3, x, y + tight - (0.5 + 1.3 * done) * i, z, 0.0, -1.0, 0.0, r, r * (0.20 + 0.16 * done - 0.05 * i), seed * 0.9 + i * 1.3, (1.0 - 0.28 * i) * stays);
        }
        TremorArt.light(glass, Glass.WHITE, x, y - 0.6, z, (2.2 + 4.4 * done) * near, (0.45 + 0.45 * near) * stays);
        for (int i = 0; i < 7; i++) { // down toward the land, farther with every notch
            int own = seed + 9300 + i * 47;
            double a = (i + 0.7 * rand(own, 1)) * TURN / 7.0;
            double f = meets * (0.10 + 0.42 * rand(own, 2));
            double grown = Math.min(0.92, Math.max(0.0, done - 0.12) * (0.75 + 0.35 * rand(own, 3)));
            if (grown > 0.02) {
                double[] from = {x, y, z};
                between(glass, from, new double[] {x + Math.cos(a) * f, on[1], z + Math.sin(a) * f}, 1.0 + 1.1 * done, grown, stays, own);
            }
        }
        int bolts = 7 + (int) Math.round(9.0 * done);
        for (int i = 0; i < bolts; i++) {
            int own = seed + 9100 + i * 29 + (int) Math.floor(time * 0.34) * 5;
            double a = (i + rand(own, 1)) * TURN / bolts;
            double f = (5.0 + 10.0 * rand(own, 2)) * (1.0 + 0.9 * done);
            double to = i % 4 == 3 && done > 0.45 ? on[1] + 0.3 : y + (rand(own, 3) - 0.55) * f * 0.8; // (the last of them reach the ground)
            double from = 0.2 + 0.5 * rand(own, 4);
            haki.strike(x + Math.cos(a) * from, y - 0.25, z + Math.sin(a) * from, x + Math.cos(a) * f, Math.max(on[1] + 0.3, to), z + Math.sin(a) * f, Math.min(0.5, 0.05 + 0.011 * off), stays, time + i, own);
        }
    }

    /** All of it down: the blow through the air to the ground, the dome of it going out over the land, and the sky in pieces. */
    private static void down(TremorHaki haki, Glass glass, double[] on, double sky, double age, double time, int seed) {
        double x = on[0];
        double floor = on[1];
        double z = on[2];
        double meets = meets(sky, on);
        double from = floor + meets;
        if (age < 30.0) {
            TremorArt.shock(glass, x, from, z, 0.0, -1.0, 0.0, meets, meets / TremorScenes.END_FLIES, TremorClock.END_SIZE * 0.55, age, seed);
            double there = 1.0 - TremorArt.ramp(age, 12.0, 26.0);
            for (int i = 0; i < 9; i++) { // out of the broken sky into the ground, blow after blow
                int own = seed + 9700 + i * 43 + (int) Math.floor(age / 4.0) * 19;
                double a = (i + rand(own, 1)) * TURN / 9.0;
                double f = TremorClock.END_SIZE * (0.25 + 1.15 * rand(own, 2));
                double b = a + 0.5 * (rand(own, 3) - 0.5);
                haki.strike(x + Math.cos(b) * f * 0.7, Math.min(sky, floor + 24.0 + 14.0 * rand(own, 4)), z + Math.sin(b) * f * 0.7, x + Math.cos(a) * f, floor + 0.2, z + Math.sin(a) * f, 0.5, there * (1.0 - 0.4 * (age % 4.0) / 4.0),
                    time + i, own);
            }
        }
        for (int i = 0; i < 2; i++) {
            double since = age - 2.0 - 5.0 * i;
            if (since > 0.0 && since < 22.0) {
                dome(glass, x, floor, z, (44.0 - 12.0 * i) * TremorArt.snap(since, 24.0), (0.85 - 0.25 * i) * (1.0 - TremorArt.ramp(since, 7.0, 22.0)), seed + 300 + i * 11);
            }
        }
        for (int i = 0; i < PIECES; i++) { // from where the cracks were, the nearest first
            int own = seed + 10400 + i * 31;
            double f = 0.05 + 0.95 * Math.pow(rand(own, 1), 0.9);
            double since = age - 14.0 * f * rand(own, 8) - 4.0 * f;
            if (since <= 0.0) {
                continue;
            }
            double[] p = spoke(new double[] {x, from + 0.6 * (sky - from), z}, on, sky, (int) (rand(own, 2) * SPOKES), f, 0.62, seed);
            double a = rand(own, 3) * TURN;
            double out = (0.1 + 0.25 * rand(own, 4)) * since;
            double py = p[1] - (0.20 + 0.45 * rand(own, 5)) * since - 0.010 * since * since; // (they come down past whoever broke it)
            if (py > floor + 0.2) {
                double size = (0.9 + 4.2 * Math.pow(rand(own, 6), 2.0)) * (0.6 + 0.9 * f);
                TremorArt.shard(glass, p[0] + Math.cos(a) * out, py, p[2] + Math.sin(a) * out, size, since * (0.10 + 0.13 * rand(own, 7)), Math.min(1.0, since / 2.0) * (1.0 - TremorArt.ramp(since, 66.0, 86.0)), own);
            }
        }
    }

    /** The dome of the shock over the land, {@code r} from its middle: bands of it, one over the other, thinner toward its top. */
    private static void dome(Glass glass, double x, double floor, double z, double r, double alpha, int seed) {
        double[] over = {0.0, 0.30, 0.62, 0.96, 1.30};
        for (int i = 0; i + 1 < over.length; i++) {
            double edge = r * Math.cos(over[i]);
            double in = r * Math.cos(over[i + 1]);
            TremorArt.ring(glass, x, floor + r * Math.sin(over[i]), z, 0.0, 1.0, 0.0, edge, edge - in, -r * (Math.sin(over[i + 1]) - Math.sin(over[i])), alpha * (1.0 - 0.17 * i), seed + i);
        }
    }
}
