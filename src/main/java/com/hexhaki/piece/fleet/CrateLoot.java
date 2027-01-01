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

import com.hexhaki.piece.armor.GrandFleet;
import com.hexhaki.piece.cooking.Seafood;
import com.hexhaki.piece.treasure.TreasureBlades;
import com.hexhaki.piece.treasure.TreasureRules;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.IntUnaryOperator;

/**
 * What a sunk ship of the sea's own leaves floating, pure.
 * <ul>
 *   <li>Her chests ({@link #crates}): a starter (tier 1) 2, a medium hull 3, a flagship 4 or 5.</li>
 *   <li>Each chest's rank is drawn first ({@link #SHIP}: the bigger she is, the finer; fleet/ChestArt's five, seen on it from afar), and
 *       everything in it by that rank ({@link #roll}): provisions ({@link #FOOD}, HexPiece's own dishes among them, the galley's in the
 *       better chests and the captain's table's in the best), her stores ({@link #STORES}: metal, powder, shot, the parts of a ship, the
 *       wildlife's hides), fine things ({@link #FINE}: jewels, a gun, the Grand Fleet's cloth and clothes), a blade
 *       (treasure/TreasureBlades), jewelry by its rank (jewel/JewelLoot), a named gun very seldom (gun/GunLoot) and, seldom, a Magical Root (treasure/TreasureRules.rootCargo).</li>
 *   <li>Her Hexes are shared among them (hexes/HexRules.cargo), more to the finer.</li>
 * </ul>
 * The rank is what a chest holds, so its look never lies: the more of a rank a store is, the later the chests it lies in start
 * ({@link Store#from}), and plain provisions make room ({@link Store#to}). Random draws come from {@code rand} (bound: a value in
 * 0..bound-1), so a test can drive it.
 */
public final class CrateLoot {
    /**
     * One store: an item id, or "#chapter" for any one item of that chapter of the cookbook (cooking/Seafood), or {@link #CLOTHES}; its
     * draw weight for pirates and for Marines, the least and most of it, and the ranks of the chests it lies in, first and last.
     */
    public record Store(String item, int pirate, int marine, int least, int most, int from, int to) {
        public boolean in(int rank) {
            return rank >= this.from && rank <= this.to;
        }
    }

    /** A piece of the Grand Fleet's clothes (armor/GrandFleet) of the chest's rank: a recruit's uncommon, a legend's mythical. */
    public static final String CLOTHES = "#clothes";

    /** Provisions. */
    public static final List<Store> FOOD = List.of(
        new Store("minecraft:bread", 4, 5, 4, 8, ChestArt.COMMON, ChestArt.UNCOMMON),
        new Store("minecraft:cooked_cod", 2, 2, 3, 8, ChestArt.COMMON, ChestArt.UNCOMMON),
        new Store("minecraft:apple", 3, 3, 3, 8, ChestArt.COMMON, ChestArt.UNCOMMON),
        new Store("minecraft:baked_potato", 2, 3, 3, 8, ChestArt.COMMON, ChestArt.UNCOMMON),
        new Store("minecraft:carrot", 2, 2, 4, 10, ChestArt.COMMON, ChestArt.COMMON),
        new Store("minecraft:dried_kelp", 2, 1, 6, 16, ChestArt.COMMON, ChestArt.COMMON),
        new Store("#pantry", 10, 12, 4, 8, ChestArt.COMMON, ChestArt.RARE),
        new Store("#cooked", 16, 14, 2, 5, ChestArt.COMMON, ChestArt.RARE),
        new Store("#smoked", 12, 14, 2, 5, ChestArt.COMMON, ChestArt.RARE),
        new Store("#galley", 18, 18, 2, 3, ChestArt.UNCOMMON, ChestArt.LEGENDARY),
        new Store("minecraft:golden_carrot", 4, 6, 3, 6, ChestArt.RARE, ChestArt.MYTHICAL),
        new Store("#house_specials", 20, 20, 1, 2, ChestArt.RARE, ChestArt.MYTHICAL),
        new Store("#captains_table", 16, 16, 1, 2, ChestArt.LEGENDARY, ChestArt.MYTHICAL));

    /** Her stores: metal and ores, what a ship is sailed, mended and armed with, hides and horns for the tailor. */
    public static final List<Store> STORES = List.of(
        new Store("minecraft:coal", 7, 7, 8, 16, ChestArt.COMMON, ChestArt.UNCOMMON),
        new Store("minecraft:raw_iron", 6, 6, 4, 8, ChestArt.COMMON, ChestArt.COMMON),
        new Store("minecraft:raw_copper", 6, 5, 5, 12, ChestArt.COMMON, ChestArt.COMMON),
        new Store("minecraft:oak_planks", 6, 6, 8, 24, ChestArt.COMMON, ChestArt.COMMON),
        new Store("minecraft:string", 5, 5, 4, 9, ChestArt.COMMON, ChestArt.UNCOMMON),
        new Store("minecraft:paper", 3, 4, 3, 9, ChestArt.COMMON, ChestArt.UNCOMMON),
        new Store("minecraft:copper_ingot", 5, 5, 4, 10, ChestArt.COMMON, ChestArt.UNCOMMON),
        new Store("minecraft:gold_nugget", 9, 4, 6, 18, ChestArt.COMMON, ChestArt.UNCOMMON),
        new Store("minecraft:iron_ingot", 6, 9, 3, 8, ChestArt.COMMON, ChestArt.LEGENDARY),
        new Store("minecraft:gunpowder", 6, 7, 3, 8, ChestArt.COMMON, ChestArt.LEGENDARY),
        new Store("hexhaki:fleet_cannonball", 7, 9, 3, 6, ChestArt.COMMON, ChestArt.MYTHICAL),
        new Store(com.hexhaki.piece.gun.BulletItem.ITEM, 7, 9, 6, 14, ChestArt.COMMON, ChestArt.MYTHICAL),
        new Store("hexhaki:fleet_crate_spear", 2, 2, 1, 1, ChestArt.COMMON, ChestArt.UNCOMMON),
        new Store("hexhaki:fleet_boarding_hook", 3, 2, 1, 1, ChestArt.UNCOMMON, ChestArt.RARE),
        new Store("#materials", 14, 12, 2, 5, ChestArt.UNCOMMON, ChestArt.MYTHICAL),
        new Store("minecraft:redstone", 4, 5, 6, 12, ChestArt.UNCOMMON, ChestArt.RARE),
        new Store("minecraft:lapis_lazuli", 4, 4, 4, 10, ChestArt.UNCOMMON, ChestArt.RARE),
        new Store("minecraft:gold_ingot", 8, 5, 2, 5, ChestArt.UNCOMMON, ChestArt.MYTHICAL),
        new Store("hexhaki:ship_planking", 5, 5, 2, 4, ChestArt.UNCOMMON, ChestArt.LEGENDARY),
        new Store("hexhaki:ship_frame", 4, 4, 1, 2, ChestArt.RARE, ChestArt.MYTHICAL),
        new Store("hexhaki:ship_sail", 4, 4, 1, 2, ChestArt.RARE, ChestArt.MYTHICAL),
        new Store("minecraft:emerald", 6, 4, 2, 4, ChestArt.RARE, ChestArt.MYTHICAL),
        new Store("minecraft:experience_bottle", 4, 5, 3, 6, ChestArt.RARE, ChestArt.MYTHICAL));

    /** Fine things. */
    public static final List<Store> FINE = List.of(
        new Store(CLOTHES, 8, 8, 1, 1, ChestArt.UNCOMMON, ChestArt.MYTHICAL),
        new Store("#tailoring", 8, 8, 1, 2, ChestArt.UNCOMMON, ChestArt.LEGENDARY),
        new Store("hexhaki:gun_flintlock", 7, 3, 1, 1, ChestArt.UNCOMMON, ChestArt.LEGENDARY),
        new Store("hexhaki:gun_longarm", 1, 6, 1, 1, ChestArt.RARE, ChestArt.MYTHICAL),
        new Store("minecraft:golden_apple", 8, 8, 1, 2, ChestArt.RARE, ChestArt.MYTHICAL),
        new Store("minecraft:diamond", 9, 7, 1, 3, ChestArt.LEGENDARY, ChestArt.MYTHICAL),
        new Store("minecraft:netherite_scrap", 7, 7, 1, 2, ChestArt.MYTHICAL, ChestArt.MYTHICAL));

    /**
     * A chest's rank's weights (common to mythical, in a thousand): from a ship of tier 1, 2, 3; from the treasure fleet's own hold; from
     * the Lord of the Coast.
     */
    public static final int[][] SHIP = {
        {620, 290, 80, 10, 0},
        {400, 370, 190, 37, 3},
        {180, 340, 330, 130, 20}};
    public static final int[] FLEET = {0, 0, 680, 270, 50};
    public static final int[] LORD = {0, 0, 640, 300, 60};

    /** How many stacks of provisions, of stores and of fine things a chest of each rank holds: least and most. */
    static final int[][][] DRAWS = {
        {{1, 1}, {1, 1}, {0, 0}},
        {{1, 1}, {1, 2}, {0, 1}},
        {{1, 1}, {2, 2}, {0, 1}},
        {{2, 3}, {3, 4}, {2, 2}},
        {{3, 3}, {4, 4}, {3, 3}}};
    /** How full a stack is in a chest of each rank, against the store's own numbers: the plainer the chest, the leaner. */
    static final double[] FULL = {0.8, 0.8, 0.85, 1.0, 1.0};
    /** How much more of a store a chest holds for each rank it is above the first it lies in. */
    static final double RICHER = 0.2;
    /** The most of a dish, a hide or a bottle in one stack whatever the draw (their own stacks may be smaller). */
    static final int STACK = 64;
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

    /** In a hundred sunk ships of each tier (1 starter, 2 medium, 3 flagship): how many leave one crate at least, two at least, three. */
    private static final int[][] LEAVES = {{45, 5, 0}, {60, 15, 0}, {80, 40, 15}};

    /** How many crates a sunk ship of {@code tier} leaves: often none, the bigger she is the likelier one, or more. */
    public static int crates(int tier, IntUnaryOperator rand) {
        int roll = rand.applyAsInt(100);
        int n = 0;
        for (int least : LEAVES[Math.max(1, Math.min(3, tier)) - 1]) {
            n += roll < least ? 1 : 0;
        }
        return n;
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

    /** A chest's rank (fleet/ChestArt's) from a ship of {@code tier} sunk in {@code sea}: the farther the sea, the finer (world/Seas.tilt). */
    public static int rank(int tier, com.hexhaki.piece.world.Seas.Sea sea, IntUnaryOperator rand) {
        return rank(com.hexhaki.piece.world.Seas.tilt(SHIP[Math.max(1, Math.min(3, tier)) - 1], sea), rand);
    }

    /** A chest's rank by {@code weights} ({@link #FLEET}, {@link #LORD}). */
    public static int rank(int[] weights, IntUnaryOperator rand) {
        int total = 0;
        for (int w : weights) {
            total += w;
        }
        int pick = rand.applyAsInt(total);
        for (int r = 0; r < weights.length; r++) {
            pick -= weights[r];
            if (pick < 0) {
                return r;
            }
        }
        return ChestArt.COMMON;
    }

    /** What a chest of {@code rank} from a ship of {@code side} ("pirate" or "marine") holds: item ids and counts, no item twice. */
    public static List<String[]> roll(int rank, String side, IntUnaryOperator rand) {
        List<String[]> out = new ArrayList<>();
        com.hexhaki.piece.sword.Katana blade = TreasureBlades.draw(TreasureBlades.CARGO, rank, rand);
        if (blade != null) {
            out.add(new String[] {TreasureBlades.item(blade), "1"});
        }
        out.addAll(stores(rank, side, rand));
        return out;
    }

    /** A chest's stores without a blade of its own: what lies beside the one a warlord guarded (server/WarlordServer). */
    public static List<String[]> stores(int rank, String side, IntUnaryOperator rand) {
        int r = Math.max(ChestArt.COMMON, Math.min(ChestArt.MYTHICAL, rank));
        boolean marine = "marine".equals(side);
        List<String[]> out = new ArrayList<>();
        Set<String> taken = new HashSet<>();
        if (TreasureRules.root(TreasureRules.rootCargo(r), rand)) {
            out.add(new String[] {"hexhaki:" + com.hexhaki.piece.treasure.MagicalRootItem.ID, "1"});
        }
        out.addAll(com.hexhaki.piece.jewel.JewelLoot.stacks(r, rand));
        com.hexhaki.piece.gun.GunLoot.into(out, r, rand);
        List<String> finds = com.hexhaki.piece.find.FindRules.found(r, rand);
        for (String find : finds) {
            out.add(new String[] {"hexhaki:" + find, "1"});
        }
        List<List<Store>> kinds = List.of(FINE, FOOD, STORES);
        int[] draws = {2, 0, 1};
        for (int k = 0; k < kinds.size(); k++) {
            int[] range = DRAWS[r][draws[k]];
            int stacks = range[0] + rand.applyAsInt(range[1] - range[0] + 1);
            if (kinds.get(k) == STORES) {
                stacks = Math.max(1, stacks - finds.size()); // (a find lies where one of the ship's plain stores would)
            }
            draw(kinds.get(k), stacks, r, marine, out, taken, rand);
        }
        com.hexhaki.piece.gun.GunLoot.loaded(out, rand);
        return out;
    }

    /**
     * What a legendary beast's chest holds beside its riches (boss/BossRules.CHEST): a blade, a rare one at the least, two of the captain's
     * table's dishes and a piece of a legend's clothes.
     */
    public static List<String[]> beast(boolean blade, IntUnaryOperator rand) {
        List<String[]> out = new ArrayList<>();
        if (blade) {
            out.add(new String[] {TreasureBlades.item(TreasureBlades.beast(rand)), "1"});
        }
        out.addAll(com.hexhaki.piece.jewel.JewelLoot.stacks(ChestArt.MYTHICAL, rand));
        com.hexhaki.piece.gun.GunLoot.into(out, ChestArt.MYTHICAL, rand);
        com.hexhaki.piece.gun.GunLoot.loaded(out, rand);
        few(com.hexhaki.piece.ancient.AncientGun.Lair.BEAST, out, rand);
        Set<String> taken = new HashSet<>();
        draw(List.of(new Store("#captains_table", 1, 1, 2, 3, ChestArt.LEGENDARY, ChestArt.MYTHICAL)), 2, ChestArt.MYTHICAL, false, out, taken,
            rand);
        draw(List.of(new Store(CLOTHES, 1, 1, 1, 1, ChestArt.MYTHICAL, ChestArt.MYTHICAL)), 1, ChestArt.MYTHICAL, false, out, taken, rand);
        return out;
    }

    /** What only the greatest hoards hold, and seldom, into {@code out}: the sea's small finds, an ancient cannon, a Golden Den Den Mushi. */
    public static void few(com.hexhaki.piece.ancient.AncientGun.Lair lair, List<String[]> out, IntUnaryOperator rand) {
        for (String find : com.hexhaki.piece.find.FindRules.found(lair, rand)) {
            if (out.stream().noneMatch(one -> one[0].equals("hexhaki:" + find))) {
                out.add(new String[] {"hexhaki:" + find, "1"});
            }
        }
        ancient(lair, out, rand);
        if (com.hexhaki.piece.buster.BusterRules.found(lair, rand)) {
            out.add(new String[] {"hexhaki:" + com.hexhaki.piece.buster.BusterRules.ITEM, "1"});
        }
    }

    /** An ancient cannon into {@code out}, if one lies in {@code lair}'s chest this time (ancient/AncientGun.found). */
    public static void ancient(com.hexhaki.piece.ancient.AncientGun.Lair lair, List<String[]> out, IntUnaryOperator rand) {
        com.hexhaki.piece.ancient.AncientGun found = com.hexhaki.piece.ancient.AncientGun.found(lair, rand);
        if (found != null) {
            out.add(new String[] {"hexhaki:" + found.item(), "1"});
        }
    }

    /** {@code stacks} of {@code from} for a chest of {@code rank} into {@code out}, none it already holds ({@code taken}). */
    private static void draw(List<Store> from, int stacks, int rank, boolean marine, List<String[]> out, Set<String> taken, IntUnaryOperator rand) {
        int total = 0;
        for (Store s : from) {
            total += s.in(rank) ? marine ? s.marine() : s.pirate() : 0;
        }
        // one already in the chest is drawn again, a few times at most
        for (int tries = 0, got = 0; got < stacks && total > 0 && tries < stacks * 12; tries++) {
            int pick = rand.applyAsInt(total);
            for (Store s : from) {
                if (!s.in(rank)) {
                    continue;
                }
                pick -= marine ? s.marine() : s.pirate();
                if (pick < 0) {
                    String[] one = one(s, rank, rand);
                    if (one != null && taken.add(one[0])) {
                        out.add(one);
                        got++;
                    }
                    break;
                }
            }
        }
    }

    /** A stack of {@code s} for a chest of {@code rank}: the item itself (one of its chapter's), and how many; null if it has none. */
    public static String[] one(Store s, int rank, IntUnaryOperator rand) {
        if (!s.item().startsWith("#")) {
            return new String[] {s.item(), Integer.toString(count(s, rank, STACK, rand))};
        }
        if (s.item().equals(CLOTHES)) {
            List<GrandFleet.Piece> fit = new ArrayList<>();
            for (GrandFleet.Piece piece : GrandFleet.pieces()) {
                if (piece.outfit().tier().ordinal() + ChestArt.UNCOMMON == rank) {
                    fit.add(piece);
                }
            }
            return fit.isEmpty() ? null : new String[] {"hexhaki:" + fit.get(rand.applyAsInt(fit.size())).itemId(), "1"};
        }
        List<Seafood.Food> fit = new ArrayList<>();
        for (Seafood.Food food : Seafood.chapter(s.item().substring(1))) {
            if (!food.poison()) {
                fit.add(food);
            }
        }
        if (fit.isEmpty()) {
            return null;
        }
        Seafood.Food food = fit.get(rand.applyAsInt(fit.size()));
        return new String[] {"hexhaki:" + food.id(), Integer.toString(count(s, rank, food.stack(), rand))};
    }

    /** How many of a store a chest of {@code rank} holds: more the finer the chest ({@link #RICHER}), never past {@code stack}. */
    public static int count(Store s, int rank, int stack, IntUnaryOperator rand) {
        int n = s.least() + rand.applyAsInt(s.most() - s.least() + 1);
        if (s.most() > 1) {
            n = (int) Math.round(n * FULL[Math.max(0, Math.min(FULL.length - 1, rank))] * (1.0 + RICHER * Math.max(0, rank - s.from())));
        }
        return Math.max(1, Math.min(Math.min(STACK, stack), n));
    }
}
