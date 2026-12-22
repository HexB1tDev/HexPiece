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
package com.hexhaki.piece.gomu;

import com.hexhaki.piece.dragon.FireMesh;

/**
 * The Nika fruit's base form's effects, cartoon solids drawn from the same flat bands as every fruit's: the bang where a rubber fist
 * lands (a golden burst of spikes, tumbling stars, puffs of toon smoke, white rings of shock), the pop the fist leaves the shoulder
 * with, the rings of air it punches through on its way, the air pressed in front of it, the wind drawn into a punch being wound up, the
 * rubber rippling where a bullet bounces off it, Gear 5 bursting out of a body. With Haki on the burst is a flash of white light with the Ryou's colour round it. Pure:
 * eye-centred coordinates into a FireMesh.Sink.
 */
public final class GomuArt {
    private GomuArt() {
    }

    /** The burst's bands, its edge to its heart, and the stars'. */
    static final int ORANGE = 0xFF8A1C;
    static final int GOLD = 0xFFC52E;
    static final int YELLOW = 0xFFE66B;
    static final int CREAM = 0xFFF7D2;
    static final int WHITE = 0xFFFFFF;

    /** How long a bang lasts (ticks). */
    public static final double BANG_LIFE = 18.0;
    static final int SPIKES = 12;
    static final int STARS = 7;
    static final int PUFFS = 13;

    /** The toon smoke's three tones. */
    static final int SMOKE_MID = 0xDDE7F3;
    static final int SMOKE_SHADE = 0xA9BBD3;

    static final double[] B = new double[6];
    static final double[] RB = new double[6];

    static double frac(int seed, int i) {
        return FireMesh.rand(seed, i);
    }

    /** A ball of toon smoke. */
    public static void puff(FireMesh.Sink sink, double x, double y, double z, double r, double age, int seed) {
        FireMesh.cloud(sink, x, y, z, r, 0.34, WHITE, SMOKE_MID, SMOKE_SHADE, 1.0, age, seed);
    }

    /** As FireMesh.ring, round enough to stand right beside the eye. */
    public static void ring(FireMesh.Sink sink, double x, double y, double z, double ux, double uy, double uz, double radius, double width, double rise,
                     int rgb, double alpha) {
        if (alpha < 0.004 || radius < 0.02) {
            return;
        }
        FireMesh.basis(ux, uy, uz, RB);
        double dist = Math.sqrt(x * x + y * y + z * z);
        int steps = Math.max(16, Math.min(56, (int) (radius * 260.0 / Math.max(1.5, dist))));
        int mid = FireMesh.argb(alpha, rgb);
        int clear = FireMesh.argb(0.0, rgb);
        double r0 = Math.max(0.0, radius - width * 0.5);
        double r2 = radius + width * 0.5;
        double half = rise * 0.5;
        for (int i = 0; i < steps; i++) {
            double a0 = i * Math.PI * 2.0 / steps;
            double a1 = (i + 1) * Math.PI * 2.0 / steps;
            double ax = RB[0] * Math.cos(a0) + RB[3] * Math.sin(a0);
            double ay = RB[1] * Math.cos(a0) + RB[4] * Math.sin(a0);
            double az = RB[2] * Math.cos(a0) + RB[5] * Math.sin(a0);
            double bx = RB[0] * Math.cos(a1) + RB[3] * Math.sin(a1);
            double by = RB[1] * Math.cos(a1) + RB[4] * Math.sin(a1);
            double bz = RB[2] * Math.cos(a1) + RB[5] * Math.sin(a1);
            FireMesh.quad(sink, x + ax * r0, y + ay * r0, z + az * r0, clear, x + ax * radius + ux * half, y + ay * radius + uy * half,
                z + az * radius + uz * half, mid, x + bx * radius + ux * half, y + by * radius + uy * half, z + bz * radius + uz * half, mid,
                x + bx * r0, y + by * r0, z + bz * r0, clear);
            FireMesh.quad(sink, x + ax * radius + ux * half, y + ay * radius + uy * half, z + az * radius + uz * half, mid, x + ax * r2 + ux * rise,
                y + ay * r2 + uy * rise, z + az * r2 + uz * rise, clear, x + bx * r2 + ux * rise, y + by * r2 + uy * rise, z + bz * r2 + uz * rise,
                clear, x + bx * radius + ux * half, y + by * radius + uy * half, z + bz * radius + uz * half, mid);
        }
    }

    /**
     * A fist landing at ({@code x}, {@code y}, {@code z}), going along ({@code wx}, {@code wy}, {@code wz}) (unit), {@code age} ticks ago,
     * {@code size} the fist's radius (blocks), {@code rim} the Haki's colour (RGB) with Haki on, or 0.
     */
    public static void bang(FireMesh.Sink sink, double x, double y, double z, double wx, double wy, double wz, double age, double size, int rim,
                            int seed) {
        if (age < 0.0 || age > BANG_LIFE) {
            return;
        }
        double big = 0.55 + 1.55 * size;
        FireMesh.basis(wx, wy, wz, B);
        double[] b = B.clone();
        int edge = rim != 0 ? rim : ORANGE;
        int body = rim != 0 ? FireMesh.mix(rim, WHITE, 0.55) : GOLD;
        int heart = rim != 0 ? WHITE : YELLOW;
        // the flash: a ball of light swelling and gone in four ticks
        if (age < 4.0) {
            double u = age / 4.0;
            FireMesh.shell(sink, x, y, z, big * (0.7 + 0.8 * u), rim != 0 ? WHITE : CREAM, 0.75 * (1.0 - u), 0.0);
        }
        // the burst: a crown of fat spikes thrown back and out from the blow, popping past its size and sucked back in
        if (age < 9.0) {
            double pop = age < 2.0 ? 1.25 * Math.sin(Math.PI * 0.5 * age / 2.0) : age < 4.0 ? 1.25 - 0.25 * (age - 2.0) / 2.0
                : Math.max(0.0, 1.0 - GomuClock.smooth((age - 4.5) / 4.5));
            for (int k = 0; k < SPIKES; k++) {
                double a = (k + 0.5 * frac(seed, k)) * Math.PI * 2.0 / SPIKES;
                double lean = -0.12 - 0.3 * frac(seed, k + 20);
                double ox = (b[0] * Math.cos(a) + b[3] * Math.sin(a)) + wx * lean;
                double oy = (b[1] * Math.cos(a) + b[4] * Math.sin(a)) + wy * lean;
                double oz = (b[2] * Math.cos(a) + b[5] * Math.sin(a)) + wz * lean;
                double l = Math.sqrt(ox * ox + oy * oy + oz * oz);
                double tall = big * pop * (k % 2 == 0 ? 1.7 : 1.15) * (0.85 + 0.3 * frac(seed, k + 40));
                spike(sink, x, y, z, ox / l, oy / l, oz / l, big * 0.22 * pop, tall, big * 0.25 * pop, edge, body, heart, seed + k);
            }
            // its heart, whole
            FireMesh.shell(sink, x - wx * big * 0.1, y - wy * big * 0.1, z - wz * big * 0.1, big * 0.36 * pop, heart, 0.96, 0.0);
        }
        // two rings of shock racing out round the blow's line
        for (int k = 0; k < 2; k++) {
            double t = age - k * 1.7;
            if (t < 0.0 || t > 9.0) {
                continue;
            }
            double u = t / 9.0;
            double r = big * (0.5 + (3.0 - k) * (1.0 - (1.0 - u) * (1.0 - u)));
            ring(sink, x - wx * 0.1, y - wy * 0.1, z - wz * 0.1, -wx, -wy, -wz, r, big * (0.55 - 0.3 * u), big * 0.35, k == 1 && rim != 0 ? rim : WHITE,
                0.9 * (1.0 - u));
        }
        // toon smoke rolling out all round
        double smoke = (age - 1.5) / (BANG_LIFE - 1.5);
        if (smoke > 0.0) {
            for (int k = 0; k < PUFFS; k++) {
                double a = (k + 0.7 * frac(seed, k + 60)) * Math.PI * 2.0 / PUFFS;
                double go = big * (0.5 + 1.35 * (1.0 - Math.pow(1.0 - smoke, 3.0))) * (0.55 + 0.75 * frac(seed, k + 80));
                double back = big * (0.25 - 0.9 * frac(seed, k + 100) * smoke);
                double px = x + (b[0] * Math.cos(a) + b[3] * Math.sin(a)) * go + wx * back;
                double py = y + (b[1] * Math.cos(a) + b[4] * Math.sin(a)) * go + wy * back + 0.35 * smoke * big;
                double pz = z + (b[2] * Math.cos(a) + b[5] * Math.sin(a)) * go + wz * back;
                double r = big * 0.36 * (0.7 + 0.6 * frac(seed, k + 120)) * Math.sin(Math.PI * Math.min(1.0, 0.2 + 0.8 * smoke));
                puff(sink, px, py, pz, r, age, seed + k * 13);
            }
        }
        // stars knocked out of it, tumbling in the air
        for (int k = 0; k < STARS; k++) {
            double life = 11.0 + 6.0 * frac(seed, k + 140);
            if (age > life) {
                continue;
            }
            double a = (k + frac(seed, k + 160)) * Math.PI * 2.0 / STARS;
            double out = 0.12 + 0.1 * frac(seed, k + 180);
            double go = big * (0.4 + out * age * (1.0 - 0.018 * age) * 1.7);
            double px = x + (b[0] * Math.cos(a) + b[3] * Math.sin(a)) * go - wx * go * 0.35;
            double py = y + (b[1] * Math.cos(a) + b[4] * Math.sin(a)) * go - wy * go * 0.35 + (0.1 * age - 0.011 * age * age) * big * 0.7;
            double pz = z + (b[2] * Math.cos(a) + b[5] * Math.sin(a)) * go - wz * go * 0.35;
            double r = (0.09 + 0.12 * size + 0.06 * frac(seed, k + 200)) * Math.min(1.0, age / 1.5) * (1.0 - GomuClock.smooth((age - life + 4.0) / 4.0));
            star(sink, px, py, pz, r, age * (0.22 + 0.2 * frac(seed, k + 220)) + k, age * 0.16 + k * 1.7, rim != 0 ? FireMesh.mix(rim, WHITE, 0.35) : GOLD,
                rim != 0 ? WHITE : YELLOW);
        }
    }

    /** How long a Gatling fist's landing lasts. */
    public static final double JAB_LIFE = 7.0;

    /** One of the Gatling's fists landing: a small burst, a ring and a puff, over at once (dozens a second land). */
    public static void jab(FireMesh.Sink sink, double x, double y, double z, double wx, double wy, double wz, double age, double size, int rim,
                           int seed) {
        if (age < 0.0 || age > JAB_LIFE) {
            return;
        }
        double big = 0.35 + 1.2 * size;
        int edge = rim != 0 ? rim : ORANGE;
        int body = rim != 0 ? FireMesh.mix(rim, WHITE, 0.55) : GOLD;
        int heart = rim != 0 ? WHITE : YELLOW;
        if (age < 4.5) {
            FireMesh.basis(wx, wy, wz, RB);
            double[] b = RB.clone();
            double pop = age < 1.2 ? 1.2 * age / 1.2 : 1.2 * (1.0 - GomuClock.smooth((age - 1.2) / 3.3));
            for (int k = 0; k < 6; k++) {
                double a = (k + 0.6 * frac(seed, k)) * Math.PI / 3.0;
                double ox = b[0] * Math.cos(a) + b[3] * Math.sin(a) - wx * 0.3;
                double oy = b[1] * Math.cos(a) + b[4] * Math.sin(a) - wy * 0.3;
                double oz = b[2] * Math.cos(a) + b[5] * Math.sin(a) - wz * 0.3;
                double l = Math.sqrt(ox * ox + oy * oy + oz * oz);
                spike(sink, x, y, z, ox / l, oy / l, oz / l, big * 0.12 * pop, big * pop * (k % 2 == 0 ? 1.25 : 0.85), big * 0.24 * pop, edge, body,
                    heart, seed + k);
            }
            FireMesh.shell(sink, x - wx * big * 0.08, y - wy * big * 0.08, z - wz * big * 0.08, big * 0.33 * pop, heart, 0.96, 0.0);
        }
        double u = age / JAB_LIFE;
        ring(sink, x - wx * 0.08, y - wy * 0.08, z - wz * 0.08, -wx, -wy, -wz, big * (0.4 + 1.1 * (1.0 - (1.0 - u) * (1.0 - u))), big * 0.34 * (1.0 - 0.6 * u),
            big * 0.15, WHITE, 0.7 * (1.0 - u));
        if (seed % 3 == 0 && age > 1.0) {
            double smoke = (age - 1.0) / (JAB_LIFE - 1.0);
            puff(sink, x - wx * 0.3 * smoke, y + 0.25 * smoke, z - wz * 0.3 * smoke, big * 0.4 * Math.sin(Math.PI * Math.min(1.0, 0.25 + 0.75 * smoke)), age,
                seed);
        }
    }

    static final double[] SPIKE = new double[12];

    /**
     * One fat spike of the burst out of ({@code x}, {@code y}, {@code z}) along ({@code ux}, {@code uy}, {@code uz}): from {@code from} out
     * to {@code tall}, {@code wide} across at its foot, four-sided, its foot in {@code heart}'s colour, its tip in {@code edge}'s.
     */
    static void spike(FireMesh.Sink sink, double x, double y, double z, double ux, double uy, double uz, double from, double tall, double wide,
                      int edge, int body, int heart, int seed) {
        if (tall < 0.03) {
            return;
        }
        FireMesh.basis(ux, uy, uz, B);
        double turn = frac(seed, 300) * 1.5;
        double hip = from + (tall - from) * 0.3;
        for (int k = 0; k < 4; k++) {
            double a = turn + k * Math.PI * 0.5;
            SPIKE[k * 3] = x + ux * hip + (B[0] * Math.cos(a) + B[3] * Math.sin(a)) * wide;
            SPIKE[k * 3 + 1] = y + uy * hip + (B[1] * Math.cos(a) + B[4] * Math.sin(a)) * wide;
            SPIKE[k * 3 + 2] = z + uz * hip + (B[2] * Math.cos(a) + B[5] * Math.sin(a)) * wide;
        }
        int foot = FireMesh.argb(0.96, heart);
        for (int k = 0; k < 4; k++) {
            int m = (k + 1) % 4;
            int side = FireMesh.argb(0.96, FireMesh.mix(body, edge, k % 2 == 0 ? 0.0 : 0.35));
            int tip = FireMesh.argb(0.96, FireMesh.mix(edge, body, k % 2 == 0 ? 0.35 : 0.0));
            FireMesh.quad(sink, x + ux * tall, y + uy * tall, z + uz * tall, tip, SPIKE[k * 3], SPIKE[k * 3 + 1], SPIKE[k * 3 + 2], side,
                SPIKE[m * 3], SPIKE[m * 3 + 1], SPIKE[m * 3 + 2], side, SPIKE[m * 3], SPIKE[m * 3 + 1], SPIKE[m * 3 + 2], side);
            FireMesh.quad(sink, x + ux * from * 0.3, y + uy * from * 0.3, z + uz * from * 0.3, foot, SPIKE[m * 3], SPIKE[m * 3 + 1],
                SPIKE[m * 3 + 2], side, SPIKE[k * 3], SPIKE[k * 3 + 1], SPIKE[k * 3 + 2], side, SPIKE[k * 3], SPIKE[k * 3 + 1],
                SPIKE[k * 3 + 2], side);
        }
    }

    /** How long Gear 5's burst out of a body lasts. */
    public static final double TURN_LIFE = 24.0;

    /**
     * Gear 5 bursting out of a body standing at ({@code x}, {@code y}, {@code z}) {@code age} ticks ago: a flash, white toon smoke whirled
     * out of it in a rising spiral, a crown of it thrown up, two rings of air round its middle and golden stars tumbling out.
     */
    public static void turned(FireMesh.Sink sink, double x, double y, double z, double age, int seed) {
        if (age < 0.0 || age > TURN_LIFE) {
            return;
        }
        double mid = y + 1.0;
        if (age < 4.0) {
            double u = age / 4.0;
            FireMesh.shell(sink, x, mid, z, 0.9 + 1.1 * u, WHITE, 0.7 * (1.0 - u), 0.0);
        }
        for (int k = 0; k < 2; k++) {
            double u = (age - k * 2.0) / 9.0;
            if (u > 0.0 && u < 1.0) {
                ring(sink, x, mid + 0.25 * k, z, 0.0, 1.0, 0.0, 0.6 + (3.1 - 0.8 * k) * (1.0 - (1.0 - u) * (1.0 - u)), 0.5 * (1.0 - 0.5 * u), 0.3,
                    k == 0 ? WHITE : YELLOW, 0.8 * (1.0 - u));
            }
        }
        double u = age / TURN_LIFE;
        double out = 1.0 - Math.pow(1.0 - u, 3.0);
        for (int k = 0; k < 16; k++) {
            // the spiral: each puff a little higher and a little further round than the last
            double part = (k + 0.5) / 16.0;
            double a = k * 2.0 * Math.PI / 8.0 + 1.5 * out + 0.4 * frac(seed, k);
            double go = 0.35 + (1.5 + 0.9 * frac(seed, k + 20)) * out;
            double r = (0.3 + 0.22 * frac(seed, k + 40)) * Math.sin(Math.PI * Math.min(1.0, 0.28 + 0.72 * u));
            puff(sink, x + Math.cos(a) * go, y + 0.25 + 1.5 * part + 0.5 * out, z + Math.sin(a) * go, r, age, seed + k * 13);
        }
        for (int k = 0; k < 6; k++) {
            double a = (k + frac(seed, k + 60)) * Math.PI / 3.0;
            double go = 0.2 + 0.75 * out;
            double r = (0.26 + 0.12 * frac(seed, k + 80)) * Math.sin(Math.PI * Math.min(1.0, 0.25 + 0.75 * u));
            puff(sink, x + Math.cos(a) * go, y + 1.7 + (1.1 + 0.5 * frac(seed, k + 100)) * out, z + Math.sin(a) * go, r, age, seed + 300 + k * 17);
        }
        for (int k = 0; k < 8; k++) {
            double life = 14.0 + 8.0 * frac(seed, k + 120);
            if (age > life) {
                continue;
            }
            double a = (k + frac(seed, k + 140)) * Math.PI / 4.0;
            double go = 0.4 + (0.2 + 0.08 * frac(seed, k + 160)) * age * (1.0 - 0.018 * age);
            double r = (0.13 + 0.08 * frac(seed, k + 180)) * Math.min(1.0, age / 1.5) * (1.0 - GomuClock.smooth((age - life + 5.0) / 5.0));
            star(sink, x + Math.cos(a) * go, mid + 0.4 + 0.16 * age - 0.012 * age * age, z + Math.sin(a) * go, r, age * 0.3 + k, age * 0.17 + k * 1.7, GOLD, YELLOW);
        }
    }

    static final double[] STAR = new double[36];

    /** A fat five-pointed star, solid, {@code r} round, turned by {@code spin} in its plane and {@code tumble} over: its faces lit apart. */
    public static void star(FireMesh.Sink sink, double x, double y, double z, double r, double spin, double tumble, int dark, int light) {
        if (r < 0.015) {
            return;
        }
        double ct = Math.cos(tumble);
        double st = Math.sin(tumble);
        double cy = Math.cos(tumble * 0.6 + 1.0);
        double sy = Math.sin(tumble * 0.6 + 1.0);
        for (int k = 0; k < 12; k++) {
            double px;
            double py;
            double pz;
            if (k < 10) {
                double a = spin + k * Math.PI / 5.0;
                double d = k % 2 == 0 ? r : r * 0.48;
                px = Math.cos(a) * d;
                py = Math.sin(a) * d;
                pz = 0.0;
            } else {
                px = 0.0;
                py = 0.0;
                pz = (k == 10 ? 1.0 : -1.0) * r * 0.36;
            }
            double qy = py * ct - pz * st;
            double qz = py * st + pz * ct;
            STAR[k * 3] = x + px * cy + qz * sy;
            STAR[k * 3 + 1] = y + qy;
            STAR[k * 3 + 2] = z - px * sy + qz * cy;
        }
        for (int side = 0; side < 2; side++) {
            int m = (10 + side) * 3;
            for (int k = 0; k < 10; k++) {
                int a = k * 3;
                int c = (k + 1) % 10 * 3;
                int col = FireMesh.argb(1.0, FireMesh.mix(dark, light, k % 2 == 0 ? 0.9 : 0.15));
                int mid = FireMesh.argb(1.0, FireMesh.mix(light, WHITE, 0.4));
                FireMesh.quad(sink, STAR[m], STAR[m + 1], STAR[m + 2], mid, STAR[a], STAR[a + 1], STAR[a + 2], col, STAR[c], STAR[c + 1],
                    STAR[c + 2], col, STAR[c], STAR[c + 1], STAR[c + 2], col);
            }
        }
    }

    /** How long the shoulder's pop lasts. */
    public static final double POP_LIFE = 10.0;

    /** A fist shot out of the shoulder at ({@code x}, {@code y}, {@code z}) along the way: a pop of air, a ring, puffs thrown back. */
    public static void pop(FireMesh.Sink sink, double x, double y, double z, double wx, double wy, double wz, double age, double size, int seed) {
        if (age < 0.0 || age > POP_LIFE) {
            return;
        }
        double u = age / POP_LIFE;
        double open = 1.0 - (1.0 - u) * (1.0 - u);
        ring(sink, x + wx * (0.5 + open), y + wy * (0.5 + open), z + wz * (0.5 + open), wx, wy, wz, size * (0.8 + 2.6 * open),
            size * (0.9 - 0.5 * u), size * 0.5, WHITE, 0.85 * (1.0 - u));
        FireMesh.basis(wx, wy, wz, B);
        double[] b = B.clone();
        for (int k = 0; k < 6; k++) {
            double a = (k + 0.6 * frac(seed, k)) * Math.PI / 3.0;
            double go = size * (0.6 + 1.9 * open) * (0.8 + 0.4 * frac(seed, k + 10));
            puff(sink, x + (b[0] * Math.cos(a) + b[3] * Math.sin(a)) * go - wx * open * size * 0.8,
                y + (b[1] * Math.cos(a) + b[4] * Math.sin(a)) * go - wy * open * size * 0.8,
                z + (b[2] * Math.cos(a) + b[5] * Math.sin(a)) * go - wz * open * size * 0.8,
                size * 0.45 * Math.min(1.0, age / 1.5) * (1.0 - u * u) * (0.7 + 0.5 * frac(seed, k + 20)), age, seed + k * 7);
        }
    }

    /** The rings of air the fist leaves behind along its way, one every so many blocks. */
    static final double RING_EVERY = 6.0;
    static final double RING_LIFE = 9.0;

    /**
     * The air a punch of {@code reach} blocks tore through, {@code t} after it was let go, from the shoulder ({@code sx}, {@code sy},
     * {@code sz}) along the way: a ring opening at each stretch as the fist goes by, and the air pressed in front of the fist while it
     * flies ({@code r} its radius).
     */
    public static void torn(FireMesh.Sink sink, double sx, double sy, double sz, double wx, double wy, double wz, double t, double reach, double r) {
        double out = GomuClock.out(reach);
        for (double at = 3.0; at < reach - 1.0; at += RING_EVERY) {
            // when the fist passed here
            double lo = 0.0;
            double hi = out;
            for (int k = 0; k < 12; k++) {
                double m = (lo + hi) * 0.5;
                if (GomuClock.fist(m, reach) < at) {
                    lo = m;
                } else {
                    hi = m;
                }
            }
            double age = t - hi;
            if (age < 0.0 || age > RING_LIFE) {
                continue;
            }
            double u = age / RING_LIFE;
            ring(sink, sx + wx * at, sy + wy * at, sz + wz * at, wx, wy, wz, r * (1.1 + 2.0 * (1.0 - (1.0 - u) * (1.0 - u))), r * (0.7 - 0.4 * u),
                -r * 0.4, WHITE, 0.6 * (1.0 - u));
        }
        if (t > 0.0 && t < out) {
            double at = GomuClock.fist(t, reach);
            double k = Math.min(1.0, t / out * 3.0);
            double fx = sx + wx * at;
            double fy = sy + wy * at;
            double fz = sz + wz * at;
            // the air pressed in front of the knuckles, opening backwards round the fist
            ring(sink, fx + wx * r * 0.95, fy + wy * r * 0.95, fz + wz * r * 0.95, -wx, -wy, -wz, r * 0.85, r * 1.1, r * 1.5, WHITE, 0.6 * k);
            FireMesh.basis(wx, wy, wz, B);
            double[] b = B.clone();
            for (int i = 0; i < 6; i++) {
                double a = i * Math.PI / 3.0 + 0.4;
                double d = r * 1.35;
                FireMesh.streak(sink, fx + (b[0] * Math.cos(a) + b[3] * Math.sin(a)) * d - wx * r, fy + (b[1] * Math.cos(a) + b[4] * Math.sin(a)) * d - wy * r,
                    fz + (b[2] * Math.cos(a) + b[5] * Math.sin(a)) * d - wz * r, wx, wy, wz, Math.min(at * 0.6, 3.2) * k, r * 0.07, 0xDDEBFF, 0.75 * k);
            }
        }
    }

    /** The air drawn into a fist wound up for {@code t} at ({@code x}, {@code y}, {@code z}): streaks running in, a ring closing on it. */
    public static void wound(FireMesh.Sink sink, double x, double y, double z, double wx, double wy, double wz, double t, double scale, int seed) {
        double c = GomuClock.charge(t);
        FireMesh.basis(wx, wy, wz, B);
        double[] b = B.clone();
        for (int k = 0; k < 7; k++) {
            double at = t * 0.16 + k * 0.143;
            int round = (int) Math.floor(at);
            double u = at - round;
            int own = seed + k * 977 + round * 131;
            double a = frac(own, 1) * Math.PI * 2.0;
            double r = (0.95 - 0.8 * u * u) * scale;
            double ahead = (0.55 - 0.45 * u) * scale;
            double ox = b[0] * Math.cos(a) + b[3] * Math.sin(a);
            double oy = b[1] * Math.cos(a) + b[4] * Math.sin(a);
            double oz = b[2] * Math.cos(a) + b[5] * Math.sin(a);
            FireMesh.streak(sink, x + ox * r + wx * ahead, y + oy * r + wy * ahead, z + oz * r + wz * ahead, -ox - wx * 0.5, -oy - wy * 0.5,
                -oz - wz * 0.5, 0.3 * scale, 0.014 * scale, 0xDDEBFF, 0.8 * Math.sin(Math.PI * u) * Math.min(1.0, t / 4.0));
        }
        double beat = (t * 0.11) % 1.0;
        ring(sink, x + wx * 0.12 * scale, y + wy * 0.12 * scale, z + wz * 0.12 * scale, wx, wy, wz, (0.75 - 0.5 * beat) * scale, 0.12 * scale,
            0.05 * scale, WHITE, 0.55 * Math.sin(Math.PI * beat) * (0.4 + 0.6 * c));
        if (t >= GomuClock.JET_FULL && t < GomuClock.JET_FULL + 7.0) {
            // wound up all the way: a ring snapping out
            double u = (t - GomuClock.JET_FULL) / 7.0;
            ring(sink, x, y, z, wx, wy, wz, (0.3 + 1.1 * u) * scale, 0.25 * scale * (1.0 - u), 0.1 * scale, CREAM, 0.9 * (1.0 - u));
        }
    }

    /** How long the rubber ripples where a bullet bounced off it. */
    public static final double BOUNCE_LIFE = 12.0;

    /** A bullet bounced off the rubber body at ({@code x}, {@code y}, {@code z}), back along the way: ripples, a pop and a star. */
    public static void bounce(FireMesh.Sink sink, double x, double y, double z, double wx, double wy, double wz, double age, int seed) {
        if (age < 0.0 || age > BOUNCE_LIFE) {
            return;
        }
        for (int k = 0; k < 3; k++) {
            double u = (age - k * 1.6) / (BOUNCE_LIFE - 3.2);
            if (u < 0.0 || u > 1.0) {
                continue;
            }
            // the skin pushed in and springing out: the ring's lift swings as it opens
            double lift = 0.22 * Math.cos(age * 1.1 - k) * (1.0 - u);
            ring(sink, x + wx * 0.05, y + wy * 0.05, z + wz * 0.05, wx, wy, wz, 0.08 + 0.55 * u, 0.12, lift, k == 0 ? CREAM : WHITE, 0.9 * (1.0 - u));
        }
        FireMesh.basis(wx, wy, wz, B);
        double[] b = B.clone();
        double s = age / BOUNCE_LIFE;
        for (int k = 0; k < 4; k++) {
            double a = (k + frac(seed, k)) * Math.PI * 0.5;
            double go = 0.15 + 0.5 * (1.0 - (1.0 - s) * (1.0 - s));
            puff(sink, x + (b[0] * Math.cos(a) + b[3] * Math.sin(a)) * go + wx * 0.2 * s, y + (b[1] * Math.cos(a) + b[4] * Math.sin(a)) * go + wy * 0.2 * s,
                z + (b[2] * Math.cos(a) + b[5] * Math.sin(a)) * go + wz * 0.2 * s, 0.1 * (1.0 - s * s), age, seed + k);
        }
        star(sink, x + wx * (0.15 + 0.07 * age), y + wy * (0.15 + 0.07 * age) + 0.09 * age - 0.009 * age * age, z + wz * (0.15 + 0.07 * age),
            0.1 * Math.min(1.0, age) * (1.0 - GomuClock.smooth((age - 7.0) / 5.0)), age * 0.4, age * 0.3, GOLD, YELLOW);
    }

    /** The user shooting along the arms: air torn round the body, behind it along its way. */
    public static void dash(FireMesh.Sink sink, double x, double y, double z, double wx, double wy, double wz, double t, double alpha, int seed) {
        FireMesh.basis(wx, wy, wz, B);
        double[] b = B.clone();
        for (int k = 0; k < 9; k++) {
            double at = t * 0.31 + k * 0.111;
            int round = (int) Math.floor(at);
            double u = at - round;
            int own = seed + k * 613 + round * 71;
            double a = frac(own, 1) * Math.PI * 2.0;
            double r = 0.7 + 0.5 * frac(own, 2);
            double along = 1.4 - 3.4 * u;
            double px = x + (b[0] * Math.cos(a) + b[3] * Math.sin(a)) * r + wx * along;
            double py = y + (b[1] * Math.cos(a) + b[4] * Math.sin(a)) * r + wy * along;
            double pz = z + (b[2] * Math.cos(a) + b[5] * Math.sin(a)) * r + wz * along;
            // right beside the eye (the user's own view) they stay thin
            double near = Math.min(1.0, Math.sqrt(px * px + py * py + pz * pz) / 2.5);
            FireMesh.streak(sink, px, py, pz, wx, wy, wz, 1.7, 0.03 * near * near, 0xDDEBFF, alpha * near * Math.sin(Math.PI * u));
        }
        for (int k = 0; k < 3; k++) {
            double u = (t * 0.2 + k / 3.0) % 1.0;
            ring(sink, x + wx * (1.1 - 3.0 * u), y + wy * (1.1 - 3.0 * u), z + wz * (1.1 - 3.0 * u), -wx, -wy, -wz, 0.5 + 0.9 * u, 0.35, 0.5, WHITE,
                0.5 * alpha * Math.sin(Math.PI * u));
        }
    }
}
