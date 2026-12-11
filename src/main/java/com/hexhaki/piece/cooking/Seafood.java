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

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 5.4.7: Cooking in the World Living (the owner: "Your first task is going to be to simply add these foods all to the world. They are
 * different fish that can be gathered from normal Minecraft fishing, and yeah, all the other foods are going to be needing a recipe and a
 * cookbook ... They're going to be able to be bought from a cook in a village"): the owner's 500 seafood foods
 * (input/food/Hex_Seafood_500_Named_Textures.zip) as the game knows them, read from the table tools/cooking_data.py writes
 * (/assets/hexhaki/cooking/seafood.tsv and groups.tsv): each food's chapter of the cookbook, how it is had (caught, cut or put together on
 * the crafting table, cooked in a furnace, smoker or campfire), from what, what it fills, what a cook asks for it. Pure: the items
 * (cooking/SeafoodItem), the cookbook (ui/CookbookView) and the cook's counter (cooking/Galley) all read it.
 */
public final class Seafood {
    /** The cookbook's chapters, in its order. */
    public static final String[] CHAPTERS = {"whole_fish", "raw_cuts", "sushi", "sashimi_salads", "fried_snacks", "grilled_baked",
        "rice_bowls", "soups_stews", "sandwiches_wraps", "international_meals", "preserved_and_other"};
    /** Each chapter's title (the language file has them too: hexhaki.cooking.chapter.&lt;chapter&gt;). */
    public static final String[] CHAPTER_TITLES = {"The Catch", "Cuts", "Sushi", "Sashimi & Salads", "Fried", "Grilled & Baked",
        "Rice Bowls", "Soups & Stews", "Sandwiches & Wraps", "From Every Sea", "Preserved"};
    /** How a food is had. */
    public static final String CATCH = "catch";
    public static final String CRAFT = "craft";
    public static final String COOK = "cook";
    public static final String SMOKE = "smoke";
    static final String TABLE = "/assets/hexhaki/cooking/seafood.tsv";
    static final String GROUPS = "/assets/hexhaki/cooking/groups.tsv";

    /**
     * One food: its item id (hexhaki:&lt;id&gt;), chapter, way ({@link #CATCH}, {@link #CRAFT}, {@link #COOK}, {@link #SMOKE}), how many a
     * recipe makes, its ingredients (an item id, "minecraft:..." for Minecraft's own and a bare id for ours, or "#group": any of the
     * group's; "#minecraft:leaves", Minecraft's tag), the hunger and saturation it gives, a cook's price ({@code cost} emeralds for
     * {@code lot}), how often it bites on a hook (0: never), and its flags (poison, snack, bowl).
     */
    public record Food(String id, String chapter, String method, int count, List<String> ingredients, int hunger, float saturation,
                       int cost, int lot, int bite, List<String> flags) {
        public boolean poison() {
            return this.flags.contains("poison");
        }

        /** Eaten quickly (a piece of sushi), as dried kelp is. */
        public boolean snack() {
            return this.flags.contains("snack");
        }

        /** Its bowl comes back when it is eaten. */
        public boolean bowl() {
            return this.flags.contains("bowl");
        }

        public int chapterIndex() {
            return Seafood.chapterIndex(this.chapter);
        }
    }

    private static List<Food> foods;
    private static Map<String, Food> byId;
    private static Map<String, List<String>> groups;
    private static Map<String, String> groupNames;

    private Seafood() {
    }

    /** Every food, in the cookbook's order (chapter by chapter, each as the pack lists it). */
    public static synchronized List<Food> all() {
        if (foods == null) {
            List<Food> read = parse(resource(TABLE));
            List<Food> ordered = new ArrayList<>();
            for (String chapter : CHAPTERS) {
                for (Food f : read) {
                    if (f.chapter.equals(chapter)) {
                        ordered.add(f);
                    }
                }
            }
            if (ordered.size() != read.size()) {
                throw new IllegalStateException("HexPiece: a seafood food of no chapter");
            }
            Map<String, Food> index = new LinkedHashMap<>();
            for (Food f : ordered) {
                index.put(f.id, f);
            }
            foods = Collections.unmodifiableList(ordered);
            byId = index;
        }
        return foods;
    }

    /** The food {@code id} (hexhaki:&lt;id&gt; or the bare id), or null. */
    public static Food of(String id) {
        all();
        if (id == null) {
            return null;
        }
        return byId.get(id.startsWith("hexhaki:") ? id.substring(8) : id);
    }

    /** A chapter's foods, in their order. */
    public static List<Food> chapter(String chapter) {
        List<Food> out = new ArrayList<>();
        for (Food f : all()) {
            if (f.chapter.equals(chapter)) {
                out.add(f);
            }
        }
        return out;
    }

    public static int chapterIndex(String chapter) {
        return Arrays.asList(CHAPTERS).indexOf(chapter);
    }

    /** A group's items (ours bare, Minecraft's "minecraft:..."), or an empty list. */
    public static synchronized List<String> group(String name) {
        if (groups == null) {
            Map<String, List<String>> read = new LinkedHashMap<>();
            Map<String, String> names = new LinkedHashMap<>();
            for (String line : resource(GROUPS).split("\n")) {
                if (line.isBlank()) {
                    continue;
                }
                String[] p = line.split("\t");
                read.put(p[0], List.of(p[1].split(",")));
                names.put(p[0], p.length > 2 ? p[2] : p[0]);
            }
            groups = read;
            groupNames = names;
        }
        String key = name.startsWith("#") ? name.substring(1) : name;
        return groups.getOrDefault(key, List.of());
    }

    /** What the cookbook calls a group ("Any salmon"). */
    public static String groupName(String name) {
        group("");
        String key = name.startsWith("#") ? name.substring(1) : name;
        return groupNames.getOrDefault(key, title(key));
    }

    /** Every group's name. */
    public static List<String> groups() {
        group("");
        return new ArrayList<>(groups.keySet());
    }

    /** The table's rows read (blank lines skipped). */
    static List<Food> parse(String text) {
        List<Food> out = new ArrayList<>();
        for (String line : text.split("\n")) {
            if (line.isBlank()) {
                continue;
            }
            String[] p = line.split("\t", -1);
            if (p.length < 11) {
                throw new IllegalArgumentException("HexPiece: a seafood row of " + p.length + " columns: " + line);
            }
            List<String> ingredients = p[4].isEmpty() ? List.of() : List.of(p[4].split(","));
            List<String> flags = p[10].equals("-") || p[10].isEmpty() ? List.of() : List.of(p[10].split(","));
            out.add(new Food(p[0], p[1], p[2], Integer.parseInt(p[3]), ingredients, Integer.parseInt(p[5]), Float.parseFloat(p[6]),
                Integer.parseInt(p[7]), Integer.parseInt(p[8]), Integer.parseInt(p[9]), flags));
        }
        return out;
    }

    static String resource(String path) {
        try (InputStream in = Seafood.class.getResourceAsStream(path)) {
            if (in == null) {
                throw new IllegalStateException("HexPiece: " + path + " is not in the jar");
            }
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException failure) {
            throw new IllegalStateException("HexPiece: " + path + " could not be read", failure);
        }
    }

    /** The small words Minecraft's own names keep in lower case after the first ("Carrot on a Stick"; tools/cooking_data.py the same). */
    static final java.util.Set<String> SMALL_WORDS = java.util.Set.of("a", "an", "and", "as", "at", "in", "of", "on", "or", "the", "to",
        "with");

    /**
     * A food's name as the pack gives it, from its id, its small words in lower case as Minecraft writes its own (the language file has
     * the same: item.hexhaki.&lt;id&gt;).
     */
    public static String title(String id) {
        String bare = id.contains(":") ? id.substring(id.indexOf(':') + 1) : id;
        StringBuilder out = new StringBuilder();
        for (String word : bare.split("_")) {
            if (word.isEmpty()) {
                continue;
            }
            if (out.length() > 0) {
                out.append(' ');
            }
            if (out.length() > 1 && SMALL_WORDS.contains(word)) {
                out.append(word);
            } else {
                out.append(Character.toUpperCase(word.charAt(0))).append(word.substring(1));
            }
        }
        return out.toString();
    }
}
