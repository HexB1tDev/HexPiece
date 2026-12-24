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

import com.hexhaki.piece.dragon.FireMesh;
import com.hexhaki.piece.npc.KissArt;

/**
 * Two who have wished for a baby, under one blanket (pure): the answer is given face to face, the blanket is drawn up over both their heads,
 * and all there is to see from then on is the blanket itself: it settles, a knee or a cold foot pokes it up here and there, hearts come out
 * from under it, and the light goes out (ui/FamilyScene). Neither body is drawn while they are under it. Everything follows from the time
 * alone, so every screen shows the same.
 */
public final class CosyCovers {
    /** Ticks since the wish was said: the blanket begins to come up; it is over them; it is over (the screen dark, server/CosyServer); it is down again. */
    public static final int PULL = 52;
    public static final int OVER = PULL + 22;
    public static final int DONE = OVER + 128;
    public static final int DOWN = DONE + 62;
    /** One's own eyes shut as the hem goes over them, and open beside the bed (ticks from the pull). */
    static final double LIDS = 9.0;
    /** The places a knee, a foot or an elbow pokes the blanket up (r, h, how far). */
    private static final double[][] POKES = {{0.52, -0.62, 0.24}, {-0.20, -1.28, 0.26}, {0.30, -1.02, 0.22}, {-0.56, -0.70, 0.24}, {0.24, -1.36, 0.27}, {0.62, -0.20, 0.20},
        {-0.05, -0.80, 0.18}};
    static final int COUNT = 11;
    static final double WIDE = 0.19;
    static final double HEART = 42.0;

    private CosyCovers() {
    }

    /** How far up the blanket is, {@code t} ticks since the wish (0: where it lies as they lie awake, 1: over both heads). */
    public static double up(double t) {
        return t < 0.0 ? 0.0 : CosyScene.smooth((t - PULL) / (OVER - PULL));
    }

    /** Whether the two of them are out of sight under it. */
    public static boolean hidden(double t) {
        return up(t) > 0.97;
    }

    /** Whether it is seen from beside the bed, whatever the view was: there is nothing to see from under a blanket. */
    public static boolean outside(double t) {
        return t >= PULL + LIDS;
    }

    /** How far one's own lids are shut as the view goes from one to the other. */
    public static double lids(double t) {
        return CosyScene.smooth((t - PULL) / LIDS) * (1.0 - CosyScene.smooth((t - OVER) / LIDS));
    }

    /** The moment {@code c} as it is {@code t} ticks since the wish: arms drawn in under the blanket, the two of them closer together. */
    public static void lie(double[] c, double t) {
        if (t < 0.0) {
            return;
        }
        double in = CosyScene.smooth((t - PULL + 12.0) / 12.0);
        if (in <= 0.0) {
            return;
        }
        tuck(c, CosyScene.RIGHT_HAND, in, CosyScene.HEAD, -1.6);
        tuck(c, CosyScene.LEFT_HAND, in, CosyScene.HEAD, 1.6);
        tuck(c, CosyScene.MY_RIGHT, in, CosyScene.ME, -1.6);
        tuck(c, CosyScene.MY_LEFT, in, CosyScene.ME, 1.6);
        // closer together, and never quite still: now one makes room, now the other
        double near = CosyScene.smooth((t - OVER) / 26.0);
        for (int who = 0; who < 2; who++) {
            int body = who == 0 ? CosyScene.HEAD : CosyScene.ME;
            double side = who == 0 ? -1.0 : 1.0;
            c[body] += near * (0.06 * side + 0.13 * drift(t, 15.0, who + 3));
            c[body + 1] += near * 0.05 * Math.max(0.0, drift(t, 13.0, who + 7));
            c[body + 2] += near * 0.14 * drift(t, 18.0, who + 11);
            c[body + CosyScene.TILT] += near * 5.0 * drift(t, 19.0, who + 15);
        }
    }

    /** Something between -1 and 1 that wanders, somewhere else about every {@code every} ticks. */
    static double drift(double t, double every, int seed) {
        double at = t / every;
        int n = (int) Math.floor(at);
        double a = 2.0 * FireMesh.rand(seed, n) - 1.0;
        return a + (2.0 * FireMesh.rand(seed, n + 1) - 1.0 - a) * CosyScene.smooth(at - n);
    }

    private static void tuck(double[] c, int hand, double k, int body, double x) {
        double[] p = new double[3];
        CosyScene.body(c, body, x, 5.0, -3.0, p);
        for (int i = 0; i < 3; i++) {
            c[hand + i] += (p[i] - c[hand + i]) * k;
            c[hand + 3 + i] += ((i == 2 ? -1.0 : i == 1 ? -0.3 : 0.0) - c[hand + 3 + i]) * k; // (the elbows down along their sides)
        }
    }

    /** When poke {@code i} begins (ticks since the wish), how long it lasts, and where it is (an index into the places). */
    static double from(int i, int seed) {
        return OVER + 8.0 + i * 10.0 + 7.0 * FireMesh.rand(seed, i * 3);
    }

    static double lasts(int i, int seed) {
        return 11.0 + 7.0 * FireMesh.rand(seed, i * 3 + 1);
    }

    static double[] place(int i, int seed) {
        return POKES[(Math.floorMod(seed, POKES.length) + i * 3) % POKES.length];
    }

    /** Whether the blanket is poked in the tick {@code t}: it rustles. */
    public static boolean rustles(int t, int seed) {
        if (t == PULL + 2) {
            return true;
        }
        for (int i = 0; i < COUNT; i++) {
            if (t == (int) Math.ceil(from(i, seed))) {
                return true;
            }
        }
        return false;
    }

    /** How much higher the blanket is at (r, h) for what goes on under it. */
    static double pokes(double r, double h, double t, int seed) {
        double out = 0.0;
        for (int i = 0; i < COUNT; i++) {
            double at = (t - from(i, seed)) / lasts(i, seed);
            if (at <= 0.0 || at >= 1.0) {
                continue;
            }
            double[] p = place(i, seed);
            double dr = r - p[0] - 0.05 * Math.sin(at * 4.0 + i);
            double dh = h - p[1];
            out += p[2] * Math.sin(Math.PI * CosyScene.smooth(at)) * Math.exp(-(dr * dr + dh * dh) / (WIDE * WIDE));
        }
        return out;
    }

    /** The hearts that come out from under it, seen from {@code eye}. */
    public static void draw(FireMesh.Sink to, double t, double[] eye, int seed) {
        for (int i = 0; i < 12; i++) {
            double at = (t - OVER - 4.0 - i * 9.0) / HEART;
            if (at <= 0.0 || at >= 1.0) {
                continue;
            }
            double r = -0.55 + 1.1 * FireMesh.rand(seed, i * 4 + 60) + 0.05 * Math.sin(at * 8.0 + i);
            double h = 0.25 - 1.1 * FireMesh.rand(seed, i * 4 + 61);
            double u = 0.62 + (0.50 + 0.25 * FireMesh.rand(seed, i * 4 + 62)) * (1.0 - (1.0 - at) * (1.0 - at));
            double grown = CosyScene.smooth(at / 0.2) * (1.0 - CosyScene.smooth((at - 0.62) / 0.38));
            KissArt.heart(to, r, u, h, (0.055 + 0.035 * FireMesh.rand(seed, i * 4 + 63)) * grown, Math.atan2(r - eye[0], h - eye[2]) + 0.3 * Math.sin(at * 6.0 + i),
                0.2 * Math.sin(at * 9.0 + i), 1.0);
        }
    }
}
