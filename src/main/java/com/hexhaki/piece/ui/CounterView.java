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

import com.hexhaki.piece.fleet.ShipParts;
import com.hexhaki.piece.fleet.ShipType;
import com.hexhaki.piece.fleet.ShipTypes;
import com.hexhaki.piece.fleet.Shipwright;
import com.hexhaki.piece.fleet.Shipyard;
import java.util.ArrayList;
import java.util.List;
import java.util.function.ToIntFunction;

/**
 * The shipwright's counter, drawn (pure: previewed by tools/preview/UiPreview "counter", run by client/fleet/CounterScreen, which draws the
 * hull itself turning in the stage this leaves for it). The shipyard menu's parchment over the sea at dusk, the shipwright's name over it
 * and four tabs. Build a ship: the yard's hulls by size, the pirates' beside the Marines', the picked one's facts and the crafting grid
 * she is put together on, each part one has in it, what is missing in red; Launch puts her in the water at the yard's berth, from her
 * parts or as a finished ship in the pack. New ships: the same for the captains' designs (fleet/ShipType.design). Refit my ship: one's own ship at this dock (the hammer's menu without the hammer), and the hammer itself.
 * Next hull: her line's next hull, for that hull and the parts she carries more of, her old hull given back. A part under the mouse shows
 * how it is made on the stage; clicked, it stays there and its own parts can be looked into. Every button one cannot use is greyed, its
 * reason in red beside it.
 */
public final class CounterView {
    private CounterView() {
    }

    public static final String[] TABS = {"Build a ship", "New ships", "Refit my ship", "Next hull"};
    public static final int BUILD = 0;
    /** 1.8.9: the captains' designs, on a tab of their own beside the pirates' and the Marines' hulls. */
    public static final int NEW = 1;
    public static final int REFIT = 2;
    public static final int NEXT = 3;
    static final int LINE = 11;
    static final int GREEN = 0xFF2F6B2F;

    /**
     * One hull on the counter: her type, facts, the parts she takes, whether she is carried finished already, and why she cannot be
     * launched here ("" when she can).
     */
    public record Offer(String id, Shipyard.Facts facts, List<ShipyardView.Cost> cost, boolean finished, String why) {
    }

    /** What the counter shows. */
    public static final class State {
        public String keeper = "The Shipwright";
        /** The shipwright's last word (what a press did, or why not), and the clock it is read by (seconds). */
        public final YardWord word = new YardWord();
        public double clock;
        public int tab;
        public int pick;
        public boolean creative;
        public final List<Offer> hulls = new ArrayList<>();
        /** One's own ship at this dock (-1: none), why not, her name and hull, her condition (0..100), her facts. */
        public int ship = -1;
        public String shipWhy = "";
        public String shipName = "";
        public String shipHull = "";
        public String shipType = "";
        public int condition = 100;
        /** Her line's next hull (null: none), its facts, what it takes, the hull given back for it, why not now ("" when it can). */
        public String next;
        public Shipyard.Facts nextFacts;
        public List<ShipyardView.Cost> nextCost = List.of();
        public String back = "";
        public String nextWhy = "";
        /** How many of each ingredient of the ships' recipes one has (fleet/ShipParts.ingredients). */
        public final java.util.Map<String, Integer> stock = new java.util.HashMap<>();
        /** The parts looked into on the stage, the last one shown (empty: the ship is); the one under the mouse is shown over them. */
        public final List<String> open = new ArrayList<>();
        public List<ShipyardView.Cost> hammerCost = List.of();
        /** The hull the stage shows now (a type id; "" none) and whether the game drew her there last frame (else a sketch stands in). */
        public String staged = "";
        public boolean drawn;
        public double time;
    }

    /**
     * The counter filled from what the server found ({@code hulls} and why each cannot be launched, one's ship at the dock: her id, type
     * and name, {@code nextWhy}) and one's own inventory ({@code have}).
     */
    public static void fill(State s, String keeper, List<String> hulls, List<String> berthWhy, int shipId, ShipType ship, String shipName,
                            int condition, String shipWhy, String nextWhy, boolean creative, ToIntFunction<String> have) {
        s.keeper = keeper == null || keeper.isEmpty() ? "The Shipwright" : keeper;
        s.creative = creative;
        s.stock.clear();
        for (String id : ShipParts.ingredients()) {
            s.stock.put(id, creative ? Integer.MAX_VALUE : have.applyAsInt(id)); // creative pays nothing: nothing is missing
        }
        ToIntFunction<String> paid = creative ? m -> Integer.MAX_VALUE : have;
        s.hulls.clear();
        for (int i = 0; i < hulls.size(); i++) {
            ShipType t = ShipTypes.get(hulls.get(i));
            if (t == null) {
                continue;
            }
            s.hulls.add(new Offer(t.id, Shipyard.facts(t, "working"), ShipyardView.costs(ShipParts.cost(ShipParts.item(t.id)), paid),
                !creative && have.applyAsInt(ShipParts.item(t.id)) > 0, i < berthWhy.size() ? berthWhy.get(i) : ""));
        }
        s.pick = Math.max(0, Math.min(s.pick, s.hulls.size() - 1));
        s.hammerCost = ShipyardView.costs(Shipyard.hammerCost(), paid);
        s.shipWhy = shipWhy == null ? "" : shipWhy;
        s.nextWhy = nextWhy == null ? "" : nextWhy;
        s.condition = Math.max(0, Math.min(100, condition));
        ShipType bare = ship == null ? null : ship.bare;
        s.ship = ship == null ? -1 : shipId;
        s.shipType = ship == null ? "" : bare.id;
        ShipType next = ship == null || bare.upgradeTo == null ? null : ShipTypes.get(bare.upgradeTo);
        s.next = next == null ? null : next.id;
        s.nextFacts = next == null ? null : Shipyard.facts(next, "working");
        s.nextCost = next == null ? List.of() : ShipyardView.costs(Shipyard.tradeUp(bare, next), paid);
        s.back = next == null ? "" : Shipwright.materialName(ShipParts.hull(bare.id), 1).substring(2);
        if (ship != null) {
            s.shipHull = bare.name;
            s.shipName = shipName == null || shipName.isEmpty() ? bare.name : shipName;
        }
    }

    // ------------------------------------------------------------------------------------------------------ where things are

    /** The counter's parchment: wider than the other menus' (the stage beside the facts), within any screen. */
    public static CreationView.Layout layout(int width, int height) {
        int w = Math.min(520, width - 24);
        int h = Math.min(290, height - 40);
        int x0 = (width - w) / 2;
        int y0 = Math.max(26, (height - h) / 2 + 8);
        return new CreationView.Layout(width, height, x0, y0, x0 + w, y0 + h);
    }

    static int[] tab(CreationView.Layout l, int i) {
        int gap = 6;
        int w = Math.min(112, (l.x1() - l.x0() - 28 - gap * (TABS.length - 1)) / TABS.length);
        int total = TABS.length * w + (TABS.length - 1) * gap;
        int x = (l.x0() + l.x1()) / 2 - total / 2 + i * (w + gap);
        return new int[] {x, l.y0() + 32, x + w, l.y0() + 48};
    }

    /** The body under the tabs: x0, y0, x1, y1. */
    static int[] body(CreationView.Layout l) {
        return new int[] {l.x0() + 14, l.y0() + 56, l.x1() - 14, l.y1() - 30};
    }

    /** The stage, where the hull turns: x0, y0, x1, y1 (the screen draws her in it). */
    public static int[] stage(CreationView.Layout l) {
        int[] b = body(l);
        int w = Math.max(130, Math.min(236, (int) ((b[2] - b[0]) * 0.44)));
        return new int[] {b[0], b[1], b[0] + w, b[3]};
    }

    /** The column of words beside the stage. */
    static int[] column(CreationView.Layout l) {
        int[] b = body(l);
        int[] st = stage(l);
        return new int[] {st[2] + 10, b[1], b[2], b[3]};
    }

    static int[] close(CreationView.Layout l) {
        return new int[] {l.x1() - 102, l.y1() - 24, l.x1() - 12, l.y1() - 8};
    }

    /** The action's button at the foot of the column. */
    static int[] action(CreationView.Layout l) {
        int[] col = column(l);
        int w = col[2] - col[0] < 240 ? 78 : 104; // a small screen: room for its reason beside it
        return new int[] {col[2] - w, col[3] - 17, col[2], col[3] - 1};
    }

    /** Whether the open tab builds ships (Build a ship, New ships). */
    static boolean builds(State s) {
        return s.tab == BUILD || s.tab == NEW;
    }

    /** Whether hull {@code i} of the yard's is one the open tab shows: a design on New ships, any other on Build a ship. */
    static boolean here(State s, int i) {
        ShipType t = ShipTypes.get(s.hulls.get(i).id());
        return (t != null && t.design) == (s.tab == NEW);
    }

    /** The size of hull shown (a tier: the picked hull's). */
    static int size(State s) {
        return s.hulls.isEmpty() ? 1 : s.hulls.get(s.pick).facts().tier();
    }

    /** The open tab's hulls of the size shown, by their place among the yard's. */
    static List<Integer> shownHulls(State s) {
        List<Integer> out = new ArrayList<>();
        for (int i = 0; i < s.hulls.size(); i++) {
            if (s.hulls.get(i).facts().tier() == size(s) && here(s, i)) {
                out.add(i);
            }
        }
        return out;
    }

    /** The open tab's first hull of size {@code tier} (-1: none). */
    static int first(State s, int tier) {
        for (int i = 0; i < s.hulls.size(); i++) {
            if (s.hulls.get(i).facts().tier() == tier && here(s, i)) {
                return i;
            }
        }
        return -1;
    }

    /** The sizes' tabs over the hulls' cards. */
    static int[] sizeTab(CreationView.Layout l, int tier) {
        int[] col = column(l);
        int gap = 4;
        int w = (col[2] - col[0] - gap * (Shipyard.SIZES - 1)) / Shipyard.SIZES;
        int x = col[0] + (tier - 1) * (w + gap);
        return new int[] {x, col[1], x + w, col[1] + (roomy(l) ? 13 : 11)};
    }

    /** The cards' rows under the sizes: a tab has at most two hulls of a size, side by side. */
    static final int ROWS = 1;

    /** Whether the counter has room for a card's picture, the facts and the parts' names. */
    static boolean roomy(CreationView.Layout l) {
        return column(l)[3] - column(l)[1] >= 170;
    }

    /** The {@code k}-th card of the size shown: the pirates' hull on the left, the Marines' on the right; the designs in their own order. */
    static int[] card(CreationView.Layout l, int k) {
        int[] col = column(l);
        int gap = 6;
        int w = (col[2] - col[0] - gap) / 2;
        int h = roomy(l) ? 15 : 11;
        int x = col[0] + k % 2 * (w + gap);
        int y = sizeTab(l, 1)[3] + 3 + k / 2 * (h + 3);
        return new int[] {x, y, x + w, y + h};
    }

    /** A crafting grid's place {@code k} (0 to 8) in a grid whose corner is (x, y). */
    static int[] place(int x, int y, int size, int k) {
        return new int[] {x + k % 3 * size, y + k / 3 * size, x + k % 3 * size + size, y + k / 3 * size + size};
    }

    /** The picked hull's crafting grid, in the column: its corner and a place's size. */
    static int[] grid(CreationView.Layout l) {
        int size = roomy(l) ? 20 : 16;
        return new int[] {column(l)[0], action(l)[1] - 4 - 3 * size, size};
    }

    /** The parts her next hull takes (Next hull tab): place {@code i} of a row at the column's foot. */
    static int[] nextPlace(CreationView.Layout l, int i) {
        int[] col = column(l);
        int size = roomy(l) ? 22 : 17;
        int y = action(l)[1] - 5 - size;
        return new int[] {col[0] + i * (size + 4), y, col[0] + i * (size + 4) + size, y + size};
    }

    /** The recipe on the stage: its grid's corner and a place's size. */
    static int[] stageGrid(CreationView.Layout l) {
        int[] st = stage(l);
        return new int[] {st[0] + 8, st[1] + 20, roomy(l) ? 24 : 18};
    }

    static int[] back(CreationView.Layout l) {
        int[] st = stage(l);
        return new int[] {st[2] - 46, st[3] - 17, st[2] - 4, st[3] - 3};
    }

    /** The part the stage shows how to make: the one under the mouse, else the one looked into (null: the ship is on the stage). */
    static String shown(State s, String hover) {
        if (hover != null && hover.startsWith("part:")) {
            return hover.substring(5);
        }
        return s.open.isEmpty() ? null : s.open.get(s.open.size() - 1);
    }

    /** The part of recipe {@code of} at place {@code k}, as what a click there looks into ("part:hexhaki:ship_mast"; null: none). */
    static String look(String of, int k) {
        String[] g = ShipParts.grid(of);
        return g != null && ShipParts.made(g[k]) ? "part:" + g[k] : null;
    }

    /** The hammer's Buy button (Refit tab). */
    static int[] hammerButton(CreationView.Layout l) {
        int[] col = column(l);
        return new int[] {col[2] - 50, col[3] - 17, col[2], col[3] - 1};
    }

    /**
     * What is under the mouse: "tab:N", "size:N" (a tier), "pick:N", "part:ITEM" (a part in a recipe), "back" (from a part's recipe), "build", "refit",
     * "hammer", "next", "stage", "close", or null.
     */
    public static String at(CreationView.Layout l, State s, double x, double y) {
        for (int i = 0; i < TABS.length; i++) {
            if (CreationView.inside(tab(l, i), x, y)) {
                return "tab:" + i;
            }
        }
        if (CreationView.inside(close(l), x, y)) {
            return "close";
        }
        if (CreationView.inside(stage(l), x, y)) {
            if (s.open.isEmpty()) {
                return "stage";
            }
            int[] g = stageGrid(l);
            for (int k = 0; k < 9; k++) {
                if (CreationView.inside(place(g[0], g[1], g[2], k), x, y)) {
                    return look(shown(s, null), k);
                }
            }
            return CreationView.inside(back(l), x, y) ? "back" : null;
        }
        if (builds(s)) {
            for (int tier = 1; tier <= Shipyard.SIZES; tier++) {
                if (first(s, tier) >= 0 && CreationView.inside(sizeTab(l, tier), x, y)) {
                    return "size:" + tier;
                }
            }
            List<Integer> shown = shownHulls(s);
            for (int k = 0; k < shown.size(); k++) {
                if (CreationView.inside(card(l, k), x, y)) {
                    return "pick:" + shown.get(k);
                }
            }
            int[] g = grid(l);
            for (int k = 0; k < 9 && !s.hulls.isEmpty(); k++) {
                if (CreationView.inside(place(g[0], g[1], g[2], k), x, y)) {
                    return look(ShipParts.item(s.hulls.get(s.pick).id()), k);
                }
            }
            if (CreationView.inside(action(l), x, y)) {
                return "build";
            }
        } else if (s.tab == REFIT) {
            if (s.ship >= 0 && CreationView.inside(refitButton(l, s), x, y)) {
                return "refit";
            }
            if (CreationView.inside(hammerButton(l), x, y)) {
                return "hammer";
            }
        } else {
            for (int i = 0; i < s.nextCost.size(); i++) {
                if (CreationView.inside(nextPlace(l, i), x, y)) {
                    return "part:" + s.nextCost.get(i).material();
                }
            }
            if (CreationView.inside(action(l), x, y)) {
                return "next";
            }
        }
        return null;
    }

    /** What the refit covers (the Refit tab's words). */
    static final String REFIT_WORDS = "Her fittings, her rig (a topsail for a starter), her look, paint and flag: the hammer's work, here at the dock.";

    /**
     * The Refit tab's button: under its words where they end (its name, her hull and condition over them: 39 pixels, the words 10 a
     * line, as many lines as they take at the column's width, at most four), never into the hammer's row.
     */
    static int[] refitButton(CreationView.Layout l, State s) {
        int[] col = column(l);
        int lines = Math.min(4, Math.max(1, (int) Math.ceil(REFIT_WORDS.length() * 5.2 / Math.max(60, col[2] - col[0]))));
        int y = Math.min(col[1] + 4 + 39 + lines * 10 + 4, hammerTop(l) - 24);
        return new int[] {col[2] - 104, y, col[2], y + 16};
    }

    static int hammerTop(CreationView.Layout l) {
        return column(l)[3] - 44;
    }

    /** Whether the tab's action may be asked now (the server checks it all again). */
    public static boolean enabled(State s, String what) {
        return switch (what) {
            case "build" -> !s.hulls.isEmpty() && s.hulls.get(s.pick).why().isEmpty()
                && (s.hulls.get(s.pick).finished() || affordable(s, s.hulls.get(s.pick).cost()));
            case "refit" -> s.ship >= 0;
            case "hammer" -> affordable(s, s.hammerCost);
            case "next" -> s.ship >= 0 && s.next != null && s.nextWhy.isEmpty() && affordable(s, s.nextCost);
            default -> true;
        };
    }

    static boolean affordable(State s, List<ShipyardView.Cost> cost) {
        if (s.creative) {
            return true;
        }
        for (ShipyardView.Cost c : cost) {
            if (!c.enough()) {
                return false;
            }
        }
        return true;
    }

    /** Why the tab's action cannot be asked now ("" when it can). */
    public static String why(State s, String what) {
        switch (what) {
            case "build" -> {
                if (s.hulls.isEmpty()) {
                    return "This yard builds no ships";
                }
                Offer o = s.hulls.get(s.pick);
                return !o.why().isEmpty() ? o.why() : o.finished() || affordable(s, o.cost()) ? "" : "Parts still missing";
            }
            case "next" -> {
                if (s.ship < 0) {
                    return s.shipWhy;
                }
                if (s.next == null) {
                    return "She is the last of her line";
                }
                return !s.nextWhy.isEmpty() ? s.nextWhy : affordable(s, s.nextCost) ? "" : "Parts still missing";
            }
            case "hammer" -> {
                return affordable(s, s.hammerCost) ? "" : "Not enough materials";
            }
            default -> {
                return s.ship < 0 ? s.shipWhy : "";
            }
        }
    }

    /** The hull the stage shows on the tab open now ("" none). */
    public static String staged(State s) {
        if (!s.open.isEmpty()) {
            return "";
        }
        if (builds(s)) {
            return s.hulls.isEmpty() ? "" : s.hulls.get(s.pick).id();
        }
        if (s.tab == NEXT && s.next != null) {
            return s.next;
        }
        return s.ship >= 0 ? s.shipType : "";
    }

    /** Tab {@code tab} opened: on one that builds, the hull picked is one of its own, of the size picked before where it has one. */
    public static void open(State s, int tab) {
        int tier = size(s);
        s.tab = tab;
        s.open.clear();
        if (builds(s) && !s.hulls.isEmpty() && !here(s, s.pick)) {
            for (int k = 0; k <= Shipyard.SIZES; k++) {
                int at = first(s, k == 0 ? tier : k);
                if (at >= 0) {
                    s.pick = at;
                    break;
                }
            }
        }
    }

    /** A click: true if it changed the counter here (the screen sends what asks the server). */
    public static boolean click(State s, String what) {
        if (what == null) {
            return false;
        }
        if (what.startsWith("tab:")) {
            open(s, Math.max(0, Math.min(TABS.length - 1, Integer.parseInt(what.substring(4)))));
            return true;
        }
        if (what.startsWith("size:")) {
            int tier = Integer.parseInt(what.substring(5));
            if (tier != size(s) && first(s, tier) >= 0) {
                s.pick = first(s, tier);
                s.open.clear();
            }
            return true;
        }
        if (what.startsWith("pick:")) {
            s.pick = Math.max(0, Math.min(s.hulls.size() - 1, Integer.parseInt(what.substring(5))));
            s.open.clear();
            return true;
        }
        if (what.startsWith("part:")) {
            String part = what.substring(5);
            int at = s.open.indexOf(part);
            if (at >= 0) {
                s.open.subList(at + 1, s.open.size()).clear(); // (looked into already: back to it)
            } else {
                s.open.add(part);
            }
            return true;
        }
        if (what.equals("back")) {
            if (!s.open.isEmpty()) {
                s.open.remove(s.open.size() - 1);
            }
            return true;
        }
        return false;
    }

    // ------------------------------------------------------------------------------------------------------ drawing

    public static void draw(UiCanvas c, CreationView.Layout l, State s, String hover, double time) {
        s.time = time;
        String part = shown(s, hover);
        s.staged = part == null ? staged(s) : "";
        int horizon = l.height() * 2 / 3;
        PirateUi.sky(c, 0, 0, l.width(), horizon, time);
        PirateUi.sea(c, 0, horizon, l.width(), l.height(), time, PirateUi.SEA_TOP, PirateUi.SEA_LOW, PirateUi.CREST);
        c.bigCentered("SHIPWRIGHT", (l.x0() + l.x1()) / 2, Math.max(4, l.y0() - 24), PirateUi.GOLD, true, 2.0F);
        PirateUi.parchment(c, l.x0(), l.y0(), l.x1(), l.y1());
        int cx = (l.x0() + l.x1()) / 2;
        c.bigCentered(c.fit(s.keeper, (int) ((l.x1() - l.x0() - 20) / 1.35F)), cx, l.y0() + 8, PirateUi.INK, false, 1.35F);
        c.centered(c.fit("Build a ship from her parts, refit her, trade her up to the next hull", l.x1() - l.x0() - 20), cx, l.y0() + 21,
            PirateUi.INK_SOFT, false);
        for (int i = 0; i < TABS.length; i++) {
            int[] t = tab(l, i);
            PirateUi.ropeButton(c, t[0], t[1], t[2], t[3], c.fit(TABS[i], t[2] - t[0] - 6), ("tab:" + i).equals(hover) || s.tab == i, true);
        }
        stageBack(c, l, s, part, time);
        if (part != null) {
            recipe(c, l, s, part, hover);
        }
        if (builds(s)) {
            build(c, l, s, hover);
        } else if (s.tab == REFIT) {
            refit(c, l, s, hover);
        } else {
            next(c, l, s, hover);
        }
        int[] close = close(l);
        PirateUi.ropeButton(c, close[0], close[1], close[2], close[3], "Done", "close".equals(hover), true);
        String foot = s.creative ? "Creative: nothing costs anything" : "";
        c.text(c.fit(foot, close[0] - l.x0() - 22), l.x0() + 16, l.y1() - 20, PirateUi.INK_SOFT, false);
        s.word.draw(c, l.x0(), close[0] - 6, l.y1(), s.clock);
    }

    /** The stage: a window on the sea at dusk, framed in wood; a sketch of a ship where the game has not drawn her. */
    static void stageBack(UiCanvas c, CreationView.Layout l, State s, String part, double time) {
        int[] st = stage(l);
        c.fill(st[0] - 2, st[1] - 2, st[2] + 2, st[3] + 2, PirateUi.WOOD_DARK);
        c.fill(st[0] - 1, st[1] - 1, st[2] + 1, st[3] + 1, PirateUi.WOOD);
        int horizon = st[1] + (st[3] - st[1]) * 3 / 5;
        c.gradient(st[0], st[1], st[2], horizon, PirateUi.SKY_TOP, PirateUi.SKY_LOW);
        c.gradient(st[0], horizon, st[2], st[3], PirateUi.SEA_TOP, PirateUi.SEA_LOW);
        c.fill(st[0], horizon, st[2], horizon + 1, 0x60FFE0B0);
        for (int row = 0; row < 5; row++) {
            int y = horizon + 4 + row * 6 + row * row;
            if (y >= st[3] - 1) {
                break;
            }
            double spacing = 22 + row * 5;
            double offset = (time * (5 + row * 2) + row * 11) % spacing;
            for (double x = st[0] + offset; x < st[2] - 4; x += spacing) {
                int x1 = (int) Math.min(st[2], x + 6 + row * 2);
                c.fill((int) x, y, x1, y + 1, 0x50C8E4F4);
            }
        }
        if (!s.drawn && !s.staged.isEmpty()) {
            ShipType t = ShipTypes.get(s.staged);
            boolean marine = "marine".equals(t.side);
            // the sketch's mast tops and flag reach 98 hundredths of its size over its keel: kept inside the stage
            float size = Math.min(st[2] - st[0] - 30, (horizon + 10 - st[1] - 8) / 0.98F);
            PirateUi.ship(c, (st[0] + st[2]) / 2.0F, horizon + 10, size, time, marine ? 0xFFE8EEF4 : 0xFF3A2414,
                marine ? PirateUi.SAIL : 0xFFE9DFC8, marine ? PirateUi.BLUE : 0xFF161616, marine);
        }
        if (!s.staged.isEmpty()) {
            String name = ShipTypes.get(s.staged).name;
            c.fill(st[0], st[3] - 13, st[2], st[3], 0x80000000);
            c.centered(c.fit(name, st[2] - st[0] - 6), (st[0] + st[2]) / 2, st[3] - 11, 0xFFF4E2C0, false);
        } else if (part == null) {
            c.centered("No ship here", (st[0] + st[2]) / 2, (st[1] + st[3]) / 2 - 4, 0xFFF4E2C0, true);
        }
    }

    /** A side's colour (a pirate's dark crimson: the bright red is for what is missing). */
    static int sideColour(String side) {
        return "marine".equals(side) ? PirateUi.BLUE : PirateUi.CRIMSON;
    }

    static String sideName(String side) {
        return "marine".equals(side) ? "Marine" : "Pirate";
    }

    /** The labels of the facts' table, and the room between a label and its value. */
    static final String[] LABELS = {"Faction", "Class", "Hull", "Seats", "Gun mounts", "Rooms", "Sails", "Handling", "Returned", "Keeps"};

    /** Where the values of the facts' table start (the widest label and a gap). */
    static int valueX(UiCanvas c, int x) {
        int w = 0;
        for (String label : LABELS) {
            w = Math.max(w, c.width(label));
        }
        return x + w + 10;
    }

    /** One row of the facts' table: its label soft, its value in ink; returns the y after it. */
    static int row(UiCanvas c, String label, String value, int x, int y, int maxX, int colour) {
        int vx = valueX(c, x);
        c.text(label, x, y, PirateUi.INK_SOFT, false);
        for (String line : lines(c, value, maxX - vx, 2)) {
            c.text(line, vx, y, colour, false); // a long value runs on to a second line
            y += LINE;
        }
        return y;
    }

    /**
     * Her facts from y; returns the y after them. Roomy: a labelled table, a row each (faction, class, hull, seats, gun mounts,
     * fittings, sails, handling); else four packed lines.
     */
    static int facts(UiCanvas c, Shipyard.Facts f, int x, int y, int maxX, boolean roomy) {
        int w = maxX - x;
        if (roomy) {
            y = row(c, "Faction", sideName(f.side()), x, y, maxX, sideColour(f.side()));
            y = row(c, "Class", ShipyardView.tierName(f.tier()) + " (tier " + f.tier() + ")", x, y, maxX, PirateUi.INK);
            y = row(c, "Hull", f.length() + " \u00d7 " + f.beam() + " blocks", x, y, maxX, PirateUi.INK);
            y = row(c, "Seats", String.valueOf(f.seats()), x, y, maxX, PirateUi.INK);
            y = row(c, "Gun mounts", f.mounts() + ", empty: cannon kits fit them", x, y, maxX, PirateUi.INK);
            y = row(c, "Rooms", count(f.floors(), "floor") + ", " + f.squares() + " squares to furnish as you like; a bench and a stove",
                x, y, maxX, PirateUi.INK);
            y = row(c, "Sails", f.sails(), x, y, maxX, PirateUi.INK);
            return row(c, "Handling", f.handling(), x, y, maxX, PirateUi.INK);
        }
        c.text(c.fit(sideName(f.side()) + " " + ShipyardView.tierName(f.tier()).toLowerCase(java.util.Locale.ROOT) + "  \u00b7  " + f.length()
            + " \u00d7 " + f.beam() + " blocks", w), x, y, PirateUi.INK, false);
        y += LINE;
        c.text(c.fit((f.seats() > 0 ? count(f.seats(), "seat") + "  \u00b7  " : "") + count(f.mounts(), "gun mount") + "  \u00b7  " + count(f.floors(), "floor")
            + "  \u00b7  " + f.squares() + " squares", w), x, y, PirateUi.INK_SOFT, false);
        y += LINE;
        c.text(c.fit(f.sails(), w), x, y, PirateUi.INK_SOFT, false);
        y += LINE;
        c.text(c.fit("Full sail: " + f.handling(), w), x, y, PirateUi.INK_SOFT, false);
        return y + LINE;
    }

    /** "1 berth", "8 chests". */
    static String count(int n, String one) {
        return n + " " + one + (n == 1 ? "" : "s");
    }

    /** "Price: 20 planks, 4 iron ingots, ..." over as many lines as it takes (what is missing in red); returns the y after it. */
    static int price(UiCanvas c, String label, List<ShipyardView.Cost> cost, int x, int y, int maxX) {
        return price(c, label, cost, x, y, maxX, false);
    }

    /** The same, {@code table}: its label soft in the facts' label column, the parts in the value column. */
    static int price(UiCanvas c, String label, List<ShipyardView.Cost> cost, int x, int y, int maxX, boolean table) {
        c.text(label, x, y, table ? PirateUi.INK_SOFT : PirateUi.INK, false);
        int from = table ? valueX(c, x) : x + c.width(label) + 4;
        int at = from;
        for (int i = 0; i < cost.size(); i++) {
            ShipyardView.Cost part = cost.get(i);
            String text = part.text() + (i + 1 < cost.size() ? "," : "");
            int w = c.width(text);
            if (at + w > maxX && at > from) {
                y += LINE;
                at = from;
            }
            c.text(text, at, y, part.enough() ? PirateUi.INK_SOFT : PirateUi.RED, false);
            at += w + 4;
        }
        if (cost.isEmpty()) {
            c.text("nothing", at, y, PirateUi.INK_SOFT, false);
        }
        return y + LINE;
    }

    /** The action button and, when it cannot be used, its reason in red beside it. */
    static void actionButton(UiCanvas c, CreationView.Layout l, State s, String what, String label, int[] b, String hover) {
        boolean on = enabled(s, what);
        PirateUi.ropeButton(c, b[0], b[1], b[2], b[3], label, what.equals(hover) && on, on);
        if (!on) {
            int[] col = column(l);
            String why = why(s, what);
            if (!why.isEmpty()) {
                int w = b[0] - col[0] - 6;
                List<String> lines = lines(c, why, w, 3);
                int y = (b[1] + b[3]) / 2 - lines.size() * 9 / 2;
                for (String line : lines) {
                    c.text(line, col[0], y, PirateUi.RED, false);
                    y += 9;
                }
            }
        }
    }

    /** {@code text} broken into at most {@code most} lines of {@code width} (the last cut short with "..."). */
    static List<String> lines(UiCanvas c, String text, int width, int most) {
        List<String> out = new ArrayList<>();
        StringBuilder line = new StringBuilder();
        String[] words = text.split(" ");
        for (int i = 0; i < words.length; i++) {
            String tried = line.length() == 0 ? words[i] : line + " " + words[i];
            if (c.width(tried) > width && line.length() > 0) {
                if (out.size() == most - 1) {
                    StringBuilder rest = new StringBuilder(line);
                    for (int j = i; j < words.length; j++) {
                        rest.append(' ').append(words[j]);
                    }
                    out.add(c.fit(rest.toString(), width));
                    return out;
                }
                out.add(line.toString());
                line = new StringBuilder(words[i]);
            } else {
                line = new StringBuilder(tried);
            }
        }
        if (line.length() > 0) {
            out.add(c.fit(line.toString(), width));
        }
        return out;
    }

    /**
     * A crafting grid at (x, y), its places {@code size} square: each ingredient's icon (a tag's by its commonest item), one that is missing
     * on red (none when {@code done}: the thing itself is there); {@code hover}'s part framed in gold.
     */
    static void crafting(UiCanvas c, State s, String item, int x, int y, int size, String hover, boolean done) {
        String[] g = ShipParts.grid(item);
        java.util.Map<String, Integer> left = new java.util.HashMap<>(s.stock);
        c.fill(x - 2, y - 2, x + 3 * size + 2, y + 3 * size + 2, PirateUi.WOOD_DARK);
        for (int k = 0; k < 9; k++) {
            int[] p = place(x, y, size, k);
            boolean empty = g[k].isEmpty();
            boolean enough = done || empty || left.merge(g[k], -1, Integer::sum) >= 0;
            slot(c, p, empty ? null : g[k], enough, !empty && ("part:" + g[k]).equals(hover));
        }
    }

    static void slot(UiCanvas c, int[] p, String id, boolean enough, boolean hover) {
        c.fill(p[0], p[1], p[2], p[3], hover ? PirateUi.GOLD : 0xFF7A6040);
        c.fill(p[0] + 1, p[1] + 1, p[2] - 1, p[3] - 1, enough ? 0xFFC9B58A : 0xFFC98A76);
        if (id != null) {
            int icon = Math.min(16, p[2] - p[0] - 2);
            c.item(sample(id), (p[0] + p[2] - icon) / 2, (p[1] + p[3] - icon) / 2, icon);
        }
    }

    /** The item a slot shows for an ingredient. */
    static String sample(String id) {
        return switch (id) {
            case Shipwright.PLANKS -> "minecraft:oak_planks";
            case Shipwright.LOGS -> "minecraft:oak_log";
            case Shipwright.WOOL -> "minecraft:white_wool";
            default -> id;
        };
    }

    /** How a part is made, on the stage: its name, its crafting grid, what it takes (what is missing in red) and what it is. */
    static void recipe(UiCanvas c, CreationView.Layout l, State s, String part, String hover) {
        int[] st = stage(l);
        c.fill(st[0], st[1], st[2], st[3], 0xE0241A10);
        ShipParts.Made made = ShipParts.part(part);
        c.text(c.fit(made == null ? "" : made.name(), st[2] - st[0] - 16), st[0] + 8, st[1] + 6, PirateUi.GOLD, true);
        int[] g = stageGrid(l);
        crafting(c, s, part, g[0], g[1], g[2], hover != null && !s.open.isEmpty() && part.equals(s.open.get(s.open.size() - 1)) ? hover : null, false);
        int x = g[0] + 3 * g[2] + 8;
        int y = g[1];
        for (Shipwright.Part need : ShipParts.cost(part)) {
            boolean enough = s.stock.getOrDefault(need.material(), 0) >= need.count();
            for (String line : lines(c, Shipwright.materialName(need.material(), need.count()), st[2] - 4 - x, 2)) {
                c.text(line, x, y, enough ? 0xFFF4E2C0 : 0xFFFF9C86, false);
                y += 10;
            }
        }
        y = Math.max(y, g[1] + 3 * g[2] + 2) + 4;
        int foot = s.open.isEmpty() ? st[3] - 4 : back(l)[1] - 2;
        if (made != null) {
            List<String> note = lines(c, made.note(), st[2] - st[0] - 16, 3);
            for (String line : y + note.size() * 10 <= foot + 1 ? note : List.<String>of()) { // (a small stage: no room for it)
                c.text(line, st[0] + 8, y, 0xFFD8C49A, false);
                y += 10;
            }
        }
        if (roomy(l) && y + 12 <= foot) {
            c.text(c.fit("Made at a crafting table", st[2] - st[0] - 16), st[0] + 8, y + 2, 0xFFA8946C, false);
        }
        if (!s.open.isEmpty()) {
            int[] b = back(l);
            PirateUi.ropeButton(c, b[0], b[1], b[2], b[3], "Back", "back".equals(hover), true);
        }
    }

    static void build(UiCanvas c, CreationView.Layout l, State s, String hover) {
        int[] col = column(l);
        if (s.hulls.isEmpty()) {
            c.text("This yard builds no ships.", col[0], col[1] + 6, PirateUi.INK_SOFT, false);
            return;
        }
        boolean roomy = roomy(l);
        for (int tier = 1; tier <= Shipyard.SIZES; tier++) {
            int[] r = sizeTab(l, tier);
            boolean on = tier == size(s);
            boolean over = ("size:" + tier).equals(hover);
            c.fill(r[0], r[1], r[2], r[3], on ? PirateUi.WOOD : over ? 0xFFF3E6C6 : 0xFFDCC896);
            PirateUi.border(c, r[0], r[1], r[2], r[3], on ? PirateUi.GOLD : 0xFFB59A68);
            c.centered(c.fit(ShipyardView.tierName(tier), r[2] - r[0] - 4), (r[0] + r[2]) / 2, (r[1] + r[3]) / 2 - 4, on ? 0xFFF4E2C0
                : first(s, tier) < 0 ? 0xFFB59A68 : PirateUi.INK_SOFT, false);
        }
        List<Integer> shown = shownHulls(s);
        for (int k = 0; k < shown.size(); k++) {
            int i = shown.get(k);
            int[] r = card(l, k);
            Offer o = s.hulls.get(i);
            boolean on = i == s.pick;
            boolean over = ("pick:" + i).equals(hover);
            c.fill(r[0], r[1], r[2], r[3], on ? 0xFFF7EBCB : over ? 0xFFF3E6C6 : 0xFFE6D5AE);
            PirateUi.border(c, r[0], r[1], r[2], r[3], on ? PirateUi.GOLD : 0xFFB59A68);
            c.fill(r[0] + 1, r[1] + 1, r[0] + 3, r[3] - 1, sideColour(o.facts().side()));
            c.text(c.fit(o.facts().name(), r[2] - r[0] - 9), r[0] + 6, (r[1] + r[3]) / 2 - 4, on ? PirateUi.INK : PirateUi.INK_SOFT, false);
        }
        Offer o = s.hulls.get(s.pick);
        int[] g = grid(l);
        int y = card(l, 2 * (ROWS - 1))[3] + 5;
        if (roomy) {
            y = facts(c, o.facts(), col[0], y, col[2], false);
        }
        crafting(c, s, ShipParts.item(o.id()), g[0], g[1], g[2], hover, o.finished());
        // her parts by name beside the grid, what is missing in red
        int x = g[0] + 3 * g[2] + 9;
        int step = roomy ? 9 : 8;
        int most = Math.max(1, 3 * g[2] / step);
        int columns = (o.cost().size() + most - 1) / most;
        int w = (col[2] - x) / Math.max(1, columns);
        for (int i = 0; i < o.cost().size(); i++) {
            ShipyardView.Cost part = o.cost().get(i);
            c.text(c.fit(part.text(), w - 3), x + i / most * w, g[1] + i % most * step, part.enough() || o.finished() ? PirateUi.INK_SOFT
                : PirateUi.RED, false);
        }
        actionButton(c, l, s, "build", o.finished() ? "Launch her" : roomy ? "Build & launch" : "Build", action(l), hover);
        if (enabled(s, "build")) {
            int[] b = action(l);
            String word = o.finished() ? "Finished, in the pack" : "Launched at this yard's berth";
            c.text(c.fit(word, b[0] - col[0] - 6), col[0], (b[1] + b[3]) / 2 - 4, GREEN, false);
        }
    }

    static void refit(UiCanvas c, CreationView.Layout l, State s, String hover) {
        int[] col = column(l);
        int w = col[2] - col[0];
        int y = col[1] + 4;
        if (s.ship >= 0) {
            c.text("Moored at this dock", col[0], y, PirateUi.INK_SOFT, false);
            y += LINE;
            c.bigText(c.fit(s.shipName, (int) (w / 1.2F)), col[0], y, PirateUi.INK, false, 1.2F);
            y += 13;
            c.text(c.fit((s.shipName.equals(s.shipHull) ? "" : s.shipHull + "  ·  ") + "hull " + s.condition + "%", w), col[0], y,
                s.condition < 50 ? PirateUi.RED : PirateUi.INK_SOFT, false);
            y += LINE + 3;
            int[] rb = refitButton(l, s);
            int room = (rb[1] - 2 - y) / 10;
            List<String> words = room < 1 ? List.of() : lines(c, REFIT_WORDS, w, room); // a small screen: the button says it
            for (String line : words) {
                c.text(line, col[0], y, PirateUi.INK_SOFT, false);
                y += 10;
            }
            PirateUi.ropeButton(c, rb[0], rb[1], rb[2], rb[3], "Open the refit", "refit".equals(hover), true);
        } else {
            List<String> words = lines(c, s.shipWhy, w, 2);
            for (String line : words) {
                c.text(line, col[0], y, PirateUi.RED, false);
                y += 10;
            }
            y += 4;
            for (String line : lines(c, "Sail her in near the yard, or build one: she is launched here.", w, 3)) {
                c.text(line, col[0], y, PirateUi.INK_SOFT, false);
                y += 10;
            }
        }
        // the hammer: the same work anywhere, by one's own ship
        int top = hammerTop(l);
        c.fill(col[0], top - 4, col[2], top - 3, 0x40603818);
        c.text(c.fit("Shipwright's Hammer: work on her anywhere", w), col[0], top, PirateUi.INK, false);
        int[] hb = hammerButton(l);
        price(c, "", s.hammerCost, col[0] - 4, top + 13, hb[0] - 6);
        boolean on = enabled(s, "hammer");
        PirateUi.ropeButton(c, hb[0], hb[1], hb[2], hb[3], "Buy", "hammer".equals(hover) && on, on);
    }

    static void next(UiCanvas c, CreationView.Layout l, State s, String hover) {
        int[] col = column(l);
        int w = col[2] - col[0];
        int y = col[1] + 4;
        if (s.ship < 0) {
            for (String line : lines(c, s.shipWhy, w, 2)) {
                c.text(line, col[0], y, PirateUi.RED, false);
                y += 10;
            }
            y += 4;
            for (String line : lines(c, "Sail her to this dock to trade her up to her line's next hull.", w, 3)) {
                c.text(line, col[0], y, PirateUi.INK_SOFT, false);
                y += 10;
            }
            return;
        }
        if (s.next == null) {
            c.text(c.fit(s.shipName, w), col[0], y, PirateUi.INK, false);
            c.text(c.fit("She is the last and largest of her line.", w), col[0], y + LINE, PirateUi.INK_SOFT, false);
            return;
        }
        boolean roomy = roomy(l);
        if (roomy) {
            c.text(c.fit("Next of her line, for " + s.shipName + ":", w), col[0], y, PirateUi.INK_SOFT, false);
            y += LINE + 2; // (a small screen: the stage's caption names her)
        }
        y = facts(c, s.nextFacts, col[0], y, col[2], false);
        if (roomy) {
            y = row(c, "Keeps", "her name, flag, paint, furniture and fittings", col[0], y + 4, col[2], PirateUi.INK);
            row(c, "Returned", "her " + s.back, col[0], y, col[2], GREEN);
        } else {
            c.text(c.fit("Her " + s.back + " comes back", w), col[0], y, GREEN, false);
        }
        int[] end = null;
        for (int i = 0; i < s.nextCost.size(); i++) {
            ShipyardView.Cost part = s.nextCost.get(i);
            int[] p = nextPlace(l, i);
            slot(c, p, part.material(), part.enough(), ("part:" + part.material()).equals(hover));
            end = p;
        }
        if (end != null) {
            int x = end[2] + 7;
            List<String> words = new ArrayList<>();
            for (ShipyardView.Cost part : s.nextCost) {
                words.add(part.text());
            }
            List<String> said = lines(c, String.join(", ", words), col[2] - x, 2);
            int at = (end[1] + end[3]) / 2 - said.size() * 9 / 2;
            for (String line : said) {
                c.text(line, x, at, affordable(s, s.nextCost) ? PirateUi.INK_SOFT : PirateUi.RED, false);
                at += 9;
            }
        }
        actionButton(c, l, s, "next", "Trade up", action(l), hover);
    }
}
