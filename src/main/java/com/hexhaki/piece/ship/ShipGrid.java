package com.hexhaki.piece.ship;

/**
 * 4.4.0 (the owner: "study Valkirien skies, and create, I want to create buildable ships like theirs, but smoother, and only boats, no
 * flying things"): a ship's blocks, in the ship's own frame. Pure (no Minecraft API): the game (ship/ShipEntity), the tests and the
 * previews share it.
 *
 * <p>Cells: integers {@code (x, y, z)} from 0 to {@code sx-1, sy-1, sz-1}; cell {@code (x, y, z)} fills the ship-local box
 * {@code [x, x+1] x [y, y+1] x [z, z+1]} (+Y up; at launch +X and +Z are the world's). Each cell holds a palette index (0: air); each
 * palette entry its block (an id the game knows it by), its mass (in blocks of water: planks 0.5, iron 7.8), its collision boxes (in the
 * cell's own units, 0 to 1) and whether it keeps water out (a full block).
 *
 * <p>The hull's water: {@link #floodLevel} is, for every cell water could stand in, how high the sea must rise outside the ship before
 * it gets in there (the lowest "highest point" of any way in from outside: a minimax flood). An open boat's inside is reached only over
 * its sides, so it stays dry until the water outside is over them: it floats as a real one does; a hole in the bottom lets it in at
 * once. A full block keeps water out; anything else (air, a slab, a fence) lets it through.
 */
public final class ShipGrid {
    public final int sx;
    public final int sy;
    public final int sz;
    /** Each cell's palette index (0: air), x fastest, then z, then y. */
    public final int[] cells;
    /** Each palette entry: its block id, its mass, its collision boxes (6 a box: min x, y, z, max x, y, z), whether it is watertight. */
    public final int[] block;
    public final float[] mass;
    public final float[][] boxes;
    public final boolean[] tight;
    /** The total mass and its middle (ship-local), and the moments of inertia about it (yaw: about +Y; pitch: about +X; roll: +Z). */
    public final double totalMass;
    public final double comX;
    public final double comY;
    public final double comZ;
    public final double inertiaYaw;
    public final double inertiaPitch;
    public final double inertiaRoll;
    /** How high the water outside must stand (ship-local y) before it reaches each cell (+infinity: never: a solid cell). */
    public final float[] floodLevel;
    /** The hull's columns (x, z) with anything in them, for the buoyancy and the drawing: x and z of each. */
    public final int[] columnX;
    public final int[] columnZ;
    /** Each column's lowest and highest cell with anything in it. */
    public final int[] columnLow;
    public final int[] columnHigh;
    /** The outer shell: solid cells with air (or outside) beside them, for the ship's collision with the land (x, y, z, 3 a cell). */
    public final int[] shell;

    public static final float SOLID = Float.POSITIVE_INFINITY;

    /**
     * A ship of {@code sx} by {@code sy} by {@code sz} cells; {@code cells} as {@link #cells}; the palette as {@link #block} and the rest
     * (entry 0 is air: its own values are ignored).
     */
    public ShipGrid(int sx, int sy, int sz, int[] cells, int[] block, float[] mass, float[][] boxes, boolean[] tight) {
        if (sx <= 0 || sy <= 0 || sz <= 0 || cells.length != sx * sy * sz) {
            throw new IllegalArgumentException("a ship's cells: " + sx + " x " + sy + " x " + sz + " but " + cells.length);
        }
        this.sx = sx;
        this.sy = sy;
        this.sz = sz;
        this.cells = cells;
        this.block = block;
        this.mass = mass;
        this.boxes = boxes;
        this.tight = tight;
        // ---- the mass and its middle
        double m = 0.0;
        double mx = 0.0;
        double my = 0.0;
        double mz = 0.0;
        for (int y = 0; y < sy; y++) {
            for (int z = 0; z < sz; z++) {
                for (int x = 0; x < sx; x++) {
                    int p = cells[index(x, y, z)];
                    if (p == 0) {
                        continue;
                    }
                    double w = mass[p];
                    m += w;
                    mx += w * (x + 0.5);
                    my += w * (y + 0.5);
                    mz += w * (z + 0.5);
                }
            }
        }
        this.totalMass = Math.max(1.0E-3, m);
        this.comX = m > 0.0 ? mx / m : sx * 0.5;
        this.comY = m > 0.0 ? my / m : sy * 0.5;
        this.comZ = m > 0.0 ? mz / m : sz * 0.5;
        double iy = 0.0;
        double ix = 0.0;
        double iz = 0.0;
        for (int y = 0; y < sy; y++) {
            for (int z = 0; z < sz; z++) {
                for (int x = 0; x < sx; x++) {
                    int p = cells[index(x, y, z)];
                    if (p == 0) {
                        continue;
                    }
                    double w = mass[p];
                    double dx = x + 0.5 - this.comX;
                    double dy = y + 0.5 - this.comY;
                    double dz = z + 0.5 - this.comZ;
                    // each cell a cube of its own (its own inertia, a sixth of its mass: m/6 for a unit cube about its middle)
                    iy += w * (dx * dx + dz * dz + 1.0 / 6.0);
                    ix += w * (dy * dy + dz * dz + 1.0 / 6.0);
                    iz += w * (dx * dx + dy * dy + 1.0 / 6.0);
                }
            }
        }
        this.inertiaYaw = Math.max(0.1, iy);
        this.inertiaPitch = Math.max(0.1, ix);
        this.inertiaRoll = Math.max(0.1, iz);
        // ---- the water: how high it must stand outside to reach each cell
        this.floodLevel = flood();
        // ---- the columns
        int n = 0;
        int[] cx = new int[sx * sz];
        int[] cz = new int[sx * sz];
        int[] lo = new int[sx * sz];
        int[] hi = new int[sx * sz];
        for (int z = 0; z < sz; z++) {
            for (int x = 0; x < sx; x++) {
                int low = -1;
                int high = -1;
                for (int y = 0; y < sy; y++) {
                    if (cells[index(x, y, z)] != 0) {
                        if (low < 0) {
                            low = y;
                        }
                        high = y;
                    }
                }
                if (low >= 0) {
                    cx[n] = x;
                    cz[n] = z;
                    lo[n] = low;
                    hi[n] = high;
                    n++;
                }
            }
        }
        this.columnX = java.util.Arrays.copyOf(cx, n);
        this.columnZ = java.util.Arrays.copyOf(cz, n);
        this.columnLow = java.util.Arrays.copyOf(lo, n);
        this.columnHigh = java.util.Arrays.copyOf(hi, n);
        // ---- the shell
        java.util.List<int[]> shell = new java.util.ArrayList<>();
        for (int y = 0; y < sy; y++) {
            for (int z = 0; z < sz; z++) {
                for (int x = 0; x < sx; x++) {
                    if (!solid(x, y, z)) {
                        continue;
                    }
                    if (!solid(x - 1, y, z) || !solid(x + 1, y, z) || !solid(x, y - 1, z) || !solid(x, y + 1, z) || !solid(x, y, z - 1)
                        || !solid(x, y, z + 1)) {
                        shell.add(new int[] {x, y, z});
                    }
                }
            }
        }
        this.shell = new int[shell.size() * 3];
        for (int i = 0; i < shell.size(); i++) {
            System.arraycopy(shell.get(i), 0, this.shell, i * 3, 3);
        }
    }

    public int index(int x, int y, int z) {
        return x + sx * (z + sz * y);
    }

    public boolean inside(int x, int y, int z) {
        return x >= 0 && y >= 0 && z >= 0 && x < sx && y < sy && z < sz;
    }

    /** The palette index at a cell (0 outside the ship). */
    public int at(int x, int y, int z) {
        return inside(x, y, z) ? cells[index(x, y, z)] : 0;
    }

    /** Whether a cell has anything that collides. */
    public boolean solid(int x, int y, int z) {
        int p = at(x, y, z);
        return p != 0 && boxes[p] != null && boxes[p].length > 0;
    }

    /** Whether a cell keeps water out (a full block). */
    public boolean watertight(int x, int y, int z) {
        int p = at(x, y, z);
        return p != 0 && tight[p];
    }

    /** How many cells hold a block. */
    public int blocks() {
        int n = 0;
        for (int c : cells) {
            if (c != 0) {
                n++;
            }
        }
        return n;
    }

    /**
     * The flood: every cell's water level (ship-local y the sea outside must reach before water stands in it): from outside the
     * ship's box (a cell's own bottom: the sea is everywhere outside), each step into a cell that lets water through costs nothing
     * but the height of that cell's bottom (water must rise to it); a watertight cell is never reached.
     */
    float[] flood() {
        int n = sx * sy * sz;
        float[] level = new float[n];
        java.util.Arrays.fill(level, SOLID);
        java.util.PriorityQueue<long[]> queue = new java.util.PriorityQueue<>((a, b) -> Long.compare(a[0], b[0]));
        // the seeds: each cell on the box's faces that lets water through, by the face it is reached through: from the side at its own
        // bottom, from below at once, from above only once the sea stands over the whole box
        for (int y = 0; y < sy; y++) {
            for (int z = 0; z < sz; z++) {
                for (int x = 0; x < sx; x++) {
                    boolean side = x == 0 || z == 0 || x == sx - 1 || z == sz - 1;
                    float seed = side ? y : y == 0 ? 0.0F : y == sy - 1 ? sy : SOLID;
                    if (seed != SOLID && !watertight(x, y, z)) {
                        int i = index(x, y, z);
                        level[i] = seed;
                        queue.add(new long[] {(long) seed, i});
                    }
                }
            }
        }
        int[] dx = {1, -1, 0, 0, 0, 0};
        int[] dy = {0, 0, 1, -1, 0, 0};
        int[] dz = {0, 0, 0, 0, 1, -1};
        while (!queue.isEmpty()) {
            long[] q = queue.poll();
            int i = (int) q[1];
            if (q[0] > level[i]) {
                continue;
            }
            int x = i % sx;
            int z = (i / sx) % sz;
            int y = i / (sx * sz);
            for (int k = 0; k < 6; k++) {
                int nx = x + dx[k];
                int ny = y + dy[k];
                int nz = z + dz[k];
                if (!inside(nx, ny, nz) || watertight(nx, ny, nz)) {
                    continue;
                }
                int j = index(nx, ny, nz);
                float l = Math.max(level[i], ny);
                if (l < level[j]) {
                    level[j] = l;
                    queue.add(new long[] {(long) l, j});
                }
            }
        }
        return level;
    }

    /**
     * How much of a column (by its index in {@link #columnX}) keeps the sea out below the waterline {@code w} (ship-local y; the sea
     * outside stands that high there), in blocks: every solid or watertight cell under it, and every cell the water has not reached
     * yet ({@link #floodLevel} over {@code w}), each by how much of it lies under the waterline. Its middle height goes into
     * {@code mid[0]} (ship-local y; undefined when none).
     */
    public double displaced(int column, double w, double[] mid) {
        int x = this.columnX[column];
        int z = this.columnZ[column];
        double v = 0.0;
        double vy = 0.0;
        int top = Math.min(this.sy - 1, (int) Math.floor(w));
        for (int y = 0; y <= top; y++) {
            int i = index(x, y, z);
            boolean dry = this.cells[i] != 0 && this.tight[this.cells[i]] || this.floodLevel[i] >= w;
            if (!dry) {
                continue;
            }
            double part = Math.min(1.0, w - y);
            if (part <= 0.0) {
                continue;
            }
            v += part;
            vy += part * (y + part * 0.5);
        }
        if (mid != null) {
            mid[0] = v > 0.0 ? vy / v : 0.0;
        }
        return v;
    }
}
