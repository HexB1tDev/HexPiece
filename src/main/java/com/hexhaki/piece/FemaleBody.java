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
package com.hexhaki.piece;

/**
 * The female body (pure), ported from HexGhoul's: slim arms, wider hips, and a bust on the torso that follows her as she moves: up and down
 * as she rises, falls and walks, to the side as she steps and turns ({@link #sway}). A woman keeps a player's full size (no hitbox change).
 */
public final class FemaleBody {
    public static final float ARMS = 0.75F;
    public static final float HIPS = 1.25F;
    public static final float THIGHS = 1.1F;
    public static final float BUST_TOP = 1.5F;
    public static final float BUST_TIP = 4.5F;
    public static final float BUST_BOTTOM = 6.0F;
    public static final float BUST_FRONT = -2.0F;
    public static final float BUST_OUT = -3.6F;
    /** A woman player's bust, of the figure's own depth (a townswoman's, a pirate's and a Marine's is their own: npc/Build.chest). */
    public static final float PLAYER = 1.25F;
    /**
     * The spring the bust hangs on: how hard it is drawn back up or down and, softer, from the side, how fast it calms, and how far it goes
     * either way (blocks).
     */
    public static final double JIGGLE_STIFF = 0.75;
    public static final double SWAY_STIFF = 0.42;
    public static final double JIGGLE_DAMP = 0.26;
    public static final double JIGGLE_MOST = 0.095;
    public static final double SWAY_MOST = 0.055;
    /** What a full stride lifts and shifts the chest by, and what a turn moves it by (blocks a radian: how far before the spine it is). */
    public static final double GAIT_UP = 0.05;
    public static final double GAIT_SIDE = 0.06;
    public static final double TURN = 0.18;
    /** A small bust moves less than the figure's own, a full one more, up to this; and the heights its tip keeps between (model pixels). */
    public static final float LIVELY = 1.3F;
    public static final float TIP_HIGH = 3.1F;
    public static final float TIP_LOW = 5.6F;
    /**
     * HexGhoul's belly profile (a woman who is carrying): down the torso (model pixels from the shoulders), how far out (of its fullest,
     * family/Pregnancy.BELLY_OUT). client/render/FemaleFigure draws the skin's belly from it, armor/ClothDrape carries the clothes over it.
     */
    public static final float[][] BELLY_PROFILE = {{5.4F, 0.0F}, {7.0F, 0.8F}, {8.8F, 1.0F}, {10.5F, 0.78F}, {11.8F, 0.0F}};

    private FemaleBody() {
    }

    /**
     * The bust carried on over {@code ticks} as the chest moved {@code up} and {@code aside} (blocks, toward her left): it lags behind and
     * swings back (state: how far up it is off its rest, the speed of that, how far aside, the speed of that).
     */
    public static void sway(double[] state, double up, double aside, double ticks) {
        if (Math.abs(up) > 1.0) {
            java.util.Arrays.fill(state, 0, 4, 0.0); // carried off somewhere else at once: nothing to follow
            return;
        }
        if (!(ticks > 0.0)) {
            return;
        }
        spring(state, 0, up, ticks, JIGGLE_STIFF, JIGGLE_MOST);
        spring(state, 2, aside, ticks, SWAY_STIFF, SWAY_MOST);
    }

    private static void spring(double[] state, int at, double moved, double ticks, double stiff, double most) {
        state[at] = Math.max(-most, Math.min(most, state[at] - moved));
        int steps = (int) Math.ceil(Math.min(ticks, 4.0) / 0.25);
        double h = Math.min(ticks, 4.0) / steps;
        for (int i = 0; i < steps; i++) {
            state[at + 1] += (-stiff * state[at] - JIGGLE_DAMP * state[at + 1]) * h;
            state[at] = Math.max(-most, Math.min(most, state[at] + state[at + 1] * h));
        }
    }

    /** How high the chest is in a walk (blocks): up and down once a step. {@code swing}, {@code go}: the walk's place and its strength (0..1). */
    public static double gaitUp(double swing, double go) {
        return GAIT_UP * Math.max(0.0, Math.min(1.0, go)) * Math.cos(2.0 * swing * 0.6662);
    }

    /** How far aside it is: over one foot, then over the other. */
    public static double gaitSide(double swing, double go) {
        return GAIT_SIDE * Math.max(0.0, Math.min(1.0, go)) * Math.sin(swing * 0.6662);
    }

    /** How far the tip of a bust {@code size} full stands above its rest at {@code state} (model pixels), kept on the chest. */
    public static float rise(double[] state, float size) {
        float up = (float) (state[0] * 16.0) * lively(size);
        return Math.max(BUST_TIP - TIP_LOW, Math.min(BUST_TIP - TIP_HIGH, up));
    }

    /** ... and how far to her left. */
    public static float aside(double[] state, float size) {
        return (float) (state[2] * 16.0) * lively(size);
    }

    private static float lively(float size) {
        return Math.max(0.0F, Math.min(LIVELY, size));
    }
}
