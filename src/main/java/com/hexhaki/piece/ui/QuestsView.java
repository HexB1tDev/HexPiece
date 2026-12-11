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

import com.hexhaki.piece.quest.QuestBook;
import com.hexhaki.piece.quest.QuestDef;
import java.util.ArrayList;
import java.util.List;

/**
 * The owner's Progression list, phase 2 (the owner: "The Quests tab must display: Progression quests. Daily quests and reset countdown.
 * Active timed events. Faction quests. Long-term quests. Completed quests. Objectives, progress, requirements and rewards. Include
 * category filters for Combat, Haki, Naval, Exploration, Professions, Relationships and Family. Allow players to track selected quests
 * directly on their HUD. Locked progression quests should remain visible"): the log's Quests page (pure, drawn inside
 * {@link LogbookView}). Along the top the filters (All and the seven categories); on the left the quests by kind (each kind's own
 * heading, only if it has any in the filter), locked ones greyed with what they need, then the completed; on the right the quest picked:
 * what it says, each objective with its bar, what it needs, what it gives, and Track (at most {@link #TRACKED} on the HUD).
 */
public final class QuestsView {
    /** The most quests tracked on the HUD at once. */
    public static final int TRACKED = 3;

    /** One quest as the player stands in it: its objectives' counts, whether it is done, open (their level and side) and tracked. */
    public record Line(String id, int[] counts, boolean done, boolean open, boolean tracked) {
        public QuestDef quest() {
            return QuestBook.get(this.id);
        }

        /** Its share done, 0 to 1 (each objective's share, averaged). */
        public double share() {
            QuestDef q = this.quest();
            if (q == null || q.objectives().isEmpty()) {
                return 0.0;
            }
            double sum = 0.0;
            for (int k = 0; k < q.objectives().size(); k++) {
                int n = k < this.counts.length ? this.counts[k] : 0;
                sum += Math.min(1.0, n / (double) Math.max(1, q.objectives().get(k).count()));
            }
            return sum / q.objectives().size();
        }
    }

    /** Phase 6: the event's row on the list (its id; its detail drawn from EventInfo.latest). */
    public static final String EVENT = "event";
    static final Line EVENT_LINE = new Line(EVENT, new int[0], false, true, false);

    /** The client's copy, as the server last sent it (network/S2CQuests): the quests, the dailies' ticks left then, when, the level. */
    public static volatile List<Line> latest = List.of();
    public static volatile long dailyLeft;
    public static volatile long weekLeft;
    public static volatile long receivedAt;
    public static volatile int level = 1;

    public static void received(List<Line> lines, long left, long week, int playerLevel, long at) {
        latest = List.copyOf(lines);
        dailyLeft = left;
        weekLeft = week;
        level = playerLevel;
        receivedAt = at;
    }

    /** Phase 5: the titles the player has earned, and the one they wear ("" none), as the server last said. */
    public static volatile List<String> titles = List.of();
    public static volatile String title = "";

    public static void titles(List<String> earned, String worn) {
        titles = List.copyOf(earned);
        title = worn == null ? "" : worn;
    }

    /** The title after {@code worn} among {@code earned} ("" after the last: none worn). */
    public static String nextTitle(List<String> earned, String worn) {
        if (earned.isEmpty()) {
            return "";
        }
        int at = earned.indexOf(worn);
        return at + 1 >= earned.size() ? (at < 0 ? earned.get(0) : "") : earned.get(at + 1);
    }

    /** 5.5.9: whether the quest opening {@code power} (QuestBook's) is done, as the server last said (the client's locks). */
    public static boolean unlocked(String power) {
        for (Line l : latest) {
            QuestDef q = l.quest();
            if (q != null && power.equals(q.unlocks())) {
                return l.done();
            }
        }
        return true; // no word from the server yet: nothing shut on the client
    }

    /** Seconds until the dailies' next rotation, as of {@code now} (ms). */
    public static long secondsLeft(long now) {
        return Math.max(0L, dailyLeft / 20L - Math.max(0L, now - receivedAt) / 1000L);
    }

    /** Phase 5: real seconds until the faction quests' next week. */
    public static long weekSecondsLeft(long now) {
        return Math.max(0L, weekLeft / 20L - Math.max(0L, now - receivedAt) / 1000L);
    }

    /** A long countdown: "2h 14m" over an hour, else the clock. */
    static String longClock(long seconds) {
        return seconds >= 3600 ? seconds / 3600 + "h " + seconds % 3600 / 60 + "m" : clock(seconds);
    }

    static String clock(long seconds) {
        long m = seconds / 60;
        long s = seconds % 60;
        return m + ":" + (s < 10 ? "0" : "") + s;
    }

    static final int FILTER_H = 14;
    static final int HEADING_H = 15;
    static final int ROW_H = 13;

    private QuestsView() {
    }

    /** One row of the left list: a heading ({@code line} null, its words in {@code heading}) or a quest. */
    public record Row(String heading, Line line) {
        int height() {
            return this.line == null ? HEADING_H : ROW_H;
        }
    }

    /** Whether {@code line} passes filter {@code filter} (-1 all, else a Category's ordinal). */
    static boolean passes(Line line, int filter) {
        QuestDef q = line.quest();
        return q != null && (filter < 0 || q.category().ordinal() == filter);
    }

    /** The left list: each kind with quests in the filter (open first, then locked), then the completed. */
    public static List<Row> rows(List<Line> lines, int filter) {
        List<Row> out = new ArrayList<>();
        // phase 6: the timed world event coming or on, first (under All)
        if (filter < 0 && EventInfo.latest.live()) {
            out.add(new Row("EVENTS", null));
            out.add(new Row("", EVENT_LINE));
        }
        for (QuestDef.Kind kind : QuestDef.Kind.values()) {
            List<Line> open = new ArrayList<>();
            List<Line> locked = new ArrayList<>();
            for (Line l : lines) {
                if (!l.done() && passes(l, filter) && l.quest().kind() == kind) {
                    (l.open() ? open : locked).add(l);
                }
            }
            if (open.isEmpty() && locked.isEmpty()) {
                continue;
            }
            out.add(new Row(kind.display.toUpperCase(java.util.Locale.ROOT), null));
            if (kind == QuestDef.Kind.DAILY) {
                out.set(out.size() - 1, new Row("DAILY", null)); // its heading carries the countdown when drawn
            }
            open.forEach(l -> out.add(new Row("", l)));
            locked.forEach(l -> out.add(new Row("", l)));
        }
        List<Line> done = new ArrayList<>();
        for (Line l : lines) {
            if (l.done() && passes(l, filter)) {
                done.add(l);
            }
        }
        if (!done.isEmpty()) {
            out.add(new Row("COMPLETED", null));
            done.forEach(l -> out.add(new Row("", l)));
        }
        return out;
    }

    static int top(LogbookView.Layout l) {
        return l.top() + FILTER_H + 4;
    }

    static int fitting(LogbookView.Layout l, List<Row> rows, int first) {
        int room = l.bottom() - top(l);
        int n = 0;
        for (int i = first; i < rows.size(); i++) {
            room -= rows.get(i).height();
            if (room < 0) {
                break;
            }
            n++;
        }
        return n;
    }

    public static int maxScroll(LogbookView.Layout l, List<Row> rows) {
        int first = rows.size();
        int room = l.bottom() - top(l);
        while (first > 0 && room - rows.get(first - 1).height() >= 0) {
            room -= rows.get(first - 1).height();
            first--;
        }
        return first;
    }

    /** The filters' boxes: All, then the seven categories, across the page's width. */
    static int[] filter(UiCanvas c, LogbookView.Layout l, int i) {
        int x0 = l.x0() + 8;
        int x1 = l.x1() - 8;
        int n = QuestDef.Category.values().length + 1;
        int w = (x1 - x0 - (n - 1) * 2) / n;
        int x = x0 + i * (w + 2);
        return new int[] {x, l.top(), x + w, l.top() + FILTER_H - 2};
    }

    static String filterName(int i) {
        return i == 0 ? "All" : QuestDef.Category.values()[i - 1].display;
    }

    static int[] track(LogbookView.Layout l) {
        int[] d = l.detail();
        return new int[] {d[1] - 74, l.bottom() - 16, d[1], l.bottom()};
    }

    /** Phase 6: the event's row: its pennant, name and countdown. */
    static void eventRow(UiCanvas c, int x0, int x1, int y, EventInfo e, boolean picked, boolean over) {
        if (picked || over) {
            c.fill(x0, y, x1, y + ROW_H, picked ? PirateUi.LOG_RED_LIGHT : 0xFFEADBBB);
        }
        EventHudView.pennant(c, x0 + 2, y + 1);
        String clock = e.countdown(System.currentTimeMillis());
        int cw = c.width(clock);
        c.text(c.fit(e.event().title, x1 - x0 - cw - 16), x0 + 10, y + 2, PirateUi.LOG_INK, false);
        c.text(clock, x1 - 2 - cw, y + 2, e.phase() == EventInfo.COMING ? 0xFF7A5A44 : 0xFFB8322A, false);
    }

    /** Phase 6: the event's detail: what it is, where, its objective, how one helps, one's own points, the top hands, the rewards. */
    static void eventDetail(UiCanvas c, LogbookView.Layout l, int[] d, int ty, EventInfo e) {
        int w = d[1] - d[0];
        com.hexhaki.piece.event.WorldEvent ev = e.event();
        c.fill(d[0], ty + 1, d[0] + 4, ty + 12, EventHudView.RED);
        float big = c.width(ev.title) * 1.5F <= w - 8 ? 1.5F : 1.0F;
        c.bigText(c.fit(ev.title, w - 8), d[0] + 8, ty, PirateUi.LOG_INK, false, big);
        long now = System.currentTimeMillis();
        c.text(c.fit("Event - " + e.countdown(now) + " - " + e.where(EventInfo.hereX, EventInfo.hereZ), w), d[0], ty + 15, 0xFF7A5A44, false);
        int y2 = c.wrap(ev.about, d[0], ty + 27, w, 0xFF5A3A28, 10, 3) + 3;
        if (e.phase() == EventInfo.ON) {
            String fraction = e.done() + " / " + e.target();
            c.text(c.fit(ev.objective(e.target()), w - c.width(fraction) - 6), d[0], y2, PirateUi.LOG_INK, false);
            c.text(fraction, d[1] - c.width(fraction), y2, e.done() >= e.target() ? 0xFF3FA34D : PirateUi.LOG_RED, false);
            PirateUi.bar(c, d[0], y2 + 10, d[1], y2 + 13, (float) Math.min(1.0, e.done() / (double) Math.max(1, e.target())),
                EventHudView.RED, 0xFFEBD9B8);
            y2 += 17;
        }
        if (!e.dishes().isEmpty()) {
            for (int k = 0; k < e.dishes().size(); k++) {
                c.item(e.dishes().get(k), d[0] + k * 18, y2, 16);
            }
            y2 += 19;
        }
        y2 = c.wrap(ev.how(side), d[0], y2, w, 0xFF5A3A28, 10, 2) + 2;
        c.text(c.fit(e.mine(), w), d[0], y2, e.blocked().isEmpty() ? PirateUi.LOG_INK : 0xFFB8322A, false);
        y2 += 12;
        if (!e.top().isEmpty() && y2 + 10 <= l.bottom() - 30) {
            c.text(c.fit("Top: " + String.join(", ", e.top()), w), d[0], y2, 0xFF7A5A44, false);
            y2 += 12;
        }
        if (y2 + 20 <= l.bottom() - 18) {
            c.text("REWARD", d[0], y2 + 2, PirateUi.LOG_RED, false);
            c.wrap("XP and emeralds by your share of the points; more if its objective is met; more with crewmates who take part; "
                + "the top hand's prize too.", d[0], y2 + 12, w, 0xFF8A6410, 10, Math.max(1, (l.bottom() - 18 - y2 - 12) / 10));
        }
    }

    /** The side the player sails under ("PIRATE", "MARINE" or ""), for the events' words (client/LogbookScreen keeps it). */
    public static volatile String side = "";

    static Line picked(List<Line> lines, LogbookView.State s) {
        for (Line l : lines) {
            if (l.id().equals(s.questPick)) {
                return l;
            }
        }
        return null;
    }

    /** "qfilter:N" (-1 All), "quest:ID", "qtrack:ID", "quntrack:ID" or null. */
    public static String at(UiCanvas c, LogbookView.Layout l, List<Line> lines, LogbookView.State s, double x, double y) {
        for (int i = 0; i <= QuestDef.Category.values().length; i++) {
            if (LogbookView.inside(filter(c, l, i), x, y)) {
                return "qfilter:" + (i - 1);
            }
        }
        List<Row> rows = rows(lines, s.questFilter);
        int[] list = l.list();
        int y0 = top(l);
        int first = Math.max(0, Math.min(s.scroll, maxScroll(l, rows)));
        int shown = fitting(l, rows, first);
        for (int i = first; i < first + shown; i++) {
            Row r = rows.get(i);
            if (r.line() != null && x >= list[0] && x < list[1] - 4 && y >= y0 && y < y0 + r.height()) {
                return "quest:" + r.line().id();
            }
            y0 += r.height();
        }
        Line p = picked(lines, s);
        if (p != null && !p.done() && p.open() && LogbookView.inside(track(l), x, y)) {
            return (p.tracked() ? "quntrack:" : "qtrack:") + p.id();
        }
        return null;
    }

    public static void draw(UiCanvas c, LogbookView.Layout l, List<Line> lines, LogbookView.State s, String hover, double time) {
        // the filters
        for (int i = 0; i <= QuestDef.Category.values().length; i++) {
            int[] b = filter(c, l, i);
            boolean on = s.questFilter == i - 1;
            boolean over = ("qfilter:" + (i - 1)).equals(hover);
            int colour = i == 0 ? PirateUi.LOG_RED : QuestDef.Category.values()[i - 1].colour;
            c.fill(b[0], b[1], b[2], b[3], on ? colour : over ? 0xFFE6D3AE : 0xFFF1E5C9);
            c.fill(b[0], b[3] - 1, b[2], b[3], colour);
            String name = filterName(i);
            if (c.width(name) > b[2] - b[0] - 4 && i > 0) {
                name = QuestDef.Category.values()[i - 1].brief; // a narrow filter: its short name
            }
            c.centered(c.fit(name, b[2] - b[0] - 2), (b[0] + b[2]) / 2, b[1] + 3, on ? 0xFFFFFFFF : PirateUi.LOG_INK, false);
        }
        // the list
        List<Row> rows = rows(lines, s.questFilter);
        int[] list = l.list();
        int y = top(l);
        if (rows.isEmpty()) {
            c.wrap("No quests here yet.", list[0], y + 2, list[1] - list[0], 0xFF7A5A44, 10, 2);
        }
        int first = Math.max(0, Math.min(s.scroll, maxScroll(l, rows)));
        int shown = fitting(l, rows, first);
        for (int i = first; i < first + shown; i++) {
            Row r = rows.get(i);
            int x0 = list[0];
            int x1 = list[1] - 4;
            if (r.line() == null) {
                c.text(r.heading(), x0, y + 3, PirateUi.LOG_RED, false);
                if (r.heading().equals("DAILY") || r.heading().equals("FACTION")) {
                    long now = System.currentTimeMillis();
                    String reset = r.heading().equals("DAILY") ? "new in " + clock(secondsLeft(now)) : "new in " + longClock(weekSecondsLeft(now));
                    c.text(reset, x1 - c.width(reset), y + 3, 0xFF7A5A44, false);
                }
                c.fill(x0, y + 13, x1, y + 14, PirateUi.LOG_RED_LIGHT);
            } else if (r.line().id().equals(EVENT)) {
                eventRow(c, x0, x1, y, EventInfo.latest, EVENT.equals(s.questPick), ("quest:" + EVENT).equals(hover));
            } else {
                Line ln = r.line();
                QuestDef q = ln.quest();
                boolean picked = ln.id().equals(s.questPick);
                boolean over = ("quest:" + ln.id()).equals(hover);
                if (picked || over) {
                    c.fill(x0, y, x1, y + ROW_H, picked ? PirateUi.LOG_RED_LIGHT : 0xFFEADBBB);
                }
                c.fill(x0 + 1, y + 2, x0 + 4, y + ROW_H - 2, q.category().colour);
                // locked: by its level, or (its level reached) by the stage before it in its chain
                String right = ln.done() ? "done" : !ln.open() ? (level < q.level() ? "Lv " + q.level() : "next")
                    : Math.round(ln.share() * 100) + "%";
                int rw = c.width(right);
                int tw = x1 - x0 - rw - 18;
                int colour = ln.done() ? 0xFF8A7460 : ln.open() ? PirateUi.LOG_INK : 0xFFB09A80;
                c.text(c.fit(q.title(), tw), x0 + 8, y + 2, colour, false);
                if (ln.tracked()) {
                    PirateUi.circle(c, x1 - rw - 7, y + 6, 2, 0xFFE3B341);
                }
                c.text(right, x1 - 2 - rw, y + 2, ln.done() ? 0xFF3FA34D : 0xFF7A5A44, false);
            }
            y += r.height();
        }
        if (first + shown < rows.size()) {
            c.fill(list[1] - 3, l.bottom() - 4, list[1] - 1, l.bottom() - 2, 0xFF7A5A44);
        }
        // the quest picked
        Line p = picked(lines, s);
        int[] d = l.detail();
        int w = d[1] - d[0];
        int ty = top(l);
        if (EVENT.equals(s.questPick) && EventInfo.latest.live()) {
            eventDetail(c, l, d, ty, EventInfo.latest);
            return;
        }
        if (p == null || p.quest() == null) {
            c.wrap("Pick a quest to read it. Everything you do at sea counts toward them: track up to " + TRACKED
                + " on your screen.", d[0], ty, w, 0xFF7A5A44, 10, 4);
            return;
        }
        QuestDef q = p.quest();
        c.fill(d[0], ty + 1, d[0] + 4, ty + 12, q.category().colour);
        float big = c.width(q.title()) * 1.5F <= w - 8 ? 1.5F : 1.0F;
        c.bigText(c.fit(q.title(), w - 8), d[0] + 8, ty, PirateUi.LOG_INK, false, big);
        c.text(q.kind().display + " - " + q.category().display, d[0], ty + 15, 0xFF7A5A44, false);
        int y2 = c.wrap(q.about(), d[0], ty + 27, w, 0xFF5A3A28, 10, 3) + 3;
        for (int k = 0; k < q.objectives().size(); k++) {
            QuestDef.Objective o = q.objectives().get(k);
            int n = k < p.counts().length ? Math.min(p.counts()[k], o.count()) : 0;
            String fraction = String.format(java.util.Locale.ROOT, "%,d / %,d", n, o.count());
            c.text(c.fit(o.label(), w - c.width(fraction) - 6), d[0], y2, PirateUi.LOG_INK, false);
            c.text(fraction, d[1] - c.width(fraction), y2, p.done() || n >= o.count() ? 0xFF3FA34D : PirateUi.LOG_RED, false);
            PirateUi.bar(c, d[0], y2 + 10, d[1], y2 + 13, (float) Math.min(1.0, n / (double) Math.max(1, o.count())),
                q.category().colour, 0xFFEBD9B8);
            y2 += 17;
        }
        if (!p.open() && !p.done()) {
            QuestDef before = q.requires().isEmpty() ? null : QuestBook.get(q.requires());
            String why = level < q.level() ? "Opens at level " + q.level() + (q.side().isEmpty() ? "" : " for a "
                + q.side().toLowerCase(java.util.Locale.ROOT)) : before != null ? "Opens after \"" + before.title() + "\""
                : q.kind() == QuestDef.Kind.FACTION ? "Closed while you are wanted on this island" : "Not open to you";
            c.text(c.fit(why, w), d[0], y2, 0xFFB8322A, false);
            y2 += 11;
        }
        if (y2 + 20 <= l.bottom() - 18) {
            c.text("REWARD", d[0], y2 + 2, PirateUi.LOG_RED, false);
            QuestDef.Reward r = q.kind() == QuestDef.Kind.DAILY
                ? new QuestDef.Reward(com.hexhaki.piece.quest.Dailies.xp(q, level), q.reward().emeralds(), q.reward().items(), q.reward().title())
                : q.reward();
            c.wrap(r.line() + (q.kind() == QuestDef.Kind.DAILY ? " (gone when the day turns)"
                : q.kind() == QuestDef.Kind.FACTION ? " (new ones each week)" : ""), d[0], y2 + 12, w, 0xFF8A6410, 10,
                Math.max(1, (l.bottom() - 18 - y2 - 12) / 10));
        }
        if (!p.done() && p.open()) {
            int[] b = track(l);
            String id = (p.tracked() ? "quntrack:" : "qtrack:") + p.id();
            boolean over = id.equals(hover);
            c.fill(b[0], b[1], b[2], b[3], over ? 0xFFB02A22 : PirateUi.LOG_RED);
            c.fill(b[0], b[1], b[2], b[1] + 1, 0x60FFFFFF);
            c.centered(p.tracked() ? "Untrack" : "Track on HUD", (b[0] + b[2]) / 2, b[1] + 4, 0xFFFFFFFF, false);
        } else if (p.done()) {
            c.text("Done: paid once, for good.", d[0], l.bottom() - 10, 0xFF3FA34D, false);
        }
    }

    /** A sample: a few quests part way, one done, one tracked. */
    public static List<Line> sample() {
        List<Line> out = new ArrayList<>();
        int dailies = 0;
        for (QuestDef q : QuestBook.all()) {
            if (q.kind() == QuestDef.Kind.DAILY && dailies++ >= com.hexhaki.piece.quest.Dailies.PICKED) {
                continue; // a player sees the rotation's few
            }
            if (q.side().equals("MARINE")) {
                continue; // a pirate's sample: the Marines' faction quests are not shown to them
            }
            int[] c = new int[q.objectives().size()];
            boolean done = q.id().equals("lt_first_ship") || q.id().equals("rf_first_friend");
            for (int k = 0; k < c.length; k++) {
                int n = q.objectives().get(k).count();
                c[k] = done ? n : Math.abs(q.id().hashCode() % Math.max(1, n));
            }
            // a level-26 player: the Haki chains beyond Armament's first stages not open yet
            boolean open = (q.kind() != QuestDef.Kind.PROGRESSION || q.level() <= 26 && !q.id().endsWith("_3"))
                && (q.requires().isEmpty() || q.requires().equals("lt_first_ship") || q.requires().equals("rf_first_friend"));
            if (!open) {
                java.util.Arrays.fill(c, 0);
            }
            out.add(new Line(q.id(), c, done, open, q.id().equals("lt_sink_100") || q.id().equals("lt_foods_50")));
        }
        return out;
    }
}
