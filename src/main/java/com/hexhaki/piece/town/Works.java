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
package com.hexhaki.piece.town;

import com.hexhaki.piece.ruin.Mason;
import com.hexhaki.piece.ruin.Sculpture;
import com.hexhaki.piece.ruin.Stone;

/**
 * What a town has besides its houses (pure), each from its own seed in the town's own look: the gate and the wall, the fountain of its square, its
 * wells, stalls and lamps, the mill and the fields before the gate, and its harbour's piers, crane and light. The front of each is to the south; the
 * first level over the ground is 0.
 */
public enum Works {
    GATE, WALL, TOWER, TREE, GARDEN, FOUNTAIN, WELL, STALL, LAMP, WINDMILL, FIELD, PIER, CRANE, LIGHTHOUSE;

    public static Sculpture of(Works what, House.Look look, long seed) {
        Sculpture s = new Sculpture(seed).worn(0.0, 0.0);
        Mason m = Mason.on(s, seed, look.foot);
        switch (what) {
            case GATE -> gate(m, look);
            case WALL -> wall(m, look, 8);
            case TOWER -> tower(m, look);
            case TREE -> tree(m, look);
            case GARDEN -> garden(m, look);
            case FOUNTAIN -> fountain(m, look);
            case WELL -> well(m, look);
            case STALL -> stall(m, look, seed);
            case LAMP -> lamp(m, look);
            case WINDMILL -> windmill(m, look);
            case FIELD -> field(m, look, seed);
            case PIER -> pier(m, look, seed);
            case CRANE -> crane(m, look);
            case LIGHTHOUSE -> lighthouse(m, look);
        }
        return s;
    }

    /** How far (x, z) lies from the middle of an eight-sided tower. */
    static int eight(int x, int z) {
        int ax = Math.abs(x);
        int az = Math.abs(z);
        return Math.max(Math.max(ax, az), (int) Math.ceil((ax + az) * 0.72));
    }

    private static String stairs(String of, String facing, boolean top) {
        return of + "_stairs[facing=" + facing + ",half=" + (top ? "top" : "bottom") + "]";
    }

    /** To the middle of what stands round (0, 0), from (x, z). */
    private static String inward(int x, int z) {
        return Math.abs(x) >= Math.abs(z) ? x < 0 ? "east" : "west" : z < 0 ? "south" : "north";
    }

    private static int inwards(int x, int z) {
        return Math.abs(x) >= Math.abs(z) ? x < 0 ? Mason.EAST : Mason.WEST : z < 0 ? Mason.SOUTH : Mason.NORTH;
    }

    /** A ring of stairs round an eight-sided tower, {@code r} from its middle: a foot, or (upside down) a cornice. */
    private static void collar(Mason m, int r, int y, boolean top) {
        for (int x = -r; x <= r; x++) {
            for (int z = -r; z <= r; z++) {
                if (eight(x, z) == r) {
                    m.st(x, y, z, inwards(x, z), top);
                }
            }
        }
    }

    /** A pointed eight-sided roof over a tower of {@code r}, its eaves one out; its tip's level. */
    private static int cap(Mason m, House.Look look, int r, int y) {
        for (int q = r + 1; q >= 1; q--, y++) {
            for (int x = -q; x <= q; x++) {
                for (int z = -q; z <= q; z++) {
                    int far = eight(x, z);
                    if (far == q) {
                        m.raw(x, y, z, stairs(look.tile(m.luck(x, y, z, 23)), inward(x, z), false));
                    } else if (far < q) {
                        m.raw(x, y, z, look.ridge);
                    }
                }
            }
        }
        m.raw(0, y, 0, look.ridge).raw(0, y + 1, 0, look.timber + "_fence");
        return y + 1;
    }

    // ------------------------------------------------------------------------------------------------------------------- gate and wall
    /** The town's gate: two round towers under pointed caps, an arch a cart goes through, a walk over it, the town's colours at both sides of it. */
    private static void gate(Mason m, House.Look look) {
        String t = look.timber;
        for (int k = -1; k <= 1; k += 2) {
            Mason f = m.at(6 * k, 0, 0, 0);
            for (int y = -5; y <= 11; y++) {
                for (int x = -3; x <= 3; x++) {
                    for (int z = -3; z <= 3; z++) {
                        int far = eight(x, z);
                        if (far == 3 || far < 3 && (y < 0 || y == 6 || y == 11)) {
                            f.b(x, y, z);
                        } else if (far < 3) {
                            f.clear(x, y, z, x, y, z);
                        }
                    }
                }
            }
            collar(f, 4, 0, false);
            collar(f, 4, 5, true);
            collar(f, 4, 11, true);
            for (int side = 0; side < 4; side++) {
                Mason g = f.at(0, 0, 0, side);
                g.raw(0, 8, -3, "iron_bars").raw(0, 9, -3, "iron_bars").st(0, 7, -4, Mason.SOUTH, true).sl(0, 10, -4, true);
                if (side % 2 == 0) {
                    g.raw(0, 2, -3, "iron_bars").raw(0, 3, -3, "iron_bars").sl(0, 4, -4, true);
                }
            }
            int top = cap(f, look, 3, 12);
            f.raw(0, top + 1, 0, look.cloth + "_banner[rotation=0]");
            f.raw(0, 5, 0, "lantern[hanging=true,waterlogged=false]").raw(0, 10, 0, "lantern[hanging=true,waterlogged=false]");
            // a guard's corner inside, and the ladder up to the walk
            f.clear(-3 * k, 0, 0, -3 * k, 1, 0).raw(3 * -k, 2, 0, "");
            for (int y = 0; y <= 6; y++) {
                f.raw(0, y, -2, "ladder[facing=south,waterlogged=false]");
            }
            f.raw(k, 0, 1, "barrel[facing=up,open=false]").raw(k, 1, 1, "lantern[hanging=false,waterlogged=false]");
            f.clear(-3 * k, 7, 0, -3 * k, 8, 0);
        }
        // the arch between them, two deep planes of it, a walk with teeth over it
        for (int z = -1; z <= 1; z++) {
            m.box(-3, -5, z, 3, -1, z);
            for (int x = -3; x <= 3; x++) {
                m.b(x, 6, z).b(x, 5, z);
                if (Math.abs(x) == 3) {
                    m.box(x, 0, z, x, 4, z);
                }
            }
            m.st(-2, 4, z, Mason.WEST, true).st(2, 4, z, Mason.EAST, true).st(-1, 5, z, Mason.WEST, true).st(1, 5, z, Mason.EAST, true);
            m.clear(0, 5, z, 0, 5, z).clear(-1, 0, z, 1, 4, z).clear(-2, 0, z, 2, 3, z);
        }
        for (int k = -1; k <= 1; k += 2) {
            for (int x = -2; x <= 2; x++) {
                m.st(x, 6, 2 * k, k > 0 ? Mason.NORTH : Mason.SOUTH, true).b(x, 7, 2 * k);
                if (x % 2 == 0) {
                    m.b(x, 8, 2 * k).sl(x, 9, 2 * k, false);
                }
            }
            m.raw(0, 5, 2 * k, "chiseled_stone_bricks");
            for (int x = -1; x <= 1; x += 2) {
                m.raw(x, 6, 3 * k, look.cloth + "_wall_banner[facing=" + (k > 0 ? "south" : "north") + "]");
            }
            m.raw(-2, 3, 2 * k, "").raw(2, 3, 2 * k, "");
        }
        m.raw(0, 5, 0, "chain[axis=y,waterlogged=false]").raw(0, 4, 0, "lantern[hanging=true,waterlogged=false]");
        for (int x = -2; x <= 2; x += 1) { // the grate drawn up in its slot
            m.raw(x, 6, 0, t + "_planks");
        }
    }

    /** {@code n} of the wall, its outside to the south: a sloped foot, buttresses, a walk behind teeth, open timber inside. */
    private static void wall(Mason m, House.Look look, int n) {
        for (int x = 0; x < n; x++) {
            m.box(x, -6, 0, x, 5, 0).box(x, -6, -1, x, 3, -1).st(x, 0, 1, Mason.NORTH, false).b(x, -1, 1);
            m.raw(x, 4, -1, look.trim + "_slab[type=bottom,waterlogged=false]").raw(x, 4, -2, look.trim + "_slab[type=bottom,waterlogged=false]");
            m.st(x, 4, 1, Mason.NORTH, true).b(x, 5, 1);
            if (x % 4 == 0) {
                m.box(x, -4, 1, x, 3, 1).st(x, 0, 2, Mason.NORTH, false).b(x, -1, 2);
                m.raw(x, 0, -2, look.timber + "_fence").raw(x, 1, -2, look.timber + "_fence").raw(x, 2, -2, look.timber + "_fence").raw(x, 3, -2, stairs(look.timber, "south", true));
            }
            if (x % 4 < 2) {
                m.b(x, 6, 1).sl(x, 7, 1, false);
            }
        }
    }

    /** A corner of the wall: a round tower a little higher than it, open to the walk on both sides, a fire basket under its cap. */
    private static void tower(Mason m, House.Look look) {
        for (int y = -6; y <= 9; y++) {
            for (int x = -3; x <= 3; x++) {
                for (int z = -3; z <= 3; z++) {
                    int far = eight(x, z);
                    if (far == 3 || far < 3 && (y < 0 || y == 4)) {
                        m.b(x, y, z);
                    } else if (far < 3) {
                        m.clear(x, y, z, x, y, z);
                    }
                }
            }
        }
        collar(m, 4, 0, false);
        collar(m, 4, 4, true);
        collar(m, 4, 9, true);
        for (int side = 0; side < 4; side++) {
            Mason g = m.at(0, 0, 0, side);
            g.raw(0, 6, -3, "iron_bars").raw(0, 7, -3, "iron_bars").sl(0, 8, -4, true).raw(0, 2, -3, "iron_bars");
        }
        m.raw(0, 9, 0, look.timber + "_planks").raw(0, 8, 0, "lantern[hanging=true,waterlogged=false]").raw(0, 3, 0, "lantern[hanging=true,waterlogged=false]");
        m.raw(1, 0, 1, "barrel[facing=up,open=false]").raw(1, 5, 1, "barrel[facing=up,open=false]").raw(-1, 5, 1, "hay_block[axis=y]");
        for (int x = -2; x <= 2; x++) {
            for (int z = -2; z <= 2; z++) {
                if (eight(x, z) < 3) {
                    m.raw(x, 9, z, look.timber + "_planks");
                }
            }
        }
        int top = cap(m, look, 3, 10);
        m.raw(0, top + 1, 0, look.cloth + "_banner[rotation=0]");
    }

    // ------------------------------------------------------------------------------------------------------------------- green
    /** A tree somebody planted: a ring of stone round it, a seat on each side, a round crown with blossom in it. */
    private static void tree(Mason m, House.Look look) {
        String leaves = look == House.Look.ROSE ? "cherry" : look == House.Look.SLATE ? "azalea" : "oak";
        String wood = look == House.Look.ROSE ? "cherry" : "oak";
        String end = "_leaves[distance=1,persistent=true,waterlogged=false]";
        for (int x = -1; x <= 1; x++) {
            for (int z = -1; z <= 1; z++) {
                m.b(x, -1, z);
                if (x != 0 || z != 0) {
                    if (x != 0 && z != 0) {
                        m.b(x, 0, z).raw(x, 1, z, "potted_" + look.flower);
                    } else {
                        m.raw(x, 0, z, stairs(look.trim, inward(x, z), false));
                    }
                }
            }
        }
        int tall = 4 + (int) (m.luck(0, 0, 0, 81) * 2.0);
        for (int y = 0; y <= tall; y++) {
            m.raw(0, y, 0, wood + "_log[axis=y]");
        }
        for (int y = tall - 1; y <= tall + 3; y++) {
            for (int x = -3; x <= 3; x++) {
                for (int z = -3; z <= 3; z++) {
                    double dy = (y - tall - 0.6) / 0.85;
                    double r = Math.sqrt(x * x + z * z + dy * dy) + 0.7 * m.luck(x, y, z, 82);
                    if (r < 3.35 && (x != 0 || z != 0 || y > tall)) {
                        m.raw(x, y, z, (leaves.equals("azalea") && m.luck(x, y, z, 83) < 0.3 ? "flowering_azalea" : leaves) + end);
                    }
                }
            }
        }
        m.raw(1, tall - 2, 0, "").raw(-2, tall - 2, 0, "");
    }

    /** What lies behind a house: a hedge, a gate in it, and inside beds of flowers, a patch of vegetables, or the washing and the hens' corner. */
    private static void garden(Mason m, House.Look look) {
        String t = look.trim;
        String hedge = "oak_leaves[distance=1,persistent=true,waterlogged=false]";
        int kind = (int) (m.luck(0, 0, 0, 84) * 3.0);
        for (int x = -4; x <= 4; x++) {
            for (int z = -3; z <= 3; z++) {
                m.raw(x, -1, z, "grass_block[snowy=false]");
                boolean edge = Math.abs(x) == 4 || z == -3;
                if (edge) {
                    m.raw(x, 0, z, (x == 4 || x == -4) && Math.abs(z) == 3 || m.luck(x, 0, z, 85) < 0.08 ? t + "_fence" : hedge);
                } else if (kind == 0) {
                    if (Math.abs(x) >= 2 && Math.abs(x) <= 3 && z < 3) {
                        String[] of = {"poppy", "cornflower", "oxeye_daisy", "allium", "azure_bluet", "dandelion"};
                        m.raw(x, 0, z, of[(int) (m.luck(x, 0, z / 2, 86) * of.length)]);
                    } else if (x == 0) {
                        m.raw(x, -1, z, "dirt_path");
                    }
                } else if (kind == 1) {
                    if (z <= 1 && Math.abs(x) <= 3) {
                        if (x == 0) {
                            m.raw(x, -1, z, z == -1 ? "water[level=0]" : "dirt_path");
                        } else {
                            m.raw(x, -1, z, "farmland[moisture=7]").raw(x, 0, z, x < 0 ? "carrots[age=7]" : m.luck(x, 0, z, 87) < 0.2 ? "beetroots[age=2]" : "potatoes[age=7]");
                        }
                    }
                } else {
                    m.raw(x, -1, z, m.luck(x, 0, z, 88) < 0.35 ? "coarse_dirt" : "grass_block[snowy=false]");
                }
            }
        }
        if (kind == 0) {
            m.raw(0, 0, -2, stairs(t, "north", false)).raw(-1, 0, -2, "lantern[hanging=false,waterlogged=false]").raw(1, 0, -2, "potted_azalea_bush");
        } else if (kind == 1) {
            m.raw(3, 0, 2, "composter[level=5]").raw(-3, 0, 2, "barrel[facing=up,open=false]").raw(0, -1, -1, t + "_slab[type=top,waterlogged=true]");
        } else {
            for (int k = -1; k <= 1; k += 2) {
                m.raw(3 * k, 0, 0, t + "_fence").raw(3 * k, 1, 0, t + "_fence").raw(3 * k, 2, 0, t + "_fence");
            }
            for (int x = -2; x <= 2; x++) {
                m.raw(x, 2, 0, t + "_trapdoor[facing=south,half=top,open=false,powered=false,waterlogged=false]");
                if (x % 2 == 0) {
                    m.raw(x, 1, 0, (x == 0 ? look.cloth : "white") + "_wall_banner[facing=south]");
                }
            }
            m.raw(-3, 0, -2, "hay_block[axis=y]").raw(-2, 0, -2, "hay_block[axis=x]").raw(3, 0, -2, "cauldron").raw(2, 0, -2, "barrel[facing=up,open=false]");
            for (int x = -1; x <= 1; x += 2) {
                m.raw(x, 1, 0, "");
            }
        }
    }

    // ------------------------------------------------------------------------------------------------------------------- the square
    /** The fountain in the middle of the square: an eight-sided basin on two steps, a column in it and on that the town's great bronze anchor. */
    private static void fountain(Mason m, House.Look look) {
        for (int x = -6; x <= 6; x++) {
            for (int z = -6; z <= 6; z++) {
                int far = eight(x, z);
                if (far <= 6) {
                    m.box(x, -3, z, x, -1, z);
                }
                if (far == 5) {
                    m.st(x, 0, z, inwards(x, z), false);
                } else if (far <= 4) {
                    m.b(x, 0, z);
                    if (far == 4) { // low enough for the water to be seen, a post at each corner
                        m.b(x, 1, z);
                        if (Math.abs(x) == Math.abs(z)) {
                            m.sl(x, 2, z, false);
                        }
                    } else {
                        m.raw(x, 1, z, "water[level=0]");
                    }
                }
            }
        }
        for (int k = 0; k < 4; k++) { // four spouts and a pot of flowers at each corner
            Mason g = m.at(0, 0, 0, k);
            g.st(0, 1, -1, Mason.SOUTH, false).st(0, 3, -1, Mason.SOUTH, true).raw(3, 2, -3, "").raw(0, 2, -4, "lantern[hanging=false,waterlogged=false]");
        }
        m.box(0, 1, 0, 0, 4, 0);
        for (int x = -1; x <= 1; x++) {
            for (int z = -1; z <= 1; z++) {
                m.b(x, 4, z);
            }
        }
        Mason a = m.in(Stone.BRONZE);
        a.box(0, 5, 0, 0, 12, 0);
        for (int k = -1; k <= 1; k += 2) { // the arms, up to their flukes; the stock across; the ring
            a.b(k, 5, 0).b(2 * k, 6, 0).b(3 * k, 7, 0).b(3 * k, 8, 0).st(4 * k, 8, 0, k > 0 ? Mason.WEST : Mason.EAST, true).st(2 * k, 8, 0, k > 0 ? Mason.EAST : Mason.WEST, true)
                .st(3 * k, 9, 0, k > 0 ? Mason.WEST : Mason.EAST, false).st(k, 6, 0, k > 0 ? Mason.WEST : Mason.EAST, false);
            a.b(k, 11, 0).b(2 * k, 11, 0).st(3 * k, 11, 0, k > 0 ? Mason.WEST : Mason.EAST, false);
            a.b(k, 14, 0).st(k, 13, 0, k > 0 ? Mason.WEST : Mason.EAST, true).st(k, 15, 0, k > 0 ? Mason.WEST : Mason.EAST, false);
        }
        a.b(0, 13, 0).b(0, 15, 0);
    }

    private static void well(Mason m, House.Look look) {
        String t = look.timber;
        m.box(-1, -6, -1, 1, -1, 1).walls(-1, 0, -1, 1, 0, 1).clear(0, -4, 0, 0, 2, 0).raw(0, -5, 0, "water[level=0]").raw(0, -4, 0, "water[level=0]").raw(0, -3, 0, "water[level=0]");
        m.rim(-2, -1, -2, 2, 2, false);
        for (int k = -1; k <= 1; k += 2) {
            m.raw(k, 1, 0, t + "_fence").raw(k, 2, 0, t + "_fence");
        }
        m.raw(-1, 3, 0, "stripped_" + t + "_log[axis=x]").raw(0, 3, 0, "stripped_" + t + "_log[axis=x]").raw(1, 3, 0, "stripped_" + t + "_log[axis=x]").raw(0, 2, 0, "chain[axis=y,waterlogged=false]");
        for (int x = -2; x <= 2; x++) {
            String of = Math.abs(x) == 2 ? t : look.roof[0];
            m.raw(x, 3, -1, stairs(of, "south", false)).raw(x, 3, 1, stairs(of, "north", false)).raw(x, 4, 0, of + "_slab[type=bottom,waterlogged=false]");
        }
        m.raw(-2, 0, 1, "cauldron").raw(2, 0, 1, "potted_" + look.flower);
    }

    /** A stall under a striped awning, what it sells laid out: fish, fruit and vegetables, cloth, pots. */
    private static void stall(Mason m, House.Look look, long seed) {
        String t = look.timber;
        String[][] goods = {{"melon", "pumpkin", "hay_block[axis=y]"}, {"barrel[facing=up,open=false]", "blue_ice", "barrel[facing=up,open=false]"},
            {"white_wool", look.cloth + "_wool", "light_gray_wool"}, {"decorated_pot[facing=south,cracked=false,waterlogged=false]", "barrel[facing=up,open=false]", "potted_fern"}};
        String[] of = goods[(int) (m.luck(0, 0, 0, 71) * goods.length)];
        for (int k = -1; k <= 1; k += 2) {
            for (int y = 0; y < 3; y++) {
                m.raw(2 * k, y, 1, t + "_fence").raw(2 * k, y, -1, t + "_fence");
            }
        }
        for (int x = -3; x <= 3; x++) {
            String stripe = (x & 1) == 0 ? "smooth_quartz" : look.awning();
            m.raw(x, 3, 2, stairs(stripe, "north", false)).raw(x, 4, 1, stripe + "_slab[type=bottom,waterlogged=false]").raw(x, 4, 0, stripe + "_slab[type=bottom,waterlogged=false]")
                .raw(x, 4, -1, stripe + "_slab[type=bottom,waterlogged=false]").raw(x, 3, -2, stairs(stripe, "south", false));
            if (Math.abs(x) <= 1) {
                m.raw(x, 0, 1, look.trim + "_planks").raw(x, 1, 1, of[x + 1].startsWith("potted") || of[x + 1].startsWith("decorated") ? of[x + 1] : look.cloth + "_carpet").raw(x, 0, -1, of[(x + 2) % 3]);
            }
            if (Math.abs(x) == 2) {
                m.raw(x, 3, 1, look.timber + "_planks").raw(x, 3, -1, look.timber + "_planks").raw(x, 3, 0, look.timber + "_planks");
            }
        }
        m.raw(3, 0, 1, of[0]).raw(-3, 0, 0, "barrel[facing=up,open=false]").raw(2, 0, 0, of[2]).raw(0, 3, 0, "lantern[hanging=true,waterlogged=false]").raw(0, 4, 0, look.timber + "_planks");
    }

    private static void lamp(Mason m, House.Look look) {
        String t = look.timber;
        m.box(0, -2, 0, 0, 0, 0).raw(0, 1, 0, t + "_fence").raw(0, 2, 0, t + "_fence").raw(0, 3, 0, "stripped_" + t + "_log[axis=y]");
        m.raw(0, 4, 0, look.roof[0] + "_slab[type=bottom,waterlogged=false]").raw(0, 3, 1, look.trim + "_trapdoor[facing=south,half=top,open=false,powered=false,waterlogged=false]")
            .raw(0, 3, -1, look.trim + "_trapdoor[facing=north,half=top,open=false,powered=false,waterlogged=false]").raw(0, 2, 1, "lantern[hanging=true,waterlogged=false]")
            .raw(0, 2, -1, "lantern[hanging=true,waterlogged=false]");
    }

    // ------------------------------------------------------------------------------------------------------------------- before the gate
    /** The mill on its rise: a tower drawn in as it goes up, a gallery round it, a cap, four sails to the south that one sees from the sea. */
    private static void windmill(Mason m, House.Look look) {
        String t = look.timber;
        for (int y = -5; y <= 15; y++) {
            int r = y <= 5 ? 5 : y <= 11 ? 4 : 3;
            for (int x = -r; x <= r; x++) {
                for (int z = -r; z <= r; z++) {
                    int far = eight(x, z);
                    if (far == r || far < r && (y < 0 || y == 5 || y == 11)) {
                        if (y < 5 || far < r) {
                            if (y >= 5) {
                                m.raw(x, y, z, look.trim + "_planks");
                            } else {
                                m.b(x, y, z);
                            }
                        } else {
                            m.raw(x, y, z, look.plaster(m.luck(x, y, z, 21)));
                        }
                    } else if (far < r) {
                        m.clear(x, y, z, x, y, z);
                    }
                }
            }
        }
        collar(m, 6, 0, false);
        for (int x = -7; x <= 7; x++) { // the gallery on its brackets
            for (int z = -7; z <= 7; z++) {
                int far = eight(x, z);
                if (far == 6 || far == 5) {
                    m.raw(x, 5, z, look.trim + "_slab[type=top,waterlogged=false]");
                }
                if (far == 6) {
                    m.raw(x, 6, z, t + "_fence").raw(x, 4, z, (x + z & 1) == 0 && far == 6 ? "" : "");
                }
            }
        }
        for (int side = 0; side < 4; side++) {
            Mason g = m.at(0, 0, 0, side);
            for (int k = -2; k <= 2; k += 2) {
                g.raw(k, 4, -6, stairs(t, "south", true));
            }
            if (side != 2) {
                g.raw(0, 2, -5, "glass_pane").raw(0, 3, -5, "glass_pane").raw(0, 1, -6, look.trim + "_trapdoor[facing=north,half=top,open=false,powered=false,waterlogged=false]");
            }
            g.raw(0, 8, -4, side == 2 ? look.trim + "_door[facing=south,half=upper,hinge=left,open=false,powered=false]" : "glass_pane")
                .raw(0, 7, -4, side == 2 ? "" : "glass_pane").raw(0, 13, -3, "glass_pane");
        }
        // the doors: below to the south, over it out to the gallery
        m.clear(0, 0, 5, 0, 1, 5).raw(0, 0, 5, look.trim + "_door[facing=north,half=lower,hinge=left,open=false,powered=false]").raw(0, 1, 5, look.trim + "_door[facing=north,half=upper,hinge=left,open=false,powered=false]");
        m.st(0, -1, 7, Mason.NORTH, false).b(0, -1, 6).st(-1, 2, 6, Mason.EAST, true).st(1, 2, 6, Mason.WEST, true).sl(0, 2, 6, true).b(0, 2, 5).clear(0, 0, 6, 0, 1, 6);
        m.raw(0, 6, 4, look.trim + "_door[facing=north,half=lower,hinge=left,open=false,powered=false]").raw(0, 7, 4, look.trim + "_door[facing=north,half=upper,hinge=left,open=false,powered=false]").raw(0, 8, 4, look.plaster(0.1));
        for (int y = 0; y <= 11; y++) {
            m.raw(-2, y, -2, "").raw(y < 6 ? -3 : -3, y, 0, "ladder[facing=east,waterlogged=false]");
        }
        m.raw(-4, 6, 0, look.plaster(0.2)).raw(2, 0, -2, "hay_block[axis=y]").raw(3, 0, -1, "hay_block[axis=x]").raw(2, 0, 2, "barrel[facing=up,open=false]").raw(0, 0, -1, "smooth_stone").raw(0, 1, -1, "grindstone[face=floor,facing=north]")
            .raw(0, 4, 0, "lantern[hanging=true,waterlogged=false]").raw(0, 10, 0, "lantern[hanging=true,waterlogged=false]").raw(2, 6, 0, "chest[facing=west,type=single,waterlogged=false]").raw(2, 6, 1, "barrel[facing=up,open=false]");
        cap(m, look, 3, 16);
        // the axle and the sails: four arms, a frame of laths with sailcloth on one side of each
        for (int z = 1; z <= 6; z++) {
            m.raw(0, 14, z, "stripped_" + t + "_log[axis=z]");
        }
        for (int k = 0; k < 4; k++) {
            for (int i = 1; i <= 9; i++) {
                int[] at = turn(i, 0, k);
                m.raw(at[0], 14 + at[1], 7, k % 2 == 0 ? "stripped_" + t + "_log[axis=x]" : "stripped_" + t + "_log[axis=y]");
                if (i >= 3) {
                    for (int j = 1; j <= 2; j++) {
                        int[] c = turn(i, j, k);
                        m.raw(c[0], 14 + c[1], 7, i == 3 || i == 9 ? t + "_fence" : "white_wool");
                    }
                }
            }
        }
        m.raw(0, 14, 7, t + "_planks").raw(0, 14, 8, t + "_fence");
    }

    private static int[] turn(int x, int y, int quarters) {
        for (int k = 0; k < quarters; k++) {
            int q = x;
            x = -y;
            y = q;
        }
        return new int[] {x, y};
    }

    /** A field inside its fence: rows of one or two crops, a ditch between them, the scarecrow. */
    private static void field(Mason m, House.Look look, long seed) {
        String t = look.trim;
        String[] crops = {"wheat[age=7]", "carrots[age=7]", "potatoes[age=7]", "beetroots[age=3]"};
        int one = (int) (m.luck(1, 0, 0, 72) * 4);
        int two = (int) (m.luck(2, 0, 0, 72) * 4);
        for (int x = -7; x <= 7; x++) {
            for (int z = -5; z <= 5; z++) {
                m.raw(x, -2, z, "dirt");
                if (Math.abs(x) == 7 || Math.abs(z) == 5) {
                    m.raw(x, -1, z, "coarse_dirt").raw(x, 0, z, x == 0 && z == 5 ? t + "_fence_gate[facing=south,in_wall=false,open=false,powered=false]" : t + "_fence");
                    if (Math.abs(x) == 7 && Math.abs(z) == 5) {
                        m.raw(x, 1, z, "lantern[hanging=false,waterlogged=false]");
                    }
                } else if (z == 0) {
                    m.raw(x, -1, z, "water[level=0]");
                } else if (x == 0) {
                    m.raw(x, -1, z, "dirt_path");
                } else {
                    int age = m.luck(x, 0, z, 73) < 0.75 ? 0 : 1;
                    String crop = crops[z < 0 ? one : two];
                    m.raw(x, -1, z, "farmland[moisture=7]").raw(x, 0, z, age == 0 ? crop : crop.replace("=7", "=5").replace("=3", "=2"));
                }
            }
        }
        m.raw(0, -1, 0, t + "_slab[type=top,waterlogged=true]");
        m.raw(-4, -1, -2, "coarse_dirt").raw(-4, 0, -2, t + "_fence").raw(-4, 1, -2, "hay_block[axis=y]").raw(-5, 1, -2, t + "_fence").raw(-3, 1, -2, t + "_fence").raw(-4, 2, -2, "carved_pumpkin[facing=south]");
        m.raw(1, 0, 4, "composter[level=4]").raw(-1, 0, 4, "barrel[facing=up,open=false]");
    }

    // ------------------------------------------------------------------------------------------------------------------- the harbour
    /**
     * A pier out into the sea (to the south, its landward end at z 0): planks on pairs of piles down to the bottom, a wider head, bollards, lamps, a
     * ladder down to the water, what was landed last. Its deck is level -1; the sea lies a block or two under it.
     */
    private static void pier(Mason m, House.Look look, long seed) {
        String t = look.timber;
        int l = 30;
        for (int z = 0; z <= l; z++) {
            int wide = z >= l - 7 ? 5 : 2;
            for (int x = -wide; x <= wide; x++) {
                boolean edge = Math.abs(x) == wide;
                m.raw(x, -1, z, edge ? "stripped_" + t + "_log[axis=z]" : m.luck(x, 0, z, 74) < 0.7 ? look.trim + "_planks" : m.luck(x, 1, z, 74) < 0.5 ? "oak_planks" : look.trim + "_slab[type=top,waterlogged=false]");
            }
            if (z % 5 == 0 || z == l) {
                for (int k = -1; k <= 1; k += 2) {
                    m.rawBox(wide * k, -14, z, wide * k, -2, z, t + "_log[axis=y]").raw(wide * k, 0, z, t + "_log[axis=y]");
                    if (z % 10 == 0) {
                        m.raw(wide * k, 1, z, t + "_fence").raw(wide * k, 2, z, "lantern[hanging=false,waterlogged=false]");
                    } else {
                        m.raw(wide * k, 1, z, t + "_slab[type=bottom,waterlogged=false]");
                    }
                }
                for (int x = -wide + 1; x < wide; x++) {
                    m.raw(x, -2, z, "stripped_" + t + "_log[axis=x]");
                }
            }
        }
        for (int y = -5; y <= -1; y++) {
            m.raw(3, y, 12, y < -1 ? "ladder[facing=east,waterlogged=false]" : "");
        }
        m.raw(3, l > 0 ? 0 : 0, l - 5, "barrel[facing=up,open=false]").raw(4, 0, l - 5, "barrel[facing=up,open=false]").raw(4, 0, l - 4, "barrel[facing=south,open=false]").raw(4, 1, l - 5, "barrel[facing=up,open=false]")
            .raw(-4, 0, l - 3, "hay_block[axis=x]").raw(-4, 0, l - 2, "white_wool").raw(-3, 0, l - 2, "barrel[facing=up,open=false]").raw(-1, 0, 7, "barrel[facing=up,open=false]").raw(1, 0, 18, "composter[level=0]")
            .raw(-2, 0, l - 6, "cobweb");
        m.raw(-2, 0, l - 6, "");
    }

    /** The harbour's crane: a timber house on a stone foot that turns, its jib out over the water, a crate on the hook. */
    private static void crane(Mason m, House.Look look) {
        String t = look.timber;
        m.box(-3, -5, -3, 3, -1, 3).rim(-4, -1, -4, 4, 4, false);
        for (int y = 0; y <= 5; y++) {
            for (int k = 0; k < 4; k++) {
                Mason g = m.at(0, 0, 0, k);
                g.raw(-2, y, -2, "stripped_" + t + "_log[axis=y]");
                for (int x = -1; x <= 1; x++) {
                    if (y == 2 || y == 5) {
                        g.raw(x, y, -2, "stripped_" + t + "_log[axis=x]");
                    } else if (y < 2 && k != 2) {
                        g.raw(x, y, -2, look.trim + "_planks");
                    } else if (y > 2 && x == 0 && k != 2) {
                        g.raw(x, y, -2, look.trim + "_fence");
                    }
                }
            }
        }
        for (int z = -3; z <= 3; z++) { // its roof, a gable of boards at both ends
            for (int i = 0; i < 3; i++) {
                m.raw(-3 + i, 5 + i, z, stairs(look.tile(m.luck(i, 6, z, 23)), "east", false)).raw(3 - i, 5 + i, z, stairs(look.tile(m.luck(-i, 6, z, 23)), "west", false));
            }
            m.raw(0, 7, z, look.ridge).raw(0, 8, z, look.roof[0] + "_slab[type=bottom,waterlogged=false]");
            if (Math.abs(z) == 2) {
                m.raw(-1, 6, z, look.trim + "_planks").raw(0, 6, z, look.trim + "_planks").raw(1, 6, z, look.trim + "_planks");
            }
        }
        for (int i = 0; i <= 8; i++) { // the jib and its stay
            m.raw(0, 4 + (i + 1) / 2, 2 + i, i % 2 == 0 ? "stripped_" + t + "_log[axis=z]" : stairs(t, "south", false));
            if (i % 2 == 1) {
                m.raw(0, 3 + (i + 1) / 2, 2 + i, stairs(t, "north", true));
            }
        }
        for (int y = 7; y >= 3; y--) {
            m.raw(0, y, 10, "chain[axis=y,waterlogged=false]");
        }
        m.raw(0, 2, 10, "barrel[facing=up,open=false]").raw(0, 1, 0, "stripped_" + t + "_log[axis=x]").raw(-1, 1, 0, look.trim + "_planks").raw(1, 1, 0, look.trim + "_planks").raw(1, 0, 1, "barrel[facing=up,open=false]").raw(0, 4, 0, "lantern[hanging=true,waterlogged=false]").raw(0, 5, 0, "stripped_" + t + "_log[axis=x]");
    }

    /** The harbour's light on its rocks: bands of white and the town's colour, a gallery, the lamp behind its glass. */
    private static void lighthouse(Mason m, House.Look look) {
        String t = look.timber;
        for (int y = -8; y < 0; y++) {
            int r = 7 - (y + 8) / 5;
            for (int x = -r - 1; x <= r + 1; x++) {
                for (int z = -r - 1; z <= r + 1; z++) {
                    if (eight(x, z) <= r + (m.luck(x, y, z, 75) < 0.35 ? 1 : 0)) {
                        m.b(x, y, z);
                    }
                }
            }
        }
        for (int y = 0; y <= 20; y++) {
            int r = y <= 6 ? 5 : y <= 13 ? 4 : 3;
            for (int x = -r; x <= r; x++) {
                for (int z = -r; z <= r; z++) {
                    int far = eight(x, z);
                    if (far == r) {
                        if (y < 2) {
                            m.b(x, y, z);
                        } else {
                            m.raw(x, y, z, y % 7 > 1 ? look.plaster(m.luck(x, y, z, 21)) : look.ridge);
                        }
                    } else if (far < r) {
                        if (y % 7 == 6) {
                            m.raw(x, y, z, look.trim + "_planks");
                        } else {
                            m.clear(x, y, z, x, y, z);
                        }
                    }
                }
            }
        }
        collar(m, 6, 0, false);
        collar(m, 5, 7, false);
        collar(m, 4, 14, false);
        for (int side = 0; side < 4; side++) {
            Mason g = m.at(0, 0, 0, side);
            for (int y = 3; y < 20; y += 7) {
                int r = y <= 6 ? 5 : y <= 13 ? 4 : 3;
                if (side == 2 && y == 3) {
                    continue;
                }
                g.raw(0, y, -r, "glass_pane").raw(0, y + 1, -r, "glass_pane").st(0, y - 1, -r - 1, Mason.SOUTH, true).sl(0, y + 2, -r - 1, true);
            }
        }
        m.clear(0, 0, 5, 0, 1, 6).raw(0, 0, 5, look.trim + "_door[facing=north,half=lower,hinge=left,open=false,powered=false]").raw(0, 1, 5, look.trim + "_door[facing=north,half=upper,hinge=left,open=false,powered=false]")
            .st(0, -1, 7, Mason.NORTH, false).b(0, -1, 6).b(-1, 0, 6).b(1, 0, 6).b(-1, 1, 6).b(1, 1, 6).st(-1, 2, 6, Mason.EAST, false).b(0, 2, 6).st(1, 2, 6, Mason.WEST, false);
        for (int y = 0; y <= 20; y++) {
            m.raw(0, y, -2, "ladder[facing=south,waterlogged=false]");
        }
        // the gallery and the lantern
        for (int x = -5; x <= 5; x++) {
            for (int z = -5; z <= 5; z++) {
                int far = eight(x, z);
                if (far <= 4 && !(x == 0 && z == -2)) {
                    m.b(x, 21, z);
                }
                if (far == 4) {
                    m.st(x, 20, z, inwards(x, z), true).raw(x, 22, z, "iron_bars");
                }
                if (far == 2 || far == 1 && false) {
                    m.b(x, 22, z).raw(x, 23, z, "glass").raw(x, 24, z, "glass").raw(x, 25, z, "stripped_" + t + "_log[axis=y]");
                }
            }
        }
        m.raw(0, 21, -2, "ladder[facing=south,waterlogged=false]").clear(0, 22, -2, 0, 24, -2).raw(0, 22, -2, "").b(0, 22, 0).raw(0, 23, 0, "shroomlight").raw(0, 24, 0, "shroomlight").raw(0, 25, 0, look.ridge);
        cap(m, look, 2, 26);
        m.raw(-2, 0, 1, "barrel[facing=up,open=false]").raw(2, 0, 1, "chest[facing=west,type=single,waterlogged=false]").raw(0, 5, 0, "lantern[hanging=true,waterlogged=false]").raw(0, 12, 0, "lantern[hanging=true,waterlogged=false]");
    }
}
