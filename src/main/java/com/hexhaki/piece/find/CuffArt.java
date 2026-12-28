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
package com.hexhaki.piece.find;

import com.hexhaki.piece.cosy.DuoProps.Paint;

/**
 * The Seastone Cuffs on somebody: a hewn band of the sea's own stone in eight faces round each wrist, an iron hoop about its middle with a lock
 * on it, and the chain that hangs between the two, link through link, in front of the body. They come as two halves that shut on the wrist
 * with a snap and fall open when their time is over. Flat colours, a face at a time (blocks); lit as the body is. Pure.
 */
public final class CuffArt {
    private static final double PX = 1.0 / 16.0;
    private static final int[] STONE = {0x4F86A8, 0x5E97B8, 0x447798, 0x5890B1, 0x4A80A2, 0x629CBD, 0x3F7090, 0x548BAC};
    private static final int EDGE = 0x8EC1DB;
    private static final int UNDER = 0x2F5670;
    private static final int[] IRON = {0x8F9BA6, 0xAAB5BF, 0x77838E, 0xC3CCD4};
    private static final int HOLE = 0x1B2026;
    /** Down the arm from the shoulder's turning point: where a band begins and ends, and its hoop (model pixels). */
    private static final double TOP = 5.9;
    private static final double END = 8.3;
    private static final double HOOP = 6.75;
    private static final double HOOP_END = 7.45;
    /** How long the two halves take to shut, and to fall away when it is over (ticks). */
    public static final double SHUTS = 5.0;
    public static final double FALLS = 9.0;
    /** The chain between the shackles as it hangs (blocks), and its links. */
    private static final double CHAIN = 0.98;
    private static final int LINKS = 13;
    /** Its way is found in this many steps first. */
    private static final int FINE = 52;
    /** A link before the hips lies this far off the body's middle (blocks). */
    private static final double BEFORE = 3.7 * PX;
    /** ... and this far off a thigh's middle. */
    private static final double THIGH = 3.1 * PX;

    private CuffArt() {
    }

    /** How far open the halves stand {@code age} ticks after they were put on, with {@code left} ticks to go (0 shut, 1 wide open). */
    public static double open(double age, double left) {
        if (left <= 0.0) {
            return Math.min(1.0, -left / 3.0);
        }
        double u = Math.max(0.0, Math.min(1.0, age / SHUTS));
        return u >= 1.0 ? 0.0 : (1.0 - u * u) * (u > 0.8 ? 0.6 : 1.0);
    }

    /** How much of them is left (1 all, 0 gone) with {@code left} ticks to go: they fall away once it is over. */
    public static double stays(double left) {
        return left >= 0.0 ? 1.0 : Math.max(0.0, 1.0 + left / FALLS);
    }

    /**
     * One cuff on an arm: the arm's own frame (y down it), its middle {@code mid} aside, {@code half} its half breadth (blocks); {@code right}: the right
     * arm's; {@code open} 0 to 1; {@code size} 1 as it is.
     */
    public static void cuff(Paint to, double mid, double half, boolean right, double open, double size) {
        double deep = 2.0 * PX;
        double drop = (1.0 - size) * 9.0 * PX;
        for (int side = -1; side <= 1; side += 2) {
            double[] turn = {mid, deep + 0.5 * PX, side * open * 1.15, size, drop}; // the hinge is at the back of the wrist
            half(to, mid, half, deep, side, turn, 0.42, 1.12, TOP, END, false);
            half(to, mid, half, deep, side, turn, 1.10, 1.42, HOOP, HOOP_END, true);
        }
        // the lock in front, on the half toward the other hand
        double inward = right ? 1.0 : -1.0;
        double[] turn = {mid, deep + 0.5 * PX, inward * open * 1.15, size, drop};
        double z = -deep - 1.95 * PX;
        double x = mid + inward * 0.75 * PX;
        box(to, turn, x - 0.72 * PX, HOOP * PX - 0.45 * PX, z, x + 0.72 * PX, HOOP_END * PX + 0.5 * PX, -deep - 1.2 * PX, IRON[1], IRON[3], IRON[0]);
        box(to, turn, x - 0.18 * PX, HOOP * PX + 0.05 * PX, z - 0.05 * PX, x + 0.18 * PX, HOOP_END * PX + 0.1 * PX, z + 0.02 * PX, HOLE, HOLE, HOLE);
    }

    /** Where a cuff's end of the chain hangs from, in its arm's frame. */
    public static double[] shackle(double mid, double half, boolean right) {
        return new double[] {mid + (right ? 1 : -1) * (half + 0.9 * PX), HOOP_END * PX + 0.2 * PX, -2.9 * PX};
    }

    /** One half of a band: four of its eight faces with their upper and lower edges, from {@code in} to {@code out} off the arm (model pixels). */
    private static void half(Paint to, double mid, double half, double deep, int side, double[] turn, double in, double out, double top, double end, boolean iron) {
        double[][] inner = corners(half + in * PX, deep + in * PX, 0.55 * PX);
        double[][] outer = corners(half + out * PX, deep + out * PX, 0.95 * PX);
        double y0 = top * PX;
        double y1 = end * PX;
        for (int i = 0; i < 4; i++) {
            double[] a = outer[i];
            double[] b = outer[i + 1];
            double[] c = inner[i];
            double[] d = inner[i + 1];
            double nx = side * (b[1] - a[1]);
            double nz = -(b[0] - a[0]);
            double len = Math.max(1.0E-9, Math.hypot(nx, nz));
            nx /= len;
            nz /= len;
            int body = iron ? IRON[i % 2 == 0 ? 0 : 1] : STONE[(i + (side > 0 ? 4 : 0)) % STONE.length];
            double sx = side;
            double lip = iron ? 0.0 : 0.32 * PX;
            quad(to, turn, body, mid + sx * a[0], y0 + lip, a[1], mid + sx * b[0], y0 + lip, b[1], mid + sx * b[0], y1 - lip, b[1], mid + sx * a[0], y1 - lip, a[1], nx, 0.0, nz);
            if (!iron) { // worn bright along its rims
                quad(to, turn, EDGE, mid + sx * a[0], y0, a[1], mid + sx * b[0], y0, b[1], mid + sx * b[0], y0 + lip, b[1], mid + sx * a[0], y0 + lip, a[1], nx, 0.0, nz);
                quad(to, turn, UNDER, mid + sx * a[0], y1 - lip, a[1], mid + sx * b[0], y1 - lip, b[1], mid + sx * b[0], y1, b[1], mid + sx * a[0], y1, a[1], nx, 0.0, nz);
            }
            quad(to, turn, iron ? IRON[3] : EDGE, mid + sx * c[0], y0, c[1], mid + sx * d[0], y0, d[1], mid + sx * b[0], y0, b[1], mid + sx * a[0], y0, a[1], 0.0, -1.0, 0.0);
            quad(to, turn, iron ? IRON[2] : UNDER, mid + sx * a[0], y1, a[1], mid + sx * b[0], y1, b[1], mid + sx * d[0], y1, d[1], mid + sx * c[0], y1, c[1], 0.0, 1.0, 0.0);
        }
    }

    /** The five corners of a band's half from the middle of its front round to the middle of its back (x aside, z). */
    private static double[][] corners(double x, double z, double cut) {
        return new double[][] {{0.0, -z}, {x - cut, -z}, {x, -z + cut}, {x, z - cut}, {0.0, z}};
    }

    /**
     * The chain from one shackle to the other, both in the trunk's frame (y down, -z before it), {@code size} of it left; {@code right} and {@code left}: how
     * far each leg is swung against the trunk (radians, less than 0 forward).
     */
    public static void chain(Paint to, double[] a, double[] b, double right, double left, double size) {
        double[] one = {0.0, 0.0, 0.0, 1.0, 0.0};
        double[][] at = links(a, b, right, left);
        double drop = (1.0 - size) * 0.7;
        for (int i = 0; i < LINKS; i++) {
            double[] p = at[i];
            double[] q = at[i + 1];
            double dx = q[0] - p[0];
            double dy = q[1] - p[1];
            double dz = q[2] - p[2];
            double len = Math.max(1.0E-6, Math.sqrt(dx * dx + dy * dy + dz * dz));
            double ux = dx / len;
            double uy = dy / len;
            double uz = dz / len;
            // two ways across the link: one level, one square to both
            double sx = -uz;
            double sz = ux;
            double s = Math.max(1.0E-6, Math.hypot(sx, sz));
            sx /= s;
            sz /= s;
            double tx = uy * sz;
            double ty = uz * sx - ux * sz;
            double tz = -uy * sx;
            boolean flat = i % 2 == 0;
            double[] w = flat ? new double[] {sx, 0.0, sz} : new double[] {tx, ty, tz};
            double[] n = flat ? new double[] {tx, ty, tz} : new double[] {sx, 0.0, sz};
            double half = len * 0.66 * size;
            link(to, one, (p[0] + q[0]) * 0.5, (p[1] + q[1]) * 0.5 + drop, (p[2] + q[2]) * 0.5, new double[] {ux, uy, uz}, w, n, half, 0.030 * size, 0.0095 * size, i);
        }
    }

    /** Where the chain's links meet: it hangs as deep as its slack lets it, before the hips and on the thighs, never through them. */
    public static double[][] links(double[] a, double[] b, double right, double left) {
        double dx = b[0] - a[0];
        double dy = b[1] - a[1];
        double dz = b[2] - a[2];
        double far = Math.sqrt(dx * dx + dy * dy + dz * dz);
        double sag = far >= CHAIN ? 0.0 : 0.45 * Math.sqrt(CHAIN * CHAIN - far * far);
        double[][] way = new double[FINE + 1][];
        double[] gone = new double[FINE + 1];
        for (int i = 0; i <= FINE; i++) {
            double t = (double) i / FINE;
            double hang = 4.0 * t * (1.0 - t);
            double x = a[0] + dx * t;
            double z = a[2] + dz * t;
            double by = Math.min(1.0, Math.max(0.0, (5.4 * PX - Math.abs(x)) / (1.2 * PX))) * Math.min(1.0, 5.0 * hang);
            way[i] = new double[] {x, a[1] + dy * t + sag * hang, z + (Math.min(z, -BEFORE) - z) * by};
            if (i > 0) {
                if (i < FINE) {
                    off(way[i], -1.9 * PX, right);
                    off(way[i], 1.9 * PX, left);
                }
                gone[i] = gone[i - 1] + Math.sqrt((way[i][0] - way[i - 1][0]) * (way[i][0] - way[i - 1][0]) + (way[i][1] - way[i - 1][1]) * (way[i][1] - way[i - 1][1])
                    + (way[i][2] - way[i - 1][2]) * (way[i][2] - way[i - 1][2]));
            }
        }
        // link by link along it, one as long as the next
        double[][] at = new double[LINKS + 1][];
        int k = 0;
        for (int i = 0; i <= LINKS; i++) {
            double to = gone[FINE] * i / LINKS;
            while (k < FINE - 1 && gone[k + 1] < to) {
                k++;
            }
            double f = Math.max(0.0, Math.min(1.0, (to - gone[k]) / Math.max(1.0E-9, gone[k + 1] - gone[k])));
            double[] p = way[k];
            double[] q = way[k + 1];
            at[i] = i == LINKS ? b.clone() : new double[] {p[0] + (q[0] - p[0]) * f, p[1] + (q[1] - p[1]) * f, p[2] + (q[2] - p[2]) * f};
        }
        return at;
    }

    /** {@code p} off the thigh whose middle is {@code mid} aside, swung by {@code swing}: straight out of its front, as far as it is in it. */
    private static void off(double[] p, double mid, double swing) {
        double over = Math.min(1.0, (4.4 * PX - Math.abs(p[0] - mid)) / (1.8 * PX));
        double cos = Math.cos(swing);
        double sin = Math.sin(swing);
        double y = p[1] - 12.0 * PX;
        double down = y * cos + p[2] * sin;
        double in = p[2] * cos - y * sin + THIGH;
        if (over <= 0.0 || in <= 0.0 || down < -2.0 * PX || down > 12.0 * PX) {
            return;
        }
        double by = Math.min(in, 9.0 * PX) * over * Math.min(1.0, (down + 2.0 * PX) / (2.0 * PX));
        p[1] += by * sin;
        p[2] -= by * cos;
    }

    /** A link: a long ring of four bars about ({@code x}, {@code y}, {@code z}), along {@code u}, {@code w} across it, {@code n} through it. */
    private static void link(Paint to, double[] turn, double x, double y, double z, double[] u, double[] w, double[] n, double half, double wide, double thick, int i) {
        int light = IRON[i % 2 == 0 ? 1 : 0];
        for (int s = -1; s <= 1; s += 2) {
            bar(to, turn, x + w[0] * wide * s, y + w[1] * wide * s, z + w[2] * wide * s, u, w, n, half, thick, light);
            bar(to, turn, x + u[0] * half * s, y + u[1] * half * s, z + u[2] * half * s, w, u, n, wide + thick, thick, light);
        }
    }

    /** A square bar along {@code u}, {@code half} long each way, {@code thick} across each way. */
    private static void bar(Paint to, double[] turn, double x, double y, double z, double[] u, double[] w, double[] n, double half, double thick, int rgb) {
        for (int k = 0; k < 4; k++) {
            double[] f = k < 2 ? w : n;
            double[] g = k < 2 ? n : w;
            double s = k % 2 == 0 ? 1.0 : -1.0;
            double cx = x + f[0] * thick * s;
            double cy = y + f[1] * thick * s;
            double cz = z + f[2] * thick * s;
            quad(to, turn, rgb, cx - u[0] * half - g[0] * thick, cy - u[1] * half - g[1] * thick, cz - u[2] * half - g[2] * thick,
                cx + u[0] * half - g[0] * thick, cy + u[1] * half - g[1] * thick, cz + u[2] * half - g[2] * thick,
                cx + u[0] * half + g[0] * thick, cy + u[1] * half + g[1] * thick, cz + u[2] * half + g[2] * thick,
                cx - u[0] * half + g[0] * thick, cy - u[1] * half + g[1] * thick, cz - u[2] * half + g[2] * thick, f[0] * s, f[1] * s, f[2] * s);
        }
    }

    private static void box(Paint to, double[] turn, double x0, double y0, double z0, double x1, double y1, double z1, int front, int top, int side) {
        quad(to, turn, front, x0, y0, z0, x1, y0, z0, x1, y1, z0, x0, y1, z0, 0.0, 0.0, -1.0);
        quad(to, turn, top, x0, y0, z1, x1, y0, z1, x1, y0, z0, x0, y0, z0, 0.0, -1.0, 0.0);
        quad(to, turn, side, x0, y1, z0, x1, y1, z0, x1, y1, z1, x0, y1, z1, 0.0, 1.0, 0.0);
        quad(to, turn, side, x0, y0, z1, x0, y0, z0, x0, y1, z0, x0, y1, z1, -1.0, 0.0, 0.0);
        quad(to, turn, side, x1, y0, z0, x1, y0, z1, x1, y1, z1, x1, y1, z0, 1.0, 0.0, 0.0);
    }

    /** A face turned on the hinge ({@code turn}: its x and z, the angle, the size left, how far it has slipped down the arm). */
    private static void quad(Paint to, double[] turn, int rgb, double ax, double ay, double az, double bx, double by, double bz, double cx, double cy, double cz,
                             double dx, double dy, double dz, double nx, double ny, double nz) {
        double[] at = {ax, ay, az, bx, by, bz, cx, cy, cz, dx, dy, dz};
        double cos = Math.cos(turn[2]);
        double sin = Math.sin(turn[2]);
        for (int i = 0; i < 12; i += 3) {
            double x = (at[i] - turn[0]) * turn[3];
            double z = (at[i + 2] - turn[1]) * turn[3];
            at[i] = turn[0] + x * cos - z * sin;
            at[i + 1] += turn[4];
            at[i + 2] = turn[1] + x * sin + z * cos;
        }
        to.face(rgb, at, nx * cos - nz * sin, ny, nx * sin + nz * cos);
    }
}
