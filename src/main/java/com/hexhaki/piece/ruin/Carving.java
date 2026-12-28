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

import java.util.ArrayDeque;

/**
 * A sculpture worked out whole (pure): every block of it in one array, the crumbs that hang in the air taken away. Costly for a colossus
 * (tens of milliseconds), so the game does it off its own thread and only sets the result.
 */
public final class Carving {
    public final int x0;
    public final int y0;
    public final int z0;
    public final int nx;
    public final int ny;
    public final int nz;
    private final int[] cells;
    private final Sculpture of;
    /** Worked out brick by brick, each asking only the parts that reach into it. */
    private static final int BRICK = 6;
    private final int bx;
    private final int bz;
    private int[][] near;
    /** The blocks set one by one and what has grown on it since, by their place in the cells. */
    private final java.util.Map<Integer, String> set = new java.util.HashMap<>();
    /** The ground round it: how far (blocks, 0 under it) each column within {@link #YARD} lies from its foot, in quarters of a block. */
    public static final int YARD = 24;
    private static final int QUARTERS = 4;
    private byte[] yard;
    private boolean way;
    private boolean plain;
    /** How high the ground must lie over its rooms, column by column of the yard ({@link #OPEN}: anywhere); null when it has none so deep. */
    private short[] cover;
    /** A sculpture that reaches lower than this has rooms under the ground, with this much earth over them. */
    private static final int ROOMS = -20;
    private static final int EARTH = 3;
    public static final int OPEN = -1000;

    private Carving(Sculpture of, int[] b) {
        this.of = of;
        this.x0 = b[0];
        this.y0 = b[1];
        this.z0 = b[2];
        this.nx = b[3] - b[0] + 1;
        this.ny = b[4] - b[1] + 1;
        this.nz = b[5] - b[2] + 1;
        this.bx = (this.nx + BRICK - 1) / BRICK;
        this.bz = (this.nz + BRICK - 1) / BRICK;
        this.cells = new int[this.nx * this.ny * this.nz];
    }

    /** {@code of}, from {@code floor} up: what lies lower is never dug for. */
    public static Carving of(Sculpture of, int floor) {
        return of(of, floor, false);
    }

    /** The same, a path leading to its front if {@code way}. */
    public static Carving of(Sculpture of, int floor, boolean way) {
        int[] b = of.reach();
        b[1] = Math.min(b[4], Math.max(b[1], floor));
        Carving c = new Carving(of, b);
        int by = (c.ny + BRICK - 1) / BRICK;
        c.near = new int[c.bx * c.bz * by][];
        for (int i = 0; i < c.near.length; i++) {
            int x = i % c.bx * BRICK;
            int z = i / c.bx % c.bz * BRICK;
            int y = i / (c.bx * c.bz) * BRICK;
            // a brick knows the parts within two blocks over it too: what grows on a stone asks what lies there
            int[] near = of.near(x + c.x0, y + c.y0, z + c.z0, x + c.x0 + BRICK, y + c.y0 + BRICK + 2, z + c.z0 + BRICK);
            c.near[i] = near;
            if (near.length == 0) {
                continue;
            }
            for (int yy = y; yy < Math.min(c.ny, y + BRICK); yy++) {
                for (int zz = z; zz < Math.min(c.nz, z + BRICK); zz++) {
                    for (int xx = x; xx < Math.min(c.nx, x + BRICK); xx++) {
                        int cell = of.cell(xx + c.x0, yy + c.y0, zz + c.z0, near);
                        c.cells[c.index(xx, yy, zz)] = of.filled(cell) ? cell : 0;
                    }
                }
            }
        }
        c.dress();
        // the blocks set one by one, but for those that broke away
        for (java.util.Map.Entry<Long, String> d : of.details().entrySet()) {
            int x = Sculpture.at(d.getKey(), 0);
            int y = Sculpture.at(d.getKey(), 1);
            int z = Sculpture.at(d.getKey(), 2);
            int k = y < c.y0 ? -1 : c.index(x - c.x0, y - c.y0, z - c.z0);
            if (k < 0) {
                continue;
            }
            if (d.getValue().equals("#none")) {
                c.cells[k] = 0;
            } else if (!of.gone(x, y, z)) {
                c.cells[k] = 0;
                c.set.put(k, d.getValue());
            }
        }
        c.sweep();
        int row = c.nx;
        Joints.join(c.set, new int[] {-row, 1, row, -1, row * c.nz}, i -> i < 0 || i >= c.cells.length ? "" : c.named(i));
        c.grow();
        c.ground();
        c.way = way;
        c.covered();
        return c;
    }

    private int index(int x, int y, int z) {
        return x + this.nx * (z + this.nz * y);
    }

    /**
     * The skin worked as a mason would: a wall upright is whole blocks (stairs belong only where a stone has the sky over it or air under it),
     * pits of one block are filled, bumps of one block on a broad face knocked off.
     */
    private void dress() {
        int layer = this.nx * this.nz;
        int[] step = {1, -1, this.nx, -this.nx, layer, -layer};
        int[] was = this.cells.clone();
        for (int y = 1; y < this.ny - 1; y++) {
            for (int z = 1; z < this.nz - 1; z++) {
                for (int x = 1; x < this.nx - 1; x++) {
                    int i = this.index(x, y, z);
                    int n = 0;
                    int one = 0;
                    for (int s : step) {
                        if (was[i + s] != 0) {
                            n++;
                            one = i + s;
                        }
                    }
                    if (was[i] == 0) {
                        if (n >= 5) {
                            this.cells[i] = was[one] | 255;
                        }
                        continue;
                    }
                    if (n == 1 && was[one] >> 8 == was[i] >> 8) {
                        int m = 0;
                        for (int s : step) {
                            m += was[one + s] != 0 ? 1 : 0;
                        }
                        if (m >= 6) {
                            this.cells[i] = 0;
                            continue;
                        }
                    }
                    this.cells[i] |= (was[i + layer] != 0 ? 0xF0 : 0) | (was[i - layer] != 0 ? 0x0F : 0);
                }
            }
        }
    }

    /** The crumbs away: every heap of blocks that no longer stands on the ground. */
    private void sweep() {
        boolean[] seen = new boolean[this.cells.length];
        int[] step = {1, -1, this.nx, -this.nx, this.nx * this.nz, -this.nx * this.nz};
        int[] heap = new int[this.cells.length];
        ArrayDeque<Integer> next = new ArrayDeque<>();
        for (int i = 0; i < this.cells.length; i++) {
            if (!this.solid(i) || seen[i]) {
                continue;
            }
            int n = 0;
            boolean down = false;
            seen[i] = true;
            next.add(i);
            while (!next.isEmpty()) {
                int at = next.poll();
                heap[n++] = at;
                int x = at % this.nx;
                int z = at / this.nx % this.nz;
                int y = at / (this.nx * this.nz);
                down |= y <= Math.max(1, -this.y0);
                for (int k = 0; k < 6; k++) {
                    if (k == 0 && x == this.nx - 1 || k == 1 && x == 0 || k == 2 && z == this.nz - 1 || k == 3 && z == 0 || k == 4 && y == this.ny - 1 || k == 5 && y == 0) {
                        continue;
                    }
                    int to = at + step[k];
                    if (this.solid(to) && !seen[to]) {
                        seen[to] = true;
                        next.add(to);
                    }
                }
            }
            if (!down) {
                for (int k = 0; k < n; k++) {
                    this.cells[heap[k]] = 0;
                    this.set.remove(heap[k]);
                }
            }
        }
    }

    /** The state at a place of the array, near enough for what joins to it. */
    private String named(int i) {
        String s = this.set.get(i);
        return s != null ? s : this.whole(i) ? "minecraft:stone" : "";
    }

    private boolean solid(int i) {
        if (this.cells[i] != 0) {
            return true;
        }
        String s = this.set.isEmpty() ? null : this.set.get(i);
        return s != null && !s.equals(Sculpture.AIR);
    }

    private boolean free(int i) {
        return this.cells[i] == 0 && !this.set.containsKey(i);
    }

    /** Whether the whole of the cell is stone: something can hang on it, or lie on it. */
    private boolean whole(int i) {
        if (this.cells[i] != 0) {
            return Chisel.kind(this.cells[i] & 255) == Chisel.FULL;
        }
        String s = this.set.get(i);
        return s != null && Joints.whole(s.indexOf('[') < 0 ? s : s.substring(0, s.indexOf('[')));
    }

    /** Whether anything grows on the cell: not on a painted part, nor on metal, bone or glass. */
    private boolean takes(int i) {
        return this.cells[i] == 0 ? !this.set.containsKey(i) || this.set.get(i).contains("stone") || this.set.get(i).contains("brick") || this.set.get(i).contains("diorite") || this.set.get(i).contains("calcite")
            : !this.of.painted(this.cells[i]) && this.of.takes(this.cells[i]);
    }

    /** What the years have grown on it: vines down its sides, moss and grass on its ledges, leaves where earth has gathered. */
    private void grow() {
        double damp = this.of.damp();
        long seed = this.of.seed() + 77;
        if (damp <= 0.1) {
            return;
        }
        int[] step = {1, -1, this.nx, -this.nx};
        String[] side = {"east", "west", "south", "north"};
        int layer = this.nx * this.nz;
        java.util.Map<Integer, String> grown = new java.util.HashMap<>();
        java.util.Map<Integer, Integer> left = new java.util.HashMap<>(); // how much farther each vine may hang
        for (int y = this.ny - 2; y >= 0; y--) {
            for (int z = 1; z < this.nz - 1; z++) {
                for (int x = 1; x < this.nx - 1; x++) {
                    int i = this.index(x, y, z);
                    if (!this.free(i)) {
                        continue;
                    }
                    int wx = x + this.x0;
                    int wy = y + this.y0;
                    int wz = z + this.z0;
                    if (this.of.dries(wy) || this.of.bare(wx, wy, wz)) {
                        continue;
                    }
                    // on a ledge
                    if (y > 0 && this.whole(i - layer) && this.takes(i - layer)) {
                        double wet = Grain.soft(seed, wx / 5.0, wy / 6.0, wz / 5.0) * 0.5 + 0.5;
                        double luck = Grain.at(seed + 1, wx, wy, wz);
                        if (wet > 1.05 - 0.55 * damp && luck < 0.72) {
                            grown.put(i, luck < 0.5 ? "minecraft:moss_carpet" : luck < 0.6 && wy < 14 ? "minecraft:azalea_leaves[persistent=true]" : "minecraft:fern");
                            continue;
                        }
                    }
                    // down a side, only where stone lies behind it: on from the vine above, or from under a ledge, a few blocks long
                    String above = grown.get(i + layer);
                    if (above != null && above.startsWith("minecraft:vine")) {
                        int more = left.getOrDefault(i + layer, 0);
                        for (int k = 0; k < 4 && more > 0; k++) {
                            if (above.contains(side[k]) && this.whole(i + step[k]) && this.takes(i + step[k])) {
                                grown.put(i, above);
                                left.put(i, more - 1);
                            }
                        }
                        continue;
                    }
                    double hang = Grain.soft(seed + 2, wx / 3.5, wy / 9.0, wz / 3.5) * 0.5 + 0.5;
                    if (hang > 1.02 - 0.42 * damp && Grain.at(seed + 4, wx, wy, wz) < 0.4) {
                        for (int k = 0; k < 4; k++) {
                            if (this.whole(i + step[k]) && this.takes(i + step[k])) {
                                grown.put(i, "minecraft:vine[" + side[k] + "=true]");
                                left.put(i, 1 + (int) (4.0 * Grain.at(seed + 3, wx, wy, wz)));
                                break;
                            }
                        }
                    }
                }
            }
        }
        this.set.putAll(grown);
    }

    /** The ground round its foot, by how far each column is from it. */
    private void ground() {
        int wx = this.nx + YARD * 2;
        int wz = this.nz + YARD * 2;
        this.yard = new byte[wx * wz];
        java.util.Arrays.fill(this.yard, (byte) 127);
        for (int z = 0; z < this.nz; z++) {
            for (int x = 0; x < this.nx; x++) {
                for (int y = Math.max(0, -1 - this.y0); y <= 1 - this.y0 && y < this.ny; y++) {
                    if (!this.free(this.index(x, y, z))) {
                        this.yard[x + YARD + wx * (z + YARD)] = 0;
                        break;
                    }
                }
            }
        }
        // outward from its foot, first down and to the right, then back: as the crow flies, near enough
        for (int way = 1; way >= -1; way -= 2) {
            for (int i = 0; i < this.yard.length; i++) {
                int k = way > 0 ? i : this.yard.length - 1 - i;
                int x = k % wx;
                int least = this.yard[k];
                boolean side = way > 0 ? x > 0 : x < wx - 1;
                boolean over = k - way * wx >= 0 && k - way * wx < this.yard.length;
                boolean other = way > 0 ? x < wx - 1 : x > 0;
                least = side ? Math.min(least, this.yard[k - way] + 4) : least;
                least = over ? Math.min(least, this.yard[k - way * wx] + 4) : least;
                least = over && side ? Math.min(least, this.yard[k - way * wx - way] + 6) : least;
                least = over && other ? Math.min(least, this.yard[k - way * wx + way] + 6) : least;
                this.yard[k] = (byte) Math.min(127, least);
            }
        }
    }

    /** The earth over its rooms: where the land falls off it is banked up over them, a block lower with every block away. */
    private void covered() {
        if (this.y0 >= ROOMS) {
            return;
        }
        int wx = this.nx + YARD * 2;
        int wz = this.nz + YARD * 2;
        this.cover = new short[wx * wz];
        java.util.Arrays.fill(this.cover, (short) OPEN);
        for (int z = 0; z < this.nz; z++) {
            for (int x = 0; x < this.nx; x++) {
                int k = x + YARD + wx * (z + YARD);
                for (int y = -3 - this.y0; y >= 0 && this.yard[k] != 0; y--) {
                    if (!this.free(this.index(x, y, z))) {
                        this.cover[k] = (short) (y + this.y0 + EARTH);
                        break;
                    }
                }
            }
        }
        for (int way = 0; way < 2; way++) {
            for (int i = 0; i < this.cover.length; i++) {
                int k = way == 0 ? i : this.cover.length - 1 - i;
                int x = k % wx;
                int z = k / wx;
                int a = way == 0 ? x > 0 ? this.cover[k - 1] : OPEN : x < wx - 1 ? this.cover[k + 1] : OPEN;
                int b = way == 0 ? z > 0 ? this.cover[k - wx] : OPEN : z < wz - 1 ? this.cover[k + wx] : OPEN;
                this.cover[k] = (short) Math.max(OPEN, Math.max(this.cover[k], Math.max(a, b) - 1));
            }
        }
    }

    /** The least level the ground's top block at (x, z) must have, its rooms lying under it ({@link #OPEN}: none). */
    public int cover(int x, int z) {
        int a = x - this.x0 + YARD;
        int b = z - this.z0 + YARD;
        return this.cover == null || a < 0 || b < 0 || a >= this.nx + YARD * 2 || b >= this.nz + YARD * 2 ? OPEN : this.cover[a + (this.nx + YARD * 2) * b];
    }

    /** How far the column (x, z) lies from its foot (blocks; 0: under it; 100: away from it). */
    public double away(int x, int z) {
        int a = x - this.x0 + YARD;
        int b = z - this.z0 + YARD;
        int d = a < 0 || b < 0 || a >= this.nx + YARD * 2 || b >= this.nz + YARD * 2 ? 127 : this.yard[a + (this.nx + YARD * 2) * b];
        return d > YARD * QUARTERS ? 100.0 : (double) d / QUARTERS;
    }

    /** How far from its foot, step by step, its first works strewed the ground. */
    private static final int STREWN = 7;

    /** What the first works of a find (versions 2.0.6 to 2.0.8) strewed on the ground at (x, z) round it, by its own seed ("": nothing). */
    public String strewn(int x, int z) {
        double off = this.away(x, z);
        if (off == 0.0 || off > STREWN) {
            return Sculpture.NOTHING;
        }
        int d = STREWN + 1;
        for (int i = -STREWN; i <= STREWN; i++) {
            for (int k = Math.abs(i) - STREWN; k <= STREWN - Math.abs(i); k++) {
                if (Math.abs(i) + Math.abs(k) < d && this.away(x + i, z + k) == 0.0) {
                    d = Math.abs(i) + Math.abs(k);
                }
            }
        }
        long seed = this.of.seed() + 90;
        double worn = Grain.soft(seed, x / 4.0, 0, z / 4.0) * 0.5 + 0.5;
        if (d > STREWN || worn < 0.28 + 0.095 * d || Grain.at(seed + 1, x, 0, z) < 0.12) {
            return Sculpture.NOTHING;
        }
        double k = Grain.at(seed + 2, x, 0, z);
        return k < 0.34 ? "minecraft:coarse_dirt" : k < 0.58 ? "minecraft:gravel" : k < 0.78 ? "minecraft:mossy_cobblestone" : k < 0.9 ? "minecraft:cobblestone" : "minecraft:rooted_dirt";
    }

    /** How high a wall rises straight from the ground beside the column (x, z), itself no part of its foot (blocks, 4 at most; 0 where there is a way in). */
    public int wall(int x, int z) {
        if (this.away(x, z) == 0.0 || this.away(x, z) > 1.5) {
            return 0;
        }
        int least = 5;
        for (int k = 0; k < 9; k++) {
            int ax = x + k % 3 - 1;
            int az = z + k / 3 - 1;
            if (this.away(ax, az) == 0.0) {
                int h = 0;
                while (h < 4 && this.whole(ax, h, az)) {
                    h++;
                }
                least = Math.min(least, h);
            }
        }
        return least == 5 ? 0 : least;
    }

    private boolean whole(int x, int y, int z) {
        String s = this.block(x, y, z);
        return !s.isEmpty() && !s.startsWith("#") && s.indexOf('[') < 0 && Joints.whole(s);
    }

    /** Whether a path leads to it: people went there, once. */
    boolean way() {
        return this.way;
    }

    /** The seed its ground is strewn and planted by. */
    long seed() {
        return this.of.seed();
    }

    /** The block at (x, y, z) of the sculpture's own place ({@link Sculpture#NOTHING}: none). */
    public String block(int x, int y, int z) {
        String own = this.meant(x, y, z);
        return this.plain && !own.isEmpty() ? Gilt.of(own) : own;
    }

    /** This one with nothing in it to grow rich on ({@link Gilt}): for all that stands open in the world. */
    public Carving plain() {
        this.plain = true;
        return this;
    }

    /** The state at a place as it was thought out, gold and all: what the finds put up before 2.1.5 were built of. */
    public String meant(int x, int y, int z) {
        int a = x - this.x0;
        int b = y - this.y0;
        int c = z - this.z0;
        if (a < 0 || b < 0 || c < 0 || a >= this.nx || b >= this.ny || c >= this.nz) {
            return Sculpture.NOTHING;
        }
        int at = this.index(a, b, c);
        String set = this.set.get(at);
        if (set != null) {
            return set;
        }
        int cell = this.cells[at];
        return cell == 0 ? Sculpture.NOTHING : this.of.block(x, y, z, cell, this.near[a / BRICK + this.bx * (c / BRICK + this.bz * (b / BRICK))]);
    }

    /** How many blocks it is. */
    public int count() {
        int n = 0;
        for (int c : this.cells) {
            n += c != 0 ? 1 : 0;
        }
        return n;
    }
}
