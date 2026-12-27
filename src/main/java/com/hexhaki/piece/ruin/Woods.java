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
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * The trees of the land the old world stands in (pure): one known whole by a block of its trunk, copied, felled so that nothing of it is left
 * hanging, planted again elsewhere.
 */
public final class Woods<S> {
    /** The most trunk and the most leaves of one tree; how far its trunk's blocks reach out from its foot, and its leaves from the trunk. */
    private static final int TRUNKS = 420;
    private static final int LEAVES = 3200;
    private static final int OUT = 11;
    private static final int LEAF = 6;
    /** The tallest that is planted again, and of how many blocks at most. */
    private static final int TALL = 26;
    private static final int COPIED = 900;
    private static final int[][] SIDES = {{1, 0, 0}, {-1, 0, 0}, {0, 0, 1}, {0, 0, -1}, {0, 1, 0}, {0, -1, 0}};

    /** Whether a block is none of the land's own (a find's timber, set a moment ago). */
    public interface Mine {
        boolean test(int x, int y, int z);
    }

    /**
     * A tree by its blocks, each by how far it is from the foot of its trunk (the block of ground under that): its {@code trunks} first; {@code
     * foot}: how many blocks of trunk stand on the ground. {@code whole}: known to its last leaf.
     */
    public record Tree<S>(List<int[]> at, List<S> what, int trunks, int foot, int tall, boolean whole) {
        /** Whether it is fit to be planted elsewhere. */
        public boolean fit() {
            return this.whole && this.foot <= 4 && this.tall <= TALL && this.at.size() <= COPIED && this.at.size() > this.trunks;
        }
    }

    private final Plot<S> plot;
    private final Mine mine;

    public Woods(Plot<S> plot, Mine mine) {
        this.plot = plot;
        this.mine = mine;
    }

    Mine mine() {
        return this.mine;
    }

    private boolean trunk(int x, int y, int z) {
        return this.plot.kind(this.plot.at(x, y, z)) == Plot.TRUNK && !this.mine.test(x, y, z);
    }

    private static long key(int x, int y, int z) {
        return (long) (x + 512 & 1023) << 24 | (long) (z + 512 & 1023) << 12 | y + 1024 & 4095;
    }

    /** The tree whose trunk has a block at (x, y, z), told from the ground block (x, foot, z). */
    public Tree<S> tree(int x, int y, int z, int foot) {
        Map<Long, Integer> own = new HashMap<>();
        List<int[]> logs = new ArrayList<>();
        logs.add(new int[] {x, y, z});
        own.put(key(0, y, 0), 0);
        boolean whole = true;
        for (int k = 0; k < logs.size(); k++) {
            int[] c = logs.get(k);
            for (int i = 0; i < 27; i++) {
                int nx = c[0] + i % 3 - 1;
                int ny = c[1] + i / 9 - 1;
                int nz = c[2] + i / 3 % 3 - 1;
                whole &= this.plot.known(nx, nz);
                if (own.containsKey(key(nx - x, ny, nz - z)) || !this.trunk(nx, ny, nz)) {
                    continue;
                }
                if (logs.size() >= TRUNKS || Math.abs(nx - x) > OUT || Math.abs(nz - z) > OUT) {
                    whole = false;
                    continue;
                }
                own.put(key(nx - x, ny, nz - z), 0);
                logs.add(new int[] {nx, ny, nz});
            }
        }
        // its leaves, as the game counts them: from leaf to leaf, no more than six from the trunk
        List<int[]> leaves = new ArrayList<>();
        List<int[]> others = new ArrayList<>();
        ArrayDeque<int[]> next = new ArrayDeque<>();
        for (int[] c : logs) {
            next.add(new int[] {c[0], c[1], c[2], 0});
        }
        while (!next.isEmpty()) {
            int[] c = next.poll();
            for (int[] w : SIDES) {
                int nx = c[0] + w[0];
                int ny = c[1] + w[1];
                int nz = c[2] + w[2];
                long key = key(nx - x, ny, nz - z);
                if (c[3] >= LEAF || own.containsKey(key)) {
                    continue;
                }
                whole &= this.plot.known(nx, nz);
                int kind = this.plot.kind(this.plot.at(nx, ny, nz));
                if (kind == Plot.TRUNK) {
                    others.add(new int[] {nx, ny, nz, 0});
                } else if (kind == Plot.LEAVES && !this.mine.test(nx, ny, nz)) {
                    if (leaves.size() >= LEAVES) {
                        whole = false;
                        continue;
                    }
                    own.put(key, c[3] + 1);
                    int[] leaf = {nx, ny, nz, c[3] + 1};
                    leaves.add(leaf);
                    next.add(leaf);
                }
            }
        }
        // those another trunk holds nearer are that one's
        Map<Long, Integer> theirs = new HashMap<>();
        next.addAll(others);
        while (!next.isEmpty()) {
            int[] c = next.poll();
            for (int[] w : SIDES) {
                long key = key(c[0] + w[0] - x, c[1] + w[1], c[2] + w[2] - z);
                Integer held = own.get(key);
                if (c[3] < LEAF && held != null && held > 0 && !theirs.containsKey(key)) {
                    theirs.put(key, c[3] + 1);
                    next.add(new int[] {c[0] + w[0], c[1] + w[1], c[2] + w[2], c[3] + 1});
                }
            }
        }
        List<int[]> at = new ArrayList<>();
        List<S> what = new ArrayList<>();
        int tall = 0;
        int feet = 0;
        for (int[] c : logs) {
            at.add(new int[] {c[0] - x, c[1] - foot, c[2] - z});
            what.add(this.plot.at(c[0], c[1], c[2]));
            tall = Math.max(tall, c[1] - foot);
            feet += this.plot.kind(this.plot.at(c[0], c[1] - 1, c[2])) == Plot.GROUND ? 1 : 0;
        }
        for (int[] c : leaves) {
            if (theirs.getOrDefault(key(c[0] - x, c[1], c[2] - z), 99) >= c[3]) {
                at.add(new int[] {c[0] - x, c[1] - foot, c[2] - z});
                what.add(this.plot.at(c[0], c[1], c[2]));
                tall = Math.max(tall, c[1] - foot);
            }
        }
        return new Tree<>(at, what, logs.size(), Math.max(1, feet), tall, whole);
    }

    /** The tree whose trunk has a block at (x, y, z) taken away, to the last leaf, and what hung on it; returned as it was. */
    public Tree<S> fell(int x, int y, int z) {
        Tree<S> tree = this.tree(x, y, z, y);
        S air = this.plot.of(Sculpture.AIR, 0);
        for (int[] c : tree.at) {
            this.plot.set(x + c[0], y + c[1], z + c[2], air);
        }
        for (int[] c : tree.at) {
            for (int[] w : SIDES) {
                int nx = x + c[0] + w[0];
                int nz = z + c[2] + w[2];
                for (int ny = y + c[1] + w[1]; this.hung(nx, ny, nz); ny--) {
                    this.plot.set(nx, ny, nz, air);
                }
            }
        }
        return tree;
    }

    /**
     * The leaves about {@code tree}, felled at (x, y, z), that no trunk of the land's holds any more: what a wall set through its crown had
     * already cut off from it. Leaves a hand has set stay, and so does what a column not known may hold.
     */
    public void sweep(Tree<S> tree, int x, int y, int z) {
        int[] lo = {x, y, z};
        int[] hi = {x, y, z};
        for (int k = 0; k < tree.trunks; k++) {
            int[] c = tree.at.get(k);
            for (int i = 0; i < 3; i++) {
                int at = (i == 0 ? x : i == 1 ? y : z) + c[i];
                lo[i] = Math.min(lo[i], at);
                hi[i] = Math.max(hi[i], at);
            }
        }
        List<int[]> leaves = new ArrayList<>();
        Map<Long, Integer> held = new HashMap<>();
        ArrayDeque<int[]> next = new ArrayDeque<>();
        int far = 2 * LEAF;
        for (int nx = lo[0] - far; nx <= hi[0] + far; nx++) {
            for (int nz = lo[2] - far; nz <= hi[2] + far; nz++) {
                boolean known = this.plot.known(nx, nz);
                boolean near = nx >= lo[0] - LEAF && nx <= hi[0] + LEAF && nz >= lo[2] - LEAF && nz <= hi[2] + LEAF;
                for (int ny = lo[1] - far; ny <= hi[1] + far; ny++) {
                    if (!known || this.trunk(nx, ny, nz)) {
                        next.add(new int[] {nx, ny, nz, 0});
                    } else if (near && ny >= lo[1] - LEAF && ny <= hi[1] + LEAF && this.leaf(nx, ny, nz)) {
                        leaves.add(new int[] {nx, ny, nz});
                    }
                }
            }
        }
        while (!leaves.isEmpty() && !next.isEmpty()) {
            int[] c = next.poll();
            for (int[] w : SIDES) {
                int nx = c[0] + w[0];
                int ny = c[1] + w[1];
                int nz = c[2] + w[2];
                if (c[3] < LEAF && !held.containsKey(key(nx - x, ny, nz - z)) && this.plot.known(nx, nz) && this.leaf(nx, ny, nz)) {
                    held.put(key(nx - x, ny, nz - z), c[3] + 1);
                    next.add(new int[] {nx, ny, nz, c[3] + 1});
                }
            }
        }
        S air = this.plot.of(Sculpture.AIR, 0);
        leaves.removeIf(c -> held.containsKey(key(c[0] - x, c[1], c[2] - z)));
        for (int[] c : leaves) {
            this.plot.set(c[0], c[1], c[2], air);
        }
        for (int[] c : leaves) {
            for (int[] w : SIDES) {
                for (int ny = c[1] + w[1]; this.hung(c[0] + w[0], ny, c[2] + w[2]); ny--) {
                    this.plot.set(c[0] + w[0], ny, c[2] + w[2], air);
                }
            }
        }
    }

    private boolean leaf(int x, int y, int z) {
        S s = this.plot.at(x, y, z);
        return this.plot.kind(s) == Plot.LEAVES && !this.plot.placed(s) && !this.mine.test(x, y, z);
    }

    /** Whether something hangs at (x, y, z) that has nothing left to hang on: a vine, moss, snow on a branch. */
    private boolean hung(int x, int y, int z) {
        S s = this.plot.at(x, y, z);
        int kind = this.plot.kind(s);
        if (kind != Plot.PLANT && kind != Plot.SNOW || this.mine.test(x, y, z)) {
            return false;
        }
        int under = this.plot.kind(this.plot.at(x, y - 1, z));
        if (under == Plot.GROUND || under == Plot.MADE || under == Plot.WILD) {
            return false;
        }
        if (kind == Plot.SNOW) {
            return under != Plot.LEAVES;
        }
        for (int[] w : SIDES) {
            int beside = this.plot.kind(this.plot.at(x + w[0], y + w[1], z + w[2]));
            if (w[1] == 0 && beside != Plot.AIR && beside != Plot.PLANT && beside != Plot.WATER && beside != Plot.SNOW) {
                return false;
            }
        }
        return true;
    }

    /** {@code tree} planted on the ground block (x, y, z), turned by quarters: only where there is room for its trunk, its leaves where there is air. */
    public boolean plant(Tree<S> tree, int x, int y, int z, int turn) {
        for (int k = 0; k < tree.trunks; k++) {
            int[] c = tree.at.get(k);
            int kind = this.plot.kind(this.plot.at(x + OldWorld.turnX(turn, c[0], c[2]), y + c[1], z + OldWorld.turnZ(turn, c[0], c[2])));
            if (kind != Plot.AIR && kind != Plot.PLANT && kind != Plot.SNOW && kind != Plot.LEAVES && !(kind == Plot.GROUND && c[1] <= 0)) {
                return false;
            }
            if (c[1] == 1 && this.plot.kind(this.plot.at(x + OldWorld.turnX(turn, c[0], c[2]), y, z + OldWorld.turnZ(turn, c[0], c[2]))) != Plot.GROUND) {
                return false; // one foot of it over a hollow
            }
        }
        for (int k = 0; k < tree.at.size(); k++) {
            int[] c = tree.at.get(k);
            int px = x + OldWorld.turnX(turn, c[0], c[2]);
            int pz = z + OldWorld.turnZ(turn, c[0], c[2]);
            int kind = this.plot.kind(this.plot.at(px, y + c[1], pz));
            if (kind == Plot.AIR || k < tree.trunks && kind != Plot.GROUND) {
                this.plot.set(px, y + c[1], pz, this.plot.turned(tree.what.get(k), turn));
            }
        }
        return true;
    }
}
