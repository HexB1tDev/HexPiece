package com.hexhaki.piece.ship;

/**
 * 4.3.8: what a ship is made of, by its blocks' names (Minecraft's registry paths: "oak_planks", "iron_block"): how heavy each is (in
 * blocks of water: wood floats, stone and metal sink unless the hull keeps enough air), and which blocks are the land, never taken
 * into a ship (the launch takes the connected blocks, not the seabed or the shore they touch). Pure (no Minecraft API).
 */
public final class ShipBlocks {
    private ShipBlocks() {
    }

    /** The most blocks a ship may have (a launch of more is refused: it would be the land, or too big to sail). */
    public static final int MOST = 6000;
    /** The most places the box round a ship may hold (4.3.8: 64 x 64 x 64; a ship's grid is that box). */
    public static final int MOST_CELLS = 262144;

    /** 4.4.0: her blocks' sounds at sea (Minecraft's own: tools/vanilla_sounds.py SHIP). */
    public static final String[] SOUNDS = {"piece.ship.chest", "piece.ship.barrel", "piece.ship.ender", "piece.ship.door_open",
        "piece.ship.door_close", "piece.ship.trapdoor_open", "piece.ship.trapdoor_close", "piece.ship.gate_open", "piece.ship.gate_close",
        "piece.ship.lever", "piece.ship.cannon", "piece.ship.splash"};

    /** 4.4.2: how much sail a block of hers is (wool 1: her sails; a banner a half, a carpet a third), by its registry path. */
    public static double sail(String path) {
        if (path.endsWith("_wool")) {
            return 1.0;
        }
        if (path.endsWith("_banner")) {
            return 0.5;
        }
        if (path.endsWith("_carpet")) {
            return 0.33;
        }
        return 0.0;
    }

    /** 4.4.3: how a burst's strength falls with distance (the game's explosion rays lose 0.225 every 0.3 blocks: 0.75 a block). */
    public static final double FALL = 0.75;

    /**
     * 4.4.3: whether a block of blast {@code resistance} gives way {@code d} blocks from a burst of {@code power} (x {@code luck}, 0.7 to
     * 1.3 as the game's own rays vary): the game's own rule along one ray, the blocks between left out.
     */
    public static boolean breaks(double power, double luck, double d, double resistance) {
        return power * luck - FALL * d - (resistance + 0.3) * 0.3 > 0.0;
    }

    /** The land and the sea: never part of a ship. */
    static final java.util.Set<String> GROUND = java.util.Set.of("water", "lava", "bubble_column", "stone", "dirt", "grass_block",
        "coarse_dirt", "podzol", "rooted_dirt", "mud", "sand", "red_sand", "gravel", "clay", "bedrock", "deepslate", "tuff", "calcite",
        "andesite", "diorite", "granite", "netherrack", "end_stone", "kelp", "kelp_plant", "seagrass", "tall_seagrass", "sea_pickle",
        "grass", "tall_grass", "fern", "large_fern", "dead_bush", "snow", "ice", "packed_ice", "blue_ice", "powder_snow", "sandstone",
        "red_sandstone", "terracotta", "mycelium", "soul_sand", "soul_soil", "magma_block", "obsidian", "dripstone_block", "moss_block",
        "farmland", "dirt_path", "suspicious_sand", "suspicious_gravel", "sculk", "short_grass");

    /** Whether a block (by its registry path) is the land or the sea. */
    public static boolean ground(String path) {
        return GROUND.contains(path) || path.endsWith("_ore") || path.endsWith("coral_block") || path.endsWith("_coral")
            || path.endsWith("_coral_fan") || path.endsWith("_coral_wall_fan");
    }

    /**
     * How heavy a block is (blocks of water): wood 0.5, wool and carpet 0.1, glass 2.5, stone and brick 2.4, iron 7.8, gold 19,
     * copper 8.9, anything else 1.
     */
    public static float mass(String path) {
        if (path.contains("wool") || path.contains("carpet") || path.contains("banner") || path.contains("bed")) {
            return 0.1F;
        }
        if (path.contains("glass")) {
            return 2.5F;
        }
        if (path.startsWith("iron") || path.contains("anvil") || path.equals("chain") || path.contains("iron_")) {
            return 7.8F;
        }
        if (path.contains("gold")) {
            return 19.0F;
        }
        if (path.contains("copper")) {
            return 8.9F;
        }
        if (path.contains("planks") || path.contains("log") || path.contains("wood") || path.contains("stem") || path.contains("hyphae")
            || path.contains("fence") || path.contains("door") || path.contains("trapdoor") || path.contains("ladder")
            || path.contains("sign") || path.contains("chest") || path.contains("barrel") || path.contains("bookshelf")
            || path.contains("crafting") || path.contains("bamboo") || path.contains("scaffolding") || path.endsWith("_slab") && isWood(path)
            || path.endsWith("_stairs") && isWood(path) || path.contains("helm")) {
            return 0.5F;
        }
        if (path.contains("stone") || path.contains("brick") || path.contains("cobble") || path.contains("andesite")
            || path.contains("diorite") || path.contains("granite") || path.contains("deepslate") || path.contains("concrete")
            || path.contains("terracotta") || path.contains("quartz") || path.contains("prismarine") || path.contains("blackstone")) {
            return 2.4F;
        }
        if (path.contains("torch") || path.contains("lantern") || path.contains("button") || path.contains("lever") || path.contains("rail")
            || path.contains("flower") || path.contains("pot")) {
            return 0.05F;
        }
        return 1.0F;
    }

    static boolean isWood(String path) {
        for (String wood : new String[] {"oak", "spruce", "birch", "jungle", "acacia", "dark_oak", "mangrove", "cherry", "bamboo", "crimson",
            "warped"}) {
            if (path.startsWith(wood)) {
                return true;
            }
        }
        return false;
    }
}
