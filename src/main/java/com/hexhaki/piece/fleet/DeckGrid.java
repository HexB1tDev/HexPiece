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
package com.hexhaki.piece.fleet;

import java.io.ByteArrayOutputStream;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.zip.DataFormatException;
import java.util.zip.Inflater;

/**
 * 5.2.4: every deck of every ship fully customizable: her whole layout cut into squares, each piece taking one, two or three by its
 * size, set side by side anywhere (beds next to each other), no fixed spots: a ship's floors as squares (pure).
 *
 * <p>Her floors are read off her built model at build time (tools/deck_grid.py: data/hexpiece/dockyard/grid/&lt;ship&gt;.json): each
 * floor's top and the clear height over it every {@code 1/res} of a block, and her walls seen from each square's middle. A piece stands
 * on {@link #CELL} squares of her frame (its own number of them a side by its size, turned with it), flush on her floor where it is
 * whole and level enough under it and her deck above clears it; standing near a wall behind it, it slides back against it (or forward
 * off it) within a square. A wall's piece (her frames, clock, mirror, life ring, pan rack) hangs over a square of her floor on the wall
 * beside it, its back flush on it, leaning as her side leans.
 */
public final class DeckGrid {
    /** A square's side (blocks), on her frame's half blocks. */
    public static final double CELL = 0.5;
    /** How far a piece may overhang its squares each side (a 1.52-wide bed takes three squares). */
    public static final double OVER = 0.04;
    /** The farthest a piece slides back against a wall behind it, or forward off one it would stand in (blocks). */
    public static final double SLIDE = 0.5;
    /** The most her floor under a piece may fall below where it rests (a cambered deck). */
    public static final double DROP = 0.12;
    /** Slack in the clear height over a piece. */
    public static final double FIT = 0.02;
    /** The most a wall a piece hangs on may lean (degrees), and how far off its plane any of its looks may be (blocks). */
    public static final double LEAN_MAX = 25.0;
    public static final double UNEVEN = 0.08;
    /** How far off its wall a hung piece's back is (against it, never in it). */
    public static final double GAP = 0.002;

    /** Why a piece does not fit: none, off her floor or in her wall, her floor not level enough, her deck above too low. */
    public static final int OK = 0;
    public static final int OFF = 1;
    public static final int UNLEVEL = 2;
    public static final int LOW = 3;
    public static final int NO_WALL = 4;
    public static final int LEANS = 5;
    public static final int ROUGH = 6;

    /** Her four sides as a hung piece faces them (her frame: -Z her bow): bow, starboard, stern, port. */
    public static final int[][] DIRS = {{0, -1}, {1, 0}, {0, 1}, {-1, 0}};

    /** One floor: its name, middle height, raster (top in 1/1024 block over {@code y}, NONE where not hers; clear in 1/16, 255 open). */
    public static final class Floor {
        public final int index;
        public final String name;
        public final double y;
        public final double x0;
        public final double z0;
        public final int w;
        public final int h;
        final short[] top;
        final byte[] clear;
        final Map<Long, byte[]> walls;
        final int res;

        Floor(int index, String name, double y, double x0, double z0, int w, int h, short[] top, byte[] clear, Map<Long, byte[]> walls, int res) {
            this.index = index;
            this.name = name;
            this.y = y;
            this.x0 = x0;
            this.z0 = z0;
            this.w = w;
            this.h = h;
            this.top = top;
            this.clear = clear;
            this.walls = walls;
            this.res = res;
        }

        /** Whether the sample (ix, iz) is this floor's. */
        public boolean has(int ix, int iz) {
            return ix >= 0 && iz >= 0 && ix < this.w && iz < this.h && this.top[ix * this.h + iz] != NONE;
        }

        /** The floor's top at the sample (her frame's height), for a sample of hers. */
        public double top(int ix, int iz) {
            return this.y + this.top[ix * this.h + iz] / 1024.0;
        }

        /** The clear height over the sample (blocks; open sky: very high). */
        public double clear(int ix, int iz) {
            int c = this.clear[ix * this.h + iz] & 0xFF;
            return c >= 255 ? 1000.0 : c / 16.0;
        }

        /** Where the sample is not hers: the room over her height there (blocks; 0 where a wall, a strake or a rail stands through it, or off her raster). */
        public double room(int ix, int iz) {
            return ix < 0 || iz < 0 || ix >= this.w || iz >= this.h ? 0.0 : this.clear(ix, iz);
        }

        /** The sample under (x, z) of her frame, or -1 outside her raster. */
        public int ix(double x) {
            return (int) Math.floor((x - this.x0) * this.res + 1e-9);
        }

        public int iz(double z) {
            return (int) Math.floor((z - this.z0) * this.res + 1e-9);
        }

        /** Her floor's top under (x, z), or NaN where it is not this floor. */
        public double topAt(double x, double z) {
            int ix = this.ix(x);
            int iz = this.iz(z);
            return this.has(ix, iz) ? this.top(ix, iz) : Double.NaN;
        }

        /** Her wall seen from square (gx, gz) toward {@code side}: its looks (row by height, across), 255 none; null if none. */
        public byte[] wall(int gx, int gz, int side) {
            return this.walls.get(key(gx, gz, side));
        }
    }

    static final short NONE = (short) -32768;

    public final String ship;
    public final int res;
    public final double hang;
    public final double[] heights;
    public final double[] across;
    public final double unit;
    public final List<Floor> floors;
    /** Her door frames (fleet/Doors), whether a door hangs in them or not. */
    public final List<Doors.Frame> doors;

    DeckGrid(String ship, int res, double hang, double[] heights, double[] across, double unit, List<Floor> floors, List<Doors.Frame> doors) {
        this.ship = ship;
        this.res = res;
        this.hang = hang;
        this.heights = heights;
        this.across = across;
        this.unit = unit;
        this.floors = floors;
        this.doors = doors;
    }

    public Floor floor(int index) {
        return index >= 0 && index < this.floors.size() ? this.floors.get(index) : null;
    }

    static long key(int gx, int gz, int side) {
        return ((long) gx << 40) + ((long) gz << 8) + side;
    }

    // ------------------------------------------------------------------------------------------------------------ reading

    public static DeckGrid parse(String json) {
        Map<String, Object> root = ShipTypes.obj(MiniJson.parse(json), "grid");
        String ship = ShipTypes.str(root.get("ship"), "grid ship");
        int res = (int) ShipTypes.num(root.get("res"), ship + " res");
        if (Math.abs(ShipTypes.num(root.get("cell"), ship + " cell") - CELL) > 1e-9) {
            throw new IllegalArgumentException(ship + ": the grid's squares are not " + CELL);
        }
        double hang = ShipTypes.num(root.get("hang"), ship + " hang");
        double[] heights = nums(root.get("wall_heights"), ship + " wall heights");
        double[] across = nums(root.get("wall_across"), ship + " wall across");
        double unit = ShipTypes.num(root.get("wall_unit"), ship + " wall unit");
        int looks = heights.length * across.length;
        List<Floor> floors = new ArrayList<>();
        for (Object o : ShipTypes.list(root.get("floors"), ship + " floors")) {
            Map<String, Object> f = ShipTypes.obj(o, ship + " floor");
            String name = ShipTypes.str(f.get("name"), ship + " floor name");
            int w = (int) ShipTypes.num(f.get("w"), name + " w");
            int h = (int) ShipTypes.num(f.get("h"), name + " h");
            byte[] tops = inflate(ShipTypes.str(f.get("top"), name + " top"), w * h * 2, name);
            short[] top = new short[w * h];
            for (int i = 0; i < top.length; i++) {
                top[i] = (short) ((tops[i * 2] & 0xFF) | (tops[i * 2 + 1] << 8));
            }
            byte[] clear = inflate(ShipTypes.str(f.get("clear"), name + " clear"), w * h, name);
            Map<Long, byte[]> walls = new HashMap<>();
            for (Object r : ShipTypes.list(f.get("walls"), name + " walls")) {
                List<?> row = ShipTypes.list(r, name + " wall");
                if (row.size() != 3 + looks) {
                    throw new IllegalArgumentException(name + ": a wall of " + row.size() + " numbers");
                }
                byte[] d = new byte[looks];
                for (int k = 0; k < looks; k++) {
                    d[k] = (byte) (int) ShipTypes.num(row.get(3 + k), name + " wall look");
                }
                walls.put(key((int) ShipTypes.num(row.get(0), name), (int) ShipTypes.num(row.get(1), name), (int) ShipTypes.num(row.get(2), name)), d);
            }
            floors.add(new Floor(floors.size(), name, ShipTypes.num(f.get("y"), name + " y"), ShipTypes.num(f.get("x0"), name + " x0"),
                ShipTypes.num(f.get("z0"), name + " z0"), w, h, top, clear, Collections.unmodifiableMap(walls), res));
        }
        List<Doors.Frame> doors = new ArrayList<>();
        for (Object o : root.get("doors") == null ? List.of() : ShipTypes.list(root.get("doors"), ship + " doors")) {
            Map<String, Object> d = ShipTypes.obj(o, ship + " door");
            double[] at = ShipTypes.vec(d.get("at"), ship + " door sill");
            doors.add(new Doors.Frame(doors.size(), ShipTypes.str(d.get("room"), ship + " door room"), at[0], at[1], at[2],
                ShipTypes.num(d.get("width"), ship + " door width"), ShipTypes.num(d.get("height"), ship + " door height")));
        }
        return new DeckGrid(ship, res, hang, heights, across, unit, Collections.unmodifiableList(floors), Collections.unmodifiableList(doors));
    }

    static double[] nums(Object value, String what) {
        List<?> list = ShipTypes.list(value, what);
        double[] out = new double[list.size()];
        for (int i = 0; i < out.length; i++) {
            out[i] = ShipTypes.num(list.get(i), what);
        }
        return out;
    }

    static byte[] inflate(String b64, int size, String what) {
        Inflater in = new Inflater();
        try {
            in.setInput(Base64.getDecoder().decode(b64));
            ByteArrayOutputStream out = new ByteArrayOutputStream(size);
            byte[] buf = new byte[8192];
            while (!in.finished()) {
                int n = in.inflate(buf);
                if (n == 0 && (in.needsInput() || in.needsDictionary())) {
                    break;
                }
                out.write(buf, 0, n);
            }
            byte[] bytes = out.toByteArray();
            if (bytes.length != size) {
                throw new IllegalArgumentException(what + ": " + bytes.length + " bytes, not " + size);
            }
            return bytes;
        } catch (DataFormatException bad) {
            throw new IllegalArgumentException(what + ": not a raster", bad);
        } finally {
            in.end();
        }
    }

    // ------------------------------------------------------------------------------------------------------------ squares

    /** How many squares a side of {@code size} blocks takes (at least one). */
    public static int squares(double size) {
        return Math.max(1, (int) Math.ceil((size - 2.0 * OVER) / CELL - 1e-9));
    }

    /** The middle of {@code n} squares nearest {@code at} (a square's middle for an odd count, a square's edge for an even), in quarters. */
    public static int snap(double at, int n) {
        double c = n % 2 == 1 ? (Math.floor(at / CELL) + 0.5) * CELL : Math.round(at / CELL) * CELL;
        return (int) Math.round(c * 4.0);
    }

    /** Whether {@code c4} (quarters) is where {@code n} squares' middle may be: a square's middle for an odd count, an edge for an even. */
    public static boolean onGrid(int c4, int n) {
        return Math.floorMod(c4, 2) == n % 2;
    }

    /**
     * A piece's turn in degrees. 0 to 3 are its quarters, as every place written before the eighths has them; 4 to 7 the same quarters and
     * an eighth of a turn more, so that a piece may stand across her squares, in a corner or facing between two others.
     */
    public static double degrees(int turn) {
        int t = Math.floorMod(turn, TURNS);
        return (t & 3) * 90.0 + (t >= 4 ? 45.0 : 0.0);
    }

    public static final int TURNS = 8;

    /** The turn nearest {@code yaw} degrees. */
    public static int turnOf(double yaw) {
        int eighth = Math.floorMod((int) Math.round(yaw / 45.0), TURNS);
        return (eighth >> 1) + ((eighth & 1) << 2);
    }

    /** {@code turn} and {@code eighths} of a turn more. */
    public static int more(int turn, int eighths) {
        return turnOf(degrees(turn) + eighths * 45.0);
    }

    /** Whether {@code turn} sets a piece across her squares. */
    public static boolean across(int turn) {
        return Math.floorMod(turn, TURNS) >= 4;
    }

    /** The piece's bounds (min x, z, max x, z about its pivot) turned by {@code turn} ({@link #degrees}): as Dockyard.toShip turns it. */
    public static double[] turned(double[] b, int turn) {
        double a = Math.toRadians(degrees(turn));
        double c = across(turn) ? Math.cos(a) : Math.round(Math.cos(a));
        double s = across(turn) ? Math.sin(a) : Math.round(Math.sin(a));
        double minX = Double.MAX_VALUE;
        double minZ = Double.MAX_VALUE;
        double maxX = -Double.MAX_VALUE;
        double maxZ = -Double.MAX_VALUE;
        for (int i = 0; i < 4; i++) {
            double mx = (i & 1) == 0 ? b[0] : b[3];
            double mz = (i & 2) == 0 ? b[2] : b[5];
            double x = mx * c + mz * s;
            double z = -mx * s + mz * c;
            minX = Math.min(minX, x);
            maxX = Math.max(maxX, x);
            minZ = Math.min(minZ, z);
            maxZ = Math.max(maxZ, z);
        }
        return new double[] {minX, minZ, maxX, maxZ};
    }

    /** The squares a piece takes along her X and Z turned by {@code turn} (across them: those its corners reach). */
    public static int[] footprint(double[] bounds, int turn) {
        double[] t = turned(bounds, turn);
        return new int[] {squares(t[2] - t[0]), squares(t[3] - t[1])};
    }

    /**
     * Where a piece stands: its pivot (her frame), yaw and lean (degrees), its box (min x, y, z, max x, y, z, her frame, leaning aside),
     * and why it does not fit there ({@link #OK} if it does).
     */
    public record Spot(double x, double y, double z, double yaw, double pitch, double[] box, int why) {
        public boolean fits() {
            return this.why == OK;
        }
    }

    /** The samples' indices a box covers (its sample middles inside it shrunk by OVER), as {ix0, iz0, ix1, iz1}. */
    int[] cover(Floor f, double minX, double minZ, double maxX, double maxZ) {
        return this.cover(f, minX, minZ, maxX, maxZ, OVER);
    }

    /** The samples' indices whose middles lie inside a box shrunk by {@code in} on every side, as {ix0, iz0, ix1, iz1}. */
    int[] cover(Floor f, double minX, double minZ, double maxX, double maxZ, double in) {
        int ix0 = (int) Math.ceil((minX + in - f.x0) * this.res - 0.5 - 1e-9);
        int ix1 = (int) Math.floor((maxX - in - f.x0) * this.res - 0.5 + 1e-9);
        int iz0 = (int) Math.ceil((minZ + in - f.z0) * this.res - 0.5 - 1e-9);
        int iz1 = (int) Math.floor((maxZ - in - f.z0) * this.res - 0.5 + 1e-9);
        return new int[] {ix0, iz0, Math.max(ix0, ix1), Math.max(iz0, iz1)};
    }

    /** Where a box of {@code height} rests on the floor ({@code out[0]}: its height) and why it does not fit ({@link #OK}: it does). */
    int rest(Floor f, double minX, double minZ, double maxX, double maxZ, double height, double[] out) {
        return this.rest(f, minX, minZ, maxX, maxZ, height, out, null);
    }

    /** Whether sample {@code ix}, {@code iz} is under the sides {@code set} (middle x, z, cos, sin, half its width, half its depth) drawn in by {@code in}. */
    private boolean under(Floor f, int ix, int iz, double[] set, double in) {
        double x = f.x0 + (ix + 0.5) / this.res - set[0];
        double z = f.z0 + (iz + 0.5) / this.res - set[1];
        return Math.abs(x * set[2] - z * set[3]) <= set[4] - in && Math.abs(x * set[3] + z * set[2]) <= set[5] - in;
    }

    /** As above, of the box only what is under {@code set}: a piece set across her squares (null: all of it). */
    private int rest(Floor f, double minX, double minZ, double maxX, double maxZ, double height, double[] out, double[] set) {
        int[] c = this.cover(f, minX, minZ, maxX, maxZ);
        double top = -Double.MAX_VALUE;
        for (int ix = c[0]; ix <= c[2]; ix++) {
            for (int iz = c[1]; iz <= c[3]; iz++) {
                if (set != null && !this.under(f, ix, iz, set, OVER)) {
                    continue;
                }
                if (!f.has(ix, iz)) {
                    out[0] = f.y;
                    return OFF;
                }
                top = Math.max(top, f.top(ix, iz));
            }
        }
        out[0] = top;
        for (int ix = c[0]; ix <= c[2]; ix++) {
            for (int iz = c[1]; iz <= c[3]; iz++) {
                if ((set == null || this.under(f, ix, iz, set, OVER)) && f.top(ix, iz) < top - DROP) {
                    return UNLEVEL;
                }
            }
        }
        // the room it needs over its whole box, to its very edges: a strake or a rail poking in a pixel is a clash
        int[] w = this.cover(f, minX, minZ, maxX, maxZ, 0.0);
        for (int ix = w[0]; ix <= w[2]; ix++) {
            for (int iz = w[1]; iz <= w[3]; iz++) {
                if (set != null && !this.under(f, ix, iz, set, 0.0)) {
                    continue;
                }
                if (!f.has(ix, iz)) {
                    // over a hatch's edge it may hang; in a wall it may not
                    if (f.y + f.room(ix, iz) < top + height - FIT) {
                        return LOW;
                    }
                    continue;
                }
                if (f.top(ix, iz) + f.clear(ix, iz) < top + height - FIT) {
                    return LOW;
                }
            }
        }
        return OK;
    }

    /**
     * A piece of {@code bounds} on floor {@code f}, its squares' middle at ({@code c4x}, {@code c4z}) quarters, turned {@code turn}
     * ({@link #degrees}; its back toward her stern at 0). Standing near a wall behind it, it slides back against it; standing in one, forward
     * off it. Set across her squares it stays on their middle.
     */
    public Spot floorSpot(Floor f, int c4x, int c4z, int turn, double[] bounds) {
        int q = Math.floorMod(turn, TURNS);
        if (across(q)) {
            return this.acrossSpot(f, c4x / 4.0, c4z / 4.0, q, bounds);
        }
        double[] t = turned(bounds, q);
        int[] n = {squares(t[2] - t[0]), squares(t[3] - t[1])};
        double cx = c4x / 4.0;
        double cz = c4z / 4.0;
        // its pivot: its bounds' middle on its squares' middle
        double px = cx - (t[0] + t[2]) * 0.5;
        double pz = cz - (t[1] + t[3]) * 0.5;
        double a = Math.toRadians(q * 90.0);
        double bx = Math.round(Math.sin(a));
        double bz = Math.round(Math.cos(a));
        double height = bounds[4] - bounds[1];
        double step = 1.0 / this.res;
        double[] out = new double[1];
        int why = this.rest(f, px + t[0], pz + t[1], px + t[2], pz + t[3], height, out);
        double slide = 0.0;
        double y = out[0];
        if (why == OK) {
            double s = 0.0;
            boolean stopped = false;
            while (s + step <= SLIDE + 1e-9) {
                double o = s + step;
                if (this.rest(f, px + bx * o + t[0], pz + bz * o + t[1], px + bx * o + t[2], pz + bz * o + t[3], height, out) != OK) {
                    stopped = true;
                    break;
                }
                s = o;
            }
            slide = stopped ? s : 0.0;
        } else {
            for (double s = step; s <= SLIDE + 1e-9; s += step) {
                if (this.rest(f, px - bx * s + t[0], pz - bz * s + t[1], px - bx * s + t[2], pz - bz * s + t[3], height, out) == OK) {
                    slide = -s;
                    why = OK;
                    break;
                }
            }
        }
        px += bx * slide;
        pz += bz * slide;
        if (slide != 0.0 || why == OK) {
            this.rest(f, px + t[0], pz + t[1], px + t[2], pz + t[3], height, out);
            y = out[0];
        } else {
            double under = f.topAt(cx, cz);
            y = Double.isNaN(under) ? f.y : under;
        }
        double[] box = {px + t[0], y + bounds[1], pz + t[1], px + t[2], y + bounds[4], pz + t[3]};
        return new Spot(px, y, pz, q * 90.0, 0.0, box, why);
    }

    private Spot acrossSpot(Floor f, double cx, double cz, int turn, double[] bounds) {
        double[] t = turned(bounds, turn);
        double a = Math.toRadians(degrees(turn));
        double px = cx - (t[0] + t[2]) * 0.5;
        double pz = cz - (t[1] + t[3]) * 0.5;
        double[] out = new double[1];
        double[] set = {cx, cz, Math.cos(a), Math.sin(a), (bounds[3] - bounds[0]) * 0.5, (bounds[5] - bounds[2]) * 0.5};
        int why = this.rest(f, px + t[0], pz + t[1], px + t[2], pz + t[3], bounds[4] - bounds[1], out, set);
        double under = f.topAt(cx, cz);
        double y = why == OK ? out[0] : Double.isNaN(under) ? f.y : under;
        return new Spot(px, y, pz, degrees(turn), 0.0, new double[] {px + t[0], y + bounds[1], pz + t[1], px + t[2], y + bounds[4], pz + t[3]}, why);
    }

    /**
     * A wall's piece hung on floor {@code f}'s wall toward {@code side} (bow, starboard, stern, port) from the squares of its row about
     * ({@code c4x}, {@code c4z}) quarters (along the wall: its squares' middle; across: a square's middle): its back flush on her wall,
     * its foot {@link #hang} over her floor, leaning as her wall leans.
     */
    public Spot wallSpot(Floor f, int c4x, int c4z, int side, double[] bounds) {
        int sd = Math.floorMod(side, 4);
        int dx = DIRS[sd][0];
        int dz = DIRS[sd][1];
        double yaw = sd == 0 ? 180.0 : sd == 1 ? 90.0 : sd == 2 ? 0.0 : 270.0;
        double width = bounds[3] - bounds[0];
        double height = bounds[4] - bounds[1];
        int n = squares(width);
        boolean alongX = dz != 0; // her wall runs along X (facing her bow or stern)
        double centre = (alongX ? c4x : c4z) / 4.0;
        double row = (alongX ? c4z : c4x) / 4.0;
        int rowSquare = (int) Math.floor(row / CELL);
        double rowMiddle = (rowSquare + 0.5) * CELL;
        int first = (int) Math.floor((centre - n * CELL * 0.5) / CELL + 1e-9);
        double sumH = 0.0;
        double sumD = 0.0;
        double sumHH = 0.0;
        double sumHD = 0.0;
        int count = 0;
        double[] hs = new double[64];
        double[] ds = new double[64];
        int why = OK;
        int looks = this.across.length;
        // across her wall: the look's offset along it (her frame: the square's "across" is (-dz, dx))
        for (int k = 0; k < n && why == OK; k++) {
            int g = first + k;
            int gx = alongX ? g : rowSquare;
            int gz = alongX ? rowSquare : g;
            byte[] wall = f.wall(gx, gz, sd);
            double middle = (g + 0.5) * CELL;
            for (int r = 0; r < this.heights.length && why == OK; r++) {
                if (r > 0 && this.heights[r] > height + 0.05) {
                    continue;
                }
                for (int j = 0; j < looks; j++) {
                    double along = middle + (alongX ? -dz : dx) * this.across[j];
                    if (Math.abs(along - centre) > width * 0.5 + 0.01) {
                        continue;
                    }
                    int v = wall == null ? 255 : wall[r * looks + j] & 0xFF;
                    if (v >= 255) {
                        why = NO_WALL;
                        break;
                    }
                    if (count < hs.length) {
                        hs[count] = this.heights[r];
                        ds[count] = v * this.unit;
                        sumH += hs[count];
                        sumD += ds[count];
                        sumHH += hs[count] * hs[count];
                        sumHD += hs[count] * ds[count];
                        count++;
                    }
                }
            }
        }
        if (count == 0 && why == OK) {
            why = NO_WALL;
        }
        double d0 = 0.0;
        double k = 0.0;
        if (why == OK) {
            double den = count * sumHH - sumH * sumH;
            k = Math.abs(den) < 1e-9 ? 0.0 : (count * sumHD - sumH * sumD) / den;
            d0 = (sumD - k * sumH) / count;
            for (int i = 0; i < count; i++) {
                if (Math.abs(d0 + k * hs[i] - ds[i]) > UNEVEN) {
                    why = ROUGH;
                    break;
                }
            }
            if (why == OK && Math.toDegrees(Math.abs(Math.atan(k))) > LEAN_MAX) {
                why = LEANS;
            }
        }
        double lean = why == OK ? Math.toDegrees(Math.atan(k)) : 0.0;
        double back = why == OK ? d0 - bounds[5] - GAP : 0.0;
        double px = alongX ? centre : rowMiddle + dx * back;
        double pz = alongX ? rowMiddle + dz * back : centre;
        // (its bounds' own middle across on the squares' middle)
        double mid = (bounds[0] + bounds[3]) * 0.5;
        double a = Math.toRadians(yaw);
        px -= mid * Math.round(Math.cos(a));
        pz += mid * Math.round(Math.sin(a));
        double y = f.y + this.hang;
        double[] t = turned(bounds, turnOf(yaw));
        double[] box = {px + t[0], y + bounds[1], pz + t[1], px + t[2], y + bounds[4], pz + t[3]};
        return new Spot(px, y, pz, yaw, lean, box, why);
    }

    /** The squares' indices (min gx, gz, max gx, gz) a box stands over (its sides shrunk by OVER). */
    public static int[] squaresUnder(double[] box) {
        return new int[] {(int) Math.floor((box[0] + OVER) / CELL), (int) Math.floor((box[2] + OVER) / CELL),
            (int) Math.floor((box[3] - OVER) / CELL - 1e-9), (int) Math.floor((box[5] - OVER) / CELL - 1e-9)};
    }

    /** The square of floor {@code f} under (x, z) is hers (its middle a sample of the floor). */
    public boolean square(Floor f, int gx, int gz) {
        return f.has(f.ix((gx + 0.5) * CELL), f.iz((gz + 0.5) * CELL));
    }

    /** The floor whose top meets a look from {@code eye} along {@code look} (her frame) nearest, within {@code reach}: {floor, x, y, z, t}. */
    public double[] floorHit(double[] eye, double[] look, double reach) {
        double[] best = null;
        if (look[1] >= -1e-4) {
            return null;
        }
        for (Floor f : this.floors) {
            // the plane of its middle height first, then its own top under that point
            double t = (f.y - eye[1]) / look[1];
            for (int pass = 0; pass < 2 && t > 0; pass++) {
                double x = eye[0] + look[0] * t;
                double z = eye[2] + look[2] * t;
                double top = f.topAt(x, z);
                if (Double.isNaN(top)) {
                    t = -1.0;
                    break;
                }
                t = (top - eye[1]) / look[1];
            }
            if (t <= 0.0 || t > reach) {
                continue;
            }
            double x = eye[0] + look[0] * t;
            double z = eye[2] + look[2] * t;
            double top = f.topAt(x, z);
            if (Double.isNaN(top) || Math.abs(eye[1] + look[1] * t - top) > 0.15) {
                continue;
            }
            if (best == null || t < best[4]) {
                best = new double[] {f.index, x, top, z, t};
            }
        }
        return best;
    }
}
