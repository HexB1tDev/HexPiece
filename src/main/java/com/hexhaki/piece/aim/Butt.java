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
package com.hexhaki.piece.aim;

import com.hexhaki.piece.cosy.CosyLimb;

/**
 * The target of a shooting lesson, pure (client/gun/AimFx draws it in the world, tools/preview/AimShots renders it): a round of bound straw on
 * three wooden legs, its face painted with ten rings (aim/Lesson.score). In its own frame: right as the shooter sees it, ahead away from them,
 * up; the ground under the middle of its face at 0. Its picture ({@link #TEXTURE}, tools/aim_target.py) is {@link #SHEET} by {@link #SHEET}.
 */
public final class Butt {
    public static final String TEXTURE = "textures/piece/gun/target.png";
    /** The middle of the face over the ground, and how thick the straw is (blocks). */
    public static final double HIGH = 1.32;
    static final double DEEP = 0.24;
    /** The straw's rim outside the rings. */
    static final double ROUND = Lesson.FACE + 0.055;
    static final int SIDES = 16;
    static final double SHEET = 128.0;

    private Butt() {
    }

    /** All of it but the holes. */
    public static void draw(CosyLimb.Sink to) {
        face(to, 0.0, 0.0, 0.0);
        face(to, DEEP, 64.0, 0.0);
        for (int i = 0; i < SIDES; i++) {
            double a = Math.PI * 2.0 * i / SIDES;
            double b = Math.PI * 2.0 * (i + 1) / SIDES;
            double m = (a + b) / 2.0;
            double u = 8.0 * (i % 8);
            to.quad(new double[] {ROUND * Math.cos(a), 0.0, HIGH + ROUND * Math.sin(a), ROUND * Math.cos(b), 0.0, HIGH + ROUND * Math.sin(b),
                ROUND * Math.cos(b), DEEP, HIGH + ROUND * Math.sin(b), ROUND * Math.cos(a), DEEP, HIGH + ROUND * Math.sin(a)},
                uv(u, 64.0, u + 8.0, 64.0, u + 8.0, 76.0, u, 76.0), Math.cos(m), 0.0, Math.sin(m));
        }
        // two legs before it, one behind, the bar it rests on
        leg(to, -0.2, DEEP + 0.04, HIGH + 0.86, -0.62, -0.1, 0.0);
        leg(to, 0.2, DEEP + 0.04, HIGH + 0.86, 0.62, -0.1, 0.0);
        leg(to, 0.0, DEEP + 0.08, HIGH + 0.8, 0.0, 0.95, 0.0);
        box(to, -0.62, 0.0, HIGH - ROUND - 0.1, 0.62, DEEP + 0.02, HIGH - ROUND - 0.01);
    }

    /** A hole at ({@code x}, {@code y}) of the face, the {@code n}-th. */
    public static void hole(CosyLimb.Sink to, double x, double y, int n) {
        double r = 0.034;
        double z = -0.006 - 0.001 * n;
        to.quad(new double[] {x - r, z, HIGH + y - r, x + r, z, HIGH + y - r, x + r, z, HIGH + y + r, x - r, z, HIGH + y + r},
            uv(64.0, 72.0, 72.0, 72.0, 72.0, 64.0, 64.0, 64.0), 0.0, -1.0, 0.0);
    }

    /** Where the sight is on it: a ring of {@code r} blocks about ({@code x}, {@code y}), and the dot in its middle. */
    public static void sight(CosyLimb.Sink to, double x, double y, double r) {
        double z = -0.03;
        to.quad(new double[] {x - r, z, HIGH + y - r, x + r, z, HIGH + y - r, x + r, z, HIGH + y + r, x - r, z, HIGH + y + r},
            uv(80.0, 96.0, 112.0, 96.0, 112.0, 64.0, 80.0, 64.0), 0.0, -1.0, 0.0);
        double d = 0.021;
        to.quad(new double[] {x - d, z - 0.002, HIGH + y - d, x + d, z - 0.002, HIGH + y - d, x + d, z - 0.002, HIGH + y + d, x - d, z - 0.002, HIGH + y + d},
            uv(72.0, 72.0, 80.0, 72.0, 80.0, 64.0, 72.0, 64.0), 0.0, -1.0, 0.0);
    }

    private static void face(CosyLimb.Sink to, double ahead, double u, double v) {
        double way = ahead > 0.0 ? 1.0 : -1.0;
        double r = ROUND;
        // (cut round by its picture)
        to.quad(new double[] {-r, ahead, HIGH - r, r, ahead, HIGH - r, r, ahead, HIGH + r, -r, ahead, HIGH + r},
            uv(u, v + 64.0, u + 64.0, v + 64.0, u + 64.0, v, u, v), 0.0, way, 0.0);
    }

    /** A leg from (x, ahead, up) down to where it stands. */
    private static void leg(CosyLimb.Sink to, double x, double y, double z, double fx, double fy, double fz) {
        double t = 0.045;
        double[][] c = {{-t, -t}, {t, -t}, {t, t}, {-t, t}};
        for (int i = 0; i < 4; i++) {
            double[] a = c[i];
            double[] b = c[(i + 1) % 4];
            double u = 64.0 + 4.0 * i;
            to.quad(new double[] {x + a[0], y + a[1], z, x + b[0], y + b[1], z, fx + b[0], fy + b[1], fz, fx + a[0], fy + a[1], fz},
                uv(u, 80.0, u + 4.0, 80.0, u + 4.0, 126.0, u, 126.0), i == 1 ? 1.0 : i == 3 ? -1.0 : 0.0, i == 0 ? -1.0 : i == 2 ? 1.0 : 0.0, 0.0);
        }
        to.quad(new double[] {x - t, y - t, z, x + t, y - t, z, x + t, y + t, z, x - t, y + t, z}, uv(64.0, 80.0, 68.0, 80.0, 68.0, 84.0, 64.0, 84.0), 0.0, 0.0, 1.0);
    }

    private static void box(CosyLimb.Sink to, double x0, double y0, double z0, double x1, double y1, double z1) {
        double[] side = uv(0.0, 80.0, 60.0, 80.0, 60.0, 85.0, 0.0, 85.0);
        double[] end = uv(0.0, 80.0, 8.0, 80.0, 8.0, 85.0, 0.0, 85.0);
        to.quad(new double[] {x0, y0, z1, x1, y0, z1, x1, y0, z0, x0, y0, z0}, side, 0.0, -1.0, 0.0);
        to.quad(new double[] {x0, y1, z1, x1, y1, z1, x1, y1, z0, x0, y1, z0}, side, 0.0, 1.0, 0.0);
        to.quad(new double[] {x0, y0, z1, x1, y0, z1, x1, y1, z1, x0, y1, z1}, side, 0.0, 0.0, 1.0);
        to.quad(new double[] {x0, y0, z0, x1, y0, z0, x1, y1, z0, x0, y1, z0}, side, 0.0, 0.0, -1.0);
        to.quad(new double[] {x0, y0, z1, x0, y1, z1, x0, y1, z0, x0, y0, z0}, end, -1.0, 0.0, 0.0);
        to.quad(new double[] {x1, y0, z1, x1, y1, z1, x1, y1, z0, x1, y0, z0}, end, 1.0, 0.0, 0.0);
    }

    private static double[] uv(double... px) {
        for (int i = 0; i < px.length; i++) {
            px[i] /= SHEET;
        }
        return px;
    }
}
