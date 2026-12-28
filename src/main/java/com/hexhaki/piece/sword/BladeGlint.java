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
package com.hexhaki.piece.sword;

/**
 * The glint about a bared blade of the two highest ranks (pure; client/sword/KatanaRenderer draws it): small stars of light that open and close along the steel,
 * and a soft gleam that runs from the guard to the point now and then. Gold for a legendary blade; blue and violet in turn for a mythical one. It is light
 * alone: nothing of it is drawn on a sheathed blade, and it never hides the steel.
 */
public final class BladeGlint {
    /** The first rank that glints ({@link Katana#rank}). */
    public static final int LEGENDARY = 3;
    /** How many stars there are at a time, how long one lives and how often the gleam runs (ticks). */
    public static final int STARS = 6;
    public static final double LIFE = 26.0;
    public static final double RUNS = 74.0;
    static final double RUN = 30.0;
    /** The spikes of a star, at its widest (model px), and its heart. */
    static final double SPIKE = 1.75;
    static final double HEART = 0.17;

    private static final int GOLD = 0xFFC94D;
    private static final int PALE = 0xFFF0BE;
    private static final int BLUE = 0x6FA6FF;
    private static final int VIOLET = 0xB878FF;
    private static final int COLD = 0xEDE6FF;

    /** Where what is drawn goes: four corners (model px), the colour and how much of it at each corner. */
    public interface Ink {
        void quad(double[] a, double[] b, double[] c, double[] d, int rgb, double at, double bt, double ct, double dt);
    }

    private BladeGlint() {
    }

    /** Whether {@code katana} glints at all. */
    public static boolean of(Katana katana) {
        return katana != null && katana.rank() >= LEGENDARY;
    }

    /** The {@code i}th star's colour. */
    public static int colour(Katana katana, int i) {
        return katana.rank() == LEGENDARY ? GOLD : (i & 1) == 0 ? BLUE : VIOLET;
    }

    static int heart(Katana katana) {
        return katana.rank() == LEGENDARY ? PALE : COLD;
    }

    /** The middle of the steel {@code y} model px up from the guard. */
    static double middle(Katana katana, double y) {
        double r = katana.curveRadius();
        return r <= 0.0 ? 0.0 : r - Math.sqrt(Math.max(0.0, r * r - y * y));
    }

    /**
     * The {@code i}th star at {@code time} (ticks): where it is (x, y, z in model px), how far open (0 to 1) and how far turned (radians).
     * Every time it opens it is somewhere else along the steel, a little off it to one side or the other.
     */
    public static double[] star(Katana katana, int i, double time) {
        double t = time / LIFE + i / (double) STARS;
        long turn = (long) Math.floor(t);
        double u = t - turn;
        long seed = turn * 31L + i * 7919L + katana.ordinal() * 104729L;
        double from = katana.heel() + 1.5;
        double y = from + (katana.tip() - from - 0.4) * ((i + rnd(seed, 1)) / STARS);
        double side = rnd(seed, 2) < 0.5 ? -1.0 : 1.0;
        double open = Math.sin(Math.PI * u);
        return new double[] {middle(katana, y) + (rnd(seed, 3) - 0.5) * 1.9, y + 0.5 * u, side * (0.42 + 0.35 * rnd(seed, 4)), open * open * (0.65 + 0.35 * rnd(seed, 5)),
            0.5 * (u - 0.5) * side};
    }

    /** How brightly the steel gleams {@code y} model px up from the guard (0 to 1): a band that runs to the point, and a breath of light between. */
    public static double gleam(Katana katana, double y, double time) {
        double u = time % RUNS / RUN;
        double breath = 0.07 + 0.03 * Math.sin(time * 0.09);
        if (u >= 1.0) {
            return breath;
        }
        double from = katana.heel() - 4.0;
        double off = (y - (from + (katana.tip() + 8.0 - from) * u)) / 2.6;
        return breath + 0.5 * Math.exp(-off * off);
    }

    /** The gleam's colour now. */
    public static int gleaming(Katana katana, double time) {
        return katana.rank() == LEGENDARY ? GOLD : ((long) Math.floor(time / RUNS) & 1L) == 0L ? BLUE : VIOLET;
    }

    /** Every star at {@code time} into {@code to}. */
    public static void stars(Katana katana, double time, Ink to) {
        for (int i = 0; i < STARS; i++) {
            double[] s = star(katana, i, time);
            if (s[3] > 0.02) {
                star(s, colour(katana, i), heart(katana), to);
            }
        }
    }

    /** A star of six spikes: long ones up, down, ahead and behind, short ones out of the steel's sides; each four faces that fade out to its point. */
    private static void star(double[] s, int rgb, int heart, Ink to) {
        double cos = Math.cos(s[4]);
        double sin = Math.sin(s[4]);
        for (int k = 0; k < 6; k++) {
            double way = (k & 1) == 0 ? 1.0 : -1.0;
            int axis = k >> 1;
            double length = SPIKE * s[3] * (axis == 0 ? 0.72 : axis == 1 ? 1.0 : 0.6);
            double wide = HEART * (0.45 + 0.55 * s[3]);
            double[] tip = at(s, axis, way * length, 0.0, 0.0, cos, sin);
            for (int f = 0; f < 4; f++) {
                double a = f * Math.PI / 2.0;
                double b = a + Math.PI / 2.0;
                double[] p = at(s, axis, 0.0, wide * Math.cos(a), wide * Math.sin(a), cos, sin);
                double[] q = at(s, axis, 0.0, wide * Math.cos(b), wide * Math.sin(b), cos, sin);
                double[] m = mid(p, tip, 0.34);
                double[] n = mid(q, tip, 0.34);
                to.quad(p, q, n, m, heart, 0.95, 0.95, 0.8, 0.8);
                to.quad(m, n, tip, tip, rgb, 0.8, 0.8, 0.0, 0.0);
            }
        }
    }

    private static double[] mid(double[] a, double[] b, double t) {
        // (narrower by then than a straight spike's: a star's points are fine)
        return new double[] {a[0] + (b[0] - a[0]) * t, a[1] + (b[1] - a[1]) * t, a[2] + (b[2] - a[2]) * t};
    }

    /** A point {@code along} an axis of the star (0 x, 1 y, 2 z) and off it by {@code u} and {@code v}, the star turned in the steel's own plane. */
    private static double[] at(double[] s, int axis, double along, double u, double v, double cos, double sin) {
        double x = axis == 0 ? along : u;
        double y = axis == 1 ? along : axis == 0 ? u : v;
        double z = axis == 2 ? along : v;
        return new double[] {s[0] + x * cos - y * sin, s[1] + x * sin + y * cos, s[2] + z};
    }

    /**
     * How much sky the steel reflects at a point (view space: the eye at the origin looking down -z, y up): the eye's ray reflected off
     * the surface; the higher it goes, the more light, a soft band from just above the horizon up (so the highlight is a band that
     * slides as the blade turns, never a flat glow), plus a thin flash where the surface is seen almost edge-on (the edge catching the
     * light). 0..0.85.
     */
    public static float sky(float nx, float ny, float nz, float px, float py, float pz) {
        float nl = (float) Math.sqrt(nx * nx + ny * ny + nz * nz);
        float pl = (float) Math.sqrt(px * px + py * py + pz * pz);
        if (nl < 1.0E-6F || pl < 1.0E-6F) {
            return 0.0F;
        }
        nx /= nl;
        ny /= nl;
        nz /= nl;
        float ix = px / pl;
        float iy = py / pl;
        float iz = pz / pl;
        float d = ix * nx + iy * ny + iz * nz;
        float ry = iy - 2.0F * d * ny;
        float band = Math.max(0.0F, Math.min(1.0F, (ry - 0.12F) / 0.55F));
        float grazing = 1.0F - Math.abs(d);
        float edge = grazing > 0.9F ? (grazing - 0.9F) * 4.0F : 0.0F;
        return Math.min(0.85F, band * band * 0.7F + edge * Math.max(0.0F, ry + 0.3F));
    }

    private static double rnd(long seed, int n) {
        long h = seed * 0x9E3779B97F4A7C15L + n * 0xBF58476D1CE4E5B9L;
        h = (h ^ h >>> 30) * 0xBF58476D1CE4E5B9L;
        h = (h ^ h >>> 27) * 0x94D049BB133111EBL;
        return ((h ^ h >>> 31) >>> 11) * 0x1.0p-53;
    }
}
