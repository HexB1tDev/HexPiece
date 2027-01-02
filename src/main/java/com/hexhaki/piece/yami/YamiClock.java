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
 * The Yami Yami no Mi's numbers, shared by the server's moves (server/YamiMoves and its kin), every client's drawing of them
 * (client/yami/YamiFx) and its clips (tools/yami_anims.py keeps the same beats): the effect messages' kinds (S2CUoFx, 1100 to 1139),
 * times in ticks, lengths in blocks. Pure.
 */
public final class YamiClock {
    private YamiClock() {
    }

    // ------------------------------------------------------------------------------------------------------ what the clients are told

    public static final int FX = 1100;
    /** How much of it an eater holds: user, size the Hoard (0 to 100), ticks what is left of the awakening. */
    public static final int MOOD = 1100;
    /** A body taken hold of from a hand: user, id the body (0: nobody, a the point it closed on), ticks it is held at most. */
    public static final int HOLD = 1101;
    /** A body let go of: id the body (0: all of them). */
    public static final int LOOSE = 1102;
    /** The vortex open before the user's palm for ticks at most, and shut (size 1: with somebody in it). */
    public static final int VORTEX = 1103;
    public static final int VORTEX_OFF = 1104;
    /** Something swallowed at x, y, z on its way to a; size how big. */
    public static final int EAT = 1105;
    /** A burst of darkness at x, y, z along a, size its radius. */
    public static final int BURST = 1106;
    /** A pit opened at x, y, z, size its radius, ticks its life, id its seed. */
    public static final int PIT = 1107;
    /** The darkness spreading round the user from x, y, z, size its widest, ticks it grows, id its seed; and drawn back in, over ticks. */
    public static final int SPREAD = 1108;
    public static final int SPREAD_OFF = 1109;
    /** The user's pit shuts before its time, in so many ticks: another has opened. */
    public static final int PIT_OFF = 1119;
    /** A block drawn in: id its state, x, y, z from, a where to, ticks on its way. */
    public static final int BLOCK = 1110;
    /** A swallowed block thrown out: id its state, x, y, z from, a its velocity, ticks its flight. */
    public static final int DEBRIS = 1111;
    /** The Hoard let go in a torrent: x, y, z from, a its step a tick, size its radius, ticks its flight, id its seed; and its end at x, y, z. */
    public static final int TORRENT = 1112;
    public static final int TORRENT_END = 1113;
    /** The Hoard called up over the raised hand (user) for ticks at most, and sent or dropped. */
    public static final int CALL = 1114;
    public static final int CALL_OFF = 1115;
    /** A mass of it falling on x, y, z from a above it, size its radius, ticks its fall, id its seed. */
    public static final int MASS = 1116;
    /** The user sunk into it for ticks at most; and up again at x, y, z. */
    public static final int UNDER = 1117;
    public static final int RISE = 1118;
    /** A power swallowed by the vortex, whatever it was: from x, y, z, size how big the heap of it is. */
    public static final int GULP = 1120;
    /** The ball pressed between the user's hands for ticks; thrown: x, y, z from, a its step, size its radius, ticks its flight, id its seed. */
    public static final int BALL = 1121;
    public static final int SPHERE = 1122;
    /** It hangs at x, y, z for ticks, size how far it pulls, id its seed; falls silent for ticks; and blows, size the radius. */
    public static final int HANG = 1123;
    public static final int SILENCE = 1124;
    public static final int NOVA = 1125;
    /** The awakening: user, ticks; and over. */
    public static final int AWAKE = 1126;
    public static final int AWAKE_OFF = 1127;
    /** The Black World round x, y, z (the ground), size its radius, ticks until its fist closes, id its seed; the fist closing; and gone. */
    public static final int WORLD = 1128;
    public static final int FIST = 1129;
    public static final int WORLD_OFF = 1130;
    /** A caught body taken by the neck ({@link #HOLD} went before): id the body, size 1 when it is the one in the hand, 0 round it. */
    public static final int NECKED = 1131;
    /** Somebody kicked away: id the body, x, y, z the foot on their chest, a their velocity, ticks how long the dark streams off them. */
    public static final int KICKED = 1132;
    public static final int LAST = 1139;

    // ------------------------------------------------------------------------------------------------------ the keys

    /** A key let go within this is a tap; held longer it is held. */
    public static final int TAP = 6;

    // ------------------------------------------------------------------------------------------------------ Z: Black Vortex

    /** How far one aimed at is caught from, and how fast they are ripped in. */
    public static final double REACH = 30.0;
    public static final double RIP = 2.6;
    /**
     * The caught are taken by the neck and hang from the hand, out of their senses: how long at the most, caught by a tap, before the kick that
     * ends it; how long with the key held; and how long at the least, let go of at once. Their neck hangs this far before the eater's middle and, once
     * lifted (in {@link #LIFTS} ticks), this high over the eater's feet.
     */
    public static final int GRIP = 36;
    public static final int GRIP_HELD = 64;
    public static final int GRIP_LEAST = 9;
    public static final double ARM = 0.87;
    /** And this far to the eater's right, before the shoulder the arm comes out of. */
    public static final double SIDE = 0.2;
    public static final double NECK_LOW = 1.46;
    public static final double NECK_HIGH = 1.74;
    public static final int LIFTS = 8;
    /** How much of a body's height is under the hand that holds its neck. */
    public static final double NECK = 0.78;
    /** Held to the last, they are kicked in the chest: on this tick of the clip, off this fast (blocks a tick), this far in a straight line (ticks). */
    public static final int KICKS = 6;
    public static final double KICK_SPEED = 2.1;
    public static final int KICK_LINE = 4;
    /** How long the darkness streams off the kicked. */
    public static final int KICK_TRAIL = 22;

    /** How high over the eater's feet the hand has a neck, {@code t} ticks after it closed on it. */
    public static double neck(double t) {
        double k = Math.max(0.0, Math.min(1.0, (t - 1.0) / (LIFTS - 1.0)));
        return NECK_LOW + (NECK_HIGH - NECK_LOW) * k * k * (3.0 - 2.0 * k);
    }

    /** The same while the kick is drawn up ({@code t} ticks of {@link #KICKS}): let down as the knee comes up, the chest before the foot. */
    public static double lowered(double t) {
        double k = Math.max(0.0, Math.min(1.0, t / KICKS));
        return NECK_HIGH - 0.22 * k * k;
    }

    /** The vortex shuts this long after the first of them is at its mouth; with others nearly there, this long. */
    public static final int CAUGHT = 9;
    public static final int CAUGHT_MOST = 22;
    /** How many are held at once. */
    public static final int MOST_HELD = 6;
    /** The vortex: how long it may be held open, how far it draws from, within how many degrees of the look, where its mouth is, how wide. */
    public static final int OPEN = 100;
    public static final double DRAWS = 24.0;
    public static final double WIDE = 36.0;
    public static final double MOUTH = 2.9;
    public static final double MOUTH_SIZE = 1.9;
    /** Every power that passes this near the mouth, before it, is drawn in, whatever its size; one still coming is let come this near first. */
    public static final double DRAWN_IN = 5.0;
    private static final double DRAWN_NEAR = 1.6;
    /** The same attacker's power is swallowed again and again while it lasts: seen and heard, and worth something, this often. */
    public static final int SWALLOWS = 5;

    /**
     * Where along its step ({@code dx}, {@code dy}, {@code dz}) a power goes into a mouth that lies ({@code mx}, {@code my}, {@code mz}) from its
     * start and looks along a unit: 0 to 1, where it passes nearest; or -1, when it goes by, comes from behind or is not there yet.
     */
    public static double drawnIn(double dx, double dy, double dz, double mx, double my, double mz, double lx, double ly, double lz) {
        double l = dx * dx + dy * dy + dz * dz;
        double t = l < 1.0E-9 ? 0.0 : Math.max(0.0, Math.min(1.0, (mx * dx + my * dy + mz * dz) / l));
        double ox = dx * t - mx;
        double oy = dy * t - my;
        double oz = dz * t - mz;
        double off = Math.sqrt(ox * ox + oy * oy + oz * oz);
        boolean ahead = ox * lx + oy * ly + oz * lz >= -MOUTH;
        return ahead && off <= (t >= 1.0 ? DRAWN_NEAR : DRAWN_IN) ? t : -1.0;
    }

    /** How big a heap of ink a power of {@code radius} that would have done {@code damage} makes as it goes in. */
    public static double heap(double radius, double damage) {
        return Math.min(2.8, 0.5 + 0.22 * Math.max(0.0, radius) + 0.02 * Math.max(0.0, damage));
    }

    /** How long a fruit stays gone once its eater is let go of. */
    public static final int SEAL = 80;

    /** How fast (blocks a tick) the vortex draws somebody {@code off} blocks from its mouth: a slow, steady pull, the nearer the harder. */
    public static double draws(double off) {
        double near = Math.max(0.0, 1.0 - off / DRAWS);
        return Math.min(Math.max(0.0, off) * 0.4, 0.18 + 0.30 * near * near);
    }

    // ------------------------------------------------------------------------------------------------------ X: Black Hole

    public static final double PIT_REACH = 30.0;
    public static final double PIT_SIZE = 3.4;
    /** Tapped it stays by itself, half a minute of it; the ground under it goes with it as it shuts, this deep, begun so long before. */
    public static final int PIT_LIFE = 600;
    public static final int PIT_DEPTH = 2;
    public static final int PIT_TAKES = 6;
    /** Held: how wide it spreads from, and to, in how long, how long it may be held open at the most, and how long it takes to shut once it is let go. */
    public static final double SPREAD_FROM = 1.6;
    public static final double SPREAD_SIZE = 14.0;
    public static final int SPREAD_GROWS = 60;
    public static final int SPREAD_MOST = 240;
    public static final int SPREAD_SHUTS = 12;
    /** How high over it things are swallowed from. */
    public static final int SPREAD_HIGH = 26;

    /** How far it has spread {@code t} ticks in, of {@code most}: quick at first, then creeping. */
    public static double spread(double t, double most) {
        double k = Math.max(0.0, Math.min(1.0, t / SPREAD_GROWS));
        return SPREAD_FROM + (most - SPREAD_FROM) * (1.0 - Math.pow(1.0 - k, 1.7));
    }

    // ------------------------------------------------------------------------------------------------------ C: Liberation

    public static final double TORRENT_SPEED = 1.9;
    public static final double TORRENT_RANGE = 28.0;
    public static final double CALL_RANGE = 48.0;
    /** The call may be held this long before it falls by itself; each mass falls from this high, this long, all of them within a span. */
    public static final int CALL_MOST = 44;
    public static final double MASS_HIGH = 22.0;
    public static final int MASS_FALL = 12;
    public static final int MASS_SPAN = 28;

    /** How thick the torrent is for a power of {@code h} (0 to 1). */
    public static double torrent(double h) {
        return 1.4 + 1.9 * h;
    }

    // ------------------------------------------------------------------------------------------------------ V: Sink

    public static final double SINK_RANGE = 40.0;
    public static final int SINKS = 4;
    public static final int UNDER_MOST = 84;
    public static final double RISE_SIZE = 3.0;

    // ------------------------------------------------------------------------------------------------------ B: Singularity

    public static final int CRUSH = 14;
    public static final double SPHERE_SPEED = 1.6;
    public static final double SPHERE_RANGE = 34.0;
    public static final double SPHERE_SIZE = 0.9;
    public static final int HANGS = 52;
    public static final double HANG_PULLS = 13.0;
    public static final int SILENT = 11;
    public static final double NOVA_SIZE = 9.0;

    /** How big the ball is {@code t} ticks into hanging: it swells with what it swallows, and is pressed small in its silence. */
    public static double hanging(double t, int hangs) {
        double grow = Math.max(0.0, Math.min(1.0, t / hangs));
        double shut = Math.max(0.0, Math.min(1.0, (t - hangs) / SILENT));
        return SPHERE_SIZE * (1.0 + 1.2 * Math.sqrt(grow)) * (1.0 - 0.8 * shut * shut);
    }

    // ------------------------------------------------------------------------------------------------------ N: The Dark Awakens

    public static final int AWAKENS = 30;
    public static final int AWAKE_FOR = 1200;
    /** How much harder, wider and sooner again everything is while it lasts. */
    public static final double AWAKE_MIGHT = 1.5;
    public static final double AWAKE_WIDE = 1.25;
    public static final double AWAKE_REST = 0.5;

    public static final double WORLD_SIZE = 28.0;
    public static final double SUN_HIGH = 13.0;
    public static final double SUN_SIZE = 3.4;
    /** The sun goes out over this; the fist closes of itself at this, at the soonest at this, over this; the dark is gone after this. */
    public static final int WORLD_DARK = 18;
    public static final int WORLD_LIFT = 110;
    public static final int WORLD_SOONEST = 44;
    public static final int WORLD_FIST = 12;
    public static final int WORLD_FADES = 26;

    /** How much of the light is gone {@code t} ticks into a Black World whose fist closes at {@code fist}. */
    public static double dark(double t, double fist) {
        double in = Math.max(0.0, Math.min(1.0, t / WORLD_DARK));
        double out = Math.max(0.0, Math.min(1.0, (t - fist - WORLD_FIST) / WORLD_FADES));
        return in * in * (3.0 - 2.0 * in) * (1.0 - out);
    }
}
