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
package com.hexhaki.piece.lesser;

import com.hexhaki.piece.dragon.FireMesh;

/**
 * 5.8.6: the Shari Shari fruit's moves redone and the Bane Bane fruit's legs truly turned into springs: the limbs the Bane Bane and Shari Shari fruits turn into, as solid 3D steel and rubber (pure: points
 * in, quads out; client/lesser/LesserLimbs draws them in place of the hidden limbs, tools/preview/FxPreview {@code |lspring},
 * {@code |lwheel} the same):
 * <ul>
 *   <li>a coil spring (a steel wire wound round its axis, its end turns closed flat as a real spring's), with a collar where it meets
 *       the body and a plate where it ends;</li>
 *   <li>a spring leg (collar, coil, plate and a leather boot) and a spring arm (collar, coil and a leather glove);</li>
 *   <li>a wheel: a treaded rubber tyre on a steel rim, six spokes and a hub, its spokes blurring into a disc as it spins fast; a leg's
 *       strut from the hip to its axle.</li>
 * </ul>
 * Every face lit from above and in front (as lesser/LesserArt's balls), steel with a bright shine, rubber dull, all of it dimmed by
 * {@link #light} (the world's light where it is: 1 in full light).
 */
public final class LimbArt {
    private LimbArt() {
    }

    public static final int STEEL = 0xB4BEC8;
    public static final int STEEL_DARK = 0x5A6470;
    public static final int RUBBER = 0x2A2C30;
    public static final int TREAD = 0x16171A;
    public static final int LEATHER = 0x4A3426;
    public static final int BRASS = 0xC8A050;
    public static final int SOLE_RGB = 0x1E1612;

    /** The world's light where it is drawn (0.3 in the dark to 1), set by whoever draws it. */
    public static double light = 1.0;

    /** Coil sides round the wire, and points along each turn. */
    static final int WIRE_SIDES = 6;
    static final int PER_TURN = 12;

    private static final double[] Q = new double[12];
    private static final int[] C = new int[4];
    private static final double[] B = new double[6];

    // ------------------------------------------------------------------------------------------------------ shading

    /** {@code rgb} lit for a face turned {@code (nx, ny, nz)} (unit): {@code shine} its highlight (steel 0.7, rubber 0.12). */
    static int lit(int rgb, double nx, double ny, double nz, double shine, double alpha) {
        double d = Math.max(0.0, nx * 0.32 + ny * 0.78 + nz * 0.54);
        double back = Math.max(0.0, -nx * 0.5 - ny * 0.2 - nz * 0.6) * 0.18; // a cool bounce light from behind and below
        double l = (0.38 + 0.72 * d + back) * light;
        double d2 = d * d;
        double d4 = d2 * d2;
        double s = d4 * d4 * d2 * shine * light; // (the tenth power)
        int r = (int) Math.min(255, (rgb >> 16 & 0xFF) * l + 255 * s);
        int g = (int) Math.min(255, (rgb >> 8 & 0xFF) * l + 255 * s);
        int b = (int) Math.min(255, (rgb & 0xFF) * l + 255 * s);
        return FireMesh.argb(alpha, r << 16 | g << 8 | b);
    }

    static void put(int k, double x, double y, double z, int argb) {
        Q[k * 3] = x;
        Q[k * 3 + 1] = y;
        Q[k * 3 + 2] = z;
        C[k] = argb;
    }

    // ------------------------------------------------------------------------------------------------------ the coil

    /**
     * A coil spring from A to B: {@code radius} round its axis, wound of a wire {@code wire} thick, {@code turns} turns (its first and
     * last closed flat), turned {@code spin} radians about its axis. {@code (sx, sy, sz)} any way across the axis (where its winding
     * starts). Steel.
     */
    public static void coil(FireMesh.Sink sink, double ax, double ay, double az, double bx, double by, double bz, double radius, double wire,
                            double turns, double sx, double sy, double sz, double spin) {
        double dx = bx - ax;
        double dy = by - ay;
        double dz = bz - az;
        double len = Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (len < 1.0E-4 || turns <= 0.0) {
            return;
        }
        double tx = dx / len;
        double ty = dy / len;
        double tz = dz / len;
        // u across the axis (from the side given), v = axis x u
        double d = sx * tx + sy * ty + sz * tz;
        double ux = sx - d * tx;
        double uy = sy - d * ty;
        double uz = sz - d * tz;
        double ul = Math.sqrt(ux * ux + uy * uy + uz * uz);
        if (ul < 1.0E-6) {
            FireMesh.basis(tx, ty, tz, B);
            ux = B[0];
            uy = B[1];
            uz = B[2];
        } else {
            ux /= ul;
            uy /= ul;
            uz /= ul;
        }
        double vx = ty * uz - tz * uy;
        double vy = tz * ux - tx * uz;
        double vz = tx * uy - ty * ux;
        int n = Math.max(8, (int) Math.ceil(turns * PER_TURN));
        // the end turns closed: the winding climbs only a fifth as fast in its first and last half turn
        double end = Math.min(0.45, 0.5 / turns);
        double total = climb(1.0, end);
        double[] prev = RING_A;
        double[] cur = RING_B;
        int[] prevC = RC_A;
        int[] curC = RC_B;
        for (int k = 0; k <= n; k++) {
            double s = k / (double) n;
            double h = climb(s, end) / total;
            double a = spin + Math.PI * 2.0 * turns * s;
            double ca = Math.cos(a);
            double sa = Math.sin(a);
            // the radial way and the way the wire runs (along the turn and up the axis)
            double rx = ux * ca + vx * sa;
            double ry = uy * ca + vy * sa;
            double rz = uz * ca + vz * sa;
            double pitch = len / (Math.PI * 2.0 * turns * radius) * (climbRate(s, end) / total);
            double wx = (-ux * sa + vx * ca) + tx * pitch;
            double wy = (-uy * sa + vy * ca) + ty * pitch;
            double wz = (-uz * sa + vz * ca) + tz * pitch;
            double wl = Math.sqrt(wx * wx + wy * wy + wz * wz);
            wx /= wl;
            wy /= wl;
            wz /= wl;
            // the ring round the wire: the radial way (less what lies along the wire) and the wire x radial
            double rd = rx * wx + ry * wy + rz * wz;
            double n1x = rx - rd * wx;
            double n1y = ry - rd * wy;
            double n1z = rz - rd * wz;
            double nl = Math.sqrt(n1x * n1x + n1y * n1y + n1z * n1z);
            n1x /= nl;
            n1y /= nl;
            n1z /= nl;
            double n2x = wy * n1z - wz * n1y;
            double n2y = wz * n1x - wx * n1z;
            double n2z = wx * n1y - wy * n1x;
            double px = ax + dx * h + rx * radius;
            double py = ay + dy * h + ry * radius;
            double pz = az + dz * h + rz * radius;
            for (int i = 0; i < WIRE_SIDES; i++) {
                double cb = WIRE_COS[i];
                double sb = WIRE_SIN[i];
                double ox = n1x * cb + n2x * sb;
                double oy = n1y * cb + n2y * sb;
                double oz = n1z * cb + n2z * sb;
                cur[i * 3] = px + ox * wire;
                cur[i * 3 + 1] = py + oy * wire;
                cur[i * 3 + 2] = pz + oz * wire;
                curC[i] = lit(STEEL, ox, oy, oz, 0.75, 1.0);
            }
            if (k > 0) {
                for (int i = 0; i < WIRE_SIDES; i++) {
                    int j = (i + 1) % WIRE_SIDES;
                    put(0, prev[i * 3], prev[i * 3 + 1], prev[i * 3 + 2], prevC[i]);
                    put(1, prev[j * 3], prev[j * 3 + 1], prev[j * 3 + 2], prevC[j]);
                    put(2, cur[j * 3], cur[j * 3 + 1], cur[j * 3 + 2], curC[j]);
                    put(3, cur[i * 3], cur[i * 3 + 1], cur[i * 3 + 2], curC[i]);
                    sink.quad(Q, C);
                }
            }
            double[] swap = prev;
            prev = cur;
            cur = swap;
            int[] swapC = prevC;
            prevC = curC;
            curC = swapC;
        }
    }

    /** The ways round the wire, the same all along it. */
    private static final double[] WIRE_COS = new double[WIRE_SIDES];
    private static final double[] WIRE_SIN = new double[WIRE_SIDES];

    static {
        for (int i = 0; i < WIRE_SIDES; i++) {
            WIRE_COS[i] = Math.cos(Math.PI * 2.0 * i / WIRE_SIDES);
            WIRE_SIN[i] = Math.sin(Math.PI * 2.0 * i / WIRE_SIDES);
        }
    }

    private static final double[] RING_A = new double[WIRE_SIDES * 3];
    private static final double[] RING_B = new double[WIRE_SIDES * 3];
    private static final int[] RC_A = new int[WIRE_SIDES];
    private static final int[] RC_B = new int[WIRE_SIDES];

    /** How fast the winding climbs at {@code s} (0 to 1 along it): a fifth as fast within {@code end} of either end. */
    static double climbRate(double s, double end) {
        return s < end || s > 1.0 - end ? 0.2 : 1.0;
    }

    /** How far it has climbed by {@code s} (the rate summed; divided by its whole at 1 it is 0 to 1). */
    static double climb(double s, double end) {
        double low = Math.min(s, end) * 0.2;
        double mid = Math.max(0.0, Math.min(s, 1.0 - end) - end);
        double high = Math.max(0.0, s - (1.0 - end)) * 0.2;
        return low + mid + high;
    }

    // ------------------------------------------------------------------------------------------------------ cylinders and boxes

    /**
     * A closed cylinder from A to B, {@code radius} round, {@code sides} sides, of {@code rgb} with {@code shine} (steel 0.7, rubber
     * 0.12), {@code alpha} of it there.
     */
    public static void cylinder(FireMesh.Sink sink, double ax, double ay, double az, double bx, double by, double bz, double radius, int sides,
                                int rgb, double shine, double alpha) {
        double dx = bx - ax;
        double dy = by - ay;
        double dz = bz - az;
        double len = Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (len < 1.0E-5 || radius < 1.0E-4) {
            return;
        }
        double tx = dx / len;
        double ty = dy / len;
        double tz = dz / len;
        FireMesh.basis(tx, ty, tz, B);
        for (int i = 0; i < sides; i++) {
            double a0 = Math.PI * 2.0 * i / sides;
            double a1 = Math.PI * 2.0 * (i + 1) / sides;
            double o0x = B[0] * Math.cos(a0) + B[3] * Math.sin(a0);
            double o0y = B[1] * Math.cos(a0) + B[4] * Math.sin(a0);
            double o0z = B[2] * Math.cos(a0) + B[5] * Math.sin(a0);
            double o1x = B[0] * Math.cos(a1) + B[3] * Math.sin(a1);
            double o1y = B[1] * Math.cos(a1) + B[4] * Math.sin(a1);
            double o1z = B[2] * Math.cos(a1) + B[5] * Math.sin(a1);
            int c0 = lit(rgb, o0x, o0y, o0z, shine, alpha);
            int c1 = lit(rgb, o1x, o1y, o1z, shine, alpha);
            put(0, ax + o0x * radius, ay + o0y * radius, az + o0z * radius, c0);
            put(1, ax + o1x * radius, ay + o1y * radius, az + o1z * radius, c1);
            put(2, bx + o1x * radius, by + o1y * radius, bz + o1z * radius, c1);
            put(3, bx + o0x * radius, by + o0y * radius, bz + o0z * radius, c0);
            sink.quad(Q, C);
            // its two ends, each a fan of thin quads to its middle
            int ce = lit(rgb, tx, ty, tz, shine, alpha);
            put(0, bx, by, bz, ce);
            put(1, bx + o0x * radius, by + o0y * radius, bz + o0z * radius, ce);
            put(2, bx + o1x * radius, by + o1y * radius, bz + o1z * radius, ce);
            put(3, bx, by, bz, ce);
            sink.quad(Q, C);
            int cs = lit(rgb, -tx, -ty, -tz, shine, alpha);
            put(0, ax, ay, az, cs);
            put(1, ax + o1x * radius, ay + o1y * radius, az + o1z * radius, cs);
            put(2, ax + o0x * radius, ay + o0y * radius, az + o0z * radius, cs);
            put(3, ax, ay, az, cs);
            sink.quad(Q, C);
        }
    }

    /**
     * A box about ({@code cx, cy, cz}) along the unit ways {@code r}, {@code u}, {@code f} (each a double[3]), {@code hr, hu, hf} half
     * its size along each, of {@code rgb} with {@code shine}.
     */
    public static void box(FireMesh.Sink sink, double cx, double cy, double cz, double[] r, double[] u, double[] f, double hr, double hu,
                           double hf, int rgb, double shine) {
        for (int face = 0; face < 6; face++) {
            double[] n;
            double[] a;
            double[] b;
            double hn;
            double ha;
            double hb;
            double sign = face % 2 == 0 ? 1.0 : -1.0;
            switch (face / 2) {
                case 0 -> {
                    n = r;
                    a = u;
                    b = f;
                    hn = hr;
                    ha = hu;
                    hb = hf;
                }
                case 1 -> {
                    n = u;
                    a = f;
                    b = r;
                    hn = hu;
                    ha = hf;
                    hb = hr;
                }
                default -> {
                    n = f;
                    a = r;
                    b = u;
                    hn = hf;
                    ha = hr;
                    hb = hu;
                }
            }
            double mx = cx + n[0] * hn * sign;
            double my = cy + n[1] * hn * sign;
            double mz = cz + n[2] * hn * sign;
            int c = lit(rgb, n[0] * sign, n[1] * sign, n[2] * sign, shine, 1.0);
            double s2 = sign;
            put(0, mx - a[0] * ha - b[0] * hb * s2, my - a[1] * ha - b[1] * hb * s2, mz - a[2] * ha - b[2] * hb * s2, c);
            put(1, mx + a[0] * ha - b[0] * hb * s2, my + a[1] * ha - b[1] * hb * s2, mz + a[2] * ha - b[2] * hb * s2, c);
            put(2, mx + a[0] * ha + b[0] * hb * s2, my + a[1] * ha + b[1] * hb * s2, mz + a[2] * ha + b[2] * hb * s2, c);
            put(3, mx - a[0] * ha + b[0] * hb * s2, my - a[1] * ha + b[1] * hb * s2, mz - a[2] * ha + b[2] * hb * s2, c);
            sink.quad(Q, C);
        }
    }

    // ------------------------------------------------------------------------------------------------------ the spring limbs

    /** A spring leg's parts (blocks): its collar at the hip, its plate, its boot (half sizes), its coil. */
    public static final double COLLAR = 0.06;
    public static final double PLATE = 0.035;
    public static final double BOOT_HALF_HEIGHT = 0.06;
    public static final double BOOT_HALF_WIDTH = 0.1;
    public static final double BOOT_HALF_LENGTH = 0.16;
    public static final double SOLE = 0.025;
    public static final double LEG_COIL_RADIUS = 0.082;
    public static final double LEG_WIRE = 0.026;
    public static final double LEG_TURNS = 5.5;

    /**
     * A spring leg hanging from the hip ({@code hx, hy, hz}) down {@code length} (hip to sole, blocks) along {@code -u}: a collar, the
     * coil, a plate and a leather boot pointing along {@code f}; {@code r} the body's right. {@code r, u, f} unit double[3]s.
     */
    public static void springLeg(FireMesh.Sink sink, double hx, double hy, double hz, double[] r, double[] u, double[] f, double length) {
        double coil = Math.max(0.05, length - COLLAR - PLATE - BOOT_HALF_HEIGHT * 2.0 - SOLE);
        double y0 = 0.0;
        double y1 = -COLLAR;
        cylinder(sink, hx + u[0] * y0, hy + u[1] * y0, hz + u[2] * y0, hx + u[0] * y1, hy + u[1] * y1, hz + u[2] * y1, LEG_COIL_RADIUS + 0.03, 10,
            STEEL_DARK, 0.5, 1.0);
        double y2 = y1 - coil;
        coil(sink, hx + u[0] * y1, hy + u[1] * y1, hz + u[2] * y1, hx + u[0] * y2, hy + u[1] * y2, hz + u[2] * y2, LEG_COIL_RADIUS, LEG_WIRE,
            LEG_TURNS, f[0], f[1], f[2], 0.0);
        double y3 = y2 - PLATE;
        cylinder(sink, hx + u[0] * y2, hy + u[1] * y2, hz + u[2] * y2, hx + u[0] * y3, hy + u[1] * y3, hz + u[2] * y3, LEG_COIL_RADIUS + 0.025, 10,
            STEEL_DARK, 0.5, 1.0);
        double by = y3 - BOOT_HALF_HEIGHT;
        double bf = 0.035; // the toe reaches a little further than the heel
        box(sink, hx + u[0] * by + f[0] * bf, hy + u[1] * by + f[1] * bf, hz + u[2] * by + f[2] * bf, r, u, f, BOOT_HALF_WIDTH, BOOT_HALF_HEIGHT,
            BOOT_HALF_LENGTH, LEATHER, 0.2);
        // its sole, a little wider and darker, and a steel toe cap
        double sy = by - BOOT_HALF_HEIGHT - SOLE * 0.5;
        box(sink, hx + u[0] * sy + f[0] * bf, hy + u[1] * sy + f[1] * bf, hz + u[2] * sy + f[2] * bf, r, u, f, BOOT_HALF_WIDTH + 0.008, SOLE * 0.5,
            BOOT_HALF_LENGTH + 0.01, SOLE_RGB, 0.1);
        double tf = bf + BOOT_HALF_LENGTH - 0.03;
        double ty = by - BOOT_HALF_HEIGHT * 0.25;
        box(sink, hx + u[0] * ty + f[0] * tf, hy + u[1] * ty + f[1] * tf, hz + u[2] * ty + f[2] * tf, r, u, f, BOOT_HALF_WIDTH + 0.006,
            BOOT_HALF_HEIGHT * 0.78, 0.036, STEEL_DARK, 0.6);
    }

    /** A spring arm's coil, glove (half size) and turns a block. */
    public static final double ARM_COIL_RADIUS = 0.085;
    public static final double ARM_WIRE = 0.026;
    public static final double ARM_TURNS_A_BLOCK = 6.0;
    public static final double GLOVE_HALF = 0.13;

    /**
     * A spring arm from the shoulder ({@code sx, sy, sz}) out along {@code w} (unit) to its glove's back, {@code length} blocks:
     * a collar, the coil and a leather fist; {@code u} the way up across it.
     */
    public static void springArm(FireMesh.Sink sink, double sx, double sy, double sz, double[] w, double[] u, double length, double spin) {
        double coilLength = Math.max(0.05, length - COLLAR);
        cylinder(sink, sx, sy, sz, sx + w[0] * COLLAR, sy + w[1] * COLLAR, sz + w[2] * COLLAR, ARM_COIL_RADIUS + 0.03, 10, STEEL_DARK, 0.5, 1.0);
        double ex = sx + w[0] * (COLLAR + coilLength);
        double ey = sy + w[1] * (COLLAR + coilLength);
        double ez = sz + w[2] * (COLLAR + coilLength);
        coil(sink, sx + w[0] * COLLAR, sy + w[1] * COLLAR, sz + w[2] * COLLAR, ex, ey, ez, ARM_COIL_RADIUS, ARM_WIRE,
            Math.max(4.0, coilLength * ARM_TURNS_A_BLOCK), u[0], u[1], u[2], spin);
        // the fist: a leather glove, its knuckles forward
        double[] side = {w[1] * u[2] - w[2] * u[1], w[2] * u[0] - w[0] * u[2], w[0] * u[1] - w[1] * u[0]};
        box(sink, ex + w[0] * GLOVE_HALF, ey + w[1] * GLOVE_HALF, ez + w[2] * GLOVE_HALF, side, u, w, GLOVE_HALF, GLOVE_HALF * 0.95, GLOVE_HALF,
            LEATHER, 0.25);
    }

    // ------------------------------------------------------------------------------------------------------ the wheel

    /** The tyre's tube (of the wheel's radius), its tread blocks, the rim, the spokes. */
    static final double TYRE = 0.24;
    static final int TREADS = 18;
    static final int SPOKES = 6;

    /**
     * A wheel about ({@code cx, cy, cz}) on the axle {@code a} (unit), {@code f} the way it rolls (unit, square to the axle),
     * {@code radius} to the tread, turned {@code angle} radians (forward is +), {@code blur} 0 still to 1 spinning so fast its spokes
     * are a disc. Its width along the axle {@code width}.
     */
    public static void wheel(FireMesh.Sink sink, double cx, double cy, double cz, double[] a, double[] f, double radius, double width,
                             double angle, double blur) {
        // the wheel's plane: f and up (= f x a turned so a turn forward rolls forward along the ground)
        double[] up = {a[1] * f[2] - a[2] * f[1], a[2] * f[0] - a[0] * f[2], a[0] * f[1] - a[1] * f[0]};
        if (up[1] < 0.0) {
            up[0] = -up[0];
            up[1] = -up[1];
            up[2] = -up[2];
        }
        double tube = radius * TYRE;
        double major = radius - tube;
        int seg = TREADS * 2;
        int minor = 8;
        double half = width * 0.5;
        // the tyre: a torus squashed along the axle to the wheel's width, its outer face cut into tread blocks
        for (int i = 0; i < seg; i++) {
            double t0 = Math.PI * 2.0 * i / seg + angle;
            double t1 = Math.PI * 2.0 * (i + 1) / seg + angle;
            boolean block = i % 2 == 0;
            for (int j = 0; j < minor; j++) {
                double p0 = Math.PI * 2.0 * j / minor;
                double p1 = Math.PI * 2.0 * (j + 1) / minor;
                boolean outer = Math.cos((p0 + p1) * 0.5) > 0.35;
                double lift = outer && block ? tube * 0.18 : 0.0;
                int rgb = outer && !block ? TREAD : RUBBER;
                torusPoint(0, cx, cy, cz, a, f, up, major, tube, half, t0, p0, lift, rgb);
                torusPoint(1, cx, cy, cz, a, f, up, major, tube, half, t1, p0, lift, rgb);
                torusPoint(2, cx, cy, cz, a, f, up, major, tube, half, t1, p1, lift, rgb);
                torusPoint(3, cx, cy, cz, a, f, up, major, tube, half, t0, p1, lift, rgb);
                sink.quad(Q, C);
            }
        }
        // the rim: a steel band inside the tyre, each side
        double rim = major - tube * 0.75;
        int rimSeg = 24;
        for (int side = -1; side <= 1; side += 2) {
            double off = half * 0.55 * side;
            for (int i = 0; i < rimSeg; i++) {
                double t0 = Math.PI * 2.0 * i / rimSeg + angle;
                double t1 = Math.PI * 2.0 * (i + 1) / rimSeg + angle;
                int c = lit(STEEL, a[0] * side, a[1] * side, a[2] * side, 0.8, 1.0);
                for (int k = 0; k < 2; k++) {
                    double ra = k == 0 ? rim : rim * 0.86;
                    double rb = k == 0 ? major : rim;
                    putRing(0, cx, cy, cz, a, f, up, ra, t0, off, c);
                    putRing(1, cx, cy, cz, a, f, up, ra, t1, off, c);
                    putRing(2, cx, cy, cz, a, f, up, rb, t1, off, c);
                    putRing(3, cx, cy, cz, a, f, up, rb, t0, off, c);
                    sink.quad(Q, C);
                }
            }
        }
        // the spokes, or the blur of them: a see-through steel disc with the spokes faint in it
        double spokeAlpha = 1.0 - 0.75 * Math.max(0.0, Math.min(1.0, (blur - 0.3) / 0.5));
        double hubR = radius * 0.16;
        for (int s = 0; s < SPOKES; s++) {
            double t = angle + Math.PI * 2.0 * s / SPOKES;
            double ct = Math.cos(t);
            double st = Math.sin(t);
            double ox = f[0] * ct + up[0] * st;
            double oy = f[1] * ct + up[1] * st;
            double oz = f[2] * ct + up[2] * st;
            cylinder(sink, cx + ox * hubR * 0.8, cy + oy * hubR * 0.8, cz + oz * hubR * 0.8, cx + ox * rim * 0.9, cy + oy * rim * 0.9,
                cz + oz * rim * 0.9, radius * 0.035, 5, STEEL, 0.7, spokeAlpha);
        }
        if (blur > 0.3) {
            double discAlpha = 0.45 * Math.min(1.0, (blur - 0.3) / 0.5);
            int disc = 32;
            for (int i = 0; i < disc; i++) {
                double t0 = Math.PI * 2.0 * i / disc;
                double t1 = Math.PI * 2.0 * (i + 1) / disc;
                // brighter in bands where the spokes sweep (a spinning wheel's shimmer)
                double band = 0.75 + 0.25 * Math.cos(t0 * 3.0 + angle * 0.5);
                int c = lit(STEEL_DARK, a[0], a[1], a[2], 0.3, discAlpha * band);
                putRing(0, cx, cy, cz, a, f, up, hubR, t0, 0.0, c);
                putRing(1, cx, cy, cz, a, f, up, hubR, t1, 0.0, c);
                putRing(2, cx, cy, cz, a, f, up, rim * 0.86, t1, 0.0, c);
                putRing(3, cx, cy, cz, a, f, up, rim * 0.86, t0, 0.0, c);
                sink.quad(Q, C);
            }
        }
        // the hub: a short steel drum through the middle with a brass cap each side
        cylinder(sink, cx - a[0] * half * 0.7, cy - a[1] * half * 0.7, cz - a[2] * half * 0.7, cx + a[0] * half * 0.7, cy + a[1] * half * 0.7,
            cz + a[2] * half * 0.7, hubR, 10, STEEL_DARK, 0.6, 1.0);
        for (int side = -1; side <= 1; side += 2) {
            double o = half * 0.7 * side;
            cylinder(sink, cx + a[0] * o, cy + a[1] * o, cz + a[2] * o, cx + a[0] * (o + 0.012 * side * 2), cy + a[1] * (o + 0.012 * side * 2),
                cz + a[2] * (o + 0.012 * side * 2), hubR * 0.55, 8, BRASS, 0.8, 1.0);
        }
    }

    private static void torusPoint(int k, double cx, double cy, double cz, double[] a, double[] f, double[] up, double major, double tube,
                                   double half, double t, double p, double lift, int rgb) {
        double ct = Math.cos(t);
        double st = Math.sin(t);
        double rx = f[0] * ct + up[0] * st;
        double ry = f[1] * ct + up[1] * st;
        double rz = f[2] * ct + up[2] * st;
        double cp = Math.cos(p);
        double sp = Math.sin(p);
        double out = major + (tube + lift) * cp;
        double across = half * sp; // the tube squashed to the wheel's width along the axle
        double px = cx + rx * out + a[0] * across;
        double py = cy + ry * out + a[1] * across;
        double pz = cz + rz * out + a[2] * across;
        double nx = rx * cp + a[0] * sp;
        double ny = ry * cp + a[1] * sp;
        double nz = rz * cp + a[2] * sp;
        put(k, px, py, pz, lit(rgb, nx, ny, nz, 0.12, 1.0));
    }

    private static void putRing(int k, double cx, double cy, double cz, double[] a, double[] f, double[] up, double r, double t, double off,
                                int c) {
        double ct = Math.cos(t);
        double st = Math.sin(t);
        put(k, cx + (f[0] * ct + up[0] * st) * r + a[0] * off, cy + (f[1] * ct + up[1] * st) * r + a[1] * off,
            cz + (f[2] * ct + up[2] * st) * r + a[2] * off, c);
    }

    /** A wheel leg's strut: a steel bar from the hip down to the axle (beside the wheel, on its outer side), with a bolt at each end. */
    public static void strut(FireMesh.Sink sink, double hx, double hy, double hz, double ax, double ay, double az, double[] out) {
        cylinder(sink, hx, hy, hz, hx, hy - 0.05, hz, 0.075, 10, STEEL_DARK, 0.5, 1.0);
        cylinder(sink, hx, hy - 0.03, hz, ax, ay, az, 0.045, 8, STEEL, 0.7, 1.0);
        cylinder(sink, ax - out[0] * 0.03, ay - out[1] * 0.03, az - out[2] * 0.03, ax + out[0] * 0.04, ay + out[1] * 0.04, az + out[2] * 0.04,
            0.055, 8, BRASS, 0.8, 1.0);
    }
}
