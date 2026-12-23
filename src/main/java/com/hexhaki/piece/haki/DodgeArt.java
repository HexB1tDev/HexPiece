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

/** The air Visual Haki's dodges move (client/haki/DodgeFx draws it): small and quick, at the body's height, never along the ground. */
public final class DodgeArt {
    /** How long the ring where a shot passed is seen, and the one a body leaves as it goes (ticks). */
    static final double RIPPLE = 6.0;
    static final double GONE = 8.0;
    private static final int AIR = 0xDCEBFF;
    private static final int SHOT = 0xBFD8FF;

    private DodgeArt() {
    }

    /**
     * Where a shot passed ({@code x}, {@code y}, {@code z}), flying the way of {@code yaw} (degrees), {@code t} ticks ago: thin rings of air
     * round its line, opening as it closes behind it, and the line itself a moment longer.
     */
    public static void passed(FireMesh.Sink sink, double x, double y, double z, double yaw, double t) {
        double p = t / RIPPLE;
        if (p < 0.0 || p >= 1.0) {
            return;
        }
        double ux = -Math.sin(Math.toRadians(yaw));
        double uz = Math.cos(Math.toRadians(yaw));
        double gone = (1.0 - p) * (1.0 - p);
        double open = Math.sqrt(p);
        FireMesh.ring(sink, x, y, z, ux, 0.0, uz, 0.07 + 0.34 * open, 0.05 + 0.05 * p, 0.03, SHOT, 0.9 * gone);
        FireMesh.ring(sink, x + ux * 0.4, y, z + uz * 0.4, ux, 0.0, uz, 0.05 + 0.2 * open, 0.04, 0.02, SHOT, 0.65 * gone);
        FireMesh.streak(sink, x + ux * (0.6 + 2.4 * p), y, z + uz * (0.6 + 2.4 * p), ux, 0.0, uz, 1.5, 0.018, SHOT, 0.6 * gone);
    }

    /**
     * The air a body leaves as it goes from ({@code fx}, {@code fy}, {@code fz}) along ({@code gx}, {@code gz}), now at ({@code bx},
     * {@code by}, {@code bz}), {@code t} of {@code ticks} into it: a ring across its way where it stood, and thin streaks drawn after it
     * (none before one's own eyes, {@code own}).
     */
    public static void left(FireMesh.Sink sink, double fx, double fy, double fz, double bx, double by, double bz, double gx, double gz, double t,
                            int ticks, int seed, boolean own) {
        double far = Math.sqrt(gx * gx + gz * gz);
        if (far < 0.1 || t < 0.0) {
            return;
        }
        double ux = gx / far;
        double uz = gz / far;
        double p = t / GONE;
        if (p < 1.0) {
            FireMesh.ring(sink, fx + ux * 0.3, fy + 1.0, fz + uz * 0.3, ux, 0.0, uz, 0.35 + Math.sqrt(p), 0.2 + 0.12 * p, -0.12, AIR,
                0.65 * (1.0 - p) * (1.0 - p));
        }
        double left = 1.0 - Math.min(1.0, t / (ticks + 2.0));
        if (own || left <= 0.0) {
            return;
        }
        for (int k = 0; k < 7; k++) {
            double side = (FireMesh.rand(seed, k * 3 + 1) - 0.5) * 0.9;
            double high = 0.35 + 1.25 * FireMesh.rand(seed, k * 3 + 2);
            double back = 0.5 + 1.1 * FireMesh.rand(seed, k * 3 + 3);
            FireMesh.streak(sink, bx - ux * back - uz * side, by + high, bz - uz * back + ux * side, ux, 0.0, uz, 0.7 + 0.8 * left, 0.02, AIR,
                0.5 * left);
        }
    }
}
