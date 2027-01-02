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
package com.hexhaki.piece.soru;

import com.hexhaki.piece.dragon.FireMesh;

/**
 * 5.3.5, Ikoku Sovereignty's shockwave, its
 * look, pure (client/soru/IkokuFx and the preview draw the same quads; coordinates relative to the eye). A crescent of pressure standing
 * across its way, {@link IkokuRules#WIDTH} from tip to tip, its tips swept back ({@link IkokuRules#bow}), tallest at its middle
 * ({@link IkokuRules#tall}), its face bowed forward top to bottom: a white-hot edge in its middle, the pale pink pressure round it
 * darkening to Big Mom's crimson at its rims, a thin black-crimson line drawn round it (its shape never lost against the sky or the
 * sea), two fainter echoes of it trailing behind, and white wind streaming back off it. It shimmers as it flies; where a wall breaks
 * it, it spreads and fades.
 */
public final class IkokuMesh {
    public static final int CORE = 0xFFFFFF;
    public static final int GLOW = 0xFFE3F4;
    public static final int PINK = 0xF07AB8;
    public static final int RIM = 0xC81E5A;
    public static final int LINE = 0x2A0614;
    public static final int WIND = 0xF4FBFF;
    /** Steps across it (tip to tip) and up it (bottom to top). */
    static final int ACROSS = 26;
    static final int UP = 6;
    /** Its smear: how many fading copies of it trail behind it. */
    static final int SMEAR = 4;
    /** How long it takes to spread and fade where it broke (ticks). */
    public static final int BREAK = 6;

    private static final double[] A = new double[3];
    private static final double[] B = new double[3];
    private static final double[] C = new double[3];
    private static final double[] D = new double[3];

    private IkokuMesh() {
    }

    static double clamp(double x) {
        return Math.max(0.0, Math.min(1.0, x));
    }

    /**
     * The shockwave: its middle at ({@code x}, {@code y}, {@code z}) (relative to the eye), flying along ({@code dx}, 0, {@code dz})
     * (unit), {@code width} tip to tip, {@code age} ticks since it left, {@code fade} 0 to 1 (its birth and its end), {@code spread} 0 to
     * 1 (how far it has broken on a wall), its own {@code seed}.
     */
    public static void wave(FireMesh.Sink sink, double x, double y, double z, double dx, double dz, double width, double age, double fade,
                            double spread, int seed) {
        if (fade <= 0.01) {
            return;
        }
        double q = Math.max(0.35, FireMesh.quality);
        int across = Math.max(10, (int) Math.round(ACROSS * q));
        int up = Math.max(4, (int) Math.round(UP * q));
        // born out of the blade: its span opens over its first ticks; broken: it spreads wider and thins
        double open = 0.55 + 0.45 * clamp(age / 2.5);
        double half = width * 0.5 * open * (1.0 + 0.35 * spread);
        double thin = 1.0 - 0.55 * spread;
        // its smear behind it first (drawn far to near by the game anyway), fading back; then its body, its rim line, its white edge
        for (int echo = SMEAR; echo >= 1; echo--) {
            double back = echo * 0.42 + 0.15 * spread;
            double k = 1.0 - echo / (SMEAR + 1.0);
            shell(sink, x - dx * back, y, z - dz * back, dx, dz, half * (1.0 - 0.035 * echo), (1.0 - 0.07 * echo) * thin,
                fade * 0.42 * k * k, age, seed + echo, across, up, PINK, RIM);
        }
        shell(sink, x, y, z, dx, dz, half, thin, fade * 0.6, age, seed, across, up, GLOW, PINK);
        rim(sink, x, y, z, dx, dz, half, thin, fade * 0.8, age, seed, across);
        shell(sink, x + dx * 0.08, y, z + dz * 0.08, dx, dz, half * 0.98, thin * 0.2, fade, age, seed, across, Math.max(2, up / 3),
            CORE, GLOW);
        wind(sink, x, y, z, dx, dz, half, thin, fade, age, seed);
        // lights running out along its edge from the middle to either tip, little souls swept along behind it, and where it breaks, all of it thrown out
        for (int side = -1; side <= 1; side += 2) {
            point(x, y, z, dx, dz, half, thin, 0.0, 0.0, age, seed, A);
            point(x, y, z, dx, dz, half, thin, side * 0.95, 0.0, age, seed, B);
            SoulMotes.along(sink, A[0], A[1], A[2], B[0], B[1], B[2], 0.45, 0.07, SoulMotes.SOUL, SoulMotes.ROSE, 18, age, fade, seed + 430 + side);
        }
        for (int k = 0; k < 5; k++) {
            double s = -0.8 + 1.6 * (k + 0.5) / 5.0;
            double back = 1.0 + 2.6 * FireMesh.rand(seed + 431, k) + 0.6 * Math.sin(age * 0.3 + k);
            point(x, y, z, dx, dz, half, thin, s, 0.5 * Math.sin(age * 0.35 + k * 1.9), age, seed, A);
            SoulMotes.soul(sink, A[0] - dx * back, A[1], A[2] - dz * back, dx, 0.15 * Math.cos(age * 0.35 + k * 1.9), dz, 0.16 + 0.08 * FireMesh.rand(seed + 432, k), 0.9 * fade * open, age,
                seed + 440 + k);
        }
        if (spread > 0.0) {
            SoulMotes.burst(sink, x, y, z, half * 0.8, spread * 8.0, 8.0, SoulMotes.SOUL, SoulMotes.ROSE, 44, seed + 433);
        }
    }

    /** Where on it ({@code s} -1 to 1 tip to tip, {@code v} -1 to 1 bottom to top, scaled {@code tall}) a point is, into {@code out}. */
    static void point(double x, double y, double z, double dx, double dz, double half, double tall, double s, double v, double age, int seed,
                      double[] out) {
        double sx = -dz;
        double sz = dx;
        // swept back to its tips, bowed back to its top and bottom, shimmering a little as it flies
        double h = IkokuRules.tall(s) * 0.5 * tall * (1.0 + 0.04 * Math.sin(age * 1.9 + seed));
        double back = IkokuRules.bow(s) * half / (IkokuRules.WIDTH * 0.5) + 0.3 * h * v * v;
        out[0] = x + sx * s * half - dx * back;
        out[1] = y + h * v;
        out[2] = z + sz * s * half - dz * back;
    }

    /** One layer of it: from {@code inner}'s colour at its middle to {@code outer}'s at its rims, {@code alpha} at its middle. */
    static void shell(FireMesh.Sink sink, double x, double y, double z, double dx, double dz, double half, double tall, double alpha,
                      double age, int seed, int across, int up, int inner, int outer) {
        for (int i = 0; i < across; i++) {
            double s0 = -1.0 + 2.0 * i / across;
            double s1 = -1.0 + 2.0 * (i + 1) / across;
            for (int j = 0; j < up; j++) {
                double v0 = -1.0 + 2.0 * j / up;
                double v1 = -1.0 + 2.0 * (j + 1) / up;
                point(x, y, z, dx, dz, half, tall, s0, v0, age, seed, A);
                point(x, y, z, dx, dz, half, tall, s1, v0, age, seed, B);
                point(x, y, z, dx, dz, half, tall, s1, v1, age, seed, C);
                point(x, y, z, dx, dz, half, tall, s0, v1, age, seed, D);
                FireMesh.quad(sink, A[0], A[1], A[2], colour(s0, v0, alpha, inner, outer), B[0], B[1], B[2], colour(s1, v0, alpha, inner, outer),
                    C[0], C[1], C[2], colour(s1, v1, alpha, inner, outer), D[0], D[1], D[2], colour(s0, v1, alpha, inner, outer));
            }
        }
    }

    /** Its colour at ({@code s}, {@code v}): {@code inner} in the middle to {@code outer} at the rims, fading out at the very tips. */
    static int colour(double s, double v, double alpha, int inner, int outer) {
        double edge = clamp(Math.max(Math.abs(s) * 0.85, Math.abs(v)));
        double tip = 1.0 - clamp((Math.abs(s) - 0.82) / 0.18);
        double a = alpha * (1.0 - 0.45 * edge * edge) * (0.25 + 0.75 * tip);
        return FireMesh.argb(a, mix(inner, outer, edge * edge));
    }

    /** The thin dark line drawn round its top and bottom edges: its shape. */
    static void rim(FireMesh.Sink sink, double x, double y, double z, double dx, double dz, double half, double tall, double alpha, double age,
                    int seed, int across) {
        for (int side = -1; side <= 1; side += 2) {
            for (int i = 0; i < across; i++) {
                double s0 = -1.0 + 2.0 * i / across;
                double s1 = -1.0 + 2.0 * (i + 1) / across;
                point(x, y, z, dx, dz, half, tall, s0, side * 0.93, age, seed, A);
                point(x, y, z, dx, dz, half, tall, s1, side * 0.93, age, seed, B);
                point(x, y, z, dx, dz, half, tall, s1, side * 1.04, age, seed, C);
                point(x, y, z, dx, dz, half, tall, s0, side * 1.04, age, seed, D);
                int c0 = FireMesh.argb(alpha * (1.0 - clamp((Math.abs(s0) - 0.8) / 0.2)), LINE);
                int c1 = FireMesh.argb(alpha * (1.0 - clamp((Math.abs(s1) - 0.8) / 0.2)), LINE);
                FireMesh.quad(sink, A[0], A[1], A[2], c0, B[0], B[1], B[2], c1, C[0], C[1], C[2], c1, D[0], D[1], D[2], c0);
            }
        }
    }

    /** White wind streaming back off it: thin streaks from its face, longer from its middle, flickering. */
    static void wind(FireMesh.Sink sink, double x, double y, double z, double dx, double dz, double half, double tall, double fade, double age,
                     int seed) {
        int streaks = Math.max(6, (int) Math.round(16 * Math.max(0.35, FireMesh.quality)));
        int frame = (int) (age * 2.0);
        for (int k = 0; k < streaks; k++) {
            double s = -0.9 + 1.8 * FireMesh.rand(seed + frame, 40 + k);
            double v = -0.8 + 1.6 * FireMesh.rand(seed + frame, 90 + k);
            double length = (1.6 + 2.6 * FireMesh.rand(seed, 140 + k)) * (1.0 - 0.5 * Math.abs(s));
            point(x, y, z, dx, dz, half, tall, s, v, age, seed, A);
            double t = 0.035 + 0.03 * FireMesh.rand(seed, 190 + k);
            double a = fade * (0.35 + 0.4 * FireMesh.rand(seed + frame, 240 + k));
            FireMesh.quad(sink, A[0], A[1] - t, A[2], FireMesh.argb(a, WIND), A[0], A[1] + t, A[2], FireMesh.argb(a, WIND),
                A[0] - dx * length, A[1] + t * 0.3, A[2] - dz * length, FireMesh.argb(0.0, WIND),
                A[0] - dx * length, A[1] - t * 0.3, A[2] - dz * length, FireMesh.argb(0.0, WIND));
        }
    }

    static int mix(int a, int b, double u) {
        u = clamp(u);
        int r = (int) Math.round(((a >> 16) & 255) * (1.0 - u) + ((b >> 16) & 255) * u);
        int g = (int) Math.round(((a >> 8) & 255) * (1.0 - u) + ((b >> 8) & 255) * u);
        int bl = (int) Math.round((a & 255) * (1.0 - u) + (b & 255) * u);
        return r << 16 | g << 8 | bl;
    }
}
