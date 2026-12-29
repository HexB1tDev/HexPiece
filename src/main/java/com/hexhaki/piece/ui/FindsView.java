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

import com.hexhaki.piece.island.Chart;
import com.hexhaki.piece.island.Isle;
import com.hexhaki.piece.ruin.Find;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

/**
 * The album of the old world's places (pure), open over the log's Map page: a card for every kind there is, its picture in full once the
 * player has found one, until then its shape in the mist. The kind picked reads at the right: what is said of it and the islands the player
 * has found it on, each a press away from its spot on the chart.
 */
public final class FindsView {
    static final int HEAD = 21;
    static final int GAP = 4;
    /** About how wide a card is, the least it is, and the line under its picture. */
    static final int CELL = 82;
    static final int LEAST = 42;
    static final int LINE = 13;

    private FindsView() {
    }

    /** The kinds found. */
    static Set<Find> found() {
        Set<Find> out = EnumSet.noneOf(Find.class);
        for (Chart.Place p : Chart.places()) {
            out.add(p.find());
        }
        return out;
    }

    /** What the chart's button says. */
    static String count() {
        return "Finds " + found().size() + "/" + Find.values().length;
    }

    /** Where the player has found {@code f}, the nearest first. */
    static List<Chart.Place> where(Find f) {
        List<Chart.Place> out = new ArrayList<>();
        for (Chart.Place p : Chart.places()) {
            if (p.find() == f) {
                out.add(p);
            }
        }
        if (Chart.here) {
            out.sort(Comparator.comparingDouble(p -> Math.hypot(p.x() - Chart.x, p.z() - Chart.z)));
        }
        return out;
    }

    /** The album opened, on the kind of {@code at} (null: the first found, or the first there is). */
    static void open(LogbookView.State s, Chart.Place at) {
        s.finds = true;
        s.naming = false;
        s.scroll = 0;
        Set<Find> found = found();
        s.findPick = at != null ? at.find() : s.findPick != null ? s.findPick : found.isEmpty() ? Find.values()[0] : found.iterator().next();
    }

    // ------------------------------------------------------------------------------------------------- where all of it is
    private static int[] back(LogbookView.Layout l) {
        int[] b = ChartView.sea(l);
        return new int[] {b[0] + 5, b[1] + 4, b[0] + 47, b[1] + 18};
    }

    static int[] detail(LogbookView.Layout l) {
        int[] b = ChartView.sea(l);
        int w = Math.max(118, Math.min(214, (b[2] - b[0]) * 37 / 100));
        return new int[] {b[2] - w - 5, b[1] + HEAD, b[2] - 5, b[3] - 5};
    }

    /** The cards' own box, and how many stand side by side. */
    private static int[] grid(LogbookView.Layout l) {
        int[] b = ChartView.sea(l);
        return new int[] {b[0] + 5, b[1] + HEAD, detail(l)[0] - 11, b[3] - 5};
    }

    /** As many as have room at their usual width; more, and smaller, where two rows of those would not fit the page. */
    static int columns(LogbookView.Layout l) {
        int[] g = grid(l);
        int n = Math.max(2, (g[2] - g[0] + GAP) / (CELL + GAP));
        while (n < 5 && (tall(g, n) + GAP) * 2 - GAP > g[3] - g[1] && wide(g, n + 1) >= LEAST) {
            n++;
        }
        return n;
    }

    private static int wide(int[] g, int columns) {
        return (g[2] - g[0] + GAP) / columns - GAP;
    }

    private static int tall(int[] g, int columns) {
        return (wide(g, columns) - 4) * ChartMarks.PICTURE_H / ChartMarks.PICTURE_W + 2 + LINE;
    }

    private static int wide(LogbookView.Layout l) {
        return wide(grid(l), columns(l));
    }

    private static int tall(LogbookView.Layout l) {
        return tall(grid(l), columns(l));
    }

    /** The rows of cards wholly on the page. */
    static int shown(LogbookView.Layout l) {
        int[] g = grid(l);
        return Math.max(1, (g[3] - g[1] + GAP) / (tall(l) + GAP));
    }

    static int rows(LogbookView.Layout l) {
        return (Find.values().length + columns(l) - 1) / columns(l);
    }

    public static int maxScroll(LogbookView.Layout l) {
        return Math.max(0, rows(l) - shown(l));
    }

    /** Card {@code i}'s box, or null while its row is off the page. */
    static int[] cell(LogbookView.Layout l, LogbookView.State s, int i) {
        int row = i / columns(l) - Math.max(0, Math.min(maxScroll(l), s.scroll));
        if (row < 0 || row >= shown(l)) {
            return null;
        }
        int[] g = grid(l);
        int x = g[0] + i % columns(l) * (wide(l) + GAP);
        int y = g[1] + row * (tall(l) + GAP);
        return new int[] {x, y, x + wide(l), y + tall(l)};
    }

    /** The picture at the head of the kind picked. */
    private static int[] picture(int[] d) {
        int w = d[2] - d[0] - 8;
        return new int[] {d[0] + 4, d[1] + 4, d[2] - 4, d[1] + 4 + Math.min(w * ChartMarks.PICTURE_H / ChartMarks.PICTURE_W, brief(d) ? Math.min((d[3] - d[1]) * 40 / 100, d[3] - d[1] - 72)
            : (d[3] - d[1]) * 48 / 100)};
    }

    /** Whether the page is so short that the words keep to a line of name and two of what is said. */
    private static boolean brief(int[] d) {
        return d[3] - d[1] < 190;
    }

    /** The lines of islands start here: under the picture, the name and what is said. */
    private static int list(int[] d) {
        return picture(d)[3] + (brief(d) ? 52 : 72);
    }

    private static int[] line(int[] d, int k) {
        int y = list(d) + k * 12;
        return y + 12 > d[3] - 3 ? null : new int[] {d[0] + 4, y, d[2] - 4, y + 12};
    }

    /** "finds:back", "finds:pick:&lt;key&gt;", "finds:go:&lt;target&gt;" (its spot on the chart), "finds:page", or null. */
    public static String at(LogbookView.Layout l, LogbookView.State s, double x, double y) {
        if (!LogbookView.inside(ChartView.sea(l), x, y)) {
            return null;
        }
        if (LogbookView.inside(back(l), x, y)) {
            return "finds:back";
        }
        for (Find f : Find.values()) {
            int[] at = cell(l, s, f.ordinal());
            if (at != null && LogbookView.inside(at, x, y)) {
                return "finds:pick:" + f.key();
            }
        }
        if (s.findPick != null) {
            List<Chart.Place> where = where(s.findPick);
            for (int k = 0; k < where.size(); k++) {
                int[] at = line(detail(l), k);
                if (at != null && LogbookView.inside(at, x, y)) {
                    return "finds:go:" + where.get(k).target();
                }
            }
        }
        return "finds:page";
    }

    public static void click(LogbookView.State s, String at) {
        if (at.equals("finds:back")) {
            s.finds = false;
        } else if (at.startsWith("finds:pick:")) {
            s.findPick = Find.of(at.substring(11));
        } else if (at.startsWith("finds:go:")) {
            Chart.Place p = Chart.place(at.substring(9));
            if (p != null) {
                s.finds = false;
                ChartMarks.let(s);
                s.placePick = p.target();
                ChartView.look(s, p.x(), p.z(), 3.0);
            }
        }
    }

    /** The kind picked, {@code by} cards on (the arrow keys), its row brought onto the page. */
    public static void step(LogbookView.Layout l, LogbookView.State s, int by) {
        int n = Find.values().length;
        int to = s.findPick == null ? 0 : Math.max(0, Math.min(n - 1, s.findPick.ordinal() + by));
        s.findPick = Find.values()[to];
        int row = to / columns(l);
        s.scroll = Math.max(0, Math.min(maxScroll(l), Math.max(row - shown(l) + 1, Math.min(row, s.scroll))));
    }

    /** How many cards a step down is. */
    public static int down(LogbookView.Layout l) {
        return columns(l);
    }

    static String hint(String hover) {
        return hover != null && hover.startsWith("finds:go:") ? "Show it on the map" : "finds:back".equals(hover) ? "Back to the map" : "";
    }

    /** Where to look for one that is not found yet. */
    static String clue(Find f) {
        if (f.inscribed()) {
            return "Somebody cut words into it. Look for the stone that shines at night.";
        }
        return switch (f.size) {
            case GREAT -> f.kin.equals("mountain") ? "What looks like a hill from here may look back." : "Great enough to be seen from a ship.";
            case SHORE -> "It stands within sight of the sea.";
            case SMALL -> "Small, and easily walked past. Follow the island inland.";
            case VAULT -> "One of three in the whole world. A door without a handle, and three hollows in it.";
            case HAMLET -> "Roofs without smoke over them. Somebody lived there once.";
        };
    }

    // ------------------------------------------------------------------------------------------------- drawn
    public static void draw(UiCanvas c, LogbookView.Layout l, LogbookView.State s, String hover) {
        int[] b = ChartView.sea(l);
        c.gradient(b[0], b[1], b[2], b[3], 0xFF121C28, 0xFF0C141D);
        Set<Find> found = found();
        int all = Find.values().length;
        DeckUi.button(c, back(l), "< Map", false, true, "finds:back".equals(hover));
        int[] d = detail(l);
        String title = "The Old World";
        c.text(title, b[0] + 55, b[1] + 7, DeckUi.BRASS_LIGHT, false);
        String count = found.size() + " of " + all + " found";
        int right = grid(l)[2];
        c.text(count, right - c.width(count), b[1] + 7, DeckUi.TEXT, false);
        int x0 = b[0] + 62 + c.width(title);
        if (right - c.width(count) - 8 - x0 > 24) {
            DeckUi.brassBar(c, x0, b[1] + 8, right - c.width(count) - 8, b[1] + 14, found.size() / (double) all);
        }
        for (Find f : Find.values()) {
            int[] at = cell(l, s, f.ordinal());
            if (at == null) {
                continue;
            }
            boolean has = found.contains(f);
            DeckUi.card(c, at, f == s.findPick, ("finds:pick:" + f.key()).equals(hover));
            ChartMarks.picture(c, f, has, new int[] {at[0] + 2, at[1] + 2, at[2] - 2, at[3] - LINE});
            c.centered(c.fit(has ? f.label.startsWith("The ") ? f.label.substring(4) : f.label : "Not found", at[2] - at[0] - 4), (at[0] + at[2]) / 2, at[3] - LINE + 3,
                has ? f == s.findPick ? ChartMarks.colour(f) : DeckUi.TEXT : DeckUi.FAINT, false);
        }
        int[] g = grid(l);
        DeckUi.scrollbar(c, g[2] + 2, g[1], g[1] + shown(l) * (tall(l) + GAP) - GAP, shown(l), rows(l), s.scroll, maxScroll(l));
        read(c, d, s.findPick, found.contains(s.findPick), hover);
        DeckUi.border(c, b[0], b[1], b[2], b[3], DeckUi.RULE);
    }

    private static void read(UiCanvas c, int[] d, Find f, boolean has, String hover) {
        DeckUi.round(c, d[0], d[1], d[2], d[3], 3, 0xF0182638, 0xF0111C2A);
        if (f == null) {
            return;
        }
        int[] pic = picture(d);
        ChartMarks.picture(c, f, has, pic);
        DeckUi.border(c, pic[0], pic[1], pic[2], pic[3], has ? 0xFF0A1420 : 0xFF22374C);
        int x = d[0] + 6;
        int w = d[2] - d[0] - 12;
        int y = pic[3] + 6;
        y = c.wrap(has ? f.label : "Not found yet", x, y, w, has ? ChartMarks.colour(f) : DeckUi.DIM, 11, brief(d) ? 1 : 2);
        y = c.wrap(has ? f.said : clue(f), x, y + 1, w, has ? DeckUi.DIM : DeckUi.FAINT, 10, brief(d) && has ? 2 : 3);
        if (!has) {
            return;
        }
        List<Chart.Place> where = where(f);
        DeckUi.label(c, "Found on", x, list(d) - (brief(d) ? 11 : 12), d[2] - 6);
        for (int k = 0; k < where.size(); k++) {
            int[] at = line(d, k);
            if (at == null) {
                break;
            }
            Chart.Place p = where.get(k);
            boolean lit = ("finds:go:" + p.target()).equals(hover);
            boolean last = line(d, k + 1) == null && k + 1 < where.size();
            if (lit) {
                DeckUi.round(c, at[0], at[1], at[2], at[3], 2, 0xFF26374F);
            }
            Isle i = Chart.of(p.island());
            String far = last ? "+" + (where.size() - k - 1) + " more" : Chart.here ? ChartView.count(Math.round(Math.hypot(p.x() - Chart.x, p.z() - Chart.z) / 10) * 10) + " "
                + ChartView.bearing(p.x() - Chart.x, p.z() - Chart.z) : "";
            c.text(far, at[2] - 3 - c.width(far), at[1] + 2, DeckUi.FAINT, false);
            c.text(c.fit(i == null ? "An island" : i.name(), w - c.width(far) - 6), at[0] + 3, at[1] + 2, lit ? DeckUi.BRASS_LIGHT : DeckUi.TEXT, false);
        }
    }
}
