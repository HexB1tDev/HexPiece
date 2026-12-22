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
 * The cel-shaded shapes of Heaven's Demise and of the leopard's changes: clouds in flat bands of violet (a deep base, a violet body, a
 * lavender light and a pale highlight), pointed spikes, red crosses and stars of a blow, the white smoke a form is swapped inside.
 * Positions relative to the eye (FireMesh's convention); the flat shapes stand square to the line of sight at their place in the world.
 * Pure: the tests count what each draws.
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

}
