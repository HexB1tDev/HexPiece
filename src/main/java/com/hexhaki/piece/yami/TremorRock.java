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
 * The ground a stolen quake throws up: splinters of it taller than a man, in sheaves, standing where they broke out and then going down again
 * ({@link #fan} before a blow, {@link #rim} round a crater); and the sea it throws up where there is no ground ({@link #sea}). They are laid
 * out here, set on the ground and coloured after it by whoever draws them (client/yami/TremorFx), and drawn from {@link Glass}' picture. Pure:
 * no game class.
 */
public final class TremorRock {
    /** What one splinter is: where its foot is, how tall and how wide it is, which way its tip is off its foot for every block of its height, and when it breaks out (ticks). */
    public static final int X = 0;
    public static final int Z = 1;
    public static final int TALL = 2;
    public static final int WIDE = 3;
    public static final int LEAN_X = 4;
    public static final int LEAN_Z = 5;
    public static final int LATE = 6;
    /** How long they stand from the first tick of the blow, and how long until the last of them is gone. */
    public static final double STANDS = 46.0;
    public static final double LIFE = 66.0;
    private static final double TURN = Math.PI * 2.0;
    private static final int SIDES = 5;
    private static final double[] Q = new double[12];
    private static final float[] UV = new float[8];
    private static final double[][] FOOT = new double[SIDES + 1][3];
    private static final double[][] WAIST = new double[SIDES + 1][3];

    private TremorRock() {
    }

    private static double rand(int seed, int i) {
        return FireMesh.rand(seed, i);
    }

    private static int sheaf(double[][] out, int n, double x, double z, double wx, double wz, double tall, double late, int many, int seed) {
        for (int i = 0; i < many && n < out.length; i++) { // one stands over the others, broken off beside it
            int own = seed + i * 17;
            double a = rand(seed, 3) * TURN + i * TURN / Math.max(1, many - 1);
            double off = i == 0 ? 0.0 : tall * (0.17 + 0.16 * rand(own, 1));
            double high = tall * (i == 0 ? 1.0 : 0.30 + 0.45 * rand(own, 2));
            double splay = i == 0 ? 0.0 : 0.10 + 0.30 * rand(own, 4);
            out[n++] = new double[] {x + Math.cos(a) * off, z + Math.sin(a) * off, high, tall * (i == 0 ? 0.20 + 0.06 * rand(own, 5) : 0.10 + 0.08 * rand(own, 5)),
                wx * 0.34 + Math.cos(a) * splay, wz * 0.34 + Math.sin(a) * splay, late + (i == 0 ? 0.0 : 0.8 * rand(own, 6))};
        }
        return n;
    }

    /**
     * The ground torn up before a blow along the flat unit ({@code dx}, {@code dz}): all over a wedge {@code reach} deep and {@code spread}
     * (radians) to either side, the tallest in its middle, leaning the way of the blow. It goes up nearly all at once, the far end
     * {@code over} ticks after the near one.
     */
    public static double[][] fan(double dx, double dz, double reach, double spread, double tall, double over, int seed) {
        int sheaves = (int) Math.round(9.0 + reach * 0.70);
        double[][] out = new double[sheaves * 4][];
        int n = 0;
        for (int i = 0; i < sheaves; i++) {
            int own = seed + i * 101;
            double f = Math.sqrt((i + 0.6) / sheaves); // (as many to a place far off as to a near one)
            double a = ((i * 0.618034) % 1.0 * 2.0 - 1.0) * spread * (0.9 + 0.1 * rand(own, 1));
            double far = 2.6 + (reach - 2.6) * f;
            double c = Math.cos(a);
            double s = Math.sin(a);
            double wx = dx * c - dz * s;
            double wz = dz * c + dx * s;
            double high = tall * (0.55 + 0.45 * rand(own, 2)) * (1.0 - 0.45 * Math.abs(a) / spread) * (0.72 + 0.28 * Math.sin(Math.PI * Math.min(1.0, f * 1.1)));
            n = sheaf(out, n, wx * far, wz * far, wx, wz, high, over * f, 4, own);
        }
        return java.util.Arrays.copyOf(out, n);
    }

    /** The edge of a crater {@code r} across, heaved up all round and leaning out. */
    public static double[][] rim(double r, double tall, int seed) {
        int sheaves = 24;
        double[][] out = new double[sheaves * 3][];
        int n = 0;
        for (int i = 0; i < sheaves; i++) {
            int own = seed + i * 101;
            double a = (i + 0.7 * rand(own, 1)) * TURN / sheaves;
            double far = r * (0.90 + 0.22 * rand(own, 2));
            n = sheaf(out, n, Math.cos(a) * far, Math.sin(a) * far, Math.cos(a) * 1.5, Math.sin(a) * 1.5, tall * (0.5 + 0.5 * rand(own, 3)), 1.0 + 2.0 * rand(own, 4), 3, own);
        }
        return java.util.Arrays.copyOf(out, n);
    }

    /** How much of a splinter is out of the ground {@code age} ticks after the blow: all of it within three ticks and a little over, and down again. */
    static double out(double age, double late, int seed) {
        double t = age - late;
        if (t <= 0.0) {
            return 0.0;
        }
        double k = Math.min(1.0, t / 3.0);
        double up = 1.0 - Math.pow(1.0 - k, 3.0) + 0.10 * Math.sin(Math.PI * Math.min(1.0, t / 5.0));
        return up * (1.0 - TremorArt.ramp(age, STANDS + 8.0 * rand(seed, 9), LIFE));
    }

    /**
     * One of them, its foot at ({@code x}, {@code y}, {@code z}) round the eye, in the ground's own colour {@code rgb} (as light as it is there):
     * five faces to a waist and five to its tip, each as bright as it is turned to the sky.
     */
    public static void splinter(Glass glass, double[] one, double x, double y, double z, int rgb, double age, int seed) {
        double there = out(age, one[LATE], seed);
        if (there < 0.02) {
            return;
        }
        double tall = one[TALL];
        double sunk = tall * (1.0 - there) + 0.3; // (it comes up out of the ground whole, and goes back into it)
        double wide = one[WIDE];
        double turn = rand(seed, 1) * TURN;
        double waist = 0.50 + 0.22 * rand(seed, 2);
        for (int i = 0; i <= SIDES; i++) {
            double a = turn + i % SIDES * TURN / SIDES;
            double r = wide * (0.8 + 0.45 * rand(seed, 10 + i % SIDES));
            double w = r * (0.56 + 0.34 * rand(seed, 20 + i % SIDES));
            put(FOOT[i], x + Math.cos(a) * r, y - sunk, z + Math.sin(a) * r);
            put(WAIST[i], x + Math.cos(a) * w + one[LEAN_X] * tall * waist, y - sunk + tall * waist, z + Math.sin(a) * w + one[LEAN_Z] * tall * waist);
        }
        double tx = x + one[LEAN_X] * tall;
        double ty = y - sunk + tall;
        double tz = z + one[LEAN_Z] * tall;
        int tile = Math.floorMod(seed, 4);
        for (int i = 0; i < SIDES; i++) {
            double shift = rand(seed, 30 + i) * 0.5;
            face(glass, FOOT[i], FOOT[i + 1], WAIST[i + 1], WAIST[i], tile, shift, 1.0, waist, rgb);
            put(Q, 6, tx, ty, tz);
            face(glass, WAIST[i], WAIST[i + 1], null, null, tile, shift, 1.0 - waist, 0.0, rgb);
        }
    }

    private static void put(double[] out, double x, double y, double z) {
        put(out, 0, x, y, z);
    }

    private static void put(double[] out, int i, double x, double y, double z) {
        out[i] = x;
        out[i + 1] = y;
        out[i + 2] = z;
    }

    /** A face from its foot ({@code a}, {@code b}) up to {@code c}, {@code d}, or to the tip already at the third place of {@link #Q}; none where its back is turned to the eye. */
    private static void face(Glass glass, double[] a, double[] b, double[] c, double[] d, int tile, double shift, double from, double to, int rgb) {
        put(Q, 0, a[0], a[1], a[2]);
        put(Q, 3, b[0], b[1], b[2]);
        if (c != null) {
            put(Q, 6, c[0], c[1], c[2]);
            put(Q, 9, d[0], d[1], d[2]);
        } else {
            put(Q, 9, Q[6], Q[7], Q[8]);
        }
        double ux = Q[3] - Q[0];
        double uy = Q[4] - Q[1];
        double uz = Q[5] - Q[2];
        double vx = Q[6] - Q[0];
        double vy = Q[7] - Q[1];
        double vz = Q[8] - Q[2];
        double nx = vy * uz - vz * uy; // (out of it: the foot goes round it from above)
        double ny = vz * ux - vx * uz;
        double nz = vx * uy - vy * ux;
        double l = Math.sqrt(nx * nx + ny * ny + nz * nz);
        if (l < 1.0E-9 || nx * Q[0] + ny * Q[1] + nz * Q[2] >= 0.0) {
            return;
        }
        double lit = 0.70 + 0.30 * ny / l + 0.30 * nx / l + 0.14 * nz / l;
        double u0 = 1024 + tile * 256 + 2.0 + shift * 120.0;
        double v0 = Glass.BURST_Y + 2.0;
        boolean tip = c == null;
        UV[0] = (float) (u0 / Glass.WIDE);
        UV[1] = (float) ((v0 + 252.0 * (tip ? from : 1.0)) / Glass.HIGH);
        UV[2] = (float) ((u0 + 126.0) / Glass.WIDE);
        UV[3] = UV[1];
        UV[4] = (float) ((u0 + (tip ? 63.0 : 106.0)) / Glass.WIDE);
        UV[5] = (float) ((v0 + 252.0 * (tip ? to : 1.0 - to)) / Glass.HIGH);
        UV[6] = (float) ((u0 + (tip ? 63.0 : 20.0)) / Glass.WIDE);
        UV[7] = UV[5];
        glass.quad(Q, UV, shade(rgb, lit), 1.0);
    }

    static int shade(int rgb, double k) {
        int out = 0;
        for (int s = 0; s < 24; s += 8) {
            out |= (int) Math.max(0.0, Math.min(255.0, (rgb >> s & 255) * k)) << s;
        }
        return out;
    }

    /** The colour of what is under the ground there: {@code ground}, its top's own colour, most of it gone to stone as {@code light} as it is there (0 to 1). */
    public static int stone(int ground, double light) {
        int out = 0;
        int grey = 0xB4B0AA;
        for (int s = 0; s < 24; s += 8) {
            out |= (int) Math.max(0.0, Math.min(255.0, 0.18 * 1.25 * (ground >> s & 255) + 0.82 * light * (grey >> s & 255))) << s;
        }
        return out;
    }

    /** Where a splinter would come out of the sea: a crown of it thrown up as high, falling again. */
    public static void crown(Glass glass, double[] one, double x, double y, double z, double light, double age, int seed) {
        double t = age - one[LATE];
        double up = t / 18.0;
        if (up <= 0.0 || up >= 1.0) {
            return;
        }
        sea(glass, x, y, z, one[WIDE] * (1.0 + 1.8 * up), one[TALL] * 4.0 * up * (1.0 - up), light, 1.0 - TremorArt.ramp(up, 0.6, 1.0), seed);
    }

    /** The sea driven back from a blow {@code r} across, {@code age} ticks ago: a wall of it all round, going out and sinking. */
    public static void parted(Glass glass, double x, double floor, double z, double r, double age, double light, int seed) {
        double life = 44.0;
        if (age < 0.0 || age > life) {
            return;
        }
        for (int i = 0; i < 2; i++) { // (a second one behind it, lower)
            double t = age - i * 4.0;
            if (t > 0.0) {
                double high = r * (i == 0 ? 0.62 : 0.34) * (1.0 - Math.pow(1.0 - Math.min(1.0, t / 7.0), 2.0)) * (1.0 - TremorArt.ramp(t, 9.0, life));
                sea(glass, x, floor, z, r * ((i == 0 ? 0.55 : 0.40) + 1.05 * (1.0 - Math.pow(1.0 - t / life, 2.0))), high, light, 1.0 - TremorArt.ramp(age, 30.0, life), seed + i * 7);
            }
        }
    }

    /** The sea standing up round ({@code x}, {@code floor}, {@code z}) in a wall {@code r} across, {@code high} tall and leaning out over its foot, as light as {@code light}. */
    public static void sea(Glass glass, double x, double floor, double z, double r, double high, double light, double alpha, int seed) {
        if (high < 0.05 || r < 0.3 || alpha < 0.01) {
            return;
        }
        int whole = (int) Math.max(2, Math.round(r * 0.6));
        int n = whole * (int) Math.max(3, Math.min(5, Math.round(10.0 / whole)));
        int tint = shade(0xFFFFFF, light);
        for (int i = 0; i < n; i++) {
            for (int k = 0; k < 4; k++) {
                int at = i + (k == 1 || k == 2 ? 1 : 0);
                double a = at * TURN / n;
                boolean top = k >= 2;
                double tall = high * (0.70 + 0.36 * rand(seed, at % n) + 0.10 * Math.sin(at * TURN * 5.0 / n + seed));
                double far = r + (top ? tall * 0.45 : 0.0);
                put(Q, k * 3, x + Math.cos(a) * far, floor + (top ? tall : -0.2), z + Math.sin(a) * far);
                double u = (double) at * whole / n - Math.floor((double) i * whole / n);
                UV[k * 2] = (float) (Math.min(1.0, u) * 1023.0 / Glass.WIDE);
                UV[k * 2 + 1] = (float) ((Glass.WAVE_Y + (top ? 1.0 : 112.0)) / Glass.HIGH);
            }
            glass.quad(Q, UV, tint, alpha);
        }
    }
}
