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
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * The Sea Living book's own knowledge, read from the table tools/sea_living.py writes from the same pack files the game loads
 * (/assets/hexhaki/cooking/book.tsv): every recipe (what it makes and how many, its station and time, its real grid or its things), every
 * animal of the wild (its temper, where it lives, its five drops with their counts and chances) and every Grand Fleet outfit (its cloth,
 * insignia and three pieces). Indexed both ways: what makes an item, what an item goes into, which animals drop it. Pure: the book's
 * view (ui/SeaLivingView) and its tests read it.
 */
public final class SeaBook {
    static final String TABLE = "/assets/hexhaki/cooking/book.tsv";
    /** The Ships tab's own table (tools/ship_book.py): what a ship, its parts, its gear, its figurehead and its furniture are made of. */
    static final String SHIPS = "/assets/hexhaki/cooking/ships.tsv";
    /** The stations, as the table names them. */
    public static final String SHAPED = "crafting_shaped";
    public static final String SHAPELESS = "crafting_shapeless";
    public static final String FURNACE = "smelting";
    public static final String CAMPFIRE = "campfire_cooking";
    public static final String SMOKER = "smoking";

    /**
     * A recipe: its id (under hexhaki:), the item it makes (ours bare, Minecraft's whole) and how many, its station, its time in ticks (the
     * heat's; 0 on the crafting table), its grid for a shaped one (rows of cells, an empty cell null), its things for any other.
     */
    public record Recipe(String id, String output, int count, String station, int ticks, String[][] grid, List<String> things) {
        public boolean shaped() {
            return SHAPED.equals(this.station);
        }

        /** Cooked over heat: a furnace, a campfire or a smoker. */
        public boolean heat() {
            return FURNACE.equals(this.station) || CAMPFIRE.equals(this.station) || SMOKER.equals(this.station);
        }

        /** Everything it takes, once per cell (a shaped grid row by row). */
        public List<String> inputs() {
            if (!this.shaped()) {
                return this.things;
            }
            List<String> out = new ArrayList<>();
            for (String[] row : this.grid) {
                for (String cell : row) {
                    if (cell != null) {
                        out.add(cell);
                    }
                }
            }
            return out;
        }

        /** Each different thing it takes and how many of it, in the order first met. */
        public Map<String, Integer> counts() {
            Map<String, Integer> out = new LinkedHashMap<>();
            for (String i : this.inputs()) {
                out.merge(i, 1, Integer::sum);
            }
            return out;
        }

        /** Its station as the book names it. */
        public String stationName() {
            return SeaBook.stationName(this.station);
        }
    }

    /** A drop: the item, how many on a successful roll (both counts inclusive) and the chance in percent. */
    public record Drop(String item, int min, int max, int chance) {
        public boolean sure() {
            return this.chance >= 100;
        }

        /** "1 to 3, always", "1 to 2, 45% of the time", "1, a quarter of the time". */
        public String words() {
            String count = this.min == this.max ? Integer.toString(this.min) : this.min + " to " + this.max;
            String when = this.sure() ? "always" : this.chance == 25 ? "a quarter of the time" : this.chance == 50 ? "half the time"
                : this.chance + "% of the time";
            return count + ", " + when;
        }
    }

    /** An animal of the wild: its entity id, name, temper (hostile, defensive, passive), whether it lives in the sea, its drops, where it lives. */
    public record Animal(String id, String name, String temper, boolean sea, List<Drop> drops, List<String> habitats, int groupMin, int groupMax,
                         int weight, double width, double height, double length) {
        /** How many GUI pixels a block is drawn at for its model to fit a {@code w} by {@code h} plate, seen turned a little from the front. */
        public int fit(int w, int h) {
            double across = Math.max(this.width, this.length * 0.45);
            return (int) Math.max(1.0, Math.min(w * 0.82 / Math.max(0.1, across), h * 0.82 / Math.max(0.1, this.height)));
        }

        /** "Hunts on sight", "Fights back when crowded or hurt", "Flees when hurt". */
        public String temperWords() {
            return switch (this.temper) {
                case "hostile" -> "Hostile: hunts on sight";
                case "defensive" -> "Defensive: warns, then fights back";
                default -> "Passive: flees when hurt";
            };
        }
    }

    /** A Grand Fleet outfit: its key, name, cloth, insignia, chest, legs and feet pieces, and whether its chest piece has a mantle. */
    public record Outfit(String id, String name, String cloth, String pin, String chest, String legs, String feet, boolean mantle) {
        public List<String> pieces() {
            return List.of(this.cloth, this.pin, this.chest, this.legs, this.feet);
        }
    }

    /** Where an item comes from: the animal that drops it and the drop itself. */
    public record Source(Animal animal, Drop drop) {
    }

    /** Any of several items one cell takes ("#minecraft:planks"): what the book calls it, and the one of them it is drawn as. */
    public record Group(String id, String name, String icon) {
    }

    private static List<Recipe> recipes;
    private static List<Animal> animals;
    private static List<Outfit> outfits;
    private static Map<String, List<Recipe>> making;
    private static Map<String, List<Recipe>> using;
    private static Map<String, List<Source>> dropping;
    private static Map<String, String> names;
    private static Map<String, String> ships;
    private static Map<String, Group> groups;

    private SeaBook() {
    }

    static synchronized void load() {
        if (recipes != null) {
            return;
        }
        List<Recipe> rs = new ArrayList<>();
        List<Animal> as = new ArrayList<>();
        List<Outfit> os = new ArrayList<>();
        Map<String, String> ns = new LinkedHashMap<>();
        Map<String, String> ss = new LinkedHashMap<>();
        Map<String, Group> gs = new LinkedHashMap<>();
        for (String line : (resource(TABLE) + "\n" + resource(SHIPS)).split("\n")) {
            if (line.isBlank()) {
                continue;
            }
            String[] p = line.split("\t", -1);
            switch (p[0]) {
                case "R" -> rs.add(recipe(p));
                case "M" -> as.add(animal(p));
                case "O" -> os.add(new Outfit(p[1], p[2], p[3], p[4], p[5], p[6], p[7], "1".equals(p[8])));
                case "N" -> ns.put(p[1], p[2]);
                case "S" -> ss.put(p[1], p[2]);
                case "G" -> {
                    gs.put(p[1], new Group(p[1], p[2], p[3]));
                    ns.put(p[1], p[2]);
                }
                default -> throw new IllegalArgumentException("HexPiece: a book row of no kind: " + line);
            }
        }
        Map<String, List<Source>> drop = new LinkedHashMap<>();
        for (Animal a : as) {
            for (Drop d : a.drops()) {
                drop.computeIfAbsent(d.item(), k -> new ArrayList<>()).add(new Source(a, d));
            }
        }
        recipes = Collections.unmodifiableList(rs);
        animals = Collections.unmodifiableList(as);
        outfits = Collections.unmodifiableList(os);
        dropping = drop;
        names = ns;
        ships = Collections.unmodifiableMap(ss);
        groups = Collections.unmodifiableMap(gs);
        index();
    }

    /** What makes each item and what each goes into, from the recipes as they stand in this world (a loaded change in a pack's place). */
    static void index() {
        Map<String, List<Recipe>> make = new LinkedHashMap<>();
        Map<String, List<Recipe>> use = new LinkedHashMap<>();
        for (Recipe pack : recipes) {
            Recipe r = replaced.getOrDefault(pack.id(), pack);
            make.computeIfAbsent(r.output(), k -> new ArrayList<>()).add(r);
            for (String i : r.counts().keySet()) {
                use.computeIfAbsent(i, k -> new ArrayList<>()).add(r);
            }
        }
        making = make;
        using = use;
    }

    // ---- the recipes as this world loaded them

    /** How a recipe of the book stands in this world: as the pack has it, changed by a datapack (shown as loaded), changed into something
     *  the book cannot draw, or not loaded at all. */
    public enum Standing {
        PACK, CHANGED, UNREAD, REMOVED
    }

    private static Map<String, Recipe> replaced = Map.of();
    private static Set<String> gone = Set.of();
    private static Set<String> unread = Set.of();

    /**
     * The world's recipes where they differ from the book's own (read by the client from its synced recipe manager as the book opens):
     * {@code changed} by id as loaded, the ids {@code removed} and those changed {@code unreadable}. Empty maps: everything as the pack.
     */
    public static synchronized void loaded(Map<String, Recipe> changed, Set<String> removed, Set<String> unreadable) {
        load();
        if (changed.equals(replaced) && removed.equals(gone) && unreadable.equals(unread)) {
            return;
        }
        replaced = Map.copyOf(changed);
        gone = Set.copyOf(removed);
        unread = Set.copyOf(unreadable);
        index();
    }

    public static Standing standing(Recipe r) {
        load();
        return gone.contains(r.id()) ? Standing.REMOVED : unread.contains(r.id()) ? Standing.UNREAD
            : replaced.containsKey(r.id()) ? Standing.CHANGED : Standing.PACK;
    }

    /** Whether the recipe can be made in this world as the book shows it (not removed, and not changed into something unread). */
    public static boolean available(Recipe r) {
        Standing st = standing(r);
        return st == Standing.PACK || st == Standing.CHANGED;
    }

    /** How many of the book's recipes a datapack changed or removed in this world. */
    public static int overridden() {
        load();
        return replaced.size() + gone.size() + unread.size();
    }

    /**
     * Whether a recipe as loaded is the book's {@code r}: its station, what it makes and how many, its heat's time, and its cells (each the
     * items it accepts, keyed as the book keys them; a shaped recipe's row by row, {@code width} to a row, an empty cell empty). A shaped
     * grid is compared trimmed of its empty edges, as the game trims a pattern; a shapeless recipe in any order.
     */
    public static boolean matches(Recipe r, String station, String output, int count, int ticks, int width, List<List<String>> cells) {
        if (!r.station().equals(station) || !r.output().equals(output) || r.count() != count) {
            return false;
        }
        if (r.heat()) {
            return r.ticks() == ticks && cells.size() == 1 && r.things().size() == 1 && cells.get(0).contains(r.things().get(0));
        }
        if (r.shaped()) {
            String[][] g = trimmed(r.grid());
            if (width <= 0 || cells.size() % width != 0 || g.length != cells.size() / width) {
                return false;
            }
            for (int row = 0; row < g.length; row++) {
                if (g[row].length != width) {
                    return false;
                }
                for (int col = 0; col < width; col++) {
                    List<String> cell = cells.get(row * width + col);
                    String want = g[row][col];
                    if (want == null ? !cell.isEmpty() : !cell.contains(want)) {
                        return false;
                    }
                }
            }
            return true;
        }
        List<List<String>> left = new ArrayList<>();
        for (List<String> cell : cells) {
            if (!cell.isEmpty()) {
                left.add(cell);
            }
        }
        if (left.size() != r.things().size()) {
            return false;
        }
        // each thing to the narrowest cell still free that accepts it
        left.sort((a, b) -> Integer.compare(a.size(), b.size()));
        boolean[] used = new boolean[left.size()];
        for (String thing : r.things()) {
            boolean placed = false;
            for (int k = 0; k < left.size() && !placed; k++) {
                if (!used[k] && left.get(k).contains(thing)) {
                    used[k] = true;
                    placed = true;
                }
            }
            if (!placed) {
                return false;
            }
        }
        return true;
    }

    /** A grid without its empty rows and columns at the edges. */
    public static String[][] trimmed(String[][] grid) {
        int top = grid.length;
        int bottom = -1;
        int left = Integer.MAX_VALUE;
        int right = -1;
        for (int row = 0; row < grid.length; row++) {
            for (int col = 0; col < grid[row].length; col++) {
                if (grid[row][col] != null) {
                    top = Math.min(top, row);
                    bottom = Math.max(bottom, row);
                    left = Math.min(left, col);
                    right = Math.max(right, col);
                }
            }
        }
        if (bottom < 0) {
            return new String[0][];
        }
        String[][] out = new String[bottom - top + 1][right - left + 1];
        for (int row = top; row <= bottom; row++) {
            for (int col = left; col <= right; col++) {
                out[row - top][col - left] = col < grid[row].length ? grid[row][col] : null;
            }
        }
        return out;
    }

    /** A recipe as loaded, for the book to show: each cell as the first item it accepts. */
    public static Recipe as(String id, String station, String output, int count, int ticks, int width, List<List<String>> cells) {
        String[][] grid = null;
        List<String> things = new ArrayList<>();
        if (SHAPED.equals(station) && width > 0) {
            grid = new String[cells.size() / width][width];
            for (int k = 0; k < grid.length * width; k++) {
                List<String> cell = cells.get(k);
                grid[k / width][k % width] = cell.isEmpty() ? null : cell.get(0);
            }
        } else {
            for (List<String> cell : cells) {
                if (!cell.isEmpty()) {
                    things.add(cell.get(0));
                }
            }
        }
        return new Recipe(id, output, count, station, ticks, grid, List.copyOf(things));
    }

    static Recipe recipe(String[] p) {
        String[][] grid = null;
        if (!"-".equals(p[6])) {
            String[] rows = p[6].split("/", -1);
            grid = new String[rows.length][];
            for (int r = 0; r < rows.length; r++) {
                String[] cells = rows[r].split(",", -1);
                grid[r] = new String[cells.length];
                for (int c = 0; c < cells.length; c++) {
                    grid[r][c] = cells[c].isEmpty() ? null : cells[c];
                }
            }
        }
        List<String> things = p.length < 8 || p[7].isEmpty() ? List.of() : List.of(p[7].split(","));
        return new Recipe(p[1], p[2], Integer.parseInt(p[3]), p[4], Integer.parseInt(p[5]), grid, things);
    }

    static Animal animal(String[] p) {
        List<Drop> drops = new ArrayList<>();
        for (String d : p[5].split(";")) {
            String[] q = d.split(":");
            // a Minecraft item keeps its namespace: its colon is the first of the five parts' joins
            int n = q.length;
            String item = n == 5 ? q[0] + ":" + q[1] : q[0];
            drops.add(new Drop(item, Integer.parseInt(q[n - 3]), Integer.parseInt(q[n - 2]), Integer.parseInt(q[n - 1])));
        }
        String[] group = p[7].split("-");
        String[] size = p.length > 9 ? p[9].split(",") : new String[] {"1", "1", "1"};
        return new Animal(p[1], p[2], p[3], "1".equals(p[4]), List.copyOf(drops), List.of(p[6].split(",")), Integer.parseInt(group[0]),
            Integer.parseInt(group[1]), Integer.parseInt(p[8]), Double.parseDouble(size[0]), Double.parseDouble(size[1]),
            Double.parseDouble(size[2]));
    }

    public static List<Recipe> recipes() {
        load();
        return recipes;
    }

    public static List<Animal> animals() {
        load();
        return animals;
    }

    public static List<Outfit> outfits() {
        load();
        return outfits;
    }

    /** The recipes that make {@code item} (ours bare or hexhaki:..., Minecraft's whole), in the pack's order. */
    public static List<Recipe> making(String item) {
        load();
        return making.getOrDefault(key(item), List.of());
    }

    /** The recipes {@code item} goes into. */
    public static List<Recipe> using(String item) {
        load();
        return using.getOrDefault(key(item), List.of());
    }

    /** The animals that drop {@code item}, with the drop. */
    public static List<Source> dropping(String item) {
        load();
        return dropping.getOrDefault(key(item), List.of());
    }

    public static Animal animal(String id) {
        for (Animal a : animals()) {
            if (a.id().equals(id)) {
                return a;
            }
        }
        return null;
    }

    public static Outfit outfit(String id) {
        for (Outfit o : outfits()) {
            if (o.id().equals(id)) {
                return o;
            }
        }
        return null;
    }

    /** The outfit an item belongs to (its cloth, insignia or a piece), or null. */
    public static Outfit outfitOf(String item) {
        String k = key(item);
        for (Outfit o : outfits()) {
            if (o.pieces().contains(k)) {
                return o;
            }
        }
        return null;
    }

    /** The Ships tab's items (ours bare) and the chapter each is in: ships, parts, gear, figureheads, furniture; in the tab's order. */
    public static Map<String, String> ships() {
        load();
        return ships;
    }

    /** What the recipes take any of ("#minecraft:planks": its name and its picture), by id. */
    public static Map<String, Group> groups() {
        load();
        return groups;
    }

    /** The group {@code accepts} (every item a loaded recipe's cell takes) stands for, or null when it is only the items it lists. */
    public static Group groupOf(List<String> accepts) {
        load();
        if (accepts.size() > 1) {
            for (Group g : groups.values()) {
                if (accepts.contains(g.icon())) {
                    return g;
                }
            }
        }
        return null;
    }

    /** Whether the recipe book learns {@code r} from what is picked up (the figureheads', the furniture's and the gear's are open to all). */
    public static boolean learnt(Recipe r) {
        return r.id().startsWith("sea_living/") || r.id().startsWith("ships/");
    }

    /** The name the pack gives an item outside the cookbook's table (a Grand Fleet piece, anything of the Ships tab, a group), or null. */
    public static String name(String item) {
        load();
        return names.get(key(item));
    }

    /** An item as the table keys it: ours bare, Minecraft's whole. */
    public static String key(String item) {
        return item != null && item.startsWith("hexhaki:") ? item.substring(8) : item;
    }

    public static String stationName(String station) {
        return switch (station) {
            case SHAPED -> "Crafting table, in this shape";
            case SHAPELESS -> "Crafting table, in any order";
            case FURNACE -> "Furnace";
            case CAMPFIRE -> "Campfire";
            case SMOKER -> "Smoker";
            default -> station;
        };
    }

    static String resource(String path) {
        try (InputStream in = SeaBook.class.getResourceAsStream(path)) {
            if (in == null) {
                throw new IllegalStateException("HexPiece: " + path + " is not in the jar");
            }
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException failure) {
            throw new IllegalStateException("HexPiece: " + path + " could not be read", failure);
        }
    }
}
