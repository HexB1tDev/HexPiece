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

import com.hexhaki.piece.PieceRules;
import com.hexhaki.piece.chat.Glyph;
import com.hexhaki.piece.progress.FruitShop;
import com.hexhaki.piece.progress.MoveBook;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * The log's Fruit page (pure, drawn inside {@link LogbookView}, previewed by tools/preview/UiPreview): what the eaten Devil Fruit offers
 * (progress/FruitShop), each move bought with skill points. Along its head the fruit itself, how much of it is open and the points to
 * spend. On the left every move as a card, form by form: a symbol for how heavy it is, its name, its key, and its price, a check or a
 * lock. On the right the move picked: what it does, how long it rests, and the button that opens it (a dear one asks twice), then the
 * quick slots for a fruit that has them. The Nika fruit's upgrades stand under its moves. A move just opened bursts into light.
 */
public final class FruitView {
    /** A price from which the button asks a second time. */
    static final int ASKS_TWICE = 15;

    /**
     * One move as the page shows it: what is sold, its key as it is bound now, how it is used, its text with the keys as bound, the
     * quick-slot ability it is (-1 none).
     */
    public record Card(FruitShop.Offer offer, String key, String use, String about, int ability) {
    }

    /**
     * What the page shows: the fruit's key ("" none), its name, colour and item, its moves, what is bought, the points free, the Nika
     * fruit's upgrades (none for any other) and the points for them.
     */
    public record Data(String fruit, String name, int colour, String item, List<Card> cards, Set<String> bought, int free,
                       List<LogbookView.Entry> upgrades, int upgradePoints) {
        public static final Data NONE = new Data("", "", 0xFFFFFFFF, "", List.of(), Set.of(), 0, List.of(), -1);

        public boolean open(Card card) {
            return FruitShop.open(this.fruit, card.offer(), this.bought);
        }

        public int price(Card card) {
            return FruitShop.price(this.fruit, card.offer());
        }

        /** Why {@code card} cannot be bought now ("" it can). */
        public String refusal(Card card) {
            return FruitShop.refusal(this.fruit, card.offer(), this.bought, this.free);
        }

        /** How many of its moves are open. */
        public int opened() {
            int n = 0;
            for (Card card : this.cards) {
                n += this.open(card) ? 1 : 0;
            }
            return n;
        }
    }

    /** One line of the left column: a heading, or up to two cards ({@code first} the first's place among the cards, or the upgrades). */
    record Line(String heading, int first, int count, boolean upgrades) {
    }

    private FruitView() {
    }

    // ---------------------------------------------------------------------------------------------------------------- the looks

    /** The symbol of how heavy a move is. */
    public static Glyph symbol(MoveBook.Weight weight) {
        return switch (weight) {
            case BASIC -> Glyph.SWORDS;
            case QUICK -> Glyph.BOLT;
            case UTILITY -> Glyph.WIND;
            case SIGNATURE -> Glyph.STAR;
            case HEAVY -> Glyph.FLAME;
            case ULTIMATE -> Glyph.SKULL;
            case FORM -> Glyph.FRUIT;
            case AWAKENING -> Glyph.CROWN;
        };
    }

    static int colour(MoveBook.Weight weight) {
        return switch (weight) {
            case BASIC -> 0x7C8AA0;
            case QUICK -> 0xE0B432;
            case UTILITY -> 0x46B8C4;
            case SIGNATURE -> 0x5A9BE8;
            case HEAVY -> 0xE8742E;
            case ULTIMATE -> 0xE0405A;
            case FORM -> 0xA86CF0;
            case AWAKENING -> 0xF0C660;
        };
    }

    /** An item id for a fruit's key. */
    public static String item(String fruit) {
        String x = fruit.toLowerCase(java.util.Locale.ROOT);
        return fruit.isEmpty() ? "" : FruitShop.NIKA.equals(fruit) ? "hexhaki:nika_fruit" : "hexhaki:" + x + "_" + x + "_no_mi";
    }

    // ---------------------------------------------------------------------------------------------------------------- boxes

    static boolean roomy(LogbookView.Layout l) {
        return l.bottom() - l.top() >= 200;
    }

    static int head(LogbookView.Layout l) {
        return roomy(l) ? 36 : 24;
    }

    static int top(LogbookView.Layout l) {
        return l.top() + head(l) + 4;
    }

    static int cardH(LogbookView.Layout l) {
        return roomy(l) ? 30 : 26;
    }

    static final int HEADING = 13;

    /** The left column {x0, x1}, and the right one. */
    static int[] left(LogbookView.Layout l) {
        return new int[] {l.x0() + 10, l.x0() + 10 + (l.x1() - l.x0() - 20) * 56 / 100};
    }

    static int[] right(LogbookView.Layout l) {
        return new int[] {left(l)[1] + 8, l.x1() - 10};
    }

    /** The left column's lines: form by form, two cards to a line; the upgrades last. */
    static List<Line> lines(Data data) {
        List<Line> out = new ArrayList<>();
        String group = null;
        for (int i = 0; i < data.cards().size();) {
            String g = data.cards().get(i).offer().group();
            if (!g.equals(group)) {
                group = g;
                out.add(new Line(g.isEmpty() ? "The fruit's moves" : g, i, 0, false));
            }
            int n = i + 1 < data.cards().size() && data.cards().get(i + 1).offer().group().equals(g) ? 2 : 1;
            out.add(new Line(null, i, n, false));
            i += n;
        }
        for (int i = 0; i < data.upgrades().size(); i += 2) {
            if (i == 0) {
                out.add(new Line("Upgrades  \u00b7  " + PieceText.count(Math.max(0, data.upgradePoints()), "point") + " of its own", 0, 0, true));
            }
            out.add(new Line(null, i, Math.min(2, data.upgrades().size() - i), true));
        }
        return out;
    }

    static int height(LogbookView.Layout l, Line line) {
        return line.heading() != null ? HEADING : cardH(l) + 3;
    }

    /** The furthest the left column scrolls (in lines). */
    public static int maxScroll(LogbookView.Layout l, Data data) {
        List<Line> lines = lines(data);
        int room = l.bottom() - top(l);
        int first = lines.size();
        while (first > 0 && room - height(l, lines.get(first - 1)) >= -3) {
            room -= height(l, lines.get(first - 1));
            first--;
        }
        return first;
    }

    /** The {@code k}th card of a line at {@code y}. */
    static int[] cell(LogbookView.Layout l, int y, int k) {
        int[] col = left(l);
        int w = (col[1] - 6 - col[0] - 4) / 2;
        int x = col[0] + k * (w + 4);
        return new int[] {x, y, x + w, y + cardH(l)};
    }

    /** The button that opens the move picked (or buys the upgrade picked). */
    static int[] buy(LogbookView.Layout l) {
        int[] d = right(l);
        int y = top(l) + (roomy(l) ? 49 : 39);
        return new int[] {d[0] + 7, y, d[1] - 7, y + (roomy(l) ? 18 : 15)};
    }

    /** The quick slots at the right column's foot: the {@code i}th's box. */
    static int[] slot(LogbookView.Layout l, int i) {
        int[] d = right(l);
        if (!roomy(l)) {
            // a low screen: all nine in a row, their keys alone (what one holds is told at the foot)
            int step = (d[1] - d[0] + 2) / 9;
            return new int[] {d[0] + i * step, l.bottom() - 14, d[0] + i * step + step - 2, l.bottom()};
        }
        int w = (d[1] - d[0] + 3) / 3;
        int x = d[0] + i % 3 * w;
        int y = l.bottom() - 3 * 15 + 2 + i / 3 * 15;
        return new int[] {x, y, x + w - 3, y + 13};
    }

    static int slotsTop(LogbookView.Layout l) {
        return slot(l, 0)[1] - 13;
    }

    /** Whether any of the fruit's moves goes on a quick slot. */
    static boolean slotted(Data data) {
        for (Card card : data.cards()) {
            if (card.ability() >= 0) {
                return true;
            }
        }
        return false;
    }

    /** The card picked (the first when none is), or null when an upgrade is. */
    static Card picked(Data data, LogbookView.State s) {
        if (upgrade(data, s) != null || data.cards().isEmpty()) {
            return null;
        }
        for (Card card : data.cards()) {
            if (card.offer().id().equals(s.movePick)) {
                return card;
            }
        }
        return data.cards().get(0);
    }

    /** The upgrade picked, or null. */
    public static LogbookView.Entry upgrade(Data data, LogbookView.State s) {
        if (s.movePick.startsWith("up:")) {
            int i = Integer.parseInt(s.movePick.substring(3));
            return i < data.upgrades().size() ? data.upgrades().get(i) : null;
        }
        return null;
    }

    /** The picked move's ability when it can go on a quick slot now, else -1. */
    static int bindable(Data data, LogbookView.State s) {
        Card card = picked(data, s);
        return card != null && data.open(card) ? card.ability() : -1;
    }

    /** "move:ID" (a card), "unlock" (the picked one bought), "buy" (the picked upgrade), "slot:N", or null. */
    public static String at(LogbookView.Layout l, Data data, LogbookView.State s, double x, double y) {
        if (data.cards().isEmpty()) {
            return null;
        }
        int top = top(l);
        List<Line> lines = lines(data);
        for (int i = s.scroll; i < lines.size(); i++) {
            Line line = lines.get(i);
            if (top + height(l, line) > l.bottom() + 3) {
                break;
            }
            for (int k = 0; line.heading() == null && k < line.count(); k++) {
                if (LogbookView.inside(cell(l, top, k), x, y)) {
                    return "move:" + (line.upgrades() ? "up:" + (line.first() + k) : data.cards().get(line.first() + k).offer().id());
                }
            }
            top += height(l, line);
        }
        if (LogbookView.inside(buy(l), x, y)) {
            return upgrade(data, s) != null ? "buy" : picked(data, s) != null && !data.open(picked(data, s)) ? "unlock" : null;
        }
        for (int i = 0; slotted(data) && i < 9; i++) {
            if (LogbookView.inside(slot(l, i), x, y)) {
                return "slot:" + i;
            }
        }
        return null;
    }

    /** The pick moved by {@code by} cards (the arrow keys), kept in sight. */
    public static void step(LogbookView.Layout l, Data data, LogbookView.State s, int by) {
        int n = data.cards().size() + data.upgrades().size();
        if (n == 0) {
            return;
        }
        int at = 0;
        if (s.movePick.startsWith("up:")) {
            at = data.cards().size() + Integer.parseInt(s.movePick.substring(3));
        } else {
            for (int i = 0; i < data.cards().size(); i++) {
                at = data.cards().get(i).offer().id().equals(s.movePick) ? i : at;
            }
        }
        at = Math.max(0, Math.min(n - 1, at + by));
        boolean up = at >= data.cards().size();
        s.movePick = up ? "up:" + (at - data.cards().size()) : data.cards().get(at).offer().id();
        s.armed = "";
        List<Line> lines = lines(data);
        int index = up ? at - data.cards().size() : at;
        for (int i = 0; i < lines.size(); i++) {
            Line line = lines.get(i);
            if (line.heading() == null && line.upgrades() == up && index >= line.first() && index < line.first() + line.count()) {
                s.scroll = Math.min(s.scroll, i > 0 && lines.get(i - 1).heading() != null ? i - 1 : i);
                while (s.scroll < i && y(l, lines, s.scroll, i) + height(l, line) > l.bottom() + 3) {
                    s.scroll++;
                }
            }
        }
    }

    private static int y(LogbookView.Layout l, List<Line> lines, int from, int to) {
        int y = top(l);
        for (int i = from; i < to; i++) {
            y += height(l, lines.get(i));
        }
        return y;
    }

    /**
     * The unlock button pressed at {@code time}: the id to buy, or null (it cannot be, or it is a dear one's first press, which arms the
     * button for a few seconds).
     */
    public static String press(Data data, LogbookView.State s, double time) {
        Card card = picked(data, s);
        if (card == null || data.open(card) || !data.refusal(card).isEmpty()) {
            return null;
        }
        String armed = "unlock " + card.offer().id();
        if (data.price(card) >= ASKS_TWICE && !(armed.equals(s.armed) && time - s.armedAt < 4.0)) {
            s.armed = armed;
            s.armedAt = time;
            return null;
        }
        s.armed = "";
        s.burst = card.offer().id();
        s.burstAt = time;
        return card.offer().id();
    }

    // ---------------------------------------------------------------------------------------------------------------- drawing

    public static void draw(UiCanvas c, LogbookView.Layout l, LogbookView.Data all, LogbookView.State s, String hover, double time) {
        Data data = all.shop();
        if (data.cards().isEmpty()) {
            none(c, l, time);
            return;
        }
        banner(c, l, data, time);
        List<Line> lines = lines(data);
        int y = top(l);
        int shown = 0;
        for (int i = s.scroll; i < lines.size(); i++) {
            Line line = lines.get(i);
            if (y + height(l, line) > l.bottom() + 3) {
                break;
            }
            shown++;
            if (line.heading() != null) {
                DeckUi.label(c, line.heading(), left(l)[0], y + 3, left(l)[1] - 6);
            } else {
                for (int k = 0; k < line.count(); k++) {
                    int[] b = cell(l, y, k);
                    if (line.upgrades()) {
                        upgradeCard(c, l, b, data, line.first() + k, s, hover);
                    } else {
                        card(c, l, b, data, data.cards().get(line.first() + k), s, hover, time);
                    }
                }
            }
            y += height(l, line);
        }
        DeckUi.scrollbar(c, left(l)[1] - 3, top(l), l.bottom(), shown, lines.size(), s.scroll, maxScroll(l, data));
        detail(c, l, all, s, hover, time);
        burst(c, l, data, s, lines, time);
    }

    /** The fruit along the head: its item on its colour, its name, how much of it is open, the points to spend. */
    static void banner(UiCanvas c, LogbookView.Layout l, Data data, double time) {
        int x0 = l.x0() + 10;
        int x1 = l.x1() - 10;
        int y0 = l.top() - 2;
        int y1 = y0 + head(l);
        boolean roomy = roomy(l);
        int rgb = data.colour() & 0xFFFFFF;
        DeckUi.round(c, x0, y0, x1, y1, 2, 0xFF000000 | HakiView.mix(0x172030, rgb, 0.20), 0xFF131B27);
        DeckUi.outline(c, x0, y0, x1, y1, 2, 0xFF000000 | HakiView.mix(0x243042, rgb, 0.45));
        // a light that runs slowly along it
        int span = x1 - x0 - 2;
        int at = (int) ((time * 40) % (span + 80)) - 40;
        for (int k = 0; k < 40; k += 4) {
            int a = Math.max(x0 + 1, x0 + 1 + at + k);
            int b = Math.min(x1 - 1, x0 + 5 + at + k);
            if (b > a) {
                c.fill(a, y0 + 1, b, y1 - 1, (int) (18 * Math.sin(Math.PI * k / 40.0)) << 24 | 0xFFFFFF);
            }
        }
        int size = roomy ? 28 : 18;
        int bob = (int) Math.round(Math.sin(time * 2.0));
        PirateUi.circle(c, x0 + 6 + size / 2.0F, (y0 + y1) / 2.0F, size * 0.56F, 0x50000000 | rgb);
        c.item(data.item(), x0 + 6, (y0 + y1 - size) / 2 + bob, size);
        int tx = x0 + size + 14;
        int points = c.width(Glyph.STAR + " " + PieceText.count(data.free(), "point") + " to spend") + 10;
        HakiView.points(c, x1 - (data.free() <= 0 ? c.width(Glyph.STAR + " No points free") + 10 : points) - 6, roomy ? y0 + 5 : (y0 + y1) / 2 - 7,
            data.free(), time);
        int room = x1 - points - 14 - tx;
        c.bigText(c.fit(data.name(), roomy ? (int) (room / 1.5F) : room), tx, y0 + (roomy ? 6 : 3), DeckUi.TEXT, false, roomy ? 1.5F : 1.0F);
        int open = data.opened();
        int all = data.cards().size();
        String said = open == all ? "every move open" : open + " of " + all + " moves open";
        c.text(said, tx, y0 + (roomy ? 22 : 13), open == all ? DeckUi.GREEN : DeckUi.BRASS_LIGHT, false);
        if (roomy) {
            int bx = tx + c.width(said) + 10;
            DeckUi.bar(c, bx, y0 + 23, x1 - 8, y0 + 29, FruitShop.mastery(data.fruit(), data.bought()) / 1000.0,
                0xFF000000 | HakiView.mix(rgb, 0xFFFFFF, 0.35), 0xFF000000 | rgb);
        }
    }

    /** A move's card. */
    static void card(UiCanvas c, LogbookView.Layout l, int[] b, Data data, Card card, LogbookView.State s, String hover, double time) {
        FruitShop.Offer o = card.offer();
        boolean open = data.open(card);
        String refusal = open ? "" : data.refusal(card);
        boolean can = !open && refusal.isEmpty();
        boolean chained = !open && refusal.startsWith("Needs");
        Card on = picked(data, s);
        boolean picked = on != null && on.offer().id().equals(o.id());
        boolean over = ("move:" + o.id()).equals(hover);
        DeckUi.card(c, b, picked, over);
        int rgb = colour(o.line().weight());
        if (open) {
            // an open move carries its fruit's light down its side
            c.fill(b[0] + 1, b[1] + 2, b[0] + 3, b[3] - 2, 0xFF000000 | data.colour() & 0xFFFFFF);
        }
        int box = b[3] - b[1] - 8;
        DeckUi.badge(c, symbol(o.line().weight()), b[0] + 5, b[1] + 4, box, box >= 20 ? 2 : 1, open || can ? rgb : 0x4A5260);
        int x = b[0] + 9 + box;
        c.text(c.fit(o.name(), b[2] - x - 4), x, b[1] + (box >= 20 ? 5 : 4), open ? DeckUi.TEXT : can ? DeckUi.BRASS_LIGHT : DeckUi.DIM, false);
        int ky = b[3] - 13;
        String right;
        int ink;
        if (open) {
            right = Glyph.CHECK.toString();
            ink = 0xFFFFFFFF;
        } else if (chained) {
            right = Glyph.LOCK.toString();
            ink = 0xFFFFFFFF;
        } else {
            right = Glyph.STAR + String.valueOf(data.price(card));
            ink = can ? DeckUi.BRASS_LIGHT : DeckUi.FAINT;
        }
        int rw = c.width(right);
        if (can) {
            float pulse = (float) (0.5 + 0.5 * Math.sin(time * 3.0 + b[1] * 0.05));
            DeckUi.round(c, b[2] - rw - 9, ky - 2, b[2] - 3, ky + 10, 2, 0xFF3A2E14);
            DeckUi.outline(c, b[2] - rw - 9, ky - 2, b[2] - 3, ky + 10, 2, (int) (0x60 + 0x9F * pulse) << 24 | DeckUi.BRASS_LIGHT & 0xFFFFFF);
        }
        c.text(right, b[2] - rw - 6, ky + 1, ink, false);
        String key = o.always() && card.key().equals("-") ? "always" : card.key() + (card.use().equals("hold") ? " hold" : "");
        int kw = Math.min(c.width(key) + 7, b[2] - rw - 14 - x);
        if (kw > 12) {
            DeckUi.round(c, x, ky - 1, x + kw, ky + 10, 1, open ? 0xFF2A384A : 0xFF19222E);
            c.text(c.fit(key, kw - 5), x + 4, ky + 1, open ? DeckUi.TEXT : DeckUi.FAINT, false);
        }
        if (chained) {
            c.fill(b[0] + 1, b[1] + 1, b[2] - 1, b[3] - 1, 0x40101720);
        }
    }

    /** One of the Nika fruit's upgrades: its name and its ranks. */
    static void upgradeCard(UiCanvas c, LogbookView.Layout l, int[] b, Data data, int i, LogbookView.State s, String hover) {
        LogbookView.Entry e = data.upgrades().get(i);
        boolean picked = ("up:" + i).equals(s.movePick);
        boolean over = ("move:up:" + i).equals(hover);
        DeckUi.card(c, b, picked, over);
        int box = b[3] - b[1] - 8;
        boolean maxed = e.rank() >= e.maxRank();
        DeckUi.badge(c, maxed ? Glyph.CHECK : Glyph.ARROW_UP, b[0] + 5, b[1] + 4, box, box >= 20 ? 2 : 1, e.rank() > 0 ? 0xE0B432 : 0x5A6370);
        int x = b[0] + 9 + box;
        c.text(c.fit(e.name(), b[2] - x - 4), x, b[1] + (box >= 20 ? 5 : 4), DeckUi.TEXT, false);
        for (int k = 0; k < e.maxRank(); k++) {
            int px = x + k * 9;
            c.fill(px, b[3] - 10, px + 7, b[3] - 6, k < e.rank() ? DeckUi.BRASS : DeckUi.WELL);
            DeckUi.border(c, px, b[3] - 10, px + 7, b[3] - 6, 0xFF2A3646);
        }
        if (!maxed) {
            String cost = Glyph.PLUS + String.valueOf(e.cost());
            c.text(cost, b[2] - 5 - c.width(cost), b[3] - 12, data.upgradePoints() >= e.cost() ? DeckUi.BRASS_LIGHT : DeckUi.FAINT, false);
        }
    }

    /** The move picked: what it is, how long it rests, the button that opens it, what it does, the quick slots. */
    static void detail(UiCanvas c, LogbookView.Layout l, LogbookView.Data all, LogbookView.State s, String hover, double time) {
        Data data = all.shop();
        int[] d = right(l);
        boolean slots = slotted(data);
        int bottom = slots ? slotsTop(l) - 4 : l.bottom();
        int[] box = {d[0], top(l), d[1], bottom};
        DeckUi.card(c, box, false, false);
        boolean roomy = roomy(l);
        int x0 = box[0] + 7;
        int x1 = box[2] - 7;
        int y = box[1] + 6;
        int[] b = buy(l);
        LogbookView.Entry up = upgrade(data, s);
        if (up != null) {
            int badge = roomy ? 24 : 18;
            DeckUi.badge(c, Glyph.ARROW_UP, x0, y, badge, roomy ? 2 : 1, 0xE0B432);
            c.text(c.fit(up.name(), x1 - x0 - badge - 6), x0 + badge + 6, y + 2, DeckUi.TEXT, false);
            c.text(c.fit("Rank " + up.rank() + " of " + up.maxRank(), x1 - x0 - badge - 6), x0 + badge + 6, y + 13, DeckUi.BRASS_LIGHT, false);
            boolean maxed = up.rank() >= up.maxRank();
            DeckUi.button(c, b, maxed ? "At its very top" : "Next rank for " + PieceText.count(up.cost(), "point"), true,
                !maxed && data.upgradePoints() >= up.cost(), "buy".equals(hover));
            c.wrap(up.description(), x0, b[3] + 6, x1 - x0, DeckUi.DIM, 10, Math.max(1, (bottom - 4 - b[3] - 6) / 10));
        } else {
            Card card = picked(data, s);
            FruitShop.Offer o = card.offer();
            MoveBook.Weight weight = o.line().weight();
            boolean open = data.open(card);
            String refusal = open ? "" : data.refusal(card);
            int badge = roomy ? 24 : 18;
            DeckUi.badge(c, symbol(weight), x0, y, badge, roomy ? 2 : 1, colour(weight));
            int tx = x0 + badge + 6;
            int kw = Math.min(70, c.width(card.key()) + 9);
            String use = card.use().isEmpty() ? "" : card.use() + "   ";
            float big = c.width(o.name()) * 1.25F <= x1 - tx ? 1.25F : 1.0F;
            c.bigText(c.fit(o.name(), (int) ((x1 - tx) / big)), tx, y, DeckUi.TEXT, false, big);
            String kind = weight.display + (o.group().isEmpty() ? "" : "  \u00b7  " + o.group());
            c.text(c.fit(kind, x1 - tx), tx, y + 13, 0xFF000000 | HakiView.mix(colour(weight), 0xFFFFFF, 0.25), false);
            // its key and its rest
            int cy = y + badge + 4;
            DeckUi.round(c, x0, cy, x0 + kw, cy + 12, 2, 0xFF2A384A);
            c.text(c.fit(card.key(), kw - 6), x0 + 5, cy + 2, DeckUi.BRASS_LIGHT, false);
            double rest = o.line().seconds() * com.hexhaki.piece.progress.ProgressConfig.get().cooldowns;
            String said = use + (rest > 0.0 ? Glyph.CLOCK + " " + HakiView.clock(rest) + (o.line().most() > 0 ? " at full" : "") : "");
            c.text(c.fit(said, x1 - x0 - kw - 8), x0 + kw + 8, cy + 2, DeckUi.DIM, false);
            if (open) {
                DeckUi.round(c, b[0], b[1], b[2], b[3], 2, 0xFF1A2B2A);
                DeckUi.outline(c, b[0], b[1], b[2], b[3], 2, 0xFF2F5A46);
                c.centered(Glyph.CHECK + (data.price(card) > 0 ? " Unlocked" : o.form().isEmpty() ? " Comes with the fruit" : " Comes with its form"),
                    (b[0] + b[2]) / 2, (b[1] + b[3]) / 2 - 4, DeckUi.GREEN, false);
            } else if (refusal.isEmpty()) {
                boolean armed = ("unlock " + o.id()).equals(s.armed) && time - s.armedAt < 4.0;
                String text = armed ? "Press again: " + data.price(card) + " points" : "Unlock for " + PieceText.count(data.price(card), "point");
                DeckUi.button(c, b, text, true, true, "unlock".equals(hover) || armed && time * 4 % 2 < 1);
            } else {
                DeckUi.round(c, b[0], b[1], b[2], b[3], 2, 0xFF1D1A20);
                DeckUi.outline(c, b[0], b[1], b[2], b[3], 2, 0xFF4A3036);
                String why = Glyph.LOCK + " " + refusal;
                if (c.width(why) > b[2] - b[0] - 6 && refusal.startsWith("Costs")) {
                    why = Glyph.LOCK + " " + (data.price(card) - data.free()) + " more to earn";
                }
                c.centered(c.fit(why, b[2] - b[0] - 6), (b[0] + b[2]) / 2, (b[1] + b[3]) / 2 - 4, 0xFFE0A08C, false);
            }
            c.wrap(card.about(), x0, b[3] + 6, x1 - x0, DeckUi.DIM, 10, Math.max(1, (bottom - 4 - b[3] - 6) / 10));
        }
        if (slots) {
            slots(c, l, all, s, hover, time);
        }
    }

    /** The nine quick slots: click one, or press its key, to put the open move picked there. */
    static void slots(UiCanvas c, LogbookView.Layout l, LogbookView.Data data, LogbookView.State s, String hover, double time) {
        int[] d = right(l);
        int ready = bindable(data.shop(), s);
        String say = ready >= 0 ? "click one to bind" : "";
        DeckUi.label(c, "Quick slots", d[0], slotsTop(l) + 1, ready >= 0 ? d[1] - c.width(say) - 8 : d[1]);
        c.text(say, d[1] - c.width(say), slotsTop(l) + 1, DeckUi.GREEN, false);
        for (int i = 0; i < 9; i++) {
            int[] b = slot(l, i);
            if (roomy(l)) {
                LogbookView.slot(c, b, i, data, s, hover, ready, time);
                continue;
            }
            boolean flash = s.flashed == i && time - s.flashedAt < 0.6;
            boolean holds = ready >= 0 && data.slotAbilities()[i] == ready;
            boolean over = ("slot:" + i).equals(hover);
            boolean full = !data.slotNames()[i].isEmpty();
            c.fill(b[0], b[1], b[2], b[3], flash ? 0xFF4A3C1C : over ? DeckUi.CARD_HOVER : DeckUi.CARD);
            DeckUi.border(c, b[0], b[1], b[2], b[3], flash || holds ? DeckUi.BRASS : over ? 0xFF33445A : DeckUi.CARD_EDGE);
            c.centered(c.fit(data.slotKeys()[i], b[2] - b[0] - 2), (b[0] + b[2]) / 2 + 1, b[1] + 3, full ? DeckUi.BRASS_LIGHT : DeckUi.FAINT, false);
        }
    }

    /** Light and sparks out of the move just opened. */
    static void burst(UiCanvas c, LogbookView.Layout l, Data data, LogbookView.State s, List<Line> lines, double time) {
        double t = (time - s.burstAt) / 1.1;
        if (s.burst.isEmpty() || t < 0 || t > 1) {
            return;
        }
        int y = top(l);
        for (int i = s.scroll; i < lines.size() && y + height(l, lines.get(i)) <= l.bottom() + 3; i++) {
            Line line = lines.get(i);
            for (int k = 0; line.heading() == null && !line.upgrades() && k < line.count(); k++) {
                if (!data.cards().get(line.first() + k).offer().id().equals(s.burst)) {
                    continue;
                }
                int[] b = cell(l, y, k);
                double fade = 1 - t;
                int rgb = HakiView.mix(data.colour() & 0xFFFFFF, 0xFFFFFF, 0.5);
                DeckUi.round(c, b[0], b[1], b[2], b[3], 2, (int) (0xD0 * fade * fade) << 24 | 0xFFFFFF);
                int grow = (int) Math.round(t * 12);
                DeckUi.outline(c, b[0] - grow, b[1] - grow, b[2] + grow, b[3] + grow, 3, (int) (0xE0 * fade) << 24 | rgb);
                int cx = (b[0] + b[2]) / 2;
                int cy = (b[1] + b[3]) / 2;
                for (int n = 0; n < 14; n++) {
                    double a = Math.PI * 2 * n / 14 + n * 0.7;
                    double out = (1 - Math.pow(1 - t, 3)) * (34 + n % 4 * 13);
                    int sx = cx + (int) Math.round(Math.cos(a) * out * 1.8) - 4;
                    int sy = cy + (int) Math.round(Math.sin(a) * out * 0.9 + t * t * 14) - 4;
                    int alpha = (int) (0xFF * Math.min(1.0, fade * 2));
                    c.text((n % 3 == 0 ? Glyph.STAR : Glyph.SPARKLE).toString(), sx, sy, Math.max(8, alpha) << 24 | 0xFFFFFF, false);
                }
            }
            y += height(l, line);
        }
    }

    /** No fruit eaten: one afloat on the sea, and where they are to be found. */
    static void none(UiCanvas c, LogbookView.Layout l, double time) {
        int w = Math.min(340, l.x1() - l.x0() - 40);
        int x0 = (l.x0() + l.x1() - w) / 2;
        int y0 = l.top() + 6;
        int y1 = Math.min(l.bottom() - 4, y0 + 170);
        int[] b = {x0, y0, x0 + w, y1};
        DeckUi.card(c, b, false, false);
        int horizon = y0 + (y1 - y0) * 30 / 100;
        int foot = y0 + (y1 - y0) * 52 / 100;
        c.gradient(x0 + 2, y0 + 2, x0 + w - 2, horizon, 0xFF16223A, 0xFF3A4A66);
        PirateUi.sea(c, x0 + 2, horizon, x0 + w - 2, foot, time, 0xFF1C4A70, 0xFF0E2338, PirateUi.CREST);
        int size = y1 - y0 > 120 ? 4 : 3;
        int bob = (int) Math.round(Math.sin(time * 1.6) * 3);
        DeckUi.symbol(c, Glyph.FRUIT, x0 + w / 2 - 9 * size / 2, horizon - 5 * size + bob, size);
        c.fill(x0 + w / 2 - 7 * size, horizon + 4 * size + 1, x0 + w / 2 + 7 * size, horizon + 4 * size + 2, 0x70C8E4F4);
        c.bigCentered("No Devil Fruit", x0 + w / 2, foot + 7, DeckUi.TEXT, false, 1.5F);
        int y = c.wrap("Eat one to gain its power, then open its moves here with skill points. A body holds only one: a second tears it apart.",
            x0 + 14, foot + 23, w - 28, DeckUi.DIM, 10, 3);
        Object[][] ways = {{Glyph.MAP, "Treasure maps"}, {Glyph.CHEST, "Cargo chests"}, {Glyph.SKULL, "Great beasts"}};
        int part = (w - 20) / ways.length;
        for (int i = 0; i < ways.length && y + 14 <= y1 - 3; i++) {
            String said = ways[i][0] + " " + ways[i][1];
            c.centered(c.fit(said, part - 4), x0 + 10 + part * i + part / 2, y + 5, DeckUi.BRASS_LIGHT, false);
        }
    }

    /** The line at the page's foot. */
    static String hint(LogbookView.Data all, LogbookView.State s, String hover) {
        Data data = all.shop();
        if (hover != null && hover.startsWith("slot:")) {
            int i = Integer.parseInt(hover.substring(5));
            String name = all.slotNames()[i];
            return all.slotKeys()[i] + ": " + (name.isEmpty() ? "empty" : name) + (bindable(data, s) >= 0 ? ". Click to put the move picked there." : ".");
        }
        if (data.cards().isEmpty()) {
            return "There is one of each Devil Fruit in the world.";
        }
        if (bindable(data, s) >= 0) {
            return "Click a quick slot, or press its key, to put it there.";
        }
        return data.free() > 0 ? "Pick a move and unlock it. The points come back if the fruit is lost." : "Every level brings a point.";
    }

    // ---------------------------------------------------------------------------------------------------------------- samples

    /** The Uo Uo no Mi some way opened, its dragon still ahead; or the Nika fruit ({@code nika}), with its upgrades. */
    public static Data sample(boolean nika) {
        String fruit = nika ? FruitShop.NIKA : "UO";
        List<Card> cards = new ArrayList<>();
        Set<String> bought = new java.util.HashSet<>();
        int i = 0;
        for (FruitShop.Offer o : FruitShop.offers(fruit)) {
            String key = o.key().replace("[", "").replace("]", "");
            cards.add(new Card(o, "passive".equals(key) ? "-" : key.replace(" hold", ""), key.endsWith("hold") ? "hold" : "tap", o.about(),
                nika || o.move() == null ? -1 : o.move().slot()));
            if (i % 3 != 2 && !o.transformation() && o.form().isEmpty()) {
                bought.add(o.id());
            }
            i++;
        }
        List<LogbookView.Entry> upgrades = nika ? List.of(LogbookView.Entry.upgrade("Elastic Reach", "The arms reach further.", 0, 2, 5, 2),
            LogbookView.Entry.upgrade("Rubber Body", "Blunt blows hurt less.", 1, 5, 5, 0),
            LogbookView.Entry.upgrade("Impact", "The arms strike harder.", 2, 0, 5, 1)) : List.of();
        return new Data(fruit, nika ? "Hito Hito no Mi, Model: Nika" : "Uo Uo no Mi, Model: Azure Dragon", nika ? 0xFFF2F0E6 : 0xFF4AA3E0, item(fruit), cards, bought,
            nika ? 6 : 27, upgrades, nika ? 3 : -1);
    }

    /** Formats a count of points as the banner does (for the badge on the page's tab). */
    static String badge(Data data) {
        int can = 0;
        for (Card card : data.cards()) {
            can += !data.open(card) && data.refusal(card).isEmpty() ? 1 : 0;
        }
        return can > 0 ? PieceRules.berries(can) : "";
    }
}
