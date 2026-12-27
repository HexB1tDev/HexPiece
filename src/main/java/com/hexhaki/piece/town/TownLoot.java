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
package com.hexhaki.piece.town;

import java.util.ArrayList;
import java.util.List;
import java.util.function.IntUnaryOperator;

/** What the people of a town keep in their chests and barrels, each house its own trade's goods (pure): item ids and counts. */
public final class TownLoot {
    private static final String[][] FOOD = {{"bread", "1", "4"}, {"apple", "1", "3"}, {"potato", "2", "6"}, {"carrot", "2", "5"}, {"cooked_cod", "1", "3"}, {"dried_kelp", "2", "6"}, {"egg", "1", "3"}, {"wheat", "2", "8"}, {"sugar", "1", "4"}};
    private static final String[][] HOME = {{"bread", "1", "3"}, {"apple", "1", "3"}, {"string", "1", "4"}, {"candle", "1", "3"}, {"paper", "1", "4"}, {"leather", "1", "2"}, {"white_wool", "1", "3"}, {"coal", "1", "5"}, {"flower_pot", "1", "1"},
        {"glass_bottle", "1", "2"}, {"book", "1", "1"}, {"iron_nugget", "2", "7"}, {"gold_nugget", "1", "5"}};
    private static final String[][] RICH = {{"gold_ingot", "1", "3"}, {"emerald", "1", "3"}, {"book", "1", "3"}, {"gold_nugget", "4", "12"}, {"amethyst_shard", "1", "4"}, {"candle", "2", "4"}, {"golden_apple", "1", "1"}, {"clock", "1", "1"}, {"lapis_lazuli", "2", "6"}};
    private static final String[][] STORE = {{"lantern", "1", "2"}, {"torch", "4", "12"}, {"arrow", "4", "12"}, {"compass", "1", "1"}, {"map", "1", "1"}, {"bucket", "1", "1"}, {"paper", "2", "6"}, {"string", "2", "6"}, {"leather", "1", "4"},
        {"iron_ingot", "1", "3"}, {"glass_bottle", "1", "4"}, {"sugar", "2", "6"}};
    private static final String[][] SMITH = {{"iron_ingot", "1", "4"}, {"coal", "2", "8"}, {"iron_nugget", "4", "12"}, {"chain", "1", "3"}, {"flint", "1", "4"}, {"iron_pickaxe", "1", "1"}, {"iron_axe", "1", "1"}, {"bucket", "1", "1"}, {"gold_nugget", "1", "4"}};
    private static final String[][] DOCTOR = {{"glass_bottle", "1", "4"}, {"honey_bottle", "1", "2"}, {"paper", "1", "4"}, {"glow_berries", "1", "4"}, {"red_mushroom", "1", "3"}, {"brown_mushroom", "1", "3"}, {"sugar", "1", "4"}, {"golden_carrot", "1", "2"}, {"string", "2", "5"}};
    private static final String[][] SHIPS = {{"oak_planks", "6", "20"}, {"spruce_planks", "6", "20"}, {"string", "3", "8"}, {"iron_nugget", "4", "12"}, {"white_wool", "2", "6"}, {"chain", "1", "3"}, {"iron_axe", "1", "1"}, {"slime_ball", "1", "2"}, {"honeycomb", "1", "4"}};
    private static final String[][] CARGO = {{"cod", "2", "6"}, {"salmon", "1", "4"}, {"wheat", "4", "12"}, {"potato", "3", "9"}, {"iron_ingot", "1", "2"}, {"cocoa_beans", "2", "6"}, {"sugar", "3", "8"}, {"gunpowder", "1", "4"}, {"leather", "1", "4"},
        {"gold_nugget", "2", "8"}, {"string", "2", "6"}};
    private static final String[][] FARM = {{"wheat", "4", "12"}, {"wheat_seeds", "3", "9"}, {"carrot", "3", "8"}, {"potato", "3", "8"}, {"bone_meal", "2", "6"}, {"beetroot_seeds", "2", "6"}, {"hay_block", "1", "2"}, {"pumpkin", "1", "1"}, {"iron_hoe", "1", "1"}};

    private TownLoot() {
    }

    /** All that may lie in the containers of the house {@code what}. */
    static String[][] goods(String what, boolean chest) {
        return switch (what) {
            case "MAYOR", "NOBLE" -> chest ? RICH : FOOD;
            case "STORE", "STALL" -> STORE;
            case "SMITHY" -> SMITH;
            case "DOCTOR" -> DOCTOR;
            case "SHIPWRIGHT" -> SHIPS;
            case "WAREHOUSE", "PIER", "CRANE", "LIGHTHOUSE" -> CARGO;
            case "FARM", "WINDMILL", "FIELD" -> FARM;
            case "INN", "BAKERY" -> FOOD;
            default -> chest ? HOME : FOOD;
        };
    }

    /** What lies in one of them: a few kinds, no kind twice; a barrel is empty now and then. */
    public static List<String[]> of(String what, boolean chest, IntUnaryOperator rand) {
        List<String[]> out = new ArrayList<>();
        if (!chest && rand.applyAsInt(4) == 0) {
            return out;
        }
        String[][] all = goods(what, chest);
        int n = (chest ? 3 : 1) + rand.applyAsInt(3);
        for (int k = 0; k < n; k++) {
            String[] one = all[rand.applyAsInt(all.length)];
            int least = Integer.parseInt(one[1]);
            int many = least + rand.applyAsInt(Integer.parseInt(one[2]) - least + 1);
            if (many > 0 && out.stream().noneMatch(o -> o[0].equals("minecraft:" + one[0]))) {
                out.add(new String[] {"minecraft:" + one[0], String.valueOf(many)});
            }
        }
        return out;
    }
}
