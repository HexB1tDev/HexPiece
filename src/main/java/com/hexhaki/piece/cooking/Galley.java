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
    /** A day's menu: how many from each chapter (Seafood.CHAPTERS' order). */
    static final int[] PER_CHAPTER = {2, 1, 3, 2, 2, 2, 2, 2, 1, 2, 1};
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
        Seafood.Food food = Seafood.of(id);
        return food == null ? null : new int[] {food.cost(), food.lot()};
    }

    /** How many lots of {@code id} one buys at a word, asked {@code times}: 1 to {@link #MOST_TIMES}, the cookbook one at a time. */
    public static int times(String id, int times) {
        return COOKBOOK.equals(id) ? 1 : Math.max(1, Math.min(MOST_TIMES, times));
    }

    /** How many of its {@code lot} one may buy with {@code emeralds} (times: 0 if one cannot pay once). */
    public static int affords(int emeralds, int cost) {
        return cost <= 0 ? 0 : emeralds / cost;
    }

    /** The day of a world time (ticks). */
    public static long day(long gameTime) {
        return Math.floorDiv(gameTime, 24000L);
    }

    /** The word at the counter after a sale ("2 Salmon Nigiri: 1 emerald"; a creative player's "on the house"). */
    public static String receipt(String id, int lot, int cost) {
        String name = COOKBOOK.equals(id) ? "Cookbook" : Seafood.title(id);
        return (lot > 1 ? lot + " " : "") + name + ": " + (cost <= 0 ? "on the house" : cost + (cost == 1 ? " emerald" : " emeralds"));
    }
}
