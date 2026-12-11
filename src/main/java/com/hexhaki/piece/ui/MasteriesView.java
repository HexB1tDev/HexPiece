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
 * The owner's Progression list, phase 1 (the owner: "Completely overhaul the existing P menu ... Masteries ... Every level rewards +1
 * Skill Point, which can be invested into eight attributes"): the log's first page (pure, drawn inside {@link LogbookView}, previewed
 * by tools/preview/UiPreview). On the left the player's level, their XP to the next and the points still to spend, then the eight
 * attributes; on the right the attribute picked, or the player at a glance.
 * <p>5.7.0 (the owner: "ONE power system ... you cannot level up a Haki until it's unlocked ... chains around the ones that are locked",
 * "these level requirements ... are ridiculous ... It has to be redone", "a more interactive menu with better lettering"): every row
 * its points out of its own cap and a bar filling to it; a Haki whose quests are not done yet (ProgressRules.lock) in chains, a padlock
 * where its points would be, no seal to press; picked, the quest that opens it. Points go in by +1, +10, +100, +1000 or all that fit
 * ("Max"); on a row's seal Shift puts in ten, Ctrl a hundred, both a thousand. The glance no longer shows the old masteries (style, Haki ranks): the three Haki, open or in chains.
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

        /** 5.7.0: {@code a}'s points still shut (a Haki before its quests: ProgressRules.lock). */
        public boolean locked(Attribute a) {
            return a.ordinal() < this.locked.length && this.locked[a.ordinal()];
        }

        /** 5.7.0: points {@code a} can still take now: none while locked, else what is free up to its cap. */
        public int room(Attribute a) {
            return this.locked(a) ? 0 : Math.max(0, Math.min(this.free, ProgressRules.cap(a) - this.points(a)));
        }
    }

    /** One key of the fruit's ladder: the key, the points it needs, the move on it ("" none). */
    public record Rung(String key, int needs, String move) {
    }

    static final int ROW_H = 17;
    static final int HEAD_H = 40;
    /**
     * 5.7.0: the spend buttons, in order ({@code spend:N}; "Max" spends all that fit: {@link #MAX}); the owner: "more point times
     * multipliers not just 10, add 100 and 1000".
     */
    static final int[] STEPS = {1, 10, 100, 1000};
    public static final int MAX = 5000;
    static final int CHAIN = 0xFF6E6A66;
    static final int CHAIN_DARK = 0xFF3C3936;

    private MasteriesView() {
    }

    // ---------------------------------------------------------------------------------------------------------------- boxes

    /** A row's height: {@link #ROW_H}, less on a short screen so all eight fit above the bottom (never under 12). */
    static int rowH(LogbookView.Layout l) {
        return Math.max(12, Math.min(ROW_H, (l.bottom() - l.top() - HEAD_H) / Attribute.values().length));
    }

    static int[] row(LogbookView.Layout l, int i) {
        int[] r = l.list();
        int h = rowH(l);
        int y = l.top() + HEAD_H + i * h;
        return new int[] {r[0], y, r[1] - 4, y + h - 2};
    }

    static int[] plus(LogbookView.Layout l, int i) {
        int[] b = row(l, i);
        return new int[] {b[2] - 15, b[1] + 1, b[2] - 1, b[3] - 1};
    }

    /** 5.7.0: the {@code k}th spend button (0 to 4: +1, +10, +100, +1000, Max). */
    static int[] spendButton(LogbookView.Layout l, int k) {
        int[] d = l.detail();
        int y = l.top() + 88;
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

    /** Phase 5: the glance's "Change" button for the title worn (when any is earned). */
    static int[] titleButton(LogbookView.Layout l) {
        int[] d = l.detail();
        int y = l.top() + 33;
        return new int[] {d[1] - 44, y - 2, d[1], y + 9};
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
        // the level, its XP, the points free
        c.bigText("Level " + p.level(), list[0], top, PirateUi.LOG_INK, false, 1.5F);
        String xp = p.toNext() <= 0 ? "the highest level" : PieceRules.berries(p.xp()) + " / " + PieceRules.berries(p.toNext()) + " XP";
        c.text(c.fit(xp, list[1] - list[0] - 4), list[1] - 4 - c.width(c.fit(xp, list[1] - list[0] - 4)), top + 3, 0xFF7A5A44, false);
        float share = p.toNext() <= 0 ? 1.0F : Math.min(1.0F, p.xp() / (float) p.toNext());
        PirateUi.bar(c, list[0], top + 15, list[1] - 4, top + 20, share, 0xFFE3B341, 0xFFEBD9B8);
        String free = p.free() == 0 ? "No skill points to spend" : PieceRules.berries(p.free()) + (p.free() == 1 ? " skill point" : " skill points")
            + " to spend";
        if (p.free() > 0) {
            // 5.7.0: the points to spend glint (a slow pulse), so they are seen
            float pulse = (float) (0.5 + 0.5 * Math.sin(time * 3.0));
            c.fill(list[0] - 2, top + 23, list[0] + c.width(free) + 2, top + 34, ((int) (0x30 + 0x30 * pulse) << 24) | 0xE3B341);
        }
        c.text(free, list[0], top + 25, p.free() > 0 ? 0xFF8A5A08 : 0xFF7A5A44, false);
        // the eight attributes
        Attribute[] all = Attribute.values();
        for (int i = 0; i < all.length; i++) {
            Attribute a = all[i];
            int[] b = row(l, i);
            boolean picked = s.picked == i;
            boolean over = ("attr:" + i).equals(hover) || ("plus:" + i).equals(hover);
            boolean locked = p.locked(a);
            if (picked || over) {
                c.fill(b[0], b[1], b[2], b[3], picked ? PirateUi.LOG_RED_LIGHT : 0xFFEADBBB);
            }
            c.fill(b[0] + 1, b[1] + 2, b[0] + 5, b[3] - 2, locked ? 0xFF9A8E80 : a.colour);
            int h = b[3] - b[1];
            int ty = b[1] + Math.max(0, (h - 11) / 2);
            if (locked) {
                // the chains under a small plate with its name on it: in chains, still read
                chains(c, b[0] + 6, b[1] + 1, b[2] - 14, b[3] - 1);
                c.fill(b[0] + 7, ty - 1, b[0] + 11 + c.width(a.display), ty + 9, 0xF0EADBBB);
                PirateUi.border(c, b[0] + 7, ty - 1, b[0] + 11 + c.width(a.display), ty + 9, 0x709A8E80);
            }
            c.text(a.display, b[0] + 9, ty, locked ? 0xFF6A5A4A : PirateUi.LOG_INK, false);
            // its points out of its cap, and a thin bar filling to it under the name
            int room = p.room(a);
            int right = room > 0 ? plus(l, i)[0] - 4 : b[2] - 3;
            int cap = ProgressRules.cap(a);
            int n = p.points(a);
            if (!locked) {
                String pts = n + "/" + cap;
                c.text(pts, right - c.width(pts), ty, n > 0 ? PirateUi.LOG_RED : 0xFFB09A80, false);
                int barY = Math.min(b[3] - 2, ty + 10);
                PirateUi.bar(c, b[0] + 9, barY, right, barY + 2, n / (float) cap, a.colour | 0xFF000000, 0xFFE2CFAE);
            }
            if (room > 0) {
                int[] q = plus(l, i);
                boolean hot = ("plus:" + i).equals(hover);
                // 5.6.7: a red wax seal to press, swelling under the pointer
                float r = (q[2] - q[0]) / 2.0F + (hot ? 1.0F : 0.0F);
                PirateUi.seal(c, (q[0] + q[2]) / 2.0F, (q[1] + q[3]) / 2.0F, r, hot, true);
                c.fill(q[0] + 3, (q[1] + q[3]) / 2, q[2] - 3, (q[1] + q[3]) / 2 + 1, 0xFFFFF3DC);
                c.fill((q[0] + q[2]) / 2, q[1] + 3, (q[0] + q[2]) / 2 + 1, q[3] - 3, 0xFFFFF3DC);
            }
            if (locked) {
                padlock(c, b[2] - 8, (b[1] + b[3]) / 2.0F, over);
            }
        }
        // the right: the attribute picked, or the player at a glance
        if (s.picked >= 0 && s.picked < all.length) {
            detail(c, l, data, all[s.picked], s, hover);
        } else {
            glance(c, l, data, hover);
        }
    }

    /** 5.7.0: two iron chains crossing a locked row (small links, a dark outline, a grey body, a glint), under its name's plate. */
    static void chains(UiCanvas c, int x0, int y0, int x1, int y1) {
        float h = y1 - y0;
        for (int k = 0; k < 2; k++) {
            float ya = k == 0 ? y0 + h * 0.25F : y1 - h * 0.25F;
            float yb = k == 0 ? y1 - h * 0.25F : y0 + h * 0.25F;
            int links = Math.max(4, (x1 - x0) / 5);
            for (int j = 0; j < links; j++) {
                float t = (j + 0.5F) / links;
                float cx = x0 + (x1 - x0) * t;
                float cy = ya + (yb - ya) * t;
                boolean flat = (j + k) % 2 == 0;
                int rx = flat ? 2 : 1;
                int ry = 1;
                int x = Math.round(cx);
                int y = Math.round(cy);
                c.fill(x - rx - 1, y - ry - 1, x + rx + 1, y + ry + 1, 0xB03C3936);
                c.fill(x - rx, y - ry, x + rx, y + ry, flat ? 0xD08E8A84 : 0xD06E6A66);
                c.fill(x - rx, y - ry, x + rx, y - ry + 1, 0xC0C8C2BA);
            }
        }
    }

    /** 5.7.0: a padlock (its shackle, its brass body, its keyhole), at ({@code cx}, {@code cy}); brighter under the pointer. */
    static void padlock(UiCanvas c, float cx, float cy, boolean hover) {
        int x = Math.round(cx);
        int y = Math.round(cy);
        int body = hover ? 0xFFE8B84A : 0xFFC9962E;
        c.fill(x - 3, y - 6, x + 3, y - 5, CHAIN_DARK);
        c.fill(x - 3, y - 6, x - 2, y - 1, CHAIN_DARK);
        c.fill(x + 2, y - 6, x + 3, y - 1, CHAIN_DARK);
        c.fill(x - 5, y - 2, x + 5, y + 6, 0xFF5A3A10);
        c.fill(x - 4, y - 1, x + 4, y + 5, body);
        c.fill(x - 4, y - 1, x + 4, y, 0xFFF4DC8A);
        c.fill(x - 1, y + 1, x + 1, y + 4, 0xFF3A2208);
    }

    /** 5.7.0: the quest that opens {@code a} ("" none), as QuestBook names it. */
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
        c.fill(d[0], top + 2, d[0] + 4, top + 14, locked ? 0xFF9A8E80 : a.colour);
        c.bigText(a.display, d[0] + 8, top, PirateUi.LOG_INK, false, 1.5F);
        int n = p.points(a);
        int cap = ProgressRules.cap(a);
        String of = n + " / " + cap;
        c.text(of, d[1] - c.width(of), top + 3, locked ? 0xFF8A7A6A : PirateUi.LOG_RED, false);
        PirateUi.bar(c, d[0], top + 14, d[1], top + 17, n / (float) cap, a.colour | 0xFF000000, 0xFFE2CFAE);
        c.wrap(a.blurb, d[0], top + 21, w, 0xFF5A3A28, 10, 2);
        if (locked) {
            int y = top + 44;
            c.fill(d[0], y - 2, d[1], y + 62, 0xFFE4D6BC);
            chains(c, d[0] + 2, y - 3, d[1] - 2, y + 5);
            padlock(c, d[0] + 8, y + 16, false);
            c.text("Locked", d[0] + 18, y + 10, PirateUi.LOG_RED, false);
            c.wrap("Finish " + opener(a) + " (the Quests page). Until then it takes no points.", d[0] + 18, y + 21, w - 20,
                0xFF5A3A28, 10, 4);
            return;
        }
        c.wrap("Now: " + ProgressRules.effect(a, n), d[0], top + 44, w, PirateUi.LOG_RED, 10, 2);
        if (n < cap) {
            int next = Math.min(cap, n + Math.max(1, Math.min(p.free(), 10)));
            c.wrap("At " + next + ": " + ProgressRules.effect(a, next), d[0], top + 66, w, 0xFF7A5A44, 10, 2);
        } else {
            c.text("At its cap.", d[0], top + 66, 0xFF3FA34D, false);
        }
        int room = p.room(a);
        for (int k = 0; k <= STEPS.length && room > 0; k++) {
            int step = k < STEPS.length ? STEPS[k] : MAX;
            int[] b = spendButton(l, k);
            boolean on = k == STEPS.length || step <= room;
            boolean over = on && ("spend:" + step).equals(hover);
            c.fill(b[0] + 1, b[1] + 1, b[2] + 1, b[3] + 1, 0x50000000);
            c.fill(b[0], b[1], b[2], b[3], !on ? 0xFFB9A48A : over ? 0xFFB02A22 : PirateUi.LOG_RED);
            c.fill(b[0], b[1], b[2], b[1] + 1, 0x60FFFFFF);
            PirateUi.border(c, b[0], b[1], b[2], b[3], over ? 0xFFE3B341 : !on ? 0xFF8A7A6A : PirateUi.LOG_RED_DARK);
            String label = k < STEPS.length ? "+" + step : "Max";
            c.centered(label, (b[0] + b[2]) / 2, b[1] + 4, on ? 0xFFFFF3DC : 0xFFE8DCC8, false);
        }
        int y = top + 108;
        if (a == Attribute.FRUIT) {
            c.text("THE FRUIT'S KEYS", d[0], y, PirateUi.LOG_RED, false);
            c.fill(d[0], y + 10, d[1], y + 11, PirateUi.LOG_RED_LIGHT);
            y += 14;
            for (Rung r : ladder(data)) {
                if (y + 10 > l.bottom()) {
                    break;
                }
                boolean open = n >= r.needs();
                c.fill(d[0], y, d[0] + 12, y + 10, open ? 0xFF3FA34D : 0xFFC9B49A);
                c.centered(r.key(), d[0] + 6, y + 1, 0xFFFFFFFF, false);
                String needs = r.needs() == 0 ? "open" : r.needs() + " points";
                c.text(needs, d[1] - c.width(needs), y + 1, open ? 0xFF3FA34D : 0xFF7A5A44, false);
                c.text(c.fit(r.move().isEmpty() ? "-" : r.move(), d[1] - d[0] - 22 - c.width(needs)), d[0] + 16, y + 1,
                    open ? PirateUi.LOG_INK : 0xFF8A7460, false);
                y += 12;
            }
        } else {
            c.wrap(note(a), d[0], y, w, 0xFF7A5A44, 10, Math.max(1, (l.bottom() - y) / 10));
        }
    }

    /** Where each attribute's points tell (the page's last lines). */
    static String note(Attribute a) {
        return switch (a) {
            case VITALITY -> "Your health is one bar now, by your hotbar, with your level on it.";
            case ENDURANCE -> "Every blow, shot and fall softened; harder to knock back.";
            case COMBAT -> "Your style's moves, your punches and kicks and your blades.";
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

    /** Nothing picked: the player at a glance (their flag, title, fruit, style, Haki and alignment). */
    static void glance(UiCanvas c, LogbookView.Layout l, LogbookView.Data data, String hover) {
        PieceProfile p = data.profile();
        int[] d = l.detail();
        int left = d[0];
        int right = d[1];
        int y = l.top();
        String worn = QuestsView.title;
        String earned = QuestsView.titles.isEmpty() ? "None earned yet" : worn.isEmpty() ? "None worn (" + QuestsView.titles.size() + " earned)" : worn;
        String[][] facts = {{"Flag", p.faction().choice() ? p.faction().display() : "None yet"}, {"Title", p.title()},
            {"Fruit", data.fruit() == null || data.fruit().isEmpty() ? "None" : data.fruit()}, {"Known as", earned}};
        for (int i = 0; i < facts.length; i++) {
            String[] fact = facts[i];
            LogbookView.label(c, fact[0], left, y);
            int room = right - left - 52 - (i == 3 && !QuestsView.titles.isEmpty() ? 48 : 0);
            c.text(c.fit(fact[1], room), left + 52, y, i == 3 && !worn.isEmpty() ? 0xFF8A6410 : PirateUi.LOG_INK, false);
            y += 11;
        }
        if (!QuestsView.titles.isEmpty()) {
            int[] b = titleButton(l);
            c.fill(b[0], b[1], b[2], b[3], "title".equals(hover) ? 0xFFB02A22 : PirateUi.LOG_RED);
            c.fill(b[0], b[1], b[2], b[1] + 1, 0x60FFFFFF);
            PirateUi.border(c, b[0], b[1], b[2], b[3], "title".equals(hover) ? 0xFFE3B341 : PirateUi.LOG_RED_DARK);
            c.centered("Change", (b[0] + b[2]) / 2, b[1] + 2, 0xFFFFF3DC, false);
        }
        y += 6;
        // 5.7.0: the three Haki, open (their points) or in chains (the old masteries and their ranks are gone: one power system)
        Progress prog = data.progress();
        Attribute[] hakis = {Attribute.ARMAMENT, Attribute.VISUAL, Attribute.CONQUEROR};
        String[] names = {"Armament Haki", "Observation Haki", "Conqueror's Haki"};
        for (int i = 0; i < hakis.length; i++) {
            Attribute a = hakis[i];
            boolean locked = prog.locked(a);
            LogbookView.label(c, names[i], left, y);
            String state = locked ? "Locked" : prog.points(a) + " / " + ProgressRules.cap(a);
            c.text(state, right - c.width(state) - (locked ? 12 : 0), y, locked ? 0xFF8A7A6A : PirateUi.LOG_INK, false);
            if (locked) {
                padlock(c, right - 5, y + 3, false);
                chains(c, left, y + 9, right, y + 15);
            } else {
                PirateUi.bar(c, left, y + 10, right, y + 14, prog.points(a) / (float) ProgressRules.cap(a), a.colour | 0xFF000000, 0xFFEBD9B8);
            }
            y += 18;
        }
        if (y + 14 <= l.bottom()) {
            int a = p.alignment();
            LogbookView.label(c, "Alignment", left, y);
            String said = Alignment.label(a) + " " + (a > 0 ? "+" + a : String.valueOf(a));
            c.text(said, right - c.width(said), y, Alignment.evil(a) ? PirateUi.EVIL : Alignment.good(a) ? 0xFF8A6410 : PirateUi.LOG_INK, false);
            PirateUi.alignment(c, left, y + 10, right, y + 14, a);
            y += 18;
        }
        long next = PieceRules.nextTitle(p.faction(), p.renown());
        if (p.faction().choice() && next > 0 && y + 10 <= l.bottom()) {
            String goal = p.faction() == Faction.PIRATE ? "Next title at " + PieceRules.berries(next) + " berries"
                : "Next rank at " + PieceRules.berries(next) + " honor";
            c.text(c.fit(goal, right - left), left, y + 2, PirateUi.LOG_RED, false);
        }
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
