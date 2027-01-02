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
 * The three scenes of the stolen tremor, beat by beat (pure: server/TremorTheft and server/TremorMoves run them, client/yami/TremorFilm films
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
 *
 * <p>World's End: whoever ends it stands at the origin and looks along +z. They go down on their knees ({@link #END_LEAPS}), up over everything
 * ({@link #END_TOP}), over in the air, slowly, while the sky cracks round their fist ({@link #END_DROPS}), and down with it, head first; the fist
 * meets the air high over the land ({@link #END_STRIKES}) and is pressed into it, notch after notch ({@link #PRESSES}), until the whole sky comes
 * down ({@link #END_BREAKS}); and they drift down after it as if they weighed nothing ({@link #END_FLOATS}), onto their feet ({@link #END_LANDS}).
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

    // ------------------------------------------------------------------------------------------------------ World's End

    /** Off the ground; at the top of it; down, head first; the fist into the air; the sky gives; drifting down; on their feet; upright; and over. */
    public static final int END_LEAPS = 12;
    public static final int END_TOP = 38;
    public static final int END_DROPS = 88;
    public static final int END_STRIKES = 118;
    public static final int END_BREAKS = 158;
    public static final int END_FLOATS = 178;
    public static final int END_LANDS = 298;
    public static final int END_STANDS = 308;
    public static final int END_OVER = 322;
    /** How high they go, and how high over the ground the fist meets the air, both less under a roof. */
    public static final double END_HIGH = 100.0;
    public static final double END_MEETS = 36.0;
    /** When the quake is on the fist up there, and when the sky begins to crack round it. */
    public static final int END_TAKES = 44;
    public static final int END_CRACKS = 54;
    /** How much they sink as they turn over at the top: a body in the air is never quite still. */
    private static final double FLOATS = 1.2;
    /** How far ahead the place may be (from a deck: far enough to clear it), how far under or over where they stood, and the least room over them it is done in. */
    public static final double END_FAR = 26.0;
    public static final double END_CLEARS = 44.0;
    public static final double END_DEEP = 28.0;
    public static final double END_LEAST = 12.0;
    /** How long after the sky gives it reaches the ground. */
    public static final int END_FLIES = 7;
    /** The notches the fist is pressed into the air by, in ticks from when it met it, and how deep each is. */
    public static final int[] PRESSES = {0, 10, 19, 27, 33, 37};
    private static final double NOTCH = 0.45;
    /** How far the blow throws them back up as the sky gives. */
    private static final double THROWN_UP = 3.0;
    /** The last of the press, in which whoever is under it is held still. */
    public static final int END_HOLDS = 14;
    /** How far from the middle of it they come down at the least. */
    public static final double END_RIM = TremorClock.END_SIZE + 4.0;

    /** How high over the place it falls on the fist meets the air, with {@code room} over that. */
    public static double meets(double room) {
        return Math.min(END_MEETS, Math.max(0.0, room) * 0.45);
    }

    /** How much of the press is done {@code t} ticks in (0 to 1): a notch at a time. */
    public static double notched(double t) {
        double done = 0.0;
        for (int at : PRESSES) {
            double k = Math.max(0.0, Math.min(1.0, (t - END_STRIKES - at) / 3.0));
            done += k * (2.0 - k);
        }
        return done / PRESSES.length;
    }

    /** How deep the press goes, with the fist met {@code meets} over the ground. */
    public static double depth(double meets) {
        return Math.min(NOTCH * PRESSES.length, meets * 0.2);
    }

    /** How far down the drift is {@code k} (0 to 1) of its time in: it begins gently, and ends more gently still. */
    private static double drifts(double k) {
        double in = 0.14;
        double out = 0.24;
        double whole = 1.0 - (in + out) * 0.5;
        if (k < in) {
            return k * k / (2.0 * in) / whole;
        }
        double late = Math.max(0.0, k - 1.0 + out);
        return (k - in * 0.5 - late * late / (2.0 * out)) / whole;
    }

    /**
     * Where the feet of whoever ends the world are {@code t} ticks in, in the scene's own frame (they set out from its origin): up to {@code high}
     * over the place {@code far} ahead it falls on, whose ground lies {@code deep} above the origin's, turned over there, and down to where the fist
     * meets the air; thrown back a little as it gives; and drifting from there down to {@code home} (x, y, z of the same frame; null while nobody
     * knows it: they hang there).
     */
    public static void fallen(double t, double far, double high, double deep, double[] home, double[] out) {
        double up = Math.max(0.0, Math.min(1.0, (t - END_LEAPS) / (END_TOP - END_LEAPS)));
        up = up * (2.0 - up);
        double over = meets(high - deep);
        double top = high - Math.min(FLOATS, high * 0.1) * smooth((t - END_TOP) / (END_DROPS - END_TOP)) + (t < END_TOP || t >= END_DROPS ? 0.0 : TremorClock.bobs(t - END_TOP));
        out[0] = 0.0;
        out[2] = far * up;
        if (t < END_TOP) {
            out[1] = high * up;
        } else if (t < END_STRIKES) {
            double k = Math.max(0.0, (t - END_DROPS) / (END_STRIKES - END_DROPS));
            out[1] = mix(top, deep + over, k * k);
        } else {
            double back = Math.max(0.0, Math.min(1.0, (t - END_BREAKS) / (END_FLOATS - END_BREAKS)));
            out[1] = deep + over - depth(over) * notched(t) + Math.min(THROWN_UP, over * 0.15) * back * (2.0 - back);
            if (t > END_FLOATS && home != null) {
                double k = Math.min(1.0, (t - END_FLOATS) / (END_LANDS - END_FLOATS));
                double aside = smooth(k * 1.25); // (over the spot a little before they are down on it)
                out[0] = home[0] * aside + 0.8 * Math.sin((t - END_FLOATS) * 0.085) * smooth(k * 5.0) * smooth((1.0 - k) * 2.5);
                out[2] = mix(far, home[2], aside);
                out[1] = mix(out[1], home[1], drifts(k));
            }
        }
    }

    /** How far the cracks have run from the fist to the horizon (0 to 1): slowly as they turn over, farther as they fall, and all the way notch by notch. */
    public static double cracked(double t) {
        return 0.26 * smooth((t - END_CRACKS) / (END_DROPS - END_CRACKS)) + 0.30 * Math.pow(smooth((t - END_DROPS) / (END_STRIKES - END_DROPS)), 0.8) + 0.44 * notched(t);
    }

    /** How big the quake on the fist is, of {@link TremorClock#ROUND}: taken up there, and gone into the air with the blow. */
    public static double taken(double t) {
        return TremorClock.ROUND * Math.max(0.0, Math.min(1.0, Math.min((t - END_TAKES) / 6.0, (END_STRIKES - 0.6 - t) / 1.6)));
    }

    public static double endShake(double t) {
        if (t < END_LEAPS) {
            return 0.12 + 0.35 * smooth(t / END_LEAPS);
        }
        if (t < END_TOP) {
            return 1.9 * Math.max(0.0, 1.0 - (t - END_LEAPS) / 12.0);
        }
        if (t < END_STRIKES) {
            return t < END_DROPS ? 0.10 * cracked(t) : 0.15 + 0.75 * smooth((t - END_DROPS) / (END_STRIKES - END_DROPS));
        }
        if (t < END_BREAKS) { // a jolt with every notch, and harder to hold between them
            double jolt = 0.0;
            for (int i = 0; i < PRESSES.length; i++) {
                double since = t - END_STRIKES - PRESSES[i];
                jolt = since < 0.0 ? jolt : Math.max(jolt, (1.5 + 0.22 * i) * Math.max(0.0, 1.0 - since / 6.0));
            }
            return Math.max(jolt, 0.15 + 0.65 * (t - END_STRIKES) / (END_BREAKS - END_STRIKES));
        }
        return 3.6 * Math.max(0.0, 1.0 - (t - END_BREAKS) / 34.0);
    }

    /**
     * As {@link #theft}: the crouch, past the camera and away over the land, the slow turn with the sky cracking behind it, the eyes, over and
     * down, round them as they fall, from under the place in the air as the fist comes at it, close and closer as it is pressed in, from a long way off
     * as all of it comes down, then what it has done to the land ({@link #damage}) until they stand.
     * {@code body}: where they are now, in the scene's frame; the place it falls on, and where they come down, as in {@link #fallen}.
     */
    public static void end(double t, double[] body, double far, double high, double deep, double[] home, double[] out) {
        double x = body[0];
        double y = body[1];
        double z = body[2];
        double met = deep + meets(high - deep);
        if (t < END_LEAPS + 5) { // low before them: down into it, and gone over one's head
            double k = smooth(t / END_LEAPS);
            double after = smooth((t - END_LEAPS) / 5.0);
            double ground = t < END_LEAPS ? y : 0.0;
            double fromX = t < END_LEAPS ? x : 0.0;
            double fromZ = t < END_LEAPS ? z : 0.0;
            shot(out, new double[] {fromX + 1.7, ground + 0.55, fromZ + 2.9, x, ground + 1.05, fromZ, 54.0}, new double[] {fromX + 1.35, ground + 0.4, fromZ + 2.35, x, ground + 0.85, fromZ, 50.0}, k);
            out[1] = mix(out[1], 3.4, after);
            out[2] = mix(out[2], 4.6, after);
            out[4] = mix(out[4], y + 1.0, after);
            out[5] = mix(out[5], z, after);
            out[6] = mix(out[6], 78.0, after);
        } else if (t < END_TOP + 2) { // over them as they come up, the land falling away beneath
            double k = smooth((t - END_LEAPS - 5.0) / (END_TOP - END_LEAPS - 3.0));
            shot(out, new double[] {x + 1.7, y + 4.9, z + 2.1, x, y + 0.6, z, 72.0}, new double[] {x + 2.3, y + 2.2, z + 2.9, x, y + 0.9, z, 58.0}, k);
        } else if (t < END_TOP + 20) { // beside them: over they go, slowly, with the sky behind
            double k = smooth((t - END_TOP - 2.0) / 18.0);
            shot(out, new double[] {x + 4.3, y - 0.2, z + 1.6, x, y + 0.9, z, 50.0}, new double[] {x + 3.3, y - 1.2, z + 2.7, x, y + 0.9, z + 0.3, 46.0}, k);
        } else if (t < END_DROPS - 12) { // from right under: the eyes on the land, and the cracks going out behind the head
            double k = smooth((t - END_TOP - 20.0) / (END_DROPS - END_TOP - 32.0));
            shot(out, new double[] {x + 0.5, y - 1.9, z + 2.2, x, y + 0.75, z + 1.0, 52.0}, new double[] {x + 0.3, y - 1.15, z + 1.75, x, y + 0.72, z + 1.1, 44.0}, k);
        } else if (t < END_STRIKES - 9) { // round them, and down with them
            double k = (t - END_DROPS + 12.0) / (END_STRIKES - END_DROPS + 3.0);
            double a = mix(2.5, 5.9, smooth(k));
            double r = mix(3.5, 4.5, k);
            shot(out, new double[] {x + Math.sin(a) * r, y + mix(2.9, 1.9, k), z + Math.cos(a) * r, x, y + 0.7, z, 62.0},
                new double[] {x + Math.sin(a) * r, y + mix(2.9, 1.9, k), z + Math.cos(a) * r, x, y + 0.5, z, 74.0}, k);
        } else if (t < END_STRIKES) { // from under the place in the air: they come down out of the broken sky at it
            double k = smooth((t - END_STRIKES + 9.0) / 9.0);
            double under = Math.max(deep + 1.5, met - 9.0);
            shot(out, new double[] {3.4, under, far + 5.4, x, y + 0.7, z, 66.0}, new double[] {3.6, under + 0.3, far + 5.9, x, y + 0.5, z, 62.0}, k);
        } else if (t < END_STRIKES + 11) { // close, over the cracked air as over a floor: the fist goes in
            double k = (t - END_STRIKES) / 11.0;
            shot(out, new double[] {x + 4.0, y + 0.9, z - 3.6, x, y + 0.2, z, 60.0}, new double[] {x + 4.9, y + 1.3, z - 4.3, x, y + 0.2, z, 60.0}, k);
        } else if (t < END_STRIKES + 27) { // closer, round before the face: all of them goes into it
            double k = (t - END_STRIKES - 11.0) / 16.0;
            double a = Math.PI + mix(-0.95, 0.30, smooth(k)); // (head down, they look back the way they came)
            shot(out, new double[] {x + Math.sin(a) * 3.3, y + 0.35, z + Math.cos(a) * 3.3, x, y + 0.2, z, 56.0}, new double[] {x + Math.sin(a) * 2.8, y + 0.1, z + Math.cos(a) * 2.8, x, y + 0.15, z, 52.0}, k);
        } else if (t < END_BREAKS) { // from a long way off: one fist, and the whole of the sky
            double k = smooth((t - END_STRIKES - 27.0) / (END_BREAKS - END_STRIKES - 27.0));
            double off = wide(met);
            double low = Math.max(4.0, (met - deep) * 0.30);
            shot(out, new double[] {-27.0 * off, deep + low, far - 24.0 * off, 0.0, deep + (met - deep) * 0.86, far, 78.0},
                new double[] {-25.0 * off, deep + low, far - 22.0 * off, 0.0, deep + (met - deep) * 0.90, far, 74.0}, k);
        } else if (t < END_LANDS) {
            damage(t, met, far, deep, home, out);
        } else { // on their feet: over their shoulder onto what they have done, and home behind their eyes
            double k = smooth((t - END_LANDS) / (END_OVER - END_LANDS - 3.0));
            shot(out, new double[] {x + 2.6, y + 4.4, z - 5.6, x + 0.3, y + 0.9, z + 3.0, 66.0}, new double[] {x, y + 1.62, z - 4.0, x, y + 1.62, z, 70.0}, k);
        }
    }

    /** When the shots of what the blow has done follow one another: from above, low over its edge, and up off all of it. */
    private static final int END_ABOVE = 180;
    private static final int END_EDGE = 222;
    private static final int END_WHOLE = 260;

    /** How far off the camera stands for a fist that meets the air at {@code met}: all the way in the open, closer under a roof. */
    private static double wide(double met) {
        return Math.min(1.0, 0.35 + met / 48.0);
    }

    /**
     * From the blow to the landing the camera is on what the blow does and never on them: down with it out of the sky into the land, from right above
     * into the hole, round it low over its broken edge, and up off the whole of it. It stands so about the way to {@code home}, where they drift
     * down, that they are over it or behind it.
     */
    private static void damage(double t, double met, double far, double deep, double[] home, double[] out) {
        double off = wide(met);
        double tall = Math.min(1.0, (met - deep) / END_MEETS);
        if (t < END_ABOVE) { // the sky comes down, and the look with it, to where it strikes
            double falls = smooth((t - END_BREAKS) / (END_FLIES + 2.0));
            double back = smooth((t - END_BREAKS) / (END_ABOVE - END_BREAKS));
            double low = Math.max(4.0, (met - deep) * 0.30);
            shot(out, new double[] {-25.0 * off, deep + low, far - 22.0 * off, 0.0, deep + (met - deep) * 0.90, far, 74.0},
                new double[] {-29.0 * off, deep + low * 1.5, far - 25.0 * off, 0.0, deep + 1.0, far, 72.0}, falls);
            out[0] = mix(-25.0, -29.0, back) * off;
            out[1] = deep + low * mix(1.0, 1.5, back);
            out[2] = far - mix(22.0, 25.0, back) * off;
            return;
        }
        double way = home == null || Math.hypot(home[0], home[2] - far) < 1.0 ? Math.PI : Math.atan2(home[0], home[2] - far);
        if (t < END_EDGE) { // from above, closing in and round
            double k = smooth((t - END_ABOVE) / (END_EDGE - END_ABOVE));
            round(out, way + Math.PI + mix(0.55, -0.35, k), mix(17.0, 11.0, k) * off, deep + mix(31.0, 21.0, k) * tall, deep - 1.0, far, mix(70.0, 66.0, k));
        } else if (t < END_WHOLE) { // along its edge, over the broken land and into the hole
            double k = (t - END_EDGE) / (double) (END_WHOLE - END_EDGE);
            round(out, way + mix(2.05, 1.15, k), mix(21.0, 23.5, k) * off, deep + Math.max(4.0, mix(8.0, 9.5, k) * tall), deep - 2.5, far, 68.0);
        } else { // and up off all of it
            double k = smooth((t - END_WHOLE) / (END_LANDS - END_WHOLE));
            round(out, way + mix(0.95, 0.35, k), mix(9.0, 16.0, k) * off, deep + mix(9.0, 30.0, k) * tall, deep - 2.0, far, mix(72.0, 66.0, k));
        }
    }

    /** From {@code off} blocks out of the middle of the place, the way {@code a} turns from straight on, at the height {@code y}, down to {@code to}. */
    private static void round(double[] out, double a, double off, double y, double to, double far, double fov) {
        out[0] = Math.sin(a) * off;
        out[1] = y;
        out[2] = far + Math.cos(a) * off;
        out[3] = 0.0;
        out[4] = to;
        out[5] = far;
        out[6] = fov;
    }
}
