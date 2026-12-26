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
package com.hexhaki.piece.matter;

import com.hexhaki.piece.dragon.FireMesh;

/**
 * Clouds of dust, steam, cream and air, in any matter's colours: they roll as they go, lit from above and in deep shadow beneath, and
 * tear apart. Everything is relative to the eye, only what faces it is made, and what is far or small is made coarser.
 */
public final class Clouds {
    private Clouds() {
    }

    private static final double TURN = Math.PI * 2.0;

    private static double clamp(double v) {
        return v < 0.0 ? 0.0 : Math.min(v, 1.0);
    }

    private static double rnd(int seed, int i) {
        return FireMesh.rand(seed, i);
    }

    /** The colour of one facet: {@code argb} lighter or darker by {@code by}, so that a surface is made of grains and not of cream. */
    private static int grit(int argb, double by) {
        double k = 1.0 + by;
        int r = (int) Math.min(255.0, (argb >> 16 & 255) * k);
        int g = (int) Math.min(255.0, (argb >> 8 & 255) * k);
        int b = (int) Math.min(255.0, (argb & 255) * k);
        return argb & 0xFF000000 | r << 16 | g << 8 | b;
    }

    /** How much lighter or darker the facet {@code i} of the surface {@code seed} is. */
    private static double facet(int seed, int i) {
        return 0.3 * (FireMesh.rand(seed + 77, i) - 0.5);
    }

    /** A facet with a corner of each colour, all of them lighter or darker by {@code by}. */
    private static void facet(FireMesh.Sink sink, double ax, double ay, double az, int ca, double bx, double by, double bz, int cb, double cx, double cy, double cz, int cc, double dx, double dy,
        double dz, int cd, double shade) {
        FireMesh.quad(sink, ax, ay, az, grit(ca, shade), bx, by, bz, grit(cb, shade), cx, cy, cz, grit(cc, shade), dx, dy, dz, grit(cd, shade));
    }

    private static final int AROUND = 32;
    private static final int DOWN = 17;
    private static final double[] V = new double[(AROUND + 1) * (DOWN + 1) * 3];
    private static final double[] N = new double[(AROUND + 1) * (DOWN + 1)];
    private static final int[] K = new int[(AROUND + 1) * (DOWN + 1)];

    /**
     * A cloud of {@code of}, {@code radius} across from its middle and {@code tall} times as high: rolling as it goes, lit from above and in
     * deep shadow beneath, its outline ragged; {@code torn} 0 whole, on to 1 where the last of it has blown apart.
     */
    public static void cloud(Matter of, FireMesh.Sink sink, double x, double y, double z, double radius, double tall, double tone, double torn, double alpha, double time, int seed) {
        double dist = Math.sqrt(x * x + y * y + z * z);
        if (radius < 0.02 || alpha < 0.02 || torn >= 1.0 || dist < radius * Math.max(1.0, tall) * 1.12) {
            return; // (with the eye in it, it would fill the view with one colour)
        }
        double seen = radius / dist * FireMesh.quality;
        int around = seen > 0.25 ? 32 : seen > 0.08 ? 23 : seen > 0.03 ? 14 : 9;
        int down = seen > 0.25 ? 17 : seen > 0.08 ? 12 : seen > 0.03 ? 8 : 5;
        double ox = rnd(seed, 1) * 40.0;
        double oy = rnd(seed, 2) * 40.0 - time * 0.05;
        double oz = rnd(seed, 3) * 40.0;
        double turn = rnd(seed, 4) * TURN;
        for (int j = 0; j <= down; j++) {
            double lat = Math.PI * j / down;
            double c = Math.sin(lat);
            double dy = Math.cos(lat);
            for (int i = 0; i <= around; i++) {
                int at = j * (around + 1) + i;
                double lon = turn + TURN * (i == around ? 0 : i) / around;
                double dx = Math.cos(lon) * c;
                double dz = Math.sin(lon) * c;
                if (away(at, x, y, z, dx, dy, dz, radius, radius * tall)) {
                    continue;
                }
                double big = FireMesh.noise(dx * 1.5 + ox, dy * 1.5 + oy, dz * 1.5 + oz, seed);
                double fine = FireMesh.noise(dx * 3.1 + oz, dy * 3.1 + oy * 1.9, dz * 3.1 + ox, seed + 9);
                double fold = Math.min(1.0, Math.abs(fine) * 3.4);
                double lobe = fold * (2.0 - fold);
                double r = radius * (0.76 + 0.2 * big + 0.24 * lobe);
                double facing = put(at, x + dx * r, y + dy * r * tall, z + dz * r, dx, dy, dz);
                double edge = clamp((facing + 0.3 * big + 0.36 * fine) * 2.6);
                double whole = torn <= 0.0 ? 1.0 : clamp((0.85 + 0.42 * big + 0.5 * fine - 1.75 * torn) * 2.4);
                K[at] = of.light(tone - 1.9 + 2.1 * (0.9 * dy + 0.35 * dx) + 1.3 * big + 3.0 * lobe, alpha * whole * edge);
            }
        }
        sheet(sink, around, down, seed, 0.05);
    }

    /** The corner {@code at} of the grid at its place; how squarely it faces the eye. */
    private static double put(int at, double px, double py, double pz, double dx, double dy, double dz) {
        V[at * 3] = px;
        V[at * 3 + 1] = py;
        V[at * 3 + 2] = pz;
        return N[at] = -(dx * px + dy * py + dz * pz) / Math.max(1.0E-6, Math.sqrt(px * px + py * py + pz * pz));
    }

    /** Whether the corner {@code at} of the grid lies well round the far side, where nothing of it is seen: it is set down there, clear. */
    private static boolean away(int at, double x, double y, double z, double dx, double dy, double dz, double wide, double high) {
        K[at] = 0;
        return put(at, x + dx * wide, y + dy * high, z + dz * wide, dx, dy, dz) <= -0.3;
    }

    /** The grid in {@link #V}, only what of it faces the eye, each facet {@code grit} times as grainy as sand is. */
    private static void sheet(FireMesh.Sink sink, int around, int down, int seed, double grit) {
        for (int j = 0; j < down; j++) {
            for (int i = 0; i < around; i++) {
                int a = j * (around + 1) + i;
                int d = a + around + 1;
                if (N[a] < -0.1 && N[a + 1] < -0.1 && N[d] < -0.1 && N[d + 1] < -0.1 || ((K[a] | K[a + 1] | K[d] | K[d + 1]) >>> 24) == 0) {
                    continue;
                }
                facet(sink, V[a * 3], V[a * 3 + 1], V[a * 3 + 2], K[a], V[d * 3], V[d * 3 + 1], V[d * 3 + 2], K[d], V[d * 3 + 3], V[d * 3 + 4], V[d * 3 + 5], K[d + 1], V[a * 3 + 3],
                    V[a * 3 + 4], V[a * 3 + 5], K[a + 1], grit * facet(seed, j * 64 + i));
            }
        }
    }
}
