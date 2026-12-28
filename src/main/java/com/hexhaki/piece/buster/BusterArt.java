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
package com.hexhaki.piece.buster;

import com.hexhaki.piece.dragon.FireMesh;
import com.hexhaki.piece.matter.Matter;

/**
 * A Buster Call's shells as they are seen, in meshes (dragon/FireMesh, matter/Matter): glowing iron with torn puffs of fire strung out behind it,
 * and where it bursts a ball of fire in its bands, a front of pressed air round it, the ground thrown up in pieces and black smoke standing
 * over it a while. Drawn by client/buster/BusterFx, x, y and z from the eye, t in ticks.
 */
public final class BusterArt {
    /** How long a burst is seen (ticks). */
    public static final double LASTS = 58.0;
    private static final double FIRE = 19.0;
    /** How big a burst is: its fire over half of what it harms, its front of air out to the edge of it ({@link BusterRules#REACH}). */
    private static final double SIZE = BusterRules.REACH / 4.0;
    /** How much further its smoke, its earth and its light go than a burst of size one and three quarters would throw them. */
    private static final double THROWN = Math.sqrt(SIZE / 1.75);
    /** The air a burst drives before it: dust-pale, warm at its brightest. */
    private static final Matter BLAST = new Matter(0xE8B87C, 0xF0C48C, 0xF6D09C, 0xFADCB0, 0xFDE6C2, 0xFFEFD4, 0xFFF6E4, 0xFFFBF2, 0xFFFFFF);
    /** Its smoke, soot to ash. */
    private static final Matter SOOT = new Matter(0x12100F, 0x201C1A, 0x322C29, 0x48403B, 0x60574F, 0x7A6F66, 0x958A80, 0xB4AAA0, 0xD8D0C8);
    private static final int[] EARTH = {0x5B4632, 0x6E5A44, 0x4A4038, 0x7C6A50, 0x3C3430};

    private BusterArt() {
    }

    /** How finely the shelling is drawn with the effects at {@code density} and {@code bursts} of them in the air: the more, the plainer each. */
    public static double detail(double density, int bursts) {
        return Math.max(0.35, density * Math.min(1.0, 1.16 - 0.02 * bursts));
    }

    /** The shell itself, going (vx, vy, vz) blocks a tick. */
    public static void falling(FireMesh.Sink sink, double x, double y, double z, double vx, double vy, double vz, double time, int seed) {
        double speed = Math.max(1.0E-6, Math.sqrt(vx * vx + vy * vy + vz * vz));
        double ux = vx / speed;
        double uy = vy / speed;
        double uz = vz / speed;
        int smoke = Matter.count(3, 1);
        for (int i = smoke - 1; i >= 0; i--) {
            double back = 6.6 + i * 2.1;
            SOOT.billow(sink, x - ux * back + wander(seed, i, time), y - uy * back + wander(seed, i + 20, time), z - uz * back + wander(seed, i + 40, time),
                0.75 + 0.22 * i, 2.0 + 0.8 * i, 0.0, 0.8 - 0.16 * i, 0.2 + 0.2 * i, time, seed + 60 + i);
        }
        FireMesh.palette(FireMesh.BAND);
        int fire = Matter.count(5, 3);
        for (int i = fire - 1; i >= 0; i--) {
            double back = 0.7 + i * 1.3;
            FireMesh.puff(sink, x - ux * back, y - uy * back, z - uz * back, 0.86 - 0.11 * i, ux, uy, uz, 0.8, 0.75, 0.94 - 0.11 * i, 0.45, true, 0.96, time * 1.6, seed + i);
        }
    }

    private static double wander(int seed, int i, double time) {
        return 0.22 * Math.sin(time * 0.5 + 6.0 * Matter.rnd(seed, i));
    }

    /** A burst {@code t} ticks old. */
    public static void burst(FireMesh.Sink sink, double x, double y, double z, double t, double time, int seed) {
        if (t < 0.0 || t >= LASTS) {
            return;
        }
        smoke(sink, x, y, z, t, time, seed);
        earth(sink, x, y, z, t, seed);
        double air = t / 9.0;
        if (air < 1.0) {
            double fade = 1.0 - air;
            BLAST.front(sink, x, y + 1.4 + 0.8 * air, z, 0.0, 1.0, 0.0, SIZE * (1.0 + 2.9 * Matter.ease(air)), SIZE * 0.7 * (0.5 + 0.5 * fade), 0.7, 0.85 * fade, time, seed);
            FireMesh.shell(sink, x, y + 0.8, z, SIZE * (1.2 + 2.4 * Matter.ease(air)), 0xFFE8C2, 0.0, 0.42 * fade * fade);
        }
        if (t < FIRE) {
            double u = t / FIRE;
            FireMesh.palette(FireMesh.BAND);
            int n = Matter.count(10, 5);
            for (int i = 0; i < n; i++) {
                double a = i * Matter.GOLDEN + 6.0 * Matter.rnd(seed, 1);
                double up = i == 0 ? 0.35 : 0.15 + 0.85 * Matter.rnd(seed, 10 + i);
                double flat = i == 0 ? 0.0 : Math.sqrt(1.0 - up * up * 0.8);
                double out = SIZE * (1.35 + 0.8 * Matter.rnd(seed, 30 + i)) * Matter.ease(Matter.clamp(u * 1.7));
                double r = SIZE * (i == 0 ? 1.6 : 0.85 + 0.45 * Matter.rnd(seed, 50 + i)) * Matter.ease(Matter.clamp((t + 1.2) / 5.0)) * (1.0 - 0.85 * Matter.smooth((u - 0.45) / 0.55));
                FireMesh.puff(sink, x + Math.cos(a) * flat * out, y + 0.8 + up * out * 1.15 + 2.6 * u * u, z + Math.sin(a) * flat * out, r, Math.cos(a) * flat, up + 0.4, Math.sin(a) * flat, 0.15,
                    0.62, 0.98 - 0.62 * Matter.smooth(u * 1.15) - 0.05 * Matter.rnd(seed, 70 + i), 0.4, true, 1.0 - Matter.smooth((u - 0.8) / 0.2), time * 1.3, seed + i);
            }
            BLAST.sparks(sink, x, y + 0.8, z, Matter.count(26, 8), 10.0 * THROWN, 0.7 * THROWN, t, FIRE, 0.18 * THROWN, seed + 5);
        }
        double flash = 1.0 - t / 3.5;
        if (flash > 0.0) {
            BLAST.flare(sink, x, y + 1.4, z, 8.0 * THROWN * (0.6 + 0.4 * flash), 7.6 * THROWN, 0.9 * flash);
        }
    }

    /** What stands over it when the fire is out: black smoke, billow on billow, that rises, thins and is torn open. */
    private static void smoke(FireMesh.Sink sink, double x, double y, double z, double t, double time, int seed) {
        double u = Matter.clamp((t - 3.0) / (LASTS - 3.0));
        if (u <= 0.0) {
            return;
        }
        int n = Matter.count(6, 3);
        for (int i = 0; i < n; i++) {
            double k = (double) i / (n - 1);
            double a = i * Matter.GOLDEN + 6.0 * Matter.rnd(seed, 2);
            double off = SIZE * (0.55 + 0.45 * Matter.rnd(seed, 90 + i)) * (1.0 - 0.5 * k) * (0.7 + 0.8 * u);
            double up = (1.2 + 6.4 * k * Matter.ease(Matter.clamp(u * 1.6)) + 3.2 * u) * THROWN;
            double r = SIZE * (1.15 - 0.35 * k + 0.3 * Matter.rnd(seed, 110 + i)) * (0.4 + 0.9 * Matter.ease(Matter.clamp(u * 1.8)));
            double gone = Matter.clamp((u - 0.30 - 0.12 * k) / 0.58);
            SOOT.billow(sink, x + Math.cos(a) * off + 1.6 * u * u, y + up, z + Math.sin(a) * off, r, 1.0 + 2.2 * k + 1.4 * u, 0.0, 0.9 * Matter.smooth(u * 9.0) * (1.0 - 0.75 * gone), gone, time * 0.8, seed + 200 + i);
        }
    }

    /** The ground thrown up, falling again. */
    private static void earth(FireMesh.Sink sink, double x, double y, double z, double t, int seed) {
        int n = Matter.count(18, 8);
        for (int i = 0; i < n; i++) {
            double life = 20.0 + 10.0 * Matter.rnd(seed, 300 + i);
            if (t >= life) {
                continue;
            }
            double a = i * Matter.GOLDEN;
            double out = (0.16 + 0.26 * Matter.rnd(seed, 320 + i)) * THROWN;
            double up = (0.52 + 0.40 * Matter.rnd(seed, 340 + i)) * THROWN;
            double py = up * t - 0.030 * t * t;
            if (py < -0.4) {
                continue;
            }
            FireMesh.shard(sink, x + Math.cos(a) * (0.4 + out * t), y + 0.2 + py, z + Math.sin(a) * (0.4 + out * t), (0.22 + 0.34 * Matter.rnd(seed, 360 + i)) * THROWN, t * 0.4 + i, seed + i,
                EARTH[i % EARTH.length], Matter.smooth((life - t) / 4.0));
        }
    }
}
