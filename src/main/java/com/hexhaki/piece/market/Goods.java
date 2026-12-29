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
package com.hexhaki.piece.market;

import com.hexhaki.piece.cooking.Seafood;
import com.hexhaki.piece.hexes.HexRules;
import com.hexhaki.piece.jewel.Jewel;
import com.hexhaki.piece.npc.SeaTalk;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * What the islands' tradespeople deal in (pure): each good with how many change hands at a time (a lot), what a lot is worth on an
 * ordinary day in an ordinary town, and how many lots a town usually holds. Fishers deal in the sea's, farmers in the farm's, dockhands
 * in the yard's, doctors in cures, innkeepers buy dishes, and a merchant deals in everything but the last two.
 *
 * <p>Goods that can be made of other goods (a golden apple) are worth less than the cheapest way to make them, so buying the one to sell
 * the other never pays. Dishes a town only buys, for less than any cook sells them: cooking pays as work does, a few lots a day
 * (MarketTests holds all of it). Jewelry (jewel/Jewel, jewel/Trove) is bought by a town's jeweler at the best price and by merchants for less, whoever brings it: it is paid for
 * by a note on the bank, and the more of one piece a town has had, the less it gives for the next.
 */
public final class Goods {
    /** A kind of goods: the word on its tab. */
    public enum Kind {
        FARM("Farm"), SEA("Sea"), YARD("Yard"), FINE("Metals"), CURES("Cures"), MEALS("Dishes"), JEWELS("Jewels");

        public final String title;

        Kind(String title) {
            this.title = title;
        }
    }

    /** One good: its item, its name, its kind, how many to a lot, a lot's worth in Hexes, the lots a town usually holds. */
    public record Good(String id, String name, Kind kind, int lot, int base, int stock) {
        /** Whether the town sells it too (dishes and jewelry it only buys). */
        public boolean sold() {
            return this.kind != Kind.MEALS && this.kind != Kind.JEWELS;
        }

        /** Whether it is paid by a note on the bank, not out of the town's coin. */
        public boolean noted() {
            return this.kind == Kind.JEWELS;
        }
    }

    /** Of the sea's harvest (cooking/Seafood), how many an island's fishers deal in; of the dishes, how many an inn wants each day. */
    public static final int CATCHES = 8;
    public static final int DISHES = 8;
    /** Against a cook's or a merchant ship's price for the same: what a town reckons a catch and a dish at. */
    static final double CATCH_WORTH = 0.5;
    static final double DISH_WORTH = 0.55;
    /** What a merchant pays for a jewel, against a jeweler. */
    static final double MERCHANT = 0.85;

    private static final Map<String, Good> ALL = new LinkedHashMap<>();
    private static final List<Good> HARVEST = new ArrayList<>();
    private static final List<Good> MENU = new ArrayList<>();

    static {
        add("wheat", "Wheat", Kind.FARM, 16, 20, 8);
        add("carrot", "Carrots", Kind.FARM, 16, 22, 8);
        add("potato", "Potatoes", Kind.FARM, 16, 20, 8);
        add("beetroot", "Beetroot", Kind.FARM, 12, 22, 7);
        add("sugar_cane", "Sugar Cane", Kind.FARM, 16, 18, 8);
        add("pumpkin", "Pumpkins", Kind.FARM, 6, 24, 6);
        add("melon_slice", "Melon", Kind.FARM, 24, 22, 6);
        add("apple", "Apples", Kind.FARM, 8, 26, 6);
        add("sweet_berries", "Sweet Berries", Kind.FARM, 16, 24, 6);
        add("cocoa_beans", "Cocoa Beans", Kind.FARM, 12, 28, 5);
        add("egg", "Eggs", Kind.FARM, 8, 18, 6);
        add("leather", "Leather", Kind.FARM, 6, 30, 5);
        add("white_wool", "Wool", Kind.FARM, 8, 32, 6);
        add("cod", "Cod", Kind.SEA, 8, 26, 8);
        add("salmon", "Salmon", Kind.SEA, 8, 32, 7);
        add("tropical_fish", "Tropical Fish", Kind.SEA, 4, 30, 4);
        add("pufferfish", "Pufferfish", Kind.SEA, 4, 28, 4);
        add("nautilus_shell", "Nautilus Shell", Kind.SEA, 1, 45, 3);
        add("oak_log", "Oak Logs", Kind.YARD, 16, 32, 10);
        add("coal", "Coal", Kind.YARD, 16, 36, 8);
        add("iron_ingot", "Iron", Kind.YARD, 4, 25, 10);
        add("copper_ingot", "Copper", Kind.YARD, 8, 22, 8);
        add("string", "String", Kind.YARD, 12, 24, 6);
        add("gunpowder", "Gunpowder", Kind.YARD, 6, 30, 5);
        ALL.put(com.hexhaki.piece.gun.BulletItem.ITEM, new Good(com.hexhaki.piece.gun.BulletItem.ITEM, "Bullets", Kind.YARD, 16, 16, 8));
        add("clay_ball", "Clay", Kind.YARD, 16, 20, 6);
        add("gold_ingot", "Gold", Kind.FINE, 3, 30, 6);
        add("emerald", "Emerald", Kind.FINE, 1, HexRules.GEM, 12);
        add("lapis_lazuli", "Lapis Lazuli", Kind.FINE, 8, 26, 5);
        add("redstone", "Redstone", Kind.FINE, 16, 26, 5);
        add("amethyst_shard", "Amethyst", Kind.FINE, 4, 24, 4);
        add("diamond", "Diamond", Kind.FINE, 1, 110, 3);
        add("golden_apple", "Golden Apple", Kind.CURES, 1, 56, 3);
        add("golden_carrot", "Golden Carrots", Kind.CURES, 4, 26, 4);
        add("honey_bottle", "Honey", Kind.CURES, 4, 28, 5);
        add("glow_berries", "Glow Berries", Kind.CURES, 8, 26, 5);
        add("spider_eye", "Spider Eyes", Kind.CURES, 6, 24, 4);
        for (Seafood.Food f : Seafood.seaHarvest()) {
            HARVEST.add(table(f, Kind.SEA, CATCH_WORTH, 5));
        }
        for (Seafood.Food f : Seafood.all()) {
            if (f.dish()) {
                MENU.add(table(f, Kind.MEALS, DISH_WORTH, 4));
            }
        }
        for (Jewel j : Jewel.values()) {
            // the finer a piece, the fewer of it a town has a buyer for
            Good g = new Good("hexhaki:" + j.item, j.label, Kind.JEWELS, 1, j.worth, j.rank.ordinal() < 2 ? 3 : 2);
            ALL.put(g.id(), g);
        }
        for (com.hexhaki.piece.jewel.Trove t : com.hexhaki.piece.jewel.Trove.values()) {
            Good g = new Good("hexhaki:" + t.item, t.label, Kind.JEWELS, 1, com.hexhaki.piece.jewel.Trove.WORTH, 1);
            ALL.put(g.id(), g);
        }
        for (List<Good> more : List.of(HARVEST, MENU)) {
            for (Good g : more) {
                ALL.putIfAbsent(g.id(), g);
            }
        }
    }

    private Goods() {
    }

    private static void add(String item, String name, Kind kind, int lot, int base, int stock) {
        Good g = new Good("minecraft:" + item, name, kind, lot, base, stock);
        ALL.put(g.id(), g);
    }

    private static Good table(Seafood.Food f, Kind kind, double worth, int stock) {
        return new Good("hexhaki:" + f.id(), f.name(), kind, f.lot(), Math.max(4, (int) Math.round(f.cost() * HexRules.GEM * worth)), stock);
    }

    /** Every good there is. */
    public static List<Good> all() {
        return new ArrayList<>(ALL.values());
    }

    /** The good of item {@code id}, or null. */
    public static Good of(String id) {
        return ALL.get(id);
    }

    /** The kinds a tradesperson deals in (none: they do not trade). */
    public static List<Kind> kinds(SeaTalk.Trade trade) {
        if (trade == null) {
            return List.of();
        }
        return switch (trade) {
            case MERCHANT, TRAVELER -> List.of(Kind.FARM, Kind.SEA, Kind.YARD, Kind.FINE, Kind.JEWELS);
            case FARMER -> List.of(Kind.FARM);
            case FISHER -> List.of(Kind.SEA);
            case DOCKHAND -> List.of(Kind.YARD);
            case DOCTOR -> List.of(Kind.CURES);
            case INNKEEPER -> List.of(Kind.MEALS);
            case JEWELER -> List.of(Kind.JEWELS);
            default -> List.of();
        };
    }

    /** What {@code trade} pays of what {@code g} fetches: a jeweler all of a jewel's price, a merchant, who sells it on to one, less. */
    public static double share(SeaTalk.Trade trade, Good g) {
        return g.kind() == Kind.JEWELS && trade != SeaTalk.Trade.JEWELER ? MERCHANT : 1.0;
    }

    /**
     * What the tradespeople of {@code trade} deal in on {@code island} in the world of {@code seed} on {@code day}: the same goods for
     * everyone, the catches the island's own, the dishes the day's.
     */
    public static List<Good> dealt(SeaTalk.Trade trade, long seed, long island, long day) {
        List<Kind> kinds = kinds(trade);
        List<Good> out = new ArrayList<>();
        for (Good g : ALL.values()) {
            if (kinds.contains(g.kind()) && (g.id().startsWith("minecraft:") || g.id().equals(com.hexhaki.piece.gun.BulletItem.ITEM))) {
                out.add(g);
            }
        }
        if (kinds.contains(Kind.SEA)) {
            out.addAll(some(HARVEST, CATCHES, Market.mix(seed, island, "catch")));
        }
        if (kinds.contains(Kind.MEALS)) {
            out.addAll(some(MENU, DISHES, Market.mix(seed + day * 0x9E3779B97F4A7C15L, island, "menu")));
        }
        return out;
    }

    private static List<Good> some(List<Good> from, int n, long seed) {
        List<Good> pool = new ArrayList<>(from);
        List<Good> out = new ArrayList<>();
        Random r = new Random(seed);
        while (out.size() < n && !pool.isEmpty()) {
            out.add(pool.remove(r.nextInt(pool.size())));
        }
        return out;
    }
}
