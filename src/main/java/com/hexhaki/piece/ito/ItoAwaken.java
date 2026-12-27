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
package com.hexhaki.piece.ito;

/**
 * The Ito fruit's Awakening (M), the numbers the server and every client share. Pure. One key, two blows, each aimed and over in two seconds:
 *
 * <ul>
 *   <li>Without Haki, the breaker: the ground on both sides of the user rears up as a wave of woven string, leans in over them ({@link #REARS})
 *       and comes down where they look, up to {@link #BREAKER_REACH} blocks away, on {@link #CRASH}. It strikes everyone within
 *       {@link #BREAKER_RADIUS}, hardest at its heart, and throws them outward.</li>
 *   <li>With Armament, the sixteen: as many Haki-black lances of thread are wound behind the user, eight to a side like two wings
 *       ({@link #seat}), and thrown two at a time from {@link #WOVEN} on, each pair where the user looks as it leaves. They stand where they
 *       struck; on {@link #BREAKS} they all let go at once.</li>
 * </ul>
 */
public final class ItoAwaken {
    // ------------------------------------------------------------------------------------------------------ the breaker

    public static final double BREAKER_REACH = 18.0;
    /** The nearest it comes down to its user. */
    public static final double BREAKER_LEAST = 5.0;
    public static final double BREAKER_RADIUS = 6.0;
    /** Its heart (blocks): the whole blow there, falling to {@link #BREAKER_EDGE} at its rim. */
    public static final double BREAKER_HEART = 2.5;
    public static final float BREAKER_DAMAGE = 16.0F;
    public static final float BREAKER_EDGE = 8.0F;
    public static final int BREAKER_COOL = 480;
    /** The ticks it leans over its user, comes down, and has all been poured into the spot. */
    public static final int REARS = 7;
    public static final int CRASH = 11;
    public static final int POURED = 22;
    /** How long the crown it throws up shows, and all of it. */
    public static final double SPLASH = 15.0;
    public static final double BREAKER_LIFE = CRASH + Silk.BURST_LIFE;
    /** Its cords, half of them to each side. */
    public static final int CORDS = 12;

    // ------------------------------------------------------------------------------------------------------ the sixteen

    public static final int LANCES = 16;
    /** Eight throws of two, one every {@link #GAP} ticks. */
    public static final int THROWS = LANCES / 2;
    public static final int WOVEN = 13;
    public static final int GAP = 2;
    /** The tick they all let go. */
    public static final int BREAKS = WOVEN + THROWS * GAP + 9;
    public static final double RANGE = 40.0;
    /** Blocks a tick. */
    public static final double SPEED = 4.5;
    public static final double LENGTH = 4.2;
    public static final double WIDE = 0.8;
    /** What a pair does to whoever it goes through, and one lance letting go to whoever is near. */
    public static final float PAIR_DAMAGE = 2.5F;
    public static final float BREAK_DAMAGE = 0.5F;
    /** Lances this near each other let go as one burst. */
    public static final double TOGETHER = 3.5;
    public static final int SIXTEEN_COOL = 900;

    private ItoAwaken() {
    }

    private static double clamp(double v) {
        return Math.max(0.0, Math.min(1.0, v));
    }

    /** How far along the breaker's way its head is {@code age} ticks in: reared up and slowing by {@link #REARS}, down on {@link #CRASH}. */
    public static double head(double age) {
        double up = clamp(age / REARS);
        double fall = clamp((age - REARS) / (CRASH - REARS));
        return 0.56 * (1.0 - (1.0 - up) * (1.0 - up)) + 0.44 * fall * fall;
    }

    /** How far along it its end is: rooted until it has come down, then poured after its head. */
    public static double tail(double age) {
        double u = clamp((age - CRASH) / (POURED - CRASH));
        return u * u * (3.0 - 2.0 * u);
    }

    /**
     * The point {@code s} (0 its root, 1 where it comes down) along cord {@code k}, from its user's feet, into {@code out}: (fx, fz) the flat
     * unit way, {@code far} how far off and {@code ly} how high it comes down. It leaves its user's own way, and the view over their
     * shoulder, clear: no root is nearer than two blocks to the side.
     */
    public static void breaker(int k, double s, double fx, double fz, double far, double ly, double radius, double[] out) {
        double q = 2.0 * k / (CORDS - 1.0) - 1.0;
        double side = Math.signum(q);
        double in = 1.0 - Math.abs(q);
        // a ragged crest: no two cords as high, the ones nearest their user the highest
        double tall = 4.4 + 0.2 * far + 2.4 * in + 0.9 * Math.sin(k * 2.4) + Math.max(0.0, ly);
        double root = side * (2.4 + 3.6 * Math.abs(q));
        double end = q * radius * 0.42;
        double u = 1.0 - s;
        double a = u * u * u;
        double b = 3.0 * u * u * s;
        double c = 3.0 * u * s * s;
        double d = s * s * s;
        double across = a * root + b * root * 1.25 + c * (end + 0.4 * root) + d * end;
        double along = a * (0.6 - 0.9 * in) - b * (1.2 + 1.4 * in) + c * (far * (0.86 + 0.1 * Math.sin(k * 1.7))) + d * far;
        double up = -0.3 * a + b * tall * 1.1 + c * tall * 1.25 + d * ly;
        out[0] = fx * along - fz * across;
        out[1] = up;
        out[2] = fz * along + fx * across;
    }

    /** What the breaker does {@code off} blocks from its heart. */
    public static float breakerDamage(double off) {
        double u = clamp((off - BREAKER_HEART) / (BREAKER_RADIUS - BREAKER_HEART));
        return (float) (BREAKER_DAMAGE + (BREAKER_EDGE - BREAKER_DAMAGE) * u);
    }

    /** The tick lance {@code k} is thrown on: two at a time, one off each wing, the highest first. */
    public static int leaves(int k) {
        return WOVEN + GAP * (THROWS - 1 - k / 2);
    }

    /** How far lance {@code k} is wound {@code age} ticks in: the lowest begin, every one of them whole before the first is thrown. */
    public static double wound(int k, double age) {
        double u = clamp((age - 1.0 - 0.75 * (k / 2)) / 5.0);
        return 1.0 - (1.0 - u) * (1.0 - u);
    }

    /**
     * Where lance {@code k}'s point waits, from its user's feet, into {@code out}: even ones on the right wing, odd ones on the left, from
     * beside the hip up to over the shoulder; (fx, fz) the flat unit way they face.
     */
    public static void seat(int k, double fx, double fz, double[] out) {
        int row = k / 2;
        double lift = Math.toRadians(-10.0 + 12.5 * row);
        double off = 2.75 + 0.07 * row;
        double across = (k % 2 == 0 ? 1.0 : -1.0) * (0.55 + Math.cos(lift) * off);
        double up = 1.45 + Math.sin(lift) * off;
        double along = 1.1 - 0.16 * row;
        out[0] = fx * along - fz * across;
        out[1] = up;
        out[2] = fz * along + fx * across;
    }

    /** How far ahead of their user's eye the waiting lances' ways meet. */
    public static final double MEET = 15.0;

    /** How far {@code n} lances letting go together reach. */
    public static double breakRadius(int n) {
        return 2.2 + 0.15 * n;
    }

    /** How long a lance flies {@code far} blocks (ticks). */
    public static int flight(double far) {
        return Math.max(1, (int) Math.ceil(far / SPEED));
    }
}
