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
package com.hexhaki.piece.soru;

import com.hexhaki.piece.dragon.FireMesh;
import com.hexhaki.piece.dragon.UoFire;

/**
 * The small things in the air round the Soru Soru no Mi's moves: little souls with their tails, four-pointed glints, sparks thrown out, drawn in or
 * carried along a line, and the short arcs Zeus sheds. Each is a 3D piece of its own, placed by the clock and a seed, so every client sees the same
 * ones; how many there are follows the game's particle setting (dragon/FireMesh.quality). Pure; drawn by client/soru's effects and tools/preview.
 */
public final class SoulMotes {
    /** A soul's own colours: its heart, its rim. */
    public static final int SOUL = 0xFFF2FC;
    public static final int ROSE = 0xFF9BD6;
    /** Prometheus's sparks, hot and cooling. */
    public static final int GOLD = 0xFFD860;
    public static final int EMBER = 0xFF6A1E;
    /** Zeus's, bright and deep. */
    public static final int VOLT = 0xE6B8FF;
    public static final int DEEP = 0x8A2BFF;

    private SoulMotes() {
    }

    private static int many(double n) {
        return Math.max(2, (int) Math.round(n * Math.max(0.35, Math.min(1.0, FireMesh.quality))));
    }

    /** How much is left of a spark {@code length} blocks long at ({@code x}, {@code y}, {@code z}) off the eye: none that would cross the view. */
    private static double clear(double x, double y, double z, double length) {
        return Math.max(0.0, Math.min(1.0, (Math.sqrt(x * x + y * y + z * z) - 1.5 * length) / (3.0 * length + 0.05)));
    }

    private static double rand(int seed, int k) {
        return FireMesh.rand(seed, k);
    }

    /** A way out of a middle, evenly over the whole ball. */
    private static void way(int seed, int k, double[] out) {
        double h = rand(seed, k) * 2.0 - 1.0;
        double a = rand(seed + 1, k) * Math.PI * 2.0;
        double r = Math.sqrt(Math.max(0.0, 1.0 - h * h));
        out[0] = Math.cos(a) * r;
        out[1] = h;
        out[2] = Math.sin(a) * r;
    }

    /** A four-pointed glint {@code size} blocks from its heart to its long points, turned {@code turn} (radians) about the up of the world. */
    public static void glint(FireMesh.Sink sink, double x, double y, double z, double size, double turn, int rgb, double alpha) {
        if (alpha <= 0.02 || size <= 0.005) {
            return;
        }
        double c = Math.cos(turn);
        double s = Math.sin(turn);
        double w = size * 0.16;
        for (int side = -1; side <= 1; side += 2) {
            FireMesh.ray(sink, x, y, z, 0.0, side, 0.0, size, w, 0, 0.0, rgb, alpha);
            FireMesh.ray(sink, x, y, z, c * side, 0.0, s * side, size * 0.62, w, 0, 0.0, rgb, alpha);
            FireMesh.ray(sink, x, y, z, -s * side, 0.0, c * side, size * 0.62, w, 0, 0.0, rgb, alpha);
        }
        FireMesh.shell(sink, x, y, z, size * 0.13, 0xFFFFFF, alpha, 0.0);
    }

    /** A little soul: its round white heart and the tail it trails, flying ({@code vx}, {@code vy}, {@code vz}). */
    public static void soul(FireMesh.Sink sink, double x, double y, double z, double vx, double vy, double vz, double size, double alpha, double age,
                            int seed) {
        if (alpha <= 0.02 || size <= 0.01) {
            return;
        }
        double l = Math.max(1.0E-6, Math.sqrt(vx * vx + vy * vy + vz * vz));
        FireMesh.palette(SoruArt.SOUL);
        for (int i = 1; i >= 0; i--) {
            double back = size * 1.1 * i;
            double sway = size * 0.35 * i * Math.sin(age * 0.5 + seed + i);
            FireMesh.puff(sink, x - vx / l * back + sway, y - vy / l * back, z - vz / l * back - sway, size * (1.0 - 0.3 * i), vx, vy, vz, 0.5 + 0.3 * i, 0.06,
                0.96 - 0.16 * i, 0.2, false, alpha * (0.95 - 0.25 * i), age, seed + i);
        }
        FireMesh.palette(FireMesh.BAND);
        UoFire.glow(sink, x, y, z, size * 2.6, ROSE, 0.3 * alpha);
    }

    /** Souls and glints rising round ({@code x}, {@code y}, {@code z}) within {@code radius}, up to {@code tall} over it, circling as they go. */
    public static void rising(FireMesh.Sink sink, double x, double y, double z, double radius, double tall, double n, double age, double strength, int seed) {
        int souls = many(n);
        for (int k = 0; k < souls; k++) {
            double life = 22.0 + 14.0 * rand(seed + 2, k);
            double clock = age + life * rand(seed + 3, k);
            double t = clock / life % 1.0;
            int s = seed * 31 + k * 7 + (int) Math.floor(clock / life) * 101;
            double a = rand(s, 0) * Math.PI * 2.0 + clock * 0.09;
            double r = radius * (0.35 + 0.65 * rand(s, 1)) * (1.0 - 0.35 * t);
            double fade = Math.sin(Math.PI * t) * strength;
            double px = x + Math.cos(a) * r;
            double py = y + tall * t;
            double pz = z + Math.sin(a) * r;
            if (k % 3 == 0) {
                soul(sink, px, py, pz, -Math.sin(a) * 0.5, 1.0, Math.cos(a) * 0.5, 0.09 + 0.05 * rand(s, 2), fade, age, s);
            } else {
                glint(sink, px, py, pz, (0.1 + 0.12 * rand(s, 2)) * (0.6 + 0.4 * Math.sin(clock * 0.9)), clock * 0.2, k % 3 == 1 ? ROSE : SOUL, fade);
            }
        }
    }

    /** Embers torn up off everything round ({@code x}, {@code y}, {@code z}) within {@code radius}, {@code tall} blocks up, drawn in as they rise. */
    public static void updraft(FireMesh.Sink sink, double x, double y, double z, double radius, double tall, double n, double age, double strength, int seed) {
        int embers = many(n);
        for (int k = 0; k < embers; k++) {
            double life = 16.0 + 12.0 * rand(seed + 14, k);
            double clock = age + life * rand(seed + 15, k);
            double t = clock / life % 1.0;
            int s = seed * 41 + k * 13 + (int) Math.floor(clock / life) * 103;
            double a = rand(s, 0) * Math.PI * 2.0 + 1.6 * t;
            double r = radius * Math.sqrt(rand(s, 1)) * (1.0 - 0.75 * t * t);
            double px = x + Math.cos(a) * r;
            double py = y + tall * t * (0.5 + 0.5 * t);
            double pz = z + Math.sin(a) * r;
            double length = 0.2 + 0.5 * t;
            double fade = Math.min(1.0, Math.sin(Math.PI * t) * 1.6) * strength * clear(px, py, pz, length);
            if (k % 4 == 0) {
                glint(sink, px, py, pz, 0.2, clock * 0.3, GOLD, fade);
            } else {
                FireMesh.streak(sink, px, py, pz, -Math.cos(a) * 0.3 * t, 1.0, -Math.sin(a) * 0.3 * t, length, 0.035, k % 2 == 0 ? GOLD : EMBER, fade);
            }
        }
    }

    /** What a blow throws out: sparks flying off on their own ways and falling, glints hanging where they die, a ring or two of shock. {@code age} of {@code life} ticks. */
    public static void burst(FireMesh.Sink sink, double x, double y, double z, double size, double age, double life, int hot, int cool, double n, int seed) {
        if (age < 0.0 || age > life) {
            return;
        }
        double t = age / life;
        double go = 1.0 - Math.pow(1.0 - t, 2.6);
        double[] w = new double[3];
        int sparks = many(n);
        for (int k = 0; k < sparks; k++) {
            way(seed + 5, k, w);
            double far = size * (0.7 + 1.1 * rand(seed + 7, k));
            double px = x + w[0] * far * go;
            double py = y + w[1] * far * go - size * 0.5 * t * t;
            double pz = z + w[2] * far * go;
            double fade = Math.min(1.0, (1.0 - t) * 1.8);
            if (k % 4 == 0) {
                glint(sink, px, py, pz, size * (0.10 + 0.08 * rand(seed + 8, k)) * (0.55 + 0.45 * Math.sin(age * 1.3 + k)), age * 0.2 + k, hot, fade);
            } else {
                double rush = Math.pow(1.0 - t, 1.6);
                FireMesh.streak(sink, px, py, pz, w[0] * rush, w[1] * rush - 0.5 * t, w[2] * rush, size * (0.10 + 0.34 * rush), 0.02 + 0.018 * size, k % 2 == 0 ? hot : cool, fade);
            }
        }
        double open = Math.min(1.0, age / (life * 0.45));
        if (open < 1.0) {
            way(seed + 9, 1, w);
            double a = (1.0 - open) * 0.6;
            FireMesh.ring(sink, x, y, z, w[0] * 0.4, 1.0, w[2] * 0.4, size * (0.3 + 1.2 * open), size * 0.16, 0.0, hot, a);
            FireMesh.ring(sink, x, y, z, 1.0, w[1] * 0.6, w[2], size * (0.2 + 0.9 * open), size * 0.12, 0.0, 0xFFFFFF, a * 0.8);
        }
    }

    /** Power drawn in to ({@code x}, {@code y}, {@code z}) from {@code reach} blocks round: sparks and glints spiralling home, faster the nearer. */
    public static void drawn(FireMesh.Sink sink, double x, double y, double z, double reach, double age, double strength, int one, int two, double n, int seed) {
        double[] w = new double[3];
        int sparks = many(n);
        for (int k = 0; k < sparks; k++) {
            double life = 13.0 + 7.0 * rand(seed + 4, k);
            double clock = age + life * rand(seed + 5, k);
            double t = clock / life % 1.0;
            int s = seed * 29 + k * 5 + (int) Math.floor(clock / life) * 89;
            way(s, 0, w);
            double r = reach * (1.0 - t * t);
            double a = t * t * 3.4;
            double ox = w[0] * Math.cos(a) - w[2] * Math.sin(a);
            double oz = w[0] * Math.sin(a) + w[2] * Math.cos(a);
            double fade = Math.min(1.0, t * 3.0) * strength;
            int rgb = k % 2 == 0 ? one : two;
            double length = Math.min(1.5, reach * (0.10 + 0.22 * t));
            fade *= clear(x + ox * r, y + w[1] * r, z + oz * r, length);
            if (k % 4 == 3) {
                glint(sink, x + ox * r, y + w[1] * r, z + oz * r, Math.min(0.55, 0.07 * reach * (1.1 - t)), clock * 0.3, rgb, fade);
            } else {
                FireMesh.streak(sink, x + ox * r, y + w[1] * r, z + oz * r, -ox - oz * 0.8 * (1.0 - t), -w[1], -oz + ox * 0.8 * (1.0 - t), length, Math.min(0.07, 0.014 + 0.012 * reach), rgb, fade);
            }
        }
    }

    /** Sparks carried along the line from a to b, winding round it {@code width} off, {@code pace} of its length a tick. */
    public static void along(FireMesh.Sink sink, double ax, double ay, double az, double bx, double by, double bz, double width, double pace, int one, int two,
                             double n, double age, double strength, int seed) {
        double dx = bx - ax;
        double dy = by - ay;
        double dz = bz - az;
        double l = Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (l < 0.05) {
            return;
        }
        double[] b = new double[6];
        FireMesh.basis(dx / l, dy / l, dz / l, b);
        int sparks = many(n);
        for (int k = 0; k < sparks; k++) {
            double u = (age * pace * (0.7 + 0.6 * rand(seed + 6, k)) + rand(seed + 7, k)) % 1.0;
            double a = rand(seed + 8, k) * Math.PI * 2.0 + u * 9.0 + age * 0.12;
            double r = width * (0.7 + 0.8 * rand(seed + 9, k)) * (0.35 + 0.65 * Math.sin(Math.PI * Math.min(1.0, u * 1.1)));
            double ox = b[0] * Math.cos(a) + b[3] * Math.sin(a);
            double oy = b[1] * Math.cos(a) + b[4] * Math.sin(a);
            double oz = b[2] * Math.cos(a) + b[5] * Math.sin(a);
            double fade = Math.sin(Math.PI * u) * strength;
            double px = ax + dx * u + ox * r;
            double py = ay + dy * u + oy * r;
            double pz = az + dz * u + oz * r;
            int rgb = k % 5 == 4 ? 0xFFFFFF : k % 2 == 0 ? one : two;
            double length = Math.min(1.5, width * (0.5 + 0.8 * rand(seed + 11, k)));
            fade *= clear(px, py, pz, length);
            if (k % 3 == 2) {
                glint(sink, px, py, pz, Math.min(0.6, width * (0.22 + 0.22 * rand(seed + 10, k))), age * 0.25 + k, rgb, fade);
            } else {
                FireMesh.streak(sink, px, py, pz, dx / l + ox * 0.15, dy / l + oy * 0.15, dz / l + oz * 0.15, length, Math.min(0.08, 0.02 + 0.03 * width), rgb, fade);
            }
        }
    }

    /** What Prometheus's beam carries: sparks all along it from his mouth at (x, y, z) as far as it has run, and thrown out of where it strikes. */
    public static void beam(FireMesh.Sink sink, double x, double y, double z, double dx, double dy, double dz, double reach, double age, double life, int seed) {
        double on = Math.min(1.0, age / 4.0) * Math.min(1.0, (life - age) / 6.0);
        double front = Math.min(reach, age * UoFire.BEAM_SPEED);
        if (on <= 0.01 || front < 1.0) {
            return;
        }
        along(sink, x, y, z, x + dx * front, y + dy * front, z + dz * front, 1.5, 0.06, GOLD, EMBER, 20 + front, age, on, seed);
        if (front >= reach) {
            burst(sink, x + dx * reach, y + dy * reach, z + dz * reach, 2.2, age % 8.0, 8.0, GOLD, EMBER, 26, seed + (int) (age / 8.0) * 7);
        }
    }

    /**
     * Napoleon's blade snapped out of his crown {@code t} ticks ago, from its foot (fx, fy) to its point (tx, ty) in his blade form's own units: a shock ring and sparks
     * off his crown, and a gleam running up the steel that flashes at its very point.
     */
    public static void snap(FireMesh.Sink sink, double fx, double fy, double tx, double ty, double t, int seed) {
        if (t < 0.0 || t > 14.0) {
            return;
        }
        burst(sink, fx, fy + 2.0, 0.0, 11.0, t, 9.0, 0xFFFFFF, GOLD, 30, seed);
        burst(sink, fx, fy + 2.0, 0.0, 7.0, t, 7.0, SOUL, ROSE, 14, seed + 1);
        double run = Math.min(1.0, t / 5.0);
        double out = Math.max(0.0, 1.0 - (t - 5.0) / 7.0);
        // the way the steel itself goes, bulging to its edge's side half way up
        double bx = -12.0 * 2.0 - (fx + tx) / 2.0;
        double by = 26.0 * 2.0 - (fy + ty) / 2.0;
        double back = 1.0 - run;
        glint(sink, fx * back * back + 2.0 * bx * back * run + tx * run * run, fy * back * back + 2.0 * by * back * run + ty * run * run, 0.0, t < 5.0 ? 5.0 : 11.0 * out, t * 0.25, t < 5.0 ? 0xFFFFFF : SOUL, t < 5.0 ? 0.9 : out);
    }

    /** Short deep-purple arcs leaping over a ball {@code radius} round ({@code x}, {@code y}, {@code z}), each alive a few ticks and somewhere else again. */
    public static void arcs(FireMesh.Sink sink, double x, double y, double z, double radius, double n, double age, double strength, int seed) {
        double[] w = new double[3];
        int arcs = many(n);
        for (int k = 0; k < arcs; k++) {
            double life = 4.0 + 3.0 * rand(seed + 12, k);
            double clock = age + life * rand(seed + 13, k);
            double t = clock / life % 1.0;
            int s = seed * 37 + k * 11 + (int) Math.floor(clock / life) * 97;
            way(s, 0, w);
            double a = Math.atan2(w[2], w[0]);
            double h = Math.asin(w[1]);
            double da = (rand(s, 3) - 0.5) * 0.9;
            double dh = (rand(s, 4) - 0.5) * 0.9;
            double fade = (1.0 - t) * strength;
            double px = 0.0;
            double py = 0.0;
            double pz = 0.0;
            for (int i = 0; i <= 4; i++) {
                double aa = a + da * i + (rand(s, 10 + i) - 0.5) * 0.35;
                double hh = h + dh * i + (rand(s, 20 + i) - 0.5) * 0.35;
                double r = radius * (1.0 + 0.18 * rand(s, 30 + i));
                double qx = x + Math.cos(aa) * Math.cos(hh) * r;
                double qy = y + Math.sin(hh) * r;
                double qz = z + Math.sin(aa) * Math.cos(hh) * r;
                if (i > 0) {
                    double w0 = 0.018 + 0.016 * radius;
                    FireMesh.tube(sink, px, py, pz, qx, qy, qz, w0, w0 * (i == 4 ? 0.2 : 1.0), 0xFFFFFF, VOLT, DEEP, 0.4, fade, 0.0, age, s);
                }
                px = qx;
                py = qy;
                pz = qz;
            }
        }
    }
}
