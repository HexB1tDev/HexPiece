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

import java.util.ArrayList;
import java.util.List;

/**
 * What a statue shines with (pure). The sculptures are thought out in gold, copper and coal; what is set into the world is worth nothing: gold
 * leaf over plain stone (PieceBlocks), sheets of copper no one can melt down, charred wood. A place of the old world is a sight to find, never a
 * mine: what is to be won there lies in its chests.
 */
public final class Gilt {
    public static final String LEAF = "hexhaki:gilded_stone";
    public static final String WORN = "hexhaki:worn_gilded_stone";

    /** A place and what is there: a state as it was thought out. */
    public record Cell(int x, int y, int z, String state) {
    }

    private Gilt() {
    }

    /** Where in the world {@code site} was thought out in something dear, and in what. */
    public static List<Cell> cells(OldWorld.Site site) {
        Carving c = site.find.carve(site.seed);
        List<Cell> out = new ArrayList<>();
        for (int x = c.x0; x < c.x0 + c.nx; x++) {
            for (int z = c.z0; z < c.z0 + c.nz; z++) {
                for (int y = c.y0; y < c.y0 + c.ny; y++) {
                    String meant = c.meant(x, y, z);
                    if (!meant.isEmpty() && !of(meant).equals(meant)) {
                        out.add(new Cell(site.x + OldWorld.turnX(site.turn, x, z), site.y + y, site.z + OldWorld.turnZ(site.turn, x, z), meant));
                    }
                }
            }
        }
        return out;
    }

    /** What is set in the world for {@code state}: the same, unless a player could grow rich on it. */
    public static String of(String state) {
        return switch (state) {
            case "minecraft:gold_block" -> LEAF;
            case "minecraft:raw_gold_block" -> WORN;
            case "minecraft:copper_block", "minecraft:waxed_copper_block" -> "minecraft:waxed_cut_copper";
            case "minecraft:exposed_copper", "minecraft:waxed_exposed_copper" -> "minecraft:waxed_exposed_cut_copper";
            case "minecraft:weathered_copper", "minecraft:waxed_weathered_copper" -> "minecraft:waxed_weathered_cut_copper";
            case "minecraft:oxidized_copper", "minecraft:waxed_oxidized_copper" -> "minecraft:waxed_oxidized_cut_copper";
            case "minecraft:coal_block" -> "minecraft:black_terracotta";
            default -> state;
        };
    }

    /**
     * What is to be set where the block {@code is} stands in the place of {@code meant}, thought out in something dear; null: nothing, it is not
     * the find's own any more.
     */
    public static String instead(String is, String meant) {
        String to = of(is);
        return to.equals(is) || of(meant).equals(meant) || !kind(is).equals(kind(meant)) ? null : to;
    }

    private static String kind(String name) {
        return name.contains("gold") ? "gold" : name.contains("copper") ? "copper" : "coal";
    }

    /** Whether the block {@code name} can be made into nine of something worth having: none is ever to stand open in the world. */
    public static boolean dear(String name) {
        return name.startsWith("minecraft:") && (!of(name).equals(name) || switch (name.substring(10)) {
            case "iron_block", "raw_iron_block", "raw_copper_block", "diamond_block", "emerald_block", "lapis_block", "redstone_block", "netherite_block", "ancient_debris", "beacon",
                "enchanting_table", "conduit", "lodestone" -> true;
            default -> name.endsWith("_ore");
        });
    }
}
