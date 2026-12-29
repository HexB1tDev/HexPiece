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
 * The log's Quests page (pure, drawn inside {@link LogbookView}): what the player has in hand, their training and their milestones. Jobs,
 * contracts and training are taken from the board of a town (quest/Board, ui/BoardView) and count from there; milestones are the record of
 * a life at sea and count by themselves.
 * <p>On the left three lists. In hand: the world event, the jobs and contracts carried, the training under way and the milestones nearest
 * their end. Training: every power's stages in their order. Milestones: all of them by kind, or one kind. Each quest is a card with its
 * picture, how far along it is and a pin that keeps it on the screen (at most {@link #TRACKED}). Under them the way to the nearest board.
 * On the right the quest picked: its stars, its words, a training's path, each objective with its bar, where to go for it, what it pays,
 * and its buttons.</p>
 */
public final class QuestsView {
    /** The most quests tracked on the HUD at once. */
    public static final int TRACKED = 3;
    /** The most milestones shown beside what is in hand: those nearest their end. */
    public static final int NEAREST = 4;

    /** One quest as the player stands in it: its objectives' counts, whether it is done, open (in hand, or a milestone
     * within reach: what they do counts for it), tracked, and {@code ready}: a training that waits for them on every board. */
    public record Line(String id, int[] counts, boolean done, boolean open, boolean tracked, boolean ready) {
        public Line(String id, int[] counts, boolean done, boolean open, boolean tracked) {
            this(id, counts, done, open, tracked, false);
        }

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
    /** The nearest quest board, as the server last said. */
    public static volatile com.hexhaki.piece.network.S2CQuests.Near near = com.hexhaki.piece.network.S2CQuests.Near.NONE;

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
     * puts a move on a key (Kingbreaker), which shows nowhere until it is earned.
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

    /** The three lists. */
    public static final int HAND = 0;
    public static final int TRAINING = 1;
    public static final int MILESTONES = 2;
    static final String[] LISTS = {"In hand", "Training", "Milestones"};
    static final int BAR_H = 15;
    static final int HEADING_H = 14;
    static final int NOTE_H = 24;
    static final int ROW_H = 29;
    /** The room the way to the nearest board takes under the list. */
    static final int BOARD_H = 27;
    /** The chains' iron: the dark outline, a ring seen flat, a link seen edge on, the glint. */
    static final int IRON_DARK = 0xFF1E1D1C;
    static final int IRON = 0xFF8F8A83;
    static final int IRON_EDGE = 0xFF6A665F;
    static final int IRON_GLINT = 0xFFC9C3B8;

    private QuestsView() {
    }

    /** One row of the left list: a heading ({@code line} null, its words in {@code heading}), a note (its words) or a quest. */
    public record Row(String heading, Line line, String note) {
        public Row(String heading, Line line) {
            this(heading, line, "");
        }

        int height() {
            return !this.note.isEmpty() ? NOTE_H : this.line == null ? HEADING_H : ROW_H;
        }
    }

    /** Whether {@code line} passes filter {@code filter} (-1 all, else a Category's ordinal). */
    static boolean passes(Line line, int filter) {
        QuestDef q = line.quest();
        return q != null && (filter < 0 || q.category().ordinal() == filter);
    }

    /** Whether what the player does counts for it now. */
    static boolean active(Line line) {
        return line.open() && !line.done();
    }

    /** Whether it is a job or a contract they carry. */
    static boolean carried(Line line) {
        return line.quest() != null && com.hexhaki.piece.quest.Board.carried(line.quest());
    }

    /** The list a quest is read in. */
    static int list(Line line) {
        QuestDef q = line.quest();
        return q == null || carried(line) ? HAND : q.kind() == QuestDef.Kind.PROGRESSION ? active(line) ? HAND : TRAINING : MILESTONES;
    }

    /** How many jobs and contracts they carry. */
    public static int carrying(List<Line> lines) {
        int n = 0;
        for (Line l : lines) {
            n += carried(l) && active(l) ? 1 : 0;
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

    /** List {@code list}; {@code filter} the kind of milestones (-1 all). */
    public static List<Row> rows(List<Line> lines, int filter, int list) {
        List<Row> out = new ArrayList<>();
        switch (list) {
            case TRAINING -> training(lines, out);
            case MILESTONES -> milestones(lines, filter, out);
            default -> hand(lines, out);
        }
        return out;
    }

    private static final java.util.Comparator<Line> PINNED_FIRST = java.util.Comparator.comparing(l -> !l.tracked());

    private static void hand(List<Line> lines, List<Row> out) {
        if (EventInfo.latest.live()) {
            out.add(new Row("WORLD EVENT", null));
            out.add(new Row("", EVENT_LINE));
        }
        List<Line> work = new ArrayList<>();
        List<Line> training = new ArrayList<>();
        List<Line> life = new ArrayList<>();
        int waiting = 0;
        for (Line l : lines) {
            if (l.quest() == null) {
                continue;
            }
            waiting += l.ready() ? 1 : 0;
            if (active(l)) {
                (carried(l) ? work : l.quest().kind() == QuestDef.Kind.PROGRESSION ? training : life).add(l);
            }
        }
        work.sort(PINNED_FIRST);
        training.sort(PINNED_FIRST);
        out.add(new Row(WORK, null));
        if (work.isEmpty()) {
            out.add(new Row("", null, "Nothing in hand. The quest board of a town has work for you."));
        }
        work.forEach(l -> out.add(new Row("", l)));
        if (!training.isEmpty() || waiting > 0) {
            out.add(new Row("TRAINING", null));
            training.forEach(l -> out.add(new Row("", l)));
            if (waiting > 0) {
                out.add(new Row("", null, waiting == 1 ? "A training of your level waits at every quest board."
                    : waiting + " trainings of your level wait at every quest board."));
            }
        }
        life.sort(PINNED_FIRST.thenComparing(java.util.Comparator.comparingDouble(l -> -l.share())));
        if (!life.isEmpty()) {
            int pinned = 0;
            for (Line l : life) {
                pinned += l.tracked() ? 1 : 0;
            }
            out.add(new Row("CLOSEST MILESTONES", null));
            life.subList(0, Math.min(life.size(), Math.max(pinned, NEAREST))).forEach(l -> out.add(new Row("", l)));
        }
    }

    static final String WORK = "JOBS AND CONTRACTS";

    private static void training(List<Line> lines, List<Row> out) {
        String power = "";
        for (Line l : lines) {
            QuestDef q = l.quest();
            if (q == null || q.kind() != QuestDef.Kind.PROGRESSION) {
                continue;
            }
            String of = com.hexhaki.piece.quest.Hints.power(q);
            if (!of.equals(power)) {
                out.add(new Row(power(of).toUpperCase(java.util.Locale.ROOT), null));
                power = of;
            }
            out.add(new Row("", l));
        }
    }

    private static void milestones(List<Line> lines, int filter, List<Row> out) {
        for (QuestDef.Category kind : QuestDef.Category.values()) {
            List<Line> in = new ArrayList<>();
            for (Line l : lines) {
                if (l.quest() != null && l.quest().kind() == QuestDef.Kind.LONG_TERM && l.quest().category() == kind && passes(l, filter)) {
                    in.add(l);
                }
            }
            if (in.isEmpty()) {
                continue;
            }
            // the ones under way, the nearest first, then those still shut, then the done
            in.sort(java.util.Comparator.<Line>comparingInt(l -> l.done() ? 2 : l.open() ? 0 : 1).thenComparingDouble(l -> -l.share()));
            out.add(new Row(kind.display.toUpperCase(java.util.Locale.ROOT), null));
            in.forEach(l -> out.add(new Row("", l)));
        }
    }

    /** What stands at the right of a heading: how many are carried, a power's stages done, a kind's milestones done. */
    static String beside(List<Line> lines, String heading, int list) {
        if (heading.equals(WORK)) {
            return carrying(lines) + " of " + com.hexhaki.piece.quest.Board.CARRY;
        }
        int all = 0;
        int done = 0;
        for (Line l : lines) {
            QuestDef q = l.quest();
            boolean in = q != null && (list == TRAINING
                ? q.kind() == QuestDef.Kind.PROGRESSION && power(com.hexhaki.piece.quest.Hints.power(q)).equalsIgnoreCase(heading)
                : list == MILESTONES && q.kind() == QuestDef.Kind.LONG_TERM && q.category().display.equalsIgnoreCase(heading));
            all += in ? 1 : 0;
            done += in && l.done() ? 1 : 0;
        }
        return all == 0 ? "" : done + " of " + all;
    }

    public static int top(LogbookView.Layout l, int list) {
        return l.top() + BAR_H + 4 + (list == MILESTONES ? 16 : 0);
    }

    /** Where the list ends: over the way to the nearest board. */
    static int foot(LogbookView.Layout l) {
        return l.bottom() - BOARD_H;
    }

    /** How many rows from {@code first} fit the list (never ending on a heading with none of its quests under it). */
    static int fitting(LogbookView.Layout l, List<Row> rows, int first, int list) {
        int room = foot(l) - top(l, list);
        int n = 0;
        for (int i = first; i < rows.size(); i++) {
            room -= rows.get(i).height();
            if (room < 0) {
                break;
            }
            n++;
        }
        while (n > 1 && first + n < rows.size() && rows.get(first + n - 1).line() == null && rows.get(first + n - 1).note().isEmpty()) {
            n--;
        }
        return n;
    }

    public static int maxScroll(LogbookView.Layout l, List<Row> rows, int list) {
        int first = rows.size();
        int room = foot(l) - top(l, list);
        while (first > 0 && room - rows.get(first - 1).height() >= 0) {
            room -= rows.get(first - 1).height();
            first--;
        }
        return first;
    }

    /** A list's tab, left to right along the top of the list column: the three share it by their words' lengths. */
    public static int[] listTab(UiCanvas c, LogbookView.Layout l, int i) {
        int x0 = l.list()[0];
        int room = l.list()[1] - 6 - x0;
        int words = 0;
        for (String name : LISTS) {
            words += c.width(name);
        }
        int pad = Math.max(4, (room - words - 4) / LISTS.length);
        int x = x0;
        for (int k = 0; k < i; k++) {
            x += c.width(LISTS[k]) + pad + 2;
        }
        return new int[] {x, l.top(), i == LISTS.length - 1 ? x0 + room : x + c.width(LISTS[i]) + pad, l.top() + BAR_H};
    }

    /** A kind's square over the milestones: {@code i} 0 all of them, then each category. */
    public static int[] kind(LogbookView.Layout l, int i) {
        int n = QuestDef.Category.values().length + 1;
        int x0 = l.list()[0];
        int room = l.list()[1] - 6 - x0;
        int y = l.top() + BAR_H + 2;
        return new int[] {x0 + room * i / n, y, x0 + room * (i + 1) / n - 2, y + 14};
    }

    /** A kind's symbol. */
    static com.hexhaki.piece.chat.Glyph symbol(QuestDef.Category kind) {
        return switch (kind) {
            case COMBAT -> com.hexhaki.piece.chat.Glyph.SWORDS;
            case HAKI -> com.hexhaki.piece.chat.Glyph.HAKI;
            case NAVAL -> com.hexhaki.piece.chat.Glyph.ANCHOR;
            case EXPLORATION -> com.hexhaki.piece.chat.Glyph.MAP;
            case PROFESSIONS -> com.hexhaki.piece.chat.Glyph.TOOLS;
            case RELATIONSHIPS -> com.hexhaki.piece.chat.Glyph.HEART_PINK;
            case FAMILY -> com.hexhaki.piece.chat.Glyph.HOUSE;
        };
    }

    /** The way to the nearest quest board, under the list. */
    static int[] boardStrip(LogbookView.Layout l) {
        return new int[] {l.list()[0], l.bottom() - 23, l.list()[1] - 6, l.bottom()};
    }

    /** The button on it, pressed to be led there (or led no more). */
    public static int[] lead(LogbookView.Layout l) {
        int[] b = boardStrip(l);
        return new int[] {b[2] - 54, b[1] + 4, b[2] - 4, b[3] - 4};
    }

    /** What the player is led to when they press it. */
    public static String board() {
        return com.hexhaki.piece.island.Marks.board(near.x(), near.z());
    }

    /** A press on it, told to this side's chart already; null while no board is known. */
    public static ChartPress lead() {
        return near.name().isEmpty() ? null : ChartMarks.told(ChartPress.follow(led() ? "" : board()));
    }

    static boolean led() {
        return board().equals(com.hexhaki.piece.island.Chart.follow);
    }

    /** "320 blocks north-east", from where the player stands. */
    static String away(double x, double z) {
        double dx = x + 0.5 - EventInfo.hereX;
        double dz = z + 0.5 - EventInfo.hereZ;
        double far = Math.hypot(dx, dz);
        return far < 12.0 ? "Right here" : String.format(java.util.Locale.ROOT, "%,d blocks %s", Math.round(far), ChartView.bearing(dx, dz));
    }

    /** A card's pin (track on the HUD), at its right end. */
    public static int[] pin(int x1, int y) {
        return new int[] {x1 - 16, y + 5, x1 - 3, y + 18};
    }

    /** The detail's Track button. */
    public static int[] track(LogbookView.Layout l) {
        int[] d = l.detail();
        return new int[] {d[1] - 96, l.bottom() - 16, d[1], l.bottom()};
    }

    /** The detail's button that gives a job or a contract up. */
    public static int[] drop(LogbookView.Layout l) {
        int[] d = l.detail();
        return new int[] {d[0], l.bottom() - 16, d[0] + 56, l.bottom()};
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
            case QuestBook.KINGBREAKER -> "Kingbreaker";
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
                s.scroll = Math.min(maxScroll(l, rows, s.questList), Math.max(0, i - 1));
            }
        }
    }

    /** What still shuts a locked quest, in a line (the card's) and in full (the detail's). */
    public static String why(Line ln, boolean full) {
        QuestDef q = ln.quest();
        if (ln.ready()) {
            return full ? "Take it at the quest board of any town: it counts from there." : "Waits at every quest board";
        }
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
            return full ? "Reach level " + q.level() + " (now " + level + ")" + (before != null ? ", and finish \""
                + before.title() + "\"" : "") + "." : "From level " + q.level();
        }
        if (before != null && !beforeDone) {
            return full ? "Finish \"" + before.title() + "\" first: each stage opens the next." : "After \"" + before.title() + "\"";
        }
        if (!q.side().isEmpty() && !q.side().equals(side)) {
            return full ? "Only for pirates." : "For pirates only";
        }
        return full ? "Not open to you yet." : "Not open yet";
    }

    /** How far a quest is, in a line: its one objective's count, or how many of its objectives are met. */
    static String progress(Line ln) {
        QuestDef q = ln.quest();
        if (q.objectives().size() == 1) {
            QuestDef.Objective o = q.objectives().get(0);
            int n = ln.counts().length > 0 ? Math.min(ln.counts()[0], o.count()) : 0;
            return String.format(java.util.Locale.ROOT, "%,d / %,d  %s", n, o.count(), o.label());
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
        EventHudView.pennant(c, x0 + 9, y + 7);
        String clock = e.countdown(System.currentTimeMillis());
        c.text(c.fit(e.event().title, x1 - x0 - 30), x0 + 26, y + 5, DeckUi.TEXT, false);
        c.text(e.phase() == EventInfo.COMING ? "Starts in " + clock : "On now: " + clock, x0 + 26, y + 15,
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
        String when = e.countdown(now) + "  \u00b7  " + e.where(EventInfo.hereX, EventInfo.hereZ);
        c.text(c.fit(c.width("World event  \u00b7  " + when) <= w ? "World event  \u00b7  " + when : when, w), d[0], ty + 16, DeckUi.FAINT, false);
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
        y2 = c.wrap(ev.how(), d[0], y2, w, DeckUi.DIM, 10, 2) + 2;
        c.text(c.fit(e.mine(), w), d[0], y2, e.blocked().isEmpty() ? DeckUi.TEXT : DeckUi.RED, false);
        y2 += 12;
        if (!e.top().isEmpty() && y2 + 10 <= l.bottom() - 30) {
            c.text(c.fit("Top: " + String.join(", ", e.top()), w), d[0], y2, DeckUi.FAINT, false);
            y2 += 12;
        }
    }

    /** The side the player sails under ("PIRATE", or "" before they set sail; client/LogbookScreen keeps it). */
    public static volatile String side = "";

    /** The quest open on the right: the one picked, else the first of the list. */
    static Line picked(List<Line> lines, LogbookView.State s) {
        for (Line l : lines) {
            if (l.id().equals(s.questPick)) {
                return l;
            }
        }
        for (Row r : rows(lines, s)) {
            if (r.line() != null && r.line() != EVENT_LINE) {
                return r.line();
            }
        }
        return null;
    }

    /** Whether the event is what is read on the right. */
    private static boolean event(LogbookView.State s) {
        return EVENT.equals(s.questPick) && EventInfo.latest.live();
    }

    /** How long a press on Give up stands armed (seconds). */
    public static final double SURE = 4.0;

    static boolean armed(LogbookView.State s, Line p) {
        return s.armed.equals("qdrop:" + p.id()) && s.time - s.armedAt < SURE;
    }

    /** "qlist:N", "qfilter:N" (-1 all), "quest:ID", "qtrack:ID", "quntrack:ID", "qdrop:ID", "qboard" or null. */
    public static String at(UiCanvas c, LogbookView.Layout l, List<Line> lines, LogbookView.State s, double x, double y) {
        for (int i = 0; i < LISTS.length; i++) {
            if (LogbookView.inside(listTab(c, l, i), x, y)) {
                return "qlist:" + i;
            }
        }
        for (int i = 0; s.questList == MILESTONES && i <= QuestDef.Category.values().length; i++) {
            if (LogbookView.inside(kind(l, i), x, y)) {
                return "qfilter:" + (i - 1);
            }
        }
        if (!near.name().isEmpty() && LogbookView.inside(lead(l), x, y)) {
            return "qboard";
        }
        List<Row> rows = rows(lines, s);
        int[] list = l.list();
        int y0 = top(l, s.questList);
        int first = Math.max(0, Math.min(s.scroll, maxScroll(l, rows, s.questList)));
        int shown = fitting(l, rows, first, s.questList);
        for (int i = first; i < first + shown; i++) {
            Row r = rows.get(i);
            if (r.line() != null && x >= list[0] && x < list[1] - 6 && y >= y0 && y < y0 + ROW_H - 3) {
                Line ln = r.line();
                if (active(ln) && !ln.id().equals(EVENT) && LogbookView.inside(pin(list[1] - 6, y0), x, y)) {
                    if (ln.tracked() || tracked(lines) < TRACKED) {
                        return (ln.tracked() ? "quntrack:" : "qtrack:") + ln.id();
                    }
                }
                return "quest:" + ln.id();
            }
            y0 += r.height();
        }
        Line p = event(s) ? null : picked(lines, s);
        if (p == null) {
            return null;
        }
        if (active(p) && (p.tracked() || tracked(lines) < TRACKED) && LogbookView.inside(track(l), x, y)) {
            return (p.tracked() ? "quntrack:" : "qtrack:") + p.id();
        }
        if (active(p) && carried(p) && LogbookView.inside(drop(l), x, y)) {
            return "qdrop:" + p.id();
        }
        return p.ready() && !near.name().isEmpty() && LogbookView.inside(track(l), x, y) ? "qboard" : null;
    }

    /** A press on Give up: whether it is meant (the second within {@link #SURE}); the first only arms it. */
    public static boolean dropped(LogbookView.State s, String at) {
        if (s.armed.equals(at) && s.time - s.armedAt < SURE) {
            s.armed = "";
            s.questPick = "";
            return true;
        }
        s.armed = at;
        s.armedAt = s.time;
        return false;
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
        int most = maxScroll(l, rows, s.questList);
        int first = Math.max(0, Math.min(s.scroll, most));
        if (row < first + 1) {
            first = Math.max(0, row - 1); // its heading in sight with it
        }
        while (row >= first + fitting(l, rows, first, s.questList) && first < most) {
            first++;
        }
        s.scroll = first;
    }

    public static void draw(UiCanvas c, LogbookView.Layout l, List<Line> lines, LogbookView.State s, String hover, double time) {
        int[] list = l.list();
        int x0 = list[0];
        int x1 = list[1] - 6;
        for (int i = 0; i < LISTS.length; i++) {
            DeckUi.tab(c, listTab(c, l, i), LISTS[i], s.questList == i, ("qlist:" + i).equals(hover));
        }
        QuestDef.Category[] kinds = QuestDef.Category.values();
        for (int i = 0; s.questList == MILESTONES && i <= kinds.length; i++) {
            int[] b = kind(l, i);
            DeckUi.card(c, b, s.questFilter == i - 1, ("qfilter:" + (i - 1)).equals(hover));
            c.text((i == 0 ? com.hexhaki.piece.chat.Glyph.STAR : symbol(kinds[i - 1])).toString(), (b[0] + b[2] - 9) / 2, b[1] + 4, 0xFFFFFFFF, false);
        }
        // the list
        List<Row> rows = rows(lines, s);
        int y = top(l, s.questList);
        Line p = event(s) ? null : picked(lines, s);
        int most = maxScroll(l, rows, s.questList);
        int first = Math.max(0, Math.min(s.scroll, most));
        int shown = fitting(l, rows, first, s.questList);
        for (int i = first; i < first + shown; i++) {
            Row r = rows.get(i);
            if (!r.note().isEmpty()) {
                c.wrap(r.note(), x0 + 2, y + 1, x1 - x0 - 4, DeckUi.DIM, 10, 2);
            } else if (r.line() == null) {
                String right = beside(lines, r.heading(), s.questList);
                DeckUi.label(c, r.heading(), x0, y + 3, right.isEmpty() ? x1 : x1 - c.width(right) - 5);
                c.text(right, x1 - c.width(right), y + 3, DeckUi.FAINT, false);
            } else if (r.line().id().equals(EVENT)) {
                eventRow(c, x0, x1, y, EventInfo.latest, EVENT.equals(s.questPick), ("quest:" + EVENT).equals(hover));
            } else {
                card(c, x0, x1, y, r.line(), r.line() == p, hover, tracked(lines) < TRACKED);
            }
            y += r.height();
        }
        DeckUi.scrollbar(c, list[1] - 3, top(l, s.questList), foot(l), shown, rows.size(), first, most);
        strip(c, l, hover);
        int[] d = l.detail();
        if (event(s)) {
            eventDetail(c, l, d, l.top(), EventInfo.latest);
        } else if (p != null && p.quest() != null) {
            detail(c, l, lines, p, d, s, hover);
        }
    }

    /** The way to the nearest quest board: its town, how far, and the button that leads there. */
    private static void strip(UiCanvas c, LogbookView.Layout l, String hover) {
        int[] b = boardStrip(l);
        DeckUi.well(c, b);
        c.text(com.hexhaki.piece.chat.Glyph.SCROLL.toString(), b[0] + 5, b[1] + 8, 0xFFFFFFFF, false);
        if (near.name().isEmpty()) {
            c.text(c.fit("No quest board near here", b[2] - b[0] - 22), b[0] + 17, b[1] + 8, DeckUi.FAINT, false);
            return;
        }
        int[] go = lead(l);
        int room = go[0] - b[0] - 20;
        String far = away(near.x(), near.z());
        c.text(c.fit(near.name(), room), b[0] + 17, b[1] + 3, DeckUi.TEXT, false);
        c.text(c.fit(c.width("Quest board, " + far) <= room ? "Quest board, " + far : far, room), b[0] + 17, b[1] + 13, DeckUi.FAINT, false);
        DeckUi.button(c, go, led() ? "Stop" : "Lead me", false, true, "qboard".equals(hover));
    }

    /** The picture a quest is known by on a soft square: its item, or a training's symbol. */
    static void picture(UiCanvas c, QuestDef q, int x, int y, int box, boolean dim) {
        com.hexhaki.piece.chat.Glyph g = com.hexhaki.piece.quest.Hints.glyph(q);
        if (g != null) {
            DeckUi.badge(c, g, x, y, box, Math.max(1, (box - 2) / 10), dim ? 0x4A4F57 : q.category().colour & 0xFFFFFF);
            return;
        }
        int rgb = dim ? 0x3A424E : q.category().colour;
        DeckUi.round(c, x, y, x + box, y + box, 2, 0xFF000000 | (rgb >> 2 & 0x3F3F3F) + 0x0A0E14);
        DeckUi.outline(c, x, y, x + box, y + box, 2, 0xFF000000 | (rgb >> 1 & 0x7F7F7F) + 0x101418);
        int size = (box - 4) / 16 * 16;
        c.item(com.hexhaki.piece.quest.Hints.icon(q), x + (box - size) / 2, y + (box - size) / 2, size);
    }

    /** How much a quest asks, in stars of five. */
    static int stars(UiCanvas c, int stars, int x, int y, float r, int lit, int dark) {
        for (int i = 0; i < 5; i++) {
            star(c, x + r + i * (2.0F * r + 1.5F), y + r, r, i < stars ? lit : dark);
        }
        return x + Math.round(5.0F * (2.0F * r + 1.5F));
    }

    /** A star of five points: five points of a kite about its middle. */
    static void star(UiCanvas c, float cx, float cy, float r, int argb) {
        float in = r * 0.45F;
        float[] xs = new float[4];
        float[] ys = new float[4];
        for (int k = 0; k < 5; k++) {
            for (int j = 0; j < 3; j++) {
                double turn = Math.PI * (2 * k + j - 1) / 5.0;
                float far = j == 1 ? r : in;
                xs[j] = cx + (float) Math.sin(turn) * far;
                ys[j] = cy - (float) Math.cos(turn) * far;
            }
            xs[3] = cx;
            ys[3] = cy;
            c.polygon(xs.clone(), ys.clone(), argb);
        }
    }

    /** A quest's card: its picture, its title, how far it is (or what shuts it) with a bar, and its pin, padlock or tick. */
    static void card(UiCanvas c, int x0, int x1, int y, Line ln, boolean picked, String hover, boolean room) {
        QuestDef q = ln.quest();
        boolean over = ("quest:" + ln.id()).equals(hover);
        boolean shut = !ln.open() && !ln.done() && !ln.ready();
        int[] b = {x0, y, x1, y + ROW_H - 3};
        DeckUi.card(c, b, picked, over);
        picture(c, q, x0 + 3, y + 3, 20, shut);
        int tx = x0 + 28;
        if (!active(ln)) {
            int w = x1 - tx - (shut ? 44 : 16);
            c.text(c.fit(q.title(), w), tx, y + 5, shut ? DeckUi.DIM : DeckUi.TEXT, false);
            c.text(c.fit(ln.done() ? "Done" : why(ln, false), w), tx, y + 15, ln.done() ? DeckUi.GREEN : ln.ready() ? DeckUi.BRASS : 0xFFC08C6A, false);
            if (shut) {
                chained(c, x1 - 22, (b[1] + b[3]) / 2.0F, 18.0F, (b[3] - b[1]) / 2.0F - 4.0F, over);
            } else if (ln.done()) {
                tick(c, x1 - 9, y + 13, DeckUi.GREEN);
            } else {
                c.text(com.hexhaki.piece.chat.Glyph.SCROLL.toString(), x1 - 14, y + 9, 0xFFFFFFFF, false);
            }
            return;
        }
        String pct = Math.round(ln.share() * 100) + "%";
        int right = x1 - 20;
        c.text(c.fit(q.title(), right - tx), tx, y + 4, DeckUi.TEXT, false);
        c.text(c.fit(progress(ln), right - tx - c.width(pct) - 5), tx, y + 13, DeckUi.FAINT, false);
        c.text(pct, right - c.width(pct), y + 13, DeckUi.DIM, false);
        DeckUi.bar(c, tx, y + 21, right, y + 24, ln.share(), q.category().colour, LogbookView.darker(q.category().colour));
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

    /** The quest picked: its picture, name and stars, its words, a training's path, what it asks and where, what it pays, its buttons. */
    static void detail(UiCanvas c, LogbookView.Layout l, List<Line> lines, Line p, int[] d, LogbookView.State s, String hover) {
        QuestDef q = p.quest();
        int w = d[1] - d[0];
        int y = l.top();
        boolean on = active(p);
        boolean shut = !p.open() && !p.done() && !p.ready();
        String status = p.done() ? "DONE" : shut ? "LOCKED" : p.ready() ? "AT A BOARD" : p.tracked() ? "ON SCREEN" : carried(p) || q.kind().board ? "IN HAND" : "";
        int sc = p.done() ? DeckUi.GREEN : shut ? DeckUi.RED : p.tracked() || p.ready() ? DeckUi.BRASS : DeckUi.SEA;
        int sw = status.isEmpty() ? 0 : c.width(status) + 8;
        if (sw > 0) {
            DeckUi.outline(c, d[1] - sw, y + 1, d[1], y + 13, 1, sc);
            c.text(status, d[1] - sw + 4, y + 3, sc, false);
        }
        boolean roomy = l.bottom() - l.top() > 200;
        int box = roomy ? 38 : 22;
        picture(c, q, d[0], y, box, shut);
        int tx = d[0] + box + 7;
        float big = roomy && c.width(q.title()) * 1.5F <= d[1] - tx - sw - 6 ? 1.5F : 1.0F;
        c.bigText(c.fit(q.title(), (int) ((d[1] - tx - sw - 6) / big)), tx, y + (roomy ? 5 : 2), DeckUi.TEXT, false, big);
        int ty = y + (roomy ? 23 : 12);
        int after = stars(c, q.stars(), tx, ty, roomy ? 4.0F : 3.5F, DeckUi.BRASS, 0xFF2B3646) + 5;
        String tag = q.kind().display + "  \u00b7  " + q.category().display + (roomy && q.level() > 1 ? "  \u00b7  level " + q.level() : "");
        int room = d[1] - after - (roomy ? 0 : sw + 3);
        c.text(c.width(tag) <= room ? tag : q.kind().display, after, ty,
            DeckUi.FAINT, false);
        y += box + 6;
        int limit = l.bottom() - (on || p.ready() ? 21 : p.done() ? 14 : 2);
        y = c.wrap(q.about(), d[0], y, w, DeckUi.DIM, 10, roomy ? 3 : 2) + 5;
        if (q.kind() == QuestDef.Kind.PROGRESSION && y + 26 <= limit) {
            y = path(c, lines, q, d, y) + 6;
        }
        if (shut && y + 30 <= limit) {
            // the lock: a well bound in chains, the padlock, and what opens it
            int[] lock = {d[0], y, d[1], y + 30};
            DeckUi.well(c, lock);
            chained(c, lock[0] + 16, lock[1] + 15, 11.0F, 10.0F, false);
            c.text("How it opens", lock[0] + 34, lock[1] + 5, DeckUi.RED, false);
            c.wrap(why(p, true), lock[0] + 34, lock[1] + 14, w - 38, DeckUi.TEXT, 9, 2);
            y += 36;
        }
        for (int k = 0; k < q.objectives().size() && y + 16 <= limit; k++) {
            QuestDef.Objective o = q.objectives().get(k);
            int n = p.done() ? o.count() : k < p.counts().length ? Math.min(p.counts()[k], o.count()) : 0;
            String fraction = String.format(java.util.Locale.ROOT, "%,d / %,d", n, o.count());
            boolean met = n >= o.count();
            c.text(c.fit(o.label(), w - c.width(fraction) - 6), d[0], y, on || p.done() ? DeckUi.TEXT : DeckUi.DIM, false);
            c.text(fraction, d[1] - c.width(fraction), y, met ? DeckUi.GREEN : on ? DeckUi.BRASS_LIGHT : DeckUi.FAINT, false);
            DeckUi.bar(c, d[0], y + 10, d[1], y + 15, Math.min(1.0, n / (double) Math.max(1, o.count())), q.category().colour,
                LogbookView.darker(q.category().colour));
            y += 20;
        }
        if (y + 31 <= limit) {
            DeckUi.label(c, "Reward", d[0], y, d[1]);
            y = reward(c, q, level, d[0], y + 12, w, false) + 5;
        }
        if (!p.done() && y + 22 <= limit) {
            DeckUi.label(c, "Where", d[0], y, d[1]);
            y += 12;
            for (int k = 0; k < q.objectives().size() && y + 10 <= limit; k++) {
                y = c.wrap(com.hexhaki.piece.quest.Hints.where(q.objectives().get(k)), d[0], y, w, DeckUi.DIM, 10, Math.min(3, (limit - y) / 10)) + 2;
            }
        }
        if (on) {
            int[] b = track(l);
            int used = tracked(lines);
            boolean can = p.tracked() || used < TRACKED;
            String id = (p.tracked() ? "quntrack:" : "qtrack:") + p.id();
            DeckUi.button(c, b, p.tracked() ? "Off the screen" : can ? "Pin to screen" : "Screen full", !p.tracked(), can, id.equals(hover));
            String left = used + " of " + TRACKED + " pinned";
            if (carried(p)) {
                DeckUi.button(c, drop(l), armed(s, p) ? "Sure?" : "Give up", false, true, ("qdrop:" + p.id()).equals(hover));
            }
            int from = carried(p) ? drop(l)[2] + 6 : d[0];
            if (from + c.width(left) + 6 < b[0]) {
                c.text(left, from, b[1] + 5, DeckUi.FAINT, false);
            }
        } else if (p.ready()) {
            DeckUi.button(c, track(l), near.name().isEmpty() ? "No board near" : led() ? "Stop leading" : "Lead me there", true, !near.name().isEmpty(), "qboard".equals(hover));
        } else if (p.done()) {
            c.text(c.fit("Done, and its reward paid.", w), d[0], l.bottom() - 10, DeckUi.GREEN, false);
        }
    }

    /** A training's path: its stages as rings on a line, the done ticked, the one read lit, the power at its end; the y under it. */
    private static int path(UiCanvas c, List<Line> lines, QuestDef q, int[] d, int y) {
        String of = com.hexhaki.piece.quest.Hints.power(q);
        List<Line> stages = new ArrayList<>();
        for (Line l : lines) {
            if (l.quest() != null && com.hexhaki.piece.quest.Hints.power(l.quest()).equals(of)) {
                stages.add(l);
            }
        }
        int cy = y + 10;
        int gap = 30;
        for (int i = 0; i < stages.size(); i++) {
            Line at = stages.get(i);
            int cx = d[0] + 9 + i * gap;
            boolean here = at.id().equals(q.id());
            c.fill(cx + 8, cy - 1, cx + gap - 8, cy + 1, at.done() ? DeckUi.GREEN : DeckUi.RULE);
            PirateUi.circle(c, cx, cy, here ? 9.0F : 7.5F, here ? DeckUi.BRASS : at.done() ? DeckUi.GREEN : 0xFF3A4656);
            PirateUi.circle(c, cx, cy, here ? 7.5F : 6.5F, DeckUi.WELL);
            if (at.done()) {
                tick(c, cx, cy, DeckUi.GREEN);
            } else {
                String n = String.valueOf(i + 1);
                c.text(n, cx - c.width(n) / 2 + 1, cy - 4, here ? DeckUi.BRASS_LIGHT : active(at) || at.ready() ? DeckUi.TEXT : DeckUi.FAINT, false);
            }
        }
        int tx = d[0] + stages.size() * gap;
        boolean won = !stages.isEmpty() && stages.get(stages.size() - 1).done();
        c.text(c.fit(power(of), d[1] - tx), tx, cy - 4, won ? DeckUi.GREEN : DeckUi.TEXT, false);
        return y + 20;
    }

    /** What {@code q} pays at {@code level}, a small tile for each part, as many to a line as fit {@code w}; the y under them. {@code sheet}: on paper. */
    static int reward(UiCanvas c, QuestDef q, int level, int x, int y, int w, boolean sheet) {
        QuestDef.Reward r = q.reward();
        List<String[]> parts = new ArrayList<>();
        long xp = com.hexhaki.piece.quest.Dailies.xp(q, level);
        if (xp > 0) {
            parts.add(new String[] {"minecraft:experience_bottle", String.format(java.util.Locale.ROOT, "%,d XP", xp)});
        }
        if (r.hexes() > 0) {
            parts.add(new String[] {"hexhaki:hexes", com.hexhaki.piece.hexes.HexRules.say(r.hexes())});
        }
        for (String item : r.items()) {
            int cut = item.lastIndexOf(' ');
            parts.add(new String[] {item.substring(0, cut), item.substring(cut + 1) + " " + QuestDef.Reward.pretty(item.substring(0, cut))});
        }
        if (!r.title().isEmpty()) {
            parts.add(new String[] {"", "\"" + r.title() + "\""});
        }
        if (!q.unlocks().isEmpty()) {
            parts.add(new String[] {"", power(q.unlocks())});
        }
        int at = x;
        for (String[] part : parts) {
            int icon = part[0].isEmpty() ? 13 : 20;
            int wide = icon + c.width(part[1]) + 5;
            if (at > x && at + wide > x + w) {
                at = x;
                y += 18;
            }
            if (sheet) {
                c.fill(at, y, at + wide, y + 16, 0x18603818);
            } else {
                DeckUi.well(c, new int[] {at, y, at + wide, y + 16});
            }
            if (part[0].isEmpty()) {
                star(c, at + 6.5F, y + 8.0F, 4.0F, sheet ? 0xFF9A6A20 : DeckUi.BRASS);
            } else {
                c.item(part[0], at + 2, y, 16);
            }
            c.text(c.fit(part[1], w - icon - 4), at + icon, y + 4, sheet ? PirateUi.INK : DeckUi.TEXT, false);
            at += wide + 3;
        }
        return y + 16;
    }

    /** A sample: a level 26 player with work in hand, a training under way, and a life behind them. */
    public static List<Line> sample() {
        List<Line> out = new ArrayList<>();
        java.util.Set<String> hand = java.util.Set.of("daily_marines_six", "daily_old_chest", "fq_raid", "fq_dust");
        for (QuestDef q : QuestBook.all()) {
            boolean board = com.hexhaki.piece.quest.Board.carried(q);
            if (board && !hand.contains(q.id())) {
                continue; // a player is told of what they carry alone
            }
            int[] n = new int[q.objectives().size()];
            boolean training = q.kind() == QuestDef.Kind.PROGRESSION;
            boolean done = q.id().equals("lt_first_ship") || q.id().equals("rf_first_friend") || q.id().equals("lt_foes_100") || q.id().equals("pq_armament_1");
            boolean open = training ? q.id().equals("pq_armament_2") : q.requires().isEmpty() || q.requires().equals("lt_first_ship");
            for (int k = 0; k < n.length; k++) {
                int all = q.objectives().get(k).count();
                n[k] = done ? all : open ? Math.abs(q.id().hashCode() / 7 % Math.max(1, all)) : 0;
            }
            out.add(new Line(q.id(), n, done, open && !done, q.id().equals("fq_raid") || q.id().equals("lt_foods_50") || q.id().equals("daily_old_chest"),
                q.id().equals("pq_observation_1")));
        }
        return out;
    }
}
