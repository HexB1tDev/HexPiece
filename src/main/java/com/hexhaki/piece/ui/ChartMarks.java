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
import com.hexhaki.piece.island.Marks;
import com.hexhaki.piece.ruin.Find;
import java.util.ArrayList;
import java.util.List;

/**
 * What a player's own chart has over everyone's (pure; ui/ChartView draws it over the sea): the places of the old world they have found, a
 * dot from afar and a little ruin from close by, with its picture under the mouse; the marks they leave themselves, pins with a sign and a
 * name; the card of the one picked; and the dotted way to whatever they are led to.
 */
final class ChartMarks {
    /** The scales (blocks to a pixel) up to which a great find is on the chart, any find is, either is a little ruin, and its name is under it. */
    static final double GREAT = 40.0;
    static final double ANY = 12.0;
    static final double DRAWN = 9.0;
    static final double NAMED = 3.4;
    static final int RUIN = 0xFFF0CF7E;
    static final int SMALL = 0xFFD9D3C2;
    static final int INSCRIBED = 0xFFD09BFF;
    /** The pictures of the finds: a sheet of seven to a row in the order of ruin/Find (tools/dev/album.sh), each this wide and high. */
    static final int PICTURE_W = 288;
    static final int PICTURE_H = 216;
    private static final int ROW = 7;

    private ChartMarks() {
    }

    // ------------------------------------------------------------------------------------------------- the finds' pictures
    /** The picture of {@code f} in {@code b}, as much of its middle as has the box's shape: in full, or its shape in the mist ({@code found} false). */
    static void picture(UiCanvas c, Find f, boolean found, int[] b) {
        int k = found ? 1 : 2;
        int w = PICTURE_W / k;
        int h = PICTURE_H / k;
        int rows = (Find.values().length + ROW - 1) / ROW;
        double shape = (b[2] - b[0]) / (double) Math.max(1, b[3] - b[1]);
        int uw = (int) Math.min(w - 2, Math.round((h - 2) * shape));
        int vh = (int) Math.min(h - 2, Math.round((w - 2) / shape));
        c.texture(found ? "hexhaki:textures/gui/finds.png" : "hexhaki:textures/gui/finds_dark.png", b[0], b[1], b[2] - b[0], b[3] - b[1],
            f.ordinal() % ROW * w + (w - uw) / 2, f.ordinal() / ROW * h + (h - vh) / 2, uw, vh, w * ROW, h * rows);
    }

    static int colour(Find f) {
        return f.inscribed() ? INSCRIBED : f.large() ? RUIN : SMALL;
    }

    // ------------------------------------------------------------------------------------------------- on the sea
    /** Whether {@code p} is on the chart at this scale. */
    static boolean shown(LogbookView.State s, Chart.Place p) {
        return s.chartScale <= (p.find().large() || p.find().inscribed() ? GREAT : ANY) || p.target().equals(s.placePick) || p.target().equals(Chart.follow);
    }

    /** How far from its middle a place answers the mouse. */
    private static double reach(LogbookView.State s) {
        return s.chartScale <= DRAWN ? 6.0 : 3.5;
    }

    /** The mark or the place under (x, y) as the chart names it, or null. */
    static String at(LogbookView.Layout l, LogbookView.State s, double x, double y) {
        List<Marks.Mark> marks = Chart.marks();
        for (int i = marks.size() - 1; i >= 0; i--) {
            Marks.Mark m = marks.get(i);
            double dx = x - ChartView.px(l, s, m.x() + 0.5);
            double dy = y - ChartView.py(l, s, m.z() + 0.5);
            if (Math.abs(dx) <= 7.0 && dy <= 2.0 && dy >= -17.0) {
                return "chart:mark:" + m.id();
            }
        }
        Chart.Place best = null;
        double least = reach(s);
        for (Chart.Place p : Chart.places()) {
            double d = Math.hypot(x - ChartView.px(l, s, p.x()), y - ChartView.py(l, s, p.z()));
            if (d <= least && shown(s, p)) {
                best = p;
                least = d;
            }
        }
        return best == null ? null : "chart:place:" + best.target();
    }

    /** The places found, the picked and the led to over the others. */
    static void places(UiCanvas c, LogbookView.Layout l, LogbookView.State s, int[] b, String hover) {
        for (Chart.Place p : Chart.places()) {
            int x = (int) Math.round(ChartView.px(l, s, p.x()));
            int y = (int) Math.round(ChartView.py(l, s, p.z()));
            if (!shown(s, p) || x < b[0] + 6 || x > b[2] - 6 || y < b[1] + 6 || y > b[3] - 6) {
                continue;
            }
            boolean lit = ("chart:place:" + p.target()).equals(hover) || p.target().equals(s.placePick);
            if (s.chartScale > DRAWN) {
                c.fill(x - 2, y - 2, x + 2, y + 2, lit ? 0xFFFFFFFF : 0xE0201408);
                c.fill(x - 1, y - 1, x + 1, y + 1, colour(p.find()));
            } else {
                ruin(c, x, y, p.find(), lit);
            }
        }
    }

    /** A little ruin about (x, y): two columns, one of them broken, on a step; a standing stone for one with words cut in it. */
    static void ruin(UiCanvas c, int x, int y, Find f, boolean lit) {
        int ink = lit ? 0xFFFFFFFF : 0xF0201408;
        int body = colour(f);
        if (f.inscribed()) {
            c.fill(x - 3, y - 5, x + 3, y + 5, ink);
            c.fill(x - 2, y - 4, x + 2, y + 4, body);
            c.fill(x - 1, y - 2, x + 1, y - 1, 0xFF4B2A6B);
            c.fill(x - 1, y, x + 1, y + 1, 0xFF4B2A6B);
            return;
        }
        int tall = f.large() ? 5 : 3;
        c.fill(x - 5, y + 2, x + 5, y + 5, ink);
        c.fill(x - 4, y - tall - 1, x, y + 3, ink);
        c.fill(x, y - tall + 2, x + 4, y + 3, ink);
        c.fill(x - 4, y + 3, x + 4, y + 4, body);
        c.fill(x - 3, y - tall, x - 1, y + 2, body);
        c.fill(x + 1, y - tall + 3, x + 3, y + 2, body);
    }

    /** The player's marks: a pin in its sign's colour whose foot is the spot. */
    static void marks(UiCanvas c, LogbookView.Layout l, LogbookView.State s, int[] b, String hover) {
        for (Marks.Mark m : Chart.marks()) {
            int x = (int) Math.round(ChartView.px(l, s, m.x() + 0.5));
            int y = (int) Math.round(ChartView.py(l, s, m.z() + 0.5));
            if (x < b[0] + 8 || x > b[2] - 8 || y < b[1] + 17 || y > b[3] - 1) {
                continue;
            }
            pin(c, x, y, Marks.Sign.of(m.sign()), ("chart:mark:" + m.id()).equals(hover) || Integer.valueOf(m.id()).equals(s.markPick));
        }
    }

    static void pin(UiCanvas c, int x, int y, Marks.Sign sign, boolean lit) {
        int rim = lit ? 0xFFFFFFFF : sign.colour;
        DeckUi.round(c, x - 7, y - 17, x + 7, y - 3, 3, rim);
        c.fill(x - 2, y - 3, x + 2, y - 1, rim);
        c.fill(x - 1, y - 1, x + 1, y + 1, rim);
        DeckUi.round(c, x - 6, y - 16, x + 6, y - 4, 2, 0xFF141C27);
        c.centered(sign.glyph.toString(), x + 1, y - 14, 0xFFFFFFFF, false);
    }

    /** The names under the marks, and close by under the finds, each where nothing lies in its way; what they and their pins take up goes to {@code taken}. */
    static void names(UiCanvas c, LogbookView.Layout l, LogbookView.State s, int[] b, List<int[]> taken) {
        List<int[]> spots = new ArrayList<>();
        List<String> words = new ArrayList<>();
        List<Integer> inks = new ArrayList<>();
        for (Marks.Mark m : Chart.marks()) {
            int x = (int) Math.round(ChartView.px(l, s, m.x() + 0.5));
            int y = (int) Math.round(ChartView.py(l, s, m.z() + 0.5));
            taken.add(new int[] {x - 7, y - 17, x + 7, y + 1});
            if (!m.name().isEmpty()) {
                spots.add(new int[] {x, y + 4, y - 28});
                words.add(m.name());
                inks.add(Marks.Sign.of(m.sign()).colour);
            }
        }
        for (Chart.Place p : Chart.places()) {
            if (!shown(s, p) || s.chartScale > DRAWN) {
                continue;
            }
            int x = (int) Math.round(ChartView.px(l, s, p.x()));
            int y = (int) Math.round(ChartView.py(l, s, p.z()));
            taken.add(new int[] {x - 6, y - 6, x + 6, y + 6});
            if (s.chartScale <= NAMED) {
                spots.add(new int[] {x, y + 8, y - 17});
                words.add(p.find().label);
                inks.add(colour(p.find()));
            }
        }
        for (int i = 0; i < spots.size(); i++) {
            int[] at = spots.get(i);
            int half = c.width(words.get(i)) / 2 + 2;
            for (int k = 1; k <= 2; k++) {
                int[] box = {at[0] - half, at[k] - 1, at[0] + half, at[k] + 9};
                if (ChartView.free(b, taken, box)) {
                    taken.add(box);
                    DeckUi.round(c, box[0], box[1], box[2], box[3], 2, 0xA00B1622); // legible over the beach and the grass as over the sea
                    c.centered(words.get(i), at[0], at[k], inks.get(i), false);
                    break;
                }
            }
        }
    }

    /** The dotted way from the player to what they are led to, running along it, and a ring about its end. */
    static void way(UiCanvas c, LogbookView.Layout l, LogbookView.State s, int[] b, double time) {
        Chart.Goal to = Chart.goal();
        if (to == null) {
            return;
        }
        double x1 = ChartView.px(l, s, to.x());
        double y1 = ChartView.py(l, s, to.z());
        ChartView.ring(c, b, x1, y1, 8.0 + Math.sin(time * 3.0) * 1.2, 0xD0000000 | to.colour() & 0xFFFFFF);
        if (!Chart.here) {
            return;
        }
        double x0 = ChartView.px(l, s, Chart.x);
        double y0 = ChartView.py(l, s, Chart.z);
        double[] in = within(b, x0, y0, x1, y1);
        double far = Math.hypot(x1 - x0, y1 - y0);
        if (in == null || far < 14.0) {
            return;
        }
        // only the part of it on the page is gone through: the way can be a hundred pages long
        double step = 7.0;
        double from = Math.max(10.0, in[0] * far);
        double until = Math.min(far - 9.0, in[1] * far);
        double run = time * 9.0 % step;
        for (double d = Math.floor(from / step) * step + run; d < until; d += step) {
            if (d >= from) {
                double x = x0 + (x1 - x0) * d / far;
                double y = y0 + (y1 - y0) * d / far;
                ChartView.box(c, b, x - 1, y - 1, x + 1, y + 1, 0xE0000000 | to.colour() & 0xFFFFFF);
            }
        }
    }

    /** The part (0 to 1, from and to) of the line between two spots that is inside {@code b}, or null. */
    static double[] within(int[] b, double x0, double y0, double x1, double y1) {
        double from = 0.0;
        double to = 1.0;
        double[] at = {x0, y0};
        double[] by = {x1 - x0, y1 - y0};
        for (int k = 0; k < 2; k++) {
            if (Math.abs(by[k]) < 1.0E-9) {
                if (at[k] < b[k] || at[k] > b[k + 2]) {
                    return null;
                }
                continue;
            }
            double a = (b[k] - at[k]) / by[k];
            double z = (b[k + 2] - at[k]) / by[k];
            from = Math.max(from, Math.min(a, z));
            to = Math.min(to, Math.max(a, z));
        }
        return from < to ? new double[] {from, to} : null;
    }

    /** The picture and the name of the place under the mouse, beside it. */
    static void peek(UiCanvas c, LogbookView.Layout l, LogbookView.State s, int[] b, String hover) {
        Chart.Place p = hover != null && hover.startsWith("chart:place:") ? Chart.place(hover.substring(12)) : null;
        if (p == null || p.target().equals(s.placePick)) {
            return;
        }
        int w = Math.max(92, c.width(p.find().label) + 10);
        int h = 82;
        int x = (int) Math.round(ChartView.px(l, s, p.x())) + 11;
        int y = (int) Math.round(ChartView.py(l, s, p.z())) - h / 2;
        x = x + w > b[2] - 4 ? x - w - 22 : x;
        y = Math.max(b[1] + 4, Math.min(b[3] - 4 - h, y));
        DeckUi.round(c, x - 1, y - 1, x + w + 1, y + h + 1, 3, 0xFF07101A);
        DeckUi.round(c, x, y, x + w, y + h, 3, 0xF4172537, 0xF4101B29);
        picture(c, p.find(), true, new int[] {x + 3, y + 3, x + w - 3, y + h - 14});
        c.centered(p.find().label, x + w / 2, y + h - 11, colour(p.find()), false);
    }

    // ------------------------------------------------------------------------------------------------- the card of the one picked
    /** How high the card of the mark or the place picked is, {@code w} wide where {@code room} is. */
    static int tall(LogbookView.State s, int w, int room) {
        return s.markPick != null ? 114 : Math.min(room, 104 + (w - 16) * PICTURE_H / PICTURE_W);
    }

    /** The buttons at a card's foot, {@code k} of {@code n}. */
    static int[] button(int[] b, int k, int n) {
        int w = (b[2] - b[0] - 16 + 4) / n;
        int x = b[0] + 8 + k * w;
        return new int[] {x, b[3] - 21, k == n - 1 ? b[2] - 8 : x + w - 4, b[3] - 7};
    }

    private static int[] name(int[] b) {
        return new int[] {b[0] + 8, b[1] + 8, b[2] - 22, b[1] + 24};
    }

    static int[] close(int[] b) {
        return new int[] {b[2] - 17, b[1] + 6, b[2] - 6, b[1] + 17};
    }

    private static int[] sign(int[] b, int k) {
        int n = Marks.Sign.values().length;
        double w = (b[2] - b[0] - 16) / (double) n;
        int x = (int) Math.round(b[0] + 8 + k * w);
        return new int[] {x, b[1] + 30, (int) Math.round(b[0] + 8 + (k + 1) * w) - 1, b[1] + 44};
    }

    /** What of the card under (x, y): "chart:close", "chart:name", "chart:sign:N", "chart:follow", "chart:remove", "chart:album" or the card itself. */
    static String on(int[] b, LogbookView.State s, double x, double y) {
        if (LogbookView.inside(close(b), x, y)) {
            return "chart:close";
        }
        if (s.markPick != null) {
            if (LogbookView.inside(name(b), x, y)) {
                return "chart:name";
            }
            for (int k = 0; k < Marks.Sign.values().length; k++) {
                if (LogbookView.inside(sign(b, k), x, y)) {
                    return "chart:sign:" + k;
                }
            }
        }
        int n = s.chartPick != null ? 1 : 2;
        for (int k = 0; k < n; k++) {
            if (LogbookView.inside(button(b, k, n), x, y)) {
                return k == 0 ? "chart:follow" : s.markPick != null ? "chart:remove" : "chart:album";
            }
        }
        return "chart:card";
    }

    static void frame(UiCanvas c, int[] b, int edge) {
        DeckUi.round(c, b[0] - 1, b[1] - 1, b[2] + 1, b[3] + 1, 3, 0xFF07101A);
        DeckUi.round(c, b[0], b[1], b[2], b[3], 3, 0xF0172537, 0xF0101B29);
        c.fill(b[0] + 3, b[1], b[2] - 3, b[1] + 1, edge);
    }

    static void lead(UiCanvas c, int[] box, String target, String hover) {
        boolean led = !target.isEmpty() && target.equals(Chart.follow);
        DeckUi.button(c, box, led ? "Stop" : "Lead me", !led, true, "chart:follow".equals(hover));
    }

    /** How far (x, z) is from the player and which way, on a line of its own. */
    static int distance(UiCanvas c, double x, double z, int at, int y, int w) {
        if (!Chart.here) {
            return y;
        }
        double dx = x - Chart.x;
        double dz = z - Chart.z;
        double far = Math.hypot(dx, dz);
        return ChartView.fact(c, "Distance", far < 12 ? "Here" : ChartView.count(far < 200 ? Math.round(far) : Math.round(far / 10) * 10) + " " + ChartView.bearing(dx, dz), at, y, w);
    }

    static void mark(UiCanvas c, int[] b, LogbookView.State s, Marks.Mark m, String hover, double time) {
        Marks.Sign sign = Marks.Sign.of(m.sign());
        frame(c, b, sign.colour);
        DeckUi.closeButton(c, close(b), "chart:close".equals(hover));
        int[] n = name(b);
        if (s.naming) {
            CrewView.field(c, n, s.markTyped, "Name this spot", time);
        } else {
            boolean lit = "chart:name".equals(hover);
            c.fill(n[0], n[1], n[2], n[3], lit ? 0xFF16202D : DeckUi.WELL);
            DeckUi.border(c, n[0], n[1], n[2], n[3], lit ? DeckUi.BRASS_DARK : DeckUi.CARD_EDGE);
            c.text(c.fit(m.name().isEmpty() ? "Name this spot" : m.name(), n[2] - n[0] - 8), n[0] + 4, n[1] + 4, m.name().isEmpty() ? DeckUi.FAINT : sign.colour, false);
        }
        for (int k = 0; k < Marks.Sign.values().length; k++) {
            int[] g = sign(b, k);
            boolean on = k == m.sign();
            if (on || ("chart:sign:" + k).equals(hover)) {
                DeckUi.round(c, g[0], g[1], g[2], g[3], 2, on ? 0xFF33465F : 0xFF223044);
                if (on) {
                    DeckUi.outline(c, g[0], g[1], g[2], g[3], 2, sign.colour);
                }
            }
            c.centered(Marks.Sign.of(k).glyph.toString(), (g[0] + g[2]) / 2 + 1, g[1] + 3, 0xFFFFFFFF, false);
        }
        int x = b[0] + 8;
        int w = b[2] - b[0] - 16;
        int y = b[1] + 53;
        y = ChartView.fact(c, "At", m.x() + ", " + m.z(), x, y, w);
        distance(c, m.x() + 0.5, m.z() + 0.5, x, y, w);
        lead(c, button(b, 0, 2), Marks.mark(m.id()), hover);
        DeckUi.button(c, button(b, 1, 2), "Remove", false, true, "chart:remove".equals(hover));
    }

    static void place(UiCanvas c, int[] b, Chart.Place p, String hover) {
        frame(c, b, colour(p.find()));
        int x = b[0] + 8;
        int w = b[2] - b[0] - 16;
        int foot = b[3] - 24;
        // the words take what they need, the picture what is left
        int words = 11 * (c.width(p.find().label) > w ? 2 : 1) + 24 + 33;
        int[] pic = {x, b[1] + 7, x + w, Math.max(b[1] + 20, Math.min(b[1] + 7 + w * PICTURE_H / PICTURE_W, foot - words - 4))};
        picture(c, p.find(), true, pic);
        DeckUi.border(c, pic[0], pic[1], pic[2], pic[3], 0xFF0A1420);
        int[] shut = close(b);
        DeckUi.round(c, shut[0] - 1, shut[1] - 1, shut[2] + 1, shut[3] + 1, 2, 0xB007101A);
        DeckUi.closeButton(c, shut, "chart:close".equals(hover));
        int y = pic[3] + 5;
        y = c.wrap(p.find().label, x, y, w, colour(p.find()), 11, 2);
        y = c.wrap(p.find().said, x, y, w, DeckUi.DIM, 10, 2) + 3;
        Isle on = Chart.of(p.island());
        y = ChartView.fact(c, "On", on == null ? "An island" : on.name(), x, y, w);
        y = ChartView.fact(c, "At", p.x() + ", " + p.z(), x, y, w);
        if (y + 9 < foot) {
            distance(c, p.x(), p.z(), x, y, w);
        }
        lead(c, button(b, 0, 2), p.target(), hover);
        DeckUi.button(c, button(b, 1, 2), "Album", false, true, "chart:album".equals(hover));
    }

    // ------------------------------------------------------------------------------------------------- presses
    /** The target of whatever is picked. */
    static String picked(LogbookView.State s) {
        return s.markPick != null ? Marks.mark(s.markPick) : s.placePick != null ? s.placePick : s.chartPick != null ? Marks.island(s.chartPick) : "";
    }

    /** Nothing picked. */
    static void let(LogbookView.State s) {
        s.chartPick = null;
        s.markPick = null;
        s.placePick = null;
        s.naming = false;
    }

    /** A new mark at (x, z), picked, its name asked for; null if the chart holds no more. */
    static ChartPress add(LogbookView.State s, double x, double z) {
        Marks.Mark m = Marks.next(Chart.marks(), x, z);
        if (m == null) {
            return null;
        }
        let(s);
        s.markPick = m.id();
        s.naming = true;
        s.markTyped = "";
        return told(new ChartPress(Marks.ADD, m));
    }

    /** {@code p} on this side's own chart at once: the server's answer comes over it. */
    static ChartPress told(ChartPress p) {
        if (p != null && p.op() == Marks.FOLLOW) {
            Chart.marks(Chart.marks(), p.mark().name());
        } else if (p != null) {
            Chart.marks(Marks.after(Chart.marks(), p.op(), p.mark()), p.op() == Marks.REMOVE && Marks.mark(p.mark().id()).equals(Chart.follow) ? "" : Chart.follow);
        }
        return p;
    }

    /** The name being typed kept, if it is another; null if there is nothing to tell. */
    static ChartPress named(LogbookView.State s) {
        Marks.Mark m = s.naming && s.markPick != null ? Chart.mark(s.markPick) : null;
        s.naming = false;
        return m == null || Marks.clean(s.markTyped).equals(m.name()) ? null : told(new ChartPress(Marks.SET, m.named(s.markTyped)));
    }

    /** A press on the card ({@link #on}). */
    static ChartPress click(LogbookView.State s, String at) {
        Marks.Mark m = s.markPick == null ? null : Chart.mark(s.markPick);
        if (at.equals("chart:follow")) {
            String to = picked(s);
            return told(ChartPress.follow(to.equals(Chart.follow) ? "" : to));
        }
        if (m == null) {
            return null;
        }
        if (at.equals("chart:name")) {
            s.markTyped = m.name();
            s.naming = true;
        } else if (at.startsWith("chart:sign:")) {
            return told(new ChartPress(Marks.SET, m.signed(Integer.parseInt(at.substring(11)))));
        } else if (at.equals("chart:remove")) {
            let(s);
            return told(new ChartPress(Marks.REMOVE, m));
        }
        return null;
    }
}
