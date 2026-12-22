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
import java.util.ArrayList;
import java.util.List;

/**
 * The log's first page, the Masteries (pure, drawn inside {@link LogbookView}, previewed by tools/preview/UiPreview). Every level gives a
 * point for one of eight attributes. On the left the player's level on a gold medal, its ring filling with their XP, the points still to
 * spend, then the eight attributes as tiles, each with its own symbol, what it does now, a bar filling to its next rank and a + to press:
 * once for a point, held for more and more. A Haki whose quests are not done yet (ProgressRules.lock) is bound in chains and takes no
 * points; picked, it names the quest that opens it. On the right the attribute picked: each thing it does now and with the next points
 * side by side, the spend buttons (+1, +10, +100, Max) and Auto, which puts every new point there on its own. With none picked (the medal
 * pressed, or the page just opened) the player at a glance, what earns XP and what the next levels open.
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

    /** One key of the fruit's ladder: the key, the points it needs, the move on it ("" none). */
    public record Rung(String key, int needs, String move) {
    }

    static final int HEAD_H = 42;
    /** A tile's most height, and the least that has room for its second line. */
    static final int TILE_H = 50;
    static final int TALL = 36;
    /** The spend buttons, in order ({@code spend:N}; "Max" spends all that fit: {@link #MAX}). */
    static final int[] STEPS = {1, 10, 100};
    public static final int MAX = 5000;
    /** The padlock's shackle. */
    static final int CHAIN = 0xFF9A958D;

    private MasteriesView() {
    }

    /** Each attribute's own symbol. */
    public static Glyph symbol(Attribute a) {
        return switch (a) {
            case VITALITY -> Glyph.HEART_RED;
            case ENDURANCE -> Glyph.SHIELD;
            case COMBAT -> Glyph.SWORDS;
            case ARMAMENT -> Glyph.GAUNTLET;
            case VISUAL -> Glyph.EYE;
            case CONQUEROR -> Glyph.HAKI;
            case FRUIT -> Glyph.FRUIT;
            case EXPERTISE -> Glyph.TOOLS;
        };
    }

    // ---------------------------------------------------------------------------------------------------------------- boxes

    /** The {@code i}th attribute's tile: two to a row, four rows, never past the page's bottom. */
    public static int[] row(LogbookView.Layout l, int i) {
        int[] r = l.list();
        int h = Math.max(14, Math.min(TILE_H, (l.bottom() - l.top() - HEAD_H) / 4));
        int w = (r[1] - r[0] - 4) / 2;
        int x = r[0] + i % 2 * (w + 4);
        int y = l.top() + HEAD_H + i / 2 * h;
        return new int[] {x, y, x + w, y + h - (h >= TALL ? 4 : 2)};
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
        return s.picked >= 0 && s.picked < Attribute.values().length;
    }

    /**
     * "attr:N" (an attribute's tile, -1 the medal), "plus:N" (its +), "spend:1/10/100/5000", "auto:N" (every new point there, or no more),
     * "title" (the next title worn), or null.
     */
    public static String at(LogbookView.Layout l, Progress p, LogbookView.State s, double x, double y) {
        if (!picked(s) && !QuestsView.titles.isEmpty() && LogbookView.inside(titleButton(l), x, y)) {
            return "title";
        }
        if (LogbookView.inside(medal(l), x, y)) {
            return "attr:-1";
        }
        Attribute[] all = Attribute.values();
        for (int i = 0; i < all.length; i++) {
            if (p.room(all[i]) > 0 && LogbookView.inside(plus(l, i), x, y)) {
                return "plus:" + i;
            }
            if (LogbookView.inside(row(l, i), x, y)) {
                return "attr:" + i;
            }
        }
        if (picked(s) && !p.locked(all[s.picked])) {
            if (LogbookView.inside(auto(l), x, y)) {
                return "auto:" + (p.focus() == s.picked ? -1 : s.picked);
            }
            for (int k = 0; k <= STEPS.length && p.room(all[s.picked]) > 0; k++) {
                if (LogbookView.inside(spendButton(l, k, all[s.picked]), x, y)) {
                    return "spend:" + (k < STEPS.length ? STEPS[k] : MAX);
                }
            }
        }
        return null;
    }

    /**
     * How many points a held + (or spend button) puts in at once after {@code held} milliseconds: one for the first second, then more and
     * more, so a thousand take a few seconds as easily as one takes a press.
     */
    public static int heldStep(long held) {
        return held < 1000L ? 1 : held < 2000L ? 3 : held < 3000L ? 10 : held < 4500L ? 40 : 150;
    }

    // ---------------------------------------------------------------------------------------------------------------- drawing

    public static void draw(UiCanvas c, LogbookView.Layout l, LogbookView.Data data, LogbookView.State s, String hover, double time) {
        Progress p = data.progress();
        level(c, l, p, !picked(s) || "attr:-1".equals(hover), time);
        Attribute[] all = Attribute.values();
        for (int i = 0; i < all.length; i++) {
            tile(c, l, p, all[i], s.picked == i, hover, time);
        }
        // the right: the attribute picked, or the player at a glance
        if (picked(s)) {
            detail(c, l, data, all[s.picked], hover, time);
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

    /** An attribute's tile: its symbol, name, what it does now, its bar to the next rank, its +. */
    static void tile(UiCanvas c, LogbookView.Layout l, Progress p, Attribute a, boolean picked, String hover, double time) {
        int i = a.ordinal();
        int[] b = row(l, i);
        boolean over = ("attr:" + i).equals(hover) || ("plus:" + i).equals(hover);
        boolean locked = p.locked(a);
        boolean tall = b[3] - b[1] >= TALL - 4;
        boolean room = p.room(a) > 0;
        int n = p.points(a);
        DeckUi.card(c, b, picked, over);
        int x;
        if (tall) {
            DeckUi.badge(c, symbol(a), b[0] + 4, b[1] + 4, 22, 2, locked ? 0x5A6370 : a.colour & 0xFFFFFF);
            x = b[0] + 30;
        } else {
            DeckUi.symbol(c, symbol(a), b[0] + 4, b[1] + Math.max(2, (b[3] - b[1] - 9) / 2 - 2), 1);
            x = b[0] + 14;
        }
        int right = room ? plus(l, i)[0] - (tall ? 3 : 0) : b[2] - 4;
        c.text(c.fit(a.display, right - x), x, b[1] + (tall ? 5 : Math.max(2, (b[3] - b[1] - 9) / 2 - 1)),
            locked ? DeckUi.DIM : p.focus() == i ? DeckUi.BRASS_LIGHT : DeckUi.TEXT, false);
        if (locked) {
            if (tall) {
                c.text(c.fit("quest needed", b[2] - x - 3), x, b[1] + 16, 0xFFC08C6A, false);
            }
            c.fill(b[0] + 1, b[1] + 2, b[2] - 1, b[3] - 2, 0x48101720);
            if (tall) {
                QuestsView.chained(c, b[2] - 24, b[3] - 9, 19.0F, 4.0F, over);
            } else {
                DeckUi.symbol(c, Glyph.LOCK, b[2] - 12, b[1] + (b[3] - b[1] - 9) / 2, 1);
            }
            return;
        }
        int bar = b[3] - (tall ? 11 : 6);
        if (tall) {
            c.text(c.fit(ProgressRules.brief(a, n), right - x), x, b[1] + 16, n > 0 ? 0xFFC9D2DD : DeckUi.FAINT, false);
            // the points themselves, before the bar
            String pts = String.valueOf(n);
            c.text(pts, b[0] + 5, bar - 1, n > 0 ? DeckUi.BRASS_LIGHT : DeckUi.FAINT, false);
            DeckUi.bar(c, b[0] + 8 + Math.max(12, c.width(pts)), bar, right, bar + 5, ProgressRules.toRank(a, n), light(a), a.colour);
        } else {
            DeckUi.bar(c, b[0] + 15, bar, right, bar + 3, ProgressRules.toRank(a, n), light(a), a.colour);
        }
        if (p.focus() == i && tall) {
            DeckUi.symbol(c, Glyph.STAR, b[2] - 11, b[1] + 2, 1); // every new point comes here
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

    /** The quest that opens {@code a} ("" none), as QuestBook names it. */
    static String opener(Attribute a) {
        String power = ProgressRules.lock(a);
        com.hexhaki.piece.quest.QuestDef q = power == null ? null : com.hexhaki.piece.quest.QuestBook.first(power);
        com.hexhaki.piece.quest.QuestDef last = power == null ? null : com.hexhaki.piece.quest.QuestBook.unlocking(power);
        if (q == null || last == null) {
            return "";
        }
        return "\"" + q.title() + "\" (from level " + q.level() + ") and the quests after it, to \"" + last.title() + "\"";
    }

    /** The attribute picked: its rank, each thing it does now and with more points, the spend buttons, Auto. */
    static void detail(UiCanvas c, LogbookView.Layout l, LogbookView.Data data, Attribute a, String hover, double time) {
        Progress p = data.progress();
        int[] d = l.detail();
        int top = l.top();
        int w = d[1] - d[0];
        boolean locked = p.locked(a);
        int n = p.points(a);
        int cap = ProgressRules.cap(a);
        DeckUi.badge(c, symbol(a), d[0], top, 24, 2, locked ? 0x5A6370 : a.colour & 0xFFFFFF);
        c.bigText(a.display, d[0] + 30, top + 1, DeckUi.TEXT, false, 1.5F);
        int rank = ProgressRules.rank(a, n);
        String at = locked ? "in chains" : (rank > 0 ? "Rank " + rank + "  \u00b7  " : "") + PieceRules.berries(n) + " of " + PieceRules.berries(cap);
        c.text(c.fit(at, w - 80), d[0] + 30, top + 15, locked ? 0xFFC08C6A : DeckUi.BRASS_LIGHT, false);
        c.wrap(a.blurb, d[0], top + 29, w, DeckUi.DIM, 10, 2);
        if (locked) {
            int y = top + 52;
            int[] box = {d[0], y, d[1], y + (w > 230 ? 54 : 64)};
            DeckUi.well(c, box);
            QuestsView.chained(c, box[0] + 17, box[1] + 17, 11.0F, 10.0F, false);
            c.text("In chains", box[0] + 35, box[1] + 7, DeckUi.RED, false);
            c.wrap("Finish " + opener(a) + " on the Quests page. Until then it takes no points.", box[0] + 35, box[1] + 18, w - 41,
                DeckUi.TEXT, 10, 4);
            return;
        }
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
        if (a == Attribute.FRUIT) {
            ladder(c, l, data, n, y + 2);
        } else if (y + 9 <= l.bottom()) {
            c.wrap(auto ? "Every new point comes here on its own." : note(a), d[0], y, w, DeckUi.DIM, 10, Math.max(1, (l.bottom() - y) / 10));
        }
    }

    /** The fruit's keys in two columns: each with the points it needs, or open. */
    static void ladder(UiCanvas c, LogbookView.Layout l, LogbookView.Data data, int points, int y) {
        int[] d = l.detail();
        if (y + 12 + 13 > l.bottom()) {
            return;
        }
        if (y + 13 + 4 * 13 <= l.bottom()) {
            DeckUi.label(c, "The fruit's keys", d[0], y, d[1]);
            y += 13;
        }
        List<Rung> rungs = ladder(data);
        int rows = Math.max(1, Math.min((rungs.size() + 1) / 2, (l.bottom() - y) / 13));
        int cw = (d[1] - d[0] - 8) / 2;
        for (int i = 0; i < rungs.size() && i < rows * 2; i++) {
            Rung r = rungs.get(i);
            int x = d[0] + i / rows * (cw + 8);
            int ry = y + i % rows * 13;
            boolean open = points >= r.needs();
            DeckUi.round(c, x, ry, x + 12, ry + 11, 1, open ? 0xFF2E5A3A : 0xFF1A222D);
            c.centered(r.key(), x + 6, ry + 2, open ? DeckUi.GREEN : DeckUi.FAINT, false);
            String needs = open ? Glyph.CHECK.toString() : Glyph.LOCK + String.valueOf(r.needs());
            c.text(needs, x + cw - c.width(needs), ry + 2, DeckUi.FAINT, false);
            c.text(c.fit(r.move().isEmpty() ? "-" : r.move(), cw - 18 - c.width(needs)), x + 16, ry + 2, open ? DeckUi.TEXT : DeckUi.DIM, false);
        }
    }

    /** Where each attribute's points tell (the page's last lines). */
    static String note(Attribute a) {
        return switch (a) {
            case VITALITY -> "One bar by the hotbar holds it all, the level beside it.";
            case ENDURANCE -> "Every blow, shot and fall is softened, and shoves lose their push.";
            case COMBAT -> "Every blow that is not the fruit's: fists, kicks and blades.";
            case ARMAMENT -> "Tells while the coat is on, Ryou with it.";
            case VISUAL -> "Tells while Observation is up.";
            case CONQUEROR -> "The release and the gust. They fell and push, and never hurt.";
            case FRUIT -> "";
            case EXPERTISE -> "Pots, planks and fishing lines all go better.";
        };
    }

    /** The fruit's keys, Z to M: the points each needs and the move on it (the log's Devil Fruit page's moves, by their key). */
    static List<Rung> ladder(LogbookView.Data data) {
        ProgressConfig cfg = ProgressConfig.get();
        List<Rung> out = new ArrayList<>();
        for (String key : cfg.keyOrder()) {
            String move = "";
            int needs = cfg.keys.getOrDefault(key, 0);
            for (LogbookView.Section section : data.fruitPage()) {
                for (LogbookView.Entry e : section.entries()) {
                    if (key.equals(ProgressConfig.key(e.key())) && move.isEmpty()) {
                        move = e.name();
                    }
                }
            }
            out.add(new Rung(key, needs, move));
        }
        return out;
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

    /** A sample: level 23, part way to 24, 4 points free, the rest spent; Visual and Conqueror still in chains; Auto on Vitality. */
    public static Progress sample() {
        int[] spent = {6, 2, 4, 1, 0, 0, 5, 0};
        boolean[] locked = new boolean[Attribute.values().length];
        locked[Attribute.VISUAL.ordinal()] = true; // the Observation and Conqueror's quests not done yet
        locked[Attribute.CONQUEROR.ordinal()] = true;
        return new Progress(23, 312, ProgressRules.toNext(23), spent, ProgressRules.points(23) - 18, locked, Attribute.VITALITY.ordinal());
    }
}
