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
package com.hexhaki.piece.soru;

/**
 * 5.3.5, C: Ikoku Sovereignty (the owner's spec: "Napoleon transforms into his weapon form, and the player performs a powerful forward
 * slash, releasing an enormous travelling shockwave. Powerful ranged attack. Pierces multiple enemies. Concentrated, visually defined
 * shockwave. Strong wind pressure. Screen shake. Returns Napoleon to his previous state after execution. Player animation: Single
 * powerful horizontal weapon swing"): its numbers (pure). The swing (soru_ikoku, {@link #SWING} ticks) lets the shockwave go at
 * {@link #LAUNCH}; it flies along the flat look at {@link #SPEED} blocks a tick for {@link #LIFE} ticks, a crescent {@link #WIDTH}
 * blocks from tip to tip, cutting through everyone it meets once each. Where Napoleon was decides how he comes into the hand and goes
 * back ({@link #from}): off the head, out of the pack, already a hat in the hand, or already his blade.
 */
public final class IkokuRules {
    /** Where Napoleon was when C was pressed. */
    public static final int FROM_HEAD = 0;
    public static final int FROM_PACK = 1;
    public static final int FROM_HELD = 2;
    public static final int FROM_BLADE = 3;

    /** The swing: how long it lasts, the tick the shockwave leaves the blade. */
    public static final int SWING = 26;
    public static final int LAUNCH = 10;
    /** Napoleon into the hand: off the head (or out of the pack) by {@link #FLY}, his blade out by {@link #OUT}. */
    public static final int FLY = 2;
    public static final int OUT = 6;
    /** And back (not when he was already the blade): his blade into his crown from {@link #BACK} to {@link #BACK} + {@link #SHEATHE}, then he
     * hops back onto the head (or into the pack) by {@link #END}; the arm already coming down from {@link #BACK} ({@link #ARM_DOWN} ticks). */
    public static final int BACK = 17;
    public static final int SHEATHE = 4;
    public static final int HOP = 3;
    public static final int END = BACK + SHEATHE + HOP;
    public static final int ARM_DOWN = 6;

    /** The shockwave: blocks a tick, its life (about 33 blocks), born this far ahead of the chest. */
    public static final double SPEED = 1.5;
    public static final int LIFE = 22;
    public static final double AHEAD = 1.8;
    /** Its crescent: tip to tip (blocks), how tall at its middle, how deep along its way, how far its tips trail behind its middle. */
    public static final double WIDTH = 9.0;
    public static final double TALL = 1.7;
    public static final double DEPTH = 1.6;
    public static final double BOW = 2.2;
    /** Its height over the feet (the slash's: the chest). */
    public static final double HEIGHT = 1.1;
    /** Each one it cuts: hurt, thrown along its way and up. */
    public static final float HURT = 16.0F;
    public static final double THROW = 1.5;
    public static final double LIFT = 0.35;
    /** Its wind: everyone this far beyond its edges is pushed out of its way (and along it), unhurt. */
    public static final double WIND = 3.5;
    public static final double WIND_PUSH = 0.55;
    /** C's cooldown (ticks). */
    public static final int COOL = 140;

    private IkokuRules() {
    }

    /** The tick {@code from}'s move ends: at {@link #END} when he goes back, at the swing's end when he stays the blade. */
    public static int end(int from) {
        return from == FROM_BLADE ? SWING : END;
    }

    /** How far {@code age} ticks into the move Napoleon is out of where he was and into the hand (0 there, 1 in the hand). */
    public static double inHand(int from, double age) {
        if (from == FROM_BLADE || from == FROM_HELD) {
            return 1.0;
        }
        double off = ease(clamp(age / FLY));
        double back = ease(clamp((age - (BACK + SHEATHE)) / HOP));
        return Math.min(off, 1.0 - back);
    }

    /**
     * The X's age (soru/NapoleonRules, DEPLOY or RETRACT, as {@link #turn} names it) that draws him in the hand {@code age} ticks into
     * the move: the X's own steps from his angry face to the grip on his handle, sped up between {@link #FLY} and {@link #OUT}; his blade
     * (NapoleonRules.BLADE, any age) until {@link #BACK}; the X again's steps from the brim taken to his blade in and calm between
     * {@link #BACK} and {@link #BACK} + {@link #SHEATHE}; the hat after.
     */
    public static double turnAge(int from, double age) {
        if (from == FROM_BLADE) {
            return 1000.0;
        }
        if (age < BACK) {
            double u = clamp((age - FLY) / (OUT - FLY));
            return NapoleonRules.ANGRY + u * (NapoleonRules.GRIP + NapoleonRules.REGRIP - NapoleonRules.ANGRY);
        }
        double u = clamp((age - BACK) / SHEATHE);
        double from0 = NapoleonRules.SHEATHE - NapoleonRules.REGRIP_BACK;
        return from0 + u * (NapoleonRules.CALM + 3 - from0);
    }

    /** Which of Napoleon's forms (NapoleonRules) {@link #turnAge} is an age of, {@code age} ticks into the move. */
    public static int turn(int from, double age) {
        if (from == FROM_BLADE) {
            return NapoleonRules.BLADE;
        }
        if (age < OUT) {
            return NapoleonRules.DEPLOY;
        }
        if (age < BACK) {
            return NapoleonRules.BLADE;
        }
        return age < BACK + SHEATHE ? NapoleonRules.RETRACT : NapoleonRules.HAT;
    }

    /** How big he is drawn coming out of the pack (and going back in): from nothing in the fist, and back to nothing. */
    public static double appear(int from, double age) {
        if (from != FROM_PACK) {
            return 1.0;
        }
        return Math.min(ease(clamp(age / FLY)), 1.0 - ease(clamp((age - (BACK + SHEATHE)) / HOP)));
    }

    /** How far along its way the shockwave's middle is {@code age} ticks after it left, stopped at {@code stopped} (negative: not). */
    public static double travelled(double age, double stopped) {
        double run = Math.max(0.0, age) * SPEED;
        return stopped >= 0.0 ? Math.min(run, stopped) : run;
    }

    /** How far behind its middle the crescent is at {@code side} (-1 its left tip, 0 its middle, 1 its right tip). */
    public static double bow(double side) {
        return BOW * side * side;
    }

    /** How tall it is at {@code side} (its middle the tallest, tapering to sharp tips). */
    public static double tall(double side) {
        return TALL * Math.pow(Math.max(0.0, 1.0 - side * side), 0.8);
    }

    public static double ease(double u) {
        return u * u * (3.0 - 2.0 * u);
    }

    static double clamp(double x) {
        return x < 0.0 ? 0.0 : Math.min(1.0, x);
    }
}
