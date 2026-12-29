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

/**
 * The Magu Magu no Mi's magma: a glowing melt with a crust of dark plates that crack, close as they cool and break where it is struck. What
 * is solid of it is lava rock ({@link LavaRock}: the fists, the hound, what is flung out of a burst), what burns is Black Leg's chunky fire
 * (FireMesh.puff), its smoke solid billows that shrink away (MeigoArt.smoke), and what lies on the ground takes the ground's shape and crusts
 * over ({@link #pool}). Pure: every point relative to the eye, every quad into a {@link FireMesh.Sink}, so the previews draw it exactly as
 * the game does; alpha blended and depth tested (client/magu/MaguFx), never additive.
 */
public final class MaguArt {
    private MaguArt() {
    }

    /** Magma by heat: black crust, dark red-brown crust, deep red, red, red-orange, orange, yellow-orange, yellow-white. */
    public static final int[] MAGMA = {0x120604, 0x2E0C06, 0x6A1406, 0xB0220A, 0xE04A10, 0xFF7A1A, 0xFFB43A, 0xFFF0A8};
    public static final int GLOW = 0xFF6A14;
    static final int SOOT = 0x1B1210;
    private static final double TURN = Math.PI * 2.0;

    static double clamp(double v) {
        return v < 0.0 ? 0.0 : v > 1.0 ? 1.0 : v;
    }

    static double ease(double t) {
        double u = clamp(t);
        return 1.0 - (1.0 - u) * (1.0 - u);
    }

    static double smooth(double v) {
        double t = clamp(v);
        return t * t * (3.0 - 2.0 * t);
    }

    static double rand(int seed, int i) {
        return FireMesh.rand(seed, i);
    }

    /** The melt's colour at {@code heat} (0 nearly set, 1 white-hot), smooth between the bands. */
    static int melt(double heat) {
        double h = 1.0 + clamp(heat) * 5.999;
        int k = (int) h;
        return FireMesh.mix(MAGMA[k], MAGMA[Math.min(7, k + 1)], h - k);
    }

    /** One lump of magma (FireMesh.lump in {@link #MAGMA}). */
    public static void lump(FireMesh.Sink sink, double x, double y, double z, double r, double vx, double vy, double vz, double stretch, double heat,
                            double alpha, double time, int seed) {
        FireMesh.palette(MAGMA);
        FireMesh.lump(sink, x, y, z, r, vx, vy, vz, stretch, heat, 1.0, alpha, time, seed);
        FireMesh.palette(FireMesh.BAND);
    }

    /** The melt under plates of rock (LavaRock's, laid on it) and the drops of it: with little crust of its own, which would only be drawn twice. */
    static void melt(FireMesh.Sink sink, double x, double y, double z, double r, double vx, double vy, double vz, double stretch, double heat, double time, int seed) {
        FireMesh.palette(MAGMA);
        FireMesh.lump(sink, x, y, z, r, vx, vy, vz, stretch, heat, 0.3, 1.0, time, seed);
        FireMesh.palette(FireMesh.BAND);
    }

    /** Under this share of its distance a puff's edge line is thinner than a pixel, and left out: it takes as many faces as half the puff. */
    private static final double LINED = 0.055;

    /** One puff of the melt's fire (FireMesh.puff), its edge drawn where it is large enough to be seen. */
    static void fire(FireMesh.Sink sink, double x, double y, double z, double r, double vx, double vy, double vz, double stretch, double tongues, double heat, double rim,
                     boolean line, double alpha, double time, int seed) {
        FireMesh.puff(sink, x, y, z, r, vx, vy, vz, stretch, tongues, heat, rim, line && r > LINED * away(x, y, z), alpha, time, seed);
    }

    // ------------------------------------------------------------------------------------------------------ embers

    /** Embers thrown up round ({@code x}, {@code y}, {@code z}), {@code reach} blocks wide: up fast, then drifting and winking out. */
    static void embers(FireMesh.Sink sink, double x, double y, double z, double reach, double lift, int count, double age, double life, int seed) {
        int n = (int) Math.max(2, count * FireMesh.quality);
        for (int i = 0; i < n; i++) {
            int s = seed * 17 + i;
            double own = life * (0.5 + 0.5 * rand(s, 1));
            double t = age - 2.0 * rand(s, 2);
            if (t <= 0.0 || t >= own) {
                continue;
            }
            double a = TURN * rand(s, 3) + 0.25 * Math.sin(t * 0.3 + i);
            double out = reach * (0.25 + 0.75 * rand(s, 4)) * (1.0 - Math.exp(-0.14 * t));
            double up = lift * (0.4 + 0.6 * rand(s, 5)) * (1.0 - Math.exp(-0.09 * t)) + 0.015 * t;
            double wink = 0.55 + 0.45 * Math.sin(t * (0.9 + rand(s, 6)) + i);
            double left = clamp((own - t) / (own * 0.4));
            double size = (0.035 + 0.04 * rand(s, 7)) * (0.5 + 0.5 * left) * (1.0 + 0.1 * reach);
            double px = x + Math.cos(a) * out;
            double py = y + up;
            double pz = z + Math.sin(a) * out;
            spark(sink, px, py, pz, size, melt(0.62 + 0.38 * wink), left);
        }
    }

    /** A square of light turned to the eye. */
    private static void spark(FireMesh.Sink sink, double x, double y, double z, double size, int rgb, double alpha) {
        double l = Math.max(1.0E-6, Math.sqrt(x * x + y * y + z * z));
        double h = Math.max(1.0E-6, Math.sqrt(x * x + z * z));
        double s = Math.max(size, 0.0016 * l);
        double rx = -z / h * s;
        double rz = x / h * s;
        double ux = -x * y / (l * h) * s;
        double uy = h / l * s;
        double uz = -z * y / (l * h) * s;
        int c = FireMesh.argb(alpha, rgb);
        FireMesh.quad(sink, x - rx, y, z - rz, c, x + ux, y + uy, z + uz, c, x + rx, y, z + rz, c, x - ux, y - uy, z - uz, c);
    }

    // ------------------------------------------------------------------------------------------------------ the fist

    /**
     * A fist of magma at ({@code x}, {@code y}, {@code z}) going ({@code ux}, {@code uy}, {@code uz}) (unit), {@code size} from its middle to its
     * knuckles: lava rock ({@link LavaRock#FIST}), Black Leg's chunky fire torn back off its wrist as far as {@code trail} blocks, solid smoke
     * behind the fire, pieces of it falling away.
     */
    public static void fist(FireMesh.Sink sink, double x, double y, double z, double ux, double uy, double uz, double size, double time, int seed) {
        fist(sink, x, y, z, ux, uy, uz, size, time, seed, Double.MAX_VALUE);
    }

    public static void fist(FireMesh.Sink sink, double x, double y, double z, double ux, double uy, double uz, double size, double time, int seed, double trail) {
        size = Math.min(size, away(x, y, z) * 0.36); // off one's own hand it opens to its full size as it flies, never a wall of rock before the eye
        FireMesh.shell(sink, x, y, z, size * 1.8, GLOW, 0.2, 0.0);
        LavaRock.fist(sink, x, y, z, ux, uy, uz, size, 0.74 + 0.05 * Math.sin(time * 0.8), time);
        tail(sink, x, y, z, ux, uy, uz, size, 13, trail, time, seed);
    }

    private static double away(double x, double y, double z) {
        return Math.sqrt(x * x + y * y + z * z);
    }

    /** The share of its pieces an effect at (x, y, z) off the eye is drawn with: all of them near, fewer far off and on a slower machine. */
    private static double many(double x, double y, double z) {
        return Math.min(1.0, FireMesh.quality + 0.2) * Math.max(0.55, Math.min(1.0, 1.25 - 0.018 * away(x, y, z)));
    }

    /** How large a piece {@code r} from its middle may be at (x, y, z) off the eye: whatever flies past the eye never covers the view. */
    private static double near(double x, double y, double z, double r) {
        double d = away(x, y, z);
        return Math.min(r, 0.2 * d) * smooth((d - 0.5) / 0.6);
    }

    private static final double[] B = new double[6];

    /** What a flying fist leaves behind it: {@code puffs} of fire, each smaller and redder than the one before, then the smoke of them. */
    private static void tail(FireMesh.Sink sink, double x, double y, double z, double ux, double uy, double uz, double size, int puffs, double trail, double time, int seed) {
        FireMesh.basis(ux, uy, uz, B);
        int n = (int) Math.max(6, puffs * Math.min(1.0, FireMesh.quality + 0.25));
        double roll = time * 0.55;
        double far = 0.0;
        for (int k = 0; k < n; k++) {
            double t = (double) k / n;
            double d = size * (1.0 + 0.30 * k + 0.12 * Math.sin(time * 1.1 + k * 2.1));
            if (d + size * 0.6 > trail) {
                return;
            }
            far = d;
            double off = size * (0.42 - 0.12 * t);
            double a = k * 2.4 + roll;
            double px = x - ux * d + (B[0] * Math.cos(a) + B[3] * Math.sin(a)) * off;
            double py = y - uy * d + (B[1] * Math.cos(a) + B[4] * Math.sin(a)) * off;
            double pz = z - uz * d + (B[2] * Math.cos(a) + B[5] * Math.sin(a)) * off;
            double r = size * (0.46 - 0.26 * t) * (0.8 + 0.4 * rand(seed, 50 + k));
            fire(sink, px, py, pz, Math.min(r, 0.1 * away(px, py, pz)), ux, uy, uz, 1.1 + 0.5 * t, 0.85, 0.80 - 0.5 * t, 0.4, true, 1.0, time * 1.4, seed + 70 + k);
        }
        for (int k = 0; k < 4; k++) {
            double turn = time / 7.0 + k * 0.25;
            int s = seed + 90 + k * 3 + 7 * (int) turn;
            double t = turn - Math.floor(turn);
            double d = far + size * (0.2 + 2.6 * t);
            if (d + size > trail) {
                continue;
            }
            double a = TURN * rand(s, 1);
            double off = size * 0.4 * rand(s, 2);
            MeigoArt.smoke(sink, x - ux * d + B[0] * Math.cos(a) * off + B[3] * Math.sin(a) * off, y - uy * d + B[1] * Math.cos(a) * off + B[4] * Math.sin(a) * off + size * 0.4 * t,
                z - uz * d + B[2] * Math.cos(a) * off + B[5] * Math.sin(a) * off, size * (0.34 + 0.24 * t) * smooth(t * 5.0), 0.05 + 0.95 * t, 0.9, time, s);
        }
        // pieces of it falling away
        for (int k = 0; k < 3; k++) {
            double turn = time / 9.0 + k / 3.0;
            int s = seed + 130 + 5 * k + 11 * (int) turn;
            double t = turn - Math.floor(turn);
            double d = size * (0.7 + 3.4 * t);
            if (d + size * 0.3 > trail) {
                continue;
            }
            LavaRock.chunk(sink, x - ux * d + B[0] * size * 0.6 * (rand(s, 1) - 0.5), y - uy * d - size * 0.45 - 1.1 * t * t, z - uz * d + B[2] * size * 0.6 * (rand(s, 2) - 0.5),
                size * (0.07 + 0.08 * rand(s, 3)) * (1.0 - 0.6 * t), time * 0.6 + k, 0.86 - 0.4 * t, 0.7, 1.0, time, s);
        }
    }

    // ------------------------------------------------------------------------------------------------------ magma bursting

    /** How long a burst of {@code radius} lasts (its smoke settling). */
    public static double burstLife(double radius) {
        return 28.0 + radius * 2.0;
    }

    /** A burst on the ground. */
    public static void burst(FireMesh.Sink sink, double x, double y, double z, double radius, double strength, double age, int seed) {
        burst(sink, x, y, z, radius, strength, age, seed, y);
    }

    private static final double[] WAY = new double[3];

    /** The {@code k}th of {@code n} ways out of a burst: up and out in half a ball over the ground, every way alike in midair. */
    private static void out(int k, int n, boolean ground, int seed) {
        double a = 2.399963 * k + TURN * rand(seed, 200);
        double up = ground ? 0.06 + 0.94 * (k + 0.5 * rand(seed, 210 + k)) / n : 1.0 - 2.0 * (k + 0.5) / n;
        double flat = Math.sqrt(Math.max(0.0, 1.0 - up * up));
        WAY[0] = Math.cos(a) * flat;
        WAY[1] = up;
        WAY[2] = Math.sin(a) * flat;
    }

    /**
     * Magma bursting at ({@code x}, {@code y}, {@code z}) ({@code radius} blocks, {@code strength} 0 to 1): a flash and a ring of shock, chunky
     * fire rolling out and up, lava rock flung out of it that tumbles, sets black and lands on {@code floor} (the ground's height; far under it
     * in midair: then every way alike), solid smoke billowing up out of the fire and shrinking away, embers climbing.
     */
    public static void burst(FireMesh.Sink sink, double x, double y, double z, double radius, double strength, double age, int seed, double floor) {
        double life = burstLife(radius);
        if (age < 0.0 || age > life) {
            return;
        }
        double rr = Math.max(0.6, radius);
        boolean ground = y - floor < 1.2 + 0.4 * rr;
        double many = many(x, y, z);
        if (age < 8.0) {
            double u = age / 8.0;
            FireMesh.shell(sink, x, y, z, rr * (0.3 + 0.35 * ease(u * 2.0)), 0xFFF6D0, clamp(1.0 - age / 3.0), 0.0);
            FireMesh.shell(sink, x, y, z, rr * (0.7 + 0.6 * ease(u)), GLOW, 0.45 * (1.0 - u), 0.0);
            FireMesh.ring(sink, x, ground ? floor + 0.35 + 0.1 * rr : y, z, 0, 1, 0, rr * (0.3 + 1.3 * ease(u)), 0.2 + 0.05 * rr, 0.1 * rr, 0xFFD28A, 0.85 * (1.0 - u));
        }
        // the smoke first, behind the fire it comes of; none of it where one's own eyes are in the middle of the burst
        double eye = smooth((away(x, y, z) - 1.7) / 1.5);
        int puffs = eye <= 0.0 ? 0 : (int) Math.max(4, Math.min(12, 4 + 1.2 * rr) * many);
        for (int k = 0; k < puffs; k++) {
            out(k, puffs, ground, seed + 60);
            double t = (age - 2.0 - 3.5 * rand(seed, 400 + k)) / (life - 5.6 - 8.0 * rand(seed, 420 + k));
            if (t <= 0.0 || t >= 1.0) {
                continue;
            }
            double far = rr * (0.25 + 0.6 * rand(seed, 440 + k)) * ease(t * 2.2);
            double r = rr * (0.17 + 0.13 * rand(seed, 460 + k)) * (0.4 + 0.6 * ease(t * 3.0)) * (1.0 + 0.3 * t);
            double py = Math.max(floor + r * 0.5, y + WAY[1] * far + rr * 0.8 * t);
            MeigoArt.smoke(sink, x + WAY[0] * far, py, z + WAY[2] * far, near(x + WAY[0] * far, py, z + WAY[2] * far, r * eye), t, 0.95, age, seed + 70 + k);
        }
        int fires = (int) Math.max(8, Math.min(28, 6 + 2.8 * rr) * many);
        for (int k = 0; k < fires; k++) {
            out(k, fires, ground, seed);
            double own = 8.0 + 4.0 * rand(seed, 480 + k) + 0.3 * rr;
            double t = (age - 0.8 * rand(seed, 500 + k)) / own;
            if (t <= 0.0 || t >= 1.0) {
                continue;
            }
            double wide = rand(seed, 520 + k); // (the farther out, the redder)
            double far = rr * (0.15 + 0.85 * wide) * ease(t * 1.5);
            double r = rr * (0.12 + 0.12 * rand(seed, 540 + k)) * (1.15 - 0.4 * wide) * (0.45 + 0.55 * ease(t * 3.0)) * (1.0 - smooth((t - 0.45) / 0.55));
            double py = Math.max(floor + r * 0.4, y + WAY[1] * far * 1.1 + rr * 0.3 * t * t);
            r = Math.min(r, (0.07 + 0.085 * eye) * away(x + WAY[0] * far, py, z + WAY[2] * far));
            fire(sink, x + WAY[0] * far, py, z + WAY[2] * far, r, WAY[0], WAY[1] + 0.4 * t, WAY[2], 0.9 * (1.0 - t), 0.9, 0.86 - 0.36 * wide - 0.5 * t, 0.4, true, 1.0, age, seed + 20 + k);
        }
        stones(sink, x, y, z, (int) (4 + 1.9 * rr), rr, 0.16 + 0.05 * Math.min(8.0, rr) * (0.7 + 0.3 * strength), (0.12 + 0.045 * rr) * (0.8 + 0.4 * strength), age, life, ground ? floor : -1.0E9, seed + 90);
        embers(sink, x, y + 0.2, z, rr * 1.1, rr * 0.9 + 1.0, (int) (8 + 2.0 * rr), age, life * 0.8, seed);
    }

    /**
     * Lava rock flung up and out round ({@code x}, {@code y}, {@code z}), {@code fast} blocks a tick, the largest {@code big} from its middle:
     * each tumbles on its own arc to about {@code reach} blocks out, melt at first and black by the time it lies on {@code floor}, where it
     * crumbles; none under it.
     */
    static void stones(FireMesh.Sink sink, double x, double y, double z, int count, double reach, double fast, double big, double age, double life, double floor, int seed) {
        int n = (int) Math.max(3, Math.min(18, count) * Math.min(1.0, FireMesh.quality + 0.2));
        for (int k = 0; k < n; k++) {
            int s = seed * 13 + k;
            double a = TURN * (k + 0.8 * (rand(s, 1) - 0.5)) / n;
            double up = fast * (0.75 + 0.6 * rand(s, 2));
            double flight = 2.0 * up / FALL;
            double along = reach * (0.45 + 0.75 * rand(s, 3)) / Math.max(4.0, flight);
            double t = age - 0.6 * rand(s, 4);
            if (t <= 0.0) {
                continue;
            }
            double r = big * (0.4 + 0.6 * rand(s, 5));
            double low = floor + r * 0.6;
            double lands = (up + Math.sqrt(Math.max(0.0, up * up + 2.0 * FALL * (y - low)))) / FALL;
            double fly = Math.min(t, lands);
            double left = 1.0 - smooth((t - lands - 2.0) / 7.0);
            left = Math.min(left, 1.0 - smooth((age - life + 6.0) / 6.0));
            double py = Math.max(low, y + up * fly - 0.5 * FALL * fly * fly);
            LavaRock.chunk(sink, x + Math.cos(a) * along * fly, py, z + Math.sin(a) * along * fly, near(x + Math.cos(a) * along * fly, py, z + Math.sin(a) * along * fly, r * left), fly * (0.25 + 0.3 * rand(s, 6)), 0.95 - 0.62 * clamp(t / 20.0), 0.45 + 0.5 * clamp(t / 6.0), 1.0, age, s);
        }
    }

    /** How fast thrown rock falls (blocks a tick, a tick). */
    static final double FALL = 0.05;

    // ------------------------------------------------------------------------------------------------------ burning ground

    private static final double[] Q = new double[6 * 3];

    private static void four(FireMesh.Sink sink, double[] p, int a, int b, int c, int d, int ca, int cb, int cc, int cd) {
        FireMesh.quad(sink, p[a * 3], p[a * 3 + 1], p[a * 3 + 2], ca, p[b * 3], p[b * 3 + 1], p[b * 3 + 2], cb, p[c * 3], p[c * 3 + 1], p[c * 3 + 2], cc,
            p[d * 3], p[d * 3 + 1], p[d * 3 + 2], cd);
    }

    /** A pool's corners: its middle, then so many rings of so many each. */
    public static final int POOL_RINGS = 4;

    /** How many corners go round a pool of {@code radius}. */
    public static int poolSpokes(double radius) {
        return radius <= 2.0 ? 10 : radius <= 5.0 ? 14 : 20;
    }

    /** How many places {@link #pool} asks the ground's height at. */
    public static int poolPlaces(double radius) {
        return 1 + POOL_RINGS * poolSpokes(radius);
    }

    /** Where a pool's {@code k}th place lies: {angle, distance} (blocks), its edge uneven. */
    public static double[] poolPlace(int seed, int k, double radius) {
        if (k == 0) {
            return new double[] {0.0, 0.0};
        }
        int n = poolSpokes(radius);
        int ring = (k - 1) / n;
        int spoke = (k - 1) % n;
        double a = TURN * (spoke + (ring % 2) * 0.5) / n;
        return new double[] {a, rim(seed, a, radius) * SPREAD[ring]};
    }

    /** How far out a pool of {@code radius} reaches at the angle {@code a}: its edge is uneven. */
    private static double rim(int seed, double a, double radius) {
        return radius * (0.88 + 0.18 * FireMesh.noise(Math.cos(a) * 1.3, Math.sin(a) * 1.3, 0.5, seed));
    }

    private static final double[] SPREAD = {0.36, 0.68, 0.94, 1.09};
    private static final double[] POOL = new double[(1 + POOL_RINGS * 20) * 3];
    private static final int[] POOL_C = new int[1 + POOL_RINGS * 20];

    /** A pool on level ground. */
    public static void pool(FireMesh.Sink sink, double x, double y, double z, double radius, double age, double life, int seed) {
        pool(sink, x, y, z, radius, age, life, seed, null);
    }

    /**
     * Molten ground at ({@code x}, {@code y}, {@code z}), {@code radius} blocks: thick, brighter where it wells up, lying on the ground as it
     * is ({@code heights} off {@code y} at every {@link #poolPlace}; not a number: no ground there; null: level), the ground charred round it. Plates of crust drift
     * on it, sinking and forming again; as it cools they grow until only the cracks between them glow, then those go out. Bubbles swell and
     * burst, flames lick along its edge, embers climb.
     */
    public static void pool(FireMesh.Sink sink, double x, double y, double z, double radius, double age, double life, int seed, double[] heights) {
        if (age < 0.0 || age > life) {
            return;
        }
        double grow = 0.25 + 0.75 * ease(age / 6.0);
        double cool = clamp((age - life * 0.5) / (life * 0.42));
        double fade = clamp((life - age) / 10.0);
        int n = poolSpokes(radius);
        int places = 1 + POOL_RINGS * n;
        for (int k = 0; k < places; k++) {
            double[] p = place(seed, k, radius);
            int ring = k == 0 ? -1 : (k - 1) / n;
            double h = heights == null || k >= heights.length ? 0.0 : heights[k];
            double px = Math.cos(p[0]) * p[1] * grow;
            double pz = Math.sin(p[0]) * p[1] * grow;
            // it lies thick: highest in its middle, rounding off to the ground at its rim
            double thick = ring >= 2 ? 0.0 : (0.1 + 0.035 * FireMesh.noise(px * 0.9, pz * 0.9, age * 0.06, seed)) * (ring == 1 ? 0.75 : 1.0) * fade;
            POOL[k * 3] = x + px;
            POOL[k * 3 + 1] = y + h + 0.025 + thick - (ring == 3 ? 0.012 : 0.0);
            POOL[k * 3 + 2] = z + pz;
            double wells = FireMesh.noise(px * 0.8 + age * 0.02, pz * 0.8, age * 0.045, seed + 1);
            double heat = ring == 3 ? 0.0 : (ring == 2 ? 0.34 : 0.66) + 0.24 * wells - 0.62 * cool;
            POOL_C[k] = ring == 3 ? FireMesh.argb(0.0, SOOT) : FireMesh.argb(fade, melt(heat));
        }
        for (int i = 0; i < n; i++) {
            int j = (i + 1) % n;
            face(sink, 0, 1 + i, 1 + j, 1 + j);
            for (int ring = 0; ring < POOL_RINGS - 1; ring++) {
                int in = 1 + ring * n;
                int out = in + n;
                // every other ring is turned by half a step: two triangles a corner
                int shift = ring % 2 == 0 ? 0 : 1;
                if (shift == 0) {
                    edge(sink, in + i, out + i, in + j, ring, fade);
                    edge(sink, out + i, out + j, in + j, ring, fade);
                } else {
                    edge(sink, in + i, out + j, in + j, ring, fade);
                    edge(sink, in + i, out + i, out + j, ring, fade);
                }
            }
        }
        crust(sink, x, y, z, radius, grow, age, cool, fade, seed, heights);
        if (cool < 0.8) {
            bubbles(sink, x, y, z, radius * grow, age, 1.0 - cool, seed, heights);
        }
        // fire along its edge
        int licks = (int) Math.max(3, Math.min(9, 3 + radius * 1.4) * FireMesh.quality);
        double burns = clamp(1.3 - 1.7 * cool) * clamp(age / 4.0);
        for (int k = 0; k < licks && burns > 0.0; k++) {
            double turn = (age * 0.045 + rand(seed, 120 + k)) % 1.0;
            int round = (int) (age * 0.045 + rand(seed, 120 + k));
            int s = seed * 23 + k * 5 + round;
            double a = TURN * rand(s, 1);
            double d = radius * grow * (0.6 + 0.34 * rand(s, 2));
            double h = height(seed, a, d / grow, radius, heights);
            if (Double.isNaN(h)) {
                continue;
            }
            double up = Math.sin(Math.PI * turn) * burns;
            double r = (0.13 + 0.11 * rand(s, 3)) * (0.7 + 0.11 * radius) * up;
            fire(sink, x + Math.cos(a) * d, y + h + r * (0.5 + 1.4 * turn), z + Math.sin(a) * d, r, 0, 1, 0, 1.2, 0.8, 0.76 - 0.4 * turn, 0.4, true, 1.0, age, s);
        }
        for (int k = 0; k < 3; k++) {
            double turn = (age * 0.03 + k / 3.0 + rand(seed, 140)) % 1.0;
            int s = seed * 29 + k + 7 * (int) (age * 0.03 + k / 3.0 + rand(seed, 140));
            embers(sink, x, y + 0.1, z, radius * 0.9, 1.6, (int) (2 + radius), turn * 26.0, 26.0, s);
        }
        double steam = clamp(age / 8.0) * (1.0 - 0.5 * cool) * fade;
        for (int k = 0; k < 2; k++) {
            double turn = age / 30.0 + k * 0.5;
            int s = seed + 160 + k + 5 * (int) turn;
            double t = turn - Math.floor(turn);
            double a = TURN * rand(s, 1);
            double d = radius * 0.55 * rand(s, 2);
            MeigoArt.smoke(sink, x + Math.cos(a) * d + 0.3 * t, y + 0.3 + (1.0 + 0.3 * radius) * t, z + Math.sin(a) * d, (0.12 + 0.05 * radius) * (0.4 + 0.9 * t) * smooth(t * 6.0) * steam, 0.16 + 0.84 * t, 0.7 * steam, age, s);
        }
    }

    private static final double[] PLACE = new double[2];

    /** {@link #poolPlace} into the shared pair. */
    private static double[] place(int seed, int k, double radius) {
        if (k == 0) {
            PLACE[0] = 0.0;
            PLACE[1] = 0.0;
            return PLACE;
        }
        int n = poolSpokes(radius);
        int ring = (k - 1) / n;
        double a = TURN * ((k - 1) % n + (ring % 2) * 0.5) / n;
        PLACE[0] = a;
        PLACE[1] = rim(seed, a, radius) * SPREAD[ring];
        return PLACE;
    }

    /** The ground's height at angle {@code a}, {@code d} out, off the pool's own: the nearest place's; not a number: none there. */
    private static double height(int seed, double a, double d, double radius, double[] heights) {
        if (heights == null) {
            return 0.0;
        }
        int n = poolSpokes(radius);
        double share = d / radius;
        int ring = share < 0.16 ? -1 : share < 0.45 ? 0 : share < 0.72 ? 1 : 2;
        int spoke = (int) Math.round(a / TURN * n - (ring % 2) * 0.5);
        int k = ring < 0 ? 0 : 1 + ring * n + (spoke % n + n) % n;
        return k < heights.length ? heights[k] : Double.NaN;
    }

    private static void face(FireMesh.Sink sink, int a, int b, int c, int d) {
        if (Double.isNaN(POOL[a * 3 + 1] + POOL[b * 3 + 1] + POOL[c * 3 + 1])) {
            return;
        }
        four(sink, POOL, a, b, c, d, POOL_C[a], POOL_C[b], POOL_C[c], POOL_C[d]);
    }

    /** A pool's triangle; the outermost ring is the char round it. */
    private static void edge(FireMesh.Sink sink, int a, int b, int c, int ring, double fade) {
        if (Double.isNaN(POOL[a * 3 + 1] + POOL[b * 3 + 1] + POOL[c * 3 + 1])) {
            return;
        }
        if (ring < POOL_RINGS - 2) {
            four(sink, POOL, a, b, c, c, POOL_C[a], POOL_C[b], POOL_C[c], POOL_C[c]);
            return;
        }
        int char0 = FireMesh.argb(0.7 * fade, SOOT);
        int ca = POOL_C[a] >>> 24 == 0 ? POOL_C[a] : char0;
        int cb = POOL_C[b] >>> 24 == 0 ? POOL_C[b] : char0;
        int cc = POOL_C[c] >>> 24 == 0 ? POOL_C[c] : char0;
        four(sink, POOL, a, b, c, c, ca, cb, cc, cc);
    }

    /** The plates of crust on a pool, scattered evenly over it, every one its own ragged shape. */
    private static void crust(FireMesh.Sink sink, double x, double y, double z, double radius, double grow, double age, double cool, double fade, int seed,
                              double[] heights) {
        int count = (int) Math.max(8, Math.min(120, 9 + radius * radius * 2.0) * (0.5 + 0.5 * FireMesh.quality));
        double each = radius * 0.94 * Math.sqrt(1.0 / count) * 1.06;
        for (int k = 0; k < count; k++) {
            int s = seed * 7 + 500 + k;
            double a = k * 2.399963 + 0.04 * Math.sin(age * 0.05 + k);
            double share = Math.sqrt((k + 0.5) / count);
            double d = radius * 0.86 * share;
            double h = height(seed, a, d, radius, heights);
            if (Double.isNaN(h)) {
                continue;
            }
            // it forms and sinks again while the melt is hot, stays once that cools; more of it near the rim
            double breath = 0.5 + 0.5 * Math.sin(age * (0.05 + 0.05 * rand(s, 1)) + TURN * rand(s, 2));
            double lies = clamp(0.18 + 0.5 * share * share + 0.42 * breath * share + 1.1 * cool);
            double size = Math.min(each * (0.35 + 0.65 * lies) * (0.75 + 0.4 * rand(s, 22)), rim(seed, a, radius) * 0.93 - d) * clamp((age - 3.0 * rand(s, 3)) / 6.0);
            if (size < 0.05 || lies < 0.3) {
                continue;
            }
            double cx = x + Math.cos(a) * d * grow;
            double cz = z + Math.sin(a) * d * grow;
            double top = y + h + 0.05 + 0.1 * (1.0 - share * share) * fade + 0.012;
            for (int c = 0; c < 6; c++) {
                double b = TURN * (c + 0.7 * rand(s, 4 + c)) / 6.0;
                double r = size * (0.72 + 0.42 * rand(s, 10 + c));
                Q[c * 3] = cx + Math.cos(b) * r;
                Q[c * 3 + 1] = top + 0.02 * (rand(s, 16 + c) - 0.5);
                Q[c * 3 + 2] = cz + Math.sin(b) * r;
            }
            double shown = fade * clamp((lies - 0.3) * 4.0);
            double tone = rand(s, 23);
            int in = FireMesh.argb(shown, FireMesh.mix(FireMesh.mix(0x3A1810, 0x5A2A1A, tone), FireMesh.mix(0x231411, 0x3A2620, tone), cool));
            int rim = FireMesh.argb(shown, FireMesh.mix(0x5E1A0A, 0x1C0F0C, cool));
            four(sink, Q, 0, 1, 2, 3, rim, in, rim, in);
            four(sink, Q, 0, 3, 4, 5, rim, in, rim, in);
        }
    }

    /** Bubbles swelling on a pool: a dome of the melt that thins, bursts and spits. */
    private static void bubbles(FireMesh.Sink sink, double x, double y, double z, double radius, double age, double heat, int seed, double[] heights) {
        int count = radius > 5.0 ? 7 : 3;
        for (int i = 0; i < count; i++) {
            double turn = age * 0.075 + rand(seed, 40 + i);
            double phase = turn % 1.0;
            int s = seed * 31 + i * 7 + (int) turn;
            double a = TURN * rand(s, 1);
            double d = radius * 0.62 * Math.sqrt(rand(s, 2));
            double h = height(seed, a, d, radius, heights);
            if (Double.isNaN(h)) {
                continue;
            }
            double size = (0.16 + 0.16 * rand(s, 3)) * Math.min(1.7, 0.6 + radius * 0.2);
            double bx = x + Math.cos(a) * d;
            double by = y + h + 0.1;
            double bz = z + Math.sin(a) * d;
            if (phase < 0.72) {
                lump(sink, bx, by, bz, size * smooth(phase / 0.72), 0, 1, 0, 0.0, 0.5 * heat + 0.4, 1.0, age, s);
            } else {
                double t = (phase - 0.72) / 0.075;
                for (int k = 0; k < 4; k++) {
                    double b = TURN * (k + rand(s, 5)) / 4.0;
                    double drop = 0.12 * t - 0.028 * t * t;
                    if (drop > 0.0) {
                        spark(sink, bx + Math.cos(b) * (size + 0.07 * t), by + drop * 1.6, bz + Math.sin(b) * (size + 0.07 * t), size * 0.26, melt(heat), 1.0);
                    }
                }
            }
        }
    }

    // ------------------------------------------------------------------------------------------------------ meteors

    /** A fist of magma falling ({@code vx}, {@code vy}, {@code vz} a tick) at ({@code x}, {@code y}, {@code z}), its fire and smoke long behind it. */
    public static void meteor(FireMesh.Sink sink, double x, double y, double z, double vx, double vy, double vz, double size, double age, int seed) {
        meteor(sink, x, y, z, vx, vy, vz, size, age, seed, Double.MAX_VALUE);
    }

    /** As above, nothing of it farther than {@code trail} blocks behind: a fist thrown up shows no more tail than it has flown. */
    public static void meteor(FireMesh.Sink sink, double x, double y, double z, double vx, double vy, double vz, double size, double age, int seed, double trail) {
        double vl = Math.max(1.0E-6, Math.sqrt(vx * vx + vy * vy + vz * vz));
        double ux = vx / vl;
        double uy = vy / vl;
        double uz = vz / vl;
        FireMesh.shell(sink, x, y, z, size * 1.8, GLOW, 0.24, 0.0);
        LavaRock.fist(sink, x, y, z, ux, uy, uz, size, 0.78, age);
        tail(sink, x, y, z, ux, uy, uz, size, 9, trail, age, seed);
    }

    // ------------------------------------------------------------------------------------------------------ the hound

    private static LavaRock.Stone rock(double a, double u, double r, double ha, double hu, double hr, double square, double pitch, double yaw, boolean fine, int seed) {
        return new LavaRock.Stone(new double[] {a, u, r}, new double[] {ha, hu, hr}, square, new double[] {0.0, yaw, pitch}, fine, 0.07, seed);
    }

    private static final double[] NONE = {0, 0, 0};
    /** The hound's head but for its jaw, looking along x, y up: the skull, the brow stepped down to a long muzzle, the cheeks, the ears laid back. */
    private static final LavaRock.Stone[] HEAD = {
        rock(-0.20, 0.14, 0.0, 0.66, 0.50, 0.58, 2.8, -6, 0, true, 201),
        rock(0.34, 0.24, 0.27, 0.32, 0.17, 0.22, 2.6, -20, -10, false, 202), rock(0.34, 0.24, -0.27, 0.32, 0.17, 0.22, 2.6, -20, 10, false, 203),
        rock(0.72, 0.06, 0.0, 0.50, 0.27, 0.34, 3.4, -9, 0, true, 204), rock(1.22, -0.03, 0.0, 0.36, 0.21, 0.27, 3.4, -9, 0, true, 205),
        rock(1.52, 0.09, 0.0, 0.13, 0.11, 0.15, 2.6, 0, 0, false, 206),
        rock(-0.22, -0.22, 0.44, 0.40, 0.30, 0.20, 2.6, 24, 12, false, 207), rock(-0.22, -0.22, -0.44, 0.40, 0.30, 0.20, 2.6, 24, -12, false, 208),
        rock(-0.56, 0.78, 0.36, 0.17, 0.46, 0.11, 2.0, 34, 0, false, 209), rock(-0.56, 0.78, -0.36, 0.17, 0.46, 0.11, 2.0, 34, 0, false, 210),
    };
    /** Its lower jaw, hinged at the origin, along x. */
    private static final LavaRock.Stone[] JAW = {
        rock(0.36, -0.10, 0.0, 0.46, 0.15, 0.32, 3.4, 0, 0, true, 211), rock(0.98, -0.06, 0.0, 0.36, 0.13, 0.24, 3.0, 5, 0, false, 212),
    };
    /** Its neck, torn off behind: each stone farther back is smaller. */
    private static final LavaRock.Stone[] NECK = {
        rock(0.0, 0.0, 0.0, 0.62, 0.52, 0.56, 2.6, 0, 0, true, 213), rock(0.0, 0.0, 0.0, 0.56, 0.44, 0.46, 2.6, 0, 0, true, 214), rock(0.0, 0.0, 0.0, 0.46, 0.34, 0.36, 2.6, 0, 0, false, 215),
    };
    private static final LavaRock.Frame DOG = new LavaRock.Frame();
    private static final LavaRock.Frame IN = new LavaRock.Frame();
    private static final LavaRock.Frame PART = new LavaRock.Frame();
    private static final double[] AT = new double[3];
    private static final double[] TO = new double[3];

    /**
     * Inugami Guren's hound: a wolf's head of lava rock, its middle at ({@code x}, {@code y}, {@code z}), looking along ({@code fx}, {@code fy},
     * {@code fz}) (the aim, up and down too): a heavy skull and brow over a long muzzle, ears laid back, the lower jaw snapping on a throat of
     * white-hot melt, fangs in both, burning eyes; its neck torn off behind in shrinking stones with Black Leg's fire for a mane, smoke and
     * dripping melt behind it.
     */
    public static void hound(FireMesh.Sink sink, double x, double y, double z, double fx, double fy, double fz, double scale, double age, int seed) {
        double s = scale * ease(age / 4.0);
        if (s < 0.05) {
            return;
        }
        double fl = Math.max(1.0E-6, Math.sqrt(fx * fx + fy * fy + fz * fz));
        fx /= fl;
        fy /= fl;
        fz /= fl;
        DOG.along(x, y, z, fx, fy, fz, s);
        double[] m = DOG.m;
        double ux = m[1] / s;
        double uy = m[5] / s;
        double uz = m[9] / s;
        double rx = m[2] / s;
        double ry = m[6] / s;
        double rz = m[10] / s;
        double bite = 0.5 + 0.5 * Math.sin(age * 0.95);
        double open = Math.toRadians(16.0 + 30.0 * bite);
        FireMesh.shell(sink, x, y, z, s * 2.3, GLOW, 0.22, 0.0);
        LavaRock.all(sink, DOG, HEAD, 0.72, 0.93, age);
        // the throat glows white-hot between the jaws, brighter as they open
        melt(sink, 0.18, -0.24, 0.0, 0.30, 0.93, age, seed + 3);
        melt(sink, 0.62, -0.20 - 0.10 * bite, 0.0, 0.21, 0.97, age, seed + 4);
        LavaRock.Frame jaw = DOG.inner(IN.set(-0.02, -0.26, 0.0, Math.cos(open), -Math.sin(open), 0, Math.sin(open), Math.cos(open), 0, 0, 0, 1, 1.0), PART);
        LavaRock.all(sink, jaw, JAW, 0.76, 0.9, age);
        for (int k = -1; k <= 1; k += 2) {
            fang(sink, jaw, 1.16, 0.02, 0.15 * k, 0.05, 0.36, 0.0, 0.070);
            fang(sink, jaw, 0.86, 0.02, 0.20 * k, 0.04, 0.20, 0.0, 0.055);
            fang(sink, jaw, 0.62, 0.02, 0.24 * k, 0.03, 0.17, 0.0, 0.050);
            fang(sink, DOG, 1.36, -0.18, 0.16 * k, 0.05, -0.42, 0.0, 0.075);
            fang(sink, DOG, 1.06, -0.17, 0.22 * k, 0.03, -0.24, 0.0, 0.058);
            fang(sink, DOG, 0.80, -0.16, 0.26 * k, 0.02, -0.19, 0.0, 0.052);
            // the eyes, slanted under the brow
            DOG.point(0.54, 0.16, 0.33 * k, AT, 0);
            FireMesh.shell(sink, AT[0], AT[1], AT[2], 0.21 * s, 0xFFC040, 0.75, 0.0);
            FireMesh.shell(sink, AT[0], AT[1], AT[2], 0.085 * s, 0xFFFBE0, 1.0, 0.9);
        }
        // the neck behind, heaving, each stone smaller than the last
        for (int k = 0; k < NECK.length; k++) {
            double heave = 0.10 * Math.sin(age * 0.8 - k * 1.2) * (k + 1);
            LavaRock.stone(LavaRock.into(sink), DOG.inner(IN.set(-0.92 - 0.68 * k, -0.02 + heave, 0.06 * Math.sin(age * 0.6 + k), 1, 0, 0, 0, 1, 0, 0, 0, 1, 1.0), PART), NECK[k], 0.8 + 0.05 * k, 0.86 - 0.12 * k, 1.0, age);
        }
        // its mane: fire over the nape and down both sides of the neck, streaming back
        int mane = (int) Math.max(12, 17 * many(x, y, z));
        for (int k = 0; k < mane; k++) {
            double t = (double) k / mane;
            // a crest along the nape, a ruff down each side of the neck
            double side = (k % 3 - 1) * (0.52 - 0.26 * t);
            double lift = (k % 3 == 1 ? 0.60 : 0.16 + 0.2 * rand(seed, 90 + k)) * (1.0 - 0.6 * t);
            DOG.point(-0.78 - 2.6 * t + 0.08 * Math.sin(age * 1.2 + k), lift + 0.06 * Math.sin(age * 0.9 + k * 1.7), side, AT, 0);
            double r = s * (0.27 - 0.11 * t) * (0.8 + 0.4 * rand(seed, 60 + k));
            fire(sink, AT[0], AT[1], AT[2], Math.min(r, 0.15 * away(AT[0], AT[1], AT[2])), fx - 0.55 * ux, fy - 0.55 * uy, fz - 0.55 * uz, 1.4, 0.9, 0.80 - 0.48 * t, 0.4, true, 1.0, age * 1.4, seed + 60 + k);
        }
        for (int k = 0; k < 5; k++) {
            double turn = age / 8.0 + k * 0.2;
            int d = seed + 80 + 3 * k + 7 * (int) turn;
            double t = turn - Math.floor(turn);
            DOG.point(-2.7 - 2.0 * t, 0.3 + 0.8 * t, 0.7 * (rand(d, 1) - 0.5), AT, 0);
            MeigoArt.smoke(sink, AT[0], AT[1], AT[2], s * (0.26 + 0.2 * t) * smooth(t * 5.0), 0.05 + 0.95 * t, 0.9, age, d);
        }
        // melt dripping off the jaw
        for (int k = 0; k < 4; k++) {
            double turn = age / 8.0 + k * 0.25;
            int d = seed + 5 * k + 13 * (int) turn;
            double t = turn - Math.floor(turn);
            jaw.point(0.3 + 0.9 * rand(d, 1), -0.2, 0.4 * (rand(d, 2) - 0.5), AT, 0);
            melt(sink, AT[0] - fx * 1.2 * t, AT[1] - fy * t - 1.5 * t * t, AT[2] - fz * 1.2 * t, s * (0.08 + 0.05 * rand(d, 3)) * (1.0 - 0.5 * t), 0, -1, 0, 0.8 * t, 0.95 - 0.4 * t, age, d);
        }
        embers(sink, x - fx * s, y - fy * s, z - fz * s, 1.4 * s, 0.8 * s, 9, age % 12.0, 12.0, seed + (int) (age / 12.0));
    }

    /** A ball of the melt in the hound's own frame. */
    private static void melt(FireMesh.Sink sink, double a, double u, double r, double radius, double heat, double age, int seed) {
        DOG.point(a, u, r, AT, 0);
        lump(sink, AT[0], AT[1], AT[2], radius * DOG.scale(), 0, 0, 0, 0.0, heat, 1.0, age, seed);
    }

    /** A fang in {@code f} at (ahead, up, right), as long as (da, du, dr) that way: a cone of bright rock, yellow at its root. */
    private static void fang(FireMesh.Sink sink, LavaRock.Frame f, double a, double u, double r, double da, double du, double dr, double wide) {
        f.point(a, u, r, AT, 0);
        f.point(a + da, u + du, r + dr, TO, 0);
        FireMesh.tube(sink, AT[0], AT[1], AT[2], TO[0], TO[1], TO[2], wide * f.scale(), 0.004 * f.scale(), 0xFFB43A, 0xFFF6D8, 0xFFF6D8, 0.0, 1.0, 0.0, 0.0, 0);
    }

    // ------------------------------------------------------------------------------------------------------ geysers, the wave

    public static final double GEYSER_LIFE = 28.0;

    /**
     * A geyser of magma out of the ground at ({@code x}, {@code y}, {@code z}), {@code height} high: balls of melt and lava rock climbing one
     * over another in a pillar, up in 4 ticks, its head breaking into fire and flung stones; then it sinks back and leaves its smoke.
     */
    public static void geyser(FireMesh.Sink sink, double x, double y, double z, double height, double age, int seed) {
        if (age < 0.0 || age > GEYSER_LIFE) {
            return;
        }
        double up = ease(age / 4.0);
        double down = smooth((age - 10.0) / 9.0);
        double top = height * up * (1.0 - down);
        double wide = 0.95 * (1.0 - 0.55 * down) * smooth(age / 2.0);
        if (age < 7.0) {
            double u = age / 7.0;
            FireMesh.shell(sink, x, y + 0.5, z, 1.4 + 0.35 * age, 0xFFE9B0, 0.8 * (1.0 - u), 0.0);
            FireMesh.ring(sink, x, y + 0.25, z, 0, 1, 0, 0.7 + 2.3 * ease(u), 0.35, 0.35, 0xFFD28A, 0.85 * (1.0 - u));
        }
        if (down < 0.98) {
            FireMesh.shell(sink, x, y + top * 0.55, z, 1.2 + top * 0.3, GLOW, 0.24 * (1.0 - down), 0.0);
            int n = (int) Math.max(6, 7 * many(x, y, z));
            double climbs = age * 0.55;
            for (int k = 0; k < n; k++) {
                // each ball climbs from the foot to the head and comes again: broad at the foot, narrow in the neck, broad again at the head
                double t = ((k + climbs) % n) / n;
                int s = seed * 7 + k;
                double thick = wide * (0.98 - 0.62 * t + 0.66 * t * t) * (0.9 + 0.25 * rand(s, 1));
                double a = TURN * rand(s, 2) + age * 0.25;
                double off = wide * 0.22;
                double px = x + Math.cos(a) * off;
                double pz = z + Math.sin(a) * off;
                double py = y + 0.2 + top * t;
                melt(sink, px, py, pz, thick, 0, 1, 0, 0.75, 0.92 - 0.24 * t, age, s);
                // plates of rock carried up on it, on either side
                for (int e = 0; e < 2; e++) {
                    double b = a + 2.2 * rand(s, 3) + e * 2.6;
                    LavaRock.chunk(sink, px + Math.cos(b) * thick * 0.7, py + 0.25 - 0.55 * e, pz + Math.sin(b) * thick * 0.7, thick * (0.52 + 0.2 * rand(s, 4 + e)), age * 0.22 + k + e, 0.78, 0.95, 1.0, age,
                        s + 40 * e);
                }
            }
        }
        // its head: fire bursting out over the top, its foot: fire thrown out over the ground's edge of it
        double burns = smooth((age - 1.0) / 2.0) * (1.0 - smooth((age - 10.0) / 6.0));
        int fires = (int) Math.max(7, 8 * many(x, y, z));
        for (int k = 0; k < fires && burns > 0.02; k++) {
            boolean head = k * 3 < fires * 2;
            int s = seed * 11 + k;
            double a = 2.399963 * k + rand(s, 1) + age * 0.12;
            double beat = 0.8 + 0.2 * Math.sin(age * 1.3 + k * 2.0);
            double r = (head ? 0.40 : 0.32) * beat * burns * (0.65 + 0.7 * rand(s, 2));
            // the head opens like a crown and turns over outward, the foot is thrown along the ground's edge of it
            double off = head ? 0.25 + 1.05 * rand(s, 3) : 0.95 + 0.1 * age * (1.0 - 0.03 * age);
            double py = head ? y + top + 0.75 * rand(s, 4) - 0.55 * off * off + 0.35 : y + r * 0.6;
            fire(sink, x + Math.cos(a) * off, py, z + Math.sin(a) * off, r, Math.cos(a) * 0.9, head ? 1.0 - 0.8 * off : 0.7, Math.sin(a) * 0.9, 1.1, 0.9, 0.80 - (head ? 0.36 * off : 0.2 * rand(s, 5)), 0.4, true, 1.0, age, s);
        }
        stones(sink, x, y + height * 0.8, z, 7, 3.2, 0.24, 0.3, age - 3.0, GEYSER_LIFE - 3.0, y, seed + 5);
        stones(sink, x, y + 0.2, z, 4, 2.6, 0.3, 0.2, age, GEYSER_LIFE, y, seed + 6);
        embers(sink, x, y + top * 0.6, z, 2.0, 2.4, 12, age, GEYSER_LIFE, seed);
        for (int k = 0; k < 5; k++) {
            int s = seed * 17 + k;
            double t = (age - 4.0 - 1.4 * k) / (GEYSER_LIFE - 11.0);
            if (t <= 0.0 || t >= 1.0) {
                continue;
            }
            double a = TURN * rand(s, 1);
            double off = 0.4 + 0.8 * t;
            MeigoArt.smoke(sink, x + Math.cos(a) * off, y + height * (0.62 + 0.3 * rand(s, 2)) * (1.0 - 0.4 * down) + 1.6 * t, z + Math.sin(a) * off, (0.45 + 0.35 * rand(s, 3)) * (0.5 + 0.7 * t), 0.08 + 0.92 * t, 0.9, age, s);
        }
    }

    /** How far behind its head the running magma still stands (blocks): a surge with a tail, not a trail. */
    private static final double SURGE = 4.4;
    private static final double[] ON = new double[5];

    /** {@link #ON}: where the way {@code points} passes {@code back} blocks behind its head (ahead of it: straight on), and which way it goes there. */
    private static void way(double[] points, int count, double dx, double dz, double back) {
        ON[0] = points[0] - dx * back;
        ON[1] = points[1];
        ON[2] = points[2] - dz * back;
        ON[3] = dx;
        ON[4] = dz;
        if (back <= 0.0) {
            return;
        }
        double left = back;
        for (int i = 1; i < count; i++) {
            double ex = points[i * 3 - 3] - points[i * 3];
            double ey = points[i * 3 - 2] - points[i * 3 + 1];
            double ez = points[i * 3 - 1] - points[i * 3 + 2];
            double e = Math.sqrt(ex * ex + ez * ez);
            if (e < 1.0E-4) {
                continue;
            }
            double u = Math.min(left, e) / e;
            ON[0] = points[i * 3 - 3] - ex * u;
            ON[1] = points[i * 3 - 2] - ey * u;
            ON[2] = points[i * 3 - 1] - ez * u;
            ON[3] = ex / e;
            ON[4] = ez / e;
            left -= e;
            if (left <= 0.0) {
                return;
            }
        }
        ON[0] -= ON[3] * left;
        ON[2] -= ON[4] * left;
    }

    /**
     * One's body as a surge of magma: its way ({@code points}: x, y, z of the feet, newest first): great stones of lava rock rolling over one
     * another in the melt, highest just behind the head and falling away behind it, fire breaking over their crest, rock and melt thrown on
     * ahead, smoke torn off the back.
     */
    public static void stream(FireMesh.Sink sink, double[] points, int count, double time, int seed) {
        if (count < 1) {
            return;
        }
        double dx = count > 1 ? points[0] - points[3] : 0.0;
        double dz = count > 1 ? points[2] - points[5] : 1.0;
        double l = Math.sqrt(dx * dx + dz * dz);
        if (l < 1.0E-4) {
            dx = 0.0;
            dz = 1.0;
            l = 1.0;
        }
        dx /= l;
        dz /= l;
        double run = 0.0;
        for (int i = 1; i < count && run < SURGE; i++) {
            run += Math.hypot(points[i * 3 - 3] - points[i * 3], points[i * 3 - 1] - points[i * 3 + 2]);
        }
        run = Math.min(SURGE, run + 0.8);
        FireMesh.shell(sink, points[0], points[1] + 0.9, points[2], 2.3, GLOW, 0.3, 0.0);
        int rows = 6;
        for (int i = 0; i < rows; i++) {
            double t = (double) i / (rows - 1);
            way(points, count, dx, dz, (run + 0.7) * t - 0.7);
            double tall = Math.sin(Math.PI * Math.min(1.0, 0.36 + 0.86 * t)) * (1.0 - 0.35 * t);
            int across = i == rows - 1 ? 1 : 3;
            for (int k = 0; k < across; k++) {
                int s = seed * 3 + i * 7 + k;
                double side = across == 1 ? 0.0 : (k - 1) * (0.95 - 0.35 * t);
                double heave = 0.16 * Math.sin(time * 0.9 + i * 1.3 + k * 2.1);
                double r = (0.40 + 0.34 * tall) * (k == 1 ? 1.12 : 0.88) * (0.9 + 0.2 * rand(s, 1));
                double py = ON[1] + (k == 1 ? 1.05 : 0.6) * tall + heave * 0.6;
                double px = ON[0] + ON[4] * side;
                double pz = ON[2] - ON[3] * side;
                if ((i + k) % 2 == 0) { // the melt they roll in
                    melt(sink, px, py - r * 0.15, pz, r * 1.02, -ON[3], 0.2, -ON[4], 0.35, 0.92 - 0.3 * t, time, s);
                }
                // the stone on it rolls forward, over and over
                roller(sink, px + ON[3] * r * 0.25, py + r * 0.35, pz + ON[4] * r * 0.25, r * 0.86, ON[3], ON[4], time * 0.42 + i + k * 1.9, 0.8 - 0.12 * t, time, s);
            }
        }
        // fire breaking over its crest, streaming back
        int fires = (int) Math.max(10, 15 * many(points[0], points[1], points[2]));
        for (int k = 0; k < fires; k++) {
            double t = (double) k / fires;
            way(points, count, dx, dz, run * t * 0.95 - 0.2);
            double side = (k % 3 - 1 + 0.5 * (rand(seed, 95 + k) - 0.5)) * (0.9 - 0.3 * t);
            double tall = (1.75 + 0.3 * rand(seed, 98 + k)) * Math.sin(Math.PI * Math.min(1.0, 0.42 + 0.7 * t)) * (1.0 - 0.25 * t);
            double r = (0.29 - 0.1 * t) * (0.7 + 0.6 * rand(seed, 60 + k)) * (0.9 + 0.12 * Math.sin(time * 1.2 + k * 1.7));
            fire(sink, ON[0] + ON[4] * side, ON[1] + tall + 0.12 * Math.sin(time + k), ON[2] - ON[3] * side, r, ON[3], -0.5, ON[4], 1.3, 0.9, 0.80 - 0.42 * t, 0.4, true, 1.0, time * 1.3, seed + 60 + k);
        }
        // rock and melt thrown on ahead of it and up on both sides, again and again
        for (int k = 0; k < 9; k++) {
            double turn = time / 9.0 + k / 9.0;
            int s = seed * 5 + k * 3 + 7 * (int) turn;
            double t = (turn - Math.floor(turn)) * 9.0;
            double side = 2.0 * rand(s, 1) - 1.0;
            double px = points[0] - dz * side * (0.8 + 0.12 * t) + dx * (0.5 + 0.12 * t);
            double pz = points[2] + dx * side * (0.8 + 0.12 * t) + dz * (0.5 + 0.12 * t);
            double r = (0.10 + 0.13 * rand(s, 4)) * (1.0 - smooth((t - 6.0) / 3.0));
            LavaRock.chunk(sink, px, Math.max(points[1] + r, points[1] + 0.8 + (0.18 + 0.14 * rand(s, 2)) * t - 0.5 * FALL * t * t), pz, r, t * 0.5, 0.92 - 0.04 * t, 0.6, 1.0, time, s);
        }
        embers(sink, points[0], points[1] + 0.8, points[2], 1.8, 1.8, 12, time % 14.0, 14.0, seed + (int) (time / 14.0));
        for (int k = 0; k < 5; k++) {
            double turn = time / 10.0 + k * 0.2;
            int s = seed + 90 + 3 * k + 11 * (int) turn;
            double t = turn - Math.floor(turn);
            way(points, count, dx, dz, run * (0.6 + 0.5 * t));
            MeigoArt.smoke(sink, ON[0] + 0.8 * (rand(s, 1) - 0.5), ON[1] + 1.1 + 1.5 * t, ON[2] + 0.8 * (rand(s, 2) - 0.5), (0.34 + 0.34 * t) * smooth(t * 5.0), 0.05 + 0.95 * t, 0.9, time, s);
        }
    }

    /** A stone rolling along ({@code dx}, {@code dz}) (unit), {@code turn} radians over. */
    private static void roller(FireMesh.Sink sink, double x, double y, double z, double r, double dx, double dz, double turn, double heat, double time, int seed) {
        if (x * x + y * y + z * z < r * r * 1.6) {
            return;
        }
        double c = Math.cos(turn);
        double s = Math.sin(turn);
        PART.cull = true;
        PART.set(x, y, z, dx * c, -s, dz * c, dx * s, c, dz * s, -dz, 0.0, dx, r);
        LavaRock.stone(LavaRock.into(sink), PART, ROLLERS[Math.floorMod(seed, ROLLERS.length)], heat, 0.94, 1.0, time);
    }

    private static final LavaRock.Stone[] ROLLERS = {
        new LavaRock.Stone(NONE, new double[] {1.0, 0.9, 1.0}, 2.6, NONE, true, 0.1, 221), new LavaRock.Stone(NONE, new double[] {0.9, 1.0, 1.05}, 3.0, NONE, true, 0.1, 222),
        new LavaRock.Stone(NONE, new double[] {1.05, 0.95, 0.9}, 2.4, NONE, true, 0.12, 223),
    };
}
