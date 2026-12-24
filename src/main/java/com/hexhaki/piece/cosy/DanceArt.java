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
package com.hexhaki.piece.cosy;

import com.hexhaki.piece.dance.DanceGame;
import com.hexhaki.piece.dance.DanceMove;
import com.hexhaki.piece.dragon.FireMesh;
import com.hexhaki.piece.npc.KissArt;

/**
 * What floats about a couple as they dance (pure, in the air round them, y up, the middle between their feet at nothing): warm motes of
 * light going slowly up and round, now and then a note of the tune, petals thrown up by a step taken just right, hearts when they are close.
 */
public final class DanceArt {
    static final int MOTES = 18;
    static final double MOTE = 130.0;
    static final int PETALS = 11;
    static final double PETAL = 40.0;
    static final double HEART = 46.0;
    private static final int[] WARM = {0xFFE1A0, 0xFFC3D2, 0xFFF1D0, 0xE6C8FF};
    private static final int[] BLOOM = {0xFF9DB6, 0xFFC4D3, 0xF7799A, 0xFFE3EA};

    private DanceArt() {
    }

    /**
     * Draws them {@code time} ticks into the dance ({@code over}: ticks since it ended, negative while it lasts), {@code k} of the way in
     * {@code move} and {@code age} ticks into it; {@code right}: ticks since a step just right (negative: none), {@code loved}: since the
     * partner's favourite one; seen from {@code eye}.
     */
    public static void draw(FireMesh.Sink to, double time, DanceMove move, double age, double k, double right, double loved, double[] eye, int seed) {
        double in = CosyScene.smooth(time / 60.0);
        for (int i = 0; i < MOTES; i++) {
            double life = time / MOTE + FireMesh.rand(seed, i);
            int round = seed + (int) Math.floor(life) * 31 + i * 7;
            double at = life - Math.floor(life);
            double way = 6.283 * FireMesh.rand(round, 1) + at * (0.9 + 0.5 * FireMesh.rand(round, 2));
            double far = 0.85 + 0.85 * FireMesh.rand(round, 3);
            double high = 0.25 + 0.7 * FireMesh.rand(round, 4) + 1.5 * at;
            double glow = Math.sin(Math.PI * at) * (0.75 + 0.25 * Math.sin(time * 0.2 + i * 2.1)) * in;
            mote(to, far * Math.cos(way), high + 0.04 * Math.sin(time * 0.07 + i), far * Math.sin(way), 0.022 + 0.022 * FireMesh.rand(round, 5), WARM[i & 3], glow, eye);
        }
        for (int i = 0; i < 3; i++) {
            double life = time / 84.0 + i / 3.0;
            int round = seed + (int) Math.floor(life) * 17 + i * 5;
            double at = life - Math.floor(life);
            double way = 6.283 * FireMesh.rand(round, 1) + at * 0.8;
            double x = 1.05 * Math.cos(way);
            double z = 1.05 * Math.sin(way);
            double grown = CosyScene.smooth(at / 0.15) * (1.0 - CosyScene.smooth((at - 0.7) / 0.3)) * in;
            CosyArt.note(to, x, 1.25 + 0.95 * at, z, 0.034 * grown, Math.atan2(x - eye[0], z - eye[2]), 0.25 * Math.sin(time * 0.12 + i), 0xFFF0C0, FireMesh.rand(round, 2) > 0.5);
        }
        if (right >= 0.0 && right < PETAL) {
            petals(to, right, seed + (int) Math.floor(time - right));
        }
        if (loved >= 0.0) {
            hearts(to, loved, 7, 3.0, 1.55, 0.5, eye, seed + 3);
        }
        if (move == DanceMove.CLOSE) {
            hearts(to, age - 14.0, 12, 11.0, 1.72, 0.22, eye, seed + 5);
        } else if (move == DanceMove.FINALE) {
            hearts(to, age - 38.0, 9, 5.0, 1.42, 0.34, eye, seed + 9);
        }
    }

    /** Hearts one after the other from {@code high} up, {@code wide} about the two of them. */
    private static void hearts(FireMesh.Sink to, double t, int count, double every, double high, double wide, double[] eye, int seed) {
        for (int i = 0; i < count; i++) {
            double at = (t - i * every) / HEART;
            if (at <= 0.0 || at >= 1.0) {
                continue;
            }
            double way = 6.283 * FireMesh.rand(seed, i * 3);
            double far = wide * (0.5 + 0.6 * at);
            double x = far * Math.cos(way) + 0.04 * Math.sin(at * 9.0 + i);
            double z = far * Math.sin(way);
            double y = high + (0.55 + 0.25 * FireMesh.rand(seed, i * 3 + 1)) * (1.0 - (1.0 - at) * (1.0 - at));
            double grown = CosyScene.smooth(at / 0.2) * (1.0 - CosyScene.smooth((at - 0.6) / 0.4));
            KissArt.heart(to, x, y, z, (0.06 + 0.03 * FireMesh.rand(seed, i * 3 + 2)) * grown, Math.atan2(x - eye[0], z - eye[2]) + 0.4 * Math.sin(1.0 + at * 5.0),
                0.2 * Math.sin(at * 9.0 + i), 1.0);
        }
    }

    /** A handful of petals thrown up round them, turning over as they come down; gone before the ground. */
    private static void petals(FireMesh.Sink to, double t, int seed) {
        double at = t / PETAL;
        for (int i = 0; i < PETALS; i++) {
            double way = 6.283 * (i + FireMesh.rand(seed, i)) / PETALS;
            double far = 0.45 + (0.55 + 0.4 * FireMesh.rand(seed, i + 20)) * (1.0 - (1.0 - at) * (1.0 - at));
            double y = 1.25 + 0.75 * Math.sin(Math.min(1.0, at * 1.9) * Math.PI / 2.0) - 1.1 * at * at + 0.1 * FireMesh.rand(seed, i + 40);
            double size = 0.045 * CosyScene.smooth(at / 0.12) * (1.0 - CosyScene.smooth((at - 0.7) / 0.3));
            petal(to, far * Math.cos(way), y, far * Math.sin(way), size, way + t * 0.11, t * 0.17 + i, BLOOM[i & 3]);
        }
    }

    /** One petal: two halves folded along its middle. */
    private static void petal(FireMesh.Sink to, double x, double y, double z, double size, double yaw, double tip, int rgb) {
        double ax = Math.cos(yaw) * size;
        double az = Math.sin(yaw) * size;
        double bx = -Math.sin(yaw) * Math.cos(tip) * size * 0.7;
        double by = Math.sin(tip) * size * 0.7;
        double bz = Math.cos(yaw) * Math.cos(tip) * size * 0.7;
        double lift = size * 0.35 * Math.cos(tip);
        int light = 0xF0000000 | rgb;
        int deep = 0xF0000000 | FireMesh.mix(rgb, 0xC2506E, 0.35) & 0xFFFFFF;
        FireMesh.quad(to, x - ax, y, z - az, deep, x + bx, y + by + lift, z + bz, light, x + ax, y, z + az, light, x, y, z, deep);
        FireMesh.quad(to, x - ax, y, z - az, deep, x, y, z, deep, x + ax, y, z + az, light, x - bx, y - by + lift, z - bz, light);
    }

    /** A small light, bright in its middle and soft at its edge, turned to the eye. */
    private static void mote(FireMesh.Sink to, double x, double y, double z, double size, int rgb, double alpha, double[] eye) {
        if (alpha < 0.03) {
            return;
        }
        double dx = eye[0] - x;
        double dy = eye[1] - y;
        double dz = eye[2] - z;
        double flat = Math.max(1.0E-4, Math.hypot(dx, dz));
        double all = Math.max(1.0E-4, Math.sqrt(flat * flat + dy * dy));
        double rx = -dz / flat;
        double rz = dx / flat;
        double ux = -dx * dy / (flat * all);
        double uy = flat / all;
        double uz = -dz * dy / (flat * all);
        for (int ring = 0; ring < 2; ring++) {
            double s = ring == 0 ? size * 2.6 : size;
            int mid = FireMesh.argb((ring == 0 ? 0.35 : 0.95) * alpha, ring == 0 ? rgb : FireMesh.mix(rgb, 0xFFFFFF, 0.6) & 0xFFFFFF);
            int rim = FireMesh.argb(0.0, rgb);
            for (int i = 0; i < 6; i += 2) {
                double[] p = new double[9];
                for (int j = 0; j < 3; j++) {
                    double a = (i + j) * Math.PI / 3.0;
                    p[j * 3] = x + s * (rx * Math.cos(a) + ux * Math.sin(a));
                    p[j * 3 + 1] = y + s * uy * Math.sin(a);
                    p[j * 3 + 2] = z + s * (rz * Math.cos(a) + uz * Math.sin(a));
                }
                FireMesh.quad(to, x, y, z, mid, p[0], p[1], p[2], rim, p[3], p[4], p[5], rim, p[6], p[7], p[8], rim);
            }
        }
    }

    /** Whether {@code what} throws petals. */
    public static boolean blooms(DanceGame.Event what) {
        return what == DanceGame.Event.PERFECT || what == DanceGame.Event.LANDED || what == DanceGame.Event.FAVOURITE;
    }
}
