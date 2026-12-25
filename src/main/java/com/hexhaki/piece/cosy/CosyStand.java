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

/**
 * Two of the scenes' bodies ({@link CosyBody}) out of bed (pure): standing, dancing or carried, with whole legs, bent at the knee. The frame
 * is stood up with them: r to the player's right, u ahead of them, h up from the ground they stand on, so that a body of {@link
 * CosyScene#ROLL} 0 stands upright facing u, one of 180 faces them.
 */
public final class CosyStand {
    /** The legs of a moment: the soles and the way the knees point, right and left (r, u, h each): the spouse's from {@link #HERS}, the player's from {@link #MINE}. */
    public static final int LEGS = 24;
    public static final int HERS = 0;
    public static final int MINE = 12;

    private CosyStand() {
    }

    /** Puts {@code body} with its hips' middle at (r, u, h): rolled about its length, its head tilted to the left, leaning ahead of u (degrees). */
    static void put(double[] c, int body, double r, double u, double h, double roll, double tilt, double pitch) {
        c[CosyScene.STANDS] = 1.0;
        c[body] = 0.0;
        c[body + 1] = 0.0;
        c[body + 2] = 0.0;
        c[body + CosyScene.ROLL] = roll;
        c[body + CosyScene.TILT] = tilt;
        c[body + CosyScene.PITCH] = pitch;
        double[] hips = new double[3];
        CosyScene.body(c, body, 0.0, 12.0, 0.0, hips);
        c[body] = r - hips[0];
        c[body + 1] = u - hips[1];
        c[body + 2] = h - hips[2];
    }

    /** Turns the head of {@code body} to look at (r, u, h), {@code k} of the way there, as far as a neck goes. */
    static void gaze(double[] c, int body, double r, double u, double h, double k) {
        gaze(c, body, r, u, h, k, 38.0);
    }

    /** ... a neck that goes {@code back} degrees back. */
    static void gaze(double[] c, int body, double r, double u, double h, double k, double back) {
        double[] o = new double[3];
        double[] at = new double[3];
        CosyScene.body(c, body, 0.0, -4.0, 0.0, o);
        double[] way = {r - o[0], u - o[1], h - o[2]};
        CosyLimb.unit(way);
        double[] own = new double[3];
        for (int i = 0; i < 3; i++) {
            CosyScene.body(c, body, i == 0 ? 1.0 : 0.0, -4.0 + (i == 1 ? 1.0 : 0.0), i == 2 ? 1.0 : 0.0, at);
            double[] axis = {at[0] - o[0], at[1] - o[1], at[2] - o[2]};
            CosyLimb.unit(axis);
            own[i] = CosyLimb.dot(way, axis);
        }
        double nod = Math.toDegrees(Math.asin(Math.max(-1.0, Math.min(1.0, own[1]))));
        double turn = Math.toDegrees(Math.atan2(-own[0], -own[2]));
        c[body + CosyScene.NOD] += (Math.max(-back, Math.min(42.0, nod)) - c[body + CosyScene.NOD]) * k;
        c[body + CosyScene.TURN] += (Math.max(-58.0, Math.min(58.0, turn)) - c[body + CosyScene.TURN]) * k;
    }

    /** Both legs of {@code body}, its trousers over them. */
    public static void legs(double[] c, double[] legs, int body, CosyBody.Figure f, CosyLimb.Sink to) {
        boolean mine = body == CosyScene.ME;
        double wide = (mine ? CosyScene.MINE : c[CosyScene.WIDE]) / 16.0;
        double tall = (mine ? CosyScene.MINE : c[CosyScene.TALL]) / 16.0;
        double[] hip = new double[3];
        CosyLimb.Sink shape = CosyBody.curved(f, to);
        for (int side = 0; side < 2; side++) {
            int at = (mine ? MINE : HERS) + side * 6;
            CosyScene.body(c, body, (side == 0 ? -1.0 : 1.0) * (1.9 + 2.0 * (f.hips() - 1.0)), 12.0, 0.0, hip);
            double[] sole = {legs[at], legs[at + 1], legs[at + 2]};
            double[] knee = {legs[at + 3], legs[at + 4], legs[at + 5]};
            for (int over = 0; over < 2; over++) {
                CosyLimb.leg(hip, sole, knee, wide, tall, f.hips(), side == 0, over == 1, shape);
            }
        }
    }

    /** A sole at (r, u, h) and its knee's way. */
    static void leg(double[] legs, int at, double k, double r, double u, double h, double kr, double ku, double kh) {
        double[] want = {r, u, h, kr, ku, kh};
        for (int i = 0; i < 6; i++) {
            legs[at + i] += (want[i] - legs[at + i]) * k;
        }
    }

    /** A hand at (r, u, h), its elbow toward the rest. */
    static void hand(double[] c, int at, double k, double r, double u, double h, double pr, double pu, double ph) {
        double[] want = {r, u, h, pr, pu, ph};
        for (int i = 0; i < 6; i++) {
            c[at + i] += (want[i] - c[at + i]) * k;
        }
    }

    /** ... laid on a place of {@code body}. */
    static void hand(double[] c, int at, double k, int body, double x, double y, double z, double pr, double pu, double ph) {
        double[] p = new double[3];
        CosyScene.body(c, body, x, y, z, p);
        hand(c, at, k, p[0], p[1], p[2], pr, pu, ph);
    }
}
