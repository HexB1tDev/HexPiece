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
 * How a player's partner and children walk with them ashore (pure; server/Ashore carries it out). While the player walks, the grown keep at
 * their shoulders and the children behind the grown, every place a little ahead of where it is now, so that they walk beside the player and
 * not after them. A child runs ahead now and then, stops, and lets the others catch up. Where the player stands a while, they look about,
 * each in a sector of its own round the player: nobody ever has anybody else's place.
 */
public final class Stroll {
    /** What walks: a grown one, a child on quick feet, a toddler. */
    public enum Pace {
        GROWN, CHILD, TODDLER
    }

    /** From this many blocks a tick on, the player walks. */
    public static final double WALKS = 0.05;
    /** How long the player stands before those with them look about (ticks), and how long each looks at one thing. */
    public static final int STANDS = 70;
    static final int SIGHT = 130;
    /** A child's walk goes by in rounds so long; in one of so many it runs ahead, for so long. */
    static final int ROUND = 260;
    static final int RUNS_IN = 3;
    static final int RUN = 80;
    /** How far ahead it runs, and to the side. */
    static final double AHEAD = 6.5;
    static final double ASIDE = 1.8;
    /** How many ticks ahead of the player's own steps a place lies. */
    static final double LEAD = 9.0;
    /** Further behind than this, and unseen, they are brought up; further than {@link ChildRules#CATCH_UP}, seen or not. */
    public static final double LAGS = 15.0;
    /** How far the way they all face turns in a tick at the most (degrees). */
    static final double TURN = 5.0;
    /** The least there is between any two places (blocks). */
    public static final double APART = 1.0;

    private Stroll() {
    }

    /** The way the walk faces after another tick of the player's going (vx, vz); unchanged where the player stands. */
    public static double front(double front, double vx, double vz) {
        if (Math.hypot(vx, vz) < WALKS) {
            return front;
        }
        double off = Math.IEEEremainder(Math.toDegrees(Math.atan2(-vx, vz)) - front, 360.0);
        return Math.IEEEremainder(front + Math.max(-TURN, Math.min(TURN, off)), 360.0);
    }

    /** Whether the child {@code id} runs ahead at {@code now}, the player walking. */
    public static boolean runs(int id, long now) {
        long at = now + Math.floorMod(id * 53L, ROUND);
        return mixed(id, at / ROUND) % RUNS_IN == 0 && at % ROUND < RUN;
    }

    /**
     * Whether a child that ran ahead stands and waits now: until those walking are up with it, {@code ahead} blocks of their way before
     * them (below zero: behind), and for no longer than the round.
     */
    public static boolean lets(int id, long now, double ahead) {
        long at = now + Math.floorMod(id * 53L, ROUND);
        return mixed(id, at / ROUND) % RUNS_IN == 0 && at % ROUND >= RUN && ahead > 1.5;
    }

    /** Where one walks (x, z), the player at (px, pz) going (vx, vz), the walk facing {@code front}: the {@code place}-th of the grown, or of the children. */
    public static double[] walks(double px, double pz, double vx, double vz, double front, Pace pace, int place, boolean runs) {
        if (runs && pace == Pace.CHILD) {
            double r = Math.toRadians(front);
            double side = (place & 1) == 0 ? ASIDE + place : -ASIDE - place;
            return new double[] {px + vx * LEAD - Math.sin(r) * AHEAD - Math.cos(r) * side, pz + vz * LEAD + Math.cos(r) * AHEAD - Math.sin(r) * side};
        }
        return Homeward.spot(px + vx * LEAD, pz + vz * LEAD, front, pace != Pace.GROWN, place);
    }

    /**
     * Where one looks about (x, z), the player standing at (px, pz): the {@code k}-th of {@code all}, each in a sector of its own, a child
     * further off than a grown one; somewhere else after every {@link #SIGHT}.
     */
    public static double[] stands(double px, double pz, double front, Pace pace, int k, int all, int id, long now) {
        int n = Math.max(1, all);
        long turn = (now + Math.floorMod(id * 37L, SIGHT)) / SIGHT;
        int roll = mixed(id, turn);
        double sector = 360.0 / Math.max(3, n);
        double angle = Math.toRadians(front + 90.0 + k * sector + ((roll & 255) / 255.0 - 0.5) * sector * 0.45);
        double wide = Math.max(1.0, n / 5.0);
        double far = ((roll >> 8) & 255) / 255.0;
        double r = wide * (pace == Pace.GROWN ? 1.8 + 0.8 * far : pace == Pace.CHILD ? 2.4 + 2.6 * far : 1.7 + 0.9 * far);
        return new double[] {px - Math.sin(angle) * r, pz + Math.cos(angle) * r};
    }

    /** What one standing about looks at this while: 0 the player, 1 another of them, 2 the land. */
    public static int looks(int id, long now) {
        return mixed(id + 7, (now + Math.floorMod(id * 91L, 70)) / 70) % 3;
    }

    /** How fast one goes that is {@code off} from its place, the player going {@code speed} blocks a tick. */
    public static double haste(double off, double speed) {
        if (speed < WALKS) {
            return off > 8.0 ? 1.2 : 0.75;
        }
        double run = speed > 0.24 ? 0.2 : 0.0;
        return (off > 9.0 ? 1.45 : off > 4.5 ? 1.3 : off > 2.0 ? 1.15 : 1.0) + run;
    }

    /** Between two searches for its way (ticks). */
    public static int searches(double off, boolean walking) {
        return !walking ? 20 : off > 9.0 ? 12 : off > 4.0 ? 9 : 7;
    }

    /** Whether what stands (dx, dz) from the player is out of the sight of one who looks (lx, lz) across the ground. */
    public static boolean unseen(double lx, double lz, double dx, double dz) {
        double l = Math.hypot(lx, lz) * Math.hypot(dx, dz);
        return l > 1.0e-6 && (lx * dx + lz * dz) / l < 0.2;
    }

    /** Whether one {@code off} its place is brought up to it now: too far behind to be waited for, or far enough and out of sight. */
    public static boolean brought(double away, boolean unseen) {
        return away > ChildRules.CATCH_UP || away > LAGS && unseen;
    }

    private static int mixed(int id, long turn) {
        long h = (id * 0x9E3779B97F4A7C15L ^ turn * 0xC2B2AE3D27D4EB4FL) * 0xBF58476D1CE4E5B9L;
        return (int) (h >>> 40) & 0xFFFFFF;
    }
}
