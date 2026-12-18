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
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * The Sea Living book's planner (pure): what it takes to make a dish, a piece of clothing or a whole outfit from what the player
 * holds. Each thing wanted is taken first from the inventory (counted once for the whole plan), then from what earlier steps left over,
 * and only then made: by its recipe (the book's first: the crafting table's before the heat's), in whole batches (a recipe that makes
 * three, asked for thirteen, is made five times and two are kept for later). Anything an animal drops is never made in the plan: it is a
 * target to hunt (its odds shown by the book; a rare part's crafting route stays the player's choice), and so is anything with no recipe
 * at all (Minecraft's own crops and materials). Recipes are taken as this world loaded them (a datapack's change in the pack's place, a
 * removed one never used). Deterministic: the same wishes and the same inventory give the same plan; a loop of
 * recipes is cut where it would begin again.
 */
public final class SeaPlan {
    /** One step: a recipe made {@code batches} times, making {@code makes} in all. */
    public record Step(SeaBook.Recipe recipe, int batches, int makes) {
    }

    /** The plan: its steps in the order they are made (what goes in before what it goes into), what is still to be found, the leftovers. */
    public record Plan(List<Step> steps, Map<String, Integer> gather, Map<String, Integer> spare, Map<String, Integer> held) {
        /** Whether everything is in hand already: nothing to find. */
        public boolean ready() {
            return this.gather.isEmpty();
        }
    }

    private SeaPlan() {
    }

    /** The plan for {@code wanted} (item: how many), given {@code inventory} (item: how many held; may be empty). */
    public static Plan plan(Map<String, Integer> wanted, Map<String, Integer> inventory) {
        Map<String, Integer> stock = new LinkedHashMap<>();
        inventory.forEach((k, v) -> stock.merge(SeaBook.key(k), v, Integer::sum));
        Map<String, Integer> held = new LinkedHashMap<>();
        Map<String, Integer> spare = new LinkedHashMap<>();
        Map<String, Integer> gather = new LinkedHashMap<>();
        Map<SeaBook.Recipe, int[]> made = new LinkedHashMap<>();
        List<SeaBook.Recipe> order = new ArrayList<>();
        for (Map.Entry<String, Integer> w : wanted.entrySet()) {
            need(SeaBook.key(w.getKey()), w.getValue(), stock, held, spare, gather, made, order, new HashSet<>(), true);
        }
        List<Step> steps = new ArrayList<>();
        for (SeaBook.Recipe r : order) {
            int[] m = made.get(r);
            steps.add(new Step(r, m[0], m[0] * r.count()));
        }
        spare.values().removeIf(v -> v <= 0);
        return new Plan(steps, gather, spare, held);
    }

    /** The recipe the plan makes {@code item} by, or null when it is gathered (dropped by an animal, or with no recipe). */
    public static SeaBook.Recipe route(String item) {
        if (!SeaBook.dropping(item).isEmpty()) {
            return null;
        }
        List<SeaBook.Recipe> ways = SeaBook.making(item);
        SeaBook.Recipe best = null;
        for (SeaBook.Recipe r : ways) {
            if (!SeaBook.available(r)) {
                continue; // removed in this world, or changed into what the book cannot read
            }
            if (best == null || rank(r) < rank(best)) {
                best = r;
            }
        }
        return best;
    }

    static int rank(SeaBook.Recipe r) {
        return switch (r.station()) {
            case SeaBook.SHAPED, SeaBook.SHAPELESS -> 0;
            case SeaBook.FURNACE -> 1;
            case SeaBook.SMOKER -> 2;
            default -> 3;
        };
    }

    static void need(String item, int count, Map<String, Integer> stock, Map<String, Integer> held, Map<String, Integer> spare,
                     Map<String, Integer> gather, Map<SeaBook.Recipe, int[]> made, List<SeaBook.Recipe> order, Set<String> path,
                     boolean top) {
        if (count <= 0) {
            return;
        }
        // from the inventory first (each held item counted once for the whole plan), then from an earlier step's leftovers
        int have = stock.getOrDefault(item, 0);
        int take = Math.min(have, count);
        if (take > 0) {
            stock.put(item, have - take);
            held.merge(item, take, Integer::sum);
            count -= take;
        }
        int left = spare.getOrDefault(item, 0);
        int use = Math.min(left, count);
        if (use > 0) {
            spare.put(item, left - use);
            count -= use;
        }
        if (count <= 0) {
            return;
        }
        SeaBook.Recipe r = route(item);
        if (r == null || path.contains(item)) {
            gather.merge(item, count, Integer::sum);
            return;
        }
        int batches = (count + r.count() - 1) / r.count();
        path.add(item);
        for (Map.Entry<String, Integer> in : r.counts().entrySet()) {
            need(in.getKey(), in.getValue() * batches, stock, held, spare, gather, made, order, path, false);
        }
        path.remove(item);
        int[] m = made.computeIfAbsent(r, k -> new int[1]);
        m[0] += batches;
        if (!order.contains(r)) {
            order.add(r);
        }
        int extra = batches * r.count() - count;
        if (extra > 0) {
            spare.merge(item, extra, Integer::sum);
        }
    }

    /** The plan for one of {@code item}. */
    public static Plan one(String item, Map<String, Integer> inventory) {
        return plan(Map.of(SeaBook.key(item), 1), inventory);
    }

    /** The plan for a whole outfit: its top, legwear and footwear together. */
    public static Plan outfit(SeaBook.Outfit outfit, Map<String, Integer> inventory) {
        return outfit(outfit, 1, inventory);
    }

    /** The plan for {@code sets} whole outfits. */
    public static Plan outfit(SeaBook.Outfit outfit, int sets, Map<String, Integer> inventory) {
        Map<String, Integer> wanted = new LinkedHashMap<>();
        wanted.put(outfit.chest(), sets);
        wanted.put(outfit.legs(), sets);
        wanted.put(outfit.feet(), sets);
        return plan(wanted, inventory);
    }

    /** The plan for a page of the book ("item:..." or "outfit:..."), {@code count} of it; null for any other page. */
    public static Plan page(String key, int count, Map<String, Integer> inventory) {
        if (key == null) {
            return null;
        }
        if (key.startsWith("outfit:")) {
            SeaBook.Outfit o = SeaBook.outfit(key.substring(7));
            return o == null ? null : outfit(o, Math.max(1, count), inventory);
        }
        return key.startsWith("item:") ? plan(Map.of(SeaBook.key(key.substring(5)), Math.max(1, count)), inventory) : null;
    }

    /**
     * The plan as a shopping list: every raw thing it takes (what is gathered or taken from the inventory, nothing an earlier step makes),
     * each {item, held, needed}, those still short first, in the plan's order.
     */
    public static List<Object[]> shopping(Plan p) {
        List<Object[]> short_ = new ArrayList<>();
        List<Object[]> done = new ArrayList<>();
        java.util.Set<String> made = new java.util.HashSet<>();
        for (Step st : p.steps()) {
            made.add(st.recipe().output());
        }
        java.util.Set<String> items = new java.util.LinkedHashSet<>(p.gather().keySet());
        items.addAll(p.held().keySet());
        for (String item : items) {
            int held = p.held().getOrDefault(item, 0);
            int lack = p.gather().getOrDefault(item, 0);
            if (lack == 0 && made.contains(item)) {
                continue; // an in-between step already in hand: not something to shop for
            }
            (lack > 0 ? short_ : done).add(new Object[] {item, held, held + lack});
        }
        short_.addAll(done);
        return short_;
    }
}
