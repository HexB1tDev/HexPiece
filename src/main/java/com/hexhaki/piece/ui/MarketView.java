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

import com.hexhaki.piece.FruitRanks;
import com.hexhaki.piece.chat.Glyph;
import com.hexhaki.piece.hexes.HexRules;
import com.hexhaki.piece.jewel.Jewel;
import com.hexhaki.piece.market.FruitTrade;
import com.hexhaki.piece.market.Goods;
import com.hexhaki.piece.market.Market;
import com.hexhaki.piece.network.S2CMarket;
import java.util.ArrayList;
import java.util.List;
import java.util.function.ToIntFunction;

/**
 * The market's screen (pure), in the look of the Captain's Log: on the left the town's goods, each with what it costs and what the town
 * pays for it now, on tabs by kind when the tradesperson deals in more than one; on the right the good picked, how much of it the town
 * and the player have, and the buttons. At a noble's or the Devil Fruit Dealer's
 * it lists the Devil Fruits the player carries and what each would bring; what dealers pay by rarity hangs there too.
 */
public final class MarketView {
    static final int GOLD = 0xFFFFD862;
    static final int HEAD = 40;
    static final int ROW = 18;

    /** What the screen knows: the server's last word, the kind shown (-1: all), the good picked, how far the list is scrolled. */
    public static final class State {
        public S2CMarket data;
        public int kind = -1;
        public String picked = "";
        public int scroll;
        /** How many of an item the player carries. */
        public ToIntFunction<String> have = id -> 0;

        public State(S2CMarket data) {
            this.fill(data);
        }

        public void fill(S2CMarket data) {
            this.data = data;
            if (row(this) == null) {
                this.picked = data.rows().isEmpty() ? "" : data.rows().get(0).id();
            }
        }
    }

    public record Layout(int x0, int y0, int x1, int y1) {
        public static Layout of(int width, int height) {
            int w = Math.min(440, width - 12);
            int h = Math.min(250, height - 12);
            return new Layout((width - w) / 2, (height - h) / 2, (width - w) / 2 + w, (height - h) / 2 + h);
        }

        int[] close() {
            return new int[] {this.x1 - 17, this.y0 + 6, this.x1 - 6, this.y0 + 17};
        }

        /** The list's right edge; the detail begins 12 past it. */
        int split() {
            return this.x0 + 10 + (this.x1 - this.x0 - 20) * 58 / 100;
        }

        int foot() {
            return this.y1 - 20;
        }
    }

    private MarketView() {
    }

    /** The kinds on the tabs: none when there is only one. */
    static List<Goods.Kind> kinds(State s) {
        List<Goods.Kind> out = new ArrayList<>();
        if (!s.data.fruit()) {
            for (S2CMarket.Row r : s.data.rows()) {
                Goods.Good g = Goods.of(r.id());
                if (g != null && !out.contains(g.kind())) {
                    out.add(g.kind());
                }
            }
        }
        return out.size() > 1 ? out : List.of();
    }

    /** The rows listed now. */
    public static List<S2CMarket.Row> rows(State s) {
        if (s.kind < 0 || s.data.fruit()) {
            return s.data.rows();
        }
        List<S2CMarket.Row> out = new ArrayList<>();
        for (S2CMarket.Row r : s.data.rows()) {
            Goods.Good g = Goods.of(r.id());
            if (g != null && g.kind().ordinal() == s.kind) {
                out.add(r);
            }
        }
        return out;
    }

    /** The row picked, or null. */
    public static S2CMarket.Row row(State s) {
        for (S2CMarket.Row r : s.data.rows()) {
            if (r.id().equals(s.picked)) {
                return r;
            }
        }
        return null;
    }

    static int top(Layout l, State s) {
        return l.y0 + HEAD + (kinds(s).isEmpty() ? 6 : 24);
    }

    static int listTop(Layout l, State s) {
        return top(l, s) + 12;
    }

    static int shown(Layout l, State s) {
        return Math.max(1, (l.foot() - 4 - listTop(l, s)) / ROW);
    }

    static int mostScroll(Layout l, State s) {
        return Math.max(0, rows(s).size() - shown(l, s));
    }

    static int[] tab(Layout l, State s, int k) {
        int n = kinds(s).size() + 1;
        int w = Math.min(66, (l.x1 - l.x0 - 16) / n);
        return new int[] {l.x0 + 8 + k * w, l.y0 + HEAD + 3, l.x0 + 8 + (k + 1) * w - 3, l.y0 + HEAD + 18};
    }

    static int[] line(Layout l, State s, int k) {
        int y = listTop(l, s) + k * ROW;
        return new int[] {l.x0 + 8, y, l.split() - 6, y + ROW - 2};
    }

    /** Buy one lot (0), buy more (1), sell one (2), sell more (3); one who buys fruit has one wide button (2). */
    static int[] press(Layout l, State s, int k) {
        int x0 = l.split() + 8;
        int x1 = l.x1 - 10;
        int y1 = l.foot() - 4;
        if (s.data.fruit()) {
            return new int[] {x0, y1 - 18, x1, y1};
        }
        int half = (x1 - x0 - 4) / 2;
        int y = y1 - 37 + (k / 2) * 20;
        int x = x0 + (k % 2) * (half + 4);
        return new int[] {x, y, x + half, y + 17};
    }

    /** "close", "kind:k" (-1 all), "row:k" (of those listed), "buy:n", "sell:n", or null. */
    public static String at(Layout l, State s, double x, double y) {
        if (LogbookView.inside(l.close(), x, y)) {
            return "close";
        }
        List<Goods.Kind> kinds = kinds(s);
        for (int k = 0; !kinds.isEmpty() && k <= kinds.size(); k++) {
            if (LogbookView.inside(tab(l, s, k), x, y)) {
                return "kind:" + (k == 0 ? -1 : kinds.get(k - 1).ordinal());
            }
        }
        int n = Math.min(shown(l, s), rows(s).size() - s.scroll);
        for (int k = 0; k < n; k++) {
            if (LogbookView.inside(line(l, s, k), x, y)) {
                return "row:" + (k + s.scroll);
            }
        }
        if (row(s) != null) {
            if (s.data.fruit()) {
                return LogbookView.inside(press(l, s, 2), x, y) ? "sell:1" : null;
            }
            for (int k = 0; k < 4; k++) {
                if (LogbookView.inside(press(l, s, k), x, y)) {
                    return (k < 2 ? "buy:" : "sell:") + (k % 2 == 0 ? 1 : Market.MOST);
                }
            }
        }
        return null;
    }

    /** A press on a tab or a row; true if it was one. */
    public static boolean click(Layout l, State s, String at) {
        if (at == null) {
            return false;
        }
        if (at.startsWith("kind:")) {
            s.kind = Integer.parseInt(at.substring(5));
            s.scroll = 0;
            List<S2CMarket.Row> rows = rows(s);
            if (!rows.isEmpty() && rows.stream().noneMatch(r -> r.id().equals(s.picked))) {
                s.picked = rows.get(0).id();
            }
            return true;
        }
        if (at.startsWith("row:")) {
            int k = Integer.parseInt(at.substring(4));
            List<S2CMarket.Row> rows = rows(s);
            if (k >= 0 && k < rows.size()) {
                s.picked = rows.get(k).id();
            }
            return true;
        }
        return false;
    }

    public static void scroll(Layout l, State s, int by) {
        s.scroll = Math.max(0, Math.min(mostScroll(l, s), s.scroll + by));
    }

    /** How many lots a button that says {@code upTo} would move: as many as there are, up to that. */
    public static int lots(State s, boolean buy, int upTo) {
        S2CMarket.Row r = row(s);
        if (r == null) {
            return 0;
        }
        if (s.data.fruit()) {
            return buy ? 0 : 1;
        }
        Goods.Good g = Goods.of(r.id());
        if (g == null) {
            return 0;
        }
        int most = buy ? Market.has(g, r.over()) : Math.min(s.have.applyAsInt(r.id()) / g.lot(), Market.takes(g, r.over()));
        int n = Math.min(upTo, most);
        while (n > 1 && (buy ? s.data.purse() >= 0 && Market.asks(g, r.factor(), r.over(), n) > s.data.purse()
            : !g.noted() && Market.pays(g, r.factor(), r.over(), n) > s.data.coin())) {
            n--;
        }
        return n;
    }

    /** What {@code lots} of the good picked cost, or bring. */
    public static int price(State s, boolean buy, int lots) {
        S2CMarket.Row r = row(s);
        if (r == null || lots <= 0) {
            return 0;
        }
        if (s.data.fruit()) {
            return r.price();
        }
        Goods.Good g = Goods.of(r.id());
        return buy ? Market.asks(g, r.factor(), r.over(), lots) : Market.pays(g, r.factor(), r.over(), lots);
    }

    /** Why a button cannot be pressed ("" if it can). */
    public static String blocked(State s, boolean buy, int upTo) {
        S2CMarket.Row r = row(s);
        if (r == null) {
            return "Nothing picked";
        }
        if (s.data.fruit()) {
            return buy ? "Not for sale" : r.price() <= 0 ? s.data.word() : "";
        }
        Goods.Good g = Goods.of(r.id());
        if (g == null) {
            return "Not dealt in here";
        }
        if (buy) {
            if (!g.sold()) {
                return g.kind() == Goods.Kind.JEWELS ? "They only buy jewelry: it is found, never sold" : "Only bought here: ask a cook for a meal";
            }
            if (Market.has(g, r.over()) <= 0) {
                return "Sold out until more comes in";
            }
            long need = Market.asks(g, r.factor(), r.over(), 1) - s.data.purse();
            return s.data.purse() >= 0 && need > 0 ? HexRules.say(need) + " short" : "";
        }
        if (s.have.applyAsInt(r.id()) < g.lot()) {
            return g.lot() == 1 ? "None in the pack" : "They take them " + g.lot() + " at a time";
        }
        if (Market.takes(g, r.over()) <= 0) {
            return g.noted() ? "Nobody here buys another like it for now" : "The town has more than enough for now";
        }
        return !g.noted() && Market.pays(g, r.factor(), r.over(), 1) > s.data.coin() ? "The town is out of coin for today" : "";
    }

    public static void draw(UiCanvas c, Layout l, State s, String hover) {
        DeckUi.panel(c, l.x0, l.y0, l.x1, l.y1);
        DeckUi.header(c, l.x0, l.y0, l.x1, l.y0 + HEAD);
        DeckUi.badge(c, s.data.dealer() ? Glyph.FRUIT : s.data.fruit() ? Glyph.CROWN : Glyph.HOUSE, l.x0 + 10, l.y0 + 9, 22, 2, 0xDDB257);
        String purse = s.data.purse() < 0 ? "Free" : HexRules.brief(s.data.purse());
        int right = l.x1 - 24;
        c.text(purse, right - c.width(purse), l.y0 + 19, GOLD, true);
        c.text(Glyph.HEX.toString(), right - c.width(purse) - 12, l.y0 + 19, 0xFFFFFFFF, false);
        c.text("PURSE", right - c.width("PURSE"), l.y0 + 8, DeckUi.BRASS_DARK, false);
        c.bigText(s.data.dealer() ? "Devil Fruit Dealer" : s.data.fruit() ? "A Noble's Offer" : "Market", l.x0 + 38, l.y0 + 7, DeckUi.TEXT, true, 1.5F);
        c.text(c.fit(s.data.keeper(), l.x1 - l.x0 - 130), l.x0 + 38, l.y0 + 24, DeckUi.DIM, false);
        DeckUi.closeButton(c, l.close(), "close".equals(hover));
        List<Goods.Kind> kinds = kinds(s);
        for (int k = 0; !kinds.isEmpty() && k <= kinds.size(); k++) {
            int kind = k == 0 ? -1 : kinds.get(k - 1).ordinal();
            DeckUi.tab(c, tab(l, s, k), k == 0 ? "All" : kinds.get(k - 1).title, s.kind == kind, ("kind:" + kind).equals(hover));
        }
        list(c, l, s, hover);
        detail(c, l, s, hover);
        c.text(c.fit(foot(s, hover), l.x1 - l.x0 - 20), l.x0 + 10, l.y1 - 14, DeckUi.FAINT, false);
    }

    /** The foot: why the button under the mouse cannot be pressed, or what the town has left to spend. */
    static String foot(State s, String hover) {
        if (hover != null && (hover.startsWith("buy:") || hover.startsWith("sell:"))) {
            String why = blocked(s, hover.startsWith("buy:"), 1);
            if (!why.isEmpty()) {
                return why;
            }
        }
        if (s.data.fruit()) {
            return "";
        }
        S2CMarket.Row r = row(s);
        if (hover != null && hover.startsWith("sell:") && r != null && Goods.of(r.id()) != null && Goods.of(r.id()).noted()) {
            return "Paid by a note on the bank, whatever the town has left to spend";
        }
        return hover != null && hover.startsWith("sell:") ? "The town has " + HexRules.say(s.data.coin()) + " left to spend today" : "";
    }

    static void list(UiCanvas c, Layout l, State s, String hover) {
        List<S2CMarket.Row> rows = rows(s);
        if (rows.isEmpty()) {
            int under = c.wrap(s.data.word(), l.x0 + 14, top(l, s) + 4, l.x1 - l.x0 - 28, DeckUi.DIM, 12, 6);
            if (s.data.dealer()) {
                prices(c, l.x0 + 14, under + 8, Math.min(l.x1 - 14, l.x0 + 230), l.foot() - 4);
            }
            return;
        }
        int y = top(l, s);
        int sellAt = l.split() - 12;
        int buyAt = sellAt - 40;
        if (s.data.fruit()) {
            c.text(s.data.dealer() ? "Fruit carried" : "Carried", l.x0 + 12, y, DeckUi.BRASS_DARK, false);
            c.text("Offer", sellAt - c.width("Offer"), y, DeckUi.BRASS_DARK, false);
        } else {
            c.text("Goods", l.x0 + 12, y, DeckUi.BRASS_DARK, false);
            if (rows.stream().anyMatch(r -> Goods.of(r.id()) != null && Goods.of(r.id()).sold())) {
                c.text("Buy", buyAt - c.width("Buy"), y, DeckUi.BRASS_DARK, false);
            }
            c.text("Sell", sellAt - c.width("Sell"), y, DeckUi.BRASS_DARK, false);
        }
        s.scroll = Math.max(0, Math.min(mostScroll(l, s), s.scroll));
        int n = Math.min(shown(l, s), rows.size() - s.scroll);
        for (int k = 0; k < n; k++) {
            S2CMarket.Row r = rows.get(k + s.scroll);
            int[] b = line(l, s, k);
            boolean on = r.id().equals(s.picked);
            DeckUi.card(c, b, on, ("row:" + (k + s.scroll)).equals(hover));
            c.item(r.id(), b[0] + 3, b[1] + 1, 14);
            int ty = b[1] + 4;
            if (s.data.fruit()) {
                String price = r.price() > 0 ? HexRules.brief(r.price()) : "-";
                c.text(price, sellAt - c.width(price), ty, GOLD, false);
                c.text(c.fit(r.name(), sellAt - c.width(price) - b[0] - 28), b[0] + 21, ty, name(r.id(), on), false);
                continue;
            }
            Goods.Good g = Goods.of(r.id());
            if (g == null) {
                continue;
            }
            boolean has = Market.has(g, r.over()) > 0;
            String buy = !g.sold() ? "" : has ? HexRules.brief(Market.asks(g, r.factor(), r.over(), 1)) : "out";
            String sell = Market.takes(g, r.over()) > 0 ? HexRules.brief(Market.pays(g, r.factor(), r.over(), 1)) : "full";
            c.text(buy, buyAt - c.width(buy), ty, has ? DeckUi.TEXT : DeckUi.FAINT, false);
            c.text(sell, sellAt - c.width(sell), ty, sell.equals("full") ? DeckUi.FAINT : GOLD, false);
            int x = b[0] + 21;
            int room = buyAt - 28 - x;
            String times = g.lot() > 1 ? " x" + g.lot() : "";
            String name = c.fit(g.name(), room - c.width(times));
            c.text(name, x, ty, name(g.id(), on), false);
            c.text(times, x + c.width(name), ty, DeckUi.FAINT, false);
        }
        if (mostScroll(l, s) > 0) {
            DeckUi.scrollbar(c, l.split() - 3, listTop(l, s), listTop(l, s) + shown(l, s) * ROW - 2, shown(l, s), rows.size(), s.scroll,
                mostScroll(l, s));
        }
    }

    /** What dealers pay for a fruit of each rarity, the least and the most, from y down to {@code foot} at most. */
    static void prices(UiCanvas c, int x, int y, int x1, int foot) {
        FruitRanks.Rank[] ranks = FruitRanks.Rank.values();
        for (int k = 0; k < ranks.length && y + 9 <= foot; k++, y += 11) {
            int[] range = FruitTrade.range(k);
            String pays = HexRules.brief(range[0]) + " to " + HexRules.brief(range[1]);
            c.text(ranks[k].label, x, y, RANKS[k], false);
            c.text(pays, x1 - c.width(pays), y, GOLD, false);
        }
    }

    /** A good's name's colour: a piece of jewelry's is its rank's. */
    private static int name(String id, boolean on) {
        Jewel jewel = Jewel.of(id);
        com.hexhaki.piece.jewel.Trove trove = com.hexhaki.piece.jewel.Trove.item(id);
        if (trove != null && !on) {
            return trove.colour | 0xFF000000;
        }
        return on ? DeckUi.BRASS_LIGHT : jewel != null ? RANKS[jewel.rank.ordinal()] : DeckUi.TEXT;
    }

    /** The rarities' colours, as their fruits' names are written. */
    static final int[] RANKS = {0xFFFFFFFF, 0xFF6FE06F, 0xFF7F9BFF, 0xFFFFB347, 0xFFFF8CF0};

    static void detail(UiCanvas c, Layout l, State s, String hover) {
        S2CMarket.Row r = row(s);
        int x = l.split() + 8;
        int x1 = l.x1 - 10;
        int y = top(l, s);
        if (r == null) {
            return;
        }
        c.fill(l.split() + 1, y, l.split() + 2, l.foot() - 4, DeckUi.RULE);
        Goods.Good g = Goods.of(r.id());
        boolean small = l.y1 - l.y0 < 215;
        int box = small ? 26 : 36;
        DeckUi.well(c, new int[] {x, y, x + box, y + box});
        c.item(r.id(), x + 3, y + 3, box - 6);
        String name = s.data.fruit() || g == null ? r.name() : g.name();
        int tx = x + box + 6;
        Jewel jewel = Jewel.of(r.id());
        int under = c.wrap(name, tx, y + 2, x1 - tx, DeckUi.TEXT, 10, 2);
        if (jewel != null) {
            c.text(c.fit(jewel.rank.label, x1 - tx), tx, under + 1, RANKS[jewel.rank.ordinal()], false);
        }
        if (s.data.fruit()) {
            int told = c.wrap(r.price() > 0 ? s.data.dealer() ? "Paid at once. The fruit goes back to the sea." : jewel != null ? "Paid at once, into the purse. One treasure a day is all a noble buys."
                : "Paid at once, into the purse. The fruit goes back to the sea, for a map to lead to."
                : s.data.word(), x, y + box + 7, x1 - x, DeckUi.DIM, 11, 6);
            int[] b = press(l, s, 2);
            if (s.data.dealer()) {
                prices(c, x, told + 7, x1, b[1] - 4);
            }
            DeckUi.button(c, b, r.price() > 0 ? "Sell for " + HexRules.brief(r.price()) : "Sell", true, blocked(s, false, 1).isEmpty(),
                "sell:1".equals(hover));
            return;
        }
        if (g == null) {
            return;
        }
        if (g.lot() > 1) {
            c.text(c.fit(g.lot() + " to a lot", x1 - tx), tx, under + 1, DeckUi.FAINT, false);
        }
        y += box + 7;
        // what a good is worth here against an ordinary town: made here, wanted here, or neither
        double usual = r.factor() * Math.pow(2.0, -0.7 * r.over() / g.stock());
        int percent = (int) Math.round((usual - 1.0) * 100.0);
        double share = r.over() / g.stock();
        String about = r.factor() < 0.85 ? g.noted() ? "Out of fashion here" : "Made here" : r.factor() > 1.2 ? g.noted() ? "In fashion here" : "Wanted here" : share > 0.2 ? "Plenty in town"
            : share < -0.2 ? "Running short" : "Fair price";
        c.text(c.fit(about, x1 - x - 34), x, y, r.factor() < 0.85 ? DeckUi.SEA : r.factor() > 1.2 ? DeckUi.BRASS_LIGHT : DeckUi.DIM, false);
        String trend = (percent > 0 ? "+" : "") + percent + "%";
        c.text(trend, x1 - c.width(trend), y, percent > 4 ? DeckUi.BRASS_LIGHT : percent < -4 ? DeckUi.SEA : DeckUi.DIM, false);
        y += 13;
        if (g.sold()) {
            pair(c, "In town", Market.has(g, r.over()) * g.lot(), x, y, x1);
            y += 11;
        }
        pair(c, "In the pack", s.have.applyAsInt(r.id()), x, y, x1);
        y += 11;
        if (y + 9 < press(l, s, 0)[1]) {
            pair(c, "They still take", Market.takes(g, r.over()) * g.lot(), x, y, x1);
        }
        for (int k = 0; k < 4; k++) {
            boolean buy = k < 2;
            int upTo = k % 2 == 0 ? 1 : Market.MOST;
            if (buy && !g.sold()) {
                continue;
            }
            int lots = Math.max(1, lots(s, buy, upTo));
            boolean can = blocked(s, buy, upTo).isEmpty() && (k % 2 == 0 || lots > 1);
            String word = (buy ? "Buy " : "Sell ") + lots * g.lot();
            String price = HexRules.brief(price(s, buy, lots));
            int[] b = press(l, s, k);
            String text = word + ": " + price;
            DeckUi.button(c, b, c.width(text) <= b[2] - b[0] - 6 ? text : word, k == 2, can, ((buy ? "buy:" : "sell:") + upTo).equals(hover));
        }
    }

    private static void pair(UiCanvas c, String name, int n, int x, int y, int x1) {
        String s = String.valueOf(n);
        c.text(s, x1 - c.width(s), y, n > 0 ? DeckUi.TEXT : DeckUi.FAINT, false);
        c.text(c.fit(name, x1 - x - c.width(s) - 6), x, y, DeckUi.DIM, false);
    }
}
