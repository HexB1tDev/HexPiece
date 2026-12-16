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
package com.hexhaki.piece.style;

/**
 * The shared combat-action state's rules (pure; server/CombatActions keeps the state). A player's two presets act through one body: a
 * fighting-style move and a Devil Fruit move never run at once, however the keys reached them (R's preset, the secondary-preset key, two
 * keys held together). Each preset's own moves keep their own rules (cooldowns, recharges, energy, each kit's own busy state); this only
 * decides when the other preset may start something:
 * <ul>
 *   <li>a style move lets the fruit act once it reaches its transition point ({@link #transition}): its last blow's active frames plus
 *       that blow's recovery ({@link #recovery}: a quick jab hands over at once, a finisher holds on), never before the move's own cancel
 *       point, never past its end; a held style key (a charge) never hands over until it is let go;</li>
 *   <li>a fruit move lets the style act once its startup has passed ({@link #FRUIT_STARTUP} ticks after the press) and no fruit key is
 *       held (a charge); a hold older than {@link #HOLD_MOST} ticks no longer counts (a release lost on the way never locks the style for
 *       good).</li>
 * </ul>
 * A release is never refused (a held move always gets its release), and switching presets resets nothing: no cooldown, energy or
 * recovery is given back.
 */
public final class ActionGate {
    /** Ticks after a blow's active frames before the other preset may start, by weight: LIGHT, MEDIUM, HEAVY, FINISHER. */
    static final int[] RECOVERY = {2, 4, 8, 12};
    /** Ticks after a fruit move's press before the style may start (the fruit's startup). */
    public static final int FRUIT_STARTUP = 6;
    /** A held fruit key older than this (ticks) no longer holds the style back. */
    public static final int HOLD_MOST = 200;

    private ActionGate() {
    }

    /** The recovery after a blow of {@code weight} (a Hit.Weight ordinal; out of range: the heaviest). */
    public static int recovery(int weight) {
        return RECOVERY[Math.max(0, Math.min(RECOVERY.length - 1, weight))];
    }

    /**
     * When (ticks from its start) a style move of {@code duration} ticks, cancellable into its next blow at {@code cancel} (0: not), its
     * last blow landing at {@code lastHit} with weight {@code weight}, lets the other preset act.
     */
    public static int transition(int duration, int cancel, int lastHit, int weight) {
        int at = Math.max(Math.max(0, cancel), Math.max(0, lastHit) + recovery(weight));
        return Math.max(0, Math.min(duration, at));
    }

    /**
     * Whether a fruit move may start at {@code now}: the style's move (started {@code styleStart}, -1 none, its transition point
     * {@code styleTransition} ticks in) has reached its transition point, and no style key is held ({@code styleCharging}).
     */
    public static boolean fruitMay(long now, long styleStart, int styleTransition, boolean styleCharging) {
        if (styleCharging) {
            return false;
        }
        return styleStart < 0 || now >= styleStart + styleTransition;
    }

    /**
     * Whether a style move may start at {@code now}: the last fruit press ({@code fruitPressed}, -1 none) is past its startup and no fruit
     * key is held ({@code fruitHeldSince}: the oldest hold's press, -1 none; a hold older than {@link #HOLD_MOST} no longer counts).
     */
    public static boolean styleMay(long now, long fruitPressed, long fruitHeldSince) {
        if (fruitHeldSince >= 0 && now - fruitHeldSince < HOLD_MOST) {
            return false;
        }
        return fruitPressed < 0 || now - fruitPressed >= FRUIT_STARTUP;
    }

    /** A fruit action's kind (the original's C2SFruit): 0 a key pressed, 1 let go, 2 M1, 3 M2 pressed, 4 M2 let go. */
    public static boolean press(int kind) {
        return kind == 0 || kind == 2 || kind == 3;
    }

    public static boolean letGo(int kind) {
        return kind == 1 || kind == 4;
    }
}
