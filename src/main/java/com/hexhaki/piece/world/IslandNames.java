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
package com.hexhaki.piece.world;

import java.util.Random;

/**
 * An island's name (pure): made up from the world's seed and the island's number, the same for everyone, for good. Half are a word of
 * their own ("Calomora", "Port Verin", "Isle of Tessane"), half two plain ones ("Lantern Cay", "Widow's Rest").
 */
public final class IslandNames {
    private static final String[] HEAD = {"Ba", "Bel", "Cal", "Cor", "Dar", "Del", "El", "Fen", "Gal", "Hal", "Ish", "Jor", "Kal", "Lor", "Mar", "Mel",
        "Nor", "Or", "Pel", "Quil", "Ros", "Sal", "Ser", "Tal", "Tes", "Ul", "Val", "Ver", "Wen", "Yas", "Zan", "Tir"};
    private static final String[] HEART = {"a", "e", "i", "o", "u", "an", "ar", "el", "en", "im", "or", "ov"};
    private static final String[] TAIL = {"dale", "dos", "gard", "lune", "mar", "mere", "mora", "na", "ness", "quay", "ra", "rin", "sane", "sola", "ta",
        "tora", "vane", "via", "wick", "zel"};
    private static final String[] FIRST = {"Amber", "Anchor", "Barnacle", "Basalt", "Bellwether", "Candle", "Cinder", "Copper", "Coral", "Crab Claw",
        "Driftwood", "Ember", "Farewell", "Feather", "Fiddler's", "Fog Bell", "Gannet", "Ginger", "Gull", "Half Moon", "Harpoon", "Hermit's", "Ivory",
        "Kettle", "Lantern", "Lazy Tide", "Lemon", "Long Tooth", "Marigold", "Merry Widow", "Midnight", "Old Salt", "Oyster", "Paper Boat", "Pearl",
        "Pepper", "Pelican", "Quiet", "Red Kite", "Rusty Key", "Saffron", "Sailmaker's", "Seven Bells", "Silver Fin", "Sleeping", "Stormglass",
        "Sugar", "Sunken Bell", "Tangle", "Thistle", "Tortoise", "Turtledove", "Velvet", "Whisper", "White Heron", "Widow's", "Windmill"};
    private static final String[] LAST = {"Atoll", "Bay", "Bluff", "Cay", "Cove", "Haven", "Head", "Hook", "Isle", "Key", "Landing", "Point", "Reach",
        "Rest", "Rock", "Shoal", "Sound", "Strand"};

    private IslandNames() {
    }

    public static String name(long seed, long island) {
        long h = (seed ^ 0x51AB1E5EA5L) * 0x9E3779B97F4A7C15L ^ island * 0xC2B2AE3D27D4EB4FL;
        h ^= h >>> 32;
        Random r = new Random(h * 0xD6E8FEB86659FD93L);
        r.nextInt();
        if (r.nextBoolean()) {
            return pick(FIRST, r) + " " + pick(LAST, r);
        }
        String word = pick(HEAD, r) + pick(HEART, r) + pick(TAIL, r);
        return switch (r.nextInt(7)) {
            case 0 -> "Port " + word;
            case 1 -> "Isle of " + word;
            case 2 -> word + " Cay";
            case 3 -> "Saint " + word;
            default -> word;
        };
    }

    private static String pick(String[] of, Random r) {
        return of[r.nextInt(of.length)];
    }
}
