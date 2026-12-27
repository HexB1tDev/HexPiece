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
package com.hexhaki.piece.cosy;

import com.hexhaki.piece.family.ChildPose;
import com.hexhaki.piece.family.ChildRules;

/**
 * One of a player's little ones in their arms (pure, tested): sitting on the left forearm against the player's chest, facing them, the
 * right hand on its back. The frame is {@link CosyStand}'s, its middle under the player's feet, turned as their body is. The player goes on
 * being drawn by the game, their arms held by a clip ({@link #CLIP}), and the child by its own renderer, put where this has it
 * (client/npc/ChildRenderer); to the player's own eyes the arms are drawn from here (client/cosy/CarryFx, tools/preview/StandShots).
 */
public final class CradleScene {
    /** The player's arms while they hold it (assets player_animation, tools/carry_anims.py). */
    public static final String CLIP = "cradle_hold";
    /** Ticks to lift it up, and to set it down. */
    public static final double UP = 11.0;
    public static final double DOWN = 11.0;
    /** Rocked in the arms: so long (ticks), so high (blocks). */
    public static final int ROCK = 40;
    static final double HOP = 0.075;
    /** Where it sits: how high (blocks), and how far ahead before its own half width. */
    static final double SEAT = 0.975;
    static final double AHEAD = 0.25;
    /** Where {@link #CLIP} has the player's hands: the left one under it, the right one at its back (right, ahead, up). */
    public static final double[] LEFT_HOLD = {-0.060, 0.350, 0.965};
    public static final double[] RIGHT_HOLD = {0.130, 0.465, 1.120};
    /** To the player's own eyes it is held a little further off and lower, so that its face is in sight below the horizon. */
    static final double OFF = 0.10;
    static final double LOW = 0.07;
    /** ... the top of its head never above this (blocks): the way ahead stays in sight; and the arms go no lower than this after it. */
    static final double SIGHT = 1.55;
    static final double REACH = 0.17;

    /** The child's place: right, ahead, up (blocks), how it leans to its side and back (degrees). */
    public static final int R = 0;
    public static final int U = 1;
    public static final int H = 2;
    public static final int ROLL = 3;
    public static final int LEAN = 4;
    public static final int PLACE = 5;

    private CradleScene() {
    }

    /** How tall one of {@code days} days, drawn {@code of} as big as others are, is as it sits (blocks). */
    public static double sit(double days, double of) {
        return (ChildRules.height(days) - ChildPose.seat(ChildRules.limbs(days)) * ChildRules.size(days)) * of;
    }

    /** How much of the rocking there is {@code rock} ticks into it (negative: none). */
    public static double rocks(double rock) {
        return rock < 0.0 ? 0.0 : CosyScene.smooth(rock / 7.0) * CosyScene.smooth((ROCK - rock) / 9.0);
    }

    /** How far up in the arms it is, {@code age} ticks after it was reached for, {@code gone} ticks into setting it down (negative: not). */
    public static double lifted(double age, double gone) {
        return CosyScene.smooth(age / UP) * (gone < 0.0 ? 1.0 : 1.0 - CosyScene.smooth(gone / DOWN));
    }

    /**
     * The moment {@code time}: {@code age} since it was picked up, {@code gone} since it is being set down and {@code rock} into being rocked
     * (negative: not), the player's stride at {@code swing}, {@code amount} (0 to 1) of a run; the child drawn at {@code size} of a
     * player's, {@code sit} tall as it sits (blocks); {@code own}: as the player's own eyes have it. Its place into {@code at}, the player's body and arms into {@code c}.
     */
    public static void at(double time, double age, double gone, double rock, double swing, double amount, double size, double sit, boolean own, int seed, double[] at,
                          double[] c) {
        at(time, age, gone, rock, 0.0, swing, amount, size, sit, own, seed, at, c);
    }

    /** ... held {@code close} (0 to 1) against the player's chest while their Conqueror's Haki gathers and goes out (CarryScene.wantsClose). */
    public static void at(double time, double age, double gone, double rock, double close, double swing, double amount, double size, double sit, boolean own, int seed,
                          double[] at, double[] c) {
        java.util.Arrays.fill(c, 0.0);
        double up = lifted(age, gone);
        double rocked = rocks(rock);
        double breath = Math.sin(time * 0.085 + seed % 7);
        close = CosyScene.smooth(close) * (1.0 - rocked);
        double bob = amount * 0.030 * Math.abs(Math.sin(swing * 0.6662));
        double hop = rocked * HOP * Math.abs(Math.sin(rock * 0.31));
        double sway = Math.sin(time * 0.05 + seed) * 2.0 + rocked * 7.0 * Math.sin(rock * 0.31);
        CosyStand.put(c, CosyScene.ME, 0.0, 0.0, 12.0 / 16.0 * CosyScene.MINE, 0.0, 0.0, 0.0);
        double low = own ? Math.max(LOW, SEAT + sit - SIGHT) : 0.0;
        double lower = Math.min(low, REACH);
        double ahead = AHEAD + 4.0 / 16.0 * size + (own ? OFF : 0.0);
        at[R] = 0.025 * up;
        at[U] = CarryScene.BEFORE + (ahead - CarryScene.BEFORE) * up;
        at[H] = SEAT * up + up * (bob + hop + 0.005 * breath) - low * up;
        at[ROLL] = up * sway;
        at[LEAN] = up * (-4.0 + 9.0 * close + 3.0 * rocked * Math.sin(rock * 0.31 + 0.6)); // (its head on the player's chest)

        CarryScene.rest(c, CosyScene.ME, CosyScene.MY_RIGHT, CosyScene.MY_LEFT, 0.0, -1.0);
        double off = own ? OFF : 0.0;
        CosyStand.hand(c, CosyScene.MY_LEFT, up, LEFT_HOLD[0], LEFT_HOLD[1] + off, LEFT_HOLD[2] - lower + 0.5 * hop, -0.25, -0.2, -1.0);
        CosyStand.hand(c, CosyScene.MY_RIGHT, up, RIGHT_HOLD[0], RIGHT_HOLD[1] + off + 0.35 * (size - 0.56), RIGHT_HOLD[2] - lower + hop, 0.3, -0.2, -1.0);
    }
}
