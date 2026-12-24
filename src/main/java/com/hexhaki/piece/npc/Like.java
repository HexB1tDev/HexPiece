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
package com.hexhaki.piece.npc;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Random;

/**
 * What each of the sea's people likes (pure): their favourite food, flower, colour, weather, hour and animal, what they dream of and what
 * frightens them, their own from birth (their seed). A partner tells them one at a time; given their favourite they are twice as glad, and
 * "How well do I know you?" asks about them ({@link #question}, {@link #options}).
 */
public enum Like {
    FOOD("What's my favourite food?", new String[][] {{"minecraft:bread", "fresh bread"}, {"minecraft:pumpkin_pie", "pumpkin pie"}, {"minecraft:cookie", "cookies"},
        {"minecraft:sweet_berries", "sweet berries"}, {"minecraft:honey_bottle", "honey"}, {"minecraft:cooked_salmon", "grilled salmon"}, {"minecraft:apple", "apples"},
        {"minecraft:baked_potato", "baked potatoes"}, {"minecraft:mushroom_stew", "mushroom stew"}, {"minecraft:melon_slice", "melon"},
        {"minecraft:cooked_cod", "fried cod"}, {"minecraft:cooked_beef", "steak"}, {"minecraft:glow_berries", "glow berries"},
        {"minecraft:beetroot_soup", "beetroot soup"}, {"minecraft:cooked_chicken", "roast chicken"}}),
    FLOWER("Which flower do I love most?", new String[][] {{"minecraft:poppy", "poppies"}, {"minecraft:dandelion", "dandelions"}, {"minecraft:cornflower", "cornflowers"},
        {"minecraft:allium", "alliums"}, {"minecraft:azure_bluet", "azure bluets"}, {"minecraft:red_tulip", "red tulips"}, {"minecraft:pink_tulip", "pink tulips"},
        {"minecraft:white_tulip", "white tulips"}, {"minecraft:oxeye_daisy", "daisies"}, {"minecraft:lily_of_the_valley", "lilies of the valley"},
        {"minecraft:sunflower", "sunflowers"}, {"minecraft:lilac", "lilacs"}, {"minecraft:rose_bush", "roses"}, {"minecraft:peony", "peonies"},
        {"minecraft:blue_orchid", "blue orchids"}}),
    COLOUR("What's my favourite colour?", words("red", "sea blue", "gold", "pink", "forest green", "black", "purple", "white", "orange", "silver")),
    WEATHER("What weather do I like best?", words("soft rain", "a proper storm", "clear skies", "morning fog", "falling snow", "a warm wind")),
    HOUR("When am I happiest?", words("at dawn", "at noon", "at sunset", "at midnight", "just before I fall asleep")),
    ANIMAL("Which animal would I take home?", words("a cat", "a dog", "a parrot", "a fox", "a turtle", "a dolphin", "a rabbit", "a very small goat")),
    DREAM("What do I dream of doing?", words("seeing every island there is", "opening a little inn", "learning to sing", "writing a book about us", "planting an orchard",
        "sailing round the whole world", "dancing in a palace once", "finding a treasure of my own")),
    FEAR("What am I secretly scared of?", words("thunder", "deep water", "spiders", "the dark", "heights", "ghosts", "being forgotten", "geese"));

    /** How many questions "How well do I know you?" asks, and how many answers there are to each. */
    public static final int ASKED = 5;
    public static final int ANSWERS = 3;

    public final String question;
    /** Each with the item it is ("": none) and its words. */
    private final String[][] things;

    Like(String question, String[][] things) {
        this.question = question;
        this.things = things;
    }

    private static String[][] words(String... of) {
        String[][] out = new String[of.length][];
        for (int i = 0; i < of.length; i++) {
            out[i] = new String[] {"", of[i]};
        }
        return out;
    }

    private int index(int seed) {
        return Math.floorMod((seed ^ 0x5F3759DF * (this.ordinal() + 3)) * 0x2545F491 >>> 7, this.things.length);
    }

    /** What the one of {@code seed} likes, in words. */
    public String of(int seed) {
        return this.things[this.index(seed)][1];
    }

    /** ... and as an item's name ("": it is not a thing to give). */
    public String item(int seed) {
        return this.things[this.index(seed)][0];
    }

    /** Its word in talk/wants.txt. */
    public String word() {
        return "like_" + this.name().toLowerCase(Locale.ROOT);
    }

    /** {@link #ANSWERS} answers, one of them theirs, in an order of their own. */
    public List<String> options(int seed, long roll) {
        List<String> others = new ArrayList<>();
        for (String[] thing : this.things) {
            if (!thing[1].equals(this.of(seed))) {
                others.add(thing[1]);
            }
        }
        Random random = new Random(roll);
        Collections.shuffle(others, random);
        List<String> out = new ArrayList<>(others.subList(0, ANSWERS - 1));
        out.add(this.of(seed));
        Collections.shuffle(out, random);
        return out;
    }

    /** Which of them a quiz asks about: {@link #ASKED} different ones. */
    public static List<Like> asked(long roll) {
        List<Like> all = new ArrayList<>(List.of(values()));
        Collections.shuffle(all, new Random(roll));
        return new ArrayList<>(all.subList(0, ASKED));
    }

    /** The one whose favourite {@code item} is, or null. */
    public static Like favourite(int seed, String item) {
        for (Like like : values()) {
            if (!item.isEmpty() && like.item(seed).equals(item)) {
                return like;
            }
        }
        return null;
    }
}
