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

import com.hexhaki.piece.stare.StareGame;
import com.hexhaki.piece.stare.StareMoment;
import com.hexhaki.piece.stare.StareTrick;

/**
 * A staring contest's two bodies (pure): cross-legged on the ground face to face, knees nearly touching, in {@link CosyStand}'s frame with
 * the player at its origin. What the partner tries is all in how they lean, hold their head and move their hands ({@link StareFace} has
 * the rest of it), and so is what the player's own tricks do to them, who blinked, and the prize.
 */
public final class StareScene {
    /** From where the player sits to where the partner does (blocks), and the middle between them. */
    public static final double APART = 1.24;
    public static final double MIDDLE = APART / 2.0;
    /** How wide the player's own view is (degrees): it closes in on their eyes as the stare goes on. */
    public static final double WIDE_VIEW = 60.0;
    public static final double CLOSE_VIEW = 47.0;
    /** The seat over the ground (the model's pixels). */
    private static final double SEAT = 2.3;

    private StareScene() {
    }

    /** How far a trick is in it, {@code t} ticks into its {@code all}: in over {@code in}, out at its end over {@code out}. */
    static double on(double t, double all, double in, double out) {
        return CosyScene.smooth(t / in) * CosyScene.smooth((all - t) / out);
    }

    /** How strongly the player's own trick works on them now (0..1). */
    static double struck(StareMoment m, double partial) {
        return m.mine == StareTrick.NONE ? 0.0 : on(m.mineAge + partial - StareGame.LANDS, StareGame.MINE - StareGame.LANDS, 4.0, 9.0);
    }

    /** The moment {@code m} ({@code partial} of a tick on), {@code time} ticks into the whole of it, into {@code c} ({@link CosyScene}'s channels) and {@code legs}. */
    public static void at(double time, StareMoment m, double partial, int seed, double wide, double tall, double[] c, double[] legs) {
        java.util.Arrays.fill(c, 0.0);
        c[CosyScene.WIDE] = wide;
        c[CosyScene.TALL] = tall;
        double breath = Math.sin(time * 0.075 + seed % 7);
        c[CosyScene.BREATH] = breath;
        double since = m.since + partial;
        boolean staring = m.phase == StareGame.Phase.STARE;
        // (a blink cuts everything else short)
        double lasts = m.phase == StareGame.Phase.BLINK ? 1.0 - CosyScene.smooth(since / 9.0) : 1.0;
        double t = m.theirsAge + partial;
        double tries = m.theirs == StareTrick.NONE ? 0.0 : lasts * on(t, StareGame.TRICK, StareGame.WIND * 0.7, 12.0);
        double breeze = m.theirs == StareTrick.BREEZE ? tries : 0.0;
        double funny = m.theirs == StareTrick.FUNNY ? tries : 0.0;
        double sweet = m.theirs == StareTrick.SWEET ? tries : 0.0;
        double own = m.mine == StareTrick.NONE ? 0.0 : on(m.mineAge + partial, StareGame.MINE, 6.0, 9.0);
        double silly = m.mine == StareTrick.SILLY ? own : 0.0;
        double lean = m.mine == StareTrick.LEAN ? own : 0.0;
        double struck = struck(m, partial);
        double waver = m.waver < 0 ? 0.0 : lasts * on(m.waver + partial, StareGame.WAVER, 8.0, 8.0);
        boolean blink = m.phase == StareGame.Phase.BLINK;
        double cheers = blink && m.blinked ? on(since, StareGame.BLINKED, 7.0, 16.0) : 0.0;
        double hides = blink && !m.blinked ? on(since - 5.0, StareGame.BLINKED - 12.0, 9.0, 14.0) : 0.0;
        double prize = m.phase == StareGame.Phase.PRIZE ? on(since, m.prize.ticks, 16.0, 16.0) : 0.0;
        double kiss = m.prize == StareGame.Prize.KISS ? prize : 0.0;
        double secret = m.prize == StareGame.Prize.SECRET ? prize : 0.0;
        double praise = m.prize == StareGame.Prize.PRAISE ? prize : 0.0;
        double fond = m.phase == StareGame.Phase.CHOOSE || m.phase == StareGame.Phase.AGAIN ? CosyScene.smooth(since / 14.0) : 0.0;
        double shakes = (0.9 * struck * (m.mine == StareTrick.SILLY ? 1.0 : 0.5) + 0.8 * hides + 0.5 * waver) * Math.sin(time * 1.9);

        // the player: straight, a little ahead; closer for a trick, and for a kiss
        double seat = SEAT / 16.0;
        double nod = 5.0 + 15.0 * lean + (m.blinked ? 11.0 : 19.0) * kiss + 4.0 * praise;
        CosyStand.put(c, CosyScene.ME, 0.0, 0.0, seat * CosyScene.MINE, 0.0, 0.0, nod + 0.4 * breath);
        c[CosyScene.ME + CosyScene.NOD] = -nod * 0.75;
        c[CosyScene.ME + CosyScene.COCK] = 13.0 * silly * Math.sin(time * 0.9) + (m.mine == StareTrick.WINK ? -9.0 * own : 0.0);
        sits(c, legs, CosyStand.MINE, CosyScene.ME, 0.0, 1.0, CosyScene.MINE);

        // the partner: the stare draws them closer too
        double drawn = staring ? 3.0 * CosyScene.smooth(since / 500.0) : 0.0;
        double toward = 5.0 + drawn + 15.0 * breeze + 5.0 * sweet + 3.0 * funny - 7.0 * struck * (m.mine == StareTrick.LEAN ? 1.0 : 0.3) - 6.0 * hides - 5.0 * cheers
            + (m.blinked ? 36.0 : 29.0) * kiss + 27.0 * secret + 7.0 * praise;
        double sway = 1.6 * Math.sin(time * 0.05 + seed) * fond + 4.0 * cheers * Math.sin(time * 0.55);
        CosyStand.put(c, CosyScene.HEAD, 0.05 * secret, APART - 0.13 * kiss, seat * tall + 0.09 * kiss + 0.05 * cheers * Math.abs(Math.sin(time * 0.55)), 180.0, 14.0 * secret + sway + 0.6 * shakes,
            -toward + 0.4 * breath);
        double[] eyes = new double[3];
        CosyScene.body(c, CosyScene.ME, 0.0, -4.2, -3.0, eyes);
        CosyStand.gaze(c, CosyScene.HEAD, eyes[0], eyes[1], eyes[2], 1.0);
        c[CosyScene.HEAD + CosyScene.TURN] *= 1.0 - 0.9 * secret;
        c[CosyScene.HEAD + CosyScene.TURN] += 1.2 * shakes + 26.0 * fond * CosyScene.glance(time, seed, 170.0, 40.0) * 0.6;
        c[CosyScene.HEAD + CosyScene.NOD] += 12.0 * hides + 1.0 * shakes - 6.0 * cheers - 5.0 * kiss;
        c[CosyScene.HEAD + CosyScene.COCK] += 13.0 * funny * Math.sin(t * 0.42) + 11.0 * sweet + 9.0 * fond * Math.sin(time * 0.03 + seed) + 8.0 * kiss + 7.0 * praise + 1.1 * shakes;
        sits(c, legs, CosyStand.HERS, CosyScene.HEAD, APART, -1.0, tall);
        c[CosyScene.SHUT] = blink && !m.blinked && since < StareGame.BLINKED - 14.0 || kiss > 0.72 ? 1.0 : 0.0;
        c[CosyScene.BLUSH] = Math.min(1.0, 0.16 + 0.35 * sweet + 0.5 * waver + struck * (m.mine == StareTrick.SILLY ? 0.35 : 0.8) + hides + 0.55 * fond + 0.8 * prize + 0.4 * cheers);
        c[CosyScene.MY_SHUT] = blink && m.blinked && since < StareGame.BLINKED - 14.0 || kiss > 0.72 ? 1.0 : 0.0;

        hands(c, time, t, tall, breeze, funny, sweet, cheers, hides, secret, praise, silly, breath);

        // where the player's own eyes are, and theirs
        c[CosyScene.EYE] = eyes[0];
        c[CosyScene.EYE + 1] = eyes[1] - 0.24 * kiss; // (drawn back from a kiss, or there would be nothing of it to see)
        c[CosyScene.EYE + 2] = eyes[2];
        double[] aim = new double[3];
        CosyScene.head(c, CosyScene.HEAD, 0.0, -2.4 + 0.6 * kiss, -4.0, aim);
        System.arraycopy(aim, 0, c, CosyScene.AIM, 3);
        seen(c, time, silly, praise);
    }

    /** Cross-legged: each foot under the other shin, the knees out to the sides and down. */
    private static void sits(double[] c, double[] legs, int at, int body, double u, double way, double size) {
        double k = size / CosyScene.MINE;
        for (int side = 0; side < 2; side++) {
            // (the frame's right is the player's own; the partner faces them)
            double out = (side == 0 ? 1.0 : -1.0) * way;
            boolean front = side == 0;
            CosyStand.leg(legs, at + side * 6, 1.0, -out * (front ? 0.15 : 0.12) * k, u + way * (front ? 0.33 : 0.21) * k, 0.075 * k, out, way * 0.42, 0.10);
        }
    }

    private static void hands(double[] c, double time, double t, double tall, double breeze, double funny, double sweet, double cheers, double hides, double secret,
                              double praise, double silly, double breath) {
        double k = tall / CosyScene.MINE;
        for (int side = 0; side < 2; side++) {
            double x = side == 0 ? -1.0 : 1.0;
            int hand = side == 0 ? CosyScene.RIGHT_HAND : CosyScene.LEFT_HAND;
            double r = x; // (theirs is the other way about: their right hand is on the player's left)
            // in the lap, on the ankles
            CosyStand.hand(c, hand, 1.0, r * 0.13 * k, APART - 0.27 * k, 0.19 * k + 0.004 * breath, r * 0.9, 0.35, -0.35);
            // on the knees, leaning on them to blow
            CosyStand.hand(c, hand, breeze, r * 0.30 * k, APART - 0.20 * k, 0.20 * k, r * 0.9, 0.5, 0.1);
            // antlers, waggling
            double[] p = new double[3];
            CosyScene.head(c, CosyScene.HEAD, x * 7.6, -6.0 + 1.0 * Math.sin(t * 0.9 + side * 1.6), -2.4, p);
            CosyStand.hand(c, hand, funny, p[0], p[1], p[2], r * 0.55, -0.1, -1.0);
            // their chin in their hands
            CosyScene.head(c, CosyScene.HEAD, x * 4.0, -0.4, -4.4, p);
            CosyStand.hand(c, hand, sweet, p[0], p[1], p[2], r * 0.75, 0.35, -0.8);
            // both arms up
            CosyScene.body(c, CosyScene.HEAD, x * (7.4 + 0.8 * Math.sin(time * 0.55 + side)), -9.0, -1.0, p);
            CosyStand.hand(c, hand, cheers, p[0], p[1], p[2], r * 0.9, 0.1, 0.1);
            // over the face
            CosyScene.head(c, CosyScene.HEAD, x * 2.9, -2.8 + 1.8 * Math.max(0.0, Math.sin(time * 0.11)), -5.6, p);
            CosyStand.hand(c, hand, hides, p[0], p[1], p[2], r * 0.9, 0.1, -0.8);
            // a word behind the hand
            if (side == 1) {
                CosyScene.head(c, CosyScene.HEAD, 4.6, -0.4, -5.2, p);
                CosyStand.hand(c, hand, secret, p[0], p[1], p[2], 0.7, 0.3, -0.7);
            }
            // the player's hands taken
            CosyStand.hand(c, hand, praise, r * 0.075, MIDDLE + 0.05, 0.70 + 0.012 * breath, r * 0.8, 0.5, -0.6);

            int mine = side == 0 ? CosyScene.MY_RIGHT : CosyScene.MY_LEFT;
            double m = -x; // (the player's right hand is on the right)
            CosyStand.hand(c, mine, 1.0, m * 0.13, 0.27, 0.19, m * 0.9, -0.35, -0.35);
            CosyScene.head(c, CosyScene.ME, x * 6.0, -6.4 + 0.8 * Math.sin(time * 0.9 + side * 1.6), -1.4, p);
            CosyStand.hand(c, mine, silly, p[0], p[1], p[2], m * 0.9, 0.0, -0.5);
            CosyStand.hand(c, mine, praise, m * 0.085, MIDDLE - 0.05, 0.68 + 0.012 * breath, m * 0.8, -0.5, -0.6);
        }
    }

    /** The player's own hands in their own view: waggled at its edges, or in the partner's. */
    private static void seen(double[] c, double time, double silly, double praise) {
        double[] axes = CosyScene.sight(c);
        for (int side = 0; side < 2; side++) {
            double out = side == 0 ? 1.0 : -1.0;
            int mine = side == 0 ? CosyScene.MY_RIGHT : CosyScene.MY_LEFT;
            c[CosyScene.SHOWN + side] = Math.max(silly, praise);
            for (int i = 0; i < 3; i++) {
                double waggles = c[CosyScene.EYE + i] + axes[6 + i] * 0.46 + axes[i] * out * 0.31 + axes[3 + i] * (0.10 + 0.045 * Math.sin(time * 0.9 + side * 1.6));
                c[CosyScene.SEEN + side * 3 + i] = praise > silly ? c[mine + i] : waggles;
            }
        }
    }

    /**
     * How far shut the player's own eyes are (0..1): heavier as their nerve goes, narrowed against the wind, shut when they blink and for a
     * kiss.
     */
    public static double lids(StareMoment m, double partial, double time) {
        double since = m.since + partial;
        double k = 0.0;
        if (m.phase == StareGame.Phase.STARE) {
            double low = CosyScene.smooth((0.62 - m.nerve) / 0.62);
            k = low * (0.40 + 0.035 * Math.sin(time * (0.5 + low)));
            double t = m.theirsAge + partial;
            if (m.theirs == StareTrick.BREEZE && m.answer > 0) {
                k = Math.max(k, 0.44 * on(t, StareGame.TRICK, 5.0, 12.0));
            } else if (m.theirs != StareTrick.NONE && m.answer < 0) {
                k = Math.max(k, 0.52 * on(StareGame.TRICK - t, StareGame.TRICK, 12.0, 4.0) * Math.abs(Math.sin(t * 0.5)));
            }
        } else if (m.phase == StareGame.Phase.BLINK && m.blinked) {
            k = CosyScene.smooth(since / 3.0) * CosyScene.smooth((20.0 - since) / 7.0);
        } else if (m.phase == StareGame.Phase.PRIZE && m.prize == StareGame.Prize.KISS) {
            k = 0.94 * on(since - 13.0, m.prize.ticks - 20.0, 8.0, 12.0);
        }
        return Math.max(0.0, Math.min(1.0, k));
    }

    /** How far the player's own head is to one side (degrees): with a wink, with a silly face. */
    public static double roll(StareMoment m, double partial, double time) {
        if (m.mine == StareTrick.NONE) {
            return 0.0;
        }
        double k = on(m.mineAge + partial, StareGame.MINE, 6.0, 9.0);
        return m.mine == StareTrick.WINK ? 9.0 * k : m.mine == StareTrick.SILLY ? 7.0 * k * Math.sin(time * 0.9) : 0.0;
    }

    /** How wide the player's own view is now (degrees). */
    public static double view(StareMoment m, double partial) {
        double since = m.since + partial;
        double k = switch (m.phase) {
            case READY -> 0.0;
            case STARE -> 0.35 * CosyScene.smooth(since / 30.0) + 0.65 * CosyScene.smooth(since / 520.0);
            case BLINK -> 0.6 * (1.0 - CosyScene.smooth(since / 10.0));
            default -> 0.0;
        };
        return WIDE_VIEW + (CLOSE_VIEW - WIDE_VIEW) * k;
    }
}
