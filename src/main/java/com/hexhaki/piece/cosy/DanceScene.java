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

import com.hexhaki.piece.dance.DanceMove;

/**
 * A couple's slow dance (pure): the waltz's box step, round and round, and every move of {@link DanceMove} out of it and back into it. The
 * frame is {@link CosyStand}'s, its middle under the two of them, the player facing ahead and the partner facing the player; it turns as
 * they do ({@link #turning}; client/cosy/DanceFx, tools/preview/StandShots).
 */
public final class DanceScene {
    /** From one to the other in the waltz's hold (blocks). */
    static final double APART = 0.52;
    /** How far ahead of the player's feet the middle of the two of them is: they turn about it. */
    public static final double MIDDLE = APART / 2.0;
    /** One step of the box (blocks). */
    static final double STEP = 0.19;
    /** The beats over which they come together at the start. */
    public static final double MEET = 4.0;
    /** Where the feet are after each of the box's six beats (r, u in steps): the player's left and right, the partner's mirrored. */
    private static final double[][] LEFT = {{0, 1}, {0, 1}, {1, 1}, {1, 1}, {0, 0}, {0, 0}};
    private static final double[][] RIGHT = {{0, 0}, {1, 1}, {1, 1}, {1, 0}, {1, 0}, {0, 0}};
    static final double LEG = 12.0 / 16.0;

    private DanceScene() {
    }

    /** How fast the two of them turn (degrees a tick), {@code beat} ticks to the beat, {@code age} ticks into {@code move}, which begins to end at {@code end}. */
    public static double turning(int beat, DanceMove move, double age, double end) {
        double k = weight(age, end);
        double waltz = 13.0 / beat;
        return switch (move) {
            case LIFT -> waltz + k * (330.0 / Math.max(24.0, 6.0 * beat) - waltz);
            case DIP, FINALE -> waltz * (1.0 - k);
            case CLOSE -> waltz * (1.0 - 0.65 * k);
            default -> waltz;
        };
    }

    /** How far they are in a move: in over {@link DanceMove#IN}, out again over {@link DanceMove#OUT} from {@code end} on. */
    public static double weight(double age, double end) {
        return CosyScene.smooth(age / DanceMove.IN) * (1.0 - CosyScene.smooth((age - end) / DanceMove.OUT));
    }

    /**
     * The moment {@code beats} beats into the song, {@code age} ticks into {@code move}, which begins to end {@code end} ticks into it. Into
     * {@code c} ({@link CosyScene}'s channels) and {@code legs} ({@link CosyStand#LEGS}).
     */
    public static void at(double beats, DanceMove move, double age, double end, int seed, double wide, double tall, double[] c, double[] legs) {
        java.util.Arrays.fill(c, 0.0);
        java.util.Arrays.fill(legs, 0.0);
        c[CosyScene.WIDE] = wide;
        c[CosyScene.TALL] = tall;
        c[CosyScene.BREATH] = Math.sin(beats * 0.9 + seed % 7);
        waltz(beats, c, legs, seed);
        double k = move == DanceMove.NONE ? 0.0 : weight(age, end);
        if (k > 0.0) {
            double[] to = c.clone();
            double[] stand = legs.clone();
            java.util.Arrays.fill(to, 0, CosyScene.CHANNELS, 0.0);
            to[CosyScene.WIDE] = wide;
            to[CosyScene.TALL] = tall;
            to[CosyScene.BREATH] = c[CosyScene.BREATH];
            switch (move) {
                case SWAY -> sway(age / (end + DanceMove.OUT), beats, to, stand, seed);
                case TWIRL -> twirl(CosyScene.smooth((age - 4.0) / (end + DanceMove.OUT - 9.0)), to, stand);
                case DIP -> dip(0.0, beats, to, stand);
                case FINALE -> dip(CosyScene.smooth((age - 26.0) / 16.0) * (1.0 - CosyScene.smooth((age - end + 12.0) / 12.0)), beats, to, stand);
                case CLOSE -> close(beats, to, stand);
                case LIFT -> lift(age, to, stand);
                default -> stumble(age, beats, to, stand, seed);
            }
            for (int i = 0; i < c.length; i++) {
                c[i] += (to[i] - c[i]) * k;
            }
            for (int i = 0; i < legs.length; i++) {
                legs[i] += (stand[i] - legs[i]) * k;
            }
            if (move == DanceMove.DIP || move == DanceMove.FINALE) {
                // going down and coming up again, the player's head keeps out of their way
                double between = 4.0 * k * (1.0 - k);
                c[CosyScene.ME + 1] -= 0.13 * between;
                c[CosyScene.HEAD + 1] += 0.06 * between;
            }
            c[CosyScene.SHUT] = to[CosyScene.SHUT] > 0.5 && k > 0.8 ? 1.0 : 0.0;
        }
        c[CosyScene.BLUSH] = Math.max(c[CosyScene.BLUSH], 0.35);
    }

    // ------------------------------------------------------------------------------------------------------ the waltz

    /** The box step in the waltz's hold; at the start they stand a little apart, and come together over the first beats. */
    private static void waltz(double beats, double[] c, double[] legs, int seed) {
        double meet = CosyScene.smooth(beats / MEET);
        double walk = Math.max(0.0, beats - 6.0); // (the first two measures are the song's own)
        double go = CosyScene.smooth(walk / 0.5);
        int n = (int) Math.floor(walk % 6.0);
        double k = go * CosyScene.smooth((walk - Math.floor(walk)) / 0.7);
        int before = (n + 5) % 6;
        double lift = 0.05 * Math.sin(Math.PI * k);
        double[] l = foot(LEFT, before, n, k);
        double[] r = foot(RIGHT, before, n, k);
        double cr = (l[0] + r[0]) / 2.0;
        double cu = (l[1] + r[1]) / 2.0;
        double bar = walk % 3.0 / 3.0;
        double rise = go * 0.022 * Math.sin(Math.PI * bar);
        double lean = go * (n < 3 ? 3.0 : -3.0) * Math.sin(Math.PI * bar);
        double apart = APART + 0.42 * (1.0 - meet);
        boolean leftMoves = moves(LEFT, before, n);
        boolean rightMoves = moves(RIGHT, before, n);
        double hipsMine = LEG * CosyScene.MINE - 0.022 + rise;
        double hipsHers = LEG * c[CosyScene.TALL] - 0.022 + rise;
        CosyStand.put(c, CosyScene.ME, cr, cu, hipsMine, 0.0, lean, 0.0);
        CosyStand.put(c, CosyScene.HEAD, cr + 0.05, cu + apart, hipsHers, 180.0, lean, 0.0);
        stand(legs, CosyStand.MINE, 1.0, r[0] + 0.115, r[1], rightMoves ? lift : 0.0, l[0] - 0.115, l[1], leftMoves ? lift : 0.0);
        stand(legs, CosyStand.HERS, -1.0, l[0] - 0.065, l[1] + apart, leftMoves ? lift : 0.0, r[0] + 0.165, r[1] + apart, rightMoves ? lift : 0.0);
        looks(c, 1.0, 0.7 * CosyScene.glance(beats * 10.0, seed, 260.0, 70.0));
        hold(c, meet, cr - 0.66, cu + APART * 0.5, 1.20 + rise);
    }

    private static double[] foot(double[][] way, int before, int now, double k) {
        return new double[] {STEP * (way[before][0] + (way[now][0] - way[before][0]) * k), STEP * (way[before][1] + (way[now][1] - way[before][1]) * k)};
    }

    private static boolean moves(double[][] way, int before, int now) {
        return way[before][0] != way[now][0] || way[before][1] != way[now][1];
    }

    /** Both soles of one: the right one, the left one (r, u, h each), the knees ahead of them ({@code ahead}: 1 up the frame, -1 down it). */
    static void stand(double[] legs, int at, double ahead, double rr, double ru, double rh, double lr, double lu, double lh) {
        CosyStand.leg(legs, at, 1.0, rr, ru, rh, 0.0, ahead, 0.15);
        CosyStand.leg(legs, at + 6, 1.0, lr, lu, lh, 0.0, ahead, 0.15);
    }

    /** Eyes on each other, {@code k} of the way; {@code away}: the partner's go off over the player's shoulder for a while. */
    static void looks(double[] c, double k, double away) {
        double[] mine = new double[3];
        double[] hers = new double[3];
        CosyScene.body(c, CosyScene.ME, 0.0, -4.0, -4.0, mine);
        CosyScene.body(c, CosyScene.HEAD, 0.0, -4.0, -4.0, hers);
        CosyStand.gaze(c, CosyScene.ME, hers[0], hers[1] + 0.25, hers[2], k);
        CosyStand.gaze(c, CosyScene.HEAD, mine[0], mine[1] - 0.25, mine[2], k);
        CosyStand.gaze(c, CosyScene.HEAD, 1.2, -1.5, 1.3, 0.5 * k * away);
    }

    /** The waltz's hold, {@code k} of the way there: hand in hand at (r, u, h), an arm about the partner, theirs on the player's shoulder. */
    private static void hold(double[] c, double k, double r, double u, double h) {
        CarryScene.rest(c, CosyScene.HEAD, CosyScene.RIGHT_HAND, CosyScene.LEFT_HAND, 0.0, 1.0);
        CarryScene.rest(c, CosyScene.ME, CosyScene.MY_RIGHT, CosyScene.MY_LEFT, 0.0, -1.0);
        CosyStand.hand(c, CosyScene.MY_LEFT, k, r, u - 0.06, h, -0.4, -0.3, -1.0);
        CosyStand.hand(c, CosyScene.RIGHT_HAND, k, r - 0.02, u + 0.07, h + 0.03, -0.4, 0.3, -1.0);
        CosyStand.hand(c, CosyScene.MY_RIGHT, k, CosyScene.HEAD, 5.7, 6.0, 1.0, 1.0, 0.0, -0.55);
        CosyStand.hand(c, CosyScene.LEFT_HAND, k, CosyScene.ME, -5.2, -1.6, 0.6, 1.0, 0.1, -0.2);
    }

    // ------------------------------------------------------------------------------------------------------ the moves

    /** Side to side together, the hands they hold leading. */
    private static void sway(double q, double beats, double[] c, double[] legs, int seed) {
        double lean = 13.0 * Math.sin(Math.PI * 2.0 * q);
        double side = 0.10 * Math.sin(Math.PI * 2.0 * q);
        CosyStand.put(c, CosyScene.ME, -side, 0.0, LEG * CosyScene.MINE - 0.045, 0.0, lean, 0.0);
        CosyStand.put(c, CosyScene.HEAD, 0.05 - side, APART, LEG * c[CosyScene.TALL] - 0.045, 180.0, lean, 0.0);
        double free = 0.05 * Math.abs(Math.sin(Math.PI * 2.0 * q));
        boolean left = lean > 0.0;
        stand(legs, CosyStand.MINE, 1.0, 0.17, 0.0, left ? free : 0.0, -0.17, 0.0, left ? 0.0 : free);
        stand(legs, CosyStand.HERS, -1.0, -0.12, APART, left ? 0.0 : free, 0.22, APART, left ? free : 0.0);
        looks(c, 1.0, 0.0);
        hold(c, 1.0, -0.66 - side, APART * 0.5, 1.20 - 0.012 * lean);
    }

    /** Let go for a whole turn on their own, one arm up, and caught again; {@code q} of the turn. */
    private static void twirl(double q, double[] c, double[] legs) {
        double out = Math.sin(Math.PI * q);
        double loose = CosyScene.smooth(Math.min(q, 1.0 - q) / 0.10);
        double u = APART + 0.35 * out;
        double tall = c[CosyScene.TALL];
        double turn = 360.0 * q;
        double up = 0.045 * out;
        CosyStand.put(c, CosyScene.ME, 0.0, -0.04 * out, LEG * CosyScene.MINE - 0.02, 0.0, 2.0 * out, 3.0 * out);
        CosyStand.put(c, CosyScene.HEAD, 0.05 - 0.05 * out, u, LEG * tall - 0.02 + up, 180.0 - turn + (q > 0.5 ? 360.0 : 0.0), 0.0, 0.0); // (round to where they began)
        stand(legs, CosyStand.MINE, 1.0, 0.15, -0.06, 0.0, -0.15, 0.10 * out, 0.0);
        // on the ball of one foot, the other drawn up beside its knee, both knees ahead of them all the way round (CosyScene.body's own facing)
        double a = Math.toRadians(turn);
        double[] hip = new double[3];
        CosyScene.body(c, CosyScene.HEAD, -1.4, 24.0, 0.0, hip);
        double ahead = -Math.cos(a);
        double across = -Math.sin(a);
        CosyStand.leg(legs, CosyStand.HERS, 1.0, hip[0], hip[1], up, across, ahead, 0.1);
        CosyScene.body(c, CosyScene.HEAD, 1.6, 24.0 - 5.0 * out, 1.5 * out, hip);
        CosyStand.leg(legs, CosyStand.HERS + 6, 1.0, hip[0], hip[1], Math.max(0.0, hip[2]), across, ahead, 0.1);
        looks(c, 1.0, 0.0);
        c[CosyScene.HEAD + CosyScene.TURN] *= 1.0 - out;
        c[CosyScene.HEAD + CosyScene.NOD] *= 1.0 - out;
        hold(c, 1.0, -0.62, APART * 0.5, 1.20);
        CosyStand.hand(c, CosyScene.MY_LEFT, loose, -0.46, 0.40, 1.42, -0.5, -0.2, -1.0);
        CosyStand.hand(c, CosyScene.MY_RIGHT, loose, 0.52, 0.34, 1.12, 0.6, -0.2, -1.0);
        // (the elbow of the raised arm out to her side, clear of her head)
        double[] side = new double[3];
        double[] neck = new double[3];
        CosyScene.body(c, CosyScene.HEAD, -16.0, 0.0, -4.0, side);
        CosyScene.body(c, CosyScene.HEAD, 0.0, 0.0, 0.0, neck);
        CosyStand.hand(c, CosyScene.RIGHT_HAND, loose, CosyScene.HEAD, -7.6, -5.6, -0.6, side[0] - neck[0], side[1] - neck[1], -0.1);
        // (up and down again in front of her, never round behind her shoulder)
        CosyScene.body(c, CosyScene.HEAD, 0.0, 0.0, -4.0, side);
        for (int i = 0; i < 3; i++) {
            c[CosyScene.RIGHT_HAND + i] += (side[i] - neck[i]) * 4.0 * loose * (1.0 - loose);
        }
        CosyStand.hand(c, CosyScene.LEFT_HAND, loose, CosyScene.HEAD, 11.5, 8.2, -1.0, 0.0, 0.0, -1.0);
    }

    /** Laid back over the player's right arm, one leg drawn up; {@code near} of the way to a kiss. */
    private static void dip(double near, double beats, double[] c, double[] legs) {
        double tall = c[CosyScene.TALL];
        double breath = c[CosyScene.BREATH];
        CosyStand.put(c, CosyScene.ME, -0.02 + 0.03 * near, 0.0, LEG * CosyScene.MINE - 0.10 - 0.02 * near, -20.0, -2.0 - 0.2 * near, 5.0 + 0.4 * near);
        stand(legs, CosyStand.MINE, 1.0, 0.34, 0.12, 0.0, -0.30, -0.12, 0.0);
        // whatever their size, it is their shoulders that lie on the player's arm
        double longer = LEG * (tall - CosyScene.MINE);
        CosyStand.put(c, CosyScene.HEAD, -0.17 - longer * 0.77, 0.42, 0.64 + 0.012 * near + 0.004 * breath - longer * 0.64, 97.0 + 4.0 * near, -50.0 + 2.0 * near, 0.0);
        CosyStand.leg(legs, CosyStand.HERS, 1.0, -0.40, 0.50, 0.0, -0.7, -0.3, 0.6);
        CosyStand.leg(legs, CosyStand.HERS + 6, 1.0, -0.76, 0.36, 0.40 * tall, -0.3, -0.2, 1.0);
        double[] face = new double[3];
        CosyScene.body(c, CosyScene.HEAD, 0.0, -4.0, -4.0, face);
        CosyStand.gaze(c, CosyScene.ME, face[0], face[1], face[2], 1.0);
        CosyScene.body(c, CosyScene.ME, 0.0, -4.0, -4.0, face);
        CosyStand.gaze(c, CosyScene.HEAD, face[0], face[1], face[2], 1.0);
        CarryScene.rest(c, CosyScene.HEAD, CosyScene.RIGHT_HAND, CosyScene.LEFT_HAND, 0.0, 1.0);
        CarryScene.rest(c, CosyScene.ME, CosyScene.MY_RIGHT, CosyScene.MY_LEFT, 0.0, -1.0);
        CosyStand.hand(c, CosyScene.MY_RIGHT, 1.0, CosyScene.HEAD, 0.0, 4.0, 3.2, 0.8, -0.3, -0.6);
        CosyStand.hand(c, CosyScene.MY_LEFT, 1.0, CosyScene.HEAD, -1.0, 11.0, -2.8, -0.8, -0.2, -0.5);
        CosyStand.hand(c, CosyScene.RIGHT_HAND, 1.0, CosyScene.ME, 1.8, 4.2, -3.1, -1.0, 0.45, -0.35);
        CosyStand.hand(c, CosyScene.LEFT_HAND, 1.0, CosyScene.HEAD, 10.5, 8.0, 2.0, 0.6, 0.8, -0.5);
        c[CosyScene.SHUT] = near > 0.7 ? 1.0 : 0.0;
        c[CosyScene.BLUSH] = 0.5 + 0.4 * near;
    }

    /** Forehead to forehead, barely moving. */
    static void close(double beats, double[] c, double[] legs) {
        double slow = 3.5 * Math.sin(Math.PI * beats / 3.0);
        double side = 0.03 * Math.sin(Math.PI * beats / 3.0);
        double tall = c[CosyScene.TALL];
        double apart = APART - 0.02;
        CosyStand.put(c, CosyScene.ME, -side, 0.0, LEG * CosyScene.MINE - 0.03, 0.0, slow, 0.0);
        CosyStand.put(c, CosyScene.HEAD, -side, apart, LEG * tall - 0.03, 180.0, slow, 0.0);
        stand(legs, CosyStand.MINE, 1.0, 0.14, 0.0, 0.0, -0.14, 0.0, 0.0);
        stand(legs, CosyStand.HERS, -1.0, -0.10, apart, 0.0, 0.10, apart, 0.0);
        double lower = (tall - CosyScene.MINE) * 60.0;
        c[CosyScene.ME + CosyScene.NOD] = -9.0 + lower;
        c[CosyScene.HEAD + CosyScene.NOD] = -7.0 - lower;
        CarryScene.rest(c, CosyScene.HEAD, CosyScene.RIGHT_HAND, CosyScene.LEFT_HAND, 0.0, 1.0);
        CarryScene.rest(c, CosyScene.ME, CosyScene.MY_RIGHT, CosyScene.MY_LEFT, 0.0, -1.0);
        CosyStand.hand(c, CosyScene.MY_RIGHT, 1.0, CosyScene.HEAD, 5.6, 8.0, 0.2, 1.0, 0.0, -0.4);
        CosyStand.hand(c, CosyScene.MY_LEFT, 1.0, CosyScene.HEAD, -5.6, 8.0, 0.2, -1.0, 0.0, -0.4);
        CosyStand.hand(c, CosyScene.RIGHT_HAND, 1.0, CosyScene.ME, 5.4, -1.5, 0.4, -1.0, 0.1, -0.3);
        CosyStand.hand(c, CosyScene.LEFT_HAND, 1.0, CosyScene.ME, -5.4, -1.5, 0.4, 1.0, 0.1, -0.3);
        c[CosyScene.SHUT] = 1.0;
        c[CosyScene.BLUSH] = 0.8;
    }

    /** Off their feet, held up by the waist, looking down at the player. */
    private static void lift(double age, double[] c, double[] legs) {
        double tall = c[CosyScene.TALL];
        double high = 1.17 + 0.015 * Math.sin(age * 0.2) + LEG * (tall - CosyScene.MINE) * 0.2;
        CosyStand.put(c, CosyScene.ME, 0.0, 0.0, LEG * CosyScene.MINE - 0.03, 0.0, 0.0, -5.0);
        stand(legs, CosyStand.MINE, 1.0, 0.16, 0.06, 0.0, -0.16, -0.06, 0.0);
        CosyStand.put(c, CosyScene.HEAD, 0.0, 0.50, high, 180.0, 0.0, -13.0);
        CosyStand.leg(legs, CosyStand.HERS, 1.0, -0.10, 0.88, high - 0.44, 0.0, -0.6, -1.0);
        CosyStand.leg(legs, CosyStand.HERS + 6, 1.0, 0.10, 1.00, high - 0.30, 0.0, -0.6, -1.0);
        double[] face = new double[3];
        CosyScene.body(c, CosyScene.HEAD, 0.0, -4.0, -4.0, face);
        CosyStand.gaze(c, CosyScene.ME, face[0], face[1] + 0.35, face[2], 1.0);
        CosyScene.body(c, CosyScene.ME, 0.0, -4.0, -4.0, face);
        CosyStand.gaze(c, CosyScene.HEAD, face[0], face[1] - 0.4, face[2], 1.0);
        CarryScene.rest(c, CosyScene.HEAD, CosyScene.RIGHT_HAND, CosyScene.LEFT_HAND, 0.0, 1.0);
        CarryScene.rest(c, CosyScene.ME, CosyScene.MY_RIGHT, CosyScene.MY_LEFT, 0.0, -1.0);
        CosyStand.hand(c, CosyScene.MY_RIGHT, 1.0, CosyScene.HEAD, 5.4, 9.0, -0.5, 1.0, -0.2, -0.5);
        CosyStand.hand(c, CosyScene.MY_LEFT, 1.0, CosyScene.HEAD, -5.4, 9.0, -0.5, -1.0, -0.2, -0.5);
        CosyStand.hand(c, CosyScene.RIGHT_HAND, 1.0, CosyScene.ME, 5.4, -1.4, -0.4, -1.0, 0.2, 0.2);
        CosyStand.hand(c, CosyScene.LEFT_HAND, 1.0, CosyScene.ME, -5.4, -1.4, -0.4, 1.0, 0.2, 0.2);
        c[CosyScene.BLUSH] = 0.6;
    }

    /** Somebody's toes: a hop, a laugh, and on. */
    private static void stumble(double age, double beats, double[] c, double[] legs, int seed) {
        double jolt = Math.exp(-age / 9.0) * Math.sin(age * 0.55);
        double tall = c[CosyScene.TALL];
        CosyStand.put(c, CosyScene.ME, 0.0, -0.02, LEG * CosyScene.MINE - 0.05, 0.0, -4.0 * jolt, 7.0 * jolt);
        CosyStand.put(c, CosyScene.HEAD, 0.05, APART + 0.05, LEG * tall - 0.03 + 0.05 * Math.abs(jolt), 180.0, 7.0 * jolt, 4.0 * jolt);
        stand(legs, CosyStand.MINE, 1.0, 0.16, 0.04, 0.0, -0.16, -0.08, 0.0);
        stand(legs, CosyStand.HERS, -1.0, -0.10, APART + 0.12, 0.10 * Math.exp(-age / 14.0), 0.20, APART + 0.05, 0.0);
        looks(c, 1.0, 0.0);
        hold(c, 1.0, -0.62, APART * 0.5, 1.16 + 0.05 * jolt);
        c[CosyScene.SHUT] = age > 5.0 ? 1.0 : 0.0; // (laughing)
    }
}
