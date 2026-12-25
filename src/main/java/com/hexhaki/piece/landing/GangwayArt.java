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
package com.hexhaki.piece.landing;

import java.util.ArrayList;
import java.util.List;

/**
 * A warship's gangway as it is drawn (pure: client/fleet/GangwayDraw hands it to the game, the previews to their own canvas): boarding
 * steps up from her deck, and a plank hinged on her rail that swings down to the shore: boards across it with cleats for the feet, a
 * beam along each edge, posts and a slack rope each side. Everything in her frame (starboard +x, up +y, aft +z), in one wood's picture,
 * tinted.
 */
public final class GangwayArt {
    /** One face: four corners {x, y, z, u, v} (u and v in the wood's 16 x 16 picture, 0 to 1), its normal, its colour. */
    public record Face(float[][] corners, float nx, float ny, float nz, int colour) {
    }

    static final int BOARD = 0xFFFFFFFF;
    static final int BOARD_DARK = 0xFFE2DAD0;
    static final int BEAM = 0xFFA08C78;
    static final int CLEAT = 0xFF8C7864;
    static final int POST = 0xFF7D6A58;
    static final int ROPE = 0xFFFFE9B8;
    /** A board's breadth along the plank, a cleat every so many boards, a post every so far (blocks). */
    static final double PLANK = 0.42;
    static final int CLEATS = 2;
    static final double POSTS = 2.4;
    static final double POST_HIGH = 0.92;
    static final double SAG = 0.16;

    private GangwayArt() {
    }

    /** All of it with the plank {@code down} of the way down (0 to 1). */
    public static List<Face> faces(Gangway g, double down) {
        List<Face> out = new ArrayList<>();
        Frame ship = new Frame(0, 0, 0, 1, 0);
        double half = Gangway.WIDTH * 0.5;
        int n = g.steps();
        double hinge = g.hingeX();
        double rise = (g.top() - g.deckY) / n;
        for (int i = 0; i < n; i++) {
            double x0 = hinge - g.side * Gangway.TREAD * (n - i);
            double x1 = x0 + g.side * Gangway.TREAD;
            double y = g.deckY + rise * (i + 1);
            box(out, ship, Math.min(x0, x1), y - 0.09, g.headZ - half, Math.max(x0, x1), y, g.headZ + half, i % 2 == 0 ? BOARD : BOARD_DARK);
            for (int s = -1; s <= 1; s += 2) {
                double z = g.headZ + s * (half - 0.07);
                box(out, ship, Math.min(x0, x1), g.deckY, z - 0.06, Math.max(x0, x1), y - 0.09, z + 0.06, BEAM);
            }
        }
        double a = g.angle(down);
        // the plank's own frame: x along it from the hinge, y out of its walk, z across
        Frame plank = new Frame(hinge, g.top(), g.headZ, g.side * Math.cos(a), -Math.sin(a));
        double l = g.length();
        int boards = Math.max(1, (int) Math.round(l / PLANK));
        double each = l / boards;
        for (int i = 0; i < boards; i++) {
            box(out, plank, i * each + 0.012, -Gangway.THICK * 0.55, -half, (i + 1) * each - 0.012, 0.0, half, i % 3 == 1 ? BOARD_DARK : BOARD);
            if (i % CLEATS == 1 && i < boards - 1) {
                box(out, plank, (i + 0.5) * each - 0.045, 0.0, -half + 0.16, (i + 0.5) * each + 0.045, 0.045, half - 0.16, CLEAT);
            }
        }
        for (int s = -1; s <= 1; s += 2) {
            double z = s * (half - 0.08);
            box(out, plank, 0.0, -Gangway.THICK * 1.5, z - 0.07, l, -Gangway.THICK * 0.55, z + 0.07, BEAM);
            int posts = Math.max(2, (int) Math.round(l / POSTS) + 1);
            double gap = (l - 0.3) / (posts - 1);
            double edge = s * (half + 0.03);
            for (int i = 0; i < posts; i++) {
                double x = 0.15 + i * gap;
                box(out, plank, x - 0.05, -0.1, edge - 0.05, x + 0.05, POST_HIGH, edge + 0.05, POST);
                if (i == posts - 1) {
                    continue;
                }
                int parts = 6;
                for (int k = 0; k < parts; k++) {
                    double t0 = k / (double) parts;
                    double t1 = (k + 1) / (double) parts;
                    rope(out, plank, x + gap * t0, hang(t0), x + gap * t1, hang(t1), edge);
                }
            }
        }
        return out;
    }

    private static double hang(double t) {
        return POST_HIGH - 0.08 - SAG * 4.0 * t * (1.0 - t);
    }

    /** A frame about (x, y, z) turned about her length: its x along (cx, cy), its y square to it (upwards), its z hers. */
    private record Frame(double x, double y, double z, double cx, double cy) {
        float[] at(double px, double py, double pz, double u, double v) {
            double ux = this.cx < 0 ? this.cy : -this.cy;
            double uy = Math.abs(this.cx);
            return new float[] {(float) (this.x + this.cx * px + ux * py), (float) (this.y + this.cy * px + uy * py), (float) (this.z + pz), (float) u, (float) v};
        }

        float[] normal(double nx, double ny, double nz) {
            double ux = this.cx < 0 ? this.cy : -this.cy;
            double uy = Math.abs(this.cx);
            return new float[] {(float) (this.cx * nx + ux * ny), (float) (this.cy * nx + uy * ny), (float) nz};
        }
    }

    /** A length of rope: four thin sides from (x0, y0) to (x1, y1) at {@code z}. */
    private static void rope(List<Face> out, Frame f, double x0, double y0, double x1, double y1, double z) {
        double r = 0.03;
        double[][] ring = {{r, r}, {r, -r}, {-r, -r}, {-r, r}};
        for (int k = 0; k < 4; k++) {
            double[] p = ring[k];
            double[] q = ring[(k + 1) % 4];
            float[] n = f.normal(0.0, p[0] + q[0], p[1] + q[1]);
            float l = (float) Math.max(1e-6, Math.sqrt(n[0] * n[0] + n[1] * n[1] + n[2] * n[2]));
            out.add(new Face(new float[][] {f.at(x0, y0 + p[0], z + p[1], 0, 0), f.at(x1, y1 + p[0], z + p[1], 0.4, 0),
                f.at(x1, y1 + q[0], z + q[1], 0.4, 0.06), f.at(x0, y0 + q[0], z + q[1], 0, 0.06)}, n[0] / l, n[1] / l, n[2] / l, ROPE));
        }
    }

    /** A box of a frame, the wood's grain along its longest side, a block of it to a block, cut where the picture ends. */
    private static void box(List<Face> out, Frame f, double x0, double y0, double z0, double x1, double y1, double z1, int colour) {
        // (a long beam in lengths of a block, so its picture never stretches)
        int cuts = Math.max(1, (int) Math.ceil(x1 - x0 - 1e-6));
        for (int i = 0; i < cuts; i++) {
            double a = x0 + (x1 - x0) * i / cuts;
            double b = x0 + (x1 - x0) * (i + 1) / cuts;
            side(out, f, new double[][] {{a, y1, z0}, {a, y1, z1}, {b, y1, z1}, {b, y1, z0}}, 0, 1, 0, z1 - z0, b - a, colour);
            side(out, f, new double[][] {{a, y0, z1}, {a, y0, z0}, {b, y0, z0}, {b, y0, z1}}, 0, -1, 0, z1 - z0, b - a, colour);
            side(out, f, new double[][] {{a, y0, z1}, {b, y0, z1}, {b, y1, z1}, {a, y1, z1}}, 0, 0, 1, b - a, y1 - y0, colour);
            side(out, f, new double[][] {{b, y0, z0}, {a, y0, z0}, {a, y1, z0}, {b, y1, z0}}, 0, 0, -1, b - a, y1 - y0, colour);
        }
        side(out, f, new double[][] {{x1, y0, z1}, {x1, y0, z0}, {x1, y1, z0}, {x1, y1, z1}}, 1, 0, 0, z1 - z0, y1 - y0, colour);
        side(out, f, new double[][] {{x0, y0, z0}, {x0, y0, z1}, {x0, y1, z1}, {x0, y1, z0}}, -1, 0, 0, z1 - z0, y1 - y0, colour);
    }

    /** {@code along} and {@code up}: the face's size, from its first corner to its second, and from its second to its third. */
    private static void side(List<Face> out, Frame f, double[][] c, double nx, double ny, double nz, double along, double up, int colour) {
        double u = Math.min(1.0, along);
        double v = Math.min(1.0, up);
        float[] n = f.normal(nx, ny, nz);
        out.add(new Face(new float[][] {f.at(c[0][0], c[0][1], c[0][2], 0, 0), f.at(c[1][0], c[1][1], c[1][2], u, 0),
            f.at(c[2][0], c[2][1], c[2][2], u, v), f.at(c[3][0], c[3][1], c[3][2], 0, v)}, n[0], n[1], n[2], colour));
    }
}
