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
package com.hexhaki.piece.lesser;

import com.hexhaki.piece.dragon.FireMesh;

/**
 * 5.0.8: what the lesser fruits draw beyond Minecraft's own particles (pure: client/lesser/LesserFx draws it in the world, tools/preview
 * LesserShots on paper): the Beri Beri no Mi's body as a cluster of berry-blue spheres (together as a figure, or apart and floating),
 * a single sphere flying. Every ball lit from above and in front, so it reads as solid. (5.8.6: the Shari Shari's wheels and the Bane
 * Bane's springs are lesser/LimbArt's.)
 */
public final class LesserArt {
    /** The Beri Beri fruit's blue (its logo's berries). */
    public static final int BERRY = 0x3B5BC4;

    /** The body's spheres: x (right), y (up from the feet), z (forward), radius. */
    static final double[][] PARTS = {
        {0, 1.60, 0, 0.27}, {0, 1.22, 0, 0.30}, {0, 0.92, 0, 0.26},
        {-0.40, 1.28, 0, 0.15}, {-0.42, 0.98, 0.02, 0.14}, {0.40, 1.28, 0, 0.15}, {0.42, 0.98, 0.02, 0.14},
        {-0.13, 0.60, 0, 0.16}, {-0.13, 0.24, 0.02, 0.15}, {0.13, 0.60, 0, 0.16}, {0.13, 0.24, 0.02, 0.15},
    };
    static final int RINGS = 8;
    static final int SEGMENTS = 12;
    private static final double[] Q = new double[12];
    private static final int[] C = new int[4];

    private LesserArt() {
    }

    /** One ball, lit: {@code rgb} its colour, {@code alpha} 0 to 1. */
    public static void berry(FireMesh.Sink sink, double x, double y, double z, double r, int rgb, double alpha) {
        if (r < 0.01 || alpha <= 0.0) {
            return;
        }
        for (int i = 0; i < RINGS; i++) {
            double t0 = Math.PI * i / RINGS;
            double t1 = Math.PI * (i + 1) / RINGS;
            for (int j = 0; j < SEGMENTS; j++) {
                double p0 = 2 * Math.PI * j / SEGMENTS;
                double p1 = 2 * Math.PI * (j + 1) / SEGMENTS;
                vertex(0, t0, p0, x, y, z, r, rgb, alpha);
                vertex(1, t0, p1, x, y, z, r, rgb, alpha);
                vertex(2, t1, p1, x, y, z, r, rgb, alpha);
                vertex(3, t1, p0, x, y, z, r, rgb, alpha);
                sink.quad(Q, C);
            }
        }
    }

    private static void vertex(int k, double theta, double phi, double x, double y, double z, double r, int rgb, double alpha) {
        double nx = Math.sin(theta) * Math.cos(phi);
        double ny = Math.cos(theta);
        double nz = Math.sin(theta) * Math.sin(phi);
        Q[k * 3] = x + nx * r;
        Q[k * 3 + 1] = y + ny * r;
        Q[k * 3 + 2] = z + nz * r;
        // a light up and to one side: a soft side, a bright top and a small shine
        double lx = 0.32;
        double ly = 0.78;
        double lz = 0.54;
        double d = Math.max(0.0, nx * lx + ny * ly + nz * lz);
        double light = 0.42 + 0.85 * d;
        double shine = Math.pow(d, 9) * 0.7;
        int cr = (int) Math.min(255, (rgb >> 16 & 0xFF) * light + 255 * shine);
        int cg = (int) Math.min(255, (rgb >> 8 & 0xFF) * light + 255 * shine);
        int cb = (int) Math.min(255, (rgb & 0xFF) * light + 255 * shine);
        C[k] = (int) Math.round(Math.max(0, Math.min(1, alpha)) * 255) << 24 | cr << 16 | cg << 8 | cb;
    }

    /**
     * The Beri Beri body at its feet ({@code x}, {@code y}, {@code z}), facing {@code yaw} (Minecraft's, degrees): {@code spread} 0 its
     * spheres together in a person's shape, 1 each floated out from its middle and bobbing; {@code time} in ticks.
     */
    public static void body(FireMesh.Sink sink, double x, double y, double z, double yaw, double spread, double time, double alpha) {
        double a = Math.toRadians(yaw);
        double fx = -Math.sin(a);
        double fz = Math.cos(a);
        double rx = -Math.cos(a);
        double rz = -Math.sin(a);
        for (int i = 0; i < PARTS.length; i++) {
            double[] p = PARTS[i];
            double ox = p[0];
            double oy = p[1] - 1.0;
            double oz = p[2];
            double len = Math.max(0.15, Math.sqrt(ox * ox + oy * oy + oz * oz));
            double out = spread * 0.45;
            double bob = Math.sin(time * 0.2 + i * 1.7) * 0.07 * spread;
            double lx = ox + ox / len * out;
            double ly = 1.0 + oy + oy / len * out + bob;
            double lz = oz + oz / len * out;
            berry(sink, x + rx * lx + fx * lz, y + ly, z + rz * lx + fz * lz, p[3], BERRY, alpha);
        }
    }
}
