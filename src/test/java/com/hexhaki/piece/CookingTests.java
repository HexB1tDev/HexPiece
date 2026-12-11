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
import com.hexhaki.piece.ui.CookbookView;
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
    static final Set<String> FLAGS = Set.of("poison", "snack", "bowl");

    private CookingTests() {
    }

    public static void main(String[] args) throws Exception {
        table();
        ingredients();
        jar();
        conflicts();
        fishing();
        galley();
        cookbookScreen();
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
            if (part.matches(".*hexpiece-[0-9.]+\\.jar")) {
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
        Check.that(all.size() == 500, "the owner's 500 foods (was " + all.size() + ")");
        Set<String> ids = new HashSet<>();
        int catches = 0;
        for (Seafood.Food f : all) {
            Check.that(ids.add(f.id()), f.id() + " once");
            Check.that(f.id().matches("[a-z0-9_]+"), f.id() + " is a plain id");
            Check.that(f.chapterIndex() >= 0, f.id() + " in a chapter of the cookbook");
            Check.that(METHODS.contains(f.method()), f.id() + " is caught, crafted, cooked or smoked");
            Check.that(f.hunger() >= 1 && f.hunger() <= 20 && f.saturation() > 0 && f.saturation() <= 2.0F, f.id() + " fills sensibly");
            Check.that(f.cost() >= 1 && f.lot() >= 1, f.id() + " has a cook's price");
            Check.that(FLAGS.containsAll(f.flags()), f.id() + "'s notes are known");
            if (Seafood.CATCH.equals(f.method())) {
                catches++;
                Check.that(f.ingredients().isEmpty() && f.bite() >= 1, f.id() + " bites on a line and needs nothing");
                Check.that("whole_fish".equals(f.chapter()), f.id() + ", a catch, opens the cookbook");
            } else {
                Check.that(f.bite() == 0, f.id() + " never bites on a line");
                Check.that(!f.ingredients().isEmpty() && f.ingredients().size() <= 6, f.id() + " takes one to six things");
                Check.that(f.count() >= 1 && f.count() <= 8, f.id() + " makes one to eight");
            }
            if (Seafood.COOK.equals(f.method()) || Seafood.SMOKE.equals(f.method())) {
                Check.that(f.ingredients().size() == 1 && !f.ingredients().get(0).startsWith("#minecraft:"), f.id() + " cooks from one thing");
            }
        }
        Check.that(catches == 46, "46 fish bite on a fishing line (was " + catches + ")");
        Set<String> poison = new HashSet<>();
        for (Seafood.Food f : all) {
            if (f.poison()) {
                poison.add(f.id());
            }
        }
        Check.that(poison.equals(Set.of("pufferfish", "spotted_pufferfish", "lionfish")), "only the raw pufferfish and lionfish poison");
        int order = -1;
        for (Seafood.Food f : all) {
            Check.that(f.chapterIndex() >= order, "the table runs in the cookbook's chapter order");
            order = f.chapterIndex();
        }
        for (String chapter : Seafood.CHAPTERS) {
            Check.that(!Seafood.chapter(chapter).isEmpty(), "the chapter " + chapter + " has dishes");
        }
        Check.that(Seafood.CHAPTERS.length == Seafood.CHAPTER_TITLES.length && Seafood.CHAPTERS.length == 11, "eleven chapters, each titled");
        Check.that("Fish and Chips with Tartar Sauce".equals(Seafood.title("fish_and_chips_with_tartar_sauce")),
            "names as Minecraft writes its own (\"Carrot on a Stick\")");
    }

    /** Every ingredient is a food of the book, a group of them, or one of Minecraft's items or tags; no dish takes itself. */
    static void ingredients() {
        for (Seafood.Food f : Seafood.all()) {
            for (String i : f.ingredients()) {
                Check.that(!i.equals(f.id()), f.id() + " never takes itself");
                if (i.startsWith("#minecraft:")) {
                    continue;
                }
                if (i.startsWith("#")) {
                    List<String> members = Seafood.group(i);
                    Check.that(members.size() >= 2, f.id() + "'s group " + i + " has members");
                    Check.that(!Seafood.groupName(i).isEmpty(), i + " is named in the cookbook");
                    for (String m : members) {
                        Check.that(m.startsWith("minecraft:") || Seafood.of(m) != null, i + "'s " + m + " is a food");
                        Check.that(!m.equals(f.id()), f.id() + " is not in its own group " + i);
                    }
                } else if (!i.startsWith("minecraft:")) {
                    Check.that(Seafood.of(i) != null, f.id() + "'s " + i + " is a food of the book");
                }
            }
        }
    }

    /** The jar has every food's icon, model, name and recipes as the table says. */
    static void jar() throws Exception {
        String lang = built("assets/hexhaki/lang/en_us.json");
        for (Seafood.Food f : Seafood.all()) {
            String id = f.id();
            Check.that(has("/assets/hexhaki/textures/item/seafood/" + id + ".png"), id + " has its icon (the owner's own)");
            String model = resource("/assets/hexhaki/models/item/" + id + ".json");
            Check.that(model.contains("\"hexhaki:item/seafood/" + id + "\""), id + "'s model shows its icon");
            Check.that(lang.contains("\"item.hexhaki." + id + "\": \"" + Seafood.title(id) + "\""), id + " named " + Seafood.title(id));
            String base = "/data/hexhaki/recipes/seafood/" + id;
            switch (f.method()) {
                case Seafood.CRAFT -> {
                    String r = resource(base + ".json");
                    Check.that(r.contains("\"minecraft:crafting_shapeless\""), id + " is put together on the crafting table");
                    Check.that(f.count() == 1 ? !r.contains("\"count\"") || r.contains("\"count\": 1") : r.contains("\"count\": " + f.count()),
                        id + " makes " + f.count());
                    Check.that(r.contains("\"hexhaki:" + id + "\""), id + "'s recipe makes it");
                }
                case Seafood.COOK -> {
                    Check.that(resource(base + ".json").contains("\"minecraft:smelting\""), id + " in a furnace");
                    Check.that(resource(base + "_smoking.json").contains("\"minecraft:smoking\""), id + " in a smoker");
                    Check.that(resource(base + "_campfire.json").contains("\"minecraft:campfire_cooking\""), id + " on a campfire");
                }
                case Seafood.SMOKE -> {
                    Check.that(!has(base + ".json"), id + " never in a furnace");
                    Check.that(resource(base + "_smoking.json").contains("\"minecraft:smoking\""), id + " in a smoker");
                    Check.that(resource(base + "_campfire.json").contains("\"minecraft:campfire_cooking\""), id + " on a campfire");
                }
                default -> Check.that(!has(base + ".json"), id + ", a catch, has no recipe");
            }
        }
        Check.that(resource("/data/hexhaki/recipes/seafood/cookbook.json").contains("\"hexhaki:cookbook\""), "the cookbook is made");
        Check.that(resource("/assets/hexhaki/models/item/cookbook.json").contains("hexhaki:item/cookbook") && has(
            "/assets/hexhaki/textures/item/cookbook.png"), "the cookbook has its icon");
        Check.that(lang.contains("\"hexhaki.cooking.chapter.sushi\""), "the chapters named");
    }

    /** Whether a crafting table could take one set of things for both recipes: a perfect matching of ingredients that share an item. */
    static boolean clash(List<Set<String>> a, List<Set<String>> b) {
        if (a.size() != b.size()) {
            return false;
        }
        int[] matchB = new int[b.size()];
        java.util.Arrays.fill(matchB, -1);
        for (int i = 0; i < a.size(); i++) {
            if (!augment(i, a, b, matchB, new boolean[b.size()])) {
                return false;
            }
        }
        return true;
    }

    static boolean augment(int i, List<Set<String>> a, List<Set<String>> b, int[] matchB, boolean[] seen) {
        for (int j = 0; j < b.size(); j++) {
            if (seen[j] || java.util.Collections.disjoint(a.get(i), b.get(j))) {
                continue;
            }
            seen[j] = true;
            if (matchB[j] < 0 || augment(matchB[j], a, b, matchB, seen)) {
                matchB[j] = i;
                return true;
            }
        }
        return false;
    }

    static Set<String> items(String ingredient) {
        if (ingredient.startsWith("#minecraft:")) {
            return Set.of(ingredient);
        }
        if (ingredient.startsWith("#")) {
            return new HashSet<>(Seafood.group(ingredient));
        }
        return Set.of(ingredient);
    }

    static void conflicts() {
        List<Seafood.Food> crafted = new ArrayList<>();
        Map<Seafood.Food, List<Set<String>>> sets = new HashMap<>();
        for (Seafood.Food f : Seafood.all()) {
            if (Seafood.CRAFT.equals(f.method())) {
                crafted.add(f);
                List<Set<String>> s = new ArrayList<>();
                for (String i : f.ingredients()) {
                    s.add(items(i));
                }
                sets.put(f, s);
            }
        }
        // the cookbook's own: a book and any fish
        List<Set<String>> book = List.of(Set.of("minecraft:book"), items("#fish"));
        int pairs = 0;
        for (int i = 0; i < crafted.size(); i++) {
            Seafood.Food a = crafted.get(i);
            Check.that(!clash(sets.get(a), book), a.id() + " is never taken for the cookbook");
            for (int j = i + 1; j < crafted.size(); j++) {
                Seafood.Food b = crafted.get(j);
                if (clash(sets.get(a), sets.get(b))) {
                    Check.that(false, a.id() + " and " + b.id() + " could be made from the same things");
                }
                pairs++;
            }
        }
        Check.that(pairs > 80000, "every pair of the crafted dishes compared (" + pairs + ")");
    }

    /** Minecraft's own fish table kept (cod, salmon, tropical fish, pufferfish as vanilla weighs them) and the owner's 46 beside it. */
    static void fishing() throws Exception {
        String table = resource("/data/minecraft/loot_tables/gameplay/fishing/fish.json");
        String flat = table.replaceAll("\\s+", "");
        for (String[] vanilla : new String[][] {{"cod", "60"}, {"salmon", "25"}, {"tropical_fish", "2"}, {"pufferfish", "13"}}) {
            Check.that(flat.contains("\"name\":\"minecraft:" + vanilla[0] + "\"") && flat.contains("\"weight\":" + vanilla[1]),
                "Minecraft's " + vanilla[0] + " still bites (" + vanilla[1] + ")");
        }
        for (Seafood.Food f : Seafood.all()) {
            if (Seafood.CATCH.equals(f.method())) {
                Check.that(flat.contains("\"name\":\"hexhaki:" + f.id() + "\",\"weight\":" + f.bite()) || flat.contains(
                    "\"weight\":" + f.bite() + ",\"name\":\"hexhaki:" + f.id() + "\"") || flat.contains("\"hexhaki:" + f.id() + "\""),
                    f.id() + " bites on a fishing line");
            }
        }
    }

    static void galley() {
        List<String> menu = Galley.menu(42, 3);
        Check.that(menu.get(0).equals(Galley.COOKBOOK), "the cookbook is first on every menu");
        Check.that(menu.size() == 21, "a day's menu: the cookbook and twenty dishes (was " + menu.size() + ")");
        Check.that(new HashSet<>(menu).size() == menu.size(), "no dish twice on a menu");
        Check.that(menu.equals(Galley.menu(42, 3)), "the same cook on the same day: the same menu (the server finds it again)");
        Check.that(!menu.equals(Galley.menu(42, 4)) && !menu.equals(Galley.menu(43, 3)), "another day, another cook: another menu");
        Set<String> chapters = new HashSet<>();
        for (String id : menu.subList(1, menu.size())) {
            Check.that(Seafood.of(id) != null && Galley.price(id) != null, id + " is a food with a price");
            chapters.add(Seafood.of(id).chapter());
        }
        Check.that(chapters.size() == 11, "a menu has something of every chapter");
        Check.that(java.util.Arrays.equals(Galley.price(Galley.COOKBOOK), new int[] {Galley.COOKBOOK_COST, 1}), "the cookbook: 3 emeralds");
        Check.that(Galley.price("no_such_dish") == null, "nothing else is sold");
        Check.that(Galley.times(Galley.COOKBOOK, 5) == 1 && Galley.times("salmon", 50) == Galley.MOST_TIMES
            && Galley.times("salmon", -3) == 1, "one cookbook at a time; at most eight lots at a word");
        Check.that(Galley.day(23999) == 0 && Galley.day(24000) == 1, "a day is 24000 ticks");
        Check.that(Galley.receipt("salmon_nigiri", 4, 1).equals("4 Salmon Nigiri: 1 emerald") || Seafood.of("salmon_nigiri") == null,
            "the receipt names what was bought");
        Check.that(Galley.receipt(Galley.COOKBOOK, 1, 0).equals("Cookbook: on the house"), "a creative player's: on the house");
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

    static void cookbookScreen() {
        for (Seafood.Food f : Seafood.all()) {
            Check.that(CookbookView.lines(f).size() <= 6, f.id() + "'s recipe fits the page's six lines");
        }
        for (int[] size : SIZES) {
            CookbookView.Layout layout = CookbookView.Layout.of(size[0], size[1]);
            Check.that(layout.x0() >= 0 && layout.y0() >= 0 && layout.y1() <= size[1] && layout.x1() + 22 <= size[0],
                "the book and its ribbons fit a " + size[0] + "x" + size[1] + " screen");
            int bad = 0;
            String first = null;
            for (Seafood.Food f : Seafood.all()) {
                CookbookView.State state = new CookbookView.State();
                state.open(f.id(), layout);
                Check.that(CookbookView.picked(state) == f, f.id() + " opens at its own page");
                Lines lines = new Lines();
                CookbookView.draw(lines, layout, state, null, 0.0);
                String why = lines.overlap();
                if (why == null) {
                    why = lines.outside(layout.x0(), layout.y0(), layout.x1(), layout.y1());
                }
                if (why != null) {
                    bad++;
                    first = first == null ? f.id() + ": " + why : first;
                }
            }
            Check.that(bad == 0, "at " + size[0] + "x" + size[1] + " every page reads clear (" + bad + " not; first " + first + ")");
        }
        // a click on a dish picks it; on a ribbon opens its chapter; an ingredient of the book opens its page
        CookbookView.Layout layout = CookbookView.Layout.of(480, 270);
        CookbookView.State state = new CookbookView.State();
        Check.that(CookbookView.click(layout, state, "chapter:2") && state.chapter == 2 && state.page == 0, "a ribbon opens its chapter");
        Check.that(CookbookView.click(layout, state, "dish:3") && state.picked == 3, "a dish clicked is picked");
        Seafood.Food steak = Seafood.of("salmon_steak");
        if (steak != null) {
            state.open("salmon_steak", layout);
            Check.that(CookbookView.picked(state) == steak, "the cookbook opens at a dish");
        }
    }

    static void galleyScreen() {
        List<String> menu = Galley.menu(7, 9);
        for (int[] size : SIZES) {
            GalleyView.Layout layout = GalleyView.Layout.of(size[0], size[1]);
            Check.that(layout.x0() >= 0 && layout.y0() >= 0 && layout.x1() <= size[0] && layout.y1() <= size[1],
                "the menu fits a " + size[0] + "x" + size[1] + " screen");
            for (int emeralds : new int[] {-1, 0, 3, 64}) {
                for (int i = 0; i < menu.size(); i++) {
                    GalleyView.State state = new GalleyView.State();
                    state.picked = i;
                    state.fill("Marta the Cook", menu, emeralds);
                    for (String hover : new String[] {null, "buy:1", "buy:" + GalleyView.MANY}) {
                        Lines lines = new Lines();
                        GalleyView.draw(lines, layout, state, hover, 0.0);
                        String why = lines.overlap();
                        if (why == null) {
                            why = lines.outside(layout.x0(), layout.y0(), layout.x1(), layout.y1());
                        }
                        Check.that(why == null, "the menu at " + size[0] + "x" + size[1] + ", " + menu.get(i) + ", " + emeralds
                            + " emeralds, " + hover + ": " + why);
                    }
                }
            }
        }
        GalleyView.State state = new GalleyView.State();
        state.fill("Marta the Cook", menu, 0);
        state.picked = 1;
        Check.that(!GalleyView.blocked(state, 1).isEmpty(), "with no emeralds a dish cannot be bought");
        state.fill("Marta the Cook", menu, -1);
        Check.that(GalleyView.blocked(state, GalleyView.MANY).isEmpty(), "a creative player buys anything");
        state.fill("Marta the Cook", menu, 64);
        Check.that(GalleyView.blocked(state, 1).isEmpty(), "with emeralds enough, it can");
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
        Check.that(items.contains("SEAFOOD_TAB") && items.contains("\"HexPiece Seafood\""), "the foods have their creative tab");
        Check.that(com.hexhaki.piece.npc.CivilianRules.lookOf(com.hexhaki.piece.npc.SeaTalk.Trade.COOK) == 12, "the cooks' looks follow the first twelve");
        Check.that(com.hexhaki.piece.npc.CivilianRules.LOOKS.length == 14 && com.hexhaki.piece.npc.CivilianRules.trade(13)
            == com.hexhaki.piece.npc.SeaTalk.Trade.COOK, "a man and a woman cook");
        for (int look = 12; look <= 13; look++) {
            Check.that(Files.exists(Path.of("src/main/resources/assets/hexhaki/textures/piece/npc/civilian_" + look + ".png"))
                && Files.exists(Path.of("src/main/resources/assets/hexhaki/textures/piece/npc/civilian_" + look + "_closed.png")),
                "the cook " + look + " has a skin and shut eyes");
        }
        Check.that(src(main + "server/SeaTalkServer.java").contains("GalleyServer.open(player, cook)"), "\"What's cooking?\" opens the menu");
        String server = src(main + "server/GalleyServer.java");
        Check.that(server.contains("Galley.menu(npc.seed(), Galley.day(level.m_46467_()))") && server.contains("ShipyardServer.pay(")
            && server.contains("c.trade() == SeaTalk.Trade.COOK") && server.contains("Galley.REACH"),
            "the server finds the menu again, checks the cook and takes the emeralds itself");
        java.util.regex.Matcher protocol = java.util.regex.Pattern.compile("PROTOCOL = \"(\\d+)\"").matcher(src(main + "network/PieceNetwork.java"));
        Check.that(protocol.find() && Integer.parseInt(protocol.group(1)) >= 51, "the protocol moved on for the menu's messages (51 or later)");
        Check.that(src(main + "cooking/CookbookItem.java").contains("DistExecutor.unsafeRunWhenOn(Dist.CLIENT"), "the book opens on the client only");
    }
}
