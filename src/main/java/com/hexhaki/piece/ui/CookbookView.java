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
package com.hexhaki.piece.ui;

import com.hexhaki.piece.cooking.Seafood;
import java.util.List;
import java.util.Map;

/**
 * 5.4.7 (the owner: "all the other foods are going to be needing a recipe and a cookbook"): the cookbook, open (pure; drawn by
 * client/cooking/CookbookScreen, previewed by tools/preview/UiPreview). A leather-bound book lying open: on the left page a chapter's
 * dishes (the owner's own pictures, a page of them at a time), on the right the dish picked, large, with how it is had (caught, cut or put
 * together on the crafting table, cooked in a furnace, smoker or campfire), its ingredients (Minecraft's own foods standing in for rice,
 * nori, lemon and the rest, each named for what it stands for; a group, "Any salmon", turning through its members), what it fills and what
 * a cook asks for it. A ribbon for each of its eleven chapters hangs from the book's right edge. An ingredient that is a dish of the book
 * opens its own page when clicked.
 */
public final class CookbookView {
    /** The book's colours: its leather, the leather's edge, the pages, their shade, the ink, faded ink, the red and the gold. */
    static final int LEATHER = 0xFF5B3A22;
    static final int LEATHER_EDGE = 0xFF3A2414;
    static final int PAGE = 0xFFF3E7CA;
    static final int PAGE_SHADE = 0xFFE3D1A9;
    static final int INK = 0xFF3B2A1A;
    static final int FADED = 0xFF7D6449;
    static final int RED = 0xFF9E3030;
    static final int GOLD = 0xFFC79E46;
    /** The ribbons' colours, one a chapter. */
    static final int[] RIBBONS = {0xFF3F6E9E, 0xFFB5523B, 0xFF3D8C6A, 0xFFC0703A, 0xFFC9A03A, 0xFF8C4A2F, 0xFF6A8C3A, 0xFFA8463F,
        0xFF6B5A9E, 0xFF2F7F8C, 0xFF7A6A52};
    /** A cell of the dish grid (GUI pixels), and the icon in it. */
    static final int CELL = 22;
    static final int ICON = 18;
    /** The most lines a recipe's ingredients take (tools/cooking_data.py: six ingredients at most, a repeat one line), the right page made to hold them. */
    static final int MOST_LINES = 6;
    /** Minecraft's own foods as the book names them: what each one stands in for. */
    static final Map<String, String> STANDS_FOR = Map.ofEntries(
        Map.entry("minecraft:wheat_seeds", "rice"), Map.entry("minecraft:dried_kelp", "nori"), Map.entry("minecraft:kelp", "greens"),
        Map.entry("minecraft:seagrass", "herbs"), Map.entry("minecraft:apple", "avocado"), Map.entry("minecraft:melon_slice", "mango"),
        Map.entry("minecraft:glow_berries", "lemon"), Map.entry("minecraft:beetroot", "tomato, chili"),
        Map.entry("minecraft:brown_mushroom", "miso, soy"), Map.entry("minecraft:honey_bottle", "a glaze"),
        Map.entry("minecraft:milk_bucket", "cream, cheese"), Map.entry("minecraft:wheat", "flour"), Map.entry("minecraft:sea_pickle", "pickles"),
        Map.entry("minecraft:sweet_berries", "a sauce"), Map.entry("minecraft:sugar", "the cure"),
        Map.entry("minecraft:pumpkin_seeds", "sesame"), Map.entry("minecraft:cocoa_beans", "curry spice"),
        Map.entry("minecraft:iron_nugget", "tin, foil"), Map.entry("minecraft:glass_bottle", "the jar"),
        Map.entry("minecraft:sunflower", "olive oil"), Map.entry("minecraft:stick", "a skewer"));
    static final String[] WAYS = {"Caught with a fishing rod", "Crafting table", "Furnace, smoker or campfire", "Smoker or campfire"};

    private CookbookView() {
    }

    /** One line of a recipe on the right page: an ingredient and how many of it go in. */
    public record Line(String ingredient, int count) {
    }

    /** A recipe's lines: its ingredients in order, a repeated one written once with how many ("Salmon ×2"). */
    public static List<Line> lines(Seafood.Food food) {
        Map<String, Integer> counts = new java.util.LinkedHashMap<>();
        for (String ingredient : food.ingredients()) {
            counts.merge(ingredient, 1, Integer::sum);
        }
        List<Line> out = new java.util.ArrayList<>();
        counts.forEach((ingredient, count) -> out.add(new Line(ingredient, count)));
        return out;
    }

    /** The screen's own state: the chapter open, its page of dishes, the dish picked (its index in the chapter). */
    public static final class State {
        public int chapter;
        public int page;
        public int picked;

        public State() {
        }

        /** Opens the book at {@code id}'s page (its chapter, the page it is on, it picked). */
        public void open(String id, Layout layout) {
            Seafood.Food food = Seafood.of(id);
            if (food == null) {
                return;
            }
            this.chapter = Math.max(0, food.chapterIndex());
            List<Seafood.Food> dishes = Seafood.chapter(food.chapter());
            this.picked = Math.max(0, dishes.indexOf(food));
            int per = layout.perPage();
            this.page = per <= 0 ? 0 : this.picked / per;
        }
    }

    /** Where the book lies: its cover {x0, y0, x1, y1}; the pages within. */
    public record Layout(int width, int height, int x0, int y0, int x1, int y1) {
        public static Layout of(int width, int height) {
            int w = Math.min(420, width - 44);
            int h = Math.min(256, height - 16);
            int x0 = (width - w) / 2 - 10;
            int y0 = (height - h) / 2;
            return new Layout(width, height, x0, y0, x0 + w, y0 + h);
        }

        int mid() {
            return (this.x0 + this.x1) / 2;
        }

        /** The left page's dish grid {x0, y0, x1, y1}. */
        int[] grid() {
            int x0 = this.x0 + 14;
            int x1 = this.mid() - 8;
            int cols = Math.max(1, (x1 - x0) / CELL);
            int gx = x0 + (x1 - x0 - cols * CELL) / 2;
            int y0 = this.y0 + 34;
            int rows = Math.max(1, (this.y1 - 30 - y0) / CELL);
            return new int[] {gx, y0, gx + cols * CELL, y0 + rows * CELL};
        }

        int cols() {
            int[] g = this.grid();
            return (g[2] - g[0]) / CELL;
        }

        int perPage() {
            int[] g = this.grid();
            return this.cols() * ((g[3] - g[1]) / CELL);
        }

        /** The right page {x0, y0, x1, y1}. */
        int[] right() {
            return new int[] {this.mid() + 10, this.y0 + 12, this.x1 - 14, this.y1 - 12};
        }

        /** Chapter {@code c}'s ribbon {x0, y0, x1, y1}, hanging from the cover's right edge. */
        int[] ribbon(int c) {
            int n = Seafood.CHAPTERS.length;
            int step = (this.y1 - this.y0 - 16) / n;
            int y = this.y0 + 8 + c * step;
            return new int[] {this.x1 - 2, y, this.x1 + 18, y + step - 2};
        }

        int[] prev() {
            return new int[] {this.x0 + 14, this.y1 - 26, this.x0 + 34, this.y1 - 12};
        }

        int[] next() {
            return new int[] {this.mid() - 28, this.y1 - 26, this.mid() - 8, this.y1 - 12};
        }

        int[] close() {
            return new int[] {this.x1 - 24, this.y0 + 4, this.x1 - 8, this.y0 + 18};
        }

        /** The right page from the top down: the dish's picture (its size), its name, the line under it, the way, the recipe's lines. */
        Flow flow() {
            int[] r = this.right();
            int height = r[3] - r[1];
            int big = height >= 200 ? 48 : height >= 176 ? 32 : 24;
            int pictureY = r[1] + (big >= 48 ? 8 : 4);
            int nameY = pictureY + big + 8;
            int subY = nameY + (big >= 48 ? 14 : 12);
            int wayY = subY + 13;
            int listY = wayY + 14;
            // the recipe's lines down to the page's foot (its two lines: a note and a cook's price)
            int step = Math.max(10, Math.min(15, (r[3] - 26 - listY) / MOST_LINES));
            return new Flow(big, pictureY, nameY, subY, wayY, listY, step);
        }

        /** Line {@code i} of the recipe on the right page {x0, y0, x1, y1}. */
        int[] ingredient(int i) {
            int[] r = this.right();
            Flow f = this.flow();
            int y = f.listY() + i * f.step();
            return new int[] {r[0], y, r[2], y + f.step()};
        }
    }

    /** Where the right page's parts stand (GUI pixels): the dish's picture's size and top, the name's, the line under it, the way's, the first recipe line's and the step between lines. */
    record Flow(int big, int pictureY, int nameY, int subY, int wayY, int listY, int step) {
        /** A recipe line's icon size. */
        int icon() {
            return Math.min(14, this.step);
        }
    }

    static boolean in(int[] r, double x, double y) {
        return x >= r[0] && x < r[2] && y >= r[1] && y < r[3];
    }

    /** What lies under the mouse: "dish:i" (in the chapter), "chapter:c", "prev", "next", "close", "ingredient:i", or null. */
    public static String at(Layout layout, State state, double x, double y) {
        if (in(layout.close(), x, y)) {
            return "close";
        }
        for (int c = 0; c < Seafood.CHAPTERS.length; c++) {
            if (in(layout.ribbon(c), x, y)) {
                return "chapter:" + c;
            }
        }
        List<Seafood.Food> dishes = Seafood.chapter(Seafood.CHAPTERS[clampChapter(state.chapter)]);
        int per = layout.perPage();
        int pages = pages(dishes.size(), per);
        if (state.page > 0 && in(layout.prev(), x, y)) {
            return "prev";
        }
        if (state.page < pages - 1 && in(layout.next(), x, y)) {
            return "next";
        }
        int[] g = layout.grid();
        if (in(g, x, y)) {
            int i = state.page * per + (int) ((y - g[1]) / CELL) * layout.cols() + (int) ((x - g[0]) / CELL);
            if (i >= state.page * per && i < Math.min(dishes.size(), (state.page + 1) * per)) {
                return "dish:" + i;
            }
        }
        Seafood.Food food = picked(state);
        if (food != null && !Seafood.CATCH.equals(food.method())) {
            for (int i = 0; i < lines(food).size(); i++) {
                if (in(layout.ingredient(i), x, y)) {
                    return "ingredient:" + i;
                }
            }
        }
        return null;
    }

    /** A click on {@code at}: true if it changed the book (a dish picked, a page or a chapter turned, an ingredient's page opened). */
    public static boolean click(Layout layout, State state, String at) {
        if (at == null) {
            return false;
        }
        if (at.startsWith("chapter:")) {
            state.chapter = clampChapter(Integer.parseInt(at.substring(8)));
            state.page = 0;
            state.picked = 0;
            return true;
        }
        if (at.startsWith("dish:")) {
            state.picked = Integer.parseInt(at.substring(5));
            return true;
        }
        if (at.equals("prev") || at.equals("next")) {
            int per = layout.perPage();
            int pages = pages(Seafood.chapter(Seafood.CHAPTERS[clampChapter(state.chapter)]).size(), per);
            state.page = Math.max(0, Math.min(pages - 1, state.page + (at.equals("next") ? 1 : -1)));
            if (state.picked / Math.max(1, per) != state.page) {
                state.picked = state.page * per;
            }
            return true;
        }
        if (at.startsWith("ingredient:")) {
            Seafood.Food food = picked(state);
            int i = Integer.parseInt(at.substring(11));
            List<Line> lines = food == null ? List.of() : lines(food);
            if (i >= 0 && i < lines.size()) {
                String ingredient = lines.get(i).ingredient();
                if (!ingredient.startsWith("#") && !ingredient.contains(":") && Seafood.of(ingredient) != null) {
                    state.open(ingredient, layout);
                    return true;
                }
            }
        }
        return false;
    }

    static int clampChapter(int c) {
        return Math.max(0, Math.min(Seafood.CHAPTERS.length - 1, c));
    }

    static int pages(int count, int per) {
        return per <= 0 ? 1 : Math.max(1, (count + per - 1) / per);
    }

    /** The dish picked, or null. */
    public static Seafood.Food picked(State state) {
        List<Seafood.Food> dishes = Seafood.chapter(Seafood.CHAPTERS[clampChapter(state.chapter)]);
        return dishes.isEmpty() ? null : dishes.get(Math.max(0, Math.min(dishes.size() - 1, state.picked)));
    }

    /** An ingredient's item id now (a group's member turning with {@code seconds}). */
    public static String shown(String ingredient, double seconds) {
        if (ingredient.startsWith("#minecraft:")) {
            return "minecraft:oak_leaves";
        }
        if (ingredient.startsWith("#")) {
            List<String> members = Seafood.group(ingredient);
            if (members.isEmpty()) {
                return "minecraft:barrier";
            }
            String m = members.get((int) Math.floor(Math.max(0.0, seconds)) % members.size());
            return m.contains(":") ? m : "hexhaki:" + m;
        }
        return ingredient.contains(":") ? ingredient : "hexhaki:" + ingredient;
    }

    /** An ingredient's name as the book writes it. */
    public static String name(String ingredient) {
        if (ingredient.startsWith("#minecraft:")) {
            return "Any leaves (a leaf)";
        }
        if (ingredient.startsWith("#")) {
            return Seafood.groupName(ingredient);
        }
        if (ingredient.startsWith("minecraft:")) {
            String base = Seafood.title(ingredient);
            String stands = STANDS_FOR.get(ingredient);
            return stands == null ? base : base + " (" + stands + ")";
        }
        return Seafood.title(ingredient);
    }

    /** How it is had, as the book writes it. */
    public static String way(Seafood.Food food) {
        return switch (food.method()) {
            case Seafood.CATCH -> WAYS[0];
            case Seafood.CRAFT -> WAYS[1];
            case Seafood.COOK -> WAYS[2];
            default -> WAYS[3];
        };
    }

    /** How often a fish bites, in words. */
    public static String catchWord(int bite) {
        return bite >= 10 ? "A common catch" : bite >= 5 ? "An uncommon catch" : bite >= 2 ? "A rare catch" : "A prize catch";
    }

    public static void draw(UiCanvas c, Layout layout, State state, String hover, double seconds) {
        int chapter = clampChapter(state.chapter);
        // the cover, its edge and the shadow it casts
        c.fill(layout.x0 + 3, layout.y0 + 4, layout.x1 + 3, layout.y1 + 4, 0x66000000);
        for (int ch = 0; ch < Seafood.CHAPTERS.length; ch++) {
            ribbon(c, layout, ch, ch == chapter, ("chapter:" + ch).equals(hover));
        }
        c.fill(layout.x0, layout.y0, layout.x1, layout.y1, LEATHER_EDGE);
        c.fill(layout.x0 + 2, layout.y0 + 2, layout.x1 - 2, layout.y1 - 2, LEATHER);
        // the pages, a little shade toward the spine, and the spine
        int mid = layout.mid();
        c.fill(layout.x0 + 7, layout.y0 + 6, mid - 1, layout.y1 - 6, PAGE);
        c.fill(mid + 1, layout.y0 + 6, layout.x1 - 7, layout.y1 - 6, PAGE);
        for (int i = 0; i < 8; i++) {
            int a = (8 - i) * 6;
            c.fill(mid - 1 - i - 1, layout.y0 + 6, mid - 1 - i, layout.y1 - 6, (a << 24) | 0x5A4020);
            c.fill(mid + 1 + i, layout.y0 + 6, mid + 2 + i, layout.y1 - 6, (a << 24) | 0x5A4020);
        }
        c.fill(mid - 1, layout.y0 + 4, mid + 1, layout.y1 - 4, LEATHER_EDGE);
        // page edges: a few lines of the pages under these
        c.fill(layout.x0 + 6, layout.y1 - 6, mid - 1, layout.y1 - 5, PAGE_SHADE);
        c.fill(mid + 1, layout.y1 - 6, layout.x1 - 6, layout.y1 - 5, PAGE_SHADE);
        drawLeft(c, layout, state, chapter, hover);
        drawRight(c, layout, state, hover, seconds);
        int[] x = layout.close();
        c.centered("x", (x[0] + x[2]) / 2, x[1] + 3, "close".equals(hover) ? RED : FADED, false);
    }

    static void ribbon(UiCanvas c, Layout layout, int ch, boolean open, boolean hover) {
        int[] r = layout.ribbon(ch);
        int colour = RIBBONS[ch % RIBBONS.length];
        int x1 = r[2] + (open ? 4 : hover ? 2 : 0);
        c.fill(r[0], r[1], x1, r[3], 0xFF000000 | darker(colour, 0.6F));
        c.fill(r[0], r[1] + 1, x1 - 1, r[3] - 1, colour);
        c.fill(r[0], r[1] + 1, x1 - 1, r[1] + 2, 0x40FFFFFF);
        List<Seafood.Food> dishes = Seafood.chapter(Seafood.CHAPTERS[ch]);
        if (!dishes.isEmpty()) {
            int size = Math.min(14, r[3] - r[1] - 4);
            c.item("hexhaki:" + dishes.get(0).id(), x1 - size - 2, (r[1] + r[3] - size) / 2, size);
        }
    }

    static int darker(int argb, float k) {
        int r = (int) (((argb >> 16) & 255) * k);
        int g = (int) (((argb >> 8) & 255) * k);
        int b = (int) ((argb & 255) * k);
        return (r << 16) | (g << 8) | b;
    }

    static void drawLeft(UiCanvas c, Layout layout, State state, int chapter, String hover) {
        String title = Seafood.CHAPTER_TITLES[chapter];
        int left = layout.x0 + 14;
        int right = layout.mid() - 8;
        c.bigCentered(title, (left + right) / 2, layout.y0 + 12, INK, false, 1.25F);
        List<Seafood.Food> dishes = Seafood.chapter(Seafood.CHAPTERS[chapter]);
        c.fill(left + 10, layout.y0 + 27, right - 10, layout.y0 + 28, GOLD);
        int[] g = layout.grid();
        int per = layout.perPage();
        int pages = pages(dishes.size(), per);
        int page = Math.max(0, Math.min(pages - 1, state.page));
        int cols = layout.cols();
        for (int i = page * per; i < Math.min(dishes.size(), (page + 1) * per); i++) {
            int k = i - page * per;
            int x = g[0] + (k % cols) * CELL;
            int y = g[1] + (k / cols) * CELL;
            boolean picked = i == state.picked;
            boolean over = ("dish:" + i).equals(hover);
            if (picked) {
                c.fill(x, y, x + CELL, y + CELL, 0xFFB8892E);
                c.fill(x + 1, y + 1, x + CELL - 1, y + CELL - 1, 0xFFF8E7B8);
            } else if (over) {
                c.fill(x + 1, y + 1, x + CELL - 1, y + CELL - 1, PAGE_SHADE);
            }
            c.item("hexhaki:" + dishes.get(i).id(), x + (CELL - ICON) / 2, y + (CELL - ICON) / 2, ICON);
        }
        // the page's foot: its turn and its number
        int footY = layout.y1 - 23;
        if (page > 0) {
            int[] p = layout.prev();
            c.text("<", p[0] + 6, footY, "prev".equals(hover) ? RED : INK, false);
        }
        if (page < pages - 1) {
            int[] n = layout.next();
            c.text(">", n[2] - 12, footY, "next".equals(hover) ? RED : INK, false);
        }
        String foot = dishes.size() + (dishes.size() == 1 ? " dish" : " dishes") + (pages > 1 ? "  ·  page " + (page + 1) + " of " + pages : "");
        int room = layout.next()[0] - layout.prev()[2] - 4;
        if (c.width(foot) > room) {
            foot = pages > 1 ? "page " + (page + 1) + " of " + pages : foot;
        }
        if (c.width(foot) > room) {
            foot = pages > 1 ? (page + 1) + " / " + pages : dishes.size() + "";
        }
        c.centered(foot, (left + right) / 2, footY, FADED, false);
    }

    static void drawRight(UiCanvas c, Layout layout, State state, String hover, double seconds) {
        Seafood.Food food = picked(state);
        int[] r = layout.right();
        int cx = (r[0] + r[2]) / 2;
        if (food == null) {
            return;
        }
        // the dish, large, on a plate of light
        CookbookView.Flow f = layout.flow();
        int big = f.big();
        c.fill(cx - big / 2 - 4, f.pictureY() - 4, cx + big / 2 + 4, f.pictureY() + big + 4, 0x30C79E46);
        c.item("hexhaki:" + food.id(), cx - big / 2, f.pictureY(), big);
        String name = Seafood.title(food.id());
        int width = r[2] - r[0];
        if (big >= 48 && c.width(name) * 1.2F <= width) {
            c.bigCentered(name, cx, f.nameY(), INK, false, 1.2F);
        } else {
            c.centered(c.fit(name, width), cx, f.nameY() + 1, INK, false);
        }
        String fills = "fills " + food.hunger() + " hunger";
        String sub = Seafood.CHAPTER_TITLES[Math.max(0, food.chapterIndex())] + "  ·  " + fills;
        c.centered(c.width(sub) <= width - 8 ? sub : c.fit("F" + fills.substring(1), width), cx, f.subY(), FADED, false);
        // the way and what goes in
        int y = f.wayY();
        c.fill(r[0] + 6, y - 3, r[2] - 6, y - 2, GOLD);
        String way = way(food) + (food.count() > 1 && !Seafood.CATCH.equals(food.method()) ? "  ·  makes " + food.count() : "");
        c.text(c.fit(way, width), r[0], y + 1, RED, false);
        int icon = f.icon();
        int textDown = (icon - 8) / 2;
        if (Seafood.CATCH.equals(food.method())) {
            int[] line = layout.ingredient(0);
            c.item("minecraft:fishing_rod", line[0], line[1], icon);
            c.text(c.fit(catchWord(food.bite()), width - icon - 4), line[0] + icon + 4, line[1] + textDown, INK, false);
            c.text(c.fit("in any water", width - icon - 4), line[0] + icon + 4, line[1] + textDown + 11, FADED, false);
        } else {
            List<Line> lines = lines(food);
            for (int i = 0; i < lines.size(); i++) {
                Line l = lines.get(i);
                String ingredient = l.ingredient();
                int[] line = layout.ingredient(i);
                boolean ours = !ingredient.startsWith("#") && !ingredient.contains(":");
                boolean over = ("ingredient:" + i).equals(hover) && ours;
                if (over) {
                    c.fill(line[0] - 2, line[1] - 1, line[2], line[3] - 1, PAGE_SHADE);
                }
                c.item(shown(ingredient, seconds + i * 0.37), line[0], line[1], icon);
                String many = l.count() > 1 ? "\u00d7" + l.count() : "";
                int manyWidth = many.isEmpty() ? 0 : c.width(many) + 4;
                String text = c.fit(name(ingredient), line[2] - line[0] - icon - 4 - manyWidth);
                c.text(text, line[0] + icon + 4, line[1] + textDown, over ? RED : ours ? 0xFF2C4F7A : INK, false);
                if (!many.isEmpty()) {
                    c.text(many, line[0] + icon + 4 + c.width(text) + 4, line[1] + textDown, RED, false);
                }
            }
        }
        // its notes and a cook's price, at the page's foot
        int foot = r[3] - 12;
        StringBuilder notes = new StringBuilder();
        if (food.poison()) {
            notes.append("Poisonous raw");
        }
        if (food.snack()) {
            notes.append(notes.length() > 0 ? "  ·  " : "").append("Eaten quickly");
        }
        if (food.bowl()) {
            notes.append(notes.length() > 0 ? "  ·  " : "").append("The bowl comes back");
        }
        if (notes.length() > 0) {
            c.centered(c.fit(notes.toString(), r[2] - r[0]), cx, foot - 12, food.poison() ? RED : FADED, false);
        }
        c.centered(price(c, food, r[2] - r[0]), cx, foot, FADED, false);
    }

    /** What a cook asks, as long as the page has room for ("A cook sells 4 for 1 emerald", "Cooks: 4 for 1 emerald", "4 for 1 emerald"). */
    static String price(UiCanvas c, Seafood.Food food, int room) {
        String emeralds = food.cost() + (food.cost() == 1 ? " emerald" : " emeralds");
        String[] ways = {
            "A cook sells " + (food.lot() > 1 ? food.lot() + " for " : "it for ") + emeralds,
            "Cooks: " + (food.lot() > 1 ? food.lot() + " for " : "") + emeralds,
            (food.lot() > 1 ? food.lot() + " for " : "") + emeralds};
        for (String way : ways) {
            if (c.width(way) <= room) {
                return way;
            }
        }
        return c.fit(ways[2], room);
    }
}
