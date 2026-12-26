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
package com.hexhaki.piece.dragon;

import com.hexhaki.piece.blackleg.LegFire;

/**
 * The azure dragon's own art, in two matters. Its wind is jade: smooth fronts of pressed air and crescents of it, bright on their edge and
 * clear on their inner side, never puffs. Its fire is the one fire every flame is drawn with ({@link FireMesh#puff}, torn into tongues):
 * the breath, the beam, the comets, the bomb. Positions are eye-centred; everything is worked out from where and when it began, so no
 * state is kept.
 */
public final class WyrmArt {
    private WyrmArt() {
    }

    /** The wind's colours: its bright edge, its body, its depths. */
    public static final int EDGE = 0xF6FFFA;
    public static final int JADE = 0x9FE8C4;
    public static final int DEEP = 0x3F9A78;
    /** The same wind alight. */
    static final int LIT_EDGE = 0xFFF3B0;
    static final int LIT = 0xFFA62E;
    static final int LIT_DEEP = 0xD8431A;
    static final int EMBER = 0xFFB43A;

    private static final double TURN = Math.PI * 2.0;
    private static final double[] B = new double[6];
    private static final double[] DIR = new double[3];
    private static final double[] AIM = new double[9];
    private static final double[] AT = new double[3];
    private static final double[] PTS = new double[3 * 16];

    static double clamp(double v) {
        return v < 0.0 ? 0.0 : v > 1.0 ? 1.0 : v;
    }

    static double smooth(double v) {
        double u = clamp(v);
        return u * u * (3.0 - 2.0 * u);
    }

    static double ease(double v) {
        double u = 1.0 - clamp(v);
        return 1.0 - u * u * u;
    }

    static double rnd(int seed, int k) {
        return FireMesh.rand(seed, k);
    }

    static double frac(double v) {
        return v - Math.floor(v);
    }

    /** A flame: torn into tongues, yellow at its rim, a dark line round it. */
    private static void fire(FireMesh.Sink sink, double x, double y, double z, double r, double vx, double vy, double vz, double stretch, double heat,
                             double alpha, double time, int seed) {
        FireMesh.puff(sink, x, y, z, r, vx, vy, vz, stretch, 0.8, heat, 0.35, true, alpha, time, seed);
    }

    /** The largest a flame may be and still be cut coarsely (FireMesh's detail): four times the faces past it. */
    private static double held(double x, double y, double z, double r) {
        return Math.min(r, 0.158 * Math.sqrt(x * x + y * y + z * z));
    }

    private static int argb(double alpha, int rgb) {
        return FireMesh.argb(clamp(alpha), rgb);
    }

    // ------------------------------------------------------------------------------------------------------ wind: its pieces

    /**
     * A front of pressed air, its nose at (x, y, z) going along (ux, uy, uz) (unit): a smooth bowl {@code size} across bent back
     * {@code deep} blocks round what it drives before it, clear at its nose, brightest a little inside its edge, gone at the edge.
     */
    public static void front(FireMesh.Sink sink, double x, double y, double z, double ux, double uy, double uz, double size, double deep, int body,
                             int edge, double alpha) {
        if (alpha < 0.01 || size < 0.03) {
            return;
        }
        FireMesh.basis(ux, uy, uz, B);
        int round = FireMesh.quality > 0.6 ? 20 : 14;
        int rows = 5;
        for (int j = 0; j < rows; j++) {
            double u0 = j / (double) rows;
            double u1 = (j + 1) / (double) rows;
            int c0 = argb(alpha * bowl(u0), FireMesh.mix(body, edge, u0));
            int c1 = argb(alpha * bowl(u1), FireMesh.mix(body, edge, u1));
            for (int i = 0; i < round; i++) {
                double a0 = TURN * i / round;
                double a1 = TURN * (i + 1) / round;
                quad(sink, x, y, z, ux, uy, uz, size, deep, u0, u1, a0, a1, c0, c1);
            }
        }
    }

    private static double bowl(double u) {
        return u >= 1.0 ? 0.0 : 0.16 + 0.84 * Math.pow(u, 1.6) * (u > 0.8 ? (1.0 - u) / 0.2 * 0.6 + 0.4 : 1.0);
    }

    private static void quad(FireMesh.Sink sink, double x, double y, double z, double ux, double uy, double uz, double size, double deep, double u0,
                             double u1, double a0, double a1, int c0, int c1) {
        double r0 = size * Math.sqrt(u0);
        double r1 = size * Math.sqrt(u1);
        double d0 = -deep * u0;
        double d1 = -deep * u1;
        double c = Math.cos(a0);
        double s = Math.sin(a0);
        double e = Math.cos(a1);
        double f = Math.sin(a1);
        double p0x = B[0] * c + B[3] * s;
        double p0y = B[1] * c + B[4] * s;
        double p0z = B[2] * c + B[5] * s;
        double p1x = B[0] * e + B[3] * f;
        double p1y = B[1] * e + B[4] * f;
        double p1z = B[2] * e + B[5] * f;
        FireMesh.quad(sink, x + ux * d0 + p0x * r0, y + uy * d0 + p0y * r0, z + uz * d0 + p0z * r0, c0, x + ux * d1 + p0x * r1, y + uy * d1 + p0y * r1,
            z + uz * d1 + p0z * r1, c1, x + ux * d1 + p1x * r1, y + uy * d1 + p1y * r1, z + uz * d1 + p1z * r1, c1, x + ux * d0 + p1x * r0,
            y + uy * d0 + p1y * r0, z + uz * d0 + p1z * r0, c0);
    }

    /**
     * A crescent of wind wound round the axis (ux, uy, uz) through (x, y, z): from {@code start} through {@code sweep} radians,
     * {@code radius} out at its start and {@code opened} more by its end, climbing {@code climb} along the axis as it goes, {@code tall}
     * along the axis at its middle and nothing at its ends, leaning {@code lean} outward; bright on its leading edge, its body behind it,
     * clear on its trailing side.
     */
    public static void crescent(FireMesh.Sink sink, double x, double y, double z, double ux, double uy, double uz, double radius, double opened,
                                double start, double sweep, double climb, double tall, double lean, int deep, int body, int edge, double alpha) {
        if (alpha < 0.01) {
            return;
        }
        FireMesh.basis(ux, uy, uz, B);
        double far = Math.max(1.0, Math.sqrt(x * x + y * y + z * z));
        int steps = (int) Math.max(6, Math.min(18, Math.abs(sweep) * radius * 5.0 / Math.max(1.0, far * 0.22)));
        double[] p = new double[12];
        double[] q = new double[12];
        double was = 0.0;
        for (int i = 0; i <= steps; i++) {
            double t = i / (double) steps;
            double wide = Math.pow(Math.sin(Math.PI * t), 0.8);
            double a = start + sweep * t;
            double c = Math.cos(a);
            double s = Math.sin(a);
            double r = radius + opened * t;
            for (int k = 0; k < 4; k++) {
                // four lines along it: the clear trailing side, the body, the bright edge, the edge's own fall
                double v = k == 0 ? -0.5 : k == 1 ? 0.05 : k == 2 ? 0.38 : 0.5;
                double h = climb * t + tall * wide * v;
                double out = r + lean * wide * (v + 0.5);
                q[k * 3] = x + (B[0] * c + B[3] * s) * out + ux * h;
                q[k * 3 + 1] = y + (B[1] * c + B[4] * s) * out + uy * h;
                q[k * 3 + 2] = z + (B[2] * c + B[5] * s) * out + uz * h;
            }
            if (i > 0) {
                double a0 = alpha * smooth(was / 0.35);
                double a1 = alpha * smooth(wide / 0.35);
                strip(sink, p, q, 0, argb(0.0, deep), argb(0.5 * a0, body), argb(0.5 * a1, body));
                band(sink, p, q, 1, argb(0.5 * a0, body), argb(0.95 * a0, edge), argb(0.5 * a1, body), argb(0.95 * a1, edge));
                band(sink, p, q, 2, argb(0.95 * a0, edge), argb(0.0, edge), argb(0.95 * a1, edge), argb(0.0, edge));
            }
            double[] swap = p;
            p = q;
            q = swap;
            was = wide;
        }
    }

    private static void strip(FireMesh.Sink sink, double[] p, double[] q, int k, int low, int high0, int high1) {
        band(sink, p, q, k, low, high0, low, high1);
    }

    private static void band(FireMesh.Sink sink, double[] p, double[] q, int k, int low0, int high0, int low1, int high1) {
        int a = k * 3;
        int b = a + 3;
        FireMesh.quad(sink, p[a], p[a + 1], p[a + 2], low0, p[b], p[b + 1], p[b + 2], high0, q[b], q[b + 1], q[b + 2], high1, q[a], q[a + 1], q[a + 2], low1);
    }

    /** A thin line of wind at (x, y, z) along (vx, vy, vz): white at its head, jade behind. */
    private static void line(FireMesh.Sink sink, double x, double y, double z, double vx, double vy, double vz, double length, double width, int rgb,
                             double alpha) {
        FireMesh.streak(sink, x, y, z, vx, vy, vz, length, width, rgb, alpha);
    }

    // ------------------------------------------------------------------------------------------------------ X: Air Pressure

    /**
     * A blast of pressed air in flight, its nose at (x, y, z), going (vx, vy, vz) blocks a tick, {@code size} across, {@code travelled}
     * blocks from the palm: a bowl of air driven before it, a second inside it, and crescents of wind wound up behind it, tighter the
     * farther back.
     */
    public static void gale(FireMesh.Sink sink, double x, double y, double z, double vx, double vy, double vz, double size, double age, double travelled,
                            int seed) {
        double v = Math.max(1.0E-6, Math.sqrt(vx * vx + vy * vy + vz * vz));
        double ux = vx / v;
        double uy = vy / v;
        double uz = vz / v;
        double grown = 0.45 + 0.55 * smooth(travelled / 3.0);
        double r = size * grown;
        double near = smooth((Math.sqrt(x * x + y * y + z * z) - 0.8) / 1.6);
        front(sink, x, y, z, ux, uy, uz, r * 1.25, r * 1.5, JADE, EDGE, 0.8 * near);
        front(sink, x - ux * r * 0.35, y - uy * r * 0.35, z - uz * r * 0.35, ux, uy, uz, r * 0.8, r * 1.4, DEEP, JADE, 0.5 * near);
        for (int k = 0; k < 5; k++) {
            double back = r * (1.0 + 0.95 * k);
            if (back > travelled + r) {
                break;
            }
            double fade = near * (1.0 - k / 5.5);
            double turn = age * 1.5 + k * 2.2 + rnd(seed, k) * 1.2;
            crescent(sink, x - ux * back, y - uy * back, z - uz * back, -ux, -uy, -uz, r * (1.15 - 0.17 * k), -r * 0.25, turn, 3.6, r * 0.8, r * (0.85 - 0.1 * k),
                r * 0.12, DEEP, JADE, EDGE, 0.75 * fade);
        }
        FireMesh.basis(ux, uy, uz, B);
        for (int k = 0; k < 6; k++) {
            double a = k * TURN / 6.0 + rnd(seed, 20 + k);
            double out = r * (0.9 + 0.5 * rnd(seed, 30 + k));
            double back = r * (0.8 + 3.0 * rnd(seed, 40 + k));
            if (back > travelled) {
                continue;
            }
            line(sink, x - ux * back + (B[0] * Math.cos(a) + B[3] * Math.sin(a)) * out, y - uy * back + (B[1] * Math.cos(a) + B[4] * Math.sin(a)) * out,
                z - uz * back + (B[2] * Math.cos(a) + B[5] * Math.sin(a)) * out, ux, uy, uz, 1.6 * r + 0.6, 0.035, JADE, 0.8 * near);
        }
    }

    /** How long a burst of wind lasts (ticks). */
    public static final double GUST_LIFE = 13.0;

    /**
     * Wind bursting at (x, y, z) that came along (ux, uy, uz) (unit), {@code radius} blocks: the air it drove goes on as one great bowl,
     * crescents of it are flung out all round, a ring of shock opens across its way.
     */
    public static void gust(FireMesh.Sink sink, double x, double y, double z, double ux, double uy, double uz, double radius, double age, int seed) {
        if (age < 0.0 || age > GUST_LIFE) {
            return;
        }
        double t = age / GUST_LIFE;
        double out = ease(t * 1.15);
        double fade = 1.0 - smooth((t - 0.35) / 0.65);
        double r = radius;
        front(sink, x + ux * r * 0.9 * out, y + uy * r * 0.9 * out, z + uz * r * 0.9 * out, ux, uy, uz, r * (0.4 + 1.0 * out), r * (0.5 + 0.55 * out), JADE, EDGE,
            0.85 * fade);
        FireMesh.ring(sink, x, y, z, ux, uy, uz, r * (0.3 + 1.35 * out), r * 0.34 * (1.0 - 0.6 * t), r * 0.2, EDGE, 0.8 * fade);
        int blades = 7;
        for (int k = 0; k < blades; k++) {
            int s = seed * 31 + k;
            double a = TURN * (k + 0.7 * rnd(s, 1)) / blades;
            FireMesh.basis(ux, uy, uz, B);
            double tip = 0.25 + 0.5 * rnd(s, 2);
            double ax = B[0] * Math.cos(a) + B[3] * Math.sin(a) + ux * tip;
            double ay = B[1] * Math.cos(a) + B[4] * Math.sin(a) + uy * tip;
            double az = B[2] * Math.cos(a) + B[5] * Math.sin(a) + uz * tip;
            double l = Math.sqrt(ax * ax + ay * ay + az * az);
            crescent(sink, x + ax / l * r * 0.25 * out, y + ay / l * r * 0.25 * out, z + az / l * r * 0.25 * out, ax / l, ay / l, az / l,
                r * (0.35 + (0.65 + 0.25 * rnd(s, 3)) * out), 0.0, rnd(s, 4) * TURN + 1.4 * out, 1.9, 0.0, r * 0.42 * (1.0 - 0.5 * t), r * 0.1, DEEP, JADE, EDGE,
                0.8 * fade);
        }
        for (int k = 0; k < 12; k++) {
            direction(seed + 5, k, 0.0, DIR);
            double dx = DIR[0] + ux * 0.6;
            double dy = DIR[1] + uy * 0.6;
            double dz = DIR[2] + uz * 0.6;
            double far = r * (0.4 + 1.3 * out * (0.6 + 0.5 * rnd(seed, 60 + k)));
            line(sink, x + dx * far, y + dy * far, z + dz * far, dx, dy, dz, r * 0.5 * (1.0 - 0.5 * t), 0.035 + 0.01 * r, JADE, 0.9 * fade);
        }
    }

    /** A unit direction for {@code i} under {@code seed}, leaning up by {@code up} (0 any way, 1 well up). */
    static void direction(int seed, int i, double up, double[] out) {
        double a = rnd(seed, i * 3) * TURN;
        double y = rnd(seed, i * 3 + 1) * 2.0 - 1.0;
        y += (1.0 - y) * up * 0.5;
        double r = Math.sqrt(Math.max(0.0, 1.0 - y * y));
        out[0] = Math.cos(a) * r;
        out[1] = y;
        out[2] = Math.sin(a) * r;
    }

    // ------------------------------------------------------------------------------------------------------ V: Wind Force

    /**
     * The tornado, its foot at (x, y, z), {@code age} ticks old, {@code share} of it standing, {@code lit} how far alight it is (0 to 1):
     * a clear funnel, crescents of wind racing round it one over another from its foot to its mouth, some torn off its rim, dust of the
     * ground's own colour ({@code dust}) driven round its foot; alight, tongues of fire climb it instead of the wind's green.
     */
    public static void cyclone(FireMesh.Sink sink, double x, double y, double z, double age, double share, double lit, int dust, int seed) {
        double st = clamp(share);
        if (st < 0.02) {
            return;
        }
        double tall = UoRules.WIND_TALL * (0.35 + 0.65 * st);
        int deep = FireMesh.mix(DEEP, LIT_DEEP, lit);
        int body = FireMesh.mix(JADE, LIT, lit);
        int edge = FireMesh.mix(EDGE, LIT_EDGE, lit);
        // the funnel itself: streaks of light and shade racing round it
        int rows = 7;
        int round = FireMesh.quality > 0.6 ? 18 : 12;
        for (int j = 0; j < rows; j++) {
            double u0 = j / (double) rows;
            double u1 = (j + 1) / (double) rows;
            double r0 = UoRules.windRadius(u0 * UoRules.WIND_TALL) * (0.4 + 0.6 * st) * 0.86;
            double r1 = UoRules.windRadius(u1 * UoRules.WIND_TALL) * (0.4 + 0.6 * st) * 0.86;
            for (int i = 0; i < round; i++) {
                double a0 = TURN * i / round;
                double a1 = TURN * (i + 1) / round;
                int c00 = veil(a0, u0, age, st, deep, body, seed);
                int c01 = veil(a1, u0, age, st, deep, body, seed);
                int c10 = veil(a0, u1, age, st, deep, body, seed);
                int c11 = veil(a1, u1, age, st, deep, body, seed);
                FireMesh.quad(sink, x + Math.cos(a0) * r0, y + u0 * tall, z + Math.sin(a0) * r0, c00, x + Math.cos(a0) * r1, y + u1 * tall,
                    z + Math.sin(a0) * r1, c10, x + Math.cos(a1) * r1, y + u1 * tall, z + Math.sin(a1) * r1, c11, x + Math.cos(a1) * r0, y + u0 * tall,
                    z + Math.sin(a1) * r0, c01);
            }
        }
        // the wind round it: great crescents, each with its own height, pace and reach
        int blades = 16;
        for (int k = 0; k < blades; k++) {
            int s = seed * 17 + k;
            double u = (k + 0.4 + 0.4 * rnd(s, 1)) / blades;
            double r = UoRules.windRadius(u * UoRules.WIND_TALL) * (0.4 + 0.6 * st) * (0.95 + 0.14 * rnd(s, 2));
            double turn = -(age * (0.62 - 0.18 * u) + rnd(s, 3) * TURN);
            double sweep = -(2.0 + 1.5 * rnd(s, 4));
            crescent(sink, x, y + u * tall * 0.95, z, 0.0, 1.0, 0.0, r, r * 0.12, turn, sweep, 0.9 + 0.5 * u, (0.75 + 0.75 * u) * (0.5 + 0.5 * st), 0.25 + 0.2 * u,
                deep, body, edge, 0.85 * st);
        }
        // torn off its rim, and lines of wind whipping round
        for (int k = 0; k < 3; k++) {
            double cyc = frac(age / 9.0 + k / 3.0);
            double r = UoRules.windRadius(UoRules.WIND_TALL) * (1.0 + 0.7 * cyc) * (0.4 + 0.6 * st);
            crescent(sink, x, y + tall * (0.97 + 0.08 * cyc), z, 0.0, 1.0, 0.0, r, r * 0.2, -(age * 0.4 + k * 2.1), -1.7, 0.4, 0.8 * (1.0 - cyc), 0.6, deep, body,
                edge, 0.75 * st * smooth(cyc / 0.2) * (1.0 - cyc));
        }
        for (int k = 0; k < 12; k++) {
            double u = frac(rnd(seed, 70 + k) + age * 0.018);
            double r = UoRules.windRadius(u * UoRules.WIND_TALL) * (0.4 + 0.6 * st) * (1.0 + 0.2 * rnd(seed, 90 + k));
            double a = -(age * 0.72 + k * 0.9);
            line(sink, x + Math.cos(a) * r, y + u * tall, z + Math.sin(a) * r, Math.sin(a), 0.2, -Math.cos(a), 1.7, 0.045, lit > 0.5 ? EMBER : body, 0.85 * st);
        }
        // the ground's dust driven round its foot
        for (int k = 0; k < 4; k++) {
            double r = UoRules.WIND_LOW * (1.0 + 0.3 * k) * (0.4 + 0.6 * st);
            int light = FireMesh.mix(dust, 0xFFFFFF, 0.35);
            crescent(sink, x, y + 0.28 + 0.12 * k, z, 0.0, 1.0, 0.0, r, r * 0.25, -(age * 0.55 + k * 1.7), -2.6, 0.15, 0.6 + 0.12 * k, 0.55, dust, dust, light,
                0.6 * st);
        }
        if (lit > 0.02) {
            int floors = 9;
            for (int f = 0; f < floors; f++) {
                double u = (f + 0.4) / floors;
                double r = UoRules.windRadius(u * UoRules.WIND_TALL) * (0.4 + 0.6 * st) * 0.98;
                for (int k = 0; k < 3; k++) {
                    int s = seed + f * 41 + k * 11;
                    double a = -(age * 0.5 + u * 4.6 + k * TURN / 3.0);
                    double px = x + Math.cos(a) * r;
                    double py = y + u * tall;
                    double pz = z + Math.sin(a) * r;
                    double size = (0.4 + 0.3 * u) * (0.75 + 0.5 * rnd(s, 1)) * lit * (0.4 + 0.6 * st);
                    fire(sink, px, py, pz, held(px, py, pz, size), Math.sin(a), 0.35, -Math.cos(a), 2.4, 0.94 - 0.32 * u - 0.2 * rnd(s, 2), smooth(st / 0.4), age, s);
                }
            }
        }
    }

    private static int veil(double a, double u, double age, double st, int deep, int body, int seed) {
        double streak = FireMesh.noise(Math.cos(a + age * 0.55) * 1.7, u * 5.0 - age * 0.09, Math.sin(a + age * 0.55) * 1.7, seed);
        double alpha = (0.2 + 0.3 * streak) * Math.min(1.0, u * 6.0 + 0.25) * smooth((1.0 - u) / 0.18);
        return argb(alpha * st, FireMesh.mix(deep, body, 0.5 + 0.5 * streak));
    }

    /** How long the tornado's burst lasts (ticks). */
    public static final double UNWOUND_LIFE = 18.0;

    /**
     * The tornado bursting, its foot at (x, y, z), {@code reach} blocks: its winds let go all at once, every crescent flung outward still
     * turning, a ring of shock through the middle of it, lines of wind.
     */
    public static void unwound(FireMesh.Sink sink, double x, double y, double z, double reach, double age, double lit, int seed) {
        if (age < 0.0 || age > UNWOUND_LIFE) {
            return;
        }
        double t = age / UNWOUND_LIFE;
        double out = ease(t * 1.1);
        double fade = 1.0 - smooth((t - 0.3) / 0.7);
        int deep = FireMesh.mix(DEEP, LIT_DEEP, lit);
        int body = FireMesh.mix(JADE, LIT, lit);
        int edge = FireMesh.mix(EDGE, LIT_EDGE, lit);
        for (int k = 0; k < 14; k++) {
            int s = seed * 23 + k;
            double u = (k + 0.5) / 14.0;
            double from = UoRules.windRadius(u * UoRules.WIND_TALL);
            double r = from + (reach * (0.95 + 0.35 * rnd(s, 1)) - from) * out;
            crescent(sink, x, y + UoRules.WIND_TALL * u * (0.9 - 0.25 * out), z, 0.0, 1.0, 0.0, r, r * 0.1, -(rnd(s, 2) * TURN + 2.4 * out), -(1.5 + 0.8 * rnd(s, 3)),
                0.5, (1.1 + 0.9 * u) * (1.0 - 0.5 * t), 0.6, deep, body, edge, 0.85 * fade);
        }
        FireMesh.ring(sink, x, y + 1.6, z, 0.0, 1.0, 0.0, reach * (0.3 + 1.2 * out), 1.3 * (1.0 - 0.5 * t), 0.5, edge, 0.8 * fade);
        for (int k = 0; k < 14; k++) {
            direction(seed + 9, k, 0.35, DIR);
            double far = reach * (0.3 + 1.1 * out * (0.6 + 0.5 * rnd(seed, 40 + k)));
            line(sink, x + DIR[0] * far, y + 2.5 + DIR[1] * far, z + DIR[2] * far, DIR[0], DIR[1], DIR[2], 1.8 * (1.0 - 0.5 * t), 0.06, lit > 0.5 ? EMBER : body,
                0.9 * fade);
        }
    }

    // ------------------------------------------------------------------------------------------------------ fire: the embers and what bursts

    /**
     * An ember of the dragon at (x, y, z) flying (vx, vy, vz) blocks a tick, {@code size} round: a ball of fire, its flames streaming out
     * behind it the farther the faster it goes, and no farther than the {@code travelled} blocks it has come.
     */
    public static void comet(FireMesh.Sink sink, double x, double y, double z, double vx, double vy, double vz, double size, double age, double travelled,
                             int seed) {
        double v = Math.sqrt(vx * vx + vy * vy + vz * vz);
        double fast = smooth(v / 1.1);
        // hanging, its flames lick upward; flying, they are drawn out behind it
        UoFire.fireball(sink, x, y, z, vx, vy - 0.35 * (1.0 - fast), vz, size, age, Math.min(travelled, 1.0 + 5.0 * fast), false, seed);
    }

    /** How long a blast of fire {@code radius} blocks round lasts (ticks). */
    public static double blastLife(double radius) {
        return 20.0 + radius * 2.2;
    }

    /**
     * Fire blowing up at (x, y, z), {@code radius} blocks: a white flash, balls of torn fire thrown out all round, white-hot at first and
     * burning down to red as they rise, a ring of shock, embers on arcs, tongues of fire where it stood ({@code low}: on the ground).
     */
    public static void blast(FireMesh.Sink sink, double x, double y, double z, double radius, double age, boolean low, int seed) {
        double life = blastLife(radius);
        if (age < 0.0 || age > life) {
            return;
        }
        double rr = Math.max(0.6, radius);
        double u = age / life;
        double fade = 1.0 - smooth((u - 0.55) / 0.45);
        if (age < 5.0) {
            double f = age / 5.0;
            FireMesh.shell(sink, x, y, z, Math.min(rr * (0.6 + 0.8 * f), reachable(x, y, z)), 0xFFF6E0, 0.7 * (1.0 - f), 0.0);
        }
        if (age < 12.0) {
            double f = age / 12.0;
            FireMesh.ring(sink, x, y + (low ? 0.1 : 0.0), z, 0.0, 1.0, 0.0, rr * (0.4 + 1.8 * ease(f)), 0.3 + rr * 0.2 * (1.0 - f), rr * 0.18, 0xFFC96A, 0.7 * (1.0 - f));
        }
        int balls = (int) Math.max(6, Math.min(11, 8 + rr * 0.4) * Math.min(1.0, FireMesh.quality + 0.2));
        double wide = ease(age / 7.0);
        for (int i = 0; i < balls; i++) {
            int s = seed * 13 + i;
            double a = TURN * (i + 0.8 * rnd(s, 1)) / balls;
            double up = low ? 0.15 + 0.75 * rnd(s, 2) : rnd(s, 2) * 1.7 - 0.85;
            double c = Math.sqrt(Math.max(0.0, 1.0 - up * up));
            double dx = Math.cos(a) * c;
            double dz = Math.sin(a) * c;
            double out = rr * (0.45 + 0.45 * rnd(s, 3)) * wide;
            double r = rr * (0.3 + 0.2 * rnd(s, 4)) * (0.55 + 0.45 * ease(age / 4.0)) * (1.0 - 0.6 * u * u);
            double px = x + dx * out;
            double py = y + up * out + rr * 0.55 * u * u + (low ? r * 0.35 : 0.0);
            double pz = z + dz * out;
            fire(sink, px, py, pz, held(px, py, pz, r), dx, up + 0.3 + u, dz, 0.9, 0.97 - 0.66 * u - 0.34 * rnd(s, 5), fade, age * 1.5, s);
        }
        double r = rr * 0.55 * (1.0 - 0.55 * u);
        fire(sink, x, y + (low ? r * 0.6 : 0.0) + rr * 0.35 * u, z, held(x, y, z, r), 0.0, 1.0, 0.0, 0.5 + 0.6 * u, 0.98 - 0.55 * u, fade, age * 1.4, seed + 40);
        if (low) {
            int n = (int) Math.min(7, 3 + rr);
            for (int i = 0; i < n; i++) {
                double a = TURN * (i + rnd(seed, i + 70)) / n;
                double out = rr * (0.45 + 0.4 * rnd(seed, i + 90)) * wide;
                PTS[i * 3] = x + Math.cos(a) * out;
                PTS[i * 3 + 1] = y;
                PTS[i * 3 + 2] = z + Math.sin(a) * out;
            }
            LegFire.flames(sink, PTS, n, Math.min(1.2, 0.25 + rr * 0.1), fade, age, FireMesh.BAND, 0.8, EMBER, seed + 80);
        }
        for (int i = 0; i < (int) Math.min(16, 7 + rr * 1.5); i++) {
            direction(seed + 61, i, low ? 0.8 : 0.3, DIR);
            double v = (0.16 + 0.2 * rnd(seed + 62, i)) * Math.sqrt(rr) * 0.9;
            double far = rr * 0.4 + v * age;
            line(sink, x + DIR[0] * far, y + DIR[1] * far - 0.012 * age * age, z + DIR[2] * far, DIR[0] * v, DIR[1] * v - 0.024 * age, DIR[2] * v, 0.4 + rr * 0.12,
                0.04 + 0.012 * rr, EMBER, 1.0 - clamp(age / (life * 0.8)));
        }
    }

    // ------------------------------------------------------------------------------------------------------ fire: the breath (M1)

    /** The breath's flames: this many a tick in its heart, and as many torn off round it. */
    static final double RATE = 1.7;

    private static void along(double d) {
        double s = UoFire.TURN * (1.0 - Math.exp(-d / UoFire.TURN));
        for (int k = 0; k < 3; k++) {
            AT[k] = AIM[k] + AIM[6 + k] * s + AIM[3 + k] * (d - s);
        }
    }

    /** How wide the breath is {@code d} blocks out of the mouth. */
    public static double wide(double d) {
        return 0.16 + 0.06 * Math.min(d, 2.5) + 0.125 * Math.max(0.0, d - 2.5);
    }

    /**
     * The dragon's breath, on for {@code on} ticks and off for {@code off} (-1 while it is on), {@code range} blocks to its end: a
     * white-hot stream out of the gape, its flames growing as they go out and burning from white to red, tongues of fire torn back off
     * it all the way; where a wall stops it ({@code stopped}) it spreads over the wall.
     */
    public static void breath(FireMesh.Sink sink, UoFire.Aim aim, double on, double off, double range, boolean stopped, int seed) {
        double life = UoFire.BREATH_LIFE;
        double end = off < 0.0 ? Double.MAX_VALUE : on - off; // nothing leaves the mouth after it stopped
        int last = (int) Math.floor(on * RATE);
        int first = Math.max(0, (int) Math.ceil((on - life) * RATE));
        for (int k = last; k >= first; k--) {
            double born = k / RATE;
            if (born > end) {
                continue;
            }
            double age = on - born;
            aim.at(age, AIM);
            double u = clamp(age / life);
            double d = UoFire.reach(age, range);
            double w = wide(d);
            int s = seed * 31 + k;
            FireMesh.basis(AIM[3], AIM[4], AIM[5], B);
            along(d);
            double turn = Math.exp(-d / UoFire.TURN);
            double vx = AIM[3] + (AIM[6] - AIM[3]) * turn;
            double vy = AIM[4] + (AIM[7] - AIM[4]) * turn;
            double vz = AIM[5] + (AIM[8] - AIM[5]) * turn;
            double gone = 1.0 - smooth((u - 0.7) / 0.3);
            double open = clamp((d - 1.5) / 3.0);
            // a tongue torn off its side
            double a = rnd(s, 1) * TURN;
            double c = Math.cos(a);
            double n = Math.sin(a);
            double ox = B[0] * c + B[3] * n;
            double oy = B[1] * c + B[4] * n;
            double oz = B[2] * c + B[5] * n;
            double tx = AT[0] + ox * w * 0.8;
            double ty = AT[1] + oy * w * 0.8 + 0.5 * u * u;
            double tz = AT[2] + oz * w * 0.8;
            if (d > 2.0) {
                fire(sink, tx, ty, tz, held(tx, ty, tz, w * (0.42 + 0.16 * rnd(s, 2))) * (0.3 + 0.7 * gone), vx + ox * 0.5, vy + oy * 0.5 + 0.1, vz + oz * 0.5, 1.5 * open,
                    0.72 - 0.34 * u, gone, on * 1.3 + k, s + 7);
            }
            // the stream's own flames
            double r = w * (0.72 + 0.2 * rnd(s, 3));
            double j = w * 0.2;
            double px = AT[0] + (B[0] * (rnd(s, 4) - 0.5) + B[3] * (rnd(s, 5) - 0.5)) * j;
            double py = AT[1] + (B[1] * (rnd(s, 4) - 0.5) + B[4] * (rnd(s, 5) - 0.5)) * j;
            double pz = AT[2] + (B[2] * (rnd(s, 4) - 0.5) + B[5] * (rnd(s, 5) - 0.5)) * j;
            FireMesh.puff(sink, px, py, pz, held(px, py, pz, r) * (0.35 + 0.65 * gone), vx, vy, vz, 1.1 * open, 0.3, 0.99 - 0.42 * u, 0.55, u > 0.3, gone, on * 1.5 + k, s);
        }
        double hot = off < 0.0 ? 1.0 : clamp(1.0 - off / 4.0);
        if (hot > 0.0) {
            aim.at(0.0, AIM);
            double grow = Math.min(1.0, on / 3.0) * hot;
            FireMesh.puff(sink, AIM[0], AIM[1], AIM[2], 0.42 * grow, AIM[6], AIM[7], AIM[8], 0.8, 0.3, 1.0, 0.0, false, 1.0, on, seed + 5);
        }
        double front = UoFire.reach(Math.min(on, life), range);
        double back = off < 0.0 ? 0.0 : UoFire.reach(Math.min(off, life), range);
        aim.at(0.0, AIM);
        for (int k = 0; k < 4 && front - back > 0.5; k++) {
            double d = back + (front - back) * (k + 0.5) / 4.0;
            along(d);
            UoFire.glow(sink, AT[0], AT[1], AT[2], wide(d) * 1.8, k == 0 ? 0xFFE27A : 0xFFB84A, 0.26);
        }
        for (int k = 0; k < 14 && front - back > 0.5; k++) {
            double cyc = frac(on / 9.0 + rnd(seed, 200 + k));
            double d = back + (front - back) * cyc;
            along(d);
            FireMesh.basis(AIM[3], AIM[4], AIM[5], B);
            double a = rnd(seed, 220 + k) * TURN;
            double w = wide(d) * (0.9 + 0.8 * cyc);
            line(sink, AT[0] + (B[0] * Math.cos(a) + B[3] * Math.sin(a)) * w, AT[1] + (B[1] * Math.cos(a) + B[4] * Math.sin(a)) * w + cyc, AT[2]
                + (B[2] * Math.cos(a) + B[5] * Math.sin(a)) * w, AIM[3], AIM[4] + 0.2, AIM[5], 0.7 + 0.5 * cyc, 0.06, EMBER, 0.95 * Math.sin(Math.PI * cyc));
        }
        if (stopped && off < 0.0 && on > life * 0.6) {
            along(range);
            splash(sink, AT[0], AT[1], AT[2], -AIM[3], -AIM[4], -AIM[5], wide(range) * 1.15, on, smooth((on - life * 0.6) / 4.0), seed + 60);
        }
    }

    /** Fire spreading over what stops it at (x, y, z), thrown back and aside: (nx, ny, nz) (unit) is the way back. */
    public static void splash(FireMesh.Sink sink, double x, double y, double z, double nx, double ny, double nz, double radius, double time, double power, int seed) {
        for (int k = 0; k < 8; k++) {
            double cyc = frac(time / 8.0 + k / 8.0);
            int s = seed + k + (int) Math.floor(time / 8.0 + k / 8.0) * 8;
            double a = rnd(s, 1) * TURN;
            FireMesh.basis(nx, ny, nz, B);
            double ox = B[0] * Math.cos(a) + B[3] * Math.sin(a);
            double oy = B[1] * Math.cos(a) + B[4] * Math.sin(a) + 0.35;
            double oz = B[2] * Math.cos(a) + B[5] * Math.sin(a);
            double out = radius * (0.25 + 1.1 * ease(cyc));
            double px = x + ox * out + nx * radius * 0.3;
            double py = y + oy * out + ny * radius * 0.3;
            double pz = z + oz * out + nz * radius * 0.3;
            fire(sink, px, py, pz, held(px, py, pz, radius * (0.62 - 0.35 * cyc)) * power, ox + nx * 0.3, oy + ny * 0.3 + 0.3, oz + nz * 0.3, 1.2, 0.86 - 0.42 * cyc,
                1.0 - smooth((cyc - 0.6) / 0.4), time * 1.4 + k, s);
        }
    }

    // ------------------------------------------------------------------------------------------------------ fire: the beam (Blast Breath)

    /**
     * A beam of fire ({@code aim} as {@link UoFire#fireBeam}'s), {@code width} its radius, {@code reach} blocks to what it strikes, {@code age}
     * ticks into its {@code life}: one straight stream, white at its heart the whole way, flames running out along it and torn back off
     * it, billowing where it strikes.
     */
    public static void beam(FireMesh.Sink sink, UoFire.Aim aim, double age, double life, double width, double reach, int seed) {
        if (age < 0.0 || age > life) {
            return;
        }
        aim.at(0.0, AIM);
        double left = clamp((life - age) / 6.0);
        double env = ease(age / 4.0) * left;
        double w = width * ease(age / 4.0) * (0.35 + 0.65 * left);
        double lit = smooth(left * 1.6);
        if (w < 0.03) {
            return;
        }
        double mx = AIM[0];
        double my = AIM[1];
        double mz = AIM[2];
        double ux = AIM[3];
        double uy = AIM[4];
        double uz = AIM[5];
        double front = Math.min(reach, age * UoFire.BEAM_SPEED + 2.0);
        boolean big = w > 4.0;
        int n = (int) Math.max(8, Math.min(big ? 22 : 34, front / (w * 0.45 + 0.35)));
        double space = front / n;
        double run = age * (big ? 0.7 : 0.9);
        double[] b = new double[6];
        FireMesh.basis(ux, uy, uz, b);
        for (int j = 0; j < n; j++) {
            double d = (j + frac(run)) * space;
            if (d > front) {
                continue;
            }
            int s = seed * 41 + j - (int) Math.floor(run);
            double u = d / Math.max(1.0, reach);
            double t = UoFire.taper(d, width);
            double r = w * t * (0.86 + 0.2 * rnd(s, 3));
            double px = mx + ux * d;
            double py = my + uy * d;
            double pz = mz + uz * d;
            // a flame torn back off it
            if (d > width * 1.2 && rnd(s, 5) < (big ? 0.5 : 0.8)) {
                double a = rnd(s, 6) * TURN;
                double ox = b[0] * Math.cos(a) + b[3] * Math.sin(a);
                double oy = b[1] * Math.cos(a) + b[4] * Math.sin(a);
                double oz = b[2] * Math.cos(a) + b[5] * Math.sin(a);
                fire(sink, px + ox * r * 0.85, py + oy * r * 0.85, pz + oz * r * 0.85, r * 0.55, ux + ox * 0.4, uy + oy * 0.4, uz + oz * 0.4, 1.5, 0.74 - 0.22 * u, lit,
                    age * 1.8 + j, s + 9);
            }
            FireMesh.puff(sink, px, py, pz, r, ux, uy, uz, 1.0, 0.22, 0.99 - 0.24 * u + 0.05 * rnd(s, 4), 0.7, u > 0.4, lit, age * 1.8 + j, s);
        }
        for (int k = 0; k < 4; k++) {
            double d = front * (k + 0.6) / 4.0;
            UoFire.glow(sink, mx + ux * d, my + uy * d, mz + uz * d, w * UoFire.taper(d, width) * 1.8, k < 2 ? 0xFFE27A : 0xFFB84A, 0.22 * env);
        }
        for (int k = 0; k < 12; k++) {
            double cyc = frac(age / 7.0 + rnd(seed, 300 + k));
            double d = front * (0.1 + 0.9 * cyc);
            double a = rnd(seed, 320 + k) * TURN;
            double out = w * UoFire.taper(d, width) * (1.0 + 0.7 * cyc);
            line(sink, mx + ux * d + (b[0] * Math.cos(a) + b[3] * Math.sin(a)) * out, my + uy * d + (b[1] * Math.cos(a) + b[4] * Math.sin(a)) * out,
                mz + uz * d + (b[2] * Math.cos(a) + b[5] * Math.sin(a)) * out, ux, uy + 0.05, uz, 0.8 + 0.5 * w, 0.05 + 0.03 * w, EMBER, env * Math.sin(Math.PI * cyc));
        }
        if (front >= reach - 0.5) {
            splash(sink, mx + ux * reach, my + uy * reach, mz + uz * reach, -ux, -uy, -uz, w * UoFire.taper(reach, width) * 1.5 + 0.3, age, env, seed + 90);
        }
    }

    // ------------------------------------------------------------------------------------------------------ fire: the bomb

    /**
     * The last explosion of the charged Blast Breath, {@code radius} its crater's, at (x, y, z), {@code age} ticks old: a flash, a ball of
     * fire climbing on a column of flame and rolling out into a mushroom cloud that burns from white to red and goes to smoke, the crater's
     * edge left burning ({@code heights}: the ground's height at each of {@link #FIRES} places, not a number where there is none; null:
     * level). It lasts {@link UoFire#BOMB_LIFE}. The broken ground is QuakeArt's, drawn with it.
     */
    public static void bomb(FireMesh.Sink sink, double x, double y, double z, double radius, double age, double[] heights, int seed) {
        double life = UoFire.BOMB_LIFE;
        if (age < 0.0 || age > life) {
            return;
        }
        double rr = Math.max(2.0, radius);
        double fb = rr * 1.05;
        if (age < 6.0) {
            double t = age / 6.0;
            FireMesh.shell(sink, x, y + fb * 0.4, z, Math.min(rr * (1.3 + 1.2 * t), reachable(x, y + fb * 0.4, z)), 0xFFF6E0, 0.75 * (1.0 - t), 0.0);
        }
        if (age < 16.0) {
            double t = age / 16.0;
            FireMesh.ring(sink, x, y + 0.4, z, 0.0, 1.0, 0.0, rr * (0.8 + 3.8 * ease(t)), rr * 0.6 * (1.0 - t) + 0.4, rr * 0.3, 0xFFD489, 0.7 * (1.0 - t));
        }
        double top = fb * (0.7 + 2.0 * ease(age / 55.0));
        // the column under the cloud
        for (int i = 0; i < 4; i++) {
            double u = (i + 0.5) / 4.0;
            double a = age - i * 1.5;
            if (a < 0.0) {
                continue;
            }
            double sway = 0.12 * fb * FireMesh.noise(i * 0.7, age * 0.03, 0.0, seed + 5);
            double size = fb * (0.44 - 0.14 * u) * (0.6 + 0.4 * ease(a / 8.0)) * (1.0 + 0.25 * clamp((age - 60.0) / 100.0));
            double heat = 1.0 - a / (62.0 + 35.0 * (1.0 - u));
            burning(sink, x + sway, y + top * u * 0.92, z - sway, size, 0.0, 1.0, 0.0, 1.0, heat, clamp((life - age) / 50.0) * clamp(a / 2.0), age * 1.2 + i, seed * 7 + i);
        }
        // the cloud: a ball of fire that climbs, then rolls out
        int n = 9;
        for (int i = 0; i < n; i++) {
            int s = seed * 13 + i;
            double spread = ease((age - 8.0) / 55.0);
            double ball = fb * (0.25 + 0.45 * rnd(s, 2)) * ease(age / 5.0);
            double wide = fb * (0.55 + 0.75 * spread) * (1.0 + 0.2 * clamp((age - 60.0) / 110.0));
            double roll = (i + rnd(s, 1) * 0.6) / n * TURN + age * 0.004;
            double out = ball + (wide - ball) * spread;
            double py = y + top + (rnd(s, 3) - 0.4) * ball * (1.0 - 0.5 * spread) - fb * 0.15 * spread * rnd(s, 4);
            double size = fb * (0.5 + 0.22 * rnd(s, 5)) * (0.55 + 0.45 * ease(age / 4.0)) * (1.0 + 0.35 * spread);
            burning(sink, x + Math.cos(roll) * out, py, z + Math.sin(roll) * out, size, Math.cos(roll), 0.6, Math.sin(roll), 0.6, 1.0 - 0.72 * age / (44.0 + 25.0 * rnd(s, 6)),
                clamp((life - age) / 60.0), age * 1.2, s);
        }
        for (int i = 0; i < 20; i++) {
            double l = 14.0 + 10.0 * rnd(seed + 60, i);
            if (age > l) {
                continue;
            }
            direction(seed + 61, i, 0.8, DIR);
            double v = (0.5 + 0.8 * rnd(seed + 62, i)) * Math.sqrt(rr) * 0.55;
            line(sink, x + DIR[0] * v * age, y + DIR[1] * v * age - 0.025 * age * age, z + DIR[2] * v * age, DIR[0] * v, DIR[1] * v - 0.05 * age, DIR[2] * v, 1.2 + rr * 0.2,
                0.1 + 0.02 * rr, EMBER, 1.0 - age / l);
        }
        // what it leaves: the crater's edge burning
        double grow = smooth((age - 5.0) / 6.0) * smooth((life - 12.0 - age) / 40.0);
        if (grow > 0.02) {
            int m = 0;
            for (int i = 0; i < FIRES; i++) {
                double h = heights == null ? 0.0 : heights[i];
                if (Double.isNaN(h)) {
                    continue;
                }
                double[] p = firePlace(seed, i, rr);
                PTS[m * 3] = x + Math.cos(p[0]) * p[1];
                PTS[m * 3 + 1] = y + h + 0.1;
                PTS[m * 3 + 2] = z + Math.sin(p[0]) * p[1];
                m++;
            }
            LegFire.flames(sink, PTS, m, (0.55 + 0.05 * rr) * (0.5 + 0.5 * grow), grow, age, FireMesh.BAND, 0.8, EMBER, seed + 80);
        }
    }

    /** How many places the crater's edge burns at, and where the {@code k}th is: the way round, and how far out. */
    public static final int FIRES = 9;

    public static double[] firePlace(int seed, int k, double radius) {
        return new double[] {(k + rnd(seed + 82, k) * 0.7) / FIRES * TURN, radius * (0.85 + 0.35 * rnd(seed + 83, k))};
    }

    /** A shell never closes round the eye. */
    private static double reachable(double x, double y, double z) {
        return Math.sqrt(x * x + y * y + z * z) * 0.9;
    }

    /** A piece of the cloud: fire while its {@code heat} lasts, then the smoke it leaves, lit from under for a while. */
    private static void burning(FireMesh.Sink sink, double x, double y, double z, double size, double vx, double vy, double vz, double stretch, double heat, double fade,
                                double time, int seed) {
        if (heat > 0.24) {
            FireMesh.puff(sink, x, y, z, size, vx, vy, vz, stretch, 0.45, heat, 0.45, heat < 0.7, fade, time, seed);
            return;
        }
        double t = clamp((0.24 - heat) * 1.5);
        FireMesh.palette(FireMesh.SMOKE);
        FireMesh.puff(sink, x, y, z, size * (1.0 + 0.28 * t), 0.0, 1.0, 0.0, 0.4, 0.2, 0.66 - 0.38 * t, 0.45, false, 0.9 * fade, time * 0.6, seed);
        FireMesh.palette(FireMesh.BAND);
        if (t < 0.8) {
            FireMesh.puff(sink, x, y - size * 0.35, z, size * 0.74 * (1.0 - 0.5 * t), 0.0, 1.0, 0.0, 0.4, 0.4, 0.5 - 0.3 * t, 0.5, true, (1.0 - t / 0.8) * fade, time, seed + 7);
        }
    }

    // ------------------------------------------------------------------------------------------------------ C (dragon): the bite

    /**
     * The air the lunging head drives before it: the snout at (x, y, z) going along (ux, uy, uz) (unit), {@code size} its breadth,
     * {@code t} 0 to 1 through the lunge.
     */
    public static void lunge(FireMesh.Sink sink, double x, double y, double z, double ux, double uy, double uz, double size, double t, int seed) {
        double on = smooth(t / 0.25) * (1.0 - smooth((t - 0.7) / 0.3));
        if (on < 0.02) {
            return;
        }
        front(sink, x + ux * size * 0.9, y + uy * size * 0.9, z + uz * size * 0.9, ux, uy, uz, size * 1.5, size * 2.2, JADE, EDGE, 0.6 * on);
        double[] b = new double[6];
        FireMesh.basis(ux, uy, uz, b);
        for (int k = 0; k < 10; k++) {
            double cyc = frac(t * 2.2 + rnd(seed, k));
            double a = rnd(seed, 20 + k) * TURN;
            double out = size * (1.3 + 0.7 * rnd(seed, 40 + k));
            double back = size * (4.5 * cyc - 1.0);
            line(sink, x - ux * back + (b[0] * Math.cos(a) + b[3] * Math.sin(a)) * out, y - uy * back + (b[1] * Math.cos(a) + b[4] * Math.sin(a)) * out,
                z - uz * back + (b[2] * Math.cos(a) + b[5] * Math.sin(a)) * out, ux, uy, uz, size * 1.4, 0.07, JADE, 0.9 * on * Math.sin(Math.PI * cyc));
        }
    }

    /** How long the jaws' snap lasts (ticks). */
    public static final double SNAP_LIFE = 9.0;

    /**
     * The jaws shut at (x, y, z), the head looking along (ux, uy, uz) (unit): a flash where the teeth meet, the air crushed out between
     * them in a flat burst to either side, two crescents thrown off above and below.
     */
    public static void snap(FireMesh.Sink sink, double x, double y, double z, double ux, double uy, double uz, double size, double age, int seed) {
        if (age < 0.0 || age > SNAP_LIFE) {
            return;
        }
        double t = age / SNAP_LIFE;
        double out = ease(t * 1.2);
        double fade = 1.0 - smooth((t - 0.25) / 0.75);
        // the plane the teeth meet in: the way ahead and the side; its normal is up out of it
        double sx = uz;
        double sz = -ux;
        double l = Math.max(1.0E-6, Math.sqrt(sx * sx + sz * sz));
        sx /= l;
        sz /= l;
        double px = uy * sz;
        double py = uz * sx - ux * sz;
        double pz = -uy * sx;
        if (age < 3.0) {
            FireMesh.shell(sink, x, y, z, Math.min(size * (0.5 + 0.35 * age), reachable(x, y, z)), 0xFFF8E6, 0.8 * (1.0 - age / 3.0), 0.0);
        }
        FireMesh.ring(sink, x, y, z, px, py, pz, size * (0.3 + 1.7 * out), size * 0.5 * (1.0 - 0.6 * t), 0.05, EDGE, 0.9 * fade);
        double ahead = Math.PI * 0.5;
        for (int side = -1; side <= 1; side += 2) {
            crescent(sink, x, y, z, sx, 0.0, sz, size * (0.8 + 1.1 * out), 0.0, ahead + side * (0.5 + 0.5 * out) - 0.8, 1.6, 0.0, size * 0.9 * (1.0 - 0.5 * t), 0.0, DEEP, JADE,
                EDGE, 0.8 * fade);
        }
        for (int k = 0; k < 14; k++) {
            double a = TURN * (k + 0.6 * rnd(seed, k)) / 14.0;
            double dx = sx * Math.cos(a) + ux * Math.sin(a);
            double dy = uy * Math.sin(a) + 0.25 * (rnd(seed, 30 + k) - 0.5);
            double dz = sz * Math.cos(a) + uz * Math.sin(a);
            double far = size * (0.5 + 2.2 * out * (0.6 + 0.5 * rnd(seed, 50 + k)));
            line(sink, x + dx * far, y + dy * far, z + dz * far, dx, dy, dz, size * 0.7 * (1.0 - 0.5 * t), 0.06, 0xFFE7A6, 0.95 * fade);
        }
    }
}
