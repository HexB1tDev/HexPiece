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

import com.hexhaki.piece.dragon.FireMesh;

/**
 * The Neko Neko no Mi's effects in both forms, all but Heaven's Demise's (lucci/DemiseArt): solid blades of light and torn air, drawn as
 * FireMesh's quads round the camera at the origin, ages in ticks, pure (the tests count what each draws). Every one is made of the same
 * few shapes: the lens (a blade with a white cutting edge, a ridge above and below it and a ragged afterglow streaming off its back),
 * bent into a claw mark, a crescent in flight or a swing round the body; the torn ring of shock; the dome of pressure driven ahead of a
 * blow; the coil wound round a thrust; needles flung out of a hit. The human's and the hybrid's are white steel and a leopard's amber,
 * the awakened form's white-hot violet running into black, with its black fire. Everything lives in the air where it happens.
 */
public final class FangArt {
    /** Light from the cutting edge to the last of the afterglow: torn air, the same coated in Armament, the leopard's amber, the awakened violet. */
    public static final int[] STEEL = {0xFFFFFF, 0xEEF7FF, 0x9CC6EA, 0x4D79A6};
    public static final int[] COATED = {0xFFFFFF, 0xDCC9F4, 0x5F3D84, 0x170B24};
    public static final int[] AMBER = {0xFFFFFF, 0xFFF1C2, 0xFFAE2B, 0xB4500A};
    public static final int[] VIOLET = {0xFFFFFF, 0xE7DBFF, 0x8A4BFF, 0x250A5C};
    /** The black fire: a violet edge on black. */
    static final int[] INK = {0xA777FF, 0x3A1670, 0x0B0514, 0x05020A};

    public static final double PIERCE_LIFE = 9.0;
    public static final double REND_LIFE = 13.0;
    public static final double FLURRY_LIFE = 7.0;
    public static final double SWEEP_LIFE = 9.0;
    public static final double WARD_LIFE = 9.0;
    public static final double RING_LIFE = 8.0;
    public static final double BURST_LIFE = 10.0;
    public static final double LAUNCH_LIFE = 8.0;
    public static final double SLIP_LIFE = 10.0;
    public static final double QUAKE_LIFE = 22.0;
    public static final double CUT_LIFE = 9.0;
    public static final double KING_LIFE = 16.0;
    public static final double SIX_LIFE = 14.0;
    public static final double LANCE_LIFE = 16.0;
    public static final double CRASH_LIFE = 14.0;
    public static final double KICK_LIFE = 11.0;
    public static final double BLAST_LIFE = 24.0;
    public static final double DASH_LIFE = 13.0;
    public static final double DOOM_LIFE = 30.0;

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

    static double clamp(double v) {
        return v < 0.0 ? 0.0 : v > 1.0 ? 1.0 : v;
    }

    static double ease(double u) {
        double t = clamp(u);
        return 1.0 - (1.0 - t) * (1.0 - t) * (1.0 - t);
    }

    static int many(double n) {
        return Math.max(1, (int) Math.round(n * FireMesh.quality));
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
    static void crescent(FireMesh.Sink sink, double x, double y, double z, double dx, double dy, double dz, double ax, double ay, double az,
                         double width, double deep, double thick, double tail, int[] lit, double alpha, double time, int seed) {
        double ux = ay * dz - az * dy;
        double uy = az * dx - ax * dz;
        double uz = ax * dy - ay * dx;
        double span = Math.toRadians(74.0);
        double radius = width * 0.5 / Math.sin(span);
        int n = steps(34);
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

    /**
     * A ring of shock torn through the air round ({@code ux}, ...) (unit): its crest bright and sharp at {@code radius}, clear inside,
     * ragged teeth of air thrown off its outside and swept {@code lift} along the axis.
     */
    public static void shock(FireMesh.Sink sink, double x, double y, double z, double ux, double uy, double uz, double radius, double width,
                             double lift, int crest, int body, double alpha, int seed) {
        if (alpha < 0.004 || radius < 0.02) {
            return;
        }
        FireMesh.basis(ux, uy, uz, B);
        int n = steps(Math.min(MOST, 22 + radius * 5.0));
        for (int i = 0; i <= n; i++) {
            int k = i % n;
            double a = i * Math.PI * 2.0 / n;
            double wave = 1.0 + 0.035 * Math.sin(a * 5.0 + r(seed, 1) * 6.28) + 0.03 * (r(seed, k + 10) - 0.5);
            double ox = B[0] * Math.cos(a) + B[3] * Math.sin(a);
            double oy = B[1] * Math.cos(a) + B[4] * Math.sin(a);
            double oz = B[2] * Math.cos(a) + B[5] * Math.sin(a);
            step(i, x + ox * radius * wave, y + oy * radius * wave, z + oz * radius * wave, ox, oy, oz, ux, uy, uz, 1.0);
            double tooth = (k % 2 == 0 ? 0.35 : 1.0) * (0.6 + 0.8 * r(seed, k + 60));
            row(0, i, -Math.min(radius * 0.9, width * 1.5), -lift * 0.4);
            row(1, i, -width * 0.22, 0.0);
            row(2, i, 0.0, width * 0.16);
            row(3, i, width * 0.2, 0.0);
            row(4, i, width * 1.1 * tooth, lift * tooth);
        }
        for (int i = 0; i < n; i++) {
            band(sink, 0, 1, i, body, 0.0, 0.0, body, alpha * 0.55, alpha * 0.55);
            band(sink, 1, 2, i, body, alpha * 0.8, alpha * 0.8, crest, alpha, alpha);
            band(sink, 2, 3, i, crest, alpha, alpha, body, alpha * 0.85, alpha * 0.85);
            band(sink, 3, 4, i, body, alpha * 0.7, alpha * 0.7, body, 0.0, 0.0);
        }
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
     * A ribbon wound round the way from ({@code x}, ...) along ({@code dx}, ...) (unit), {@code length} of it, {@code turns} times round
     * from {@code phase}, {@code from} out at its start and {@code to} at its end: {@code width} wide, pointed at both ends.
     */
    static void coil(FireMesh.Sink sink, double x, double y, double z, double dx, double dy, double dz, double length, double from, double to,
                     double turns, double phase, double width, int[] lit, double alpha, double time, int seed) {
        if (alpha < 0.004 || length < 0.05) {
            return;
        }
        FireMesh.basis(dx, dy, dz, B);
        int n = steps(Math.min(MOST, 12 + turns * 16.0));
        for (int i = 0; i <= n; i++) {
            double s = i / (double) n;
            double a = phase + turns * Math.PI * 2.0 * s;
            double out = from + (to - from) * s;
            double ox = B[0] * Math.cos(a) + B[3] * Math.sin(a);
            double oy = B[1] * Math.cos(a) + B[4] * Math.sin(a);
            double oz = B[2] * Math.cos(a) + B[5] * Math.sin(a);
            step(i, x + dx * length * s + ox * out, y + dy * length * s + oy * out, z + dz * length * s + oz * out, dx, dy, dz, ox, oy, oz,
                Math.sin(Math.PI * s));
        }
        lens(sink, n, width, width * 0.12, 0.9, lit, alpha, time, seed);
    }

    /**
     * Needles flung out of ({@code x}, ...): {@code count} of them, within {@code open} radians of ({@code dx}, ...) (unit; a half turn or
     * more: all round), out to {@code reach}, {@code length} long at first, thinning as {@code u} (0 to 1) runs out.
     */
    static void needles(FireMesh.Sink sink, double x, double y, double z, double dx, double dy, double dz, double open, int count, double reach,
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

    /**
     * A tongue of black fire standing on ({@code x}, ...), leaning along ({@code lx}, {@code lz}) and swaying as {@code time} runs:
     * {@code tall} high, a violet edge on black, pointed.
     */
    static void tongue(FireMesh.Sink sink, double x, double y, double z, double lx, double lz, double tall, double wide, double power, double time,
                       int seed) {
        if (power < 0.02) {
            return;
        }
        double side = r(seed, 1) < 0.5 ? -1.0 : 1.0;
        double way = Math.atan2(lz, lx) + side * (0.9 + 0.5 * r(seed, 2));
        double ex = Math.cos(way);
        double ez = Math.sin(way);
        double high = tall * (0.8 + 0.2 * Math.sin(time * 1.9 + seed)) * (0.35 + 0.65 * power);
        int n = 9;
        for (int i = 0; i <= n; i++) {
            double t = i / (double) n;
            double sway = 0.16 * tall * Math.sin(time * 0.9 - t * 4.2 + seed * 1.7) * t;
            double lean = 0.45 * tall * t * t;
            step(i, x + lx * lean + ex * sway, y + high * t, z + lz * lean + ez * sway, ex, 0.25, ez, -ez, 0.0, ex,
                Math.pow(1.0 - t, 0.8) * Math.min(1.0, 0.35 + t * 3.0));
        }
        lens(sink, n, wide, wide * 0.32, 0.5, INK, Math.min(1.0, power * 1.6), time, seed);
    }

    /** Black fire standing in {@code count} tongues round ({@code x}, ...), {@code out} from it (level), {@code size} its breadth. */
    static void blackFire(FireMesh.Sink sink, double x, double y, double z, double out, int count, double size, double power, double time, int seed) {
        for (int i = 0; i < count; i++) {
            double a = Math.PI * 2.0 * (i + 0.8 * r(seed, i)) / count;
            double at = out * (0.75 + 0.5 * r(seed, i + 20));
            tongue(sink, x + Math.cos(a) * at, y - size * 0.6, z + Math.sin(a) * at, Math.cos(a), Math.sin(a), size * (3.2 + 2.6 * r(seed, i + 40)),
                size * (0.85 + 0.4 * r(seed, i + 60)), power, time + i * 1.3, seed * 7 + i);
        }
    }

    /** The pop of light a blow lands with: gone in three ticks. */
    static void pop(FireMesh.Sink sink, double x, double y, double z, double size, int rgb, double age) {
        if (age >= 0.0 && age < 3.0) {
            double f = 1.0 - age / 3.0;
            FireMesh.shell(sink, x, y, z, size * (0.6 + 0.4 * ease(age / 2.0)), FireMesh.mix(rgb, 0xFFFFFF, 0.6 * f), 0.75 * f, 0.1 * f);
        }
    }

    // ------------------------------------------------------------------------------------------------------ the blows

    /**
     * A finger pistol, a punch or a kick going through a body at ({@code x}, ...) along ({@code dx}, ...) (unit), {@code size} its
     * strength: a needle of light clean through it, a ring of shock where it went in and a wider one where it came out, needles after it.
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
        shock(sink, x, y, z, dx, dy, dz, (0.18 + 0.55 * ease(age / 5.0)) * size, 0.16 * size, -0.12 * size, lit[0], lit[2], 0.95 * fade * fade, seed);
        double out = 0.9 * size;
        if (age > 0.6) {
            shock(sink, x + dx * out, y + dy * out, z + dz * out, dx, dy, dz, (0.15 + 0.95 * ease((age - 0.6) / 6.0)) * size, 0.2 * size, 0.3 * size,
                lit[1], lit[2], 0.75 * fade * fade, seed + 1);
        }
        needles(sink, x, y, z, dx, dy, dz, 1.0, 9, 2.4 * size, 0.75 * size, 0.05 * size, lit, u, seed + 2);
    }

    /**
     * A heavy blow torn through a body at ({@code x}, ...) along ({@code dx}, ...) (unit): three claw marks at {@code angle}, a ring of
     * shock behind them and needles flung on.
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
        shock(sink, x + dx * 0.3, y + dy * 0.3, z + dz * 0.3, dx, dy, dz, (0.4 + 1.5 * ease(age / 7.0)) * size, 0.3 * size, 0.45 * size, lit[0], lit[2],
            0.8 * fade, seed);
        claws(sink, fx, fy, fz, dx, dy, dz, angle, 3, 1.15 * size, 0.42 * size, 0.3 * size, age, REND_LIFE, lit, seed + 3);
        needles(sink, x, y, z, dx, dy, dz, 1.25, 14, 3.2 * size, 0.9 * size, 0.06 * size, lit, u * 1.2, seed + 5);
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
            shock(sink, hx - dx * 0.8 * size, hy - dy * 0.8 * size, hz - dz * 0.8 * size, dx, dy, dz, (0.3 + 0.6 * u) * size, 0.14 * size, -0.3 * size,
                lit[0], lit[2], 0.7 * fade, seed + k + 20);
        }
    }

    /**
     * A kick swung round the body at ({@code x}, ...) facing ({@code dx}, ...) (flat, unit): one long blade of air swept across the front
     * of it, tipped {@code tilt} radians, a thinner one inside it; {@code hand} its way round (1 or -1).
     */
    public static void sweep(FireMesh.Sink sink, double x, double y, double z, double dx, double dz, double radius, double tilt, int hand, double age,
                             int[] lit, int seed) {
        if (age < 0.0 || age >= SWEEP_LIFE) {
            return;
        }
        double u = age / SWEEP_LIFE;
        double fade = 1.0 - u * u;
        // the swing's axis: up, tipped over to the side
        double ax = -dz * Math.sin(tilt);
        double ay = Math.cos(tilt);
        double az = dx * Math.sin(tilt);
        double[] b = new double[6];
        FireMesh.basis(ax, ay, az, b);
        double front = Math.atan2(b[3] * dx + b[5] * dz, b[0] * dx + b[2] * dz);
        double head = -2.0 + 4.3 * ease((age + 0.4) / 4.0);
        double tail = Math.max(-2.0, head - 3.0 + 2.4 * clamp((age - 2.0) / 6.0));
        double out = radius * (0.92 + 0.12 * u);
        swing(sink, x, y, z, ax, ay, az, out, front + hand * tail, hand * (head - tail), 0.62 * fade, 0.13 * fade, 1.7, lit, fade, age, seed);
        swing(sink, x, y - 0.12, z, ax, ay, az, out * 0.72, front + hand * (tail + 0.25), hand * (head - tail) * 0.8, 0.26 * fade, 0.05, 1.2, lit,
            0.85 * fade, age, seed + 1);
    }

    /** A blow stopped on Iron Guard at ({@code x}, ...) from the way of ({@code dx}, ...) (unit, out of the guard): a dome of iron air, its shock. */
    public static void ward(FireMesh.Sink sink, double x, double y, double z, double dx, double dy, double dz, double age, int[] lit, int seed) {
        if (age < 0.0 || age >= WARD_LIFE) {
            return;
        }
        double u = age / WARD_LIFE;
        double fade = 1.0 - u * u;
        dome(sink, x - dx * 0.9, y - dy * 0.9, z - dz * 0.9, dx, dy, dz, 1.5 + 0.35 * ease(u), 1.0, lit[1], lit[2], fade, seed);
        shock(sink, x, y, z, dx, dy, dz, 0.3 + 1.5 * ease(age / 6.0), 0.24, -0.3, lit[0], lit[2], 0.9 * fade, seed + 1);
        needles(sink, x, y, z, dx, dy, dz, 1.4, 12, 1.9, 0.6, 0.05, lit, u, seed + 2);
        pop(sink, x, y, z, 0.45, lit[1], age);
    }

    /** A ring of air alone, {@code size} its strength (a slip made ready, a blade spent). */
    public static void ring(FireMesh.Sink sink, double x, double y, double z, double dx, double dy, double dz, double size, double age, int[] lit,
                            int seed) {
        if (age < 0.0 || age >= RING_LIFE) {
            return;
        }
        double u = age / RING_LIFE;
        shock(sink, x, y, z, dx, dy, dz, (0.35 + 1.5 * ease(u)) * size, 0.26 * size, 0.2 * size, lit[0], lit[2], 0.85 * (1.0 - u), seed);
        shock(sink, x, y, z, dx, dy, dz, (0.2 + 0.95 * ease(u)) * size, 0.16 * size, 0.3 * size, lit[1], lit[2], 0.6 * (1.0 - u), seed + 1);
    }

    /**
     * A burst of speed from ({@code x}, ...) (the feet) along ({@code dx}, {@code dz}) (flat, unit): the air left behind in two torn rings,
     * needles of it racing back and a wedge of air thrown up either side.
     */
    public static void burst(FireMesh.Sink sink, double x, double y, double z, double dx, double dz, double age, int[] lit, int seed) {
        if (age < 0.0 || age >= BURST_LIFE) {
            return;
        }
        double u = age / BURST_LIFE;
        double fade = 1.0 - u;
        for (int k = 0; k < 2; k++) {
            double t = clamp((age - k * 1.4) / (BURST_LIFE - 1.4));
            double back = 0.2 + 0.7 * k + 0.5 * t;
            shock(sink, x - dx * back, y + 1.0, z - dz * back, -dx, 0.0, -dz, (0.35 + (1.15 - 0.3 * k) * ease(t * 1.3)), 0.26, 0.5, lit[0], lit[2],
                0.85 * (1.0 - t) * (age >= k * 1.4 ? 1.0 : 0.0), seed + k);
        }
        needles(sink, x, y + 0.9, z, -dx, 0.12, -dz, 0.55, 12, 3.0, 1.5, 0.05, lit, u, seed + 4);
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
        shock(sink, x, y, z, dx, dy, dz, (0.3 + 1.7 * ease(u)) * size, 0.34 * size, 0.6 * size, lit[0], lit[2], 0.9 * fade, seed);
        shock(sink, x + dx, y + dy, z + dz, dx, dy, dz, (0.2 + 1.1 * ease(u)) * size, 0.22 * size, 0.6 * size, lit[1], lit[2], 0.7 * fade, seed + 1);
        needles(sink, x, y, z, dx, dy, dz, 0.7, 12, 3.6 * size, 1.2 * size, 0.06 * size, lit, u, seed + 2);
    }

    /**
     * What a slip leaves where the body stood ({@code x}, ...: its feet; {@code height} the body's), gone toward ({@code sx}, {@code sz})
     * (flat, unit): thin blades of air bent round where it was, one at the shoulders, the hips and the knees, and a ring at its middle.
     */
    public static void slip(FireMesh.Sink sink, double x, double y, double z, double height, double sx, double sz, double age, int[] lit, int seed) {
        if (age < 0.0 || age >= SLIP_LIFE) {
            return;
        }
        double u = age / SLIP_LIFE;
        double fade = (1.0 - u) * (1.0 - u);
        double[] b = new double[6];
        FireMesh.basis(0, 1, 0, b);
        double to = Math.atan2(b[3] * sx + b[5] * sz, b[0] * sx + b[2] * sz);
        for (int k = 0; k < 3; k++) {
            double h = height * (0.25 + 0.27 * k);
            int hand = k % 2 == 0 ? 1 : -1;
            double sweep = 2.7 * ease((age + 0.5 - k * 0.4) / 3.0);
            swing(sink, x, y + h, z, 0.0, 1.0, 0.0, 0.62 + 0.45 * u + 0.08 * k, to - hand * 1.9 + hand * 0.8 * u, hand * sweep, 0.2 * fade, 0.03, 1.8, lit,
                fade, age, seed + k);
        }
        shock(sink, x, y + height * 0.5, z, sx, 0.0, sz, 0.3 + 0.9 * ease(u), 0.2, 0.4, lit[1], lit[2], 0.6 * fade, seed + 5);
    }

    /**
     * A foot (or a body) slammed into the ground at ({@code x}, ...), {@code radius} the blow's reach, the ground {@code rgb}: slabs of it
     * heaved up all round and falling back, two rings of shock thrown out, a dome of air and grit blown up.
     */
    public static void quake(FireMesh.Sink sink, double x, double y, double z, double radius, int rgb, double age, int[] lit, int seed) {
        if (age < 0.0 || age >= QUAKE_LIFE) {
            return;
        }
        double u = age / QUAKE_LIFE;
        double fade = clamp((1.0 - u) * 2.2);
        pop(sink, x, y + 0.2, z, 0.5 * radius, lit[1], age);
        double wave = age / 9.0;
        if (wave < 1.0) {
            dome(sink, x, y - 0.1, z, 0, 1, 0, radius * (0.35 + 0.75 * ease(wave)), 1.5, lit[1], lit[0], 0.8 * (1.0 - wave), seed);
            shock(sink, x, y + 0.14, z, 0, 1, 0, radius * (0.3 + 1.15 * ease(wave)), 0.16 * radius, 0.22 * radius, lit[0], lit[2], 1.0 - wave, seed + 1);
        }
        double late = (age - 1.5) / 10.0;
        if (late > 0.0 && late < 1.0) {
            shock(sink, x, y + 0.2, z, 0, 1, 0, radius * (0.2 + 0.8 * ease(late)), 0.12 * radius, 0.3 * radius, lit[1], lit[2], 0.75 * (1.0 - late), seed + 2);
        }
        int n = many(7 + 4 * radius);
        for (int i = 0; i < n; i++) {
            double a = Math.PI * 2.0 * (i + 0.7 * r(seed, i)) / n;
            double far = radius * (0.35 + 0.6 * r(seed, i + 30));
            double out = far + radius * 0.35 * u * r(seed, i + 40);
            double up = (0.32 + 0.45 * r(seed, i + 50)) * radius * 0.75;
            double t = clamp(age / (9.0 + 7.0 * r(seed, i + 60)));
            double h = up * 4.0 * t * (1.0 - t);
            double size = (0.1 + 0.14 * r(seed, i + 70)) * radius * 0.75;
            if (t >= 1.0) {
                size *= fade;
            }
            FireMesh.shard(sink, x + Math.cos(a) * out, y + 0.05 + h, z + Math.sin(a) * out, size, t * (2.0 + 3.0 * r(seed, i + 80)), seed * 5 + i,
                FireMesh.mix(rgb, i % 3 == 0 ? 0xFFFFFF : 0x000000, 0.14), fade);
        }
        int grit = many(16);
        int[] dust = {lit[0], FireMesh.mix(rgb, 0xFFFFFF, 0.55), FireMesh.mix(rgb, 0xFFFFFF, 0.25), rgb};
        for (int i = 0; i < grit; i++) {
            double t = age / 11.0;
            if (t >= 1.0) {
                break;
            }
            double a = Math.PI * 2.0 * (i + r(seed, i + 100)) / grit;
            double lean = 0.35 + 0.5 * r(seed, i + 110);
            double l = Math.sqrt(1.0 + lean * lean);
            double vx = Math.cos(a) * lean / l;
            double vy = 1.0 / l;
            double vz = Math.sin(a) * lean / l;
            double out = radius * (0.2 + 0.8 * ease(t)) * (0.6 + 0.4 * r(seed, i + 120));
            FireMesh.streak(sink, x + Math.cos(a) * radius * 0.35 + vx * out, y + vy * out, z + Math.sin(a) * radius * 0.35 + vz * out, vx, vy, vz,
                0.6 * radius * (1.0 - 0.6 * t), 0.018 * radius, dust[1 + i % 2], (1.0 - t * t) * 0.95);
        }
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

    /** Sonic Kick's bolt: the awakened blade of air, a white needle driven through its middle and rings of shock left hanging behind it. */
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
        for (int k = 0; k < 3; k++) {
            double back = 1.4 + 1.9 * k;
            if (back > run) {
                break;
            }
            double t = back / 7.0;
            shock(sink, x - dx * back, y - dy * back, z - dz * back, dx, dy, dz, 0.55 + 1.5 * t, 0.3, -0.5, VIOLET[0], VIOLET[2], 0.85 * (1.0 - t) * live,
                seed + 20 + k);
        }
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
     * {@code half} degrees each side: the air bursts where the fists meet it, a dome of pressure is driven down the cone with torn rings
     * chasing it and three coils of air wound round its way, needles thrown on past it.
     */
    public static void king(FireMesh.Sink sink, double x, double y, double z, double dx, double dy, double dz, double reach, double half, double age,
                            boolean dark, int seed) {
        if (age < 0.0 || age >= KING_LIFE) {
            return;
        }
        int[] lit = dark ? VIOLET : AMBER;
        int[] air = dark ? VIOLET : STEEL;
        double u = age / KING_LIFE;
        double tan = Math.tan(Math.toRadians(half));
        pop(sink, x, y, z, 1.1, lit[1], age * 0.75);
        needles(sink, x, y, z, dx, dy, dz, 1.35, 12, 2.2, 1.0, 0.07, lit, age / 6.0, seed);
        double go = ease((age + 0.5) / 7.0);
        double front = reach * (0.12 + 0.88 * go);
        double fade = 1.0 - clamp((age - 5.0) / 8.0);
        double round = 0.4 + front * tan;
        dome(sink, x + dx * (front - round * 0.55), y + dy * (front - round * 0.55), z + dz * (front - round * 0.55), dx, dy, dz, round * 1.15, 1.25,
            lit[1], lit[0], 0.95 * fade, seed + 1);
        for (int k = 0; k < 4; k++) {
            double t = clamp((age - 0.8 * k) / (KING_LIFE - 3.5));
            if (age < 0.8 * k || t >= 1.0) {
                continue;
            }
            double along = reach * (0.92 - 0.2 * k) * ease(t * 1.5);
            shock(sink, x + dx * along, y + dy * along, z + dz * along, dx, dy, dz, 0.35 + along * tan * 1.08, 0.24 + 0.07 * along, -0.3 - 0.08 * along,
                lit[0], k % 2 == 0 ? air[2] : lit[2], 0.95 * (1.0 - t) * (1.0 - t), seed + 4 + k);
        }
        for (int k = 0; k < 3; k++) {
            double start = reach * 0.55 * clamp((age - 4.0) / 8.0);
            coil(sink, x + dx * start, y + dy * start, z + dz * start, dx, dy, dz, Math.max(0.0, front - start), 0.3 + start * tan, 0.3 + front * tan * 0.95,
                1.15, k * 2.094 + age * 0.55, 0.5 + 0.05 * front, k == 0 ? lit : air, 0.9 * (1.0 - u), age, seed + 9 + k);
        }
        needles(sink, x + dx * front * 0.4, y + dy * front * 0.4, z + dz * front * 0.4, dx, dy, dz, Math.toRadians(half) * 1.1, 16, reach * 0.9, 1.6, 0.07,
            air, (age - 1.0) / 11.0, seed + 15);
        if (dark) {
            blackFire(sink, x, y - 0.3, z, 0.5, 5, 0.3, 1.0 - u, age, seed + 21);
        }
    }

    // ------------------------------------------------------------------------------------------------------ the awakened form

    /** Six Styles' blows' angles, the way each hand goes: up, across, across back, down, up again. */
    static final double[] SIX_WAY = {1.25, 0.3, 2.75, -1.2, 1.57};

    /**
     * One of Six Styles' blows at ({@code x}, ...) along ({@code dx}, ...) (unit), {@code step} 0 to 4: three violet claw marks torn the
     * way the hand went, needles off them; the fifth, the launcher, half as big again with a ring of shock and black fire.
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
            shock(sink, x, y, z, dx, dy, dz, 0.4 + 2.1 * ease(age / 8.0), 0.36, 0.6, VIOLET[0], VIOLET[2], 0.9 * (1.0 - u), seed + 5);
            blackFire(sink, x, y - 0.5, z, 0.8, 6, 0.26, 1.0 - u, age, seed + 6);
        }
    }

    /**
     * One of Finger Pistol Barrage's jabs at ({@code x}, ...) along ({@code dx}, ...) (unit): the finger's needle clean through, two more
     * beside it and a coil of air twisted round the first.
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
                shock(sink, x + ox + dx * 0.4, y + oy + dy * 0.4, z + oz + dz * 0.4, dx, dy, dz, 0.15 + 0.5 * ease(age / 5.0), 0.16, 0.25, VIOLET[0],
                    VIOLET[2], 0.9 * fade * fade * fade, seed);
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
     * through and far out behind, rings of shock strung along it, coils of air twisted round it, black fire where it went in.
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
        for (int k = 0; k < 4; k++) {
            double along = 0.2 + 1.5 * k;
            double t = (age - 0.6 * k) / (LANCE_LIFE - 3.0);
            if (t < 0.0 || t >= 1.0) {
                continue;
            }
            shock(sink, x + dx * along, y + dy * along, z + dz * along, dx, dy, dz, 0.3 + (1.75 - 0.27 * k) * ease(t * 1.4), 0.34 - 0.03 * k, 0.55, VIOLET[0],
                VIOLET[2], 0.95 * (1.0 - t), seed + k);
        }
        for (int k = 0; k < 2; k++) {
            coil(sink, x - dx * 0.6, y - dy * 0.6, z - dz * 0.6, dx, dy, dz, Math.max(0.0, head + 0.2), 0.25, 0.8, 2.0, k * Math.PI + age * 0.7, 0.42, VIOLET,
                0.95 * (1.0 - u), age, seed + 6 + k);
        }
        needles(sink, x, y, z, dx, dy, dz, 0.8, 20, 5.5, 1.5, 0.075, VIOLET, u * 1.2, seed + 9);
        blackFire(sink, x, y - 0.4, z, 0.6, 7, 0.32, 1.0 - u, age, seed + 12);
    }

    /** A thrown body meeting a wall or the ground at ({@code x}, ...): the air burst all round it, chips flung out. */
    public static void crash(FireMesh.Sink sink, double x, double y, double z, double age, int seed) {
        if (age < 0.0 || age >= CRASH_LIFE) {
            return;
        }
        double u = age / CRASH_LIFE;
        double fade = 1.0 - u;
        pop(sink, x, y, z, 1.1, VIOLET[1], age * 0.8);
        double a = Math.PI * 2.0 * r(seed, 1);
        for (int k = 0; k < 3; k++) {
            double e = 0.5 + 1.1 * k;
            shock(sink, x, y, z, Math.cos(a + k * 2.1) * Math.sin(e), Math.cos(e), Math.sin(a + k * 2.1) * Math.sin(e), 0.5 + (2.1 - 0.35 * k) * ease(u * 1.3),
                0.32, 0.4, STEEL[0], k == 1 ? VIOLET[2] : STEEL[2], 0.85 * fade, seed + k);
        }
        needles(sink, x, y, z, 0, 1, 0, Math.PI, 16, 3.0, 0.9, 0.06, STEEL, u, seed + 4);
        int n = many(12);
        for (int i = 0; i < n; i++) {
            double b = Math.PI * 2.0 * (i + r(seed, i + 20)) / n;
            double e = r(seed, i + 40) * 1.3 - 0.3;
            double out = 0.4 + 2.6 * ease(u) * (0.5 + 0.6 * r(seed, i + 60));
            FireMesh.shard(sink, x + Math.cos(b) * Math.cos(e) * out, y + Math.sin(e) * out - 2.0 * u * u, z + Math.sin(b) * Math.cos(e) * out,
                0.14 + 0.18 * r(seed, i + 80), age * 0.45, seed * 3 + i, 0x8F8A86, clamp(fade * 2.0));
        }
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
        int n = many(7);
        for (int i = 0; i < n; i++) {
            double a = front + tail + (head - tail) * (0.35 + 0.6 * i / n);
            double ox = b[0] * Math.cos(a) + b[3] * Math.sin(a);
            double oy = b[1] * Math.cos(a) + b[4] * Math.sin(a);
            double oz = b[2] * Math.cos(a) + b[5] * Math.sin(a);
            tongue(sink, cx + ox * (out - 0.3), y - 0.1 + oy * (out - 0.3), cz + oz * (out - 0.3), ox, oz, 0.6 + 0.5 * r(seed, i + 30), 0.22, fade, age + i,
                seed * 3 + i);
        }
        shock(sink, x, y, z, dx, dy, dz, 0.4 + 2.0 * ease(u * 1.3), 0.36, 0.7, VIOLET[0], VIOLET[2], 0.85 * (1.0 - u), seed + 3);
    }

    /**
     * Sonic Kick's bolt bursting at ({@code x}, ...), {@code radius} its reach: a white flash, claw blades torn out of it on every side as
     * they spin outward, two rings of shock crossed, violet needles and black fire.
     */
    public static void blast(FireMesh.Sink sink, double x, double y, double z, double radius, double age, int seed) {
        if (age < 0.0 || age >= BLAST_LIFE) {
            return;
        }
        double u = age / BLAST_LIFE;
        double fade = 1.0 - u * u;
        pop(sink, x, y, z, 0.42 * radius, VIOLET[1], age * 0.6);
        double burst = age / 11.0;
        if (burst < 1.0) {
            double out = radius * (0.2 + 0.85 * ease(burst));
            FireMesh.shell(sink, x, y, z, out * 0.8, VIOLET[2], 0.04 * (1.0 - burst), 0.55 * (1.0 - burst));
            shock(sink, x, y, z, 0, 1, 0, out * 1.15, 0.12 * radius, 0.12 * radius, VIOLET[0], VIOLET[2], 1.0 - burst, seed);
            double a = Math.PI * 2.0 * r(seed, 1);
            shock(sink, x, y, z, Math.cos(a) * 0.95, 0.3, Math.sin(a) * 0.95, out * 0.95, 0.1 * radius, 0.1 * radius, VIOLET[1], VIOLET[2],
                0.85 * (1.0 - burst), seed + 1);
        }
        int n = 9;
        for (int k = 0; k < n; k++) {
            // a claw's blade on the face of a growing sphere, each in a plane of its own
            double t = age - 0.35 * k;
            double life = 13.0;
            if (t < 0.0 || t >= life) {
                continue;
            }
            double v = t / life;
            double a = Math.PI * 2.0 * (k * 0.381966 + r(seed, 2));
            double c = 1.0 - 2.0 * (k + 0.5) / n;
            double s = Math.sqrt(1.0 - c * c);
            double start = Math.PI * 2.0 * r(seed, k + 10);
            double sweep = 2.5 * ease((t + 0.4) / 3.0) * (1.0 - 0.75 * v * v);
            swing(sink, x, y, z, Math.cos(a) * s, c, Math.sin(a) * s, radius * (0.35 + 0.55 * ease(v * 1.3)), start + 1.6 * v, sweep, 0.17 * radius * (1.0 - v),
                0.035 * radius * (1.0 - v), 1.5, VIOLET, 1.0 - v * v, age, seed + 20 + k);
        }
        needles(sink, x, y, z, 0, 1, 0, Math.PI, 26, 1.7 * radius, 0.42 * radius, 0.022 * radius, VIOLET, u * 1.35, seed + 40);
        blackFire(sink, x, y - 0.15 * radius, z, radius * (0.25 + 0.3 * ease(age / 7.0)), 10, 0.085 * radius, 1.0 - clamp(age / 13.0), age, seed + 50);
    }

    /**
     * Infinity Drive's dash in from A to B: blades of violet speed drawn along the way it went, thinning after it, torn rings hung where it
     * set off and where it arrived, black fire at the start.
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
        shock(sink, ax, ay, az, -ux, -uy, -uz, 0.4 + 1.5 * ease(u * 1.3), 0.34, 0.7, VIOLET[0], VIOLET[2], 0.95 * (1.0 - u), seed + 50);
        shock(sink, bx, by, bz, ux, uy, uz, 0.3 + 1.2 * ease(u * 1.3), 0.26, 0.5, VIOLET[1], VIOLET[2], 0.85 * (1.0 - u), seed + 51);
        blackFire(sink, ax, ay - 0.8, az, 0.4, 5, 0.3, 1.0 - u, age, seed + 52);
    }

    /**
     * One of Infinity Drive's blows at ({@code x}, ...) along ({@code dx}, ...) (unit), {@code size} its strength: two violet claw marks
     * crossed, a ring of shock and needles; the blows from every side ({@code size} over 1.5) with black fire.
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
        shock(sink, x, y, z, dx, dy, dz, (0.3 + 1.0 * ease(age / 6.0)) * size, 0.2 * size, 0.3 * size, VIOLET[0], VIOLET[2], 0.8 * (1.0 - u), seed + 2);
        needles(sink, x, y, z, dx, dy, dz, 1.3, 8, 2.4 * size, 0.7 * size, 0.05 * size, VIOLET, u * 1.3, seed + 3);
        if (size > 1.5) {
            blackFire(sink, x, y - 0.4, z, 0.5, 5, 0.24, 1.0 - u, age, seed + 4);
        }
    }

    /**
     * Infinity Drive's slam at ({@code x}, ...) along ({@code dx}, ...) (flat, unit): three giant claw marks torn down through the one
     * caught, the air burst in a dome with rings running out of it, spikes of violet light thrown up all round, black fire in a ring.
     */
    public static void doom(FireMesh.Sink sink, double x, double y, double z, double dx, double dz, double age, int seed) {
        if (age < 0.0 || age >= DOOM_LIFE) {
            return;
        }
        double u = age / DOOM_LIFE;
        double fade = 1.0 - u * u;
        pop(sink, x, y, z, 1.7, VIOLET[1], age * 0.6);
        claws(sink, x - dx * 0.6, y + 0.5, z - dz * 0.6, dx, 0.0, dz, -1.25, 3, 3.1, 1.05, 0.8, age, 19.0, VIOLET, seed);
        double burst = age / 13.0;
        if (burst < 1.0) {
            dome(sink, x, y - 1.0, z, 0, 1, 0, 1.0 + 3.6 * ease(burst), 1.5, VIOLET[2], VIOLET[0], 0.85 * (1.0 - burst), seed + 5);
            shock(sink, x, y - 0.7, z, 0, 1, 0, 0.8 + 5.0 * ease(burst), 0.65, 0.7, VIOLET[0], VIOLET[2], 1.0 - burst, seed + 6);
            shock(sink, x, y - 0.5, z, 0, 1, 0, 0.6 + 3.2 * ease(burst), 0.45, 0.9, VIOLET[1], VIOLET[2], 0.8 * (1.0 - burst), seed + 7);
        }
        int n = many(14);
        for (int i = 0; i < n; i++) {
            // spikes of light standing out of the blow, leaning away from it
            double t = age - 1.0 - 1.5 * r(seed, i + 30);
            if (t < 0.0 || t >= 12.0) {
                continue;
            }
            double v = t / 12.0;
            double a = Math.PI * 2.0 * (i + 0.6 * r(seed, i)) / n;
            double lean = 0.45 + 0.35 * r(seed, i + 10);
            double l = Math.sqrt(1.0 + lean * lean);
            double tall = (1.6 + 1.8 * r(seed, i + 20)) * ease((t + 0.4) / 3.0) * (1.0 - 0.7 * v * v);
            double px = x + Math.cos(a) * (1.1 + 0.6 * v);
            double py = y - 1.1;
            double pz = z + Math.sin(a) * (1.1 + 0.6 * v);
            DemiseArt.line(sink, px, py, pz, px + Math.cos(a) * lean / l * tall, py + tall / l, pz + Math.sin(a) * lean / l * tall, 0, 1, 0, 0.0,
                0.5 * (1.0 - v), i % 2 == 0 ? VIOLET[0] : VIOLET[1], VIOLET[2], 1.0 - v * v);
        }
        needles(sink, x, y, z, 0, 1, 0, 1.7, 24, 5.0, 1.3, 0.08, VIOLET, u * 1.5, seed + 9);
        blackFire(sink, x, y - 0.9, z, 0.9 + 1.7 * ease(age / 8.0), 13, 0.32, fade, age, seed + 11);
    }
}
