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
package com.hexhaki.piece.boss;

import com.hexhaki.piece.event.EventRules;
import com.hexhaki.piece.treasure.TreasureRules;
import com.hexhaki.piece.world.IslandField;
import com.hexhaki.piece.world.VillageGround;
import java.util.List;
import java.util.function.IntUnaryOperator;

/**
 * Where the legends show themselves (pure; server/BossGroundServer keeps them, the log's Map page draws them): a stretch of open sea for
 * the Kraken, a piece of an island for Pyrrhax. One opens now and then within reach of someone in the world, marked on everyone's map for
 * {@link #LAST}; whoever comes into it brings the legend up, and it is gone from the map, as it is when its time runs out with no one there.
 */
public final class BossGrounds {
    /** One on the map: its legend ("kraken" or "dragon"), its middle, how wide it is, and the game time it goes. */
    public record Ground(String kind, double x, double z, double radius, long until) {
        public boolean holds(double px, double pz) {
            return Math.hypot(px - this.x, pz - this.z) <= this.radius;
        }
    }

    public static final String KRAKEN = "kraken";
    public static final String DRAGON = "dragon";
    /** How long one lasts: ten minutes (ticks). */
    public static final int LAST = 12_000;
    /** How often one of each kind may open (ticks), its chance then (about one in twenty-five minutes), and the rest after one that went unvisited. */
    public static final int LOOK_EVERY = 1200;
    public static final double CHANCE = 0.04;
    public static final long QUIET = 12_000L;
    /** How long after someone comes into one its legend shows itself: least and most (ticks). */
    public static final int WAIT_LEAST = 60;
    public static final int WAIT_MOST = 200;
    /** Their widths: the sea is wide and a ship is slow to turn. */
    public static final double SEA_RADIUS = 170.0;
    public static final double LAND_RADIUS = 80.0;
    /** How far from the player it opens for: never on top of them, near enough to reach under sail (or on foot) before it goes. */
    public static final double SEA_NEAR = 280.0;
    public static final double SEA_FAR = 1100.0;
    public static final double LAND_NEAR = 130.0;
    public static final double LAND_FAR = 1000.0;
    /** Pyrrhax keeps this far from a town's middle. */
    public static final double TOWN_CLEAR = 170.0;
    /** Those this near are told as one opens. */
    public static final double TOLD = 1500.0;
    static final int TRIES = 36;

    private BossGrounds() {
    }

    public static String name(String kind) {
        return DRAGON.equals(kind) ? "Pyrrhax" : "The Kraken";
    }

    public static int colour(String kind) {
        return DRAGON.equals(kind) ? 0xFFFF7A3C : 0xFFC48BFF;
    }

    /** The middle of a stretch of open sea for the Kraken about (px, pz), the nearer the likelier; null if none is found. */
    public static double[] sea(double px, double pz, long seed, IntUnaryOperator rand) {
        for (int k = 0; k < TRIES; k++) {
            double a = rand.applyAsInt(3600) / 3600.0 * Math.PI * 2.0;
            // each try may reach a little farther than the last
            double d = SEA_NEAR + (SEA_FAR - SEA_NEAR) * (k + 1) / TRIES * rand.applyAsInt(1000) / 1000.0;
            double x = px + Math.cos(a) * d;
            double z = pz + Math.sin(a) * d;
            if (open(x, z, seed)) {
                return new double[] {x, z};
            }
        }
        return null;
    }

    /** Whether the whole of a stretch about (x, z) is open sea, clear of every island's shelf. */
    static boolean open(double x, double z, long seed) {
        for (double[] is : TreasureRules.islands(x, z, seed)) {
            if (Math.hypot(is[0] - x, is[1] - z) < is[2] + EventRules.ISLAND_CLEAR) {
                return false;
            }
        }
        for (int k = 0; k < 12; k++) {
            double a = Math.PI * 2.0 * k / 12;
            if (IslandField.field(x + Math.cos(a) * SEA_RADIUS, z + Math.sin(a) * SEA_RADIUS, seed) > IslandField.SEA + 0.05) {
                return false;
            }
        }
        return true;
    }

    /**
     * The middle of a piece of an island for Pyrrhax about (px, pz): dry ground inland, clear of the town, never on a warlord's island; null
     * if none is found.
     */
    public static double[] land(double px, double pz, long seed, IntUnaryOperator rand) {
        List<double[]> isles = TreasureRules.islands(px, pz, seed);
        isles.removeIf(is -> Math.hypot(is[0] - px, is[1] - pz) > is[2] + LAND_FAR
            || com.hexhaki.piece.world.Strongholds.on(is[0], is[1], seed) != null);
        for (int k = 0; k < TRIES && !isles.isEmpty(); k++) {
            double[] is = isles.get(rand.applyAsInt(isles.size()));
            int[] at = TreasureRules.spot(is, seed, rand);
            if (at == null) {
                isles.remove(is);
                continue;
            }
            double d = Math.hypot(at[0] - px, at[1] - pz);
            int[] town = VillageGround.chosen(is[0], is[1], seed);
            if (d >= LAND_NEAR && d <= LAND_FAR && (town == null || Math.hypot(town[0] * 16 - at[0], town[1] * 16 - at[1]) >= TOWN_CLEAR)) {
                return new double[] {at[0], at[1]};
            }
        }
        return null;
    }

    /** "640 blocks north-east". */
    public static String way(double dx, double dz) {
        String[] names = {"east", "south-east", "south", "south-west", "west", "north-west", "north", "north-east"};
        int k = (int) Math.floorMod(Math.round(Math.atan2(dz, dx) / (Math.PI / 4.0)), 8L);
        return Math.round(Math.hypot(dx, dz) / 10.0) * 10 + " blocks " + names[k];
    }
}
