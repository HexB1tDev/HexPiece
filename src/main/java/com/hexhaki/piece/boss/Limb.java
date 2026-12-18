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

/**
 * 6.6.0: a limb of the Kraken's (a lone tentacle or one of its own eight arms) as a line of its bones' places, root to tip: how far a
 * spot is from it across the sea (its height left out: a limb lying on the sea strikes a ship's deck and whoever stands on it). Pure.
 */
public final class Limb {
    /** The bones a lone tentacle strikes with, root to tip. */
    public static final String[] TENTACLE = {"arm_02", "arm_04", "arm_06", "arm_08", "arm_10", "tip"};

    private Limb() {
    }

    /** The bones of the Kraken's own arm {@code arm} (1 to 8) it strikes with, root to tip. */
    public static String[] arm(int arm) {
        String a = String.format("arm_%02d_", arm);
        return new String[] {a + "01", a + "03", a + "05", a + "07", a + "09", a + "10", String.format("tip_%02d", arm)};
    }

    /** How far (x, z) is across from the line through {@code xz} (x0, z0, x1, z1, ...: n points), in blocks. */
    public static double across(double[] xz, int n, double x, double z) {
        double best = Double.MAX_VALUE;
        for (int i = 0; i + 1 < n; i++) {
            double ax = xz[i * 2];
            double az = xz[i * 2 + 1];
            double dx = xz[i * 2 + 2] - ax;
            double dz = xz[i * 2 + 3] - az;
            double l2 = dx * dx + dz * dz;
            double t = l2 < 1.0E-9 ? 0.0 : Math.max(0.0, Math.min(1.0, ((x - ax) * dx + (z - az) * dz) / l2));
            best = Math.min(best, Math.hypot(x - ax - dx * t, z - az - dz * t));
        }
        return n == 1 ? Math.hypot(x - xz[0], z - xz[1]) : best;
    }
}
