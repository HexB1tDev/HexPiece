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
package com.hexhaki.piece.find;

import com.hexhaki.piece.dragon.FireMesh;
import com.hexhaki.piece.matter.Matter;

/**
 * The Impact Dial at work, in meshes (matter/Matter, dragon/FireMesh): a blow drawn into the shell (rings of force closing on its mouth, streaks
 * of light with them), and given back (fronts of shock one behind the other down the blast's own line, each wider than the last, the air between
 * them shot through with sparks, and the dust it drives out in the air). It lives on its line, never on the ground. Drawn by
 * client/find/FindFx, x, y and z from the eye, t in ticks. Pure.
 */
public final class DialArt {
    public static final double SWALLOWS = 12.0;
    public static final double LASTS = 26.0;
    public static final double SNAPS = 10.0;
    /** The light in the shell's mouth: the sky islands' pale blue, white at its brightest. */
    private static final Matter FORCE = new Matter(0x2E8FA3, 0x43AEBF, 0x62CAD6, 0x88DFE6, 0xADEDF0, 0xCEF7F6, 0xE6FCF8, 0xF6FFFB, 0xFFFFFF);
    private static final Matter DUST = new Matter(0x8C8676, 0x9E9786, 0xB0A998, 0xC1BAAA, 0xD1CBBC, 0xDEDACD, 0xEAE7DD, 0xF4F2EC, 0xFFFFFF);
    /** How fast a front goes down the line at first (of the blast's length, in ticks). */
    private static final double RUN = 9.0;

    private DialArt() {
    }

    /** A blow of {@code power} (0 to 1 of the most) going into the dial at (x, y, z), its mouth along the unit way (ux, uy, uz). */
    public static void swallow(FireMesh.Sink sink, double x, double y, double z, double ux, double uy, double uz, double power, double t, double time, int seed) {
        if (t < 0.0 || t >= SWALLOWS) {
            return;
        }
        double big = 0.75 + 0.55 * power;
        for (int i = 0; i < 3; i++) {
            double u = Matter.clamp((t - i * 1.6) / 7.0);
            if (u <= 0.0 || u >= 1.0) {
                continue;
            }
            double left = 1.0 - u * u;
            double ahead = 1.35 * big * left;
            FORCE.front(sink, x + ux * ahead, y + uy * ahead, z + uz * ahead, ux, uy, uz, 0.10 + 1.25 * big * left, 0.16 + 0.30 * left, 0.5, 0.85 * Matter.smooth(u * 4.0) * (0.4 + 0.6 * left), time, seed + i);
        }
        int n = Matter.count(14, 6);
        double[] w = new double[6];
        FireMesh.basis(ux, uy, uz, w);
        for (int i = 0; i < n; i++) {
            double u = Matter.clamp((t - 4.0 * Matter.rnd(seed, 20 + i)) / 5.0);
            if (u <= 0.0 || u >= 1.0) {
                continue;
            }
            double a = i * Matter.GOLDEN;
            double r = big * (1.1 + 0.8 * Matter.rnd(seed, 40 + i));
            double from = 1.0 - u * u;
            double to = Math.max(0.0, from - 0.34);
            double ox = (w[0] * Math.cos(a) + w[3] * Math.sin(a)) * r + ux * 1.5 * big;
            double oy = (w[1] * Math.cos(a) + w[4] * Math.sin(a)) * r + uy * 1.5 * big;
            double oz = (w[2] * Math.cos(a) + w[5] * Math.sin(a)) * r + uz * 1.5 * big;
            FORCE.streak(sink, x + ox * from, y + oy * from, z + oz * from, x + ox * to, y + oy * to, z + oz * to, 0.075, 6.6, 0.9);
        }
        double glow = Matter.smooth(t / 5.0) * (1.0 - Matter.smooth((t - 7.0) / 5.0));
        if (glow > 0.0) {
            FORCE.flare(sink, x, y, z, (0.55 + 0.4 * power) * (0.7 + 0.3 * glow), 7.4, 0.9 * glow);
        }
    }

    /** A blow of {@code power} given back from the dial at (x, y, z) along the unit way (ux, uy, uz). */
    public static void blast(FireMesh.Sink sink, double x, double y, double z, double ux, double uy, double uz, double power, double t, double time, int seed) {
        if (t < 0.0 || t >= LASTS) {
            return;
        }
        double wide = Math.sqrt(1.0 - FindRules.CONE * FindRules.CONE) / FindRules.CONE;
        double big = 0.72 + 0.28 * power;
        dust(sink, x, y, z, ux, uy, uz, wide * big, t, time, seed);
        for (int i = 0; i < 4; i++) {
            double age = t - i * 1.7;
            if (age <= 0.0) {
                continue;
            }
            double u = age / (RUN + 2.0 * i);
            if (u >= 1.0) {
                continue;
            }
            double far = 0.35 + (FindRules.BLAST - 0.6 * i) * Matter.ease(u);
            double fade = 1.0 - Matter.smooth((u - 0.45) / 0.55);
            FORCE.front(sink, x + ux * far, y + uy * far, z + uz * far, ux, uy, uz, 0.22 + far * wide * big * 0.92, 0.30 + 0.62 * Matter.ease(u) * big, -0.75, (0.95 - 0.13 * i) * fade, time, seed + 3 * i);
        }
        double[] w = new double[6];
        FireMesh.basis(ux, uy, uz, w);
        int n = Matter.count(26, 10);
        for (int i = 0; i < n; i++) {
            double life = 7.0 + 6.0 * Matter.rnd(seed, 60 + i);
            double u = (t - 1.5 * Matter.rnd(seed, 80 + i)) / life;
            if (u <= 0.0 || u >= 1.0) {
                continue;
            }
            double a = i * Matter.GOLDEN;
            double side = wide * big * Math.sqrt(Matter.rnd(seed, 100 + i));
            double dx = ux + (w[0] * Math.cos(a) + w[3] * Math.sin(a)) * side;
            double dy = uy + (w[1] * Math.cos(a) + w[4] * Math.sin(a)) * side;
            double dz = uz + (w[2] * Math.cos(a) + w[5] * Math.sin(a)) * side;
            double reach = FindRules.BLAST * (0.7 + 0.5 * Matter.rnd(seed, 120 + i));
            double head = reach * Matter.ease(u);
            double tail = Math.max(0.15, head - 1.5 * (1.0 - u) - 0.2);
            FORCE.streak(sink, x + dx * tail, y + dy * tail, z + dz * tail, x + dx * head, y + dy * head, z + dz * head, 0.11 * (1.0 - 0.5 * u), 7.0 - 2.0 * u, 0.95 * (1.0 - Matter.smooth((u - 0.6) / 0.4)));
        }
        double flash = 1.0 - t / 5.0;
        if (flash > 0.0) {
            FORCE.flare(sink, x + ux * 0.4, y + uy * 0.4, z + uz * 0.4, 1.05 * big * (0.6 + 0.4 * flash), 7.8, 0.95 * flash);
        }
    }

    /** The Seastone Cuffs shutting on somebody at (x, y, z): a few glints of the sea's stone thrown off the two wrists. */
    public static void snap(FireMesh.Sink sink, double x, double y, double z, double t, int seed) {
        if (t < 0.0 || t >= SNAPS) {
            return;
        }
        double fade = 1.0 - Matter.smooth(t / SNAPS);
        FORCE.sparks(sink, x, y, z, Matter.count(12, 5), 1.0, 0.6, t, SNAPS, 0.07, seed);
        FORCE.flare(sink, x, y, z, 0.42 * (0.7 + 0.3 * fade), 6.0, 0.5 * fade * fade);
    }

    /** What the blast drives before it: pale dust in torn billows that opens out along its line and thins. */
    private static void dust(FireMesh.Sink sink, double x, double y, double z, double ux, double uy, double uz, double wide, double t, double time, int seed) {
        double[] w = new double[6];
        FireMesh.basis(ux, uy, uz, w);
        int n = Matter.count(9, 4);
        for (int i = 0; i < n; i++) {
            double k = (i + 0.5) / n;
            double u = Matter.clamp((t - 1.0 - 3.0 * k) / (LASTS - 5.0));
            if (u <= 0.0) {
                continue;
            }
            double a = i * Matter.GOLDEN + 6.0 * Matter.rnd(seed, 3);
            double far = FindRules.BLAST * (0.22 + 0.72 * k) * Matter.ease(Matter.clamp(u * 2.2)) + 0.5;
            double off = far * wide * (0.35 + 0.5 * Matter.rnd(seed, 140 + i));
            double gone = Matter.clamp((u - 0.25) / 0.7);
            DUST.billow(sink, x + ux * far + (w[0] * Math.cos(a) + w[3] * Math.sin(a)) * off, y + uy * far + (w[1] * Math.cos(a) + w[4] * Math.sin(a)) * off + 0.5 * u,
                z + uz * far + (w[2] * Math.cos(a) + w[5] * Math.sin(a)) * off, (0.35 + 0.55 * k) * (0.6 + 0.8 * Matter.ease(Matter.clamp(u * 1.6))), 1.2 + 1.8 * k, 0.0,
                0.42 * Matter.smooth(u * 10.0) * (1.0 - Matter.smooth(gone)), gone, time * 0.8, seed + 160 + i);
        }
    }
}
