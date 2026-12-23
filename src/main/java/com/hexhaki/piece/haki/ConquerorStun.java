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

/**
 * How long the Conqueror's release fells everyone in its radius (pure, tested in {@code LightningTests}). No release hurts anyone: every
 * mob and player it reaches is felled (server/ConquerorRelease), the same for every player. A tap of G fells for {@link #TAP} ticks; a
 * held release (any charge) for {@link #HOLD_MIN} at the shortest hold, growing evenly with the hold (the charge filling,
 * {@link #FILL} ticks, then held full for {@link #RAMP} more) to {@link #HOLD_MAX} ({@link #held}).
 */
public final class ConquerorStun {
    /** A tap (G pressed and let go at once): 5 seconds. */
    public static final int TAP = 100;
    /** A held release at the shortest hold: 10 seconds. */
    public static final int HOLD_MIN = 200;
    /** A held release at the longest hold: 20 seconds. */
    public static final int HOLD_MAX = 400;
    /**
     * The original's charge: it fills in FILL ticks held (its {@code CONQUEROR_FULL_CHARGE_TICKS}: the charge is the ticks held times
     * 0.625), and G held up to TAP_TICKS is a tap ({@code CONQUEROR_TAP_MAX_CHARGE_TICKS}).
     */
    public static final int FILL = 160;
    public static final int TAP_TICKS = 10;
    /** Ticks held at full charge for the most stun. */
    public static final int RAMP = 100;

    private ConquerorStun() {
    }

    /**
     * How far along the longest hold a release is (0..1): {@code power} the original's charge (0..1, at least 0.04), {@code heldAtFull}
     * the ticks G was held after the charge filled (counted only at full charge). 0 at the shortest hold (just past a tap), 1 at the
     * full charge held {@link #RAMP} ticks.
     */
    public static double progress(float power, long heldAtFull) {
        double charge = Math.max(0.0, Math.min(1.0, power));
        double held = charge >= 0.999 ? Math.max(0L, Math.min(RAMP, heldAtFull)) : 0.0;
        double ticks = charge * FILL + held;
        return Math.max(0.0, Math.min(1.0, (ticks - TAP_TICKS) / (FILL + RAMP - TAP_TICKS)));
    }

    /** A held release's stun (ticks): {@link #HOLD_MIN} at the shortest hold to {@link #HOLD_MAX} at the longest. */
    public static int held(float power, long heldAtFull) {
        return (int) Math.round(HOLD_MIN + (HOLD_MAX - HOLD_MIN) * progress(power, heldAtFull));
    }

    /** The animation played for the original's {@code name}: its tap is the stare, every other its own (tools/conqueror_anims.py). */
    public static String animation(String name) {
        return name.equals(TAP_POINT) ? TAP_STARE : name;
    }

    /** 4.2.3: the original's tap clip (a hand thrust forward) and the stare played for it. */
    public static final String TAP_POINT = "conqueror_tap_point";
    public static final String TAP_STARE = "conqueror_tap_stare";

}
