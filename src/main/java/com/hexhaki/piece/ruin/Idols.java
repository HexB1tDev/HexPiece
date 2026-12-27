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

/** The sculptures of the old world (pure), each whole and standing at the origin, its foot on y 0, its face to the south. {@link Ruin} breaks them. */
public final class Idols {
    private Idols() {
    }

    static double[] p(double... v) {
        return v;
    }

    /** A spike from {@code a} to {@code b}, {@code r} thick at its root. */
    static Shape spike(double[] a, double r, double[] b) {
        return Shape.limb(a, r, b, 0.28);
    }

    /** The laughing sun's face, a pixel a block: d dark, k the depth of the mouth, w teeth, r the tongue. 14 by 12. */
    static final String[] LAUGH = {
        "..............",
        "..ddd....ddd..",
        ".dd.dd..dd.dd.",
        ".d...d..d...d.",
        "..............",
        "d............d",
        "dwwwwwwwwwwwwd",
        "dwwwwwwwwwwwwd",
        ".dkkkkkkkkkkd.",
        ".dkkrrrrrrkkd.",
        "..dkrrrrrrkd..",
        "...dddddddd..."};

    /** The pixels {@code c} of a face drawn on what faces south: each {@code px} wide, the rows' middle at x, their top at {@code top}, from z0 to z1. */
    static Shape stamp(String[] rows, char c, double px, double x, double top, double z0, double z1) {
        List<Shape> of = new ArrayList<>();
        for (int r = 0; r < rows.length; r++) {
            int w = rows[r].length();
            for (int i = 0; i < w; i++) {
                int from = i;
                while (i < w && rows[r].charAt(i) == c) {
                    i++;
                }
                if (i > from) {
                    of.add(Shape.block(x + ((from + i) * 0.5 - w * 0.5) * px, top - (r + 0.5) * px, (z0 + z1) * 0.5, (i - from) * 0.5 * px, 0.5 * px, (z1 - z0) * 0.5, 0));
                }
            }
        }
        return Shape.join(0.0, of.toArray(new Shape[0]));
    }

    /** An upright round slab facing south: its middle (x, y), its radius, from z0 to z1. */
    static Shape disc(double x, double y, double r, double z0, double z1) {
        return Shape.drum(0, 0, z0, z1, r, r).placed(Turn.to(x, y, 0).pitch(90));
    }

    /** A plinth of three steps under something, its top at y 0. */
    static Shape[] plinth(double rx, double rz) {
        return new Shape[] {Shape.block(0, -0.75, 0, rx, 0.75, rz, 0.1), Shape.block(0, -2.0, 0, rx + 1.2, 0.75, rz + 1.2, 0.1),
            Shape.block(0, -4.0, 0, rx + 2.4, 1.5, rz + 2.4, 0.1)};
    }

    /** The laughing sun's head alone, its neck's root at the origin, its face to the south, 15 wide and 24 high with its hair of flames. */
    static Sculpture sunHead(long seed) {
        Sculpture s = new Sculpture(seed).worn(0.1, 0.3);
        Shape head = Shape.join(0.8, Shape.block(0, 9.0, 1.0, 7.5, 7.5, 7.0, 3.4), Shape.egg(-7.9, 8.6, 0.4, 1.7, 2.8, 2.0), Shape.egg(7.9, 8.6, 0.4, 1.7, 2.8, 2.0));
        Shape dark = stamp(LAUGH, 'd', 1.0, 0, 15.0, 6.0, 12);
        Shape deep = Shape.join(0.0, stamp(LAUGH, 'k', 1.0, 0, 15.0, 5.0, 12), stamp(LAUGH, 'r', 1.0, 0, 15.0, 6.0, 12));
        s.add(Stone.PALE, head.cut(0.0, stamp(LAUGH, 'd', 1.0, 0, 15.0, 7.0, 12), stamp(LAUGH, 'w', 1.0, 0, 15.0, 7.0, 12), deep), Shape.block(0, 10.5, 8.2, 1.0, 0.5, 0.8, 0.0));
        s.paint(Stone.NIGHT, dark, stamp(LAUGH, 'k', 1.0, 0, 15.0, 3.0, 12));
        s.paint(Stone.RED, stamp(LAUGH, 'r', 1.0, 0, 15.0, 3.0, 12));
        s.paint(Stone.MARBLE, stamp(LAUGH, 'w', 1.0, 0, 15.0, 5.0, 12));
        // the hair: locks that stand up like flames and lean the way of the wind
        double[][] lock = {{-7.6, 13.0, 4.0, -12.4, 19.0}, {-5.6, 15.4, 5.0, -8.6, 23.4}, {-2.6, 16.4, 5.4, -3.2, 24.0}, {1.0, 16.6, 5.4, 2.4, 26.4}, {4.2, 16.0, 5.2, 7.4, 23.4}, {7.2, 13.6, 4.2, 12.4, 20.6},
            {-6.8, 14.8, 0.0, -13.4, 24.0}, {-3.2, 17.0, 0.0, -6.6, 28.6}, {0.6, 17.6, 0.0, 0.4, 31.0}, {4.0, 17.0, 0.0, 8.2, 28.0}, {7.2, 14.4, 0.0, 14.0, 24.8}, {-8.2, 10.0, -1.0, -14.6, 14.6}, {8.2, 10.0, -1.0, 15.0, 15.0},
            {-7.4, 5.4, -2.0, -12.0, 6.6}, {7.4, 5.4, -2.0, 12.0, 6.6}};
        List<Shape> locks = new ArrayList<>();
        for (double[] h : lock) {
            double mx = h[0] + (h[3] - h[0]) * 0.62;
            double my = h[1] + (h[4] - h[1]) * 0.42;
            locks.add(Shape.rope(new double[][] {{h[0], h[1], h[2] * 0.8, 2.7}, {mx, my, h[2] * 0.6 - 0.6, 2.0}, {h[3], h[4], h[2] * 0.4 - 1.6, 0.45}}, 4));
        }
        locks.add(Shape.egg(0, 11.0, -1.4, 8.6, 7.6, 7.4).cut(0.0, Shape.block(0, 8.2, 7.0, 9.6, 6.6, 6.0, 0.0)));
        s.add(Stone.WHITE, Shape.join(0.5, locks.toArray(new Shape[0])).cut(0.0, Shape.block(0, 8.6, 13.4, 8.0, 6.4, 6.0, 0.0)));
        s.bare(Shape.block(0, 9.0, 8.0, 9.0, 8.0, 4.0, 0.0));
        return s;
    }

    /** An open hand at (x, y, z), its palm to the south, its fingers up and spread, leaning {@code lean} degrees to the east. */
    static Shape palm(double x, double y, double z, double lean) {
        Shape[] of = new Shape[6];
        of[0] = Shape.block(0, 1.0, 0, 1.7, 1.6, 0.9, 0.5);
        for (int i = 0; i < 4; i++) {
            double a = (i - 1.5) * 0.95;
            of[i + 1] = Shape.limb(p(a, 2.2, 0), 0.6, p(a * 1.75, 5.2 - Math.abs(i - 1.6) * 0.7, 0.3), 0.55);
        }
        of[5] = Shape.limb(p(lean > 0 ? -1.4 : 1.4, 0.6, 0), 0.65, p(lean > 0 ? -3.4 : 3.4, 2.6, 0.4), 0.55);
        return Shape.join(0.2, of).placed(Turn.to(x, y, z).roll(-lean));
    }

    /** The sun's own wheel, upright about the origin, facing south: a rim of gold and pale stone one can see the sky through, sixteen rays. 58 across. */
    static Sculpture sunWheel(long seed) {
        Sculpture s = new Sculpture(seed).worn(0.1, 0.3);
        Turn up = Turn.NONE.pitch(90);
        s.add(Stone.PALE, Shape.drum(0, 0, -1.0, 1.0, 20.5, 20.5).cut(0.0, Shape.drum(0, 0, -3, 3, 17.0, 17.0)).placed(up));
        List<Shape> rays = new ArrayList<>();
        List<Shape> spokes = new ArrayList<>();
        for (int i = 0; i < 16; i++) {
            double a = Math.PI * 2 * i / 16;
            double far = i % 2 == 0 ? 29.0 : 25.0;
            rays.add(Shape.limb(p(Math.sin(a) * 20.0, Math.cos(a) * 20.0, 0), 2.4, p(Math.sin(a) * far, Math.cos(a) * far, 0), 0.45));
            if (i % 2 == 0) {
                spokes.add(Shape.limb(p(0, 0, 0), 1.0, p(Math.sin(a) * 18.0, Math.cos(a) * 18.0, 0), 1.0));
            }
        }
        s.add(Stone.PALE, spokes.toArray(new Shape[0]));
        s.add(Stone.GOLD, rays.toArray(new Shape[0]));
        s.add(Stone.GOLD, Shape.ring(0, 0, 0, 17.2, 1.0).placed(up));
        return s;
    }

    /** The sun god, dancing on a drum: a knee thrown up, both arms to the sky, laughing, the sun's own wheel behind the head. 58 across, 76 high. */
    public static Sculpture sun(long seed) {
        Sculpture s = new Sculpture(seed).worn(0.1, 0.3);
        s.set(sunWheel(seed), Turn.to(0, 47.0, -7.0));
        s.set(dancer(seed), Turn.NONE);
        s.set(sunHead(seed + 1), Turn.to(0, 40.0, 0.0));
        return s;
    }

    /** The dancer without a head, on the drum. */
    static Sculpture dancer(long seed) {
        Sculpture s = new Sculpture(seed).worn(0.1, 0.3);
        // the body, half as large again as it was modelled, standing on the drum
        Turn on = Turn.to(0, 6.0, 0).sized(1.25);
        Shape body = Shape.join(1.4, Shape.egg(0, 15.2, 0, 3.6, 2.7, 2.8), Shape.egg(0, 18.4, 0.1, 3.1, 3.0, 2.4), Shape.egg(-1.9, 22.4, 0.7, 3.0, 2.9, 2.6), Shape.egg(1.9, 22.4, 0.7, 3.0, 2.9, 2.6), Shape.limb(p(-3.6, 24.2, 0), 1.9, p(3.6, 24.2, 0), 1.9),
            Shape.limb(p(0, 25, 0), 1.9, p(0, 28.4, 0.2), 1.8));
        Shape arms = Shape.join(0.8, Shape.limb(p(-4.6, 24.2, 0), 1.9, p(-10.4, 23.4, 1.0), 1.45), Shape.limb(p(-10.4, 23.4, 1.0), 1.5, p(-13.6, 29.0, 2.2), 1.15),
            Shape.limb(p(4.6, 24.2, 0), 1.9, p(10.6, 22.0, 1.4), 1.45), Shape.limb(p(10.6, 22.0, 1.4), 1.5, p(15.0, 26.6, 3.0), 1.15));
        Shape legs = Shape.join(1.0, Shape.limb(p(1.7, 14.4, 0), 2.9, p(2.9, 7.4, 1.4), 2.5), Shape.limb(p(-1.9, 14.8, 0.4), 2.9, p(-7.6, 17.4, 4.2), 2.5));
        Shape shins = Shape.join(0.8, Shape.limb(p(2.9, 7.4, 1.4), 1.6, p(1.6, 1.8, -0.2), 1.3), Shape.egg(1.7, 0.95, 1.2, 1.8, 1.2, 3.2), Shape.limb(p(-7.6, 17.0, 4.2), 1.6, p(-6.2, 10.4, 5.0), 1.3),
            Shape.egg(-6.0, 9.4, 6.2, 1.7, 1.2, 3.0));
        s.add(Stone.PALE, shins.placed(on), body.placed(on), arms.placed(on));
        s.add(Stone.PALE, palm(-13.9, 29.8, 2.2, -14).placed(on), palm(15.6, 27.2, 3.0, 24).placed(on));
        s.add(Stone.WHITE, legs.placed(on), Shape.ring(0, 0, 0, 1.8, 1.0).placed(on.of(Turn.to(2.7, 6.6, 1.3).pitch(-10))), Shape.ring(0, 0, 0, 1.8, 1.0).placed(on.of(Turn.to(-7.6, 16.0, 4.3).pitch(6))));
        s.add(Stone.GOLD, Shape.ring(0, 0, 0, 3.1, 0.8).placed(on.of(Turn.to(0, 16.9, 0.1).roll(-4))), Shape.rope(new double[][] {{3.0, 16.4, 1.6, 0.9}, {5.6, 13.4, 2.6, 0.9}, {6.0, 9.6, 1.4, 0.6}}, 4).placed(on),
            Shape.rope(new double[][] {{3.2, 16.2, 1.0, 0.8}, {7.0, 14.6, 0.6, 0.8}, {9.4, 11.6, -0.6, 0.5}}, 4).placed(on));
        // the cloud he wears for a scarf: from one hand down behind his back and up to the other
        s.add(Stone.WHITE, Shape.rope(new double[][] {{-21.0, 33.0, 2.0, 0.6}, {-23.0, 28.0, 0.0, 1.5}, {-17.0, 24.6, -3.6, 1.8}, {-8.0, 28.0, -5.4, 1.9}, {0, 31.0, -6.0, 2.0}, {8.0, 28.0, -5.4, 1.9}, {17.0, 23.0, -3.6, 1.8}, {24.0, 25.0, 0.0, 1.5},
            {23.0, 30.6, 2.0, 0.6}}, 6));
        // the drum: its skin, its rims, the studs that hold it
        s.add(Stone.GREY, Shape.drum(0, 0, -4.0, 1.0, 11.5, 11.5), Shape.drum(0, 0, -4.0, 0.0, 12.5, 12.5));
        s.add(Stone.RED, Shape.drum(0, 0, 1.0, 5.0, 9.6, 9.6));
        s.add(Stone.PALE, Shape.drum(0, 0, 5.0, 6.0, 10.4, 10.4), Shape.drum(0, 0, 1.0, 2.0, 10.4, 10.4));
        for (int i = 0; i < 16; i++) {
            double a = Math.PI * 2 * i / 16;
            s.add(Stone.GOLD, Shape.ball(Math.sin(a) * 9.8, 3.5, Math.cos(a) * 9.8, 0.75));
        }
        return s;
    }

    /** A dragon's head and throat, its jaws open, looking south from the origin (the back of its skull there), about 16 long. */
    public static Sculpture dragonHead(long seed, Stone stone) {
        return dragonHead(seed, stone, Stone.PALE);
    }

    /** The same, its mane and its beard of {@code hair}. */
    static Sculpture dragonHead(long seed, Stone stone, Stone hair) {
        Sculpture s = new Sculpture(seed).worn(0.06, 0.3);
        // the mane: a ruff of locks swept back from the jaw and the brow
        List<Shape> mane = new ArrayList<>();
        for (int i = 0; i < 9; i++) {
            double a = Math.toRadians(-120 + 30 * i);
            double x = Math.sin(a);
            double y = Math.cos(a);
            mane.add(Shape.rope(new double[][] {{x * 2.4, y * 2.2, 0.6, 1.5}, {x * 4.4, y * 4.0, -2.4, 1.2}, {x * (5.8 + i % 2 * 1.2), y * (5.2 + i % 2), -6.8 - i % 2 * 1.8, 0.35}}, 3));
        }
        s.add(hair, Shape.join(0.3, mane.toArray(new Shape[0])));
        // the skull, the muzzle that widens again at the nostrils, brows, cheeks
        Shape skull = Shape.join(0.9, Shape.egg(0, 0.4, 1.8, 3.4, 3.0, 3.6), Shape.block(0, 0.5, 7.4, 2.2, 1.5, 4.2, 0.9), Shape.block(0, 0.7, 11.0, 2.6, 1.6, 1.6, 0.9), Shape.egg(-1.5, 2.1, 11.2, 0.95, 0.9, 1.1), Shape.egg(1.5, 2.1, 11.2, 0.95, 0.9, 1.1),
            Shape.limb(p(-2.6, 2.9, 1.4), 1.0, p(-2.0, 2.9, 6.0), 0.8), Shape.limb(p(2.6, 2.9, 1.4), 1.0, p(2.0, 2.9, 6.0), 0.8));
        s.add(stone, skull.cut(0.0, Shape.block(-3.4, 1.6, 4.4, 1.2, 0.7, 1.2, 0.0), Shape.block(3.4, 1.6, 4.4, 1.2, 0.7, 1.2, 0.0)));
        s.add(Stone.EMBER, Shape.block(-2.4, 1.6, 4.4, 0.6, 0.7, 1.0, 0.0), Shape.block(2.4, 1.6, 4.4, 0.6, 0.7, 1.0, 0.0));
        Turn low = Turn.to(0, -1.6, 1.0).pitch(24);
        s.add(stone, Shape.join(0.5, Shape.block(0, -1.5, 5.0, 2.0, 0.9, 5.6, 0.6), Shape.limb(p(-2.0, -0.8, 0), 1.3, p(-1.7, -0.9, 6.0), 0.9), Shape.limb(p(2.0, -0.8, 0), 1.3, p(1.7, -0.9, 6.0), 0.9)).placed(low));
        s.add(Stone.RED, Shape.limb(p(0, -0.4, 1.0), 0.9, p(0, -0.2, 9.0), 0.7).placed(low));
        List<Shape> teeth = new ArrayList<>();
        for (int k = -1; k <= 1; k += 2) {
            for (int i = 0; i < 4; i++) {
                boolean fang = i == 3;
                teeth.add(spike(p(k * 1.9, -0.8, 5.4 + 1.9 * i), 0.6, p(k * 1.9, fang ? -4.0 : -2.2, 5.4 + 1.9 * i)));
                if (i > 0) {
                    teeth.add(spike(p(k * 1.7, -0.6, 3.2 + 1.9 * i), 0.55, p(k * 1.7, i == 3 ? 2.0 : 0.8, 3.2 + 1.9 * i)).placed(low));
                }
            }
        }
        s.add(Stone.BONE, teeth.toArray(new Shape[0]));
        Shape horn = Shape.join(0.3, Shape.rope(new double[][] {{1.7, 3.0, 1.6, 1.1}, {3.0, 5.6, -1.4, 0.95}, {4.0, 7.4, -5.2, 0.8}, {6.0, 10.2, -8.0, 0.4}}, 4), Shape.limb(p(3.4, 6.4, -3.0), 0.75, p(6.4, 8.0, -2.4), 0.35));
        s.add(Stone.BONE, horn.both());
        // whiskers that stream from the nostrils, a beard under the jaw
        s.add(Stone.GOLD, Shape.rope(new double[][] {{2.4, 0.8, 11.8, 0.6}, {5.4, 2.0, 12.6, 0.5}, {8.4, 0.4, 9.6, 0.5}, {10.6, 2.8, 5.6, 0.4}}, 5).both());
        s.add(hair, Shape.join(0.3, spike(p(0, -5.4, 8.4), 1.2, p(0, -9.6, 7.0)), spike(p(-1.2, -4.8, 7.0), 0.9, p(-1.8, -8.0, 5.0)), spike(p(1.2, -4.8, 7.0), 0.9, p(1.8, -8.0, 5.0))));
        return s;
    }

    /** A dragon wound about a broken column, its head reared over whoever comes, 46 high. */
    public static Sculpture dragon(long seed, Stone stone) {
        Sculpture s = new Sculpture(seed).worn(0.08, 0.35);
        // the column: fluted, on a stepped foot, banded, its top broken off aslant
        double r0 = 4.5;
        List<Shape> flutes = new ArrayList<>();
        for (int i = 0; i < 8; i++) {
            double a = Math.PI * 2 * (i + 0.5) / 8;
            flutes.add(Shape.drum(Math.sin(a) * 5.0, Math.cos(a) * 5.0, 3.0, 29.0, 1.0, 1.0));
        }
        s.add(Stone.GREY, Shape.drum(0, 0, 0, 32, r0, r0).cut(0.0, flutes.toArray(new Shape[0])).below(p(0, 29.0, 0), p(0.47, 0.8, 0.36)));
        s.add(Stone.DARK, Shape.drum(0, 0, -4, 1, 8.5, 8.5), Shape.drum(0, 0, 1, 2, 7.5, 7.5), Shape.drum(0, 0, 2, 3, 6.5, 6.5), Shape.drum(0, 0, 13, 14, 5.5, 5.5), Shape.drum(0, 0, 24, 25, 5.5, 5.5));
        List<double[]> way = new ArrayList<>();
        way.add(p(20.0, 2.6, 9.0, 0.5));
        way.add(p(17.0, 1.2, 3.0, 1.3));
        for (int i = 0; i <= 14; i++) {
            double t = i / 14.0;
            double a = Math.toRadians(80 - t * 760);
            double r = 10.4 - 2.6 * Math.min(1, t * 1.5);
            way.add(p(Math.sin(a) * r, 2.6 + t * 27.0, Math.cos(a) * r, 1.9 + 0.9 * Math.sin(Math.PI * Math.min(1, t * 1.15) * 0.62)));
        }
        way.add(p(0.6, 35.6, 0.6, 2.7));
        way.add(p(0.6, 38.0, 6.0, 2.5));
        way.add(p(0.2, 37.0, 10.6, 2.4));
        double[][] rope = way.toArray(new double[0][]);
        s.add(stone, Shape.rope(rope, 5));
        // its belly paler, the crest that runs the whole length of its back, a higher blade in it now and then
        double[][] crest = new double[rope.length - 1][];
        List<Shape> blades = new ArrayList<>();
        for (int i = 0; i < crest.length; i++) {
            double[] c = rope[i];
            double o = Math.max(0.1, Math.hypot(c[0], c[2]));
            boolean neck = i >= rope.length - 3;
            double ox = neck ? 0 : c[0] / o * 0.70;
            double oz = neck ? -0.6 : c[2] / o * 0.70;
            crest[i] = p(c[0] + ox * c[3], c[1] + 0.86 * c[3], c[2] + oz * c[3], Math.min(0.85, c[3] * 0.6));
            if (i > 1) {
                double[] b = rope[Math.min(rope.length - 1, i + 1)];
                for (int k = 0; k < 2; k++) {
                    double x = c[0] + (b[0] - c[0]) * k * 0.5;
                    double y = c[1] + (b[1] - c[1]) * k * 0.5;
                    double z = c[2] + (b[2] - c[2]) * k * 0.5;
                    double q = Math.max(0.1, Math.hypot(x, z));
                    double nx = neck ? 0 : x / q * 0.8;
                    double nz = neck ? -0.8 : z / q * 0.8;
                    blades.add(spike(p(x + nx * c[3], y + 0.8 * c[3], z + nz * c[3]), 0.9, p(x + nx * (c[3] + 2.4), y + c[3] + 1.8, z + nz * (c[3] + 2.4))));
                }
            }
        }
        s.add(Stone.GOLD, Shape.rope(crest, 5));
        s.add(Stone.GOLD, blades.toArray(new Shape[0]));
        // two arms: one grips the column, one is held out, its claws spread round a pearl
        s.add(stone, Shape.join(0.6, Shape.limb(p(-5.6, 29.4, 5.0), 1.9, p(-11.0, 26.4, 8.4), 1.5), Shape.limb(p(-11.0, 26.4, 8.4), 1.5, p(-10.4, 27.4, 14.0), 1.2), Shape.ball(-10.4, 27.6, 14.6, 1.6)),
            Shape.join(0.6, Shape.limb(p(6.0, 16.4, 4.6), 1.9, p(10.0, 12.4, 7.4), 1.5), Shape.limb(p(10.0, 12.4, 7.4), 1.5, p(5.4, 9.6, 8.6), 1.2), Shape.ball(4.8, 9.6, 8.2, 1.5)));
        List<Shape> claws = new ArrayList<>();
        for (int i = 0; i < 4; i++) {
            double a = Math.toRadians(-67 + 45 * i);
            claws.add(Shape.rope(new double[][] {{-10.4, 27.8, 15.0, 0.8}, {-10.4 + Math.sin(a) * 2.8, 28.6 + Math.cos(a) * 2.2, 16.4, 0.7}, {-10.4 + Math.sin(a) * 2.6, 30.0 + Math.cos(a) * 2.8, 18.4, 0.35}}, 3));
            claws.add(Shape.limb(p(4.6 - i * 0.2, 11.4 - i * 1.3, 8.0), 0.6, p(1.2, 11.6 - i * 1.4, 5.6), 0.5));
        }
        s.add(Stone.BONE, claws.toArray(new Shape[0]));
        s.add(Stone.EMBER, Shape.ball(-10.4, 30.4, 16.8, 1.6));
        s.set(dragonHead(seed + 3, stone), Turn.to(0.2, 37.0, 10.6).pitch(12).sized(1.35));
        return s;
    }

    /** A great tortoise with a round temple on its back, half its dome come down. 40 long, 36 high. */
    public static Sculpture tortoise(long seed) {
        Sculpture s = new Sculpture(seed).worn(0.06, 0.45);
        Shape under = Shape.egg(0, 4.0, 0, 13.4, 10.6, 16.6).below(p(0, 4.0, 0), p(0, -1, 0));
        // the shell: a row of great plates down the middle, a ring of them either side, each standing out of the dark between
        List<Shape> plates = new ArrayList<>();
        Shape shell = Shape.egg(0, 4.0, 0, 14.6, 11.8, 17.8).below(p(0, 4.6, 0), p(0, -1, 0));
        for (int i = -2; i <= 2; i++) {
            plates.add(Shape.block(0, 12, i * 7.0, 3.6, 12, 2.9, 0.8));
        }
        for (int k = -1; k <= 1; k += 2) {
            for (int i = -2; i <= 1; i++) {
                plates.add(Shape.block(k * 8.6, 12, i * 7.0 + 3.5, 4.0, 12, 2.9, 0.8));
            }
            for (int i = -2; i <= 2; i++) {
                plates.add(Shape.block(k * 15.4, 8, i * 6.2, 2.0, 8, 2.5, 0.6));
            }
        }
        s.add(Stone.DARK, under);
        s.add(Stone.SEA, shell.and(Shape.join(0.0, plates.toArray(new Shape[0]))));
        s.add(Stone.GOLD, Shape.egg(0, 4.0, 0, 14.4, 1.4, 17.6));
        s.add(Stone.GREY, Shape.egg(0, 2.4, 0, 11.5, 2.6, 14.5));
        for (int k = -1; k <= 1; k += 2) {
            s.add(Stone.GREY, Shape.join(1.2, Shape.limb(p(k * 9.0, 4.0, 10.5), 3.0, p(k * 14.0, 2.6, 12.5), 2.6), Shape.limb(p(k * 14.0, 2.6, 12.5), 2.5, p(k * 17.0, 1.0, 16.0), 1.9)),
                Shape.join(1.0, Shape.limb(p(k * 9.0, 4.0, -10.5), 3.0, p(k * 13.6, 1.8, -14.8), 2.3), Shape.egg(k * 14.2, 1.2, -15.4, 2.6, 1.6, 2.8)));
            for (int i = 0; i < 3; i++) {
                s.add(Stone.BONE, spike(p(k * (16.0 + i * 1.3), 0.9, 17.6 - i * 0.9), 0.7, p(k * (16.4 + i * 1.8), 0.4, 19.8 - i * 1.2)));
            }
        }
        s.add(Stone.GREY, Shape.limb(p(0, 3.2, -16.0), 1.8, p(0, 1.0, -22.0), 0.6));
        // the neck in folds; the head held up: round, a hooked beak apart, heavy brows, eyes that still burn
        for (int i = 0; i < 4; i++) {
            double t = i / 3.0;
            s.add(Stone.GREY, Shape.egg(0, 5.4 + 5.6 * t, 14.4 + 5.6 * t, 3.9 - 0.7 * t, 3.4 - 0.4 * t, 2.2));
        }
        Shape skull = Shape.join(1.4, Shape.egg(0, 13.8, 22.8, 3.9, 3.5, 4.4), Shape.egg(-2.4, 12.4, 23.6, 2.0, 1.9, 2.8), Shape.egg(2.4, 12.4, 23.6, 2.0, 1.9, 2.8), Shape.egg(0, 13.4, 26.8, 2.5, 2.0, 2.4));
        s.add(Stone.GREY, skull, Shape.join(0.8, Shape.egg(0, 9.6, 24.4, 2.6, 1.2, 3.6), Shape.egg(0, 10.4, 21.0, 2.8, 1.8, 2.4)));
        s.add(Stone.BONE, Shape.join(0.4, Shape.egg(0, 12.4, 28.6, 1.7, 1.2, 1.5), Shape.limb(p(0, 12.4, 29.6), 0.9, p(0, 10.4, 30.0), 0.5)), Shape.egg(0, 9.4, 27.6, 1.3, 0.8, 1.2));
        for (int k = -1; k <= 1; k += 2) {
            s.add(Stone.GREY, Shape.limb(p(k * 2.0, 15.6, 26.6), 0.9, p(k * 3.6, 16.0, 22.6), 1.2));
            s.paint(Stone.DARK, Shape.block(k * 3.4, 14.0, 24.8, 1.8, 1.2, 1.7, 0.0));
            s.add(Stone.EMBER, Shape.block(k * 2.9, 13.5, 24.8, 0.8, 0.4, 0.9, 0.0));
        }
        s.add(Stone.SEA, Shape.egg(0, 16.6, 21.6, 2.4, 1.4, 2.8), Shape.egg(0, 15.6, 18.6, 1.7, 1.2, 1.6));
        // the temple: three round steps, eight columns, the ring they carry and what is left of its dome
        s.add(Stone.PALE, Shape.drum(0.5, 0.5, 11.0, 15.0, 9.0, 9.0), Shape.drum(0.5, 0.5, 15.0, 16.0, 8.0, 8.0), Shape.drum(0.5, 0.5, 16.0, 17.0, 7.0, 7.0));
        Mason m = Mason.on(s, seed, Stone.PALE).at(0, 17, 0, 0);
        int[][] at = {{-2, -5}, {2, -5}, {5, -2}, {5, 2}, {2, 5}, {-2, 5}, {-5, 2}, {-5, -2}};
        int broken = (int) (Grain.at(seed, 1, 7, 0) * 8);
        for (int i = 0; i < 8; i++) {
            boolean whole = i != broken && i != (broken + 1) % 8;
            m.column(at[i][0], 0, at[i][1], whole ? 8 : 3 + i % 2, "cut_sandstone", whole);
        }
        double a = Math.atan2(at[broken][0] + at[(broken + 1) % 8][0], at[broken][1] + at[(broken + 1) % 8][1]);
        Shape fallen = Shape.egg(0.5 + Math.sin(a) * 7.5, 28.0, 0.5 + Math.cos(a) * 7.5, 6.6, 9.0, 6.6);
        s.add(Stone.PALE, Shape.drum(0.5, 0.5, 25.0, 26.0, 7.0, 7.0).cut(0.0, Shape.drum(0.5, 0.5, 24, 27, 4.4, 4.4), fallen), Shape.drum(0.5, 0.5, 26.0, 27.0, 8.0, 8.0).cut(0.0, Shape.drum(0.5, 0.5, 25, 28, 5.0, 5.0), fallen));
        s.add(Stone.BRONZE, Shape.egg(0.5, 27.0, 0.5, 6.6, 7.0, 6.6).shell(1.6).below(p(0, 27.0, 0), p(0, -1, 0)).cut(0.0, fallen));
        s.add(Stone.GOLD, Shape.limb(p(0.5, 33.6, 0.5), 0.9, p(0.5, 36.4, 0.5), 0.5).cut(0.0, fallen));
        m.b(0, 0, 0).raw(0, 1, 0, "chiseled_sandstone").raw(0, 2, 0, "chest[facing=south]").raw(-1, 0, 0, "candle[candles=3,lit=true]").raw(1, 0, 0, "candle[candles=2,lit=true]").raw(0, 0, 1, "decorated_pot[facing=south]");
        Ruin.rubble(s, Stone.PALE, seed, 6, Math.sin(a) * 19, Math.cos(a) * 16, 4);
        return s;
    }

    /** A great bird of fire, its wings open over a rock, its tail of long plumes round it. 52 across, 38 high. */
    public static Sculpture phoenix(long seed) {
        Sculpture s = new Sculpture(seed).worn(0.05, 0.3);
        // the crag it has settled on
        s.add(Stone.MENHIR, Shape.join(2.0, Shape.drum(0, 0, -4, 5.0, 7.0, 4.6), Shape.egg(-4, 0, 3, 5, 3.4, 4.5), Shape.egg(5, 0, -2, 4.6, 4.2, 5)).rough(seed, 0.9, 3.4, null));
        Shape body = Shape.join(1.6, Shape.egg(0, 15.4, 0.4, 4.0, 5.4, 3.9), Shape.rope(new double[][] {{0, 18.6, 1.0, 3.0}, {0, 23.0, 0.4, 2.0}, {0, 26.6, 1.0, 1.7}, {0, 29.4, 2.4, 1.7}}, 4), Shape.limb(p(-1.9, 11.6, 0), 1.9, p(-2.2, 8.0, 1.0), 1.1),
            Shape.limb(p(1.9, 11.6, 0), 1.9, p(2.2, 8.0, 1.0), 1.1));
        s.add(Stone.BRONZE, body);
        s.add(Stone.BRONZE, Shape.block(0, 30.4, 3.6, 2.0, 1.9, 2.6, 1.0));
        s.add(Stone.EMBER, Shape.block(-1.8, 31.0, 4.4, 0.6, 0.5, 0.6, 0.0), Shape.block(1.8, 31.0, 4.4, 0.6, 0.5, 0.6, 0.0));
        // a hooked beak, a crest of three plumes, a collar with its jewel
        s.add(Stone.GOLD, Shape.rope(new double[][] {{0, 30.4, 5.8, 1.3}, {0, 30.2, 8.0, 0.95}, {0, 28.8, 9.6, 0.5}}, 4));
        for (int i = -1; i <= 1; i++) {
            s.add(Stone.GOLD, Shape.rope(new double[][] {{i * 0.9, 31.6, 2.6, 0.9}, {i * 1.8, 35.0 - Math.abs(i) * 0.8, 1.0, 0.8}, {i * 3.2, 39.0 - Math.abs(i) * 2.4, -2.4, 0.8}}, 5));
        }
        s.add(Stone.GOLD, Shape.ring(0, 0, 0, 2.6, 0.9).placed(Turn.to(0, 21.0, 0.7).pitch(10)), Shape.ball(0, 19.4, 4.0, 1.1));
        for (int k = -1; k <= 1; k += 2) {
            for (int i = 0; i < 3; i++) {
                s.add(Stone.GOLD, Shape.rope(new double[][] {{k * 2.2, 7.8, 1.0, 0.8}, {k * (1.3 + i * 0.9), 6.4, 3.0, 0.7}, {k * (1.0 + i * 1.2), 4.4, 4.6, 0.45}}, 3));
            }
            // the wing: an arm, the short feathers along it, the long ones fanned from the wrist, their ends gilded
            double[] a = p(k * 3.0, 18.6, -0.4);
            double[] b = p(k * 10.4, 26.0, -2.4);
            double[] c = p(k * 18.0, 28.4, -2.6);
            List<Shape> wing = new ArrayList<>();
            List<Shape> ends = new ArrayList<>();
            wing.add(Shape.limb(a, 1.9, b, 1.7));
            wing.add(Shape.limb(b, 1.7, c, 1.0));
            for (int i = 0; i < 12; i++) {
                double t = i / 11.0;
                double[] f = t < 0.5 ? p(a[0] + (b[0] - a[0]) * t * 2, a[1] + (b[1] - a[1]) * t * 2, a[2] + (b[2] - a[2]) * t * 2)
                    : p(b[0] + (c[0] - b[0]) * (t - 0.5) * 2, b[1] + (c[1] - b[1]) * (t - 0.5) * 2, b[2] + (c[2] - b[2]) * (t - 0.5) * 2);
                double lean = Math.toRadians(4 + 70 * t * t);
                double l = 7.0 + 8.0 * t;
                double tx = f[0] + k * Math.sin(lean) * l;
                double ty = f[1] - Math.cos(lean) * l + t * 1.8;
                wing.add(Shape.rope(new double[][] {{f[0], f[1], f[2], 1.0}, {f[0] + k * Math.sin(lean) * l * 0.6, f[1] - Math.cos(lean) * l * 0.6, f[2] - 0.6, 1.1}, {tx, ty, f[2] - 1.0 - i % 2 * 0.8, 0.6}}, 3));
                if (i > 3 && i % 2 == 1) {
                    ends.add(Shape.limb(p(tx, ty, f[2] - 1.0 - i % 2 * 0.8), 0.7, p(tx + k * Math.sin(lean) * 1.8, ty - Math.cos(lean) * 1.8, f[2] - 1.6), 0.45));
                }
            }
            s.add(Stone.BRONZE, Shape.join(0.3, wing.toArray(new Shape[0])));
            s.add(Stone.GOLD, ends.toArray(new Shape[0]));
            // the tail: plumes that sweep down behind it and curl up from the ground, an eye at the end of each
            for (int i = 0; i < 2; i++) {
                double x = k * (5.0 + i * 7.0);
                double z = -14.0 + i * 5.0;
                s.add(Stone.BRONZE, Shape.rope(new double[][] {{k * (0.8 + i), 13.0, -2.6, 1.3}, {x * 0.45, 10.0, -7.6 + i, 1.1}, {x * 0.85, 3.4, z + 2.0, 1.0}, {x, 2.4, z - 1.6, 1.0}, {x + k * 2.6, 5.4, z - 3.6, 0.9}}, 5));
                s.add(Stone.GOLD, Shape.ball(x + k * 3.0, 6.8, z - 3.8, 1.7));
                s.add(Stone.EMBER, Shape.block(x + k * 3.0, 6.8, z - 3.8, 0.6, 0.6, 1.9, 0.0));
            }
        }
        return s;
    }
}
