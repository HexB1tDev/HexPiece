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
package com.hexhaki.piece.npc;

import com.hexhaki.piece.Faction;
import com.hexhaki.piece.style.FightingStyle;
import com.hexhaki.piece.sword.Katana;

/**
 * 2.1.1: the pirates' and marines' numbers (pure, tested): their looks (tools/npc_skins.py paints <side>_<look>.png in this order), ranks,
 * styles, toughness, and how often patrols come.
 */
public final class SeaRules {
    /** Each look: {rank, female (1) or not (0)}; the same for both sides. */
    public static final int[][] LOOKS = {{0, 0}, {0, 0}, {0, 1}, {0, 1}, {1, 0}, {1, 1}, {2, 0}, {2, 1}, {0, 0}, {0, 1}, {1, 0}, {1, 1},
        {0, 0}, {0, 0}, {0, 0}, {0, 1}, {0, 1}, {0, 1}, {1, 0}, {1, 0}, {1, 1}, {1, 1}, {2, 0}, {2, 1}};
    public static final String[][] TITLES = {{"Pirate", "Pirate Officer", "Pirate Captain"}, {"Marine", "Marine Lieutenant", "Marine Captain"}};
    /** Health, speed and style mastery by rank (grunt, officer, captain). */
    public static final double[] HEALTH = {26.0, 44.0, 80.0};
    public static final double[] SPEED = {0.3, 0.31, 0.32};
    public static final int[] MASTERY = {150, 450, 800};
    /** Patrols: one is tried for each player every PATROL_EVERY ticks with PATROL_CHANCE, never past CROWD fighters within CROWD_RANGE. */
    public static final int PATROL_EVERY = 600;
    public static final float PATROL_CHANCE = 0.12F;
    /** The share of a held island's patrols that are its holders', and how much rarer patrols are where no one holds the land. */
    static final double HOLDERS = 0.85;
    static final float FREE_LAND = 0.5F;

    /** The chance of a patrol on an island of {@code side} (world/IslandSide). */
    public static float patrolChance(int side) {
        return side == com.hexhaki.piece.world.IslandSide.FREE ? PATROL_CHANCE * FREE_LAND : PATROL_CHANCE;
    }

    /**
     * Whose patrol a player of {@code own} meets on an island of {@code side}: the Marines' where the Marines hold it, pirates where they
     * haunt it, on free land the other side's more often than not. {@code roll} 0 to 1.
     */
    public static Faction patrolSide(int side, Faction own, double roll) {
        if (side == com.hexhaki.piece.world.IslandSide.MARINE) {
            return roll < HOLDERS ? Faction.MARINE : Faction.PIRATE;
        }
        if (side == com.hexhaki.piece.world.IslandSide.PIRATE) {
            return roll < HOLDERS ? Faction.PIRATE : Faction.MARINE;
        }
        if (own.choice()) {
            return roll < 0.8 ? own.enemy() : own;
        }
        return roll < 0.5 ? Faction.PIRATE : Faction.MARINE;
    }

    public static final int CROWD = 6;
    public static final double CROWD_RANGE = 64.0;
    /**
     * 6.0.7: a patrol stands up this near to this far from the player, on a spot no player sees (server/Arrivals), and marches through
     * their ground: to a spot up to PATROL_PAST beyond them and PATROL_WIDE to a side, for at most PATROL_MARCH ticks.
     */
    public static final double PATROL_NEAR = 64.0;
    public static final double PATROL_FAR = 100.0;
    public static final double PATROL_PAST = 24.0;
    public static final double PATROL_WIDE = 16.0;
    public static final long PATROL_MARCH = 1800L;
    /** How far a fighter sees a foe, and where it gives up the chase. */
    public static final double SIGHT = 18.0;
    public static final double CHASE = 32.0;
    /** How close it closes in before throwing a blow. */
    public static final double STRIKE = 2.7;

    private SeaRules() {
    }

    public static boolean female(int look) {
        return LOOKS[Math.floorMod(look, LOOKS.length)][1] == 1;
    }

    public static int rankOf(int look) {
        return LOOKS[Math.floorMod(look, LOOKS.length)][0];
    }

    /** {@code look}, or if somebody near wears it ({@code worn}) the next of its rank that nobody does; {@code look} when all are worn. */
    public static int fresh(int look, java.util.function.IntPredicate worn) {
        int at = Math.floorMod(look, LOOKS.length);
        for (int i = 0; i < LOOKS.length; i++) {
            int next = (at + i) % LOOKS.length;
            if (LOOKS[next][0] == LOOKS[at][0] && !worn.test(next)) {
                return next;
            }
        }
        return at;
    }

    /** A look of {@code rank}, the {@code pick}-th of those that have it (wrapping). */
    public static int look(int rank, int pick) {
        int count = 0;
        for (int[] look : LOOKS) {
            if (look[0] == rank) {
                count++;
            }
        }
        int wanted = Math.floorMod(pick, Math.max(1, count));
        for (int i = 0; i < LOOKS.length; i++) {
            if (LOOKS[i][0] == rank && wanted-- == 0) {
                return i;
            }
        }
        return 0;
    }

    /**
     * The styles a side fights with: pirates kick and (2.1.4) carry katanas (two in five); marines use the Six Powers. 3.5.7: no more
     * Fishman Karate (removed) nor Iron Fist (no moves until it is remade).
     */
    public static FightingStyle[] styles(Faction side) {
        return side == Faction.MARINE ? new FightingStyle[] {FightingStyle.SIX_POWERS}
            : new FightingStyle[] {FightingStyle.BLACK_LEG, FightingStyle.BLACK_LEG, FightingStyle.BLACK_LEG, FightingStyle.SWORDSMAN,
                FightingStyle.SWORDSMAN};
    }

    /**
     * A pirate swordsman's blade, always one of the crews' own ({@link Katana#patrol}): a grunt's common, a captain's uncommon, an
     * officer's either, the blade by {@code pick}. A rare one is no patrol's: whoever sees one is looking at treasure.
     */
    public static Katana katana(int rank, int pick) {
        java.util.List<Katana> fit = new java.util.ArrayList<>();
        for (Katana katana : Katana.values()) {
            if (katana.patrol() && (rank == 1 || katana.rank() == (rank == 0 ? 0 : 1))) {
                fit.add(katana);
            }
        }
        return fit.get(Math.floorMod(pick, fit.size()));
    }

    /**
     * 4.5.3 (the owner: "Pirates and Marines will also now spawn with different ranks, just like the players the higher the rank the higher
     * their rarity. Yonko, King Of The Pirates, Admiral and Fleet Admiral ARE LOCKED for player and special NPCS only"): an
     * NPC's rank in the players' tables (PieceRules: 0 Grunt or Recruit to 5 Warlord or Vice Admiral; never the locked four), inside its
     * look's tier (a grunt's look Grunt or Novice, Recruit or Seaman; an officer's Rookie or Dangerous, Petty Officer or Lieutenant; a
     * captain's Super-Nova or Warlord, Captain or Vice Admiral), the higher of the two the rarer ({@link #HIGHER}); the tiers themselves
     * are rarer upward (a patrol's grunts, sometimes an officer, now and then a captain: {@link #patrol}).
     */
    public static final double[] HIGHER = {0.3, 0.3, 0.22};

    public static int seaRank(int tier, double roll) {
        int t = Math.max(0, Math.min(2, tier));
        return Math.min(com.hexhaki.piece.PieceRules.LOCKED - 1, 2 * t + (roll < HIGHER[t] ? 1 : 0));
    }

    /** The look tier (0 grunt, 1 officer, 2 captain) an NPC rank belongs to. */
    public static int tierOf(int seaRank) {
        return Math.max(0, Math.min(2, seaRank / 2));
    }

    /** An NPC's name: its rank in the players' table under their side's symbol and in its colour, as before a player's name (chat/Markup). */
    public static String seaTitle(Faction side, int seaRank) {
        String name = com.hexhaki.piece.PieceRules.rankName(side, Math.max(0, Math.min(com.hexhaki.piece.PieceRules.LOCKED - 1, seaRank)));
        return com.hexhaki.piece.chat.ChatName.side(side) + name;
    }

    /** Its health: its tier's, a fifth more for the higher rank of the tier. */
    public static double health(int seaRank) {
        return HEALTH[tierOf(seaRank)] * (seaRank % 2 == 1 ? 1.2 : 1.0);
    }

    public static String title(Faction side, int rank) {
        return TITLES[side == Faction.MARINE ? 1 : 0][Math.max(0, Math.min(2, rank))];
    }

    /**
     * Whether those of {@code side} go for a player under {@code flag} on sight: under the other side's, and, for the Marines, with a price on
     * their head. Nobody without a bounty is worth their while (a crime or a blow of the player's own is another matter: WantedServer.hunted,
     * SeaFighter.grudged).
     */
    public static boolean after(Faction side, Faction flag, long bounty) {
        return flag == side.enemy() && (side != Faction.MARINE || bounty > 0L);
    }

    /** How often a patrol of each sea (world/Seas.Sea) is a captain's, and an officer's or a captain's. */
    static final double[] CAPTAINS = {0.08, 0.14, 0.3};
    static final double[] OFFICERS = {0.35, 0.5, 0.8};

    /** A patrol's ranks: two or three grunts, sometimes an officer, now and then a captain; both the more often the farther the sea. */
    public static int[] patrol(com.hexhaki.piece.world.Seas.Sea sea, double roll, double size) {
        int grunts = size < 0.5 ? 2 : 3;
        if (roll < CAPTAINS[sea.ordinal()]) {
            return sea == com.hexhaki.piece.world.Seas.Sea.NEW_WORLD ? new int[] {2, 1, 1, 0} : new int[] {2, 1, 0};
        }
        if (roll < OFFICERS[sea.ordinal()]) {
            int[] ranks = new int[grunts];
            ranks[0] = 1;
            return ranks;
        }
        return new int[grunts];
    }
}
