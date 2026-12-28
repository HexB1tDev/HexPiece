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
import com.hexhaki.piece.boss.BossGrounds;
import com.hexhaki.piece.island.Chart;
import com.hexhaki.piece.island.Isle;
import com.hexhaki.piece.island.Marks;
import com.hexhaki.piece.world.IslandField;
import com.hexhaki.piece.world.IslandSide;
import com.hexhaki.piece.world.Seas;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Random;

/**
 * The Captain's Log's Map page (pure): the known sea across the whole screen, every island anyone has found drawn in its own shape with its
 * beach, its woods and its town, its name under it. An island someone owns has its coast in their colour and a crown; one's own is gold.
 * Dragged, zoomed about the mouse, and an island picked reads on a card at the right. The player is the arrow. The seas (world/Seas) are
 * told apart by their water and the dashed borders between them; where a legend may show itself (boss/BossGrounds) is a ring that beats, with
 * how long it lasts yet. The player's own marks, the places of the old world they have found and the way to what they are led to lie over
 * all of it (ui/ChartMarks); the album of those places opens over the page (ui/FindsView).
 */
public final class ChartView {
    /** Blocks to a pixel: as it opens, the closest, the farthest, and one step of the wheel. */
    public static final double USUAL = 17.0;
    public static final double CLOSEST = 1.6;
    public static final double FARTHEST = 420.0;
    static final double STEP = 1.22;
    static final int SPOKES = 56;
    static final int CARD = 158;
    static final int GOLD = 0xFFFFCE54;
    /** The colours of others' lands, one to an owner. */
    static final int[] FLAGS = {0xFFE4705F, 0xFF6FB1F0, 0xFFC08CEB, 0xFF77D6A6, 0xFFF09A4E, 0xFFEE82B6, 0xFF62D3D6};

    private ChartView() {
    }

    /** The sea's place on the page. */
    static int[] sea(LogbookView.Layout l) {
        return new int[] {l.x0() + 6, l.y0() + LogbookView.HEAD + LogbookView.TABS_H + 5, l.x1() - 6, l.y1() - 21};
    }

    static double midX(LogbookView.State s) {
        return Double.isNaN(s.chartX) ? Chart.here ? Chart.x : around()[0] : s.chartX;
    }

    static double midZ(LogbookView.State s) {
        return Double.isNaN(s.chartZ) ? Chart.here ? Chart.z : around()[1] : s.chartZ;
    }

    /** Where to look when the player is not on this sea: the first island found. */
    private static double[] around() {
        List<Isle> isles = Chart.isles();
        return isles.isEmpty() ? new double[] {0, 0} : new double[] {isles.get(0).x(), isles.get(0).z()};
    }

    static double px(LogbookView.Layout l, LogbookView.State s, double x) {
        int[] b = sea(l);
        return (b[0] + b[2]) / 2.0 + (x - midX(s)) / s.chartScale;
    }

    static double py(LogbookView.Layout l, LogbookView.State s, double z) {
        int[] b = sea(l);
        return (b[1] + b[3]) / 2.0 + (z - midZ(s)) / s.chartScale;
    }

    /** The map drawn along by (dx, dy) pixels. */
    public static void drag(LogbookView.State s, double dx, double dy) {
        double x = midX(s) - dx * s.chartScale;
        double z = midZ(s) - dy * s.chartScale;
        s.chartX = Math.max(-3.0E7, Math.min(3.0E7, x));
        s.chartZ = Math.max(-3.0E7, Math.min(3.0E7, z));
    }

    /** Closer ({@code by} 1) or farther (-1) about the mouse: what is under it stays under it. */
    public static void zoom(LogbookView.Layout l, LogbookView.State s, double mx, double my, double by) {
        int[] b = sea(l);
        double ox = mx - (b[0] + b[2]) / 2.0;
        double oy = my - (b[1] + b[3]) / 2.0;
        double before = s.chartScale;
        double after = Math.max(CLOSEST, Math.min(FARTHEST, before * Math.pow(STEP, -by)));
        if (after == before) {
            return;
        }
        double x = midX(s) + ox * (before - after);
        double z = midZ(s) + oy * (before - after);
        s.chartScale = after;
        s.chartX = x;
        s.chartZ = z;
    }

    /** The buttons at the page's left: closer, farther, back to the arrow, a mark where the player stands. */
    static final String[] TOOLS = {"chart:in", "chart:out", "chart:here", "chart:pin"};

    static int[] tool(LogbookView.Layout l, int k) {
        int[] b = sea(l);
        return new int[] {b[0] + 5, b[1] + 5 + k * 17, b[0] + 20, b[1] + 20 + k * 17};
    }

    /** The place of the card of what is picked: an island, one of the player's marks or a place they have found; null while nothing is. */
    static int[] card(LogbookView.Layout l, LogbookView.State s) {
        Isle i = s.chartPick == null ? null : Chart.of(s.chartPick);
        if (i == null && (s.markPick == null || Chart.mark(s.markPick) == null) && (s.placePick == null || Chart.place(s.placePick) == null)) {
            return null;
        }
        int[] b = sea(l);
        int w = Math.min(CARD, (b[2] - b[0]) * 2 / 5);
        int tall = i == null ? ChartMarks.tall(s, w, b[3] - b[1] - 10) : i.town() ? i.mine() ? 209 : 198 : 134;
        return new int[] {b[2] - w - 5, b[1] + 5, b[2] - 5, Math.min(b[3] - 5, b[1] + 5 + tall)};
    }

    /** The button that opens the album of the old world's places, beside the tools. */
    static int[] album(LogbookView.Layout l) {
        int[] b = sea(l);
        return new int[] {b[0] + 25, b[1] + 5, b[0] + 41 + LogbookView.wordWidth(FindsView.count()), b[1] + 20};
    }

    /**
     * "chart:in", "chart:out", "chart:here", "chart:pin" (a mark where the player stands), "chart:finds" (the album), "chart:mark:&lt;id&gt;",
     * "chart:place:&lt;target&gt;", "chart:isle:&lt;id&gt;", what of the card (ChartMarks.on), "chart:sea", or null.
     */
    public static String at(UiCanvas c, LogbookView.Layout l, LogbookView.State s, double x, double y) {
        int[] b = sea(l);
        if (!LogbookView.inside(b, x, y)) {
            return null;
        }
        for (int k = 0; k < TOOLS.length; k++) {
            if (LogbookView.inside(tool(l, k), x, y)) {
                return TOOLS[k];
            }
        }
        if (LogbookView.inside(album(l), x, y)) {
            return "chart:finds";
        }
        int[] card = card(l, s);
        if (card != null && LogbookView.inside(card, x, y)) {
            return ChartMarks.on(card, s, x, y);
        }
        String own = ChartMarks.at(l, s, x, y);
        if (own != null) {
            return own;
        }
        for (Chart.Ground g : Chart.grounds(System.currentTimeMillis())) {
            if (Math.hypot(x - px(l, s, g.x()), y - py(l, s, g.z())) <= wide(s, g)) {
                return g.dragon() ? "chart:dragon" : "chart:kraken";
            }
        }
        for (Chart.Hold h : Chart.holds()) {
            if (Math.abs(x - px(l, s, h.x())) <= 8.0 && Math.abs(y - py(l, s, h.z())) <= 8.0) {
                return "chart:hold:" + h.who().key;
            }
        }
        for (Isle i : Chart.isles()) {
            double dx = x - px(l, s, i.x());
            double dy = y - py(l, s, i.z());
            double coast = IslandField.coast(i.shape(), Math.atan2(dy, dx)) / s.chartScale;
            if (Math.sqrt(dx * dx + dy * dy) <= Math.max(6.0, coast + 2.0)) {
                return "chart:isle:" + i.id();
            }
        }
        return "chart:sea";
    }

    /** The spot (x, z) in the page's middle at {@code scale}. */
    static void look(LogbookView.State s, double x, double z, double scale) {
        s.chartX = x;
        s.chartZ = z;
        s.chartScale = scale;
    }

    public static void click(LogbookView.Layout l, LogbookView.State s, String at) {
        int[] b = sea(l);
        if (at.equals("chart:in") || at.equals("chart:out")) {
            zoom(l, s, (b[0] + b[2]) / 2.0, (b[1] + b[3]) / 2.0, at.equals("chart:in") ? 2 : -2);
        } else if (at.equals("chart:here")) {
            s.chartX = Double.NaN;
            s.chartZ = Double.NaN;
            s.chartScale = USUAL;
        } else if (at.startsWith("chart:isle:")) {
            ChartMarks.let(s);
            s.chartPick = Long.parseLong(at.substring(11));
        } else if (at.startsWith("chart:mark:")) {
            ChartMarks.let(s);
            s.markPick = Integer.parseInt(at.substring(11));
        } else if (at.startsWith("chart:place:")) {
            ChartMarks.let(s);
            s.placePick = at.substring(12);
        } else if (at.equals("chart:close") || at.equals("chart:sea")) {
            ChartMarks.let(s);
        } else if (at.equals("chart:finds") || at.equals("chart:album")) {
            FindsView.open(s, s.placePick == null ? null : Chart.place(s.placePick));
        }
    }

    static String hint(LogbookView.State s, String hover) {
        if ("chart:here".equals(hover)) {
            return "Back to the arrow";
        }
        if ("chart:pin".equals(hover)) {
            return "Mark the spot you stand on";
        }
        if ("chart:finds".equals(hover)) {
            return "Every place of the old world you have found, and how many are left";
        }
        if ("chart:sea".equals(hover)) {
            return "Right click: a mark of your own. Drag to move, scroll to zoom.";
        }
        if (hover != null && hover.startsWith("chart:mark:")) {
            Marks.Mark m = Chart.mark(Integer.parseInt(hover.substring(11)));
            return m == null ? "" : m.title();
        }
        if (hover != null && hover.startsWith("chart:place:")) {
            Chart.Place p = Chart.place(hover.substring(12));
            return p == null ? "" : p.find().label + ": " + p.find().said;
        }
        if ("chart:kraken".equals(hover)) {
            return "The Kraken: sail in to bring it up";
        }
        if ("chart:dragon".equals(hover)) {
            return "Pyrrhax: set foot there to bring it down";
        }
        if (hover != null && hover.startsWith("chart:hold:")) {
            com.hexhaki.piece.npc.WarlordRules.Who who = com.hexhaki.piece.npc.WarlordRules.Who.of(hover.substring(11));
            if (who == null) {
                return "";
            }
            long now = System.currentTimeMillis();
            long rest = Chart.holds().stream().filter(h -> h.who() == who).mapToLong(h -> h.pays() - now).findFirst().orElse(0L);
            return who.label + ", guarding " + who.blade.display() + (rest > 0L ? ". A chest for you again in " + com.hexhaki.piece.treasure.Shares.told(rest / 50L) : "");
        }
        if (hover != null && hover.startsWith("chart:isle:")) {
            Isle i = Chart.of(Long.parseLong(hover.substring(11)));
            return i == null ? "" : i.name();
        }
        return "";
    }

    /** The colour of {@code i}'s owner (0: no one's). */
    static int flag(Isle i) {
        return i.mine() ? GOLD : i.owner().isEmpty() ? 0 : FLAGS[Math.floorMod(i.owner().hashCode(), FLAGS.length)];
    }

    public static void draw(UiCanvas c, LogbookView.Layout l, LogbookView.State s, String hover, double time) {
        int[] b = sea(l);
        c.gradient(b[0], b[1], b[2], b[3], 0xFF123149, 0xFF0B2135);
        seas(c, l, s, b);
        lines(c, l, s, b, time);
        List<Isle> isles = Chart.isles();
        isles.removeIf(i -> {
            double r = i.radius() * 1.5 / s.chartScale + 12;
            double x = px(l, s, i.x());
            double y = py(l, s, i.z());
            return x + r < b[0] || x - r > b[2] || y + r < b[1] || y - r > b[3];
        });
        for (Isle i : isles) {
            isle(c, b, i, px(l, s, i.x()), py(l, s, i.z()), s.chartScale, hover != null && hover.equals("chart:isle:" + i.id()) || i.id() == (s.chartPick == null ? Long.MIN_VALUE : s.chartPick), time);
        }
        holds(c, l, s, b, hover);
        grounds(c, l, s, b, hover, time);
        ChartMarks.places(c, l, s, b, hover);
        ChartMarks.way(c, l, s, b, time);
        ChartMarks.marks(c, l, s, b, hover);
        names(c, l, s, b, isles, hover);
        family(c, l, s, b);
        player(c, l, s, b, time);
        DeckUi.border(c, b[0], b[1], b[2], b[3], DeckUi.RULE);
        String[] signs = {"+", "-", "", ""};
        for (int k = 0; k < TOOLS.length; k++) {
            int[] t = tool(l, k);
            DeckUi.button(c, t, signs[k], false, k < 3 || Chart.here, TOOLS[k].equals(hover));
            if (k == 2) {
                arrow(c, t, (t[0] + t[2]) / 2.0, (t[1] + t[3]) / 2.0 + 0.5, 180.0F, 4.2, 0xFFFFFFFF, 0);
            } else if (k == 3) {
                int x = (t[0] + t[2]) / 2;
                int ink = Chart.here ? 0xFFFFFFFF : DeckUi.FAINT;
                DeckUi.round(c, x - 3, t[1] + 3, x + 4, t[1] + 9, 2, ink);
                c.fill(x, t[1] + 5, x + 1, t[1] + 7, 0xFF1F2B3B);
                c.fill(x - 1, t[1] + 9, x + 2, t[1] + 11, ink);
                c.fill(x, t[1] + 11, x + 1, t[1] + 13, ink);
            }
        }
        DeckUi.button(c, album(l), FindsView.count(), false, true, "chart:finds".equals(hover));
        rule(c, s, b);
        int[] card = card(l, s);
        if (card == null) {
            rose(c, b[2] - 25, b[1] + 27, 15);
        } else if (s.chartPick != null) {
            read(c, card, Chart.of(s.chartPick), hover);
        } else if (s.markPick != null) {
            ChartMarks.mark(c, card, s, Chart.mark(s.markPick), hover, time);
        } else {
            ChartMarks.place(c, card, Chart.place(s.placePick), hover);
        }
        ChartMarks.peek(c, l, s, b, hover);
        if (Chart.isles().isEmpty()) {
            c.centered("Nothing is on the chart yet.", (b[0] + b[2]) / 2, (b[1] + b[3]) / 2 - 24, DeckUi.TEXT, true);
            c.centered("The first to reach an island draws it here for everyone.", (b[0] + b[2]) / 2, (b[1] + b[3]) / 2 - 12, DeckUi.DIM, true);
        }
    }

    /** The water of each sea past the East Blue's: a shade over the page, and how dark its border's dashes are. */
    static final int[] WATER = {0, 0x1CE8B64A, 0x30D2453F};

    /** The seas: each one's water, a row at a time, and the dashed border where it starts (its names: {@link #seaNames}). */
    static void seas(UiCanvas c, LogbookView.Layout l, LogbookView.State s, int[] b) {
        double ox = px(l, s, 0.0);
        double oy = py(l, s, 0.0);
        Seas.Sea[] all = Seas.Sea.values();
        for (int k = 1; k < all.length; k++) {
            double in = all[k].from / s.chartScale;
            double out = k + 1 < all.length ? all[k + 1].from / s.chartScale : Double.MAX_VALUE;
            // the page's nearest and farthest corner from the world's middle: all of it in this sea, or none
            double least = Math.hypot(Math.max(0.0, Math.max(b[0] - ox, ox - b[2])), Math.max(0.0, Math.max(b[1] - oy, oy - b[3])));
            double most = Math.hypot(Math.max(Math.abs(b[0] - ox), Math.abs(b[2] - ox)), Math.max(Math.abs(b[1] - oy), Math.abs(b[3] - oy)));
            if (least >= out || most <= in) {
                continue;
            }
            if (least >= in && most <= out) {
                c.fill(b[0], b[1], b[2], b[3], WATER[k]);
                continue;
            }
            for (int y = b[1]; y < b[3]; y += 2) {
                double dy = y + 1 - oy;
                int foot = Math.min(b[3], y + 2);
                double far = out == Double.MAX_VALUE ? Double.MAX_VALUE : Math.sqrt(Math.max(0.0, out * out - dy * dy));
                double near = Math.sqrt(Math.max(0.0, in * in - dy * dy));
                water(c, b, ox - far, ox - near, y, foot, WATER[k]);
                water(c, b, ox + near, ox + far, y, foot, WATER[k]);
            }
        }
        double way = way(l, s, b);
        for (int k = 1; k < all.length; k++) {
            double r = all[k].from / s.chartScale;
            int colour = all[k].colour & 0xFFFFFF | 0xB0000000;
            // the dashes, only those near the page: a border can be a hundred pages round
            double reach = Math.min(Math.PI, Math.hypot(b[2] - b[0], b[3] - b[1]) * 0.8 / r);
            double step = 9.0 / r;
            for (double a = Math.floor((way - reach) / step) * step; a <= way + reach; a += step) {
                for (int dot = 0; dot < 5; dot++) {
                    double at = a + dot / r;
                    int x = (int) Math.round(ox + Math.cos(at) * r);
                    int y = (int) Math.round(oy + Math.sin(at) * r);
                    if (x >= b[0] && x < b[2] && y >= b[1] && y < b[3]) {
                        c.fill(x, y, x + 1, y + 1, colour);
                    }
                }
            }
        }
    }

    /** Which way the page's middle lies from the world's (radians); north when they are the same. */
    private static double way(LogbookView.Layout l, LogbookView.State s, int[] b) {
        double mx = (b[0] + b[2]) / 2.0 - px(l, s, 0.0);
        double my = (b[1] + b[3]) / 2.0 - py(l, s, 0.0);
        return Math.hypot(mx, my) < 1.0 ? -Math.PI / 2 : Math.atan2(my, mx);
    }

    /** Both seas' names either side of each border on the page, at the spot nearest the page's middle where nothing lies in the way. */
    private static void seaNames(UiCanvas c, LogbookView.Layout l, LogbookView.State s, int[] b, List<int[]> taken) {
        Seas.Sea[] all = Seas.Sea.values();
        double way = way(l, s, b);
        for (int k = 1; k < all.length; k++) {
            double r = all[k].from / s.chartScale;
            for (int n = 0; n < 24; n++) {
                double a = way + (n + 1) / 2 * (n % 2 == 0 ? 1 : -1) * Math.min(0.26, 34.0 / r);
                int[] out = label(c, l, s, all[k], a, r, 1);
                int[] in = label(c, l, s, all[k - 1], a, r, -1);
                if (free(b, taken, out) && free(b, taken, in)) {
                    taken.add(out);
                    taken.add(in);
                    c.centered(all[k].label.toUpperCase(java.util.Locale.ROOT), (out[0] + out[2]) / 2, out[1] + 1, all[k].colour & 0xFFFFFF | 0xD0000000, true);
                    c.centered(all[k - 1].label.toUpperCase(java.util.Locale.ROOT), (in[0] + in[2]) / 2, in[1] + 1,
                        all[k - 1].colour & 0xFFFFFF | 0xD0000000, true);
                    break;
                }
            }
        }
    }

    /** Where {@code sea}'s name goes beside the border {@code r} pixels round, at the angle {@code a}: outside it (1) or inside (-1), clear of it. */
    private static int[] label(UiCanvas c, LogbookView.Layout l, LogbookView.State s, Seas.Sea sea, double a, double r, int side) {
        int w = c.width(sea.label.toUpperCase(java.util.Locale.ROOT)) / 2 + 3;
        double off = r + side * (5 + Math.abs(Math.cos(a)) * w + Math.abs(Math.sin(a)) * 6);
        int x = (int) Math.round(px(l, s, 0.0) + Math.cos(a) * off);
        int y = (int) Math.round(py(l, s, 0.0) + Math.sin(a) * off);
        return new int[] {x - w, y - 5, x + w, y + 5};
    }

    private static void water(UiCanvas c, int[] b, double x0, double x1, int y0, int y1, int argb) {
        int from = (int) Math.round(Math.max(b[0], x0));
        int to = (int) Math.round(Math.min(b[2], x1));
        if (from < to) {
            c.fill(from, y0, to, y1, argb);
        }
    }

    /** How wide a legend's ground is on the page (pixels), never too small to see. */
    static double wide(LogbookView.State s, Chart.Ground g) {
        return Math.max(9.0, g.radius() / s.chartScale);
    }

    /** What each ground takes up on the page with its name and its time under it, or over it where another's lie in the way. */
    private static List<int[]> groundBoxes(LogbookView.Layout l, LogbookView.State s, List<Chart.Ground> grounds) {
        List<int[]> out = new ArrayList<>();
        for (Chart.Ground g : grounds) {
            int x = (int) Math.round(px(l, s, g.x()));
            int y = (int) Math.round(py(l, s, g.z()));
            int r = (int) Math.ceil(wide(s, g)) + 2;
            int w = Math.max(r, 28);
            int[] under = {x - w, y - r, x + w, y + r + 21};
            out.add(out.stream().anyMatch(t -> crosses(t, under)) ? new int[] {x - w, y - r - 21, x + w, y + r} : under);
        }
        return out;
    }

    /** Where a legend may show itself: a ring that beats over a red water, the legend's mark in it, its name and its time under it. */
    static void grounds(UiCanvas c, LogbookView.Layout l, LogbookView.State s, int[] b, String hover, double time) {
        long now = System.currentTimeMillis();
        List<Chart.Ground> all = Chart.grounds(now);
        List<int[]> boxes = groundBoxes(l, s, all);
        for (int k = 0; k < all.size(); k++) {
            Chart.Ground g = all.get(k);
            double x = px(l, s, g.x());
            double y = py(l, s, g.z());
            double r = wide(s, g);
            if (x + r < b[0] || x - r > b[2] || y + r < b[1] || y - r > b[3]) {
                continue;
            }
            String kind = g.dragon() ? BossGrounds.DRAGON : BossGrounds.KRAKEN;
            int colour = BossGrounds.colour(kind) & 0xFFFFFF;
            boolean lit = ("chart:" + kind).equals(hover);
            double beat = time * 0.8 - Math.floor(time * 0.8);
            round(c, b, x, y, r, (lit ? 0x70 : 0x4A) << 24 | colour);
            edge(c, b, x, y, r, 0xFF000000 | colour);
            edge(c, b, x, y, r + 1.0 + beat * 7.0, (int) Math.round(200 * (1.0 - beat)) << 24 | colour);
            int cx = (int) Math.round(x);
            int cy = (int) Math.round(y);
            if (cx - 5 > b[0] && cx + 5 < b[2] && cy - 5 > b[1] && cy + 5 < b[3]) {
                c.centered(Glyph.BOSS.toString(), cx, cy - 4, 0xFFFFFFFF, true);
            }
            int[] box = boxes.get(k);
            int top = box[3] - cy > cy - box[1] ? box[3] - 19 : box[1] + 1;
            String name = BossGrounds.name(kind);
            int w = c.width(name) / 2 + 1;
            if (cx - w > b[0] && cx + w < b[2] && top > b[1] && top + 19 < b[3]) {
                c.centered(name, cx, top, 0xFF000000 | colour, true);
                long left = Math.max(0L, g.ends() - now) / 1000L;
                c.centered(left / 60 + ":" + (left % 60 < 10 ? "0" : "") + left % 60, cx, top + 10, 0xFFF4F1E4, true);
            }
        }
    }

    /** What each stronghold takes up on the page with its warlord's name under it. */
    private static List<int[]> holdBoxes(LogbookView.Layout l, LogbookView.State s) {
        List<int[]> out = new ArrayList<>();
        for (Chart.Hold h : Chart.holds()) {
            int x = (int) Math.round(px(l, s, h.x()));
            int y = (int) Math.round(py(l, s, h.z()));
            out.add(new int[] {x - 30, y - 9, x + 30, y + 28});
        }
        return out;
    }

    /** The warlords' strongholds: a little keep in its lord's colour, his name under it, and how long yet he is away once beaten. */
    static void holds(UiCanvas c, LogbookView.Layout l, LogbookView.State s, int[] b, String hover) {
        long now = System.currentTimeMillis();
        List<int[]> grounds = groundBoxes(l, s, Chart.grounds(now)); // a legend's mark comes and goes: a name gives way to it
        for (Chart.Hold h : Chart.holds()) {
            int x = (int) Math.round(px(l, s, h.x()));
            int y = (int) Math.round(py(l, s, h.z()));
            if (x - 9 <= b[0] || x + 9 >= b[2] || y - 9 <= b[1] || y + 9 >= b[3]) {
                continue;
            }
            boolean away = h.back() > now;
            int colour = away ? 0xFF8D8A80 : 0xFF000000 | h.who().glow;
            int ink = ("chart:hold:" + h.who().key).equals(hover) ? 0xFFFFFFFF : 0xFF1B1712;
            keep(c, x, y, 1, ink);
            keep(c, x, y, 0, colour);
            c.fill(x - 1, y + 2, x + 1, y + 6, 0xFF1B1712);
            String name = h.who().label.substring(h.who().label.lastIndexOf(". ") + 1).trim();
            int w = Math.max(c.width(name) / 2, 14) + 1;
            boolean paid = !away && h.pays() > now;
            int[] under = {x - w, y + 9, x + w, y + (away || paid ? 28 : 18)};
            if (x - w > b[0] && x + w < b[2] && y + 28 < b[3] && grounds.stream().noneMatch(t -> crosses(t, under))) {
                c.centered(name, x, y + 9, colour, true);
                if (away) {
                    long left = (h.back() - now) / 1000L;
                    c.centered(left / 60 + ":" + (left % 60 < 10 ? "0" : "") + left % 60, x, y + 19, 0xFFF4F1E4, true);
                } else if (paid) {
                    c.centered("paid", x, y + 19, 0xFFB9B2A0, true); // his chest for this player rests; the keep's own words say how long yet
                }
            }
        }
    }

    /** A keep eleven pixels wide with a tower either side, {@code more} pixels bigger all round. */
    private static void keep(UiCanvas c, int x, int y, int more, int argb) {
        c.fill(x - 4 - more, y - 1 - more, x + 4 + more, y + 6 + more, argb);
        for (int side = -1; side <= 1; side += 2) {
            c.fill(x + side * 5 - 2 - more, y - 5 - more, x + side * 5 + 1 + more, y + 6 + more, argb);
        }
        c.fill(x - 2 - more, y - 3 - more, x + 2 + more, y + more, argb);
    }

    /** A filled circle and a circle's line of enough corners to be round at any size. */
    private static void round(UiCanvas c, int[] b, double x, double y, double r, int argb) {
        int n = 40;
        double[] xs = new double[n];
        double[] ys = new double[n];
        for (int k = 0; k < n; k++) {
            xs[k] = x + Math.cos(Math.PI * 2 * k / n) * r;
            ys[k] = y + Math.sin(Math.PI * 2 * k / n) * r;
        }
        poly(c, b, xs, ys, argb);
    }

    private static void edge(UiCanvas c, int[] b, double x, double y, double r, int argb) {
        int n = (int) Math.max(16, Math.min(400, r * 5.6));
        int lastX = Integer.MIN_VALUE;
        int lastY = Integer.MIN_VALUE;
        for (int k = 0; k < n; k++) {
            int ax = (int) Math.round(x + Math.cos(Math.PI * 2 * k / n) * r);
            int ay = (int) Math.round(y + Math.sin(Math.PI * 2 * k / n) * r);
            if ((ax != lastX || ay != lastY) && ax >= b[0] && ax < b[2] && ay >= b[1] && ay < b[3]) {
                c.fill(ax, ay, ax + 1, ay + 1, argb);
            }
            lastX = ax;
            lastY = ay;
        }
    }

    /** The chart's own lines, a square every so many blocks, and small waves between them, all moving with the sea. */
    static void lines(UiCanvas c, LogbookView.Layout l, LogbookView.State s, int[] b, double time) {
        double every = 500.0;
        while (every / s.chartScale < 46) {
            every *= 2;
        }
        double left = midX(s) - (b[2] - b[0]) / 2.0 * s.chartScale;
        double top = midZ(s) - (b[3] - b[1]) / 2.0 * s.chartScale;
        for (double x = Math.ceil(left / every) * every; px(l, s, x) < b[2]; x += every) {
            int at = (int) Math.round(px(l, s, x));
            c.fill(at, b[1], at + 1, b[3], x == 0 ? 0x33BFE4FF : 0x16BFE4FF);
        }
        for (double z = Math.ceil(top / every) * every; py(l, s, z) < b[3]; z += every) {
            int at = (int) Math.round(py(l, s, z));
            c.fill(b[0], at, b[2], at + 1, z == 0 ? 0x33BFE4FF : 0x16BFE4FF);
        }
        double step = every / 2;
        for (double x = Math.floor(left / step) * step; px(l, s, x) < b[2]; x += step) {
            for (double z = Math.floor(top / step) * step; py(l, s, z) < b[3]; z += step) {
                long h = Double.doubleToLongBits(x * 31.7 + z * 17.3 + 5.1) * 0x9E3779B97F4A7C15L;
                h ^= h >>> 29;
                if ((h & 3) != 0) {
                    continue;
                }
                int wx = (int) Math.round(px(l, s, x + ((h >>> 8 & 255) / 255.0) * step));
                int wy = (int) Math.round(py(l, s, z + ((h >>> 16 & 255) / 255.0) * step) + Math.sin(time * 0.9 + (h >>> 24 & 7)));
                if (wx > b[0] + 1 && wx + 7 < b[2] && wy > b[1] + 1 && wy + 2 < b[3]) {
                    int ink = 0x2EA8DCF5;
                    c.fill(wx, wy + 1, wx + 2, wy + 2, ink);
                    c.fill(wx + 2, wy, wx + 4, wy + 1, ink);
                    c.fill(wx + 4, wy + 1, wx + 6, wy + 2, ink);
                }
            }
        }
    }

    /** Island {@code i} with its middle at (x, y), {@code k} blocks to a pixel, nothing outside {@code b}: the shelf, the shallows, its owner's colour round it, the beach, the grass, woods and hills, its town. */
    static void isle(UiCanvas c, int[] b, Isle i, double x, double y, double k, boolean lit, double time) {
        double r = i.radius() / k;
        coast(c, b, i, x, y, k, 150 / k + 1.5, 1.0, 0xFF174460);
        coast(c, b, i, x, y, k, 65 / k + 0.8, 1.0, 0xFF1F6480);
        int flag = flag(i);
        if (flag != 0) {
            int glow = (int) Math.round(70 + 30 * Math.sin(time * 2.2));
            coast(c, b, i, x, y, k, Math.min(5.0, 2.4 + r * 0.06) + 1.5, 1.0, glow << 24 | flag & 0xFFFFFF);
            coast(c, b, i, x, y, k, 2.0, 1.0, flag);
        } else if (lit) {
            coast(c, b, i, x, y, k, 1.6, 1.0, 0xFFF3F7FA);
        }
        coast(c, b, i, x, y, k, 0, 1.0, 0xFFE6D09A);
        if (r < 4) {
            return;
        }
        coast(c, b, i, x, y, k, 0, 0.87, i.mine() ? 0xFF8DB259 : 0xFF7DAA5C);
        coast(c, b, i, x - r * 0.04, y - r * 0.05, k, 0, 0.7, i.mine() ? 0xFF7DA34C : 0xFF6E9C51);
        // woods and hills, the same on every look: small clumps, dark at the foot, lit at the crown
        Random at = new Random(i.id() * 0x9E3779B97F4A7C15L);
        int clumps = (int) Math.min(k < 7 ? 90 : 34, (5 + i.radius() / 22) * (k < 7 ? 2.6 : 1.0));
        for (int n = 0; n < clumps; n++) {
            double a = at.nextDouble() * Math.PI * 2;
            double out = Math.sqrt(at.nextDouble()) * 0.76;
            boolean hill = at.nextInt(5) == 0;
            double d = IslandField.coast(i.shape(), a) / k * out;
            double size = Math.max(1.0, (hill ? 34 : 20) / k * (0.8 + at.nextDouble() * 0.6));
            double cx = x + Math.cos(a) * d;
            double cy = y + Math.sin(a) * d;
            if (hill && size > 1.6) {
                poly(c, b, new double[] {cx - size * 1.2, cx, cx + size * 1.2}, new double[] {cy + size * 0.6, cy - size, cy + size * 0.6}, 0xFF8D8A78);
                poly(c, b, new double[] {cx - size * 1.2, cx, cx - size * 0.1}, new double[] {cy + size * 0.6, cy - size, cy + size * 0.6}, 0xFFB0AC98);
            } else {
                blob(c, b, cx, cy + size * 0.35, size, 0xFF3F6B3A);
                blob(c, b, cx - size * 0.15, cy, size * 0.8, 0xFF578A48);
            }
        }
        if (i.town() && r > 9) {
            double tx = x + (i.townX() - i.x()) / k;
            double ty = y + (i.townZ() - i.z()) / k;
            double u = Math.max(1.0, Math.min(3.2, 26 / k));
            for (int n = 0; n < 3; n++) {
                double hx = tx + (n - 1) * u * 2.5;
                double hy = ty + (n == 1 ? -u : u * 0.6);
                box(c, b, hx - u, hy, hx + u, hy + u * 1.3, 0xFFF1E6CE);
                poly(c, b, new double[] {hx - u * 1.4, hx, hx + u * 1.4}, new double[] {hy, hy - u * 1.3, hy}, 0xFFC4523F);
            }
        }
    }

    /** The names under the islands, the picked, the owned and the largest first; one that would lie over another is left out. */
    static void names(UiCanvas c, LogbookView.Layout l, LogbookView.State s, int[] b, List<Isle> isles, String hover) {
        List<Isle> order = new ArrayList<>(isles);
        order.sort(Comparator.comparingInt((Isle i) -> ("chart:isle:" + i.id()).equals(hover) || Long.valueOf(i.id()).equals(s.chartPick) ? 0
            : i.mine() ? 1 : !i.owner().isEmpty() ? 2 : 3).thenComparing(i -> -i.radius()));
        List<int[]> taken = new ArrayList<>();
        int[] card = card(l, s);
        if (card != null) {
            taken.add(card);
        }
        for (int k = 0; k < TOOLS.length; k++) {
            taken.add(tool(l, k));
        }
        taken.add(album(l));
        if (Chart.here) {
            int ax = (int) Math.round(px(l, s, Chart.x));
            int ay = (int) Math.round(py(l, s, Chart.z));
            taken.add(new int[] {ax - 8, ay - 8, ax + 8, ay + 8});
        }
        taken.addAll(groundBoxes(l, s, Chart.grounds(System.currentTimeMillis())));
        taken.addAll(holdBoxes(l, s));
        ChartMarks.names(c, l, s, b, taken);
        for (Isle i : order) {
            boolean owned = i.mine() || !i.owner().isEmpty();
            String mark = owned ? Glyph.CROWN + " " : i.side() == IslandSide.MARINE ? Glyph.ANCHOR + " " : i.side() == IslandSide.PIRATE ? Glyph.SKULL + " " : "";
            String name = mark + i.name();
            String under = i.mine() ? "Your territory" : owned ? i.owner() + "'s" : "";
            int w = Math.max(c.width(name), c.width(under));
            double foot = IslandField.coast(i.shape(), Math.PI / 2) / s.chartScale;
            int x = (int) Math.round(px(l, s, i.x()));
            int y = (int) Math.round(py(l, s, i.z()) + Math.max(4, foot)) + 5;
            int tall = under.isEmpty() ? 9 : 19;
            double head = IslandField.coast(i.shape(), -Math.PI / 2) / s.chartScale;
            int above = (int) Math.round(py(l, s, i.z()) - Math.max(4, head)) - 5 - tall;
            int[] low = {x - w / 2 - 2, y - 1, x + w / 2 + 2, y + tall};
            int[] high = {x - w / 2 - 2, above - 1, x + w / 2 + 2, above + tall};
            // under its island, or over it where something lies in the way
            if (!free(b, taken, low)) {
                if (!free(b, taken, high)) {
                    continue;
                }
                y = above;
            }
            taken.add(y == above ? high : low);
            c.centered(name, x, y, i.mine() ? 0xFFFFE19A : 0xFFF4F1E4, true);
            if (!under.isEmpty()) {
                c.centered(under, x, y + 10, flag(i), true);
            }
        }
        for (Isle i : isles) {
            int r = (int) Math.ceil(i.radius() / s.chartScale) + 2;
            int x = (int) Math.round(px(l, s, i.x()));
            int y = (int) Math.round(py(l, s, i.z()));
            taken.add(new int[] {x - r, y - r, x + r, y + r});
        }
        seaNames(c, l, s, b, taken);
    }

    static boolean free(int[] b, List<int[]> taken, int[] box) {
        return box[0] > b[0] && box[2] < b[2] && box[1] > b[1] && box[3] < b[3] && taken.stream().noneMatch(t -> crosses(t, box));
    }

    private static boolean crosses(int[] a, int[] b) {
        return a[0] < b[2] && b[0] < a[2] && a[1] < b[3] && b[1] < a[3];
    }

    /** The player's family where each of them is (ui/FamilyView), a heart with their first name; a few of them in one place as one. */
    static void family(UiCanvas c, LogbookView.Layout l, LogbookView.State s, int[] b) {
        List<double[]> spots = new ArrayList<>();
        List<String> names = new ArrayList<>();
        List<FamilyView.Member> marks = new ArrayList<>();
        for (FamilyView.Member m : FamilyView.latest.members()) {
            if (!m.known() || !m.overworld() || m.beside() && Chart.here || m.kind() == FamilyView.FRIEND) {
                continue;
            }
            double x = px(l, s, m.x());
            double y = py(l, s, m.z());
            if (x < b[0] + 8 || x > b[2] - 8 || y < b[1] + 8 || y > b[3] - 16) {
                continue;
            }
            String first = m.name().indexOf(' ') > 0 ? m.name().substring(0, m.name().indexOf(' ')) : m.name();
            int at = 0;
            while (at < spots.size() && Math.hypot(spots.get(at)[0] - x, spots.get(at)[1] - y) > 11) {
                at++;
            }
            if (at < spots.size()) {
                names.set(at, names.get(at) + ", " + first);
            } else {
                spots.add(new double[] {x, y});
                names.add(first);
                marks.add(m);
            }
        }
        for (int i = 0; i < spots.size(); i++) {
            int x = (int) Math.round(spots.get(i)[0]);
            int y = (int) Math.round(spots.get(i)[1]);
            String name = c.fit(names.get(i), 120);
            int w = c.width(name);
            int nx = Math.max(b[0] + 3, Math.min(b[2] - 3 - w, x - w / 2));
            DeckUi.round(c, x - 7, y - 7, x + 7, y + 7, 3, 0xD0140A14);
            c.centered(marks.get(i).glyph().toString(), x + 1, y - 4, 0xFFFFFFFF, false);
            DeckUi.round(c, nx - 3, y + 8, nx + w + 3, y + 19, 2, 0xB0140A14);
            c.text(name, nx, y + 10, 0xFFFFB9CC, false);
        }
    }

    /** The player: an arrow the way they face, a ring spreading from it; off the page, at its edge, pointing to where they are. */
    static void player(UiCanvas c, LogbookView.Layout l, LogbookView.State s, int[] b, double time) {
        if (!Chart.here) {
            return;
        }
        double x = px(l, s, Chart.x);
        double y = py(l, s, Chart.z);
        boolean on = x > b[0] + 8 && x < b[2] - 8 && y > b[1] + 8 && y < b[3] - 8;
        float yaw = Chart.yaw;
        if (!on) {
            double cx = (b[0] + b[2]) / 2.0;
            double cy = (b[1] + b[3]) / 2.0;
            double dx = x - cx;
            double dy = y - cy;
            double fit = Math.min((b[2] - b[0]) / 2.0 - 12, 1.0E9) / Math.max(1.0, Math.abs(dx));
            fit = Math.min(fit, ((b[3] - b[1]) / 2.0 - 12) / Math.max(1.0, Math.abs(dy)));
            x = cx + dx * fit;
            y = cy + dy * fit;
            yaw = (float) Math.toDegrees(Math.atan2(-dx, dy));
        } else {
            double t = time * 0.55 % 1.0;
            ring(c, b, x, y, 5 + t * 13, (int) Math.round(150 * (1 - t)) << 24 | 0xFFE9A8);
        }
        arrow(c, b, x, y, yaw, 7.0, 0xFFFF5D4A, 0xFF3A0E0A);
    }

    /** An arrowhead at (x, y) pointing the way {@code yaw} faces (0 down the chart: south), {@code r} long, rimmed with {@code rim} (0: none). */
    static void arrow(UiCanvas c, int[] b, double x, double y, float yaw, double r, int argb, int rim) {
        double a = Math.toRadians(yaw);
        double fx = -Math.sin(a);
        double fy = Math.cos(a);
        for (int pass = rim == 0 ? 1 : 0; pass < 2; pass++) {
            double k = pass == 0 ? r + 2.0 : r;
            double wide = pass == 0 ? 0.86 : 0.72;
            poly(c, b, new double[] {x + fx * k, x - fx * k * 0.8 - fy * k * wide, x - fx * k * 0.3, x - fx * k * 0.8 + fy * k * wide},
                new double[] {y + fy * k, y - fy * k * 0.8 + fx * k * wide, y - fy * k * 0.3, y - fy * k * 0.8 - fx * k * wide}, pass == 0 ? rim : argb);
        }
    }

    /** How far a length on the chart is. */
    static void rule(UiCanvas c, LogbookView.State s, int[] b) {
        int[] tries = {10_000, 5_000, 2_500, 1_000, 500, 250, 100, 50};
        int blocks = 50;
        for (int t : tries) {
            if (t / s.chartScale <= 100) {
                blocks = t;
                break;
            }
        }
        int w = (int) Math.round(blocks / s.chartScale);
        int x = b[0] + 8;
        int y = b[3] - 9;
        String far = count(blocks) + " blocks";
        DeckUi.round(c, x - 4, y - 9, x + w + 9 + c.width(far), y + 6, 3, 0xA0081522);
        c.fill(x, y, x + w, y + 1, 0xFFD9E9F2);
        c.fill(x, y - 3, x + 1, y + 1, 0xFFD9E9F2);
        c.fill(x + w - 1, y - 3, x + w, y + 1, 0xFFD9E9F2);
        c.text(far, x + w + 5, y - 5, 0xFFD9E9F2, true);
    }

    /** A compass rose: eight points, the north one red. */
    static void rose(UiCanvas c, int cx, int cy, int r) {
        int[] all = {0, 0, 10_000, 10_000};
        for (int k = 0; k < 8; k++) {
            double a = Math.PI / 4 * k;
            double len = k % 2 == 0 ? r : r * 0.55;
            double fx = Math.sin(a);
            double fy = -Math.cos(a);
            double w = r * 0.17;
            poly(c, all, new double[] {cx + fx * len, cx + fy * w, cx}, new double[] {cy + fy * len, cy - fx * w, cy}, k == 0 ? 0xFFF0705E : 0xFFE9DDBD);
            poly(c, all, new double[] {cx + fx * len, cx - fy * w, cx}, new double[] {cy + fy * len, cy + fx * w, cy}, k == 0 ? 0xFFB7402F : 0xFFA99A74);
        }
        c.centered("N", cx + 1, cy - r - 9, 0xFFF4F1E4, true);
    }

    /** The card of the island picked. */
    static void read(UiCanvas c, int[] b, Isle i, String hover) {
        int flag = flag(i);
        ChartMarks.frame(c, b, flag == 0 ? DeckUi.BRASS : flag);
        DeckUi.closeButton(c, ChartMarks.close(b), "chart:close".equals(hover));
        ChartMarks.lead(c, ChartMarks.button(b, 0, 1), Marks.island(i.id()), hover);
        int low = b[3] - 23; // the button's
        int x = b[0] + 8;
        int w = b[2] - b[0] - 16;
        int y = b[1] + 8;
        y = c.wrap(i.name(), x, y, w - 12, flag == 0 ? DeckUi.TEXT : flag, 11, 2);
        String whose = i.mine() ? "Your territory" : !i.owner().isEmpty() ? "Owned by " + i.owner() : "Found by " + i.finder();
        c.text(c.fit(whose, w), x, y, DeckUi.DIM, false);
        y += 13;
        DeckUi.rule(c, x, y, b[2] - 8);
        y += 6;
        y = fact(c, "Sea", Seas.at(i.x(), i.z()).label, x, y, w);
        y = fact(c, "Land", i.mine() ? "Yours" : i.side() == IslandSide.MARINE ? "Marines" : i.side() == IslandSide.PIRATE ? "Pirates" : "Free", x, y, w);
        y = fact(c, "Across", count(Math.round(i.radius() * 2 / 10.0) * 10) + " blocks", x, y, w);
        y = fact(c, "People", i.people() > 0 ? String.valueOf(i.people()) : i.town() ? "Not met yet" : "None", x, y, w);
        if (i.mine()) {
            y = fact(c, "Tax a day", count(i.tax()), x, y, w);
        }
        if (Chart.here) {
            double dx = i.x() - Chart.x;
            double dz = i.z() - Chart.z;
            double far = Math.hypot(dx, dz);
            y = fact(c, "Distance", far < i.radius() ? "Here" : count(Math.round(far / 10) * 10) + " " + bearing(dx, dz), x, y, w);
        }
        y += 3;
        String[][] goods = {{"Made here", i.made()}, {"Wanted here", i.wanted()}};
        for (String[] g : goods) {
            if (!i.town() || g[1].isEmpty() || y + 20 > low) {
                continue;
            }
            c.text(g[0], x, y, DeckUi.BRASS_DARK, false);
            y += 10;
            y = c.wrap(g[1], x, y, w, DeckUi.TEXT, 10, Math.max(1, Math.min(2, (low - y) / 10))) + 3;
        }
    }

    static int fact(UiCanvas c, String name, String value, int x, int y, int w) {
        c.text(name, x, y, DeckUi.FAINT, false);
        String v = c.fit(value, w - c.width(name) - 6);
        c.text(v, x + w - c.width(v), y, DeckUi.TEXT, false);
        return y + 11;
    }

    /** "2,450". */
    public static String count(long n) {
        return String.format(java.util.Locale.ROOT, "%,d", n);
    }

    /** The way (dx, dz) lies: "N", "NE" (north is -z). */
    public static String bearing(double dx, double dz) {
        String[] names = {"N", "NE", "E", "SE", "S", "SW", "W", "NW"};
        return names[Math.floorMod((int) Math.round(Math.toDegrees(Math.atan2(dx, -dz)) / 45.0), 8)];
    }

    // ------------------------------------------------------------------------------------------------- shapes, held inside a box

    /** {@code i}'s outline filled: {@code share} of its coast, {@code more} pixels past it. */
    static void coast(UiCanvas c, int[] b, Isle i, double x, double y, double scale, double more, double share, int argb) {
        double[] xs = new double[SPOKES];
        double[] ys = new double[SPOKES];
        double[] shape = i.shape();
        for (int k = 0; k < SPOKES; k++) {
            double a = Math.PI * 2 * k / SPOKES;
            // the coast's own small bays, over the island's large ones
            double ragged = 1.0 + 0.035 * Math.sin(a * 9 + shape[3] * 5) + 0.025 * Math.sin(a * 14 + shape[4] * 7);
            double r = Math.max(1.5, IslandField.coast(shape, a) * ragged / scale * share + more);
            xs[k] = x + Math.cos(a) * r;
            ys[k] = y + Math.sin(a) * r;
        }
        poly(c, b, xs, ys, argb);
    }

    static void blob(UiCanvas c, int[] b, double x, double y, double r, int argb) {
        double[] xs = new double[8];
        double[] ys = new double[8];
        for (int k = 0; k < 8; k++) {
            xs[k] = x + Math.cos(Math.PI / 4 * k + 0.39) * r;
            ys[k] = y + Math.sin(Math.PI / 4 * k + 0.39) * r;
        }
        poly(c, b, xs, ys, argb);
    }

    static void ring(UiCanvas c, int[] b, double x, double y, double r, int argb) {
        for (int k = 0; k < 24; k++) {
            double a = Math.PI * 2 * k / 24;
            int px = (int) Math.round(x + Math.cos(a) * r);
            int py = (int) Math.round(y + Math.sin(a) * r);
            box(c, b, px, py, px + 1, py + 1, argb);
        }
    }

    static void box(UiCanvas c, int[] b, double x0, double y0, double x1, double y1, int argb) {
        int a0 = Math.max(b[0], (int) Math.round(x0));
        int a1 = Math.min(b[2], Math.max((int) Math.round(x0) + 1, (int) Math.round(x1)));
        int c0 = Math.max(b[1], (int) Math.round(y0));
        int c1 = Math.min(b[3], Math.max((int) Math.round(y0) + 1, (int) Math.round(y1)));
        if (a0 < a1 && c0 < c1) {
            c.fill(a0, c0, a1, c1, argb);
        }
    }

    /** Any outline filled a pixel's row at a time, nothing outside {@code b}; rows alike are filled as one. */
    static void poly(UiCanvas c, int[] b, double[] xs, double[] ys, int argb) {
        double top = Double.MAX_VALUE;
        double low = -Double.MAX_VALUE;
        for (double y : ys) {
            top = Math.min(top, y);
            low = Math.max(low, y);
        }
        int n = xs.length;
        double[] cuts = new double[n];
        int from = Math.max(b[1], (int) Math.floor(top));
        int to = Math.min(b[3], (int) Math.ceil(low));
        int[] run = {0, 0};
        int since = from;
        for (int row = from; row <= to; row++) {
            int[] span = {0, 0};
            if (row < to) {
                double y = row + 0.5;
                int count = 0;
                for (int i = 0; i < n; i++) {
                    int j = (i + 1) % n;
                    if (ys[i] <= y != ys[j] <= y) {
                        cuts[count++] = xs[i] + (y - ys[i]) / (ys[j] - ys[i]) * (xs[j] - xs[i]);
                    }
                }
                Arrays.sort(cuts, 0, count);
                if (count == 2) {
                    span = new int[] {Math.max(b[0], (int) Math.round(cuts[0])), Math.min(b[2], (int) Math.round(cuts[1]))};
                } else {
                    for (int k = 0; k + 1 < count; k += 2) {
                        int x0 = Math.max(b[0], (int) Math.round(cuts[k]));
                        int x1 = Math.min(b[2], (int) Math.round(cuts[k + 1]));
                        if (x1 > x0) {
                            c.fill(x0, row, x1, row + 1, argb);
                        }
                    }
                }
            }
            if (span[0] != run[0] || span[1] != run[1] || row == to) {
                if (run[1] > run[0]) {
                    c.fill(run[0], since, run[1], row, argb);
                }
                run = span;
                since = row;
            }
        }
    }
}
