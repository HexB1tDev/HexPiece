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
package com.hexhaki.piece.chore;

import java.util.List;

/**
 * What kind of thing something is, for whoever tidies the chests (pure, by its id): each kind has a chest of its own as far as there are chests enough,
 * in this order where two share one.
 */
public enum Shelf {
    FOOD, CROPS, WEAPONS, ARMOR, TOOLS, SHIP, METALS, TREASURE, WOOD, STONE, GARDEN, HOME, HUNT, OTHER;

    /** What an item is besides its id. */
    public record Known(boolean food, boolean weapon, boolean armor, boolean tool, boolean block) {
        public static final Known NOTHING = new Known(false, false, false, false, false);
    }

    private static final List<String> METAL = List.of("_ingot", "_nugget", "raw_", "_ore", "coal", "quartz", "redstone", "lapis", "gunpowder", "flint", "netherite_scrap",
        "iron_block", "copper", "ancient_debris");
    private static final List<String> RICH = List.of("diamond", "emerald", "gold_block", "amethyst", "pearl", "map", "jewel", "crown", "ring", "necklace", "earring", "bangle", "medallion",
        "chest_", "book", "music_disc", "totem", "experience_bottle", "nether_star", "echo_shard");
    private static final List<String> SHIPS = List.of("cannon", "fleet_", "turret", "sail", "rudder", "anchor", "hull", "deck_", "helm", "figurehead", "blueprint", "ship");
    private static final List<String> WOODS = List.of("_log", "_wood", "_planks", "_stem", "_hyphae", "stick", "_fence", "_boat", "_raft", "bamboo", "_slab_wood", "ladder", "scaffolding");
    private static final List<String> TIMBER = List.of("oak", "spruce", "birch", "jungle", "acacia", "cherry", "mangrove", "crimson", "warped");
    private static final List<String> STONES = List.of("stone", "cobble", "deepslate", "granite", "diorite", "andesite", "tuff", "calcite", "basalt", "brick", "sand", "gravel", "dirt", "clay",
        "terracotta", "concrete", "netherrack", "obsidian", "prismarine", "mud", "glass", "blackstone", "purpur", "soul_soil", "ice");
    private static final List<String> SEEDS = List.of("_seeds", "wheat", "sugar", "egg", "cocoa", "nether_wart", "pumpkin", "melon", "hay_block", "bone_meal", "kelp", "bowl", "milk", "beetroot");
    private static final List<String> GREEN = List.of("sapling", "leaves", "flower", "tulip", "daisy", "poppy", "dandelion", "orchid", "allium", "rose", "lilac", "peony", "bluet", "cornflower",
        "lily", "fern", "grass", "vine", "moss", "coral", "mushroom", "cactus", "azalea", "propagule", "petals", "_dye", "roots");
    private static final List<String> HOMES = List.of("wool", "carpet", "bed", "candle", "lantern", "torch", "painting", "item_frame", "furnace", "smoker", "crafting_table", "barrel",
        "chest", "shulker_box", "banner", "campfire", "flower_pot", "door", "chain", "bell", "anvil", "bookshelf", "paper");
    private static final List<String> HUNTS = List.of("leather", "feather", "string", "bone", "rotten_flesh", "spider_eye", "slime", "ink_sac", "scute", "hide", "blaze", "ghast", "magma_cream",
        "phantom", "rabbit_foot", "shell", "scale", "fang", "claw", "tooth", "tusk", "horn", "pelt", "fur");

    /** What the thing of id {@code id} ("minecraft:oak_log") is. */
    public static Shelf of(String id, Known is) {
        String name = id.substring(id.indexOf(':') + 1);
        if (is.food()) {
            return FOOD;
        }
        if (is.armor()) {
            return ARMOR;
        }
        if (is.weapon() || name.equals("arrow") || name.endsWith("_arrow") || name.endsWith("_bullet")) {
            return WEAPONS;
        }
        if (is.tool() || name.equals("bucket") || name.endsWith("_bucket") || name.equals("shears") || name.equals("compass") || name.equals("clock") || name.equals("spyglass")
            || name.equals("lead") || name.equals("name_tag") || name.equals("saddle")) {
            return TOOLS;
        }
        if (id.startsWith("hexhaki:") && any(name, SHIPS)) {
            return SHIP;
        }
        if (any(name, SEEDS)) {
            return CROPS;
        }
        if (any(name, WOODS) || is.block() && any(name, TIMBER) && !any(name, GREEN) && !any(name, List.of("chest", "bed"))) {
            return WOOD;
        }
        if (any(name, HOMES)) {
            return HOME;
        }
        if (any(name, METAL)) {
            return METALS;
        }
        if (any(name, RICH)) {
            return TREASURE;
        }
        if (any(name, GREEN)) {
            return GARDEN;
        }
        if (is.block() && any(name, STONES)) {
            return STONE;
        }
        if (any(name, HUNTS)) {
            return HUNT;
        }
        return is.block() ? STONE : any(name, STONES) ? STONE : OTHER;
    }

    private static boolean any(String name, List<String> of) {
        for (String one : of) {
            if (name.contains(one)) {
                return true;
            }
        }
        return false;
    }
}
