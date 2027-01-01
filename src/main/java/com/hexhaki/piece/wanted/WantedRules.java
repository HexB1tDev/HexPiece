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
package com.hexhaki.piece.wanted;

/**
 * The heat an island holds for a player (pure; WorldTests). Every crime on it ({@link Crime}: striking or killing a Marine, a townsperson, a
 * child; a robbery; a gun held on somebody) adds to it, up to {@link #MOST}, in {@link #LEVELS} levels of {@link #PER_LEVEL}. The hotter it
 * is, the more Marines are set on the player, and the likelier the Navy sends a warship (landing/LandingRules).
 *
 * <p>It cools. Out of the Marines' sight for {@link #QUIET}, with no new crime, the island cools a little at a time ({@link #COOL_EVERY});
 * away from it, it is forgotten within {@link #CLEARS_AFTER}; back sooner, it is as it was. A player the Marines bring down is even with
 * them.
 *
 * <p>6.0.7: no Marine appears out of nowhere. The free Marines already round the player (within {@link #RECRUIT}) are set on them; the rest
 * come by sea, or march in from a spot no player sees ({@link #NEAR} to {@link #FAR} out: {@link #bearing}; server/Arrivals).
 */
public final class WantedRules {
    public static final int LEVELS = 5;
    public static final int PER_LEVEL = 100;
    public static final int MOST = LEVELS * PER_LEVEL;
    /** Unseen by any Marine and quiet this long (ticks), and the island cools by one every so often (ticks): all of it in under nine minutes. */
    public static final long QUIET = 600L;
    public static final int COOL_EVERY = 20;
    /** Away from the island this long (ticks: three minutes) and it is cleared. */
    public static final long CLEARS_AFTER = 3600L;
    /** The islands' cells (world/IslandField.CELL), and how far round an island's middle counts as on it (its radius times REACH, plus). */
    public static final double CELL = 2800.0;
    public static final double REACH = 1.25;
    public static final double MARGIN = 200.0;
    /**
     * Where reinforcements come: this near to this far from the player, behind them first (at least BEHIND degrees off the way they
     * face), always on a spot no player sees (6.0.7: out of sight, far enough to walk in; server/Arrivals).
     */
    public static final double NEAR = 64.0;
    public static final double FAR = 104.0;
    public static final double BEHIND = 110.0;
    /** How near the Marines hunting a player are counted (blocks): as far as those walking in from FAR. */
    public static final double HUNTERS_RANGE = 112.0;
    /** 6.0.7: how near the free Marines already about are set on a wanted player (blocks), and how long they hunt them (ticks). */
    public static final double RECRUIT = 96.0;
    public static final long HUNT = 2400L;
    /**
     * How long after a blow the next one is still the same crime (ticks): a fight is one crime, whoever of the town or the Marines its blows
     * land on and however many a move strikes at once; each one killed in it weighs on its own.
     */
    public static final int STRUCK_ONCE = 60;

    /** What heats an island: the heat each adds. */
    public enum Crime {
        STRUCK_MARINE(10), KILLED_MARINE(40), KILLED_OFFICER(60), KILLED_CAPTAIN(100),
        /** One of those the Navy has sent after the player, beaten: to stand one's ground is hardly a crime, or every fight won would bring a worse one. */
        BEAT_HUNTER(5), BEAT_HUNTING_OFFICER(10), BEAT_HUNTING_CAPTAIN(20), STRUCK_TOWNSFOLK(8), KILLED_TOWNSFOLK(40),
        KILLED_CHILD(120),
        /** 5.4.9: a townsperson robbed (or the robbery reported to a Marine: npc/Robbery). */
        ROBBED_TOWNSFOLK(25),
        /** A gun held on somebody of the town before the street or the Marines (server/HoldupServer). */
        THREATENED_TOWNSFOLK(8);

        public final int heat;

        Crime(int heat) {
            this.heat = heat;
        }

        /** A Marine killed, by its rank (0 grunt, 1 officer, 2 captain). */
        public static Crime killedMarine(int rank) {
            return rank >= 2 ? KILLED_CAPTAIN : rank == 1 ? KILLED_OFFICER : KILLED_MARINE;
        }

        /** ... one who had come for the player. */
        public static Crime beatHunter(int rank) {
            return rank >= 2 ? BEAT_HUNTING_CAPTAIN : rank == 1 ? BEAT_HUNTING_OFFICER : BEAT_HUNTER;
        }
    }

    private WantedRules() {
    }

    /** The level of {@code heat}: 1 from the first crime, one more each PER_LEVEL, LEVELS at most. */
    public static int level(int heat) {
        return heat <= 0 ? 0 : Math.min(LEVELS, (heat + PER_LEVEL - 1) / PER_LEVEL);
    }

    /** {@code heat} as its gauge reads it: 0 to 100, never 0 while there is any. */
    public static int percent(int heat) {
        return heat <= 0 ? 0 : Math.max(1, Math.min(100, (int) Math.round(heat * 100.0 / MOST)));
    }

    /** What is left of {@code heat} a second later, {@code quiet} ticks after the last crime or the last Marine who saw them. */
    public static int cooler(int heat, long quiet) {
        return quiet < QUIET ? heat : Math.max(0, heat - 1);
    }

    /** {@code heat} after {@code crime}. */
    public static int add(int heat, Crime crime) {
        return Math.min(MOST, Math.max(0, heat) + crime.heat);
    }

    /** The heat {@code percent} of the gauge stands for (the command's). */
    public static int heatOf(int percent) {
        return (int) Math.round(Math.max(0, Math.min(100, percent)) * MOST / 100.0);
    }

    /** The island (its cell) at (x, z), as one number. */
    public static long island(double x, double z) {
        long i = (long) Math.floor(x / CELL);
        long j = (long) Math.floor(z / CELL);
        return (i << 32) ^ (j & 0xFFFFFFFFL);
    }

    /** The cell's (i, j) of an island number. */
    public static int[] cell(long island) {
        return new int[] {(int) (island >> 32), (int) island};
    }

    /**
     * Whether (x, z) is on {@code island}: in its cell and, if the cell holds an island ({@code shape}: world/IslandField.held's middle x,
     * z and radius), within its radius times REACH plus MARGIN of its middle (its shores and the water just off them).
     */
    public static boolean on(double x, double z, long island, double[] shape) {
        if (island(x, z) != island) {
            return false;
        }
        if (shape == null) {
            return true;
        }
        double dx = x - shape[0];
        double dz = z - shape[1];
        return Math.sqrt(dx * dx + dz * dz) <= shape[2] * REACH + MARGIN;
    }

    /** How far it has cooled (0 just left, 1 cleared) {@code away} ticks after leaving. */
    public static double cooled(long away) {
        return Math.max(0.0, Math.min(1.0, away / (double) CLEARS_AFTER));
    }

    /** Ticks between two calls on the Marines about at {@code level}. */
    public static int every(int level) {
        return new int[] {0, 1500, 1200, 1000, 800, 600}[Math.max(0, Math.min(LEVELS, level))];
    }

    /** How many are called on each time at {@code level}. */
    public static int squad(int level) {
        return new int[] {0, 1, 2, 2, 3, 4}[Math.max(0, Math.min(LEVELS, level))];
    }

    /** The most Marines hunting the player at once at {@code level} (no more are called while so many are near). */
    public static int hunters(int level) {
        return new int[] {0, 2, 3, 5, 7, 10}[Math.max(0, Math.min(LEVELS, level))];
    }

    /**
     * The most Marine warships about one player at once at {@code level}, whatever sent them: the one that lands her Marines, those that close the
     * island off, those met at sea. One up to the third level, two at the fourth, three at the fifth.
     */
    public static int warships(int level) {
        return level <= 3 ? 1 : level == 4 ? 2 : 3;
    }

    /**
     * The bearing (degrees, as the player's yaw: 0 is +Z) reinforcements come from, for a player facing {@code yaw}: behind them, at least
     * BEHIND off the way they face, {@code roll} (0..1) picking where in that arc.
     */
    public static double bearing(double yaw, double roll) {
        double spread = 180.0 - BEHIND;
        return yaw + 180.0 + (roll * 2.0 - 1.0) * spread;
    }

    /** How far off the way they face (degrees, 0 to 180) a bearing is. */
    public static double off(double yaw, double bearing) {
        double d = ((bearing - yaw) % 360.0 + 540.0) % 360.0 - 180.0;
        return Math.abs(d);
    }
}
