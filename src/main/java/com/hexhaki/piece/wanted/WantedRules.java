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
 * 4.2.9: the wanted level's rules (pure; WorldTests), stars as in a crime game. Crimes on an island ({@link Crime}: striking or killing a
 * Marine, a townsperson, a child) heat that island for the player, up to {@link #STARS} stars ({@link #PER_STAR} heat a star). On it, the
 * stars stay and Marines keep coming ({@link #every}, {@link #squad}); every Marine that sees them hunts them. Away from it, the stars
 * cool: {@link #CLEARS_AFTER} away and they are gone; back sooner, they are as they were.
 *
 * <p>6.0.7: no Marine appears out of nowhere. The free Marines already round the player (within {@link #RECRUIT}) are set on them first;
 * only the rest of a squad is called in, and it comes from a spot no player sees ({@link #NEAR} to {@link #FAR} out, behind the player
 * first: {@link #bearing}; server/Arrivals) and walks in (npc/SeaFighter.hunt).
 */
public final class WantedRules {
    public static final int STARS = 5;
    public static final int PER_STAR = 100;
    public static final int MOST = STARS * PER_STAR;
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
    /** How long a struck townsperson or Marine counts once (ticks): a flurry of blows is one crime. */
    public static final int STRUCK_ONCE = 60;

    /** What heats an island: the heat each adds. */
    public enum Crime {
        STRUCK_MARINE(20), KILLED_MARINE(100), KILLED_OFFICER(140), KILLED_CAPTAIN(200), STRUCK_TOWNSFOLK(25), KILLED_TOWNSFOLK(120),
        KILLED_CHILD(250),
        /** 5.4.9: a townsperson robbed (or the robbery reported to a Marine: npc/Robbery). */
        ROBBED_TOWNSFOLK(40),
        /** A gun held on somebody of the town before the street or the Marines (server/HoldupServer). */
        THREATENED_TOWNSFOLK(15);

        public final int heat;

        Crime(int heat) {
            this.heat = heat;
        }

        /** A Marine killed, by its rank (0 grunt, 1 officer, 2 captain). */
        public static Crime killedMarine(int rank) {
            return rank >= 2 ? KILLED_CAPTAIN : rank == 1 ? KILLED_OFFICER : KILLED_MARINE;
        }
    }

    private WantedRules() {
    }

    /** The stars for {@code heat}: one from the first crime, one more each PER_STAR, STARS at most. */
    public static int stars(int heat) {
        return heat <= 0 ? 0 : Math.min(STARS, (heat + PER_STAR - 1) / PER_STAR);
    }

    /** {@code heat} after {@code crime}. */
    public static int add(int heat, Crime crime) {
        return Math.min(MOST, Math.max(0, heat) + crime.heat);
    }

    /** The heat {@code stars} stars stand for (the command's). */
    public static int heatOf(int stars) {
        return Math.max(0, Math.min(STARS, stars)) * PER_STAR;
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

    /** Ticks between reinforcements at {@code stars}. */
    public static int every(int stars) {
        return new int[] {0, 1200, 900, 700, 500, 360}[Math.max(0, Math.min(STARS, stars))];
    }

    /** How many come each time at {@code stars}. */
    public static int squad(int stars) {
        return new int[] {0, 2, 3, 4, 5, 6}[Math.max(0, Math.min(STARS, stars))];
    }

    /** The most Marines hunting the player at once at {@code stars} (no more come while so many are near). */
    public static int hunters(int stars) {
        return stars <= 0 ? 0 : 2 + 3 * Math.min(STARS, stars);
    }

    /** The rank of the {@code i}th of a squad at {@code stars}: a captain leads from four stars, officers from two. */
    public static int rank(int stars, int i) {
        if (stars >= 4 && i == 0) {
            return 2;
        }
        return stars >= 2 && i <= (stars >= 4 ? 2 : 0) ? 1 : 0;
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
