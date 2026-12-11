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
package com.hexhaki.piece.fleet;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.IntUnaryOperator;

/**
 * 5.4.3 (the owner's sea exploration list, item 7: "If you manage to sink a ship, they can leave provisions, like chests floating in the
 * water ... they can have food, ores, like nothing too valuable. Depending on the size, the better the rewards, obviously. But you do have
 * to sink the ship to get the rewards"): what a sunk ship of the sea's own leaves floating, pure.
 * <ul>
 *   <li>Her crates ({@link #crates}): a starter (tier 1) 2, a medium hull 3, a flagship 4 or 5.</li>
 *   <li>Each crate's stacks ({@link #roll}): drawn from her side's stores (food, ores and metal, her ship's own stores), more stacks and
 *       bigger ones the bigger she is; a flagship's crates may hold a little gold or, seldom, an emerald. Never anything precious
 *       (no diamonds, nothing of the Nether's or the End's, no gear): "nothing too valuable".</li>
 * </ul>
 * Random draws come from {@code rand} (bound: a value in 0..bound-1), so a test can drive it.
 */
public final class CrateLoot {
    /** One store: an item id, its draw weight for pirates and for Marines, the least and most of it (a starter's), the least tier. */
    public record Store(String item, int pirate, int marine, int least, int most, int tier) {
    }

    /** The stores a crate is drawn from. */
    public static final List<Store> STORES = List.of(
        // food
        new Store("minecraft:bread", 10, 12, 3, 8, 1),
        new Store("minecraft:cooked_cod", 8, 8, 3, 8, 1),
        new Store("minecraft:cooked_salmon", 6, 6, 2, 6, 1),
        new Store("minecraft:apple", 8, 8, 3, 8, 1),
        new Store("minecraft:baked_potato", 6, 8, 3, 8, 1),
        new Store("minecraft:carrot", 6, 6, 4, 10, 1),
        new Store("minecraft:dried_kelp", 6, 4, 6, 16, 1),
        new Store("minecraft:cooked_beef", 4, 6, 2, 5, 2),
        new Store("minecraft:pumpkin_pie", 3, 3, 1, 3, 2),
        // ores and metal
        new Store("minecraft:coal", 8, 8, 6, 16, 1),
        new Store("minecraft:raw_iron", 6, 6, 3, 8, 1),
        new Store("minecraft:iron_ingot", 4, 7, 2, 6, 1),
        new Store("minecraft:raw_copper", 6, 5, 4, 12, 1),
        new Store("minecraft:copper_ingot", 4, 4, 3, 8, 1),
        new Store("minecraft:gold_nugget", 9, 4, 6, 18, 1),
        new Store("minecraft:redstone", 3, 4, 4, 10, 2),
        new Store("minecraft:lapis_lazuli", 3, 3, 3, 9, 2),
        new Store("minecraft:gold_ingot", 4, 2, 1, 3, 2),
        new Store("minecraft:emerald", 2, 1, 1, 2, 3),
        // her stores
        new Store("minecraft:oak_planks", 6, 6, 8, 24, 1),
        new Store("minecraft:string", 5, 5, 3, 9, 1),
        new Store("minecraft:gunpowder", 5, 6, 2, 6, 1),
        new Store("hexhaki:fleet_cannonball", 4, 6, 3, 8, 1),
        new Store("minecraft:paper", 3, 4, 3, 9, 1));

    /**
     * 5.4.3 (the owner: "the chest models, like depending on their rarity, the stuff that is inside, they have a different color"): each
     * store's grade (fleet/ChestArt's ranks; not named: common). A chest's rank is its best store's ({@link #rank}): plain provisions a
     * common oak chest, iron, a little gold, redstone, lapis or the ship's shot an uncommon copper-bound one, gold ingots or an emerald a
     * rare one. A sunk ship's chests are never more ("nothing too valuable"); the legendary gold and the mythical diamond are for treasure.
     */
    public static final Map<String, Integer> GRADES = Map.of(
        "minecraft:iron_ingot", ChestArt.UNCOMMON,
        "minecraft:gold_nugget", ChestArt.UNCOMMON,
        "minecraft:redstone", ChestArt.UNCOMMON,
        "minecraft:lapis_lazuli", ChestArt.UNCOMMON,
        "hexhaki:fleet_cannonball", ChestArt.UNCOMMON,
        "minecraft:gold_ingot", ChestArt.RARE,
        "minecraft:emerald", ChestArt.RARE);
    /** The best a sunk ship's chest may be. */
    public static final int SEA_BEST = ChestArt.RARE;

    /** The most stacks one crate holds (a Minecraft chest holds 27). */
    public static final int MOST_STACKS = 7;
    /** A floating chest's half width and height (blocks: fleet/FloatingCrate's 0.875 cube). */
    public static final double HALF = 0.4375;
    public static final double HIGH = 0.875;
    /**
     * How far clear of her bulwarks a chest is thrown from (blocks), the farthest out it is looked for, the room kept about it, and how
     * high its toss takes it (the column over the sea that must be hers to none: from under her waterline to over its toss).
     */
    static final double CLEAR = 0.2;
    static final double OUT_MOST = 5.0;
    static final double ROOM = 0.06;
    static final double RISE = 1.3;
    /** A thrown chest's way out from her side and up (blocks a tick): the least, and the most more at random. */
    public static final double OUT = 0.08;
    public static final double OUT_MORE = 0.06;
    public static final double UP = 0.22;
    public static final double UP_MORE = 0.08;

    private CrateLoot() {
    }

    /** How many crates a sunk ship of {@code tier} (1 starter, 2 medium, 3 flagship) leaves. */
    public static int crates(int tier, IntUnaryOperator rand) {
        return switch (Math.max(1, Math.min(3, tier))) {
            case 1 -> 2;
            case 2 -> 3;
            default -> 4 + rand.applyAsInt(2);
        };
    }

    /**
     * Where the {@code k}th of {@code n} chests of a sinking ship of type {@code t} is thrown from: her frame's x, y, z and its side (+1
     * starboard, -1 port). Alternately to starboard and port along the middle of her length, a little over her weather deck's height and
     * outside her bulwarks, over a column of the sea clear of all of hers (her solids, as her decks' collision has them: a raised bow, a
     * gun's muzzle, her channels) from under her waterline to over its toss: it only ever falls away from her into the sea, never onto her.
     */
    public static double[] overSide(ShipType t, int k, int n, DeckSolver solver) {
        double u = (k + 0.5) / Math.max(1, n);
        double z = (t.minZ + t.maxZ) * 0.5 + (u - 0.5) * (t.maxZ - t.minZ) * 0.7;
        double side = k % 2 == 0 ? 1.0 : -1.0;
        double band = Math.max(0.5, t.halfWidth(z, t.deckY));
        double y = t.deckY + 0.6;
        double x = band + HALF + CLEAR;
        while (x < band + OUT_MOST && !clear(t, side * x, y, z, solver)) {
            x += 0.25;
        }
        return new double[] {side * x, y, z, side};
    }

    /** Whether a chest at (x, z) of her frame has the sea to itself from under her waterline to over its toss from {@code y}. */
    static boolean clear(ShipType t, double x, double y, double z, DeckSolver solver) {
        for (double at = -1.0; at <= y + RISE; at += 0.25) {
            if (solver.penetration(t, x, at - ROOM, z, HALF + ROOM, HIGH + ROOM * 2.0) > 0.0) {
                return false;
            }
        }
        return true;
    }

    /** One crate's stacks (item id and count) for a ship of {@code tier} of {@code side} ("pirate" or "marine"). */
    public static List<String[]> roll(int tier, String side, IntUnaryOperator rand) {
        int t = Math.max(1, Math.min(3, tier));
        boolean marine = "marine".equals(side);
        List<Store> open = new ArrayList<>();
        int total = 0;
        for (Store s : STORES) {
            int w = marine ? s.marine() : s.pirate();
            if (s.tier() <= t && w > 0) {
                open.add(s);
                total += w;
            }
        }
        int stacks = Math.min(MOST_STACKS, 2 + t + rand.applyAsInt(2));
        List<String[]> out = new ArrayList<>();
        List<String> taken = new ArrayList<>();
        // a repeat draw is drawn again (one stack of each store a crate), a few tries at most
        for (int k = 0, tries = 0; out.size() < stacks && total > 0 && tries < stacks * 6; k++, tries++) {
            int pick = rand.applyAsInt(total);
            Store chosen = null;
            for (Store s : open) {
                pick -= marine ? s.marine() : s.pirate();
                if (pick < 0) {
                    chosen = s;
                    break;
                }
            }
            if (chosen == null || taken.contains(chosen.item())) {
                continue;
            }
            taken.add(chosen.item());
            out.add(new String[] {chosen.item(), Integer.toString(count(chosen, t, rand))});
        }
        return out;
    }

    /** The rank (fleet/ChestArt's) of a chest holding {@code drawn} ({@code {item id, count}}): its best store's. */
    public static int rank(List<String[]> drawn) {
        int best = ChestArt.COMMON;
        for (String[] one : drawn) {
            best = Math.max(best, GRADES.getOrDefault(one[0], ChestArt.COMMON));
        }
        return Math.min(SEA_BEST, best);
    }

    /** How many of a store a crate of a ship of {@code tier} holds: a quarter more a tier above a starter's, never past a stack. */
    public static int count(Store s, int tier, IntUnaryOperator rand) {
        int n = s.least() + rand.applyAsInt(s.most() - s.least() + 1);
        return Math.max(1, Math.min(64, Math.round(n * (1.0F + 0.25F * (Math.max(1, Math.min(3, tier)) - 1)))));
    }
}
