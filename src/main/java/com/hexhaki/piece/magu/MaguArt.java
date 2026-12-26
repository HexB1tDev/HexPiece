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
 * flies is a real fist (knuckles, fingers folded, a thumb across them), what is thrown is liquid (streams that follow their own arcs, neck
 * and break up, {@link #gush}), what lies on the ground takes the ground's shape and crusts over ({@link #pool}), and its smoke is a ragged
 * veil that rolls out and wisps that climb, never a ball. Pure: every point relative to the eye, every quad into a {@link FireMesh.Sink}, so
 * the previews draw it exactly as the game does; alpha blended and depth tested (client/magu/MaguFx), never additive; no allocation a frame.
 */
public final class MaguArt {
    private MaguArt() {
    }

    /** Magma by heat: black crust, dark red-brown crust, deep red, red, red-orange, orange, yellow-orange, yellow-white. */
    public static final int[] MAGMA = {0x120604, 0x2E0C06, 0x6A1406, 0xB0220A, 0xE04A10, 0xFF7A1A, 0xFFB43A, 0xFFF0A8};
    public static final int GLOW = 0xFF6A14;
    static final int SOOT = 0x1B1210;
    static final int SMOKE = 0x3A2C28;
    static final int SMOKE_LIGHT = 0x5E4C45;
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

    private static double rand(int seed, int i) {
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

    // ------------------------------------------------------------------------------------------------------ a frame, a block, a plate

    /** The frame something solid is built in: its middle, ahead, up and right (unit), its scale. */
    private static final double[] F = new double[13];

    private static void frame(double x, double y, double z, double ux, double uy, double uz, double scale) {
        // right is level whichever way it looks; looking straight up or down, it is the world's x
        double rx = -uz;
        double rz = ux;
        double l = Math.sqrt(rx * rx + rz * rz);
        if (l < 1.0E-4) {
            rx = 1.0;
            rz = 0.0;
            l = 1.0;
        }
        rx /= l;
        rz /= l;
        F[0] = x;
        F[1] = y;
        F[2] = z;
        F[3] = ux;
        F[4] = uy;
        F[5] = uz;
        F[6] = -rz * uy;
        F[7] = rz * ux - rx * uz;
        F[8] = rx * uy;
        F[9] = rx;
        F[10] = 0.0;
        F[11] = rz;
        F[12] = scale;
    }

    private static final double[] C = new double[24 * 3];
    private static final double[] G = new double[12];
    private static final double[] HALF = new double[3];
    private static final double[] MID = new double[3];

    /** The point ({@code a}, {@code u}, {@code r}) of the frame (ahead, up, right) as {@code out}'s {@code k}th. */
    private static void at(double a, double u, double r, double[] out, int k) {
        double s = F[12];
        out[k * 3] = F[0] + (F[3] * a + F[6] * u + F[9] * r) * s;
        out[k * 3 + 1] = F[1] + (F[4] * a + F[7] * u + F[10] * r) * s;
        out[k * 3 + 2] = F[2] + (F[5] * a + F[8] * u + F[11] * r) * s;
    }

    private static void four(FireMesh.Sink sink, double[] p, int a, int b, int c, int d, int ca, int cb, int cc, int cd) {
        FireMesh.quad(sink, p[a * 3], p[a * 3 + 1], p[a * 3 + 2], ca, p[b * 3], p[b * 3 + 1], p[b * 3 + 2], cb, p[c * 3], p[c * 3 + 1], p[c * 3 + 2], cc,
            p[d * 3], p[d * 3 + 1], p[d * 3 + 2], cd);
    }

    /**
     * A block of magma in the frame, its middle at ({@code a}, {@code u}, {@code r}), its halves {@code ha}, {@code hu}, {@code hr}, its edges
     * cut off by {@code cut}: the cut edges glow (the seams between fingers and knuckles), the crust on its faces is cracked into plates.
     */
    private static void block(FireMesh.Sink sink, double a, double u, double r, double ha, double hu, double hr, double cut, double heat, double crust, int seed) {
        MID[0] = a;
        MID[1] = u;
        MID[2] = r;
        HALF[0] = ha;
        HALF[1] = hu;
        HALF[2] = hr;
        // each corner three times: drawn in along two of the three ways, so it lies on one face
        for (int k = 0; k < 8; k++) {
            for (int f = 0; f < 3; f++) {
                double pa = MID[0] + ((k & 1) == 0 ? -1 : 1) * (HALF[0] - (f == 0 ? 0.0 : cut));
                double pu = MID[1] + ((k & 2) == 0 ? -1 : 1) * (HALF[1] - (f == 1 ? 0.0 : cut));
                double pr = MID[2] + ((k & 4) == 0 ? -1 : 1) * (HALF[2] - (f == 2 ? 0.0 : cut));
                at(pa, pu, pr, C, k * 3 + f);
            }
        }
        for (int f = 0; f < 3; f++) {
            int s = 1 << f;
            int p = 1 << (f + 1) % 3;
            int q = 1 << (f + 2) % 3;
            for (int side = 0; side < 2; side++) {
                int o = side * s;
                double light = f == 1 ? side == 1 ? 0.1 : -0.14 : f == 0 && side == 1 ? 0.06 : 0.0;
                int one = 0xFF000000 | melt(heat + 0.22 + 0.3 * (rand(seed, f * 2 + side) - 0.5));
                int two = 0xFF000000 | melt(heat + 0.02);
                four(sink, C, o * 3 + f, (o | p) * 3 + f, (o | p | q) * 3 + f, (o | q) * 3 + f, one, two, one, two);
                plates(sink, f, side == 1 ? 1.0 : -1.0, cut, light, crust, seed + 31 * f + 11 * side);
            }
            // the four edges along this way
            for (int e = 0; e < 4; e++) {
                int c = ((e & 1) == 0 ? 0 : p) | ((e & 2) == 0 ? 0 : q);
                int fp = (f + 1) % 3;
                int fq = (f + 2) % 3;
                // lit from above, darker underneath, hotter at one end than the other
                double faces = (fp == 1 ? (c & 2) == 0 ? -1 : 1 : 0) + (fq == 1 ? (c & 2) == 0 ? -1 : 1 : 0);
                int near = 0xFF000000 | melt(heat - 0.2 + 0.13 * faces + 0.22 * (rand(seed, 20 + f * 4 + e) - 0.5));
                int far = 0xFF000000 | melt(heat - 0.2 + 0.13 * faces + 0.22 * (rand(seed, 40 + f * 4 + e) - 0.5));
                four(sink, C, c * 3 + fp, (c | s) * 3 + fp, (c | s) * 3 + fq, c * 3 + fq, near, far, far, near);
            }
        }
        for (int k = 0; k < 8; k++) {
            int corner = 0xFF000000 | melt(heat - 0.2 + ((k & 2) == 0 ? -0.1 : 0.1));
            four(sink, C, k * 3, k * 3 + 1, k * 3 + 2, k * 3 + 2, corner, corner, corner, corner);
        }
    }

    private static final double[] HEX = new double[3];
    private static final double[] Q = new double[8 * 3];

    /**
     * The crust lying on the last block's face {@code f} ({@code sign} its side), cracked into plates with ragged corners: the melt glows in
     * the cracks between them, and here and there where one is gone.
     */
    private static void plates(FireMesh.Sink sink, int f, double sign, double cut, double light, double crust, int seed) {
        int p = (f + 1) % 3;
        int q = (f + 2) % 3;
        double hp = HALF[p] - cut * 0.7;
        double hq = HALF[q] - cut * 0.7;
        int np = Math.max(1, Math.min(3, (int) Math.round(hp / 0.2)));
        int nq = Math.max(1, Math.min(3, (int) Math.round(hq / 0.2)));
        for (int i = 0; i < np; i++) {
            for (int j = 0; j < nq; j++) {
                int s = seed + 7 * i + 3 * j;
                if (rand(s, 5) > crust) {
                    continue;
                }
                for (int c = 0; c < 4; c++) {
                    int gi = i + (c == 1 || c == 2 ? 1 : 0);
                    int gj = j + (c >= 2 ? 1 : 0);
                    // the grid's corners pushed about, the same for all the plates that meet there, each plate drawn in from them
                    double wp = gi == 0 || gi == np ? 0.0 : 0.5 * (rand(seed, 60 + gi * 5 + gj) - 0.5);
                    double wq = gj == 0 || gj == nq ? 0.0 : 0.5 * (rand(seed, 80 + gi * 5 + gj) - 0.5);
                    double ragged = 0.05 + 0.1 * rand(s, 6 + c);
                    double cp = (gi + wp + (gi == i ? ragged : -ragged)) / np * 2.0 - 1.0;
                    double cq = (gj + wq + (gj == j ? ragged : -ragged)) / nq * 2.0 - 1.0;
                    HEX[f] = MID[f] + sign * (HALF[f] + 0.02);
                    HEX[p] = MID[p] + cp * hp;
                    HEX[q] = MID[q] + cq * hq;
                    at(HEX[0], HEX[1], HEX[2], Q, c);
                }
                double tone = clamp(0.35 + light * 3.0 + 0.4 * (rand(s, 11) - 0.5));
                int one = 0xFF000000 | FireMesh.mix(0x2A120C, 0x6A3522, tone);
                int two = 0xFF000000 | FireMesh.mix(0x1E0C08, 0x4C2417, tone);
                four(sink, Q, 0, 1, 2, 3, one, two, two, one);
            }
        }
    }

    // ------------------------------------------------------------------------------------------------------ what is liquid

    private static final int SIDES = 6;
    private static final double[] RA = new double[SIDES * 3];
    private static final double[] RB = new double[SIDES * 3];
    private static final int[] KA = new int[SIDES];
    private static final int[] KB = new int[SIDES];
    private static final double[] W = new double[6];

    /** A ring of {@code r} round ({@code x}, {@code y}, {@code z}) square to ({@code ux}, {@code uy}, {@code uz}) (unit), lit as a glowing liquid: bright where it faces the eye, red at its rim. */
    private static void hoop(double x, double y, double z, double ux, double uy, double uz, double r, double heat, double alpha, double[] ring, int[] colour) {
        FireMesh.basis(ux, uy, uz, W);
        double el = Math.max(1.0E-6, Math.sqrt(x * x + y * y + z * z));
        for (int k = 0; k < SIDES; k++) {
            double c = Math.cos(TURN * k / SIDES);
            double s = Math.sin(TURN * k / SIDES);
            double nx = W[0] * c + W[3] * s;
            double ny = W[1] * c + W[4] * s;
            double nz = W[2] * c + W[5] * s;
            ring[k * 3] = x + nx * r;
            ring[k * 3 + 1] = y + ny * r;
            ring[k * 3 + 2] = z + nz * r;
            double facing = Math.abs(nx * x + ny * y + nz * z) / el;
            colour[k] = FireMesh.argb(alpha, melt(heat - 0.34 + 0.46 * facing + 0.13 * Math.sin(k * 2.7 + r * 40.0)));
        }
    }

    private static void skin(FireMesh.Sink sink, double[] a, int[] ca, double[] b, int[] cb) {
        for (int k = 0; k < SIDES; k++) {
            int n = (k + 1) % SIDES;
            FireMesh.quad(sink, a[k * 3], a[k * 3 + 1], a[k * 3 + 2], ca[k], b[k * 3], b[k * 3 + 1], b[k * 3 + 2], cb[k], b[n * 3], b[n * 3 + 1], b[n * 3 + 2], cb[n],
                a[n * 3], a[n * 3 + 1], a[n * 3 + 2], ca[n]);
        }
    }

    /** How fast thrown magma falls (blocks a tick, a tick). */
    static final double FALL = 0.045;

    /**
     * A stream of magma thrown from ({@code x}, {@code y}, {@code z}) at ({@code vx}, {@code vy}, {@code vz}) blocks a tick, pouring for
     * {@code pours} ticks: what left first is farthest out, a heavy drop; behind it the stream thins, necks and at last breaks from where it
     * came; it darkens as it cools and ends where it falls under {@code floor}, or in the end by itself.
     */
    static void gush(FireMesh.Sink sink, double x, double y, double z, double vx, double vy, double vz, double thick, double pours, double age, double floor, int seed) {
        if (age <= 0.0 || thick < 0.01) {
            return;
        }
        double poured = Math.min(age, pours);
        int n = FireMesh.quality > 0.6 ? 6 : 4;
        double[] a = RA;
        double[] b = RB;
        int[] ca = KA;
        int[] cb = KB;
        boolean drawn = false;
        double was = 0.0;
        double left = clamp((34.0 - age) / 10.0);
        for (int i = 0; i <= n; i++) {
            double s = (double) i / n;
            double t = age - poured * s * (1.0 - 0.72 * clamp((age - pours) / 9.0));
            double px = x + vx * t;
            double py = y + vy * t - FALL * t * t;
            double pz = z + vz * t;
            double wx = vx;
            double wy = vy - 2.0 * FALL * t;
            double wz = vz;
            if (wx * wx + wy * wy + wz * wz < 1.0E-8) {
                wy = -1.0; // what only drips hangs straight down where it lets go
            }
            double wl = Math.sqrt(wx * wx + wy * wy + wz * wz);
            // a drop at its head, a neck behind it, broad where it still pours
            double body = i == 0 ? 0.0 : s < 0.3 ? 0.95 : 0.55 + 0.3 * s;
            double neck = 1.0 - clamp(age / 22.0) * (0.35 + 0.65 * rand(seed, 3 + i));
            double cut = age > pours ? 1.0 - s * clamp((age - pours) / 3.0) : 1.0;
            double under = clamp((py - floor) / 0.3 + 0.15);
            double r = thick * body * neck * cut * under * left;
            hoop(px, py, pz, wx / wl, wy / wl, wz / wl, r, 0.98 - 0.022 * t - 0.1 * rand(seed, 20 + i), 1.0, b, cb);
            if (drawn && (r > 1.0E-3 || was > 1.0E-3)) {
                skin(sink, a, ca, b, cb);
            }
            was = r;
            double[] ring = a;
            a = b;
            b = ring;
            int[] shade = ca;
            ca = cb;
            cb = shade;
            drawn = true;
        }
    }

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

    private static final double[] L = new double[6];

    /**
     * A tongue from ({@code x}, {@code y}, {@code z}) along ({@code ux}, {@code uy}, {@code uz}) (unit), {@code length} long and {@code width}
     * across, licking from side to side: a ribbon turned to the eye, {@code hot} at its root, {@code cool} and clear at its end. Fire with
     * fire's colours, smoke with smoke's.
     */
    static void tongue(FireMesh.Sink sink, double x, double y, double z, double ux, double uy, double uz, double length, double width, int hot, int mid, int cool,
                       double alpha, boolean faint, double time, int seed) {
        if (alpha < 0.01 || length < 0.02) {
            return;
        }
        FireMesh.basis(ux, uy, uz, W);
        int n = FireMesh.quality > 0.6 ? 6 : 4;
        for (int i = 0; i <= n; i++) {
            double s = (double) i / n;
            double sway = width * 0.9 * s * FireMesh.noise(s * 1.7 - time * 0.22, seed * 0.37, 0.5, seed);
            double lick = width * 0.9 * s * FireMesh.noise(s * 1.7 - time * 0.22, 7.5, seed * 0.61, seed + 3);
            double px = x + ux * length * s + W[0] * sway + W[3] * lick;
            double py = y + uy * length * s + W[1] * sway + W[4] * lick;
            double pz = z + uz * length * s + W[2] * sway + W[5] * lick;
            // its width across the eye's own line
            double sx = uy * pz - uz * py;
            double sy = uz * px - ux * pz;
            double sz = ux * py - uy * px;
            double sl = Math.max(1.0E-6, Math.sqrt(sx * sx + sy * sy + sz * sz));
            double shape = Math.sqrt(Math.sin(Math.PI * Math.min(1.0, 0.16 + 0.84 * s)));
            double w = width * 0.5 * shape * (0.75 + 0.5 * rand(seed, 40 + i)) / sl;
            int rgb = s < 0.4 ? FireMesh.mix(hot, mid, s / 0.4) : FireMesh.mix(mid, cool, (s - 0.4) / 0.6);
            double here = alpha * (faint ? Math.sin(Math.PI * Math.min(1.0, s * 0.93 + 0.04)) : 1.0 - s * s);
            if (i > 0) {
                int edge = FireMesh.argb(lastAlpha * 0.15, lastRgb);
                int core = FireMesh.argb(lastAlpha, lastRgb);
                int edge2 = FireMesh.argb(here * 0.15, rgb);
                int core2 = FireMesh.argb(here, rgb);
                FireMesh.quad(sink, L[0] - L[3], L[1] - L[4], L[2] - L[5], edge, L[0], L[1], L[2], core, px, py, pz, core2, px - sx * w, py - sy * w, pz - sz * w, edge2);
                FireMesh.quad(sink, L[0], L[1], L[2], core, L[0] + L[3], L[1] + L[4], L[2] + L[5], edge, px + sx * w, py + sy * w, pz + sz * w, edge2, px, py, pz, core2);
            }
            L[0] = px;
            L[1] = py;
            L[2] = pz;
            L[3] = sx * w;
            L[4] = sy * w;
            L[5] = sz * w;
            lastAlpha = here;
            lastRgb = rgb;
        }
    }

    private static double lastAlpha;
    private static int lastRgb;

    static void flame(FireMesh.Sink sink, double x, double y, double z, double ux, double uy, double uz, double length, double width, double alpha, double time, int seed) {
        tongue(sink, x, y, z, ux, uy, uz, length, width, 0xFFF0A0, 0xFF8A1E, 0xB81E06, alpha, false, time, seed);
    }

    static void wisp(FireMesh.Sink sink, double x, double y, double z, double ux, double uy, double uz, double length, double width, double alpha, double time, int seed) {
        tongue(sink, x, y, z, ux, uy, uz, length, width, 0x6A2A14, SMOKE, SMOKE_LIGHT, alpha, true, time * 0.6, seed);
    }

    /** Smoke rolling out over the ground from ({@code x}, {@code y}, {@code z}): ragged veils one behind another, lit red at their foot. */
    static void roll(FireMesh.Sink sink, double x, double y, double z, double reach, double tall, double alpha, double age, double life, int seed) {
        for (int k = 0; k < 3; k++) {
            double t = clamp((age - 1.2 * k) / (life - 2.4 * k));
            if (t <= 0.0 || t >= 1.0) {
                continue;
            }
            double out = reach * (1.0 - 0.26 * k) * (1.0 - Math.pow(1.0 - t, 2.6));
            double high = tall * (0.35 + 0.65 * Math.min(1.0, 3.0 * t));
            veil(sink, x, y, z, 0.5 + out, high, alpha * Math.pow(1.0 - t, 0.9), clamp(1.0 - 2.2 * t), age + 9.0 * k, seed + 5 * k);
        }
    }

    private static void veil(FireMesh.Sink sink, double x, double y, double z, double out, double tall, double alpha, double lit, double time, int seed) {
        if (alpha < 0.01) {
            return;
        }
        int n = FireMesh.quality > 0.6 ? 18 : 12;
        int foot = FireMesh.argb(alpha * 0.7, FireMesh.mix(SOOT, 0xC23A0C, lit * 0.8));
        int body = FireMesh.argb(alpha, FireMesh.mix(SMOKE, 0x7A2C14, lit * 0.6));
        int clear = FireMesh.argb(0.0, SMOKE_LIGHT);
        double ha = 0.0;
        double oa = 0.0;
        double sa = 0.0;
        for (int i = 0; i <= n; i++) {
            double b = TURN * i / n;
            double bx = Math.cos(b);
            double bz = Math.sin(b);
            // it stands higher here and lower there, runs out ahead and hangs back, thick in puffs and thin between them
            double billow = FireMesh.noise(bx * 2.6 + time * 0.05, bz * 2.6, time * 0.08, seed);
            double hb = tall * (0.62 + 0.5 * billow);
            double ob = out * (1.0 + 0.13 * FireMesh.noise(bx * 2.1, bz * 2.1, time * 0.05 + 3.0, seed + 1)) + 0.22 * tall * billow;
            double sb = clamp(0.58 + 0.75 * FireMesh.noise(bx * 3.1, bz * 3.1 + time * 0.04, 6.5, seed + 2));
            if (i > 0) {
                double a = TURN * (i - 1) / n;
                double ax = Math.cos(a);
                double az = Math.sin(a);
                int footA = thin(foot, sa);
                int footB = thin(foot, sb);
                int bodyA = thin(body, sa);
                int bodyB = thin(body, sb);
                double midA = oa + 0.22 * tall;
                double midB = ob + 0.22 * tall;
                double topA = oa - 0.15 * tall;
                double topB = ob - 0.15 * tall;
                FireMesh.quad(sink, x + ax * oa, y - 0.05, z + az * oa, footA, x + ax * midA, y + ha * 0.42, z + az * midA, bodyA, x + bx * midB, y + hb * 0.42,
                    z + bz * midB, bodyB, x + bx * ob, y - 0.05, z + bz * ob, footB);
                FireMesh.quad(sink, x + ax * midA, y + ha * 0.42, z + az * midA, bodyA, x + ax * topA, y + ha, z + az * topA, clear, x + bx * topB, y + hb, z + bz * topB,
                    clear, x + bx * midB, y + hb * 0.42, z + bz * midB, bodyB);
            }
            ha = hb;
            oa = ob;
            sa = sb;
        }
    }

    private static int thin(int argb, double by) {
        return (int) ((argb >>> 24) * by) << 24 | argb & 0xFFFFFF;
    }

    // ------------------------------------------------------------------------------------------------------ the fist

    /**
     * A fist of magma at ({@code x}, {@code y}, {@code z}) going ({@code ux}, {@code uy}, {@code uz}) (unit), {@code size} from its middle to its
     * knuckles: four fingers folded under their knuckles, the thumb across them, the back of the hand and the wrist, the seams between them
     * glowing through the crust; magma and fire streaming off behind it as far as {@code trail} blocks, and smoke behind the fire.
     */
    public static void fist(FireMesh.Sink sink, double x, double y, double z, double ux, double uy, double uz, double size, double time, int seed) {
        fist(sink, x, y, z, ux, uy, uz, size, time, seed, Double.MAX_VALUE);
    }

    public static void fist(FireMesh.Sink sink, double x, double y, double z, double ux, double uy, double uz, double size, double time, int seed, double trail) {
        FireMesh.shell(sink, x, y, z, size * 1.75, GLOW, 0.2, 0.0);
        hand(sink, x, y, z, ux, uy, uz, size, 0.62 + 0.05 * Math.sin(time * 0.8), seed);
        stream(sink, x, y, z, ux, uy, uz, size, time, seed, trail);
    }

    /** The fist itself: its middle, the way it is thrown, {@code size} from its middle to its knuckles. */
    static void hand(FireMesh.Sink sink, double x, double y, double z, double ux, double uy, double uz, double size, double heat, int seed) {
        frame(x, y, z, ux, uy, uz, size);
        // the wrist, narrower; the heel of the hand; its back
        block(sink, -1.12, 0.0, 0.0, 0.3, 0.3, 0.35, 0.12, heat + 0.1, 0.7, seed + 1);
        block(sink, -0.66, 0.02, 0.0, 0.26, 0.41, 0.5, 0.14, heat, 0.85, seed + 2);
        block(sink, -0.14, 0.05, 0.0, 0.36, 0.5, 0.63, 0.15, heat - 0.04, 0.9, seed + 3);
        for (int k = 0; k < 4; k++) {
            double r = (k - 1.5) * 0.325;
            double less = k == 3 ? 0.08 : k == 0 ? 0.03 : 0.0;
            // the knuckle, standing a little proud, and the finger folded down in front of the palm
            block(sink, 0.42 - less, 0.34 - less * 0.8, r, 0.3, 0.2, 0.15, 0.075, heat + 0.02, 0.8, seed + 10 + 13 * k);
            block(sink, 0.62 - less, -0.1, r, 0.2, 0.32 - less, 0.145, 0.07, heat, 0.85, seed + 70 + 13 * k);
        }
        // the thumb: its root at the side, its end lying across the fingers
        block(sink, 0.1, -0.22, -0.68, 0.4, 0.17, 0.14, 0.07, heat, 0.8, seed + 130);
        block(sink, 0.8, -0.25, -0.32, 0.12, 0.13, 0.38, 0.06, heat + 0.04, 0.8, seed + 131);
    }

    /** What streams off behind a fist: the magma torn back from its wrist, fire, drops, and smoke farther back. */
    private static void stream(FireMesh.Sink sink, double x, double y, double z, double ux, double uy, double uz, double size, double time, int seed, double trail) {
        double bx = x - ux * size * 1.15;
        double by = y - uy * size * 1.15;
        double bz = z - uz * size * 1.15;
        double room = trail - size * 1.2;
        if (room <= 0.1) {
            return;
        }
        frame(bx, by, bz, ux, uy, uz, size);
        for (int k = 0; k < 7; k++) {
            double a = TURN * (k + 0.4 * rand(seed, 50 + k)) / 7.0;
            double wide = k == 0 ? 0.0 : 0.3;
            at(0.12, Math.cos(a) * wide, Math.sin(a) * wide * 1.15, Q, 0);
            double splay = 0.16;
            double dx = -ux + (F[6] * Math.cos(a) + F[9] * Math.sin(a)) * splay;
            double dy = -uy + (F[7] * Math.cos(a) + F[10] * Math.sin(a)) * splay;
            double dz = -uz + (F[8] * Math.cos(a) + F[11] * Math.sin(a)) * splay;
            double dl = Math.sqrt(dx * dx + dy * dy + dz * dz);
            double length = Math.min(room, size * (k == 0 ? 3.4 : 1.7 + 1.3 * rand(seed, 60 + k)) * (0.85 + 0.15 * Math.sin(time * 1.3 + k)));
            flame(sink, Q[0], Q[1], Q[2], dx / dl, dy / dl, dz / dl, length, size * (k == 0 ? 1.15 : 0.62), 0.95, time * 2.0, seed + 70 + k);
        }
        // drops of it falling away
        for (int k = 0; k < 4; k++) {
            double t = (time + 2.5 * k) % 10.0;
            double d = Math.min(room, size * (0.6 + 0.42 * t));
            double down = 0.012 * t * t * Math.min(2.0, size + 0.5);
            spark(sink, bx - ux * d + F[9] * size * (rand(seed, 80 + k) - 0.5), by - uy * d - down, bz - uz * d + F[11] * size * (rand(seed, 80 + k) - 0.5),
                size * 0.09 * (1.0 - t / 12.0), melt(0.95 - 0.05 * t), 1.0);
        }
        if (room > size * 2.6) {
            for (int k = 0; k < 6; k++) {
                double a = TURN * (k + rand(seed, 90)) / 6.0;
                double off = size * 0.45;
                double d = size * 1.9;
                double sx = -ux + (F[6] * Math.cos(a) + F[9] * Math.sin(a)) * 0.14;
                double sy = -uy + (F[7] * Math.cos(a) + F[10] * Math.sin(a)) * 0.14 + 0.08;
                double sz = -uz + (F[8] * Math.cos(a) + F[11] * Math.sin(a)) * 0.14;
                double sl = Math.sqrt(sx * sx + sy * sy + sz * sz);
                wisp(sink, bx - ux * d + F[6] * Math.cos(a) * off + F[9] * Math.sin(a) * off, by - uy * d + F[7] * Math.cos(a) * off,
                    bz - uz * d + F[8] * Math.cos(a) * off + F[11] * Math.sin(a) * off, sx / sl, sy / sl, sz / sl,
                    Math.min(room - size * 1.9, size * (3.0 + 1.6 * rand(seed, 94 + k))), size * 0.62, 0.5, time * 2.0, seed + 95 + k);
            }
        }
    }

    // ------------------------------------------------------------------------------------------------------ magma bursting

    /** How long a burst of {@code radius} lasts (its smoke settling). */
    public static double burstLife(double radius) {
        return 34.0 + radius * 3.0;
    }

    /** A burst on the ground. */
    public static void burst(FireMesh.Sink sink, double x, double y, double z, double radius, double strength, double age, int seed) {
        burst(sink, x, y, z, radius, strength, age, seed, y);
    }

    /**
     * Magma bursting at ({@code x}, {@code y}, {@code z}) ({@code radius} blocks, {@code strength} 0 to 1): a flash, fire bursting out every
     * way, a crown of magma thrown up and out in streams that arc over and rain down to {@code floor} (the ground's height; far under it in
     * midair: then every way alike), embers climbing, the smoke rolling out and wisping up.
     */
    public static void burst(FireMesh.Sink sink, double x, double y, double z, double radius, double strength, double age, int seed, double floor) {
        double life = burstLife(radius);
        if (age < 0.0 || age > life) {
            return;
        }
        double rr = Math.max(0.6, radius);
        boolean ground = y - floor < 1.2 + 0.4 * rr;
        if (age < 7.0) {
            double u = age / 7.0;
            double hot = clamp(1.0 - age / 3.0);
            FireMesh.shell(sink, x, y, z, rr * (0.2 + 0.25 * ease(u)), 0xFFF3C0, 0.95 * hot, 0.0);
            FireMesh.shell(sink, x, y, z, rr * (0.6 + 0.8 * ease(u)), GLOW, 0.5 * (1.0 - u), 0.0);
            FireMesh.ring(sink, x, y + 0.1, z, 0, 1, 0, rr * (0.3 + 1.5 * ease(u)), 0.12 + rr * 0.07, rr * 0.12, 0xFFC46A, 0.8 * (1.0 - u));
        }
        // the fire of it, out every way and gone
        double fire = 11.0 + rr * 0.6;
        if (age < fire) {
            int n = (int) Math.max(5, Math.min(12, 6 + rr) * FireMesh.quality);
            double u = age / fire;
            for (int k = 0; k < n; k++) {
                double a = k * 2.399963 + rand(seed, k);
                double tilt = ground ? 0.25 + 1.1 * rand(seed, 20 + k) : -1.2 + 2.4 * rand(seed, 20 + k);
                double c = Math.cos(tilt);
                double from = rr * 0.55 * ease(u * 1.4);
                double len = rr * (0.7 + 0.5 * rand(seed, 40 + k)) * (0.35 + 0.65 * ease(u * 2.0));
                flame(sink, x + Math.cos(a) * c * from, y + Math.sin(tilt) * from, z + Math.sin(a) * c * from, Math.cos(a) * c, Math.sin(tilt), Math.sin(a) * c, len,
                    rr * 0.55 * (1.0 - 0.4 * u), 0.95 * (1.0 - u * u), age * 1.6, seed + 60 + k);
            }
        }
        // the crown of magma
        int streams = (int) Math.max(4, Math.min(13, 5 + rr * 1.1) * FireMesh.quality);
        for (int k = 0; k < streams; k++) {
            int s = seed * 13 + k;
            double a = TURN * (k + 0.7 * (rand(s, 1) - 0.5)) / streams;
            double up = (0.3 + 0.26 * rand(s, 3)) * (0.75 + 0.11 * Math.min(6.0, rr)) * (0.85 + 0.3 * strength);
            double flight = up / FALL;
            double out = rr * (0.75 + 0.6 * rand(s, 2)) / flight;
            double vy = ground ? up : up * (rand(s, 5) * 2.0 - 0.9);
            double thick = (0.13 + 0.1 * rand(s, 4)) * Math.min(2.4, 0.6 + 0.24 * rr);
            gush(sink, x, y, z, Math.cos(a) * out, vy, Math.sin(a) * out, thick, 4.0 + 3.0 * rand(s, 6), age, ground ? floor : -1.0E9, s);
        }
        embers(sink, x, y + 0.2, z, rr * 1.3, rr * 0.9 + 1.2, (int) (10 + 3.0 * rr), age, life * 0.9, seed);
        // the smoke: rolling out low, and climbing in wisps
        if (ground) {
            roll(sink, x, floor, z, rr * 1.25, 0.7 + 0.3 * rr, 0.62, age - 1.0, life * 0.8, seed);
        }
        int wisps = (int) Math.max(2, Math.min(6, 3 + rr * 0.4) * FireMesh.quality);
        for (int k = 0; k < wisps; k++) {
            double t = clamp((age - 3.0 - k) / (life - 5.0 - k));
            if (t <= 0.0 || t >= 1.0) {
                continue;
            }
            double a = TURN * (k + 0.6 * rand(seed, 80 + k)) / wisps;
            double out = rr * (0.2 + 0.4 * rand(seed, 90 + k)) * (0.6 + 0.6 * t);
            double lean = 0.18 + 0.2 * rand(seed, 100 + k);
            double l = Math.sqrt(1.0 + lean * lean);
            double rise = rr * 0.9 * t;
            wisp(sink, x + Math.cos(a) * out, y + rise, z + Math.sin(a) * out, Math.cos(a) * lean / l, 1.0 / l, Math.sin(a) * lean / l, rr * (0.7 + 1.1 * ease(t * 1.6)) + 0.8,
                rr * (0.45 + 0.4 * t) + 0.3, 0.6 * Math.sin(Math.PI * Math.min(1.0, 0.15 + t)), age, seed + 110 + k);
        }
    }

    // ------------------------------------------------------------------------------------------------------ burning ground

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

    private static final double[] SPREAD = {0.36, 0.68, 0.94, 1.12};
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
            flame(sink, x + Math.cos(a) * d, y + h, z + Math.sin(a) * d, 0, 1, 0, (0.45 + 0.5 * rand(s, 3)) * (0.7 + 0.12 * radius) * up,
                (0.26 + 0.16 * rand(s, 4)) * (0.8 + 0.1 * radius), 0.9 * up, age * 1.4, s);
        }
        for (int k = 0; k < 3; k++) {
            double turn = (age * 0.03 + k / 3.0 + rand(seed, 140)) % 1.0;
            int s = seed * 29 + k + 7 * (int) (age * 0.03 + k / 3.0 + rand(seed, 140));
            embers(sink, x, y + 0.1, z, radius * 0.9, 1.6, (int) (2 + radius), turn * 26.0, 26.0, s);
        }
        double steam = clamp(age / 8.0) * (1.0 - 0.5 * cool) * fade;
        for (int k = 0; k < 2; k++) {
            double a = TURN * rand(seed, 150 + k);
            double d = radius * 0.4;
            wisp(sink, x + Math.cos(a) * d, y + 0.2, z + Math.sin(a) * d, 0.12, 0.985, 0.12, 1.4 + 0.3 * radius, 0.5 + 0.14 * radius, 0.3 * steam, age, seed + 160 + k);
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
        int char0 = FireMesh.argb(0.85 * fade, SOOT);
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
                double r = size * smooth(phase / 0.72);
                hoop(bx, by, bz, 0, 1, 0, r, 0.5 * heat + 0.2, 1.0, RA, KA);
                hoop(bx, by + r * 0.55, bz, 0, 1, 0, r * 0.78, 0.85 * heat, 1.0, RB, KB);
                skin(sink, RA, KA, RB, KB);
                hoop(bx, by + r * 0.85, bz, 0, 1, 0, 0.0, heat, 1.0, RA, KA);
                skin(sink, RB, KB, RA, KA);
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
    public static void meteor(FireMesh.Sink sink, double x, double y, double z, double vx, double vy, double vz, double size, double age, int seed,
                              double trail) {
        double vl = Math.max(1.0E-6, Math.sqrt(vx * vx + vy * vy + vz * vz));
        double ux = vx / vl;
        double uy = vy / vl;
        double uz = vz / vl;
        fist(sink, x, y, z, ux, uy, uz, size, age, seed, trail);
        double far = Math.min(trail, size * 9.0);
        if (far > size * 4.0) {
            flame(sink, x - ux * size * 1.6, y - uy * size * 1.6, z - uz * size * 1.6, -ux, -uy, -uz, far - size * 1.6, size * 0.9, 0.8, age * 2.0, seed + 130);
        }
    }

    // ------------------------------------------------------------------------------------------------------ the hound

    /**
     * Inugami Guren's hound: a dog's head of magma, its middle at ({@code x}, {@code y}, {@code z}), looking along ({@code fx}, {@code fy},
     * {@code fz}) (unit, the aim, up and down too): a broad skull with a ruff at the cheeks, a brow stepped down to a long muzzle tapering to
     * a dark nose, the lower jaw snapping wide open on a dark gape, fangs down from the muzzle and up from the jaw, two tall pointed ears
     * pricked up and back, glowing eyes under the brow; plates of crust on its skull; its neck one body of magma pouring away behind it,
     * fire for a mane, magma dripping from its jaw.
     */
    public static void hound(FireMesh.Sink sink, double x, double y, double z, double fx, double fy, double fz, double scale, double age,
                             int seed) {
        double s = scale * ease(age / 4.0);
        if (s < 0.05) {
            return;
        }
        // the head's own frame: f ahead, u its up (the world's up tipped with the aim), r its right
        double fl = Math.max(1.0E-6, Math.sqrt(fx * fx + fy * fy + fz * fz));
        fx /= fl;
        fy /= fl;
        fz /= fl;
        double rx = -fz;
        double rz = fx;
        double rl = Math.sqrt(rx * rx + rz * rz);
        if (rl < 1.0E-4) {
            rx = 1.0;
            rz = 0.0;
            rl = 1.0;
        }
        rx /= rl;
        rz /= rl;
        double ux = -rz * fy;
        double uy = rz * fx - rx * fz;
        double uz = rx * fy;
        H[0] = x;
        H[1] = y;
        H[2] = z;
        H[3] = fx;
        H[4] = fy;
        H[5] = fz;
        H[6] = ux;
        H[7] = uy;
        H[8] = uz;
        H[9] = rx;
        H[10] = 0.0;
        H[11] = rz;
        H[12] = s;
        double bite = 0.5 + 0.5 * Math.sin(age * 0.9);
        FireMesh.shell(sink, x, y, z, s * 2.8, GLOW, 0.2, 0.0);
        neck(sink, age, seed);
        // the skull, and the ruff at the cheeks
        part(sink, -0.15, 0.08, 0.0, 0.68, 1, 0, 0, 0.3, 0.8, 1.0, age, seed);
        for (int side = -1; side <= 1; side += 2) {
            part(sink, -0.32, -0.24, 0.48 * side, 0.36, -0.6, 0.3, 0.7 * side, 0.8, 0.74, 1.0, age, seed + 10 + side);
            // the brow: a ridge over each eye, the step down to the muzzle
            part(sink, 0.32, 0.3, 0.24 * side, 0.27, -1, 0, 0, 0.3, 0.84, 1.0, age, seed + 14 + side);
            // pointed ears, pricked up, back and out: a wolf's, a broad base and a cone of magma to a dark point
            part(sink, -0.36, 0.5, 0.4 * side, 0.22, 0.4, -1.0, -0.3 * side, 0.6, 0.76, 1.0, age, seed + 18 + side);
            spike(sink, -0.38, 0.56, 0.4 * side, -0.5, 1.0, 0.22 * side, 0.9, 0.22, 0xFF8A22, 0x6A1406);
            // a glowing eye under the brow, slanted
            point(sink, 0.52, 0.17, 0.34 * side, 0.1, 0xFFE070, 1.0, 0.8);
            point(sink, 0.58, 0.16, 0.39 * side, 0.07, 0xFFF4B0, 0.9, 0.6);
        }
        // the hackles: three low tongues of magma raised along the nape
        for (int k = 0; k < 3; k++) {
            spike(sink, -0.75 - 0.4 * k, 0.5 - 0.1 * k, 0.0, -1.0, 0.45, 0.0, 0.55 - 0.08 * k, 0.15, 0xFF8A22, 0x6A1406);
        }
        // the muzzle: long and tapering, the dark nose on its tip
        part(sink, 0.55, -0.04, 0.0, 0.42, -1, 0.05, 0, 0.5, 0.86, 1.0, age, seed + 1);
        part(sink, 0.98, -0.08, 0.0, 0.35, -1, 0.05, 0, 0.5, 0.88, 1.0, age, seed + 5);
        part(sink, 1.36, -0.11, 0.0, 0.28, -1, 0.05, 0, 0.4, 0.88, 1.0, age, seed + 7);
        part(sink, 1.62, -0.05, 0.0, 0.17, -1, 0, 0, 0.2, 0.1, 1.0, age, seed + 3);
        // the lower jaw hinged under the ear, snapping open (26 to 48 degrees): its line, the dark gape and the tongue in it
        double open = Math.toRadians(26.0 + 22.0 * bite);
        double jf = Math.cos(open);
        double ju = -Math.sin(open);
        double ha = 0.05;
        double hu = -0.4;
        for (int k = 0; k < 3; k++) {
            double t = 0.35 + 0.42 * k;
            part(sink, ha + jf * t, hu + ju * t, 0.0, 0.3 - 0.05 * k, -jf, -ju, 0, 0.4, 0.8, 1.0, age, seed + 2 + 30 * k);
        }
        part(sink, 0.62 + 0.1 * jf, -0.33 + 0.55 * ju, 0.0, 0.28, -1, 0, 0, 0.9, 0.06, 1.0, age, seed + 4);
        part(sink, ha + jf * 0.8, hu + ju * 0.8 + 0.2, 0.0, 0.17, -jf, -ju, 0, 1.4, 0.5, 1.0, age, seed + 8);
        // fangs: down from the muzzle into the gape, up from the jaw's tip
        for (int k = -1; k <= 1; k += 2) {
            fang(sink, 1.3, -0.33, 0.17 * k, 0, -1, 0, 0.42, 0.06);
            fang(sink, 0.98, -0.36, 0.22 * k, 0, -1, 0, 0.28, 0.045);
            double tip = 1.15;
            fang(sink, ha + jf * tip, hu + ju * tip + 0.2, 0.14 * k, -ju, jf, 0, 0.32, 0.05);
        }
        // magma dripping from the jaw, the mane burning, smoke torn back off it
        for (int k = 0; k < 3; k++) {
            double turn = age / 8.0 + k / 3.0;
            int d = seed + 5 * k + (int) turn;
            mark(ha + jf * (0.5 + 0.6 * rand(d, 1)), hu + ju * (0.5 + 0.6 * rand(d, 1)) - 0.15, 0.4 * (rand(d, 2) - 0.5));
            gush(sink, Q[0], Q[1], Q[2], fx * 0.5, fy * 0.5, fz * 0.5, 0.075 * s, 3.0, turn % 1.0 * 8.0, Q[1] - 4.0, d);
        }
        for (int k = 0; k < 7; k++) {
            double side = (k - 3) / 3.0;
            mark(-0.55 - 0.25 * Math.abs(side), 0.55 - 0.45 * side * side, 0.5 * side);
            double bx = -fx + ux * 0.5 * (1.0 - Math.abs(side)) + rx * 0.35 * side;
            double by = -fy + uy * 0.5 * (1.0 - Math.abs(side));
            double bz = -fz + uz * 0.5 * (1.0 - Math.abs(side)) + rz * 0.35 * side;
            double bl = Math.sqrt(bx * bx + by * by + bz * bz);
            flame(sink, Q[0], Q[1], Q[2], bx / bl, by / bl, bz / bl, s * (1.5 + 0.6 * rand(seed, 60 + k)), s * 0.55, 0.9, age * 2.0, seed + 60 + k);
        }
        for (int k = 0; k < 3; k++) {
            mark(-1.5, 0.35, 0.5 * (k - 1));
            double by = -fy + 0.35;
            double bl = Math.sqrt(fx * fx + by * by + fz * fz);
            wisp(sink, Q[0], Q[1], Q[2], -fx / bl, by / bl, -fz / bl, s * (2.2 + 0.5 * k), s * 0.9, 0.5, age * 2.0, seed + 70 + k);
        }
        embers(sink, x - fx * s, y - fy * s, z - fz * s, 1.4 * s, 0.8 * s, 9, age % 12.0, 12.0, seed + (int) (age / 12.0));
    }

    /** The point (ahead, up, right) of the hound's frame, into the first of {@link #Q}. */
    private static void mark(double a, double u, double r) {
        double sc = H[12];
        for (int k = 0; k < 3; k++) {
            Q[k] = H[k] + (H[3 + k] * a + H[6 + k] * u + H[9 + k] * r) * sc;
        }
    }

    /** The hound's neck: one body from its skull back, rippling, thinning to nothing. */
    private static void neck(FireMesh.Sink sink, double age, int seed) {
        double[] a = LA;
        double[] b = LB;
        int[] ca = LC;
        int[] cb = LD;
        double sc = H[12];
        for (int i = 0; i <= 8; i++) {
            double t = i / 8.0;
            double back = -0.35 - 3.1 * t;
            double sag = -0.1 - 0.55 * t * t + 0.12 * Math.sin(age * 0.8 - t * 5.0) * t;
            double wide = i == 8 ? 0.0 : 0.66 - 0.4 * t;
            for (int k = 0; k < ROUND; k++) {
                double c = Math.cos(TURN * k / ROUND);
                double q = Math.sin(TURN * k / ROUND);
                double rough = FireMesh.noise(c * 1.5, back * 1.3 + age * 0.35, q * 1.5, seed);
                double r = wide * (1.0 + 0.3 * rough);
                double u = sag + q * r;
                double w = c * r * 0.92;
                b[k * 3] = H[0] + (H[3] * back + H[6] * u + H[9] * w) * sc;
                b[k * 3 + 1] = H[1] + (H[4] * back + H[7] * u + H[10] * w) * sc;
                b[k * 3 + 2] = H[2] + (H[5] * back + H[8] * u + H[11] * w) * sc;
                cb[k] = FireMesh.argb(1.0 - 0.75 * t * t, melt(0.56 + 0.36 * rough + 0.08 * q - 0.3 * t));
            }
            if (i > 0) {
                for (int k = 0; k < ROUND; k++) {
                    int n = (k + 1) % ROUND;
                    FireMesh.quad(sink, a[k * 3], a[k * 3 + 1], a[k * 3 + 2], ca[k], b[k * 3], b[k * 3 + 1], b[k * 3 + 2], cb[k], b[n * 3], b[n * 3 + 1], b[n * 3 + 2],
                        cb[n], a[n * 3], a[n * 3 + 1], a[n * 3 + 2], ca[n]);
                }
            }
            double[] ring = a;
            a = b;
            b = ring;
            int[] shade = ca;
            ca = cb;
            cb = shade;
        }
    }

    /** The hound's frame (middle, ahead, up, right, its scale), set by {@link #hound} for its parts. */
    static final double[] H = new double[13];

    /** A lump of the hound at (ahead, up, right) in its frame, its tail stretched against (va, vu, vr). */
    static void part(FireMesh.Sink sink, double a, double u, double r, double radius, double va, double vu, double vr, double stretch, double heat,
                     double alpha, double age, int seed) {
        double sc = H[12];
        double px = H[0] + (H[3] * a + H[6] * u + H[9] * r) * sc;
        double py = H[1] + (H[4] * a + H[7] * u + H[10] * r) * sc;
        double pz = H[2] + (H[5] * a + H[8] * u + H[11] * r) * sc;
        double vx = H[3] * va + H[6] * vu + H[9] * vr;
        double vy = H[4] * va + H[7] * vu + H[10] * vr;
        double vz = H[5] * va + H[8] * vu + H[11] * vr;
        FireMesh.palette(MAGMA);
        FireMesh.lump(sink, px, py, pz, radius * sc, vx, vy, vz, stretch, heat, 0.7, alpha, age, seed);
        FireMesh.palette(FireMesh.BAND);
    }

    /** A glowing point of the hound (an eye) at (ahead, up, right). */
    static void point(FireMesh.Sink sink, double a, double u, double r, double radius, int rgb, double centre, double rim) {
        double sc = H[12];
        FireMesh.shell(sink, H[0] + (H[3] * a + H[6] * u + H[9] * r) * sc, H[1] + (H[4] * a + H[7] * u + H[10] * r) * sc,
            H[2] + (H[5] * a + H[8] * u + H[11] * r) * sc, radius * sc, rgb, centre, rim);
    }

    /**
     * A cone of magma of the hound (an ear, a tongue of its mane) from (ahead, up, right) along (da, du, dr), {@code length} long and
     * {@code radius} round at its base, hot {@code base} there to dark {@code tip} at its point.
     */
    static void spike(FireMesh.Sink sink, double a, double u, double r, double da, double du, double dr, double length, double radius, int base,
                      int tip) {
        double sc = H[12];
        double dl = Math.sqrt(da * da + du * du + dr * dr);
        double l = length * sc / dl;
        double px = H[0] + (H[3] * a + H[6] * u + H[9] * r) * sc;
        double py = H[1] + (H[4] * a + H[7] * u + H[10] * r) * sc;
        double pz = H[2] + (H[5] * a + H[8] * u + H[11] * r) * sc;
        FireMesh.tube(sink, px, py, pz, px + (H[3] * da + H[6] * du + H[9] * dr) * l, py + (H[4] * da + H[7] * du + H[10] * dr) * l,
            pz + (H[5] * da + H[8] * du + H[11] * dr) * l, radius * sc, 0.004 * sc, base, tip, tip, 0.0, 1.0, 0.0, 0.0, 0);
    }

    /** A fang of the hound at (ahead, up, right), pointing along (da, du, dr). */
    static void fang(FireMesh.Sink sink, double a, double u, double r, double da, double du, double dr, double length, double width) {
        double sc = H[12];
        FireMesh.streak(sink, H[0] + (H[3] * a + H[6] * u + H[9] * r) * sc, H[1] + (H[4] * a + H[7] * u + H[10] * r) * sc,
            H[2] + (H[5] * a + H[8] * u + H[11] * r) * sc, H[3] * da + H[6] * du + H[9] * dr, H[4] * da + H[7] * du + H[10] * dr,
            H[5] * da + H[8] * du + H[11] * dr, length * sc, width * sc, 0xFFE9A0, 0.95);
    }

    // ------------------------------------------------------------------------------------------------------ geysers, the stream, the spike

    public static final double GEYSER_LIFE = 28.0;

    private static final int ROUND = 9;
    private static final double[] LA = new double[ROUND * 3];
    private static final double[] LB = new double[ROUND * 3];
    private static final int[] LC = new int[ROUND];
    private static final int[] LD = new int[ROUND];

    /**
     * A geyser of magma out of the ground at ({@code x}, {@code y}, {@code z}), {@code height} high: one column, broad at its foot and rippling
     * upward, up in 4 ticks; its head breaks into streams that arc over and rain down; then it thins, comes loose from the ground and falls.
     */
    public static void geyser(FireMesh.Sink sink, double x, double y, double z, double height, double age, int seed) {
        if (age < 0.0 || age > GEYSER_LIFE) {
            return;
        }
        double up = ease(age / 4.0);
        double down = clamp((age - 11.0) / 11.0);
        double top = height * up * (1.0 - 0.85 * down * down);
        if (age < 6.0) {
            FireMesh.shell(sink, x, y + 0.4, z, 1.2 + 0.3 * age, GLOW, 0.55 * (1.0 - age / 6.0), 0.0);
            FireMesh.ring(sink, x, y + 0.12, z, 0, 1, 0, 0.6 + 2.0 * ease(age / 6.0), 0.3, 0.3, 0xFFC46A, 0.8 * (1.0 - age / 6.0));
        }
        if (down < 1.0) {
            FireMesh.shell(sink, x, y + top * 0.5, z, 1.1 + top * 0.26, GLOW, 0.24 * (1.0 - down), 0.0);
            column(sink, x, y, z, top, 0.62 * (1.0 - 0.75 * down), down, age, seed);
        }
        // its head torn into streams, thrown up out of it as it climbs, and the skirt thrown out at its foot
        for (int k = 0; k < 10; k++) {
            int s = seed * 11 + k;
            double a = TURN * (k + 0.6 * rand(s, 1)) / 10.0;
            double out = 0.06 + 0.12 * rand(s, 2);
            gush(sink, x + Math.cos(a) * 0.25, y + height * (0.7 + 0.12 * rand(s, 7)), z + Math.sin(a) * 0.25, Math.cos(a) * out, 0.2 + 0.2 * rand(s, 3), Math.sin(a) * out,
                0.24 + 0.12 * rand(s, 4), 6.0 + 3.0 * rand(s, 8), age - 2.6 - 2.5 * rand(s, 5), y, s);
        }
        for (int k = 0; k < 7; k++) {
            int s = seed * 19 + k;
            double a = TURN * (k + 0.6 * rand(s, 1)) / 7.0;
            double out = 0.12 + 0.07 * rand(s, 2);
            gush(sink, x + Math.cos(a) * 0.5, y, z + Math.sin(a) * 0.5, Math.cos(a) * out, 0.2 + 0.12 * rand(s, 3), Math.sin(a) * out, 0.2, 4.0, age, y, s);
        }
        embers(sink, x, y + top * 0.6, z, 2.0, 2.4, 12, age, GEYSER_LIFE, seed);
        roll(sink, x, y, z, 2.4, 1.1, 0.5, age, GEYSER_LIFE, seed);
        double t = age / GEYSER_LIFE;
        for (int k = 0; k < 2; k++) {
            wisp(sink, x + (k - 0.5) * 0.7, y + top * 0.75 + t, z + (0.5 - k) * 0.4, (k - 0.5) * 0.3, 0.955, 0.0, 2.6 + 1.6 * t, 1.1 + 0.6 * t,
                0.5 * Math.sin(Math.PI * Math.min(1.0, 0.1 + t)), age, seed + 40 + k);
        }
    }

    /** The geyser's column: rings one over another, rippling upward, broad at the foot, swelling at its head; {@code loose} 0 to 1 it comes off the ground. */
    private static void column(FireMesh.Sink sink, double x, double y, double z, double top, double thick, double loose, double age, int seed) {
        int rows = FireMesh.quality > 0.6 ? 9 : 6;
        double[] a = LA;
        double[] b = LB;
        int[] ca = LC;
        int[] cb = LD;
        for (int i = 0; i <= rows; i++) {
            double t = (double) i / rows;
            double h = top * (loose * 0.35 + (1.0 - loose * 0.35) * t);
            double wide = i == rows ? 0.25 : 0.78 + 1.1 * Math.pow(1.0 - t, 5.0) + 0.35 * t;
            double wave = 0.24 * Math.sin(age * 0.9 - h * 1.5 + seed);
            double sx = x + 0.2 * Math.sin(age * 0.5 + h * 0.7 + seed) * t;
            double sz = z + 0.2 * Math.cos(age * 0.45 + h * 0.6 + seed) * t;
            double el = Math.max(1.0E-6, Math.sqrt(sx * sx + sz * sz));
            for (int k = 0; k < ROUND; k++) {
                double c = Math.cos(TURN * k / ROUND);
                double s = Math.sin(TURN * k / ROUND);
                double rough = FireMesh.noise(c * 2.1, h * 0.9 - age * 0.8, s * 2.1, seed);
                double r = thick * wide * (1.0 + wave + 0.55 * rough);
                b[k * 3] = sx + c * r;
                // its head is torn: some of it stands higher
                b[k * 3 + 1] = y + h + (i >= rows - 1 ? thick * 1.5 * FireMesh.noise(c * 2.3, age * 0.4, s * 2.3, seed + 2) : 0.0);
                b[k * 3 + 2] = sz + s * r;
                double facing = Math.abs(c * sx + s * sz) / el;
                cb[k] = 0xFF000000 | melt(0.3 + 0.36 * facing + 0.62 * rough - 0.2 * loose + (i <= 1 ? 0.12 : 0.0));
            }
            if (i > 0) {
                for (int k = 0; k < ROUND; k++) {
                    int n = (k + 1) % ROUND;
                    FireMesh.quad(sink, a[k * 3], a[k * 3 + 1], a[k * 3 + 2], ca[k], b[k * 3], b[k * 3 + 1], b[k * 3 + 2], cb[k], b[n * 3], b[n * 3 + 1], b[n * 3 + 2],
                        cb[n], a[n * 3], a[n * 3 + 1], a[n * 3 + 2], ca[n]);
                }
            }
            double[] ring = a;
            a = b;
            b = ring;
            int[] shade = ca;
            ca = cb;
            cb = shade;
        }
    }

    /** How far behind its head the running magma still stands (blocks): a surge with a tail, not a trail. */
    private static final double SURGE = 4.6;
    private static final int SURGE_ROWS = 12;
    private static final int ACROSS = 11;
    private static final double[] SA = new double[ACROSS * 3];
    private static final double[] SB = new double[ACROSS * 3];
    private static final int[] SC = new int[ACROSS];
    private static final int[] SD = new int[ACROSS];
    private static final double[] WAY = new double[5];

    /** {@link #WAY}: where the way {@code points} passes {@code back} blocks behind its head (ahead of it: straight on), and which way it goes there. */
    private static void way(double[] points, int count, double dx, double dz, double back) {
        WAY[0] = points[0] - dx * back;
        WAY[1] = points[1];
        WAY[2] = points[2] - dz * back;
        WAY[3] = dx;
        WAY[4] = dz;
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
            WAY[0] = points[i * 3 - 3] - ex * u;
            WAY[1] = points[i * 3 - 2] - ey * u;
            WAY[2] = points[i * 3 - 1] - ez * u;
            WAY[3] = ex / e;
            WAY[4] = ez / e;
            left -= e;
            if (left <= 0.0) {
                return;
            }
        }
        WAY[0] -= WAY[3] * left;
        WAY[2] -= WAY[4] * left;
    }

    /**
     * One's body as a surge of magma running along the ground: its way ({@code points}: x, y, z of the feet, newest first): a low, heaving
     * mass that breaks at its head like a wave, magma thrown on ahead of it and up on both sides, fire and smoke
     * streaming off it.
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
        double hx = points[0];
        double hy = points[1];
        double hz = points[2];
        FireMesh.shell(sink, hx, hy + 0.5, hz, 1.8, GLOW, 0.28, 0.0);
        // the melt it runs on
        pool(sink, hx - dx * 0.4, hy, hz - dz * 0.4, 2.3, 12.0 + time, 1000.0, seed);
        double run = 0.0;
        for (int i = 1; i < count && run < SURGE; i++) {
            run += Math.hypot(points[i * 3 - 3] - points[i * 3], points[i * 3 - 1] - points[i * 3 + 2]);
        }
        run = Math.min(SURGE, run + 0.8);
        double nose = 1.15;
        double[] a = SA;
        double[] b = SB;
        int[] ca = SC;
        int[] cb = SD;
        for (int i = 0; i <= SURGE_ROWS; i++) {
            double t = (double) i / SURGE_ROWS;
            double back = (run + nose) * t - nose;
            way(points, count, dx, dz, back);
            double px = WAY[0];
            double py = WAY[1];
            double pz = WAY[2];
            double wx = WAY[3];
            double wz = WAY[4];
            // steep at its nose, highest just behind it, then heaving down to nothing
            double rise = clamp(t / 0.2);
            rise = Math.sin(rise * Math.PI * 0.5);
            double fall = Math.pow(1.0 - 0.94 * t, 1.25);
            double heave = 1.0 + 0.3 * Math.sin(back * 2.3 + time * 0.95 + seed);
            double tall = 1.35 * rise * fall * heave + 0.05;
            double wide = (0.45 + 1.05 * rise) * (1.0 - 0.62 * t);
            double curl = 0.55 * rise * clamp(1.0 - t / 0.34);
            for (int k = 0; k < ACROSS; k++) {
                double c = -Math.cos(Math.PI * k / (ACROSS - 1));
                double s = Math.sin(Math.PI * k / (ACROSS - 1));
                // lumps that run back over it, and boil
                double big = FireMesh.noise(c * 1.5, back * 1.3 + time * 0.75, time * 0.16, seed);
                double fine = FireMesh.noise(c * 3.6, back * 3.1 + time * 1.6, time * 0.3, seed + 5);
                double w = wide * (1.0 + 0.3 * big + 0.16 * fine);
                double up = Math.pow(s, 1.25) * tall * (1.0 + 0.5 * big + 0.28 * fine);
                double over = curl * s * s * (1.0 + 0.8 * big);
                b[k * 3] = px - wz * c * w + wx * over;
                b[k * 3 + 1] = py + 0.03 + Math.max(0.0, up);
                b[k * 3 + 2] = pz + wx * c * w + wz * over;
                // hot where it is torn open, dark where crust forms on what bulges
                cb[k] = 0xFF000000 | melt(0.66 - 0.55 * fine - 0.3 * big + 0.16 * (1.0 - t) - 0.22 * (1.0 - s));
            }
            if (i > 0) {
                for (int k = 0; k < ACROSS - 1; k++) {
                    FireMesh.quad(sink, a[k * 3], a[k * 3 + 1], a[k * 3 + 2], ca[k], b[k * 3], b[k * 3 + 1], b[k * 3 + 2], cb[k], b[k * 3 + 3], b[k * 3 + 4], b[k * 3 + 5],
                        cb[k + 1], a[k * 3 + 3], a[k * 3 + 4], a[k * 3 + 5], ca[k + 1]);
                }
            }
            if (i > 1 && i % 2 == 0 && i < SURGE_ROWS - 1) {
                double side = (rand(seed, 20 + i) - 0.5) * 1.1;
                double lift = tall * Math.pow(Math.sqrt(Math.max(0.0, 1.0 - side * side)), 1.25);
                flame(sink, px + wz * side * wide * 0.8, py + lift * 0.8, pz - wx * side * wide * 0.8, -wx * 0.66, 0.75, -wz * 0.66, 1.15 * (1.0 - 0.5 * t), 0.6 * (1.0 - 0.4 * t), 0.85,
                    time * 1.6, seed + 70 + i);
            }
            double[] ring = a;
            a = b;
            b = ring;
            int[] shade = ca;
            ca = cb;
            cb = shade;
        }
        // its breaking head: magma thrown on ahead of it and up on both sides, again and again
        int thrown = (int) Math.max(8, 16 * FireMesh.quality);
        for (int k = 0; k < thrown; k++) {
            double turn = time / 10.0 + (double) k / thrown;
            int s = seed * 5 + k * 3 + 7 * (int) turn;
            double age = (turn % 1.0) * 10.0;
            double side = 2.0 * rand(s, 1) - 1.0;
            double on = 0.02 + 0.13 * rand(s, 3) * (1.0 - 0.6 * side * side);
            double out = 0.17 * side;
            double from = 0.5 - 0.7 * side * side;
            gush(sink, hx - dz * side * 0.95 + dx * from, hy + 0.55, hz + dx * side * 0.95 + dz * from, -dz * out + dx * on, 0.2 + 0.17 * rand(s, 2), dx * out + dz * on,
                0.13 + 0.12 * rand(s, 4), 4.5, age, hy, s);
        }
        embers(sink, hx, hy + 0.8, hz, 1.8, 1.8, 12, time % 14.0, 14.0, seed + (int) (time / 14.0));
        for (int k = 0; k < 3; k++) {
            way(points, count, dx, dz, Math.min(run, 0.7 + 1.3 * k));
            wisp(sink, WAY[0], WAY[1] + 0.9 - 0.2 * k, WAY[2], -WAY[3] * 0.78, 0.62, -WAY[4] * 0.78, 2.6, 1.2, 0.55, time, seed + 60 + k);
        }
    }

    public static final double PIERCE_LIFE = 16.0;

    /**
     * Meigo's fist through them: an arm of magma driven out of their back along ({@code ux}, {@code uy}, {@code uz}) (unit) from ({@code x},
     * {@code y}, {@code z}), its fist closed at the end of it, magma splashed out ahead in a cone; then it is drawn back into the fist it came from.
     */
    public static void pierce(FireMesh.Sink sink, double x, double y, double z, double ux, double uy, double uz, double strength, double age, int seed) {
        if (age < 0.0 || age > PIERCE_LIFE) {
            return;
        }
        double back = smooth((age - 7.0) / 6.0);
        double out = 2.3 * strength * ease(age / 2.5) * (1.0 - back) - 0.8 * back;
        double melts = clamp((age - 7.0) / (PIERCE_LIFE - 7.0));
        double solid = 1.0 - smooth((age - 10.0) / 4.0);
        if (age < 6.0) {
            double u = age / 6.0;
            FireMesh.shell(sink, x + ux * 0.4, y + uy * 0.4, z + uz * 0.4, strength * (0.7 + 0.9 * u), 0xFFD98A, 0.8 * (1.0 - u), 0.0);
            FireMesh.ring(sink, x + ux * 0.4, y + uy * 0.4, z + uz * 0.4, ux, uy, uz, strength * (0.4 + 1.7 * ease(u)), 0.16 * strength, 0.12 * strength, 0xFFC46A,
                0.85 * (1.0 - u));
        }
        double[] a = RA;
        double[] b = RB;
        int[] ca = KA;
        int[] cb = KB;
        int n = 5;
        for (int i = 0; i <= n; i++) {
            double s = (double) i / n;
            double d = -0.85 + (out + 0.6) * s;
            double r = strength * (0.24 + 0.07 * FireMesh.noise(s * 3.0 - age * 0.3, 0.5, 0.5, seed) + 0.1 * s) * solid * (1.0 - 0.3 * melts * rand(seed, 50 + i));
            hoop(x + ux * d, y + uy * d, z + uz * d, ux, uy, uz, r, 0.95 - 0.3 * melts - 0.14 * rand(seed, 60 + i), 1.0, b, cb);
            if (i > 0) {
                skin(sink, a, ca, b, cb);
            }
            double[] ring = a;
            a = b;
            b = ring;
            int[] shade = ca;
            ca = cb;
            cb = shade;
        }
        if (solid > 0.1) {
            hand(sink, x + ux * out, y + uy * out, z + uz * out, ux, uy, uz, 0.56 * strength * (0.4 + 0.6 * solid), 0.66 - 0.2 * melts, seed);
        }
        FireMesh.basis(ux, uy, uz, B);
        double floor = y - 1.4;
        for (int k = 0; k < 8; k++) {
            int s = seed * 5 + k;
            double w = TURN * (k + 0.6 * rand(s, 1)) / 8.0;
            double wide = 0.1 + 0.14 * rand(s, 2);
            double speed = (0.3 + 0.26 * rand(s, 3)) * strength;
            double cx = B[0] * Math.cos(w) + B[3] * Math.sin(w);
            double cy = B[1] * Math.cos(w) + B[4] * Math.sin(w);
            double cz = B[2] * Math.cos(w) + B[5] * Math.sin(w);
            gush(sink, x + ux * 0.3, y + uy * 0.3, z + uz * 0.3, ux * speed + cx * wide, uy * speed + cy * wide + 0.12, uz * speed + cz * wide, 0.13 * strength, 3.0, age, floor,
                s);
        }
        for (int k = 0; k < 4 && age < 10.0; k++) {
            double w = TURN * (k + rand(seed, 70 + k)) / 4.0;
            double sx = ux + (B[0] * Math.cos(w) + B[3] * Math.sin(w)) * 0.5;
            double sy = uy + (B[1] * Math.cos(w) + B[4] * Math.sin(w)) * 0.5;
            double sz = uz + (B[2] * Math.cos(w) + B[5] * Math.sin(w)) * 0.5;
            double sl = Math.sqrt(sx * sx + sy * sy + sz * sz);
            flame(sink, x + ux * 0.4, y + uy * 0.4, z + uz * 0.4, sx / sl, sy / sl, sz / sl, strength * 2.2 * ease(age / 3.0), strength * 0.7, 0.9 * (1.0 - age / 10.0), age * 2.0,
                seed + 80 + k);
        }
        // the arm drips as it is drawn back
        for (int k = 0; k < 5; k++) {
            double d = -0.6 + 0.55 * k;
            if (d < 2.3 * strength) {
                gush(sink, x + ux * d, y + uy * d - 0.2, z + uz * d, 0.0, 0.0, 0.0, 0.07 * strength, 3.0, age - 5.0 - rand(seed, 90 + k) * 3.0, floor, seed + 31 + k);
            }
        }
        embers(sink, x + ux * out * 0.6, y, z + uz * out * 0.6, 1.7 * strength, 1.4, 12, age, PIERCE_LIFE, seed);
        wisp(sink, x + ux * out * 0.5, y + 0.3, z + uz * out * 0.5, 0.1, 0.99, 0.1, 1.8, 0.8, 0.45 * Math.sin(Math.PI * age / PIERCE_LIFE), age, seed + 90);
    }

    static final double[] B = new double[6];

    /** How big the gathering fist has grown after {@code age} ticks (blocks from its middle to its knuckles). */
    public static double swollen(double age) {
        return 0.24 + 0.36 * ease(age / 40.0);
    }

    /**
     * Dai Funka gathering on the fist at ({@code x}, {@code y}, {@code z}), pointed along ({@code ux}, {@code uy}, {@code uz}) (unit): the fist of
     * magma itself growing round it to {@code radius}, its seams brighter the longer it is held, magma dripping off, embers drawn in to it.
     */
    public static void swell(FireMesh.Sink sink, double x, double y, double z, double ux, double uy, double uz, double radius, double age, int seed) {
        double full = clamp(age / 40.0);
        FireMesh.shell(sink, x, y, z, radius * (1.9 + 0.12 * Math.sin(age * 1.1)), GLOW, 0.2 + 0.14 * full, 0.0);
        hand(sink, x, y, z, ux, uy, uz, radius * (1.0 + 0.025 * Math.sin(age * 1.7)), 0.5 + 0.2 * full + 0.05 * Math.sin(age * 0.9), seed);
        for (int k = 0; k < 3; k++) {
            double turn = age / 11.0 + k / 3.0;
            int s = seed + 3 * k + (int) turn;
            double t = turn % 1.0;
            double off = (rand(s, 1) - 0.5) * radius;
            gush(sink, x + off, y - radius * 0.4, z + (rand(s, 2) - 0.5) * radius, 0.0, 0.0, 0.0, radius * 0.17, 3.5, t * 8.0, y - 1.6, s);
        }
        int n = (int) Math.max(3, 9 * FireMesh.quality);
        for (int k = 0; k < n; k++) {
            double turn = age / 9.0 + rand(seed, 30 + k);
            int s = seed * 3 + k * 11 + (int) turn;
            double t = turn % 1.0;
            double a = TURN * rand(s, 1);
            double tilt = Math.PI * (rand(s, 2) - 0.5);
            double d = radius * (1.0 + 2.6 * (1.0 - t));
            spark(sink, x + Math.cos(a) * Math.cos(tilt) * d, y + Math.sin(tilt) * d, z + Math.sin(a) * Math.cos(tilt) * d, radius * 0.075 * (0.5 + t), melt(0.6 + 0.4 * t),
                clamp(t * 3.0));
        }
        for (int k = 0; k < 4; k++) {
            double a = TURN * (k + 0.5) / 4.0;
            flame(sink, x + Math.cos(a) * radius * 0.45, y + radius * 0.25, z + Math.sin(a) * radius * 0.45, 0.0, 1.0, 0.0, radius * (0.9 + 0.8 * full), radius * 0.6, 0.75,
                age * 1.6, seed + 50 + k);
        }
        wisp(sink, x, y + radius * 1.2, z, 0.0, 1.0, 0.0, radius * 3.0, radius * 1.1, 0.35, age, seed + 60);
    }
}
