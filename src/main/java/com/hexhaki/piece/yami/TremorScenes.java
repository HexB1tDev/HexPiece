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
package com.hexhaki.piece.yami;

/**
 * The two scenes of the stolen tremor, beat by beat (pure: server/TremorTheft and server/TremorMoves run them, client/yami/TremorFilm films
 * them, the previews draw them). A scene's own frame: x, y, z blocks from its place, as the world's are for whoever looks along +z there
 * ({@link #turned}); times in ticks.
 *
 * <p>The theft: the one who fell stands, dead on their feet, at the origin and faces +z. The thief comes up out of the dark before them
 * ({@link #THIEF}), throws a cloth over the two of them ({@link #THROW}) and goes in under it; something fights beneath it ({@link #BEATS});
 * it goes still; it is thrown off ({@link #OFF}), and there the thief stands with their back to the robbed, a hand out to each side, the
 * darkness in one and the quake in the other, laughing ({@link #LAUGH}); and behind them the other falls ({@link #DIES}).
 *
 * <p>The full charge: the one who strikes stands at the origin and looks along +z. The quake is pressed small in the fist, the eyes light
 * ({@link #FACE}), the fist goes out ({@link #PUNCH}); the whole air is cracked from the ground to the sky and nothing moves; and it breaks
 * ({@link #BREAK}).
 */
public final class TremorScenes {
    private TremorScenes() {
    }

    static double smooth(double x) {
        double u = Math.max(0.0, Math.min(1.0, x));
        return u * u * (3.0 - 2.0 * u);
    }

    static double mix(double a, double b, double k) {
        return a + (b - a) * k;
    }

    /** A place of a scene turned {@code yaw} degrees (the game's), off the scene's own: {x, y, z} into {@code out}. */
    public static void turned(double yaw, double x, double y, double z, double[] out) {
        double a = Math.toRadians(yaw);
        out[0] = x * Math.cos(a) - z * Math.sin(a);
        out[1] = y;
        out[2] = x * Math.sin(a) + z * Math.cos(a);
    }

    // ------------------------------------------------------------------------------------------------------ the theft

    public static final int THROW = 20;
    /** Everything of the two is under it from here to {@link #OFF}. */
    public static final int COVERED = 47;
    /** When something strikes the cloth from beneath, each harder than the one before. */
    public static final int[] BEATS = {62, 78, 93, 104};
    public static final int STILL = 110;
    public static final int OFF = 124;
    public static final int LAUGH = 144;
    /** Both hands close: what is in them is gone. */
    public static final int CLOSES = 188;
    public static final int DIES = 198;
    public static final int OVER = 224;
    /** How far before the robbed one the thief comes up, and stands at the end. */
    public static final double THIEF = 2.0;
    public static final double STANDS = 1.35;

    /** How far before the robbed one the thief is {@code t} ticks in. */
    public static double thief(double t) {
        return t < OFF - 20 ? mix(THIEF, 0.95, smooth((t - 27.0) / 18.0)) : mix(0.95, STANDS, smooth((t - OFF + 20.0) / 14.0));
    }

    /** Which way the thief faces, off the robbed one's: to them, until they have turned round beneath the cloth. */
    public static double facing(double t) {
        return t < OFF - 16 ? 180.0 : 0.0;
    }

    public static boolean covered(double t) {
        return t >= COVERED && t < OFF;
    }

    /** How dark it has grown round the scene. */
    public static double dusk(double t) {
        return 0.62 * smooth(t / 16.0) * (1.0 - smooth((t - DIES - 4.0) / (OVER - DIES - 6.0)));
    }

    /** How much light is under the cloth, and breaks out at its hem. */
    public static double light(double t) {
        double light = 0.0;
        for (int i = 0; i < BEATS.length; i++) {
            double since = t - BEATS[i];
            light = Math.max(light, since < -2.0 || since > 12.0 ? 0.0 : (0.6 + 0.4 * i / (BEATS.length - 1.0)) * (since < 0.0 ? 1.0 + since * 0.5 : Math.pow(1.0 - since / 12.0, 1.6)));
        }
        return light;
    }

    /** How much of what is in their hands, and stands beside them, there is. */
    public static double shown(double t) {
        return smooth((t - OFF) / 8.0) * (1.0 - smooth((t - CLOSES) / 8.0));
    }

    /** How hard the view shakes (degrees). */
    public static double shake(double t) {
        double most = t >= OFF && t < OFF + 16 ? 1.3 * (1.0 - (t - OFF) / 16.0) : 0.0;
        for (int i = 0; i < BEATS.length; i++) {
            double since = t - BEATS[i];
            most = since >= 0.0 && since < 9.0 ? Math.max(most, (0.35 + 0.2 * i) * (1.0 - since / 9.0)) : most;
        }
        return most;
    }

    private static void shot(double[] out, double[] a, double[] b, double k) {
        for (int i = 0; i < 7; i++) {
            out[i] = mix(a[i], b[i], k);
        }
    }

    /** Where it is filmed from, what is looked at and how wide (degrees), into {@code out}. */
    public static void theft(double t, double[] out) {
        if (t < 15.0) { // over the shoulder of the one who fell: something comes up before them
            shot(out, new double[] {1.25, 1.55, -2.3, -0.25, 1.15, 2.0, 56.0}, new double[] {1.05, 1.62, -1.9, -0.2, 1.4, 2.0, 52.0}, smooth(t / 15.0));
        } else if (t < COVERED + 6.0) { // from the side: the cloth goes over the two of them
            shot(out, new double[] {-5.0, 1.3, 2.8, 0.0, 1.75, 0.9, 56.0}, new double[] {-4.5, 1.1, 2.6, 0.0, 1.2, 0.6, 52.0}, smooth((t - 15.0) / 38.0));
        } else if (t < STILL + 2.0) { // close and low: what goes on beneath it
            shot(out, new double[] {3.9, 0.75, 3.1, 0.0, 0.95, 0.5, 50.0}, new double[] {3.0, 0.6, 2.9, 0.0, 1.05, 0.5, 47.0}, (t - COVERED - 6.0) / (STILL - COVERED - 4.0));
        } else if (t < 184.0) { // from before them, low: it lies still, it is off, and there they stand
            double k = smooth((t - OFF - 4.0) / 44.0);
            shot(out, new double[] {0.0, 0.85, 5.9, 0.0, 1.2, 0.8, 50.0}, new double[] {0.0, 0.95, 4.55, 0.0, 1.5, 1.2, 49.0}, k);
        } else { // wider, to the side: the other falls behind them
            shot(out, new double[] {3.5, 1.05, 3.5, -0.1, 1.2, 0.6, 50.0}, new double[] {3.8, 1.15, 3.7, -0.1, 1.05, 0.5, 50.0}, smooth((t - 184.0) / 40.0));
        }
    }

    // ------------------------------------------------------------------------------------------------------ the full charge

    public static final int FACE = 18;
    public static final int WIND = 36;
    public static final int PUNCH = 42;
    public static final int BREAK = 57;
    public static final int RUIN_HOME = 84;
    public static final int RUIN_OVER = 94;
    /** How wide the air is cracked, how far the break of it goes, how wide that is, and how fast. */
    public static final double CRACKED = 13.0;
    public static final double RUIN_REACH = 60.0;
    public static final double RUIN_WIDE = 13.0;
    public static final double RUIN_SPEED = 4.0;

    /** The quake in the fist: pressed smaller and smaller. */
    public static double pressed(double t) {
        return mix(TremorClock.ROUND, 0.19, smooth(t / FACE)) + 0.004 * Math.sin(t * 2.4);
    }

    /** When the ground heaves again after the break, and again. */
    public static final int[] AFTER = {10, 20};

    public static double ruinShake(double t) {
        if (t < BREAK) {
            return t < PUNCH ? 0.18 + 0.5 * smooth((t - FACE) / 20.0) : t < PUNCH + 4 ? 1.8 : 0.10;
        }
        double out = 3.8 * Math.max(0.0, 1.0 - (t - BREAK) / 26.0);
        for (int after : AFTER) {
            double since = t - BREAK - after;
            out += since < 0.0 ? 0.0 : 2.0 * Math.max(0.0, 1.0 - since / 10.0);
        }
        return out;
    }

    /** As {@link #theft}: the fist, the face, the blow, the break. */
    public static void ruin(double t, double[] out) {
        if (t < FACE) {
            shot(out, new double[] {3.3, 1.2, -0.9, 0.4, 1.55, 0.05, 50.0}, new double[] {2.5, 1.45, -1.3, 0.4, 1.58, 0.0, 46.0}, smooth(t / FACE));
        } else if (t < WIND) {
            shot(out, new double[] {0.2, 1.25, 2.5, 0.12, 1.55, 0.0, 44.0}, new double[] {0.1, 1.45, 1.85, 0.12, 1.6, 0.0, 40.0}, smooth((t - FACE) / (WIND - FACE)));
        } else if (t < BREAK) {
            shot(out, new double[] {-5.6, 1.5, -5.4, 0.2, 2.5, 2.6, 66.0}, new double[] {-5.2, 1.35, -5.0, 0.2, 2.9, 2.6, 66.0}, smooth((t - WIND) / (BREAK - WIND)));
        } else {
            shot(out, new double[] {-5.0, 1.3, -5.2, 0.6, 4.6, 9.0, 80.0}, new double[] {-7.6, 4.6, -8.6, 0.0, 4.6, 14.0, 74.0}, smooth((t - BREAK) / (RUIN_OVER - BREAK)));
        }
    }
}
