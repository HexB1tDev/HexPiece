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
package com.hexhaki.piece.ushi;

/**
 * The Ushi Ushi no Mi, Model: Giraffe (Kaku's fruit): its numbers and its pure geometry, shared by the server (server/UshiMoves,
 * server/UshiServer), the clients (client/ushi) and the tests. Distances in blocks, times in ticks unless named in seconds (the hybrid's
 * clips are timed in seconds on their own timeline, as HexB1tDev's model has them).
 * <p>
 * The human form: X Shigan (a single finger pistol, 3 blocks), C Rankyaku (a standing kick throwing one thin crescent of air 10 blocks),
 * V Soru (a dash of 8 blocks along the way the body moves), B Heavy One-Two (a jab, then 5 ticks later a cross that throws the target 2
 * blocks). The hybrid: M1 the long-reach jab and cross of its one_two_punch clip, X Bigan (the nose fired 7 blocks), C the neck swept
 * through a 150 degree arc, V Sky Slicer (a 3-block blade flown 16 blocks from the kicking hoof), B the axe kick (a 3-block blast 2 blocks
 * ahead).
 */
public final class UshiRules {
    private UshiRules() {
    }

    // ------------------------------------------------------------------------------------------------------ cooldowns (ticks)

    public static final int SHIGAN_COOL = 80;
    public static final int RANKYAKU_COOL = 140;
    public static final int SORU_COOL = 120;
    public static final int ONE_TWO_COOL = 160;
    public static final int BIGAN_COOL = 120;
    public static final int SWEEP_COOL = 180;
    public static final int SKY_COOL = 200;
    public static final int AXE_COOL = 260;
    /** After the form changes, how long before it may change again (a press in the middle of the dust is ignored). */
    public static final int FORM_REST = 10;

    // ------------------------------------------------------------------------------------------------------ the human form

    /** Shigan: its reach, the tick its finger lands (the clip ushi_shigan), its push (a quick, low-knockback strike). */
    public static final double SHIGAN_REACH = 3.0;
    public static final int SHIGAN_AT = 3;
    public static final double SHIGAN_PUSH = 0.25;
    /** Rankyaku: the crescent's range, its span (thin), the tick the leg extends and throws it (the clip ushi_rankyaku). */
    public static final double RANKYAKU_RANGE = 10.0;
    public static final double RANKYAKU_WIDTH = 1.6;
    public static final int RANKYAKU_AT = 7;
    /** Where the crescent leaves: this high over the feet, this far ahead (the extended foot). */
    public static final double RANKYAKU_LAUNCH = 1.15;
    public static final double RANKYAKU_AHEAD = 0.9;
    /** Soru: the dash's length, the ticks it takes (Shave's own: 2 blocks a tick), the tick it starts, and its two dust puffs. */
    public static final double SORU_DASH = 8.0;
    public static final int SORU_TICKS = 4;
    public static final int SORU_FROM = 1;
    public static final double SORU_SPEED = SORU_DASH / SORU_TICKS;
    /** A body moving at least this fast (blocks a tick, flat) dashes the way it moves; slower, it dashes the way it faces. */
    public static final double SORU_MOVING = 0.02;
    /** Heavy One-Two: both punches' reach, the jab's tick (the clip ushi_one_two), the gap to the cross, the cross's throw (blocks). */
    public static final double ONE_TWO_REACH = 3.0;
    public static final int JAB_AT = 2;
    public static final int CROSS_GAP = 5;
    public static final double JAB_PUSH = 0.08;
    public static final double CROSS_THROW = 2.0;

    // ------------------------------------------------------------------------------------------------------ the hybrid

    /** The hybrid's clips (assets/hexhaki/animations/ushi/kaku.animation.json, animation.kaku.&lt;name&gt;). */
    public static final String IDLE = "idle";
    public static final String WALK = "walk";
    public static final String RUN = "run";
    public static final String PUNCH = "one_two_punch";
    public static final String BIGAN = "bigan_nose_pistol";
    public static final String SWEEP = "neck_sweep";
    public static final String SKY = "rankyaku_kick";
    public static final String AXE = "axe_kick";
    /** The clips a move plays, by its number in the CLIP message (client/ushi/UshiFx). */
    public static final String[] CLIPS = {PUNCH, BIGAN, SWEEP, SKY, AXE};
    public static final int CLIP_PUNCH = 0;
    public static final int CLIP_BIGAN = 1;
    public static final int CLIP_SWEEP = 2;
    public static final int CLIP_SKY = 3;
    public static final int CLIP_AXE = 4;

    /** M1: the jab plays its clip from 0 to {@link #JAB_END} seconds and lands at {@link #JAB_HIT}; the cross from there to the end. */
    public static final double JAB_END = 0.55;
    public static final double JAB_HIT = 0.51;
    public static final double CROSS_HIT = 0.90;
    public static final double PUNCH_END = 1.48;
    /** Each punch's reach (from the body's axis) and its narrow hitbox's half-width. */
    public static final double PUNCH_REACH = 4.5;
    public static final double PUNCH_HALF = 0.7;
    /** A click while the jab plays, or this long after it, follows it with the cross; past that the body blends back to idle. */
    public static final int FOLLOW_WINDOW = 8;
    /** Into the cross (ticks from its start) a click may begin the next jab: once its blow has landed and it is recovering. */
    public static final int CROSS_RECOVERED = 12;
    /** How long the pose blends back to idle after a move's last frame (seconds). */
    public static final double BLEND_OUT = 0.2;

    /** Bigan: the nose fired at {@link #BIGAN_AT} seconds, a narrow line this long and wide, a 2-block throw. */
    public static final double BIGAN_AT = 0.70;
    public static final double BIGAN_RANGE = 7.0;
    public static final double BIGAN_HALF = 0.6;
    public static final double BIGAN_THROW = 2.0;
    /** The neck sweep: its arc (degrees, centred on the facing), its reach, from and to (seconds), its throw sideways (blocks). */
    public static final double SWEEP_ARC = 150.0;
    public static final double SWEEP_REACH = 6.0;
    public static final double SWEEP_FROM = 0.72;
    public static final double SWEEP_TO = 1.10;
    public static final double SWEEP_THROW = 2.5;
    /** Sky Slicer: the blade leaves the kicking hoof at {@link #SKY_AT} seconds, this wide, flies this far at Rankyaku's speed. */
    public static final double SKY_AT = 0.72;
    public static final double SKY_WIDTH = 3.0;
    public static final double SKY_RANGE = 16.0;
    /** The axe kick: the heel lands at {@link #AXE_AT} seconds: a blast this wide, this far ahead; those this near its middle stagger. */
    public static final double AXE_AT = 0.99;
    public static final double AXE_RADIUS = 3.0;
    public static final double AXE_AHEAD = 2.0;
    public static final double AXE_CENTRE = 1.5;
    public static final int AXE_STAGGER = 14;
    /** The blades' speed (blocks a tick): Storm Leg's own. */
    public static final double BLADE_SPEED = 2.2;

    // ------------------------------------------------------------------------------------------------------ damage

    /**
     * Each blow's damage, in line with the ability budgets: an M1 punch (each of the two), a quick ability (Shigan, the jab), a signature
     * (Rankyaku, the cross, Sky Slicer, the sweep, Bigan), a heavy blow (the axe kick). The Heavy One-Two's budget is its two blows
     * together. Armament Haki adds {@link #HAKI}.
     */
    public static final float PUNCH_DAMAGE = 4.5F;
    public static final float CROSS_M1_DAMAGE = 5.0F;
    public static final float SHIGAN_DAMAGE = 6.0F;
    public static final float RANKYAKU_DAMAGE = 8.0F;
    public static final float JAB_DAMAGE = 3.5F;
    public static final float CROSS_DAMAGE = 7.5F;
    public static final float BIGAN_DAMAGE = 12.0F;
    public static final float SWEEP_DAMAGE = 10.0F;
    public static final float SKY_DAMAGE = 11.0F;
    public static final float AXE_DAMAGE = 15.0F;
    public static final float HAKI = 1.2F;

    // ------------------------------------------------------------------------------------------------------ the hybrid's body

    /** The hybrid's hitbox, as the model stands (its torso and hips across, its head's top), and its eyes' height. */
    public static final float WIDTH = 1.6F;
    public static final float HEIGHT = 6.9F;
    public static final float EYE = 6.25F;
    /** The extra step a stride of these legs takes (Forge's step height addition: a whole block climbed). */
    public static final double STEP = 0.5;
    /** The ticks the model takes to grow out of the body, or back into it. */
    public static final int GROW = 6;
    /** How big the model is drawn as it grows from the human (its height over the hybrid's). */
    public static final double HUMAN_SHARE = 1.8 / 6.98;

    /** The ticks into a clip for {@code seconds} of it (rounded: the server's blows land on the tick nearest the clip's moment). */
    public static int ticks(double seconds) {
        return (int) Math.round(seconds * 20.0);
    }

    /** The model's scale {@code ticks} after it began to grow ({@code growing}) or to shrink back. */
    public static double scale(double ticks, boolean growing) {
        double u = Math.max(0.0, Math.min(1.0, ticks / GROW));
        double e = 1.0 - (1.0 - u) * (1.0 - u) * (1.0 - u);
        double from = growing ? HUMAN_SHARE : 1.0;
        double to = growing ? 1.0 : HUMAN_SHARE;
        return from + (to - from) * e;
    }

    /**
     * The flat speed (blocks a tick) and lift that throw a body {@code blocks} along the ground: a short hop of 0.12 (about three ticks
     * in the air, where it keeps 0.91 of its speed a tick), then a slide (0.546 of its speed kept a tick), as Minecraft moves it.
     */
    public static double[] throwing(double blocks) {
        return new double[] {blocks / 4.4, 0.12};
    }

    /** How far a body thrown by {@link #throwing} travels, simulated as the game moves it (the tests). */
    public static double thrown(double flat, double lift) {
        double x = 0.0;
        double vy = lift;
        double y = 0.0;
        double v = flat;
        for (int t = 0; t < 200 && v > 1.0E-4; t++) {
            x += v;
            y += vy;
            boolean ground = y <= 0.0;
            if (ground) {
                y = 0.0;
                vy = 0.0;
            } else {
                vy = (vy - 0.08) * 0.98;
            }
            v *= ground ? 0.546 : 0.91;
        }
        return x;
    }

    // ------------------------------------------------------------------------------------------------------ the M1 chain

    /** The M1 chain's step: none, the jab, the cross. */
    public static final int NONE = 0;
    public static final int JAB = 1;
    public static final int CROSS = 2;

    /** What a click does now: start a jab, follow with the cross, queue it (the punch under way first), or nothing. */
    public static final int START_JAB = 0;
    public static final int START_CROSS = 1;
    public static final int QUEUE = 2;

    /**
     * A click {@code elapsed} ticks into the chain's {@code step} (NONE: no punch): a fresh jab, the cross after a jab (at once once the
     * jab's frames are played, within {@link #FOLLOW_WINDOW}), or queued behind the punch under way. One click is one blow.
     */
    public static int click(int step, long elapsed) {
        int jab = ticks(JAB_END);
        if (step == JAB) {
            if (elapsed < jab) {
                return QUEUE;
            }
            return elapsed <= jab + FOLLOW_WINDOW ? START_CROSS : START_JAB;
        }
        if (step == CROSS && elapsed < CROSS_RECOVERED) {
            return QUEUE;
        }
        return START_JAB;
    }

    /** The tick into the jab its blow lands, and into the cross (from where the cross begins on the clip's timeline). */
    public static int jabHit() {
        return ticks(JAB_HIT);
    }

    public static int crossHit() {
        return ticks(CROSS_HIT - JAB_END);
    }

    // ------------------------------------------------------------------------------------------------------ the hitboxes (pure)

    /**
     * Whether a body (its middle {@code c}, its half-width {@code r}) is within a narrow line from {@code o} along {@code d} (unit),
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
     * The neck sweep: whether a body at a bearing of {@code bearing} degrees from the facing (+ to the left, as yaw turns) and
     * {@code flat} blocks away (to its near side) lies between the head's bearings {@code from} and {@code to} this tick, within the
     * sweep's arc and reach.
     */
    public static boolean swept(double bearing, double flat, double from, double to) {
        if (flat > SWEEP_REACH || Math.abs(bearing) > SWEEP_ARC * 0.5) {
            return false;
        }
        double lo = Math.min(from, to) - 6.0;
        double hi = Math.max(from, to) + 6.0;
        return bearing >= lo && bearing <= hi;
    }

    /** The bearing (degrees, + to the left of the facing) of a flat offset (x, z) from a body facing (fx, fz) (unit). */
    public static double bearing(double x, double z, double fx, double fz) {
        double ahead = x * fx + z * fz;
        double left = x * fz - z * fx;
        return Math.toDegrees(Math.atan2(left, ahead));
    }

    /** Whether a body's middle {@code c} (half-width {@code r}) is caught by the axe kick landing at {@code at}. */
    public static boolean blasted(double[] at, double[] c, double r) {
        double dx = c[0] - at[0];
        double dz = c[2] - at[2];
        double dy = c[1] - at[1];
        return Math.sqrt(dx * dx + dz * dz) <= AXE_RADIUS + r && dy > -1.5 && dy < AXE_RADIUS + 1.0;
    }

    /** The ticks a blade takes to fly {@code range}. */
    public static int flight(double range) {
        return Math.max(1, (int) Math.ceil(range / BLADE_SPEED));
    }
}
