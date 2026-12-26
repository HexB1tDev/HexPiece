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
package com.hexhaki.piece.lucci;

import com.hexhaki.piece.blackleg.LegFire;
import com.hexhaki.piece.dragon.FireMesh;
import com.hexhaki.piece.gura.QuakeArt;

/**
 * The Neko Neko no Mi's effects in both forms, all but Heaven's Demise's (lucci/DemiseArt): solid blades of light and torn air, drawn as
 * FireMesh's quads round the camera at the origin, ages in ticks, pure (the tests count what each draws). Every one is made of the same
 * few shapes: the lens (a blade with a white cutting edge, a ridge above and below it and a ragged afterglow streaming off its back),
 * bent into a claw mark, a crescent in flight or a swing round the body; the front of struck air, a smooth bowl of it with no line drawn
 * round it; the air it tears loose, slashes that fly off; the black fire, FireMesh's puffs as every fire of HexPiece is; the explosion made of them; needles flung out
 * of a hit. The human's and the hybrid's are white steel and a leopard's amber, the awakened form's white-hot violet running into black.
 * Everything lives in the air where it happens; the ground breaks (gura/QuakeArt) only where there is ground.
 */
public final class FangArt {
    /** Light from the cutting edge to the last of the afterglow: torn air, the same coated in Armament, the leopard's amber, the awakened violet. */
    public static final int[] STEEL = {0xFFFFFF, 0xEEF7FF, 0x9CC6EA, 0x4D79A6};
    public static final int[] COATED = {0xFFFFFF, 0xDCC9F4, 0x5F3D84, 0x170B24};
    public static final int[] AMBER = {0xFFFFFF, 0xFFF1C2, 0xFFAE2B, 0xB4500A};
    public static final int[] VIOLET = {0xFFFFFF, 0xE7DBFF, 0x8A4BFF, 0x250A5C};
    /** Its black fire bursting: violet light as hot as an ordinary fire's yellow, black where that is red (FireMesh's bands). */
    static final int[] FLARE = {0x05020A, 0x12072C, 0x2A1068, 0x4E22B8, 0x7740EE, 0xA077FF, 0xD3BEFF, 0xFFFFFF};

    public static final double PIERCE_LIFE = 9.0;
    public static final double REND_LIFE = 13.0;
    public static final double FLURRY_LIFE = 7.0;
    public static final double SWEEP_LIFE = 9.0;
    public static final double WARD_LIFE = 9.0;
    public static final double RING_LIFE = 8.0;
    public static final double BURST_LIFE = 11.0;
    public static final double LAUNCH_LIFE = 8.0;
    public static final double SLIP_LIFE = 12.0;
    public static final double QUAKE_LIFE = QuakeArt.BLOW_LIFE;
    public static final double CUT_LIFE = 9.0;
    public static final double KING_LIFE = 16.0;
    public static final double SIX_LIFE = 14.0;
    public static final double LANCE_LIFE = 16.0;
    public static final double CRASH_LIFE = 16.0;
    public static final double KICK_LIFE = 11.0;
    public static final double BLAST_LIFE = 26.0;
    public static final double DASH_LIFE = 13.0;
    public static final double DOOM_LIFE = QuakeArt.BLOW_LIFE;
    public static final double MEET_LIFE = 24.0;

    private static final int MOST = 40;
    private static final double[] SPINE = new double[(MOST + 1) * 3];
    private static final double[] EDGE = new double[(MOST + 1) * 3];
    private static final double[] SIDE = new double[(MOST + 1) * 3];
    private static final double[] FULL = new double[MOST + 1];
    private static final double[] ROW = new double[(MOST + 1) * 3 * 7];
    private static final double[] B = new double[6];
    private static final double[] XYZ = new double[12];
    private static final int[] ARGB = new int[4];

    private FangArt() {
    }

    static double r(int seed, int i) {
        return FireMesh.rand(seed, i);
    }

    public static double clamp(double v) {
        return v < 0.0 ? 0.0 : v > 1.0 ? 1.0 : v;
    }

    public static double ease(double u) {
        double t = clamp(u);
        return 1.0 - (1.0 - t) * (1.0 - t) * (1.0 - t);
    }

    public static int many(double n) {
        return Math.max(1, (int) Math.round(n * FireMesh.quality));
    }

    /** A ball of black fire's radius, held under the share of the view above which a puff is cut four times finer: a blast is many of them. */
    static double held(double radius, double x, double y, double z) {
        return Math.min(radius, 0.158 * Math.sqrt(x * x + y * y + z * z));
    }

    static int steps(double n) {
        return Math.max(8, Math.min(MOST, (int) Math.round(n * (0.4 + 0.6 * FireMesh.quality))));
    }

    // ------------------------------------------------------------------------------------------------------ the shapes

    private static void put(int corner, double[] from, int at, int rgba) {
        XYZ[corner * 3] = from[at];
        XYZ[corner * 3 + 1] = from[at + 1];
        XYZ[corner * 3 + 2] = from[at + 2];
        ARGB[corner] = rgba;
    }

    /** One quad between rows {@code a} and {@code b} of {@link #ROW}, from step {@code i} to the next. */
    private static void band(FireMesh.Sink sink, int a, int b, int i, int rgbA, double a0, double a1, int rgbB, double b0, double b1) {
        if (a0 < 0.004 && a1 < 0.004 && b0 < 0.004 && b1 < 0.004) {
            return;
        }
        int ra = a * (MOST + 1) * 3;
        int rb = b * (MOST + 1) * 3;
        put(0, ROW, ra + i * 3, FireMesh.argb(clamp(a0), rgbA));
        put(1, ROW, ra + i * 3 + 3, FireMesh.argb(clamp(a1), rgbA));
        put(2, ROW, rb + i * 3 + 3, FireMesh.argb(clamp(b1), rgbB));
        put(3, ROW, rb + i * 3, FireMesh.argb(clamp(b0), rgbB));
        sink.quad(XYZ, ARGB);
    }

    private static void row(int k, int i, double ahead, double up) {
        int at = (k * (MOST + 1) + i) * 3;
        for (int c = 0; c < 3; c++) {
            ROW[at + c] = SPINE[i * 3 + c] + EDGE[i * 3 + c] * ahead + SIDE[i * 3 + c] * up;
        }
    }

    /**
     * The blade along {@link #SPINE} ({@code n} steps; {@link #EDGE} the way its cutting edge faces, {@link #SIDE} its thickness,
     * {@link #FULL} how much of its breadth each step has, 0 at its points): {@code width} across and {@code thick} from its middle to a
     * ridge, its afterglow {@code tail} of its width long, ragged, licking as {@code time} runs.
     */
    private static void lens(FireMesh.Sink sink, int n, double width, double thick, double tail, int[] lit, double alpha, double time, int seed) {
        if (alpha < 0.004 || width < 1.0E-3) {
            return;
        }
        for (int i = 0; i <= n; i++) {
            double f = FULL[i];
            double w = width * f;
            double rag = 0.45 + 0.75 * r(seed, i) + 0.25 * Math.sin(time * 1.3 + i * 2.1);
            row(0, i, w * 0.5, 0.0);
            row(1, i, w * 0.24, thick * f * 0.7);
            row(2, i, w * 0.24, -thick * f * 0.7);
            row(3, i, -w * 0.08, thick * f);
            row(4, i, -w * 0.08, -thick * f);
            row(5, i, -w * 0.5, 0.0);
            row(6, i, -w * (0.5 + tail * rag), 0.0);
        }
        for (int i = 0; i < n; i++) {
            double p = alpha * Math.min(1.0, FULL[i] * 4.0);
            double q = alpha * Math.min(1.0, FULL[i + 1] * 4.0);
            for (int side = 0; side < 2; side++) {
                band(sink, 0, 1 + side, i, lit[0], p, q, lit[0], p, q);
                band(sink, 1 + side, 3 + side, i, lit[0], p, q, lit[1], p, q);
                band(sink, 3 + side, 5, i, lit[1], p, q, lit[2], p * 0.92, q * 0.92);
            }
            if (tail > 0.0) {
                band(sink, 5, 6, i, lit[2], p * 0.8, q * 0.8, lit[3], 0.0, 0.0);
            }
        }
    }

    private static void step(int i, double px, double py, double pz, double ex, double ey, double ez, double sx, double sy, double sz, double full) {
        double l = Math.max(1.0E-9, Math.sqrt(ex * ex + ey * ey + ez * ez));
        SPINE[i * 3] = px;
        SPINE[i * 3 + 1] = py;
        SPINE[i * 3 + 2] = pz;
        EDGE[i * 3] = ex / l;
        EDGE[i * 3 + 1] = ey / l;
        EDGE[i * 3 + 2] = ez / l;
        SIDE[i * 3] = sx;
        SIDE[i * 3 + 1] = sy;
        SIDE[i * 3 + 2] = sz;
        FULL[i] = full;
    }

    /** How full a blade is {@code s} of the way from its root to its point: a needle at both ends, its belly past the middle. */
    static double belly(double s) {
        double t = clamp(s);
        return Math.pow(Math.sin(Math.PI * Math.pow(t, 1.25)), 1.2);
    }

    /**
     * A claw mark torn along ({@code wx}, ...) (unit) through ({@code x}, ...), {@code half} from its middle to its point, bowed
     * {@code bow} of that towards ({@code ox}, ...) (unit, square to it: the way its cutting edge faces) and bent back round the body
     * from ({@code nx}, ...) (unit, the way of the blow). It is torn from one point to the other in two ticks, hangs, then closes after
     * itself; {@code life} its whole life.
     */
    public static void claw(FireMesh.Sink sink, double x, double y, double z, double wx, double wy, double wz, double ox, double oy, double oz,
                            double nx, double ny, double nz, double half, double bow, double width, double age, double life, int[] lit, int seed) {
        if (age < 0.0 || age >= life) {
            return;
        }
        double u = age / life;
        double cut = ease((age + 0.35) / 2.4);
        double gone = clamp((u - 0.35) / 0.65);
        gone = gone * gone * 0.92;
        if (cut - gone < 0.03) {
            return;
        }
        double alive = 1.0 - Math.pow(u, 3.0);
        double swell = 1.0 + 0.5 * Math.max(0.0, 1.0 - age / 3.0);
        int n = steps(24);
        for (int i = 0; i <= n; i++) {
            double s = i / (double) n;
            double q = (gone + (cut - gone) * s) * 2.0 - 1.0;
            double b = bow * half * (1.0 - q * q);
            double back = -0.32 * half * q * q;
            step(i, x + wx * q * half + ox * b + nx * back, y + wy * q * half + oy * b + ny * back, z + wz * q * half + oz * b + nz * back,
                ox + wx * 2.0 * q * bow, oy + wy * 2.0 * q * bow, oz + wz * 2.0 * q * bow, nx, ny, nz, belly(s));
        }
        lens(sink, n, width * swell * (0.35 + 0.65 * alive), width * 0.3 * alive, 1.5, lit, alive, age, seed);
    }

    /**
     * {@code count} claw marks side by side across a body at ({@code x}, ...) struck along ({@code dx}, ...) (unit): torn at {@code angle}
     * (radians from level, in the plane square to the blow), {@code gap} apart, each a beat after the last, the middle one the longest.
     */
    public static void claws(FireMesh.Sink sink, double x, double y, double z, double dx, double dy, double dz, double angle, int count, double half,
                             double gap, double width, double age, double life, int[] lit, int seed) {
        FireMesh.basis(dx, dy, dz, B);
        double cos = Math.cos(angle);
        double sin = Math.sin(angle);
        double wx = B[0] * cos + B[3] * sin;
        double wy = B[1] * cos + B[4] * sin;
        double wz = B[2] * cos + B[5] * sin;
        double ox = -B[0] * sin + B[3] * cos;
        double oy = -B[1] * sin + B[4] * cos;
        double oz = -B[2] * sin + B[5] * cos;
        for (int k = 0; k < count; k++) {
            double at = k - (count - 1) * 0.5;
            double size = 1.0 - 0.17 * Math.abs(at);
            double slide = 0.12 * half * at;
            claw(sink, x + ox * gap * at + wx * slide, y + oy * gap * at + wy * slide, z + oz * gap * at + wz * slide, wx, wy, wz, ox, oy, oz,
                dx, dy, dz, half * size, 0.2, width * size, age - k * 0.55, life - count * 0.55, lit, seed * 11 + k);
        }
    }

    /**
     * A crescent in flight at ({@code x}, ...) along ({@code dx}, ...), its span along ({@code ax}, ...) (unit, square to the flight),
     * {@code width} across from horn to horn, the horns swept back to needles.
     */
    public static void crescent(FireMesh.Sink sink, double x, double y, double z, double dx, double dy, double dz, double ax, double ay, double az,
                         double width, double deep, double thick, double tail, int[] lit, double alpha, double time, int seed) {
        crescent(sink, 34, x, y, z, dx, dy, dz, ax, ay, az, width, deep, thick, tail, lit, alpha, time, seed);
    }

    /** As above, in {@code fine} steps from horn to horn (a small one needs few). */
    private static void crescent(FireMesh.Sink sink, int fine, double x, double y, double z, double dx, double dy, double dz, double ax, double ay,
                                 double az, double width, double deep, double thick, double tail, int[] lit, double alpha, double time, int seed) {
        double ux = ay * dz - az * dy;
        double uy = az * dx - ax * dz;
        double uz = ax * dy - ay * dx;
        double span = Math.toRadians(74.0);
        double radius = width * 0.5 / Math.sin(span);
        int n = steps(fine);
        for (int i = 0; i <= n; i++) {
            double s = i / (double) n * 2.0 - 1.0;
            double a = s * span;
            double across = Math.sin(a) * radius;
            double ahead = (Math.cos(a) - 0.75) * radius * 0.85 - radius * 0.16 * s * s * s * s;
            step(i, x + ax * across + dx * ahead, y + ay * across + dy * ahead, z + az * across + dz * ahead,
                dx * Math.cos(a) + ax * Math.sin(a) * 0.7, dy * Math.cos(a) + ay * Math.sin(a) * 0.7, dz * Math.cos(a) + az * Math.sin(a) * 0.7,
                ux, uy, uz, Math.pow(Math.max(0.0, Math.cos(s * Math.PI / 2.0)), 0.85));
        }
        lens(sink, n, deep, thick, tail, lit, alpha, time, seed);
    }

    /**
     * A swing round ({@code x}, ...) about ({@code ux}, ...) (unit): a blade {@code radius} out, from {@code start} through {@code sweep}
     * radians (its point leading), {@code width} across, its cutting edge outward.
     */
    static void swing(FireMesh.Sink sink, double x, double y, double z, double ux, double uy, double uz, double radius, double start, double sweep,
                      double width, double thick, double tail, int[] lit, double alpha, double time, int seed) {
        if (Math.abs(sweep) < 0.05) {
            return;
        }
        FireMesh.basis(ux, uy, uz, B);
        int n = steps(Math.min(MOST, 10 + Math.abs(sweep) * 8.0));
        for (int i = 0; i <= n; i++) {
            double s = i / (double) n;
            double a = start + sweep * s;
            double ox = B[0] * Math.cos(a) + B[3] * Math.sin(a);
            double oy = B[1] * Math.cos(a) + B[4] * Math.sin(a);
            double oz = B[2] * Math.cos(a) + B[5] * Math.sin(a);
            step(i, x + ox * radius, y + oy * radius, z + oz * radius, ox, oy, oz, ux, uy, uz, Math.pow(s, 0.8) * Math.min(1.0, (1.0 - s) * 5.0));
        }
        lens(sink, n, width, thick, tail, lit, alpha, time, seed);
    }

    /** A front's cut: how many steps from its crown to its rim. */
    private static final int OUT = 6;
    /** How bright a front is at each of them: near clear at its crown, swelling softly, nothing at its rim, so no line is ever drawn round it. */
    private static final double[] SWELL = {0.10, 0.12, 0.17, 0.27, 0.42, 0.46, 0.0};

    /**
     * A front of struck air driven along ({@code ux}, ...) (unit) through ({@code x}, ...), {@code radius} round there: a smooth bowl of it, its
     * crown leading, in the light {@code body} swelling toward {@code crest}.
     */
    public static void front(FireMesh.Sink sink, double x, double y, double z, double ux, double uy, double uz, double radius, int crest, int body,
                             double alpha, int seed) {
        if (alpha < 0.006 || radius < 0.05) {
            return;
        }
        FireMesh.basis(ux, uy, uz, B);
        double half = 0.95;
        double ball = radius / Math.sin(half);
        double back = ball * Math.cos(half);
        int n = steps(28);
        for (int k = 0; k <= OUT; k++) {
            for (int i = 0; i <= n; i++) {
                double a = (i % n) * Math.PI * 2.0 / n;
                double wave = 1.0 + (0.05 * Math.sin(a * 2.0 + seed * 1.7) + 0.035 * Math.sin(a * 3.0 - seed * 2.3)) * k / OUT;
                double e = half * k / OUT * wave;
                double ahead = Math.cos(e) * ball - back;
                double out = Math.sin(e) * ball;
                double c = Math.cos(a) * out;
                double s = Math.sin(a) * out;
                int at = (k * (MOST + 1) + i) * 3;
                ROW[at] = x + ux * ahead + B[0] * c + B[3] * s;
                ROW[at + 1] = y + uy * ahead + B[1] * c + B[4] * s;
                ROW[at + 2] = z + uz * ahead + B[2] * c + B[5] * s;
            }
        }
        for (int k = 0; k < OUT; k++) {
            int inner = FireMesh.mix(body, crest, 0.7 * k / OUT);
            int outer = FireMesh.mix(body, crest, 0.7 * (k + 1) / OUT);
            for (int i = 0; i < n; i++) {
                band(sink, k, k + 1, i, inner, alpha * SWELL[k], alpha * SWELL[k], outer, alpha * SWELL[k + 1], alpha * SWELL[k + 1]);
            }
        }
    }

    /**
     * What a blow tears out of ({@code x}, ...) within {@code open} radians of ({@code dx}, ...) (unit), {@code count} pieces thrown out to
     * {@code reach}, each {@code size} big, over {@code life} ticks: slashes of air, small crescents of it flying turned every way; of the awakened
     * form ({@code dark}) puffs of its black fire, drawn out behind as they fly.
     */
    public static void gust(FireMesh.Sink sink, double x, double y, double z, double dx, double dy, double dz, double open, int count, double reach,
                     double size, boolean dark, double age, double life, int seed) {
        if (age < 0.0 || age >= life) {
            return;
        }
        double[] b = new double[6];
        FireMesh.basis(dx, dy, dz, b);
        double u = age / life;
        int n = many(count);
        double low = Math.cos(Math.min(Math.PI, open));
        FireMesh.palette(FLARE);
        try {
            for (int i = 0; i < n; i++) {
                double a = Math.PI * 2.0 * (i + 0.8 * r(seed, i)) / n;
                double c = low + (1.0 - low) * r(seed, i + 40);
                double s = Math.sqrt(Math.max(0.0, 1.0 - c * c));
                double vx = dx * c + (b[0] * Math.cos(a) + b[3] * Math.sin(a)) * s;
                double vy = dy * c + (b[1] * Math.cos(a) + b[4] * Math.sin(a)) * s;
                double vz = dz * c + (b[2] * Math.cos(a) + b[5] * Math.sin(a)) * s;
                double out = reach * (0.35 + 0.65 * r(seed, i + 80)) * (dark ? ease(u * 1.2) : 1.0 - Math.pow(1.0 - u, 1.7));
                if (dark) {
                    double big = size * (0.6 + 0.5 * r(seed, i + 120)) * (0.4 + 0.6 * ease(u * 3.0)) * (1.0 - u * u * 0.85);
                    FireMesh.puff(sink, x + vx * out, y + vy * out, z + vz * out, held(big, x + vx * out, y + vy * out, z + vz * out), vx, vy, vz, 1.4 - u, 0.8, 0.86 - 0.7 * u, 0.35, true,
                        1.0 - smooth((u - 0.7) / 0.3), age * 1.1 + i, seed * 13 + i);
                } else {
                    slash(sink, x + vx * out, y + vy * out, z + vz * out, vx, vy, vz, Math.PI * r(seed, i + 160),
                        size * (2.2 + 2.0 * r(seed, i + 120)) * (0.5 + 0.5 * ease(u * 4.0)), u, age, seed * 13 + i);
                }
            }
        } finally {
            FireMesh.palette(FireMesh.BAND);
        }
    }

    /** One slash of air at ({@code x}, ...) flying along ({@code vx}, ...) (unit), {@code turn} radians round its way, {@code width} across. */
    private static void slash(FireMesh.Sink sink, double x, double y, double z, double vx, double vy, double vz, double turn, double width, double u,
                              double age, int seed) {
        FireMesh.basis(vx, vy, vz, B);
        double c = Math.cos(turn);
        double s = Math.sin(turn);
        double thin = 1.0 - 0.45 * u;
        crescent(sink, 7, x, y, z, vx, vy, vz, B[0] * c + B[3] * s, B[1] * c + B[4] * s, B[2] * c + B[5] * s, width, 0.24 * width * thin, 0.05 * width * thin,
            1.6, STEEL, 0.9 * (1.0 - smooth((u - 0.25) / 0.6)), age, seed);
    }

    public static double smooth(double v) {
        double t = clamp(v);
        return t * t * (3.0 - 2.0 * t);
    }

    /**
     * An explosion at ({@code x}, ...), {@code radius} its reach, over {@code life} ticks: a white flash, a ball of pressure running out of it,
     * slashes of air thrown every way (of the awakened form, {@code dark}, great puffs of black fire that swell, rise and thin), needles flung all
     * round.
     */
    public static void boom(FireMesh.Sink sink, double x, double y, double z, double radius, double age, double life, int[] lit, boolean dark,
                            int seed) {
        if (age < 0.0 || age >= life) {
            return;
        }
        double u = age / life;
        if (age < 3.5) {
            double f = 1.0 - age / 3.5;
            FireMesh.shell(sink, x, y, z, radius * (0.26 + 0.36 * (1.0 - f)), lit[0], 0.95 * f, 0.35 * f);
            FireMesh.shell(sink, x, y, z, radius * (0.45 + 0.5 * (1.0 - f)), lit[2], 0.4 * f, 0.08 * f);
        }
        double run = age / 9.0;
        if (run < 1.0) {
            FireMesh.shell(sink, x, y, z, radius * (0.4 + 0.95 * ease(run)), lit[2], 0.02 * (1.0 - run), 0.5 * (1.0 - run));
        }
        if (dark) {
            blackBurst(sink, x, y, z, radius, u, age, seed);
        } else {
            gust(sink, x, y, z, 0, 1, 0, Math.PI, 12, 1.5 * radius, 0.24 * radius, false, age, Math.min(life, 14.0), seed + 30);
        }
        needles(sink, x, y, z, 0, 1, 0, Math.PI, 18, 1.55 * radius, 0.36 * radius, 0.02 * radius, lit, u * 1.5, seed + 60);
    }

    /**
     * The black fire of a blast {@code radius} across at ({@code x}, ...), {@code u} (0 to 1) of the way through it: built as the fire of every
     * other blast is (mera/MeraArt.burst): a ball of puffs swelling out, a column of them rising through it, tongues licking off its foot;
     * violet-white as it goes off, violet with black tips as it burns, black as it dies.
     */
    private static void blackBurst(FireMesh.Sink sink, double x, double y, double z, double radius, double u, double age, int seed) {
        double fade = 1.0 - smooth((u - 0.5) / 0.5);
        double heat = 0.88 - 0.72 * u;
        FireMesh.palette(FLARE);
        try {
            int column = radius > 2.0 ? 3 : 2;
            for (int k = column - 1; k >= 0; k--) {
                double up = radius * (0.15 + 0.42 * k) * ease((age + 0.5) / 8.0) + radius * 0.5 * u * k / column;
                puff(sink, x + Math.sin(age * 0.2 + k) * radius * 0.06, y + up, z, radius * (0.5 - 0.07 * k) * (0.5 + 0.5 * ease((age + 0.5) / 4.0)) * (1.0 - 0.5 * u),
                    0.0, 1.0, 0.0, 1.0 + 0.3 * k, heat - 0.1 * k, fade * (1.0 - 0.12 * k), age * 1.5 + k, seed + 40 + k);
            }
            int balls = many(6);
            for (int i = 0; i < balls; i++) {
                double a = Math.PI * 2.0 * (i + 0.8 * r(seed, i)) / balls;
                double tilt = (r(seed, i + 20) - 0.35) * 1.7;
                double out = radius * (0.45 + 0.35 * r(seed, i + 40)) * ease((age + 0.5) / 8.0);
                double dx = Math.cos(a) * Math.cos(tilt);
                double dy = Math.sin(tilt);
                double dz = Math.sin(a) * Math.cos(tilt);
                puff(sink, x + dx * out, y + dy * out + radius * 0.4 * u, z + dz * out, radius * (0.28 + 0.14 * r(seed, i + 60)) * (0.5 + 0.5 * ease((age + 0.5) / 4.0))
                    * (1.0 - 0.6 * u), dx, dy + 0.8, dz, 0.7, heat, fade, age * 1.5, seed * 13 + i);
            }
        } finally {
            FireMesh.palette(FireMesh.BAND);
        }
        tongues(sink, x, y - 0.25 * radius, z, radius * (0.3 + 0.5 * ease(age / 7.0)), 5, 0.17 * radius, fade, age, FLARE, 0.8 - 0.55 * u, seed + 80);
    }

    /** One puff of black fire, torn and outlined as every other fire's are. */
    private static void puff(FireMesh.Sink sink, double x, double y, double z, double radius, double vx, double vy, double vz, double stretch,
                             double heat, double alpha, double time, int seed) {
        FireMesh.puff(sink, x, y, z, held(radius, x, y, z), vx, vy, vz, stretch, 0.8, heat, 0.35, true, alpha, time, seed);
    }

    /**
     * A dome of pressure at ({@code x}, ...) driven along ({@code dx}, ...) (unit): the front of a sphere {@code radius} round, opened
     * {@code open} radians from its crown, clear at the crown and bright towards its lip.
     */
    static void dome(FireMesh.Sink sink, double x, double y, double z, double dx, double dy, double dz, double radius, double open, int crown, int lip,
                     double alpha, int seed) {
        if (alpha < 0.004 || radius < 0.02) {
            return;
        }
        FireMesh.basis(dx, dy, dz, B);
        int n = steps(28);
        int rows = 5;
        for (int k = 0; k <= rows; k++) {
            double e = open * k / rows;
            for (int i = 0; i <= n; i++) {
                double a = i * Math.PI * 2.0 / n;
                double rag = k == rows ? 1.0 + 0.09 * (r(seed, i % n) - 0.5) : 1.0;
                double out = Math.sin(e) * radius * rag;
                double ahead = Math.cos(e) * radius;
                int at = (k * (MOST + 1) + i) * 3;
                double c = Math.cos(a) * out;
                double s = Math.sin(a) * out;
                ROW[at] = x + dx * ahead + B[0] * c + B[3] * s;
                ROW[at + 1] = y + dy * ahead + B[1] * c + B[4] * s;
                ROW[at + 2] = z + dz * ahead + B[2] * c + B[5] * s;
            }
        }
        for (int k = 0; k < rows; k++) {
            double t0 = k / (double) rows;
            double t1 = (k + 1) / (double) rows;
            double a0 = alpha * (0.05 + 0.95 * t0 * t0 * t0) * (k == rows - 1 ? 1.0 : 0.8);
            double a1 = k == rows - 1 ? 0.0 : alpha * (0.05 + 0.95 * t1 * t1 * t1);
            for (int i = 0; i < n; i++) {
                band(sink, k, k + 1, i, FireMesh.mix(crown, lip, t0), a0, a0, FireMesh.mix(crown, lip, t1), a1, a1);
            }
        }
    }

    /**
     * Needles flung out of ({@code x}, ...): {@code count} of them, within {@code open} radians of ({@code dx}, ...) (unit; a half turn or
     * more: all round), out to {@code reach}, {@code length} long at first, thinning as {@code u} (0 to 1) runs out.
     */
    public static void needles(FireMesh.Sink sink, double x, double y, double z, double dx, double dy, double dz, double open, int count, double reach,
                        double length, double width, int[] lit, double u, int seed) {
        if (u < 0.0 || u >= 1.0) {
            return;
        }
        FireMesh.basis(dx, dy, dz, B);
        double fade = 1.0 - u * u;
        int n = many(count);
        double low = Math.cos(Math.min(Math.PI, open));
        for (int i = 0; i < n; i++) {
            double a = Math.PI * 2.0 * (i + r(seed, i)) / n;
            double c = low + (1.0 - low) * r(seed, i + 40);
            double s = Math.sqrt(Math.max(0.0, 1.0 - c * c));
            double vx = dx * c + (B[0] * Math.cos(a) + B[3] * Math.sin(a)) * s;
            double vy = dy * c + (B[1] * Math.cos(a) + B[4] * Math.sin(a)) * s;
            double vz = dz * c + (B[2] * Math.cos(a) + B[5] * Math.sin(a)) * s;
            double far = r(seed, i + 80);
            double out = reach * ease(u * 1.15) * (0.45 + 0.55 * far);
            double len = length * (0.5 + 0.8 * far) * (1.0 - 0.75 * u);
            FireMesh.streak(sink, x + vx * out, y + vy * out, z + vz * out, vx, vy, vz, len * 1.5, width * (0.45 + 0.45 * r(seed, i + 120)) * (1.0 - 0.5 * u),
                i % 3 == 0 ? lit[1] : lit[2], fade);
        }
    }

    private static final double[] FIRES = new double[16 * 3];

    /** Black fire (Black Leg's, in its black bands) burning round ({@code x}, ...) in {@code count} places {@code out} from it, {@code size} its scale. */
    static void blackFire(FireMesh.Sink sink, double x, double y, double z, double out, int count, double size, double power, double time, int seed) {
        tongues(sink, x, y, z, out, count, size, power, time, LegFire.BLACK, 0.35, seed);
    }

    private static void tongues(FireMesh.Sink sink, double x, double y, double z, double out, int count, double size, double power, double time,
                                int[] palette, double heat, int seed) {
        int n = Math.min(16, count);
        for (int i = 0; i < n; i++) {
            double a = Math.PI * 2.0 * (i + 0.8 * r(seed, i)) / n;
            double at = out * (0.75 + 0.5 * r(seed, i + 20));
            FIRES[i * 3] = x + Math.cos(a) * at;
            FIRES[i * 3 + 1] = y;
            FIRES[i * 3 + 2] = z + Math.sin(a) * at;
        }
        LegFire.flames(sink, FIRES, n, size, clamp(power), time, palette, heat, VIOLET[2], seed);
    }

    /** The pop of light a blow lands with: gone in three ticks. */
    public static void pop(FireMesh.Sink sink, double x, double y, double z, double size, int rgb, double age) {
        if (age >= 0.0 && age < 3.0) {
            double f = 1.0 - age / 3.0;
            FireMesh.shell(sink, x, y, z, size * (0.6 + 0.4 * ease(age / 2.0)), FireMesh.mix(rgb, 0xFFFFFF, 0.6 * f), 0.75 * f, 0.1 * f);
        }
    }

    // ------------------------------------------------------------------------------------------------------ the blows

    /**
     * A finger pistol, a punch or a kick going through a body at ({@code x}, ...) along ({@code dx}, ...) (unit), {@code size} its
     * strength: a needle of light clean through it, the air driven out behind it in a front and a few torn puffs, sparks after it.
     */
    public static void pierce(FireMesh.Sink sink, double x, double y, double z, double dx, double dy, double dz, double size, double age, int[] lit,
                              int seed) {
        if (age < 0.0 || age >= PIERCE_LIFE) {
            return;
        }
        double u = age / PIERCE_LIFE;
        double fade = 1.0 - u * u;
        double go = ease((age + 0.5) / 2.5);
        double back = clamp((age - 2.0) / 6.0);
        double head = (-0.5 + 3.0 * go) * size;
        double tail = (-1.3 + 4.2 * back) * size;
        if (head > tail) {
            DemiseArt.line(sink, x + dx * tail, y + dy * tail, z + dz * tail, x + dx * head, y + dy * head, z + dz * head, 0, 1, 0, 0.0, 0.42 * size,
                lit[0], lit[2], fade);
        }
        pop(sink, x, y, z, 0.34 * size, lit[1], age);
        double out = (0.4 + 0.9 * ease(age / 6.0)) * size;
        front(sink, x + dx * out, y + dy * out, z + dz * out, dx, dy, dz, (0.3 + 0.8 * ease(age / 6.0)) * size, lit[0], lit[2], 1.3 * (1.0 - u), seed);
        gust(sink, x + dx * 0.3 * size, y + dy * 0.3 * size, z + dz * 0.3 * size, dx, dy, dz, 0.45, 4, 2.1 * size, 0.2 * size, lit == VIOLET, age,
            PIERCE_LIFE, seed + 1);
        needles(sink, x, y, z, dx, dy, dz, 1.0, 9, 2.4 * size, 0.75 * size, 0.05 * size, lit, u, seed + 2);
    }

    /**
     * A heavy blow torn through a body at ({@code x}, ...) along ({@code dx}, ...) (unit): three claw marks at {@code angle}, a front
     * of struck air driven on behind them and needles flung after it.
     */
    public static void rend(FireMesh.Sink sink, double x, double y, double z, double dx, double dy, double dz, double angle, double size, double age,
                            int[] lit, int seed) {
        if (age < 0.0 || age >= REND_LIFE) {
            return;
        }
        double u = age / REND_LIFE;
        double fade = 1.0 - u;
        double fx = x - dx * 0.35;
        double fy = y - dy * 0.35;
        double fz = z - dz * 0.35;
        pop(sink, x, y, z, 0.6 * size, lit[1], age);
        double out = (0.3 + 1.1 * ease(age / 8.0)) * size;
        front(sink, x + dx * out, y + dy * out, z + dz * out, dx, dy, dz, (0.4 + 1.3 * ease(age / 8.0)) * size, lit[0], lit[2], 1.2 * fade, seed);
        gust(sink, x, y, z, dx, dy, dz, 0.7, 6, 2.6 * size, 0.3 * size, lit == VIOLET, age, REND_LIFE, seed + 7);
        claws(sink, fx, fy, fz, dx, dy, dz, angle, 3, 1.15 * size, 0.42 * size, 0.3 * size, age, REND_LIFE, lit, seed + 3);
        needles(sink, x, y, z, dx, dy, dz, 1.25, 10, 3.2 * size, 0.9 * size, 0.06 * size, lit, u * 1.2, seed + 5);
    }

    /**
     * Leopard Barrage's blows down the lane ahead of ({@code x}, ...) along ({@code dx}, ...) (unit), {@code reach} long: the air driven
     * ahead of each fist as a needle with a dome of pressure on its point; the last ({@code heavy}) one great one.
     */
    public static void flurry(FireMesh.Sink sink, double x, double y, double z, double dx, double dy, double dz, double reach, boolean heavy, double age,
                              int[] lit, int seed) {
        if (age < 0.0 || age >= FLURRY_LIFE) {
            return;
        }
        double[] b = new double[6];
        FireMesh.basis(dx, dy, dz, b);
        int n = heavy ? 1 : 5;
        for (int k = 0; k < n; k++) {
            double t = age - k * 0.45;
            if (t < 0.0 || t >= FLURRY_LIFE - 2.0) {
                continue;
            }
            double u = t / (FLURRY_LIFE - 2.0);
            double fade = 1.0 - u * u;
            double a = Math.PI * 2.0 * r(seed, k);
            double off = heavy ? 0.0 : 0.3 + 0.75 * r(seed, k + 5);
            double ox = (b[0] * Math.cos(a) + b[3] * Math.sin(a)) * off;
            double oy = (b[1] * Math.cos(a) + b[4] * Math.sin(a)) * off * 0.8;
            double oz = (b[2] * Math.cos(a) + b[5] * Math.sin(a)) * off;
            double size = heavy ? 1.5 : 0.75 + 0.25 * r(seed, k + 9);
            double head = 0.5 + (reach - 0.5) * ease(u * 1.3) * (heavy ? 1.0 : 0.65 + 0.35 * r(seed, k + 13));
            double tail = Math.max(0.2, head - (1.8 + size) * (1.0 - 0.5 * u));
            double hx = x + ox + dx * head;
            double hy = y + oy + dy * head;
            double hz = z + oz + dz * head;
            DemiseArt.line(sink, x + ox * 0.5 + dx * tail, y + oy * 0.5 + dy * tail, z + oz * 0.5 + dz * tail, hx, hy, hz, 0, 1, 0, 0.0, 0.55 * size,
                lit[0], lit[2], 0.95 * fade);
            double round = 0.75 * size * (0.7 + 0.5 * u);
            dome(sink, hx - dx * round, hy - dy * round, hz - dz * round, dx, dy, dz, round, 1.35, lit[1], lit[0], 0.95 * fade, seed + k);
        }
        if (heavy) {
            gust(sink, x + dx * 0.6, y + dy * 0.6, z + dz * 0.6, dx, dy, dz, 0.4, 7, reach, 0.34, lit == VIOLET, age, FLURRY_LIFE, seed + 20);
        }
    }

    /** Which way each of Fang Wheel's kicks goes (radians from the facing, to the kicking leg's own side): fanned over the whole arc, the last straight on. */
    private static final double[] FAN = {-0.75, 0.75, -0.35, 0.35, -0.1, 0.0};

    /** The way of Fang Wheel's {@code turn}th kick off the facing (radians). */
    public static double fan(int turn) {
        return FAN[Math.max(0, Math.min(FAN.length - 1, turn))];
    }

    /**
     * One of Fang Wheel's kicks off the foot, the body at ({@code x}, ...: the height of the foot) facing ({@code dx}, {@code dz}) (flat, unit): the leg
     * snaps up and a fang of air standing on its point goes off it, {@code way} radians off the facing, out to {@code reach}, leaning to the
     * leg's own side {@code hand} (1 or -1); {@code last}: the great one, two more beside it.
     */
    public static void sweep(FireMesh.Sink sink, double x, double y, double z, double dx, double dz, double reach, double way, int hand, boolean last,
                             double age, int[] lit, int seed) {
        if (age < 0.0 || age >= SWEEP_LIFE) {
            return;
        }
        double u = age / SWEEP_LIFE;
        double fade = 1.0 - u * u;
        for (int k = last ? -1 : 0; k <= (last ? 1 : 0); k++) {
            double w = way + 0.42 * k;
            double fx = dx * Math.cos(w) - dz * Math.sin(w);
            double fz = dz * Math.cos(w) + dx * Math.sin(w);
            double lean = hand * (0.42 + 0.1 * k);
            double head = 1.1 + (reach - 1.4) * ease((age + 0.3) / 7.0);
            double size = (last ? 3.3 : 2.5) * (k == 0 ? 1.0 : 0.75) * (0.55 + 0.45 * ease((age + 0.5) / 3.0));
            crescent(sink, x + fx * head, y + 0.25 + 0.3 * u, z + fz * head, fx, 0.0, fz, -fz * Math.sin(lean), Math.cos(lean), fx * Math.sin(lean), size,
                (last ? 0.78 : 0.6) * fade, 0.13 * fade, 1.8, lit, fade, age, seed + k);
        }
        if (last) {
            front(sink, x + dx * (1.2 + 2.2 * ease(u)), y + 0.3, z + dz * (1.2 + 2.2 * ease(u)), dx, 0.0, dz, 0.7 + 1.5 * ease(u * 1.3), lit[0], lit[2],
                1.2 * (1.0 - u), seed + 5);
            gust(sink, x + dx, y + 0.2, z + dz, dx, 0.15, dz, 0.55, 7, reach * 0.8, 0.34, lit == VIOLET, age, SWEEP_LIFE, seed + 6);
        }
    }

    /** A blow stopped on Iron Guard at ({@code x}, ...) from the way of ({@code dx}, ...) (unit, out of the guard): a dome of iron air, the blow's own breaking up on it. */
    public static void ward(FireMesh.Sink sink, double x, double y, double z, double dx, double dy, double dz, double age, int[] lit, int seed) {
        if (age < 0.0 || age >= WARD_LIFE) {
            return;
        }
        double u = age / WARD_LIFE;
        double fade = 1.0 - u * u;
        dome(sink, x - dx * 0.9, y - dy * 0.9, z - dz * 0.9, dx, dy, dz, 1.5 + 0.35 * ease(u), 1.0, lit[1], lit[2], fade, seed);
        gust(sink, x, y, z, dx, dy, dz, 1.5, 6, 1.6, 0.24, lit == VIOLET, age, WARD_LIFE, seed + 1);
        needles(sink, x, y, z, dx, dy, dz, 1.4, 9, 1.9, 0.6, 0.05, lit, u, seed + 2);
        pop(sink, x, y, z, 0.45, lit[1], age);
    }

    /** A breath of air alone, {@code size} its strength (a slip made ready, a blade spent). */
    public static void ring(FireMesh.Sink sink, double x, double y, double z, double dx, double dy, double dz, double size, double age, int[] lit,
                            int seed) {
        if (age < 0.0 || age >= RING_LIFE) {
            return;
        }
        double u = age / RING_LIFE;
        front(sink, x, y, z, dx, dy, dz, (0.35 + 1.5 * ease(u)) * size, lit[0], lit[2], 1.1 * (1.0 - u), seed);
        gust(sink, x, y, z, dx, dy, dz, 1.4, 5, 1.5 * size, 0.22 * size, lit == VIOLET, age, RING_LIFE, seed + 1);
    }

    /**
     * A burst of speed from ({@code x}, ...) (the feet) along ({@code dx}, {@code dz}) (flat, unit): the air it left behind bursting where it
     * stood, needles of it racing back and a wedge of air thrown up either side.
     */
    public static void burst(FireMesh.Sink sink, double x, double y, double z, double dx, double dz, double age, int[] lit, int seed) {
        if (age < 0.0 || age >= BURST_LIFE) {
            return;
        }
        double u = age / BURST_LIFE;
        boolean dark = lit == VIOLET;
        front(sink, x - dx * (0.2 + 0.7 * ease(u)), y + 1.0, z - dz * (0.2 + 0.7 * ease(u)), -dx, 0.0, -dz, 0.4 + 1.2 * ease(u * 1.3), lit[0], lit[2],
            1.2 * (1.0 - u), seed);
        gust(sink, x, y + 0.9, z, -dx, 0.1, -dz, 0.7, 8, 2.0, 0.4, dark, age, BURST_LIFE, seed + 1);
        gust(sink, x, y + 0.2, z, 0, 1, 0, 1.45, 4, 1.5, 0.34, dark, age, BURST_LIFE, seed + 2);
        needles(sink, x, y + 0.9, z, -dx, 0.12, -dz, 0.55, 9, 3.0, 1.5, 0.05, lit, u, seed + 4);
        for (int side = -1; side <= 1; side += 2) {
            // a wedge of air off each foot, its edge up and back
            double sx = -dz * side;
            double sz = dx * side;
            double ox = -dx * 0.5 + sx * 0.6;
            double oz = -dz * 0.5 + sz * 0.6;
            double l = Math.sqrt(ox * ox + oz * oz);
            claw(sink, x + sx * 0.45 - dx * 0.3, y + 0.35, z + sz * 0.45 - dz * 0.3, -dx * 0.8, 0.6, -dz * 0.8, dx * 0.6, 0.8, dz * 0.6, ox / l, 0.0, oz / l,
                0.85, 0.35, 0.24, age, BURST_LIFE, lit, seed + 7 + side);
        }
    }

    /** The air a thrown blade leaves where it left the leg at ({@code x}, ...) along ({@code dx}, ...) (unit). */
    public static void launch(FireMesh.Sink sink, double x, double y, double z, double dx, double dy, double dz, double width, double age, int[] lit,
                              int seed) {
        if (age < 0.0 || age >= LAUNCH_LIFE) {
            return;
        }
        double u = age / LAUNCH_LIFE;
        double fade = 1.0 - u;
        double size = 0.55 + 0.09 * width;
        double out = (0.2 + 1.6 * ease(u)) * size;
        front(sink, x + dx * out, y + dy * out, z + dz * out, dx, dy, dz, (0.4 + 1.5 * ease(u)) * size, lit[0], lit[2], 1.2 * fade, seed);
        gust(sink, x, y, z, dx, dy, dz, 0.75, 7, 2.6 * size, 0.32 * size, lit == VIOLET, age, LAUNCH_LIFE, seed + 1);
        needles(sink, x, y, z, dx, dy, dz, 0.7, 10, 3.6 * size, 1.2 * size, 0.06 * size, lit, u, seed + 2);
    }

    /**
     * What a slip leaves where the body stood ({@code x}, ...: its feet; {@code height} the body's), gone toward ({@code sx}, {@code sz})
     * (flat, unit): the air closing over the place in puffs from the knees to the head, drawn after it, and three thin cuts of it.
     */
    public static void slip(FireMesh.Sink sink, double x, double y, double z, double height, double sx, double sz, double age, int[] lit, int seed) {
        if (age < 0.0 || age >= SLIP_LIFE) {
            return;
        }
        double u = age / SLIP_LIFE;
        boolean dark = lit == VIOLET;
        for (int k = 0; k < 3; k++) {
            double h = height * (0.25 + 0.27 * k);
            gust(sink, x, y + h, z, sx, 0.05, sz, 1.1, dark ? 2 : 3, 0.75 + 0.2 * k, 0.17 * height, dark, age - 0.3 * k, SLIP_LIFE - 1.0, seed + k);
            double along = 0.25 + 0.9 * ease(u);
            claw(sink, x + sx * along, y + h, z + sz * along, sx, 0.0, sz, 0.0, k % 2 == 0 ? 1.0 : -1.0, 0.0, -sz, 0.0, sx, 0.75, 0.12, 0.12, age - 0.5 * k,
                SLIP_LIFE - 2.0, lit, seed + 5 + k);
        }
    }

    private static final int[] PLAIN = new int[QuakeArt.BLOW_SLABS * 2];

    /** {@link #quake} on level ground all of one colour, {@code rgb}. */
    public static void quake(FireMesh.Sink sink, double x, double y, double z, double radius, int rgb, double age, int[] lit, int seed) {
        java.util.Arrays.fill(PLAIN, rgb);
        quake(sink, x, y, z, radius, age, lit, seed, null, PLAIN);
    }

    /**
     * A foot (or a body) slammed into the ground at ({@code x}, ...), {@code radius} the blow's reach: the ground itself broken up and thrown open
     * (gura/QuakeArt.blow, its slabs lying where it does: {@code heights}, in its colours {@code ground}), a flash and a dome of struck air over it.
     */
    public static void quake(FireMesh.Sink sink, double x, double y, double z, double radius, double age, int[] lit, int seed, double[] heights,
                             int[] ground) {
        if (age < 0.0 || age >= QUAKE_LIFE) {
            return;
        }
        QuakeArt.blow(sink, x, y, z, radius, 0.6, age, seed, heights, ground);
        pop(sink, x, y + 0.2, z, 0.5 * radius, lit[1], age);
        double wave = age / 10.0;
        if (wave < 1.0) {
            front(sink, x, y + 0.35 * radius * ease(wave), z, 0, 1, 0, radius * (0.4 + 0.95 * ease(wave)), lit[0], lit[2], 1.2 * (1.0 - wave), seed);
        }
        needles(sink, x, y + 0.1, z, 0, 1, 0, 1.2, 12, 1.3 * radius, 0.3 * radius, 0.02 * radius, lit, age / 11.0, seed + 3);
    }

    // ------------------------------------------------------------------------------------------------------ the blades of air

    /**
     * The leopard's blade of air (Rankyaku, Cross Cut, Rake, and the awakened form's Sonic Kick) in flight at ({@code x}, ...) along
     * ({@code dx}, ...) (unit), its span along ({@code ax}, ...) (unit, square to the flight, tilted as thrown), {@code width} across,
     * {@code age} ticks in flight, {@code fade} 0 to 1 as it dies: a great crescent with a white edge and horns like fangs, two more
     * raked close behind it as claws follow one another ({@code raked}: one above and one below, all three abreast), the air torn off
     * its back; {@code dark}: the awakened form's, violet into black with black fire along it.
     */
    public static void fang(FireMesh.Sink sink, double x, double y, double z, double dx, double dy, double dz, double ax, double ay, double az,
                            double width, double age, double fade, boolean haki, boolean dark, boolean raked, int seed) {
        double live = 1.0 - clamp(fade);
        if (live < 0.02) {
            return;
        }
        int[] lit = haki ? COATED : dark ? VIOLET : STEEL;
        double open = 0.35 + 0.65 * ease((age + 0.6) / 3.0);
        double ux = ay * dz - az * dy;
        double uy = az * dx - ax * dz;
        double uz = ax * dy - ay * dx;
        double span = width * open;
        double deep = (0.55 + 0.1 * width) * (0.4 + 0.6 * live);
        double thick = (0.09 + 0.012 * width) * live;
        crescent(sink, x, y, z, dx, dy, dz, ax, ay, az, span, deep, thick, 1.9, lit, live, age, seed);
        for (int k = -1; k <= 1; k += 2) {
            double lift = raked ? 0.55 * k : 0.14 * k;
            double back = raked ? 0.7 : 0.55 + 0.45 * (k + 1);
            double size = raked ? 0.8 : 0.84 - 0.1 * (k + 1);
            crescent(sink, x + ux * lift - dx * back, y + uy * lift - dy * back, z + uz * lift - dz * back, dx, dy, dz, ax, ay, az, span * size,
                deep * 0.55, thick * 0.6, 1.6, lit, live * (raked ? 0.95 : 0.7), age, seed + 3 + k);
        }
        // the air torn off its back, longest behind its middle
        int n = many(8 + width);
        for (int i = 0; i < n; i++) {
            double s = -0.92 + 1.84 * (i + r(seed, i + (int) age * 17)) / n;
            double across = s * span * 0.5;
            double lead = -(1.0 - Math.sqrt(1.0 - s * s * 0.95)) * span * 0.32 - deep * 0.6;
            double len = (0.9 + 0.22 * width) * (0.5 + 0.8 * r(seed, i + 70)) * (1.0 - 0.4 * s * s);
            double lift = (r(seed, i + 90) - 0.5) * 0.4;
            FireMesh.streak(sink, x + ax * across + dx * (lead - len * 0.3) + ux * lift, y + ay * across + dy * (lead - len * 0.3) + uy * lift,
                z + az * across + dz * (lead - len * 0.3) + uz * lift, dx, dy, dz, len, 0.05, lit[1 + i % 2], 0.7 * live);
        }
        if (dark) {
            int slivers = many(6 + width);
            for (int i = 0; i < slivers; i++) {
                double c = -0.9 + 1.8 * (i + r(seed, i + 140)) / slivers;
                double across = c * span * 0.5;
                double lead = -(1.0 - Math.sqrt(1.0 - c * c * 0.95)) * span * 0.32 - deep * (0.35 + 0.4 * r(seed, i + 150));
                double lift = (r(seed, i + 160) - 0.5) * 0.5;
                double len = (1.1 + 0.2 * width) * (0.6 + 0.8 * r(seed, i + 170 + (int) age * 7)) * (1.0 - 0.5 * c * c);
                double px = x + ax * across + dx * lead + ux * lift;
                double py = y + ay * across + dy * lead + uy * lift;
                double pz = z + az * across + dz * lead + uz * lift;
                LeopardInk.spike(sink, px - dx * len, py - dy * len + 0.15 * len, pz - dz * len, px, py, pz, 0.07 + 0.04 * r(seed, i + 180), VIOLET[3],
                    0x07030F, 0.95 * live);
            }
        }
    }

    /** Sonic Kick's bolt: the awakened blade of air, a white needle driven through its middle and black fire torn off behind it. */
    public static void sonic(FireMesh.Sink sink, double x, double y, double z, double dx, double dy, double dz, double ax, double ay, double az,
                             double width, double run, double age, double fade, int seed) {
        double live = 1.0 - clamp(fade);
        if (live < 0.02) {
            return;
        }
        fang(sink, x, y, z, dx, dy, dz, ax, ay, az, width, age, fade, false, true, true, seed);
        double tail = Math.min(run, 6.5);
        double nose = width * 0.16;
        DemiseArt.line(sink, x - dx * tail, y - dy * tail, z - dz * tail, x + dx * nose, y + dy * nose, z + dz * nose, 0, 1, 0, 0.0, 0.75, VIOLET[0],
            VIOLET[2], live);
        int n = many(7);
        FireMesh.palette(FLARE);
        try {
            for (int k = 0; k < n; k++) {
                double phase = (age * 0.35 + k / (double) n) % 1.0;
                double back = 0.8 + 4.6 * phase;
                if (back > run) {
                    continue;
                }
                double side = (r(seed, k + 30) - 0.5) * width * 0.6;
                double lift = (r(seed, k + 50) - 0.5) * 1.1;
                FireMesh.puff(sink, x - dx * back + ax * side, y - dy * back + ay * side + lift, z - dz * back + az * side, 0.62 * (1.0 - 0.6 * phase), dx, dy,
                    dz, 1.5, 1.0, 0.6 - 0.35 * phase, 0.95, false, live * (1.0 - phase * phase), age + k * 3.0, seed * 7 + k);
            }
        } finally {
            FireMesh.palette(FireMesh.BAND);
        }
    }

    /**
     * Cross Cut's two blades meeting at ({@code x}, ...) as they fly along ({@code dx}, ...) (unit): the great X they cut into the air there, {@code tilt}
     * degrees either side of level, torn open in an explosion {@code radius} round.
     */
    public static void meet(FireMesh.Sink sink, double x, double y, double z, double dx, double dy, double dz, double tilt, double radius, double age,
                            int[] lit, int seed) {
        if (age < 0.0 || age >= MEET_LIFE) {
            return;
        }
        double u = age / MEET_LIFE;
        double t = Math.toRadians(tilt);
        claws(sink, x - dx * 0.3, y - dy * 0.3, z - dz * 0.3, dx, dy, dz, t, 1, 1.35 * radius, 0.0, 0.3 * radius, age, 17.0, lit, seed);
        claws(sink, x - dx * 0.35, y - dy * 0.35, z - dz * 0.35, dx, dy, dz, Math.PI - t, 1, 1.35 * radius, 0.0, 0.3 * radius, age, 17.0, lit, seed + 1);
        boom(sink, x, y, z, radius, age, MEET_LIFE, lit, lit == VIOLET, seed + 2);
        double go = ease(age / 9.0);
        front(sink, x + dx * radius * go, y + dy * radius * go, z + dz * radius * go, dx, dy, dz, radius * (0.4 + 0.9 * go), lit[0], lit[2],
            1.3 * (1.0 - clamp(age / 11.0)), seed + 3);
        needles(sink, x, y, z, dx, dy, dz, 1.2, 14, 2.4 * radius, 0.6 * radius, 0.03 * radius, lit, u * 1.6, seed + 4);
    }

    /** A blade of air going through a body at ({@code x}, ...) along ({@code dx}, ...), its span along ({@code ax}, ...): one long cut. */
    public static void cut(FireMesh.Sink sink, double x, double y, double z, double dx, double dy, double dz, double ax, double ay, double az,
                           double age, int[] lit, int seed) {
        if (age < 0.0 || age >= CUT_LIFE) {
            return;
        }
        double ux = ay * dz - az * dy;
        double uy = az * dx - ax * dz;
        double uz = ax * dy - ay * dx;
        claw(sink, x, y, z, ax, ay, az, ux, uy, uz, dx, dy, dz, 1.9, 0.08, 0.34, age, CUT_LIFE, lit, seed);
        pop(sink, x, y, z, 0.45, lit[1], age);
        needles(sink, x, y, z, dx, dy, dz, 0.9, 10, 2.6, 0.8, 0.05, lit, age / CUT_LIFE, seed + 1);
    }

    /**
     * Rokuogan (Six King Gun) from both fists at ({@code x}, ...) along ({@code dx}, ...) (unit) through a cone {@code reach} long and
     * {@code half} degrees each side: the air explodes where the fists meet it, two domes of pressure are driven down the cone one behind the other
     * and everything between is torn along with them, needles thrown on past it.
     */
    public static void king(FireMesh.Sink sink, double x, double y, double z, double dx, double dy, double dz, double reach, double half, double age,
                            boolean dark, int seed) {
        if (age < 0.0 || age >= KING_LIFE) {
            return;
        }
        int[] lit = dark ? VIOLET : AMBER;
        int[] air = dark ? VIOLET : STEEL;
        double open = Math.toRadians(half);
        double tan = Math.tan(open);
        boom(sink, x + dx * 0.5, y + dy * 0.5, z + dz * 0.5, 1.7, age, 13.0, lit, dark, seed);
        for (int k = 0; k < 2; k++) {
            double t = age - 2.4 * k;
            if (t < 0.0) {
                break;
            }
            double front = reach * (0.12 + 0.88 * ease((t + 0.5) / 7.0)) * (1.0 - 0.12 * k);
            double round = 0.4 + front * tan;
            double fade = 1.0 - smooth((t - 3.0) / 9.0);
            dome(sink, x + dx * (front - round * 0.55), y + dy * (front - round * 0.55), z + dz * (front - round * 0.55), dx, dy, dz, round * 1.15, 1.25,
                k == 0 ? lit[1] : air[1], k == 0 ? lit[0] : air[2], (k == 0 ? 0.95 : 0.6) * fade, seed + 1 + k);
        }
        gust(sink, x + dx * 0.8, y + dy * 0.8, z + dz * 0.8, dx, dy, dz, open * 0.95, 14, reach, 0.72, dark, age, dark ? KING_LIFE : 14.0, seed + 4);
        needles(sink, x, y, z, dx, dy, dz, open * 1.2, 14, reach * 1.25, 1.7, 0.075, air, age / 12.0, seed + 15);
        needles(sink, x, y, z, dx, dy, dz, 1.35, 10, 2.4, 1.0, 0.07, lit, age / 6.0, seed + 16);
    }

    // ------------------------------------------------------------------------------------------------------ the awakened form

    /** Six Styles' blows' angles, the way each hand goes: up, across, across back, down, up again. */
    static final double[] SIX_WAY = {1.25, 0.3, 2.75, -1.2, 1.57};

    /**
     * One of Six Styles' blows at ({@code x}, ...) along ({@code dx}, ...) (unit), {@code step} 0 to 4: three violet claw marks torn the
     * way the hand went, needles off them; the fifth, the launcher, half as big again with a front of struck air and black fire.
     */
    public static void six(FireMesh.Sink sink, double x, double y, double z, double dx, double dy, double dz, int step, double age, int seed) {
        if (age < 0.0 || age >= SIX_LIFE) {
            return;
        }
        int k = Math.max(0, Math.min(4, step));
        boolean last = k == 4;
        double size = last ? 1.5 : 1.12;
        double u = age / SIX_LIFE;
        claws(sink, x - dx * 0.3, y - dy * 0.3, z - dz * 0.3, dx, dy, dz, SIX_WAY[k], 3, 1.35 * size, 0.46 * size, 0.34 * size, age, SIX_LIFE, VIOLET, seed);
        pop(sink, x, y, z, 0.4 * size, VIOLET[1], age);
        needles(sink, x, y, z, dx, dy, dz, 1.2, last ? 18 : 10, 2.8 * size, 0.9 * size, 0.055 * size, VIOLET, u * 1.2, seed + 4);
        if (last) {
            // the launcher drives the air up with it
            double up = 0.3 + 1.7 * ease(age / 8.0);
            front(sink, x + dx * 0.4 * up, y + 0.9 * up, z + dz * 0.4 * up, dx * 0.4, 0.917, dz * 0.4, 0.5 + 1.7 * ease(age / 8.0), VIOLET[0], VIOLET[2],
                1.3 * (1.0 - u), seed + 5);
            gust(sink, x, y - 0.2, z, dx * 0.4, 0.917, dz * 0.4, 0.6, 9, 3.2, 0.42, true, age, SIX_LIFE, seed + 6);
        } else {
            gust(sink, x, y, z, dx, dy, dz, 0.9, 4, 1.7, 0.26, true, age, 10.0, seed + 6);
        }
    }

    /**
     * One of Finger Pistol Barrage's jabs at ({@code x}, ...) along ({@code dx}, ...) (unit): the finger's needle clean through, two more
     * beside it, a lick of black fire out behind the first.
     */
    public static void jab(FireMesh.Sink sink, double x, double y, double z, double dx, double dy, double dz, double age, int seed) {
        if (age < 0.0 || age >= PIERCE_LIFE) {
            return;
        }
        double[] b = new double[6];
        FireMesh.basis(dx, dy, dz, b);
        double u = age / PIERCE_LIFE;
        double fade = 1.0 - u * u;
        for (int k = 0; k < 3; k++) {
            double a = Math.PI * 2.0 * (r(seed, k) + k / 3.0);
            double off = 0.25 + 0.5 * r(seed, k + 5);
            double ox = (b[0] * Math.cos(a) + b[3] * Math.sin(a)) * off;
            double oy = (b[1] * Math.cos(a) + b[4] * Math.sin(a)) * off;
            double oz = (b[2] * Math.cos(a) + b[5] * Math.sin(a)) * off;
            double t = age - 0.6 * k;
            if (k == 0) {
                double go = ease((age + 0.5) / 2.5);
                double head = -0.7 + 3.4 * go;
                double tail = -1.5 + 4.6 * clamp((age - 2.0) / 6.0);
                if (head > tail) {
                    DemiseArt.line(sink, x + ox + dx * tail, y + oy + dy * tail, z + oz + dz * tail, x + ox + dx * head, y + oy + dy * head,
                        z + oz + dz * head, 0, 1, 0, 0.0, 0.42, VIOLET[0], VIOLET[2], fade);
                }
                pop(sink, x + ox, y + oy, z + oz, 0.26, VIOLET[1], age);
                gust(sink, x + ox, y + oy, z + oz, dx, dy, dz, 0.5, 3, 1.7, 0.2, true, age, PIERCE_LIFE, seed);
                needles(sink, x + ox, y + oy, z + oz, dx, dy, dz, 0.9, 5, 2.2, 0.6, 0.045, VIOLET, u, seed + 2);
            } else if (t >= 0.0) {
                double head = -0.6 + 3.2 * ease((t + 0.4) / 3.0);
                double tail = head - 1.7 * fade;
                DemiseArt.line(sink, x + ox + dx * tail, y + oy + dy * tail, z + oz + dz * tail, x + ox + dx * head, y + oy + dy * head,
                    z + oz + dz * head, 0, 1, 0, 0.0, 0.26, k == 1 ? VIOLET[1] : VIOLET[2], VIOLET[3], fade);
            }
        }
    }

    /**
     * Finger Pistol Barrage's last thrust at ({@code x}, ...) along ({@code dx}, ...) (unit): a lance of white-hot violet driven clean
     * through and far out behind, black fire bursting where it went in and torn along with it, a front of struck air ahead of it.
     */
    public static void lance(FireMesh.Sink sink, double x, double y, double z, double dx, double dy, double dz, double age, int seed) {
        if (age < 0.0 || age >= LANCE_LIFE) {
            return;
        }
        double u = age / LANCE_LIFE;
        double fade = 1.0 - u * u;
        double head = -1.0 + 8.0 * ease((age + 0.6) / 4.0);
        double tail = -1.6 + 7.0 * clamp((age - 4.0) / 11.0);
        if (head > tail + 0.1) {
            DemiseArt.line(sink, x + dx * tail, y + dy * tail, z + dz * tail, x + dx * head, y + dy * head, z + dz * head, 0, 1, 0, 0.0, 1.3 * fade,
                VIOLET[0], VIOLET[2], fade);
        }
        pop(sink, x, y, z, 0.9, VIOLET[1], age * 0.8);
        boom(sink, x, y, z, 1.5, age, LANCE_LIFE, VIOLET, true, seed);
        double go = ease(age / 9.0);
        front(sink, x + dx * (0.4 + 3.4 * go), y + dy * (0.4 + 3.4 * go), z + dz * (0.4 + 3.4 * go), dx, dy, dz, 0.4 + 1.6 * go, VIOLET[0], VIOLET[2],
            1.4 * (1.0 - clamp(age / 11.0)), seed + 3);
        gust(sink, x + dx * 0.3, y + dy * 0.3, z + dz * 0.3, dx, dy, dz, 0.35, 10, 6.0, 0.55, true, age, LANCE_LIFE, seed + 6);
        needles(sink, x, y, z, dx, dy, dz, 0.8, 20, 5.5, 1.5, 0.075, VIOLET, u * 1.2, seed + 9);
    }

    /** A thrown body meeting a wall or the ground at ({@code x}, ...): the air burst all round it in black fire and dust. */
    public static void crash(FireMesh.Sink sink, double x, double y, double z, double age, int seed) {
        if (age < 0.0 || age >= CRASH_LIFE) {
            return;
        }
        boom(sink, x, y, z, 1.7, age, CRASH_LIFE, VIOLET, true, seed);
        gust(sink, x, y, z, 0, 1, 0, Math.PI, 7, 2.2, 0.5, false, age, CRASH_LIFE, seed + 3);
    }

    /**
     * Sonic Kick's leg swung at the foot ({@code x}, ...) facing ({@code dx}, ...) (unit): a great violet blade swept right round the body,
     * a white one inside it, black fire thrown off its edge.
     */
    public static void kick(FireMesh.Sink sink, double x, double y, double z, double dx, double dy, double dz, double age, int seed) {
        if (age < 0.0 || age >= KICK_LIFE) {
            return;
        }
        double l = Math.max(1.0E-6, Math.sqrt(dx * dx + dz * dz));
        double fx = dx / l;
        double fz = dz / l;
        double u = age / KICK_LIFE;
        double fade = 1.0 - u * u;
        double cx = x - fx * 1.2;
        double cz = z - fz * 1.2;
        double tilt = 0.28;
        double ax = -fz * Math.sin(tilt);
        double ay = Math.cos(tilt);
        double az = fx * Math.sin(tilt);
        double[] b = new double[6];
        FireMesh.basis(ax, ay, az, b);
        double front = Math.atan2(b[3] * fx + b[5] * fz, b[0] * fx + b[2] * fz);
        double head = -3.6 + 5.0 * ease((age + 0.4) / 4.0);
        double tail = Math.max(-3.6, head - 4.4 + 3.6 * clamp((age - 2.0) / 8.0));
        double out = 2.7 + 0.35 * u;
        swing(sink, cx, y, cz, ax, ay, az, out, front + tail, head - tail, 1.05 * fade, 0.2 * fade, 1.5, VIOLET, fade, age, seed);
        swing(sink, cx, y + 0.05, cz, ax, ay, az, out * 0.7, front + tail + 0.2, (head - tail) * 0.85, 0.3 * fade, 0.06, 1.3, VIOLET, 0.9 * fade, age, seed + 1);
        int n = 8;
        for (int i = 0; i < n; i++) {
            double a = front + tail + (head - tail) * (0.35 + 0.6 * i / n);
            FIRES[i * 3] = cx + (b[0] * Math.cos(a) + b[3] * Math.sin(a)) * (out - 0.2);
            FIRES[i * 3 + 1] = y - 0.1 + (b[1] * Math.cos(a) + b[4] * Math.sin(a)) * (out - 0.2);
            FIRES[i * 3 + 2] = cz + (b[2] * Math.cos(a) + b[5] * Math.sin(a)) * (out - 0.2);
        }
        LegFire.flames(sink, FIRES, n, 0.17, fade, age, LegFire.BLACK, 0.35, VIOLET[2], seed * 3);
        front(sink, x + dx * (0.4 + ease(u)), y + dy * (0.4 + ease(u)), z + dz * (0.4 + ease(u)), dx, dy, dz, 0.5 + 1.7 * ease(u * 1.3), VIOLET[0],
            VIOLET[2], 1.2 * (1.0 - u), seed + 3);
    }

    /**
     * Sonic Kick's bolt bursting at ({@code x}, ...), {@code radius} its reach: a white flash, black fire exploding out of it all the way to its
     * edge, the blade's own cut torn across it, black fire left burning in the air a moment.
     */
    public static void blast(FireMesh.Sink sink, double x, double y, double z, double radius, double age, int seed) {
        if (age < 0.0 || age >= BLAST_LIFE) {
            return;
        }
        boom(sink, x, y, z, radius * 0.95, age, BLAST_LIFE, VIOLET, true, seed);
        gust(sink, x, y, z, 0, 1, 0, Math.PI, 7, radius * 1.15, 0.15 * radius, true, age, 17.0, seed + 5);
        needles(sink, x, y, z, 0, 1, 0, Math.PI, 14, 1.9 * radius, 0.45 * radius, 0.022 * radius, VIOLET, age / 15.0, seed + 40);
    }

    /**
     * Infinity Drive's dash in from A to B: blades of violet speed drawn along the way it went, thinning after it, black fire bursting
     * where it set off and torn on ahead of it where it arrived.
     */
    public static void dash(FireMesh.Sink sink, double ax, double ay, double az, double bx, double by, double bz, double age, int seed) {
        if (age < 0.0 || age >= DASH_LIFE) {
            return;
        }
        double u = age / DASH_LIFE;
        double fade = 1.0 - u * u;
        double dx = bx - ax;
        double dy = by - ay;
        double dz = bz - az;
        double len = Math.max(1.0E-3, Math.sqrt(dx * dx + dy * dy + dz * dz));
        double[] b = new double[6];
        FireMesh.basis(dx / len, dy / len, dz / len, b);
        int n = many(9);
        for (int i = 0; i < n; i++) {
            double a = Math.PI * 2.0 * (i + r(seed, i)) / n;
            double off = 0.25 + 0.75 * r(seed, i + 10);
            double ox = (b[0] * Math.cos(a) + b[3] * Math.sin(a)) * off;
            double oy = (b[1] * Math.cos(a) + b[4] * Math.sin(a)) * off * 1.3;
            double oz = (b[2] * Math.cos(a) + b[5] * Math.sin(a)) * off;
            double from = 0.08 * r(seed, i + 20) + 0.75 * u * u;
            double to = Math.min(1.0, from + 0.45 + 0.5 * r(seed, i + 30));
            DemiseArt.line(sink, ax + dx * from + ox, ay + dy * from + oy, az + dz * from + oz, ax + dx * to + ox * 0.7, ay + dy * to + oy * 0.7,
                az + dz * to + oz * 0.7, 0, 1, 0, 0.0, 0.16 + 0.22 * r(seed, i + 40), i % 3 == 0 ? VIOLET[0] : VIOLET[2], i % 3 == 0 ? VIOLET[2] : VIOLET[3],
                0.95 * fade);
        }
        double ux = dx / len;
        double uy = dy / len;
        double uz = dz / len;
        front(sink, ax, ay, az, -ux, -uy, -uz, 0.5 + 1.4 * ease(u * 1.3), VIOLET[0], VIOLET[2], 1.2 * (1.0 - u), seed + 50);
        gust(sink, ax, ay - 0.2, az, -ux, -uy, -uz, 1.3, 9, 1.9, 0.55, true, age, DASH_LIFE, seed + 52);
        gust(sink, bx, by, bz, ux, uy, uz, 0.9, 6, 1.8, 0.4, true, age - 1.0, DASH_LIFE - 1.0, seed + 53);
    }

    /**
     * One of Infinity Drive's blows at ({@code x}, ...) along ({@code dx}, ...) (unit), {@code size} its strength: two violet claw marks
     * crossed, black fire torn out behind them and needles; the blows from every side ({@code size} over 1.5) drive a front of air on.
     */
    public static void cross(FireMesh.Sink sink, double x, double y, double z, double dx, double dy, double dz, double size, double age, int seed) {
        if (age < 0.0 || age >= REND_LIFE) {
            return;
        }
        double u = age / REND_LIFE;
        double turn = (r(seed, 1) - 0.5) * 1.3;
        claws(sink, x - dx * 0.35, y - dy * 0.35, z - dz * 0.35, dx, dy, dz, 0.8 + turn, 1, 1.15 * size, 0.0, 0.32 * size, age, REND_LIFE, VIOLET, seed);
        claws(sink, x - dx * 0.4, y - dy * 0.4, z - dz * 0.4, dx, dy, dz, 2.35 + turn, 1, 1.15 * size, 0.0, 0.32 * size, age - 0.9, REND_LIFE - 0.9, VIOLET,
            seed + 1);
        pop(sink, x, y, z, 0.38 * size, VIOLET[1], age);
        gust(sink, x, y, z, dx, dy, dz, 0.8, size > 1.5 ? 6 : 3, 1.7 * size, 0.24 * size, true, age, 10.0, seed + 2);
        needles(sink, x, y, z, dx, dy, dz, 1.3, 8, 2.4 * size, 0.7 * size, 0.05 * size, VIOLET, u * 1.3, seed + 3);
        if (size > 1.5) {
            double out = 0.3 + 1.2 * ease(u * 1.4);
            front(sink, x + dx * out, y + dy * out, z + dz * out, dx, dy, dz, 0.5 + 1.2 * ease(u * 1.4), VIOLET[0], VIOLET[2], 1.2 * (1.0 - u), seed + 4);
        }
    }

    /** {@link #doom} with level ground {@code under} below it (not a number: none, struck in the air). */
    public static void doom(FireMesh.Sink sink, double x, double y, double z, double dx, double dz, double age, int seed) {
        doom(sink, x, y, z, dx, dz, age, seed, y - 1.2, null, null);
    }

    /**
     * Infinity Drive's slam at ({@code x}, ...) along ({@code dx}, ...) (flat, unit): three giant claw marks torn down through the one
     * caught in an explosion of black fire, a front of struck air driven out, and, with ground {@code under} it (its height; not a number:
     * none), the ground broken open below ({@code heights}, {@code ground} as gura/QuakeArt.blow's).
     */
    public static void doom(FireMesh.Sink sink, double x, double y, double z, double dx, double dz, double age, int seed, double under,
                            double[] heights, int[] ground) {
        if (age < 0.0 || age >= DOOM_LIFE) {
            return;
        }
        if (!Double.isNaN(under)) {
            QuakeArt.blow(sink, x, under, z, DOOM_RADIUS, 0.8, age, seed, heights, ground);
        }
        claws(sink, x - dx * 0.6, y + 0.5, z - dz * 0.6, dx, 0.0, dz, -1.25, 3, 3.1, 1.05, 0.8, age, 19.0, VIOLET, seed);
        boom(sink, x, y, z, 3.1, age, 26.0, VIOLET, true, seed + 3);
        double burst = age / 12.0;
        if (burst < 1.0) {
            front(sink, x, y - 0.6 + 1.2 * ease(burst), z, 0, 1, 0, 1.0 + 4.2 * ease(burst), VIOLET[0], VIOLET[2], 1.3 * (1.0 - burst), seed + 5);
        }
        gust(sink, x, y - 0.4, z, 0, 1, 0, 1.5, 6, 4.4, 0.7, true, age, 20.0, seed + 7);
        needles(sink, x, y, z, 0, 1, 0, 1.7, 24, 5.0, 1.3, 0.08, VIOLET, age / 20.0, seed + 9);
    }

    /** How far round the ground breaks under Infinity Drive's slam. */
    public static final double DOOM_RADIUS = 3.6;
}
