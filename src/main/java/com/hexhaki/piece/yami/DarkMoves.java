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
import com.hexhaki.piece.yami.DarkArt.Lie;

/**
 * The Yami Yami no Mi's moves as pictures, built of the darkness itself ({@link DarkArt}): what reaches, holds, bursts, falls and closes,
 * each from its age in ticks. Everything is the one torn, smoking black: the vortex on a black hand, black fire on whoever it holds, the sea
 * on the ground, the twister of the Liberation, the ball. A burst of it is a blast of black smoke torn to rags, never straight rays. Pure and
 * eye-centred, as every mesh is.
 */
public final class DarkMoves {
    private DarkMoves() {
    }

    private static double clamp(double v) {
        return Math.max(0.0, Math.min(1.0, v));
    }

    /** 0 before {@code from}, 1 after {@code to}, easing between. */
    static double ramp(double t, double from, double to) {
        double k = clamp((t - from) / (to - from));
        return k * k * (3.0 - 2.0 * k);
    }

    /** 0 to 1, going hard at once. */
    private static double burstOut(double t, double over) {
        return 1.0 - Math.pow(1.0 - clamp(t / over), 3.0);
    }

    /** Two units across ({@code dx}, {@code dy}, {@code dz}). */
    private static double[][] across(double dx, double dy, double dz) {
        double l = Math.hypot(dx, dz);
        double[] u = l < 1.0E-4 ? new double[] {1.0, 0.0, 0.0} : new double[] {dz / l, 0.0, -dx / l};
        return new double[][] {u, {dy * u[2] - dz * u[1], dz * u[0] - dx * u[2], dx * u[1] - dy * u[0]}};
    }

    /** The {@code i}-th of {@code n} ways out, evenly round, leaning along a direction. */
    private static double[] way(int i, int n, int seed, double dx, double dy, double dz) {
        double h = 1.0 - 2.0 * (i + 0.5) / n;
        double flat = Math.sqrt(1.0 - h * h);
        double a = i * 2.39996 + 0.7 * FireMesh.rand(seed, 1);
        return DarkArt.unit(Math.cos(a) * flat + dx * 0.55, h + dy * 0.55, Math.sin(a) * flat + dz * 0.55);
    }

    // ------------------------------------------------------------------------------------------------------ Z: taken hold of

    public static final int REACH_LIFE = 10;

    /** The dark shot out of a palm at a point {@code age} ticks ago: there in 2, and back. */
    public static void reach(Ink ink, double x, double y, double z, double tx, double ty, double tz, double age, double time, int seed) {
        double out = burstOut(age, 2.5) * (1.0 - ramp(age, 4.0, REACH_LIFE));
        if (out <= 0.02) {
            return;
        }
        double ex = x + (tx - x) * out;
        double ey = y + (ty - y) * out;
        double ez = z + (tz - z) * out;
        pull(ink, x, y, z, ex, ey, ez, 0.13, 0.3, 1.6, time, seed);
        DarkArt.mass(ink, ex, ey, ez, 0.42, 4, time * 1.6, seed + 9);
    }

    /** The dark between a palm and what it pulls: one broad torn rush of it, wider toward them, rags flying off it. {@code run}: which way it runs. */
    private static void pull(Ink ink, double x, double y, double z, double tx, double ty, double tz, double thick, double tip, double run, double time, int seed) {
        double far = Math.sqrt((tx - x) * (tx - x) + (ty - y) * (ty - y) + (tz - z) * (tz - z));
        DarkArt.stream(ink, x, y, z, tx, ty, tz, thick * 1.15, tip * 1.25, Math.min(0.3, far * 0.03), run, time, seed + 1);
        double ux = (tx - x) / Math.max(0.1, far);
        double uy = (ty - y) / Math.max(0.1, far);
        double uz = (tz - z) / Math.max(0.1, far);
        int rags = (int) Math.min(9, far * 0.9);
        for (int i = 0; i < rags; i++) {
            int own = seed + 70 + i * 19;
            double k = (i + 0.3 + 0.5 * FireMesh.rand(own, 1)) / rags;
            double[] d = DarkArt.unit(-run * ux, 0.45 * (i % 2 == 0 ? 1.0 : -1.0) - run * uy, -run * uz);
            DarkArt.lick(ink, x + (tx - x) * k, y + (ty - y) * k, z + (tz - z) * k, d[0], d[1], d[2], 0.5 + (0.5 + tip) * k, 0.07 + tip * 0.16 * k, time * 1.4, own);
        }
    }

    /**
     * Somebody held: the dark running from them into the hand, and over them from the feet up, {@code tight} 0 to 1. Their feet are at
     * ({@code bx}, {@code by}, {@code bz}); they are {@code high} and {@code wide}.
     */
    public static void held(Ink ink, double x, double y, double z, double bx, double by, double bz, double high, double wide, double tight, double time,
                            int seed) {
        pull(ink, x, y, z, bx, by + high * 0.6, bz, 0.12, wide * 0.42, -1.5, time, seed);
        wound(ink, bx, by, bz, high, wide, tight, time, seed);
    }

    /** The dark over a body: black fire standing on it from the feet up, higher the tighter it has them. */
    public static void wound(Ink ink, double bx, double by, double bz, double high, double wide, double tight, double time, int seed) {
        double r = wide * 0.56;
        int n = 12;
        for (int i = 0; i < n; i++) {
            int own = seed + 200 + i * 13;
            double a = i * 2.39996 + 0.4 * FireMesh.rand(own, 1);
            double up = tight * (i / (double) n) * 0.72;
            double c = Math.cos(a);
            double s = Math.sin(a);
            double tall = high * (0.3 + 0.22 * FireMesh.rand(own, 2)) * (0.4 + 0.6 * tight);
            DarkArt.lick(ink, bx + c * r, by + high * up, bz + s * r, c * 0.12, 0.98, s * 0.12, tall, wide * 0.2, time, own);
        }
    }

    /**
     * The arm that holds somebody by the neck, from the elbow ({@code ex}, {@code ey}, {@code ez}) to the fist ({@code x}, {@code y},
     * {@code z}): the dark smoking off it all along, {@code tight} 0 to 1. Nothing of it lies on whoever is held.
     */
    public static void necked(Ink ink, double ex, double ey, double ez, double x, double y, double z, double tight, double time, int seed) {
        for (int i = 0; i < 5; i++) {
            double t = time / 18.0 + i / 5.0;
            double k = t - Math.floor(t);
            int own = seed + 30 + i * 13 + (int) Math.floor(t) * 5;
            double at = 0.1 + 0.8 * FireMesh.rand(own, 1);
            double off = (FireMesh.rand(own, 2) - 0.5) * 0.26;
            DarkArt.smoke(ink, ex + (x - ex) * at + off, ey + (y - ey) * at + 0.06 + 0.16 * k, ez + (z - ez) * at + (FireMesh.rand(own, 3) - 0.5) * 0.26, 0.08 * tight, k, own);
        }
    }

    /** How long the dark driven out of somebody's back by a blow is seen. */
    public static final int THROUGH_LIFE = 14;

    /**
     * A blow gone clean through somebody at ({@code x}, {@code y}, {@code z}) along the unit ({@code dx}, {@code dy}, {@code dz}),
     * {@code age} ticks ago: the dark torn out of their back in a cone of ragged tongues, {@code r} long, the blow itself left in plain sight.
     */
    public static void through(Ink ink, double x, double y, double z, double dx, double dy, double dz, double r, double age, double floor, double time, int seed) {
        double out = burstOut(age, 3.0);
        double back = ramp(age, 4.0, THROUGH_LIFE);
        if (age < 0.0 || back >= 0.99) {
            return;
        }
        double[][] uv = across(dx, dy, dz);
        for (int ring = 0; ring < 3; ring++) {
            int n = 5 + ring * 4;
            double wide = new double[] {0.16, 0.5, 0.95}[ring];
            double tall = r * new double[] {1.0, 0.8, 0.5}[ring];
            for (int i = 0; i < n; i++) {
                int own = seed + ring * 300 + i * 23;
                double a = (i + 0.35 * ring) * Math.PI * 2.0 / n + 0.3 * FireMesh.rand(own, 1);
                double c = Math.cos(a);
                double s = Math.sin(a);
                double[] w = DarkArt.unit(dx + (uv[0][0] * c + uv[1][0] * s) * wide, dy + (uv[0][1] * c + uv[1][1] * s) * wide, dz + (uv[0][2] * c + uv[1][2] * s) * wide);
                double from = r * (0.02 + 0.15 * ring + 0.1 * FireMesh.rand(own, 4) + 0.5 * back) * out;
                double py = y + w[1] * from;
                if (py < floor) {
                    continue;
                }
                double long_ = tall * out * (1.0 - back) * (0.7 + 0.5 * FireMesh.rand(own, 2));
                if (back < 0.3) {
                    DarkArt.lick(ink, x + w[0] * from, py, z + w[2] * from, w[0], w[1], w[2], long_, r * 0.085, time * 1.3, own);
                } else if (i % 3 != 2) { // torn loose
                    DarkArt.shred(ink, x + w[0] * from, py, z + w[2] * from, w[0], w[1], w[2], long_, r * 0.1 * (1.0 - 0.6 * back), own);
                }
            }
        }
        double far = r * (0.3 + 0.25 * back) * out;
        DarkArt.mass(ink, x + dx * far, y + dy * far, z + dz * far, r * 0.2 * out, 2, true, back, time * 1.6, seed + 11);
    }

    /**
     * Somebody kicked away, {@code age} ticks ago, their middle at ({@code x}, {@code y}, {@code z}), flying at ({@code vx}, {@code vy},
     * {@code vz}) a tick: the dark torn off them behind, for {@code life} ticks.
     */
    public static void kicked(Ink ink, double x, double y, double z, double vx, double vy, double vz, double wide, double age, int life, double time, int seed) {
        double left = ramp(age, 0.5, 3.0) * (1.0 - ramp(age, life * 0.45, life)); // (the foot itself is seen first)
        double speed = Math.sqrt(vx * vx + vy * vy + vz * vz);
        if (age < 0.0 || left <= 0.02) {
            return;
        }
        double back = Math.min(age, 4.0) * Math.min(1.0, speed / 1.2);
        double[] d = speed < 0.05 ? new double[] {0.0, 1.0, 0.0} : DarkArt.unit(-vx, -vy + 0.12 * speed, -vz);
        double tail = (0.7 + Math.min(3.6, speed * back * 0.55)) * left;
        DarkArt.stream(ink, x, y, z, x + d[0] * tail, y + d[1] * tail, z + d[2] * tail, wide * 0.5 * left, 0.03, 0.25, 1.8, time, seed + 1);
        for (int i = 0; i < 9; i++) {
            int own = seed + 40 + i * 19;
            double a = i * 2.39996;
            double[][] uv = across(d[0], d[1], d[2]);
            double c = Math.cos(a) * wide * 0.42;
            double s = Math.sin(a) * wide * 0.42;
            double[] w = DarkArt.unit(d[0] + uv[0][0] * c * 0.8 + uv[1][0] * s * 0.8, d[1] + 0.2 + uv[0][1] * c * 0.8 + uv[1][1] * s * 0.8, d[2] + uv[0][2] * c * 0.8 + uv[1][2] * s * 0.8);
            DarkArt.lick(ink, x + uv[0][0] * c + uv[1][0] * s, y + uv[0][1] * c + uv[1][1] * s, z + uv[0][2] * c + uv[1][2] * s, w[0], w[1], w[2],
                tail * (0.45 + 0.4 * FireMesh.rand(own, 1)), wide * 0.17 * left, time * 1.3, own);
        }
    }

    /** Something drawn into ({@code tx}, {@code ty}, {@code tz}): a clot of it with a tail, {@code k} 0 to 1 of the way, {@code size} across. */
    public static void drawnIn(Ink ink, double x, double y, double z, double tx, double ty, double tz, double size, double k, double time, int seed) {
        double at = k * k;
        double left = Math.max(0.0, at - 0.35);
        double mx = x + (tx - x) * at;
        double my = y + (ty - y) * at;
        double mz = z + (tz - z) * at;
        double big = size * (1.0 - 0.65 * k);
        DarkArt.stream(ink, mx, my, mz, x + (tx - x) * left, y + (ty - y) * left, z + (tz - z) * left, big * 0.4, big * 0.04, size * 0.3, -1.2, time, seed);
        DarkArt.mass(ink, mx, my, mz, big * 0.62, 3, time * 2.0, seed + 3);
    }

    /**
     * The vortex open before a palm along the unit ({@code nx}, {@code ny}, {@code nz}), {@code r} across, {@code open} 0 to 1, drawing the
     * air in from {@code from} blocks off; the light fails round it.
     */
    public static void vortex(Ink ink, double x, double y, double z, double nx, double ny, double nz, double r, double open, double from, double floor, double time,
                              int seed) {
        if (open <= 0.01) {
            return;
        }
        DarkArt.gloom(ink, x, y, z, r * 2.3, 0.5 * open, floor);
        DarkArt.inhale(ink, x, y, z, nx, ny, nz, from * clamp(open * 1.4), 34, 0.055 + r * 0.014, floor, time, seed + 77);
        DarkArt.wheel(ink, x, y, z, nx, ny, nz, r, open, time * 0.19, time, seed);
    }

    // ------------------------------------------------------------------------------------------------------ the bursts

    public static double burstLife(double r) {
        return 18.0 + 1.6 * r;
    }

    /**
     * A burst of it, {@code r} across at its widest, {@code age} ticks old, leaning along ({@code dx}, {@code dy}, {@code dz}), over the
     * ground at the height {@code floor}: black smoke out of nothing, heap upon heap, tongues torn off it every way; a breath of stillness;
     * then it tears to rags, which go up.
     */
    public static void burst(Ink ink, double x, double y, double z, double dx, double dy, double dz, double r, double age, double floor, double time,
                             int seed) {
        blast(ink, x, y, z, dx, dy, dz, r, age, 4.0, burstLife(r), r < 2.2 ? 8 : 12, floor, time, seed);
    }

    private static void blast(Ink ink, double x, double y, double z, double dx, double dy, double dz, double r, double age, double opens, double life, int heaps,
                              double floor, double time, int seed) {
        double out = burstOut(age, opens);
        double back = ramp(age, opens + 2.0, life);
        if (age < 0.0 || out <= 0.01 || back >= 0.995) {
            return;
        }
        DarkArt.gloom(ink, x, y, z, r * 1.8 * out, 0.6 * (1.0 - back), floor);
        // tongues of it torn off outward, behind the heaps
        int tongues = heaps + 4;
        for (int i = 0; i < tongues; i++) {
            int own = seed + 700 + i * 29;
            double[] d = way(i, tongues, own, dx * 0.7, dy * 0.7 + 0.25, dz * 0.7);
            double from = r * 0.55 * out;
            double py = y + d[1] * from;
            if (py < floor - 0.1 || d[1] < -0.35) {
                continue;
            }
            double[] w = DarkArt.unit(d[0], d[1] + 0.35 + 0.8 * back, d[2]);
            DarkArt.lick(ink, x + d[0] * from, py, z + d[2] * from, w[0], w[1], w[2], r * (0.6 + 0.5 * FireMesh.rand(own, 3)) * out * (1.0 - back), r * 0.16 * (1.0 - back), time * 1.3,
                own);
        }
        // the heaps: one in the middle, the rest out round it, each going in its own time
        for (int i = 0; i <= heaps; i++) {
            int own = seed + 20 + i * 17;
            double[] d = i == 0 ? new double[] {0.0, 0.0, 0.0} : way(i - 1, heaps, own, dx * 0.8, dy * 0.8 + 0.15, dz * 0.8);
            double own_ = i == 0 ? back : ramp(age, opens + 1.0 + 5.0 * FireMesh.rand(own, 4), life - 4.0 * FireMesh.rand(own, 5));
            double wide = r * (i == 0 ? 0.55 : 0.27 + 0.15 * FireMesh.rand(own, 6)) * out;
            double off = r * 0.55 * out * (1.0 + 0.25 * back);
            double py = Math.max(floor + wide * 0.55, y + d[1] * off + r * 0.5 * own_ * own_);
            DarkArt.mass(ink, x + d[0] * off, py, z + d[2] * off, wide, i % 2 == 0 ? 3 : 0, i % 3 == 1, own_, time * 1.4, own);
        }
        rags(ink, x, y, z, dx, dy, dz, r, age, opens, floor, time, seed);
    }

    /** Rags of it, thrown further than it reaches, going up as they thin out. */
    private static void rags(Ink ink, double x, double y, double z, double dx, double dy, double dz, double r, double age, double opens, double floor, double time,
                             int seed) {
        for (int i = 0; i < 20; i++) {
            int own = seed + 400 + i * 7;
            double[] d = way(i, 20, own, dx, dy + 0.3, dz);
            double far = r * (0.75 + 0.75 * FireMesh.rand(own, 3)) * burstOut(age, opens * 2.4);
            double size = Math.min(0.55, r * (0.045 + 0.06 * FireMesh.rand(own, 4))) * (1.0 - ramp(age, 7.0, 20.0 + 6.0 * FireMesh.rand(own, 5)));
            double py = y + d[1] * far + 0.03 * age + 0.004 * age * age;
            if (size > 0.012 && py > floor) {
                DarkArt.scrap(ink, x + d[0] * far, py, z + d[2] * far, size, own, time);
            }
        }
    }

    // ------------------------------------------------------------------------------------------------------ X: the black hole

    /** How wide a pit is {@code age} into its {@code life}. */
    public static double pitSize(double r, double age, double life) {
        double k = clamp(age / 7.0);
        double open = 1.0 + 2.2 * Math.pow(k - 1.0, 3.0) + 1.2 * (k - 1.0) * (k - 1.0); // a little too far, and back
        return r * Math.max(0.0, open) * (1.0 - ramp(age, life - 5.0, life + 3.0));
    }

    /** The pit in the ground: a small sea of it over the hole, black fire standing up round it as it opens and low after that. */
    public static void pit(Ink ink, double x, double y, double z, double r, double age, double life, double time, int seed, Lie lie) {
        double size = pitSize(r, age, life);
        if (size < 0.1) {
            return;
        }
        double up = burstOut(age, 5.0) * (1.0 - 0.6 * ramp(age, 9.0, 26.0)) * (1.0 - ramp(age, life - 8.0, life));
        DarkArt.gloom(ink, x, y + 0.6, z, size * 1.5, 0.45, y);
        DarkArt.sea(ink, x, y, z, size, 20, 3.4 * up, time, seed, lie);
    }

    /**
     * The darkness spread on the ground to {@code r}; {@code shut}: 0 open to 1 shut, all of it running together and standing up over its
     * middle as a twister.
     */
    public static void spread(Ink ink, double x, double y, double z, double r, double shut, double time, int seed, Lie lie) {
        double size = r * (1.0 - 0.8 * shut * shut);
        DarkArt.gloom(ink, x, y + 1.0, z, Math.min(size, 5.0) * 1.3, 0.35, y);
        DarkArt.sea(ink, x, y, z, size, (int) Math.min(40.0, 10.0 + size * 2.4), Math.min(3.4, 1.0 + size * 0.2), time, seed, lie);
        if (shut > 0.05) {
            DarkArt.column(ink, x, y, z, 0.5 + 1.1 * shut, 1.0 + 9.0 * shut, time * 1.5, seed + 31);
        }
    }

    // ------------------------------------------------------------------------------------------------------ C: liberation

    /** How far behind its head a torrent reaches. */
    public static final double TORRENT_BODY = 22.0;

    /**
     * The Hoard in the air: a torrent of it {@code r} thick with its head at ({@code x}, {@code y}, {@code z}), going along the unit
     * ({@code ux}, {@code uy}, {@code uz}), and {@code body} blocks of it behind its head, over the ground at the height {@code floor}: the
     * twister lying on its side, torn and slashed with grey, rags of it flying off back, and a heap of it boiling at its head.
     */
    public static void torrent(Ink ink, double x, double y, double z, double ux, double uy, double uz, double r, double body, double floor, double time,
                               int seed) {
        if (body <= 0.2) {
            return;
        }
        double[][] uv = across(ux, uy, uz);
        double bx = x - ux * body;
        double by = y - uy * body;
        double bz = z - uz * body;
        double size = r * 0.62 * Math.min(1.0, 0.3 + body / 6.0);
        DarkArt.twister(ink, bx, by, bz, ux, uy, uz, size, body, 0.16, time, seed);
        // rags torn off it, back
        int tongues = (int) Math.min(16, 3 + body * 0.8);
        for (int i = 0; i < tongues; i++) {
            int own = seed + 800 + i * 19;
            double b = body * (i + 0.5 + 0.4 * FireMesh.rand(own, 1)) / tongues;
            double a = i * 2.4 + time * 0.3;
            double c = Math.cos(a);
            double s = Math.sin(a);
            double wide = size * (0.35 + 0.5 * (1.0 - b / body));
            double px = uv[0][0] * c + uv[1][0] * s;
            double py = uv[0][1] * c + uv[1][1] * s;
            double pz = uv[0][2] * c + uv[1][2] * s;
            double oy = y - uy * b + py * wide;
            if (oy > floor) {
                double[] w = DarkArt.unit(px * 0.7 - ux * 0.9, py * 0.7 - uy * 0.9 + 0.25, pz * 0.7 - uz * 0.9);
                DarkArt.lick(ink, x - ux * b + px * wide, oy, z - uz * b + pz * wide, w[0], w[1], w[2], r * (0.7 + 0.6 * FireMesh.rand(own, 2)) * Math.min(1.0, 0.1 + (body - b) / 7.0),
                    r * 0.17 * Math.min(1.0, 0.2 + (body - b) / 7.0), time * 1.5, own);
            }
        }
        // its head
        double head = r * 0.72 * Math.min(1.0, body / 3.0);
        for (int i = 0; i < 5; i++) {
            int own = seed + 30 + i * 13;
            double a = i * Math.PI * 2.0 / 4.0 + time * 0.35;
            double off = i == 4 ? 0.0 : head * 0.5;
            double c = Math.cos(a) * off;
            double s = Math.sin(a) * off;
            double wide = head * (i == 4 ? 0.85 : 0.6);
            double b = i == 4 ? 0.0 : head * 0.6;
            double py = Math.max(floor + wide * 0.6, y - uy * b + uv[0][1] * c + uv[1][1] * s);
            DarkArt.mass(ink, x - ux * b + uv[0][0] * c + uv[1][0] * s, py, z - uz * b + uv[0][2] * c + uv[1][2] * s, wide, 2, time * 2.0, own);
        }
    }

    /** How big the Hoard gathered over a raised hand is, {@code age} ticks into the call, of a Hoard {@code held} 0 to 100. */
    public static double callSize(double held, double age) {
        return (0.45 + 1.5 * clamp(held / 100.0)) * burstOut(age, 18.0);
    }

    /** The Hoard called up over a hand at ({@code x}, {@code y}, {@code z}). */
    public static void call(Ink ink, double x, double y, double z, double held, double age, double floor, double time, int seed) {
        double r = callSize(held, age);
        double cy = y + 0.5 + r;
        DarkArt.gloom(ink, x, cy, z, r * 3.0, 0.6, floor);
        DarkArt.inhale(ink, x, cy, z, 0.0, 0.0, 0.0, r * 3.0 + 1.5, 18, 0.05 + r * 0.05, floor, time, seed + 300);
        DarkArt.stream(ink, x, y, z, x, cy - r * 0.3, z, 0.1, 0.16 + r * 0.2, 0.2, 1.3, time, seed + 1);
        for (int k = 0; k < 4; k++) {
            double a = k * 1.571 + time * 0.07;
            DarkArt.mass(ink, x + Math.cos(a) * r * 0.5, cy + 0.2 * r * Math.sin(k * 2.3), z + Math.sin(a) * r * 0.5, r * 0.6, 3, time * 1.4, seed + 40 + k * 23);
        }
        DarkArt.mass(ink, x, cy, z, r * 0.9, 7, time * 1.4, seed);
    }

    /**
     * A mass of it coming down on ({@code x}, {@code y}, {@code z}) out of ({@code ax}, {@code ay}, {@code az}) above, {@code age} into its
     * {@code fall}: a heap of black fire, its tongues streaming up behind it, out of a cloud that opens where it starts.
     */
    public static void mass(Ink ink, double x, double y, double z, double ax, double ay, double az, double r, double age, double fall, double time, int seed) {
        double k = clamp(age / fall);
        double left = 1.0 - Math.pow(k, 1.5);
        double cloud = burstOut(age, 4.0) * (1.0 - ramp(age, fall, fall + 10.0));
        if (cloud > 0.02) {
            DarkArt.mass(ink, x + ax, y + ay, z + az, r * 1.3 * cloud, 3, time, seed + 3);
            DarkArt.mass(ink, x + ax + r, y + ay + 0.3 * r, z + az - 0.5 * r, r * 0.85 * cloud, 2, false, time, seed + 4);
            DarkArt.mass(ink, x + ax - r, y + ay + 0.2 * r, z + az + 0.5 * r, r * 0.8 * cloud, 0, false, time, seed + 5);
        }
        if (age >= fall) {
            return;
        }
        double l = Math.sqrt(ax * ax + ay * ay + az * az);
        double ux = ax / l;
        double uy = ay / l;
        double uz = az / l;
        double px = x + ax * left;
        double py = y + ay * left + r * 0.4;
        double pz = z + az * left;
        double big = r * 0.6 * burstOut(age, 3.0);
        double tail = Math.min(l * (1.0 - left), 4.0 * r);
        if (tail > 0.5) {
            DarkArt.stream(ink, px, py, pz, px + ux * tail, py + uy * tail, pz + uz * tail, big * 0.6, 0.08, r * 0.35, 1.5, time, seed + 60);
            for (int i = 0; i < 6; i++) {
                int own = seed + 80 + i * 17;
                double a = i * Math.PI / 3.0 + time * 0.1;
                double c = Math.cos(a);
                double s = Math.sin(a);
                double[] w = DarkArt.unit(ux + c * 0.25, uy, uz + s * 0.25);
                DarkArt.lick(ink, px + c * big * 0.6, py, pz + s * big * 0.6, w[0], w[1], w[2], Math.min(tail, r * (1.5 + 0.8 * FireMesh.rand(own, 1))), r * 0.2, time * 1.5, own);
            }
        }
        DarkArt.mass(ink, px, py, pz, big, 0, time * 2.0, seed);
    }

    // ------------------------------------------------------------------------------------------------------ V: sink

    /** Its master is under here ({@code age} ticks): a small sea of it, low fire on it. */
    public static void under(Ink ink, double x, double y, double z, double age, double time, int seed) {
        double open = burstOut(age, 5.0);
        DarkArt.sea(ink, x, y, z, 1.4 * open, 10, 1.9 - 1.25 * ramp(age, 5.0, 14.0), time, seed, null);
    }

    public static final int RISE_LIFE = 24;

    /** Up out of the ground: a twister of it stands up round them and tears away upward. */
    public static void rise(Ink ink, double x, double y, double z, double r, double age, double time, int seed) {
        double up = burstOut(age, 4.0) * (1.0 - ramp(age, 7.0, RISE_LIFE));
        if (up <= 0.02) {
            return;
        }
        DarkArt.sea(ink, x, y, z, r * 0.8 * (0.3 + 0.7 * up), 14, 2.6 * up, time, seed, null);
        double thin = 1.0 - ramp(age, 3.0, 11.0);
        if (thin > 0.03) {
            DarkArt.column(ink, x, y + 1.2 * (1.0 - thin), z, r * 0.36 * thin, 5.2 * burstOut(age, 3.5), time * 1.6, seed + 200);
        }
        rags(ink, x, y + 1.6, z, 0.0, 1.2, 0.0, r * 0.9, age, 4.0, y, time, seed + 300);
    }

    // ------------------------------------------------------------------------------------------------------ B: devour

    /** How far the maw is open, {@code age} of its {@code life}. */
    public static double mawOpen(double age, double life) {
        return burstOut(age, 4.0) * (1.0 - ramp(age, life, life + 5.0));
    }

    /**
     * The maw before its master's chest, open along the unit ({@code nx}, {@code ny}, {@code nz}): the vortex at its fiercest, a second wheel
     * of it behind turning the other way round, and everything about it drawn in.
     */
    public static void maw(Ink ink, double x, double y, double z, double nx, double ny, double nz, double r, double open, double floor, double time, int seed) {
        if (open <= 0.03) {
            return;
        }
        DarkArt.gloom(ink, x, y, z, r * 2.6, 0.6 * open, floor);
        DarkArt.inhale(ink, x, y, z, nx, ny, nz, 5.5 * open, 38, 0.085, floor, time * 1.5, seed + 77);
        DarkArt.wheel(ink, x - nx * 0.18, y - ny * 0.18, z - nz * 0.18, nx, ny, nz, r * 1.3, open, time * 0.15 + 0.4, time, seed + 500);
        DarkArt.wheel(ink, x, y, z, nx, ny, nz, r, open, time * 0.34, time, seed);
    }

    public static final int GULP_LIFE = 11;

    /** A blow swallowed: it comes off the one who struck it and goes down into the hand. */
    public static void gulp(Ink ink, double x, double y, double z, double tx, double ty, double tz, double size, double age, double time, int seed) {
        double k = clamp(age / GULP_LIFE);
        for (int i = 0; i < 4; i++) {
            double own = clamp(k * 1.35 - i * 0.1);
            if (own > 0.0 && own < 1.0) {
                double side = (i - 1.5) * 0.5 * (1.0 - own);
                drawnIn(ink, x + side, y + side * 0.5, z - side, tx, ty, tz, size * (1.0 - 0.12 * i), own, time, seed + i * 71);
            }
        }
    }

    // ------------------------------------------------------------------------------------------------------ N: singularity

    /** The dark pressed between two hands, {@code age} of {@code ticks}: from a raging heap down to a ball. */
    public static void pressed(Ink ink, double x, double y, double z, double age, double ticks, double floor, double time, int seed) {
        double k = clamp(age / ticks);
        double big = (0.66 - 0.36 * k * k) * burstOut(age, 4.0);
        DarkArt.gloom(ink, x, y, z, big * 3.0, 0.4 + 0.4 * k, floor);
        DarkArt.inhale(ink, x, y, z, 0.0, 0.0, 0.0, 2.6, 18, 0.07, floor, time * 1.6, seed + 300);
        if (k < 0.72) {
            DarkArt.mass(ink, x, y, z, big, 6, time * 2.5, seed);
        } else {
            DarkArt.ball(ink, x, y, z, big, 1.0, time * 2.0, seed);
        }
    }

    /** The ball thrown along a unit, {@code gone} blocks out. */
    public static void ball(Ink ink, double x, double y, double z, double ux, double uy, double uz, double r, double gone, double floor, double time,
                            int seed) {
        r *= 0.4 + 0.6 * clamp(gone / 5.0); // (out of the hands as small as they pressed it)
        double tail = Math.min(gone, 6.0);
        if (tail > 0.4) {
            DarkArt.stream(ink, x, y, z, x - ux * tail, y - uy * tail, z - uz * tail, r * 0.7, 0.05, r * 0.8, 1.6, time, seed + 9);
        }
        DarkArt.ball(ink, x, y, z, r, 1.0, time * 1.5, seed);
    }

    /**
     * It hangs, {@code t} ticks in of {@code hangs}, drawing from {@code reach} round: the ball, the air torn to streaks running into it from
     * every side; then, past {@code hangs}, all of that gone: a perfect ball shrinking without a sound.
     */
    public static void hang(Ink ink, double x, double y, double z, double t, int hangs, double reach, double floor, double time, int seed) {
        double r = YamiClock.hanging(t, hangs);
        double quiet = ramp(t, hangs - 1.0, hangs + 3.0);
        y = Math.max(y, floor + r * 1.2); // (clear of the ground, which would cut it straight)
        DarkArt.gloom(ink, x, y, z, reach * (0.55 + 0.25 * quiet), 0.5 + 0.35 * quiet, floor);
        if (quiet < 1.0) {
            DarkArt.inhale(ink, x, y, z, 0.0, 0.0, 0.0, reach * 0.62 * Math.min(1.0, t / 8.0), (int) (54 * (1.0 - quiet)), 0.16, floor, time, seed + 500);
        }
        DarkArt.ball(ink, x, y, z, r, 1.0 - quiet, time * 2.0, seed);
    }

    public static double novaLife(double r) {
        return 24.0 + 0.9 * r;
    }

    /** It blows, {@code r} across: a black sun of smoke where the ball was, everything within it gone from sight; and then it tears away. */
    public static void nova(Ink ink, double x, double y, double z, double r, double age, double floor, double time, int seed) {
        blast(ink, x, y, z, 0.0, 0.0, 0.0, r * 1.2, age, 6.0, novaLife(r), 18, floor, time, seed);
    }

    // ------------------------------------------------------------------------------------------------------ on its master

    /** Awake ({@code rise} 0 to 1): a sea of it lies round their feet, low fire standing on its edge; they themselves are left clear. */
    public static void awake(Ink ink, double x, double y, double z, double rise, double time, int seed) {
        if (rise <= 0.03) {
            return;
        }
        DarkArt.sea(ink, x, y, z, 2.3 * rise, 12, 1.0 * rise, time, seed + 1400, null);
    }

    // ------------------------------------------------------------------------------------------------------ the Black World

    private static final int JOINTS = 24;
    private static final double[] LINE = new double[JOINTS * 3];
    private static final double[] WIDE = new double[JOINTS];

    /**
     * The Black World over the ground at ({@code x}, {@code y}, {@code z}), {@code age} ticks in, its fist closing from {@code fist} on
     * (negative: not yet): the black sun {@link YamiClock#SUN_HIGH} up, everything running up into it, and under it all the hand.
     */
    public static void world(Ink ink, double x, double y, double z, double wide, double age, double fist, double time, int seed, Lie lie) {
        double grow = ramp(age, 2.0, YamiClock.WORLD_DARK + 6.0);
        double shut = fist < 0.0 ? 0.0 : clamp((age - fist) / YamiClock.WORLD_FIST);
        double gone = fist < 0.0 ? 0.0 : ramp(age, fist + YamiClock.WORLD_FIST, fist + YamiClock.WORLD_FIST + 9.0);
        double left = grow * (1.0 - gone);
        double sy = y + YamiClock.SUN_HIGH;
        // the edge of it: black fire standing all round
        for (int k = 0; k < 30; k++) {
            int own = seed + 5000 + k * 29;
            double a = k * Math.PI / 15.0 + 0.2 * FireMesh.rand(own, 1);
            double px = Math.cos(a) * wide;
            double pz = Math.sin(a) * wide;
            double low = y + (lie == null ? 0.0 : lie.at(px, pz));
            DarkArt.lick(ink, x + px, low - 0.2, z + pz, -Math.cos(a) * 0.1, 0.99, -Math.sin(a) * 0.1, (4.0 + 6.0 * FireMesh.rand(own, 2)) * left, 0.9 + 0.5 * FireMesh.rand(own, 3), time * 0.6,
                own);
        }
        // what is on the ground goes up to the sun
        if (left > 0.05) {
            DarkArt.inhale(ink, x, sy, z, 0.0, -0.9, 0.0, 15.0 * left, 44, 0.42, y, time * 0.7, seed + 3000);
        }
        double r = YamiClock.SUN_SIZE * grow * (1.0 - 0.55 * shut) * (1.0 - gone);
        if (r > 0.05) {
            DarkArt.ball(ink, x, sy, z, r, 1.0, time, seed);
        }
        hand(ink, x, y, z, YamiClock.SUN_HIGH, ramp(age, YamiClock.WORLD_DARK, YamiClock.WORLD_DARK + 34.0), shut, 1.0 - gone, time, seed + 7000, lie);
    }

    /**
     * Its master's own hand, of the dark, as tall as a tower: out of the ground under all of them, open under the black sun ({@code high}
     * up), {@code up} 0 to 1; {@code shut} 0 to 1: the fingers close over it.
     */
    private static void hand(Ink ink, double x, double y, double z, double high, double up, double shut, double left, double time, int seed, Lie lie) {
        if (up <= 0.02 || left <= 0.02) {
            return;
        }
        DarkArt.sea(ink, x, y, z, 5.0 * up * left, 16, 2.6, time, seed + 300, lie);
        double palm = y + (high - 7.6) * up;
        double close = shut * shut * (3.0 - 2.0 * shut);
        int n = 14;
        for (int i = 0; i < n; i++) {
            double s = i / (double) (n - 1);
            LINE[i * 3] = x + 0.35 * Math.sin(s * 3.0 + time * 0.03);
            LINE[i * 3 + 1] = y - 0.4 + (palm + 1.2 - y) * s;
            LINE[i * 3 + 2] = z;
            WIDE[i] = (1.35 + 1.5 * (s - 0.35) * (s - 0.35) + 1.1 * Math.pow(s, 4.0)) * left;
        }
        DarkArt.limb(ink, LINE, WIDE, n, 9.0, time, seed);
        for (int i = 0; i < 4; i++) { // the palm
            double a = i * 1.571 + 0.5;
            DarkArt.mass(ink, x + Math.cos(a) * 1.3 * up, palm + 0.4, z + Math.sin(a) * 1.3 * up, 1.75 * up * left, 0, time, seed + 1 + i);
        }
        for (int f = 0; f < 5; f++) {
            boolean thumb = f == 4;
            double a = thumb ? -2.2 : -0.25 + f * 0.9;
            double c = Math.cos(a);
            double s = Math.sin(a);
            double from = 2.3 * up;
            double length = (thumb ? 8.4 : 11.4 - 0.6 * Math.abs(f - 1.5)) * up;
            double px = x + c * from;
            double py = palm + 0.3;
            double pz = z + s * from;
            // out from the palm, then up, and over the sun as it closes
            double lean = Math.toRadians(8.0 - 2.0 * close);
            double step = length / (JOINTS - 1);
            for (int i = 0; i < JOINTS; i++) {
                double t = i / (double) (JOINTS - 1);
                double knuckle = 1.0 + 0.2 * Math.exp(-Math.pow((t - 0.36) * 11.0, 2.0)) + 0.14 * Math.exp(-Math.pow((t - 0.68) * 12.0, 2.0));
                LINE[i * 3] = px;
                LINE[i * 3 + 1] = py;
                LINE[i * 3 + 2] = pz;
                WIDE[i] = 0.85 * (1.0 - 0.42 * t) * knuckle * Math.min(1.0, (1.0 - t) * 7.0 + 0.1) * up * left;
                px += c * Math.cos(lean) * step;
                pz += s * Math.cos(lean) * step;
                py += Math.sin(lean) * step;
                double joint = Math.exp(-Math.pow((t - 0.06) * 9.0, 2.0)) * 34.0 + Math.exp(-Math.pow((t - 0.36) * 9.0, 2.0)) * (26.0 + 46.0 * close)
                    + Math.exp(-Math.pow((t - 0.68) * 9.0, 2.0)) * (14.0 + 66.0 * close) + 1.5 * Math.sin(time * 0.05 + f);
                lean += Math.toRadians(joint) * 5.1 / (JOINTS - 1);
            }
            DarkArt.limb(ink, LINE, WIDE, JOINTS, 12.0, time, seed + 20 + f * 7);
        }
    }
}
