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

/**
 * The alert: a few large words high on the screen for something worth stopping for, on a dark ribbon that fades out to both sides (pure;
 * client/Alerts draws it, tools/preview/AlertShots previews it). A level gained: its number in gold between two gold arrows that spring up
 * and keep rising, sparks about them, the point it brings under it. An island reached: its name between two of its own small pictures. A sea
 * crossed into: its name between two helms. A legend sighted: whose, how far and which way. The
 * same ribbon carries any other news of that size (an island taken, a rank reached).
 */
public final class AlertView {
    /** What an alert is about. */
    public enum Kind {
        LEVEL(3.4, 0xFFFFD25A, null), ISLAND(4.2, 0xFFFFF3DC, Glyph.ISLAND), OWNED(5.0, 0xFFFFD25A, Glyph.CROWN),
        SEA(4.6, 0xFFCDEBFF, Glyph.WHEEL),
        LEGEND(5.0, 0xFFFF8F7A, Glyph.BOSS), RANK(5.5, 0xFFFFD25A, Glyph.POSTER),
        BOUNTY(4.6, 0xFFFFD25A, Glyph.POSTER), QUEST(4.2, 0xFFFFF3DC, Glyph.SCROLL);

        /** How long it stays (seconds), its words' colour, the picture either side of them (null: the arrows). */
        public final double length;
        final int ink;
        final Glyph picture;

        Kind(double length, int ink, Glyph picture) {
            this.length = length;
            this.ink = ink;
            this.picture = picture;
        }

        public static Kind of(int i) {
            return i >= 0 && i < values().length ? values()[i] : LEVEL;
        }
    }

    /** An alert: its large words, the line over them ("" none), the line under them and a fainter one under that. */
    public record Alert(Kind kind, String over, String title, String text, String note) {
    }

    /** Seconds the ribbon takes to open and to go. */
    static final double IN = 0.28;
    static final double OUT = 0.5;
    static final int RIM = 0x2A1A06;

    private AlertView() {
    }

    /** How much of it is there at {@code age} (0 none, 1 whole). */
    static double shown(Kind kind, double age) {
        if (age < 0.0 || age > kind.length) {
            return 0.0;
        }
        return BossIntroView.smooth(Math.min(1.0, Math.min(age / IN, (kind.length - age) / OUT)));
    }

    /** 0 to 1 with a spring past it before it settles ({@code t} 0 to 1). */
    static double spring(double t) {
        double x = Math.max(0.0, Math.min(1.0, t)) - 1.0;
        return 1.0 + 2.9 * x * x * x + 1.9 * x * x;
    }

    /** The alert at {@code age} seconds, a fifth of the way down a {@code width} by {@code height} screen. */
    public static void draw(UiCanvas c, int width, int height, Alert a, double age) {
        double on = shown(a.kind(), age);
        if (on <= 0.01) {
            return;
        }
        int cx = width / 2;
        int cy = Math.max(34, Math.round(height * 0.2F));
        boolean over = !a.over().isEmpty();
        boolean text = !a.text().isEmpty();
        boolean note = !a.note().isEmpty();
        double cap = Math.max(12.0, Math.min(24.0, height / 15.0));
        double wide = ClashFont.width(a.title()) * cap / ClashFont.CAP;
        double most = width * 0.62;
        if (wide > most) {
            cap *= most / wide;
            wide = most;
        }
        int half = (int) Math.round(Math.max(wide / 2 + 26 + cap * 3.2, Math.max(c.width(a.text()), c.width(a.note())) / 2.0 + 40));
        half = Math.min(width / 2 - 2, half);
        int y0 = cy - (int) Math.round(cap / 2) - 8 - (over ? 11 : 0);
        int y1 = cy + (int) Math.round(cap / 2) + 7 + (text ? 12 : 0) + (note ? 11 : 0);
        ribbon(c, cx, y0, y1, (int) Math.round(half * (0.35 + 0.65 * on)), on);
        int alpha = (int) Math.round(255 * on) << 24;
        if (over) {
            c.centered(a.over(), cx, y0 + 5, alpha | 0xF0CF7E, true);
        }
        // the words, dropped in a little too large
        double pop = 1.0 + 0.45 * Math.pow(1.0 - Math.min(1.0, age / 0.22), 2.0);
        double base = cy + cap / 2;
        ClashCutInView.letters(c, a.title(), cx, base + (pop - 1.0) * cap / 2, cap * pop, 0.0, alpha | a.kind().ink & 0xFFFFFF, alpha | RIM);
        // clear of the words and of the line under them
        int side = (int) Math.round(Math.max(wide / 2 + cap * 1.5, text ? c.width(a.text()) / 2.0 + cap * 1.1 : 0.0));
        for (int s = -1; s <= 1; s += 2) {
            if (a.kind().picture == null) {
                arrow(c, cx + s * side, cy, cap * 0.82, age - (s < 0 ? 0.06 : 0.14), on, s);
            } else {
                double rise = spring((age - 0.08) / 0.4);
                int size = 2;
                int top = cy - 9 + (int) Math.round((1.0 - rise) * 10 + Math.sin(age * 2.4 + s) * 1.2);
                if (age > 0.08) {
                    c.bigText(a.kind().picture.toString(), cx + s * side - 9, top + size, alpha | 0xFFFFFF, false, size);
                }
            }
        }
        int y = cy + (int) Math.round(cap / 2) + 6;
        double later = BossIntroView.smooth((age - 0.25) / 0.3) * on;
        int dim = (int) Math.round(255 * later) << 24;
        if (text && later > 0.05) {
            c.centered(a.text(), cx, y, dim | 0xFFF6E2, true);
            y += 12;
        }
        if (note && later > 0.05) {
            c.centered(c.fit(a.note(), half * 2 - 20), cx, y, dim | 0xC9B98E, true);
        }
    }

    /** The ribbon: dark in the middle, clear at both ends, a thin gold line along its top and its foot. */
    static void ribbon(UiCanvas c, int cx, int y0, int y1, int half, double on) {
        int step = 4;
        for (int x = -half; x < half; x += step) {
            double t = Math.min(1.0, Math.abs(x + step / 2.0) / half);
            double k = (1.0 - t * t) * on;
            int x0 = cx + x;
            int x1 = Math.min(cx + half, x0 + step);
            c.fill(x0, y0, x1, y1, (int) Math.round(0xC4 * k) << 24 | 0x0B1018);
            int line = (int) Math.round(0xE0 * k * (1.0 - t)) << 24 | 0xE8BE62;
            c.fill(x0, y0, x1, y0 + 1, line);
            c.fill(x0, y1 - 1, x1, y1, line);
        }
    }

    /**
     * A gold arrow pointing up at ({@code cx}, {@code cy}), {@code r} from its middle to its tip: it springs up from below at {@code age} 0,
     * then rides up and down a little, two bars rising under it and sparks round it.
     */
    static void arrow(UiCanvas c, double cx, double cy, double r, double age, double on, int side) {
        if (age <= 0.0) {
            return;
        }
        double up = spring(age / 0.42);
        double y = cy + (1.0 - up) * r * 2.6 - Math.sin(Math.max(0.0, age - 0.4) * 4.2) * 1.4;
        int a = (int) Math.round(255 * on * Math.min(1.0, age / 0.12)) << 24;
        // the bars it leaves, rising and fading one after the other
        for (int k = 0; k < 2; k++) {
            double t = ((age * 1.1 + k * 0.5) % 1.0);
            int fade = (int) Math.round(200 * on * Math.min(1.0, age * 2) * Math.sin(Math.PI * t)) << 24;
            double by = y + r * (1.75 - 0.55 * t);
            double bw = r * (0.42 - 0.08 * k);
            shape(c, cx, by, 1.0, new double[] {-bw, bw, bw, -bw}, new double[] {0, 0, r * 0.2, r * 0.2}, fade | 0xF2B93A);
        }
        double[] xs = {0, 0.98, 0.42, 0.42, -0.42, -0.42, -0.98};
        double[] ys = {-1.0, 0.08, 0.08, 1.0, 1.0, 0.08, 0.08};
        // its dark rim, its gold, the light on its left half, the glint down its edge
        shape(c, cx, y + r * 0.06, r, new double[] {0, 1.3, 0.62, 0.62, -0.62, -0.62, -1.3},
            new double[] {-1.28, 0.27, 0.27, 1.17, 1.17, 0.27, 0.27}, a | 0x4A2C06);
        shape(c, cx, y, r, xs, ys, a | 0xE9A526);
        shape(c, cx, y, r, new double[] {0, 0, -0.42, -0.42, -0.98}, new double[] {-1.0, 1.0, 1.0, 0.08, 0.08}, a | 0xFFD45E);
        shape(c, cx, y, r, new double[] {0, 0, -0.24, -0.24, -0.62}, new double[] {-0.78, -0.42, 0.06, -0.12, -0.12}, a | 0xFFF2B8);
        // a light passing over it
        double sweep = (age - 0.55) / 0.35;
        if (sweep > 0.0 && sweep < 1.0) {
            double at = -0.42 + 0.84 * sweep;
            shape(c, cx, y, r, new double[] {at - 0.1, at + 0.1, at + 0.1, at - 0.1}, new double[] {0.1, 0.1, 1.0, 1.0}, a & 0xC0000000 | 0xFFFFFF);
        }
        // sparks: small four-pointed stars that open and close about it
        for (int k = 0; k < 5; k++) {
            double born = 0.18 + k * 0.23;
            double t = (age - born) / 0.55;
            if (t > 0.0 && t < 1.0) {
                double ang = side * (0.6 + k * 1.37) - 0.4;
                double s = 3.2 * Math.sin(Math.PI * t);
                spark(c, cx + Math.cos(ang) * r * 1.65, y + Math.sin(ang) * r * 1.35, s, a | 0xFFF0B0);
            }
        }
    }

    /** A four-pointed star, {@code s} to its points. */
    static void spark(UiCanvas c, double x, double y, double s, int argb) {
        double q = 0.22;
        shape(c, x, y, s, new double[] {0, q, 1, q, 0, -q, -1, -q}, new double[] {-1, -q, 0, q, 1, q, 0, -q}, argb);
    }

    private static void shape(UiCanvas c, double cx, double cy, double k, double[] xs, double[] ys, int argb) {
        if (argb >>> 24 < 6) {
            return;
        }
        float[] x = new float[xs.length];
        float[] y = new float[ys.length];
        for (int i = 0; i < xs.length; i++) {
            x[i] = (float) (cx + xs[i] * k);
            y[i] = (float) (cy + ys[i] * k);
        }
        c.shape(x, y, argb);
    }
}
