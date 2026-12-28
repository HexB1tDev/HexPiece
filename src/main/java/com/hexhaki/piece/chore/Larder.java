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
package com.hexhaki.piece.chore;

import com.hexhaki.piece.cooking.Seafood;
import java.util.Map;

/**
 * What one cooks and brings a hungry player (pure): the cookbook's ready dishes and the plain good food of the world. Never a Devil Fruit, a golden apple or
 * anything that makes ill: whatever is not on the list stays where it is.
 */
public final class Larder {
    /** So hungry (of twenty) that something is brought, how long before the next (ticks), and how long after a fight. */
    public static final int HUNGRY = 14;
    public static final int AGAIN = 3600;
    public static final int CALM = 200;
    /** How many at the most at a time, brought and cooked. */
    public static final int BRINGS = 4;
    public static final int COOKS = 8;
    /** What one piece of coal, or of charcoal, cooks. */
    public static final int COAL = 8;

    /** The plain food: what each is worth (of twenty). */
    private static final Map<String, Integer> PLAIN = Map.ofEntries(Map.entry("minecraft:cooked_beef", 8), Map.entry("minecraft:cooked_porkchop", 8), Map.entry("minecraft:cooked_mutton", 6),
        Map.entry("minecraft:cooked_chicken", 6), Map.entry("minecraft:cooked_salmon", 6), Map.entry("minecraft:cooked_cod", 5), Map.entry("minecraft:cooked_rabbit", 5),
        Map.entry("minecraft:bread", 5), Map.entry("minecraft:baked_potato", 5), Map.entry("minecraft:pumpkin_pie", 8), Map.entry("minecraft:mushroom_stew", 6), Map.entry("minecraft:rabbit_stew", 10),
        Map.entry("minecraft:beetroot_soup", 6), Map.entry("minecraft:cookie", 2), Map.entry("minecraft:apple", 4), Map.entry("minecraft:carrot", 3), Map.entry("minecraft:melon_slice", 2),
        Map.entry("minecraft:sweet_berries", 2), Map.entry("minecraft:dried_kelp", 1));

    private Larder() {
    }

    /** What {@code id} is worth to a hungry player (of twenty); 0: it is not brought, and not cooked. */
    public static int worth(String id) {
        Integer plain = PLAIN.get(id);
        if (plain != null) {
            return plain;
        }
        Seafood.Food food = id.startsWith("hexhaki:") ? Seafood.of(id) : null;
        return food != null && food.dish() ? food.hunger() : 0;
    }

    /** How many of a food worth {@code worth} fill one who has {@code food} of twenty. */
    public static int brings(int food, int worth) {
        return worth <= 0 ? 0 : Math.max(1, Math.min(BRINGS, (20 - food + worth - 1) / worth));
    }
}
