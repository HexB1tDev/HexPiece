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
package com.hexhaki.piece.fleet;

import com.hexhaki.piece.dragon.FireMesh;

/**
 * 5.4.3: the crate spear as a 3D mesh (as the fruits' meshes are made: FireMesh quads, faceted and lit), drawn on its line by
 * client/fleet/CrateHookRenderer, pure. A harpoon {@link #LENGTH} long: a flattened iron leaf of a point, two barbs swept back from its
 * foot, an iron socket, a round ash shaft, the hemp lashing its line is tied at ({@link #TIED} back from the point) and an iron butt cap.
 * Built about its point (the origin) along its flight's yaw and pitch (an arrow's: forward is (sin yaw cos pitch, sin pitch, cos yaw
 * cos pitch)), so the caller draws it with no turn of its own; shaded by a fixed sun on each face and by the world's light where it is.
 */
public final class SpearArt {
    /** Point to butt (blocks), and where its line is tied, back from the point. */
    public static final double LENGTH = 1.6;
    public static final double TIED = 1.32;
    /** Its parts along it (back from the point, blocks) and their half widths. */
    static final double HEAD = 0.27;
    static final double HEAD_WIDE = 0.06;
    static final double HEAD_THIN = 0.022;
    static final double BARB_FROM = 0.15;
    static final double BARB_TO = 0.36;
    static final double BARB_OUT = 0.125;
    static final double SOCKET = 0.43;
    static final double SOCKET_HALF = 0.038;
    static final double SHAFT_HALF = 0.03;
    static final double LASH_FROM = 1.2;
    static final double LASH_TO = 1.42;
    static final double LASH_HALF = 0.04;
    static final double CAP = 0.05;
    static final int AROUND = 8;
    /** Its colours: the head's iron, the barbs' and socket's darker iron, ash light and dark, hemp light and dark. */
    static final int IRON = 0xC3C9D0;
    static final int IRON_DARK = 0x6E747C;
    static final int ASH = 0xC99B5E;
    static final int ASH_DARK = 0x9C733F;
    static final int HEMP = 0xB2905E;
    static final int HEMP_DARK = 0x86683E;
    /** The sun its faces are shaded by (unit), and how dark a face turned from it goes. */
    static final double[] SUN = norm(0.35, 0.85, 0.4);
    static final double SHADOW = 0.55;

    private SpearArt() {
    }

    /** Its forward (point-ward) unit vector at yaw and pitch (degrees, as an arrow's). */
    public static double[] forward(double yaw, double pitch) {
        double t = Math.toRadians(yaw);
        double r = Math.toRadians(pitch);
        return new double[] {Math.sin(t) * Math.cos(r), Math.sin(r), Math.cos(t) * Math.cos(r)};
    }

    /** Where its line is tied, from its point (blocks). */
    public static double[] tie(double yaw, double pitch) {
        double[] f = forward(yaw, pitch);
        return new double[] {-f[0] * TIED, -f[1] * TIED, -f[2] * TIED};
    }

    /**
     * The spear about its point at yaw and pitch, into {@code sink}, lit by {@code light} (0 to 1: the world's light where it is) and
     * faded by {@code alpha}.
     */
    public static void spear(FireMesh.Sink sink, double yaw, double pitch, double light, double alpha) {
        double[] f = forward(yaw, pitch);
        double[] b = new double[6];
        FireMesh.basis(f[0], f[1], f[2], b);
        // its blade's flat lies across its flight (side = b[0..2]: level), its edges up and down (b[3..5])
        double[] s = {b[0], b[1], b[2]};
        double[] u = {b[3], b[4], b[5]};
        Mesh m = new Mesh(sink, f, s, u, light, alpha);
        // the point: a flattened leaf, its tip at the origin, widest at its foot
        m.leaf(0.0, HEAD, HEAD_WIDE, HEAD_THIN, IRON);
        // the barbs, swept back from the head's foot on either edge
        m.barb(1.0, IRON_DARK);
        m.barb(-1.0, IRON_DARK);
        // the socket
        m.tube(HEAD - 0.02, SOCKET, SOCKET_HALF * 0.85, SOCKET_HALF, IRON_DARK, IRON_DARK, 1);
        // the shaft, ash darkening toward the butt
        m.tube(SOCKET, LASH_FROM, SHAFT_HALF, SHAFT_HALF, ASH, FireMesh.mix(ASH, ASH_DARK, 0.6), 6);
        // the hemp lashing its line is tied at, in turns light and dark
        int turns = 6;
        for (int k = 0; k < turns; k++) {
            double a = LASH_FROM + (LASH_TO - LASH_FROM) * k / turns;
            double c = LASH_FROM + (LASH_TO - LASH_FROM) * (k + 1) / turns;
            int col = k % 2 == 0 ? HEMP : HEMP_DARK;
            m.tube(a, c, LASH_HALF, LASH_HALF, col, col, 1);
        }
        m.tube(LASH_TO, LENGTH - CAP, SHAFT_HALF, SHAFT_HALF, ASH_DARK, ASH_DARK, 1);
        // the butt cap
        m.tube(LENGTH - CAP, LENGTH, SHAFT_HALF * 1.2, SHAFT_HALF * 1.05, IRON_DARK, IRON_DARK, 1);
        m.disc(LENGTH, SHAFT_HALF * 1.05, IRON_DARK);
    }

    /** A colour shaded by its face's turn to the sun and the world's light. */
    static int lit(int rgb, double nx, double ny, double nz, double light) {
        double sun = Math.abs(nx * SUN[0] + ny * SUN[1] + nz * SUN[2]);
        double shade = (SHADOW + (1.0 - SHADOW) * sun) * Math.max(0.2, Math.min(1.0, light));
        int r = (int) Math.round(((rgb >> 16) & 255) * shade);
        int g = (int) Math.round(((rgb >> 8) & 255) * shade);
        int bl = (int) Math.round((rgb & 255) * shade);
        return r << 16 | g << 8 | bl;
    }

    static double[] norm(double x, double y, double z) {
        double l = Math.sqrt(x * x + y * y + z * z);
        return new double[] {x / l, y / l, z / l};
    }

    /** Its parts laid along its flight: a point {@code d} back from the tip, {@code a} across and {@code c} up. */
    static final class Mesh {
        final FireMesh.Sink sink;
        final double[] f;
        final double[] s;
        final double[] u;
        final double light;
        final double alpha;
        final double[] q = new double[12];
        final int[] c = new int[4];

        Mesh(FireMesh.Sink sink, double[] f, double[] s, double[] u, double light, double alpha) {
            this.sink = sink;
            this.f = f;
            this.s = s;
            this.u = u;
            this.light = light;
            this.alpha = alpha;
        }

        void at(double d, double a, double c, double[] out, int i) {
            out[i] = -this.f[0] * d + this.s[0] * a + this.u[0] * c;
            out[i + 1] = -this.f[1] * d + this.s[1] * a + this.u[1] * c;
            out[i + 2] = -this.f[2] * d + this.s[2] * a + this.u[2] * c;
        }

        /** One flat face (its corners in turn), shaded by its own normal. */
        void face(double[][] p, int rgb) {
            double ax = p[1][0] - p[0][0];
            double ay = p[1][1] - p[0][1];
            double az = p[1][2] - p[0][2];
            double bx = p[2][0] - p[0][0];
            double by = p[2][1] - p[0][1];
            double bz = p[2][2] - p[0][2];
            double nx = ay * bz - az * by;
            double ny = az * bx - ax * bz;
            double nz = ax * by - ay * bx;
            double nl = Math.max(1.0E-12, Math.sqrt(nx * nx + ny * ny + nz * nz));
            int col = FireMesh.argb(this.alpha, lit(rgb, nx / nl, ny / nl, nz / nl, this.light));
            for (int k = 0; k < 4; k++) {
                double[] v = p[Math.min(k, p.length - 1)];
                this.q[k * 3] = v[0];
                this.q[k * 3 + 1] = v[1];
                this.q[k * 3 + 2] = v[2];
                this.c[k] = col;
            }
            this.sink.quad(this.q, this.c);
        }

        double[] p(double d, double a, double c) {
            double[] out = new double[3];
            this.at(d, a, c, out, 0);
            return out;
        }

        /** A leaf from its tip (d0) to its foot (d1): a diamond across, wide by {@code wide}, thin by {@code thin}, a short neck. */
        void leaf(double d0, double d1, double wide, double thin, int rgb) {
            double mid = d0 + (d1 - d0) * 0.7;
            double[] tip = this.p(d0, 0.0, 0.0);
            double[][] ring = {this.p(mid, wide, 0.0), this.p(mid, 0.0, thin), this.p(mid, -wide, 0.0), this.p(mid, 0.0, -thin)};
            double[][] foot = {this.p(d1, wide * 0.45, 0.0), this.p(d1, 0.0, thin * 0.9), this.p(d1, -wide * 0.45, 0.0), this.p(d1, 0.0, -thin * 0.9)};
            for (int k = 0; k < 4; k++) {
                int n = (k + 1) % 4;
                this.face(new double[][] {tip, ring[n], ring[k]}, rgb);
                this.face(new double[][] {ring[k], ring[n], foot[n], foot[k]}, FireMesh.mix(rgb, IRON_DARK, 0.25));
            }
        }

        /** A barb on the edge {@code side} (+1, -1): from the head's foot, swept back and out to a point. */
        void barb(double side, int rgb) {
            double t = HEAD_THIN * 0.7;
            double[] root0 = this.p(BARB_FROM, side * HEAD_WIDE * 0.5, 0.0);
            double[] root1 = this.p(BARB_FROM + 0.09, side * SOCKET_HALF, 0.0);
            double[] tip = this.p(BARB_TO, side * BARB_OUT, 0.0);
            double[] up0 = this.p(BARB_FROM + 0.03, side * HEAD_WIDE * 0.5, t);
            double[] dn0 = this.p(BARB_FROM + 0.03, side * HEAD_WIDE * 0.5, -t);
            this.face(new double[][] {root0, up0, tip}, rgb);
            this.face(new double[][] {root0, tip, dn0}, rgb);
            this.face(new double[][] {up0, root1, tip}, FireMesh.mix(rgb, 0x000000, 0.15));
            this.face(new double[][] {dn0, tip, root1}, FireMesh.mix(rgb, 0x000000, 0.15));
        }

        /** A round length from d0 to d1, its half width h0 to h1, its colour c0 to c1, in {@code steps} lengths. */
        void tube(double d0, double d1, double h0, double h1, int c0, int c1, int steps) {
            for (int j = 0; j < steps; j++) {
                double ta = j / (double) steps;
                double tb = (j + 1) / (double) steps;
                double da = d0 + (d1 - d0) * ta;
                double db = d0 + (d1 - d0) * tb;
                double ha = h0 + (h1 - h0) * ta;
                double hb = h0 + (h1 - h0) * tb;
                int col = FireMesh.mix(c0, c1, (ta + tb) * 0.5);
                for (int i = 0; i < AROUND; i++) {
                    double a0 = (i + 0.5) * Math.PI * 2.0 / AROUND;
                    double a1 = (i + 1.5) * Math.PI * 2.0 / AROUND;
                    this.face(new double[][] {this.p(da, Math.cos(a0) * ha, Math.sin(a0) * ha), this.p(da, Math.cos(a1) * ha, Math.sin(a1) * ha),
                        this.p(db, Math.cos(a1) * hb, Math.sin(a1) * hb), this.p(db, Math.cos(a0) * hb, Math.sin(a0) * hb)}, col);
                }
            }
        }

        /** Its end, a flat disc at {@code d}. */
        void disc(double d, double h, int rgb) {
            double[] centre = this.p(d, 0.0, 0.0);
            for (int i = 0; i < AROUND; i++) {
                double a0 = (i + 0.5) * Math.PI * 2.0 / AROUND;
                double a1 = (i + 1.5) * Math.PI * 2.0 / AROUND;
                this.face(new double[][] {centre, this.p(d, Math.cos(a1) * h, Math.sin(a1) * h), this.p(d, Math.cos(a0) * h, Math.sin(a0) * h)}, rgb);
            }
        }
    }
}
