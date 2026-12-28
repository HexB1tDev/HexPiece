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
package com.hexhaki.piece.clash;

import com.hexhaki.piece.dragon.FireMesh;

/**
 * The stones two mighty wills tear out of the ground while they contest each other ({@code server/ConquerorClash}): one after another they
 * come loose round the foot of the bubble, rise beside it, heavy and trembling, and circle it slowly; when it bursts they are flung out and
 * fall. How many there are, how big and how high they rise is the clash's might ({@link ClashMight}); two weak wills lift none. In the
 * ground's own colours. Pure: {@code client/haki/ConquerorClashFx} looks the ground up and {@code client/fx/ClashFx} draws them.
 */
public final class WillStones {
    /** The wills must be at least this mighty to tear anything loose. */
    public static final double LEAST = 0.25;
    /** The first stone comes loose this long after the wills met (ticks), the last this much later. */
    static final double FIRST = 10.0;
    static final double SPREAD = 75.0;
    /** How long the flung stones are drawn (ticks). */
    public static final double FLUNG = 34.0;
    public static final int MOST = 64;

    private WillStones() {
    }

    /** None right beside a filmed scene's camera (at the origin), where one would fill the picture. */
    private static double beside(double x, double y, double z) {
        double u = Math.max(0.0, Math.min(1.0, (Math.sqrt(x * x + y * y + z * z) - 3.0) / 3.0));
        return u * u * (3.0 - 2.0 * u);
    }

    /** How many stones a clash of {@code might} lifts. */
    public static int count(double might) {
        return might < LEAST ? 0 : Math.min(MOST, 12 + (int) Math.round(36.0 * might));
    }

    /**
     * Where stone {@code k} lies before it rises, as a gura/QuakeArt slab is asked for: {angle, distance, 0, 0}. {@code GuraFx.lie} looks up
     * the ground there.
     */
    public static double[] place(int seed, int k, double radius) {
        return new double[] {k * 2.399963 + 0.5 * FireMesh.rand(seed, 400 + k), radius * (0.72 + 0.4 * FireMesh.rand(seed, 450 + k)), 0.0, 0.0};
    }

    /**
     * Stone {@code k} at {@code age} ticks into the clash, {@code burst} ticks after the bubble burst (below 0: not yet), into {@code out}: its
     * place off the bubble's foot (its height off the ground it came from), its size and its turn; false while it still lies in the ground.
     */
    public static boolean stone(int k, int seed, double radius, double might, double age, double burst, double[] out) {
        double loose = FIRST + SPREAD * Math.pow(FireMesh.rand(seed, 500 + k), 1.3);
        double held = burst < 0.0 ? age : age - burst;
        double t = held - loose;
        if (t <= 0.0) {
            return false;
        }
        double[] p = place(seed, k, radius);
        double high = 0.7 + (1.2 + 3.4 * might) * FireMesh.rand(seed, 550 + k);
        double up = 1.0 - Math.exp(-t / 26.0);
        double size = (0.2 + 0.42 * FireMesh.rand(seed, 600 + k) * FireMesh.rand(seed, 610 + k)) * (0.8 + 0.75 * might);
        double turn = (0.006 + 0.007 * FireMesh.rand(seed, 650 + k)) * (1.0 + 0.6 * might);
        // it circles only once it is off the ground, faster as it rises
        double a = p[0] + turn * 26.0 * (t / 26.0 - up);
        double d = p[1];
        double y = high * up + 0.12 * up * Math.sin(held * 0.11 + k) - size * 0.4 * (1.0 - up);
        double x = Math.cos(a) * d + 0.03 * up * Math.sin(held * 2.3 + k * 1.7);
        double z = Math.sin(a) * d + 0.03 * up * Math.cos(held * 2.7 + k * 2.1);
        double spin = 0.035 * t * (0.5 + FireMesh.rand(seed, 700 + k));
        if (burst >= 0.0) {
            // flung out of the burst, over and down again; it goes by shrinking once it lies
            double speed = (0.5 + 0.5 * FireMesh.rand(seed, 750 + k)) * (0.8 + 0.5 * might);
            double out0 = speed * (1.0 - Math.pow(0.93, burst)) / 0.07;
            x += Math.cos(a) * out0;
            z += Math.sin(a) * out0;
            y = Math.max(size * 0.25, y + (0.22 + 0.3 * FireMesh.rand(seed, 760 + k)) * burst - 0.04 * burst * burst);
            spin += 0.3 * burst * (y > size * 0.3 ? 1.0 : 0.4);
            size *= Math.max(0.0, Math.min(1.0, (FLUNG - burst) / 9.0));
        }
        out[0] = x;
        out[1] = y;
        out[2] = z;
        out[3] = size;
        out[4] = spin;
        return size > 0.02;
    }

    /**
     * All of them round ({@code x}, {@code y}, {@code z}), the ground under the bubble's middle; {@code heights}, {@code ground}: how the ground
     * lies where each comes from and its colours, two a stone (null: level, plain stone; not a number: none there).
     */
    public static void draw(FireMesh.Sink sink, double x, double y, double z, double radius, double might, double age, double burst, int seed,
                            double[] heights, int[] ground) {
        draw(sink, x, y, z, radius, might, age, burst, seed, heights, ground, Double.NaN);
    }

    /**
     * The same for a scene filmed at the bubble's middle, {@code middle} blocks over its foot (the camera at the origin): no stone passes
     * between the camera and the two of them, nor close by the camera; one that would is small until it is out of the way again.
     */
    public static void draw(FireMesh.Sink sink, double x, double y, double z, double radius, double might, double age, double burst, int seed,
                            double[] heights, int[] ground, double middle) {
        if (burst > FLUNG) {
            return;
        }
        double[] at = new double[5];
        int n = count(might);
        for (int k = 0; k < n; k++) {
            double h = heights == null ? 0.0 : k < heights.length ? heights[k] : Double.NaN;
            if (Double.isNaN(h) || !stone(k, seed, radius, might, age, burst, at)) {
                continue;
            }
            double size = at[3] * (Double.isNaN(middle) ? 1.0 : clear(x + at[0], y + h + at[1], z + at[2], x, y + middle, z) * beside(x + at[0], y + h + at[1], z + at[2]));
            if (size < 0.02) {
                continue;
            }
            int rgb = ground == null || ground.length == 0 ? 0x7A7064 : ground[(k * 2 + (k & 1)) % ground.length] & 0xFFFFFF;
            FireMesh.shard(sink, x + at[0], y + h + at[1], z + at[2], size * 1.5, at[4], seed + k * 3, rgb, 1.0);
        }
    }

    /** How much of a stone at ({@code sx}, ...) shows (0 to 1) to a camera at the origin looking at ({@code x}, ...): none in its way. */
    static double clear(double sx, double sy, double sz, double x, double y, double z) {
        double far = Math.sqrt(x * x + y * y + z * z);
        if (far < 1.0E-6) {
            return 1.0;
        }
        double along = (sx * x + sy * y + sz * z) / far;
        if (along > far) {
            return 1.0; // behind them
        }
        double off = Math.sqrt(Math.max(0.0, sx * sx + sy * sy + sz * sz - along * along));
        double wide = 0.7 + 0.42 * Math.max(0.0, along);
        double t = Math.max(0.0, Math.min(1.0, (off - wide) / 0.9));
        return t * t * (3.0 - 2.0 * t);
    }
}
