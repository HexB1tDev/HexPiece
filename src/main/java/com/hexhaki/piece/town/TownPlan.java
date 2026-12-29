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

import com.hexhaki.piece.ruin.Carving;
import com.hexhaki.piece.ruin.Find;
import com.hexhaki.piece.ruin.Grain;
import com.hexhaki.piece.ruin.OldWorld;
import com.hexhaki.piece.ruin.Sculpture;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Set;

/**
 * A town worked out on the land it is to stand on (pure): its square and the great houses round it, the streets that leave it, the rows along
 * them, the wall and its gate towards the sea, the fields and the mill before it, the road down to the shore and the harbour at its end. One
 * ground for all of it: the land's own, drawn level only as far as a street has to be walked and a house has to stand, and led over into the
 * hills beyond. A house stands at the level of the street before its door.
 */
public final class TownPlan {
    /** What covers a column that is the town's own. */
    public static final byte WILD = 0;
    public static final byte SQUARE = 1;
    public static final byte STREET = 2;
    public static final byte LANE = 3;
    public static final byte ROAD = 4;
    public static final byte QUAY = 5;
    public static final byte BRIDGE = 6;
    public static final byte PAD = 7;
    /** The first level over the sea. */
    public static final int SEA = 64;
    /** Half the square, half a street, half a lane. */
    private static final int HALF = 14;
    private static final int WIDE = 2;
    private static final int NARROW = 1;
    /** How far from the middle the gate lies, the lanes reach to the sides and to the back. */
    private static final int GATE = 66;
    private static final int SIDES = 58;
    private static final int BACK = 50;
    /** A street rises one block in so many; the banks beside it one in two. */
    private static final double CLIMB = 0.25;
    private static final double BANK = 0.55;
    /** The land is led over to the town no farther from it than where the most and the least it may rise lie so far apart. */
    private static final double NEAR = 60.0;
    /** How far the harbour may lie from the town (blocks). */
    private static final int FAR = 560;
    /** What no town is without: the land is cut for it, whatever that takes. */
    private static final Set<String> GREAT = Set.of("MAYOR", "INN", "STORE", "NOBLE", "BAKERY", "DOCTOR", "SMITHY");
    /** Homes in the rows, at most. */
    private static final int HOMES = 26;

    /** A house or a work of the town, carved: the columns it has anything on, and how far out its front stands (its eaves and signs hang over). */
    static final class Cut {
        final Carving of;
        final int x0;
        final int z0;
        final int x1;
        final int z1;
        final int front;

        Cut(Carving of) {
            this.of = of;
            int ax = Integer.MAX_VALUE;
            int az = Integer.MAX_VALUE;
            int bx = Integer.MIN_VALUE;
            int bz = Integer.MIN_VALUE;
            int out = Integer.MIN_VALUE;
            for (int x = of.x0; x < of.x0 + of.nx; x++) {
                for (int z = of.z0; z < of.z0 + of.nz; z++) {
                    boolean any = false;
                    for (int y = of.y0; y < of.y0 + of.ny && !any; y++) {
                        any = !of.block(x, y, z).isEmpty() && !of.block(x, y, z).equals(Sculpture.AIR);
                    }
                    if (any) {
                        ax = Math.min(ax, x);
                        az = Math.min(az, z);
                        bx = Math.max(bx, x);
                        bz = Math.max(bz, z);
                        out = of.away(x, z) == 0.0 ? Math.max(out, z) : out;
                    }
                }
            }
            this.x0 = ax;
            this.z0 = az;
            this.x1 = bx;
            this.z1 = bz;
            this.front = out;
        }

        int wide() {
            return this.x1 - this.x0 + 1;
        }

        /** The land it takes up at (x, z), turned: least x, z, most x, z. */
        int[] land(int x, int z, int turn) {
            int ax = OldWorld.turnX(turn, this.x0, this.z0);
            int az = OldWorld.turnZ(turn, this.x0, this.z0);
            int bx = OldWorld.turnX(turn, this.x1, this.z1);
            int bz = OldWorld.turnZ(turn, this.x1, this.z1);
            return new int[] {x + Math.min(ax, bx), z + Math.min(az, bz), x + Math.max(ax, bx), z + Math.max(az, bz)};
        }
    }

    /** One thing the town has, in its place: its own origin on (x, y, z), {@code y} its first level over the ground. */
    public static final class Lot {
        public final String what;
        public final Carving of;
        public final int x;
        public final int y;
        public final int z;
        public final int turn;
        public final int x0;
        public final int z0;
        public final int x1;
        public final int z1;
        /** It stands in the water on its own feet: no ground is made under it. */
        public final boolean wet;

        final Cut cut;

        Lot(String what, Cut cut, int x, int y, int z, int turn, boolean wet) {
            this.what = what;
            this.cut = cut;
            this.of = cut.of;
            this.x = x;
            this.y = y;
            this.z = z;
            this.turn = turn;
            this.wet = wet;
            int[] land = cut.land(x, z, turn);
            this.x0 = land[0];
            this.z0 = land[1];
            this.x1 = land[2];
            this.z1 = land[3];
        }

        public boolean over(int px, int pz) {
            return px >= this.x0 && px <= this.x1 && pz >= this.z0 && pz <= this.z1;
        }

        public String block(int px, int py, int pz) {
            return this.of.block(OldWorld.backX(this.turn, px - this.x, pz - this.z), py - this.y, OldWorld.backZ(this.turn, px - this.x, pz - this.z));
        }

        /** Whether it stands on the column itself, not only hangs over it. */
        public boolean foot(int px, int pz) {
            return this.of.away(OldWorld.backX(this.turn, px - this.x, pz - this.z), OldWorld.backZ(this.turn, px - this.x, pz - this.z)) == 0.0;
        }

        /** {@code before} blocks before the middle of its front. */
        public int[] front(int before) {
            int z = this.cut.front + before;
            return new int[] {this.x + OldWorld.turnX(this.turn, 0, z), this.z + OldWorld.turnZ(this.turn, 0, z)};
        }
    }

    public final House.Look look;
    public final long seed;
    /** The middle of the square, and which way the gate and the sea lie. */
    public final int midX;
    public final int midZ;
    public final int turn;
    public final List<Lot> lots = new ArrayList<>();
    /** The land it is worked out on: least x, z, and how far it reaches. */
    public final int x0;
    public final int z0;
    public final int nx;
    public final int nz;
    /** Where the harbour's quay meets the shore, and which way the sea lies from there; null: the town has none. */
    public final int[] harbour;

    private final OldWorld.Land land;
    private final Map<Long, Integer> heights = new HashMap<>();
    private final Map<String, Cut> carved = new HashMap<>();
    private final byte[] what;
    private final short[] level;
    private final float[] low;
    private final float[] high;
    /** The chunks it has anything in. */
    private final Set<Long> mine = new java.util.HashSet<>();
    /** The town's walls are laid out here: no column outside is within them. */
    private int[] walls;

    /** The town of {@code seed} about (x, z) of {@code land} (the first level over the ground of any column). */
    public TownPlan(long seed, int x, int z, OldWorld.Land land) {
        this.seed = seed;
        this.land = land;
        this.look = House.Look.values()[(int) (Grain.at(seed, 1, 0, 0) * House.Look.values().length)];
        int[] mid = this.flattest(x, z);
        this.midX = mid[0];
        this.midZ = mid[1];
        this.harbour = this.shore();
        this.turn = this.harbour == null ? (int) (Grain.at(seed, 2, 0, 0) * 4.0) : OldWorld.facing(this.harbour[0] - this.midX, this.harbour[1] - this.midZ);
        int more = 118;
        int ax = this.midX - more;
        int az = this.midZ - more;
        int bx = this.midX + more;
        int bz = this.midZ + more;
        if (this.harbour != null) {
            ax = Math.min(ax, this.harbour[0] - 64);
            az = Math.min(az, this.harbour[1] - 64);
            bx = Math.max(bx, this.harbour[0] + 64);
            bz = Math.max(bz, this.harbour[1] + 64);
        }
        this.x0 = ax;
        this.z0 = az;
        this.nx = bx - ax + 1;
        this.nz = bz - az + 1;
        this.what = new byte[this.nx * this.nz];
        this.level = new short[this.nx * this.nz];
        this.low = new float[this.nx * this.nz];
        this.high = new float[this.nx * this.nz];
        this.town();
        if (this.harbour != null) {
            this.quay();
        }
        this.road();
        this.before();
        this.lamps();
        this.banks();
        this.chunksOf();
    }

    // ------------------------------------------------------------------------------------------------------------------- the land as it lies
    /** The level of the top block of the ground, looked up every four blocks and drawn between those. */
    double lies(double x, double z) {
        int gx = (int) Math.floor(x / 4.0);
        int gz = (int) Math.floor(z / 4.0);
        double fx = x / 4.0 - gx;
        double fz = z / 4.0 - gz;
        double a = this.height(gx, gz) * (1.0 - fx) + this.height(gx + 1, gz) * fx;
        double b = this.height(gx, gz + 1) * (1.0 - fx) + this.height(gx + 1, gz + 1) * fx;
        return a * (1.0 - fz) + b * fz;
    }

    private int height(int gx, int gz) {
        return this.heights.computeIfAbsent((long) gx << 32 | gz & 0xFFFFFFFFL, k -> this.land.height(gx * 4, gz * 4) - 1);
    }

    private double lies(int x, int z, int step) {
        return this.height(Math.floorDiv(x, step) * step / 4, Math.floorDiv(z, step) * step / 4);
    }

    /** The flattest middle within a few blocks of (x, z). */
    private int[] flattest(int x, int z) {
        int[] best = {x, z};
        double least = Double.MAX_VALUE;
        for (int dx = -32; dx <= 32; dx += 16) {
            for (int dz = -32; dz <= 32; dz += 16) {
                double sum = 0.0;
                double sq = 0.0;
                double wet = 0.0;
                int n = 0;
                for (int i = -64; i <= 64; i += 16) {
                    for (int k = -64; k <= 64; k += 16) {
                        double h = this.lies(x + dx + i, z + dz + k, 8);
                        sum += h;
                        sq += h * h;
                        wet += h < SEA ? 1.0 : 0.0;
                        n++;
                    }
                }
                double rough = sq / n - sum / n * (sum / n) + wet * 40.0 + Math.hypot(dx, dz) * 0.15;
                if (rough < least) {
                    least = rough;
                    best = new int[] {x + dx, z + dz};
                }
            }
        }
        return best;
    }

    /** Where the harbour goes: the nearest shore whose land is low and whose sea lies open and deep before it: x, z, which way the sea lies. */
    private int[] shore() {
        int[] best = null;
        double least = Double.MAX_VALUE;
        for (int k = 0; k < 40; k++) {
            double a = Math.PI * 2.0 * k / 40.0;
            double cx = Math.cos(a);
            double cz = Math.sin(a);
            int turn = OldWorld.facing(cx, cz);
            int sx = OldWorld.turnX(turn, 0, 1);
            int sz = OldWorld.turnZ(turn, 0, 1);
            double steep = 0.0;
            double last = this.lies(this.midX, this.midZ, 8);
            for (int r = 24; r <= FAR && r < least; r += 8) {
                int x = (int) Math.round(this.midX + cx * r);
                int z = (int) Math.round(this.midZ + cz * r);
                double h = this.lies(x, z, 8);
                steep += Math.max(0.0, Math.abs(h - last) - 3.0);
                last = h;
                if (r < 130 || h >= SEA - 2) {
                    continue;
                }
                // down to the line where the sea meets the land, straight out from there
                int n = 0;
                while (n < 28 && this.lies(x, z) < SEA - 2) {
                    x -= sx;
                    z -= sz;
                    n++;
                }
                double bad = n >= 28 ? 1000.0 : 0.0;
                for (int out = 8; out <= 56; out += 8) {
                    for (int side = -24; side <= 24; side += 24) {
                        double d = this.lies(x + sx * out + sz * side, z + sz * out - sx * side, 8);
                        bad += d >= SEA - 2 ? out > 16 ? 30.0 : 4.0 : out >= 24 && d > SEA - 6 ? 4.0 : 0.0;
                    }
                }
                for (int in = 8; in <= 24; in += 8) {
                    for (int side = -24; side <= 24; side += 12) {
                        double h2 = this.lies(x - sx * in + sz * side, z - sz * in - sx * side, 8);
                        bad += h2 < SEA - 2 ? 8.0 : Math.max(0.0, h2 - SEA - 5) * 1.5;
                    }
                }
                for (int out = 0; out < 16 && this.lies(x, z) > SEA - 5; out++) {
                    x += sx;
                    z += sz;
                }
                x -= sx * 6;
                z -= sz * 6;
                double score = r + steep * 2.0 + bad;
                if (score < least && bad < 170.0) {
                    least = score;
                    best = new int[] {x, z, turn};
                }
                break;
            }
        }
        return best;
    }

    // ------------------------------------------------------------------------------------------------------------------- the columns
    private int at(int x, int z) {
        return x < this.x0 || z < this.z0 || x >= this.x0 + this.nx || z >= this.z0 + this.nz ? -1 : x - this.x0 + (z - this.z0) * this.nx;
    }

    /** What covers the column (x, z). */
    public byte what(int x, int z) {
        int k = this.at(x, z);
        return k < 0 ? WILD : this.what[k];
    }

    /** The level of the ground's top block where the town has laid it down (what: not {@link #WILD}). */
    public int level(int x, int z) {
        return this.level[this.at(x, z)];
    }

    /** The level the land's own ground {@code lies} comes to beside the town: as it is, unless it stands over a street or falls away from it too steeply. */
    public int bank(int x, int z, int lies) {
        int k = this.at(x, z);
        if (k < 0 || this.high[k] >= lies && this.low[k] <= lies) {
            return lies;
        }
        double soft = 0.9 * Grain.soft(this.seed + 5, x / 5.0, 0, z / 5.0);
        double to = this.low[k] > this.high[k] ? (this.low[k] + this.high[k]) * 0.5 : lies > this.high[k] ? Math.min(lies, this.high[k] + Math.max(0.0, soft)) : Math.max(lies, this.low[k] - Math.max(0.0, soft));
        return (int) Math.round(to);
    }

    private void lay(int x, int z, byte of, int level) {
        int k = this.at(x, z);
        if (k >= 0) {
            this.what[k] = of;
            this.level[k] = (short) level;
        }
    }

    /** Where the quest board may stand on the square, the best first: x, z and the way it looks (town/BoardSpot), toward the fountain. */
    public List<int[]> boards() {
        List<int[]> out = new ArrayList<>();
        for (int v : new int[] {HALF - 2, HALF - 3, HALF - 1}) {
            for (int u : new int[] {6, -6, 5, -5, 7, -7}) {
                for (int[] at : new int[][] {{u, -v, 0, 1}, {u, v, 0, -1}, {v, u, -1, 0}, {-v, u, 1, 0}}) {
                    int x = this.wx(at[0], at[1]);
                    int z = this.wz(at[0], at[1]);
                    out.add(new int[] {x, z, BoardSpot.toward(0, 0, OldWorld.turnX(this.turn, at[2], at[3]), OldWorld.turnZ(this.turn, at[2], at[3]))});
                }
            }
        }
        return out;
    }

    /** From the town's own place (u to the side, v towards the sea) into the world. */
    private int wx(int u, int v) {
        return this.midX + OldWorld.turnX(this.turn, u, v);
    }

    private int wz(int u, int v) {
        return this.midZ + OldWorld.turnZ(this.turn, u, v);
    }

    private Cut carve(String what, long of) {
        return this.carved.computeIfAbsent(what + of, k -> {
            Sculpture s = null;
            for (Works w : Works.values()) {
                if (w.name().equals(what)) {
                    s = Works.of(w, this.look, of);
                }
            }
            return new Cut(Carving.of(s == null ? House.of(House.Kind.valueOf(what), this.look, of) : s, Find.DEEP).plain());
        });
    }

    // ------------------------------------------------------------------------------------------------------------------- inside the wall
    /** The level the town's ground is drawn to: no steeper than one walks, half way between what would have to go and what would have to come. */
    private double[] civil;
    private int civilX;
    private int civilZ;
    private int civilN;

    private void level() {
        int r = 96;
        int n = r * 2 + 1;
        double[] up = new double[n * n];
        double[] down = new double[n * n];
        for (int i = 0; i < n; i++) {
            for (int k = 0; k < n; k++) {
                up[i + k * n] = down[i + k * n] = Math.max(SEA, this.lies(this.midX - r + i, this.midZ - r + k));
            }
        }
        spread(up, n, n, CLIMB, true);
        spread(down, n, n, CLIMB, false);
        this.civil = new double[n * n];
        for (int k = 0; k < n * n; k++) {
            this.civil[k] = (up[k] + down[k]) * 0.5;
        }
        this.civilX = this.midX - r;
        this.civilZ = this.midZ - r;
        this.civilN = n;
        double square = Math.round(this.civil[r + r * n]);
        for (int i = 0; i < n; i++) {
            for (int k = 0; k < n; k++) {
                double off = Math.max(0, Math.max(Math.abs(i - r), Math.abs(k - r)) - HALF - 1) * CLIMB;
                this.civil[i + k * n] = Math.max(square - off, Math.min(square + off, this.civil[i + k * n]));
            }
        }
    }

    /** The greatest (or the least) every cell is held to by all the others, a step of {@code slope} for every block between them. */
    private static void spread(double[] of, int nx, int nz, double slope, boolean most) {
        double side = most ? -slope : slope;
        for (int pass = 0; pass < 2; pass++) {
            for (int q = 0; q < nx * nz; q++) {
                int at = pass == 0 ? q : nx * nz - 1 - q;
                int i = at % nx;
                int k = at / nx;
                int d = pass == 0 ? -1 : 1;
                double v = of[at];
                if (i + d >= 0 && i + d < nx) {
                    v = most ? Math.max(v, of[at + d] + side) : Math.min(v, of[at + d] + side);
                }
                if (k + d >= 0 && k + d < nz) {
                    v = most ? Math.max(v, of[at + d * nx] + side) : Math.min(v, of[at + d * nx] + side);
                }
                of[at] = v;
            }
        }
    }

    private int civil(int x, int z) {
        int i = Math.max(0, Math.min(this.civilN - 1, x - this.civilX));
        int k = Math.max(0, Math.min(this.civilN - 1, z - this.civilZ));
        return (int) Math.round(this.civil[i + k * this.civilN]);
    }

    private void town() {
        this.level();
        for (int u = -HALF; u <= HALF; u++) {
            for (int v = -HALF; v <= HALF; v++) {
                int x = this.wx(u, v);
                int z = this.wz(u, v);
                this.lay(x, z, SQUARE, this.civil(x, z));
            }
        }
        int bend = this.pick(11, -5, 5);
        int west = this.pick(12, -12, -9);
        int east = this.pick(13, -12, -9) * (this.pick(20, 0, 1) == 0 ? 1 : -1);
        int low1 = this.pick(14, 36, 42);
        int low2 = low1 + (this.pick(15, 0, 1) == 0 ? -1 : 1) * this.pick(16, 4, 7);
        int side1 = -this.pick(17, 40, 45);
        int side2 = this.pick(18, 40, 45);
        int back = -this.pick(19, 38, 43);
        // the street to the gate, a bend in it; the street through the square; the lanes that close the round
        this.street(0, HALF + 1, 0, 24, WIDE, STREET);
        this.street(0, 24, bend, 24, WIDE, STREET);
        this.street(bend, 24, bend, GATE - 14, WIDE, STREET);
        this.street(bend, GATE - 14, 0, GATE - 14, WIDE, STREET);
        this.street(0, GATE - 14, 0, GATE + 10, WIDE, STREET);
        this.street(-HALF - 1, west, side1, west, WIDE, STREET);
        this.street(HALF + 1, east, side2, east, WIDE, STREET);
        this.street(side1, west, -SIDES, west, NARROW, LANE);
        this.street(side2, east, SIDES, east, NARROW, LANE);
        this.street(side1, low1, bend, low1, NARROW, LANE);
        this.street(bend, low2, side2, low2, NARROW, LANE);
        this.street(side1, back, side1, low1, NARROW, LANE);
        this.street(side2, back + 3, side2, low2, NARROW, LANE);
        this.street(side1, back, 4, back, NARROW, LANE);
        this.street(4, back, 4, back + 3, NARROW, LANE);
        this.street(4, back + 3, side2, back + 3, NARROW, LANE);
        this.gate(back - 14);
        // the square: the fountain, the great houses round it, stalls and trees at its corners
        this.put("FOUNTAIN", 0, 0, 0, 0, true);
        this.put("MAYOR", 0, -HALF - 1 - this.carve("MAYOR", this.seed).front, 0, this.seed, false);
        List<String> trades = new ArrayList<>(Arrays.asList("NOBLE", "BAKERY", "DOCTOR", "SMITHY"));
        if (!this.beside("STORE", 1, east)) {
            trades.add(0, "STORE");
        }
        if (!this.beside("INN", -1, west)) {
            trades.add(0, "INN");
        }
        for (int k = 0; k < 4; k++) {
            int u = (k & 1) == 0 ? -10 : 10;
            int v = (k & 2) == 0 ? -10 : 10;
            this.put(k == 0 || k == 3 ? "TREE" : "STALL", u, v, v < 0 ? 0 : 2, k == 0 || k == 3 ? k : this.seed + k, true);
        }
        // the trades nearest the square, then homes
        this.along(trades, bend, HALF + 3, GATE - 15, true);
        this.along(trades, west, -HALF - 3, -SIDES - 4, false);
        this.along(trades, east, HALF + 3, SIDES + 4, false);
        this.along(trades, low1, bend - 4, side1 + 2, false);
        this.along(trades, low2, bend + 4, side2 - 2, false);
        this.along(trades, side1, back + 3, low1 - 2, true);
        this.along(trades, side2, back + 6, low2 - 2, true);
        this.along(trades, back, side1 + 3, 2, false);
        this.along(trades, back + 3, 6, side2 - 3, false);
        this.gardens();
        this.commons();
    }

    private int pick(int what, int from, int to) {
        return from + (int) (Grain.at(this.seed, what, 7, 3) * (to - from + 1));
    }

    /** A paved way from (u0, v0) to (u1, v1), {@code half} to each side of its middle. */
    private void street(int u0, int v0, int u1, int v1, int half, byte of) {
        for (int u = Math.min(u0, u1) - half; u <= Math.max(u0, u1) + half; u++) {
            for (int v = Math.min(v0, v1) - half; v <= Math.max(v0, v1) + half; v++) {
                int x = this.wx(u, v);
                int z = this.wz(u, v);
                byte is = this.what(x, z);
                if (is == WILD || is == LANE && of == STREET) {
                    this.lay(x, z, of, this.civil(x, z));
                }
            }
        }
    }

    /**
     * {@code what} at (u, v), turned by {@code q} quarters from looking towards the sea. It must lie free, {@code paved} things on the pavement;
     * what only hangs over may hang over a street. Its level is that of the ground before its front. False when it does not go there.
     */
    private boolean put(String what, int u, int v, int q, long of, boolean paved) {
        return this.set(what, this.wx(u, v), this.wz(u, v), this.turn + q & 3, of, paved, Integer.MIN_VALUE, false);
    }

    private boolean set(String what, int x, int z, int turn, long of, boolean paved, int y, boolean wet) {
        Cut c = this.carve(what, of);
        int[] on = c.land(x, z, turn);
        Lot lot = new Lot(what, c, x, 0, z, turn, wet);
        if (y == Integer.MIN_VALUE) {
            int[] door = lot.front(1);
            int k = this.at(door[0], door[1]);
            y = (k >= 0 && this.what[k] != WILD && this.what[k] != PAD ? this.level[k] : this.civil(door[0], door[1])) + 1;
        }
        boolean joins = what.equals("TOWER") || what.equals("GATE");
        for (int px = on[0]; px <= on[2] && !joins; px++) {
            for (int pz = on[1]; pz <= on[3]; pz++) {
                byte is = this.what(px, pz);
                boolean foot = lot.foot(px, pz);
                if (is == PAD || foot && !paved && !wet && is != WILD || !paved && !wet && foot && Math.abs(this.lies(px, pz) - y + 1) > (GREAT.contains(what) ? 26.0 : 8.0)) {
                    return false;
                }
            }
        }
        for (Lot o : this.lots) {
            if (!joins && o.x0 <= on[2] && o.x1 >= on[0] && o.z0 <= on[3] && o.z1 >= on[1]) {
                return false;
            }
        }
        this.lots.add(new Lot(what, c, x, y, z, turn, wet));
        if (!wet) {
            for (int px = on[0]; px <= on[2]; px++) {
                for (int pz = on[1]; pz <= on[3]; pz++) {
                    if (lot.foot(px, pz)) {
                        this.lay(px, pz, PAD, y - 1);
                    }
                }
            }
        }
        return true;
    }

    /** A great house on the side {@code side} of the square, its front to it, clear of the street that leaves there at {@code street}. */
    private boolean beside(String kind, int side, int street) {
        Cut c = this.carve(kind, this.seed);
        int q = side < 0 ? 3 : 1;
        int[] on = c.land(0, 0, q);
        int from = street < 0 ? street + WIDE + 1 : -HALF;
        int to = street < 0 ? HALF : street - WIDE - 1;
        int v = from - on[1] + Math.max(0, (to - from + 1 - (on[3] - on[1] + 1)) / 2);
        for (int k = 0; k < 8; k++) {
            if (this.put(kind, side * (HALF + 1 + c.front), v + (k + 1) / 2 * (k % 2 == 0 ? -1 : 1), q, this.seed, false)) {
                return true;
            }
        }
        return false;
    }

    /** Houses on both sides of a street whose middle lies at {@code line}, from {@code from} on to {@code to}: along v ({@code down}) or along u. */
    private void along(List<String> trades, int line, int from, int to, boolean down) {
        int step = to > from ? 1 : -1;
        for (int side = -1; side <= 1; side += 2) {
            int at = from;
            while ((to - at) * step >= 0) {
                long homes = this.lots.stream().filter(l -> l.what.equals("HOME")).count();
                if (trades.isEmpty() && homes >= HOMES) {
                    return;
                }
                String kind = trades.isEmpty() ? "HOME" : trades.get(0);
                long of = Grain.mix(this.seed, line * 31L + side, at, down ? 1 : 0) >>> 1;
                if (!trades.isEmpty()) {
                    of = this.seed;
                }
                Cut c = this.carve(kind, of);
                int deep = c.front;
                // which way its front looks: a house on the far side of a street along u looks back towards the square
                int q = down ? side < 0 ? 3 : 1 : side < 0 ? 0 : 2;
                boolean set = false;
                int back = Grain.at(of, 5, 5, 5) < 0.3 ? 1 : 0;
                for (int half = NARROW; half <= WIDE + 1 && !set; half++) {
                    int off = side * (half + 1 + back + deep);
                    // its origin so far on that its near side comes to stand at {@code at}
                    int[] near = c.land(0, 0, q);
                    int along = down ? step > 0 ? at - near[1] : at - near[3] : step > 0 ? at - near[0] : at - near[2];
                    set = down ? this.put(kind, line + off, along, q, of, false) : this.put(kind, along, line + off, q, of, false);
                    if (set) {
                        int[] on = c.land(0, 0, q);
                        at += step * ((down ? on[3] - on[1] : on[2] - on[0]) + 1 + 1 + (int) (Grain.at(of, 6, 6, 6) * 3.0));
                        if (!trades.isEmpty()) {
                            trades.remove(0);
                        }
                    }
                }
                if (!set) {
                    at += step;
                }
            }
        }
    }

    /** Behind the houses, wherever there is room for one, a garden with its back to nobody. */
    private void gardens() {
        for (Lot l : new ArrayList<>(this.lots)) {
            if (!l.what.equals("HOME") && !l.what.equals("DOCTOR") && !l.what.equals("INN") && !l.what.equals("NOBLE")) {
                continue;
            }
            long of = Grain.mix(this.seed, l.x, l.z, 9) >>> 1;
            for (int off = 0; off < 3; off++) {
                int z = l.cut.z0 - 4 - off;
                int x = l.x + OldWorld.turnX(l.turn, 0, z);
                int zz = l.z + OldWorld.turnZ(l.turn, 0, z);
                if (this.set("GARDEN", x, zz, l.turn, of % 6, false, this.civil(x, zz) + 1, false)) {
                    break;
                }
            }
        }
    }

    /** The land left inside the wall: a well, kitchen fields, trees with a seat round them. */
    private void commons() {
        String[] all = {"WELL", "FIELD", "TREE", "FIELD", "TREE", "TREE", "FIELD", "TREE", "TREE"};
        int n = 0;
        for (int k = 0; k < 600 && n < all.length; k++) {
            int u = this.walls[0] + 10 + (int) (Grain.at(this.seed, 41, k, 0) * (this.walls[2] - this.walls[0] - 20));
            int v = this.walls[1] + 9 + (int) (Grain.at(this.seed, 41, k, 1) * (this.walls[3] - this.walls[1] - 18));
            int x = this.wx(u, v);
            int z = this.wz(u, v);
            int turn = (int) (Grain.at(this.seed, 41, k, 2) * 4.0);
            Cut c = this.carve(all[n], k % 5);
            int[] on = c.land(x, z, turn);
            double most = -1000.0;
            double least = 1000.0;
            boolean free = true;
            for (int px = on[0] - 2; px <= on[2] + 2 && free; px += 2) {
                for (int pz = on[1] - 2; pz <= on[3] + 2 && free; pz += 2) {
                    most = Math.max(most, this.lies(px, pz));
                    least = Math.min(least, this.lies(px, pz));
                    free = this.what(px, pz) == WILD;
                }
            }
            if (free && most - least < 5.0 && this.set(all[n], x, z, turn, k % 5, false, this.civil(x, z) + 1, false)) {
                n++;
            }
        }
    }

    // ------------------------------------------------------------------------------------------------------------------- the wall
    /** The wall: from tower to tower in lengths of eight, each at the level of the land it stands on, the gate in the middle of the side to the sea. */
    private void gate(int back) {
        int a = 8;
        int left = -9 - 8 * a - 4;
        int right = 9 + 8 * a + 4;
        int deep = (GATE - back - 7) / 8;
        int top = GATE - 8 * deep - 7;
        this.walls = new int[] {left, top, right, GATE};
        int[] door = {this.wx(0, GATE), this.wz(0, GATE)};
        this.set("GATE", door[0], door[1], this.turn, 0, true, this.civil(door[0], door[1]) + 1, false);
        for (int k = 0; k < a; k++) {
            this.wall(-9 - 8 * (k + 1), GATE, 0, k);
            this.wall(10 + 8 * k, GATE, 0, k + 1);
            this.wall(-9 - 8 * (k + 1) + 7, top, 2, k + 2);
            this.wall(10 + 8 * k + 7, top, 2, k + 3);
        }
        this.wall(-1, top, 2, 1); // the back wall's middle: two lengths and a tower between
        this.wall(9, top, 2, 2);
        for (int k = 0; k < deep; k++) {
            this.wall(left, top + 4 + 8 * k, 1, k);
            this.wall(right, top + 4 + 8 * k + 7, 3, k + 1);
        }
        for (int[] c : new int[][] {{left, GATE}, {right, GATE}, {left, top}, {right, top}, {0, top}}) {
            this.set("TOWER", this.wx(c[0], c[1]), this.wz(c[0], c[1]), this.turn + (c[1] == GATE ? 0 : 2) & 3, 0, true, this.civil(this.wx(c[0], c[1]), this.wz(c[0], c[1])) + 1, false);
        }
    }

    private void wall(int u, int v, int q, int of) {
        int x = this.wx(u, v);
        int z = this.wz(u, v);
        int turn = this.turn + q & 3;
        int mx = x + OldWorld.turnX(turn, 4, 0);
        int mz = z + OldWorld.turnZ(turn, 4, 0);
        this.set("WALL", x, z, turn, of & 3, true, this.civil(mx, mz) + 1, false);
    }

    // ------------------------------------------------------------------------------------------------------------------- the road and the shore
    private int hx(int u, int v) {
        return this.harbour[0] + OldWorld.turnX(this.harbour[2], u, v);
    }

    private int hz(int u, int v) {
        return this.harbour[1] + OldWorld.turnZ(this.harbour[2], u, v);
    }

    /** The harbour: a quay along the shore, sheds and the shipwright's behind it, the pier from its middle, a crane at its edge, the light at its end. */
    private void quay() {
        for (int u = -30; u <= 30; u++) {
            for (int v = -12; v <= 7; v++) {
                this.lay(this.hx(u, v), this.hz(u, v), QUAY, SEA - 1);
            }
        }
        int t = this.harbour[2];
        this.set("PIER", this.hx(0, 8), this.hz(0, 8), t, this.seed & 3, true, SEA, true);
        this.set("CRANE", this.hx(-20, 3), this.hz(-20, 3), t, 0, true, SEA, false);
        this.set("LIGHTHOUSE", this.hx(38, 3), this.hz(38, 3), t + 1 & 3, 0, true, SEA, true);
        String[] sheds = {"WAREHOUSE", "SHIPWRIGHT", "WAREHOUSE", "HOME"};
        int at = -29;
        for (int k = 0; k < sheds.length; k++) {
            long of = this.seed + 40 + k;
            Cut c = this.carve(sheds[k], of);
            if (k == 2) {
                at = Math.max(at, 5);
            }
            int deep = c.front;
            if (this.set(sheds[k], this.hx(at - c.x0, -4 - deep), this.hz(at - c.x0, -4 - deep), t, of, true, SEA, false)) {
                at += c.wide() + 1;
            }
        }
        this.set("STALL", this.hx(14, 0), this.hz(14, 0), t + 2 & 3, this.seed + 1, true, SEA, false);
        this.set("STALL", this.hx(-8, 0), this.hz(-8, 0), t + 2 & 3, this.seed + 2, true, SEA, false);
    }

    /** The road from the gate down to the harbour (or a way out into the land), as the land lets one walk. */
    private void road() {
        int gx = this.wx(0, GATE + 10);
        int gz = this.wz(0, GATE + 10);
        int tx = this.harbour == null ? this.wx(this.pick(21, -20, 20), GATE + 46) : this.hx(0, -14);
        int tz = this.harbour == null ? this.wz(this.pick(21, -20, 20), GATE + 46) : this.hz(0, -14);
        List<double[]> way = this.way(gx, gz, tx, tz);
        for (int k = 0; k < 3; k++) { // its corners walked off
            List<double[]> soft = new ArrayList<>();
            soft.add(way.get(0));
            for (int i = 0; i + 1 < way.size(); i++) {
                double[] a = way.get(i);
                double[] b = way.get(i + 1);
                soft.add(new double[] {a[0] * 0.75 + b[0] * 0.25, a[1] * 0.75 + b[1] * 0.25});
                soft.add(new double[] {a[0] * 0.25 + b[0] * 0.75, a[1] * 0.25 + b[1] * 0.75});
            }
            soft.add(way.get(way.size() - 1));
            way = soft;
        }
        List<double[]> steps = new ArrayList<>();
        for (int i = 0; i + 1 < way.size(); i++) {
            double[] a = way.get(i);
            double[] b = way.get(i + 1);
            double l = Math.hypot(b[0] - a[0], b[1] - a[1]);
            for (double d = 0.0; d < l; d += 1.0) {
                steps.add(new double[] {a[0] + (b[0] - a[0]) * d / l, a[1] + (b[1] - a[1]) * d / l});
            }
        }
        steps.add(way.get(way.size() - 1));
        int n = steps.size();
        double[] up = new double[n];
        for (int i = 0; i < n; i++) {
            up[i] = Math.max(SEA - 1, this.lies(steps.get(i)[0], steps.get(i)[1]));
        }
        double from = this.civil(gx, gz);
        double to = this.harbour == null ? up[n - 1] : SEA - 1;
        double[] down = up.clone();
        spread(up, n, 1, 0.3, true);
        spread(down, n, 1, 0.3, false);
        double climb = Math.max(0.3, Math.abs(from - to) / Math.max(1.0, n - 8.0));
        this.steps = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            double h = (up[i] + down[i]) * 0.5;
            h = Math.max(from - i * climb, Math.min(from + i * climb, h));
            h = Math.max(to - (n - 1 - i) * climb, Math.min(to + (n - 1 - i) * climb, h));
            double[] at = steps.get(i);
            this.steps.add(new double[] {at[0], at[1], h});
            for (int dx = -2; dx <= 2; dx++) {
                for (int dz = -2; dz <= 2; dz++) {
                    int x = (int) Math.floor(at[0]) + dx;
                    int z = (int) Math.floor(at[1]) + dz;
                    if (Math.hypot(x + 0.5 - at[0], z + 0.5 - at[1]) < 2.1 && this.what(x, z) == WILD) {
                        int y = (int) Math.round(h);
                        this.lay(x, z, this.lies(x, z) < Math.min(SEA - 2, y - 3) ? BRIDGE : ROAD, y);
                    }
                }
            }
        }
    }

    /** The road's middle, step by step: x, z, its level. */
    private List<double[]> steps = new ArrayList<>();

    /** The easiest way from one place to another over a grid of eight blocks: round the hills, not through the water. */
    private List<double[]> way(int ax, int az, int bx, int bz) {
        int cell = 8;
        int w = this.nx / cell + 1;
        int h = this.nz / cell + 1;
        int start = (ax - this.x0) / cell + (az - this.z0) / cell * w;
        int end = (bx - this.x0) / cell + (bz - this.z0) / cell * w;
        double[] cost = new double[w * h];
        Arrays.fill(cost, Double.MAX_VALUE);
        int[] from = new int[w * h];
        cost[start] = 0.0;
        PriorityQueue<double[]> next = new PriorityQueue<>((p, q) -> Double.compare(p[0], q[0]));
        next.add(new double[] {0.0, start});
        while (!next.isEmpty()) {
            double[] c = next.poll();
            int k = (int) c[1];
            if (k == end) {
                break;
            }
            if (c[0] > cost[k] + Math.hypot(k % w - end % w, k / w - end / w) * cell + 1.0E-6) {
                continue;
            }
            for (int dx = -1; dx <= 1; dx++) {
                for (int dz = -1; dz <= 1; dz++) {
                    int i = k % w + dx;
                    int j = k / w + dz;
                    if (dx == 0 && dz == 0 || i < 0 || j < 0 || i >= w || j >= h) {
                        continue;
                    }
                    int x = this.x0 + i * cell + 4;
                    int z = this.z0 + j * cell + 4;
                    int to = i + j * w;
                    if (to != end && (this.near(x, z, 5) || this.walled(x, z))) {
                        continue;
                    }
                    double far = Math.hypot(dx, dz) * cell;
                    double here = this.lies(x, z, 8);
                    double rise = Math.abs(here - this.lies(this.x0 + k % w * cell + 4, this.z0 + k / w * cell + 4, 8)) / far;
                    double all = cost[k] + far * (1.0 + rise * rise * 30.0 + (here < SEA - 1 ? 5.0 : 0.0) + 0.5 * Grain.at(this.seed + 8, i, 0, j));
                    if (all < cost[to]) {
                        cost[to] = all;
                        from[to] = k;
                        next.add(new double[] {all + Math.hypot(i - end % w, j - end / w) * cell, to});
                    }
                }
            }
        }
        List<double[]> out = new ArrayList<>();
        out.add(new double[] {bx + 0.5, bz + 0.5});
        for (int k = end; k != start && cost[end] < Double.MAX_VALUE; k = from[k]) {
            if (k != end) {
                out.add(0, new double[] {this.x0 + k % w * cell + 4.5, this.z0 + k / w * cell + 4.5});
            }
        }
        out.add(0, new double[] {ax + 0.5, az + 0.5});
        return out;
    }

    /** Whether anything of the town lies within {@code r} of (x, z). */
    private boolean near(int x, int z, int r) {
        for (int dx = -r; dx <= r; dx += r) {
            for (int dz = -r; dz <= r; dz += r) {
                if (this.what(x + dx, z + dz) != WILD) {
                    return true;
                }
            }
        }
        return false;
    }

    /** Whether (x, z) lies within the wall, or close before it. */
    private boolean walled(int x, int z) {
        int u = OldWorld.backX(this.turn, x - this.midX, z - this.midZ);
        int v = OldWorld.backZ(this.turn, x - this.midX, z - this.midZ);
        return u >= this.walls[0] - 8 && u <= this.walls[2] + 8 && v >= this.walls[1] - 8 && v <= this.walls[3] + 6;
    }

    /** What stands before the gate: a farm, its fields and the mill, where the land is even enough, beside the road; on worse land if there is no better. */
    private void before() {
        String[] all = {"WINDMILL", "FARM", "FIELD", "FIELD", "FIELD"};
        int k = 0;
        int side = Grain.at(this.seed, 31, 0, 0) < 0.5 ? 1 : -1;
        for (double even = 5.0; even < 25.0 && k < (even < 8.0 ? all.length : 3); even += 5.0) {
            for (int i = 14; i < Math.min(this.steps.size() - 34, 170) && k < all.length; i += 3) {
                for (int s = 0; s < 8 && k < all.length; s++, side = -side) {
                    k += this.beside(all[k], this.seed + 60 + k, i, side, 3.5 + s / 2 * 3.0, even) ? 1 : 0;
                }
            }
        }
    }

    /** {@code kind} beside the road at its step {@code i}, {@code away} from it, its front to it, if the land is {@code even} enough there. */
    private boolean beside(String kind, long of, int i, int side, double away, double even) {
        double[] at = this.steps.get(i);
        double[] on = this.steps.get(i + 3);
        double l = Math.max(0.01, Math.hypot(on[0] - at[0], on[1] - at[1]));
        Cut c = this.carve(kind, of);
        double off = away + Math.max(c.wide(), c.z1 - c.z0 + 1) / 2.0;
        int x = (int) Math.round(at[0] - (on[1] - at[1]) / l * side * off);
        int z = (int) Math.round(at[1] + (on[0] - at[0]) / l * side * off);
        int turn = OldWorld.facing(at[0] - x, at[1] - z);
        int[] land = c.land(x, z, turn);
        double most = -1000.0;
        double least = 1000.0;
        double sum = 0.0;
        int n = 0;
        for (int px = land[0] - 1; px <= land[2] + 1; px += 2) {
            for (int pz = land[1] - 1; pz <= land[3] + 1; pz += 2) {
                if (this.what(px, pz) != WILD) {
                    return false;
                }
                double h = this.lies(px, pz);
                most = Math.max(most, h);
                least = Math.min(least, h);
                sum += h;
                n++;
            }
        }
        if (most - least >= even || least < SEA - 1 || Math.abs(sum / n - at[2]) >= even) {
            return false;
        }
        // no higher over the road, nor lower, than one walks up from it
        double y = Math.max(at[2] - 4.0, Math.min(at[2] + 4.0, sum / n));
        return this.set(kind, x, z, turn, of, false, (int) Math.round(y) + 1, false);
    }

    /** Lamps along the streets, the road and the quay, well apart, never before a door. */
    private void lamps() {
        List<int[]> lit = new ArrayList<>();
        for (int pass = 0; pass < 2; pass++) {
            for (int k = 0; k < this.what.length; k++) {
                byte is = this.what[k];
                if (is == WILD || is == PAD || is == BRIDGE || is == SQUARE || (is == ROAD) != (pass == 1)) {
                    continue;
                }
                int x = this.x0 + k % this.nx;
                int z = this.z0 + k / this.nx;
                if (is == QUAY && (this.harbour == null || Math.floorMod(x + z, 3) != 0)) {
                    continue;
                }
                for (int s = 0; s < 4; s++) {
                    int px = x + OldWorld.turnX(s, 0, 1);
                    int pz = z + OldWorld.turnZ(s, 0, 1);
                    int apart = pass == 1 ? 22 : 13;
                    if (this.what(px, pz) == WILD && lit.stream().allMatch(o -> Math.hypot(o[0] - px, o[1] - pz) >= apart) && this.lots.stream().noneMatch(o -> o.what.equals("LAMP") ? false : beforeDoor(o, px, pz))
                        && this.set("LAMP", px, pz, s + 1 & 3, 0, false, this.level[k] + 1, false)) {
                        lit.add(new int[] {px, pz});
                        break;
                    }
                }
            }
        }
    }

    private static boolean beforeDoor(Lot l, int x, int z) {
        int lx = OldWorld.backX(l.turn, x - l.x, z - l.z);
        int lz = OldWorld.backZ(l.turn, x - l.x, z - l.z);
        return lx >= l.cut.x0 && lx <= l.cut.x1 && lz >= l.cut.front && lz <= l.cut.front + 5;
    }

    // ------------------------------------------------------------------------------------------------------------------- the ground round it
    /** How high and how low the land beside all this may lie. */
    private void banks() {
        double[] up = new double[this.nx * this.nz];
        double[] down = new double[this.nx * this.nz];
        for (int k = 0; k < up.length; k++) {
            boolean laid = this.what[k] != WILD && this.what[k] != BRIDGE;
            up[k] = laid ? this.level[k] : 100000.0;
            down[k] = laid ? this.level[k] : -100000.0;
        }
        spread(up, this.nx, this.nz, BANK, false);
        spread(down, this.nx, this.nz, BANK, true);
        for (int k = 0; k < up.length; k++) {
            this.high[k] = (float) up[k];
            this.low[k] = (float) down[k];
        }
    }

    /** What a paved column is paved with. */
    public String paving(int x, int z) {
        double g = Grain.at(this.seed + 3, x, 0, z);
        double soft = Grain.soft(this.seed + 4, x / 4.0, 0, z / 4.0);
        String[] of = this.look.paving();
        switch (this.what(x, z)) {
            case SQUARE -> {
                int u = OldWorld.backX(this.turn, x - this.midX, z - this.midZ);
                int v = OldWorld.backZ(this.turn, x - this.midX, z - this.midZ);
                int far = Works.eight(u, v);
                boolean edge = Math.max(Math.abs(u), Math.abs(v)) == HALF;
                return edge || far == 7 || far == 12 ? of[0] : (far < 7 || Math.abs(u) == Math.abs(v)) && g < 0.8 ? of[2] : g < 0.45 ? of[1] : g < 0.8 ? of[2] : of[3];
            }
            case STREET -> {
                boolean edge = this.edge(x, z);
                return edge && g < 0.8 ? of[0] : g + soft * 0.3 < 0.5 ? of[1] : g < 0.8 ? of[2] : of[3];
            }
            case LANE -> {
                return g + soft * 0.4 < 0.4 ? of[1] : g < 0.62 ? of[3] : g < 0.9 ? "minecraft:gravel" : "minecraft:dirt_path";
            }
            case ROAD -> {
                boolean edge = this.edge(x, z);
                return edge && g < 0.45 ? "" : g + soft * 0.4 < 0.45 ? "minecraft:dirt_path" : g < 0.8 ? "minecraft:gravel" : g < 0.92 ? "minecraft:coarse_dirt" : of[1];
            }
            case QUAY -> {
                return this.edge(x, z) ? of[0] : g + soft * 0.3 < 0.5 ? of[1] : g < 0.85 ? of[2] : of[3];
            }
            default -> {
                return "";
            }
        }
    }

    /** Whether the paved column (x, z) lies at the side of its way. */
    public boolean edge(int x, int z) {
        for (int s = 0; s < 4; s++) {
            byte by = this.what(x + OldWorld.turnX(s, 0, 1), z + OldWorld.turnZ(s, 0, 1));
            if (by == WILD || by == PAD) {
                return true;
            }
        }
        return false;
    }

    /** The step up on the paved column (x, z): the stair that leads from it to the next column a block higher ("": none). */
    public String step(int x, int z) {
        byte is = this.what(x, z);
        if (is != STREET && is != LANE && is != ROAD && is != BRIDGE) {
            return "";
        }
        int y = this.level(x, z);
        String[] to = {"south", "west", "north", "east"};
        String found = "";
        for (int s = 0; s < 4; s++) {
            int px = x + OldWorld.turnX(s, 0, 1);
            int pz = z + OldWorld.turnZ(s, 0, 1);
            byte by = this.what(px, pz);
            if (by != WILD && by != PAD && this.level(px, pz) == y + 1) {
                found = is == BRIDGE ? "minecraft:" + this.look.trim + "_stairs[facing=" + to[s] + ",half=bottom]" : this.look.step() + "[facing=" + to[s] + ",half=bottom]";
            }
        }
        return found;
    }

    /** Whether anything of the chunk (cx, cz) is laid, built on or led over to the town: the rest of the island is none of its business. */
    public boolean in(int cx, int cz) {
        return this.mine.contains(com.hexhaki.piece.ruin.Plot.key(cx, cz));
    }

    private void chunksOf() {
        for (Lot l : this.lots) {
            for (int cx = l.x0 >> 4; cx <= l.x1 >> 4; cx++) {
                for (int cz = l.z0 >> 4; cz <= l.z1 >> 4; cz++) {
                    this.mine.add(com.hexhaki.piece.ruin.Plot.key(cx, cz));
                }
            }
        }
        for (int k = 0; k < this.what.length; k++) {
            int x = this.x0 + k % this.nx;
            int z = this.z0 + k / this.nx;
            boolean near = this.what[k] == WILD && this.high[k] - this.low[k] < NEAR;
            double lies = near ? this.lies((double) x, z) : 0.0;
            if (this.what[k] != WILD || near && (this.high[k] < lies + 4.0 || this.low[k] > lies - 4.0)) {
                this.mine.add(com.hexhaki.piece.ruin.Plot.key(x >> 4, z >> 4));
            }
        }
    }

    /** All of those, the middle of the town first. */
    public List<int[]> chunks() {
        List<int[]> out = new ArrayList<>();
        for (int cx = this.x0 - 1 >> 4; cx <= this.x0 + this.nx >> 4; cx++) {
            for (int cz = this.z0 - 1 >> 4; cz <= this.z0 + this.nz >> 4; cz++) {
                if (this.in(cx, cz)) {
                    out.add(new int[] {cx, cz});
                }
            }
        }
        out.sort(java.util.Comparator.comparingDouble(c -> Math.hypot(c[0] * 16.0 + 8.0 - this.midX, c[1] * 16.0 + 8.0 - this.midZ)));
        return out;
    }

    /** Whether (x, z) lies within the town's walls, or no more than {@code more} blocks outside them. */
    public boolean core(double x, double z, double more) {
        double u = Math.abs(x - this.midX);
        double v = Math.abs(z - this.midZ);
        return Math.max(u, v) <= GATE + 10 + more;
    }

    /** The lots over the column (x, z). */
    public List<Lot> over(int x, int z) {
        List<Lot> out = new ArrayList<>(2);
        for (Lot l : this.lots) {
            if (l.over(x, z)) {
                out.add(l);
            }
        }
        return out;
    }

    /** Whether anything of the town lies within {@code r} blocks of the column (x, z). */
    public boolean by(int x, int z, int r) {
        for (int dx = -r; dx <= r; dx++) {
            for (int dz = -r; dz <= r; dz++) {
                if (this.what(x + dx, z + dz) != WILD) {
                    return true;
                }
            }
        }
        return false;
    }

    public OldWorld.Land land() {
        return this.land;
    }
}
