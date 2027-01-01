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
package com.hexhaki.piece.fleet;

/**
 * 5.3.8, the sea's own ships (the sea exploration plan: enemy crews on randomized ships under randomized flags; a ship the sea brings
 * is never the player's to sail and goes when the player leaves her far behind, while a player's own ship never goes; the biggest
 * Marine and pirate ships are the rarest), pure: where and how often they come, which hull, how fitted, painted and flagged, how many aboard, how they sail, and
 * when they go. The server's half is server/SeaShipsServer; the ship's own half is FleetShip.natural (never a player's: no helm, no gun,
 * no chest, no bed, no hammer for a player aboard her).
 */
public final class SeaShips {
    private SeaShips() {
    }

    // ------------------------------------------------------------------------------------------------------------ where and how often

    /**
     * 5.4.2: ships come rarely, likelier the hotter it is for a player, and only near an island: each player at sea is looked
     * round for a new ship once a minute, and only near an island (land within {@link #ISLAND_NEAR} of them, at least {@link #LAND_SEEN}
     * of the columns looked at: server/SeaShipsServer.nearLand); then with {@link #chance} by the heat there
     * (wanted/WantedRules.level), Marines the likelier the more of it ({@link #marine}). (Before: every half minute, two in five, anywhere at sea.)
     * 6.0.7: only while the player sails (server/SeaShipsServer), every minute and a half of sailing, about one ship in half an hour
     * under sail by an island with no heat.
     */
    public static final int TRY_EVERY = 1800;
    public static final double ISLAND_NEAR = 160.0;
    public static final int LAND_SEEN = 3;
    /**
     * The chance of a ship a try with no heat, and what each level of it adds; never more than {@link #MOST_CHANCE}. With no heat a ship is a
     * sight: about one in half an hour under sail by an island, and fewer on the open sea ({@link #OPEN_SEA} of it). A hunted player
     * meets more of them, the hotter the more.
     */
    public static final double BASE_CHANCE = 0.05;
    public static final double HEAT_CHANCE = 0.03;
    public static final double MOST_CHANCE = 0.5;
    /** 5.5.1: out of sight of land, the chance is this share of it. */
    public static final double OPEN_SEA = 0.6;
    /**
     * 6.0.7: two of the sea's own ships of the two sides that meet fight in this share of meetings; the rest pass one another by. Decided
     * once for the pair (by {@link #atWar}), so the two agree and it never changes while they are about.
     */
    public static final double AT_WAR = 0.25;

    /** Whether the two of the sea's own ships whose ids are {@code a} and {@code b} (either order) are at war: AT_WAR of pairs. */
    public static boolean atWar(long a, long b) {
        long h = (a ^ b) * 0x9E3779B97F4A7C15L;
        h ^= h >>> 31;
        h *= 0xBF58476D1CE4E5B9L;
        h ^= h >>> 29;
        return Math.floorMod(h, 1000L) < Math.round(AT_WAR * 1000.0);
    }

    /**
     * 5.5.1: not every ship hunts the player: some pass by on their way, and passenger ships carry townsfolk who can be robbed or sunk.
     * What a ship of the sea's is. HUNTING: she takes the players her side hunts for foes (as before); PASSING: a warship on her way, who fights
     * only a ship that fires on her (and her side's own war with the other's ships); CIVILIAN: a passenger ship, unarmed, townsfolk aboard
     * (robbed as any townsperson is: npc/Robbery), no one's foe, who sails on with no helmsman of the sea's crews.
     */
    public static final int HUNTING = 0;
    public static final int PASSING = 1;
    public static final int CIVILIAN = 2;
    /** Of the ships that come with no heat: civilians' share (fewer the hotter: a hunted player meets warships); warships passing. */
    public static final double CIVILIAN_SHARE = 0.25;
    public static final double PASSING_SHARE = 0.5;

    /** What a new ship of the sea's is, by two rolls in [0, 1) and the {@code heat} (its level) there. */
    public static int kind(double roll, double roll2, int heat) {
        double civilians = CIVILIAN_SHARE * Math.max(0.0, 1.0 - 0.18 * Math.max(0, Math.min(5, heat)));
        if (roll < civilians) {
            return CIVILIAN;
        }
        return roll2 < PASSING_SHARE * Math.max(0.0, 1.0 - 0.2 * Math.max(0, Math.min(5, heat))) ? PASSING : HUNTING;
    }

    /** 5.5.1: a passenger ship's passengers by her size (her hull's tier). */
    public static int passengers(int tier) {
        return 3 + 2 * Math.max(0, tier - 1);
    }

    /** The chance of a ship a try for a player with {@code heat} (its level, 0 to 5) where they are. */
    public static double chance(int heat) {
        return Math.min(MOST_CHANCE, BASE_CHANCE + HEAT_CHANCE * Math.max(0, Math.min(5, heat)));
    }

    /** The share of Marine ships for a player with {@code heat}: half with none, 0.08 more a level (0.9 at five). */
    public static double marine(int heat) {
        return 0.5 + 0.08 * Math.max(0, Math.min(5, heat));
    }
    /** A new ship comes up this far from the player (blocks, level): far enough to be seen coming, near enough to be met. */
    public static final double NEAR = 72.0;
    public static final double FAR = 112.0;
    /**
     * The sea's ships within {@link #AROUND} of a player, whatever sent them, past which none comes of its own: {@link #MOST_AROUND}; in a
     * whole level at most {@link #MOST}. As far as a ship is seen: one on the horizon counts.
     */
    public static final double AROUND = 288.0;
    public static final int MOST_AROUND = 2;
    public static final int MOST = 16;
    /** Never within this of the world's spawn (its harbour is for the players' own ships). */
    public static final double HOME = 320.0;
    /** The sea under her: at least this deep everywhere under her hull, and open this wide round her (blocks). */
    public static final int DEPTH = 5;
    public static final double ROOM = 6.0;
    /** A player at sea: on open water (in it, over it, or aboard a ship), so ships never come for someone walking inland. */
    public static final int SEA_UNDER = 4;

    // ------------------------------------------------------------------------------------------------------------ when they go

    /**
     * She goes (with everyone of her crew) once no player has been within {@link #GONE} of her for {@link #GONE_AFTER} ticks (where the
     * world still ticks her that far from everyone); and she is never saved: when the world lets go of her waters (every player far
     * beyond them, or gone from the game) she goes with them, her crew too. Player-owned ships are saved and never go.
     */
    public static final double GONE = 192.0;
    public static final int GONE_AFTER = 600;

    /** Whether she should go, {@code alone} ticks with no player within {@link #GONE}. */
    public static boolean gone(int alone) {
        return alone >= GONE_AFTER;
    }

    /**
     * No ship stays for good: one with nothing to do here (no foe, no errand) for {@link #STAYS} ticks, and one whose errand is over at
     * once, stands out to sea, away from whoever is nearest, and is off the sea {@link #LEFT} blocks from everybody with nobody looking.
     */
    public static final int STAYS = 4800;
    public static final double LEFT = 104.0;
    /** One shut in by the land, {@link #LINGERS} ticks on her way out and still not off: {@link #LEFT_SHUT} blocks are enough. */
    public static final int LINGERS = 2400;
    public static final double LEFT_SHUT = 40.0;
    /**
     * The world moves a ship only so far from the players, and a ship that has sailed past that lies there as if at anchor, in sight, for
     * as long as they stay: {@link #FROZEN} ticks without having moved she is gone as soon as nobody looks, after {@link #FROZEN_SEEN}
     * whoever looks.
     */
    public static final int FROZEN = 100;
    public static final int FROZEN_SEEN = 600;

    /**
     * Whether one of the sea's own ships is taken off the sea now: {@code off} blocks from the nearest player, {@code still} ticks since
     * the world last moved her, {@code seen}: somebody has her in view, {@code leaving}: for how many ticks she has been on her way out
     * (below 0: she is not).
     */
    public static boolean over(double off, int still, boolean seen, int leaving) {
        return still >= FROZEN_SEEN || !seen && (still >= FROZEN || leaving >= 0 && off >= (leaving < LINGERS ? LEFT : LEFT_SHUT));
    }

    /** How long a wreck of the sea's own lies on the sea floor, and how long it takes to go down into it (ticks), how fast (blocks a tick). */
    public static final int WRECK_LIES = 1200;
    public static final int WRECK_GOES = 260;
    public static final double WRECK_DIVES = 0.12;

    // ------------------------------------------------------------------------------------------------------------ which ship

    /**
     * The three sizes (the line's tier) in each sea (world/Seas.Sea): in the East Blue the smallest most often and the biggest the rarest,
     * in the seas beyond more and more of the big ones.
     */
    public static final double[][] TIER_WEIGHT = {{0.62, 0.30, 0.08}, {0.42, 0.40, 0.18}, {0.22, 0.43, 0.35}};

    /** The tier (1 to 3) a roll (0 to 1) gives in {@code sea}. */
    public static int tier(com.hexhaki.piece.world.Seas.Sea sea, double roll) {
        double[] weights = TIER_WEIGHT[sea.ordinal()];
        double at = 0.0;
        for (int i = 0; i < weights.length; i++) {
            at += weights[i];
            if (roll < at) {
                return i + 1;
            }
        }
        return weights.length;
    }

    /** The hull of that size the sea's own ships of a side sail in, or null: never a captains' design ({@link ShipType#design}). */
    public static String hull(boolean pirate, int tier) {
        for (String id : ShipTypes.IDS) {
            ShipType t = ShipTypes.get(id);
            if (t != null && !t.design && (pirate ? "pirate" : "marine").equals(t.side) && t.tier == tier) {
                return id;
            }
        }
        return null;
    }

    /** Whether the side is the pirates' (a roll 0 to 1): half and half. */
    public static boolean pirate(double roll) {
        return roll < 0.5;
    }

    /** 5.4.2: whether the side is the pirates' (a roll 0 to 1) for a player with {@code heat} ({@link #marine}). */
    public static boolean pirate(double roll, int heat) {
        return roll >= marine(heat);
    }

    /**
     * Her crew by her tier (her helmsman and her deckhands; 5.4.2: fleet/CrewPosts), besides her officers: enough deckhands to man a
     * whole broadside (a flagship's 9 guns bearing one way: 10, not 8 as before).
     */
    public static int crew(int tier) {
        return tier <= 1 ? 3 : tier == 2 ? 5 : 10;
    }

    /** Every how many ticks one of her crew comes aboard, until all are: never a whole crew in one tick. */
    public static final int BOARD_EVERY = 2;

    /** Her crew's captain: one in the biggest, an officer in the middling, none in the smallest. */
    public static int officers(int tier) {
        return tier <= 1 ? 0 : 1;
    }

    // ------------------------------------------------------------------------------------------------------------ how she sails

    /**
     * Her sails while she cruises (1 to {@link ShipMotion#SAILS_MAX}). The sea's ships cruise slowly: one sail (about 1.7 blocks a second since 6.0.8's slower sails), not two; in a fight SeaBattle's.
     */
    public static final int CRUISE = 1;
    /** She keeps her heading this long (ticks) before she picks a new one, within {@link #VEER} degrees of it. */
    public static final int HOLD_MIN = 400;
    public static final int HOLD_MAX = 900;
    public static final double VEER = 70.0;
    /** She looks this far ahead of her bow for land or another hull (blocks), and turns away from what she finds. */
    public static final double LOOK = 18.0;
    /** The turns (degrees from her heading) she tries, nearest first, when her course runs into something. */
    public static final double[] TURNS = {45.0, -45.0, 90.0, -90.0, 135.0, -135.0, 180.0};
    /** Within this many degrees of her new heading she holds her rudder amidships. */
    public static final double ON_COURSE = 4.0;

    /** Her rudder (-1 to port, 0, 1 to starboard) to come from heading {@code yaw} to {@code want} (radians, Minecraft's yaw). */
    public static int rudder(double yaw, double want) {
        double d = Math.toDegrees(wrap(want - yaw));
        if (Math.abs(d) <= ON_COURSE) {
            return 0;
        }
        return d > 0 ? 1 : -1;
    }

    /** An angle brought within -PI .. PI. */
    public static double wrap(double a) {
        double t = (a + Math.PI) % (2.0 * Math.PI);
        if (t < 0.0) {
            t += 2.0 * Math.PI;
        }
        return t - Math.PI;
    }

    // ------------------------------------------------------------------------------------------------------------ her look

    /** Her name: a pirate crew's ship or a Marine one's, for {@code seed}. */
    /** 5.5.1: a passenger ship's name. */
    public static String civilianName(long seed) {
        int a = (int) Math.floorMod(seed, (long) CIVILIAN_NAMES.length);
        return CIVILIAN_NAMES[a];
    }

    static final String[] CIVILIAN_NAMES = {"Sea Lily", "Merry Gull", "Saltwind", "Morning Star", "Lucky Herring", "Harbour Belle",
        "Old Barnacle", "Calm Waters", "Golden Mackerel", "Wandering Tern", "Fair Wind", "Island Rose", "Silver Sprat", "Dawn Trader",
        "Patient Oyster", "Blue Heron"};

    public static String name(boolean pirate, long seed) {
        java.util.Random r = new java.util.Random(seed * 31L + 7L);
        if (pirate) {
            return PIRATE_FIRST[r.nextInt(PIRATE_FIRST.length)] + " " + PIRATE_SECOND[r.nextInt(PIRATE_SECOND.length)];
        }
        return MARINE_NAMES[r.nextInt(MARINE_NAMES.length)] + " " + (char) ('A' + r.nextInt(8)) + "-" + (10 + r.nextInt(90));
    }

    static final String[] PIRATE_FIRST = {"Black", "Crimson", "Rotten", "Howling", "Grinning", "Salted", "Drowned", "Wicked", "Iron",
        "Scarlet", "Hungry", "Laughing", "Cursed", "Rusty", "Bloody", "Thunder", "Gilded", "Mad", "Sea", "Bone"};
    static final String[] PIRATE_SECOND = {"Gull", "Kraken", "Serpent", "Widow", "Shark", "Marauder", "Revenge", "Fortune", "Hound",
        "Jackal", "Corsair", "Raven", "Tide", "Fang", "Barracuda", "Lantern", "Cutlass", "Skull", "Mermaid", "Storm"};
    static final String[] MARINE_NAMES = {"Justice", "Resolve", "Vigilant", "Steadfast", "Sentinel", "Bulwark", "Guardian", "Valor",
        "Order", "Warden", "Constant", "Tenacity"};
}
