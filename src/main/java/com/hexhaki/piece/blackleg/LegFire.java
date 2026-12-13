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
package com.hexhaki.piece.blackleg;

import com.hexhaki.piece.dragon.FireMesh;

/**
 * Black Leg's Diable Jambe: the leg set alight, drawn in 3D as the fruits' fire is (dragon/FireMesh's banded puffs, flat sharp bands
 * of colour, never a smear). The shin and foot glow red-hot inside a skin of heat; tongues of fire lick up off them, each catching low,
 * rising and thinning as its cycle runs, and stream back from the foot while the leg is swung; embers rise off it. With Armament Haki on
 * the fire burns blue (Ifrit Jambe). Pure: client/blackleg/LegFx places it on the leg the game draws, every client.
 */
public final class LegFire {
    private LegFire() {
    }

    /** Ticks a tongue of fire takes to lick up off the leg and die. */
    public static final double CYCLE = 7.0;
    /** Tongues along the shin and round the foot. */
    public static final int TONGUES = 10;
    /** Ticks the fire takes to catch when lit, and to die when put out. */
    public static final double CATCH = 6.0;
    /** Ifrit Jambe's blue: deep navy through blue and cyan to white, cut into bands as the red fire is. */
    public static final int[] IFRIT = {0x0A1046, 0x14237E, 0x1F3FB8, 0x2C6FE6, 0x45A8FF, 0x86D4FF, 0xC6EEFF, 0xF6FDFF};

    static double frac(double v) {
        return v - Math.floor(v);
    }

    static double smooth(double v) {
        double u = v < 0.0 ? 0.0 : v > 1.0 ? 1.0 : v;
        return u * u * (3.0 - 2.0 * u);
    }

    static double rnd(int seed, int k) {
        int h = seed * 0x9E3779B1 + k * 0x85EBCA77;
        h ^= h >>> 15;
        h *= 0x2C1B3C6D;
        h ^= h >>> 12;
        return (h & 0xFFFFFF) / (double) 0x1000000;
    }

    /** How far alight the leg is {@code since} ticks after it was lit (or, {@code out}, after it was put out): 0 to 1. */
    public static double power(double since, boolean out) {
        double u = smooth(since / CATCH);
        return out ? 1.0 - u : u;
    }

    /**
     * The leg from the knee (kx, ky, kz) to the foot (fx, fy, fz), eye-relative, burning at {@code power} (0 to 1), the foot moving at
     * (vx, vy, vz) blocks a tick (the flames stream back from it), {@code time} ticks running, blue with {@code ifrit}.
     */
    public static void leg(FireMesh.Sink sink, double kx, double ky, double kz, double fx, double fy, double fz, double vx, double vy,
                           double vz, double power, double time, boolean ifrit, int seed) {
        if (power < 0.02) {
            return;
        }
        double speed = Math.sqrt(vx * vx + vy * vy + vz * vz);
        double drag = Math.min(1.0, speed / 0.8);
        // the leg red-hot (white-blue for Ifrit Jambe): a glowing skin of heat round the shin, thickest at the foot
        int hot = ifrit ? 0x3C8CFF : 0xFF4A12;
        int hotter = ifrit ? 0x9EDCFF : 0xFFA12A;
        int core = ifrit ? 0xF0FAFF : 0xFFF2B8;
        FireMesh.tube(sink, kx, ky, kz, fx, fy, fz, 0.19, 0.23, hot, hotter, core, 0.5, 0.5 * power, 0.14, time, seed);
        if (ifrit) {
            FireMesh.palette(IFRIT);
        }
        try {
            for (int k = 0; k < TONGUES; k++) {
                double along = 0.05 + 1.0 * (k + 0.5) / TONGUES; // from the knee to just past the foot
                double phase = frac(time / CYCLE + rnd(seed, k));
                double turn = rnd(seed, k + 40) * Math.PI * 2.0;
                double off = 0.14 + 0.05 * rnd(seed, k + 80); // just outside the leg's skin
                double px = kx + (fx - kx) * along + Math.cos(turn) * off;
                double py = ky + (fy - ky) * along;
                double pz = kz + (fz - kz) * along + Math.sin(turn) * off;
                // up off the leg, and back along the swing
                double rise = phase * (0.45 + 0.3 * rnd(seed, k + 120)) * (1.0 - 0.6 * drag);
                double trail = phase * along * 1.6 * drag;
                px -= vx / Math.max(1.0E-6, speed) * trail;
                py += rise - (speed > 1.0E-6 ? vy / speed * trail : 0.0);
                pz -= vz / Math.max(1.0E-6, speed) * trail;
                double radius = (0.14 + 0.1 * rnd(seed, k + 160)) * (0.6 + 0.6 * along) * (1.0 - 0.5 * phase) * (0.6 + 0.4 * power);
                double heat = 0.8 - 0.42 * phase;
                double alpha = power * smooth(phase / 0.15) * (1.0 - smooth((phase - 0.55) / 0.45));
                double ux = drag > 0.3 ? -vx : 0.0;
                double uy = drag > 0.3 ? -vy : 1.0;
                double uz = drag > 0.3 ? -vz : 0.0;
                FireMesh.puff(sink, px, py, pz, radius, ux, uy, uz, 0.9 + 0.6 * drag, 0.8, heat, 0.35, true, alpha, time, seed + k * 13);
            }
            // the foot wrapped in one flame of its own
            FireMesh.puff(sink, fx, fy, fz, 0.17 + 0.03 * Math.sin(time * 0.9 + seed), drag > 0.3 ? -vx : 0.0, drag > 0.3 ? -vy : 1.0,
                drag > 0.3 ? -vz : 0.0, 0.8 + 0.8 * drag, 0.9, 0.72, 0.35, true, 0.9 * power, time, seed + 99);
        } finally {
            FireMesh.palette(FireMesh.BAND);
        }
        // embers rising off the shin
        int spark = ifrit ? 0x9EDCFF : 0xFFB43A;
        for (int e = 0; e < 4; e++) {
            double phase = frac(time / (CYCLE * 1.6) + rnd(seed, e + 200));
            double along = 0.3 + 0.7 * rnd(seed, e + 220);
            double turn = rnd(seed, e + 240) * Math.PI * 2.0;
            double x = kx + (fx - kx) * along + Math.cos(turn) * (0.12 + 0.25 * phase);
            double y = ky + (fy - ky) * along + phase * 0.9;
            double z = kz + (fz - kz) * along + Math.sin(turn) * (0.12 + 0.25 * phase);
            FireMesh.streak(sink, x, y, z, Math.cos(turn) * 0.2, 1.0, Math.sin(turn) * 0.2, 0.12, 0.018, spark,
                power * (1.0 - phase) * 0.9);
        }
    }
    /** Ticks a burning blow's burst of fire lasts. */
    public static final double SCORCH_LIFE = 10.0;

    static final double[] B = new double[6];

    /**
     * A blow of the burning leg landing at (x, y, z), eye-relative, kicked along (ax, ay, az) (unit), {@code age} ticks ago: a white-hot
     * flash, flames burst out round the blow and flung on along the kick, a ring of shock, sparks thrown through. Blue with
     * {@code ifrit}.
     */
    public static void scorch(FireMesh.Sink sink, double x, double y, double z, double ax, double ay, double az, double age, boolean ifrit,
                              int seed) {
        double u = age / SCORCH_LIFE;
        if (u < 0.0 || u >= 1.0) {
            return;
        }
        double fade = 1.0 - smooth((u - 0.35) / 0.65);
        FireMesh.basis(ax, ay, az, B);
        if (ifrit) {
            FireMesh.palette(IFRIT);
        }
        try {
            // the flash where the blow lands, swelling and cooling
            double core = (0.16 + 0.24 * smooth(u / 0.2)) * (1.0 - 0.5 * u);
            FireMesh.puff(sink, x, y, z, core, ax, ay + 0.4, az, 1.1, 0.9, 0.86 - 0.5 * u, 0.35, true, fade * (1.0 - smooth((u - 0.2) / 0.4)),
                age, seed);
            // flames burst out round the blow, flung on along the kick and rising as they cool
            for (int k = 0; k < 6; k++) {
                double turn = (k + rnd(seed, k)) * Math.PI * 2.0 / 6.0;
                double ox = B[0] * Math.cos(turn) + B[3] * Math.sin(turn);
                double oy = B[1] * Math.cos(turn) + B[4] * Math.sin(turn);
                double oz = B[2] * Math.cos(turn) + B[5] * Math.sin(turn);
                double out = (0.18 + 1.0 * smooth(u / 0.45)) * (0.8 + 0.4 * rnd(seed, k + 20));
                double on = (0.1 + 1.2 * smooth(u / 0.6)) * (0.7 + 0.6 * rnd(seed, k + 40));
                double px = x + ox * out + ax * on;
                double py = y + oy * out + ay * on + 0.5 * u * u;
                double pz = z + oz * out + az * on;
                double radius = (0.17 + 0.1 * rnd(seed, k + 60)) * (0.7 + 0.6 * smooth(u / 0.3)) * (1.0 - 0.6 * u);
                FireMesh.puff(sink, px, py, pz, radius, ox + ax * 0.6, oy + ay * 0.6 + 0.25, oz + az * 0.6, 1.6, 0.8, 0.74 - 0.42 * u, 0.35, true,
                    fade * (0.85 + 0.15 * rnd(seed, k + 80)), age, seed + k * 7);
            }
        } finally {
            FireMesh.palette(FireMesh.BAND);
        }
        // a ring of shock thrown out round the line of the kick
        int glow = ifrit ? 0xA8E2FF : 0xFFC46A;
        FireMesh.ring(sink, x, y, z, ax, ay, az, 0.3 + 1.6 * smooth(u / 0.5), 0.22 * (1.0 - u), 0.25, glow, 0.75 * (1.0 - smooth(u / 0.55)));
        // sparks flung through, on along the kick
        int spark = ifrit ? 0xC6EEFF : 0xFFD27A;
        for (int e = 0; e < 7; e++) {
            double turn = rnd(seed, e + 100) * Math.PI * 2.0;
            double spread = 0.35 + 0.5 * rnd(seed, e + 120);
            double vx = ax + (B[0] * Math.cos(turn) + B[3] * Math.sin(turn)) * spread;
            double vy = ay + (B[1] * Math.cos(turn) + B[4] * Math.sin(turn)) * spread + 0.2;
            double vz = az + (B[2] * Math.cos(turn) + B[5] * Math.sin(turn)) * spread;
            double run = (0.4 + 2.2 * smooth(u / 0.8)) * (0.6 + 0.6 * rnd(seed, e + 140));
            FireMesh.streak(sink, x + vx * run, y + vy * run - 0.4 * u * u, z + vz * run, vx, vy, vz, 0.3 * (1.0 - u), 0.025, spark,
                0.95 * (1.0 - smooth((u - 0.3) / 0.7)));
        }
    }
    /** Ticks a burning stride's fire under the sole lasts. */
    public static final double STRIDE_LIFE = 10.0;

    /**
     * Sky Walk's stride of a burning leg at the feet (x, y, z), eye-relative, {@code age} ticks after it: the air under the sole struck
     * into a ring of fire punched out and down, a flash at the sole, and flames thrown down and out that rise and cool as they slow.
     * {@code step} turns the flames so no two strides look alike. Blue with {@code ifrit}.
     */
    public static void stride(FireMesh.Sink sink, double x, double y, double z, double age, int step, boolean ifrit, int seed) {
        double u = age / STRIDE_LIFE;
        if (u < 0.0 || u >= 1.0) {
            return;
        }
        double out = 1.0 - (1.0 - u) * (1.0 - u);
        double fade = 1.0 - smooth((u - 0.3) / 0.7);
        double sole = y - 0.05;
        int edge = ifrit ? 0xA8E2FF : 0xFFC46A;
        int body = ifrit ? 0x45A8FF : 0xFF7A1E;
        // the ring of fire punched out under the sole: a low cone opening downward, read from the side as well as from above
        FireMesh.ring(sink, x, sole, z, 0, 1, 0, 0.3 + 1.3 * out, 0.36 - 0.18 * u, -0.2, edge, 0.8 * fade);
        FireMesh.ring(sink, x, sole - 0.04, z, 0, 1, 0, 0.26 + 1.45 * out, 0.7 - 0.3 * u, -0.28, body, 0.38 * fade);
        if (ifrit) {
            FireMesh.palette(IFRIT);
        }
        try {
            // the flash at the sole, for a moment
            if (u < 0.3) {
                FireMesh.puff(sink, x, sole, z, 0.2 + 0.12 * smooth(u / 0.15), 0, 1, 0, 1.0, 0.9, 0.9 - 0.6 * u, 0.35, true,
                    1.0 - smooth(u / 0.3), age, seed);
            }
            // flames thrown down and out, rising as they slow and cool
            double turn = step * 0.9 + rnd(seed, 1) * Math.PI;
            for (int k = 0; k < 7; k++) {
                double a = turn + k * Math.PI * 2.0 / 7.0 + (rnd(seed, k + 3) - 0.5) * 0.5;
                double reach = (0.2 + 0.72 * smooth(u / 0.5)) * (0.8 + 0.4 * rnd(seed, k + 20));
                double px = x + Math.cos(a) * reach;
                double py = sole - 0.3 * smooth(u / 0.4) + 0.45 * u * u;
                double pz = z + Math.sin(a) * reach;
                double radius = (0.12 + 0.06 * rnd(seed, k + 40)) * (0.7 + 0.5 * smooth(u / 0.3)) * (1.0 - 0.55 * u);
                FireMesh.puff(sink, px, py, pz, radius, Math.cos(a), 0.25 - 0.5 * u, Math.sin(a), 2.1, 0.8, 0.72 - 0.4 * u, 0.35, true,
                    fade * (0.85 + 0.15 * rnd(seed, k + 60)), age, seed + k * 7);
            }
        } finally {
            FireMesh.palette(FireMesh.BAND);
        }
    }

    /** Ticks the fire a burning kick leaves along its swing lasts. */
    public static final double SWIPE_LIFE = 9.0;
    /** Ticks the leg takes to sweep through its arc. */
    public static final double SWEEP = 1.6;

    /**
     * The fire a burning kick leaves along the path its foot swept, {@code age} ticks after the blow: a crescent round the hip at (x, y,
     * z), eye-relative, {@code radius} out, in the plane of the facing (fx, 0, fz) and the direction {@code tilt} degrees up from the
     * fighter's right (0 a flat sweep from right to left, 90 a kick brought up or down), from {@code from} to {@code to} degrees (0
     * straight ahead, + towards that direction). A hot ribbon where the foot passed, flames left along it to rise and cool. Blue with
     * {@code ifrit}.
     */
    public static void swipe(FireMesh.Sink sink, double x, double y, double z, double fx, double fz, double radius, double tilt, double from,
                             double to, double age, boolean ifrit, int seed) {
        if (age < 0.0 || age >= SWIPE_LIFE) {
            return;
        }
        double t = Math.toRadians(tilt);
        // w: the fighter's right turned up by the tilt
        double wx = -fz * Math.cos(t);
        double wy = Math.sin(t);
        double wz = fx * Math.cos(t);
        double a0 = Math.toRadians(from);
        double a1 = Math.toRadians(to);
        int n = Math.max(5, (int) Math.round(Math.abs(a1 - a0) / Math.toRadians(21.0)));
        int hot = ifrit ? 0x9EDCFF : 0xFFC04A;
        double line = 1.0 - smooth(age / 4.0);
        // the ribbon where the foot passed: widest at its middle, its far end the newest
        if (line > 0.01) {
            int steps = n * 2;
            double[] p = new double[(steps + 1) * 6];
            for (int i = 0; i <= steps; i++) {
                double u = i / (double) steps;
                double a = a0 + (a1 - a0) * u;
                double dx = fx * Math.cos(a) + wx * Math.sin(a);
                double dy = wy * Math.sin(a);
                double dz = fz * Math.cos(a) + wz * Math.sin(a);
                double w = 0.2 * Math.sin(Math.PI * u) * (0.5 + 0.5 * u);
                p[i * 6] = x + dx * (radius - w);
                p[i * 6 + 1] = y + dy * (radius - w);
                p[i * 6 + 2] = z + dz * (radius - w);
                p[i * 6 + 3] = x + dx * (radius + w);
                p[i * 6 + 4] = y + dy * (radius + w);
                p[i * 6 + 5] = z + dz * (radius + w);
            }
            for (int i = 0; i < steps; i++) {
                double u = (i + 0.5) / steps;
                double shown = smooth((age - u * SWEEP) / 0.6 + 1.0); // drawn in behind the foot as it sweeps
                int c = FireMesh.argb(line * shown * (0.35 + 0.65 * u), hot);
                int j = (i + 1) * 6;
                int k = i * 6;
                FireMesh.quad(sink, p[k], p[k + 1], p[k + 2], c, p[k + 3], p[k + 4], p[k + 5], c, p[j + 3], p[j + 4], p[j + 5], c, p[j], p[j + 1],
                    p[j + 2], c);
            }
        }
        if (ifrit) {
            FireMesh.palette(IFRIT);
        }
        try {
            // the flames it leaves, each lit as the foot passes, rising and cooling
            for (int k = 0; k < n; k++) {
                double u = (k + 0.5) / n;
                double life = age - u * SWEEP;
                if (life < 0.0) {
                    continue;
                }
                double v = life / (SWIPE_LIFE - SWEEP);
                if (v >= 1.0) {
                    continue;
                }
                double a = a0 + (a1 - a0) * u;
                double dx = fx * Math.cos(a) + wx * Math.sin(a);
                double dy = wy * Math.sin(a);
                double dz = fz * Math.cos(a) + wz * Math.sin(a);
                // the way the foot went through it
                double sign = Math.signum(a1 - a0);
                double tx = (-fx * Math.sin(a) + wx * Math.cos(a)) * sign;
                double ty = wy * Math.cos(a) * sign;
                double tz = (-fz * Math.sin(a) + wz * Math.cos(a)) * sign;
                double r = radius * (0.95 + 0.1 * rnd(seed, k));
                double px = x + dx * r + tx * 0.3 * v;
                double py = y + dy * r + 0.55 * v * v + 0.1 * v;
                double pz = z + dz * r + tz * 0.3 * v;
                double size = (0.12 + 0.06 * rnd(seed, k + 30)) * (0.55 + 0.45 * smooth(v / 0.15)) * (1.0 - 0.55 * v);
                double alpha = (1.0 - smooth((v - 0.35) / 0.65)) * (0.8 + 0.2 * rnd(seed, k + 60));
                FireMesh.puff(sink, px, py, pz, size, tx * (1.0 - v) * 0.8, ty * (1.0 - v) * 0.8 + v + 0.2, tz * (1.0 - v) * 0.8, 1.3, 0.8,
                    0.78 - 0.45 * v, 0.35, true, alpha, age, seed + k * 11);
            }
        } finally {
            FireMesh.palette(FireMesh.BAND);
        }
    }

    /**
     * Where a Black Leg move's burning swing runs: {radius, tilt, from, to, hip height} (blocks, degrees), as its clip swings the leg; a
     * blow thrown all round ({@code round}) burns a whole flat circle.
     */
    public static double[] arc(com.hexhaki.piece.style.StyleMove move, boolean round, int blow) {
        if (round) {
            return new double[] {1.5, 0.0, 180.0, -180.0, 0.8};
        }
        return switch (move) {
            case BL_SNAP -> new double[] {1.05, 90.0, -42.0, 14.0, 0.95}; // brought up into the front kick
            case BL_HOOK -> new double[] {1.3, 18.0, 110.0, -80.0, 1.0}; // the heel hooked round from the right
            case BL_SWEEP -> new double[] {1.4, 0.0, 115.0, -90.0, 0.6}; // low and flat (in the air, never along the floor)
            case BL_MUTTON -> new double[] {1.25, 90.0, 110.0, -40.0, 1.0}; // the axe kick brought down from overhead
            case BL_NECK -> new double[] {1.4, 28.0, 105.0, -70.0, 1.25}; // the roundhouse rising to the neck
            case BL_SKY -> new double[] {1.2, 90.0, 95.0, -38.0, 1.0}; // the heel dropped (stopping short of the floor)
            case BL_ANTI -> new double[] {1.15, 90.0, -30.0, 70.0, 0.85}; // driven up off the hands
            case BL_PARTY -> new double[] {1.3, 12.0, 180.0, -180.0, 1.2}; // spun on the hands, the legs high
            case BL_FLAME -> new double[] {1.5, 0.0, 180.0, -180.0, 0.75};
            default -> { // a storm of kicks: each its own short slash, turned a different way
                double tilt = 25.0 + 130.0 * rnd(blow, 7);
                yield new double[] {1.3, tilt, 55.0, -45.0, 1.1};
            }
        };
    }
}
