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
package com.hexhaki.piece.ruin;

/**
 * What a sculpture is made of (pure): each stone a few kinds of block that age together, laid in patches, the ones that rain and roots
 * have had their way with where it is damp. A kind is its full block, its stairs and its slab ("" where the game has none: the family's
 * first kind lends its own).
 */
public enum Stone {
    /** Grey stone, laid in courses once. */
    GREY(new String[][] {b("stone_bricks", "stone_brick"), b("andesite", "andesite"), b("stone", "stone"), b("cracked_stone_bricks", ""), b("cobblestone", "cobblestone"),
        b("polished_andesite", "polished_andesite")}, new int[] {34, 20, 18, 12, 10, 6},
        new String[][] {b("mossy_stone_bricks", "mossy_stone_brick"), b("mossy_cobblestone", "mossy_cobblestone"), b("moss_block", "")}, new int[] {50, 42, 8}),
    /** Pale stone the sun has bleached. */
    PALE(new String[][] {b("smooth_sandstone", "smooth_sandstone"), b("sandstone", "sandstone"), b("cut_sandstone", ""), b("chiseled_sandstone", "")}, new int[] {52, 30, 16, 2},
        new String[][] {b("sandstone", "sandstone"), b("end_stone_bricks", "end_stone_brick"), b("mossy_cobblestone", "mossy_cobblestone")}, new int[] {50, 30, 20}),
    /** White stone, for what should shine. */
    WHITE(new String[][] {b("polished_diorite", "polished_diorite"), b("calcite", ""), b("diorite", "diorite"), b("smooth_quartz", "smooth_quartz")}, new int[] {30, 34, 18, 18},
        new String[][] {b("diorite", "diorite"), b("mossy_cobblestone", "mossy_cobblestone"), b("moss_block", "")}, new int[] {60, 30, 10}),
    /** Marble, for the halls of gods. */
    MARBLE(new String[][] {b("smooth_quartz", "smooth_quartz"), b("calcite", "smooth_quartz"), b("quartz_block", "quartz"), b("quartz_bricks", "quartz"), b("bone_block", "smooth_quartz")},
        new int[] {44, 22, 16, 10, 8},
        new String[][] {b("calcite", "smooth_quartz"), b("polished_diorite", "polished_diorite"), b("diorite", "diorite")}, new int[] {46, 32, 22}),
    /** Black rock from under the islands. */
    DARK(new String[][] {b("deepslate_bricks", "deepslate_brick"), b("cobbled_deepslate", "cobbled_deepslate"), b("deepslate_tiles", "deepslate_tile"),
        b("polished_deepslate", "polished_deepslate"), b("cracked_deepslate_bricks", ""), b("blackstone", "blackstone")}, new int[] {30, 20, 18, 14, 10, 8},
        new String[][] {b("cobbled_deepslate", "cobbled_deepslate"), b("mossy_cobblestone", "mossy_cobblestone")}, new int[] {70, 30}),
    /** Bronze gone green in the salt air (waxed: it ages no further). */
    BRONZE(new String[][] {b("waxed_oxidized_cut_copper", "waxed_oxidized_cut_copper"), b("waxed_oxidized_copper", ""), b("waxed_weathered_cut_copper", "waxed_weathered_cut_copper"),
        b("waxed_weathered_copper", "")}, new int[] {46, 30, 18, 6},
        new String[][] {b("waxed_oxidized_cut_copper", "waxed_oxidized_cut_copper"), b("waxed_exposed_cut_copper", "waxed_exposed_cut_copper")}, new int[] {75, 25}),
    /** Stone of the sea floor. */
    SEA(new String[][] {b("prismarine", "prismarine"), b("prismarine_bricks", "prismarine_brick"), b("dark_prismarine", "dark_prismarine")}, new int[] {46, 34, 20},
        new String[][] {b("prismarine", "prismarine"), b("mossy_cobblestone", "mossy_cobblestone"), b("moss_block", "")}, new int[] {60, 30, 10}),
    /** Old bone. */
    BONE(new String[][] {b("bone_block", ""), b("calcite", "smooth_quartz"), b("smooth_quartz", "smooth_quartz")}, new int[] {50, 30, 20},
        new String[][] {b("bone_block", ""), b("diorite", "diorite")}, new int[] {70, 30}),
    /** Living rock: a hillside's own. */
    ROCK(new String[][] {b("stone", "stone"), b("andesite", "andesite"), b("tuff", ""), b("cobblestone", "cobblestone"), b("gravel", "")}, new int[] {48, 24, 16, 10, 2},
        new String[][] {b("mossy_cobblestone", "mossy_cobblestone"), b("stone", "stone"), b("moss_block", "")}, new int[] {40, 36, 24}),
    /** What was gilded. */
    GOLD(new String[][] {b("gold_block", ""), b("raw_gold_block", "")}, new int[] {80, 20}, new String[][] {b("raw_gold_block", "")}, new int[] {1}),
    /** Eyes and hearts that burn yet. */
    EMBER(new String[][] {b("shroomlight", "")}, new int[] {1}, new String[][] {b("shroomlight", "")}, new int[] {1}),
    /** Living rock set by hand: no turf takes it. */
    MENHIR(new String[][] {b("stone", "stone"), b("andesite", "andesite"), b("cobblestone", "cobblestone")}, new int[] {54, 28, 18},
        new String[][] {b("mossy_cobblestone", "mossy_cobblestone"), b("stone", "stone"), b("moss_block", "")}, new int[] {48, 44, 8}),
    /** The first people's black stone, that no tool marks any more. */
    GLYPH(new String[][] {b("obsidian", "")}, new int[] {1}, new String[][] {b("obsidian", "")}, new int[] {1}),
    /** The words cut into it. */
    WORDS(new String[][] {b("crying_obsidian", "")}, new int[] {1}, new String[][] {b("crying_obsidian", "")}, new int[] {1}),
    /** A ship's planks, grey with salt. */
    WOOD(new String[][] {b("spruce_planks", "spruce"), b("dark_oak_planks", "dark_oak"), b("oak_planks", "oak")}, new int[] {62, 26, 12},
        new String[][] {b("dark_oak_planks", "dark_oak"), b("spruce_planks", "spruce")}, new int[] {60, 40}),
    /** A ship's ribs, masts and beams. */
    TIMBER(new String[][] {b("stripped_spruce_wood", "spruce"), b("spruce_planks", "spruce")}, new int[] {70, 30}, new String[][] {b("stripped_dark_oak_wood", "dark_oak")}, new int[] {1}),
    /** A living tree's trunk and boughs. */
    BARK(new String[][] {b("oak_wood[axis=y]", ""), b("dark_oak_wood[axis=y]", "")}, new int[] {78, 22}, new String[][] {b("oak_wood[axis=y]", ""), b("moss_block", "")}, new int[] {80, 20}),
    /** Its leaves (set by hand: they never wither). */
    LEAVES(new String[][] {b("oak_leaves[persistent=true]", ""), b("azalea_leaves[persistent=true]", ""), b("flowering_azalea_leaves[persistent=true]", "")}, new int[] {72, 22, 6},
        new String[][] {b("oak_leaves[persistent=true]", ""), b("azalea_leaves[persistent=true]", "")}, new int[] {70, 30}),
    /** Sailcloth. */
    CANVAS(new String[][] {b("white_wool", ""), b("light_gray_wool", "")}, new int[] {66, 34}, new String[][] {b("light_gray_wool", "")}, new int[] {1}),
    /** Dug earth. */
    EARTH(new String[][] {b("coarse_dirt", ""), b("rooted_dirt", ""), b("podzol", "")}, new int[] {60, 20, 20}, new String[][] {b("coarse_dirt", ""), b("moss_block", "")}, new int[] {70, 30}),
    /** Stone polished to a shine: what stands out from a dark wall. */
    ASH(new String[][] {b("polished_andesite", "polished_andesite"), b("andesite", "andesite")}, new int[] {78, 22}, new String[][] {b("andesite", "andesite")}, new int[] {1}),
    /** Silvered glass. */
    GLASS(new String[][] {b("packed_ice", "")}, new int[] {1}, new String[][] {b("packed_ice", "")}, new int[] {1}),
    VIOLET(new String[][] {b("amethyst_block", "")}, new int[] {1}, new String[][] {b("amethyst_block", "")}, new int[] {1}),
    /** What the sea lights its deep places with. */
    TIDE(new String[][] {b("sea_lantern", "")}, new int[] {1}, new String[][] {b("sea_lantern", "")}, new int[] {1}),
    /** Blue fire gone hard. */
    AZURE(new String[][] {b("light_blue_concrete", ""), b("diamond_block", "")}, new int[] {70, 30}, new String[][] {b("diamond_block", "")}, new int[] {1}),
    /** What a shell keeps. */
    PEARL(new String[][] {b("pearlescent_froglight", "")}, new int[] {1}, new String[][] {b("pearlescent_froglight", "")}, new int[] {1}),
    /** Old coral, dry and hard. */
    CORAL(new String[][] {b("pink_terracotta", ""), b("magenta_terracotta", "")}, new int[] {72, 28}, new String[][] {b("pink_terracotta", "")}, new int[] {1}),
    /** Red clay, fired hard: for a tongue, a banner, a lacquered beam. */
    RED(new String[][] {b("red_terracotta", ""), b("terracotta", "")}, new int[] {84, 16}, new String[][] {b("red_terracotta", "")}, new int[] {1}),
    /** Deep shadow: the inside of a mouth, a socket. */
    NIGHT(new String[][] {b("polished_blackstone", "polished_blackstone"), b("blackstone", "blackstone")}, new int[] {60, 40},
        new String[][] {b("blackstone", "blackstone")}, new int[] {1});

    /** One block of a family: full, stairs, slab (their ids; "" none). */
    public record Kind(String full, String stairs, String slab) {
    }

    private final Kind[] dry;
    private final int[] dryShares;
    private final Kind[] damp;
    private final int[] dampShares;

    Stone(String[][] dry, int[] dryShares, String[][] damp, int[] dampShares) {
        this.dry = kinds(dry);
        this.dryShares = dryShares;
        this.damp = kinds(damp);
        this.dampShares = dampShares;
    }

    private static String[] b(String full, String family) {
        return new String[] {full, family};
    }

    private static Kind[] kinds(String[][] of) {
        Kind[] out = new Kind[of.length];
        for (int i = 0; i < of.length; i++) {
            String f = of[i][1];
            out[i] = new Kind("minecraft:" + of[i][0], f.isEmpty() ? "" : "minecraft:" + f + "_stairs", f.isEmpty() ? "" : "minecraft:" + f + "_slab");
        }
        return out;
    }

    /** What grows on top of it where it lies open to the sky: whatever covers the ground around (the one who sets it knows). */
    public static final String TURF = "#turf";

    /** This stone where no turf takes it. */
    public Stone dry() {
        return this == ROCK ? MENHIR : this;
    }

    /** A post of its wall, by {@code roll} (0 to 1). */
    public String wall(double roll) {
        return "minecraft:" + switch (this) {
            case GREY -> roll < 0.55 ? "stone_brick_wall" : roll < 0.85 ? "mossy_stone_brick_wall" : "andesite_wall";
            case PALE -> "sandstone_wall";
            case WHITE, MARBLE, BONE -> "diorite_wall";
            case DARK, GLYPH, WORDS -> roll < 0.7 ? "deepslate_brick_wall" : "cobbled_deepslate_wall";
            case SEA -> "prismarine_wall";
            case WOOD, TIMBER -> "spruce_fence";
            default -> roll < 0.6 ? "cobblestone_wall" : "mossy_cobblestone_wall";
        };
    }

    /** Whether the island's own green takes its flat tops: living rock, not worked stone. */
    public boolean overgrown() {
        return this == ROCK;
    }

    /** Whether moss, ferns and vines take it. */
    public boolean grows() {
        return switch (this) {
            case BRONZE, GOLD, BONE, EMBER, GLYPH, WORDS, CANVAS, NIGHT, RED, LEAVES, PEARL, CORAL, GLASS, VIOLET, AZURE, TIDE -> false;
            default -> true;
        };
    }

    /** Whether it has blocks of every shape: a stone without stairs is laid whole. */
    public boolean worked() {
        return !this.dry[0].stairs.isEmpty();
    }

    /** The block for {@code kind} (Chisel) here: {@code patch} 0 to 1 picks among the family, {@code wet} true the damp ones. */
    public String block(int kind, double patch, boolean wet) {
        Kind[] of = wet ? this.damp : this.dry;
        int[] shares = wet ? this.dampShares : this.dryShares;
        int total = 0;
        for (int s : shares) {
            total += s;
        }
        double at = Math.max(0.0, Math.min(0.999999, patch)) * total;
        Kind k = of[of.length - 1];
        for (int i = 0; i < of.length; i++) {
            at -= shares[i];
            if (at < 0) {
                k = of[i];
                break;
            }
        }
        if (kind == Chisel.FULL) {
            return k.full;
        }
        if (k.stairs.isEmpty()) {
            k = !of[0].stairs.isEmpty() ? of[0] : this.dry[0];
        }
        if (k.stairs.isEmpty()) {
            return Integer.bitCount(Chisel.fills(kind)) >= 4 ? k.full : "";
        }
        return (kind >= Chisel.STAIRS ? k.stairs : k.slab) + Chisel.state(kind);
    }
}
