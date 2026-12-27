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

/** What time does to a sculpture (pure): broken off, toppled, sunk to the chest, each by its seed. */
public final class Ruin {
    private Ruin() {
    }

    /** What of {@code s} lies between the heights {@code low} and {@code high}, the break sloping by the seed, moved by {@code m}. */
    private static void piece(Sculpture into, Sculpture s, long seed, double low, double high, Turn m) {
        double a = (Grain.at(seed, 1, 1, 1) - 0.5) * 0.5;
        double b = (Grain.at(seed, 2, 2, 2) - 0.5) * 0.5;
        double l = Math.sqrt(1 + a * a + b * b);
        Sculpture part = new Sculpture(seed).set(s, Turn.NONE);
        if (high < 900) {
            part.lost(half(high, a / l, 1 / l, b / l));
        }
        if (low > -900) {
            part.lost(half(low, -a / l, -1 / l, -b / l));
        }
        into.set(part, m);
    }

    /** Everything on the outward side of the plane through (0, y, 0). */
    private static Shape half(double y, double nx, double ny, double nz) {
        return new Shape(-200, -200, -200, 200, 200, 200) {
            @Override
            public double at(double px, double py, double pz) {
                return -(px * nx + (py - y) * ny + pz * nz);
            }
        };
    }

    /** Rubble round a break: {@code n} lumps within {@code far} of (x, z). */
    static void rubble(Sculpture into, Stone stone, long seed, int n, double x, double z, double far) {
        for (int i = 0; i < n; i++) {
            double a = Grain.at(seed, i, 1, 0) * Math.PI * 2;
            double d = far * Math.sqrt(Grain.at(seed, i, 2, 0));
            double r = 0.7 + 1.5 * Grain.at(seed, i, 3, 0) * Grain.at(seed, i, 4, 0);
            into.add(stone, Shape.block(0, 0, 0, r * 1.2, r * 0.8, r, 0.2).placed(Turn.to(x + Math.sin(a) * d, r * 0.4, z + Math.cos(a) * d).yaw(Grain.at(seed, i, 5, 0) * 360).pitch(
                Grain.at(seed, i, 6, 0) * 40 - 20)));
        }
    }

    /**
     * The dancing sun come down: one foot yet on its drum, a hand still held up out of the grass where the body went under, the head on its cheek
     * and laughing, and behind it the wheel, half in the earth, like a sun that rises.
     */
    public static Sculpture fallenSun(long seed) {
        Sculpture out = new Sculpture(seed).worn(0.1, 0.6);
        double way = Grain.at(seed, 9, 1, 0) < 0.5 ? 1 : -1;
        out.set(Idols.sunWheel(seed), Turn.to(way * 34.0, -1.0, -9.0));
        out.lost(Shape.block(way * 57, 14, -9, 8, 9, 5, 0.0), Shape.egg(way * 16, 21, -9, 6, 4, 5));
        piece(out, Idols.dancer(seed), seed + 1, -999, 12.4, Turn.to(way * -4.0, 0, 2.0));
        out.set(Idols.sunHead(seed + 1), Turn.to(way * 24.0, 5.0, 8.0).roll(-way * 90));
        Turn reach = Turn.to(way * 60.0, -3.0, 6.0).roll(-way * 14);
        out.add(Stone.PALE, Shape.join(0.8, Shape.limb(new double[] {0, 0, 0}, 3.0, new double[] {0, 14, 1}, 2.0), Idols.palm(0, 14.5, 1, 1).placed(Turn.to(0, -7.25, -0.5).sized(1.5))).placed(reach));
        out.add(Stone.GOLD, Shape.ring(0, 9.0, 0.6, 2.7, 0.9).placed(reach));
        rubble(out, Stone.PALE, seed + 4, 10, way * 13, 3, 6);
        rubble(out, Stone.PALE, seed + 5, 9, way * 47, 6, 9);
        rubble(out, Stone.GOLD, seed + 6, 5, way * 56, -8, 6);
        return out;
    }

    /** The dancing sun after the hill has come up round it: sunk to the ribs, leaning back, its arms and its laugh out of the grass. */
    public static Sculpture sunkSun(long seed) {
        double way = Grain.at(seed, 9, 1, 0) < 0.5 ? 1 : -1;
        Sculpture out = new Sculpture(seed).worn(0.1, 0.6).set(Idols.sun(seed), Turn.to(0, -33.0, 0));
        out.lost(Shape.block(way * 22, 34, -7, 14, 16, 4, 0.0));
        out.add(Stone.ROCK, Shape.join(4.0, Shape.egg(way * -9, -1.5, -3, 13, 4.5, 9), Shape.egg(way * 9, -1.5, -5, 12, 3.4, 8)).rough(seed, 1.2, 5.0, null));
        rubble(out, Stone.PALE, seed + 4, 12, way * 22, 2, 9);
        rubble(out, Stone.GOLD, seed + 6, 4, way * 24, -4, 6);
        return out;
    }

    /** Sunk to {@code deep} of its height, leaning. */
    public static Sculpture sunk(Sculpture s, long seed, double deep) {
        double a = 8 + 10 * Grain.at(seed, 1, 0, 1);
        double b = (Grain.at(seed, 1, 0, 2) < 0.5 ? -1 : 1) * (9 + 12 * Grain.at(seed, 1, 0, 3));
        return new Sculpture(seed).set(s, Turn.to(0, -deep, 0).pitch(-a).roll(b));
    }
}
