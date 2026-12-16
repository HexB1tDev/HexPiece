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
package com.hexhaki.piece.ushi;

import com.hexhaki.piece.dragon.FireMesh;

/**
 * The Ushi Ushi no Mi's effects as 3D geometry (dragon/FireMesh's cel-banded puffs, rings and streaks, as the Light, Gura and Magma
 * fruits draw theirs): the dust puffed out at the feet as the form changes, the white ring of shock where a blow lands, Soru's two short
 * puffs where the dash began, Bigan's pressure rings at the muzzle, the amber trail behind the muzzle as the neck sweeps, the axe kick's
 * low ring of the ground's own dust and chunks. The blades of air are the Six Powers' own (sixpowers/SixArt.blade). Every point is
 * relative to the camera; ages in ticks. Pure, so the tests count what each draws. Nothing is laid along the ground as a trail: the dust
 * stays where the feet or the heel were.
 */
public final class UshiArt {
    private UshiArt() {
    }

    /** Dust kicked up off the ground: sandy browns, darkest first (FireMesh's band order). */
    public static final int[] DUST = {0x4A3A2A, 0x5E4A36, 0x735C44, 0x8A7054, 0xA08666, 0xB59C7C, 0xC9B396, 0xDCCAB0};
    public static final int WHITE = 0xFFFFFF;
    public static final int SHOCK = 0xEAF4FF;
    /** The sweep's trail: amber, bright at the muzzle. */
    public static final int AMBER = 0xFFB238;
    public static final int AMBER_HOT = 0xFFE7A0;

    public static final double PUFF_LIFE = 22.0;
    public static final double RING_LIFE = 8.0;
    public static final double DASH_LIFE = 16.0;
    public static final double PRESSURE_LIFE = 10.0;
    public static final double SLAM_LIFE = 30.0;

    static double clamp(double v) {
        return v < 0.0 ? 0.0 : v > 1.0 ? 1.0 : v;
    }

    static double ease(double u) {
        double t = clamp(u);
        return 1.0 - (1.0 - t) * (1.0 - t);
    }

    /** Eight bands of dust in one ground's colour, its shadow to its light (the axe kick's dust carries the colour of what it struck). */
    public static int[] tint(int ground) {
        int rgb = FireMesh.mix(ground, DUST[3], 0.55); // dust, not paint: the ground's colour carried in earth
        int[] out = new int[8];
        for (int i = 0; i < 8; i++) {
            double t = i / 7.0;
            out[i] = t < 0.5 ? FireMesh.mix(FireMesh.mix(rgb, 0x000000, 0.55), rgb, t * 2.0) : FireMesh.mix(rgb, 0xF2EEE6, (t - 0.5) * 1.2);
        }
        return out;
    }

    /** A ring of dust puffs at ({@code x}, {@code y}, {@code z}) on the ground, {@code radius} out, rising and spreading, settling away. */
    static void dustRing(FireMesh.Sink sink, double x, double y, double z, double radius, double age, double life, int count, double size,
                         int seed) {
        if (age < 0.0 || age > life) {
            return;
        }
        int n = (int) Math.max(3, count * FireMesh.quality);
        double u = age / life;
        for (int i = 0; i < n; i++) {
            int s = seed * 17 + i;
            double a = Math.PI * 2.0 * (i + FireMesh.rand(s, 1)) / n;
            double r = radius * (0.55 + 0.35 * FireMesh.rand(s, 2)) * (0.6 + 0.6 * ease(age / 6.0));
            double sz = size * (0.7 + 0.5 * FireMesh.rand(s, 3)) * (0.45 + 0.75 * ease(age / 7.0));
            double rise = sz * 0.45 + u * size * 0.8;
            FireMesh.puff(sink, x + Math.cos(a) * r, y + rise, z + Math.sin(a) * r, sz, Math.cos(a), 0.35, Math.sin(a), 0.3, 0.12,
                0.7 + 0.2 * FireMesh.rand(s, 4), 0.1, false, 0.6 * (1.0 - u * u), age, s);
        }
    }

    /**
     * Z: the short puff of dust at the feet as the form changes ({@code radius}: the body's size), a faint ring of shock low over the
     * ground as the body grows or shrinks.
     */
    public static void puff(FireMesh.Sink sink, double x, double y, double z, double radius, double age, int seed) {
        if (age < 0.0 || age > PUFF_LIFE) {
            return;
        }
        FireMesh.palette(DUST);
        dustRing(sink, x, y, z, radius, age, PUFF_LIFE, 6, 0.6 + 0.28 * radius, seed);
        FireMesh.palette(FireMesh.BAND);
        if (age < 7.0) {
            double u = age / 7.0;
            FireMesh.ring(sink, x, y + 0.06, z, 0, 1, 0, radius * (0.6 + 1.2 * ease(u)), 0.35, 0.2, SHOCK, 0.45 * (1.0 - u));
        }
    }

    /**
     * Where a blow lands: a small white ring of shock square to the blow ({@code dx}, {@code dy}, {@code dz}), a second behind it, and a
     * few white sparks thrown on; {@code size} its width (a heavy blow's larger).
     */
    public static void ring(FireMesh.Sink sink, double x, double y, double z, double dx, double dy, double dz, double size, double age, int seed) {
        if (age < 0.0 || age > RING_LIFE) {
            return;
        }
        double u = age / RING_LIFE;
        double fade = 1.0 - u * u;
        double r = size * (0.35 + 0.9 * ease(u * 1.4));
        FireMesh.ring(sink, x + dx * 0.1 * age, y + dy * 0.1 * age, z + dz * 0.1 * age, dx, dy, dz, r, 0.16 * size + 0.05, 0.12 * size, WHITE,
            0.9 * fade);
        FireMesh.ring(sink, x + dx * 0.25 * age, y + dy * 0.25 * age, z + dz * 0.25 * age, dx, dy, dz, r * 0.6, 0.1 * size + 0.04, 0.2 * size,
            SHOCK, 0.6 * fade);
        if (age < 4.0) {
            double[] b = new double[6];
            FireMesh.basis(dx, dy, dz, b);
            int n = 5;
            for (int i = 0; i < n; i++) {
                double a = Math.PI * 2.0 * (i + FireMesh.rand(seed, i)) / n;
                double ox = b[0] * Math.cos(a) + b[3] * Math.sin(a);
                double oy = b[1] * Math.cos(a) + b[4] * Math.sin(a);
                double oz = b[2] * Math.cos(a) + b[5] * Math.sin(a);
                double vx = dx * 0.7 + ox;
                double vy = dy * 0.7 + oy;
                double vz = dz * 0.7 + oz;
                double out = size * (0.3 + 0.6 * age / 4.0);
                FireMesh.streak(sink, x + vx * out, y + vy * out, z + vz * out, vx, vy, vz, 0.35 * size, 0.04, SHOCK, 0.9 * (1.0 - age / 4.0));
            }
        }
    }

    /** Soru: two short puffs of dust where the feet kicked off (one a foot), blown back against the dash ({@code dx}, {@code dz}). */
    public static void dash(FireMesh.Sink sink, double x, double y, double z, double dx, double dz, double age, int seed) {
        if (age < 0.0 || age > DASH_LIFE) {
            return;
        }
        double u = age / DASH_LIFE;
        double sx = -dz;
        double sz = dx;
        FireMesh.palette(DUST);
        for (int foot = -1; foot <= 1; foot += 2) {
            double fx = x + sx * 0.22 * foot;
            double fz = z + sz * 0.22 * foot;
            for (int i = 0; i < 2; i++) {
                int s = seed * 31 + i + (foot + 1) * 7;
                double back = (0.15 + 0.45 * i) * ease(age / 6.0);
                double size = (0.34 + 0.12 * i) * (0.5 + 0.7 * ease(age / 5.0));
                FireMesh.puff(sink, fx - dx * back, y + size * 0.5 + 0.06 * age * (0.5 + 0.2 * i), fz - dz * back, size, -dx, 0.3, -dz, 0.5, 0.1,
                    0.72 + 0.1 * FireMesh.rand(s, 2), 0.1, false, 0.65 * (1.0 - u * u), age, s);
            }
        }
        FireMesh.palette(FireMesh.BAND);
        if (age < 5.0) {
            FireMesh.ring(sink, x, y + 0.05, z, 0, 1, 0, 0.4 + 0.5 * age / 5.0, 0.18, 0.08, SHOCK, 0.4 * (1.0 - age / 5.0));
        }
    }

    /**
     * Bigan: the white pressure ring at the muzzle ({@code x}, {@code y}, {@code z}) as the nose is fired along ({@code dx}, {@code dy},
     * {@code dz}): three rings square to the shot, each further along it and wider, a cone of air streaks thrown ahead.
     */
    public static void pressure(FireMesh.Sink sink, double x, double y, double z, double dx, double dy, double dz, double age, int seed) {
        if (age < 0.0 || age > PRESSURE_LIFE) {
            return;
        }
        double u = age / PRESSURE_LIFE;
        double fade = 1.0 - u * u;
        for (int k = 0; k < 3; k++) {
            double along = (0.2 + 0.9 * k) * (0.4 + 0.6 * ease(u * 2.0));
            double r = (0.45 + 0.4 * k) * (0.5 + 0.8 * ease(u * 1.6));
            FireMesh.ring(sink, x + dx * along, y + dy * along, z + dz * along, dx, dy, dz, r, 0.14 + 0.05 * k, -0.15 - 0.1 * k,
                k == 0 ? WHITE : SHOCK, (0.85 - 0.2 * k) * fade);
        }
        if (age < 5.0) {
            double[] b = new double[6];
            FireMesh.basis(dx, dy, dz, b);
            for (int i = 0; i < 6; i++) {
                double a = Math.PI * 2.0 * (i + FireMesh.rand(seed, i)) / 6.0;
                double ox = (b[0] * Math.cos(a) + b[3] * Math.sin(a)) * 0.35;
                double oy = (b[1] * Math.cos(a) + b[4] * Math.sin(a)) * 0.35;
                double oz = (b[2] * Math.cos(a) + b[5] * Math.sin(a)) * 0.35;
                double out = 0.6 + 1.6 * age / 5.0;
                FireMesh.streak(sink, x + (dx + ox) * out, y + (dy + oy) * out, z + (dz + oz) * out, dx + ox, dy + oy, dz + oz, 0.9, 0.05, SHOCK,
                    0.8 * (1.0 - age / 5.0));
            }
        }
    }

    /**
     * The neck sweep's short amber trail behind the muzzle: a ribbon through the muzzle's last places ({@code points}: x, y, z each,
     * newest first, {@code n} of them), {@code width} wide at the muzzle and nothing at its tail, hot at its head and clear at its end,
     * turned to face the eye (the points are camera-relative, so the way to the eye is the point itself).
     */
    public static void trail(FireMesh.Sink sink, double[] points, int n, double width, double alpha) {
        if (n < 2 || alpha < 0.004) {
            return;
        }
        double[] q = new double[12];
        int[] c = new int[4];
        for (int i = 0; i + 1 < n; i++) {
            double t0 = i / (double) (n - 1);
            double t1 = (i + 1) / (double) (n - 1);
            double ax = points[i * 3];
            double ay = points[i * 3 + 1];
            double az = points[i * 3 + 2];
            double bx = points[i * 3 + 3];
            double by = points[i * 3 + 4];
            double bz = points[i * 3 + 5];
            // across the trail: its way crossed with the way to the eye
            double tx = bx - ax;
            double ty = by - ay;
            double tz = bz - az;
            double mx = (ax + bx) * 0.5;
            double my = (ay + by) * 0.5;
            double mz = (az + bz) * 0.5;
            double cx = ty * mz - tz * my;
            double cy = tz * mx - tx * mz;
            double cz = tx * my - ty * mx;
            double cl = Math.sqrt(cx * cx + cy * cy + cz * cz);
            if (cl < 1.0E-6) {
                continue;
            }
            cx /= cl;
            cy /= cl;
            cz /= cl;
            double w0 = width * (1.0 - t0) * 0.5;
            double w1 = width * (1.0 - t1) * 0.5;
            q[0] = ax - cx * w0;
            q[1] = ay - cy * w0;
            q[2] = az - cz * w0;
            q[3] = ax + cx * w0;
            q[4] = ay + cy * w0;
            q[5] = az + cz * w0;
            q[6] = bx + cx * w1;
            q[7] = by + cy * w1;
            q[8] = bz + cz * w1;
            q[9] = bx - cx * w1;
            q[10] = by - cy * w1;
            q[11] = bz - cz * w1;
            int c0 = FireMesh.argb(alpha * (1.0 - t0), FireMesh.mix(AMBER_HOT, AMBER, t0 * 1.5));
            int c1 = FireMesh.argb(alpha * (1.0 - t1), FireMesh.mix(AMBER_HOT, AMBER, t1 * 1.5));
            c[0] = FireMesh.argb(alpha * (1.0 - t0) * 0.35, AMBER);
            c[1] = c0;
            c[2] = c1;
            c[3] = FireMesh.argb(alpha * (1.0 - t1) * 0.35, AMBER);
            sink.quad(q, c);
        }
    }

    /**
     * The axe kick's landing at ({@code x}, {@code y}, {@code z}), {@code radius} wide, on ground of colour {@code rgb}: a low ring of the
     * ground's dust rolling out, chunks of it thrown up and falling, a white ring of shock over the ground and a second one lifting.
     */
    public static void slam(FireMesh.Sink sink, double x, double y, double z, double radius, int rgb, double age, int seed) {
        if (age < 0.0 || age > SLAM_LIFE) {
            return;
        }
        FireMesh.palette(tint(rgb));
        dustRing(sink, x, y, z, radius * 1.05, age, SLAM_LIFE, 8, 0.5 + 0.1 * radius, seed);
        FireMesh.palette(FireMesh.BAND);
        if (age < 9.0) {
            double u = age / 9.0;
            FireMesh.ring(sink, x, y + 0.08, z, 0, 1, 0, radius * (0.3 + 1.0 * ease(u)), 0.5, 0.25, WHITE, 0.75 * (1.0 - u));
            FireMesh.ring(sink, x, y + 0.4 + 0.6 * u, z, 0, 1, 0, radius * (0.2 + 0.7 * ease(u)), 0.25, 0.3, SHOCK, 0.5 * (1.0 - u));
        }
        int chunks = (int) Math.max(4, 10 * FireMesh.quality);
        for (int i = 0; i < chunks; i++) {
            int s = seed * 13 + i;
            double a = Math.PI * 2.0 * (i + FireMesh.rand(s, 1)) / chunks;
            double out = 0.08 + 0.1 * FireMesh.rand(s, 2);
            double up = 0.3 + 0.25 * FireMesh.rand(s, 3);
            double t = age;
            double h = up * t - 0.04 * t * t;
            double land = up / 0.04;
            if (t > land) {
                t = land;
                h = 0.0;
            }
            double r = radius * 0.3 + out * t;
            double size = 0.16 + 0.16 * FireMesh.rand(s, 4);
            FireMesh.shard(sink, x + Math.cos(a) * r, y + Math.max(0.0, h) + size * 0.4, z + Math.sin(a) * r, size, age * 0.35, s,
                FireMesh.mix(rgb, 0x000000, 0.2), clamp((SLAM_LIFE - age) / 8.0));
        }
    }
}
