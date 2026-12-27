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

import com.hexhaki.piece.town.House;
import com.hexhaki.piece.town.Works;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;

/**
 * The ruined villages (pure): a handful of houses round a green with its well, built whole as a town's are (town/House), then broken for one reason,
 * told by where the breaks lie. Whatever has lost its hold comes down, and lies where it fell.
 *
 * <p>In its own place: the green's middle on (0, 0), the lane out to the south.
 */
final class Hamlet {
    /** What became of the village. */
    enum End {
        /** The bakery burned, and the wind carried it over the green: the nearer to it, the less is left. */
        FIRE,
        /** Shot at from the sea, every ball through whatever stood on its line. */
        GUNS,
        /** Left to the forest: roofs that gave way, trees up through the floors. */
        FOREST,
        /** Left from one day to the next, and only the weather has been in since. */
        LEFT
    }

    /** Where the houses stand: the middle of each, how it is turned (0: its front to the south), what it is (null: a home). */
    private record Lot(int x, int z, int turn, House.Kind kind) {
    }

    private static final Lot[] LOTS = {
        new Lot(-2, -19, 0, House.Kind.INN), new Lot(-19, -10, 3, House.Kind.BAKERY), new Lot(17, -13, 1, null),
        new Lot(-18, 7, 3, null), new Lot(18, 5, 1, House.Kind.SMITHY), new Lot(17, 21, 1, House.Kind.FARM)};

    private final End end;
    private final long seed;
    private final House.Look look;
    private final Sculpture into;
    /** Where the fire began. */
    private int fireX;
    private int fireZ;
    /** Trees up through the houses: x, z, how high. */
    private int[][] trunks = {};
    private int chests;

    private Hamlet(End end, long seed, Sculpture into) {
        this.end = end;
        this.seed = seed;
        this.look = House.Look.values()[(int) (Grain.at(seed, 41, 2, 7) * House.Look.values().length)];
        this.into = into;
    }

    static Sculpture of(End end, long seed) {
        Sculpture s = new Sculpture(seed).worn(0.0, end == End.FOREST ? 0.85 : end == End.LEFT ? 0.5 : 0.25);
        new Hamlet(end, seed, s).build();
        return s;
    }

    private double luck(int x, int y, int z, int what) {
        return Grain.at(this.seed + 131L * what, x, y, z);
    }

    private double soft(double x, double y, double z, double size, int what) {
        return Grain.soft(this.seed + 17L * what, x / size, y / size, z / size) * 0.5 + 0.5;
    }

    // ------------------------------------------------------------------------------------------------------------------ the whole village
    private void build() {
        this.fireX = LOTS[1].x;
        this.fireZ = LOTS[1].z;
        if (this.end == End.FOREST) {
            this.trunks = new int[][] {{LOTS[3].x + 1, LOTS[3].z - 1, 16}, {LOTS[2].x - 2, LOTS[2].z + 1, 15}};
        }
        this.green();
        for (int i = 0; i < LOTS.length; i++) {
            Lot l = LOTS[i];
            long own = Grain.mix(this.seed, i, 3, 11);
            int dx = (int) (this.luck(i, 7, 0, 2) * 3.0) - 1;
            int dz = (int) (this.luck(i, 8, 0, 2) * 3.0) - 1;
            Sculpture house = l.kind == null ? House.of(this.look, own) : House.of(l.kind, this.look, own);
            new Wreck(l, dx, dz, house, i).fall();
        }
        if (this.end == End.FOREST) {
            this.tree(-6, 13, 9, 4.3);
            this.tree(10, -3, 7, 3.9);
            for (int[] t : this.trunks) {
                this.tree(t[0], t[1], t[2], 5.6);
            }
        }
        if (this.end == End.GUNS) {
            this.crater(5, 11, 3.4);
            this.crater(-8, 19, 2.8);
            this.barricade();
        }
    }

    /** The green with its well, the lane that comes up to it, a garden, a cart left standing. */
    private void green() {
        String[] paved = this.look == House.Look.COPPER ? new String[] {"smooth_sandstone", "sandstone", "gravel"} : new String[] {"cobblestone", "mossy_cobblestone", "gravel"};
        for (int x = -24; x <= 24; x++) {
            for (int z = -16; z <= 30; z++) {
                boolean lane = Math.abs(x - Math.round(1.6 * Math.sin(z / 6.0))) <= 2 && z > 4;
                boolean green = Math.hypot(x * 0.86, z + 2.0) < 9.5 && Math.hypot(x, z) > 2.5;
                boolean across = Math.abs(z - 7) <= 1 && Math.abs(x) < 14;
                if (!lane && !green && !across) {
                    continue;
                }
                double left = this.soft(x, 0, z, 5.0, 3) + 0.3 * (this.luck(x, 0, z, 4) - 0.5);
                if (left > (this.end == End.FOREST ? 0.62 : 0.42)) {
                    this.put(x, -1, z, paved[left > 0.72 ? 0 : left > 0.6 ? 1 : 2]);
                } else if (this.end != End.FOREST && left > 0.3) {
                    this.put(x, -1, z, "coarse_dirt");
                }
            }
        }
        this.set(Works.of(Works.WELL, this.look, this.seed + 5), 0, 0, 0, null);
        this.set(Works.of(Works.GARDEN, this.look, this.seed + 6), -19, 21, 3, null);
        for (int k = 0; k < 2; k++) {
            this.lamp(k == 0 ? -4 : 4, k == 0 ? 11 : 23, this.end == End.LEFT || k == 0 && this.end == End.FOREST);
        }
    }

    private void put(int x, int y, int z, String state) {
        this.into.set(x, y, z, state.isEmpty() || state.startsWith("#") ? state : "minecraft:" + state);
    }

    private void set(Sculpture of, int x, int z, int turn, java.util.function.Predicate<String> but) {
        for (Map.Entry<Long, String> one : of.details().entrySet()) {
            long k = one.getKey();
            String s = one.getValue();
            boolean wood = s.contains("_fence") || s.contains("chain") || s.contains("cherry") || s.contains("roof");
            if (but != null && but.test(s) || this.end == End.FIRE && s.contains("leaves") || this.end != End.LEFT && wood && this.luck((int) k, 5, x, 6) < 0.18) {
                continue;
            }
            this.into.set(x + OldWorld.turnX(turn, Sculpture.at(k, 0), Sculpture.at(k, 2)), Sculpture.at(k, 1), z + OldWorld.turnZ(turn, Sculpture.at(k, 0), Sculpture.at(k, 2)), Mason.turned(s, turn));
        }
    }

    /** A lamp post, or what is left of it. */
    private void lamp(int x, int z, boolean whole) {
        String t = this.look == House.Look.ROSE ? "dark_oak" : this.look == House.Look.SLATE ? "spruce" : "oak";
        this.put(x, -1, z, "cobblestone");
        this.put(x, 0, z, "cobblestone_wall");
        this.put(x, 1, z, t + "_fence");
        if (whole) {
            this.put(x, 2, z, t + "_fence");
            this.put(x, 3, z, t + "_fence");
            this.put(x + 1, 3, z, t + "_fence");
            this.put(x + 1, 2, z, "lantern[hanging=true]");
        }
    }

    /** An oak that has had the green to itself for a hundred years. */
    private void tree(int x, int z, int tall, double wide) {
        for (int y = -1; y < tall; y++) {
            this.put(x, y, z, "oak_log[axis=y]");
        }
        for (int[] root : new int[][] {{1, 0}, {-1, 0}, {0, 1}, {0, -1}}) {
            if (this.luck(root[0], tall, root[1], 9) < 0.75) {
                this.put(x + root[0], 0, z + root[1], "oak_wood[axis=y]");
            }
        }
        int far = (int) Math.ceil(wide);
        for (int dx = -far; dx <= far; dx++) {
            for (int dz = -far; dz <= far; dz++) {
                for (int dy = -4; dy <= 4; dy++) {
                    double r = Math.sqrt(dx * dx + dz * dz + dy * dy * 1.9) + 1.1 * this.luck(x + dx, dy, z + dz, 10);
                    if (r < wide && (dx != 0 || dz != 0 || tall + dy >= tall)) {
                        this.leaf(x + dx, tall + dy, z + dz);
                    }
                }
            }
        }
    }

    private void leaf(int x, int y, int z) {
        if (!this.into.details().containsKey(Sculpture.key(x, y, z))) {
            this.put(x, y, z, "oak_leaves[persistent=true]");
        }
    }

    private void crater(int x, int z, double r) {
        for (int dx = -5; dx <= 5; dx++) {
            for (int dz = -5; dz <= 5; dz++) {
                double d = Math.hypot(dx, dz) + 0.9 * (this.luck(x + dx, 3, z + dz, 12) - 0.5);
                int deep = (int) Math.round((r - d) * 0.8);
                for (int y = -1; y >= -Math.min(3, deep); y--) {
                    this.put(x + dx, y, z + dz, Sculpture.AIR);
                }
                if (deep > 0) {
                    this.put(x + dx, -1 - Math.min(3, deep), z + dz, this.luck(x + dx, 4, z + dz, 12) < 0.5 ? "coarse_dirt" : "gravel");
                } else if (d < r + 1.6 && this.luck(x + dx, 5, z + dz, 12) < 0.6) {
                    this.put(x + dx, -1, z + dz, "coarse_dirt");
                }
            }
        }
        this.put(x, -Math.min(3, (int) Math.round(r * 0.8)), z, "polished_blackstone");
    }

    /** What the last of them stood behind, across the lane. */
    private void barricade() {
        String[] of = {"barrel[facing=up,open=false]", "stripped_spruce_log[axis=x]", "hay_block[axis=x]", "barrel[facing=south,open=false]", "stripped_spruce_log[axis=x]"};
        for (int x = -6; x <= 5; x++) {
            if (x == 1 || x == 2) {
                continue; // where it was broken
            }
            this.put(x, 0, 27, of[Math.floorMod(x * 7 + 3, of.length)]);
            if (this.luck(x, 1, 27, 13) < 0.5) {
                this.put(x, 1, 27, this.luck(x, 2, 27, 13) < 0.5 ? "stripped_spruce_log[axis=x]" : "spruce_slab[type=bottom]");
            }
        }
        this.put(1, 0, 28, "spruce_slab[type=bottom]");
        this.put(2, 0, 26, "stripped_spruce_log[axis=x]");
    }

    // ------------------------------------------------------------------------------------------------------------------ one house, broken
    private final class Wreck {
        private final int x0;
        private final int y0;
        private final int z0;
        private final int nx;
        private final int ny;
        private final int nz;
        private final String[] b;
        /** What has come down in a column, and what of it is the last seen. */
        private final int[] fell;
        private final String[] of;
        private final int number;
        /** Where the balls struck it: (x, y, z), the way they flew (dx, dy, dz), and how wide each tore. */
        private final List<double[]> balls = new ArrayList<>();

        Wreck(Lot l, int dx, int dz, Sculpture house, int number) {
            int[] r = house.reach();
            int a = OldWorld.turnX(l.turn, r[0], r[2]);
            int c = OldWorld.turnX(l.turn, r[3], r[5]);
            int d = OldWorld.turnZ(l.turn, r[0], r[2]);
            int e = OldWorld.turnZ(l.turn, r[3], r[5]);
            this.number = number;
            this.x0 = l.x + dx + Math.min(a, c) - 1;
            this.z0 = l.z + dz + Math.min(d, e) - 1;
            this.y0 = r[1] - 1;
            this.nx = Math.abs(a - c) + 3;
            this.nz = Math.abs(d - e) + 3;
            this.ny = r[4] - r[1] + 3;
            this.b = new String[this.nx * this.ny * this.nz];
            this.fell = new int[this.nx * this.nz];
            this.of = new String[this.nx * this.nz];
            for (Map.Entry<Long, String> one : house.details().entrySet()) {
                long k = one.getKey();
                int x = l.x + dx + OldWorld.turnX(l.turn, Sculpture.at(k, 0), Sculpture.at(k, 2));
                int z = l.z + dz + OldWorld.turnZ(l.turn, Sculpture.at(k, 0), Sculpture.at(k, 2));
                String s = Mason.turned(one.getValue(), l.turn);
                this.b[this.i(x - this.x0, Sculpture.at(k, 1) - this.y0, z - this.z0)] = s.startsWith("minecraft:") ? s.substring(10) : s;
            }
            if (Hamlet.this.end == End.GUNS) {
                this.struck(l, r[4]);
            }
        }

        /** All from the sea: low through its walls, higher up, down through its roof. One house they missed, one took a broadside on its corner. */
        private void struck(Lot l, int top) {
            Hamlet h = Hamlet.this;
            int spared = 2 + (int) (h.luck(1, 9, 0, 1) * 4.0);
            int worst = (spared + 1 + (int) (h.luck(2, 9, 0, 1) * 5.0)) % LOTS.length;
            if (this.number == spared) {
                return;
            }
            for (int k = 0; k < 3; k++) {
                double turn = (h.luck(k, 3, this.number, 1) - 0.5) * 0.9;
                double down = k == 2 ? -0.6 : -0.05;
                double by = Math.sqrt(1.0 + down * down);
                double y = k == 0 ? 1.5 + 3.0 * h.luck(k, 2, this.number, 1) : k == 1 ? top * (0.3 + 0.25 * h.luck(k, 2, this.number, 1)) : top - 5.0 + 2.0 * h.luck(k, 2, this.number, 1);
                this.balls.add(new double[] {l.x - 4.0 + 8.0 * h.luck(k, 1, this.number, 1), y, l.z + 1.0 + 4.0 * h.luck(k, 6, this.number, 1), Math.sin(turn) / by, down / by, -Math.cos(turn) / by,
                    k == 2 ? 3.6 + 1.2 * h.luck(k, 4, this.number, 1) : 2.0 + 0.8 * h.luck(k, 4, this.number, 1)});
            }
            if (this.number == worst) {
                double side = l.x > 0 ? -1.0 : 1.0;
                for (int k = 0; k < 3; k++) {
                    this.balls.add(new double[] {l.x + side * 5.0, 2.0 + top * 0.3 * k, l.z + 5.0, 0.0, 0.0, -1.0, 5.2});
                }
            }
        }

        private int i(int x, int y, int z) {
            return x + this.nx * (z + this.nz * y);
        }

        private boolean in(int x, int y, int z) {
            return x >= 0 && y >= 0 && z >= 0 && x < this.nx && y < this.ny && z < this.nz;
        }

        private String at(int x, int y, int z) {
            String s = this.in(x, y, z) ? this.b[this.i(x, y, z)] : null;
            return s == null || s.equals(Sculpture.AIR) ? "" : s;
        }

        private void take(int x, int y, int z) {
            int i = this.i(x, y, z);
            if (this.b[i] != null && !this.b[i].equals(Sculpture.AIR)) {
                if (heavy(this.b[i])) {
                    this.fell[x + this.nx * z]++;
                    this.of[x + this.nx * z] = this.b[i];
                }
                this.b[i] = Sculpture.AIR;
            }
        }

        void fall() {
            for (int y = this.ny - 1; y >= 0; y--) {
                for (int z = 0; z < this.nz; z++) {
                    for (int x = 0; x < this.nx; x++) {
                        String s = this.at(x, y, z);
                        if (s.isEmpty() || y + this.y0 < 0) {
                            continue;
                        }
                        String to = this.fate(s, x + this.x0, y + this.y0, z + this.z0);
                        if (to.isEmpty()) {
                            this.take(x, y, z);
                        } else {
                            this.b[this.i(x, y, z)] = to;
                        }
                    }
                }
            }
            this.settle();
            this.loose();
            this.rubble();
            this.loose();
            if (this.number % 2 == 0 && Hamlet.this.chests < 2) {
                this.hoard();
            }
            for (int y = 0; y < this.ny; y++) {
                for (int z = 0; z < this.nz; z++) {
                    for (int x = 0; x < this.nx; x++) {
                        String s = this.b[this.i(x, y, z)];
                        if (s != null) {
                            Hamlet.this.put(x + this.x0, y + this.y0, z + this.z0, s);
                        }
                    }
                }
            }
        }

        /** A chest on the ground floor, as far from the way in as one can walk without climbing over anything. */
        private void hoard() {
            int y = -this.y0;
            int[] far = new int[this.nx * this.nz];
            java.util.Arrays.fill(far, -1);
            java.util.ArrayDeque<Integer> next = new java.util.ArrayDeque<>();
            for (int i = 0; i < far.length; i++) {
                int x = i % this.nx;
                int z = i / this.nx;
                if ((x == 0 || z == 0 || x == this.nx - 1 || z == this.nz - 1) && this.walks(x, y, z)) {
                    far[i] = 0;
                    next.add(i);
                }
            }
            int best = -1;
            while (!next.isEmpty()) {
                int i = next.poll();
                int x = i % this.nx;
                int z = i / this.nx;
                if (this.at(x, y - 1, z).endsWith("_planks") && this.at(x, y, z).isEmpty()) {
                    best = i;
                }
                for (int k = 0; k < 4; k++) {
                    int tx = x + (k == 0 ? 1 : k == 1 ? -1 : 0);
                    int tz = z + (k == 2 ? 1 : k == 3 ? -1 : 0);
                    if (tx >= 0 && tz >= 0 && tx < this.nx && tz < this.nz && far[tx + this.nx * tz] < 0 && this.walks(tx, y, tz)) {
                        far[tx + this.nx * tz] = far[i] + 1;
                        next.add(tx + this.nx * tz);
                    }
                }
            }
            if (best < 0) {
                return;
            }
            int x = best % this.nx;
            int z = best / this.nx;
            String[] to = {"east", "west", "south", "north"};
            for (int k = 0; k < 4; k++) {
                int from = x + (k == 0 ? 1 : k == 1 ? -1 : 0) + this.nx * (z + (k == 2 ? 1 : k == 3 ? -1 : 0));
                if (from >= 0 && from < far.length && far[from] >= 0 && far[from] < far[best]) {
                    this.b[this.i(x, y, z)] = "chest[facing=" + to[k] + ",type=single,waterlogged=false]";
                    Hamlet.this.chests++;
                    return;
                }
            }
        }

        /** Whether one can stand at the level y of the column, upright, on something. */
        private boolean walks(int x, int y, int z) {
            for (int[] t : Hamlet.this.trunks) {
                if (Math.abs(x + this.x0 - t[0]) + Math.abs(z + this.z0 - t[1]) <= 2) {
                    return false; // a tree and its roots
                }
            }
            for (int up = 0; up < 2; up++) {
                String s = this.at(x, y + up, z);
                if (!s.isEmpty() && !s.contains("_door[") && !s.contains("carpet")) {
                    return false;
                }
            }
            return true;
        }

        /** What becomes of the block at (x, y, z) of the village: another, the same, or "": gone. */
        private String fate(String s, int x, int y, int z) {
            Hamlet h = Hamlet.this;
            if (s.startsWith("chest")) {
                return "barrel[facing=up,open=false]"; // what is worth hiding lies where one can still walk to it (hoard)
            }
            if (s.contains("lit=true")) {
                s = s.replace("lit=true", "lit=false");
            }
            boolean light = s.startsWith("lantern") || s.contains("torch") || s.startsWith("candle");
            if (light && h.end != End.LEFT && h.luck(x, y, z, 20) < 0.8) {
                return "";
            }
            return switch (h.end) {
                case FIRE -> this.burnt(s, x, y, z);
                case GUNS -> this.shot(s, x, y, z);
                case FOREST -> this.grown(s, x, y, z);
                case LEFT -> this.weathered(s, x, y, z);
            };
        }

        private String burnt(String s, int x, int y, int z) {
            Hamlet h = Hamlet.this;
            double far = Math.hypot(x - h.fireX, z - h.fireZ);
            double heat = 1.18 - far / 52.0 + 0.03 * Math.min(8, y) + 0.55 * (h.soft(x, y, z, 4.5, 21) - 0.5);
            if (!burns(s)) {
                boolean black = heat > 0.72 && h.luck(x, y, z, 22) < 0.55 && !s.contains("[");
                return tile(s) && heat > 0.86 ? "" : black && y < 6 ? h.luck(x, y, z, 23) < 0.5 ? "cobbled_deepslate" : "blackstone" : s;
            }
            boolean frame = s.contains("_log");
            if (heat > (frame ? 0.98 : 0.66)) {
                return "";
            }
            if (heat > 0.5 && frame) {
                return h.luck(x, y, z, 24) < 0.3 ? "coal_block" : "dark_oak_log" + s.substring(s.indexOf('['));
            }
            return heat > 0.5 && s.endsWith("_planks") ? "dark_oak_planks" : s;
        }

        private String shot(String s, int x, int y, int z) {
            Hamlet h = Hamlet.this;
            double least = 9.0;
            for (double[] g : this.balls) {
                double t = (x - g[0]) * g[3] + (y - g[1]) * g[4] + (z - g[2]) * g[5];
                double px = x - g[0] - g[3] * t;
                double py = y - g[1] - g[4] * t;
                double pz = z - g[2] - g[5] * t;
                // widest where it struck, and spent a few blocks farther in
                double wide = g[6] - (t > 0.0 ? 0.24 * t : -0.4 * t);
                least = Math.min(least, Math.sqrt(px * px + py * py + pz * pz) - wide);
            }
            least += 1.7 * (h.soft(x, y, z, 2.2, 25) - 0.5);
            if (least < 0.0) {
                return "";
            }
            return least < 0.9 && !s.contains("[") && h.luck(x, y, z, 26) < 0.5 ? burns(s) ? s : "cobblestone" : s;
        }

        private String grown(String s, int x, int y, int z) {
            Hamlet h = Hamlet.this;
            double old = h.soft(x, y, z, 5.5, 27 + this.number) + 0.028 * y + (tile(s) ? 0.1 : 0.0) + 0.12 * (h.luck(x, y, z, 28) - 0.5);
            for (int[] t : h.trunks) {
                if (y > 3 && Math.hypot(x - t[0], z - t[1]) < 1.6 + 0.12 * y + 1.2 * h.luck(x, y, z, 36)) {
                    return "";
                }
            }
            if (old > (s.contains("_log") ? 0.98 : burns(s) || tile(s) ? 0.8 : 0.92)) {
                return "";
            }
            double wet = h.soft(x, y, z, 3.5, 29);
            return wet > 0.52 ? mossy(s) : s;
        }

        private String weathered(String s, int x, int y, int z) {
            Hamlet h = Hamlet.this;
            double old = h.soft(x, y, z, 3.8, 30 + this.number) + (tile(s) ? 0.1 : s.contains("_log") ? -0.3 : -0.12) + 0.01 * y;
            if (old > 0.94 || s.contains("trapdoor") && h.luck(x / 2, y / 3, z / 2, 31) < 0.3) {
                return "";
            }
            return h.soft(x, y, z, 3.5, 29) > 0.7 ? mossy(s) : s;
        }

        /**
         * Whatever nothing holds any more comes down. A block is held from below as well as what is below it; out to the side every block farther from
         * where it is held holds less, timber longer than stone, and what hangs holds least.
         */
        private void settle() {
            double[] lean = new double[this.b.length];
            java.util.Arrays.fill(lean, 99.0);
            PriorityQueue<double[]> next = new PriorityQueue<>((p, q) -> Double.compare(p[0], q[0]));
            for (int z = 0; z < this.nz; z++) {
                for (int x = 0; x < this.nx; x++) {
                    for (int y = 0; y < -this.y0; y++) {
                        if (!this.at(x, y, z).isEmpty()) {
                            lean[this.i(x, y, z)] = 0.0;
                            next.add(new double[] {0.0, x, y, z});
                        }
                    }
                }
            }
            while (!next.isEmpty()) {
                double[] p = next.poll();
                int x = (int) p[1];
                int y = (int) p[2];
                int z = (int) p[3];
                if (p[0] > lean[this.i(x, y, z)]) {
                    continue;
                }
                for (int dy = -1; dy <= 1; dy++) {
                    for (int k = 0; k < 5; k++) {
                        int tx = x + (k == 1 ? 1 : k == 2 ? -1 : 0);
                        int tz = z + (k == 3 ? 1 : k == 4 ? -1 : 0);
                        String s = this.at(tx, y + dy, tz);
                        if (s.isEmpty() || dy == 0 && k == 0) {
                            continue;
                        }
                        // up: as well as this one; up a slope, as a roof's courses lie; aside; down
                        double cost = dy == 1 ? k == 0 ? 0.0 : 0.45 : dy == 0 ? s.contains("_log") ? 0.6 : 1.0 : k == 0 ? 1.4 : 9.0;
                        double to = p[0] + cost;
                        int at = this.i(tx, y + dy, tz);
                        if (to < lean[at] && to <= 4.6) {
                            lean[at] = to;
                            next.add(new double[] {to, tx, y + dy, tz});
                        }
                    }
                }
            }
            for (int y = this.ny - 1; y >= 0; y--) {
                for (int z = 0; z < this.nz; z++) {
                    for (int x = 0; x < this.nx; x++) {
                        if (lean[this.i(x, y, z)] > 90.0) {
                            this.take(x, y, z);
                        }
                    }
                }
            }
        }

        /** Things that cannot be where they are any more: half a door, a lamp on nothing, a rug in the air. */
        private void loose() {
            for (int pass = 0; pass < 4; pass++) {
                for (int y = 1; y < this.ny - 1; y++) {
                    for (int z = 0; z < this.nz; z++) {
                        for (int x = 0; x < this.nx; x++) {
                            String s = this.at(x, y, z);
                            if (!s.isEmpty() && !this.stays(s, x, y, z)) {
                                this.b[this.i(x, y, z)] = Sculpture.AIR;
                            }
                        }
                    }
                }
            }
        }

        private boolean stays(String s, int x, int y, int z) {
            String under = this.at(x, y - 1, z);
            String over = this.at(x, y + 1, z);
            String name = s.indexOf('[') < 0 ? s : s.substring(0, s.indexOf('['));
            boolean floor = Joints.whole("minecraft:" + (under.indexOf('[') < 0 ? under : under.substring(0, under.indexOf('['))));
            if (name.endsWith("_door")) {
                return s.contains("half=upper") ? under.startsWith(name) && under.contains("half=lower") : over.startsWith(name) && over.contains("half=upper") && floor;
            }
            if (name.endsWith("_bed")) {
                int[] to = step(s.contains("part=head"), s);
                String other = this.at(x + to[0], y, z + to[1]);
                return other.startsWith(name) && floor;
            }
            if (s.contains("hanging=true") || name.equals("chain")) {
                return !over.isEmpty();
            }
            if (name.equals("ladder") || name.contains("wall_torch") || name.contains("wall_banner") || name.endsWith("_wall_sign")) {
                int[] to = step(true, s);
                return !this.at(x + to[0], y, z + to[1]).isEmpty();
            }
            if (small(name)) {
                return !under.isEmpty() && !under.contains("_trapdoor") && !small(under) && !under.contains("stairs") || floor;
            }
            if (name.endsWith("_pane") || name.endsWith("_fence") || name.endsWith("_trapdoor") || name.endsWith("_wall") || name.endsWith("bars")) {
                return !under.isEmpty() || !this.at(x + 1, y, z).isEmpty() || !this.at(x - 1, y, z).isEmpty() || !this.at(x, y, z + 1).isEmpty() || !this.at(x, y, z - 1).isEmpty()
                    || !over.isEmpty();
            }
            return true;
        }

        /** What came down lies where it fell: on the highest floor that still stands under it, in heaps, thickest along the walls. */
        private void rubble() {
            Hamlet h = Hamlet.this;
            for (int z = 1; z < this.nz - 1; z++) {
                for (int x = 1; x < this.nx - 1; x++) {
                    int i = x + this.nx * z;
                    int all = this.fell[i] * 2 + this.fell[i - 1] + this.fell[i + 1] + this.fell[i - this.nx] + this.fell[i + this.nx];
                    if (all == 0) {
                        continue;
                    }
                    int y = this.ny - 2;
                    while (y > -this.y0 && this.at(x, y - 1, z).isEmpty()) {
                        y--;
                    }
                    String under = this.at(x, y - 1, z);
                    if (y + this.y0 > 9 || !this.at(x, y, z).isEmpty() || y > -this.y0 && !Joints.whole("minecraft:" + (under.indexOf('[') < 0 ? under : under.substring(0, under.indexOf('['))))) {
                        continue;
                    }
                    boolean door = false;
                    for (int dx = -2; dx <= 2; dx++) {
                        for (int dz = -2; dz <= 2; dz++) {
                            door |= x + dx >= 0 && z + dz >= 0 && x + dx < this.nx && z + dz < this.nz && this.at(x + dx, y, z + dz).contains("_door[");
                        }
                    }
                    int wx = x + this.x0;
                    int wz = z + this.z0;
                    double heap = all * (h.end == End.FIRE ? 0.05 : 0.075) + 1.5 * (h.soft(wx, 0, wz, 3.0, 33) - 0.62) + 0.5 * (h.luck(wx, 0, wz, 34) - 0.5);
                    String of = this.of[i] != null ? this.of[i] : this.of[i - 1] != null ? this.of[i - 1] : this.of[i + 1] != null ? this.of[i + 1] : "";
                    String stone = tile(of) ? of.substring(0, of.indexOf("_stairs") > 0 ? of.indexOf("_stairs") : of.indexOf("_slab") > 0 ? of.indexOf("_slab") : of.length()) : "cobblestone";
                    if (heap > 0.85 && !door) {
                        this.b[this.i(x, y, z)] = burns(of) && of.contains("_log") && h.end != End.FIRE ? of.substring(0, of.indexOf('[')) + (h.luck(wx, 1, wz, 35) < 0.5 ? "[axis=x]" : "[axis=z]")
                            : h.end == End.FIRE ? h.luck(wx, 2, wz, 35) < 0.4 ? "coal_block" : "cobbled_deepslate" : tile(of) && whole(stone) != null ? whole(stone) : "cobblestone";
                        if (heap > 1.6) {
                            this.b[this.i(x, y + 1, z)] = (tile(of) ? slab(stone) : "cobblestone") + "_slab[type=bottom]";
                        }
                    } else if (heap > 0.42) {
                        this.b[this.i(x, y, z)] = (h.end == End.FIRE && h.luck(wx, 3, wz, 35) < 0.6 ? "cobbled_deepslate" : tile(of) ? slab(stone) : "cobblestone") + "_slab[type=bottom]";
                    } else if (heap > 0.2 && h.end == End.FIRE) {
                        this.b[this.i(x, y, z)] = h.luck(wx, 4, wz, 35) < 0.7 ? "gray_carpet" : "light_gray_carpet"; // ash
                    }
                }
            }
        }
    }

    // ------------------------------------------------------------------------------------------------------------------ what is what
    private static int[] step(boolean back, String s) {
        int[] f = s.contains("facing=north") ? new int[] {0, -1} : s.contains("facing=south") ? new int[] {0, 1} : s.contains("facing=east") ? new int[] {1, 0} : new int[] {-1, 0};
        return back ? new int[] {-f[0], -f[1]} : f;
    }

    private static boolean heavy(String s) {
        return !small(s) && !s.contains("_door") && !s.contains("trapdoor") && !s.contains("pane") && !s.contains("_bed") && !s.contains("chain") && !s.contains("ladder") && !s.contains("vine");
    }

    private static boolean small(String s) {
        return s.contains("carpet") || s.contains("potted") || s.contains("flower_pot") || s.contains("candle") || s.contains("lantern") || s.contains("torch") || s.contains("pressure_plate") || s.contains("_banner")
            || s.contains("cake") || s.contains("button") || s.contains("rail") || s.contains("decorated_pot") || s.contains("_head") || s.contains("tulip") || s.contains("poppy") || s.contains("daisy");
    }

    /** Timber, cloth, straw. */
    private static boolean burns(String s) {
        for (String of : new String[] {"_log", "_planks", "oak_", "spruce_", "mangrove_", "warped_", "birch_", "cherry_", "_wool", "carpet", "_bed", "hay_block", "barrel", "bookshelf", "crafting_table", "loom",
            "composter", "cartography", "fletching", "lectern", "banner", "potted", "leaves", "ladder", "cobweb"}) {
            if (s.contains(of)) {
                return true;
            }
        }
        return false;
    }

    /** Of a roof. */
    private static boolean tile(String s) {
        return s.startsWith("brick") || s.startsWith("granite") || s.startsWith("deepslate_tile") || s.startsWith("deepslate_brick") || s.startsWith("waxed_") && s.contains("cut_copper");
    }

    private static String whole(String of) {
        return switch (of) {
            case "brick" -> "bricks";
            case "deepslate_tile" -> "deepslate_tiles";
            case "deepslate_brick" -> "deepslate_bricks";
            case "granite", "bricks", "deepslate_tiles", "deepslate_bricks", "waxed_weathered_cut_copper", "waxed_oxidized_cut_copper" -> of;
            default -> null;
        };
    }

    /** The name its slab goes by. */
    private static String slab(String of) {
        return of.endsWith("bricks") || of.endsWith("tiles") ? of.substring(0, of.length() - 1) : of;
    }

    private static String mossy(String s) {
        return s.equals("cobblestone") || s.startsWith("cobblestone_") || s.equals("stone_bricks") || s.startsWith("stone_brick_") ? "mossy_" + s : s;
    }
}
