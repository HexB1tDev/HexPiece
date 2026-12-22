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
package com.hexhaki.piece.gomu;

import com.hexhaki.piece.dragon.FireMesh;

/**
 * A rubber arm stretched from the shoulder to the fist, in the player's own skin: the game's square arm where it leaves the shoulder,
 * rounding into a rope of rubber that thins as it stretches and flares into the wrist of the ballooned fist. The upper arm keeps the
 * skin's sleeve at its own size and only the forearm's skin stretches, so a sleeve is never pulled out fifty blocks. Pulled into the
 * shoulder it folds into pleats. With Armament on, the black climbs the forearm from the fist. Pure: vertices with their place in the
 * skin's 64 by 64 sheet and a colour the skin is multiplied by.
 */
public final class GomuArm {
    private GomuArm() {
    }

    /** Where the quads go: four corners (x, y, z), their outward ways, their places in the skin (texels), the colours they multiply. */
    public interface Skin {
        void quad(double[] xyz, double[] normals, float[] uv, int[] rgb);
    }

    /** One texel of the player's model in blocks (the game draws players at 15/16). */
    public static final double TEXEL = 0.0625 * 0.9375;
    /** The upper arm drawn at its own size (blocks, and the skin rows it shows), then the row the stretched forearm runs through. */
    static final double SLEEVE = 0.41;
    static final double SLEEVE_ROWS = 7.0;
    static final double FOREARM_ROWS = 8.2;
    /** The coat's black over the skin, and how much of the arm behind the fist it covers (blocks), its edge fading over so much. */
    static final int COAT = 0x15151A;
    static final double COATED = 1.3;
    static final double COAT_EDGE = 0.5;

    /** For the next arms: how thick beside a whole one, and rounded even with few faces (the first person's many arms at once). */
    public static double thickness = 1.0;
    /** A single arm beside the eye: thinner, so it leaves the view open. */
    public static final double NEAR = 0.8;
    static boolean soft;

    static final int MOST = 40;
    static final double[] PATH = new double[(MOST + 1) * 3];
    static final double[] DIST = new double[MOST + 1];
    static final double[] UU = new double[MOST + 1];
    static final int AROUND = 16;
    static final double[] RING_A = new double[(AROUND + 1) * 3];
    static final double[] RING_B = new double[(AROUND + 1) * 3];
    static final double[] NORM_A = new double[(AROUND + 1) * 3];
    static final double[] NORM_B = new double[(AROUND + 1) * 3];
    static final double[] Q = new double[12];
    static final double[] N = new double[12];
    static final float[] UV = new float[8];
    static final int[] C = new int[4];

    /** How the arm hangs between its ends: bowed ({@code bx}, {@code by}, {@code bz} at its middle), and a wave running along it. */
    public static final class Shape {
        public double bx;
        public double by;
        public double bz;
        /** The wave's height (blocks), how many of them, where it is now (radians). */
        public double wave;
        public double waves = 2.0;
        public double phase;

        public Shape clear() {
            this.bx = 0.0;
            this.by = 0.0;
            this.bz = 0.0;
            this.wave = 0.0;
            this.waves = 2.0;
            this.phase = 0.0;
            return this;
        }
    }

    /**
     * The arm from the shoulder ({@code s}) to the wrist ({@code e}), {@code up} the way the back of the arm faces (made square to the
     * arm), a {@code left} arm or a right one, a {@code slim} skin's (3 texels wide), the skin's {@code outer} layer or its own;
     * {@code wrist} the radius it flares to at its end; {@code coat} how much Armament is on (0 to 1); {@code few}: fewer faces (many
     * arms at once).
     */
    public static void arm(Skin sink, double[] s, double[] e, double[] up, Shape shape, boolean left, boolean slim, boolean outer, double wrist,
                           double coat, boolean few) {
        double dx = e[0] - s[0];
        double dy = e[1] - s[1];
        double dz = e[2] - s[2];
        double len = Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (len < 0.02) {
            return;
        }
        dx /= len;
        dy /= len;
        dz /= len;
        // the wave swings up and down, square to the arm
        double d = up[0] * dx + up[1] * dy + up[2] * dz;
        double ux = up[0] - dx * d;
        double uy = up[1] - dy * d;
        double uz = up[2] - dz * d;
        double ul = Math.sqrt(ux * ux + uy * uy + uz * uz);
        if (ul < 1.0E-5) {
            boolean flat = Math.abs(dy) > 0.9;
            ux = flat ? 1.0 : 0.0;
            uy = flat ? 0.0 : 1.0;
            uz = 0.0;
            d = ux * dx + uy * dy + uz * dz;
            ux -= dx * d;
            uy -= dy * d;
            uz -= dz * d;
            ul = Math.sqrt(ux * ux + uy * uy + uz * uz);
        }
        ux /= ul;
        uy /= ul;
        uz /= ul;
        double funnel = Math.max(1.0E-3, Math.min(2.4 * wrist, 0.6 * len));
        double bend = Math.sqrt(shape.bx * shape.bx + shape.by * shape.by + shape.bz * shape.bz);
        boolean curved = bend > 0.02 || shape.wave > 0.01;
        boolean pressed = len < 0.62;
        int n = places(len, funnel, curved, pressed, few);
        for (int j = 0; j <= n; j++) {
            double u = UU[j];
            double hang = 4.0 * u * (1.0 - u);
            double w = shape.wave * Math.sin(Math.PI * u) * Math.sin(shape.phase - u * shape.waves * Math.PI * 2.0);
            PATH[j * 3] = s[0] + dx * len * u + shape.bx * hang + ux * w;
            PATH[j * 3 + 1] = s[1] + dy * len * u + shape.by * hang + uy * w;
            PATH[j * 3 + 2] = s[2] + dz * len * u + shape.bz * hang + uz * w;
            DIST[j] = j == 0 ? 0.0 : DIST[j - 1] + gap(j);
        }
        double total = DIST[n];
        double thin = 1.0 / (1.0 + 0.045 * Math.max(0.0, len - 0.7));
        thin = Math.max(0.6, thin);
        // pressed into the shoulder it bulges, folded into pleats of rubber
        double press = pressed ? GomuClock.clamp((0.56 - len) / 0.26, 0.0, 1.0) : 0.0;
        double fat = (1.0 + 0.3 * press) * thickness;
        double pleats = Math.max(1.0, Math.round(len / 0.085));
        int around = few && !soft ? 8 : AROUND;
        double hw = (slim ? 1.5 : 2.0) + (outer ? 0.25 : 0.0);
        double hd = 2.0 + (outer ? 0.25 : 0.0);
        double[] prev = RING_A;
        double[] prevN = NORM_A;
        double[] cur = RING_B;
        double[] curN = NORM_B;
        float prevRow = 0.0F;
        int prevC = 0;
        double rx = ux;
        double ry = uy;
        double rz = uz;
        for (int j = 0; j <= n; j++) {
            // the arm's way here, and the back of the arm carried along it without a twist
            int a = Math.max(0, j - 1) * 3;
            int b = Math.min(n, j + 1) * 3;
            double tx = PATH[b] - PATH[a];
            double ty = PATH[b + 1] - PATH[a + 1];
            double tz = PATH[b + 2] - PATH[a + 2];
            double tl = Math.max(1.0E-9, Math.sqrt(tx * tx + ty * ty + tz * tz));
            tx /= tl;
            ty /= tl;
            tz /= tl;
            double k = rx * tx + ry * ty + rz * tz;
            rx -= tx * k;
            ry -= ty * k;
            rz -= tz * k;
            double rl = Math.max(1.0E-9, Math.sqrt(rx * rx + ry * ry + rz * rz));
            rx /= rl;
            ry /= rl;
            rz /= rl;
            // to the player's right: the arm's way across its back's
            double sx = ty * rz - tz * ry;
            double sy = tz * rx - tx * rz;
            double sz = tx * ry - ty * rx;
            double at = DIST[j];
            double left0 = total - at;
            double round = few && !soft ? 0.0 : GomuClock.smooth((at - 0.18) / 0.5);
            double grow = 1.0 + (thin - 1.0) * GomuClock.smooth((at - 0.15) / Math.max(0.3, Math.min(1.4, len * 0.4)));
            grow *= fat;
            if (pressed) {
                grow *= 1.0 + 0.11 * press * Math.cos(at / Math.max(1.0E-3, total) * Math.PI * 2.0 * pleats);
            }
            double near = Math.max(0.0, 1.0 - left0 / funnel);
            double flare = near * near;
            double tw = hw * TEXEL * grow;
            double td = hd * TEXEL * grow;
            double wide = Math.max(wrist, TEXEL * 1.6) + (outer ? 0.25 * TEXEL : 0.0);
            tw += (wide - tw) * flare;
            td += (wide - td) * flare;
            for (int i = 0; i <= around; i++) {
                double q = i * 4.0 / around;
                int face = Math.min(3, (int) q);
                double f = q - face;
                // round the arm as the skin wraps it: its outer side, its back (up), its inner side, its underside
                double r;
                double o;
                switch (face) {
                    case 0 -> {
                        r = 1.0;
                        o = -1.0 + 2.0 * f;
                    }
                    case 1 -> {
                        r = 1.0 - 2.0 * f;
                        o = 1.0;
                    }
                    case 2 -> {
                        r = -1.0;
                        o = 1.0 - 2.0 * f;
                    }
                    default -> {
                        r = -1.0 + 2.0 * f;
                        o = -1.0;
                    }
                }
                double cl = Math.sqrt(r * r + o * o);
                double soft = 1.12 / cl;
                double mr = r * (1.0 + (soft - 1.0) * round);
                double mo = o * (1.0 + (soft - 1.0) * round);
                cur[i * 3] = PATH[j * 3] + sx * mr * tw + rx * mo * td;
                cur[i * 3 + 1] = PATH[j * 3 + 1] + sy * mr * tw + ry * mo * td;
                cur[i * 3 + 2] = PATH[j * 3 + 2] + sz * mr * tw + rz * mo * td;
                curN[i * 3] = (sx * r + rx * o) / cl;
                curN[i * 3 + 1] = (sy * r + ry * o) / cl;
                curN[i * 3 + 2] = (sz * r + rz * o) / cl;
            }
            float row = (float) row(at, total);
            double black = coat <= 0.0 ? 0.0 : coat * GomuClock.smooth((Math.min(COATED, 0.75 * total) + COAT_EDGE - left0) / COAT_EDGE);
            int col = FireMesh.mix(0xFFFFFF, COAT, black);
            if (j > 0) {
                strip(sink, prev, prevN, cur, curN, around, prevRow, row, prevC, col, left, slim, outer);
            }
            double[] swap = prev;
            prev = cur;
            cur = swap;
            swap = prevN;
            prevN = curN;
            curN = swap;
            prevRow = row;
            prevC = col;
        }
    }

    static double gap(int j) {
        double x = PATH[j * 3] - PATH[j * 3 - 3];
        double y = PATH[j * 3 + 1] - PATH[j * 3 - 2];
        double z = PATH[j * 3 + 2] - PATH[j * 3 - 1];
        return Math.sqrt(x * x + y * y + z * z);
    }

    /** Where the arm is cut into rings along its length (0 to 1 each, into {@link #UU}): close by the shoulder and the wrist, few between. */
    static int places(double len, double funnel, boolean curved, boolean pressed, boolean few) {
        int n = 0;
        if (pressed) {
            int k = few ? 6 : 28;
            for (int i = 0; i <= k; i++) {
                UU[n++] = i / (double) k;
            }
            return n - 1;
        }
        double upper = Math.min(SLEEVE, len * 0.4);
        int first = few ? 1 : 4;
        for (int i = 0; i <= first; i++) {
            UU[n++] = upper * i / first / len;
        }
        double from = upper;
        double to = Math.max(from + 0.02, len - funnel);
        if (few && !curved && to - from > COATED + COAT_EDGE) {
            // rings where the coat begins and ends, so its edge stays by the fist
            UU[n++] = (len - COATED - COAT_EDGE) / len;
            UU[n++] = (len - COATED) / len;
            from = len - COATED;
        }
        int middle = curved ? Math.max(6, Math.min(22, (int) (len / 0.5))) : few ? 1 : 3;
        for (int i = 1; i <= middle; i++) {
            UU[n++] = (from + (to - from) * i / middle) / len;
        }
        int last = few ? 3 : 6;
        for (int i = 1; i <= last; i++) {
            UU[n++] = (to + (len - to) * i / last) / len;
        }
        return n - 1;
    }

    /** The skin's row (from the top of the arm) {@code at} blocks along an arm {@code total} long. */
    static double row(double at, double total) {
        if (total * (1.0 / TEXEL) <= FOREARM_ROWS) {
            return at / Math.max(1.0E-6, total) * FOREARM_ROWS;
        }
        if (at <= SLEEVE) {
            return at / SLEEVE * SLEEVE_ROWS;
        }
        return SLEEVE_ROWS + (FOREARM_ROWS - SLEEVE_ROWS) * Math.min(1.0, (at - SLEEVE) / Math.max(1.0E-6, total - SLEEVE));
    }

    static void strip(Skin sink, double[] a, double[] an, double[] b, double[] bn, int around, float rowA, float rowB, int ca, int cb,
                      boolean left, boolean slim, boolean outer) {
        float u0 = left ? (outer ? 48.0F : 32.0F) : 40.0F;
        float v0 = (left ? 48.0F : outer ? 32.0F : 16.0F) + 4.0F;
        float wide = slim ? 3.0F : 4.0F;
        int side = around / 4;
        for (int i = 0; i < around; i++) {
            int face = i / side;
            float f0 = (i % side) / (float) side;
            float f1 = (i % side + 1) / (float) side;
            // the sheet's four sides of an arm, 4, 3 or 4, 4 and 3 or 4 texels wide; a left arm's outer side is the third of them
            int sheet = left ? (face == 0 ? 2 : face == 2 ? 0 : face) : face;
            float from = u0 + (sheet == 0 ? 0.0F : sheet == 1 ? 4.0F : sheet == 2 ? 4.0F + wide : 8.0F + wide);
            float w = (sheet & 1) == 0 ? 4.0F : wide;
            float ua = from + w * (left ? 1.0F - f0 : f0);
            float ub = from + w * (left ? 1.0F - f1 : f1);
            corner(0, a, an, i, ua, v0 + rowA, ca);
            corner(1, a, an, i + 1, ub, v0 + rowA, ca);
            corner(2, b, bn, i + 1, ub, v0 + rowB, cb);
            corner(3, b, bn, i, ua, v0 + rowB, cb);
            sink.quad(Q, N, UV, C);
        }
    }

    static void corner(int k, double[] p, double[] n, int i, float u, float v, int col) {
        for (int c = 0; c < 3; c++) {
            Q[k * 3 + c] = p[i * 3 + c];
            N[k * 3 + c] = n[i * 3 + c];
        }
        UV[k * 2] = u;
        UV[k * 2 + 1] = v;
        C[k] = col;
    }

    /** The texel the fist takes its colour from: the end of the arm, where the hand is (u, v in texels). */
    public static float[] palm(boolean left, boolean slim) {
        float wide = slim ? 3.0F : 4.0F;
        return new float[] {(left ? 32.0F : 40.0F) + 4.0F + wide * 0.5F, (left ? 48.0F : 16.0F) + 4.0F + 11.0F};
    }
}
