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

import com.hexhaki.piece.chat.Glyph;
import com.hexhaki.piece.quest.Board;
import com.hexhaki.piece.quest.Hints;
import com.hexhaki.piece.quest.QuestDef;
import java.util.ArrayList;
import java.util.List;

/**
 * A town's quest board as its reader sees it (pure; client/BoardScreen): planks between two posts, the town's name over them, and the
 * papers nailed there under three signs, jobs, contracts and training. Each paper shows its picture, its name, its stars and what it pays,
 * and a stamp once it is taken or done. The one picked is read on the sheet beside them, with the button that takes it.
 */
public final class BoardView {
    public static final int JOBS = 0;
    public static final int CONTRACTS = 1;
    public static final int TRAINING = 2;
    static final String[] SIGNS = {"Jobs", "Contracts", "Training"};
    static final QuestDef.Kind[] KINDS = {QuestDef.Kind.DAILY, QuestDef.Kind.FACTION, QuestDef.Kind.PROGRESSION};

    /** What the server told (network/S2CBoard) and when (ms). */
    public record Told(String town, List<Board.Paper> papers, int carried, long dayLeft, long weekLeft, int level, long at) {
    }

    /** The screen's own state: the sign turned to, the paper picked, a press on Give up and when (seconds). */
    public static final class State {
        public int sign;
        public String pick = "";
        public String armed = "";
        public double armedAt = -10.0;
        public double time;
    }

    /** Its place: the whole board, the planks with the papers, and the sheet that is read. */
    public record Layout(int x0, int y0, int x1, int y1) {
        public static Layout of(int width, int height) {
            int w = Math.max(200, Math.min(600, width - 12));
            int h = Math.max(150, Math.min(330, height - 10));
            int x = (width - w) / 2;
            int y = (height - h) / 2;
            return new Layout(x, y, x + w, y + h);
        }

        boolean roomy() {
            return this.x1 - this.x0 >= 500 && this.y1 - this.y0 >= 270;
        }

        int head() {
            return this.y0 + (this.roomy() ? 44 : 34);
        }

        /** The planks the papers hang on. */
        int[] planks() {
            return new int[] {this.x0 + 14, this.head(), this.x0 + 14 + (this.x1 - this.x0 - 28) * 61 / 100, this.y1 - 20};
        }

        /** The sheet. */
        int[] sheet() {
            return new int[] {this.planks()[2] + 12, this.head() + 1, this.x1 - 18, this.y1 - 21};
        }

        int[] close() {
            return new int[] {this.x1 - 29, this.y0 + 7, this.x1 - 18, this.y0 + 18};
        }

        /** A sign's place, from the right of the head. */
        public int[] sign(int i) {
            int wide = this.roomy() ? 78 : 68;
            int x = this.close()[0] - 8 - (SIGNS.length - i) * (wide + 3);
            return new int[] {x, this.y0 + (this.roomy() ? 14 : 8), x + wide, this.head() - 5};
        }

        /** Paper {@code i} of {@code n}. */
        public int[] paper(int i, int n) {
            int cols = n > 6 ? 4 : 3;
            int rows = 2;
            int[] p = this.planks();
            int w = (p[2] - p[0] - 8) / cols;
            int h = (p[3] - p[1] - 4) / rows;
            int x = p[0] + 6 + i % cols * w;
            int y = p[1] + 4 + i / cols * h + (i * 5 + 2) % 4;
            return new int[] {x, y, x + w - 6, y + h - 8};
        }

        /** The sheet's button (take, give up). */
        public int[] take() {
            int[] s = this.sheet();
            return new int[] {s[0] + 10, s[3] - 24, s[2] - 10, s[3] - 7};
        }
    }

    private BoardView() {
    }

    /** The papers under sign {@code sign}, as they hang. */
    public static List<Board.Paper> papers(Told told, int sign) {
        List<Board.Paper> out = new ArrayList<>();
        for (Board.Paper p : told.papers()) {
            if (p.quest() != null && p.quest().kind() == KINDS[sign] && out.size() < 8) {
                out.add(p);
            }
        }
        return out;
    }

    /** The paper read on the sheet: the one picked, else the first that can be taken, else the first. */
    public static Board.Paper picked(Told told, State s) {
        List<Board.Paper> papers = papers(told, s.sign);
        Board.Paper first = null;
        for (Board.Paper p : papers) {
            if (p.id().equals(s.pick)) {
                return p;
            }
            first = first == null || first.state() != Board.State.FREE && p.state() == Board.State.FREE ? p : first;
        }
        return first;
    }

    /** Whether there is room to carry {@code p}. */
    static boolean room(Told told, Board.Paper p) {
        return !Board.carried(p.quest()) || told.carried() < Board.CARRY;
    }

    static boolean armed(State s, Board.Paper p) {
        return s.armed.equals(p.id()) && s.time - s.armedAt < QuestsView.SURE;
    }

    /** "close", "sign:N", "paper:ID", "take:ID", "drop:ID" or null. */
    public static String at(int width, int height, Told told, State s, double x, double y) {
        Layout l = Layout.of(width, height);
        if (LogbookView.inside(l.close(), x, y)) {
            return "close";
        }
        for (int i = 0; i < SIGNS.length; i++) {
            if (LogbookView.inside(l.sign(i), x, y)) {
                return "sign:" + i;
            }
        }
        List<Board.Paper> papers = papers(told, s.sign);
        for (int i = 0; i < papers.size(); i++) {
            if (LogbookView.inside(l.paper(i, papers.size()), x, y)) {
                return "paper:" + papers.get(i).id();
            }
        }
        Board.Paper p = picked(told, s);
        if (p != null && LogbookView.inside(l.take(), x, y)) {
            if (p.state() == Board.State.FREE && room(told, p)) {
                return "take:" + p.id();
            }
            if (p.state() == Board.State.TAKEN && Board.carried(p.quest())) {
                return "drop:" + p.id();
            }
        }
        return null;
    }

    /** The arrow keys: the next paper ({@code by} 1) or the one before (-1). */
    public static void step(Told told, State s, int by) {
        List<Board.Paper> papers = papers(told, s.sign);
        Board.Paper p = picked(told, s);
        if (p != null) {
            s.pick = papers.get(Math.floorMod(papers.indexOf(p) + by, papers.size())).id();
        }
    }

    public static void draw(UiCanvas c, int width, int height, Told told, State s, String hover, long now) {
        Layout l = Layout.of(width, height);
        c.gradient(0, 0, width, height, 0x90080A0E, 0xB0080A0E);
        frame(c, l);
        // the head: the town's name, the signs
        int nx = l.x0() + 24;
        int signs = l.sign(0)[0] - 8;
        float big = l.roomy() ? c.width(told.town()) * 2.0F <= signs - nx ? 2.0F : 1.5F : c.width(told.town()) * 1.5F <= signs - nx ? 1.5F : 1.0F;
        c.bigText(c.fit(told.town(), (int) ((signs - nx) / big)), nx, l.y0() + (l.roomy() ? 11 : 8), 0xFFF6DFA6, true, big);
        c.text("QUEST BOARD", nx, l.y0() + (l.roomy() ? 30 : 21), 0xFFB08F5C, false);
        for (int i = 0; i < SIGNS.length; i++) {
            sign(c, l.sign(i), SIGNS[i], open(told, i), s.sign == i, ("sign:" + i).equals(hover));
        }
        DeckUi.closeButton(c, l.close(), "close".equals(hover));
        // the papers
        List<Board.Paper> papers = papers(told, s.sign);
        Board.Paper read = picked(told, s);
        for (int i = 0; i < papers.size(); i++) {
            Board.Paper p = papers.get(i);
            paper(c, l.paper(i, papers.size()), p, told.level(), p == read, ("paper:" + p.id()).equals(hover), i);
        }
        int[] planks = l.planks();
        if (papers.isEmpty()) {
            c.wrap(s.sign == TRAINING ? "No training of your level hangs here now. The Quests page of the log (P) shows when the next one opens."
                : "Nothing hangs here for you now.", planks[0] + 16, planks[1] + 20, planks[2] - planks[0] - 32, 0xFFE8D3A4, 11, 4);
        }
        // the foot: when new ones come, and how many are carried
        long gone = Math.max(0L, now - told.at()) / 1000L;
        String next = s.sign == JOBS ? "New jobs in " + QuestsView.longClock(Math.max(0L, told.dayLeft() / 20L - gone))
            : s.sign == CONTRACTS ? "New contracts in " + QuestsView.longClock(Math.max(0L, told.weekLeft() / 20L - gone)) : "On the board of every town";
        c.text(next, planks[0] + 6, l.y1() - 14, 0xFFD9BC86, false);
        String carry = "You carry " + told.carried() + " of " + Board.CARRY + " jobs and contracts";
        c.text(carry, l.x1() - 20 - c.width(carry), l.y1() - 14, told.carried() >= Board.CARRY ? 0xFFF0A070 : 0xFFD9BC86, false);
        if (read != null) {
            sheet(c, l, told, read, s, hover);
        }
    }

    /** How many papers under a sign can be taken. */
    private static int open(Told told, int sign) {
        int n = 0;
        for (Board.Paper p : papers(told, sign)) {
            n += p.state() == Board.State.FREE ? 1 : 0;
        }
        return n;
    }

    /** The board itself: two posts, dark boards for the head and the foot, planks with their grain and nails between. */
    private static void frame(UiCanvas c, Layout l) {
        c.fill(l.x0() + 5, l.y0() + 6, l.x1() + 3, l.y1() + 6, 0x60000000);
        c.gradient(l.x0() + 6, l.y0() + 2, l.x1() - 6, l.head(), 0xFF46301C, 0xFF38260F + 0x000006);
        c.gradient(l.x0() + 6, l.y1() - 20, l.x1() - 6, l.y1() - 2, 0xFF3A2715, 0xFF2C1D10);
        int top = l.head() - 2;
        int foot = l.y1() - 19;
        int tall = l.roomy() ? 24 : 18;
        for (int y = top, row = 0; y < foot; y += tall, row++) {
            int y1 = Math.min(foot, y + tall);
            int tone = new int[] {0xFF7A5230, 0xFF714A2B, 0xFF805836, 0xFF6C4627}[row * 7 % 4];
            c.gradient(l.x0() + 6, y, l.x1() - 6, y1, tone + 0x080604, tone - 0x080604);
            c.fill(l.x0() + 6, y, l.x1() - 6, y + 1, 0x30FFE0B0);
            c.fill(l.x0() + 6, y1 - 1, l.x1() - 6, y1, 0x60200F04);
            for (int k = 0; k < 9; k++) { // the grain
                int gx = l.x0() + 14 + Math.floorMod(row * 97 + k * 71 + k * k * 13, Math.max(1, l.x1() - l.x0() - 80));
                int gy = y + 3 + Math.floorMod(row * 5 + k * 7, Math.max(1, tall - 6));
                if (gy < y1 - 2) {
                    c.fill(gx, gy, gx + 16 + k * 5 % 28, gy + 1, 0x24200F04);
                }
            }
            int joint = l.x0() + 60 + Math.floorMod(row * 149, Math.max(1, l.x1() - l.x0() - 120));
            c.fill(joint, y, joint + 1, y1, 0x70200F04);
            c.fill(joint - 4, y + tall / 2, joint - 2, y + tall / 2 + 2, 0xFF2A1A0E);
            c.fill(joint + 3, y + tall / 2, joint + 5, y + tall / 2 + 2, 0xFF2A1A0E);
        }
        c.gradient(l.x0() + 6, top, l.x1() - 6, top + 7, 0x70100804, 0x00100804);
        for (int side = 0; side < 2; side++) {
            int x = side == 0 ? l.x0() : l.x1() - 12;
            c.fill(x, l.y0(), x + 12, l.y1(), 0xFF3A2614);
            c.fill(x + 1, l.y0(), x + 4, l.y1(), 0xFF543A22);
            c.fill(x + 9, l.y0(), x + 12, l.y1(), 0xFF2A1A0C);
            for (int y : new int[] {l.y0() + 5, l.head() - 8, l.y1() - 11}) {
                c.fill(x + 4, y, x + 8, y + 4, 0xFF1C1512);
                c.fill(x + 4, y, x + 7, y + 1, 0xFF7C746A);
            }
        }
        c.fill(l.x0() - 2, l.y0() - 2, l.x1() + 2, l.y0() + 2, 0xFF2A1A0C);
        c.fill(l.x0() - 2, l.y0() - 2, l.x1() + 2, l.y0() - 1, 0xFF6A4A2C);
        c.fill(l.x0() + 12, l.head() - 3, l.x1() - 12, l.head() - 2, 0xFF1E1208);
        c.fill(l.x0() + 12, l.y1() - 19, l.x1() - 12, l.y1() - 18, 0xFF1E1208);
    }

    /** A sign that hangs from the head on two short chains: its name, and how many papers under it can be taken. */
    private static void sign(UiCanvas c, int[] b, String name, int open, boolean on, boolean over) {
        for (int x : new int[] {b[0] + 7, b[2] - 8}) {
            c.fill(x, b[1] - 6, x + 1, b[1], 0xFF8F8A83);
        }
        c.fill(b[0] + 1, b[1] + 2, b[2] + 2, b[3] + 2, 0x60000000);
        c.gradient(b[0], b[1], b[2], b[3], on ? 0xFFE9C878 : over ? 0xFF9A6C3E : 0xFF80552F, on ? 0xFFC99A45 : over ? 0xFF7E5530 : 0xFF684322);
        PirateUi.border(c, b[0], b[1], b[2], b[3], on ? 0xFFFFE9B4 : 0xFF3A2614);
        int y = (b[1] + b[3]) / 2 - 4;
        String n = open > 0 ? String.valueOf(open) : "";
        int w = c.width(name) + (n.isEmpty() ? 0 : c.width(n) + 9);
        int x = (b[0] + b[2] - w) / 2;
        c.text(name, x, y, on ? 0xFF2A1A0C : 0xFFF4E2C0, false);
        if (!n.isEmpty()) {
            int nx = x + c.width(name) + 4;
            DeckUi.round(c, nx, y - 2, nx + c.width(n) + 5, y + 9, 2, on ? 0xFF6A3A18 : 0xFF3A2614);
            c.text(n, nx + 3, y, 0xFFFFE9B0, false);
        }
    }

    /** A paper on its nail. */
    private static void paper(UiCanvas c, int[] b, Board.Paper p, int level, boolean read, boolean over, int i) {
        QuestDef q = p.quest();
        boolean gone = p.state() == Board.State.DONE || p.state() == Board.State.SHUT;
        int up = over && !read ? 1 : 0;
        int y0 = b[1] - up;
        int y1 = b[3] - up;
        c.fill(b[0] + 2, b[1] + 3, b[2] + 2 + up, b[3] + 3, 0x60000000);
        int sheet = new int[] {0xFFEBDCB6, 0xFFE6D4A8, 0xFFF0E4C4, 0xFFE9D8AE}[i % 4];
        c.gradient(b[0], y0, b[2], y1, gone ? 0xFFC9B892 : sheet, gone ? 0xFFB4A27C : sheet - 0x10101A);
        c.fill(b[0], y0, b[2], y0 + 3, q.category().colour);
        PirateUi.border(c, b[0], y0, b[2], y1, read ? 0xFFFFE9B4 : over ? 0xFFF6DFA6 : 0xFF9A7E50);
        if (read) {
            PirateUi.border(c, b[0] - 1, y0 - 1, b[2] + 1, y1 + 1, 0xFFDDB257);
        }
        // a corner that curls
        PirateUi.triangle(c, b[2] - 1, y1 - 9, b[2] - 1, y1 - 1, b[2] - 9, y1 - 1, 0xFF8E6A3E);
        PirateUi.triangle(c, b[2] - 9, y1 - 1, b[2] - 9, y1 - 9, b[2] - 1, y1 - 9, 0xFFF9EFD4);
        int cx = (b[0] + b[2]) / 2;
        int h = y1 - y0;
        int w = b[2] - b[0] - 8;
        int size = h >= 100 ? 32 : 16;
        int y = y0 + (h >= 100 ? 10 : 7);
        Glyph g = Hints.glyph(q);
        if (g != null) {
            DeckUi.badge(c, g, cx - (size + 2) / 2, y - 1, size + 2, size / 16, q.category().colour & 0xFFFFFF);
        } else {
            c.item(Hints.icon(q), cx - size / 2, y, size);
        }
        y += size + (h >= 100 ? 6 : 3);
        List<String> lines = lines(c, q.title(), w, 2);
        for (String line : lines) {
            c.centered(line, cx, y, 0xFF35261A, false);
            y += 9;
        }
        int foot = y1 - 12;
        if (h >= 66) {
            long pay = q.reward().hexes();
            String sum = com.hexhaki.piece.hexes.HexRules.say(pay);
            c.centered(c.fit(sum, w), cx, foot, 0xFF7A4A14, false);
            foot -= 11;
        }
        float r = 3.5F;
        if (foot >= y - 1) {
            QuestsView.stars(c, q.stars(), Math.round(cx - 2.5F * (2 * r + 1.5F)), foot, r, 0xFFB87A1C, 0xFFCDB98C);
        }
        nail(c, cx, y0 + 1);
        String stamp = p.state() == Board.State.TAKEN ? "IN HAND" : p.state() == Board.State.DONE ? "DONE" : p.state() == Board.State.SHUT ? "WANTED" : "";
        if (!stamp.isEmpty()) {
            stamp(c, cx, y0 + h * 63 / 100, stamp, p.state() == Board.State.TAKEN ? 0xFF1F5A8C : p.state() == Board.State.DONE ? 0xFF3C7A3C : 0xFFA02A1E,
                Math.min(1.5F, w / (float) (c.width(stamp) + 10)));
        }
    }

    /** {@code text} in lines no wider than {@code w}, {@code most} at the most. */
    static List<String> lines(UiCanvas c, String text, int w, int most) {
        List<String> out = new ArrayList<>();
        String line = "";
        for (String word : text.split(" ")) {
            String more = line.isEmpty() ? word : line + " " + word;
            if (!line.isEmpty() && c.width(more) > w && out.size() < most - 1) {
                out.add(line);
                line = word;
            } else {
                line = more;
            }
        }
        out.add(line);
        out.replaceAll(t -> c.fit(t, w));
        return out;
    }

    private static void nail(UiCanvas c, int x, int y) {
        PirateUi.circle(c, x + 1, y + 2, 3.2F, 0x60000000);
        PirateUi.circle(c, x, y, 3.0F, 0xFF4A4540);
        PirateUi.circle(c, x - 0.7F, y - 0.7F, 1.6F, 0xFFB8B0A4);
    }

    /** A word stamped across a paper, a little askew. */
    private static void stamp(UiCanvas c, int cx, int cy, String word, int argb, float factor) {
        int w = c.width(word) + 8;
        c.push();
        c.translate(cx, cy);
        c.rotate(-9.0F);
        c.scale(Math.max(0.7F, factor));
        c.fill(-w / 2, -7, w / 2, 7, 0xD0F4EACB);
        PirateUi.border(c, -w / 2, -7, w / 2, 7, argb);
        PirateUi.border(c, -w / 2 + 1, -6, w / 2 - 1, 6, argb & 0xFFFFFF | 0x70000000);
        c.text(word, -c.width(word) / 2, -4, argb, false);
        c.pop();
    }

    /** The paper read: all its words, what it asks, where, what it pays, and the button. */
    private static void sheet(UiCanvas c, Layout l, Told told, Board.Paper p, State s, String hover) {
        QuestDef q = p.quest();
        int[] b = l.sheet();
        c.fill(b[0] + 3, b[1] + 4, b[2] + 3, b[3] + 4, 0x60000000);
        c.gradient(b[0], b[1], b[2], b[3], 0xFFF3E8CB, 0xFFE4D3A8);
        c.gradient(b[0], b[1], b[2], b[1] + 12, 0x28603818, 0x00603818);
        c.gradient(b[0], b[3] - 16, b[2], b[3], 0x00603818, 0x38603818);
        PirateUi.border(c, b[0], b[1], b[2], b[3], 0xFF9A7E50);
        nail(c, b[0] + 6, b[1] + 6);
        nail(c, b[2] - 7, b[1] + 6);
        int x = b[0] + 10;
        int w = b[2] - 10 - x;
        int cx = (b[0] + b[2]) / 2;
        int limit = l.take()[1] - 4;
        boolean roomy = l.roomy();
        int y = b[1] + (roomy ? 12 : 6);
        float big = roomy && c.width(q.title()) * 1.5F <= w ? 1.5F : 1.0F;
        if (big > 1.0F) {
            c.bigCentered(q.title(), cx, y, 0xFF2E1D10, false, big);
            y += 15;
        } else {
            for (String line : lines(c, q.title(), w - 10, 2)) {
                c.centered(line, cx, y, 0xFF2E1D10, false);
                y += 9;
            }
        }
        String tag = q.kind().display + (roomy ? "  \u00b7  " + q.category().display : "");
        int sw = 5 * 9 + 5;
        int tx = cx - (sw + c.width(tag)) / 2;
        QuestsView.stars(c, q.stars(), tx, y + 1, 3.5F, 0xFFB87A1C, 0xFFCDB98C);
        c.text(tag, tx + sw, y + 1, 0xFF7A6242, false);
        y += roomy ? 14 : 11;
        c.fill(x, y, x + w, y + 1, 0x50603818);
        y += roomy ? 6 : 3;
        y = c.wrap(q.about(), x, y, w, 0xFF4A3826, 10, roomy ? 4 : 3) + (roomy ? 5 : 2);
        for (int k = 0; k < q.objectives().size() && y + 10 <= limit; k++) {
            QuestDef.Objective o = q.objectives().get(k);
            String n = String.format(java.util.Locale.ROOT, "%,d", o.count());
            PirateUi.circle(c, x + 3, y + 4, 2.4F, q.category().colour);
            c.text(c.fit(o.label(), w - c.width(n) - 12), x + 9, y, 0xFF2E1D10, false);
            c.text(n, x + w - c.width(n), y, 0xFF8A2A14, false);
            y += 11;
        }
        y += roomy ? 3 : 1;
        if (y + 16 <= limit) {
            y = QuestsView.reward(c, q, told.level(), x, y, w, true) + 4;
        }
        for (int k = 0; k < q.objectives().size() && y + 18 <= limit; k++) {
            y = c.wrap(Hints.where(q.objectives().get(k)), x, y, w, 0xFF7A6242, 9, Math.min(4, (limit - y) / 9)) + 2;
        }
        // the button
        int[] t = l.take();
        String word;
        boolean can = false;
        switch (p.state()) {
            case FREE -> {
                can = room(told, p);
                word = can ? "Take it" : "You carry " + Board.CARRY + " already";
            }
            case TAKEN -> {
                can = Board.carried(q);
                word = !can ? "In hand" : armed(s, p) ? "Sure? What you did is lost" : "Give up";
            }
            case DONE -> word = "Done. Come back " + (q.kind() == QuestDef.Kind.DAILY ? "tomorrow" : "next week");
            default -> word = "Not while you are wanted";
        }
        PirateUi.ropeButton(c, t[0], t[1], t[2], t[3], c.fit(word, t[2] - t[0] - 8), hover != null && (hover.startsWith("take:") || hover.startsWith("drop:")), can);
    }

    /** A sample: a board with a paper of every state. */
    public static Told sample() {
        com.hexhaki.piece.quest.Dailies.Who who = new com.hexhaki.piece.quest.Dailies.Who(130, "PIRATE", true, true, false, true, true, true, true);
        List<Board.Paper> papers = new ArrayList<>();
        papers.add(new Board.Paper("pq_ryou_1", Board.State.FREE));
        papers.add(new Board.Paper("pq_future_sight_2", Board.State.TAKEN));
        papers.add(new Board.Paper("pq_conqueror_1", Board.State.FREE));
        int i = 0;
        for (String id : Board.contracts(-7L, 1L, who)) {
            papers.add(new Board.Paper(id, i++ == 1 ? Board.State.TAKEN : i == 4 ? Board.State.SHUT : Board.State.FREE));
        }
        i = 0;
        for (String id : Board.jobs(-7L, 9L, who)) {
            papers.add(new Board.Paper(id, i == 3 ? Board.State.DONE : i == 1 ? Board.State.TAKEN : Board.State.FREE));
            i++;
        }
        return new Told("Coral Hollow", papers, 2, 15_400L, 95_400L, 130, System.currentTimeMillis());
    }
}
