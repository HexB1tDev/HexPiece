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

package com.hexhaki.piece.magu;

import com.hexhaki.piece.dragon.FireMesh;

/**
 * The arms of the Magu Magu no Mi: which part of either arm is lava rock at each moment of the fruit's clips (tools/magu_anims.py), how big the
 * fist on it is and how hot, and that rock laid on the arm's own frame (magu/LavaRock). The same for everybody's eyes: client/magu/MaguClient
 * draws it on the body's posed arms and on one's own in the first person, tools/preview off-game. Pure.
 */
public final class LavaArms {
    private LavaArms() {
    }

    /** What of an arm is lava: the forearm (0 to 1), the upper arm, the fist's size (model pixels, its middle to its knuckles), its heat, how closed its crust, how far it reaches past the hand, how open the hand is. */
    public static final int FORE = 0;
    public static final int UPPER = 1;
    public static final int SIZE = 2;
    public static final int HEAT = 3;
    public static final int CRUST = 4;
    public static final int REACH = 5;
    public static final int OPEN = 6;
    public static final int VALUES = 7;

    /** The glove of rock on a fist, and the giant one Dai Funka swells to (model pixels). */
    public static final double GLOVE = 5.0;
    public static final double GIANT = 13.0;
    /** How long the giant fist swells (ticks). */
    public static final double SWELLS = 40.0;
    /** When the fists of magma leave the arm: a tapped one, a held one (server/MaguMoves, tools/magu_anims.py). */
    public static final int PUNCHED = 3;
    public static final int HURLED = 3;
    /** How far Meigo's arm runs on through whom it strikes (model pixels). */
    static final double THROUGH = 23.0;

    private static double smooth(double v) {
        return MaguArt.smooth(v);
    }

    private static void set(double[] arm, double fore, double upper, double size, double heat, double crust) {
        arm[FORE] = fore;
        arm[UPPER] = upper;
        arm[SIZE] = size;
        arm[HEAT] = heat;
        arm[CRUST] = crust;
        arm[REACH] = 0.0;
        arm[OPEN] = 0.0;
    }

    /** A fist thrown off the arm at {@code strikes}: rock by then, cooling after it, sunk back into the arm by {@code over}. */
    private static void thrown(double[] arm, double t, double strikes, double big, double over) {
        double after = t - strikes;
        double fore = smooth(t / Math.max(0.6, strikes * 0.5)) * (1.0 - smooth((t - over + 4.0) / 4.0));
        double size = after < 0.0 ? big : GLOVE - 0.8 + (big - GLOVE + 0.8) * Math.max(0.0, 1.0 - after / 1.2);
        set(arm, fore, 0.0, size, after < 0.0 ? 0.62 + 0.24 * smooth(t / strikes) : 0.12 + 0.74 * (1.0 - smooth(after / (over - strikes - 2.0))), 0.93);
    }

    /** How far the fist has swollen after {@code t} ticks held (0 to 1). */
    public static double swollen(double t) {
        return MaguArt.ease(t / SWELLS);
    }

    /**
     * Both arms {@code t} ticks into {@code clip}: false with nothing on them. The giant fist let go is as big as it had swollen
     * ({@code held}: 0 to 1).
     */
    public static boolean at(String clip, double t, double held, double[] right, double[] left) {
        set(right, 0, 0, 0, 0, 0);
        set(left, 0, 0, 0, 0, 0);
        if (clip != null && clip.endsWith("_l")) {
            return at(clip.substring(0, clip.length() - 2), t, held, left, right); // the same from the other hand
        }
        if (clip == null || !clip.startsWith("magu_") || t < 0.0) {
            return false;
        }
        switch (clip) {
            case "magu_punch" -> thrown(right, t, PUNCHED, GLOVE + 0.8, 11.0);
            case "magu_charge" -> set(right, smooth(t / 3.0), smooth((t - 2.0) / 5.0), GLOVE + (GIANT - GLOVE) * swollen(t), 0.6 + 0.2 * swollen(t) + 0.04 * Math.sin(t * 0.7), 0.94);
            case "magu_release" -> {
                thrown(right, t + 6.0, HURLED + 6.0, GLOVE + (GIANT - GLOVE) * held, 22.0);
                right[UPPER] = 1.0 - smooth((t - 6.0) / 5.0);
            }
            case "magu_meigo_wind" -> {
                double grown = MeigoArt.grown(t, -1.0);
                set(right, smooth(grown * 1.6 - 0.6), smooth(grown * 1.6), GLOVE + 1.0, MeigoArt.hot(-1.0) + 0.1, 0.92);
            }
            case "magu_meigo" -> {
                double since = t - 1.0;
                double grown = MeigoArt.grown(60.0, since);
                double size = since < 0.0 ? GLOVE + 1.0 : since <= MeigoArt.HOLD ? MeigoArt.size(since) * 16.0 : GLOVE - 0.6;
                set(right, grown, grown, size, MeigoArt.hot(since) + (since <= MeigoArt.HOLD ? 0.1 : 0.0), 0.92);
                right[REACH] = THROUGH * MeigoArt.out(since);
            }
            case "magu_sky" -> {
                double on = smooth(t / 2.0);
                for (int side = 0; side < 2; side++) {
                    // each fist swells as it is drawn down, and is gone up into the sky at the top of its punch (every other throw is its)
                    double turn = ((t - 3.0 - 6.0 * side) % 12.0 + 12.0) % 12.0;
                    boolean thrown = t >= 3.0 + 6.0 * side && turn < 5.0;
                    double size = thrown ? GLOVE - 0.8 + 1.6 * Math.max(0.0, 1.0 - turn) : GLOVE - 0.8 + 1.8 * smooth((turn - 5.0) / 6.0);
                    set(side == 0 ? right : left, on, 0.0, size, thrown ? 0.62 : 0.62 + 0.24 * smooth((turn - 5.0) / 6.0), 0.93);
                }
            }
            case "magu_sky_end" -> {
                double cools = smooth((t - 4.0) / 6.0);
                set(right, 1.0 - smooth((t - 9.0) / 4.0), 0.0, GLOVE, 0.8 - 0.68 * cools, 0.93);
                set(left, 1.0 - smooth((t - 9.0) / 4.0), 0.0, GLOVE - 0.6, 0.7 - 0.58 * cools, 0.93);
            }
            case "magu_hound" -> {
                for (double[] arm : new double[][] {right, left}) {
                    set(arm, smooth(t / 2.0) * (1.0 - smooth((t - 13.0) / 4.0)), 0.0, GLOVE + 0.4, 0.86 - 0.72 * smooth((t - 6.0) / 7.0), 0.92);
                    arm[OPEN] = smooth((t - 1.0) / 2.0) * (1.0 - smooth((t - 9.0) / 3.0));
                }
            }
            case "magu_erupt" -> {
                for (double[] arm : new double[][] {right, left}) {
                    set(arm, smooth(t / 2.0) * (1.0 - smooth((t - 17.0) / 4.0)), 0.0, GLOVE + 2.6 * smooth(t / 4.0) * (1.0 - smooth((t - 12.0) / 6.0)),
                        0.88 - 0.72 * smooth((t - 11.0) / 7.0), 0.93);
                }
            }
            case "magu_melt" -> {
                for (double[] arm : new double[][] {right, left}) {
                    set(arm, smooth(t / 2.5), smooth(t / 4.0), GLOVE, 0.9, 0.9 - 0.5 * smooth(t / 4.0));
                }
            }
            case "magu_rise" -> {
                for (double[] arm : new double[][] {right, left}) {
                    double on = 1.0 - smooth((t - 9.0) / 5.0);
                    set(arm, on, on, GLOVE, 0.9 - 0.78 * smooth((t - 2.0) / 8.0), 0.5 + 0.44 * smooth(t / 5.0));
                }
            }
            default -> {
                return false;
            }
        }
        return right[FORE] > 0.02 || left[FORE] > 0.02;
    }

    private static final LavaRock.Frame HAND = new LavaRock.Frame();
    private static final LavaRock.Frame IN = new LavaRock.Frame();
    private static final LavaRock.Frame PART = new LavaRock.Frame();

    /** {@code limb} is the arm part's own frame in model pixels (the right arm's; the left one's mirrored): what lies on it is given down the arm from {@code down}. */
    private static LavaRock.Frame on(LavaRock.Frame limb, double down, double scale) {
        return limb.inner(IN.set(-1.0, down, 0.0, 0, 1, 0, 0, 0, -1, -1, 0, 0, scale), HAND);
    }

    /** Where the middle of the fist is down the arm (model pixels from the shoulder's pivot): the hand's end is 10. */
    public static double fistAt(double[] arm, double most) {
        double size = Math.min(most, arm[SIZE]);
        return 10.0 - 0.86 * size + arm[FORE] * (0.42 * size + 1.45 * Math.max(0.0, size - 5.5)) + arm[REACH];
    }

    /**
     * The rock on one arm: {@code upper} the arm part's frame, {@code lower} the same folded at the elbow; the fist no bigger than {@code most}
     * (one's own eyes are close to it).
     */
    public static void draw(LavaRock.Faces out, LavaRock.Frame upper, LavaRock.Frame lower, double[] arm, double most, double time) {
        double fore = arm[FORE];
        if (fore <= 0.02) {
            return;
        }
        double heat = arm[HEAT];
        double crust = arm[CRUST];
        if (arm[UPPER] > 0.02) {
            on(upper, 9.0, 1.0);
            for (LavaRock.Stone stone : LavaRock.UPPER) {
                sunk(out, stone, arm[UPPER], heat, crust, time);
            }
        }
        on(lower, 9.0, 1.0);
        for (LavaRock.Stone stone : LavaRock.SLEEVE) {
            sunk(out, stone, fore, heat, crust, time);
        }
        // Meigo's arm runs on through them: the forearm's stones again, one after another out to the fist
        for (double x = 1.9; x < arm[REACH] - 1.0; x += 2.4) {
            on(lower, 9.6 + x, 0.98 + 0.07 * Math.sin(x * 1.3 - time * 0.9));
            LavaRock.stone(out, HAND, LavaRock.SLEEVE[2], heat + 0.06 * Math.sin(x * 0.8 - time * 0.6), crust, 1.0, time);
        }
        double size = Math.min(most, arm[SIZE]) * (0.5 + 0.5 * fore);
        on(lower, fistAt(arm, most), size);
        LavaRock.all(out, HAND, arm[OPEN] > 0.5 ? LavaRock.CLAW : LavaRock.FIST, heat, crust, 1.0, time);
    }

    /** A stone of the arm, coming up out of the skin or sinking back under it. */
    private static void sunk(LavaRock.Faces out, LavaRock.Stone stone, double shown, double heat, double crust, double time) {
        double k = 0.62 + 0.38 * shown;
        LavaRock.stone(out, HAND.inner(IN.set(0, 0, 0, 1, 0, 0, 0, k, 0, 0, 0, k, 1.0), PART), stone, heat, crust, 1.0, time);
    }

    // ------------------------------------------------------------------------------------------------------ what burns on it

    /**
     * One's own arm in the first person ({@code fist} its fist's frame in the hand's view, style/OwnArms): where its elbow and the middle of its
     * fist of rock are.
     */
    public static void own(com.hexhaki.piece.sword.DrawView.Frame fist, double[] arm, double most, double[] elbow, double[] hand) {
        double[] down = com.hexhaki.piece.sword.DrawView.rotate(fist.q(), new double[] {0, 1, 0});
        double[] at = fist.p();
        for (int i = 0; i < 3; i++) {
            elbow[i] = at[i] + down[i] * (4.0 - 8.5) / 16.0;
            hand[i] = at[i] + down[i] * (fistAt(arm, most) - 8.5) / 16.0;
        }
    }

    /** How much an arm burns: hot rock does, set rock does not. */
    public static double lit(double[] arm) {
        return arm[FORE] * smooth((arm[HEAT] - 0.4) / 0.3);
    }

    /**
     * The fire and the smoke of an arm of rock, from its elbow ({@code ex}, {@code ey}, {@code ez}) to the middle of its fist ({@code x},
     * {@code y}, {@code z}), both off the eye; {@code size} its fist's (blocks), {@code lit} how much burns ({@link #lit}). Low and close over
     * the back of it: the rock is what is seen.
     */
    public static void burn(FireMesh.Sink sink, double ex, double ey, double ez, double x, double y, double z, double size, double lit, double time, int seed) {
        if (lit < 0.03) {
            return;
        }
        FireMesh.shell(sink, x, y, z, size * 2.1, MaguArt.GLOW, 0.22 * lit, 0.0);
        int fires = size > 0.5 ? 9 : 6;
        for (int k = 0; k < fires; k++) {
            double turn = time / 8.0 + (double) k / fires;
            int s = seed + 11 * k + 17 * (int) Math.floor(turn);
            double t = turn - Math.floor(turn);
            double on = 0.35 + 0.75 * MaguArt.rand(s, 1);
            double side = size * 1.3 * (MaguArt.rand(s, 2) - 0.5);
            double r = size * (0.22 + 0.14 * MaguArt.rand(s, 3)) * lit * Math.sin(Math.PI * Math.min(1.0, 0.2 + 0.8 * t));
            double px = ex + (x - ex) * on + side;
            double py = ey + (y - ey) * on + size * (0.55 + 0.95 * t);
            double pz = ez + (z - ez) * on + side * 0.6;
            MaguArt.fire(sink, px, py, pz, Math.min(r, 0.15 * Math.sqrt(px * px + py * py + pz * pz)), 0.0, 1.0, 0.0, 0.9, 0.8, 0.74 - 0.4 * t, 0.4, true, 1.0, time, s);
        }
        for (int k = 0; k < 2; k++) {
            double turn = time / 17.0 + k * 0.5;
            int s = seed + 5 * k + 13 * (int) Math.floor(turn);
            double t = turn - Math.floor(turn);
            double side = size * (MaguArt.rand(s, 1) - 0.5);
            double py = y + size * (0.9 + 2.4 * t);
            double r = Math.min(size * (0.22 + 0.42 * t) * smooth(t * 5.0), 0.09 * Math.sqrt(x * x + py * py + z * z));
            MeigoArt.smoke(sink, x + side, py, z + side * 0.5, r, t, 0.8 * lit, time, s);
        }
        // drops of it falling off underneath
        for (int k = 0; k < 2; k++) {
            double turn = time / 8.0 + k * 0.5;
            int s = seed + 7 * k + 19 * (int) Math.floor(turn);
            double t = turn - Math.floor(turn);
            double on = 0.5 + 0.6 * MaguArt.rand(s, 1);
            MaguArt.melt(sink, ex + (x - ex) * on, ey + (y - ey) * on - size * 0.5 - 1.3 * t * t, ez + (z - ez) * on, size * 0.17 * lit * Math.min(1.0, t * 6.0) * (1.0 - 0.5 * t), 0.0, -1.0, 0.0, 0.8 * t, 0.9 - 0.4 * t,
                time, s);
        }
    }
}
