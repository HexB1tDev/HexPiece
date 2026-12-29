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
package com.hexhaki.piece;

import com.hexhaki.piece.cooking.Galley;
import com.hexhaki.piece.cooking.Seafood;
import com.hexhaki.piece.ui.SeaLivingView;
import com.hexhaki.piece.ui.GalleyView;
import com.hexhaki.piece.ui.UiCanvas;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 5.4.7: Cooking in the World Living (the owner: "simply add these foods all to the world. They are different fish that can be gathered
 * from normal Minecraft fishing, and yeah, all the other foods are going to be needing a recipe and a cookbook ... They're going to be
 * able to be bought from a cook in a village"): the owner's 500 foods as the jar has them (cooking/Seafood's table, every icon, model,
 * name and recipe), no two crafting recipes the crafting table could mistake for each other, the fish on Minecraft's fishing table beside
 * its own, a cook's day's menu (cooking/Galley), and the cookbook's and the cook's screens at every size (no line over another, nothing
 * off its page).
 */
public final class CookingTests {
    static final Set<String> METHODS = Set.of(Seafood.CATCH, Seafood.CRAFT, Seafood.COOK, Seafood.SMOKE);
    static final Set<String> FLAGS = Set.of("plain", "snack", "bowl");

    private CookingTests() {
    }

    public static void main(String[] args) throws Exception {
        table();
        ingredients();
        jar();
        fishing();
        galley();
        cookbookScreen();
        loadedRecipes();
        ships();
        pinnedList();
        galleyScreen();
        wiring();
        Check.done("CookingTests");
    }

    static String resource(String path) throws Exception {
        try (InputStream in = CookingTests.class.getResourceAsStream(path)) {
            Check.that(in != null, path + " is in the jar");
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    /** An entry of the built jar itself (build/hexpiece-<version>.jar on the classpath): the base jar before it has the original lang. */
    static String built(String entry) throws Exception {
        for (String part : System.getProperty("java.class.path").split(java.io.File.pathSeparator)) {
            if (part.matches(".*hexpiece-([0-9.]+|dev)\\.jar")) {
                try (java.util.zip.ZipFile jar = new java.util.zip.ZipFile(part)) {
                    java.util.zip.ZipEntry e = jar.getEntry(entry);
                    Check.that(e != null, entry + " is in " + part);
                    return new String(jar.getInputStream(e).readAllBytes(), StandardCharsets.UTF_8);
                }
            }
        }
        return resource("/" + entry); // the previews' classpath: a merged lang put first
    }

    static boolean has(String path) throws Exception {
        try (InputStream in = CookingTests.class.getResourceAsStream(path)) {
            return in != null;
        }
    }

    static void table() {
        List<Seafood.Food> all = Seafood.all();
        Check.that(all.size() == 795, "Sea Living's 795 foods and materials (its 885 items but the Grand Fleet's 90 pieces): " + all.size());
        Set<String> ids = new HashSet<>();
        int food = 0;
        int dropped = 0;
        for (Seafood.Food f : all) {
            Check.that(ids.add(f.id()), f.id() + " once");
            Check.that(f.id().matches("sl_[a-z0-9_]+"), f.id() + " is a Sea Living id (hexhaki:sl_...)");
            Check.that(f.chapterIndex() >= 0, f.id() + " in a chapter of the cookbook");
            Check.that(METHODS.contains(f.method()), f.id() + " is dropped, crafted, cooked or smoked");
            Check.that(FLAGS.containsAll(f.flags()), f.id() + "'s notes are known");
            Check.that(f.cost() >= 1 && f.lot() >= 1 && f.bite() == 0, f.id() + " has a cook's price and never bites on a line");
            Check.that(f.stack() == 64, f.id() + " stacks to 64");
            if (f.edible()) {
                food++;
                Check.that(f.hunger() >= 1 && f.hunger() <= 20 && f.saturation() > 0 && f.saturation() <= 2.0F, f.id() + " fills sensibly");
            } else {
                Check.that(f.hunger() == 0 && f.flags().contains("plain"), f.id() + ", a material, is no food");
            }
            if (Seafood.CATCH.equals(f.method())) {
                dropped++;
                Check.that(f.ingredients().isEmpty() && Seafood.sourceName(f.source()) != null, f.id() + " is dropped by an animal of the wild");
            } else {
                Check.that(!f.ingredients().isEmpty() && f.ingredients().size() <= 9, f.id() + " takes one to nine things");
                Check.that(f.count() >= 1 && f.count() <= 8, f.id() + " makes one to eight");
            }
            if (Seafood.COOK.equals(f.method()) || Seafood.SMOKE.equals(f.method())) {
                Check.that(f.ingredients().size() == 1, f.id() + " cooks from one thing");
            }
            Check.that(!f.poison(), f.id() + ": nothing of Sea Living poisons");
        }
        Check.that(food == 587, "587 of them are food (the catalog's positive hunger): " + food);
        Check.that(dropped == 205, "the 41 animals' 205 drops, each its own item: " + dropped);
        int order = -1;
        for (Seafood.Food f : all) {
            Check.that(f.chapterIndex() >= order, "the table runs in the cookbook's chapter order");
            order = f.chapterIndex();
        }
        for (String chapter : Seafood.CHAPTERS) {
            Check.that(!Seafood.chapter(chapter).isEmpty(), "the chapter " + chapter + " has its items");
        }
        Check.that(Seafood.CHAPTERS.length == Seafood.CHAPTER_TITLES.length && Seafood.CHAPTERS.length == 9, "nine chapters, each titled");
        Check.that(Seafood.chapter("harvest").size() == 82 && Seafood.chapter("cooked").size() == 82 && Seafood.chapter("smoked").size() == 82,
            "82 raw cuts, each roasted and smoked");
        for (Seafood.Food f : Seafood.dishes()) {
            Check.that(f.edible() && Seafood.DISH_CHAPTERS.contains(f.chapter()), f.id() + " is a ready dish");
        }
        Check.that(!Seafood.seaHarvest().isEmpty(), "the sea's wildlife gives raw cuts");
        for (Seafood.Food f : Seafood.seaHarvest()) {
            Check.that(f.sea() && "harvest".equals(f.chapter()), f.id() + " is a raw cut of the sea");
        }
        Check.that("Raw Wolf Haunch".equals(Seafood.title("sl_raw_wolf_haunch")) && "Roasted Wolf Haunch".equals(Seafood.title(
            "hexhaki:sl_cooked_wolf_haunch")), "every item named as the pack names it");
        Check.that("Carrot on a Stick".equals(Seafood.title("minecraft:carrot_on_a_stick")), "Minecraft's named as it writes its own");
        Check.that("Frostfang Direwolf".equals(Seafood.sourceName("frostfang")) && Seafood.sourceName("-") == null,
            "an animal's drop names the animal");
    }

    /** Every ingredient is an item of the book or one of Minecraft's; no recipe takes what it makes. */
    static void ingredients() {
        for (Seafood.Food f : Seafood.all()) {
            for (String i : f.ingredients()) {
                Check.that(!i.equals(f.id()), f.id() + " never takes itself");
                Check.that(i.startsWith("minecraft:") || Seafood.of(i) != null, f.id() + "'s " + i + " is an item of the book or Minecraft's");
            }
        }
    }

    /** The built jar's own entries under {@code prefix} (none on the previews' classpath). */
    static List<String> entries(String prefix) throws Exception {
        List<String> out = new ArrayList<>();
        for (String part : System.getProperty("java.class.path").split(java.io.File.pathSeparator)) {
            if (part.matches(".*hexpiece-([0-9.]+|dev)\\.jar")) {
                try (java.util.zip.ZipFile jar = new java.util.zip.ZipFile(part)) {
                    jar.stream().map(java.util.zip.ZipEntry::getName).filter(n -> n.startsWith(prefix)).forEach(out::add);
                }
            }
        }
        return out;
    }

    /** The jar has every item's icon, model and name, every recipe the table names, the cookbook's recipe and the fish tag. */
    static void jar() throws Exception {
        String lang = built("assets/hexhaki/lang/en_us.json");
        for (Seafood.Food f : Seafood.all()) {
            String id = f.id();
            Check.that(has("/assets/hexhaki/textures/item/sea_living/" + id + ".png"), id + " has its icon (the pack's own)");
            String model = resource("/assets/hexhaki/models/item/" + id + ".json");
            Check.that(model.contains("\"hexhaki:item/sea_living/" + id + "\""), id + "'s model shows its icon");
            Check.that(lang.contains("\"item.hexhaki." + id + "\": \""), id + " is named");
        }
        List<String> recipes = entries("data/hexhaki/recipes/sea_living/");
        if (!recipes.isEmpty()) {
            Check.that(recipes.size() == 803, "Sea Living's recipes in the jar: its 860 but the 57 for the clothing removed in 6.3.2: "
                + recipes.size());
            Map<String, Integer> makes = new HashMap<>();
            for (String r : recipes) {
                String json = built(r);
                String name = r.substring("data/hexhaki/recipes/".length(), r.length() - 5);
                String unlock = built("data/hexhaki/advancements/recipes/" + name + ".json");
                Check.that(unlock.contains("\"minecraft:inventory_changed\"") && unlock.contains("\"recipes\":[\"hexhaki:" + name + "\"]"),
                    r + " is learnt in the recipe book with one of its ingredients in hand");
                java.util.regex.Matcher m = java.util.regex.Pattern.compile("\"result\":\\{?\"(?:item\":\")?hexhaki:(sl_[a-z0-9_]+)\"")
                    .matcher(json.replaceAll("\\s+", ""));
                Check.that(m.find(), r + " makes a Sea Living item");
                makes.merge(m.group(1), 1, Integer::sum);
            }
            for (Seafood.Food f : Seafood.all()) {
                if (!Seafood.CATCH.equals(f.method())) {
                    Check.that(makes.containsKey(f.id()), f.id() + " has its recipe");
                }
                if ("harvest".equals(f.chapter())) {
                    String cooked = f.id().replaceFirst("^sl_raw_", "sl_cooked_");
                    String smoked = f.id().replaceFirst("^sl_raw_", "sl_smoked_");
                    if (f.id().startsWith("sl_raw_")) {
                        Check.that(makes.getOrDefault(cooked, 0) == 2 && makes.getOrDefault(smoked, 0) == 1,
                            f.id() + " is roasted in a furnace or on a campfire and smoked in a smoker");
                    }
                }
            }
        }
        String book = resource("/data/hexhaki/recipes/seafood/cookbook.json").replaceAll("\\s+", "");
        Check.that(book.contains("\"hexhaki:cookbook\"") && book.contains("\"minecraft:book\"") && book.contains("\"hexhaki:seafood/fish\""),
            "the cookbook is made from a book and any fish, as before");
        String fish = resource("/data/hexhaki/tags/items/seafood/fish.json");
        Check.that(fish.contains("\"minecraft:cod\"") && fish.contains("\"minecraft:salmon\""), "Minecraft's fish make a cookbook");
        for (Seafood.Food f : Seafood.seaHarvest()) {
            Check.that(fish.contains("\"hexhaki:" + f.id() + "\""), f.id() + " makes a cookbook too");
        }
        Check.that(resource("/assets/hexhaki/models/item/cookbook.json").contains("hexhaki:item/cookbook") && has(
            "/assets/hexhaki/textures/item/cookbook.png"), "the cookbook has its icon");
        Check.that(lang.contains("\"item.hexhaki.cookbook\": \"Sea Living\""), "the cookbook is named Sea Living");
        Check.that(lang.contains("\"hexhaki.cooking.chapter.galley\""), "the chapters named");
    }

    /** None of the earlier foods is left: no seafood icons, no catch table of our own, no fish of ours on a line. */
    static void fishing() throws Exception {
        Check.that(!has("/data/minecraft/loot_tables/gameplay/fishing/fish.json"), "Minecraft's own fishing table, untouched");
        Check.that(entries("assets/hexhaki/textures/item/seafood/").isEmpty() && !has("/assets/hexhaki/cooking/seafood.tsv"),
            "the 500 earlier foods are gone");
        Check.that(!Files.exists(Path.of("src/main/resources/assets/hexhaki/textures/item/seafood")), "no earlier food icon kept in the sources");
    }

    static void galley() {
        List<String> menu = Galley.menu(42, 3);
        Check.that(menu.get(0).equals(Galley.COOKBOOK), "the cookbook is first on every menu");
        Check.that(menu.size() == 13, "a day's menu: the cookbook and twelve dishes and pantry goods (was " + menu.size() + ")");
        Check.that(new HashSet<>(menu).size() == menu.size(), "no dish twice on a menu");
        Check.that(menu.equals(Galley.menu(42, 3)), "the same cook on the same day: the same menu (the server finds it again)");
        Check.that(!menu.equals(Galley.menu(42, 4)) && !menu.equals(Galley.menu(43, 3)), "another day, another cook: another menu");
        Set<String> chapters = new HashSet<>();
        for (String id : menu.subList(1, menu.size())) {
            Check.that(Seafood.of(id) != null && Galley.price(id) != null, id + " is a food with a price");
            chapters.add(Seafood.of(id).chapter());
        }
        Check.that(chapters.equals(Set.of("cooked", "smoked", "pantry", "galley", "house_specials", "captains_table")),
            "a menu has something of every chapter a cook sells: " + chapters);
        Check.that(java.util.Arrays.equals(Galley.price(Galley.COOKBOOK), new int[] {Galley.COOKBOOK_COST, 1}), "the cookbook at its price");
        Check.that(Galley.price("no_such_dish") == null, "nothing else is sold");
        Check.that(Galley.times(Galley.COOKBOOK, 5) == 1 && Galley.times("sl_rice", 50) == Galley.MOST_TIMES
            && Galley.times("sl_rice", -3) == 1, "one cookbook at a time; at most eight lots at a word");
        Check.that(Galley.day(23999) == 0 && Galley.day(24000) == 1, "a day is 24000 ticks");
        Check.that(Galley.receipt("sl_rice", 4, 1).contains("Rice") && Galley.receipt("sl_rice", 4, 1).endsWith(": 1 Hex"),
            "the receipt names what was bought: " + Galley.receipt("sl_rice", 4, 1));
        Check.that(Galley.receipt(Galley.COOKBOOK, 1, 0).equals("Sea Living: on the house"), "a creative player's: on the house");
    }

    /** A canvas that keeps every line of text drawn (its box, in screen pixels, 6 a letter as the tests measure). */
    static final class Lines implements UiCanvas {
        final List<double[]> boxes = new ArrayList<>();
        final List<String> texts = new ArrayList<>();
        double tx;
        double ty;
        double scale = 1.0;
        final java.util.ArrayDeque<double[]> stack = new java.util.ArrayDeque<>();

        public void fill(int x0, int y0, int x1, int y1, int argb) {
        }

        public void gradient(int x0, int y0, int x1, int y1, int top, int bottom) {
        }

        public void text(String text, int x, int y, int argb, boolean shadow) {
            if (text.isBlank()) {
                return;
            }
            double x0 = this.tx + x * this.scale;
            double y0 = this.ty + y * this.scale;
            this.boxes.add(new double[] {x0, y0, x0 + this.width(text) * this.scale, y0 + 8 * this.scale});
            this.texts.add(text);
        }

        public int width(String text) {
            return text.length() * 6;
        }

        public void face(int x, int y, int size) {
        }

        public void push() {
            this.stack.push(new double[] {this.tx, this.ty, this.scale});
        }

        public void translate(float x, float y) {
            this.tx += x * this.scale;
            this.ty += y * this.scale;
        }

        public void scale(float factor) {
            this.scale *= factor;
        }

        public void pop() {
            double[] s = this.stack.pop();
            this.tx = s[0];
            this.ty = s[1];
            this.scale = s[2];
        }

        /** The first two lines that overlap, or null. */
        String overlap() {
            for (int i = 0; i < this.boxes.size(); i++) {
                for (int j = i + 1; j < this.boxes.size(); j++) {
                    double[] a = this.boxes.get(i);
                    double[] b = this.boxes.get(j);
                    if (a[0] < b[2] - 0.5 && b[0] < a[2] - 0.5 && a[1] < b[3] - 0.5 && b[1] < a[3] - 0.5) {
                        return "\"" + this.texts.get(i) + "\" over \"" + this.texts.get(j) + "\"";
                    }
                }
            }
            return null;
        }

        /** The first line outside {x0, y0, x1, y1}, or null. */
        String outside(double x0, double y0, double x1, double y1) {
            for (int i = 0; i < this.boxes.size(); i++) {
                double[] a = this.boxes.get(i);
                if (a[0] < x0 - 0.5 || a[2] > x1 + 0.5 || a[1] < y0 - 0.5 || a[3] > y1 + 0.5) {
                    return "\"" + this.texts.get(i) + "\"";
                }
            }
            return null;
        }
    }

    static final int[][] SIZES = {{320, 200}, {427, 240}, {480, 270}, {640, 360}, {960, 540}};

    /** Every page of Sea Living at every screen size: no line over another, none outside the book; and the way it is used. */
    static void cookbookScreen() {
        java.util.List<String> pages = new ArrayList<>();
        for (com.hexhaki.piece.cooking.SeaBook.Animal a : com.hexhaki.piece.cooking.SeaBook.animals()) {
            pages.add("animal:" + a.id());
        }
        for (Seafood.Food f : Seafood.all()) {
            pages.add("item:" + f.id());
        }
        for (com.hexhaki.piece.cooking.SeaBook.Outfit o : com.hexhaki.piece.cooking.SeaBook.outfits()) {
            pages.add("outfit:" + o.id());
            pages.add("item:" + o.chest());
        }
        for (String id : com.hexhaki.piece.cooking.SeaBook.ships().keySet()) {
            pages.add("item:" + id);
        }
        // every animal's five drops on its page at every size (none cut off), its plate where the screen draws the animal, fitted to it
        for (int[] size : SIZES) {
            SeaLivingView.Layout al = SeaLivingView.Layout.of(size[0], size[1]);
            for (com.hexhaki.piece.cooking.SeaBook.Animal a : com.hexhaki.piece.cooking.SeaBook.animals()) {
                SeaLivingView.State st = new SeaLivingView.State();
                st.open("animal:" + a.id());
                Lines ls = new Lines();
                SeaLivingView.draw(ls, al, st, -50, -50, 0.0);
                for (com.hexhaki.piece.cooking.SeaBook.Drop d : a.drops()) {
                    Check.that(st.keysForPreview().contains("open:item:" + d.item()), a.id() + " at " + size[0] + "x" + size[1] + ": its drop "
                        + d.item() + " on its page");
                }
                int[] p = st.plate;
                Check.that(p != null && p[2] - p[0] >= 20 && p[3] - p[1] >= 30, a.id() + ": its plate for the animal");
                int scale = a.fit(p[2] - p[0], p[3] - p[1]);
                Check.that(scale >= 1 && (scale == 1 || a.height() * scale <= (p[3] - p[1]) * 0.83 + 1), a.id() + ": fitted to its plate (" + scale + ")");
            }
        }
        Check.that(com.hexhaki.piece.cooking.SeaBook.animals().size() == 41 && com.hexhaki.piece.cooking.SeaBook.outfits().size() == 30
            && com.hexhaki.piece.cooking.SeaBook.recipes().size() == 803 + 266, "the book knows the 41 animals, the 30 outfits, the 803 recipes of the wild "
            + "and the 266 of the ships");
        Map<String, Integer> held = Map.of("sl_marine_recruit_cloth", 6, "minecraft:string", 3);
        for (int[] size : SIZES) {
            SeaLivingView.Layout layout = SeaLivingView.Layout.of(size[0], size[1]);
            Check.that(layout.x0() - 12 >= 0 && layout.y0() - 15 >= 0 && layout.y1() + 6 <= size[1] && layout.x1() + 12 <= size[0],
                "the book, its tabs, its settings and its clasp fit a " + size[0] + "x" + size[1] + " screen");
            int bad = 0;
            String first = null;
            for (String page : pages) {
                for (boolean planning : new boolean[] {false, true}) {
                    if (planning && page.startsWith("animal:")) {
                        continue;
                    }
                    SeaLivingView.State state = new SeaLivingView.State();
                    state.inventory = held;
                    state.open(page);
                    state.planning = planning;
                    Lines lines = new Lines();
                    SeaLivingView.draw(lines, layout, state, -50, -50, 0.0);
                    String why = lines.overlap();
                    if (why == null) {
                        why = lines.outside(layout.x0(), layout.y0() - 15, layout.x1(), layout.y1());
                    }
                    if (why != null) {
                        bad++;
                        first = first == null ? page + (planning ? " (plan)" : "") + ": " + why : first;
                    }
                }
            }
            Check.that(bad == 0, "at " + size[0] + "x" + size[1] + " every page reads clear (" + bad + " not; first " + first + ")");
            for (int tab = 0; tab < SeaLivingView.TABS.length; tab++) {
                SeaLivingView.State state = new SeaLivingView.State();
                state.tab = tab;
                Lines lines = new Lines();
                SeaLivingView.draw(lines, layout, state, -50, -50, 0.0);
                Check.that(lines.overlap() == null && lines.outside(layout.x0(), layout.y0() - 15, layout.x1(), layout.y1()) == null,
                    SeaLivingView.TABS[tab] + "'s list at " + size[0] + "x" + size[1] + " reads clear: " + lines.overlap());
            }
        }
        // the way it is used: tabs, a page opened from a list, a link followed, Back to exactly where it was, the search, Escape
        SeaLivingView.Layout layout = SeaLivingView.Layout.of(480, 270);
        SeaLivingView.State state = new SeaLivingView.State();
        Lines lines = new Lines();
        SeaLivingView.draw(lines, layout, state, -50, -50, 0.0);
        Check.that("acted".equals(SeaLivingView.click(layout, state, "tab:2", 0)) && state.tab == SeaLivingView.COOKING, "a tab opens");
        Check.that("acted".equals(SeaLivingView.click(layout, state, "chip:3", 0)) && state.chapter == 3
            && SeaLivingView.entries(state).size() == Seafood.chapter("galley").size(), "the Cooking tab's chapters: the Galley");
        SeaLivingView.click(layout, state, "row:4", 0);
        String opened = state.entry;
        Check.that(opened != null && opened.startsWith("item:"), "a line of the list opens its page");
        state.scroll = 2;
        SeaLivingView.click(layout, state, "open:animal:frostfang", 0);
        Check.that("animal:frostfang".equals(state.entry), "a link opens its page");
        Check.that(state.back() && opened.equals(state.entry) && state.tab == SeaLivingView.COOKING && state.chapter == 3 && state.scroll == 2,
            "Back returns to exactly the tab, chapter, page and scroll it came from");
        Check.that("back".equals(SeaLivingView.click(layout, state, null, 1)), "a right click goes back too");
        for (char ch : "rice".toCharArray()) {
            SeaLivingView.typed(state, ch);
        }
        java.util.List<SeaLivingView.Entry> found = SeaLivingView.entries(state);
        Check.that(!found.isEmpty() && found.stream().anyMatch(e -> e.key().equals("item:sl_rice")), "the search finds Rice: " + found.size());
        state.query = "frostfang";
        Check.that(SeaLivingView.entries(state).stream().anyMatch(e -> e.key().equals("item:sl_frostfang_pelt"))
            && SeaLivingView.entries(state).stream().anyMatch(e -> e.key().equals("animal:frostfang")), "an animal's name finds it and its drops");
        state.query = "marine recruit";
        Check.that(SeaLivingView.entries(state).stream().anyMatch(e -> e.key().equals("outfit:marine_recruit")), "an outfit is found by its name");
        state.query = "zzzz";
        Check.that(SeaLivingView.entries(state).isEmpty(), "nothing found, the book says so");
        Check.that("acted".equals(SeaLivingView.key(layout, state, 256)) && state.query.isEmpty(), "Escape clears the search first");
        SeaLivingView.State fresh = new SeaLivingView.State();
        Check.that("close".equals(SeaLivingView.key(layout, fresh, 256)), "with nowhere to go back to, Escape closes the book");
        fresh.at("hexhaki:sl_cooked_wolf_haunch");
        Check.that("item:sl_cooked_wolf_haunch".equals(fresh.entry) && fresh.tab == SeaLivingView.COOKING
            && SeaLivingView.entries(fresh).get(fresh.cursor).key().equals(fresh.entry), "the book opens at a dish, on its own line");
        SeaLivingView.click(layout, fresh, "mark", 0);
        Check.that(fresh.marks.contains("item:sl_cooked_wolf_haunch"), "the ribbon marks the page");
        fresh.tab = SeaLivingView.MARKS;
        fresh.query = "";
        Check.that(SeaLivingView.entries(fresh).size() == 1, "the Bookmarks tab lists it");
        // the filters: the sea's animals, what can be made now and what lacks one thing, a slot of the Wardrobe; each draws clear
        SeaLivingView.State f = new SeaLivingView.State();
        f.tab = SeaLivingView.GUIDE;
        SeaLivingView.click(layout, f, "filter:1", 0);
        Check.that(SeaLivingView.entries(f).size() == 18, "the Field Guide's water filter: the 18 animals of the sea");
        f.tab = SeaLivingView.PANTRY;
        f.filter = 0;
        f.inventory = Map.of("minecraft:wheat", 4, "minecraft:wheat_seeds", 2);
        Check.that(SeaLivingView.entries(f).stream().anyMatch(e -> e.key().equals("item:sl_rice")), "with wheat and seeds, rice is ready now");
        f.inventory = Map.of("minecraft:wheat", 4);
        Check.that(SeaLivingView.entries(f).stream().noneMatch(e -> e.key().equals("item:sl_rice")), "without seeds, not");
        f.filter = 1;
        Check.that(SeaLivingView.entries(f).stream().anyMatch(e -> e.key().equals("item:sl_rice")), "rice is missing one thing");
        f.tab = SeaLivingView.WARDROBE;
        f.filter = 0;
        Check.that(SeaLivingView.entries(f).size() == 30 && SeaLivingView.entries(f).stream().allMatch(e -> e.key().endsWith("_chest")),
            "the Wardrobe's Tops: the thirty tops");
        for (int[] size : SIZES) {
            SeaLivingView.Layout fl = SeaLivingView.Layout.of(size[0], size[1]);
            for (int tab = 0; tab < SeaLivingView.TABS.length; tab++) {
                for (int k = 0; k < 5; k++) {
                    f.tab = tab;
                    f.filter = k;
                    f.chapter = tab == SeaLivingView.COOKING ? 2 : -1;
                    Lines ls = new Lines();
                    SeaLivingView.draw(ls, fl, f, -50, -50, 0.0);
                    Check.that(ls.overlap() == null && ls.outside(fl.x0(), fl.y0() - 15, fl.x1(), fl.y1()) == null,
                        SeaLivingView.TABS[tab] + " with its filter " + k + " at " + size[0] + "x" + size[1] + " reads clear: " + ls.overlap());
                }
            }
        }
        // the planner: the Marine Recruit from nothing, then with some of it held
        com.hexhaki.piece.cooking.SeaPlan.Plan p = com.hexhaki.piece.cooking.SeaPlan.outfit(
            com.hexhaki.piece.cooking.SeaBook.outfit("marine_recruit"), Map.of());
        Check.that(p.steps().get(0).recipe().output().equals("sl_marine_recruit_cloth") && p.steps().get(0).batches() == 5
            && p.steps().get(0).makes() == 15 && p.spare().get("sl_marine_recruit_cloth") == 2,
            "a whole Marine Recruit needs thirteen cloth: five batches make fifteen, two kept");
        Check.that(p.gather().get("minecraft:string") == 8 && p.gather().get("sl_cobalt_tuna_skin") == 5 && p.gather().get("sl_elk_sinew") == 1
            && p.gather().get("minecraft:leather") == 2 && p.gather().get("sl_reef_grouper_skin") == 2, "and what is still to be found: " + p.gather());
        com.hexhaki.piece.cooking.SeaPlan.Plan q = com.hexhaki.piece.cooking.SeaPlan.outfit(
            com.hexhaki.piece.cooking.SeaBook.outfit("marine_recruit"), held);
        Check.that(q.steps().get(0).batches() == 3 && q.held().get("sl_marine_recruit_cloth") == 6 && q.gather().get("minecraft:string") == 3,
            "six cloth and three string in hand: three batches, three string still to find");
        for (com.hexhaki.piece.cooking.SeaBook.Animal a : com.hexhaki.piece.cooking.SeaBook.animals()) {
            String rare = a.drops().get(4).item();
            Check.that(com.hexhaki.piece.cooking.SeaPlan.route(rare) == null && !com.hexhaki.piece.cooking.SeaBook.making(rare).isEmpty(),
                a.name() + "'s rare part: hunted or crafted, the player's choice, never both asked for");
            Check.that(a.drops().get(0).sure() && a.drops().get(2).sure() && a.drops().get(4).chance() == 25, a.name() + "'s drops' odds");
        }
    }

    /**
     * 6.5.5: the book against the world's loaded recipes: each of its 803 recipes as the game loads it (a shaped grid trimmed, a shapeless
     * one in any order) is itself, a change in any part is caught, a change is shown as loaded and a removed recipe is never planned with;
     * the "Undiscovered" filter follows the recipe book; the flagged pages read clear at every size.
     */
    static void loadedRecipes() {
        int same = 0;
        for (com.hexhaki.piece.cooking.SeaBook.Recipe r : com.hexhaki.piece.cooking.SeaBook.recipes()) {
            List<List<String>> cells = new ArrayList<>();
            int width = 0;
            if (r.shaped()) {
                String[][] g = com.hexhaki.piece.cooking.SeaBook.trimmed(r.grid());
                width = g[0].length;
                for (String[] row : g) {
                    for (String cell : row) {
                        cells.add(cell == null ? List.of() : List.of("minecraft:stick", cell));
                    }
                }
            } else {
                for (String thing : r.things()) {
                    cells.add(0, List.of(thing)); // in another order than the book's
                }
            }
            boolean itself = com.hexhaki.piece.cooking.SeaBook.matches(r, r.station(), r.output(), r.count(), r.ticks(), width, cells);
            Check.that(itself, r.id() + " as loaded is the book's own");
            same += itself ? 1 : 0;
            Check.that(!com.hexhaki.piece.cooking.SeaBook.matches(r, r.station(), r.output(), r.count() + 1, r.ticks(), width, cells),
                r.id() + ": another count is a change");
            if (r.heat()) {
                Check.that(!com.hexhaki.piece.cooking.SeaBook.matches(r, r.station(), r.output(), r.count(), r.ticks() / 2, width, cells),
                    r.id() + ": another time is a change");
            } else {
                List<List<String>> other = new ArrayList<>(cells);
                for (int k = 0; k < other.size(); k++) {
                    if (!other.get(k).isEmpty()) {
                        other.set(k, List.of("minecraft:dirt"));
                        break;
                    }
                }
                Check.that(!com.hexhaki.piece.cooking.SeaBook.matches(r, r.station(), r.output(), r.count(), r.ticks(), width, other),
                    r.id() + ": another ingredient is a change");
            }
        }
        Check.that(same == 803 + 266, "all 1069 recipes match themselves as loaded: " + same);
        // a datapack's change shown as loaded, its removal never planned with
        String furnace = "sea_living/sl_cooked_wolf_haunch_smelting";
        String campfire = "sea_living/sl_cooked_wolf_haunch_campfire_cooking";
        com.hexhaki.piece.cooking.SeaBook.Recipe two = com.hexhaki.piece.cooking.SeaBook.as(furnace, com.hexhaki.piece.cooking.SeaBook.FURNACE,
            "sl_cooked_wolf_haunch", 2, 100, 0, List.of(List.of("sl_raw_wolf_haunch")));
        com.hexhaki.piece.cooking.SeaBook.loaded(Map.of(furnace, two), Set.of(campfire), Set.of());
        List<com.hexhaki.piece.cooking.SeaBook.Recipe> ways = com.hexhaki.piece.cooking.SeaBook.making("sl_cooked_wolf_haunch");
        Check.that(ways.size() == 2 && ways.get(0).count() == 2 && ways.get(0).ticks() == 100
            && com.hexhaki.piece.cooking.SeaBook.standing(ways.get(0)) == com.hexhaki.piece.cooking.SeaBook.Standing.CHANGED
            && com.hexhaki.piece.cooking.SeaBook.standing(ways.get(1)) == com.hexhaki.piece.cooking.SeaBook.Standing.REMOVED
            && !com.hexhaki.piece.cooking.SeaBook.available(ways.get(1)), "the roast: its furnace way as loaded, its campfire way removed");
        Check.that(com.hexhaki.piece.cooking.SeaPlan.route("sl_cooked_wolf_haunch") == ways.get(0), "the plan roasts by the furnace as loaded");
        for (int[] size : SIZES) {
            SeaLivingView.Layout layout = SeaLivingView.Layout.of(size[0], size[1]);
            for (int k = 0; k < 2; k++) {
                SeaLivingView.State st = new SeaLivingView.State();
                st.open("item:sl_cooked_wolf_haunch");
                st.recipe = k;
                st.known = Set.of();
                Lines lines = new Lines();
                SeaLivingView.draw(lines, layout, st, -50, -50, 0.0);
                String why = lines.overlap();
                Check.that(why == null && lines.outside(layout.x0(), layout.y0() - 15, layout.x1(), layout.y1()) == null,
                    "the roast's " + (k == 0 ? "changed" : "removed") + " way at " + size[0] + "x" + size[1] + " reads clear: " + why);
            }
        }
        com.hexhaki.piece.cooking.SeaBook.loaded(Map.of(), Set.of(furnace, campfire), Set.of());
        Check.that(com.hexhaki.piece.cooking.SeaPlan.route("sl_cooked_wolf_haunch") == null
            && com.hexhaki.piece.cooking.SeaPlan.one("sl_cooked_wolf_haunch", Map.of()).gather().containsKey("sl_cooked_wolf_haunch"),
            "with both ways removed, the plan makes it no way and lists it to be found");
        com.hexhaki.piece.cooking.SeaBook.loaded(Map.of(), Set.of(), Set.of());
        Check.that(com.hexhaki.piece.cooking.SeaBook.overridden() == 0 && com.hexhaki.piece.cooking.SeaBook.making("sl_cooked_wolf_haunch")
            .get(0).count() == 1, "with nothing overridden, the book is the pack's again");
        // the "Undiscovered" filter: what the recipe book does not hold yet
        SeaLivingView.State u = new SeaLivingView.State();
        u.tab = SeaLivingView.COOKING;
        u.filter = 4;
        u.known = Set.of();
        int unknown = SeaLivingView.entries(u).size();
        Set<String> all = new java.util.HashSet<>();
        for (com.hexhaki.piece.cooking.SeaBook.Recipe r : com.hexhaki.piece.cooking.SeaBook.recipes()) {
            all.add(r.id());
        }
        u.known = all;
        Check.that(unknown > 300 && SeaLivingView.entries(u).isEmpty(), "Undiscovered: every dish made by a recipe while none is known ("
            + unknown + "), nothing once all are");
        u.known = Set.of(furnace);
        Check.that(SeaLivingView.entries(u).stream().noneMatch(e -> e.key().equals("item:sl_cooked_wolf_haunch")),
            "a dish with one of its ways known is discovered");
    }

    /**
     * 2.4.7: the Ships tab: every ship with its hull's size, every part, the gear (the boarding hook, the crate spear, cannonballs, bullets), the
     * figureheads and the furniture; what takes any wood takes it in the plan; a flagship's plan lists every material it takes; the tabs never lie
     * over the close button; and the book given once to everybody.
     */
    static void ships() throws Exception {
        Map<String, Integer> of = new HashMap<>();
        com.hexhaki.piece.cooking.SeaBook.ships().forEach((id, chapter) -> of.merge(chapter, 1, Integer::sum));
        Check.that(of.equals(Map.of("ships", 11, "parts", 10, "gear", 4, "figureheads", 54, "furniture", 187)), "the Ships tab's chapters: " + of);
        for (String id : com.hexhaki.piece.cooking.SeaBook.ships().keySet()) {
            Check.that(com.hexhaki.piece.cooking.SeaBook.making(id).size() == 1 && com.hexhaki.piece.cooking.SeaBook.name(id) != null, id + " is named and has its recipe");
            for (String in : com.hexhaki.piece.cooking.SeaBook.making(id).get(0).inputs()) {
                Check.that(in.startsWith("minecraft:") || com.hexhaki.piece.cooking.SeaBook.groups().containsKey(in) || com.hexhaki.piece.cooking.SeaBook.name(in) != null
                    || Seafood.of(in) != null, id + " takes " + in + ", which the book can name");
            }
        }
        for (String ship : com.hexhaki.piece.fleet.ShipTypes.IDS) {
            boolean built = com.hexhaki.piece.fleet.ShipParts.grid(com.hexhaki.piece.fleet.ShipParts.SHIP + ship) != null;
            Check.that(built == "ships".equals(com.hexhaki.piece.cooking.SeaBook.ships().get("fleet_" + ship)), "every ship that is built is in the book: " + ship);
        }
        SeaLivingView.State s = new SeaLivingView.State();
        s.at("hexhaki:fleet_crate_spear");
        Check.that(s.tab == SeaLivingView.SHIPS && "item:fleet_crate_spear".equals(s.entry) && SeaLivingView.entries(s).size() == 266, "the crate spear opens in the Ships tab");
        SeaLivingView.Layout layout = SeaLivingView.Layout.of(480, 270);
        SeaLivingView.click(layout, s, "chip:0", 0);
        Check.that(SeaLivingView.entries(s).size() == 11 && SeaLivingView.entries(s).stream().filter(e -> e.sub().equals("Flagship")).count() == 4
            && SeaLivingView.entries(s).stream().filter(e -> e.sub().equals("Brig")).count() == 4, "three small ships, four brigs, four flagships");
        for (String[] ask : new String[][] {{"boarding hook", "fleet_boarding_hook"}, {"crate spear", "fleet_crate_spear"}, {"flagship", "fleet_grand_clover"},
            {"ship kraken", "figurehead_kraken"}}) {
            s.query = ask[0];
            Check.that(SeaLivingView.entries(s).stream().anyMatch(e -> e.key().equals("item:" + ask[1])), "the search finds " + ask[1]);
        }
        // any wood does, and an item is held once
        String mast = "ship_mast";
        com.hexhaki.piece.cooking.SeaPlan.Plan p = com.hexhaki.piece.cooking.SeaPlan.one(mast, Map.of("minecraft:birch_log", 2, "#minecraft:logs", 2, "minecraft:string", 4));
        Check.that(p.gather().equals(Map.of("#minecraft:logs", 1, "minecraft:iron_ingot", 2)), "a mast with two birch logs and the string: " + p.gather());
        Check.that("Logs (any wood)".equals(Seafood.title("#minecraft:logs")), "what takes any log says so");
        Check.that(com.hexhaki.piece.cooking.SeaBook.groupOf(List.of("minecraft:spruce_planks", "minecraft:oak_planks")) != null
            && com.hexhaki.piece.cooking.SeaBook.groupOf(List.of("minecraft:oak_planks")) == null, "a cell of several planks is any planks, a cell of one is that one");
        // the whole flagship on one page
        com.hexhaki.piece.cooking.SeaPlan.Plan all = com.hexhaki.piece.cooking.SeaPlan.one("fleet_grand_clover", Map.of());
        Check.that(all.gather().get("#minecraft:logs") == 33 && all.gather().get("#minecraft:planks") == 34 && all.gather().get("minecraft:iron_ingot") == 21
            && all.gather().get("minecraft:gold_block") == 6 && all.gather().size() == 12, "what the Grand Clover takes: " + all.gather());
        SeaLivingView.State plan = new SeaLivingView.State();
        plan.at("fleet_grand_clover");
        plan.planning = true;
        SeaLivingView.draw(new Lines(), layout, plan, -50, -50, 0.0);
        for (String item : all.gather().keySet()) {
            Check.that(plan.keysForPreview().contains("name:" + item), "its plan lists " + item);
        }
        for (int[] size : SIZES) {
            SeaLivingView.Layout l = SeaLivingView.Layout.of(size[0], size[1]);
            SeaLivingView.State st = new SeaLivingView.State();
            SeaLivingView.draw(new Lines(), l, st, -50, -50, 0.0);
            int[] close = st.boxesForPreview().get(st.keysForPreview().indexOf("close"));
            for (int tab = 0; tab < SeaLivingView.TABS.length; tab++) {
                int[] box = st.boxesForPreview().get(st.keysForPreview().indexOf("tab:" + tab));
                Check.that(box[0] >= l.x0() && box[2] <= close[0], SeaLivingView.TABS[tab] + "'s tab leaves the close button free at " + size[0] + "x" + size[1]);
            }
        }
        // one each, at the start of the journey
        String server = Files.readString(Path.of("src/main/java/com/hexhaki/piece/server/SeaBookServer.java"));
        String profile = Files.readString(Path.of("src/main/java/com/hexhaki/piece/server/ProfileServer.java"));
        Check.that(server.contains("if (root.m_128471_(GIVEN)) {\n            return;") && server.indexOf("root.m_128379_(GIVEN, true)") < server.indexOf("WorkshopServer.give(player")
            && server.contains("if (ProfileServer.of(player).chosen()) {\n                give(player);") && profile.contains("SeaBookServer.give(player);"),
            "the book is given once: on setting sail, or to those already at sea as they come aboard");
    }

    /**
     * 6.5.6: a plan for any number, its shopping list, pinning it to the HUD (and its count, shown and missing-only), the server keeping
     * only a real pin, and the HUD's card at every size: inside its corner, no line over another.
     */
    static void pinnedList() throws Exception {
        com.hexhaki.piece.cooking.SeaPlan.Plan two = com.hexhaki.piece.cooking.SeaPlan.page("outfit:marine_recruit", 2, Map.of());
        com.hexhaki.piece.cooking.SeaPlan.Plan one = com.hexhaki.piece.cooking.SeaPlan.page("outfit:marine_recruit", 1, Map.of());
        // one set: 15 cloth in 5 batches of 3; two: 26 cloth in 9 batches (27), never 10: the batches are shared, not doubled
        Check.that(one.steps().get(0).batches() == 5 && two.steps().get(0).batches() == 9 && two.steps().get(0).makes() >= 26
            && two.gather().get("minecraft:string") == one.gather().get("minecraft:string") * 2 - 1,
            "two Marine Recruit sets: the cloth's batches shared, the string one short of twice: " + two.gather());
        Check.that(com.hexhaki.piece.cooking.SeaPlan.page("animal:frostfang", 1, Map.of()) == null
            && com.hexhaki.piece.cooking.SeaPlan.page(null, 1, Map.of()) == null, "an animal has no plan");
        Map<String, Integer> inv = Map.of("minecraft:dried_kelp", 4, "sl_rice", 1);
        com.hexhaki.piece.cooking.SeaPlan.Plan oni = com.hexhaki.piece.cooking.SeaPlan.page("item:sl_bluefin_loin_onigiri", 1, inv);
        List<Object[]> list = com.hexhaki.piece.cooking.SeaPlan.shopping(oni);
        boolean shortFirst = true;
        boolean seenDone = false;
        for (Object[] line : list) {
            boolean done = (Integer) line[1] >= (Integer) line[2];
            shortFirst &= !(seenDone && !done);
            seenDone |= done;
            Check.that(!line[0].equals("sl_rice") && !line[0].equals("sl_nori_sheets"), "an in-between step in hand is not shopped for: " + line[0]);
        }
        Check.that(shortFirst && list.stream().anyMatch(l -> l[0].equals("minecraft:dried_kelp") && (Integer) l[1] == 2 && (Integer) l[2] == 2)
            && list.stream().anyMatch(l -> l[0].equals("sl_raw_bluefin_loin") && (Integer) l[1] == 0 && (Integer) l[2] == 1),
            "the onigiri's list: the loin to find, the kelp in hand, what is short first");
        // the plan page's foot
        SeaLivingView.Layout layout = SeaLivingView.Layout.of(480, 270);
        SeaLivingView.State st = new SeaLivingView.State();
        st.open("outfit:marine_recruit");
        SeaLivingView.click(layout, st, "plan", 0);
        Check.that(st.planning && st.want == 1, "a plan opens for one");
        SeaLivingView.click(layout, st, "want:-", 0);
        SeaLivingView.click(layout, st, "want:+", 0);
        SeaLivingView.click(layout, st, "want:+", 0);
        Check.that(st.want == 3, "- never below one, + adds: " + st.want);
        SeaLivingView.click(layout, st, "pin", 0);
        Check.that("outfit:marine_recruit".equals(st.pin) && st.pinCount == 3 && st.pinShown, "Pin to screen pins three sets");
        SeaLivingView.click(layout, st, "pin:shown", 0);
        SeaLivingView.click(layout, st, "pin:missing", 0);
        Check.that(!st.pinShown && !st.missingOnly, "hidden, and everything listed");
        SeaLivingView.click(layout, st, "want:-", 0);
        SeaLivingView.click(layout, st, "pin", 0);
        Check.that(st.pinCount == 2 && st.pin != null, "pinned again for two");
        SeaLivingView.click(layout, st, "pin", 0);
        Check.that(st.pin == null, "Unpin");
        for (int k = 0; k < 70; k++) {
            SeaLivingView.click(layout, st, "want:+", 0);
        }
        Check.that(st.want == 16, "at most sixteen outfits at once");
        st.back();
        st.pin = "outfit:marine_recruit";
        st.pinCount = 2;
        SeaLivingView.click(layout, st, "plan", 0);
        Check.that(st.want == 2, "the pinned page's plan opens at its pinned count");
        // the server keeps only a real pin
        Check.that(com.hexhaki.piece.server.SeaBookServer.pinned("item:sl_rice*3") && com.hexhaki.piece.server.SeaBookServer.pinned("outfit:marine_recruit*64")
            && !com.hexhaki.piece.server.SeaBookServer.pinned("item:sl_rice*0") && !com.hexhaki.piece.server.SeaBookServer.pinned("item:sl_rice*65")
            && !com.hexhaki.piece.server.SeaBookServer.pinned("animal:frostfang*1") && !com.hexhaki.piece.server.SeaBookServer.pinned("item:<b>*1")
            && !com.hexhaki.piece.server.SeaBookServer.pinned("item:sl_rice"), "a pin is a dish's, a piece's or an outfit's page and 1 to 64");
        java.util.regex.Matcher protocol = java.util.regex.Pattern.compile("PROTOCOL = \"(\\d+)\"").matcher(
            src("src/main/java/com/hexhaki/piece/network/PieceNetwork.java"));
        Check.that(protocol.find() && Integer.parseInt(protocol.group(1)) >= 63, "the protocol moved on for the pinned list (63 or later)");
        // the HUD's card: in its corner, clear, at every size, for every outfit (all its lines, and missing only)
        for (int[] size : SIZES) {
            for (com.hexhaki.piece.cooking.SeaBook.Outfit o : com.hexhaki.piece.cooking.SeaBook.outfits()) {
                for (boolean missing : new boolean[] {true, false}) {
                    com.hexhaki.piece.cooking.SeaPlan.Plan plan = com.hexhaki.piece.cooking.SeaPlan.page("outfit:" + o.id(), 2,
                        Map.of("minecraft:string", 30));
                    Lines lines = new Lines();
                    int h = com.hexhaki.piece.ui.PinnedHudView.draw(lines, size[0], size[1], "outfit:" + o.id(), 2, plan, missing);
                    String why = lines.overlap();
                    Check.that(h > 0 && h < size[1] / 2 && why == null && lines.outside(4, 4, 4 + com.hexhaki.piece.ui.PinnedHudView.WIDTH, 4 + h) == null,
                        o.id() + "'s pinned list at " + size[0] + "x" + size[1] + " reads clear in its corner: " + why);
                }
            }
        }
        Check.that(com.hexhaki.piece.ui.PinnedHudView.draw(new Lines(), 480, 270, null, 1, null, true) == 0, "nothing pinned: no card");
    }

    static void galleyScreen() throws Exception {
        List<String> menu = Galley.menu(7, 9);
        for (int[] size : SIZES) {
            GalleyView.Layout layout = GalleyView.Layout.of(size[0], size[1]);
            Check.that(layout.x0() >= 0 && layout.y0() >= 0 && layout.x1() <= size[0] && layout.y1() <= size[1],
                "the menu fits a " + size[0] + "x" + size[1] + " screen");
            for (long hexes : new long[] {-1L, 0L, 70L, 1_600L, 999_999_999_999L}) {
                for (int i = 0; i < menu.size(); i++) {
                    GalleyView.State state = new GalleyView.State();
                    state.picked = i;
                    state.fill("Marta the Cook", menu, hexes);
                    for (String hover : new String[] {null, "buy:1", "buy:" + GalleyView.MANY}) {
                        Lines lines = new Lines();
                        GalleyView.draw(lines, layout, state, hover, 0.0);
                        String why = lines.overlap();
                        if (why == null) {
                            why = lines.outside(layout.x0(), layout.y0(), layout.x1(), layout.y1());
                        }
                        Check.that(why == null, "the menu at " + size[0] + "x" + size[1] + ", " + menu.get(i) + ", " + hexes
                            + " Hexes, " + hover + ": " + why);
                    }
                }
            }
        }
        GalleyView.State state = new GalleyView.State();
        state.fill("Marta the Cook", menu, 0);
        state.picked = 1;
        Check.that(!GalleyView.blocked(state, 1).isEmpty(), "with no Hexes a dish cannot be bought");
        state.fill("Marta the Cook", menu, -1);
        Check.that(GalleyView.blocked(state, GalleyView.MANY).isEmpty(), "a creative player buys anything");
        state.fill("Marta the Cook", menu, 1_600L);
        Check.that(GalleyView.blocked(state, 1).isEmpty(), "with Hexes enough, it can");
        GalleyView.Layout counter = GalleyView.Layout.of(480, 270);
        int[] pic = GalleyView.picture(counter);
        Check.that("book".equals(GalleyView.at(counter, state, (pic[0] + pic[2]) / 2.0, (pic[1] + pic[3]) / 2.0)),
            "a dish's picture at the counter opens Sea Living at that dish");
        Check.that(src("src/main/java/com/hexhaki/piece/client/cooking/GalleyScreen.java").contains("CookbookScreen.open(GalleyView.picked(this.state))"),
            "the counter's screen opens the book there");
    }

    static String src(String path) throws Exception {
        return Files.readString(Path.of(path), StandardCharsets.UTF_8);
    }

    /** The items registered, the cook in the townsfolk, the counter opened by the talk, the server checking every word. */
    static void wiring() throws Exception {
        String main = "src/main/java/com/hexhaki/piece/";
        String items = src(main + "PieceItems.java");
        Check.that(items.contains("Seafood.all()") && items.contains("new com.hexhaki.piece.cooking.SeafoodItem(food)"),
            "every food registered as an item");
        Check.that(items.contains("SEAFOOD_TAB") && items.contains("\"HexPiece Sea Living\""), "the foods have their creative tab");
        Check.that(com.hexhaki.piece.npc.CivilianRules.lookOf(com.hexhaki.piece.npc.SeaTalk.Trade.COOK) == 12, "the cooks' looks follow the first twelve");
        Check.that(com.hexhaki.piece.npc.CivilianRules.ORDINARY == 14 && com.hexhaki.piece.npc.CivilianRules.trade(13)
            == com.hexhaki.piece.npc.SeaTalk.Trade.COOK, "a man and a woman cook");
        for (int look = 12; look <= 13; look++) {
            Check.that(Files.exists(Path.of("src/main/resources/assets/hexhaki/textures/piece/npc/civilian_" + look + ".png"))
                && Files.exists(Path.of("src/main/resources/assets/hexhaki/textures/piece/npc/civilian_" + look + "_closed.png")),
                "the cook " + look + " has a skin and shut eyes");
        }
        Check.that(src(main + "server/SeaTalkServer.java").contains("GalleyServer.open(player, cook)"), "\"What's cooking?\" opens the menu");
        String server = src(main + "server/GalleyServer.java");
        Check.that(server.contains("Galley.menu(npc.seed(), Galley.day(level.m_46467_()))") && server.contains("HexServer.pay(")
            && server.contains("c.trade() == SeaTalk.Trade.COOK") && server.contains("Galley.REACH"),
            "the server finds the menu again, checks the cook and takes the Hexes itself");
        java.util.regex.Matcher protocol = java.util.regex.Pattern.compile("PROTOCOL = \"(\\d+)\"").matcher(src(main + "network/PieceNetwork.java"));
        Check.that(protocol.find() && Integer.parseInt(protocol.group(1)) >= 51, "the protocol moved on for the menu's messages (51 or later)");
        Check.that(src(main + "cooking/CookbookItem.java").contains("DistExecutor.unsafeRunWhenOn(Dist.CLIENT"), "the book opens on the client only");
        // the bookmarks and recent pages: kept by the server with the player, every key checked, back at login
        Check.that(com.hexhaki.piece.server.SeaBookServer.page("item:sl_rice") && com.hexhaki.piece.server.SeaBookServer.page("animal:frostfang")
            && !com.hexhaki.piece.server.SeaBookServer.page("item:<b>") && !com.hexhaki.piece.server.SeaBookServer.page("cmd:/op x"),
            "only the book's own pages are kept");
        String keeper = src(main + "server/SeaBookServer.java");
        Check.that(keeper.contains("ProfileServer.root(player)") && keeper.contains("PlayerLoggedInEvent") && keeper.contains("new S2CSeaBook("),
            "kept in the player's saved data (death keeps it) and sent back at login");
        String screen = src(main + "client/cooking/CookbookScreen.java");
        Check.that(screen.contains("static void close() {\n        keep();") && screen.contains("new com.hexhaki.piece.network.C2SSeaBook(")
            && screen.contains("} else if (\"mark\".equals(at) && did != null) {\n            keep();"),
            "the book hands them to the server on a bookmark's change and as it closes");
    }
}
