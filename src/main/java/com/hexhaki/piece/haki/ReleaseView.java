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
package com.hexhaki.piece.haki;

/**
 * How a full held Conqueror's release is filmed, pure (client/haki/ReleaseCamera places the camera): from straight ahead of whoever let it
 * out, near and at the height of the head, then back and up in a moment until the domes, the dust and the whole storm are in the
 * picture. Everything is told about the releaser's feet, their own look being the way "ahead". Where something stands in the way the
 * camera comes nearer and sees as much wider, so the picture stays the same; where straight ahead is walled off it goes round them.
 */
public final class ReleaseView {
    /** A release weaker than this is not filmed: the releaser keeps their own view. */
    public static final double POWER = 0.9;
    /** Drawn back in so many ticks after G is let go. */
    public static final double OPENS = 10.0;
    /** The ways it may be filmed from, the first choice first (degrees off straight ahead). */
    static final double[] TURNS = {0.0, 38.0, -38.0, 76.0, -76.0, 115.0, -115.0, 155.0, -155.0};
    /** This much of the way out clear is open enough; with less than {@link #SHUT} everywhere nothing is filmed. */
    static final double OPEN = 0.95;
    static final double SHUT = 0.24;
    /** The place on the body the camera must see (blocks above the feet). */
    public static final double CHEST = 1.35;
    /** The widest a picture is taken (degrees, top to bottom). */
    static final double WIDEST = 96.0;

    /** Near and far: ahead, aside and up of the camera and of what it looks at (blocks), and the field of view (degrees). */
    private static final double[] NEAR = {8.33, 0.13, 2.3, 0.0, 0.0, CHEST, 42.0};
    private static final double[] FAR = {28.2, 1.0, 11.4, -0.9, 2.0, 0.75, 48.0};
    /** The far picture is made for a release reaching so far (blocks); a smaller one is seen from nearer, a greater one from further. */
    static final double MADE_FOR = 30.0;

    private ReleaseView() {
    }

    /** How many times as far as {@link #FAR} a release of {@code radius} is seen from. */
    static double scale(double radius) {
        return Math.max(0.6, Math.min(1.35, radius / MADE_FOR));
    }

    /** How far drawn back it is (0 to 1) {@code age} ticks after G is let go: fast away, then coming to rest. */
    static double out(double age) {
        double left = 1.0 - Math.max(0.0, Math.min(1.0, age / OPENS));
        return 1.0 - left * left;
    }

    /**
     * The picture {@code age} ticks in, for a release of {@code radius} let out looking along {@code yaw} and filmed {@code turn} degrees off
     * that: the camera's place and what it looks at (x, y, z each, about the feet), and the field of view.
     */
    public static double[] shot(double age, double radius, double yaw, double turn) {
        double out = out(age);
        double far = scale(radius);
        double[] m = new double[7];
        for (int i = 0; i < 7; i++) {
            // the camera's own place grows with the release about what it looks at; what it looks at stays
            double to = i < 3 ? FAR[i + 3] + (FAR[i] - FAR[i + 3]) * far : FAR[i];
            m[i] = NEAR[i] + (to - NEAR[i]) * out;
        }
        double a = Math.toRadians(yaw + turn);
        double ax = -Math.sin(a);
        double az = Math.cos(a);
        return new double[] {ax * m[0] + az * m[1], m[2], az * m[0] - ax * m[1], ax * m[3] + az * m[4], m[5], az * m[3] - ax * m[4], m[6]};
    }

    /** The field of view that keeps the picture when the camera could come only {@code clear} of the way (0 to 1). */
    public static double fov(double fov, double clear) {
        double k = Math.max(0.05, Math.min(1.0, clear));
        return Math.min(WIDEST, 2.0 * Math.toDegrees(Math.atan(Math.tan(Math.toRadians(fov) * 0.5) / k)));
    }

    /** Which of {@link #TURNS} to film from, {@code clear} the share of the way out open for each: the first open one, else the most open; -1: none. */
    public static int choose(double[] clear) {
        int best = 0;
        for (int i = 0; i < clear.length; i++) {
            if (clear[i] >= OPEN) {
                return i;
            }
            if (clear[i] > clear[best]) {
                best = i;
            }
        }
        return clear[best] < SHUT ? -1 : best;
    }

    public static int turns() {
        return TURNS.length;
    }

    public static double turn(int which) {
        return TURNS[which];
    }
}
