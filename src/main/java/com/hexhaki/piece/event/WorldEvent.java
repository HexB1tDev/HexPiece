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
package com.hexhaki.piece.event;

/**
 * The owner's Progression list, part 4 (phase 6): "randomized server-wide events with limited participation windows ... countdowns,
 * participation requirements, objectives, difficulty scaling and contribution-based rewards. Support cooperative participation
 * between crew members." The eleven events of the owner's list, as data: what each is, where it happens, who its objective is for, its
 * defaults (every one of them in config/hexpiece-progression.json's "events": progress/ProgressConfig). Server: server/WorldEvents.
 */
public enum WorldEvent {
    SEA_BEASTS("Sea Beast Invasion", "Powerful sea beasts have risen in these waters. Beat them back before they scatter.",
        Where.SEA, Goal.ALL, 20, 15, 1600, 18, "minecraft:diamond", 2),
    BLOCKADE("Marine Blockade", "Marine ships have closed round an island. Pirates: sink them or slip ashore. Marines: hold the line.",
        Where.ISLAND, Goal.PIRATE, 30, 15, 1800, 20, "hexhaki:triple_turret_kit", 1),
    RAID("Pirate Raid", "Pirates are raiding an island's townsfolk. Drive every raider off. Pirates may join the plunder instead.",
        Where.ISLAND, Goal.NOT_PIRATE, 15, 12, 1200, 14, "minecraft:golden_apple", 2),
    TREASURE_FLEET("Treasure Fleet", "A treasure ship heavy with rare crates is under way. Sink her and reel in what she carries.",
        Where.SEA, Goal.ALL, 20, 15, 1500, 16, "minecraft:diamond", 3),
    FRUIT_EXPEDITION("Devil Fruit Expedition", "A map to a rare devil fruit waits on an island: the first ashore takes it. Dig up the "
        + "fruit before time runs out.", Where.ISLAND, Goal.ALL, 25, 20, 1400, 16, "minecraft:diamond", 2),
    MANHUNT("Manhunt", "A notorious pirate is hiding on an island. Hunt him down. Pirates on that island: escape the Marines sent "
        + "after you.", Where.ISLAND, Goal.ALL, 30, 12, 1500, 16, "minecraft:diamond", 2),
    COOKING("Cooking Festival", "The seas are cooking together: make the festival's five dishes, as many as you can.",
        Where.ANYWHERE, Goal.ALL, 1, 20, 900, 10, "hexhaki:cookbook", 1),
    RESCUE("Emergency Rescue", "A ship is sinking. Climb aboard and mend her hull with planks before she goes down.",
        Where.SEA, Goal.ALL, 10, 10, 1000, 12, "minecraft:diamond", 1),
    NAVAL_BATTLE("Naval Battle", "Two fleets have met at sea. Join your side and sink the other's ships.",
        Where.SEA, Goal.SIDES, 40, 15, 2000, 22, "hexhaki:triple_turret_kit", 1),
    FESTIVAL("Island Festival", "An island is celebrating. Trade, cook, talk with its folk and give gifts there. No robbing!",
        Where.ISLAND, Goal.ALL, 1, 20, 900, 10, "minecraft:cake", 1),
    MERCHANT_FLEET("Merchant Fleet", "Merchant ships have anchored off an island with rare goods, ingredients and ship fittings. "
        + "Board them and buy.", Where.COAST, Goal.ALL, 1, 20, 700, 6, "hexhaki:deck_cannon_kit", 1);

    /** Where an event happens. */
    public enum Where {
        /** Open sea, away from every island. */
        SEA,
        /** On an island (its shape from the world's seed: world/IslandField). */
        ISLAND,
        /** The sea just off an island's shore. */
        COAST,
        /** Anywhere at all (no place to go). */
        ANYWHERE
    }

    /** Whose objective it is (the success bonus: {@link EventRules#SUCCESS}). */
    public enum Goal {
        /** Everyone's. */
        ALL,
        /** The pirates' (the Marines' is its failure: they hold). */
        PIRATE,
        /** Everyone's but the pirates' (the pirates' is its failure). */
        NOT_PIRATE,
        /** Each side's against the other (the winning side's). */
        SIDES
    }

    public final String title;
    public final String about;
    public final Where where;
    public final Goal goal;
    /** The defaults: the least level to take part, its length (real minutes), the XP and emeralds of an average share, the top hand's prize. */
    public final int level;
    public final int minutes;
    public final double xp;
    public final int emeralds;
    public final String prize;
    public final int prizeCount;

    WorldEvent(String title, String about, Where where, Goal goal, int level, int minutes, double xp, int emeralds, String prize,
        int prizeCount) {
        this.title = title;
        this.about = about;
        this.where = where;
        this.goal = goal;
        this.level = level;
        this.minutes = minutes;
        this.xp = xp;
        this.emeralds = emeralds;
        this.prize = prize;
        this.prizeCount = prizeCount;
    }

    /** Its key in the config ("sea_beasts"). */
    public String key() {
        return this.name().toLowerCase(java.util.Locale.ROOT);
    }

    /** The event of {@code ordinal}, or null. */
    public static WorldEvent of(int ordinal) {
        return ordinal >= 0 && ordinal < values().length ? values()[ordinal] : null;
    }

    /** What its objective asks, as the tab and the HUD say it ({@code target}: the event's own count). */
    public String objective(int target) {
        return switch (this) {
            case SEA_BEASTS -> "Sea beasts beaten";
            case BLOCKADE -> "Blockade ships sunk";
            case RAID -> "Raiders driven off";
            case TREASURE_FLEET -> "The treasure ship sunk";
            case FRUIT_EXPEDITION -> "The fruit dug up";
            case MANHUNT -> "The wanted pirate beaten";
            case COOKING -> "Festival dishes cooked";
            case RESCUE -> "Her hull mended (%)";
            case NAVAL_BATTLE -> "Enemy ships sunk";
            case FESTIVAL -> "The island's cheer";
            case MERCHANT_FLEET -> "Goods bought";
        };
    }

    /** How one helps, by side ({@code side}: "PIRATE", "MARINE" or ""), for the tab. */
    public String how(String side) {
        boolean pirate = "PIRATE".equals(side);
        return switch (this) {
            case SEA_BEASTS -> "Hurt and beat the beasts: the harder you hit, the bigger your share.";
            case BLOCKADE -> pirate ? "Hit and sink the Marine ships, or set foot on the island past them."
                : "Beat pirates near the island while the blockade holds.";
            case RAID -> pirate ? "Rob the island's townsfolk while the raid lasts." : "Hurt and beat the raiders.";
            case TREASURE_FLEET -> "Hit and sink the treasure ship, then reel in her crates.";
            case FRUIT_EXPEDITION -> "Reach the island first for the map, then dig up the fruit.";
            case MANHUNT -> pirate ? "Hunt the wanted pirate, or survive on the island while Marines hunt you."
                : "Hurt and beat the wanted pirate and his guards.";
            case COOKING -> "Cook the festival's dishes (the first time you ever cook one counts double).";
            case RESCUE -> "Board her and mend her hull with planks in hand.";
            case NAVAL_BATTLE -> pirate ? "Hit and sink the Marine fleet's ships." : "MARINE".equals(side)
                ? "Hit and sink the pirate fleet's ships." : "Hit and sink either fleet's ships.";
            case FESTIVAL -> "On the island: trade, cook, talk, befriend and give gifts. Robbing costs you.";
            case MERCHANT_FLEET -> "Board a merchant ship and buy from her merchant.";
        };
    }
}
