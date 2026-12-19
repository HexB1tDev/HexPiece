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
import com.hexhaki.piece.progress.Attribute;
import com.hexhaki.piece.progress.ProgressConfig;
import com.hexhaki.piece.progress.ProgressRules;
import java.util.ArrayList;
import java.util.List;

/**
 * The log's first page, the Masteries (pure, drawn inside {@link LogbookView}, previewed by tools/preview/UiPreview). Every level gives a
 * skill point to put into one of eight attributes. On the left the player's level, their XP to the next and the points still to spend,
 * then the eight attributes as cards, each its points out of its own cap and a bar filling to it, a + to spend on it. A Haki whose quests
 * are not done yet (ProgressRules.lock) is bound in chains with a padlock and takes no points; picked, it names the quest that opens it.
 * On the right the attribute picked (what it does now and at the next points, the spend buttons +1, +10, +100, +1000 and Max), or with
 * none picked the player at a glance. On a card's + Shift puts in ten, Ctrl a hundred, both a thousand.
 */
public final class MasteriesView {
    /** The player's progress as the page shows it: level, XP into it and to the next, each attribute's points, the points free, locks. */
    public record Progress(int level, long xp, long toNext, int[] spent, int free, boolean[] locked) {
        public Progress(int level, long xp, long toNext, int[] spent, int free) {
            this(level, xp, toNext, spent, free, new boolean[Attribute.values().length]);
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

    static final int ROW_H = 24;
    static final int HEAD_H = 42;
    /** The spend buttons, in order ({@code spend:N}; "Max" spends all that fit: {@link #MAX}). */
    static final int[] STEPS = {1, 10, 100, 1000};
    public static final int MAX = 5000;
    /** The padlock's shackle. */
    static final int CHAIN = 0xFF9A958D;

    private MasteriesView() {
    }

    // ---------------------------------------------------------------------------------------------------------------- boxes

    /** A row's height: {@link #ROW_H}, less on a short screen so all eight fit above the bottom (never under 12). */
    static int rowH(LogbookView.Layout l) {
        return Math.max(12, Math.min(ROW_H, (l.bottom() - l.top() - HEAD_H) / Attribute.values().length));
    }

    public static int[] row(LogbookView.Layout l, int i) {
        int[] r = l.list();
        int h = rowH(l);
        int y = l.top() + HEAD_H + i * h;
        return new int[] {r[0], y, r[1] - 4, y + h - 2};
    }

    /** A card's + (spend a point), at its right end, square. */
    static int[] plus(LogbookView.Layout l, int i) {
        int[] b = row(l, i);
        int size = Math.min(14, b[3] - b[1] - 4);
        int y = (b[1] + b[3] - size) / 2;
        return new int[] {b[2] - 3 - size, y, b[2] - 3, y + size};
    }

    /** The {@code k}th spend button (0 to 4: +1, +10, +100, +1000, Max). */
    static int[] spendButton(LogbookView.Layout l, int k) {
        int[] d = l.detail();
        int y = l.top() + 92;
        int n = STEPS.length + 1;
        int w = Math.min(44, (d[1] - d[0] - 3 * (n - 1)) / n);
        int x = d[0] + k * (w + 3);
        return new int[] {x, y, x + w, y + 15};
    }

    /** The button that spends {@code n} (1, 10, 100 or {@link #MAX}), or null. */
    static int[] spend(LogbookView.Layout l, int n) {
        for (int k = 0; k < STEPS.length; k++) {
            if (STEPS[k] == n) {
                return spendButton(l, k);
            }
        }
        return n == MAX ? spendButton(l, STEPS.length) : null;
    }

    /** The glance's "Change" button for the title worn (when any is earned). */
    static int[] titleButton(LogbookView.Layout l) {
        int[] d = l.detail();
        int y = l.top() + 36;
        return new int[] {d[1] - 46, y - 3, d[1], y + 10};
    }

    /** "attr:N" (an attribute's row), "plus:N" (its seal), "spend:1/10/100/5000", "title" (the next title worn), or null. */
    public static String at(LogbookView.Layout l, Progress p, LogbookView.State s, double x, double y) {
        if ((s.picked < 0 || s.picked >= Attribute.values().length) && !QuestsView.titles.isEmpty()
            && LogbookView.inside(titleButton(l), x, y)) {
            return "title";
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
        if (s.picked >= 0 && s.picked < all.length && p.room(all[s.picked]) > 0) {
            for (int k = 0; k <= STEPS.length; k++) {
                if (LogbookView.inside(spendButton(l, k), x, y)) {
                    return "spend:" + (k < STEPS.length ? STEPS[k] : MAX);
                }
            }
        }
        return null;
    }

    // ---------------------------------------------------------------------------------------------------------------- drawing

    public static void draw(UiCanvas c, LogbookView.Layout l, LogbookView.Data data, LogbookView.State s, String hover, double time) {
        Progress p = data.progress();
        int[] list = l.list();
        int top = l.top();
        int x1 = list[1] - 4;
        // the level, its XP, the points free
        c.bigText("Level " + p.level(), list[0], top, DeckUi.TEXT, false, 1.5F);
        String xp = p.toNext() <= 0 ? "the highest level" : PieceRules.berries(p.xp()) + " / " + PieceRules.berries(p.toNext()) + " XP";
        xp = c.fit(xp, x1 - list[0] - 70);
        c.text(xp, x1 - c.width(xp), top + 3, DeckUi.DIM, false);
        double share = p.toNext() <= 0 ? 1.0 : Math.min(1.0, p.xp() / (double) p.toNext());
        DeckUi.brassBar(c, list[0], top + 15, x1, top + 20, share);
        if (p.free() > 0) {
            // the points to spend glow (a slow pulse), so they are seen
            String free = PieceRules.berries(p.free()) + (p.free() == 1 ? " skill point" : " skill points") + " to spend";
            float pulse = (float) (0.5 + 0.5 * Math.sin(time * 3.0));
            int w = c.width(free) + 8;
            c.fill(list[0], top + 24, list[0] + w, top + 36, DeckUi.BRASS_DARK);
            c.fill(list[0], top + 24, list[0] + w, top + 36, ((int) (0x60 + 0x9F * pulse) << 24) | (DeckUi.BRASS & 0xFFFFFF));
            c.text(free, list[0] + 4, top + 26, DeckUi.BRASS_INK, false);
        } else {
            c.text("No skill points to spend", list[0], top + 26, DeckUi.FAINT, false);
        }
        // the eight attributes
        Attribute[] all = Attribute.values();
        for (int i = 0; i < all.length; i++) {
            Attribute a = all[i];
            int[] b = row(l, i);
            boolean picked = s.picked == i;
            boolean over = ("attr:" + i).equals(hover) || ("plus:" + i).equals(hover);
            boolean locked = p.locked(a);
            DeckUi.card(c, b, picked, over);
            c.fill(b[0] + 1, b[1] + 1, b[0] + 3, b[3] - 1, locked ? 0xFF4A4F57 : a.colour);
            int h = b[3] - b[1];
            boolean tall = h >= 18;
            int ty = tall ? b[1] + 4 : b[1] + Math.max(1, (h - 8) / 2);
            c.text(a.display, b[0] + 8, ty, locked ? DeckUi.DIM : DeckUi.TEXT, false);
            if (locked) {
                String quest = "needs its quest";
                c.text(quest, b[0] + 14 + c.width(a.display), ty, 0xFFC08C6A, false);
                QuestsView.chained(c, b[2] - 22, (b[1] + b[3]) / 2.0F, 18.0F, Math.max(3.0F, h / 2.0F - 3.0F), over);
                continue;
            }
            // its points out of its cap, a thin bar filling to it under the name, and its +
            int room = p.room(a);
            int right = room > 0 ? plus(l, i)[0] - 5 : b[2] - 5;
            int cap = ProgressRules.cap(a);
            int n = p.points(a);
            String pts = n + " / " + cap;
            c.text(pts, right - c.width(pts), ty, n > 0 ? DeckUi.BRASS_LIGHT : DeckUi.FAINT, false);
            if (tall) {
                DeckUi.bar(c, b[0] + 8, b[3] - 6, right, b[3] - 3, n / (double) cap, a.colour | 0xFF000000, LogbookView.darker(a.colour));
            }
            if (room > 0) {
                plusButton(c, plus(l, i), ("plus:" + i).equals(hover));
            }
        }
        // the right: the attribute picked, or the player at a glance
        if (s.picked >= 0 && s.picked < all.length) {
            detail(c, l, data, all[s.picked], s, hover);
        } else {
            glance(c, l, data, hover);
        }
    }

    /** A brass + to press, lit under the pointer. */
    static void plusButton(UiCanvas c, int[] q, boolean hot) {
        c.gradient(q[0], q[1], q[2], q[3], hot ? 0xFFF5D687 : DeckUi.BRASS_LIGHT, hot ? 0xFFD3A447 : 0xFFC29438);
        DeckUi.border(c, q[0], q[1], q[2], q[3], hot ? 0xFFFFE7A8 : 0xFF7E5E24);
        int cx = (q[0] + q[2]) / 2;
        int cy = (q[1] + q[3]) / 2;
        int arm = Math.max(2, (q[2] - q[0]) / 2 - 3);
        c.fill(cx - arm, cy - 1, cx + arm, cy + 1, DeckUi.BRASS_INK);
        c.fill(cx - 1, cy - arm, cx + 1, cy + arm, DeckUi.BRASS_INK);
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

    static void detail(UiCanvas c, LogbookView.Layout l, LogbookView.Data data, Attribute a, LogbookView.State s, String hover) {
        Progress p = data.progress();
        int[] d = l.detail();
        int top = l.top();
        int w = d[1] - d[0];
        boolean locked = p.locked(a);
        c.fill(d[0], top + 1, d[0] + 3, top + 13, locked ? 0xFF4A4F57 : a.colour);
        c.bigText(a.display, d[0] + 7, top, DeckUi.TEXT, false, 1.5F);
        int n = p.points(a);
        int cap = ProgressRules.cap(a);
        String of = n + " / " + cap;
        c.text(of, d[1] - c.width(of), top + 3, locked ? DeckUi.FAINT : DeckUi.BRASS_LIGHT, false);
        DeckUi.bar(c, d[0], top + 15, d[1], top + 20, n / (double) cap, a.colour | 0xFF000000, LogbookView.darker(a.colour));
        c.wrap(a.blurb, d[0], top + 25, w, DeckUi.DIM, 10, 2);
        if (locked) {
            int y = top + 48;
            int[] box = {d[0], y, d[1], y + 52};
            DeckUi.well(c, box);
            QuestsView.chained(c, box[0] + 16, box[1] + 15, 11.0F, 10.0F, false);
            c.text("In chains", box[0] + 34, box[1] + 6, DeckUi.RED, false);
            c.wrap("Finish " + opener(a) + " on the Quests page. Until then it takes no points.", box[0] + 34, box[1] + 17, w - 40,
                DeckUi.TEXT, 10, 3);
            return;
        }
        DeckUi.label(c, "Now", d[0], top + 48, d[1]);
        c.wrap(ProgressRules.effect(a, n), d[0], top + 60, w, DeckUi.TEXT, 10, 1);
        if (n < cap) {
            int next = Math.min(cap, n + Math.max(1, Math.min(p.free(), 10)));
            c.wrap("At " + next + ": " + ProgressRules.effect(a, next), d[0], top + 72, w, DeckUi.DIM, 10, 1);
        } else {
            c.text("At its cap.", d[0], top + 72, DeckUi.GREEN, false);
        }
        int room = p.room(a);
        for (int k = 0; k <= STEPS.length && room > 0; k++) {
            int step = k < STEPS.length ? STEPS[k] : MAX;
            int[] b = spendButton(l, k);
            boolean on = k == STEPS.length || step <= room;
            DeckUi.button(c, b, k < STEPS.length ? "+" + step : "Max", k == STEPS.length, on, on && ("spend:" + step).equals(hover));
        }
        int y = top + 114;
        if (a == Attribute.FRUIT) {
            DeckUi.label(c, "The fruit's keys", d[0], y, d[1]);
            y += 13;
            for (Rung r : ladder(data)) {
                if (y + 11 > l.bottom()) {
                    break;
                }
                boolean open = n >= r.needs();
                c.fill(d[0], y, d[0] + 12, y + 11, open ? 0xFF2E5A3A : 0xFF1A222D);
                c.centered(r.key(), d[0] + 6, y + 2, open ? DeckUi.GREEN : DeckUi.FAINT, false);
                String needs = r.needs() == 0 ? "open" : r.needs() + " points";
                c.text(needs, d[1] - c.width(needs), y + 2, open ? DeckUi.GREEN : DeckUi.FAINT, false);
                c.text(c.fit(r.move().isEmpty() ? "-" : r.move(), d[1] - d[0] - 22 - c.width(needs)), d[0] + 16, y + 2,
                    open ? DeckUi.TEXT : DeckUi.DIM, false);
                y += 13;
            }
        } else {
            c.wrap(note(a), d[0], y, w, DeckUi.DIM, 10, Math.max(1, (l.bottom() - y) / 10));
        }
    }

    /** Where each attribute's points tell (the page's last lines). */
    static String note(Attribute a) {
        return switch (a) {
            case VITALITY -> "Your health is one bar now, by your hotbar, with your level on it.";
            case ENDURANCE -> "Every blow, shot and fall softened; harder to knock back.";
            case COMBAT -> "Your fists and your blades: every blow that is not the fruit's.";
            case ARMAMENT -> "Coated hits and a coated body, and the coat drains slower. Ryou too.";
            case VISUAL -> "Observation dodges and catches more, and senses further.";
            case CONQUEROR -> "The release and the gust reach further, fell longer and push harder. They never hurt.";
            case FRUIT -> "";
            case EXPERTISE -> "A plank laid in a hull goes further and faster; luck on the line.";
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

    /** Nothing picked: the player at a glance (their flag, title, fruit, the title worn, the three Haki, their alignment). */
    static void glance(UiCanvas c, LogbookView.Layout l, LogbookView.Data data, String hover) {
        PieceProfile p = data.profile();
        int[] d = l.detail();
        int left = d[0];
        int right = d[1];
        int y = l.top();
        DeckUi.label(c, "At a glance", left, y + 2, right);
        y += 15;
        String worn = QuestsView.title;
        String earned = QuestsView.titles.isEmpty() ? "None earned yet" : worn.isEmpty() ? "None worn (" + QuestsView.titles.size() + " earned)" : worn;
        String[][] facts = {{"Flag", p.faction().choice() ? p.faction().display() : "None yet"}, {"Title", p.title()},
            {"Fruit", data.fruit() == null || data.fruit().isEmpty() ? "None" : data.fruit()}, {"Known as", earned}};
        for (int i = 0; i < facts.length; i++) {
            String[] fact = facts[i];
            LogbookView.label(c, fact[0], left, y);
            int room = right - left - 56 - (i == 3 && !QuestsView.titles.isEmpty() ? 50 : 0);
            c.text(c.fit(fact[1], room), left + 56, y, i == 3 && !worn.isEmpty() ? DeckUi.BRASS_LIGHT : DeckUi.TEXT, false);
            y += 12;
        }
        if (!QuestsView.titles.isEmpty()) {
            DeckUi.button(c, titleButton(l), "Change", false, true, "title".equals(hover));
        }
        y += 6;
        // the three Haki, open (their points) or in chains
        Progress prog = data.progress();
        Attribute[] hakis = {Attribute.ARMAMENT, Attribute.VISUAL, Attribute.CONQUEROR};
        String[] names = {"Armament Haki", "Observation Haki", "Conqueror's Haki"};
        DeckUi.label(c, "Haki", left, y, right);
        y += 13;
        for (int i = 0; i < hakis.length; i++) {
            Attribute a = hakis[i];
            boolean locked = prog.locked(a);
            c.text(names[i], left, y, locked ? DeckUi.DIM : DeckUi.TEXT, false);
            if (locked) {
                String state = "needs its quest";
                c.text(state, right - 42 - c.width(state), y, 0xFFC08C6A, false);
                QuestsView.chained(c, right - 18, y + 4, 16.0F, 4.0F, false);
            } else {
                String state = prog.points(a) + " / " + ProgressRules.cap(a);
                c.text(state, right - c.width(state), y, DeckUi.BRASS_LIGHT, false);
                DeckUi.bar(c, left, y + 10, right, y + 14, prog.points(a) / (double) ProgressRules.cap(a), a.colour | 0xFF000000,
                    LogbookView.darker(a.colour));
            }
            y += 18;
        }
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

    /** A sample: level 23, part way to 24, 4 points free, the rest spent; Visual and Conqueror still in chains. */
    public static Progress sample() {
        int[] spent = {6, 2, 4, 1, 0, 0, 5, 0};
        boolean[] locked = new boolean[Attribute.values().length];
        locked[Attribute.VISUAL.ordinal()] = true; // 5.7.0: the Observation and Conqueror's quests not done yet
        locked[Attribute.CONQUEROR.ordinal()] = true;
        return new Progress(23, 312, ProgressRules.toNext(23), spent, ProgressRules.points(23) - 18, locked);
    }
}
