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
package com.hexhaki.piece.cosy;

/**
 * An arm that reaches (pure): from its shoulder to where its hand is, bent at an elbow that points a given way, wrapped in a player skin's arm
 * as the game wraps it. The player's own arms and the spouse's are drawn with it in the scenes in bed ({@link CosyScene}).
 */
public final class CosyLimb {
    /** Takes a face: four corners (x, y, z each), four places on the skin (u, v each, of 1), its normal. */
    public interface Sink {
        void quad(double[] at, double[] uv, double nx, double ny, double nz);
    }

    /** From the shoulder to the elbow, and on to the finger tips (the model's pixels). */
    static final double UPPER = 4.0;
    static final double LOWER = 6.0;
    /** The most an arm stretches to reach (of its length). */
    static final double STRETCH = 1.32;

    /** However far it reaches, an arm keeps a little bend in its elbow (of its length, from the shoulder to the hand). */
    static final double BENT = 0.96;

    private CosyLimb() {
    }

    /** The elbow of an arm from {@code s} to {@code h}, bent toward {@code pole}; returns the arm's own depth axis with it (elbow 0..2, hand 3..5, across 6..8). */
    public static double[] bend(double[] s, double[] h, double[] pole, double px) {
        return bend(s, h, pole, UPPER * px, LOWER * px);
    }

    /** ... of a limb whose two halves are {@code l1} and {@code l2} long (blocks). */
    static double[] bend(double[] s, double[] h, double[] pole, double l1, double l2) {
        double[] d = {h[0] - s[0], h[1] - s[1], h[2] - s[2]};
        double far = Math.sqrt(dot(d, d));
        if (far < 1.0E-6) {
            d = new double[] {0.0, 0.0, -1.0};
            far = 1.0E-6;
        } else {
            unit(d);
        }
        double most = (l1 + l2) * STRETCH;
        double reach = Math.max(Math.abs(l1 - l2) * 1.3, Math.min(most, far));
        double grow = Math.max(1.0, reach / ((l1 + l2) * BENT));
        l1 *= grow;
        l2 *= grow;
        double[] p = pole.clone();
        double along = dot(p, d);
        for (int i = 0; i < 3; i++) {
            p[i] -= along * d[i];
        }
        if (dot(p, p) < 1.0E-8) {
            p = Math.abs(d[1]) < 0.9 ? new double[] {-d[0] * d[1], 1.0 - d[1] * d[1], -d[2] * d[1]} : new double[] {1.0 - d[0] * d[0], -d[1] * d[0], -d[2] * d[0]};
        }
        unit(p);
        double cos = Math.max(-1.0, Math.min(1.0, (l1 * l1 + reach * reach - l2 * l2) / (2.0 * l1 * reach)));
        double sin = Math.sqrt(1.0 - cos * cos);
        double[] out = new double[9];
        for (int i = 0; i < 3; i++) {
            out[i] = s[i] + (d[i] * cos + p[i] * sin) * l1;
            out[i + 3] = s[i] + d[i] * reach;
        }
        double[] x = cross(d, p);
        System.arraycopy(x, 0, out, 6, 3);
        return out;
    }

    /**
     * The arm ({@code right}: the right one) of a skin with {@code slim} arms or not, from the shoulder {@code s} to the hand {@code h}, its
     * elbow toward {@code pole}, {@code px} blocks to the pixel, {@code grow} pixels proud of the skin ({@code sleeve}: the skin's outer layer).
     */
    public static void arm(double[] s, double[] h, double[] pole, double px, boolean right, boolean slim, boolean sleeve, Sink to) {
        int u = right ? 40 : sleeve ? 48 : 32;
        int v = right ? sleeve ? 32 : 16 : 48;
        limb(s, bend(s, h, pole, px), 1.0, u, v, slim ? 3.0 : 4.0, 2.0, UPPER, px, sleeve, to);
    }

    /** An arm that comes in from out of the view: the hand and the lower arm as long as ever, the upper arm as long as it takes. */
    static void reach(double[] s, double[] h, double[] pole, double px, boolean right, boolean slim, boolean sleeve, Sink to) {
        double low = LOWER * px * 1.15;
        double far = Math.max(0.05, Math.sqrt((h[0] - s[0]) * (h[0] - s[0]) + (h[1] - s[1]) * (h[1] - s[1]) + (h[2] - s[2]) * (h[2] - s[2])));
        limb(s, bend(s, h, pole, Math.max(UPPER * px, far * 1.06 - low), low), 1.0, right ? 40 : sleeve ? 48 : 32, right ? sleeve ? 32 : 16 : 48, slim ? 3.0 : 4.0, 2.0,
            UPPER, px, sleeve, to);
    }

    /** The leg of a skin, from the hip {@code s} to the sole {@code h}, its knee toward {@code pole}; {@code hips}: how much wider than a player's, {@code tall} blocks to the pixel along it. */
    public static void leg(double[] s, double[] h, double[] pole, double px, double tall, double hips, boolean right, boolean over, Sink to) {
        double[] b = bend(s, h, pole, 6.0 * tall, 6.0 * tall);
        limb(s, b, -1.0, right ? 0 : over ? 0 : 16, right ? over ? 32 : 16 : 48, 4.0 * hips, 0.0, 6.0, px, over, to);
    }

    /** A bent limb of the skin's cube at ({@code u}, {@code v}); {@code back}: its joint points to the body's back (1) or its front (-1); {@code out} pixels of it are past the shoulder. */
    private static void limb(double[] s, double[] b, double back, int u, int v, double w, double out, double half, double px, boolean sleeve, Sink to) {
        double[] elbow = {b[0], b[1], b[2]};
        double[] hand = {b[3], b[4], b[5]};
        double[] x = {b[6] * back, b[7] * back, b[8] * back};
        double g = sleeve ? 0.25 : 0.0;
        double[] a1 = {elbow[0] - s[0], elbow[1] - s[1], elbow[2] - s[2]};
        double[] a2 = {hand[0] - elbow[0], hand[1] - elbow[1], hand[2] - elbow[2]};
        double l1 = unit(a1);
        double l2 = unit(a2);
        // the two halves meet mitred at the elbow, so nothing gapes or sticks out
        double[] z1 = cross(x, a1);
        double[] z2 = cross(x, a2);
        double[] mid = {a1[0] + a2[0], a1[1] + a2[1], a1[2] + a2[2]};
        unit(mid);
        double miter = Math.max(0.62, dot(mid, a1));
        double[] zm = cross(x, mid);
        double hw = (w * 0.5 + g) * px;
        double hd = (2.0 + g) * px;
        double[] top = {s[0] - a1[0] * (out + g) * px, s[1] - a1[1] * (out + g) * px, s[2] - a1[2] * (out + g) * px};
        double[] end = {hand[0] + a2[0] * g * px, hand[1] + a2[1] * g * px, hand[2] + a2[2] * g * px};
        double[][] r0 = ring(top, x, z1, hw, hd);
        double[][] r1 = ring(elbow, x, zm, hw, hd / miter);
        double[][] r2 = ring(end, x, z2, hw, hd);
        tube(r0, r1, u, v, w, 0.0, 6.0, x, z1, to);
        tube(r1, r2, u, v, w, 6.0, 12.0, x, z2, to);
        // the shoulder's cap and the finger tips
        face(to, new double[][] {r0[3], r0[2], r0[1], r0[0]}, u + 4, v, u + 4 + w, v + 4, -a1[0], -a1[1], -a1[2]);
        face(to, new double[][] {r2[0], r2[1], r2[2], r2[3]}, u + 4 + w, v, u + 4 + 2 * w, v + 4, a2[0], a2[1], a2[2]);
    }

    /** Four corners about {@code c}: front left (-x -z), front right (+x -z), back right, back left. */
    private static double[][] ring(double[] c, double[] x, double[] z, double hw, double hd) {
        double[][] out = new double[4][3];
        for (int i = 0; i < 3; i++) {
            out[0][i] = c[i] - x[i] * hw - z[i] * hd;
            out[1][i] = c[i] + x[i] * hw - z[i] * hd;
            out[2][i] = c[i] + x[i] * hw + z[i] * hd;
            out[3][i] = c[i] - x[i] * hw + z[i] * hd;
        }
        return out;
    }

    private static void tube(double[][] a, double[][] b, int u, int v, double w, double from, double until, double[] x, double[] z, Sink to) {
        double v0 = v + 4 + from;
        double v1 = v + 4 + until;
        face(to, new double[][] {a[0], a[1], b[1], b[0]}, u + 4, v0, u + 4 + w, v1, -z[0], -z[1], -z[2]);
        face(to, new double[][] {a[2], a[3], b[3], b[2]}, u + 8 + w, v0, u + 8 + 2 * w, v1, z[0], z[1], z[2]);
        face(to, new double[][] {a[3], a[0], b[0], b[3]}, u, v0, u + 4, v1, -x[0], -x[1], -x[2]);
        face(to, new double[][] {a[1], a[2], b[2], b[1]}, u + 4 + w, v0, u + 8 + w, v1, x[0], x[1], x[2]);
    }

    private static void face(Sink to, double[][] p, double u0, double v0, double u1, double v1, double nx, double ny, double nz) {
        double e = 0.02;
        to.quad(new double[] {p[0][0], p[0][1], p[0][2], p[1][0], p[1][1], p[1][2], p[2][0], p[2][1], p[2][2], p[3][0], p[3][1], p[3][2]},
            new double[] {(u0 + e) / 64, (v0 + e) / 64, (u1 - e) / 64, (v0 + e) / 64, (u1 - e) / 64, (v1 - e) / 64, (u0 + e) / 64, (v1 - e) / 64}, nx, ny, nz);
    }

    static double dot(double[] a, double[] b) {
        return a[0] * b[0] + a[1] * b[1] + a[2] * b[2];
    }

    static double[] cross(double[] a, double[] b) {
        return new double[] {a[1] * b[2] - a[2] * b[1], a[2] * b[0] - a[0] * b[2], a[0] * b[1] - a[1] * b[0]};
    }

    /** {@code a} made one long; what it was. */
    static double unit(double[] a) {
        double l = Math.sqrt(dot(a, a));
        if (l > 1.0E-9) {
            a[0] /= l;
            a[1] /= l;
            a[2] /= l;
        }
        return l;
    }
}
