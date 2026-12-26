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
package com.hexhaki.piece.suna;

import com.hexhaki.piece.dragon.FireMesh;

/**
 * What the Suna Suna no Mi's sand is made of (suna/DuneArt puts it together): sprays of it thrown through the air, billows that roll and
 * tear apart, thin dust, loose grains. Everything is relative to the eye, only what faces it is made, and what is far or small is made
 * coarser.
 */
public final class SandMatter {
    private SandMatter() {
    }

    static final double TURN = Math.PI * 2.0;
    static final double GOLDEN = 2.399963;
    /** From the deepest shadow to sand in full sunlight. */
    private static final int[] SAND = {0x3A2318, 0x5C3A24, 0x855631, 0xA9713F, 0xC68F52, 0xDBAC6C, 0xEAC68A, 0xF6DEAA, 0xFFF1CC};

    static double clamp(double v) {
        return v < 0.0 ? 0.0 : Math.min(v, 1.0);
    }

    static double smooth(double v) {
        double c = clamp(v);
        return c * c * (3.0 - 2.0 * c);
    }

    /** Fast at first, settling. */
    static double ease(double v) {
        double c = 1.0 - clamp(v);
        return 1.0 - c * c * c;
    }

    static double rnd(int seed, int i) {
        return FireMesh.rand(seed, i);
    }

    /** {@code most} of something, fewer with the effects turned down, never under {@code least}. */
    static int count(int most, int least) {
        return Math.max(least, (int) Math.round(most * FireMesh.quality));
    }

    /** Sand of {@code tone} (0 the deepest shadow, 8 full sunlight). */
    static int sand(double tone, double alpha) {
        if (paint != null) {
            return paint.light(tone, alpha);
        }
        double t = Math.max(0.0, Math.min(SAND.length - 1.001, tone));
        int i = (int) t;
        return FireMesh.argb(alpha, FireMesh.mix(SAND[i], SAND[i + 1], t - i));
    }

    /** The colour of one facet: {@code argb} lighter or darker by {@code by}, so that a surface is made of grains and not of cream. */
    static int grit(int argb, double by) {
        double k = 1.0 + by;
        int r = (int) Math.min(255.0, (argb >> 16 & 255) * k);
        int g = (int) Math.min(255.0, (argb >> 8 & 255) * k);
        int b = (int) Math.min(255.0, (argb & 255) * k);
        return argb & 0xFF000000 | r << 16 | g << 8 | b;
    }

    /** How much lighter or darker the facet {@code i} of the surface {@code seed} is. */
    static double facet(int seed, int i) {
        return 0.3 * (FireMesh.rand(seed + 77, i) - 0.5);
    }

    /** A facet with a corner of each colour, all of them lighter or darker by {@code by}. */
    static void facet(FireMesh.Sink sink, double ax, double ay, double az, int ca, double bx, double by, double bz, int cb, double cx, double cy, double cz, int cc, double dx, double dy,
        double dz, int cd, double shade) {
        FireMesh.quad(sink, ax, ay, az, grit(ca, shade), bx, by, bz, grit(cb, shade), cx, cy, cz, grit(cc, shade), dx, dy, dz, grit(cd, shade));
    }

    /** A grain or a clod {@code size} across at (x, y, z), drawn out along the way (vx, vy, vz) it flies. */
    static void grain(FireMesh.Sink sink, double x, double y, double z, double vx, double vy, double vz, double size, double tone, double alpha) {
        double el = Math.sqrt(x * x + y * y + z * z);
        if (alpha < 0.03 || size < el * 0.0009 || el < 0.12) {
            return;
        }
        double v = Math.sqrt(vx * vx + vy * vy + vz * vz);
        double tx = v < 1.0E-4 ? 0.0 : vx / v;
        double ty = v < 1.0E-4 ? 1.0 : vy / v;
        double tz = v < 1.0E-4 ? 0.0 : vz / v;
        double sx = (ty * z - tz * y) / el;
        double sy = (tz * x - tx * z) / el;
        double sz = (tx * y - ty * x) / el;
        double long_ = size * (0.6 + Math.min(0.8, v));
        double w = size * 0.55;
        int dark = sand(tone - 1.2, alpha);
        int light = sand(tone + 0.8, alpha);
        FireMesh.quad(sink, x - tx * long_, y - ty * long_, z - tz * long_, dark, x + sx * w, y + sy * w, z + sz * w, light, x + tx * long_, y + ty * long_, z + tz * long_, light,
            x - sx * w, y - sy * w, z - sz * w, dark);
    }

    private static final double[] L = new double[9];
    private static final double[] M = new double[9];
    private static final int[] C = new int[6];

    /**
     * Sand thrown along {@code path} ({@code n} points): tongues of it side by side, narrow where they leave, {@code width} across where
     * they are widest, each running out to its own ragged point, streaming along the way they go. {@code tone} is the light on it;
     * {@code torn} goes from 0 (whole) to 1 (nothing left of it).
     */
    static void spray(FireMesh.Sink sink, double[] path, int n, double width, double tone, double alpha, double torn, double time, int seed) {
        if (alpha < 0.03 || torn >= 1.0 || width < 0.004) {
            return;
        }
        int mid = n / 2 * 3;
        double near = Math.sqrt(path[mid] * path[mid] + path[mid + 1] * path[mid + 1] + path[mid + 2] * path[mid + 2]);
        double seen = width / Math.max(0.2, near) * FireMesh.quality;
        int lanes = seen > 0.09 ? 8 : seen > 0.045 ? 6 : seen > 0.02 ? 4 : seen > 0.008 ? 3 : 2;
        for (int l = 0; l < lanes; l++) {
            double mine = ((l + 0.5) / lanes * 2.0 - 1.0) * 0.72;
            double from = 0.3 * rnd(seed, l * 3 + 1) * Math.abs(mine) + 0.4 * torn * rnd(seed, l * 3 + 2);
            double to = 1.0 - 0.6 * rnd(seed, l * 3 + 3) * (0.35 + 0.65 * Math.abs(mine)) - 0.2 * torn;
            double light = tone + 2.4 * (rnd(seed, l + 40) - 0.5) + 0.7 * mine;
            double half = width * (1.0 + 0.8 * rnd(seed, l + 60)) / lanes;
            double lost = smooth((torn * 1.15 - 0.45 - 0.35 * rnd(seed, l + 50)) / 0.3);
            if (lost >= 1.0) {
                continue;
            }
            boolean begun = false;
            for (int i = 0; i < n; i++) {
                double u = i / (n - 1.0);
                double v = (u - from) / Math.max(0.05, to - from);
                int a = i * 3;
                int b = Math.min(n - 1, i + 1) * 3;
                int c = Math.max(0, i - 1) * 3;
                double tx = path[b] - path[c];
                double ty = path[b + 1] - path[c + 1];
                double tz = path[b + 2] - path[c + 2];
                double px = path[a];
                double py = path[a + 1];
                double pz = path[a + 2];
                double sx = ty * pz - tz * py;
                double sy = tz * px - tx * pz;
                double sz = tx * py - ty * px;
                double sl = Math.max(1.0E-7, Math.sqrt(sx * sx + sy * sy + sz * sz));
                double open = width * (0.3 + 0.7 * smooth(u * 1.7));
                double wander = 0.16 * FireMesh.noise(u * 2.6 - time * 0.12, l * 3.7, seed * 0.37, seed + 5);
                double at = (mine + wander) * open;
                double w = half * Math.sqrt(clamp(v * 2.6)) * Math.pow(clamp(1.0 - v), 0.6);
                double streak = FireMesh.noise(u * 5.0 - time * 0.24, l * 5.1, 3.0, seed + 11);
                double whole = clamp(1.25 + 0.75 * streak - 2.2 * torn);
                double e = alpha * whole * (1.0 - lost) * (v <= 0.0 || v >= 1.0 ? 0.0 : 1.0);
                for (int k = 0; k < 3; k++) {
                    double off = (at + (k - 1) * w) / sl;
                    M[k * 3] = px + sx * off;
                    M[k * 3 + 1] = py + sy * off;
                    M[k * 3 + 2] = pz + sz * off;
                }
                C[3] = sand(light - 1.5 + 0.8 * streak, e);
                C[4] = sand(light + 1.1 + 1.1 * streak, e);
                C[5] = sand(light - 0.3 + 0.8 * streak, e * 0.92);
                if (begun && ((C[0] | C[1] | C[2] | C[3] | C[4] | C[5]) >>> 24) != 0) {
                    double shade = facet(seed + l * 13, i);
                    for (int k = 0; k < 2; k++) {
                        facet(sink, L[k * 3], L[k * 3 + 1], L[k * 3 + 2], C[k], L[k * 3 + 3], L[k * 3 + 4], L[k * 3 + 5], C[k + 1], M[k * 3 + 3], M[k * 3 + 4], M[k * 3 + 5], C[k + 4],
                            M[k * 3], M[k * 3 + 1], M[k * 3 + 2], C[k + 3], shade);
                    }
                }
                begun = true;
                System.arraycopy(M, 0, L, 0, 9);
                System.arraycopy(C, 3, C, 0, 3);
            }
        }
    }

    private static final int AROUND = 40;
    private static final int DOWN = 22;
    private static final double[] V = new double[(AROUND + 1) * (DOWN + 1) * 3];
    private static final double[] N = new double[(AROUND + 1) * (DOWN + 1)];
    private static final int[] K = new int[(AROUND + 1) * (DOWN + 1)];

    /**
     * A billow of sand, {@code radius} across from its middle and {@code tall} times as high: rolling as it goes, lit from above and in
     * deep shadow beneath, its outline ragged; {@code torn} 0 whole, on to 1 where the last of it has blown apart.
     */
    static void billow(FireMesh.Sink sink, double x, double y, double z, double radius, double tall, double tone, double torn, double alpha, double time, int seed) {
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
                K[at] = sand(tone - 1.9 + 2.1 * (0.9 * dy + 0.35 * dx) + 1.3 * big + 3.0 * lobe, alpha * whole * edge);
            }
        }
        sheet(sink, around, down, seed, paint == null ? 0.22 : 0.05);
    }

    /** What a cloud is painted with while {@link #cloud} draws it; null: sand. */
    private static com.hexhaki.piece.matter.Matter paint;

    /** {@link #billow} in any other matter's colours (the dust a blow throws up). */
    public static void cloud(com.hexhaki.piece.matter.Matter of, FireMesh.Sink sink, double x, double y, double z, double radius, double tall, double tone, double torn, double alpha, double time,
        int seed) {
        paint = of;
        billow(sink, x, y, z, radius, tall, tone, torn, alpha, time, seed);
        paint = null;
    }

    /** Dust hanging in the air: thin, soft at its edges, seen through. */
    static void dust(FireMesh.Sink sink, double x, double y, double z, double radius, double alpha, double time, int seed) {
        double dist = Math.sqrt(x * x + y * y + z * z);
        if (radius < 0.02 || alpha < 0.02 || dist < radius * 1.12) {
            return;
        }
        double seen = radius / dist * FireMesh.quality;
        int around = seen > 0.15 ? 18 : seen > 0.05 ? 13 : 9;
        int down = seen > 0.15 ? 10 : seen > 0.05 ? 8 : 6;
        double ox = rnd(seed, 1) * 40.0;
        double oy = rnd(seed, 2) * 40.0 - time * 0.03;
        double oz = rnd(seed, 3) * 40.0;
        for (int j = 0; j <= down; j++) {
            double lat = Math.PI * j / down;
            double c = Math.sin(lat);
            double dy = Math.cos(lat);
            for (int i = 0; i <= around; i++) {
                int at = j * (around + 1) + i;
                double lon = TURN * (i == around ? 0 : i) / around;
                double dx = Math.cos(lon) * c;
                double dz = Math.sin(lon) * c;
                if (away(at, x, y, z, dx, dy, dz, radius, radius)) {
                    continue;
                }
                double big = FireMesh.noise(dx * 1.7 + ox, dy * 1.7 + oy, dz * 1.7 + oz, seed);
                double r = radius * (0.86 + 0.28 * big);
                double facing = put(at, x + dx * r, y + dy * r, z + dz * r, dx, dy, dz);
                double thick = clamp(facing * 1.15 - 0.08) * clamp(0.72 + 0.8 * big);
                K[at] = sand(5.2 + 1.6 * dy + 1.0 * big, alpha * thick);
            }
        }
        sheet(sink, around, down, seed, 0.1);
    }

    /**
     * Sand pressed into a ball: bands of it, light and dark, dragged round by the turning and folded into each other, faster at the waist
     * than at the poles, its edge in shadow.
     */
    static void pressed(FireMesh.Sink sink, double x, double y, double z, double radius, double time, int seed) {
        double dist = Math.sqrt(x * x + y * y + z * z);
        if (radius < 0.01 || dist < radius * 1.06) {
            return;
        }
        double seen = radius / dist * FireMesh.quality;
        int around = seen > 0.12 ? AROUND : seen > 0.04 ? 28 : 16;
        int down = seen > 0.12 ? DOWN : seen > 0.04 ? 14 : 9;
        for (int j = 0; j <= down; j++) {
            double lat = Math.PI * j / down;
            double c = Math.sin(lat);
            double dy = Math.cos(lat);
            double spin = time * 0.3 * (0.6 + 0.7 * c);
            for (int i = 0; i <= around; i++) {
                int at = j * (around + 1) + i;
                double lon = time * 0.3 + TURN * (i == around ? 0 : i) / around;
                double dx = Math.cos(lon) * c;
                double dz = Math.sin(lon) * c;
                if (away(at, x, y, z, dx, dy, dz, radius, radius)) {
                    continue;
                }
                double qx = Math.cos(lon - spin) * c;
                double qz = Math.sin(lon - spin) * c;
                double fold = FireMesh.noise(qx * 1.5, dy * 2.0 + 5.0, qz * 1.5, seed + 3);
                double band = FireMesh.noise(qx * 1.7, dy * 9.0 + fold * 2.6, qz * 1.7, seed);
                double grit = FireMesh.noise(qx * 9.0, dy * 11.0, qz * 9.0, seed + 5);
                double r = radius * (0.97 + 0.05 * band);
                double facing = put(at, x + dx * r, y + dy * r, z + dz * r, dx, dy, dz);
                double rim = 1.0 - clamp(facing);
                K[at] = sand(4.0 + 1.7 * dy + 2.2 * band + 0.9 * grit - 2.0 * rim * rim, 1.0);
            }
        }
        sheet(sink, around, down, seed, 0.3);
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
