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
package com.hexhaki.piece.lucci;

/**
 * The awakened leopard's own kit (6.3.0, HexB1tDev's clips in input/neko_v3), pure numbers and paths for server/LucciMoves and the
 * tests. M1 Six Styles: a chain of five blows (the last one launching); X Finger Pistol held: a barrage of finger jabs that drags
 * whoever it catches along, let go into a heavy finishing thrust; C Sonic Kick: one kick throws a bolt of compressed air that bursts on
 * the first body or wall it meets; V Infinity Drive: on a foe in sight, a dash in, a barrage, blows from every side and a slam that
 * throws it away; B Heaven's Demise (the ultimate): on a foe in sight, the foe thrown up, struck from every side by a Sky Walk climbing
 * round it, then driven down into the ground from the top of the sky. Through Infinity Drive and Heaven's Demise the one caught can
 * neither move nor use a power (server/Pins). Every timing below is a tick of HexB1tDev's own clips (LucciForm's AWAKENED_SECONDS).
 */
public final class AwakenedRules {
    private AwakenedRules() {
    }

    // ------------------------------------------------------------------------------------------------------ cooldowns (ticks)

    public static final int PISTOL_COOL = 240;
    public static final int SONIC_COOL = 180;
    public static final int DRIVE_COOL = 600;
    /** The ultimate's: two minutes. */
    public static final int DEMISE_COOL = 2400;
    /** The rest after the chain's fifth blow before a new chain. */
    public static final int SIX_REST = 12;

    // ------------------------------------------------------------------------------------------------------ M1: Six Styles

    /**
     * The chain's five clips (LucciForm.M1_1 on) land at these ticks of each (the striking hand at its furthest out, read off the clips)
     * and end at these.
     */
    public static final int[] SIX_AT = {4, 4, 5, 5, 6};
    public static final int[] SIX_END = {9, 9, 10, 11, 14};
    /** A click this long after a blow's end still carries the chain on; later, it begins again. */
    public static final int SIX_WINDOW = 10;
    public static final double SIX_REACH = 4.5;
    public static final double SIX_ARC = 60.0;
    public static final float[] SIX_DAMAGE = {4.5F, 4.5F, 5.0F, 5.5F, 8.0F};
    /** The fifth blow's launch: up and back (blocks a tick). */
    public static final double SIX_LIFT = 0.95;
    public static final double SIX_BACK = 0.75;

    /** How far a blow steps in at most on a foe just out of its reach. */
    public static final double SIX_STEP = 1.8;

    /** How far a blow steps in on a foe whose near side is {@code away}: enough to have it well within reach, {@link #SIX_STEP} at most. */
    public static double stepIn(double away) {
        return away > SIX_REACH + SIX_STEP ? 0.0 : Math.max(0.0, Math.min(SIX_STEP, away - SIX_REACH * 0.6));
    }

    /** How high the awakened form's fists strike (blocks from its feet): who is held on them is held there by the middle. */
    public static final double FISTS = 2.5;

    /** How high the feet of a body {@code tall} are when it is held by the middle at {@code height}: never under the ground. */
    public static double lifted(double height, double tall) {
        return Math.max(0.1, height - tall * 0.5);
    }

    /** What a click does. */
    public static final int SIX_START = 0;
    public static final int SIX_NEXT = 1;
    public static final int SIX_QUEUE = 2;
    public static final int SIX_NONE = 3;

    /**
     * A click {@code elapsed} ticks into the chain's {@code step} (0 to 4; -1: no chain): queued while a blow is still being thrown, the
     * next blow once it has landed and within its window, the chain begun again after, nothing while the fifth one's rest runs.
     */
    public static int click(int step, long elapsed) {
        if (step < 0) {
            return SIX_START;
        }
        int end = SIX_END[step];
        if (step == SIX_END.length - 1) {
            return elapsed < end + SIX_REST ? SIX_NONE : SIX_START;
        }
        if (elapsed < end) {
            return SIX_QUEUE;
        }
        return elapsed <= end + SIX_WINDOW ? SIX_NEXT : SIX_START;
    }

    // ------------------------------------------------------------------------------------------------------ X: Finger Pistol

    /** Held up to this long (ticks) after its opening (x_start), then let go on its own. */
    public static final int PISTOL_MOST = 70;
    /** x_start's length, then x_hold loops; x_release's finishing thrust lands at this tick of it. */
    public static final int PISTOL_OPEN = 9;
    public static final int PISTOL_FINAL_AT = 4;
    public static final int PISTOL_RELEASE = 14;
    /** A jab every this many ticks while held (x_hold throws a finger every two). */
    public static final int PISTOL_EVERY = 2;
    public static final double PISTOL_REACH = 3.6;
    public static final double PISTOL_HALF = 1.3;
    /** Where the ones caught are held (blocks in front of the chest) and how fast the user walks them along (blocks a tick). */
    public static final double PISTOL_HOLD = 1.7;
    public static final double PISTOL_STEP = 0.16;
    public static final float PISTOL_JAB = 0.7F;
    public static final float PISTOL_FINAL = 13.0F;
    public static final double PISTOL_THROW = 9.0;

    // ------------------------------------------------------------------------------------------------------ C: Sonic Kick

    public static final double SONIC_RANGE = 34.0;
    public static final double SONIC_SPEED = 2.4;
    /** The bolt's reach round its line, the burst's radius. */
    public static final double SONIC_HALF = 2.4;
    public static final double SONIC_RADIUS = 4.5;
    /** The span of Sonic Kick's blade of air (lucci/FangArt.sonic), wider than the widest Storm Leg. */
    public static final double SONIC_WIDTH = 10.5;
    public static final float SONIC_DAMAGE = 12.0F;
    public static final float SONIC_BLAST = 9.0F;
    public static final double SONIC_THROW = 6.0;
    /** The kick lands (the bolt leaves) at this tick of the kick's clip. */
    public static final int SONIC_AT = 7;

    /** The ticks a bolt takes to fly {@code range}. */
    public static int sonicFlight(double range) {
        return Math.max(1, (int) Math.ceil(range / SONIC_SPEED));
    }

    // ------------------------------------------------------------------------------------------------------ V: Infinity Drive

    /** A foe must be this near along the look to be taken. */
    public static final double DRIVE_RANGE = 26.0;
    /** Where the user stands before the one caught (its middle this far ahead of the user's feet). */
    public static final double STAND = 2.0;
    /** The dash in at this tick of the clip, the barrage's jabs, the blows from every side, the slam. */
    public static final int DRIVE_DASH = 13;
    public static final int[] DRIVE_JABS = {18, 20, 22, 24, 26, 28, 30, 32, 34, 36, 38, 40, 42};
    public static final int[] DRIVE_SIDES = {45, 48, 51, 54};
    public static final int DRIVE_SLAM = 59;
    public static final int DRIVE_LENGTH = 78;
    public static final float DRIVE_JAB = 1.0F;
    public static final float DRIVE_SIDE = 2.0F;
    public static final float DRIVE_FINAL = 14.0F;
    public static final double DRIVE_THROW = 8.0;
    /** The slam's burst round it, and what it does to everyone else near. */
    public static final double DRIVE_RADIUS = 3.6;
    public static final float DRIVE_BLAST = 8.0F;
    /** How high the one caught is held by the middle at these ticks: on the fists, up with the leopard's own leap, down with the slam. */
    private static final double[][] DRIVE_HELD = {{DRIVE_DASH, 0.0}, {18, FISTS}, {42, FISTS + 0.1}, {45, 4.0}, {48, 4.5}, {51, 5.1}, {54, 5.8}, {56, 6.0},
        {58, 1.6}, {DRIVE_SLAM, 0.0}};

    /** How high the feet of the one caught by Infinity Drive, {@code tall} high, are {@code t} ticks in (blocks off the ground it stood on). */
    public static double driveHold(double t, double tall) {
        if (t <= DRIVE_HELD[0][0] || t >= DRIVE_SLAM) {
            return 0.0;
        }
        int i = 0;
        while (t > DRIVE_HELD[i + 1][0]) {
            i++;
        }
        double u = (t - DRIVE_HELD[i][0]) / (DRIVE_HELD[i + 1][0] - DRIVE_HELD[i][0]);
        double a = Math.max(0.0, DRIVE_HELD[i][1] - tall * 0.5);
        double b = Math.max(0.0, DRIVE_HELD[i + 1][1] - tall * 0.5);
        return a + (b - a) * u;
    }

    // ------------------------------------------------------------------------------------------------------ B: Heaven's Demise

    public static final double DEMISE_RANGE = 26.0;
    /**
     * The acts of HexB1tDev's scene (input/neko_v4, lucci/DemiseScene), a tick each: the step in at the foe (the dash closes the rest of
     * the way), the opening blow, the uppercut that throws it into the sky and the leap after it.
     */
    public static final int DEMISE_DASH = 4;
    public static final int DEMISE_OPEN = 5;
    public static final int DEMISE_LAUNCH = 7;
    public static final int DEMISE_LEAP = 13;
    /** The Sky Walk's blows: each where one of the scene's strike streaks crosses the foe. */
    public static final int[] DEMISE_STRIKES = {20, 25, 30, 33, 36, 39, 41, 44, 47, 49, 52, 54, 57, 59, 61, 63, 65, 67};
    /** Over the foe at the top of the sky; the beam is gathered there before it fires. */
    public static final int DEMISE_TOP = 69;
    public static final int DEMISE_CHARGE = 76;
    /** The beam fired down (the foe driven to the ground in front of it) and the ground struck. */
    public static final int DEMISE_DIVE = 88;
    public static final int DEMISE_IMPACT = 93;
    /** The beam's shocks on the ground after the first: each a blow to the one under it and a wave round it. */
    public static final int[] DEMISE_SHOCKS = {102, 111, 120, 129, 138, 148, 157};
    /** The beam's last flare (the blast) and its end. */
    public static final int DEMISE_FLARE = 160;
    public static final int DEMISE_BEAM_END = 162;
    /** The foe thrown back out of the crater and let go; the user lands. */
    public static final int DEMISE_THROW = 161;
    public static final int DEMISE_HELD = 176;
    /** Let go, the foe lies ragdolled on the ground this long (ticks). */
    public static final int DEMISE_DOWN = 30;
    public static final int DEMISE_LAND = 179;
    public static final int DEMISE_LENGTH = 188;
    public static final float DEMISE_OPEN_DAMAGE = 3.0F;
    public static final float DEMISE_LAUNCH_DAMAGE = 4.0F;
    public static final float DEMISE_STRIKE = 1.0F;
    public static final float DEMISE_IMPACT_DAMAGE = 24.0F;
    public static final float DEMISE_SHOCK = 2.5F;
    public static final float DEMISE_FLARE_DAMAGE = 12.0F;
    /** The impact's and the flare's blast round the one driven down: everyone else within it; the shocks' smaller wave. */
    public static final double DEMISE_RADIUS = 6.0;
    public static final float DEMISE_BLAST = 12.0F;
    public static final double DEMISE_SHOCK_RADIUS = 4.0;
    public static final float DEMISE_SHOCK_BLAST = 3.0F;

    static double smooth(double u) {
        double t = Math.max(0.0, Math.min(1.0, u));
        return t * t * (3.0 - 2.0 * t);
    }

    /**
     * Where the one caught is held {@code tick} into Heaven's Demise, from the user's own feet as it stood when the dash ended: {forward,
     * up, to the right} (blocks; its feet), on the track of the scene's stand-in (lucci/DemiseScene): on the ground before the uppercut,
     * thrown high into the sky, shaken by each blow of the Sky Walk, driven down to the ground with the beam, thrown back out after it.
     */
    public static double[] demiseHold(double tick) {
        return DemiseScene.foe(tick);
    }

    /** The cutscene's damage, all of it: what the ultimate is worth to one caught whole. */
    public static float demiseTotal() {
        return DEMISE_OPEN_DAMAGE + DEMISE_LAUNCH_DAMAGE + DEMISE_STRIKE * DEMISE_STRIKES.length + DEMISE_IMPACT_DAMAGE
            + DEMISE_SHOCK * DEMISE_SHOCKS.length + DEMISE_FLARE_DAMAGE;
    }

    public static float driveTotal() {
        return DRIVE_JAB * DRIVE_JABS.length + DRIVE_SIDE * DRIVE_SIDES.length + DRIVE_FINAL;
    }

    // ------------------------------------------------------------------------------------------------------ the forms' speed

    /** How much faster than the human the forms run (Minecraft's movement speed, multiplied). */
    public static final double HYBRID_SPEED = 0.6;
    public static final double AWAKENED_SPEED = 1.0;
}
