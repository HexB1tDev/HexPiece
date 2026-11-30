package com.hexhaki.piece.ship;

/**
 * 4.3.8 (the owner: "study Valkirien skies, and create, I want to create buildable ships like theirs, but smoother, and only boats, no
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

    /**
     * 4.4.0: her cells in a box grown to hold (x, y, z) (unchanged if it already does): {@code out} gets the new size and how far the
     * old cells moved in it (sx, sy, sz, ox, oy, oz); the new cells returned (palette indices, the old ones at their moved places).
     */
    public int[] grownTo(int x, int y, int z, int[] out) {
        int ox = Math.max(0, -x);
        int oy = Math.max(0, -y);
        int oz = Math.max(0, -z);
        int nx = Math.max(this.sx, x + 1) + ox;
        int ny = Math.max(this.sy, y + 1) + oy;
        int nz = Math.max(this.sz, z + 1) + oz;
        out[0] = nx;
        out[1] = ny;
        out[2] = nz;
        out[3] = ox;
        out[4] = oy;
        out[5] = oz;
        int[] cells = new int[nx * ny * nz];
        for (int cy = 0; cy < this.sy; cy++) {
            for (int cz = 0; cz < this.sz; cz++) {
                for (int cx = 0; cx < this.sx; cx++) {
                    cells[(cx + ox) + nx * ((cz + oz) + nz * (cy + oy))] = this.cells[index(cx, cy, cz)];
                }
            }
        }
        return cells;
    }

    /** 4.4.0: a cell's index in a grid of size (nx, ny, nz) its old cells moved (ox, oy, oz) into; -1 for none. */
    public int moved(int index, int nx, int nz, int ox, int oy, int oz) {
        if (index < 0) {
            return -1;
        }
        int x = index % this.sx;
        int z = (index / this.sx) % this.sz;
        int y = index / (this.sx * this.sz);
        return (x + ox) + nx * ((z + oz) + nz * (y + oy));
    }

    public int index(int x, int y, int z) {
        return x + sx * (z + sz * y);
    }

    public boolean inside(int x, int y, int z) {
        return x >= 0 && y >= 0 && z >= 0 && x < sx && y < sy && z < sz;
    }

    /** The six sides in the game's order (Direction.values(): down, up, north, south, west, east) as steps (x, y, z). */
    public static final int[][] SIDES = {{0, -1, 0}, {0, 1, 0}, {0, 0, -1}, {0, 0, 1}, {-1, 0, 0}, {1, 0, 0}};

    /**
     * 4.4.5: which sides of a cell are to be drawn (bit k for SIDES[k]): those not against a block of hers that hides them whole
     * ({@code occludes} by palette entry: a whole opaque cube); outside her grid nothing hides them.
     */
    public int exposed(int x, int y, int z, boolean[] occludes) {
        int bits = 0;
        for (int k = 0; k < 6; k++) {
            int p = this.at(x + SIDES[k][0], y + SIDES[k][1], z + SIDES[k][2]);
            if (p == 0 || p >= occludes.length || !occludes[p]) {
                bits |= 1 << k;
            }
        }
        return bits;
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

    /**
     * 4.5.7 (the owner: "very laggy to be on top" of a sailing ship): her cells no one outside her can see into: each cell that is not a
     * whole opaque block ({@code occludes}, by palette entry) and that no way through such cells joins to her box's faces (a hold closed
     * under her deck; glass, a fence, a slab, a door or a hatch all let the eye in). The sea in such a place is never seen, so a client
     * leaves it as it is (client/ship/ShipHold): 4.3.9 took it out of every block her hold covered as she sailed, each change a rebuilt
     * piece of the world and its light, every tick.
     */
    public boolean[] hidden(boolean[] occludes) {
        int n = this.sx * this.sy * this.sz;
        boolean[] open = new boolean[n];
        int[] queue = new int[n];
        int head = 0;
        int tail = 0;
        for (int y = 0; y < this.sy; y++) {
            for (int z = 0; z < this.sz; z++) {
                for (int x = 0; x < this.sx; x++) {
                    boolean face = x == 0 || y == 0 || z == 0 || x == this.sx - 1 || y == this.sy - 1 || z == this.sz - 1;
                    int i = index(x, y, z);
                    if (face && !opaque(i, occludes)) {
                        open[i] = true;
                        queue[tail++] = i;
                    }
                }
            }
        }
        int[] dx = {1, -1, 0, 0, 0, 0};
        int[] dy = {0, 0, 1, -1, 0, 0};
        int[] dz = {0, 0, 0, 0, 1, -1};
        while (head < tail) {
            int i = queue[head++];
            int x = i % this.sx;
            int z = (i / this.sx) % this.sz;
            int y = i / (this.sx * this.sz);
            for (int k = 0; k < 6; k++) {
                int nx = x + dx[k];
                int ny = y + dy[k];
                int nz = z + dz[k];
                if (!inside(nx, ny, nz)) {
                    continue;
                }
                int j = index(nx, ny, nz);
                if (!open[j] && !opaque(j, occludes)) {
                    open[j] = true;
                    queue[tail++] = j;
                }
            }
        }
        boolean[] hidden = new boolean[n];
        for (int i = 0; i < n; i++) {
            hidden[i] = !open[i] && !opaque(i, occludes);
        }
        return hidden;
    }

    boolean opaque(int i, boolean[] occludes) {
        int p = this.cells[i];
        return p != 0 && p < occludes.length && occludes[p];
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
     * The first of the ship's block boxes a ray meets (ship-local: from (ox, oy, oz) along the unit (dx, dy, dz), at most {@code most}
     * blocks): its cell's index, or -1; {@code hit} gets the point (0..2), the distance (3) and the face's outward normal (4..6).
     * The cells are walked one by one along the ray (Amanatides and Woo), each cell's boxes tested.
     */
    public int ray(double ox, double oy, double oz, double dx, double dy, double dz, double most, double[] hit) {
        int x = (int) Math.floor(ox);
        int y = (int) Math.floor(oy);
        int z = (int) Math.floor(oz);
        int stepX = dx > 0 ? 1 : -1;
        int stepY = dy > 0 ? 1 : -1;
        int stepZ = dz > 0 ? 1 : -1;
        double tx = dx != 0 ? ((dx > 0 ? x + 1 - ox : ox - x) / Math.abs(dx)) : Double.MAX_VALUE;
        double ty = dy != 0 ? ((dy > 0 ? y + 1 - oy : oy - y) / Math.abs(dy)) : Double.MAX_VALUE;
        double tz = dz != 0 ? ((dz > 0 ? z + 1 - oz : oz - z) / Math.abs(dz)) : Double.MAX_VALUE;
        double ddx = dx != 0 ? 1.0 / Math.abs(dx) : Double.MAX_VALUE;
        double ddy = dy != 0 ? 1.0 / Math.abs(dy) : Double.MAX_VALUE;
        double ddz = dz != 0 ? 1.0 / Math.abs(dz) : Double.MAX_VALUE;
        double t = 0.0;
        for (int k = 0; k < 4096 && t <= most; k++) {
            if (inside(x, y, z)) {
                int p = this.cells[index(x, y, z)];
                if (p != 0 && this.boxes[p] != null) {
                    float[] b = this.boxes[p];
                    double best = Double.MAX_VALUE;
                    int face = -1;
                    for (int i = 0; i + 5 < b.length; i += 6) {
                        double[] r = slab(ox, oy, oz, dx, dy, dz, x + b[i], y + b[i + 1], z + b[i + 2], x + b[i + 3], y + b[i + 4], z + b[i + 5]);
                        if (r != null && r[0] < best && r[0] <= most) {
                            best = r[0];
                            face = (int) r[1];
                        }
                    }
                    if (face >= 0) {
                        hit[0] = ox + dx * best;
                        hit[1] = oy + dy * best;
                        hit[2] = oz + dz * best;
                        hit[3] = best;
                        hit[4] = face == 0 ? -stepX : 0;
                        hit[5] = face == 1 ? -stepY : 0;
                        hit[6] = face == 2 ? -stepZ : 0;
                        return index(x, y, z);
                    }
                }
            } else if (x < -1 && stepX < 0 || y < -1 && stepY < 0 || z < -1 && stepZ < 0 || x > this.sx && stepX > 0
                || y > this.sy && stepY > 0 || z > this.sz && stepZ > 0) {
                return -1;
            }
            if (tx <= ty && tx <= tz) {
                t = tx;
                tx += ddx;
                x += stepX;
            } else if (ty <= tz) {
                t = ty;
                ty += ddy;
                y += stepY;
            } else {
                t = tz;
                tz += ddz;
                z += stepZ;
            }
        }
        return -1;
    }

    /** Where a ray enters a box: {distance, the axis of the face it enters by}; null if it misses (or starts inside: 0, axis -1). */
    static double[] slab(double ox, double oy, double oz, double dx, double dy, double dz, double x0, double y0, double z0, double x1,
                         double y1, double z1) {
        double tmin = 0.0;
        double tmax = Double.MAX_VALUE;
        int axis = -1;
        double[] o = {ox, oy, oz};
        double[] d = {dx, dy, dz};
        double[] lo = {x0, y0, z0};
        double[] hi = {x1, y1, z1};
        for (int a = 0; a < 3; a++) {
            if (Math.abs(d[a]) < 1.0E-12) {
                if (o[a] < lo[a] || o[a] > hi[a]) {
                    return null;
                }
                continue;
            }
            double t0 = (lo[a] - o[a]) / d[a];
            double t1 = (hi[a] - o[a]) / d[a];
            if (t0 > t1) {
                double s = t0;
                t0 = t1;
                t1 = s;
            }
            if (t0 > tmin) {
                tmin = t0;
                axis = a;
            }
            tmax = Math.min(tmax, t1);
            if (tmin > tmax) {
                return null;
            }
        }
        return axis < 0 ? null : new double[] {tmin, axis};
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
