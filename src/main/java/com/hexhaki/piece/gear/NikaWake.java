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
package com.hexhaki.piece.gear;

/**
 * The Nika fruit's awakening, beat by beat (pure: server/NikaAwakening runs it, client/gear/NikaWakeFx shows it, tested in {@code
 * NikaWakeTests}). A death of the fruit's eater is not the end when the fruit may wake ({@link #wakes}): the body falls flat on its back ({@link #FALL}), its own eyes
 * closing on the sky, slower with every blink ({@link #lids}). Five seconds in ({@link #SHUT}) they shut, and seen from outside the
 * body starts to ripple and swell like rubber ({@link #warp}), one strand of the Conqueror's lightning at a time breaking out of it
 * ({@link #STRANDS}, five in all) on the beat of its song ({@link #SONG}). Then it is pulled up off the ground by the chest, whips upright and drops
 * into the crouch of Gear 2 ({@link #RISE}, {@link #CROUCH}), and Gear 5 bursts out of it ({@link #TURN}).
 *
 * <p>Places are in the body's own frame round its feet: right, up, ahead (blocks).
 */
public final class NikaWake {
    /** S2CUoFx kinds: a run (ticks: how far in it is, ax: the facing in degrees, bx: 1 as it ends), a strand (ticks: its seed), Gear 5 bursting out of a body (ticks: its seed). */
    public static final int FX = 990;
    public static final int STRAND = FX + 1;
    /** Its song (client/gear/NikaSong): it starts, or (bx: 1) is cut short. */
    public static final int SONG_FX = FX + 2;
    public static final int BURST = FX + 3;
    public static final int LAST = FX + 4;

    /** The body hits the ground, and lies still (ticks). */
    public static final int LANDS = 10;
    public static final int FALL = 14;
    /** The eyes shut for good; the body is seen from outside, and stirs. */
    public static final int SHUT = 100;
    /** Pulled up off the ground; crouched as in Gear 2; Gear 5 bursts out, and how long until the body is its owner's again. */
    public static final int RISE = 184;
    public static final int CROUCH = RISE + 20;
    public static final int TURN = RISE + 80;
    public static final int CHANGE = 46;
    public static final int OVER = TURN + CHANGE;
    /** From here the camera goes round behind the body, where the player's own is, so that nothing jumps as it is handed back. */
    static final int HOME = OVER - 28;
    /**
     * Its song (client/gear/NikaSong, tools/nika_song.py): when it starts, the ticks of one of its beats (80 a minute), how long it is. Its
     * music comes in {@link #SONG_ENTERS} ticks into it and its last great hit falls {@link #SONG_HIT} ticks into it: on {@link #TURN}.
     * Everything the awakening does on a beat is on one of the song's.
     */
    public static final int SONG = 24;
    public static final int BEAT = 15;
    public static final int SONG_ENTERS = 8 * BEAT;
    public static final int SONG_HIT = 16 * BEAT;
    public static final int SONG_LENGTH = 370;
    /** How far it carries (blocks), how far at its fullest, and what is left of it at the edge. */
    public static final double SONG_REACH = 160.0;
    static final double SONG_FULL = 32.0;
    static final double SONG_EDGE = 0.35;
    /** The strands of the Conqueror's lightning, one at a time, a beat apart. */
    public static final int[] STRANDS = {SONG + 6 * BEAT, SONG + 7 * BEAT, SONG + 8 * BEAT, SONG + 9 * BEAT, SONG + 10 * BEAT};
    /** The blood pumped through the planted legs (the clip's own beats). */
    public static final int[] PUMPS = {RISE + 35, RISE + 50};
    /** The heart under the song's drums: each beat's tick and loudness, two by two, faint through the closing eyes and on every strand after. */
    public static final double[][] HEART = {{54, 0.14}, {61, 0.1}, {84, 0.2}, {91, 0.15}, {99, 0.26}, {106, 0.2}, {114, 0.34}, {121, 0.25},
        {129, 0.38}, {136, 0.28}, {144, 0.44}, {151, 0.32}, {159, 0.48}, {166, 0.36}, {174, 0.54}, {181, 0.42}};

    /** Gear 5's burst: how far into its clip the body flings itself open, and how long the clip is (tools/nika_wake_anims.py). */
    public static final int OPEN = 3;
    public static final int BURST_CLIP = 26;

    /** How long the body is still held safe once awake (ticks). */
    public static final int SAFE = 40;
    /** How long the fruit rests once Gear 5 is over (ticks: five minutes). */
    public static final int REST = 6000;

    /**
     * Whether a death brings the awakening instead: out of Gear 5, the rest after the last one over ({@code left}: what is left of it, in
     * ticks), and not in the sea. Any other death is a death: it ends the rest, so the next one awakens it.
     */
    public static boolean wakes(boolean gearFive, long left, boolean sea) {
        return !gearFive && left <= 0 && !sea;
    }

    private NikaWake() {
    }

    // -------------------------------------------------------------------------------------------------- the song

    /** How loud its song is {@code away} blocks from the body (0 to 1): softer with distance, dying out past its reach. */
    public static float songLoud(double away) {
        if (!(away < SONG_REACH * 1.25)) {
            return 0.0F;
        }
        if (away > SONG_REACH) {
            return (float) (SONG_EDGE * (1.0 - (away - SONG_REACH) / (SONG_REACH * 0.25)));
        }
        return (float) (1.0 - (1.0 - SONG_EDGE) * Math.max(0.0, (away - SONG_FULL) / (SONG_REACH - SONG_FULL)));
    }

    // -------------------------------------------------------------------------------------------------- the eyes

    private static final double[][] LIDS = {{0, 0}, {8, 0}, {10.5, 1}, {13, 1}, {22, 0.24}, {30, 0.3}, {39, 1}, {44, 1}, {56, 0.36}, {62, 0.42},
        {72, 1}, {78, 1}, {89, 0.58}, {92, 0.6}, {SHUT, 1}, {SHUT + 4, 1}, {SHUT + 13, 0}};

    /** How far shut the eyes are (0 open, 1 shut) {@code t} ticks in: two slow blinks, each opening less, then shut; the view from outside opens after. */
    public static double lids(double t) {
        return keyed(LIDS, t);
    }

    /** {@code keys} ({tick, value}, in order) at {@code t}, eased from each to the next; the first and the last held beyond them. */
    static double keyed(double[][] keys, double t) {
        if (t <= keys[0][0]) {
            return keys[0][1];
        }
        for (int i = 1; i < keys.length; i++) {
            if (t <= keys[i][0]) {
                double u = smooth((t - keys[i - 1][0]) / (keys[i][0] - keys[i - 1][0]));
                return keys[i - 1][1] + (keys[i][1] - keys[i - 1][1]) * u;
            }
        }
        return keys[keys.length - 1][1];
    }

    public static double smooth(double x) {
        double u = Math.max(0.0, Math.min(1.0, x));
        return u * u * (3.0 - 2.0 * u);
    }

    /** Whether the view is still the body's own eyes. */
    public static boolean within(double t) {
        return t < SHUT;
    }

    /**
     * The body's own eye into {@code out}: how far behind the feet, how high, how far down it looks (degrees: -88 the sky), tilted how
     * far; standing as it dies, over backwards with the body, and flat on the ground from {@link #LANDS} on.
     */
    public static void eye(double t, double[] out) {
        double buckle = smooth(t / 4.0);
        double over = Math.max(0.0, Math.min(1.0, (t - 4.0) / (LANDS - 4.0)));
        over *= over;
        double angle = Math.toRadians(88.0) * over;
        double tall = 1.62 - 0.3 * buckle;
        out[0] = Math.sin(angle) * (tall - 0.4);
        out[1] = 0.42 + (tall - 0.42) * Math.cos(angle);
        out[2] = 14.0 * buckle * (1.0 - over) - 88.0 * over;
        out[3] = 0.0;
        if (t > LANDS) {
            // the thump, and the breath left in it
            double s = t - LANDS;
            double shock = Math.exp(-s / 2.2) * Math.sin(s * 2.1);
            out[1] += 0.07 * Math.abs(shock);
            out[2] += 5.0 * shock;
            out[3] = 6.0 * Math.exp(-s / 3.0) * Math.sin(s * 1.5) + 1.4 * Math.sin(t * 0.05);
            out[1] += 0.012 * Math.sin(t * 0.16);
        }
    }

    // -------------------------------------------------------------------------------------------------- the camera

    /** The turn round the body from straight ahead of it (degrees, to its right), how far off, how high, and the height it looks at. */
    private static final double[][] ROUND = {{SHUT, 62}, {RISE - 4, 112}, {RISE + 24, 34}, {TURN, 20}, {HOME, 0},
        {OVER, 180}};
    private static final double[][] OFF = {{SHUT, 3.7}, {RISE - 4, 2.9}, {RISE + 12, 4.3}, {RISE + 26, 3.2}, {TURN, 2.5}, {TURN + 10, 3.7},
        {HOME, 4.1}, {OVER, 4.0}};
    private static final double[][] HIGH = {{SHUT, 2.0}, {RISE - 4, 1.05}, {RISE + 14, 1.3}, {RISE + 26, 0.7}, {TURN, 0.6}, {TURN + 10, 1.1},
        {HOME, 1.4}, {OVER, 1.62}};
    private static final double[][] LOOK = {{SHUT, 0.3}, {RISE, 0.4}, {RISE + 14, 1.1}, {RISE + 24, 0.72}, {TURN, 0.75}, {TURN + 10, 1.15},
        {HOME, 1.2}, {OVER, 1.62}};
    /** How far behind the feet the middle of what it looks at is. */
    private static final double[][] BACK = {{SHUT, 0.25}, {RISE, 0.25}, {RISE + 18, 0.0}};

    /** The view from outside, from {@link #SHUT} on: the camera's place and what it looks at, each right, up, ahead. */
    public static void shot(double t, double[] cam, double[] aim) {
        double a = Math.toRadians(keyed(ROUND, t));
        double d = keyed(OFF, t);
        aim[0] = 0.0;
        aim[1] = keyed(LOOK, t);
        aim[2] = -keyed(BACK, t);
        cam[0] = aim[0] + Math.sin(a) * d;
        cam[1] = keyed(HIGH, t);
        cam[2] = aim[2] + Math.cos(a) * d;
    }

    /** How hard the view is shaken by the last strand, landing or pump (0 to about 1). */
    public static double shock(double t) {
        double most = 0.0;
        for (int at : STRANDS) {
            most = Math.max(most, struck(t - at, 0.7));
        }
        for (int at : PUMPS) {
            most = Math.max(most, struck(t - at, 0.8));
        }
        return Math.max(most, struck(t - CROUCH, 1.0));
    }

    private static double struck(double since, double hard) {
        return since < 0.0 || since > 18.0 ? 0.0 : hard * Math.exp(-since / 4.0);
    }

    // -------------------------------------------------------------------------------------------------- the rubber

    /** The body's height over its own (as much narrower) through the rise, the landing and the two pumps, from {@link #RISE}. */
    private static final double[][] TALL = {{0, 0}, {6, 0.06}, {11, 0.24}, {15, 0.44}, {18, 0.1}, {20, -0.34}, {23, 0.17}, {26, -0.1}, {29, 0.05},
        {32, 0.05}, {35, -0.2}, {38, 0.11}, {42, -0.04}, {47, 0.05}, {50, -0.22}, {53, 0.13}, {57, -0.05}, {60, 0}};
    static final int LAST_WARP = RISE + 60;

    /** Whether the body is drawn as rubber {@code t} ticks in. */
    public static boolean rubber(double t) {
        return t > SHUT && t < LAST_WARP;
    }

    /** The blood through the skin: from the first pump, fuller with the second, gone into the white of Gear 5 (0 to 1). */
    public static double flushed(double t) {
        return (0.5 * smooth((t - PUMPS[0]) / 5.0) + 0.5 * smooth((t - PUMPS[1]) / 5.0)) * (1.0 - smooth((t - TURN - 1.0) / 5.0));
    }

    /** Gear 5's white and its clothes: from the first pump through the crouch and the burst, whole just before the body is its owner's again. */
    static final int WHITE_FROM = PUMPS[0];
    static final int WHITE_TO = OVER - 4;
    /** With no awakening before it (a body found halfway through one): from the burst alone. */
    static final int WHITE_ALONE = 60;

    /**
     * How far Gear 5's white has spread over the body and its clothes {@code t} ticks in (0 to 1): the original spreads it pixel by pixel
     * and lets the cuffs, the sash and its ribbons grow in along the way (GearJacketPattern, GearOutfitMesh), which all follow this.
     */
    public static float white(double t) {
        return (float) smooth((t - WHITE_FROM) / (WHITE_TO - WHITE_FROM));
    }

    /** How long a burst with no awakening before it takes to turn the body white. */
    public static int whiteOver() {
        return WHITE_ALONE;
    }

    /** The same for a burst with no awakening before it, {@code s} ticks after it. */
    public static float whiteAlone(double s) {
        return (float) smooth(s / WHITE_ALONE);
    }

    /** How strongly the lying body ripples: from nothing to its fullest, gone as it is pulled up. */
    static double stirring(double t) {
        return smooth((t - SHUT) / 34.0) * (1.0 - smooth((t - RISE) / 9.0));
    }

    /** A strand's jolt through the body: thrown up in an arch and dropped, dying away. */
    static double jolt(double t) {
        double most = 0.0;
        for (int at : STRANDS) {
            double s = t - at;
            if (s >= 0.0 && s < 16.0) {
                most = Math.max(most, Math.exp(-s / 5.0) * Math.abs(Math.sin(s * 0.62)) * smooth(s / 1.5));
            }
        }
        return most * (1.0 - smooth((t - RISE) / 9.0));
    }

    /**
     * Where the point {@code p} (right, up, ahead) of the body is {@code t} ticks in, in place: lying, humps and swellings run along it
     * and the limbs flap, every strand arching it off the ground; pulled up, it stretches tall and thin, lands short and wide, and
     * quivers to rest. Nothing goes under the ground that was not.
     */
    public static void warp(double t, double[] p) {
        if (!rubber(t)) {
            return;
        }
        double r = p[0];
        double u = p[1];
        double f = p[2];
        double a = stirring(t);
        double j = jolt(t);
        if (a > 1.0E-4 || j > 1.0E-4) {
            double w = t - SHUT;
            double swell = 1.0 + a * 0.24 * Math.sin(5.0 * f - 1.1 * w) + 0.16 * j;
            double limb = Math.max(0.0, Math.abs(r) - 0.24);
            double flap = Math.sin(0.9 * w + (r > 0.0 ? 2.4 : 0.0) + 5.0 * limb);
            double along = (f + 0.2) * (1.0 + a * 0.13 * Math.sin(0.55 * w) - 0.1 * j) - 0.2;
            double arch = Math.max(0.0, Math.cos(Math.max(-1.0, Math.min(1.0, (f + 0.2) / 0.95)) * Math.PI / 2.0));
            r = r * swell + a * 0.11 * Math.sin(4.2 * f + 0.95 * w);
            u = Math.min(u, 0.0) + Math.max(u, 0.0) * swell + a * 0.15 * Math.max(0.0, Math.sin(3.4 * f - 0.8 * w)) + 0.42 * j * arch
                + limb * (a * 0.5 * Math.max(0.0, flap) + 0.7 * j);
            f = along;
        }
        double since = t - RISE;
        if (since > 0.0) {
            double tall = 1.0 + keyed(TALL, since);
            double wide = 1.0 / Math.sqrt(tall);
            // the top of it left behind by the pull and whipping past itself
            double whip = since > 9.0 ? 0.26 * Math.exp(-(since - 9.0) / 9.0) * Math.sin((since - 9.0) * 0.85) : 0.0;
            double quiver = since > 18.0 ? 0.05 * Math.exp(-(since - 18.0) / 10.0) * Math.sin((since - 18.0) * 1.3) : 0.0;
            u = Math.min(u, 0.0) + Math.max(u, 0.0) * tall;
            double h = Math.max(0.0, u);
            r = r * wide + quiver * Math.sin(h * 3.4);
            f = f * wide - whip * h * h * 0.4;
        }
        p[0] = r;
        p[1] = u;
        p[2] = f;
    }
}
