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
package com.hexhaki.piece.boss;

import com.hexhaki.piece.dragon.FireMesh;

/**
 * 5.6.7: how the Kraken's bubbles and ink look (client/boss/KrakenFx draws them in the world, tools/preview/KrakenShots off it): a
 * bubble is a clear shell with a bright rim over a deeper sea-blue skin, a sheen and a glint, swelling as it is blown and wobbling as it
 * drifts. 6.6.0: its ink (boss/KrakenInk) is a churning violet-black jet thrown up from its beak into a dark cloud high over the sea, and
 * a column as wide as it hurts pouring slowly down out of the cloud, its shadow on the sea below. Positions from the view (blocks). Pure.
 */
public final class KrakenArt {
    private KrakenArt() {
    }

    /** One bubble at (x, y, z), {@code age} ticks old. */
    public static void bubble(FireMesh.Sink sink, double x, double y, double z, double age, int seed) {
        double grow = Math.min(1.0, age / 6.0);
        double r = BossRules.BUBBLE_RADIUS * grow * (1.0 + 0.07 * Math.sin(age * 0.55 + seed) + 0.04 * Math.sin(age * 1.3 + seed * 0.7));
        double bob = 0.12 * Math.sin(age * 0.3 + seed);
        FireMesh.shell(sink, x, y + bob, z, r * 0.86, 0x2E7FB8, 0.10, 0.32); // its sea-blue depth
        FireMesh.shell(sink, x, y + bob, z, r, 0xD8F4FF, 0.05, 0.7); // its clear skin, bright at its rim
        FireMesh.shell(sink, x - r * 0.34, y + bob + r * 0.42, z - r * 0.2, r * 0.2, 0xFFFFFF, 0.8, 0.0); // its sheen
        FireMesh.shell(sink, x + r * 0.3, y + bob - r * 0.35, z + r * 0.25, r * 0.09, 0xFFFFFF, 0.5, 0.0);
    }

    /**
     * 6.6.0: its jet (boss/KrakenInk) from its ink socket (sx, sy, sz) thrown up over to its cloud (cx, cy, cz): a churning violet-black
     * curve, up and out of the beak, over and down into the cloud, drawn from {@code from} to {@code reach} of its way (0 to 1: its front
     * climbing, then its tail leaving the beak), drops of ink falling off it.
     */
    public static void jet(FireMesh.Sink sink, double sx, double sy, double sz, double cx, double cy, double cz, double from, double reach,
                           double seconds, int seed) {
        if (reach - from < 0.01) {
            return;
        }
        double mx = sx + (cx - sx) * 0.3;
        double my = Math.max(sy, cy) + 9.0;
        double mz = sz + (cz - sz) * 0.3;
        int n = 16;
        double px = 0.0;
        double py = 0.0;
        double pz = 0.0;
        for (int k = 0; k <= n; k++) {
            double u = from + (reach - from) * k / n;
            double a = (1.0 - u) * (1.0 - u);
            double b = 2.0 * u * (1.0 - u);
            double c = u * u;
            double x = sx * a + mx * b + cx * c;
            double y = sy * a + my * b + cy * c;
            double z = sz * a + mz * b + cz * c;
            if (k > 0) {
                double r0 = 0.55 + 0.6 * (from + (reach - from) * (k - 1) / n);
                double r1 = 0.55 + 0.6 * u;
                FireMesh.tube(sink, px, py, pz, x, y, z, r0, r1, 0x0E0714, 0x1D1029, 0x5A2E86, 0.22, 0.95, 0.3, seconds * 20.0, seed + k);
                FireMesh.tube(sink, px, py, pz, x, y, z, r0 * 1.7, r1 * 1.7, 0x241434, 0x2E1B40, 0x3E2558, 0.1, 0.3, 0.45, seconds * 26.0,
                    seed + 7 + k);
                if (FireMesh.rand(seed + k, (int) (seconds * 8.0)) < 0.5) {
                    double f = (seconds * 3.0 + k * 0.37) % 1.0;
                    FireMesh.shell(sink, x, y - 0.8 - f * 3.0, z, 0.22 + 0.1 * f, 0x120A1C, 0.85 * (1.0 - f), 0.5 * (1.0 - f));
                }
            }
            px = x;
            py = y;
            pz = z;
        }
        // its front: a churning head of ink while it climbs
        if (reach < 1.0) {
            FireMesh.shell(sink, px, py, pz, 1.4 + 0.2 * Math.sin(seconds * 11.0), 0x1A0F26, 0.7, 0.3);
        }
    }

    /**
     * 6.6.0: its cloud of ink over the sea at (x, y, z), {@code share} of it there (boss/KrakenInk.cloud): dark swirling masses turning
     * slowly round a black heart, a violet sheen round its rim.
     */
    public static void cloud(FireMesh.Sink sink, double x, double y, double z, double share, double seconds, int seed) {
        if (share < 0.01) {
            return;
        }
        double wide = KrakenInk.RADIUS * 4.2 * (0.35 + 0.65 * share);
        FireMesh.shell(sink, x, y + wide * 0.05, z, wide * 0.5, 0x0C0612, 0.92 * share, 0.45 * share);
        for (int k = 0; k < 14; k++) {
            boolean outer = k >= 6;
            double a = k * 2.39996 + seconds * (outer ? 0.22 : 0.4) * (k % 2 == 0 ? 1.0 : 0.8) + FireMesh.rand(seed + k, 3);
            double out = wide * (outer ? 0.62 + 0.25 * FireMesh.rand(seed + k, 4) : 0.28 + 0.2 * FireMesh.rand(seed + k, 4));
            double r = wide * (outer ? 0.26 + 0.1 * FireMesh.rand(seed + k, 5) : 0.34 + 0.1 * FireMesh.rand(seed + k, 5))
                * (1.0 + 0.08 * Math.sin(seconds * 2.0 + k));
            double up = (FireMesh.rand(seed + k, 6) - 0.4) * wide * (outer ? 0.16 : 0.3);
            FireMesh.shell(sink, x + Math.cos(a) * out, y + up, z + Math.sin(a) * out, r, k % 3 == 0 ? 0x2A173C : 0x180D22,
                (outer ? 0.6 : 0.78) * share, 0.25 * share);
        }
        // its underside churning round where the column leaves it, a violet sheen at its rim
        FireMesh.ring(sink, x, y - wide * 0.2, z, 0.0, 1.0, 0.0, wide * 0.55, wide * 0.5, -wide * 0.1, 0x3E2558, 0.4 * share);
        FireMesh.ring(sink, x, y - wide * 0.05, z, 0.0, 1.0, 0.0, wide * 1.0, wide * 0.35, -wide * 0.08, 0x5A2E86, 0.3 * share);
    }

    /**
     * 6.6.0: its column pouring straight down from {@code top} to {@code bottom} (heights in the view) at (x, z): a thick churning core
     * in a dark mist, as wide as it hurts (boss/KrakenInk.RADIUS), beads of ink running down it, a rounded front while it falls and a
     * burst of ink and sea about its foot once it pours on the water; {@code lifting}: its last ink falling after the rest, its top rounded.
     */
    public static void column(FireMesh.Sink sink, double x, double top, double z, double bottom, boolean onSea, boolean lifting, double seconds,
                              int seed) {
        double length = top - bottom;
        if (length < 0.05) {
            return;
        }
        double r = KrakenInk.RADIUS;
        FireMesh.tube(sink, x, top, z, x, bottom, z, r * 0.62, r * 0.68, 0x0E0714, 0x1D1029, 0x5A2E86, 0.22, 0.97, 0.22, seconds * 22.0, seed);
        FireMesh.tube(sink, x, top, z, x, bottom, z, r * 0.95, r * 1.02, 0x241434, 0x2E1B40, 0x3E2558, 0.1, 0.34, 0.35, seconds * 28.0, seed + 7);
        // streams of ink twisting down round it as it pours
        for (int k = 0; k < 3; k++) {
            int steps = Math.max(2, Math.min(40, (int) (length / 1.5)));
            double px = 0.0;
            double py = 0.0;
            double pz = 0.0;
            for (int j = 0; j <= steps; j++) {
                double y = top - length * j / steps;
                double a = k * Math.PI * 2.0 / 3.0 + (top - y) * 0.16 + seconds * 2.6;
                double cx = x + Math.cos(a) * r * 0.78;
                double cz = z + Math.sin(a) * r * 0.78;
                if (j > 0) {
                    FireMesh.tube(sink, px, py, pz, cx, y, cz, 0.24, 0.24, 0x3E2558, 0x5A2E86, 0x7A4AA8, 0.3, 0.75, 0.2, seconds * 30.0, seed + 40 + k);
                }
                px = cx;
                py = y;
                pz = cz;
            }
        }
        if (lifting) {
            FireMesh.shell(sink, x, top, z, r * 0.7, 0x150B20, 0.85, 0.4); // its last ink, rounded as it falls after the rest
        }
        for (int k = 0; k < 26; k++) {
            double f = (k * 0.6180339 + seconds * 1.1) % 1.0;
            double y = top - f * length;
            double a = FireMesh.rand(seed + k, 0) * Math.PI * 2.0 + seconds * 0.6;
            double off = r * (0.72 + 0.3 * FireMesh.rand(seed + k, 1));
            FireMesh.shell(sink, x + Math.cos(a) * off, y, z + Math.sin(a) * off, 0.22 + 0.18 * FireMesh.rand(seed + k, 2), 0x120A1C, 0.85, 0.5);
        }
        if (!onSea) {
            FireMesh.shell(sink, x, bottom, z, r * 0.78 + 0.12 * Math.sin(seconds * 9.0), 0x150B20, 0.9, 0.45);
            FireMesh.shell(sink, x, bottom - 0.2, z, r * 0.92, 0x2E1B40, 0.22, 0.1);
            return;
        }
        // it pours on the sea: ink thrown up round its foot, rings of it running out over the water
        for (int k = 0; k < 10; k++) {
            double f = (seconds * 1.7 + k * 0.1) % 1.0;
            double a = k * Math.PI * 2.0 / 10.0 + FireMesh.rand(seed + k, 7);
            double out = r * (0.9 + 0.9 * f);
            FireMesh.shell(sink, x + Math.cos(a) * out, bottom + 0.4 + 1.6 * f * (1.0 - f) * 3.0, z + Math.sin(a) * out, 0.35 * (1.0 - f) + 0.15,
                0x120A1C, 0.85 * (1.0 - f), 0.4 * (1.0 - f));
        }
        for (int k = 0; k < 2; k++) {
            double f = (seconds * 0.9 + k * 0.5) % 1.0;
            FireMesh.ring(sink, x, bottom + 0.05, z, 0.0, 1.0, 0.0, r * (1.0 + 1.4 * f), 0.9, 0.25, 0x1A0F26, 0.7 * (1.0 - f));
        }
        FireMesh.shell(sink, x, bottom + 0.2, z, r * 1.1, 0x1A0F26, 0.55, 0.25);
    }

    /**
     * 6.6.0: its shadow on the sea at (x, y, z) under its cloud, darker the nearer its front ({@code near}, boss/KrakenInk.near): a soft
     * dark pool as wide as the column hurts, a violet ring round it.
     */
    public static void mark(FireMesh.Sink sink, double x, double y, double z, double near, double seconds) {
        double r = KrakenInk.RADIUS;
        double a = 0.12 + 0.4 * near;
        FireMesh.ring(sink, x, y, z, 0.0, 1.0, 0.0, r * 0.5, r, 0.0, 0x0C0612, a);
        FireMesh.ring(sink, x, y, z, 0.0, 1.0, 0.0, r, 0.45, 0.05, 0x5A2E86, (0.25 + 0.35 * near) * (0.8 + 0.2 * Math.sin(seconds * 6.0)));
    }
}
