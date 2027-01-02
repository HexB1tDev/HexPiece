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
 * The numbers of the tremor stolen by the Yami Yami no Mi's eater (server/Tremor and its kin run it, client/yami/TremorFx and TremorFilm show
 * it, tools/tremor_anims.py keeps the same beats): the effect messages' kinds (S2CUoFx, 1140 to 1169), times in ticks, lengths in blocks. Pure.
 */
public final class TremorClock {
    private TremorClock() {
    }

    // ------------------------------------------------------------------------------------------------------ what the clients are told

    public static final int FX = 1140;
    /** The quake gathers on the user's left fist, for ticks until it is full; and is off it. */
    public static final int CHARGE = 1140;
    public static final int CHARGE_OFF = 1141;
    /** The air cracks at x, y, z across a, size how wide, ticks how long it holds before it flies to pieces, id its seed. */
    public static final int SHATTER = 1142;
    /** A shock out of x, y, z along a, size how far, b its speed and its width, id its seed. */
    public static final int SHOCK = 1143;
    /** Somebody hauled in by the dark hand: id the body, ticks until the quake on the other fist is at its most; and let go of. */
    public static final int HAUL = 1144;
    public static final int HAUL_OFF = 1145;
    /** The left fist drawn back over the shoulder, ticks until it is full; and let go of with nothing done. */
    public static final int WIND = 1146;
    public static final int WIND_OFF = 1147;
    /** The ground broken from x, y, z on along a ({@link TremorBend}): size how far, b how wide to either side (radians), how deep, and how fast its front is; id its seed. */
    public static final int REND = 1148;
    /** World's End: the user goes up from x, y, z, size how high, ticks it hangs there at most; strikes, for ticks until it lands on a; it has landed at x, y, z, a the fist from there, size the radius; and over. */
    public static final int RISE = 1149;
    public static final int SMITE = 1150;
    public static final int END = 1151;
    public static final int RISE_OFF = 1152;
    /** The scene of the full charge: the user at x, y, z, a its way, id its seed; who else is in it: id the body; and over. */
    public static final int RUIN = 1153;
    public static final int RUIN_IN = 1154;
    public static final int RUIN_OFF = 1155;
    /** The scene of the theft: the thief the user, id the one robbed, x, y, z the place, a the way the robbed one faces, ticks gone; and over. */
    public static final int THEFT = 1156;
    public static final int THEFT_OFF = 1157;
    /** A star of cracks out of a fist at x, y, z thrown along a, size to its points, id its seed. */
    public static final int STAR = 1158;
    public static final int LAST = 1169;

    // ------------------------------------------------------------------------------------------------------ the use button: Black Quake

    /** Held this long it is full, and the blow is a scene of its own. */
    public static final int FULL = 140;
    /** On which tick of its clip the fist meets the air, and how long the cracks of a charged blow hold before they fly. */
    public static final int HITS = 3;
    public static final int HOLDS = 4;
    /** On which tick of the wind-up the open palm shuts on the quake. */
    public static final double CLENCHED = 5.5;
    public static final double JAB_REACH = 10.0;
    public static final double JAB_SIZE = 1.9;
    /** How far before the eye the air breaks. */
    public static final double AHEAD = 1.9;
    public static final double SPEED = 3.0;

    /** In the air whoever holds it hangs: how fast they sink (blocks a tick), and how long into the blow they still do. */
    public static final double SINKS = 0.05;
    public static final double HANGS = 10.0;

    /** How fast somebody hanging in the air with it goes, who went at {@code vy} up or down: a fall is caught within a few ticks. */
    public static double sinks(double vy) {
        return vy > 0.0 ? vy : Math.min(-SINKS, vy * 0.55 + SINKS);
    }

    /**
     * How far off their place somebody held in the air is, {@code t} ticks in: a step down every second, and slowly up again. A server sends
     * away whoever it sees hang still in the air for four seconds.
     */
    public static double bobs(double t) {
        return -SINKS * (1.0 - (t % 20.0) / 19.0);
    }

    /** The name {@code clip} of a move in the air has on the ground. */
    public static String grounded(String clip) {
        return clip.replace("_sky_down", "_blow").replace("_sky_", "_");
    }

    public static double charge(double held) {
        return Math.max(0.0, Math.min(1.0, held / FULL));
    }

    /** How far down the arm (0 the shoulder, 1 the knuckles) the bubble's middle is: in the middle of the fist. */
    public static final double FIST = 0.87;
    /** The biggest it ever is, from its middle to its glass: closed round the fist, and short of the elbow. What grows is what is in it. */
    public static final double ROUND = 0.22;

    /** The bubble's radius on the fist. */
    public static double bubble(double charge) {
        return ROUND - 0.03 * (1.0 - charge);
    }

    /** The same on the fist that waits for whoever the other hand drags in, {@code cracked} 0 to 1 of the way to bursting. */
    public static double waits(double cracked) {
        return ROUND - 0.03 * (1.0 - cracked);
    }

    /** In the scene of the theft; and with nothing to do. */
    public static final double OWNED = ROUND;
    public static final double IDLE = 0.20;

    public static double reach(double charge) {
        return 14.0 + 16.0 * charge;
    }

    public static double size(double charge) {
        return 2.5 + 3.0 * charge;
    }

    /** How wide the shock of it is. */
    public static double wide(double charge) {
        return 3.2 + 3.8 * charge;
    }

    // ------------------------------------------------------------------------------------------------------ C: Void Breaker

    public static final double BREAKS_FROM = 30.0;
    public static final double DRAG = 2.4;
    /** How long they may be held by the neck there (where: {@link YamiClock#ARM}), and how long until the quake on the fist is at its most. */
    public static final int BREAK_MOST = 40;
    public static final int BREAK_FULL = 26;
    public static final double THROWN = 3.0;

    // ------------------------------------------------------------------------------------------------------ X: Earthrender

    /** The soonest it can be let go, how long it may be held, and how long until it is full; on which tick of its clip the fist lands. */
    public static final int WIND_LEAST = 7;
    public static final int WIND_MOST = 60;
    public static final int WIND_FULL = 36;
    public static final int RENDS = 4;
    /** How far the ground goes up, tapped and full; how wide to either side (radians); how tall; and how long the far end is after the near one. */
    public static final double REND_LEAST = 13.0;
    public static final double REND_MOST = 27.0;
    public static final double REND_SPREAD = 0.56;
    /** How many ticks after the near end of it the far one breaks. */
    public static final double REND_OVER = 6.0;

    public static double rend(double charge) {
        return REND_LEAST + (REND_MOST - REND_LEAST) * charge;
    }

    /** How high whoever stands on it goes up with it, and is struck. */
    public static double tall(double charge) {
        return 3.6 + 2.6 * charge;
    }

    /** Where the fist meets the air, beside the hip it is thrown past: ahead of the feet, to the left and up. */
    public static final double REND_AHEAD = 1.0;
    public static final double REND_LEFT = 0.75;
    public static final double REND_UP = 1.05;

    // ------------------------------------------------------------------------------------------------------ B: World's End

    /** How long it goes up and how high; how long it hangs there at the least and at the most; on which tick of its clip the fist meets the air, and how long it is from there to the ground. */
    public static final int LEAPS = 14;
    public static final double HIGH = 21.0;
    public static final int HANG_LEAST = 12;
    public static final int HANG_MOST = 50;
    public static final int SMITES = 4;
    public static final int FLIES = 5;
    /** How long whoever struck it stays up there, and how long they are borne down after it. */
    public static final int STAYS = 22;
    public static final int BORNE = 110;
    /** How far from under it the place it lands on may be, how wide the end of everything is, and the air that breaks up there. */
    public static final double FALLS_ON = 34.0;
    public static final double END_SIZE = 20.0;
    public static final double END_AIR = 7.5;
    /** How far under it nobody keeps their feet as it hangs there. */
    public static final double SHAKES = 28.0;

    /** How high the user is {@code t} ticks into going up, of {@code high}. */
    public static double leap(double t, double high) {
        double k = Math.max(0.0, Math.min(1.0, t / LEAPS));
        return high * (1.0 - (1.0 - k) * (1.0 - k) * (1.0 - k));
    }

    /** How much of the quake there is on the fist {@code t} ticks after the leap began. */
    public static double sphere(double t) {
        double k = Math.max(0.0, Math.min(1.0, t / (LEAPS + 26.0)));
        return ROUND - 0.03 * (1.0 - k * k * (3.0 - 2.0 * k));
    }

    // ------------------------------------------------------------------------------------------------------ with nothing to do

    /** The idle's clip: how long it is, when both hands are up, from where it goes round, and when they laugh. */
    public static final int IDLES = 180;
    public static final int IDLE_UP = 12;
    public static final int IDLE_LAUGHS = 110;

    /** How far into its clip the idle is {@code t} ticks after it began: on, and round and round from where the hands are up, as the clip itself loops. */
    public static double idle(double t) {
        return t < IDLES + 1 ? t : IDLE_UP + (t - IDLES - 1) % (IDLES - IDLE_UP + 1);
    }

    // ------------------------------------------------------------------------------------------------------ the ground under it

    /** What each blow does to the ground before it, along the flat ({@code dx}, {@code dz}): a tap; the blow let go at {@code charge}; the full charge; Earthrender; what jumps round
     *  the feet before the full charge; and World's End, all round. */
    public static TremorBend.Blow jabbed(double dx, double dz, int seed) {
        return new TremorBend.Blow(dx, dz, JAB_REACH, 0.52, 1.5, SPEED, seed);
    }

    public static TremorBend.Blow struck(double dx, double dz, double charge, int seed) {
        return new TremorBend.Blow(dx, dz, 11.0 + 15.0 * charge, 0.46, 2.1 + 2.3 * charge, SPEED, seed);
    }

    public static TremorBend.Blow ruined(double dx, double dz, int seed) {
        return new TremorBend.Blow(dx, dz, 46.0, 0.44, 6.4, TremorScenes.RUIN_SPEED, seed);
    }

    public static TremorBend.Blow rent(double dx, double dz, double charge, int seed) {
        return new TremorBend.Blow(dx, dz, rend(charge), REND_SPREAD, 3.0 + 2.2 * charge, rend(charge) / REND_OVER, seed);
    }

    /** The ground round the feet of whoever holds the quake nearly full: it only jumps. */
    public static TremorBend.Blow shaken(double charge, int seed) {
        return new TremorBend.Blow(0.0, 1.0, 4.5 + 3.5 * charge, Math.PI, 0.3 + 0.7 * charge, 2.5, seed);
    }

    public static TremorBend.Blow ended(double grown, int seed) {
        return new TremorBend.Blow(0.0, 1.0, END_SIZE, Math.PI, 6.0 + 1.5 * grown, 2.5, seed);
    }
}
