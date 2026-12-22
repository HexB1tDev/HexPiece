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
package com.hexhaki.piece.npc;

import com.hexhaki.piece.dragon.FireMesh;

/**
 * The long-handled brush a ship's people scrub her decks with (pure): how their arms take it ({@link Gesture#SWEEP}, {@link Gesture#CARRY}:
 * {@link GesturePose} poses them with it), where it lies in their hands, and its mesh. All in the body model's own pixels as the game lays
 * them out: x to the body's left, y down (24 the soles), -z ahead.
 * <p>An NPC's arms do not bend, so each hand can only be somewhere on a ball round its shoulder: the shaft is chosen first and the arms are
 * laid to where it runs through those balls, both fists on it through the whole stroke, its bristles on the planks.
 */
public final class DeckBrush {
    /** The shoulders (the slim-armed body's), the fist's middle down the arm, the hips the body leans about, the planks. */
    static final double SHOULDER_X = 5.0;
    static final double SHOULDER_Y = 2.5;
    static final double FIST = 9.0;
    static final double HIPS = 12.0;
    static final double FLOOR = 24.0;
    /** How far the scrubber leans over the brush (degrees). */
    static final double LEAN = 13.0;
    /** The shaft's plane (left of the body's middle) and how far before the shoulders it passes (across it). */
    static final double PLANE = 2.0;
    static final double BEFORE = 5.6;
    /** The shaft from the bristles' foot to its top, and the bristles' and the block's heights. */
    public static final double LENGTH = 24.4;
    static final double BRISTLES = 2.3;
    static final double BLOCK = 1.7;
    /** One stroke, there and back (ticks); how long the free hand takes to come to the shaft, and to leave it. */
    public static final double STROKE = 18.0;
    static final double TAKE = 8.0;
    /** Carried: the shaft's tilt ahead (degrees), how high the bristles are held off the planks. */
    static final double CARRY_TILT = 9.0;
    static final double CARRY_OFF = 1.6;

    static final int WOOD = 0xB98A56;
    static final int WOOD_DARK = 0x8E6539;
    static final int HEAD = 0x7A5230;
    static final int BRISTLE = 0xE7D9B0;
    static final int BRISTLE_TIP = 0x9FB4B8;
    static final double[] SUN = norm(new double[] {0.35, -0.85, -0.4});

    private DeckBrush() {
    }

    /** How far the brush is out ahead {@code t} ticks into the scrubbing: 0 drawn in, 1 pushed out (out slower than back). */
    public static double stroke(double t) {
        double at = Math.max(0.0, t - TAKE) / STROKE;
        double u = at - Math.floor(at);
        return u < 0.58 ? smooth(u / 0.58) : 1.0 - smooth((u - 0.58) / 0.42);
    }

    /** Whether {@code gesture} has the brush in hand. */
    public static boolean held(Gesture gesture) {
        return gesture == Gesture.SWEEP || gesture == Gesture.CARRY || gesture == Gesture.TAKE || gesture == Gesture.STOW;
    }

    /** How far the right arm has it {@code t} ticks into {@code gesture}: 0 the arm's own pose, 1 the shaft in its grip. */
    static double grip(Gesture gesture, double t) {
        return gesture == Gesture.TAKE ? smooth(t / Gesture.TAKE.ticks) : gesture == Gesture.STOW ? 1.0 - smooth(t / Gesture.STOW.ticks) : 1.0;
    }

    /** Whether the brush is seen {@code t} ticks into {@code gesture}: not while the arm still hangs by the side. */
    public static boolean shown(Gesture gesture, double t) {
        return held(gesture) && !gesture.over(t) && grip(gesture, t) > 0.3;
    }

    /** How far the scrubbing has begun {@code t} ticks into {@code gesture}: 0 the brush carried, 1 both hands at it. */
    public static double both(Gesture gesture, double t) {
        return gesture != Gesture.SWEEP ? 0.0 : smooth(t / TAKE) * smooth((Gesture.SWEEP.ticks - t) / TAKE);
    }

    /** The scrubber leaning over the brush {@code t} ticks into {@code gesture} (degrees). */
    static double lean(Gesture gesture, double t) {
        return both(gesture, t) * (LEAN + 4.0 * stroke(t));
    }

    /**
     * An arm's pitch and yaw (degrees, as {@link GesturePose} has them) that bring its fist to where the scrubbing's shaft runs through its
     * reach {@code t} ticks in: {@code side} -1 the right arm (the upper hand), 1 the left.
     */
    static double[] reach(int side, double t) {
        // the shaft in the leaned body's own frame: its tilt from straight down, ahead; the point of it nearest the shoulders' line
        double tilt = Math.toRadians(lean(Gesture.SWEEP, t) - 1.0 + 19.0 * stroke(t));
        double ahead = BEFORE * Math.cos(tilt);
        double down = -BEFORE * Math.sin(tilt);
        double across = PLANE - side * SHOULDER_X;
        double plane = FIST * FIST - across * across;
        double along = Math.sqrt(Math.max(0.0, plane - BEFORE * BEFORE));
        double x = across;
        double y = down + along * Math.cos(tilt);
        double z = -(ahead + along * Math.sin(tilt));
        double l = Math.sqrt(x * x + y * y + z * z);
        return new double[] {-Math.toDegrees(Math.acos(Math.max(-1.0, Math.min(1.0, y / l)))), Math.toDegrees(Math.atan2(-x, -z))};
    }

    /** Where a fist is: the arm's turns (radians: about x, y and z as the model has them), {@code side} -1 the right. */
    public static double[] fist(int side, double xRot, double yRot, double zRot) {
        // the fist's middle hangs half a pixel out from the slim arm's own line
        double x = side * 0.5;
        double y = FIST;
        double z = 0.0;
        double y1 = y * Math.cos(xRot) - z * Math.sin(xRot);
        double z1 = y * Math.sin(xRot) + z * Math.cos(xRot);
        double x2 = x * Math.cos(yRot) + z1 * Math.sin(yRot);
        double z2 = -x * Math.sin(yRot) + z1 * Math.cos(yRot);
        double x3 = x2 * Math.cos(zRot) - y1 * Math.sin(zRot);
        double y3 = x2 * Math.sin(zRot) + y1 * Math.cos(zRot);
        return new double[] {side * SHOULDER_X + x3, SHOULDER_Y + y3, z2};
    }

    /** Where a fist is on the shaft while it scrubs. */
    private static double[] taken(int side, double t) {
        double[] arm = reach(side, t);
        return fist(side, Math.toRadians(arm[0]), Math.toRadians(arm[1]), 0.0);
    }

    /** {@code v} (a direction of the world's, as the body stands) in the frame of the body leaning {@code lean} degrees ahead. */
    static double[] leaned(double x, double y, double z, double lean) {
        double c = Math.cos(Math.toRadians(lean));
        double s = Math.sin(Math.toRadians(lean));
        return new double[] {x, y * c + z * s, -y * s + z * c};
    }

    /** How far under the hips {@code p} is, straight down in the world, of the body leaning {@code lean} degrees. */
    static double under(double[] p, double lean) {
        return (p[1] - HIPS) * Math.cos(Math.toRadians(lean)) - p[2] * Math.sin(Math.toRadians(lean));
    }

    /**
     * Where the brush is in the hands, into {@code out}: {foot of the bristles, unit vector up the shaft, unit vector the head points
     * ahead, unit vector straight up}, with the right arm turned {@code right} (radians, x y z): it never lets go of the shaft; the left
     * hand comes to where the shaft will be, and leaves it.
     */
    public static double[][] lies(Gesture gesture, double t, double[] right) {
        double k = both(gesture, t);
        double lean = lean(gesture, t);
        double[] up = leaned(0.0, -1.0, 0.0, lean);
        double[] ahead = leaned(0.0, 0.0, -1.0, lean);
        double[] top = fist(-1, right[0], right[1], right[2]);
        double tilt = Math.toRadians(CARRY_TILT);
        double[] carried = leaned(0.0, Math.cos(tilt), -Math.sin(tilt), lean);
        double[] upper = taken(-1, t);
        double[] lower = taken(1, t);
        double[] held = norm(new double[] {lower[0] - upper[0], lower[1] - upper[1], lower[2] - upper[2]});
        double[] down = norm(new double[] {carried[0] + (held[0] - carried[0]) * k, carried[1] + (held[1] - carried[1]) * k,
            carried[2] + (held[2] - carried[2]) * k});
        // down the shaft from the upper hand to the planks (carried, a little over them)
        double fall = Math.max(0.2, -(down[0] * up[0] + down[1] * up[1] + down[2] * up[2]));
        double far = (FLOOR - HIPS - CARRY_OFF * (1.0 - k) - under(top, lean)) / fall;
        far = Math.max(6.0, Math.min(LENGTH - 1.0, far));
        double[] foot = {top[0] + down[0] * far, top[1] + down[1] * far, top[2] + down[2] * far};
        return new double[][] {foot, {-down[0], -down[1], -down[2]}, ahead, up};
    }

    /** The brush lying as {@link #lies} has it, into {@code sink} (the model's pixels), lit by {@code light} (0 to 1). */
    public static void draw(FireMesh.Sink sink, double[][] lies, double light) {
        double[] foot = lies[0];
        double[] shaft = lies[1];
        double[] ahead = lies[2];
        double[] up = lies[3];
        double[] side = cross(up, ahead);
        // the shaft: a squared pole, its grain in bands, from the block up
        double[] a = norm(cross(shaft, ahead));
        double[] b = cross(a, shaft);
        int bands = 6;
        double from = BRISTLES + BLOCK * 0.4;
        for (int i = 0; i < bands; i++) {
            double lo = from + (LENGTH - from) * i / bands;
            double hi = from + (LENGTH - from) * (i + 1) / bands;
            box(sink, foot, shaft, lo, hi, a, 0.55, 0.55, b, 0.55, 0.55, FireMesh.mix(WOOD, WOOD_DARK, (i * 5 % 7) / 9.0), WOOD_DARK, light);
        }
        // the head, flat on the planks however the shaft stands: the block, and the bristles spread under it
        box(sink, foot, up, BRISTLES, BRISTLES + BLOCK, side, 4.4, 4.2, ahead, 1.5, 1.2, HEAD, HEAD, light);
        int tufts = 5;
        for (int i = 0; i < tufts; i++) {
            double[] at = new double[3];
            for (int c = 0; c < 3; c++) {
                at[c] = foot[c] + side[c] * (i - (tufts - 1) * 0.5) * 1.72;
            }
            box(sink, at, up, 0.0, BRISTLES, side, 0.95, 0.72, ahead, 1.45, 1.1, i % 2 == 0 ? BRISTLE : FireMesh.mix(BRISTLE, WOOD, 0.14), BRISTLE_TIP, light);
        }
    }

    /**
     * A box about the line from {@code at} along {@code n}, from {@code lo} to {@code hi} along it, {@code u0} and {@code v0} half wide at its
     * foot and {@code u1}, {@code v1} at its top; {@code rgb}, {@code foot} at its lower edge.
     */
    private static void box(FireMesh.Sink sink, double[] at, double[] n, double lo, double hi, double[] u, double u0, double u1, double[] v,
                            double v0, double v1, int rgb, int foot, double light) {
        double[][] low = new double[4][];
        double[][] high = new double[4][];
        for (int i = 0; i < 4; i++) {
            double su = i == 0 || i == 3 ? -1.0 : 1.0;
            double sv = i < 2 ? -1.0 : 1.0;
            low[i] = new double[3];
            high[i] = new double[3];
            for (int c = 0; c < 3; c++) {
                low[i][c] = at[c] + n[c] * lo + u[c] * su * u0 + v[c] * sv * v0;
                high[i][c] = at[c] + n[c] * hi + u[c] * su * u1 + v[c] * sv * v1;
            }
        }
        for (int i = 0; i < 4; i++) {
            int j = (i + 1) % 4;
            double[] face = i % 2 == 0 ? v : u;
            double turn = i == 0 || i == 3 ? -1.0 : 1.0;
            face(sink, low[i], low[j], high[j], high[i], lit(foot, face, turn, light), lit(rgb, face, turn, light));
        }
        face(sink, high[0], high[1], high[2], high[3], lit(rgb, n, 1.0, light), lit(rgb, n, 1.0, light));
        face(sink, low[3], low[2], low[1], low[0], lit(foot, n, -1.0, light), lit(foot, n, -1.0, light));
    }

    private static void face(FireMesh.Sink sink, double[] a, double[] b, double[] c, double[] d, int low, int high) {
        sink.quad(new double[] {a[0], a[1], a[2], b[0], b[1], b[2], c[0], c[1], c[2], d[0], d[1], d[2]},
            new int[] {0xFF000000 | low, 0xFF000000 | low, 0xFF000000 | high, 0xFF000000 | high});
    }

    private static int lit(int rgb, double[] n, double turn, double light) {
        double sun = 0.5 + 0.5 * turn * (n[0] * SUN[0] + n[1] * SUN[1] + n[2] * SUN[2]);
        double shade = (0.55 + 0.45 * sun) * Math.max(0.2, Math.min(1.0, light));
        return (int) Math.round((rgb >> 16 & 255) * shade) << 16 | (int) Math.round((rgb >> 8 & 255) * shade) << 8 | (int) Math.round((rgb & 255) * shade);
    }

    static double[] cross(double[] a, double[] b) {
        return new double[] {a[1] * b[2] - a[2] * b[1], a[2] * b[0] - a[0] * b[2], a[0] * b[1] - a[1] * b[0]};
    }

    static double[] norm(double[] v) {
        double l = Math.max(1.0E-9, Math.sqrt(v[0] * v[0] + v[1] * v[1] + v[2] * v[2]));
        return new double[] {v[0] / l, v[1] / l, v[2] / l};
    }

    static double smooth(double u) {
        double c = Math.max(0.0, Math.min(1.0, u));
        return c * c * (3.0 - 2.0 * c);
    }
}
