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

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * How a town grows (pure; server/TownGrowth builds it): a manor for its mayor, an estate for its noble and {@link #ROWS} rows of houses in
 * the town's own kind (data/hexhaki/growth/buildings.txt, tools/village_growth.py), each on free level ground as near the town's streets
 * as there is room, its gate or its doors joined to them by a street of its own.
 *
 * <p>A building's front looks north as it is drawn; turned q quarters clockwise it looks north, east, south, west for q 0 to 3.
 */
public final class Growth {
    /** One of the buildings: its size, its layers under and over the ground's top block, its houses, the middle of its gate, its people. */
    public record Building(String name, String style, String kind, int w, int d, int under, int over, int houses, int gate, List<Spot> spots) {
        public boolean row() {
            return this.kind.equals("row");
        }
    }

    /** Where someone of a building's stands: "mayor", "noble" or "person", y counted from the ground's top block. */
    public record Spot(String who, int x, int y, int z) {
    }

    /** A building on its ground: its least corner (x, z), the level of its ground's top block, its turn; the street from its gate on. */
    public static final class Plot {
        public final Building building;
        public final int x;
        public final int y;
        public final int z;
        public final int turn;
        /** The street's cells from the one before the gate to the town's own ({x, z}). */
        public final List<int[]> street;
        /** 0 to be built, 1 built, 2 given up (its ground was changed meanwhile). */
        public int state;

        public Plot(Building building, int x, int y, int z, int turn, List<int[]> street, int state) {
            this.building = building;
            this.x = x;
            this.y = y;
            this.z = z;
            this.turn = turn;
            this.street = street;
            this.state = state;
        }

        /** How wide it is along x as it stands, and along z. */
        public int wide() {
            return this.turn % 2 == 0 ? this.building.w : this.building.d;
        }

        public int deep() {
            return this.turn % 2 == 0 ? this.building.d : this.building.w;
        }

        public double midX() {
            return this.x + this.wide() / 2.0;
        }

        public double midZ() {
            return this.z + this.deep() / 2.0;
        }

        public boolean holds(int px, int pz, int margin) {
            return px >= this.x - margin && px < this.x + this.wide() + margin && pz >= this.z - margin && pz < this.z + this.deep() + margin;
        }

        /** Where the cell (bx, bz) of the building's own plan is in the world. */
        public int[] at(int bx, int bz) {
            return place(this.building, this.x, this.z, this.turn, bx, bz);
        }

        /** The world's cell of the structure's own corner (0, 0), about which the game turns it. */
        public int[] corner() {
            return this.at(0, 0);
        }
    }

    /** The ground as it is about a town: {@link #N} by N cells from (x0, z0), each column's top block and what it is. */
    public static final class Land {
        public final int x0;
        public final int z0;
        public final short[] top = new short[N * N];
        public final byte[] kind = new byte[N * N];

        public Land(int midX, int midZ) {
            this.x0 = midX - REACH;
            this.z0 = midZ - REACH;
        }

        public int index(int x, int z) {
            int i = x - this.x0;
            int j = z - this.z0;
            return i < 0 || j < 0 || i >= N || j >= N ? -1 : j * N + i;
        }

        public void set(int x, int z, int y, byte what) {
            int k = this.index(x, z);
            if (k >= 0) {
                this.top[k] = (short) y;
                this.kind[k] = what;
            }
        }
    }

    /** What a cell of the land is: not seen, free natural ground, a street, or anything else (a house, water, a player's work). */
    public static final byte UNSEEN = 0;
    public static final byte FREE = 1;
    public static final byte STREET = 2;
    public static final byte TAKEN = 3;

    /** How far from a town's middle it may grow (blocks), and the cells of the land looked over along each side. */
    public static final int REACH = 152;
    static final int N = REACH * 2 + 1;
    /** How many rows of houses a town grows by. */
    public static final int ROWS = 12;
    /** Free ground kept round each building; how much the ground under one may rise and fall, and under a great house where nothing better is. */
    static final int ROUND = 3;
    static final int EVEN = 4;
    static final int EVEN_LEAST = 8;
    /** How long a building's street to the town may be (its cost: two a block, more uphill). */
    static final int WAY = 130;
    private static final int[][] SIDES = {{0, -1}, {1, 0}, {0, 1}, {-1, 0}};

    private Growth() {
    }

    // ------------------------------------------------------------------------------------------------------------------ the buildings
    private static final String PATH = "/data/hexhaki/growth/buildings.txt";
    private static Map<String, Building> buildings;

    /** Every building there is, by name. */
    public static synchronized Map<String, Building> buildings() {
        if (buildings == null) {
            Map<String, Building> out = new LinkedHashMap<>();
            try (InputStream in = Growth.class.getResourceAsStream(PATH);
                BufferedReader r = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
                for (String line = r.readLine(); line != null; line = r.readLine()) {
                    if (line.startsWith("#") || line.isBlank()) {
                        continue;
                    }
                    String[] p = line.trim().split(" ");
                    List<Spot> spots = new ArrayList<>();
                    for (int i = 9; i < p.length; i++) {
                        String[] s = p[i].split(":");
                        spots.add(new Spot(s[0], Integer.parseInt(s[1]), Integer.parseInt(s[2]), Integer.parseInt(s[3])));
                    }
                    out.put(p[0], new Building(p[0], p[1], p[2], Integer.parseInt(p[3]), Integer.parseInt(p[4]), Integer.parseInt(p[5]),
                        Integer.parseInt(p[6]), Integer.parseInt(p[7]), Integer.parseInt(p[8]), List.copyOf(spots)));
                }
            } catch (java.io.IOException | RuntimeException unreadable) {
                throw new IllegalStateException("the towns' buildings cannot be read", unreadable);
            }
            buildings = out;
        }
        return buildings;
    }

    /** What a town of {@code style} grows by, in the order it is given room: the manor, the estate, then its rows as {@code seed} has them. */
    public static List<Building> order(String style, long seed) {
        List<Building> great = new ArrayList<>();
        List<Building> rows = new ArrayList<>();
        for (Building b : buildings().values()) {
            if (b.style.equals(style)) {
                (b.row() ? rows : great).add(b);
            }
        }
        java.util.Collections.shuffle(rows, new Random(seed));
        great.addAll(rows.subList(0, Math.min(ROWS, rows.size())));
        return great;
    }

    /** Where the cell (bx, bz) of a building's plan is with its least corner at (x, z), turned. */
    static int[] place(Building b, int x, int z, int turn, int bx, int bz) {
        return switch (turn) {
            case 1 -> new int[] {x + b.d - 1 - bz, z + bx};
            case 2 -> new int[] {x + b.w - 1 - bx, z + b.d - 1 - bz};
            case 3 -> new int[] {x + bz, z + b.w - 1 - bx};
            default -> new int[] {x + bx, z + bz};
        };
    }

    // ------------------------------------------------------------------------------------------------------------------ the plan
    /** Finds room for a town's buildings, one at each {@link #step}. */
    public static final class Planner {
        private final Land land;
        private final List<Building> order;
        private final int midX;
        private final int midZ;
        private final Random random;
        private final List<Plot> plots = new ArrayList<>();
        private int next;
        private final int[] way = new int[N * N];
        private final byte[] from = new byte[N * N];
        private final int[] taken = new int[(N + 1) * (N + 1)];
        private final int[] shut = new int[(N + 1) * (N + 1)];

        public Planner(Land land, String style, int midX, int midZ, long seed) {
            this.land = land;
            this.order = order(style, seed);
            this.midX = midX;
            this.midZ = midZ;
            this.random = new Random(seed ^ 0x5EA70175L);
            this.joined();
        }

        /** Only the streets one can walk from one to the next are the town's: a low wall or a flat roof of the same stone is not. */
        private void joined() {
            int[] part = new int[N * N];
            int[] queue = new int[N * N];
            int parts = 0;
            int largest = 0;
            int most = 0;
            for (int k = 0; k < N * N; k++) {
                if (this.land.kind[k] != STREET || part[k] != 0) {
                    continue;
                }
                int head = 0;
                int tail = 0;
                part[k] = ++parts;
                queue[tail++] = k;
                while (head < tail) {
                    int c = queue[head++];
                    for (int[] s : SIDES) {
                        int a = c % N + s[0];
                        int b = c / N + s[1];
                        int m = b * N + a;
                        if (a >= 0 && b >= 0 && a < N && b < N && this.land.kind[m] == STREET && part[m] == 0
                            && Math.abs(this.land.top[m] - this.land.top[c]) <= 1) {
                            part[m] = parts;
                            queue[tail++] = m;
                        }
                    }
                }
                if (tail > most) {
                    most = tail;
                    largest = parts;
                }
            }
            for (int k = 0; k < N * N; k++) {
                if (this.land.kind[k] == STREET && part[k] != largest) {
                    this.land.kind[k] = TAKEN;
                }
            }
        }

        /** The next building is given its room (or none if there is none for it); false when all have been. */
        public boolean step() {
            if (this.next >= this.order.size()) {
                return false;
            }
            Building b = this.order.get(this.next++);
            this.ways();
            this.sums();
            Plot found = this.find(b, EVEN);
            if (found == null && !b.row()) {
                found = this.find(b, EVEN_LEAST);
            }
            if (found != null) {
                this.plots.add(found);
                this.settle(found);
            }
            return this.next < this.order.size();
        }

        public List<Plot> plots() {
            return this.plots;
        }

        /** How far each free cell is from the town's streets, over free ground without a step of more than a block. */
        private void ways() {
            Arrays.fill(this.way, Integer.MAX_VALUE);
            List<List<Integer>> rings = new ArrayList<>();
            for (int i = 0; i <= WAY + 8; i++) {
                rings.add(new ArrayList<>());
            }
            for (int k = 0; k < N * N; k++) {
                if (this.land.kind[k] == STREET) {
                    this.way[k] = 0;
                    rings.get(0).add(k);
                }
            }
            for (int c = 0; c <= WAY; c++) {
                List<Integer> ring = rings.get(c);
                for (int n = 0; n < ring.size(); n++) {
                    int k = ring.get(n);
                    if (this.way[k] != c) {
                        continue;
                    }
                    int i = k % N;
                    int j = k / N;
                    for (int s = 0; s < 4; s++) {
                        int a = i + SIDES[s][0];
                        int b = j + SIDES[s][1];
                        if (a < 0 || b < 0 || a >= N || b >= N) {
                            continue;
                        }
                        int m = b * N + a;
                        int up = Math.abs(this.land.top[m] - this.land.top[k]);
                        if (this.land.kind[m] != FREE || up > 1) {
                            continue;
                        }
                        int cost = c + 2 + up * 2;
                        if (cost < this.way[m] && cost <= WAY) {
                            this.way[m] = cost;
                            this.from[m] = (byte) ((s + 2) % 4);
                            rings.get(cost).add(m);
                        }
                    }
                }
            }
        }

        private void sums() {
            for (int j = 0; j < N; j++) {
                int a = 0;
                int b = 0;
                for (int i = 0; i < N; i++) {
                    byte what = this.land.kind[j * N + i];
                    a += what == TAKEN || what == UNSEEN ? 1 : 0;
                    b += what != FREE ? 1 : 0;
                    this.taken[(j + 1) * (N + 1) + i + 1] = this.taken[j * (N + 1) + i + 1] + a;
                    this.shut[(j + 1) * (N + 1) + i + 1] = this.shut[j * (N + 1) + i + 1] + b;
                }
            }
        }

        private static int sum(int[] sums, int i0, int j0, int i1, int j1) {
            return sums[(j1 + 1) * (N + 1) + i1 + 1] - sums[j0 * (N + 1) + i1 + 1] - sums[(j1 + 1) * (N + 1) + i0] + sums[j0 * (N + 1) + i0];
        }

        private Plot find(Building b, int even) {
            Plot best = null;
            double least = Double.MAX_VALUE;
            for (int turn = 0; turn < 4; turn++) {
                int w = turn % 2 == 0 ? b.w : b.d;
                int d = turn % 2 == 0 ? b.d : b.w;
                for (int j = ROUND; j + d + ROUND <= N; j += 2) {
                    for (int i = ROUND; i + w + ROUND <= N; i += 2) {
                        if (sum(this.shut, i - 1, j - 1, i + w, j + d) > 0
                            || sum(this.taken, i - ROUND, j - ROUND, i + w + ROUND - 1, j + d + ROUND - 1) > 0) {
                            continue;
                        }
                        int x = this.land.x0 + i;
                        int z = this.land.z0 + j;
                        double away = Math.hypot(x + w / 2.0 - this.midX, z + d / 2.0 - this.midZ);
                        if (away > REACH) {
                            continue;
                        }
                        int[] gate = place(b, x, z, turn, b.gate, -1);
                        int g = this.land.index(gate[0], gate[1]);
                        if (g < 0 || this.way[g] == Integer.MAX_VALUE) {
                            continue;
                        }
                        double score = this.way[g] * 0.5 + away * 0.3;
                        if (score >= least) {
                            continue;
                        }
                        int[] level = this.level(i, j, w, d);
                        if (level[1] > even || Math.abs(this.land.top[g] - level[0]) > 2) {
                            continue;
                        }
                        score += level[1] * 4.0 + this.random.nextDouble() * 4.0;
                        if (score < least) {
                            least = score;
                            best = new Plot(b, x, level[0], z, turn, this.street(g), 0);
                        }
                    }
                }
            }
            return best;
        }

        /** The level a building stands on there (the middle one of the ground's), and how much the ground rises and falls under it. */
        private int[] level(int i, int j, int w, int d) {
            int low = Integer.MAX_VALUE;
            int high = Integer.MIN_VALUE;
            int[] seen = new int[((w + 2) / 3) * ((d + 2) / 3)];
            int n = 0;
            for (int b = 0; b < d; b += 3) {
                for (int a = 0; a < w; a += 3) {
                    int y = this.land.top[(j + b) * N + i + a];
                    low = Math.min(low, y);
                    high = Math.max(high, y);
                    seen[n++] = y;
                }
            }
            Arrays.sort(seen, 0, n);
            return new int[] {seen[n / 2], high - low};
        }

        private List<int[]> street(int g) {
            List<int[]> out = new ArrayList<>();
            int k = g;
            while (this.land.kind[k] != STREET) {
                int i = k % N;
                int j = k / N;
                out.add(new int[] {this.land.x0 + i, this.land.z0 + j});
                int[] s = SIDES[this.from[k]];
                k = (j + s[1]) * N + i + s[0];
            }
            return out;
        }

        /** Its ground is taken, and its street is one of the town's from now on. */
        private void settle(Plot p) {
            for (int z = p.z; z < p.z + p.deep(); z++) {
                for (int x = p.x; x < p.x + p.wide(); x++) {
                    this.land.kind[this.land.index(x, z)] = TAKEN;
                }
            }
            for (int[] c : p.street) {
                for (int[] at : paved(c)) {
                    int k = this.land.index(at[0], at[1]);
                    if (k >= 0 && this.land.kind[k] == FREE) {
                        this.land.kind[k] = STREET;
                    }
                }
            }
        }
    }

    /** The cells a street is paved on at one of its own: that and the four beside it. */
    public static int[][] paved(int[] c) {
        return new int[][] {{c[0], c[1]}, {c[0] + 1, c[1]}, {c[0] - 1, c[1]}, {c[0], c[1] + 1}, {c[0], c[1] - 1}};
    }

    // ------------------------------------------------------------------------------------------------------------------ as it is saved
    /** The plots as text: a building's name, its place, turn and state, and its street as its first cell and the way on from each. */
    public static String text(List<Plot> plots) {
        StringBuilder out = new StringBuilder();
        for (Plot p : plots) {
            out.append(out.length() == 0 ? "" : ";").append(p.building.name).append(',').append(p.x).append(',').append(p.y).append(',').append(p.z)
                .append(',').append(p.turn).append(',').append(p.state);
            if (!p.street.isEmpty()) {
                out.append(',').append(p.street.get(0)[0]).append(',').append(p.street.get(0)[1]).append(',');
                for (int i = 1; i < p.street.size(); i++) {
                    int dx = p.street.get(i)[0] - p.street.get(i - 1)[0];
                    int dz = p.street.get(i)[1] - p.street.get(i - 1)[1];
                    out.append(dz < 0 ? 'n' : dx > 0 ? 'e' : dz > 0 ? 's' : 'w');
                }
            }
        }
        return out.toString();
    }

    /** Read back; a plot that cannot be is left out. */
    public static List<Plot> read(String text) {
        List<Plot> out = new ArrayList<>();
        for (String one : text.split(";")) {
            try {
                String[] p = one.split(",", -1);
                Building b = buildings().get(p[0]);
                if (b == null) {
                    continue;
                }
                List<int[]> street = new ArrayList<>();
                if (p.length > 8) {
                    int x = Integer.parseInt(p[6]);
                    int z = Integer.parseInt(p[7]);
                    street.add(new int[] {x, z});
                    for (char c : p[8].toCharArray()) {
                        int[] s = SIDES["nesw".indexOf(c)];
                        x += s[0];
                        z += s[1];
                        street.add(new int[] {x, z});
                    }
                }
                out.add(new Plot(b, Integer.parseInt(p[1]), Integer.parseInt(p[2]), Integer.parseInt(p[3]), Integer.parseInt(p[4]), street,
                    Integer.parseInt(p[5])));
            } catch (RuntimeException unreadable) {
                // a plot of another version's
            }
        }
        return out;
    }
}
