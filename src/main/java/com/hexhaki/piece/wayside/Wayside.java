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
package com.hexhaki.piece.wayside;

import com.hexhaki.piece.ruin.Carving;
import com.hexhaki.piece.ruin.Mason;
import com.hexhaki.piece.ruin.Sculpture;
import com.hexhaki.piece.ruin.Stone;

/**
 * The tiny things by the way (pure): what somebody left on a beach or beside a path, each no wider than a cart. The first level over the ground
 * is 0, the front is to the south. {@link #label} is how a scrap of paper names it to whoever looks for it.
 */
public enum Wayside {
    ROWBOAT(true, "the rowboat drawn up on the shore", true),
    ANCHOR(true, "the rusty anchor", false),
    RIBS(true, "the ribs of a small boat", false),
    NETS(true, "the drying nets", true),
    CRABPOTS(true, "the crab pots", true),
    BEACHFIRE(true, "the cold fire on the beach", false),
    FLOTSAM(true, "the crates the sea brought", true),
    SANDCASTLE(true, "the sandcastle", false),
    MAST(true, "the broken mast", false),
    CART(false, "the cart with three wheels", true),
    SCARECROW(false, "the scarecrow", false),
    CAIRN(false, "the pile of stones with a candle", false),
    SWING(false, "the swing", false),
    BIVOUAC(false, "the sailcloth tent", true),
    WOODPILE(false, "the woodcutter's stump", true),
    CANNON(false, "the forgotten cannon", false),
    PICNIC(false, "the forgotten picnic", true),
    HIVES(false, "the three beehives", false),
    STILL(false, "the hidden still", true),
    DUMMIES(false, "the straw swordsmen", false),
    LOOKOUT(false, "the lookout's perch", true),
    PET(false, "the smallest grave", false);

    /** By the sea, or inland. */
    public final boolean beach;
    public final String label;
    /** Whether it has a barrel or a chest to keep something in. */
    public final boolean stores;

    /** The highest and the lowest any of them reaches, and how far from its middle. */
    public static final int TALL = 9;
    public static final int DEEP = 2;
    public static final int WIDE = 5;

    private static final String[] TIMBER = {"oak", "spruce", "dark_oak", "birch"};
    private static final String[] CLOTH = {"red", "blue", "yellow", "white", "orange", "light_blue"};

    Wayside(boolean beach, String label, boolean stores) {
        this.beach = beach;
        this.label = label;
        this.stores = stores;
    }

    /** One of it, no two of a kind quite alike. */
    public Carving carve(long seed) {
        return Carving.of(this.make(seed), -DEEP).plain();
    }

    private Sculpture make(long seed) {
        Sculpture s = new Sculpture(seed).worn(0.0, 0.0);
        Mason m = Mason.on(s, seed, Stone.ROCK);
        String t = TIMBER[(int) (m.luck(1, 0, 0, 5) * (this.beach ? 3 : 4))];
        String c = CLOTH[(int) (m.luck(2, 0, 0, 5) * CLOTH.length)];
        switch (this) {
            case ROWBOAT -> rowboat(m, t);
            case ANCHOR -> anchor(m);
            case RIBS -> ribs(m, t);
            case NETS -> nets(m, t);
            case CRABPOTS -> crabpots(m, c);
            case BEACHFIRE -> beachfire(m, t);
            case FLOTSAM -> flotsam(m, t);
            case SANDCASTLE -> sandcastle(m, c);
            case MAST -> mast(m, c);
            case CART -> cart(m, t);
            case SCARECROW -> scarecrow(m, t, c);
            case CAIRN -> cairn(m);
            case SWING -> swing(m);
            case BIVOUAC -> bivouac(m, t, c);
            case WOODPILE -> woodpile(m, t);
            case CANNON -> cannon(m);
            case PICNIC -> picnic(m, c);
            case HIVES -> hives(m, t);
            case STILL -> still(m);
            case DUMMIES -> dummies(m, t);
            case LOOKOUT -> lookout(m, t, c);
            case PET -> pet(m);
        }
        return s;
    }

    // ------------------------------------------------------------------------------------------------------------------ the words of it
    private static String stairs(String of, String facing, boolean top) {
        return of + "_stairs[facing=" + facing + ",half=" + (top ? "top" : "bottom") + ",shape=straight,waterlogged=false]";
    }

    private static String slab(String of, boolean top) {
        return of + "_slab[type=" + (top ? "top" : "bottom") + ",waterlogged=false]";
    }

    /** A trapdoor stood up against the side it faces away from, or laid flat (facing north). */
    private static String board(String of, String facing) {
        return of + "_trapdoor[facing=" + facing + ",half=bottom,open=true,powered=false,waterlogged=false]";
    }

    private static String flat(String of, boolean top) {
        return of + "_trapdoor[facing=north,half=" + (top ? "top" : "bottom") + ",open=false,powered=false,waterlogged=false]";
    }

    private static String barrel(String facing) {
        return "barrel[facing=" + facing + ",open=false]";
    }

    private static String log(String of, String axis) {
        return of + "_log[axis=" + axis + "]";
    }

    private static String wood(String of, String axis) {
        return "stripped_" + of + "_wood[axis=" + axis + "]";
    }

    private static String lantern(boolean hanging) {
        return "lantern[hanging=" + hanging + ",waterlogged=false]";
    }

    private static String candles(String of, int n, boolean lit) {
        return of + "candle[candles=" + n + ",lit=" + lit + ",waterlogged=false]";
    }

    // ------------------------------------------------------------------------------------------------------------------ by the sea
    /** A clinker-built rowing boat drawn up on two rollers and made fast to a post, a barrel in her stern. */
    private static void rowboat(Mason m, String t) {
        String strake = t.equals("dark_oak") ? "spruce" : "dark_oak";
        for (int z = -2; z <= 2; z++) {
            m.raw(0, 1, z, slab(t, false)).raw(-1, 1, z, stairs(t, "east", true)).raw(1, 1, z, stairs(t, "west", true));
            m.raw(-1, 2, z, flat(strake, false)).raw(1, 2, z, flat(strake, false)); // her gunwale
        }
        // the transom, and the stem raked forward
        m.raw(-1, 1, -3, stairs(t, "south", true)).raw(0, 1, -3, stairs(t, "south", true)).raw(1, 1, -3, stairs(t, "south", true)).raw(-1, 2, -3, slab(strake, false)).raw(0, 2, -3, slab(strake, false)).raw(1, 2, -3, slab(strake, false));
        m.raw(0, 1, 3, stairs(t, "north", true)).raw(0, 2, 3, slab(strake, false)).raw(0, 2, 4, slab(strake, false));
        m.raw(0, 1, 0, slab(strake, true)).raw(0, 1, 2, slab(strake, true)).raw(0, 1, -2, barrel("up"));
        // what she rests on: two rollers and her keel
        for (int x = -1; x <= 1; x++) {
            m.raw(x, 0, -2, wood("birch", "x")).raw(x, 0, 1, wood("birch", "x"));
        }
        m.raw(-2, 0, -2, "birch_button[face=wall,facing=west,powered=false]").raw(2, 0, 1, "birch_button[face=wall,facing=east,powered=false]").raw(0, 0, -1, t + "_fence").raw(0, 0, 0, t + "_fence");
        m.raw(3, 0, 3, "spruce_fence").raw(3, 1, 3, "spruce_fence").raw(2, 1, 3, "chain[axis=x,waterlogged=false]").raw(1, 1, 3, "chain[axis=x,waterlogged=false]").raw(-3, 0, 0, "orange_candle[candles=3,lit=false,waterlogged=false]").raw(3, 2, 3, "white_carpet");
    }

    /** An anchor taller than a man, one arm of it under the sand. */
    private static void anchor(Mason m) {
        String iron = "polished_blackstone";
        for (int y = 0; y < 5; y++) {
            m.raw(0, y, 0, y == 0 ? iron : iron + "_wall[up=true]");
        }
        m.raw(-2, 4, 0, "dark_oak_fence").raw(-1, 4, 0, "dark_oak_fence").raw(0, 4, 0, "stripped_dark_oak_log[axis=x]").raw(1, 4, 0, "dark_oak_fence").raw(2, 4, 0, "dark_oak_fence");
        m.raw(0, 5, 0, "chain[axis=y,waterlogged=false]");
        m.raw(-1, 0, 0, stairs(iron, "east", true)).raw(1, 0, 0, stairs(iron, "west", true)).raw(-2, 1, 0, stairs(iron, "east", true)).raw(2, 1, 0, stairs(iron, "west", true));
        m.raw(-1, -1, 0, iron).raw(0, -1, 0, iron).raw(1, -1, 0, iron).raw(-2, 2, 0, iron + "_wall[up=true]").raw(2, 2, 0, iron + "_wall[up=true]");
        m.raw(1, 0, 1, "chain[axis=z,waterlogged=false]").raw(1, 0, 2, "chain[axis=z,waterlogged=false]").raw(2, 0, 3, "chain[axis=x,waterlogged=false]");
        m.raw(-1, 0, -1, "cobblestone_slab[type=bottom,waterlogged=false]").raw(-2, 0, 1, "andesite_slab[type=bottom,waterlogged=false]");
        for (int x = 3; x <= 5 && m.luck(x, 0, 0, 7) < 0.7; x++) {
            m.raw(x, 0, 3, "chain[axis=x,waterlogged=false]");
        }
        if (m.luck(0, 0, 0, 7) < 0.5) {
            m.raw(-3, 0, 0, stairs(iron, "east", false)).raw(-1, 3, 0, "chain[axis=x,waterlogged=false]");
        }
    }

    /** The keel and the ribs of a boat that was never salvaged, her planking left on the side away from the sea. */
    private static void ribs(Mason m, String t) {
        for (int z = -4; z <= 3; z++) {
            m.raw(0, 0, z, z == -4 ? stairs(t, "south", false) : slab(t, false));
            boolean rib = (z & 1) != 0 && z < 4;
            int high = z == 3 || z == -3 ? 2 : 3;
            if (z > -4) {
                m.raw(-1, 0, z, stairs(t, "east", true)).raw(-2, 1, z, rib ? wood(t, "y") : m.luck(0, 0, z, 9) < 0.75 ? board(t, "west") : slab(t, false));
                m.raw(-1, 1, z, rib ? stairs(t, "west", false) : "");
            }
            if (!rib) {
                continue;
            }
            m.raw(-2, 2, z, high == 3 ? wood(t, "y") : t + "_fence").raw(-2, 3, z, high == 3 ? t + "_fence" : "");
            boolean gone = m.luck(1, 0, z, 9) < 0.25;
            m.raw(1, 0, z, stairs(t, "west", true)).raw(2, 0, z, gone ? "" : stairs(t, "west", true)).raw(2, 1, z, gone ? "" : wood(t, "y")).raw(2, 2, z, gone ? "" : high == 3 ? wood(t, "y") : t + "_fence")
                .raw(2, 3, z, gone || high < 3 ? "" : t + "_fence");
        }
        // the stem, and what the years let fall
        m.raw(0, 0, 4, wood(t, "y")).raw(0, 1, 4, wood(t, "y")).raw(0, 1, 5, stairs(t, "north", true)).raw(0, 2, 5, wood(t, "y")).raw(0, 3, 5, slab(t, false));
        m.raw(4, 0, -1, slab(t, false)).raw(4, 0, 0, slab(t, false)).raw(3, 0, 3, "cobblestone_slab[type=bottom,waterlogged=false]");
    }

    /** Nets hung out to dry between two poles, floats on their line, the last catch in a barrel. */
    private static void nets(Mason m, String t) {
        for (int x = -3; x <= 3; x += 3) {
            for (int y = 0; y < 3; y++) {
                m.raw(x, y, 0, t + "_fence");
            }
        }
        for (int x = -3; x <= 3; x++) {
            m.raw(x, 3, 0, slab(t, false));
            if (x % 3 != 0) {
                m.raw(x, 2, 0, "cobweb").raw(x, 1, 0, m.luck(x, 1, 0, 3) < 0.7 ? "cobweb" : "");
            }
        }
        m.raw(-1, 0, 1, "orange_candle[candles=2,lit=false,waterlogged=false]").raw(2, 0, 1, barrel("up")).raw(3, 0, 1, barrel("south")).raw(2, 1, 1, "brown_carpet").raw(-3, 0, 1, "water_cauldron[level=2]")
            .raw(1, 0, 2, flat("spruce", false));
    }

    /** Wicker pots stacked for a trip nobody made, a float beside each. */
    private static void crabpots(Mason m, String c) {
        int[][] at = {{0, 0, 0}, {1, 0, 0}, {0, 0, 1}, {0, 1, 0}, {-1, 0, -1}};
        for (int[] p : at) {
            m.raw(p[0], p[1], p[2], "scaffolding[bottom=false,distance=0,waterlogged=false]");
        }
        m.raw(1, 1, 0, flat("spruce", false)).raw(1, 0, 1, barrel("up")).raw(1, 1, 1, "red_candle[candles=1,lit=false,waterlogged=false]").raw(-1, 0, 0, c + "_wool").raw(-1, 1, 0, "spruce_fence").raw(-1, 2, 0, "white_carpet")
            .raw(2, 0, 0, "chain[axis=x,waterlogged=false]").raw(2, 0, -1, "cobblestone_slab[type=bottom,waterlogged=false]").raw(-1, 0, 1, "chain[axis=x,waterlogged=false]");
    }

    /** Driftwood to sit on round a ring of stones. */
    private static void beachfire(Mason m, String t) {
        m.raw(0, 0, 0, "campfire[facing=south,lit=false,signal_fire=false,waterlogged=false]");
        for (int k = 0; k < 4; k++) {
            m.at(0, 0, 0, k).raw(1, 0, 1, m.luck(k, 0, 0, 4) < 0.5 ? "cobblestone_slab[type=bottom,waterlogged=false]" : "andesite_slab[type=bottom,waterlogged=false]").raw(0, 0, 1, "stone_button[face=floor,facing=south,powered=false]");
        }
        m.raw(-3, 0, -1, wood(t, "z")).raw(-3, 0, 0, wood(t, "z")).raw(-3, 0, 1, stairs(t, "north", false)).raw(-1, 0, 3, wood("birch", "x")).raw(0, 0, 3, wood("birch", "x")).raw(1, 0, 3, "birch_button[face=wall,facing=east,powered=false]");
        m.raw(3, 0, 0, stairs("spruce", "east", false)).raw(3, 0, 2, "brown_candle[candles=3,lit=false,waterlogged=false]").raw(-3, 1, 0, "brown_carpet").raw(2, 0, -3, slab(t, false)).raw(1, 0, -3, slab(t, false));
    }

    /** What a wreck farther out sends ashore: a crate stove in, casks, a spar with its sail still bent to it. */
    private static void flotsam(Mason m, String t) {
        for (int x = 0; x <= 1; x++) {
            for (int z = -1; z <= 0; z++) {
                m.raw(x, 0, z, t + "_planks");
            }
            m.raw(x, 0, 1, board("spruce", "south")).raw(x, 0, -2, board("spruce", "north"));
        }
        m.raw(2, 0, 0, board("spruce", "east")).raw(2, 0, -1, board("spruce", "east")).raw(-1, 0, -1, board("spruce", "west"));
        m.raw(0, 1, -1, barrel("up")).raw(1, 1, -1, "hay_block[axis=x]").raw(1, 1, 0, flat("spruce", false)).raw(0, 1, 0, m.luck(0, 0, 0, 7) < 0.5 ? "melon" : "pumpkin");
        m.raw(3, 0, 2, barrel("east")).raw(4, 0, 2, barrel("east")).raw(3, 1, 2, "chain[axis=x,waterlogged=false]").raw(4, 0, -2, barrel("up"));
        // the spar, one end of it in the sand, and the sail over it
        for (int k = 0; k <= 4; k++) {
            m.raw(-3, k / 2, 3 - k, k % 2 == 0 ? "stripped_spruce_log[axis=z]" : stairs("spruce", "north", false));
        }
        m.raw(-3, 0, -1, "spruce_fence").raw(-3, 1, -1, "stripped_spruce_log[axis=z]").raw(-3, 2, -1, "white_carpet").raw(-3, 2, 0, "white_carpet");
        m.raw(-4, 0, 0, "white_wool").raw(-4, 1, -1, "white_wool").raw(-4, 0, 1, "white_carpet").raw(-4, 0, -1, "light_gray_wool").raw(-2, 0, 0, "white_carpet").raw(-2, 0, 1, "light_gray_carpet").raw(-5, 0, 0, "white_carpet");
        m.raw(-1, 0, 3, slab(t, false)).raw(0, 0, 3, slab(t, false));
    }

    /** Four towers, a keep, a moat and a flag: hours of somebody's afternoon. */
    private static void sandcastle(Mason m, String c) {
        for (int x = -2; x <= 2; x++) {
            for (int z = -2; z <= 2; z++) {
                boolean corner = Math.abs(x) == 2 && Math.abs(z) == 2;
                boolean edge = Math.abs(x) == 2 || Math.abs(z) == 2;
                if (corner) {
                    m.raw(x, 0, z, "cut_sandstone").raw(x, 1, z, "sandstone_wall[up=true]").raw(x, 2, z, x == z ? "" : "sandstone_slab[type=bottom,waterlogged=false]");
                } else if (edge) {
                    m.raw(x, 0, z, z == 2 && x == 0 ? "" : "sandstone_wall[up=true]");
                } else {
                    m.raw(x, 0, z, x == 0 && z == 0 ? "chiseled_sandstone" : "sandstone_slab[type=bottom,waterlogged=false]");
                }
            }
        }
        m.raw(0, 1, 0, "smooth_sandstone").raw(0, 2, 0, "sandstone_wall[up=true]").raw(0, 3, 0, c + "_banner[rotation=2]").raw(1, 1, 0, stairs("sandstone", "west", false)).raw(-1, 1, 0, stairs("sandstone", "east", false))
            .raw(0, 1, 1, stairs("sandstone", "north", false)).raw(0, 1, -1, stairs("sandstone", "south", false));
        m.raw(0, -1, 3, "oak_planks").raw(0, 0, 2, flat("oak", false)).raw(4, 0, 1, "cauldron").raw(3, 0, 3, "oak_button[face=floor,facing=south,powered=false]");
    }

    /** The upper mast of a ship lying aslant, a rag of sail on its yard. */
    private static void mast(Mason m, String c) {
        for (int k = 0; k <= 7; k++) {
            m.raw(k - 3, k / 2, 0, k % 2 == 0 ? "stripped_spruce_log[axis=x]" : stairs("spruce", "east", false));
            m.raw(k - 3, k / 2 + (k % 2 == 0 ? -1 : 0), 0, k > 1 && k % 2 == 0 ? stairs("spruce", "west", true) : "");
        }
        m.raw(3, 0, 0, "spruce_fence").raw(3, 1, 0, "spruce_fence").raw(3, 2, 0, "spruce_fence");
        for (int z = -3; z <= 3; z++) {
            m.raw(1, 3, z, "stripped_dark_oak_log[axis=z]");
            int hangs = Math.abs(z) == 3 ? 1 : m.luck(z, 0, 0, 6) < 0.35 ? 1 : 2;
            for (int y = 1; y <= hangs && z != 0; y++) {
                m.raw(1, 3 - y, z, z % 2 == 0 ? "white_wool" : c + "_wool");
            }
        }
        m.raw(-4, 0, 0, "spruce_button[face=wall,facing=west,powered=false]").raw(-2, 0, 2, "chain[axis=z,waterlogged=false]").raw(-2, 0, 1, "chain[axis=z,waterlogged=false]");
    }

    // ------------------------------------------------------------------------------------------------------------------ inland
    /** A handcart down on its axle, its fourth wheel in the grass, its load half out. */
    private static void cart(Mason m, String t) {
        for (int z = -2; z <= 1; z++) {
            for (int x = -1; x <= 1; x++) {
                m.raw(x, 1, z, slab(t, false));
            }
            m.raw(-2, 1, z, board(t, "west")).raw(2, 1, z, board(t, "east"));
        }
        m.raw(0, 0, -2, "stripped_spruce_log[axis=x]").raw(0, 0, 1, "stripped_spruce_log[axis=x]").raw(-1, 0, -2, "spruce_fence").raw(1, 0, -2, "spruce_fence").raw(-1, 0, 1, "spruce_fence").raw(1, 0, 1, "spruce_fence");
        for (int[] w : new int[][] {{-2, -2}, {2, -2}, {-2, 1}}) {
            m.raw(w[0], 0, w[1], board("spruce", w[0] < 0 ? "west" : "east"));
        }
        m.raw(-1, 2, -2, "hay_block[axis=x]").raw(0, 2, -2, "hay_block[axis=y]").raw(1, 2, -2, barrel("up")).raw(-1, 2, -1, "hay_block[axis=z]");
        m.raw(0, 1, 2, "spruce_fence").raw(0, 0, 3, "spruce_fence").raw(3, 0, 2, flat("spruce", false)).raw(2, 0, 3, "pumpkin").raw(-1, 0, 3, "melon").raw(1, 0, 4, "potted_brown_mushroom");
    }

    /** It has watched over the same six furrows for years. */
    private static void scarecrow(Mason m, String t, String c) {
        m.raw(0, 0, 0, t + "_fence").raw(0, 1, 0, "hay_block[axis=y]").raw(0, 2, 0, "carved_pumpkin[facing=south]").raw(0, 3, 0, "brown_carpet").raw(-1, 1, 0, t + "_fence").raw(1, 1, 0, t + "_fence").raw(0, 1, 1, c + "_wall_banner[facing=south]");
        for (int x = -3; x <= 3; x++) {
            for (int z = -2; z <= 3; z++) {
                boolean furrow = (x & 1) != 0;
                if (furrow && z != 0 && Math.abs(x) + Math.abs(z) < 6) {
                    m.raw(x, -1, z, m.luck(x, 0, z, 2) < 0.75 ? "coarse_dirt" : "rooted_dirt");
                    double k = m.luck(x, 1, z, 3);
                    m.raw(x, 0, z, k < 0.2 ? "dead_bush" : k < 0.55 ? "grass" : k < 0.65 ? "fern" : k < 0.72 ? "pumpkin" : "");
                }
            }
        }
        m.raw(3, 0, 0, t + "_fence").raw(4, 0, 0, t + "_fence").raw(4, 0, 1, t + "_fence").raw(-4, 0, 2, t + "_fence").raw(-4, 0, 3, t + "_fence");
    }

    /** Whoever comes by adds a stone. */
    private static void cairn(Mason m) {
        m.raw(0, 0, 0, "cobblestone").raw(1, 0, 0, stairs("cobblestone", "west", false)).raw(-1, 0, 0, stairs("andesite", "east", false)).raw(0, 0, 1, stairs("stone", "north", false)).raw(0, 0, -1, stairs("cobblestone", "south", false))
            .raw(1, 0, 1, "stone_slab[type=bottom,waterlogged=false]").raw(-1, 0, -1, "cobblestone_slab[type=bottom,waterlogged=false]").raw(-1, 0, 1, "stone_button[face=floor,facing=south,powered=false]");
        m.raw(0, 1, 0, "mossy_cobblestone").raw(0, 2, 0, "andesite_wall[up=true]").raw(0, 3, 0, "stone_slab[type=bottom,waterlogged=false]").raw(1, 1, 0, "stone_button[face=wall,facing=east,powered=false]");
        m.raw(1, 0, 2, candles("white_", 1 + (int) (m.luck(0, 0, 0, 8) * 3), true)).raw(2, 0, 0, "poppy").raw(-2, 0, 0, "oxeye_daisy").raw(0, 0, 2, "potted_cornflower");
    }

    /** A plank on two chains under the only good branch. */
    private static void swing(Mason m) {
        for (int y = -1; y <= 6; y++) {
            m.raw(-2, y, 0, y < 0 ? "rooted_dirt" : log("oak", "y"));
        }
        m.raw(-3, 0, 0, stairs("dark_oak", "east", false)).raw(-2, 0, -1, stairs("dark_oak", "south", false)).raw(-1, 5, 0, log("oak", "x")).raw(0, 5, 0, log("oak", "x")).raw(1, 5, 0, log("oak", "x")).raw(2, 5, 0, log("oak", "x")).raw(-2, 5, 1, log("oak", "z"));
        for (int x = -5; x <= 4; x++) {
            for (int z = -3; z <= 3; z++) {
                for (int y = 5; y <= 9; y++) {
                    double a = Math.hypot(Math.hypot((x + 1.6) / 1.15, z * 1.05), (y - 6.6) * 1.35);
                    double b = Math.hypot(Math.hypot(x - 2.2, z * 1.1), (y - 6.0) * 1.7);
                    if ((a < 3.0 + 0.5 * m.luck(x, y, z, 1) || b < 1.9) && !(y == 5 && z == 0 && x >= -2 && x <= 2) && !(x == -2 && z == 0 && y <= 6) && !(x == -2 && z == 1 && y == 5) && !(y == 5 && Math.abs(z) < 2 && x >= 0 && x < 2)) {
                        m.raw(x, y, z, "oak_leaves[distance=1,persistent=true,waterlogged=false]");
                    }
                }
            }
        }
        for (int x = 0; x <= 1; x++) {
            m.raw(x, 1, 0, slab("spruce", false));
            for (int y = 2; y <= 4; y++) {
                m.raw(x, y, 0, "chain[axis=y,waterlogged=false]");
            }
            m.raw(x, -1, 1, "coarse_dirt").raw(x, -1, 0, "coarse_dirt");
        }
        m.raw(3, 0, 1, "poppy").raw(-3, 0, 2, "azure_bluet");
    }

    /** A sail over a pole, a bed of wool under it, the fire long out. */
    private static void bivouac(Mason m, String t, String c) {
        for (int z = -2; z <= 1; z++) {
            String w = (z & 1) == 0 ? "white_wool" : c + "_wool";
            m.raw(-2, 0, z, w).raw(2, 0, z, w).raw(-1, 1, z, w).raw(1, 1, z, w).raw(0, 2, z, w);
        }
        m.raw(0, 0, -2, t + "_fence").raw(0, 1, -2, t + "_fence").raw(-1, 0, -2, "white_wool").raw(1, 0, -2, "white_wool").raw(0, 1, 0, lantern(true));
        m.raw(-1, 0, -1, "brown_carpet").raw(-1, 0, 0, "brown_carpet").raw(-1, 0, 1, "white_carpet").raw(1, 0, -1, barrel("south")).raw(1, 0, 0, "potted_dead_bush");
        m.raw(0, 0, 4, "campfire[facing=south,lit=false,signal_fire=false,waterlogged=false]").raw(1, 0, 4, "cobblestone_slab[type=bottom,waterlogged=false]").raw(-1, 0, 4, "cobblestone_slab[type=bottom,waterlogged=false]")
            .raw(-2, 0, 3, wood(t, "x")).raw(-3, 0, 3, wood(t, "x"));
    }

    /** A stump with the marks of ten thousand blows, and what came off it. */
    private static void woodpile(Mason m, String t) {
        m.raw(0, 0, 0, log(t, "y")).raw(0, 1, 0, "stone_pressure_plate[powered=false]").raw(1, 0, 1, t + "_button[face=floor,facing=south,powered=false]").raw(-1, 0, 1, slab(t, false)).raw(0, -1, 1, "coarse_dirt").raw(1, -1, 0, "coarse_dirt")
            .raw(-1, -1, 0, "podzol[snowy=false]");
        for (int x = -2; x <= 2; x++) {
            m.raw(x, 0, -2, log(t, "z")).raw(x, 0, -3, log(t, "z"));
            if (x > -2) {
                m.raw(x, 1, -2, log(t, "z")).raw(x, 1, -3, log(t, "z"));
            }
            if (x == 0 || x == 1) {
                m.raw(x, 2, -2, log(t, "z")).raw(x, 2, -3, log(t, "z"));
            }
        }
        m.raw(-3, 0, -2, t + "_fence").raw(-3, 1, -2, t + "_fence").raw(3, 0, -2, t + "_fence").raw(3, 1, -2, t + "_fence").raw(3, 0, 0, barrel("up")).raw(3, 1, 0, lantern(false)).raw(2, 0, 2, wood(t, "x"));
    }

    /** She was rolled up here for a war that went another way. */
    private static void cannon(Mason m) {
        String iron = "polished_blackstone";
        for (int z = -1; z <= 1; z++) {
            m.raw(-1, 0, z, stairs("dark_oak", z < 1 ? "south" : "north", z < 0)).raw(1, 0, z, stairs("dark_oak", z < 1 ? "south" : "north", z < 0)).raw(0, 0, z, "dark_oak_planks");
        }
        m.raw(-2, 0, 1, board("dark_oak", "west")).raw(2, 0, 1, board("dark_oak", "east")).raw(-2, 0, -1, board("dark_oak", "west")).raw(2, 0, -1, board("dark_oak", "east"));
        for (int z = -1; z <= 3; z++) {
            m.raw(0, 1, z, z == -1 ? stairs(iron, "south", false) : z == 0 || z == 1 ? iron : iron + "_wall[up=true]");
        }
        m.raw(0, 1, 2, iron).raw(0, 1, 3, stairs(iron, "north", true)).raw(0, 2, 0, "stone_button[face=floor,facing=south,powered=false]");
        m.raw(3, 0, 2, "blackstone_slab[type=bottom,waterlogged=false]").raw(4, 0, 2, "blackstone_slab[type=bottom,waterlogged=false]").raw(3, 0, 3, "coal_block").raw(4, 0, 3, "blackstone_slab[type=bottom,waterlogged=false]").raw(3, 1, 3, "polished_blackstone_button[face=floor,facing=south,powered=false]").raw(-3, 0, 0, "cauldron").raw(-3, 0, 1, "spruce_fence").raw(m.luck(0, 0, 0, 7) < 0.5 ? -1 : 1, 1, 0, "moss_carpet").raw(1, 1, 1, "moss_carpet");
        for (int k = 0; k < 4; k++) {
            m.raw(-3 + (k & 1), 0, 3 + (k >> 1), m.luck(k, 0, 0, 7) < 0.45 ? "fern" : m.luck(k, 1, 0, 7) < 0.4 ? "polished_blackstone_button[face=floor,facing=south,powered=false]" : "grass");
        }
    }

    /** The cloth, the basket, the cake: whatever called them away came quickly. */
    private static void picnic(Mason m, String c) {
        String of = c.equals("white") ? "red" : c;
        for (int x = -2; x <= 2; x++) {
            for (int z = -1; z <= 2; z++) {
                m.raw(x, 0, z, ((x + z) & 1) == 0 ? of + "_carpet" : "white_carpet");
            }
        }
        m.raw(0, 0, 0, "cake[bites=" + (1 + (int) (m.luck(0, 0, 0, 3) * 5)) + "]").raw(-2, 0, -1, barrel("up")).raw(1, 0, 1, candles("green_", 2, false)).raw(-1, 0, 2, "flower_pot").raw(2, 0, -1, "potted_red_tulip");
        for (int y = 0; y < 3; y++) {
            m.raw(0, y, -2, "birch_fence");
        }
        for (int x = -2; x <= 2; x++) {
            for (int z = -4; z <= 0; z++) {
                int far = Math.max(Math.abs(x), Math.abs(z + 2));
                if (Math.abs(x) + Math.abs(z + 2) < 4) {
                    m.raw(x, far < 2 ? 3 : 2, z, far == 0 ? of + "_wool" : far == 1 ? ((x + z) & 1) == 0 ? "white_wool" : of + "_wool" : (x & 1) == 0 && (z & 1) == 0 ? "white_carpet" : of + "_carpet");
                }
            }
        }
        m.raw(0, 4, -2, of + "_carpet");
    }

    /** They were never told that their keeper moved away. */
    private static void hives(Mason m, String t) {
        for (int x = -2; x <= 2; x += 2) {
            m.raw(x, 0, 0, t + "_fence").raw(x, 1, 0, x == 0 ? "bee_nest[facing=south,honey_level=5]" : "beehive[facing=south,honey_level=" + (x < 0 ? 3 : 5) + "]").raw(x, 2, 0, slab("spruce", false));
        }
        String[] flowers = {"cornflower", "oxeye_daisy", "poppy", "dandelion", "allium", "azure_bluet"};
        for (int x = -4; x <= 4; x++) {
            for (int z = -2; z <= 3; z++) {
                if (m.luck(x, 0, z, 1) < (z > 0 ? 0.5 : 0.25) && !(z == 0 && x % 2 == 0 && Math.abs(x) <= 2)) {
                    m.raw(x, 0, z, flowers[(int) (m.luck(x, 1, z, 2) * flowers.length)]);
                }
            }
        }
        m.raw(4, 0, -1, "water_cauldron[level=3]");
    }

    /** Somebody's rum, and somebody's secret: a pot, a coil of copper, three barrels under leaves. */
    private static void still(Mason m) {
        m.raw(0, 0, 0, "campfire[facing=south,lit=false,signal_fire=false,waterlogged=false]").raw(0, 1, 0, "cauldron").raw(0, 2, 0, "cut_copper_slab[type=bottom,waterlogged=false]").raw(1, 2, 0, "lightning_rod[facing=east,powered=false,waterlogged=false]")
            .raw(2, 2, 0, "copper_block").raw(2, 1, 0, "lightning_rod[facing=down,powered=false,waterlogged=false]").raw(2, 0, 0, "water_cauldron[level=1]");
        m.raw(-1, 0, 0, stairs("cobblestone", "east", false)).raw(1, 0, 0, stairs("cobblestone", "west", false)).raw(0, 0, -1, stairs("cobblestone", "south", false)).raw(0, 1, -1, "cobblestone_wall[up=true]").raw(-1, 1, 0, "cobblestone_wall[up=true]");
        m.raw(-2, 0, -2, barrel("south")).raw(-1, 0, -2, barrel("south")).raw(0, 0, -2, barrel("up")).raw(-2, 1, -2, barrel("south")).raw(-1, 1, -2, "potted_fern");
        for (int x = -3; x <= 3; x++) {
            for (int z = -4; z <= -2; z++) {
                for (int y = 0; y <= 2; y++) {
                    if (Math.hypot(Math.hypot(x * 0.8, (z + 3.2) * 1.3), y * 1.25) < 2.2 + 0.6 * m.luck(x, y, z, 4) && (z < -2 || Math.abs(x) == 3 || y == 2 && x > -3)) {
                        m.raw(x, y, z, m.luck(x, y, z, 5) < 0.2 ? "flowering_azalea_leaves[distance=1,persistent=true,waterlogged=false]" : "azalea_leaves[distance=1,persistent=true,waterlogged=false]");
                    }
                }
            }
        }
        m.raw(3, 0, 1, stairs("spruce", "east", false)).raw(1, 0, 2, candles("brown_", 2, false));
    }

    /** Two opponents who never learned to parry. */
    private static void dummies(Mason m, String t) {
        for (int k = -1; k <= 1; k += 2) {
            int x = 2 * k;
            m.raw(x, 0, 0, t + "_fence").raw(x, 1, 0, k < 0 ? "hay_block[axis=y]" : "target[power=0]").raw(x, 2, 0, k < 0 ? "carved_pumpkin[facing=south]" : "hay_block[axis=y]").raw(x - 1, 1, 0, t + "_fence").raw(x + 1, 1, 0, t + "_fence");
            m.raw(x, -1, 1, "coarse_dirt").raw(x, -1, 2, "coarse_dirt").raw(x + 1, -1, 2, "rooted_dirt").raw(x - 1, -1, 1, "coarse_dirt");
        }
        m.raw(-2, 3, 0, "red_carpet").raw(0, 0, -2, t + "_fence").raw(1, 0, -2, t + "_fence").raw(-1, 0, -2, t + "_fence").raw(0, 1, -2, "iron_bars").raw(-1, 1, -2, "iron_bars").raw(1, 1, -2, "lightning_rod[facing=up,powered=false,waterlogged=false]")
            .raw(4, 0, 2, stairs(t, "east", false)).raw(-4, 0, -1, "hay_block[axis=x]");
    }

    /** Four legs, a ladder and a rail: enough to see a sail before it sees you. */
    private static void lookout(Mason m, String t, String c) {
        for (int x = -1; x <= 1; x += 2) {
            for (int z = -1; z <= 1; z += 2) {
                for (int y = 0; y < 4; y++) {
                    m.raw(x, y, z, y == 3 ? log(t, "y") : t + "_fence");
                }
                m.raw(x, -1, z, "cobblestone").raw(x, 5, z, t + "_fence");
            }
        }
        for (int x = -1; x <= 1; x++) {
            for (int z = -1; z <= 1; z++) {
                if (!(x == 0 && z == 1)) {
                    m.raw(x, 4, z, slab("spruce", true));
                }
                if ((x == 0 || z == 0) && x + z != 1 && x + z != 0 || x == 1 && z == 0) {
                    m.raw(x, 5, z, t + "_fence");
                }
            }
        }
        m.raw(0, 0, 0, log(t, "y")).raw(0, 1, 0, log(t, "y")).raw(0, 2, 0, log(t, "y")).raw(0, 3, 0, log(t, "y"));
        for (int y = 0; y <= 4; y++) {
            m.raw(0, y, 1, "ladder[facing=south,waterlogged=false]");
        }
        m.raw(0, 4, 0, "spruce_planks").raw(-1, 6, -1, t + "_fence").raw(-1, 7, -1, c + "_banner[rotation=6]").raw(1, 6, -1, lantern(false)).raw(2, 0, -1, barrel("up")).raw(-1, 3, 0, stairs(t, "west", true)).raw(1, 3, 0, stairs(t, "east", true));
    }

    /** A bone for the way, and flowers that somebody still changes. */
    private static void pet(Mason m) {
        m.raw(0, -1, 0, "coarse_dirt").raw(0, -1, 1, "coarse_dirt").raw(0, 0, 0, "moss_carpet").raw(0, 0, 1, "pink_petals[facing=south,flower_amount=3]").raw(0, 0, -1, "mossy_cobblestone_wall[up=true]").raw(0, 1, -1, "stone_brick_slab[type=bottom,waterlogged=false]");
        String[] kept = {"dandelion", "poppy", "cornflower", "azure_bluet", "red_tulip", "lily_of_the_valley"};
        m.raw(-1, 0, -1, "potted_" + kept[(int) (m.luck(0, 0, 0, 7) * kept.length)]).raw(1, 0, -1, candles("white_", 1 + (int) (m.luck(1, 0, 0, 7) * 3), true)).raw(1, 0, 1, "bone_block[axis=x]").raw(-1, 0, 1, "stone_button[face=floor,facing=south,powered=false]").raw(1, 0, 0, "stone_button[face=floor,facing=south,powered=false]")
            .raw(-1, 0, 0, "stone_button[face=floor,facing=east,powered=false]");
    }
}
