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

import com.hexhaki.piece.Faction;
import com.hexhaki.piece.Gender;
import com.hexhaki.piece.chat.Glyph;
import com.hexhaki.piece.PieceProfile;
import com.hexhaki.piece.PieceRules;
import com.hexhaki.piece.style.FightingStyle;
import java.util.ArrayList;
import java.util.List;

/**
 * The Captain's Log, the P menu (pure: drawn on a {@link UiCanvas}, previewed by tools/preview/UiPreview), in the deck theme
 * ({@link DeckUi}) the shipyard shares: one navy glass panel over the dimmed world. Its header carries the player's flag, name, level,
 * side and title, and their bounty; under it the text tabs, each with its count,
 * open; along the foot what a click does now and the page's buttons.
 * <ul>
 *   <li>Masteries ({@link MasteriesView}): the level, the skill points and the four masteries; nothing picked, the player at a
 *       glance.</li>
 *   <li>Haki ({@link HakiView}): the three Haki, each with its points and its stages, in chains until its quests are done.</li>
 *   <li>Fruit ({@link FruitView}): the Devil Fruit eaten, each of its moves opened with skill points, and the quick slots.</li>
 *   <li>Quests ({@link QuestsView}): the quests open, in chains or done, each tracked on the HUD from its own row.</li>
 *   <li>Legend ({@link LegendView}): the titles, the auras, the head effects, the jewels and the Dread.</li>
 *   <li>Abilities ({@link AbilitiesPage}): every power that is not the fruit's, and the blades.</li>
 *   <li>Crew ({@link CrewView}).</li>
 *   <li>Family ({@link FamilyView}): where everybody of the player's is, called to them or sent home from here.</li>
 *   <li>Bank ({@link BankView}): the Hexes carried and kept, and the last that came and went.</li>
 * </ul>
 * A list page is a scrolling list of sections on the left and the picked line in detail on the right, the nine quick slots under it
 * (click one, or press its key, to put the picked ability there).
 */
public final class LogbookView {
    public static final String[] TABS = {"Masteries", "Haki", "Fruit", "Quests", "Legend", "Abilities", "Crew", "Family", "Bank", "Map"};
    /** The tabs' words where the full ones have no room. */
    static final String[] SHORT = {"Stats", "Haki", "Fruit", "Quests", "Legend", "Powers", "Crew", "Family", "Bank", "Map"};
    /** The first page: the Masteries ({@link MasteriesView}). */
    public static final int OVERVIEW = 0;
    /** The three Haki ({@link HakiView}). */
    public static final int HAKI = 1;
    /** The Devil Fruit and its moves ({@link FruitView}). */
    public static final int FRUIT = 2;
    /** The quests ({@link QuestsView}). */
    public static final int QUESTS = 3;
    /** The titles, the auras, the head effects, the jewels and the Dread ({@link LegendView}). */
    public static final int LEGEND = 4;
    /** Every power that is not the fruit's ({@link AbilitiesPage}). */
    public static final int ABILITIES = 5;
    /** The crew ({@link CrewView}). */
    public static final int CREW = 6;
    /** The player's family, and where each of them is ({@link FamilyView}). */
    public static final int FAMILY = 7;
    /** The purse and the bank ({@link BankView}). */
    public static final int BANK = 8;
    /** The chart of every island anyone has found ({@link ChartView}). */
    public static final int MAP = 9;
    static final int HEADING_H = 24;
    static final int ROW_H = 13;
    /** The header's height, the tabs' line's, the most a tab is wider than its word. */
    static final int HEAD = 31;
    static final int TABS_H = 15;
    static final int TAB_SPARE = 14;
    /** Each tab's symbol. */
    static final Glyph[] TAB_GLYPHS = {Glyph.STAR, Glyph.HAKI, Glyph.FRUIT, Glyph.SCROLL, Glyph.CROWN, Glyph.SWORDS, Glyph.FLAG, Glyph.HOUSE, Glyph.BANK,
        Glyph.MAP};
    /**
     * One line of a list: a move, a technique or an upgrade. {@code key}: its key cap ("G", "Ctrl+R", "M1", "-"); {@code info}: how it
     * is used ("tap or hold", "3.0s recharge"); {@code lock}: what it still needs (shown while not {@code open}); {@code ability}: the
     * quick-slot ability it is (-1: not bindable); {@code upgrade}: the upgrade it buys (-1: none), with its rank, top rank and cost.
     */
    public record Entry(String name, String key, String info, String description, boolean open, String lock, int ability, int upgrade,
                        int rank, int maxRank, int cost) {
        public static Entry of(String name, String key, String info, String description, boolean open, String lock) {
            return new Entry(name, key, info, description, open, lock, -1, -1, 0, 0, 0);
        }

        public Entry bindable(int id) {
            return new Entry(this.name, this.key, this.info, this.description, this.open, this.lock, id, this.upgrade, this.rank,
                this.maxRank, this.cost);
        }

        public static Entry upgrade(String name, String description, int index, int rank, int maxRank, int cost) {
            return new Entry(name, rank >= maxRank ? "MAX" : rank + "/" + maxRank, rank >= maxRank ? "Rank " + rank + "/" + maxRank + ": maxed"
                : "Rank " + rank + "/" + maxRank + ", the next costs " + cost + (cost == 1 ? " point" : " points"),
                description, true, "", -1, index, rank, maxRank, cost);
        }
    }

    /** A heading over entries (a Haki path, a fruit, its upgrades): its status, a bar, and what it says when picked. */
    public record Section(String title, String status, int colour, float progress, List<String> about, List<Entry> entries) {
    }

    /** One row of a list page: section {@code section}'s heading ({@code entry} -1) or its entry. */
    public record Row(int section, int entry) {
        public boolean heading() {
            return this.entry < 0;
        }
    }

    /**
     * What the log shows: the player and their profile, their fruit's name; the Abilities page's list; the nine quick slots (their keys,
     * what each holds, its ability id or -1); the crew; the level and its points; the quests; the Haki and Fruit pages' own.
     */
    public record Data(String name, PieceProfile profile, String fruit, List<Section> powers, String[] slotKeys, String[] slotNames,
                       int[] slotAbilities, CrewView.Data crew, double crewAge, MasteriesView.Progress progress,
                       List<QuestsView.Line> quests, HakiView.Data haki, FruitView.Data shop) {
        public List<Section> page(int tab) {
            return tab == ABILITIES ? this.powers : List.of();
        }
    }

    /** The screen's own state: the page, the first row shown, the picked row, the slot that just took an ability. */
    public static final class State {
        public int tab;
        public int scroll;
        public int picked;
        public int flashed = -1;
        public double flashedAt = -10;
        // 5.5.5: the Crew page's: the name being typed (founding, or the captain renaming), the line picked ("m:" a member's UUID,
        // "c:" a player to invite), the press standing armed ("Sure?") and since when, the menu's seconds, whether a key was its own
        public String typed = "";
        public boolean renaming;
        public String crewPick = "";
        /** The Family page's: the one picked (their UUID). */
        public String familyPick = "";
        public String armed = "";
        public double armedAt = -10;
        // the Haki page's: the attribute points just went into (its ordinal) and when; the Fruit page's: the move picked (its id, or
        // "up:" and an upgrade's place), the move just opened and when
        public int pulse = -1;
        public double pulseAt = -10;
        public String movePick = "";
        public String burst = "";
        public double burstAt = -10;
        public double time;
        public boolean keyTaken;
        // the Quests page's: the quest picked (its id), the kind filter (-1 all, else a category's ordinal) and the list shown
        // (QuestsView.HAND, TRAINING or MILESTONES)
        public String questPick = "";
        public int questFilter = -1;
        public int questList;
        /** The Legend page's: the list shown (LegendView.TITLES, AURAS, CRESTS, JEWELS, DREAD) and each one's line picked (-1: what is worn or set). */
        public int legendList;
        public final int[] legendPick = {-1, -1, -1, -1, -1};
        /** The Bank page's: which amount is picked (BankView.AMOUNTS; the last: all of it). */
        public int amount = BankView.AMOUNTS.length - 1;
        /** The Map page's: the spot in its middle (NaN: the player's own), blocks to a pixel, the island picked (null: none). */
        public double chartX = Double.NaN;
        public double chartZ = Double.NaN;
        public double chartScale = ChartView.USUAL;
        public Long chartPick;
        /** The player's mark picked there (its number), or the place of the old world (island/Marks.find); the name being typed for that mark. */
        public Integer markPick;
        public String placePick;
        public boolean naming;
        public String markTyped = "";
        /** Whether the album of those places is open over the chart, and which kind is picked in it. */
        public boolean finds;
        public com.hexhaki.piece.ruin.Find findPick;

        public State(int tab) {
            this.tab = tab;
            this.picked = tab == OVERVIEW ? -1 : 0; // the Masteries open on the player at a glance
        }
    }

    /**
     * The log's place on the screen: one panel nearly as wide as the screen (at most 700 by 400), centred. Its parts: the header, the
     * tabs, the guide line (left out on a short screen), the body ({@link #top} to {@link #bottom}) in a list column and a detail
     * column, and the foot.
     */
    public record Layout(int width, int height, int x0, int y0, int x1, int y1) {
        public static Layout of(int width, int height) {
            int w = Math.max(200, Math.min(700, width - (width >= 560 ? 28 : 10)));
            int h = Math.max(160, Math.min(400, height - (height >= 300 ? 24 : 8)));
            int x0 = (width - w) / 2;
            int y0 = (height - h) / 2;
            return new Layout(width, height, x0, y0, x0 + w, y0 + h);
        }

        /** The Map page's: nearly the whole screen. */
        public static Layout wide(int width, int height) {
            return new Layout(width, height, 4, 4, width - 4, height - 4);
        }

        /** The place of page {@code tab}. */
        public static Layout of(int width, int height, int tab) {
            return tab == MAP ? wide(width, height) : of(width, height);
        }

        /** How the tabs are written here: their symbols and full words (0), their symbols and short ones (1), the short words alone (2). */
        int written() {
            int room = this.x1 - this.x0 - 14;
            return all(0) <= room ? 0 : all(1) <= room ? 1 : 2;
        }

        private static int all(int written) {
            int sum = 0;
            for (int i = 0; i < TABS.length; i++) {
                sum += need(written, i);
            }
            return sum;
        }

        /** The room tab {@code index} takes: its word, its symbol, the air about them and the gap after it. */
        private static int need(int written, int index) {
            return wordWidth(written == 0 ? TABS[index] : SHORT[index]) + (written < 2 ? 13 : 0) + 12;
        }

        /** Each tab as wide as its word asks, what room is left shared among them. */
        public int[] tab(int index) {
            int written = this.written();
            int spare = Math.min(TAB_SPARE, Math.floorDiv(this.x1 - this.x0 - 14 - all(written), TABS.length));
            int x = this.x0 + 8;
            for (int i = 0; i < index; i++) {
                x += need(written, i) + spare;
            }
            int y = this.y0 + HEAD + 1;
            return new int[] {x, y, x + need(written, index) + spare - 4, y + TABS_H};
        }

        /** The close button, top right. */
        public int[] close() {
            return new int[] {this.x1 - 17, this.y0 + 6, this.x1 - 6, this.y0 + 17};
        }

        public int top() {
            return this.y0 + HEAD + TABS_H + 8;
        }

        public int bottom() {
            return this.y1 - 25;
        }

        /** The list column {x0, x1} and the detail column {x0, x1}. */
        public int[] list() {
            return new int[] {this.x0 + 10, this.x0 + 10 + (this.x1 - this.x0 - 20) * 44 / 100};
        }

        public int[] detail() {
            return new int[] {this.list()[1] + 12, this.x1 - 10};
        }

        /** The quick slots' grid under the detail: {x0, y0, x1, y1}. */
        public int[] slots() {
            int[] d = this.detail();
            return new int[] {d[0], this.bottom() - 3 * 15 - 12, d[1], this.bottom()};
        }

        public int[] slot(int index) {
            int[] s = this.slots();
            int w = (s[2] - s[0] + 3) / 3;
            int x = s[0] + index % 3 * w;
            int y = s[1] + 14 + index / 3 * 15;
            return new int[] {x, y, x + w - 3, y + 13};
        }
    }

    private LogbookView() {
    }

    /** About how wide {@code word} is in the game's own font, where there is no canvas to ask. */
    static int wordWidth(String word) {
        int w = 0;
        for (int i = 0; i < word.length(); i++) {
            w += switch (word.charAt(i)) {
                case 'i' -> 2;
                case 'l' -> 3;
                case 't' -> 4;
                case 'f', 'k' -> 5;
                default -> 6;
            };
        }
        return w;
    }

    static boolean inside(int[] box, double x, double y) {
        return x >= box[0] && x < box[2] && y >= box[1] && y < box[3];
    }

    /** The rows of a list page, sections and their entries in order. */
    public static List<Row> rows(List<Section> page) {
        List<Row> rows = new ArrayList<>();
        for (int s = 0; s < page.size(); s++) {
            rows.add(new Row(s, -1));
            for (int e = 0; e < page.get(s).entries().size(); e++) {
                rows.add(new Row(s, e));
            }
        }
        return rows;
    }

    static int height(Row row) {
        return row.heading() ? HEADING_H : ROW_H;
    }

    /** How many rows from {@code first} fit the list. */
    static int fitting(Layout l, List<Row> rows, int first) {
        int room = l.bottom() - l.top();
        int n = 0;
        for (int i = first; i < rows.size(); i++) {
            room -= height(rows.get(i));
            if (room < 0) {
                break;
            }
            n++;
        }
        return n;
    }

    /** The largest first row that still fills the list (scrolling stops there). */
    public static int maxScroll(Layout l, List<Row> rows) {
        int room = l.bottom() - l.top();
        int first = rows.size();
        while (first > 0 && room - height(rows.get(first - 1)) >= 0) {
            room -= height(rows.get(first - 1));
            first--;
        }
        return first;
    }

    /** The entry a row is, or null for a heading. */
    public static Entry entry(List<Section> page, Row row) {
        return row == null || row.heading() ? null : page.get(row.section()).entries().get(row.entry());
    }

    /** The picked row's entry, or null (a heading, nothing picked). */
    public static Entry pickedEntry(Data data, State state) {
        List<Section> page = data.page(state.tab);
        List<Row> rows = rows(page);
        return state.picked >= 0 && state.picked < rows.size() ? entry(page, rows.get(state.picked)) : null;
    }

    /** Scrolls so the picked row is in sight. */
    public static void reveal(Layout l, List<Row> rows, State state) {
        if (state.picked < state.scroll) {
            state.scroll = state.picked;
        }
        while (state.scroll < state.picked && state.picked >= state.scroll + fitting(l, rows, state.scroll)) {
            state.scroll++;
        }
        state.scroll = Math.max(0, Math.min(maxScroll(l, rows), state.scroll));
    }

    /** The picked entry's ability when it can go on a quick slot now (open and bindable), else -1. */
    public static int bindable(Data data, State state) {
        if (state.tab == FRUIT) {
            return FruitView.bindable(data.shop(), state);
        }
        List<Section> page = data.page(state.tab);
        List<Row> rows = rows(page);
        if (state.picked < 0 || state.picked >= rows.size()) {
            return -1;
        }
        Entry e = entry(page, rows.get(state.picked));
        return e != null && e.open() && e.ability() >= 0 ? e.ability() : -1;
    }

    /** Whether a page has anything for the quick slots (then the grid is drawn). */
    static boolean slotted(List<Section> page) {
        for (Section s : page) {
            for (Entry e : s.entries()) {
                if (e.ability() >= 0) {
                    return true;
                }
            }
        }
        return false;
    }

    /** The buttons along the foot for a page: {id, label}, right to left (the log closes by its X, or Escape). */
    static String[][] buttons(Data data, int tab) {
        List<String[]> out = new ArrayList<>();
        if (tab == CREW) {
            out.addAll(CrewView.buttons(data.crew()));
        }
        if (tab == FAMILY) {
            out.addAll(FamilyView.buttons(FamilyView.latest));
        }
        if (tab == OVERVIEW && data.progress().free() > 1) {
            out.add(new String[] {"spread", "Spread evenly"});
        }
        if (tab == HAKI && data.progress().free() > 1) {
            out.add(new String[] {"spread:1", "Spread evenly"});
        }
        if (tab == FRUIT ? FruitView.slotted(data.shop()) : slotted(data.page(tab))) {
            out.add(new String[] {"reset", "Reset Slots"});
        }
        if (tab == FRUIT && data.shop().upgradePoints() >= 0) {
            out.add(new String[] {"respec", "Reset Upgrades"});
        }
        return out.toArray(new String[0][]);
    }

    static int[] button(UiCanvas c, Layout l, String[][] buttons, int index) {
        int right = l.x1 - 10;
        for (int i = 0; i < index; i++) {
            right -= c.width(buttons[i][1]) + 20 + 5;
        }
        return new int[] {right - c.width(buttons[index][1]) - 20, l.y1 - 20, right, l.y1 - 6};
    }

    /** The key caps' width on a page: the widest key, 30 to 58 pixels. */
    static int capWidth(UiCanvas c, List<Section> page) {
        int w = 30;
        for (Section s : page) {
            for (Entry e : s.entries()) {
                w = Math.max(w, c.width(e.key()) + 6);
            }
        }
        return Math.min(58, w);
    }

    /** "tab:N", "row:N" (a row of the page, counted from the first), "slot:N", "reset", "respec", "spread", "close", what the page open names, or null. */
    public static String at(UiCanvas c, Layout l, Data data, State state, double x, double y) {
        if (inside(l.close(), x, y)) {
            return "close";
        }
        for (int i = 0; i < TABS.length; i++) {
            if (inside(l.tab(i), x, y)) {
                return "tab:" + i;
            }
        }
        String[][] buttons = buttons(data, state.tab);
        for (int i = 0; i < buttons.length; i++) {
            if (inside(button(c, l, buttons, i), x, y)) {
                return buttons[i][0];
            }
        }
        if (state.tab == OVERVIEW) {
            return MasteriesView.at(l, data.progress(), state, x, y);
        }
        if (state.tab == HAKI) {
            return HakiView.at(l, data.progress(), x, y);
        }
        if (state.tab == FRUIT) {
            return FruitView.at(l, data.shop(), state, x, y);
        }
        if (state.tab == QUESTS) {
            return QuestsView.at(c, l, data.quests(), state, x, y);
        }
        if (state.tab == LEGEND) {
            return LegendView.at(l, state, x, y);
        }
        if (state.tab == CREW) {
            return CrewView.at(c, l, data.crew(), state, x, y, data.crewAge());
        }
        if (state.tab == FAMILY) {
            return FamilyView.at(c, l, FamilyView.latest, state, x, y);
        }
        if (state.tab == BANK) {
            return BankView.at(l, x, y);
        }
        if (state.tab == MAP) {
            return state.finds ? FindsView.at(l, state, x, y) : ChartView.at(c, l, state, x, y);
        }
        List<Section> page = data.page(state.tab);
        List<Row> rows = rows(page);
        int[] list = l.list();
        int top = l.top();
        int shown = fitting(l, rows, state.scroll);
        for (int i = state.scroll; i < state.scroll + shown; i++) {
            int h = height(rows.get(i));
            if (x >= list[0] && x < list[1] - 4 && y >= top && y < top + h) {
                return "row:" + i;
            }
            top += h;
        }
        if (slotted(page)) {
            for (int i = 0; i < 9; i++) {
                if (inside(l.slot(i), x, y)) {
                    return "slot:" + i;
                }
            }
        }
        return null;
    }

    public static void draw(UiCanvas c, Layout l, Data data, State state, String hover, double time) {
        state.time = time;
        DeckUi.scrim(c, 0, 0, l.width, l.height);
        DeckUi.panel(c, l.x0, l.y0, l.x1, l.y1);
        header(c, l, data, time);
        for (int i = 0; i < TABS.length; i++) {
            int[] box = l.tab(i);
            String word = l.written() == 2 ? SHORT[i] : TAB_GLYPHS[i] + " " + (l.written() == 0 ? TABS[i] : SHORT[i]);
            tab(c, box, word, badge(data, i), state.tab == i, ("tab:" + i).equals(hover), i == OVERVIEW || i == FRUIT || i == CREW);
        }
        DeckUi.rule(c, l.x0 + 1, l.y0 + HEAD + TABS_H + 1, l.x1 - 1);
        if (state.tab == OVERVIEW) {
            MasteriesView.draw(c, l, data, state, hover, time);
        } else if (state.tab == HAKI) {
            HakiView.draw(c, l, data, state, hover, time);
        } else if (state.tab == FRUIT) {
            FruitView.draw(c, l, data, state, hover, time);
        } else if (state.tab == QUESTS) {
            QuestsView.side = data.profile().faction().choice() ? data.profile().faction().name() : "";
            QuestsView.draw(c, l, data.quests(), state, hover, time);
        } else if (state.tab == LEGEND) {
            LegendView.draw(c, l, data, state, hover, time);
        } else if (state.tab == CREW) {
            CrewView.draw(c, l, data.crew(), state, hover, time, data.crewAge());
        } else if (state.tab == FAMILY) {
            FamilyView.draw(c, l, FamilyView.latest, state, hover);
        } else if (state.tab == BANK) {
            BankView.draw(c, l, state, hover);
        } else if (state.tab == MAP) {
            if (state.finds) {
                FindsView.draw(c, l, state, hover);
            } else {
                ChartView.draw(c, l, state, hover, time);
            }
        } else {
            page(c, l, data, state, hover, time);
        }
        DeckUi.closeButton(c, l.close(), "close".equals(hover));
        // the foot: what a click does now on the left, the page's buttons on the right
        String[][] buttons = buttons(data, state.tab);
        int leftmost = l.x1 - 10;
        for (int i = 0; i < buttons.length; i++) {
            int[] b = button(c, l, buttons, i);
            boolean over = buttons[i][0].equals(hover);
            if (CrewView.armed(state, buttons[i][0])) {
                c.fill(b[0], b[1], b[2], b[3], over ? 0xFF4A1C1C : 0xFF3A1618);
                DeckUi.border(c, b[0], b[1], b[2], b[3], DeckUi.RED);
                c.centered("Sure?", (b[0] + b[2]) / 2, b[1] + 4, DeckUi.RED, false);
            } else {
                DeckUi.button(c, b, buttons[i][1], false, true, over);
            }
            leftmost = b[0];
        }
        String hint = hint(data, state, hover);
        if (!hint.isEmpty()) {
            c.text(c.fit(hint, leftmost - l.x0 - 20), l.x0 + 10, l.y1 - 16, DeckUi.FAINT, false);
        }
    }

    /** The header: the player's flag, their name large, their level, side and title under it, their bounty on the right. */
    static void header(UiCanvas c, Layout l, Data data, double time) {
        PieceProfile p = data.profile();
        DeckUi.header(c, l.x0, l.y0, l.x1, l.y0 + HEAD);
        int fx = l.x0 + 10;
        int fy = l.y0 + 7;
        c.fill(fx - 1, fy - 1, fx + 27, fy + 18, DeckUi.WELL);
        if (p.faction().choice()) {
            PirateUi.jollyRoger(c, fx, fy, 26, 17, 0.0);
        } else {
            c.fill(fx, fy, fx + 26, fy + 17, 0xFF1A2330);
            c.centered("?", fx + 13, fy + 5, DeckUi.FAINT, false);
        }
        String worth = PieceRules.berries(p.renown());
        String worthLabel = "BOUNTY";
        // what the next poster adds to it, and when: a bounty never rises out of nowhere
        long waiting = com.hexhaki.piece.wanted.MyPoster.waiting;
        int days = com.hexhaki.piece.wanted.MyPoster.days;
        String more = waiting <= 0L || !p.faction().choice() ? "" : "+" + com.hexhaki.piece.career.CareerRules.brief(waiting) + (days > 1 ? " in " + days + " days" : days == 1 ? " tomorrow" : " soon");
        int worthW = Math.max(c.width(worth), c.width(worthLabel) + (more.isEmpty() ? 0 : c.width(more) + 6));
        int right = l.x1 - 24;
        int nx = fx + 34;
        int room = right - worthW - 12 - nx;
        c.bigText(c.fit(data.name(), (int) (room / 1.5F)), nx, l.y0 + 6, DeckUi.TEXT, true, 1.5F);
        String level = "Level " + data.progress().level();
        String side = p.faction().choice() ? p.faction().display() : "No flag yet";
        String sub = level + "  \u00b7  " + side + (p.faction().choice() ? "  \u00b7  " + p.title() : "");
        c.text(c.fit(sub, room), nx, l.y0 + 20, DeckUi.DIM, false);
        if (!QuestsView.title.isEmpty() && c.width(sub) + 12 < room) {
            String worn = "\"" + QuestsView.title + "\"";
            c.text(c.fit(worn, room - c.width(sub) - 10), nx + c.width(sub) + 10, l.y0 + 20, DeckUi.BRASS, false);
        }
        c.text(worthLabel, right - c.width(worthLabel), l.y0 + 7, DeckUi.BRASS_DARK, false);
        if (!more.isEmpty()) {
            c.text(more, right - c.width(worthLabel) - 6 - c.width(more), l.y0 + 7, DeckUi.DIM, false);
        }
        c.text(worth, right - c.width(worth), l.y0 + 18, DeckUi.BRASS_LIGHT, false);
    }

    /** What a tab's badge counts: only what waits for the player. Points to spend, moves to open, crews that ask for them ("" none). */
    static String badge(Data data, int tab) {
        int n = tab == OVERVIEW ? data.progress().free() : tab == CREW && !data.crew().in() ? data.crew().invites().size() : 0;
        return tab == FRUIT ? FruitView.badge(data.shop()) : n > 0 ? String.valueOf(n) : "";
    }

    /** A tab with its badge after its word; {@code loud}: the badge in brass (points waiting to be spent). */
    static void tab(UiCanvas c, int[] b, String text, String badge, boolean open, boolean hover, boolean loud) {
        int colour = open ? DeckUi.BRASS_LIGHT : hover ? DeckUi.TEXT : DeckUi.DIM;
        DeckUi.pill(c, b, open, hover);
        int bw = badge.isEmpty() ? 0 : c.width(badge) + 7;
        boolean dot = false;
        if (c.width(text) + bw > b[2] - b[0] - 4) {
            if (c.width(text) <= b[2] - b[0] - 1) {
                dot = loud && bw > 0; // no room for its count: its word, and a brass dot when points wait
                bw = 0;
            } else {
                text = text.substring(0, 1); // no room for its word: its symbol
                bw = c.width(text) + bw > b[2] - b[0] - 4 ? 0 : bw;
            }
        }
        int x = (b[0] + b[2] - c.width(text) - bw) / 2;
        int ty = b[1] + (b[3] - b[1] - 8) / 2;
        c.text(text, x, ty, colour, false);
        if (dot) {
            DeckUi.round(c, b[2] - 6, b[1] + 1, b[2] - 1, b[1] + 6, 1, DeckUi.BRASS);
        }
        if (bw > 0) {
            int bx = x + c.width(text) + 4;
            DeckUi.round(c, bx, ty - 2, bx + bw - 1, ty + 9, 2, loud ? DeckUi.BRASS : 0xFF2C3D55);
            c.text(badge, bx + 3, ty, loud ? DeckUi.BRASS_INK : open ? DeckUi.BRASS_LIGHT : DeckUi.DIM, false);
        }
    }

    /** The line along the bottom: what the button under the mouse, or a key, does now; nothing while there is nothing to say. */
    static String hint(Data data, State state, String hover) {
        if (state.tab == BANK) {
            return BankView.hint(state, hover);
        }
        if (state.tab == MAP) {
            return state.finds ? FindsView.hint(hover) : ChartView.hint(state, hover);
        }
        if (state.tab == OVERVIEW) {
            return "";
        }
        if (state.tab == LEGEND) {
            return "";
        }
        if (state.tab == CREW) {
            return CrewView.hint(data.crew(), state);
        }
        if (state.tab == FAMILY) {
            return FamilyView.hint(FamilyView.latest);
        }
        if (state.tab == HAKI) {
            return HakiView.hint(data, hover);
        }
        if (state.tab == FRUIT) {
            return FruitView.hint(data, state, hover);
        }
        if (state.tab == QUESTS) {
            return "";
        }
        if (bindable(data, state) >= 0) {
            return "Click a quick slot to put it there";
        }
        return "";
    }

    /** A fact's name (the glance's "Flag", "Title"), dim beside its value. */
    static void label(UiCanvas c, String text, int x, int y) {
        c.text(text, x, y, DeckUi.DIM, false);
    }

    /** A list page: the rows on the left, the picked one on the right, the quick slots under it. */
    static void page(UiCanvas c, Layout l, Data data, State state, String hover, double time) {
        List<Section> page = data.page(state.tab);
        int[] list = l.list();
        int[] detail = l.detail();
        if (page.isEmpty()) {
            c.centered("Nothing here yet.", (l.x0 + l.x1) / 2, l.top() + 30, DeckUi.DIM, false);
            return;
        }
        List<Row> rows = rows(page);
        int shown = fitting(l, rows, state.scroll);
        int capW = capWidth(c, page);
        int y = l.top();
        for (int i = state.scroll; i < state.scroll + shown; i++) {
            Row row = rows.get(i);
            Section section = page.get(row.section());
            boolean picked = i == state.picked;
            boolean over = ("row:" + i).equals(hover);
            if (row.heading()) {
                heading(c, list[0], y, list[1] - 6, section, picked, over);
            } else {
                line(c, list[0], y, list[1] - 6, capW, section.entries().get(row.entry()), picked, over);
            }
            y += height(row);
        }
        DeckUi.scrollbar(c, list[1] - 3, l.top(), l.bottom(), shown, rows.size(), state.scroll, maxScroll(l, rows));
        // the detail
        boolean slots = slotted(page);
        int bottom = slots ? l.slots()[1] - 5 : l.bottom();
        DeckUi.card(c, new int[] {detail[0], l.top(), detail[1], bottom}, false, false);
        Row row = state.picked >= 0 && state.picked < rows.size() ? rows.get(state.picked) : rows.get(0);
        Section section = page.get(row.section());
        if (row.heading()) {
            sectionDetail(c, detail[0] + 7, l.top() + 6, detail[1] - 7, bottom - 4, section);
        } else {
            entryDetail(c, detail[0] + 7, l.top() + 6, detail[1] - 7, bottom - 4, section.entries().get(row.entry()), section, data);
        }
        if (slots) {
            slots(c, l, data, state, hover, time);
        }
    }

    /** A section's heading: its colour's edge, its title and status, a bar under them. */
    static void heading(UiCanvas c, int x0, int y, int x1, Section s, boolean picked, boolean over) {
        DeckUi.card(c, new int[] {x0, y + 1, x1, y + HEADING_H - 2}, picked, over);
        c.fill(x0 + 1, y + 2, x0 + 3, y + HEADING_H - 3, s.colour() | 0xFF000000);
        c.text(c.fit(s.title(), x1 - x0 - 14 - c.width(s.status())), x0 + 7, y + 4, DeckUi.TEXT, false);
        c.text(s.status(), x1 - 4 - c.width(s.status()), y + 4, DeckUi.BRASS_LIGHT, false);
        DeckUi.bar(c, x0 + 7, y + 14, x1 - 4, y + 19, s.progress(), s.colour() | 0xFF000000, darker(s.colour()));
    }

    /** {@code argb} two thirds as bright (a bar's lower shade). */
    static int darker(int argb) {
        int r = (argb >> 16 & 0xFF) * 2 / 3;
        int g = (argb >> 8 & 0xFF) * 2 / 3;
        int b = (argb & 0xFF) * 2 / 3;
        return 0xFF000000 | r << 16 | g << 8 | b;
    }

    /** A move's line: its key cap, its name, a padlock while it is shut. */
    static void line(UiCanvas c, int x0, int y, int x1, int capW, Entry e, boolean picked, boolean over) {
        if (picked || over) {
            c.fill(x0, y, x1, y + ROW_H - 1, picked ? DeckUi.CARD_ON : DeckUi.CARD_HOVER);
        }
        if (picked) {
            c.fill(x0, y, x0 + 1, y + ROW_H - 1, DeckUi.BRASS);
        }
        cap(c, x0 + 4, y + 1, x0 + 4 + capW, y + ROW_H - 2, e);
        int nameRight = x1 - 4 - (e.open() ? 0 : 9);
        c.text(c.fit(e.name(), nameRight - x0 - capW - 10), x0 + capW + 10, y + 2, e.open() ? DeckUi.TEXT : DeckUi.FAINT, false);
        if (!e.open()) {
            lock(c, x1 - 9, y + 2);
        }
    }

    /** A key cap: brass for a quick power, slate for any other open move, green when maxed, faint while shut. */
    static void cap(UiCanvas c, int x0, int y0, int x1, int y1, Entry e) {
        boolean maxed = e.upgrade() >= 0 && e.rank() >= e.maxRank();
        int back = !e.open() ? 0xFF1A222D : maxed ? 0xFF2E5A3A : e.ability() >= 0 ? DeckUi.BRASS : 0xFF2A384A;
        int ink = !e.open() ? DeckUi.FAINT : e.ability() >= 0 && !maxed ? DeckUi.BRASS_INK : DeckUi.TEXT;
        c.fill(x0, y0, x1, y1, back);
        c.centered(c.fit(e.key(), x1 - x0 - 4), (x0 + x1) / 2, y0 + (y1 - y0 - 8) / 2 + 1, ink, false);
    }

    /** A small padlock: the shackle and the body. */
    static void lock(UiCanvas c, int x, int y) {
        c.fill(x + 1, y, x + 5, y + 1, 0xFF8E8A84);
        c.fill(x + 1, y, x + 2, y + 4, 0xFF8E8A84);
        c.fill(x + 4, y, x + 5, y + 4, 0xFF8E8A84);
        c.fill(x, y + 3, x + 6, y + 8, 0xFFC9962E);
        c.fill(x + 2, y + 5, x + 4, y + 6, 0xFF3A2208);
    }

    static void sectionDetail(UiCanvas c, int x0, int y, int x1, int bottom, Section s) {
        c.fill(x0 - 2, y - 1, x0, y + 9, s.colour() | 0xFF000000);
        c.text(c.fit(s.title(), x1 - x0 - 4), x0 + 3, y, DeckUi.TEXT, false);
        y += 12;
        c.text(c.fit(s.status(), x1 - x0), x0, y, DeckUi.BRASS_LIGHT, false);
        y += 11;
        DeckUi.bar(c, x0, y, x1, y + 5, s.progress(), s.colour() | 0xFF000000, darker(s.colour()));
        y += 11;
        for (String line : s.about()) {
            int lines = Math.max(1, (bottom - y) / 10);
            if (y + 9 > bottom) {
                break;
            }
            y = c.wrap(line, x0, y, x1 - x0, DeckUi.DIM, 10, Math.min(lines, 4)) + 3;
        }
    }

    static void entryDetail(UiCanvas c, int x0, int y, int x1, int bottom, Entry e, Section s, Data data) {
        int capW = Math.min(64, c.width(e.key()) + 10);
        cap(c, x1 - capW, y - 2, x1, y + 10, e);
        c.bigText(c.fit(e.name(), (int) ((x1 - x0 - capW - 6) / 1.25F)), x0, y - 1, e.open() ? DeckUi.TEXT : DeckUi.DIM, false, 1.25F);
        y += 13;
        c.text(c.fit(s.title(), x1 - x0), x0, y, DeckUi.FAINT, false);
        y += 12;
        if (!e.open()) {
            lock(c, x0, y);
            c.text(c.fit(e.lock().isEmpty() ? "Locked" : e.lock(), x1 - x0 - 10), x0 + 10, y, DeckUi.RED, false);
            y += 12;
        } else if (!e.info().isEmpty()) {
            c.text(c.fit(e.info(), x1 - x0), x0, y, DeckUi.GREEN, false);
            y += 12;
        }
        if (e.ability() >= 0) {
            String on = "";
            for (int i = 0; i < 9; i++) {
                if (data.slotAbilities()[i] == e.ability()) {
                    on = on.isEmpty() ? data.slotKeys()[i] : on + ", " + data.slotKeys()[i];
                }
            }
            c.text(c.fit(on.isEmpty() ? "Not on a quick slot" : "Quick slot: " + on, x1 - x0), x0, y, on.isEmpty() ? DeckUi.DIM
                : DeckUi.BRASS_LIGHT, false);
            y += 12;
        }
        int lines = Math.max(1, (bottom - y) / 10);
        c.wrap(e.description(), x0, y + 2, x1 - x0, DeckUi.DIM, 10, lines);
    }

    static void slots(UiCanvas c, Layout l, Data data, State state, String hover, double time) {
        int[] box = l.slots();
        int ready = bindable(data, state);
        DeckUi.label(c, "Quick slots", box[0], box[1] + 2, ready >= 0 ? box[2] - c.width("click one to bind") - 8 : box[2]);
        if (ready >= 0) {
            String hint = "click one to bind";
            c.text(hint, box[2] - c.width(hint), box[1] + 2, DeckUi.GREEN, false);
        }
        for (int i = 0; i < 9; i++) {
            slot(c, l.slot(i), i, data, state, hover, ready, time);
        }
    }

    /** One quick slot in its box {@code b}: its key, what it holds, lit when a press would put the ability {@code ready} there. */
    static void slot(UiCanvas c, int[] b, int i, Data data, State state, String hover, int ready, double time) {
        boolean holds = ready >= 0 && data.slotAbilities()[i] == ready;
        boolean flash = state.flashed == i && time - state.flashedAt < 0.6;
        boolean over = ("slot:" + i).equals(hover) && ready >= 0;
        c.fill(b[0], b[1], b[2], b[3], flash ? 0xFF4A3C1C : over ? DeckUi.CARD_HOVER : DeckUi.CARD);
        DeckUi.border(c, b[0], b[1], b[2], b[3], flash || holds ? DeckUi.BRASS : over ? 0xFF33445A : DeckUi.CARD_EDGE);
        int capW = Math.max(12, c.width(data.slotKeys()[i]) + 5);
        c.fill(b[0] + 1, b[1] + 1, b[0] + capW, b[3] - 1, 0xFF0E141C);
        c.centered(data.slotKeys()[i], b[0] + (capW + 1) / 2, b[1] + 3, DeckUi.BRASS_LIGHT, false);
        String name = data.slotNames()[i];
        c.text(c.fit(name.isEmpty() ? "empty" : name, b[2] - b[0] - capW - 6), b[0] + capW + 4, b[1] + 3,
            name.isEmpty() ? DeckUi.FAINT : DeckUi.TEXT, false);
    }

    // --- previews ---

    /** Data for the previews: a pirate with a dragon's fruit, or the Nika fruit. */
    public static Data sample(int tab, boolean nika) {
        int[] mastery = new int[FightingStyle.values().length];
        java.util.Arrays.fill(mastery, 240);
        PieceProfile profile = new PieceProfile(Gender.FEMALE, Faction.PIRATE, FightingStyle.NONE, true,
            mastery, tab % 2 == 0 ? 152_000_000L : 260_000_000L);
        List<Section> powers = new ArrayList<>();
        powers.add(AbilitiesPage.section(new AbilitiesPage.Keys("LMB", "RMB", "N", "M", "Alt"), true, false));
        // 6.7.4: a sample of blades learnt, the first in the hand
        powers.add(AbilitiesPage.blades(List.of(new AbilitiesPage.Blade(com.hexhaki.piece.sword.Katana.CRIMSON_DAWN, 1240),
            new AbilitiesPage.Blade(com.hexhaki.piece.sword.Katana.FROSTGLASS, 3900), new AbilitiesPage.Blade(com.hexhaki.piece.sword.Katana.YORU, 140)),
            nika ? null : com.hexhaki.piece.sword.Katana.CRIMSON_DAWN));
        String[] keys = {"G", "K", "L", "M", "B", "Z", "C", "N", "H"};
        // no blade in this sample's hand, so no WiFi Haki
        String[] names = nika ? new String[] {"King's Awakening", "", "", "", "", "", "", "", ""}
            : new String[] {"Bolo Breath", "Heat Breath", "", "", "King's Awakening", "", "", "", ""};
        int[] abilities = nika ? new int[] {100, -1, -1, -1, -1, -1, -1, -1, -1} : new int[] {0, 1, -1, -1, 100, -1, -1, -1, -1};
        FruitView.Data shop = FruitView.sample(nika);
        return new Data("HexB1t", profile, shop.name(), powers, keys, names, abilities, CrewView.sample(0, true), 0.0, MasteriesView.sample(),
            QuestsView.sample(), HakiView.sample(), shop);
    }
}
