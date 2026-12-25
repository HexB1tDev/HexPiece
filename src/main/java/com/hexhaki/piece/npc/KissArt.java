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
package com.hexhaki.piece.npc;

import com.hexhaki.piece.dragon.FireMesh;

/**
 * What hangs in the air about a kiss (pure, 3D meshes: client/npc/KissFx draws it, tools/preview/KissShots renders it): a soft rose glow where
 * the lips meet, a heart swelling out of it, and small hearts rising on either side for as long as it lasts, each round and lit from above,
 * turning as it climbs. Everything follows from the time alone, so every screen shows the same.
 */
public final class KissArt {
    static final int ROSE = 0xFF4F7E;
    static final int LIGHT = 0xFFC2D2;
    static final int SHADE = 0xB81E52;
    static final int GLOW = 0xFF9DB8;
    /** A small heart's life, how often one sets out, how high it climbs (ticks, ticks, blocks). */
    static final int LIFE = 34;
    static final int EVERY = 5;
    /** ... and how often one more may, in a kiss that has grown wild. */
    static final int MORE = 2;
    static final double CLIMB = 0.95;
    /** The heart's outline, and the rings that round it: how far out, how thick (of its size). */
    static final int AROUND = 22;
    static final double[] OUTLINE = new double[AROUND * 2];
    static final double[][] RINGS = {{1.0, 0.0}, {0.9, 0.17}, {0.62, 0.3}, {0.28, 0.37}, {0.0, 0.39}};

    static {
        for (int i = 0; i < AROUND; i++) {
            double u = Math.PI * 2.0 * i / AROUND;
            double s = Math.sin(u);
            OUTLINE[i * 2] = s * s * s;
            OUTLINE[i * 2 + 1] = (13.0 * Math.cos(u) - 5.0 * Math.cos(2.0 * u) - 2.0 * Math.cos(3.0 * u) - Math.cos(4.0 * u) + 2.5) / 16.0;
        }
    }

    private KissArt() {
    }

    /**
     * All of it at {@code t} ticks into the scene: {@code (x, y, z)} where the lips meet (from the camera), {@code yaw} the way the player
     * faces (degrees), the lips together from {@code touch} to {@code apart}; {@code hearts} how many of them (1 a kiss's, less a hug's).
     */
    public static void draw(FireMesh.Sink sink, double x, double y, double z, double yaw, double t, double touch, double apart, double hearts, int seed) {
        draw(sink, x, y, z, yaw, t, touch, apart, hearts, false, seed);
    }

    /** ... {@code grows}: a kiss that grows as it is held ({@link Kiss#heat}): more hearts the longer it lasts, bigger, the glow stronger. */
    public static void draw(FireMesh.Sink sink, double x, double y, double z, double yaw, double t, double touch, double apart, double hearts, boolean grows, int seed) {
        double in = t - touch;
        if (in < 0.0) {
            return;
        }
        double held = Kiss.smooth(in / 6.0) * (1.0 - Kiss.smooth((t - apart) / 12.0));
        if (held > 0.01) {
            double heat = grows ? Kiss.heat(in) : 0.0;
            double beat = (0.85 + 0.15 * Math.sin(in * 0.32) + 0.12 * heat * Math.sin(in * 0.55)) * (1.0 + 0.6 * heat);
            FireMesh.shell(sink, x, y, z, 0.62, GLOW, 0.16 * held * beat * hearts, 0.0);
            FireMesh.shell(sink, x, y, z, 0.3, LIGHT, 0.2 * held * beat * hearts, 0.0);
        }
        double a = Math.toRadians(yaw);
        // each heart faces the one who looks on, turning a little to either side
        double face = Math.atan2(x, z);
        // the way across the two of them, where the hearts drift out to
        double rx = -Math.cos(a);
        double rz = -Math.sin(a);
        if (hearts >= 1.0 && in < 26.0) {
            // the one that swells out of the kiss
            double grown = 0.17 * back(in / 9.0) * (1.0 - Kiss.smooth((in - 17.0) / 9.0));
            heart(sink, x, y + 0.42 + 0.3 * Kiss.smooth(in / 24.0), z, grown, face + 0.45 * Math.sin(in * 0.16), 0.12 * Math.sin(in * 0.3), 1.0);
        }
        if (grows) {
            // the wild ones between: from either side of them, higher and quicker, more and more of them
            int from = Math.max(0, (int) Math.floor((in - LIFE) / MORE));
            int to = (int) Math.floor(Math.min(in, apart - touch) / MORE);
            for (int i = from; i <= to; i++) {
                double born = i * MORE;
                double age = (in - born) / LIFE;
                double heat = Kiss.heat(born);
                if (age < 0.0 || age >= 1.0 || FireMesh.rand(seed, i * 11 + 401) > 0.85 * heat) {
                    continue;
                }
                double way = FireMesh.rand(seed, i * 11 + 402) * Math.PI * 2.0;
                double out = 0.14 + (0.34 + 0.3 * FireMesh.rand(seed, i * 11 + 403)) * (1.0 - (1.0 - age) * (1.0 - age));
                double up = -0.3 + (1.0 + 0.6 * FireMesh.rand(seed, i * 11 + 404)) * age;
                double size = (0.045 + 0.045 * FireMesh.rand(seed, i * 11 + 405)) * back(age / 0.16) * (1.0 - Kiss.smooth((age - 0.62) / 0.38));
                heart(sink, x + Math.cos(way) * out, y + up, z + Math.sin(way) * out, size, face + 0.7 * Math.sin(way + age * 6.0), 0.24 * Math.sin(in * 0.21 + i), 1.0);
            }
        }
        int first = Math.max(0, (int) Math.floor((in - LIFE) / EVERY));
        int last = (int) Math.floor(Math.min(in, apart - touch) / EVERY);
        for (int i = first; i <= last; i++) {
            if (FireMesh.rand(seed, i * 7 + 5) > hearts) {
                continue;
            }
            double age = (in - i * EVERY) / LIFE;
            if (age < 0.0 || age >= 1.0) {
                continue;
            }
            double side = (i & 1) == 0 ? 1.0 : -1.0;
            double out = side * (0.2 + 0.26 * FireMesh.rand(seed, i * 7 + 1) + 0.18 * age + 0.05 * Math.sin(in * 0.2 + i * 2.1));
            double along = (FireMesh.rand(seed, i * 7 + 2) - 0.5) * 0.4;
            double up = -0.12 + CLIMB * (0.75 + 0.5 * FireMesh.rand(seed, i * 7 + 3)) * (1.0 - (1.0 - age) * (1.0 - age) * 0.55 - 0.45 * (1.0 - age));
            double size = (0.05 + 0.035 * FireMesh.rand(seed, i * 7 + 4)) * back(age / 0.18) * (1.0 - Kiss.smooth((age - 0.68) / 0.32));
            heart(sink, x + rx * out + rz * along, y + up, z + rz * out - rx * along, size, face + side * 0.8 * Math.sin(1.0 + age * 5.0), side * 0.22 * Math.sin(in * 0.17 + i), 1.0);
        }
    }

    /** Out past its size and back to it (0 to 1). */
    static double back(double t) {
        double u = 1.0 - Math.max(0.0, Math.min(1.0, t));
        return 1.0 - u * u * (2.70158 * u - 1.70158);
    }

    private static final double[] AT = new double[AROUND * 6];
    private static final int[] LIT = new int[AROUND * 2];

    /** A round heart of {@code size} (half its width), turned by {@code yaw} about its height and rolled by {@code roll} (radians). */
    public static void heart(FireMesh.Sink sink, double x, double y, double z, double size, double yaw, double roll, double alpha) {
        if (size < 0.004 || alpha < 0.01) {
            return;
        }
        double cy = Math.cos(yaw);
        double sy = Math.sin(yaw);
        double cr = Math.cos(roll);
        double sr = Math.sin(roll);
        for (int side = -1; side <= 1; side += 2) {
            for (int ring = 0; ring < RINGS.length; ring++) {
                double out = RINGS[ring][0];
                double deep = RINGS[ring][1] * side;
                for (int i = 0; i < AROUND; i++) {
                    double u = OUTLINE[i * 2] * out;
                    double v = OUTLINE[i * 2 + 1] * out;
                    double w = u * cr - v * sr;
                    double h = u * sr + v * cr;
                    int k = (AROUND + i) * 3;
                    AT[k] = x + (w * cy + deep * sy) * size;
                    AT[k + 1] = y + h * size;
                    AT[k + 2] = z + (-w * sy + deep * cy) * size;
                    // lit from above: the lobes bright, the point in shade, a shine on one shoulder
                    double light = 0.52 + 0.42 * h + 0.12 * Math.abs(deep);
                    int c = light > 0.55 ? FireMesh.mix(ROSE, LIGHT, (light - 0.55) * 1.1) : FireMesh.mix(SHADE, ROSE, Math.max(0.0, light) / 0.55);
                    double shine = 1.0 - Math.hypot(w + 0.42, h - 0.45) / 0.3;
                    LIT[AROUND + i] = FireMesh.argb(alpha, shine > 0.0 && ring > 0 ? FireMesh.mix(c, 0xFFFFFF, Math.min(0.85, shine * 1.4)) : c);
                }
                if (ring > 0) {
                    for (int i = 0; i < AROUND; i++) {
                        int j = (i + 1) % AROUND;
                        FireMesh.quad(sink, AT[i * 3], AT[i * 3 + 1], AT[i * 3 + 2], LIT[i], AT[j * 3], AT[j * 3 + 1], AT[j * 3 + 2], LIT[j],
                            AT[(AROUND + j) * 3], AT[(AROUND + j) * 3 + 1], AT[(AROUND + j) * 3 + 2], LIT[AROUND + j],
                            AT[(AROUND + i) * 3], AT[(AROUND + i) * 3 + 1], AT[(AROUND + i) * 3 + 2], LIT[AROUND + i]);
                    }
                }
                System.arraycopy(AT, AROUND * 3, AT, 0, AROUND * 3);
                System.arraycopy(LIT, AROUND, LIT, 0, AROUND);
            }
        }
    }
}
