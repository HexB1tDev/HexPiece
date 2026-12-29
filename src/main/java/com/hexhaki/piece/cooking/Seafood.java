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
 * HexPiece's foods and kitchen materials, read from the table tools/sea_living.py writes from HexB1tDev's Sea Living pack
 * (/assets/hexhaki/cooking/sea_living.tsv; 6.4.3: it replaces every earlier food): each item's chapter of the cookbook (the pack's
 * groups: the harvest the wildlife gives, cooked and smoked cuts, the pantry, the galley's dishes, the house specials, the captain's
 * table, the materials and the tailoring), how it is had (dropped by an animal, crafted, cooked, smoked), from what, what it fills (an item
 * with no hunger is no food), what a cook asks for it, the animal or outfit it comes from, how many stack. Pure: the items
 * (cooking/SeafoodItem), the cookbook (ui/CookbookView) and the cook's counter (cooking/Galley) all read it.
 */
public final class Seafood {
    /** The cookbook's chapters, in its order (tools/sea_living.py CHAPTERS). */
    public static final String[] CHAPTERS = {"harvest", "cooked", "smoked", "pantry", "galley", "house_specials", "captains_table",
        "materials", "tailoring"};
    /** Each chapter's title (the language file has them too: hexhaki.cooking.chapter.&lt;chapter&gt;). */
    public static final String[] CHAPTER_TITLES = {"Harvest", "Cooked", "Smoked", "Pantry", "Galley", "House Specials",
        "Captain's Table", "Materials", "Tailoring"};
    /** The chapter of raw cuts the wildlife gives, and the chapters of ready dishes. */
    public static final String HARVEST = "harvest";
    public static final java.util.Set<String> DISH_CHAPTERS = java.util.Set.of("cooked", "smoked", "galley", "house_specials",
        "captains_table");
    /** How an item is had: dropped by an animal (the wildlife's harvest and materials), crafted, cooked, smoked. */
    public static final String CATCH = "catch";
    public static final String CRAFT = "craft";
    public static final String COOK = "cook";
    public static final String SMOKE = "smoke";
    static final String TABLE = "/assets/hexhaki/cooking/sea_living.tsv";
    static final String GROUPS = "/assets/hexhaki/cooking/groups.tsv";

    /**
     * One item: its id (hexhaki:&lt;id&gt;), chapter, way ({@link #CATCH}, {@link #CRAFT}, {@link #COOK}, {@link #SMOKE}), how many a
     * recipe makes, its ingredients (an item id, "minecraft:..." for Minecraft's own and a bare id for ours, or "#group": any of the
     * group's), the hunger and saturation it gives, a cook's price ({@code cost} times HexRules.GEM Hexes for {@code lot}), how often it bites on a hook
     * (0: never), its flags (plain: no food; snack, bowl, poison), the animal (its entity id) or outfit it comes from ("-": none), how
     * many stack, and its name (the pack's, as the language file has it).
     */
    public record Food(String id, String chapter, String method, int count, List<String> ingredients, int hunger, float saturation,
                       int cost, int lot, int bite, List<String> flags, String source, int stack, String name) {
        /** Something to eat (an item with no hunger is a kitchen or tailoring material). */
        public boolean edible() {
            return this.hunger > 0 && !this.flags.contains("plain");
        }

        /** A ready dish: food, not a raw cut and nothing that poisons. */
        public boolean dish() {
            return this.edible() && !this.poison() && DISH_CHAPTERS.contains(this.chapter);
        }

        /** Had from a creature of the sea (its source a sea animal of the wildlife). */
        public boolean sea() {
            return SEA_SOURCES.contains(this.source);
        }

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

    /** The wildlife of the sea (wild/WildKind's sea species), whose harvest a fisher, a sea beast or a merchant fleet has. */
    static final java.util.Set<String> SEA_SOURCES = java.util.Set.of("riptide", "bluefin", "grouper", "manta", "starwake_whale_shark",
        "ribboncrest_oarfish", "breakwater_hammerhead", "sunwheel_mola", "lanternjaw_angler", "azure_sailfish", "gilded_arowana",
        "ironridge_sturgeon", "festival_giant_koi", "rivergate_alligator_gar", "honeycomb_moray", "crownfin_lionfish", "midnight_coelacanth",
        "siltking_catfish");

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

    /**
     * The name of where an item comes from: an animal's (its entity id, wild/WildKind's title), an outfit's ("marine_recruit": Marine
     * Recruit outfit); null for none.
     */
    public static String sourceName(String source) {
        if (source == null || source.isEmpty() || source.equals("-")) {
            return null;
        }
        for (com.hexhaki.piece.wild.WildKind kind : com.hexhaki.piece.wild.WildKind.values()) {
            if (kind.id.equals(source)) {
                return kind.title;
            }
        }
        return title(source) + " outfit";
    }

    /** Every ready dish (cooked, smoked, the galley's, the house specials, the captain's table), in the cookbook's order. */
    public static List<Food> dishes() {
        List<Food> out = new ArrayList<>();
        for (Food f : all()) {
            if (f.dish()) {
                out.add(f);
            }
        }
        return out;
    }

    /** The raw cuts the sea's wildlife gives (a fisher's catch, what a sea beast had swallowed). */
    public static List<Food> seaHarvest() {
        List<Food> out = new ArrayList<>();
        for (Food f : chapter(HARVEST)) {
            if (f.sea() && f.edible()) {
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
            if (p.length < 14) {
                throw new IllegalArgumentException("HexPiece: a food row of " + p.length + " columns: " + line);
            }
            List<String> ingredients = p[4].isEmpty() ? List.of() : List.of(p[4].split(","));
            List<String> flags = p[10].equals("-") || p[10].isEmpty() ? List.of() : List.of(p[10].split(","));
            out.add(new Food(p[0], p[1], p[2], Integer.parseInt(p[3]), ingredients, Integer.parseInt(p[5]), Float.parseFloat(p[6]),
                Integer.parseInt(p[7]), Integer.parseInt(p[8]), Integer.parseInt(p[9]), flags, p[11], Integer.parseInt(p[12]), p[13]));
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

    /** The small words Minecraft's own names keep in lower case after the first ("Carrot on a Stick"). */
    static final java.util.Set<String> SMALL_WORDS = java.util.Set.of("a", "an", "and", "as", "at", "in", "of", "on", "or", "the", "to",
        "with");

    /**
     * An item's name: one of the book's, the pack's own (the language file has the same: item.hexhaki.&lt;id&gt;); any other from its id,
     * its small words in lower case as Minecraft writes its own.
     */
    public static String title(String id) {
        if (id.startsWith("#")) {
            String group = SeaBook.name(id);
            return group == null ? id.substring(1) : group;
        }
        String bare = id.contains(":") ? id.substring(id.indexOf(':') + 1) : id;
        if (!id.startsWith("minecraft:")) {
            Food own = of(bare);
            if (own != null && !own.name().isEmpty()) {
                return own.name();
            }
            String piece = SeaBook.name(bare);
            if (piece != null) {
                return piece;
            }
        }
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
