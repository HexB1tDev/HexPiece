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

import com.hexhaki.piece.fleet.ChestArt;
import com.hexhaki.piece.fleet.CrateLoot;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.function.IntUnaryOperator;

/** What lies in the chests and the barrels of the old world's finds (pure): the finer the harder the place is to miss from the sea. */
public final class RuinLoot {
    /** A chest's rank's weights (common to mythical, in a thousand): in a small find, in a great one. */
    static final int[][] CHEST = {{470, 360, 140, 27, 3}, {110, 380, 350, 135, 25}};
    /** Offerings that lie on top in a chest: old coin, and what a pilgrim leaves. */
    private static final String[][] OFFERED = {{"minecraft:gold_nugget", "6", "18"}, {"minecraft:raw_gold", "2", "6"}, {"minecraft:gold_ingot", "1", "4"}, {"minecraft:amethyst_shard", "2", "6"}, {"minecraft:lapis_lazuli", "3", "9"}, {"minecraft:emerald", "1", "3"}};
    /** What is left in a barrel. */
    private static final String[][] STORED = {{"minecraft:bread", "2", "5"}, {"minecraft:apple", "2", "6"}, {"minecraft:dried_kelp", "4", "12"}, {"minecraft:cooked_cod", "2", "5"}, {"minecraft:potato", "3", "8"}, {"minecraft:wheat", "4", "12"}, {"minecraft:string", "2", "6"},
        {"minecraft:coal", "3", "8"}, {"minecraft:paper", "2", "6"}, {"minecraft:candle", "1", "4"}, {"minecraft:gunpowder", "1", "4"}, {"minecraft:arrow", "4", "12"}};
    /** How many barrels in a hundred hold anything. */
    static final int FULL = 45;

    private RuinLoot() {
    }

    /** A chest of {@code find}: item ids and counts. */
    public static List<String[]> chest(Find find, IntUnaryOperator rand) {
        int rank = CrateLoot.rank(CHEST[find.great() ? 1 : 0], rand);
        List<String[]> out = new ArrayList<>(CrateLoot.roll(rank, "pirate", rand));
        for (int k = 0; k <= (rank > ChestArt.UNCOMMON ? 1 : 0); k++) {
            String[] one = OFFERED[rand.applyAsInt(OFFERED.length)];
            if (out.stream().noneMatch(o -> o[0].equals(one[0]))) {
                out.add(some(one, rand));
            }
        }
        return out;
    }

    /** A barrel's stores; most of them have been emptied long ago. */
    public static List<String[]> barrel(IntUnaryOperator rand) {
        List<String[]> out = new ArrayList<>();
        if (rand.applyAsInt(100) >= FULL) {
            return out;
        }
        int n = 1 + rand.applyAsInt(3);
        for (int k = 0; k < n; k++) {
            String[] one = STORED[rand.applyAsInt(STORED.length)];
            if (out.stream().noneMatch(o -> o[0].equals(one[0]))) {
                out.add(some(one, rand));
            }
        }
        return out;
    }

    private static String[] some(String[] of, IntUnaryOperator rand) {
        int least = Integer.parseInt(of[1]);
        return new String[] {of[0], String.valueOf(least + rand.applyAsInt(Integer.parseInt(of[2]) - least + 1))};
    }

    /** {@code n} of a container's {@code slots}, no slot twice: things lie about in it, not in a row. */
    public static List<Integer> slots(int n, int slots, IntUnaryOperator rand) {
        Set<Integer> out = new TreeSet<>();
        while (out.size() < Math.min(n, slots)) {
            out.add(rand.applyAsInt(slots));
        }
        return new ArrayList<>(out);
    }
}
