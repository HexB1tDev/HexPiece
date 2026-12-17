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
package com.hexhaki.piece.cooking;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * 5.4.7 (the owner: "They're going to be able to be bought from a cook in a village"): a cook's counter, pure. Each cook sells the
 * cookbook and a day's menu of the owner's foods ({@link #menu}: a few from every part of the cookbook, picked by the cook and the day,
 * so two cooks, or one cook on two days, offer different dishes), each at its chapter's price in emeralds (cooking/Seafood: {@code cost}
 * emeralds for {@code lot}). The server (server/GalleyServer) finds the menu again at every word; nothing the counter shows is trusted.
 */
public final class Galley {
    /** The cookbook's id and price (emeralds), always first on the menu. */
    public static final String COOKBOOK = "cookbook";
    public static final int COOKBOOK_COST = 3;
    /** How near the cook one must stand to buy (blocks). */
    public static final double REACH = 8.0;
    /** A day's menu: how many from each chapter (Seafood.CHAPTERS' order: no raw cuts or materials, the dishes and the pantry). */
    static final int[] PER_CHAPTER = {0, 2, 1, 2, 3, 3, 1, 0, 0};
    /** The emerald's id. */
    public static final String EMERALD = "minecraft:emerald";
    /** A word at the counter (network/C2SGalley): buy, the counter closed; how many lots one buys at a word, at most. */
    public static final int BUY = 0;
    public static final int LEAVE = 1;
    public static final int MOST_TIMES = 8;

    private Galley() {
    }

    /** The menu of the cook {@code seed} on day {@code day}: the cookbook, then the day's dishes, each at most once. */
    public static List<String> menu(int seed, long day) {
        List<String> out = new ArrayList<>();
        out.add(COOKBOOK);
        Random random = new Random(seed * 0x9E3779B97F4A7C15L ^ (day + 1) * 0xC2B2AE3D27D4EB4FL);
        for (int c = 0; c < Seafood.CHAPTERS.length; c++) {
            List<Seafood.Food> pool = new ArrayList<>(Seafood.chapter(Seafood.CHAPTERS[c]));
            for (int i = 0; i < PER_CHAPTER[c] && !pool.isEmpty(); i++) {
                out.add(pool.remove(random.nextInt(pool.size())).id());
            }
        }
        return out;
    }

    /** {cost in emeralds, how many one gets} for {@code id}, or null if no cook sells it. */
    public static int[] price(String id) {
        if (COOKBOOK.equals(id)) {
            return new int[] {COOKBOOK_COST, 1};
        }
        Ware ware = ware(id);
        if (ware != null) {
            return new int[] {ware.cost(), ware.lot()};
        }
        Seafood.Food food = Seafood.of(id);
        return food == null ? null : new int[] {food.cost(), food.lot()};
    }

    /** How many lots of {@code id} one buys at a word, asked {@code times}: 1 to {@link #MOST_TIMES}, the cookbook one at a time. */
    public static int times(String id, int times) {
        Ware ware = ware(id);
        boolean one = COOKBOOK.equals(id) || ware != null && ware.lot() == 1;
        return one ? 1 : Math.max(1, Math.min(MOST_TIMES, times));
    }

    /** How many of its {@code lot} one may buy with {@code emeralds} (times: 0 if one cannot pay once). */
    public static int affords(int emeralds, int cost) {
        return cost <= 0 ? 0 : emeralds / cost;
    }

    /**
     * Phase 6 (the owner's merchant fleet: "rare goods, ingredients and ship customization items"): a merchant of the fleet's wares,
     * "ware:&lt;item id&gt;" ({@link #WARES}: ship fittings and stores; two pieces of the dockyard's furniture), the sea's catches and a few
     * of the cookbook's grandest dishes (plain dish ids, at their own prices), and one devil fruit map ({@link #MAP}).
     */
    public static final String WARE = "ware:";
    public static final String MAP = "ware:map";
    /** The map's own price and the item it shows as. */
    public static final int MAP_COST = 64;
    public static final String MAP_ITEM = "hexhaki:treasure_map_legendary";
    /** A piece of furniture's price. */
    public static final int FURNITURE_COST = 6;

    /** A ware: its item, name, what it is for, price in emeralds for {@code lot}. */
    public record Ware(String item, String name, String about, int cost, int lot) {
    }

    public static final List<Ware> WARES = List.of(
        new Ware("hexhaki:deck_cannon_kit", "Deck Cannon Kit", "For a deck gun slot", 9, 1),
        new Ware("hexhaki:triple_turret_kit", "Triple Turret Kit", "For her great gun slot", 24, 1),
        new Ware("hexhaki:fleet_cannonball", "Cannonballs", "Shot for her guns", 2, 16),
        new Ware("minecraft:gunpowder", "Gunpowder", "For fittings and guns", 2, 8),
        new Ware("minecraft:iron_ingot", "Iron", "For fittings and hulls", 3, 8),
        new Ware("minecraft:white_wool", "Sailcloth", "Wool for a new rig", 2, 8));

    /** The wares of the merchant fleet of event {@code serial}: the same for every merchant of that fleet. */
    public static List<String> wares(long serial) {
        List<String> out = new ArrayList<>();
        for (Ware w : WARES) {
            out.add(WARE + w.item());
        }
        Random random = new Random(serial * 0x9E3779B97F4A7C15L + 0x5DEECE66DL);
        List<String> furniture = new ArrayList<>(com.hexhaki.piece.fleet.Dockyard.ids());
        for (int k = 0; k < 2 && !furniture.isEmpty(); k++) {
            out.add(WARE + "hexhaki:" + furniture.remove(random.nextInt(furniture.size())));
        }
        // the sea's harvest, then a few of the captain's table and the galley
        List<List<Seafood.Food>> pools = List.of(Seafood.seaHarvest(), Seafood.chapter("captains_table"), Seafood.chapter("galley"));
        int[] counts = {3, 2, 1};
        for (int c = 0; c < pools.size(); c++) {
            List<Seafood.Food> pool = new ArrayList<>(pools.get(c));
            for (int k = 0; k < counts[c] && !pool.isEmpty(); k++) {
                out.add(pool.remove(random.nextInt(pool.size())).id());
            }
        }
        out.add(MAP);
        return out;
    }

    /** A ware's record (furniture's made up from the dockyard's), or null if {@code id} is no ware. */
    public static Ware ware(String id) {
        if (MAP.equals(id)) {
            return new Ware(MAP_ITEM, "Devil Fruit Map", "To a fruit no one has found", MAP_COST, 1);
        }
        if (id == null || !id.startsWith(WARE)) {
            return null;
        }
        String item = id.substring(WARE.length());
        for (Ware w : WARES) {
            if (w.item().equals(item)) {
                return w;
            }
        }
        if (item.startsWith("hexhaki:") && com.hexhaki.piece.fleet.Dockyard.piece(item.substring(8)) != null) {
            return new Ware(item, com.hexhaki.piece.fleet.Dockyard.name(item.substring(8)), "For her decks and cabins",
                FURNITURE_COST, 1);
        }
        return null;
    }

    /** The day of a world time (ticks). */
    public static long day(long gameTime) {
        return Math.floorDiv(gameTime, 24000L);
    }

    /** The word at the counter after a sale ("2 Salmon Nigiri: 1 emerald"; a creative player's "on the house"). */
    public static String receipt(String id, int lot, int cost) {
        Ware ware = ware(id);
        String name = COOKBOOK.equals(id) ? "Sea Living" : ware != null ? ware.name() : Seafood.title(id);
        return (lot > 1 ? lot + " " : "") + name + ": " + (cost <= 0 ? "on the house" : cost + (cost == 1 ? " emerald" : " emeralds"));
    }
}
