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
package com.hexhaki.piece.haki;

import com.hexhaki.piece.dragon.FireMesh;
import com.hexhaki.piece.matter.Clouds;
import com.hexhaki.piece.matter.Matter;

/**
 * Somebody thrown into a wall: a wave of air running out over its face, a cloud of dust bursting out of it, rolling down it and away over the
 * ground, and rubble that leaps off it, falls and lies there. The dust is of the wall's own colour and stands in the light there is.
 * Everything is relative to the eye; pure, tested in CrashTests.
 */
public final class CrashArt {
    /** Pale dust, darkest first: what every wall's is mixed with. */
    private static final int[] DUST = {0x6E6353, 0x887C6A, 0xA09380, 0xB4A896, 0xC6BBAA, 0xD5CCBD, 0xE3DBCF, 0xEFE9E0, 0xF8F5EF};
    /** How much of the wall's own colour is in its dust. */
    private static final double OWN = 0.5;
    private static final int STONE = 0x8C8A86;
    /** What a chip of it falls (blocks a tick, each tick). */
    private static final double FALLS = 0.036;

    private CrashArt() {
    }

    /** How long a crash whose cloud is {@code size} blocks is seen (ticks). */
    public static double life(double size) {
        return 38.0 + 5.0 * size;
    }

    /** The dust of a wall of this colour ({@code argb}: the top byte how light it is there, client/fx/GroundTone; 0: not known). */
    public static Matter dust(int argb) {
        double light = argb >>> 24 == 0 ? 1.0 : (argb >>> 24) / 255.0;
        int own = argb == 0 ? STONE : argb & 0xFFFFFF;
        int[] tones = new int[DUST.length];
        for (int i = 0; i < tones.length; i++) {
            // (the wall's colour came in its light already; as light as the dust's own middle, it tints and does not darken)
            double k = (0.45 + 0.75 * i / (tones.length - 1.0)) * 170.0 / Math.max(30.0, bright(own) / Math.max(0.12, light));
            tones[i] = FireMesh.mix(scaled(DUST[i], light), scaled(own, Math.min(3.0, k)), OWN);
        }
        return new Matter(tones);
    }

    private static double bright(int rgb) {
        return 0.3 * (rgb >> 16 & 255) + 0.59 * (rgb >> 8 & 255) + 0.11 * (rgb & 255);
    }

    private static int scaled(int rgb, double k) {
        return (int) Math.min(255.0, (rgb >> 16 & 255) * k) << 16 | (int) Math.min(255.0, (rgb >> 8 & 255) * k) << 8 | (int) Math.min(255.0, (rgb & 255) * k);
    }

    /**
     * {@code age} ticks after somebody struck the wall at (x, y, z): ({@code nx}, {@code nz}) the way out of it (one long), {@code foot} how far
     * below the ground is, {@code size} the cloud's radius, {@code dust} its {@link #dust}, {@code wall} the colours of what breaks off.
     */
    public static void crash(FireMesh.Sink sink, double x, double y, double z, double nx, double nz, double foot, double size, double age, Matter dust, int[] wall,
        int seed) {
        double life = life(size);
        double u = age / life;
        if (u < 0.0 || u >= 1.0) {
            return;
        }
        double f = age / 9.0;
        if (f < 1.0) {
            dust.front(sink, x + nx * 0.12, y, z + nz * 0.12, nx, 0.0, nz, size * (0.25 + 1.25 * Matter.ease(f)), size * 0.13, 0.6, 0.7 * (1.0 - f) * (1.0 - f), age, seed);
        }
        double there = Math.min(1.0, age / 1.2);
        double out = Matter.hang(u * 1.5);
        double sinks = 0.55 * size * u * u;
        // out from behind the body, every way over the wall's face, the outer ones rolling off it: who struck it is seen against it, and comes
        // down out of the dust
        int n = Matter.count(20, 10);
        for (int i = 0; i < n; i++) {
            double a = Matter.GOLDEN * i + seed;
            double s = 0.36 + 0.64 * Math.sqrt((i + 0.5) / n);
            double along = Math.cos(a) * s * size * 0.95 * out;
            double up = Math.sin(a) * s * size * 0.78 * out;
            double off = size * (0.03 + 0.62 * s * s * out * (0.5 + 0.8 * Matter.rnd(seed, i + 20)) + 0.2 * Matter.smooth((u - 0.18) / 0.4));
            double r = size * (0.09 + 0.13 * out + 0.06 * u) * (0.7 + 0.45 * Matter.rnd(seed, i + 40));
            double torn = 0.16 + 0.84 * Matter.smooth((u - 0.12 - 0.26 * Matter.rnd(seed, i + 60)) / 0.6);
            double tone = 2.9 + 1.7 * Matter.rnd(seed, i + 50) + 0.5 * Math.sin(a);
            puff(sink, dust, x - nz * along + nx * off, y + Math.max(r * 0.45 - foot, up - sinks), z + nx * along + nz * off, r, 0.92, tone, torn, there, age, seed + i);
        }
        // down the wall and away over the ground, to both sides of whoever lies there
        double lands = Matter.clamp((age - 3.0) / 5.0);
        if (lands > 0.0) {
            double rolls = Matter.ease((age - 3.0) / 22.0);
            int m = Matter.count(18, 8);
            for (int i = 0; i < m; i++) {
                double k = (i + 0.5 + 0.6 * (Matter.rnd(seed, i + 80) - 0.5)) / m * 2.0 - 1.0;
                double a = Math.PI * 0.5 * Math.signum(k) * Math.pow(Math.abs(k), 0.55);
                double d = size * (0.25 + 1.1 * rolls * (0.45 + 0.7 * Matter.rnd(seed, i + 90)));
                double r = size * (0.05 + 0.065 * rolls) * (0.6 + 0.9 * Matter.rnd(seed, i + 100));
                double torn = 0.2 + 0.8 * Matter.smooth((u - 0.12 - 0.3 * Matter.rnd(seed, i + 110)) / 0.5);
                puff(sink, dust, x + (nx * Math.cos(a) - nz * Math.sin(a)) * d, y - foot + r * 0.42, z + (nz * Math.cos(a) + nx * Math.sin(a)) * d, r, 0.66,
                    2.6 + 1.6 * Matter.rnd(seed, i + 120), torn, lands, age, seed + 40 + i);
            }
        }
        rubble(sink, x, y, z, nx, nz, foot, size, age, life, wall, seed);
    }

    private static void puff(FireMesh.Sink sink, Matter dust, double x, double y, double z, double r, double tall, double tone, double torn, double alpha, double age, int seed) {
        Clouds.cloud(dust, sink, x, y, z, r, tall, tone, torn, 0.95 * alpha, age * 0.7, seed);
    }

    /** Pieces of the wall: they leap off it, come down, hop once, lie there and are gone with the last of the dust. */
    private static void rubble(FireMesh.Sink sink, double x, double y, double z, double nx, double nz, double foot, double size, double age, double life, int[] wall, int seed) {
        double left = Matter.clamp((life - 2.0 - age) / 10.0);
        int n = Matter.count((int) (10.0 + 6.0 * size), 8);
        for (int i = 0; i < n && left > 0.0; i++) {
            int s = seed * 31 + i;
            double off = (0.08 + 0.26 * Matter.rnd(s, 1)) * (0.6 + 0.2 * size);
            double side = 0.5 * (Matter.rnd(s, 2) - 0.5) * (0.6 + 0.2 * size);
            double up = 0.08 + 0.36 * Matter.rnd(s, 3);
            double from = (Matter.rnd(s, 4) - 0.3) * 0.5 * Math.min(size, 2.4);
            double high = foot + from;
            // (when it comes to the ground: high + up t - FALLS t² = 0)
            double lands = (up + Math.sqrt(up * up + 4.0 * FALLS * Math.max(0.02, high))) / (2.0 * FALLS);
            double t = Math.min(age, lands);
            double h = high + up * t - FALLS * t * t;
            if (age > lands) {
                double hop = Math.min(age - lands, 6.0);
                h = 0.09 * hop - 0.015 * hop * hop;
                t += 0.45 * hop;
            }
            double big = (0.1 + 0.26 * Matter.rnd(s, 5) * Matter.rnd(s, 6)) * (0.7 + 0.15 * size) * left;
            double d = 0.1 + off * t;
            FireMesh.shard(sink, x + nx * d - nz * side * t, y - foot + Math.max(0.0, h) + big * 0.35, z + nz * d + nx * side * t, big,
                t * (0.3 + 0.25 * Matter.rnd(s, 7)), s, wall == null || wall.length == 0 ? STONE : wall[i % wall.length] & 0xFFFFFF, 1.0);
        }
    }
}
