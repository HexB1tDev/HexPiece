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
package com.hexhaki.piece.legend;

import com.hexhaki.piece.dragon.FireMesh;

/**
 * What each aura looks like (legend/Aura): shapes in the air about whoever wears it, from their feet at (x, y, z) to over their head, never
 * on the ground behind them. Everything is told by the time alone, so every screen shows the same without anything being sent. Pure
 * geometry, as the fruits' effects are (dragon/FireMesh); client/legend/AuraFx draws it.
 */
public final class AuraArt {
    /** A wearer this tall (blocks) is drawn at the shapes' own size. */
    static final double TALL = 1.8;

    private static double fine = 1.0;

    private AuraArt() {
    }

    /**
     * {@code aura} about a body {@code height} tall whose back is toward {@code yaw} (radians: the way they face, x = -sin, z = cos), at
     * {@code t} seconds, {@code detail} of its shapes (1 near, less far off) at {@code alpha}.
     */
    public static void draw(FireMesh.Sink sink, Aura aura, double x, double y, double z, double height, double yaw, double t, int seed, double detail,
                            double alpha) {
        if (alpha < 0.02) {
            return;
        }
        fine = Math.max(0.2, Math.min(1.0, detail));
        double s = height / TALL;
        switch (aura) {
            case EMBER -> ember(sink, x, y, z, s, t, seed, alpha);
            case GALE -> gale(sink, x, y, z, s, t, seed, alpha);
            case BLOSSOM -> blossom(sink, x, y, z, s, t, seed, alpha);
            case GILDED -> gilded(sink, x, y, z, s, t, seed, alpha);
            case TIDE -> tide(sink, x, y, z, s, t, seed, alpha);
            case TYRANT -> cloak(sink, x, y, z, s, t, seed, alpha, 0xFFD23A, 0xFF5A16, 0xB01208, 0xFFB43A);
            case WISPS -> wisps(sink, x, y, z, s, t, seed, alpha);
            case MOON -> moon(sink, x, y, z, s, yaw, t, seed, alpha);
            case FROST -> frost(sink, x, y, z, s, t, seed, alpha);
            case CONSTELLATION -> constellation(sink, x, y, z, s, t, seed, alpha);
            case ABYSS -> cloak(sink, x, y, z, s, t, seed, alpha, 0x1A0828, 0x5A1C9A, 0xB05CFF, 0xD9A6FF);
            case ECLIPSE -> eclipse(sink, x, y, z, s, yaw, t, seed, alpha);
            case SOVEREIGN -> sovereign(sink, x, y, z, s, t, seed, alpha);
        }
    }

    /**
     * What burns round a great foe at a depth of the Dread (legend/Dread): a flame of its colour over a black one about a body
     * {@code height} tall and {@code wide} across, the higher the deeper, and sparks.
     */
    public static void dread(FireMesh.Sink sink, double x, double y, double z, double height, double wide, int depth, double t, int seed, double detail) {
        fine = Math.max(0.2, Math.min(1.0, detail));
        int glow = Dread.colour(depth);
        double lick = Math.min(height, wide * 2.2);
        double high = Math.min(height * 1.5, lick * (1.0 + 0.12 * depth));
        mantle(sink, x, y, z, wide * 0.72, high, t, seed, FireMesh.mix(0x08020E, glow, 0.3), glow, 0.34 + 0.05 * depth);
        mantle(sink, x, y, z, wide * 0.6, high * 0.62, t * 1.2 + 5.0, seed + 40, 0x08020E, FireMesh.mix(0x08020E, glow, 0.55), 0.5 + 0.05 * depth);
        for (int k = 0; k < count(10 + 4 * depth); k++) {
            double life = 1.4 + FireMesh.rand(seed, k + 100);
            double at = t / life + FireMesh.rand(seed, k + 120);
            double u = at - Math.floor(at);
            int g = seed + (int) Math.floor(at) * 31;
            double a = 2 * Math.PI * FireMesh.rand(g, k + 140) + u * 0.8;
            double r = wide * (0.5 + 0.35 * FireMesh.rand(g, k + 160));
            FireMesh.streak(sink, x + Math.cos(a) * r, y + height * (0.05 + 1.15 * u), z + Math.sin(a) * r, 0.1 * Math.cos(a), 1.0, 0.1 * Math.sin(a), lick * 0.09, lick * 0.012,
                glow, 0.9 * rise(u));
        }
    }

    // ---------------------------------------------------------------------------------------------------------------- each aura

    private static void ember(FireMesh.Sink sink, double x, double y, double z, double s, double t, int seed, double alpha) {
        mantle(sink, x, y + 0.05 * s, z, 0.5 * s, 0.62 * s, t, seed, 0xFFD27A, 0xFF7A1E, 0.34 * alpha);
        motes(sink, x, y, z, s, t, seed, 38, 1.5, 0.36, 0.42, 1.05, alpha, 0xFF6A1E, 0xFFC04A, 0.17, 0.021);
        motes(sink, x, y, z, s, t * 0.8, seed + 7, 12, 2.2, 0.3, 0.35, 0.95, alpha, 0xFFE59A, 0xFFF6D8, 0.08, 0.03);
    }

    private static void gale(FireMesh.Sink sink, double x, double y, double z, double s, double t, int seed, double alpha) {
        band(sink, x, y + 0.35 * s, z, 0.72 * s, t * 2.6, 1.1 * s, 0.13 * s, 1.15, 0x9FE3CF, 0xF4FFFB, 0.6 * alpha);
        band(sink, x, y + 0.75 * s, z, 0.62 * s, t * 2.6 + 2.4, 0.95 * s, 0.09 * s, 0.9, 0xBFF2E6, 0xFFFFFF, 0.55 * alpha);
        band(sink, x, y + 0.15 * s, z, 0.85 * s, t * 2.1 + 4.4, 0.6 * s, 0.06 * s, 0.8, 0xD8FAF0, 0xFFFFFF, 0.5 * alpha);
        for (int k = 0; k < count(10); k++) {
            double a = -t * (2.0 + FireMesh.rand(seed, k)) - k * 0.9;
            double r = (0.66 + 0.3 * FireMesh.rand(seed, k + 20)) * s;
            double h = (0.2 + 1.5 * FireMesh.rand(seed, k + 40)) * s + 0.08 * Math.sin(t * 1.4 + k);
            FireMesh.streak(sink, x + Math.cos(a) * r, y + h, z + Math.sin(a) * r, Math.sin(a), 0.12, -Math.cos(a), 0.22 * s, 0.012 * s, 0xBFF2E6, 0.7 * alpha);
        }
    }

    private static void blossom(FireMesh.Sink sink, double x, double y, double z, double s, double t, int seed, double alpha) {
        band(sink, x, y + 0.3 * s, z, 0.74 * s, t * 0.9, 1.3 * s, 0.05 * s, 1.1, 0xFFC3DC, 0xFFFFFF, 0.4 * alpha);
        int n = count(34);
        for (int k = 0; k < n; k++) {
            double life = 3.6 + 1.6 * FireMesh.rand(seed, k);
            double at = t / life + FireMesh.rand(seed, k + 30);
            double u = at - Math.floor(at);
            int g = seed + (int) Math.floor(at) * 17;
            double a = 2 * Math.PI * FireMesh.rand(g, k + 60) + u * 2.4;
            double r = (0.4 + 0.5 * FireMesh.rand(g, k + 90) + 0.12 * Math.sin(t * 1.7 + k)) * s;
            double h = (2.15 - 1.85 * u) * s;
            petal(sink, x + Math.cos(a) * r, y + h, z + Math.sin(a) * r, (0.07 + 0.04 * FireMesh.rand(seed, k + 120)) * s, t * 1.8 + k * 1.3, t * 1.1 + k * 0.7,
                k % 3 == 0 ? 0xFFE3EE : k % 3 == 1 ? 0xFFB3D2 : 0xFF86B7, 0.95 * alpha * fade(u, 0.12, 0.2));
        }
    }

    private static void gilded(FireMesh.Sink sink, double x, double y, double z, double s, double t, int seed, double alpha) {
        int n = count(18);
        for (int k = 0; k < n; k++) {
            double life = 5.0;
            double at = t / life + (double) k / n;
            double u = at - Math.floor(at);
            double a = 2 * Math.PI * (k * 0.382) + t * 0.8;
            double r = (0.66 + 0.16 * Math.sin(k * 2.3)) * s;
            coin(sink, x + Math.cos(a) * r, y + (0.1 + 1.9 * u) * s, z + Math.sin(a) * r, 0.075 * s, t * 2.4 + k, 0.4 * Math.sin(k * 1.7), alpha * fade(u, 0.1, 0.12));
            double glint = Math.max(0.0, Math.sin(t * 2.4 + k + 0.6));
            if (glint > 0.93) {
                gem(sink, x + Math.cos(a) * r * 1.08, y + (0.13 + 1.9 * u) * s, z + Math.sin(a) * r * 1.08, 0.02 * s, 0.13 * s, 0xFFFFFF, 0xFFE9A0, alpha * fade(u, 0.1, 0.12));
            }
        }
        motes(sink, x, y, z, s, t * 0.7, seed, 14, 2.4, 0.5, 0.4, 1.0, 0.9 * alpha, 0xFFC93A, 0xFFF3B8, 0.05, 0.018);
    }

    private static void tide(FireMesh.Sink sink, double x, double y, double z, double s, double t, int seed, double alpha) {
        band(sink, x, y + 0.1 * s, z, 0.7 * s, t * 1.7, 1.5 * s, 0.2 * s, 1.5, 0x1C62C8, 0x7FD0FF, 0.78 * alpha);
        band(sink, x, y + 0.1 * s, z, 0.7 * s, t * 1.7 + Math.PI, 1.5 * s, 0.2 * s, 1.5, 0x1C62C8, 0x7FD0FF, 0.78 * alpha);
        band(sink, x, y + 0.24 * s, z, 0.71 * s, t * 1.7, 1.5 * s, 0.035 * s, 1.5, 0xFFFFFF, 0xFFFFFF, 0.85 * alpha);
        band(sink, x, y + 0.24 * s, z, 0.71 * s, t * 1.7 + Math.PI, 1.5 * s, 0.035 * s, 1.5, 0xFFFFFF, 0xFFFFFF, 0.85 * alpha);
        for (int k = 0; k < count(12); k++) {
            double life = 1.6 + FireMesh.rand(seed, k);
            double at = t / life + FireMesh.rand(seed, k + 20);
            double u = at - Math.floor(at);
            double a = 2 * Math.PI * FireMesh.rand(seed + (int) Math.floor(at), k + 40) + t;
            gem(sink, x + Math.cos(a) * 0.82 * s, y + (0.2 + 1.5 * u) * s, z + Math.sin(a) * 0.82 * s, 0.028 * s, 0.028 * s, 0xBFEAFF, 0x3FA9F5, 0.9 * alpha * rise(u));
        }
    }

    /** Fire worn about the body: a tall outer flame, a lower one of another colour inside it, and sparks. */
    private static void cloak(FireMesh.Sink sink, double x, double y, double z, double s, double t, int seed, double alpha, int heart, int flame, int skin,
                              int spark) {
        mantle(sink, x, y + 0.08 * s, z, 0.6 * s, 2.5 * s, t, seed, flame, skin, 0.52 * alpha);
        mantle(sink, x, y + 0.08 * s, z, 0.48 * s, 1.6 * s, t * 1.15 + 3.0, seed + 40, heart, flame, 0.62 * alpha);
        motes(sink, x, y, z, s, t, seed + 3, 18, 1.1, 0.45, 0.4, 1.35, alpha, spark, 0xFFFFFF, 0.13, 0.016);
    }

    private static void wisps(FireMesh.Sink sink, double x, double y, double z, double s, double t, int seed, double alpha) {
        for (int k = 0; k < 5; k++) {
            double w = 0.9 + 0.12 * k;
            double a = t * w + k * 2 * Math.PI / 5;
            for (int j = count(9); j >= 0; j--) {
                double b = a - j * 0.075;
                double r = (0.82 + 0.06 * Math.sin(t * 1.3 + k)) * s;
                double h = (0.45 + 0.27 * k + 0.12 * Math.sin((t - j * 0.07) * 1.9 + k * 1.4)) * s;
                double left = 1.0 - j / 10.0;
                if (j == 0) {
                    if (fine < 0.5) { // far off: its light in one shape
                        gem(sink, x + Math.cos(b) * r, y + h, z + Math.sin(b) * r, 0.1 * s, 0.16 * s, 0xD8F2FF, 0x6FC8FF, 0.6 * alpha);
                        continue;
                    }
                    FireMesh.shell(sink, x + Math.cos(b) * r, y + h, z + Math.sin(b) * r, 0.13 * s, 0x6FC8FF, 0.5 * alpha, 0.0);
                    tongue(sink, x + Math.cos(b) * r, y + h - 0.05 * s, z + Math.sin(b) * r, 0.05 * Math.sin(b), -0.05 * Math.cos(b), 0.24 * s, 0.05 * s, 0xFFFFFF, 0x6FC8FF, 0.95 * alpha,
                        t * 7.0 + k);
                } else {
                    gem(sink, x + Math.cos(b) * r, y + h, z + Math.sin(b) * r, 0.055 * left * s, 0.05 * left * s, 0xD8F2FF, 0x3F8CFF, 0.75 * left * alpha);
                }
            }
        }
    }

    private static void moon(FireMesh.Sink sink, double x, double y, double z, double s, double yaw, double t, int seed, double alpha) {
        double[] b = behind(yaw);
        double cx = x + b[0] * 0.46 * s;
        double cy = y + (1.62 + 0.03 * Math.sin(t * 1.2)) * s;
        double cz = z + b[2] * 0.46 * s;
        double face = alpha * shown(cx, cy, cz, b);
        disc(sink, cx, cy, cz, b, 0.5 * s, 0xFFFFFF, 0xB0C2F2, 0.96 * face, 0.94 * face);
        double[][] seas = {{0.16, 0.12, 0.12}, {-0.19, -0.05, 0.085}, {0.05, -0.23, 0.09}, {-0.11, 0.23, 0.06}};
        for (double[] m : seas) { // its seas, a little before it on the side that is looked at
            double side = cx * b[0] + cz * b[2] > 0.0 ? -0.02 : 0.02;
            disc(sink, cx + b[3] * m[0] * s + b[0] * side * s, cy + m[1] * s, cz + b[5] * m[0] * s + b[2] * side * s, b, m[2] * s, 0xA9B8E2, 0xB6C4EA, 0.75 * face, 0.55 * face);
        }
        halo(sink, cx, cy, cz, b, 0.5 * s, 0.68 * s, 0xDCE6FF, 0.6 * alpha, 0.0);
        halo(sink, cx, cy, cz, b, 0.785 * s, 0.8 * s, 0xFFFFFF, 0.85 * alpha, 0.85 * alpha);
        for (int k = 0; k < 5; k++) { // one for each throne
            double a = t * 0.35 + k * 2 * Math.PI / 5;
            double u = Math.cos(a) * 0.792 * s;
            double v = Math.sin(a) * 0.792 * s;
            double beat = 0.8 + 0.2 * Math.sin(t * 3.0 + k * 1.7);
            gem(sink, cx + b[3] * u, cy + v, cz + b[5] * u, 0.055 * beat * s, 0.11 * beat * s, 0xFFFFFF, 0x9FB6FF, alpha);
        }
        motes(sink, x, y, z, s, t * 0.5, seed, 14, 2.4, 0.5, 0.35, 0.9, 0.8 * alpha, 0xBFD0FF, 0xFFFFFF, 0.05, 0.016);
    }

    private static void frost(FireMesh.Sink sink, double x, double y, double z, double s, double t, int seed, double alpha) {
        int n = count(30);
        for (int k = 0; k < n; k++) {
            double life = 4.0 + 1.5 * FireMesh.rand(seed, k);
            double at = t / life + FireMesh.rand(seed, k + 30);
            double u = at - Math.floor(at);
            int g = seed + (int) Math.floor(at) * 13;
            double a = 2 * Math.PI * FireMesh.rand(g, k + 60) + 0.6 * Math.sin(t * 0.7 + k);
            double r = (0.35 + 0.6 * FireMesh.rand(g, k + 90)) * s;
            flake(sink, x + Math.cos(a) * r, y + (2.2 - 2.0 * u) * s, z + Math.sin(a) * r, (0.06 + 0.045 * FireMesh.rand(seed, k + 120)) * s, t * 0.9 + k, a, alpha * fade(u, 0.12, 0.2));
        }
        band(sink, x, y + 0.25 * s, z, 0.7 * s, -t * 0.8, 1.2 * s, 0.09 * s, 0.9, 0xCFF0FF, 0xFFFFFF, 0.35 * alpha);
        for (int k = 0; k < 6; k++) {
            double a = -t * 0.55 + k * Math.PI / 3;
            double h = (0.75 + 0.32 * Math.sin(k * 2.1) + 0.05 * Math.sin(t * 1.5 + k)) * s;
            gem(sink, x + Math.cos(a) * 0.78 * s, y + h, z + Math.sin(a) * 0.78 * s, 0.045 * s, 0.17 * s, 0xF6FDFF, 0x7FCBF2, 0.9 * alpha);
        }
    }

    private static void constellation(FireMesh.Sink sink, double x, double y, double z, double s, double t, int seed, double alpha) {
        int n = 12;
        double[] px = new double[n];
        double[] py = new double[n];
        double[] pz = new double[n];
        for (int k = 0; k < n; k++) {
            double a = k * 2.399963 + t * 0.28;
            double h = 0.25 + 1.75 * (k + 0.5) / n;
            double r = 0.55 + 0.35 * Math.sqrt(Math.max(0.0, 1.0 - Math.pow((h - 1.05) / 1.1, 2)));
            px[k] = x + Math.cos(a) * r * s;
            py[k] = y + (h + 0.03 * Math.sin(t + k)) * s;
            pz[k] = z + Math.sin(a) * r * s;
        }
        for (int k = 0; k < n; k++) {
            int[] to = {k + 3, k + 5};
            for (int q : to) {
                if (q < n) {
                    double glow = 0.7 + 0.25 * Math.sin(t * 1.6 + k + q);
                    line(sink, px[k], py[k], pz[k], px[q], py[q], pz[q], 0.009 * s, 0xA9BCFF, glow * alpha);
                }
            }
        }
        for (int k = 0; k < n; k++) {
            double beat = 0.7 + 0.3 * Math.sin(t * (2.0 + FireMesh.rand(seed, k)) + k * 2.7);
            double size = (k % 4 == 0 ? 0.1 : 0.065) * beat * s;
            gem(sink, px[k], py[k], pz[k], size * 0.38, size * 1.5, 0xFFFFFF, k % 3 == 0 ? 0xFFE2A8 : 0x9FB4FF, alpha);
            gem(sink, px[k], py[k], pz[k], size, size * 0.34, 0xFFFFFF, k % 3 == 0 ? 0xFFE2A8 : 0x9FB4FF, alpha);
        }
    }

    private static void eclipse(FireMesh.Sink sink, double x, double y, double z, double s, double yaw, double t, int seed, double alpha) {
        double[] b = behind(yaw);
        double cx = x + b[0] * 0.46 * s;
        double cy = y + 1.62 * s;
        double cz = z + b[2] * 0.46 * s;
        double face = alpha * shown(cx, cy, cz, b);
        disc(sink, cx, cy, cz, b, 0.46 * s, 0x050106, 0x12020A, 0.97 * face, 0.98 * face);
        int n = count(22);
        for (int k = 0; k < n; k++) {
            double a = 2 * Math.PI * k / n + t * 0.12;
            double reach = (0.24 + 0.32 * FireMesh.rand(seed, k)) * (0.7 + 0.3 * Math.sin(t * (2.0 + 2.0 * FireMesh.rand(seed, k + 30)) + k * 2.0)) * s;
            double u = Math.cos(a);
            double v = Math.sin(a);
            ray(sink, cx + b[3] * u * 0.5 * s, cy + v * 0.5 * s, cz + b[5] * u * 0.5 * s, b[3] * u, v, b[5] * u, b, reach, 0.09 * s, 0xFFB38A, 0xE0143C, 0.85 * alpha);
        }
        halo(sink, cx, cy, cz, b, 0.46 * s, 0.5 * s, 0xFFF1E2, alpha, 0.95 * alpha);
        halo(sink, cx, cy, cz, b, 0.5 * s, 0.64 * s, 0xFF4A3A, 0.8 * alpha, 0.0);
        motes(sink, x, y, z, s, t * 0.8, seed, 24, 1.8, 0.42, 0.4, 1.1, alpha, 0xE0143C, 0xFF9A7A, 0.13, 0.018);
    }

    private static void sovereign(FireMesh.Sink sink, double x, double y, double z, double s, double t, int seed, double alpha) {
        double cy = y + (2.14 + 0.025 * Math.sin(t * 1.6)) * s;
        double r = 0.27 * s;
        int n = 28;
        double turn = t * 0.5;
        // the crown: a band, and a point for each of the seven, the light running round it
        for (int i = 0; i < n; i++) {
            double a = 2 * Math.PI * i / n + turn;
            double c = 2 * Math.PI * (i + 1) / n + turn;
            double lit = 0.5 + 0.5 * Math.sin(a * 2.0 - t * 2.2);
            int low = FireMesh.argb(alpha, FireMesh.mix(0xB87212, 0xFFD65A, lit));
            int top = FireMesh.argb(alpha, FireMesh.mix(0xFFC23A, 0xFFF6CC, lit));
            double h0 = 0.05 * s;
            FireMesh.quad(sink, x + Math.cos(a) * r, cy, z + Math.sin(a) * r, low, x + Math.cos(a) * r * 1.08, cy + h0, z + Math.sin(a) * r * 1.08, top,
                x + Math.cos(c) * r * 1.08, cy + h0, z + Math.sin(c) * r * 1.08, top, x + Math.cos(c) * r, cy, z + Math.sin(c) * r, low);
        }
        for (int k = 0; k < 7; k++) {
            double a = 2 * Math.PI * k / 7 + turn;
            double half = Math.PI / 9.0;
            double tip = (k == 0 ? 0.24 : 0.17) * s;
            double rr = r * 1.08;
            int low = FireMesh.argb(alpha, 0xFFB52E);
            int top = FireMesh.argb(alpha, 0xFFF9DE);
            FireMesh.quad(sink, x + Math.cos(a - half) * rr, cy + 0.045 * s, z + Math.sin(a - half) * rr, low, x + Math.cos(a) * rr * 1.2, cy + tip, z + Math.sin(a) * rr * 1.2, top,
                x + Math.cos(a + half) * rr, cy + 0.045 * s, z + Math.sin(a + half) * rr, low, x + Math.cos(a) * rr * 1.02, cy + 0.045 * s, z + Math.sin(a) * rr * 1.02, low);
            gem(sink, x + Math.cos(a) * rr * 1.21, cy + tip + 0.03 * s, z + Math.sin(a) * rr * 1.21, 0.024 * s, 0.045 * s, 0xFFFFFF, 0xFFD65A, alpha);
        }
        FireMesh.shell(sink, x, cy + 0.05 * s, z, 0.42 * s, 0xFFD65A, 0.2 * alpha, 0.0);
        band(sink, x, y + 0.2 * s, z, 0.72 * s, t * 1.3, 1.25 * s, 0.075 * s, 1.3, 0xD8901C, 0xFFE9A0, 0.85 * alpha);
        band(sink, x, y + 0.2 * s, z, 0.72 * s, t * 1.3 + Math.PI, 1.25 * s, 0.075 * s, 1.3, 0xD8901C, 0xFFE9A0, 0.85 * alpha);
        motes(sink, x, y, z, s, t * 0.7, seed, 20, 2.0, 0.4, 0.45, 1.1, alpha, 0xFFC23A, 0xFFF9DE, 0.08, 0.016);
    }

    // ---------------------------------------------------------------------------------------------------------------- the shapes

    /** How many of {@code n} shapes there are at this detail. */
    private static int count(int n) {
        return Math.max(3, (int) Math.round(n * fine));
    }

    private static double rise(double u) {
        return fade(u, 0.15, 0.45);
    }

    /** In over the first {@code in} of a life, out over its last {@code out}. */
    private static double fade(double u, double in, double out) {
        return Math.max(0.0, Math.min(1.0, Math.min(u / in, (1.0 - u) / out)));
    }

    /** Sparks that climb about the body, each from its own place for its own while: {@code n}, {@code life} seconds, between two radii. */
    private static void motes(FireMesh.Sink sink, double x, double y, double z, double s, double t, int seed, int n, double life, double near, double more, double speed,
                              double alpha, int rgb, int bright, double length, double width) {
        for (int k = 0; k < count(n); k++) {
            double own = life * (0.7 + 0.6 * FireMesh.rand(seed, k));
            double at = t / own + FireMesh.rand(seed, k + 50);
            double u = at - Math.floor(at);
            int g = seed + (int) Math.floor(at) * 29;
            double a = 2 * Math.PI * FireMesh.rand(g, k + 100) + 0.9 * u;
            double r = (near + more * FireMesh.rand(g, k + 150) + 0.05 * Math.sin(t * 3.0 + k)) * s;
            double h = (0.1 + 0.5 * FireMesh.rand(g, k + 200) + 1.5 * speed * u) * s;
            FireMesh.streak(sink, x + Math.cos(a) * r, y + h, z + Math.sin(a) * r, 0.25 * Math.sin(t * 2.0 + k), 1.0, 0.25 * Math.cos(t * 2.3 + k), length * s, width * s,
                k % 3 == 0 ? bright : rgb, alpha * rise(u));
        }
    }

    /**
     * A tongue of fire standing on (x, y, z): a tapering, swaying spindle {@code tall} high and {@code wide} across its belly, {@code low}
     * at its foot and {@code high} toward its clear tip, leaning ({@code lx}, {@code lz}) for each block it climbs.
     */
    static void tongue(FireMesh.Sink sink, double x, double y, double z, double lx, double lz, double tall, double wide, int low, int high, double alpha, double phase) {
        if (tall < 0.02) {
            return;
        }
        int sides = fine > 0.6 ? 5 : 4;
        double[] up = {0.0, 0.22, 0.5, 0.78, 1.0};
        double[] across = {0.35, 1.0, 0.8, 0.4, 0.0};
        double[] seen = {0.0, 0.9, 1.0, 0.75, 0.0};
        for (int i = 0; i < 4; i++) {
            double h0 = up[i] * tall;
            double h1 = up[i + 1] * tall;
            double x0 = x + lx * h0 + sway(up[i], phase) * wide;
            double z0 = z + lz * h0 + sway(up[i], phase + 1.9) * wide;
            double x1 = x + lx * h1 + sway(up[i + 1], phase) * wide;
            double z1 = z + lz * h1 + sway(up[i + 1], phase + 1.9) * wide;
            int c0 = FireMesh.argb(alpha * seen[i], FireMesh.mix(low, high, up[i]));
            int c1 = FireMesh.argb(alpha * seen[i + 1], FireMesh.mix(low, high, up[i + 1]));
            for (int k = 0; k < sides; k++) {
                double a = 2 * Math.PI * k / sides;
                double b = 2 * Math.PI * (k + 1) / sides;
                double w0 = across[i] * wide;
                double w1 = across[i + 1] * wide;
                FireMesh.quad(sink, x0 + Math.cos(a) * w0, y + h0, z0 + Math.sin(a) * w0, c0, x1 + Math.cos(a) * w1, y + h1, z1 + Math.sin(a) * w1, c1, x1 + Math.cos(b) * w1, y + h1,
                    z1 + Math.sin(b) * w1, c1, x0 + Math.cos(b) * w0, y + h0, z0 + Math.sin(b) * w0, c0);
            }
        }
    }

    /**
     * A flame that stands round the body as one sheet: {@code tall} at its highest peaks, its foot {@code r} out, narrowing over the head,
     * {@code low} at its foot and {@code high} at its clear tips; the peaks climb and fall each by itself.
     */
    static void mantle(FireMesh.Sink sink, double x, double y, double z, double r, double tall, double t, int seed, int low, int high, double alpha) {
        int n = Math.max(14, (int) Math.round(34 * fine)) / 2 * 2;
        double[] up = {0.0, 0.16, 0.42, 0.72, 1.0};
        double[] seen = {0.0, 0.85, 1.0, 0.7, 0.0};
        double[] tops = new double[n + 1];
        for (int i = 0; i < n; i++) {
            double a = 2 * Math.PI * i / n;
            double slow = 0.5 + 0.5 * FireMesh.noise(Math.cos(a) * 1.7, t * 1.3, Math.sin(a) * 1.7, seed);
            double beat = 0.5 + 0.5 * Math.sin(t * (6.0 + 3.0 * FireMesh.rand(seed, i)) + i * 2.4);
            slow = Math.max(0.0, Math.min(1.0, 0.5 + (slow - 0.5) * 1.7));
            tops[i] = tall * (i % 2 == 0 ? 0.26 + 0.74 * slow * (0.7 + 0.3 * beat) : 0.1 + 0.26 * slow); // a tongue, and the low between two
        }
        tops[n] = tops[0];
        for (int i = 0; i < n; i++) {
            for (int k = 0; k < 4; k++) {
                sheet(sink, x, y, z, r, tall, t, i, i + 1, n, tops, up, k, FireMesh.argb(alpha * seen[k], FireMesh.mix(low, high, up[k])),
                    FireMesh.argb(alpha * seen[k + 1], FireMesh.mix(low, high, up[k + 1])));
            }
        }
    }

    private static void sheet(FireMesh.Sink sink, double x, double y, double z, double r, double tall, double t, int i, int j, int n, double[] tops, double[] up, int k, int c0, int c1) {
        double[] p = new double[12];
        int[] who = {i, i, j, j};
        int[] row = {k, k + 1, k + 1, k};
        for (int q = 0; q < 4; q++) {
            double h = tops[who[q]] * up[row[q]];
            double share = h / tall;
            double a = 2 * Math.PI * (who[q] % n) / n + 0.28 * share * Math.sin(t * 2.1 + share * 4.0) + 0.3 * share;
            double out = r * (0.92 + 0.16 * Math.sin(Math.PI * Math.min(1.0, share * 2.2)) - 0.42 * share);
            p[q * 3] = x + Math.cos(a) * out;
            p[q * 3 + 1] = y + h;
            p[q * 3 + 2] = z + Math.sin(a) * out;
        }
        FireMesh.quad(sink, p[0], p[1], p[2], c0, p[3], p[4], p[5], c1, p[6], p[7], p[8], c1, p[9], p[10], p[11], c0);
    }

    private static double sway(double up, double phase) {
        return up * up * 1.6 * Math.sin(phase - up * 3.4);
    }

    /** A ribbon that climbs about the body: {@code turns} times round while it rises {@code high}, {@code wide} at its middle, clear at both ends. */
    private static void band(FireMesh.Sink sink, double x, double y, double z, double r, double turn, double high, double wide, double turns, int body, int edge, double alpha) {
        int n = Math.max(12, (int) Math.round(34 * fine));
        for (int i = 0; i < n; i++) {
            double u = (double) i / n;
            double v = (double) (i + 1) / n;
            double a = turn + u * turns * 2 * Math.PI;
            double b = turn + v * turns * 2 * Math.PI;
            double w0 = wide * Math.sin(Math.PI * u);
            double w1 = wide * Math.sin(Math.PI * v);
            double y0 = y + u * high + 0.05 * Math.sin(a * 2.0);
            double y1 = y + v * high + 0.05 * Math.sin(b * 2.0);
            int low0 = FireMesh.argb(alpha * Math.min(1.0, 4.0 * Math.min(u, 1.0 - u)), body);
            int low1 = FireMesh.argb(alpha * Math.min(1.0, 4.0 * Math.min(v, 1.0 - v)), body);
            int top0 = FireMesh.argb(alpha * Math.min(1.0, 4.0 * Math.min(u, 1.0 - u)), edge);
            int top1 = FireMesh.argb(alpha * Math.min(1.0, 4.0 * Math.min(v, 1.0 - v)), edge);
            double out = r * 1.1;
            FireMesh.quad(sink, x + Math.cos(a) * r, y0 - w0 * 0.5, z + Math.sin(a) * r, low0, x + Math.cos(a) * out, y0 + w0 * 0.5, z + Math.sin(a) * out, top0,
                x + Math.cos(b) * out, y1 + w1 * 0.5, z + Math.sin(b) * out, top1, x + Math.cos(b) * r, y1 - w1 * 0.5, z + Math.sin(b) * r, low1);
        }
    }

    /** A cut stone of light, {@code wide} and {@code tall} each way from its middle: {@code heart} at its waist, {@code tips} at its points. */
    static void gem(FireMesh.Sink sink, double x, double y, double z, double wide, double tall, int heart, int tips, double alpha) {
        if (alpha < 0.02) {
            return;
        }
        int mid = FireMesh.argb(alpha, heart);
        int end = FireMesh.argb(alpha * 0.85, tips);
        for (int k = 0; k < 4; k++) {
            double a = Math.PI * 0.5 * k;
            double b = Math.PI * 0.5 * (k + 1);
            FireMesh.quad(sink, x, y + tall, z, end, x + Math.cos(a) * wide, y, z + Math.sin(a) * wide, mid, x, y - tall, z, end, x + Math.cos(b) * wide, y, z + Math.sin(b) * wide,
                mid);
        }
    }

    private static void petal(FireMesh.Sink sink, double x, double y, double z, double size, double spin, double tip, int rgb, double alpha) {
        double cs = Math.cos(spin);
        double ss = Math.sin(spin);
        double ct = Math.cos(tip);
        double st = Math.sin(tip);
        // along the petal, and across it
        double ax = cs * ct;
        double ay = st;
        double az = ss * ct;
        double bx = -ss;
        double bz = cs;
        int pale = FireMesh.argb(alpha, FireMesh.mix(rgb, 0xFFFFFF, 0.45));
        int deep = FireMesh.argb(alpha, rgb);
        double fold = size * 0.35;
        FireMesh.quad(sink, x - ax * size, y - ay * size, z - az * size, deep, x + bx * size * 0.7, y + fold, z + bz * size * 0.7, pale, x + ax * size, y + ay * size, z + az * size,
            pale, x, y, z, deep);
        FireMesh.quad(sink, x - ax * size, y - ay * size, z - az * size, deep, x - bx * size * 0.7, y + fold, z - bz * size * 0.7, pale, x + ax * size, y + ay * size, z + az * size,
            pale, x, y, z, deep);
    }

    /** A coin that turns about the upright, leaning {@code lean}: a gold rim round a paler face. */
    private static void coin(FireMesh.Sink sink, double x, double y, double z, double r, double spin, double lean, double alpha) {
        double nx = Math.cos(spin) * Math.cos(lean);
        double ny = Math.sin(lean);
        double nz = Math.sin(spin) * Math.cos(lean);
        double[] b = new double[6];
        FireMesh.basis(nx, ny, nz, b);
        double lit = Math.abs(Math.sin(spin + 0.6));
        int rim = FireMesh.argb(alpha, FireMesh.mix(0xC8860E, 0xFFD85A, lit));
        int face = FireMesh.argb(alpha, FireMesh.mix(0xF2B32A, 0xFFF7C8, lit));
        int n = 10;
        for (int i = 0; i < n; i++) {
            double p = 2 * Math.PI * i / n;
            double q = 2 * Math.PI * (i + 1) / n;
            double pc = Math.cos(p) * r;
            double ps = Math.sin(p) * r;
            double qc = Math.cos(q) * r;
            double qs = Math.sin(q) * r;
            double in = 0.68;
            FireMesh.quad(sink, x + b[0] * pc + b[3] * ps, y + b[1] * pc + b[4] * ps, z + b[2] * pc + b[5] * ps, rim, x + b[0] * qc + b[3] * qs, y + b[1] * qc + b[4] * qs,
                z + b[2] * qc + b[5] * qs, rim, x + (b[0] * qc + b[3] * qs) * in, y + (b[1] * qc + b[4] * qs) * in, z + (b[2] * qc + b[5] * qs) * in, rim,
                x + (b[0] * pc + b[3] * ps) * in, y + (b[1] * pc + b[4] * ps) * in, z + (b[2] * pc + b[5] * ps) * in, rim);
            FireMesh.quad(sink, x, y, z, face, x + (b[0] * pc + b[3] * ps) * in, y + (b[1] * pc + b[4] * ps) * in, z + (b[2] * pc + b[5] * ps) * in, face,
                x + (b[0] * qc + b[3] * qs) * in, y + (b[1] * qc + b[4] * qs) * in, z + (b[2] * qc + b[5] * qs) * in, face, x, y, z, face);
        }
    }

    /** A flake of snow: six arms. */
    private static void flake(FireMesh.Sink sink, double x, double y, double z, double size, double spin, double way, double alpha) {
        double[] b = new double[6];
        double tilt = 0.5 + 0.3 * Math.sin(spin * 0.7);
        FireMesh.basis(Math.cos(way) * Math.cos(tilt), Math.sin(tilt), Math.sin(way) * Math.cos(tilt), b);
        int in = FireMesh.argb(alpha, 0xFFFFFF);
        int out = FireMesh.argb(alpha * 0.7, 0xBFE9FF);
        double w = size * 0.16;
        for (int k = 0; k < 3; k++) {
            double a = spin * 0.5 + k * Math.PI / 3;
            double u = Math.cos(a);
            double v = Math.sin(a);
            double lx = b[0] * u + b[3] * v;
            double ly = b[1] * u + b[4] * v;
            double lz = b[2] * u + b[5] * v;
            double sx = -b[0] * v + b[3] * u;
            double sy = -b[1] * v + b[4] * u;
            double sz = -b[2] * v + b[5] * u;
            FireMesh.quad(sink, x + lx * size, y + ly * size, z + lz * size, out, x + sx * w, y + sy * w, z + sz * w, in, x - lx * size, y - ly * size, z - lz * size, out, x - sx * w,
                y - sy * w, z - sz * w, in);
        }
    }

    /** A thin line of light. */
    private static void line(FireMesh.Sink sink, double ax, double ay, double az, double bx, double by, double bz, double wide, int rgb, double alpha) {
        int c = FireMesh.argb(alpha, rgb);
        FireMesh.quad(sink, ax, ay - wide, az, c, ax, ay + wide, az, c, bx, by + wide, bz, c, bx, by - wide, bz, c);
        double dx = bx - ax;
        double dz = bz - az;
        double l = Math.max(1.0E-6, Math.hypot(dx, dz));
        double sx = -dz / l * wide;
        double sz = dx / l * wide;
        FireMesh.quad(sink, ax - sx, ay, az - sz, c, ax + sx, ay, az + sz, c, bx + sx, by, bz + sz, c, bx - sx, by, bz - sz, c);
    }

    /** {the way out of the back, then the way across it}, for a body facing {@code yaw}. */
    private static double[] behind(double yaw) {
        double fx = -Math.sin(yaw);
        double fz = Math.cos(yaw);
        return new double[] {-fx, 0.0, -fz, fz, 0.0, -fx};
    }

    /** How solid a disc behind the back is to who looks at it (from the origin): whole from before, faint from behind the wearer. */
    private static double shown(double x, double y, double z, double[] b) {
        double l = Math.max(1.0E-6, Math.sqrt(x * x + y * y + z * z));
        double from = -(x * b[0] + z * b[2]) / l; // 1: looked at from straight behind them
        return 1.0 - 0.74 * Math.max(0.0, Math.min(1.0, from * 1.6 + 0.1));
    }

    /** An upright ring square to {@code b}'s first way, from {@code r0} to {@code r1} out, {@code in} seen at its inner edge and {@code out} at its outer. */
    private static void halo(FireMesh.Sink sink, double x, double y, double z, double[] b, double r0, double r1, int rgb, double in, double out) {
        int n = Math.max(16, (int) Math.round(40 * Math.sqrt(fine)));
        int c = FireMesh.argb(in, rgb);
        int e = FireMesh.argb(out, rgb);
        for (int i = 0; i < n; i++) {
            double p = 2 * Math.PI * i / n;
            double q = 2 * Math.PI * (i + 1) / n;
            FireMesh.quad(sink, x + b[3] * Math.cos(p) * r0, y + Math.sin(p) * r0, z + b[5] * Math.cos(p) * r0, c, x + b[3] * Math.cos(p) * r1, y + Math.sin(p) * r1,
                z + b[5] * Math.cos(p) * r1, e, x + b[3] * Math.cos(q) * r1, y + Math.sin(q) * r1, z + b[5] * Math.cos(q) * r1, e, x + b[3] * Math.cos(q) * r0, y + Math.sin(q) * r0,
                z + b[5] * Math.cos(q) * r0, c);
        }
    }

    /** An upright disc square to {@code b}'s first way: {@code mid} in its middle, {@code rim} at its edge. */
    private static void disc(FireMesh.Sink sink, double x, double y, double z, double[] b, double r, int mid, int rim, double in, double out) {
        int n = Math.max(12, (int) Math.round(28 * Math.sqrt(fine)));
        int c = FireMesh.argb(in, mid);
        int e = FireMesh.argb(out, rim);
        for (int i = 0; i < n; i += 2) {
            double p = 2 * Math.PI * i / n;
            double q = 2 * Math.PI * (i + 1) / n;
            double w = 2 * Math.PI * (i + 2) / n;
            FireMesh.quad(sink, x, y, z, c, x + b[3] * Math.cos(p) * r, y + Math.sin(p) * r, z + b[5] * Math.cos(p) * r, e, x + b[3] * Math.cos(q) * r, y + Math.sin(q) * r,
                z + b[5] * Math.cos(q) * r, e, x + b[3] * Math.cos(w) * r, y + Math.sin(w) * r, z + b[5] * Math.cos(w) * r, e);
        }
    }

    /** A tongue of the corona, flat in the disc's plane: from {@code wide} at its root to nothing. */
    private static void ray(FireMesh.Sink sink, double x, double y, double z, double ux, double uy, double uz, double[] b, double length, double wide, int root, int tip, double alpha) {
        // across the ray, in the disc's plane
        double sx = uy * b[2] - uz * b[1];
        double sy = uz * b[0] - ux * b[2];
        double sz = ux * b[1] - uy * b[0];
        int c = FireMesh.argb(alpha, root);
        int m = FireMesh.argb(alpha * 0.7, tip);
        int e = FireMesh.argb(0.0, tip);
        FireMesh.quad(sink, x - sx * wide, y - sy * wide, z - sz * wide, m, x + ux * length, y + uy * length, z + uz * length, e, x + sx * wide, y + sy * wide, z + sz * wide, m,
            x, y, z, c);
    }
}
