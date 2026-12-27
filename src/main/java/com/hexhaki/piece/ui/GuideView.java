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

/**
 * The way to what a player is led to (island/Chart.follow), in the world itself (pure): a small sign that hangs over the spot at the height
 * of the horizon, how far it is under it, its name while they look its way; at the edge of the screen, pointing round to it, while they do
 * not. It keeps to the upper part of the view, clear of the crosshair, and is gone once they are there.
 */
public final class GuideView {
    /** Nearer than this it is gone, and it fades from this far (blocks). */
    static final double THERE = 6.0;
    static final double NEAR = 14.0;
    /** The part of the screen's height it keeps to. */
    static final double TOP = 0.13;
    static final double LOW = 0.40;
    static final int EDGE = 16;

    private GuideView() {
    }

    /**
     * Where a spot {@code to} from the eye is in the view of a camera that looks along {@code look}, whose top is {@code up} and whose left is
     * {@code left} (each one long), {@code fov} degrees high and {@code aspect} times as wide: {right of the middle, above the middle (each
     * -1 to 1 on the screen), 1 before the eye or -1 behind it}.
     */
    public static double[] place(double[] to, double[] look, double[] up, double[] left, double fov, double aspect) {
        double deep = along(to, look);
        double k = Math.tan(Math.toRadians(fov / 2.0)) * Math.max(1.0E-6, Math.abs(deep));
        return new double[] {-along(to, left) / k / aspect, along(to, up) / k, deep > 0 ? 1 : -1};
    }

    private static double along(double[] a, double[] b) {
        return a[0] * b[0] + a[1] * b[1] + a[2] * b[2];
    }

    /** {@code to} shown to somebody {@code far} blocks from it whose view has it at {@code at} ({@link #place}). */
    public static void draw(UiCanvas c, int width, int height, Chart.Goal to, double far, double[] at, double time) {
        if (far < THERE) {
            return;
        }
        double there = Math.min(1.0, (far - THERE) / (NEAR - THERE));
        double x = width / 2.0 * (1.0 + at[0]);
        boolean on = at[2] > 0 && x > EDGE && x < width - EDGE;
        double y = Math.max(height * TOP, Math.min(height * LOW, height / 2.0 * (1.0 - at[1]) - 18.0));
        if (!on) {
            x = at[0] > 0 ? width - EDGE : EDGE;
            y = height * LOW;
        }
        // the nearer the middle of the view, the plainer it reads
        double middle = on ? Math.max(0.0, 1.0 - Math.abs(at[0]) / 0.22) : 0.0;
        int alpha = (int) Math.round(255 * there * (on ? 0.74 + 0.26 * middle : 0.92));
        if (alpha < 8) {
            return;
        }
        int ink = alpha << 24;
        int cx = (int) Math.round(x);
        int cy = (int) Math.round(y + (on ? Math.sin(time * 2.2) * 0.8 : 0.0));
        int colour = to.colour() & 0xFFFFFF;
        DeckUi.round(c, cx - 7, cy - 7, cx + 7, cy + 7, 3, ink | colour);
        DeckUi.round(c, cx - 6, cy - 6, cx + 6, cy + 6, 2, ink | 0x141C27);
        if (on) {
            for (int k = 0; k < 4; k++) {
                c.fill(cx - 3 + k, cy + 7 + k, cx + 4 - k, cy + 8 + k, ink | colour);
            }
        } else {
            int side = at[0] > 0 ? 1 : -1;
            for (int k = 0; k < 5; k++) {
                int from = cx + side * (8 + k);
                c.fill(Math.min(from, from + side), cy - 4 + k, Math.max(from, from + side), cy + 5 - k, ink | colour);
            }
        }
        c.centered(to.glyph().toString(), cx + 1, cy - 4, ink | 0xFFFFFF, false);
        String away = far >= 10_000 ? ChartView.count(Math.round(far / 1000)) + "k" : ChartView.count(far < 200 ? Math.round(far) : Math.round(far / 10) * 10);
        int half = c.width(away) / 2 + 1;
        int tx = Math.max(3 + half, Math.min(width - 3 - half, cx));
        c.centered(away, tx, cy + (on ? 13 : 10), ink | 0xF4F1E4, true);
        if (middle > 0.05) {
            c.centered(c.fit(to.name(), 150), cx, cy - 19, (int) Math.round(alpha * middle) << 24 | colour, true);
        }
    }
}
