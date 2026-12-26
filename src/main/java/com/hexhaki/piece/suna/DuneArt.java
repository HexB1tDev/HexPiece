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

import static com.hexhaki.piece.suna.SandMatter.GOLDEN;
import static com.hexhaki.piece.suna.SandMatter.TURN;
import static com.hexhaki.piece.suna.SandMatter.clamp;
import static com.hexhaki.piece.suna.SandMatter.count;
import static com.hexhaki.piece.suna.SandMatter.ease;
import static com.hexhaki.piece.suna.SandMatter.facet;
import static com.hexhaki.piece.suna.SandMatter.rnd;
import static com.hexhaki.piece.suna.SandMatter.sand;
import static com.hexhaki.piece.suna.SandMatter.smooth;

import com.hexhaki.piece.dragon.FireMesh;

/**
 * The Suna Suna no Mi's moves in sand (suna/SandMatter is what it is made of). Every place is relative to the eye; ages and times are in
 * ticks, sizes in blocks. A move that lies on the ground asks {@link Ground} for the height of each of its places, so it follows steps,
 * slopes and water, and has nothing where there is no ground. No move leaves a line on the floor behind it.
 */
public final class DuneArt {
    private DuneArt() {
    }

    /** The height of the ground at ({@code x}, {@code z}), all relative to the eye; no number where there is none. */
    @FunctionalInterface
    public interface Ground {
        double at(double x, double z);
    }

    private static final double[] P = new double[16 * 3];
    private static final double[] Q = new double[3];

    private static void set(int i, double x, double y, double z) {
        P[i * 3] = x;
        P[i * 3 + 1] = y;
        P[i * 3 + 2] = z;
    }

    // ------------------------------------------------------------------------------------------------------ a blade of sand

    private static final double[] F = new double[3];
    private static final double[] S = new double[3];
    private static final double[] N = new double[3];

    /** The frame of a blade: the way its edge cuts ({@link #F}), along its edge ({@link #S}), out of its flat ({@link #N}). */
    private static void frame(double fx, double fy, double fz, double sx, double sy, double sz) {
        F[0] = fx;
        F[1] = fy;
        F[2] = fz;
        S[0] = sx;
        S[1] = sy;
        S[2] = sz;
        N[0] = fy * sz - fz * sy;
        N[1] = fz * sx - fx * sz;
        N[2] = fx * sy - fy * sx;
    }

    private static final double[] ACROSS = {0.0, 0.1, 0.3, 0.6, 1.0};
    private static final double[] THICK = {0.0, 0.6, 1.0, 0.75, 0.1};
    private static final double[] LIGHT = {7.8, 6.2, 4.9, 3.9, 2.4};

    /**
     * A crescent of sand in the frame about (x, y, z): its edge an arc {@code r} out from {@code a0} to {@code a1} (radians from the way it
     * cuts), {@code wide} deep at its middle and {@code thick} through, honed bright along the edge, streaming back from it in long grooves,
     * its back ragged and blowing away.
     */
    private static void crescent(FireMesh.Sink sink, double x, double y, double z, double r, double a0, double a1, double wide, double thick, double torn, double alpha, double time,
        int seed) {
        double el = Math.sqrt(x * x + y * y + z * z);
        int n = r / Math.max(0.3, el) > 0.12 ? count(38, 18) : 16;
        double[] last = new double[15];
        double[] here = new double[15];
        int[] lit = new int[5];
        int[] now = new int[5];
        for (int side = -1; side <= 1; side += 2) {
            double nx = N[0] * side;
            double ny = N[1] * side;
            double nz = N[2] * side;
            if (nx * x + ny * y + nz * z > 0.35 * r) {
                continue; // (this face looks away from the eye)
            }
            for (int i = 0; i <= n; i++) {
                double u = (double) i / n;
                double a = a0 + (a1 - a0) * u;
                double c = Math.cos(a);
                double s = Math.sin(a);
                double ox = F[0] * c + S[0] * s;
                double oy = F[1] * c + S[1] * s;
                double oz = F[2] * c + S[2] * s;
                double full = Math.pow(Math.sin(Math.PI * (0.02 + 0.96 * u)), 0.72);
                double fray = FireMesh.noise(u * 9.0, time * 0.16, seed * 0.7, seed);
                for (int k = 0; k < 5; k++) {
                    double q = ACROSS[k];
                    double in = r - wide * full * q * (k == 4 ? 1.0 + 0.32 * fray : 1.0);
                    double up = thick * full * THICK[k];
                    here[k * 3] = x + ox * in + nx * up;
                    here[k * 3 + 1] = y + oy * in + ny * up;
                    here[k * 3 + 2] = z + oz * in + nz * up;
                    double groove = FireMesh.noise(q * 7.0 + seed, u * 3.2 - time * 0.13, side * 2.0, seed + 3);
                    double grit = FireMesh.noise(q * 20.0, u * 40.0 - time * 0.3, side, seed + 4);
                    double tone = LIGHT[k] + 1.7 * groove + 0.9 * grit + 0.9 * ny;
                    double whole = clamp(1.3 + 0.7 * fray + 0.5 * groove - 2.3 * torn - (k == 4 ? 0.55 : 0.0));
                    now[k] = sand(tone, alpha * whole);
                }
                if (i > 0) {
                    for (int k = 0; k < 4; k++) {
                        int b = k * 3;
                        facet(sink, last[b], last[b + 1], last[b + 2], lit[k], here[b], here[b + 1], here[b + 2], now[k], here[b + 3], here[b + 4], here[b + 5], now[k + 1], last[b + 3],
                            last[b + 4], last[b + 5], lit[k + 1], 0.4 * facet(seed, i * 8 + k + side));
                    }
                }
                System.arraycopy(here, 0, last, 0, 15);
                System.arraycopy(now, 0, lit, 0, 5);
            }
        }
    }

    /** How far ahead of where it cuts Desert Spada's blade is drawn at {@code age}: it forms before whoever throws it, never round them. */
    public static double lead(double age) {
        return 2.0 * clamp(1.0 - age / 5.0) - 0.6;
    }

    /** How high Desert Spada's blade stands (blocks), {@code size} 1. */
    public static final double BLADE_HIGH = 6.4;

    /**
     * Desert Spada: a blade of sand taller than three people standing on (x, y, z) and cutting along the unit way (fx, fy, fz), sand torn off
     * its back and thrown up on both sides of its foot. {@code flying}: cast in the air, (x, y, z) its middle, nothing under it.
     */
    public static void blade(FireMesh.Sink sink, double x, double y, double z, double fx, double fy, double fz, double size, boolean flying, double age, double life, double time, int seed) {
        double grown = ease((age + 0.8) / 3.2);
        double torn = smooth((age - (life - 6.0)) / 6.0);
        if (age < 0.0 || torn >= 1.0) {
            return;
        }
        double flat = Math.sqrt(fx * fx + fz * fz);
        double ux = flat < 1.0E-4 ? 1.0 : -fx * fy / flat;
        double uy = flat < 1.0E-4 ? 0.0 : flat;
        double uz = flat < 1.0E-4 ? 0.0 : -fz * fy / flat;
        frame(fx, fy, fz, ux, uy, uz);
        double r = 4.5 * size * grown;
        double high = flying ? 0.0 : 2.15 * size * grown;
        double lean = 0.55 * r;
        double cx = x + ux * high - fx * lean;
        double cy = y + uy * high - fy * lean;
        double cz = z + uz * high - fz * lean;
        double a0 = flying ? -1.1 : -0.52;
        double a1 = flying ? 1.1 : 1.24;
        crescent(sink, cx, cy, cz, r, a0, a1, 2.9 * size * grown, 0.46 * size * grown, torn, 1.0, time, seed);
        // a second, shorter one that breaks away behind the first once there is room between it and whoever threw it
        double apart = smooth((age - 1.4) / 2.6);
        if (apart > 0.0) {
            double back = 1.7 * size * apart;
            crescent(sink, cx - fx * back, cy - fy * back - uy * 0.9 * size, cz - fz * back, r * (0.5 + 0.26 * apart), a0 * 0.9, a1 * 0.86, 2.0 * size * apart, 0.4 * size * apart,
                Math.max(torn, 0.12), 1.0, time * 1.1 + 9.0, seed + 60);
        }
        // sand torn off its back
        int sheets = count(14, 6);
        for (int j = 0; j < sheets; j++) {
            double u = (j + rnd(seed, j)) / sheets;
            double a = a0 + (a1 - a0) * (0.06 + 0.88 * u);
            double back = r - 1.7 * size * Math.sin(Math.PI * u);
            double sx = cx + (fx * Math.cos(a) + ux * Math.sin(a)) * back;
            double sy = cy + (fy * Math.cos(a) + uy * Math.sin(a)) * back;
            double sz = cz + (fz * Math.cos(a) + uz * Math.sin(a)) * back;
            double far = size * grown * (2.0 + 2.2 * rnd(seed, 20 + j)) * Math.min(1.0, 0.1 + age * 0.22);
            double lift = size * (0.9 * u + 0.5 * rnd(seed, 30 + j) - 0.3);
            double aside = size * (rnd(seed, 40 + j) - 0.5) * 1.3;
            for (int i = 0; i < 8; i++) {
                double v = i / 7.0;
                double wave = 0.22 * size * Math.sin(v * 5.0 - time * 0.55 + j * 2.0) * v;
                set(i, sx - fx * far * v + ux * (lift * v * v + wave) + N[0] * aside * v, sy - fy * far * v + uy * (lift * v * v + wave) + N[1] * aside * v,
                    sz - fz * far * v + uz * (lift * v * v + wave) + N[2] * aside * v);
            }
            SandMatter.spray(sink, P, 8, (0.34 + 0.24 * rnd(seed, 50 + j)) * size, 3.8 + 2.0 * u, 1.0, Math.max(torn, 0.12), time, seed + 70 + j);
        }
        if (!flying) {
            foot(sink, x, y, z, size * grown, torn, time, seed);
        }
        int grains = count(90, 24);
        for (int e = 0; e < grains; e++) {
            double shed = (time * (0.05 + 0.04 * rnd(seed, 200 + e)) + rnd(seed, 300 + e)) % 1.0;
            double h = rnd(seed, 400 + e) * (flying ? 1.0 : BLADE_HIGH * 0.8 * size * grown) - (flying ? 0.5 : 0.0);
            double b = size * (0.6 + 5.0 * shed) * Math.min(1.0, 0.1 + age * 0.22);
            double w = size * (rnd(seed, 500 + e) - 0.5) * (0.5 + 2.4 * shed);
            double up = h * (flying ? 5.0 : 1.0) + size * (1.1 * shed - 1.8 * shed * shed);
            SandMatter.grain(sink, x - fx * b + ux * up + N[0] * w, y - fy * b + uy * up + N[1] * w, z - fz * b + uz * up + N[2] * w, -fx, -fy + 0.3, -fz, 0.05 + 0.09 * rnd(seed, 600 + e) * size,
                3.0 + 5.0 * rnd(seed, 700 + e), (1.0 - shed * shed) * (1.0 - torn));
        }
    }

    /** The sand a blade throws up on both sides of where it cuts the ground: sheets of it on their way up, out and back, and what rolls after. */
    private static void foot(FireMesh.Sink sink, double x, double y, double z, double size, double torn, double time, int seed) {
        for (int j = 0; j < 6; j++) {
            double side = j % 2 == 0 ? 1.0 : -1.0;
            double back = 0.5 * (j / 2) * size;
            double out = size * (1.3 + 0.8 * rnd(seed, 90 + j));
            double up = size * (1.5 + 0.9 * rnd(seed, 96 + j));
            for (int i = 0; i < 7; i++) {
                double v = i / 6.0;
                double o = side * out * v;
                double b = back + 1.5 * size * v * v;
                set(i, x - F[0] * b + N[0] * o, y - F[1] * b + 0.02 + up * (1.9 * v - 1.3 * v * v), z - F[2] * b + N[2] * o);
            }
            SandMatter.spray(sink, P, 7, 0.5 * size, 5.2, 1.0, Math.max(torn, 0.1), time * 1.4, seed + 110 + j);
        }
        for (int j = 0; j < 4; j++) {
            double side = j % 2 == 0 ? 1.0 : -1.0;
            double b = (0.8 + 0.9 * (j / 2)) * size;
            double w = side * size * (0.45 + 0.35 * (j / 2));
            double big = size * (0.55 + 0.25 * rnd(seed, 120 + j));
            SandMatter.billow(sink, x - F[0] * b + N[0] * w, y + big * 0.55, z - F[2] * b + N[2] * w, big, 0.85, 4.4, Math.max(torn, 0.18 + 0.2 * (j / 2)), 1.0, time * 2.4, seed + 130 + j);
        }
    }

    /**
     * Barjan: a crescent of sand swept round (x, y, z) from the right to the left of the unit way (fx, 0, fz), {@code reach} out, its edge
     * outward, long streamers of sand dragged round behind it; once round, it flies on a little and blows apart.
     */
    public static void sweep(FireMesh.Sink sink, double x, double y, double z, double fx, double fz, double reach, double age, double life, double time, int seed) {
        double torn = smooth((age - 5.0) / Math.max(1.0, life - 5.0));
        if (age < 0.0 || age >= life) {
            return;
        }
        // the way ahead, and to the right of it: the crescent goes from the right (0) round to the left (half a turn)
        frame(-fz, 0.0, fx, fx, 0.0, fz);
        double head = -0.2 + 3.45 * ease((age + 0.4) / 6.0);
        double tail = head - 2.75 * ease((age + 1.4) / 5.0);
        double r = reach * (0.8 + 0.2 * ease(age / 5.0)) + 0.9 * torn;
        crescent(sink, x, y, z, r, tail, head, reach * 0.34, 0.3, torn, 1.0, time, seed);
        crescent(sink, x, y - 0.42, z, r * 0.88, tail - 0.25, head - 0.3, reach * 0.24, 0.2, Math.max(torn, 0.22), 1.0, time * 1.2, seed + 9);
        int streams = count(10, 5);
        for (int j = 0; j < streams; j++) {
            double at = tail + (head - tail) * (0.15 + 0.7 * (j + 0.5) / streams);
            double out = r * (0.7 + 0.32 * rnd(seed, j));
            double h = 0.9 * (rnd(seed, 20 + j) - 0.4);
            double back = 0.7 + 0.5 * rnd(seed, 30 + j);
            for (int i = 0; i < 9; i++) {
                double v = i / 8.0;
                double a = at - back * v;
                double o = out * (1.0 - 0.1 * v) + 0.12 * Math.sin(v * 7.0 - time * 0.6 + j);
                set(i, x + (F[0] * Math.cos(a) + S[0] * Math.sin(a)) * o, y + h + 0.35 * v * Math.sin(j * 1.7), z + (F[2] * Math.cos(a) + S[2] * Math.sin(a)) * o);
            }
            SandMatter.spray(sink, P, 9, 0.3, 4.6 + 1.6 * rnd(seed, 40 + j), 1.0, Math.max(torn, 0.08), time, seed + 50 + j);
        }
        int grains = count(70, 20);
        for (int e = 0; e < grains; e++) {
            double a = tail + (head - tail) * rnd(seed, 100 + e) - 0.1;
            double out = r * (0.75 + 0.3 * rnd(seed, 200 + e)) + 0.06 * age * rnd(seed, 300 + e);
            double c = Math.cos(a);
            double s = Math.sin(a);
            double drop = 0.012 * age * age * rnd(seed, 400 + e);
            SandMatter.grain(sink, x + (F[0] * c + S[0] * s) * out, y + 1.3 * (rnd(seed, 500 + e) - 0.35) - drop, z + (F[2] * c + S[2] * s) * out, -(S[0] * c - F[0] * s), 0.1, -(S[2] * c - F[2] * s),
                0.05 + 0.09 * rnd(seed, 600 + e), 3.0 + 5.0 * rnd(seed, 700 + e), 1.0 - torn);
        }
    }

    // ------------------------------------------------------------------------------------------------------ the vortex

    private static double funnel(double u, double a, double phase) {
        return (0.1 + 0.2 * u + 0.7 * u * u) * (1.0 + 0.06 * Math.sin(a * 3.0 + u * 6.0 - phase) + 0.035 * Math.sin(7.0 * a - 11.0 * u + phase * 0.6));
    }

    /**
     * Sables: a vortex of sand standing on (x, y, z), {@code r} across at its top and {@code high}; its sides stream upward in bands,
     * ribbons of sand wound loosely round it, its foot in a skirt of rolling sand and its crown torn. {@code torn} 1: blown apart.
     */
    public static void vortex(FireMesh.Sink sink, double x, double y, double z, double r, double high, double torn, double time, int seed) {
        if (r < 0.01 || torn >= 1.0) {
            return;
        }
        boolean small = r < 0.6;
        double far = Math.sqrt(x * x + y * y + z * z);
        double seen = high / Math.max(0.2, far) * FireMesh.quality;
        int around = seen > 0.35 ? 38 : seen > 0.12 ? 28 : 14;
        int rows = seen > 0.35 ? 26 : seen > 0.12 ? 18 : 9;
        double phase = time * (small ? 0.62 : 0.3);
        double open = 1.0 + 0.7 * torn;
        double[] v = new double[(around + 1) * 3 * 2];
        int[] c = new int[(around + 1) * 2];
        double[] f = new double[(around + 1) * 2];
        for (int j = 0; j <= rows; j++) {
            double u = (double) j / rows;
            int row = (j & 1) * (around + 1);
            double bx = 0.1 * u * Math.cos(u * 5.0 - phase) * r;
            double bz = 0.12 * u * Math.sin(u * 5.0 - phase) * r;
            for (int i = 0; i <= around; i++) {
                double a = phase * 1.3 + TURN * (i == around ? 0 : i) / around;
                double out = funnel(u, a - phase, phase) * r * open;
                double ca = Math.cos(a);
                double sa = Math.sin(a);
                double h = high * (u + 0.05 * u * u * u * FireMesh.noise(Math.cos(a - phase) * 3.0, Math.sin(a - phase) * 3.0, time * 0.05, seed + 6));
                int k = row + i;
                v[k * 3] = x + bx + ca * out;
                v[k * 3 + 1] = y + h;
                v[k * 3 + 2] = z + bz + sa * out;
                f[k] = -(ca * v[k * 3] + sa * v[k * 3 + 2] - 0.35 * v[k * 3 + 1]);
                // sand going round and up: the pattern turns with the wind, faster lower down, and is drawn out along it
                double w = a - phase * (1.5 - 0.6 * u) - u * 4.2;
                double qx = Math.cos(w) * 1.5;
                double qz = Math.sin(w) * 1.5;
                double band = FireMesh.noise(qx, u * 11.0 - time * 0.12, qz, seed);
                double grit = FireMesh.noise(qx * 4.0, u * 24.0 - time * 0.3, qz * 4.0, seed + 2);
                double edge = clamp((1.0 - u) * 5.0 + 0.1 + 1.3 * band + 0.6 * grit);
                c[k] = sand(3.5 + 1.1 * Math.cos(a - 2.2) + 2.3 * band + 1.2 * grit + 0.8 * u, edge * clamp(1.25 + 0.8 * band - 2.2 * torn));
            }
            if (j == 0) {
                continue;
            }
            int below = ((j - 1) & 1) * (around + 1);
            for (int i = 0; i < around; i++) {
                int a = below + i;
                int b = row + i;
                if (f[a] < 0.0 && f[a + 1] < 0.0 && f[b] < 0.0 && f[b + 1] < 0.0) {
                    continue;
                }
                facet(sink, v[a * 3], v[a * 3 + 1], v[a * 3 + 2], c[a], v[b * 3], v[b * 3 + 1], v[b * 3 + 2], c[b], v[b * 3 + 3], v[b * 3 + 4], v[b * 3 + 5], c[b + 1], v[a * 3 + 3],
                    v[a * 3 + 4], v[a * 3 + 5], c[a + 1], 0.35 * facet(seed, j * 40 + i));
            }
        }
        int ribbons = small ? 5 : count(20, 8);
        for (int j = 0; j < ribbons; j++) {
            double rise = (time * 0.006 * (1.0 + rnd(seed, j)) + rnd(seed, 20 + j)) % 1.0;
            double low = -0.05 + 0.9 * rise;
            double tall = 0.1 + 0.14 * rnd(seed, 40 + j);
            double wound = 1.5 + 1.6 * rnd(seed, 60 + j);
            double a0 = TURN * rnd(seed, 80 + j) + phase * (1.7 - 0.5 * rise);
            double loose = 1.06 + 0.24 * rnd(seed, 100 + j) + 0.5 * torn;
            for (int i = 0; i < 12; i++) {
                double w = i / 11.0;
                double u = clamp(low + tall * w);
                double a = a0 + wound * w;
                double out = funnel(u, a - phase, phase) * r * open * loose + 0.02;
                set(i, x + 0.1 * u * Math.cos(u * 5.0 - phase) * r + Math.cos(a) * out, y + high * (low + tall * w) + 0.03, z + 0.12 * u * Math.sin(u * 5.0 - phase) * r + Math.sin(a) * out);
            }
            double seenly = clamp(rise * 6.0) * clamp((1.0 - rise) * 5.0);
            SandMatter.spray(sink, P, 12, r * (small ? 0.16 : 0.05 + 0.1 * rnd(seed, 120 + j)), 4.6 + 2.4 * rnd(seed, 140 + j), seenly, Math.max(0.05, torn), time, seed + 160 + j);
        }
        if (!small) {
            for (int j = 0; j < 6; j++) {
                double a = GOLDEN * j + phase * 0.8;
                double out = r * (0.34 + 0.16 * rnd(seed, 180 + j)) * open;
                double big = r * (0.2 + 0.08 * rnd(seed, 190 + j));
                SandMatter.billow(sink, x + Math.cos(a) * out, y + big * 0.5, z + Math.sin(a) * out, big, 0.8, 4.2, Math.max(0.24, torn), 1.0, time * 2.0, seed + 200 + j);
            }
            for (int j = 0; j < 7; j++) {
                double a = GOLDEN * j + phase * 1.1;
                double out = r * (0.72 + 0.35 * rnd(seed, 210 + j)) * open;
                double big = r * (0.26 + 0.12 * rnd(seed, 220 + j));
                SandMatter.dust(sink, x + Math.cos(a) * out, y + high * (0.94 + 0.12 * rnd(seed, 230 + j)), z + Math.sin(a) * out, big * (1.0 + torn), 0.42 * (1.0 - torn), time, seed + 240 + j);
                SandMatter.billow(sink, x + Math.cos(a + 0.6) * out * 0.92, y + high * (0.9 + 0.1 * rnd(seed, 250 + j)), z + Math.sin(a + 0.6) * out * 0.92, big * 0.8, 0.6, 4.8, Math.max(0.42, torn), 1.0,
                    time * 2.0, seed + 260 + j);
            }
        }
        int grains = small ? 14 : count(130, 30);
        for (int e = 0; e < grains; e++) {
            double u = (rnd(seed, 300 + e) + time * (0.008 + 0.014 * rnd(seed, 400 + e))) % 1.0;
            double a = TURN * rnd(seed, 500 + e) + phase * (1.2 + 0.5 * rnd(seed, 600 + e)) + u * 5.0;
            double out = r * (0.2 + 0.95 * u * u) * (0.95 + 0.7 * rnd(seed, 700 + e)) * open;
            SandMatter.grain(sink, x + Math.cos(a) * out, y + high * u, z + Math.sin(a) * out, -Math.sin(a), 0.3, Math.cos(a), r * (small ? 0.05 : 0.014 + 0.03 * rnd(seed, 800 + e)), 3.0 + 5.0 * rnd(seed, 900 + e),
                clamp((1.0 - u) * 5.0) * (1.0 - torn));
        }
    }

    // ------------------------------------------------------------------------------------------------------ Sables Pesado

    /**
     * Sables Pesado: a vortex pressed into a ball {@code r} across from its middle, sand still being drawn into it; flying along the unit way
     * (ux, uy, uz) it drags sand behind it, never more than it has flown ({@code gone} blocks).
     */
    public static void orb(FireMesh.Sink sink, double x, double y, double z, double r, double ux, double uy, double uz, double gone, double time, int seed) {
        SandMatter.pressed(sink, x, y, z, r, time, seed);
        for (int j = 0; j < 6; j++) {
            double tilt = Math.PI * (rnd(seed, j) - 0.5);
            double turn = GOLDEN * j;
            double a0 = time * (0.42 + 0.2 * rnd(seed, 10 + j)) + 2.0 * j;
            double out = r * (1.1 + 0.16 * rnd(seed, 20 + j));
            for (int i = 0; i < 10; i++) {
                double a = a0 + 2.0 * i / 9.0;
                double c = Math.cos(a) * out;
                double s = Math.sin(a) * out;
                double h = s * Math.sin(tilt);
                double w = s * Math.cos(tilt);
                set(i, x + c * Math.cos(turn) - w * Math.sin(turn), y + h, z + c * Math.sin(turn) + w * Math.cos(turn));
            }
            SandMatter.spray(sink, P, 10, r * 0.16, 6.0, 1.0, 0.06, time, seed + 30 + j);
        }
        for (int e = 0; e < count(26, 10); e++) {
            double in = 1.0 - (time * 0.05 + rnd(seed, 60 + e)) % 1.0;
            double a = TURN * rnd(seed, 90 + e) + time * 0.2;
            double b = Math.PI * (rnd(seed, 120 + e) - 0.5);
            double out = r * (1.05 + 1.1 * in);
            SandMatter.grain(sink, x + Math.cos(a) * Math.cos(b) * out, y + Math.sin(b) * out, z + Math.sin(a) * Math.cos(b) * out, -Math.sin(a), 0.0, Math.cos(a), r * 0.07, 3.0 + 5.0 * rnd(seed, 150 + e),
                clamp((1.0 - in) * 3.0));
        }
        double tail = Math.min(gone * 0.8 - r, r * 5.0);
        if (tail < 0.2) {
            return;
        }
        frame(ux, uy, uz, Math.abs(uy) > 0.9 ? 1.0 : 0.0, Math.abs(uy) > 0.9 ? 0.0 : 1.0, 0.0);
        for (int j = 0; j < 6; j++) {
            double a = GOLDEN * j + time * 0.3;
            double c = Math.cos(a) * r * 0.75;
            double s = Math.sin(a) * r * 0.75;
            for (int i = 0; i < 8; i++) {
                double v = i / 7.0;
                double slim = 1.0 - 0.55 * v;
                double b = r * 0.35 + tail * v * (0.7 + 0.3 * rnd(seed, 180 + j));
                set(i, x - ux * b + (S[0] * s + N[0] * c) * slim, y - uy * b + (S[1] * s + N[1] * c) * slim, z - uz * b + (S[2] * s + N[2] * c) * slim);
            }
            SandMatter.spray(sink, P, 8, r * 0.36, 4.6, 1.0, 0.1, time * 1.4, seed + 200 + j);
        }
    }

    /** How long sand bursting {@code radius} blocks out takes to settle. */
    public static double burstLife(double radius) {
        return 26.0 + radius * 1.6;
    }

    /**
     * Sand bursting at (x, y, z), {@code radius} blocks: a pale flash of dust, billows driven out of its middle, sheets of sand thrown to
     * every side that arc over and rain down, one ring of shock through the air, dust left hanging. {@code up} from 0 (to every side) to 1
     * (a column of it straight up); {@code full} from 0 to 1 how much of it there is; {@code haki} 1 a column out of its middle, 2 a second
     * shock behind the first.
     */
    public static void burst(FireMesh.Sink sink, double x, double y, double z, double radius, double up, double full, int haki, double age, int seed) {
        double life = burstLife(radius);
        if (age < 0.0 || age >= life) {
            return;
        }
        double open = ease((age + 0.8) / 7.0);
        if (age < 5.0) {
            FireMesh.shell(sink, x, y, z, radius * (0.3 + 0.5 * open), 0xFFE9BE, 0.55 * (1.0 - age / 5.0), 0.1 * (1.0 - age / 5.0));
        }
        if (age < 10.0 && up < 0.7) {
            double f = age / 10.0;
            FireMesh.ring(sink, x, y, z, 0, 1, 0, radius * 1.25 * ease(f), 0.25 + radius * 0.05, radius * 0.05, 0xF6DEAA, 0.65 * (1.0 - f) * (1.0 - f));
        }
        if (haki >= 2 && age > 3.0 && age < 15.0) {
            double f = (age - 3.0) / 12.0;
            FireMesh.ring(sink, x, y + 0.2, z, 0, 1, 0, radius * 1.45 * ease(f), 0.3 + radius * 0.06, radius * 0.07, 0xFFF1CC, 0.75 * (1.0 - f) * (1.0 - f));
        }
        int masses = Math.max(4, count((int) Math.round(17 * full), 4));
        for (int j = 0; j < masses; j++) {
            double a = GOLDEN * j + rnd(seed, j);
            double b = Math.asin(clamp((j + 0.5) / masses * (1.25 - up) + up * 0.6 - 0.12));
            double go = radius * (0.22 + 0.44 * rnd(seed, 20 + j)) * open * (1.0 - 0.5 * up);
            double hang = 0.03 * age - 0.0011 * age * age;
            double big = radius * (0.2 + 0.16 * rnd(seed, 40 + j)) * (0.35 + 0.65 * ease((age + 1.0) / 9.0)) * (1.0 - 0.3 * up);
            double torn = clamp((age - 4.0 - 5.0 * rnd(seed, 60 + j)) / (life * 0.42));
            SandMatter.billow(sink, x + Math.cos(a) * Math.cos(b) * go, y + Math.sin(b) * go * (1.0 + 1.6 * up) + hang * radius * 0.25, z + Math.sin(a) * Math.cos(b) * go, big, 0.92, 4.9 - 0.05 * age, torn, 1.0,
                age * 2.2, seed + 80 + j);
        }
        int jets = Math.max(6, count((int) Math.round((haki >= 1 ? 34 : 28) * full), 6));
        for (int j = 0; j < jets; j++) {
            boolean column = haki >= 1 && j % 4 == 0;
            double a = GOLDEN * j * 1.7 + 0.5 * rnd(seed, 100 + j);
            double rise = column ? 1.35 + 0.15 * rnd(seed, 120 + j) : Math.asin(clamp(0.06 + (0.75 + 0.2 * up) * (j + 0.5) / jets + 0.42 * up));
            double speed = radius * (column ? 1.35 : 0.65 + 0.65 * rnd(seed, 140 + j)) * (1.0 + 0.25 * up);
            double out = Math.cos(rise) * speed;
            double lift = Math.sin(rise) * speed;
            double front = ease((age + 0.6) / (9.0 + 4.0 * rnd(seed, 160 + j)));
            double back = clamp((age - 3.0) / (life * 0.6));
            double fall = radius * 0.0014 * age * age;
            for (int i = 0; i < 9; i++) {
                double v = back * front + (front - back * front) * i / 8.0;
                double drop = fall * (0.3 + 1.1 * v);
                set(i, x + Math.cos(a) * out * v, y + lift * v * (1.25 - 0.25 * v) - drop, z + Math.sin(a) * out * v);
            }
            double torn = clamp((age - 5.0) / (life * 0.62));
            SandMatter.spray(sink, P, 9, radius * (0.05 + 0.07 * rnd(seed, 180 + j)) * (0.6 + 0.6 * front), 4.2 - 0.04 * age + 2.6 * rnd(seed, 200 + j), 1.0, Math.max(0.1, torn), age * 1.3, seed + 220 + j);
        }
        for (int j = 0; j < Math.max(3, (int) (6 * full)); j++) {
            double a = GOLDEN * j + 1.0;
            double out = radius * (0.35 + 0.4 * rnd(seed, 260 + j)) * ease(age / 14.0);
            double haze = 0.34 * smooth((age - 3.0) / 8.0) * (1.0 - smooth((age - life * 0.55) / (life * 0.45)));
            SandMatter.dust(sink, x + Math.cos(a) * out, y + radius * (0.1 + 0.35 * rnd(seed, 270 + j)) + 0.03 * age, z + Math.sin(a) * out, radius * (0.24 + 0.012 * age), haze, age, seed + 280 + j);
        }
        int grains = Math.max(16, count((int) Math.round(170 * full), 16));
        for (int e = 0; e < grains; e++) {
            double a = TURN * rnd(seed, 400 + e);
            double b = Math.asin(clamp(rnd(seed, 500 + e) * (1.0 - 0.4 * up) + 0.4 * up));
            double v = radius * (0.05 + 0.09 * rnd(seed, 600 + e));
            double slow = (1.0 - Math.pow(0.93, age)) / 0.07;
            double vy = Math.sin(b) * v * (1.1 + 0.6 * up);
            double go = Math.cos(b) * v * slow;
            double h = vy * slow - 0.011 * age * age;
            double gone = age / (life * (0.6 + 0.4 * rnd(seed, 700 + e)));
            SandMatter.grain(sink, x + Math.cos(a) * go, y + h, z + Math.sin(a) * go, Math.cos(a) * Math.cos(b) * v, vy - 0.022 * age, Math.sin(a) * Math.cos(b) * v, 0.04 + 0.016 * radius * rnd(seed, 800 + e),
                3.0 + 5.0 * rnd(seed, 900 + e), 1.0 - clamp(gone) * clamp(gone));
        }
    }

    // ------------------------------------------------------------------------------------------------------ on the ground

    /** A place on the ground ({@code r}, {@code a}) round (x, z), {@code h} over it, into {@link #Q}; whether there is ground. */
    private static boolean lie(Ground ground, double x, double z, double r, double a, double h) {
        Q[0] = x + Math.cos(a) * r;
        Q[2] = z + Math.sin(a) * r;
        double y = ground.at(Q[0], Q[2]);
        Q[1] = y + h;
        return !Double.isNaN(y);
    }

    private static final int ROUND = 72;
    private static final int RINGS = 24;
    private static final double[] GX = new double[(ROUND + 1) * (RINGS + 1) * 3];
    private static final int[] GC = new int[(ROUND + 1) * (RINGS + 1)];
    private static final boolean[] GO = new boolean[(ROUND + 1) * (RINGS + 1)];

    /**
     * Desert Girasole: quicksand round (x, z), {@code radius} across from its middle: a whirl of sand running down into a dark throat, long
     * crests of it carried round and in, its rim heaped up, crumbling and running inward, dust standing over it. It opens over half a
     * second and closes at the end of its {@code life}.
     */
    public static void pit(FireMesh.Sink sink, Ground ground, double x, double z, double radius, double age, double life, double time, int seed) {
        double open = ease((age + 1.0) / 11.0);
        double shut = smooth((age - (life - 8.0)) / 8.0);
        double r = radius * open;
        if (age < 0.0 || shut >= 1.0 || r < 0.1) {
            return;
        }
        int around = Math.max(28, count(ROUND, 28));
        int rings = Math.max(10, count(RINGS, 10));
        double phase = time * 0.07;
        for (int j = 0; j <= rings; j++) {
            double u = (double) j / rings;
            for (int i = 0; i <= around; i++) {
                int k = j * (around + 1) + i;
                double a = phase * 0.8 + TURN * (i == around ? 0 : i) / around;
                double ragged = 1.0 + (u > 0.8 ? (u - 0.8) * 0.45 * FireMesh.noise(Math.cos(a) * 3.0, Math.sin(a) * 3.0, time * 0.02, seed) : 0.0);
                // the arms of the whirl: crests of sand wound inward, tighter and faster toward the throat
                double w = a * 5.0 + 9.5 * Math.log(0.12 + u) + phase * 5.0;
                double crest = Math.sin(w + 0.8 * FireMesh.noise(u * 5.0, Math.cos(a), Math.sin(a), seed + 1));
                double lip = Math.exp(-Math.pow((u - 0.87) / 0.1, 2.0));
                double h = 0.05 + 0.5 * lip * (0.8 + 0.4 * crest) + 0.16 * (0.5 + 0.5 * crest) * smooth(u * 4.0);
                GO[k] = lie(ground, x, z, r * u * ragged, a, h * (1.0 - shut));
                GX[k * 3] = Q[0];
                GX[k * 3 + 1] = Q[1];
                GX[k * 3 + 2] = Q[2];
                double b = a + 1.9 * Math.log(0.12 + u) + phase;
                double grit = FireMesh.noise(Math.cos(b) * 9.0, Math.sin(b) * 9.0, u * 26.0 + time * 0.16, seed + 2);
                double deep = smooth(u / 0.62);
                double tone = 0.4 + 4.3 * deep + (0.5 + 1.0 * deep) * crest + 0.9 * grit + 1.1 * lip;
                double edge = u < 0.86 ? 1.0 : clamp((1.0 - u) * 9.0 + 0.5 * grit + 0.5 * crest);
                int colour = sand(tone, edge * (1.0 - shut));
                GC[k] = u < 0.24 ? (colour & 0xFF000000) | FireMesh.mix(colour & 0xFFFFFF, 0x140A06, 0.95 * (1.0 - smooth(u / 0.24))) & 0xFFFFFF : colour;
            }
        }
        for (int j = 0; j < rings; j++) {
            for (int i = 0; i < around; i++) {
                int a = j * (around + 1) + i;
                int d = a + around + 1;
                if (GO[a] && GO[a + 1] && GO[d] && GO[d + 1] && level(a, d)) {
                    facet(sink, GX[a * 3], GX[a * 3 + 1], GX[a * 3 + 2], GC[a], GX[d * 3], GX[d * 3 + 1], GX[d * 3 + 2], GC[d], GX[d * 3 + 3], GX[d * 3 + 4], GX[d * 3 + 5], GC[d + 1],
                        GX[a * 3 + 3], GX[a * 3 + 4], GX[a * 3 + 5], GC[a + 1], 0.35 * facet(seed, j * 80 + i));
                }
            }
        }
        // sheets of sand riding the whirl down
        int sheets = count(12, 6);
        for (int j = 0; j < sheets; j++) {
            double way = (time * (0.011 + 0.006 * rnd(seed, 20 + j)) + rnd(seed, 30 + j)) % 1.0;
            double u0 = 1.0 - 0.78 * way;
            double a0 = GOLDEN * j + phase * (1.0 + 1.2 * way);
            boolean on = true;
            for (int i = 0; i < 10; i++) {
                double v = i / 9.0;
                double u = Math.max(0.1, u0 - 0.24 * v);
                on &= lie(ground, x, z, r * u, a0 + (1.0 + 0.9 * way) * v, 0.2 + 0.4 * u + 0.12 * Math.sin(v * 6.0 + time * 0.3));
                set(i, Q[0], Q[1], Q[2]);
            }
            if (on) {
                SandMatter.spray(sink, P, 10, radius * 0.05, 5.0 - 2.4 * way, clamp(way * 7.0) * clamp((1.0 - way) * 6.0) * (1.0 - shut), 0.08, time, seed + 40 + j);
            }
        }
        // the rim giving way
        for (int j = 0; j < 9; j++) {
            double turn = 34.0 + 16.0 * rnd(seed, 60 + j);
            double t = time + 50.0 * rnd(seed, 70 + j);
            double v = t % turn / turn;
            int again = seed + 80 + j + 13 * (int) (t / turn);
            double a = TURN * rnd(again, 1);
            double big = radius * (0.05 + 0.035 * rnd(again, 2)) * (0.5 + 0.8 * v);
            if (lie(ground, x, z, r * (0.93 - 0.2 * v), a, big * (0.5 + 0.8 * Math.sin(Math.PI * v)))) {
                SandMatter.billow(sink, Q[0], Q[1], Q[2], big, 0.8, 4.6, 0.12 + 0.88 * v, open * (1.0 - shut), time * 2.0, again);
            }
        }
        for (int j = 0; j < 5; j++) {
            if (lie(ground, x, z, r * (0.25 + 0.5 * rnd(seed, 90 + j)), GOLDEN * j + phase * 1.6, 0.9 + 0.7 * rnd(seed, 95 + j))) {
                SandMatter.dust(sink, Q[0], Q[1], Q[2], radius * (0.14 + 0.06 * rnd(seed, 98 + j)), 0.24 * open * (1.0 - shut), time, seed + 100 + j);
            }
        }
        for (int e = 0; e < count(120, 30); e++) {
            double way = (time * (0.012 + 0.01 * rnd(seed, 200 + e)) + rnd(seed, 300 + e)) % 1.0;
            double u = 1.0 - 0.93 * way;
            double a = TURN * rnd(seed, 400 + e) + phase * 1.3 + 5.0 * way * way;
            if (lie(ground, x, z, r * u, a, 0.3 + 0.35 * u + 0.9 * rnd(seed, 500 + e) * Math.sin(Math.PI * way))) {
                SandMatter.grain(sink, Q[0], Q[1], Q[2], -Math.sin(a), -0.1, Math.cos(a), 0.06 + 0.1 * rnd(seed, 600 + e), 3.0 + 4.5 * rnd(seed, 700 + e), clamp(way * 8.0) * clamp(u * 5.0) * (1.0 - shut));
            }
        }
    }

    /** Whether the piece of ground between the corners {@code a} and {@code d} of the grid (and the next ones round) lies flat enough to be one piece. */
    private static boolean level(int a, int d) {
        double least = Math.min(Math.min(GX[a * 3 + 1], GX[a * 3 + 4]), Math.min(GX[d * 3 + 1], GX[d * 3 + 4]));
        double most = Math.max(Math.max(GX[a * 3 + 1], GX[a * 3 + 4]), Math.max(GX[d * 3 + 1], GX[d * 3 + 4]));
        return most - least < 3.4;
    }

    /**
     * Ground Secco: the ground drying out and splitting open round (x, z), out to {@code reach}: forked cracks, wide at the hand and fine at
     * their ends. Nothing of them inside {@code covered}, where the sand has come over them.
     */
    public static void cracks(FireMesh.Sink sink, Ground ground, double x, double z, double reach, double covered, double alpha, int seed) {
        int arms = count(23, 12);
        for (int j = 0; j < arms; j++) {
            double a = TURN * j / arms + 0.2 * rnd(seed, j);
            double from = 0.35;
            for (int i = 0; from < reach && i < 26; i++) {
                double to = Math.min(reach, from + 1.55);
                double b = TURN * j / arms + 0.2 * rnd(seed, j) + 0.1 * (rnd(seed, 100 + j * 31 + i) - 0.5) + 0.06 * Math.sin(i * 0.88 + j);
                if (to > covered) {
                    double wide = 0.2 * (1.0 - from / 48.0) * clamp((reach - from) / 3.0 + 0.2);
                    split(sink, ground, x, z, from, a, to, b, wide, alpha);
                    if (i % 3 == 1) {
                        split(sink, ground, x, z, to, b, to + 1.7, b + (rnd(seed, 900 + j * 7 + i) < 0.5 ? -1.0 : 1.0) * 2.2 / (to + 2.0), wide * 0.55, alpha);
                    }
                }
                from = to;
                a = b;
            }
        }
    }

    /** One stretch of a crack from ({@code r}, {@code a}) to ({@code q}, {@code b}): dark in its middle, its lips lit. */
    private static void split(FireMesh.Sink sink, Ground ground, double x, double z, double r, double a, double q, double b, double wide, double alpha) {
        if (!lie(ground, x, z, r, a, 0.045)) {
            return;
        }
        double ax = Q[0];
        double ay = Q[1];
        double az = Q[2];
        if (!lie(ground, x, z, q, b, 0.045) || Math.abs(Q[1] - ay) > 1.3) {
            return;
        }
        double dx = Q[0] - ax;
        double dz = Q[2] - az;
        double d = Math.max(1.0E-6, Math.hypot(dx, dz));
        double sx = -dz / d * wide;
        double sz = dx / d * wide;
        int deep = FireMesh.argb(alpha, 0x1E120B);
        int lip = sand(3.6, 0.0);
        FireMesh.quad(sink, ax + sx, ay, az + sz, lip, Q[0] + sx * 0.8, Q[1], Q[2] + sz * 0.8, lip, Q[0], Q[1], Q[2], deep, ax, ay, az, deep);
        FireMesh.quad(sink, ax, ay, az, deep, Q[0], Q[1], Q[2], deep, Q[0] - sx * 0.8, Q[1], Q[2] - sz * 0.8, lip, ax - sx, ay, az - sz, lip);
    }

    /** A breaking wave from its back to under its crest: how far ahead of its middle and how high (of its height), and the light on it. */
    private static final double[][] WAVE = {{-1.9, 0.0, 4.2}, {-1.2, 0.3, 4.9}, {-0.5, 0.72, 5.6}, {0.1, 1.0, 7.4}, {0.55, 1.02, 7.8}, {0.8, 0.8, 5.0}, {0.55, 0.5, 2.6}, {0.5, 0.0, 1.8}};
    private static final int CREST = 144;
    private static final double[] WX = new double[(CREST + 1) * 8 * 3];
    private static final int[] WC = new int[(CREST + 1) * 8];
    private static final boolean[] WO = new boolean[CREST + 1];

    /**
     * A wave of sand {@code high} blocks rolling outward round (x, z), {@code radius} out: its back long, its crest curling over and
     * breaking, spray thrown off it, billows rolling at its foot; {@code torn} 1: broken and gone.
     */
    public static void wave(FireMesh.Sink sink, Ground ground, double x, double z, double radius, double high, double torn, double time, int seed) {
        if (radius < 0.6 || torn >= 1.0 || high < 0.05) {
            return;
        }
        int n = Math.min(CREST, Math.max(26, count((int) Math.round(36 + radius * 3.2), 26)));
        for (int i = 0; i <= n; i++) {
            double a = TURN * (i == n ? 0 : i) / n;
            double c = Math.cos(a);
            double s = Math.sin(a);
            double swell = FireMesh.noise(c * radius * 0.22 + 7.0, s * radius * 0.22, time * 0.05, seed);
            double chop = FireMesh.noise(c * radius * 0.8, s * radius * 0.8 + 3.0, time * 0.09, seed + 1);
            double tall = high * clamp(0.82 + 0.4 * swell + 0.2 * chop) * Math.min(1.0, radius * 0.35);
            double here = radius + 0.5 * swell;
            WO[i] = lie(ground, x, z, here, a, 0.0);
            double floor = Q[1];
            for (int k = 0; k < 8; k++) {
                int at = i * 8 + k;
                double out = Math.max(0.0, here + WAVE[k][0] * tall);
                WX[at * 3] = x + c * out;
                WX[at * 3 + 1] = floor + 0.04 + tall * WAVE[k][1];
                WX[at * 3 + 2] = z + s * out;
                double streak = FireMesh.noise(c * radius * 1.1, s * radius * 1.1, k * 0.9 - time * 0.2, seed + 2);
                double whole = clamp(1.3 + 0.7 * chop + 0.5 * streak - 2.3 * torn) * (k == 0 ? 0.0 : 1.0);
                WC[at] = sand(WAVE[k][2] - 0.7 + 2.2 * streak + 1.0 * chop, whole);
            }
        }
        for (int i = 0; i < n; i++) {
            if (!WO[i] || !WO[i + 1] || Math.abs(WX[i * 24 + 1] - WX[i * 24 + 25]) > 2.6) {
                continue;
            }
            for (int k = 0; k < 7; k++) {
                int a = i * 8 + k;
                int d = a + 8;
                facet(sink, WX[a * 3], WX[a * 3 + 1], WX[a * 3 + 2], WC[a], WX[d * 3], WX[d * 3 + 1], WX[d * 3 + 2], WC[d], WX[d * 3 + 3], WX[d * 3 + 4], WX[d * 3 + 5], WC[d + 1], WX[a * 3 + 3],
                    WX[a * 3 + 4], WX[a * 3 + 5], WC[a + 1], 0.35 * facet(seed, i * 8 + k));
            }
        }
        int sprays = Math.min(26, count((int) Math.round(8 + radius * 0.6), 8));
        for (int j = 0; j < sprays; j++) {
            double a = GOLDEN * j;
            double t = (time * 0.07 + rnd(seed, 20 + j)) % 1.0;
            if (!lie(ground, x, z, radius, a, 0.0)) {
                continue;
            }
            double floor = Q[1];
            double far = high * (0.8 + 0.9 * rnd(seed, 30 + j)) * (0.4 + 0.9 * t);
            for (int i = 0; i < 7; i++) {
                double v = i / 6.0;
                double out = radius + high * 0.3 + far * v;
                set(i, x + Math.cos(a + 0.012 * v) * out, floor + high * (0.92 + 0.75 * v - 1.15 * v * v * (0.6 + t)), z + Math.sin(a + 0.012 * v) * out);
            }
            SandMatter.spray(sink, P, 7, high * 0.3, 6.6, clamp((1.0 - t) * 3.0), Math.max(torn, 0.5 * t), time * 1.5, seed + 40 + j);
        }
        int rolls = Math.min(18, count((int) Math.round(6 + radius * 0.4), 6));
        for (int j = 0; j < rolls; j++) {
            double a = GOLDEN * (j + 0.5);
            double big = high * (0.34 + 0.2 * rnd(seed, 70 + j));
            if (lie(ground, x, z, radius + high * (0.42 + 0.22 * rnd(seed, 80 + j)), a, big * 0.35)) {
                SandMatter.billow(sink, Q[0], Q[1], Q[2], big, 0.8, 4.8, Math.max(torn, 0.3), 1.0, time * 2.2, seed + 90 + j);
            }
        }
        for (int e = 0; e < count(130, 30); e++) {
            double t = (time * 0.06 + rnd(seed, 200 + e)) % 1.0;
            double a = TURN * rnd(seed, 300 + e);
            if (lie(ground, x, z, radius + high * (0.2 + 1.8 * t), a, high * (1.0 + 1.3 * t - 2.1 * t * t))) {
                SandMatter.grain(sink, Q[0], Q[1], Q[2], Math.cos(a), 0.4 - t, Math.sin(a), 0.07 + 0.12 * rnd(seed, 400 + e), 3.5 + 4.5 * rnd(seed, 500 + e), (1.0 - t) * (1.0 - torn));
            }
        }
    }

    /** How many places of a desert burst open at Ground Death's collapse. */
    public static final int VENTS = 12;

    /** Where the {@code k}th of them lies: how far from the middle and at what angle, and how many ticks it waits. */
    public static double[] vent(int seed, int k, double radius) {
        return new double[] {radius * Math.sqrt((k + 0.7) / (VENTS + 0.7)) * 0.9, GOLDEN * k + 0.9 * rnd(seed, 900 + k), 7.0 * (k + 0.7) / VENTS};
    }

    /** Ground Death's collapse at {@code age}: columns of sand bursting out of the desert, from its middle outward. */
    public static void collapse(FireMesh.Sink sink, Ground ground, double x, double z, double radius, double age, int seed) {
        double quality = FireMesh.quality;
        FireMesh.quality = quality * 0.55; // (a dozen at once: each with half the detail of a burst on its own)
        try {
            for (int k = 0; k < VENTS; k++) {
                double[] v = vent(seed, k, radius);
                double t = age - v[2];
                if (t >= 0.0 && lie(ground, x, z, v[0], v[1], 0.0)) {
                    burst(sink, Q[0], Q[1], Q[2], 4.6 + 2.4 * rnd(seed, 920 + k), 0.8, 0.45, 0, t, seed + 40 * k);
                }
            }
        } finally {
            FireMesh.quality = quality;
        }
    }

    // ------------------------------------------------------------------------------------------------------ on the body

    /**
     * Sand gathering along the arm from the shoulder (sx, sy, sz) to the hand (hx, hy, hz): it runs down the arm and off the knuckles;
     * {@code ready} up to 1 it hones itself into a blade along the forearm. {@code slim} smaller, right before one's own eye.
     */
    public static void arm(FireMesh.Sink sink, double sx, double sy, double sz, double hx, double hy, double hz, double power, double ready, double slim, double time, int seed) {
        double dx = hx - sx;
        double dy = hy - sy;
        double dz = hz - sz;
        double l = Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (l < 1.0E-4 || power < 0.02) {
            return;
        }
        double ux = dx / l;
        double uy = dy / l;
        double uz = dz / l;
        // a way out of the arm, the blade's: upward, or ahead of an arm held straight up or down
        double px = -ux * uy;
        double py = 1.0 - uy * uy;
        double pz = -uz * uy;
        double pl = Math.sqrt(px * px + py * py + pz * pz);
        if (pl < 0.05) {
            px = 1.0;
            py = 0.0;
            pz = 0.0;
            pl = 1.0;
        }
        px /= pl;
        py /= pl;
        pz /= pl;
        double qx = uy * pz - uz * py;
        double qy = uz * px - ux * pz;
        double qz = ux * py - uy * px;
        for (int j = 0; j < 7; j++) {
            double a = GOLDEN * j + time * 0.35;
            double from = 0.25 + 0.3 * rnd(seed, j);
            double past = l + (0.12 + 0.3 * rnd(seed, 10 + j)) * power * slim;
            for (int i = 0; i < 8; i++) {
                double v = i / 7.0;
                double along = from * l + (past - from * l) * v;
                double off = (0.17 - 0.09 * v * v) * slim * (0.6 + 0.4 * power);
                double b = a + 1.1 * v;
                double c = Math.cos(b) * off;
                double s = Math.sin(b) * off;
                set(i, sx + ux * along + px * c + qx * s, sy + uy * along + py * c + qy * s, sz + uz * along + pz * c + qz * s);
            }
            SandMatter.spray(sink, P, 8, 0.075 * slim, 5.0 + 1.4 * rnd(seed, 20 + j), power, 0.06, time * 1.6, seed + 30 + j);
        }
        if (ready > 0.02) {
            frame(px, py, pz, ux, uy, uz);
            double r = 0.86 * slim * (0.55 + 0.45 * ready);
            double mid = l * 0.78;
            crescent(sink, sx + ux * mid - px * r * 0.52, sy + uy * mid - py * r * 0.52, sz + uz * mid - pz * r * 0.52, r, -0.95, 1.05, 0.34 * slim * ready, 0.06 * slim * ready, 0.0, clamp(ready * 1.5), time,
                seed + 50);
        }
        for (int e = 0; e < count(18, 8); e++) {
            double in = 1.0 - (time * 0.07 + rnd(seed, 60 + e)) % 1.0;
            double a = TURN * rnd(seed, 90 + e) + 0.12 * time;
            double off = (0.1 + 0.55 * in) * slim;
            double along = l * (0.4 + 0.75 * rnd(seed, 120 + e));
            double c = Math.cos(a) * off;
            double s = Math.sin(a) * off;
            SandMatter.grain(sink, sx + ux * along + px * c + qx * s, sy + uy * along + py * c + qy * s, sz + uz * along + pz * c + qz * s, -(px * c + qx * s), -(py * c + qy * s), -(pz * c + qz * s), 0.028 * slim,
                4.0 + 4.0 * rnd(seed, 150 + e), power * clamp((1.0 - in) * 3.0));
        }
    }

    /** Ground Secco: sand running out of the palm at (x, y, z) into the ground at {@code floor} and spreading over it. */
    public static void pour(FireMesh.Sink sink, double x, double y, double z, double floor, double power, double time, int seed) {
        double high = y - floor;
        if (power < 0.03 || high < 0.05 || high > 2.5) {
            return;
        }
        for (int j = 0; j < 5; j++) {
            double a = GOLDEN * j + time * 0.12;
            double out = 0.35 + 0.3 * rnd(seed, j);
            for (int i = 0; i < 8; i++) {
                double v = i / 7.0;
                double fall = Math.min(1.0, v * 1.5);
                double run = Math.max(0.0, v - 0.6) * 2.5;
                double off = 0.05 + 0.03 * Math.sin(v * 9.0 - time * 0.9 + j) + out * run * run;
                set(i, x + Math.cos(a) * off, y - high * fall * (0.4 + 0.6 * fall) + 0.03, z + Math.sin(a) * off);
            }
            SandMatter.spray(sink, P, 8, 0.12, 4.6 + 1.6 * rnd(seed, 10 + j), power, 0.08, time * 2.0, seed + 20 + j);
        }
        for (int j = 0; j < 4; j++) {
            double a = GOLDEN * j + time * 0.05;
            double v = (time * 0.04 + 0.25 * j) % 1.0;
            SandMatter.billow(sink, x + Math.cos(a) * (0.2 + 0.7 * v), floor + 0.1, z + Math.sin(a) * (0.2 + 0.7 * v), 0.16 + 0.12 * v, 0.7, 4.6, Math.max(1.0 - power, 0.1 + 0.9 * v), 1.0,
                time * 2.0, seed + 40 + j);
        }
    }

    /**
     * What Sables gathers over the hand at (x, y, z): a little vortex, and held on (from tick 12 to {@link Suna#CHARGE}) the same sand
     * pressed into a ball. {@code slim} smaller, right before one's own eye.
     */
    public static void palm(FireMesh.Sink sink, double x, double y, double z, double held, double slim, double time, int seed) {
        double grown = smooth((held + 1.0) / 6.0);
        double press = smooth((held - 12.0) / (Suna.CHARGE - 12.0));
        if (press < 1.0) {
            vortex(sink, x, y, z, 0.42 * grown * (1.0 - 0.8 * press) * slim, 0.86 * grown * (1.0 - 0.7 * press) * slim, 0.0, time, seed);
        }
        if (press > 0.05) {
            orb(sink, x, y + 0.3 * slim, z, 0.34 * press * slim, 0.0, 1.0, 0.0, 0.0, time, seed + 7);
        }
    }

    /**
     * Sand Flight: the body below the waist (x, y, z) gone to sand that streams away behind it as it flies at (vx, vy, vz) blocks a tick,
     * and hangs under it in a drifting tail when it stands still in the air.
     */
    public static void tail(FireMesh.Sink sink, double x, double y, double z, double vx, double vy, double vz, double time, int seed) {
        double v = Math.sqrt(vx * vx + vy * vy + vz * vz);
        double fast = clamp(v * 2.4);
        double long_ = 1.5 + 2.6 * fast;
        double bx = v < 1.0E-3 ? 0.0 : -vx / v * fast;
        double by = -1.0 + 0.75 * fast + (v < 1.0E-3 ? 0.0 : -vy / v * fast);
        double bz = v < 1.0E-3 ? 0.0 : -vz / v * fast;
        double bl = Math.max(1.0E-4, Math.sqrt(bx * bx + by * by + bz * bz));
        frame(bx / bl, by / bl, bz / bl, Math.abs(by / bl) > 0.9 ? 1.0 : 0.0, Math.abs(by / bl) > 0.9 ? 0.0 : 1.0, 0.0);
        for (int j = 0; j < 8; j++) {
            double a = GOLDEN * j + time * 0.1;
            double wide = j == 0 ? 0.0 : 0.21;
            double reach = long_ * (0.65 + 0.35 * rnd(seed, j));
            for (int i = 0; i < 10; i++) {
                double u = i / 9.0;
                double slim = 1.0 - 0.75 * u;
                double sway = 0.24 * u * Math.sin(u * 5.0 - time * 0.42 + j * 0.8);
                double c = Math.cos(a) * wide * slim + sway;
                double s = Math.sin(a) * wide * slim;
                double along = reach * u;
                double sag = (0.25 * u + 0.7 * u * u) * fast;
                set(i, x + F[0] * along + N[0] * c + S[0] * s, y + F[1] * along + N[1] * c + S[1] * s - sag, z + F[2] * along + N[2] * c + S[2] * s);
            }
            SandMatter.spray(sink, P, 10, 0.26, 4.0 + 2.2 * rnd(seed, 20 + j), 1.0, 0.08, time * 1.5, seed + 30 + j);
        }
        SandMatter.billow(sink, x, y - 0.12, z, 0.3, 0.85, 4.8, 0.05, 1.0, time * 2.0, seed + 49);
        for (int j = 0; j < 4; j++) {
            double u = (time * 0.05 + j * 0.25) % 1.0;
            double along = 0.15 + long_ * 0.8 * u;
            double big = 0.27 * (1.0 - 0.45 * u);
            double sway = 0.2 * u * Math.sin(u * 5.0 - time * 0.42);
            SandMatter.billow(sink, x + F[0] * along + N[0] * sway, y + F[1] * along + N[1] * sway - (0.25 * u + 0.7 * u * u) * fast, z + F[2] * along + N[2] * sway, big, 1.0, 4.8, 0.1 + 0.9 * u, 1.0, time * 2.0, seed + 50 + j);
        }
        for (int e = 0; e < count(34, 12); e++) {
            double u = (time * (0.035 + 0.03 * rnd(seed, 60 + e)) + rnd(seed, 100 + e)) % 1.0;
            double a = TURN * rnd(seed, 140 + e);
            double off = 0.12 + 0.4 * u * rnd(seed, 180 + e);
            double along = long_ * 1.25 * u;
            SandMatter.grain(sink, x + F[0] * along + (N[0] * Math.cos(a) + S[0] * Math.sin(a)) * off, y + F[1] * along + (N[1] * Math.cos(a) + S[1] * Math.sin(a)) * off - 0.5 * u * u, z + F[2] * along
                + (N[2] * Math.cos(a) + S[2] * Math.sin(a)) * off, F[0], F[1], F[2], 0.05, 3.5 + 4.5 * rnd(seed, 220 + e), 1.0 - u);
        }
    }

    /** How long the body takes to blow apart and come back (ticks). */
    public static final double SCATTER_LIFE = 11.0;

    /** A blow passing through the body of sand, its chest at (x, y, z): blown out along the unit way (dx, dz) and drawn back in. */
    public static void scatter(FireMesh.Sink sink, double x, double y, double z, double dx, double dz, double age, double time, int seed) {
        if (age < 0.0 || age >= SCATTER_LIFE) {
            return;
        }
        double out = Math.sin(Math.PI * Math.min(1.0, (age + 1.0) / (SCATTER_LIFE + 1.0)));
        for (int j = 0; j < 5; j++) {
            double a = GOLDEN * j;
            double off = 0.1 + 0.16 * out;
            SandMatter.billow(sink, x + Math.cos(a) * off, y - 0.36 + 0.14 * j, z + Math.sin(a) * off, 0.25 + 0.05 * out, 1.0, 4.9, 0.05 + 0.3 * out, clamp(out * 4.0), time * 3.0, seed + j);
        }
        for (int j = 0; j < 11; j++) {
            double a = GOLDEN * j;
            double wx = Math.cos(a) * 0.55 + dx * 0.9;
            double wz = Math.sin(a) * 0.55 + dz * 0.9;
            double far = (0.7 + 0.8 * rnd(seed, 20 + j)) * out;
            double high = 0.9 * (rnd(seed, 30 + j) - 0.45);
            for (int i = 0; i < 8; i++) {
                double v = i / 7.0;
                set(i, x + wx * far * v + 0.08 * Math.sin(v * 6.0 + time * 0.7 + j) * v, y + 0.55 * (rnd(seed, 40 + j) - 0.5) + high * far * v, z + wz * far * v + 0.08 * Math.cos(v * 6.0 + time * 0.7 + j) * v);
            }
            SandMatter.spray(sink, P, 8, 0.17, 5.0 + 1.5 * rnd(seed, 50 + j), 1.0, 0.35 * out, time * 1.5, seed + 60 + j);
        }
        for (int e = 0; e < count(40, 14); e++) {
            double a = TURN * rnd(seed, 100 + e);
            double far = out * (0.4 + 1.2 * rnd(seed, 150 + e));
            SandMatter.grain(sink, x + (Math.cos(a) * 0.6 + dx * 0.8) * far, y + 1.1 * (rnd(seed, 200 + e) - 0.5) * (0.6 + far), z + (Math.sin(a) * 0.6 + dz * 0.8) * far, Math.cos(a), 0.1, Math.sin(a), 0.05,
                3.5 + 4.5 * rnd(seed, 250 + e), clamp(out * 3.0));
        }
    }

    /** A body drying out, its feet at (x, y, z): dust crumbling off it, more with every one of its {@code stacks}. */
    public static void wither(FireMesh.Sink sink, double x, double y, double z, double stacks, double alpha, double time, int seed) {
        int grains = count((int) Math.round(12 + 7 * stacks), 8);
        for (int e = 0; e < grains; e++) {
            double u = (time * (0.02 + 0.016 * rnd(seed, e)) + rnd(seed, 60 + e)) % 1.0;
            double a = TURN * rnd(seed, 120 + e) + 0.6 * u;
            double off = 0.32 + 0.16 * u;
            SandMatter.grain(sink, x + Math.cos(a) * off, y + 1.8 - 1.75 * u * u - 0.1 * u, z + Math.sin(a) * off, 0.0, -0.4, 0.0, 0.03 + 0.025 * rnd(seed, 180 + e), 4.0 + 3.0 * rnd(seed, 240 + e),
                alpha * clamp((1.0 - u) * 4.0));
        }
    }
}
