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
package com.hexhaki.piece.itsumade;

import com.hexhaki.piece.dragon.FireMesh;

/**
 * After 4.8.2 (the owner, of the Itsumade's form: "create ability replacements like you did to Phoenix"; asked, they chose): the fire of
 * its new moves. X Ill Omen Swarm (its ember wisps, each a heart of orange fire trailing black flame, bursting in black flame and the
 * bursts chaining), C Death's Plunge (the eruption of black fire where the one it hurled comes down), V Calamity Sweep (the black fire
 * its beam leaves burning along the ground as it is swept), B Ill Omen Rebirth (the burning skin gathering, then shed in a nova of black
 * fire). Its own colours: the yokai's black flames (ItsuArt.YOKAI_BLACK), its orange fire (FireMesh.BAND), a violet heart. Pure: the
 * client, the previews and the tests share it; points eye-relative.
 */
public final class ItsuOmen {
    private ItsuOmen() {
    }

    /** Ill Omen Swarm: how long the burst of one wisp burns, the chain's flash (ticks); Ill Omen Rebirth: the gathering, the nova's run. */
    public static final double BURST_LIFE = 14.0;
    public static final double CHAIN_LIFE = 8.0;
    public static final double ERUPT_LIFE = 40.0;
    public static final double GROUND_LIFE = 70.0;
    public static final int REBIRTH_GATHER = 12;
    public static final double NOVA_LIFE = 18.0;

    static final int ORANGE = 0xFF7A22;
    static final int VIOLET = 0x8A2FB8;
    static final int EMBER = 0xFFB347;

    static double clamp(double t) {
        return Math.max(0.0, Math.min(1.0, t));
    }

    static void black(FireMesh.Sink sink, double x, double y, double z, double radius, double vx, double vy, double vz, double stretch,
                      double alpha, double time, int seed) {
        FireMesh.palette(ItsuArt.YOKAI_BLACK);
        FireMesh.puff(sink, x, y, z, radius, vx, vy, vz, stretch, 1.1, 0.5, 0.35, false, alpha, time, seed);
        FireMesh.palette(FireMesh.BAND);
    }

    static void orange(FireMesh.Sink sink, double x, double y, double z, double radius, double vx, double vy, double vz, double stretch,
                       double heat, double alpha, double time, int seed) {
        FireMesh.palette(FireMesh.BAND);
        FireMesh.puff(sink, x, y, z, radius, vx, vy, vz, stretch, 0.6, heat, 0.4, true, alpha, time, seed);
    }

    // ------------------------------------------------------------------------------------------------------ X: Ill Omen Swarm

    /**
     * One wisp at (x, y, z) flying (vx, vy, vz) (blocks a tick), {@code ticks} old: a small heart of orange fire with a white-hot core,
     * a tail of black flame torn out behind it, a violet glow.
     */
    public static void wisp(FireMesh.Sink sink, double x, double y, double z, double vx, double vy, double vz, double ticks, int seed) {
        double vl = Math.max(1.0E-6, Math.sqrt(vx * vx + vy * vy + vz * vz));
        double ux = vx / vl;
        double uy = vy / vl;
        double uz = vz / vl;
        double flicker = 0.9 + 0.1 * Math.sin(ticks * 2.3 + seed);
        com.hexhaki.piece.dragon.UoFire.glow(sink, x, y, z, 1.4, ORANGE, 0.38);
        // a thin tail of black flame drawn out long behind a bright heart of orange fire
        black(sink, x - ux * 0.8, y - uy * 0.8, z - uz * 0.8, 0.3 * flicker, ux, uy, uz, 3.0, 0.8, ticks * 1.6, seed);
        orange(sink, x, y, z, 0.4 * flicker, ux, uy, uz, 1.0, 0.95, 1.0, ticks * 2.0, seed + 1);
    }

    /** A wisp bursting at (x, y, z), {@code k} 0 to 1: black flame thrown out round a flash of orange, embers flung off. */
    public static void burst(FireMesh.Sink sink, double x, double y, double z, double size, double k, double time, int seed) {
        if (k >= 1.0) {
            return;
        }
        double swell = Math.min(1.0, 0.3 + k * 3.0);
        double fade = 1.0 - k * k;
        orange(sink, x, y, z, size * 0.55 * swell * (1.0 - 0.6 * k), 0.0, 0.3, 0.0, 0.2, 0.95 - 0.4 * k, fade, time, seed);
        for (int i = 0; i < 5; i++) {
            double[] d = ItsuArt.sphere(i, 5);
            double r = size * (0.5 + 0.9 * swell);
            black(sink, x + d[0] * r * 0.6, y + d[1] * r * 0.5 + 0.3 * k, z + d[2] * r * 0.6, size * 0.45 * (1.0 - 0.4 * k), d[0], d[1] + 0.4, d[2], 0.8,
                0.9 * fade, time + i, seed * 13 + i);
        }
        for (int i = 0; i < 6; i++) {
            double[] d = ItsuArt.sphere(i, 6);
            double out = size * (0.4 + 2.2 * k);
            FireMesh.streak(sink, x + d[0] * out, y + d[1] * out, z + d[2] * out, d[0], d[1], d[2], 0.5 * size, 0.05, EMBER, fade);
        }
        com.hexhaki.piece.dragon.UoFire.glow(sink, x, y, z, size * 2.4, ORANGE, 0.3 * fade);
    }

    /** A burst's black flame leaping from (ax, ay, az) to the next foe at (bx, by, bz), {@code k} 0 to 1: a twisting tongue of it. */
    public static void chain(FireMesh.Sink sink, double ax, double ay, double az, double bx, double by, double bz, double k, double time, int seed) {
        if (k >= 1.0) {
            return;
        }
        double run = clamp(k * 3.0);
        double fade = 1.0 - clamp((k - 0.3) / 0.7);
        double ex = ax + (bx - ax) * run;
        double ey = ay + (by - ay) * run;
        double ez = az + (bz - az) * run;
        FireMesh.tube(sink, ax, ay, az, ex, ey, ez, 0.16, 0.3, 0x56225C, 0x0A050D, ORANGE, 0.5, 0.85 * fade, 0.5, time, seed);
        FireMesh.tube(sink, ax, ay, az, ex, ey, ez, 0.05, 0.1, EMBER, ORANGE, 0xFFF2C0, 0.3, 0.9 * fade, 0.3, time * 1.3, seed + 1);
    }

    // ------------------------------------------------------------------------------------------------------ C: Death's Plunge

    /**
     * Where the one it hurled comes down, at (x, y, z) (the ground), {@code k} 0 to 1 of {@link #ERUPT_LIFE}: a pillar of black flame
     * thrown up out of the ground, a ball of orange fire bursting at its foot, rings of fire racing out, the ground's rocks flung up.
     */
    public static void eruption(FireMesh.Sink sink, double x, double y, double z, double radius, double k, double time, int seed) {
        if (k >= 1.0) {
            return;
        }
        double quality = FireMesh.quality;
        FireMesh.quality = quality * 0.6;
        try {
            eruptionFire(sink, x, y, z, radius, k, time, seed);
        } finally {
            FireMesh.quality = quality;
        }
    }

    static void eruptionFire(FireMesh.Sink sink, double x, double y, double z, double radius, double k, double time, int seed) {
        double up = clamp(k * 5.0);
        double fade = k < 0.5 ? 1.0 : 1.0 - (k - 0.5) / 0.5;
        // a column of black flame thrown up out of the ground, orange fire licking up its foot
        double tall = radius * 2.4 * up;
        for (int i = 0; i < 6; i++) {
            double u = (i + 0.5) / 6.0;
            double rr = radius * (0.42 - 0.22 * u) * (0.9 + 0.1 * Math.sin(time * 0.5 + i));
            black(sink, x + Math.sin(time * 0.3 + i * 2.1) * rr * 0.2, y + tall * u, z + Math.cos(time * 0.37 + i * 1.3) * rr * 0.2, rr, 0.0, 1.0, 0.0,
                1.6, 0.75 * fade, time + i * 0.4, seed * 31 + i);
        }
        for (int i = 0; i < 4; i++) {
            double a = i * Math.PI * 0.5 + time * 0.2;
            orange(sink, x + Math.cos(a) * radius * 0.35, y + radius * 0.5 * up, z + Math.sin(a) * radius * 0.35, radius * 0.22 * fade, 0.0, 1.0, 0.0,
                2.0, 0.9, 0.9 * fade, time + i, seed * 7 + i);
        }
        ItsuArt.fireball(sink, x, y + 0.6, z, radius * 0.75, Math.min(0.99, k * 1.3), time, seed + 5);
        for (int r = 0; r < 2; r++) {
            double f = clamp((k - r * 0.08) * 2.4);
            if (f > 0.0 && f < 1.0) {
                ItsuArt.ring(sink, x, y + 0.08, z, 0.0, 1.0, 0.0, radius * (0.5 + 2.0 * f), radius * 0.35, 0x26112E, r == 0 ? ORANGE : VIOLET, 0.85 * (1.0 - f));
            }
        }
        for (int i = 0; i < 8; i++) {
            double a = i * Math.PI * 2.0 / 8.0 + FireMesh.rand(seed, i);
            double t = clamp(k * 2.0);
            double d = radius * (0.4 + 1.3 * t);
            double h = radius * 1.6 * t * (1.0 - t) * 2.0;
            FireMesh.shard(sink, x + Math.cos(a) * d, y + h, z + Math.sin(a) * d, 0.35 + 0.25 * FireMesh.rand(seed, i + 9), time * 0.4 + i, seed + i,
                0x2A221E, fade);
        }
    }

    // ------------------------------------------------------------------------------------------------------ V: Calamity Sweep

    /**
     * Black fire left burning on the ground at (x, y, z) where the swept beam passed, {@code k} 0 to 1 of {@link #GROUND_LIFE}: tongues of
     * black flame licking up out of a glowing scorch, embers rising, dying down.
     */
    public static void groundFire(FireMesh.Sink sink, double x, double y, double z, double size, double k, double time, int seed) {
        if (k >= 1.0) {
            return;
        }
        double in = clamp(k * 8.0);
        double fade = k < 0.6 ? 1.0 : 1.0 - (k - 0.6) / 0.4;
        double a = in * fade;
        ItsuArt.ring(sink, x, y + 0.05, z, 0.0, 1.0, 0.0, size * 1.1, size * 0.9, ORANGE, 0x26112E, 0.55 * a);
        for (int i = 0; i < 3; i++) {
            double life = 9.0 + 3.0 * FireMesh.rand(seed, i);
            double t = ((time + life * FireMesh.rand(seed, i + 5)) % life) / life;
            double ox = (FireMesh.rand(seed, i + 10) - 0.5) * size;
            double oz = (FireMesh.rand(seed, i + 15) - 0.5) * size;
            double r = size * 0.55 * (1.0 - 0.6 * t);
            black(sink, x + ox, y + r * 0.5 + t * size * 1.8, z + oz, r * a, 0.0, 1.0, 0.0, 1.4, 0.9 * a, time * 1.3 + i, seed * 7 + i);
        }
        double t = (time * 0.07 + FireMesh.rand(seed, 30)) % 1.0;
        FireMesh.streak(sink, x, y + 0.3 + t * size * 2.4, z, 0.0, 1.0, 0.0, 0.35, 0.04, EMBER, a * (1.0 - t));
    }

    // ------------------------------------------------------------------------------------------------------ B: Ill Omen Rebirth

    /**
     * Its burning skin gathering before it is shed: round its body's middle at (x, y, z) ({@code size} its height), {@code k} 0 to 1 of
     * {@link #REBIRTH_GATHER}: streaks of orange and violet fire drawn in to it from all round, a dark glow swelling, black flame welling up
     * over it.
     */
    public static void gather(FireMesh.Sink sink, double x, double y, double z, double size, double k, double time, int seed) {
        if (k >= 1.0 || k < 0.0) {
            return;
        }
        for (int i = 0; i < 14; i++) {
            double life = 5.0;
            double t = ((time + i * 0.4) % life) / life;
            double[] d = ItsuArt.sphere(i + (int) ((time + i * 0.4) / life) * 3, 14);
            double out = size * (0.5 + 1.6 * (1.0 - t));
            FireMesh.streak(sink, x + d[0] * out, y + d[1] * out * 0.7, z + d[2] * out, -d[0], -d[1], -d[2], size * 0.5, 0.16,
                i % 2 == 0 ? ORANGE : VIOLET, 0.95 * t);
        }
        com.hexhaki.piece.dragon.UoFire.glow(sink, x, y, z, size * (0.8 + 0.6 * k), VIOLET, 0.45 * k);
        // a ring of orange fire tightening round its middle as the skin gathers
        ItsuArt.ring(sink, x, y, z, 0.0, 1.0, 0.0, size * (1.3 - 0.7 * k), size * 0.2, VIOLET, ORANGE, 0.8 * k);
        for (int i = 0; i < 4; i++) {
            double[] d = ItsuArt.sphere(i, 4);
            black(sink, x + d[0] * size * 0.35, y + d[1] * size * 0.3, z + d[2] * size * 0.35, size * 0.3 * k, 0.0, 1.0, 0.0, 1.0, 0.8 * k,
                time + i, seed + i);
        }
    }

    /**
     * The nova at (x, y, z), {@code k} 0 to 1 of {@link #NOVA_LIFE}, {@code radius} its reach: a white-violet flash at its heart, a wall of
     * black flame racing out on a sphere to the radius, rings of orange fire on the ground, flakes of the burning skin flung out.
     */
    public static void nova(FireMesh.Sink sink, double x, double y, double z, double radius, double k, double time, int seed) {
        nova(sink, x, y, z, radius, k, time, seed, true);
    }

    /** As above; {@code heart} false: without its flash and fire at its heart (one's own, in first person: they would close round the eye). */
    public static void nova(FireMesh.Sink sink, double x, double y, double z, double radius, double k, double time, int seed, boolean heart) {
        if (k >= 1.0) {
            return;
        }
        // (a step coarser: beside its own model, the most of a phone's budget)
        double quality = FireMesh.quality;
        FireMesh.quality = quality * 0.5;
        try {
            novaFire(sink, x, y, z, radius, k, time, seed, heart);
        } finally {
            FireMesh.quality = quality;
        }
    }

    static void novaFire(FireMesh.Sink sink, double x, double y, double z, double radius, double k, double time, int seed, boolean heart) {
        double run = 1.0 - (1.0 - k) * (1.0 - k);
        double r = radius * (0.15 + 0.85 * run);
        double fade = 1.0 - k;
        // its heart: a white-violet flash, an orange ball of fire burning out
        if (heart) {
            FireMesh.shell(sink, x, y, z, radius * 0.35 * (1.0 - k), 0xF2E6FF, 0.75 * fade, 0.0);
            ItsuArt.fireball(sink, x, y, z, radius * 0.35, Math.min(0.99, k * 1.4), time, seed + 3);
        }
        // its front: a skin of violet shock with a band of orange fire round its middle racing out
        FireMesh.shell(sink, x, y, z, r, VIOLET, 0.0, 0.45 * fade);
        ItsuArt.ring(sink, x, y, z, 0.0, 1.0, 0.0, r, radius * 0.2, VIOLET, ORANGE, 0.95 * fade);
        ItsuArt.ring(sink, x, y, z, 0.25, 1.0, 0.1, r * 0.96, radius * 0.12, 0x26112E, EMBER, 0.7 * fade);
        // tongues of orange fire torn outward along its middle, black flame licking off the upper ones
        int n = 12;
        for (int i = 0; i < n; i++) {
            double a = i * Math.PI * 2.0 / n + seed * 0.3;
            double cx = Math.cos(a);
            double cz = Math.sin(a);
            double tongue = radius * 0.15 * (1.0 - 0.5 * k);
            orange(sink, x + cx * r, y, z + cz * r, tongue, cx, 0.1, cz, 2.0, 0.92 - 0.4 * k, 0.9 * fade, time + i, seed * 5 + i);
            if (i % 2 == 0) {
                double el = 0.6;
                black(sink, x + cx * r * Math.cos(el), y + r * Math.sin(el) * 0.7, z + cz * r * Math.cos(el), tongue * 0.7, cx, 0.6, cz, 2.0, 0.6 * fade,
                    time + i, seed * 11 + i);
            }
        }
        for (int g = 0; g < 2; g++) {
            double f = clamp(k * 1.4 - g * 0.15);
            if (f > 0.0 && f < 1.0) {
                ItsuArt.ring(sink, x, y - radius * 0.3 + 0.08, z, 0.0, 1.0, 0.0, radius * (0.3 + 1.1 * f), radius * 0.25, 0x26112E,
                    g == 0 ? ORANGE : VIOLET, 0.85 * (1.0 - f));
            }
        }
        for (int i = 0; i < 10; i++) {
            double[] d = ItsuArt.sphere(i + 3, 13);
            double out = radius * (0.2 + 0.9 * run);
            FireMesh.streak(sink, x + d[0] * out, y + d[1] * out * 0.6, z + d[2] * out, d[0], d[1], d[2], radius * 0.18, 0.1, i % 2 == 0 ? EMBER : VIOLET,
                fade);
        }
    }


}
