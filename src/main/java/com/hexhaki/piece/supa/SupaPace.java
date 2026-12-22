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
package com.hexhaki.piece.supa;

/**
 * How a body moves in the Supa Supa no Mi's moves (pure; the server places the blades by it, server/SupaMoves, and the user's own client
 * carries the body by it, client/supa/SupaFx): a dash that gathers, drives and settles instead of starting and stopping dead, and Atomic
 * Spurt's skating, where the body has weight: it takes time to turn and to stop.
 */
public final class SupaPace {
    private SupaPace() {
    }

    /** Spiral Hollow: the drills drawn back this long, then this fast (blocks a tick, on average). */
    public static final int DRILL_WIND = 3;
    public static final double DRILL_SPEED = 1.45;
    /** Sparkling Daisy: as short a breath, far faster. */
    public static final int DAISY_WIND = 2;
    public static final double DAISY_SPEED = 2.0;

    /** How long a dash of {@code blocks} takes, its gathering counted (ticks). */
    public static int ticks(double blocks, double speed, int wind) {
        return wind + Math.max(4, (int) Math.ceil(blocks / speed));
    }

    /** How far along its way a dash is at {@code tick} (0 to 1). */
    public static double at(double tick, int wind, int ticks) {
        double u = Math.max(0.0, Math.min(1.0, (tick - wind) / Math.max(1.0, ticks - wind)));
        return 0.45 * u + 0.55 * u * u * (3.0 - 2.0 * u);
    }

    /** The tick at which a dash is {@code part} (0 to 1) of its way along. */
    public static int when(double part, int wind, int ticks) {
        for (int k = 0; k <= ticks; k++) {
            if (at(k, wind, ticks) >= part) {
                return k;
            }
        }
        return ticks;
    }

    /** Atomic Spurt: its top speed (blocks a tick; a sprint is 0.28), and how fast the blades bite on the ground and in the air. */
    public static final double SKATE_SPEED = 0.66;
    static final double BITE = 0.15;
    static final double BITE_AIR = 0.045;
    static final double GLIDE = 0.968;

    /**
     * One tick of skating: the level velocity ({@code vx}, {@code vz}) turned toward the way asked for ({@code wx}, {@code wz}: no longer
     * than 1; 0 none: the body glides on) into {@code out}.
     */
    public static void skate(double vx, double vz, double wx, double wz, boolean ground, double[] out) {
        double asked = Math.sqrt(wx * wx + wz * wz);
        if (asked < 0.01) {
            double keep = ground ? GLIDE : 0.99;
            out[0] = vx * keep;
            out[1] = vz * keep;
            return;
        }
        double most = Math.min(1.0, asked) / asked * SKATE_SPEED;
        double bite = ground ? BITE : BITE_AIR;
        out[0] = vx + (wx * most - vx) * bite;
        out[1] = vz + (wz * most - vz) * bite;
    }
}
