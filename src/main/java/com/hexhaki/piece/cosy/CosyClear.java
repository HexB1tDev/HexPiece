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
 * Two heads kept out of one another (pure): how deep one is in the other as they are drawn, and the two bodies parted along a way until
 * they only touch. A cheek may lie against a cheek, never in it.
 */
final class CosyClear {
    /** So deep a cheek may be in a cheek (blocks): it reads as touching. */
    static final double TOUCH = 0.9 * CosyScene.MINE / 16.0;
    /** The farthest the two are parted for it (blocks). */
    static final double MOST = 0.62;
    private static final int HALVES = 14;

    private CosyClear() {
    }

    /** The middle of {@code body}'s head (0..2), its three half axes (3..11), lengths and all. */
    private static double[] box(double[] c, int body) {
        double[] out = new double[12];
        double[] p = new double[3];
        CosyScene.head(c, body, 0.0, -4.0, 0.0, p);
        System.arraycopy(p, 0, out, 0, 3);
        for (int i = 0; i < 3; i++) {
            CosyScene.head(c, body, i == 0 ? 4.0 : 0.0, i == 1 ? 0.0 : -4.0, i == 2 ? 4.0 : 0.0, p);
            for (int j = 0; j < 3; j++) {
                out[3 + i * 3 + j] = p[j] - out[j];
            }
        }
        return out;
    }

    /** How deep two boxes are in one another, the second moved by (r, u) (blocks; none: 0), by the axes that could part them. */
    private static double deep(double[] a, double[] b, double r, double u) {
        double x = b[0] + r - a[0];
        double y = b[1] + u - a[1];
        double z = b[2] - a[2];
        double least = 1.0E9;
        for (int i = 0; i < 15; i++) {
            double wx;
            double wy;
            double wz;
            if (i < 6) {
                double[] of = i < 3 ? a : b;
                int at = 3 + i % 3 * 3;
                wx = of[at];
                wy = of[at + 1];
                wz = of[at + 2];
            } else {
                int p = 3 + (i - 6) / 3 * 3;
                int q = 3 + (i - 6) % 3 * 3;
                wx = a[p + 1] * b[q + 2] - a[p + 2] * b[q + 1];
                wy = a[p + 2] * b[q] - a[p] * b[q + 2];
                wz = a[p] * b[q + 1] - a[p + 1] * b[q];
            }
            double l = Math.sqrt(wx * wx + wy * wy + wz * wz);
            if (l < 1.0E-5) {
                continue;
            }
            double reach = 0.0;
            for (int j = 3; j < 12; j += 3) {
                reach += Math.abs(a[j] * wx + a[j + 1] * wy + a[j + 2] * wz) + Math.abs(b[j] * wx + b[j + 1] * wy + b[j + 2] * wz);
            }
            double in = (reach - Math.abs(x * wx + y * wy + z * wz)) / l;
            if (in <= 0.0) {
                return 0.0;
            }
            least = Math.min(least, in);
        }
        return least;
    }

    /** How deep the two heads are in one another (blocks). */
    static double heads(double[] c) {
        return deep(box(c, CosyScene.HEAD), box(c, CosyScene.ME), 0.0, 0.0);
    }

    /**
     * Parts the two along (r, u), a way of length 1 from the partner to the player, no more than it takes for their heads to touch only:
     * {@code mine} of it (0 to 1) goes the player, the rest the partner. Before the hands are laid on anything.
     */
    static void part(double[] c, double r, double u, double mine) {
        double[] a = box(c, CosyScene.HEAD);
        double[] b = box(c, CosyScene.ME);
        if (deep(a, b, 0.0, 0.0) <= TOUCH) {
            return;
        }
        double near = 0.0;
        double far = MOST;
        for (int i = 0; i < HALVES; i++) {
            double mid = (near + far) * 0.5;
            if (deep(a, b, r * mid, u * mid) > TOUCH) {
                near = mid;
            } else {
                far = mid;
            }
        }
        c[CosyScene.ME] += r * far * mine;
        c[CosyScene.ME + 1] += u * far * mine;
        c[CosyScene.HEAD] -= r * far * (1.0 - mine);
        c[CosyScene.HEAD + 1] -= u * far * (1.0 - mine);
    }
}
