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
 * A warship's gangway (pure): from her deck a few steps up to her rail, over it, and down a plank to the shore. Where it goes over her side
 * and lands is in her own frame (starboard +x, up +y, aft +z), so it is drawn with her and walked along with her. It swings down from
 * upright against her side as she puts it out, and up again before she sails.
 */
public final class Gangway {
    /** Its breadth, its plank's thickness, and the furthest its foot may be from her side (blocks). */
    public static final double WIDTH = 1.7;
    public static final double THICK = 0.16;
    public static final double SPAN = 17.0;
    /** The steepest it may lie (degrees). */
    public static final double STEEPEST = 38.0;
    /** How long it takes to come down or go up (ticks). */
    public static final int LOWERS = 40;
    /** The boarding steps within her rail: none higher than {@link #RISE}, each so deep; and how far past its foot one is ashore (blocks). */
    public static final double RISE = 0.5;
    public static final double TREAD = 0.42;
    public static final double PAST = 1.6;
    /** How far its hinge stands within her side, so its head lies over her rail. */
    public static final double OVER = 0.35;
    /** Between two of them on their way down it (ticks), and their pace (blocks a tick). */
    public static final int APART = 13;
    public static final double PACE = 0.15;

    /** Its head on her rail and its foot on the ground, in her frame, and which side it is on (1 starboard, -1 port). */
    public final int side;
    public final double headX;
    public final double headY;
    public final double headZ;
    public final double footX;
    public final double footY;
    public final double footZ;
    /** Her deck's height at its steps. */
    public final double deckY;

    public Gangway(int side, double headX, double headY, double headZ, double footX, double footY, double footZ, double deckY) {
        this.side = side;
        this.headX = headX;
        this.headY = headY;
        this.headZ = headZ;
        this.footX = footX;
        this.footY = footY;
        this.footZ = footZ;
        this.deckY = deckY;
    }

    /** The height of its walk at her rail: the plank's top. */
    public double top() {
        return this.headY + THICK;
    }

    /** How many boarding steps go up from her deck to it. */
    public int steps() {
        return Math.max(1, (int) Math.ceil((this.top() - this.deckY) / RISE - 1e-6));
    }

    /** How far within its hinge the first of them begins (blocks). */
    public double inboard() {
        return this.steps() * TREAD;
    }

    /** The hinge's place across her (her frame's x): a little within her side. */
    public double hingeX() {
        return this.headX - this.side * OVER;
    }

    /** What a foot meets of it when it is down, in her frame, each {x0, y0, z0, x1, y1, z1}: the steps, and the plank in short level slices. */
    public List<double[]> boxes() {
        List<double[]> out = new ArrayList<>();
        double z0 = this.headZ - WIDTH * 0.5;
        double z1 = this.headZ + WIDTH * 0.5;
        int n = this.steps();
        double hinge = this.hingeX();
        for (int i = 0; i < n; i++) {
            double from = hinge - this.side * TREAD * (n - i);
            out.add(box(from, this.deckY, z0, hinge, this.deckY + (this.top() - this.deckY) * (i + 1) / n, z1));
        }
        double across = Math.abs(this.footX - hinge);
        int slices = Math.max(1, (int) Math.ceil(across / 0.25));
        double foot = this.footY + THICK * 0.5;
        for (int i = 0; i < slices; i++) {
            double a = i / (double) slices;
            double b = (i + 1) / (double) slices;
            double y = this.top() + (foot - this.top()) * (a + b) * 0.5;
            out.add(box(hinge + (this.footX - hinge) * a, y - THICK - 0.3, z0, hinge + (this.footX - hinge) * b, y, z1));
        }
        return out;
    }

    private static double[] box(double x0, double y0, double z0, double x1, double y1, double z1) {
        return new double[] {Math.min(x0, x1), y0, z0, Math.max(x0, x1), y1, z1};
    }

    /** Whether a plank down {@code drop} blocks over {@code across} is too steep to be walked (up as well as down). */
    public static boolean steep(double drop, double across) {
        return Math.toDegrees(Math.atan2(Math.abs(drop), Math.max(0.1, across))) > STEEPEST;
    }

    /**
     * Where a plank from a rail {@code top} high comes down: {how far out, the ground's height}, the nearest place it lies on without being
     * too steep and without the ground before it standing in its way; null if there is none within its reach, or a cliff comes first.
     * {@code ground}: the ground's height so far out (NaN: none to stand on); {@code most}: higher than this is a cliff; {@code dry}: lower
     * is under water, where it comes down only if it reaches nothing dry.
     */
    public static double[] footing(java.util.function.DoubleUnaryOperator ground, double top, double most, double dry) {
        double[] wet = null;
        double steepest = Double.NEGATIVE_INFINITY; // of what lies before: the plank must pass over it
        for (double out = 1.5; out <= SPAN; out += 0.5) {
            double y = ground.applyAsDouble(out);
            if (Double.isNaN(y)) {
                continue;
            }
            if (y > most) {
                return wet;
            }
            double slope = (y - top) / out;
            if (!steep(top - y, out) && slope >= steepest - 0.2 / out) {
                if (y >= dry - 1e-6) {
                    return new double[] {out, y};
                }
                wet = wet == null ? new double[] {out, y} : wet;
            }
            steepest = Math.max(steepest, slope);
        }
        return wet;
    }

    public double length() {
        return Math.hypot(this.footX - this.hingeX(), this.top() - this.footY - THICK * 0.5);
    }

    /** The plank's angle below level when it is down (radians; negative: it goes up to the shore). */
    public double slope() {
        return Math.atan2(this.top() - this.footY - THICK * 0.5, Math.abs(this.footX - this.hingeX()));
    }

    /** How far down it is ({@code 0} upright against her, {@code 1} on the ground) {@code ticks} after it began to come down; it lands with a knock. */
    public static double down(double ticks) {
        double t = Math.max(0.0, Math.min(1.0, ticks / LOWERS));
        double fallen = t * t * (1.6 - 0.6 * t);
        return Math.min(1.0, fallen);
    }

    /** The plank's angle below level (radians) when it is {@code down} of the way down: from upright. */
    public double angle(double down) {
        double up = -Math.toRadians(84.0);
        return up + (this.slope() - up) * Math.max(0.0, Math.min(1.0, down));
    }

    /** The way over it in her frame from the deck to the shore: the deck, the steps, her rail, the plank's foot, and a little past it. */
    public List<double[]> way() {
        List<double[]> out = new ArrayList<>();
        double hinge = this.hingeX();
        out.add(new double[] {hinge - this.side * (this.inboard() + TREAD), this.deckY, this.headZ});
        out.add(new double[] {hinge - this.side * (this.inboard() + TREAD * 0.4), this.deckY, this.headZ});
        out.add(new double[] {hinge - this.side * TREAD * 0.6, this.top(), this.headZ});
        out.add(new double[] {hinge, this.top(), this.headZ});
        out.add(new double[] {this.footX, this.footY + THICK * 0.5, this.footZ});
        out.add(new double[] {this.footX + this.side * PAST, this.footY, this.footZ});
        return out;
    }

    /** The length of a way. */
    public static double length(List<double[]> way) {
        double l = 0.0;
        for (int i = 1; i < way.size(); i++) {
            l += gap(way.get(i - 1), way.get(i));
        }
        return l;
    }

    /** The place {@code s} blocks along a way, into {@code out} (x, y, z, and the way's direction there dx, dz). */
    public static void at(List<double[]> way, double s, double[] out) {
        double left = Math.max(0.0, s);
        for (int i = 1; i < way.size(); i++) {
            double[] a = way.get(i - 1);
            double[] b = way.get(i);
            double l = gap(a, b);
            if (left <= l || i == way.size() - 1) {
                double t = l < 1e-9 ? 1.0 : Math.min(1.0, left / l);
                double flat = Math.max(1e-9, Math.hypot(b[0] - a[0], b[2] - a[2]));
                out[0] = a[0] + (b[0] - a[0]) * t;
                out[1] = a[1] + (b[1] - a[1]) * t;
                out[2] = a[2] + (b[2] - a[2]) * t;
                out[3] = (b[0] - a[0]) / flat;
                out[4] = (b[2] - a[2]) / flat;
                return;
            }
            left -= l;
        }
    }

    private static double gap(double[] a, double[] b) {
        return Math.sqrt((b[0] - a[0]) * (b[0] - a[0]) + (b[1] - a[1]) * (b[1] - a[1]) + (b[2] - a[2]) * (b[2] - a[2]));
    }

    /** As numbers for her clients, and back. */
    public double[] pack() {
        return new double[] {this.side, this.headX, this.headY, this.headZ, this.footX, this.footY, this.footZ, this.deckY};
    }

    public static Gangway unpack(double[] n) {
        return n == null || n.length < 8 ? null : new Gangway(n[0] < 0 ? -1 : 1, n[1], n[2], n[3], n[4], n[5], n[6], n[7]);
    }
}
