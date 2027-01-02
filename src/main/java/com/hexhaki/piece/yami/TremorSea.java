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
package com.hexhaki.piece.yami;

import com.hexhaki.piece.dragon.FireMesh;

/**
 * The sea a stolen quake throws up where there is no ground to break ({@link TremorBend}): crowns of it all over the blow's place
 * ({@link #spouts}), and the wall of it driven back from World's End ({@link #parted}). Drawn from {@link Glass}' picture. Pure: no game class.
 */
public final class TremorSea {
    /** What one crown is: where its foot is, how tall and how wide it is, and when it breaks out (ticks). */
    public static final int X = 0;
    public static final int Z = 1;
    public static final int TALL = 2;
    public static final int WIDE = 3;
    public static final int LATE = 4;
    /** How long one of them takes to go up and fall again. */
    public static final double FALLS = 18.0;
    private static final double TURN = Math.PI * 2.0;
    private static final double[] Q = new double[12];
    private static final float[] UV = new float[8];

    private TremorSea() {
    }

    private static double rand(int seed, int i) {
        return FireMesh.rand(seed, i);
    }

    /** Where {@code blow} throws the sea up: as many to a place far off as to a near one, each as the blow gets to it. */
    public static double[][] spouts(TremorBend.Blow blow) {
        int n = (int) Math.round(6.0 + blow.reach() * 0.5);
        double[][] out = new double[n][];
        double spread = Math.min(Math.PI, blow.spread());
        for (int i = 0; i < n; i++) {
            int own = blow.seed() + i * 101;
            double f = Math.sqrt((i + 0.6) / n);
            double a = ((i * 0.618034) % 1.0 * 2.0 - 1.0) * spread;
            double far = TremorBend.NEAR + (blow.reach() - TremorBend.NEAR) * f;
            double tall = (1.2 + 0.9 * blow.deep()) * (0.55 + 0.45 * rand(own, 2));
            out[i] = new double[] {(blow.dx() * Math.cos(a) - blow.dz() * Math.sin(a)) * far, (blow.dz() * Math.cos(a) + blow.dx() * Math.sin(a)) * far, tall,
                tall * (0.20 + 0.06 * rand(own, 5)), far / blow.speed()};
        }
        return out;
    }

    private static void put(double[] out, int i, double x, double y, double z) {
        out[i] = x;
        out[i + 1] = y;
        out[i + 2] = z;
    }

    static int shade(int rgb, double k) {
        int out = 0;
        for (int s = 0; s < 24; s += 8) {
            out |= (int) Math.max(0.0, Math.min(255.0, (rgb >> s & 255) * k)) << s;
        }
        return out;
    }

    /** One of {@link #spouts}, its foot at ({@code x}, {@code y}, {@code z}) round the eye: a crown of the sea thrown up, falling again. */
    public static void crown(Glass glass, double[] one, double x, double y, double z, double light, double age, int seed) {
        double t = age - one[LATE];
        double up = t / FALLS;
        if (up <= 0.0 || up >= 1.0) {
            return;
        }
        sea(glass, x, y, z, one[WIDE] * (1.0 + 1.8 * up), one[TALL] * 4.0 * up * (1.0 - up), light, 1.0 - TremorArt.ramp(up, 0.6, 1.0), seed);
    }

    /** The sea driven back from a blow {@code r} across, {@code age} ticks ago: a wall of it all round, going out and sinking. */
    public static void parted(Glass glass, double x, double floor, double z, double r, double age, double light, int seed) {
        double life = 44.0;
        if (age < 0.0 || age > life) {
            return;
        }
        for (int i = 0; i < 2; i++) { // (a second one behind it, lower)
            double t = age - i * 4.0;
            if (t > 0.0) {
                double high = r * (i == 0 ? 0.62 : 0.34) * (1.0 - Math.pow(1.0 - Math.min(1.0, t / 7.0), 2.0)) * (1.0 - TremorArt.ramp(t, 9.0, life));
                sea(glass, x, floor, z, r * ((i == 0 ? 0.55 : 0.40) + 1.05 * (1.0 - Math.pow(1.0 - t / life, 2.0))), high, light, 1.0 - TremorArt.ramp(age, 30.0, life), seed + i * 7);
            }
        }
    }

    /** The sea standing up round ({@code x}, {@code floor}, {@code z}) in a wall {@code r} across, {@code high} tall and leaning out over its foot, as light as {@code light}. */
    public static void sea(Glass glass, double x, double floor, double z, double r, double high, double light, double alpha, int seed) {
        if (high < 0.05 || r < 0.3 || alpha < 0.01) {
            return;
        }
        int whole = (int) Math.max(2, Math.round(r * 0.6));
        int n = whole * (int) Math.max(3, Math.min(5, Math.round(10.0 / whole)));
        int tint = shade(0xFFFFFF, light);
        for (int i = 0; i < n; i++) {
            for (int k = 0; k < 4; k++) {
                int at = i + (k == 1 || k == 2 ? 1 : 0);
                double a = at * TURN / n;
                boolean top = k >= 2;
                double tall = high * (0.70 + 0.36 * rand(seed, at % n) + 0.10 * Math.sin(at * TURN * 5.0 / n + seed));
                double far = r + (top ? tall * 0.45 : 0.0);
                put(Q, k * 3, x + Math.cos(a) * far, floor + (top ? tall : -0.2), z + Math.sin(a) * far);
                double u = (double) at * whole / n - Math.floor((double) i * whole / n);
                UV[k * 2] = (float) (Math.min(1.0, u) * 1023.0 / Glass.WIDE);
                UV[k * 2 + 1] = (float) ((Glass.WAVE_Y + (top ? 1.0 : 112.0)) / Glass.HIGH);
            }
            glass.quad(Q, UV, tint, alpha);
        }
    }
}
