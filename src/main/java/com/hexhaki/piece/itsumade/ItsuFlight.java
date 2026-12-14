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
package com.hexhaki.piece.itsumade;

/**
 * 6.1.4: the Itsumade's flight, a heavy predator of the sky rather than creative flight. Held forward it flies along a heading that
 * swings round toward the look in wide arcs ({@link #TURN}): it cruises at {@link #CRUISE}, surges to {@link #SURGE} sprinting, gains
 * speed diving ({@link #DIVE} a tick at a straight dive) up to {@link #MOST}, and spends it climbing ({@link #CLIMB}); over what it is
 * driving at, drag pulls it back ({@link #DRAG}); let go of forward, it slows ({@link #COAST} kept a tick) and hangs in the air as
 * before (the game's flight). Pure: client/itsumade/ItsuFlightClient applies it to one's own player, the tests check its curve.
 */
public final class ItsuFlight {
    /** Blocks a tick: the cruise, the sprint's surge, the most a dive reaches, the least it keeps while driven. */
    public static final double CRUISE = 0.8;
    public static final double SURGE = 1.5;
    public static final double MOST = 2.0;
    public static final double LEAST = 0.3;
    /** How fast it comes up to what it is driving at (a share of the gap a tick), with the sprint. */
    public static final double ACCEL = 0.1;
    public static final double SURGE_ACCEL = 0.12;
    /** Blocks a tick gained a tick in a straight dive, spent in a straight climb (by the sine of the pitch). */
    public static final double DIVE = 0.07;
    public static final double CLIMB = 0.045;
    /** The share of the speed over what it drives at lost a tick, and of all of it kept a tick once forward is let go. */
    public static final double DRAG = 0.03;
    public static final double COAST = 0.86;
    /** The share of the way the heading swings toward the look a tick (heavy: a quarter turn takes about eight ticks). */
    public static final double TURN = 0.13;

    private ItsuFlight() {
    }

    /**
     * The speed a tick on from {@code speed} (blocks a tick), driven forward or not, sprinting or not, its heading {@code down} (the
     * sine of the pitch below level: 1 straight down, -1 straight up).
     */
    public static double speed(double speed, boolean forward, boolean surge, double down) {
        if (!forward) {
            return speed * COAST;
        }
        double want = surge ? SURGE : CRUISE;
        double s = Math.max(LEAST, speed);
        if (s < want) {
            s += (want - s) * (surge ? SURGE_ACCEL : ACCEL);
        } else {
            s -= (s - want) * DRAG;
        }
        s += down > 0.0 ? DIVE * down : CLIMB * down;
        return Math.max(LEAST, Math.min(MOST, s));
    }

    /** The heading (unit, in {@code h}) swung {@link #TURN} of the way toward the look ({@code lx, ly, lz}, unit), kept unit. */
    public static void heading(double[] h, double lx, double ly, double lz) {
        double x = h[0] + (lx - h[0]) * TURN;
        double y = h[1] + (ly - h[1]) * TURN;
        double z = h[2] + (lz - h[2]) * TURN;
        double l = Math.sqrt(x * x + y * y + z * z);
        if (l < 1.0E-6) {
            h[0] = lx;
            h[1] = ly;
            h[2] = lz;
            return;
        }
        h[0] = x / l;
        h[1] = y / l;
        h[2] = z / l;
    }
}
