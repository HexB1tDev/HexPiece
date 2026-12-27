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

/** The smaller things people left on the islands (pure): temples, circles, gates, wrecks, graves. Each at the origin, its floor on y 0, its front to the south. */
public final class Relics {
    private Relics() {
    }

    static double[] p(double... v) {
        return v;
    }

    /** A pillar at (x, z) from y0, {@code h} high, r thick: its base, its shaft, its capital when it is whole. */
    static void pillar(Sculpture s, Stone stone, double x, double z, double y0, double h, double r, boolean whole) {
        s.add(stone, Shape.block(x, y0 + 0.4, z, r + 0.6, 0.6, r + 0.6, 0), Shape.drum(x, z, y0 + 0.8, y0 + h, r, r * 0.92));
        if (whole) {
            s.add(stone, Shape.block(x, y0 + h + 0.4, z, r + 0.6, 0.5, r + 0.6, 0));
        }
    }

    /** A pillar's drum lying where it fell. */
    static void fallen(Sculpture s, Stone stone, long seed, double x, double z, double l, double r) {
        double a = Grain.at(seed, 1, 2, 3) * Math.PI;
        s.add(stone, Shape.limb(p(x - Math.sin(a) * l / 2, r * 0.55, z - Math.cos(a) * l / 2), r, p(x + Math.sin(a) * l / 2, r * 0.45, z + Math.cos(a) * l / 2), r * 0.95));
    }

    /** A sign of the first people, a block to a stroke, glowing on the south side of a stone: its middle at (x, y). */
    static Shape sign(long seed, double x, double y, double z0, double z1) {
        String[][] of = {{"www", "w..", "www", "..w", "www"}, {".w.", "www", ".w.", ".w.", "www"}, {"w.w", "w.w", ".w.", "w.w", "w.w"}, {"www", "w.w", "w.w", "w.w", ".w."}, {"w..", "www", "w.w", "www", "..w"}};
        return Idols.stamp(of[(int) (Grain.at(seed, 4, 4, 4) * of.length)], 'w', 1.0, x, y + 2.5, z0, z1);
    }

    /** Stones set on end in a ring, some joined over their heads, some down; in the middle a gate of three stones that leads nowhere any more. 30 across. */
    public static Sculpture circle(long seed) {
        Sculpture s = new Sculpture(seed).worn(0.16, 0.6);
        int n = 12;
        boolean[] up = new boolean[n];
        for (int i = 0; i < n; i++) {
            double a = Math.PI * 2 * (i + 0.5) / n;
            double luck = Grain.at(seed, i, 1, 0);
            up[i] = luck > 0.27;
            double x = Math.sin(a) * 13;
            double z = Math.cos(a) * 13;
            double deg = Math.toDegrees(a);
            Sculpture one = new Sculpture(seed + i).worn(0.16, 0.6);
            one.add(Stone.MENHIR, Shape.block(0, 0, 0, 1.9, 6.0, 1.3, 0.5));
            if (up[i]) {
                s.set(one, Turn.to(x, 2.6, z).yaw(180 - deg).roll(luck * 8 - 5));
                s.paint(Stone.WORDS, Shape.block(0, 1.4, 1.4, 0.55, 1.4, 0.8, 0).placed(Turn.to(x, 2.6, z).yaw(180 - deg)));
            } else {
                s.set(one, Turn.to(x * 1.3, 0.8, z * 1.3).yaw(180 - deg).pitch(84).roll(luck * 90));
            }
        }
        for (int i = 0; i < n; i++) {
            if (up[i] && up[(i + 1) % n] && Grain.at(seed, i, 2, 0) > 0.4) {
                double a = Math.PI * 2 * (i + 1.0) / n;
                s.add(Stone.MENHIR, Shape.block(0, 0, 0, 5.0, 1.1, 1.5, 0.4).placed(Turn.to(Math.sin(a) * 12.7, 9.6, Math.cos(a) * 12.7).yaw(-Math.toDegrees(a))));
            }
        }
        // the middle: a round floor two steps up, a groove of signs about it, the gate on it
        s.add(Stone.DARK, Shape.drum(0, 0, -4, 0.5, 7.5, 7.5), Shape.drum(0, 0, 0, 1.0, 6.5, 6.5));
        s.add(Stone.GREY, Shape.drum(0, 0, 0, 1.0, 5.6, 5.6));
        s.paint(Stone.WORDS, Shape.drum(0, 0, 0, 2.0, 5.4, 5.4).cut(0.0, Shape.drum(0, 0, -1, 3, 4.4, 4.4)));
        for (int k = -1; k <= 1; k += 2) {
            s.add(Stone.MENHIR, Shape.block(k * 3.0, 5.5, 0, 1.2, 5.0, 1.4, 0.3));
            s.paint(Stone.WORDS, Shape.block(k * 3.0, 5.0, 1.4, 0.55, 2.5, 0.8, 0), Shape.block(k * 3.0, 5.0, -1.4, 0.55, 2.5, 0.8, 0));
        }
        s.add(Stone.MENHIR, Shape.block(0, 11.4, 0, 5.4, 1.2, 1.7, 0.4).placed(Turn.NONE.roll(2)));
        s.add(Stone.WORDS, Shape.block(0, 12.0, 1.4, 1.0, 1.0, 0.8, 0));
        s.set(0, 1, 0, "minecraft:chest[facing=south]").set(-2, 1, 3, "minecraft:candle[candles=3,lit=true]").set(1, 1, 3, "minecraft:candle[candles=2,lit=true]");
        return s;
    }

    /** Watchers of the coast: a row of long stone heads, one of them on its face. */
    public static Sculpture watchers(long seed) {
        Sculpture s = new Sculpture(seed).worn(0.22, 0.5);
        int n = 3 + (int) (Grain.at(seed, 0, 0, 7) * 3);
        s.add(Stone.GREY, Shape.block(0, -1.6, 0, n * 3.6 + 1.5, 1.8, 4.0, 0.2));
        int down = (int) (Grain.at(seed, 0, 1, 7) * n);
        for (int i = 0; i < n; i++) {
            double x = (i - (n - 1) / 2.0) * 7.2;
            Sculpture h = new Sculpture(seed + i).worn(0.2, 0.5);
            h.add(Stone.ROCK.dry(), Shape.join(1.0, Shape.block(0, 5.5, 0, 2.7, 6.5, 2.3, 1.2), Shape.limb(p(-2.0, 9.6, 2.2), 0.95, p(2.0, 9.6, 2.2), 0.95), Shape.limb(p(0, 9.2, 2.6), 0.85, p(0, 5.4, 3.7), 1.25), Shape.block(0, 2.6, 2.2, 1.8, 0.75, 1.0, 0.4),
                Shape.block(0, 0.6, 1.6, 2.2, 1.0, 1.4, 0.5), Shape.block(-2.8, 6.5, -0.2, 0.6, 2.2, 0.9, 0.3), Shape.block(2.8, 6.5, -0.2, 0.6, 2.2, 0.9, 0.3), Shape.block(0, -1.5, -0.6, 3.6, 1.6, 2.4, 0.8)));
            h.paint(Stone.NIGHT, Shape.block(-1.5, 8.0, 2.4, 0.8, 0.5, 1.2, 0), Shape.block(1.5, 8.0, 2.4, 0.8, 0.5, 1.2, 0));
            double k = 0.95 + 0.25 * Grain.at(seed, i, 3, 7);
            s.set(h, i == down ? Turn.to(x + 1.0, 1.2, 4.6).yaw(14).pitch(82).sized(k) : Turn.to(x, 1.0, 0).roll(8 * Grain.at(seed, i, 2, 7) - 4).sized(k));
        }
        return s;
    }

    /** A sword no man could lift, driven into the hill to a third of its length: bright edges, a dark fuller with signs that glow yet. 40 high. */
    public static Sculpture blade(long seed) {
        Sculpture s = new Sculpture(seed).worn(0.0, 0.5);
        Sculpture w = new Sculpture(seed);
        w.add(Stone.WHITE, Shape.block(0, 10, 0, 3.5, 16.0, 1.0, 0.0));
        w.paint(Stone.DARK, Shape.block(0, 9, 0, 1.0, 15.0, 2.0, 0.0));
        for (int i = 0; i < 4; i++) {
            w.paint(Stone.WORDS, Shape.block(i % 2 == 0 ? -0.5 : 0.5, 8.5 + 4 * i, 0, 0.5, 1.0, 2.0, 0.0));
        }
        // the guard: its arms turned up at their ends; the grip wound with gold, the pommel and its jewel
        w.add(Stone.GOLD, Shape.join(0.3, Shape.rope(new double[][] {{0, 26.0, 0, 1.7}, {5.0, 26.4, 0, 1.4}, {8.6, 28.6, 0, 1.1}, {9.6, 31.0, 0, 0.6}}, 5).both(), Shape.block(0, 26.0, 0, 3.0, 2.0, 1.9, 0.5)));
        w.add(Stone.RED, Shape.block(0, 31.5, 0, 1.0, 4.5, 1.0, 0.0));
        w.paint(Stone.GOLD, Shape.block(0, 29.5, 0, 2, 0.5, 2, 0), Shape.block(0, 32.5, 0, 2, 0.5, 2, 0));
        w.add(Stone.GOLD, Shape.block(0, 37.6, 0, 2.0, 1.8, 1.6, 0.8));
        w.add(Stone.EMBER, Shape.block(0, 37.6, 0, 1.0, 1.0, 1.9, 0.0));
        w.add(Stone.EMBER, Shape.block(0, 26.0, 0, 1.0, 1.0, 2.2, 0.0));
        double way = Grain.at(seed, 3, 0, 0) < 0.5 ? -1 : 1;
        w.lost(Shape.egg(4.0, 12.5, 0, 1.6, 1.2, 3), Shape.egg(-4.0, 6.5, 0, 1.4, 1.0, 3), Shape.egg(4.2, 19.0, 0, 1.2, 0.8, 3));
        s.set(w, Turn.to(0, 0.5, 0).roll(way * 9));
        s.add(Stone.ROCK, Shape.join(1.5, Shape.egg(0, -1.5, 0, 9, 4.2, 7), Shape.egg(5, -1.5, 3, 6, 2.8, 5), Shape.egg(-6, -1.5, -2, 5, 2.6, 5)).rough(seed, 1.0, 4.0, null));
        // the hill split where it went in
        for (int i = 0; i < 6; i++) {
            double a = Math.PI * 2 * i / 6 + 0.3;
            s.add(Stone.MENHIR, Shape.block(0, 0, 0, 1.7, 2.8 + Grain.at(seed, i, 1, 1) * 1.6, 0.9, 0.3).placed(Turn.to(Math.sin(a) * 7.0, 1.8, Math.cos(a) * 6.0).yaw(-Math.toDegrees(a)).pitch(38)));
        }
        Ruin.rubble(s, Stone.MENHIR, seed, 8, 0, 0, 11);
        s.bare(Shape.block(0, 24, 0, 12, 20, 4, 0));
        return s;
    }

    /** An anchor as high as a mast, one arm of it under the ground, its chain going down into the earth beside it. 26 high. */
    public static Sculpture anchor(long seed) {
        Sculpture s = new Sculpture(seed).worn(0.0, 0.6);
        Sculpture w = new Sculpture(seed);
        w.add(Stone.DARK, Shape.block(0, 10.0, 0, 1.5, 10.0, 1.0, 0.2), Shape.rope(new double[][] {{-11.0, 9.0, 0, 1.0}, {-8.6, 3.4, 0, 1.5}, {-4.0, 0.2, 0, 1.9}, {0, -1.0, 0, 2.1}, {4.0, 0.2, 0, 1.9}, {8.6, 3.4, 0, 1.5}, {11.0, 9.0, 0, 1.0}}, 5));
        for (int k = -1; k <= 1; k += 2) {
            // the flukes: broad plates that end in a point
            w.add(Stone.DARK, Shape.join(0.3, Shape.limb(p(k * 7.4, 7.6, 0), 1.6, p(k * 11.4, 11.6, 0), 0.6), Shape.limb(p(k * 13.4, 5.8, 0), 1.6, p(k * 11.4, 11.6, 0), 0.6), Shape.limb(p(k * 7.8, 7.4, 0), 1.5, p(k * 13.2, 6.0, 0), 1.5)));
        }
        w.add(Stone.DARK, Shape.ring(0, 0, 0, 3.0, 0.95).placed(Turn.to(0, 23.4, 0).pitch(90)));
        w.add(Stone.TIMBER, Shape.block(0, 17.0, 0, 8.5, 1.3, 1.5, 0.3));
        w.add(Stone.DARK, Shape.block(-5.5, 17.0, 0, 0.6, 1.6, 1.8, 0.0), Shape.block(5.5, 17.0, 0, 0.6, 1.6, 1.8, 0.0));
        double way = Grain.at(seed, 3, 0, 0) < 0.5 ? -1 : 1;
        s.set(w, Turn.to(0, 2.6, 0).roll(way * 24));
        // links as large as a man, each turned to the next, the last ones half under
        for (int i = 0; i < 6; i++) {
            double x = -way * (12.0 + 3.6 * i);
            double z = 4.0 + 3.0 * Math.sin(i * 0.8);
            Turn at = Turn.to(x, i == 5 ? -0.8 : i % 2 == 0 ? 0.9 : 1.4, z).yaw(way * 12 * Math.cos(i * 0.8));
            s.add(Stone.DARK, Shape.join(0.0, Shape.limb(p(-1.6, 0, -1.4), 0.75, p(1.6, 0, -1.4), 0.75), Shape.limb(p(-1.6, 0, 1.4), 0.75, p(1.6, 0, 1.4), 0.75), Shape.limb(p(-2.4, 0, -0.8), 0.75, p(-2.4, 0, 0.8), 0.75),
                Shape.limb(p(2.4, 0, -0.8), 0.75, p(2.4, 0, 0.8), 0.75)).placed(i % 2 == 0 ? at : at.pitch(90)));
        }
        Ruin.rubble(s, Stone.MENHIR, seed, 6, way * 4, 0, 7);
        s.bare(Shape.block(0, 24, 0, 24, 18, 4, 0));
        return s;
    }

    /** Where a crew buried its own: mounds in two rows, a cross or a stone at each head, the captain's stone over them all. */
    public static Sculpture graves(long seed) {
        Sculpture s = new Sculpture(seed).worn(0.0, 0.4);
        for (int i = 0; i < 8; i++) {
            if (Grain.at(seed, i, 0, 5) < 0.12) {
                continue;
            }
            int x = (i % 4) * 5 - 8 + (Grain.at(seed, i, 1, 5) < 0.4 ? 1 : 0);
            int z = (i / 4) * 7 - 2;
            s.add(Stone.EARTH, Shape.block(x + 0.5, 0.0, z + 1.5, 0.5, 0.5, 1.5, 0));
            for (int k = 0; k < 3; k++) {
                s.set(x, 0, z + k, k == 0 && i % 2 == 0 ? "minecraft:podzol[snowy=false]" : "minecraft:coarse_dirt");
            }
            int kind = (int) (Grain.at(seed, i, 2, 5) * 4);
            if (kind == 0) {
                s.set(x, 0, z - 1, "minecraft:mossy_cobblestone_wall").set(x, 1, z - 1, "minecraft:stone_brick_slab[type=bottom]");
            } else if (kind == 1) {
                s.set(x, 0, z - 1, "minecraft:chiseled_stone_bricks");
            } else {
                s.set(x, 0, z - 1, "minecraft:spruce_fence").set(x, 1, z - 1, "minecraft:spruce_fence[east=true,west=true]").set(x, 2, z - 1, "minecraft:spruce_fence");
                s.set(x - 1, 1, z - 1, "minecraft:spruce_fence[east=true]").set(x + 1, 1, z - 1, "minecraft:spruce_fence[west=true]");
            }
        }
        s.add(Stone.EARTH, Shape.egg(0.5, 0.0, -9.0, 3.4, 1.3, 3.4));
        s.add(Stone.DARK, Shape.block(0.5, 2.5, -12.5, 2.5, 2.5, 1.5, 0), Shape.block(0.5, 6.0, -12.5, 1.5, 1.0, 0.5, 0));
        s.set(0, 7, -13, "minecraft:skeleton_skull[rotation=0]").set(-3, 0, -11, "minecraft:lantern[hanging=false]").set(3, 0, -11, "minecraft:lantern[hanging=false]");
        s.set(0, 0, -6, "minecraft:chiseled_stone_bricks").set(0, 1, -6, "minecraft:potted_red_tulip");
        return s;
    }

    // ------------------------------------------------------------------------------------------------------------- by the wayside
    /** A king's face, a pixel a block: b the brows' shadow, d eyes and mouth. */
    private static final String[] STERN = {
        "............",
        ".bbbb..bbbb.",
        ".bddb..bddb.",
        "..dd....dd..",
        "............",
        "............",
        "............",
        "...dddddd...",
        "............",
        "............"};

    /** A king's head, its neck's root at the origin, its face to the south, 14 wide, 19 high with the crown. */
    private static Sculpture kingHead(long seed) {
        Sculpture h = new Sculpture(seed).worn(0.08, 0.5);
        h.add(Stone.PALE, Shape.join(0.6, Shape.block(0, 6.5, 0, 6.5, 7.0, 6.5, 2.6), Shape.egg(-6.8, 7.0, -0.4, 1.4, 2.4, 1.8), Shape.egg(6.8, 7.0, -0.4, 1.4, 2.4, 1.8), Shape.limb(p(-5.0, 11.4, 5.8), 1.1, p(5.0, 11.4, 5.8), 1.1)).cut(0.0,
            Idols.stamp(STERN, 'b', 1.0, 0, 12.0, 6.0, 12), Idols.stamp(STERN, 'd', 1.0, 0, 12.0, 6.0, 12)), Shape.join(0.4, Shape.limb(p(0, 10.4, 6.4), 0.9, p(0, 6.8, 7.4), 1.4), Shape.limb(p(0, -4, 0), 3.6, p(0, 1, 0), 3.8)));
        h.paint(Stone.NIGHT, Idols.stamp(STERN, 'd', 1.0, 0, 12.0, 4.0, 12));
        List<Shape> beard = new ArrayList<>();
        for (int i = -2; i <= 2; i++) {
            beard.add(Shape.rope(new double[][] {{i * 2.2, 2.6 + Math.abs(i) * 0.8, 6.4 - 0.3 * i * i, 1.2}, {i * 1.8, -1.0, 7.2 - 0.2 * i * i, 1.3}, {i * 1.2, -4.0 + Math.abs(i), 6.6, 0.7}}, 3));
        }
        h.add(Stone.WHITE, beard.toArray(new Shape[0]));
        h.add(Stone.GOLD, Shape.block(0, 13.5, 0, 7.2, 1.0, 7.2, 1.6));
        for (int i = 0; i < 12; i++) {
            double a = Math.PI * 2 * i / 12;
            h.add(Stone.GOLD, Shape.limb(p(Math.sin(a) * 6.6, 14.0, Math.cos(a) * 6.6), 1.0, p(Math.sin(a) * 7.0, i % 3 == 0 ? 19.0 : 16.6, Math.cos(a) * 7.0), 0.5));
        }
        h.add(Stone.EMBER, Shape.block(0, 13.5, 7.0, 1.0, 1.0, 1.0, 0.0));
        h.bare(Shape.block(0, 6, 7, 8, 9, 3, 0));
        return h;
    }

    /** All that is left of somebody who was once very great: two legs on a plinth, broken at the knee, the crowned head on its cheek before it. 34 across, 20 high. */
    public static Sculpture feet(long seed) {
        Sculpture s = new Sculpture(seed).worn(0.08, 0.5);
        s.add(Stone.GREY, Shape.block(0, 2.0, 0, 8.0, 2.0, 7.0, 0.1), Shape.block(0, 3.5, 0, 9.0, 0.5, 8.0, 0.0), Shape.block(0, 0.5, 0, 9.0, 0.5, 8.0, 0.0), Shape.block(0, -2.0, 0, 10.0, 2.0, 9.0, 0.0));
        s.paint(Stone.GOLD, Shape.block(0, 2.0, 7.4, 4.0, 0.5, 1.0, 0.0));
        double cut = 13.0 + 4 * Grain.at(seed, 1, 0, 0);
        double slant = Grain.at(seed, 1, 0, 1) < 0.5 ? -0.5 : 0.5;
        for (int k = -1; k <= 1; k += 2) {
            double high = cut + (k * slant > 0 ? 3.5 : -2.0);
            Shape leg = Shape.join(0.8, Shape.limb(p(k * 3.6, 5.2, -1.6), 2.0, p(k * 3.4, 12.0, -1.8), 2.8), Shape.limb(p(k * 3.4, 12.0, -1.8), 2.8, p(k * 3.2, 24.0, -1.4), 3.0)).below(p(0, high, 0), p(slant * 0.8, 0.8, 0.33));
            s.add(Stone.PALE, leg, Shape.join(0.6, Shape.egg(k * 3.6, 4.9, 1.4, 2.1, 1.6, 4.6), Shape.ball(k * 3.0, 4.6, 5.0, 1.0), Shape.ball(k * 4.4, 4.6, 4.6, 0.9)));
            s.add(Stone.GOLD, Shape.ring(k * 3.6, 7.0, -1.6, 2.1, 0.7));
        }
        double way = Grain.at(seed, 2, 0, 0) < 0.5 ? 1 : -1;
        s.set(kingHead(seed), Turn.to(way * 12.0, 4.4, 11.0).yaw(way * 0).roll(-way * 90));
        Ruin.rubble(s, Stone.PALE, seed, 10, way * 8, 3, 9);
        return s;
    }

    /** One stone on end, a sign cut into it that glows yet. 8 high. */
    public static Sculpture stone(long seed) {
        Sculpture s = new Sculpture(seed).worn(0.2, 0.7);
        double high = 5.0 + 2.0 * Grain.at(seed, 1, 0, 0);
        s.add(Stone.MENHIR, Shape.join(0.5, Shape.block(0.5, high * 0.5 - 1.0, 0, 2.6, high * 0.5 + 1.0, 1.3, 0.6), Shape.block(-0.4, high, 0, 1.7, 1.6, 1.1, 0.7)).placed(Turn.NONE.roll(10 * Grain.at(seed, 2, 0, 0) - 5)));
        s.paint(Stone.WORDS, sign(seed, 0.5, Math.floor(high * 0.62), 0.6, 3.0));
        s.set(-1, 0, 2, "minecraft:candle[candles=3,lit=false]").set(1, 0, 2, "minecraft:decorated_pot[facing=south]");
        s.bare(Shape.block(0, 4, 2, 2, 4, 1, 0));
        Ruin.rubble(s, Stone.MENHIR, seed, 4, 0, 0, 3);
        return s;
    }

    /** What a crew left when it broke camp in a hurry: a cold fire, logs to sit on, a sail for a roof, stores. */
    public static Sculpture camp(long seed) {
        Sculpture s = new Sculpture(seed).worn(0.0, 0.1);
        s.set(0, 0, 0, "minecraft:campfire[lit=false,facing=south,signal_fire=false]");
        s.set(-3, 0, 0, "minecraft:stripped_spruce_log[axis=z]").set(-3, 0, 1, "minecraft:stripped_spruce_log[axis=z]").set(0, 0, 3, "minecraft:stripped_spruce_log[axis=x]").set(1, 0, 3, "minecraft:stripped_spruce_log[axis=x]");
        // the sail between two posts, down to the ground behind
        for (int x = -2; x <= 3; x++) {
            s.set(x, 3, -4, "minecraft:white_wool").set(x, 2, -5, x == 1 ? "minecraft:light_gray_wool" : "minecraft:white_wool").set(x, 1, -6, "minecraft:white_wool").set(x, 0, -7, x == -1 ? "#none" : "minecraft:light_gray_wool");
        }
        for (int y = 0; y <= 2; y++) {
            s.set(-2, y, -4, "minecraft:spruce_fence").set(3, y, -4, "minecraft:spruce_fence");
        }
        s.set(-1, 0, -5, "minecraft:barrel[facing=up]").set(0, 0, -6, "minecraft:barrel[facing=south]").set(2, 0, -5, "minecraft:hay_block[axis=x]").set(3, 0, 0, "minecraft:lantern[hanging=false]");
        return s;
    }
}
