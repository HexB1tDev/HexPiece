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

/**
 * What moves in the vaults (pure), sculpted like the statues outside but of small blocks: the four kings, the mirrors, the bells, the rings of
 * the sealed door, the relics. Each stands on y 0 at the origin, facing south, its middle line on x 0.5, z 0.5 of its own blocks.
 */
public final class Pieces {
    private Pieces() {
    }

    private static double[] p(double... v) {
        return v;
    }

    private static Sculpture made(long seed) {
        return new Sculpture(seed).worn(0.04, 0.0).dry(9999);
    }

    private static Stone flesh(int look) {
        return look == 0 ? Stone.PALE : look == 1 ? Stone.ASH : Stone.WHITE;
    }

    private static Stone metal(int look) {
        return look == 2 ? Stone.BRONZE : Stone.GOLD;
    }

    // ------------------------------------------------------------------------------------------------------------- the kings
    /** How large a small block of the kings is, and how high they are in small blocks. */
    public static final double KING = 1.0 / 8.0;

    /** King {@code i} of vault/Trials.Kings: the crowned, the blind, the drowned, the young; about 26 small blocks high. */
    public static Sculpture king(int i, int look) {
        Sculpture s = made(40 + i);
        Stone stone = flesh(look);
        Stone gold = metal(look);
        boolean young = i == 3;
        double h = young ? 0.84 : 1.0;
        // the robe, falling straight, a fold down its middle; the feet under it
        s.add(stone, Shape.join(1.2, Shape.limb(p(0, 0, 0), 4.2, p(0, 9 * h, 0), 3.2), Shape.limb(p(0, 9 * h, 0), 3.2, p(0, 15 * h, 0), 3.5)).cut(0.4, Shape.block(0, 4, 4.4, 0.6, 5, 1.0, 0.0), Shape.block(-2.3, 3, 4.0, 0.4, 4, 0.8, 0.0), Shape.block(2.3, 3, 4.0, 0.4, 4, 0.8, 0.0), Shape.block(0, -3, 0, 9, 3, 9, 0.0)),
            Shape.block(-1.6, 0.6, 4.2, 1.1, 0.7, 1.5, 0.2), Shape.block(1.6, 0.6, 4.2, 1.1, 0.7, 1.5, 0.2));
        s.add(gold, Shape.ring(0, 9.2 * h, 0, 3.3, 0.55), Shape.block(0, 7.0 * h, 3.6, 0.9, 2.2, 0.5, 0.0));
        // shoulders and a cloak behind
        s.add(stone, Shape.limb(p(-3.6, 14.6 * h, 0), 1.7, p(3.6, 14.6 * h, 0), 1.7));
        s.add(i == 2 ? Stone.SEA : Stone.RED, Shape.block(0, 8.0 * h, -3.6, 4.0, 7.4 * h, 0.8, 0.5), Shape.block(0, 15.4 * h, -2.6, 4.2, 0.8, 1.6, 0.4));
        // the head
        double y = 19.6 * h;
        s.add(stone, Shape.limb(p(0, 15 * h, 0), 1.5, p(0, 17 * h, 0), 1.4), Shape.block(0, y, 0, 3.0, 3.0, 3.0, 1.1), Shape.block(0, y - 0.5, 3.2, 1.0, 1.0, 0.8, 0.0), Shape.block(-3.0, y, 0, 0.7, 1.0, 1.0, 0.0), Shape.block(3.0, y, 0, 0.7, 1.0, 1.0, 0.0));
        if (i != 1) {
            double e = Math.floor(y) + 0.5;
            s.paint(Stone.NIGHT, Shape.block(-1.5, e, 2.6, 0.5, 0.5, 1.0, 0.0), Shape.block(1.5, e, 2.6, 0.5, 0.5, 1.0, 0.0));
        }
        switch (i) {
            case 0 -> {
                // the crowned: a tall crown, a long beard, a sword before him
                crown(s, gold, y + 3.0, 4.0, 3.0);
                s.add(Stone.EMBER, Shape.block(0, y + 3.0, 3.6, 1.0, 0.5, 0.5, 0.0));
                beard(s, y, 4.6);
                arms(s, stone, h, p(-1.0, 10.6, 4.4), p(1.0, 11.4, 4.4));
                s.add(gold, Shape.block(0, 10.5, 5.5, 3.0, 0.5, 0.5, 0.0), Shape.block(0, 12.0, 5.5, 1.0, 1.5, 0.5, 0.0));
                s.add(Stone.ASH, Shape.block(0, 5.0, 5.5, 1.0, 5.0, 0.5, 0.0));
            }
            case 1 -> {
                // the blind: a band over his eyes, his hand out before him, a staff in the other
                s.add(Stone.RED, Shape.block(0, y + 0.6, 0, 3.6, 1.0, 3.6, 0.9), Shape.limb(p(-2.0, y + 0.6, -3.4), 0.7, p(-3.4, y - 4.4, -4.2), 0.6));
                s.add(gold, Shape.block(0, y + 2.9, 0, 3.4, 0.5, 3.4, 0.9));
                beard(s, y, 2.6);
                arms(s, stone, h, p(-5.0, 13.0, 3.6), p(3.4, 13.6, 8.0));
                s.add(stone, Shape.block(3.4, 13.6, 9.0, 0.8, 0.45, 1.2, 0.0));
                s.add(gold, Shape.limb(p(-5.5, 0.4, 4.5), 0.5, p(-5.5, 21.0, 4.5), 0.5), Shape.ball(-5.5, 22.5, 4.5, 1.2));
            }
            case 2 -> {
                // the drowned: weed for a beard, coral on his crown, a trident
                s.add(gold, Shape.block(0, y + 2.9, 0, 3.5, 0.6, 3.5, 0.9));
                s.add(Stone.CORAL, Shape.limb(p(-1.6, y + 3, 0.6), 0.7, p(-3.0, y + 6.4, 0.2), 0.45), Shape.limb(p(0.2, y + 3, 1.4), 0.7, p(0.4, y + 7.0, 1.0), 0.45), Shape.limb(p(1.8, y + 3, -0.4), 0.7, p(3.4, y + 5.8, -0.8), 0.45),
                    Shape.ball(-2.6, 11.6, 2.2, 1.0), Shape.ball(2.9, 4.0, 3.0, 1.1));
                s.add(Stone.SEA, Shape.limb(p(-1.4, y - 2.0, 2.6), 0.8, p(-1.8, y - 7.0, 3.2), 0.5), Shape.limb(p(0, y - 2.0, 2.8), 0.8, p(0.2, y - 8.4, 3.6), 0.5), Shape.limb(p(1.4, y - 2.0, 2.6), 0.8, p(1.9, y - 6.4, 3.2), 0.5));
                arms(s, stone, h, p(-1.2, 10.4, 4.2), p(5.0, 13.4, 3.6));
                s.add(gold, Shape.limb(p(5.5, 0.4, 4.5), 0.5, p(5.5, 20.0, 4.5), 0.5), Shape.block(5.5, 20.5, 4.5, 2.5, 0.5, 0.5, 0.0));
                for (int k = -1; k <= 1; k++) {
                    s.add(gold, Shape.limb(p(5.5 + 2.0 * k, 20.4, 4.5), 0.5, p(5.5 + 2.0 * k, k == 0 ? 25.0 : 23.6, 4.5), 0.45));
                }
            }
            default -> {
                // the young: no beard, a crown too large for him, a bird on his fist
                crown(s, gold, y + 2.4, 5.0, 2.0);
                arms(s, stone, h, p(-3.6, 8.4, 2.0), p(4.6, 13.0, 5.0));
                s.add(Stone.WHITE, Shape.egg(4.6, 15.6, 5.0, 1.0, 1.3, 1.7), Shape.ball(4.6, 17.2, 6.0, 0.95), Shape.limb(p(4.6, 15.4, 3.6), 0.8, p(4.6, 14.4, 1.6), 0.5));
                s.add(gold, Shape.block(4.6, 17.0, 7.2, 0.4, 0.4, 0.5, 0.0));
            }
        }
        return s;
    }

    private static void beard(Sculpture s, double y, double far) {
        s.add(Stone.WHITE, Shape.block(0, y - 2.0, 2.8, 2.6, 0.8, 1.0, 0.4), Shape.limb(p(0, y - 2.6, 3.0), 2.0, p(0, y - 2.6 - far, 3.8), 1.0));
    }

    /** A crown {@code half} to a side, square as stone is cut, its points {@code tall}: one at each corner, one on each side. */
    private static void crown(Sculpture s, Stone gold, double y, double half, double tall) {
        s.add(gold, Shape.block(0, y, 0, half, 1.0, half, 1.0).cut(0.0, Shape.block(0, y + 3.0, 0, half - 1.0, 3.0, half - 1.0, 0.0)));
        for (int a = -1; a <= 1; a++) {
            for (int b = -1; b <= 1; b++) {
                if (a != 0 || b != 0) {
                    double up = a != 0 && b != 0 ? tall * 0.6 : tall;
                    s.add(gold, Shape.block(a * (half - (a != 0 && b != 0 ? 1.0 : 0.5)), y + 1.0 + up * 0.5, b * (half - (a != 0 && b != 0 ? 1.0 : 0.5)), a == 0 ? 1.0 : 0.5, up * 0.5, b == 0 ? 1.0 : 0.5, 0.0));
                }
            }
        }
    }

    /** Both arms from the shoulders to the hands {@code left}, {@code right}, bent at elbows that hang down and back. */
    private static void arms(Sculpture s, Stone stone, double h, double[] left, double[] right) {
        for (int k = 0; k < 2; k++) {
            double[] hand = k == 0 ? left : right;
            double side = k == 0 ? -1 : 1;
            double[] shoulder = p(side * 4.4, 14.4 * h, 0);
            double[] elbow = p((shoulder[0] + hand[0]) * 0.5 + side * 1.0, (shoulder[1] + hand[1]) * 0.5 - 1.5, (shoulder[2] + hand[2]) * 0.5 - 1.0);
            s.add(stone, Shape.limb(shoulder, 1.5, elbow, 1.2), Shape.limb(elbow, 1.2, hand, 0.9), Shape.ball(hand[0], hand[1], hand[2], 1.05));
        }
    }

    // ------------------------------------------------------------------------------------------------------------- the mirrors
    public static final double MIRROR = 1.0 / 12.0;

    /** A round mirror in a frame, its glass to the south and the north, its foot a fork: 14 small blocks across, 19 high. */
    public static Sculpture mirror(int look) {
        Sculpture s = made(50);
        Stone gold = metal(look);
        s.add(gold, Shape.block(0.5, 0.5, 0.5, 2.5, 0.5, 2.5, 0.4), Shape.block(0.5, 1.5, 0.5, 1.0, 1.5, 1.0, 0.0));
        Turn on = Turn.to(0.5, 11.0, 0.5).pitch(90);
        s.add(gold, Shape.ring(0, 0, 0, 7.0, 1.1).placed(on), Shape.ball(0.5, 19.0, 0.5, 1.3), Shape.ball(-7.4, 11.0, 0.5, 1.1), Shape.ball(8.4, 11.0, 0.5, 1.1));
        s.add(Stone.GLASS, Shape.drum(0, 0, -0.5, 0.5, 6.6, 6.6).placed(on));
        return s;
    }

    // ------------------------------------------------------------------------------------------------------------- the bells
    public static final double BELL = 1.0 / 10.0;

    /** A bell hung from y 0, its mouth down, {@code i} the deepest first: 0 is the largest. */
    public static Sculpture bell(int i, int look) {
        Sculpture s = made(60 + i);
        Stone gold = metal(look);
        double k = 1.12 - 0.13 * i;
        double low = -13.0 * k;
        s.add(gold, Shape.join(0.8, Shape.limb(p(0.5, -2.4, 0.5), 3.4 * k, p(0.5, low * 0.62, 0.5), 4.6 * k), Shape.drum(0.5, 0.5, low, low * 0.6, 6.4 * k, 4.8 * k)).cut(0.0, Shape.drum(0.5, 0.5, low - 1, low * 0.45, 5.2 * k, 3.4 * k)), Shape.ring(0.5, low + 0.6, 0.5, 6.2 * k, 0.8));
        s.add(gold, Shape.ring(0, 0, 0, 1.4, 0.6).placed(Turn.to(0.5, -0.9, 0.5).pitch(90)));
        s.paint(Stone.EMBER, Shape.drum(0.5, 0.5, low * 0.62, low * 0.54, 9, 9));
        return s;
    }

    /** What strikes it, hung from the same place. */
    public static Sculpture clapper(int i) {
        Sculpture s = made(70 + i);
        double k = 1.12 - 0.13 * i;
        s.add(Stone.ASH, Shape.limb(p(0.5, -4.5 * k, 0.5), 0.5, p(0.5, -13.0 * k, 0.5), 0.5), Shape.ball(0.5, -13.6 * k, 0.5, 1.5 * k));
        return s;
    }

    // ------------------------------------------------------------------------------------------------------------- the sealed door
    /** A small block of the door; its rings' outer edges in them: the middle, the ring with the hollows, the outer ring. */
    public static final double SEAL = 1.0 / 5.0;
    static final double[] RINGS = {6.0, 12.6, 18.6};
    /** How far from its middle the hollows lie (small blocks). */
    public static final double HOLLOW = 9.4;

    /** Ring {@code i} of the door, flat in the plane z 0, its face to the south: 0 the middle, 1 with its three hollows, 2 the outer. */
    public static Sculpture ring(int i, int look) {
        Sculpture s = made(80 + i);
        Stone stone = look == 0 ? Stone.PALE : look == 1 ? Stone.DARK : Stone.WHITE;
        Stone gold = metal(look);
        double in = i == 0 ? 0.0 : RINGS[i - 1] + 0.5;
        double out = RINGS[i] - 0.4;
        Turn on = Turn.NONE.pitch(90); // a drum's height comes to the south
        Shape body = Shape.drum(0, 0, -2.0, 1.2, out, out);
        s.add(stone, (i == 0 ? body : body.cut(0.0, Shape.drum(0, 0, -9, 9, in, in))).placed(on));
        s.add(gold, Shape.ring(0, 1.0, 0, out - 0.7, 0.75).placed(on));
        List<Shape> marks = new ArrayList<>();
        if (i == 0) {
            // what the vault is of: a sun, a claw, a wave
            if (look == 0) {
                marks.add(Shape.drum(0, 0, 0.6, 2.2, 2.2, 2.0));
                for (int k = 0; k < 8; k++) {
                    double a = Math.PI * 2 * k / 8;
                    marks.add(Shape.limb(p(Math.sin(a) * 2.8, 1.4, Math.cos(a) * 2.8), 0.7, p(Math.sin(a) * 4.6, 1.4, Math.cos(a) * 4.6), 0.45));
                }
            } else if (look == 1) {
                for (int k = -1; k <= 1; k++) {
                    marks.add(Shape.rope(new double[][] {{k * 2.2 - 1.4, 1.4, 3.8, 0.4}, {k * 2.2, 1.6, 0.6, 1.0}, {k * 2.2 + 0.4, 1.4, -3.4, 0.6}}, 5));
                }
            } else {
                for (int k = 0; k < 3; k++) {
                    marks.add(Shape.rope(new double[][] {{-4.2, 1.4, 2.4 - 2.4 * k, 0.6}, {-2.0, 1.5, 0.8 - 2.4 * k, 0.8}, {0.4, 1.5, 2.4 - 2.4 * k, 0.8}, {2.4, 1.5, 0.8 - 2.4 * k, 0.8}, {4.2, 1.4, 2.0 - 2.4 * k, 0.6}}, 5));
                }
            }
        } else if (i == 1) {
            for (int k = 0; k < 3; k++) {
                double[] h = hollow(k);
                s.add(gold, Shape.ring(h[0], 1.1, -h[1], 2.9, 0.75).placed(on));
                marks.add(Shape.limb(p(-h[0] * 0.8, 1.2, h[1] * 0.8), 0.7, p(-h[0] * 1.15, 1.2, h[1] * 1.15), 0.7));
            }
        } else {
            for (int k = 0; k < 24; k++) {
                double a = Math.PI * 2 * (k + 0.5) / 24;
                marks.add(Shape.block(0, 0, 0, 0.5, 0.7, k % 2 == 0 ? 1.5 : 0.7, 0.0).placed(Turn.to(Math.sin(a) * 15.4, 1.3, Math.cos(a) * 15.4).yaw(Math.toDegrees(a))));
            }
        }
        List<Shape> placed = new ArrayList<>();
        marks.forEach(m -> placed.add(m.placed(on)));
        s.add(gold, placed.toArray(new Shape[0]));
        if (i == 1) {
            List<Shape> holes = new ArrayList<>();
            List<Shape> floors = new ArrayList<>();
            for (int k = 0; k < 3; k++) {
                double[] h = hollow(k);
                holes.add(Shape.drum(h[0], -h[1], 0.0, 3.0, 2.3, 2.3).placed(on));
                floors.add(Shape.drum(h[0], -h[1], -1.2, 0.0, 2.5, 2.5).placed(on));
            }
            s.lost(Shape.join(0.0, holes.toArray(new Shape[0])));
            s.paint(Stone.NIGHT, floors.toArray(new Shape[0]));
        }
        return s;
    }

    /** Where hollow {@code k} lies on the door: across and up from its middle (small blocks). */
    public static double[] hollow(int k) {
        double a = Math.PI * 2 * k / 3;
        return p(Math.sin(a) * HOLLOW, Math.cos(a) * HOLLOW);
    }

    // ------------------------------------------------------------------------------------------------------------- the relics
    public static final double RELIC = 1.0 / 16.0;

    /** Relic {@code i} (vault/Relic's order), its middle on the origin, about 12 small blocks across. */
    public static Sculpture relic(int i) {
        Sculpture s = made(90 + i);
        switch (i) {
            case 0 -> {
                // an eye of gold, rays round it
                s.add(Stone.GOLD, Shape.ring(0, 0, 0, 3.6, 1.0).placed(Turn.NONE.pitch(90)));
                for (int k = 0; k < 10; k++) {
                    double a = Math.PI * 2 * k / 10;
                    s.add(Stone.GOLD, Shape.limb(p(Math.sin(a) * 4.0, Math.cos(a) * 4.0, 0), 0.8, p(Math.sin(a) * (k % 2 == 0 ? 7.4 : 5.8), Math.cos(a) * (k % 2 == 0 ? 7.4 : 5.8), 0), 0.35));
                }
                s.add(Stone.EMBER, Shape.egg(0, 0, 0, 2.9, 2.9, 1.6));
                s.paint(Stone.NIGHT, Shape.block(0, 0, 0, 0.6, 1.7, 9, 0.0));
            }
            case 1 -> {
                // a fang in a gold cap
                s.add(Stone.BONE, Shape.rope(new double[][] {{-1.4, 4.0, 0, 2.5}, {-0.4, 0.0, 0, 2.1}, {1.6, -4.0, 0, 1.3}, {4.4, -7.0, 0, 0.4}}, 6));
                s.add(Stone.GOLD, Shape.block(-1.6, 4.6, 0, 3.0, 1.6, 2.6, 0.8), Shape.ball(-1.9, 7.2, 0, 1.2));
                s.add(Stone.RED, Shape.block(-1.6, 4.6, 2.6, 0.7, 0.7, 0.6, 0.0));
            }
            case 2 -> {
                // a heart of ember in a mane
                s.add(Stone.EMBER, Shape.join(1.0, Shape.ball(-2.0, 1.6, 0, 2.5), Shape.ball(2.0, 1.6, 0, 2.5), Shape.limb(p(0, 0.6, 0), 3.0, p(0, -4.6, 0), 0.8)));
                for (int k = 0; k < 11; k++) {
                    double a = Math.PI * 2 * k / 11;
                    s.add(Stone.GOLD, Shape.limb(p(Math.sin(a) * 4.6, Math.cos(a) * 4.6 - 0.4, -0.8), 1.0, p(Math.sin(a + 0.25) * 7.2, Math.cos(a + 0.25) * 7.2 - 0.4, -0.6), 0.45));
                }
            }
            case 3 -> {
                // a ring too large for any hand, a seal of amethyst on it
                s.add(Stone.GOLD, Shape.ring(0, 0, 0, 4.2, 1.1).placed(Turn.to(0, -2.0, 0).pitch(90)), Shape.block(0, 3.2, 0, 3.6, 1.4, 2.6, 0.5));
                s.add(Stone.VIOLET, Shape.block(0, 5.0, 0, 2.6, 1.1, 1.8, 0.6));
            }
            case 4 -> {
                // a pearl in an open shell, its ribs fanned out behind it
                for (int k = -3; k <= 3; k++) {
                    double way = Math.toRadians(k * 25.0);
                    s.add((k & 1) == 0 ? Stone.BRONZE : Stone.SEA, Shape.limb(p(0, -5.0, -1.6), 0.8, p(Math.sin(way) * 7.2, -5.0 + Math.cos(way) * 9.6, -3.0), 1.45));
                    s.add((k & 1) == 0 ? Stone.BRONZE : Stone.SEA, Shape.limb(p(0, -5.4, -1.6), 0.8, p(Math.sin(way) * 6.4, -5.0, -1.4 + Math.cos(way) * 6.4), 1.05));
                }
                s.add(Stone.PEARL, Shape.ball(0, -0.9, 1.4, 3.5));
            }
            default -> {
                // a feather of blue fire, gold at its quill
                s.add(Stone.AZURE, Shape.join(0.6, Shape.rope(new double[][] {{-3.4, -4.0, 0, 1.0}, {-1.6, -0.6, 0, 2.2}, {1.0, 3.2, 0, 2.3}, {4.2, 7.4, 0, 0.5}}, 6), Shape.limb(p(-1.8, -0.4, 0), 1.0, p(-3.8, 2.8, 0), 0.4), Shape.limb(p(0.2, 2.6, 0), 1.0, p(-1.4, 6.0, 0), 0.4), Shape.limb(p(1.4, 1.0, 0), 1.0, p(4.6, 1.2, 0), 0.4)));
                s.add(Stone.GOLD, Shape.limb(p(-3.6, -4.2, 0), 0.7, p(-5.4, -7.4, 0), 0.5), Shape.rope(new double[][] {{-3.4, -4.0, 0.9, 0.5}, {-1.6, -0.6, 1.2, 0.5}, {1.0, 3.2, 1.2, 0.5}, {3.0, 5.8, 0.6, 0.4}}, 6));
            }
        }
        return s;
    }

    /** The low stone a relic floats over: 1.1 blocks high, of small blocks of the kings' size. */
    public static Sculpture plinth(long seed) {
        Sculpture s = made(seed);
        s.add(Stone.GREY, Shape.block(0, 0.5, 0, 5.0, 0.5, 5.0, 0.0), Shape.block(0, 1.5, 0, 4.0, 0.5, 4.0, 0.0), Shape.block(0, 4.5, 0, 2.6, 2.6, 2.6, 0.4), Shape.block(0, 7.5, 0, 3.6, 0.6, 3.6, 0.0), Shape.block(0, 8.4, 0, 4.2, 0.5, 4.2, 0.0));
        s.paint(Stone.GOLD, Shape.block(0, 4.5, 0, 1.0, 1.0, 9, 0.0), Shape.block(0, 4.5, 0, 9, 1.0, 1.0, 0.0));
        return s;
    }

    /** What the vault keeps for those who come so far: a crown over a cushion of gold, 16 small blocks across. */
    public static final double PRIZE = 1.0 / 12.0;

    public static Sculpture crown(int look) {
        Sculpture s = made(99);
        s.add(Stone.GOLD, Shape.drum(0, 0, -3.0, 0.6, 6.4, 6.4).cut(0.0, Shape.drum(0, 0, -9, 9, 5.2, 5.2)), Shape.ring(0, -2.8, 0, 6.2, 0.8));
        for (int k = 0; k < 8; k++) {
            double a = Math.PI * 2 * k / 8;
            boolean tall = k % 2 == 0;
            s.add(Stone.GOLD, Shape.limb(p(Math.sin(a) * 5.9, 0, Math.cos(a) * 5.9), 1.3, p(Math.sin(a) * 7.0, tall ? 6.6 : 3.8, Math.cos(a) * 7.0), 0.4));
            s.add(tall ? look == 0 ? Stone.EMBER : look == 1 ? Stone.RED : Stone.PEARL : Stone.VIOLET, Shape.ball(Math.sin(a) * 6.6, -1.0, Math.cos(a) * 6.6, 0.8));
            if (tall) {
                s.add(Stone.PEARL, Shape.ball(Math.sin(a) * 7.1, 7.2, Math.cos(a) * 7.1, 0.8));
            }
        }
        return s;
    }
}
