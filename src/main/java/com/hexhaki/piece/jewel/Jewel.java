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
package com.hexhaki.piece.jewel;

import com.hexhaki.piece.FruitRanks.Rank;
import java.util.ArrayList;
import java.util.List;

/**
 * The sea's jewelry (pure; pictures: input/jewels/HexPiece70.zip): what a piece is called, its kind, its rank (the fruits' five) and what
 * it is worth. It is found and never made: in chests by their rank (jewel/JewelLoot), and sold to the merchants of the towns by what their
 * island wants (market/Goods), or the finest to a noble. The least of a rank is worth more than the best of the rank under it.
 */
public enum Jewel {
    AMETHYST_CLUSTER("Amethyst Cluster", Kind.GEM, Rank.COMMON, 260),
    SKULL_DOUBLOON("Skull Doubloon", Kind.REGALIA, Rank.COMMON, 300),
    RAW_EMERALD("Raw Emerald", Kind.GEM, Rank.COMMON, 320),
    FOSSIL_AMBER("Fossil Amber", Kind.GEM, Rank.COMMON, 380),
    GOLD_BAND("Gold Band", Kind.RING, Rank.COMMON, 400),
    GARNET("Garnet", Kind.GEM, Rank.COMMON, 450),
    TRILLION_CITRINE("Trillion Citrine", Kind.GEM, Rank.COMMON, 480),
    GOLD_HOOPS("Gold Hoops", Kind.RING, Rank.COMMON, 520),
    AQUAMARINE_DROP("Aquamarine Drop", Kind.GEM, Rank.UNCOMMON, 900),
    PINK_TOURMALINE("Pink Tourmaline", Kind.GEM, Rank.UNCOMMON, 1_000),
    BLACK_ONYX("Black Onyx", Kind.GEM, Rank.UNCOMMON, 1_100),
    GOLD_LINK_CHAIN("Gold Link Chain", Kind.NECKLACE, Rank.UNCOMMON, 1_200),
    WHITE_PEARL("White Pearl", Kind.GEM, Rank.UNCOMMON, 1_300),
    DOUBLOON_STACK("Doubloon Stack", Kind.REGALIA, Rank.UNCOMMON, 1_400),
    ROUGH_DIAMOND("Rough Diamond", Kind.GEM, Rank.UNCOMMON, 1_500),
    EMERALD_EARRING("Emerald Earring", Kind.RING, Rank.UNCOMMON, 1_550),
    ENGRAVED_GOLD_COLLAR("Engraved Gold Collar", Kind.NECKLACE, Rank.UNCOMMON, 1_600),
    NAUTILUS_BROOCH("Nautilus Brooch", Kind.REGALIA, Rank.UNCOMMON, 1_650),
    ANCHOR_SIGNET("Anchor Signet", Kind.RING, Rank.UNCOMMON, 1_700),
    PEARL_EARRINGS("Pearl Earrings", Kind.RING, Rank.UNCOMMON, 1_800),
    GOLD_POUCH("Gold Pouch", Kind.REGALIA, Rank.UNCOMMON, 1_900),
    SUN_CUFF("Sun Cuff", Kind.RING, Rank.UNCOMMON, 1_950),
    TURQUOISE_COLLAR("Turquoise Collar", Kind.NECKLACE, Rank.UNCOMMON, 2_000),
    RUBY_BANGLE("Ruby Bangle", Kind.RING, Rank.UNCOMMON, 2_100),
    GOLDEN_LAUREL("Golden Laurel", Kind.REGALIA, Rank.UNCOMMON, 2_200),
    CUT_EMERALD("Cut Emerald", Kind.GEM, Rank.RARE, 3_200),
    OVAL_SAPPHIRE("Oval Sapphire", Kind.GEM, Rank.RARE, 3_500),
    WING_EAR_CUFF("Wing Ear Cuff", Kind.RING, Rank.RARE, 3_600),
    GALLEON_NECKLACE("Galleon Necklace", Kind.NECKLACE, Rank.RARE, 3_900),
    EMERALD_RING("Emerald Ring", Kind.RING, Rank.RARE, 4_000),
    SAPPHIRE_RING("Sapphire Ring", Kind.RING, Rank.RARE, 4_200),
    ONYX_FANG_COLLAR("Onyx Fang Collar", Kind.NECKLACE, Rank.RARE, 4_400),
    EMERALD_BRACELET("Emerald Bracelet", Kind.RING, Rank.RARE, 4_500),
    AMETHYST_COLLAR("Amethyst Collar", Kind.NECKLACE, Rank.RARE, 4_600),
    LAPIS_COLLAR("Lapis Collar", Kind.NECKLACE, Rank.RARE, 4_800),
    PEARL_SHELL_NECKLACE("Pearl Shell Necklace", Kind.NECKLACE, Rank.RARE, 5_000),
    MOON_NECKLACE("Moon Necklace", Kind.NECKLACE, Rank.RARE, 5_200),
    SUN_MEDALLION("Sun Medallion", Kind.NECKLACE, Rank.RARE, 5_500),
    SKULL_RING("Skull Ring", Kind.RING, Rank.RARE, 5_600),
    CORSAIR_NECKLACE("Corsair Necklace", Kind.NECKLACE, Rank.RARE, 5_800),
    GOLD_COMPASS("Gold Compass", Kind.REGALIA, Rank.RARE, 6_000),
    RUBY_ROSE("Ruby Rose", Kind.REGALIA, Rank.RARE, 6_200),
    GALLEON_AMPHORA("Galleon Amphora", Kind.REGALIA, Rank.RARE, 6_800),
    RUBY_HEART_RING("Ruby Heart Ring", Kind.RING, Rank.RARE, 7_000),
    RAINBOW_OPAL("Rainbow Opal", Kind.GEM, Rank.RARE, 7_200),
    GEMMED_CHALICE("Gemmed Chalice", Kind.REGALIA, Rank.RARE, 7_500),
    BRILLIANT_DIAMOND("Brilliant Diamond", Kind.GEM, Rank.LEGENDARY, 13_000),
    HEART_RUBY("Heart Ruby", Kind.GEM, Rank.LEGENDARY, 14_000),
    EMERALD_DROP_NECKLACE("Emerald Drop Necklace", Kind.NECKLACE, Rank.LEGENDARY, 14_500),
    DIAMOND_SOLITAIRE("Diamond Solitaire", Kind.RING, Rank.LEGENDARY, 15_000),
    RUBY_HEART_NECKLACE("Ruby Heart Necklace", Kind.NECKLACE, Rank.LEGENDARY, 16_000),
    SAPPHIRE_COLLAR("Sapphire Collar", Kind.NECKLACE, Rank.LEGENDARY, 18_000),
    DIAMOND_BRACELET("Diamond Bracelet", Kind.RING, Rank.LEGENDARY, 19_000),
    SERPENT_COLLAR("Serpent Collar", Kind.NECKLACE, Rank.LEGENDARY, 20_000),
    EMERALD_WINGS("Emerald Wings", Kind.REGALIA, Rank.LEGENDARY, 21_000),
    DRAGON_RING("Dragon Ring", Kind.RING, Rank.LEGENDARY, 22_000),
    SAPPHIRE_TIARA("Sapphire Tiara", Kind.REGALIA, Rank.LEGENDARY, 25_000),
    RUBY_SCEPTER("Ruby Scepter", Kind.REGALIA, Rank.LEGENDARY, 28_000),
    ROYAL_ORB("Royal Orb", Kind.REGALIA, Rank.LEGENDARY, 30_000),
    JEWEL_CHEST("Jewel Chest", Kind.REGALIA, Rank.LEGENDARY, 32_000),
    BLACK_PEARL("Black Pearl", Kind.GEM, Rank.MYTHICAL, 70_000),
    DIAMOND_COLLAR("Diamond Collar", Kind.NECKLACE, Rank.MYTHICAL, 80_000),
    RUBY_CROWN("Ruby Crown", Kind.REGALIA, Rank.MYTHICAL, 110_000),
    TRIDENT_CROWN("Trident Crown", Kind.REGALIA, Rank.MYTHICAL, 130_000);

    /** What a piece is. */
    public enum Kind {
        NECKLACE("Necklace"), GEM("Gem"), RING("Jewelry"), REGALIA("Treasure");

        public final String title;

        Kind(String title) {
            this.title = title;
        }
    }

    public final String label;
    public final Kind kind;
    public final Rank rank;
    /** What it is worth in an ordinary town (Hexes). */
    public final int worth;
    /** Its item: hexhaki:jewel_&lt;name&gt;. */
    public final String item;

    Jewel(String label, Kind kind, Rank rank, int worth) {
        this.label = label;
        this.kind = kind;
        this.rank = rank;
        this.worth = worth;
        this.item = "jewel_" + this.name().toLowerCase(java.util.Locale.ROOT);
    }

    /** The jewel of item id {@code id} ("hexhaki:jewel_garnet"), or null. */
    public static Jewel of(String id) {
        if (id == null || !id.startsWith("hexhaki:jewel_")) {
            return null;
        }
        for (Jewel j : values()) {
            if (id.length() == j.item.length() + 8 && id.endsWith(j.item)) {
                return j;
            }
        }
        return null;
    }

    /** Those of {@code rank} (0 common to 4 mythical). */
    public static List<Jewel> of(int rank) {
        List<Jewel> out = new ArrayList<>();
        for (Jewel j : values()) {
            if (j.rank.ordinal() == rank) {
                out.add(j);
            }
        }
        return out;
    }
}
