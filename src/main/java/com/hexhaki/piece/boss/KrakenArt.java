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
 * 5.6.7: how the Kraken's bubbles and ink beam look (client/boss/KrakenFx draws them in the world, tools/preview/KrakenShots off it): a
 * bubble is a clear shell with a bright rim over a deeper sea-blue skin, a sheen and a glint, swelling as it is blown and wobbling as it
 * drifts; the ink beam a churning violet-black tube from the open beak in a dark mist, drops of ink running along it, a dark burst where
 * it ends. Positions from the view (blocks). Pure.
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

    /** The ink beam from (ax, ay, az) along the unit way (ux, uy, uz) for {@code length} blocks, {@code seconds} into it. */
    public static void ink(FireMesh.Sink sink, double ax, double ay, double az, double ux, double uy, double uz, double length, double seconds,
                           int seed) {
        double bx = ax + ux * length;
        double by = ay + uy * length;
        double bz = az + uz * length;
        // its core, churning, and the dark mist about it
        FireMesh.tube(sink, ax, ay, az, bx, by, bz, 0.55, 1.5, 0x0E0714, 0x1D1029, 0x5A2E86, 0.22, 0.95, 0.3, seconds * 20.0, seed);
        FireMesh.tube(sink, ax, ay, az, bx, by, bz, 0.95, 2.6, 0x241434, 0x2E1B40, 0x3E2558, 0.1, 0.32, 0.45, seconds * 26.0, seed + 7);
        // drops of ink running along it
        double[] b = new double[6];
        FireMesh.basis(ux, uy, uz, b);
        for (int k = 0; k < 22; k++) {
            double f = (k * 0.6180339 + seconds * 1.6) % 1.0;
            double s = f * length;
            double a = FireMesh.rand(seed + k, 0) * Math.PI * 2.0;
            double off = (0.8 + 1.6 * f) * (0.6 + 0.6 * FireMesh.rand(seed + k, 1));
            double ox = b[0] * Math.cos(a) + b[3] * Math.sin(a);
            double oy = b[1] * Math.cos(a) + b[4] * Math.sin(a);
            double oz = b[2] * Math.cos(a) + b[5] * Math.sin(a);
            FireMesh.shell(sink, ax + ux * s + ox * off, ay + uy * s + oy * off, az + uz * s + oz * off, 0.18 + 0.22 * f, 0x120A1C, 0.85, 0.5);
        }
        // a dark burst where it ends (the sea it meets)
        FireMesh.shell(sink, bx, by, bz, 2.2 + 0.3 * Math.sin(seconds * 9.0), 0x1A0F26, 0.55, 0.2);
    }
}
