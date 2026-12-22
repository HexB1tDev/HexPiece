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
package com.hexhaki.piece.treasure;

import com.hexhaki.piece.world.IslandField;
import com.hexhaki.piece.world.RiverField;
import java.util.ArrayList;
import java.util.List;
import java.util.function.IntUnaryOperator;

/**
 * 5.4.4 (the owner's sea exploration list, items 9 and 10: "You're gonna get a map. It's a chance. This is a really chance-based thing.
 * A custom map of ours ... it's gonna signal an island with an X mark, exactly where the spot that it is ... It's a buried chest. And
 * these chests have devil fruits in them ... there's going to be different tiers of maps ... Common, uncommon, rare, legendary, and
 * mythical ... If it's a mythical, it's a randomly picked mythical devil fruit"): where treasure maps come from and where their X is,
 * pure.
 * <ul>
 *   <li>A sunk ship of the sea's own may leave one ({@link #CHANCE}, by her tier: the bigger, the likelier), in one of her floating
 *       chests (fleet/CrateLoot): a ship's provisions, and seldom the way to a fruit.</li>
 *   <li>Its rank by chance ({@link #WEIGHTS}, by her tier: mythical the rarest, likelier from a flagship); its fruit one of that rank's
 *       free fruits (fleet/FruitLedger.pick: none left there, the rank below's).</li>
 *   <li>Its X on one of the islands about where she sank (world/IslandField: the nine cells about her), inland ({@link #INLAND} of the
 *       way to the coast, the coast's own lobes), never in a river's valley (world/RiverField) nor near the shore: dry ground to dig.</li>
 * </ul>
 */
public final class TreasureRules {
    /** The chance (percent) a sunk ship of tier 1, 2, 3 leaves a treasure map. */
    public static final int[] CHANCE = {0, 12, 22, 38};
    /**
     * The chance (in a thousand) of a Magical Root (treasure/MagicalRootItem): in one of the chests of a sunk ship of tier 1, 2, 3, beside
     * the fruit in a chest of buried treasure, and in a legendary beast's chest. A flagship's is about as rare as a mythical map.
     */
    public static final int[] ROOT_SHIP = {0, 4, 10, 25};
    public static final int ROOT_BURIED = 50;
    public static final int ROOT_BEAST = 200;
    /** A map's rank's weights (common to mythical) from a ship of tier 1, 2, 3. */
    public static final int[][] WEIGHTS = {
        {0, 0, 0, 0, 0},
        {55, 28, 12, 4, 1},
        {40, 30, 18, 9, 3},
        {25, 28, 24, 16, 7}};
    /** How far inland the X lies (a share of the way from the island's middle to its coast that way): least and most. */
    public static final double INLAND_LEAST = 0.15;
    public static final double INLAND_MOST = 0.55;
    /** The field the X's ground must reach (dry, well above the coast's) and its river valley's least (clear of the river). */
    public static final double DRY = IslandField.COAST + 0.3;
    public static final double CLEAR_OF_RIVER = 0.55;
    /** Tries for a spot on an island before its middle is taken. */
    static final int TRIES = 24;

    private TreasureRules() {
    }

    /** Whether a sunk ship of {@code tier} leaves a map. */
    public static boolean found(int tier, IntUnaryOperator rand) {
        return rand.applyAsInt(100) < CHANCE[Math.max(1, Math.min(3, tier))];
    }

    /** Whether a chest whose chance is {@code chance} in a thousand holds a Magical Root. */
    public static boolean root(int chance, IntUnaryOperator rand) {
        return rand.applyAsInt(1000) < chance;
    }

    /** The chance (in a thousand) of a sunk ship of {@code tier}. */
    public static int rootShip(int tier) {
        return ROOT_SHIP[Math.max(1, Math.min(3, tier))];
    }

    /** A map's rank (0 common to 4 mythical) from a ship of {@code tier}. */
    public static int rank(int tier, IntUnaryOperator rand) {
        int[] w = WEIGHTS[Math.max(1, Math.min(3, tier))];
        int total = 0;
        for (int x : w) {
            total += x;
        }
        int pick = rand.applyAsInt(total);
        for (int r = 0; r < w.length; r++) {
            pick -= w[r];
            if (pick < 0) {
                return r;
            }
        }
        return 0;
    }

    /** The islands about (x, z): those of its cell and the eight about it (world/IslandField.held: middle x, z, radius, lobes' phases). */
    public static List<double[]> islands(double x, double z, long seed) {
        int ci = (int) Math.floor(x / IslandField.CELL);
        int cj = (int) Math.floor(z / IslandField.CELL);
        List<double[]> out = new ArrayList<>();
        for (int di = -1; di <= 1; di++) {
            for (int dj = -1; dj <= 1; dj++) {
                double[] is = IslandField.held(ci + di, cj + dj, seed);
                if (is != null) {
                    out.add(is);
                }
            }
        }
        return out;
    }

    /**
     * The X on the island {@code is}: (x, z), inland on dry ground clear of its rivers; its middle's way if no try finds one; null if the
     * island has no such ground at all.
     */
    public static int[] spot(double[] is, long seed, IntUnaryOperator rand) {
        for (int k = 0; k < TRIES; k++) {
            double a = rand.applyAsInt(3600) / 3600.0 * Math.PI * 2.0;
            double share = INLAND_LEAST + (INLAND_MOST - INLAND_LEAST) * rand.applyAsInt(1000) / 1000.0;
            double d = IslandField.coast(is, a) * share;
            int x = (int) Math.floor(is[0] + Math.cos(a) * d);
            int z = (int) Math.floor(is[1] + Math.sin(a) * d);
            if (ground(x, z, seed)) {
                return new int[] {x, z};
            }
        }
        // its middle, then out along a few ways from it
        for (int k = 0; k < 16; k++) {
            double a = k / 16.0 * Math.PI * 2.0;
            for (double share = 0.0; share <= INLAND_MOST; share += 0.05) {
                double d = IslandField.coast(is, a) * share;
                int x = (int) Math.floor(is[0] + Math.cos(a) * d);
                int z = (int) Math.floor(is[1] + Math.sin(a) * d);
                if (ground(x, z, seed)) {
                    return new int[] {x, z};
                }
            }
        }
        return null;
    }

    /** Whether (x, z) is dry ground to bury a chest in: well inland, out of a river's valley. */
    public static boolean ground(double x, double z, long seed) {
        return IslandField.field(x, z, seed) >= DRY && RiverField.field(x, z, seed) >= CLEAR_OF_RIVER;
    }

    /**
     * A map for a ship of {@code tier} sunk at (x, z): its X's island, and the X; null if no island about has dry ground (then no map).
     * The island is drawn at random among those about her.
     */
    public static double[][] place(double x, double z, long seed, IntUnaryOperator rand) {
        List<double[]> near = islands(x, z, seed);
        while (!near.isEmpty()) {
            double[] is = near.remove(rand.applyAsInt(near.size()));
            int[] at = spot(is, seed, rand);
            if (at != null) {
                return new double[][] {is, {at[0], at[1]}};
            }
        }
        return null;
    }

    /** The compass's eight ways, from north clockwise. */
    static final String[] WAYS = {"north", "north-east", "east", "south-east", "south", "south-west", "west", "north-west"};

    /** The way from (fx, fz) to (tx, tz) as the compass names it (Minecraft's north is -z, east +x). */
    public static String way(double fx, double fz, double tx, double tz) {
        double bearing = Math.toDegrees(Math.atan2(tx - fx, -(tz - fz)));
        int k = (int) Math.floor(((bearing + 360.0 + 22.5) % 360.0) / 45.0);
        return WAYS[k % 8];
    }
}
