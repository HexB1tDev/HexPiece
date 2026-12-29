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
package com.hexhaki.piece.jewel;

import static com.hexhaki.piece.jewel.Smith.CUT;
import static com.hexhaki.piece.jewel.Smith.DIAMOND;
import static com.hexhaki.piece.jewel.Smith.DISC;
import static com.hexhaki.piece.jewel.Smith.EMERALD;
import static com.hexhaki.piece.jewel.Smith.GOLD;
import static com.hexhaki.piece.jewel.Smith.HEART;
import static com.hexhaki.piece.jewel.Smith.LOZENGE;
import static com.hexhaki.piece.jewel.Smith.OLD_GOLD;
import static com.hexhaki.piece.jewel.Smith.ONYX;
import static com.hexhaki.piece.jewel.Smith.PEAR;
import static com.hexhaki.piece.jewel.Smith.PEARL;
import static com.hexhaki.piece.jewel.Smith.PEARL_DROP;
import static com.hexhaki.piece.jewel.Smith.ROUND;
import static com.hexhaki.piece.jewel.Smith.RUBY;
import static com.hexhaki.piece.jewel.Smith.SAPPHIRE;
import static com.hexhaki.piece.jewel.Smith.VELVET;

import com.hexhaki.piece.cosy.DuoProps.Paint;

/**
 * The jewelry of the head and the hands (pure; necklaces: {@link WornArt}): crowns round the brow, earrings, bracelets and rings, each in the
 * frame of the head or the arm that wears it (model pixels: a head is 8 wide with its chin at 0 and its crown at -8, an arm's hand ends at 10).
 */
public final class CrownArt {
    private CrownArt() {
    }

    /**
     * A loop round something square (a head, a wrist) in the level: {@code a} and {@code b} its halves along x and z, its corners cut by {@code cut}. The
     * way round it is counted in halves of a side from the middle of the front: 0 the front, 2 the wearer's left, 4 the back, 6 the right.
     */
    record Loop(double x, double a, double b, double cut) {
        Smith at(Smith s, double u, double y, double out) {
            double w = ((u + 1.0) % 8.0 + 8.0) % 8.0;
            int k = (int) (w / 2.0);
            double v = w - k * 2.0 - 1.0;
            double deep = k % 2 == 0 ? this.b : this.a;
            double half = k % 2 == 0 ? this.a : this.b;
            double nx = k == 1 ? 1 : k == 3 ? -1 : 0;
            double nz = k == 0 ? -1 : k == 2 ? 1 : 0;
            double along = v * half;
            double over = Math.max(0.0, Math.abs(along) - (half - this.cut)) * 0.5;
            double t = along - Math.signum(along) * over;
            double d = deep - over + out;
            // the way along: the front goes to the wearer's left (+x), the left side to the back
            double tx = -nz;
            double tz = nx;
            return s.at(this.x + nx * d + tx * t, y, nz * d + tz * t).axes(new double[] {tx, 0, tz}, new double[] {0, 1, 0}, new double[] {-nx, 0, -nz});
        }

        /** A point {@code out} off the loop. */
        double[] point(double u, double y, double out) {
            double[] keep = new double[3];
            Smith.where(this.at(Smith.NOWHERE, u, y, out), keep);
            return keep;
        }

        /** A band of metal from {@code y0} down to {@code y1}, {@code thick} standing off the loop, in {@code n} pieces from {@code from} to {@code till}. */
        void band(Smith s, int[] tones, double from, double till, double y0, double y1, double thick, int n) {
            double cx = this.x;
            for (int i = 0; i < n; i++) {
                double[] p = this.point(from + (till - from) * i / n, 0, 0);
                double[] q = this.point(from + (till - from) * (i + 1) / n, 0, 0);
                double[] r = this.point(from + (till - from) * i / n, 0, thick);
                double[] t = this.point(from + (till - from) * (i + 1) / n, 0, thick);
                double my = (y0 + y1) / 2;
                double mx = (p[0] + q[0]) / 2;
                double mz = (p[2] + q[2]) / 2;
                s.tone(tones, 0, new double[] {r[0], y0, r[2], t[0], y0, t[2], t[0], y1, t[2], r[0], y1, r[2]}, cx, my, 0);
                s.tone(tones, 0.4, new double[] {p[0], y0, p[2], q[0], y0, q[2], q[0], y1, q[2], p[0], y1, p[2]}, mx * 2 - cx, my, mz * 2);
                s.tone(tones, 0, new double[] {p[0], y0, p[2], q[0], y0, q[2], t[0], y0, t[2], r[0], y0, r[2]}, mx, my, mz);
                s.tone(tones, 0, new double[] {p[0], y1, p[2], q[0], y1, q[2], t[0], y1, t[2], r[0], y1, r[2]}, mx, my, mz);
            }
        }
    }

    // ================================================================================================================ the head

    /** A crown, a tiara or a laurel, in the head's frame; {@code over}: what it goes over (0 hair, 0.7 a helmet). */
    public static void head(Paint to, Jewel jewel, double over) {
        Smith s = new Smith(to);
        double half = 4.92 + over; // (its cut corners still clear of the hair's)
        switch (jewel) {
            case GOLDEN_LAUREL -> {
                Loop l = new Loop(0, half - 0.06, half - 0.06, 0.6);
                for (int side = -1; side <= 1; side += 2) {
                    double[][] stem = new double[15][];
                    for (int i = 0; i < stem.length; i++) {
                        double u = side * (3.9 - 3.5 * i / (stem.length - 1.0));
                        stem[i] = l.point(u, height(u), 0.12);
                    }
                    s.rod(OLD_GOLD, stem, 0.24, 0.16, false);
                    for (int i = 0; i < 9; i++) {
                        double u = side * (3.70 - 3.25 * i / 8.0);
                        for (int up = -1; up <= 1; up += 2) {
                            // each leaf points on toward the brow, one up, one down, a little off the head
                            double k = 1.0 - 0.18 * Math.abs(i - 4) / 4.0;
                            l.at(s, u, height(u) - up * 0.10, 0.18).turn(2, -side * (Math.PI / 2.0 - up * 0.46)).turn(0, 0.10).leaf(i % 2 == 0 ? GOLD : OLD_GOLD, 0.72 * k, 2.35 * k, 0.20);
                        }
                    }
                }
                l.at(s, 0, height(0), 0.1).bead(GOLD, 0, 0, 0, 0.42, 6);
            }
            case SAPPHIRE_TIARA -> {
                Loop l = new Loop(0, half, half, 0.7);
                l.band(s, GOLD, -2.6, 2.6, -7.55, -6.85, 0.34, 18);
                // the open work over it: arches that rise to the middle
                double[][] arches = {{0.0, 0.62, 3.0}, {0.62, 1.15, 2.05}, {1.15, 1.75, 1.45}, {1.75, 2.35, 0.95}};
                for (int side = -1; side <= 1; side += 2) {
                    for (double[] a : arches) {
                        double[][] way = new double[8][];
                        for (int i = 0; i < way.length; i++) {
                            double v = i / (way.length - 1.0);
                            way[i] = l.point(side * (a[0] + (a[1] - a[0]) * v), -7.5 - a[2] * Math.sin(Math.PI * Math.pow(v, 0.75)), 0.15);
                        }
                        s.rod(GOLD, way, 0.26, 0.22, false);
                        l.at(s, side * (a[0] + a[1]) / 2, -7.5 - a[2] * 0.45, 0.12).set(GOLD, a[0] < 0.3 || a[0] > 1.0 && a[0] < 1.3 ? SAPPHIRE : DIAMOND, ROUND, 0, 0, 0, 0.30 + 0.04 * a[2], 0.36 + 0.07 * a[2], 0.4, 0.13);
                        l.at(s, side * a[1], -7.6 - a[2] * 0.42, 0.15).set(GOLD, DIAMOND, LOZENGE, 0, -0.2, 0, 0.30, 0.42, 0.4, 0.12);
                    }
                }
                Smith top = l.at(s, 0, 0, 0.2);
                top.rod(GOLD, new double[][] {{0, -7.4, 0}, {0, -11.3, 0}}, 0.30, 0.22, false);
                top.set(GOLD, SAPPHIRE, ROUND, 0, -9.35, -0.1, 0.72, 1.02, 0.7, 0.22);
                top.set(GOLD, DIAMOND, LOZENGE, 0, -11.6, 0, 0.50, 0.78, 0.5, 0.16);
                for (int i = -4; i <= 4; i++) {
                    l.at(s, i * 0.52, -7.2, 0.34).stone(i % 2 == 0 ? DIAMOND : SAPPHIRE, ROUND, 0, 0, 0, 0.24, 0.24, 0.2, 0.55);
                }
            }
            case RUBY_CROWN -> {
                Loop l = new Loop(0, half, half, 0.7);
                l.band(s, GOLD, 0, 8, -8.75, -6.75, 0.40, 24);
                l.band(s, OLD_GOLD, 0, 8, -7.12, -6.62, 0.66, 24);
                l.band(s, GOLD, 0, 8, -8.95, -8.55, 0.62, 24);
                for (int i = 0; i < 16; i++) { // stones round it, the great ones in the middle of each side
                    double u = i * 0.5;
                    if (i % 4 == 0) {
                        l.at(s, u, -7.85, 0.4).set(GOLD, RUBY, CUT, 0, 0, 0, 0.72, 0.58, 0.55, 0.16);
                    } else {
                        l.at(s, u, -7.85, 0.4).set(GOLD, i % 2 == 0 ? DIAMOND : RUBY, ROUND, 0, 0, 0, 0.36, 0.36, 0.4, 0.12);
                    }
                }
                // the velvet cap, gathered to the middle
                double[][] rows = {{0.93, -8.7}, {0.97, -10.0}, {0.80, -11.3}, {0.42, -12.2}, {0.0, -12.45}};
                int n = 16;
                for (int k = 0; k + 1 < rows.length; k++) {
                    for (int i = 0; i < n; i++) {
                        double[] p = l.point(8.0 * i / n, 0, -0.2);
                        double[] q = l.point(8.0 * (i + 1) / n, 0, -0.2);
                        double g = rows[k][0];
                        double h = rows[k + 1][0];
                        s.tone(VELVET, i % 2 == 0 ? -0.3 : 0.5, new double[] {p[0] * g, rows[k][1], p[2] * g, q[0] * g, rows[k][1], q[2] * g, q[0] * h, rows[k + 1][1], q[2] * h, p[0] * h, rows[k + 1][1], p[2] * h}, 0, -8, 0);
                    }
                }
                for (int i = 0; i < 8; i++) { // eight half arches over it to the orb
                    boolean great = i % 2 == 0;
                    double[] f = l.point(i, 0, 0.15);
                    double[][] way = {{f[0], -8.9, f[2]}, {f[0] * 1.03, -10.4, f[2] * 1.03}, {f[0] * 0.90, -11.8, f[2] * 0.90}, {f[0] * 0.5, -12.75, f[2] * 0.5}, {0, -12.9, 0}};
                    if (great) {
                        s.rod(GOLD, way, 0.42, 0.34, false);
                        for (int k = 1; k < 4; k++) {
                            s.bead(PEARL, way[k][0] * 1.04, way[k][1] - 0.18, way[k][2] * 1.04, 0.26, 5);
                        }
                        l.at(s, i, -9.9, 0.55).set(GOLD, RUBY, LOZENGE, 0, 0, 0, 0.42, 0.62, 0.45, 0.16);
                    } else {
                        s.rod(GOLD, new double[][] {{f[0], -8.9, f[2]}, {f[0] * 1.08, -10.6, f[2] * 1.08}}, 0.40, 0.24, false);
                        s.bead(GOLD, f[0] * 1.10, -11.0, f[2] * 1.10, 0.52, 6);
                    }
                }
                s.bead(GOLD, 0, -13.55, 0, 0.85, 8);
                s.bead(RUBY, 0, -14.5, 0, 0.40, 6);
            }
            case TRIDENT_CROWN -> {
                Loop l = new Loop(0, half, half, 0.7);
                l.band(s, OLD_GOLD, 0, 8, -8.75, -6.75, 0.38, 24);
                l.band(s, GOLD, 0, 8, -7.05, -6.60, 0.62, 24);
                for (int i = 0; i < 16; i++) { // green stones between waves of gold
                    double u = i * 0.5;
                    l.at(s, u, -7.8, 0.36).set(GOLD, EMERALD, LOZENGE, 0, 0, 0, i % 2 == 0 ? 0.56 : 0.30, i % 2 == 0 ? 0.74 : 0.42, 0.5, 0.17);
                }
                double[] up = {0.0, 2.3, 3.3, 2.1, 2.9, 2.1, 2.7, 2.1};
                for (int i = 1; i < 16; i++) {
                    if (i == 8) {
                        continue;
                    }
                    double u = i * 0.5;
                    int from = Math.min(i, 16 - i);
                    double tall = up[from] + 0.6;
                    Smith at = l.at(s, u, -8.45, 0.12).turn(0, 0.12).turn(2, (i < 8 ? 1 : -1) * (from % 2 == 0 ? 0.05 : 0.22));
                    at.leaf(from % 2 == 0 ? GOLD : OLD_GOLD, from % 2 == 0 ? 0.72 : 0.52, tall, 0.22);
                }
                l.at(s, 4, -8.45, 0.12).turn(0, 0.12).leaf(GOLD, 0.8, 3.2, 0.22);
                trident(l.at(s, 0, -8.2, 0.36), 1.0);
                l.at(s, 0, -7.85, 0.42).set(GOLD, EMERALD, LOZENGE, 0, 0, 0, 0.92, 1.12, 0.7, 0.22);
            }
            default -> {
            }
        }
    }

    /** How high the laurel lies: lowest over the ears, up to the brow and the back. */
    private static double height(double u) {
        return -6.9 - 0.5 * Math.abs(Math.abs(u) - 2.0) / 2.0;
    }

    private static void trident(Smith s, double k) {
        s.rod(GOLD, new double[][] {{0, 0, 0}, {0, -2.6 * k, 0}}, 0.34 * k, 0.30 * k, false);
        s.at(0, -2.4 * k, 0).leaf(GOLD, 0.52 * k, 3.1 * k, 0.24 * k);
        for (int side = -1; side <= 1; side += 2) {
            s.rod(GOLD, new double[][] {{0, -1.9 * k, 0}, {side * 0.95 * k, -2.0 * k, 0}, {side * 1.45 * k, -2.55 * k, 0}, {side * 1.42 * k, -3.5 * k, 0}}, 0.30 * k, 0.24 * k, false);
            s.at(side * 1.42 * k, -3.2 * k, 0).leaf(GOLD, 0.44 * k, 1.7 * k, 0.2 * k);
        }
        s.set(GOLD, DIAMOND, LOZENGE, 0, -1.95 * k, -0.3 * k, 0.26 * k, 0.36 * k, 0.35 * k, 0.12 * k);
    }

    // ================================================================================================================ the ears

    /** How far what hangs from an ear is turned from facing aside to facing forward (radians): to the front, and a little outward. */
    private static final double FORWARD = 1.36;

    /**
     * An earring on each ear, in the head's frame; {@code down}: which way is down there (whatever way the head is turned they hang straight), {@code over}
     * as {@link #head}'s.
     */
    public static void ears(Paint to, Jewel jewel, double[] down, double over) {
        for (int side = -1; side <= 1; side += 2) {
            // never into the head: what would swing through the cheek stays before it
            double dx = side * Math.max(0.0, side * down[0]);
            double[] y = Smith.unit(dx, Math.max(0.15, down[1]), down[2]);
            double[] in = {-side, 0, 0};
            double d = in[0] * y[0];
            double[] z = Smith.unit(in[0] - y[0] * d, -y[1] * d, -y[2] * d);
            double[] x = {y[1] * z[2] - y[2] * z[1], y[2] * z[0] - y[0] * z[2], y[0] * z[1] - y[1] * z[0]};
            Smith ear = new Smith(to).at(side * (4.55 + over), -3.1, 0.3);
            Smith s = ear.axes(x, y, z);
            switch (jewel) {
                case GOLD_HOOPS -> { // a fat crescent of polished gold on a wire, its round to the front, clear of the cheek
                    s.bead(GOLD, 0, 0, -0.05, 0.20, 6);
                    s.rod(GOLD, new double[][] {{0, 0, 0}, {0, -0.16, -0.45}, {0, -0.14, -0.95}, {0, 0.02, -1.32}}, 0.12, 0.12, false);
                    Smith h = s.at(0, 0, -1.32).turn(1, side * FORWARD);
                    h.bead(GOLD, 0, 0.02, 0, 0.19, 6);
                    h.hoop(GOLD, -0.35, 1.22, 0.96, 1.20, 0.11, 0.31, 20, 8);
                }
                case EMERALD_EARRING -> {
                    s.bead(GOLD, 0, 0.05, -0.1, 0.48, 6);
                    s.rod(GOLD, new double[][] {{0, 0.1, -0.2}, {0, 0.08, -0.45}, {0, 0.35, -0.60}, {0, 0.95, -0.61}}, 0.12, 0.12, false);
                    s.at(0, 0, -0.61).turn(1, side * FORWARD).set(GOLD, EMERALD, PEAR, 0, 2.0, 0, 0.53, 1.02, 0.55, 0.13); // its stone to the front, close to the cheek
                }
                case PEARL_EARRINGS -> { // a stud flat on the ear, two links straight down from it, and the pearl in its cap, close to the cheek
                    ear.axes(new double[] {0, 0, side}, new double[] {0, 1, 0}, new double[] {-side, 0, 0}).set(GOLD, DIAMOND, ROUND, 0, -0.12, 0.06, 0.25, 0.25, 0.22, 0.13);
                    s.rod(GOLD, new double[][] {{0, 0.10, 0.0}, {0, 0.16, -0.24}, {0, 0.30, -0.42}}, 0.07, 0.07, false);
                    Smith p = s.at(0, 0, -0.44);
                    p.hoop(GOLD, -0.2, 0.40, 0.11, 0.18, 0.055, 0.055, 10, 4);
                    p.at(0, 0.27, 0).turn(1, 1.5708).hoop(GOLD, -0.2, 0.40, 0.11, 0.18, 0.055, 0.055, 10, 4);
                    p.bead(GOLD, 0, 0.85, 0, 0.12, 6);
                    p.cap(GOLD, -0.3, 0, 0.88, 0, 0.10, 0.36, 0.22, 8);
                    p.orb(PEARL_DROP, 0.05, 0, 1.48, 0, 0.54);
                }
                case WING_EAR_CUFF -> { // it lies on the ear and does not swing
                    Smith e = ear.axes(new double[] {0, 0, side}, new double[] {0, 1, 0}, new double[] {-side, 0, 0});
                    for (int k = 0; k < 6; k++) { // feathers up and back
                        e.at(side * (0.1 + k * 0.05), 0.5 - k * 0.42, -0.1 - 0.05 * k).turn(2, side * (1.22 - k * 0.17)).leaf(k % 2 == 0 ? GOLD : OLD_GOLD, 0.42, 2.0 + k * 0.30, 0.14);
                    }
                    e.rod(GOLD, new double[][] {{0, 1.3, -0.1}, {-side * 0.35, 0.3, -0.2}, {-side * 0.25, -0.9, -0.2}, {side * 0.25, -1.9, -0.2}}, 0.36, 0.22, false);
                    e.set(GOLD, SAPPHIRE, ROUND, 0, 1.05, -0.15, 0.46, 0.60, 0.5, 0.16);
                    e.set(GOLD, SAPPHIRE, ROUND, side * 0.15, -0.15, -0.3, 0.28, 0.28, 0.4, 0.12);
                    e.set(GOLD, SAPPHIRE, ROUND, side * 0.35, -1.0, -0.4, 0.24, 0.24, 0.4, 0.12);
                }
                default -> {
                }
            }
        }
    }

    // ================================================================================================================ the hands

    /** Down the arm: where a bracelet is. */
    private static final double WRIST = 7.35;

    /** A bracelet on an arm whose middle is {@code mid} aside and that is {@code half} to each side (model pixels), {@code right}: the right one. */
    public static void wrist(Paint to, Jewel jewel, double mid, double half, boolean right) {
        Smith s = new Smith(to);
        Loop l = new Loop(mid, half + 0.45, 2.45, 0.3);
        double out = right ? 6.0 : 2.0; // the back of the hand
        switch (jewel) {
            case SUN_CUFF -> {
                double gap = out + 4.0;
                l.band(s, OLD_GOLD, gap + 0.45, gap + 7.55, WRIST - 1.15, WRIST + 1.15, 0.28, 20);
                l.band(s, GOLD, gap + 0.45, gap + 7.55, WRIST - 1.35, WRIST - 0.95, 0.48, 20);
                l.band(s, GOLD, gap + 0.45, gap + 7.55, WRIST + 0.95, WRIST + 1.35, 0.48, 20);
                Smith at = l.at(s, out, WRIST, 0.28);
                for (int i = 0; i < 12; i++) {
                    at.turn(2, 2.0 * Math.PI * i / 12).at(0, -0.40, -0.03).leaf(GOLD, 0.16, i % 2 == 0 ? 0.72 : 0.5, 0.06);
                }
                at.bead(GOLD, 0, 0, -0.1, 0.52, 8);
            }
            case RUBY_BANGLE -> {
                double[][] way = new double[25][];
                for (int i = 0; i < way.length; i++) {
                    double u = out + 0.42 + 7.16 * i / (way.length - 1.0);
                    way[i] = l.point(u, WRIST + 0.35 * Math.cos(Math.PI * (u - out) / 4.0) - 0.1, 0.12);
                }
                s.rod(GOLD, way, 0.50, 0.50, true);
                for (int side = -1; side <= 1; side += 2) {
                    Smith at = l.at(s, out + side * 0.40, WRIST + 0.25, 0.22);
                    at.bead(GOLD, 0, 0, 0.1, 0.70, 6);
                    at.bead(RUBY, -side * 0.08, 0, -0.32, 0.55, 8);
                }
            }
            case EMERALD_BRACELET -> {
                l.band(s, OLD_GOLD, 0, 8, WRIST - 0.55, WRIST + 0.55, 0.12, 20);
                for (int i = 0; i < 12; i++) {
                    double u = out + i * 8.0 / 12.0;
                    Smith at = l.at(s, u, WRIST, 0.12);
                    if (i % 2 == 0) {
                        at.set(GOLD, EMERALD, CUT, 0, 0, 0, 0.60, 0.78, 0.55, 0.2);
                    } else {
                        at.box(GOLD, -0.2, -0.62, -0.38, 0.2, 0.62, 0);
                    }
                }
            }
            case DIAMOND_BRACELET -> {
                l.band(s, GOLD, 0, 8, WRIST - 0.42, WRIST + 0.42, 0.12, 20);
                for (int i = 0; i < 14; i++) {
                    l.at(s, out + i * 8.0 / 14.0, WRIST, 0.1).set(GOLD, DIAMOND, ROUND, 0, 0, 0, 0.52, 0.52, 0.55, 0.15);
                }
            }
            default -> {
            }
        }
    }

    /** A ring on a finger of a hand, as {@link #wrist}. */
    public static void ring(Paint to, Jewel jewel, double mid, double half, boolean right) {
        Loop l = new Loop(mid, half, 2.0, 0.01);
        // the finger next to the foremost, on the hand's outer side
        Smith s = l.at(new Smith(to), (right ? 6.0 : 2.0) + (right ? 0.34 : -0.34), 8.85, 0.0).size(1.12);
        if (jewel == Jewel.DRAGON_RING) {
            dragon(s);
            return;
        }
        double wide = jewel == Jewel.GOLD_BAND ? 0.50 : 0.36;
        hoop(s, jewel == Jewel.ANCHOR_SIGNET || jewel == Jewel.SKULL_RING ? OLD_GOLD : GOLD, wide);
        switch (jewel) {
            case ANCHOR_SIGNET -> {
                s.plate(GOLD, DISC, 0, 0, -0.55, 0.98, 0.98, 0.35);
                s.plate(ONYX, DISC, 0, 0, -0.88, 0.76, 0.76, 0.05);
                double z = -0.98;
                s.box(GOLD, -0.07, -0.42, z, 0.07, 0.52, z + 0.08);
                s.box(GOLD, -0.26, -0.28, z, 0.26, -0.16, z + 0.08);
                s.rod(GOLD, new double[][] {{-0.44, 0.12, z}, {-0.26, 0.42, z}, {0, 0.54, z}, {0.26, 0.42, z}, {0.44, 0.12, z}}, 0.10, 0.10, false);
            }
            case EMERALD_RING -> s.set(GOLD, EMERALD, CUT, 0, 0, -0.5, 0.76, 0.68, 0.72, 0.2);
            case SAPPHIRE_RING -> {
                for (int i = 0; i < 10; i++) {
                    s.bead(GOLD, Math.sin(i * Math.PI / 5) * 0.66, Math.cos(i * Math.PI / 5) * 0.86, -0.62, 0.17, 4);
                }
                s.set(GOLD, SAPPHIRE, ROUND, 0, 0, -0.5, 0.56, 0.76, 0.75, 0.12);
            }
            case SKULL_RING -> {
                Smith k = s.at(0, -0.05, -0.75);
                k.egg(GOLD, 0, -0.12, 0, 0.72, 0.68, 0.55, 8);
                k.box(GOLD, -0.38, 0.30, -0.46, 0.38, 0.76, 0.1);
                for (int side = -1; side <= 1; side += 2) {
                    k.bead(RUBY, side * 0.29, -0.06, -0.42, 0.20, 6);
                }
                for (int i = -1; i <= 1; i++) {
                    k.face(OLD_GOLD[4], new double[] {i * 0.18 - 0.03, 0.42, -0.475, i * 0.18 + 0.03, 0.42, -0.475, i * 0.18 + 0.03, 0.74, -0.475, i * 0.18 - 0.03, 0.74, -0.475}, 0, 0, 0);
                }
            }
            case RUBY_HEART_RING -> s.set(GOLD, RUBY, HEART, 0, 0.02, -0.5, 0.88, 0.84, 0.8, 0.2);
            case DIAMOND_SOLITAIRE -> {
                for (int i = 0; i < 4; i++) {
                    double a = Math.PI / 4 + i * Math.PI / 2;
                    s.rod(GOLD, new double[][] {{Math.cos(a) * 0.25, Math.sin(a) * 0.25, -0.45}, {Math.cos(a) * 0.70, Math.sin(a) * 0.70, -1.15}}, 0.14, 0.10, false);
                }
                s.stone(DIAMOND, ROUND, 0, 0, -1.0, 0.80, 0.80, 0.42, 0.55);
                s.stone(DIAMOND, ROUND, 0, 0, -1.0, 0.80, 0.80, -0.5, 0.2);
            }
            default -> {
            }
        }
    }

    /** The band about the finger, as it stands out of the hand: a low arch, {@code wide} up and down. */
    private static void hoop(Smith s, int[] tones, double wide) {
        double[][] way = {{-0.84, 0.12}, {-0.78, -0.24}, {-0.52, -0.52}, {-0.18, -0.66}, {0.18, -0.66}, {0.52, -0.52}, {0.78, -0.24}, {0.84, 0.12}};
        for (int i = 0; i + 1 < way.length; i++) {
            double[] a = way[i];
            double[] b = way[i + 1];
            s.tone(tones, i == 2 ? -0.9 : 0, new double[] {a[0], -wide, a[1], b[0], -wide, b[1], b[0], wide, b[1], a[0], wide, a[1]}, 0, 0, 0.3);
            for (int side = -1; side <= 1; side += 2) {
                s.tone(tones, 0.2, new double[] {a[0], side * wide, a[1], b[0], side * wide, b[1], b[0] * 0.75, side * wide, 0.12, a[0] * 0.75, side * wide, 0.12}, 0, 0, 0);
            }
        }
    }

    /** The dragon that winds about the finger, its head on it. */
    private static void dragon(Smith s) {
        double[][] body = new double[13][];
        for (int i = 0; i < body.length; i++) {
            double a = -1.35 + 2.7 * i / (body.length - 1.0);
            body[i] = new double[] {Math.sin(a) * 0.82, 0.50 - 0.35 * i / (body.length - 1.0) + 0.1 * Math.sin(i * 1.4), -Math.cos(a) * 0.62};
        }
        s.rod(GOLD, body, 0.30, 0.40, true);
        for (double[] p : body) {
            p[1] -= 0.55;
        }
        s.rod(OLD_GOLD, body, 0.34, 0.30, true);
        Smith h = s.at(0.05, -0.05, -0.85).turn(2, 0.35);
        h.egg(GOLD, 0.1, -0.1, 0, 0.52, 0.42, 0.42, 6);
        h.box(GOLD, -0.78, -0.18, -0.34, -0.1, 0.10, 0.2); // the snout
        h.box(OLD_GOLD, -0.66, 0.16, -0.26, 0.0, 0.30, 0.2); // the jaw
        h.bead(EMERALD, -0.10, -0.22, -0.36, 0.14, 5);
        for (int i = 0; i < 3; i++) { // horns and mane, swept back
            h.at(0.32, -0.28 + i * 0.26, -0.15).turn(2, 1.05 + i * 0.35).leaf(GOLD, 0.16, 1.05 - i * 0.2, 0.08);
        }
    }
}
