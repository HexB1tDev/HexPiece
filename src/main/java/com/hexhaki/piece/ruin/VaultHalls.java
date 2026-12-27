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
import static com.hexhaki.piece.ruin.VaultPlan.EYE;
import static com.hexhaki.piece.ruin.VaultPlan.HALF;
import static com.hexhaki.piece.ruin.VaultPlan.HALL;
import static com.hexhaki.piece.ruin.VaultPlan.LEVEL;
import static com.hexhaki.piece.ruin.VaultPlan.RING;
import static com.hexhaki.piece.ruin.VaultPlan.WALL;

import com.hexhaki.piece.vault.Trials;

/** The inside of a vault (pure), laid block by block where VaultPlan has it, every eye and door shut as its builders left them. */
final class VaultHalls {
    /** What a vault is built of: its walls, what stands out from them, its floors; its carved stone, its pillars, what is laid into its floors, what glows, its lamps, the dark of its eyes, its door, the other plates of a floor of plates. */
    record Look(Stone wall, Stone trim, Stone floor, String carved, String pillar, String inlay, String glow, String lamp, String dark, String door, String tile) {
    }

    static final Look SUN = new Look(Stone.PALE, Stone.MARBLE, Stone.PALE, "chiseled_sandstone", "quartz_pillar[axis=y]", "gold_block", "shroomlight", "lantern", "polished_blackstone", "cut_sandstone", "smooth_quartz");
    static final Look DRAGON = new Look(Stone.DARK, Stone.ASH, Stone.ASH, "chiseled_stone_bricks", "stripped_mangrove_log[axis=y]", "raw_gold_block", "shroomlight", "lantern", "polished_blackstone", "polished_deepslate", "polished_andesite");
    static final Look SEA = new Look(Stone.SEA, Stone.WHITE, Stone.SEA, "chiseled_quartz_block", "quartz_pillar[axis=y]", "waxed_exposed_copper", "sea_lantern", "soul_lantern", "dark_prismarine", "polished_diorite", "prismarine_bricks");

    private final Mason m;
    private final Look k;
    private final VaultPlan plan;

    VaultHalls(Mason m, Look look, VaultPlan plan) {
        this.m = m.in(look.wall);
        this.k = look;
        this.plan = plan;
    }

    void build() {
        this.shaft();
        this.entry();
        for (int i = 0; i < 3; i++) {
            this.eye(i);
        }
        this.stair();
        // the floor over the stair where it goes on down: shut until the eye is open
        for (int i = 0; i < 2; i++) {
            java.util.List<java.util.List<int[]>> rings = VaultPlan.opening(i);
            for (int[] at : rings.get(rings.size() - 1)) {
                this.m.raw(at[0], at[1], at[2], this.k.door);
            }
        }
        for (int i = 0; i < 3; i++) {
            int[] at = VaultPlan.of(i, 0, 0, 0);
            Mason room = this.m.at(at[0], at[1], at[2], VaultPlan.QUARTER[i]);
            this.chamber(room, this.plan.trials[i]);
        }
        this.descent();
        this.hall();
        this.hoard();
        for (int[] at : VaultPlan.seal()) {
            this.m.raw(at[0], at[1], at[2], this.k.door);
        }
    }

    private String lamp(boolean hanging) {
        return this.k.lamp + "[hanging=" + hanging + "]";
    }

    /** A pillar's state laid along {@code axis}. */
    private String beam(String axis) {
        return this.k.pillar.replace("axis=y", "axis=" + axis);
    }

    /** The side of a block that looks away from the shaft's middle line. */
    private static int outward(double x, double z) {
        double dz = z - CZ;
        return Math.abs(x) > Math.abs(dz) ? x > 0 ? EAST : WEST : dz > 0 ? SOUTH : NORTH;
    }

    // ------------------------------------------------------------------------------------------------------------- the shaft
    /** How far the shaft's room reaches from its middle line at the height {@code y}. */
    static double room(int y) {
        return y <= 8 ? RING : y >= 22 ? 0.0 : RING * Math.sqrt(1.0 - (y - 8) * (y - 8) / 196.0);
    }

    private void shaft() {
        Mason t = this.m.in(this.k.trim);
        for (int y = LEVEL[2] - VaultPlan.THICK; y <= 23; y++) {
            double in = room(y);
            double out = y <= 8 ? WALL : Math.max(3.4, room(y - 2) + 2.4);
            for (int x = -16; x <= 16; x++) {
                for (int z = CZ - 16; z <= CZ + 16; z++) {
                    double r = VaultPlan.away(x, z);
                    if (r >= out) {
                        continue;
                    }
                    double a = VaultPlan.angle(x, z);
                    double off = Math.abs((a + 15.0) % 30.0 - 15.0) * Math.PI / 180.0 * r;
                    if (r < in) {
                        // twelve ribs run up the wall and meet round the light
                        if (off < 0.72 && r >= in - 1.0 && r > 2.6) {
                            t.raw(x, y, z, y % 13 == 0 ? this.k.carved : this.k.pillar);
                        } else {
                            this.m.clear(x, y, z, x, y, z);
                        }
                    } else if (r < 2.4 && y >= 20) {
                        this.m.raw(x, y, z, r < 1.6 ? "glass" : this.k.inlay);
                    } else if (Math.floorMod(y, 13) == 0 || y == 8) {
                        // a band of dressed stone at every eye's ceiling, a light in it between each two ribs
                        if (off > r * 0.262 - 0.62 && r < in + 1.0 && y > LEVEL[2]) {
                            this.m.raw(x, y, z, this.k.glow);
                        } else {
                            t.b(x, y, z);
                        }
                    } else {
                        this.m.b(x, y, z);
                    }
                }
            }
        }
    }

    /** The hall behind the door: a barrel vault between niches where its builders stand. */
    private void entry() {
        Mason t = this.m.in(this.k.trim);
        this.m.box(-6, -2, CZ + 13, 6, 9, -1);
        this.m.clear(-3, 0, CZ + 11, 3, 5, -1).clear(-2, 6, CZ + 11, 2, 6, -1);
        for (int z = CZ + 13; z <= -1; z++) {
            for (int s = -1; s <= 1; s += 2) {
                t.st(3 * s, 5, z, s > 0 ? EAST : WEST, true).st(2 * s, 6, z, s > 0 ? EAST : WEST, true);
                boolean rib = Math.floorMod(z, 4) == 0;
                if (rib) {
                    t.b(3 * s, 0, z).raw(3 * s, 1, z, this.k.pillar).raw(3 * s, 2, z, this.k.pillar).raw(3 * s, 3, z, this.k.pillar).b(3 * s, 4, z);
                    t.b(3 * s, 5, z);
                } else if (Math.floorMod(z, 4) == 2) {
                    this.m.clear(4 * s, 1, z, 4 * s, 3, z);
                    t.st(4 * s, 0, z, s > 0 ? EAST : WEST, false).st(4 * s, 4, z, s > 0 ? EAST : WEST, true);
                    this.m.raw(5 * s, 2, z, this.k.carved).raw(4 * s, 1, z, "decorated_pot").raw(4 * s, 1, z, this.lamp(false));
                }
            }
            t.raw(0, 7, z, Math.floorMod(z, 4) == 0 ? this.k.inlay : this.k.carved);
        }
        this.floor(this.m, -3, 3, CZ + 11, -1, -1);
    }

    /** A floor of slabs with a border and a line of inlay down it. */
    private void floor(Mason f, int x0, int x1, int z0, int z1, int y) {
        Mason g = f.in(this.k.floor);
        for (int x = x0; x <= x1; x++) {
            for (int z = z0; z <= z1; z++) {
                int edge = Math.min(Math.min(x - x0, x1 - x), Math.min(z - z0, z1 - z));
                if (edge == 0) {
                    f.raw(x, y, z, this.k.dark);
                } else if ((x + z & 3) == 0 && (x - z & 3) == 0 && edge > 1) {
                    f.raw(x, y, z, this.k.inlay);
                } else {
                    g.b(x, y, z);
                }
            }
        }
    }

    // ------------------------------------------------------------------------------------------------------------- the eyes
    /** Eye {@code i}, shut: a floor across the whole shaft, its iris and its pupil laid into it, a parapet round it. */
    private void eye(int i) {
        Mason t = this.m.in(this.k.trim);
        Mason g = this.m.in(this.k.floor);
        int y = LEVEL[i] - 1;
        for (int x = -13; x <= 13; x++) {
            for (int z = CZ - 13; z <= CZ + 13; z++) {
                double r = VaultPlan.away(x, z);
                if (r >= RING + 0.6) {
                    continue;
                }
                double a = VaultPlan.angle(x, z);
                int ray = (int) Math.floor(a / 15.0);
                if (r < 1.6) {
                    this.m.raw(x, y, z, "glass");
                } else if (r < 2.7) {
                    this.m.raw(x, y, z, this.k.inlay);
                } else if (r < 6.6) {
                    this.m.raw(x, y, z, (ray & 1) == 0 ? this.k.dark : this.k.carved);
                } else if (r < EYE - 1.0) {
                    this.m.raw(x, y, z, this.k.inlay);
                } else if (r < EYE) {
                    t.b(x, y, z);
                } else if (r >= RING - 1.0 && r < RING) {
                    this.m.raw(x, y, z, this.k.dark);
                } else {
                    g.b(x, y, z);
                }
                // from below: ribs that run in to the pupil
                if (r < 1.6) {
                    this.m.raw(x, y - 1, z, r < 0.5 ? this.k.glow : "glass");
                } else if (r < 2.7 || r >= EYE - 1.0 && r < EYE) {
                    t.b(x, y - 1, z);
                } else if (r < EYE - 1.0) {
                    this.m.raw(x, y - 1, z, (ray & 1) == 0 ? this.k.dark : this.k.door);
                } else {
                    g.b(x, y - 1, z);
                }
                // the parapet, open to the landing
                double from = Math.abs((a - VaultPlan.AT[i] % 360.0 + 540.0) % 360.0 - 180.0);
                boolean stair = VaultPlan.well(i, x, z) || i == 2 && Math.abs(a - 180.0) < 14.0;
                if (r >= EYE && r < EYE + 1.1 && from > 17.0 && !stair) {
                    boolean head = ((int) Math.round(a) + 360) % 45 < 5;
                    t.post(x, y + 1, z);
                    if (head) {
                        t.b(x, y + 1, z).raw(x, y + 2, z, this.lamp(false));
                    }
                }
            }
        }
    }

    // ------------------------------------------------------------------------------------------------------------- the stair
    /** The stair that winds down the shaft's wall from the door to the lowest eye, a parapet on its open side, a lamp in the wall at every turn of it. */
    private void stair() {
        Mason t = this.m.in(this.k.trim);
        Mason g = this.m.in(this.k.floor);
        for (int n = -1; n <= 2; n++) {
            for (int x = -13; x <= 13; x++) {
                for (int z = CZ - 13; z <= CZ + 13; z++) {
                    double r = VaultPlan.away(x, z);
                    if (r < EYE || r >= RING + 0.6) {
                        continue;
                    }
                    double c = VaultPlan.angle(x, z) + 360.0 * n;
                    double h = VaultPlan.stair(c);
                    boolean floor = h == LEVEL[0] || h == LEVEL[1] || h == LEVEL[2];
                    if (Double.isNaN(h) || floor) {
                        continue;
                    }
                    int y = (int) Math.floor(h);
                    boolean half = h > y;
                    int under = -999; // the floor it comes down to, where there is no room to walk under it
                    for (int l : LEVEL) {
                        if (h > l && h - l < 5.0) {
                            under = l;
                        }
                    }
                    if (r < RING) {
                        this.m.clear(x, y, z, x, y + 3, z);
                    }
                    boolean rim = r < EYE + 1.1;
                    if (rim) {
                        t.b(x, y, z);
                        t.sl(x, y + 1, z, false);
                    } else if (half) {
                        g.sl(x, y, z, false);
                    }
                    g.b(x, y - 1, z);
                    if (under > -999) {
                        for (int q = under; q < y - 1; q++) {
                            this.m.b(x, q, z);
                        }
                    } else if (rim) {
                        t.st(x, y - 2, z, outward(x, z), true);
                    } else {
                        t.b(x, y - 2, z);
                    }
                }
            }
        }
        // lamps in the wall, two steps over the stair, between the ribs
        for (int c = 15; c < 780; c += 30) {
            double h = VaultPlan.stair(c);
            double a = Math.toRadians(c);
            int y = (int) Math.floor(h);
            boolean chamber = false;
            for (double at : VaultPlan.AT) {
                chamber |= Math.abs(c - at) < 20;
            }
            if (chamber || Math.abs(c) < 14 || Math.abs(c - 360) < 14 && y > -8) {
                continue;
            }
            int x = (int) Math.round(-Math.sin(a) * 13.2);
            int z = CZ + (int) Math.round(Math.cos(a) * 13.2);
            int to = outward(x, z);
            this.m.raw(x, y + 2, z, this.lamp(false));
            t.st(x, y + 1, z, to, false).st(x, y + 3, z, to, true);
        }
    }

    // ------------------------------------------------------------------------------------------------------------- a chamber
    private void chamber(Mason f, VaultPlan.Trial trial) {
        Mason t = f.in(this.k.trim);
        int w = VaultPlan.ROOM;
        int d = VaultPlan.DEEP;
        int h = VaultPlan.HIGH;
        f.box(-w - 3, -2, -d - 3, w + 3, h + 2, 1);
        f.clear(-w, 0, -d, w, h - 1, -1);
        // the way in
        f.box(-3, -2, 1, 3, 7, 5).clear(-1, 0, 0, 1, 5, 6);
        for (int z = 0; z <= 5; z++) {
            t.st(-1, 5, z, WEST, true).st(1, 5, z, EAST, true);
            f.raw(0, -1, z, z == 3 ? this.k.glow : this.k.inlay).raw(-1, -1, z, this.k.dark).raw(1, -1, z, this.k.dark);
        }
        for (int q = 0; q < 4; q++) {
            this.side(f.at(0, 0, -9, q), q);
        }
        // the ceiling: beams that cross, a carved stone in every coffer
        for (int x = -w; x <= w; x++) {
            for (int z = -d; z <= -1; z++) {
                int u = x;
                int v = z + 9;
                boolean along = Math.floorMod(u, 4) == 0;
                boolean across = Math.floorMod(v, 4) == 0;
                if (along || across) {
                    t.b(x, h, z);
                    if (Math.abs(u) < 7 && Math.abs(v) < 7) {
                        t.sl(x, h - 1, z, true);
                    }
                } else if (Math.floorMod(u, 4) == 2 && Math.floorMod(v, 4) == 2) {
                    f.raw(x, h, z, Math.abs(u) == 2 && Math.abs(v) == 2 ? this.k.glow : this.k.carved);
                }
            }
        }
        for (int x = -4; x <= 4; x += 8) {
            for (int z = -13; z <= -5; z += 8) {
                t.b(x, h - 1, z);
                f.raw(x, h - 2, z, "chain[axis=y]").raw(x, h - 3, z, this.lamp(true));
            }
        }
        // the floor: a border, and what the chamber is laid into the middle
        Mason g = f.in(this.k.floor);
        for (int x = -w; x <= w; x++) {
            for (int z = -d; z <= -1; z++) {
                int u = Math.abs(x);
                int v = Math.abs(z + 9);
                int edge = Math.max(u, v);
                if (edge == 8) {
                    f.raw(x, -1, z, this.k.dark);
                } else if (edge == 7) {
                    t.b(x, -1, z);
                } else if (u + v == 7) {
                    f.raw(x, -1, z, this.k.inlay);
                } else {
                    g.b(x, -1, z);
                }
            }
        }
        this.crystal(f);
        switch (trial) {
            case KINGS -> this.kings(f);
            case BELLS -> this.bells(f);
            case STONES -> this.stones(f);
            case FIRES -> this.fires(f);
            case MIRRORS -> this.mirrors(f);
        }
    }

    /** Four square stones for the kings to stand on (vault/VaultPiece), a table with words between them. */
    private void kings(Mason f) {
        Mason t = f.in(this.k.trim);
        for (int[] at : Trials.Kings.AT) {
            for (int x = -1; x <= 1; x++) {
                for (int z = -1; z <= 1; z++) {
                    if (x == 0 && z == 0) {
                        t.b(at[0], 0, at[1]);
                    } else if (x != 0 && z != 0) {
                        t.sl(at[0] + x, 0, at[1] + z, false);
                    } else {
                        t.st(at[0] + x, 0, at[1] + z, x == 0 ? z < 0 ? SOUTH : NORTH : x < 0 ? EAST : WEST, false);
                    }
                    f.raw(at[0] + x, -1, at[1] + z, this.k.dark);
                }
            }
        }
        f.raw(0, 0, -9, "lectern[facing=south,has_book=false,powered=false]");
        for (int s = -1; s <= 1; s += 2) {
            f.raw(s, 0, -9, "candle[candles=3,lit=true,waterlogged=false]");
        }
    }

    /** Four bells on chains (vault/VaultPiece), a drum before them. */
    private void bells(Mason f) {
        Mason t = f.in(this.k.trim);
        for (int[] at : Trials.Bells.AT) {
            f.clear(at[0], 1, at[1], at[0], VaultPlan.HIGH - 1, at[1]);
            for (int y = 4; y < VaultPlan.HIGH; y++) {
                f.raw(at[0], y, at[1], "chain[axis=y]");
            }
            f.raw(at[0], -1, at[1], this.k.dark);
            for (int c = 0; c < 4; c++) {
                f.raw(at[0] + (c == 1 ? 1 : c == 3 ? -1 : 0), -1, at[1] + (c == 0 ? -1 : c == 2 ? 1 : 0), this.k.inlay);
            }
        }
        int x = Trials.Bells.DRUM[0];
        int z = Trials.Bells.DRUM[1];
        for (int c = 0; c < 4; c++) {
            t.st(x + (c == 1 ? 1 : c == 3 ? -1 : 0), 0, z + (c == 0 ? -1 : c == 2 ? 1 : 0), c + 2, false);
        }
        f.raw(x, 0, z, this.k.pillar).raw(x, 1, z, "note_block[instrument=harp,note=0,powered=false]");
    }

    /** The plates over their pit, a ladder out of it by the door. */
    private void stones(Mason f) {
        Mason t = f.in(this.k.trim);
        int pit = Trials.Stones.PIT;
        int back = Trials.Stones.Z0 - Trials.Stones.ROWS * Trials.Stones.SIDE + 1;
        f.box(-10, -pit - 3, back - 2, 10, -2, 1);
        f.clear(-7, -pit - 1, back, 7, -2, Trials.Stones.Z0).clear(-7, -pit - 1, -3, -7, -1, -2);
        for (int y = -pit - 1; y <= -1; y++) {
            f.raw(-7, y, -2, "ladder[facing=north,waterlogged=false]");
        }
        // the landings are laid whole, the plates apart from each other by their seams
        for (int p = 0; p < Trials.Stones.COLUMNS * Trials.Stones.ROWS; p++) {
            plate(f, this.k, p, false);
        }
        for (int x = -7; x <= 7; x++) {
            for (int z = back; z <= Trials.Stones.Z0; z++) {
                double l = Grain.at(this.plan.seed + 51, x, 3, z);
                if (l < 0.1) {
                    f.raw(x, -pit - 1, z, l < 0.04 ? "skeleton_skull[rotation=" + (int) (l * 390) + "]" : l < 0.07 ? "bone_block[axis=x]" : "cobweb");
                }
            }
        }
        for (int s = -1; s <= 1; s += 2) {
            for (int z = back + 2; z < Trials.Stones.Z0; z += 4) {
                f.clear(8 * s, -4, z, 8 * s, -3, z).raw(8 * s, -4, z, this.lamp(false));
            }
        }
        t.st(-6, 0, -2, WEST, false).st(-7, 0, -3, SOUTH, false);
    }

    /** Plate {@code p} as it lies, or as it glows once it bears. */
    static void plate(Mason f, Look k, int p, boolean lit) {
        int[] at = Trials.Stones.corner(p);
        for (int x = 0; x < Trials.Stones.SIDE; x++) {
            for (int z = 0; z < Trials.Stones.SIDE; z++) {
                f.raw(at[0] + x, -1, at[1] - z, x == 1 && z == 1 ? lit ? k.glow : k.carved : (p % Trials.Stones.COLUMNS + p / Trials.Stones.COLUMNS & 1) == 0 ? k.door : k.tile);
            }
        }
    }

    /** Nine bowls on low feet. */
    private void fires(Mason f) {
        Mason t = f.in(this.k.trim);
        int begun = Trials.start(VaultPlan.Trial.FIRES, this.plan.seed)[0];
        for (int i = 0; i < 9; i++) {
            int[] at = Trials.Fires.at(i);
            for (int c = 0; c < 4; c++) {
                int dx = c == 1 ? 1 : c == 3 ? -1 : 0;
                int dz = c == 0 ? -1 : c == 2 ? 1 : 0;
                t.st(at[0] + dx, 0, at[1] + dz, c + 2, true);
                f.raw(at[0] + dx, -1, at[1] + dz, this.k.dark);
            }
            f.raw(at[0], -1, at[1], this.k.dark).raw(at[0], 0, at[1], this.k.inlay).raw(at[0], 1, at[1], fire((begun >> i & 1) != 0));
        }
    }

    static String fire(boolean lit) {
        return "campfire[facing=south,lit=" + lit + ",signal_fire=false,waterlogged=false]";
    }

    /** The stands of the mirrors, the pillars between them, the hole the ray comes in by and the stone it is to strike. */
    private void mirrors(Mason f) {
        Mason t = f.in(this.k.trim);
        Trials.Mirrors of = Trials.Mirrors.of(this.plan.seed);
        for (int c = 0; c < Trials.Mirrors.N; c++) {
            for (int w = 0; w < Trials.Mirrors.N; w++) {
                int[] at = Trials.Mirrors.at(c, w);
                int what = of.node[w * Trials.Mirrors.N + c];
                f.raw(at[0], -1, at[1], what == Trials.Mirrors.NONE ? this.k.dark : this.k.inlay);
                if (what == Trials.Mirrors.MIRROR) {
                    t.post(at[0], 0, at[1]);
                } else if (what == Trials.Mirrors.PILLAR) {
                    f.clear(at[0], 0, at[1], at[0], VaultPlan.HIGH - 1, at[1]);
                    t.b(at[0], 0, at[1]).b(at[0], VaultPlan.HIGH - 1, at[1]);
                    for (int y = 1; y < VaultPlan.HIGH - 1; y++) {
                        f.raw(at[0], y, at[1], y == 4 ? this.k.inlay : this.k.pillar);
                    }
                }
            }
        }
        int z = Trials.Mirrors.at(0, of.row)[1];
        f.raw(-9, 0, z, this.k.inlay).raw(-9, 1, z, this.k.glow).raw(-9, 2, z, this.k.inlay).raw(-8, 0, z, this.k.pillar);
        t.clear(-8, 1, z, -8, 1, z).st(-8, 2, z, WEST, true);
        f.raw(0, 1, -VaultPlan.DEEP - 2, this.k.dark).raw(-1, 1, -VaultPlan.DEEP - 2, this.k.inlay).raw(1, 1, -VaultPlan.DEEP - 2, this.k.inlay).raw(0, 2, -VaultPlan.DEEP - 2, this.k.inlay);
        f.clear(0, 0, -VaultPlan.DEEP - 1, 0, 1, -VaultPlan.DEEP - 1);
        t.sl(0, 0, -VaultPlan.DEEP - 1, false);
    }

    /** One of a chamber's four walls, seen from its middle: pilasters, a plinth, niches between them, a cornice under the ceiling. {@code q}: 0 the far one, 2 the one with the door. */
    private void side(Mason f, int q) {
        Mason t = f.in(this.k.trim);
        for (int x = -8; x <= 8; x++) {
            int at = Math.floorMod(x, 4);
            boolean way = q == 2 && Math.abs(x) <= 1;
            boolean shrine = q == 0 && Math.abs(x) <= 2;
            if (at == 0 && !way && !shrine) {
                t.b(x, 0, -8).raw(x, 1, -8, this.k.pillar).raw(x, 2, -8, this.k.pillar).raw(x, 3, -8, this.k.pillar).raw(x, 4, -8, this.k.pillar).b(x, 5, -8);
                t.b(x, 6, -8).st(x, 6, -7, NORTH, true).b(x, 7, -7);
                continue;
            }
            if (!way && !shrine) {
                t.st(x, 0, -8, NORTH, false);
                f.clear(x, 1, -9, x, 4, -9);
                if (at == 2) {
                    f.raw(x, 1, -9, this.lamp(false)).raw(x, 3, -10, this.k.carved);
                    t.b(x, 5, -9).st(x, 4, -9, NORTH, true);
                } else {
                    t.st(x, 1, -9, NORTH, false).st(x, 4, -9, at == 1 ? WEST : EAST, true);
                }
            }
            t.st(x, 6, -8, NORTH, true).b(x, 7, -8).st(x, 7, -7, NORTH, true);
        }
        if (q == 2) {
            // the door's posts, its lintel, a carved stone over it
            for (int s = -1; s <= 1; s += 2) {
                t.b(2 * s, 0, -8).raw(2 * s, 1, -8, this.k.pillar).raw(2 * s, 2, -8, this.k.pillar).raw(2 * s, 3, -8, this.k.pillar).raw(2 * s, 4, -8, this.k.pillar).b(2 * s, 5, -8);
                t.b(2 * s, 1, -9).b(2 * s, 2, -9).b(2 * s, 3, -9).b(2 * s, 4, -9);
                t.st(s, 5, -8, s > 0 ? EAST : WEST, true);
            }
            t.raw(0, 6, -8, this.k.inlay);
        }
    }

    /** What a chamber gives its light from: a round window of stone in the far wall, dark until the trial is done. */
    private void crystal(Mason f) {
        Mason t = f.in(this.k.trim);
        int z = -VaultPlan.DEEP - 1;
        f.clear(-2, 0, z, 2, 5, z);
        for (int s = -1; s <= 1; s += 2) {
            t.b(2 * s, 0, z).raw(2 * s, 1, z, this.k.pillar).raw(2 * s, 2, z, this.k.pillar).raw(2 * s, 3, z, this.k.pillar).raw(2 * s, 4, z, this.k.pillar).st(2 * s, 5, z, s > 0 ? EAST : WEST, true);
        }
        for (int x = -1; x <= 1; x++) {
            t.st(x, 0, z, NORTH, false).b(x, 1, z - 1).b(x, 2, z - 1);
            for (int y = 3; y <= 5; y++) {
                f.raw(x, y, z - 1, x == 0 && y == 4 ? this.k.dark : (x + y & 1) == 0 ? this.k.carved : this.k.inlay);
            }
        }
    }

    // ------------------------------------------------------------------------------------------------------------- down to the guardian
    /** From the lowest eye north through the wall, down one flight to the east, back west down another, and into the hall from the north. */
    private void descent() {
        Mason t = this.m.in(this.k.trim);
        int top = LEVEL[2];
        int mid = top - 9;
        int z0 = CZ - 22;
        this.m.box(-3, top - 2, z0 - 2, 3, top + 6, CZ - 13).box(-3, HALL - 2, z0 - 7, 16, top + 6, z0 + 3);
        this.m.clear(-1, top, z0 - 1, 1, top + 3, CZ - 12);
        // the flights: from x 2 to 10 on z0, back on z0 - 4
        for (int i = 0; i < 9; i++) {
            for (int k = -1; k <= 1; k++) {
                int x = 2 + i;
                int y = top - 1 - i;
                this.m.clear(x, y + 1, z0 + k, x, y + 5, z0 + k);
                t.st(x, y, z0 + k, WEST, false);
                int xx = 10 - i;
                int yy = mid - 1 - i;
                this.m.clear(xx, yy + 1, z0 - 4 + k, xx, yy + 5, z0 - 4 + k);
                t.st(xx, yy, z0 - 4 + k, EAST, false);
            }
            if (i % 4 == 2) {
                this.m.raw(2 + i, top - i + 1, z0 + 2, this.lamp(false)).raw(10 - i, mid - i + 1, z0 - 6, this.lamp(false));
                t.st(2 + i, top - i + 2, z0 + 2, SOUTH, true).st(10 - i, mid - i + 2, z0 - 6, NORTH, true);
            }
        }
        this.m.clear(11, mid, z0 - 5, 13, mid + 4, z0 + 1);
        this.floor(this.m, 11, 13, z0 - 5, z0 + 1, mid - 1);
        this.m.raw(14, mid + 1, z0 - 2, this.lamp(false));
        t.st(14, mid + 2, z0 - 2, EAST, true).st(14, mid, z0 - 2, EAST, false);
        this.m.clear(-1, HALL, z0 - 5, 1, HALL + 4, CZ - HALF);
        this.floor(this.m, -1, 1, z0 - 5, CZ - HALF, HALL - 1);
        this.floor(this.m, -1, 1, z0 - 1, CZ - 13, top - 1);
        this.m.raw(-2, HALL + 1, z0 - 4, this.lamp(false)).raw(-2, HALL + 1, z0, this.lamp(false)).raw(-2, top + 1, z0, this.lamp(false));
        this.m.raw(0, top - 1, CZ - 16, this.k.glow);
        for (java.util.List<int[]> row : VaultPlan.gate()) {
            for (int[] at : row) {
                this.m.raw(at[0], at[1], at[2], at[0] == 0 && at[1] == top + 2 ? this.k.carved : this.k.door);
            }
        }
        for (int s = -1; s <= 1; s += 2) {
            t.box(2 * s, top, CZ - 13, 2 * s, top + 3, CZ - 13).st(s, top + 4, CZ - 13, s > 0 ? WEST : EAST, false);
        }
        t.box(-2, top + 4, CZ - 13, 2, top + 4, CZ - 13).raw(0, top + 4, CZ - 13, this.k.inlay);
    }

    /** Whether (x, z), from the hall's middle, is in it at the height {@code y} over its floor. */
    static boolean hall(int x, int z, int y) {
        int a = Math.abs(x);
        int b = Math.abs(z);
        double r = Math.hypot(x, z);
        return a <= HALF && b <= HALF && a + b <= HALF + 9 && (y <= 9 || r < HALF + 0.5 - 0.55 * Math.pow(y - 9, 1.6));
    }

    private void hall() {
        Mason t = this.m.in(this.k.trim);
        Mason f = this.m.at(0, HALL, CZ, 0);
        Mason g = f.in(this.k.floor);
        Mason tr = f.in(this.k.trim);
        int high = LEVEL[2] - VaultPlan.THICK - HALL;
        for (int y = -2; y < high; y++) {
            for (int x = -HALF - 3; x <= HALF + 3; x++) {
                for (int z = -HALF - 3; z <= HALF + 3; z++) {
                    if (y >= 0 && hall(x, z, y)) {
                        f.clear(x, y, z, x, y, z);
                    } else if (Math.abs(x) + Math.abs(z) <= HALF + 14) {
                        if (y == 9 || y == 0) {
                            tr.b(x, y, z);
                        } else {
                            f.b(x, y, z);
                        }
                    }
                }
            }
        }
        // its floor: rings and rays about the dais
        for (int x = -HALF; x <= HALF; x++) {
            for (int z = -HALF; z <= HALF; z++) {
                if (!hall(x, z, 0)) {
                    continue;
                }
                double r = Math.hypot(x, z);
                int ray = (int) Math.floor((Math.toDegrees(Math.atan2(x, z)) + 360.0 + 7.5) / 15.0);
                if (r >= 6.5 && r < 7.5 || r >= 11.5 && r < 12.5) {
                    // lights let into the outer ring between the columns, and into the inner one before the dais
                    double turn = Math.toDegrees(Math.atan2(x, z)) + 360.0;
                    double off = Math.abs((turn + 15.0) % 30.0 - 15.0) * Math.PI / 180.0 * r;
                    f.raw(x, -1, z, off < 0.5 ? this.k.glow : this.k.inlay);
                } else if (r < 11.5 && r >= 7.5) {
                    f.raw(x, -1, z, (ray & 1) == 0 ? this.k.dark : this.k.door);
                } else if (r >= 16.5) {
                    f.raw(x, -1, z, this.k.dark);
                } else {
                    g.b(x, -1, z);
                }
            }
        }
        // the dais, two steps up
        for (int x = -5; x <= 5; x++) {
            for (int z = -5; z <= 5; z++) {
                double r = Math.hypot(x, z);
                if (r < 5.4 && r >= 4.4) {
                    tr.sl(x, 0, z, false);
                } else if (r < 4.4) {
                    if (r < 1.5) {
                        f.raw(x, 0, z, this.k.inlay);
                    } else {
                        tr.b(x, 0, z);
                    }
                }
            }
        }
        // twelve columns, a ring of stone over them, a bowl of light on every other foot
        for (int i = 0; i < 12; i++) {
            double a = Math.PI * 2.0 * (i + 0.5) / 12.0;
            int cx = (int) Math.round(Math.sin(a) * 13.8);
            int cz = (int) Math.round(Math.cos(a) * 13.8);
            for (int y = 0; y <= 9; y++) {
                boolean end = y == 0 || y >= 8;
                for (int s = 0; s < 4; s++) {
                    int dx = s == 1 ? 1 : s == 3 ? -1 : 0;
                    int dz = s == 0 ? -1 : s == 2 ? 1 : 0;
                    if (y == 1) {
                        tr.st(cx + dx, y, cz + dz, s + 2, false);
                    } else if (y == 7) {
                        tr.st(cx + dx, y, cz + dz, s + 2, true);
                    } else if (end) {
                        tr.b(cx + dx, y, cz + dz);
                    }
                    if (end) {
                        tr.b(cx + (s == 0 || s == 3 ? -1 : 1), y, cz + (s < 2 ? -1 : 1));
                    }
                }
                f.raw(cx, y, cz, y == 4 ? this.k.inlay : this.k.pillar);
            }
        }
        for (int x = -HALF; x <= HALF; x++) {
            for (int z = -HALF; z <= HALF; z++) {
                double r = Math.hypot(x, z);
                if (r >= 12.9 && r < 14.9) {
                    // the ring of stone on the columns carries lights on its back: the vault over it is lit from there
                    double turn = Math.toDegrees(Math.atan2(x, z)) + 360.0;
                    if (r >= 13.7 && Math.abs((turn + 15.0) % 30.0 - 15.0) * Math.PI / 180.0 * r < 0.8) {
                        f.raw(x, 10, z, this.k.glow);
                    } else {
                        tr.b(x, 10, z);
                    }
                    if (r < 13.7) {
                        tr.st(x, 9, z, outward(x, z + CZ), true);
                    }
                }
            }
        }
        // the walls: pilasters, tall niches between them, lamps in the niches
        for (int q = 0; q < 4; q++) {
            Mason s = f.at(0, 0, 0, q);
            Mason st = s.in(this.k.trim);
            for (int x = -9; x <= 9; x++) {
                int at = Math.floorMod(x, 6);
                boolean way = Math.abs(x) <= 3 && (q & 1) == 0;
                if (at == 3 && !way) {
                    st.b(x, 0, -HALF).b(x, 8, -HALF).b(x, 9, -HALF + 1).st(x, 8, -HALF + 1, NORTH, true);
                    for (int y = 1; y < 8; y++) {
                        s.raw(x, y, -HALF, this.k.pillar);
                    }
                } else {
                    if (!way) {
                        s.clear(x, 1, -HALF - 1, x, 6, -HALF - 1);
                        st.st(x, 0, -HALF, NORTH, false);
                        if (at == 0) {
                            s.raw(x, 1, -HALF - 1, this.lamp(false)).raw(x, 3, -HALF - 2, this.k.carved).raw(x, 4, -HALF - 2, this.k.inlay).raw(x, 5, -HALF - 2, this.k.carved);
                        }
                        st.st(x, 6, -HALF - 1, at == 2 ? EAST : at == 4 ? WEST : NORTH, true);
                    }
                    st.st(x, 8, -HALF, NORTH, true).b(x, 9, -HALF);
                }
            }
            for (int e = -1; e <= 1 && (q & 1) == 0; e += 2) {
                for (int y = 0; y <= 6; y++) {
                    s.raw(3 * e, y, -HALF, y == 0 || y == 6 ? this.k.carved : this.k.pillar);
                }
                st.st(2 * e, 6, -HALF, e > 0 ? EAST : WEST, true).st(e, 6, -HALF, e > 0 ? EAST : WEST, true);
            }
            // the slanting corners: a fire bowl before each
            for (int y = 0; y < 1; y++) {
                st.b(12, 0, -12).post(12, 1, -12);
                for (int c = 0; c < 4; c++) {
                    st.st(12 + (c == 1 ? 1 : c == 3 ? -1 : 0), 2, -12 + (c == 0 ? -1 : c == 2 ? 1 : 0), c + 2, true);
                }
                s.raw(12, 2, -12, this.k.dark).raw(12, 3, -12, "campfire[facing=south,lit=true,signal_fire=false]");
            }
        }
        // the way in from the stair, and the way on to what he guards, through the wall
        f.clear(-1, 0, -HALF - 5, 1, 4, -HALF);
        this.floor(f, -1, 1, -HALF - 5, -HALF, -1);
        t.b(0, HALL - 1, CZ);
    }

    // ------------------------------------------------------------------------------------------------------------- what he guards
    private void hoard() {
        int z0 = CZ + HALF + 5;
        Mason f = this.m.at(0, HALL, z0, 0);
        Mason t = f.in(this.k.trim);
        f.box(-11, -2, -4, 11, 9, 15);
        f.clear(-8, 0, 0, 8, 6, 12).clear(-6, 7, 1, 6, 7, 11);
        f.clear(-2, 0, -5, 2, 4, 0);
        this.floor(f, -8, 8, 0, 12, -1);
        this.floor(f, -2, 2, -5, -1, -1);
        f.raw(0, -1, -4, this.k.glow).raw(0, -1, 3, this.k.glow).raw(-6, 7, 9, this.k.glow).raw(6, 7, 9, this.k.glow);
        for (java.util.List<int[]> row : VaultPlan.hoard()) {
            for (int[] at : row) {
                this.m.raw(at[0], at[1], at[2], at[0] == 0 && at[1] == HALL + 2 ? this.k.inlay : Math.abs(at[0]) == 2 ? this.k.carved : this.k.door);
            }
        }
        for (int x = -8; x <= 8; x++) {
            for (int s = 0; s < 2; s++) {
                int z = s == 0 ? 0 : 12;
                int to = s == 0 ? NORTH : SOUTH;
                boolean way = s == 0 && Math.abs(x) <= 2;
                if (Math.floorMod(x, 4) == 0 && !way) {
                    t.b(x, 0, z).rawBox(x, 1, z, x, 4, z, this.k.pillar).b(x, 5, z);
                }
                t.st(x, 6, z, to, true);
            }
        }
        for (int z = 1; z < 12; z++) {
            for (int s = -1; s <= 1; s += 2) {
                if (Math.floorMod(z, 4) == 0 || z == 12) {
                    t.b(8 * s, 0, z).rawBox(8 * s, 1, z, 8 * s, 4, z, this.k.pillar).b(8 * s, 5, z);
                } else if (Math.floorMod(z, 4) == 2) {
                    f.clear(9 * s, 1, z, 9 * s, 3, z).raw(9 * s, 1, z, this.lamp(false)).raw(10 * s, 2, z, this.k.carved);
                }
                t.st(8 * s, 6, z, s > 0 ? EAST : WEST, true);
            }
        }
        // gold in heaps against the walls, higher towards the corners, chests half sunk in it
        long seed = this.plan.seed + 41;
        for (int x = -7; x <= 7; x++) {
            for (int z = 1; z <= 11; z++) {
                double far = Math.min(Math.hypot(Math.abs(x) - 7.5, z - 11.5), Math.hypot(Math.abs(x) - 7.5, z - 5.0) + 1.6);
                double tall = 3.4 - 0.72 * far + 1.1 * Grain.soft(seed, x / 2.2, 0, z / 2.2);
                if (Math.abs(x) <= 1 && z < 11 || Math.hypot(x, z - 7) < 3.2) {
                    continue;
                }
                for (int y = 0; y < tall && y < 4; y++) {
                    double l = Grain.at(seed + 1, x, y, z);
                    f.raw(x, y, z, y + 1 >= tall && tall - y < 0.55 ? "yellow_carpet" : l < 0.62 ? "gold_block" : l < 0.9 ? "raw_gold_block" : l < 0.96 ? "emerald_block" : "lapis_block");
                }
            }
        }
        String[] way = {"east", "west", "north"};
        int[][] chest = {{-5, 3}, {5, 3}, {-4, 10}, {4, 10}, {-6, 7}, {6, 7}};
        for (int i = 0; i < chest.length; i++) {
            int x = chest[i][0];
            int z = chest[i][1];
            f.clear(x, 0, z, x, 5, z).raw(x, 0, z, "chest[facing=" + (z == 10 ? way[2] : x < 0 ? way[0] : way[1]) + "]");
        }
        // the stone in the middle, for the best of it
        for (int x = -1; x <= 1; x++) {
            for (int z = 6; z <= 8; z++) {
                t.st(x, 0, z, z == 6 ? SOUTH : z == 8 ? NORTH : x < 0 ? EAST : WEST, false);
            }
        }
        t.b(0, 0, 7).raw(0, 1, 7, this.k.carved);
        for (int s = -1; s <= 1; s += 2) {
            f.raw(4 * s, 7, 6, "chain[axis=y]").raw(4 * s, 6, 6, "chain[axis=y]").raw(4 * s, 5, 6, this.lamp(true));
        }
    }
}
