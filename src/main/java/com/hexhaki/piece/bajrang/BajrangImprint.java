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
package com.hexhaki.piece.bajrang;

/**
 * The shape the Bajrang Gun's fist leaves in the ground: for every column under it, how far forward the hand's skin reaches there (the
 * knuckles, the creases between the fingers, the thumb across them), from the same shape its mesh is built from ({@link BajrangHand}).
 * The creases are pressed deeper than the hand's own ({@link #CREASE}), the ground left standing in ridges between the fingers and round
 * the thumb, so the hole reads as a fist from its edge and from the sky. A fist driven straight down, the back of the hand toward the
 * facing. Lengths are times the fist's radius. Pure; worked out once.
 */
public final class BajrangImprint {
    /** The table's step and its edges: toward the back of the hand (b) and the thumb's side (c). */
    static final double STEP = 0.02;
    static final double B0 = -0.95;
    static final double B1 = 0.85;
    static final double C0 = -1.2;
    static final double C1 = 1.2;
    static final int NB = (int) Math.round((B1 - B0) / STEP) + 1;
    static final int NC = (int) Math.round((C1 - C0) / STEP) + 1;
    /** No hand over the column. */
    public static final double NONE = -9.0;
    /** How far back the hand counts (behind this there is only the wrist). */
    static final double BACK = -0.9;
    /** How high the ridges between the fingers stand, how wide they are, and the line the thumb lies along under the first two fingers. */
    static final double CREASE = 0.2;
    static final double CREASE_WIDE = 0.055;
    static final double THUMB_LINE = -0.375;
    private static volatile float[] table;
    private static final Object LOCK = new Object();
    private static volatile boolean warming;

    private BajrangImprint() {
    }

    /** Works the shape out on a background thread, so the throw never waits for it. */
    public static synchronized void warm() {
        if (warming || table != null) {
            return;
        }
        warming = true;
        Thread thread = new Thread(BajrangImprint::table, "HexPiece Bajrang imprint");
        thread.setDaemon(true);
        thread.setPriority(Thread.MIN_PRIORITY);
        thread.start();
    }

    static float[] table() {
        float[] t = table;
        if (t == null) {
            synchronized (LOCK) {
                t = table;
                if (t == null) {
                    t = build();
                    table = t;
                }
            }
        }
        return t;
    }

    private static float[] build() {
        float[] out = new float[NB * NC];
        for (int i = 0; i < NB; i++) {
            double b = B0 + i * STEP;
            for (int j = 0; j < NC; j++) {
                double c = C0 + j * STEP;
                double low = reach(b, c);
                double ridge = low <= NONE ? 0.0 : ridge(b, c);
                out[i * NC + j] = (float) (ridge < 0.0 ? NONE : low - ridge);
            }
        }
        return out;
    }

    /** How high the ground is left standing in the creases at ({@code b}, {@code c}); below 0: all the way up, a notch in the hole's edge. */
    static double ridge(double b, double c) {
        double out = 0.0;
        for (int k = 0; k < 3; k++) {
            double off = Math.abs(c - 0.5 * (BajrangHand.ACROSS[k] + BajrangHand.ACROSS[k + 1]));
            // the thumb covers the first two fingers' ends; the knuckles' own tops, and the last two fingers' ends, notch the edge
            boolean thumb = k < 2;
            if (b < (thumb ? THUMB_LINE : -0.7)) {
                continue;
            }
            double open = Math.max(b - 0.34, thumb ? 0.0 : -0.42 - b);
            if (open > 0.0 && off < 0.5 * open + 0.012) {
                return -1.0;
            }
            out = Math.max(out, CREASE * (1.0 - BajrangClock.smooth(off / CREASE_WIDE)));
        }
        if (c > -0.02 && c < 0.74) {
            out = Math.max(out, CREASE * (1.0 - BajrangClock.smooth(Math.abs(b - THUMB_LINE) / CREASE_WIDE)));
        }
        return out;
    }

    /** How far forward the hand reaches at ({@code b}, {@code c}): from its front back until inside it. */
    static double reach(double b, double c) {
        double step = 0.05;
        for (double a = BajrangHand.FRONT + 0.1; a >= BACK; a -= step) {
            if (BajrangHand.distance(a, b, c) < 0.0) {
                double in = a;
                double out = a + step;
                for (int k = 0; k < 5; k++) {
                    double mid = (in + out) * 0.5;
                    if (BajrangHand.distance(mid, b, c) < 0.0) {
                        in = mid;
                    } else {
                        out = mid;
                    }
                }
                return in;
            }
        }
        return NONE;
    }

    /** How far forward the hand reaches over the column ({@code b} toward the back of the hand, {@code c} toward the thumb), or NONE. */
    public static double low(double b, double c) {
        int i = (int) Math.round((b - B0) / STEP);
        int j = (int) Math.round((c - C0) / STEP);
        return i < 0 || j < 0 || i >= NB || j >= NC ? NONE : table()[i * NC + j];
    }

    /** Whether the hand is over the column, or within {@code margin} of it. */
    public static boolean under(double b, double c, double margin) {
        if (low(b, c) > NONE) {
            return true;
        }
        for (int k = 0; k < 12 && margin > 0.0; k++) {
            double a = Math.PI * k / 6.0;
            if (low(b + Math.cos(a) * margin, c + Math.sin(a) * margin) > NONE) {
                return true;
            }
        }
        return false;
    }
}
