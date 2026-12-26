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
 * What the fruits' light, air and shock are made of, each in the colours of its own fruit (one of these per palette, nine tones from the
 * darkest to white): wavefronts, bright at the crest with a veil swept back behind it, bubbles whose skin shimmers in bands, streaks,
 * glints and flares, sparks that leap out and hang, and the rolling light of a burst. Everything is relative to the eye, only what faces it
 * is made, and what is far or small is made coarser. Drawn from one thread at a time (the scratch arrays are shared).
 */
public final class Matter {
    /** The nine tones, darkest first. */
    private final int[] tones;

    public Matter(int... tones) {
        this.tones = tones;
    }

    public static final double TURN = Math.PI * 2.0;
    public static final double GOLDEN = 2.399963;

    public static double clamp(double v) {
        return v < 0.0 ? 0.0 : Math.min(v, 1.0);
    }

    public static double smooth(double v) {
        double c = clamp(v);
        return c * c * (3.0 - 2.0 * c);
    }

    /** Fast at first, settling. */
    public static double ease(double v) {
        double c = 1.0 - clamp(v);
        return 1.0 - c * c * c;
    }

    /** How far something thrown out has come ({@code u} of its time, 0 to 1): almost all the way at once, then it hangs in the air. */
    public static double hang(double u) {
        return 1.0 - Math.exp(-6.5 * clamp(u)) + 0.04 * clamp(u);
    }

    public static double rnd(int seed, int i) {
        return FireMesh.rand(seed, i);
    }

    /** {@code most} of something, fewer with the effects turned down, never under {@code least}. */
    public static int count(int most, int least) {
        return Math.max(least, (int) Math.round(most * FireMesh.quality));
    }

    /** The colour of {@code tone} (0 the darkest, 8 white). */
    public int light(double tone, double alpha) {
        double t = Math.max(0.0, Math.min(this.tones.length - 1.001, tone));
        int i = (int) t;
        return FireMesh.argb(clamp(alpha), FireMesh.mix(this.tones[i], this.tones[i + 1], t - i));
    }

    // ------------------------------------------------------------------------------------------------------ wavefronts

    /** A wavefront's section, from the veil behind it over the crest to its outer edge: how far out, how far back, its light, how solid. */
    private static final double[] OUT = {-0.7, -0.24, 0.0, 0.17, 0.5};
    private static final double[] BACK = {1.05, 0.34, 0.0, 0.16, 0.7};
    private static final double[] TONE = {2.4, 4.2, 7.3, 5.0, 2.6};
    private static final double[] SOLID = {0.0, 0.55, 1.0, 0.8, 0.0};
    private static final double[] AXES = new double[6];
    private static final double[] A = new double[15];
    private static final double[] B = new double[15];
    private static final int[] CA = new int[5];
    private static final int[] CB = new int[5];

    /**
     * A wavefront round the unit way (ux, uy, uz), {@code radius} out from (x, y, z) and {@code width} deep: a bright crest that runs
     * brighter and dimmer round it, a veil of light swept back behind. {@code lean} widens the section along the way (1 a bell,
     * under 0 one that opens the other way), {@code from} to {@code to} (0 to 1) is how much of the circle is lit.
     */
    public void front(FireMesh.Sink sink, double x, double y, double z, double ux, double uy, double uz, double radius, double width, double lean, double alpha, double from, double to,
        double time, int seed) {
        double el = Math.sqrt(x * x + y * y + z * z);
        if (alpha < 0.02 || radius < 0.01 || to <= from || width < el * 0.0012) {
            return;
        }
        FireMesh.basis(ux, uy, uz, AXES);
        double seen = radius / Math.max(0.6, el) * FireMesh.quality;
        int n = seen > 0.5 ? 40 : seen > 0.18 ? 30 : seen > 0.07 ? 20 : seen > 0.025 ? 14 : 9;
        n = Math.max(3, (int) Math.ceil(n * (to - from)));
        int first = width > el * 0.012 ? 0 : 1; // (from afar the crest and its glow are all there is to see)
        for (int i = 0; i <= n; i++) {
            double u = from + (to - from) * i / n;
            double a = u * TURN;
            double c = Math.cos(a);
            double s = Math.sin(a);
            double ox = AXES[0] * c + AXES[3] * s;
            double oy = AXES[1] * c + AXES[4] * s;
            double oz = AXES[2] * c + AXES[5] * s;
            double run = Math.sin(a * 3.0 + time * 0.23 + seed) * 0.5 + Math.sin(a * 5.0 - time * 0.31 + seed * 1.7) * 0.5;
            double r = radius * (1.0 + 0.018 * run);
            double bright = 0.74 + 0.26 * run;
            for (int k = first; k < 5; k++) {
                double out = Math.max(0.0, r + OUT[k] * width);
                double back = BACK[k] * width * lean;
                B[k * 3] = x + ox * out - ux * back;
                B[k * 3 + 1] = y + oy * out - uy * back;
                B[k * 3 + 2] = z + oz * out - uz * back;
                CB[k] = light(TONE[k] + 0.7 * run, alpha * SOLID[k] * bright);
            }
            if (i > 0) {
                for (int k = first; k < 4; k++) {
                    int p = k * 3;
                    FireMesh.quad(sink, A[p], A[p + 1], A[p + 2], CA[k], B[p], B[p + 1], B[p + 2], CB[k], B[p + 3], B[p + 4], B[p + 5], CB[k + 1], A[p + 3], A[p + 4], A[p + 5], CA[k + 1]);
                }
            }
            System.arraycopy(B, 0, A, 0, 15);
            System.arraycopy(CB, 0, CA, 0, 5);
        }
    }

    /** A whole wavefront. */
    public void front(FireMesh.Sink sink, double x, double y, double z, double ux, double uy, double uz, double radius, double width, double lean, double alpha, double time, int seed) {
        front(sink, x, y, z, ux, uy, uz, radius, width, lean, alpha, 0.0, 1.0, time, seed);
    }

    // ------------------------------------------------------------------------------------------------------ bubbles

    private static double[] rowA = new double[3 * 49];
    private static double[] rowB = new double[3 * 49];
    private static int[] litA = new int[49];
    private static int[] litB = new int[49];

    /**
     * A bubble of slow time round (x, y, z): clear where it is looked straight through ({@code clear} of it there), its outline bright
     * ({@code rim}), bands of light rising over its skin. Only what lies above {@code floor} (-1 to 1 of its height) is made. {@code torn}
     * goes from 0 (whole) to 1: its skin tears open from the top.
     */
    public void bubble(FireMesh.Sink sink, double x, double y, double z, double radius, double clear, double rim, double floor, double torn, double time, int seed) {
        double el = Math.sqrt(x * x + y * y + z * z);
        if (radius < 0.02 || Math.max(clear, rim) < 0.01 || torn >= 1.0 || radius < el * 0.003) {
            return;
        }
        double seen = radius / Math.max(0.6, el) * FireMesh.quality;
        int across = seen > 0.6 ? 44 : seen > 0.25 ? 32 : seen > 0.08 ? 20 : 12;
        double low = Math.asin(Math.max(-1.0, Math.min(0.98, floor)));
        int rows = Math.max(3, (int) Math.round(across * 0.5 * (Math.PI / 2.0 - low) / Math.PI));
        for (int j = 0; j <= rows; j++) {
            double b = low + (Math.PI / 2.0 - low) * j / rows;
            double cb = Math.cos(b);
            double sb = Math.sin(b);
            for (int i = 0; i <= across; i++) {
                double a = TURN * i / across;
                double nx = Math.cos(a) * cb;
                double nz = Math.sin(a) * cb;
                double swell = FireMesh.noise(nx * 1.8, sb * 1.8 + time * 0.03, nz * 1.8, seed);
                double r = radius * (1.0 + 0.03 * swell);
                double px = x + nx * r;
                double py = y + sb * r;
                double pz = z + nz * r;
                double pl = Math.max(1.0E-6, Math.sqrt(px * px + py * py + pz * pz));
                double facing = Math.abs(nx * px + sb * py + nz * pz) / pl;
                double edge = 1.0 - Math.min(1.0, facing);
                double band = 0.5 + 0.5 * Math.sin(sb * 13.0 - time * 0.16 + 1.6 * swell);
                double shine = band * band * band;
                double open = smooth((1.35 - 2.4 * torn - 0.5 * sb + 0.5 * swell) / 0.4);
                double solid = clear + (rim - clear) * edge * edge + rim * 0.34 * shine * (0.35 + edge);
                rowB[i * 3] = px;
                rowB[i * 3 + 1] = py;
                rowB[i * 3 + 2] = pz;
                litB[i] = light(2.6 + 3.4 * edge + 2.2 * shine, solid * open);
            }
            if (j > 0) {
                for (int i = 0; i < across; i++) {
                    if ((litA[i] | litA[i + 1] | litB[i] | litB[i + 1]) >>> 24 < 3) {
                        continue;
                    }
                    int p = i * 3;
                    FireMesh.quad(sink, rowA[p], rowA[p + 1], rowA[p + 2], litA[i], rowA[p + 3], rowA[p + 4], rowA[p + 5], litA[i + 1], rowB[p + 3], rowB[p + 4], rowB[p + 5], litB[i + 1],
                        rowB[p], rowB[p + 1], rowB[p + 2], litB[i]);
                }
            }
            double[] swap = rowA;
            rowA = rowB;
            rowB = swap;
            int[] lit = litA;
            litA = litB;
            litB = lit;
        }
    }

    /**
     * Rolling light {@code radius} across at (x, y, z), the cloud of a burst: {@code heat} from white (1) through pink to the tone it
     * dies down to (0: {@code deep}), clearer as it cools, its folds darker, its edge lit, torn open by {@code torn} (0 to 1).
     */
    public void billow(FireMesh.Sink sink, double x, double y, double z, double radius, double deep, double heat, double alpha, double torn, double time, int seed) {
        double el = Math.sqrt(x * x + y * y + z * z);
        if (radius < 0.02 || alpha < 0.03 || torn >= 1.0 || radius < el * 0.004) {
            return;
        }
        double seen = radius / Math.max(0.6, el) * FireMesh.quality;
        int across = seen > 0.3 ? 28 : seen > 0.12 ? 22 : seen > 0.05 ? 16 : 10;
        int rows = across / 2;
        double solid = alpha * (0.62 + 0.38 * heat);
        for (int j = 0; j <= rows; j++) {
            double b = Math.PI * (j / (double) rows - 0.5);
            double cb = Math.cos(b);
            double sb = Math.sin(b);
            for (int i = 0; i <= across; i++) {
                double a = TURN * (i % across) / across;
                double nx = Math.cos(a) * cb;
                double nz = Math.sin(a) * cb;
                double lobe = Math.min(1.0, 1.7 * Math.abs(FireMesh.noise(nx * 1.5 + seed, sb * 1.5 - time * 0.05, nz * 1.5, seed)));
                double fine = FireMesh.noise(nx * 3.4, sb * 3.4 - time * 0.09, nz * 3.4 + seed, seed + 5);
                double r = radius * (0.78 + 0.34 * lobe + 0.08 * fine);
                double px = x + nx * r;
                double py = y + sb * r;
                double pz = z + nz * r;
                double pl = Math.max(1.0E-6, Math.sqrt(px * px + py * py + pz * pz));
                double facing = -(nx * px + sb * py + nz * pz) / pl;
                double edge = 1.0 - clamp(facing);
                double tone = deep + (7.4 - deep) * heat + 1.7 * (lobe - 0.4) + 0.7 * fine + 2.6 * edge * edge * (1.0 - 0.6 * heat);
                double hole = smooth((1.3 - 1.9 * torn + 0.75 * fine - 0.4 * lobe) / 0.5);
                rowB[i * 3] = px;
                rowB[i * 3 + 1] = py;
                rowB[i * 3 + 2] = pz;
                litB[i] = light(tone, solid * hole * smooth((facing + 0.12) / 0.62));
            }
            if (j > 0) {
                for (int i = 0; i < across; i++) {
                    if ((litA[i] | litA[i + 1] | litB[i] | litB[i + 1]) >>> 24 < 3) {
                        continue;
                    }
                    int p = i * 3;
                    FireMesh.quad(sink, rowA[p], rowA[p + 1], rowA[p + 2], litA[i], rowA[p + 3], rowA[p + 4], rowA[p + 5], litA[i + 1], rowB[p + 3], rowB[p + 4], rowB[p + 5], litB[i + 1],
                        rowB[p], rowB[p + 1], rowB[p + 2], litB[i]);
                }
            }
            double[] swap = rowA;
            rowA = rowB;
            rowB = swap;
            int[] lit = litA;
            litA = litB;
            litB = lit;
        }
    }

    // ------------------------------------------------------------------------------------------------------ small lights

    /** A streak of light from (ax, ay, az) to its bright head (bx, by, bz), {@code width} across near the head, facing the eye. */
    public void streak(FireMesh.Sink sink, double ax, double ay, double az, double bx, double by, double bz, double width, double tone, double alpha) {
        double dx = bx - ax;
        double dy = by - ay;
        double dz = bz - az;
        double el = Math.sqrt(bx * bx + by * by + bz * bz);
        double sx = dy * bz - dz * by;
        double sy = dz * bx - dx * bz;
        double sz = dx * by - dy * bx;
        double sl = Math.sqrt(sx * sx + sy * sy + sz * sz);
        if (alpha < 0.03 || sl < 1.0E-7 || width < el * 0.0006) {
            return;
        }
        double w = width * 0.5 / sl;
        double mx = ax + dx * 0.8;
        double my = ay + dy * 0.8;
        double mz = az + dz * 0.8;
        int tail = light(tone - 3.0, 0.0);
        int mid = light(tone - 1.2, alpha * 0.85);
        int head = light(tone + 1.4, alpha);
        FireMesh.quad(sink, ax, ay, az, tail, mx - sx * w, my - sy * w, mz - sz * w, mid, mx, my, mz, head, mx + sx * w, my + sy * w, mz + sz * w, mid);
        FireMesh.quad(sink, mx - sx * w, my - sy * w, mz - sz * w, mid, bx, by, bz, head, bx, by, bz, head, mx, my, mz, head);
        FireMesh.quad(sink, mx, my, mz, head, bx, by, bz, head, bx, by, bz, head, mx + sx * w, my + sy * w, mz + sz * w, mid);
    }

    /** A photon hanging in the air at (x, y, z), {@code size} across: a glint of four points, turned to the eye. */
    public void mote(FireMesh.Sink sink, double x, double y, double z, double size, double tone, double alpha) {
        double el = Math.sqrt(x * x + y * y + z * z);
        if (alpha < 0.03 || el < 0.2 || size < el * 0.0008) {
            return;
        }
        double rx = -z / el;
        double rz = x / el;
        double rl = Math.max(1.0E-4, Math.sqrt(rx * rx + rz * rz));
        rx /= rl;
        rz /= rl;
        double vx = -rz * y / el;
        double vy = (rz * x - rx * z) / el;
        double vz = rx * y / el;
        double s = size * 0.5;
        double w = size * 0.13;
        int tip = light(tone - 1.5, 0.0);
        int side = light(tone, alpha * 0.8);
        int heart = light(tone + 2.0, alpha);
        FireMesh.quad(sink, x + vx * s, y + vy * s, z + vz * s, tip, x + rx * w, y, z + rz * w, side, x - vx * s, y - vy * s, z - vz * s, tip, x - rx * w, y, z - rz * w, heart);
        FireMesh.quad(sink, x + rx * s, y, z + rz * s, tip, x + vx * w, y + vy * w, z + vz * w, heart, x - rx * s, y, z - rz * s, tip, x - vx * w, y - vy * w, z - vz * w, side);
    }

    /** A flare of light at (x, y, z), {@code size} from its bright heart to its clear edge, turned to the eye. */
    public void flare(FireMesh.Sink sink, double x, double y, double z, double size, double tone, double alpha) {
        double el = Math.sqrt(x * x + y * y + z * z);
        if (alpha < 0.02 || el < 0.15 || size < el * 0.0012) {
            return;
        }
        double rx = -z / el;
        double rz = x / el;
        double rl = Math.max(1.0E-4, Math.sqrt(rx * rx + rz * rz));
        rx /= rl;
        rz /= rl;
        double vx = -rz * y / el;
        double vy = (rz * x - rx * z) / el;
        double vz = rx * y / el;
        int n = size > el * 0.05 ? 18 : 10;
        int heart = light(tone + 1.5, alpha);
        int mid = light(tone, alpha * 0.55);
        int edge = light(tone - 2.0, 0.0);
        for (int i = 0; i < n; i++) {
            double a0 = TURN * i / n;
            double a1 = TURN * (i + 1) / n;
            double c0 = Math.cos(a0) * size;
            double s0 = Math.sin(a0) * size;
            double c1 = Math.cos(a1) * size;
            double s1 = Math.sin(a1) * size;
            double k = 0.34;
            FireMesh.quad(sink, x, y, z, heart, x, y, z, heart, x + (rx * c0 + vx * s0) * k, y + vy * s0 * k, z + (rz * c0 + vz * s0) * k, mid, x + (rx * c1 + vx * s1) * k, y + vy * s1 * k,
                z + (rz * c1 + vz * s1) * k, mid);
            FireMesh.quad(sink, x + (rx * c0 + vx * s0) * k, y + vy * s0 * k, z + (rz * c0 + vz * s0) * k, mid, x + rx * c0 + vx * s0, y + vy * s0, z + rz * c0 + vz * s0, edge, x + rx * c1 + vx * s1,
                y + vy * s1, z + rz * c1 + vz * s1, edge, x + (rx * c1 + vx * s1) * k, y + vy * s1 * k, z + (rz * c1 + vz * s1) * k, mid);
        }
    }

    /** Something thrown out from (x, y, z) every way ({@code flat} squeezes it toward the ground's plane), hanging where it stops. */
    public void sparks(FireMesh.Sink sink, double x, double y, double z, int most, double reach, double flat, double age, double life, double size, int seed) {
        double u = age / life;
        if (u >= 1.0) {
            return;
        }
        int n = count(most, most / 3);
        double fade = 1.0 - smooth((u - 0.62) / 0.38);
        for (int i = 0; i < n; i++) {
            double b = Math.asin(2.0 * (i + 0.5) / n - 1.0);
            double a = i * GOLDEN + seed;
            double cb = Math.cos(b);
            double dx = Math.cos(a) * cb;
            double dy = Math.sin(b) * flat;
            double dz = Math.sin(a) * cb;
            double far = reach * (0.35 + 0.65 * rnd(seed, i));
            double now = far * hang(u);
            double was = far * hang(Math.max(0.0, u - 1.6 / life));
            double hx = x + dx * now;
            double hy = y + dy * now;
            double hz = z + dz * now;
            if (now - was > size * 0.8) {
                streak(sink, x + dx * was, y + dy * was, z + dz * was, hx, hy, hz, size * 0.55, 6.0, fade);
            }
            double twinkle = 0.75 + 0.25 * Math.sin(age * 0.5 + i * 2.1);
            mote(sink, hx, hy, hz, size * (0.8 + 0.9 * rnd(seed, 200 + i)), i % 3 == 0 ? 7.0 : 5.0, fade * twinkle);
        }
    }
}
