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
package com.hexhaki.piece.lesser;

import com.hexhaki.piece.cooking.Seafood;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.Set;

/**
 * 5.9.3: what the Kuku Kuku no Mi cooks up (server/KukuKit's Food Conversion and Quick Feast): always a random dish, Minecraft's own or
 * one of HexPiece's seafood dishes (cooking/Seafood) at even odds, so both kitchens turn up. Only ready food: nothing poisonous, nothing
 * only caught or cut raw, no golden apple, no devil fruit. Pure: the ids only, the kit makes the items.
 */
public final class KukuMenu {
    private KukuMenu() {
    }

    /** Minecraft's ready foods (no raw meat, nothing that poisons or teleports, no golden apple). */
    public static final List<String> MINECRAFT = List.of("minecraft:bread", "minecraft:baked_potato", "minecraft:cooked_beef",
        "minecraft:cooked_porkchop", "minecraft:cooked_chicken", "minecraft:cooked_mutton", "minecraft:cooked_rabbit", "minecraft:cooked_cod",
        "minecraft:cooked_salmon", "minecraft:apple", "minecraft:carrot", "minecraft:golden_carrot", "minecraft:melon_slice",
        "minecraft:sweet_berries", "minecraft:glow_berries", "minecraft:cookie", "minecraft:pumpkin_pie", "minecraft:mushroom_stew",
        "minecraft:beetroot_soup", "minecraft:rabbit_stew", "minecraft:beetroot", "minecraft:dried_kelp", "minecraft:honey_bottle");
    /** The cookbook's chapters left out: what is only caught or cut, raw. */
    public static final Set<String> RAW = Set.of("whole_fish", "raw_cuts");

    private static List<String> ours;

    /** HexPiece's own dishes (hexhaki:&lt;id&gt;): every seafood food that is ready to eat and does not poison. */
    public static synchronized List<String> ours() {
        if (ours == null) {
            List<String> list = new ArrayList<>();
            for (Seafood.Food f : Seafood.all()) {
                if (!f.poison() && !RAW.contains(f.chapter())) {
                    list.add("hexhaki:" + f.id());
                }
            }
            ours = Collections.unmodifiableList(list);
        }
        return ours;
    }

    /** One dish at random: Minecraft's or ours at even odds, then any of that kitchen's. */
    public static String pick(Random random) {
        return pick(random, random.nextBoolean());
    }

    /** One dish at random from Minecraft's kitchen ({@code minecraft}) or ours. */
    public static String pick(Random random, boolean minecraft) {
        List<String> side = minecraft ? MINECRAFT : ours();
        return side.get(random.nextInt(side.size()));
    }

    /** {@code n} dishes for a feast: the two kitchens by turns (which first at random), so both are always on the table. */
    public static List<String> spread(Random random, int n) {
        List<String> out = new ArrayList<>(n);
        boolean minecraft = random.nextBoolean();
        for (int i = 0; i < n; i++) {
            String dish = pick(random, minecraft);
            for (int tries = 0; tries < 4 && out.contains(dish); tries++) {
                dish = pick(random, minecraft); // a spread, not the same plate twice
            }
            out.add(dish);
            minecraft = !minecraft;
        }
        return out;
    }
}
