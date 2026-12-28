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
import static com.hexhaki.piece.ruin.VaultPlan.CZ;

import java.util.ArrayList;
import java.util.List;

/** The vaults of the old world whole (pure): what one sees of them from the island, and all that lies under it (VaultPlan, VaultHalls). */
public final class Vaults {
    private Vaults() {
    }

    private static double[] p(double... v) {
        return v;
    }

    /** The inside alone, of the vault built like {@code look} (0 the sun's, 1 the dragon's, 2 the sea's). */
    public static Sculpture inside(long seed, int look) {
        Sculpture s = new Sculpture(seed).worn(0.0, 0.2).dry(99);
        halls(s, seed, seed, of(look));
        return s;
    }

    /** What a vault built like {@code look} is made of. */
    static VaultHalls.Look of(int look) {
        return look == 0 ? VaultHalls.SUN : look == 1 ? VaultHalls.DRAGON : VaultHalls.SEA;
    }

    /** What glows in it, its carved stone, the dark of its eyes: states of the game. */
    public static String glow(int look) {
        return "minecraft:" + of(look).glow();
    }

    public static String carved(int look) {
        return "minecraft:" + of(look).carved();
    }

    /** One plate of a floor of plates, nine whole blocks: 0, 1 the two stones they are laid in by turns, 2 and 3 the same while they bear. */
    public static Mesh plate(int look, int which) {
        String[] at = new String[9];
        java.util.Arrays.fill(at, "minecraft:" + ((which & 1) == 0 ? of(look).door() : of(look).tile()));
        at[4] = (which & 2) != 0 ? glow(look) : carved(look);
        return Mesh.of(at, 0, 0, 0, 3, 1, 3);
    }

    /** A block of plate {@code p} as it lies in the floor: its middle or not, glowing or not. */
    public static String laid(int look, int p, boolean middle, boolean lit) {
        VaultHalls.Look k = of(look);
        return "minecraft:" + (middle ? lit ? k.glow() : k.carved() : (p % 5 + p / 5 & 1) == 0 ? k.door() : k.tile());
    }

    /** A bowl's fire. */
    public static String fire(boolean lit) {
        return "minecraft:" + VaultHalls.fire(lit);
    }

    /** A piece of its floors: one whole block. */
    public static Mesh chip(int look, int which) {
        VaultHalls.Look k = of(look);
        String b = which == 0 ? k.dark() : which == 1 ? k.door() : which == 2 ? k.tile() : k.inlay();
        return Mesh.of(new String[] {"minecraft:" + b}, 0, 0, 0, 1, 1, 1);
    }

    /** The vault built like {@code look}, its trials as {@code roll} deals them: everything but its three chambers is as {@code seed} alone has it. */
    static Sculpture whole(int look, long seed, long roll) {
        return look == 0 ? sun(seed, roll) : look == 1 ? dragon(seed, roll) : deep(seed, roll);
    }

    private static void halls(Sculpture s, long seed, long roll, VaultHalls.Look k) {
        new VaultHalls(Mason.on(s, seed, k.wall()), k, new VaultPlan(roll)).build();
    }

    /** The hill over a shaft, {@code h} high over its middle, wide enough to hide all that stands in it. */
    private static Shape hill(long seed, double h) {
        double a = 2.0 * Grain.at(seed, 1, 0, 3) - 1.0;
        double b = 2.0 * Grain.at(seed, 2, 0, 3) - 1.0;
        return Shape.join(6.0, Shape.egg(0, 0, CZ + 1, 27, h, 24), Shape.egg(-17 + 2 * a, -2, CZ + 7, 16, h * (0.62 + 0.08 * b), 17), Shape.egg(17 + 2 * b, -2, CZ + 5, 17, h * (0.56 + 0.1 * a), 17),
            Shape.egg(5 * a, -3, CZ - 9, 21, h * 0.5, 16)).rough(seed, 2.4, 8.0, null);
    }

    /** The round doorway: rings of stone set back one behind another, {@code n} of them, the outermost at z {@code n}. */
    private static void portal(Mason m, VaultHalls.Look k, int n) {
        Mason t = m.in(k.trim());
        for (int i = 0; i <= n; i++) {
            double r = VaultPlan.SEAL + i;
            for (int x = -9; x <= 9; x++) {
                for (int y = 0; y <= 14; y++) {
                    double d = Math.hypot(x, y - VaultPlan.SEAL_Y);
                    if (d >= r && d < r + 1.35) {
                        if (i % 2 == 1) {
                            m.raw(x, y, i, d < r + 0.5 && (x + y & 1) == 0 ? k.inlay() : k.carved());
                        } else {
                            t.b(x, y, i);
                        }
                    } else if (d < r && y >= 0) {
                        m.clear(x, y, i, x, y, i);
                    }
                }
            }
        }
    }

    // ------------------------------------------------------------------------------------------------------------- the sun's
    /** Two kings enthroned before a face of dressed stone, the laughing sun over the door between them, a crown of rays on the hill where the light goes in. */
    public static Sculpture sun(long seed) {
        return sun(seed, seed);
    }

    private static Sculpture sun(long seed, long roll) {
        VaultHalls.Look k = VaultHalls.SUN;
        Sculpture s = new Sculpture(seed).worn(0.06, 0.45).dry(0);
        Shape front = Shape.block(0, 20, 20, 21.5, 24, 20, 0.0);
        Shape flanks = Shape.join(3.0, Shape.egg(-27, -1, -7, 8.0, 21 + 3 * Grain.at(seed, 4, 0, 3), 13), Shape.egg(27, -1, -7, 8.0, 18 + 4 * Grain.at(seed, 5, 0, 3), 13)).rough(seed + 2, 1.8, 6.0, null);
        // its shoulder, close behind the dressed face and as high: nobody sees that from behind
        Shape shoulder = Shape.limb(p(-21, 14.0, -11), 9.0, p(21, 14.5, -11), 9.0).rough(seed + 4, 1.4, 5.0, null);
        s.add(Stone.ROCK, Shape.join(4.0, hill(seed, 27), flanks, shoulder).cut(0.0, front, Shape.drum(0, CZ, 21, 60, 4.4, 7.0)));
        // the dressed face, its edges lost in the hill
        s.add(Stone.PALE, Shape.block(0, 10, -3.5, 22, 13.5, 3.5, 0.0));
        // where the light goes in: a crown
        List<Shape> rays = new ArrayList<>();
        for (int i = 0; i < 16; i++) {
            double a = Math.PI * 2 * i / 16;
            double far = i % 2 == 0 ? 11.5 : 8.6;
            double up = i % 2 == 0 ? 35.0 : 31.0;
            rays.add(Shape.limb(p(Math.sin(a) * 5.4, 25.6, CZ + Math.cos(a) * 5.4), 1.5, p(Math.sin(a) * far, up, CZ + Math.cos(a) * far), 0.45));
        }
        s.add(Stone.MARBLE, Shape.drum(0, CZ, 20, 25.4, 7.4, 6.6).cut(0.0, Shape.drum(0, CZ, 15, 40, 4.0, 4.6)));
        s.add(Stone.GOLD, rays.toArray(new Shape[0]));
        s.add(Stone.GOLD, Shape.ring(0, 25.4, CZ, 5.6, 0.9));
        // the kings
        double way = Grain.at(seed, 3, 0, 3) < 0.5 ? 1 : -1;
        s.set(throned(seed), Turn.to(way * 14.0, 0, 6.5));
        Sculpture other = throned(seed + 1);
        other.lost(Shape.block(3, 25, 0, 14, 10.4, 12, 0.0).placed(Turn.NONE.roll(way * 9)));
        s.set(other, Turn.to(-way * 14.0, 0, 6.5));
        s.set(Relics.kingHead(seed + 1), Turn.to(-way * 9.5, 2.6, 19.0).sized(0.6).yaw(way * 24).roll(way * 82));
        Ruin.rubble(s, Stone.PALE, seed + 3, 9, -way * 14, 17, 7);
        // the hill has come down over a corner of the terrace
        Mason m = Mason.on(s, seed, Stone.PALE);
        face(m, k);
        portal(m, k, 2);
        Halls.sun(m, 0, 14, 0);
        court(m, k, seed);
        halls(s, seed, roll, k);
        s.bare(Shape.block(0, 14, 1, 7, 7, 3, 0.0), Shape.block(0, 3, 0, 5, 5, 5, 0.0));
        return s;
    }

    /** A king on his throne, his hands on his knees, about 31 high, his feet before z 5. */
    static Sculpture throned(long seed) {
        Sculpture s = new Sculpture(seed).worn(0.08, 0.4);
        s.add(Stone.PALE, Shape.block(0, 1.0, 1.0, 7.5, 1.0, 8.5, 0.0));
        s.add(Stone.GREY, Shape.block(0, 6.0, -2.5, 6.5, 4.0, 4.5, 0.0), Shape.block(0, 12.0, -6.0, 6.5, 10.0, 1.0, 0.0), Shape.block(0, 22.5, -6.0, 5.0, 0.5, 1.0, 0.0));
        s.add(Stone.GOLD, Shape.block(-6.0, 6.0, 2.0, 0.5, 4.0, 0.5, 0.0), Shape.block(6.0, 6.0, 2.0, 0.5, 4.0, 0.5, 0.0));
        // the lap, the shins, the feet: square, as kings were cut
        s.add(Stone.PALE, Shape.block(3.0, 10.5, 1.5, 2.0, 1.5, 4.5, 0.5).both(), Shape.block(3.0, 6.0, 4.5, 1.7, 4.0, 1.5, 0.5).both(), Shape.block(3.0, 2.75, 6.5, 1.8, 0.75, 2.5, 0.3).both());
        s.add(Stone.WHITE, Shape.block(0, 8.5, 4.5, 1.0, 3.5, 1.0, 0.0), Shape.block(0, 11.5, 1.5, 1.0, 0.5, 4.0, 0.0));
        // the trunk, the shoulders, the arms laid along the lap
        s.add(Stone.PALE, Shape.block(0, 13.5, -2.5, 3.5, 2.0, 2.0, 0.6), Shape.block(0, 17.0, -2.5, 4.5, 3.0, 2.5, 0.9), Shape.block(0, 18.8, -2.5, 6.8, 1.4, 1.9, 0.8), Shape.block(6.0, 15.2, -2.5, 1.2, 3.4, 1.4, 0.5).both(),
            Shape.block(5.2, 12.7, 0.6, 1.2, 0.9, 3.6, 0.4).both(), Shape.block(3.6, 12.6, 4.4, 1.6, 0.6, 1.2, 0.2).both());
        s.add(Stone.GOLD, Shape.block(0, 12.5, -0.5, 3.6, 0.5, 0.6, 0.0), Shape.block(0, 18.5, 0.2, 3.5, 1.5, 0.5, 0.0), Shape.block(0, 16.5, 0.2, 1.5, 0.5, 0.5, 0.0), Shape.block(5.2, 12.7, 2.0, 1.5, 1.2, 0.5, 0.0).both());
        s.set(Relics.kingHead(seed), Turn.to(0, 20.4, -2.0).sized(0.62));
        return s;
    }

    /** The face the door is cut in: a plinth, tall pilasters in pairs, a frieze under a heavy cornice. 44 wide, 23 high. */
    private static void face(Mason m, VaultHalls.Look k) {
        Mason t = m.in(k.trim());
        for (int x = -21; x <= 21; x++) {
            int a = Math.abs(x);
            boolean door = a <= 6;
            if (!door) {
                t.b(x, 0, 0).b(x, 1, 0).st(x, 2, 0, NORTH, false).st(x, 0, 1, NORTH, false);
            }
            boolean pilaster = a == 7 || a == 8 || a == 20 || a == 21;
            if (pilaster) {
                for (int y = 0; y <= 18; y++) {
                    if (y == 0 || y == 17) {
                        t.b(x, y, 1).b(x, y, 0);
                    } else {
                        t.raw(x, y, 0, k.pillar()).raw(x, y, 1, y == 9 ? k.inlay() : k.pillar());
                    }
                }
                t.st(x, 0, 2, NORTH, false).st(x, 17, 2, NORTH, true);
            } else if (!door) {
                // tall recesses behind the kings, a hood over each
                if (a > 9 && a < 19) {
                    m.clear(x, 3, -1, x, 14, -1);
                    if (a == 14) {
                        m.raw(x, 13, -2, k.inlay());
                    }
                    t.st(x, 15, -1, NORTH, true).st(x, 3, -1, NORTH, false);
                }
                t.st(x, 16, 0, NORTH, true);
            }
            // the frieze and the cornice
            t.b(x, 18, 0).b(x, 18, 1);
            m.raw(x, 19, 0, Math.floorMod(x, 3) == 0 ? k.inlay() : k.carved()).raw(x, 20, 0, Math.floorMod(x, 3) == 0 ? k.carved() : "cut_sandstone");
            t.b(x, 21, 0).st(x, 21, 1, NORTH, true).b(x, 22, 0).b(x, 22, 1).st(x, 22, 2, NORTH, true);
            t.sl(x, 23, 1, false).sl(x, 23, 0, false).sl(x, 23, 2, false);
            if (Math.floorMod(x, 4) == 0) {
                t.b(x, 23, 1).raw(x, 24, 1, k.inlay());
            }
        }
    }

    /** The terrace before the door, its steps, its fires, two needles where they begin. */
    private static void court(Mason m, VaultHalls.Look k, long seed) {
        Mason t = m.in(k.trim());
        Mason g = m.in(k.floor());
        for (int z = 1; z <= 22; z++) {
            for (int x = -5; x <= 5; x++) {
                double worn = Grain.soft(seed + 9, x / 3.0, 0, z / 3.0) + 0.05 * Math.max(0, z - 10);
                if (Math.abs(x) == 5) {
                    if (worn < 0.55) {
                        t.b(x, -1, z);
                    }
                } else if (worn < 0.62) {
                    if (x == 0 && z % 4 == 2) {
                        m.raw(x, -1, z, k.inlay());
                    } else {
                        g.b(x, -1, z);
                    }
                }
            }
        }
        for (int s = -1; s <= 1; s += 2) {
            Halls.brazier(t.at(s * 5, 0, 5, 0), 0, 0, 0, true);
            Halls.brazier(t.at(s * 5, 0, 13, 0), 0, 0, 0, false);
            // the needles, one of them broken
            Mason n = t.at(s * 6, 0, 22, 0);
            int h = Grain.at(seed, s, 7, 7) < 0.5 ? 11 : 6;
            for (int y = 0; y < h; y++) {
                for (int c = 0; c < 4 && y == 0; c++) {
                    n.st(c == 1 ? 1 : c == 3 ? -1 : 0, 0, c == 0 ? -1 : c == 2 ? 1 : 0, c + 2, false);
                }
                n.raw(0, y, 0, y % 4 == 3 ? k.carved() : k.pillar());
            }
            if (h == 11) {
                n.raw(0, h, 0, k.inlay()).raw(0, h + 1, 0, "lightning_rod[facing=up]");
            } else {
                n.st(0, h, 0, s > 0 ? EAST : WEST, false);
                n.raw(s * 2, 0, 1, k.pillar().replace("axis=y", "axis=z")).raw(s * 2, 0, 2, k.pillar().replace("axis=y", "axis=z")).raw(s * 2, 0, 3, k.pillar().replace("axis=y", "axis=z"));
            }
        }
    }

    // ------------------------------------------------------------------------------------------------------------- the dragon's
    /** A black crag that is a dragon: its head laid on the ground, its jaws held open by the door at the back of its throat, its horns over the hill. */
    public static Sculpture dragon(long seed) {
        return dragon(seed, seed);
    }

    private static Sculpture dragon(long seed, long roll) {
        VaultHalls.Look k = VaultHalls.DRAGON;
        Sculpture s = new Sculpture(seed).worn(0.08, 0.35).dry(0);
        double size = 2.1;
        Shape mouth = Shape.join(0.0, Shape.block(0, 3.0, 15.2, 3.4, 3.6, 15.0, 0.0), Shape.block(0, 3.5, 3.2, 5.4, 5.4, 3.2, 0.0));
        s.add(Stone.DARK, hill(seed, 27).cut(0.0, Shape.drum(0, CZ, 21, 60, 4.4, 7.0), Shape.block(0, 6, 8, 5.4, 7, 9.0, 0.0)));
        s.add(Stone.RED, Shape.drum(0, CZ, 20, 25.4, 7.0, 6.2).cut(0.0, Shape.drum(0, CZ, 15, 40, 4.0, 4.6)));
        Sculpture head = Idols.dragonHead(seed, Stone.DARK, Stone.RED);
        head.lost(Shape.block(0, -5.0, 6.0, 9, 3.4, 12, 0.0).cut(0.0, Shape.block(1.9, -3.0, 10.6, 1.2, 3.4, 1.4, 0.0).both()));
        s.set(head, Turn.to(0, 9.6, 1.0).sized(size));
        // the lower jaw, laid open on the ground: whoever comes walks in between its teeth
        for (int e = -1; e <= 1; e += 2) {
            s.add(Stone.DARK, Shape.join(1.0, Shape.limb(p(e * 6.4, 5.6, 1), 3.2, p(e * 6.4, 2.2, 12), 2.5), Shape.limb(p(e * 6.4, 2.2, 12), 2.5, p(e * 5.6, 1.0, 24), 2.0), Shape.limb(p(e * 5.6, 1.0, 24), 2.0, p(e * 4.4, 0.6, 27.5), 1.8)));
            List<Shape> teeth = new ArrayList<>();
            for (int i = 0; i < 7; i++) {
                double z = 8.5 + 2.9 * i;
                double y = 4.2 - 0.17 * (z - 8.5);
                teeth.add(Shape.limb(p(e * (6.2 - 0.05 * i), y - 0.8, z), 1.15, p(e * (5.7 - 0.05 * i), y + (i == 5 ? 5.4 : 2.6), z - 0.6), 0.3));
            }
            s.add(Stone.BONE, teeth.toArray(new Shape[0]));
        }
        s.lost(mouth);
        // a crest of blades up the hill to the light, claws laid out either side of the way in
        List<Shape> blades = new ArrayList<>();
        for (int i = 0; i < 6; i++) {
            double z = -4.0 - 4.0 * i;
            double y = 20.0 + 1.5 * i;
            blades.add(Shape.limb(p(0, y - 4, z), 2.0, p(0, y + 5.5 + (i & 1) * 1.6, z - 4.4), 0.4));
        }
        for (int i = 0; i < 10; i++) {
            double a = Math.PI * 2 * (i + 0.5) / 10;
            blades.add(Shape.limb(p(Math.sin(a) * 5.6, 25.0, CZ + Math.cos(a) * 5.6), 1.3, p(Math.sin(a) * 8.4, 31.0 + (i & 1) * 2.4, CZ + Math.cos(a) * 8.4), 0.4));
        }
        s.add(Stone.BONE, blades.toArray(new Shape[0]));
        for (int e = -1; e <= 1; e += 2) {
            Shape arm = Shape.join(1.2, Shape.limb(p(e * 20, 5, -6), 5.2, p(e * 19, 3.4, 5), 4.0), Shape.limb(p(e * 19, 3.4, 5), 4.0, p(e * 16.5, 2.4, 12), 3.0), Shape.egg(e * 16.5, 1.4, 13, 4.2, 2.8, 3.8));
            s.add(Stone.DARK, arm);
            for (int c = -1; c <= 1; c++) {
                s.add(Stone.DARK, Shape.limb(p(e * 16.5 + c * 2.6, 1.8, 15), 1.5, p(e * 16.0 + c * 3.4, 1.6, 19), 1.2));
                s.add(Stone.BONE, Shape.limb(p(e * 16.0 + c * 3.4, 1.8, 19.2), 1.1, p(e * 15.6 + c * 3.8, 0.0, 23.0), 0.4));
            }
        }
        Mason m = Mason.on(s, seed, Stone.DARK);
        portal(m, k, 1);
        // the way in over its tongue
        for (int z = 2; z <= 27; z++) {
            for (int x = -3; x <= 3; x++) {
                m.clear(x, 0, z, x, z < 12 ? 6 : 4, z);
                if (Math.abs(x) == 3) {
                    m.raw(x, -1, z, k.dark());
                } else {
                    m.raw(x, -1, z, x == 0 && z % 4 == 2 ? k.inlay() : "red_nether_bricks");
                }
            }
        }
        for (int e = -1; e <= 1; e += 2) {
            Halls.brazier(m.at(e * 10, 0, 28, 0), 0, 0, 0, true);
            Mason post = m.at(e * 5, 0, 32, 0);
            post.b(0, 0, 0);
            for (int c = 0; c < 4; c++) {
                post.st(c == 1 ? 1 : c == 3 ? -1 : 0, 0, c == 0 ? -1 : c == 2 ? 1 : 0, c + 2, false);
            }
            post.rawBox(0, 1, 0, 0, 5, 0, k.pillar()).raw(0, 6, 0, k.inlay()).raw(-e, 6, 0, k.pillar().replace("axis=y", "axis=x")).raw(-e, 5, 0, "lantern[hanging=true]");
        }
        halls(s, seed, roll, k);
        return s;
    }

    // ------------------------------------------------------------------------------------------------------------- the deep's
    /** An octopus of sea stone, big as a hill, sat down over the door it keeps: the light goes in through its crown, two of its arms lie either side of the way in. */
    public static Sculpture deep(long seed) {
        return deep(seed, seed);
    }

    private static Sculpture deep(long seed, long roll) {
        VaultHalls.Look k = VaultHalls.SEA;
        Sculpture s = new Sculpture(seed).worn(0.05, 0.3).dry(0);
        Shape light = Shape.drum(0, CZ, 21, 60, 4.4, 6.4);
        // the mantle over the shaft, the brow over the hall behind the door
        Shape body = Shape.join(5.0, Shape.egg(0, 13.0, CZ, 18.5, 15.5, 18.0), Shape.egg(0, 7.0, CZ, 21.0, 9.0, 20.0), Shape.egg(0, 8.0, -12, 13.5, 8.5, 12.0));
        s.add(Stone.SEA, body.cut(0.0, light, Shape.block(0, 6, 10, 8.4, 9, 12.0, 0.0)));
        // spots of darker stone over its back
        List<Shape> spots = new ArrayList<>();
        for (int i = 0; i < 16; i++) {
            double a = Math.PI * 2 * i / 16 + 0.3 * Grain.at(seed, i, 1, 8);
            double y = 10 + 13 * Grain.at(seed, i, 2, 8);
            double w = 18.5 * Math.sqrt(Math.max(0.0, 1.0 - Math.pow((y - 13.0) / 15.5, 2)));
            spots.add(Shape.ball(Math.sin(a) * w, y, CZ + Math.cos(a) * w, 1.6 + 1.6 * Grain.at(seed, i, 3, 8)));
        }
        s.paint(Stone.BRONZE, spots.toArray(new Shape[0]));
        // its eyes: heavy lids, a slit of dark across the gold
        for (int e = -1; e <= 1; e += 2) {
            Turn at = Turn.to(e * 9.0, 16.4, -6.2).yaw(e * 22);
            s.add(Stone.SEA, Shape.egg(0, 0, -1.4, 5.6, 5.2, 4.4).placed(at));
            s.add(Stone.GOLD, Shape.egg(0, -0.4, 1.6, 4.4, 3.6, 2.9).placed(at));
            s.paint(Stone.NIGHT, Shape.block(0, -0.5, 3.0, 2.2, 0.5, 3.0, 0.0).placed(at));
            s.add(Stone.SEA, Shape.limb(p(-4.6 * e, 3.4, 1.8), 1.3, p(4.6 * e, 4.4, 1.0), 1.4).placed(at));
        }
        // eight arms, their tips curled, suckers of pale stone along the side one sees
        double[] way = {30, 72, 112, 154, -30, -72, -112, -154};
        for (int i = 0; i < 8; i++) {
            double e = way[i] > 0 ? 1 : -1;
            double bend = 1.0 + 0.24 * (Grain.at(seed, i, 4, 8) - 0.5);
            double[][] rope;
            if (Math.abs(way[i]) < 40) {
                rope = new double[][] {{e * 10, 8, -10, 4.6}, {e * 15, 10.5, -2, 4.2}, {e * 18, 5.0, 7, 3.6}, {e * 16, 2.0, 15, 3.0}, {e * 11.5, 2.0, 20, 2.4}, {e * 8.6, 5.0, 21, 1.9}, {e * 9.6, 8.6, 20.4, 1.5}, {e * 12.6, 9.2, 20, 1.2}, {e * 13.6, 6.8, 20, 0.8}};
            } else {
                double a = Math.toRadians(way[i]);
                double[][] line = {{14, 8, 4.8}, {21, 8.6 * bend, 4.2}, {27, 3.4, 3.5}, {32, 1.8, 2.8}, {36, 3.0, 2.2}, {37.4, 6.6, 1.7}, {35.4, 8.8, 1.3}, {33.4, 7.4, 0.8}};
                rope = new double[line.length][];
                for (int q = 0; q < line.length; q++) {
                    double swing = a + e * 0.09 * q * (i % 2 == 0 ? 1 : -1) * bend;
                    rope[q] = p(Math.sin(swing) * line[q][0], line[q][1], CZ + 2 + Math.cos(swing) * line[q][0] * (Math.abs(way[i]) > 150 ? 0.84 : 1.0), line[q][2]);
                }
            }
            s.add(Stone.SEA, Shape.rope(rope, 6));
            List<Shape> cups = new ArrayList<>();
            for (int q = 1; q < rope.length - 1; q++) {
                for (int u = 0; u < 3; u++) {
                    double f = u / 3.0;
                    double[] o = rope[q];
                    double[] n = rope[q + 1];
                    double rr = o[3] + (n[3] - o[3]) * f;
                    double x = o[0] + (n[0] - o[0]) * f;
                    double y = o[1] + (n[1] - o[1]) * f;
                    double z = o[2] + (n[2] - o[2]) * f;
                    // towards the way in on the front arms, towards the south on the others
                    double sx = Math.abs(way[i]) < 40 ? -e * rr * 0.9 : 0.0;
                    double sz = Math.abs(way[i]) < 40 ? rr * 0.25 : rr * 0.9;
                    cups.add(Shape.ball(x + sx, y - rr * 0.2, z + sz, 0.45 + 0.24 * rr));
                }
            }
            s.paint(Stone.WHITE, cups.toArray(new Shape[0]));
        }
        // the crown it wears, and the light goes through
        s.add(Stone.WHITE, Shape.drum(0, CZ, 20, 28.0, 6.8, 6.4).cut(0.0, Shape.drum(0, CZ, 13, 40, 4.0, 4.6)));
        List<Shape> rays = new ArrayList<>();
        for (int i = 0; i < 8; i++) {
            double a = Math.PI * 2 * (i + 0.5) / 8;
            rays.add(Shape.limb(p(Math.sin(a) * 5.6, 28.0, CZ + Math.cos(a) * 5.6), 2.2, p(Math.sin(a) * 8.0, 34.6, CZ + Math.cos(a) * 8.0), 0.45));
        }
        s.add(Stone.GOLD, rays.toArray(new Shape[0]));
        s.add(Stone.GOLD, Shape.ring(0, 27.8, CZ, 5.6, 0.9));
        Mason m = Mason.on(s, seed, Stone.WHITE);
        porch(m, k);
        portal(m, k, 1);
        court(m, k, seed);
        halls(s, seed, roll, k);
        s.bare(Shape.block(0, 15, -4, 16, 7, 8, 0.0));
        return s;
    }

    /** The stone front under the octopus's brow: a pair of columns either side of the door, a gable over them. 17 wide, 14 high. */
    private static void porch(Mason m, VaultHalls.Look k) {
        Mason t = m.in(k.trim());
        m.box(-8, -2, -3, 8, 9, -1);
        for (int e = -1; e <= 1; e += 2) {
            for (int c = 0; c < 2; c++) {
                t.column(e * (6 + 2 * c), 0, 2 - c, 9, k.pillar(), true);
            }
        }
        for (int x = -9; x <= 9; x++) {
            t.b(x, 9, 0).b(x, 9, 1).b(x, 9, 2).st(x, 9, 3, NORTH, true).b(x, 10, 0);
            m.raw(x, 10, 1, Math.floorMod(x, 3) == 0 ? k.inlay() : k.carved());
            t.st(x, 10, 2, NORTH, false);
            int up = (9 - Math.abs(x)) / 2;
            for (int y = 0; y <= up; y++) {
                boolean edge = y == up;
                if (edge) {
                    t.b(x, 11 + y, 0).b(x, 11 + y, 1);
                    if ((9 - Math.abs(x)) % 2 == 1) {
                        t.sl(x, 12 + y, 0, false).sl(x, 12 + y, 1, false);
                    }
                } else {
                    m.b(x, 11 + y, 0);
                }
            }
        }
        m.raw(0, 12, 1, k.glow()).raw(-1, 12, 1, k.inlay()).raw(1, 12, 1, k.inlay()).raw(0, 13, 1, k.inlay());
    }
}
