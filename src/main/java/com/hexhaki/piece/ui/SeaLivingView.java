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

import com.hexhaki.piece.cooking.SeaBook;
import com.hexhaki.piece.cooking.SeaPlan;
import com.hexhaki.piece.cooking.Seafood;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Sea Living, the book open (pure; drawn by client/cooking/CookbookScreen, previewed by tools/preview/UiPreview): a dark teal captain's
 * journal with a gold compass clasp, lying open on warm ivory pages, its cloth tabs along the top: the Field Guide (the 41 animals of the
 * wild: temper, where they live, their five drops with their counts and chances), the Pantry, Cooking (its chapters: Harvest, Cooked,
 * Smoked, Galley, House Specials, Captain's Table), Tailoring (the animals' materials, the cloths and insignia), the Wardrobe (the Grand
 * Fleet's 30 outfits, each on one spread: its cloth, insignia, top, legwear and footwear with their grids) and Bookmarks. A search field
 * over the left page searches the whole book (names, ids, animals, ingredients, stations, outfits). On a wide screen the left page lists,
 * the right shows the page picked; on a small one a single page does both, a page at a time.
 * <p>
 * Every item, animal and outfit on a page opens its own page when clicked; Back (the button, a right click, Escape) returns to exactly the
 * tab, chapter, search, page picked and scroll it came from. A recipe shows its real grid (the shape as it must be laid, or "any order"),
 * or its heat (the station and its time) for the furnace, the campfire and the smoker, each way to make it a tab of its own, and beside
 * it what the player holds against what it takes. A plan (the planner, cooking/SeaPlan) lays out every step from what is held to the
 * finished dish or outfit, the batches rounded up and the leftovers kept, and what is still to be found with where it comes from.
 */
public final class SeaLivingView {
    /** The journal's colours: the teal cover and its edge, the gold, the ivory pages and their shade, the ink, faded ink, red, green. */
    static final int COVER = 0xFF1D4A4C;
    static final int COVER_EDGE = 0xFF0F2C2E;
    static final int COVER_LIGHT = 0xFF2A6265;
    static final int GOLD = 0xFFC9A44A;
    static final int GOLD_DARK = 0xFF8A6A26;
    static final int PAPER = 0xFFF4EDDC;
    static final int PAPER_SHADE = 0xFFE6DBC2;
    static final int PAPER_LINE = 0xFFD8CBAE;
    static final int INK = 0xFF2A2620;
    static final int FADED = 0xFF746A57;
    static final int RED = 0xFF9A3A2C;
    static final int GREEN = 0xFF3E7A3A;
    static final int HOVER = 0x33C9A44A;
    /** The tabs, their short names for a small screen, and their cloths' colours. */
    public static final String[] TABS = {"Field Guide", "Pantry", "Cooking", "Tailoring", "Wardrobe", "Ships", "Bookmarks"};
    static final String[] SHORT = {"Guide", "Pantry", "Cook", "Tailor", "Wear", "Ships", "Marks"};
    static final int[] CLOTHS = {0xFF3F6B45, 0xFFA8742E, 0xFF9A4632, 0xFF4A4E86, 0xFF7A3550, 0xFF2F6285, 0xFF8A7A3A};
    public static final int GUIDE = 0;
    public static final int PANTRY = 1;
    public static final int COOKING = 2;
    public static final int TAILORING = 3;
    public static final int WARDROBE = 4;
    public static final int SHIPS = 5;
    public static final int MARKS = 6;
    /** The Cooking tab's chapters (the cookbook's own navigation), the Tailoring tab's two and the Ships tab's. */
    static final String[] COOK_CHAPTERS = {"harvest", "cooked", "smoked", "galley", "house_specials", "captains_table"};
    static final String[] COOK_TITLES = {"Harvest", "Cooked", "Smoked", "Galley", "House", "Captain's"};
    static final String[] TAILOR_CHAPTERS = {"materials", "tailoring"};
    static final String[] TAILOR_TITLES = {"From animals", "Cloth & insignia"};
    static final String[] SHIP_CHAPTERS = {"ships", "parts", "gear", "figureheads", "furniture"};
    static final String[] SHIP_TITLES = {"Ships", "Parts", "Gear", "Figureheads", "Furniture"};
    /** A row of the left page's list. */
    static final int ROW = 20;
    /** Each tab's filters (Bookmarks has none): the Field Guide's land or water, the kitchen's and tailor's, the Wardrobe's pieces. */
    static final String[][] FILTERS = {{"Land", "Water"}, {"Ready now", "Missing one", "Vanilla only", "Undiscovered"},
        {"Ready now", "Missing one", "Smoked", "Vanilla only", "Undiscovered"}, {"Ready now", "Missing one", "Undiscovered"},
        {"Tops", "Legwear", "Footwear"}, {"Ready now", "Missing one"}, {}};

    private SeaLivingView() {
    }

    /** A line of the list: what it opens ("animal:id", "item:id", "outfit:id"), its icon, name and the line under it. */
    public record Entry(String key, String icon, String name, String sub) {
    }

    /** The book's own state: its tab and chapter, the search, the page picked, the list's scroll and cursor, the way back, bookmarks. */
    public static final class State {
        public int tab;
        public int chapter = -1;
        public String query = "";
        public String entry;
        public int scroll;
        public int cursor = -1;
        /** The tab's filter on (an index into its filters), or -1. */
        public int filter = -1;
        /** The way to make the page's item shown (one of its recipes), and whether the page shows its plan. */
        public int recipe;
        public boolean planning;
        /** What the player holds (item: how many; ours bare, Minecraft's whole), kept up to date by the screen. */
        public Map<String, Integer> inventory = Map.of();
        /** The book's recipes already in the player's recipe book (their ids), kept up to date by the screen; null where unknown. */
        public java.util.Set<String> known;
        /** How many the plan page plans for (dishes, pieces or whole outfits). */
        public int want = 1;
        /** The page pinned to the HUD as a shopping list ("item:..." or "outfit:..."; null: none) and how many; kept by the server. */
        public String pin;
        public int pinCount = 1;
        /** The pinned list shown on the HUD, and only what is still missing on it; kept by the screen with the book's settings. */
        public boolean pinShown = true;
        public boolean missingOnly = true;
        public final ArrayDeque<Object[]> history = new ArrayDeque<>();
        public final LinkedHashSet<String> marks = new LinkedHashSet<>();
        public final ArrayDeque<String> recent = new ArrayDeque<>();
        /** Whether the screen draws the animal itself on its page's plate (the game; the preview tool draws its spawn egg). */
        public boolean live;
        /** The animal page's plate this frame ({x0, y0, x1, y1}), or null: where the screen draws the animal. */
        public int[] plate;
        /** The quiet paper sound on each page turned, and the short page turn drawn (off: reduced motion); the screen keeps both. */
        public boolean sound = true;
        public boolean motion = true;
        /** Set by a frame that turned a page or a tab: the screen plays the paper sound for it and clears it. */
        public boolean chime;
        /** When the shown page last turned (the frame's seconds; negative: no turn under way), and what was shown. */
        public double turnedAt = -1.0;
        String shown;
        int shownTab = -1;
        /** The last frame's clickable regions ({x0, y0, x1, y1} and what each does), for the mouse. */
        final List<int[]> boxes = new ArrayList<>();
        final List<String> keys = new ArrayList<>();

        public State() {
        }

        /** The last frame's regions, for the preview tool to put its mouse on one. */
        public List<int[]> boxesForPreview() {
            return this.boxes;
        }

        public List<String> keysForPreview() {
            return this.keys;
        }

        Object[] snapshot() {
            return new Object[] {this.tab, this.chapter, this.query, this.entry, this.scroll, this.cursor, this.recipe, this.planning,
                this.filter};
        }

        void restore(Object[] s) {
            this.tab = (Integer) s[0];
            this.chapter = (Integer) s[1];
            this.query = (String) s[2];
            this.entry = (String) s[3];
            this.scroll = (Integer) s[4];
            this.cursor = (Integer) s[5];
            this.recipe = (Integer) s[6];
            this.planning = (Boolean) s[7];
            this.filter = (Integer) s[8];
        }

        /** Opens a page ("animal:...", "item:...", "outfit:..."), the way back kept. */
        public void open(String key) {
            if (key == null || key.equals(this.entry) && !this.planning) {
                return;
            }
            this.history.push(this.snapshot());
            while (this.history.size() > 64) {
                this.history.removeLast();
            }
            this.entry = key;
            this.recipe = 0;
            this.planning = false;
            this.recent.remove(key);
            this.recent.push(key);
            while (this.recent.size() > 12) {
                this.recent.removeLast();
            }
        }

        /** Opens the book at {@code id} (an item of the book, ours bare or hexhaki:..., or Minecraft's), from its own tab. */
        public void at(String id) {
            String k = SeaBook.key(id);
            Seafood.Food f = Seafood.of(k);
            this.tab = f != null ? tabOf(f.chapter()) : SeaBook.ships().containsKey(k) ? SHIPS : SeaBook.outfitOf(k) != null ? WARDROBE : COOKING;
            this.chapter = -1;
            this.query = "";
            this.history.clear();
            this.entry = "item:" + k;
            this.recipe = 0;
            this.planning = false;
            List<Entry> list = entries(this);
            for (int i = 0; i < list.size(); i++) {
                if (list.get(i).key().equals(this.entry)) {
                    this.cursor = i;
                    this.scroll = i;
                }
            }
        }

        /** Back to where the last page was opened from; false when there is nowhere to go back to. */
        public boolean back() {
            if (this.planning) {
                this.planning = false;
                return true;
            }
            if (this.history.isEmpty()) {
                return false;
            }
            this.restore(this.history.pop());
            return true;
        }
    }

    static int tabOf(String chapter) {
        return switch (chapter) {
            case "pantry" -> PANTRY;
            case "materials", "tailoring" -> TAILORING;
            default -> COOKING;
        };
    }

    /** Where the book lies: its cover {x0, y0, x1, y1} (the tabs over its top edge); a spread on a wide screen, one page on a small one. */
    public record Layout(int width, int height, int x0, int y0, int x1, int y1, boolean spread) {
        public static Layout of(int width, int height) {
            boolean spread = width >= 400 && height >= 230;
            int w = spread ? Math.min(472, width - 28) : Math.min(300, width - 26);
            int h = Math.min(spread ? 268 : 300, height - 30);
            int x0 = (width - w) / 2;
            int y0 = (height - h) / 2 + 8;
            return new Layout(width, height, x0, y0, x0 + w, y0 + h, spread);
        }

        int mid() {
            return (this.x0 + this.x1) / 2;
        }

        /** The left page's writing area (on a small screen, the one page's). */
        public int[] left() {
            return this.spread ? new int[] {this.x0 + 14, this.y0 + 10, this.mid() - 9, this.y1 - 10}
                : new int[] {this.x0 + 12, this.y0 + 10, this.x1 - 12, this.y1 - 10};
        }

        /** The right page's writing area (on a small screen, the one page's). */
        public int[] right() {
            return this.spread ? new int[] {this.mid() + 9, this.y0 + 10, this.x1 - 14, this.y1 - 10} : this.left();
        }
    }

    // ---- the lists

    private static List<Entry> animals;
    private static List<Entry> searchable;
    private static List<String> haystacks;

    static Entry animalEntry(SeaBook.Animal a) {
        String temper = a.temper().substring(0, 1).toUpperCase(Locale.ROOT) + a.temper().substring(1);
        return new Entry("animal:" + a.id(), "hexhaki:" + a.id() + "_spawn_egg", a.name(), temper + " \u00b7 " + a.habitats().get(0));
    }

    static Entry itemEntry(String id) {
        Seafood.Food f = Seafood.of(id);
        String sub;
        if (f == null) {
            SeaBook.Outfit o = SeaBook.outfitOf(id);
            sub = o == null ? ship(id) : o.name() + " outfit";
        } else if (f.edible()) {
            sub = Seafood.CHAPTER_TITLES[Math.max(0, f.chapterIndex())] + " \u00b7 restores " + f.hunger();
        } else {
            String from = Seafood.sourceName(f.source());
            sub = from == null ? Seafood.CHAPTER_TITLES[Math.max(0, f.chapterIndex())] : "From the " + from;
        }
        return new Entry("item:" + id, "hexhaki:" + id, Seafood.title(id), sub);
    }

    /** What {@code id} is to a ship: her size (by the hull she is built on), a part, gear, a figurehead or furniture; "" if nothing. */
    static String ship(String id) {
        String chapter = SeaBook.ships().getOrDefault(id, "");
        switch (chapter) {
            case "ships" -> {
                for (SeaBook.Recipe r : SeaBook.making(id)) {
                    if (r.inputs().contains("ship_hull_flagship")) {
                        return "Flagship";
                    }
                    if (r.inputs().contains("ship_hull_brig")) {
                        return "Brig";
                    }
                }
                return "Small ship";
            }
            case "parts" -> {
                return id.startsWith("ship_hull_") ? "Hull" : "Ship's part";
            }
            case "gear" -> {
                return "Ship's gear";
            }
            case "figureheads" -> {
                return "For a ship's bow";
            }
            case "furniture" -> {
                return "Ship's furniture";
            }
            default -> {
                return "";
            }
        }
    }

    static Entry outfitEntry(SeaBook.Outfit o) {
        return new Entry("outfit:" + o.id(), "hexhaki:" + o.chest(), o.name(), "Top, legwear and footwear" + (o.mantle() ? ", mantle" : ""));
    }

    static Entry entryOf(String key) {
        if (key.startsWith("animal:")) {
            SeaBook.Animal a = SeaBook.animal(key.substring(7));
            return a == null ? null : animalEntry(a);
        }
        if (key.startsWith("outfit:")) {
            SeaBook.Outfit o = SeaBook.outfit(key.substring(7));
            return o == null ? null : outfitEntry(o);
        }
        return key.startsWith("item:") ? itemEntry(key.substring(5)) : null;
    }

    static synchronized void index() {
        if (searchable != null) {
            return;
        }
        List<Entry> all = new ArrayList<>();
        List<String> hay = new ArrayList<>();
        List<Entry> as = new ArrayList<>();
        for (SeaBook.Animal a : SeaBook.animals()) {
            Entry e = animalEntry(a);
            as.add(e);
            StringBuilder h = new StringBuilder(a.name() + " " + a.id() + " " + a.temper() + " " + String.join(" ", a.habitats()));
            for (SeaBook.Drop d : a.drops()) {
                h.append(' ').append(Seafood.title(d.item()));
            }
            all.add(e);
            hay.add(h.toString().toLowerCase(Locale.ROOT));
        }
        java.util.Set<String> items = new LinkedHashSet<>();
        for (Seafood.Food f : Seafood.all()) {
            items.add(f.id());
        }
        for (SeaBook.Outfit o : SeaBook.outfits()) {
            items.add(o.chest());
            items.add(o.legs());
            items.add(o.feet());
        }
        items.addAll(SeaBook.ships().keySet());
        for (String id : items) {
            Entry e = itemEntry(id);
            StringBuilder h = new StringBuilder(e.name() + " " + id + " " + e.sub());
            for (SeaBook.Recipe r : SeaBook.making(id)) {
                h.append(' ').append(r.stationName());
                for (String i : r.counts().keySet()) {
                    h.append(' ').append(Seafood.title(i));
                }
            }
            for (SeaBook.Source s : SeaBook.dropping(id)) {
                h.append(' ').append(s.animal().name());
            }
            SeaBook.Outfit o = SeaBook.outfitOf(id);
            if (o != null) {
                h.append(' ').append(o.name());
            }
            if (SeaBook.ships().containsKey(id)) {
                h.append(" ship ").append(SeaBook.ships().get(id));
            }
            all.add(e);
            hay.add(h.toString().toLowerCase(Locale.ROOT));
        }
        for (SeaBook.Outfit o : SeaBook.outfits()) {
            Entry e = outfitEntry(o);
            StringBuilder h = new StringBuilder(o.name() + " " + o.id() + " outfit");
            for (String p : o.pieces()) {
                h.append(' ').append(Seafood.title(p));
            }
            all.add(e);
            hay.add(h.toString().toLowerCase(Locale.ROOT));
        }
        animals = as;
        searchable = all;
        haystacks = hay;
    }

    /** The left page's list: the search's results across the whole book, or the tab's (and its chapter's) entries. */
    public static List<Entry> entries(State s) {
        index();
        List<Entry> out = new ArrayList<>();
        String q = s.query.trim().toLowerCase(Locale.ROOT);
        if (!q.isEmpty()) {
            String[] words = q.split("\\s+");
            for (int i = 0; i < searchable.size(); i++) {
                boolean all = true;
                for (String w : words) {
                    all &= haystacks.get(i).contains(w);
                }
                if (all) {
                    out.add(searchable.get(i));
                }
            }
            return out;
        }
        switch (s.tab) {
            case GUIDE -> out.addAll(animals);
            case PANTRY -> Seafood.chapter("pantry").forEach(f -> out.add(itemEntry(f.id())));
            case COOKING -> {
                for (int c = 0; c < COOK_CHAPTERS.length; c++) {
                    if (s.chapter < 0 || s.chapter == c) {
                        Seafood.chapter(COOK_CHAPTERS[c]).forEach(f -> out.add(itemEntry(f.id())));
                    }
                }
            }
            case TAILORING -> {
                for (int c = 0; c < TAILOR_CHAPTERS.length; c++) {
                    if (s.chapter < 0 || s.chapter == c) {
                        Seafood.chapter(TAILOR_CHAPTERS[c]).forEach(f -> out.add(itemEntry(f.id())));
                    }
                }
            }
            case SHIPS -> {
                for (int c = 0; c < SHIP_CHAPTERS.length; c++) {
                    if (s.chapter < 0 || s.chapter == c) {
                        String chapter = SHIP_CHAPTERS[c];
                        SeaBook.ships().forEach((id, of) -> {
                            if (of.equals(chapter)) {
                                out.add(itemEntry(id));
                            }
                        });
                    }
                }
            }
            case WARDROBE -> {
                for (SeaBook.Outfit o : SeaBook.outfits()) {
                    if (s.filter < 0) {
                        out.add(outfitEntry(o));
                    } else {
                        out.add(itemEntry(s.filter == 0 ? o.chest() : s.filter == 1 ? o.legs() : o.feet()));
                    }
                }
                return out;
            }
            default -> {
                for (String k : s.marks) {
                    Entry e = entryOf(k);
                    if (e != null) {
                        out.add(e);
                    }
                }
            }
        }
        if (s.filter >= 0 && s.filter < FILTERS[s.tab].length) {
            String f = FILTERS[s.tab][s.filter];
            out.removeIf(e -> !passes(s, e, f));
        }
        return out;
    }

    /** Whether {@code e} passes the filter named {@code f}. */
    static boolean passes(State s, Entry e, String f) {
        if (e.key().startsWith("animal:")) {
            SeaBook.Animal a = SeaBook.animal(e.key().substring(7));
            return a != null && (f.equals("Water") == a.sea());
        }
        if (!e.key().startsWith("item:")) {
            return true;
        }
        String id = e.key().substring(5);
        List<SeaBook.Recipe> ways = SeaBook.making(id);
        switch (f) {
            case "Smoked" -> {
                Seafood.Food food = Seafood.of(id);
                return food != null && "smoked".equals(food.chapter());
            }
            case "Vanilla only" -> {
                for (SeaBook.Recipe r : ways) {
                    if (SeaBook.available(r) && r.inputs().stream().allMatch(i -> i.startsWith("minecraft:"))) {
                        return true;
                    }
                }
                return false;
            }
            case "Undiscovered" -> {
                // made only by recipes not yet in the player's recipe book
                if (ways.isEmpty()) {
                    return false;
                }
                for (SeaBook.Recipe r : ways) {
                    if (s.known != null && s.known.contains(r.id())) {
                        return false;
                    }
                }
                return true;
            }
            default -> {
                // ready now: some way to make it with everything held; missing one: some way short of exactly one thing
                int best = Integer.MAX_VALUE;
                for (SeaBook.Recipe r : ways) {
                    if (!SeaBook.available(r)) {
                        continue;
                    }
                    int short_ = 0;
                    for (Map.Entry<String, Integer> in : r.counts().entrySet()) {
                        short_ += have(s, in.getKey()) >= in.getValue() ? 0 : 1;
                    }
                    best = Math.min(best, short_);
                }
                return f.equals("Ready now") ? best == 0 : best == 1;
            }
        }
    }

    // ---- drawing

    /** A frame's drawing: the canvas, the state (its regions refilled), the mouse, the region under it, the time. */
    record Ctx(UiCanvas c, State s, int mx, int my, String hover, double seconds) {
        void hit(String key, int x0, int y0, int x1, int y1) {
            this.s.boxes.add(new int[] {x0, y0, x1, y1});
            this.s.keys.add(key);
        }

        boolean over(String key) {
            return key.equals(this.hover);
        }
    }

    /** What the mouse is over, from the last frame's regions (the last drawn on top wins), or null. */
    public static String at(State s, double mx, double my) {
        for (int i = s.boxes.size() - 1; i >= 0; i--) {
            int[] b = s.boxes.get(i);
            if (mx >= b[0] && mx < b[2] && my >= b[1] && my < b[3]) {
                return s.keys.get(i);
            }
        }
        return null;
    }

    public static void draw(UiCanvas c, Layout l, State s, int mx, int my, double seconds) {
        String hover = at(s, mx, my);
        s.boxes.clear();
        s.keys.clear();
        s.plate = null;
        Ctx x = new Ctx(c, s, mx, my, hover, seconds);
        turned(s, l, seconds);
        toggles(x, l);
        cover(x, l);
        tabs(x, l);
        if (l.spread()) {
            list(x, l, l.left());
            page(x, l, l.right());
        } else if (s.entry == null) {
            list(x, l, l.left());
        } else {
            page(x, l, l.right());
        }
        sweep(x, l);
        tooltip(x, l);
    }

    /** How long the page turn lasts, in seconds. */
    static final double TURN = 0.24;

    /** Notes a page turned (the shown page changed) or a tab turned to: the paper sound is due, and the turn drawn for a page. */
    static void turned(State s, Layout l, double seconds) {
        String shown = (s.planning ? "plan " : "") + s.entry + (l.spread() ? "" : s.entry == null ? " list" : " page");
        if (s.shown != null && !shown.equals(s.shown)) {
            s.chime = true;
            s.turnedAt = seconds;
        } else if (s.shownTab >= 0 && s.shownTab != s.tab && s.query.isEmpty()) {
            s.chime = true;
        }
        s.shown = shown;
        s.shownTab = s.query.isEmpty() ? s.tab : s.shownTab;
    }

    /**
     * The page turn: the old leaf lifts from the right edge and sweeps over to the spine (on a small screen, to the page's left edge),
     * its curl shaded and its shadow cast on the new page it uncovers. Nothing is drawn with reduced motion.
     */
    static void sweep(Ctx x, Layout l) {
        State s = x.s();
        double t = s.turnedAt < 0 ? 1.0 : (x.seconds() - s.turnedAt) / TURN;
        if (!s.motion || t < 0.0 || t >= 1.0) {
            return;
        }
        UiCanvas c = x.c();
        double e = 1.0 - (1.0 - t) * (1.0 - t);
        int px1 = l.x1() - 7;
        int spine = l.spread() ? l.mid() + 1 : l.x0() + 7;
        int py0 = l.y0() + 6;
        int py1 = l.y1() - 6;
        int edge = (int) Math.round(spine + (px1 - spine) * (1.0 - e));
        if (edge <= spine + 1) {
            return;
        }
        // the shadow the lifted leaf casts on the page it uncovers, deepest at its edge
        for (int k = 0; k < 7 && edge + k < px1; k++) {
            c.fill(edge + k, py0, edge + k + 1, py1, (0x2A - k * 6) << 24);
        }
        // the leaf's back, lifted at its outer edge: higher there than at the spine
        int lift = (int) Math.round(3 * Math.sin(Math.PI * e));
        c.polygon(new float[] {spine, edge, edge, spine}, new float[] {py0, py0 - lift, py1 + lift, py1}, PAPER);
        // the writing on its other side, faint through the paper and mirrored: lines that end at the same margin
        int right = edge - 9;
        for (int row = 0, ly = py0 + 16; ly < py1 - 12; row++, ly += 10) {
            int len = (int) ((edge - spine) * (0.45 + 0.4 * (((row * 37) % 11) / 10.0)));
            int from = Math.max(spine + 7, right - len);
            if (edge - spine > 34 && right - from > 4 && row % 7 != 3) {
                c.fill(from, ly, right, ly + 1, 0x16000000);
            }
        }
        // where it bends into the gutter, and darker the more it stands on edge
        c.fill(spine, py0, Math.min(edge, spine + 3), py1, 0x1C000000);
        c.fill(Math.min(edge, spine + 3), py0, Math.min(edge, spine + 6), py1, 0x10000000);
        int dusk = (int) (0x26 * e);
        if (dusk > 0) {
            c.polygon(new float[] {spine, edge, edge, spine}, new float[] {py0, py0 - lift, py1 + lift, py1}, dusk << 24);
        }
        // its curl: a bright crest at the edge, shaded behind it
        int curl = Math.min(6, edge - spine - 1);
        for (int k = 0; k < curl; k++) {
            int shade = k == 0 ? 0xFFFBF6EA : k < 3 ? PAPER_LINE : PAPER_SHADE;
            c.fill(edge - 1 - k, py0 - lift + 1, edge - k, py1 + lift - 1, shade);
        }
        c.fill(edge, py0 - lift, edge + 1, py1 + lift, GOLD_DARK & 0x66FFFFFF);
    }

    /**
     * The book's two settings, as leather tabs tucked under the cover's left edge: the page sound and the page turn (reduced motion).
     * Each is drawn struck through while off, so it never rests on colour alone.
     */
    static void toggles(Ctx x, Layout l) {
        UiCanvas c = x.c();
        State s = x.s();
        for (int k = 0; k < 2; k++) {
            boolean on = k == 0 ? s.sound : s.motion;
            String key = k == 0 ? "toggle:sound" : "toggle:motion";
            boolean over = x.over(key);
            int ty = l.y0() + 16 + k * 17;
            int tx = l.x0() - 12;
            c.fill(tx, ty, l.x0() + 2, ty + 15, COVER_EDGE);
            c.fill(tx + 1, ty + 1, l.x0() + 2, ty + 14, over ? COVER_LIGHT : on ? COVER : shade(COVER, 0.7));
            int ink = on ? PAPER : 0xFF9A9080;
            int ix = tx + 2;
            int iy = ty + 3;
            if (k == 0) {
                // a speaker and its waves
                c.fill(ix, iy + 3, ix + 2, iy + 6, ink);
                c.polygon(new float[] {ix + 2, ix + 5, ix + 5, ix + 2}, new float[] {iy + 3, iy, iy + 9, iy + 6}, ink);
                if (on) {
                    c.fill(ix + 6, iy + 3, ix + 7, iy + 6, ink);
                    c.fill(ix + 8, iy + 1, ix + 9, iy + 8, ink);
                }
            } else {
                // a leaf with its corner turning
                c.fill(ix + 1, iy, ix + 6, iy + 9, ink);
                c.polygon(new float[] {ix + 6, ix + 9, ix + 6}, new float[] {iy, iy + 3, iy + 3}, ink);
                c.fill(ix + 6, iy + 3, ix + 9, iy + 9, ink);
                c.fill(ix + 2, iy + 3, ix + 7, iy + 4, on ? COVER : shade(COVER, 0.7));
                c.fill(ix + 2, iy + 5, ix + 7, iy + 6, on ? COVER : shade(COVER, 0.7));
            }
            if (!on) {
                c.polygon(new float[] {ix - 1, ix, ix + 10, ix + 9}, new float[] {iy + 10, iy + 10, iy - 1, iy - 1}, RED);
            }
            x.hit(key, tx, ty, l.x0() + 2, ty + 15);
        }
    }

    static void cover(Ctx x, Layout l) {
        UiCanvas c = x.c();
        c.fill(l.x0() + 4, l.y0() + 5, l.x1() + 4, l.y1() + 5, 0x66000000);
        c.fill(l.x0(), l.y0(), l.x1(), l.y1(), COVER_EDGE);
        c.fill(l.x0() + 2, l.y0() + 2, l.x1() - 2, l.y1() - 2, COVER);
        // a gold line pressed into the cover's edge
        frame(c, l.x0() + 4, l.y0() + 4, l.x1() - 4, l.y1() - 4, GOLD_DARK);
        int px0 = l.x0() + 7;
        int px1 = l.x1() - 7;
        int py0 = l.y0() + 6;
        int py1 = l.y1() - 6;
        // the pages, their stacked edges below, and the gutter's shade
        c.fill(px0 + 1, py1, px1 - 1, py1 + 2, PAPER_LINE);
        c.fill(px0, py0, px1, py1, PAPER);
        if (l.spread()) {
            int m = l.mid();
            c.gradient(m - 10, py0, m, py1, PAPER, PAPER);
            c.fill(m - 6, py0, m - 3, py1, 0x10000000);
            c.fill(m - 3, py0, m, py1, 0x1C000000);
            c.fill(m, py0, m + 3, py1, 0x1C000000);
            c.fill(m + 3, py0, m + 6, py1, 0x10000000);
            c.fill(m - 1, l.y0() + 2, m + 1, l.y1() - 2, COVER_EDGE);
        }
        // the compass clasp at the cover's right edge
        int cy = (l.y0() + l.y1()) / 2;
        int cx = l.x1();
        c.fill(cx - 6, cy - 4, cx + 4, cy + 4, GOLD_DARK);
        disc(c, cx + 4, cy, 7, GOLD_DARK);
        disc(c, cx + 4, cy, 6, GOLD);
        disc(c, cx + 4, cy, 4, 0xFFE9D9A6);
        c.polygon(new float[] {cx + 4, cx + 5.5F, cx + 4, cx + 2.5F}, new float[] {cy - 4, cy, cy + 4, cy}, RED);
        c.fill(cx + 3, cy - 1, cx + 5, cy + 1, INK);
        // close
        int[] k = {l.x1() - 20, l.y0() - 2, l.x1() - 6, l.y0() + 8};
        boolean over = x.over("close");
        c.fill(k[0], k[1] - 8, k[2], k[3], over ? 0xFF7A3A2C : 0xFF5A2A20);
        c.centered("x", (k[0] + k[2]) / 2, k[1] - 6, PAPER, false);
        x.hit("close", k[0], k[1] - 8, k[2], k[3]);
    }

    static void frame(UiCanvas c, int x0, int y0, int x1, int y1, int argb) {
        c.fill(x0, y0, x1, y0 + 1, argb);
        c.fill(x0, y1 - 1, x1, y1, argb);
        c.fill(x0, y0, x0 + 1, y1, argb);
        c.fill(x1 - 1, y0, x1, y1, argb);
    }

    static void disc(UiCanvas c, int cx, int cy, int r, int argb) {
        for (int dy = -r; dy <= r; dy++) {
            int w = (int) Math.floor(Math.sqrt(r * r - dy * dy + 0.5));
            c.fill(cx - w, cy + dy, cx + w + 1, cy + dy + 1, argb);
        }
    }

    static void tabs(Ctx x, Layout l) {
        UiCanvas c = x.c();
        // their whole names where the cover is wide enough for all of them, else the short ones, on narrower cloths if even those are too wide
        int gap = 3;
        int room = l.x1() - l.x0() - 6 - CLOSE; // up to the close button, never over it
        String[] names = l.spread() && across(c, TABS, 10, gap) <= room ? TABS : SHORT;
        int pad = Math.max(4, Math.min(10, 10 - (across(c, names, 10, gap) - room + names.length - 1) / names.length));
        int total = across(c, names, pad, gap);
        int tx = Math.max(l.x0() + 6, Math.min((l.x0() + l.x1()) / 2 - total / 2, l.x1() - CLOSE - total));
        boolean searching = !x.s().query.isBlank();
        for (int i = 0; i < names.length; i++) {
            int w = c.width(names[i]) + pad;
            boolean active = i == x.s().tab && !searching;
            boolean over = x.over("tab:" + i);
            int top = l.y0() - (active ? 14 : over ? 12 : 11);
            int cloth = CLOTHS[i];
            c.fill(tx, top, tx + w, l.y0() + (active ? 3 : 0), active ? cloth : shade(cloth, over ? 0.9 : 0.75));
            c.fill(tx, top, tx + w, top + 1, shade(cloth, 1.25));
            c.centered(names[i], tx + w / 2, top + 2, active ? PAPER : 0xFFE6DCC6, active);
            x.hit("tab:" + i, tx, top, tx + w, l.y0() + 2);
            tx += w + gap;
        }
    }

    /** What the close button takes of the cover's top edge, from its right end. */
    static final int CLOSE = 23;

    /** How wide the tabs lie with {@code names} on them, {@code pad} of cloth round each. */
    static int across(UiCanvas c, String[] names, int pad, int gap) {
        int total = -gap;
        for (String n : names) {
            total += c.width(n) + pad + gap;
        }
        return total;
    }

    static int shade(int argb, double f) {
        int r = (int) Math.min(255, ((argb >> 16) & 255) * f);
        int g = (int) Math.min(255, ((argb >> 8) & 255) * f);
        int b = (int) Math.min(255, (argb & 255) * f);
        return (argb & 0xFF000000) | r << 16 | g << 8 | b;
    }

    /** The left page: the search field, the tab's chapters, the list and its pages. */
    static void list(Ctx x, Layout l, int[] r) {
        UiCanvas c = x.c();
        State s = x.s();
        int y = r[1];
        // the search field: always taking what is typed
        boolean typing = !s.query.isEmpty();
        c.fill(r[0], y, r[2], y + 14, PAPER_SHADE);
        frame(c, r[0], y, r[2], y + 14, x.over("search") ? GOLD_DARK : PAPER_LINE);
        String shown = typing ? s.query : "Search the book";
        boolean caret = !s.motion || ((int) (x.seconds() * 2.0)) % 2 == 0;
        c.text(c.fit(shown, r[2] - r[0] - 22) + (typing && caret ? "_" : ""), r[0] + 4, y + 3, typing ? INK : FADED, false);
        if (typing) {
            c.text("x", r[2] - 9, y + 3, x.over("clear") ? RED : FADED, false);
            x.hit("clear", r[2] - 12, y, r[2], y + 14);
        }
        x.hit("search", r[0], y, r[2] - (typing ? 12 : 0), y + 14);
        y += 18;
        // the chapters of the tab, as small chips (the cookbook's own navigation in Cooking)
        String[] chips = typing ? null : s.tab == COOKING ? COOK_TITLES : s.tab == TAILORING ? TAILOR_TITLES : s.tab == SHIPS ? SHIP_TITLES
            : null;
        if (chips != null) {
            int cx = r[0];
            for (int k = -1; k < chips.length; k++) {
                String n = k < 0 ? "All" : chips[k];
                int w = c.width(n) + 6;
                if (cx + w > r[2]) {
                    cx = r[0];
                    y += 11;
                }
                boolean on = s.chapter == k;
                boolean over = x.over("chip:" + k);
                c.fill(cx, y, cx + w, y + 10, on ? CLOTHS[s.tab] : over ? PAPER_LINE : PAPER_SHADE);
                c.text(n, cx + 3, y + 1, on ? PAPER : INK, false);
                x.hit("chip:" + k, cx, y, cx + w, y + 10);
                cx += w + 2;
            }
            y += 13;
        }
        String[] filters = typing ? new String[0] : FILTERS[s.tab];
        if (filters.length > 0) {
            int fx = r[0];
            for (int k = 0; k < filters.length; k++) {
                int w = c.width(filters[k]) + 6;
                if (fx + w > r[2]) {
                    fx = r[0];
                    y += 11;
                }
                boolean on = s.filter == k;
                boolean over = x.over("filter:" + k);
                c.fill(fx, y, fx + w, y + 10, on ? COVER : over ? PAPER_LINE : 0xFFEFE6D2);
                frame(c, fx, y, fx + w, y + 10, on ? COVER : PAPER_LINE);
                c.text(filters[k], fx + 3, y + 1, on ? PAPER : FADED, false);
                x.hit("filter:" + k, fx, y, fx + w, y + 10);
                fx += w + 2;
            }
            y += 13;
        }
        List<Entry> list = entries(s);
        String head = typing ? list.size() + (list.size() == 1 ? " match" : " matches") : TABS[s.tab] + " \u00b7 " + list.size();
        c.text(c.fit(head, r[2] - r[0]), r[0], y, FADED, false);
        c.fill(r[0], y + 10, r[2], y + 11, GOLD);
        y += 14;
        int rows = Math.max(1, (r[3] - 14 - y) / ROW);
        s.scroll = Math.max(0, Math.min(s.scroll, Math.max(0, list.size() - rows)));
        if (list.isEmpty()) {
            empty(x, r, y, typing);
            return;
        }
        for (int i = 0; i < rows && s.scroll + i < list.size(); i++) {
            int idx = s.scroll + i;
            Entry e = list.get(idx);
            int ry = y + i * ROW;
            boolean picked = e.key().equals(s.entry);
            boolean over = x.over("row:" + idx);
            if (picked || idx == s.cursor) {
                c.fill(r[0], ry, r[2], ry + ROW - 1, PAPER_SHADE);
                c.fill(r[0], ry, r[0] + 2, ry + ROW - 1, CLOTHS[s.tab]);
            } else if (over) {
                c.fill(r[0], ry, r[2], ry + ROW - 1, HOVER);
            }
            c.item(e.icon(), r[0] + 4, ry + 2, 16);
            c.text(c.fit(e.name(), r[2] - r[0] - 26), r[0] + 23, ry + 2, INK, false);
            c.text(c.fit(e.sub(), r[2] - r[0] - 26), r[0] + 23, ry + 11, FADED, false);
            if (s.marks.contains(e.key())) {
                c.fill(r[2] - 4, ry, r[2] - 1, ry + 8, RED);
            }
            x.hit("row:" + idx, r[0], ry, r[2], ry + ROW - 1);
        }
        // its pages: back, where it is, on
        int fy = r[3] - 10;
        String where = (s.scroll + 1) + "-" + Math.min(list.size(), s.scroll + rows) + " of " + list.size();
        c.centered(where, (r[0] + r[2]) / 2, fy + 1, FADED, false);
        arrow(x, "prev", r[0], fy, s.scroll > 0, true);
        arrow(x, "next", r[2] - 12, fy, s.scroll + rows < list.size(), false);
    }

    static void arrow(Ctx x, String key, int ax, int ay, boolean live, boolean left) {
        UiCanvas c = x.c();
        int col = !live ? PAPER_LINE : x.over(key) ? RED : FADED;
        float[] xs = left ? new float[] {ax + 9, ax + 9, ax + 3} : new float[] {ax + 3, ax + 3, ax + 9};
        c.polygon(xs, new float[] {ay, ay + 9, ay + 4.5F}, col);
        if (live) {
            x.hit(key, ax, ay - 1, ax + 12, ay + 10);
        }
    }

    static void empty(Ctx x, int[] r, int y, boolean typing) {
        UiCanvas c = x.c();
        String why = typing ? "Nothing in the book matches that." : x.s().tab == MARKS ? "No bookmarks yet. Open any page and mark it "
            + "with the red ribbon at its top." : x.s().filter >= 0 ? "Nothing passes this filter yet." : "Nothing here yet.";
        int ny = c.wrap(why, r[0] + 2, y + 6, r[2] - r[0] - 4, FADED, 10, 4);
        if (typing || x.s().filter >= 0) {
            String label = typing ? "Clear the search" : "Clear the filter";
            int w = c.width(label) + 8;
            boolean over = x.over("clear");
            c.fill(r[0], ny + 4, r[0] + w, ny + 16, over ? CLOTHS[0] : shade(CLOTHS[0], 0.85));
            c.text(label, r[0] + 4, ny + 6, PAPER, false);
            x.hit("clear", r[0], ny + 4, r[0] + w, ny + 16);
        }
    }

    /** The page picked (on a small screen with a Back above it), or the book's opening page. */
    static void page(Ctx x, Layout l, int[] r) {
        State s = x.s();
        int[] q = r.clone();
        if (s.entry != null || !s.history.isEmpty()) {
            // back, and the bookmark ribbon
            boolean can = !s.history.isEmpty() || s.planning || !l.spread();
            if (can) {
                UiCanvas c = x.c();
                boolean over = x.over("back");
                c.text("< Back", r[0], r[1], over ? RED : FADED, false);
                x.hit("back", r[0] - 2, r[1] - 2, r[0] + c.width("< Back") + 2, r[1] + 9);
            }
            if (s.entry != null) {
                ribbon(x, r);
            }
            q[1] += 12;
        }
        if (s.entry == null) {
            opening(x, q);
        } else if (s.planning) {
            plan(x, q);
        } else if (s.entry.startsWith("animal:")) {
            animal(x, q, SeaBook.animal(s.entry.substring(7)));
        } else if (s.entry.startsWith("outfit:")) {
            outfit(x, q, SeaBook.outfit(s.entry.substring(7)));
        } else {
            item(x, q, s.entry.substring(5));
        }
    }

    static void ribbon(Ctx x, int[] r) {
        UiCanvas c = x.c();
        boolean on = x.s().marks.contains(x.s().entry);
        boolean over = x.over("mark");
        int rx = (r[0] + r[2]) / 2 + 20;
        int ry = r[1] - 6;
        c.fill(rx, ry, rx + 7, ry + 16, on ? RED : over ? 0xFFB98A80 : PAPER_LINE);
        c.polygon(new float[] {rx, rx + 7, rx + 3.5F}, new float[] {ry + 16, ry + 16, ry + 12}, PAPER);
        x.hit("mark", rx - 2, ry, rx + 9, ry + 17);
    }

    static void opening(Ctx x, int[] r) {
        UiCanvas c = x.c();
        int cx = (r[0] + r[2]) / 2;
        c.bigCentered("Sea Living", cx, r[1] + 14, COVER, false, 1.6F);
        c.centered("A field guide to the wild,", cx, r[1] + 36, FADED, false);
        c.centered("the galley, the tailor, the ships", cx, r[1] + 46, FADED, false);
        c.fill(cx - 40, r[1] + 60, cx + 40, r[1] + 61, GOLD);
        int y = r[1] + 70;
        String[] lines = {"Field Guide: every animal of the wild, where it lives and what it drops.",
            "Cooking: every dish, its station and its grid.", "Tailoring and Wardrobe: from a hide to a whole outfit.",
            "Ships: every ship, its parts, gear, figureheads and furniture.",
            "Click anything to open its page. Right click or Back returns.", "Type to search the whole book."};
        for (String line : lines) {
            int left = (r[3] - y) / 10;
            if (left < 1 || left < 2 && c.width(line) > r[2] - r[0] - 4) {
                break; // a small page: the first lines, whole
            }
            y = c.wrap(line, r[0] + 2, y, r[2] - r[0] - 4, INK, 10, Math.min(3, left)) + 3;
        }
        if (x.s().pin != null && y + 30 < r[3]) {
            Entry e = entryOf(x.s().pin);
            if (e != null) {
                c.text(c.fit("Pinned to the screen: " + e.name() + (x.s().pinCount > 1 ? " x" + x.s().pinCount : ""), r[2] - r[0] - 20),
                    r[0] + 20, y + 8, INK, false);
                link(x, x.s().pin, e.icon(), r[0], y + 4, 16);
                y += 22;
            }
        }
        if (!x.s().recent.isEmpty() && y + 30 < r[3]) {
            c.text("Lately opened", r[0], y + 4, FADED, false);
            int ix = r[0];
            int iy = y + 15;
            for (String k : x.s().recent) {
                Entry e = entryOf(k);
                if (e == null || ix + 18 > r[2]) {
                    continue;
                }
                link(x, k, e.icon(), ix, iy, 16);
                ix += 19;
            }
        }
    }

    /** An icon that opens {@code key}'s page, with its hover shown. */
    static void link(Ctx x, String key, String icon, int ix, int iy, int size) {
        UiCanvas c = x.c();
        if (x.over("open:" + key)) {
            c.fill(ix - 1, iy - 1, ix + size + 1, iy + size + 1, HOVER);
        }
        c.item(icon, ix, iy, size);
        x.hit("open:" + key, ix - 1, iy - 1, ix + size + 1, iy + size + 1);
    }

    static int title(Ctx x, int[] r, int y, String name, String sub) {
        UiCanvas c = x.c();
        y = c.wrap(name, r[0], y, r[2] - r[0] - 12, COVER, 10, 2);
        if (sub != null) {
            c.text(c.fit(sub, r[2] - r[0]), r[0], y, FADED, false);
            y += 10;
        }
        c.fill(r[0], y + 1, r[2], y + 2, GOLD);
        return y + 6;
    }

    static void animal(Ctx x, int[] r, SeaBook.Animal a) {
        if (a == null) {
            return;
        }
        UiCanvas c = x.c();
        // its picture on a framed plate: the animal itself in the game (the screen draws it there), its spawn egg otherwise
        int pw = Math.min(64, (r[2] - r[0]) / 3);
        int ph = Math.max(30, Math.min(44, (r[3] - r[1]) / 4));
        c.fill(r[2] - pw, r[1], r[2], r[1] + ph, PAPER_SHADE);
        c.gradient(r[2] - pw + 1, r[1] + ph * 2 / 3, r[2] - 1, r[1] + ph - 1, PAPER_SHADE, PAPER_LINE);
        frame(c, r[2] - pw, r[1], r[2], r[1] + ph, GOLD_DARK);
        x.s().plate = new int[] {r[2] - pw + 2, r[1] + 2, r[2] - 2, r[1] + ph - 2};
        if (!x.s().live) {
            c.item("hexhaki:" + a.id() + "_spawn_egg", r[2] - pw / 2 - 12, r[1] + ph / 2 - 12, 24);
        }
        int[] t = {r[0], r[1], r[2] - pw - 4, r[3]};
        int y = c.wrap(a.name(), t[0], r[1], t[2] - t[0], COVER, 10, 2);
        y = c.wrap(a.temperWords(), t[0], y, t[2] - t[0], a.temper().equals("hostile") ? RED : FADED, 10, 2);
        y = Math.max(y + 2, r[1] + ph + 3);
        c.fill(r[0], y, r[2], y + 1, GOLD);
        y += 4;
        String group = a.groupMin() == a.groupMax() ? (a.groupMin() == 1 ? "seen alone" : "in groups of " + a.groupMin())
            : "in groups of " + a.groupMin() + " to " + a.groupMax();
        y = c.wrap("Lives in " + String.join(", ", a.habitats()).toLowerCase(Locale.ROOT) + (a.sea() ? ", in the water" : "") + "; " + group
            + ".", r[0], y, r[2] - r[0], INK, 10, 2) + 3;
        c.text("Drops when hunted", r[0], y, RED, false);
        y += 11;
        // two lines a drop where the page has room for all five, else one line each (the odds at its right), so none is ever cut off
        boolean roomy = y + a.drops().size() * 19 <= r[3] - 9;
        for (SeaBook.Drop d : a.drops()) {
            String key = "item:" + d.item();
            boolean over = x.over("open:" + key);
            if (roomy) {
                if (over) {
                    c.fill(r[0] - 1, y - 1, r[2], y + 17, HOVER);
                }
                c.item("hexhaki:" + d.item(), r[0], y, 16);
                c.text(c.fit(Seafood.title(d.item()), r[2] - r[0] - 20), r[0] + 19, y, INK, false);
                c.text(c.fit(d.words(), r[2] - r[0] - 20), r[0] + 19, y + 9, d.sure() ? GREEN : FADED, false);
                x.hit("open:" + key, r[0] - 1, y - 1, r[2], y + 17);
                y += 19;
            } else {
                if (y + 10 > r[3] - 9) {
                    break;
                }
                if (over) {
                    c.fill(r[0] - 1, y - 1, r[2], y + 10, HOVER);
                }
                String odds = (d.min() == d.max() ? Integer.toString(d.min()) : d.min() + "-" + d.max()) + ", "
                    + (d.sure() ? "always" : d.chance() + "%");
                int ow = c.width(odds);
                c.item("hexhaki:" + d.item(), r[0], y, 9);
                c.text(c.fit(Seafood.title(d.item()), r[2] - r[0] - 16 - ow), r[0] + 12, y + 1, INK, false);
                c.text(odds, r[2] - ow, y + 1, d.sure() ? GREEN : FADED, false);
                x.hit("open:" + key, r[0] - 1, y - 1, r[2], y + 10);
                y += 11;
            }
        }
        if (y + 10 <= r[3]) {
            c.text(c.fit("Looting does not change these rates.", r[2] - r[0]), r[0], r[3] - 8, FADED, false);
        }
    }

    static int have(State s, String item) {
        return s.inventory.getOrDefault(SeaBook.key(item), 0);
    }

    static void item(Ctx x, int[] r, String id) {
        UiCanvas c = x.c();
        State s = x.s();
        Seafood.Food f = Seafood.of(id);
        // its picture and its name
        c.fill(r[0], r[1], r[0] + 28, r[1] + 28, PAPER_SHADE);
        frame(c, r[0], r[1], r[0] + 28, r[1] + 28, GOLD_DARK);
        c.item("hexhaki:" + id, r[0] + 2, r[1] + 2, 24);
        int[] t = {r[0] + 32, r[1], r[2] - 12, r[3]};
        int y = c.wrap(Seafood.title(id), t[0], r[1], t[2] - t[0], COVER, 10, 2);
        String sub;
        if (f == null) {
            SeaBook.Outfit o = SeaBook.outfitOf(id);
            sub = o == null ? ship(id) : "Grand Fleet \u00b7 " + o.name();
        } else {
            sub = Seafood.CHAPTER_TITLES[Math.max(0, f.chapterIndex())] + (f.edible() ? " \u00b7 " + f.hunger() + " hunger" : " \u00b7 material");
        }
        c.text(c.fit(sub, t[2] - t[0]), t[0], y, FADED, false);
        y = Math.max(y + 12, r[1] + 31);
        c.fill(r[0], y, r[2], y + 1, GOLD);
        y += 4;
        List<SeaBook.Recipe> ways = SeaBook.making(id);
        List<SeaBook.Source> from = SeaBook.dropping(id);
        if (!ways.isEmpty()) {
            s.recipe = Math.max(0, Math.min(s.recipe, ways.size() - 1));
            if (ways.size() > 1) {
                int cx = r[0];
                for (int k = 0; k < ways.size(); k++) {
                    String n = station(ways.get(k).station());
                    int w = c.width(n) + 6;
                    boolean on = k == s.recipe;
                    boolean off = !SeaBook.available(ways.get(k));
                    c.fill(cx, y, cx + w, y + 10, on ? COVER : x.over("alt:" + k) ? PAPER_LINE : PAPER_SHADE);
                    c.text(n, cx + 3, y + 1, on ? PAPER : off ? FADED : INK, false);
                    if (off) {
                        c.fill(cx + 2, y + 5, cx + w - 2, y + 6, on ? PAPER : RED); // struck through: not made in this world
                    }
                    x.hit("alt:" + k, cx, y, cx + w, y + 10);
                    cx += w + 2;
                }
                y += 13;
            }
            SeaBook.Recipe shown = ways.get(s.recipe);
            SeaBook.Standing standing = SeaBook.standing(shown);
            if (standing != SeaBook.Standing.PACK) {
                y = flag(x, r, y, standing);
            }
            if (SeaBook.available(shown)) {
                if (s.known != null && SeaBook.learnt(shown) && !s.known.contains(shown.id())) {
                    c.text(c.fit("Not in the recipe book yet: an ingredient picked up adds it.", r[2] - r[0]), r[0], y, FADED, false);
                    y += 11;
                }
                y = recipe(x, r, y, shown);
            }
        }
        if (!from.isEmpty() && y + 20 < r[3]) {
            c.text(ways.isEmpty() ? "Comes from" : "Or hunted from", r[0], y, RED, false);
            y += 10;
            for (SeaBook.Source src : from) {
                if (y + 11 > r[3] - 12) {
                    break;
                }
                String key = "animal:" + src.animal().id();
                boolean over = x.over("open:" + key);
                if (over) {
                    c.fill(r[0] - 1, y - 1, r[2], y + 10, HOVER);
                }
                c.item("hexhaki:" + src.animal().id() + "_spawn_egg", r[0], y, 9);
                c.text(c.fit(src.animal().name() + ": " + src.drop().words(), r[2] - r[0] - 12), r[0] + 12, y + 1, INK, false);
                x.hit("open:" + key, r[0] - 1, y - 1, r[2], y + 10);
                y += 11;
            }
            y += 3;
        }
        List<String> outputs = new ArrayList<>();
        for (SeaBook.Recipe u : SeaBook.using(id)) {
            if (!outputs.contains(u.output())) {
                outputs.add(u.output());
            }
        }
        if (!outputs.isEmpty() && y + 22 < r[3] - 12) {
            c.text("Goes into " + outputs.size() + (outputs.size() == 1 ? " thing" : " things"), r[0], y, RED, false);
            y += 10;
            int ix = r[0];
            int shown = 0;
            for (String out : outputs) {
                if (ix + 17 > r[2]) {
                    ix = r[0];
                    y += 17;
                }
                if (y + 16 > r[3] - 14 || y + 26 > r[3] - 14 && shown < outputs.size() - 1 && ix + 34 > r[2]) {
                    break;
                }
                if (out.indexOf(':') >= 0) {
                    c.item(icon(out), ix, y, 15);
                    x.hit("name:" + out, ix - 1, y - 1, ix + 16, y + 16);
                } else {
                    link(x, "item:" + out, icon(out), ix, y, 15);
                }
                ix += 17;
                shown++;
            }
            if (shown < outputs.size()) {
                // the rest are named for the search, beside the plan's button and never under it
                int ty = Math.min(y + 18, r[3] - 9);
                int room = r[2] - r[0] - (ty + 9 > r[3] - 12 ? c.width("Plan it") + 14 : 0);
                c.text(c.fit("and " + (outputs.size() - shown) + " more: search its name", room), r[0], ty, FADED, false);
            }
        }
        // the plan
        planButton(x, r, "Plan it");
    }

    /** The band over a recipe a datapack changed or removed in this world, so the book never shows a way that no longer works. */
    static int flag(Ctx x, int[] r, int y, SeaBook.Standing standing) {
        UiCanvas c = x.c();
        String words = switch (standing) {
            case CHANGED -> "Changed by a datapack in this world: shown as loaded.";
            case UNREAD -> "Changed by a datapack in this world into a recipe the book cannot show.";
            default -> "Not made in this world: a datapack removed this recipe.";
        };
        int w = r[2] - r[0];
        int lines = c.width(words) + 14 > w ? 2 : 1;
        int h = lines * 10 + 3;
        c.fill(r[0], y, r[2], y + h, 0xFFF0DCCB);
        c.fill(r[0], y, r[0] + 2, y + h, RED);
        c.text("!", r[0] + 5, y + 2, RED, false);
        c.wrap(words, r[0] + 11, y + 2, w - 13, standing == SeaBook.Standing.CHANGED ? INK : RED, 10, 2);
        return y + h + 3;
    }

    static String station(String station) {
        return switch (station) {
            case SeaBook.FURNACE -> "Furnace";
            case SeaBook.CAMPFIRE -> "Campfire";
            case SeaBook.SMOKER -> "Smoker";
            default -> "Crafting";
        };
    }

    static void planButton(Ctx x, int[] r, String label) {
        UiCanvas c = x.c();
        int w = c.width(label) + 10;
        int by = r[3] - 11;
        boolean over = x.over("plan");
        c.fill(r[2] - w, by, r[2], by + 11, over ? COVER_LIGHT : COVER);
        c.text(label, r[2] - w + 5, by + 2, PAPER, false);
        x.hit("plan", r[2] - w, by, r[2], by + 11);
    }

    /** A recipe: its grid or its heat, what it makes, and what the player holds against what it takes; the y after it. */
    static int recipe(Ctx x, int[] r, int y, SeaBook.Recipe rc) {
        UiCanvas c = x.c();
        State s = x.s();
        int cell = 18;
        int gx = r[0];
        if (rc.heat()) {
            String in = rc.things().get(0);
            slot(x, in, gx, y + 9, cell);
            flame(c, gx + cell + 6, y + 12);
            c.text(rc.ticks() / 20 + " s", gx + cell + 4, y + 30, FADED, false);
            c.polygon(new float[] {gx + cell + 22, gx + cell + 22, gx + cell + 30}, new float[] {y + 13, y + 23, y + 18}, FADED);
            output(x, rc, gx + cell + 34, y + 9, cell);
            c.text(c.fit(rc.stationName(), r[2] - (gx + 2 * cell + 40)), gx + 2 * cell + 40, y + 14, INK, false);
            y += 40;
        } else {
            for (int row = 0; row < 3; row++) {
                for (int col = 0; col < 3; col++) {
                    String item = null;
                    if (rc.shaped()) {
                        if (row < rc.grid().length && col < rc.grid()[row].length) {
                            item = rc.grid()[row][col];
                        }
                    } else {
                        int k = row * 3 + col;
                        item = k < rc.things().size() ? rc.things().get(k) : null;
                    }
                    slot(x, item, gx + col * cell, y + row * cell, cell);
                }
            }
            int ax = gx + 3 * cell + 4;
            c.polygon(new float[] {ax, ax, ax + 8}, new float[] {y + 22, y + 32, y + 27}, FADED);
            output(x, rc, ax + 12, y + cell, cell);
            c.text(c.fit(rc.shaped() ? "In this shape" : "In any order", r[2] - ax - 34), ax + 34, y + cell + 5, INK, false);
            y += 3 * cell + 4;
        }
        // what it takes against what is held: green once held, red with how many more
        // (in two columns where one is too short for them all and the page is wide enough)
        int lines = Math.max(0, (r[3] - 14 - y) / 10);
        int cols = rc.counts().size() > lines && r[2] - r[0] >= 220 ? 2 : 1;
        int wide = (r[2] - r[0] - (cols - 1) * 10) / cols;
        int n = 0;
        for (Map.Entry<String, Integer> e : rc.counts().entrySet()) {
            if (n >= lines * cols) {
                break;
            }
            int lx = r[0] + n / lines * (wide + 10);
            int ly = y + n % lines * 10;
            int held = have(s, e.getKey());
            boolean ok = held >= e.getValue();
            String line = e.getValue() + " " + Seafood.title(e.getKey());
            c.text(ok ? "+" : "-", lx, ly, ok ? GREEN : RED, false);
            c.text(c.fit(line, wide - 46), lx + 8, ly, INK, false);
            String count = held + "/" + e.getValue();
            c.text(count, lx + wide - c.width(count), ly, ok ? GREEN : RED, false);
            n++;
        }
        return y + Math.min(n, lines) * 10 + 4;
    }

    /** An item's icon id: ours are kept bare, any other mod's (Minecraft's, or one a datapack names) whole. */
    static String icon(String item) {
        if (item.startsWith("#")) {
            SeaBook.Group g = SeaBook.groups().get(item);
            return g == null ? "minecraft:barrier" : g.icon();
        }
        return item.indexOf(':') >= 0 ? item : "hexhaki:" + item;
    }

    static void slot(Ctx x, String item, int sx, int sy, int cell) {
        UiCanvas c = x.c();
        c.fill(sx, sy, sx + cell - 1, sy + cell - 1, PAPER_LINE);
        c.fill(sx + 1, sy + 1, sx + cell - 2, sy + cell - 2, PAPER_SHADE);
        if (item != null) {
            String icon = icon(item);
            String key = item.indexOf(':') >= 0 ? null : "item:" + item;
            if (key != null) {
                link(x, key, icon, sx + 1, sy + 1, cell - 3);
            } else {
                c.item(icon, sx + 1, sy + 1, cell - 3);
                x.hit("name:" + item, sx, sy, sx + cell - 1, sy + cell - 1);
            }
        }
    }

    static void output(Ctx x, SeaBook.Recipe rc, int ox, int oy, int cell) {
        UiCanvas c = x.c();
        c.fill(ox - 1, oy - 1, ox + cell, oy + cell, GOLD_DARK);
        c.fill(ox, oy, ox + cell - 1, oy + cell - 1, PAPER_SHADE);
        c.item(icon(rc.output()), ox + 1, oy + 1, cell - 3);
        if (rc.count() > 1) {
            // the count as the game draws a stack's: white with its shadow, in the slot's corner
            String n = Integer.toString(rc.count());
            c.text(n, ox + cell - c.width(n), oy + cell - 8, 0xFFFFFFFF, true);
        }
        x.hit("name:" + rc.output(), ox, oy, ox + cell - 1, oy + cell - 1);
    }

    static void flame(UiCanvas c, int fx, int fy) {
        c.polygon(new float[] {fx + 6, fx + 11, fx + 9, fx + 6, fx + 3, fx + 1}, new float[] {fy, fy + 8, fy + 13, fy + 14, fy + 13, fy + 8},
            0xFFE07A26);
        c.polygon(new float[] {fx + 6, fx + 9, fx + 6, fx + 3}, new float[] {fy + 5, fy + 11, fy + 13, fy + 11}, 0xFFF7D35A);
    }

    static void outfit(Ctx x, int[] r, SeaBook.Outfit o) {
        if (o == null) {
            return;
        }
        UiCanvas c = x.c();
        int y = title(x, r, r[1], o.name(), "Grand Fleet outfit" + (o.mantle() ? ", with its mantle" : ""));
        String[] labels = {"Cloth", "Insignia", "Top", "Legwear", "Footwear"};
        List<String> parts = o.pieces();
        int cell = 11;
        int w = 3 * cell + 4 + cell + 2;
        int cols = Math.max(1, Math.min(3, (r[2] - r[0] + 6) / (w + 10)));
        int colW = (r[2] - r[0]) / cols;
        for (int k = 0; k < parts.size(); k++) {
            int px = r[0] + (k % cols) * colW;
            int py = y + (k / cols) * (3 * cell + 14);
            if (py + 3 * cell + 12 > r[3] - 26) {
                break;
            }
            c.text(labels[k], px, py, FADED, false);
            List<SeaBook.Recipe> ways = SeaBook.making(parts.get(k));
            if (ways.isEmpty()) {
                continue;
            }
            SeaBook.Recipe rc = ways.get(0);
            for (int row = 0; row < 3; row++) {
                for (int col = 0; col < 3; col++) {
                    String item = null;
                    if (rc.shaped()) {
                        if (row < rc.grid().length && col < rc.grid()[row].length) {
                            item = rc.grid()[row][col];
                        }
                    } else {
                        int i = row * 3 + col;
                        item = i < rc.things().size() ? rc.things().get(i) : null;
                    }
                    slot(x, item, px + col * cell, py + 10 + row * cell, cell);
                }
            }
            int ax = px + 3 * cell + 1;
            c.polygon(new float[] {ax, ax, ax + 4}, new float[] {py + 10 + cell + 2, py + 10 + 2 * cell - 2, py + 10 + cell * 1.5F}, FADED);
            if (rc.output().indexOf(':') >= 0) {
                c.item(icon(rc.output()), ax + 5, py + 10 + cell - 2, cell + 2);
            } else {
                link(x, "item:" + rc.output(), icon(rc.output()), ax + 5, py + 10 + cell - 2, cell + 2);
            }
            if (rc.count() > 1) {
                c.text("x" + rc.count(), ax + 5, py + 10 + 2 * cell + 2, FADED, false);
            }
        }
        // the whole set's cloth (the three pieces' grids together) and what is still to be found, from what is held
        SeaPlan.Plan p = SeaPlan.outfit(o, x.s().inventory);
        int cloth = 0;
        for (String piece : List.of(o.chest(), o.legs(), o.feet())) {
            List<SeaBook.Recipe> ways = SeaBook.making(piece);
            if (!ways.isEmpty()) {
                cloth += ways.get(0).counts().getOrDefault(o.cloth(), 0);
            }
        }
        int heldCloth = Math.min(cloth, have(x.s(), o.cloth()));
        int ly = r[3] - 35;
        c.text(c.fit("Whole set: " + cloth + " cloth" + (heldCloth > 0 ? " (" + heldCloth + " held)" : ""), r[2] - r[0]), r[0], ly, INK,
            false);
        String rest = p.ready() ? "Everything is in hand." : p.gather().size() + " things still to find";
        c.text(c.fit(rest, r[2] - r[0]), r[0], ly + 10, p.ready() ? GREEN : FADED, false);
        planButton(x, r, "Plan the set");
    }

    /** The page's plan: every step from what is held, then what is still to be found and where. */
    static void plan(Ctx x, int[] r) {
        UiCanvas c = x.c();
        State s = x.s();
        SeaPlan.Plan p = SeaPlan.page(s.entry, s.want, s.inventory);
        String name;
        if (s.entry.startsWith("outfit:")) {
            name = SeaBook.outfit(s.entry.substring(7)).name();
        } else {
            name = Seafood.title(s.entry.substring(5));
        }
        int y = title(x, r, r[1], "Plan: " + name + (s.want > 1 ? " x" + s.want : ""), p.ready() ? "Everything is in hand"
            : "From what is held");
        c.text("Make, in this order", r[0], y, RED, false);
        y += 10;
        // the page's lines shared between the steps and what is still to find (at least two of those), each cut with "and N more"
        int steps = p.steps().size();
        int finds = p.gather().size();
        int room = Math.max(2, (r[3] - 14 - y - (finds > 0 ? 14 : 4)) / 10);
        if (steps + finds > room && p.gather().keySet().stream().allMatch(g -> SeaBook.dropping(g).isEmpty())) {
            columns(x, r, y, p, room); // a ship's: a long list of plain materials
            pinRow(x, r);
            return;
        }
        int findLines = finds == 0 ? 0 : Math.min(finds, Math.max(2, room - steps));
        int stepLines = Math.max(1, room - findLines);
        for (int k = 0; k < steps; k++) {
            if (steps > stepLines && k == stepLines - 1) {
                c.text(c.fit("and " + (steps - k) + " more steps", r[2] - r[0] - 8), r[0] + 8, y, FADED, false);
                y += 10;
                break;
            }
            SeaPlan.Step st = p.steps().get(k);
            String out = st.recipe().output();
            c.item(icon(out), r[0], y - 1, 9);
            int keep = p.spare().getOrDefault(out, 0);
            String line = st.batches() + "x " + Seafood.title(out) + " (" + st.makes() + (keep > 0 ? ", keep " + keep : "") + ")";
            c.text(c.fit(line, r[2] - r[0] - 12), r[0] + 12, y, INK, false);
            y += 10;
        }
        y += 4;
        if (finds > 0) {
            c.text("Still to find", r[0], y, RED, false);
            y += 10;
            int k = 0;
            for (Map.Entry<String, Integer> g : p.gather().entrySet()) {
                if (finds > findLines && k == findLines - 1) {
                    c.text(c.fit("and " + (finds - k) + " more", r[2] - r[0] - 8), r[0] + 8, y, FADED, false);
                    break;
                }
                k++;
                String item = g.getKey();
                List<SeaBook.Source> from = SeaBook.dropping(item);
                String where = from.isEmpty() ? "" : " \u00b7 " + from.get(0).animal().name()
                    + (from.get(0).drop().sure() ? "" : " (" + from.get(0).drop().chance() + "%)");
                c.item(icon(item), r[0], y - 1, 9);
                c.text(c.fit(g.getValue() + " " + Seafood.title(item) + where, r[2] - r[0] - 12), r[0] + 12, y, INK, false);
                if (item.indexOf(':') < 0) {
                    x.hit("open:item:" + item, r[0], y - 1, r[2], y + 9);
                }
                y += 10;
            }
        }
        pinRow(x, r);
    }

    /** A long plan in two columns, each read down and then across: its steps, then everything still to be found. */
    static void columns(Ctx x, int[] r, int y, SeaPlan.Plan p, int room) {
        UiCanvas c = x.c();
        List<String[]> steps = new ArrayList<>();
        for (SeaPlan.Step st : p.steps()) {
            steps.add(new String[] {st.recipe().output(), st.makes() + " " + brief(st.recipe().output())});
        }
        List<String[]> finds = new ArrayList<>();
        p.gather().forEach((item, n) -> finds.add(new String[] {item, n + " " + brief(item)}));
        int below = Math.min((finds.size() + 1) / 2, Math.max(2, room - (steps.size() + 1) / 2));
        y = column(x, r, y, steps, Math.max(1, Math.min(room - below, (steps.size() + 1) / 2))) + 4;
        if (!finds.isEmpty()) {
            c.text("Still to find", r[0], y, RED, false);
            column(x, r, y + 10, finds, below);
        }
    }

    /** {@code things} ({item, words}) in two columns of {@code lines} each, the last of them "and N more" when they do not all fit. */
    static int column(Ctx x, int[] r, int y, List<String[]> things, int lines) {
        UiCanvas c = x.c();
        int wide = (r[2] - r[0] - 6) / 2;
        for (int k = 0; k < things.size() && k < lines * 2; k++) {
            int lx = r[0] + k / lines * (wide + 6);
            int ly = y + k % lines * 10;
            if (k == lines * 2 - 1 && things.size() > lines * 2) {
                c.text(c.fit("and " + (things.size() - k) + " more", wide - 12), lx + 12, ly, FADED, false);
                break;
            }
            String item = things.get(k)[0];
            c.item(icon(item), lx, ly - 1, 9);
            c.text(c.fit(things.get(k)[1], wide - 12), lx + 12, ly, INK, false);
            x.hit((item.indexOf(':') < 0 ? "open:item:" : "name:") + item, lx, ly - 1, lx + wide, ly + 9);
        }
        return y + Math.min(lines, things.size()) * 10;
    }

    /** An item's name without what it says in brackets ("Logs (any wood)": "Logs"). */
    static String brief(String item) {
        String name = Seafood.title(item);
        int at = name.indexOf(" (");
        return at < 0 ? name : name.substring(0, at);
    }

    /** The most a plan is made for: dishes and pieces, and whole outfits. */
    static int most(String key) {
        return key != null && key.startsWith("outfit:") ? 16 : 64;
    }

    /**
     * The plan's foot: how many it plans for (- and +), and pinning it to the HUD as a shopping list; once pinned, whether the list is
     * shown on the HUD and whether it lists only what is still missing.
     */
    static void pinRow(Ctx x, int[] r) {
        UiCanvas c = x.c();
        State s = x.s();
        int by = r[3] - 11;
        int bx = r[0];
        // the quantity
        bx = chip(x, "-", "want:-", bx, by, false, s.want > 1);
        String n = Integer.toString(s.want);
        int nw = Math.max(12, c.width(n) + 4);
        c.centered(n, bx + nw / 2, by + 2, INK, false);
        bx += nw;
        bx = chip(x, "+", "want:+", bx, by, false, s.want < most(s.entry)) + 4;
        boolean pinned = s.entry.equals(s.pin);
        String label = pinned && s.pinCount == s.want ? "Unpin" : pinned ? "Pin x" + s.want : "Pin to screen";
        bx = chip(x, label, "pin", bx, by, pinned && s.pinCount == s.want, true) + 2;
        if (pinned) {
            bx = chip(x, s.pinShown ? "Hide" : "Show", "pin:shown", bx, by, false, true) + 2;
            if (bx + c.width("Missing only") + 8 <= r[2]) {
                chip(x, "Missing only", "pin:missing", bx, by, s.missingOnly, true);
            }
        }
    }

    /** A small button of the plan's foot: dark when {@code on}, faded when it cannot be pressed. Returns the x after it. */
    static int chip(Ctx x, String label, String key, int bx, int by, boolean on, boolean live) {
        UiCanvas c = x.c();
        int w = c.width(label) + 8;
        boolean over = live && x.over(key);
        c.fill(bx, by, bx + w, by + 11, on ? COVER : over ? PAPER_LINE : PAPER_SHADE);
        frame(c, bx, by, bx + w, by + 11, on ? COVER : live ? GOLD_DARK : PAPER_LINE);
        c.text(label, bx + 4, by + 2, on ? PAPER : live ? INK : PAPER_LINE, false);
        if (live) {
            x.hit(key, bx, by, bx + w, by + 11);
        }
        return bx + w;
    }

    /** The name of what the mouse is over, in a small dark label by it. */
    static void tooltip(Ctx x, Layout l) {
        String h = x.hover();
        if (h == null) {
            return;
        }
        String name = null;
        if (h.startsWith("open:")) {
            Entry e = entryOf(h.substring(5));
            name = e == null ? null : e.name();
        } else if (h.startsWith("name:")) {
            name = Seafood.title(h.substring(5));
        } else if (h.equals("toggle:sound")) {
            name = x.s().sound ? "Page sound: on" : "Page sound: off";
        } else if (h.equals("toggle:motion")) {
            name = x.s().motion ? "Page turning: on" : "Page turning: off (reduced motion)";
        }
        if (name == null) {
            return;
        }
        UiCanvas c = x.c();
        int w = c.width(name) + 6;
        int tx = Math.min(x.mx() + 8, l.width() - w - 2);
        int ty = Math.max(2, x.my() - 12);
        c.fill(tx, ty, tx + w, ty + 11, 0xF0100A08);
        frame(c, tx, ty, tx + w, ty + 11, GOLD_DARK);
        c.text(name, tx + 3, ty + 2, PAPER, false);
    }

    // ---- input

    /** A click on {@code at} (from {@link #at}); right click goes back. Returns "close" when the book is to close, else whether it acted. */
    public static String click(Layout l, State s, String at, int button) {
        if (button == 1) {
            return s.back() ? "back" : null;
        }
        if (at == null) {
            return null;
        }
        if (at.equals("close")) {
            return "close";
        }
        if (at.equals("back")) {
            s.back();
        } else if (at.equals("toggle:sound")) {
            s.sound = !s.sound;
        } else if (at.equals("toggle:motion")) {
            s.motion = !s.motion;
            s.turnedAt = -1.0;
        } else if (at.equals("clear")) {
            if (s.query.isEmpty()) {
                s.filter = -1;
            }
            s.query = "";
            s.scroll = 0;
        } else if (at.startsWith("tab:")) {
            s.history.push(s.snapshot());
            s.tab = Integer.parseInt(at.substring(4));
            s.chapter = -1;
            s.filter = -1;
            s.query = "";
            s.scroll = 0;
            s.cursor = -1;
            if (!l.spread()) {
                s.entry = null;
            }
        } else if (at.startsWith("filter:")) {
            int k = Integer.parseInt(at.substring(7));
            s.filter = s.filter == k ? -1 : k;
            s.scroll = 0;
            s.cursor = -1;
        } else if (at.startsWith("chip:")) {
            s.chapter = Integer.parseInt(at.substring(5));
            s.scroll = 0;
            s.cursor = -1;
        } else if (at.startsWith("row:")) {
            int i = Integer.parseInt(at.substring(4));
            List<Entry> list = entries(s);
            if (i < list.size()) {
                s.cursor = i;
                s.open(list.get(i).key());
            }
        } else if (at.startsWith("open:")) {
            s.open(at.substring(5));
        } else if (at.startsWith("alt:")) {
            s.recipe = Integer.parseInt(at.substring(4));
        } else if (at.equals("want:-") || at.equals("want:+")) {
            s.want = Math.max(1, Math.min(most(s.entry), s.want + (at.equals("want:+") ? 1 : -1)));
        } else if (at.equals("pin")) {
            if (s.entry.equals(s.pin) && s.pinCount == s.want) {
                s.pin = null;
            } else {
                s.pin = s.entry;
                s.pinCount = s.want;
                s.pinShown = true;
            }
        } else if (at.equals("pin:shown")) {
            s.pinShown = !s.pinShown;
        } else if (at.equals("pin:missing")) {
            s.missingOnly = !s.missingOnly;
        } else if (at.equals("plan")) {
            s.history.push(s.snapshot());
            s.planning = true;
            s.want = s.entry != null && s.entry.equals(s.pin) ? s.pinCount : 1;
        } else if (at.equals("mark")) {
            if (!s.marks.remove(s.entry)) {
                s.marks.add(s.entry);
            }
        } else if (at.equals("prev") || at.equals("next")) {
            scroll(l, s, at.equals("next") ? 8 : -8);
        } else {
            return null;
        }
        return "acted";
    }

    public static void scroll(Layout l, State s, int rows) {
        s.scroll = Math.max(0, s.scroll + rows);
    }

    /** A letter typed: into the search, which always takes what is typed (so typing never fires a move or a key of the game). */
    public static boolean typed(State s, char ch) {
        if (ch < 32 || ch == 127 || s.query.length() >= 40) {
            return false;
        }
        s.query += ch;
        s.scroll = 0;
        s.cursor = -1;
        return true;
    }

    /**
     * A key: Backspace erases, Escape goes back (a plan, the search, a page; "close" with nowhere to go back to), the arrows move through
     * the list and its pages, Enter opens the line under the cursor, Tab turns to the next tab.
     */
    public static String key(Layout l, State s, int code) {
        List<Entry> list;
        switch (code) {
            case 259 -> {
                if (!s.query.isEmpty()) {
                    s.query = s.query.substring(0, s.query.length() - 1);
                    s.scroll = 0;
                }
            }
            case 256 -> {
                if (s.planning) {
                    s.planning = false;
                } else if (!s.query.isEmpty()) {
                    s.query = "";
                    s.scroll = 0;
                } else if (!s.back()) {
                    if (!l.spread() && s.entry != null) {
                        s.entry = null;
                    } else {
                        return "close";
                    }
                }
            }
            case 264, 265 -> {
                list = entries(s);
                if (!list.isEmpty()) {
                    s.cursor = Math.max(0, Math.min(list.size() - 1, s.cursor + (code == 264 ? 1 : -1)));
                    if (s.cursor < s.scroll) {
                        s.scroll = s.cursor;
                    } else if (s.cursor >= s.scroll + 8) {
                        s.scroll = s.cursor - 7;
                    }
                }
            }
            case 257, 335 -> {
                list = entries(s);
                if (s.cursor >= 0 && s.cursor < list.size()) {
                    s.open(list.get(s.cursor).key());
                }
            }
            case 262 -> scroll(l, s, 8);
            case 263 -> scroll(l, s, -8);
            case 258 -> {
                s.tab = (s.tab + 1) % TABS.length;
                s.chapter = -1;
                s.filter = -1;
                s.query = "";
                s.scroll = 0;
                s.cursor = -1;
            }
            default -> {
                return null;
            }
        }
        return "acted";
    }
}
