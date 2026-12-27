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

import static com.hexhaki.piece.ruin.Mason.EAST;
import static com.hexhaki.piece.ruin.Mason.NORTH;
import static com.hexhaki.piece.ruin.Mason.SOUTH;
import static com.hexhaki.piece.ruin.Mason.WEST;

import java.util.ArrayList;
import java.util.List;

/** What lies between the great ruins (pure): shrines by the way, a mill, a chapel, a house in a tree, a cave of stores. Each at the origin, the ground's top block on y -1, its front to the south. */
public final class Finds {
    private Finds() {
    }

    static double[] p(double... v) {
        return v;
    }

    // ------------------------------------------------------------------------------------------------------------- by the way
    /** A stepped pedestal under an idol, 7 by 7, its top at y {@code h}: a foot, a sunk die with a sign on every side, a cornice. */
    private static void pedestal(Mason m, Mason die, int h) {
        m.box(-3, -4, -3, 3, -1, 3).rim(-3, 0, -3, 3, 3, false).box(-2, 0, -2, 2, 0, 2);
        die.box(-1, 1, -1, 1, h - 2, 1);
        for (int k = 0; k < 4; k++) {
            Mason f = m.at(0, 0, 0, k);
            for (int y = 1; y < h - 1; y++) {
                f.b(-2, y, -2);
            }
            for (int x = -1; x <= 1; x++) {
                f.st(x, 1, -2, SOUTH, false).st(x, h - 2, -2, SOUTH, true);
            }
        }
        m.rim(-3, h - 1, -3, 3, 3, true).box(-2, h - 1, -2, 2, h - 1, 2);
    }

    /** Offerings before a shrine: a bowl, candles, somebody's flowers. */
    private static void offerings(Mason m, int z) {
        m.sl(-1, 0, z, false).sl(0, 0, z, false).sl(1, 0, z, false);
        m.raw(-2, 0, z, "decorated_pot[facing=south]").raw(2, 0, z, "potted_red_tulip").raw(-2, 0, z - 1, "candle[candles=3,lit=true]").raw(2, 0, z - 1, "candle[candles=2,lit=true]");
    }

    /** The sun's stone: the laughing sun on a stele, a flight of gold rays about it, coals either side. 13 across, 15 high. */
    public static Sculpture sunstone(long seed) {
        Sculpture s = new Sculpture(seed).worn(0.0, 0.55);
        Mason m = Mason.on(s, seed, Stone.GREY);
        Mason pale = m.in(Stone.PALE);
        m.box(-7, -4, -3, 7, -1, 4).rim(-7, 0, -3, 7, 4, false).box(-6, 0, -2, 6, 0, 3).rim(-6, 1, -2, 6, 1, false).box(-5, 1, -1, 5, 1, 0);
        // the slab the sun is set in, its shoulders cut away
        for (int y = 2; y <= 13; y++) {
            int half = y > 12 ? 3 : y > 11 ? 4 : 5;
            for (int x = -half; x <= half; x++) {
                pale.b(x, y, -1);
            }
        }
        pale.st(-5, 12, -1, EAST, false).st(5, 12, -1, WEST, false).st(-4, 13, -1, EAST, false).st(4, 13, -1, WEST, false);
        Halls.sun(m, 0, 7, 0);
        for (int k = -1; k <= 1; k += 2) {
            pale.box(6 * k, 2, -1, 6 * k, 9, 0).st(6 * k, 10, -1, k > 0 ? WEST : EAST, false).st(6 * k, 10, 0, k > 0 ? WEST : EAST, false).st(7 * k, 1, 0, k > 0 ? WEST : EAST, false);
            m.raw(6 * k, 5, 1, "gold_block").post(6 * k, 1, 3).raw(6 * k, 2, 3, "lantern[hanging=false]");
        }
        for (int x = -4; x <= 4; x++) {
            m.st(x, 1, 2, NORTH, false);
        }
        // behind: three pilasters, dark panels sunk between them
        for (int x = -4; x <= 4; x++) {
            if (x % 4 == 0) {
                pale.box(x, 2, -2, x, 10, -2).st(x, 11, -2, SOUTH, false);
            } else {
                m.in(Stone.DARK).box(x, 3, -1, x, 9, -1);
                pale.st(x, 2, -2, SOUTH, false).st(x, 10, -2, SOUTH, true);
            }
        }
        m.raw(0, 14, -1, "gold_block");
        offerings(m, 6);
        double a = Grain.at(seed, 1, 0, 0);
        s.lost(Shape.egg(a < 0.5 ? -6.5 : 7.5, 12.0, -0.5, 2.6, 3.4, 3.0));
        Ruin.rubble(s, Stone.PALE, seed, 4, a < 0.5 ? -8 : 8, 1, 2.5);
        return s;
    }

    /** A lion that has sat on its pedestal longer than the road beside it. 7 across, 16 high. */
    public static Sculpture lionstone(long seed) {
        Sculpture s = new Sculpture(seed).worn(0.0, 0.5);
        Mason m = Mason.on(s, seed, Stone.PALE);
        Mason grey = m.in(Stone.GREY);
        pedestal(grey.at(0, 0, -1, 0), m.in(Stone.DARK).at(0, 0, -1, 0), 5);
        grey.box(-2, 4, -5, 2, 4, 2).rim(-3, 4, -5, 3, 2, true);
        Halls.lion(m.at(0, 5, 0, 0));
        for (int k = 0; k < 4; k++) {
            m.at(0, 0, -1, k).raw(0, 2, -2, "chiseled_sandstone");
        }
        offerings(grey, 4);
        return s;
    }

    /** A tortoise that carries a tablet of the old words on its back. 11 across, 14 high. */
    public static Sculpture tablet(long seed) {
        Sculpture s = new Sculpture(seed).worn(0.0, 0.6);
        Mason m = Mason.on(s, seed, Stone.GREY);
        Mason dark = m.in(Stone.DARK);
        Mason sea = m.in(Stone.SEA);
        m.box(-5, -4, -6, 5, -1, 7).rim(-5, 0, -6, 5, 7, false).box(-4, 0, -5, 4, 0, 6);
        // the shell, its rim gilded once; feet at its corners, a tail, the head held up under heavy brows
        s.worn(0.05, 0.6);
        s.add(Stone.SEA, Shape.egg(0.5, 0.6, -0.4, 4.6, 4.4, 5.6).below(p(0, 1.6, 0), p(0, -1, 0)));
        s.add(Stone.GOLD, Shape.egg(0.5, 1.5, -0.4, 5.0, 0.7, 6.0));
        for (int k = -1; k <= 1; k += 2) {
            s.add(Stone.DARK, Shape.join(0.4, Shape.limb(p(0.5 + k * 3.2, 1.8, 3.6), 1.3, p(0.5 + k * 5.0, 1.4, 5.0), 1.1)), Shape.limb(p(0.5 + k * 3.2, 1.8, -4.4), 1.2, p(0.5 + k * 4.8, 1.4, -5.4), 1.0));
        }
        s.add(Stone.DARK, Shape.limb(p(0.5, 1.6, -5.4), 0.9, p(0.5, 1.2, -7.6), 0.5));
        s.add(Stone.GREY, Shape.join(0.6, Shape.limb(p(0.5, 2.2, 4.4), 1.6, p(0.5, 4.8, 6.4), 1.4), Shape.egg(0.5, 5.7, 7.4, 2.0, 1.7, 2.2)), Shape.egg(0.5, 4.3, 8.6, 1.2, 0.6, 1.8));
        s.add(Stone.BONE, Shape.limb(p(0.5, 5.6, 9.4), 0.9, p(0.5, 4.9, 10.3), 0.6));
        s.add(Stone.SEA, Shape.egg(0.5, 7.2, 6.8, 1.3, 0.7, 1.6));
        s.paint(Stone.EMBER, Shape.block(0.5, 5.9, 8.2, 2.4, 0.5, 0.5, 0.0));
        s.paint(Stone.GREY, Shape.block(0.5, 5.9, 8.2, 1.0, 0.5, 1.6, 0.0));
        // the tablet: a dragon's crest over a dark face with a sign cut in it
        Mason pale = m.in(Stone.PALE);
        pale.box(-2, 4, -1, 2, 10, 0);
        for (int y = 5; y <= 9; y++) {
            for (int x = -1; x <= 1; x++) {
                m.raw(x, y, 0, "obsidian").raw(x, y, -1, "obsidian");
            }
        }
        String[][] of = {{"w.w", "www", ".w.", "www", ".w."}, {"www", "..w", "www", "w..", "www"}, {".w.", "w.w", "www", "w.w", "w.w"}};
        String[] sign = of[(int) (Grain.at(seed, 6, 6, 6) * 3)];
        for (int r = 0; r < 5; r++) {
            for (int x = 0; x < 3; x++) {
                if (sign[r].charAt(x) == 'w') {
                    m.raw(x - 1, 9 - r, 0, "crying_obsidian").raw(1 - x, 9 - r, -1, "crying_obsidian");
                }
            }
        }
        sea.st(-3, 11, 0, EAST, true).st(3, 11, 0, WEST, true).st(-3, 11, -1, EAST, true).st(3, 11, -1, WEST, true).box(-2, 11, -1, 2, 11, 0).st(-2, 12, 0, EAST, false).st(2, 12, 0, WEST, false).st(-2, 12, -1, EAST, false).st(2, 12, -1, WEST, false).box(-1, 12, -1, 1, 12, 0);
        m.raw(0, 11, 0, "gold_block").raw(0, 11, -1, "gold_block").raw(0, 13, 0, "gold_block").raw(0, 13, -1, "gold_block");
        offerings(m, 11);
        return s;
    }

    /** A red gate before a little house of a god, lanterns of stone on the way to it. 13 across, 14 long, 11 high. */
    public static Sculpture shrine(long seed) {
        Sculpture s = new Sculpture(seed).worn(0.0, 0.6);
        Mason m = Mason.on(s, seed, Stone.GREY);
        String red = "stripped_mangrove_log";
        // the path, broken at its edges
        for (int z = -4; z <= 9; z++) {
            for (int x = -2; x <= 2; x++) {
                if (Math.abs(x) < 2 || m.luck(x, 0, z, 1) < 0.55) {
                    m.raw(x, -1, z, m.luck(x, 1, z, 1) < 0.5 ? "stone_bricks" : m.luck(x, 2, z, 1) < 0.5 ? "polished_andesite" : "mossy_stone_bricks");
                }
            }
        }
        // the gate: two posts leaning on their feet, a beam between, the long roof turned up at its ends
        for (int k = -1; k <= 1; k += 2) {
            m.b(4 * k, -1, 6).b(4 * k, 0, 6).rim(4 * k - 1, 0, 5, 4 * k + 1, 7, false).b(4 * k, 0, 6);
            m.rawBox(4 * k, 1, 6, 4 * k, 8, 6, red + "[axis=y]");
            m.raw(5 * k, 6, 6, red + "[axis=x]").raw(6 * k, 6, 6, "mangrove_stairs[facing=" + (k > 0 ? "west" : "east") + ",half=top]");
            m.raw(5 * k, 9, 6, "polished_blackstone").raw(6 * k, 9, 6, "polished_blackstone").raw(7 * k, 9, 6, "polished_blackstone_stairs[facing=" + (k > 0 ? "west" : "east") + ",half=top]").raw(7 * k, 10, 6, "polished_blackstone_slab[type=bottom]")
                .raw(8 * k, 10, 6, "polished_blackstone_slab[type=bottom]");
            m.raw(2 * k, 5, 6, "chain[axis=y]").raw(2 * k, 4, 6, "lantern[hanging=true]");
        }
        m.rawBox(-4, 6, 6, 4, 6, 6, red + "[axis=x]").rawBox(-5, 8, 6, 5, 8, 6, red + "[axis=x]").rawBox(-5, 9, 6, 5, 9, 6, "polished_blackstone").raw(0, 7, 6, "gold_block");
        for (int x = -6; x <= 6; x++) {
            m.raw(x, 10, 6, "polished_blackstone_slab[type=bottom]");
        }
        // lanterns of stone either side of the way
        for (int k = -1; k <= 1; k += 2) {
            m.b(4 * k, 0, 1).post(4 * k, 1, 1).b(4 * k, 2, 1).raw(4 * k, 3, 1, "lantern[hanging=false]").raw(4 * k, 4, 1, "stone_brick_slab[type=bottom]");
            for (int side = 0; side < 4; side++) {
                m.at(4 * k, 0, 1, side).raw(0, 3, -1, "iron_bars").st(0, 2, -1, SOUTH, true).st(0, 4, -1, SOUTH, false);
            }
        }
        // the house: raised on posts of stone, its doors ajar, a gold sun within
        m.box(-3, -4, -8, 3, 0, -3).rim(-4, 0, -9, 4, -2, false).rim(-3, 1, -8, 3, -3, true).box(-2, 1, -7, 2, 1, -4);
        for (int x = -2; x <= 2; x += 4) {
            m.rawBox(x, 2, -7, x, 4, -7, red + "[axis=y]").rawBox(x, 2, -4, x, 4, -4, red + "[axis=y]");
            m.rawBox(x, 2, -6, x, 4, -5, "spruce_planks");
        }
        m.rawBox(-1, 2, -7, 1, 4, -7, "spruce_planks").rawBox(-1, 4, -4, 1, 4, -4, "spruce_planks");
        m.raw(-1, 2, -3, "spruce_trapdoor[facing=west,half=bottom,open=true]").raw(1, 2, -3, "spruce_trapdoor[facing=east,half=bottom,open=true]").raw(-1, 3, -3, "spruce_trapdoor[facing=west,half=bottom,open=true]").raw(1, 3, -3, "spruce_trapdoor[facing=east,half=bottom,open=true]");
        m.clear(-1, 2, -6, 1, 3, -4).raw(0, 2, -6, "gold_block").raw(0, 3, -6, "lantern[hanging=false]").raw(-1, 2, -6, "candle[candles=4,lit=true]").raw(1, 2, -6, "decorated_pot[facing=south]").raw(0, 2, -4, "chest[facing=south]");
        for (int i = 0; i <= 3; i++) {
            for (int z = -9; z <= -2; z++) {
                String at = Math.abs(z + 5.5) > 3 ? "polished_blackstone" : "deepslate_tile";
                m.raw(-4 + i, 5 + i, z, at + "_stairs[facing=east,half=bottom]").raw(4 - i, 5 + i, z, at + "_stairs[facing=west,half=bottom]");
                m.raw(-3 + i, 5 + i, z, i == 3 ? "polished_blackstone" : Math.abs(z + 5.5) > 2 ? "polished_blackstone" : "deepslate_tiles").raw(3 - i, 5 + i, z, "deepslate_tiles");
            }
        }
        for (int i = 0; i < 3; i++) {
            for (int x = -3 + i; x <= 3 - i; x++) {
                m.raw(x, 5 + i, -7, red + "[axis=x]").raw(x, 5 + i, -4, red + "[axis=x]");
            }
        }
        for (int z = -10; z <= -1; z++) {
            m.raw(0, 9, z, "polished_blackstone_slab[type=bottom]");
        }
        m.raw(0, 6, -3, "gold_block").raw(-1, 1, -2, "stone_brick_stairs[facing=north,half=bottom]").raw(0, 1, -2, "stone_brick_stairs[facing=north,half=bottom]").raw(1, 1, -2, "stone_brick_stairs[facing=north,half=bottom]");
        m.box(-1, 0, -2, 1, 0, -2);
        for (int x = -1; x <= 1; x++) {
            m.st(x, 0, -1, NORTH, false);
        }
        return s;
    }

    /** A needle of pale stone, gilded at its point, four braziers round it; by its seed whole, or broken in two. 15 across, 30 high. */
    public static Sculpture obelisk(long seed) {
        Sculpture s = new Sculpture(seed).worn(0.0, 0.3);
        Mason m = Mason.on(s, seed, Stone.PALE);
        Mason grey = m.in(Stone.GREY);
        grey.box(-6, -4, -6, 6, -1, 6).rim(-6, 0, -6, 6, 6, false).box(-5, 0, -5, 5, 0, 5).rim(-4, 1, -4, 4, 4, false).box(-3, 1, -3, 3, 1, 3);
        boolean broken = Grain.at(seed, 3, 3, 0) < 0.55;
        int cut = broken ? 11 + (int) (5 * Grain.at(seed, 3, 3, 1)) : 99;
        m.box(-2, 2, -2, 2, 4, 2).rim(-3, 2, -3, 3, 3, false).rim(-3, 4, -3, 3, 3, true);
        for (int k = 0; k < 4; k++) {
            m.at(0, 0, 0, k).raw(0, 3, -2, "gold_block").raw(-1, 3, -2, "chiseled_sandstone").raw(1, 3, -2, "chiseled_sandstone");
        }
        for (int y = 5; y < Math.min(cut, 26); y++) {
            needle(m, y);
        }
        if (!broken) {
            m.rim(-2, 26, -2, 2, 2, true);
            m.in(Stone.GOLD).box(-1, 26, -1, 1, 27, 1).b(0, 28, 0).b(0, 29, 0);
            for (int k = 0; k < 4; k++) {
                m.at(0, 0, 0, k).raw(0, 28, -1, "raw_gold_block");
            }
            m.raw(0, 30, 0, "lightning_rod[facing=up]");
        } else {
            m.st(-1, cut, -1, SOUTH, false).b(0, cut, 0).st(1, cut, 0, WEST, false).sl(0, cut, 1, false).b(0, cut, -1).st(0, cut + 1, 0, NORTH, false);
            // the rest of it, where it fell: a length, a gap, the gilded point driven into the turf
            int way = Grain.at(seed, 3, 3, 2) < 0.5 ? 1 : -1;
            int long1 = 24 - cut;
            for (int i = 0; i < long1; i++) {
                int x = way * (9 + i);
                boolean gap = i == long1 / 2;
                for (int y = -1; y <= 1; y++) {
                    for (int z = -1; z <= 1; z++) {
                        if (gap || i == 0 && y > 0) {
                            continue;
                        }
                        m.raw(x, y, z + 3, y == 0 && z == 0 || z == 0 && y == 1 && i % 3 == 1 ? "chiseled_sandstone" : m.luck(x, y, z, 5) < 0.6 ? "cut_sandstone" : "smooth_sandstone");
                    }
                }
                if (gap) {
                    m.sl(x, 0, 3, false).sl(x, 0, 2, false);
                }
            }
            int x = way * (9 + long1);
            m.in(Stone.GOLD).box(Math.min(x, x + way), -1, 2, Math.max(x, x + way), 0, 4).b(x + 2 * way, -1, 3).b(x + 2 * way, 0, 3).b(x, 1, 3);
            Ruin.rubble(s, Stone.PALE, seed, 6, way * 8, 3, 3);
        }
        for (int k = 0; k < 4; k++) {
            Halls.brazier(grey.at(0, 0, 0, k), -5, 1, -5, k != 2);
        }
        for (int z = 6; z <= 12; z++) {
            for (int x = -2; x <= 2; x++) {
                if (m.luck(x, 0, z, 8) < 1.25 - 0.08 * z) {
                    (Math.abs(x) == 2 ? grey : m).b(x, -1, z);
                }
            }
        }
        m.raw(0, 1, 5, "decorated_pot[facing=south]").raw(-1, 1, 5, "candle[candles=2,lit=true]");
        return s;
    }

    /** One course of the needle: three by three, a line of signs up the middle of every side. */
    private static void needle(Mason m, int y) {
        for (int x = -1; x <= 1; x++) {
            for (int z = -1; z <= 1; z++) {
                boolean mid = (x == 0) != (z == 0);
                m.raw(x, y, z, y % 7 == 4 ? "gold_block" : mid ? y % 3 == 0 ? "chiseled_sandstone" : "cut_sandstone" : m.luck(x, y, z, 5) < 0.8 ? "smooth_sandstone" : "sandstone");
            }
        }
    }

    /** An old well under its little roof; whoever climbs down it finds that somebody else did before. 9 across, 8 high, 11 deep. */
    public static Sculpture well(long seed) {
        Sculpture s = new Sculpture(seed).worn(0.0, 0.75);
        Mason m = Mason.on(s, seed, Stone.GREY);
        // the shaft and, off its foot, a room
        m.box(-2, -12, -2, 2, -1, 2).clear(-1, -11, -1, 1, 1, 1);
        m.rawBox(-1, -11, -1, 1, -11, 1, "water");
        for (int y = -11; y <= 0; y++) {
            m.raw(-1, y, 0, "ladder[facing=east]").b(-2, y, 0);
            if (y % 4 == 0) {
                m.raw(1, y, 1, "chiseled_stone_bricks").raw(1, y, -1, "chiseled_stone_bricks");
            }
        }
        m.box(-3, -13, -11, 3, -5, -2).clear(-2, -11, -10, 2, -7, -3).clear(0, -10, -2, 0, -8, -2);
        m.box(-1, -10, -2, -1, -8, -2).box(1, -10, -2, 1, -8, -2);
        for (int z = -10; z <= -3; z++) {
            for (int x = -2; x <= 2; x++) {
                m.raw(x, -11, z, m.luck(x, 0, z, 3) < 0.5 ? "stone_bricks" : m.luck(x, 0, z, 4) < 0.5 ? "cobblestone" : "gravel");
            }
            if (z % 3 == 0) {
                m.raw(-2, -10, z, "stripped_dark_oak_log[axis=y]").raw(-2, -9, z, "stripped_dark_oak_log[axis=y]").raw(-2, -8, z, "stripped_dark_oak_log[axis=y]").raw(2, -10, z, "stripped_dark_oak_log[axis=y]").raw(2, -9, z, "stripped_dark_oak_log[axis=y]").raw(2, -8, z, "stripped_dark_oak_log[axis=y]");
                m.rawBox(-2, -7, z, 2, -7, z, "stripped_dark_oak_log[axis=x]");
            }
        }
        m.raw(0, -10, -10, "chest[facing=south]").raw(-1, -10, -10, "barrel[facing=up]").raw(1, -10, -10, "barrel[facing=south]").raw(1, -9, -10, "lantern[hanging=false]").raw(2, -10, -7, "red_wool").raw(2, -10, -8, "white_wool").raw(-2, -10, -7, "spruce_fence").raw(-2, -9, -7, "candle[candles=2,lit=true]")
            .raw(-1, -10, -7, "spruce_stairs[facing=east,half=bottom]").raw(2, -10, -4, "decorated_pot[facing=west]").raw(-2, -10, -5, "skeleton_skull[rotation=5]").raw(0, -7, -5, "chain[axis=y]").raw(0, -8, -5, "lantern[hanging=true]");
        // the curb, cornered and stepped
        m.walls(-2, 0, -2, 2, 0, 2);
        for (int k = 0; k < 4; k++) {
            Mason f = m.at(0, 0, 0, k);
            f.st(-1, 0, -3, SOUTH, false).st(0, 0, -3, SOUTH, false).st(1, 0, -3, SOUTH, false).sl(-1, 1, -2, false).sl(0, 1, -2, false).sl(1, 1, -2, false).b(-2, 0, -2);
            f.raw(-2, 1, -2, "stripped_dark_oak_log[axis=y]").raw(-2, 2, -2, "dark_oak_fence").raw(-2, 3, -2, "dark_oak_fence").raw(-2, 4, -2, "stripped_dark_oak_log[axis=y]");
        }
        m.clear(-1, 0, -1, 1, 3, 1).raw(-1, 0, 0, "ladder[facing=east]");
        // the roof, its ridge from east to west, the windlass under it, the bucket on its chain
        for (int x = -3; x <= 3; x++) {
            for (int i = 0; i < 3; i++) {
                String w = Math.abs(x) == 3 ? "dark_oak" : "spruce";
                m.raw(x, 4 + i, 3 - i, w + "_stairs[facing=north,half=bottom]").raw(x, 4 + i, -3 + i, w + "_stairs[facing=south,half=bottom]");
                if (i > 0) {
                    m.raw(x, 3 + i, 3 - i, Math.abs(x) == 2 ? "stripped_dark_oak_log[axis=z]" : Math.abs(x) == 3 ? "dark_oak_stairs[facing=south,half=top]" : "").raw(x, 3 + i, -3 + i, Math.abs(x) == 2 ? "stripped_dark_oak_log[axis=z]" : Math.abs(x) == 3 ? "dark_oak_stairs[facing=north,half=top]" : "");
                }
            }
            m.raw(x, 6, 0, "dark_oak_planks").raw(x, 7, 0, "dark_oak_slab[type=bottom]");
        }
        m.rawBox(-2, 3, 0, 2, 3, 0, "stripped_spruce_log[axis=x]").raw(0, 2, 0, "chain[axis=y]").raw(0, 1, 0, "chain[axis=y]").raw(0, 0, 0, "cauldron").raw(3, 3, 0, "lever[face=wall,facing=east,powered=false]");
        m.raw(4, 0, 2, "barrel[facing=up]").raw(4, 0, 1, "composter").raw(-4, 0, 2, "spruce_stairs[facing=west,half=bottom]").raw(-4, 0, 1, "spruce_stairs[facing=west,half=bottom]").raw(3, 0, 3, "potted_red_tulip").raw(-3, 0, -3, "decorated_pot[facing=south]");
        for (int z = 4; z <= 9; z++) {
            for (int x = -1; x <= 1; x++) {
                if (m.luck(x, 0, z, 8) < 1.3 - 0.1 * z) {
                    m.b(x, -1, z);
                }
            }
        }
        return s;
    }

    /** A cage at a parting of the ways, somebody in it yet, a board that says why. 7 across, 9 high. */
    public static Sculpture cage(long seed) {
        Sculpture s = new Sculpture(seed).worn(0.0, 0.4);
        Mason m = Mason.on(s, seed, Stone.GREY);
        m.box(-3, -3, -1, -1, -1, 1).rim(-3, 0, -1, -1, 1, false).b(-2, 0, 0);
        m.rawBox(-2, 1, 0, -2, 8, 0, "dark_oak_log[axis=y]").rawBox(-1, 8, 0, 2, 8, 0, "dark_oak_log[axis=x]").raw(-3, 8, 0, "dark_oak_log[axis=x]");
        m.raw(-1, 7, 0, "dark_oak_stairs[facing=west,half=top]").raw(-1, 6, 0, "dark_oak_trapdoor[facing=east,half=top,open=true]").raw(-2, 9, 0, "dark_oak_slab[type=bottom]").raw(-3, 7, 0, "dark_oak_stairs[facing=east,half=top]");
        m.raw(1, 7, 0, "chain[axis=y]").raw(1, 6, 0, "chain[axis=y]");
        // the cage
        m.raw(1, 5, 0, "dark_oak_slab[type=top]").raw(1, 2, 0, "dark_oak_slab[type=bottom]").raw(1, 3, 0, "skeleton_skull[rotation=1]");
        for (int k = 0; k < 4; k++) {
            m.at(1, 0, 0, k).raw(0, 3, -1, "iron_bars").raw(0, 4, -1, "iron_bars").raw(1, 3, -1, "iron_bars").raw(1, 4, -1, "iron_bars").raw(0, 5, -1, "dark_oak_trapdoor[facing=north,half=bottom,open=false]").raw(0, 2, -1, "dark_oak_trapdoor[facing=north,half=top,open=false]");
        }
        // the board, a lantern on its nail, crates somebody waited on
        m.raw(-2, 3, 1, "dark_oak_trapdoor[facing=south,half=bottom,open=true]").raw(-2, 4, 1, "lantern[hanging=false]").clear(-2, 4, 1, -2, 4, 1).raw(-3, 4, 0, "lantern[hanging=true]").raw(-3, 5, 0, "chain[axis=y]").raw(-3, 6, 0, "chain[axis=y]");
        m.raw(3, 0, 2, "barrel[facing=up]").raw(4, 0, 1, "barrel[facing=south]").raw(3, 1, 2, "candle[candles=1,lit=false]").raw(-4, 0, 2, "bone_block[axis=x]").raw(0, 0, -2, "cobweb");
        for (int x = -4; x <= 5; x++) {
            for (int z = 2; z <= 5; z++) {
                if (m.luck(x, 0, z, 8) < 0.5) {
                    m.raw(x, -1, z, m.luck(x, 1, z, 8) < 0.5 ? "gravel" : "coarse_dirt");
                }
            }
        }
        return s;
    }

    // ------------------------------------------------------------------------------------------------------------- what somebody lived in
    /** The mill on the shore: a stone foot, plaster between timbers, a turning cap of shingles, four sails and one of them torn. 27 across, 33 high. */
    public static Sculpture windmill(long seed) {
        Sculpture s = new Sculpture(seed).worn(0.0, 0.35);
        Mason m = Mason.on(s, seed, Stone.GREY);
        for (int y = -5; y < 0; y++) {
            Halls.floorOf(m, 7, y);
        }
        for (int y = 0; y <= 19; y++) {
            int r = y < 7 ? 6 : y < 14 ? 5 : 4;
            for (int x = -r + 1; x < r; x++) {
                for (int z = -r + 1; z < r; z++) {
                    if (Halls.eight(x, z) < r) {
                        m.clear(x, y, z, x, y, z);
                    }
                }
            }
            for (int x = -r; x <= r; x++) {
                for (int z = -r; z <= r; z++) {
                    if (Halls.eight(x, z) != r || !Halls.ringed(x, z, r)) {
                        continue;
                    }
                    boolean corner = Math.abs(x) == r && Math.abs(z) == (r * 2 + 4) / 5 || Math.abs(z) == r && Math.abs(x) == (r * 2 + 4) / 5;
                    if (y < 6) {
                        m.b(x, y, z);
                    } else if (corner || y == 6 || y == 13 || y == 19) {
                        m.raw(x, y, z, "stripped_dark_oak_log[axis=" + (corner ? "y" : Math.abs(x) == r ? "z" : "x") + "]");
                    } else {
                        m.raw(x, y, z, m.luck(x, y, z, 2) < 0.72 ? "white_terracotta" : m.luck(x, y, z, 3) < 0.5 ? "calcite" : "smooth_sandstone");
                    }
                }
            }
        }
        Halls.collar(m, 6, 0, false);
        Halls.collar(m.in(Stone.DARK), 6, 6, true);
        // a gallery on brackets, where the miller walked round to turn the cap
        for (int x = -7; x <= 7; x++) {
            for (int z = -7; z <= 7; z++) {
                int e = Halls.eight(x, z);
                if (e > 5 && e <= 7) {
                    m.raw(x, 7, z, "spruce_slab[type=bottom]");
                    if (e == 7 && Halls.ringed(x, z, 7)) {
                        m.raw(x, 7, z, "spruce_planks").raw(x, 8, z, "spruce_fence");
                    }
                }
            }
        }
        for (int side = 0; side < 4; side++) {
            Mason f = m.at(0, 0, 0, side);
            for (int k = -1; k <= 1; k += 2) {
                f.raw(2 * k, 6, -7, "dark_oak_stairs[facing=south,half=top]").raw(2 * k, 5, -7, "dark_oak_fence");
            }
            int[][] at = {{3, 6}, {10, 5}, {16, 4}};
            for (int[] w : at) {
                if (side == 2 && w[0] < 8) {
                    continue;
                }
                f.raw(0, w[0], -w[1], "glass_pane").raw(0, w[0] + 1, -w[1], "glass_pane").raw(0, w[0] - 1, -w[1] - 1, "spruce_trapdoor[facing=north,half=top,open=false]").raw(-1, w[0], -w[1] - 1, "spruce_trapdoor[facing=north,half=bottom,open=true]").raw(1, w[0], -w[1] - 1,
                    "spruce_trapdoor[facing=north,half=bottom,open=true]").raw(-1, w[0] + 1, -w[1] - 1, "spruce_trapdoor[facing=north,half=bottom,open=true]").raw(1, w[0] + 1, -w[1] - 1, "spruce_trapdoor[facing=north,half=bottom,open=true]");
            }
        }
        // the cap: shingles in rings drawn in, a dormer to the south that carries the sails
        for (int i = 0; i < 6; i++) {
            int r = 5 - i;
            Mason tile = m.in(Stone.TIMBER);
            for (int x = -r - 1; x <= r + 1; x++) {
                for (int z = -r - 1; z <= r + 1; z++) {
                    int e = Halls.eight(x, z);
                    if (e == r || r == 0 && e == 0) {
                        m.raw(x, 20 + i, z, i == 0 ? "dark_oak_planks" : "dark_oak_planks");
                    } else if (e < r && i == 0) {
                        m.raw(x, 20, z, "spruce_planks");
                    } else if (e < r) {
                        tile.clear(x, 20 + i, z, x, 20 + i, z);
                    }
                }
            }
            roofRing(m, r, 20 + i);
        }
        m.raw(0, 26, 0, "dark_oak_fence").raw(0, 27, 0, "lightning_rod[facing=up]");
        m.rawBox(-1, 20, 4, 1, 22, 6, "dark_oak_planks").raw(-1, 23, 5, "dark_oak_stairs[facing=east,half=bottom]").raw(1, 23, 5, "dark_oak_stairs[facing=west,half=bottom]").raw(-1, 23, 6, "dark_oak_stairs[facing=east,half=bottom]").raw(1, 23, 6, "dark_oak_stairs[facing=west,half=bottom]")
            .raw(-1, 23, 4, "dark_oak_stairs[facing=east,half=bottom]").raw(1, 23, 4, "dark_oak_stairs[facing=west,half=bottom]").rawBox(0, 23, 4, 0, 23, 6, "dark_oak_planks").rawBox(0, 24, 4, 0, 24, 6, "dark_oak_slab[type=bottom]");
        // the sails: a lattice on two crossed beams, turned a little on from upright, canvas on them where the wind has left it
        m.rawBox(0, 21, 5, 0, 21, 8, "stripped_spruce_log[axis=z]").raw(0, 21, 9, "chiseled_stone_bricks").raw(0, 21, 10, "gold_block");
        int torn = (int) (4 * Grain.at(seed, 5, 1, 1));
        for (int q = 0; q < 4; q++) {
            for (int i = 1; i <= 12; i++) {
                int along = i;
                int off = (i + 1) / 4;
                if (q == torn && i > 6) {
                    continue;
                }
                sail(m, q, along, off, "stripped_spruce_log[axis=" + (q % 2 == 0 ? "y" : "x") + "]");
                if (i >= 3) {
                    for (int w = 1; w <= 3; w++) {
                        boolean bar = i % 3 == 0 || w == 3;
                        double luck = Grain.at(seed, q, i, w + 9);
                        if (bar) {
                            sail(m, q, along, off - w, "spruce_fence");
                        } else if (luck < (q == torn ? 0.3 : 0.86)) {
                            sail(m, q, along, off - w, luck < 0.25 ? "light_gray_wool" : "white_wool");
                        }
                    }
                }
            }
        }
        // the door and its steps; the millstones, the flour, the ladder up
        m.clear(-1, 0, 5, 1, 2, 7);
        for (int k = -1; k <= 1; k += 2) {
            m.rawBox(2 * k, 0, 7, 2 * k, 2, 7, "stripped_dark_oak_log[axis=y]").raw(k, 2, 6, "dark_oak_stairs[facing=" + (k > 0 ? "east" : "west") + ",half=top]").raw(3 * k, 3, 7, "dark_oak_stairs[facing=" + (k > 0 ? "west" : "east") + ",half=bottom]");
        }
        m.rawBox(-2, 3, 7, 2, 3, 7, "stripped_dark_oak_log[axis=x]").raw(-1, 4, 7, "dark_oak_slab[type=bottom]").raw(0, 4, 7, "dark_oak_slab[type=bottom]").raw(1, 4, 7, "dark_oak_slab[type=bottom]");
        for (int x = -2; x <= 2; x++) {
            m.b(x, -1, 8).st(x, -1, 9, NORTH, false);
        }
        String[] plank = {"spruce_planks", "spruce_planks", "oak_planks", "dark_oak_planks"};
        Halls.floor(m, 5, -1, "polished_andesite", "stone_bricks", "cobblestone", "polished_andesite");
        Halls.floor(m, 4, 6, plank);
        Halls.floor(m, 4, 13, plank);
        m.rawBox(0, 0, 0, 0, 20, 0, "stripped_dark_oak_log[axis=y]");
        for (int y = 0; y <= 14; y++) {
            m.raw(-3, y, -1, "ladder[facing=south]").raw(-3, y, -2, y < 14 ? "spruce_planks" : "barrel[facing=up]");
        }
        m.raw(1, 0, -1, "smooth_stone").raw(-1, 0, -1, "smooth_stone").raw(1, 0, 1, "smooth_stone").raw(-1, 0, 1, "smooth_stone").raw(1, 0, 0, "smooth_stone").raw(-1, 0, 0, "smooth_stone").raw(0, 0, 1, "smooth_stone").raw(0, 0, -1, "smooth_stone");
        m.raw(1, 1, 0, "smooth_stone_slab[type=bottom]").raw(-1, 1, 0, "smooth_stone_slab[type=bottom]").raw(0, 1, 1, "smooth_stone_slab[type=bottom]").raw(0, 1, -1, "smooth_stone_slab[type=bottom]");
        m.raw(4, 0, 1, "hay_block[axis=y]").raw(4, 1, 1, "hay_block[axis=x]").raw(4, 0, 0, "hay_block[axis=x]").raw(4, 0, -1, "barrel[facing=up]").raw(3, 0, -3, "barrel[facing=south]").raw(3, 1, -3, "lantern[hanging=false]").raw(-4, 0, 2, "composter").raw(2, 0, -4, "white_wool").raw(1, 0, -4, "white_wool").raw(1, 1, -4, "white_wool");
        m.raw(3, 7, 2, "red_wool").raw(3, 7, 1, "white_wool").raw(3, 7, -2, "spruce_fence").raw(3, 8, -2, "spruce_pressure_plate").raw(2, 7, -2, "spruce_stairs[facing=west,half=bottom]").raw(0, 7, 3, "chest[facing=north]").raw(1, 7, 3, "barrel[facing=up]").raw(1, 8, 3, "candle[candles=2,lit=false]")
            .raw(-2, 7, 3, "crafting_table").raw(0, 12, 2, "chain[axis=y]").raw(0, 11, 2, "lantern[hanging=true]").raw(2, 14, 2, "hay_block[axis=y]").raw(2, 14, 1, "barrel[facing=up]").raw(1, 14, 2, "cobweb");
        // the miller's yard: a cart without its horse, sacks, a fence that keeps nothing in
        m.raw(9, 0, 3, "barrel[facing=up]").raw(9, 0, 4, "hay_block[axis=x]").raw(10, 0, 3, "hay_block[axis=z]").raw(9, 1, 3, "hay_block[axis=x]");
        for (int i = 0; i < 7; i++) {
            if (m.luck(i, 0, 0, 9) < 0.75) {
                m.raw(-9, 0, -3 + i, "spruce_fence").raw(-9 + i, 0, 9, i > 4 ? "" : "spruce_fence");
            }
        }
        s.lost(Shape.egg(Grain.at(seed, 5, 2, 1) < 0.5 ? -4.5 : 4.5, 22.5, -4.0, 2.8, 2.6, 2.6));
        return s;
    }

    /** One place on the mill's sail {@code q}: {@code along} from the hub, {@code off} to its right as it turns. */
    private static void sail(Mason m, int q, int along, int off, String state) {
        int x = q == 0 ? off : q == 1 ? along : q == 2 ? -off : -along;
        int y = q == 0 ? along : q == 1 ? -off : q == 2 ? -along : off;
        m.raw(x, 21 + y, 9, state);
    }

    /** Stairs round a ring of the cap, their high sides inward. */
    private static void roofRing(Mason m, int r, int y) {
        for (int x = -r - 1; x <= r + 1; x++) {
            for (int z = -r - 1; z <= r + 1; z++) {
                if (Halls.eight(x, z) <= r) {
                    continue;
                }
                boolean w = Halls.eight(x + 1, z) <= r;
                boolean e = Halls.eight(x - 1, z) <= r;
                boolean n = Halls.eight(x, z + 1) <= r;
                boolean u = Halls.eight(x, z - 1) <= r;
                if (n || u || w || e) {
                    m.raw(x, y, z, "dark_oak_stairs[facing=" + (n ? "south" : u ? "north" : w ? "east" : "west") + ",half=bottom]");
                }
            }
        }
    }

    /** The chapel by the sea: a nave of pointed windows, a bell tower at its corner, its roof and most of a side gone. 15 across, 27 long, 27 high. */
    public static Sculpture chapel(long seed) {
        Sculpture s = new Sculpture(seed).worn(0.0, 0.7);
        Mason m = Mason.on(s, seed, Stone.GREY);
        Mason pale = m.in(Stone.PALE);
        m.box(-7, -5, -13, 7, -1, 11).clear(-5, 0, -11, 5, 13, 9);
        m.rim(-8, 0, -14, 8, 12, false);
        for (int x = -5; x <= 5; x++) {
            for (int z = -11; z <= 9; z++) {
                m.raw(x, -1, z, Math.abs(x) <= 1 ? (z & 1) == 0 ? "polished_diorite" : "polished_andesite" : m.luck(x, 0, z, 1) < 0.6 ? "stone_bricks" : m.luck(x, 0, z, 2) < 0.5 ? "cracked_stone_bricks" : "moss_block");
            }
        }
        m.walls(-7, 0, -13, 7, 9, 11).walls(-6, 0, -12, 6, 9, 10);
        // the long sides: five bays, a buttress between each and the next, a pointed window in every one
        for (int k = -1; k <= 1; k += 2) {
            for (int z = -13; z <= 11; z += 4) {
                m.box(8 * k, 0, z, 8 * k, 7, z).box(9 * k, 0, z, 9 * k, 4, z).st(9 * k, 5, z, k > 0 ? WEST : EAST, false).st(8 * k, 8, z, k > 0 ? WEST : EAST, false).st(10 * k, 0, z, k > 0 ? WEST : EAST, false);
                pale.b(8 * k, 6, z);
            }
            for (int z = -11; z <= 9; z += 4) {
                window(m.at(7 * k, 0, z, k > 0 ? 1 : 3));
            }
        }
        m.rim(-8, 9, -14, 8, 12, true).rim(-7, 1, -13, 7, 11, false).walls(-7, 0, -13, 7, 1, 11);
        // the gables: at the east a round window, at the west the door
        for (int z = -13; z <= 11; z += 24) {
            for (int i = 0; i <= 7; i++) {
                for (int x = -7 + i; x <= 7 - i; x++) {
                    m.b(x, 10 + i, z);
                }
                m.st(-8 + i, 10 + i, z, EAST, false).st(8 - i, 10 + i, z, WEST, false);
                pale.st(-7 + i, 9 + i, z + (z > 0 ? 1 : -1), WEST, true).st(7 - i, 9 + i, z + (z > 0 ? 1 : -1), EAST, true);
            }
            pale.b(0, 18, z).post(0, 19, z).raw(0, 20, z, "gold_block");
        }
        rose(m.at(0, 0, -13, 0));
        rose(m.at(0, 0, 11, 2));
        for (int y = 0; y <= 5; y++) {
            int w = y < 4 ? 1 : y == 4 ? 1 : 0;
            m.clear(-w, y, 10, w, y, 12);
            pale.b(-w - 1, y, 12).b(w + 1, y, 12);
        }
        pale.st(-1, 4, 11, WEST, true).st(1, 4, 11, EAST, true).st(-1, 4, 12, WEST, true).st(1, 4, 12, EAST, true).b(-1, 5, 12).b(1, 5, 12).b(0, 6, 12).st(-1, 6, 12, EAST, false).st(1, 6, 12, WEST, false).raw(0, 7, 12, "gold_block");
        for (int x = -3; x <= 3; x++) {
            m.st(x, -1, 13, NORTH, false);
        }
        // the roof: rafters, and shingles on them where they held
        for (int z = -13; z <= 11; z++) {
            for (int i = 0; i <= 7; i++) {
                if (z == -13 || z == 11) {
                    continue;
                }
                boolean rafter = Math.floorMod(z, 4) == 1;
                boolean held = m.luck(i, 0, z, 6) < 0.9;
                if (rafter) {
                    m.raw(-7 + i, 10 + i, z, i == 7 ? "stripped_dark_oak_log[axis=z]" : "dark_oak_stairs[facing=west,half=top]").raw(7 - i, 10 + i, z, i == 7 ? "stripped_dark_oak_log[axis=z]" : "dark_oak_stairs[facing=east,half=top]");
                }
                if (held) {
                    m.raw(-8 + i, 10 + i, z, "deepslate_tile_stairs[facing=east,half=bottom]").raw(8 - i, 10 + i, z, "deepslate_tile_stairs[facing=west,half=bottom]");
                }
            }
            m.raw(0, 17, z, "stripped_dark_oak_log[axis=z]").raw(0, 18, z, "deepslate_tile_slab[type=bottom]");
            if (Math.floorMod(z, 4) == 1 && z > -13 && z < 11) {
                m.rawBox(-6, 10, z, 6, 10, z, "stripped_dark_oak_log[axis=x]").raw(0, 9, z, "chain[axis=y]").raw(0, 8, z, "lantern[hanging=true]");
            }
        }
        // the pews, the altar, who it was built to
        for (int z = -5; z <= 7; z += 2) {
            for (int k = -1; k <= 1; k += 2) {
                for (int x = 2; x <= 4; x++) {
                    if (m.luck(x * k, 0, z, 7) < 0.8) {
                        m.raw(x * k, 0, z, "spruce_stairs[facing=south,half=bottom]");
                    }
                }
            }
        }
        pale.box(-3, 0, -11, 3, 0, -9);
        for (int x = -3; x <= 3; x++) {
            pale.st(x, 0, -8, NORTH, false);
        }
        pale.box(-1, 1, -10, 1, 1, -10).st(-2, 1, -10, EAST, true).st(2, 1, -10, WEST, true);
        m.raw(0, 2, -10, "decorated_pot[facing=south]").raw(-1, 2, -10, "candle[candles=4,lit=true]").raw(1, 2, -10, "candle[candles=3,lit=true]").raw(0, 1, -11, "chest[facing=south]").raw(-3, 1, -9, "lectern[facing=south]").raw(3, 1, -9, "potted_red_tulip");
        for (int z = -8; z <= 9; z++) {
            m.raw(0, 0, z, m.luck(0, 0, z, 9) < 0.85 ? "red_carpet" : "");
        }
        // the tower at the corner by the door, open at its top for the bell
        int k = Grain.at(seed, 2, 0, 0) < 0.5 ? -1 : 1;
        Mason t = m.at(8 * k, 0, 10, 0);
        t.box(-3, -5, -3, 3, -1, 3).walls(-2, 0, -2, 2, 19, 2).clear(-1, 0, -1, 1, 19, 1).rim(-3, 0, -3, 3, 3, false).rim(-3, 9, -3, 3, 3, true).rim(-3, 14, -3, 3, 3, true).rim(-3, 20, -3, 3, 3, true).walls(-2, 20, -2, 2, 20, 2);
        for (int side = 0; side < 4; side++) {
            Mason f = t.at(0, 0, 0, side);
            f.box(-3, 1, -3, -3, 13, -3).st(-3, 14, -3, SOUTH, false);
            f.clear(0, 5, -2, 0, 7, -2).raw(0, 5, -2, "iron_bars").raw(0, 6, -2, "iron_bars").st(0, 7, -3, SOUTH, true).st(0, 4, -3, SOUTH, true);
            f.clear(-1, 15, -2, 1, 18, -2).st(-1, 18, -2, WEST, true).st(1, 18, -2, EAST, true).post(-1, 15, -2).post(0, 15, -2).post(1, 15, -2);
            f.in(Stone.PALE).b(0, 19, -2);
        }
        t.raw(0, 18, 0, "chain[axis=y]").raw(0, 17, 0, "bell[attachment=ceiling,facing=north]").rawBox(-1, 19, 0, 1, 19, 0, "stripped_dark_oak_log[axis=x]");
        t.rawBox(-1, 14, -1, 1, 14, 1, "spruce_planks");
        for (int y = 0; y <= 14; y++) {
            t.raw(-1 * k, y, 1, "ladder[facing=" + (k > 0 ? "east" : "west") + "]");
        }
        t.clear(Math.min(-3 * k, -2 * k), 0, -1, Math.max(-3 * k, -2 * k), 1, -1).raw(k, 0, 1, "barrel[facing=up]").raw(0, 14, 1, "chest[facing=north]");
        for (int i = 0; i < 4; i++) {
            int r = 3 - i;
            for (int h = 0; h < 2; h++) {
                int y = 21 + i * 2 + h;
                if (h == 0) {
                    t.in(Stone.DARK).rim(-r, y, -r, r, r, false);
                }
                if (r > 0) {
                    t.in(Stone.DARK).walls(-r + 1, y, -r + 1, r - 1, y, r - 1);
                }
            }
        }
        t.b(0, 27, 0).post(0, 28, 0).raw(0, 29, 0, "gold_block");
        // the storm that took it: the far side of the nave and the roof over it
        s.lost(Shape.egg(-8 * k, 9, -5, 6.0, 9.0, 8.5), Shape.egg(-3 * k, 17, -3, 7.0, 6.5, 8.0), Shape.egg(-7 * k, 6, 8, 3.4, 4.6, 3.0), Shape.egg(9 * k, 22, 12, 2.6, 3.4, 2.4));
        Ruin.rubble(s, Stone.GREY, seed, 13, -10 * k, -4, 5.5);
        m.rawBox(-3 * k < 0 ? -4 : 2, 0, -3, -3 * k < 0 ? -2 : 4, 0, -3, "stripped_dark_oak_log[axis=x]");
        // graves behind it
        for (int i = 0; i < 4; i++) {
            int x = k * (11 + i % 2 * 3);
            int z = -10 + i / 2 * 5;
            m.raw(x, 0, z, "mossy_cobblestone_wall").raw(x, 1, z, "stone_brick_slab[type=bottom]").raw(x, -1, z + 1, "podzol[snowy=false]").raw(x, -1, z + 2, "coarse_dirt").raw(x, 0, z + 1, i == 1 ? "poppy" : i == 2 ? "azure_bluet" : "");
        }
        return s;
    }

    /** A pointed window in a wall two thick, at the origin on its outer face to the north: a sill, jambs, glass, a hood. 3 wide, 6 high. */
    private static void window(Mason m) {
        m.clear(-1, 3, 0, 1, 7, 1);
        String[] glass = {"blue_stained_glass_pane", "yellow_stained_glass_pane", "red_stained_glass_pane", "purple_stained_glass_pane"};
        for (int y = 3; y <= 7; y++) {
            for (int x = -1; x <= 1; x++) {
                if (y == 7 && x != 0) {
                    m.st(x, y, 0, x < 0 ? WEST : EAST, true).st(x, y, 1, x < 0 ? WEST : EAST, true);
                } else if (m.luck(x, y, 0, 4) < 0.7) {
                    m.raw(x, y, 0, glass[(int) (m.luck(x, y, 0, 5) * 4)]);
                }
            }
        }
        Mason pale = m.in(Stone.PALE);
        pale.st(-1, 2, -1, SOUTH, true).st(0, 2, -1, SOUTH, true).st(1, 2, -1, SOUTH, true).st(0, 8, -1, SOUTH, true).b(0, 8, 0);
    }

    /** A round window in a gable, at the origin on its outer face to the north: a ring of pale stone, petals of glass. */
    private static void rose(Mason m) {
        String[] rows = {".ppp.", "pabap", "pbgbp", "pabap", ".ppp."};
        for (int r = 0; r < 5; r++) {
            for (int c = 0; c < 5; c++) {
                char k = rows[r].charAt(c);
                if (k == 'p') {
                    m.raw(c - 2, 13 - r, 0, "chiseled_sandstone");
                } else if (k != '.') {
                    m.raw(c - 2, 13 - r, 0, k == 'g' ? "gold_block" : k == 'a' ? "red_stained_glass_pane" : "yellow_stained_glass_pane");
                }
            }
        }
        m.in(Stone.PALE).st(-1, 14, -1, SOUTH, true).st(0, 14, -1, SOUTH, true).st(1, 14, -1, SOUTH, true);
    }

    /** A cave of stores nobody was to find: a hump of rock, a frame of ship's timber in it, a curtain of sailcloth, a table for counting. 27 across, 14 high. */
    public static Sculpture cave(long seed) {
        Sculpture s = new Sculpture(seed).worn(0.3, 0.5);
        Mason m = Mason.on(s, seed, Stone.GREY);
        s.add(Stone.ROCK, Shape.join(3.0, Shape.egg(0, 0, -5, 11.5, 11.0, 10.5), Shape.egg(-7, -1, -2, 7.0, 7.6, 7.0), Shape.egg(8, -1, -7, 7.0, 8.4, 7.0), Shape.egg(3, 6, -8, 5.0, 6.6, 5.0)).rough(seed, 1.8, 4.6, null));
        // the way in and the room, dug out and shored
        m.clear(-1, 0, -1, 1, 2, 9).clear(-5, 0, -11, 5, 4, -2).clear(-4, 5, -10, 4, 5, -3);
        for (int z = -11; z <= 6; z++) {
            for (int x = -6; x <= 6; x++) {
                if (z > -2 && Math.abs(x) > 1) {
                    continue;
                }
                m.raw(x, -1, z, m.luck(x, 0, z, 1) < 0.35 ? "spruce_planks" : m.luck(x, 0, z, 2) < 0.5 ? "gravel" : "coarse_dirt");
            }
        }
        for (int z = 5; z >= -1; z -= 3) {
            m.rawBox(-2, 0, z, -2, 2, z, "stripped_dark_oak_log[axis=y]").rawBox(2, 0, z, 2, 2, z, "stripped_dark_oak_log[axis=y]").rawBox(-2, 3, z, 2, 3, z, "stripped_dark_oak_log[axis=x]");
        }
        // the frame at its mouth: a wreck's ribs, her name board, a lantern, the curtain half drawn
        for (int k = -1; k <= 1; k += 2) {
            m.rawBox(3 * k, 0, 6, 3 * k, 3, 6, "dark_oak_log[axis=y]").raw(3 * k, 4, 6, "dark_oak_stairs[facing=" + (k > 0 ? "west" : "east") + ",half=bottom]").raw(2 * k, 3, 6, "dark_oak_stairs[facing=" + (k > 0 ? "east" : "west") + ",half=top]");
            m.raw(4 * k, 0, 7, k > 0 ? "barrel[facing=up]" : "barrel[facing=south]").raw(3 * k, 3, 7, "chain[axis=y]").raw(3 * k, 2, 7, "lantern[hanging=true]");
        }
        m.rawBox(-2, 4, 6, 2, 4, 6, "spruce_planks").raw(0, 4, 7, "skeleton_wall_skull[facing=south]").rawBox(-2, 5, 6, 2, 5, 6, "dark_oak_slab[type=bottom]");
        m.raw(1, 2, 4, "red_wool").raw(1, 1, 4, "red_wool").raw(1, 0, 4, "red_wool").raw(0, 2, 4, "red_wool").raw(-1, 2, 4, "red_wool");
        // posts and beams of the room
        for (int x = -4; x <= 4; x += 8) {
            for (int z = -10; z <= -3; z += 7) {
                m.rawBox(x, 0, z, x, 4, z, "stripped_dark_oak_log[axis=y]");
            }
        }
        m.rawBox(-5, 5, -10, 5, 5, -10, "stripped_dark_oak_log[axis=x]").rawBox(-5, 5, -3, 5, 5, -3, "stripped_dark_oak_log[axis=x]").rawBox(0, 5, -9, 0, 5, -4, "stripped_dark_oak_log[axis=z]").raw(0, 4, -6, "chain[axis=y]").raw(0, 3, -6, "lantern[hanging=true]");
        // the counting table, stools, a map; bunks; what they had not sold yet
        m.raw(-1, 0, -7, "spruce_fence").raw(1, 0, -7, "spruce_fence").raw(-1, 1, -7, "spruce_slab[type=bottom]").raw(0, 0, -7, "gold_block").raw(0, 1, -7, "cartography_table").clear(0, 0, -7, 0, 1, -7).raw(0, 0, -7, "cartography_table").raw(1, 1, -7, "spruce_slab[type=bottom]")
            .raw(-1, 2, -7, "candle[candles=2,lit=true]").raw(0, 0, -5, "spruce_stairs[facing=south,half=bottom]").raw(0, 0, -9, "spruce_stairs[facing=north,half=bottom]");
        m.raw(-5, 0, -8, "white_wool").raw(-5, 0, -7, "red_wool").raw(-5, 0, -6, "red_wool").raw(-5, 2, -8, "spruce_slab[type=bottom]").raw(-5, 2, -7, "spruce_slab[type=bottom]").raw(-5, 2, -6, "spruce_slab[type=bottom]").raw(-5, 0, -5, "barrel[facing=up]").raw(-5, 1, -5, "candle[candles=1,lit=false]");
        m.raw(5, 0, -9, "chest[facing=west]").raw(5, 0, -8, "barrel[facing=west]").raw(5, 1, -8, "barrel[facing=up]").raw(5, 0, -7, "barrel[facing=up]").raw(5, 0, -6, "barrel[facing=west]").raw(5, 1, -6, "barrel[facing=west]").raw(5, 2, -6, "barrel[facing=up]").raw(4, 0, -6, "barrel[facing=up]").raw(5, 0, -5,
            "hay_block[axis=y]").raw(4, 0, -9, "decorated_pot[facing=west]").raw(5, 1, -9, "skeleton_skull[rotation=12]");
        m.raw(-3, 0, -11, "bookshelf").raw(-2, 0, -11, "bookshelf").raw(-3, 1, -11, "bookshelf").raw(-2, 1, -11, "lectern[facing=south]").clear(-2, 1, -11, -2, 1, -11).raw(-2, 1, -11, "raw_gold_block").raw(2, 0, -11, "gold_block").raw(3, 0, -11, "raw_gold_block").raw(2, 1, -11, "candle[candles=3,lit=true]");
        // the landing outside: a pulley, a sledge, tracks to the shore
        m.raw(-4, 0, 9, "spruce_slab[type=bottom]").raw(-5, 0, 9, "spruce_slab[type=bottom]").raw(-4, 0, 10, "barrel[facing=south]").raw(6, 0, 8, "campfire[lit=false,facing=south,signal_fire=false]").raw(5, 0, 10, "stripped_spruce_log[axis=x]").raw(6, 0, 10, "stripped_spruce_log[axis=x]");
        return s;
    }

    /** A house in the arms of a tree older than the towns: a deck round the trunk, one room under a shingled roof, a stair of planks up to it. 29 across, 33 high. */
    public static Sculpture treehouse(long seed) {
        Sculpture s = new Sculpture(seed).worn(0.12, 0.3);
        Mason m = Mason.on(s, seed, Stone.TIMBER);
        // the trunk, its roots, its arms
        s.add(Stone.BARK, Shape.join(1.6, Shape.rope(new double[][] {{0, -5, 0, 4.2}, {0.4, 1, 0, 3.4}, {0.2, 9, -0.4, 2.7}, {-0.2, 18, 0.2, 2.4}, {0.6, 26, 0.4, 1.7}, {1.2, 31, 0.6, 0.7}}, 5),
            Shape.rope(new double[][] {{1.0, 2.4, 1.0, 1.8}, {4.4, 0.6, 3.4, 1.4}, {7.4, -1.6, 5.4, 0.8}}, 4), Shape.rope(new double[][] {{-1.0, 2.4, 1.4, 1.8}, {-4.6, 0.8, 3.0, 1.4}, {-7.6, -1.6, 4.0, 0.8}}, 4),
            Shape.rope(new double[][] {{0.6, 2.4, -1.0, 1.8}, {2.6, 0.6, -5.0, 1.4}, {3.0, -1.6, -8.0, 0.8}}, 4), Shape.rope(new double[][] {{-0.8, 2.4, -1.0, 1.8}, {-4.4, 0.6, -4.0, 1.4}, {-6.6, -1.6, -6.2, 0.8}}, 4)));
        s.add(Stone.BARK, Shape.join(0.8, Shape.rope(new double[][] {{0, 15, 0, 1.7}, {-5.0, 19, -3.0, 1.3}, {-9.6, 22.0, -5.0, 0.8}}, 4), Shape.rope(new double[][] {{0, 17, 0, 1.6}, {4.6, 20.6, -4.0, 1.2}, {8.6, 23.6, -7.0, 0.7}}, 4),
            Shape.rope(new double[][] {{0, 20, 0, 1.5}, {-3.4, 24.0, 4.0, 1.1}, {-6.0, 26.6, 7.0, 0.6}}, 4), Shape.rope(new double[][] {{0, 21, 0, 1.4}, {5.0, 24.6, 3.0, 1.0}, {9.0, 26.4, 4.4, 0.6}}, 4)));
        // the crown: great round clouds of leaves with the sky between them
        double[][] cloud = {{-10.4, 23.4, -5.6, 5.4, 3.4, 5.0}, {9.4, 25.0, -7.8, 5.4, 3.4, 4.8}, {-6.6, 28.2, 7.4, 5.0, 3.0, 4.4}, {9.6, 27.8, 5.0, 5.2, 3.2, 4.8}, {1.0, 31.0, 0.4, 6.4, 3.6, 6.2}, {-2.0, 28.0, -5.6, 5.0, 3.0, 4.4}};
        for (int i = 0; i < cloud.length; i++) {
            double[] c = cloud[i];
            s.add(Stone.LEAVES, Shape.egg(c[0], c[1], c[2], c[3], c[4], c[5]).below(p(0, c[1] - 1.2, 0), p(0, -1, 0)).rough(seed + i, 1.5, 2.6, null));
        }
        // the deck on its struts, the rail, the house to the south of the trunk
        int d = 11;
        for (int x = -7; x <= 7; x++) {
            for (int z = -5; z <= 12; z++) {
                if (!deck(x, z)) {
                    continue;
                }
                m.raw(x, d, z, m.luck(x, 0, z, 1) < 0.62 ? "spruce_planks" : m.luck(x, 0, z, 2) < 0.6 ? "oak_planks" : "dark_oak_planks");
                boolean side = !deck(x - 1, z) || !deck(x + 1, z);
                if (side || !deck(x, z - 1) || !deck(x, z + 1)) {
                    m.raw(x, d, z, "stripped_dark_oak_log[axis=" + (side ? "z" : "x") + "]").raw(x, d + 1, z, "spruce_fence");
                    if ((x + z) % 5 == 0) {
                        m.raw(x, d + 2, z, "lantern[hanging=false]");
                    }
                }
            }
        }
        // the porch before the house stands on two long legs, braced
        for (int k = -1; k <= 1; k += 2) {
            for (int y = -4; y < d; y++) {
                m.raw(6 * k, y, 11, y < 1 ? "cobblestone" : "stripped_spruce_log[axis=y]");
            }
            m.raw(5 * k, d - 1, 11, "dark_oak_stairs[facing=" + (k > 0 ? "east" : "west") + ",half=top]").raw(6 * k, d - 1, 10, "dark_oak_stairs[facing=south,half=top]").raw(6 * k, 1, 10, "dark_oak_trapdoor[facing=north,half=top,open=false]");
            m.raw(6 * k, d - 4, 10, "chain[axis=z]").raw(6 * k, d - 4, 9, "chain[axis=z]").raw(6 * k, d - 4, 8, "chain[axis=z]").raw(6 * k, d - 4, 7, "stripped_dark_oak_log[axis=y]").raw(6 * k, d - 3, 7, "stripped_dark_oak_log[axis=y]").raw(6 * k, d - 2, 7, "stripped_dark_oak_log[axis=y]").raw(6 * k, d - 1, 7, "stripped_dark_oak_log[axis=y]");
        }
        m.raw(-3, d + 1, 10, "spruce_stairs[facing=north,half=bottom]").raw(3, d + 1, 10, "barrel[facing=up]").raw(3, d + 2, 10, "lantern[hanging=false]");
        for (int k = -1; k <= 1; k += 2) {
            for (int i = 0; i < 5; i++) {
                m.raw(k * (2 + i), d - 5 + i, 3, "stripped_dark_oak_log[axis=" + (i % 2 == 0 ? "y" : "x") + "]").raw(k * (2 + i), d - 4 + i, 3, "stripped_dark_oak_log[axis=y]");
            }
            m.raw(k * 5, d - 1, 8, "chain[axis=y]").raw(k * 5, d - 2, 8, "lantern[hanging=true]");
        }
        for (int i = 0; i < 6; i++) {
            m.raw(0, d - 6 + i, 3 + i, "stripped_dark_oak_log[axis=y]").raw(0, d - 5 + i, 3 + i, "stripped_dark_oak_log[axis=y]");
        }
        cabin(m.at(0, d + 1, 3, 0));
        // the stair: planks on pegs round the trunk, from the ground to a gap in the rail
        int[][] way = {{5, 1}, {5, 0}, {5, -1}, {5, -2}, {5, -3}, {5, -4}, {4, -4}, {4, -5}, {3, -5}, {3, -6}, {2, -6}, {1, -6}, {0, -6}, {-1, -6}, {-2, -6}, {-3, -6}, {-4, -6}, {-4, -5}, {-5, -5}, {-5, -4}, {-6, -4}, {-6, -3}, {-7, -3}};
        for (int i = 0; i < way.length; i++) {
            int x = way[i][0];
            int z = way[i][1];
            m.clear(x, i / 2 + 1, z, x, i / 2 + 3, z);
        }
        for (int i = 0; i < way.length; i++) {
            int y = i / 2;
            int x = way[i][0];
            int z = way[i][1];
            m.raw(x, y, z, "spruce_slab[type=" + (i % 2 == 0 ? "bottom" : "top") + "]");
            if (i % 2 == 0 && i > 0) {
                m.raw(x, y - 1, z, "spruce_slab[type=top]");
            }
            if (i % 4 == 1) { // a beam out of the trunk under every fourth of them
                boolean east = Math.abs(x) > Math.abs(z);
                for (int r = 1; r <= 3; r++) {
                    int bx = east ? x - r * Integer.signum(x) : x;
                    int bz = east ? z : z - r * Integer.signum(z);
                    if (java.util.Arrays.stream(way).noneMatch(w -> w[0] == bx && w[1] == bz)) {
                        m.raw(bx, y, bz, "stripped_dark_oak_log[axis=" + (east ? "x" : "z") + "]");
                    }
                }
            }
        }
        m.clear(-7, d + 1, -3, -7, d + 2, -1).clear(-6, d + 1, -1, -6, d + 2, -1).raw(-7, d, -2, "spruce_planks").raw(-7, d, -1, "spruce_planks");
        // under it: a swing, stores, a cold fire
        m.raw(-4, d - 1, 6, "chain[axis=y]").raw(-2, d - 1, 6, "chain[axis=y]");
        for (int y = 2; y < d - 1; y++) {
            m.raw(-4, y, 6, "chain[axis=y]").raw(-2, y, 6, "chain[axis=y]");
        }
        m.rawBox(-4, 1, 6, -2, 1, 6, "spruce_slab[type=top]").raw(4, 0, 8, "campfire[lit=false,facing=south,signal_fire=false]").raw(6, 0, 8, "stripped_spruce_log[axis=z]").raw(6, 0, 9, "stripped_spruce_log[axis=z]").raw(4, 0, 10, "stripped_spruce_log[axis=x]").raw(-7, 0, 1, "barrel[facing=up]").raw(-7, 0, 2, "barrel[facing=south]")
            .raw(-7, 1, 1, "decorated_pot[facing=south]");
        return s;
    }

    /** Whether (x, z) is on the deck of the house in the tree: round the trunk, and square before the house. */
    private static boolean deck(int x, int z) {
        return Halls.eight(x, z - 2) <= 7 || Math.abs(x) <= 7 && z >= 3 && z <= 12;
    }

    /** The room in the tree, 7 by 5 on its deck, its gable to the south; the trunk goes up through its back wall. */
    private static void cabin(Mason m) {
        String post = "stripped_dark_oak_log[axis=y]";
        m.clear(-3, 0, 0, 3, 4, 4);
        for (int y = 0; y <= 3; y++) {
            for (int z = -1; z <= 5; z++) {
                for (int k = -1; k <= 1; k += 2) {
                    m.raw(4 * k, y, z, z == -1 || z == 5 || z == 2 ? post : y == 0 ? "spruce_planks" : m.luck(k, y, z, 1) < 0.7 ? "oak_planks" : "spruce_planks");
                }
            }
            for (int x = -3; x <= 3; x++) {
                m.raw(x, y, 5, Math.abs(x) == 2 && y < 3 ? post : y == 0 ? "spruce_planks" : m.luck(x, y, 5, 1) < 0.7 ? "oak_planks" : "spruce_planks").raw(x, y, -1, "spruce_planks");
            }
        }
        for (int k = -1; k <= 1; k += 2) {
            for (int z = 0; z <= 4; z += 4) {
                m.raw(4 * k, 1, z == 0 ? 0 : 4, "glass_pane").raw(4 * k, 2, z == 0 ? 0 : 4, "glass_pane").raw(5 * k, 0, z == 0 ? 0 : 4, "spruce_trapdoor[facing=" + (k > 0 ? "east" : "west") + ",half=top,open=false]");
            }
        }
        m.clear(-1, 0, 5, 1, 2, 5).raw(-1, 2, 5, "dark_oak_stairs[facing=west,half=top]").raw(1, 2, 5, "dark_oak_stairs[facing=east,half=top]");
        // the gables and the steep roof
        for (int i = 0; i <= 5; i++) {
            for (int z = -2; z <= 7; z++) {
                boolean end = z == -2 || z == 7;
                String w = end ? "spruce" : "dark_oak";
                if (i < 5) {
                    m.raw(-5 + i, 3 + i, z, w + "_stairs[facing=east,half=bottom]").raw(5 - i, 3 + i, z, w + "_stairs[facing=west,half=bottom]");
                    m.raw(-4 + i, 3 + i, z, i == 4 ? w + "_planks" : w + "_stairs[facing=west,half=top]").raw(4 - i, 3 + i, z, i == 4 ? w + "_planks" : w + "_stairs[facing=east,half=top]");
                } else {
                    m.raw(0, 8, z, w + "_slab[type=bottom]");
                }
            }
            for (int x = -4 + i; x <= 4 - i && i < 4; x++) {
                m.raw(x, 4 + i, 5, x == 0 ? post : "oak_planks").raw(x, 4 + i, -1, "oak_planks");
            }
        }
        m.raw(0, 5, 5, "glass_pane").raw(0, 6, 7, "chain[axis=y]").raw(0, 5, 7, "lantern[hanging=true]");
        // who lived in it: a bed under the window, a desk with a chart, a pot of something green
        m.raw(3, 0, 0, "white_wool").raw(3, 0, 1, "red_wool").raw(3, 0, 2, "red_wool").raw(2, 0, 0, "barrel[facing=up]").raw(2, 1, 0, "candle[candles=2,lit=true]").raw(-3, 0, 0, "chest[facing=east]").raw(-3, 0, 1, "bookshelf").raw(-3, 1, 1, "decorated_pot[facing=east]").raw(-3, 0, 3, "cartography_table")
            .raw(-2, 0, 3, "spruce_stairs[facing=east,half=bottom]").raw(-3, 0, 4, "potted_red_tulip").raw(3, 0, 4, "crafting_table").raw(0, 0, 2, "red_carpet").raw(1, 0, 2, "red_carpet").raw(-1, 0, 2, "red_carpet").raw(0, 0, 3, "red_carpet").raw(0, 5, 2, "chain[axis=y]").raw(0, 4, 2, "lantern[hanging=true]");
    }

    /** The kirin: a deer's grace, a lion's tail, scales of the sea and a mane of gold flame, one foot raised on a rock among clouds. 26 across, 33 high. */
    public static Sculpture kirin(long seed) {
        Sculpture s = new Sculpture(seed).worn(0.05, 0.4);
        // the plinth: a rock with clouds curling off it
        s.add(Stone.DARK, Shape.block(0, -1.0, 0, 7.5, 3.0, 11.5, 0.2), Shape.block(0, 0.0, 0, 8.5, 0.5, 12.5, 0.0), Shape.block(0, 2.5, 0, 8.5, 0.5, 12.5, 0.0));
        for (int k = -1; k <= 1; k += 2) {
            for (int i = 0; i < 3; i++) {
                double z = -8.0 + i * 8.0;
                s.add(Stone.WHITE, Shape.rope(new double[][] {{k * 6.4, 3.4, z - 2.4, 1.1}, {k * 8.0, 4.6, z, 1.3}, {k * 6.8, 5.6, z + 1.8, 0.9}, {k * 5.8, 4.6, z + 1.2, 0.6}}, 4));
            }
        }
        // barrel, chest, haunch, the neck arched; three legs down and a foreleg up
        Shape body = Shape.join(1.8, Shape.egg(0, 14.8, -3.4, 3.4, 3.6, 5.0), Shape.egg(0, 15.6, 3.0, 3.5, 4.0, 4.2), Shape.rope(new double[][] {{0, 17.0, 4.6, 2.8}, {0, 21.0, 6.8, 2.2}, {0, 25.0, 7.4, 1.9}, {0, 27.4, 8.2, 1.8}}, 4));
        s.add(Stone.SEA, body);
        s.add(Stone.SEA, leg(-2.2, 13.8, -6.4, -2.6, 9.0, -8.4, -2.6, 3.8, -7.0), leg(2.2, 13.8, -5.8, 2.6, 9.0, -7.2, 2.6, 3.8, -5.4), leg(-2.0, 13.6, 4.6, -2.4, 8.8, 4.0, -2.4, 3.8, 4.8), leg(2.0, 13.8, 5.0, 2.4, 11.2, 9.2, 2.4, 7.4, 8.0));
        for (double[] h : new double[][] {{-2.6, 3.9, -6.6}, {2.6, 3.9, -5.0}, {-2.4, 3.9, 5.2}, {2.4, 7.2, 8.4}}) {
            s.add(Stone.GOLD, Shape.block(h[0], h[1], h[2], 1.3, 0.9, 1.5, 0.3));
        }
        // pale plates down the breast and the belly
        s.paint(Stone.PALE, Shape.join(0.0, Shape.egg(0, 13.0, 0, 2.0, 2.4, 9.0), Shape.limb(p(0, 15.0, 8.2), 1.7, p(0, 24.4, 10.6), 1.4)));
        // the head: a long muzzle, a beard, ears, one branching horn swept back
        s.add(Stone.SEA, Shape.join(0.8, Shape.block(0, 28.2, 9.0, 2.0, 2.0, 2.2, 0.8), Shape.block(0, 27.4, 12.2, 1.5, 1.4, 2.4, 0.6), Shape.limb(p(-1.6, 29.8, 9.0), 0.8, p(-3.6, 31.4, 7.4), 0.4), Shape.limb(p(1.6, 29.8, 9.0), 0.8, p(3.6, 31.4, 7.4), 0.4)));
        s.add(Stone.EMBER, Shape.block(-1.8, 28.6, 10.4, 0.6, 0.5, 0.6, 0.0), Shape.block(1.8, 28.6, 10.4, 0.6, 0.5, 0.6, 0.0));
        s.add(Stone.BONE, Shape.rope(new double[][] {{0, 30.0, 10.0, 0.9}, {0, 33.0, 8.4, 0.8}, {0, 36.4, 4.6, 0.5}}, 4), Shape.limb(p(0, 33.0, 8.4), 0.7, p(0, 35.8, 9.4), 0.4));
        s.add(Stone.GOLD, Shape.rope(new double[][] {{0, 25.8, 13.4, 0.9}, {0, 23.6, 13.4, 0.8}, {0, 22.0, 12.2, 0.45}}, 4));
        s.add(Stone.GOLD, Shape.rope(new double[][] {{1.3, 27.8, 14.0, 0.5}, {3.6, 28.6, 14.6, 0.45}, {5.4, 27.4, 12.6, 0.4}}, 4).both());
        // the mane, flame after flame down the neck to the withers; the tail another
        List<Shape> mane = new ArrayList<>();
        double[][] at = {{30.0, 7.4}, {27.6, 6.0}, {25.0, 5.4}, {22.4, 4.8}, {20.0, 3.0}, {18.8, 0.6}};
        for (int i = 0; i < at.length; i++) {
            for (int k = -1; k <= 1; k++) {
                mane.add(Shape.rope(new double[][] {{k * 0.9, at[i][0], at[i][1], 1.3}, {k * 1.9, at[i][0] + 0.9, at[i][1] - 3.0, 1.0}, {k * 2.6, at[i][0] + 2.9 - Math.abs(k) * 0.9, at[i][1] - 5.0 - i % 2, 0.4}}, 3));
            }
        }
        s.add(Stone.GOLD, Shape.join(0.3, mane.toArray(new Shape[0])));
        s.add(Stone.GOLD, Shape.join(0.5, Shape.rope(new double[][] {{0, 16.4, -7.6, 1.2}, {0, 18.6, -11.0, 1.3}, {0, 23.0, -12.4, 1.6}, {0, 27.4, -10.6, 0.5}}, 4), Shape.rope(new double[][] {{0, 19.6, -11.6, 1.2}, {-1.6, 23.0, -14.4, 1.1}, {-2.0, 25.6, -15.4, 0.4}}, 3),
            Shape.rope(new double[][] {{0, 18.6, -11.4, 1.2}, {1.6, 20.6, -14.6, 1.1}, {2.0, 22.8, -16.4, 0.4}}, 3)));
        s.set(0, 0, 14, "minecraft:decorated_pot[facing=south]").set(-1, 0, 14, "minecraft:candle[candles=3,lit=true]").set(1, 0, 14, "minecraft:candle[candles=2,lit=true]");
        return s;
    }

    private static Shape leg(double... q) {
        return Shape.join(0.6, Shape.limb(p(q[0], q[1], q[2]), 2.1, p(q[3], q[4], q[5]), 1.15), Shape.limb(p(q[3], q[4], q[5]), 1.15, p(q[6], q[7], q[8]), 0.95));
    }
}
