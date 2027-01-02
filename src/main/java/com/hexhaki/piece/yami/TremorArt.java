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
 * The quake in a hand of darkness, drawn: the bubble round the fist with the Conqueror's lightning on it, the air broken like a pane by a
 * few cracks as thick as an arm, what bursts out of the blow in the Conqueror's own colour, the shock racing out, the ground thrown up ({@link TremorRock}). Everything is laid out round the
 * eye at the middle, in blocks, from quads of two pictures ({@link Ink} first, {@link Glass} over it). Pure: no game class.
 */
public final class TremorArt {
    private static final int PLAIN = 0xFFFFFF;
    private static final double TURN = Math.PI * 2.0;
    private static final double NEARER = 0.3;
    private static final double[] Q = new double[12];
    private static final float[] UV = new float[8];
    private static final double[] RIGHT = new double[3];
    private static final double[] UP = new double[3];
    private static final int MOST = 48;
    private static final double[] LINE = new double[MOST * 3];
    private static final double[] SIDES = new double[MOST * 6];

    private TremorArt() {
    }

    private static double clamp(double v) {
        return Math.max(0.0, Math.min(1.0, v));
    }

    static double ramp(double t, double from, double to) {
        double k = clamp((t - from) / (to - from));
        return k * k * (3.0 - 2.0 * k);
    }

    /** 0 to 1, nearly all of it at once. */
    static double snap(double t, double over) {
        return 1.0 - Math.pow(1.0 - clamp(t / over), 3.0);
    }

    private static double rand(int seed, int i) {
        return FireMesh.rand(seed, i);
    }

    // ------------------------------------------------------------------------------------------------------ the quads

    private static void tile(double x, double y, double w, double h) {
        UV[0] = (float) ((x + 0.75) / Glass.WIDE);
        UV[1] = (float) ((y + h - 0.75) / Glass.HIGH);
        UV[2] = (float) ((x + w - 0.75) / Glass.WIDE);
        UV[3] = UV[1];
        UV[4] = UV[2];
        UV[5] = (float) ((y + 0.75) / Glass.HIGH);
        UV[6] = UV[0];
        UV[7] = UV[5];
    }

    private static void corner(int i, double x, double y, double z) {
        Q[i * 3] = x;
        Q[i * 3 + 1] = y;
        Q[i * 3 + 2] = z;
    }

    /** {@link #RIGHT} and {@link #UP}: across and up as the eye sees a thing there, turned by {@code roll}. */
    private static void screen(double x, double y, double z, double roll) {
        double[] d = DarkArt.unit(x, y, z);
        double flat = Math.hypot(d[0], d[2]);
        boolean over = flat < 1.0E-4;
        double rx = over ? 1.0 : -d[2] / flat;
        double rz = over ? 0.0 : d[0] / flat;
        double ux = over ? 0.0 : -d[1] * d[0] / flat;
        double uz = over ? 1.0 : -d[1] * d[2] / flat;
        double c = Math.cos(roll);
        double s = Math.sin(roll);
        RIGHT[0] = rx * c + ux * s;
        RIGHT[1] = flat * s;
        RIGHT[2] = rz * c + uz * s;
        UP[0] = ux * c - rx * s;
        UP[1] = flat * c;
        UP[2] = uz * c - rz * s;
    }

    /** The tile set, turned to the eye, {@code half} from its middle to its sides. */
    private static void sprite(Glass glass, double x, double y, double z, double half, double roll, int rgb, double alpha) {
        if (half < 0.002 || alpha < 0.004) {
            return;
        }
        screen(x, y, z, roll);
        for (int i = 0; i < 4; i++) {
            double a = (i == 0 || i == 3 ? -half : half);
            double b = i < 2 ? -half : half;
            corner(i, x + RIGHT[0] * a + UP[0] * b, y + RIGHT[1] * a + UP[1] * b, z + RIGHT[2] * a + UP[2] * b);
        }
        glass.quad(Q, UV, rgb, Math.min(1.0, alpha));
    }

    /** How near the eye a light {@code half} across is laid: as far before what gives it as it is wide, so that the ground does not cut it off and a wall still hides it. */
    private static double nearer(double x, double y, double z, double half) {
        double far = Math.sqrt(x * x + y * y + z * z);
        return Math.max(NEARER, (far - half * 0.9) / Math.max(1.0E-6, far));
    }

    /** A soft light. */
    private static void light(Glass glass, int which, double x, double y, double z, double half, double alpha) {
        tile(1024 + which * 128, Glass.RING_Y, 128, 128);
        double k = nearer(x, y, z, half);
        sprite(glass, x * k, y * k, z * k, half * k, 0.0, PLAIN, alpha);
    }

    private static void flash(Glass glass, double x, double y, double z, double half, double alpha, int seed) {
        tile(Math.floorMod(seed, 4) * 256, Glass.FLARE_Y, 256, 256);
        double k = nearer(x, y, z, half);
        sprite(glass, x * k, y * k, z * k, half * k, seed * 1.3, PLAIN, alpha);
    }

    /**
     * What bursts out of a blow, {@code r} across at its most, {@code age} ticks ago and gone after {@code life}: white in its heart, and the
     * Conqueror's own colour driven out round it. It is light: it covers nothing of whoever stands before it.
     */
    static void burst(TremorHaki haki, Glass glass, double x, double y, double z, double r, double life, double age, int seed) {
        if (age < 0.0 || age > life) {
            return;
        }
        double out = 0.45 + 0.55 * snap(age + 0.5, 3.5) + 0.12 * age / life;
        double k = nearer(x, y, z, r);
        int beat = seed + (int) (age * 0.5);
        int rim = haki.rim();
        double[][] layers = {{1.0, 0.0, 0.95, 1.0}, {0.74, 0.35, 0.85, 0.75}, {0.52, 1.0, 1.0, 0.55}}; // (how far out, how white, how much of it, how much of its life it has)
        for (int i = 0; i < layers.length; i++) {
            double[] l = layers[i];
            double there = l[2] * (1.0 - ramp(age, life * l[3] * 0.25, life * l[3]));
            if (there > 0.01) {
                tile(Math.floorMod(beat + i, 4) * 256, Glass.BURST_Y, 256, 256);
                double near = k * (1.0 - 0.004 * i);
                sprite(glass, x * near, y * near, z * near, r * out * l[0] * near, seed * 0.7 + i * 1.9 + age * 0.02, whiter(rim, l[1]), there);
            }
        }
    }

    private static int whiter(int rgb, double k) {
        int out = 0;
        for (int s = 0; s < 24; s += 8) {
            int c = rgb >> s & 255;
            out |= (int) Math.round(c + (255 - c) * k) << s;
        }
        return out;
    }

    /** Two units across ({@code dx}, {@code dy}, {@code dz}), turned round it by {@code roll}. */
    private static double[][] across(double dx, double dy, double dz, double roll) {
        double l = Math.hypot(dx, dz);
        double[] u = l < 1.0E-4 ? new double[] {1.0, 0.0, 0.0} : new double[] {dz / l, 0.0, -dx / l};
        double[] v = {dy * u[2] - dz * u[1], dz * u[0] - dx * u[2], dx * u[1] - dy * u[0]};
        double c = Math.cos(roll);
        double s = Math.sin(roll);
        return new double[][] {{u[0] * c + v[0] * s, u[1] * c + v[1] * s, u[2] * c + v[2] * s}, {v[0] * c - u[0] * s, v[1] * c - u[1] * s, v[2] * c - u[2] * s}};
    }

    /**
     * A tile of the picture as a pane in the world, square to the unit ({@code dx}, {@code dy}, {@code dz}), {@code r} from its middle to its
     * sides, its middle pushed {@code deep} blocks further along it than its rim: what a fist does to glass.
     */
    private static void pane(Glass glass, double tx, double ty, double size, double x, double y, double z, double dx, double dy, double dz, double r, double deep, double roll,
                             double alpha) {
        if (r < 0.03 || alpha < 0.004) {
            return;
        }
        double[][] uv = across(dx, dy, dz, roll);
        int n = Math.abs(deep) < 0.02 ? 1 : 6;
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                for (int k = 0; k < 4; k++) {
                    double a = (i + (k == 0 || k == 3 ? 0 : 1)) * 2.0 / n - 1.0;
                    double b = (j + (k < 2 ? 0 : 1)) * 2.0 / n - 1.0;
                    double off = Math.hypot(a, b);
                    double in = deep * Math.max(0.0, 1.0 - off) * (1.0 - 0.35 * off);
                    corner(k, x + (uv[0][0] * a + uv[1][0] * b) * r + dx * in, y + (uv[0][1] * a + uv[1][1] * b) * r + dy * in,
                        z + (uv[0][2] * a + uv[1][2] * b) * r + dz * in);
                    UV[k * 2] = (float) ((tx + 1.0 + (a * 0.5 + 0.5) * (size - 2.0)) / Glass.WIDE);
                    UV[k * 2 + 1] = (float) ((ty + 1.0 + (0.5 - b * 0.5) * (size - 2.0)) / Glass.HIGH);
                }
                glass.quad(Q, UV, PLAIN, Math.min(1.0, alpha));
            }
        }
    }

    /** One of the ways the air breaks: {@code which} of the webs. */
    private static void web(Glass glass, int which, double x, double y, double z, double dx, double dy, double dz, double r, double deep, double roll, double alpha) {
        pane(glass, which * 512, Glass.WEB_Y, 512, x, y, z, dx, dy, dz, r, deep, roll, alpha);
    }

    /** A strip of the picture ({@code u0} to {@code u1}, {@code v0} to {@code v1}, pixels) laid along {@link #LINE}, {@code wide} to either side, turned to the eye. */
    private static void band(Glass glass, int n, double wide, double tip, double u0, double u1, double v0, double v1, int rgb, double alpha) {
        if (alpha < 0.004) {
            return;
        }
        for (int i = 0; i < n; i++) {
            int p = Math.max(0, i - 1) * 3;
            int q = Math.min(n - 1, i + 1) * 3;
            double tx = LINE[q] - LINE[p];
            double ty = LINE[q + 1] - LINE[p + 1];
            double tz = LINE[q + 2] - LINE[p + 2];
            double x = LINE[i * 3];
            double y = LINE[i * 3 + 1];
            double z = LINE[i * 3 + 2];
            double sx = ty * z - tz * y;
            double sy = tz * x - tx * z;
            double sz = tx * y - ty * x;
            double l = Math.sqrt(sx * sx + sy * sy + sz * sz);
            if (l < 0.03 * Math.sqrt((tx * tx + ty * ty + tz * tz) * (x * x + y * y + z * z)) + 1.0E-9) {
                screen(x, y, z, 0.0);
                sx = RIGHT[0];
                sy = RIGHT[1];
                sz = RIGHT[2];
                l = 1.0;
            }
            double k = (wide + (tip - wide) * i / Math.max(1.0, n - 1.0)) / l;
            SIDES[i * 6] = x - sx * k;
            SIDES[i * 6 + 1] = y - sy * k;
            SIDES[i * 6 + 2] = z - sz * k;
            SIDES[i * 6 + 3] = x + sx * k;
            SIDES[i * 6 + 4] = y + sy * k;
            SIDES[i * 6 + 5] = z + sz * k;
        }
        for (int i = 0; i + 1 < n; i++) {
            System.arraycopy(SIDES, i * 6, Q, 0, 6);
            System.arraycopy(SIDES, i * 6 + 9, Q, 6, 3);
            System.arraycopy(SIDES, i * 6 + 6, Q, 9, 3);
            float a = (float) ((u0 + (u1 - u0) * i / (n - 1.0)) / Glass.WIDE);
            float b = (float) ((u0 + (u1 - u0) * (i + 1) / (n - 1.0)) / Glass.WIDE);
            UV[0] = a;
            UV[1] = (float) (v0 / Glass.HIGH);
            UV[2] = a;
            UV[3] = (float) (v1 / Glass.HIGH);
            UV[4] = b;
            UV[5] = UV[3];
            UV[6] = b;
            UV[7] = UV[1];
            glass.quad(Q, UV, rgb, Math.min(1.0, alpha));
        }
    }

    /** Lightning from one point to another, broken afresh every other tick: the quake's own, {@code wide} half as wide as its picture, or the {@code conqueror}'s. */
    static void bolt(TremorHaki haki, Glass glass, double x, double y, double z, double tx, double ty, double tz, double wide, boolean conqueror, double wild, double alpha, double time, int seed) {
        double l = Math.sqrt((tx - x) * (tx - x) + (ty - y) * (ty - y) + (tz - z) * (tz - z));
        if (conqueror) { // (a round tube, not a line in the middle of a picture: thin for its length, or it is a log)
            haki.strike(x, y, z, tx, ty, tz, Math.min(wide * 0.55, thick(l)), alpha, time, seed);
            return;
        }
        int own = seed + (int) Math.floor(time * 0.5) * 131;
        if (l < 0.02) {
            return;
        }
        double[][] uv = across((tx - x) / l, (ty - y) / l, (tz - z) / l, 0.0);
        int n = Math.max(4, Math.min(14, (int) (l / Math.max(0.15, wide)) + 3));
        for (int i = 0; i < n; i++) {
            double k = i / (n - 1.0);
            double loose = i == 0 || i == n - 1 ? 0.0 : wild;
            double a = loose * (rand(own, i * 2) * 2.0 - 1.0);
            double b = loose * (rand(own, i * 2 + 1) * 2.0 - 1.0);
            LINE[i * 3] = x + (tx - x) * k + uv[0][0] * a + uv[1][0] * b;
            LINE[i * 3 + 1] = y + (ty - y) * k + uv[0][1] * a + uv[1][1] * b;
            LINE[i * 3 + 2] = z + (tz - z) * k + uv[0][2] * a + uv[1][2] * b;
        }
        double row = Glass.BOLT_Y;
        double from = ((own & 1) == 0 ? 0 : 1024) + 4.0;
        double span = Math.min(1016.0, 1016.0 * l / (wide * 16.0) + 260.0);
        double slip = (1016.0 - span) * rand(own, 41);
        boolean flip = (own & 2) == 0;
        band(glass, n, wide, wide * 0.8, flip ? from + slip + span : from + slip, flip ? from + slip : from + slip + span, row + 1.0, row + 127.0, PLAIN, alpha);
    }

    /** A crack running through the air from a point along a unit, {@code far} long when it is done, {@code grown} 0 to 1 of it there. */
    static void crack(Glass glass, double x, double y, double z, double dx, double dy, double dz, double far, double wide, double grown, double bend, double alpha, int seed) {
        double g = clamp(grown);
        if (g < 0.02 || far < 0.05) {
            return;
        }
        double[][] uv = across(dx, dy, dz, rand(seed, 3) * TURN);
        int n = 9;
        for (int i = 0; i < n; i++) {
            double k = i / (n - 1.0) * g;
            double b = bend * far * k * k;
            LINE[i * 3] = x + dx * far * k + uv[0][0] * b;
            LINE[i * 3 + 1] = y + dy * far * k + uv[0][1] * b;
            LINE[i * 3 + 2] = z + dz * far * k + uv[0][2] * b;
        }
        int which = Math.floorMod(seed, 4);
        double u = which % 2 * 1024 + 2.0;
        double v = Glass.BRANCH_Y + which / 2 * 256;
        boolean flip = (seed & 8) == 0;
        band(glass, n, wide, wide, u, u + 1020.0 * g, flip ? v + 255.0 : v + 1.0, flip ? v + 1.0 : v + 255.0, PLAIN, alpha);
    }

    /** A piece of the broken air, tumbling. */
    static void shard(Glass glass, double x, double y, double z, double size, double spin, double alpha, int seed) {
        if (size < 0.01 || alpha < 0.01) {
            return;
        }
        double a = rand(seed, 1) * TURN + spin * (rand(seed, 2) - 0.3);
        double b = rand(seed, 3) * TURN + spin * (0.4 + rand(seed, 4));
        double ca = Math.cos(a);
        double sa = Math.sin(a);
        double cb = Math.cos(b);
        double sb = Math.sin(b);
        double[] u = {ca * cb, sb, sa * cb};
        double[] v = {-ca * sb, cb, -sa * sb};
        tile(Math.floorMod(seed, Glass.SHARDS) * 128, Glass.SHARD_Y, 128, 128);
        for (int i = 0; i < 4; i++) {
            double p = (i == 0 || i == 3 ? -size : size);
            double q = i < 2 ? -size : size;
            corner(i, x + u[0] * p + v[0] * q, y + u[1] * p + v[1] * q, z + u[2] * p + v[2] * q);
        }
        glass.quad(Q, UV, PLAIN, alpha);
    }

    /**
     * The front of a shock: a ring round the unit ({@code dx}, {@code dy}, {@code dz}), {@code r} from its middle to its edge, its wake
     * {@code wide} behind it and drawn {@code lean} blocks back along the unit.
     */
    static void ring(Glass glass, double x, double y, double z, double dx, double dy, double dz, double r, double wide, double lean, double alpha, int seed) {
        if (r < 0.05 || alpha < 0.004) {
            return;
        }
        double[][] uv = across(dx, dy, dz, rand(seed, 5) * TURN);
        int n = r > 6.0 ? 40 : 28;
        double in = Math.max(0.02 * r, r - wide);
        double whole = Math.max(1, Math.round(r * 0.5));
        for (int i = 0; i < n; i++) {
            for (int k = 0; k < 4; k++) {
                double at = (i + (k == 0 || k == 1 ? 0 : 1)) * TURN / n;
                boolean edge = k == 0 || k == 3;
                double far = edge ? r : in;
                double back = edge ? 0.0 : -lean;
                double c = Math.cos(at) * far;
                double s = Math.sin(at) * far;
                corner(k, x + uv[0][0] * c + uv[1][0] * s + dx * back, y + uv[0][1] * c + uv[1][1] * s + dy * back, z + uv[0][2] * c + uv[1][2] * s + dz * back);
                double u = (i + (k == 0 || k == 1 ? 0 : 1)) * whole / n;
                u = u - Math.floor((double) i * whole / n);
                UV[k * 2] = (float) (Math.min(1023.0, u * 1023.0) / Glass.WIDE);
                UV[k * 2 + 1] = (float) ((edge ? Glass.RING_Y + 1.0 : Glass.RING_Y + 127.0) / Glass.HIGH);
            }
            glass.quad(Q, UV, PLAIN, Math.min(1.0, alpha));
        }
    }

    // ------------------------------------------------------------------------------------------------------ the bubble

    /**
     * The quake round a fist at ({@code x}, {@code y}, {@code z}), {@code r} from its middle to its glass: {@code charge} 0 to 1, the cracks that
     * creep over it, and the Conqueror's lightning on it and off it ({@link TremorHaki#around}). It is clear: no darkness is ever drawn on it,
     * in it or behind it (it is not even handed an {@link Ink}).
     */
    public static void bubble(TremorHaki haki, Glass glass, double x, double y, double z, double r, double charge, double time, int seed) {
        if (r < 0.03) {
            return;
        }
        double far = Math.sqrt(x * x + y * y + z * z);
        double shake = (0.012 + 0.03 * charge) * r;
        double px = x + shake * Math.sin(time * 5.1 + seed);
        double py = y + shake * Math.sin(time * 6.3 + seed * 1.7);
        double pz = z + shake * Math.cos(time * 5.7 + seed);
        haki.around(px, py, pz, r, charge, time, seed);
        // the glass stands before the hand it is closed round, and behind the lightning on the side of it that is turned to the eye
        double near = Math.min(0.6 * r, far * 0.45);
        double k = (far - near) / Math.max(1.0E-6, far);
        double gx = px * k;
        double gy = py * k;
        double gz = pz * k;
        double half = r * k / Glass.RIM;
        light(glass, Glass.CYAN, px, py, pz, r * (2.1 + 0.25 * Math.sin(time * 0.8)), 0.09 + 0.15 * charge);
        int frame = Math.floorMod((int) Math.floor(time * 0.7) + seed, Glass.BUBBLES);
        tile(frame * 256, 0, 256, 256);
        sprite(glass, gx, gy, gz, half, 0.0, PLAIN, 1.0);
        if (charge > 0.04) {
            int stage = Math.min(7, (int) (charge * 8.0));
            tile(stage * 256, Glass.CRAZE_Y, 256, 256);
            double beat = 0.72 + 0.28 * Math.sin(time * 1.9 + seed);
            sprite(glass, gx * 0.999, gy * 0.999, gz * 0.999, half * 1.005, Math.floor(time * 0.16) * 2.4 + seed, PLAIN, beat);
        }
    }

    // ------------------------------------------------------------------------------------------------------ the air broken

    public static final int SHATTER_LIFE = 34;

    /**
     * The air struck at ({@code x}, {@code y}, {@code z}) along the unit ({@code dx}, {@code dy}, {@code dz}), {@code age} ticks ago, {@code r}
     * across at its widest: it breaks like a pane, one pane behind the other, and the cracks run on through the air the way of the blow, the
     * Conqueror's lightning with them; then it all comes down in pieces. Nothing of it is dark: it is not handed an {@link Ink}.
     * {@code hold}: how many ticks the broken air stands still before it gives.
     */
    public static void shatter(TremorHaki haki, Glass glass, double x, double y, double z, double dx, double dy, double dz, double r, double hold, double age, double floor, double time,
                               int seed) {
        if (age < 0.0 || age > hold + SHATTER_LIFE) {
            return;
        }
        double gives = age - hold;
        double out = snap(age + 0.6, 3.0);
        double stays = 1.0 - ramp(gives, 2.0, 9.0);
        burst(haki, glass, x + dx * r * 0.25, y + dy * r * 0.25, z + dz * r * 0.25, r * 1.05, Math.min(hold + 4.0, 8.0), age, seed);
        flash(glass, x, y, z, r * (0.55 + 0.10 * age), 1.0 - ramp(age, 0.5, 4.0), seed + (int) age);
        if (stays > 0.0) {
            double jerk = gives < 0.0 ? 0.02 * r * Math.sin(age * 9.0) : 0.0;
            double deep = r * (0.30 + 0.16 * ramp(age, 0.0, hold + 2.0));
            web(glass, Math.floorMod(seed, 3), x + dx * jerk, y + dy * jerk, z + dz * jerk, dx, dy, dz, r * out, deep, seed * 0.9, stays);
            for (int i = 0; i < 5; i++) { // and the cracks run on past the pane, every way
                int own = seed + 500 + i * 13;
                double a = (i + 0.6 * rand(own, 1)) * TURN / 5.0;
                double[][] uv = across(dx, dy, dz, a);
                double lean = 0.3 * (rand(own, 2) - 0.2);
                double[] w = DarkArt.unit(uv[0][0] + dx * lean, uv[0][1] + dy * lean, uv[0][2] + dz * lean);
                crack(glass, x + w[0] * r * 0.4, y + w[1] * r * 0.4, z + w[2] * r * 0.4, w[0], w[1], w[2], r * (0.65 + 0.5 * rand(own, 4)), r * 0.26, snap(age, 4.0), 0.06, stays, own);
            }
            light(glass, Glass.WHITE, x + dx * r * 0.2, y + dy * r * 0.2, z + dz * r * 0.2, r * (0.34 + 0.04 * Math.sin(time * 3.1)), 0.75 * stays);
            through(haki, glass, x, y, z, dx, dy, dz, r * 0.22, r * 3.0 * snap(age + 0.4, 5.0), 4, r * 0.42, stays, floor, time, seed + 40);
        }
        for (int i = 0; i < 3; i++) {
            double k = age - i * 1.5;
            if (k > 0.0 && k < hold + 9.0) {
                double a = (i + rand(seed + i * 7 + (int) Math.floor(time * 0.5) * 5, 3)) * TURN / 3.0;
                double[][] uv = across(dx, dy, dz, a);
                double f = r * (1.0 + 0.6 * rand(seed + i, 4));
                haki.strike(x, y, z, x + uv[0][0] * f + dx * r * 0.3, Math.max(floor, y + uv[0][1] * f + dy * r * 0.3), z + uv[0][2] * f + dz * r * 0.3, thick(f), 1.0, time + i, seed + i * 29);
            }
        }
        if (gives < 0.0) {
            return;
        }
        pieces(glass, x, y, z, dx, dy, dz, r, 18, gives, floor, seed);
    }

    /**
     * The air cracked along the unit ({@code dx}, {@code dy}, {@code dz}) from ({@code x}, {@code y}, {@code z}), {@code far} by now: {@code many}
     * cracks side by side, as thick as an arm, out of {@code r} round its middle and spreading, lightning of the Conqueror's leaping between them.
     */
    private static void through(TremorHaki haki, Glass glass, double x, double y, double z, double dx, double dy, double dz, double r, double far, int many, double wide, double alpha, double floor,
                                double time, int seed) {
        if (far < 0.1 || alpha < 0.02) {
            return;
        }
        for (int i = 0; i < many; i++) {
            int own = seed + i * 31;
            double[][] uv = across(dx, dy, dz, (i + 0.6 * rand(own, 1)) * TURN / many);
            double f = r * (0.25 + 0.75 * rand(own, 2));
            double lean = i == 0 ? 0.02 : 0.05 + 0.17 * rand(own, 3);
            double[] w = DarkArt.unit(dx + uv[0][0] * lean, Math.max(dy + uv[0][1] * lean, far > 0.5 ? (floor + 0.3 - y) / far : -1.0), dz + uv[0][2] * lean);
            crack(glass, x + uv[0][0] * f, Math.max(floor + 0.2, y + uv[0][1] * f), z + uv[0][2] * f, w[0], w[1], w[2], far * (0.62 + 0.38 * rand(own, 4)), wide * (0.7 + 0.6 * rand(own, 5)), 1.0,
                0.05 * (rand(own, 6) * 2.0 - 1.0), alpha, own);
        }
        for (int i = 0; i < 3; i++) {
            int own = seed + 300 + i * 17 + (int) Math.floor(time * 0.5) * 7;
            double from = far * 0.55 * rand(own, 1);
            double to = from + far * (0.3 + 0.15 * rand(own, 2));
            double[][] a = across(dx, dy, dz, rand(own, 3) * TURN);
            double[][] b = across(dx, dy, dz, rand(own, 4) * TURN);
            double fa = r * 1.2 + from * 0.14;
            double fb = r * 1.2 + to * 0.14;
            haki.strike(x + dx * from + a[0][0] * fa, Math.max(floor + 0.1, y + dy * from + a[0][1] * fa), z + dz * from + a[0][2] * fa, x + dx * to + b[0][0] * fb,
                Math.max(floor + 0.1, y + dy * to + b[0][1] * fb), z + dz * to + b[0][2] * fb, 0.05 + 0.02 * far * 0.3, alpha, time, own);
        }
    }

    /** How thick the Conqueror's lightning is for its length: a round tube is a log where it is short. */
    private static double thick(double l) {
        return 0.05 + 0.028 * l;
    }

    /** The pieces of a broken pane, {@code age} ticks after it gave: blown on the way of the blow, tumbling, falling. */
    private static void pieces(Glass glass, double x, double y, double z, double dx, double dy, double dz, double r, int many, double age, double floor, int seed) {
        for (int i = 0; i < many; i++) {
            int own = seed + 900 + i * 19;
            double a = i * 2.39996;
            double off = Math.sqrt((i + 0.5) / many) * r * 0.9;
            double[][] uv = across(dx, dy, dz, a);
            double fast = (0.25 + 0.75 * rand(own, 1)) * 0.20 * Math.sqrt(r);
            double gone = (1.0 - Math.pow(0.90, age)) / 0.10;
            double ahead = gone * fast * 2.3 * (1.25 - off / r);
            double wide = off + gone * fast * 0.9;
            double px = x + uv[0][0] * wide + dx * ahead;
            double py = y + uv[0][1] * wide + dy * ahead - 0.016 * age * age * (0.6 + 0.6 * rand(own, 5));
            double pz = z + uv[0][2] * wide + dz * ahead;
            double life = 14.0 + 18.0 * rand(own, 6);
            double left = (1.0 - ramp(age, life * 0.6, life)) * (py < floor ? 0.0 : 1.0);
            double size = r * (0.08 + 0.24 * rand(own, 7) * rand(own, 8));
            shard(glass, px, py, pz, size, age * 0.35, left, own);
        }
    }

    // ------------------------------------------------------------------------------------------------------ the shock

    public static double shockLife(double reach, double speed) {
        return reach / speed + 7.0;
    }

    /** The shock racing out of a blow along a unit, {@code reach} far at {@code speed} a tick, {@code r} across where it ends: fronts of it, one behind the other. */
    public static void shock(Glass glass, double x, double y, double z, double dx, double dy, double dz, double reach, double speed, double r, double age, int seed) {
        for (int i = 0; i < 4; i++) {
            double far = (age - i * 1.1) * speed;
            if (far <= 0.0) {
                continue;
            }
            double k = Math.min(1.0, far / reach);
            double fades = 1.0 - ramp(far, reach * 0.75, reach * 1.05 + speed * 3.0);
            double at = Math.min(far, reach);
            double wide = r * (0.25 + 0.75 * Math.pow(k, 0.7)) * (1.0 - 0.16 * i);
            ring(glass, x + dx * at, y + dy * at, z + dz * at, dx, dy, dz, wide, wide * (0.55 - 0.08 * i), wide * (0.95 - 0.1 * i), fades * (0.95 - 0.17 * i), seed + i);
        }
    }

    /** A shock going out over the ground from ({@code x}, {@code y}, {@code z}), {@code r} by now of {@code most}. */
    public static void sweep(Glass glass, double x, double y, double z, double r, double most, int seed) {
        double fades = 1.0 - ramp(r, most * 0.6, most);
        ring(glass, x, y + 0.35, z, 0.0, 1.0, 0.0, r, 1.2 + r * 0.22, -(0.5 + 0.10 * r), fades, seed);
        ring(glass, x, y + 0.9, z, 0.0, 1.0, 0.0, r * 0.82, 0.8 + r * 0.15, -(0.9 + 0.16 * r), fades * 0.7, seed + 3);
    }

    // ------------------------------------------------------------------------------------------------------ the darkness's own hand

    /**
     * The other hand, the darkness's: the whole forearm gone in a tall torn fire of it, from the elbow ({@code ex}, {@code ey}, {@code ez}) to
     * the fist ({@code x}, {@code y}, {@code z}) and far over it. {@code size}: how tall it stands over the fist.
     */
    public static void plume(Ink ink, double ex, double ey, double ez, double x, double y, double z, double size, double time, int seed) {
        if (size < 0.05) {
            return;
        }
        double[] up = DarkArt.unit(x - ex, y - ey + 0.35, z - ez);
        screen(x, y, z, 0.0);
        double rx = RIGHT[0];
        double ry = RIGHT[1];
        double rz = RIGHT[2];
        DarkArt.mass(ink, x + up[0] * size * 0.10, y + up[1] * size * 0.10, z + up[2] * size * 0.10, size * 0.30, 0, true, time * 1.2, seed);
        for (int i = 0; i < 11; i++) {
            int own = seed + 30 + i * 37;
            double side = (i % 2 == 0 ? 1.0 : -1.0) * (i + 1) / 12.0; // the middle ones tallest
            double k = 0.15 + 0.8 * rand(own, 1);
            double fx = ex + (x - ex) * k + rx * side * size * 0.17;
            double fy = ey + (y - ey) * k + ry * side * size * 0.17;
            double fz = ez + (z - ez) * k + rz * side * size * 0.17;
            double lean = side * 0.75 + 0.10 * Math.sin(time * 0.21 + i);
            double tall = size * (1.25 - 0.75 * Math.abs(side)) * (0.8 + 0.35 * rand(own, 2));
            DarkArt.lick(ink, fx, fy, fz, up[0] + rx * lean, up[1] + ry * lean, up[2] + rz * lean, tall, size * (0.17 - 0.06 * Math.abs(side)), time * 1.2, own);
        }
        for (int i = 0; i < 5; i++) { // torn off it, going up
            int own = seed + 700 + i * 29;
            double life = 9.0 + 5.0 * rand(own, 1);
            double k = (time * 0.8 + i * 3.1) % life / life;
            double off = (rand(own + (int) Math.floor((time * 0.8 + i * 3.1) / life) * 11, 2) * 2.0 - 1.0) * size * 0.45;
            double far = size * (0.7 + 0.9 * k);
            DarkArt.scrap(ink, x + up[0] * far + rx * off, y + up[1] * far + ry * off, z + up[2] * far + rz * off, size * 0.10 * (1.0 - k), own, time);
        }
    }

    // ------------------------------------------------------------------------------------------------------ the ground torn up

    public static final int RENT = 40;

    /**
     * The left fist thrown down past the hip, {@code age} ticks ago, at ({@code x}, {@code y}, {@code z}) along the unit ({@code dx}, {@code dy},
     * {@code dz}): a star of cracks as thick as an arm springs from it into the air on every side, {@code r} to its points, with the
     * Conqueror's lightning in it. The ground it throws up is {@link TremorRock#fan}'s.
     */
    public static void rend(TremorHaki haki, Glass glass, double x, double y, double z, double dx, double dy, double dz, double r, double age, double floor, double time, int seed) {
        if (age < 0.0 || age > RENT) {
            return;
        }
        double out = snap(age + 0.5, 3.0) * (1.0 + 0.06 * ramp(age, 3.0, 14.0));
        double stays = 1.0 - ramp(age, 11.0, 19.0);
        burst(haki, glass, x + dx * 0.4, y + dy * 0.4, z + dz * 0.4, r * 0.62, 6.0, age, seed);
        flash(glass, x, y, z, r * (0.40 + 0.06 * age), 1.0 - ramp(age, 0.5, 4.5), seed + (int) age);
        if (stays > 0.0) {
            web(glass, Glass.CRACKS, x + dx * 0.3, y + dy * 0.3, z + dz * 0.3, dx, dy, dz, r * out, r * 0.10, seed * 0.9, stays);
            for (int i = 0; i < 6; i++) { // and out of the star toward what it was thrown at
                int own = seed + 300 + i * 13;
                double[][] uv = across(dx, dy, dz, (i + 0.6 * rand(own, 1)) * TURN / 6.0);
                double on = 0.35 + 0.9 * rand(own, 2);
                double[] w = DarkArt.unit(uv[0][0] + dx * on, uv[0][1] + dy * on, uv[0][2] + dz * on);
                crack(glass, x + w[0] * 0.2, y + w[1] * 0.2, z + w[2] * 0.2, w[0], w[1], w[2], r * (0.9 + 0.5 * rand(own, 4)), r * 0.26, out, 0.05, stays, own);
            }
            light(glass, Glass.WHITE, x, y, z, r * (0.26 + 0.03 * Math.sin(time * 3.1)), 0.85 * stays);
            for (int i = 0; i < 4; i++) {
                int own = seed + 60 + i * 29 + (int) Math.floor(time * 0.5) * 5;
                double[][] uv = across(dx, dy, dz, (i + rand(own, 3)) * TURN / 4.0);
                double f = r * (0.7 + 0.6 * rand(own, 4));
                double on = r * (0.2 + 0.6 * rand(own, 5));
                haki.strike(x, y, z, x + uv[0][0] * f + dx * on, Math.max(floor + 0.1, y + uv[0][1] * f + dy * on), z + uv[0][2] * f + dz * on, thick(f), stays, time, own);
            }
        }
        pieces(glass, x, y, z, dx, dy, dz, r * 0.8, 14, age - 11.0, floor, seed);
    }

    // ------------------------------------------------------------------------------------------------------ the end of everything

    public static final int ENDS = 64;

    /**
     * The blow struck up in the sky at ({@code hx}, {@code hy}, {@code hz}) and landed on ({@code x}, {@code floor}, {@code z}), {@code age}
     * ticks ago, {@code r} the reach of it: cracks as thick as trees stand between the two, the Conqueror's lightning with them, the ground is
     * broken like a pane from its middle out, and ring after ring goes over it.
     */
    public static void end(TremorHaki haki, Glass glass, double hx, double hy, double hz, double x, double floor, double z, double r, double age, double time, int seed) {
        if (age < 0.0 || age > ENDS) {
            return;
        }
        burst(haki, glass, x, floor + 1.5, z, r * 0.95, 12.0, age, seed);
        flash(glass, x, floor + 1.5, z, r * (0.5 + 0.03 * age), 1.0 - ramp(age, 1.0, 7.0), seed + (int) age / 2);
        double stands = 1.0 - ramp(age, 20.0, 32.0);
        if (stands > 0.01) {
            for (int i = 0; i < 6; i++) { // from the fist to the ground
                int own = seed + 400 + i * 23;
                double a = (i + 0.6 * rand(own, 1)) * TURN / 6.0;
                double f = i == 0 ? 0.0 : r * (0.25 + 0.55 * rand(own, 2));
                between(glass, hx, hy, hz, x + Math.cos(a) * f, floor, z + Math.sin(a) * f, 1.6 + 0.8 * rand(own, 3), snap(age + 1.0, 2.0), stands, own);
            }
            for (int i = 0; i < 6; i++) {
                int own = seed + 900 + i * 31 + (int) Math.floor(time * 0.34) * 7;
                double a = (i + rand(own, 1)) * TURN / 6.0;
                double f = r * (0.15 + 0.75 * rand(own, 2));
                double k = i < 3 ? 0.0 : 0.35 + 0.3 * rand(own, 3); // (three of them all the way, the others over the ground)
                double b = a + 0.9;
                haki.strike(i < 3 ? hx : x + Math.cos(b) * r * 0.9, i < 3 ? hy : floor + r * k, i < 3 ? hz : z + Math.sin(b) * r * 0.9, x + Math.cos(a) * f, floor + 0.2, z + Math.sin(a) * f, 0.42, stands, time, own);
            }
            light(glass, Glass.WHITE, x, floor + 1.0, z, r * 0.30, 0.8 * stands);
        }
        double broken = 1.0 - ramp(age, 36.0, 52.0);
        if (broken > 0.0) { // the ground, seen from over it
            pane(glass, Math.floorMod(seed, 3) * 512, Glass.WEB_Y, 512, x, floor + 0.09, z, 0.0, 1.0, 0.0, r * 1.12 * snap(age + 0.5, 4.0), 0.0, seed * 0.7, broken);
        }
        for (int i = 0; i < 4; i++) { // rings standing in the middle of it, one within the other, going out slowly
            double k = (age * 0.022 + i * 0.25) % 1.0;
            ring(glass, x, floor + 0.15 + 0.02 * i, z, 0.0, 1.0, 0.0, r * (0.08 + 0.62 * k), r * 0.07, 0.0, broken * snap(age, 4.0) * Math.sin(Math.PI * Math.min(1.0, k * 1.1)) * 0.8, seed + i * 9);
        }
        for (int i = 0; i < 3; i++) {
            double t = age - i * 5.0;
            if (t > 0.0) {
                sweep(glass, x, floor, z, r * 1.7 * snap(t, 20.0), r * 1.72, seed + i * 7);
            }
        }
        for (int i = 0; i < 20; i++) { // pieces of the air thrown up, and down again
            int own = seed + 2200 + i * 29;
            double a = i * 2.39996;
            double go = 0.25 + 0.55 * rand(own, 1);
            double up = 0.7 + 1.1 * rand(own, 2);
            double py = floor + up * age - 0.035 * age * age;
            if (py > floor && age > 0.5) {
                double f = 1.0 + go * age;
                shard(glass, x + Math.cos(a) * f, py, z + Math.sin(a) * f, 0.45 + 1.0 * rand(own, 3) * rand(own, 4), age * 0.3, 1.0 - ramp(age, 34.0, 50.0), own);
            }
        }
    }

    /** A crack from one place to another, {@code grown} of the way there. */
    private static void between(Glass glass, double x, double y, double z, double tx, double ty, double tz, double wide, double grown, double alpha, int seed) {
        double l = Math.sqrt((tx - x) * (tx - x) + (ty - y) * (ty - y) + (tz - z) * (tz - z));
        if (l > 0.1) {
            crack(glass, x, y, z, (tx - x) / l, (ty - y) / l, (tz - z) / l, l, wide, grown, 0.05 * (rand(seed, 6) * 2.0 - 1.0), alpha, seed);
        }
    }

    // ------------------------------------------------------------------------------------------------------ the full charge

    public static final int RUINS = 54;

    /**
     * The whole air struck at ({@code x}, {@code y}, {@code z}) along the unit ({@code dx}, {@code dy}, {@code dz}), {@code age} ticks ago: for
     * {@code hold} ticks it stands cracked from the ground to far overhead, pane behind pane; then the blow goes through it, the air cracking all
     * along its way with the Conqueror's lightning wound about it and the shock racing ahead, {@code reach} far and {@code r} across, and every
     * pane on its way breaks.
     */
    public static void ruin(TremorHaki haki, Glass glass, double x, double y, double z, double dx, double dy, double dz, double r, double reach, double speed, double hold, double age,
                            double floor, double time, int seed) {
        if (age < 0.0 || age > hold + RUINS) {
            return;
        }
        double gives = age - hold;
        double stays = 1.0 - ramp(gives, 1.0, 6.0);
        double flash = 1.0 - ramp(age, 0.5, 4.0);
        flash(glass, x, y, z, r * (0.34 + 0.08 * age), flash, seed + (int) age);
        if (stays > 0.0) {
            double creeps = 1.0 + 0.10 * ramp(age, 3.0, hold);
            double out = snap(age + 0.7, 2.6) * creeps;
            double tight = gives < 0.0 ? 0.006 * r * Math.sin(age * 9.0) : 0.0;
            for (int i = 1; i >= 0; i--) { // one pane behind the other, each turned its own way
                double back = r * 0.55 * i;
                web(glass, (seed + i) % 3, x + dx * (back + tight), y + dy * (back + tight) + 0.10 * r * i, z + dz * (back + tight), dx, dy, dz, r * (1.0 - 0.35 * i) * out, r * (0.26 - 0.10 * i),
                    seed * 0.9 + i * 1.3, (1.0 - 0.35 * i) * stays);
            }
            for (int i = 0; i < 6; i++) {
                int own = seed + 500 + i * 13;
                double[][] uv = across(dx, dy, dz, (i + 0.6 * rand(own, 1)) * TURN / 6.0);
                double lean = 0.5 * (rand(own, 2) - 0.25);
                double[] w = DarkArt.unit(uv[0][0] + dx * lean, uv[0][1] + dy * lean, uv[0][2] + dz * lean);
                crack(glass, x + w[0] * r * 0.4, y + w[1] * r * 0.4, z + w[2] * r * 0.4, w[0], w[1], w[2], r * (0.8 + 0.8 * rand(own, 4)), r * 0.24, snap(age, 4.0), 0.06, stays, own);
            }
            light(glass, Glass.WHITE, x + dx * r * 0.06, y + dy * r * 0.06, z + dz * r * 0.06, r * (0.16 + 0.10 * ramp(age, 0.0, hold)), 0.85 * stays);
            through(haki, glass, x, y, z, dx, dy, dz, r * 0.12, r * 1.5 * snap(age, 8.0), 4, r * 0.20, stays, floor, time, seed + 640);
            for (int i = 0; i < 6; i++) {
                int own = seed + 60 + i * 29 + (int) Math.floor(time * 0.5) * 5;
                double[][] uv = across(dx, dy, dz, rand(own, 3) * TURN);
                double a = r * 0.12;
                double b = r * (0.55 + 0.65 * rand(own, 4));
                bolt(haki, glass, x + uv[0][0] * a, y + uv[0][1] * a, z + uv[0][2] * a, x + uv[0][0] * b, Math.max(floor, y + uv[0][1] * b), z + uv[0][2] * b, r * 0.07, true, 0.0, stays, time, own);
            }
        }
        if (gives < 0.0) {
            return;
        }
        double head = Math.min(reach, gives * speed);
        double left = 1.0 - ramp(gives, reach / speed, reach / speed + 12.0);
        double hx = x + dx * head;
        double hy = y + dy * head;
        double hz = z + dz * head;
        burst(haki, glass, x + dx * r * 0.2, y + dy * r * 0.2, z + dz * r * 0.2, r * 1.05, 9.0, gives, seed + 3);
        flash(glass, x, y, z, r, 1.0 - ramp(gives, 0.0, 6.0), seed + 3 + (int) gives);
        if (left > 0.02) {
            double body = head * Math.min(1.0, left * 1.3);
            through(haki, glass, x, y, z, dx, dy, dz, r * 0.30, head, 5, r * 0.30, left, floor, time, seed + 1100);
            for (int i = 0; i < 4; i++) { // its white heart, going with the head of it
                double back = Math.min(body, i * r * 0.28);
                light(glass, Glass.WHITE, hx - dx * back, Math.max(floor + 0.8, hy - dy * back), hz - dz * back, r * (0.55 - 0.07 * i), (0.8 - 0.14 * i) * left);
            }
            burst(haki, glass, hx, Math.max(floor + 0.8, hy), hz, r * 0.75, 8.0, 2.0 + 0.1 * (gives % 1.0), seed + 9 + (int) gives);
            for (int i = 0; i < 4; i++) { // the Conqueror's lightning runs along it, from the fist to the head of it
                int own = seed + 1200 + i * 37 + (int) Math.floor(time * 0.34) * 11;
                double[][] a = across(dx, dy, dz, i * TURN / 4.0 + rand(own, 1));
                double[][] b = across(dx, dy, dz, i * TURN / 4.0 + 1.0 + rand(own, 2));
                double near = head - body * (i % 2 == 0 ? 1.0 : 0.6);
                double wa = r * 0.16;
                double wb = r * (0.35 + 0.35 * rand(own, 3));
                haki.strike(x + dx * near + a[0][0] * wa, Math.max(floor + 0.1, y + dy * near + a[0][1] * wa), z + dz * near + a[0][2] * wa, hx + b[0][0] * wb,
                    Math.max(floor + 0.1, hy + b[0][1] * wb), hz + b[0][2] * wb, 0.34, left, time + i, own);
            }
        }
        for (int i = 0; i < 6; i++) { // the fronts of the shock, one behind the other, each as wide as a house
            double far = (gives - i * 1.3) * speed * 1.08;
            if (far <= 0.0) {
                continue;
            }
            double k = Math.min(1.0, far / reach);
            double wide = r * (0.55 + 1.05 * Math.pow(k, 0.6)) * (1.0 - 0.07 * i);
            double at = Math.min(far, reach * 1.04);
            ring(glass, x + dx * at, y + dy * at, z + dz * at, dx, dy, dz, wide, wide * 0.55, wide * 0.8, (1.0 - ramp(far, reach * 0.8, reach * 1.05 + speed * 5.0)) * (1.0 - 0.12 * i), seed + i);
        }
        for (int i = 0; i < 4; i++) { // the air on its way breaks as it goes through
            int own = seed + 1500 + i * 53;
            double f = reach * (0.14 + 0.24 * i);
            double since = gives - f / speed;
            if (since > -0.5 && since < 24.0) {
                double turn = rand(own, 1) * TURN;
                double[][] uv = across(dx, dy, dz, turn);
                double side = r * 0.35 * rand(own, 2);
                double px = x + dx * f + uv[0][0] * side;
                double py = y + dy * f + Math.abs(uv[0][1]) * side;
                double pz = z + dz * f + uv[0][2] * side;
                web(glass, i % 3, px, py, pz, dx, dy, dz, r * (0.85 + 0.25 * rand(own, 3)) * snap(since + 1.0, 2.5), r * 0.25, turn, 1.0 - ramp(since, 3.0, 8.0));
                if (since > 1.0) {
                    pieces(glass, px, py, pz, dx, dy, dz, r * 0.8, 9, since - 1.0, floor, own);
                }
            }
        }
        pieces(glass, x, y, z, dx, dy, dz, r, 34, gives, floor, seed);
        for (int i = 0; i < 7; i++) { // lightning stands between the torn ground and the sky, and is thrown down all along the way, blow after blow
            int own = seed + 1800 + i * 41 + (int) Math.floor(gives / 4.0) * 17;
            double f = Math.min(head, reach * 0.7) * (0.12 + 0.88 * rand(own, 1));
            double side = r * 0.9 * (rand(own, 2) * 2.0 - 1.0);
            double sx = -dz;
            double sz = dx;
            double high = r * (0.9 + 0.9 * rand(own, 3));
            double there = (1.0 - ramp(gives, 24.0, 40.0)) * (1.0 - 0.5 * (gives % 4.0) / 4.0);
            if (there > 0.05) {
                haki.strike(x + dx * f + sx * side + r * 0.5 * (rand(own, 4) - 0.5), floor + high, z + dz * f + sz * side, x + dx * f + sx * side, floor + 0.1, z + dz * f + sz * side, 0.42, there, time + i, own);
            }
        }
        for (int i = 0; i < TremorScenes.AFTER.length; i++) { // and each time the ground heaves again a ring of shock goes out over it
            double since = gives - TremorScenes.AFTER[i];
            if (since > 0.0 && since < 16.0) {
                double f = 1.1 * TremorScenes.AFTER[i];
                sweep(glass, x + dx * f, floor + 0.3, z + dz * f, r * 1.7 * snap(since, 12.0), r * 1.75, seed + 2700 + i);
            }
        }
        double ends = gives - reach / speed;
        if (ends >= 0.0) {
            double ex = x + dx * reach;
            double ez = z + dz * reach;
            double ey = Math.max(floor, y + dy * reach - 2.0);
            burst(haki, glass, ex, ey + 2.0, ez, r * 1.4, 14.0, ends, seed + 2500);
            for (int i = 0; i < 2; i++) {
                if (ends > i * 3.0) {
                    sweep(glass, ex, ey, ez, r * 1.9 * snap(ends - i * 3.0, 15.0), r * 1.92, seed + 2500 + i * 5);
                }
            }
        }
    }

    // ------------------------------------------------------------------------------------------------------ the theft

    /** The ground cracked round a place, seen from above: {@code r} from its middle to its edge. */
    private static void ground(Glass glass, int which, double x, double floor, double z, double r, double roll, double alpha) {
        pane(glass, 1024 + Math.floorMod(which, 4) * 256, Glass.FLARE_Y, 256, x, floor + 0.018, z, 0.0, 1.0, 0.0, r, 0.0, roll, alpha);
    }

    /**
     * What is seen of the theft ({@link TremorScenes}) beside the two and the cloth, {@code t} ticks in, round ({@code x}, {@code floor},
     * {@code z}), the middle between them, {@code ax}, {@code az} the way the robbed one faces: every blow beneath the cloth lights its hem,
     * cracks the ground and drives black smoke and lightning out from under it; and when it is off, the air stands broken on the side of the
     * one hand and black on the other's.
     */
    public static void beneath(Ink ink, TremorHaki haki, Glass glass, double x, double floor, double z, double ax, double az, double t, double time, int seed) {
        double sx = az; // to the left of who stands there at the end
        double sz = -ax;
        for (int i = 0; i < TremorScenes.BEATS.length; i++) {
            double since = t - TremorScenes.BEATS[i];
            double big = 0.55 + 0.15 * i;
            double left = t < TremorScenes.OFF ? 1.0 : Math.max(0.0, 1.0 - (t - TremorScenes.OFF) / 70.0);
            if (since < 0.0 || left <= 0.0) {
                continue;
            }
            double lit = Math.pow(Math.max(0.0, 1.0 - since / 14.0), 1.5);
            ground(glass, i, x, floor + 0.002 * i, z, (2.9 + 0.75 * i) * snap(since, 4.0), i * 1.9, (0.30 + 0.70 * lit) * left);
            if (since > 13.0) {
                continue;
            }
            light(glass, Glass.CYAN, x, floor + 0.3, z, 4.6 * big, 0.38 * lit);
            int many = 4 + 2 * i;
            for (int k = 0; k < many; k++) {
                int own = seed + i * 71 + k * 13;
                double a = (k + 0.6 * rand(own, 1)) * TURN / many;
                double c = Math.cos(a);
                double s = Math.sin(a);
                double from = 1.75 + 0.25 * rand(own, 2);
                double out = from + (1.0 + 1.9 * rand(own, 3)) * big;
                if (lit > 0.12) {
                    bolt(haki, glass, x + c * from, floor + 0.12, z + s * from, x + c * out, floor + 0.1 + 0.9 * rand(own, 4) * big, z + s * out, 0.24 * big, k % 2 == 1, 0.2, lit, time, own);
                }
                double puff = Math.sin(Math.PI * clamp(since / 13.0));
                double go = from + 0.8 * Math.min(0.8, big) * (1.0 - Math.pow(1.0 - clamp(since / 13.0), 2.0));
                DarkArt.fire(ink, x + c * go, floor - 0.04, z + s * go, 0.34 * Math.min(0.8, big), 0.95 * Math.min(0.8, big) * puff, 4, c * 0.35, s * 0.35, time, own + 5);
            }
        }
        double off = t - TremorScenes.OFF;
        if (off < 0.0) {
            return;
        }
        double gone = 1.0 - ramp(t, TremorScenes.CLOSES, TremorScenes.CLOSES + 9.0);
        if (off < 12.0) {
            flash(glass, x + ax * 0.9, floor + 1.2, z + az * 0.9, 2.8, 0.75 * Math.pow(1.0 - off / 12.0, 1.8), seed);
            ring(glass, x + ax * 0.9, floor + 0.3, z + az * 0.9, 0.0, 1.0, 0.0, 0.8 + off * 0.62, 1.9, 0.0, 1.0 - off / 12.0, seed);
        }
        // the one side: the air itself, broken from the ground up
        double grown = snap(off, 5.0);
        double[][] webs = {{2.3, 1.9, -0.7, 2.5}, {1.6, 4.1, -1.3, 2.3}, {4.3, 3.2, -0.2, 2.2}, {3.9, 0.8, 0.5, 1.5}};
        for (int i = 0; i < webs.length; i++) {
            double[] w = webs[i];
            double own = snap(off - i * 1.5, 5.0);
            web(glass, i % (Glass.CRACKS), x + sx * w[0] + ax * w[2], floor + w[1], z + sz * w[0] + az * w[2], ax * 0.96 - sx * 0.28, 0.0, az * 0.96 - sz * 0.28, w[3] * own, 0.0, i * 1.1 + 0.4,
                0.95 * gone * (off > 0.0 ? 1.0 : 0.0));
        }
        int beat = (int) Math.floor(time / 5.0);
        for (int i = 0; i < 3; i++) {
            int own = seed + beat * 17 + i * 5;
            double a = (rand(own, 1) - 0.5) * 2.4;
            double b = 1.3 + 3.6 * rand(own, 2);
            if (rand(own, 6) < 0.7 * gone) {
                bolt(haki, glass, x + sx * (1.5 + a * 0.2), floor + b, z + sz * (1.5 + a * 0.2), x + sx * (3.4 + a), floor + b + 1.6 * (rand(own, 3) - 0.5), z + sz * (3.4 + a), 0.26, i != 0, 0.35,
                    grown * gone, time, own);
            }
        }
        // the other: nothing but black, standing higher than a man
        for (int i = 0; i < 5; i++) {
            double far = 1.9 + 0.95 * i;
            double deep = -0.9 + 0.5 * Math.sin(i * 2.1);
            double own = snap(off - 1.0 - i, 7.0) * gone;
            if (own > 0.02) {
                DarkArt.fire(ink, x - sx * far + ax * deep, floor - 0.05, z - sz * far + az * deep, 0.75, (2.6 + 0.9 * Math.sin(i * 1.7 + 0.5)) * own, 7, -sx * 0.15, -sz * 0.15, time, seed + i * 31);
            }
        }
    }

    // ------------------------------------------------------------------------------------------------------ the eyes

    /**
     * A face's eyes alight, in the very pixels its skin has them in: {@code face} is the corner of the face its eyes are measured from (x, y, z)
     * and the way one pixel goes across and down it (three each); {@code eyes} where they are ({@link SkinEyes#of}). The iris burns, what is
     * white of an eye is filled with the red of it, and the light lies close about the lids.
     */
    public static void eyes(Glass glass, double[] face, double[] eyes, double lit, double time) {
        double beat = 1.0 + 0.05 * Math.sin(time * 0.9);
        double far = Math.sqrt(face[0] * face[0] + face[1] * face[1] + face[2] * face[2]);
        double spread = 1.1 + 0.05 * far; // (an eye far off is a pixel of the screen: its light is what is seen of it)
        for (int i = 0; i < 2; i++) {
            double top = eyes[SkinEyes.TOP];
            double low = eyes[SkinEyes.LOW];
            double a = i == 0 ? eyes[SkinEyes.OUTER] : SkinEyes.FACE - eyes[SkinEyes.INNER];
            double b = i == 0 ? eyes[SkinEyes.INNER] : SkinEyes.FACE - eyes[SkinEyes.OUTER];
            double iris = i == 0 ? eyes[SkinEyes.IRIS] : SkinEyes.FACE - 1.0 - eyes[SkinEyes.IRIS];
            double shine = 0.55 * lit * beat; // (round the eye, not over it: what lies one over the other here may be drawn either way round)
            lid(glass, Glass.LIDS, face, a - spread, b + spread, top - spread, low + spread, a - spread, a, top, low, 0xFFFFFF, shine);
            lid(glass, Glass.LIDS, face, a - spread, b + spread, top - spread, low + spread, b, b + spread, top, low, 0xFFFFFF, shine);
            lid(glass, Glass.LIDS, face, a - spread, b + spread, top - spread, low + spread, a - spread, b + spread, top - spread, top, 0xFFFFFF, shine);
            lid(glass, Glass.LIDS, face, a - spread, b + spread, top - spread, low + spread, a - spread, b + spread, low, low + spread, 0xFFFFFF, shine);
            lid(glass, Glass.EYE, face, a, iris, top, low, a, iris, top, low, 0x8C0000, lit);
            lid(glass, Glass.EYE, face, iris + 1.0, b, top, low, iris + 1.0, b, top, low, 0x8C0000, lit);
            lid(glass, Glass.EYE, face, iris, iris + 1.0, top, low, iris, iris + 1.0, top, low, 0xFFFFFF, lit);
        }
    }

    /** The part {@code x0} to {@code x1}, {@code y0} to {@code y1} of a tile laid on a face from {@code a} to {@code b} and {@code top} to {@code low}, all in its pixels. */
    private static void lid(Glass glass, int which, double[] face, double a, double b, double top, double low, double x0, double x1, double y0, double y1, int rgb, double alpha) {
        if (x1 - x0 < 0.01 || y1 - y0 < 0.01) {
            return;
        }
        for (int i = 0; i < 4; i++) {
            double x = i == 0 || i == 3 ? x0 : x1;
            double y = i < 2 ? y1 : y0;
            corner(i, face[0] + face[3] * x + face[6] * y, face[1] + face[4] * x + face[7] * y, face[2] + face[5] * x + face[8] * y);
            UV[i * 2] = (float) ((1024 + which * 128 + 0.5 + 127.0 * (x - a) / (b - a)) / Glass.WIDE);
            UV[i * 2 + 1] = (float) ((Glass.RING_Y + 0.5 + 127.0 * (y - top) / (low - top)) / Glass.HIGH);
        }
        glass.quad(Q, UV, rgb, Math.min(1.0, alpha));
    }

}
