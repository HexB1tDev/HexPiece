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
package com.hexhaki.piece.phoenix;

/**
 * 6.1.5: the phoenix's flight, an elytra's taken loosely rather than creative flight: momentum, the heading swinging quickly toward the
 * look (it banks into the turn, client/phoenix/PhoenixFx), flapping (forward held) driving it up to its cruise and the sprint to its
 * surge, a dive building speed and a climb spending it. Let go of forward and it glides on what it has, slowly bleeding speed, and
 * the sneak key flares the wings into an air brake; slow enough, it hangs in the air as before (the game's flight) to aim its moves.
 * The winged human (the half-form, PhoenixMoves.fly) flies the same way at {@link #HALF} of the bird's speeds. The fastest Zoan: quicker
 * and lighter than the Itsumade's (itsumade/ItsuFlight). Pure: client/phoenix/PhoenixWingsClient applies it.
 */
public final class PhoenixFlight {
    /** Blocks a tick (the bird's): flapping, the sprint's surge, the most a dive reaches, the least it keeps while flown. */
    public static final double CRUISE = 0.95;
    public static final double SURGE = 1.65;
    public static final double MOST = 2.2;
    public static final double LEAST = 0.35;
    /** The winged human's share of the bird's speeds. */
    public static final double HALF = 0.75;
    /** How fast flapping brings it up to what it drives at (a share of the gap a tick), with the sprint. */
    public static final double ACCEL = 0.12;
    public static final double SURGE_ACCEL = 0.15;
    /** Blocks a tick gained in a straight dive, spent in a straight climb, a tick (by the sine of the pitch). */
    public static final double DIVE = 0.09;
    public static final double CLIMB = 0.06;
    /** The share of the speed over what it drives at lost a tick; kept a tick gliding; kept a tick braking (sneak). */
    public static final double DRAG = 0.04;
    public static final double GLIDE = 0.985;
    public static final double BRAKE = 0.84;
    /** Under this (blocks a tick) a glide gives way to hanging in the air. */
    public static final double HANG = 0.22;
    /** The share of the way the heading swings toward the look a tick (agile: a quarter turn in about five ticks). */
    public static final double TURN = 0.22;

    private PhoenixFlight() {
    }

    /**
     * The speed a tick on from {@code speed} (in the bird's scale: multiply by {@link #HALF} for the winged human), flapping or gliding,
     * sprinting, braking, its heading {@code down} (the sine of the pitch below level: 1 straight down, -1 straight up). 0: it hangs.
     */
    public static double speed(double speed, boolean flapping, boolean surge, boolean braking, double down) {
        double s = speed;
        if (flapping) {
            double want = surge ? SURGE : CRUISE;
            s = Math.max(LEAST, s);
            s += s < want ? (want - s) * (surge ? SURGE_ACCEL : ACCEL) : -(s - want) * DRAG;
        } else {
            s *= braking ? BRAKE : GLIDE;
        }
        s += down > 0.0 ? DIVE * down : CLIMB * down;
        if (!flapping && s < HANG) {
            return 0.0;
        }
        return Math.max(flapping ? LEAST : 0.0, Math.min(MOST, s));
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
