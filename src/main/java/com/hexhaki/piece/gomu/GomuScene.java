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

import com.hexhaki.piece.bajrang.BajrangArt;
import com.hexhaki.piece.bajrang.BajrangHand;
import com.hexhaki.piece.dragon.FireMesh;

/**
 * The base form's arms and fists put together, the same for the game (client/gomu/GomuFx) and the previews: a rubber arm in the player's
 * own skin with its fist at the end, bare (the skin's own colour, shaded in bands) or coated in Armament (black steel, the Ryou's colour
 * round it), and the Gatling's storm of them. Eye-centred coordinates; pure.
 */
public final class GomuScene {
    private GomuScene() {
    }

    /** What the arms are drawn with: the skin's quads, the bare fists (coloured quads the hand's own texel multiplies), the solid black. */
    public interface Out {
        /** The arm's own layer of the skin, and its outer one (null when the player hides it). */
        GomuArm.Skin arm();

        GomuArm.Skin sleeve();

        FireMesh.Sink bare();

        FireMesh.Sink coat();
    }

    static final double[] E = new double[3];
    static final double[] F = new double[3];
    static final double[] U = new double[3];

    /**
     * One arm from the shoulder {@code s} to the fist whose middle is at {@code m}, its radius {@code r}, the knuckles along ({@code fx},
     * {@code fy}, {@code fz}) (unit), the back of the hand toward {@code up} turned {@code twist} radians round the knuckles' way.
     * {@code coat} 0 to 1: how far Armament has spread over it; {@code rim} the Ryou's colour or 0; {@code detail} 0 the fewest faces, 1, 2.
     */
    public static void limb(Out out, double[] s, double[] m, double fx, double fy, double fz, double[] up, double twist, double r, GomuArm.Shape shape,
                            boolean left, boolean slim, double coat, int rim, int detail) {
        // the arm runs into the back of the fist
        E[0] = m[0] - fx * r * 0.85;
        E[1] = m[1] - fy * r * 0.85;
        E[2] = m[2] - fz * r * 0.85;
        double wrist = BajrangHand.WRIST_RADIUS * r;
        boolean few = detail == 0;
        if (out.arm() != null) {
            GomuArm.arm(out.arm(), s, E, up, shape, left, slim, false, wrist, coat, few);
        }
        if (out.sleeve() != null && !few) {
            GomuArm.arm(out.sleeve(), s, E, up, shape, left, slim, true, wrist, coat, false);
        }
        fist(out, m, fx, fy, fz, up, twist, r, left, coat, rim, detail);
    }

    /** The fist alone. */
    public static void fist(Out out, double[] m, double fx, double fy, double fz, double[] up, double twist, double r, boolean left, double coat, int rim,
                            int detail) {
        F[0] = fx;
        F[1] = fy;
        F[2] = fz;
        // the back of the hand square to the knuckles' way, turned round it
        double d = up[0] * fx + up[1] * fy + up[2] * fz;
        double ux = up[0] - fx * d;
        double uy = up[1] - fy * d;
        double uz = up[2] - fz * d;
        double c = Math.cos(twist);
        double n = Math.sin(twist);
        U[0] = ux * c + (fy * uz - fz * uy) * n;
        U[1] = uy * c + (fz * ux - fx * uz) * n;
        U[2] = uz * c + (fx * uy - fy * ux) * n;
        BajrangHand.Mesh mesh = detail == 0 ? BajrangHand.small() : BajrangHand.mesh(detail > 1);
        if (coat < 1.0 && out.bare() != null) {
            BajrangArt.fist(out.bare(), m[0], m[1], m[2], F, U, r, 0.0, 0, mesh, left);
        }
        if (coat > 0.0 && out.coat() != null) {
            // the black runs from the knuckles back over the skin: only the coated part is drawn, a hair over it
            double over = coat < 1.0 ? 1.012 : 1.0;
            BajrangArt.fist(coat < 1.0 ? spread(out.coat(), coat) : out.coat(), m[0], m[1], m[2], F, U, r * over, 1.0, rim, mesh, left);
        }
    }

    private static final class Spread implements FireMesh.Sink {
        FireMesh.Sink to;
        int alpha;
        final int[] c = new int[4];

        @Override
        public void quad(double[] xyz, int[] argb) {
            for (int k = 0; k < 4; k++) {
                this.c[k] = this.alpha << 24 | argb[k] & 0xFFFFFF;
            }
            this.to.quad(xyz, this.c);
        }
    }

    private static final Spread SPREAD = new Spread();

    /** The coat coming on: the black fading in over the skin. */
    static FireMesh.Sink spread(FireMesh.Sink to, double coat) {
        SPREAD.to = to;
        SPREAD.alpha = (int) Math.round(254.0 * GomuClock.smooth(coat));
        return SPREAD;
    }

    static final double[] FLURRY = new double[5];
    static final double[] M = new double[3];
    static final double[] FROM = new double[3];
    static final GomuArm.Shape STRAIGHT = new GomuArm.Shape();

    /**
     * The Gatling {@code t} in: its fists flying from the two shoulders ({@code right}, {@code left}) along the look ({@code lx}, {@code ly},
     * {@code lz}) from the eye's line ({@code ex}, {@code ey}, {@code ez}: where it starts), {@code side} the way to the user's right,
     * {@code up} square to both, {@code reach} how far they go, {@code ending} how long ago it was let go (negative: still held); {@code near}: the first person's, its
     * arms rounder and thinner, their roots kept low.
     */
    public static void gatling(Out out, double[] right, double[] left, double[] eye, double[] look, double[] side, double[] up, double t, double reach,
                               int seed, double ending, boolean slim, double coat, int rim, FireMesh.Sink fx, boolean near) {
        STRAIGHT.clear();
        for (int i = 0; i < GomuClock.FISTS; i++) {
            GomuClock.flurry(i, t, reach, seed, ending, FLURRY);
            if (FLURRY[4] <= 0.02) {
                continue;
            }
            boolean l = (i & 1) == 1;
            double[] s = l ? left : right;
            // each arm out of its own spot round the shoulder, so they fan out of it
            double jx = (FireMesh.rand(seed + i, 7) - 0.5) * 0.16;
            double jy = (FireMesh.rand(seed + i, 8) - 0.5) * 0.2 - (near ? 0.12 : 0.0);
            for (int k = 0; k < 3; k++) {
                FROM[k] = s[k] + side[k] * jx + up[k] * jy;
                double line = eye[k] + look[k] * FLURRY[0] + side[k] * FLURRY[1] + up[k] * FLURRY[2];
                // out of the shoulder and onto the look's line as it goes
                double join = GomuClock.smooth(FLURRY[0] / Math.min(4.0, reach));
                double own = s[k] + look[k] * FLURRY[0] + side[k] * (jx + FLURRY[1] * 0.3) + up[k] * (jy + FLURRY[2] * 0.3);
                M[k] = own + (line - own) * join;
            }
            double dx = M[0] - FROM[0];
            double dy = M[1] - FROM[1];
            double dz = M[2] - FROM[2];
            double d = Math.sqrt(dx * dx + dy * dy + dz * dz);
            if (d < 0.1) {
                continue;
            }
            dx /= d;
            dy /= d;
            dz /= d;
            GomuArm.thickness = near ? 0.72 : 1.0;
            GomuArm.soft = near;
            limb(out, FROM, M, dx, dy, dz, up, l ? 0.35 : -0.35, FLURRY[3], STRAIGHT, l, slim, coat, rim, 0);
            GomuArm.thickness = 1.0;
            GomuArm.soft = false;
            if (fx != null && FLURRY[0] > reach * 0.35) {
                // the air a fist this fast drags with it
                FireMesh.streak(fx, M[0] + dx * 0.1, M[1] + dy * 0.1 + 0.0, M[2] + dz * 0.1, dx, dy, dz, 1.4, 0.035, 0xDDEBFF, 0.55);
            }
        }
    }
}
