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

import java.util.ArrayList;
import java.util.List;
import java.util.function.IntUnaryOperator;

/**
 * Which jewel lies in which chest (pure): the finer the chest (fleet/ChestArt's five ranks), the likelier and the finer, and a mythical one
 * once in a dozen mythical chests. Sunk ships, the old world's chests, buried treasure, warlords, beasts and vaults all draw from here.
 */
public final class JewelLoot {
    /** The rank from which a noble takes an interest. */
    public static final int NOBLE = 3;
    /** The chance (percent) of a jewel in a chest of each rank, and the weights of its own rank (common to mythical). */
    static final int[] ONE = {25, 50, 60, 100, 100};
    static final int[][] OF = {{100, 0, 0, 0, 0}, {65, 35, 0, 0, 0}, {0, 60, 40, 0, 0}, {0, 0, 80, 20, 0}, {0, 0, 32, 60, 8}};
    /** The chance (percent) of a second beside it, two ranks under the chest's own. */
    static final int[] TWO = {0, 0, 0, 30, 50};
    /** What a noble pays, against its worth: the least and the most. */
    static final double LEAST = 1.0;
    static final double MOST = 1.3;

    private JewelLoot() {
    }

    /** The jewels in a chest of {@code rank}: none, one or two, no two the same. */
    public static List<Jewel> of(int rank, IntUnaryOperator rand) {
        int r = Math.max(0, Math.min(ONE.length - 1, rank));
        List<Jewel> out = new ArrayList<>();
        if (rand.applyAsInt(100) < ONE[r]) {
            int pick = rand.applyAsInt(100);
            int of = 0;
            while (pick >= OF[r][of]) {
                pick -= OF[r][of++];
            }
            out.add(one(of, rand));
        }
        if (rand.applyAsInt(100) < TWO[r]) {
            Jewel more = one(r - 2, rand);
            if (!out.contains(more)) {
                out.add(more);
            }
        }
        return out;
    }

    /** The same as item ids and counts. */
    public static List<String[]> stacks(int rank, IntUnaryOperator rand) {
        List<String[]> out = new ArrayList<>();
        for (Jewel j : of(rank, rand)) {
            out.add(new String[] {"hexhaki:" + j.item, "1"});
        }
        return out;
    }

    private static Jewel one(int rank, IntUnaryOperator rand) {
        List<Jewel> all = Jewel.of(rank);
        return all.get(rand.applyAsInt(all.size()));
    }

    /** What a chest of {@code rank} holds in jewels on the whole (Hexes). */
    public static double worth(int rank) {
        double sum = 0.0;
        for (int of = 0; of < OF[rank].length; of++) {
            sum += OF[rank][of] == 0 ? 0.0 : ONE[rank] / 100.0 * OF[rank][of] / 100.0 * middle(of);
        }
        return sum + (TWO[rank] == 0 ? 0.0 : TWO[rank] / 100.0 * middle(rank - 2));
    }

    private static double middle(int rank) {
        return Jewel.of(rank).stream().mapToInt(j -> j.worth).average().orElse(0.0);
    }

    /** What the noble of {@code seed} gives for {@code jewel}, always the same; 0 for one beneath them. */
    public static int noble(Jewel jewel, int seed) {
        if (jewel == null || jewel.rank.ordinal() < NOBLE) {
            return 0;
        }
        int h = (seed * 31 + jewel.item.hashCode()) * 0x9E3779B1;
        h = (h ^ h >>> 15) * 0x85EBCA6B;
        double u = ((h ^ h >>> 13) >>> 8) / (double) (1 << 24);
        return (int) Math.round(jewel.worth * (LEAST + (MOST - LEAST) * u) / 100.0) * 100;
    }
}
