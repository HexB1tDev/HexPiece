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

/**
 * The Bajrang Gun's keys on the screen (ironfist/GalaxyKeys; client/bajrang/BajrangFx fills the state, tools/preview/GalaxyKeysPreview
 * renders it): a row of gems under the crosshair over a soft dark band, each with its arrow, the move's name over them. The key to press
 * next stands larger, ringed in pulsing gold over a glow, its time running out in a thin bar under it; a key hit turns gold with a
 * white flash and a small bump, and the track behind the row fills with gold up to it; the key a run broke on turns red and shakes. A
 * perfect run flares every gem white under PERFECT; a broken one reads BROKEN in red; either way the row fades out.
 */
public final class GalaxyKeysView {
    /** What the row shows. */
    public static final class State {
        /** The move whose keys these are. */
        public String title = "GALAXY IMPACT";
        public int[] keys = new int[10];
        public int hits;
        /** The key the run broke on, or -1. */
        public int missed = -1;
        /** 0..1: how much of the current key's time is left. */
        public double left = 1.0;
        /** Ticks since the last hit (a large number before the first). */
        public double sinceHit = 1.0E9;
        /** 0..1: the row rising in. */
        public double shown = 1.0;
        /** Ticks since the row came up (with the partial tick): its pulses. */
        public double age;
        /** Ticks since the run ended (below 0: still on). */
        public double since = -1.0;
        public boolean perfect;
    }

    static final int NIGHT = 0xFF120A26;
    static final int IRON = 0xFF241A40;
    static final int IRON_HI = 0xFF5A4C82;
    static final int GOLD = 0xFFFFD66A;
    static final int GOLD_DEEP = 0xFFC0841E;
    static final int ROSE = 0xFFFF6FB4;
    static final int RED = 0xFFE8303C;
    static final int RED_DEEP = 0xFF5A0A14;
    static final int INK = 0xFF0A0614;
    static final int WHITE = 0xFFFFFFFF;
    /** How long the row stays after the run ends, fading over its last part (ticks). */
    public static final double FADE = 24.0;
    /** The arrow pointing up, about its middle, half a gem across: the head, then the stem. */
    static final float[] AX = {0.0F, 0.56F, 0.2F, 0.2F, -0.2F, -0.2F, -0.56F};
    static final float[] AY = {-0.64F, -0.04F, -0.04F, 0.6F, 0.6F, -0.04F, -0.04F};

    private GalaxyKeysView() {
    }

    /** The gem's side and the gap between gems (GUI pixels) on a screen {@code width} wide. */
    static int size(int width) {
        return width < 330 ? 15 : 19;
    }

    static int gap(int width) {
        return width < 330 ? 5 : 7;
    }

    public static void draw(UiCanvas c, int width, int height, State s) {
        double end = s.since < 0.0 ? 1.0 : 1.0 - ClashBarView.clamp((s.since - FADE * 0.4) / (FADE * 0.6), 0.0, 1.0);
        double in = ClashBarView.clamp(s.shown, 0.0, 1.0);
        double shown = in * end;
        if (shown <= 0.01) {
            return;
        }
        int n = s.keys.length;
        int size = size(width);
        int gap = gap(width);
        int total = n * size + (n - 1) * gap;
        int cx = width / 2;
        int y = (int) Math.round(height * 0.7 + 10.0 * (1.0 - ClashBarView.ease(in)));
        int x0 = cx - total / 2;
        int alpha = (int) Math.round(255 * shown);
        boolean on = s.since < 0.0;
        double flare = !on && s.perfect ? Math.max(0.0, 1.0 - s.since / 10.0) : 0.0;
        c.batch(() -> {
            // a soft dark band behind it all, so it reads over the bright galaxy and the sky
            for (int k = 0; k < 10; k++) {
                c.fill(x0 - 44 + k * 4, y - size - 34 + k * 2, x0 + total + 44 - k * 4, y + size / 2 + 22 - k, (int) (16 * shown) << 24);
            }
            // the track behind the row, gold up to the last key hit
            int done = s.hits <= 0 ? x0 : x0 + (s.hits - 1) * (size + gap) + size / 2;
            c.fill(x0 + size / 2, y - 1, x0 + total - size / 2, y + 1, ClashBarView.withAlpha(IRON_HI, alpha * 2 / 3));
            if (s.hits > 0) {
                c.fill(x0 + size / 2, y - 1, done, y + 1, ClashBarView.withAlpha(ClashBarView.mix(GOLD, WHITE, flare), alpha));
            }
            for (int k = 0; k < n; k++) {
                gem(c, s, k, x0 + k * (size + gap) + size / 2, y, size, alpha, flare);
            }
        });
        // the words: the move's name over the row (how it ended, once it has), the keys to use under it before the first is hit
        int titleY = y - size - 22;
        if (on) {
            int glow = ClashBarView.mix(GOLD, WHITE, 0.25 + 0.25 * Math.sin(s.age * 0.35));
            ClashBarView.outlined(c, s.title, cx, titleY, ClashBarView.withAlpha(glow, alpha), 1.3F);
            if (s.hits == 0) {
                c.centered("Arrow keys or W A S D", cx, y + size / 2 + 9, ClashBarView.withAlpha(0xFFD8D0E8, alpha * 3 / 4), true);
            }
        } else if (s.perfect) {
            float grow = (float) (1.5 + 0.3 * Math.max(0.0, 1.0 - s.since / 6.0));
            ClashBarView.outlined(c, "PERFECT", cx, titleY - 2, ClashBarView.withAlpha(ClashBarView.mix(GOLD, WHITE, flare), alpha), grow);
        } else {
            ClashBarView.outlined(c, "BROKEN", cx, titleY - 2, ClashBarView.withAlpha(RED, alpha), 1.5F);
        }
    }

    /** Key {@code k}'s gem at (x, y), {@code size} across. */
    static void gem(UiCanvas c, State s, int k, int x, int y, int size, int alpha, double flare) {
        boolean on = s.since < 0.0;
        boolean done = k < s.hits;
        boolean current = on && k == s.hits;
        boolean missed = k == s.missed;
        double scale = 1.0;
        int dx = 0;
        if (current) {
            scale = 1.32 + 0.05 * Math.sin(s.age * 0.45);
        } else if (done && k == s.hits - 1) {
            scale = 1.0 + 0.3 * Math.max(0.0, 1.0 - s.sinceHit / 6.0);
        } else if (missed && !on) {
            scale = 1.2;
            dx = (int) Math.round(2.5 * Math.sin(s.since * 2.6) * Math.max(0.0, 1.0 - s.since / 12.0));
        }
        int half = (int) Math.round(size * scale / 2.0);
        int left = x - half + dx;
        int right = x + half + dx;
        int top = y - half;
        int bottom = y + half;
        int border;
        int high;
        int low;
        int arrow;
        if (missed) {
            border = RED;
            high = 0xFFA0202C;
            low = RED_DEEP;
            arrow = WHITE;
        } else if (done) {
            double flash = Math.max(flare, Math.max(0.0, 1.0 - s.sinceHit / 5.0) * (k == s.hits - 1 ? 1.0 : 0.0));
            border = ClashBarView.mix(GOLD, WHITE, flash);
            high = ClashBarView.mix(0xFFFFE9A8, WHITE, flash);
            low = ClashBarView.mix(GOLD_DEEP, WHITE, flash * 0.6);
            arrow = INK;
        } else if (current) {
            double pulse = 0.5 + 0.5 * Math.sin(s.age * 0.45);
            border = ClashBarView.mix(GOLD, WHITE, 0.35 * pulse);
            high = 0xFF3A2C66;
            low = NIGHT;
            arrow = WHITE;
            // its glow: soft gold squares widening out behind it
            for (int g = 3; g >= 1; g--) {
                int r = half + g * 3;
                c.fill(x - r + dx, y - r, x + r + dx, y + r, ClashBarView.withAlpha(0x30FFC24A, alpha * (4 - g) / 3));
            }
        } else {
            border = IRON_HI;
            high = IRON;
            low = NIGHT;
            arrow = 0x90FFFFFF;
        }
        // the gem: a rounded square, its border, its face lit from the top
        c.fill(left + 1, top, right - 1, bottom, ClashBarView.withAlpha(border, alpha));
        c.fill(left, top + 1, right, bottom - 1, ClashBarView.withAlpha(border, alpha));
        c.gradient(left + 1, top + 1, right - 1, bottom - 1, ClashBarView.withAlpha(high, alpha), ClashBarView.withAlpha(low, alpha));
        if (!done && !missed) {
            c.fill(left + 2, top + 1, right - 2, top + 2, ClashBarView.withAlpha(0x40FFFFFF, alpha));
        }
        // the arrow, with a shadow under it
        float r = (float) (half * 0.62);
        if (arrow != INK) {
            arrow(c, s.keys[k], x + dx, y + 1, r, ClashBarView.withAlpha(0xC0000000, alpha));
        }
        arrow(c, s.keys[k], x + dx, y, r, ClashBarView.withAlpha(arrow, alpha));
        // the current key's time running out under it, gold to red
        if (current) {
            int w = right - left;
            int fill = (int) Math.round(w * ClashBarView.clamp(s.left, 0.0, 1.0));
            c.fill(left, bottom + 3, right, bottom + 5, ClashBarView.withAlpha(0xA0000000, alpha));
            c.fill(left, bottom + 3, left + fill, bottom + 5, ClashBarView.withAlpha(ClashBarView.mix(RED, GOLD, s.left * 1.4), alpha));
        }
    }

    /** An arrow ({@code way} ironfist/GalaxyKeys UP, RIGHT, DOWN, LEFT) at (x, y), {@code r} from its middle to its point. */
    static void arrow(UiCanvas c, int way, float x, float y, float r, int argb) {
        float[] xs = new float[AX.length];
        float[] ys = new float[AY.length];
        for (int i = 0; i < AX.length; i++) {
            float ax = AX[i];
            float ay = AY[i];
            float px;
            float py;
            switch (way & 3) {
                case 1 -> {
                    px = -ay;
                    py = ax;
                }
                case 2 -> {
                    px = -ax;
                    py = -ay;
                }
                case 3 -> {
                    px = ay;
                    py = -ax;
                }
                default -> {
                    px = ax;
                    py = ay;
                }
            }
            xs[i] = x + px * r;
            ys[i] = y + py * r;
        }
        c.shape(xs, ys, argb);
    }
}
