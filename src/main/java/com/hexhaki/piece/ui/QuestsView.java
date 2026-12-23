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
 * The log's Quests page (pure, drawn inside {@link LogbookView}). Quests are never handed out: each opens on its own when the player
 * reaches its level (and its side, for a faction's) and has finished the stage before it, and from then on everything the player does
 * counts toward it, tracked or not. The page says so in its guide line and, with nothing picked, in a short card.
 * <p>On the left three lists, Active, Locked and Done (each with its count), a kind filter (all, or one of the seven categories) and the
 * quests by kind as cards: the title, how far along (or what opens it), a bar, and a pin that tracks the quest on the HUD (at most
 * {@link #TRACKED}). A locked quest's card is bound in chains with a padlock. On the right the quest picked: what it says, each objective
 * with its bar, what opens it while locked, what it gives, the power it opens, and Track.</p>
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

    /**
     * 6.7.2: whether the quest opening {@code power} is done, as the server last said, and false before its first word: for a power that
     * puts a move on a key (Galaxy Impact), which shows nowhere until it is earned.
     */
    public static boolean earned(String power) {
        for (Line l : latest) {
            QuestDef q = l.quest();
            if (q != null && power.equals(q.unlocks())) {
                return l.done();
            }
        }
        return false;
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

    /** The three lists: the quests open and counting, those still shut, those done. */
    public static final int ACTIVE = 0;
    public static final int LOCKED = 1;
    public static final int DONE = 2;
    static final String[] LISTS = {"Active", "Locked", "Done"};
    static final int BAR_H = 14;
    static final int HEADING_H = 14;
    static final int ROW_H = 25;
    /** The chains' iron: the dark outline, a ring seen flat, a link seen edge on, the glint. */
    static final int IRON_DARK = 0xFF1E1D1C;
    static final int IRON = 0xFF8F8A83;
    static final int IRON_EDGE = 0xFF6A665F;
    static final int IRON_GLINT = 0xFFC9C3B8;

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

    /** Which list a quest is in. */
    static int list(Line line) {
        return line.done() ? DONE : line.open() ? ACTIVE : LOCKED;
    }

    /** How many quests list {@code list} holds (any kind). */
    public static int count(List<Line> lines, int list) {
        int n = 0;
        for (Line l : lines) {
            if (l.quest() != null && list(l) == list) {
                n++;
            }
        }
        return n;
    }

    /** How many quests are tracked (open, not done). */
    public static int tracked(List<Line> lines) {
        int n = 0;
        for (Line l : lines) {
            if (l.tracked() && !l.done() && l.open()) {
                n++;
            }
        }
        return n;
    }

    /** The left list as the page's state asks for it. */
    public static List<Row> rows(List<Line> lines, LogbookView.State s) {
        return rows(lines, s.questFilter, s.questList);
    }

    /**
     * List {@code list} under filter {@code filter}: Active has the world event first (when one is coming or on), then the tracked, then
     * each kind's open quests; Locked each kind's, the nearest first; Done each kind's.
     */
    public static List<Row> rows(List<Line> lines, int filter, int list) {
        List<Row> out = new ArrayList<>();
        if (list == ACTIVE && filter < 0 && EventInfo.latest.live()) {
            out.add(new Row("WORLD EVENT", null));
            out.add(new Row("", EVENT_LINE));
        }
        if (list == ACTIVE) {
            List<Line> pinned = new ArrayList<>();
            for (Line l : lines) {
                if (l.tracked() && list(l) == ACTIVE && passes(l, filter)) {
                    pinned.add(l);
                }
            }
            if (!pinned.isEmpty()) {
                out.add(new Row("ON YOUR SCREEN", null));
                pinned.forEach(l -> out.add(new Row("", l)));
            }
        }
        for (QuestDef.Kind kind : QuestDef.Kind.values()) {
            List<Line> in = new ArrayList<>();
            for (Line l : lines) {
                if (list(l) == list && passes(l, filter) && l.quest().kind() == kind && !(list == ACTIVE && l.tracked())) {
                    in.add(l);
                }
            }
            if (in.isEmpty()) {
                continue;
            }
            if (list == LOCKED) {
                in.sort(java.util.Comparator.comparingInt(l -> l.quest().level()));
            }
            out.add(new Row(kind == QuestDef.Kind.DAILY ? "DAILY" : kind.display.toUpperCase(java.util.Locale.ROOT), null));
            in.forEach(l -> out.add(new Row("", l)));
        }
        return out;
    }

    /** Whether the list column is too narrow for the lists' tabs and the kind filter on one line (the filter then goes under them). */
    static boolean narrow(LogbookView.Layout l) {
        return l.list()[1] - l.list()[0] < 236;
    }

    public static int top(LogbookView.Layout l) {
        return l.top() + (narrow(l) ? 2 * BAR_H + 8 : BAR_H + 5);
    }

    /** How many rows from {@code first} fit the list (never ending on a heading with none of its quests under it). */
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
        while (n > 1 && first + n < rows.size() && rows.get(first + n - 1).line() == null) {
            n--;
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

    /** A list's tab, left to right along the top of the list column (each as wide as its word and its count). */
    public static int[] listTab(UiCanvas c, LogbookView.Layout l, List<Line> lines, int i) {
        int pad = listTabPad(c, l, lines);
        int x = l.list()[0];
        for (int k = 0; k < i; k++) {
            x += listTabWidth(c, lines, k, pad) + Math.min(4, pad - 13);
        }
        return new int[] {x, l.top(), x + listTabWidth(c, lines, i, pad), l.top() + BAR_H};
    }

    static int listTabWidth(UiCanvas c, List<Line> lines, int i, int pad) {
        return c.width(LISTS[i]) + c.width(String.valueOf(count(lines, i))) + pad;
    }

    /** The room round each list tab's words: 17, less on a narrow column so the three fit it (never under 13). */
    static int listTabPad(UiCanvas c, LogbookView.Layout l, List<Line> lines) {
        int words = 0;
        for (int i = 0; i < LISTS.length; i++) {
            words += c.width(LISTS[i]) + c.width(String.valueOf(count(lines, i)));
        }
        int room = l.list()[1] - 6 - l.list()[0] - (narrow(l) ? 0 : filterChip(l)[2] - filterChip(l)[0] + 6);
        return Math.max(13, Math.min(17, (room - words - 8) / LISTS.length));
    }

    /** The kind filter's chip at the list column's right end (under the lists' tabs when narrow): a click shows the next kind. */
    public static int[] filterChip(LogbookView.Layout l) {
        int x1 = l.list()[1] - 6;
        if (narrow(l)) {
            return new int[] {l.list()[0], l.top() + BAR_H + 3, x1, l.top() + 2 * BAR_H + 3};
        }
        return new int[] {x1 - 66, l.top(), x1, l.top() + BAR_H};
    }

    static String filterName(int filter) {
        return filter < 0 ? "All kinds" : QuestDef.Category.values()[filter].display;
    }

    /** The filter after {@code filter}: all, then each category, then all again. */
    static int nextFilter(int filter) {
        return filter + 1 >= QuestDef.Category.values().length ? -1 : filter + 1;
    }

    /** A card's pin (track on the HUD), at its right end. */
    public static int[] pin(int x1, int y) {
        return new int[] {x1 - 16, y + 5, x1 - 3, y + 18};
    }

    /** The detail's Track button. */
    public static int[] track(LogbookView.Layout l) {
        int[] d = l.detail();
        return new int[] {d[1] - 100, l.bottom() - 16, d[1], l.bottom()};
    }

    /** The power a progression quest opens, by name. */
    static String power(String id) {
        return switch (id) {
            case QuestBook.ARMAMENT -> "Armament Haki";
            case QuestBook.OBSERVATION -> "Observation Haki";
            case QuestBook.CONQUEROR -> "Conqueror's Haki";
            case QuestBook.RYOU -> "Ryou";
            case QuestBook.FUTURE_SIGHT -> "Future Sight";
            case QuestBook.ADVANCED_CONQUEROR -> "Advanced Conqueror's Haki";
            case QuestBook.GALAXY_IMPACT -> "Galaxy Impact";
            default -> id;
        };
    }

    /** The quest to read on the way to {@code goal}: the first of its chain not done yet ({@code goal} itself once all are). */
    public static Line current(List<Line> lines, Line goal) {
        Line at = goal;
        for (int guard = 0; guard < 32; guard++) {
            QuestDef quest = at.quest();
            Line before = null;
            for (Line l : lines) {
                before = quest != null && !quest.requires().isEmpty() && quest.requires().equals(l.id()) ? l : before;
            }
            if (before == null || before.done()) {
                return at;
            }
            at = before;
        }
        return at;
    }

    /** {@code line} picked and in sight, in the list it stands in, no kind filtered out. */
    public static void show(LogbookView.Layout l, List<Line> lines, LogbookView.State s, Line line) {
        s.questFilter = -1;
        s.questList = list(line);
        s.questPick = line.id();
        s.scroll = 0;
        List<Row> rows = rows(lines, s);
        for (int i = 0; i < rows.size(); i++) {
            if (rows.get(i).line() != null && rows.get(i).line().id().equals(line.id())) {
                s.scroll = Math.min(maxScroll(l, rows), Math.max(0, i - 1));
            }
        }
    }

    /** What still shuts a locked quest, in a line (the card's) and in full (the detail's). */
    public static String why(Line ln, boolean full) {
        QuestDef q = ln.quest();
        QuestDef before = q.requires().isEmpty() ? null : QuestBook.get(q.requires());
        boolean beforeDone = false;
        if (before != null) {
            for (Line other : latest.isEmpty() ? List.<Line>of() : latest) {
                if (other.id().equals(before.id())) {
                    beforeDone = other.done();
                }
            }
        }
        if (level < q.level()) {
            return full ? "Reach level " + q.level() + " (you are level " + level + ")" + (before != null ? ", and finish \""
                + before.title() + "\"" : "") + "." : "Opens at level " + q.level();
        }
        if (before != null && !beforeDone) {
            return full ? "Finish \"" + before.title() + "\" first: each stage opens the next." : "After \"" + before.title() + "\"";
        }
        if (!q.side().isEmpty() && !q.side().equals(side)) {
            String who = q.side().equals("MARINE") ? "Marines" : "pirates";
            return full ? "Only for " + who + "." : "For " + who + " only";
        }
        if (q.kind() == QuestDef.Kind.FACTION) {
            return full ? "Closed while you are wanted on this island." : "Closed while wanted here";
        }
        return full ? "Not open to you yet." : "Not open yet";
    }

    /** How far a quest is, in a line: its one objective's count, or how many of its objectives are met. */
    static String progress(Line ln) {
        QuestDef q = ln.quest();
        if (q.objectives().size() == 1) {
            QuestDef.Objective o = q.objectives().get(0);
            int n = ln.counts().length > 0 ? Math.min(ln.counts()[0], o.count()) : 0;
            return String.format(java.util.Locale.ROOT, "%s  %,d / %,d", o.label(), n, o.count());
        }
        int met = 0;
        for (int k = 0; k < q.objectives().size(); k++) {
            if (k < ln.counts().length && ln.counts()[k] >= q.objectives().get(k).count()) {
                met++;
            }
        }
        return met + " of " + q.objectives().size() + " objectives";
    }

    /** The event's card: its pennant, name and countdown. */
    static void eventRow(UiCanvas c, int x0, int x1, int y, EventInfo e, boolean picked, boolean over) {
        DeckUi.card(c, new int[] {x0, y, x1, y + ROW_H - 3}, picked, over);
        c.fill(x0 + 1, y + 1, x0 + 3, y + ROW_H - 4, EventHudView.RED);
        EventHudView.pennant(c, x0 + 6, y + 4);
        String clock = e.countdown(System.currentTimeMillis());
        int cw = c.width(clock);
        c.text(c.fit(e.event().title, x1 - x0 - 20), x0 + 15, y + 3, DeckUi.TEXT, false);
        c.text(e.phase() == EventInfo.COMING ? "Starts in " + clock : "On now: " + clock, x0 + 15, y + 13,
            e.phase() == EventInfo.COMING ? DeckUi.DIM : DeckUi.RED, false);
    }

    /** The event's detail: what it is, where, its objective, how one helps, one's own points, the top hands, the rewards. */
    static void eventDetail(UiCanvas c, LogbookView.Layout l, int[] d, int ty, EventInfo e) {
        int w = d[1] - d[0];
        com.hexhaki.piece.event.WorldEvent ev = e.event();
        c.fill(d[0], ty + 1, d[0] + 3, ty + 13, EventHudView.RED);
        float big = c.width(ev.title) * 1.5F <= w - 8 ? 1.5F : 1.0F;
        c.bigText(c.fit(ev.title, w - 8), d[0] + 7, ty, DeckUi.TEXT, false, big);
        long now = System.currentTimeMillis();
        c.text(c.fit("World event  \u00b7  " + e.countdown(now) + "  \u00b7  " + e.where(EventInfo.hereX, EventInfo.hereZ), w), d[0],
            ty + 16, DeckUi.FAINT, false);
        int y2 = c.wrap(ev.about, d[0], ty + 29, w, DeckUi.DIM, 10, 3) + 4;
        if (e.phase() == EventInfo.ON) {
            String fraction = e.done() + " / " + e.target();
            c.text(c.fit(ev.objective(e.target()), w - c.width(fraction) - 6), d[0], y2, DeckUi.TEXT, false);
            c.text(fraction, d[1] - c.width(fraction), y2, e.done() >= e.target() ? DeckUi.GREEN : DeckUi.BRASS_LIGHT, false);
            DeckUi.bar(c, d[0], y2 + 10, d[1], y2 + 14, Math.min(1.0, e.done() / (double) Math.max(1, e.target())),
                EventHudView.RED, LogbookView.darker(EventHudView.RED));
            y2 += 19;
        }
        if (!e.dishes().isEmpty()) {
            for (int k = 0; k < e.dishes().size(); k++) {
                c.item(e.dishes().get(k), d[0] + k * 18, y2, 16);
            }
            y2 += 19;
        }
        y2 = c.wrap(ev.how(side), d[0], y2, w, DeckUi.DIM, 10, 2) + 2;
        c.text(c.fit(e.mine(), w), d[0], y2, e.blocked().isEmpty() ? DeckUi.TEXT : DeckUi.RED, false);
        y2 += 12;
        if (!e.top().isEmpty() && y2 + 10 <= l.bottom() - 30) {
            c.text(c.fit("Top: " + String.join(", ", e.top()), w), d[0], y2, DeckUi.FAINT, false);
            y2 += 12;
        }
        if (y2 + 22 <= l.bottom()) {
            DeckUi.label(c, "Reward", d[0], y2 + 2, d[1]);
            c.wrap("XP and Hexes by your share of the points; more if its objective is met; more with crewmates who take part; "
                + "the top hand's prize too.", d[0], y2 + 14, w, DeckUi.BRASS_LIGHT, 10, Math.max(1, (l.bottom() - y2 - 14) / 10));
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

    /** "qlist:N", "qfilter:N" (-1 all), "quest:ID", "qtrack:ID", "quntrack:ID" or null. */
    public static String at(UiCanvas c, LogbookView.Layout l, List<Line> lines, LogbookView.State s, double x, double y) {
        for (int i = 0; i < LISTS.length; i++) {
            if (LogbookView.inside(listTab(c, l, lines, i), x, y)) {
                return "qlist:" + i;
            }
        }
        if (LogbookView.inside(filterChip(l), x, y)) {
            return "qfilter:" + nextFilter(s.questFilter);
        }
        List<Row> rows = rows(lines, s);
        int[] list = l.list();
        int y0 = top(l);
        int first = Math.max(0, Math.min(s.scroll, maxScroll(l, rows)));
        int shown = fitting(l, rows, first);
        for (int i = first; i < first + shown; i++) {
            Row r = rows.get(i);
            if (r.line() != null && x >= list[0] && x < list[1] - 6 && y >= y0 && y < y0 + ROW_H - 3) {
                Line ln = r.line();
                if (list(ln) == ACTIVE && !ln.id().equals(EVENT) && LogbookView.inside(pin(list[1] - 6, y0), x, y)) {
                    if (ln.tracked() || tracked(lines) < TRACKED) {
                        return (ln.tracked() ? "quntrack:" : "qtrack:") + ln.id();
                    }
                }
                return "quest:" + ln.id();
            }
            y0 += r.height();
        }
        Line p = picked(lines, s);
        if (p != null && !p.done() && p.open() && (p.tracked() || tracked(lines) < TRACKED) && LogbookView.inside(track(l), x, y)) {
            return (p.tracked() ? "quntrack:" : "qtrack:") + p.id();
        }
        return null;
    }

    /** The arrow keys: the next quest down the list ({@code by} 1) or up it (-1), scrolled into sight. */
    public static void step(LogbookView.Layout l, List<Line> lines, LogbookView.State s, int by) {
        List<Row> rows = rows(lines, s);
        List<Integer> quests = new ArrayList<>();
        int at = -1;
        for (int i = 0; i < rows.size(); i++) {
            if (rows.get(i).line() != null) {
                if (rows.get(i).line().id().equals(s.questPick)) {
                    at = quests.size();
                }
                quests.add(i);
            }
        }
        if (quests.isEmpty()) {
            return;
        }
        int next = at < 0 ? (by > 0 ? 0 : quests.size() - 1) : Math.max(0, Math.min(quests.size() - 1, at + by));
        int row = quests.get(next);
        s.questPick = rows.get(row).line().id();
        int first = Math.max(0, Math.min(s.scroll, maxScroll(l, rows)));
        if (row < first + 1) {
            first = Math.max(0, row - 1); // its heading in sight with it
        }
        while (row >= first + fitting(l, rows, first) && first < maxScroll(l, rows)) {
            first++;
        }
        s.scroll = first;
    }

    /** The foot's line for the page. */
    public static String hint(List<Line> lines, LogbookView.State s) {
        int on = tracked(lines);
        return switch (s.questList) {
            case LOCKED -> "A quest in chains says what opens it.";
            case DONE -> "Each finished quest paid its reward once, for good.";
            default -> on >= TRACKED ? "Your screen shows " + TRACKED + " quests: unpin one to pin another."
                : "Pin a quest to see it on your screen (" + on + " of " + TRACKED + ").";
        };
    }

    public static void draw(UiCanvas c, LogbookView.Layout l, List<Line> lines, LogbookView.State s, String hover, double time) {
        int[] list = l.list();
        // the lists' tabs and the kind filter
        for (int i = 0; i < LISTS.length; i++) {
            int[] b = listTab(c, l, lines, i);
            boolean on = s.questList == i;
            boolean over = ("qlist:" + i).equals(hover);
            String n = String.valueOf(count(lines, i));
            int ty = b[1] + 3;
            int wx = (b[0] + b[2] - c.width(LISTS[i]) - c.width(n) - 4) / 2;
            c.text(LISTS[i], wx, ty, on ? DeckUi.BRASS_LIGHT : over ? DeckUi.TEXT : DeckUi.DIM, false);
            int nx = wx + c.width(LISTS[i]) + 4;
            c.fill(nx - 2, ty - 2, nx + c.width(n) + 2, ty + 9, on ? 0xFF2E3A4E : 0xFF1C2532);
            c.text(n, nx, ty, on ? DeckUi.BRASS_LIGHT : DeckUi.FAINT, false);
            if (on) {
                c.fill(b[0] + 1, b[3] - 2, b[2] - 1, b[3], DeckUi.BRASS);
            } else if (over) {
                c.fill(b[0] + 3, b[3] - 1, b[2] - 3, b[3], DeckUi.FAINT);
            }
        }
        int[] f = filterChip(l);
        boolean fOver = hover != null && hover.startsWith("qfilter:");
        c.fill(f[0], f[1], f[2], f[3], fOver ? DeckUi.CARD_HOVER : DeckUi.CARD);
        DeckUi.border(c, f[0], f[1], f[2], f[3], fOver ? DeckUi.BRASS : DeckUi.CARD_EDGE);
        int dot = s.questFilter < 0 ? DeckUi.DIM : QuestDef.Category.values()[s.questFilter].colour;
        c.fill(f[0] + 4, f[1] + 5, f[0] + 8, f[1] + 9, dot);
        c.text(c.fit(filterName(s.questFilter), f[2] - f[0] - 20), f[0] + 11, f[1] + 3, s.questFilter < 0 ? DeckUi.DIM : DeckUi.TEXT, false);
        PirateUi.triangle(c, f[2] - 8, f[1] + 5, f[2] - 3, f[1] + 5, f[2] - 5.5F, f[1] + 9, fOver ? DeckUi.BRASS_LIGHT : DeckUi.DIM);
        // the list
        List<Row> rows = rows(lines, s);
        int y = top(l);
        int x0 = list[0];
        int x1 = list[1] - 6;
        if (rows.isEmpty()) {
            String none = switch (s.questList) {
                case LOCKED -> "Nothing in chains: every quest here is open to you.";
                case DONE -> "No quest finished yet.";
                default -> "No quests open here yet.";
            };
            c.wrap(none, x0 + 2, y + 4, x1 - x0 - 4, DeckUi.FAINT, 10, 3);
        }
        int first = Math.max(0, Math.min(s.scroll, maxScroll(l, rows)));
        int shown = fitting(l, rows, first);
        for (int i = first; i < first + shown; i++) {
            Row r = rows.get(i);
            if (r.line() == null) {
                String right = "";
                long now = System.currentTimeMillis();
                if (r.heading().equals("DAILY")) {
                    right = "new in " + clock(secondsLeft(now));
                } else if (r.heading().equals("FACTION")) {
                    right = "new in " + longClock(weekSecondsLeft(now));
                } else if (r.heading().equals("ON YOUR SCREEN")) {
                    right = tracked(lines) + " of " + TRACKED;
                }
                DeckUi.label(c, r.heading(), x0, y + 3, right.isEmpty() ? x1 : x1 - c.width(right) - 5);
                if (!right.isEmpty()) {
                    c.text(right, x1 - c.width(right), y + 3, DeckUi.FAINT, false);
                }
            } else if (r.line().id().equals(EVENT)) {
                eventRow(c, x0, x1, y, EventInfo.latest, EVENT.equals(s.questPick), ("quest:" + EVENT).equals(hover));
            } else {
                card(c, x0, x1, y, r.line(), r.line().id().equals(s.questPick), hover, tracked(lines) < TRACKED);
            }
            y += r.height();
        }
        DeckUi.scrollbar(c, list[1] - 3, top(l), l.bottom(), shown, rows.size(), first, maxScroll(l, rows));
        // the quest picked
        Line p = picked(lines, s);
        int[] d = l.detail();
        if (EVENT.equals(s.questPick) && EventInfo.latest.live()) {
            eventDetail(c, l, d, l.top(), EventInfo.latest);
            return;
        }
        if (p == null || p.quest() == null) {
            howItWorks(c, l, lines, d);
            return;
        }
        detail(c, l, lines, p, d, hover);
    }

    /** A quest's card: its colour's edge, its title, how far it is (or what shuts it), and its pin, bar, padlock or tick. */
    static void card(UiCanvas c, int x0, int x1, int y, Line ln, boolean picked, String hover, boolean room) {
        QuestDef q = ln.quest();
        int list = list(ln);
        boolean over = ("quest:" + ln.id()).equals(hover);
        int[] b = {x0, y, x1, y + ROW_H - 3};
        DeckUi.card(c, b, picked, over);
        c.fill(x0 + 1, y + 1, x0 + 3, b[3] - 1, list == LOCKED ? 0xFF4A4F57 : q.category().colour);
        int right = list == ACTIVE ? 44 : 14;
        int textW = x1 - x0 - 10 - right;
        if (list == LOCKED) {
            c.text(c.fit(q.title(), x1 - x0 - 44), x0 + 7, y + 3, DeckUi.DIM, false);
            c.text(c.fit(why(ln, false), x1 - x0 - 44), x0 + 7, y + 12, 0xFFC08C6A, false);
            chained(c, x1 - 22, (b[1] + b[3]) / 2.0F, 18.0F, (b[3] - b[1]) / 2.0F - 3.0F, over);
            return;
        }
        c.text(c.fit(q.title(), textW), x0 + 7, y + 3, list == DONE ? DeckUi.DIM : DeckUi.TEXT, false);
        if (list == DONE) {
            c.text("Completed", x0 + 7, y + 12, DeckUi.GREEN, false);
            tick(c, x1 - 9, y + 11, DeckUi.GREEN);
            return;
        }
        c.text(c.fit(progress(ln), textW), x0 + 7, y + 12, DeckUi.FAINT, false);
        // how far, as a share and a bar, then the pin
        String pct = Math.round(ln.share() * 100) + "%";
        int bx1 = x1 - 20;
        c.text(pct, bx1 - c.width(pct), y + 3, DeckUi.DIM, false);
        DeckUi.bar(c, bx1 - 24, y + 13, bx1, y + 17, ln.share(), q.category().colour, LogbookView.darker(q.category().colour));
        int[] pb = pin(x1, y);
        String id = (ln.tracked() ? "quntrack:" : "qtrack:") + ln.id();
        pin(c, pb, ln.tracked(), id.equals(hover), ln.tracked() || room);
    }

    /** A map pin: brass when the quest is on the screen, a faint ring when not, lit under the pointer, dark when no room is left. */
    static void pin(UiCanvas c, int[] b, boolean on, boolean hover, boolean can) {
        if (hover) {
            c.fill(b[0], b[1], b[2], b[3], 0xFF26354A);
            DeckUi.border(c, b[0], b[1], b[2], b[3], DeckUi.BRASS);
        }
        float cx = (b[0] + b[2]) / 2.0F;
        float cy = b[1] + 5.0F;
        int head = on ? DeckUi.BRASS : hover ? DeckUi.BRASS_LIGHT : can ? DeckUi.FAINT : 0xFF323C4A;
        PirateUi.triangle(c, cx - 2.6F, cy + 1.0F, cx + 2.6F, cy + 1.0F, cx, cy + 6.5F, head);
        PirateUi.circle(c, cx, cy, 3.3F, head);
        PirateUi.circle(c, cx, cy, 1.4F, on ? DeckUi.BRASS_INK : hover ? 0xFF26354A : DeckUi.CARD);
    }

    /** A tick (done). */
    static void tick(UiCanvas c, float cx, float cy, int argb) {
        PirateUi.line(c, cx - 3.5F, cy, cx - 1.0F, cy + 2.5F, 1.4F, argb);
        PirateUi.line(c, cx - 1.0F, cy + 2.5F, cx + 3.5F, cy - 2.5F, 1.4F, argb);
    }

    /**
     * Two iron chains crossed in an X over ({@code cx}, {@code cy}), {@code rx} and {@code ry} from it to each end, the padlock that
     * holds them at the crossing: what a locked quest is bound in.
     */
    static void chained(UiCanvas c, float cx, float cy, float rx, float ry, boolean hover) {
        chain(c, cx - rx, cy - ry, cx + rx, cy + ry);
        chain(c, cx - rx, cy + ry, cx + rx, cy - ry);
        MasteriesView.padlock(c, cx, cy + 1.0F, hover);
    }

    /** An iron chain from ({@code xa}, {@code ya}) to ({@code xb}, {@code yb}): rings seen flat between links seen edge on. */
    static void chain(UiCanvas c, float xa, float ya, float xb, float yb) {
        float len = (float) Math.hypot(xb - xa, yb - ya);
        int n = Math.max(2, Math.round(len / 2.4F));
        for (int pass = 0; pass < 2; pass++) {
            for (int k = 0; k <= n; k++) {
                boolean flat = k % 2 == 0;
                if (flat != (pass == 1)) {
                    continue; // the edge-on links first, the rings over them
                }
                float t = k / (float) n;
                int x = Math.round(xa + (xb - xa) * t);
                int y = Math.round(ya + (yb - ya) * t);
                if (flat) {
                    c.fill(x - 2, y - 2, x + 3, y + 3, IRON_DARK);
                    c.fill(x - 1, y - 1, x + 2, y + 2, IRON);
                    c.fill(x - 1, y - 1, x + 2, y, IRON_GLINT);
                    c.fill(x, y, x + 1, y + 1, IRON_DARK);
                } else {
                    c.fill(x - 1, y - 1, x + 2, y + 2, IRON_DARK);
                    c.fill(x, y, x + 1, y + 1, IRON_EDGE);
                }
            }
        }
    }

    /** Nothing picked: how quests work, in four short lines, and the quests on the screen now. */
    static void howItWorks(UiCanvas c, LogbookView.Layout l, List<Line> lines, int[] d) {
        int w = d[1] - d[0];
        int y = l.top();
        DeckUi.label(c, "How quests work", d[0], y + 3, d[1]);
        y += 16;
        String[] points = {
            "They open on their own: reach a quest's level and finish the stage before it. No one hands them out.",
            "Everything you do counts toward every open quest, pinned or not.",
            "Pin up to " + TRACKED + " (the pin on a quest's card) to keep them on your screen.",
            "A quest in chains says what opens it. Dailies change every day, faction quests every week."};
        for (int i = 0; i < points.length && y + 10 <= l.bottom(); i++) {
            c.fill(d[0], y, d[0] + 10, y + 10, 0xFF243246);
            c.centered(String.valueOf(i + 1), d[0] + 5, y + 1, DeckUi.BRASS_LIGHT, false);
            int lines2 = Math.max(1, Math.min(3, (l.bottom() - y) / 10));
            y = c.wrap(points[i], d[0] + 15, y + 1, w - 15, DeckUi.DIM, 10, lines2) + 5;
        }
        if (y + 26 > l.bottom()) {
            return;
        }
        y += 4;
        DeckUi.label(c, "On your screen", d[0], y, d[1] - c.width(tracked(lines) + " of " + TRACKED) - 5);
        String n = tracked(lines) + " of " + TRACKED;
        c.text(n, d[1] - c.width(n), y, DeckUi.FAINT, false);
        y += 13;
        int shown = 0;
        for (Line ln : lines) {
            if (ln.tracked() && list(ln) == ACTIVE && ln.quest() != null && y + 10 <= l.bottom()) {
                c.fill(d[0], y + 2, d[0] + 3, y + 7, ln.quest().category().colour);
                String pct = Math.round(ln.share() * 100) + "%";
                c.text(c.fit(ln.quest().title(), w - 14 - c.width(pct)), d[0] + 7, y, DeckUi.TEXT, false);
                c.text(pct, d[1] - c.width(pct), y, DeckUi.DIM, false);
                y += 11;
                shown++;
            }
        }
        if (shown == 0) {
            c.text(c.fit("None yet: pin a quest on the left.", w), d[0], y, DeckUi.FAINT, false);
        }
    }

    /** The quest picked: its name, kind and words, each objective with its bar, what opens it, what it gives and opens, Track. */
    static void detail(UiCanvas c, LogbookView.Layout l, List<Line> lines, Line p, int[] d, String hover) {
        QuestDef q = p.quest();
        int w = d[1] - d[0];
        int y = l.top();
        int list = list(p);
        String status = list == DONE ? "DONE" : list == LOCKED ? "LOCKED" : p.tracked() ? "ON SCREEN" : "ACTIVE";
        int sc = list == DONE ? DeckUi.GREEN : list == LOCKED ? DeckUi.RED : p.tracked() ? DeckUi.BRASS : DeckUi.SEA;
        int sw = c.width(status) + 8;
        DeckUi.border(c, d[1] - sw, y + 1, d[1], y + 12, sc);
        c.text(status, d[1] - sw + 4, y + 3, sc, false);
        c.fill(d[0], y + 1, d[0] + 3, y + 13, q.category().colour);
        float big = c.width(q.title()) * 1.5F <= w - sw - 14 ? 1.5F : 1.0F;
        c.bigText(c.fit(q.title(), (int) ((w - sw - 14) / big)), d[0] + 7, y + (big > 1.0F ? 0 : 3), DeckUi.TEXT, false, big);
        y += 16;
        String tag = q.kind().display + "  \u00b7  " + q.category().display + (q.level() > 1 ? "  \u00b7  from level " + q.level() : "");
        c.text(c.fit(tag, w), d[0], y, DeckUi.FAINT, false);
        y += 13;
        int limit = l.bottom() - (list == ACTIVE ? 22 : 4);
        y = c.wrap(q.about(), d[0], y, w, DeckUi.DIM, 10, 3) + 6;
        if (y + 24 <= limit) {
            DeckUi.label(c, "Objectives", d[0], y, d[1]);
            y += 13;
            for (int k = 0; k < q.objectives().size() && y + 14 <= limit; k++) {
                QuestDef.Objective o = q.objectives().get(k);
                int n = list == DONE ? o.count() : k < p.counts().length ? Math.min(p.counts()[k], o.count()) : 0;
                String fraction = String.format(java.util.Locale.ROOT, "%,d / %,d", n, o.count());
                boolean met = n >= o.count();
                c.text(c.fit(o.label(), w - c.width(fraction) - 6), d[0], y, list == LOCKED ? DeckUi.DIM : DeckUi.TEXT, false);
                c.text(fraction, d[1] - c.width(fraction), y, met ? DeckUi.GREEN : list == LOCKED ? DeckUi.FAINT : DeckUi.BRASS_LIGHT, false);
                DeckUi.bar(c, d[0], y + 10, d[1], y + 14, Math.min(1.0, n / (double) Math.max(1, o.count())), q.category().colour,
                    LogbookView.darker(q.category().colour));
                y += 19;
            }
        }
        if (list == LOCKED && y + 30 <= limit) {
            // the lock: a well bound in chains, the padlock, and what opens it
            int[] box = {d[0], y, d[1], y + 30};
            DeckUi.well(c, box);
            chained(c, box[0] + 16, box[1] + 15, 11.0F, 10.0F, false);
            c.text("How it opens", box[0] + 34, box[1] + 6, DeckUi.RED, false);
            c.text(c.fit(why(p, true), w - 38), box[0] + 34, box[1] + 17, DeckUi.TEXT, false);
            y += 36;
        }
        if (y + 22 <= limit) {
            DeckUi.label(c, "Reward", d[0], y, d[1]);
            QuestDef.Reward r = q.kind() == QuestDef.Kind.DAILY
                ? new QuestDef.Reward(com.hexhaki.piece.quest.Dailies.xp(q, level), q.reward().hexes(), q.reward().items(), q.reward().title())
                : q.reward();
            String when = q.kind() == QuestDef.Kind.DAILY ? " (gone when the day turns)" : q.kind() == QuestDef.Kind.FACTION
                ? " (new ones each week)" : "";
            y = c.wrap(r.line() + when, d[0], y + 13, w, DeckUi.BRASS_LIGHT, 10, Math.max(1, Math.min(3, (limit - y - 13) / 10))) + 4;
        }
        if (!q.unlocks().isEmpty() && y + 22 <= limit) {
            DeckUi.label(c, "Opens", d[0], y, d[1]);
            c.text(c.fit(power(q.unlocks()) + ", for good", w), d[0], y + 13, DeckUi.TEXT, false);
            y += 26;
        }
        if (list == ACTIVE) {
            int[] b = track(l);
            int on = tracked(lines);
            boolean can = p.tracked() || on < TRACKED;
            String id = (p.tracked() ? "quntrack:" : "qtrack:") + p.id();
            DeckUi.button(c, b, p.tracked() ? "Unpin from screen" : can ? "Pin to screen" : "Screen full", !p.tracked(), can,
                id.equals(hover));
            c.text(on + " of " + TRACKED + " pinned", d[0], b[1] + 4, DeckUi.FAINT, false);
        } else if (list == DONE && l.bottom() - 10 >= y) {
            c.text(c.fit("Completed: its reward was paid once, for good.", w), d[0], l.bottom() - 10, DeckUi.GREEN, false);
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
