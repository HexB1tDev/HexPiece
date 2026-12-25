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
    /**
     * The player's eyes (r, u, h): in their own head, where it lies, so that they see what anybody beside the bed sees them look at; where
     * they look (r, u, h), and the lids (0 open, 1 shut).
     */
    public static final int EYE = 23;
    /** 1 in a scene that is stood up (cosy/CosyStand: up is h there), 0 in bed (up is u). */
    public static final int STANDS = 26;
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
    /** Sat up (cosy/StareScene) or lying close ({@link #VEIL}): how far the player's own hands are in their own view (0: out of it, 1: where they are), the right one's, then the left one's. */
    public static final int SHOWN = 60;
    /** ... and where in it. */
    public static final int SEEN = 62;
    /** The way the top of the player's own head points (r, u, h), which is up in their own view: a head on a pillow sees the room lie on its side. */
    public static final int CROWN = 68;
    /**
     * How far the player's own arms are out of their own view (0: seen where everybody sees them, 1: only a hand, while it does something:
     * {@link #SHOWN}): lying right against somebody, one's own arm round them would be all there is to see.
     */
    public static final int VEIL = 71;
    public static final int CHANNELS = 72;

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
    /** Where the player's eyes are in their head (the model's pixels: down from the neck, and from its middle to its back). */
    static final double EYES = -4.2;
    static final double EYES_IN = 0.0;
    /** A kiss held this long grows deeper (ticks). */
    public static final double DEEPER = 46.0;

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
            if (theirs == mine && to != Posture.LAP && from != Posture.LAP) {
                // lying close, they make room for each other to turn over
                double room = 0.13 * Math.sin(Math.PI * k);
                out[HEAD] += room;
                out[ME] -= room;
                out[EYE] -= room;
            }
            // arms drawn in to their own sides while they turn, then round each other again
            double in = smooth(since / 8.0) * smooth((TURNS - since) / 8.0);
            out[WIDE] = wide;
            out[TALL] = tall;
            on(out, RIGHT_HAND, in, HEAD, -6.6, 11.0, -0.8);
            on(out, LEFT_HAND, in, HEAD, 6.6, 10.0, to == Posture.LAP || from == Posture.LAP ? 3.2 : -0.8);
            if (to == Posture.CHEST || from == Posture.CHEST) {
                on(out, MY_RIGHT, in, ME, -6.0, 12.0, 3.0); // (out of their way)
            } else {
                on(out, MY_RIGHT, in, ME, -6.6, 11.0, -0.8);
            }
            on(out, MY_LEFT, in, ME, 6.6, 11.0, -0.8);
            if (to == Posture.LAP || from == Posture.LAP) {
                // round the player's head on its way to their lap, not through it
                out[ME] -= 0.05 * in;
                double wider = from == Posture.SPOON || to == Posture.SPOON ? 0.14 * in : 0.0;
                out[LEFT_HAND] += 0.17 * in + wider;
                out[LEFT_HAND + 1] += 0.16 * in + wider;
            }
            // their elbows behind them meanwhile
            for (int side = -1; side <= 1; side += 2) {
                back(out, side < 0 ? RIGHT_HAND : LEFT_HAND, in, HEAD, side);
                back(out, side < 0 ? MY_RIGHT : MY_LEFT, in, ME, side);
            }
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

    /** An elbow {@code k} of the way to its body's back and own side ({@code side}: -1 the right, 1 the left). */
    private static void back(double[] o, int hand, double k, int body, int side) {
        double[] a = new double[3];
        double[] b = new double[3];
        body(o, body, 0.0, 0.0, 0.0, a);
        body(o, body, side * 5.0, 2.0, 9.0, b);
        double[] way = {b[0] - a[0], b[1] - a[1], b[2] - a[2]};
        CosyLimb.unit(way);
        to(o, hand + 3, k, way[0], way[1], way[2]);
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
                laid(o, HEAD, 0.20 + 0.25 * (size - 1.0), 0.42, -0.10, 0.09, 0.24, 68.0, 2.0, 6.0, 0.0);
                laid(o, ME, -0.38, 0.34, 0.05, -0.33, 0.17, -14.0, 6.0, 40.0, 0.0);
                o[CURL] = 46.0;
                o[CURL_MORE] = 22.0;
                o[MY_CURL] = 6.0;
            }
            case SPOON -> {
                // both on their sides, the spouse's back to the player, who lies close behind, their head on the player's arm
                laid(o, HEAD, 0.24 + 0.2 * (size - 1.0), 0.33, -0.08, 0.13, 0.23, -88.0, 10.0, 2.0 * Math.sin(time / 61.0), 2.0 * Math.sin(time / 73.0));
                laid(o, ME, -0.24, 0.35, 0.10, -0.12, 0.23, -92.0, -2.0, 0.0, 0.0);
                o[CURL] = 48.0;
                o[CURL_MORE] = 10.0;
                o[MY_CURL] = 46.0;
            }
            case FACE -> {
                laid(o, HEAD, 0.27, 0.32, 0.02, 0.13, 0.23, 88.0, 4.0, 3.0 * Math.sin(time / 53.0), 3.0 * Math.sin(time / 71.0 + seed));
                laid(o, ME, -0.27, 0.32, 0.02, -0.13, 0.23, -88.0, 4.0, 0.0, 0.0);
                o[CURL] = 34.0;
                o[CURL_MORE] = 26.0;
                o[MY_CURL] = 24.0;
            }
            case CHEST -> {
                laid(o, ME, -0.32, 0.44, 0.07, -0.28, 0.16, -6.0, 18.0, 8.0, 0.0);
                double[] at = new double[3];
                body(o, ME, -2.4, 8.6, -7.4 * size, at);
                laid(o, HEAD, at[0], at[1] + 0.008 * mine, at[2], 0.17, 0.24, 62.0, -14.0, 14.0, 0.0);
                o[CURL] = 44.0;
                o[CURL_MORE] = 24.0;
                o[MY_CURL] = 3.0;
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
        // now and then right into the player's eyes, for a while
        double[] eyes = new double[3];
        head(o, ME, 0.0, EYES, -3.0, eyes);
        double meets = switch (p) {
            case BACK -> 0.35 + 0.65 * up;
            case CHEST -> up;
            default -> 0.0;
        };
        CosyStand.gaze(o, HEAD, eyes[0], eyes[1], eyes[2], meets, p == Posture.CHEST ? 62.0 : 38.0);
        o[HEAD + NOD] += 0.8 * breath;
        double[] hers = new double[3];
        double[] his = new double[3];
        body(o, HEAD, 0.0, 12.0, 0.0, hers);
        body(o, ME, 0.0, 12.0, 0.0, his);
        move(d, p, time, o);
        settle(o, HEAD, hers);
        settle(o, ME, his);
        rest(p, o);
        reach(d, p, o);
        if (p == Posture.BACK || p == Posture.SPOON) {
            o[VEIL] = 1.0;
            o[SHOWN + 1] = switch (d.act) {
                case HAIR -> d.on(12.0, 16.0);
                case TICKLE -> d.on(6.0, 14.0);
                case HANDS -> d.on(14.0, 18.0);
                case SQUEEZE -> p == Posture.SPOON ? d.on(12.0, 18.0) : 0.0;
                default -> 0.0;
            };
        }
        if (p == Posture.CHEST && d.act == Act.HAIR) {
            // (the arm goes up right before the player's eyes)
            o[VEIL] = o[SHOWN + 1] = d.on(12.0, 16.0);
        }
        System.arraycopy(o, MY_RIGHT, o, SEEN, 3);
        System.arraycopy(o, MY_LEFT, o, SEEN + 3, 3);
        look(d, p, o);
    }

    /** Where the hands lie while nothing is done: on the two of them or between them, as far off as an arm reaches with an easy bend in its elbow. */
    private static void rest(Posture p, double[] o) {
        switch (p) {
            case BACK -> {
                // the player's arm under their head and round their back, their upper arm across the player's chest, the player's hand on it
                set(o, MY_RIGHT, 0.297, 0.310, -0.394);
                set(o, MY_RIGHT_POLE, 0.72, -0.65, 0.17);
                hold(o, RIGHT_HAND, 1.0, ME, 0.04, 5.01, -3.66, 0.44, -0.27, -0.71);
                hold(o, MY_LEFT, 1.0, ME, 2.17, 8.29, -4.84, -0.71, -0.49, -0.69);
                set(o, LEFT_HAND, -0.038, 0.304, -0.854);
                set(o, LEFT_POLE, -0.04, -0.40, -0.59);
            }
            case SPOON -> {
                // one of the player's arms stretched out under their head, the other low round their waist, their hand on it
                hold(o, MY_LEFT, 1.0, HEAD, 5.35, 6.78, -1.58, -0.27, -0.52, -0.78);
                hold(o, LEFT_HAND, 1.0, HEAD, 2.40, 6.80, -4.79, 0.87, -0.80, -0.40);
                set(o, RIGHT_HAND, 0.598, 0.268, -0.442);
                set(o, RIGHT_POLE, 1.09, 0.63, -0.76);
                set(o, MY_RIGHT, 0.337, 0.038, -0.183);
                set(o, MY_RIGHT_POLE, 0.11, -0.07, -0.86);
            }
            case FACE -> {
                // an arm round each other, the player's at their waist; the lower two down between them, the hands together
                hold(o, MY_LEFT, 1.0, HEAD, -5.74, 9.65, 1.41, -0.47, -0.25, -0.87);
                hold(o, RIGHT_HAND, 1.0, ME, 2.86, 5.32, -1.75, 0.76, -0.33, -1.05);
                set(o, LEFT_HAND, 0.027, 0.246, -0.944);
                set(o, LEFT_POLE, -1.14, -0.51, 0.17);
                set(o, MY_RIGHT, -0.026, 0.222, -0.940);
                set(o, MY_RIGHT_POLE, 0.87, -0.74, -0.03);
            }
            case CHEST -> {
                // the player's arm round their back, their hand on the player's heart, the player's on it
                hold(o, MY_RIGHT, 1.0, HEAD, -0.90, 1.51, 8.46, -0.23, -0.83, -0.51);
                hold(o, RIGHT_HAND, 1.0, ME, 1.50, 13.15, -10.23, 0.50, -0.29, -0.75);
                hold(o, MY_LEFT, 1.0, ME, 3.48, 10.62, -4.57, -0.57, -0.47, -0.32);
                hold(o, LEFT_HAND, 1.0, HEAD, 3.15, 9.16, -5.40, -0.79, -0.64, -0.11);
            }
            case LAP -> {
                // a hand on the player's hair, the other on their shoulder
                face(o, RIGHT_HAND, 1.00, ME, -1.50, -9.10, 2.00);
                set(o, RIGHT_POLE, 0.90, -0.29, -0.32);
                hold(o, LEFT_HAND, 1.0, ME, 5.80, 0.80, -2.10, 0.18, -0.97, 0.15);
                hold(o, MY_RIGHT, 1.0, ME, -2.40, 8.80, -4.90, 0.43, -0.22, -0.88);
                hold(o, MY_LEFT, 1.0, ME, 3.20, 8.40, -4.70, -0.94, -0.23, 0.27);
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
                o[COCK] += (p == Posture.BACK ? -7.0 : 7.0) * lean;
                o[NOD] -= 4.0 * lean;
                o[SHUT] = k > 0.5 && u > 0.10 && u < 0.80 ? 1.0 : o[SHUT];
                o[BLUSH] = Math.max(o[BLUSH], 0.35 * k);
                if (p == Posture.FACE) {
                    o[HEAD] -= 0.015 * k;
                    o[ME] += 0.015 * k;
                } else if (p == Posture.BACK) {
                    // the player turns further over to them
                    o[ME + 1] += 0.03 * k;
                    o[ME + ROLL] -= 40.0 * k;
                    o[ME + TURN] -= 34.0 * k;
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
                double mid = p == Posture.FACE ? 0.008 : 0.0;
                o[HEAD] -= mid * k - 0.010 * sway;
                o[ME] += mid * k + 0.010 * sway;
                o[HEAD + NOD] -= 5.0 * k;
                o[COCK] += 4.0 * sway;
                o[ME + COCK] -= 4.0 * sway;
                o[SHUT] = k > 0.4 ? 1.0 : o[SHUT];
                o[MY_SHUT] = k > 0.6 ? 1.0 : 0.0;
                o[BLUSH] = Math.max(o[BLUSH], 0.5 * k);
            }
            case HANDS -> {
                double k = d.on(14.0, 18.0);
                o[TURN] += (p == Posture.BACK ? 6.0 : 0.0) * k;
                o[BLUSH] = Math.max(o[BLUSH], 0.4 * k);
            }
            case KISS -> {
                double k = d.on(18.0, 18.0);
                double more = deep(t) * d.on(18.0, 18.0);
                // (held on, it grows as a kiss does: npc/Kiss.heat, their heads from side to side)
                double wild = com.hexhaki.piece.npc.Kiss.heat(t - 16.0) * d.on(18.0, 18.0);
                double tip = (1.0 - com.hexhaki.piece.npc.Kiss.tip(t - 16.0)) * 0.5 * wild;
                double slow = Math.sin((t - DEEPER) / 26.0) * more;
                switch (p) {
                    case SPOON -> {
                        // they turn over to the player, who comes up on an elbow to them
                        o[ROLL] += 70.0 * k;
                        o[TURN] -= 58.0 * k;
                        o[NOD] -= 0.0 * k;
                        o[HEAD] += 0.04 * k;
                        o[HEAD + 1] += 0.08 * k + 0.17 * k * (1.0 - k);
                        o[ME + 1] += 0.13 * k + 0.3 * k * (1.0 - k);
                        o[ME] -= 1.1 * k * (1.0 - k);
                        o[ME + TURN] += 8.0 * k + 4.0 * slow;
                        o[ME + COCK] -= 9.0 * tip; // (their own head lies on the player's arm, and stays there)
                        lips(o, smooth(k * 2.2 - 1.2), 1.0, -1.6, -6.7 - 20.0 * (1.0 - k)); // (their face first, then the player's lips)
                    }
                    case FACE -> {
                        o[HEAD] += (0.225 - o[HEAD]) * k;
                        o[COCK] += (9.0 + 5.0 * slow - 18.0 * tip) * k;
                        o[ME + COCK] += (9.0 - 5.0 * slow - 18.0 * tip) * k;
                        lips(o, k, 0.0, -1.6, -4.4);
                    }
                    case CHEST -> {
                        // the crown of their head
                        o[ME + NOD] += 16.0 * k;
                        o[HEAD + 1] += 0.04 * k;
                        lips(o, k, -1.0, -12.1, -3.9);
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
                        o[ROLL] += 10.0 * k;
                        o[TURN] -= o[TURN] * k;
                        o[ME + TURN] -= 14.0 * k;
                        lips(o, k, 0.0, -1.6, -5.2);
                    }
                }
                o[SHUT] = k > 0.35 ? 1.0 : o[SHUT];
                o[MY_SHUT] = k > 0.5 ? 1.0 : 0.0;
                o[BLUSH] = Math.max(o[BLUSH], 0.7 * smooth(t / 26.0) + 0.3 * more);
            }
            case TICKLE -> {
                double k = d.on(6.0, 14.0);
                // (they laugh and squirm; the head goes with the body and never shakes on its own)
                double shake = Math.sin(t * 1.25) * k;
                o[ROLL] += 3.4 * shake;
                o[HEAD] += 0.012 * shake + 0.015 * k;
                o[HEAD + 1] += 0.012 * Math.abs(shake);
                o[NOD] -= 9.0 * k + 1.6 * shake;
                o[COCK] += (p == Posture.CHEST ? 1.5 : 4.0) * Math.sin(t * 0.55) * k;
                o[CURL] += 14.0 * k;
                if (p == Posture.BACK) {
                    o[ME + ROLL] -= 30.0 * k;
                    o[ME + TURN] -= 26.0 * k;
                }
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
                    // up over their shoulder to their ear
                    o[ME + 1] += 0.11 * k;
                    o[ME] -= 0.12 * k;
                    lips(o, 0.20 * k, 5.0, -3.0, 0.0);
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
                o[NOD] += (p == Posture.SPOON ? -4.0 : p == Posture.BACK ? 4.0 : 8.0) * k;
                o[COCK] += (p == Posture.SPOON ? 5.0 : 7.0) * rub;
                o[HEAD] += (p == Posture.FACE ? -0.015 : p == Posture.BACK ? 0.024 : 0.0) * k;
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
                    case SPOON -> hair(o, k, t, MY_LEFT, 5.93, -1.73, -6.21, 1.17, -0.52, -0.13, -0.85);
                    case FACE -> hair(o, k, t, MY_LEFT, -6.20, 0.60, -6.60, 1.40, 0.97, 0.00, 0.24);
                    case CHEST -> {
                        // with the hand that is free, over the crown of their head and down the back of it
                        face(o, MY_LEFT, k, HEAD, 0.22, -6.20 - 1.4 * lifted(t), -9.92 + 5.6 * stroke(t));
                        to(o, MY_LEFT_POLE, k, -0.74, -0.61, -0.42);
                    }
                    case LAP -> {
                        hair(o, k, t, MY_LEFT, 6.0, -1.8, -5.4, 1.0, -0.21, -0.97, -0.14);
                        hold(o, LEFT_HAND, k, HEAD, 6.4, 10.0, -2.4, 0.2, -0.4, 0.9);
                        o[MY_LEFT] -= 1.1 * k * (1.0 - k); // (round the outside of the player's own shoulder)
                    }
                    default -> hair(o, k, t, MY_LEFT, -5.40, -2.40, -4.60, 1.40, -0.40, -0.40, -0.82); // (the arm that is free, turned over to them)
                }
            }
            case SQUEEZE -> {
                double k = d.on(12.0, 18.0);
                switch (p) {
                    case SPOON -> {
                        hold(o, MY_LEFT, k, HEAD, 4.64, 7.00, -1.74, -0.30, -0.68, -0.62);
                        hold(o, LEFT_HAND, k, HEAD, 3.77, 8.42, -5.81, 0.69, -0.59, -0.30);
                    }
                    case FACE -> {
                        hold(o, MY_LEFT, k, HEAD, -5.4, 8.6, 2.6, -0.45, -0.35, -0.82);
                        hold(o, RIGHT_HAND, k, ME, 2.7, 4.6, -0.8, 0.35, -0.56, -0.75);
                    }
                    case CHEST -> hold(o, MY_RIGHT, k, HEAD, -1.89, 2.92, 8.09, 0.81, -0.54, 0.51);
                    default -> {
                    }
                }
            }
            case HANDS -> {
                double k = d.on(14.0, 18.0);
                double turn = Math.sin(t / 24.0);
                switch (p) {
                    case BACK -> {
                        hold(o, MY_LEFT, k, ME, 2.40, 6.60, -7.20 - 0.4 * turn, -0.92, -0.23, -0.32);
                        hold(o, RIGHT_HAND, k, ME, -1.20, 6.00, -7.20 - 0.4 * turn, 0.47, -0.24, -0.85);
                    }
                    case SPOON -> {
                        hold(o, MY_LEFT, k, HEAD, 4.41, 6.97, -0.82 - 0.4 * turn, -0.46, -0.84, -0.47);
                        hold(o, LEFT_HAND, k, HEAD, 3.63, 7.31, -6.23 - 0.4 * turn, 0.67, -0.68, -0.27);
                    }
                    case FACE -> {
                        lay(o, MY_LEFT, k, 0.12, 0.39 + 0.012 * turn, -0.52, -0.37, -0.20, -0.91);
                        lay(o, RIGHT_HAND, k, -0.09, 0.56 + 0.012 * turn, -0.64, 0.52, -0.24, -0.82);
                    }
                    case CHEST -> {
                        hold(o, MY_LEFT, k, ME, 3.6, 11.4, -6.2 - 0.4 * turn, -0.92, -0.23, -0.32);
                        hold(o, RIGHT_HAND, k, ME, 0.4, 14.6, -9.4 - 0.4 * turn, 0.47, -0.24, -0.85);
                    }
                    case LAP -> {
                        hold(o, LEFT_HAND, k, ME, 5.0, 1.4, -4.8 - 0.4 * turn, -0.49, -0.86, 0.17);
                        hold(o, MY_LEFT, k, ME, 3.2, 5.6, -6.2 - 0.4 * turn, -0.98, -0.18, 0.11);
                    }
                }
            }
            case KISS -> {
                double k = d.on(16.0, 18.0);
                double more = deep(t) * k;
                switch (p) {
                    case FACE -> {
                        // drawn in by the waist
                        hold(o, MY_LEFT, k, HEAD, -5.4, 9.4, 1.4 + 0.4 * more, -0.45, -0.35, -0.82);
                        hold(o, RIGHT_HAND, more, ME, 4.4, 4.4, 1.4, 0.35, -0.50, -0.79);
                    }
                    case LAP -> {
                        // propped on a hand beside the player
                        lay(o, RIGHT_HAND, k, 0.74, 0.24, -0.46, 0.54, -0.05, 0.84);
                        hold(o, LEFT_HAND, k, ME, 4.1, 3.0, -4.0, -0.87, -0.30, 0.39);
                    }
                    case CHEST -> {
                        hold(o, MY_RIGHT, k, HEAD, -2.20, 2.57, 7.10, 0.69, -0.70, 0.60);
                        hold(o, RIGHT_HAND, k, ME, 0.17, 15.46, -9.00, 0.57, -0.30, -0.77);
                    }
                    case SPOON -> {
                        // the arm still under their head, the other round them, their hand up to the player's side
                        lay(o, RIGHT_HAND, k, 0.746, 0.381, -0.625, 0.87, -0.05, -0.64);
                        lay(o, MY_RIGHT, k, 0.210, -0.002, -0.161, 1.07, -0.09, -0.95);
                        hold(o, MY_LEFT, k * k * k, HEAD, 4.53, 2.72, -1.99, -0.07, 0.77, 1.06);
                        hold(o, LEFT_HAND, k, HEAD, 9.38, 7.37, -6.88, 0.85, 0.03, 0.04);
                        o[LEFT_HAND] += 0.35 * k * (1.0 - k); // (the two hands pass each other)
                    }
                    case BACK -> {
                        // each a hand on the other
                        hold(o, RIGHT_HAND, k, ME, 1.18, 3.61, -7.41, 0.04, -0.28, -0.95);
                        hold(o, MY_LEFT, k, HEAD, 1.43, 8.95, -4.41, -0.43, -0.19, -0.92);
                    }
                    default -> {
                    }
                }
            }
            case TICKLE -> {
                double k = d.on(p == Posture.LAP ? 15.0 : 6.0, 14.0);
                double w = 0.4 * Math.sin(t * 2.3);
                double v = 0.7 * Math.sin(t * 1.3);
                switch (p) {
                    case SPOON -> hold(o, MY_LEFT, k, HEAD, 5.00 + w, 6.83 + v, 0.77, -0.28, -0.66, -0.79);
                    case CHEST -> hold(o, MY_RIGHT, k, HEAD, -0.56 + 0.6 * w, 3.08 + 0.4 * v, 7.23, 0.33, -0.66, -0.00);
                    case FACE -> {
                        hold(o, MY_LEFT, k, HEAD, -5.6 + w, 8.6 + v, -1.9, -0.51, -0.54, -0.67);
                        hold(o, RIGHT_HAND, k, ME, 3.2, 3.0, -1.5, 0.22, -0.86, 0.47);
                    }
                    case LAP -> {
                        hold(o, MY_RIGHT, k, HEAD, -7.0 + w, 7.3 + v, -5.6, 0.60, -0.31, -0.80);
                        o[MY_RIGHT] += 1.1 * k * (1.0 - k); // (round the outside of the player's own shoulder)
                        o[MY_RIGHT + 2] -= 1.4 * k * (1.0 - k);
                    }
                    default -> hold(o, MY_LEFT, k, HEAD, -5.44 + w, 4.43 + v, -2.10, -0.42, -0.56, -0.22);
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

    /** ... to a place of the bed (r, u, h). */
    private static void lay(double[] o, int hand, double k, double r, double u, double h, double px, double py, double pz) {
        to(o, hand, k, r, u, h);
        to(o, hand + 3, k, px, py, pz);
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

    /** By way to lie: how much nearer to them the player's eyes are than in their own head, how much higher, how much further down the bed (blocks). */
    private static final double[][] NEARER = {{0.0, 0.0, 0.0}, {0.0, 0.0, 0.0}, {0.0, 0.0, 0.0}, {0.0, 0.0, 0.0}, {0.05, 0.0, 0.0}};

    private static void look(Doing d, Posture p, double[] o) {
        double t = d.age;
        double close = 0.0;
        switch (d.act) {
            case KISS -> {
                close = d.on(18.0, 18.0);
                o[LIDS] = 0.44 * smooth((close - 0.4) / 0.6);
                o[LED] = close;
            }
            case NOSE -> {
                close = d.on(16.0, 16.0);
                o[LIDS] = 0.16 * close;
                o[LED] = close;
            }
            case SQUEEZE -> o[LIDS] = 0.24 * d.on(12.0, 18.0);
            case HUM -> o[LIDS] = 0.16 * d.on(20.0, 24.0);
            default -> {
            }
        }
        if (d.act != Act.NONE) {
            o[LED] = Math.max(o[LED], 0.75 * smooth(t / 10.0) * smooth((26.0 - t) / 10.0));
        }
        // out of the player's own head, a little back in it, so that a face right before it is seen whole
        double[] at = new double[3];
        double[] top = new double[3];
        double in = (p == Posture.CHEST ? -2.0 : EYES_IN) + 1.5 * close;
        double eyes = EYES + (p == Posture.CHEST ? 1.4 : 0.0);
        double over = 0.0;
        if (p == Posture.SPOON) {
            // (over their ear, from as far back in the player's own head as it goes)
            double away = d.act == Act.KISS ? 1.0 - close : 1.0;
            over = 3.2 * away;
            in += 1.7 * away - 1.5 * close * away;
        }
        head(o, ME, over, eyes, in, at);
        head(o, ME, over, eyes - 1.0, in, top);
        // (nearer to them and further down the bed than the head itself: a lens sees two who touch as far apart)
        double[] face = new double[3];
        head(o, HEAD, 0.0, -3.0, 0.0, face);
        double[] near = NEARER[p.ordinal()];
        double own = 1.0 - close;
        if (d.act == Act.SQUEEZE || d.act == Act.NUZZLE) {
            own *= 1.0 - d.on(12.0, 18.0); // (their own arm goes by just there)
        }
        double off = Math.max(0.01, Math.sqrt((face[0] - at[0]) * (face[0] - at[0]) + (face[1] - at[1]) * (face[1] - at[1]) + (face[2] - at[2]) * (face[2] - at[2])));
        for (int i = 0; i < 3; i++) {
            double by = ((face[i] - at[i]) / off * near[0] + (i == 1 ? near[1] : i == 2 ? -near[2] : 0.0)) * own;
            at[i] += by;
            top[i] += by;
        }
        set(o, EYE, at[0], at[1], at[2]);
        double k = 16.0 / MINE;
        set(o, CROWN, (top[0] - at[0]) * k, (top[1] - at[1]) * k, (top[2] - at[2]) * k);
        if (p == Posture.LAP) {
            // (a face that bends over them is looked at the right way up)
            double bent = Math.toRadians(o[HEAD + NOD]);
            set(o, CROWN, 0.0, Math.cos(bent), -Math.sin(bent));
        }
        face(o, AIM, 1.0, HEAD, 0.0, -2.4, -4.0);
        if (p == Posture.SPOON) {
            // (over their shoulder: their cheek, and the hands before them)
            face(o, AIM, d.act == Act.KISS ? 1.0 - close : 1.0, HEAD, 5.0, -1.0, -3.0);
        }
        double low = switch (p) {
            case SPOON -> 0.25;
            case BACK -> d.act == Act.HANDS ? 0.55 : 0.10;
            case CHEST -> 0.15;
            case LAP -> 0.0;
            default -> 0.12;
        };
        double[] heart = new double[3];
        body(o, HEAD, 0.0, 6.0, -4.0, heart);
        to(o, AIM, d.act == Act.KISS || d.act == Act.NOSE ? 0.0 : low, heart[0], heart[1], heart[2]);
    }

    /** Up in the scene {@code c} is of. */
    public static double[] up(double[] c) {
        return c[STANDS] > 0.5 ? new double[] {0.0, 0.0, 1.0} : new double[] {0.0, 1.0, 0.0};
    }

    /** The player's own view on what they look at: its right, its up and ahead (three numbers each). */
    static double[] sight(double[] c) {
        return sight(c, 0.0, 0.0);
    }

    /**
     * ... the look turned from there by {@code yaw} (to the right) and {@code pitch} (down), degrees: as a neck turns, about the player's own
     * head, so that down is always down their own body, however they lie.
     */
    public static double[] sight(double[] c, double yaw, double pitch) {
        double[] ahead = {c[AIM] - c[EYE], c[AIM + 1] - c[EYE + 1], c[AIM + 2] - c[EYE + 2]};
        CosyLimb.unit(ahead);
        double[] crown = {c[CROWN], c[CROWN + 1], c[CROWN + 2]};
        double[] right = CosyLimb.cross(ahead, CosyLimb.dot(crown, crown) > 0.01 ? crown : up(c));
        if (CosyLimb.unit(right) < 1.0E-6) {
            right = new double[] {1.0, 0.0, 0.0};
        }
        double[] up = CosyLimb.cross(right, ahead);
        double a = Math.toRadians(yaw);
        double b = Math.toRadians(pitch);
        double[] out = new double[9];
        for (int i = 0; i < 3; i++) {
            double way = ahead[i] * Math.cos(a) + right[i] * Math.sin(a);
            out[i] = right[i] * Math.cos(a) - ahead[i] * Math.sin(a);
            out[3 + i] = up[i] * Math.cos(b) + way * Math.sin(b);
            out[6 + i] = way * Math.cos(b) - up[i] * Math.sin(b);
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
