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
import com.hexhaki.piece.hexes.Account;
import com.hexhaki.piece.hexes.HexRules;
import com.hexhaki.piece.hexes.MyHexes;
import java.util.List;

/**
 * The log's Bank page (pure): on the left the Hexes in the bank and in the purse, an amount to pick, and Deposit, Withdraw and a pouch to
 * drop for someone else; on the right the statement, the last that came and went, each with what for and how long ago.
 */
public final class BankView {
    /** The amounts to pick; the last, 0, is all of it. */
    public static final long[] AMOUNTS = {10, 100, 1000, 10_000, 0};
    static final int GOLD = 0xFFFFD862;
    static final int LINE_H = 13;

    private BankView() {
    }

    /** The amount picked, as it is asked of the server (all: more than there can be). */
    public static long amount(LogbookView.State state) {
        long a = AMOUNTS[Math.max(0, Math.min(AMOUNTS.length - 1, state.amount))];
        return a == 0 ? HexRules.MOST : a;
    }

    static boolean low(LogbookView.Layout l) {
        return l.bottom() - l.top() < 164;
    }

    /** The bank's card and the purse's: side by side when the page is low, else one over the other. */
    static int[] card(LogbookView.Layout l, boolean bank) {
        int[] list = l.list();
        int top = l.top();
        if (low(l)) {
            int half = (list[1] - list[0] - 4) / 2;
            int x = bank ? list[0] : list[0] + half + 4;
            return new int[] {x, top, x + half, top + 28};
        }
        return bank ? new int[] {list[0], top, list[1], top + 58} : new int[] {list[0], top + 63, list[1], top + 98};
    }

    static int[] chip(LogbookView.Layout l, int k) {
        int[] list = l.list();
        int y = low(l) ? l.top() + 31 : l.top() + 105;
        int w = (list[1] - list[0] + 3) / AMOUNTS.length;
        return new int[] {list[0] + k * w, y, list[0] + (k + 1) * w - 3, y + 14};
    }

    /** Deposit (0), Withdraw (1), Drop a pouch (2). */
    static int[] press(LogbookView.Layout l, int k) {
        int[] list = l.list();
        int y = chip(l, 0)[3] + (low(l) ? 3 : 6);
        int h = low(l) ? 15 : 18;
        int half = (list[1] - list[0] - 4) / 2;
        if (k == 2) {
            return new int[] {list[0], y + h + 3, list[1], y + h + 3 + (low(l) ? 14 : 16)};
        }
        int x = list[0] + k * (half + 4);
        return new int[] {x, y, x + half, y + h};
    }

    /** "amount:k", "deposit", "withdraw", "hand", or null. */
    public static String at(LogbookView.Layout l, double x, double y) {
        for (int k = 0; k < AMOUNTS.length; k++) {
            if (LogbookView.inside(chip(l, k), x, y)) {
                return "amount:" + k;
            }
        }
        return LogbookView.inside(press(l, 0), x, y) ? "deposit" : LogbookView.inside(press(l, 1), x, y) ? "withdraw"
            : LogbookView.inside(press(l, 2), x, y) ? "hand" : null;
    }

    /** What the button under the mouse does, in the foot. */
    static String hint(LogbookView.State state, String hover) {
        long a = AMOUNTS[Math.max(0, Math.min(AMOUNTS.length - 1, state.amount))];
        String much = a == 0 ? "All of it" : HexRules.say(a);
        return "deposit".equals(hover) ? much + " into the bank" : "withdraw".equals(hover) ? much + " into the purse"
            : "hand".equals(hover) ? much + " in a pouch on the ground, for whoever picks it up" : "Shops take what is in the purse.";
    }

    static void draw(UiCanvas c, LogbookView.Layout l, LogbookView.State state, String hover) {
        long bank = MyHexes.bank;
        long purse = MyHexes.purse;
        boolean low = low(l);
        int[] b = card(l, true);
        DeckUi.card(c, b, false, false);
        int[] p = card(l, false);
        DeckUi.card(c, p, false, false);
        if (low) {
            c.text(Glyph.BANK + " Bank", b[0] + 5, b[1] + 5, DeckUi.DIM, false);
            c.text(c.fit(HexRules.brief(bank), b[2] - b[0] - 10), b[0] + 5, b[1] + 16, GOLD, true);
            c.text(Glyph.CHEST + " Purse", p[0] + 5, p[1] + 5, DeckUi.DIM, false);
            c.text(c.fit(HexRules.brief(purse), p[2] - p[0] - 10), p[0] + 5, p[1] + 16, DeckUi.TEXT, true);
        } else {
            DeckUi.badge(c, Glyph.BANK, b[0] + 8, b[1] + 8, 30, 3, 0xDDB257);
            c.text("In the bank", b[0] + 46, b[1] + 8, DeckUi.DIM, false);
            large(c, bank, b[0] + 46, b[1] + 20, b[2] - 8, GOLD);
            c.text(c.fit("Safe, whatever happens", b[2] - b[0] - 16), b[0] + 8, b[3] - 13, DeckUi.FAINT, false);
            DeckUi.badge(c, Glyph.HEX, p[0] + 8, p[1] + 8, 19, 1, 0xDDB257);
            c.text("In the purse", p[0] + 34, p[1] + 7, DeckUi.DIM, false);
            c.text(c.fit(HexRules.say(purse), p[2] - p[0] - 42), p[0] + 34, p[1] + 19, DeckUi.TEXT, true);
        }
        for (int k = 0; k < AMOUNTS.length; k++) {
            int[] chip = chip(l, k);
            boolean on = state.amount == k;
            boolean over = ("amount:" + k).equals(hover);
            DeckUi.card(c, chip, on, over);
            c.centered(AMOUNTS[k] == 0 ? "All" : AMOUNTS[k] < 1000 ? String.valueOf(AMOUNTS[k]) : AMOUNTS[k] / 1000 + "K",
                (chip[0] + chip[2]) / 2, chip[1] + 3, on ? DeckUi.BRASS_LIGHT : over ? DeckUi.TEXT : DeckUi.DIM, false);
        }
        DeckUi.button(c, press(l, 0), "Deposit", true, purse > 0, "deposit".equals(hover));
        DeckUi.button(c, press(l, 1), "Withdraw", false, bank > 0, "withdraw".equals(hover));
        DeckUi.button(c, press(l, 2), "Drop a pouch", false, purse > 0, "hand".equals(hover));
        statement(c, l);
    }

    /** A sum in large figures, smaller when it would not fit. */
    static void large(UiCanvas c, long amount, int x, int y, int x1, int argb) {
        String s = HexRules.say(amount);
        float f = 2.0F;
        while (f > 1.0F && c.width(s) * f > x1 - x) {
            f -= 0.25F;
        }
        c.bigText(c.width(s) * f > x1 - x ? c.fit(s, x1 - x) : s, x, y + Math.round((2.0F - f) * 4), argb, true, f);
    }

    static void statement(UiCanvas c, LogbookView.Layout l) {
        int[] d = l.detail();
        int y = l.top();
        DeckUi.label(c, "Statement", d[0], y, d[1]);
        y += 13;
        List<Account.Line> lines = MyHexes.lines;
        if (lines.isEmpty()) {
            c.wrap("Nothing yet. Sunk ships, beaten pirates and Marines, quests and buried treasure all pay in Hexes.", d[0], y, d[1] - d[0],
                DeckUi.DIM, 11, 5);
            return;
        }
        for (Account.Line line : lines) {
            if (y + LINE_H > l.bottom()) {
                break;
            }
            boolean in = line.amount() > 0;
            String much = (in ? "+" : "-") + HexRules.brief(Math.abs(line.amount()));
            String when = ago(MyHexes.day - line.day());
            int right = d[1] - c.width(much);
            c.text(much, right, y, in ? DeckUi.GREEN : DeckUi.RED, false);
            int whenAt = d[1] - 62 - c.width(when);
            boolean room = whenAt > d[0] + 70;
            if (room) {
                c.text(when, whenAt, y, DeckUi.FAINT, false);
            }
            c.text(c.fit(line.why(), (room ? whenAt : right) - d[0] - 6), d[0], y, DeckUi.TEXT, false);
            c.fill(d[0], y + 10, d[1], y + 11, 0xFF18212D);
            y += LINE_H;
        }
    }

    static String ago(int days) {
        return days <= 0 ? "today" : days == 1 ? "yesterday" : days + " days ago";
    }
}
