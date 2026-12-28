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
package com.hexhaki.piece.ui;

/**
 * The view through the Dead Reckoning's glass: one round lens of violet in a brass ring, dark all round it, a course's bearings on the ring
 * that turn with the look, and fine lines to the middle, where the gun's own sight stands (client/gun/GunSight). Pure: client/gun/ScopeFx
 * draws it in the game, tools/preview/UiPreview off it. The whole of it is some four hundred quads.
 */
public final class ScopeView {
    /** The lens' radius (of the view's height), and the ring's width (of the radius). */
    public static final double LENS = 0.44;
    static final double RING = 0.075;
    /** How much of the aim is over before the glass comes to the eye, and from when the rifle itself is no longer drawn. */
    static final double FROM = 0.45;
    public static final double HIDES = 0.6;
    private static final int PARTS = 72;
    static final int DARK = 0xFF07040E;
    private static final double TURN = Math.PI * 2.0;

    private ScopeView() {
    }

    /** How near the eye the glass is (0 away, 1 at it) once the gun is {@code aim} up. */
    public static double near(double aim) {
        double t = Math.max(0.0, Math.min(1.0, (aim - FROM) / (1.0 - FROM)));
        return t * t * (3.0 - 2.0 * t);
    }

    /** How fast the look turns under the mouse, of its usual speed, with the view closed by {@code zoom} and the gun {@code aim} up. */
    public static double steady(double zoom, double aim) {
        return 1.0 - zoom * Math.max(0.0, Math.min(1.0, aim));
    }

    /** The glass {@code near} the eye over a {@code width} x {@code height} view whose middle is (cx, cy); the look's bearing {@code yaw} (degrees). */
    public static void paint(UiCanvas canvas, int width, int height, int cx, int cy, double near, double yaw) {
        if (near < 0.01) {
            return;
        }
        double r = height * LENS * (1.0 + 1.6 * (1.0 - near));
        double x = cx + 0.5;
        double y = cy + 0.5;
        double out = Math.hypot(width, height);
        int dark = (int) Math.round(255.0 * Math.min(1.0, near * 1.6)) << 24;
        canvas.batch(() -> {
            // the glass: clear in the middle, violet toward its rim, darkest where the ring's shade falls on it
            band(canvas, x, y, 0.45 * r, 0.80 * r, 0x007B3FE0, 0x1C7B3FE0);
            band(canvas, x, y, 0.80 * r, 0.93 * r, 0x1C7B3FE0, 0x5A3A1478);
            band(canvas, x, y, 0.93 * r, r, 0x5A3A1478, 0xE6120622);
            // the ring: brass lit from the upper left, a dark edge either side
            double w = RING * r;
            for (int i = 0; i < PARTS; i++) {
                double a0 = i * TURN / PARTS;
                double a1 = (i + 1) * TURN / PARTS;
                int lit0 = brass(a0);
                int lit1 = brass(a1);
                quad(canvas, x, y, r, r + 0.3 * w, a0, a1, 0xFF2A1608, 0xFF2A1608, lit1, lit0);
                quad(canvas, x, y, r + 0.3 * w, r + 0.75 * w, a0, a1, lit0, lit1, mix(lit1, 0xFFFFFFFF, 0.25), mix(lit0, 0xFFFFFFFF, 0.25));
                quad(canvas, x, y, r + 0.75 * w, r + w, a0, a1, mix(lit0, 0xFFFFFFFF, 0.25), mix(lit1, 0xFFFFFFFF, 0.25), 0xFF1E0F06, 0xFF1E0F06);
                quad(canvas, x, y, r + w, out, a0, a1, dark | DARK & 0xFFFFFF, dark | DARK & 0xFFFFFF, dark | DARK & 0xFFFFFF, dark | DARK & 0xFFFFFF);
            }
            // the bearings: a mark every ten degrees, longer at every thirty, the four winds longest
            for (int d = 0; d < 360; d += 10) {
                double a = Math.toRadians(d - yaw - 90.0);
                double from = d % 90 == 0 ? 0.86 : d % 30 == 0 ? 0.92 : 0.955;
                double half = (d % 90 == 0 ? 0.011 : 0.006) * r;
                line(canvas, x + Math.cos(a) * r * from, y + Math.sin(a) * r * from, x + Math.cos(a) * r * 0.995, y + Math.sin(a) * r * 0.995, half, d % 90 == 0 ? 0xF0E9D6FF : 0xB0C9A2FF);
            }
            // the lines to the middle, thinner toward it
            for (int k = 0; k < 4; k++) {
                double a = k * TURN / 4.0;
                double c = Math.cos(a);
                double s = Math.sin(a);
                line(canvas, x + c * r * 0.42, y + s * r * 0.42, x + c * r * 0.80, y + s * r * 0.80, Math.max(0.5, 0.007 * r), 0xD01A0A30);
                line(canvas, x + c * r * 0.10, y + s * r * 0.10, x + c * r * 0.42, y + s * r * 0.42, 0.25, 0xB01A0A30);
            }
            for (int k = 1; k <= 4; k++) {
                double drop = 0.10 * r * k;
                double half = (k == 4 ? 0.045 : 0.028) * r;
                line(canvas, x - half, y + drop, x + half, y + drop, 0.25, 0xB01A0A30);
            }
        });
        if (near > 0.7) {
            String[] winds = {"S", "W", "N", "E"};
            for (int k = 0; k < 4; k++) {
                double a = Math.toRadians(k * 90.0 - yaw - 90.0);
                canvas.centered(winds[k], (int) Math.round(x + Math.cos(a) * r * 0.80), (int) Math.round(y + Math.sin(a) * r * 0.80) - 4, k == 2 ? 0xFFFFD98A : 0xFFE9D6FF, true);
            }
        }
    }

    /** The brass of the ring at the angle {@code a}. */
    private static int brass(double a) {
        double lit = 0.5 + 0.5 * Math.cos(a + Math.PI * 0.75);
        double glint = Math.pow(Math.max(0.0, Math.cos(a + Math.PI * 0.75)), 18.0);
        return mix(mix(0xFF5C3714, 0xFFD79A3E, lit), 0xFFFFF0C4, 0.7 * glint);
    }

    private static int mix(int a, int b, double t) {
        int out = 0;
        for (int k = 0; k < 4; k++) {
            int s = 24 - 8 * k;
            int x = a >>> s & 255;
            int y = b >>> s & 255;
            out |= (int) Math.round(x + (y - x) * t) << s;
        }
        return out;
    }

    private static void band(UiCanvas canvas, double x, double y, double from, double to, int in, int out) {
        for (int i = 0; i < PARTS; i++) {
            quad(canvas, x, y, from, to, i * TURN / PARTS, (i + 1) * TURN / PARTS, in, in, out, out);
        }
    }

    /** A piece of a ring: its inner corners at {@code a0} and {@code a1}, then its outer ones back. */
    private static void quad(UiCanvas canvas, double x, double y, double from, double to, double a0, double a1, int c0, int c1, int c2, int c3) {
        canvas.shade(new float[] {(float) (x + Math.cos(a0) * from), (float) (x + Math.cos(a1) * from), (float) (x + Math.cos(a1) * to), (float) (x + Math.cos(a0) * to)},
            new float[] {(float) (y + Math.sin(a0) * from), (float) (y + Math.sin(a1) * from), (float) (y + Math.sin(a1) * to), (float) (y + Math.sin(a0) * to)}, new int[] {c0, c1, c2, c3});
    }

    private static void line(UiCanvas canvas, double ax, double ay, double bx, double by, double half, int argb) {
        double l = Math.max(1.0E-6, Math.hypot(bx - ax, by - ay));
        double nx = -(by - ay) / l * half;
        double ny = (bx - ax) / l * half;
        canvas.shade(new float[] {(float) (ax + nx), (float) (bx + nx), (float) (bx - nx), (float) (ax - nx)}, new float[] {(float) (ay + ny), (float) (by + ny), (float) (by - ny), (float) (ay - ny)},
            new int[] {argb, argb, argb, argb});
    }
}
