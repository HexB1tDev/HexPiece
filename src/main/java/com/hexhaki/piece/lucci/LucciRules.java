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
 * The Neko Neko no Mi, Model: Leopard (Rob Lucci's fruit): its numbers and its pure geometry, shared by the server (server/LucciMoves,
 * server/LucciServer), the clients (client/lucci) and the tests. Distances in blocks, times in ticks. The forms' clips and the moments
 * their blows land are lucci/LucciForm's (read off the clips' pose beats).
 * <p>
 * The human: X Shigan (3 blocks, interrupting without a launch), C Rankyaku (a blade 18 blocks), V Soru (8 blocks; X within 0.4 s
 * stops it into a Shigan), B Tekkai Breaker (a stomp staggering all within 3), N Kami-e Counter (one melee blow slipped and answered),
 * M Rankyaku: Cross Cut (two blades up to 22 blocks, the first hanging where it was aimed until the second crosses it there and both burst). The hybrid: X Leopard Barrage (twelve punches, 4 blocks), C Rankyaku: Rake (a
 * broad blade 16 blocks), V Predatory Pounce (a rush of 9 blocks into a grab and slam), B Fang Wheel (six kicks over a 5-block arc),
 * N Iron Guard (a frontal guard answered by a Shigan), M Rokuogan (a shockwave through a 6-block cone). The awakened form's own kit
 * (HexB1tDev's: Six Styles, Finger Pistol, Sonic Kick, Infinity Drive, Heaven's Demise) is lucci/AwakenedRules'.
 */
public final class LucciRules {
    private LucciRules() {
    }

    // ------------------------------------------------------------------------------------------------------ cooldowns (ticks)

    public static final int SHIGAN_COOL = 80;
    public static final int RANKYAKU_COOL = 140;
    public static final int SORU_COOL = 160;
    public static final int TEKKAI_COOL = 220;
    public static final int KAMIE_COOL = 260;
    public static final int CROSS_COOL = 840;
    public static final int BARRAGE_COOL = 160;
    public static final int RAKE_COOL = 180;
    public static final int POUNCE_COOL = 280;
    public static final int WHEEL_COOL = 220;
    public static final int GUARD_COOL = 280;
    public static final int ROKUOGAN_COOL = 960;
    /** After the form changes, how long before Z is heard again. */
    public static final int FORM_REST = 10;

    // ------------------------------------------------------------------------------------------------------ the human

    /** Shigan: its reach, the tick its finger lands (the clip lucci_shigan), the brief stagger that breaks a wind-up, its push. */
    public static final double SHIGAN_REACH = 3.0;
    public static final int SHIGAN_AT = 3;
    public static final int SHIGAN_INTERRUPT = 6;
    public static final double SHIGAN_PUSH = 0.05;
    /**
     * Rankyaku: one blade thrown as the foot cuts across the body (the clip lucci_rankyaku). The leopard's blades are its own, far bigger
     * and wilder than the Six Powers' Storm Leg (2.5 blocks uncharged): lucci/FangArt.fang.
     */
    public static final double RANKYAKU_RANGE = 18.0;
    public static final double RANKYAKU_WIDTH = 4.5;
    public static final int RANKYAKU_AT = 7;
    /** Where a human's blade leaves: this high over the feet, this far ahead. */
    public static final double LAUNCH = 1.15;
    public static final double AHEAD = 0.9;
    /** Soru: 8 blocks over four ticks; X within {@link #SORU_CANCEL} ticks of its start stops it there and fires Shigan. */
    public static final double SORU_DASH = 8.0;
    public static final int SORU_TICKS = 4;
    public static final int SORU_FROM = 1;
    public static final double SORU_SPEED = SORU_DASH / SORU_TICKS;
    public static final int SORU_CANCEL = 8;
    public static final double SORU_MOVING = 0.02;
    /** Tekkai Breaker: the stomp (the clip lucci_tekkai) staggers every foe within its radius. */
    public static final double TEKKAI_RADIUS = 3.0;
    public static final int TEKKAI_AT = 8;
    public static final int TEKKAI_STAGGER = 20;
    /** Kami-e Counter: the window a melee blow is slipped in, the slip aside, the Shigan's tick after it, a whiff's recovery. */
    public static final int KAMIE_WINDOW = 10;
    public static final double KAMIE_SLIP = 1.4;
    public static final int KAMIE_ANSWER = 4;
    public static final int KAMIE_WHIFF = 12;
    /**
     * Rankyaku: Cross Cut: two blades, one per kick, each tilted its own way, then a braced landing. The first flies to what is aimed at and hangs
     * there; the second is thrown through the same place, and where they cross the X they cut bursts ({@link #CROSS_BURST} round).
     */
    public static final double CROSS_RANGE = 22.0;
    public static final double CROSS_WIDTH = 7.0;
    public static final double CROSS_TILT = 38.0;
    public static final int CROSS_FIRST = 7;
    public static final int CROSS_SECOND = 16;
    public static final int CROSS_LENGTH = 30;
    /** The nearest the two blades may cross (never in the user's own face), the burst's radius, what it does and how far it throws. */
    public static final double CROSS_NEAREST = 5.0;
    public static final double CROSS_BURST = 4.0;
    public static final float CROSS_MEET = 14.0F;
    public static final double CROSS_THROW = 5.0;
    /** The push of the blades themselves: next to none, so who is cut is still there when they cross. */
    public static final double CROSS_KEEP = 0.3;

    /** How far out the blades cross for something aimed at {@code far} blocks off. */
    public static double crossing(double far) {
        return Math.max(CROSS_NEAREST, Math.min(CROSS_RANGE, far));
    }

    /** How long the first blade hangs at {@code far} blocks out: until the second, thrown later over the same way, is there. */
    public static int crossHang(double far) {
        return CROSS_SECOND - CROSS_FIRST;
    }
    /** Melee: a blow from this close (blocks between the two) is a melee blow a counter answers. */
    public static final double MELEE = 5.0;

    // ------------------------------------------------------------------------------------------------------ the hybrid

    /** Leopard Barrage: twelve punches reaching 4 blocks in a lane this wide, grouped four by four into pulses and a final hit. */
    public static final double BARRAGE_REACH = 4.0;
    public static final double BARRAGE_HALF = 1.1;
    public static final int PUNCHES_A_PULSE = 4;
    /** The early pulses draw the foe this much toward the fists (never a stun); the last throws it this far. */
    public static final double BARRAGE_DRAW = 0.12;
    public static final double BARRAGE_THROW = 2.5;
    /** Rankyaku: Rake: one broad blade, spawned at the leg's snap. */
    public static final double RAKE_RANGE = 16.0;
    public static final double RAKE_WIDTH = 9.0;
    /** Predatory Pounce: the rush on all fours (up to 9 blocks at this speed), the catch at its end, the ground broken by the slam and what it does to those near. */
    public static final double POUNCE_RANGE = 9.0;
    public static final double POUNCE_SPEED = 0.9;
    public static final double CATCH = 1.8;
    public static final double POUNCE_QUAKE = 2.6;
    public static final float POUNCE_SHOCK = 4.0F;
    public static final int POUNCE_STAGGER = 10;
    /** Fang Wheel: six kicks over a frontal arc (degrees each side of the facing) 5 blocks out; the last one's throw. */
    public static final double WHEEL_REACH = 5.0;
    public static final double WHEEL_ARC = 65.0;
    public static final double WHEEL_THROW = 3.0;
    /** Iron Guard: held up to 1 s; a frontal blow keeps this share; a blocked melee blow opens a window for X's Shigan. */
    public static final int GUARD_HOLD = 20;
    public static final float GUARD_KEEPS = 0.3F;
    public static final int GUARD_COUNTER = 12;
    public static final double GUARD_FRONT_COS = 0.2;
    /** Rokuogan: the shockwave's cone (reach, half-angle), full damage point-blank falling to {@link #ROKU_FAR} of it at the cone's end. */
    public static final double ROKU_REACH = 6.0;
    public static final double ROKU_HALF = 30.0;
    public static final double ROKU_FAR = 0.45;
    public static final double ROKU_THROW = 3.0;

    /** A blade's speed (blocks a tick): faster than Storm Leg's 2.2. */
    public static final double BLADE_SPEED = 3.0;
    /** How far a blade pushes on whom it cuts (blocks). */
    public static final double BLADE_THROW = 1.4;
    /** How thick a blade's cut is across its span, besides the body's own half-width. */
    public static final double BLADE_THICK = 0.9;

    // ------------------------------------------------------------------------------------------------------ damage

    /**
     * Each blow's damage in line with the ability budgets (Six Powers' own blows the measure: a finger pistol 4.5, a blade 10), a little
     * over an Uncommon fruit's for a Legendary one. A barrage's or a wheel's budget is its pulses and its final together. What Haki
     * adds is server/PvpDamage's.
     */
    public static final float SHIGAN_DAMAGE = 6.5F;
    public static final float RANKYAKU_DAMAGE = 9.0F;
    public static final float TEKKAI_DAMAGE = 10.0F;
    public static final float KAMIE_DAMAGE = 11.0F;
    public static final float CROSS_DAMAGE = 9.0F;
    public static final float BARRAGE_PULSE = 2.6F;
    public static final float BARRAGE_FINAL = 6.0F;
    public static final float RAKE_DAMAGE = 10.0F;
    public static final float POUNCE_DAMAGE = 16.0F;
    public static final float WHEEL_KICK = 1.8F;
    public static final float WHEEL_FINAL = 5.0F;
    public static final float GUARD_SHIGAN = 9.0F;
    public static final float ROKU_DAMAGE = 38.0F;

    // ------------------------------------------------------------------------------------------------------ the forms' bodies

    /**
     * The hybrid's hitbox and eyes, and the awakened form's (its flames above the crown and its ribbon are not body; its rig 1.21 times
     * the hybrid's: as it stands its body tops out at 3.9 blocks and its head is 3.3 up).
     */
    public static final float HYBRID_WIDTH = 1.0F;
    public static final float HYBRID_HEIGHT = 3.1F;
    public static final float HYBRID_EYE = 2.85F;
    public static final float AWAKENED_WIDTH = 1.3F;
    public static final float AWAKENED_HEIGHT = 3.9F;
    public static final float AWAKENED_EYE = 3.5F;
    /** The forms' longer stride (Forge's step height addition). */
    public static final double STEP = 0.4;

    public static float width(boolean awakened) {
        return awakened ? AWAKENED_WIDTH : HYBRID_WIDTH;
    }

    public static float height(boolean awakened) {
        return awakened ? AWAKENED_HEIGHT : HYBRID_HEIGHT;
    }

    public static float eye(boolean awakened) {
        return awakened ? AWAKENED_EYE : HYBRID_EYE;
    }

    // ------------------------------------------------------------------------------------------------------ the form key

    /** What Z does: nothing (a change under way), into the hybrid, into the awakened form, or back to the human. */
    public static final int STAY = 0;
    public static final int TO_HYBRID = 1;
    public static final int TO_AWAKENED = 2;
    public static final int TO_HUMAN = 3;
    /** Z held this long (ticks) is the Awakening; a shorter press is a tap. */
    public static final int AWAKEN_HOLD = 12;

    /**
     * Z in {@code phase}: a tap ({@code held} false) turns the human into the hybrid and the hybrid or the awakened form back into the
     * human; held ({@link #AWAKEN_HOLD} ticks), it awakens the human or the hybrid, once the Awakening is unlocked ({@code awakening}:
     * the last thing the fruit's leveling unlocks).
     */
    public static int form(int phase, boolean held, boolean awakening) {
        if (held) {
            return awakening && (phase == LucciForm.HUMAN || phase == LucciForm.HYBRID) ? TO_AWAKENED : STAY;
        }
        return switch (phase) {
            case LucciForm.HUMAN -> TO_HYBRID;
            case LucciForm.HYBRID, LucciForm.AWAKENED -> TO_HUMAN;
            default -> STAY;
        };
    }

    // ------------------------------------------------------------------------------------------------------ the geometry (pure)

    /**
     * Whether a body (its middle {@code c}, half-width {@code r}) is within a narrow line from {@code o} along {@code d} (unit),
     * {@code length} long and {@code half} wide; the distance along it (negative: not in it).
     */
    public static double along(double[] o, double[] d, double length, double half, double[] c, double r) {
        double rx = c[0] - o[0];
        double ry = c[1] - o[1];
        double rz = c[2] - o[2];
        double a = rx * d[0] + ry * d[1] + rz * d[2];
        if (a < -r || a > length + r) {
            return -1.0;
        }
        double t = Math.max(0.0, Math.min(length, a));
        double px = o[0] + d[0] * t - c[0];
        double py = o[1] + d[1] * t - c[1];
        double pz = o[2] + d[2] * t - c[2];
        return Math.sqrt(px * px + py * py + pz * pz) <= half + r ? Math.max(0.0, a) : -1.0;
    }

    /**
     * A tilted blade's reach across its lane: a body {@code side} blocks off the lane's line sideways and {@code up} over it is under a
     * blade {@code width} wide tilted {@code tilt} degrees (its span turned from level by the tilt) when it lies within the span's half
     * along its line and within {@code thick} of it across.
     */
    public static boolean underBlade(double side, double up, double width, double tilt, double thick) {
        double a = Math.toRadians(tilt);
        double along = side * Math.cos(a) + up * Math.sin(a);
        double across = -side * Math.sin(a) + up * Math.cos(a);
        return Math.abs(along) <= width * 0.5 && Math.abs(across) <= thick;
    }

    /** The bearing (degrees, + to the left of the facing) of a flat offset (x, z) from a body facing (fx, fz) (unit). */
    public static double bearing(double x, double z, double fx, double fz) {
        double ahead = x * fx + z * fz;
        double left = x * fz - z * fx;
        return Math.toDegrees(Math.atan2(left, ahead));
    }

    /** Whether a body at {@code bearing} degrees and {@code flat} blocks (to its near side) is within a frontal arc. */
    public static boolean inArc(double bearing, double flat, double reach, double arc) {
        return flat <= reach && Math.abs(bearing) <= arc;
    }

    /** Rokuogan's share of its damage at {@code distance} blocks: all of it point-blank, {@link #ROKU_FAR} at the cone's end. */
    public static double falloff(double distance, double reach) {
        double u = Math.max(0.0, Math.min(1.0, distance / reach));
        return 1.0 - (1.0 - ROKU_FAR) * u;
    }

    /** Whether a point {@code distance} along a cone's axis and {@code off} from it lies within a cone of {@code reach} and {@code half}. */
    public static boolean inCone(double distance, double off, double reach, double half, double r) {
        if (distance < -r || distance > reach + r) {
            return false;
        }
        return off <= Math.max(0.0, distance) * Math.tan(Math.toRadians(half)) + 0.8 + r;
    }

    /** The ticks a blade takes to fly {@code range}. */
    public static int flight(double range) {
        return Math.max(1, (int) Math.ceil(range / BLADE_SPEED));
    }

    /** The ticks a rush of {@code range} takes at {@code speed}. */
    public static int rush(double range, double speed) {
        return Math.max(1, (int) Math.ceil(range / speed));
    }

    /**
     * The flat speed (blocks a tick) and lift that throw a body {@code blocks} along the ground: a short hop of 0.12, then a slide, as
     * Minecraft moves it (ushi/UshiRules.throwing's).
     */
    public static double[] throwing(double blocks) {
        return new double[] {blocks / 4.4, 0.12};
    }

    /** Whether a blow from {@code from} lands on the front of a body facing ({@code fx}, {@code fz}) at {@code at}. */
    public static boolean front(double fx, double fz, double atX, double atZ, double fromX, double fromZ) {
        double dx = fromX - atX;
        double dz = fromZ - atZ;
        double l = Math.sqrt(dx * dx + dz * dz);
        return l < 1.0E-6 || (dx * fx + dz * fz) / l >= GUARD_FRONT_COS;
    }
}
