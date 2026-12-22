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
import com.hexhaki.piece.island.Isle;
import com.hexhaki.piece.island.VoyageRules;
import com.hexhaki.piece.world.IslandField;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Sailing to one's own islands (pure). At the helm, a list of them, the nearest first, each with how far off it lies and which way
 * ({@link #draw}). Under way, the crossing: a chart over the whole screen, the ship on her dotted course from where she lay to the island,
 * the wake behind her, the name of where she is bound under it ({@link #crossing}).
 */
public final class VoyageView {
    static final int GOLD = 0xFFFFD862;
    static final int HEAD = 38;
    static final int ROW = 26;
    /** Seconds: the dark coming and going at either end of the crossing, and the way she makes before word comes that she is there. */
    public static final double DARK = 0.45;
    static final double SAIL = 6.0;
    static final double DOCK = 0.9;

    /** What the list knows: one's islands, the one picked, where the ship lies, how far the list is scrolled. */
    public static final class State {
        public final List<Isle> isles = new ArrayList<>();
        public int picked;
        public int scroll;
        public double x;
        public double z;

        public State(List<Isle> known, double x, double z) {
            this.x = x;
            this.z = z;
            for (Isle i : known) {
                if (i.mine()) {
                    this.isles.add(i);
                }
            }
            this.isles.sort(Comparator.comparingDouble(i -> Math.hypot(i.x() - x, i.z() - z)));
            // the nearest she is not off already
            while (this.picked < this.isles.size() - 1 && this.there(this.picked)) {
                this.picked++;
            }
        }

        public boolean there(int k) {
            return VoyageRules.there(this.isles.get(k), this.x, this.z);
        }

        public boolean ready() {
            return this.picked < this.isles.size() && !this.there(this.picked);
        }
    }

    public record Layout(int x0, int y0, int x1, int y1) {
        public static Layout of(int width, int height, int isles) {
            int w = Math.min(290, width - 12);
            int h = Math.min(HEAD + 12 + Math.max(3, Math.min(6, isles)) * ROW + 32, height - 12);
            return new Layout((width - w) / 2, (height - h) / 2, (width - w) / 2 + w, (height - h) / 2 + h);
        }

        int[] close() {
            return new int[] {this.x1 - 17, this.y0 + 6, this.x1 - 6, this.y0 + 17};
        }

        int foot() {
            return this.y1 - 30;
        }

        int shown() {
            return Math.max(1, (this.foot() - this.y0 - HEAD - 8) / ROW);
        }

        int[] row(int k) {
            int y = this.y0 + HEAD + 6 + k * ROW;
            return new int[] {this.x0 + 8, y, this.x1 - 12, y + ROW - 3};
        }

        int[] sail() {
            return new int[] {this.x1 - 9 - 92, this.y1 - 24, this.x1 - 9, this.y1 - 6};
        }
    }

    private VoyageView() {
    }

    public static void scroll(Layout l, State s, int by) {
        s.scroll = Math.max(0, Math.min(Math.max(0, s.isles.size() - l.shown()), s.scroll + by));
    }

    /** "close", "sail", "isle:k", or null. */
    public static String at(Layout l, State s, double x, double y) {
        if (LogbookView.inside(l.close(), x, y)) {
            return "close";
        }
        for (int k = 0; k < Math.min(l.shown(), s.isles.size() - s.scroll); k++) {
            if (LogbookView.inside(l.row(k), x, y)) {
                return "isle:" + (k + s.scroll);
            }
        }
        return !s.isles.isEmpty() && LogbookView.inside(l.sail(), x, y) ? "sail" : null;
    }

    public static void draw(UiCanvas c, Layout l, State s, String hover) {
        DeckUi.panel(c, l.x0, l.y0, l.x1, l.y1);
        DeckUi.header(c, l.x0 + 1, l.y0 + 1, l.x1 - 1, l.y0 + HEAD);
        DeckUi.badge(c, Glyph.WHEEL, l.x0 + 9, l.y0 + 8, 22, 2, 0xDDB257);
        c.bigText("Set a course", l.x0 + 37, l.y0 + 7, DeckUi.TEXT, true, 1.5F);
        c.text(s.isles.isEmpty() ? "To an island of one's own" : "Everyone aboard comes along", l.x0 + 37, l.y0 + 23, DeckUi.DIM, false);
        DeckUi.closeButton(c, l.close(), "close".equals(hover));
        if (s.isles.isEmpty()) {
            int mid = (l.x0 + l.x1) / 2;
            c.centered("No island to call home yet.", mid, l.y0 + HEAD + 26, DeckUi.TEXT, false);
            c.centered("The mayor of any town sells theirs.", mid, l.y0 + HEAD + 39, DeckUi.DIM, false);
        }
        for (int k = 0; k < Math.min(l.shown(), s.isles.size() - s.scroll); k++) {
            int n = k + s.scroll;
            Isle i = s.isles.get(n);
            int[] b = l.row(k);
            boolean there = s.there(n);
            DeckUi.card(c, b, n == s.picked, ("isle:" + n).equals(hover));
            DeckUi.symbol(c, Glyph.CROWN, b[0] + 6, b[1] + 7, 1);
            double dx = i.x() - s.x;
            double dz = i.z() - s.z;
            String far = there ? "Here" : ChartView.count(Math.round(Math.hypot(dx, dz) / 100.0) * 100) + " " + ChartView.bearing(dx, dz);
            c.text(c.fit(i.name(), b[2] - b[0] - 34 - c.width(far)), b[0] + 20, b[1] + 3, there ? DeckUi.DIM : GOLD, false);
            c.text(i.town() ? i.people() + (i.people() == 1 ? " soul" : " people") + ", " + ChartView.count(i.tax()) + " Hexes a day" : "No town", b[0] + 20, b[1] + 13,
                DeckUi.DIM, false);
            c.text(far, b[2] - 7 - c.width(far), b[1] + 8, there ? DeckUi.DIM : DeckUi.TEXT, false);
        }
        if (s.isles.size() > l.shown()) {
            DeckUi.scrollbar(c, l.x1 - 8, l.y0 + HEAD + 6, l.foot() - 4, l.shown(), s.isles.size(), s.scroll, s.isles.size() - l.shown());
        }
        DeckUi.rule(c, l.x0 + 1, l.foot(), l.x1 - 1);
        if (!s.isles.isEmpty()) {
            c.text(c.fit("Her crew rests " + VoyageRules.REST / 1200 + " minutes after.", l.sail()[0] - l.x0 - 16), l.x0 + 10, l.y1 - 19, DeckUi.FAINT, false);
        }
        DeckUi.button(c, l.sail(), "Set sail", true, s.ready(), "sail".equals(hover));
    }

    /** The key that opens the list, shown at the helm to one with an island: a cap with its letter and a word, centred at {@code cx}. */
    public static void hint(UiCanvas c, String key, int cx, int y) {
        String word = "Set a course";
        int cap = Math.max(13, c.width(key) + 8);
        int w = cap + 5 + c.width(word);
        int x = cx - w / 2;
        DeckUi.round(c, x, y, x + cap, y + 13, 2, 0xE0202B39);
        DeckUi.outline(c, x, y, x + cap, y + 13, 2, DeckUi.BRASS);
        c.text(key, x + (cap - c.width(key)) / 2 + (key.length() == 1 ? 1 : 0), y + 3, DeckUi.BRASS_LIGHT, false);
        c.text(word, x + cap + 5, y + 3, DeckUi.TEXT, true);
    }

    // ------------------------------------------------------------------------------------------------------ the crossing

    /** One under way: from where to which island, the islands about, and when (seconds since it began) word came of its end (-1: not yet). */
    public record Crossing(double x, double z, Isle to, List<Isle> about) {
    }

    /**
     * The crossing {@code age} seconds in; {@code over} seconds since its end was known (below 0: not yet), {@code in} whether she came in
     * (else it is off), {@code gone} seconds since the world could be seen again (below 0: not yet). False once nothing is left to draw.
     */
    public static boolean crossing(UiCanvas c, int w, int h, Crossing v, double age, double over, boolean in, double gone) {
        if (gone > DARK * 1.6) {
            return false;
        }
        if (age < DARK) {
            c.fill(0, 0, w, h, dark(age / DARK));
            return true;
        }
        if (gone >= 0) {
            c.fill(0, 0, w, h, dark(1.0 - gone / (DARK * 1.6)));
            return true;
        }
        chart(c, w, h, v, age, over, in);
        double veil = 1.0 - (age - DARK) / DARK;
        double end = in ? DOCK : 0.0;
        if (over >= end) {
            veil = Math.max(veil, (over - end) / DARK);
        }
        if (veil > 0) {
            c.fill(0, 0, w, h, dark(veil));
        }
        return true;
    }

    /** Seconds after its end is known before the chart is dark again, and the world may be shown. */
    public static double closed(boolean in) {
        return (in ? DOCK : 0.0) + DARK;
    }

    private static int dark(double much) {
        return (int) Math.round(255 * FamilyScene.smooth(much)) << 24 | 0x04070C;
    }

    /** How far along her course she is (0 to 1): most of the way by herself, the last of it once she is in. */
    static double way(double age, double over, boolean in) {
        double t = Math.max(0.0, age - DARK) - Math.max(0.0, over);
        double alone = 0.86 * (1.0 - Math.exp(-Math.max(0.0, t) / SAIL * 2.4));
        return over < 0 || !in ? alone : alone + (1.0 - alone) * FamilyScene.smooth(over / DOCK);
    }

    private static void chart(UiCanvas c, int w, int h, Crossing v, double age, double over, boolean in) {
        int[] all = {0, 0, w, h};
        c.gradient(0, 0, w, h, 0xFF143A54, 0xFF0A1E30);
        // both ends in sight: the island at the right third, or wherever it truly lies
        double dx = v.to.x() - v.x;
        double dz = v.to.z() - v.z;
        double far = Math.max(1.0, Math.hypot(dx, dz));
        double room = IslandField.coast(v.to.shape(), Math.atan2(-dz, -dx));
        double k = Math.max(4.0, Math.max(Math.abs(dx) / (w * 0.54), Math.abs(dz) / (h * 0.42)));
        k = Math.max(k, v.to.radius() / (h * 0.2));
        double mx = v.x + dx * 0.5;
        double mz = v.z + dz * 0.5;
        double cx = w / 2.0;
        double cy = h * 0.45;
        waves(c, w, h, mx, mz, k, age);
        for (Isle i : v.about) {
            double x = cx + (i.x() - mx) / k;
            double y = cy + (i.z() - mz) / k;
            double r = i.radius() * 1.5 / k + 10;
            if (i.id() != v.to.id() && x + r > 0 && x - r < w && y + r > 0 && y - r < h) {
                ChartView.isle(c, all, i, x, y, k, false, age);
            }
        }
        double tx = cx + (v.to.x() - mx) / k;
        double ty = cy + (v.to.z() - mz) / k;
        ChartView.isle(c, all, v.to, tx, ty, k, false, age);
        // her course: a slow bend, from where she lay to just off the coast
        double sx = cx + (v.x - mx) / k;
        double sy = cy + (v.z - mz) / k;
        double stop = Math.max(0.0, 1.0 - (room / k + 21.0) / (far / k));
        double ex = sx + (tx - sx) * stop;
        double ey = sy + (ty - sy) * stop;
        double bend = Math.min(26.0, Math.hypot(ex - sx, ey - sy) * 0.16);
        double nx = -(ey - sy);
        double ny = ex - sx;
        double nl = Math.max(1.0, Math.hypot(nx, ny));
        double qx = (sx + ex) / 2 + nx / nl * bend;
        double qy = (sy + ey) / 2 + ny / nl * bend;
        double way = way(age, over, in);
        int dots = (int) Math.max(6, Math.hypot(ex - sx, ey - sy) / 8.0);
        for (int n = 0; n <= dots; n++) {
            double t = n / (double) dots;
            double x = curve(sx, qx, ex, t);
            double y = curve(sy, qy, ey, t);
            boolean done = t < way;
            c.shape(new float[] {(float) x - 1.4F, (float) x, (float) x + 1.4F, (float) x}, new float[] {(float) y, (float) y - 1.4F, (float) y, (float) y + 1.4F},
                done ? 0x55FFE6A6 : 0xE0FFE6A6);
        }
        double x = curve(sx, qx, ex, way);
        double y = curve(sy, qy, ey, way);
        double wx = curve(sx, qx, ex, Math.min(1.0, way + 0.02)) - curve(sx, qx, ex, Math.max(0.0, way - 0.02));
        ship(c, x, y, wx < 0, age);
        c.gradient(0, h - 92, w, h - 40, 0x0004070C, 0xD804070C);
        c.fill(0, h - 40, w, h, 0xD804070C);
        String name = v.to.name();
        c.bigCentered(name, w / 2, h - 52, GOLD, true, 2.0F);
        c.centered(over >= 0 ? in ? "Land ho!" : "" : "Under sail" + ".".repeat(1 + (int) (age * 2.2) % 3), w / 2, h - 30, 0xFFD9E9F2, true);
    }

    private static double curve(double a, double q, double b, double t) {
        return (1 - t) * (1 - t) * a + 2 * (1 - t) * t * q + t * t * b;
    }

    private static void waves(UiCanvas c, int w, int h, double mx, double mz, double k, double time) {
        for (int gx = 0; gx <= w / 46 + 1; gx++) {
            for (int gy = 0; gy <= h / 30 + 1; gy++) {
                long n = (gx * 73_856_093L ^ gy * 19_349_663L) * 0x9E3779B97F4A7C15L;
                n ^= n >>> 31;
                int x = gx * 46 + (int) (n & 31) - 10;
                int y = gy * 30 + (int) (n >>> 8 & 15) + (int) Math.round(Math.sin(time * 1.1 + (n >>> 16 & 7)) * 1.4);
                int ink = 0x2EA8DCF5;
                c.fill(x, y + 1, x + 2, y + 2, ink);
                c.fill(x + 2, y, x + 4, y + 1, ink);
                c.fill(x + 4, y + 1, x + 6, y + 2, ink);
            }
        }
    }

    /** A small ship at (x, y), her bow to the right (or {@code left}), rocking, foam at her bow. */
    private static void ship(UiCanvas c, double x, double y, boolean left, double time) {
        float side = left ? -1 : 1;
        c.push();
        c.translate((float) x, (float) (y + Math.sin(time * 3.1) * 0.8));
        float lean = (float) Math.sin(time * 2.3) * 0.5F;
        shape(c, side, 0xFF20415A, -11, 5.4F, 11, 5.4F, 8, 7.2F, -8, 7.2F);
        shape(c, side, 0xFF4A2B16, -9, -1, -9.6F, -3.4F, -6, -3.4F, -5, -1, 10.5F, -2.2F, 7, 5, -6.5F, 5);
        shape(c, side, 0xFF8A5428, -8.4F, -0.2F, -8.8F, -2.6F, -6.6F, -2.6F, -5.4F, -0.2F, 9, -1.2F, 6.3F, 4.1F, -6, 4.1F);
        shape(c, side, 0xFFC98C46, -5.4F, -0.2F, 9, -1.2F, 8.5F, 0.2F, -5.6F, 1.1F);
        shape(c, side, 0xFF4A2B16, -0.6F, -15, 0.6F, -15, 0.6F, 0, -0.6F, 0);
        shape(c, side, 0xFFB9AE94, -5.6F, -13, 5.6F, -13.6F, 7.4F + lean, -8, 6.2F, -3, -5.4F, -2.6F, -3.8F + lean, -8);
        shape(c, side, 0xFFF6EFDC, -4.8F, -12.2F, 5, -12.8F, 6.6F + lean, -8, 5.5F, -3.8F, -4.5F, -3.4F, -3 + lean, -8);
        shape(c, side, 0xFFFFCE54, 0.6F, -18.6F, 0.6F, -15, -5.4F, -16.4F + lean);
        shape(c, side, 0xCCEAF6FC, 8, 5.4F, 12.5F + lean, 4.2F, 11, 6.4F, 6.5F, 6.6F);
        c.pop();
    }

    private static void shape(UiCanvas c, float side, int argb, float... at) {
        float[] xs = new float[at.length / 2];
        float[] ys = new float[at.length / 2];
        for (int k = 0; k < xs.length; k++) {
            xs[k] = at[k * 2] * side;
            ys[k] = at[k * 2 + 1];
        }
        c.shape(xs, ys, argb);
    }
}
