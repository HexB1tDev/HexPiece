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

/** Mountains with faces (pure): a crag of the island's own rock, a face cut into its south side, a cave where its mouth is. */
public final class Crags {
    private Crags() {
    }

    static double[] p(double... v) {
        return v;
    }

    /** The mountain behind a face: {@code h} high, its face's front near z 8. */
    static Shape mass(long seed, double h, Shape smooth) {
        double a = 2.0 * Grain.at(seed, 1, 0, 0) - 1.0;
        double b = 2.0 * Grain.at(seed, 2, 0, 0) - 1.0;
        return Shape.join(7.0, Shape.egg(0, 0, -13, 29, h * 0.92, 20), Shape.egg(-17 + 3 * a, -2, -15, 19, h * (0.66 + 0.08 * b), 17), Shape.egg(18 + 3 * b, -2, -13, 18, h * (0.56 + 0.1 * a), 16),
            Shape.egg(4 * a, h * 0.5, -15, 13, h * 0.5, 11), Shape.egg(-6, -3, 2, 24, h * 0.24, 17)).rough(seed, 3.2, 9.0, smooth);
    }

    /** A skull the size of a hill: hollow eyes, broken teeth, a cave for a mouth. */
    public static Sculpture skull(long seed) {
        Sculpture s = new Sculpture(seed).worn(0.5, 0.45);
        Shape skull = Shape.join(3.0, Shape.egg(0, 29, -3, 16.5, 15.0, 14.5), Shape.egg(0, 19, 3.0, 12.5, 9.0, 10.0), Shape.limb(p(-11.5, 21, 5.5), 3.6, p(-5.0, 18.6, 11.0), 2.6), Shape.limb(p(11.5, 21, 5.5), 3.6, p(5.0, 18.6, 11.0), 2.6),
            Shape.limb(p(-10.5, 30.0, 8.0), 2.6, p(0, 29.2, 11.4), 2.4), Shape.limb(p(10.5, 30.0, 8.0), 2.6, p(0, 29.2, 11.4), 2.4));
        Shape jaw = Shape.join(2.0, Shape.limb(p(-10.5, 13, -1), 3.2, p(-7.0, 2.4, 8.5), 3.0), Shape.limb(p(10.5, 13, -1), 3.2, p(7.0, 2.4, 8.5), 3.0), Shape.limb(p(-7.0, 2.0, 8.5), 3.4, p(7.0, 2.0, 8.5), 3.4));
        Shape mouth = Shape.block(0, 6.5, 4.0, 7.4, 7.6, 13.0, 1.6);
        Shape cave = Shape.join(3.0, mouth, Shape.egg(0, 5.0, -13, 11.0, 9.0, 10.0));
        Shape eyes = Shape.join(1.0, Shape.egg(-6.3, 25.2, 9.0, 4.9, 4.4, 9.5), Shape.egg(6.3, 25.2, 9.0, 4.9, 4.4, 9.5));
        Shape nose = Shape.join(0.6, Shape.limb(p(0, 21.8, 13), 0.9, p(-1.6, 17.8, 13), 1.7), Shape.limb(p(0, 21.8, 13), 0.9, p(1.6, 17.8, 13), 1.7), Shape.limb(p(0, 21.6, 9), 0.9, p(0, 18.2, 9), 1.8));
        Shape crack = Shape.join(0.0, Shape.limb(p(11, 42, 4), 1.0, p(4, 35, 11), 1.0), Shape.limb(p(4, 35, 11), 1.0, p(7, 30, 12), 0.7), Shape.limb(p(4, 35, 11), 0.9, p(-1, 33, 13), 0.6));
        s.add(Stone.ROCK, mass(seed, 38, Shape.join(0, skull, jaw)).cut(1.0, cave, eyes));
        s.add(Stone.WHITE, Shape.join(1.0, skull, jaw).cut(0.4, cave, eyes, nose, crack));
        s.paint(Stone.NIGHT, Shape.join(0.0, Shape.egg(-6.3, 25.2, 4.0, 4.6, 4.2, 6.0), Shape.egg(6.3, 25.2, 4.0, 4.6, 4.2, 6.0), Shape.egg(0, 19.0, 6.5, 2.6, 3.2, 4.0)));
        s.add(Stone.BONE, teeth(seed, 13.4, 12.2, -1).toArray(new Shape[0]));
        s.add(Stone.BONE, teeth(seed, 4.4, 11.2, 1).toArray(new Shape[0]));
        // the hall behind the teeth: a floor worn smooth, fires at its walls, the heap everybody came for and nobody carried off
        s.add(Stone.DARK, Shape.block(0, -1.5, -6.5, 11.5, 1.5, 17.0, 0.0));
        s.paint(Stone.DARK, Shape.block(0, -1.0, -6.5, 11.5, 1.0, 17.0, 0.0));
        s.add(Stone.GOLD, Shape.join(1.2, Shape.egg(0, -0.4, -18.5, 5.2, 3.0, 3.6), Shape.egg(-3.6, -0.4, -16.6, 2.6, 1.8, 2.2), Shape.egg(3.4, -0.6, -16.2, 2.8, 1.7, 2.4)));
        s.set(0, 3, -18, "minecraft:chest[facing=south]").set(-4, 2, -17, "minecraft:skeleton_skull[rotation=1]").set(5, 0, -13, "minecraft:decorated_pot[facing=west]").set(-6, 0, -13, "minecraft:barrel[facing=up]").set(-6, 0, -14, "minecraft:barrel[facing=south]").set(2, 0, -13, "minecraft:skeleton_skull[rotation=6]");
        for (int k = -1; k <= 1; k += 2) {
            for (int i = 0; i < 2; i++) {
                int z = -2 - 9 * i;
                int x = k * (6 + i);
                s.set(x, 0, z, "minecraft:polished_blackstone_wall").set(x, 1, z, "minecraft:chiseled_stone_bricks").set(x, 2, z, "minecraft:campfire[facing=south,lit=true,signal_fire=false]");
            }
        }
        s.bare(Shape.block(0, 20, 13, 12, 12, 7, 0), cave);
        return s;
    }

    /** A row of a skull's teeth, some gone: from the gum at {@code y}, the way {@code way} (1 up, -1 down), the front ones at {@code z}. */
    static List<Shape> teeth(long seed, double y, double z, double way) {
        List<Shape> out = new ArrayList<>();
        for (int i = -3; i <= 3; i++) {
            double luck = Grain.at(seed, i, 5, way > 0 ? 1 : 2);
            if (luck < 0.2) {
                continue;
            }
            double long1 = luck < 0.4 ? 1.1 : 1.9;
            out.add(Shape.block(i * 2.1, y + way * long1, z - 0.09 * i * i * 2.1, 0.86, long1, 1.0, 0.3));
        }
        return out;
    }

    /** A king of the first people, bearded, his eyes shut, his crown the mountain's top. */
    public static Sculpture king(long seed) {
        Sculpture s = new Sculpture(seed).worn(0.45, 0.45);
        Shape head = Shape.join(3.0, Shape.egg(0, 27, -3, 13.0, 15.0, 13.0), Shape.block(0, 18, 1.0, 11.5, 12.0, 9.5, 5.0));
        Shape brow = Shape.join(1.6, Shape.limb(p(-10.5, 28.4, 7.2), 2.0, p(-2.4, 27.4, 11.4), 2.3), Shape.limb(p(10.5, 28.4, 7.2), 2.0, p(2.4, 27.4, 11.4), 2.3));
        Shape nose = Shape.join(1.0, Shape.limb(p(0, 27.5, 10.8), 1.5, p(0, 19.4, 15.0), 2.3), Shape.ball(-2.0, 18.9, 12.9, 1.5), Shape.ball(2.0, 18.9, 12.9, 1.5));
        Shape cheeks = Shape.join(2.0, Shape.egg(-7.0, 19.8, 8.2, 3.8, 3.4, 3.2), Shape.egg(7.0, 19.8, 8.2, 3.8, 3.4, 3.2));
        Shape lids = Shape.join(0.0, Shape.egg(-5.6, 24.2, 8.8, 3.2, 1.9, 2.0), Shape.egg(5.6, 24.2, 8.8, 3.2, 1.9, 2.0));
        List<Shape> beard = new ArrayList<>();
        for (int i = -4; i <= 4; i++) {
            double low = -1.0 + 0.55 * i * i;
            beard.add(Shape.rope(new double[][] {{i * 2.0, 15.0 + 0.1 * i * i, 10.6 - 0.22 * i * i, 1.6}, {i * 2.35, 9.0, 12.4 - 0.25 * i * i, 1.75}, {i * 2.0 + Math.signum(i), 4.0 + low * 0.4, 12.6 - 0.25 * i * i, 1.6}, {i * 1.5, low, 11.6 - 0.22 * i * i, 0.9}}, 4));
        }
        Shape lip = Shape.join(0.8, Shape.limb(p(-0.6, 16.6, 13.4), 1.3, p(-7.6, 13.6, 10.6), 0.9), Shape.limb(p(0.6, 16.6, 13.4), 1.3, p(7.6, 13.6, 10.6), 0.9));
        List<Shape> crown = new ArrayList<>();
        for (int i = 0; i < 9; i++) {
            double a = Math.toRadians(-100 + 25 * i);
            double x = Math.sin(a) * 12.6;
            double z = Math.cos(a) * 12.4 - 3;
            double tall = Grain.at(seed, i, 9, 9) < 0.3 ? 3.0 : i % 2 == 0 ? 8.0 : 5.5;
            crown.add(Shape.limb(p(x, 33.0, z), 2.3, p(x * 1.06, 35.0 + tall, z * 1.03), 0.7));
        }
        crown.add(Shape.ring(0, 0, 0, 12.4, 1.9).placed(Turn.to(0, 33.4, -3)));
        Shape face = Shape.join(0.0, head, brow, nose);
        Shape sockets = Shape.join(0.0, Shape.egg(-5.6, 24.6, 10.6, 4.3, 3.2, 4.6), Shape.egg(5.6, 24.6, 10.6, 4.3, 3.2, 4.6));
        s.add(Stone.ROCK, mass(seed, 38, face).placed(Turn.to(0, 0, -5)));
        s.add(Stone.PALE, Shape.join(1.2, head.cut(1.0, sockets), cheeks, brow, nose));
        s.add(Stone.PALE, lids);
        s.paint(Stone.NIGHT, Shape.block(-5.6, 23.4, 10.6, 3.0, 0.5, 2.4, 0), Shape.block(5.6, 23.4, 10.6, 3.0, 0.5, 2.4, 0));
        s.add(Stone.WHITE, beard.toArray(new Shape[0]));
        s.add(Stone.WHITE, lip);
        s.paint(Stone.NIGHT, Shape.block(0, 14.6, 12.0, 2.6, 0.5, 4.0, 0));
        s.add(Stone.GREY, crown.toArray(new Shape[0]));
        s.add(Stone.GOLD, Shape.ball(0, 33.6, 9.6, 1.9));
        s.bare(Shape.block(0, 22, 12, 12, 12, 7, 0));
        return s;
    }

    /** A mountain that laughs: the sun god's face in the rock, two blocks to a pixel, his hair the ridge, his mouth a cave and his tongue the way in. */
    public static Sculpture laugh(long seed) {
        Sculpture s = new Sculpture(seed).worn(0.3, 0.4);
        // the face lies on whole blocks: its top row at 26, its lowest under the ground
        double top = 26.0;
        Shape head = Shape.join(2.0, Shape.block(0, 12.0, -3.0, 16.0, 15.0, 12.0, 6.5), Shape.egg(-16.0, 14.0, -3.0, 3.4, 5.4, 4.0), Shape.egg(16.0, 14.0, -3.0, 3.4, 5.4, 4.0));
        Shape cheeks = Shape.join(0.0, Shape.egg(-10.4, 14.0, 7.6, 3.6, 2.6, 2.6), Shape.egg(10.4, 14.0, 7.6, 3.6, 2.6, 2.6));
        Shape nose = Shape.egg(0, 16.6, 8.6, 2.4, 1.9, 2.4);
        Shape deep = Idols.stamp(Idols.LAUGH, 'k', 2.0, 0, top, -8, 14);
        Shape tongue = Idols.stamp(Idols.LAUGH, 'r', 2.0, 0, top, -8, 14);
        Shape lips = Idols.stamp(Idols.LAUGH, 'd', 2.0, 0, top, 6.0, 16);
        Shape teeth = Idols.stamp(Idols.LAUGH, 'w', 2.0, 0, top, 7.0, 16);
        Shape room = Shape.join(2.0, Shape.egg(0, 3.0, -15, 12.0, 9.0, 9.0), Shape.block(0, 5.0, -4.0, 8.0, 5.0, 12.0, 1.0));
        s.add(Stone.ROCK, mass(seed, 34, Shape.join(0, head, cheeks)).placed(Turn.to(0, 0, -6)).cut(0.5, room));
        s.add(Stone.PALE, Shape.join(0.6, head, cheeks, nose).cut(0.0, lips, teeth, deep, tongue, room));
        s.paint(Stone.NIGHT, Idols.stamp(Idols.LAUGH, 'd', 2.0, 0, top, 3.0, 16));
        s.paint(Stone.MARBLE, Idols.stamp(Idols.LAUGH, 'w', 2.0, 0, top, 3.0, 16));
        // the gaps between the teeth
        List<Shape> gaps = new ArrayList<>();
        for (int i = -4; i <= 4; i += 2) {
            gaps.add(Shape.block(i * 2.0 + 0.5 * Math.signum(i), top - 14, 6.8, 0.5, 2.0, 0.6, 0));
        }
        s.paint(Stone.WHITE, gaps.toArray(new Shape[0]));
        // the hair: a ridge of flames along the mountain's top
        List<Shape> hair = new ArrayList<>();
        for (int i = 0; i < 13; i++) {
            double a = Math.toRadians(-102 + 17 * i);
            double tall = 9.0 + 4.5 * Grain.at(seed, i, 4, 4) + i % 2 * 3.5;
            hair.add(Shape.rope(new double[][] {{Math.sin(a) * 15.0, 14 + Math.cos(a) * 12.0, 0.0, 4.4}, {Math.sin(a + 0.08) * (16 + tall * 0.5), 14 + Math.cos(a + 0.08) * (13 + tall * 0.6), 0.5, 3.0},
                {Math.sin(a + 0.22) * (16 + tall), 14 + Math.cos(a + 0.22) * (13 + tall), -1.0, 0.7}}, 3));
        }
        s.add(Stone.WHITE, Shape.join(0.8, hair.toArray(new Shape[0])).cut(0.0, Shape.block(0, 11, 6.0, 15.0, 14.8, 8.0, 5.0), room));
        // the tongue runs out over the grass as a path; at the back of the cave a small sun burns for whoever comes
        s.add(Stone.DARK, Shape.block(0, -1.0, -11.0, 12.0, 1.0, 14.0, 0.0));
        s.paint(Stone.DARK, Shape.block(0, -1.0, -13.0, 14.0, 1.0, 15.0, 0.0));
        s.add(Stone.RED, Shape.block(0, -0.75, 0.0, 5.0, 0.75, 17.0, 0.0), Shape.block(0, -0.75, 18.0, 4.0, 0.75, 2.0, 0.0));
        s.add(Stone.GREY, Shape.block(0, 0.5, -19.0, 4.0, 0.5, 3.0, 0.0), Shape.block(0, 1.5, -19.5, 2.5, 0.5, 2.0, 0.0));
        s.add(Stone.GOLD, Idols.disc(0, 5.5, 3.2, -21.0, -20.0));
        s.add(Stone.EMBER, Idols.disc(0, 5.5, 1.4, -21.0, -19.6));
        s.set(0, 2, -19, "minecraft:chest[facing=south]").set(-3, 1, -18, "minecraft:candle[candles=3,lit=true]").set(3, 1, -18, "minecraft:candle[candles=4,lit=true]");
        s.bare(Shape.block(0, 12, 10, 17, 15, 7, 0), room);
        return s;
    }
}
