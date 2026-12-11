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
package com.hexhaki.piece.wanted;

/**
 * 4.5.2: the wanted poster seagull's flight (pure, the server and every client follow it from the same seed): it comes in from
 * {@link #FROM} blocks off, high, gliding down to pass {@link #OVER} blocks over the player at {@link #DROP} ticks, lets the poster go
 * there, and flies on, climbing, fading out over its last {@link #FADE} ticks ("then disappears"). Its way across is the seed's; it
 * flaps, glides over the player, flaps again. Positions are blocks from the player's feet (it keeps over them as they move).
 */
public final class GullFlight {
    private GullFlight() {
    }

    public static final int FLIGHT = 100;
    public static final int DROP = 50;
    public static final int FADE = 14;
    public static final double OVER = 7.5;
    public static final double FROM = 30.0;
    /** Blocks a tick along its way (about twelve a second, a gull's cruise). */
    public static final double SPEED = FROM / DROP;

    /** Where it is at {@code t} ticks: {x, height, z} from the player's feet, its heading (radians, the way it flies) and its tilt. */
    public static double[] at(double t, long seed) {
        double heading = heading(seed);
        double s = (t - DROP) * SPEED;
        double side = 0.9 * Math.sin(t * 0.11 + (seed & 7));
        double height = OVER + 0.0039 * (t - DROP) * (t - DROP) + 0.05 * Math.max(0.0, t - DROP);
        double fx = Math.cos(heading);
        double fz = Math.sin(heading);
        double x = fx * s - fz * side;
        double z = fz * s + fx * side;
        // it banks into its sway
        double bank = -0.35 * Math.cos(t * 0.11 + (seed & 7));
        return new double[] {x, height, z, heading, bank};
    }

    /** The way it crosses the sky (radians), the seed's. */
    public static double heading(long seed) {
        long h = seed * 0x9E3779B97F4A7C15L;
        return ((h >>> 11) & 0xFFFF) / 65536.0 * Math.PI * 2.0;
    }

    /** Its wings' beat at {@code t}: -1 to 1 (0 held level); it glides (wings held a little up) from 30 to 64. */
    public static double flap(double t) {
        if (t >= 30 && t <= 64) {
            return 0.25;
        }
        return Math.sin(t * 0.95);
    }

    /** How solid it is: fading in over its first ticks, out over its last {@link #FADE}. */
    public static double alpha(double t) {
        if (t < 0 || t > FLIGHT) {
            return 0.0;
        }
        return Math.min(1.0, Math.min(t / 6.0, (FLIGHT - t) / FADE));
    }

    /** Whether it still holds the poster in its beak. */
    public static boolean holding(double t) {
        return t < DROP;
    }
}
