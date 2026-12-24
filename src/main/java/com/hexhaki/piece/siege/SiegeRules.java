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
package com.hexhaki.piece.siege;

import com.hexhaki.piece.Faction;
import com.hexhaki.piece.npc.WarlordRules.Who;

/**
 * Taking an island (pure): the flag raised at its town climbs its pole while the one who raised it, or one of their crew, holds the ground
 * round it, slower while a foe stands at its foot. Three waves come for it, each stronger than the last; with the flag at the top the
 * other side's commander comes down on it, and whoever beats him owns the island. Left alone too long, or beaten back, the flag is struck
 * and the island is on its guard a while. The more islands someone holds, the harder the next one is fought for.
 */
public final class SiegeRules {
    /** The ground to hold: this far round the flag (blocks), and how far above and below it. */
    public static final double RING = 32.0;
    public static final double HEIGHT = 24.0;
    /** A foe this near the flag slows it (blocks), to this share of its pace. */
    public static final double FOOT = 7.0;
    public static final double SLOWED = 0.4;
    /** From the flag's planting to the first wave (ticks). */
    public static final int READY = 200;
    /** How long the ground is held for the flag to reach the top (ticks). */
    public static final int HOLD = 3600;
    public static final int WAVES = 3;
    /** From the last of the flag's climb to the commander's coming (ticks): long enough to be told, and to look up. */
    public static final int OMEN = 60;
    /** No one left to hold it for so long: the flag is struck (ticks). */
    public static final int AWAY = 1200;
    /** How long an island that was held against someone is on its guard (ticks). */
    public static final int GUARD = 6000;
    /** The most of its foes about at once, and how far from the flag they come ashore (blocks). */
    public static final int MOST = 14;
    public static final double NEAR = 17.0;
    public static final double FAR = 28.0;
    /** How much harder each island held already makes the next one's commander, and the most. */
    static final double STEP = 0.35;
    static final double HARDEST = 2.5;
    /** The ranks of each wave (npc/SeaRules: a grunt, an officer, a captain). */
    private static final int[][] RANKS = {{0, 0, 0, 1}, {0, 0, 1, 1, 0}, {0, 1, 1, 0, 2}};

    private SiegeRules() {
    }

    /** Who fights for an island someone of {@code by} wants: its owner's side ({@code owner}, null: no one's), else the one {@code by} is not. */
    public static Faction foes(Faction by, Faction owner) {
        if (owner != null && owner.choice()) {
            return owner;
        }
        return by == Faction.MARINE ? Faction.PIRATE : Faction.MARINE;
    }

    /** The ranks of wave {@code n} (0 to 2) against {@code attackers} of a side, the one who raised the flag holding {@code held} islands. */
    public static int[] wave(int n, int attackers, int held) {
        int[] base = RANKS[Math.max(0, Math.min(RANKS.length - 1, n))];
        int more = 2 * Math.max(0, attackers - 1) + Math.min(3, Math.max(0, held));
        int[] out = new int[Math.min(MOST, base.length + more)];
        for (int i = 0; i < out.length; i++) {
            out[i] = i < base.length ? base[i] : (i - base.length) % 3 == 2 ? Math.min(2, n) : (i - base.length + n) % 2;
        }
        return out;
    }

    /** The flag's height (0 to 1) at which wave {@code n} comes. */
    public static double comes(int n) {
        return n / (double) WAVES;
    }

    /** How many waves have come by the time the flag is {@code up} (0 to 1). */
    public static int due(double up) {
        int n = 0;
        while (n < WAVES && up >= comes(n)) {
            n++;
        }
        return n;
    }

    /** How far the flag climbs in {@code ticks} (of its whole way) with someone {@code holding} the ground and {@code foes} at its foot. */
    public static double climbs(int ticks, boolean holding, int foes) {
        return !holding ? 0.0 : ticks / (double) HOLD * (foes > 0 ? SLOWED : 1.0);
    }

    /** How many times his table's strength the commander has against someone who holds {@code held} islands. */
    public static double might(int held) {
        return Math.min(HARDEST, 1.0 + STEP * Math.max(0, held));
    }

    /** Who comes: for the Marines one of their two admirals by {@code roll}, for the pirates their captain. */
    public static Who commander(Faction foes, int roll) {
        return foes == Faction.PIRATE ? Who.BLACKMAW : Math.floorMod(roll, 2) == 0 ? Who.STEELE : Who.HALE;
    }

    /** Whether (dx, dy, dz) from the flag is on the ground to hold. */
    public static boolean holds(double dx, double dy, double dz) {
        return dx * dx + dz * dz <= RING * RING && Math.abs(dy) <= HEIGHT;
    }

    /** What stands in the way of raising a flag, or "" for nothing. */
    public static String refused(Faction by, Faction owner, boolean mates, boolean home, boolean atWar, int guardTicks) {
        if (!by.choice()) {
            return "Choose a side first: only pirates and Marines take islands";
        }
        if (mates) {
            return "It belongs to one of your crew";
        }
        if (atWar) {
            return "A fight for an island is already on";
        }
        if (owner == Faction.MARINE && by == Faction.MARINE) {
            return "Marines do not take what the Marines hold";
        }
        if (owner != null && !home) {
            return "Its owner is away: no one is there to fight for it";
        }
        if (guardTicks > 0) {
            int minutes = (guardTicks + 1199) / 1200;
            return "Its people are on their guard for " + minutes + (minutes == 1 ? " more minute" : " more minutes");
        }
        return "";
    }
}
