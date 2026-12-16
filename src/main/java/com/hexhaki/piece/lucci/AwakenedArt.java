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
 * The awakened leopard's moves as 3D geometry (FireMesh's quads, as every fruit's effects are drawn), positions relative to the camera,
 * ages in ticks; pure, so the tests count what each draws. Matched to HexB1tDev's recordings of the moves: Six Styles' blows burst in
 * billowing violet flame with long blades of light across them and violet sparks crackling off, the fifth driving a tunnel of violet
 * lightning on through; Finger Pistol's jabs flash white and throw red splinters, its finishing thrust a golden crescent; Sonic Kick's
 * bolt a white-cyan streak wound with red lightning that bursts in a pink flash, white smoke, red lightning and cyan shards; Infinity
 * Drive's blur, red flashes, a golden starburst and a dome of violet flame; Heaven's Demise's violet orb, orange crescents round the one
 * caught in the air, the Sky Walk's rings, a gold crown at the top of the sky, the dive's pillar and the ground's white blast with its
 * splashes of fire, red lightning and confetti of sparks. Everything lives in the air where it happens: nothing is laid along the ground
 * as a trail, and no black ink lines are drawn round a hit.
 */
public final class AwakenedArt {
    private AwakenedArt() {
    }

    /** The awakened leopard's violet flame, darkest first (FireMesh's band order). */
    public static final int[] VIOLET_FLAME = {0x231064, 0x301687, 0x3F1DAB, 0x5129CC, 0x683CE8, 0x8562F5, 0xAC92FC, 0xDCD0FF};
    public static final int WHITE = 0xFFFFFF;
    public static final int LILAC = 0xB9A2FF;
    public static final int VIOLET = 0x5B2FD9;
    public static final int DEEP = 0x2E1470;
    public static final int RED = 0xFF2236;
    public static final int DEEP_RED = 0x9C0718;
    public static final int GOLD = 0xFFD43B;
    public static final int ORANGE = 0xFF8A1C;
    public static final int CYAN = 0x8BEFFF;
    public static final int PINK = 0xF6B9FF;

    public static final double SIX_LIFE = 14.0;
    public static final double TUNNEL_LIFE = 18.0;
    public static final double JAB_LIFE = 9.0;
    public static final double FINAL_LIFE = 16.0;
    public static final double WALL_LIFE = 14.0;
    public static final double KICK_LIFE = 7.0;
    public static final double BOLT_BURST_LIFE = 24.0;
    public static final double DASH_LIFE = 7.0;
    public static final double FLASH_LIFE = 8.0;
    public static final double STAR_LIFE = 32.0;
    public static final double ORB_LIFE = 18.0;
    public static final double STRIKE_LIFE = 10.0;
    public static final double STEP_LIFE = 9.0;
    public static final double CROWN_LIFE = 22.0;
    public static final double PILLAR_LIFE = 20.0;
    public static final double BLAST_LIFE = 80.0;

    static final double[] B = new double[6];

    static double clamp(double v) {
        return v < 0.0 ? 0.0 : v > 1.0 ? 1.0 : v;
    }

    static double ease(double u) {
        double t = clamp(u);
        return 1.0 - (1.0 - t) * (1.0 - t);
    }

    static double r(int seed, int i) {
        return FireMesh.rand(seed, i);
    }

    static int many(double n) {
        return (int) Math.max(1, Math.round(n * FireMesh.quality));
    }

    static final double[] BOLT_XYZ = new double[12];
    static final int[] BOLT_ARGB = new int[4];

    /**
     * A jagged bolt of lightning from A to B in {@code segments} pieces, each corner thrown off the line by up to {@code jitter} of a
     * piece's length: each piece two glowing blades crossed square to each other (so it has body from any side), {@code core} along
     * its middle fading to {@code edge} and clear at its sides, {@code radius} wide.
     */
    public static void crackle(FireMesh.Sink sink, double ax, double ay, double az, double bx, double by, double bz, int segments, double jitter,
                               double radius, int core, int edge, double alpha, int seed) {
        double dx = bx - ax;
        double dy = by - ay;
        double dz = bz - az;
        double len = Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (len < 1.0E-4 || alpha < 0.004) {
            return;
        }
        double[] b = new double[6];
        FireMesh.basis(dx / len, dy / len, dz / len, b);
        double px = ax;
        double py = ay;
        double pz = az;
        double piece = len / segments;
        int c = FireMesh.argb(alpha, core);
        int rim = FireMesh.argb(alpha * 0.4, edge);
        for (int i = 1; i <= segments; i++) {
            double t = i / (double) segments;
            double off = i == segments ? 0.0 : jitter * piece;
            double s1 = (r(seed, i * 2) - 0.5) * 2.0 * off;
            double s2 = (r(seed, i * 2 + 1) - 0.5) * 2.0 * off;
            double qx = ax + dx * t + b[0] * s1 + b[3] * s2;
            double qy = ay + dy * t + b[1] * s1 + b[4] * s2;
            double qz = az + dz * t + b[2] * s1 + b[5] * s2;
            double w0 = radius * (1.0 - 0.45 * (t - 1.0 / segments));
            double w1 = radius * (1.0 - 0.45 * t);
            for (int plane = 0; plane < 2; plane++) {
                double ox = b[plane * 3];
                double oy = b[plane * 3 + 1];
                double oz = b[plane * 3 + 2];
                for (int side = -1; side <= 1; side += 2) {
                    // the bright core line, then out to the coloured edge and clear
                    BOLT_XYZ[0] = px;
                    BOLT_XYZ[1] = py;
                    BOLT_XYZ[2] = pz;
                    BOLT_XYZ[3] = px + ox * w0 * side;
                    BOLT_XYZ[4] = py + oy * w0 * side;
                    BOLT_XYZ[5] = pz + oz * w0 * side;
                    BOLT_XYZ[6] = qx + ox * w1 * side;
                    BOLT_XYZ[7] = qy + oy * w1 * side;
                    BOLT_XYZ[8] = qz + oz * w1 * side;
                    BOLT_XYZ[9] = qx;
                    BOLT_XYZ[10] = qy;
                    BOLT_XYZ[11] = qz;
                    BOLT_ARGB[0] = c;
                    BOLT_ARGB[1] = rim;
                    BOLT_ARGB[2] = rim;
                    BOLT_ARGB[3] = c;
                    sink.quad(BOLT_XYZ, BOLT_ARGB);
                }
            }
            px = qx;
            py = qy;
            pz = qz;
        }
    }

    /** A puff of the awakened leopard's violet flame. */
    static void violet(FireMesh.Sink sink, double x, double y, double z, double radius, double vx, double vy, double vz, double stretch, double heat,
                       double alpha, double time, int seed) {
        FireMesh.palette(VIOLET_FLAME);
        FireMesh.puff(sink, x, y, z, radius, vx, vy, vz, stretch, 0.8, heat, 0.35, true, alpha, time, seed);
        FireMesh.palette(FireMesh.BAND);
    }

    /** A puff of white smoke. */
    static void smoke(FireMesh.Sink sink, double x, double y, double z, double radius, double vx, double vy, double vz, double heat, double alpha,
                      double time, int seed) {
        FireMesh.palette(FireMesh.AIR);
        FireMesh.puff(sink, x, y, z, radius, vx, vy, vz, 0.4, 0.22, heat, 0.3, false, alpha, time, seed);
        FireMesh.palette(FireMesh.BAND);
    }

    /** Red splinters thrown off a hit: short jagged red bolts flying out of ({@code x}, {@code y}, {@code z}). */
    static void splinters(FireMesh.Sink sink, double x, double y, double z, int n, double reach, double age, double life, double size, int seed) {
        if (age > life) {
            return;
        }
        double u = age / life;
        double fade = 1.0 - u * u;
        for (int i = 0; i < n; i++) {
            double a = Math.PI * 2.0 * r(seed, i + 300);
            double e = (r(seed, i + 310) - 0.35) * 1.6;
            double vx = Math.cos(a) * Math.cos(e);
            double vy = Math.sin(e);
            double vz = Math.sin(a) * Math.cos(e);
            double out = reach * (0.3 + 0.7 * ease(u * 1.4)) * (0.6 + 0.6 * r(seed, i + 320));
            double len = size * (0.6 + 0.8 * r(seed, i + 330));
            double sx = x + vx * out;
            double sy = y + vy * out - 0.3 * u * u;
            double sz = z + vz * out;
            crackle(sink, sx, sy, sz, sx + vx * len, sy + vy * len, sz + vz * len, 3, 0.55, 0.05 * size + 0.03, RED, DEEP_RED,
                0.95 * fade, seed * 7 + i);
        }
    }

    /** A four-pointed white sparkle at a hit (two crossed beams each way). */
    static void sparkle(FireMesh.Sink sink, double x, double y, double z, double dx, double dy, double dz, double size, double alpha) {
        if (alpha < 0.004) {
            return;
        }
        FireMesh.basis(dx, dy, dz, B);
        double ax = B[0];
        double ay = B[1];
        double az = B[2];
        double bx = B[3];
        double by = B[4];
        double bz = B[5];
        FireMesh.ray(sink, x, y, z, ax, ay, az, size, size * 0.1, 0, 0, WHITE, alpha);
        FireMesh.ray(sink, x, y, z, -ax, -ay, -az, size, size * 0.1, 0, 0, WHITE, alpha);
        FireMesh.ray(sink, x, y, z, bx, by, bz, size, size * 0.1, 0, 0, WHITE, alpha);
        FireMesh.ray(sink, x, y, z, -bx, -by, -bz, size, size * 0.1, 0, 0, WHITE, alpha);
    }

    // ------------------------------------------------------------------------------------------------------ M1: Six Styles

    /**
     * One of Six Styles' blows landing at ({@code x}, {@code y}, {@code z}), thrown along ({@code dx}, {@code dy}, {@code dz}) (unit),
     * {@code step} 0 to 4 (each its own angle of slash): violet flame billowing out ahead of the blow, long blades of light across it,
     * violet sparks crackling off and a ring of shock; the fifth ({@code step} 4) drives a tunnel of violet lightning on through.
     */
    public static void six(FireMesh.Sink sink, double x, double y, double z, double dx, double dy, double dz, int step, double age, int seed) {
        boolean last = step >= 4;
        double life = last ? TUNNEL_LIFE : SIX_LIFE;
        if (age < 0.0 || age > life) {
            return;
        }
        double u = age / life;
        double fade = (1.0 - u) * (1.0 - u * 0.5);
        double[] b = new double[6];
        FireMesh.basis(dx, dy, dz, b);
        // the slash's own angle round the blow: rising, crossing back, sweeping level, falling, then straight through
        double[] angles = {35.0, -35.0, 0.0, 60.0, 90.0};
        double ang = Math.toRadians(angles[Math.max(0, Math.min(4, step))]);
        double sx = b[0] * Math.cos(ang) + b[3] * Math.sin(ang);
        double sy = b[1] * Math.cos(ang) + b[4] * Math.sin(ang);
        double sz = b[2] * Math.cos(ang) + b[5] * Math.sin(ang);
        // billowing violet flame (Black Leg's flame, violet: many tongued puffs cooling from lavender to deep violet as they age),
        // pushed on ahead of the blow and spread along the slash
        int clouds = many(last ? 26 : 16);
        for (int i = 0; i < clouds; i++) {
            double ahead = (0.25 + 2.2 * ease(age / 9.0) * (0.25 + 0.75 * r(seed, i))) * (last ? 1.5 : 1.0);
            double side = (r(seed, i + 20) - 0.5) * (last ? 2.4 : 1.9);
            double lift = (r(seed, i + 40) - 0.45) * (last ? 1.4 : 0.9);
            double px = x + dx * ahead + sx * side + b[3] * lift;
            double py = y + dy * ahead + sy * side + b[4] * lift + 0.35 * u * u;
            double pz = z + dz * ahead + sz * side + b[5] * lift;
            double grow = 0.55 + 0.75 * ease(age / 5.0);
            double size = (0.17 + 0.26 * r(seed, i + 60)) * grow * (last ? 1.35 : 1.0) * (1.0 - 0.45 * u);
            double heat = 0.88 - 0.5 * u - 0.15 * r(seed, i + 80);
            violet(sink, px, py, pz, size, dx + sx * side * 0.3, dy + 0.25, dz + sz * side * 0.3, 1.5, heat,
                0.95 * (1.0 - ease((u - 0.45) / 0.55)), age * 1.5, seed * 13 + i);
        }
        // droplets of it flung further out, like a splash
        int drops = many(last ? 10 : 6);
        for (int i = 0; i < drops; i++) {
            double ahead = (1.2 + 2.6 * ease(age / 7.0) * (0.5 + 0.5 * r(seed, i + 500))) * (last ? 1.4 : 1.0);
            double side = (r(seed, i + 510) - 0.5) * 3.0;
            double lift = (r(seed, i + 520) - 0.3) * 1.4 - 0.5 * u * u;
            violet(sink, x + dx * ahead + sx * side + b[3] * lift, y + dy * ahead + sy * side + b[4] * lift, z + dz * ahead + sz * side + b[5] * lift,
                0.07 + 0.1 * r(seed, i + 530), dx, dy, dz, 1.4, 0.4 + 0.4 * r(seed, i + 540), 0.95 * fade, age, seed * 17 + i);
        }
        // long blades of light across the blow, sliding along their slash
        if (age < 7.0) {
            double f = 1.0 - age / 7.0;
            int blades = many(last ? 6 : 4);
            for (int i = 0; i < blades; i++) {
                double off = (r(seed, i + 100) - 0.5) * 0.9;
                double lead = (r(seed, i + 110) - 0.5) * 0.8;
                double len = (3.8 + 2.4 * r(seed, i + 120)) * (last ? 1.3 : 1.0);
                double slide = 0.9 * age;
                double cx = x + dx * lead + b[3] * off * Math.cos(ang) - b[0] * off * Math.sin(ang) + sx * slide;
                double cy = y + dy * lead + b[4] * off * Math.cos(ang) - b[1] * off * Math.sin(ang) + sy * slide;
                double cz = z + dz * lead + b[5] * off * Math.cos(ang) - b[2] * off * Math.sin(ang) + sz * slide;
                FireMesh.streak(sink, cx, cy, cz, sx, sy, sz, len, 0.07 + 0.05 * r(seed, i + 130), i % 2 == 0 ? LILAC : VIOLET, 0.95 * f);
                FireMesh.streak(sink, cx + b[3] * 0.08, cy + b[4] * 0.08, cz + b[5] * 0.08, sx, sy, sz, len * 0.8, 0.03, DEEP, 0.7 * f);
            }
        }
        // violet sparks crackling off it
        if (age < 6.0) {
            double f = 1.0 - age / 6.0;
            int n = many(last ? 5 : 3);
            for (int i = 0; i < n; i++) {
                double a = Math.PI * 2.0 * r(seed, i + 150);
                double ox = b[0] * Math.cos(a) + b[3] * Math.sin(a);
                double oy = b[1] * Math.cos(a) + b[4] * Math.sin(a);
                double oz = b[2] * Math.cos(a) + b[5] * Math.sin(a);
                double len = 1.0 + 0.9 * r(seed, i + 160);
                double vx = ox * 0.7 + dx * 0.7;
                double vy = oy * 0.7 + dy * 0.7;
                double vz = oz * 0.7 + dz * 0.7;
                crackle(sink, x + ox * 0.3, y + oy * 0.3, z + oz * 0.3, x + vx * len, y + vy * len, z + vz * len, 4, 0.5, 0.035, WHITE, VIOLET,
                    0.95 * f, seed * 3 + i + (int) age * 31);
            }
        }
        // a ring of shock round the blow
        if (age < 7.0) {
            double f = 1.0 - age / 7.0;
            FireMesh.ring(sink, x, y, z, dx, dy, dz, 0.35 + 1.4 * ease(age / 7.0) * (last ? 1.5 : 1.0), 0.16, -0.2, LILAC, 0.7 * f);
            if (age < 3.0) {
                FireMesh.shell(sink, x, y, z, 0.3 + 0.25 * age, WHITE, 0.35 * (1.0 - age / 3.0), 0.9 * (1.0 - age / 3.0));
            }
        }
        if (!last) {
            return;
        }
        // the fifth: a tunnel of violet lightning driven on through, wider as it goes, with rings of shock along it
        if (age < 11.0) {
            double f = 1.0 - age / 11.0;
            int bolts = many(16);
            double run = 1.5 + 6.0 * ease(age / 6.0);
            for (int i = 0; i < bolts; i++) {
                double a = Math.PI * 2.0 * (i + r(seed, i + 200)) / bolts;
                double rad = 0.5 + 0.8 * r(seed, i + 210);
                double ox = (b[0] * Math.cos(a) + b[3] * Math.sin(a)) * rad;
                double oy = (b[1] * Math.cos(a) + b[4] * Math.sin(a)) * rad;
                double oz = (b[2] * Math.cos(a) + b[5] * Math.sin(a)) * rad;
                double from = run * 0.25 * r(seed, i + 220);
                double to = run * (0.7 + 0.3 * r(seed, i + 230));
                crackle(sink, x + ox + dx * from, y + oy + dy * from, z + oz + dz * from, x + ox * 1.4 + dx * to, y + oy * 1.4 + dy * to,
                    z + oz * 1.4 + dz * to, 9, 0.45, 0.07, i % 3 == 0 ? WHITE : LILAC, i % 2 == 0 ? VIOLET : DEEP, 0.95 * f,
                    seed * 5 + i + (int) age * 17);
                FireMesh.streak(sink, x + ox * 1.2 + dx * to * 0.8, y + oy * 1.2 + dy * to * 0.8, z + oz * 1.2 + dz * to * 0.8, dx, dy, dz,
                    run * 0.7, 0.05, i % 2 == 0 ? LILAC : DEEP, 0.85 * f);
            }
            for (int k = 0; k < 3; k++) {
                double at = run * (0.35 + 0.3 * k);
                FireMesh.ring(sink, x + dx * at, y + dy * at, z + dz * at, dx, dy, dz, 0.8 + 0.35 * k + 0.2 * age, 0.2, -0.3, k == 1 ? WHITE : LILAC,
                    0.65 * f);
            }
        }
    }

    // ------------------------------------------------------------------------------------------------------ X: Finger Pistol

    /** One of Finger Pistol's jabs landing at ({@code x}, {@code y}, {@code z}) along ({@code dx}, ...): a violet streak, a white sparkle, red splinters. */
    public static void jab(FireMesh.Sink sink, double x, double y, double z, double dx, double dy, double dz, double age, int seed) {
        if (age < 0.0 || age > JAB_LIFE) {
            return;
        }
        double u = age / JAB_LIFE;
        double fade = 1.0 - u;
        FireMesh.streak(sink, x + dx * 0.4, y + dy * 0.4, z + dz * 0.4, dx, dy, dz, 2.6 * (1.0 - 0.4 * u), 0.13, DEEP, 0.95 * fade);
        FireMesh.streak(sink, x - dx * 0.3 + 0.12, y - dy * 0.3 + 0.08, z - dz * 0.3, dx, dy, dz, 1.8, 0.07, VIOLET, 0.9 * fade);
        FireMesh.streak(sink, x - dx * 0.2 - 0.1, y - dy * 0.2 - 0.1, z - dz * 0.2, dx, dy, dz, 1.4, 0.05, LILAC, 0.85 * fade);
        if (age < 4.0) {
            sparkle(sink, x, y, z, dx, dy, dz, 0.45 * (1.0 - age / 4.0) + 0.15, 0.95 * (1.0 - age / 4.0));
        }
        splinters(sink, x, y, z, 3, 1.1, age, JAB_LIFE * 0.8, 0.65, seed);
        if (age < 5.0) {
            violet(sink, x + dx * 0.2, y, z + dz * 0.2, 0.18 + 0.1 * age / 5.0, dx, dy, dz, 0.6, 0.45, 0.8 * (1.0 - age / 5.0), age, seed);
        }
    }

    /**
     * Finger Pistol's finishing thrust at ({@code x}, {@code y}, {@code z}) along ({@code dx}, ...): a golden crescent swung up across
     * it inside an orange one, red splinters and a white flash.
     */
    public static void thrust(FireMesh.Sink sink, double x, double y, double z, double dx, double dy, double dz, double age, int seed) {
        if (age < 0.0 || age > FINAL_LIFE) {
            return;
        }
        double u = age / FINAL_LIFE;
        double fade = 1.0 - u * u;
        // the crescent stands across the thrust: round the side axis, swung up through it
        double sx = -dz;
        double sz = dx;
        double sl = Math.max(1.0E-6, Math.sqrt(sx * sx + sz * sz));
        sx /= sl;
        sz /= sl;
        double swing = -1.2 + 2.6 * ease(age / 6.0);
        FireMesh.arc(sink, x, y, z, sx, 0.0, sz, 1.5 + 0.3 * u, 0.42, swing, 2.4, 0.15, GOLD, 0.95 * fade);
        FireMesh.arc(sink, x, y, z, sx, 0.0, sz, 1.75 + 0.35 * u, 0.22, swing - 0.2, 2.6, 0.2, ORANGE, 0.85 * fade);
        FireMesh.arc(sink, x, y, z, sx, 0.0, sz, 1.32 + 0.25 * u, 0.1, swing + 0.15, 2.2, 0.1, WHITE, 0.9 * fade);
        splinters(sink, x, y, z, many(6), 1.8, age, FINAL_LIFE * 0.75, 0.7, seed);
        if (age < 4.0) {
            double f = 1.0 - age / 4.0;
            FireMesh.shell(sink, x, y, z, 0.35 + 0.3 * age, WHITE, 0.3 * f, 0.85 * f);
            sparkle(sink, x, y, z, dx, dy, dz, 1.2 * f + 0.3, f);
        }
    }

    /** Where a body thrown by a heavy blow meets a wall or the ground: a white sphere of shock, rings and debris. */
    public static void wall(FireMesh.Sink sink, double x, double y, double z, double age, int seed) {
        if (age < 0.0 || age > WALL_LIFE) {
            return;
        }
        double u = age / WALL_LIFE;
        double fade = 1.0 - u;
        double radius = 0.6 + 2.0 * ease(u * 1.4);
        FireMesh.shell(sink, x, y, z, radius, 0xEAF4FF, 0.12 * fade, 0.75 * fade);
        FireMesh.shell(sink, x, y, z, radius * 0.7, WHITE, 0.08 * fade, 0.5 * fade);
        FireMesh.ring(sink, x, y, z, 0, 1, 0, radius * 1.1, 0.25, 0.2, WHITE, 0.6 * fade);
        int n = many(8);
        for (int i = 0; i < n; i++) {
            double a = Math.PI * 2.0 * r(seed, i + 400);
            double e = r(seed, i + 410) * 1.2 - 0.2;
            double out = 0.5 + 2.4 * ease(u * 1.2) * (0.6 + 0.6 * r(seed, i + 420));
            FireMesh.shard(sink, x + Math.cos(a) * Math.cos(e) * out, y + Math.sin(e) * out - 1.5 * u * u, z + Math.sin(a) * Math.cos(e) * out,
                0.12 + 0.12 * r(seed, i + 430), age * 0.4, seed + i, 0x9A9590, fade);
        }
    }

    // ------------------------------------------------------------------------------------------------------ C: Sonic Kick

    /** The kick that throws the bolt: a red crescent swept through the kick at the foot ({@code x}, ...) facing ({@code dx}, ...). */
    public static void kick(FireMesh.Sink sink, double x, double y, double z, double dx, double dy, double dz, double age, int seed) {
        if (age < 0.0 || age > KICK_LIFE) {
            return;
        }
        double u = age / KICK_LIFE;
        double sx = -dz;
        double sz = dx;
        double sl = Math.max(1.0E-6, Math.sqrt(sx * sx + sz * sz));
        FireMesh.arc(sink, x, y, z, sx / sl, 0.0, sz / sl, 1.3, 0.3, -0.6 + 1.8 * ease(u * 1.5), 2.2, 0.1, RED, 0.95 * (1.0 - u));
        FireMesh.arc(sink, x, y, z, sx / sl, 0.0, sz / sl, 1.15, 0.1, -0.5 + 1.8 * ease(u * 1.5), 2.0, 0.1, WHITE, 0.9 * (1.0 - u));
        FireMesh.ring(sink, x + dx * 0.6, y + dy * 0.6, z + dz * 0.6, dx, dy, dz, 0.4 + 1.2 * u, 0.15, -0.2, CYAN, 0.7 * (1.0 - u));
    }

    /**
     * Sonic Kick's bolt, its head at ({@code x}, {@code y}, {@code z}) flying along ({@code dx}, ...): a white-cyan core drawn out behind,
     * red lightning winding round it (new every tick), a short wake of white smoke close behind it in the air and cyan streaks racing back.
     */
    public static void bolt(FireMesh.Sink sink, double x, double y, double z, double dx, double dy, double dz, double age, double fade, int seed) {
        double live = 1.0 - clamp(fade);
        if (live < 0.02) {
            return;
        }
        smoke(sink, x, y, z, 0.62, dx, dy, dz, 0.92, live, age * 2.0, seed);
        FireMesh.streak(sink, x, y, z, dx, dy, dz, 4.2, 0.34, CYAN, 0.9 * live);
        FireMesh.streak(sink, x, y, z, dx, dy, dz, 2.8, 0.16, WHITE, live);
        int tick = (int) age;
        double[] b = new double[6];
        FireMesh.basis(dx, dy, dz, b);
        for (int k = 0; k < 3; k++) {
            double a0 = Math.PI * 2.0 * (k / 3.0) + age * 0.9;
            double rad = 0.45 + 0.2 * r(seed, k + tick * 5);
            double ox = (b[0] * Math.cos(a0) + b[3] * Math.sin(a0)) * rad;
            double oy = (b[1] * Math.cos(a0) + b[4] * Math.sin(a0)) * rad;
            double oz = (b[2] * Math.cos(a0) + b[5] * Math.sin(a0)) * rad;
            double back = 2.4 + 0.8 * r(seed, k + 60);
            crackle(sink, x + dx * 0.3 + ox * 0.5, y + dy * 0.3 + oy * 0.5, z + dz * 0.3 + oz * 0.5, x - dx * back + ox, y - dy * back + oy,
                z - dz * back + oz, 6, 0.55, 0.065, RED, DEEP_RED, 0.95 * live, seed * 11 + k + tick * 7);
        }
        // the wake: a few puffs of white smoke close behind, each dying fast (in the air, along the bolt's own line)
        for (int k = 1; k <= 4; k++) {
            double back = 0.9 * k;
            double size = 0.5 - 0.08 * k;
            smoke(sink, x - dx * back + (r(seed, k + tick) - 0.5) * 0.3, y - dy * back + (r(seed, k + 9 + tick) - 0.5) * 0.3,
                z - dz * back, size, dx, dy, dz, 0.75, live * (1.0 - k * 0.2), age * 2.0, seed + k + tick);
        }
    }

    /** Sonic Kick's burst at ({@code x}, ...): a pink flash, white smoke thrown out, red lightning, cyan shards and violet streaks. */
    public static void blast(FireMesh.Sink sink, double x, double y, double z, double radius, double age, int seed) {
        if (age < 0.0 || age > BOLT_BURST_LIFE) {
            return;
        }
        double u = age / BOLT_BURST_LIFE;
        double fade = 1.0 - u * u;
        if (age < 5.0) {
            double f = 1.0 - age / 5.0;
            FireMesh.shell(sink, x, y, z, 0.6 + radius * 0.8 * ease(age / 3.0), PINK, 0.22 * f, 0.8 * f);
            FireMesh.shell(sink, x, y, z, 0.4 + radius * 0.4 * ease(age / 3.0), WHITE, 0.5 * f, 0.3 * f);
        }
        int puffs = many(12);
        for (int i = 0; i < puffs; i++) {
            double a = Math.PI * 2.0 * (i + r(seed, i)) / puffs;
            double e = (r(seed, i + 20) - 0.3) * 1.3;
            double vx = Math.cos(a) * Math.cos(e);
            double vy = Math.sin(e);
            double vz = Math.sin(a) * Math.cos(e);
            double out = radius * (0.25 + 0.75 * ease(u * 2.0)) * (0.6 + 0.5 * r(seed, i + 30));
            double size = (0.45 + 0.5 * r(seed, i + 40)) * (0.6 + 0.6 * ease(u * 2.0));
            smoke(sink, x + vx * out, y + vy * out + 0.6 * u, z + vz * out, size, vx, vy, vz, 0.8 - 0.25 * u, 0.95 * fade * (1.0 - u * 0.5),
                age * 1.5, seed * 19 + i);
        }
        if (age < 12.0) {
            double f = 1.0 - age / 12.0;
            int bolts = many(7);
            for (int i = 0; i < bolts; i++) {
                double a = Math.PI * 2.0 * (i + r(seed, i + 50)) / bolts;
                double e = (r(seed, i + 60) - 0.4) * 1.4;
                double vx = Math.cos(a) * Math.cos(e);
                double vy = Math.sin(e);
                double vz = Math.sin(a) * Math.cos(e);
                double len = radius * (0.6 + 0.5 * r(seed, i + 70)) * (0.5 + 0.5 * ease(age / 4.0));
                crackle(sink, x + vx * 0.4, y + vy * 0.4, z + vz * 0.4, x + vx * len, y + vy * len, z + vz * len, 6, 0.6, 0.1, RED, DEEP_RED,
                    0.95 * f, seed * 23 + i + (int) age * 13);
            }
        }
        int shards = many(10);
        for (int i = 0; i < shards; i++) {
            double a = Math.PI * 2.0 * r(seed, i + 80);
            double e = r(seed, i + 90) * 1.2 - 0.1;
            double out = radius * 1.3 * ease(u * 1.6) * (0.5 + 0.6 * r(seed, i + 100));
            FireMesh.shard(sink, x + Math.cos(a) * Math.cos(e) * out, y + Math.sin(e) * out - 2.0 * u * u, z + Math.sin(a) * Math.cos(e) * out,
                0.14 + 0.12 * r(seed, i + 110), age * 0.5, seed + i, CYAN, 0.95 * fade);
        }
        if (age < 9.0) {
            double f = 1.0 - age / 9.0;
            int n = many(8);
            for (int i = 0; i < n; i++) {
                double a = Math.PI * 2.0 * r(seed, i + 120);
                double e = (r(seed, i + 130) - 0.4);
                double vx = Math.cos(a) * Math.cos(e);
                double vy = Math.sin(e);
                double vz = Math.sin(a) * Math.cos(e);
                double out = 0.5 + radius * 1.2 * ease(age / 9.0);
                FireMesh.streak(sink, x + vx * out, y + vy * out, z + vz * out, vx, vy, vz, 1.3, 0.05, i % 2 == 0 ? VIOLET : LILAC, 0.9 * f);
            }
        }
    }

    // ------------------------------------------------------------------------------------------------------ V: Infinity Drive

    /** The dash in from A to B at the body's height: a white and violet blur along it, gone in a moment. */
    public static void dash(FireMesh.Sink sink, double ax, double ay, double az, double bx, double by, double bz, double age, int seed) {
        if (age < 0.0 || age > DASH_LIFE) {
            return;
        }
        double fade = 1.0 - age / DASH_LIFE;
        double dx = bx - ax;
        double dy = by - ay;
        double dz = bz - az;
        double len = Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (len < 0.1) {
            return;
        }
        double ux = dx / len;
        double uy = dy / len;
        double uz = dz / len;
        int n = many(9);
        for (int i = 0; i < n; i++) {
            double t = r(seed, i);
            double h = (r(seed, i + 10) - 0.5) * 1.6;
            double s = (r(seed, i + 20) - 0.5) * 0.9;
            double px = ax + dx * t - uz * s;
            double py = ay + dy * t + h;
            double pz = az + dz * t + ux * s;
            FireMesh.streak(sink, px, py, pz, ux, uy, uz, Math.min(len, 2.5 + 2.0 * r(seed, i + 30)), 0.06, i % 3 == 0 ? VIOLET : 0xEAF4FF,
                0.85 * fade);
        }
        violet(sink, ax, ay, az, 0.5 + 0.3 * age / DASH_LIFE, -ux, -uy, -uz, 0.8, 0.5, 0.8 * fade, age, seed);
    }

    /** A red flash where a blow lands: a star of red spikes, a white sparkle, a little violet flame. */
    public static void flash(FireMesh.Sink sink, double x, double y, double z, double dx, double dy, double dz, double size, double age, int seed) {
        if (age < 0.0 || age > FLASH_LIFE) {
            return;
        }
        double u = age / FLASH_LIFE;
        double fade = 1.0 - u;
        int n = many(7);
        for (int i = 0; i < n; i++) {
            double a = Math.PI * 2.0 * (i + r(seed, i)) / n;
            double e = (r(seed, i + 10) - 0.5) * 1.8;
            double vx = Math.cos(a) * Math.cos(e);
            double vy = Math.sin(e);
            double vz = Math.sin(a) * Math.cos(e);
            double len = size * (0.7 + 0.8 * r(seed, i + 20)) * (0.5 + 0.5 * ease(u * 3.0));
            FireMesh.ray(sink, x, y, z, vx, vy, vz, len, 0.09 * size, 0, 0, i % 2 == 0 ? RED : 0xFF5A3C, 0.95 * fade);
        }
        if (age < 4.0) {
            sparkle(sink, x, y, z, dx, dy, dz, 0.6 * size, 1.0 - age / 4.0);
        }
        violet(sink, x - dx * 0.2, y, z - dz * 0.2, 0.25 * size + 0.15 * u, dx, dy, dz, 0.5, 0.5, 0.8 * fade, age, seed);
    }

    /**
     * Infinity Drive's last blow at ({@code x}, ...): a golden starburst, dark violet arcs of shock swung round it, then a dome of violet
     * flame with golden needles rising in it and red splashes thrown off.
     */
    public static void starburst(FireMesh.Sink sink, double x, double y, double z, double age, int seed) {
        if (age < 0.0 || age > STAR_LIFE) {
            return;
        }
        double u = age / STAR_LIFE;
        if (age < 11.0) {
            double f = 1.0 - age / 11.0;
            int n = many(16);
            for (int i = 0; i < n; i++) {
                double a = Math.PI * 2.0 * (i + r(seed, i)) / n;
                double e = (r(seed, i + 10) - 0.5) * 2.2;
                double vx = Math.cos(a) * Math.cos(e);
                double vy = Math.sin(e);
                double vz = Math.sin(a) * Math.cos(e);
                double len = (3.0 + 2.6 * r(seed, i + 20)) * (0.45 + 0.55 * ease(age / 3.0));
                FireMesh.ray(sink, x, y, z, vx, vy, vz, len, 0.34, 0, 0, i % 3 == 0 ? WHITE : GOLD, 0.95 * f);
                FireMesh.ray(sink, x, y, z, vx, vy, vz, len * 0.6, 0.18, 0, 0, ORANGE, 0.8 * f);
            }
            FireMesh.palette(FireMesh.LIGHT);
            FireMesh.puff(sink, x, y, z, 0.5 + 0.4 * ease(age / 4.0), 0, 1, 0, 0.0, 0.9, 0.8 - 0.3 * age / 11.0, 0.3, true, f, age, seed);
            FireMesh.palette(FireMesh.BAND);
            double sw = ease(age / 8.0);
            for (int k = 0; k < 3; k++) {
                double a = k * 2.1;
                FireMesh.arc(sink, x, y, z, Math.cos(a) * 0.4, 1.0, Math.sin(a) * 0.4, 2.6 + 0.5 * k, 0.32, a + sw * 3.0, 2.0, 0.4, DEEP, 0.4 * f);
            }
        }
        if (age >= 4.0) {
            double t = (age - 4.0) / (STAR_LIFE - 4.0);
            double fade = 1.0 - t * t;
            int puffs = many(18);
            for (int i = 0; i < puffs; i++) {
                double a = Math.PI * 2.0 * (i + r(seed, i + 40)) / puffs;
                double e = r(seed, i + 50) * 1.3;
                double rad = 2.4 * (0.4 + 0.6 * ease(t * 2.0)) * (0.8 + 0.3 * r(seed, i + 60));
                double vx = Math.cos(a) * Math.cos(e);
                double vy = Math.sin(e);
                double vz = Math.sin(a) * Math.cos(e);
                violet(sink, x + vx * rad, y - 0.6 + vy * rad, z + vz * rad, (0.45 + 0.35 * r(seed, i + 70)) * (0.7 + 0.5 * t), vx, vy + 0.3, vz,
                    0.9, 0.55 + 0.3 * r(seed, i + 80), 0.9 * fade, age * 1.4, seed * 29 + i);
            }
            if (t < 0.6) {
                int needles = many(10);
                for (int i = 0; i < needles; i++) {
                    double a = Math.PI * 2.0 * r(seed, i + 90);
                    double rad = 1.6 * r(seed, i + 100);
                    double h = -0.8 + 3.0 * ease(t * 1.7) * (0.5 + 0.5 * r(seed, i + 110));
                    FireMesh.streak(sink, x + Math.cos(a) * rad, y + h, z + Math.sin(a) * rad, (r(seed, i + 120) - 0.5) * 0.3, 1, 0, 1.4, 0.06, GOLD,
                        0.95 * (1.0 - t / 0.6));
                }
            }
        }
        splinters(sink, x, y, z, many(8), 2.6, age - 3.0, 12.0, 0.9, seed + 5);
    }

    // ------------------------------------------------------------------------------------------------------ B: Heaven's Demise

    /** The uppercut that throws the one caught up: an orb of violet flame round it at ({@code x}, ...), streaks rising and red splinters. */
    public static void orb(FireMesh.Sink sink, double x, double y, double z, double age, int seed) {
        if (age < 0.0 || age > ORB_LIFE) {
            return;
        }
        double u = age / ORB_LIFE;
        double fade = 1.0 - u * u;
        int n = many(16);
        for (int i = 0; i < n; i++) {
            double a = Math.PI * 2.0 * (i + r(seed, i)) / n + age * 0.25;
            double e = (r(seed, i + 10) - 0.5) * 2.6;
            double rad = 1.0 + 0.6 * ease(u * 2.0);
            double vx = Math.cos(a) * Math.cos(e);
            double vy = Math.sin(e);
            double vz = Math.sin(a) * Math.cos(e);
            violet(sink, x + vx * rad, y + vy * rad, z + vz * rad, 0.42 + 0.25 * r(seed, i + 20), -vz, 0.4, vx, 0.7, 0.55 + 0.3 * r(seed, i + 30),
                0.9 * fade, age * 1.5, seed * 37 + i);
        }
        if (age < 8.0) {
            double f = 1.0 - age / 8.0;
            int s = many(8);
            for (int i = 0; i < s; i++) {
                double a = Math.PI * 2.0 * r(seed, i + 40);
                double rad = 0.4 + 0.9 * r(seed, i + 50);
                FireMesh.streak(sink, x + Math.cos(a) * rad, y - 1.0 + 3.0 * ease(age / 8.0), z + Math.sin(a) * rad, 0, 1, 0, 1.8, 0.06,
                    i % 2 == 0 ? LILAC : WHITE, 0.9 * f);
            }
            FireMesh.shell(sink, x, y, z, 0.8 + 0.8 * age / 8.0, LILAC, 0.25 * f, 0.8 * f);
        }
        splinters(sink, x, y, z, many(5), 1.6, age, 10.0, 0.7, seed + 3);
    }

    /**
     * One of the Sky Walk's blows on the one caught at ({@code x}, ...), struck from ({@code fx}, ...) (unit, from the user toward it):
     * an orange crescent slashed round it at its own angle, a red one inside it, red splinters and a white spark.
     */
    public static void strike(FireMesh.Sink sink, double x, double y, double z, double fx, double fy, double fz, double age, int seed) {
        if (age < 0.0 || age > STRIKE_LIFE) {
            return;
        }
        double u = age / STRIKE_LIFE;
        double fade = 1.0 - u * u;
        // the crescent's axis: square to the blow, turned its own way round it
        double[] b = new double[6];
        FireMesh.basis(fx, fy, fz, b);
        double t = Math.PI * 2.0 * r(seed, 1);
        double ax = b[0] * Math.cos(t) + b[3] * Math.sin(t);
        double ay = b[1] * Math.cos(t) + b[4] * Math.sin(t);
        double az = b[2] * Math.cos(t) + b[5] * Math.sin(t);
        double start = Math.PI * 2.0 * r(seed, 2);
        double sweep = 2.3 + 0.8 * ease(age / 4.0);
        FireMesh.arc(sink, x, y, z, ax, ay, az, 1.5 + 0.3 * u, 0.55, start, sweep, 0.2, ORANGE, 0.95 * fade);
        FireMesh.arc(sink, x, y, z, ax, ay, az, 1.25 + 0.25 * u, 0.26, start + 0.2, sweep * 0.9, 0.15, RED, 0.9 * fade);
        FireMesh.arc(sink, x, y, z, ax, ay, az, 1.8 + 0.35 * u, 0.12, start - 0.1, sweep * 0.8, 0.25, GOLD, 0.9 * fade);
        splinters(sink, x, y, z, 3, 1.2, age, STRIKE_LIFE * 0.8, 0.55, seed);
        if (age < 3.0) {
            sparkle(sink, x, y, z, fx, fy, fz, 0.7, 1.0 - age / 3.0);
        }
    }

    /** A Sky Walk step on the air under the foot at ({@code x}, ...): a translucent violet ring of pressure with a thin white one in it. */
    public static void step(FireMesh.Sink sink, double x, double y, double z, double age) {
        if (age < 0.0 || age > STEP_LIFE) {
            return;
        }
        double u = age / STEP_LIFE;
        double fade = 1.0 - u;
        FireMesh.ring(sink, x, y, z, 0, 1, 0, 0.5 + 1.3 * ease(u * 1.3), 0.4, -0.12, DEEP, 0.45 * fade);
        FireMesh.ring(sink, x, y - 0.05, z, 0, 1, 0, 0.4 + 1.1 * ease(u * 1.3), 0.1, -0.1, WHITE, 0.6 * fade);
    }

    /** The top of the sky: a gold crown of light flashed out round the user at ({@code x}, ...), level and standing. */
    public static void crown(FireMesh.Sink sink, double x, double y, double z, double fx, double fz, double age) {
        if (age < 0.0 || age > CROWN_LIFE) {
            return;
        }
        double u = age / CROWN_LIFE;
        double fade = 1.0 - u * u;
        double rad = 0.8 + 2.4 * ease(u * 1.5);
        FireMesh.ring(sink, x, y, z, 0, 1, 0, rad, 0.3, 0.1, GOLD, 0.9 * fade);
        FireMesh.ring(sink, x, y, z, fx, 0, fz, rad * 0.85, 0.22, 0.05, GOLD, 0.8 * fade);
        FireMesh.ring(sink, x, y, z, 0, 1, 0, rad * 0.9, 0.08, 0.05, WHITE, 0.9 * fade);
        if (age < 5.0) {
            FireMesh.shell(sink, x, y, z, 0.6 + 0.5 * age, 0xFFF4C2, 0.3 * (1.0 - age / 5.0), 0.8 * (1.0 - age / 5.0));
        }
    }

    /** Violet flame gathering on the raised hands at ({@code x}, ...) through the hang at the top of the sky ({@code charge} 0 to 1). */
    public static void gather(FireMesh.Sink sink, double x, double y, double z, double charge, double time, int seed) {
        double c = clamp(charge);
        if (c < 0.01) {
            return;
        }
        int n = many(10);
        for (int i = 0; i < n; i++) {
            double a = Math.PI * 2.0 * (i + r(seed, i)) / n + time * 0.18;
            double e = (r(seed, i + 10) - 0.5) * 2.4;
            double rad = 0.4 + 0.9 * c * (0.7 + 0.3 * Math.sin(time * 0.3 + i));
            double vx = Math.cos(a) * Math.cos(e);
            double vy = Math.sin(e);
            double vz = Math.sin(a) * Math.cos(e);
            violet(sink, x + vx * rad, y + vy * rad, z + vz * rad, (0.22 + 0.2 * r(seed, i + 20)) * (0.5 + 0.8 * c), -vx, -vy, -vz, 0.6,
                0.6 + 0.25 * r(seed, i + 30), 0.9, time * 1.2, seed * 41 + i);
        }
        FireMesh.shell(sink, x, y, z, 0.3 + 0.7 * c, LILAC, 0.35 * c, 0.6 * c);
        int bolts = many(3);
        for (int i = 0; i < bolts; i++) {
            double a = Math.PI * 2.0 * r(seed, i + (int) time * 3);
            double len = 0.8 + 1.2 * c;
            crackle(sink, x, y, z, x + Math.cos(a) * len, y + (r(seed, i + 50) - 0.3) * len, z + Math.sin(a) * len, 4, 0.5, 0.035, WHITE, VIOLET,
                0.8 * c, seed + i + (int) time * 7);
        }
    }

    /**
     * The dive's pillar from the top of the sky ({@code tx}, ...) down to the ground ({@code gx}, ...), {@code age} ticks since the dive
     * began and {@code after} since the ground was struck (negative: not yet): a white-hot core in a violet sheath edged in gold, deep
     * violet streaks falling down it; it burns away after the impact.
     */
    public static void pillar(FireMesh.Sink sink, double tx, double ty, double tz, double gx, double gy, double gz, double age, double after,
                              int seed) {
        if (age < 0.0 || after > PILLAR_LIFE) {
            return;
        }
        double fade = after < 0.0 ? Math.min(1.0, age / 3.0) : 1.0 - after / PILLAR_LIFE;
        double grow = after < 0.0 ? 0.6 + 0.4 * ease(age / 20.0) : 1.0 + 0.5 * ease(after / 6.0);
        FireMesh.tube(sink, tx, ty, tz, gx, gy, gz, 0.28 * grow, 0.4 * grow, WHITE, WHITE, 0xFFF4C2, 0.5, 0.95 * fade, 0.1, age, seed);
        FireMesh.tube(sink, tx, ty, tz, gx, gy, gz, 0.75 * grow, 1.0 * grow, VIOLET, LILAC, DEEP, 0.7, 0.55 * fade, 0.15, age, seed + 1);
        FireMesh.tube(sink, tx + 0.55 * grow, ty, tz, gx + 0.8 * grow, gy, gz, 0.07, 0.09, GOLD, GOLD, ORANGE, 0.5, 0.85 * fade, 0.0, age, seed + 2);
        FireMesh.tube(sink, tx - 0.55 * grow, ty, tz, gx - 0.8 * grow, gy, gz, 0.07, 0.09, GOLD, GOLD, ORANGE, 0.5, 0.85 * fade, 0.0, age, seed + 3);
        double h = ty - gy;
        int n = many(10);
        for (int i = 0; i < n; i++) {
            double a = Math.PI * 2.0 * r(seed, i + 10);
            double rad = (1.0 + 0.6 * r(seed, i + 20)) * grow;
            double fall = ((age * 0.9 + r(seed, i + 30) * h) % Math.max(1.0, h));
            FireMesh.streak(sink, gx + Math.cos(a) * rad, ty - fall, gz + Math.sin(a) * rad, 0, -1, 0, 1.8 + 1.2 * r(seed, i + 40), 0.07,
                i % 2 == 0 ? DEEP : VIOLET, 0.8 * fade);
        }
    }

    /**
     * Heaven's Demise striking the ground at ({@code x}, {@code y}, {@code z}) (the ground): a white flash, a mushroom of white smoke rising
     * on its stem, splashes of gold, red and violet fire thrown out, rings of shock, cyan shards, red lightning rising round it and a
     * confetti of violet, gold, cyan and red sparks drifting down after.
     */
    public static void demise(FireMesh.Sink sink, double x, double y, double z, double age, int seed) {
        if (age < 0.0 || age > BLAST_LIFE) {
            return;
        }
        double u = age / BLAST_LIFE;
        double late = age < 40.0 ? 1.0 : 1.0 - (age - 40.0) / (BLAST_LIFE - 40.0);
        if (age < 7.0) {
            double f = 1.0 - age / 7.0;
            FireMesh.shell(sink, x, y + 1.5, z, 2.0 + 7.0 * ease(age / 5.0), WHITE, 0.75 * f, 0.95 * f);
            FireMesh.shell(sink, x, y + 1.0, z, 1.2 + 4.0 * ease(age / 4.0), 0xFFF4C2, 0.6 * f, 0.4 * f);
        }
        // the stem and the cap of the mushroom
        double rise = ease(age / 30.0);
        int stem = many(7);
        for (int i = 0; i < stem; i++) {
            double t = (i + 0.5) / stem;
            double h = 0.5 + 6.5 * rise * t;
            double size = (0.9 + 0.4 * r(seed, i)) * (1.0 - 0.3 * t) * (0.5 + 0.5 * rise);
            smoke(sink, x + (r(seed, i + 10) - 0.5) * 0.6, y + h, z + (r(seed, i + 20) - 0.5) * 0.6, size, 0, 1, 0, 0.9 - 0.2 * u, 0.95 * late,
                age, seed * 43 + i);
        }
        int cap = many(12);
        for (int i = 0; i < cap; i++) {
            double a = Math.PI * 2.0 * (i + r(seed, i + 30)) / cap;
            double out = (1.2 + 2.6 * ease(age / 34.0)) * (0.7 + 0.4 * r(seed, i + 40));
            double h = 0.8 + 7.0 * rise + (r(seed, i + 50) - 0.5) * 1.0 - 0.6 * Math.abs(Math.cos(a * 2.0)) * ease(age / 34.0);
            double size = (1.2 + 0.9 * r(seed, i + 60)) * (0.4 + 0.6 * rise);
            smoke(sink, x + Math.cos(a) * out, y + h, z + Math.sin(a) * out, size, Math.cos(a), 0.3, Math.sin(a), 0.92 - 0.25 * u, 0.95 * late,
                age, seed * 47 + i);
        }
        // splashes of fire thrown out low round the impact (a burst, never a trail)
        if (age < 22.0) {
            double f = 1.0 - age / 22.0;
            int n = many(14);
            for (int i = 0; i < n; i++) {
                double a = Math.PI * 2.0 * (i + r(seed, i + 70)) / n;
                double out = (1.0 + 4.0 * ease(age / 10.0)) * (0.6 + 0.5 * r(seed, i + 80));
                double h = 0.3 + 1.6 * Math.sin(Math.PI * Math.min(1.0, age / 14.0)) * r(seed, i + 90);
                double size = (0.45 + 0.4 * r(seed, i + 100)) * (0.6 + 0.6 * f);
                if (i % 3 == 2) {
                    violet(sink, x + Math.cos(a) * out, y + h, z + Math.sin(a) * out, size, Math.cos(a), 0.2, Math.sin(a), 1.0, 0.6, 0.95 * f, age,
                        seed + i);
                } else {
                    FireMesh.puff(sink, x + Math.cos(a) * out, y + h, z + Math.sin(a) * out, size, Math.cos(a), 0.2, Math.sin(a), 1.0, 0.4,
                        i % 3 == 0 ? 0.78 : 0.4, 0.3, false, 0.95 * f, age, seed + i);
                }
            }
        }
        // rings of shock
        if (age < 16.0) {
            double f = 1.0 - age / 16.0;
            FireMesh.ring(sink, x, y + 0.2, z, 0, 1, 0, 1.0 + 9.0 * ease(age / 12.0), 0.5, 0.4, WHITE, 0.7 * f);
            FireMesh.ring(sink, x, y + 0.6, z, 0, 1, 0, 0.8 + 6.0 * ease(age / 10.0), 0.3, 0.6, LILAC, 0.6 * f);
        }
        // cyan shards
        int shards = many(16);
        for (int i = 0; i < shards; i++) {
            double a = Math.PI * 2.0 * r(seed, i + 110);
            double e = 0.2 + r(seed, i + 120) * 1.1;
            double out = 6.0 * ease(u * 3.0) * (0.4 + 0.6 * r(seed, i + 130));
            double fall = 0.012 * age * age;
            FireMesh.shard(sink, x + Math.cos(a) * Math.cos(e) * out, Math.max(y + 0.1, y + 0.5 + Math.sin(e) * out - fall),
                z + Math.sin(a) * Math.cos(e) * out, 0.16 + 0.16 * r(seed, i + 140), age * 0.4, seed + i, i % 4 == 0 ? 0x9A9590 : CYAN,
                Math.max(0.0, 1.0 - u * 1.6));
        }
        // red lightning rising round it, new every few ticks
        if (age >= 3.0 && age < 46.0) {
            double f = 1.0 - (age - 3.0) / 43.0;
            int bolts = many(7);
            int beat = (int) (age / 3.0);
            for (int i = 0; i < bolts; i++) {
                double a = Math.PI * 2.0 * r(seed, i + 150 + beat * 11);
                double rad = 1.5 + 3.5 * r(seed, i + 160 + beat * 11);
                double bx = x + Math.cos(a) * rad;
                double bz = z + Math.sin(a) * rad;
                double h = 2.0 + 3.0 * r(seed, i + 170 + beat * 11);
                crackle(sink, bx, y + 0.6, bz, bx + (r(seed, i + 180) - 0.5) * 1.5, y + 0.6 + h, bz + (r(seed, i + 190) - 0.5) * 1.5, 7, 0.6, 0.09,
                    RED, DEEP_RED, 0.9 * f, seed * 53 + i + beat * 97);
            }
        }
        // the confetti of sparks, thrown out and drifting down
        int sparks = many(36);
        int[] colours = {VIOLET, GOLD, CYAN, RED, LILAC, WHITE};
        for (int i = 0; i < sparks; i++) {
            double a = Math.PI * 2.0 * r(seed, i + 200);
            double e = 0.2 + r(seed, i + 210) * 1.2;
            double speed = 5.0 + 6.0 * r(seed, i + 220);
            double out = speed * ease(age / 18.0);
            double h = 0.8 + Math.sin(e) * out * 0.9 - 0.0025 * age * age * (0.5 + r(seed, i + 230));
            if (h < 0.1) {
                continue;
            }
            double px = x + Math.cos(a) * Math.cos(e) * out;
            double pz = z + Math.sin(a) * Math.cos(e) * out;
            double vy = age < 14.0 ? Math.sin(e) : -0.6;
            FireMesh.streak(sink, px, y + h, pz, Math.cos(a) * Math.cos(e), vy, Math.sin(a) * Math.cos(e), 0.6 + 0.4 * r(seed, i + 240), 0.06,
                colours[i % colours.length], 0.95 * Math.max(0.0, 1.0 - u * 1.1));
        }
    }

    /**
     * A trail of light behind a limb ({@code pts}: the newest point first, {@code count} of them, camera-relative xyz): a ribbon
     * {@code width} wide at its head thinning to nothing at its tail, white along its middle and {@code edge} at its sides, turned to the
     * eye, with a second one square to it so it has body from any side.
     */
    public static void trail(FireMesh.Sink sink, double[] pts, int count, double width, int edge, double alpha) {
        if (count < 2 || alpha < 0.004) {
            return;
        }
        double[] xyz = new double[12];
        int[] argb = new int[4];
        for (int i = 0; i + 1 < count; i++) {
            int a = i * 3;
            int b = a + 3;
            double dx = pts[b] - pts[a];
            double dy = pts[b + 1] - pts[a + 1];
            double dz = pts[b + 2] - pts[a + 2];
            double dl = Math.sqrt(dx * dx + dy * dy + dz * dz);
            if (dl < 1.0E-4) {
                continue;
            }
            // to the eye: square to the segment and to the line of sight
            double vx = pts[a];
            double vy = pts[a + 1];
            double vz = pts[a + 2];
            double sx = dy * vz - dz * vy;
            double sy = dz * vx - dx * vz;
            double sz = dx * vy - dy * vx;
            double sl = Math.sqrt(sx * sx + sy * sy + sz * sz);
            if (sl < 1.0E-6) {
                continue;
            }
            sx /= sl;
            sy /= sl;
            sz /= sl;
            double ux = (dy * sz - dz * sy) / dl;
            double uy = (dz * sx - dx * sz) / dl;
            double uz = (dx * sy - dy * sx) / dl;
            double t0 = i / (double) (count - 1);
            double t1 = (i + 1) / (double) (count - 1);
            double w0 = width * (1.0 - t0);
            double w1 = width * (1.0 - t1);
            int c0 = FireMesh.argb(alpha * (1.0 - t0), FireMesh.mix(WHITE, edge, t0));
            int c1 = FireMesh.argb(alpha * (1.0 - t1), FireMesh.mix(WHITE, edge, t1));
            for (int pass = 0; pass < 2; pass++) {
                double px = pass == 0 ? sx : ux * 0.6;
                double py = pass == 0 ? sy : uy * 0.6;
                double pz = pass == 0 ? sz : uz * 0.6;
                for (int side = -1; side <= 1; side += 2) {
                    xyz[0] = pts[a];
                    xyz[1] = pts[a + 1];
                    xyz[2] = pts[a + 2];
                    xyz[3] = pts[a] + px * w0 * side;
                    xyz[4] = pts[a + 1] + py * w0 * side;
                    xyz[5] = pts[a + 2] + pz * w0 * side;
                    xyz[6] = pts[b] + px * w1 * side;
                    xyz[7] = pts[b + 1] + py * w1 * side;
                    xyz[8] = pts[b + 2] + pz * w1 * side;
                    xyz[9] = pts[b];
                    xyz[10] = pts[b + 1];
                    xyz[11] = pts[b + 2];
                    argb[0] = c0;
                    argb[1] = FireMesh.argb(0.0, edge);
                    argb[2] = FireMesh.argb(0.0, edge);
                    argb[3] = c1;
                    sink.quad(xyz, argb);
                }
            }
        }
    }
}
