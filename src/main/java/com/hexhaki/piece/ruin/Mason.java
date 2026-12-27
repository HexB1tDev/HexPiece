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

/**
 * Builds block by block into a sculpture (pure): walls, stairs, slabs, posts of one stone, its kinds graded into one another and damp near
 * the ground, from a place of its own that may be turned by quarters. What joins what (corners of stairs, arms of walls and fences) is worked
 * out when the whole stands (Joints).
 */
public final class Mason {
    public static final int NORTH = 0;
    public static final int EAST = 1;
    public static final int SOUTH = 2;
    public static final int WEST = 3;
    private static final String[] WAY = {"north", "east", "south", "west"};

    private final Sculpture into;
    private final long seed;
    private final int ox;
    private final int oy;
    private final int oz;
    private final int turn;
    private final Stone stone;

    private Mason(Sculpture into, long seed, int ox, int oy, int oz, int turn, Stone stone) {
        this.into = into;
        this.seed = seed;
        this.ox = ox;
        this.oy = oy;
        this.oz = oz;
        this.turn = turn & 3;
        this.stone = stone;
    }

    public static Mason on(Sculpture into, long seed, Stone stone) {
        return new Mason(into, seed, 0, 0, 0, 0, stone);
    }

    /** The same mason with another stone. */
    public Mason in(Stone other) {
        return new Mason(this.into, this.seed, this.ox, this.oy, this.oz, this.turn, other);
    }

    /** From (x, y, z) of this one's place, turned {@code quarters} more (north to east first). */
    public Mason at(int x, int y, int z, int quarters) {
        return new Mason(this.into, this.seed, this.ox + this.wx(x, z), this.oy + y, this.oz + this.wz(x, z), this.turn + quarters, this.stone);
    }

    private int wx(int x, int z) {
        return this.turn == 0 ? x : this.turn == 1 ? -z : this.turn == 2 ? -x : z;
    }

    private int wz(int x, int z) {
        return this.turn == 0 ? z : this.turn == 1 ? x : this.turn == 2 ? -z : -x;
    }

    /** 0 to 1 by the place asked for: the same roll wherever the building is turned from. */
    public double luck(int x, int y, int z, int what) {
        return Grain.at(this.seed + 31L * what, this.ox + this.wx(x, z), this.oy + y, this.oz + this.wz(x, z));
    }

    private void put(int x, int y, int z, String state) {
        this.into.set(this.ox + this.wx(x, z), this.oy + y, this.oz + this.wz(x, z), state);
    }

    private String made(int x, int y, int z, int kind) {
        int wx = this.ox + this.wx(x, z);
        int wy = this.oy + y;
        int wz = this.oz + this.wz(x, z);
        double wet = Grain.soft(this.seed + 5, wx / 4.0, wy / 3.0, wz / 4.0) * 0.5 + 0.5 + 0.18 * Grain.at(this.seed + 6, wx, wy, wz) - 0.02 * Math.max(0, wy);
        double patch = 0.5 + 0.42 * Grain.soft(this.seed + 7, wx / 3.0, wy / 2.4, wz / 3.0) + 0.5 * (Grain.at(this.seed + 8, wx, wy, wz) - 0.5);
        return this.stone.block(kind, patch, !this.into.dries(wy) && wet > 0.74 - 0.2 * this.into.damp());
    }

    /** A whole block of the stone. */
    public Mason b(int x, int y, int z) {
        this.put(x, y, z, this.made(x, y, z, Chisel.FULL));
        return this;
    }

    public Mason box(int x0, int y0, int z0, int x1, int y1, int z1) {
        for (int y = Math.min(y0, y1); y <= Math.max(y0, y1); y++) {
            for (int z = Math.min(z0, z1); z <= Math.max(z0, z1); z++) {
                for (int x = Math.min(x0, x1); x <= Math.max(x0, x1); x++) {
                    this.b(x, y, z);
                }
            }
        }
        return this;
    }

    /** Four walls round a rectangle. */
    public Mason walls(int x0, int y0, int z0, int x1, int y1, int z1) {
        return this.box(x0, y0, z0, x1, y1, z0).box(x0, y0, z1, x1, y1, z1).box(x0, y0, z0, x0, y1, z1).box(x1, y0, z0, x1, y1, z1);
    }

    /** Stairs, their high side to {@code to}, upside down or not. */
    public Mason st(int x, int y, int z, int to, boolean top) {
        String s = this.made(x, y, z, Chisel.STAIRS);
        int i = s.indexOf('[');
        this.put(x, y, z, i < 0 ? s : s.substring(0, i) + "[facing=" + WAY[to + this.turn & 3] + ",half=" + (top ? "top" : "bottom") + "]");
        return this;
    }

    public Mason sl(int x, int y, int z, boolean top) {
        this.put(x, y, z, this.made(x, y, z, top ? Chisel.SLAB_TOP : Chisel.SLAB));
        return this;
    }

    /** A post of the stone's wall. */
    public Mason post(int x, int y, int z) {
        this.put(x, y, z, this.stone.wall(Grain.at(this.seed + 9, this.ox + this.wx(x, z), this.oy + y, this.oz + this.wz(x, z))));
        return this;
    }

    /** A row of stairs all round a rectangle, their high sides inward: a step, or (upside down) a cornice. */
    public Mason rim(int x0, int y, int z0, int x1, int z1, boolean top) {
        for (int x = x0; x <= x1; x++) {
            this.st(x, y, z0, SOUTH, top).st(x, y, z1, NORTH, top);
        }
        for (int z = z0 + 1; z < z1; z++) {
            this.st(x0, y, z, EAST, top).st(x1, y, z, WEST, top);
        }
        return this;
    }

    public Mason slabs(int x0, int y, int z0, int x1, int z1, boolean top) {
        for (int x = x0; x <= x1; x++) {
            for (int z = z0; z <= z1; z++) {
                this.sl(x, y, z, top);
            }
        }
        return this;
    }

    /** Room: nothing stands there, whatever hill it was cut from. */
    public Mason clear(int x0, int y0, int z0, int x1, int y1, int z1) {
        for (int y = y0; y <= y1; y++) {
            for (int z = z0; z <= z1; z++) {
                for (int x = x0; x <= x1; x++) {
                    this.put(x, y, z, Sculpture.AIR);
                }
            }
        }
        return this;
    }

    /** A block of the game's, its state as it would stand unturned ("": none). */
    public Mason raw(int x, int y, int z, String state) {
        if (state.isEmpty()) {
            return this;
        }
        this.put(x, y, z, turned("minecraft:" + state, this.turn));
        return this;
    }

    public Mason rawBox(int x0, int y0, int z0, int x1, int y1, int z1, String state) {
        for (int y = y0; y <= y1; y++) {
            for (int z = z0; z <= z1; z++) {
                for (int x = x0; x <= x1; x++) {
                    this.raw(x, y, z, state);
                }
            }
        }
        return this;
    }

    /** {@code state} turned by quarters: its facing, its axis, its arms. */
    static String turned(String state, int quarters) {
        int i = state.indexOf('[');
        int q = quarters & 3;
        if (i < 0 || q == 0) {
            return state;
        }
        StringBuilder out = new StringBuilder(state.substring(0, i + 1));
        String[] props = state.substring(i + 1, state.length() - 1).split(",");
        for (int k = 0; k < props.length; k++) {
            int e = props[k].indexOf('=');
            String name = props[k].substring(0, e);
            String value = props[k].substring(e + 1);
            for (int w = 0; w < 4; w++) {
                if (name.equals(WAY[w])) {
                    name = WAY[w + q & 3];
                    break;
                }
            }
            if (name.equals("facing")) {
                for (int w = 0; w < 4; w++) {
                    if (value.equals(WAY[w])) {
                        value = WAY[w + q & 3];
                        break;
                    }
                }
            } else if (name.equals("axis") && (q & 1) == 1) {
                value = value.equals("x") ? "z" : value.equals("z") ? "x" : value;
            } else if (name.equals("rotation")) {
                value = String.valueOf(Integer.parseInt(value) + 4 * q & 15);
            }
            out.append(k == 0 ? "" : ",").append(name).append('=').append(value);
        }
        return out.append(']').toString();
    }

    // ------------------------------------------------------------------------------------------------------------- what every hall has
    /**
     * A column on (x, y, z), {@code h} high with its base and capital: a shaft of {@code shaft} between a foot of steps and a head of
     * cornices. Broken: only {@code h} of the shaft, its top chipped.
     */
    public Mason column(int x, int y, int z, int h, String shaft, boolean whole) {
        for (int k = 0; k < 4; k++) {
            int dx = k == 1 ? 1 : k == 3 ? -1 : 0;
            int dz = k == 0 ? -1 : k == 2 ? 1 : 0;
            this.st(x + dx, y, z + dz, k + 2, false);
            if (whole) {
                this.st(x + dx, y + h - 1, z + dz, k + 2, true);
            }
        }
        this.b(x, y, z);
        for (int k = 1; k < h; k++) {
            this.raw(x, y + k, z, shaft);
        }
        if (!whole) {
            this.st(x, y + h, z, (int) (this.luck(x, y, z, 3) * 4), false);
        } else {
            this.b(x, y + h - 1, z);
        }
        return this;
    }
}
