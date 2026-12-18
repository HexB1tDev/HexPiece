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
 * 6.6.0: the Kraken's ink beam, a slow column out of the sky. Its jet (its pack's ink_beam, from its ink socket) is thrown high over the
 * spot its foe stood on when it opened its beak; the ink gathers there in a dark cloud {@link #HIGH} blocks over the sea, then pours
 * straight down as a column {@link #RADIUS} round, its front coming down {@link #FALL} blocks a tick, so a player (and a ship under
 * sail) sees it coming and has time to get out from under it. Once down it pours on the sea for {@link #POUR} ticks, then its last
 * falls away. The spot never follows anyone. Everything here is counted in ticks since its jet left the beak ({@code age}) and in
 * blocks over the sea. Pure: npc/Kraken hurts by it, client/boss/KrakenFx draws it (boss/KrakenArt), BossTests check it.
 */
public final class KrakenInk {
    /** Its cloud's height over the sea (blocks). */
    public static final double HIGH = 40.0;
    /** How fast its front comes down (blocks a tick). */
    public static final double FALL = 0.35;
    /** Ticks its jet takes to reach its cloud, and before its cloud lets the column go. */
    public static final int JET = 10;
    public static final int GATHER = 18;
    /** Ticks it pours on the sea once down, then ticks its last takes to fall away. */
    public static final int POUR = 40;
    public static final int LIFT = 16;
    /** How far round it hurts (blocks from its middle). */
    public static final double RADIUS = 2.6;

    private KrakenInk() {
    }

    /** The tick its front meets the sea. */
    public static int down() {
        return GATHER + (int) Math.ceil(HIGH / FALL);
    }

    /** Its whole life (ticks). */
    public static int life() {
        return down() + POUR + LIFT;
    }

    /** Whether it is still there {@code age} ticks in. */
    public static boolean alive(double age) {
        return age >= 0.0 && age < life();
    }

    /** Its front's height over the sea. */
    public static double bottom(double age) {
        return Math.max(0.0, HIGH - FALL * Math.max(0.0, age - GATHER));
    }

    /** Its top's height over the sea: its cloud, then, at its end, its last ink falling after its front. */
    public static double top(double age) {
        double end = down() + POUR;
        return age <= end ? HIGH : Math.max(0.0, HIGH * (1.0 - (age - end) / LIFT));
    }

    /** Whether it pours (any length between its top and its front). */
    public static boolean pours(double age) {
        return alive(age) && age > GATHER && top(age) - bottom(age) > 0.05;
    }

    /** Whether it has met the sea (it pours on the water). */
    public static boolean onSea(double age) {
        return alive(age) && age >= down();
    }

    /** How much of its cloud there is (0 to 1): it gathers as the jet arrives and thins as its last falls. */
    public static double cloud(double age) {
        if (!alive(age)) {
            return 0.0;
        }
        double in = Math.min(1.0, Math.max(0.0, (age - JET * 0.5) / (GATHER - JET * 0.5)));
        double out = Math.min(1.0, Math.max(0.0, (life() - age) / (double) LIFT));
        return in * in * (3.0 - 2.0 * in) * out;
    }

    /**
     * Whether something {@code up} blocks over the sea and {@code off} blocks from its middle (across) is in it {@code age} ticks in
     * ({@code reach}: the something's own half width).
     */
    public static boolean hits(double age, double up, double off, double reach) {
        if (!pours(age) || off > RADIUS + reach) {
            return false;
        }
        return up >= bottom(age) - reach - 0.4 && up <= top(age) + reach;
    }

    /** The share of its way down its front has come (0 at its cloud, 1 at the sea): how near its shadow on the sea is to whole. */
    public static double near(double age) {
        return 1.0 - bottom(age) / HIGH;
    }
}
