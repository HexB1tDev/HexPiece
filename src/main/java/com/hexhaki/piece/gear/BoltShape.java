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
package com.hexhaki.piece.gear;

import com.hexhaki.piece.dragon.FireMesh;
import java.util.Random;

/**
 * The game's own lightning, and the same made of rubber (pure). Every number of the bolt's shape is LightningBoltRenderer's: eight lengths
 * of sixteen blocks, the trunk stepping up to five blocks aside at each and two branches up to fifteen, four boxes one in another; its
 * random steps are the game's for the same seed. The game adds its light (0.45, 0.45, 0.5 at 0.3 a box) to what is behind; here the same
 * brightness against a storm's sky is reached by blending, as everywhere in this mod. {@link #bent}: drawn at one place, the trunk becomes two straight legs from
 * the sky to the hand and from the hand to the ground, the branches fading; {@link #sway}: it quivers.
 */
public final class BoltShape {
    /** The lengths, how high each is, the light's colour and how much of it each face of a box blends in. */
    static final int STEPS = 8;
    static final double STEP = 16.0;
    public static final double TALL = STEPS * STEP;
    public static final int COLOUR = 0xDDE0FF;
    public static final double ALPHA = 0.16;

    /** The trunk's and the two branches' places at every sixteen blocks from the ground up (x, z), NaN where a branch is not. */
    private final double[][] nodes = new double[3][(STEPS + 1) * 2];
    /** Where it is held (off its foot), how far it has straightened (0 to 1), how it quivers. */
    private double handX;
    private double handY = -1.0;
    private double handZ;
    private double straight;
    private double sway;
    private double phase;
    private double thin = 1.0;

    public BoltShape(long seed) {
        float[] xs = new float[STEPS];
        float[] zs = new float[STEPS];
        float x = 0.0F;
        float z = 0.0F;
        Random random = new Random(seed); // the game's own generator, step for step
        for (int i = STEPS - 1; i >= 0; i--) {
            xs[i] = x;
            zs[i] = z;
            x += random.nextInt(11) - 5;
            z += random.nextInt(11) - 5;
        }
        random = new Random(seed);
        for (int k = 0; k < 3; k++) {
            java.util.Arrays.fill(this.nodes[k], Double.NaN);
            int from = STEPS - 1 - k;
            int to = k > 0 ? from - 2 : 0;
            float a = xs[from] - x;
            float b = zs[from] - z;
            this.nodes[k][(from + 1) * 2] = a;
            this.nodes[k][(from + 1) * 2 + 1] = b;
            for (int i = from; i >= to; i--) {
                if (k == 0) {
                    a += random.nextInt(11) - 5;
                    b += random.nextInt(11) - 5;
                } else {
                    a += random.nextInt(31) - 15;
                    b += random.nextInt(31) - 15;
                }
                this.nodes[k][i * 2] = a;
                this.nodes[k][i * 2 + 1] = b;
            }
        }
    }

    /** The trunk's place {@code high} blocks up, as the game draws it. */
    public void middle(double high, double[] out) {
        double at = Math.max(0.0, Math.min(STEPS - 1.0E-6, high / STEP));
        int i = (int) at;
        double u = at - i;
        out[0] = this.nodes[0][i * 2] + (this.nodes[0][i * 2 + 2] - this.nodes[0][i * 2]) * u;
        out[1] = this.nodes[0][i * 2 + 1] + (this.nodes[0][i * 2 + 3] - this.nodes[0][i * 2 + 1]) * u;
    }

    /** Held at ({@code x}, {@code y}, {@code z}) off its foot, {@code straight} of the way (0 the game's own bolt, 1 two straight legs). */
    public BoltShape bent(double x, double y, double z, double straight) {
        this.handX = x;
        this.handY = y;
        this.handZ = z;
        this.straight = Math.max(0.0, Math.min(1.0, straight));
        this.thin = 1.0 - 0.55 * this.straight;
        return this;
    }

    /** It quivers by {@code sway} blocks, at {@code phase}. */
    public BoltShape sway(double sway, double phase) {
        this.sway = sway;
        this.phase = phase;
        return this;
    }

    /** Branch {@code k}'s place at {@code high} (x, z off the foot), as it is held and quivering now. */
    public void place(int k, double high, double[] out) {
        double at = Math.max(0.0, Math.min(STEPS - 1.0E-6, high / STEP));
        int i = (int) at;
        double u = at - i;
        double x = this.nodes[k][i * 2] + (this.nodes[k][i * 2 + 2] - this.nodes[k][i * 2]) * u;
        double z = this.nodes[k][i * 2 + 1] + (this.nodes[k][i * 2 + 3] - this.nodes[k][i * 2 + 1]) * u;
        if (this.straight > 0.0) {
            // from the ground to the hand, and from the hand to as far over it, in the clouds, where it is straight up again
            double v = high <= this.handY ? high / this.handY : Math.max(0.0, 2.0 - high / this.handY);
            double lx = this.handX * v;
            double lz = this.handZ * v;
            x += (lx - x) * this.straight;
            z += (lz - z) * this.straight;
            if (k == 0) {
                // not straight yet, it is drawn along all the same: whatever its shape, it goes through the hands that hold it
                middle(this.handY, this.HELD);
                x += (this.handX - this.HELD[0]) * (1.0 - this.straight) * v;
                z += (this.handZ - this.HELD[1]) * (1.0 - this.straight) * v;
            }
        }
        if (this.sway > 0.0) {
            // still at its foot, at its top, and where it is held
            double still = Math.min(1.0, high / 6.0) * Math.min(1.0, (TALL - high) / 20.0);
            if (this.straight > 0.0) {
                still *= Math.min(1.0, Math.abs(high - this.handY) / 6.0);
            }
            x += this.sway * still * Math.sin(high * 0.42 + this.phase);
            z += this.sway * still * Math.cos(high * 0.37 - this.phase * 1.13);
        }
        out[0] = x;
        out[1] = z;
    }

    private final double[] HELD = new double[2];
    private final double[] A = new double[2];
    private final double[] B = new double[2];

    /** The bolt, its foot at ({@code x}, {@code y}, {@code z}) (eye-relative), {@code alpha} of the game's own strength. */
    public void draw(FireMesh.Sink sink, double x, double y, double z, double alpha) {
        draw(sink, x, y, z, 1.0, 0.0, 1.0, 0.0, alpha);
    }

    /**
     * The same {@code scale} times its size, standing along ({@code ux}, {@code uy}, {@code uz}) (unit) instead of straight up: only
     * lightning thrown about by a blast does.
     */
    public void draw(FireMesh.Sink sink, double x, double y, double z, double scale, double ux, double uy, double uz, double alpha) {
        if (alpha < 0.01) {
            return;
        }
        double ax = 1.0;
        double ay = 0.0;
        double az = 0.0;
        double bx = 0.0;
        double by = 0.0;
        double bz = 1.0;
        if (ux != 0.0 || uz != 0.0 || uy < 0.0) {
            double[] basis = new double[6];
            FireMesh.basis(ux, uy, uz, basis);
            ax = basis[0];
            ay = basis[1];
            az = basis[2];
            bx = basis[3];
            by = basis[4];
            bz = basis[5];
        }
        boolean rubber = this.straight > 0.0 || this.sway > 0.0;
        int cut = rubber ? 6 : 1;
        // held, its corners are where the hand is and where it is straight up again
        double[] at = new double[STEPS * cut + 3];
        for (int k = 0; k <= STEPS * cut; k++) {
            at[k] = k * STEP / cut;
        }
        int many = STEPS * cut + 1;
        if (this.straight > 0.0) {
            at[many++] = this.handY;
            at[many++] = this.handY * 2.0;
            java.util.Arrays.sort(at, 0, many);
        }
        for (int k = 0; k < 3; k++) {
            double strength = alpha * (k == 0 ? 1.0 : 1.0 - this.straight);
            if (strength < 0.02) {
                continue;
            }
            int from = STEPS - 1 - k;
            int to = k > 0 ? from - 2 : 0;
            for (int i = many - 2; i >= 0; i--) {
                double low = at[i];
                double high = at[i + 1];
                if (low < to * STEP - 1.0E-6 || high > (from + 1) * STEP + 1.0E-6 || high - low < 1.0E-6) {
                    continue;
                }
                place(k, low + 1.0E-7, this.A);
                place(k, high - 1.0E-7, this.B);
                for (int j = 0; j < 4; j++) {
                    // stretched, it is white at its heart and blue at its skin
                    double hot = this.straight * (1.0 - j / 3.0);
                    int rgb = FireMesh.mix(FireMesh.mix(COLOUR, 0x9FD4FF, this.straight * j / 3.0), 0xFFFFFF, hot);
                    int argb = FireMesh.argb(Math.min(0.62, ALPHA * strength * (1.0 + 1.6 * hot)), rgb);
                    double wide = 0.1 + j * 0.2;
                    double wl = wide * (k == 0 ? (low / STEP - 1.0) * 0.1 + 1.0 : 1.0) * this.thin;
                    double wh = wide * (k == 0 ? (high / STEP - 1.0) * 0.1 + 1.0 : 1.0) * this.thin;
                    side(sink, x, y, z, scale, ux, uy, uz, ax, ay, az, bx, by, bz, low, high, wl, wh, false, false, true, false, argb);
                    side(sink, x, y, z, scale, ux, uy, uz, ax, ay, az, bx, by, bz, low, high, wl, wh, true, false, true, true, argb);
                    side(sink, x, y, z, scale, ux, uy, uz, ax, ay, az, bx, by, bz, low, high, wl, wh, true, true, false, true, argb);
                    side(sink, x, y, z, scale, ux, uy, uz, ax, ay, az, bx, by, bz, low, high, wl, wh, false, true, false, false, argb);
                }
            }
        }
    }

    private void side(FireMesh.Sink sink, double x, double y, double z, double s, double ux, double uy, double uz, double ax, double ay, double az,
                      double bx, double by, double bz, double low, double high, double wl, double wh, boolean p, boolean q, boolean r, boolean t,
                      int argb) {
        double x0 = (this.A[0] + (p ? wl : -wl)) * s;
        double z0 = (this.A[1] + (q ? wl : -wl)) * s;
        double x1 = (this.B[0] + (p ? wh : -wh)) * s;
        double z1 = (this.B[1] + (q ? wh : -wh)) * s;
        double x2 = (this.B[0] + (r ? wh : -wh)) * s;
        double z2 = (this.B[1] + (t ? wh : -wh)) * s;
        double x3 = (this.A[0] + (r ? wl : -wl)) * s;
        double z3 = (this.A[1] + (t ? wl : -wl)) * s;
        double l = low * s;
        double h = high * s;
        FireMesh.quad(sink, x + ax * x0 + bx * z0 + ux * l, y + ay * x0 + by * z0 + uy * l, z + az * x0 + bz * z0 + uz * l, argb,
            x + ax * x1 + bx * z1 + ux * h, y + ay * x1 + by * z1 + uy * h, z + az * x1 + bz * z1 + uz * h, argb,
            x + ax * x2 + bx * z2 + ux * h, y + ay * x2 + by * z2 + uy * h, z + az * x2 + bz * z2 + uz * h, argb,
            x + ax * x3 + bx * z3 + ux * l, y + ay * x3 + by * z3 + uy * l, z + az * x3 + bz * z3 + uz * l, argb);
    }
}
