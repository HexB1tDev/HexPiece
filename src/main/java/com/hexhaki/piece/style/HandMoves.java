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
 * The first-person right hand's simple, quick moves, one per move of the fruits and styles that have them: a jab out toward the
 * crosshair, a fist pulled back trembling while it gathers, a big punch out of it, the arm thrown out to the side, raised overhead,
 * brought down, swept across. Pure: for a clip's name and its age, how far the hand is moved (blocks: x right, y up, z toward the eye,
 * the hand's view space) and turned (degrees, about the hand: pitch, yaw, roll); client/FirstPersonHand applies it to the hand the game
 * draws (never a hand of its own), and the fist's effects (the bubble, the swelling magma, the laser's fingertip) follow it
 * ({@link #apply}).
 */
public final class HandMoves {
    private HandMoves() {
    }

    /** Where the hand turns about (its middle, in the view: right, down, ahead of the eye). */
    public static final double[] PIVOT = {0.45, -0.55, -0.7};

    // each track: rows of {tick, dx, dy, dz, pitch, yaw, roll}; eased between rows (smoothstep); held at its last row
    // pitch + tips the forearm up (toward the sky), - down; yaw + swings the fist left (toward the crosshair), - right; kept in view
    static final double[][] ZERO = {{0, 0, 0, 0, 0, 0, 0}};
    static final double[][] JAB = {{0, 0, 0, 0, 0, 0, 0}, {1, 0.05, -0.05, 0.08, -8, 0, 0}, {2, -0.16, 0.08, -0.28, 6, 10, 0},
        {4, -0.15, 0.07, -0.26, 5, 8, 0}, {8, 0, 0, 0, 0, 0, 0}};
    static final double[][] DRAWN = {{0, 0, 0, 0, 0, 0, 0}, {5, 0.1, 0.02, 0.08, -6, -12, -10}};
    static final double[][] DEEP = {{0, 0, 0, 0, 0, 0, 0}, {6, 0.14, 0.04, 0.1, -6, -16, -14}};
    static final double[][] BIG = {{0, 0.1, 0.02, 0.08, -6, -12, -10}, {2, -0.2, 0.1, -0.42, 8, 14, 0}, {5, -0.18, 0.09, -0.4, 7, 12, 0},
        {12, 0, 0, 0, 0, 0, 0}};
    /** 6.1.6, the Ice Glove: the fist drawn back while the gauntlet forms (to tick 4), driven forward to the blow (6), held, back. */
    static final double[][] GLOVE = {{0, 0, 0, 0, 0, 0, 0}, {4, 0.14, 0.04, 0.1, -7, -14, -12}, {6, -0.22, 0.1, -0.44, 8, 14, 0},
        {10, -0.2, 0.09, -0.41, 7, 12, 0}, {18, 0, 0, 0, 0, 0, 0}};
    /** Meigo: the arm driven in to the shoulder (tick 2), shaking there while they hang on it, kicked up by the burst (10), back. */
    static final double[][] MEIGO = {{0, 0.12, 0.03, 0.08, -7, -12, -10}, {2, -0.24, 0.12, -0.46, 8, 15, 0}, {4, -0.21, 0.1, -0.42, 7, 13, 3}, {6, -0.24, 0.12, -0.46, 8, 15, -3},
        {8, -0.21, 0.1, -0.43, 7, 13, 3}, {10, -0.24, 0.12, -0.47, 8, 15, 0}, {12, -0.02, 0.2, -0.1, 24, -4, -8}, {20, 0, 0, 0, 0, 0, 0}};
    static final double[][] SIDE = {{0, 0, 0, 0, 0, 0, 0}, {2, -0.08, 0.03, -0.08, 0, 10, 0}, {4, 0.26, 0.06, -0.04, 0, -38, -24}};
    static final double[][] SIDE_QUICK = {{0, 0, 0, 0, 0, 0, 0}, {2, -0.08, 0.03, -0.08, 0, 10, 0}, {4, 0.28, 0.02, -0.04, -4, -40, -26},
        {8, 0.26, 0.02, -0.04, -4, -38, -24}, {16, 0, 0, 0, 0, 0, 0}};
    static final double[][] TILT = {{0, 0.26, 0.06, -0.04, 0, -38, -24}, {2, -0.1, 0.03, -0.14, -6, 16, 14}, {6, -0.12, 0.01, -0.12, -8, 18, 16},
        {14, 0, 0, 0, 0, 0, 0}};
    static final double[][] UP = {{0, 0, 0, 0, 0, 0, 0}, {2, 0.04, -0.06, 0.06, -10, 0, 0}, {4, 0.04, 0.3, -0.02, 45, 0, 0}};
    /**
     * 3.1.5: Ryusei Kazan held: the fist punched up at tick 3 and every 6 ticks after (15 in all, MaguMoves.THROW_EVERY), drawn back down
     * between the punches, held up after.
     */
    static final double[][] PUMP = pump();

    static double[][] pump() {
        double[][] up = {{0.04, 0.3, -0.02, 45, 0, 0}};
        double[][] back = {{0.06, 0.14, 0.02, 22, -4, -6}};
        java.util.List<double[]> rows = new java.util.ArrayList<>();
        rows.add(new double[] {0, 0, 0, 0, 0, 0, 0});
        rows.add(new double[] {2, 0.04, -0.06, 0.06, -10, 0, 0});
        for (int k = 0; k < 15; k++) {
            int t = 3 + 6 * k;
            if (k > 0) {
                rows.add(row(t - 3, back[0]));
            }
            rows.add(row(t, up[0]));
        }
        return rows.toArray(new double[0][]);
    }

    static double[] row(double tick, double[] m) {
        return new double[] {tick, m[0], m[1], m[2], m[3], m[4], m[5]};
    }
    static final double[][] UP_END = {{0, 0.04, 0.3, -0.02, 45, 0, 0}, {10, 0, 0, 0, 0, 0, 0}};
    /**
     * 3.6.3: Lotus Mochi Combo on its beats (mochi/MochiDraw.LOTUS_*): the hand flings the dough out to the left (4), held out at the
     * donut while it forms, drawn back with its flash (31), thrust with its punch (34), swept up with the launch (39), let down.
     */
    /** 3.6.3: Mochi Muddle: the hand out to the side gathering, then thrown down and ahead into the dive (27), held low, back. */
    static final double[][] MUDDLE = {{0, 0, 0, 0, 0, 0, 0}, {4, 0.26, 0.06, -0.04, 0, -38, -24}, {22, 0.27, 0.07, -0.04, 2, -40, -26},
        {24, 0.04, 0.2, -0.06, 30, 0, 0}, {27, -0.04, -0.22, -0.26, -34, 0, 0}, {40, -0.04, -0.2, -0.24, -30, 0, 0}, {50, 0, 0, 0, 0, 0, 0}};
    /** 3.6.3: Chestnut Mochi: the hand flung straight up (4), held while the disc forms (to 12), let down. */
    static final double[][] UP_END_HELD = {{0, 0, 0, 0, 0, 0, 0}, {2, 0.04, -0.08, 0.06, -12, 0, 0}, {4, 0.04, 0.3, -0.02, 45, 0, 0},
        {12, 0.04, 0.29, -0.02, 43, 0, 0}, {22, 0, 0, 0, 0, 0, 0}};
    /** 3.6.3: Buzz Cut Mochi from the catch: back to the right (3), swung round (7), held out in the whirl, raised (60), slammed (66). */
    static final double[][] BUZZ = {{0, 0, 0, 0, 0, 0, 0}, {3, 0.26, 0.06, -0.04, 0, -38, -24}, {7, -0.16, 0.08, -0.28, 6, 10, 0},
        {52, -0.15, 0.07, -0.26, 5, 8, 0}, {60, 0.04, 0.3, -0.02, 45, 0, 0}, {63, 0.04, 0.32, 0.0, 48, 0, 0}, {66, -0.04, -0.22, -0.26, -34, 0, 0},
        {76, -0.04, -0.2, -0.24, -30, 0, 0}, {86, 0, 0, 0, 0, 0, 0}};
    static final double[][] LOTUS = {{0, 0, 0, 0, 0, 0, 0}, {2, 0.05, -0.04, 0.06, -6, -10, 0}, {4, -0.2, 0.12, -0.12, 10, 28, 10},
        {8, -0.16, 0.06, -0.1, 4, 22, 6}, {28, -0.15, 0.06, -0.1, 4, 20, 6}, {31, 0.1, 0.02, 0.08, -6, -8, -6}, {34, -0.16, 0.08, -0.3, 6, 10, 0},
        {39, 0.04, 0.3, -0.02, 45, 0, 0}, {46, 0, 0, 0, 0, 0, 0}};
    static final double[][] SLAM = {{0, 0.04, 0.3, -0.02, 45, 0, 0}, {2, 0.04, 0.34, 0.0, 52, 0, 0}, {5, -0.04, -0.22, -0.26, -34, 0, 0},
        {8, -0.04, -0.2, -0.24, -30, 0, 0}, {14, 0, 0, 0, 0, 0, 0}};
    static final double[][] DOWN = {{0, 0, 0, 0, 0, 0, 0}, {2, 0.04, 0.28, -0.02, 45, 0, 0}, {4, -0.04, -0.22, -0.26, -34, 0, 0},
        {8, -0.04, -0.2, -0.24, -30, 0, 0}, {16, 0, 0, 0, 0, 0, 0}};
    /** 3.5.5: Kaku Mochi's and the club's: the fist raised overhead from the hand's place, slammed down on 7 to 8, then let down. */
    /** 3.5.5: Amadare Mochi's and Mochi Ginkaku's: the fist raised to the sky, then brought down pointing at the place. */
    static final double[][] UP_DOWN = {{0, 0, 0, 0, 0, 0, 0}, {3, 0.04, 0.3, -0.02, 45, 0, 0}, {7, 0.04, 0.32, -0.02, 48, 0, 0},
        {10, -0.12, 0.06, -0.24, 6, 8, 0}, {14, -0.12, 0.06, -0.24, 6, 8, 0}, {18, 0, 0, 0, 0, 0, 0}};
    static final double[][] SWEEP = {{0, 0, 0, 0, 0, 0, 0}, {1, 0.22, 0.06, 0.0, 0, -30, 0}, {3, -0.4, 0.0, -0.18, 0, 40, 12},
        {8, 0, 0, 0, 0, 0, 0}};
    /** Drawn across to the left over four ticks, swept out level to the right on the sixth (a crescent thrown), held, let down. */
    static final double[][] SWEEP_LATE = {{0, 0, 0, 0, 0, 0, 0}, {4, 0.3, 0.08, 0.02, 0, -40, -6}, {5, 0.32, 0.08, 0.03, 0, -44, -8},
        {6, -0.42, 0.02, -0.2, 0, 44, 14}, {10, -0.44, 0.0, -0.2, 0, 48, 14}, {16, 0, 0, 0, 0, 0, 0}};
    static final double[][] SWEEP_BACK = {{0, 0, 0, 0, 0, 0, 0}, {1, -0.36, 0.04, -0.14, 0, 34, 10}, {3, 0.26, 0.0, -0.08, 0, -34, -6},
        {8, 0, 0, 0, 0, 0, 0}};
    /** Pheasant Beak: the arm flung up and back like a wing (3), swept forward (4) and held after the bird, let down. */
    static final double[][] WINGS = {{0, 0, 0, 0, 0, 0, 0}, {3, 0.26, 0.2, 0.05, 32, -22, -16}, {5, -0.12, 0.02, -0.28, -8, 10, 0},
        {9, -0.13, 0.04, -0.29, -10, 10, 0}, {17, 0, 0, 0, 0, 0, 0}};
    static final double[][] POINT = {{0, 0, 0, 0, 0, 0, 0}, {2, -0.12, 0.06, -0.24, 6, 8, 0}};
    static final double[][] POINT_TAP = {{0, 0, 0, 0, 0, 0, 0}, {2, -0.12, 0.06, -0.24, 6, 8, 0}, {5, -0.12, 0.06, -0.24, 6, 8, 0},
        {8, 0, 0, 0, 0, 0, 0}};
    static final double[][] RECOIL = {{0, -0.12, 0.06, -0.24, 6, 8, 0}, {1, -0.1, 0.16, -0.1, 25, 8, 0}, {3, -0.12, 0.1, -0.18, 12, 8, 0},
        {10, 0, 0, 0, 0, 0, 0}};
    /** Tamaito: the finger levelled and jolted up as the string bullet leaves it (1), level (4), let down; held, every eighth tick. */
    static final double[][] FLICK = {{0, 0, 0, 0, 0, 0, 0}, {1, -0.12, 0.13, -0.16, 20, 8, 0}, {4, -0.12, 0.06, -0.24, 5, 8, 0}, {9, 0, 0, 0, 0, 0, 0}};
    static final double[][] FLICKS = flicks();

    static double[][] flicks() {
        double[] level = {-0.1, 0.06, -0.24, 5, 6, 0};
        double[] up = {-0.1, 0.14, -0.16, 20, 6, 0};
        java.util.List<double[]> rows = new java.util.ArrayList<>();
        rows.add(new double[7]);
        rows.add(row(2, level));
        for (int k = 0; k < 3; k++) {
            rows.add(row(8 * k + 4, level));
            rows.add(row(8 * k + 5, up));
            rows.add(row(8 * k + 8, level));
        }
        rows.add(new double[] {30, 0, 0, 0, 0, 0, 0});
        return rows.toArray(new double[0][]);
    }

    /** Goshikito: the fist up (3), raked down (5) and held low where the strings lie, let down. */
    static final double[][] RAKED = {{0, 0, 0, 0, 0, 0, 0}, {3, 0.02, 0.31, -0.02, 46, 0, 0}, {5.4, -0.12, -0.14, -0.3, -24, 8, 0},
        {9, -0.12, -0.15, -0.28, -24, 8, 0}, {18, 0, 0, 0, 0, 0, 0}};
    /** Parasite: the hand thrown out (2), drawn back to hang over the threads (5), tugging at them by turns, let down. */
    static final double[][] PUPPET = puppet();

    static double[][] puppet() {
        double[] tug = {-0.02, 0.16, -0.16, 22, 4, 0};
        double[] ease = {0.0, 0.08, -0.12, 4, 2, 0};
        java.util.List<double[]> rows = new java.util.ArrayList<>();
        rows.add(new double[] {0, 0, 0, 0, 0, 0, 0});
        rows.add(new double[] {2, -0.14, 0.06, -0.3, 4, 8, 0});
        for (int k = 0; k < 9; k++) {
            rows.add(row(k == 0 ? 6 : 10 + 10 * k, k % 2 == 0 ? tug : ease));
        }
        rows.add(new double[] {104, 0, 0, 0, 0, 0, 0});
        return rows.toArray(new double[0][]);
    }

    /** Parasite let go: hauled back over the shoulder (2), thrown forward (4), let down. */
    static final double[][] FLUNG = {{0, 0, 0.1, -0.12, 10, 0, 0}, {2, 0.12, 0.26, 0.1, 44, -8, -6}, {4, -0.16, 0.0, -0.38, -12, 10, 0}, {8, -0.15, -0.02, -0.34, -14, 10, 0},
        {14, 0, 0, 0, 0, 0, 0}};
    /** Spider's Web: the hand across the chest (2), torn out to the right (4) and held, let down; thrown: drawn in (1), driven ahead (3). */
    static final double[][] SPREAD = {{0, 0, 0, 0, 0, 0, 0}, {2, -0.2, 0.06, -0.1, 0, 26, 6}, {4, 0.2, 0.08, -0.16, 4, -28, -14}, {10, 0.21, 0.07, -0.15, 3, -30, -14},
        {16, 0, 0, 0, 0, 0, 0}};
    static final double[][] SHOVED = {{0, 0, 0, 0, 0, 0, 0}, {1, 0.06, 0.02, 0.08, -4, -6, 0}, {3, -0.16, 0.08, -0.4, 8, 10, 0}, {8, -0.15, 0.07, -0.38, 7, 10, 0},
        {14, 0, 0, 0, 0, 0, 0}};
    /** Black Knight: the hand held out low (2), drawn up as if lifting somebody by their strings (9 to 11), let down. */
    static final double[][] LIFTED = {{0, 0, 0, 0, 0, 0, 0}, {2, 0.06, -0.1, -0.14, -20, -4, 0}, {9, 0.04, 0.2, -0.1, 30, 0, 0}, {11, 0.04, 0.23, -0.09, 34, 0, 0},
        {16, 0, 0, 0, 0, 0, 0}};
    /** The Awakening's breaker: the hand hauled up from low (2) to over the head (7), hung there, thrown down with the wave (11), held, let down. */
    static final double[][] BREAKER = {{0, 0, 0, 0, 0, 0, 0}, {2, 0.05, -0.1, -0.1, -24, -4, 0}, {7, 0.03, 0.3, -0.04, 46, 0, 0}, {8, 0.03, 0.32, -0.03, 49, 0, 0},
        {11, -0.05, -0.06, -0.36, -16, 6, 0}, {15, -0.05, -0.07, -0.32, -14, 6, 0}, {24, 0, 0, 0, 0, 0, 0}};
    /** Its sixteen lances: the hand crossed over the chest (3), flung open (7), held out, driven ahead (13), jolted by each pair, closed on them (38). */
    static final double[][] SIXTEEN = sixteen();

    static double[][] sixteen() {
        java.util.List<double[]> rows = new java.util.ArrayList<>(java.util.List.of(new double[] {0, 0, 0, 0, 0, 0, 0}, new double[] {3, -0.18, 0.03, -0.12, 6, 26, 10},
            new double[] {7, 0.24, 0.1, -0.08, 10, -28, -16}, new double[] {10, 0.25, 0.12, -0.06, 12, -30, -17}));
        for (int k = 0; k < com.hexhaki.piece.ito.ItoAwaken.THROWS; k++) {
            int t = com.hexhaki.piece.ito.ItoAwaken.WOVEN + com.hexhaki.piece.ito.ItoAwaken.GAP * k;
            rows.add(new double[] {t, -0.1, 0.05, -0.4, 2, 9, 0});
            rows.add(new double[] {t + 1, -0.09, 0.08, -0.32, 7, 9, 0});
        }
        rows.add(new double[] {com.hexhaki.piece.ito.ItoAwaken.BREAKS - 3, -0.1, 0.06, -0.36, 4, 9, 0});
        rows.add(new double[] {com.hexhaki.piece.ito.ItoAwaken.BREAKS, -0.03, -0.12, -0.12, -12, 6, 24});
        rows.add(new double[] {com.hexhaki.piece.ito.ItoAwaken.BREAKS + 8, 0, 0, 0, 0, 0, 0});
        return rows.toArray(new double[0][]);
    }

    static final double[][] POINT_END = {{0, -0.12, 0.06, -0.24, 6, 8, 0}, {6, 0, 0, 0, 0, 0, 0}};
    /** The hand raised to the sky (3), held (to 26), let down. */
    static final double[][] RAISED = {{0, 0, 0, 0, 0, 0, 0}, {3, 0.04, 0.3, -0.02, 45, 0, 0}, {26, 0.04, 0.31, -0.02, 46, 0, 0},
        {36, 0, 0, 0, 0, 0, 0}};
    /** The Gates of Control: the hand thrust down before the view, palm to the ground (4), held while the seal forms. */
    static final double[][] PALM_DOWN = {{0, 0, 0, 0, 0, 0, 0}, {4, -0.06, -0.12, -0.2, -30, 6, 0}, {40, -0.05, -0.13, -0.2, -32, 4, 0},
        {52, 0, 0, 0, 0, 0, 0}};
    static final double[][] PUSH = {{0, 0, 0, 0, 0, 0, 0}, {6, -0.1, -0.04, -0.28, -22, 8, 0}};
    /** 5.2.8: the Soru fruit's: the swipe across into the point (Prometheus's fire); the thrust hand drawn back a little, tugging. */
    static final double[][] SORU_BEAM = {{0, 0, 0, 0, 0, 0, 0}, {3, 0.22, 0.06, 0.0, 0, -30, 0}, {6, -0.2, 0.04, -0.16, 0, 20, 6},
        {11, -0.12, 0.06, -0.24, 6, 8, 0}};
    /** 5.2.9: Heavenly Fire: the hand raised to the sky as Prometheus swells (5), held, wound back over the shoulder (22), thrown out
     * pointing where he flies (25), held till he lands. */
    static final double[][] SORU_HEAVEN = {{0, 0, 0, 0, 0, 0, 0}, {5, 0.04, 0.3, -0.02, 45, 0, 0}, {21, 0.04, 0.31, -0.02, 46, 0, 0},
        {22, 0.08, 0.36, 0.06, 56, -6, 0}, {25, -0.14, 0.08, -0.3, 8, 10, 0}, {29, -0.12, 0.06, -0.24, 6, 8, 0}};
    /** 5.3.1: Heavenly Feuer Blitz: the hand drawn back (4), then thrust out at the storm (8) and held there, straining. */
    static final double[][] SORU_BLITZ = {{0, 0, 0, 0, 0, 0, 0}, {4, 0.02, 0.04, 0.08, 10, 0, 0}, {8, -0.12, 0.06, -0.32, 4, 6, 0}};
    /** 5.3.0: Thundercloud Rider: the hand eased down and out a little, balancing on Zeus, held as long as the ride lasts. */
    static final double[][] SORU_RIDE = {{0, 0, 0, 0, 0, 0, 0}, {8, 0.07, -0.07, 0.03, -5, 0, -9}};
    static final double[][] SORU_PULL = {{0, -0.15, 0.05, -0.4, 8, 10, 0}, {4, -0.08, 0.02, -0.26, -6, 8, 0}};
    /**
     * The Tori Tori no Mi's moves (tools/phoenix_anims.py): Phoenix Bullets, the hand pointed out on 4 and held while the bullets
     * scatter (to 20), let down; Blue Flames, the hand swung round a circle (right, up, left, down by 8) and thrust out as the vortex
     * leaves it (10), held while it runs, let down; Majestic Kick, the hand drawn back for balance as the leg catches fire, flung out
     * wide as the kick lands (22), let down.
     */
    static final double[][] PHOENIX_BULLETS = {{0, 0, 0, 0, 0, 0, 0}, {4, -0.12, 0.06, -0.26, 6, 8, 0}, {20, -0.12, 0.06, -0.26, 6, 8, 0},
        {28, 0, 0, 0, 0, 0, 0}};
    static final double[][] PHOENIX_FLAMES = {{0, 0, 0, 0, 0, 0, 0}, {2, 0.24, 0.05, -0.04, 0, -34, -20}, {4, 0.04, 0.28, -0.04, 40, 0, 0},
        {6, -0.2, 0.12, -0.12, 10, 28, 10}, {8, -0.04, -0.2, -0.24, -30, 0, 0}, {10, -0.15, 0.05, -0.4, 8, 10, 0},
        {20, -0.14, 0.05, -0.38, 7, 9, 0}, {30, 0, 0, 0, 0, 0, 0}};
    static final double[][] PHOENIX_BURST = {{0, 0, 0, 0, 0, 0, 0}, {2, -0.04, 0.05, 0.1, -10, 10, 10}, {4, -0.14, 0.09, -0.28, 10, 8, 0}, {8, -0.13, 0.08, -0.26, 9, 8, 0},
        {16, 0, 0, 0, 0, 0, 0}};
    static final double[][] PHOENIX_KICK = {{0, 0, 0, 0, 0, 0, 0}, {4, 0.1, 0.02, 0.08, -6, -12, -10}, {12, 0.12, 0.03, 0.09, -7, -13, -11},
        {22, 0.26, 0.06, -0.04, 0, -38, -24}, {30, 0.25, 0.05, -0.04, 0, -36, -22}, {38, 0, 0, 0, 0, 0, 0}};
    /**
     * The Yami Yami no Mi's (tools/yami_anims.py): the palm thrust out at them (3); the snatch, shot out (1) and hauled back to the shoulder
     * (8); the vortex held open before the palm, straining; the hand closed on nothing.
     */
    static final double[][] YAMI_REACH = {{0, 0, 0, 0, 0, 0, 0}, {1, 0.05, -0.02, 0.1, -6, -6, -6}, {3, -0.18, 0.1, -0.34, 10, 10, 0}};
    static final double[][] YAMI_RIP = {{0, -0.12, 0.08, -0.26, 8, 8, 0}, {1, -0.2, 0.11, -0.42, 10, 12, 0}, {4, -0.18, 0.1, -0.38, 9, 11, 0},
        {8, 0.1, 0.02, 0.1, -8, -10, -12}, {12, 0.08, 0.01, 0.08, -6, -8, -10}, {24, 0, 0, 0, 0, 0, 0}};
    static final double[][] YAMI_VORTEX = {{0, -0.18, 0.1, -0.34, 10, 10, 0}, {2, -0.16, 0.11, -0.28, 12, 8, 0}, {64, -0.15, 0.12, -0.27, 13, 8, 0}};
    static final double[][] YAMI_CLOSE = {{0, -0.15, 0.12, -0.27, 13, 8, 0}, {2, -0.02, 0.08, -0.04, 6, -4, -8}, {12, 0, 0, 0, 0, 0, 0}};
    /** A throat in the hand: shut on it, driven up (8) and held there at arm's length; the hand opening as the heel lands (6), flung back. */
    static final double[][] YAMI_GRIP = {{0, -0.16, 0.06, -0.2, 8, 20, 0}, {2, -0.2, 0.06, -0.16, 18, 30, 0}, {8, -0.2, 0.13, -0.1, 36, 36, 0},
        {78, -0.2, 0.13, -0.1, 36, 36, 0}};
    static final double[][] YAMI_KICK = {{0, -0.2, 0.13, -0.1, 36, 36, 0}, {5, -0.2, 0.05, -0.12, 30, 33, 0}, {6, 0.06, 0.08, 0.0, 4, -14, -12},
        {12, 0.1, 0.0, 0.05, -5, -12, -10}, {24, 0, 0, 0, 0, 0, 0}};
    /** The dark spreading from under both palms, shut with a clap (12); pressed between the hands (13) and thrown (14). */
    static final double[][] YAMI_SPREAD = {{0, 0, 0, 0, 0, 0, 0}, {3, 0.06, 0.14, 0.02, 20, -8, -6}, {6, -0.04, -0.1, -0.2, -28, 4, 0}, {88, -0.04, -0.11, -0.2, -30, 4, 0}};
    static final double[][] YAMI_SNAP = {{0, -0.04, -0.11, -0.2, -30, 4, 0}, {4, 0.12, 0.04, -0.1, 0, -20, -12}, {11, 0.08, 0.04, -0.12, 2, -14, -10},
        {12, -0.26, 0.06, -0.24, 4, 24, 0}, {18, 0, 0, 0, 0, 0, 0}};
    static final double[][] YAMI_BALL = {{0, 0, 0, 0, 0, 0, 0}, {5, -0.2, 0.06, -0.14, 4, 22, 0}, {11, -0.24, 0.07, -0.13, 4, 26, 0}, {13, 0.08, 0.05, 0.1, -4, -10, -12},
        {14, -0.2, 0.1, -0.44, 8, 14, 0}, {20, -0.17, 0.08, -0.38, 6, 12, 0}, {32, 0, 0, 0, 0, 0, 0}};
    /** Held in and thrown open (15); the raised hand clenched (3) and brought down with all of it (12). */
    static final double[][] YAMI_AWAKEN = {{0, 0, 0, 0, 0, 0, 0}, {4, -0.16, 0.05, -0.04, 2, 22, 8}, {13, -0.17, 0.05, -0.03, 2, 24, 9}, {15, 0.24, 0.1, -0.14, 6, -34, -20},
        {30, 0.2, 0.07, -0.1, 4, -28, -16}, {42, 0, 0, 0, 0, 0, 0}};
    static final double[][] YAMI_FIST = {{0, 0.04, 0.3, -0.02, 45, 0, 0}, {3, 0.04, 0.26, 0.02, 40, 0, 0}, {11, 0.04, 0.27, 0.03, 42, 0, 0}, {12, -0.05, -0.1, -0.3, -20, 4, 0},
        {22, -0.05, -0.09, -0.26, -17, 4, 0}, {36, 0, 0, 0, 0, 0, 0}};
    static final double[][] PUSH_END = {{0, -0.1, -0.04, -0.28, -22, 8, 0}, {3, 0.2, 0.16, -0.1, 20, -20, -20}, {12, 0, 0, 0, 0, 0, 0}};
    static final double[][] THRUST = {{0, 0, 0, 0, 0, 0, 0}, {3, 0.05, -0.04, 0.06, 0, 0, 0}, {5, -0.15, 0.05, -0.4, 8, 10, 0}};
    static final double[][] GATHER_LEG = {{0, 0, 0, 0, 0, 0, 0}, {6, 0.1, 0.01, 0.04, -7, 0, 0}};
    static final double[][] KICK = {{0, 0, 0, 0, 0, 0, 0}, {1, 0.05, 0.01, 0.05, -6, 0, 0}, {6, 0.04, 0.0, 0.04, -5, 0, 0},
        {14, 0, 0, 0, 0, 0, 0}};
    static final double[][] THROW = {{0, 0, 0, 0, 0, 0, 0}, {2, 0.05, -0.06, 0.1, -8, 0, 0}, {4, -0.14, 0.1, -0.4, 10, 10, 0},
        {8, -0.05, 0.1, -0.36, 10, -20, 0}, {13, 0, 0, 0, 0, 0, 0}};
    static final double[][] COCKED = {{0, 0, 0, 0, 0, 0, 0}, {3, 0.12, 0.03, 0.08, -7, -12, -10}};
    /** 3.1.6, the Gura ultimate: the fist pulled up and back to the side of the view, held; let go, driven out and down; given up. */
    static final double[][] ULT_COCK = {{0, 0, 0, 0, 0, 0, 0}, {8, 0.04, 0.19, 0.08, 28, -6, -12}};
    static final double[][] ULT_RELEASE = {{0, 0.04, 0.19, 0.08, 28, -6, -12}, {2, -0.18, 0.04, -0.44, 2, 14, 0},
        {6, -0.16, -0.02, -0.42, -4, 12, 0}, {14, -0.12, -0.02, -0.34, -4, 10, 0}, {24, 0, 0, 0, 0, 0, 0}};
    static final double[][] ULT_DROP = {{0, 0.04, 0.19, 0.08, 28, -6, -12}, {8, 0, 0, 0, 0, 0, 0}};
    static final double[][] MELT = {{0, 0, 0, 0, 0, 0, 0}, {4, 0.04, -0.01, 0.01, -8, 0, 0}};
    static final double[][] RISE = {{0, 0.04, -0.01, 0.01, -8, 0, 0}, {3, 0.1, 0.22, -0.08, 36, 0, -16}, {14, 0, 0, 0, 0, 0, 0}};

    /**
     * Kingbreaker (tools/fist_anims.py): the fist drawn back by the ear and shaking harder as it fills; tapped, a short wind-up and a straight
     * right on tick 5; let go of out of the hold, on tick 3, driven right through and held there.
     */
    static final double[][] KING_HOLD = {{0, 0, 0, 0, 0, 0, 0}, {3, -0.02, 0.06, 0.02, 0, -4, -4}, {7, -0.05, 0.15, 0.05, 10, -10, -10}, {30, -0.05, 0.17, 0.07, 13, -12, -12}};
    static final double[][] KING_TAP = {{0, 0, 0, 0, 0, 0, 0}, {3, -0.02, 0.12, 0.06, 6, -9, -9}, {5, -0.22, 0.1, -0.44, 8, 14, 0}, {8, -0.2, 0.09, -0.42, 7, 13, 0},
        {16, 0, 0, 0, 0, 0, 0}};
    static final double[][] KING_THROW = {{0, -0.05, 0.17, 0.07, 13, -12, -12}, {1, -0.02, 0.17, 0.12, 13, -14, -13}, {3, -0.25, 0.12, -0.5, 9, 16, 0},
        {6, -0.23, 0.11, -0.47, 8, 15, 2}, {12, -0.22, 0.1, -0.45, 7, 14, 0}, {21, 0, 0, 0, 0, 0, 0}};

    /**
     * Iron Fist's punches, on ironfist/IronMove's beats. The left straight: the right hand pulled in to guard the chin while the left
     * goes out (the game draws only the right). The hook: drawn out wide to the right, then swung across the front to the left on its
     * tick 3. The Iron Hammer: cocked back and down to tick 3, driven straight out by 5 and held, then back.
     */
    static final double[][] GUARD = {{0, 0, 0, 0, 0, 0, 0}, {2, 0.04, 0.05, 0.1, -2, -8, -10}, {4, 0.04, 0.05, 0.1, -2, -8, -10},
        {7, 0, 0, 0, 0, 0, 0}};
    /** Fist of Love: brought up before the mouth (2, 3), raised straight up (4.5), brought down on the head (6, 8). */
    static final double[][] LOVE = {{0, 0, 0, 0, 0, 0, 0}, {2, -0.14, 0.1, 0.04, 14, 18, 6}, {3, -0.14, 0.11, 0.04, 15, 18, 6},
        {4.5, 0.04, 0.28, -0.04, 42, 0, 0}, {6, -0.08, -0.02, -0.32, -20, 6, 0}, {8, -0.06, -0.08, -0.28, -24, 4, 0},
        {12, 0, 0, 0, 0, 0, 0}};
    /** The Iron Hammer, an overhand right: cocked up beside the head (3), brought over and down through the target (5, 8). */
    static final double[][] HAMMER = {{0, 0, 0, 0, 0, 0, 0}, {3, 0.1, 0.17, 0.1, 24, -10, -12}, {5, -0.18, 0.02, -0.42, -8, 12, 0}, {8, -0.16, -0.04, -0.38, -12, 10, 0}, {16, 0, 0, 0, 0, 0, 0}};

    /**
     * Six Powers, on the beats of each clip (tools/style_anims.py six_powers): Finger Pistol: drawn back to the ribs (1), driven out at the
     * crosshair (3), held in (4) and pulled out as fast (5). The left one: the right hand drawn back a little to the hip (2 to 5). Storm Leg: out to
     * the right for balance as the leg sweeps across (5 to 7). Flying Finger Pistol: Plectrum: drawn across to the left of the chest (3 to 5),
     * strummed down and out across the view (7). Shave: drawn back through the dash (1 to 5), the finger pistol at 6. Iron Body: the fist
     * clenched low, tensed on each flex (9, 17, 25, 33). Paper Art: low, swaying with the body (7 to 32). Six King Gun: drawn back to the hip (4 to 7), brought
     * forward with the other (10 to 13), the force let go (14). The breakdance: braced low; its release: out for balance with the sweep.
     */
    static final double[][] SHIGAN = {{0, 0, 0, 0, 0, 0, 0}, {1, 0.06, -0.04, 0.1, -8, -6, -6}, {3, -0.16, 0.08, -0.3, 6, 10, 0},
        {4, -0.17, 0.08, -0.32, 6, 10, 0}, {5, 0.02, 0.0, -0.04, 0, 2, 0}, {8, 0, 0, 0, 0, 0, 0}};
    static final double[][] BEHIND = {{0, 0, 0, 0, 0, 0, 0}, {2, 0.03, -0.04, 0.08, -4, -4, -6}, {5, 0.03, -0.04, 0.08, -4, -4, -6},
        {8, 0, 0, 0, 0, 0, 0}};
    static final double[][] STORM = {{0, 0, 0, 0, 0, 0, 0}, {2, 0.1, 0.0, 0.04, -2, -14, -12}, {5, 0.2, 0.06, 0.02, 0, -26, -20},
        {7, 0.2, 0.06, 0.02, 0, -26, -20}, {12, 0, 0, 0, 0, 0, 0}};
    static final double[][] BACHI = {{0, 0, 0, 0, 0, 0, 0}, {3, -0.16, 0.06, 0.02, 12, 24, 16}, {5, -0.17, 0.07, 0.03, 14, 26, 18},
        {7, 0.04, -0.02, -0.32, 0, -10, -8}, {8, 0.05, -0.03, -0.31, -1, -12, -9}, {11, 0.02, 0.0, -0.1, 0, -4, -2},
        {14, 0, 0, 0, 0, 0, 0}};
    static final double[][] SHAVE = {{0, 0, 0, 0, 0, 0, 0}, {1, 0.06, -0.04, 0.1, -8, -6, -6}, {5, 0.06, -0.04, 0.1, -8, -6, -6},
        {6, -0.16, 0.08, -0.3, 6, 10, 0}, {7, -0.17, 0.08, -0.32, 6, 10, 0}, {8, 0.02, 0.0, -0.04, 0, 2, 0}, {10, 0, 0, 0, 0, 0, 0}};
    static final double[][] IRON = {{0, 0, 0, 0, 0, 0, 0}, {3, 0.03, -0.06, 0.04, -6, -4, -6}, {9, 0.04, -0.08, 0.05, -7, -5, -8},
        {12, 0.03, -0.06, 0.04, -6, -4, -6}, {17, 0.04, -0.08, 0.05, -7, -5, -8}, {20, 0.03, -0.06, 0.04, -6, -4, -6},
        {25, 0.04, -0.08, 0.05, -7, -5, -8}, {28, 0.03, -0.06, 0.04, -6, -4, -6}, {33, 0.04, -0.08, 0.05, -7, -5, -8},
        {36, 0.03, -0.06, 0.04, -6, -4, -6}, {40, 0, 0, 0, 0, 0, 0}};
    static final double[][] PAPER = {{0, 0, 0, 0, 0, 0, 0}, {3, 0.02, -0.05, 0.06, -5, -3, -4}, {7, -0.05, -0.05, 0.06, -5, -3, 6},
        {12, 0.02, -0.02, 0.1, -1, -3, -2}, {17, 0.08, -0.05, 0.06, -5, -3, -10}, {22, 0.02, -0.08, -0.02, -8, -3, -4},
        {27, -0.06, -0.05, 0.06, -5, -3, 7}, {32, 0.09, -0.05, 0.06, -5, -3, -11}, {36, 0.02, -0.05, 0.06, -5, -3, -4},
        {40, 0, 0, 0, 0, 0, 0}};
    static final double[][] KING = {{0, 0, 0, 0, 0, 0, 0}, {4, 0.06, -0.03, 0.08, -4, -8, -8}, {7, 0.07, -0.04, 0.09, -5, -9, -9},
        {10, -0.12, 0.0, -0.26, 2, 12, 0}, {13, -0.13, 0.0, -0.28, 2, 12, 0}, {14, -0.15, -0.01, -0.34, 2, 12, 0},
        {18, -0.15, -0.01, -0.33, 2, 12, 0}, {24, 0, 0, 0, 0, 0, 0}};
    static final double[][] SWEEP_LEG = {{0, 0, 0, 0, 0, 0, 0}, {2, 0.06, -0.04, 0.06, -6, -6, -6}, {4, 0.16, 0.04, 0.02, 0, -22, -16},
        {6, 0.2, 0.06, 0.02, 0, -26, -20}, {16, 0, 0, 0, 0, 0, 0}};
    /** Black Leg's ignition: out to the right with the turn (3), back across (7). */
    static final double[][] BALANCE = {{0, 0, 0, 0, 0, 0, 0}, {3, 0.12, 0.0, 0.04, -2, -16, -14}, {7, -0.04, 0.02, -0.06, 0, 8, 6},
        {12, 0, 0, 0, 0, 0, 0}};
    static final double[][] LOW = {{0, 0, 0, 0, 0, 0, 0}, {4, 0.06, -0.04, 0.03, -9, -4, -6}};
    /**
     * 6.6.1, Storm Leg charged: the hand dipped with the crouch (3), flung up overhead with the backflip (6), brought over (9) and
     * thrust down to the ground to take the body's weight (11), held there trembling under it while the body spins.
     */
    static final double[][] STORM_HAND = {{0, 0, 0, 0, 0, 0, 0}, {3, 0.04, -0.06, 0.06, -10, 0, 0}, {6, 0.04, 0.3, -0.02, 45, 0, 0},
        {9, 0.06, 0.12, -0.04, 15, -4, -4}, {11, 0.05, -0.1, 0.0, -17, -6, -8}, {14, 0.05, -0.09, 0.0, -16, -6, -8}};
    /**
     * The air step (tools/style_anims.py air_step, the Six Powers' and Black Leg's): Moon Walk's arms swung down (1) then thrown up
     * overhead with the stamp (3), held through it and brought down into the float (14).
     */
    static final double[][] MOON = {{0, 0, 0, 0, 0, 0, 0}, {1, 0.02, -0.05, 0.04, -6, 0, 0}, {3, 0.04, 0.26, -0.02, 42, 0, 0},
        {6, 0.04, 0.28, -0.02, 44, 0, 0}, {14, 0.06, -0.02, 0.04, -4, -8, -6}};

    /**
     * Black Leg, on the beats of each clip (tools/style_anims.py black_leg): the hands stay out of the fight, so the right hand only
     * answers the body. Poitrine: drawn in against the body as the sole goes out (4). Epaule: out to the right on the wind (2), raised with
     * the leg (4), chopped down with it (6). Cotelette and Selle: dropped low to the ground for the handstand (3 to 12). Mouton Shot: swung
     * across with the turn (5) and back the other way with the kick (9). Collier Shoot: down for the crouch, up with the jump, out on the
     * wind (6) and swung across with the roundhouse (8), down again for the landing (13). Gigot: pumping with the run (2, 4), out wide
     * as the body drops (7), across with the sweep (9). Concasse: down, flung up with the leap (4), tucked through the flips, raised with
     * the leg at the top (16 to 18), thrown down with the heel (20). Party Table: down to the ground for the handstand (3 to 25).
     * Anti-Manner: down for the gathering (3 to 6), up as the body leans back under the kick (9). Premier Hachis: swung with the turns
     * (2 to 8), down for the push off (10), up for balance through the kicks in the air (11 to 19), down for the landing (22).
     */
    static final double[][] POITRINE = {{0, 0, 0, 0, 0, 0, 0}, {2, 0.06, -0.02, 0.06, -4, -6, -6}, {4, 0.1, 0.0, 0.08, -6, -12, -10},
        {9, 0, 0, 0, 0, 0, 0}};
    static final double[][] EPAULE = {{0, 0, 0, 0, 0, 0, 0}, {2, -0.08, 0.04, -0.04, 2, 10, 6}, {4, 0.06, 0.06, 0.04, 8, -8, -6},
        {6, 0.08, -0.06, 0.06, -10, -12, -10}, {11, 0, 0, 0, 0, 0, 0}};
    static final double[][] COTELETTE = {{0, 0, 0, 0, 0, 0, 0}, {3, 0.06, -0.08, -0.06, -12, -4, -6}, {12, 0.06, -0.08, -0.06, -12, -4, -6},
        {16, 0, 0, 0, 0, 0, 0}};
    static final double[][] MOUTON = {{0, 0, 0, 0, 0, 0, 0}, {2, 0.1, 0.0, 0.04, -2, -16, -14}, {5, -0.12, 0.04, -0.08, 0, 16, 10},
        {9, 0.12, -0.04, 0.08, -6, -14, -12}, {16, 0, 0, 0, 0, 0, 0}};
    static final double[][] COLLIER = {{0, 0, 0, 0, 0, 0, 0}, {2, 0.04, -0.06, 0.06, -8, 0, 0}, {4, 0.06, 0.06, 0.02, 10, -4, -4},
        {6, 0.12, 0.02, 0.04, -2, -16, -14}, {8, -0.1, 0.04, -0.08, 2, 18, 12}, {13, 0.04, -0.06, 0.06, -8, 0, 0}, {18, 0, 0, 0, 0, 0, 0}};
    static final double[][] GIGOT = {{0, 0, 0, 0, 0, 0, 0}, {2, -0.04, 0.04, -0.08, 6, 6, 0}, {4, 0.06, -0.02, 0.06, -6, -6, 0},
        {7, 0.12, -0.06, 0.04, -8, -16, -14}, {9, -0.1, -0.04, -0.08, -4, 18, 12}, {12, -0.08, -0.04, -0.06, -4, 14, 10},
        {16, 0, 0, 0, 0, 0, 0}};
    static final double[][] CONCASSE = {{0, 0, 0, 0, 0, 0, 0}, {2, 0.04, -0.08, 0.06, -10, 0, 0}, {4, 0.04, 0.12, -0.02, 20, 0, 0},
        {6, 0.06, -0.04, 0.06, -8, -6, -8}, {13, 0.06, -0.04, 0.06, -8, -6, -8}, {16, 0.04, 0.16, 0.0, 24, -4, -6},
        {18, 0.04, 0.18, 0.02, 28, -4, -6}, {20, 0.04, -0.12, -0.16, -18, 0, 0}, {23, 0.04, -0.1, -0.12, -14, 0, 0},
        {28, 0, 0, 0, 0, 0, 0}};
    static final double[][] PARTY = {{0, 0, 0, 0, 0, 0, 0}, {3, 0.04, -0.12, -0.16, -18, 0, 0}, {25, 0.04, -0.12, -0.16, -18, 0, 0},
        {28, 0, 0, 0, 0, 0, 0}};
    static final double[][] ANTI = {{0, 0, 0, 0, 0, 0, 0}, {3, 0.04, -0.06, 0.06, -10, -4, -6}, {6, 0.06, -0.06, 0.04, -9, -6, -8},
        {9, 0.06, 0.08, 0.06, 14, -8, -8}, {12, 0.05, 0.06, 0.05, 12, -6, -6}, {20, 0, 0, 0, 0, 0, 0}};
    static final double[][] HACHIS = hachis();

    static double[][] hachis() {
        java.util.List<double[]> rows = new java.util.ArrayList<>(java.util.List.of(new double[] {0, 0, 0, 0, 0, 0, 0},
            new double[] {2, 0.1, 0, 0.04, -2, -16, -14}, new double[] {5, -0.1, 0.04, -0.08, 0, 14, 10},
            new double[] {8, 0.1, 0, 0.04, -2, -16, -14}, new double[] {10, 0.04, -0.06, 0.06, -8, 0, 0},
            new double[] {11, 0.06, 0.06, 0.06, 10, -6, -6}));
        for (int tick = 12; tick <= 18; tick++) {
            rows.add(tick % 2 == 0 ? new double[] {tick, 0.06, 0.07, 0.06, 12, -8, -6} : new double[] {tick, 0.05, 0.05, 0.05, 8, -4, -4});
        }
        rows.add(new double[] {19, 0.06, 0.1, 0.08, 16, -8, -8});
        rows.add(new double[] {22, 0.04, -0.08, 0.06, -10, 0, 0});
        rows.add(new double[] {28, 0, 0, 0, 0, 0, 0});
        return rows.toArray(new double[0][]);
    }
    /** Spotted Finger Pistol: the right hand's jabs (its every other one, at 4, 8, 12 and 16) and the last one with the whole arm at 22. */
    static final double[][] SPOTTED = spotted();

    static double[][] spotted() {
        java.util.List<double[]> rows = new java.util.ArrayList<>();
        rows.add(new double[] {0, 0, 0, 0, 0, 0, 0});
        for (int t = 4; t <= 16; t += 4) {
            rows.add(new double[] {t - 1, 0.06, -0.02, 0.06, -4, -6, -4});
            rows.add(new double[] {t, -0.15, 0.07, -0.27, 5, 9, 0});
        }
        rows.add(new double[] {20, 0.12, 0.03, 0.1, -6, -14, -12});
        rows.add(new double[] {22, -0.2, 0.1, -0.42, 8, 14, 0});
        rows.add(new double[] {24, -0.19, 0.09, -0.4, 7, 12, 0});
        rows.add(new double[] {28, 0, 0, 0, 0, 0, 0});
        return rows.toArray(new double[0][]);
    }

    /**
     * 6.2.7, the Ushi Ushi no Mi's human moves (tools/ushi_anims.py): Rankyaku's standing kick, the hand out for balance as the leg sweeps
     * across (5 to 9); Soru, the hand thrown back low through the dash (1 to 5); Heavy One-Two, the right kept up while the left jabs
     * (1 to 4.5), then cocked and driven out with the cross (7).
     */
    static final double[][] USHI_KICK = {{0, 0, 0, 0, 0, 0, 0}, {5, 0.06, -0.04, 0.06, -6, -6, -6}, {7, 0.16, 0.04, 0.02, 0, -22, -16},
        {9, 0.2, 0.06, 0.02, 0, -26, -20}, {19, 0, 0, 0, 0, 0, 0}};
    /** The same kick with the other leg: the hand carried the other way for balance. */
    static final double[][] USHI_KICK_L = {{0, 0, 0, 0, 0, 0, 0}, {5, -0.04, -0.03, 0.05, -5, 6, 5}, {7, -0.16, 0.03, 0.04, 0, 20, 12},
        {9, -0.19, 0.04, 0.04, 0, 24, 15}, {19, 0, 0, 0, 0, 0, 0}};
    static final double[][] USHI_SORU = {{0, 0, 0, 0, 0, 0, 0}, {1, 0.06, -0.03, 0.12, -10, -6, -6}, {5, 0.06, -0.03, 0.12, -10, -6, -6},
        {10, 0, 0, 0, 0, 0, 0}};
    static final double[][] USHI_ONE_TWO = {{0, 0, 0, 0, 0, 0, 0}, {1, -0.04, 0.06, -0.04, 6, 4, 0}, {4.5, -0.04, 0.06, -0.04, 6, 4, 0},
        {5.5, 0.06, 0.01, 0.06, -6, -10, -8}, {7, -0.2, 0.1, -0.42, 8, 14, 0}, {10, -0.18, 0.09, -0.4, 7, 12, 0}, {16, 0, 0, 0, 0, 0, 0}};

    /**
     * 6.2.8, the Neko Neko no Mi's human moves (tools/lucci_anims.py): Tekkai Breaker, the hand tucked in to the chest and jolted down
     * with the stomp (8); Kami-e Counter, the hand swept aside with the slip (2) and the finger driven out (4); Cross Cut, the hand out
     * for balance one way with the first kick (7), the other way with the second (16), then down with the landing (21).
     */
    static final double[][] LUCCI_TEKKAI = {{0, 0, 0, 0, 0, 0, 0}, {3, -0.1, 0.05, 0.08, -8, 10, 4}, {6, -0.12, 0.08, 0.06, -10, 12, 6},
        {8, -0.1, -0.06, 0.06, -4, 10, 4}, {10, -0.1, -0.02, 0.06, -6, 10, 4}, {14, 0, 0, 0, 0, 0, 0}};
    static final double[][] LUCCI_KAMIE = {{0, 0, 0, 0, 0, 0, 0}, {2, 0.14, 0.02, 0.06, -6, -10, -8}, {3, 0.1, 0.04, 0.1, -8, -6, -6},
        {4, -0.12, 0.06, -0.4, 6, 10, 0}, {6, -0.12, 0.06, -0.38, 6, 10, 0}, {12, 0, 0, 0, 0, 0, 0}};
    static final double[][] LUCCI_CROSS = {{0, 0, 0, 0, 0, 0, 0}, {5, 0.06, -0.04, 0.06, -6, -6, -6}, {7, 0.16, 0.04, 0.02, 0, -22, -16},
        {10, 0.08, 0, 0.04, -4, -10, -8}, {14, -0.1, 0.04, 0.02, 0, 18, 14}, {16, -0.16, 0.06, 0.02, 0, 24, 18},
        {21, 0.02, -0.08, 0.04, -6, 0, 0}, {25, 0.02, -0.06, 0.04, -4, 0, 0}, {30, 0, 0, 0, 0, 0, 0}};

    /**
     * 6.7.9, the Suna Suna no Mi's moves seen from the eye (their sand drawn on this hand: client/suna/SunaFx.handPass): the sand
     * gathered on the raised hand; Desert Spada's cut slashed down and ahead on the strike (4; La Spada's higher and harder, 5); Barjan's
     * hand swung out right and swept across left with the crescent (6 to 10); Sables' palm held up under its little vortex, thrown out low
     * along the ground with the storm (6) or driven out behind the sphere (7); Girasole's hand pointed at the spot, then turned palm down
     * and twisted as the pit spins open (10); Ground Death's hand raised and slammed onto the floor (13), pressed there through the drying
     * and the sand, pressed again with the collapse (77). The rest ease the hand home.
     */
    static final double[][] SUNA_GATHER = {{0, 0, 0, 0, 0, 0, 0}, {4, -0.04, 0.16, -0.12, 28, 6, 0}};
    static final double[][] SUNA_SPADA = {{0, -0.04, 0.16, -0.12, 28, 6, 0}, {2, -0.02, 0.26, -0.06, 44, 4, 0},
        {4, -0.16, -0.08, -0.34, -18, 14, -8}, {7, -0.15, -0.07, -0.32, -16, 13, -8}, {15, 0, 0, 0, 0, 0, 0}};
    static final double[][] SUNA_LA_SPADA = {{0, -0.04, 0.16, -0.12, 28, 6, 0}, {3, -0.02, 0.3, -0.04, 50, 4, 0},
        {5, -0.2, -0.1, -0.38, -22, 18, -12}, {9, -0.19, -0.09, -0.36, -20, 17, -12}, {20, 0, 0, 0, 0, 0, 0}};
    static final double[][] SUNA_BARJAN = {{0, 0, 0, 0, 0, 0, 0}, {4, 0.3, 0.06, 0.02, 0, -40, -8}, {6, 0.32, 0.07, 0.03, 0, -44, -8},
        {10, -0.42, 0.02, -0.2, 0, 44, 14}, {14, -0.44, 0.0, -0.2, 0, 48, 14}, {23, 0, 0, 0, 0, 0, 0}};
    static final double[][] SUNA_SABLES = {{0, 0, 0, 0, 0, 0, 0}, {5, -0.12, 0.08, -0.06, 20, 8, -4}};
    static final double[][] SUNA_THROW = {{0, -0.12, 0.08, -0.06, 20, 8, -4}, {3, -0.04, 0.12, 0.06, 26, -4, -8},
        {6, -0.16, 0.0, -0.36, -4, 12, 0}, {10, -0.15, 0.0, -0.34, -3, 11, 0}, {16, 0, 0, 0, 0, 0, 0}};
    static final double[][] SUNA_PESADO = {{0, -0.12, 0.08, -0.06, 20, 8, -4}, {4, -0.02, 0.12, 0.04, 24, 0, -6},
        {7, -0.2, 0.1, -0.42, 8, 14, 0}, {11, -0.18, 0.09, -0.4, 7, 12, 0}, {21, 0, 0, 0, 0, 0, 0}};
    static final double[][] SUNA_GIRASOLE = {{0, 0, 0, 0, 0, 0, 0}, {3, -0.16, 0.06, -0.3, 4, 12, 0}, {10, -0.16, 0.04, -0.32, -18, 12, -24},
        {16, -0.16, 0.04, -0.32, -18, 12, -30}, {34, -0.15, 0.05, -0.31, -16, 12, -34}, {44, 0, 0, 0, 0, 0, 0}};
    static final double[][] SUNA_DEATH = {{0, 0, 0, 0, 0, 0, 0}, {6, 0.0, 0.2, -0.06, 34, 4, 0}, {11, 0.0, 0.24, -0.04, 40, 4, 0},
        {13, -0.16, -0.1, -0.32, -36, 12, 0}, {17, -0.16, -0.09, -0.31, -34, 12, 0}, {72, -0.16, -0.09, -0.31, -34, 12, 0},
        {77, -0.16, -0.14, -0.33, -42, 12, 0}, {82, -0.16, -0.09, -0.31, -34, 12, 0}, {98, 0, 0, 0, 0, 0, 0}};

    /**
     * The Jiki Jiki no Mi's scrap arm (server/JikiMoves, jiki/ScrapArt.hand), on tools/jiki_anims.py's beats. Saw Barrage points the split palm at
     * the crosshair and kicks as each saw leaves it; the arm flung out and pulled back calls them home, and held out it takes them in again.
     * Scrap Dynamo is thrown overarm on 7; both hands shut on it and fly open as it goes off. Rocket Fist thrusts out on 7, holds while the
     * fist is away, yanks back with whoever it has caught, and rocks as it is on again. Damned Punk swings the cannon down onto the crosshair
     * as it forms ({@link #SCRAP_AIM}: the barrel along the look, its mouth on the beam's own line), trembles while it charges, kicks back as
     * it fires, shakes a little while the beam runs on, holds while the cannon falls apart, and is let back to its place as the arm pulls itself
     * together (the clip after the beam's: scrap_fold).
     */
    static final double[] SCRAP_AIM = {0.16, 0.10, 0.0, -37, 17, 0};
    static final double[][] JIKI_OPEN = {{0, 0, 0, 0, 0, 0, 0}, {3, 0.1, 0.03, 0.08, -6, -6, -8}, row(6, SCRAP_AIM), row(7, SCRAP_AIM), {8, 0.17, 0.15, 0.1, -29, 17, -3}, row(10.5, SCRAP_AIM),
        row(11, SCRAP_AIM), {12, 0.17, 0.15, 0.1, -29, 17, -3}, row(14.5, SCRAP_AIM), row(15, SCRAP_AIM), {16, 0.17, 0.15, 0.1, -29, 17, -3}, row(18.5, SCRAP_AIM), {22, 0, 0, 0, 0, 0, 0}};
    static final double[][] JIKI_CATCH = {{0, 0, 0, 0, 0, 0, 0}, row(3, SCRAP_AIM), row(5, SCRAP_AIM), {6, 0.15, 0.09, 0.09, -34, 16, -3}, row(8, SCRAP_AIM), row(9, SCRAP_AIM),
        {10, 0.15, 0.09, 0.09, -34, 16, -3}, row(12, SCRAP_AIM), row(13, SCRAP_AIM), {14, 0.15, 0.09, 0.09, -34, 16, -3}, {20, 0, 0, 0, 0, 0, 0}};
    static final double[][] JIKI_CALL = {{0, 0, 0, 0, 0, 0, 0}, {2, 0.15, 0.1, -0.12, -37, 17, 0}, {5, 0.07, 0.01, 0.15, -10, 4, -12}, {9, 0.06, 0.01, 0.12, -9, 4, -10}, {14, 0, 0, 0, 0, 0, 0}};
    static final double[][] JIKI_LOB = {{0, 0, 0, 0, 0, 0, 0}, {4, 0.08, 0.16, 0.12, 30, -8, -10}, {5, 0.08, 0.17, 0.13, 32, -8, -10}, {7, -0.08, -0.02, -0.3, -22, 10, 0},
        {10, -0.07, -0.05, -0.26, -26, 9, 0}, {16, 0, 0, 0, 0, 0, 0}};
    static final double[][] JIKI_CRUSH = {{0, 0, 0, 0, 0, 0, 0}, {2, 0.12, 0.05, -0.12, 0, -16, -8}, {4, -0.22, 0.02, -0.16, 0, 24, 8}, {7, -0.22, 0.02, -0.16, 0, 24, 8},
        {8.5, 0.16, 0.06, -0.16, 4, -22, -12}, {12, 0.12, 0.02, -0.1, 0, -16, -10}, {18, 0, 0, 0, 0, 0, 0}};
    static final double[][] JIKI_PUNCH = {{0, 0, 0, 0, 0, 0, 0}, {4, 0.1, 0.02, 0.1, -6, -10, -8}, {5, 0.1, 0.02, 0.12, -6, -10, -8}, {7, 0.16, 0.1, -0.12, -37, 17, 0}, {9, 0.17, 0.16, 0.13, -28, 17, -4},
        row(14, SCRAP_AIM), row(80, SCRAP_AIM)};
    static final double[][] JIKI_GRAB = {row(0, SCRAP_AIM), {2, 0.16, 0.1, -0.13, -37, 17, 0}, {6, 0.12, 0.13, 0.15, -29, 13, -8}, {60, 0.12, 0.13, 0.15, -29, 13, -8}};
    static final double[][] JIKI_JOIN = {row(0, SCRAP_AIM), {1, 0.12, 0.03, 0.15, -20, 8, -8}, {5, 0.12, 0.1, 0.02, -14, 10, -4}, {12, 0, 0, 0, 0, 0, 0}};
    static final double[][] SCRAP_FORM = {{0, 0, 0, 0, 0, 0, 0}, row(14, SCRAP_AIM)};
    static final double[][] SCRAP_FIRE = {row(0, SCRAP_AIM), {1, 0.17, 0.14, 0.12, -30, 17, -3}, {4, 0.16, 0.1, 0.03, -36, 17, 0},
        row(32, SCRAP_AIM)};
    static final double[][] SCRAP_FOLD = {row(0, SCRAP_AIM), row(10, SCRAP_AIM), {20, 0, 0, 0, 0, 0, 0}};
    /**
     * The Uo Uo no Mi's (tools/uo_anims.py), on its clips' beats: Air Pressure's palm driven out on 4, on 7, and with the other on 11; Blast
     * Breath's hand thrown back and down as the fire leaves the mouth (7), shaken by it while it burns; Dragon Embers' hands gathered in, then flung
     * up; the hand held out at the tornado and shut (its burst); raised, then brought down at the place the embers are sent to. Wind Force sweeps
     * as {@link #SWEEP_LATE}.
     */
    static final double[][] UO_PALMS = {{0, 0, 0, 0, 0, 0, 0}, {2.5, 0.1, -0.02, 0.12, -8, -10, -8}, {4, -0.16, 0.12, -0.34, 30, 10, 0}, {4.8, -0.14, 0.11, -0.27, 26, 9, 0},
        {6, 0.06, 0.0, 0.08, -4, -6, -5}, {7, -0.16, 0.12, -0.34, 30, 10, 0}, {7.8, -0.14, 0.11, -0.27, 26, 9, 0}, {9.8, 0.12, -0.04, 0.16, -10, -12, -10},
        {11, -0.1, 0.14, -0.42, 34, 6, 0}, {12, -0.09, 0.13, -0.36, 30, 6, 0}, {15, -0.09, 0.12, -0.34, 28, 6, 0}, {20, 0, 0, 0, 0, 0, 0}};
    static final double[][] UO_BREATH = {{0, 0, 0, 0, 0, 0, 0}, {4, 0.08, -0.04, 0.06, -8, -12, -8}, {6, 0.1, -0.05, 0.08, -10, -14, -10}, {7, 0.13, -0.05, 0.1, -13, -20, -14},
        {34, 0.11, -0.04, 0.09, -11, -17, -12}, {41, 0, 0, 0, 0, 0, 0}};
    static final double[][] UO_EMBERS = {{0, 0, 0, 0, 0, 0, 0}, {5, -0.18, 0.02, 0.04, 10, 30, 12}, {7, -0.2, 0.01, 0.06, 8, 34, 14}, {8, 0.12, 0.23, -0.08, 41, -10, -8},
        {10, 0.14, 0.25, -0.07, 44, -12, -10}, {16, 0.13, 0.23, -0.07, 41, -11, -9}, {24, 0, 0, 0, 0, 0, 0}};
    static final double[][] UO_BURST = {{0, 0, 0, 0, 0, 0, 0}, {2, -0.14, 0.12, -0.32, 26, 9, 0}, {3.5, -0.1, 0.06, -0.06, 2, 20, 10}, {7, -0.09, 0.05, -0.05, 2, 18, 9},
        {13, 0, 0, 0, 0, 0, 0}};
    static final double[][] UO_SEND = {{0, 0, 0, 0, 0, 0, 0}, {3, 0.05, 0.25, -0.02, 43, 0, 0}, {5, -0.13, 0.0, -0.32, -14, 9, 0}, {6.5, -0.13, -0.03, -0.32, -18, 9, 0},
        {9, -0.12, -0.01, -0.29, -14, 8, 0}, {14, 0, 0, 0, 0, 0, 0}};
    /** Rocket Boots: the scrap fist drops a little and back as the arms sweep behind on the thrust, and holds there (a faint tremble). */
    static final double[][] SCRAP_BOOTS = {{0, 0, 0, 0, 0, 0, 0}, {6, 0.03, -0.08, 0.08, 9, 0, -3}};


    /** A clip's track and how hard the hand trembles once it has got there (0 not at all). */
    // ---- the Supa Supa no Mi's: a hand that is a blade, always swung edge first (the rows on tools/supa_anims.py's own beats)
    /** The claws raked down across the view, held there for the next blow, let go. */
    static final double[][] SUPA_RAKE = {{0, 0, 0, 0, 0, 0, 0}, {1, 0.10, 0.26, 0.04, 34, -14, -10}, {2, -0.18, 0.10, -0.30, 6, 18, 6},
        {4, -0.40, -0.16, -0.22, -20, 34, 16}, {6, -0.42, -0.18, -0.20, -22, 35, 16}, {14, 0, 0, 0, 0, 0, 0}};
    /** The other hand's blow: this one swept back to its own side. */
    static final double[][] SUPA_SWAP = {{0, -0.42, -0.18, -0.20, -22, 35, 16}, {2, -0.06, -0.10, 0.06, -10, 4, 2}, {4, 0.10, -0.06, 0.10, -6, -8, -6},
        {14, 0, 0, 0, 0, 0, 0}};
    /** Both hands hauled up from below. */
    static final double[][] SUPA_LIFT = {{0, 0.10, -0.06, 0.10, -6, -8, -6}, {1, 0.04, -0.26, 0.06, -26, 0, 0}, {2, -0.10, 0.02, -0.30, 10, 10, 0},
        {4, -0.12, 0.32, -0.16, 46, 8, 0}, {6, -0.12, 0.34, -0.15, 48, 8, 0}, {14, 0, 0, 0, 0, 0, 0}};
    /** Thrown out level as the body turns once round. */
    static final double[][] SUPA_ROUND = {{0, -0.12, 0.34, -0.15, 48, 8, 0}, {1, -0.30, 0.02, 0.0, 4, 34, 10}, {3, 0.16, 0.06, -0.26, 2, -24, -14},
        {7, 0.36, 0.06, -0.10, 0, -46, -22}, {18, 0, 0, 0, 0, 0, 0}};
    /** Backhanded out of a coil across the chest: a flying slash; the left arm's, this hand thrown back for balance. */
    static final double[][] SUPA_SLASH = {{0, 0, 0, 0, 0, 0, 0}, {1, -0.38, 0.05, -0.04, 6, 42, 12}, {2, -0.06, 0.08, -0.34, 2, 6, 0},
        {4, 0.34, 0.06, -0.16, 0, -42, -20}, {7, 0.36, 0.05, -0.14, 0, -46, -22}, {14, 0, 0, 0, 0, 0, 0}};
    static final double[][] SUPA_OTHER = {{0, 0, 0, 0, 0, 0, 0}, {2, 0.08, -0.05, 0.08, -8, -8, -4}, {7, 0.08, -0.04, 0.08, -7, -8, -4}, {14, 0, 0, 0, 0, 0, 0}};
    static final double[][] SUPA_COIL = {{0, 0, 0, 0, 0, 0, 0}, {5, -0.42, 0.06, 0.02, 8, 48, 16}};
    static final double[][] SUPA_RELEASE = {{0, -0.42, 0.06, 0.02, 8, 48, 16}, {1, -0.45, 0.06, 0.05, 8, 52, 17}, {2, -0.10, 0.10, -0.42, 2, 8, 0},
        {4, 0.42, 0.08, -0.18, 0, -52, -26}, {9, 0.45, 0.07, -0.16, 0, -56, -28}, {18, 0, 0, 0, 0, 0, 0}};
    /** Atomic Spar: the blades crossed before the eyes, ripped apart. */
    static final double[][] SUPA_CROSS = {{0, 0, 0, 0, 0, 0, 0}, {3, -0.30, 0.20, -0.10, 38, 26, 34}, {4, -0.34, 0.20, -0.04, 40, 30, 38},
        {5, 0.02, 0.10, -0.32, 10, -8, 0}, {7, 0.38, 0.02, -0.16, -4, -44, -26}, {11, 0.40, 0.01, -0.14, -4, -46, -28}, {20, 0, 0, 0, 0, 0, 0}};
    /** Spiral Hollow: drawn back, driven out before the view and held there; the last thrust. */
    static final double[][] SUPA_DRILL = {{0, 0, 0, 0, 0, 0, 0}, {3, 0.12, -0.04, 0.22, -8, -8, 0}, {5, -0.20, 0.06, -0.34, 6, 10, 0}};
    static final double[][] SUPA_THRUST = {{0, -0.20, 0.06, -0.34, 6, 10, 0}, {1, 0.02, 0.0, 0.10, 0, 0, 0}, {3, -0.26, 0.08, -0.50, 8, 14, 0},
        {8, -0.24, 0.07, -0.46, 7, 13, 0}, {16, 0, 0, 0, 0, 0, 0}};
    /** Skating: the arm swung with each stride, slowly. */
    static final double[][] SUPA_STRIDE = {{0, 0.10, -0.03, 0.06, -6, -8, -6}, {9, -0.05, 0.03, -0.08, 4, 5, 3}, {18, 0.10, -0.03, 0.06, -6, -8, -6},
        {27, -0.05, 0.03, -0.08, 4, 5, 3}, {36, 0.10, -0.03, 0.06, -6, -8, -6}};
    static final double[][] SUPA_SKATE = {{0, 0, 0, 0, 0, 0, 0}, {4, 0.10, -0.03, 0.06, -6, -8, -6}, {13, -0.05, 0.03, -0.08, 4, 5, 3},
        {22, 0.10, -0.03, 0.06, -6, -8, -6}, {31, -0.05, 0.03, -0.08, 4, 5, 3}, {40, 0.10, -0.03, 0.06, -6, -8, -6}};
    /** Spider: drawn in, opened out; let go: curled up, thrown wide. */
    static final double[][] SUPA_STEEL = {{0, 0, 0, 0, 0, 0, 0}, {4, -0.24, 0.12, 0.02, 24, 24, 20}, {7, 0.16, -0.05, -0.04, -6, -20, -12},
        {11, 0.15, -0.05, -0.04, -6, -19, -12}, {18, 0, 0, 0, 0, 0, 0}};
    static final double[][] SUPA_BURST = {{0, 0, 0, 0, 0, 0, 0}, {3, -0.30, -0.02, 0.10, 10, 36, 18}, {4, 0.0, 0.08, -0.30, 4, 0, 0},
        {6, 0.42, 0.12, -0.12, 4, -52, -28}, {10, 0.42, 0.11, -0.12, 4, -52, -28}, {18, 0, 0, 0, 0, 0, 0}};
    /** Sparkling Daisy: the blade held low across, swung out in passing, held still, let fall. */
    static final double[][] SUPA_LOW = {{0, 0, 0, 0, 0, 0, 0}, {3, -0.40, -0.08, 0.04, -8, 46, 18}};
    static final double[][] SUPA_PASS = {{0, -0.40, -0.08, 0.04, -8, 46, 18}, {1, -0.04, 0.02, -0.40, 0, 6, 0}, {3, 0.42, 0.10, -0.14, 6, -52, -26},
        {13, 0.42, 0.09, -0.13, 5, -51, -26}, {16, 0.20, -0.04, -0.04, -6, -24, -14}, {26, 0, 0, 0, 0, 0, 0}};
    /** Spar Break: the arm out level while the world goes round, then stopped. */
    static final double[][] SUPA_WHIRL = {{0, 0, 0, 0, 0, 0, 0}, {4, -0.36, 0.02, 0.06, 4, 42, 14}, {7, 0.30, 0.08, -0.16, 0, -36, -12},
        {31, 0.30, 0.08, -0.16, 0, -36, -12}, {33, 0.40, 0.10, -0.12, 4, -50, -24}, {43, 0, 0, 0, 0, 0, 0}};
    /** Pressed again: the whirl stopped dead; the skater's own turn; back through whoever was passed. */
    static final double[][] SUPA_STOP = {{0, 0.30, 0.08, -0.16, 0, -36, -12}, {2, 0.40, 0.10, -0.12, 4, -50, -24}, {5, 0.38, 0.09, -0.12, 4, -48, -23},
        {14, 0, 0, 0, 0, 0, 0}};
    static final double[][] SUPA_PIROUETTE = {{0, 0, 0, 0, 0, 0, 0}, {2, -0.32, 0.03, 0.04, 6, 38, 12}, {5, 0.20, 0.07, -0.24, 2, -28, -14},
        {9, 0.36, 0.05, -0.10, 0, -44, -20}, {18, 0, 0, 0, 0, 0, 0}};
    static final double[][] SUPA_BACK = {{0, 0.42, 0.10, -0.14, 6, -52, -26}, {2, 0.02, 0.04, -0.10, 2, -4, 0}, {3, -0.24, 0.04, -0.06, 2, 30, 10},
        {6, 0.24, 0.09, -0.32, 3, -28, -12}, {9, 0.42, 0.09, -0.14, 4, -52, -26}, {15, 0.38, 0.05, -0.12, 0, -46, -22}, {24, 0, 0, 0, 0, 0, 0}};

    /**
     * The Noro Noro no Mi (tools/noro_anims.py): drawn back and thrust to the middle of the view for a burst (3); held there for the beam
     * and the wave, thrown up off it at the end; the mirror drawn from low on the left up to the right (6), pushed away (3); the fingers
     * snapped high on the right (4); flung out to the side for the field (5), out and closing for its recall.
     */
    static final double[][] NORO_PHOTON = {{0, 0, 0, 0, 0, 0, 0}, {2, 0.08, -0.03, 0.12, -6, -8, -8}, {3.4, -0.2, 0.08, -0.32, 6, 14, 0}, {5, -0.18, 0.14, -0.24, 16, 12, 0},
        {11, 0, 0, 0, 0, 0, 0}};
    static final double[][] NORO_HOLD = {{0, 0, 0, 0, 0, 0, 0}, {2, 0.08, -0.03, 0.1, -6, -8, -8}, {5, -0.18, 0.02, -0.26, 2, 14, 0}};
    static final double[][] NORO_END = {{0, -0.18, 0.02, -0.26, 2, 14, 0}, {2, -0.06, 0.16, -0.12, 26, 4, -4}, {11, 0, 0, 0, 0, 0, 0}};
    static final double[][] NORO_MIRROR = {{0, 0, 0, 0, 0, 0, 0}, {3, -0.34, -0.06, -0.12, -8, 34, 16}, {6, 0.04, 0.22, -0.24, 20, -10, -14}, {9, 0.05, 0.2, -0.22, 18, -12, -14},
        {17, 0, 0, 0, 0, 0, 0}};
    static final double[][] NORO_SNAP = {{0, 0, 0, 0, 0, 0, 0}, {3, 0.02, 0.24, -0.08, 34, 0, -6}, {4, 0.0, 0.19, -0.12, 20, 6, 14}, {9, 0.0, 0.18, -0.11, 20, 5, 12},
        {17, 0, 0, 0, 0, 0, 0}};
    static final double[][] NORO_FIELD = {{0, 0, 0, 0, 0, 0, 0}, {3, -0.26, 0.02, -0.08, 0, 32, 12}, {5.5, 0.22, 0.1, -0.12, 8, -30, -18}, {12, 0.2, 0.06, -0.1, 4, -28, -16},
        {21, 0, 0, 0, 0, 0, 0}};
    static final double[][] NORO_FOLD = {{0, 0, 0, 0, 0, 0, 0}, {3, 0.22, 0.08, -0.12, 6, -30, -18}, {8, -0.24, 0.04, -0.2, 0, 26, 8}, {11, -0.25, 0.03, -0.2, 0, 27, 8},
        {17, 0, 0, 0, 0, 0, 0}};
    /** The sea's small finds (tools/find_anims.py): the dial held out to a blow, driven back by it, thrust out and kicked up; the cuffs clapped on. */
    static final double[][] DIAL_RAISE = {{0, 0, 0, 0, 0, 0, 0}, {3, -0.17, 0.13, -0.2, 14, 9, 0}, {20, -0.16, 0.12, -0.19, 12, 9, 0}, {24, 0, 0, 0, 0, 0, 0}};
    static final double[][] DIAL_TAKE = {{0, -0.17, 0.13, -0.2, 14, 9, 0}, {2, -0.02, 0.09, 0.1, 22, -4, -8}, {6, -0.05, 0.07, 0.06, 16, -2, -5}, {14, 0, 0, 0, 0, 0, 0}};
    static final double[][] DIAL_BLAST = {{0, 0, 0, 0, 0, 0, 0}, {2, 0.1, 0.02, 0.1, -6, -12, -10}, {4, -0.2, 0.1, -0.42, 8, 13, 0}, {6, -0.15, 0.2, -0.28, 28, 9, 0},
        {12, -0.13, 0.12, -0.24, 14, 8, 0}, {20, 0, 0, 0, 0, 0, 0}};
    static final double[][] CUFFS_SNAP = {{0, 0, 0, 0, 0, 0, 0}, {2, 0.18, 0.08, -0.06, 2, -26, -10}, {4, -0.2, 0.05, -0.32, 2, 20, 10}, {7, -0.12, 0.05, -0.16, 4, 12, 6}, {14, 0, 0, 0, 0, 0, 0}};
    /**
     * The Kuku Kuku no Mi (tools/kuku_anims.py): a pan dipped and tossed; the flare swept from the left hip out to the right; the hand let down
     * while the other one eats; raised for the dome, brought down with it, and opened to the side as it blows off.
     */
    static final double[][] KUKU_TOSS = {{0, 0, 0, 0, 0, 0, 0}, {2, -0.08, 0.02, -0.04, 4, 8, 0}, {4, -0.08, -0.1, -0.02, -12, 8, 0}, {7, -0.06, 0.2, -0.1, 28, 6, 0}, {12, -0.05, 0.14, -0.07, 17, 5, 0}, {20, 0, 0, 0, 0, 0, 0}};
    static final double[][] KUKU_SWEEP = {{0, 0, 0, 0, 0, 0, 0}, {3, -0.42, 0.02, -0.06, 2, 38, 18}, {7, 0.2, 0.08, -0.18, 6, -24, -10}, {12, 0.18, 0.06, -0.12, 4, -20, -8}, {18, 0, 0, 0, 0, 0, 0}};
    static final double[][] KUKU_MEAL = {{0, 0, 0, 0, 0, 0, 0}, {4, 0.06, -0.14, 0.04, -8, -8, 0}, {22, 0.06, -0.13, 0.04, -7, -8, 0}, {30, 0, 0, 0, 0, 0, 0}};
    static final double[][] KUKU_FEAST = {{0, 0, 0, 0, 0, 0, 0}, {3, 0.0, 0.22, -0.05, 32, 0, 0}, {7, -0.1, -0.12, -0.16, -20, 8, 0}, {16, -0.12, -0.08, -0.13, -16, 10, 2}, {20, 0.24, 0.08, -0.12, 5, -30, -14},
        {28, 0.2, 0.06, -0.09, 4, -25, -12}, {36, 0, 0, 0, 0, 0, 0}};
    /**
     * The Beri Beri no Mi (tools/beri_anims.py): drawn in close and thrown open as the body bursts; thrown open out of the clap; thrust out
     * for the arms' balls. While the body is balls the hand is one of them and out of the view (client/beri/BeriFx.handAway).
     */
    static final double[][] BERI_SPLIT = {{0, 0, 0, 0, 0, 0, 0}, {2, -0.3, -0.02, 0.06, -4, 30, 14}, {3.4, 0.2, 0.08, -0.14, 6, -30, -20}, {7, 0.16, 0.05, -0.1, 4, -24, -14}, {12, 0, 0, 0, 0, 0, 0}};
    static final double[][] BERI_CLAP = {{0, -0.28, -0.04, 0.02, -4, 28, 12}, {2.4, 0.18, 0.09, -0.14, 8, -28, -18}, {7, 0.12, 0.05, -0.08, 4, -18, -10}, {14, 0, 0, 0, 0, 0, 0}};
    static final double[][] BERI_STRIKE = {{0, 0, 0, 0, 0, 0, 0}, {1.2, 0.07, -0.03, 0.1, -6, -8, -6}, {2.6, -0.16, 0.06, -0.3, 4, 12, 0}, {14, -0.12, 0.02, -0.22, 2, 8, 0}, {20, 0, 0, 0, 0, 0, 0}};
    /**
     * The Horo Horo no Mi (tools/horo_anims.py): the palm drawn to the chest and opened out as a ghost leaves it, nudging one after another
     * off while held, lowered; folded in and thrown up as the little ones fly out; the fingers snapped; the hands drawn apart round the
     * giant, pulled in and pushed; the arms let fall open as the spirit leaves and drawn in as it comes back; opened wide for the watchers.
     */
    static final double[][] HORO_NEGATIVE = {{0, 0, 0, 0, 0, 0, 0}, {1.2, -0.12, -0.04, 0.08, -6, 18, 10}, {3, -0.12, 0.08, -0.3, 8, 8, 0}, {7, -0.08, 0.17, -0.2, 22, 6, -4},
        {14, 0, 0, 0, 0, 0, 0}};
    static final double[][] HORO_STREAM = horoStream();
    static final double[][] HORO_LOWER = {{0, -0.12, 0.09, -0.24, 12, 8, 0}, {2.4, -0.07, 0.17, -0.14, 26, 4, -6}, {10, 0, 0, 0, 0, 0, 0}};
    static final double[][] HORO_MINI = {{0, 0, 0, 0, 0, 0, 0}, {2, -0.28, -0.03, 0.02, -4, 30, 14}, {4.4, 0.12, 0.2, -0.18, 24, -20, -14}, {9, 0.13, 0.12, -0.14, 12, -20, -14},
        {16, 0, 0, 0, 0, 0, 0}};
    static final double[][] HORO_SNAP = {{0, 0, 0, 0, 0, 0, 0}, {1.4, 0.02, 0.19, -0.08, 30, 0, -6}, {2.4, 0.0, 0.15, -0.12, 18, 6, 12}, {6, 0.0, 0.14, -0.11, 18, 5, 10},
        {12, 0, 0, 0, 0, 0, 0}};
    static final double[][] HORO_TOKU = {{0, 0, 0, 0, 0, 0, 0}, {2, -0.2, 0.0, -0.1, 0, 22, 8}, {8, 0.12, 0.06, -0.12, 6, -18, -10}, {10, 0.08, 0.02, 0.06, -4, -8, -6}, {12, -0.18, 0.08, -0.32, 6, 12, 0},
        {17, -0.14, 0.05, -0.24, 4, 8, 0}, {23, 0, 0, 0, 0, 0, 0}};
    static final double[][] HORO_LEAVE = {{0, 0, 0, 0, 0, 0, 0}, {2, -0.26, -0.03, 0.02, -4, 28, 12}, {5, 0.14, 0.0, -0.1, -6, -24, -16}, {11, 0.08, -0.05, -0.05, -8, -14, -10}, {18, 0, 0, 0, 0, 0, 0}};
    static final double[][] HORO_HOME = {{0, 0, 0, 0, 0, 0, 0}, {3, -0.24, -0.02, 0.0, -4, 26, 12}, {6, -0.08, -0.02, 0.0, -4, 10, 6}, {13, 0, 0, 0, 0, 0, 0}};
    static final double[][] HORO_NETWORK = {{0, 0, 0, 0, 0, 0, 0}, {3, -0.28, -0.02, 0.02, -4, 30, 14}, {6.4, 0.2, 0.08, -0.12, 6, -30, -18}, {15, 0.18, 0.06, -0.1, 4, -28, -16}, {22, 0, 0, 0, 0, 0, 0}};

    /** One ghost after another nudged off the palm, every six ticks. */
    private static double[][] horoStream() {
        double[][] rows = new double[10][];
        rows[0] = new double[] {0, -0.12, 0.09, -0.24, 12, 8, 0};
        for (int k = 0; k < 4; k++) {
            rows[1 + 2 * k] = new double[] {6 * k + 1.4, -0.13, 0.08, -0.32, 7, 9, 0};
            rows[2 + 2 * k] = new double[] {6 * k + 4.4, -0.1, 0.13, -0.2, 18, 7, -3};
        }
        rows[9] = new double[] {30, -0.12, 0.09, -0.24, 12, 8, 0};
        return rows;
    }

    record Move(double[][] track, double tremble) {
    }

    static Move move(String clip) {
        if (clip == null) {
            return null;
        }
        return switch (clip) {
            // Iron Fist: the punches' chain (a left jab, a right cross, a left hook, an overhand right)
            case "style_brawler_m1_jab", "style_brawler_m1_hook" -> new Move(GUARD, 0); // the left's blows: the right kept up
            case "style_brawler_m1_straight" -> new Move(JAB, 0); // the right cross
            case "style_brawler_love" -> new Move(LOVE, 0);
            case "style_brawler_m1_hammer" -> new Move(HAMMER, 0);
            // Kingbreaker, and two fists meeting (filmed in the third person)
            case "fist_hold", "fist_gather", "fist_dash" -> new Move(KING_HOLD, 1.1);
            case "fist_tap" -> new Move(KING_TAP, 0);
            case "fist_throw", "fist_swing", "fist_press", "fist_win" -> new Move(KING_THROW, 0);
            // the Six Powers
            case "style_six_powers_finger_r" -> new Move(SHIGAN, 0);
            case "style_six_powers_finger_l" -> new Move(BEHIND, 0);
            case "style_six_powers_storm" -> new Move(STORM, 0);
            case "style_six_powers_bachi" -> new Move(BACHI, 0);
            case "style_six_powers_shave" -> new Move(SHAVE, 0);
            case "style_six_powers_iron" -> new Move(IRON, 0);
            case "style_six_powers_paper" -> new Move(PAPER, 0);
            case "style_six_powers_king" -> new Move(KING, 0);
            case "style_six_powers_spotted" -> new Move(SPOTTED, 0);
            case "style_six_powers_rankyaku_charge" -> new Move(STORM_HAND, 0.9);
            case "style_six_powers_rankyaku" -> new Move(SWEEP_LEG, 0);
            case "style_six_powers_geppo", "style_six_powers_geppo_l" -> new Move(MOON, 0);
            // Black Leg (its tracks above)
            case "style_black_leg_poitrine" -> new Move(POITRINE, 0);
            case "style_black_leg_epaule" -> new Move(EPAULE, 0);
            case "style_black_leg_cotelette" -> new Move(COTELETTE, 0);
            case "style_black_leg_mouton" -> new Move(MOUTON, 0);
            case "style_black_leg_collier" -> new Move(COLLIER, 0);
            case "style_black_leg_gigot" -> new Move(GIGOT, 0);
            case "style_black_leg_concasse" -> new Move(CONCASSE, 0);
            case "style_black_leg_party" -> new Move(PARTY, 0);
            case "style_black_leg_anti" -> new Move(ANTI, 0);
            case "style_black_leg_hachis" -> new Move(HACHIS, 0);
            case "style_black_leg_ignite" -> new Move(BALANCE, 0);
            // the Supa fruit (its tracks above)
            case "supa_claw_1" -> new Move(SUPA_RAKE, 0);
            case "supa_claw_2" -> new Move(SUPA_SWAP, 0);
            case "supa_claw_3" -> new Move(SUPA_LIFT, 0);
            case "supa_claw_4" -> new Move(SUPA_ROUND, 0);
            case "supa_slash_r" -> new Move(SUPA_SLASH, 0);
            case "supa_slash_l" -> new Move(SUPA_OTHER, 0);
            case "supa_draw" -> new Move(SUPA_COIL, 0.5);
            case "supa_release" -> new Move(SUPA_RELEASE, 0);
            case "supa_spar" -> new Move(SUPA_CROSS, 0);
            case "supa_drill" -> new Move(SUPA_DRILL, 0.8);
            case "supa_drill_end" -> new Move(SUPA_THRUST, 0);
            case "supa_skate" -> new Move(SUPA_SKATE, 0);
            case "supa_stride" -> new Move(SUPA_STRIDE, 0);
            case "supa_spider" -> new Move(SUPA_STEEL, 0);
            case "supa_burst" -> new Move(SUPA_BURST, 0);
            case "supa_daisy" -> new Move(SUPA_LOW, 0);
            case "supa_daisy_cut" -> new Move(SUPA_PASS, 0);
            case "supa_break" -> new Move(SUPA_WHIRL, 0.3);
            case "supa_spin" -> new Move(SUPA_PIROUETTE, 0);
            case "supa_daisy_back" -> new Move(SUPA_BACK, 0);
            case "supa_break_end" -> new Move(SUPA_STOP, 0);
            // the Light fruit
            case "pika_laser" -> new Move(POINT_TAP, 0);
            case "pika_laser_charge" -> new Move(POINT, 0.4);
            case "pika_laser_fire" -> new Move(RECOIL, 0);
            case "pika_laser_end" -> new Move(POINT_END, 0);
            case "pika_yasakani" -> new Move(PUSH, 1.0);
            case "pika_yasakani_end" -> new Move(PUSH_END, 0);
            case "pika_lunge" -> new Move(THRUST, 0);
            case "pika_sword_1" -> new Move(SWEEP, 0);
            case "pika_sword_2" -> new Move(SWEEP_BACK, 0);
            case "pika_light_kick_charge" -> new Move(GATHER_LEG, 0.5);
            case "pika_light_kick", "pika_z_kick", "pika_z_slam" -> new Move(KICK, 0);
            case "pika_clones", "pika_murakumo", "pika_yata" -> new Move(THROW, 0);
            // the Gura fruit
            case "gura_punch", "magu_punch", "magu_punch_l" -> new Move(JAB, 0);
            case "gura_charge", "magu_charge", "magu_charge_l" -> new Move(DRAWN, 1.0);
            case "gura_fist_charge" -> new Move(DEEP, 1.2);
            case "gura_release", "gura_gekishin", "magu_release", "magu_release_l" -> new Move(BIG, 0);
            case "gura_shake" -> new Move(SIDE, 1.4);
            case "gura_tilt" -> new Move(TILT, 0);
            case "gura_leap" -> new Move(UP, 0.3);
            case "magu_sky" -> new Move(PUMP, 0.3);
            case "gura_slam" -> new Move(SLAM, 0);
            case "gura_tsunami" -> new Move(SIDE_QUICK, 0);
            case "gura_split", "magu_erupt" -> new Move(DOWN, 0);
            case "gura_ult_charge" -> new Move(ULT_COCK, 1.6);
            case "gura_ult_release" -> new Move(ULT_RELEASE, 0);
            case "gura_ult_drop" -> new Move(ULT_DROP, 0);
            // the Magma fruit
            case "magu_meigo_wind" -> new Move(COCKED, 0.3);
            case "magu_meigo" -> new Move(MEIGO, 0);
            case "magu_sky_end" -> new Move(UP_END, 0);
            case "magu_hound" -> new Move(THROW, 0);
            case "magu_melt" -> new Move(MELT, 0);
            case "magu_rise" -> new Move(RISE, 0);
            // 6.5.7: the Mera fruit (tools/mera_anims.py)
            case "mera_fist_charge" -> new Move(POINT, 0.8);
            case "mera_fist" -> new Move(RECOIL, 0);
            case "mera_fireflies" -> new Move(POINT_TAP, 0);
            case "mera_ace" -> new Move(SHAVE, 0);
            case "mera_lances" -> new Move(THROW, 0);
            case "mera_sun" -> new Move(UP, 0.5);
            case "mera_sun_throw" -> new Move(SLAM, 0);
            // the Yami fruit (tools/yami_anims.py)
            case "yami_reach" -> new Move(YAMI_REACH, 0);
            case "yami_rip" -> new Move(YAMI_RIP, 0);
            case "yami_vortex" -> new Move(YAMI_VORTEX, 0.8);
            case "yami_close" -> new Move(YAMI_CLOSE, 0);
            case "yami_grip" -> new Move(YAMI_GRIP, 0.4);
            case "yami_kick" -> new Move(YAMI_KICK, 0);
            case "yami_punch" -> new Move(GUARD, 0); // the left fist's: the right hand drawn in
            case "yami_slam", "yami_rain" -> new Move(SLAM, 0);
            case "yami_hole" -> new Move(DOWN, 0);
            case "yami_spread" -> new Move(YAMI_SPREAD, 0.7);
            case "yami_snap" -> new Move(YAMI_SNAP, 0);
            case "yami_liberate" -> new Move(BIG, 0);
            case "yami_call" -> new Move(UP, 0.6);
            case "yami_sink" -> new Move(MELT, 0);
            case "yami_rise" -> new Move(RISE, 0);
            case "yami_devour" -> new Move(SPREAD, 0.3);
            case "yami_ball" -> new Move(YAMI_BALL, 0.5);
            case "yami_awaken" -> new Move(YAMI_AWAKEN, 0.5);
            case "yami_world" -> new Move(UP, 0.3);
            case "yami_fist" -> new Move(YAMI_FIST, 0);
            // 3.1.9: the Ice fruit
            case "hie_partisan_raise" -> new Move(SIDE, 0.3);
            case "hie_partisan_throw" -> new Move(THROW, 0);
            case "hie_partisan_launch", "hie_ball_throw" -> new Move(PUSH_END, 0);
            case "hie_grab_reach" -> new Move(POINT, 0.2);
            case "hie_grab", "hie_road_punch" -> new Move(BIG, 0);
            case "hie_ball_gather" -> new Move(DRAWN, 0.6);
            case "hie_pheasant" -> new Move(WINGS, 0);
            case "hie_ice_age" -> new Move(DOWN, 0);
            case "hie_road_slide" -> new Move(COCKED, 0.3);
            case "hie_glove" -> new Move(GLOVE, 0.4);
            // the String fruit's own clips (tools/ito_anims.py)
            case "ito_slash_1" -> new Move(SWEEP, 0);
            case "ito_slash_2" -> new Move(SWEEP_BACK, 0);
            case "ito_shot" -> new Move(FLICK, 0);
            case "ito_burst" -> new Move(FLICKS, 0);
            case "ito_goshiki" -> new Move(RAKED, 0);
            case "ito_heat_charge" -> new Move(POINT, 0.4);
            case "ito_heat_fire" -> new Move(RECOIL, 0);
            case "ito_cage_charge" -> new Move(UP, 0.3);
            case "ito_cage_cast" -> new Move(UP_END, 0);
            case "ito_cage_close" -> new Move(DOWN, 0);
            case "ito_knight" -> new Move(LIFTED, 0);
            case "ito_parasite" -> new Move(PUPPET, 0);
            case "ito_fling" -> new Move(FLUNG, 0);
            case "ito_web" -> new Move(SPREAD, 0);
            case "ito_web_throw" -> new Move(SHOVED, 0);
            case "ito_breaker" -> new Move(BREAKER, 0);
            case "ito_sixteen" -> new Move(SIXTEEN, 0);
            // 3.5.5: the Mochi fruit's own clips (tools/mochi_anims.py)
            case "mochi_punch_1", "mochi_punch_2", "mochi_yaki_fire", "mochi_lance_fire" -> new Move(JAB, 0);
            case "mochi_lotus" -> new Move(LOTUS, 0);
            case "mochi_muddle" -> new Move(MUDDLE, 0);
            case "mochi_chestnut" -> new Move(UP_END_HELD, 0);
            case "mochi_buzz" -> new Move(BUZZ, 0);
            case "mochi_yaki_charge", "mochi_lance_charge" -> new Move(DEEP, 1.2);
            case "mochi_awaken" -> new Move(DOWN, 0);
            case "mochi_donuts" -> new Move(POINT, 0.4);
            // 3.6.6: Power Mochi: the arms flung out as the donuts burst out; each punch a point of the arm on its side
            case "mochi_power" -> new Move(UP_DOWN, 0);
            case "mochi_lasso" -> new Move(THROW, 0);
            case "mochi_lasso_hold" -> new Move(RAISED, 0); // 4.8.2: the lasso whirled overhead while X is held
            case "mochi_claw" -> new Move(UP_DOWN, 0); // 4.8.2: X: the hand thrust down at the spot, flung up as the claw bursts out
            case "mochi_oblivion" -> new Move(DOWN, 0);
            case "mochi_storm" -> new Move(PUSH, 0.6);
            case "mochi_power_1", "mochi_power_2" -> new Move(POINT, 0);
            // the Tori Tori no Mi's (tools/phoenix_anims.py): Phoenix Bullets' pointing hand (trembling with each bullet), Blue Flames'
            // circle and thrust, Majestic Kick's balance and fling
            case "phoenix_bullets" -> new Move(PHOENIX_BULLETS, 0.4);
            case "phoenix_blue_flames" -> new Move(PHOENIX_FLAMES, 0);
            case "phoenix_burst" -> new Move(PHOENIX_BURST, 0.1);
            case "phoenix_majestic" -> new Move(PHOENIX_KICK, 0);
            // the Gates of Control (server/WillGates): the hand thrust down, palm to the ground, held while the seal forms
            case "will_gate" -> new Move(PALM_DOWN, 0.5);
            case "conqueror_tap_stare" -> new Move(WillHands.NOBODY_TAP, 0); // the Conqueror's Haki tapped before a will is found
            // 5.2.8: the Soru fruit's (tools/soru_anims.py): Prometheus's fire (the hand swept across, then pointing where he burns,
            // trembling), Soul Pocus (thrust out onto the face, then the elbow giving as the soul comes, tugging); Zeus is held in the
            // left hand (the game draws no left hand in first person: he is drawn held out there)
            case "soru_beam" -> new Move(SORU_BEAM, 0.3);
            case "soru_grab" -> new Move(THRUST, 0);
            case "soru_pull" -> new Move(SORU_PULL, 0.6);
            case "soru_heaven" -> new Move(SORU_HEAVEN, 0); // 5.2.9: Heavenly Fire
            case "soru_blitz" -> new Move(SORU_BLITZ, 0.5); // 5.3.1: Heavenly Feuer Blitz (straining against the storm)
            case "soru_ride" -> new Move(SORU_RIDE, 0); // 5.3.0: Thundercloud Rider (steady: the tremble is a shake, not a sway)
            // 5.8.6: the common and uncommon fruits' own clips (tools/lesser_anims.py): the springs' punch and wind-up and launch, the
            // hops, the cannon's dive; the wheels' ride and strike; the bomb's push
            case "bane_punch", "shari_strike" -> new Move(JAB, 0);
            case "bane_coil" -> new Move(MELT, 0.3);
            case "bane_launch" -> new Move(UP, 0);
            case "bane_hop" -> new Move(KICK, 0);
            case "bane_cannon", "bomu_propel" -> new Move(THRUST, 0);
            case "shari_drive" -> new Move(COCKED, 0.25);
            case "uo_air_pressure" -> new Move(UO_PALMS, 0);
            case "uo_blast_breath" -> new Move(UO_BREATH, 0.6);
            case "uo_wind_force" -> new Move(SWEEP_LATE, 0);
            case "uo_burst" -> new Move(UO_BURST, 0);
            case "uo_embers" -> new Move(UO_EMBERS, 0);
            case "uo_send" -> new Move(UO_SEND, 0);
            case "horo_negative" -> new Move(HORO_NEGATIVE, 0);
            case "horo_stream" -> new Move(HORO_STREAM, 0);
            case "horo_lower" -> new Move(HORO_LOWER, 0);
            case "horo_mini" -> new Move(HORO_MINI, 0);
            case "horo_snap" -> new Move(HORO_SNAP, 0);
            case "horo_toku" -> new Move(HORO_TOKU, 0.3);
            case "horo_leave" -> new Move(HORO_LEAVE, 0);
            case "horo_home" -> new Move(HORO_HOME, 0);
            case "horo_network" -> new Move(HORO_NETWORK, 0);
            case "find_dial_raise" -> new Move(DIAL_RAISE, 0);
            case "find_dial_take" -> new Move(DIAL_TAKE, 0);
            case "find_dial_blast" -> new Move(DIAL_BLAST, 0);
            case "find_cuffs_snap" -> new Move(CUFFS_SNAP, 0);
            case "kuku_convert" -> new Move(KUKU_TOSS, 0);
            case "kuku_sweep" -> new Move(KUKU_SWEEP, 0);
            case "kuku_meal" -> new Move(KUKU_MEAL, 0);
            case "kuku_feast" -> new Move(KUKU_FEAST, 0);
            case "beri_split" -> new Move(BERI_SPLIT, 0);
            case "beri_clap", "beri_scatter" -> new Move(BERI_CLAP, 0);
            case "beri_strike" -> new Move(BERI_STRIKE, 0);
            // 6.2.7: the Ushi Ushi no Mi's human moves (tools/ushi_anims.py)
            case "ushi_shigan" -> new Move(SHIGAN, 0);
            case "ushi_shigan_l" -> new Move(BEHIND, 0);
            case "ushi_rankyaku" -> new Move(USHI_KICK, 0);
            case "ushi_rankyaku_l" -> new Move(USHI_KICK_L, 0);
            case "ushi_soru" -> new Move(USHI_SORU, 0);
            case "ushi_one_two" -> new Move(USHI_ONE_TWO, 0);
            // 6.2.8: the Neko Neko no Mi's human moves (tools/lucci_anims.py)
            case "lucci_shigan" -> new Move(SHIGAN, 0);
            case "lucci_rankyaku" -> new Move(USHI_KICK, 0);
            case "lucci_soru" -> new Move(USHI_SORU, 0);
            case "lucci_tekkai" -> new Move(LUCCI_TEKKAI, 0.2);
            case "lucci_kamie" -> new Move(LUCCI_KAMIE, 0);
            case "lucci_cross_cut" -> new Move(LUCCI_CROSS, 0);
            // 6.7.9: the Suna Suna no Mi's (their tracks above)
            case "noro_photon" -> new Move(NORO_PHOTON, 0);
            case "noro_beam", "noro_spread" -> new Move(NORO_HOLD, 0.6);
            case "noro_end" -> new Move(NORO_END, 0);
            case "noro_mirror" -> new Move(NORO_MIRROR, 0);
            case "noro_send" -> new Move(JAB, 0);
            case "noro_snap" -> new Move(NORO_SNAP, 0);
            case "noro_field" -> new Move(NORO_FIELD, 0);
            case "noro_fold" -> new Move(NORO_FOLD, 0);
            case "suna_gather" -> new Move(SUNA_GATHER, 0.5);
            case "suna_spada" -> new Move(SUNA_SPADA, 0);
            case "suna_la_spada" -> new Move(SUNA_LA_SPADA, 0);
            case "suna_barjan" -> new Move(SUNA_BARJAN, 0);
            case "suna_sables" -> new Move(SUNA_SABLES, 0.8);
            case "suna_throw" -> new Move(SUNA_THROW, 0);
            case "suna_pesado" -> new Move(SUNA_PESADO, 0);
            case "suna_girasole" -> new Move(SUNA_GIRASOLE, 0);
            case "suna_ground_death" -> new Move(SUNA_DEATH, 0);
            case "suna_recover", "suna_reform", "suna_flight" -> new Move(ZERO, 0);
            case "jiki_open" -> new Move(JIKI_OPEN, 0);
            case "jiki_catch" -> new Move(JIKI_CATCH, 0);
            case "jiki_call" -> new Move(JIKI_CALL, 0);
            case "jiki_lob" -> new Move(JIKI_LOB, 0);
            case "jiki_crush" -> new Move(JIKI_CRUSH, 0.2);
            case "jiki_punch" -> new Move(JIKI_PUNCH, 0.15);
            case "jiki_grab" -> new Move(JIKI_GRAB, 0.35);
            case "jiki_join" -> new Move(JIKI_JOIN, 0);
            case "scrap_form" -> new Move(SCRAP_FORM, 0.5);
            case "scrap_fire" -> new Move(SCRAP_FIRE, 0.6);
            case "scrap_fold" -> new Move(SCRAP_FOLD, 0);
            case "scrap_boots" -> new Move(SCRAP_BOOTS, 0.2);
            case "scrap_rest" -> new Move(ZERO, 0);
            default -> WillHands.move(clip); // the Conqueror's Haki of each will
        };
    }

    /** Whether {@code clip} moves the first-person hand. */
    public static boolean moves(String clip) {
        return move(clip) != null;
    }

    static double smooth(double t) {
        double u = t < 0.0 ? 0.0 : t > 1.0 ? 1.0 : t;
        return u * u * (3.0 - 2.0 * u);
    }

    /**
     * The hand's move {@code ticks} into {@code clip} into {@code out} (6: dx, dy, dz, pitch, yaw, roll); all zero for a clip that does
     * not move it. A held pose trembles ({@code ticks} drives it).
     */
    public static void at(String clip, double ticks, double[] out) {
        java.util.Arrays.fill(out, 0.0);
        Move m = move(clip);
        if (m == null) {
            return;
        }
        double[][] tr = m.track;
        int k = 0;
        while (k + 1 < tr.length && ticks >= tr[k + 1][0]) {
            k++;
        }
        double[] a = tr[k];
        double[] b = k + 1 < tr.length ? tr[k + 1] : tr[k];
        double t = b == a ? 1.0 : smooth((ticks - a[0]) / Math.max(1.0E-6, b[0] - a[0]));
        if (ticks < tr[0][0]) {
            t = 0.0;
        }
        for (int i = 0; i < 6; i++) {
            out[i] = a[i + 1] + (b[i + 1] - a[i + 1]) * t;
        }
        double last = tr[tr.length - 1][0];
        if (m.tremble > 0.0 && ticks > last) {
            double w = m.tremble;
            out[0] += 0.006 * w * Math.sin(ticks * 2.9);
            out[1] += 0.006 * w * Math.sin(ticks * 3.7 + 1.0);
            out[3] += 1.6 * w * Math.sin(ticks * 3.3 + 2.0);
            out[5] += 1.2 * w * Math.sin(ticks * 2.6);
        }
    }

    /** {@code from} blended to {@code to} by {@code t} (0 to 1, eased) into {@code out}. */
    public static void blend(double[] from, double[] to, double t, double[] out) {
        double s = smooth(t);
        for (int i = 0; i < 6; i++) {
            out[i] = from[i] + (to[i] - from[i]) * s;
        }
    }

    /**
     * A point of the hand's view space {@code v} (x right, y up, z toward the eye) moved as the hand is by {@code m}: turned about
     * {@link #PIVOT} (yaw, then pitch, then roll, as PoseStack's turns stack) and shifted, into {@code out}.
     */
    public static void apply(double[] m, double[] v, double[] out) {
        double x = v[0] - PIVOT[0];
        double y = v[1] - PIVOT[1];
        double z = v[2] - PIVOT[2];
        double rz = Math.toRadians(m[5]);
        double nx = x * Math.cos(rz) - y * Math.sin(rz);
        double ny = x * Math.sin(rz) + y * Math.cos(rz);
        x = nx;
        y = ny;
        double rx = Math.toRadians(m[3]);
        ny = y * Math.cos(rx) - z * Math.sin(rx);
        double nz = y * Math.sin(rx) + z * Math.cos(rx);
        y = ny;
        z = nz;
        double ry = Math.toRadians(m[4]);
        nx = x * Math.cos(ry) + z * Math.sin(ry);
        nz = -x * Math.sin(ry) + z * Math.cos(ry);
        out[0] = nx + PIVOT[0] + m[0];
        out[1] = y + PIVOT[1] + m[1];
        out[2] = nz + PIVOT[2] + m[2];
    }
}
