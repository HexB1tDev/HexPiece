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

/**
 * The old world's buildings (pure), laid block by block: each at the origin, the ground's top block on y -1, its front to the south, whole
 * as its builders left it and then broken by the years (Sculpture.lost).
 */
public final class Halls {
    private Halls() {
    }

    /** The laughing sun, 11 by 11: g gold, y the rays, d the dark of eyes and mouth, w teeth. */
    private static final String[] SUN = {
        "y...yyy...y",
        ".y.ggggg.y.",
        "..ggggggg..",
        ".ggdgggdgg.",
        "ygdgdgdgdgy",
        "ygggggggggy",
        "ygdddddddgy",
        ".gdwwwwwdg.",
        "..gdwwwdg..",
        ".y.gdddg.y.",
        "y...yyy...y"};

    /** {@link #SUN} upright on the wall at z, its middle at (x, y). */
    static void sun(Mason m, int x, int y, int z) {
        for (int r = 0; r < 11; r++) {
            for (int c = 0; c < 11; c++) {
                char k = SUN[r].charAt(c);
                String b = k == 'g' ? "gold_block" : k == 'y' ? "yellow_glazed_terracotta" : k == 'd' ? "polished_blackstone" : k == 'w' ? "smooth_quartz" : "";
                if (k == 'y') {
                    b = "raw_gold_block";
                }
                if (!b.isEmpty()) {
                    m.raw(x + c - 5, y + 5 - r, z, b);
                }
            }
        }
    }

    /** A bowl of coals on a turned stone foot, long cold. */
    static void brazier(Mason m, int x, int y, int z, boolean lit) {
        m.b(x, y, z).post(x, y + 1, z);
        for (int k = 0; k < 4; k++) {
            int dx = k == 1 ? 1 : k == 3 ? -1 : 0;
            int dz = k == 0 ? -1 : k == 2 ? 1 : 0;
            m.st(x + dx, y + 2, z + dz, k + 2, true);
        }
        m.raw(x, y + 2, z, "polished_blackstone").raw(x, y + 3, z, lit ? "lantern[hanging=false]" : "campfire[lit=false,facing=south,signal_fire=false]");
    }

    // ------------------------------------------------------------------------------------------------------------- the sun's temple
    /** The temple of the laughing sun: a hall inside a ring of columns, a roof of green bronze, a corner of it all come down. 31 by 39, 24 high. */
    public static Sculpture temple(long seed) {
        Sculpture s = new Sculpture(seed).worn(0.0, 0.4);
        Mason m = Mason.on(s, seed, Stone.MARBLE);
        Mason g = m.in(Stone.GREY);
        Mason roof = m.in(Stone.BRONZE);
        m.clear(-15, 0, -19, 15, 22, 19);
        // the foot: three steps all round on a bed of rough stone
        g.box(-15, -5, -19, 15, -1, 19);
        for (int i = 0; i < 3; i++) {
            m.rim(-15 + i, i, -19 + i, 15 - i, 19 - i, false);
            g.box(-14 + i, i, -18 + i, 14 - i, i, 18 - i);
        }
        for (int x = -12; x <= 12; x++) {
            for (int z = -16; z <= 16; z++) {
                boolean edge = Math.abs(x) >= 11 || Math.abs(z) >= 15;
                boolean line = (x + 12) % 4 == 2 || (z + 16) % 4 == 2;
                if (edge) {
                    m.b(x, 2, z);
                } else if (line) {
                    m.in(Stone.PALE).b(x, 2, z);
                } else {
                    m.raw(x, 2, z, (x + z & 1) == 0 ? "polished_andesite" : "polished_diorite");
                }
            }
        }
        // the ring of columns, six by eight
        for (int i = -10; i <= 10; i += 4) {
            for (int k = -14; k <= 14; k += 4) {
                if (Math.abs(i) == 10 || Math.abs(k) == 14) {
                    m.column(i, 3, k, 9, "quartz_pillar[axis=y]", true);
                }
            }
        }
        // what they carry: a beam, a painted band between its blocks, a cornice
        m.walls(-10, 12, -14, 10, 12, 14).walls(-10, 13, -14, 10, 13, 14).walls(-10, 14, -14, 10, 14, 14);
        m.rim(-11, 12, -15, 11, 15, true);
        for (int side = 0; side < 4; side++) {
            Mason f = m.at(0, 0, 0, side);
            int half = side % 2 == 0 ? 10 : 14;
            int out = side % 2 == 0 ? 14 : 10;
            for (int x = -half; x <= half; x++) {
                if (Math.floorMod(x + half, 4) == 0) {
                    f.raw(x, 13, -out, "chiseled_quartz_block").st(x, 13, -out - 1, SOUTH, false);
                } else if (Math.floorMod(x + half, 4) == 2) {
                    f.raw(x, 13, -out, "chiseled_sandstone");
                } else {
                    f.raw(x, 13, -out, "waxed_oxidized_cut_copper");
                }
            }
        }
        m.rim(-11, 14, -15, 11, 15, true).rim(-12, 15, -16, 12, 16, true);
        // the roof, a half step a block, its ribs over the columns
        for (int z = -17; z <= 17; z++) {
            for (int x = -13; x <= 13; x++) {
                int d = 13 - Math.abs(x);
                int y = 15 + d / 2;
                boolean end = Math.abs(z) >= 16;
                boolean rib = Math.floorMod(z + 14, 4) == 0;
                Mason r = end ? m : roof;
                if (d % 2 == 0) {
                    r.sl(x, y, z, false);
                    if (d > 1 && (end || rib)) {
                        r.st(x, y - 1, z, x < 0 ? EAST : WEST, true);
                    }
                } else {
                    r.b(x, y, z);
                }
                if (rib && !end && d % 2 == 0 && d > 0) {
                    r.b(x, y, z);
                }
            }
            roof.b(0, 21, z);
            if (Math.floorMod(z, 2) == 0) {
                m.post(0, 22, z);
            } else {
                m.sl(0, 22, z, false);
            }
        }
        // the gables, a sun on the front one
        for (int k = -1; k <= 1; k += 2) {
            for (int x = -11; x <= 11; x++) {
                for (int y = 15; y < 15 + (13 - Math.abs(x)) / 2; y++) {
                    m.b(x, y, 14 * k);
                    if (y > 15 && Math.abs(x) < 9) {
                        m.in(Stone.PALE).b(x, y, 14 * k);
                    }
                }
            }
            m.at(0, 0, 0, k > 0 ? 0 : 2).raw(0, 17, 15, "gold_block").raw(0, 18, 15, "raw_gold_block").raw(0, 16, 15, "raw_gold_block").raw(-1, 17, 15, "raw_gold_block").raw(1, 17, 15, "raw_gold_block")
                .raw(-1, 18, 15, "gold_block").raw(1, 18, 15, "gold_block").raw(-1, 16, 15, "gold_block").raw(1, 16, 15, "gold_block").raw(-2, 17, 15, "yellow_glazed_terracotta").raw(2, 17, 15, "yellow_glazed_terracotta");
            m.st(-13, 16, 17 * k, EAST, false).post(-13, 17, 17 * k).st(13, 16, 17 * k, WEST, false).post(13, 17, 17 * k);
            m.b(0, 22, 17 * k).post(0, 23, 17 * k).raw(0, 24, 17 * k, "gold_block");
        }
        // the ceiling's beams, one over every pair of columns
        for (int z = -10; z <= 10; z += 4) {
            m.rawBox(-9, 13, z, 9, 13, z, "stripped_dark_oak_log[axis=x]");
            m.raw(-9, 12, z, "dark_oak_trapdoor[facing=east,half=top,open=true]").raw(9, 12, z, "dark_oak_trapdoor[facing=west,half=top,open=true]");
        }
        // the hall within
        m.walls(-6, 3, -10, 6, 12, 8);
        m.rim(-7, 3, -11, 7, 9, false).rim(-7, 12, -11, 7, 9, true);
        for (int z = -10; z <= 8; z += 3) {
            for (int k = -1; k <= 1; k += 2) {
                m.box(7 * k, 4, z, 7 * k, 11, z);
                if (z < 8) {
                    m.in(Stone.PALE).box(6 * k, 6, z + 1, 6 * k, 9, z + 2);
                    m.raw(6 * k, 10, z + 1, "waxed_oxidized_cut_copper").raw(6 * k, 10, z + 2, "waxed_oxidized_cut_copper");
                    m.st(5 * k, 3, z + 1, k > 0 ? EAST : WEST, true).st(5 * k, 3, z + 2, k > 0 ? EAST : WEST, true);
                }
            }
        }
        for (int x = -6; x <= 6; x += 3) {
            m.box(x, 4, -11, x, 11, -11);
        }
        // the door, its jambs and its lintel
        m.clear(-2, 3, 8, 2, 9, 9);
        for (int k = -1; k <= 1; k += 2) {
            m.box(3 * k, 3, 9, 3 * k, 10, 9).st(2 * k, 9, 8, k > 0 ? EAST : WEST, true).st(2 * k, 9, 9, k > 0 ? EAST : WEST, true).box(5 * k, 4, 9, 5 * k, 11, 9);
        }
        m.box(-3, 10, 9, 3, 10, 9).raw(0, 10, 9, "gold_block").st(-4, 11, 9, EAST, true).st(4, 11, 9, WEST, true).box(-3, 11, 9, 3, 11, 9);
        for (int x = -3; x <= 3; x++) {
            m.st(x, 11, 10, NORTH, true);
        }
        // the way to the altar: a runner of red, benches, coals, the god himself on the far wall
        for (int z = -5; z <= 14; z++) {
            m.raw(0, 2, z, "red_terracotta").raw(-1, 2, z, "red_terracotta").raw(1, 2, z, "red_terracotta");
            m.in(Stone.PALE).b(-2, 2, z).b(2, 2, z);
        }
        sun(m, 0, 8, -9);
        m.in(Stone.DARK).box(-5, 3, -9, 5, 3, -6);
        for (int x = -5; x <= 5; x++) {
            m.in(Stone.PALE).st(x, 3, -5, NORTH, false);
        }
        m.in(Stone.PALE).b(-1, 4, -7).b(0, 4, -7).b(1, 4, -7).st(-2, 4, -7, EAST, true).st(2, 4, -7, WEST, true);
        m.raw(0, 5, -7, "decorated_pot[facing=south]").raw(-1, 5, -7, "candle[candles=3,lit=true]").raw(1, 5, -7, "candle[candles=2,lit=true]").raw(0, 4, -8, "chest[facing=south]").raw(-5, 4, -8, "candle[candles=4,lit=true]").raw(5, 4, -8, "candle[candles=4,lit=true]");
        brazier(m.in(Stone.PALE), -4, 3, -2, false);
        brazier(m.in(Stone.PALE), 4, 3, -2, true);
        for (int z = 1; z <= 5; z += 2) {
            for (int k = -1; k <= 1; k += 2) {
                m.raw(3 * k, 3, z, "spruce_stairs[facing=south,half=bottom]").raw(4 * k, 3, z, "spruce_stairs[facing=south,half=bottom]");
            }
        }
        brazier(m, -5, 3, 12, false);
        brazier(m, 5, 3, 12, false);
        // the years: one corner of it down, its columns in drums on the ground, a hole over the altar for the light
        int k = Grain.at(seed, 1, 1, 0) < 0.5 ? -1 : 1;
        s.lost(Shape.egg(k * 13, 16, 12, 9.0, 11.5, 9.0), Shape.egg(k * 13, 19, 4, 6.5, 6.0, 7.0), Shape.egg(k * -3, 21, -6, 4.2, 5.0, 4.6), Shape.egg(k * -14, 12, -17, 5.0, 8.0, 4.5));
        for (int i = 0; i < 3; i++) {
            int z = 6 + i * 5;
            m.rawBox(k * 17, 0, z, k * (20 + i), 0, z, "quartz_pillar[axis=x]").st(k * (21 + i), 0, z, k > 0 ? WEST : EAST, false).b(k * 16, 0, z);
        }
        Ruin.rubble(s, Stone.MARBLE, seed, 9, k * 17, 12, 6);
        Ruin.rubble(s, Stone.BRONZE, seed + 3, 5, k * 15, 6, 5);
        return s;
    }

    // ------------------------------------------------------------------------------------------------------------- the altar in the trees
    /** A head with open jaws at the foot of a stair, its neck running up beside it. */
    private static void serpentHead(Mason m, int x, int z) {
        Mason g = m.in(Stone.DARK);
        g.box(x - 1, 0, z, x + 1, 0, z + 3).box(x - 1, 1, z, x + 1, 1, z + 1);
        g.st(x - 1, 1, z + 2, NORTH, false).st(x, 1, z + 2, NORTH, false).st(x + 1, 1, z + 2, NORTH, false);
        g.st(x - 1, 0, z + 4, NORTH, false).st(x, 0, z + 4, NORTH, false).st(x + 1, 0, z + 4, NORTH, false);
        // the upper jaw over the open mouth, the brow, the eyes
        g.box(x - 1, 2, z - 1, x + 1, 3, z + 1);
        g.st(x - 1, 2, z + 2, NORTH, true).st(x, 2, z + 2, NORTH, true).st(x + 1, 2, z + 2, NORTH, true);
        g.st(x - 1, 3, z + 2, NORTH, false).b(x, 3, z + 2).st(x + 1, 3, z + 2, NORTH, false).sl(x, 3, z + 3, false);
        g.st(x - 1, 4, z, EAST, false).b(x, 4, z).st(x + 1, 4, z, WEST, false).st(x, 5, z, SOUTH, false).st(x, 4, z + 1, NORTH, false);
        m.raw(x - 1, 3, z + 1, "gold_block").raw(x + 1, 3, z + 1, "gold_block");
        m.raw(x - 1, 1, z + 3, "smooth_quartz_slab[type=bottom]").raw(x + 1, 1, z + 3, "smooth_quartz_slab[type=bottom]");
        for (int k = -1; k <= 1; k += 2) {
            g.st(x + 2 * k, 2, z, k > 0 ? WEST : EAST, true).st(x + 2 * k, 3, z, k > 0 ? WEST : EAST, false).st(x + 2 * k, 3, z - 1, k > 0 ? WEST : EAST, false);
        }
    }

    /** The altar in the trees: four walls of steps, a stair between two serpents, the house of the sun on top. 31 across, 24 high. */
    public static Sculpture steps(long seed) {
        Sculpture s = new Sculpture(seed).worn(0.0, 0.85);
        Mason m = Mason.on(s, seed, Stone.GREY);
        Mason dark = m.in(Stone.DARK);
        Mason pale = m.in(Stone.PALE);
        m.box(-16, -5, -16, 16, -1, 16);
        for (int i = 0; i < 4; i++) {
            int r = 15 - 3 * i;
            int y = 3 * i;
            m.box(-r + 1, y, -r + 1, r - 1, y + 2, r - 1);
            // a step out at the foot, panels sunk between the posts, a ledge over them
            m.rim(-r, y, -r, r, r, false);
            m.rim(-r, y + 2, -r, r, r, true);
            for (int side = 0; side < 4; side++) {
                Mason f = m.at(0, 0, 0, side);
                Mason fd = dark.at(0, 0, 0, side);
                for (int x = -r + 1; x <= r - 1; x++) {
                    int a = Math.floorMod(x + r - 1, 4);
                    if (a == 0 || x == r - 1) {
                        f.b(x, y, -r).b(x, y + 1, -r).b(x, y + 2, -r);
                    } else if (a == 2) {
                        f.raw(x, y + 1, -r + 1, i % 2 == 0 ? "chiseled_stone_bricks" : "chiseled_deepslate");
                    } else {
                        fd.b(x, y + 1, -r + 1);
                        if (f.luck(x, y, -r, 4) < 0.3) {
                            f.raw(x, y + 1, -r + 1, "red_terracotta");
                        }
                    }
                }
                for (int x = -r; x <= r; x += r * 2) {
                    f.b(x, y, -r).post(x, y + 1, -r).b(x, y + 2, -r);
                }
                // the walk on it, its edge raised here and there
                for (int x = -r + 1; x < r; x += 2) {
                    if (i < 3 && f.luck(x, y, r, 5) < 0.5) {
                        f.sl(x, y + 3, -r, false);
                    }
                }
            }
        }
        // the great stair, one step a block, a wall down either side of it to a serpent's head
        for (int y = 0; y < 12; y++) {
            int z = 18 - y;
            for (int x = -3; x <= 3; x++) {
                m.box(x, 0, z - 1, x, y, z - 1);
                pale.st(x, y, z, NORTH, false);
                if (y > 0) {
                    m.box(x, 0, z, x, y - 1, z);
                }
            }
            for (int k = -1; k <= 1; k += 2) {
                dark.box(4 * k, 0, z, 4 * k, y, z).st(4 * k, y + 1, z, NORTH, false);
                if (y % 3 == 1) {
                    m.box(5 * k, 0, z, 5 * k, y, z).st(5 * k, y + 1, z, k > 0 ? WEST : EAST, false);
                }
            }
        }
        serpentHead(m, -4, 19);
        serpentHead(m, 4, 19);
        for (int x = -3; x <= 3; x++) {
            for (int z = 19; z <= 24; z++) {
                if (m.luck(x, 0, z, 6) < 0.8) {
                    pale.b(x, -1, z);
                }
            }
        }
        // the house on top
        m.box(-5, 11, -5, 5, 11, 5);
        for (int x = -4; x <= 4; x++) {
            for (int z = -4; z <= 6; z++) {
                m.raw(x, 11, z, Math.abs(x) + Math.abs(z) == 3 ? "gold_block" : (x + z & 1) == 0 ? "polished_andesite" : "smooth_stone");
            }
        }
        m.clear(-5, 12, -5, 5, 22, 6);
        m.walls(-4, 12, -4, 4, 16, 2);
        m.rim(-5, 12, -5, 5, 3, false).rim(-5, 16, -5, 5, 3, true);
        for (int[] c : new int[][] {{-4, -4}, {4, -4}, {-4, 2}, {4, 2}}) {
            dark.box(c[0], 12, c[1], c[0], 16, c[1]);
            dark.b(c[0] + Integer.signum(c[0]), 12, c[1]).b(c[0] + Integer.signum(c[0]), 13, c[1]).st(c[0] + Integer.signum(c[0]), 14, c[1], c[0] > 0 ? WEST : EAST, false);
        }
        for (int k = -1; k <= 1; k += 2) {
            dark.b(4 * k, 14, -2).b(4 * k, 14, 0);
            m.raw(4 * k, 14, -1, "chiseled_stone_bricks").clear(4 * k, 14, -1, 4 * k, 14, -1).raw(4 * k, 14, -1, "iron_bars");
            pale.box(2 * k, 12, 3, 2 * k, 14, 3).st(k, 14, 2, k > 0 ? EAST : WEST, true).st(k, 14, 3, k > 0 ? EAST : WEST, true);
        }
        m.clear(-1, 12, 2, 1, 13, 3).clear(0, 14, 2, 0, 14, 3);
        pale.box(-2, 15, 3, 2, 15, 3).raw(0, 15, 3, "gold_block");
        // its roof, two courses drawn in, and the crest on it
        m.box(-4, 17, -4, 4, 17, 2).rim(-5, 17, -5, 5, 3, false);
        m.rim(-4, 18, -4, 4, 2, false).box(-3, 18, -3, 3, 18, 1);
        dark.box(-3, 19, -1, 3, 19, 0);
        for (int x = -3; x <= 3; x++) {
            int h = 3 - Math.abs(x) / 2;
            for (int y = 20; y < 20 + h; y++) {
                if ((x + y & 1) == 0) {
                    m.raw(x, y, -1, "chiseled_stone_bricks");
                } else {
                    m.post(x, y, -1);
                }
            }
            m.sl(x, 20 + h, -1, false);
        }
        m.raw(0, 21, 0, "gold_block").raw(0, 20, 0, "raw_gold_block").raw(-1, 21, 0, "raw_gold_block").raw(1, 21, 0, "raw_gold_block").raw(0, 22, 0, "raw_gold_block");
        // within: the slab, the bowl, what was left to the sun
        dark.box(-1, 12, -2, 1, 12, -2).st(-2, 12, -2, EAST, true).st(2, 12, -2, WEST, true);
        m.raw(0, 13, -2, "decorated_pot[facing=south]").raw(-1, 13, -2, "candle[candles=3,lit=true]").raw(1, 13, -2, "candle[candles=4,lit=true]").raw(0, 12, -3, "chest[facing=south]").raw(-3, 12, -3, "skeleton_skull[rotation=14]").raw(3, 12, -3, "decorated_pot[facing=south]")
            .raw(-3, 12, 1, "decorated_pot[facing=east]").raw(0, 16, -1, "chain[axis=y]").raw(0, 15, -1, "lantern[hanging=true]");
        brazier(m, -5, 12, 5, false);
        brazier(m, 5, 12, 5, true);
        // the forest's share
        s.lost(Shape.egg(16, 3, -13, 6.5, 6.0, 6.5), Shape.egg(-17, 1, 6, 4.0, 4.0, 5.0), Shape.egg(-9, 12, -10, 4.0, 3.5, 4.0), Shape.egg(5.5, 18, -4.5, 3.0, 2.8, 3.0));
        Ruin.rubble(s, Stone.GREY, seed, 12, 17, -14, 6);
        Ruin.rubble(s, Stone.GREY, seed + 2, 6, -18, 7, 4);
        return s;
    }

    // ------------------------------------------------------------------------------------------------------------- the lookout
    /** The distance of a place from an eight-sided tower's middle, its sides' corners cut: at most r in it. */
    static int eight(int x, int z) {
        int a = Math.abs(x);
        int b = Math.abs(z);
        return Math.max(Math.max(a, b), (a + b) * 5 / 7 + ((a + b) * 5 % 7 > 0 ? 1 : 0));
    }

    /** One course of an eight-sided wall {@code r} out, its blocks where nothing further out is the tower's. */
    static void course(Mason m, int r, int y) {
        for (int x = -r; x <= r; x++) {
            for (int z = -r; z <= r; z++) {
                if (eight(x, z) <= r && (eight(x - 1, z) > r || eight(x + 1, z) > r || eight(x, z - 1) > r || eight(x, z + 1) > r || eight(x - 1, z - 1) > r || eight(x + 1, z + 1) > r || eight(x - 1, z + 1) > r || eight(x + 1, z - 1) > r)) {
                    m.b(x, y, z);
                }
            }
        }
    }

    /** Stairs round an eight-sided wall of radius {@code r}, one out from it: a foot, or a cornice upside down. */
    static void collar(Mason m, int r, int y, boolean top) {
        for (int x = -r - 1; x <= r + 1; x++) {
            for (int z = -r - 1; z <= r + 1; z++) {
                if (eight(x, z) <= r) {
                    continue;
                }
                boolean w = eight(x + 1, z) <= r;
                boolean e = eight(x - 1, z) <= r;
                boolean n = eight(x, z + 1) <= r;
                boolean u = eight(x, z - 1) <= r;
                if (n || u || w || e) {
                    m.st(x, y, z, n ? SOUTH : u ? NORTH : w ? EAST : WEST, top);
                }
            }
        }
    }

    static void floor(Mason m, int r, int y, String... of) {
        for (int x = -r; x <= r; x++) {
            for (int z = -r; z <= r; z++) {
                if (eight(x, z) <= r) {
                    m.raw(x, y, z, of[(int) (m.luck(x, y, z, 12) * of.length)]);
                }
            }
        }
    }

    /** The lookout: eight-sided, buttressed, three floors furnished as its watch left them, its crown half fallen. 15 across, 27 high. */
    public static Sculpture tower(long seed) {
        Sculpture s = new Sculpture(seed).worn(0.0, 0.6);
        Mason m = Mason.on(s, seed, Stone.GREY);
        Mason dark = m.in(Stone.DARK);
        int r = 6;
        for (int y = -5; y < 0; y++) {
            for (int q = r + 1; q >= 0; q--) {
                course(m, q, y);
            }
        }
        for (int y = 0; y <= 21; y++) {
            for (int x = -r + 1; x < r; x++) {
                for (int z = -r + 1; z < r; z++) {
                    if (eight(x, z) < r) {
                        m.clear(x, y, z, x, y, z);
                    }
                }
            }
            course(y % 7 == 6 ? dark : m, r, y);
        }
        collar(m, r, 0, false);
        for (int f = 1; f <= 3; f++) {
            collar(dark, r, 7 * f - 1, true);
        }
        // four buttresses, drawn in as they rise
        for (int side = 0; side < 4; side++) {
            Mason f = m.at(0, 0, 0, side);
            for (int k = -1; k <= 1; k += 2) {
                f.box(3 * k, -3, -8, 3 * k, 5, -8).box(3 * k, -3, -7, 3 * k, 12, -7).st(3 * k, 6, -8, SOUTH, false).st(3 * k, 13, -7, SOUTH, false).st(3 * k, 0, -9, SOUTH, false);
                f.raw(3 * k, 3, -8, "chiseled_stone_bricks");
            }
            // the slits, a hood over each, a sill under it
            for (int l = 0; l < 3; l++) {
                int y = 7 * l + 2;
                if (side == 2 && l == 0) {
                    continue;
                }
                f.clear(0, y, -6, 0, y + 1, -6).raw(0, y, -6, "iron_bars").raw(0, y + 1, -6, "iron_bars");
                f.st(0, y - 1, -7, SOUTH, true).st(-1, y + 2, -7, EAST, true).st(1, y + 2, -7, WEST, true).sl(0, y + 2, -7, true);
                f.raw(-1, y, -7, "spruce_trapdoor[facing=north,half=bottom,open=true]").raw(1, y, -7, "spruce_trapdoor[facing=north,half=bottom,open=true]").raw(-1, y + 1, -7, "spruce_trapdoor[facing=north,half=bottom,open=true]").raw(1, y + 1, -7,
                    "spruce_trapdoor[facing=north,half=bottom,open=true]");
            }
        }
        // the door, an arch of dark stone, steps up to it
        m.clear(-1, 0, 6, 1, 2, 7);
        for (int k = -1; k <= 1; k += 2) {
            dark.box(2 * k, 0, 7, 2 * k, 2, 7).st(k, 2, 6, k > 0 ? EAST : WEST, true).st(k, 2, 7, k > 0 ? EAST : WEST, true).st(2 * k, 3, 7, k > 0 ? WEST : EAST, false);
        }
        dark.box(-1, 3, 7, 1, 3, 7).raw(0, 3, 7, "chiseled_deepslate").st(-1, 4, 7, EAST, false).b(0, 4, 7).st(1, 4, 7, WEST, false);
        m.box(-1, 3, 6, 1, 4, 6);
        for (int x = -2; x <= 2; x++) {
            m.st(x, -1, 9, NORTH, false).b(x, -1, 8);
        }
        m.raw(-2, 0, 8, "lantern[hanging=false]").raw(3, 0, 8, "barrel[facing=up]").raw(4, 0, 8, "barrel[facing=south]").raw(4, 1, 8, "barrel[facing=up]");
        // the floors and the stair that winds up along the walls
        floor(m, 5, -1, "polished_andesite", "stone_bricks", "cobblestone", "polished_andesite");
        for (int f = 1; f <= 3; f++) {
            floor(m, 5, 7 * f - 1, "spruce_planks", "spruce_planks", "dark_oak_planks", "oak_planks");
            for (int x = -4; x <= 4; x += 4) {
                m.rawBox(x, 7 * f - 2, -4, x, 7 * f - 2, 4, "stripped_dark_oak_log[axis=z]");
            }
        }
        for (int f = 0; f < 3; f++) {
            Mason q = m.at(0, 7 * f, 0, f);
            for (int i = 0; i < 7; i++) {
                int x = -3 + i;
                q.raw(x, i, -4, "spruce_stairs[facing=east,half=bottom]");
                if (i > 0) {
                    q.raw(x, i - 1, -4, "spruce_stairs[facing=west,half=top]");
                }
                q.clear(x, i + 1, -4, x, Math.max(i + 3, i == 6 ? 8 : 6), -4);
                if (i > 0 && i < 6) {
                    q.raw(x, i + 1, -3, "spruce_fence");
                }
            }
            q.raw(3, 6, -4, "spruce_stairs[facing=east,half=bottom]").clear(-3, 6, -4, 2, 8, -4);
        }
        // below: stores; over them: the watch's beds and table; over those: the maps
        m.raw(4, 0, 0, "barrel[facing=up]").raw(4, 1, 0, "barrel[facing=west]").raw(4, 0, 1, "barrel[facing=up]").raw(3, 0, 3, "hay_block[axis=y]").raw(2, 0, 4, "hay_block[axis=x]").raw(3, 1, 3, "hay_block[axis=x]").raw(-4, 0, 1, "crafting_table").raw(-4, 0, 2, "cauldron")
            .raw(-3, 0, 3, "decorated_pot[facing=east]").raw(0, 4, 0, "chain[axis=y]").raw(0, 3, 0, "lantern[hanging=true]");
        m.raw(-3, 7, 0, "spruce_fence").raw(-3, 8, 0, "spruce_pressure_plate").raw(-3, 7, 1, "spruce_stairs[facing=south,half=bottom]").raw(-3, 7, -1, "spruce_stairs[facing=north,half=bottom]").raw(3, 7, 4, "red_wool").raw(2, 7, 4, "white_wool").raw(-1, 7, 4, "red_wool").raw(-2, 7, 4, "white_wool")
            .raw(0, 7, 4, "barrel[facing=up]").raw(0, 8, 4, "lantern[hanging=false]").raw(-4, 7, 2, "decorated_pot[facing=east]");
        m.raw(-3, 14, -1, "cartography_table").raw(-3, 14, 0, "lectern[facing=east]").raw(-3, 14, 2, "bookshelf").raw(-3, 15, 2, "bookshelf").raw(-3, 14, 3, "bookshelf").raw(0, 14, 4, "chest[facing=north]").raw(2, 14, 4, "decorated_pot[facing=north]").raw(0, 19, 0, "chain[axis=y]").raw(0, 18, 0,
            "lantern[hanging=true]").raw(1, 14, 0, "red_carpet").raw(0, 14, 0, "red_carpet").raw(-1, 14, 0, "red_carpet").raw(0, 14, 1, "red_carpet").raw(1, 14, 1, "red_carpet").raw(-1, 14, 1, "red_carpet");
        // the crown: a walk on corbels, teeth, the fire in the middle
        for (int x = -8; x <= 8; x++) {
            for (int z = -8; z <= 8; z++) {
                if (eight(x, z) == 7 || eight(x, z) == 8 && Math.max(Math.abs(x), Math.abs(z)) <= 7) {
                    m.b(x, 21, z);
                }
            }
        }
        collar(dark, r + 1, 20, true);
        for (int x = -7; x <= 7; x++) {
            for (int z = -7; z <= 7; z++) {
                if (eight(x, z) == 7 && (eight(x - 1, z) > 7 || eight(x + 1, z) > 7 || eight(x, z - 1) > 7 || eight(x, z + 1) > 7)) {
                    m.b(x, 22, z);
                    if ((x + z & 1) == 0) {
                        m.b(x, 23, z).sl(x, 24, z, false);
                    }
                }
            }
        }
        dark.b(0, 21, 0).b(0, 22, 0).raw(0, 23, 0, "campfire[lit=false,facing=south,signal_fire=false]");
        for (int k = 0; k < 4; k++) {
            dark.at(0, 0, 0, k).st(0, 22, -1, SOUTH, true);
        }
        m.raw(-3, 21, 3, "barrel[facing=up]");
        double a = Grain.at(seed, 8, 0, 0) * Math.PI * 2;
        s.lost(Shape.egg(Math.sin(a) * 8, 23.5, Math.cos(a) * 8, 7.0, 8.0, 7.0), Shape.egg(Math.sin(a + 2.6) * 7.4, 9, Math.cos(a + 2.6) * 7.4, 1.9, 2.4, 1.9));
        Ruin.rubble(s, Stone.GREY, seed, 14, Math.sin(a) * 12, Math.cos(a) * 12, 4.5);
        return s;
    }

    // ------------------------------------------------------------------------------------------------------------- the dragon's gate
    /** One of the gate's towers at its own origin, 9 by 9, its roofs turned up at the corners. */
    private static void pylon(Mason m) {
        Mason dark = m.in(Stone.DARK);
        Mason tile = m.in(Stone.SEA);
        m.box(-4, -5, -4, 4, -1, 4);
        m.rim(-5, 0, -5, 5, 5, false).box(-4, 0, -4, 4, 0, 4).rim(-4, 1, -4, 4, 4, false).box(-3, 1, -3, 3, 13, 3);
        for (int side = 0; side < 4; side++) {
            Mason f = m.at(0, 0, 0, side);
            Mason fd = dark.at(0, 0, 0, side);
            // posts at the corners and a sunk panel between them, a niche with a light in it, the band over that
            for (int y = 2; y <= 12; y++) {
                f.b(-4, y, -4);
            }
            f.st(-3, 2, -4, SOUTH, false).st(3, 2, -4, SOUTH, false);
            for (int x = -2; x <= 2; x++) {
                fd.box(x, 3, -3, x, 6, -3);
                f.st(x, 2, -4, SOUTH, false).st(x, 7, -4, SOUTH, true);
            }
            f.st(-3, 7, -4, SOUTH, true).st(3, 7, -4, SOUTH, true);
            f.raw(-1, 4, -3, "chiseled_stone_bricks").raw(1, 4, -3, "chiseled_stone_bricks").raw(0, 5, -3, "chiseled_deepslate");
            f.clear(0, 9, -3, 0, 10, -3).raw(0, 9, -3, "lantern[hanging=false]").st(0, 8, -4, SOUTH, true).st(-1, 11, -4, EAST, true).sl(0, 11, -4, true).st(1, 11, -4, WEST, true).post(-1, 9, -4).post(1, 9, -4).post(-1, 10, -4).post(1, 10, -4);
            f.raw(-3, 8, -4, "waxed_oxidized_cut_copper").raw(3, 8, -4, "waxed_oxidized_cut_copper");
        }
        // two roofs one over the other
        for (int k = 0; k < 2; k++) {
            int y = 13 + 5 * k;
            int r = 6 - k;
            dark.rim(-r + 1, y, -r + 1, r - 1, r - 1, true).box(-r + 2, y, -r + 2, r - 2, y, r - 2);
            tile.rim(-r, y + 1, -r, r, r, false).rim(-r + 1, y + 2, -r + 1, r - 1, r - 1, false).box(-r + 1, y + 1, -r + 1, r - 1, y + 1, r - 1).box(-r + 2, y + 2, -r + 2, r - 2, y + 2, r - 2);
            for (int side = 0; side < 4; side++) {
                Mason f = tile.at(0, 0, 0, side);
                f.b(-r, y + 1, -r).st(-r - 1, y + 2, -r, EAST, false).st(-r, y + 2, -r - 1, SOUTH, false).sl(-r - 1, y + 1, -r, true).sl(-r, y + 1, -r - 1, true).post(-r, y + 2, -r);
                m.at(0, 0, 0, side).raw(-r, y, -r, "chain[axis=y]").raw(-r, y - 1, -r, "lantern[hanging=true]");
            }
            if (k == 0) {
                m.walls(-3, y + 3, -3, 3, y + 4, 3);
                for (int side = 0; side < 4; side++) {
                    Mason f = m.at(0, 0, 0, side);
                    f.raw(-1, y + 3, -3, "iron_bars").raw(1, y + 3, -3, "iron_bars").raw(0, y + 3, -3, "chiseled_stone_bricks").raw(-1, y + 4, -3, "iron_bars").raw(1, y + 4, -3, "iron_bars");
                }
            }
        }
        tile.rim(-3, 21, -3, 3, 3, false).box(-2, 21, -2, 2, 21, 2).rim(-2, 22, -2, 2, 2, false).box(-1, 22, -1, 1, 22, 1).rim(-1, 23, -1, 1, 1, false).b(0, 23, 0).post(0, 24, 0);
        m.raw(0, 25, 0, "gold_block").raw(0, 26, 0, "lightning_rod[facing=up]");
    }

    /** The dragon's gate: two towers roofed twice, the arch between them, the dragon's head over it. 41 across, 32 high. */
    public static Sculpture gate(long seed) {
        Sculpture s = new Sculpture(seed).worn(0.0, 0.55);
        Mason m = Mason.on(s, seed, Stone.GREY);
        Mason dark = m.in(Stone.DARK);
        Mason tile = m.in(Stone.SEA);
        m.clear(-7, 0, -3, 7, 10, 3);
        pylon(m.at(-13, 0, 0, 0));
        pylon(m.at(13, 0, 0, 0));
        // the arch: its piers, its stones, the wall it carries
        for (int x = -8; x <= 8; x++) {
            for (int y = 0; y <= 17; y++) {
                double d = Math.hypot(x, y < 8 ? 0 : y - 8);
                int a = Math.abs(x);
                boolean open = y < 8 ? a < 6 : d < 6.2;
                if (open) {
                    continue;
                }
                boolean ring = y < 8 ? a == 6 : d < 7.4;
                for (int z = -2; z <= 2; z++) {
                    if (Math.abs(z) < 2 || ring) {
                        (ring ? m.in(Stone.PALE) : m).b(x, y, z);
                    }
                }
            }
        }
        for (int k = -1; k <= 1; k += 2) {
            for (int x = -8; x <= 8; x++) {
                m.st(x, 17, 2 * k, k > 0 ? NORTH : SOUTH, true);
                tile.st(x, 18, 3 * k, k > 0 ? NORTH : SOUTH, false).b(x, 18, 2 * k).st(x, 19, 2 * k, k > 0 ? NORTH : SOUTH, false).b(x, 19, k).st(x, 20, k, k > 0 ? NORTH : SOUTH, false);
                if ((x & 3) == 0) {
                    m.raw(x, 17, 3 * k, "stripped_dark_oak_log[axis=z]");
                }
            }
            for (int q = -1; q <= 1; q += 2) {
                m.in(Stone.PALE).st(7 * q, 0, 2 * k, q > 0 ? WEST : EAST, false).st(6 * q, 7, 3 * k, k > 0 ? NORTH : SOUTH, true).sl(6 * q, 8, 3 * k, false);
                dark.raw(5 * q, 8, 2 * k, "chain[axis=y]").raw(5 * q, 7, 2 * k, "lantern[hanging=true]");
            }
            dark.b(0, 14, 2 * k).b(0, 15, 2 * k).raw(0, 14, 3 * k, "gold_block");
        }
        for (int x = -8; x <= 8; x++) {
            m.box(x, 18, -1, x, 19, 1);
            tile.b(x, 20, 0).sl(x, 21, 0, false);
        }
        // the road under it
        for (int z = -13; z <= 13; z++) {
            for (int x = -6; x <= 6; x++) {
                if (Math.abs(x) == 6) {
                    dark.b(x, -1, z);
                } else if (m.luck(x, 0, z, 3) < 1.15 - 0.045 * Math.abs(z)) {
                    ((x & 3) == 2 ? m.in(Stone.PALE) : m).b(x, -1, z);
                }
            }
            if (Math.floorMod(z, 5) == 0 && Math.abs(z) > 5) {
                m.b(-7, 0, z).post(-7, 1, z).b(7, 0, z).post(7, 1, z).raw(z > 0 ? 7 : -7, 2, z, "lantern[hanging=false]");
            }
        }
        // the dragon over the arch, before the years came
        s.set(Idols.dragonHead(seed, Stone.BRONZE).sized(0.85), Turn.to(0, 23.0, 0.5));
        int way = Grain.at(seed, 5, 0, 0) < 0.5 ? -1 : 1;
        s.lost(Shape.egg(way * 17, 21, 3, 7.5, 9.5, 7.0), Shape.egg(way * 17.5, 9, 6, 3.4, 4.2, 3.4), Shape.egg(way * -6.5, 21, 0, 2.6, 3.4, 5.0));
        Ruin.rubble(s, Stone.GREY, seed, 12, way * 20, 9, 5);
        Ruin.rubble(s, Stone.SEA, seed + 1, 7, way * 18, 11, 6);
        return s;
    }

    // ------------------------------------------------------------------------------------------------------------- the light that went out
    /** The old light: a white and red tower on black rock, its keeper's house at its foot, its lamp broken. 25 across, 39 high. */
    public static Sculpture lighthouse(long seed) {
        Sculpture s = new Sculpture(seed).worn(0.0, 0.3);
        Mason m = Mason.on(s, seed, Stone.MARBLE);
        Mason dark = m.in(Stone.DARK);
        Mason grey = m.in(Stone.GREY);
        s.add(Stone.ROCK.dry(), Shape.join(1.5, Shape.egg(0, -2.0, 0, 10, 3.4, 10), Shape.egg(9, -2.0, 2, 8, 3.0, 7), Shape.egg(-6, -2.0, 6, 5, 3.0, 5)).rough(seed, 0.8, 3.0, null));
        int[] radius = new int[34];
        for (int y = 0; y < 34; y++) {
            radius[y] = y < 3 ? 6 : y < 14 ? 5 : 4;
        }
        for (int y = 0; y <= 27; y++) {
            int r = radius[y];
            for (int x = -r + 1; x < r; x++) {
                for (int z = -r + 1; z < r; z++) {
                    if (eight(x, z) < r) {
                        m.clear(x, y, z, x, y, z);
                    }
                }
            }
            boolean red = y >= 3 && (y - 3) / 4 % 2 == 1;
            if (y < 3) {
                course(grey, r, y);
                course(grey, r - 1, y);
            } else if (!red) {
                course(m, r, y);
            } else {
                for (int x = -r; x <= r; x++) {
                    for (int z = -r; z <= r; z++) {
                        if (eight(x, z) == r && ringed(x, z, r)) {
                            m.raw(x, y, z, m.luck(x, y, z, 2) < 0.7 ? "red_terracotta" : m.luck(x, y, z, 3) < 0.6 ? "red_concrete" : "terracotta");
                        }
                    }
                }
            }
        }
        collar(grey, 6, 0, false);
        collar(grey, 5, 3, false);
        collar(m, 4, 14, false);
        for (int side = 0; side < 4; side++) {
            Mason f = m.at(0, 0, 0, side);
            for (int l = 0; l < 3; l++) {
                int y = 7 + 7 * l;
                int z = -radius[y];
                f.raw(0, y, z, "glass_pane").raw(0, y + 1, z, "glass_pane").sl(0, y + 2, z - 1, true).st(0, y - 1, z - 1, SOUTH, true).raw(-1, y, z - 1, "dark_oak_trapdoor[facing=north,half=bottom,open=true]").raw(1, y, z - 1,
                    "dark_oak_trapdoor[facing=north,half=bottom,open=true]").raw(-1, y + 1, z - 1, "dark_oak_trapdoor[facing=north,half=bottom,open=true]").raw(1, y + 1, z - 1, "dark_oak_trapdoor[facing=north,half=bottom,open=true]");
            }
        }
        // the stair within, a slab at a time round the wall
        int[][] way = {{0, -3}, {1, -3}, {2, -2}, {3, -1}, {3, 0}, {3, 1}, {2, 2}, {1, 3}, {0, 3}, {-1, 3}, {-2, 2}, {-3, 1}, {-3, 0}, {-3, -1}, {-2, -2}, {-1, -3}};
        for (int i = 0; i < 56; i++) {
            int[] at = way[(i + 9) % way.length];
            int y = i / 2;
            if (y <= 27) {
                m.raw(at[0], y, at[1], "spruce_slab[type=" + (i % 2 == 0 ? "bottom" : "top") + "]");
                int ax = Integer.signum(at[0]) * Math.max(0, Math.abs(at[0]) - 1);
                int az = Integer.signum(at[1]) * Math.max(0, Math.abs(at[1]) - 1);
                if (i % 4 == 0) {
                    m.raw(ax, y, az, "spruce_fence");
                }
            }
        }
        for (int y = 0; y <= 27; y++) {
            m.raw(0, y, 0, "stripped_dark_oak_log[axis=y]");
        }
        // the gallery and the lamp room
        for (int x = -6; x <= 6; x++) {
            for (int z = -6; z <= 6; z++) {
                int e = eight(x, z);
                if (e <= 6 && !(e <= 3 && z <= -1 && Math.abs(x) <= 2)) {
                    dark.b(x, 28, z);
                }
                if (e == 6 && ringed(x, z, 6)) {
                    m.raw(x, 29, z, "iron_bars");
                }
            }
        }
        collar(dark, 4, 27, true);
        collar(dark, 5, 27, true);
        for (int y = 29; y <= 32; y++) {
            for (int x = -3; x <= 3; x++) {
                for (int z = -3; z <= 3; z++) {
                    if (eight(x, z) == 3 && ringed(x, z, 3)) {
                        boolean post = Math.abs(x) == Math.abs(z) || y == 29;
                        if (post) {
                            dark.b(x, y, z);
                        } else if (m.luck(x, y, z, 7) < 0.6) {
                            m.raw(x, y, z, "glass");
                        }
                    }
                }
            }
        }
        m.clear(-1, 29, 3, 1, 31, 3).raw(0, 29, 0, "polished_blackstone").raw(0, 30, 0, "redstone_lamp[lit=false]").raw(0, 31, 0, "redstone_lamp[lit=false]").raw(0, 32, 0, "chain[axis=y]");
        Mason cap = m.in(Stone.BRONZE);
        collar(cap, 3, 33, false);
        floorOf(cap, 3, 33);
        collar(cap, 2, 34, false);
        floorOf(cap, 2, 34);
        cap.rim(-1, 35, -1, 1, 1, false).b(0, 35, 0).post(0, 36, 0).raw(0, 37, 0, "lightning_rod[facing=up]");
        // the door
        m.clear(0, 0, 5, 0, 1, 6).clear(0, 0, 4, 0, 1, 4);
        grey.box(-1, 0, 7, -1, 1, 7).box(1, 0, 7, 1, 1, 7).st(-1, 2, 7, EAST, false).raw(0, 2, 7, "chiseled_stone_bricks").st(1, 2, 7, WEST, false).st(0, -1, 8, NORTH, false).st(-1, -1, 8, NORTH, false).st(1, -1, 8, NORTH, false);
        // the keeper's house: timber and plaster on a stone foot
        house(m.at(12, 0, 3, 0));
        double a = 0.6 + Grain.at(seed, 8, 0, 0) * 1.6;
        s.lost(Shape.egg(-Math.sin(a) * 4.5, 34.5, -Math.cos(a) * 4.5, 4.6, 5.5, 4.6), Shape.egg(-Math.sin(a) * 6.2, 17, -Math.cos(a) * 6.2, 2.4, 3.6, 2.4), Shape.egg(16, 8.5, 6, 3.4, 3.4, 3.6));
        Ruin.rubble(s, Stone.MARBLE, seed, 8, -Math.sin(a) * 9, -Math.cos(a) * 9, 3.5);
        return s;
    }

    /** Whether a place of radius r is on the eight-sided ring's outside. */
    static boolean ringed(int x, int z, int r) {
        return eight(x - 1, z) > r || eight(x + 1, z) > r || eight(x, z - 1) > r || eight(x, z + 1) > r || eight(x - 1, z - 1) > r || eight(x + 1, z + 1) > r || eight(x - 1, z + 1) > r || eight(x + 1, z - 1) > r;
    }

    static void floorOf(Mason m, int r, int y) {
        for (int x = -r; x <= r; x++) {
            for (int z = -r; z <= r; z++) {
                if (eight(x, z) <= r) {
                    m.b(x, y, z);
                }
            }
        }
    }

    /** A keeper's house, 9 by 9, its gable to the south: a stone foot, plaster between timbers, a steep roof, a chimney, one room. */
    private static void house(Mason m) {
        Mason grey = m.in(Stone.GREY);
        String post = "stripped_dark_oak_log[axis=y]";
        grey.box(-4, -4, -4, 4, -1, 4);
        m.clear(-3, 0, -3, 3, 8, 3);
        for (int x = -3; x <= 3; x++) {
            for (int z = -3; z <= 3; z++) {
                m.raw(x, -1, z, m.luck(x, 0, z, 1) < 0.7 ? "spruce_planks" : "dark_oak_planks");
            }
        }
        grey.walls(-4, 0, -4, 4, 0, 4);
        for (int side = 0; side < 4; side++) {
            Mason f = m.at(0, 0, 0, side);
            for (int x = -4; x <= 3; x++) {
                boolean timber = x == -4 || x == 0 && side != 0;
                for (int y = 1; y <= 3; y++) {
                    f.raw(x, y, -4, timber ? post : m.luck(x, y, side, 4) < 0.75 ? "white_terracotta" : "calcite");
                }
                f.raw(x, 4, -4, "stripped_dark_oak_log[axis=x]");
            }
            for (int x = -2; x <= 2; x += 4) {
                if (side == 0 && x > 0 || side == 2 && x < 0) { // the hearth's corner, the door
                    continue;
                }
                f.raw(x, 2, -4, "glass_pane").raw(x, 1, -5, "spruce_trapdoor[facing=north,half=top,open=false]").raw(x - 1, 2, -5, "spruce_trapdoor[facing=north,half=bottom,open=true]").raw(x + 1, 2, -5, "spruce_trapdoor[facing=north,half=bottom,open=true]");
            }
            f.raw(-4, 0, -4, "cobblestone");
        }
        // the gables and the roof over them
        for (int k = -1; k <= 1; k += 2) {
            for (int x = -3; x <= 3; x++) {
                for (int y = 5; y <= 8 - Math.abs(x); y++) {
                    m.raw(x, y, 4 * k, x == 0 ? post : "white_terracotta");
                }
            }
            m.raw(0, 6, 4 * k, "glass_pane").raw(0, 5, 5 * k, "spruce_trapdoor[facing=" + (k > 0 ? "south" : "north") + ",half=top,open=false]");
        }
        for (int z = -5; z <= 5; z++) {
            for (int i = 0; i <= 5; i++) {
                int x = 5 - i;
                boolean end = Math.abs(z) == 5;
                String w = end ? "dark_oak" : "spruce";
                if (x > 0) {
                    m.raw(x, 3 + i, z, w + "_stairs[facing=west,half=bottom]").raw(-x, 3 + i, z, w + "_stairs[facing=east,half=bottom]");
                    if (end || i > 0) {
                        m.raw(x - 1, 3 + i, z, w + "_stairs[facing=east,half=top]").raw(-x + 1, 3 + i, z, w + "_stairs[facing=west,half=top]");
                    }
                } else {
                    m.raw(0, 8, z, w + "_planks").raw(0, 9, z, w + "_slab[type=bottom]");
                }
            }
        }
        // the door under its little roof
        m.clear(2, 0, 4, 2, 1, 4).raw(1, 0, 4, post).raw(3, 0, 4, post).raw(1, 1, 4, post).raw(3, 1, 4, post).raw(1, 2, 4, post).raw(3, 2, 4, post).raw(2, 2, 4, "stripped_dark_oak_log[axis=x]");
        m.raw(1, 2, 5, "spruce_trapdoor[facing=south,half=top,open=false]").raw(2, 2, 5, "spruce_trapdoor[facing=south,half=top,open=false]").raw(3, 2, 5, "spruce_trapdoor[facing=south,half=top,open=false]");
        grey.st(2, -1, 5, NORTH, false).st(1, -1, 5, NORTH, false).st(3, -1, 5, NORTH, false);
        m.raw(0, 0, 5, "barrel[facing=up]").raw(-1, 0, 5, "decorated_pot[facing=south]");
        // the chimney and the hearth
        grey.box(5, -1, -1, 5, 4, 1).box(5, 5, 0, 5, 9, 0).st(5, 5, -1, SOUTH, false).st(5, 5, 1, NORTH, false).st(6, 0, -1, WEST, false).st(6, 0, 0, WEST, false).st(6, 0, 1, WEST, false).rim(4, 10, -1, 6, 1, true).b(5, 10, 0).post(5, 11, 0).box(4, 0, -1, 4, 3, 1);
        m.raw(4, 0, 0, "campfire[lit=false,facing=west,signal_fire=false]").raw(4, 1, 0, "iron_bars");
        // what the keeper left
        m.raw(-3, 0, -3, "white_wool").raw(-3, 0, -2, "red_wool").raw(-3, 0, -1, "red_wool").raw(-2, 0, -3, "barrel[facing=up]").raw(-2, 1, -3, "lantern[hanging=false]").raw(0, 0, -3, "bookshelf").raw(1, 0, -3, "bookshelf").raw(0, 1, -3, "decorated_pot[facing=south]").raw(2, 0, -3, "crafting_table")
            .raw(-2, 0, 2, "spruce_fence").raw(-2, 1, 2, "spruce_pressure_plate").raw(-3, 0, 2, "spruce_stairs[facing=west,half=bottom]").raw(-1, 0, 2, "spruce_stairs[facing=east,half=bottom]").raw(-3, 0, 1, "chest[facing=east]").raw(0, 0, 0, "red_carpet").raw(1, 0, 0, "red_carpet").raw(0, 0, 1, "red_carpet")
            .raw(1, 0, 1, "red_carpet").raw(0, 4, 0, "stripped_dark_oak_log[axis=x]").rawBox(-3, 4, 0, 3, 4, 0, "stripped_dark_oak_log[axis=x]").raw(0, 3, 0, "lantern[hanging=true]");
    }

    // ------------------------------------------------------------------------------------------------------------- the kings' way
    /** A lion sitting up, its mane of old bronze: 5 wide, 9 high, its chest at the origin. */
    static void lion(Mason m) {
        Mason mane = m.in(Stone.BRONZE);
        // haunches, back, tail
        m.box(-2, 0, -4, 2, 1, -2).box(-1, 2, -4, 1, 2, -2).st(-2, 2, -3, EAST, false).st(2, 2, -3, WEST, false).st(-2, 2, -2, EAST, false).st(2, 2, -2, WEST, false).st(-1, 2, -5, SOUTH, false).st(0, 2, -5, SOUTH, false).st(1, 2, -5, SOUTH, false);
        m.box(-1, 3, -3, 1, 3, -1).st(0, 4, -3, SOUTH, false).st(-1, 4, -2, SOUTH, false).st(0, 4, -2, SOUTH, false).st(1, 4, -2, SOUTH, false).box(-1, 0, -1, 1, 5, -1);
        m.st(-2, 0, -1, NORTH, false).st(2, 0, -1, NORTH, false).post(2, 0, -5).st(2, 0, -6, NORTH, false);
        // chest and forelegs, paws
        m.box(-1, 1, 0, 1, 4, 0).box(-1, 0, 1, -1, 3, 1).box(1, 0, 1, 1, 3, 1).st(-1, 0, 2, NORTH, false).st(1, 0, 2, NORTH, false).st(-1, 4, 1, NORTH, false).st(0, 3, 1, NORTH, true).st(0, 4, 1, NORTH, false).st(1, 4, 1, NORTH, false);
        // the mane, then the face in it
        mane.box(-2, 5, -1, 2, 8, 0).st(-2, 4, 0, EAST, true).st(2, 4, 0, WEST, true).st(-2, 9, 0, EAST, false).b(-1, 9, 0).b(0, 9, 0).b(1, 9, 0).st(2, 9, 0, WEST, false).st(-2, 9, -1, EAST, false).b(-1, 9, -1).b(0, 9, -1).b(1, 9, -1).st(2, 9, -1, WEST, false);
        mane.st(-1, 6, -2, SOUTH, false).st(0, 6, -2, SOUTH, false).st(1, 6, -2, SOUTH, false).st(-2, 5, 1, NORTH, true).st(2, 5, 1, NORTH, true).b(-2, 6, 1).b(2, 6, 1).b(-2, 7, 1).b(2, 7, 1).st(-2, 8, 1, NORTH, false).st(2, 8, 1, NORTH, false).st(0, 10, -1, SOUTH, false).st(0, 10, 0, NORTH, false);
        m.box(-1, 5, 1, 1, 8, 1).raw(-1, 7, 1, "polished_blackstone").raw(1, 7, 1, "polished_blackstone").st(-1, 8, 2, NORTH, false).st(1, 8, 2, NORTH, false).sl(0, 9, 1, false);
        m.b(0, 6, 2).st(0, 7, 2, NORTH, false).st(-1, 6, 2, NORTH, false).st(1, 6, 2, NORTH, false).raw(0, 5, 2, "polished_blackstone_slab[type=top]").sl(0, 6, 3, false);
    }

    /** The kings' way: a paved road between arches on columns, a dry fountain halfway, lions where it began. 25 across, 45 long. */
    public static Sculpture avenue(long seed) {
        Sculpture s = new Sculpture(seed).worn(0.0, 0.5);
        Mason m = Mason.on(s, seed, Stone.PALE);
        Mason grey = m.in(Stone.GREY);
        for (int z = -20; z <= 24; z++) {
            for (int x = -5; x <= 5; x++) {
                int a = Math.abs(x);
                double old = m.luck(x, 0, z, 1) + (a > 3 ? 0.1 : 0.0) + Math.max(0, Math.abs(z - 2) - 16) * 0.06;
                if (old > 0.93) {
                    continue;
                }
                if (a == 5) {
                    grey.b(x, -1, z);
                } else if (Math.floorMod(z, 6) == 0 || a == 0 && Math.floorMod(z, 6) == 3) {
                    m.b(x, -1, z);
                } else {
                    m.raw(x, -1, z, (Math.floorMod(z, 6) - 3) * (Math.floorMod(z, 6) - 3) + x * x < 5 ? "polished_andesite" : m.luck(x, 1, z, 2) < 0.7 ? "stone_bricks" : "cracked_stone_bricks");
                }
            }
        }
        boolean[][] up = new boolean[2][7];
        for (int k = 0; k < 2; k++) {
            int x = k == 0 ? -7 : 7;
            for (int i = 0; i < 7; i++) {
                int z = -18 + 6 * i;
                double luck = Grain.at(seed, i, k, 0);
                up[k][i] = luck < 0.62;
                grey.box(x - 1, -3, z - 1, x + 1, -1, z + 1).rim(x - 2, 0, z - 2, x + 2, z + 2, false).box(x - 1, 0, z - 1, x + 1, 0, z + 1);
                if (up[k][i]) {
                    m.column(x, 1, z, 8, "cut_sandstone", true);
                    m.b(x, 9, z).raw(x, 10, z, "chiseled_sandstone").b(x, 11, z);
                    m.st(x - 1, 11, z, EAST, true).st(x + 1, 11, z, WEST, true).sl(x, 12, z, false).sl(x - 1, 12, z, false).sl(x + 1, 12, z, false);
                } else {
                    int h = 1 + (int) (5 * Grain.at(seed, i, k, 1));
                    m.column(x, 1, z, h, "cut_sandstone", false);
                    int out = k == 0 ? -1 : 1;
                    if (h < 5) {
                        int from = x + out * 3;
                        m.rawBox(Math.min(from, from + out * 4), 0, z + 1, Math.max(from, from + out * 4), 0, z + 1, "cut_sandstone").st(from + out * 5, 0, z + 1, k == 0 ? EAST : WEST, false).st(from + out * 5, 0, z, SOUTH, false).st(from + out * 5, 0, z + 2, NORTH, false);
                    }
                }
            }
            // the arches where two neighbours stand
            for (int i = 0; i < 6; i++) {
                if (!up[k][i] || !up[k][i + 1]) {
                    continue;
                }
                int z = -18 + 6 * i;
                m.st(x, 9, z + 1, NORTH, true).b(x, 10, z + 1).st(x, 10, z + 2, NORTH, true).raw(x, 10, z + 3, "chiseled_sandstone").st(x, 10, z + 4, SOUTH, true).b(x, 10, z + 5).st(x, 9, z + 5, SOUTH, true);
                for (int q = 1; q <= 5; q++) {
                    m.b(x, 11, z + q).st(x - 1, 11, z + q, EAST, true).st(x + 1, 11, z + q, WEST, true).sl(x, 12, z + q, false).sl(x - 1, 12, z + q, false).sl(x + 1, 12, z + q, false);
                }
            }
        }
        // the fountain, dry but for the rain
        for (int x = -3; x <= 3; x++) {
            for (int z = 0; z <= 6; z++) {
                int e = eight(x, z - 3);
                if (e == 3 && ringed(x, z - 3, 3)) {
                    m.b(x, -1, z).b(x, 0, z).sl(x, 1, z, false);
                } else if (e < 3) {
                    m.raw(x, -1, z, "prismarine_bricks").raw(x, 0, z, m.luck(x, 0, z, 5) < 0.6 ? "water" : "moss_block");
                }
            }
        }
        m.b(0, 0, 3).raw(0, 1, 3, "chiseled_sandstone").post(0, 2, 3).b(0, 3, 3).st(-1, 3, 3, EAST, true).st(1, 3, 3, WEST, true).st(0, 3, 2, SOUTH, true).st(0, 3, 4, NORTH, true).raw(0, 4, 3, "gold_block");
        for (int k = -1; k <= 1; k += 2) {
            grey.box(7 * k - 2, -3, 22, 7 * k + 2, 0, 27).rim(7 * k - 3, 0, 21, 7 * k + 3, 28, false).rim(7 * k - 2, 1, 22, 7 * k + 2, 27, false).box(7 * k - 1, 1, 23, 7 * k + 1, 1, 26);
            lion(m.at(7 * k, 2, 24, 0));
            m.raw(3 * k, 0, 19, "stone_brick_stairs[facing=south,half=bottom]").raw(4 * k, 0, 19, "stone_brick_stairs[facing=south,half=bottom]");
        }
        Ruin.rubble(s, Stone.PALE, seed, 8, 11, -6, 6);
        return s;
    }

    // ------------------------------------------------------------------------------------------------------------- the black stone
    /** Signs of the first people, three by three: each stroke a lit block of the black stone. */
    private static final int[] SIGNS = {0b111100111, 0b101111010, 0b010111101, 0b111001111, 0b110010011, 0b101010111, 0b011110011, 0b111010010};

    /** The black stone in its sunken court: a cube no tool marks, cut with words, four steps down among pillars. 27 across, 15 high. */
    public static Sculpture glyph(long seed) {
        Sculpture s = new Sculpture(seed).worn(0.0, 0.6);
        Mason m = Mason.on(s, seed, Stone.GREY);
        Mason dark = m.in(Stone.DARK);
        Mason pale = m.in(Stone.PALE);
        m.box(-13, -6, -13, 13, -1, 13).clear(-12, 0, -12, 12, 10, 12);
        for (int i = 0; i < 4; i++) {
            int r = 11 - i;
            m.clear(-r, -1 - i, -r, r, -1 - i, r).rim(-r, -1 - i, -r, r, r, false);
        }
        for (int x = -7; x <= 7; x++) {
            for (int z = -7; z <= 7; z++) {
                int a = Math.max(Math.abs(x), Math.abs(z));
                if (a == 6 || a == 7 && (x + z & 1) == 0) {
                    dark.b(x, -5, z);
                } else if (a == 5) {
                    m.raw(x, -5, z, (x + z & 1) == 0 ? "polished_andesite" : "stone_bricks");
                }
            }
        }
        // water round its foot, bridges of flat stones over it, the plinth
        for (int x = -4; x <= 4; x++) {
            for (int z = -4; z <= 4; z++) {
                m.raw(x, -6, z, "prismarine_bricks").raw(x, -5, z, Math.abs(x) <= 3 && Math.abs(z) <= 3 ? "polished_deepslate" : "water");
            }
        }
        for (int side = 0; side < 4; side++) {
            m.at(0, 0, 0, side).raw(0, -5, -4, "polished_deepslate").raw(-1, -5, -4, "deepslate_tiles").raw(1, -5, -4, "deepslate_tiles");
        }
        dark.rim(-3, -4, -3, 3, 3, false).box(-2, -4, -2, 2, -4, 2);
        m.rawBox(-3, -3, -3, 3, 3, 3, "obsidian");
        // its words: two rows of two signs on every side
        for (int side = 0; side < 4; side++) {
            Mason f = m.at(0, 0, 0, side);
            for (int q = 0; q < 4; q++) {
                int sign = SIGNS[(int) (Grain.at(seed, side, q, 6) * SIGNS.length)];
                int x0 = q % 2 == 0 ? -3 : 1;
                int y0 = q / 2 == 0 ? 3 : -1;
                for (int b = 0; b < 9; b++) {
                    if ((sign >> 8 - b & 1) != 0) {
                        f.raw(x0 + b % 3, y0 - b / 3, -3, "crying_obsidian");
                    }
                }
            }
        }
        // the four piers and what is left of the roof they held over it
        for (int side = 0; side < 4; side++) {
            Mason f = m.at(0, 0, 0, side);
            Mason fd = dark.at(0, 0, 0, side);
            Mason fp = pale.at(0, 0, 0, side);
            f.box(-9, -3, -9, -8, 8, -8).rim(-10, 0, -10, -7, -7, false).rim(-10, 7, -10, -7, -7, true);
            f.raw(-9, 3, -9, "chiseled_stone_bricks").raw(-8, 3, -8, "chiseled_stone_bricks").raw(-8, 3, -9, "chiseled_stone_bricks").raw(-9, 3, -8, "chiseled_stone_bricks");
            for (int x = -10; x <= 10; x++) {
                f.b(x, 8, -9).b(x, 8, -8).b(x, 9, -9);
                fd.st(x, 8, -10, SOUTH, true).st(x, 9, -10, SOUTH, false);
                f.st(x, 9, -8, NORTH, false).st(x, 8, -7, NORTH, true);
                if (Math.floorMod(x, 4) == 2 && Math.abs(x) < 8) {
                    f.raw(x, 8, -9, "chiseled_deepslate").raw(x, 7, -9, "chain[axis=y]").raw(x, 6, -9, "lantern[hanging=true]");
                }
            }
            f.b(-10, 10, -10).post(-10, 11, -10);
            fp.b(-9, 10, -9).raw(-9, 11, -9, "gold_block");
            // offerings at the top of the steps
            f.b(-3, 0, -13).b(3, 0, -13).raw(-3, 1, -13, "decorated_pot[facing=north]").raw(3, 1, -13, "candle[candles=3,lit=true]");
        }
        m.raw(4, -4, 5, "chest[facing=south]").raw(-5, -4, 4, "decorated_pot[facing=east]").raw(5, -4, -5, "skeleton_skull[rotation=6]");
        int k = Grain.at(seed, 3, 0, 0) < 0.5 ? -1 : 1;
        s.lost(Shape.egg(k * 9, 9, -8, 7.5, 6.5, 5.5), Shape.egg(k * -2, 10.5, 9, 4.6, 3.4, 3.0), Shape.egg(k * -10, 11, 1, 2.6, 4.0, 4.0));
        Ruin.rubble(s, Stone.GREY, seed, 9, k * 12, -12, 5);
        return s;
    }

    // ------------------------------------------------------------------------------------------------------------- the wreck
    /** Half the hull's width at (y, z), her bow to the south, her keel on y -2; under 0 outside of her. */
    private static double beam(int y, int z) {
        double front = 15.4 + 5.6 * Math.sqrt(Math.max(0.0, y + 2) / 15.0);
        if (z < -19 || z > front) {
            return -1;
        }
        double along = z > 1 ? 1 - Math.pow((z - 1) / (front - 1), 2.3) : 1 - 0.24 * Math.pow((1 - z) / 20.0, 2.0);
        double up = Math.min(1.0, 0.34 + 0.66 * Math.pow(Math.max(0.0, y + 2.2) / 6.0, 0.6));
        double tuck = z < -6 && y < 6 ? 1 - 0.085 * (6 - y) * Math.pow((-6 - z) / 13.0, 1.4) : 1;
        return 7.2 * along * up * tuck - (y > 9 ? (y - 9) * 0.26 : 0) + 0.15;
    }

    /** Her sheer: how far a course of planks has risen at z over its height amidships. */
    private static int sheer(int z) {
        return (int) Math.round(z > 0 ? 3.4 * Math.pow(z / 20.0, 2.0) : 2.6 * Math.pow(-z / 19.0, 2.0));
    }

    /** The top of her side at z: the waist, the forecastle, the quarterdeck, the poop. */
    private static int rail(int z) {
        return (z < -14 ? 14 : z < -7 ? 12 : z > 11 ? 10 : 8) + sheer(z);
    }

    /** The deck at z. */
    private static int deck(int z) {
        return z < -14 ? 15 : z < -7 ? 12 : z > 11 ? 10 : 7;
    }

    /** What she is planked with at (y, z), by the course: tarred below, dark wales, a pale band where her guns looked out. */
    private static String plank(Mason m, int x, int y, int z) {
        int course = y - sheer(z);
        double g = m.luck(x > 0 ? 40 : 0, y, Math.floorDiv(z, 4), 8);
        double t = m.luck(x, y, z, 9);
        if (y == rail(z) || course == 3 || course == 8 && y > 8) {
            return "dark_oak_planks";
        }
        if (course == 5 || course == 6) {
            return t < 0.72 ? "white_terracotta" : t < 0.86 ? "smooth_sandstone" : "spruce_planks";
        }
        if (course < 1) {
            return t < 0.16 ? "mossy_cobblestone" : g < 0.62 ? "dark_oak_planks" : "spruce_planks";
        }
        return g < 0.66 ? "spruce_planks" : g < 0.86 ? "oak_planks" : "dark_oak_planks";
    }

    /** A galleon a storm put ashore: heeled over on the rocks that opened her side, one mast still up with its torn sail, the other over the rail. 52 long, 34 high. */
    public static Sculpture wreck(long seed) {
        Sculpture s = new Sculpture(seed).worn(0.0, 0.3);
        Mason m = Mason.on(s, seed, Stone.GREY);
        int side = Grain.at(seed, 2, 0, 0) < 0.5 ? -1 : 1;
        int[] lean = new int[40];
        for (int y = -3; y < 37; y++) {
            lean[y + 3] = (int) Math.floor((y + 1) * 0.17) * side;
        }
        // the reef under her, and through her
        s.add(Stone.ROCK, Shape.join(1.2, Shape.egg(-7.5 * side, -1, 5, 3.6, 3.4, 4.4), Shape.egg(-10.5 * side, -1, 1, 3.2, 5.2, 2.8), Shape.egg(-8.5 * side, -1, 11, 3.4, 4.2, 3.0)).rough(seed, 1.0, 2.8, null),
            Shape.join(1.2, Shape.egg(6.0 * side, -1.5, 13, 4.6, 3.6, 4.0), Shape.egg(3.0 * side, -1, 19, 3.0, 2.8, 2.8)).rough(seed + 1, 1.0, 2.8, null), Shape.egg(8.0 * side, -1.5, -13, 3.4, 3.0, 4.6).rough(seed + 2, 1.0, 2.8, null));
        for (int z = -19; z <= 21; z++) {
            int top = rail(z);
            int deck = deck(z);
            boolean frame = Math.floorMod(z, 3) == 0;
            for (int y = -2; y <= top; y++) {
                double w = beam(y, z);
                if (w < 0.4) {
                    continue;
                }
                int edge = (int) Math.floor(w);
                for (int x = -edge; x <= edge; x++) {
                    int at = x + lean[y + 3];
                    boolean skin = Math.abs(x) == edge || y == -2 || beam(y, z + 1) < Math.abs(x) || beam(y, z - 1) < Math.abs(x) || beam(y - 1, z) < Math.abs(x);
                    if (skin && !(y > deck && Math.abs(x) < edge && z > -19 && z < 17)) {
                        // the side the reef took: open between her ribs
                        double hole = Math.hypot((z - 3) / 5.6, (y - 1.6) / 4.2);
                        boolean gone = x * side < 0 && hole < 0.92 + 0.3 * m.luck(0, y, z, 5);
                        if (!gone) {
                            m.raw(at, y, z, plank(m, x, y, z));
                        } else if (frame && y < 7) {
                            m.raw(at, y, z, "stripped_dark_oak_log[axis=y]");
                        } else {
                            m.clear(at, y, z, at, y, z);
                        }
                        continue;
                    }
                    m.clear(at, y, z, at, y, z);
                    if (y == -1) {
                        m.raw(at, y, z, m.luck(x, y, z, 9) < 0.7 ? "spruce_planks" : m.luck(x, y, z, 10) < 0.5 ? "gravel" : "dark_oak_planks");
                    } else if (y == deck || y == 7 && z < -7 && z > -19 || y == 7 && z > 11) {
                        // planks run fore and aft; the hatch before the mast, boards sprung where the yard came down
                        boolean hatch = deck == 7 && Math.abs(x) <= 1 && z >= 4 && z <= 6;
                        boolean sprung = y == deck && deck == 7 && m.luck(x, 7, z, 10) < 0.07;
                        if (!hatch && !sprung) {
                            m.raw(at, y, z, m.luck(x, 7, Math.floorDiv(z, 5), 11) < 0.7 ? "spruce_planks" : "oak_planks");
                        }
                    } else if (y == 6 && frame) {
                        m.raw(at, y, z, "stripped_dark_oak_log[axis=x]");
                    } else if (frame && Math.abs(x) == edge - 1 && y < 6) {
                        m.raw(at, y, z, "stripped_spruce_log[axis=y]");
                    }
                }
                // the planks round off where she widens over them
                double over = y < top ? beam(y + 1, z) : -1;
                for (int k = -1; k <= 1; k += 2) {
                    int x = k * (edge + 1);
                    if (over >= edge + 1 && y > -2 && (int) Math.floor(beam(y, z + 1)) == edge && !(k * side < 0 && Math.hypot((z - 3) / 5.6, (y - 1.6) / 4.2) < 1.25) && beam(y + 1, z) >= Math.abs(x)) {
                        m.raw(x + lean[y + 3], y, z, (y - sheer(z) < 1 ? "dark_oak" : "spruce") + "_stairs[facing=" + (k > 0 ? "west" : "east") + ",half=top]");
                    }
                }
            }
            // the rail: posts and a cap along the waist and the castles, gone where the mast fell on it
            double w = beam(top, z);
            if (w > 1 && z < 19) {
                int edge = (int) Math.floor(w);
                for (int k = -1; k <= 1; k += 2) {
                    if (k == -side && z > -5 && z < 1 || m.luck(k, 20, z, 12) < 0.1) {
                        continue;
                    }
                    m.raw(k * edge + lean[top + 4], top + 1, z, Math.floorMod(z, 5) == 0 ? "dark_oak_log[axis=y]" : "dark_oak_fence");
                }
                // her ports, their lids up or hanging
                if (z % 4 == 2 && z > -17 && z < 13) {
                    int y = 5 + sheer(z);
                    int e = (int) Math.floor(beam(y, z));
                    for (int k = -1; k <= 1; k += 2) {
                        if (k * side < 0 && Math.abs(z - 3) < 7) {
                            continue;
                        }
                        int at = k * e + lean[y + 3];
                        m.raw(at, y, z, "black_concrete").raw(at + k, y + 1, z, m.luck(k, 5, z, 13) < 0.75 ? "mangrove_trapdoor[facing=" + (k > 0 ? "east" : "west") + ",half=bottom,open=false]" : "");
                        if (m.luck(k, 6, z, 13) < 0.6) {
                            m.raw(at + k, y, z, "polished_blackstone_wall").raw(at + 2 * k, y, z, "polished_blackstone_button[face=wall,facing=" + (k > 0 ? "east" : "west") + ",powered=false]");
                        }
                    }
                }
            }
        }
        // the bulkheads of her castles, a door in each, a window either side
        for (int y = 8; y <= 11; y++) {
            int l = lean[y + 3];
            int w = (int) Math.floor(beam(y, -8));
            for (int x = -w + 1; x < w; x++) {
                m.raw(x + l, y, -8, y == 11 ? "stripped_dark_oak_log[axis=x]" : Math.abs(x) == 1 || Math.abs(x) == 4 ? "stripped_dark_oak_log[axis=y]" : Math.abs(x) >= 2 && Math.abs(x) <= 3 && y == 9 ? "glass_pane" : "spruce_planks");
            }
            if (y < 10) {
                m.clear(l, y, -8, l, y, -8);
            }
            int f = (int) Math.floor(beam(y, 12));
            for (int x = -f + 1; x < f && y < 10; x++) {
                m.raw(x + lean[y + 3], y, 12, Math.abs(x) == 1 ? "stripped_dark_oak_log[axis=y]" : "spruce_planks");
            }
            if (y < 10) {
                m.clear(lean[y + 3], y, 12, lean[y + 3], y, 12);
            }
        }
        for (int y = 13; y <= 14; y++) {
            int w = (int) Math.floor(beam(y, -15));
            for (int x = -w + 1; x < w; x++) {
                m.raw(x + lean[y + 3], y, -15, Math.abs(x) == 2 ? "stripped_dark_oak_log[axis=y]" : "spruce_planks");
            }
            m.clear(lean[y + 3], y, -15, lean[y + 3], y, -15);
        }
        // ways up: to the quarterdeck, to the poop, to the forecastle, out of the hold
        for (int i = 0; i < 5; i++) {
            m.raw(3 * side + lean[11 + i], 8 + i, -3 - i, "spruce_stairs[facing=north,half=bottom]").raw(4 * side + lean[11 + i], 8 + i, -3 - i, "spruce_stairs[facing=north,half=bottom]");
            for (int q = 0; q < i; q++) {
                m.raw(3 * side + lean[11 + q], 8 + q, -3 - i, "spruce_planks").raw(4 * side + lean[11 + q], 8 + q, -3 - i, "spruce_planks");
            }
        }
        for (int i = 0; i < 3; i++) {
            m.raw(-2 * side + lean[16 + i], 13 + i, -12 - i, "spruce_stairs[facing=north,half=bottom]").raw(-3 * side + lean[16 + i], 13 + i, -12 - i, "spruce_stairs[facing=north,half=bottom]");
            m.raw(-3 * side + lean[11 + i], 8 + i, 9 + i, "spruce_stairs[facing=south,half=bottom]").raw(-2 * side + lean[11 + i], 8 + i, 9 + i, "spruce_stairs[facing=south,half=bottom]");
            for (int q = 0; q < i; q++) {
                m.raw(-2 * side + lean[16 + q], 13 + q, -12 - i, "spruce_planks").raw(-3 * side + lean[16 + q], 13 + q, -12 - i, "spruce_planks").raw(-3 * side + lean[11 + q], 8 + q, 9 + i, "spruce_planks").raw(-2 * side + lean[11 + q], 8 + q, 9 + i, "spruce_planks");
            }
        }
        for (int i = 0; i < 8; i++) {
            int z = 13 - i;
            m.raw(lean[i + 3], i, z, "spruce_stairs[facing=north,half=bottom]");
            for (int q = i + 1; q <= Math.min(7, i + 3); q++) {
                m.clear(lean[q + 3], q, z, lean[q + 3], q, z);
            }
            if (i > 0) {
                m.raw(lean[i + 2], i - 1, z, "spruce_planks");
            }
        }
        // the stem, the beak and who looks out over it, the bowsprit steeved up with a rag on its spar
        for (int y = -2; y <= 13; y++) {
            int z = (int) Math.floor(15.4 + 5.6 * Math.sqrt((y + 2) / 15.0));
            m.raw(lean[y + 3], y, z, "stripped_dark_oak_log[axis=y]").raw(lean[y + 3], y, z + 1, y < 11 ? "dark_oak_stairs[facing=north,half=top]" : "stripped_dark_oak_log[axis=z]");
        }
        int l = lean[13 + 3];
        m.rawBox(l - 1, 9, 22, l + 1, 9, 23, "dark_oak_slab[type=top]").rawBox(l - 1, 10, 22, l + 1, 12, 24, "bone_block[axis=y]").rawBox(l - 1, 10, 25, l + 1, 10, 25, "bone_block[axis=y]").raw(l, 12, 25, "bone_block[axis=y]").raw(l - 1, 11, 24, "black_concrete").raw(l + 1, 11, 24, "black_concrete")
            .raw(l, 11, 24, "bone_block[axis=y]").raw(l - 1, 12, 25, "smooth_quartz_stairs[facing=east,half=bottom]").raw(l + 1, 12, 25, "smooth_quartz_stairs[facing=west,half=bottom]").raw(l - 1, 13, 23, "gold_block").raw(l + 1, 13, 23, "gold_block").raw(l - 2, 13, 23, "gold_block").raw(l + 2, 13, 23, "gold_block")
            .raw(l - 2, 14, 23, "gold_block").raw(l + 2, 14, 23, "gold_block");
        for (int i = 0; i < 13; i++) {
            int y = 14 + i / 2;
            m.raw(l, y, 19 + i, "stripped_spruce_log[axis=z]");
            if (i % 2 == 1) {
                m.raw(l, y + 1, 19 + i, "spruce_slab[type=bottom]");
            }
        }
        m.rawBox(l - 3, 18, 28, l + 3, 18, 28, "stripped_spruce_log[axis=x]").raw(l + 2, 17, 28, "white_wool").raw(l + 1, 17, 28, "white_wool").raw(l + 2, 16, 28, "white_wool").raw(l - 2, 17, 28, "light_gray_wool").raw(l, 19, 30, "chain[axis=y]").raw(l, 18, 30, "lantern[hanging=true]");
        // the foremast: up yet, a top on it, a yard with what the wind left of the sail
        for (int y = 0; y <= 29; y++) {
            m.raw(lean[y + 3], y, 9, y < 8 ? "spruce_log[axis=y]" : y == 8 || y == 19 ? "stripped_dark_oak_log[axis=y]" : "stripped_spruce_log[axis=y]");
            if (lean[y + 4] != lean[y + 3]) {
                // fished where she bends: the two lengths lie side by side for a block
                m.raw(lean[y + 4], y, 9, "stripped_dark_oak_log[axis=y]");
            }
        }
        int t = lean[23 + 3];
        for (int x = -2; x <= 2; x++) {
            for (int z = -2; z <= 2; z++) {
                if (Math.abs(x) + Math.abs(z) < 4 && (x != 0 || z != 0)) {
                    m.raw(t + x, 23, 9 + z, Math.abs(x) == 2 || Math.abs(z) == 2 ? "dark_oak_slab[type=top]" : "spruce_planks");
                    if (Math.abs(x) == 2 || Math.abs(z) == 2) {
                        m.raw(t + x, 24, 9 + z, "dark_oak_fence");
                    }
                }
            }
        }
        m.raw(t + 1, 24, 9, "barrel[facing=up]").raw(t + 1, 25, 9, "lantern[hanging=false]");
        for (int k = 0; k < 2; k++) {
            int y = k == 0 ? 21 : 27;
            int half = k == 0 ? 9 : 5;
            int c = lean[y + 3];
            for (int x = -half; x <= half; x++) {
                m.raw(c + x, y, 10, "stripped_dark_oak_log[axis=x]");
                int drop = k == 0 ? 10 : 3;
                // the lower edge torn, one long rent in it, a corner gone altogether
                double rag = Grain.soft(seed + 7 + k, x / 2.2, 0, 0) * 3.2 + -0.32 * Math.abs(x);
                int end = (int) Math.round(drop - 2.2 + rag - (x * side < -half + 3 ? 5 : 0));
                for (int q = 1; q <= end && Math.abs(x) < half; q++) {
                    boolean rent = k == 0 && Math.abs(x - 2 * side - q / 4) < 1 && q > 2 && q < 9 || k == 0 && Math.hypot(x + 4 * side, q - 5) < 1.5;
                    if (!rent) {
                        int belly = q > 1 && q < drop - 1 && Math.abs(x) < half - 1 ? 1 : 0;
                        String cloth = m.luck(x, y - q, 10, 14) < 0.8 ? "white_wool" : "light_gray_wool";
                        m.raw(c + x, y - q, 10 + belly, cloth).raw(c + x, y - q, 11, q == 1 || belly == 1 ? cloth : "");
                    }
                }
            }
        }
        m.raw(lean[33], 30, 9, "dark_oak_fence").raw(lean[33], 31, 9, "dark_oak_fence");
        for (int i = 1; i <= 5; i++) {
            m.raw(lean[33] - i * side, 31, 9, "black_wool");
            if (i != 4) {
                m.raw(lean[33] - i * side, 30, 9, "black_wool");
            }
        }
        // the mainmast: a stump amidships, the rest of it over the side with its yard and its sail spread over the stones
        for (int y = 0; y <= 13; y++) {
            m.raw(lean[y + 3], y, -2, y < 8 ? "spruce_log[axis=y]" : "stripped_spruce_log[axis=y]").raw(lean[y + 4], y, -2, "stripped_spruce_log[axis=y]");
        }
        m.raw(lean[17], 14, -2, "spruce_stairs[facing=east,half=bottom]");
        int out = -side;
        for (int i = 0; i < 22; i++) {
            int x = lean[12] + out * (3 + i);
            int y = Math.max(0, 11 - Math.max(0, (i - 1) * 7 / 10));
            m.raw(x, y, -2, "stripped_spruce_log[axis=x]");
            if (Math.max(0, 11 - Math.max(0, i * 7 / 10)) < y) {
                m.raw(x + out, y, -2, "spruce_stairs[facing=" + (out > 0 ? "west" : "east") + ",half=bottom]");
            }
            if (i == 11 || i == 19) {
                int half = i == 11 ? 7 : 4;
                for (int z = -half; z <= half; z++) {
                    m.raw(x, y, -2 + z, z == 0 ? "stripped_dark_oak_log[axis=x]" : "stripped_dark_oak_log[axis=z]");
                    if (z == 0 || Math.abs(z) == half) {
                        continue;
                    }
                    int fall = 0;
                    int reach = 3 + (int) (3.4 * (0.5 + 0.5 * Grain.soft(seed + 21, z / 2.0, i, 0)));
                    for (int q = 1; q <= reach; q++) {
                        int yy = y - q;
                        String cloth = m.luck(x, q, z, 14) < 0.78 ? "white" : "light_gray";
                        if (yy >= 0) {
                            m.raw(x, yy, -2 + z, cloth + "_wool");
                        } else {
                            fall++;
                            m.raw(x + out * fall, 0, -2 + z, cloth + "_carpet");
                        }
                    }
                }
            }
        }
        // the stern: two rows of lights under a carved arch, three lamps over the rail, a flagstaff
        for (int x = -4; x <= 4; x++) {
            for (int row = 0; row < 2; row++) {
                int y = row == 0 ? 9 : 13;
                int c = lean[y + 3];
                if (Math.abs(x) % 2 == 0 && Math.abs(x) < 4 + (row == 0 ? 1 : 0)) {
                    m.raw(c + x, y, -19, "yellow_stained_glass_pane").raw(c + x, y + (row == 0 ? 1 : 0), -19, "yellow_stained_glass_pane");
                }
                m.raw(c + x, y - 1, -20, "dark_oak_stairs[facing=south,half=top]").raw(c + x, y + (row == 0 ? 2 : 1), -20, x == 0 ? "gold_block" : "dark_oak_slab[type=bottom]");
                if (Math.abs(x) % 2 == 1) {
                    m.raw(c + x, y, -20, "dark_oak_trapdoor[facing=north,half=bottom,open=true]");
                    if (row == 0) {
                        m.raw(c + x, y + 1, -20, "dark_oak_trapdoor[facing=north,half=bottom,open=true]");
                    }
                }
            }
        }
        for (int x = -3; x <= 3; x += 3) {
            m.raw(lean[20] + x, 17, -20, "dark_oak_fence").raw(lean[20] + x, 18, -20, "lantern[hanging=false]").raw(lean[20] + x, 16, -20, "dark_oak_stairs[facing=south,half=top]");
        }
        // what the captain left, and the crew
        int c = lean[11];
        m.raw(c - 3, 8, -17, "chest[facing=south]").raw(c - 1, 8, -17, "bookshelf").raw(c, 8, -17, "bookshelf").raw(c + 1, 8, -17, "lectern[facing=south]").raw(c + 3, 8, -17, "white_wool").raw(c + 3, 8, -16, "red_wool").raw(c + 3, 8, -15, "red_wool");
        m.raw(c, 8, -12, "cartography_table").raw(c - 1, 8, -12, "spruce_fence").raw(c - 1, 9, -12, "candle[candles=3,lit=true]").raw(c + 1, 8, -12, "spruce_stairs[facing=east,half=bottom]").raw(c, 8, -13, "skeleton_skull[rotation=9]").raw(c - 4, 8, -11, "barrel[facing=east]")
            .raw(c - 4, 8, -10, "decorated_pot[facing=east]").rawBox(c - 1, 8, -15, c + 1, 8, -14, "red_carpet").raw(lean[14], 11, -12, "chain[axis=y]").raw(lean[14], 10, -12, "lantern[hanging=true]");
        int h = lean[3];
        m.raw(h + 3 * side, 0, -4, "barrel[facing=up]").raw(h + 4 * side, 0, -4, "barrel[facing=up]").raw(h + 4 * side, 0, -5, "barrel[facing=south]").raw(h + 4 * side, 1, -4, "barrel[facing=south]").raw(h + 4 * side, 0, 0, "hay_block[axis=x]").raw(h + 4 * side, 0, 1, "hay_block[axis=z]").raw(h + 4 * side, 1, 1, "hay_block[axis=x]")
            .raw(h, 0, -9, "chest[facing=south]").raw(h + 1, 0, -9, "gold_block").raw(h - 1, 0, -9, "decorated_pot[facing=south]").raw(h - 1, 0, -5, "skeleton_skull[rotation=3]").raw(h + 1, 5, -4, "lantern[hanging=true]").raw(h + 1, 5, 2, "lantern[hanging=true]");
        // the wheel that nobody holds
        int d = lean[16];
        m.raw(d, 13, -10, "dark_oak_fence").raw(d, 14, -10, "stripped_dark_oak_log[axis=z]").raw(d - 1, 14, -10, "dark_oak_trapdoor[facing=north,half=bottom,open=true]").raw(d + 1, 14, -10, "dark_oak_trapdoor[facing=north,half=bottom,open=true]").raw(d, 15, -10, "dark_oak_fence");
        // washed about her: planks, barrels, a gun, a boat's ribs
        for (int i = 0; i < 9; i++) {
            m.raw(out * (10 + (i * 5) % 9), 0, 6 + i, i % 3 == 0 ? "stripped_spruce_log[axis=x]" : "spruce_slab[type=bottom]");
        }
        m.raw(out * 13, 0, 4, "barrel[facing=south]").raw(out * 12, 0, 4, "barrel[facing=up]").raw(out * 14, 0, 9, "barrel[facing=east]").raw(out * 15, 0, 3, "polished_blackstone_wall").raw(out * 16, 0, 3, "polished_blackstone");
        return s;
    }
}
