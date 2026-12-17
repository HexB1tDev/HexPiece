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
 * The awakened leopard's cel-shaded effect shapes, matched to HexB1tDev's recordings of the moves: anime clouds in flat bands of violet
 * (a deep base, a violet body, a lavender light and a pale highlight), paint splashes and droplets, long pointed bands of light with a
 * white core edged in lavender and fringed with thorns of black flame, sweeps of those bands curving round a blow, and the tunnel of black
 * flame filled with violet lightning that a heavy thrust drives through. Positions relative to the eye (FireMesh's convention); the flat
 * shapes stand square to the line of sight, as the recordings' flat cel shapes do, at their place in the world. Pure: the tests count what
 * each draws.
 */
public final class LeopardInk {
    private LeopardInk() {
    }

    public static final int WHITE = 0xFFFFFF;
    public static final int CORE = 0xF6F1FF;
    public static final int PALE = 0xD9CCFF;
    public static final int LAVENDER = 0xAE94FF;
    public static final int VIOLET = 0x7B52F0;
    public static final int DEEP = 0x4C27BE;
    public static final int NIGHT = 0x2A1478;
    /** The leopard's black flame (the recordings' black thorns): the darkest violet, never a flat black line. */
    public static final int INK = 0x0D0719;

    static final double[] F = new double[6];
    static final double[] P = new double[3 * 40];
    static final int[] C = new int[40];

    static double r(int seed, int i) {
        return FireMesh.rand(seed, i);
    }

    static double clamp(double v) {
        return v < 0.0 ? 0.0 : v > 1.0 ? 1.0 : v;
    }

    /** Right and up square to the line of sight to ({@code x}, {@code y}, {@code z}) (the eye at the origin) into {@code out}. */
    static void face(double x, double y, double z, double[] out) {
        double l = Math.sqrt(x * x + y * y + z * z);
        if (l < 1.0E-6) {
            out[0] = 1;
            out[1] = 0;
            out[2] = 0;
            out[3] = 0;
            out[4] = 1;
            out[5] = 0;
            return;
        }
        double nx = x / l;
        double ny = y / l;
        double nz = z / l;
        // right = up(0,1,0) x n, unless looking straight up or down
        double rx = nz;
        double ry = 0.0;
        double rz = -nx;
        double rl = Math.sqrt(rx * rx + rz * rz);
        if (rl < 1.0E-4) {
            rx = 1.0;
            rz = 0.0;
            rl = 1.0;
        }
        rx /= rl;
        rz /= rl;
        out[0] = rx;
        out[1] = ry;
        out[2] = rz;
        out[3] = ny * rz - nz * ry;
        out[4] = nz * rx - nx * rz;
        out[5] = nx * ry - ny * rx;
        // keep "up" pointing up the world
        if (out[4] < 0.0) {
            out[3] = -out[3];
            out[4] = -out[4];
            out[5] = -out[5];
            out[0] = -out[0];
            out[2] = -out[2];
        }
    }

    /**
     * A flat lobed blob standing square to the line of sight at ({@code x}, {@code y}, {@code z}): {@code radius} across, its outline
     * swelling into {@code lobes} rounded lobes (its own by {@code seed}), {@code rgb} at {@code alpha}.
     */
    public static void blob(FireMesh.Sink sink, double x, double y, double z, double radius, int lobes, int rgb, double alpha, int seed) {
        if (alpha < 0.004 || radius < 0.01) {
            return;
        }
        face(x, y, z, F);
        int n = 18;
        double phase = r(seed, 1) * 6.28;
        P[0] = x;
        P[1] = y;
        P[2] = z;
        C[0] = FireMesh.argb(alpha, rgb);
        for (int i = 0; i < n; i++) {
            double a = Math.PI * 2.0 * i / n;
            double k = 0.8 + 0.2 * Math.cos(lobes * a + phase) + 0.12 * (r(seed, i + 7) - 0.5);
            double px = Math.cos(a) * radius * k;
            double py = Math.sin(a) * radius * k;
            P[(i + 1) * 3] = x + F[0] * px + F[3] * py;
            P[(i + 1) * 3 + 1] = y + F[1] * px + F[4] * py;
            P[(i + 1) * 3 + 2] = z + F[2] * px + F[5] * py;
            C[i + 1] = C[0];
        }
        for (int i = 0; i < n; i++) {
            FireMesh.tri(sink, P, C, 0, i + 1, (i + 1) % n + 1);
        }
    }

    /** A point pulled {@code by} blocks toward the eye (to lay a lighter layer over a darker one). */
    static double toward(double v, double l, double by) {
        return v * (1.0 - by / Math.max(by + 1.0E-3, l));
    }

    /**
     * One lobe of an anime cloud: the deep violet base low, the violet body over it, a lavender light up and to one side and a pale
     * highlight on it, each laid a hair nearer the eye than the one under it.
     */
    public static void lobe(FireMesh.Sink sink, double x, double y, double z, double r, double alpha, int seed) {
        lobe(sink, x, y, z, r, alpha, seed, DEEP, VIOLET, LAVENDER, PALE);
    }

    /** The smoke's colours: a blue-grey base, white body, bright white light and highlight. */
    public static final int[] SMOKE = {0x9FB3D9, 0xE4ECFA, 0xFFFFFF, 0xFFFFFF};

    /** One lobe of a cloud in {@code base}, {@code body}, {@code light} and {@code hi} (a white smoke's, a violet cloud's). */
    public static void lobe(FireMesh.Sink sink, double x, double y, double z, double r, double alpha, int seed, int base, int body, int light,
                            int hi) {
        double l = Math.sqrt(x * x + y * y + z * z);
        if (l < r * 1.2 || alpha < 0.004) {
            return;
        }
        face(x, y, z, F);
        double ux = F[3];
        double uy = F[4];
        double uz = F[5];
        double sx = F[0] * (r(seed, 3) < 0.5 ? -1 : 1);
        double sy = F[1] * (r(seed, 3) < 0.5 ? -1 : 1);
        double sz = F[2] * (r(seed, 3) < 0.5 ? -1 : 1);
        blob(sink, x - ux * r * 0.1, y - uy * r * 0.1, z - uz * r * 0.1, r, 3, base, alpha, seed);
        double t = 0.02;
        blob(sink, toward(x + ux * r * 0.06, l, t), toward(y + uy * r * 0.06, l, t), toward(z + uz * r * 0.06, l, t), r * 0.88, 4, body,
            alpha, seed + 1);
        t = 0.04;
        blob(sink, toward(x + ux * r * 0.22 + sx * r * 0.14, l, t), toward(y + uy * r * 0.22 + sy * r * 0.14, l, t),
            toward(z + uz * r * 0.22 + sz * r * 0.14, l, t), r * 0.58, 3, light, alpha, seed + 2);
        t = 0.06;
        blob(sink, toward(x + ux * r * 0.34 + sx * r * 0.22, l, t), toward(y + uy * r * 0.34 + sy * r * 0.22, l, t),
            toward(z + uz * r * 0.34 + sz * r * 0.22, l, t), r * 0.26, 2, hi, alpha, seed + 3);
    }

    /**
     * An anime cloud billowing out of ({@code x}, {@code y}, {@code z}) along ({@code dx}, {@code dy}, {@code dz}) (unit): {@code n} lobes
     * thrown out and swelling, {@code size} the biggest lobe, {@code reach} how far they go; {@code age} of {@code life} ticks, the lobes
     * shrinking and thinning to nothing as it ends.
     */
    public static void cloud(FireMesh.Sink sink, double x, double y, double z, double dx, double dy, double dz, int n, double size, double reach,
                             double age, double life, int seed) {
        if (age < 0.0 || age > life) {
            return;
        }
        double u = age / life;
        double grow = 1.0 - (1.0 - Math.min(1.0, age / 4.0)) * (1.0 - Math.min(1.0, age / 4.0));
        double shrink = u < 0.55 ? 1.0 : 1.0 - (u - 0.55) / 0.45;
        double[] b = new double[6];
        FireMesh.basis(dx, dy, dz, b);
        for (int i = 0; i < n; i++) {
            double a = Math.PI * 2.0 * r(seed, i + 10);
            double spread = (0.25 + 0.75 * r(seed, i + 20)) * reach * 0.45;
            double on = (0.15 + 0.85 * r(seed, i + 30)) * reach * grow;
            double px = x + dx * on + (b[0] * Math.cos(a) + b[3] * Math.sin(a)) * spread * grow;
            double py = y + dy * on + (b[1] * Math.cos(a) + b[4] * Math.sin(a)) * spread * grow + 0.3 * u;
            double pz = z + dz * on + (b[2] * Math.cos(a) + b[5] * Math.sin(a)) * spread * grow;
            double rr = size * (0.45 + 0.55 * r(seed, i + 40)) * (0.4 + 0.6 * grow) * shrink;
            lobe(sink, px, py, pz, rr, 0.97, seed * 31 + i);
        }
    }

    /**
     * Paint splashes and droplets thrown out of ({@code x}, ...) along ({@code dx}, ...): {@code n} flat blobs in violet and lavender,
     * flung {@code reach} and falling, shrinking as they go.
     */
    public static void droplets(FireMesh.Sink sink, double x, double y, double z, double dx, double dy, double dz, int n, double size, double reach,
                                double age, double life, int seed) {
        if (age < 0.0 || age > life) {
            return;
        }
        double u = age / life;
        double[] b = new double[6];
        FireMesh.basis(dx, dy, dz, b);
        for (int i = 0; i < n; i++) {
            double a = Math.PI * 2.0 * r(seed, i + 50);
            double cone = 0.2 + 0.7 * r(seed, i + 60);
            double v = 0.45 + 0.55 * r(seed, i + 70);
            double out = reach * v * (1.0 - (1.0 - u) * (1.0 - u));
            double ox = dx + (b[0] * Math.cos(a) + b[3] * Math.sin(a)) * cone;
            double oy = dy + (b[1] * Math.cos(a) + b[4] * Math.sin(a)) * cone;
            double oz = dz + (b[2] * Math.cos(a) + b[5] * Math.sin(a)) * cone;
            double fall = 1.6 * u * u;
            double rr = size * (0.3 + 0.7 * r(seed, i + 80)) * (1.0 - 0.7 * u);
            int rgb = i % 3 == 0 ? LAVENDER : i % 3 == 1 ? VIOLET : DEEP;
            blob(sink, x + ox * out, y + oy * out - fall, z + oz * out, rr, 2 + i % 3, rgb, 0.95, seed * 17 + i);
        }
    }

    /**
     * A band of light from A to B, {@code width} across at its widest and pointed at both ends, standing square to the line of sight about
     * its own line: a white core in a lavender body fading to violet at its edges; {@code thorns}: black flame thorns along both edges.
     */
    public static void band(FireMesh.Sink sink, double ax, double ay, double az, double bx, double by, double bz, double width, double alpha,
                            boolean thorns, int seed) {
        double dx = bx - ax;
        double dy = by - ay;
        double dz = bz - az;
        double len = Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (len < 1.0E-3 || alpha < 0.004) {
            return;
        }
        double mx = (ax + bx) * 0.5;
        double my = (ay + by) * 0.5;
        double mz = (az + bz) * 0.5;
        // the side: square to the band and to the line of sight
        double sx = dy * mz - dz * my;
        double sy = dz * mx - dx * mz;
        double sz = dx * my - dy * mx;
        double sl = Math.sqrt(sx * sx + sy * sy + sz * sz);
        if (sl < 1.0E-6) {
            return;
        }
        sx /= sl;
        sy /= sl;
        sz /= sl;
        int steps = 6;
        for (int i = 0; i < steps; i++) {
            double t0 = i / (double) steps;
            double t1 = (i + 1) / (double) steps;
            double w0 = width * Math.sin(Math.PI * t0);
            double w1 = width * Math.sin(Math.PI * t1);
            double px = ax + dx * t0;
            double py = ay + dy * t0;
            double pz = az + dz * t0;
            double qx = ax + dx * t1;
            double qy = ay + dy * t1;
            double qz = az + dz * t1;
            int body = FireMesh.argb(alpha, LAVENDER);
            int edge = FireMesh.argb(alpha * 0.85, VIOLET);
            int core = FireMesh.argb(alpha, CORE);
            for (int side = -1; side <= 1; side += 2) {
                // the body: lavender at the middle out to violet at the edge
                FireMesh.quad(sink, px, py, pz, body, px + sx * w0 * side, py + sy * w0 * side, pz + sz * w0 * side, edge, qx + sx * w1 * side,
                    qy + sy * w1 * side, qz + sz * w1 * side, edge, qx, qy, qz, body);
            }
            // the white core over it, a hair nearer the eye
            double l = Math.sqrt(px * px + py * py + pz * pz);
            double c0 = w0 * 0.38;
            double c1 = w1 * 0.38;
            double e = 1.0 - 0.02 / Math.max(0.03, l);
            FireMesh.quad(sink, (px - sx * c0) * e, (py - sy * c0) * e, (pz - sz * c0) * e, core, (px + sx * c0) * e, (py + sy * c0) * e,
                (pz + sz * c0) * e, core, (qx + sx * c1) * e, (qy + sy * c1) * e, (qz + sz * c1) * e, core, (qx - sx * c1) * e,
                (qy - sy * c1) * e, (qz - sz * c1) * e, core);
        }
        if (!thorns) {
            return;
        }
        int ink = FireMesh.argb(alpha, INK);
        int n = Math.min(28, 8 + (int) (len / Math.max(0.25, width) * 1.2));
        double ux = dx / len;
        double uy = dy / len;
        double uz = dz / len;
        for (int k = 0; k < n; k++) {
            double t = 0.06 + 0.88 * (k + r(seed, k)) / n;
            double side = r(seed, k + 100) < 0.5 ? -1.0 : 1.0;
            double w = width * Math.sin(Math.PI * t);
            double base = Math.max(0.03, len * (0.25 + 0.5 * r(seed, k + 130)) / n);
            double tall = width * (0.35 + 1.1 * r(seed, k + 110) * r(seed, k + 115));
            double lean = (r(seed, k + 120) - 0.65) * tall * 1.2;
            double cx = ax + dx * t + sx * w * side * 0.85;
            double cy = ay + dy * t + sy * w * side * 0.85;
            double cz = az + dz * t + sz * w * side * 0.85;
            P[0] = cx - ux * base * 0.5;
            P[1] = cy - uy * base * 0.5;
            P[2] = cz - uz * base * 0.5;
            P[3] = cx + ux * base * 0.5;
            P[4] = cy + uy * base * 0.5;
            P[5] = cz + uz * base * 0.5;
            P[6] = cx + sx * tall * side + ux * lean;
            P[7] = cy + sy * tall * side + uy * lean;
            P[8] = cz + sz * tall * side + uz * lean;
            C[0] = ink;
            C[1] = ink;
            C[2] = ink;
            FireMesh.tri(sink, P, C, 0, 1, 2);
        }
    }

    /**
     * A sweep of {@code n} bands curving round ({@code x}, {@code y}, {@code z}) about the axis ({@code ax}, {@code ay}, {@code az}) (unit):
     * from {@code start} through {@code sweep} radians, {@code radius} out, the bands stacked along the axis {@code spacing} apart; it opens
     * along its sweep as {@code age} runs and fades by {@code life}.
     */
    public static void sweep(FireMesh.Sink sink, double x, double y, double z, double ax, double ay, double az, double start, double sweep,
                             double radius, int n, double spacing, double width, double age, double life, boolean thorns, int seed) {
        if (age < 0.0 || age > life) {
            return;
        }
        double u = age / life;
        double open = Math.min(1.0, 0.35 + age / 3.0);
        double alpha = u < 0.6 ? 1.0 : 1.0 - (u - 0.6) / 0.4;
        double[] b = new double[6];
        FireMesh.basis(ax, ay, az, b);
        for (int k = 0; k < n; k++) {
            double off = (k - (n - 1) * 0.5) * spacing + (r(seed, k) - 0.5) * spacing * 0.6;
            double rr = radius * (0.85 + 0.3 * r(seed, k + 20));
            double s0 = start + sweep * 0.1 * r(seed, k + 30);
            double s1 = s0 + sweep * open * (0.7 + 0.3 * r(seed, k + 40));
            int segs = 4;
            for (int i = 0; i < segs; i++) {
                double a0 = s0 + (s1 - s0) * i / segs;
                double a1 = s0 + (s1 - s0) * (i + 1) / segs;
                double p0x = x + (b[0] * Math.cos(a0) + b[3] * Math.sin(a0)) * rr + ax * off;
                double p0y = y + (b[1] * Math.cos(a0) + b[4] * Math.sin(a0)) * rr + ay * off;
                double p0z = z + (b[2] * Math.cos(a0) + b[5] * Math.sin(a0)) * rr + az * off;
                double p1x = x + (b[0] * Math.cos(a1) + b[3] * Math.sin(a1)) * rr + ax * off;
                double p1y = y + (b[1] * Math.cos(a1) + b[4] * Math.sin(a1)) * rr + ay * off;
                double p1z = z + (b[2] * Math.cos(a1) + b[5] * Math.sin(a1)) * rr + az * off;
                double w = width * (0.6 + 0.4 * r(seed, k + 50)) * Math.sin(Math.PI * (i + 0.5) / segs);
                band(sink, p0x, p0y, p0z, p1x, p1y, p1z, w, alpha, thorns && i % 2 == 0, seed * 7 + k * 5 + i);
            }
        }
    }

    /**
     * The tunnel of black flame a heavy thrust drives through from ({@code x}, ...) along ({@code dx}, ...) (unit): a black tube
     * {@code length} long and {@code radius} round, ragged at its rim, violet lightning racing over its skin, spikes of light shooting out of
     * its far end; it is punched out as {@code age} runs and burns away by {@code life}.
     */
    public static void tunnel(FireMesh.Sink sink, double x, double y, double z, double dx, double dy, double dz, double length, double radius,
                              double age, double life, int seed) {
        if (age < 0.0 || age > life) {
            return;
        }
        double u = age / life;
        double run = length * Math.min(1.0, 0.25 + age / 3.0);
        double alpha = u < 0.55 ? 0.95 : 0.95 * (1.0 - (u - 0.55) / 0.45);
        double rr = radius * (0.7 + 0.3 * Math.min(1.0, age / 2.0));
        int ink = INK;
        FireMesh.tube(sink, x, y, z, x + dx * run, y + dy * run, z + dz * run, rr * 0.85, rr, ink, ink, NIGHT, 0.5, alpha, 0.12, age, seed);
        double[] b = new double[6];
        FireMesh.basis(dx, dy, dz, b);
        // the ragged black rim at its mouth, and violet lightning racing all over its skin
        FireMesh.ring(sink, x, y, z, dx, dy, dz, rr * 1.15, rr * 0.5, -rr * 0.3, NIGHT, alpha * 0.9);
        for (int k = 0; k < 18; k++) {
            double a = Math.PI * 2.0 * (k + r(seed, k)) / 18;
            double ox = b[0] * Math.cos(a) + b[3] * Math.sin(a);
            double oy = b[1] * Math.cos(a) + b[4] * Math.sin(a);
            double oz = b[2] * Math.cos(a) + b[5] * Math.sin(a);
            double from = run * 0.08 * r(seed, k + 20);
            double to = run * (0.55 + 0.45 * r(seed, k + 30));
            double sr = rr * (1.02 + 0.06 * r(seed, k + 35));
            AwakenedArt.crackle(sink, x + ox * sr + dx * from, y + oy * sr + dy * from, z + oz * sr + dz * from, x + ox * sr + dx * to,
                y + oy * sr + dy * to, z + oz * sr + dz * to, 16, 0.55, 0.045, k % 3 == 0 ? WHITE : PALE, VIOLET, alpha,
                seed * 13 + k + (int) age * 7);
        }
        // spikes of light shot out of its far end
        for (int k = 0; k < 6; k++) {
            double a = Math.PI * 2.0 * r(seed, k + 40);
            double off = rr * 0.6 * r(seed, k + 50);
            double ox = (b[0] * Math.cos(a) + b[3] * Math.sin(a)) * off;
            double oy = (b[1] * Math.cos(a) + b[4] * Math.sin(a)) * off;
            double oz = (b[2] * Math.cos(a) + b[5] * Math.sin(a)) * off;
            double ex = x + dx * run + ox;
            double ey = y + dy * run + oy;
            double ez = z + dz * run + oz;
            double sl = radius * (1.5 + 1.5 * r(seed, k + 60));
            band(sink, ex, ey, ez, ex + dx * sl, ey + dy * sl, ez + dz * sl, radius * 0.22, alpha, false, seed + k);
        }
    }

    /** A white-hot flash where a blow lands: a burst of white over the body struck and a four-pointed glint. */
    public static void flash(FireMesh.Sink sink, double x, double y, double z, double size, double age, int seed) {
        if (age < 0.0 || age > 5.0) {
            return;
        }
        double f = 1.0 - age / 5.0;
        blob(sink, x, y, z, size * (0.7 + 0.3 * f), 5, WHITE, 0.95 * f, seed);
        face(x, y, z, F);
        double gl = size * 1.6 * f;
        for (int k = 0; k < 2; k++) {
            double vx = k == 0 ? F[0] : F[3];
            double vy = k == 0 ? F[1] : F[4];
            double vz = k == 0 ? F[2] : F[5];
            band(sink, x - vx * gl, y - vy * gl, z - vz * gl, x + vx * gl, y + vy * gl, z + vz * gl, size * 0.12, f, false, seed + k);
        }
    }
    /**
     * A sheet of {@code n} bands shot along ({@code dx}, ...) (unit) through ({@code x}, ...), side by side along ({@code sx}, ...) (unit)
     * {@code spacing} apart: each starts a little behind the point, races on past it {@code length} and fades by {@code life}.
     */
    public static void sheet(FireMesh.Sink sink, double x, double y, double z, double dx, double dy, double dz, double sx, double sy, double sz,
                             int n, double spacing, double length, double width, double age, double life, boolean thorns, int seed) {
        if (age < 0.0 || age > life) {
            return;
        }
        double u = age / life;
        double alpha = u < 0.55 ? 1.0 : 1.0 - (u - 0.55) / 0.45;
        double go = 1.0 - (1.0 - Math.min(1.0, age / 5.0)) * (1.0 - Math.min(1.0, age / 5.0));
        for (int k = 0; k < n; k++) {
            double o = (k - (n - 1) * 0.5) * spacing + (r(seed, k) - 0.5) * spacing * 0.7;
            double start = -1.3 + 2.2 * go + (r(seed, k + 10) - 0.5) * 0.8;
            double len = length * (0.6 + 0.5 * r(seed, k + 20));
            double ax = x + dx * start + sx * o;
            double ay = y + dy * start + sy * o;
            double az = z + dz * start + sz * o;
            double w = width * (0.55 + 0.6 * r(seed, k + 30));
            band(sink, ax, ay, az, ax + dx * len, ay + dy * len, az + dz * len, w, alpha, thorns, seed * 11 + k);
        }
    }
    public static final int RED = 0xFF2A3D;
    public static final int CRIMSON = 0xA8081E;
    public static final int GOLD = 0xFFCF43;
    public static final int AMBER = 0xFF8A1E;

    /**
     * A pointed spike from A to B ({@code width} at its widest, a third of the way along, square to the line of sight): {@code fill}
     * in its middle out to {@code edge} at its outline (a violet bullet of the finger pistol, a red hook's barb, a black flame's tongue).
     */
    public static void spike(FireMesh.Sink sink, double ax, double ay, double az, double bx, double by, double bz, double width, int fill, int edge,
                             double alpha) {
        double dx = bx - ax;
        double dy = by - ay;
        double dz = bz - az;
        double len = Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (len < 1.0E-3 || alpha < 0.004) {
            return;
        }
        double mx = (ax + bx) * 0.5;
        double my = (ay + by) * 0.5;
        double mz = (az + bz) * 0.5;
        double sx = dy * mz - dz * my;
        double sy = dz * mx - dx * mz;
        double sz = dx * my - dy * mx;
        double sl = Math.sqrt(sx * sx + sy * sy + sz * sz);
        if (sl < 1.0E-6) {
            return;
        }
        sx /= sl;
        sy /= sl;
        sz /= sl;
        double wx = ax + dx * 0.33;
        double wy = ay + dy * 0.33;
        double wz = az + dz * 0.33;
        int f = FireMesh.argb(alpha, fill);
        int e = FireMesh.argb(alpha, edge);
        for (int side = -1; side <= 1; side += 2) {
            double ex = wx + sx * width * side;
            double ey = wy + sy * width * side;
            double ez = wz + sz * width * side;
            FireMesh.quad(sink, ax, ay, az, e, ex, ey, ez, e, wx, wy, wz, f, ax, ay, az, e);
            FireMesh.quad(sink, wx, wy, wz, f, ex, ey, ez, e, bx, by, bz, e, bx, by, bz, e);
        }
    }

    /**
     * A hooked curl of red flame at ({@code x}, ...): a curved pointed stroke {@code size} long bending round, flying out along
     * ({@code dx}, ...) as {@code age} runs (the finger pistol's red curls), fading by {@code life}.
     */
    public static void curl(FireMesh.Sink sink, double x, double y, double z, double dx, double dy, double dz, double size, double age, double life,
                            int seed) {
        if (age < 0.0 || age > life) {
            return;
        }
        double u = age / life;
        double alpha = 1.0 - u * u;
        face(x, y, z, F);
        double turn = (r(seed, 1) < 0.5 ? -1 : 1) * (1.6 + 1.2 * r(seed, 2));
        double a0 = Math.PI * 2.0 * r(seed, 3);
        double out = size * 0.8 * Math.min(1.0, age / 3.0);
        double cx = x + dx * out;
        double cy = y + dy * out;
        double cz = z + dz * out;
        int segs = 5;
        double rad = size * 0.45;
        for (int i = 0; i < segs; i++) {
            double t0 = i / (double) segs;
            double t1 = (i + 1) / (double) segs;
            double b0 = a0 + turn * t0;
            double b1 = a0 + turn * t1;
            double r0 = rad * (1.0 - 0.35 * t0);
            double r1 = rad * (1.0 - 0.35 * t1);
            double p0x = cx + (F[0] * Math.cos(b0) + F[3] * Math.sin(b0)) * r0;
            double p0y = cy + (F[1] * Math.cos(b0) + F[4] * Math.sin(b0)) * r0;
            double p0z = cz + (F[2] * Math.cos(b0) + F[5] * Math.sin(b0)) * r0;
            double p1x = cx + (F[0] * Math.cos(b1) + F[3] * Math.sin(b1)) * r1;
            double p1y = cy + (F[1] * Math.cos(b1) + F[4] * Math.sin(b1)) * r1;
            double p1z = cz + (F[2] * Math.cos(b1) + F[5] * Math.sin(b1)) * r1;
            double w = size * 0.09 * (1.0 - t0);
            spike(sink, p0x, p0y, p0z, p1x, p1y, p1z, w, RED, CRIMSON, alpha);
        }
    }

    /** A blot of black flame splashed over ({@code x}, ...): a jagged ink star, {@code size} across, with red spikes thrust out of it. */
    public static void blot(FireMesh.Sink sink, double x, double y, double z, double size, double age, double life, int seed) {
        if (age < 0.0 || age > life) {
            return;
        }
        double u = age / life;
        double alpha = u < 0.5 ? 0.97 : 0.97 * (1.0 - (u - 0.5) / 0.5);
        double grow = Math.min(1.0, 0.4 + age / 3.0);
        face(x, y, z, F);
        int n = 14;
        for (int i = 0; i < n; i++) {
            double a = Math.PI * 2.0 * (i + r(seed, i)) / n;
            double len = size * grow * (0.6 + 0.9 * r(seed, i + 20));
            double ex = x + (F[0] * Math.cos(a) + F[3] * Math.sin(a)) * len;
            double ey = y + (F[1] * Math.cos(a) + F[4] * Math.sin(a)) * len;
            double ez = z + (F[2] * Math.cos(a) + F[5] * Math.sin(a)) * len;
            spike(sink, x, y, z, ex, ey, ez, size * 0.28 * grow, INK, INK, alpha);
        }
        blob(sink, x, y, z, size * 0.55 * grow, 6, INK, alpha, seed);
        for (int i = 0; i < 6; i++) {
            double a = Math.PI * 2.0 * r(seed, i + 40);
            double len = size * grow * (1.1 + 0.9 * r(seed, i + 50));
            double ex = x + (F[0] * Math.cos(a) + F[3] * Math.sin(a)) * len;
            double ey = y + (F[1] * Math.cos(a) + F[4] * Math.sin(a)) * len;
            double ez = z + (F[2] * Math.cos(a) + F[5] * Math.sin(a)) * len;
            spike(sink, x + (ex - x) * 0.4, y + (ey - y) * 0.4, z + (ez - z) * 0.4, ex, ey, ez, size * 0.07, RED, CRIMSON, alpha);
        }
    }

    /** Red splatter thrown out of ({@code x}, ...): flat red blobs and red barbs flung out and falling. */
    public static void splatter(FireMesh.Sink sink, double x, double y, double z, int n, double size, double reach, double age, double life,
                                int seed) {
        if (age < 0.0 || age > life) {
            return;
        }
        double u = age / life;
        double out = reach * (1.0 - (1.0 - u) * (1.0 - u));
        for (int i = 0; i < n; i++) {
            double a = Math.PI * 2.0 * r(seed, i);
            double e = (r(seed, i + 10) - 0.35) * 1.6;
            double vx = Math.cos(a) * Math.cos(e);
            double vy = Math.sin(e);
            double vz = Math.sin(a) * Math.cos(e);
            double d = out * (0.4 + 0.6 * r(seed, i + 20));
            double px = x + vx * d;
            double py = y + vy * d - 1.2 * u * u;
            double pz = z + vz * d;
            double rr = size * (0.3 + 0.7 * r(seed, i + 30)) * (1.0 - 0.6 * u);
            if (i % 2 == 0) {
                blob(sink, px, py, pz, rr, 2 + i % 3, i % 4 == 0 ? CRIMSON : RED, 1.0 - u * u, seed + i);
            } else {
                spike(sink, px - vx * rr * 2.0, py - vy * rr * 2.0, pz - vz * rr * 2.0, px + vx * rr * 1.5, py + vy * rr * 1.5, pz + vz * rr * 1.5,
                    rr * 0.4, RED, CRIMSON, 1.0 - u * u);
            }
        }
    }
    public static final int PINK = 0xF4B4FF;
    public static final int ORCHID = 0xC77BEF;
    public static final int CYAN = 0x7FE6FF;
    public static final int ICE = 0xD8F7FF;

    /** A thick zigzag of red lightning outlined in black flame from A to B (the sonic burst's), new every few ticks. */
    public static void zigzag(FireMesh.Sink sink, double ax, double ay, double az, double bx, double by, double bz, double width, double alpha,
                              int seed) {
        AwakenedArt.crackle(sink, ax, ay, az, bx, by, bz, 7, 0.7, width * 2.4, INK, INK, alpha, seed);
        double l = Math.sqrt(ax * ax + ay * ay + az * az);
        double e = 1.0 - 0.03 / Math.max(0.05, l);
        AwakenedArt.crackle(sink, ax * e, ay * e, az * e, bx * e, by * e, bz * e, 7, 0.7, width, RED, RED, alpha, seed);
    }

    /**
     * A great flower of pink light flashed open over ({@code x}, ...): petals in pink and orchid with lighter hearts, {@code size}
     * across, gone in a few ticks (the sonic burst's first moment).
     */
    public static void petals(FireMesh.Sink sink, double x, double y, double z, double size, double age, int seed) {
        if (age < 0.0 || age > 6.0) {
            return;
        }
        double f = age < 2.0 ? 1.0 : 1.0 - (age - 2.0) / 4.0;
        double grow = 0.6 + 0.4 * Math.min(1.0, age / 2.0);
        face(x, y, z, F);
        int n = 6;
        double l = Math.sqrt(x * x + y * y + z * z);
        for (int i = 0; i < n; i++) {
            double a = Math.PI * 2.0 * (i + r(seed, i) * 0.4) / n;
            double off = size * 0.45 * grow;
            double px = x + (F[0] * Math.cos(a) + F[3] * Math.sin(a)) * off;
            double py = y + (F[1] * Math.cos(a) + F[4] * Math.sin(a)) * off;
            double pz = z + (F[2] * Math.cos(a) + F[5] * Math.sin(a)) * off;
            blob(sink, px, py, pz, size * 0.42 * grow, 2, ORCHID, 0.85 * f, seed + i);
            blob(sink, toward(px, l, 0.02), toward(py, l, 0.02), toward(pz, l, 0.02), size * 0.32 * grow, 2, PINK, 0.85 * f, seed + i + 20);
        }
        blob(sink, toward(x, l, 0.04), toward(y, l, 0.04), toward(z, l, 0.04), size * 0.35 * grow, 5, WHITE, 0.95 * f, seed + 40);
    }
    public static final int YELLOW = 0xFFE24A;
    public static final int SUN = 0xFFF6B8;
    public static final int SMEAR = 0x3A3B4A;

    /**
     * A flat star of flame bursting at ({@code x}, ...): {@code n} sharp spikes radiating at their own lengths, {@code fill} at their
     * hearts and {@code edge} at their tips, a disc of {@code heart} over the middle; grown and gone over {@code life} ticks.
     */
    public static void star(FireMesh.Sink sink, double x, double y, double z, double size, int n, int fill, int edge, int heart, double age,
                            double life, int seed) {
        if (age < 0.0 || age > life) {
            return;
        }
        double u = age / life;
        double alpha = u < 0.5 ? 1.0 : 1.0 - (u - 0.5) / 0.5;
        double grow = Math.min(1.0, 0.35 + age / 2.5);
        face(x, y, z, F);
        for (int i = 0; i < n; i++) {
            double a = Math.PI * 2.0 * (i + r(seed, i) * 0.6) / n;
            double len = size * grow * (0.55 + 0.9 * r(seed, i + 20));
            double ex = x + (F[0] * Math.cos(a) + F[3] * Math.sin(a)) * len;
            double ey = y + (F[1] * Math.cos(a) + F[4] * Math.sin(a)) * len;
            double ez = z + (F[2] * Math.cos(a) + F[5] * Math.sin(a)) * len;
            spike(sink, x, y, z, ex, ey, ez, size * grow * (0.12 + 0.1 * r(seed, i + 30)), fill, edge, alpha);
        }
        double l = Math.sqrt(x * x + y * y + z * z);
        blob(sink, toward(x, l, 0.03), toward(y, l, 0.03), toward(z, l, 0.03), size * grow * 0.38, 5, heart, alpha, seed + 50);
    }

    /** A red cross flashed where a blow from every side lands ({@code age} of 6 ticks). */
    public static void cross(FireMesh.Sink sink, double x, double y, double z, double size, double age, int seed) {
        if (age < 0.0 || age > 6.0) {
            return;
        }
        double f = 1.0 - age / 6.0;
        face(x, y, z, F);
        double a = Math.PI * 0.25 + (r(seed, 1) - 0.5) * 0.5;
        for (int k = 0; k < 2; k++) {
            double t = a + k * Math.PI * 0.5;
            double vx = F[0] * Math.cos(t) + F[3] * Math.sin(t);
            double vy = F[1] * Math.cos(t) + F[4] * Math.sin(t);
            double vz = F[2] * Math.cos(t) + F[5] * Math.sin(t);
            spike(sink, x - vx * size, y - vy * size, z - vz * size, x + vx * size, y + vy * size, z + vz * size, size * 0.13, RED, CRIMSON, f);
        }
    }

    /** A dark smudge of a body moving too fast to be seen, at ({@code x}, ...) smeared along ({@code dx}, ...), {@code size} tall. */
    public static void smudge(FireMesh.Sink sink, double x, double y, double z, double dx, double dy, double dz, double size, double age, double life,
                              int seed) {
        if (age < 0.0 || age > life) {
            return;
        }
        double f = (1.0 - age / life) * 0.75;
        for (int k = 0; k < 6; k++) {
            double h = (r(seed, k) - 0.5) * size;
            double side = (r(seed, k + 10) - 0.5) * size * 0.4;
            double len = size * (0.6 + 0.8 * r(seed, k + 20));
            double px = x - dz * side;
            double py = y + h;
            double pz = z + dx * side;
            spike(sink, px + dx * len * 0.3, py + dy * len * 0.3, pz + dz * len * 0.3, px - dx * len, py - dy * len, pz - dz * len,
                size * 0.14, k % 2 == 0 ? INK : SMEAR, NIGHT, f);
        }
    }

    /**
     * A great arching splash of lavender thrown up round ({@code x}, ...) (its ground): cloud lobes standing in an arch {@code radius} round,
     * rising and spreading as {@code age} runs, golden needles shooting up inside it; gone by {@code life}.
     */
    public static void dome(FireMesh.Sink sink, double x, double y, double z, double radius, double age, double life, int seed) {
        if (age < 0.0 || age > life) {
            return;
        }
        double u = age / life;
        double grow = 1.0 - (1.0 - Math.min(1.0, age / 6.0)) * (1.0 - Math.min(1.0, age / 6.0));
        double shrink = u < 0.6 ? 1.0 : 1.0 - (u - 0.6) / 0.4;
        int n = 16;
        for (int i = 0; i < n; i++) {
            double a = Math.PI * 2.0 * (i + r(seed, i) * 0.5) / n;
            double e = Math.PI * 0.5 * (0.1 + 0.8 * r(seed, i + 10));
            double rr = radius * grow * (0.85 + 0.25 * r(seed, i + 20));
            double px = x + Math.cos(a) * Math.cos(e) * rr;
            double py = y + Math.sin(e) * rr * 1.1;
            double pz = z + Math.sin(a) * Math.cos(e) * rr;
            lobe(sink, px, py, pz, radius * (0.2 + 0.12 * r(seed, i + 30)) * (0.5 + 0.5 * grow) * shrink, 0.96, seed * 7 + i, VIOLET, LAVENDER,
                PALE, WHITE);
        }
        if (u < 0.7) {
            double f = 1.0 - u / 0.7;
            for (int i = 0; i < 18; i++) {
                double a = Math.PI * 2.0 * r(seed, i + 40);
                double d = radius * 0.7 * Math.sqrt(r(seed, i + 50));
                double h0 = 0.1 + radius * 0.5 * grow * r(seed, i + 60);
                double h1 = h0 + 0.8 + radius * 0.5 * r(seed, i + 70);
                double px = x + Math.cos(a) * d;
                double pz = z + Math.sin(a) * d;
                spike(sink, px, y + h1, pz, px, y + h0, pz, 0.05, SUN, GOLD, f);
            }
        }
    }

    /** Ticks a change's cloud of smoke lasts. */
    public static final double SMOKE_LIFE = 18.0;

    /**
     * The cloud of white smoke a form changes inside ({@code x}, {@code y}, {@code z}: the feet; {@code height} the taller body's): it bursts
     * out dense enough to hide the body whole for the first ticks (the change made inside it), billows out and thins away.
     */
    public static void smoke(FireMesh.Sink sink, double x, double y, double z, double height, double age, int seed) {
        if (age < 0.0 || age > SMOKE_LIFE) {
            return;
        }
        double u = age / SMOKE_LIFE;
        double burst = 1.0 - (1.0 - Math.min(1.0, age / 3.0)) * (1.0 - Math.min(1.0, age / 3.0));
        double shrink = u < 0.45 ? 1.0 : 1.0 - (u - 0.45) / 0.55;
        int n = 22;
        for (int i = 0; i < n; i++) {
            double a = Math.PI * 2.0 * (i + r(seed, i)) / n;
            double h = height * (0.08 + 0.92 * r(seed, i + 10));
            double out = (0.35 + 0.55 * r(seed, i + 20)) * (0.6 + 0.4 * burst) + 0.9 * u;
            double size = (0.75 + 0.55 * r(seed, i + 30)) * (0.55 + 0.45 * burst) * shrink * (0.8 + 0.25 * height / 3.0);
            lobe(sink, x + Math.cos(a) * out, y + h + 0.4 * u, z + Math.sin(a) * out, size, 0.97, seed * 29 + i, SMOKE[0], SMOKE[1], SMOKE[2],
                SMOKE[3]);
        }
        // a heart of smoke over the body's middle, so nothing shows through while the change is made
        if (age < 9.0) {
            double f = 1.0 - age / 9.0;
            for (int k = 0; k < 3; k++) {
                lobe(sink, x + (r(seed, k + 50) - 0.5) * 0.4, y + height * (0.25 + 0.3 * k), z + (r(seed, k + 60) - 0.5) * 0.4,
                    (0.9 + 0.3 * k * 0.5) * (0.6 + 0.4 * f), 0.97, seed * 37 + k, SMOKE[0], SMOKE[1], SMOKE[2], SMOKE[3]);
            }
        }
    }

    /**
     * A claw scratch of purple flame torn from A to B ({@code ux}, ... the side its licks of flame rise to): it rips across in its first two
     * ticks, a deep violet glow round a violet stroke with a pale heart, pointed at both ends and widest near its start, licks of flame
     * curling off its edge and embers drifting from it; it burns down and thins away over {@code life}.
     */
    public static void scratch(FireMesh.Sink sink, double ax, double ay, double az, double bx, double by, double bz, double ux, double uy,
                               double uz, double width, double age, double life, int seed) {
        if (age < 0.0 || age > life) {
            return;
        }
        double drawn = Math.min(1.0, age / 2.0);
        double u = age / life;
        double fade = u < 0.45 ? 1.0 : 1.0 - (u - 0.45) / 0.55;
        double ex = ax + (bx - ax) * drawn;
        double ey = ay + (by - ay) * drawn;
        double ez = az + (bz - az) * drawn;
        double w = width * (0.55 + 0.45 * fade);
        DemiseArt.line(sink, ax, ay, az, ex, ey, ez, ux, uy, uz, 0.06, w * 3.2, DEEP, NIGHT, 0.55 * fade);
        DemiseArt.line(sink, ax, ay, az, ex, ey, ez, ux, uy, uz, 0.06, w * 1.7, VIOLET, DEEP, 0.97 * fade);
        DemiseArt.line(sink, ax, ay, az, ex, ey, ez, ux, uy, uz, 0.06, w * 0.7, PALE, LAVENDER, fade);
        double dx = ex - ax;
        double dy = ey - ay;
        double dz = ez - az;
        double len = Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (len < 0.05) {
            return;
        }
        // licks of flame off its edge, flickering up and dying as their cycle runs
        for (int k = 0; k < 4; k++) {
            double t = 0.15 + 0.7 * (k + r(seed, k)) / 4.0;
            double phase = ((age * 0.35 + r(seed, k + 10)) % 1.0);
            double lift = 0.45 * 4.0 * t * (1.0 - t) * 0.06 * len;
            double px = ax + dx * t + ux * (w * 0.6 + lift);
            double py = ay + dy * t + uy * (w * 0.6 + lift);
            double pz = az + dz * t + uz * (w * 0.6 + lift);
            double h = (0.18 + 0.2 * r(seed, k + 20)) * (1.0 - phase) * fade;
            if (h < 0.02) {
                continue;
            }
            spike(sink, px, py, pz, px + ux * h + dx / len * h * 0.4, py + uy * h + dy / len * h * 0.4, pz + uz * h + dz / len * h * 0.4,
                w * 0.9, k % 2 == 0 ? VIOLET : LAVENDER, DEEP, 0.9 * fade);
        }
        for (int k = 0; k < 5; k++) {
            double t = r(seed, k + 30);
            double rise = (age * 0.05 + r(seed, k + 40)) % 0.6;
            FireMesh.streak(sink, ax + dx * t + ux * (0.1 + rise), ay + dy * t + uy * (0.1 + rise) + rise * 0.4, az + dz * t + uz * (0.1 + rise),
                ux, uy + 0.5, uz, 0.12, 0.025, k % 2 == 0 ? LAVENDER : PALE, 0.85 * fade * (1.0 - rise / 0.6));
        }
    }
}
