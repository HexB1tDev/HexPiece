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

import static com.hexhaki.piece.cosy.CosyScene.BREATH;
import static com.hexhaki.piece.cosy.CosyScene.HEAD;
import static com.hexhaki.piece.cosy.CosyScene.LEFT_HAND;
import static com.hexhaki.piece.cosy.CosyScene.RIGHT_HAND;
import static com.hexhaki.piece.cosy.CosyScene.TALL;
import static com.hexhaki.piece.cosy.CosyScene.smooth;
import static com.hexhaki.piece.cosy.DuoScene.they;
import static com.hexhaki.piece.cosy.DuoScene.turn;

import com.hexhaki.piece.npc.Gesture;

/**
 * Somebody down on the ground (pure), with knees that bend: the game's own legs are straight boxes, and a body lowered on them can only be
 * tipped over. Homage to a Conqueror is a man on one knee, the fist on his heart, or a woman on both, sitting on her heels; in fear they
 * kneel upright with the hands pressed to the head; in hiding they sit with the arms about the shins. The back stays straight in all of them, only
 * the head is bowed. The frame is from their feet: r to their right, u ahead, h up.
 */
public final class KneelScene {
    /** From their feet down into it, and up again when it ends (ticks). */
    public static final double IN = 11.0;
    public static final double OUT = 10.0;
    /** The most a back leans in any of them (degrees). */
    public static final double LEANS = 13.0;

    /** The sword at a fighter's hip is turned up by so much, that its end does not go into the ground (degrees). */
    public static final double SAYA = 24.0;

    /** Half a leg, hip to knee or knee to sole, and half its thickness (blocks of a body the size of the model). */
    private static final double HALF = 6.0 / 16.0;
    private static final double THICK = 2.0 / 16.0;

    private KneelScene() {
    }

    /** Whether {@code gesture} is one of them. */
    public static boolean is(Gesture gesture) {
        return gesture == Gesture.HOMAGE || gesture == Gesture.COWER || gesture == Gesture.HUDDLE;
    }

    /** The moment {@code t} of it, {@code weight} of it (0..1). */
    public static void at(Gesture what, boolean woman, double t, double weight, int seed, double wide, double tall, double[] c, double[] legs) {
        DuoScene.begin(c, legs, wide, tall, t, seed);
        they(c, legs, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0);
        CarryScene.rest(c, HEAD, RIGHT_HAND, LEFT_HAND, 0.0, -1.0);
        double k = weight * smooth(t / IN);
        if (k <= 0.0) {
            return;
        }
        double[] to = new double[c.length];
        double[] down = new double[legs.length];
        DuoScene.begin(to, down, wide, tall, t, seed);
        switch (what) {
            case HOMAGE -> {
                if (woman) {
                    onHeels(to, down, t, seed);
                } else {
                    onOne(to, down, t, seed);
                }
            }
            case COWER -> cowers(to, down, t, seed);
            default -> huddles(to, down, t);
        }
        DuoScene.blend(c, to, k);
        DuoScene.blend(legs, down, k);
        DuoScene.within(c, HEAD);
    }

    /** The hips {@code h} over the ground and {@code u} ahead of where they stood (blocks of a body the size of the model). */
    private static void hips(double[] c, double[] legs, double u, double h, double roll, double tilt, double pitch) {
        they(c, legs, 0.0, u * c[TALL], roll, tilt, pitch, (DanceScene.LEG - h) * c[TALL] - 0.018);
    }

    /** One foot ({@code side} 0 the right): {@code r} out to its own side, and the way its knee goes. */
    private static void foot(double[] c, double[] legs, int side, double r, double u, double h, double kr, double ku, double kh) {
        double s = c[TALL];
        double out = side == 0 ? 1.0 : -1.0;
        CosyStand.leg(legs, CosyStand.HERS + side * 6, 1.0, out * r * s, u * s, h * s, out * kr, ku, kh);
    }

    /**
     * The knee of {@code side} on the ground and the shin flat behind it, under hips {@code h} high and {@code u} ahead: the knee {@code way}
     * (1 ahead, -1 behind) of them, as far as the thigh is long.
     */
    private static void knee(double[] c, double[] legs, int side, double r, double u, double h, double way) {
        double over = h - THICK;
        double knee = u + way * Math.sqrt(Math.max(0.0, HALF * HALF - over * over));
        foot(c, legs, side, r, knee - HALF, THICK, 0.04, way > 0.0 ? 1.0 : 0.3, way > 0.0 ? -0.7 : -1.0);
    }

    private static void body(double[] c, int hand, double x, double y, double z) {
        double[] p = new double[3];
        CosyScene.body(c, HEAD, x, y, z, p);
        hand(c, hand, p[0], p[1], p[2]);
    }

    private static void head(double[] c, int hand, double x, double y, double z) {
        double[] p = new double[3];
        CosyScene.head(c, HEAD, x, y, z, p);
        hand(c, hand, p[0], p[1], p[2]);
    }

    private static void hand(double[] c, int hand, double r, double u, double h) {
        double[] pole = DuoScene.pole(c, HEAD, hand == RIGHT_HAND);
        CosyStand.hand(c, hand, 1.0, r, u, h, pole[0], pole[1], pole[2]);
    }

    /** A man before a king: the right knee on the ground, the left foot before him, the fist on the heart and the other hand on the knee. */
    private static void onOne(double[] c, double[] legs, double t, int seed) {
        double breath = c[BREATH];
        hips(c, legs, 0.0, 0.455, 0.0, 0.0, 6.0 + 0.7 * breath);
        knee(c, legs, 0, 0.12, 0.0, 0.455, -1.0);
        foot(c, legs, 1, 0.13, 0.33, 0.0, 0.1, 1.0, 0.7);
        turn(c, HEAD, 18.0 + 1.2 * breath, 0.0, 0.0);
        body(c, RIGHT_HAND, 1.4, 4.4 + 0.12 * breath, -3.2);
        hand(c, LEFT_HAND, -0.12 * c[TALL], 0.33 * c[TALL], 0.50 * c[TALL]);
    }

    /** A woman: on both knees, sitting back on her heels, a hand on the heart and the other in her lap. */
    private static void onHeels(double[] c, double[] legs, double t, int seed) {
        double breath = c[BREATH];
        hips(c, legs, 0.0, 0.46, 0.0, 0.0, 4.0 + 0.7 * breath);
        knee(c, legs, 0, 0.09, 0.0, 0.46, 1.0);
        knee(c, legs, 1, 0.09, 0.0, 0.46, 1.0);
        turn(c, HEAD, 17.0 + 1.2 * breath, 0.0, (seed & 1) == 0 ? 5.0 : -5.0);
        body(c, RIGHT_HAND, 0.8, 4.2 + 0.12 * breath, -4.6);
        hand(c, LEFT_HAND, -0.10 * c[TALL], 0.19 * c[TALL], 0.40 * c[TALL]);
    }

    /** Afraid: on both knees, the hands pressed to the sides of the head, all of them shaking. */
    private static void cowers(double[] c, double[] legs, double t, int seed) {
        double shake = 0.6 * Math.sin(t * 2.1 + seed % 5) + 0.4 * Math.sin(t * 3.3 + 1.0);
        hips(c, legs, 0.0, 0.43, 0.0, 0.5 * shake, 9.0 + 0.6 * shake);
        knee(c, legs, 0, 0.10, 0.0, 0.43, 1.0);
        knee(c, legs, 1, 0.10, 0.0, 0.43, 1.0);
        turn(c, HEAD, 25.0 + shake, 0.0, 0.8 * shake);
        head(c, RIGHT_HAND, -5.6, -6.8 + 0.1 * shake, 1.0);
        head(c, LEFT_HAND, 5.6, -6.8 - 0.1 * shake, 1.0);
    }

    /** In hiding: sat on the ground, the arms about the shins, rocking a little; now and then the head comes up to listen. */
    private static void huddles(double[] c, double[] legs, double t) {
        double rock = Math.sin(t * Math.PI * 2.0 / 46.0);
        double hark = DuoScene.on(t % 130.0, 74.0, 122.0, 9.0, 9.0);
        double way = t % 260.0 < 130.0 ? 1.0 : -1.0;
        hips(c, legs, -0.16, 0.15, 0.0, 0.0, 9.0 + 2.0 * rock);
        foot(c, legs, 0, 0.08, 0.30, 0.0, 0.0, -0.1, 1.0);
        foot(c, legs, 1, 0.08, 0.30, 0.0, 0.0, -0.1, 1.0);
        turn(c, HEAD, 22.0 - 24.0 * hark, 26.0 * hark * way, 0.0);
        hand(c, RIGHT_HAND, -0.02 * c[TALL], 0.43 * c[TALL], 0.27 * c[TALL]);
        hand(c, LEFT_HAND, 0.02 * c[TALL], 0.44 * c[TALL], 0.20 * c[TALL]);
    }
}
