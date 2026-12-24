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
    /** Down the bust between its top and its tip, and between its tip and its bottom, how far out it is (of its depth): round all the way down, no edge anywhere. */
    static final float[][] BUST_OVER = {{0.34F, 0.50F}, {0.62F, 0.85F}, {0.84F, 1.0F}};
    static final float[][] BUST_UNDER = {{0.20F, 1.0F}, {0.55F, 0.84F}, {0.85F, 0.45F}};
    /** The points of {@link #bustProfile}. */
    public static final int BUST_POINTS = 2 + BUST_OVER.length + BUST_UNDER.length;
    /**
     * What the bust hangs on: how hard it is drawn back up or down and, softer, from the side, and how fast each calms (it swings through
     * its rest once, not on and on); how far it goes either way at the very most (blocks), nearing that ever more slowly.
     */
    public static final double JIGGLE_STIFF = 0.90;
    public static final double JIGGLE_DAMP = 0.80;
    public static final double SWAY_STIFF = 0.55;
    public static final double SWAY_DAMP = 0.60;
    public static final double JIGGLE_MOST = 0.075;
    public static final double SWAY_MOST = 0.045;
    /** What a full stride lifts and shifts the chest by, and what a turn moves it by (blocks a radian: how far before the spine it is). */
    public static final double GAIT_UP = 0.040;
    public static final double GAIT_SIDE = 0.030;
    public static final double TURN = 0.15;
    /** How much of her body's own rise and fall it feels. */
    public static final double FALL = 0.45;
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
     * The bust carried on over {@code ticks} as the chest moved {@code up} and {@code aside} (blocks, toward her left): it has a weight of
     * its own, so it lags as the chest sets off and swings on as the chest stops, and keeps still on a chest that only glides (state: how
     * far up it is off its rest, its own speed, how far aside, its speed that way).
     */
    public static void sway(double[] state, double up, double aside, double ticks) {
        if (Math.abs(up) > 1.0) {
            java.util.Arrays.fill(state, 0, 4, 0.0); // carried off somewhere else at once: nothing to follow
            return;
        }
        if (!(ticks > 0.0)) {
            return;
        }
        spring(state, 0, up, ticks, JIGGLE_STIFF, JIGGLE_DAMP);
        spring(state, 2, aside, ticks, SWAY_STIFF, SWAY_DAMP);
    }

    private static void spring(double[] state, int at, double moved, double ticks, double stiff, double damp) {
        double span = Math.min(ticks, 4.0);
        int steps = (int) Math.ceil(span / 0.1);
        double h = span / steps;
        double chest = moved / span; // the chest's own speed
        for (int i = 0; i < steps; i++) {
            state[at + 1] += (-stiff * state[at] - damp * (state[at + 1] - chest)) * h;
            state[at] = Math.max(-0.5, Math.min(0.5, state[at] + (state[at + 1] - chest) * h));
        }
    }

    /**
     * How high the chest is in a walk (blocks), up and down once a step: lowest as a foot lands, the legs apart, highest as one leg passes
     * the other. {@code swing}, {@code go}: the walk's place and its strength (0..1).
     */
    public static double gaitUp(double swing, double go) {
        return -GAIT_UP * Math.max(0.0, Math.min(1.0, go)) * Math.cos(2.0 * swing * 0.6662);
    }

    /** How far aside it is: over one foot, then over the other. */
    public static double gaitSide(double swing, double go) {
        return GAIT_SIDE * Math.max(0.0, Math.min(1.0, go)) * Math.sin(swing * 0.6662);
    }

    /** How far the tip of a bust {@code size} full stands above its rest at {@code state} (model pixels), kept on the chest. */
    public static float rise(double[] state, float size) {
        float up = eased(state[0], JIGGLE_MOST) * lively(size);
        return Math.max(BUST_TIP - TIP_LOW, Math.min(BUST_TIP - TIP_HIGH, up));
    }

    /** ... and how far to her left. */
    public static float aside(double[] state, float size) {
        return eased(state[2], SWAY_MOST) * lively(size);
    }

    /** {@code off} (blocks) in model pixels, never past {@code most} and never stopped short at it. */
    private static float eased(double off, double most) {
        return (float) (Math.tanh(off / most) * most * 16.0);
    }

    /**
     * Down the front of a bust whose tip stands {@code rise} pixels above its rest: the height of each point (model pixels) and how far out
     * it is (of the bust's depth), from its top to its bottom.
     */
    public static float[][] bustProfile(float rise) {
        float tip = BUST_TIP - rise;
        float[][] out = new float[BUST_POINTS][2];
        int at = 0;
        out[at++][0] = BUST_TOP;
        for (float[] p : BUST_OVER) {
            out[at][0] = BUST_TOP + (tip - BUST_TOP) * p[0];
            out[at++][1] = p[1];
        }
        for (float[] p : BUST_UNDER) {
            out[at][0] = tip + (BUST_BOTTOM - tip) * p[0];
            out[at++][1] = p[1];
        }
        out[at][0] = BUST_BOTTOM;
        return out;
    }

    /** How far out (of its depth) that bust is at height {@code y}. */
    public static float bustAt(float y, float rise) {
        if (y <= BUST_TOP || y >= BUST_BOTTOM) {
            return 0.0F;
        }
        float[][] p = bustProfile(rise);
        for (int i = 0; i + 1 < p.length; i++) {
            if (y <= p[i + 1][0]) {
                return p[i][1] + (p[i + 1][1] - p[i][1]) * (y - p[i][0]) / Math.max(1.0E-4F, p[i + 1][0] - p[i][0]);
            }
        }
        return 0.0F;
    }

    private static float lively(float size) {
        return Math.max(0.0F, Math.min(LIVELY, size));
    }
}
