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
    /** A woman player's legs, as much wider and deeper than the game's as leave her outline at the hips and the ankles a townswoman's (npc/Build). */
    public static final float HIPS = 1.12F;
    public static final float THIGHS = 1.0F;
    public static final float BUST_TOP = 1.2F;
    public static final float BUST_TIP = 3.7F;
    public static final float BUST_BOTTOM = 5.8F;
    public static final float BUST_FRONT = -2.0F;
    public static final float BUST_OUT = -3.6F;
    /** A woman player's bust, of the figure's own depth: the middle of all the women of the sea have (each has her own: npc/Build.chest). */
    public static final float PLAYER = 1.3F;
    /** Down the bust between its top and its tip, and between its tip and its bottom, how far out it is (of its depth): round all the way down, no edge anywhere. */
    static final float[][] BUST_OVER = {{0.22F, 0.36F}, {0.46F, 0.70F}, {0.70F, 0.92F}, {0.88F, 1.0F}};
    static final float[][] BUST_UNDER = {{0.20F, 1.0F}, {0.50F, 0.89F}, {0.77F, 0.66F}, {0.94F, 0.36F}};
    /** Across it, from her right to her left (model pixels), how much of that depth it has: each side full, rounding off into her side, a soft dip between them. */
    public static final float[][] BUST_ACROSS = {{-4.0F, 0.08F}, {-3.8F, 0.46F}, {-3.3F, 0.80F}, {-2.2F, 1.0F}, {-1.1F, 0.94F}, {0.0F, 0.80F},
        {1.1F, 0.94F}, {2.2F, 1.0F}, {3.3F, 0.80F}, {3.8F, 0.46F}, {4.0F, 0.08F}};
    /** The points of {@link #bustProfile}. */
    public static final int BUST_POINTS = 2 + BUST_OVER.length + BUST_UNDER.length;
    /**
     * What the bust hangs on: how hard it is drawn back up or down and, softer, from the side, and how fast each calms (it swings through
     * its rest once, not on and on); how far it goes either way at the very most (blocks), nearing that ever more slowly.
     */
    public static final double JIGGLE_STIFF = 0.48;
    public static final double JIGGLE_DAMP = 0.50;
    public static final double SWAY_STIFF = 0.46;
    public static final double SWAY_DAMP = 0.54;
    public static final double JIGGLE_MOST = 0.080;
    public static final double SWAY_MOST = 0.045;
    /** What a full stride lifts and shifts the chest by, and what a turn moves it by (blocks a radian: how far before the spine it is). */
    public static final double GAIT_UP = 0.050;
    public static final double GAIT_SIDE = 0.034;
    public static final double TURN = 0.15;
    /** How much of her body's own rise and fall it feels. */
    public static final double FALL = 0.45;
    /** A small bust moves less than the figure's own, a full one more, up to this; and the heights its tip keeps between (model pixels). */
    public static final float LIVELY = 1.3F;
    public static final float TIP_HIGH = 2.6F;
    public static final float TIP_LOW = 4.8F;
    /** How much of its tip's way up or down its lower edge goes with it: the whole of it moves, not its tip alone. */
    public static final float HANGS = 0.45F;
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
        return -GAIT_UP * stride(go) * Math.cos(2.0 * swing * 0.6662);
    }

    /** How far aside it is: over one foot, then over the other. */
    public static double gaitSide(double swing, double go) {
        return GAIT_SIDE * stride(go) * Math.sin(swing * 0.6662);
    }

    /** A walk's strength in the chest: a stroll has most of a run's steps in it already. */
    private static double stride(double go) {
        double g = 1.0 - Math.max(0.0, Math.min(1.0, go));
        return 1.0 - g * g * g;
    }

    /** How far the tip of a bust {@code size} full stands above its rest at {@code state} (model pixels), kept on the chest. */
    public static float rise(double[] state, float size) {
        float up = eased(state[0], JIGGLE_MOST) * lively(size);
        float most = up < 0.0F ? TIP_LOW - BUST_TIP : BUST_TIP - TIP_HIGH;
        return (float) Math.tanh(up / most) * most; // (nearing its furthest, never stopped short at it)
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
     * it is (of the bust's depth), from its top to its bottom, and the height of the same point at rest, where the skin has its paint.
     */
    public static float[][] bustProfile(float rise) {
        float tip = BUST_TIP - rise;
        float bottom = bustBottom(rise);
        float[][] out = new float[BUST_POINTS][3];
        int at = 0;
        out[at][0] = BUST_TOP;
        out[at++][2] = BUST_TOP;
        for (float[] p : BUST_OVER) {
            out[at][0] = BUST_TOP + (tip - BUST_TOP) * p[0];
            out[at][1] = p[1];
            out[at++][2] = BUST_TOP + (BUST_TIP - BUST_TOP) * p[0];
        }
        for (float[] p : BUST_UNDER) {
            out[at][0] = tip + (bottom - tip) * p[0];
            out[at][1] = p[1];
            out[at++][2] = BUST_TIP + (BUST_BOTTOM - BUST_TIP) * p[0];
        }
        out[at][0] = bottom;
        out[at][2] = BUST_BOTTOM;
        return out;
    }

    /** Where its lower edge is while its tip stands {@code rise} above its rest. */
    static float bustBottom(float rise) {
        return BUST_BOTTOM - rise * HANGS;
    }

    /** How much of the bust's depth it has at {@code x} across it. */
    public static float bustAcross(float x) {
        float[][] p = BUST_ACROSS;
        float at = Math.max(p[0][0], Math.min(p[p.length - 1][0], x));
        for (int i = 0; i + 1 < p.length; i++) {
            if (at <= p[i + 1][0]) {
                return p[i][1] + (p[i + 1][1] - p[i][1]) * (at - p[i][0]) / (p[i + 1][0] - p[i][0]);
            }
        }
        return p[p.length - 1][1];
    }

    /**
     * The faces of a bust {@code size} full on the torso (model pixels), its tip {@code rise} above and {@code aside} of its rest,
     * {@code grow} the second layer's stand-off: each four corners and, last, the way it faces. A corner: its place, then where at rest it is
     * (across, down), the place of its paint: the skin goes with the body under it.
     */
    public static float[][][] bustFaces(float rise, float aside, float size, float grow) {
        float[][] down = bustProfile(rise);
        int columns = BUST_ACROSS.length - 1;
        float[][][] out = new float[(down.length - 1) * (columns + 2)][][];
        float deep = (BUST_FRONT - BUST_OUT) * size;
        float front = BUST_FRONT - grow;
        int at = 0;
        for (int i = 0; i + 1 < down.length; i++) {
            float ya = down[i][0];
            float yb = down[i + 1][0];
            float oa = down[i][1];
            float ob = down[i + 1][1];
            float pa = down[i][2];
            float pb = down[i + 1][2];
            float slope = Math.max(-0.8F, Math.min(0.6F, (oa - ob) * deep / Math.max(0.01F, yb - ya)));
            for (int c = 0; c < columns; c++) {
                float[] l = BUST_ACROSS[c];
                float[] r = BUST_ACROSS[c + 1];
                float xl = l[0] + Math.signum(l[0]) * grow;
                float xr = r[0] + Math.signum(r[0]) * grow;
                float turn = Math.max(-1.6F, Math.min(1.6F, (l[1] - r[1]) * Math.max(oa, ob) * deep / (xr - xl)));
                out[at++] = new float[][] {{xl + aside * oa, ya, front - oa * l[1] * deep, xl, pa}, {xr + aside * oa, ya, front - oa * r[1] * deep, xr, pa},
                    {xr + aside * ob, yb, front - ob * r[1] * deep, xr, pb}, {xl + aside * ob, yb, front - ob * l[1] * deep, xl, pb}, {turn, slope, -1.0F}};
            }
            for (int side = -1; side <= 1; side += 2) {
                float[] e = BUST_ACROSS[side < 0 ? 0 : columns];
                float x = e[0] + side * grow;
                out[at++] = new float[][] {{x, ya, front, x, pa}, {x + aside * oa, ya, front - oa * e[1] * deep, x, pa},
                    {x + aside * ob, yb, front - ob * e[1] * deep, x, pb}, {x, yb, front, x, pb}, {side, 0.0F, 0.0F}};
            }
        }
        return out;
    }

    /** How far out (of its depth) that bust is at height {@code y}. */
    public static float bustAt(float y, float rise) {
        float bottom = bustBottom(rise);
        if (y <= BUST_TOP || y >= bottom) {
            return 0.0F;
        }
        float tip = BUST_TIP - rise;
        return y <= tip ? along(BUST_OVER, (y - BUST_TOP) / (tip - BUST_TOP), 0.0F, 1.0F) : along(BUST_UNDER, (y - tip) / (bottom - tip), 1.0F, 0.0F);
    }

    /** {@code p}'s height at {@code t} (0..1) along it, from {@code from} at its beginning to {@code to} at its end. */
    private static float along(float[][] p, float t, float from, float to) {
        float t0 = 0.0F;
        float v0 = from;
        for (float[] q : p) {
            if (t <= q[0]) {
                return v0 + (q[1] - v0) * (t - t0) / (q[0] - t0);
            }
            t0 = q[0];
            v0 = q[1];
        }
        return v0 + (to - v0) * (t - t0) / (1.0F - t0);
    }

    private static float lively(float size) {
        return Math.max(0.0F, Math.min(LIVELY, size));
    }
}
