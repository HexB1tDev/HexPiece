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
package com.hexhaki.piece.wanted;

import com.hexhaki.piece.dragon.FireMesh;

/**
 * 4.5.2: the wanted poster seagull, drawn (pure, previewed by tools/preview/GullShots): a herring gull in 3D as the house draws its
 * meshes (quads into a FireMesh.Sink, eye-centred, shaded by one light, alpha-blended): a lofted white body and head, a yellow beak with
 * its red spot, black eyes, a white tail fan, and two wings in two parts each (the arm and the hand, grey with black tips and a white
 * mirror), beating from the shoulder with the hand bending after; the poster hangs from its beak until it lets it go.
 */
public final class GullArt {
    private GullArt() {
    }

    /** How big it is drawn (1: about two blocks from tip to tip). */
    public static final double SCALE = 0.85;

    static final int WHITE = 0xF4F4F0;
    static final int BELLY = 0xE6E8EA;
    static final int GREY = 0xA3ACB5;
    static final int TIP = 0x1C1C20;
    static final int BEAK = 0xF2C22E;
    static final int SPOT = 0xD8362A;
    static final int EYE = 0x101010;
    static final int PAPER = 0xE8D7AE;
    static final int INK = 0x35261A;
    static final int PHOTO = 0xBFA77A;

    /** The light (from above, a little ahead and aside). */
    static final double[] LIGHT = normal(new double[] {0.3, 1.0, 0.2});

    /** A frame in the world (eye-centred): where it is, its forward, up and side axes. */
    static final class Frame {
        final double[] o;
        final double[] f;
        final double[] u;
        final double[] r;
        final double alpha;
        final FireMesh.Sink sink;

        Frame(FireMesh.Sink sink, double x, double y, double z, double heading, double bank, double alpha) {
            this.sink = sink;
            this.o = new double[] {x, y, z};
            this.f = new double[] {Math.cos(heading), 0.0, Math.sin(heading)};
            double[] up = {0.0, 1.0, 0.0};
            double[] side = {-Math.sin(heading), 0.0, Math.cos(heading)};
            double c = Math.cos(bank);
            double s = Math.sin(bank);
            this.u = new double[] {up[0] * c + side[0] * s, up[1] * c + side[1] * s, up[2] * c + side[2] * s};
            this.r = new double[] {side[0] * c - up[0] * s, side[1] * c - up[1] * s, side[2] * c - up[2] * s};
            this.alpha = alpha;
        }

        /** A point of the bird (x forward, y up, z to its side; before the scale) in the world. */
        double[] at(double lx, double ly, double lz) {
            double k = SCALE;
            return new double[] {this.o[0] + (this.f[0] * lx + this.u[0] * ly + this.r[0] * lz) * k,
                this.o[1] + (this.f[1] * lx + this.u[1] * ly + this.r[1] * lz) * k,
                this.o[2] + (this.f[2] * lx + this.u[2] * ly + this.r[2] * lz) * k};
        }

        void quad(double[] a, double[] b, double[] c, double[] d, int rgb) {
            double[] n = normal(cross(sub(b, a), sub(d, a)));
            double shade = 0.62 + 0.38 * Math.abs(n[0] * LIGHT[0] + n[1] * LIGHT[1] + n[2] * LIGHT[2]);
            int argb = (int) Math.round(255 * Math.max(0.0, Math.min(1.0, this.alpha))) << 24 | scale(rgb, shade);
            this.sink.quad(new double[] {a[0], a[1], a[2], b[0], b[1], b[2], c[0], c[1], c[2], d[0], d[1], d[2]},
                new int[] {argb, argb, argb, argb});
        }
    }

    /**
     * The gull at ({@code x}, {@code y}, {@code z}) from the eye, flying along {@code heading} (radians), banked {@code bank}, its wings at
     * {@code flap} (-1 down to 1 up), holding the poster or not, {@code alpha} solid.
     */
    public static void draw(FireMesh.Sink sink, double x, double y, double z, double heading, double bank, double flap, boolean poster,
                            double alpha) {
        if (alpha <= 0.01) {
            return;
        }
        Frame g = new Frame(sink, x, y, z, heading, bank, alpha);
        body(g);
        head(g);
        tail(g);
        wing(g, 1.0, flap);
        wing(g, -1.0, flap);
        if (poster) {
            poster(g);
        }
    }

    /** The body's cross sections: x, half width, half height, centre height (tail to beak). */
    static final double[][] LOFT = {
        {-0.46, 0.07, 0.04, 0.01}, {-0.22, 0.13, 0.12, 0.0}, {0.04, 0.15, 0.15, 0.0}, {0.22, 0.12, 0.13, 0.03},
        {0.32, 0.085, 0.09, 0.08}, {0.40, 0.09, 0.095, 0.13}, {0.50, 0.08, 0.085, 0.14}, {0.57, 0.04, 0.05, 0.135}};
    static final int SIDES = 8;

    static void body(Frame g) {
        for (int s = 0; s + 1 < LOFT.length; s++) {
            double[] a = LOFT[s];
            double[] b = LOFT[s + 1];
            for (int k = 0; k < SIDES; k++) {
                double t0 = Math.PI * 2 * k / SIDES;
                double t1 = Math.PI * 2 * (k + 1) / SIDES;
                // the underside a touch greyer
                int colour = Math.sin((t0 + t1) / 2) < -0.3 ? BELLY : WHITE;
                g.quad(ring(g, a, t0), ring(g, b, t0), ring(g, b, t1), ring(g, a, t1), colour);
            }
        }
    }

    static double[] ring(Frame g, double[] section, double t) {
        return g.at(section[0], section[3] + section[2] * Math.sin(t), section[1] * Math.cos(t));
    }

    static void head(Frame g) {
        // the beak: a four-sided point from the face, its lower edge's red spot near the tip
        double[] base = LOFT[LOFT.length - 1];
        double bx = base[0];
        double by = base[3];
        double[] tip = g.at(0.75, by - 0.025, 0.0);
        double[] up = g.at(bx, by + 0.032, 0.0);
        double[] down = g.at(bx, by - 0.035, 0.0);
        double[] left = g.at(bx, by, -0.027);
        double[] right = g.at(bx, by, 0.027);
        g.quad(up, right, tip, tip, BEAK);
        g.quad(up, left, tip, tip, BEAK);
        g.quad(down, right, tip, tip, BEAK);
        g.quad(down, left, tip, tip, BEAK);
        g.quad(g.at(0.68, by - 0.034, -0.012), g.at(0.68, by - 0.034, 0.012), g.at(0.72, by - 0.03, 0.012), g.at(0.72, by - 0.03, -0.012),
            SPOT);
        // the eyes
        for (double side : new double[] {1.0, -1.0}) {
            double ez = side * 0.083;
            g.quad(g.at(0.455, 0.185, ez), g.at(0.485, 0.185, ez), g.at(0.485, 0.158, ez), g.at(0.455, 0.158, ez), EYE);
        }
    }

    static void tail(Frame g) {
        // a fan of two white feathers' planes off the body's end
        g.quad(g.at(-0.44, 0.03, -0.07), g.at(-0.44, 0.03, 0.07), g.at(-0.7, 0.04, 0.12), g.at(-0.7, 0.04, -0.12), WHITE);
        g.quad(g.at(-0.66, 0.042, -0.12), g.at(-0.66, 0.042, 0.12), g.at(-0.72, 0.045, 0.1), g.at(-0.72, 0.045, -0.1), BELLY);
    }

    /** One wing ({@code side} 1 or -1): the arm from the shoulder, the hand from the wrist, beating at {@code flap}. */
    static void wing(Frame g, double side, double flap) {
        double shoulder = 0.13;
        double arm = 0.5;
        double hand = 0.55;
        // a gull beats deep above, shallow below
        double up1 = flap > 0.0 ? flap * 0.62 : flap * 0.38;
        double up2 = up1 + (flap > 0.0 ? flap * 0.38 : flap * 0.22);
        double sy = 0.08;
        // the arm: leading edge 0.2 -> 0.18, trailing -0.05 -> -0.12
        double ez = shoulder + arm * Math.cos(up1);
        double ey = sy + arm * Math.sin(up1);
        double[] rootLead = g.at(0.2, sy, side * shoulder);
        double[] rootTrail = g.at(-0.06, sy, side * shoulder);
        double[] elbowLead = g.at(0.17, ey, side * ez);
        double[] elbowTrail = g.at(-0.13, ey, side * ez);
        g.quad(rootLead, elbowLead, elbowTrail, rootTrail, GREY);
        // the hand: grey, then black to its point, a white mirror in the black
        double tz = ez + hand * Math.cos(up2);
        double ty = ey + hand * Math.sin(up2);
        double mz = ez + hand * 0.55 * Math.cos(up2);
        double my = ey + hand * 0.55 * Math.sin(up2);
        double[] midLead = g.at(0.12, my, side * mz);
        double[] midTrail = g.at(-0.11, my, side * mz);
        g.quad(elbowLead, midLead, midTrail, elbowTrail, GREY);
        double[] tip = g.at(0.0, ty, side * tz);
        double[] tipBack = g.at(-0.06, ty, side * (tz - 0.04));
        g.quad(midLead, tip, tipBack, midTrail, TIP);
        double wz = ez + hand * 0.8 * Math.cos(up2);
        double wy = ey + hand * 0.8 * Math.sin(up2) + 0.002;
        g.quad(g.at(0.03, wy, side * (wz - 0.03)), g.at(0.03, wy, side * (wz + 0.03)), g.at(-0.03, wy, side * (wz + 0.03)),
            g.at(-0.03, wy, side * (wz - 0.03)), WHITE);
    }

    /** The poster hanging from the beak: parchment, the WANTED band, the picture, the bounty's line. */
    static void poster(Frame g) {
        double x = 0.7;
        double top = 0.09;
        double bottom = -0.25;
        double w = 0.13;
        g.quad(g.at(x, top, -w), g.at(x, top, w), g.at(x - 0.05, bottom, w), g.at(x - 0.05, bottom, -w), PAPER);
        // the band, the picture and the bounty's line, a hair off the paper on both sides
        for (double off : new double[] {0.004, -0.004}) {
            mark(g, x + off, top, bottom, -0.095, 0.095, 0.03, 0.06, INK);
            mark(g, x + off, top, bottom, -0.06, 0.06, 0.08, 0.2, PHOTO);
            mark(g, x + off, top, bottom, -0.085, 0.085, 0.25, 0.27, INK);
        }
    }

    /** A rectangle on the hanging sheet: across from {@code z0} to {@code z1}, down from {@code d0} to {@code d1} of its height. */
    static void mark(Frame g, double x, double top, double bottom, double z0, double z1, double d0, double d1, int rgb) {
        double h = top - bottom;
        double ya = top - h * (d0 / 0.34);
        double yb = top - h * (d1 / 0.34);
        double xa = x - 0.05 * (top - ya) / h;
        double xb = x - 0.05 * (top - yb) / h;
        g.quad(g.at(xa, ya, z0), g.at(xa, ya, z1), g.at(xb, yb, z1), g.at(xb, yb, z0), rgb);
    }

    static int scale(int rgb, double k) {
        int r = (int) Math.min(255, ((rgb >> 16) & 255) * k);
        int gr = (int) Math.min(255, ((rgb >> 8) & 255) * k);
        int b = (int) Math.min(255, (rgb & 255) * k);
        return r << 16 | gr << 8 | b;
    }

    static double[] sub(double[] a, double[] b) {
        return new double[] {a[0] - b[0], a[1] - b[1], a[2] - b[2]};
    }

    static double[] cross(double[] a, double[] b) {
        return new double[] {a[1] * b[2] - a[2] * b[1], a[2] * b[0] - a[0] * b[2], a[0] * b[1] - a[1] * b[0]};
    }

    static double[] normal(double[] v) {
        double l = Math.sqrt(v[0] * v[0] + v[1] * v[1] + v[2] * v[2]);
        return l < 1.0E-9 ? new double[] {0.0, 1.0, 0.0} : new double[] {v[0] / l, v[1] / l, v[2] / l};
    }
}
