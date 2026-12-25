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
package com.hexhaki.piece;

/**
 * A woman's curves (pure): her torso drawn in at the waist and out again at the hips, her legs narrower towards the ankles. The boxes of the
 * player's model stay boxes, each of their faces only cut across into a few straight slices. A face is known by the place of its paint on the
 * skin (the torso's and the legs', both layers), and moved along its own edges, so it is the same in every pose and on whatever the model
 * is drawn with. Shoulders, chest, arms and head are never touched.
 */
public final class Curves {
    /** Down the torso (model pixels from the shoulders): its breadth and its depth there, of the box's. */
    static final float[][] TORSO = {{0.0F, 1.0F, 1.0F}, {5.8F, 1.0F, 1.0F}, {7.0F, 0.91F, 0.95F}, {8.2F, 0.82F, 0.89F}, {9.2F, 0.85F, 0.91F},
        {10.4F, 0.98F, 1.0F}, {11.4F, 1.08F, 1.06F}, {12.0F, 1.09F, 1.06F}};
    /** ... down a leg, from the hip to the ankle. */
    static final float[][] LEG = {{0.0F, 1.08F, 1.06F}, {2.5F, 1.08F, 1.06F}, {5.6F, 0.95F, 0.97F}, {8.0F, 0.94F, 0.98F}, {10.2F, 0.85F, 0.88F},
        {12.0F, 0.84F, 0.88F}};
    private static final int NONE = 0;
    private static final int BODY = 1;
    private static final int RIGHT = 2;
    private static final int LEFT = 3;

    private Curves() {
    }

    /** One slice of a face: its corners in the order of the face's own, each its place and how far along the face it is (first to second corner, first to last). */
    @FunctionalInterface
    public interface Slice {
        void give(double[][] corners);
    }

    /** What is drawn on the skin at texel ({@code u}, {@code v}), and the row its sides begin at (both layers). */
    private static int[] part(double u, double v) {
        if (v >= 16 && v < 48) {
            int top = v < 32 ? 16 : 32;
            return u < 16 ? new int[] {RIGHT, 0, top + 4, top == 32 ? 1 : 0} : u < 40 && u >= 16 ? new int[] {BODY, 16, top + 4, top == 32 ? 1 : 0} : new int[] {NONE};
        }
        if (v >= 48 && v < 64 && u < 32) {
            return new int[] {LEFT, u < 16 ? 0 : 16, 52, u < 16 ? 1 : 0};
        }
        return new int[] {NONE};
    }

    /** The breadth ({@code which} 1) or the depth (2) at {@code y} down {@code table}, {@code much} (0..1) of it. */
    static double at(float[][] table, double y, int which, double much) {
        double v = table[table.length - 1][which];
        for (int i = 0; i + 1 < table.length; i++) {
            if (y <= table[i + 1][0]) {
                double t = Math.max(0.0, (y - table[i][0]) / (table[i + 1][0] - table[i][0]));
                v = table[i][which] + (table[i + 1][which] - table[i][which]) * t;
                break;
            }
        }
        return 1.0 + (v - 1.0) * much;
    }

    /**
     * The face with corners {@code p} (places in any frame) painted from {@code uv} (0..1 of a 64-unit skin), given on in its slices.
     * {@code much}: how much of the curves she has (0 to 1); {@code torso}: how much wider her torso is drawn than the model's; {@code hips},
     * {@code deep}: her legs. False, and nothing given, for a face that stays as it is.
     */
    public static boolean lay(double[][] p, double[][] uv, double much, double torso, double hips, double deep, Slice to) {
        double cu = 0.0;
        double cv = 0.0;
        for (double[] c : uv) {
            cu += c[0] * 16.0;
            cv += c[1] * 16.0;
        }
        int[] part = part(cu, cv);
        if (part[0] == NONE || much <= 0.0) {
            return false;
        }
        boolean body = part[0] == BODY;
        float[][] table = body ? TORSO : LEG;
        int wide = body ? 8 : 4;
        double across = cu - part[1];
        boolean cap = cv < part[2];
        double low = Double.MAX_VALUE;
        double high = -Double.MAX_VALUE;
        for (double[] c : uv) {
            low = Math.min(low, c[1] * 64.0 - part[2]);
            high = Math.max(high, c[1] * 64.0 - part[2]);
        }
        if (body && (cap ? across < 4 + wide : high <= TORSO[1][0])) {
            return false; // the shoulders and the chest
        }
        // which way the paint runs over the face: across it from the first corner to the second, or to the last
        boolean plain = Math.abs(uv[1][0] - uv[0][0]) + Math.abs(uv[2][0] - uv[3][0]) >= Math.abs(uv[3][0] - uv[0][0]) + Math.abs(uv[2][0] - uv[1][0]);
        double[] eu = edge(p, uv, 0, plain);
        double[] ev = edge(p, uv, 1, !plain);
        if (eu == null || ev == null) {
            return false;
        }
        double grow = part[3] * 0.25;
        double px = length(ev) * (cap ? 1.0 : 12.0 / (12.0 + 2.0 * grow)); // a model pixel in this frame, as tall as the model is drawn
        double sx = body ? torso : hips;
        double sz = body ? 1.0 : deep;
        double[] out = {ev[1] * eu[2] - ev[2] * eu[1], ev[2] * eu[0] - ev[0] * eu[2], ev[0] * eu[1] - ev[1] * eu[0]};
        double n = length(out);
        if (!(n > 1.0E-12)) {
            return false;
        }
        for (int i = 0; i < 3; i++) {
            out[i] /= n;
        }
        // 0 its right side, 1 the front, 2 its left side, 3 the back; a cap is under it or on it
        int side = cap ? -1 : across < 4 ? 0 : across < 4 + wide ? 1 : across < 8 + wide ? 2 : 3;
        double middle = part[1] + (cap ? (across < 4 + wide ? 4 + wide * 0.5 : 4 + wide * 1.5) : side == 0 ? 2 : side == 1 ? 4 + wide * 0.5 : side == 2 ? 6 + wide : 8 + wide * 1.5);
        double capY = across < 4 + wide ? 0.0 : 12.0;
        // the heights it is cut at, along the way its paint goes down
        double[] cuts = new double[table.length + 2];
        int count = 0;
        cuts[count++] = 0.0;
        double v0 = (plain ? uv[0][1] + uv[1][1] : uv[0][1] + uv[3][1]) * 32.0 - part[2];
        double v1 = (plain ? uv[3][1] + uv[2][1] : uv[1][1] + uv[2][1]) * 32.0 - part[2];
        if (!cap && Math.abs(v1 - v0) > 0.01) {
            for (int k = 0; k < table.length; k++) {
                double t = (table[v1 > v0 ? k : table.length - 1 - k][0] - v0) / (v1 - v0);
                if (t > cuts[count - 1] + 0.004 && t < 0.996) {
                    cuts[count++] = t;
                }
            }
        }
        cuts[count++] = 1.0;
        for (int k = 0; k + 1 < count; k++) {
            double[][] st = plain ? new double[][] {{0, cuts[k]}, {1, cuts[k]}, {1, cuts[k + 1]}, {0, cuts[k + 1]}}
                : new double[][] {{cuts[k], 0}, {cuts[k + 1], 0}, {cuts[k + 1], 1}, {cuts[k], 1}};
            double[][] slice = new double[4][5];
            for (int c = 0; c < 4; c++) {
                double s = st[c][0];
                double t = st[c][1];
                double u = mix(uv, 0, s, t) * 64.0;
                double v = mix(uv, 1, s, t) * 64.0;
                double y = cap ? capY : v - part[2];
                double w = at(table, y, 1, much) - 1.0;
                double d = at(table, y, 2, much) - 1.0;
                double x = u - middle;
                double along;
                double off = 0.0;
                double down = 0.0;
                if (cap) {
                    along = x * outer(part[0], x < 0.0, w);
                    down = (v - (part[2] - 2)) * d;
                } else if (side == 1 || side == 3) {
                    along = x * outer(part[0], x < 0.0 == (side == 1), w);
                    off = d * (2.0 + grow) * sz;
                } else {
                    along = x * d;
                    off = outer(part[0], side == 0, w) * (wide * 0.5 + grow) * sx;
                }
                for (int i = 0; i < 3; i++) {
                    slice[c][i] = mix(p, i, s, t) + eu[i] * along + ev[i] * down + out[i] * off * px;
                }
                slice[c][3] = s;
                slice[c][4] = t;
            }
            to.give(slice);
        }
        return true;
    }

    /** Whether the face painted from {@code uv} is one of the upper half of a torso alone: a box laid over the chest, not the whole of one. */
    public static boolean chest(double[][] uv) {
        double u = 0.0;
        double v = 0.0;
        double high = 0.0;
        for (double[] c : uv) {
            u += c[0] * 16.0;
            v += c[1] * 16.0;
            high = Math.max(high, c[1] * 64.0);
        }
        int[] part = part(u, v);
        return part[0] == BODY && v > part[2] && high <= part[2] + 6.05;
    }

    /** The heights a body's torso, or its legs, change their breadth at (model pixels down the part), none of its two ends. */
    public static float[] heights(boolean torso) {
        float[][] table = torso ? TORSO : LEG;
        float[] out = new float[table.length - 2];
        for (int i = 0; i < out.length; i++) {
            out[i] = table[i + 1][0];
        }
        return out;
    }

    /** A point of the torso's clothes (its part's frame, model pixels) as far out as the torso under it is there. */
    public static void torso(float[] p, double much) {
        p[0] *= (float) at(TORSO, p[1], 1, much);
        p[2] *= (float) at(TORSO, p[1], 2, much);
    }

    /** ... of a leg's ({@code right}: the right one, its outer side towards -x). */
    public static void leg(float[] p, boolean right, double much) {
        p[0] *= (float) (1.0 + outer(right ? RIGHT : LEFT, p[0] < 0.0F, at(LEG, p[1], 1, much) - 1.0));
        p[2] *= (float) at(LEG, p[1], 2, much);
    }

    /** What a leg gains towards the other one is nothing: the two would be in each other. {@code right}: on the right side of the part. */
    private static double outer(int part, boolean right, double w) {
        return part == BODY || part == RIGHT == right ? w : Math.min(w, 0.0);
    }

    /** What one texel across ({@code axis} 0) or down (1) is in the face's own frame; {@code first}: it runs from the first corner to the second. */
    private static double[] edge(double[][] p, double[][] uv, int axis, boolean first) {
        int[][] ends = first ? new int[][] {{0, 1}, {3, 2}} : new int[][] {{0, 3}, {1, 2}};
        double[] e = new double[3];
        for (int[] end : ends) {
            double texels = (uv[end[1]][axis] - uv[end[0]][axis]) * 64.0;
            if (Math.abs(texels) < 0.01) {
                return null;
            }
            for (int i = 0; i < 3; i++) {
                e[i] += (p[end[1]][i] - p[end[0]][i]) / texels * 0.5;
            }
        }
        return e;
    }

    private static double length(double[] a) {
        return Math.sqrt(a[0] * a[0] + a[1] * a[1] + a[2] * a[2]);
    }

    /** {@code c}'s {@code k}th between its four corners: {@code s} from the first to the second, {@code t} from the first to the last. */
    public static double mix(double[][] c, int k, double s, double t) {
        return (c[0][k] * (1.0 - s) + c[1][k] * s) * (1.0 - t) + (c[3][k] * (1.0 - s) + c[2][k] * s) * t;
    }
}
