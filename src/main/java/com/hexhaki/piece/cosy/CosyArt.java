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
 * What floats about two in bed (pure, small 3D meshes in the bed's frame): little hearts rising past the spouse while they kiss and for a
 * moment after, one now and then while they are held or their hair is stroked, and the notes of a hummed tune. Everything follows from the
 * time alone, so every screen shows the same.
 */
public final class CosyArt {
    static final int LIFE = 46;
    static final int[] INK = {0xFFD98A, 0xFFB3C8, 0xB9D8FF};

    /** How often one more heart may set out in a kiss that has grown wild (ticks). */
    private static final double MORE = 2.0;

    private CosyArt() {
    }

    /**
     * Draws what there is {@code t} ticks into {@code act}, let go {@code gone} ago (negative: held still), the moment being {@code c}
     * ({@link CosyScene}), seen from ({@code r}, {@code u}, {@code h}).
     */
    public static void draw(FireMesh.Sink to, double[] c, CosyScene.Act act, double t, double gone, double r, double u, double h, int seed) {
        double from;
        double every;
        boolean notes = false;
        switch (act) {
            case KISS -> {
                from = 16.0;
                every = 7.0;
            }
            case NOSE, WHISPER, SQUEEZE, NUZZLE -> {
                from = 18.0;
                every = 13.0;
            }
            case HAIR, HANDS -> {
                from = 30.0;
                every = CosyScene.STROKE * 0.5;
            }
            case HUM -> {
                from = 8.0;
                every = 15.0;
                notes = true;
            }
            default -> {
                return;
            }
        }
        double until = act.most > 0 ? act.most - 14.0 : gone < 0.0 ? 1.0E9 : t - gone;
        double in = t - from;
        for (int i = Math.max(0, (int) Math.floor((in - LIFE) / MORE)); act == CosyScene.Act.KISS && i <= Math.min(in, until - from) / MORE; i++) {
            // held on, it grows (npc/Kiss.heat): more and more of them
            double age = (in - i * MORE) / LIFE;
            if (age < 0.0 || age >= 1.0 || FireMesh.rand(seed, i * 7 + 501) > 0.7 * com.hexhaki.piece.npc.Kiss.heat(i * MORE)) {
                continue;
            }
            // (up either side of the face, a little before it, as the one who is kissed sees it)
            double dx = c[CosyScene.HEAD] - c[CosyScene.ME];
            double dy = c[CosyScene.HEAD + 1] - c[CosyScene.ME + 1];
            double dz = c[CosyScene.HEAD + 2] - c[CosyScene.ME + 2];
            double far = Math.max(0.01, Math.sqrt(dx * dx + dy * dy + dz * dz));
            double flat = Math.max(0.01, Math.sqrt(dx * dx + dz * dz));
            double way = FireMesh.rand(seed, i * 7 + 502) * Math.PI * 2.0;
            double out = (FireMesh.rand(seed, i * 7 + 506) < 0.5 ? -1.0 : 1.0) * (0.25 + 0.16 * FireMesh.rand(seed, i * 7 + 503) + 0.05 * Math.sin(age * 6.0 + way));
            double back = 0.02 + 0.10 * FireMesh.rand(seed, i * 7 + 507);
            double x = c[CosyScene.HEAD] - dx / far * back - dz / flat * out;
            double y = c[CosyScene.HEAD + 1] - dy / far * back - 0.12 + (0.40 + 0.2 * FireMesh.rand(seed, i * 7 + 504)) * age;
            double z = c[CosyScene.HEAD + 2] - dz / far * back + dx / flat * out;
            double grown = CosyScene.smooth(age / 0.16) * (1.0 - CosyScene.smooth((age - 0.62) / 0.38));
            KissArt.heart(to, x, y, z, (0.018 + 0.014 * FireMesh.rand(seed, i * 7 + 505)) * grown, Math.atan2(x - r, z - h) + 0.6 * Math.sin(way + age * 5.0),
                0.2 * Math.sin(age * 9.0 + way), 1.0);
        }
        int first = Math.max(0, (int) Math.floor((in - LIFE) / every));
        int last = (int) Math.floor(Math.min(in, until - from) / every);
        for (int i = first; i <= last; i++) {
            double age = (in - i * every) / LIFE;
            if (age < 0.0 || age >= 1.0) {
                continue;
            }
            // out from behind their head, to either side of it, and up
            double side = (i & 1) == 0 ? 1.0 : -1.0;
            double x = c[CosyScene.HEAD] + 0.10 + 0.34 * FireMesh.rand(seed, i * 5 + 1);
            double y = c[CosyScene.HEAD + 1] + 0.16 + (0.34 + 0.24 * FireMesh.rand(seed, i * 5 + 2)) * (1.0 - (1.0 - age) * (1.0 - age));
            double z = c[CosyScene.HEAD + 2] + side * (0.10 + 0.24 * FireMesh.rand(seed, i * 5 + 3)) + 0.04 * Math.sin(age * 7.0 + i);
            double grown = CosyScene.smooth(age / 0.16) * (1.0 - CosyScene.smooth((age - 0.66) / 0.34));
            double face = Math.atan2(x - r, z - h);
            if (notes) {
                note(to, x, y, z, 0.040 * grown, face + 0.3 * Math.sin(age * 6.0 + i), side * 0.2 * Math.sin(age * 8.0), INK[i % INK.length], (i % 3) == 1);
            } else {
                KissArt.heart(to, x, y, z, (0.030 + 0.020 * FireMesh.rand(seed, i * 5 + 4)) * grown, face + side * 0.7 * Math.sin(1.0 + age * 5.0),
                    side * 0.2 * Math.sin(age * 9.0), 1.0);
            }
        }
    }

    /** A note of music: a round head laid aslant, its stem, a flag or (two of them) a beam. */
    static void note(FireMesh.Sink to, double x, double y, double z, double size, double yaw, double roll, int ink, boolean two) {
        if (size < 0.003) {
            return;
        }
        double cy = Math.cos(yaw);
        double sy = Math.sin(yaw);
        double cr = Math.cos(roll);
        double sr = Math.sin(roll);
        for (int k = 0; k < (two ? 2 : 1); k++) {
            double at = two ? (k == 0 ? -0.9 : 0.9) : 0.0;
            head(to, x, y, z, size, at, cy, sy, cr, sr, ink);
            plate(to, x, y, z, size, at + 0.62, 0.0, at + 0.82, 2.6, cy, sy, cr, sr, ink);
        }
        if (two) {
            plate(to, x, y, z, size, -0.28, 2.2, 1.72, 2.62, cy, sy, cr, sr, ink);
        } else {
            plate(to, x, y, z, size, 0.72, 1.9, 1.5, 2.3, cy, sy, cr, sr, ink);
            plate(to, x, y, z, size, 1.25, 1.3, 1.6, 2.1, cy, sy, cr, sr, ink);
        }
    }

    private static void head(FireMesh.Sink to, double x, double y, double z, double size, double at, double cy, double sy, double cr, double sr, int ink) {
        int n = 12;
        double[] a = new double[3];
        double[] b = new double[3];
        double[] m = new double[3];
        for (int side = -1; side <= 1; side += 2) {
            put(x, y, z, size, at, 0.0, 0.34 * side, cy, sy, cr, sr, m);
            for (int i = 0; i < n; i++) {
                rim(x, y, z, size, at, i, n, cy, sy, cr, sr, a);
                rim(x, y, z, size, at, i + 1, n, cy, sy, cr, sr, b);
                int bright = FireMesh.argb(1.0, FireMesh.mix(ink, 0xFFFFFF, 0.35));
                int edge = FireMesh.argb(1.0, ink);
                FireMesh.quad(to, a[0], a[1], a[2], edge, b[0], b[1], b[2], edge, m[0], m[1], m[2], bright, m[0], m[1], m[2], bright);
            }
        }
    }

    private static void rim(double x, double y, double z, double size, double at, int i, int n, double cy, double sy, double cr, double sr, double[] out) {
        double a = Math.PI * 2.0 * i / n;
        double w = 0.82 * Math.cos(a);
        double h = 0.58 * Math.sin(a);
        put(x, y, z, size, at + w * 0.94 - h * 0.34, w * 0.34 + h * 0.94, 0.0, cy, sy, cr, sr, out);
    }

    private static void plate(FireMesh.Sink to, double x, double y, double z, double size, double w0, double h0, double w1, double h1, double cy, double sy,
                              double cr, double sr, int ink) {
        double[][] p = new double[4][3];
        int c = FireMesh.argb(1.0, ink);
        for (int side = -1; side <= 1; side += 2) {
            put(x, y, z, size, w0, h0, 0.1 * side, cy, sy, cr, sr, p[0]);
            put(x, y, z, size, w1, h0, 0.1 * side, cy, sy, cr, sr, p[1]);
            put(x, y, z, size, w1, h1, 0.1 * side, cy, sy, cr, sr, p[2]);
            put(x, y, z, size, w0, h1, 0.1 * side, cy, sy, cr, sr, p[3]);
            FireMesh.quad(to, p[0][0], p[0][1], p[0][2], c, p[1][0], p[1][1], p[1][2], c, p[2][0], p[2][1], p[2][2], c, p[3][0], p[3][1], p[3][2], c);
        }
    }

    private static void put(double x, double y, double z, double size, double w, double h, double d, double cy, double sy, double cr, double sr, double[] out) {
        double a = w * cr - h * sr;
        double b = w * sr + h * cr;
        out[0] = x + (a * cy + d * sy) * size;
        out[1] = y + b * size;
        out[2] = z + (-a * sy + d * cy) * size;
    }
}
