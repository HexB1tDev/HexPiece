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
package com.hexhaki.piece.family;

/**
 * How the smallest of a player's children hold themselves (pure, tested, the same in the game and in the previews): a little one's build
 * ({@link #lay}: the head a player's, the body and limbs smaller under it, the feet on the ground), a baby sitting on the ground, in the
 * arms and in bed, a toddler's waddle. A pose is, for each part, its turns (radians, as the model has them) and how far it takes the part
 * over from what the game gave it (0: added to it, 1: instead of it).
 */
public final class ChildPose {
    public static final int HEAD = 0;
    public static final int BODY = 1;
    public static final int RIGHT_ARM = 2;
    public static final int LEFT_ARM = 3;
    public static final int RIGHT_LEG = 4;
    public static final int LEFT_LEG = 5;
    public static final int PARTS = 6;
    /** A pose's numbers for one part: the turns about x, y and z, and how much the part is its alone. */
    public static final int CHANNELS = 4;

    /** Where the parts hang (model pixels, y down, the feet at 24), into {@code out}: the head's y, the body's, the arms' x and y, the legs' x and y. */
    public static void lay(float limbs, float[] out) {
        out[0] = 24.0F - 24.0F * limbs;
        out[1] = out[0];
        out[2] = 5.0F * limbs;
        out[3] = out[0] + 2.0F * limbs;
        out[4] = 1.9F * limbs;
        out[5] = 24.0F - 12.0F * limbs;
    }

    /** How far one with limbs of {@code limbs} is let down to sit (blocks, before its size): its legs lie on the ground before it. */
    public static double seat(float limbs) {
        return 10.0 / 16.0 * limbs;
    }

    /** How much lower a little one lies than a player does, whose back is that much further behind the middle of the head (blocks, before its size). */
    public static double sinks(float limbs) {
        return 0.12 * little(limbs);
    }

    /** How much of a little one it still is, by its limbs: 1 a baby, 0 a player's proportions. */
    public static float little(float limbs) {
        return Math.max(0.0F, Math.min(1.0F, 2.0F - 2.0F * limbs));
    }

    /** One of its small doings begins so often (ticks). */
    static final int EVERY = 96;

    /** What a baby is at now: how long into it (0 to 1), and which ({@code out[0]}: how much of it). */
    private static int doing(double t, int seed, double[] out) {
        long at = (long) Math.floor((t + Math.floorMod(seed, EVERY)) / EVERY);
        double k = (t + Math.floorMod(seed, EVERY)) / EVERY - at;
        out[0] = Math.min(1.0, Math.min(k, 1.0 - k) * 6.0);
        out[1] = k * EVERY;
        long h = (at * 0x9E3779B97F4A7C15L ^ seed * 0xD6E8FEB86659FD93L) >>> 33;
        return (int) (h % 6);
    }

    /** A baby sitting on the ground at {@code t} (ticks): it claps, flaps, kicks, looks at its feet, or just sits; {@code reach} (0 to 1): its arms up to be lifted. */
    public static void sits(double t, int seed, double reach, float[] p) {
        java.util.Arrays.fill(p, 0.0F);
        double[] d = new double[2];
        int doing = doing(t, seed, d);
        double w = d[0] * (1.0 - reach);
        double s = d[1];
        double breath = Math.sin(t * 0.08 + seed % 5);
        double ax = -0.62 + 0.03 * breath;
        double ay = 0.0;
        double az = 0.10;
        double legR = 0.0;
        double legL = 0.0;
        double nod = 0.0;
        double cock = 0.05 * Math.sin(t * 0.03 + seed);
        switch (doing) {
            case 0 -> { // claps
                double c = 0.5 + 0.5 * Math.sin(s * 0.62);
                ax += w * -0.72;
                ay += w * -(0.20 + 0.42 * c);
                nod += w * 0.10;
            }
            case 1 -> { // flaps both arms
                ax += w * (-0.35 + 0.42 * Math.sin(s * 0.75));
                az += w * (0.50 + 0.22 * Math.sin(s * 0.75));
                nod -= w * 0.16;
            }
            case 2 -> { // kicks its feet
                legR = w * 0.26 * Math.sin(s * 0.66);
                legL = -legR;
                cock += w * 0.14 * Math.sin(s * 0.33);
            }
            case 3 -> { // reaches for its toes
                ax += w * -0.62;
                ay += w * 0.12;
                nod += w * (0.42 + 0.06 * Math.sin(s * 0.3));
            }
            default -> cock += w * 0.10 * Math.sin(s * 0.07);
        }
        // up, up: the arms to whoever is by it, opening and closing
        double up = reach * (-2.05 + 0.16 * Math.sin(t * 0.34));
        ax = ax * (1.0 - reach) + up;
        ay = ay * (1.0 - reach) + reach * 0.50; // (wide, its face in sight)
        az = az * (1.0 - reach) - reach * (0.50 + 0.10 * Math.sin(t * 0.34 + 0.8));
        nod -= reach * 0.10;
        set(p, HEAD, nod, 0.0, cock, 0.0);
        set(p, RIGHT_ARM, ax, ay, az, 1.0);
        set(p, LEFT_ARM, ax, -ay, -az, 1.0);
        set(p, RIGHT_LEG, -1.4137167 + legR, 0.31415927, 0.07853982, 1.0);
        set(p, LEFT_LEG, -1.4137167 + legL, -0.31415927, -0.07853982, 1.0);
    }

    /**
     * In its parent's arms, facing them, its hands on them, its legs about them; now and then it lays its head on them for a while
     * ({@link #nestles}); {@code rock} (0 to 1): rocked, it laughs up at them.
     */
    public static void held(double t, int seed, double rock, float[] p) {
        java.util.Arrays.fill(p, 0.0F);
        double rest = nestles(t, seed) * (1.0 - rock);
        double breath = Math.sin(t * 0.08 + seed % 5);
        double look = Math.sin(t * 0.021 + seed) * (1.0 - rest) * (1.0 - rock);
        set(p, HEAD, -0.30 + 0.42 * rest - 0.10 * rock + 0.02 * breath, 0.30 * look + 0.55 * rest, 0.26 * rest, 1.0);
        double pat = rock * 0.18 * Math.sin(t * 0.7);
        set(p, RIGHT_ARM, -1.45 + 0.25 * rest + pat, -0.12, 0.16, 1.0);
        set(p, LEFT_ARM, -1.45 + 0.25 * rest - pat, 0.12, -0.16, 1.0);
        double kick = rock * 0.22 * Math.sin(t * 0.6);
        set(p, RIGHT_LEG, -1.05 + kick, 0.62, 0.10, 1.0);
        set(p, LEFT_LEG, -1.05 - kick, -0.62, -0.10, 1.0);
    }

    /** How far its head is down on its parent's shoulder (0 to 1). */
    public static double nestles(double t, int seed) {
        double k = ((t + Math.floorMod(seed * 7L, 400L)) % 400.0) / 400.0;
        double in = Math.min(1.0, Math.max(0.0, (k - 0.52) * 12.0));
        double out = Math.min(1.0, Math.max(0.0, (0.94 - k) * 12.0));
        double a = Math.min(in, out);
        return a * a * (3.0 - 2.0 * a);
    }

    /** Asleep on its back, both hands up by its head, a foot twitching now and then. */
    public static void lies(double t, int seed, float limbs, float[] p) {
        java.util.Arrays.fill(p, 0.0F);
        double small = little(limbs);
        double breath = Math.sin(t * 0.055 + seed % 5);
        double twitch = Math.max(0.0, Math.sin(t * 0.013 + seed) - 0.96) * 6.0 * Math.sin(t * 0.9);
        double side = (seed & 1) == 0 ? 1.0 : -1.0;
        set(p, HEAD, 0.04 * breath, 0.42 * side * (0.5 + 0.5 * small), 0.10 * side, 1.0);
        set(p, RIGHT_ARM, -0.12 + 0.02 * breath, 0.0, 0.10 + 2.35 * small, 1.0);
        set(p, LEFT_ARM, -0.12 + 0.02 * breath, 0.0, -0.10 - 2.10 * small, 1.0);
        set(p, RIGHT_LEG, 0.0, 0.0, 0.05 + 0.26 * small, 1.0);
        set(p, LEFT_LEG, 0.12 * twitch, 0.0, -0.05 - 0.30 * small, 1.0);
    }

    /**
     * On its feet, {@code small} of a little one still (0 to 1): the arms a little out for balance, higher as it hurries, over the game's own
     * walk. Returns how far the whole of it rolls to the side of the foot it stands on (radians).
     */
    public static double waddles(double swing, double amount, double small, float[] p) {
        java.util.Arrays.fill(p, 0.0F);
        double go = Math.min(1.0, amount * 1.4);
        double step = Math.sin(swing * 0.6662);
        double roll = small * go * 0.13 * step;
        set(p, HEAD, 0.0, 0.0, -roll * 0.7, 0.0);
        set(p, RIGHT_ARM, small * go * -0.35, 0.0, small * (0.16 + 0.62 * go), 0.45 * small * go);
        set(p, LEFT_ARM, small * go * -0.35, 0.0, -small * (0.16 + 0.62 * go), 0.45 * small * go);
        return roll;
    }

    private static void set(float[] p, int part, double x, double y, double z, double alone) {
        int at = part * CHANNELS;
        p[at] = (float) x;
        p[at + 1] = (float) y;
        p[at + 2] = (float) z;
        p[at + 3] = (float) alone;
    }

    private ChildPose() {
    }
}
