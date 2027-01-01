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

import com.hexhaki.piece.haki.ForesightArt;

/**
 * Visual Haki's sense for what the eyes miss: an arc round the crosshair on the side a blow is coming from, when whoever throws it is out
 * of the view (behind is below). It closes in on the crosshair as the blow nears and turns from blue to red, as the ring on its thrower
 * would.
 */
public final class ForesightView {
    /** How far out of the look a blow has to come from to be told of this way (degrees to either side). */
    public static final double UNSEEN = 50.0;
    /** The arc's radius as the blow lands, what every tick left adds to it, and the most of it (GUI pixels). */
    static final double RADIUS = 28.0;
    static final double TICK = 1.5;
    static final double MOST = 60.0;
    /** Half the arc's length (degrees), and how thick it is. */
    static final double HALF = 32.0;
    static final double THICK = 4.5;
    private static final int STEPS = 14;

    private ForesightView() {
    }

    /**
     * One blow: {@code bearing} degrees from the look (0 ahead, 90 to the right, 180 behind), {@code left} ticks until it lands
     * ({@code held}: nobody can tell), {@code shown} how far it has faded in (0 to 1).
     */
    public static void arc(UiCanvas c, int width, int height, double bearing, double left, boolean held, double shown) {
        double radius = Math.min(MOST, RADIUS + TICK * (held ? 8.0 : Math.max(0.0, left)));
        int rgb = held ? ForesightArt.mix(ForesightArt.CALM, ForesightArt.DANGER, 0.5) : ForesightArt.tint(left, 1.0);
        double cx = width / 2.0;
        double cy = height / 2.0;
        for (int i = 0; i < STEPS; i++) {
            double k0 = i / (double) STEPS * 2.0 - 1.0;
            double k1 = (i + 1) / (double) STEPS * 2.0 - 1.0;
            band(c, cx, cy, bearing + k0 * HALF, bearing + k1 * HALF, radius, taper(k0), taper(k1), rgb, shown);
        }
    }

    /** Thick in its middle, to a point at both ends. */
    private static double taper(double k) {
        return Math.sqrt(Math.max(0.0, 1.0 - k * k));
    }

    private static void band(UiCanvas c, double cx, double cy, double a0, double a1, double radius, double w0, double w1, int rgb, double shown) {
        int core = (int) (235 * shown) << 24 | ForesightArt.mix(rgb, 0xFFFFFF, 0.25);
        int edge = (int) (90 * shown) << 24 | rgb;
        double[] p0 = at(cx, cy, a0, radius);
        double[] p1 = at(cx, cy, a1, radius);
        double[] in0 = at(cx, cy, a0, radius - THICK * 0.5 * w0);
        double[] in1 = at(cx, cy, a1, radius - THICK * 0.5 * w1);
        double[] out0 = at(cx, cy, a0, radius + THICK * w0);
        double[] out1 = at(cx, cy, a1, radius + THICK * w1);
        shade(c, in0, in1, p1, p0, core, core, core, core);
        shade(c, p0, p1, out1, out0, core, core, edge & 0xFFFFFF, edge & 0xFFFFFF);
    }

    private static double[] at(double cx, double cy, double degrees, double radius) {
        double a = Math.toRadians(degrees);
        return new double[] {cx + Math.sin(a) * radius, cy - Math.cos(a) * radius};
    }

    private static void shade(UiCanvas c, double[] a, double[] b, double[] d, double[] e, int ca, int cb, int cd, int ce) {
        c.shade(new float[] {(float) a[0], (float) b[0], (float) d[0], (float) e[0]}, new float[] {(float) a[1], (float) b[1], (float) d[1], (float) e[1]},
            new int[] {ca, cb, cd, ce});
    }
}
