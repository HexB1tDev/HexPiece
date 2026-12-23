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

import com.hexhaki.piece.Alignment;
import com.hexhaki.piece.Faction;
import com.hexhaki.piece.PieceProfile;
import com.hexhaki.piece.PieceRules;
import com.hexhaki.piece.chat.Glyph;
import com.hexhaki.piece.progress.Attribute;
import com.hexhaki.piece.progress.ProgressConfig;
import com.hexhaki.piece.progress.ProgressRules;
import java.util.List;

/**
 * The log's first page, the Masteries (pure, drawn inside {@link LogbookView}, previewed by tools/preview/UiPreview). Every level gives a
 * skill point, for a mastery here, a Haki ({@link HakiView}) or a move of the fruit ({@link FruitView}). On the left the player's level on
 * a gold medal, its ring filling with their XP, the points still to spend, then the four masteries as tiles, each with its own symbol,
 * what it does now, a bar filling to its next rank and a + to press: once for a point, held for more. On the right the mastery picked:
 * each thing it does now and with the next points side by side, the spend buttons (+1, +5, +10, Max) and Auto, which puts every new point
 * there on its own. With none picked (the medal pressed, or the page just opened) the player at a glance, what earns XP and what the next
 * levels open.
 */
public final class MasteriesView {
    /**
     * The player's progress as the page shows it: level, XP into it and to the next, each attribute's points, the points free, locks, and
     * the attribute every new point goes into on its own (its ordinal, -1 none).
     */
    public record Progress(int level, long xp, long toNext, int[] spent, int free, boolean[] locked, int focus) {
        public Progress(int level, long xp, long toNext, int[] spent, int free) {
            this(level, xp, toNext, spent, free, new boolean[Attribute.values().length], -1);
        }

        public int points(Attribute a) {
            return a.ordinal() < this.spent.length ? this.spent[a.ordinal()] : 0;
        }

        /** {@code a}'s points still shut (a Haki before its quests: ProgressRules.lock). */
        public boolean locked(Attribute a) {
            return a.ordinal() < this.locked.length && this.locked[a.ordinal()];
        }

        /** Points {@code a} can still take now: none while locked, else what is free up to its cap. */
        public int room(Attribute a) {
            return this.locked(a) ? 0 : Math.max(0, Math.min(this.free, ProgressRules.cap(a) - this.points(a)));
        }
    }

    static final int HEAD_H = 42;
    /** A tile's most height, and the least that has room for its second line. */
    static final int TILE_H = 54;
    static final int TALL = 36;
    /** The spend buttons, in order ({@code spend:N}; "Max" spends all that fit: {@link #MAX}). */
    static final int[] STEPS = {1, 5, 10};
    public static final int MAX = 5000;
    /** The padlock's shackle. */
    static final int CHAIN = 0xFF9A958D;

    private MasteriesView() {
    }

    /** Each attribute's own symbol. */
    public static Glyph symbol(Attribute a) {
        return switch (a) {
            case STRENGTH -> Glyph.STRENGTH;
            case STAMINA -> Glyph.BOLT;
            case VITALITY -> Glyph.HEART_RED;
            case ARMAMENT -> Glyph.GAUNTLET;
            case VISUAL -> Glyph.EYE;
            case CONQUEROR -> Glyph.HAKI;
            case EXPERTISE -> Glyph.TOOLS;
        };
    }

    // ---------------------------------------------------------------------------------------------------------------- boxes

    /** The {@code i}th mastery's tile, one under the other, never past the page's bottom. */
    public static int[] row(LogbookView.Layout l, int i) {
        int[] r = l.list();
        int h = Math.max(14, Math.min(TILE_H, (l.bottom() - l.top() - HEAD_H) / 4));
        int y = l.top() + HEAD_H + i * h;
        return new int[] {r[0], y, r[1], y + h - (h >= TALL ? 4 : 2)};
    }

    /** A tile's + (spend a point), at its right end, square. */
    static int[] plus(LogbookView.Layout l, int i) {
        int[] b = row(l, i);
        int size = Math.min(b[3] - b[1] >= TALL ? 17 : 12, b[3] - b[1] - 4);
        int y = (b[1] + b[3] - size) / 2;
        return new int[] {b[2] - 3 - size, y, b[2] - 3, y + size};
    }

    /** The level's medal and its line: pressed, the player at a glance. */
    static int[] medal(LogbookView.Layout l) {
        return new int[] {l.list()[0], l.top() - 2, l.list()[1], l.top() + HEAD_H - 6};
    }

    /** The {@code k}th spend button of the attribute picked (0 to 3: +1, +10, +100, Max), under what the attribute does. */
    static int[] spendButton(LogbookView.Layout l, int k, Attribute a) {
        int[] d = l.detail();
        int y = l.top() + 73 + 12 * ProgressRules.stats(a, 0).size();
        int n = STEPS.length + 1;
        int w = Math.min(56, (d[1] - d[0] - 4 * (n - 1)) / n);
        int x = d[0] + k * (w + 4);
        return new int[] {x, y, x + w, y + 16};
    }

    /** The Auto switch, top right of the attribute picked. */
    static int[] auto(LogbookView.Layout l) {
        int[] d = l.detail();
        return new int[] {d[1] - 46, l.top() + 1, d[1], l.top() + 15};
    }

    /** The glance's "Change" button for the title worn (when any is earned). */
    static int[] titleButton(LogbookView.Layout l) {
        int[] d = l.detail();
        int y = l.top() + 50;
        return new int[] {d[1] - 46, y - 3, d[1], y + 10};
    }

    static boolean picked(LogbookView.State s) {
        return s.picked >= 0 && s.picked < Attribute.MASTERIES.size();
    }

    /**
     * "attr:N" (an attribute's tile, -1 the medal), "plus:N" (its +), "spend:1/10/100/5000", "auto:N" (every new point there, or no more),
     * "title" (the Legend page, at the titles), or null.
     */
    public static String at(LogbookView.Layout l, Progress p, LogbookView.State s, double x, double y) {
        if (!picked(s) && !QuestsView.titles.isEmpty() && LogbookView.inside(titleButton(l), x, y)) {
            return "title";
        }
        if (LogbookView.inside(medal(l), x, y)) {
            return "attr:-1";
        }
        List<Attribute> all = Attribute.MASTERIES;
        for (int i = 0; i < all.size(); i++) {
            if (p.room(all.get(i)) > 0 && LogbookView.inside(plus(l, i), x, y)) {
                return "plus:" + i;
            }
            if (LogbookView.inside(row(l, i), x, y)) {
                return "attr:" + i;
            }
        }
        if (picked(s)) {
            if (LogbookView.inside(auto(l), x, y)) {
                return "auto:" + (p.focus() == s.picked ? -1 : s.picked);
            }
            for (int k = 0; k <= STEPS.length && p.room(all.get(s.picked)) > 0; k++) {
                if (LogbookView.inside(spendButton(l, k, all.get(s.picked)), x, y)) {
                    return "spend:" + (k < STEPS.length ? STEPS[k] : MAX);
                }
            }
        }
        return null;
    }

    /**
     * How many points a held + (or spend button) puts in at once after {@code held} milliseconds: one for the first second and a half,
     * then two and three, so a hundred take a few seconds as easily as one takes a press.
     */
    public static int heldStep(long held) {
        return held < 1500L ? 1 : held < 3000L ? 2 : 3;
    }

    // ---------------------------------------------------------------------------------------------------------------- drawing

    public static void draw(UiCanvas c, LogbookView.Layout l, LogbookView.Data data, LogbookView.State s, String hover, double time) {
        Progress p = data.progress();
        level(c, l, p, !picked(s) || "attr:-1".equals(hover), time);
        for (int i = 0; i < Attribute.MASTERIES.size(); i++) {
            tile(c, l, p, Attribute.MASTERIES.get(i), s.picked == i, hover, s.pulse == i ? time - s.pulseAt : 99.0, time);
        }
        // the right: the mastery picked, or the player at a glance
        if (picked(s)) {
            detail(c, l, data, Attribute.MASTERIES.get(s.picked), hover, time);
        } else {
            glance(c, l, data, hover);
        }
    }

    /** The level: its number on a gold medal ringed with the XP earned, its XP beside it, and the points to spend. */
    static void level(UiCanvas c, LogbookView.Layout l, Progress p, boolean lit, double time) {
        int[] list = l.list();
        int top = l.top();
        double share = p.toNext() <= 0 ? 1.0 : Math.min(1.0, p.xp() / (double) p.toNext());
        float cx = list[0] + 17;
        float cy = top + 16;
        PirateUi.circle(c, cx + 1, cy + 2, 16, 0x50000000);
        PirateUi.circle(c, cx, cy, 16, 0xFF1A2432);
        int beads = 24;
        for (int k = 0; k < beads; k++) {
            double a = Math.PI * 2 * k / beads - Math.PI / 2;
            boolean on = k < share * beads;
            int x = Math.round(cx + (float) Math.cos(a) * 14);
            int y = Math.round(cy + (float) Math.sin(a) * 14);
            c.fill(x - 1, y - 1, x + 1, y + 1, on ? DeckUi.BRASS_LIGHT : 0xFF33425A);
        }
        PirateUi.circle(c, cx, cy, 11.5F, 0xFF8A6828);
        PirateUi.circle(c, cx, cy, 10.5F, lit ? 0xFFFFE08E : 0xFFF0C660);
        PirateUi.circle(c, cx, cy + 1, 9.0F, lit ? 0xFFF6D06C : 0xFFDDAF4A);
        String n = String.valueOf(p.level());
        float big = n.length() <= 2 ? 1.5F : 1.0F;
        c.bigCentered(n, Math.round(cx + 0.5F), Math.round(cy - 4 * big + 0.5F), DeckUi.BRASS_INK, false, big);
        int x0 = list[0] + 39;
        int x1 = list[1];
        c.bigText("Level " + p.level(), x0, top, DeckUi.TEXT, false, x1 - x0 > 190 ? 1.5F : 1.0F);
        String xp = p.toNext() <= 0 ? "the highest" : PieceRules.berries(p.xp()) + " / " + PieceRules.berries(p.toNext()) + (x1 - x0 > 160 ? " XP" : "");
        c.text(xp, x1 - c.width(xp), top + (x1 - x0 > 190 ? 3 : 0), DeckUi.DIM, false);
        DeckUi.brassBar(c, x0, top + 14, x1, top + 19, share);
        if (p.free() > 0) {
            // the points to spend glow (a slow pulse), so they are seen
            String free = Glyph.STAR + " " + PieceRules.berries(p.free()) + (p.free() == 1 ? " point" : " points") + " to spend";
            float pulse = (float) (0.5 + 0.5 * Math.sin(time * 3.0));
            int w = Math.min(x1 - x0, c.width(free) + 8);
            DeckUi.round(c, x0, top + 22, x0 + w, top + 34, 2, 0xFF3A2E14);
            DeckUi.outline(c, x0, top + 22, x0 + w, top + 34, 2, (int) (0x70 + 0x8F * pulse) << 24 | DeckUi.BRASS_LIGHT & 0xFFFFFF);
            c.text(c.fit(free, w - 6), x0 + 4, top + 24, DeckUi.BRASS_LIGHT, false);
        } else if (p.toNext() > 0) {
            c.text(c.fit(PieceRules.berries(p.toNext() - p.xp()) + " XP to the next point", x1 - x0), x0, top + 24, DeckUi.FAINT, false);
        }
    }

    /** A mastery's tile: its symbol, name, what it does now, its points and its bar to the next rank, its +; a flash as points go in. */
    static void tile(UiCanvas c, LogbookView.Layout l, Progress p, Attribute a, boolean picked, String hover, double since, double time) {
        int i = a.ordinal();
        int[] b = row(l, i);
        boolean over = ("attr:" + i).equals(hover) || ("plus:" + i).equals(hover);
        boolean tall = b[3] - b[1] >= TALL - 4;
        boolean room = p.room(a) > 0;
        int n = p.points(a);
        int h = b[3] - b[1];
        DeckUi.card(c, b, picked, over);
        int box = Math.min(34, h - 8);
        int size = Math.max(1, (box - 4) / 9);
        int lift = over ? (int) Math.round(Math.sin(time * 6.0)) : 0;
        DeckUi.badge(c, symbol(a), b[0] + 4, b[1] + (h - box) / 2, box, 0, a.colour & 0xFFFFFF);
        DeckUi.symbol(c, symbol(a), b[0] + 4 + (box - 9 * size) / 2, b[1] + (h - box) / 2 + (box - 9 * size) / 2 + lift, size);
        if (since < 0.6) {
            // points just went in: a ring of its colour off the badge
            float t = (float) (since / 0.6);
            HakiView.ring(c, b, b[0] + 4 + box / 2.0F, b[1] + h / 2.0F, box * (0.5F + 1.6F * t), (int) (0xE0 * (1 - t)) << 24 | light(a) & 0xFFFFFF, 1);
        }
        int x = b[0] + box + 11;
        int right = room ? plus(l, i)[0] - 5 : b[2] - 6;
        String points = n + " / " + ProgressRules.cap(a);
        c.text(points, right - c.width(points), b[1] + (tall ? 6 : Math.max(2, h / 2 - 10)), n > 0 ? DeckUi.BRASS_LIGHT : DeckUi.FAINT, false);
        String name = p.focus() == i ? a.display + " " + Glyph.STAR : a.display; // (every new point comes here)
        c.text(c.fit(name, right - x - c.width(points) - 6), x, b[1] + (tall ? 6 : Math.max(2, h / 2 - 10)),
            p.focus() == i ? DeckUi.BRASS_LIGHT : DeckUi.TEXT, false);
        if (tall) {
            c.text(c.fit(ProgressRules.brief(a, n), right - x), x, b[1] + 6 + (h >= 44 ? 13 : 10), n > 0 ? 0xFFC9D2DD : DeckUi.FAINT, false);
        }
        int bar = b[3] - (tall ? h >= 44 ? 13 : 9 : Math.max(5, h / 2 - 3));
        DeckUi.bar(c, x, bar, right, bar + (tall ? 6 : 4), n / (double) ProgressRules.cap(a), light(a), a.colour);
        for (int mark : new int[] {25, 50, 75}) {
            int mx = x + (right - x) * mark / 100;
            c.fill(mx, bar + 1, mx + 1, bar + (tall ? 5 : 3), 0x70101720);
        }
        if (room) {
            plusButton(c, plus(l, i), ("plus:" + i).equals(hover));
        }
    }

    /** An attribute's colour lit, for its bar (Armament's own is near black: its violet instead). */
    static int light(Attribute a) {
        int rgb = a == Attribute.ARMAMENT ? 0x8A6AE0 : a.colour & 0xFFFFFF;
        return 0xFF000000 | mix(rgb >> 16 & 255) << 16 | mix(rgb >> 8 & 255) << 8 | mix(rgb & 255);
    }

    private static int mix(int v) {
        return v + (255 - v) * 2 / 5;
    }

    /** A gold + to press, lit under the pointer. */
    static void plusButton(UiCanvas c, int[] q, boolean hot) {
        DeckUi.button(c, q, "", true, true, hot);
        int cx = (q[0] + q[2]) / 2;
        int cy = (q[1] + q[3]) / 2;
        int arm = Math.max(2, (q[2] - q[0]) / 2 - (q[2] - q[0] > 13 ? 4 : 3));
        int odd = (q[2] - q[0]) % 2;
        c.fill(cx - arm, cy - 1, cx + arm + odd, cy + 1 + odd, DeckUi.BRASS_INK);
        c.fill(cx - 1, cy - arm, cx + 1 + odd, cy + arm + odd, DeckUi.BRASS_INK);
    }

    /** A padlock (its shackle, its brass body, its keyhole), at ({@code cx}, {@code cy}); brighter under the pointer. */
    static void padlock(UiCanvas c, float cx, float cy, boolean hover) {
        int x = Math.round(cx);
        int y = Math.round(cy);
        int body = hover ? 0xFFE8B84A : 0xFFC9962E;
        c.fill(x - 3, y - 6, x + 3, y - 5, CHAIN);
        c.fill(x - 3, y - 6, x - 2, y - 1, CHAIN);
        c.fill(x + 2, y - 6, x + 3, y - 1, CHAIN);
        c.fill(x - 5, y - 2, x + 5, y + 6, 0xFF5A3A10);
        c.fill(x - 4, y - 1, x + 4, y + 5, body);
        c.fill(x - 4, y - 1, x + 4, y, 0xFFF4DC8A);
        c.fill(x - 1, y + 1, x + 1, y + 4, 0xFF3A2208);
    }

    /** The attribute picked: its rank, each thing it does now and with more points, the spend buttons, Auto. */
    static void detail(UiCanvas c, LogbookView.Layout l, LogbookView.Data data, Attribute a, String hover, double time) {
        Progress p = data.progress();
        int[] d = l.detail();
        int top = l.top();
        int w = d[1] - d[0];
        int n = p.points(a);
        int cap = ProgressRules.cap(a);
        DeckUi.badge(c, symbol(a), d[0], top, 24, 2, a.colour & 0xFFFFFF);
        c.bigText(a.display, d[0] + 30, top + 1, DeckUi.TEXT, false, 1.5F);
        int rank = ProgressRules.rank(a, n);
        String at = (rank > 0 ? "Rank " + rank + "  \u00b7  " : "") + PieceRules.berries(n) + " of " + PieceRules.berries(cap);
        c.text(c.fit(at, w - 80), d[0] + 30, top + 15, DeckUi.BRASS_LIGHT, false);
        c.wrap(a.blurb, d[0], top + 29, w, DeckUi.DIM, 10, 2);
        boolean auto = p.focus() == a.ordinal();
        DeckUi.button(c, auto(l), "Auto", auto, true, hover != null && hover.startsWith("auto:"));
        int room = p.room(a);
        // the points the second column shows: the button under the pointer, else one
        int more = hover != null && hover.startsWith("spend:") ? Integer.parseInt(hover.substring(6)) : 1;
        more = Math.min(more, room > 0 && more > 1 ? room : cap - n);
        int y = top + 51;
        int mid = d[1] - (w > 230 ? 118 : 96);
        c.text("NOW", mid, y, DeckUi.BRASS_DARK, false);
        if (n < cap) {
            String with = "WITH " + PieceRules.berries(more) + " MORE";
            c.text(c.width(with) > d[1] - mid - 40 ? "+" + PieceRules.berries(more) : with, mid + 48, y, DeckUi.BRASS_DARK, false);
        }
        DeckUi.rule(c, d[0], y + 10, d[1]);
        y += 14;
        List<ProgressRules.Stat> now = ProgressRules.stats(a, n);
        List<ProgressRules.Stat> then = ProgressRules.stats(a, Math.min(cap, n + Math.max(1, more)));
        for (int k = 0; k < now.size(); k++) {
            c.text(c.fit(now.get(k).label(), mid - d[0] - 6), d[0], y, DeckUi.TEXT, false);
            c.text(now.get(k).value(), mid, y, DeckUi.TEXT, false);
            if (n < cap) {
                boolean grows = !then.get(k).value().equals(now.get(k).value());
                c.text(c.fit(then.get(k).value(), d[1] - mid - 48), mid + 48, y, grows ? DeckUi.GREEN : DeckUi.FAINT, false);
            }
            y += 12;
        }
        int[] first = spendButton(l, 0, a);
        for (int k = 0; k <= STEPS.length && room > 0; k++) {
            int step = k < STEPS.length ? STEPS[k] : MAX;
            boolean on = k == STEPS.length || step <= room;
            DeckUi.button(c, spendButton(l, k, a), k < STEPS.length ? "+" + step : "Max", k == 0, on, on && ("spend:" + step).equals(hover));
        }
        if (room <= 0) {
            c.text(c.fit(n >= cap ? "At its very top." : "The next level brings a point.", w), d[0], first[1] + 4,
                n >= cap ? DeckUi.GREEN : DeckUi.FAINT, false);
        }
        y = first[3] + 7;
        if (n < cap && y + 9 <= l.bottom()) {
            int next = ProgressRules.nextRank(a, n);
            c.text(c.fit(Glyph.STAR + " Rank " + (rank + 1) + " in " + PieceRules.berries(next - n) + (next - n == 1 ? " point" : " points"), w),
                d[0], y, DeckUi.DIM, false);
            y += 12;
        }
        if (y + 9 <= l.bottom()) {
            c.wrap(auto ? "Every new point comes here on its own." : note(a), d[0], y, w, DeckUi.DIM, 10, Math.max(1, (l.bottom() - y) / 10));
        }
    }

    /** Where each mastery's points tell (the page's last lines). */
    static String note(Attribute a) {
        return switch (a) {
            case STRENGTH -> "Fists and blades gain from it only while Armament is on. Fruits and abilities always do.";
            case STAMINA -> "The yellow bar by the hotbar. It fills again by itself once no Haki is on.";
            case VITALITY -> "One bar by the hotbar holds it all, the level beside it.";
            case EXPERTISE -> "Pots, planks and fishing lines all go better.";
            default -> "";
        };
    }

    /** Nothing picked: the player at a glance, what earns XP, what the next levels open, their alignment. */
    static void glance(UiCanvas c, LogbookView.Layout l, LogbookView.Data data, String hover) {
        PieceProfile p = data.profile();
        int[] d = l.detail();
        int left = d[0];
        int right = d[1];
        int y = l.top();
        DeckUi.label(c, "At a glance", left, y + 2, right);
        y += 14;
        String worn = QuestsView.title;
        String earned = QuestsView.titles.isEmpty() ? "None earned yet" : worn.isEmpty() ? "None worn (" + QuestsView.titles.size() + " earned)" : worn;
        boolean marine = p.faction() == Faction.MARINE;
        Object[][] facts = {{marine ? Glyph.ANCHOR : Glyph.SKULL, p.faction().choice() ? p.faction().display() + ", " + p.title() : "No flag yet"},
            {Glyph.FRUIT, data.fruit() == null || data.fruit().isEmpty() ? "No Devil Fruit" : data.fruit()}, null, {Glyph.CROWN, earned}};
        for (int i = 0; i < facts.length; i++) {
            Object[] fact = facts[i];
            if (fact == null) {
                fact = new Object[] {Glyph.STAR, next(p, data.progress().level())};
            }
            int room = right - left - 14 - (i == 3 && !QuestsView.titles.isEmpty() ? 50 : 0);
            c.text(fact[0].toString(), left, y, 0xFFFFFFFF, false);
            c.text(c.fit((String) fact[1], room), left + 14, y, i == 3 && !worn.isEmpty() ? DeckUi.BRASS_LIGHT : DeckUi.TEXT, false);
            y += 12;
        }
        if (!QuestsView.titles.isEmpty()) {
            DeckUi.button(c, titleButton(l), "Change", false, true, "title".equals(hover));
        }
        y += 4;
        int below = p.faction().choice() ? 40 : 24;
        DeckUi.label(c, "What earns XP", left, y, right);
        y += 12;
        ProgressConfig cfg = ProgressConfig.get();
        Object[][] deeds = {{Glyph.SCROLL, "Quests", "by the quest"}, {Glyph.SWORDS, "Foes beaten", "by their health"},
            {Glyph.SKULL, "A sea beast", xp(cfg, "sea_beast")}, {Glyph.WHEEL, "A ship sunk", xp(cfg, "ship_sunk") + " a tier"},
            {Glyph.CHEST, "A treasure dug up", xp(cfg, "treasure")}, {Glyph.TOOLS, "A new dish cooked", xp(cfg, "new_dish")}};
        for (Object[] deed : deeds) {
            if (y + 11 > l.bottom() - below) {
                break;
            }
            String worth = (String) deed[2];
            c.text(deed[0].toString(), left, y, 0xFFFFFFFF, false);
            c.text(worth, right - c.width(worth), y, DeckUi.BRASS_LIGHT, false);
            c.text(c.fit((String) deed[1], right - left - 20 - c.width(worth)), left + 14, y, DeckUi.TEXT, false);
            y += 12;
        }
        y += 4;
        if (y + 16 <= l.bottom()) {
            int a = p.alignment();
            LogbookView.label(c, "Alignment", left, y);
            String said = Alignment.label(a) + " " + (a > 0 ? "+" + a : String.valueOf(a));
            c.text(said, right - c.width(said), y, Alignment.evil(a) ? DeckUi.RED : Alignment.good(a) ? DeckUi.BRASS_LIGHT : DeckUi.TEXT, false);
            alignment(c, left, y + 11, right, y + 15, a);
            y += 20;
        }
        long next = PieceRules.nextTitle(p.faction(), p.renown());
        if (p.faction().choice() && next > 0 && y + 10 <= l.bottom()) {
            String goal = p.faction() == Faction.PIRATE ? "Next title at " + PieceRules.berries(next) + " berries"
                : "Next rank at " + PieceRules.berries(next) + " honor";
            c.text(c.fit(goal, right - left), left, y + 2, DeckUi.DIM, false);
        }
    }

    private static String xp(ProgressConfig cfg, String deed) {
        return "+" + Math.round(cfg.xp(deed)) + " XP";
    }

    /** What the levels ahead open first: the nearest quest that waits for one ("" none left). */
    static String next(PieceProfile p, int level) {
        com.hexhaki.piece.quest.QuestDef best = opened(p.faction().choice() ? p.faction().name() : "", level + 1, Integer.MAX_VALUE);
        return best == null ? "Every quest's level reached" : "Level " + best.level() + " opens \"" + best.title() + "\"";
    }

    /** The first quest the levels {@code from} to {@code to} open to {@code side}, or null. */
    public static com.hexhaki.piece.quest.QuestDef opened(String side, int from, int to) {
        com.hexhaki.piece.quest.QuestDef best = null;
        for (com.hexhaki.piece.quest.QuestDef q : com.hexhaki.piece.quest.QuestBook.all()) {
            boolean mine = q.side() == null || q.side().isEmpty() || q.side().equalsIgnoreCase(side);
            if (mine && q.level() >= from && q.level() <= to && (best == null || q.level() < best.level())) {
                best = q;
            }
        }
        return best;
    }

    /**
     * The alignment bar on the dark page: pure evil at the left end, neutral at the mark in the middle, pure good at the right end;
     * filled from the middle out to the value (red towards evil, gold towards good), a pointer over it.
     */
    static void alignment(UiCanvas c, int x0, int y0, int x1, int y1, int value) {
        int mid = (x0 + x1) / 2;
        c.fill(x0, y0, mid, y1, 0xFF2A1A20);
        c.fill(mid, y0, x1, y1, 0xFF2A2618);
        int at = x0 + Math.round((x1 - x0) * Alignment.along(value));
        if (at < mid) {
            c.gradient(at, y0, mid, y1, 0xFFE0565A, 0xFF9E2A33);
        } else if (at > mid) {
            c.gradient(mid, y0, at, y1, DeckUi.BRASS_LIGHT, 0xFFB5852F);
        }
        DeckUi.border(c, x0, y0, x1, y1, 0xFF26313F);
        c.fill(mid, y0 - 1, mid + 1, y1 + 1, DeckUi.DIM);
        int px = Math.max(x0 + 2, Math.min(x1 - 2, at));
        c.polygon(new float[] {px - 2.5F, px + 2.5F, px}, new float[] {y0 - 4.0F, y0 - 4.0F, y0}, DeckUi.TEXT);
    }

    /** A sample: level 88, part way to 89, 27 points free; the Conqueror's still in chains; Auto on Vitality. */
    public static Progress sample() {
        int[] spent = {18, 6, 9, 0, 14, 5, 0};
        boolean[] locked = new boolean[Attribute.values().length];
        locked[Attribute.CONQUEROR.ordinal()] = true;
        return new Progress(88, 3120, ProgressRules.toNext(88), spent, 27, locked, Attribute.VITALITY.ordinal());
    }
}
