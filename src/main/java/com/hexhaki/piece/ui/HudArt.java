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

import java.util.Arrays;

/**
 * 5.5.2 (the owner: "Colors and themes: Fruit Tab - green/pink with plants Style/Combat - fists and swords, red"): the abilities panel's
 * art, drawn from shapes (pure, tested): the Style preset's emblem (two crossed swords behind a wrapped fist) and its faint swords, the
 * Fruit preset's emblem (a sprig in flower) and its vine (along the card's top and down its side, in leaf and in flower, with a sprig
 * at the lower corner). Each piece is worked out once into a {@link Sprite}, the rows of a quarter of a panel pixel its shapes cover
 * (merged where equal), so a frame only fills them, in one batch.
 */
public final class HudArt {
    /** Rows per panel pixel (a quarter pixel: the curves stay smooth at every GUI scale). */
    public static final int Q = 4;
    static final int STEM = 0xFF3B8A45;
    static final int LEAF = 0xFF5DBF62;
    static final int LEAF_DARK = 0xFF3F9A4A;
    static final int VEIN = 0xFF9BE39A;
    static final int PETAL = 0xFFF59AC4;
    static final int PETAL_DARK = 0xFFE07AAE;
    static final int HEART = 0xFFFFE27A;
    static final int BLADE = 0xFFDCD8D2;
    static final int BLADE_SHADE = 0xFF9C978F;
    static final int GUARD = 0xFFE3B341;
    static final int GRIP = 0xFF8A1F24;
    static final int OUTLINE = 0xFF1E0B0D;
    static final int WRAP = 0xFFF1E6D3;
    static final int WRAP_SHADE = 0xFFCDBDA4;
    static final int BAND = 0xFFC8303A;
    /** The Style emblem's box (panel pixels). */
    public static final int STYLE_W = 20;
    public static final int STYLE_H = 15;
    /** The Fruit emblem's box. */
    public static final int FRUIT_W = 15;
    public static final int FRUIT_H = 15;

    private HudArt() {
    }

    /** Filled rows, in quarter pixels: x0, y0, x1, y1, colour each. */
    public static final class Sprite {
        private int[] rects = new int[5 * 64];
        private int count;

        void add(int x0, int y0, int x1, int y1, int argb) {
            if (x1 <= x0 || y1 <= y0) {
                return;
            }
            if ((this.count + 1) * 5 > this.rects.length) {
                this.rects = Arrays.copyOf(this.rects, this.rects.length * 2);
            }
            int at = this.count * 5;
            this.rects[at] = x0;
            this.rects[at + 1] = y0;
            this.rects[at + 2] = x1;
            this.rects[at + 3] = y1;
            this.rects[at + 4] = argb;
            this.count++;
        }

        /** How many fills a frame makes. */
        public int fills() {
            return this.count;
        }

        /** The covered box in panel pixels: x0, y0, x1, y1 (all 0 when empty). */
        public float[] bounds() {
            if (this.count == 0) {
                return new float[4];
            }
            int x0 = Integer.MAX_VALUE;
            int y0 = Integer.MAX_VALUE;
            int x1 = Integer.MIN_VALUE;
            int y1 = Integer.MIN_VALUE;
            for (int i = 0; i < this.count; i++) {
                x0 = Math.min(x0, this.rects[i * 5]);
                y0 = Math.min(y0, this.rects[i * 5 + 1]);
                x1 = Math.max(x1, this.rects[i * 5 + 2]);
                y1 = Math.max(y1, this.rects[i * 5 + 3]);
            }
            return new float[] {x0 / (float) Q, y0 / (float) Q, x1 / (float) Q, y1 / (float) Q};
        }

        /** Draws it with its origin at ({@code x}, {@code y}) on {@code c}, {@code size} times its size, {@code alpha} (0..1) times as opaque. */
        public void draw(UiCanvas c, float x, float y, float alpha, float size) {
            if (this.count == 0) {
                return;
            }
            c.push();
            c.translate(x, y);
            c.scale(size / Q);
            for (int i = 0; i < this.count; i++) {
                int at = i * 5;
                int argb = this.rects[at + 4];
                if (alpha < 1.0F) {
                    int a = Math.round((argb >>> 24) * Math.max(0.0F, alpha));
                    argb = (a << 24) | (argb & 0x00FFFFFF);
                }
                c.fill(this.rects[at], this.rects[at + 1], this.rects[at + 2], this.rects[at + 3], argb);
            }
            c.pop();
        }
    }

    /** Any simple polygon (even-odd) into {@code s}, a quarter pixel a row, equal rows merged (as UiCanvas.shape draws one). */
    static void shape(Sprite s, float[] xs, float[] ys, int argb) {
        int n = xs.length;
        float top = Float.MAX_VALUE;
        float bottom = -Float.MAX_VALUE;
        for (float y : ys) {
            top = Math.min(top, y);
            bottom = Math.max(bottom, y);
        }
        int first = (int) Math.floor(top * Q);
        int last = (int) Math.ceil(bottom * Q);
        float[] cuts = new float[n];
        int[] previous = new int[0];
        int runFrom = first;
        for (int row = first; row <= last; row++) {
            int[] spans = new int[0];
            if (row < last) {
                float centre = (row + 0.5F) / Q;
                int count = 0;
                for (int i = 0; i < n; i++) {
                    int j = (i + 1) % n;
                    if (ys[i] <= centre && ys[j] > centre || ys[j] <= centre && ys[i] > centre) {
                        cuts[count++] = xs[i] + (centre - ys[i]) / (ys[j] - ys[i]) * (xs[j] - xs[i]);
                    }
                }
                Arrays.sort(cuts, 0, count);
                int[] found = new int[count];
                int kept = 0;
                for (int k = 0; k + 1 < count; k += 2) {
                    int from = Math.round(cuts[k] * Q);
                    int to = Math.round(cuts[k + 1] * Q);
                    if (to > from) {
                        found[kept++] = from;
                        found[kept++] = to;
                    }
                }
                spans = Arrays.copyOf(found, kept);
            }
            if (!Arrays.equals(spans, previous)) {
                for (int k = 0; k + 1 < previous.length; k += 2) {
                    s.add(previous[k], runFrom, previous[k + 1], row, argb);
                }
                previous = spans;
                runFrom = row;
            }
        }
    }

    /** An ellipse (centre, radii, turned {@code angle} radians). */
    static void ellipse(Sprite s, float cx, float cy, float rx, float ry, double angle, int argb) {
        int n = 14;
        float[] xs = new float[n];
        float[] ys = new float[n];
        double cos = Math.cos(angle);
        double sin = Math.sin(angle);
        for (int i = 0; i < n; i++) {
            double t = 2 * Math.PI * i / n;
            double ex = Math.cos(t) * rx;
            double ey = Math.sin(t) * ry;
            xs[i] = (float) (cx + ex * cos - ey * sin);
            ys[i] = (float) (cy + ex * sin + ey * cos);
        }
        shape(s, xs, ys, argb);
    }

    /** A leaf from its stalk ({@code x}, {@code y}) along {@code angle} radians: a lens {@code length} long, {@code width} wide, and its vein. */
    static void leaf(Sprite s, float x, float y, float length, float width, double angle, int colour) {
        int n = 8;
        float[] xs = new float[2 * n + 2];
        float[] ys = new float[2 * n + 2];
        double dx = Math.cos(angle);
        double dy = Math.sin(angle);
        for (int i = 0; i <= n; i++) {
            double t = i / (double) n;
            double half = width / 2.0 * Math.pow(Math.sin(Math.PI * t), 0.8) * (1.0 - 0.25 * t);
            double ax = x + dx * length * t;
            double ay = y + dy * length * t;
            xs[i] = (float) (ax - dy * half);
            ys[i] = (float) (ay + dx * half);
            xs[2 * n + 1 - i] = (float) (ax + dy * half);
            ys[2 * n + 1 - i] = (float) (ay - dx * half);
        }
        shape(s, xs, ys, colour);
        double vein = Math.max(0.18, width * 0.07);
        shape(s, new float[] {(float) (x - dy * vein), (float) (x + dx * length * 0.82), (float) (x + dy * vein)},
            new float[] {(float) (y + dx * vein), (float) (y + dy * length * 0.82), (float) (y - dx * vein)}, VEIN & 0x90FFFFFF);
    }

    /** A blossom: five petals round a yellow heart, {@code r} across from the centre. */
    static void blossom(Sprite s, float cx, float cy, float r) {
        for (int k = 0; k < 5; k++) {
            double a = Math.toRadians(-90 + 72 * k);
            ellipse(s, (float) (cx + Math.cos(a) * r * 0.55), (float) (cy + Math.sin(a) * r * 0.55), r * 0.5F, r * 0.36F, a,
                k % 2 == 0 ? PETAL : PETAL_DARK);
        }
        ellipse(s, cx, cy, r * 0.3F, r * 0.3F, 0, HEART);
    }

    /** A stem along the points ({@code px}, {@code py}), {@code thick} across. */
    static void stem(Sprite s, float[] px, float[] py, float thick, int argb) {
        int n = px.length;
        float[] xs = new float[2 * n];
        float[] ys = new float[2 * n];
        for (int i = 0; i < n; i++) {
            int a = Math.max(0, i - 1);
            int b = Math.min(n - 1, i + 1);
            double dx = px[b] - px[a];
            double dy = py[b] - py[a];
            double len = Math.max(1e-6, Math.hypot(dx, dy));
            double nx = -dy / len * thick / 2;
            double ny = dx / len * thick / 2;
            xs[i] = (float) (px[i] + nx);
            ys[i] = (float) (py[i] + ny);
            xs[2 * n - 1 - i] = (float) (px[i] - nx);
            ys[2 * n - 1 - i] = (float) (py[i] - ny);
        }
        shape(s, xs, ys, argb);
    }

    /** A quadrilateral along a line: {@code from} to {@code to}, {@code a} then {@code b} across at each end. */
    static void band(Sprite s, double x0, double y0, double x1, double y1, double a, double b, int argb) {
        double len = Math.max(1e-6, Math.hypot(x1 - x0, y1 - y0));
        double nx = -(y1 - y0) / len;
        double ny = (x1 - x0) / len;
        shape(s, new float[] {(float) (x0 + nx * a / 2), (float) (x1 + nx * b / 2), (float) (x1 - nx * b / 2), (float) (x0 - nx * a / 2)},
            new float[] {(float) (y0 + ny * a / 2), (float) (y1 + ny * b / 2), (float) (y1 - ny * b / 2), (float) (y0 - ny * a / 2)}, argb);
    }

    /** A sword from its pommel ({@code x0}, {@code y0}) to its point: the grip, the gold guard, the blade with its shaded edge. */
    static void sword(Sprite s, double x0, double y0, double x1, double y1) {
        double len = Math.hypot(x1 - x0, y1 - y0);
        double dx = (x1 - x0) / len;
        double dy = (y1 - y0) / len;
        double nx = -dy;
        double ny = dx;
        double guard = len * 0.22;
        double gx = x0 + dx * guard;
        double gy = y0 + dy * guard;
        // the blade's outline, then the blade and its shaded half, to the point
        double bx = x0 + dx * (len * 0.86);
        double by = y0 + dy * (len * 0.86);
        shape(s, new float[] {(float) (gx + nx * 1.25), (float) (bx + nx * 1.25), (float) (x1 + dx * 0.6), (float) (bx - nx * 1.25),
            (float) (gx - nx * 1.25)}, new float[] {(float) (gy + ny * 1.25), (float) (by + ny * 1.25), (float) (y1 + dy * 0.6),
            (float) (by - ny * 1.25), (float) (gy - ny * 1.25)}, OUTLINE);
        shape(s, new float[] {(float) (gx + nx * 0.75), (float) (bx + nx * 0.75), (float) x1, (float) (bx - nx * 0.75), (float) (gx - nx * 0.75)},
            new float[] {(float) (gy + ny * 0.75), (float) (by + ny * 0.75), (float) y1, (float) (by - ny * 0.75), (float) (gy - ny * 0.75)},
            BLADE);
        shape(s, new float[] {(float) gx, (float) bx, (float) x1, (float) (bx - nx * 0.75), (float) (gx - nx * 0.75)},
            new float[] {(float) gy, (float) by, (float) y1, (float) (by - ny * 0.75), (float) (gy - ny * 0.75)}, BLADE_SHADE);
        // the grip and the pommel, the guard across
        band(s, x0, y0, gx, gy, 1.9, 1.9, OUTLINE);
        band(s, x0 + dx * 0.4, y0 + dy * 0.4, gx, gy, 1.0, 1.0, GRIP);
        ellipse(s, (float) x0, (float) y0, 1.05F, 1.05F, 0, OUTLINE);
        ellipse(s, (float) x0, (float) y0, 0.6F, 0.6F, 0, GUARD);
        band(s, gx - nx * 2.6, gy - ny * 2.6, gx + nx * 2.6, gy + ny * 2.6, 1.7, 1.7, OUTLINE);
        band(s, gx - nx * 2.2, gy - ny * 2.2, gx + nx * 2.2, gy + ny * 2.2, 0.9, 0.9, GUARD);
    }

    /**
     * A wrapped fist, knuckles up, its top-left at ({@code x}, {@code y}), about 8 by 9: one block of four knuckles (light lines between
     * them, never dark holes, which read as eyes at this size), the thumb folded across, a red band at the wrist; a dark edge round it.
     */
    static void fist(Sprite s, float x, float y) {
        // the dark edge: the knuckles' bumps and the hand's block, a little larger than the hand
        for (int i = 0; i < 4; i++) {
            ellipse(s, x + 1.0F + i * 2.0F, y + 1.05F, 1.55F, 1.45F, 0, OUTLINE);
        }
        shape(s, new float[] {x - 0.6F, x + 8.6F, x + 8.6F, x + 8.0F, x, x - 0.6F},
            new float[] {y + 1.0F, y + 1.0F, y + 7.0F, y + 9.6F, y + 9.6F, y + 7.0F}, OUTLINE);
        // the knuckles and the fingers' block
        for (int i = 0; i < 4; i++) {
            ellipse(s, x + 1.0F + i * 2.0F, y + 1.1F, 1.0F, 0.95F, 0, WRAP);
        }
        shape(s, new float[] {x, x + 8.0F, x + 8.0F, x}, new float[] {y + 1.1F, y + 1.1F, y + 4.2F, y + 4.2F}, WRAP);
        for (int i = 1; i < 4; i++) {
            float lx = x + i * 2.0F;
            shape(s, new float[] {lx - 0.16F, lx + 0.16F, lx + 0.16F, lx - 0.16F}, new float[] {y + 1.3F, y + 1.3F, y + 3.9F, y + 3.9F},
                WRAP_SHADE);
        }
        // the back of the hand under the fingers, the thumb folded across it
        shape(s, new float[] {x, x + 8.0F, x + 7.7F, x + 0.3F}, new float[] {y + 4.2F, y + 4.2F, y + 7.2F, y + 7.2F}, WRAP_SHADE);
        band(s, x + 0.2, y + 5.1, x + 5.6, y + 4.6, 2.2, 2.0, OUTLINE);
        band(s, x + 0.4, y + 5.0, x + 5.3, y + 4.6, 1.3, 1.1, WRAP);
        // the wrist's band
        shape(s, new float[] {x + 0.4F, x + 7.6F, x + 7.4F, x + 0.6F}, new float[] {y + 7.2F, y + 7.2F, y + 9.1F, y + 9.1F}, BAND);
        shape(s, new float[] {x + 0.5F, x + 7.5F, x + 7.5F, x + 0.5F}, new float[] {y + 7.9F, y + 7.9F, y + 8.25F, y + 8.25F}, 0xFF8E1C24);
    }

    /** The Style preset's emblem in a {@link #STYLE_W} by {@link #STYLE_H} box: two crossed swords behind a wrapped fist. */
    public static Sprite styleEmblem() {
        Sprite s = new Sprite();
        sword(s, 2.0, 13.6, 18.2, 0.8);
        sword(s, 18.0, 13.6, 1.8, 0.8);
        fist(s, 6.0F, 4.8F);
        return s;
    }

    /**
     * The Style card's rule under its title as a sword, {@code length} long from its pommel to its point: the grip and the gold guard at
     * the left, the blade (2 high, dim steel, the Haki energy fills it from the guard: {@link #BLADE_FROM}) to its point at the right.
     */
    public static Sprite swordRule(float length) {
        Sprite s = new Sprite();
        float tip = length;
        band(s, 0.0, 1.0, BLADE_FROM - 1.0, 1.0, 2.6, 2.6, OUTLINE);
        band(s, 0.4, 1.0, BLADE_FROM - 1.2, 1.0, 1.6, 1.6, GRIP);
        for (float wx = 1.4F; wx < BLADE_FROM - 1.6F; wx += 1.3F) {
            band(s, wx, 0.25, wx + 0.5, 1.75, 0.35, 0.35, 0xFF5A1216); // the grip's wrap
        }
        ellipse(s, 0.2F, 1.0F, 1.1F, 1.1F, 0, GUARD);
        band(s, BLADE_FROM - 0.6, -1.6, BLADE_FROM - 0.6, 3.6, 1.6, 1.6, OUTLINE);
        band(s, BLADE_FROM - 0.6, -1.2, BLADE_FROM - 0.6, 3.2, 0.9, 0.9, GUARD);
        shape(s, new float[] {BLADE_FROM, tip - 3.0F, tip, tip - 3.0F, BLADE_FROM}, new float[] {-0.2F, -0.2F, 1.0F, 2.2F, 2.2F},
            0x60C9C4BC);
        shape(s, new float[] {BLADE_FROM, tip - 3.0F, tip, BLADE_FROM}, new float[] {-0.2F, -0.2F, 1.0F, 1.0F}, 0x40FFFFFF);
        return s;
    }

    /** Where the sword rule's blade starts (its guard), from its pommel. */
    public static final float BLADE_FROM = 7.0F;

    /** The Fruit card's rule under its title as a stem, {@code length} long, with a small leaf now and then, side to side. */
    public static Sprite stemRule(float length) {
        Sprite s = new Sprite();
        stem(s, new float[] {0.0F, length - 2.0F}, new float[] {1.0F, 1.0F}, 0.9F, STEM);
        int k = 0;
        for (float lx = 12.0F; lx < length - 8.0F; lx += 22.0F) {
            boolean up = k++ % 2 == 0;
            leaf(s, lx, 1.0F, 4.6F, 2.7F, Math.toRadians(up ? -32 : 32), up ? LEAF : LEAF_DARK);
        }
        blossom(s, length - 1.8F, 1.0F, 2.6F);
        return s;
    }

    /** The Fruit preset's emblem in a {@link #FRUIT_W} by {@link #FRUIT_H} box: a curling sprig, two leaves, a blossom and a bud. */
    public static Sprite fruitEmblem() {
        Sprite s = new Sprite();
        stem(s, new float[] {2.0F, 3.4F, 5.2F, 7.0F, 8.6F}, new float[] {14.0F, 11.0F, 8.6F, 6.8F, 5.4F}, 1.0F, STEM);
        stem(s, new float[] {4.4F, 3.0F, 2.2F}, new float[] {9.8F, 7.6F, 5.0F}, 0.7F, STEM);
        leaf(s, 3.2F, 11.6F, 5.6F, 3.2F, Math.toRadians(-160), LEAF_DARK);
        leaf(s, 5.0F, 9.0F, 5.4F, 3.0F, Math.toRadians(-15), LEAF);
        ellipse(s, 2.0F, 4.4F, 1.1F, 1.5F, Math.toRadians(-20), PETAL_DARK);
        blossom(s, 10.0F, 4.6F, 4.2F);
        return s;
    }

    /**
     * The Fruit card's vine for a card {@code w} by {@code h}: along the top from a little before the middle to the right corner, down
     * the right side, in leaf and with blossoms; and a sprig at the lower left corner. Nothing crosses the text: the vine stays on the
     * card's edge (a pixel or two either side of it).
     */
    public static Sprite vine(int w, int h) {
        Sprite s = new Sprite();
        float start = Math.max(24.0F, w * 0.42F);
        float right = w - 1.0F;
        float down = Math.min(h - 10.0F, Math.max(12.0F, h * 0.42F));
        // the stem: along the top (a gentle wave), round the corner, down the side
        int along = Math.max(4, Math.round((right - start) / 2.0F));
        int side = Math.max(3, Math.round(down / 2.0F));
        float[] px = new float[along + side + 1];
        float[] py = new float[along + side + 1];
        for (int i = 0; i <= along; i++) {
            float x = start + (right - 2.5F - start) * i / along;
            px[i] = x;
            py[i] = (float) (0.2 + 0.9 * Math.sin(x / 4.2));
        }
        for (int i = 1; i <= side; i++) {
            float t = i / (float) side;
            px[along + i] = (float) (right - 2.5 + 2.5 * Math.sin(Math.min(1.0, t * 3.0) * Math.PI / 2) + 0.6 * Math.sin(t * 9.0));
            py[along + i] = py[along] + (down - py[along]) * t;
        }
        stem(s, px, py, 1.4F, STEM);
        // leaves along it, side to side; blossoms at two places on top and one down the side
        int k = 0;
        for (int i = 2; i < px.length - 1; i += 3) {
            double dir = Math.atan2(py[i + 1] - py[i - 1], px[i + 1] - px[i - 1]);
            boolean up = k++ % 2 == 0;
            double turn = dir + (up ? -1.0 : 1.0) * Math.toRadians(50);
            leaf(s, px[i], py[i], 5.2F, 3.1F, turn, up ? LEAF : LEAF_DARK);
        }
        blossom(s, start + (right - start) * 0.34F, py[Math.round(along * 0.34F)] - 0.3F, 3.6F);
        blossom(s, start + (right - start) * 0.78F, py[Math.round(along * 0.78F)] - 0.3F, 4.2F);
        int low = along + Math.round(side * 0.7F);
        blossom(s, px[low] + 0.2F, py[low], 3.4F);
        // the sprig at the lower left corner
        stem(s, new float[] {0.0F, 4.0F, 8.5F, 13.0F}, new float[] {h - 0.4F, h - 1.6F, h - 1.8F, h - 0.8F}, 1.2F, STEM);
        leaf(s, 4.0F, h - 1.6F, 5.0F, 2.6F, Math.toRadians(-22), LEAF);
        leaf(s, 8.6F, h - 1.8F, 4.6F, 2.4F, Math.toRadians(-160), LEAF_DARK);
        ellipse(s, 13.4F, h - 1.0F, 1.4F, 1.8F, Math.toRadians(30), PETAL);
        return s;
    }
}
