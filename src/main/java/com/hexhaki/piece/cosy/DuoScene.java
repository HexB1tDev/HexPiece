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

import static com.hexhaki.piece.cosy.CosyScene.BLUSH;
import static com.hexhaki.piece.cosy.CosyScene.BREATH;
import static com.hexhaki.piece.cosy.CosyScene.COCK;
import static com.hexhaki.piece.cosy.CosyScene.HEAD;
import static com.hexhaki.piece.cosy.CosyScene.LEFT_HAND;
import static com.hexhaki.piece.cosy.CosyScene.ME;
import static com.hexhaki.piece.cosy.CosyScene.MY_LEFT;
import static com.hexhaki.piece.cosy.CosyScene.MY_RIGHT;
import static com.hexhaki.piece.cosy.CosyScene.NOD;
import static com.hexhaki.piece.cosy.CosyScene.PITCH;
import static com.hexhaki.piece.cosy.CosyScene.RIGHT_HAND;
import static com.hexhaki.piece.cosy.CosyScene.ROLL;
import static com.hexhaki.piece.cosy.CosyScene.SHUT;
import static com.hexhaki.piece.cosy.CosyScene.TALL;
import static com.hexhaki.piece.cosy.CosyScene.TILT;
import static com.hexhaki.piece.cosy.CosyScene.TURN;
import static com.hexhaki.piece.cosy.CosyScene.WIDE;
import static com.hexhaki.piece.cosy.CosyScene.smooth;

import com.hexhaki.piece.duo.Duo;
import com.hexhaki.piece.duo.DuoGame;
import com.hexhaki.piece.duo.DuoMove;
import java.util.Arrays;

/**
 * The two of them at a ship's decoration (pure), both bodies whole and every joint bent as it bends ({@link CosyBody}, {@link CosyStand}):
 * into it, at ease with what they hold, and every {@link DuoMove} out of that and back into it. The frame is {@link CosyStand}'s, from the
 * player's feet. Face to face ({@link Duo.Stance#FACE}) the player faces ahead, the partner them, the piece on the player's left; one before
 * the other or side by side they both face ahead. With the partner on the player's other side all of it is mirrored ({@link #mirror}).
 * What they hold is {@link DuoProps}'.
 */
public final class DuoScene {
    private static final double LEG = DanceScene.LEG;
    /** From the one to the other: over cups, over slices, over a flower, in a towel; one before the other. */
    static final double CUPS = 0.84;
    static final double FLOWER = 0.72;
    static final double TOWEL = 0.60;
    static final double BEFORE = 0.36;
    /** Over cups and slices they stand open to the side everybody sees them from (degrees off facing one another). */
    static final double OPEN = 28.0;
    /** Side by side on a rug: from the middle to either of them; the hips' joints over the floor. */
    static final double SIDE = 0.34;
    static final double LOW = 0.125;
    /** ... and before they sit down (the frame's middle between them). */
    static final double BESIDE = 0.30;

    private DuoScene() {
    }

    /** From the player's feet to the middle of the two of them (ahead). */
    public static double middle(Duo scene) {
        return switch (scene) {
            case TEA, BREAD -> CUPS / 2.0;
            case FLOWER -> FLOWER / 2.0;
            case TOWEL -> TOWEL / 2.0;
            case MIRROR, SPYGLASS -> BEFORE / 2.0;
            case RUG -> 0.2;
        };
    }

    /** From the player's feet to the partner's: to the right, ahead (not mirrored). */
    public static double[] partner(Duo scene) {
        return switch (scene) {
            case TEA, BREAD -> new double[] {0.0, CUPS};
            case FLOWER -> new double[] {0.0, FLOWER};
            case TOWEL -> new double[] {0.0, TOWEL};
            case MIRROR, SPYGLASS -> new double[] {0.0, BEFORE};
            case RUG -> new double[] {BESIDE, 0.0};
        };
    }

    /** How far they are in a move. */
    public static double weight(double age, double end) {
        return smooth(age / DuoMove.IN) * (1.0 - smooth((age - end) / DuoMove.OUT));
    }

    /** How much of a thing whose time is {@code from} to {@code until} is there at {@code t}, over {@code in} and {@code out} ticks. */
    static double on(double t, double from, double until, double in, double out) {
        return smooth((t - from) / in) * smooth((until - t) / out);
    }

    /** How far they have what they hold in hand (0: it is at its place yet, or again). */
    public static double taken(DuoGame g, double partial) {
        double k = smooth((g.since() + partial - 8.0) / 6.0);
        return g.gone() < 0 ? k : k * (1.0 - smooth((g.gone() + partial - 8.0) / 6.0));
    }

    /** The moment of {@code g}, {@code partial} of a tick on, into {@code c} and {@code legs}. */
    public static void at(DuoGame g, double partial, double wide, double tall, double[] c, double[] legs) {
        double time = g.since() + partial;
        Duo scene = g.scene;
        begin(c, legs, wide, tall, time, g.seed);
        idle(scene, time, g.seed, c, legs);
        DuoMove move = g.move();
        double age = g.age() + partial;
        double k = move == DuoMove.NONE ? 0.0 : weight(age, g.end());
        if (k > 0.0) {
            double[] to = new double[c.length];
            double[] stand = new double[legs.length];
            begin(to, stand, wide, tall, time, g.seed);
            does(scene, move, age, g.end(), time, g.seed, to, stand);
            blend(c, to, k);
            blend(legs, stand, k);
            c[CosyScene.STANDS] = 1.0;
            c[SHUT] = to[SHUT] > 0.5 && k > 0.7 ? 1.0 : 0.0;
        }
        clear(scene, c);
        double here = smooth((time - 2.0) / (DuoGame.INTRO - 2.0)) * (g.gone() < 0 ? 1.0 : 1.0 - smooth((g.gone() + partial) / (DuoGame.OUTRO - 2.0)));
        if (here < 1.0) {
            double[] from = new double[c.length];
            double[] stand = new double[legs.length];
            begin(from, stand, wide, tall, time, g.seed);
            apart(scene, from, stand);
            reach(scene, g.gone() < 0 ? time : DuoGame.OUTRO - g.gone() - partial, g.high, from);
            blend(from, c, here);
            blend(stand, legs, here);
            from[SHUT] = here > 0.7 ? c[SHUT] : 0.0;
            from[CosyScene.STANDS] = 1.0;
            System.arraycopy(from, 0, c, 0, c.length);
            System.arraycopy(stand, 0, legs, 0, legs.length);
        }
        within(c, HEAD);
        within(c, ME);
        if (g.side < 0) {
            mirror(c, legs);
        }
    }

    /** From one thing to the next as well: nobody's head in anybody's, the player giving way. */
    private static void clear(Duo scene, double[] c) {
        switch (scene.stance) {
            case FACE -> CosyClear.part(c, 0.0, -1.0, 1.0);
            case BEHIND -> CosyClear.part(c, 1.0, 0.0, 1.0);
            default -> CosyClear.part(c, -1.0, 0.0, 1.0);
        }
    }

    /** Both hands of {@code body} no farther off than its arms reach: what they hold is in them. */
    static void within(double[] c, int body) {
        double[][] arm = new double[3][3];
        for (int side = 0; side < 2; side++) {
            CosyBody.arm(c, body, side, 1.0, arm);
            double[] tip = CosyLimb.bend(arm[0], arm[1], arm[2], (body == ME ? CosyScene.MINE : c[WIDE]) / 16.0);
            System.arraycopy(tip, 3, c, HANDS[body == ME ? 1 : 0][side], 3);
        }
    }

    static void begin(double[] c, double[] legs, double wide, double tall, double time, int seed) {
        Arrays.fill(c, 0.0);
        Arrays.fill(legs, 0.0);
        c[WIDE] = wide;
        c[TALL] = tall;
        c[BREATH] = Math.sin(time * 0.085 + seed % 7);
    }

    static void blend(double[] c, double[] to, double k) {
        for (int i = 0; i < c.length; i++) {
            c[i] += (to[i] - c[i]) * k;
        }
    }

    // ------------------------------------------------------------------------------------------------------ the bodies

    /** The player's body on their feet at (r, u): rolled, leaning to the left and forward (degrees), their knees bent by {@code low}. */
    private static void me(double[] c, double[] legs, double r, double u, double roll, double tilt, double pitch, double low) {
        put(c, ME, r, u, LEG * CosyScene.MINE - 0.018 - low, roll, tilt, pitch);
        feet(legs, CosyStand.MINE, r, u, roll, 0.115, 0.03);
    }

    /** ... and the partner's. */
    static void they(double[] c, double[] legs, double r, double u, double roll, double tilt, double pitch, double low) {
        put(c, HEAD, r, u, LEG * c[TALL] - 0.018 - low, roll, tilt, pitch);
        feet(legs, CosyStand.HERS, r, u, roll, 0.095, -0.03);
    }

    /** A body with its hips at (r, u, h), turned, leaning to the frame's left by {@code tilt} and the way it faces by {@code pitch}. */
    private static void put(double[] c, int body, double r, double u, double h, double roll, double tilt, double pitch) {
        double a = Math.toRadians(roll);
        CosyStand.put(c, body, r, u, h, roll, tilt + pitch * Math.sin(a), pitch * Math.cos(a));
    }

    /** Both feet under a body at (r, u) turned by {@code roll}: {@code out} to either side, one of them {@code before} the other. */
    private static void feet(double[] legs, int at, double r, double u, double roll, double out, double before) {
        double a = Math.toRadians(roll);
        double cos = Math.cos(a);
        double sin = Math.sin(a);
        for (int side = 0; side < 2; side++) {
            double x = side == 0 ? out : -out;
            double y = side == 0 ? before : -before;
            CosyStand.leg(legs, at + side * 6, 1.0, r + x * cos - y * sin, u + x * sin + y * cos, 0.0, -sin + 0.18 * x * cos / out, cos + 0.18 * x * sin / out, 0.1);
        }
    }

    /** A foot of {@code at} lifted by {@code h}. */
    private static void lift(double[] legs, int at, double h) {
        legs[at + 2] = Math.max(0.0, h);
    }

    private static void hand(double[] c, int hand, double r, double u, double h) {
        boolean right = hand == MY_RIGHT || hand == RIGHT_HAND;
        double[] pole = pole(c, hand < CosyScene.ME && hand >= MY_RIGHT ? ME : HEAD, right);
        CosyStand.hand(c, hand, 1.0, r, u, h, pole[0], pole[1], pole[2]);
    }

    /** ... laid on a place of {@code body}, its elbow down and out to its own side. */
    private static void touch(double[] c, int hand, int body, double x, double y, double z) {
        double[] p = new double[3];
        CosyScene.body(c, body, x, y, z, p);
        hand(c, hand, p[0], p[1], p[2]);
    }

    /** ... reaching round to it: the elbow well out to its own side and level, so that the arm goes about a body and not through its corner. */
    private static void round(double[] c, int hand, int body, double x, double y, double z) {
        double[] p = new double[3];
        CosyScene.body(c, body, x, y, z, p);
        boolean right = hand == MY_RIGHT || hand == RIGHT_HAND;
        double[] pole = pole(c, hand < CosyScene.ME && hand >= MY_RIGHT ? ME : HEAD, right);
        CosyStand.hand(c, hand, 1.0, p[0], p[1], p[2], pole[0] * 2.6, pole[1] * 2.6, -0.5);
    }

    /** ... on a place of {@code body}'s head. */
    private static void face(double[] c, int hand, int body, double x, double y, double z) {
        double[] p = new double[3];
        CosyScene.head(c, body, x, y, z, p);
        hand(c, hand, p[0], p[1], p[2]);
    }

    /** Down, and a little out to the arm's own side. */
    static double[] pole(double[] c, int body, boolean right) {
        double[] o = new double[3];
        double[] x = new double[3];
        CosyScene.body(c, body, 0.0, 2.0, 0.0, o);
        CosyScene.body(c, body, right ? -8.0 : 8.0, 2.0, 0.0, x);
        return new double[] {(x[0] - o[0]) * 0.9, (x[1] - o[1]) * 0.9, -1.0};
    }

    /** The head of {@code body} shifted, body and all, so that its lips come to (r, u, h): {@code k} of the way. */
    private static void lips(double[] c, int body, double[] at, double k) {
        double[] mouth = new double[3];
        CosyScene.head(c, body, 0.0, -1.6, -4.3, mouth);
        for (int i = 0; i < 3; i++) {
            c[body + i] += (at[i] - mouth[i]) * k;
        }
    }

    static void turn(double[] c, int body, double nod, double turn, double cock) {
        c[body + NOD] = nod;
        c[body + TURN] = turn;
        c[body + COCK] = cock;
    }

    /** Both of them looking into each other's eyes. */
    private static void eyes(double[] c) {
        DanceScene.looks(c, 1.0, 0.0);
    }

    // ------------------------------------------------------------------------------------------------------ into it, and out again

    /** As they come to it: on their feet, the arms down. */
    private static void apart(Duo scene, double[] c, double[] legs) {
        double[] to = partner(scene);
        switch (scene.stance) {
            case FACE -> {
                me(c, legs, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0);
                they(c, legs, 0.0, to[1] + 0.10, 180.0, 0.0, 0.0, 0.0);
            }
            case BEHIND -> {
                me(c, legs, 0.0, -0.10, 0.0, 0.0, 0.0, 0.0);
                they(c, legs, 0.0, to[1] + 0.05, 0.0, 0.0, 0.0, 0.0);
            }
            default -> {
                me(c, legs, -BESIDE, 0.0, 0.0, 0.0, 0.0, 0.0);
                they(c, legs, BESIDE, 0.0, 0.0, 0.0, 0.0, 0.0);
            }
        }
        CarryScene.rest(c, HEAD, RIGHT_HAND, LEFT_HAND, 0.0, scene.stance == Duo.Stance.FACE ? 1.0 : -1.0);
        CarryScene.rest(c, ME, MY_RIGHT, MY_LEFT, 0.0, -1.0);
    }

    /** What they hold taken from its place beside them, and put back there. */
    private static void reach(Duo scene, double time, double high, double[] c) {
        double k = on(time, 1.0, 20.0, 9.0, 9.0);
        if (scene.stance != Duo.Stance.FACE || k <= 0.0) {
            return;
        }
        double far = partner(scene)[1];
        turn(c, ME, 14.0 * k, -34.0 * k, 0.0);
        c[ME + TILT] += 5.0 * k;
        if (scene == Duo.TEA || scene == Duo.BREAD) {
            turn(c, HEAD, 14.0 * k, 34.0 * k, 0.0);
            c[HEAD + TILT] += 5.0 * k;
            CosyStand.hand(c, RIGHT_HAND, k, -0.62, far - 0.16, high, 0.0, 0.6, -1.0);
            CosyStand.hand(c, MY_LEFT, k, -0.62, 0.16, high, 0.0, -0.6, -1.0);
        } else {
            CosyStand.hand(c, MY_RIGHT, k, -0.36, 0.44, high, 0.6, -0.2, -1.0);
            CosyStand.hand(c, MY_LEFT, k, -0.60, 0.20, high, 0.0, -0.6, -1.0);
        }
    }

    // ------------------------------------------------------------------------------------------------------ at ease

    private static void idle(Duo scene, double time, int seed, double[] c, double[] legs) {
        double sway = Math.sin(time * 0.045 + seed % 11);
        double breath = c[BREATH];
        switch (scene) {
            case TEA -> {
                pair(CUPS, sway, OPEN, c, legs);
                eyes(c);
                c[HEAD + COCK] = 5.0 + 2.0 * sway;
                hand(c, MY_LEFT, -0.17, 0.30, 1.05 + 0.006 * breath);
                hand(c, RIGHT_HAND, -0.17, CUPS - 0.27, 1.02 + 0.006 * breath);
                joined(CUPS, 0.86 + 0.01 * sway, c);
            }
            case BREAD -> {
                pair(CUPS, sway, OPEN, c, legs);
                eyes(c);
                c[HEAD + COCK] = 5.0 + 2.0 * sway;
                hand(c, MY_LEFT, -0.17, 0.31, 1.03 + 0.006 * breath);
                hand(c, RIGHT_HAND, -0.17, CUPS - 0.28, 1.00 + 0.006 * breath);
                joined(CUPS, 0.86 + 0.01 * sway, c);
            }
            case FLOWER -> {
                pair(FLOWER, sway, 20.0, c, legs);
                eyes(c);
                c[HEAD + COCK] = 9.0 + 2.0 * sway;
                hand(c, MY_RIGHT, 0.13, 0.30, 1.03 + 0.006 * breath);
                touch(c, MY_LEFT, ME, 6.2, 11.4, -0.6);
                clasp(c, breath);
            }
            case TOWEL -> {
                pair(TOWEL, sway, 0.0, c, legs);
                eyes(c);
                touch(c, MY_RIGHT, HEAD, 3.4, 5.4, -4.0);
                touch(c, MY_LEFT, HEAD, -3.4, 5.4, -4.0);
                touch(c, LEFT_HAND, ME, -4.6, 8.4, -2.2);
                touch(c, RIGHT_HAND, ME, 4.6, 8.4, -2.2);
            }
            case MIRROR -> held(time, seed, 1.0, c, legs);
            case SPYGLASS -> scope(time, seed, 0.0, c, legs);
            case RUG -> {
                seated(time, seed, 0.0, c, legs);
                DanceScene.looks(c, 0.6, 0.0);
                c[HEAD + COCK] = 6.0 + 3.0 * sway;
            }
        }
        c[BLUSH] = 0.35;
    }

    /** Face to face, {@code apart} from each other, swaying a little, both turned {@code open} degrees to the open side. */
    private static void pair(double apart, double sway, double open, double[] c, double[] legs) {
        me(c, legs, 0.0, 0.0, -open, 1.2 * sway, 1.0, 0.0);
        they(c, legs, 0.0, apart, 180.0 + open, 1.2 * sway, 1.0, 0.0);
    }

    /** The two hands on the near side joined between them. */
    private static void joined(double apart, double h, double[] c) {
        hand(c, MY_RIGHT, 0.21, apart / 2.0 - 0.03, h);
        hand(c, LEFT_HAND, 0.21, apart / 2.0 + 0.03, h + 0.02);
    }

    /** The partner's hands clasped at their chest. */
    private static void clasp(double[] c, double breath) {
        touch(c, RIGHT_HAND, HEAD, -0.9, 5.6, -5.0 + 0.1 * breath);
        touch(c, LEFT_HAND, HEAD, 1.1, 5.2, -5.2 + 0.1 * breath);
    }

    /** The partner held from behind, both facing ahead, {@code k} of the way close. */
    private static void held(double time, int seed, double k, double[] c, double[] legs) {
        double sway = Math.sin(time * 0.05 + seed % 11);
        double breath = c[BREATH];
        me(c, legs, 0.08, -0.03, 0.0, -7.0 + 1.6 * sway, 2.0, 0.01);
        they(c, legs, -0.05, BEFORE, 0.0, 4.0 + 1.6 * sway, -2.0, 0.0);
        turn(c, ME, 6.0, -8.0, 2.0);
        turn(c, HEAD, 2.0, 8.0, -3.0 + sway);
        CosyClear.part(c, 1.0, 0.0, 0.6);
        about(c, breath, k);
    }

    /** The player's arms about the partner from behind, one across them and one at their waist, theirs over it. */
    private static void about(double[] c, double breath, double k) {
        touch(c, MY_RIGHT, HEAD, -1.2, 8.3, -3.8 - 0.1 * breath);
        round(c, MY_LEFT, HEAD, 5.4, 9.0, -2.0 - 0.1 * breath);
        touch(c, RIGHT_HAND, HEAD, -1.0, 7.6, -6.0 - 0.1 * breath);
        touch(c, LEFT_HAND, HEAD, 1.0, 9.0, -5.6 - 0.1 * breath);
    }

    /** Out to sea: the glass at the partner's eye, going slowly along the horizon; an arm of the player's about them. */
    private static void scope(double time, int seed, double still, double[] c, double[] legs) {
        double breath = c[BREATH];
        double pan = (1.0 - still) * 13.0 * Math.sin(time * 0.03 + seed % 5);
        me(c, legs, 0.09, -0.02, 0.0, -8.0, 2.0, 0.01);
        they(c, legs, -0.05, BEFORE, 0.0, 4.0, 0.0, 0.0);
        turn(c, HEAD, 0.0, pan, 0.0);
        turn(c, ME, 3.0, 0.5 * pan, 3.0);
        CosyClear.part(c, 1.0, 0.0, 0.6);
        glass(c);
        round(c, MY_LEFT, HEAD, 5.9, 9.0, -2.6 - 0.1 * breath);
        touch(c, MY_RIGHT, HEAD, -6.4, 2.4, 1.2);
    }

    /** The partner's hands on the glass at their eye: one at the eyepiece, one under its middle. */
    static void glass(double[] c) {
        face(c, RIGHT_HAND, HEAD, -2.8, -2.6, -6.8);
        face(c, LEFT_HAND, HEAD, 0.4, -2.2, -10.6);
    }

    /** Side by side on the rug, the legs out before them; {@code lean} (0 to 1) of the way against one another. */
    private static void seated(double time, int seed, double lean, double[] c, double[] legs) {
        double breath = c[BREATH];
        double toes = 0.012 * Math.sin(time * 0.10 + seed);
        sits(c, ME, -SIDE + 0.03 * lean, -0.05, -6.0 - 2.0 * lean, -5.0 * lean, -12.0);
        sits(c, HEAD, SIDE - 0.05 * lean, 0.05, 8.0 + 6.0 * lean, 8.0 * lean, -3.0);
        CosyStand.leg(legs, CosyStand.MINE, 1.0, -SIDE + 0.13, 0.42, 0.0, 0.05, 0.3, 1.0);
        CosyStand.leg(legs, CosyStand.MINE + 6, 1.0, -SIDE - 0.13, 0.63 + toes, 0.02, -0.1, 0.2, 1.0);
        double reach = 0.70 * c[TALL];
        CosyStand.leg(legs, CosyStand.HERS, 1.0, SIDE + 0.13, reach * 0.93, 0.02 - toes, 0.1, 0.2, 1.0);
        CosyStand.leg(legs, CosyStand.HERS + 6, 1.0, SIDE - 0.04, reach * 0.80, 0.02 + toes, -0.05, 0.3, 1.0);
        hand(c, MY_LEFT, -SIDE - 0.44, -0.12, 0.02);
        touch(c, MY_RIGHT, HEAD, -2.0, 9.0, 3.2);
        touch(c, RIGHT_HAND, HEAD, -2.4, 12.6, -3.4 - 0.1 * breath);
        touch(c, LEFT_HAND, HEAD, 1.6, 12.6, -3.8 - 0.1 * breath);
    }

    /** A body sitting on the floor at (r, u): turned, leaning to the left and forward (degrees). */
    private static void sits(double[] c, int body, double r, double u, double roll, double tilt, double pitch) {
        put(c, body, r, u, LOW, roll, tilt, pitch);
    }

    // ------------------------------------------------------------------------------------------------------ what they do

    private static void does(Duo scene, DuoMove move, double age, double end, double time, int seed, double[] c, double[] legs) {
        double breath = c[BREATH];
        double sway = Math.sin(time * 0.045 + seed % 11);
        c[BLUSH] = 0.45;
        switch (move) {
            case CLINK -> {
                idle(scene, time, seed, c, legs);
                double tap = Math.max(on(age, 9.0, 16.0, 3.0, 4.0), on(age, 22.0, 30.0, 3.0, 5.0));
                double off = 0.150 - 0.052 * tap;
                double high = 1.16 + 0.02 * tap;
                hand(c, MY_LEFT, -0.10, CUPS / 2.0 - off, high);
                hand(c, RIGHT_HAND, -0.10, CUPS / 2.0 + off, high);
                c[ME + PITCH] += 3.0 * tap;
                c[HEAD + PITCH] -= 3.0 * tap;
                c[HEAD + COCK] = 10.0;
            }
            case SIP -> {
                idle(scene, time, seed, c, legs);
                double tip = smooth((age - 10.0) / 7.0);
                turn(c, ME, -3.0 - 9.0 * tip, 0.0, 0.0);
                turn(c, HEAD, -3.0 - 9.0 * tip, 0.0, 0.0);
                drink(c, MY_LEFT, ME, 1.0);
                drink(c, RIGHT_HAND, HEAD, -1.0);
                c[SHUT] = 1.0;
            }
            case TREAT -> {
                idle(scene, time, seed, c, legs);
                double tip = smooth((age - 11.0) / 8.0);
                me(c, legs, 0.0, 0.10, -OPEN, 0.0, 4.0, 0.01);
                turn(c, HEAD, -3.0 - 8.0 * tip, 0.0, 0.0);
                drink(c, MY_LEFT, HEAD, -1.0);
                eyes(c, ME, HEAD);
                hand(c, RIGHT_HAND, -0.24, CUPS - 0.22, 0.98);
                // (a hand of their own under the player's)
                hand(c, LEFT_HAND, c[MY_LEFT] + 0.05, c[MY_LEFT + 1] - 0.02, c[MY_LEFT + 2] - 0.075);
                hand(c, MY_RIGHT, 0.24, 0.10, 0.80);
                c[SHUT] = 1.0;
                c[BLUSH] = 0.8;
            }
            case FEED -> {
                idle(scene, time, seed, c, legs);
                double bite = on(age, 14.0, 23.0, 4.0, 4.0);
                double chew = on(age, 23.0, 52.0, 3.0, 6.0) * Math.abs(Math.sin(age * 0.42));
                me(c, legs, 0.0, 0.10, -OPEN, 0.0, 4.0, 0.0);
                turn(c, HEAD, -2.0 + 7.0 * bite + 3.0 * chew, 0.0, 6.0 * smooth((age - 24.0) / 8.0));
                bitten(c, MY_LEFT, HEAD, -1.0, 1.0 - smooth((age - 22.0) / 9.0), -0.17, 0.33, 1.02);
                eyes(c, ME, HEAD);
                joined(CUPS, 0.88, c);
                c[SHUT] = bite > 0.5 || age > 28.0 && age < 44.0 ? 1.0 : 0.0;
                c[BLUSH] = 0.7;
            }
            case FED -> {
                idle(scene, time, seed, c, legs);
                double bite = on(age, 14.0, 23.0, 4.0, 4.0);
                double chew = on(age, 23.0, 52.0, 3.0, 6.0) * Math.abs(Math.sin(age * 0.42));
                they(c, legs, 0.0, CUPS - 0.10, 180.0 + OPEN, 0.0, 4.0, 0.0);
                turn(c, ME, -2.0 + 7.0 * bite + 3.0 * chew, 0.0, 0.0);
                bitten(c, RIGHT_HAND, ME, 1.0, 1.0 - smooth((age - 22.0) / 9.0), -0.17, CUPS - 0.30, 1.00);
                eyes(c, HEAD, ME);
                c[HEAD + COCK] = 8.0;
                joined(CUPS, 0.88, c);
            }
            case CRUMB -> {
                idle(scene, time, seed, c, legs);
                me(c, legs, 0.0, 0.14, -OPEN, 0.0, 4.0, 0.0);
                turn(c, HEAD, -4.0, 0.0, -10.0);
                double rub = Math.sin(age * 0.36);
                face(c, MY_LEFT, HEAD, -4.45 + 0.3 * rub, -1.8 + 0.5 * rub, -4.15);
                hand(c, MY_RIGHT, 0.24, 0.32, 0.98);
                hand(c, LEFT_HAND, 0.16, 0.44, 0.93);
                eyes(c, ME, HEAD);
                c[SHUT] = 1.0;
                c[BLUSH] = 0.8;
            }
            case TUCK -> {
                idle(scene, time, seed, c, legs);
                double after = smooth((age - 26.0) / 9.0);
                me(c, legs, 0.0, 0.05, -20.0, 0.0, 4.0, 0.0);
                turn(c, HEAD, 6.0 - 8.0 * after, 0.0, -4.0 + 14.0 * after);
                eyes(c, ME, HEAD);
                clasp(c, breath);
                // to the hair over their ear, and down to the cheek from there
                face(c, MY_RIGHT, HEAD, 5.6, -5.4 + 3.6 * after, -1.6 - 1.4 * after);
                c[SHUT] = age > 8.0 && age < 30.0 ? 1.0 : 0.0;
                c[BLUSH] = 0.85;
            }
            case SMELL -> {
                idle(scene, time, seed, c, legs);
                double in = Math.sin(age * 0.11);
                they(c, legs, 0.0, FLOWER - 0.02, 200.0, 0.0, 6.0, 0.0);
                turn(c, HEAD, 6.0 - 3.0 * in, 0.0, 4.0);
                face(c, MY_RIGHT, HEAD, 0.9, 2.6, -7.4);
                hand(c, RIGHT_HAND, c[MY_RIGHT] - 0.10, c[MY_RIGHT + 1] + 0.05, c[MY_RIGHT + 2] - 0.05);
                hand(c, LEFT_HAND, c[MY_RIGHT] + 0.09, c[MY_RIGHT + 1] + 0.05, c[MY_RIGHT + 2] - 0.05);
                eyes(c, ME, HEAD);
                c[SHUT] = 1.0;
                c[BLUSH] = 0.6;
            }
            case GIVE -> {
                idle(scene, time, seed, c, legs);
                double theirs = smooth((age - 20.0) / 8.0);
                double hop = on(age, 30.0, 58.0, 5.0, 8.0) * Math.abs(Math.sin((age - 30.0) * 0.28));
                they(c, legs, 0.0, FLOWER, 200.0, 3.0 * Math.sin(age * 0.14) * theirs, 0.0, -0.05 * hop);
                lift(legs, CosyStand.HERS, 0.045 * hop);
                lift(legs, CosyStand.HERS + 6, 0.045 * hop);
                turn(c, HEAD, 12.0 - 14.0 * theirs, 0.0, 14.0 * theirs);
                hand(c, MY_RIGHT, 0.06, 0.36 - 0.10 * theirs, 1.10 - 0.16 * theirs);
                eyes(c, ME, HEAD);
                clasp(c, breath);
                double give = 1.0 - theirs;
                CosyStand.hand(c, RIGHT_HAND, give, -0.03, 0.43, 1.05, -0.4, 0.5, -1.0);
                CosyStand.hand(c, LEFT_HAND, give, 0.10, 0.44, 1.04, 0.4, 0.5, -1.0);
                c[SHUT] = age > 32.0 ? 1.0 : 0.0;
                c[BLUSH] = 0.5 + 0.4 * theirs;
            }
            case RUFFLE -> {
                pair(TOWEL, sway, 0.0, c, legs);
                double rub = Math.sin(age * 0.62);
                turn(c, HEAD, 9.0, 0.0, 6.0 * rub);
                turn(c, ME, 6.0, 0.0, 0.0);
                face(c, MY_RIGHT, HEAD, 5.4, -6.4 + 1.3 * rub, -1.0 - 0.9 * rub);
                face(c, MY_LEFT, HEAD, -5.4, -6.4 - 1.3 * rub, -1.0 + 0.9 * rub);
                touch(c, LEFT_HAND, ME, -4.6, 8.4, -2.2);
                touch(c, RIGHT_HAND, ME, 4.6, 8.4, -2.2);
                c[SHUT] = 1.0;
                c[BLUSH] = 0.6;
            }
            case WRAP -> {
                pair(0.46, sway, 0.0, c, legs);
                turn(c, ME, 11.0, 0.0, 0.0);
                turn(c, HEAD, -2.0, 0.0, 0.0);
                brow(c);
                touch(c, MY_RIGHT, HEAD, 3.9, 2.8, -4.4);
                touch(c, MY_LEFT, HEAD, -3.9, 2.8, -4.4);
                touch(c, LEFT_HAND, ME, -0.8, 6.0, -2.8);
                touch(c, RIGHT_HAND, ME, 0.8, 6.0, -2.8);
                c[SHUT] = 1.0;
                c[BLUSH] = 0.85;
            }
            case DRIED -> {
                pair(TOWEL, sway, 0.0, c, legs);
                double rub = Math.sin(age * 0.62);
                c[ME + PITCH] += 5.0;
                turn(c, ME, 20.0, 0.0, 5.0 * rub);
                turn(c, HEAD, -6.0, 0.0, 6.0);
                c[HEAD + PITCH] -= 2.0;
                face(c, LEFT_HAND, ME, -5.0, -6.0 + 1.2 * rub, -1.6 - 0.8 * rub);
                face(c, RIGHT_HAND, ME, 5.0, -6.0 - 1.2 * rub, -1.6 + 0.8 * rub);
                touch(c, MY_RIGHT, HEAD, 4.9, 9.4, -1.2);
                touch(c, MY_LEFT, HEAD, -4.9, 9.4, -1.2);
                c[BLUSH] = 0.5;
            }
            case SWAY -> {
                held(time, seed, 1.0, c, legs);
                double a = Math.sin(age * 0.115);
                me(c, legs, 0.08 - 0.07 * a, -0.03, 0.0, -7.0 + 8.0 * a, 2.0, 0.02);
                they(c, legs, -0.05 - 0.07 * a, BEFORE, 0.0, 4.0 + 8.0 * a, -2.0, 0.02);
                feet(legs, CosyStand.MINE, 0.08, -0.03, 0.0, 0.15, 0.03);
                feet(legs, CosyStand.HERS, -0.05, BEFORE, 0.0, 0.12, -0.03);
                turn(c, ME, 6.0, -8.0, 2.0);
                turn(c, HEAD, 3.0, 8.0, -3.0 - 2.0 * a);
                CosyClear.part(c, 1.0, 0.0, 0.6);
                about(c, breath, 1.0);
                c[SHUT] = 1.0;
                c[BLUSH] = 0.6;
            }
            case COMB -> {
                held(time, seed, 1.0, c, legs);
                me(c, legs, 0.22, -0.06, 22.0, -5.0, 3.0, 0.0);
                they(c, legs, -0.06, BEFORE, 0.0, 1.0, -1.0, 0.0);
                turn(c, HEAD, -3.0, 0.0, 0.0);
                turn(c, ME, 3.0, -14.0, 0.0);
                CosyClear.part(c, 1.0, 0.0, 0.7);
                double way = CosyScene.stroke(age);
                double off = CosyScene.lifted(age);
                face(c, MY_RIGHT, HEAD, -5.2 - 1.2 * off, -4.0 + 3.6 * way, -2.0);
                touch(c, MY_LEFT, HEAD, 3.4, 2.2, 2.6);
                touch(c, RIGHT_HAND, HEAD, -1.2, 11.6, -3.2);
                touch(c, LEFT_HAND, HEAD, 1.2, 11.8, -3.4);
                c[SHUT] = 1.0;
                c[BLUSH] = 0.55;
            }
            case EARS -> {
                held(time, seed, 1.0, c, legs);
                double wag = Math.sin(age * 0.45);
                me(c, legs, 0.0, -0.13, 0.0, 0.0, -2.0, 0.0);
                they(c, legs, 0.0, BEFORE + 0.02, 0.0, 0.0, 6.0, 0.09);
                turn(c, ME, 0.0, 0.0, -13.0);
                turn(c, HEAD, -4.0, 0.0, 6.0 * Math.sin(age * 0.2));
                face(c, MY_RIGHT, HEAD, -4.0 - 0.4 * wag, -9.3, 4.0);
                face(c, MY_LEFT, HEAD, 4.0 - 0.4 * wag, -9.3, 4.0);
                double paws = 0.5 * Math.sin(age * 0.45 + 1.0);
                touch(c, RIGHT_HAND, HEAD, -2.4, 3.2 + paws, -5.2);
                touch(c, LEFT_HAND, HEAD, 2.4, 3.2 - paws, -5.2);
                c[SHUT] = age > 16.0 ? 1.0 : 0.0;
                c[BLUSH] = 0.5;
            }
            case POINT -> {
                scope(time, seed, 1.0, c, legs);
                double k = smooth((age - 8.0) / 10.0);
                they(c, legs, -0.05, BEFORE, 0.0, 4.0, 0.0, 0.0);
                me(c, legs, 0.11, 0.0, 0.0, -8.0, 3.0, 0.01);
                turn(c, HEAD, -3.0 * k, 15.0 * k, 0.0);
                turn(c, ME, 0.0, 12.0, 3.0);
                CosyClear.part(c, 1.0, 0.0, 0.7);
                glass(c);
                hand(c, MY_RIGHT, 0.56, 0.62, 1.42 + 0.01 * Math.sin(age * 0.3));
                round(c, MY_LEFT, HEAD, 5.4, 9.0, -2.0);
            }
            case STEADY -> {
                scope(time, seed, 1.0, c, legs);
                me(c, legs, 0.10, 0.0, 0.0, -8.0, 4.0, 0.01);
                turn(c, ME, 2.0, -4.0, 2.0);
                turn(c, HEAD, 0.0, 3.0 * sway, 0.0);
                CosyClear.part(c, 1.0, 0.0, 0.6);
                glass(c);
                // (one hand under theirs on the glass, the other about them)
                face(c, MY_RIGHT, HEAD, -3.8, -1.0, -6.4);
                round(c, MY_LEFT, HEAD, 5.4, 8.4, -2.0 - 0.1 * breath);
                c[BLUSH] = 0.8;
            }
            case PEEK -> {
                double shake = on(age, 24.0, 200.0, 6.0, 6.0) * Math.sin(age * 0.8);
                me(c, legs, 0.02, -0.36, 0.0, 0.0, -7.0, 0.0);
                they(c, legs, -0.02, BEFORE + 0.16, 168.0 * weight(age, end), 1.5 * shake, 2.0, 0.0);
                turn(c, ME, 4.0, 0.0, 5.0);
                turn(c, HEAD, -7.0, 0.0, 0.0);
                glass(c);
                // (caught: both hands up)
                touch(c, MY_RIGHT, ME, -8.4, -1.4 + 0.3 * shake, -4.6);
                touch(c, MY_LEFT, ME, 8.4, -1.4 - 0.3 * shake, -4.6);
            }
            case REST -> {
                seated(time, seed, 1.0, c, legs);
                turn(c, ME, 9.0, 10.0, -13.0);
                turn(c, HEAD, 9.0, 4.0, 22.0);
                double[] arm = new double[3];
                CosyScene.body(c, HEAD, -4.9, 5.4, 1.0, arm);
                double[] pole = pole(c, ME, true);
                CosyStand.hand(c, MY_RIGHT, 1.0, arm[0], arm[1], arm[2], pole[0] * 0.22, pole[1] * 0.22, -1.0);
                touch(c, LEFT_HAND, ME, -2.6, 13.4, -3.4);
                hand(c, MY_LEFT, c[LEFT_HAND] - 0.02, c[LEFT_HAND + 1] - 0.02, c[LEFT_HAND + 2] + 0.07);
                c[SHUT] = CosyScene.glance(time, seed, 300.0, 210.0) > 0.5 ? 1.0 : 0.0;
                c[BLUSH] = 0.7;
            }
            case STROKE -> {
                seated(time, seed, 0.0, c, legs);
                sits(c, ME, -SIDE, 0.0, -8.0, 0.0, -1.0);
                CosyStand.leg(legs, CosyStand.MINE, 1.0, -SIDE + 0.13, 0.66, 0.02, 0.1, 0.2, 1.0);
                CosyStand.leg(legs, CosyStand.MINE + 6, 1.0, -SIDE - 0.13, 0.66, 0.02, -0.1, 0.2, 1.0);
                // lying on their side across the player's lap, the face out to the open side
                CosyStand.put(c, HEAD, SIDE + 0.32, 0.38, 0.23, 0.0, 73.0, 0.0);
                turn(c, HEAD, 4.0, 0.0, 10.0);
                double leg = 0.70 * c[TALL];
                CosyStand.leg(legs, CosyStand.HERS, 1.0, SIDE + 0.32 + leg * 0.78, 0.46, 0.20, 0.4, 1.0, 0.1);
                CosyStand.leg(legs, CosyStand.HERS + 6, 1.0, SIDE + 0.32 + leg * 0.84, 0.34, 0.02, 0.4, 1.0, 0.0);
                double way = CosyScene.stroke(age);
                double off = CosyScene.lifted(age);
                double[] on = new double[3];
                CosyScene.head(c, HEAD, -7.0 - 0.8 * off, -3.4 + 2.8 * way, 2.2, on);
                double[] out = pole(c, ME, true);
                CosyStand.hand(c, MY_RIGHT, 1.0, on[0], on[1], on[2], out[0] * 2.6, out[1] * 2.6, -0.5);
                face(c, MY_LEFT, HEAD, -2.0, -9.0, 0.0);
                touch(c, RIGHT_HAND, HEAD, -2.0, 4.6, -5.6);
                touch(c, LEFT_HAND, HEAD, 1.4, 5.4, -5.2);
                turn(c, ME, 12.0, 8.0, 0.0);
                c[SHUT] = CosyScene.glance(time + 40.0, seed, 320.0, 240.0) > 0.5 ? 1.0 : 0.0;
                c[BLUSH] = 0.6;
            }
            case HOLD -> {
                seated(time, seed, 0.4, c, legs);
                double swing = Math.sin(age * 0.09);
                // (the arm about them stays there)
                hand(c, MY_LEFT, -0.13, 0.36 + 0.04 * swing, 0.47 + 0.03 * swing);
                hand(c, LEFT_HAND, -0.06, 0.38 + 0.04 * swing, 0.51 + 0.03 * swing);
                DanceScene.looks(c, 0.6, 0.0);
                c[HEAD + COCK] = 10.0;
                c[BLUSH] = 0.6;
            }
            case CLOSE -> close(scene, age, time, seed, c, legs);
            case KISS -> kiss(scene, age, time, seed, c, legs);
            case WHISPER -> whisper(scene, age, end, time, seed, c, legs);
            default -> idle(scene, time, seed, c, legs);
        }
    }

    /** {@code hand}'s cup at the lips of {@code body}, held from the side {@code out} (1: their left). */
    private static void drink(double[] c, int hand, int body, double out) {
        face(c, hand, body, 1.5 * out, 0.3, -6.8);
    }

    /** {@code hand}'s slice at the lips of {@code body}, {@code k} of the way there from (r, u, h). */
    private static void bitten(double[] c, int hand, int body, double out, double k, double r, double u, double h) {
        double[] p = new double[3];
        CosyScene.head(c, body, 0.6 * out, -0.7, -7.2, p);
        hand(c, hand, r + (p[0] - r) * k, u + (p[1] - u) * k, h + (p[2] - h) * k);
    }

    /** {@code body}'s eyes on the face of {@code other}. */
    private static void eyes(double[] c, int body, int other) {
        double[] at = new double[3];
        CosyScene.head(c, other, 0.0, -3.6, -4.0, at);
        CosyStand.gaze(c, body, at[0], at[1], at[2], 1.0);
    }

    /** The player's brow brought to the partner's. */
    private static void brow(double[] c) {
        double[] theirs = new double[3];
        double[] mine = new double[3];
        CosyScene.head(c, HEAD, 0.0, -6.0, -4.05, theirs);
        CosyScene.head(c, ME, 0.0, -6.0, -4.05, mine);
        for (int i = 0; i < 2; i++) {
            c[ME + i] += theirs[i] - mine[i];
        }
    }

    // ------------------------------------------------------------------------------------------------------ close

    private static void close(Duo scene, double age, double time, int seed, double[] c, double[] legs) {
        double breath = c[BREATH];
        switch (scene.stance) {
            case FACE -> {
                // their cheek on the player's shoulder, the face to the open side; the player's on their hair
                double a = Math.sin(age * 0.07);
                me(c, legs, -0.05, 0.0, -10.0, 3.0 + 2.0 * a, 3.0, 0.0);
                they(c, legs, 0.08, 0.37, 186.0, -1.0 + 2.0 * a, 5.0, 0.0);
                turn(c, HEAD, 8.0, -48.0, -8.0);
                turn(c, ME, 13.0, 16.0, 13.0);
                touch(c, MY_RIGHT, HEAD, 3.7, 4.6, 1.8 + 0.1 * breath);
                touch(c, MY_LEFT, HEAD, -2.6, 8.6, 2.6 + 0.1 * breath);
                touch(c, LEFT_HAND, ME, -3.4, 6.2, 1.8 + 0.1 * breath);
                touch(c, RIGHT_HAND, ME, 3.4, 5.2, 2.8 + 0.1 * breath);
                c[SHUT] = 1.0;
                c[BLUSH] = 0.85;
            }
            case BEHIND -> {
                double a = Math.sin(age * 0.08);
                me(c, legs, 0.09, -0.02, 0.0, -8.0 + 2.0 * a, 2.0, 0.02);
                they(c, legs, -0.06, BEFORE - 0.01, 0.0, 5.0 + 2.0 * a, -3.0, 0.01);
                turn(c, ME, 5.0, -14.0, 3.0);
                turn(c, HEAD, 4.0, 10.0, -7.0);
                CosyClear.part(c, 1.0, 0.0, 0.6);
                touch(c, MY_RIGHT, HEAD, -1.0, 6.2, -3.6 - 0.1 * breath);
                round(c, MY_LEFT, HEAD, 6.2, 8.0, -1.2 - 0.1 * breath);
                touch(c, RIGHT_HAND, HEAD, -0.6, 5.4, -6.2 - 0.1 * breath);
                touch(c, LEFT_HAND, HEAD, 0.4, 7.6, -5.8 - 0.1 * breath);
                c[SHUT] = 1.0;
                c[BLUSH] = 0.85;
            }
            default -> {
                seated(time, seed, 1.0, c, legs);
                sits(c, ME, -SIDE + 0.06, 0.02, -34.0, -4.0, 2.0);
                sits(c, HEAD, SIDE - 0.05, 0.02, 40.0, 7.0, 2.0);
                turn(c, ME, 6.0, -4.0, -4.0);
                turn(c, HEAD, 6.0, 10.0, 16.0);
                touch(c, MY_RIGHT, HEAD, -0.6, 7.4, 4.0);
                touch(c, MY_LEFT, HEAD, -4.8, 5.4, -1.0);
                touch(c, LEFT_HAND, ME, -1.0, 8.0, 2.6);
                touch(c, RIGHT_HAND, ME, 2.4, 4.6, -2.6);
                c[SHUT] = 1.0;
                c[BLUSH] = 0.85;
            }
        }
    }

    private static void kiss(Duo scene, double age, double time, int seed, double[] c, double[] legs) {
        double sway = Math.sin(time * 0.045 + seed % 11);
        double[] at = new double[3];
        // (held on, it grows: npc/Kiss.heat, the heads from side to side)
        double wild = com.hexhaki.piece.npc.Kiss.heat(age - 12.0);
        double tip = 1.0 - wild + wild * com.hexhaki.piece.npc.Kiss.tip(age - 12.0);
        c[SHUT] = 1.0;
        c[BLUSH] = 0.9 + 0.1 * wild;
        switch (scene.stance) {
            case FACE -> {
                double lower = (CosyScene.MINE - c[TALL]) * 40.0;
                me(c, legs, 0.0, 0.0, 0.0, 1.5 * sway, 4.0, 0.0);
                they(c, legs, 0.0, 0.50, 180.0, 1.5 * sway, 2.0, 0.0);
                turn(c, HEAD, -7.0 - lower, 0.0, (11.0 + 3.0 * wild) * tip);
                turn(c, ME, 5.0 + lower, 0.0, (11.0 + 3.0 * wild) * tip);
                CosyScene.head(c, HEAD, 0.0, -1.6, -4.4, at);
                lips(c, ME, at, 1.0);
                // (what they hold kept out of the way, the free hands where they belong)
                touch(c, MY_LEFT, HEAD, -6.0, 6.4, 1.0);
                touch(c, RIGHT_HAND, ME, 6.0, 4.2, 0.6);
                touch(c, MY_RIGHT, HEAD, 5.0, 9.0, -0.4);
                touch(c, LEFT_HAND, ME, -3.6, 5.6, -4.4);
                if (scene == Duo.TOWEL) {
                    touch(c, MY_RIGHT, HEAD, 3.2, 6.2, -3.2);
                    touch(c, MY_LEFT, HEAD, -3.2, 6.2, -3.2);
                }
            }
            case BEHIND -> {
                me(c, legs, 0.12, 0.02, 0.0, -10.0, 4.0, 0.01);
                they(c, legs, -0.05, BEFORE, 0.0, 4.0, -2.0, 0.0);
                turn(c, HEAD, 0.0, 34.0, 4.0);
                turn(c, ME, 4.0, -42.0, 4.0);
                CosyScene.head(c, HEAD, -4.3, -1.8, -2.4, at);
                lips(c, ME, at, 1.0);
                about(c, c[BREATH], 1.0);
                round(c, MY_LEFT, HEAD, 6.0, 8.8, -1.6);
            }
            default -> {
                seated(time, seed, 1.0, c, legs);
                sits(c, ME, -SIDE + 0.02, 0.0, -40.0, -6.0, 3.0);
                sits(c, HEAD, SIDE - 0.03, 0.02, 44.0, 6.0, 3.0);
                turn(c, HEAD, -3.0, 32.0, (6.0 + 4.0 * wild) * tip);
                turn(c, ME, 3.0, -32.0, (6.0 + 4.0 * wild) * tip);
                CosyScene.head(c, HEAD, 0.0, -1.6, -4.4, at);
                lips(c, ME, at, 1.0);
                touch(c, MY_RIGHT, HEAD, 1.0, 4.0, 2.8);
                touch(c, MY_LEFT, HEAD, -4.9, 9.4, -0.8);
                touch(c, LEFT_HAND, ME, 0.6, 7.6, -5.2);
                touch(c, RIGHT_HAND, ME, 2.4, 6.6, -2.7);
            }
        }
    }

    private static void whisper(Duo scene, double age, double end, double time, int seed, double[] c, double[] legs) {
        double giggle = on(age, 26.0, end + 8.0, 6.0, 8.0);
        double shake = giggle * Math.sin(age * 0.9);
        double[] at = new double[3];
        c[BLUSH] = 0.5 + 0.4 * giggle;
        c[SHUT] = giggle > 0.5 ? 1.0 : 0.0;
        switch (scene.stance) {
            case FACE -> {
                me(c, legs, -0.12, 0.0, 0.0, 0.0, 6.0, 0.01);
                they(c, legs, 0.05, 0.50, 210.0, 1.2 * shake, 0.0, 0.0);
                turn(c, HEAD, 3.0 + 4.0 * giggle, -8.0, 5.0 + 4.0 * giggle);
                turn(c, ME, 3.0, 16.0, 4.0);
                CosyScene.head(c, HEAD, -5.0, -3.4, -1.4, at);
                lips(c, ME, at, 1.0);
                touch(c, MY_LEFT, HEAD, -5.8, 7.6, 1.4);
                touch(c, MY_RIGHT, HEAD, 1.6, 9.0, -3.2);
                touch(c, RIGHT_HAND, ME, 0.4, 5.6, -2.8);
                face(c, LEFT_HAND, HEAD, 0.8, 0.2, -5.8);
            }
            case BEHIND -> {
                me(c, legs, 0.16, 0.0, 26.0, -8.0, 4.0, 0.01);
                they(c, legs, -0.05, BEFORE, 0.0, 4.0 + 1.2 * shake, -2.0, 0.0);
                turn(c, HEAD, 3.0 + 4.0 * giggle, 6.0, 5.0);
                turn(c, ME, 3.0, -34.0, 0.0);
                CosyScene.head(c, HEAD, -5.0, -3.4, 0.2, at);
                lips(c, ME, at, 1.0);
                about(c, c[BREATH], 1.0);
                touch(c, MY_LEFT, ME, 6.8, 11.2, 0.4);
                if (scene != Duo.SPYGLASS) {
                    face(c, LEFT_HAND, HEAD, 0.6, 0.4, -6.0);
                }
            }
            default -> {
                seated(time, seed, 1.0, c, legs);
                sits(c, ME, -SIDE + 0.02, 0.0, -30.0, -5.0, 3.0);
                turn(c, HEAD, 4.0 + 4.0 * giggle, -14.0, 4.0 + 4.0 * shake);
                turn(c, ME, 3.0, -24.0, 2.0);
                CosyScene.head(c, HEAD, 5.0, -3.4, -0.6, at);
                lips(c, ME, at, 1.0);
                touch(c, MY_RIGHT, HEAD, 0.0, 8.0, 2.8);
                face(c, RIGHT_HAND, HEAD, -0.8, 0.4, -6.0);
                touch(c, LEFT_HAND, ME, -2.0, 12.8, -3.4);
            }
        }
    }

    // ------------------------------------------------------------------------------------------------------ the partner on the other side

    private static final int[][] HANDS = {{RIGHT_HAND, LEFT_HAND}, {MY_RIGHT, MY_LEFT}};

    /**
     * {@code body} taken elsewhere, everything of it: turned by {@code turn} degrees about where it stands and moved by ({@code r}, {@code u}),
     * its feet stepping while it is on the way ({@code step}: ticks). So they come to their places and do not jump there.
     */
    public static void moved(double[] c, double[] legs, int body, double r, double u, double turn, double step) {
        double a = Math.toRadians(turn);
        double cos = Math.cos(a);
        double sin = Math.sin(a);
        double x = c[body];
        double y = c[body + 1];
        spun(c, body, x, y, r, u, cos, sin);
        c[body + ROLL] += turn;
        for (int hand : body == ME ? HANDS[1] : HANDS[0]) {
            spun(c, hand, x, y, r, u, cos, sin);
            spun(c, hand + 3, 0.0, 0.0, 0.0, 0.0, cos, sin);
        }
        double far = Math.min(1.0, Math.hypot(r, u) * 2.5);
        for (int side = 0; side < 2; side++) {
            int leg = (body == ME ? CosyStand.MINE : CosyStand.HERS) + side * 6;
            spun(legs, leg, x, y, r, u, cos, sin);
            spun(legs, leg + 3, 0.0, 0.0, 0.0, 0.0, cos, sin);
            lift(legs, leg, legs[leg + 2] + 0.10 * far * Math.max(0.0, Math.sin(step * 0.62 + side * Math.PI)));
        }
    }

    private static void spun(double[] c, int at, double x, double y, double r, double u, double cos, double sin) {
        double dx = c[at] - x;
        double dy = c[at + 1] - y;
        c[at] = x + dx * cos - dy * sin + r;
        c[at + 1] = y + dx * sin + dy * cos + u;
    }

    /** All of it as in a mirror that stands along the frame's middle. */
    static void mirror(double[] c, double[] legs) {
        for (int body : new int[] {HEAD, ME}) {
            c[body] = -c[body];
            c[body + ROLL] = -c[body + ROLL];
            c[body + TILT] = -c[body + TILT];
            c[body + TURN] = -c[body + TURN];
            c[body + COCK] = -c[body + COCK];
        }
        for (int[] pair : HANDS) {
            swap(c, pair[0], pair[1]);
        }
        swap(legs, CosyStand.HERS, CosyStand.HERS + 6);
        swap(legs, CosyStand.MINE, CosyStand.MINE + 6);
    }

    private static void swap(double[] c, int a, int b) {
        for (int i = 0; i < 6; i++) {
            double way = i % 3 == 0 ? -1.0 : 1.0;
            double kept = c[a + i] * way;
            c[a + i] = c[b + i] * way;
            c[b + i] = kept;
        }
    }
}
