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
 * ages in ticks; pure, so the tests count what each draws. Matched to HexB1tDev's recordings of the moves, in the cel shapes of
 * lucci/LeopardInk: Six Styles' blows throw sheets of light bands, two-tone clouds and paint droplets, the fifth driving a tunnel of
 * violet lightning on through; Finger Pistol's jabs fire violet bullets with dark streaks and red curls, its finishing thrust a dark
 * blot with red splatter and gold crescents; Sonic Kick swings a red ring round the kicking leg and flies a white-cyan needle that
 * leaves white puffs and bursts in pink petals, white smoke, red zigzags and a cyan bubble; Infinity Drive's dust, red-yellow hit stars
 * and the lavender dome with gold needles. Heaven's Demise is lucci/DemiseArt's. Everything lives in the air where it happens: nothing
 * is laid along the ground as a trail.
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
     * One of Six Styles' blows landing at ({@code x}, {@code y}, {@code z}) (the body struck), thrown along ({@code dx}, {@code dy},
     * {@code dz}) (unit), {@code step} 0 to 4, as HexB1tDev's recordings show them: the body struck flashing white; the rising blow a
     * sheet of thorned bands of light shot up and through it; the cross a burst of anime cloud billowing on; the sweep a level tunnel of
     * black flame filled with violet lightning driven through it; the falling blow a sheet of bands driven down through it; the launcher
     * a rising tunnel, a sheet and a great cloud, paint thrown everywhere.
     */
    public static void six(FireMesh.Sink sink, double x, double y, double z, double dx, double dy, double dz, int step, double age, int seed) {
        boolean last = step >= 4;
        double life = last ? TUNNEL_LIFE : SIX_LIFE;
        if (age < 0.0 || age > life) {
            return;
        }
        double[] b = new double[6];
        FireMesh.basis(dx, dy, dz, b);
        // the side across the blow, and the world's up across it, for the sheets' slant
        double sx = -dz;
        double sz = dx;
        double sl = Math.max(1.0E-6, Math.sqrt(sx * sx + sz * sz));
        sx /= sl;
        sz /= sl;
        LeopardInk.flash(sink, x, y, z, 0.85, age, seed);
        switch (Math.max(0, Math.min(4, step))) {
            case 0, 3 -> {
                double slant = step == 0 ? 0.75 : -0.75;
                double ux = sx * Math.cos(slant);
                double uy = Math.sin(slant);
                double uz = sz * Math.cos(slant);
                // the bands race along the blow tipped up (the rising blow) or down (the falling one) through the body
                double tx = dx;
                double ty = dy + (step == 0 ? 0.35 : -0.35);
                double tz = dz;
                double tl = Math.sqrt(tx * tx + ty * ty + tz * tz);
                LeopardInk.sheet(sink, x, y, z, tx / tl, ty / tl, tz / tl, ux, uy, uz, 7, 0.32, 4.2, 0.3, age, life, true, seed);
                LeopardInk.cloud(sink, x - dx * 0.2, y, z - dz * 0.2, dx, dy + 0.2, dz, 4, 0.55, 1.4, age, life, seed + 3);
                LeopardInk.droplets(sink, x, y, z, dx, dy + 0.25, dz, 10, 0.13, 3.2, age, life, seed + 5);
            }
            case 1 -> {
                LeopardInk.cloud(sink, x, y, z, dx, dy + 0.1, dz, 9, 0.95, 2.8, age, life, seed + 3);
                LeopardInk.droplets(sink, x, y, z, dx, dy + 0.3, dz, 12, 0.14, 3.6, age, life, seed + 5);
                LeopardInk.sheet(sink, x, y - 0.2, z, dx, dy, dz, sx, 0.0, sz, 3, 0.5, 2.4, 0.12, age, life * 0.6, false, seed + 7);
            }
            case 2 -> {
                LeopardInk.tunnel(sink, x - dx * 1.2, y, z - dz * 1.2, dx, dy, dz, 5.0, 0.95, age, life, seed);
                LeopardInk.cloud(sink, x - dx * 1.0, y - 0.3, z - dz * 1.0, -dx, 0.3, -dz, 4, 0.5, 1.0, age, life, seed + 3);
            }
            default -> {
                // the launcher: a tunnel driven up and through, a sheet with it and a great cloud
                double tx = dx;
                double ty = dy + 0.55;
                double tz = dz;
                double tl = Math.sqrt(tx * tx + ty * ty + tz * tz);
                tx /= tl;
                ty /= tl;
                tz /= tl;
                LeopardInk.tunnel(sink, x - tx * 1.4, y - ty * 1.4, z - tz * 1.4, tx, ty, tz, 6.5, 1.25, age, life, seed);
                LeopardInk.sheet(sink, x, y, z, tx, ty, tz, sx, 0.0, sz, 6, 0.38, 4.6, 0.32, age, life * 0.8, true, seed + 2);
                LeopardInk.cloud(sink, x, y - 0.3, z, dx, 0.25, dz, 10, 1.05, 3.0, age, life, seed + 3);
                LeopardInk.droplets(sink, x, y, z, tx, ty, tz, 16, 0.16, 4.5, age, life, seed + 5);
            }
        }
    }

    // ------------------------------------------------------------------------------------------------------ X: Finger Pistol

    /**
     * One of Finger Pistol's jabs at ({@code x}, {@code y}, {@code z}) (the body struck, or the air ahead) along ({@code dx}, ...), as
     * the recording shows them: violet bullets of air shot through it in a narrow cone, long dark streaks racing with them, a white
     * glint where it lands and red curls of flame thrown off.
     */
    public static void jab(FireMesh.Sink sink, double x, double y, double z, double dx, double dy, double dz, double age, int seed) {
        if (age < 0.0 || age > JAB_LIFE) {
            return;
        }
        double u = age / JAB_LIFE;
        double fade = 1.0 - u;
        double[] b = new double[6];
        FireMesh.basis(dx, dy, dz, b);
        for (int k = 0; k < 7; k++) {
            double a = Math.PI * 2.0 * r(seed, k);
            double off = 0.85 * Math.sqrt(r(seed, k + 10));
            double ox = (b[0] * Math.cos(a) + b[3] * Math.sin(a)) * off;
            double oy = (b[1] * Math.cos(a) + b[4] * Math.sin(a)) * off;
            double oz = (b[2] * Math.cos(a) + b[5] * Math.sin(a)) * off;
            double run = -2.4 + 4.2 * u + r(seed, k + 20) * 0.9;
            double len = 0.7 + 0.5 * r(seed, k + 30);
            double px = x + ox + dx * run;
            double py = y + oy + dy * run;
            double pz = z + oz + dz * run;
            // a violet bullet: pointed ahead, its tail fat
            LeopardInk.spike(sink, px + dx * len, py + dy * len, pz + dz * len, px, py, pz, 0.11, LeopardInk.PALE, LeopardInk.VIOLET, fade);
            // a long dark streak racing with it
            double sl = 1.6 + 1.2 * r(seed, k + 40);
            LeopardInk.spike(sink, px + dx * 0.4 - ox * 0.5, py + dy * 0.4 - oy * 0.5, pz + dz * 0.4 - oz * 0.5, px - dx * sl, py - dy * sl,
                pz - dz * sl, 0.05, LeopardInk.NIGHT, LeopardInk.INK, 0.85 * fade);
        }
        if (age < 4.0) {
            LeopardInk.flash(sink, x, y, z, 0.35, age * 1.25, seed);
        }
        LeopardInk.curl(sink, x, y, z, -dx + (r(seed, 60) - 0.5), 0.6, -dz + (r(seed, 61) - 0.5), 0.55, age, JAB_LIFE, seed + 3);
        if (r(seed, 62) < 0.5) {
            LeopardInk.curl(sink, x, y + 0.3, z, dx, 0.4, dz, 0.45, age, JAB_LIFE, seed + 9);
        }
    }

    /**
     * Finger Pistol's finishing thrust at ({@code x}, {@code y}, {@code z}) along ({@code dx}, ...): a blot of black flame bursts over
     * the body with red spikes thrust out of it, red splatter flung everywhere, then golden crescents swung up through it and a white
     * flash.
     */
    public static void thrust(FireMesh.Sink sink, double x, double y, double z, double dx, double dy, double dz, double age, int seed) {
        if (age < 0.0 || age > FINAL_LIFE) {
            return;
        }
        LeopardInk.blot(sink, x, y, z, 1.3, age, 7.0, seed);
        LeopardInk.splatter(sink, x, y, z, 18, 0.2, 2.4, age - 2.0, 12.0, seed + 1);
        double u = age / FINAL_LIFE;
        double fade = 1.0 - u * u;
        double sx = -dz;
        double sz = dx;
        double sl = Math.max(1.0E-6, Math.sqrt(sx * sx + sz * sz));
        sx /= sl;
        sz /= sl;
        if (age >= 3.0) {
            double t = age - 3.0;
            double swing = -1.2 + 2.6 * ease(t / 5.0);
            FireMesh.arc(sink, x, y, z, sx, 0.0, sz, 1.5 + 0.3 * u, 0.42, swing, 2.4, 0.15, GOLD, 0.95 * fade);
            FireMesh.arc(sink, x, y, z, sx, 0.0, sz, 1.75 + 0.35 * u, 0.22, swing - 0.2, 2.6, 0.2, ORANGE, 0.85 * fade);
            FireMesh.arc(sink, x, y, z, sx, 0.0, sz, 1.32 + 0.25 * u, 0.1, swing + 0.15, 2.2, 0.1, WHITE, 0.9 * fade);
            FireMesh.arc(sink, x, y, z, dx, 0.0, dz, 1.9 + 0.5 * u, 0.16, swing * 1.3, 2.0, 0.2, GOLD, 0.7 * fade);
        }
        LeopardInk.flash(sink, x, y, z, 0.9, age - 2.0, seed + 5);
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

    /**
     * The kick that throws the bolt, at the foot ({@code x}, ...) facing ({@code dx}, ...): a great swirl of red flame swept round the
     * body with a white edge inside it, as the recording shows.
     */
    public static void kick(FireMesh.Sink sink, double x, double y, double z, double dx, double dy, double dz, double age, int seed) {
        if (age < 0.0 || age > KICK_LIFE * 1.6) {
            return;
        }
        double u = age / (KICK_LIFE * 1.6);
        double fade = 1.0 - u * u;
        double sweep = 5.2 * ease(age / 4.0);
        double cx = x - dx * 1.2;
        double cy = y - 0.1;
        double cz = z - dz * 1.2;
        double a0 = Math.atan2(dz, dx) + Math.PI;
        // a great ring of red flame swept round the body, outlined in black flame, a white edge inside it, a second ring tipped across it
        FireMesh.arc(sink, cx, cy, cz, 0.0, 1.0, 0.0, 2.3, 0.9, a0, sweep, 0.35, LeopardInk.RED, 0.95 * fade);
        FireMesh.arc(sink, cx, cy - 0.05, cz, 0.0, 1.0, 0.0, 2.85, 0.22, a0 + 0.1, sweep * 0.95, 0.4, LeopardInk.INK, 0.9 * fade);
        FireMesh.arc(sink, cx, cy + 0.05, cz, 0.0, 1.0, 0.0, 1.8, 0.14, a0 + 0.2, sweep * 0.9, 0.3, WHITE, 0.95 * fade);
        FireMesh.arc(sink, cx, cy + 0.4, cz, -dz * 0.4, 1.0, dx * 0.4, 2.0, 0.5, a0 + 1.0, sweep * 0.8, 0.3, LeopardInk.CRIMSON, 0.8 * fade);
        for (int k = 0; k < 6; k++) {
            LeopardInk.curl(sink, cx + (r(seed, k) - 0.5) * 4.0, cy + r(seed, k + 5), cz + (r(seed, k + 9) - 0.5) * 4.0, dx, 0.4, dz, 1.0, age,
                KICK_LIFE * 1.6, seed + k);
        }
    }

    /**
     * Sonic Kick's bolt, its head at ({@code x}, {@code y}, {@code z}) flying along ({@code dx}, ...): a thin needle of white-cyan light,
     * red lightning outlined in black flame winding round it (new every tick); the white puffs it leaves are the client's (each one
     * {@link #puff}).
     */
    public static void bolt(FireMesh.Sink sink, double x, double y, double z, double dx, double dy, double dz, double age, double fade, int seed) {
        double live = 1.0 - clamp(fade);
        if (live < 0.02) {
            return;
        }
        LeopardInk.spike(sink, x + dx * 0.4, y + dy * 0.4, z + dz * 0.4, x - dx * 3.6, y - dy * 3.6, z - dz * 3.6, 0.16, LeopardInk.ICE,
            LeopardInk.CYAN, live);
        LeopardInk.spike(sink, x + dx * 0.5, y + dy * 0.5, z + dz * 0.5, x - dx * 1.6, y - dy * 1.6, z - dz * 1.6, 0.07, WHITE, LeopardInk.ICE,
            live);
        int tick = (int) age;
        double[] b = new double[6];
        FireMesh.basis(dx, dy, dz, b);
        for (int k = 0; k < 2; k++) {
            double a0 = Math.PI * (k + r(seed, tick * 3 + k));
            double rad = 0.35;
            double ox = (b[0] * Math.cos(a0) + b[3] * Math.sin(a0)) * rad;
            double oy = (b[1] * Math.cos(a0) + b[4] * Math.sin(a0)) * rad;
            double oz = (b[2] * Math.cos(a0) + b[5] * Math.sin(a0)) * rad;
            LeopardInk.zigzag(sink, x + ox * 0.3, y + oy * 0.3, z + oz * 0.3, x - dx * 2.2 + ox, y - dy * 2.2 + oy, z - dz * 2.2 + oz, 0.05,
                live, seed * 11 + k + tick * 7);
        }
    }

    /** One white puff the bolt leaves in the air where it flew ({@code age} since): a small cloud of white smoke swelling and thinning. */
    public static void puff(FireMesh.Sink sink, double x, double y, double z, double age, int seed) {
        if (age < 0.0 || age > 14.0) {
            return;
        }
        double u = age / 14.0;
        double size = 0.32 + 0.3 * Math.min(1.0, age / 5.0);
        int[] c = LeopardInk.SMOKE;
        for (int k = 0; k < 2; k++) {
            LeopardInk.lobe(sink, x + (r(seed, k) - 0.5) * 0.5, y + 0.25 * u + r(seed, k + 3) * 0.2, z + (r(seed, k + 6) - 0.5) * 0.5,
                size * (0.7 + 0.3 * r(seed, k + 9)) * (1.0 - 0.5 * u), 0.95 * (1.0 - u * u), seed + k, c[0], c[1], c[2], c[3]);
        }
    }

    /**
     * Sonic Kick's burst at ({@code x}, ...), as the recording shows it: a great pink flower of light flashed open, thick red lightning
     * outlined in black flame thrown out, white smoke billowing, violet slivers flung, then a bubble of cyan light full of white shards
     * that swells and bursts.
     */
    public static void blast(FireMesh.Sink sink, double x, double y, double z, double radius, double age, int seed) {
        if (age < 0.0 || age > BOLT_BURST_LIFE) {
            return;
        }
        double u = age / BOLT_BURST_LIFE;
        LeopardInk.petals(sink, x, y + 0.3, z, radius * 0.9, age, seed);
        int[] c = LeopardInk.SMOKE;
        int lobes = 9;
        double grow = Math.min(1.0, age / 6.0);
        for (int i = 0; i < lobes; i++) {
            double a = Math.PI * 2.0 * (i + r(seed, i)) / lobes;
            double out = radius * (0.2 + 0.55 * grow) * (0.6 + 0.5 * r(seed, i + 10));
            double h = -0.4 + 0.8 * r(seed, i + 20) + 0.3 * u;
            LeopardInk.lobe(sink, x + Math.cos(a) * out, y + h, z + Math.sin(a) * out, radius * (0.22 + 0.12 * r(seed, i + 30)) * (0.6 + 0.6 * grow)
                * (u < 0.6 ? 1.0 : 1.0 - (u - 0.6) / 0.4), 0.97, seed * 7 + i, c[0], c[1], c[2], c[3]);
        }
        if (age >= 1.0 && age < 16.0) {
            double f = 1.0 - (age - 1.0) / 15.0;
            int beat = (int) (age / 3.0);
            for (int i = 0; i < 5; i++) {
                double a = Math.PI * 2.0 * r(seed, i + 40 + beat * 9);
                double e = (r(seed, i + 50) - 0.3) * 1.2;
                double len = radius * (0.7 + 0.5 * r(seed, i + 60));
                double vx = Math.cos(a) * Math.cos(e);
                double vy = Math.sin(e);
                double vz = Math.sin(a) * Math.cos(e);
                LeopardInk.zigzag(sink, x + vx * 0.5, y + vy * 0.5, z + vz * 0.5, x + vx * len, y + vy * len, z + vz * len, 0.13, f,
                    seed * 23 + i + beat * 31);
            }
        }
        if (age < 10.0) {
            double f = 1.0 - age / 10.0;
            for (int i = 0; i < 10; i++) {
                double a = Math.PI * 2.0 * r(seed, i + 70);
                double e = (r(seed, i + 80) - 0.4) * 1.2;
                double vx = Math.cos(a) * Math.cos(e);
                double vy = Math.sin(e);
                double vz = Math.sin(a) * Math.cos(e);
                double out = 0.6 + radius * 1.3 * ease(age / 8.0);
                LeopardInk.spike(sink, x + vx * (out + 0.5), y + vy * (out + 0.5), z + vz * (out + 0.5), x + vx * out, y + vy * out, z + vz * out,
                    0.06, LeopardInk.LAVENDER, LeopardInk.VIOLET, f);
            }
        }
        // the bubble of cyan light, full of white shards
        if (age >= 4.0) {
            double t = (age - 4.0) / (BOLT_BURST_LIFE - 4.0);
            double rr = radius * (0.5 + 0.6 * ease(t * 1.6));
            double f = 1.0 - t * t;
            FireMesh.shell(sink, x, y, z, rr, LeopardInk.CYAN, 0.22 * f, 0.7 * f);
            for (int i = 0; i < 12; i++) {
                double a = Math.PI * 2.0 * r(seed, i + 90);
                double e = (r(seed, i + 100) - 0.5) * 2.0;
                double d = rr * (0.3 + 0.6 * r(seed, i + 110));
                double px = x + Math.cos(a) * Math.cos(e) * d;
                double py = y + Math.sin(e) * d;
                double pz = z + Math.sin(a) * Math.cos(e) * d;
                LeopardInk.spike(sink, px, py, pz, px + Math.cos(a) * 0.5, py + 0.3, pz + Math.sin(a) * 0.5, 0.09, WHITE, LeopardInk.ICE, f);
            }
        }
    }

    // ------------------------------------------------------------------------------------------------------ V: Infinity Drive

    /**
     * The dash in from A to B (at the body's height), as the recording shows it: a puff of white dust where it left, a few violet bits
     * kicked up, a streak of the body's passing.
     */
    public static void dash(FireMesh.Sink sink, double ax, double ay, double az, double bx, double by, double bz, double age, int seed) {
        if (age < 0.0 || age > DASH_LIFE * 2.0) {
            return;
        }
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
        int[] c = LeopardInk.SMOKE;
        double u = age / (DASH_LIFE * 2.0);
        for (int k = 0; k < 4; k++) {
            double t = 0.12 * k;
            LeopardInk.lobe(sink, ax + dx * t + (r(seed, k) - 0.5) * 0.6, ay - 1.0 + 0.3 * r(seed, k + 3) + 0.3 * u, az + dz * t
                + (r(seed, k + 6) - 0.5) * 0.6, (0.55 - 0.08 * k) * (0.7 + 0.5 * Math.min(1.0, age / 4.0)) * (1.0 - 0.6 * u), 0.95 * (1.0 - u * u),
                seed + k, c[0], c[1], c[2], c[3]);
        }
        LeopardInk.droplets(sink, ax, ay - 0.8, az, -ux, 0.5, -uz, 6, 0.1, 1.4, age, DASH_LIFE * 2.0, seed + 9);
        if (age < DASH_LIFE) {
            double f = 1.0 - age / DASH_LIFE;
            LeopardInk.spike(sink, bx - ux * 0.5, by, bz - uz * 0.5, ax, ay, az, 0.45 * f, LeopardInk.ICE, 0x9FB3D9, 0.6 * f);
        }
    }

    /**
     * A blow of Infinity Drive landing at ({@code x}, ...) (the body struck): a red star of flame with a yellow heart; the blows from
     * every side ({@code size} over 1.5) a red cross and a dark smudge of the body that threw it.
     */
    public static void flash(FireMesh.Sink sink, double x, double y, double z, double dx, double dy, double dz, double size, double age, int seed) {
        if (age < 0.0 || age > FLASH_LIFE) {
            return;
        }
        LeopardInk.star(sink, x, y, z, 0.8 * size, 12, LeopardInk.RED, LeopardInk.CRIMSON, LeopardInk.YELLOW, age, FLASH_LIFE, seed);
        if (size > 1.5) {
            LeopardInk.cross(sink, x + (r(seed, 1) - 0.5) * 0.6, y + 0.4, z + (r(seed, 2) - 0.5) * 0.6, 0.5, age, seed);
            LeopardInk.smudge(sink, x - dx * 1.2, y, z - dz * 1.2, -dz, 0.0, dx, 1.6, age, FLASH_LIFE, seed + 3);
        }
        LeopardInk.splatter(sink, x, y, z, 6, 0.1, 1.2, age, FLASH_LIFE, seed + 5);
    }

    /**
     * Infinity Drive's last blow at ({@code x}, ...), as the recording shows it: a yellow starburst ringed by grey arcs of the blow's
     * swing, a red jagged burst with yellow flame through it, then a great arching splash of lavender with golden needles rising in it.
     */
    public static void starburst(FireMesh.Sink sink, double x, double y, double z, double age, int seed) {
        if (age < 0.0 || age > STAR_LIFE) {
            return;
        }
        LeopardInk.star(sink, x, y, z, 2.2, 18, LeopardInk.YELLOW, LeopardInk.AMBER, LeopardInk.SUN, age, 8.0, seed);
        if (age < 9.0) {
            double f = 1.0 - age / 9.0;
            double sw = ease(age / 7.0);
            for (int k = 0; k < 3; k++) {
                double a = k * 2.1;
                FireMesh.arc(sink, x, y, z, Math.cos(a) * 0.5, 1.0, Math.sin(a) * 0.5, 2.4 + 0.5 * k, 0.22, a + sw * 3.0, 2.0, 0.3,
                    LeopardInk.SMEAR, 0.55 * f);
            }
        }
        LeopardInk.star(sink, x, y, z, 2.0, 14, LeopardInk.RED, LeopardInk.INK, LeopardInk.YELLOW, age - 4.0, 9.0, seed + 7);
        LeopardInk.splatter(sink, x, y, z, 16, 0.22, 2.8, age - 4.0, 12.0, seed + 9);
        LeopardInk.dome(sink, x, y - 1.0, z, 2.8, age - 8.0, STAR_LIFE - 8.0, seed + 11);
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
