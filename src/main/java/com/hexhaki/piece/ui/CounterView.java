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

import com.hexhaki.piece.fleet.ShipType;
import com.hexhaki.piece.fleet.ShipTypes;
import com.hexhaki.piece.fleet.Shipwright;
import com.hexhaki.piece.fleet.Shipyard;
import java.util.ArrayList;
import java.util.List;
import java.util.function.ToIntFunction;

/**
 * 5.1.2 (the pack's prompt: "On interaction open a server-backed menu with three actions: Buy a starter, Refit my ship, and Commission
 * the next hull. Show faction, name, scale, seats, gun mounts, sail plan, expected handling, total price, trade allowance and unlock
 * conditions. Orbit the actual hull and rig in the preview. Tie each disabled action to its reason"): the shipwright's counter, drawn
 * (pure: previewed by tools/preview/UiPreview "counter", run by client/fleet/CounterScreen, which draws the hull itself turning in the
 * stage this leaves for it). The shipyard menu's parchment over the sea at dusk, the shipwright's name over it and three tabs: Buy a
 * starter (each starter's card, her facts, her price, her berth), Refit my ship (one's own ship at this dock: the hammer's menu without
 * the hammer; and the hammer itself for sale) and Commission (her line's next hull, its price less her trade-in, what it asks).
 * Every cost is in materials, what is missing in red; every button one cannot use is greyed, its reason in red beside it.
 */
public final class CounterView {
    private CounterView() {
    }

    public static final String[] TABS = {"Buy a starter", "Refit my ship", "Commission"};
    public static final int BUY = 0;
    public static final int REFIT = 1;
    public static final int COMMISSION = 2;
    static final int LINE = 11;
    static final int GREEN = 0xFF2F6B2F;

    /** One starter on the counter: her type, facts, price and why she cannot be launched here ("" when she can). */
    public record Offer(String id, Shipyard.Facts facts, List<ShipyardView.Cost> cost, String why) {
    }

    /** What the counter shows. */
    public static final class State {
        public String keeper = "The Shipwright";
        public int tab;
        public int pick;
        public boolean creative;
        public final List<Offer> starters = new ArrayList<>();
        /** One's own ship at this dock (-1: none), why not, her name and hull, her condition (0..100), her facts. */
        public int ship = -1;
        public String shipWhy = "";
        public String shipName = "";
        public String shipHull = "";
        public String shipType = "";
        public int condition = 100;
        /** Her line's next hull (null: none), its facts, price, what the trade-in saves, why it cannot be commissioned ("" when it can). */
        public String next;
        public Shipyard.Facts nextFacts;
        public List<ShipyardView.Cost> nextCost = List.of();
        public List<String> saved = List.of();
        public String commissionWhy = "";
        /** What her next hull asks of one's standing ("no renown", "a bounty of ..."), and whether one has it. */
        public String needs = "";
        public boolean needsMet = true;
        public List<ShipyardView.Cost> hammerCost = List.of();
        /** The hull the stage shows now (a type id; "" none) and whether the game drew her there last frame (else a sketch stands in). */
        public String staged = "";
        public boolean drawn;
        public double time;
    }

    /**
     * The counter filled from what the server found ({@code starters} and why each cannot be launched, one's ship at the dock: her id,
     * type, name and rig, {@code commissionWhy}, the standings) and one's own inventory ({@code have}).
     */
    public static void fill(State s, String keeper, List<String> starters, List<String> berthWhy, int shipId, ShipType ship, String shipName,
                            int condition, String rig, String shipWhy, String commissionWhy, int standing, int brig, int flagship,
                            boolean creative, ToIntFunction<String> have) {
        s.keeper = keeper == null || keeper.isEmpty() ? "The Shipwright" : keeper;
        s.creative = creative;
        if (creative) {
            have = m -> Integer.MAX_VALUE; // creative pays nothing: nothing is missing
        }
        s.starters.clear();
        for (int i = 0; i < starters.size(); i++) {
            ShipType t = ShipTypes.get(starters.get(i));
            s.starters.add(new Offer(t.id, Shipyard.facts(t, "working"), ShipyardView.costs(Shipyard.starterCost(t), have),
                i < berthWhy.size() ? berthWhy.get(i) : ""));
        }
        s.pick = Math.max(0, Math.min(s.pick, s.starters.size() - 1));
        s.hammerCost = ShipyardView.costs(Shipyard.hammerCost(), have);
        s.shipWhy = shipWhy == null ? "" : shipWhy;
        s.commissionWhy = commissionWhy == null ? "" : commissionWhy;
        s.condition = Math.max(0, Math.min(100, condition));
        if (ship == null) {
            s.ship = -1;
            s.shipType = "";
            s.next = null;
            s.nextFacts = null;
            s.nextCost = List.of();
            s.saved = List.of();
            s.needs = "";
            return;
        }
        ShipType bare = ship.bare;
        s.ship = shipId;
        s.shipHull = bare.name;
        s.shipType = bare.id;
        s.shipName = shipName == null || shipName.isEmpty() ? bare.name : shipName;
        ShipType next = bare.upgradeTo == null ? null : ShipTypes.get(bare.upgradeTo);
        s.next = next == null ? null : next.id;
        s.nextFacts = next == null ? null : Shipyard.facts(next, "working");
        s.nextCost = next == null ? List.of() : ShipyardView.costs(Shipyard.commission(bare, next, s.condition / 100.0), have);
        s.saved = next == null ? List.of() : saved(Shipwright.priced(next.price), Shipyard.commission(bare, next, s.condition / 100.0));
        int needed = next == null ? 0 : Shipyard.standingNeeded(next.tier, brig, flagship);
        s.needs = next == null ? "" : needed <= 0 ? "no renown"
            : Shipyard.standingBlocked(next.tier, -1, brig, flagship, false).replace("Needs ", "");
        s.needsMet = needed <= 0 || standing >= needed || creative;
    }

    /** What the trade-in takes off the full price, part by part, in words ("10 planks"). */
    static List<String> saved(List<Shipwright.Part> full, List<Shipwright.Part> paid) {
        List<String> out = new ArrayList<>();
        for (Shipwright.Part f : full) {
            int left = 0;
            for (Shipwright.Part p : paid) {
                if (p.material().equals(f.material())) {
                    left = p.count();
                }
            }
            if (f.count() - left > 0) {
                out.add(Shipwright.materialName(f.material(), f.count() - left));
            }
        }
        return out;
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

    /** A starter's card. */
    static int[] card(CreationView.Layout l, State s, int i) {
        int[] col = column(l);
        int n = Math.max(1, s.starters.size());
        int gap = 6;
        int w = (col[2] - col[0] - gap * (n - 1)) / n;
        return new int[] {col[0] + i * (w + gap), col[1] + 2, col[0] + i * (w + gap) + w, col[1] + 22};
    }

    /** The hammer's Buy button (Refit tab). */
    static int[] hammerButton(CreationView.Layout l) {
        int[] col = column(l);
        return new int[] {col[2] - 50, col[3] - 17, col[2], col[3] - 1};
    }

    /** What is under the mouse: "tab:N", "pick:N", "buy", "refit", "hammer", "commission", "stage", "close", or null. */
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
            return "stage";
        }
        if (s.tab == BUY) {
            for (int i = 0; i < s.starters.size(); i++) {
                if (CreationView.inside(card(l, s, i), x, y)) {
                    return "pick:" + i;
                }
            }
            if (CreationView.inside(action(l), x, y)) {
                return "buy";
            }
        } else if (s.tab == REFIT) {
            if (s.ship >= 0 && CreationView.inside(refitButton(l, s), x, y)) {
                return "refit";
            }
            if (CreationView.inside(hammerButton(l), x, y)) {
                return "hammer";
            }
        } else if (CreationView.inside(action(l), x, y)) {
            return "commission";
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
            case "buy" -> !s.starters.isEmpty() && s.starters.get(s.pick).why().isEmpty() && affordable(s, s.starters.get(s.pick).cost());
            case "refit" -> s.ship >= 0;
            case "hammer" -> affordable(s, s.hammerCost);
            case "commission" -> s.ship >= 0 && s.next != null && s.commissionWhy.isEmpty() && affordable(s, s.nextCost);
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
            case "buy" -> {
                if (s.starters.isEmpty()) {
                    return "This yard has no starters";
                }
                Offer o = s.starters.get(s.pick);
                return !o.why().isEmpty() ? o.why() : affordable(s, o.cost()) ? "" : "Not enough materials";
            }
            case "commission" -> {
                if (s.ship < 0) {
                    return s.shipWhy;
                }
                if (s.next == null) {
                    return "She is the last of her line";
                }
                return !s.commissionWhy.isEmpty() ? s.commissionWhy : affordable(s, s.nextCost) ? "" : "Not enough materials";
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
        if (s.tab == BUY) {
            return s.starters.isEmpty() ? "" : s.starters.get(s.pick).id();
        }
        if (s.tab == COMMISSION && s.next != null) {
            return s.next;
        }
        return s.ship >= 0 ? s.shipType : "";
    }

    /** A click: true if it changed the counter here (the screen sends what asks the server). */
    public static boolean click(State s, String what) {
        if (what == null) {
            return false;
        }
        if (what.startsWith("tab:")) {
            s.tab = Math.max(0, Math.min(TABS.length - 1, Integer.parseInt(what.substring(4))));
            return true;
        }
        if (what.startsWith("pick:")) {
            s.pick = Math.max(0, Math.min(s.starters.size() - 1, Integer.parseInt(what.substring(5))));
            return true;
        }
        return false;
    }

    // ------------------------------------------------------------------------------------------------------ drawing

    public static void draw(UiCanvas c, CreationView.Layout l, State s, String hover, double time) {
        s.time = time;
        s.staged = staged(s);
        int horizon = l.height() * 2 / 3;
        PirateUi.sky(c, 0, 0, l.width(), horizon, time);
        PirateUi.sea(c, 0, horizon, l.width(), l.height(), time, PirateUi.SEA_TOP, PirateUi.SEA_LOW, PirateUi.CREST);
        c.bigCentered("SHIPWRIGHT", (l.x0() + l.x1()) / 2, Math.max(4, l.y0() - 24), PirateUi.GOLD, true, 2.0F);
        PirateUi.parchment(c, l.x0(), l.y0(), l.x1(), l.y1());
        int cx = (l.x0() + l.x1()) / 2;
        c.bigCentered(c.fit(s.keeper, (int) ((l.x1() - l.x0() - 20) / 1.35F)), cx, l.y0() + 8, PirateUi.INK, false, 1.35F);
        c.centered(c.fit("Buy a starter, refit your ship, commission the next hull", l.x1() - l.x0() - 20), cx, l.y0() + 21,
            PirateUi.INK_SOFT, false);
        for (int i = 0; i < TABS.length; i++) {
            int[] t = tab(l, i);
            PirateUi.ropeButton(c, t[0], t[1], t[2], t[3], c.fit(TABS[i], t[2] - t[0] - 6), ("tab:" + i).equals(hover) || s.tab == i, true);
        }
        stageBack(c, l, s, time);
        if (s.tab == BUY) {
            buy(c, l, s, hover);
        } else if (s.tab == REFIT) {
            refit(c, l, s, hover);
        } else {
            commission(c, l, s, hover);
        }
        int[] close = close(l);
        PirateUi.ropeButton(c, close[0], close[1], close[2], close[3], "Done", "close".equals(hover), true);
        String foot = s.creative ? "Creative: nothing costs anything" : "Paid from your inventory, in materials";
        c.text(c.fit(foot, close[0] - l.x0() - 22), l.x0() + 16, l.y1() - 20, PirateUi.INK_SOFT, false);
    }

    /** The stage: a window on the sea at dusk, framed in wood; a sketch of a ship where the game has not drawn her. */
    static void stageBack(UiCanvas c, CreationView.Layout l, State s, double time) {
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
        } else {
            c.centered("No ship here", (st[0] + st[2]) / 2, (st[1] + st[3]) / 2 - 4, 0xFFF4E2C0, true);
        }
    }

    /** A side's colour (a pirate's dark crimson: the bright red is for what is missing). */
    static int sideColour(String side) {
        return "marine".equals(side) ? PirateUi.BLUE : PirateUi.EVIL;
    }

    static String sideName(String side) {
        return "marine".equals(side) ? "Marine" : "Pirate";
    }

    /** The labels of the facts' table, and the room between a label and its value. */
    static final String[] LABELS = {"Faction", "Class", "Hull", "Seats", "Gun mounts", "Fittings", "Sails", "Handling", "Price", "Berth",
        "Trade-in", "Asks", "Keeps"};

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
        c.text(c.fit(count(f.seats(), "seat") + "  \u00b7  " + count(f.mounts(), "gun mount") + "  \u00b7  " + count(f.floors(), "floor")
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

    static void buy(UiCanvas c, CreationView.Layout l, State s, String hover) {
        int[] col = column(l);
        if (s.starters.isEmpty()) {
            c.text("This yard builds no starters.", col[0], col[1] + 6, PirateUi.INK_SOFT, false);
            return;
        }
        for (int i = 0; i < s.starters.size(); i++) {
            int[] r = card(l, s, i);
            Offer o = s.starters.get(i);
            PirateUi.card(c, r[0], r[1], r[2], r[3], i == s.pick, ("pick:" + i).equals(hover), sideColour(o.facts().side()));
            c.text(c.fit(o.facts().name(), r[2] - r[0] - (i == s.pick ? 22 : 10)), r[0] + 5, r[1] + 8, PirateUi.INK, false);
        }
        Offer o = s.starters.get(s.pick);
        int bottom = action(l)[1] - 4;
        boolean roomy = bottom - (col[1] + 30) >= LINE * 12;
        int y = facts(c, o.facts(), col[0], col[1] + 30, col[2], roomy);
        boolean free = o.why().isEmpty();
        if (roomy) {
            y = price(c, "Price", o.cost(), col[0], y + 3, col[2], true);
            row(c, "Berth", free ? "Free: she is launched there, anchored" : o.why(), col[0], y, col[2], free ? GREEN : PirateUi.RED);
        } else {
            y = price(c, "Price:", o.cost(), col[0], y + 2, col[2]);
            if (y + LINE <= bottom + 2) {
                c.text(c.fit(free ? "A free berth at this yard: she is launched there" : o.why(), col[2] - col[0]), col[0], y, free ? GREEN
                    : PirateUi.RED, false);
            }
        }
        actionButton(c, l, s, "buy", "Buy & launch", action(l), hover);
    }

    static void refit(UiCanvas c, CreationView.Layout l, State s, String hover) {
        int[] col = column(l);
        int w = col[2] - col[0];
        int y = col[1] + 4;
        if (s.ship >= 0) {
            c.text("Your ship at this dock", col[0], y, PirateUi.INK_SOFT, false);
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
            for (String line : lines(c, "Sail her in near the yard, or buy a starter: she is launched here.", w, 3)) {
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

    static void commission(UiCanvas c, CreationView.Layout l, State s, String hover) {
        int[] col = column(l);
        int w = col[2] - col[0];
        int y = col[1] + 4;
        if (s.ship < 0) {
            for (String line : lines(c, s.shipWhy, w, 2)) {
                c.text(line, col[0], y, PirateUi.RED, false);
                y += 10;
            }
            y += 4;
            for (String line : lines(c, "Bring her to this dock to trade her up to her line's next hull.", w, 3)) {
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
        int bottom = action(l)[1] - 4;
        boolean roomy = bottom - y >= LINE * 14;
        if (roomy) {
            c.text(c.fit("Next of her line, for " + s.shipName + ":", w), col[0], y, PirateUi.INK_SOFT, false);
            y += LINE + 2; // (a small screen: the stage's caption names her)
        }
        y = facts(c, s.nextFacts, col[0], y, col[2], roomy);
        String asks = s.needs + (s.needsMet && !s.needs.equals("no renown") ? " (you have it)" : "");
        String taken = "hull " + s.condition + "%: takes off " + String.join(", ", s.saved);
        if (roomy) {
            y = price(c, "Price", s.nextCost, col[0], y + 3, col[2], true);
            if (!s.saved.isEmpty()) {
                y = row(c, "Trade-in", taken, col[0], y, col[2], GREEN);
            }
            y = row(c, "Asks", asks, col[0], y, col[2], s.needsMet ? PirateUi.INK : PirateUi.RED);
            row(c, "Keeps", "her name, flag, paint, livery, furniture, fittings", col[0], y, col[2], PirateUi.INK);
        } else {
            y = price(c, "Price:", s.nextCost, col[0], y + 2, col[2]);
            if (!s.saved.isEmpty() && y + LINE <= bottom + 2) {
                for (String line : lines(c, "Trade-in: " + taken, w, Math.max(1, (bottom + 2 - y) / LINE))) {
                    c.text(line, col[0], y, GREEN, false);
                    y += LINE;
                }
            }
            if (s.needsMet && y + LINE <= bottom + 2) {
                c.text(c.fit("Asks " + asks, w), col[0], y, PirateUi.INK_SOFT, false); // (not met: the button's reason says it)
            }
        }
        actionButton(c, l, s, "commission", "Commission", action(l), hover);
    }
}
