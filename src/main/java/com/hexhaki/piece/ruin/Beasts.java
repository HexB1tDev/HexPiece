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
package com.hexhaki.piece.ruin;

import java.util.ArrayList;
import java.util.List;

/** More of the old world's great sculptures (pure): what lived in its seas and in its stories. Each at the origin, its foot on y 0, facing south. */
public final class Beasts {
    private Beasts() {
    }

    static double[] p(double... v) {
        return v;
    }

    /** A sea king carved as it dives through the earth: three arches of its back, its head reared, its tail's fluke at the end. */
    public static Sculpture serpent(long seed) {
        Sculpture s = new Sculpture(seed).worn(0.2, 0.55);
        double[][] way = {{-34, -4, -6, 2.0}, {-30, 7, -5, 2.4}, {-24, 12, -3, 2.9}, {-17, 6, -1, 3.2}, {-13, -5, 0, 3.4}, {-9, 5, 1, 3.6}, {-2, 15, 1, 3.9}, {6, 8, 0, 4.0}, {10, -4, -1, 4.0}, {14, 4, -1, 4.0},
            {17, 17, 0, 3.8}, {17.5, 27, 3, 3.4}, {17, 31, 9, 3.0}};
        s.add(Stone.SEA, Shape.rope(way, 7));
        // the paler belly shows where it arches; the fin runs along its whole back
        List<Shape> fin = new ArrayList<>();
        for (int i = 1; i < way.length - 1; i++) {
            for (int k = 0; k < 3; k++) {
                double t = k / 3.0;
                double x = way[i][0] + (way[i + 1][0] - way[i][0]) * t;
                double y = way[i][1] + (way[i + 1][1] - way[i][1]) * t;
                double z = way[i][2] + (way[i + 1][2] - way[i][2]) * t;
                double dx = way[i + 1][0] - way[i - 1][0];
                double dy = way[i + 1][1] - way[i - 1][1];
                double l = Math.max(0.1, Math.hypot(dx, dy));
                double nx = -dy / l;
                double ny = dx / l;
                double r = way[i][3];
                fin.add(Shape.limb(p(x + nx * (r - 0.6), y + ny * (r - 0.6), z), 0.9, p(x + nx * (r + 3.2) - dx / l * 2.0, y + ny * (r + 3.2) - dy / l * 2.0, z), 0.4));
            }
        }
        s.add(Stone.RED, Shape.join(0.5, fin.toArray(new Shape[0])));
        // the tail
        s.add(Stone.SEA, Shape.rope(new double[][] {{-46, -5, -9, 1.2}, {-47, 5, -9, 1.5}, {-48, 11, -9, 1.2}}, 4), Shape.rope(new double[][] {{-48, 10, -9, 1.3}, {-53, 15, -9, 1.6}, {-57, 15, -9, 0.4}}, 4),
            Shape.rope(new double[][] {{-48, 10, -9, 1.3}, {-44, 16, -9, 1.6}, {-40, 17, -9, 0.4}}, 4));
        // the head: long jaws, a crest of spines
        Sculpture h = new Sculpture(seed);
        Shape skull = Shape.join(1.4, Shape.egg(0, 0, 0, 4.2, 3.7, 4.8), Shape.limb(p(0, 0.6, 3), 3.2, p(0, 0.0, 11.0), 2.0), Shape.limb(p(-2.6, 3.0, 0.4), 1.2, p(-2.5, 2.4, 5.6), 0.8), Shape.limb(p(2.6, 3.0, 0.4), 1.2, p(2.5, 2.4, 5.6), 0.8));
        h.add(Stone.SEA, skull.cut(0.2, Shape.block(0, -2.6, 9.0, 4.4, 1.5, 7.0, 0.4)));
        Turn low = Turn.to(0, -2.0, 0.6).pitch(20);
        h.add(Stone.SEA, Shape.join(1.0, Shape.limb(p(0, -0.9, 0), 2.8, p(0, -0.6, 9.6), 1.6), Shape.egg(0, -1.4, 4, 2.7, 1.2, 5)).cut(0.2, Shape.block(0, 1.4, 5.0, 1.6, 1.8, 5.6, 0.3)).placed(low));
        for (int k = -1; k <= 1; k += 2) {
            for (int i = 0; i < 5; i++) {
                h.add(Stone.BONE, Idols.spike(p(k * (2.7 - 0.24 * i), -1.0, 3.6 + 1.8 * i), 0.6, p(k * (2.6 - 0.24 * i), -3.2 - (i == 4 ? 1.0 : 0), 3.9 + 1.8 * i)));
            }
            h.add(Stone.EMBER, Shape.ball(k * 3.3, 1.5, 4.0, 0.95));
            for (int i = 0; i < 3; i++) {
                h.add(Stone.RED, Shape.limb(p(k * 3.2, 0.5 - i * 1.2, -0.6), 0.9, p(k * (8.4 - i), 3.6 - i * 3.0, -6.0 + i), 0.4));
            }
        }
        for (int i = 0; i < 5; i++) {
            h.add(Stone.RED, Shape.limb(p(0, 2.8, 2.0 - i * 1.4), 0.95, p(0, 7.2 - i * 0.5, -2.4 - i * 2.0), 0.35));
        }
        s.set(h, Turn.to(17, 31.6, 10.0).yaw(8).pitch(10).sized(1.15));
        return s;
    }

    /** A giant of the first warriors, on one knee before its own sword, 34 high, the helmet's horns with it. */
    public static Sculpture giant(long seed) {
        Sculpture s = new Sculpture(seed).worn(0.2, 0.5);
        Shape torso = Shape.join(1.8, Shape.egg(0, 11.0, -1.5, 5.0, 3.6, 4.0), Shape.egg(0, 15.4, -0.6, 5.2, 4.4, 4.0), Shape.egg(0, 20.4, 0.6, 7.0, 4.6, 4.4), Shape.limb(p(0, 23.6, 0.8), 2.6, p(0, 26.4, 1.8), 2.2));
        // the right knee on the ground, the left foot before it
        Shape legs = Shape.join(1.4, Shape.limb(p(-3.0, 10.4, -1.0), 3.3, p(-6.0, 2.6, 2.4), 2.6), Shape.limb(p(-6.0, 2.4, 2.4), 2.4, p(-6.2, 1.8, -8.0), 1.8), Shape.egg(-6.2, 1.8, -10.0, 1.7, 2.0, 2.0),
            Shape.limb(p(3.4, 10.6, 0), 3.3, p(6.8, 11.4, 8.4), 2.7), Shape.limb(p(6.8, 11.2, 8.6), 2.5, p(6.4, 2.0, 7.8), 2.0), Shape.egg(6.4, 1.4, 9.4, 2.1, 1.6, 3.8));
        Shape arms = Shape.join(1.0, Shape.ball(-7.2, 22.6, 0.4, 2.9), Shape.limb(p(-7.6, 22.4, 0.6), 2.4, p(-9.0, 15.8, 4.4), 2.0), Shape.limb(p(-9.0, 15.8, 4.4), 2.0, p(-2.2, 17.2, 11.4), 1.7), Shape.egg(-1.0, 17.4, 12.2, 2.0, 1.8, 1.8),
            Shape.ball(7.2, 22.6, 0.4, 2.9), Shape.limb(p(7.6, 22.4, 0.6), 2.4, p(9.0, 15.8, 4.4), 2.0), Shape.limb(p(9.0, 15.8, 4.4), 2.0, p(2.2, 15.6, 11.6), 1.7), Shape.egg(1.0, 15.4, 12.4, 2.0, 1.8, 1.8));
        s.add(Stone.GREY, legs, torso, arms);
        // mail and belt, the pauldrons, the cloak spread behind
        s.add(Stone.DARK, Shape.ring(0, 12.6, -1.0, 4.6, 1.0), Shape.egg(-7.8, 24.0, 0.2, 3.3, 2.3, 3.3), Shape.egg(7.8, 24.0, 0.2, 3.3, 2.3, 3.3));
        s.add(Stone.SEA, Shape.join(1.0, Shape.limb(p(-5.6, 23.8, -3.0), 1.4, p(-8.6, 1.0, -14.0), 1.8), Shape.limb(p(5.6, 23.8, -3.0), 1.4, p(8.6, 1.0, -14.0), 1.8), Shape.limb(p(0, 24.0, -3.6), 1.6, p(0, 1.0, -16.0), 2.0),
            Shape.limb(p(-2.8, 24.0, -3.4), 1.6, p(-4.4, 1.0, -15.4), 2.0), Shape.limb(p(2.8, 24.0, -3.4), 1.6, p(4.4, 1.0, -15.4), 2.0)));
        // the head bowed, a beard, the horned helmet
        Sculpture h = new Sculpture(seed);
        h.add(Stone.GREY, Shape.join(0.8, Shape.egg(0, 0, 0, 3.6, 4.0, 3.6), Shape.limb(p(0, 0.6, 3.2), 0.9, p(0, -0.8, 4.1), 1.0)));
        h.add(Stone.PALE, Shape.join(0.8, Shape.egg(0, -3.2, 2.2, 3.3, 2.6, 2.0), Shape.limb(p(0, -3.6, 2.6), 2.2, p(0, -8.6, 3.2), 0.9), Shape.limb(p(-1.6, -3.6, 2.4), 1.6, p(-2.0, -7.2, 2.8), 0.7), Shape.limb(p(1.6, -3.6, 2.4), 1.6, p(2.0, -7.2, 2.8), 0.7)));
        h.paint(Stone.NIGHT, Shape.block(-1.7, 0.4, 3.4, 0.9, 0.5, 1.6, 0), Shape.block(1.7, 0.4, 3.4, 0.9, 0.5, 1.6, 0));
        h.add(Stone.BRONZE, Shape.egg(0, 1.9, -0.2, 4.2, 3.4, 4.2).below(p(0, 1.4, 0), p(0, -1, 0)), Shape.limb(p(0, 1.6, 3.6), 0.75, p(0, -0.6, 4.6), 0.6), Shape.limb(p(0, 4.8, 2.6), 0.8, p(0, 4.8, -3.0), 0.8));
        h.add(Stone.BONE, Shape.rope(new double[][] {{3.8, 2.6, 0, 1.3}, {7.0, 3.4, 0.4, 1.1}, {8.8, 6.4, 0.8, 0.85}, {8.4, 9.6, 1.0, 0.35}}, 4).both());
        s.set(h, Turn.to(0, 29.2, 2.8).pitch(18));
        // the sword, its point in the ground, both hands on its hilt
        s.add(Stone.DARK, Shape.block(0, 6.6, 12.4, 1.9, 7.4, 0.7, 0.3), Shape.block(0, 6.6, 12.4, 0.8, 7.6, 1.0, 0.2));
        s.add(Stone.GOLD, Shape.block(0, 14.0, 12.4, 5.2, 0.8, 1.0, 0.3), Shape.ball(0, 20.0, 12.3, 1.4));
        s.add(Stone.DARK, Shape.limb(p(0, 14, 12.4), 0.8, p(0, 19.4, 12.3), 0.8));
        s.add(Stone.GREY, Idols.plinth(12.0, 17.0));
        return s;
    }

    /** What is left of a beast larger than any that lives: its spine, its ribs like a hall's beams, its skull. 90 long. */
    public static Sculpture bones(long seed) {
        Sculpture s = new Sculpture(seed).worn(0.12, 0.2);
        List<Shape> spine = new ArrayList<>();
        double[][] way = {{4, 0.5, -46, 0.8}, {3, 3.0, -36, 1.2}, {1, 11.0, -25, 1.5}, {0, 17.0, -13, 1.7}, {0, 18.0, 0, 1.7}, {0, 15.0, 13, 1.6}, {-1, 9.6, 23, 1.4}};
        spine.add(Shape.rope(way, 6));
        for (int i = 0; i < 24; i++) {
            double[] a = on(way, i / 23.0);
            spine.add(Shape.limb(p(a[0], a[1] + 0.6, a[2]), 0.95, p(a[0], a[1] + 1.4 + a[3] * 1.5, a[2] - 0.8), 0.5));
        }
        s.add(Stone.BONE, Shape.join(0.4, spine.toArray(new Shape[0])));
        for (int i = 0; i < 7; i++) {
            double t = 0.33 + 0.085 * i;
            double[] a = on(way, t);
            double big = Math.sin(Math.PI * (i + 1.4) / 8.6);
            for (int k = -1; k <= 1; k += 2) {
                double luck = Grain.at(seed, i, k, 3);
                double w = 6.0 + 9.5 * big;
                double low = luck < 0.18 ? a[1] * 0.55 : -1.0;
                List<double[]> rib = new ArrayList<>();
                rib.add(p(a[0], a[1], a[2], 1.0));
                rib.add(p(a[0] + k * w * 0.72, a[1] - 0.6, a[2] + 0.6, 0.95));
                rib.add(p(a[0] + k * w, a[1] * 0.55 + low * 0.2, a[2] + 1.4, 0.9));
                if (luck >= 0.18) {
                    rib.add(p(a[0] + k * w * 0.72, -1.0, a[2] + 2.2, 0.75));
                }
                s.add(Stone.BONE, Shape.rope(rib.toArray(new double[0][]), 5));
            }
        }
        Sculpture h = new Sculpture(seed);
        Shape skull = Shape.join(1.6, Shape.egg(0, 0, 0, 5.0, 4.0, 5.4), Shape.limb(p(0, -0.6, 4), 3.3, p(0, -1.6, 13), 2.2), Shape.limb(p(-4.4, 0, 2), 1.4, p(-2.6, -1.4, 9), 1.1), Shape.limb(p(4.4, 0, 2), 1.4, p(2.6, -1.4, 9), 1.1));
        h.add(Stone.BONE, skull.cut(0.4, Shape.egg(-3.8, 1.2, 4.4, 2.0, 1.7, 2.3), Shape.egg(3.8, 1.2, 4.4, 2.0, 1.7, 2.3), Shape.egg(0, 0.4, 13.6, 1.5, 1.3, 2.2), Shape.block(0, -4.4, 8, 6, 1.4, 9, 0)));
        for (int k = -1; k <= 1; k += 2) {
            for (int i = 0; i < 5; i++) {
                h.add(Stone.BONE, Idols.spike(p(k * (3.0 - 0.3 * i), -2.6, 5.0 + 2.0 * i), 0.7, p(k * (2.9 - 0.3 * i), -5.2 - (i == 3 ? 1.4 : 0), 5.2 + 2.0 * i)));
            }
            h.add(Stone.BONE, Shape.rope(new double[][] {{k * 3.4, 2.8, -1.6, 1.4}, {k * 7.0, 5.4, -4.4, 1.2}, {k * 9.6, 4.6, -0.4, 0.9}, {k * 10.4, 3.0, 4.0, 0.35}}, 5));
        }
        s.set(h, Turn.to(-1.5, 6.4, 28.0).yaw(-10).pitch(6).roll(5).sized(1.25));
        s.add(Stone.BONE, Shape.join(0.6, Shape.limb(p(-4.2, 0.2, 32), 1.6, p(-3.6, 0.2, 46), 1.1), Shape.limb(p(3.2, 0.2, 32), 1.6, p(-0.6, 0.2, 46), 1.1)));
        return s;
    }

    /** A point {@code t} (0 to 1) along a way of points. */
    static double[] on(double[][] way, double t) {
        double at = Math.max(0, Math.min(0.99999, t)) * (way.length - 1);
        int i = (int) at;
        double f = at - i;
        double[] o = new double[4];
        for (int k = 0; k < 4; k++) {
            o[k] = way[i][k] + (way[i + 1][k] - way[i][k]) * f;
        }
        return o;
    }

    /** A hand as high as a house, reaching out of the ground, its fingers spread, a ring yet on one. 28 high. */
    public static Sculpture hand(long seed) {
        Sculpture s = new Sculpture(seed).worn(0.16, 0.5);
        Shape palm = Shape.join(1.6, Shape.limb(p(0, -5, -1.0), 4.4, p(0, 5, 0), 3.9), Shape.block(0, 11.0, 0, 6.2, 5.6, 2.7, 2.2), Shape.egg(4.4, 8.6, 1.4, 2.8, 3.8, 2.6));
        double[][] tip = {{-9.6, 24.0}, {-3.9, 28.4}, {2.2, 28.0}, {7.8, 24.6}};
        List<Shape> all = new ArrayList<>();
        all.add(palm);
        for (int i = 0; i < 4; i++) {
            double x = -4.8 + 3.2 * i;
            double k = x + (tip[i][0] - x) * 0.45;
            boolean stub = i == 0;
            all.add(stub ? Shape.limb(p(x, 14.6, 0), 1.7, p(k, 19.0, 0.2), 1.6)
                : Shape.rope(new double[][] {{x, 14.6, 0, 1.75}, {k, 20.4, -0.6, 1.7}, {x + (tip[i][0] - x) * 0.8, tip[i][1] - 3.0, 1.0, 1.55}, {tip[i][0], tip[i][1] - 1.2, 3.8, 1.25}}, 4));
        }
        all.add(Shape.rope(new double[][] {{4.8, 7.6, 1.2, 2.3}, {9.6, 10.6, 2.6, 2.0}, {12.8, 14.6, 3.8, 1.75}, {13.8, 17.6, 5.6, 1.3}}, 4));
        s.add(Stone.GREY, Shape.join(0.5, all.toArray(new Shape[0])));
        s.add(Stone.BRONZE, Shape.ring(0, 0, 0, 4.4, 1.0).placed(Turn.to(0, 3.0, -0.4).pitch(6)));
        s.add(Stone.GOLD, Shape.ring(0, 0, 0, 1.9, 0.7).placed(Turn.to(-2.6, 18.0, -0.3).roll(14)));
        return s;
    }

    /** A black-maned lion couched on its plinth, its jaws open at the sea, 48 long, 32 high. */
    public static Sculpture lion(long seed) {
        Sculpture s = new Sculpture(seed).worn(0.1, 0.2);
        Shape body = Shape.join(2.0, Shape.egg(0, 6.6, -7, 5.2, 5.6, 10.5), Shape.egg(0, 9.4, 1.0, 6.4, 7.4, 6.0), Shape.egg(-4.6, 4.8, -13.4, 3.0, 4.4, 4.6), Shape.egg(4.6, 4.8, -13.4, 3.0, 4.4, 4.6));
        List<Shape> legs = new ArrayList<>();
        for (int k = -1; k <= 1; k += 2) {
            legs.add(Shape.limb(p(k * 5.0, 5.4, 2), 3.2, p(k * 5.4, 2.6, 14), 2.4));
            legs.add(Shape.egg(k * 5.4, 2.2, 16.6, 3.2, 2.5, 3.2));
            legs.add(Shape.limb(p(k * 6.6, 1.6, -11), 1.9, p(k * 6.8, 1.5, -4), 1.7));
        }
        s.add(Stone.PALE, body, Shape.join(1.0, legs.toArray(new Shape[0])));
        for (int k = -1; k <= 1; k += 2) { // the toes parted, the claws
            for (int t = -1; t <= 1; t++) {
                s.add(Stone.PALE, Shape.egg(k * 5.4 + t * 2.1, 1.5, 19.2, 1.1, 1.6, 1.7));
                s.add(Stone.DARK, Shape.block(k * 5.4 + t * 2.1, 0.9, 21.0, 0.5, 0.5, 0.6, 0));
            }
        }
        s.add(Stone.PALE, Shape.rope(new double[][] {{0, 5, -18, 1.4}, {5, 2.4, -20.5, 1.2}, {9.4, 1.6, -15.5, 1.1}, {10.0, 1.4, -10.5, 1.1}}, 5));
        s.add(Stone.DARK, Shape.egg(9.8, 1.8, -8.6, 1.8, 1.8, 2.6));
        // the mane: two wreaths of locks swept back from the face, a third down the chest
        List<Shape> mane = new ArrayList<>();
        mane.add(Shape.egg(0, 19.0, 1.0, 8.6, 9.6, 5.6));
        mane.add(Shape.egg(0, 12.0, 4.0, 6.6, 6.4, 5.0));
        for (int ring = 0; ring < 2; ring++) {
            int n = ring == 0 ? 17 : 15;
            for (int i = 0; i < n; i++) {
                double a = Math.PI * 2 * (i + ring * 0.5) / n;
                double far = ring == 0 ? 11.6 : 9.4;
                double x = Math.sin(a);
                double y = Math.cos(a);
                mane.add(Shape.limb(p(x * 6.0, 19.4 + y * 6.4, 4.0 + ring * 1.8), 2.8, p(x * far, 19.4 + y * (far + 0.4), ring == 0 ? -0.6 : 3.8), 0.8));
            }
        }
        for (int i = -2; i <= 2; i++) {
            mane.add(Shape.limb(p(i * 2.4, 12.6, 7.4), 1.9, p(i * 2.1, 6.2 + Math.abs(i) * 1.4, 8.6 - Math.abs(i) * 0.6), 0.7));
        }
        s.add(Stone.DARK, mane.toArray(new Shape[0]));
        // the face: a flat brow over deep eyes, a long broad nose, the jaws apart
        s.add(Stone.PALE, Shape.join(1.2, Shape.egg(0, 21.0, 6.6, 5.6, 5.4, 4.6), Shape.egg(-3.4, 17.6, 8.4, 2.8, 2.6, 3.0), Shape.egg(3.4, 17.6, 8.4, 2.8, 2.6, 3.0)),
            Shape.join(0.8, Shape.limb(p(0, 23.0, 10.0), 1.7, p(0, 20.4, 14.6), 1.6), Shape.egg(-1.7, 18.6, 13.8, 2.0, 1.8, 2.8), Shape.egg(1.7, 18.6, 13.8, 2.0, 1.8, 2.8)));
        s.add(Stone.PALE, Shape.join(0.6, Shape.egg(0, 13.0, 11.6, 2.9, 1.4, 3.6), Shape.egg(0, 13.6, 8.0, 3.4, 2.0, 2.6)));
        s.add(Stone.PALE, Shape.limb(p(-1.4, 22.6, 12.0), 1.1, p(-5.0, 24.4, 9.8), 1.1), Shape.limb(p(1.4, 22.6, 12.0), 1.1, p(5.0, 24.4, 9.8), 1.1));
        s.add(Stone.DARK, Shape.egg(0, 11.2, 13.4, 1.4, 2.2, 1.4));
        for (int k = -1; k <= 1; k += 2) {
            s.add(Stone.PALE, Shape.egg(k * 5.8, 25.8, 5.6, 1.9, 2.1, 1.2));
            s.paint(Stone.DARK, Shape.block(k * 5.8, 25.8, 7.0, 0.9, 1.0, 0.7, 0));
            s.paint(Stone.NIGHT, Shape.block(k * 3.0, 21.4, 11.4, 1.6, 1.1, 1.6, 0));
            s.add(Stone.GOLD, Shape.block(k * 3.0, 21.4, 11.0, 1.0, 0.6, 0.6, 0));
            s.add(Stone.WHITE, Shape.block(k * 2.0, 16.0, 14.5, 0.5, 1.6, 0.5, 0), Shape.block(k * 1.0, 16.6, 15.5, 0.5, 0.6, 0.5, 0), Shape.block(k * 2.0, 14.6, 13.0, 0.5, 1.0, 0.5, 0));
        }
        s.add(Stone.NIGHT, Shape.block(0, 20.4, 16.0, 1.5, 0.5, 0.7, 0), Shape.block(0, 19.4, 16.2, 0.5, 0.9, 0.6, 0));
        s.paint(Stone.NIGHT, Shape.block(0, 15.4, 10.0, 2.6, 1.0, 4.5, 0));
        s.add(Stone.RED, Shape.block(0, 14.5, 10.6, 0.9, 0.5, 2.4, 0));
        s.add(Stone.PALE, Shape.block(0, -1, 0, 9.5, 1.5, 21.5, 0.2), Shape.block(0, -3.5, 0, 11, 1.8, 23, 0.2));
        return s;
    }
}
