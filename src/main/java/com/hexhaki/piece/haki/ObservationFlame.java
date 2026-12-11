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
package com.hexhaki.piece.haki;

import com.hexhaki.piece.dragon.FireMesh;

/**
 * The owner's Observation rework ("the visual representation of the [Observation] hotkey is like little flames. So you can see the flames
 * like through walls, little flames, just really tiny ones ... just so you can see where everyone is"; their picture: two glowing dots in
 * the dark, "the red being hostile, and the one that is orange is meant to be green actually ... a little green flame. It's just a little
 * animated, but you can tell that it's a flame"): one tiny flame facing the viewer, flickering, its tip swaying, a small tongue now and then
 * rising off it and fading, in a soft glow. Pure: quads ({@link FireMesh.Sink}, alpha blended) in the plane of {@code right} and {@code up}
 * (unit vectors, the camera's), round its foot at (x, y, z), {@code size} blocks tall at rest, {@code t} seconds, {@code fade} 0 to 1.
 */
public final class ObservationFlame {
    private ObservationFlame() {
    }

    /** The red's and the green's colours (RGB): the glow round it, its edge, its body, its heart. */
    static final int[] RED = {0xFF2A14, 0xE8160A, 0xFF5A24, 0xFFE2B8};
    static final int[] GREEN = {0x3CFF4E, 0x16C832, 0x6CF552, 0xEEFFD6};

    /** Points round a teardrop's outline. */
    static final int RIM = 18;

    public static void flame(FireMesh.Sink sink, double x, double y, double z, double[] right, double[] up, double size, double t, int seed,
                             boolean hostile, double fade) {
        if (fade < 0.01 || size <= 0.0) {
            return;
        }
        int[] c = hostile ? RED : GREEN;
        double ph = (seed & 1023) * 0.731;
        double flick = 1.0 + 0.13 * Math.sin(t * 9.1 + ph) + 0.07 * Math.sin(t * 23.0 + ph * 1.7);
        double h = size * flick;
        double w = size * 0.3;
        double sway = w * (0.55 * Math.sin(t * 6.3 + ph) + 0.25 * Math.sin(t * 14.0 + ph * 0.6));
        // the glow, round the flame's middle
        disc(sink, x, y, z, right, up, 0.0, h * 0.38, size * 1.3, c[0], 0.38 * fade, 0.0);
        // the flame, its heart low in it
        drop(sink, x, y, z, right, up, 0.0, 0.0, w, h, sway, c[2], 0.95 * fade, c[1], 0.6 * fade);
        drop(sink, x, y, z, right, up, 0.0, -w * 0.12, w * 0.5, h * 0.5, sway * 0.5, c[3], fade, c[2], 0.85 * fade);
        // a small tongue rising off the tip now and then, shrinking and fading
        double cycle = 0.85;
        double u = ((t + (seed & 255) * 0.013) % cycle) / cycle;
        if (u < 0.6) {
            double k = u / 0.6;
            double tw = w * 0.36 * (1.0 - k);
            drop(sink, x, y, z, right, up, sway * 0.9 + w * 0.15 * Math.sin(t * 5.0 + ph), h * (0.85 + 0.55 * k), tw, tw * 3.0, sway * 0.2,
                c[2], 0.8 * (1.0 - k) * fade, c[1], 0.3 * (1.0 - k) * fade);
        }
    }

    /**
     * A teardrop at (ox, oy) in the flame's plane: a round foot {@code w} wide, its point {@code h} above the foot's middle, swayed {@code
     * sway} to the side at the point (less lower down); a fan from a point a quarter up, {@code inner} there fading to {@code outer} at its
     * rim.
     */
    static void drop(FireMesh.Sink sink, double x, double y, double z, double[] right, double[] up, double ox, double oy, double w, double h,
                     double sway, int inner, double innerA, int outer, double outerA) {
        if (w <= 1.0E-5 || h <= 1.0E-5) {
            return;
        }
        double[][] rim = new double[RIM][];
        int half = RIM / 2;
        // up the right side to the point, then down the left (the sides narrowing as a flame's: wide low, a long point)
        for (int i = 0; i < half; i++) {
            double s = i / (double) (half - 1);
            double v = s * s * 0.25 + s * 0.75;
            double hw = w * Math.pow(1.0 - v, 0.75) * (1.0 + 0.25 * (1.0 - v) * v);
            double cx = sway * v * v;
            rim[i] = new double[] {cx + hw, v * h};
        }
        for (int i = 0; i < half; i++) {
            double[] p = rim[half - 1 - i];
            double cx = sway * Math.pow(p[1] / h, 2);
            rim[half + i] = new double[] {2.0 * cx - p[0], p[1]};
        }
        // the round foot under them, from the left side's end round under to the right side's start
        double[][] all = new double[RIM + 7][];
        System.arraycopy(rim, 0, all, 0, RIM);
        for (int k = 0; k < 7; k++) {
            double a = Math.PI + Math.PI * (k + 1) / 8.0;
            all[RIM + k] = new double[] {w * Math.cos(a), w * 0.85 * Math.sin(a)};
        }
        double fx = sway * 0.06;
        double fy = h * 0.25;
        int n = all.length;
        for (int i = 0; i < n; i++) {
            double[] a = all[i];
            double[] b = all[(i + 1) % n];
            tri(sink, x, y, z, right, up, ox + fx, oy + fy, ox + a[0], oy + a[1], ox + b[0], oy + b[1], inner, innerA, outer, outerA);
        }
    }

    /** A soft disc (the glow): {@code inner} at its middle fading to nothing at radius {@code r}. */
    static void disc(FireMesh.Sink sink, double x, double y, double z, double[] right, double[] up, double ox, double oy, double r, int color,
                     double alpha, double edge) {
        int n = 16;
        for (int i = 0; i < n; i++) {
            double a0 = 2.0 * Math.PI * i / n;
            double a1 = 2.0 * Math.PI * (i + 1) / n;
            tri(sink, x, y, z, right, up, ox, oy, ox + r * Math.cos(a0), oy + r * Math.sin(a0), ox + r * Math.cos(a1), oy + r * Math.sin(a1),
                color, alpha, color, edge);
        }
    }

    /** One triangle of a fan (a quad with its last corner twice), its middle corner {@code inner}, its rim corners {@code outer}. */
    static void tri(FireMesh.Sink sink, double x, double y, double z, double[] right, double[] up, double ax, double ay, double bx, double by,
                    double cx, double cy, int inner, double innerA, int outer, double outerA) {
        double[] q = new double[12];
        put(q, 0, x, y, z, right, up, ax, ay);
        put(q, 1, x, y, z, right, up, bx, by);
        put(q, 2, x, y, z, right, up, cx, cy);
        put(q, 3, x, y, z, right, up, cx, cy);
        int ci = argb(inner, innerA);
        int co = argb(outer, outerA);
        sink.quad(q, new int[] {ci, co, co, co});
    }

    static void put(double[] q, int k, double x, double y, double z, double[] right, double[] up, double u, double v) {
        q[k * 3] = x + right[0] * u + up[0] * v;
        q[k * 3 + 1] = y + right[1] * u + up[1] * v;
        q[k * 3 + 2] = z + right[2] * u + up[2] * v;
    }

    static int argb(int rgb, double alpha) {
        int a = (int) Math.round(Math.max(0.0, Math.min(1.0, alpha)) * 255.0);
        return a << 24 | rgb & 0xFFFFFF;
    }

    /**
     * How tall a flame is drawn {@code distance} blocks off: tiny up close, growing slower than it shrinks with distance (it stays a small
     * dot far away instead of vanishing).
     */
    public static double size(double distance) {
        return BASE * Math.pow(Math.max(1.0, distance / NEAR), 0.75);
    }

    /** Its height up to {@link #NEAR} blocks off (blocks). */
    public static final double BASE = 0.2;
    public static final double NEAR = 8.0;
}
