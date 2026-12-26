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

/**
 * Where SandArt's sand is put: its right/up/forward frame turned to (dx, dz), tipped up by dy, placed at (x, y, z) (camera-relative).
 * A move that lies on the ground has its sand laid on the floor ({@link #EXACT}: each corner on the floor under it, the cracks, the
 * fissure, the sweep and the pit following every step and slope; {@link #ALONG}: on the eased line of the floor down the path, the
 * cut's tall blade riding the ground without kinks). The caster's own sand clears near the camera ({@link #clear}): they see through it,
 * everyone else sees it all. Pure: the client's renderer and the previews share it.
 */
public final class SandFrame implements SandArt.Sink {
    /** Laid as it is drawn. */
    public static final int NONE = 0;
    /** Each corner on the floor under it, at its own height over it. */
    public static final int EXACT = 1;
    /** Each corner on the eased height of {@link #path} where it lies down the path. */
    public static final int ALONG = 2;

    /** A quad's four corners (camera-relative) and colours, in order. */
    @FunctionalInterface
    public interface Out {
        void quad(double[] xyz, int[] argb);
    }

    /** The floor under a world point near height y, or NaN. */
    @FunctionalInterface
    public interface Floor {
        double at(double x, double y, double z);
    }

    private final Out out;
    private final double[] xyz = new double[12];
    private final int[] argb = new int[4];
    public double x;
    public double y;
    public double z;
    public double dx;
    public double dz = 1;
    public double dy;
    public double flat = 1;
    /** Where the camera is (world): draped corners are found in the world, then put back relative to it. */
    public double camX;
    public double camY;
    public double camZ;
    public int ground = NONE;
    /** The path the move runs down (for {@link #ALONG}, and the height {@link #EXACT} looks for the floor near), or null. */
    public SandFloor.Path path;
    /** With no path: the height (world) the floor is looked for near. */
    public double base;
    public Floor floor;
    /** Above 0: corners nearer the camera than this many blocks fade out (fully gone at a third of it). */
    public double clear;

    public SandFrame(Out out) {
        this.out = out;
    }

    @Override
    public void quad(double[] v, int a, int b, int c, int d) {
        this.argb[0] = a;
        this.argb[1] = b;
        this.argb[2] = c;
        this.argb[3] = d;
        for (int i = 0; i < 12; i += 3) {
            double along = v[i + 2] * this.flat - v[i + 1] * this.dy;
            double px = this.x - v[i] * this.dz + along * this.dx;
            double py = this.y + v[i + 1] * this.flat + v[i + 2] * this.dy;
            double pz = this.z + v[i] * this.dx + along * this.dz;
            if (this.ground != NONE) {
                double wx = px + this.camX;
                double wz = pz + this.camZ;
                double near = this.path != null ? this.path.height(this.path.along(wx, wz)) : this.base;
                if (this.ground == ALONG) {
                    py = near - this.camY + v[i + 1];
                } else {
                    double under = this.floor == null ? Double.NaN : this.floor.at(wx, near + 0.25, wz);
                    py = (Double.isNaN(under) ? near : under) - this.camY + v[i + 1];
                }
            }
            this.xyz[i] = px;
            this.xyz[i + 1] = py;
            this.xyz[i + 2] = pz;
            if (this.clear > 0) {
                double r = Math.sqrt(px * px + py * py + pz * pz);
                double k = Suna.ease((r - this.clear / 3) / (this.clear * 2 / 3));
                int colour = this.argb[i / 3];
                this.argb[i / 3] = (int) ((colour >>> 24) * k) << 24 | colour & 0xFFFFFF;
            }
        }
        this.out.quad(this.xyz, this.argb);
    }
}
