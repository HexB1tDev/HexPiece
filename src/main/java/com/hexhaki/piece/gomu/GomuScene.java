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
package com.hexhaki.piece.gomu;

import com.hexhaki.piece.dragon.FireMesh;

/**
 * The Nika fruit's stretched arms put together, the same for the game (client/gomu/GomuFx) and the previews: a rubber arm in the player's
 * own skin with the player's own hand at the end, bare or coated in Armament (black, a steel light on its edges, the Ryou's colour round
 * it), and the Gatling's storm of them. The modelled fist is the Bajrang Gun's alone (bajrang/BajrangArt). Eye-centred coordinates; pure.
 */
public final class GomuScene {
    private GomuScene() {
    }

    /** What the arms are drawn with: the skin's quads, and what glows of the coat. */
    public interface Out {
        /** The arm's own layer of the skin, and its outer one (null when the player hides it). */
        GomuArm.Skin arm();

        GomuArm.Skin sleeve();

        FireMesh.Sink coat();
    }

    static final double[] E = new double[3];
    static final double[] F = new double[3];
    static final double[] U = new double[3];
    /** How far past the middle of a blow of radius 1 the hand's end is: where the blow lands. */
    static final double FRONT = 0.85;

    /** Half the width of the hand of a blow of radius {@code r} (blocks): the player's own, at most a little swollen by the hardest. */
    public static double hand(double r) {
        return GomuArm.HAND * (1.0 + 0.6 * GomuClock.clamp((r - GomuClock.HAND) / 0.5, 0.0, 1.0));
    }

    /**
     * One arm from the shoulder {@code s} to the hand of a blow whose middle is at {@code m} and whose radius is {@code r}, the hand along
     * ({@code fx}, {@code fy}, {@code fz}) (unit), its back toward {@code up} turned {@code twist} radians round its way.
     * {@code coat} 0 to 1: how far Armament has spread over it; {@code rim} the Ryou's colour or 0; {@code detail} 0 the fewest faces, 1, 2.
     */
    public static void limb(Out out, double[] s, double[] m, double fx, double fy, double fz, double[] up, double twist, double r, GomuArm.Shape shape,
                            boolean left, boolean slim, double coat, int rim, int detail) {
        double half = hand(r) * (0.35 + 0.65 * GomuArm.thickness);
        double tall = GomuArm.handLong(half);
        double back = Math.max(tall * 0.5, r * FRONT) - tall;
        F[0] = fx;
        F[1] = fy;
        F[2] = fz;
        for (int c = 0; c < 3; c++) {
            E[c] = m[c] + F[c] * back;
        }
        // the back of the hand square to its way, turned round it
        double d = up[0] * fx + up[1] * fy + up[2] * fz;
        double ux = up[0] - fx * d;
        double uy = up[1] - fy * d;
        double uz = up[2] - fz * d;
        double l = Math.sqrt(ux * ux + uy * uy + uz * uz);
        if (l < 1.0E-5) {
            ux = Math.abs(fy) > 0.9 ? 1.0 : 0.0;
            uy = Math.abs(fy) > 0.9 ? 0.0 : 1.0;
            uz = 0.0;
            d = ux * fx + uy * fy;
            ux -= fx * d;
            uy -= fy * d;
            uz -= fz * d;
            l = Math.sqrt(ux * ux + uy * uy + uz * uz);
        }
        ux /= l;
        uy /= l;
        uz /= l;
        double c = Math.cos(twist);
        double n = Math.sin(twist);
        U[0] = ux * c + (fy * uz - fz * uy) * n;
        U[1] = uy * c + (fz * ux - fx * uz) * n;
        U[2] = uz * c + (fx * uy - fy * ux) * n;
        boolean few = detail == 0;
        GomuArm.turn = twist;
        try {
            if (out.arm() != null) {
                GomuArm.arm(out.arm(), s, E, up, shape, left, slim, false, half, coat, few);
                GomuArm.hand(out.arm(), E, F, U, half, left, slim, false, coat);
            }
            if (out.sleeve() != null && !few) {
                GomuArm.arm(out.sleeve(), s, E, up, shape, left, slim, true, half, coat, false);
                GomuArm.hand(out.sleeve(), E, F, U, half, left, slim, true, coat);
            }
        } finally {
            GomuArm.turn = 0.0;
        }
        if (coat > 0.0 && out.coat() != null) {
            GomuArm.shine(out.coat(), E, F, U, half, slim, GomuClock.smooth(coat), rim);
        }
    }

    static final double[] FLURRY = new double[GomuClock.FLURRY_SIZE];
    static final double[] M = new double[3];
    static final double[] FROM = new double[3];
    static final GomuArm.Shape BOWED = new GomuArm.Shape();

    /**
     * The Gatling {@code t} in: its hands flying from the two shoulders ({@code right}, {@code left}) along the look ({@code look}) from the
     * eye's line ({@code eye}: where it starts), {@code side} the way to the user's right, {@code up} square to both, {@code reach} how far
     * they go, {@code ending} how long ago it was let go (negative: still held). Every arm bows out of the storm's middle on its way and
     * comes back into it, so together they are a bulb of rubber round the look's line, open in its middle.
     */
    public static void gatling(Out out, double[] right, double[] left, double[] eye, double[] look, double[] side, double[] up, double t, double reach,
                               int seed, double ending, boolean slim, double coat, int rim, FireMesh.Sink fx) {
        for (int i = 0; i < GomuClock.FISTS; i++) {
            GomuClock.flurry(i, t, reach, seed, ending, FLURRY);
            if (FLURRY[4] <= 0.02) {
                continue;
            }
            boolean l = (i & 1) == 1;
            double[] s = l ? left : right;
            double lane = (l ? -1.0 : 1.0) * 0.03 * FireMesh.rand(seed + i, 7);
            double drop = (FireMesh.rand(seed + i, 8) - 0.5) * 0.03;
            double off = Math.max(1.0E-4, Math.hypot(FLURRY[1], FLURRY[2]));
            // bowed to its own side of the storm, the way it lands off the line
            double bow = 0.5 * FLURRY[6] * Math.min(1.0, reach / 6.0);
            double bs = bow * (FLURRY[1] / off + (l ? -0.5 : 0.5));
            double bu = bow * FLURRY[2] / off;
            BOWED.clear();
            BOWED.bx = side[0] * bs + up[0] * bu;
            BOWED.by = side[1] * bs + up[1] * bu;
            BOWED.bz = side[2] * bs + up[2] * bu;
            for (int k = 0; k < 3; k++) {
                FROM[k] = s[k] + side[k] * lane + up[k] * drop;
                double line = eye[k] + look[k] * FLURRY[0] + side[k] * FLURRY[1] + up[k] * FLURRY[2];
                // out of the shoulder and onto the look's line as it goes
                double join = GomuClock.smooth(FLURRY[0] / Math.min(4.0, reach));
                double own = s[k] + look[k] * FLURRY[0] + side[k] * (lane + FLURRY[1] * 0.3) + up[k] * (drop + FLURRY[2] * 0.3);
                M[k] = own + (line - own) * join;
            }
            double dx = M[0] - FROM[0];
            double dy = M[1] - FROM[1];
            double dz = M[2] - FROM[2];
            double d = Math.sqrt(dx * dx + dy * dy + dz * dz);
            if (d < STUB) {
                continue;
            }
            dx /= d;
            dy /= d;
            dz /= d;
            // the hand comes in along the end of the bow, not along the straight line to the shoulder
            double hx = dx - 4.0 * BOWED.bx / d;
            double hy = dy - 4.0 * BOWED.by / d;
            double hz = dz - 4.0 * BOWED.bz / d;
            double hl = Math.sqrt(hx * hx + hy * hy + hz * hz);
            GomuArm.thickness = 0.85;
            try {
                limb(out, FROM, M, hx / hl, hy / hl, hz / hl, up, FLURRY[5], FLURRY[3], BOWED, l, slim, coat, rim, 0);
            } finally {
                GomuArm.thickness = 1.0;
            }
            if (fx == null) {
                continue;
            }
            double landed = FLURRY[7];
            if (landed < 0.0 && FLURRY[0] > reach * 0.3) {
                // the air a hand this fast drags with it
                for (int k = 0; k < 2; k++) {
                    double at = (k - 0.5) * 0.16;
                    FireMesh.streak(fx, M[0] + side[0] * at, M[1] + side[1] * at, M[2] + side[2] * at, hx / hl, hy / hl, hz / hl, 1.7, 0.03, 0xE8F1FF, 0.6);
                }
            } else if (landed >= 0.0 && landed < POP) {
                // where it is all the way out, the air snaps
                double u = landed / POP;
                GomuArt.ring(fx, M[0] + dx * 0.3, M[1] + dy * 0.3, M[2] + dz * 0.3, -dx, -dy, -dz, 0.14 + 0.5 * (1.0 - (1.0 - u) * (1.0 - u)),
                    0.16 * (1.0 - 0.5 * u), 0.1, rim != 0 && (i & 2) == 0 ? rim : 0xFFFFFF, 0.8 * (1.0 - u));
            }
        }
        if (fx != null && ending < 0.0) {
            // rings of air driven down the middle of it, one after another
            for (int k = 0; k < 3; k++) {
                double u = (t * 0.16 + k / 3.0) % 1.0;
                double at = reach * (0.22 + 0.78 * u);
                GomuArt.ring(fx, eye[0] + look[0] * at, eye[1] + look[1] * at - 0.2 * (1.0 - u), eye[2] + look[2] * at, -look[0], -look[1], -look[2],
                    (0.75 + 0.75 * u) * Math.min(1.0, 0.4 + reach / 12.0), 0.22, 0.16, 0xFFFFFF, 0.4 * Math.sin(Math.PI * u) * Math.min(1.0, t / 5.0));
            }
        }
    }

    /** The first person's storm: how thick its arms are at the hand, how much thicker all the way out, how thin
     * beside the eye; its open middle (blocks at full reach). */
    static final double NEAR_THICK = 0.72;
    static final double NEAR_FAR = 1.5;
    static final double NEAR_ROOT = 0.09;
    static final double NEAR_OPEN = 0.42;
    static final double NEAR_STUB = 0.45;

    /**
     * The Gatling as its own user sees it, {@code t} in: fists, big and square, leaping from round the view's lower edge to all round the
     * look's line and back, left and right by turns, the middle left open to aim by. Its arms are bare rubber drawn out to slender cords
     * toward the eye ({@link GomuArm#root}, {@link GomuArm#bare}), so what fills the view is the fists. As {@link #gatling}'s otherwise.
     */
    public static void gatlingNear(Out out, double[] eye, double[] look, double[] side, double[] up, double t, double reach, int seed, double ending,
                                   boolean slim, double coat, int rim, FireMesh.Sink fx) {
        for (int i = 0; i < GomuClock.FISTS; i++) {
            GomuClock.flurry(i, t, reach, seed, ending, FLURRY);
            if (FLURRY[4] <= 0.02) {
                continue;
            }
            boolean l = (i & 1) == 1;
            double s = l ? -1.0 : 1.0;
            double out0 = FLURRY[6];
            // where it lands: all round the line, never on it; where it comes from: the view's lower edge, out of sight
            double ax = s * (NEAR_OPEN + 0.95 * Math.abs(FLURRY[1])) * out0;
            double ay = 1.25 * FLURRY[2];
            double x0 = s * (0.3 + 0.5 * FireMesh.rand(seed + i, 7));
            double y0 = -0.3 - 0.34 * FireMesh.rand(seed + i, 8);
            for (int k = 0; k < 3; k++) {
                FROM[k] = eye[k] + look[k] * 0.1 + side[k] * x0 + up[k] * y0;
                M[k] = eye[k] + look[k] * (0.1 + FLURRY[0]) + side[k] * (x0 * (1.0 - out0) + ax) + up[k] * (y0 * (1.0 - out0) + ay);
            }
            double dx = M[0] - FROM[0];
            double dy = M[1] - FROM[1];
            double dz = M[2] - FROM[2];
            double d = Math.sqrt(dx * dx + dy * dy + dz * dz);
            if (d < NEAR_STUB) {
                continue;
            }
            dx /= d;
            dy /= d;
            dz /= d;
            GomuArm.thickness = NEAR_THICK * (1.0 + NEAR_FAR * out0 * GomuClock.clamp((reach - 2.0) / 8.0, 0.0, 1.0));
            GomuArm.root = NEAR_ROOT;
            GomuArm.bare = true;
            try {
                limb(out, FROM, M, dx, dy, dz, up, FLURRY[5], 0.5, BOWED.clear(), l, slim, coat, rim, 0);
            } finally {
                GomuArm.thickness = 1.0;
                GomuArm.root = 1.0;
                GomuArm.bare = false;
            }
            if (fx == null) {
                continue;
            }
            double landed = FLURRY[7];
            if (landed < 0.0) {
                // the air a fist this fast drags with it
                for (int k = 0; k < 3; k++) {
                    double a = k * 2.1 + i;
                    double sx = Math.cos(a) * 0.2;
                    double sy = Math.sin(a) * 0.2;
                    FireMesh.streak(fx, M[0] + side[0] * sx + up[0] * sy, M[1] + side[1] * sx + up[1] * sy, M[2] + side[2] * sx + up[2] * sy, dx, dy, dz,
                        1.0 + 1.6 * out0, 0.022, 0xF2F7FF, 0.7);
                }
            } else if (landed < POP) {
                // where it is all the way out, the air snaps
                double u = landed / POP;
                GomuArt.ring(fx, M[0] + dx * 0.35, M[1] + dy * 0.35, M[2] + dz * 0.35, -dx, -dy, -dz, 0.2 + 0.42 * (1.0 - (1.0 - u) * (1.0 - u)),
                    0.1 * (1.0 - 0.6 * u), 0.06, rim != 0 && (i & 2) == 0 ? rim : 0xFFFFFF, 0.75 * (1.0 - u));
            }
        }
    }

    /** An arm of the storm shorter than this is lost among the others at the shoulder (blocks): it is not drawn. */
    static final double STUB = 1.0;
    /** How long the air's snap at the end of a punch is seen (ticks). */
    static final double POP = 1.9;
}
