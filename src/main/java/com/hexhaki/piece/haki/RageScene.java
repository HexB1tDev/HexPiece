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
package com.hexhaki.piece.haki;

import java.util.List;

/**
 * One of a player's family dies in front of them, beat by beat (pure: server/Rage runs it, client/haki/RageFx shows it, {@code
 * RageTests}). Seen from where the lost one lies, the player reaches out, freezes and goes down on their knees ({@link #KNEES}). The lost
 * one stands before them once more, as they were ({@link #MEMORY}), and is gone. The body shakes harder and harder ({@link #tremble}),
 * then not at all ({@link #STILL}); something in them snaps ({@link #SNAP}); and it all breaks out: up in one scream, the Conqueror's Haki
 * bursting off them ({@link #SCREAM}), gathered in and let out again, harder ({@link #SURGE}). What is left is cold and quiet ({@link
 * #CALM}): the head comes up ({@link #LIFT}), jerks once ({@link #JERK}), and the player has their own eyes back ({@link #OVER}), in Rage
 * for {@link #LASTS}.
 */
public final class RageScene {
    /** S2CUoFx kinds: the scene (id: the lost one's entity; x, y, z: where it lies; ax: the facing, degrees; bx: who it was, PowerLines.WHO;
     *  ticks: its seed; size: how far in it is), its end, and Rage itself (ticks: what is left of it, 0 over). */
    public static final int FX = 1030;
    public static final int OFF = 1031;
    public static final int RAGING = 1032;

    public static final int KNEES = 48;
    public static final int MEMORY = 54;
    public static final int GONE = 94;
    public static final int STILL = 116;
    public static final int SNAP = 124;
    public static final int SCREAM = 126;
    public static final int GATHER = 160;
    public static final int SURGE = 170;
    public static final int CALM = 218;
    public static final int LIFT = 262;
    public static final int JERK = 286;
    public static final int HOME = 296;
    public static final int OVER = 322;

    /** How long Rage lasts (ticks: ten minutes) and how many times as much Strength, Endurance and Conqueror's Haki its owner has. */
    public static final int LASTS = 12000;
    public static final double TWICE = 2.0;

    /** A heart beating under the silence, slower and slower, and once more before the snap: {tick, how loud}. */
    public static final double[][] HEART = {{2, 1.0}, {20, 0.95}, {40, 0.9}, {62, 0.8}, {86, 0.75}, {108, 0.95}};

    private RageScene() {
    }

    public static double smooth(double x) {
        double u = Math.max(0.0, Math.min(1.0, x));
        return u * u * (3.0 - 2.0 * u);
    }

    /** {@code keys} ({tick, value}, in order) at {@code t}, eased from each to the next; the first and the last held beyond them. */
    static double keyed(double[][] keys, double t) {
        if (t <= keys[0][0]) {
            return keys[0][1];
        }
        for (int i = 1; i < keys.length; i++) {
            if (t <= keys[i][0]) {
                return keys[i - 1][1] + (keys[i][1] - keys[i - 1][1]) * smooth((t - keys[i - 1][0]) / (keys[i][0] - keys[i - 1][0]));
            }
        }
        return keys[keys.length - 1][1];
    }

    // -------------------------------------------------------------------------------------------------- the body

    /** How high the eyes are (blocks over the feet), and how far ahead of them. */
    private static final double[][] EYES = {{0, 1.62}, {34, 1.56}, {KNEES, 1.12}, {SCREAM, 1.12}, {SCREAM + 6, 1.5}, {GATHER, 1.5}, {GATHER + 6, 1.36},
        {SURGE + 3, 1.46}, {CALM - 6, 1.46}, {CALM + 8, 1.5}, {LIFT, 1.5}, {LIFT + 12, 1.6}, {OVER, 1.62}};
    private static final double[][] AHEAD = {{0, 0.1}, {10, 0.3}, {34, 0.24}, {KNEES, 0.36}, {STILL, 0.3}, {SCREAM, 0.3}, {SCREAM + 6, -0.2}, {GATHER, -0.2},
        {GATHER + 6, 0.42}, {SURGE + 3, -0.26}, {CALM - 6, -0.26}, {CALM + 8, 0.32}, {LIFT, 0.32}, {LIFT + 12, 0.16}, {OVER, 0.1}};

    public static double eyes(double t) {
        return keyed(EYES, t);
    }

    public static double ahead(double t) {
        return keyed(AHEAD, t);
    }

    /** How hard the body shakes (0 to 1): from the knees on, harder and harder, and all at once not at all. */
    public static double tremble(double t) {
        return t < KNEES || t >= STILL ? 0.0 : 0.15 + 0.85 * smooth((t - KNEES) / (STILL - KNEES - 6.0));
    }

    /** The lost one as they were, standing there (0 to 1): there, and then coming apart into light by {@link #GONE}. */
    public static double memory(double t) {
        return smooth((t - MEMORY) / 9.0) * (1.0 - smooth((t - GONE + 16.0) / 16.0));
    }

    /** Whether nothing of the world is heard: from the death until it breaks out. */
    public static boolean hushed(double t) {
        return t < SNAP;
    }

    /** How hard the wind tears round the body (0 to 1): the scream, the gathering, the surge, then a last cold breath of it. */
    public static double wind(double t) {
        if (t < SCREAM) {
            return 0.0;
        }
        double scream = smooth((t - SCREAM) / 5.0) * (1.0 - 0.62 * smooth((t - GATHER) / 7.0));
        double surge = t < SURGE ? 0.0 : smooth((t - SURGE) / 4.0);
        double most = Math.max(scream * 0.74, surge);
        return (most + (0.16 - most) * smooth((t - CALM + 10.0) / 18.0)) * (1.0 - smooth((t - HOME) / 20.0));
    }

    /** How high the ground's pieces hang (0 on it, 1 as high as they go): torn up by the scream, let fall as it grows quiet. */
    public static double lifted(double t) {
        if (t < SCREAM) {
            return 0.0;
        }
        double up = 0.62 * smooth((t - SCREAM) / 26.0) + 0.38 * smooth((t - SURGE) / 22.0);
        double fall = Math.max(0.0, (t - CALM) / 13.0);
        return Math.max(0.0, up - fall * fall);
    }

    // -------------------------------------------------------------------------------------------------- the lightning

    /** When the Conqueror's lightning leaps off the body: {tick, how far (blocks), how many, how thick}: hardest at the two bursts, then thin and few. */
    public static final double[][] BOLTS = {{SCREAM, 9, 9, 0.6}, {SCREAM + 8, 5, 3, 0.4}, {SCREAM + 15, 6, 3, 0.45}, {SCREAM + 23, 5, 3, 0.4},
        {GATHER + 4, 3.5, 1, 0.3}, {SURGE, 13, 15, 0.8}, {SURGE + 7, 7, 5, 0.5}, {SURGE + 14, 8, 5, 0.55}, {SURGE + 22, 7, 3, 0.45}, {SURGE + 30, 7, 5, 0.5},
        {SURGE + 38, 5, 3, 0.4}, {CALM + 12, 3.2, 1, 0.26}, {CALM + 31, 3.2, 1, 0.26}, {JERK, 3.5, 1, 0.3}};
    /** The body's chest, where they leap from (blocks over the feet), how many throws are weighed for each, and how long one is seen (ticks). */
    public static final double CHEST = 1.1;
    static final int THROWS = 9;
    static final int SEEN = 13;

    /**
     * The {@code i}th of {@link #BOLTS} for a scene of {@code seed}, whose lost one lies {@code away} blocks ahead, the player facing {@code
     * yaw} (radians): of a few throws of it, the one that keeps clearest of what the camera sees the body through.
     */
    public static List<Bolt> bolts(int i, double away, double yaw, long seed) {
        double[] b = BOLTS[i];
        List<Bolt> best = List.of();
        double most = -1.0;
        double[] cam = new double[3];
        double[] aim = new double[3];
        for (int n = 0; n < THROWS; n++) {
            List<Bolt> thrown = ConquerorStorm.blast(b[1], (int) b[2], -CHEST, seed * 31 + i * 1009L + n * 77L, b[3]);
            double clear = 9.0;
            for (int at = 0; at <= SEEN; at += 4) {
                camera(b[0] + at, away, cam, aim);
                double cx = -Math.cos(yaw) * cam[0] - Math.sin(yaw) * cam[2];
                double cy = cam[1] - CHEST;
                double cz = -Math.sin(yaw) * cam[0] + Math.cos(yaw) * cam[2];
                for (Bolt bolt : thrown) {
                    for (int k = 0; k < bolt.points.length; k += 3) {
                        clear = Math.min(clear, off(bolt.points[k], bolt.points[k + 1], bolt.points[k + 2], cx, cy, cz));
                    }
                }
            }
            if (clear > most) {
                most = clear;
                best = thrown;
            }
        }
        return best;
    }

    /** How far a point is from the line between the camera ({@code cx}, {@code cy}, {@code cz}) and the body at the middle, all but the last of it. */
    private static double off(double x, double y, double z, double cx, double cy, double cz) {
        double long2 = cx * cx + cy * cy + cz * cz;
        double u = Math.max(0.3, Math.min(1.0, (x * cx + y * cy + z * cz) / long2));
        double dx = x - cx * u;
        double dy = y - cy * u;
        double dz = z - cz * u;
        return Math.sqrt(dx * dx + dy * dy + dz * dz);
    }

    // -------------------------------------------------------------------------------------------------- the camera

    /** The turn round the body from straight ahead of it (degrees, to its right), how far off, how high, and the height it looks at. */
    private static final double[][] ROUND = {{SCREAM, 12}, {GATHER, -34}, {GATHER + 0.01, 46}, {SURGE, 38}, {CALM - 8, -46}, {CALM - 7.99, 8},
        {LIFT, 4}, {JERK, 0}, {HOME, 0}, {OVER, 180}};
    private static final double[][] FAR = {{SCREAM, 1.9}, {SCREAM + 7, 3.1}, {GATHER, 4.6}, {GATHER + 0.01, 2.3}, {SURGE, 2.1}, {SURGE + 8, 5.0}, {CALM - 8, 6.0},
        {CALM - 7.99, 5.4}, {LIFT, 3.0}, {JERK, 1.75}, {HOME, 1.8}, {OVER, 4.0}};
    private static final double[][] HIGH = {{SCREAM, 0.5}, {GATHER, 0.34}, {GATHER + 0.01, 0.9}, {SURGE, 0.7}, {SURGE + 8, 0.45}, {CALM - 8, 2.3}, {CALM - 7.99, 0.8},
        {LIFT, 1.05}, {JERK, 1.42}, {HOME, 1.45}, {OVER, 1.62}};
    private static final double[][] LOOK = {{SCREAM, 1.25}, {GATHER, 1.5}, {GATHER + 0.01, 1.15}, {SURGE, 1.15}, {SURGE + 8, 1.6}, {CALM - 8, 1.7}, {CALM - 7.99, 1.2},
        {LIFT, 1.3}, {JERK, 1.56}, {HOME, 1.56}, {OVER, 1.62}};

    /**
     * The camera's place and what it looks at (each right, up, ahead of the player's feet), {@code t} ticks in; the lost one lies {@code
     * away} blocks ahead. From behind the body first; from the side as they stand there again; close on the face, closer still for the
     * snap; then round the scream, and round to the player's own view at the end.
     */
    public static void camera(double t, double away, double[] cam, double[] aim) {
        double up = eyes(t);
        double ahead = ahead(t);
        if (t < MEMORY) {
            // both of them from the side as the one goes down, then round and in, low, to look over them at the one who kneels
            double k = smooth((t - 7.0) / (KNEES - 7.0));
            double d = Math.max(1.3, Math.min(5.0, away));
            double a = Math.toRadians(82.0 - 60.0 * k);
            double far = (2.7 + 0.5 * d) * (1.0 - k) + (d + 1.35) * k - 0.35 * smooth((t - 34.0) / 20.0);
            aim[0] = 0.0;
            aim[1] = 1.0 - 0.12 * k;
            aim[2] = d * 0.5 * (1.0 - k) + 0.25 * k;
            cam[0] = Math.sin(a) * far;
            cam[1] = 1.35 - 0.4 * k;
            cam[2] = aim[2] + Math.cos(a) * far;
        } else if (t < GONE) {
            double k = (t - MEMORY) / (GONE - MEMORY);
            double a = Math.toRadians(78.0 - 12.0 * k);
            double d = 3.1 - 0.35 * k;
            aim[0] = 0.0;
            aim[1] = 1.06;
            aim[2] = 0.72;
            cam[0] = Math.sin(a) * d;
            cam[1] = 1.16;
            cam[2] = aim[2] + Math.cos(a) * d;
        } else if (t < STILL) {
            double k = smooth((t - GONE) / (STILL - GONE));
            aim[0] = 0.0;
            aim[1] = up - 0.05;
            aim[2] = ahead;
            cam[0] = 0.85 - 0.4 * k;
            cam[1] = up - 0.42 + 0.12 * k;
            cam[2] = ahead + 1.75 - 0.5 * k;
        } else if (t < SCREAM) {
            double k = (t - STILL) / (SCREAM - STILL);
            aim[0] = 0.0;
            aim[1] = up;
            aim[2] = ahead;
            cam[0] = 0.1;
            cam[1] = up - 0.03;
            cam[2] = ahead + 0.98 - 0.2 * k;
        } else {
            double a = Math.toRadians(keyed(ROUND, t));
            double d = keyed(FAR, t);
            aim[0] = 0.0;
            aim[1] = keyed(LOOK, t);
            aim[2] = 0.0;
            cam[0] = Math.sin(a) * d;
            cam[1] = keyed(HIGH, t);
            cam[2] = Math.cos(a) * d;
        }
    }

    /** How hard the view is shaken (0 to about 1): all through the scream, harder at its two bursts. */
    public static double shaken(double t) {
        double burst = Math.max(struck(t - SCREAM, 1.0), struck(t - SURGE, 1.25));
        double held = 0.2 * smooth((t - SCREAM) / 4.0) * (1.0 - smooth((t - CALM + 14.0) / 14.0));
        return Math.max(Math.max(burst, held), struck(t - JERK, 0.35));
    }

    private static double struck(double since, double hard) {
        return since < 0.0 || since > 26.0 ? 0.0 : hard * Math.exp(-since / 6.0);
    }

    // -------------------------------------------------------------------------------------------------- what they leave behind

    /** What the lost one is heard saying once more: a partner, a child, one of those who lived aboard. */
    private static final String[][] LINES = {
        {"Don't look at me like that. Look at the sea.", "I'd choose you again. Every time.", "It was a good voyage, love.", "Live. That's all I ever wanted from you.",
            "You came. I knew you would."},
        {"I wasn't scared. You were there.", "Did I do good? I stood my ground, like you.", "Tell me how the story ends, okay?", "I'm just gonna sleep a little.",
            "You're the strongest. I told everyone."},
        {"Best crew I ever had. Keep her sailing.", "Don't you dare turn that ship around.", "Somebody feed the gulls for me.", "I found my family out here. Not bad, huh?",
            "Go on, Captain. The wind's good."}};

    public static String line(int who, int seed) {
        String[] lines = LINES[Math.max(0, Math.min(LINES.length - 1, who))];
        return lines[Math.floorMod(seed, lines.length)];
    }

    /** How much of that line shows (0 to 1). */
    public static double said(double t) {
        return smooth((t - MEMORY - 8.0) / 8.0) * (1.0 - smooth((t - GONE - 8.0) / 10.0));
    }

    /** How far the black bars of the picture have come in (0 to 1), and how dim and cold what is between them is. */
    public static double bars(double t) {
        return smooth(t / 8.0) * (1.0 - smooth((t - HOME) / (OVER - HOME - 4.0)));
    }

    public static double cold(double t) {
        return smooth(t / 14.0) * (1.0 - smooth((t - SNAP) / 2.0)) + 0.35 * smooth((t - CALM) / 16.0) * (1.0 - smooth((t - HOME) / 14.0));
    }

    /** The screen black for an instant as something snaps, then white as it breaks out (each 0 to 1). */
    public static double black(double t) {
        return t < SNAP || t >= SCREAM ? 0.0 : 1.0;
    }

    public static double white(double t) {
        return t < SCREAM || t > SCREAM + 7.0 ? 0.0 : 0.9 * (1.0 - smooth((t - SCREAM) / 7.0));
    }

    // -------------------------------------------------------------------------------------------------- Rage

    /** A twitch's jerks: {tick, to the left, down, tilted} (degrees), the head whipped there and let go. */
    private static final double[][] JERKS = {{0, 0, 0, 0}, {1.2, 13, 4, 15}, {2.6, 5, 0, 4}, {3.8, -9, 3, -12}, {5.6, -2, 0, 2}, {7.0, 4, 1, 5}, {9.5, 0, 0, 0}};
    static final int TWITCH = 10;
    /** One chance to twitch in every so many ticks, and how often it is taken. */
    static final int ROUND_OF = 140;

    /**
     * The head's twitch in Rage at the world's time {@code time} for the body of {@code id}, into {@code out} (yaw, pitch, roll, degrees):
     * every few seconds, never at the same beat, the same on every screen. False: none now.
     */
    public static boolean twitch(int id, double time, double[] out) {
        long round = (long) Math.floor(time / ROUND_OF);
        long seed = (round * 0x9E3779B97F4A7C15L ^ id * 0xC2B2AE3D27D4EB4FL) * 0xFF51AFD7ED558CCDL;
        seed ^= seed >>> 32;
        if ((seed & 7) < 3) {
            return false;
        }
        double from = (seed >>> 8 & 0xFFFF) / 65536.0 * (ROUND_OF - TWITCH);
        double t = time - round * ROUND_OF - from;
        if (t <= 0.0 || t >= TWITCH) {
            return false;
        }
        jerk(t, (seed & 16) == 0 ? 1.0 : -1.0, 0.7 + 0.5 * ((seed >>> 24 & 255) / 255.0), out);
        return true;
    }

    /** The jerk itself, {@code t} ticks into it, to one {@code side} or the other, {@code hard} times as far. */
    static void jerk(double t, double side, double hard, double[] out) {
        for (int c = 0; c < 3; c++) {
            double v = 0.0;
            for (int i = 1; i < JERKS.length; i++) {
                if (t <= JERKS[i][0]) {
                    double u = (t - JERKS[i - 1][0]) / (JERKS[i][0] - JERKS[i - 1][0]);
                    v = JERKS[i - 1][c + 1] + (JERKS[i][c + 1] - JERKS[i - 1][c + 1]) * smooth(u);
                    break;
                }
            }
            out[c] = v * hard * (c == 1 ? 1.0 : side);
        }
    }
}
