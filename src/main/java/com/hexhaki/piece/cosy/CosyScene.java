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

import java.util.Arrays;

/**
 * Two in one bed (pure): how a player and their spouse lie together, moment by moment. The player lies in the left half, the spouse always
 * at their right. Both are whole people here: a head on a neck, a body from the head to the hips, two arms whose hands are laid on real
 * places of either body, so one description serves the player's own eyes and anybody who looks on from beside the bed. A way of lying
 * ({@link Posture}) goes on for as long as the player likes; an act ({@link Act}: a hand through their hair, a kiss) lasts as long as its key
 * is held. The server says which and since when (server/CosyServer), every client and the previews draw the same (client/npc/CosyFx,
 * tools/preview/CosyShots).
 *
 * Places are in the bed's own frame, in blocks: r to the player's right (toward the spouse) from the middle between the two pillows, u up
 * from the mattress, h toward the head of the bed from where the heads lie. A place on a body is as the player model has it, in pixels: x to
 * its left, y down from the neck, z to its back.
 */
public final class CosyScene {
    /** Ways of lying (sent by ordinal: new ones at the end). */
    public enum Posture {
        /** Side by side on their backs, holding hands. */
        BACK("Side by side"),
        /** The spouse lying back in the player's arm, held from behind. */
        SPOON("In my arms"),
        /** Face to face. */
        FACE("Face to face"),
        /** The spouse's head on the player's chest. */
        CHEST("On my chest"),
        /** The spouse sitting up, the player's head in their lap. */
        LAP("In your lap");

        public final String title;

        Posture(String title) {
            this.title = title;
        }

        public static Posture byOrdinal(int ordinal) {
            Posture[] all = values();
            return ordinal >= 0 && ordinal < all.length ? all[ordinal] : BACK;
        }
    }

    /** Something done for as long as it is held (sent by ordinal: new ones at the end). */
    public enum Act {
        NONE(0, 0),
        /** A hand through their hair, stroke after stroke. */
        HAIR(46, 0),
        /** Pulled in tight. */
        SQUEEZE(26, 0),
        /** Fingers laced, held up between them. */
        HANDS(40, 0),
        /** Lips where the way of lying has them: the cheek, the mouth, the crown of the head. */
        KISS(44, 0),
        TICKLE(16, 0),
        /** Nose to nose. */
        NOSE(80, 80),
        WHISPER(80, 80),
        HUM(320, 320),
        /** The spouse's own answer: they snuggle in closer. */
        NUZZLE(70, 70);

        /** The least it lasts (a tap), and the most (0: as long as it is held). */
        public final int least;
        public final int most;

        Act(int least, int most) {
            this.least = least;
            this.most = most;
        }

        public static Act byOrdinal(int ordinal) {
            Act[] all = values();
            return ordinal >= 0 && ordinal < all.length ? all[ordinal] : NONE;
        }
    }

    private CosyScene() {
    }

    // ------------------------------------------------------------------------------------------------------ what a moment holds

    /**
     * A body: the middle of its head (r, u, h); rolled about its length (0 on the back, 90 facing left, -90 facing right), its feet out to the
     * right, its head end raised (degrees); the head on its neck (degrees, as the model has it: down, sideways, to a shoulder). The spouse's
     * is at {@link #HEAD}, the player's at {@link #ME}.
     */
    public static final int HEAD = 0;
    public static final int ROLL = 3;
    public static final int TILT = 4;
    public static final int PITCH = 5;
    public static final int NOD = 6;
    public static final int TURN = 7;
    public static final int COCK = 8;
    /** The spouse's hands and where their elbows point (r, u, h). */
    public static final int RIGHT_HAND = 9;
    public static final int RIGHT_POLE = 12;
    public static final int LEFT_HAND = 15;
    public static final int LEFT_POLE = 18;
    /** Their legs drawn up (degrees), the upper one a little more. */
    public static final int CURL = 21;
    public static final int CURL_MORE = 22;
    /** The player's eyes (r, u, h), how far the view tips toward the pillow while it is on the spouse (degrees), where it is led (r, u, h), the lids (0 open, 1 shut). */
    public static final int EYE = 23;
    public static final int LEAN = 26;
    public static final int AIM = 27;
    public static final int LIDS = 30;
    /** The player's hands and where their elbows point. */
    public static final int MY_RIGHT = 31;
    public static final int MY_RIGHT_POLE = 34;
    public static final int MY_LEFT = 37;
    public static final int MY_LEFT_POLE = 40;
    public static final int MY_CURL = 43;
    /** The spouse's cheeks (0..1), and their eyes shut (over a half); the player's own shut, as others see them. */
    public static final int BLUSH = 44;
    public static final int SHUT = 45;
    public static final int MY_SHUT = 46;
    /** A breath: -1 out, 1 in. */
    public static final int BREATH = 47;
    /** How far the look is led to {@link #AIM} (0: the player's own, 1 held on it). */
    public static final int LED = 48;
    /** The spouse's own size, breadth and height (0.9375: a player's); the caller's. */
    public static final int WIDE = 49;
    public static final int TALL = 50;
    /** The player's body, as the spouse's. */
    public static final int ME = 51;
    /** How far the player's own hands are in their own view (0: out of it, 1: where they are): the right one's, then the left one's. */
    public static final int SHOWN = 60;
    /** Where those hands are in it: where they are, or for a stroke of the hair on the side of the head that is in view, past the face. */
    public static final int SEEN = 62;
    public static final int CHANNELS = 68;

    /** A player's size. */
    public static final double MINE = 0.9375;
    /** Ticks from one way of lying to another. */
    public static final double TURNS = 34.0;
    /** Ticks an act takes to end once it is let go. */
    public static final double TAIL = 20.0;
    /** A breath in and out (ticks). */
    static final double BREATHS = 84.0;
    /** One stroke through their hair and the hand back (ticks). */
    public static final double STROKE = 56.0;
    /** The part of a stroke that goes down. */
    public static final double DOWN = 0.68;
    /** A kiss held this long grows deeper (ticks). */
    public static final double DEEPER = 46.0;

    /** The side of the head the player's own eyes see a stroke on, for every way of lying: across and through the head, from how far down it to how far. */
    static final double[][] STROKES = {{5.2, 1.5, -7.0, 2.0}, {5.0, 2.0, -6.5, 2.5}, {-5.2, 1.5, -6.5, 2.5}, {5.2, 2.0, -7.0, 2.0}, {5.2, 1.5, -6.0, 2.0}};

    /** An act now: which, since when, and how long since it was let go (negative: held). */
    record Doing(Act act, double age, double gone) {
        /** In over {@code a} ticks, out over {@code b} once let go. */
        double on(double a, double b) {
            double left = this.act.most > 0 ? smooth((this.act.most - this.age) / b) : this.gone < 0.0 ? 1.0 : smooth(1.0 - this.gone / b);
            return smooth(this.age / a) * left;
        }
    }

    /** Whether an act begun {@code age} ticks ago and let go {@code gone} ago has ended. */
    public static boolean over(Act act, double age, double gone) {
        return act == Act.NONE || (act.most > 0 ? age >= act.most : gone >= TAIL);
    }

    /**
     * The moment: lying as {@code to} since {@code since} ticks, as {@code from} before; {@code act} begun {@code age} ticks ago and let go
     * {@code gone} ago (negative: held still); {@code time} runs on all along, {@code warm} is how close the evening has brought them (0..1),
     * {@code seed} is the spouse's own, {@code wide} and {@code tall} their size.
     */
    public static double[] at(Posture from, Posture to, double since, Act act, double age, double gone, double time, double warm, int seed, double wide,
                              double tall, double[] out) {
        double k = smooth(since / TURNS);
        Doing doing = new Doing(age < 0.0 ? Act.NONE : act, age, gone);
        lie(to, doing, time, warm, seed, wide, tall, out);
        if (k < 1.0) {
            double[] was = new double[CHANNELS];
            lie(from, new Doing(Act.NONE, 0.0, 0.0), time, warm, seed, wide, tall, was);
            double turned = Math.max(Math.abs(out[ROLL] - was[ROLL]), Math.abs(out[ME + ROLL] - was[ME + ROLL]));
            // one makes room before the other moves: into the lap they sit up first, onto the chest the player lies back first, and the other way round
            double first = smooth(since / TURNS * 1.9);
            double then = smooth(since / TURNS * 1.9 - 0.9);
            boolean theirs = to == Posture.LAP || from == Posture.CHEST && to != Posture.LAP;
            boolean mine = from == Posture.LAP || to == Posture.CHEST;
            double hers = theirs == mine ? k : theirs ? first : then;
            double his = theirs == mine ? k : theirs ? then : first;
            for (int i = 0; i < CHANNELS; i++) {
                boolean me = i >= ME || i >= EYE && i < BLUSH || i == MY_SHUT;
                out[i] = was[i] + (out[i] - was[i]) * (me ? his : hers);
            }
            // they rise a little off the bed as they turn over, and their eyes meet halfway
            // (whoever climbs onto the other's chest or into their lap goes up over them)
            double herRise = Math.sin(Math.PI * hers) * (theirs != mine && !(to == Posture.LAP || from == Posture.LAP) ? 0.40 : 0.07);
            double myRise = Math.sin(Math.PI * his) * (to == Posture.LAP || from == Posture.LAP ? 0.05 : 0.05 * Math.min(1.0, turned / 60.0));
            out[HEAD + 1] += herRise;
            out[HEAD + 2] -= theirs != mine && to != Posture.LAP && from != Posture.LAP ? 0.20 * Math.sin(Math.PI * hers) : 0.0;
            out[ME + 1] += myRise;
            out[ME + 2] -= Math.sin(Math.PI * his) * (to == Posture.LAP || from == Posture.LAP ? 0.50 : 0.0);
            out[EYE + 1] += myRise;
            // arms drawn in to their own sides while they turn, then round each other again
            double in = smooth(since / 6.0) * smooth((TURNS - since) / 6.0);
            out[WIDE] = wide;
            out[TALL] = tall;
            on(out, RIGHT_HAND, in, HEAD, -6.6, 11.0, -0.8);
            on(out, LEFT_HAND, in, HEAD, 6.6, 10.0, to == Posture.LAP || from == Posture.LAP ? 4.0 : -0.8);
            if (to == Posture.CHEST || from == Posture.CHEST) {
                on(out, MY_RIGHT, in, ME, -6.0, 12.0, 3.0); // (out of their way)
            } else {
                on(out, MY_RIGHT, in, ME, -6.6, 11.0, -0.8);
            }
            on(out, MY_LEFT, in, ME, 6.6, 11.0, -0.8);
        }
        out[WIDE] = wide;
        out[TALL] = tall;
        return out;
    }

    // ------------------------------------------------------------------------------------------------------ small tools

    private static void set(double[] o, int at, double x, double y, double z) {
        o[at] = x;
        o[at + 1] = y;
        o[at + 2] = z;
    }

    /** {@code o[at..at+2]} {@code k} of the way to a place. */
    private static void to(double[] o, int at, double k, double x, double y, double z) {
        o[at] += (x - o[at]) * k;
        o[at + 1] += (y - o[at + 1]) * k;
        o[at + 2] += (z - o[at + 2]) * k;
    }

    private static void to(double[] o, int at, double k, double x) {
        o[at] += (x - o[at]) * k;
    }

    /** {@code o[at..at+2]} {@code k} of the way to a place on a body ({@link #HEAD}, {@link #ME}). */
    private static void on(double[] o, int at, double k, int body, double x, double y, double z) {
        double[] p = new double[3];
        body(o, body, x, y, z, p);
        to(o, at, k, p[0], p[1], p[2]);
    }

    /** ... to a place on a head, which turns on its neck. */
    private static void face(double[] o, int at, double k, int body, double x, double y, double z) {
        double[] p = new double[3];
        head(o, body, x, y, z, p);
        to(o, at, k, p[0], p[1], p[2]);
    }

    /** A body from the middle of its head to its hips (r, u; how far down the bed they are follows from its length), rolled, the head turned on its neck. */
    private static void laid(double[] o, int body, double r, double u, double h, double hipR, double hipU, double roll, double nod, double turn, double cock) {
        double tall = body == ME ? MINE : o[TALL];
        double dr = hipR - r;
        double du = hipU - u;
        set(o, body, r, u, h);
        o[body + ROLL] = roll;
        settle(o, body, new double[] {hipR, hipU, h - Math.sqrt(Math.max(0.01, tall * tall - dr * dr - du * du))});
        o[body + NOD] = nod;
        o[body + TURN] = turn;
        o[body + COCK] = cock;
    }

    /** The head moved, the hips staying where {@code hips} has them: the body goes along between the two. */
    private static void settle(double[] o, int body, double[] hips) {
        double r = hips[0] - o[body];
        double u = hips[1] - o[body + 1];
        double h = hips[2] - o[body + 2];
        double l = Math.sqrt(r * r + u * u + h * h);
        o[body + TILT] = Math.toDegrees(Math.asin(Math.max(-1.0, Math.min(1.0, r / l))));
        o[body + PITCH] = Math.toDegrees(Math.atan2(-u, -h));
    }

    /** The player's lips brought {@code k} of the way to a place on the spouse's face. */
    private static void lips(double[] o, double k, double x, double y, double z) {
        double[] spot = new double[3];
        double[] mouth = new double[3];
        head(o, HEAD, x, y, z, spot);
        head(o, ME, 0.0, -1.6, -4.4, mouth);
        for (int i = 0; i < 3; i++) {
            o[ME + i] += (spot[i] - mouth[i]) * k;
        }
    }

    // ------------------------------------------------------------------------------------------------------ the ways of lying

    /** They lie as {@code p}, breathing, {@code d} going on. */
    static void lie(Posture p, Doing d, double time, double warm, int seed, double wide, double tall, double[] o) {
        Arrays.fill(o, 0, CHANNELS, 0.0);
        o[WIDE] = wide;
        o[TALL] = tall;
        double phase = time / BREATHS * Math.PI * 2.0;
        double breath = Math.sin(phase + 0.35 * Math.sin(phase));
        double mine = Math.sin(time / (BREATHS * 1.13) * Math.PI * 2.0 + 1.0);
        o[BREATH] = breath;
        o[BLUSH] = 0.45 * warm;
        double up = glance(time, seed, 320.0, 150.0);
        double size = tall / MINE;
        switch (p) {
            case BACK -> {
                // now and then they turn their head to look at the player, and stay a while
                laid(o, HEAD, 0.43, 0.32, 0.0, 0.43, 0.19, 6.0, 4.0, -34.0 - 26.0 * up, 0.0);
                laid(o, ME, -0.43, 0.32, 0.0, -0.43, 0.19, -6.0, 4.0, 46.0, 0.0);
                o[CURL] = 2.0;
                o[CURL_MORE] = 8.0;
                o[MY_CURL] = 3.0;
                o[LEAN] = 64.0;
            }
            case SPOON -> {
                // the player propped up behind them, looking down at the face that is turned to them
                laid(o, HEAD, 0.27, 0.32, -0.04, 0.24, 0.20, -46.0, 4.0 - 8.0 * up, -48.0 - 10.0 * up, 0.0);
                laid(o, ME, -0.31, 0.66, 0.10, -0.19, 0.24, -104.0, 6.0, 26.0, -4.0);
                o[CURL] = 24.0;
                o[CURL_MORE] = 8.0;
                o[MY_CURL] = 24.0;
                o[LEAN] = 72.0;
            }
            case FACE -> {
                laid(o, HEAD, 0.31, 0.32, 0.02, 0.27, 0.22, 88.0, 4.0, 3.0 * Math.sin(time / 53.0), 3.0 * Math.sin(time / 71.0 + seed));
                laid(o, ME, -0.31, 0.32, 0.02, -0.27, 0.22, -88.0, 4.0, 0.0, 0.0);
                o[CURL] = 20.0;
                o[CURL_MORE] = 10.0;
                o[MY_CURL] = 20.0;
                o[LEAN] = 80.0;
            }
            case CHEST -> {
                laid(o, ME, -0.32, 0.46, 0.20, -0.28, 0.16, -6.0, 18.0, 8.0, 0.0);
                double[] at = new double[3];
                body(o, ME, -0.6, 7.8, -8.4 * size, at);
                laid(o, HEAD, at[0], at[1] + 0.008 * mine, at[2], 0.42, 0.22, 52.0, -16.0 - 10.0 * up, 26.0 + 6.0 * up, 0.0);
                o[CURL] = 14.0;
                o[CURL_MORE] = 14.0;
                o[MY_CURL] = 3.0;
                o[LEAN] = 40.0;
            }
            case LAP -> {
                laid(o, HEAD, 0.42, 1.03 * size, 0.0, 0.42, 0.125 * size, 0.0, 34.0, 4.0 + 6.0 * Math.sin(time / 83.0), 4.0 * Math.sin(time / 67.0));
                laid(o, ME, 0.34, 0.48, -0.60, -0.25, 0.16, 10.0, 8.0, -14.0, 0.0);
                o[CURL] = o[HEAD + PITCH] + 2.0;
                o[MY_CURL] = 6.0;
            }
        }
        o[HEAD + 1] += 0.004 * breath;
        o[ME + 1] += 0.004 * mine;
        o[HEAD + NOD] += 0.8 * breath;
        double[] hers = new double[3];
        double[] his = new double[3];
        body(o, HEAD, 0.0, 12.0, 0.0, hers);
        body(o, ME, 0.0, 12.0, 0.0, his);
        move(d, p, time, o);
        settle(o, HEAD, hers);
        settle(o, ME, his);
        rest(p, o);
        double[] idle = o.clone();
        reach(d, p, o);
        // out of their own eyes only a hand that does something is seen
        for (int side = 0; side < 2; side++) {
            int hand = side == 0 ? MY_RIGHT : MY_LEFT;
            boolean busy = Math.abs(o[hand] - idle[hand]) + Math.abs(o[hand + 1] - idle[hand + 1]) + Math.abs(o[hand + 2] - idle[hand + 2]) > 1.0E-4;
            o[SHOWN + side] = busy ? d.on(12.0, 14.0) : 0.0;
            System.arraycopy(o, hand, o, SEEN + 3 * side, 3);
        }
        if (d.act == Act.HAIR) {
            strokes(d, p, o);
        }
        look(d, p, o);
    }

    /** The hand on their hair as the player's own eyes have it: down the side of the head beside the face, never over it. */
    private static void strokes(Doing d, Posture p, double[] o) {
        double[] lane = STROKES[p.ordinal()];
        double off = 1.0 + 1.5 * lifted(d.age) / Math.hypot(lane[0], lane[1]);
        int side = lane[0] < 0.0 ? 1 : 0;
        face(o, SEEN + 3 * side, 1.0, HEAD, lane[0] * off, lane[2] + (lane[3] - lane[2]) * stroke(d.age), lane[1] * off);
        o[SHOWN + side] = d.on(12.0, 14.0);
        o[SHOWN + 1 - side] = 0.0;
    }

    /** Where the hands lie while nothing is done. */
    private static void rest(Posture p, double[] o) {
        switch (p) {
            case BACK -> {
                // hand in hand between them, the other on their own belly
                set(o, LEFT_HAND, 0.03, 0.30, -0.74);
                set(o, LEFT_POLE, -0.11, -0.23, -0.97);
                set(o, MY_RIGHT, -0.03, 0.30, -0.74);
                set(o, MY_RIGHT_POLE, 0.11, -0.13, -0.99);
                on(o, RIGHT_HAND, 1.0, HEAD, -0.7, 9.3, -4.5);
                set(o, RIGHT_POLE, 0.6, 0.76, -0.16);
                on(o, MY_LEFT, 1.0, ME, 0.2, 9.6, -3.7);
                set(o, MY_LEFT_POLE, -0.6, 0.76, -0.2);
            }
            case SPOON -> {
                // the player's arm round their waist, both their hands on it; the player's head propped on the other
                on(o, MY_LEFT, 1.0, HEAD, 2.6, 7.4, -3.9);
                set(o, MY_LEFT_POLE, -0.30, 0.10, -0.95);
                on(o, LEFT_HAND, 1.0, HEAD, 2.5, 7.9, -7.4);
                set(o, LEFT_POLE, 0.60, 0.30, -0.70);
                on(o, RIGHT_HAND, 1.0, HEAD, -1.8, 9.0, -4.4);
                set(o, RIGHT_POLE, 0.9, -0.1, -0.2);
                face(o, MY_RIGHT, 1.0, ME, -6.2, -2.4, 0.6);
                set(o, MY_RIGHT_POLE, -0.82, 0.54, -0.19);
            }
            case FACE -> {
                // a hand on each other's arm, the lower two together on the sheet
                on(o, MY_LEFT, 1.0, HEAD, -6.7, 6.0, -2.3);
                set(o, MY_LEFT_POLE, -0.61, -0.04, 0.79);
                on(o, RIGHT_HAND, 1.0, ME, 2.7, 8.5, -3.7);
                set(o, RIGHT_POLE, 0.44, 0.18, 0.88);
                set(o, LEFT_HAND, 0.06, 0.20, -0.74);
                set(o, LEFT_POLE, -0.82, 0.51, 0.28);
                set(o, MY_RIGHT, -0.05, 0.12, -0.58);
                set(o, MY_RIGHT_POLE, 0.47, 0.24, 0.85);
            }
            case CHEST -> {
                // the player's arm round their back, their hand on the player's heart, the player's on it
                on(o, MY_RIGHT, 1.0, HEAD, -4.0, 4.0, 4.1);
                set(o, MY_RIGHT_POLE, 0.23, 0.86, 0.45);
                on(o, RIGHT_HAND, 1.0, ME, 2.4, 16.2, -4.3);
                set(o, RIGHT_POLE, 0.30, 0.86, 0.36);
                on(o, MY_LEFT, 1.0, ME, 3.6, 11.3, -3.8);
                set(o, MY_LEFT_POLE, -0.69, 0.72, 0.09);
                on(o, LEFT_HAND, 1.0, HEAD, 2.0, 10.2, -4.4);
                set(o, LEFT_POLE, -0.70, 0.10, -0.70);
            }
            case LAP -> {
                // a hand on the player's hair, the other on their shoulder
                face(o, RIGHT_HAND, 1.0, ME, -5.8, -6.4, 2.4);
                set(o, RIGHT_POLE, 0.98, 0.15, 0.10);
                on(o, LEFT_HAND, 1.0, ME, 5.1, 2.4, -3.6);
                set(o, LEFT_POLE, 0.37, 0.89, 0.26);
                on(o, MY_RIGHT, 1.0, ME, -1.0, 7.5, -4.7);
                set(o, MY_RIGHT_POLE, 0.02, 0.60, -0.80);
                on(o, MY_LEFT, 1.0, ME, 1.8, 9.0, -3.9);
                set(o, MY_LEFT_POLE, -0.56, 0.26, 0.79);
            }
        }
    }

    /** 0, and for {@code lasts} of every {@code every} ticks 1: a look their way, eased in and out, at the spouse's own times. */
    static double glance(double time, int seed, double every, double lasts) {
        double t = time + Math.floorMod(seed, 997);
        double u = t - Math.floor(t / every) * every;
        return smooth(u / 16.0) * smooth((lasts - u) / 16.0);
    }

    // ------------------------------------------------------------------------------------------------------ the acts: the two bodies

    /** How far down their hair the hand is (0 the crown, 1 the ends) {@code t} ticks into stroking it, and how far off it on its way back. */
    public static double stroke(double t) {
        double u = t / STROKE - Math.floor(t / STROKE);
        return u < DOWN ? smooth(u / DOWN) : 1.0 - smooth((u - DOWN) / (1.0 - DOWN));
    }

    static double lifted(double t) {
        double u = t / STROKE - Math.floor(t / STROKE);
        return u < DOWN ? 0.0 : Math.sin(Math.PI * (u - DOWN) / (1.0 - DOWN));
    }

    /** How deep a kiss is after {@code age} ticks. */
    static double deep(double age) {
        return smooth((age - DEEPER) / 40.0);
    }

    private static void move(Doing d, Posture p, double time, double[] o) {
        double t = d.age;
        switch (d.act) {
            case HAIR -> {
                double k = d.on(12.0, 16.0);
                double u = t / STROKE - Math.floor(t / STROKE);
                double lean = k * (u < DOWN ? Math.sin(Math.PI * u / DOWN) : 0.0);
                // their head leans into the hand, their eyes shut under it
                o[COCK] += (p == Posture.SPOON || p == Posture.BACK ? -7.0 : 7.0) * lean;
                o[NOD] -= 4.0 * lean;
                o[SHUT] = k > 0.5 && u > 0.10 && u < 0.80 ? 1.0 : o[SHUT];
                o[BLUSH] = Math.max(o[BLUSH], 0.35 * k);
                if (p == Posture.FACE) {
                    o[HEAD] -= 0.05 * k;
                    o[ME] += 0.05 * k;
                } else if (p == Posture.SPOON) {
                    // the player leans back to see them
                    o[ME] -= 0.08 * k;
                    o[ME + 1] += 0.10 * k;
                    o[ME + 2] += 0.08 * k;
                } else if (p == Posture.LAP) {
                    // they bend down to it
                    o[HEAD + 1] += 0.01 * k;
                    o[HEAD + 2] -= 0.10 * k;
                    o[NOD] += 8.0 * k;
                }
            }
            case SQUEEZE -> {
                double k = d.on(12.0, 18.0);
                double sway = Math.sin(t / 19.0) * k;
                // drawn together, rocked a little
                double mid = p == Posture.CHEST || p == Posture.LAP ? 0.0 : p == Posture.SPOON ? 0.008 : 0.03;
                o[HEAD] -= mid * k - 0.010 * sway;
                o[ME] += mid * k + 0.010 * sway;
                if (p == Posture.SPOON) {
                    o[ME + 1] -= 0.05 * k;
                    o[ME + 2] -= 0.03 * k;
                }
                o[HEAD + NOD] -= 5.0 * k;
                o[COCK] += 4.0 * sway;
                o[ME + COCK] -= 4.0 * sway;
                o[SHUT] = k > 0.4 ? 1.0 : o[SHUT];
                o[MY_SHUT] = k > 0.6 ? 1.0 : 0.0;
                o[BLUSH] = Math.max(o[BLUSH], 0.5 * k);
            }
            case HANDS -> {
                double k = d.on(14.0, 18.0);
                o[TURN] += (p == Posture.BACK ? 14.0 : 0.0) * k;
                o[BLUSH] = Math.max(o[BLUSH], 0.4 * k);
            }
            case KISS -> {
                double k = d.on(18.0, 18.0);
                double more = deep(t) * d.on(18.0, 18.0);
                double slow = Math.sin((t - DEEPER) / 26.0) * more;
                switch (p) {
                    case SPOON -> {
                        // on the cheek that is turned to the player
                        o[ME + NOD] += 6.0 * k;
                        o[ME + TURN] += 4.0 * slow;
                        lips(o, k, 3.0, -2.2, -4.2);
                    }
                    case FACE -> {
                        o[HEAD] += (0.225 - o[HEAD]) * k;
                        o[COCK] += (9.0 + 5.0 * slow) * k;
                        o[ME + COCK] += (9.0 - 5.0 * slow) * k;
                        lips(o, k, 0.0, -1.6, -4.4);
                    }
                    case CHEST -> {
                        // the crown of their head
                        o[ME + NOD] += 16.0 * k;
                        o[HEAD + 1] += 0.04 * k;
                        lips(o, k, -1.0, -11.8, -3.8);
                    }
                    case LAP -> {
                        // they bend down to the player's brow
                        double[] brow = new double[3];
                        head(o, ME, 0.0, -5.4, -4.4, brow);
                        o[NOD] += 26.0 * k;
                        to(o, HEAD, k, brow[0], brow[1] + 0.44 * o[TALL] / MINE + 0.01, brow[2] + 0.14);
                        o[HEAD + 1] += 0.60 * k * (1.0 - k);
                        o[ME + 2] -= 0.09 * k;
                        o[TURN] -= o[TURN] * k;
                    }
                    default -> {
                        // over on their side to them
                        o[ME + ROLL] -= 44.0 * k;
                        o[ROLL] += 22.0 * k;
                        o[TURN] -= (68.0 + o[TURN]) * k * 0.6;
                        o[ME + TURN] -= 12.0 * k;
                        lips(o, k, 0.0, -1.6, -5.2);
                    }
                }
                o[SHUT] = k > 0.35 ? 1.0 : o[SHUT];
                o[MY_SHUT] = k > 0.5 ? 1.0 : 0.0;
                o[BLUSH] = Math.max(o[BLUSH], 0.7 * smooth(t / 26.0) + 0.3 * more);
            }
            case TICKLE -> {
                double k = d.on(6.0, 14.0);
                double shake = Math.sin(t * 1.7) * k;
                o[ROLL] += 5.0 * shake;
                o[HEAD] += 0.012 * shake + 0.015 * k;
                o[HEAD + 1] += 0.012 * Math.abs(shake);
                o[NOD] -= 9.0 * k + 4.0 * shake;
                o[COCK] += 6.0 * Math.sin(t * 0.9) * k;
                o[CURL] += 14.0 * k;
                o[SHUT] = k > 0.5 ? 1.0 : o[SHUT];
                o[BLUSH] = Math.max(o[BLUSH], 0.5 * k);
            }
            case NOSE -> {
                double k = d.on(16.0, 16.0);
                double rub = Math.sin(t / 4.4) * k;
                if (p == Posture.FACE) {
                    o[HEAD] += (0.232 - o[HEAD]) * k;
                    o[COCK] += 6.0 * rub;
                    o[ME + COCK] += 6.0 * rub;
                    double[] tip = new double[3];
                    double[] nose = new double[3];
                    head(o, HEAD, 0.0, -3.2, -4.5, tip);
                    head(o, ME, 0.0, -3.2, -4.5, nose);
                    for (int i = 0; i < 3; i++) {
                        o[ME + i] += (tip[i] - nose[i]) * k;
                    }
                } else {
                    o[COCK] += 6.0 * rub;
                }
                o[SHUT] = k > 0.6 ? 1.0 : o[SHUT];
                o[BLUSH] = Math.max(o[BLUSH], 0.6 * k);
            }
            case WHISPER -> {
                double k = d.on(16.0, 18.0);
                if (p == Posture.SPOON) {
                    lips(o, 0.55 * k, 5.0, -3.0, -2.0);
                } else if (p == Posture.FACE) {
                    // up over their cheek to their ear
                    o[ME + 1] += 0.16 * k;
                    o[HEAD] += 0.05 * k;
                    lips(o, 0.35 * k, -5.0, -3.0, -2.0);
                }
                o[COCK] += 4.0 * k;
                o[BLUSH] = Math.max(o[BLUSH], 0.8 * smooth((t - 20.0) / 20.0) * k);
                o[SHUT] = t > 36.0 && t < 58.0 ? 1.0 : o[SHUT];
            }
            case HUM -> {
                double k = d.on(20.0, 24.0);
                double rock = Math.sin(t / 21.0) * k;
                o[HEAD] += 0.012 * rock;
                o[ME] += 0.012 * rock;
                o[COCK] += 5.0 * rock;
                o[SHUT] = k > 0.3 && Math.sin(t / 33.0) > -0.5 ? 1.0 : o[SHUT];
            }
            case NUZZLE -> {
                double k = d.on(16.0, 20.0);
                double rub = Math.sin(t / 7.0) * k;
                o[NOD] += (p == Posture.SPOON ? -8.0 : 8.0) * k;
                o[COCK] += 7.0 * rub;
                o[HEAD] -= (p == Posture.CHEST || p == Posture.LAP ? 0.0 : 0.04) * k;
                o[SHUT] = k > 0.4 ? 1.0 : o[SHUT];
                o[BLUSH] = Math.max(o[BLUSH], 0.5 * k);
            }
            default -> {
            }
        }
    }

    // ------------------------------------------------------------------------------------------------------ the acts: the hands

    private static void reach(Doing d, Posture p, double[] o) {
        double t = d.age;
        switch (d.act) {
            case HAIR -> {
                double k = d.on(12.0, 16.0);
                // down the lock of hair beside their face that is nearest
                switch (p) {
                    case SPOON -> hair(o, k, t, MY_LEFT, 5.4, -5.2, -5.6, 1.2, 0.10, -0.20, -0.97);
                    case FACE -> hair(o, k, t, MY_LEFT, -5.4, -4.8, -7.0, 0.4, -0.95, 0.12, 0.30);
                    case CHEST -> hair(o, k, t, MY_LEFT, 4.4, -5.8, -7.4, -0.8, -0.8, 0.7, -0.2);
                    case LAP -> {
                        hair(o, k, t, MY_LEFT, 6.0, -1.8, -5.4, 1.0, -0.21, -0.97, -0.14);
                        hold(o, LEFT_HAND, k, HEAD, 6.4, 10.0, -2.4, 0.2, 0.2, 0.9);
                    }
                    default -> hair(o, k, t, MY_RIGHT, 5.6, -4.4, -6.6, 0.4, 0.51, -0.84, -0.19);
                }
            }
            case SQUEEZE -> {
                double k = d.on(12.0, 18.0);
                switch (p) {
                    case SPOON -> {
                        hold(o, MY_LEFT, k, HEAD, -0.6, 7.95, -3.98, -0.10, 0.45, -1.12);
                        hold(o, LEFT_HAND, k, HEAD, 3.4, 7.7, -6.4, -0.90, 0.66, -0.31);
                    }
                    case FACE -> {
                        hold(o, MY_LEFT, k, HEAD, -4.3, 6.2, 2.8, 0.79, 0.0, 0.61);
                        hold(o, RIGHT_HAND, k, ME, 4.3, 5.4, 2.4, 0.17, -0.08, -0.98);
                    }
                    case CHEST -> hold(o, MY_RIGHT, k, HEAD, -3.4, 4.8, 4.4, 0.80, 0.59, 0.10);
                    default -> {
                    }
                }
            }
            case HANDS -> {
                double k = d.on(14.0, 18.0);
                double turn = Math.sin(t / 24.0);
                switch (p) {
                    case BACK -> {
                        to(o, LEFT_HAND, k, 0.05 + 0.03 * turn, 0.66 + 0.012 * turn, -0.50);
                        to(o, MY_RIGHT, k, -0.05 + 0.03 * turn, 0.66 + 0.012 * turn, -0.50);
                    }
                    case SPOON -> {
                        laced(o, k, HEAD, 1.1, 5.6, -8.6 - 0.8 * turn, LEFT_HAND, MY_LEFT);
                        to(o, LEFT_POLE, k, 0.79, 0.23, 0.57);
                        to(o, MY_LEFT_POLE, k, -0.25, 0.80, -0.35);
                    }
                    case FACE -> {
                        to(o, RIGHT_HAND, k, 0.07, 0.35 + 0.02 * turn, -0.40);
                        to(o, MY_LEFT, k, -0.05, 0.35 + 0.02 * turn, -0.39);
                        to(o, RIGHT_POLE, k, -0.81, -0.37, -0.45);
                        to(o, MY_LEFT_POLE, k, 0.64, 0.13, -0.76);
                    }
                    case CHEST -> laced(o, k, ME, 2.8, 14.8, -6.4 - 0.8 * turn, RIGHT_HAND, MY_LEFT);
                    case LAP -> {
                        hold(o, LEFT_HAND, k, ME, 5.4, 1.8, -5.8 - 0.8 * turn, 0.29, 0.79, -0.54);
                        hold(o, MY_LEFT, k, ME, 4.6, 4.2, -7.4 - 0.8 * turn, -0.53, 0.74, -0.41);
                    }
                }
            }
            case KISS -> {
                double k = d.on(16.0, 18.0);
                double more = deep(t) * k;
                switch (p) {
                    case FACE -> {
                        // a hand to their cheek, and on into their hair
                        face(o, MY_LEFT, k, HEAD, -6.0, -2.4 - 2.0 * more, -1.6 + 3.0 * more);
                        to(o, MY_LEFT_POLE, k, -0.48, -0.07, -0.88);
                        hold(o, RIGHT_HAND, more, ME, 4.4, 4.4, 2.6, -0.45, 0.06, 0.89);
                    }
                    case LAP -> {
                        // propped on a hand beside the player
                        to(o, RIGHT_HAND, k, 0.84, 0.14, -0.50);
                        to(o, RIGHT_POLE, k, 0.9, 0.2, 0.4);
                        to(o, LEFT_POLE, k, -0.08, -0.84, 0.54);
                    }
                    case CHEST -> hold(o, MY_RIGHT, k, HEAD, -4.2, 3.3, 5.6, 0.61, 0.78, 0.16);
                    default -> {
                    }
                }
            }
            case NOSE -> {
                if (p == Posture.FACE) {
                    double k = d.on(16.0, 16.0);
                    face(o, MY_LEFT, k, HEAD, -6.0, -2.4, -1.4);
                    to(o, MY_LEFT_POLE, k, 0.33, -0.10, -0.94);
                }
            }
            case TICKLE -> {
                double k = d.on(6.0, 14.0);
                double w = 0.4 * Math.sin(t * 2.3);
                double v = 0.7 * Math.sin(t * 1.3);
                switch (p) {
                    case SPOON -> hold(o, MY_LEFT, k, HEAD, 3.6 + w, 9.4 + v, -2.8, -0.82, 0.54, -0.19);
                    case CHEST -> hold(o, MY_RIGHT, k, HEAD, -3.4 + w, 4.4 + v, 4.2, 0.55, 0.65, 0.52);
                    case FACE -> hold(o, MY_LEFT, k, HEAD, -5.8 + w, 8.7 + v, -1.3, 0.59, 0.30, 0.75);
                    case LAP -> hold(o, MY_RIGHT, k, HEAD, -6.8 + w, 10.6 + v, -6.4, 0.0, -1.0, 0.0);
                    default -> hold(o, MY_RIGHT, k, HEAD, 5.6 + w, 7.0 + v, -3.4, 0.06, 0.54, -0.84);
                }
            }
            default -> {
            }
        }
    }

    /** A hand {@code k} of the way to a place on a body, its elbow's way with it. */
    private static void hold(double[] o, int hand, double k, int body, double x, double y, double z, double px, double py, double pz) {
        on(o, hand, k, body, x, y, z);
        to(o, hand + 3, k, px, py, pz);
    }

    /** Fingers laced at a place over a body: theirs a hand's breadth beyond it, the player's before it. */
    private static void laced(double[] o, double k, int body, double x, double y, double z, int theirs, int mine) {
        double[] at = new double[3];
        body(o, body, x, y, z, at);
        to(o, theirs, k, at[0] + 0.05, at[1], at[2]);
        to(o, mine, k, at[0] - 0.05, at[1], at[2]);
    }

    /**
     * One of the player's hands on their hair {@code t} ticks into stroking it: down their head from {@code from} to {@code until} (y) at
     * ({@code x}, {@code z}), lifted off it on its way back.
     */
    private static void hair(double[] o, double k, double t, int hand, double x, double z, double from, double until, double px, double py, double pz) {
        double off = 1.0 + 1.5 * lifted(t) / Math.hypot(x, z);
        face(o, hand, k, HEAD, x * off, from + (until - from) * stroke(t), z * off);
        to(o, hand + 3, k, px, py, pz);
    }

    // ------------------------------------------------------------------------------------------------------ the player's eyes

    private static void look(Doing d, Posture p, double[] o) {
        double t = d.age;
        double back = 0.0;
        switch (d.act) {
            case KISS -> {
                double k = d.on(18.0, 18.0);
                back = 2.6 * k;
                o[LIDS] = 0.44 * smooth((k - 0.4) / 0.6);
                o[LED] = k;
            }
            case NOSE -> {
                double k = d.on(16.0, 16.0);
                back = 2.0 * k;
                o[LIDS] = 0.16 * k;
                o[LED] = k;
            }
            case SQUEEZE -> o[LIDS] = 0.24 * d.on(12.0, 18.0);
            case HUM -> o[LIDS] = 0.16 * d.on(20.0, 24.0);
            default -> {
            }
        }
        if (d.act != Act.NONE) {
            o[LED] = Math.max(o[LED], 0.75 * smooth(t / 10.0) * smooth((26.0 - t) / 10.0));
        }
        // out of the player's own head for a kiss; else held back a little, so that the whole of the spouse's face is in view
        double[] at = new double[3];
        head(o, ME, 0.0, -3.8, -3.4 + back, at);
        set(o, EYE, at[0], at[1], at[2]);
        double[] off = switch (p) {
            case BACK -> new double[] {-0.76, 0.24, -0.20};
            case SPOON -> new double[] {-0.46, 0.54, -0.28};
            case FACE -> new double[] {-0.82, 0.12, -0.18};
            case CHEST -> new double[] {-0.68, 0.30, -0.20};
            case LAP -> new double[] {-0.10, -0.34, -0.74};
        };
        if (p == Posture.LAP && d.act == Act.KISS) {
            // from right under the face that bends down
            double k = d.on(18.0, 18.0);
            off[0] += (-0.04 - off[0]) * k;
            off[1] += (-0.56 - off[1]) * k;
            off[2] += (-0.34 - off[2]) * k;
        }
        if (p == Posture.SPOON && d.act == Act.HAIR) {
            // a little higher up, the arm reaching past from below
            double k = d.on(14.0, 16.0);
            off[0] -= 0.06 * k;
            off[1] += 0.02 * k;
            off[2] += 0.20 * k;
        }
        double close = switch (d.act) {
            case KISS, NOSE -> d.on(18.0, 18.0) * (p == Posture.CHEST ? 0.5 : p == Posture.LAP ? 0.0 : 0.8);
            case SQUEEZE -> 0.3 * d.on(12.0, 18.0);
            default -> 0.0;
        };
        to(o, EYE, 1.0 - close, o[HEAD] + off[0], o[HEAD + 1] + off[1], o[HEAD + 2] + off[2]);
        face(o, AIM, 1.0, HEAD, 0.0, -2.4, -4.0);
        double low = switch (p) {
            case SPOON -> 0.30;
            case BACK -> d.act == Act.HANDS ? 0.55 : 0.10;
            case CHEST -> 0.15;
            case LAP -> 0.0;
            default -> 0.12;
        };
        double[] heart = new double[3];
        body(o, HEAD, 0.0, 6.0, -4.0, heart);
        to(o, AIM, d.act == Act.KISS || d.act == Act.NOSE ? 0.0 : low, heart[0], heart[1], heart[2]);
    }

    /** The player's own view while it is on the spouse: its right, its up and ahead (three numbers each), tipped as {@link #LEAN} has it. */
    static double[] sight(double[] c) {
        double[] ahead = {c[AIM] - c[EYE], c[AIM + 1] - c[EYE + 1], c[AIM + 2] - c[EYE + 2]};
        CosyLimb.unit(ahead);
        double[] right = CosyLimb.cross(ahead, new double[] {0.0, 1.0, 0.0});
        if (CosyLimb.unit(right) < 1.0E-6) {
            right = new double[] {-1.0, 0.0, 0.0};
        }
        double[] up = CosyLimb.cross(right, ahead);
        double tip = Math.toRadians(c[LEAN] * CosyView.tip(Math.toDegrees(Math.atan2(-ahead[0], ahead[2])), 0.0));
        double cos = Math.cos(tip);
        double sin = Math.sin(tip);
        double[] out = new double[9];
        for (int i = 0; i < 3; i++) {
            out[i] = right[i] * cos - up[i] * sin;
            out[3 + i] = up[i] * cos + right[i] * sin;
            out[6 + i] = ahead[i];
        }
        return out;
    }

    // ------------------------------------------------------------------------------------------------------ places on the bodies

    /** A place on a body ({@link #HEAD} the spouse's, {@link #ME} the player's), in the bed's frame. */
    public static void body(double[] c, int body, double x, double y, double z, double[] out) {
        double wide = body == ME ? MINE : c[WIDE];
        double tall = body == ME ? MINE : c[TALL];
        double px = -x / 16.0 * wide;
        double py = -(y + 4.0) / 16.0 * tall;
        double pz = z / 16.0 * wide;
        double a = Math.toRadians(c[body + ROLL]);
        double qx = px * Math.cos(a) + pz * Math.sin(a);
        double qz = -px * Math.sin(a) + pz * Math.cos(a);
        a = Math.toRadians(c[body + TILT]);
        px = qx * Math.cos(a) - py * Math.sin(a);
        py = qx * Math.sin(a) + py * Math.cos(a);
        a = Math.toRadians(-c[body + PITCH]);
        double sy = py * Math.cos(a) - qz * Math.sin(a);
        double sz = py * Math.sin(a) + qz * Math.cos(a);
        out[0] = c[body] + px;
        out[1] = c[body + 1] - sz;
        out[2] = c[body + 2] + sy;
    }

    /** A place on a head, turned on its neck as the model turns it. */
    public static void head(double[] c, int body, double x, double y, double z, double[] out) {
        double a = Math.toRadians(c[body + NOD]);
        double y1 = y * Math.cos(a) - z * Math.sin(a);
        double z1 = y * Math.sin(a) + z * Math.cos(a);
        a = Math.toRadians(c[body + TURN]);
        double x1 = x * Math.cos(a) + z1 * Math.sin(a);
        z1 = -x * Math.sin(a) + z1 * Math.cos(a);
        a = Math.toRadians(c[body + COCK]);
        body(c, body, x1 * Math.cos(a) - y1 * Math.sin(a), x1 * Math.sin(a) + y1 * Math.cos(a), z1, out);
    }

    public static double smooth(double t) {
        double u = Math.max(0.0, Math.min(1.0, t));
        return u * u * (3.0 - 2.0 * u);
    }
}
