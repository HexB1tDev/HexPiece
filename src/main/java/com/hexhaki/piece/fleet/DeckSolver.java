package com.hexhaki.piece.fleet;

/**
 * 4.9.5: walking on a ship, in her own frame (the owner: "No glitches, no mobs flying on top of the ship ... normal walking on top of
 * the ship at all times"). Minecraft can only stand an entity on blocks; a ship here is one model, so her decks, stairs and walls are
 * given to every entity's own move by this (fleet/Decks from the Entity.collide hook): the move, turned into her frame, is clipped
 * against her solids exactly as Minecraft clips a move against blocks, and turned back.
 *
 * <p>Minecraft's rules, kept: the up and down part first, with the box where it stands; then across; a box resting on a top (its feet
 * at the top, to a hundred-thousandth) stands on it and is not held by it across; stepping up {@code step} (0.6 for players and most mobs)
 * when held across while on the ground or landing this move (up as far as there is room, across, then down); a solid the box is already
 * inside never holds it (it can always get out). One difference, for slanted walls (her hull's planks are turned): across, the box
 * slides along what holds it (the move's part into the wall taken out) instead of stopping on one axis, so walking along her curved
 * sides feels like walking along a straight wall of blocks. The mover's box is a square in her frame (a player's 0.6 by 0.6, upright).
 *
 * <p>Pure (no Minecraft API): the tests drive it as the game does. One solver per thread (its scratch arrays).
 */
public final class DeckSolver {
    /** The gap kept from a wall that held a move (blocks). */
    public static final double SKIN = 1e-6;
    /**
     * Feet this far below a top (blocks) stand on it; a top this little above the feet does not hold them across (Minecraft's own
     * tolerance, Mth.equal's: her carry's roundings are a billion times smaller; anything deeper is put back by {@link #recover}).
     */
    public static final double FLOOR_EPS = 1e-5;
    /**
     * 5.0.4: a rail holds whoever walks into it with their feet under its top and as much again as this (blocks): from a seat or a keg
     * beside her low rail (the starters' is under half a block high) one cannot walk on over it into the sea; a jump from her deck (a
     * block and a quarter) still clears it, and standing on her rail is as before.
     */
    public static final double RAIL_HEAD = 0.5;
    /** An overlap shallower than this is touching, not inside (blocks). */
    public static final double TOUCH = 1e-4;
    /** Feet sunk into a floor by at most this (blocks) are put back on it ({@link #recover}). */
    public static final double RECOVER = 0.3;

    /** What a move did. */
    public static final class Result {
        public double dx;
        public double dy;
        public double dz;
        /** Down was held: the feet stand on her. */
        public boolean landed;
        /** Up was held. */
        public boolean ceiling;
        /** Stepped up something. */
        public boolean stepped;
        /**
         * Something of hers changed the move. When nothing did, (dx, dy, dz) is the move exactly as given, to the last bit: Minecraft
         * tells a landing by the fall it was given and the one it got being unequal ({@code movement.y != result.y}), so a rounding
         * would stand a falling body on air.
         */
        public boolean changed;
        /** The walls that held it across: their normals (her frame), out of the wall. */
        public int hits;
        public final double[] nx = new double[8];
        public final double[] nz = new double[8];

        void clear() {
            this.dx = 0;
            this.dy = 0;
            this.dz = 0;
            this.landed = false;
            this.ceiling = false;
            this.stepped = false;
            this.changed = false;
            this.hits = 0;
        }
    }

    private final int[] cand = new int[1024];
    private final boolean[] seen = new boolean[4096];
    private int count;
    private ShipType type;
    private double w;
    private double h;
    /** In a step: rails above this height hold as walls (Prism.rail); none otherwise. */
    private double railAbove = Double.MAX_VALUE;
    private final double[] hitN = new double[2];
    private final Result scratch = new Result();

    private void gather(ShipType t, double x0, double z0, double x1, double z1) {
        this.type = t;
        this.count = t.near(x0, z0, x1, z1, this.cand, this.seen);
    }

    /**
     * Moves a box (feet's middle at x, y, z in her frame; half width {@code w}; height {@code h}) by (dx, dy, dz) against her solids.
     * {@code onGround}: it stood on something before the move (hers or the world's). {@code step}: how high it steps.
     */
    public void move(ShipType t, double x, double y, double z, double w, double h, double dx, double dy, double dz, boolean onGround,
                     double step, Result out) {
        out.clear();
        this.w = w;
        this.h = h;
        double reach = w + Math.abs(dx) + Math.abs(dz) + 1.0;
        this.gather(t, x - reach, z - reach, x + reach, z + reach);
        double lift = this.recover(x, y, z);
        double y0 = y + lift;
        double ny = this.clipY(x, z, y0, dy);
        boolean landed = lift > 0.0 || (dy < 0.0 && ny > dy + 1e-9);
        boolean ceiling = dy > 0.0 && ny < dy - 1e-9;
        double y1 = y0 + ny;
        double net = ny; // the vertical part from y0
        this.slide(x, y1, z, dx, dz, out);
        double x2 = x + out.dx;
        double z2 = z + out.dz;
        boolean stepped = false;
        if (out.hits > 0 && step > 0.0 && (onGround || landed)) {
            // Minecraft's step: from where it stood, up as far as there is room (to the step), across, then down by what it rose (and
            // its own fall); taken if it got further across
            double up = this.clipY(x, z, y0, step);
            if (up > 1e-7) {
                Result across = this.scratch;
                across.clear();
                // 5.0.1: a rail is never stepped up onto (Prism.rail): in the step it holds as a wall, unless it is a rail it stands on
                // (5.0.4: and a rail under the feet by less than RAIL_HEAD: a step from a seat beside her low rail goes nowhere over it)
                this.railAbove = this.onRail(x, z, y0) ? Double.MAX_VALUE : y0 + FLOOR_EPS - RAIL_HEAD;
                this.slide(x, y0 + up, z, dx, dz, across);
                this.railAbove = Double.MAX_VALUE;
                double x3 = x + across.dx;
                double z3 = z + across.dz;
                double down = this.clipY(x3, z3, y0 + up, dy - up);
                double before = (x2 - x) * (x2 - x) + (z2 - z) * (z2 - z);
                double after = (x3 - x) * (x3 - x) + (z3 - z) * (z3 - z);
                if (after > before + 1e-12) {
                    x2 = x3;
                    z2 = z3;
                    landed = (dy - up) < 0.0 && down > (dy - up) + 1e-9;
                    // 5.8.0: come down by all it rose and its own fall with nothing under it (a step off an edge), its way down is the
                    // fall as asked, to the last bit: up + (dy - up) is not dy in its last bit, and Minecraft's move reads any fall not
                    // as asked as one met (on the ground in mid-air for a tick: a jump off nothing)
                    net = landed || down != dy - up ? up + down : dy;
                    y1 = y0 + net;
                    stepped = true;
                    out.hits = across.hits;
                    System.arraycopy(across.nx, 0, out.nx, 0, across.hits);
                    System.arraycopy(across.nz, 0, out.nz, 0, across.hits);
                }
            }
        }
        boolean across = out.hits > 0 || stepped;
        boolean vertical = lift > 0.0 || net != dy;
        out.dx = across ? x2 - x : dx;
        out.dy = vertical ? y1 - y : dy;
        out.dz = across ? z2 - z : dz;
        out.landed = landed;
        out.ceiling = ceiling;
        out.stepped = stepped;
        out.changed = across || vertical;
    }

    /**
     * How far up (0 if none) feet sunk a little into a floor go to stand on it again: the highest top of a solid the box's bottom is in
     * (its top above the feet by at most {@link #RECOVER}) with room above for the box. Her moves never sink anyone (they are carried
     * with her); this keeps a rounding, a late packet or a teleport from leaving feet in a deck.
     */
    double recover(double x, double y, double z) {
        double best = 0.0;
        for (int k = 0; k < this.count; k++) {
            Prism p = this.type.solids[this.cand[k]];
            if (p.maxY > y + FLOOR_EPS && p.maxY - y <= RECOVER && p.minY < y + FLOOR_EPS && p.overlap(x, z, this.w) > TOUCH) {
                best = Math.max(best, p.maxY - y);
            }
        }
        if (best <= 0.0) {
            return 0.0;
        }
        // room above: nothing else the raised box would be inside
        double y1 = y + best;
        for (int k = 0; k < this.count; k++) {
            Prism p = this.type.solids[this.cand[k]];
            if (p.minY < y1 + this.h - FLOOR_EPS && p.maxY > y1 + FLOOR_EPS && p.overlap(x, z, this.w) > TOUCH) {
                return 0.0;
            }
        }
        return best;
    }

    /** Whether the feet at height y stand on a rail's top (walking along her rail, its next length is a step onto it). */
    boolean onRail(double x, double z, double y) {
        for (int k = 0; k < this.count; k++) {
            Prism p = this.type.solids[this.cand[k]];
            if (p.rail && Math.abs(p.maxY - y) <= FLOOR_EPS && p.overlap(x, z, this.w) > 1e-7) {
                return true;
            }
        }
        return false;
    }

    /** The up or down part of a move from (x, y, z): Minecraft's own (tops below the feet hold a fall, bottoms above the head a rise). */
    double clipY(double x, double z, double y, double dy) {
        if (dy == 0.0) {
            return 0.0;
        }
        double allowed = dy;
        for (int k = 0; k < this.count; k++) {
            Prism p = this.type.solids[this.cand[k]];
            if (p.overlap(x, z, this.w) <= 1e-7) {
                continue;
            }
            if (dy < 0.0) {
                if (p.maxY <= y + FLOOR_EPS && p.maxY - y > allowed) {
                    allowed = p.maxY - y;
                }
            } else if (p.minY >= y + this.h - FLOOR_EPS && p.minY - (y + this.h) < allowed) {
                allowed = p.minY - (y + this.h);
            }
        }
        return allowed;
    }

    /** The across part of a move from (x, y, z) by (dx, dz): swept against every solid at that height, sliding along what holds it. */
    void slide(double x, double y, double z, double dx, double dz, Result out) {
        double px = x;
        double pz = z;
        double rx = dx;
        double rz = dz;
        double lo = y + FLOOR_EPS;
        double hi = y + this.h - FLOOR_EPS;
        out.hits = 0;
        for (int iter = 0; iter < 4; iter++) {
            if (rx * rx + rz * rz < 1e-18) {
                rx = 0.0;
                rz = 0.0;
                break;
            }
            double best = Double.MAX_VALUE;
            double bx = 0.0;
            double bz = 0.0;
            for (int k = 0; k < this.count; k++) {
                Prism p = this.type.solids[this.cand[k]];
                double top = p.rail ? p.maxY + RAIL_HEAD : p.maxY;
                if ((top <= lo && !(p.rail && p.maxY > this.railAbove)) || p.minY >= hi) {
                    continue;
                }
                double t = this.timeOfImpact(p, px, pz, rx, rz);
                if (t < best) {
                    best = t;
                    bx = this.hitN[0];
                    bz = this.hitN[1];
                }
            }
            if (best > 1.0) {
                px += rx;
                pz += rz;
                rx = 0.0;
                rz = 0.0;
                break;
            }
            double vn = rx * bx + rz * bz;
            double stop = vn < 0.0 ? Math.max(0.0, best - SKIN / -vn) : best;
            px += rx * stop;
            pz += rz * stop;
            double remain = 1.0 - stop;
            rx *= remain;
            rz *= remain;
            if (out.hits < out.nx.length) {
                out.nx[out.hits] = bx;
                out.nz[out.hits] = bz;
                out.hits++;
            }
            double into = rx * bx + rz * bz;
            if (into < 0.0) {
                rx -= into * bx;
                rz -= into * bz;
            }
            // into a corner: the slide would go back into a wall met before: it stops there
            for (int m = 0; m + 1 < out.hits; m++) {
                if (rx * out.nx[m] + rz * out.nz[m] < -1e-12) {
                    rx = 0.0;
                    rz = 0.0;
                }
            }
        }
        out.dx = px - x;
        out.dz = pz - z;
    }

    /**
     * When (0..1 of the move) a square at (px, pz) moving by (rx, rz) first touches a prism's rectangle, its normal into
     * {@link #hitN}; Double.MAX_VALUE if it never does in this move, or if the square is already inside it (it may leave freely).
     * Separating axes: X, Z and the rectangle's own two.
     */
    double timeOfImpact(Prism p, double px, double pz, double rx, double rz) {
        double enter = -Double.MAX_VALUE;
        double exit = Double.MAX_VALUE;
        double enx = 0.0;
        double enz = 0.0;
        double enterSpeed = 0.0;
        int axes = p.aligned ? 2 : 4;
        for (int i = 0; i < axes; i++) {
            double nx;
            double nz;
            switch (i) {
                case 0 -> {
                    nx = 1.0;
                    nz = 0.0;
                }
                case 1 -> {
                    nx = 0.0;
                    nz = 1.0;
                }
                case 2 -> {
                    nx = p.ux;
                    nz = p.uz;
                }
                default -> {
                    nx = -p.uz;
                    nz = p.ux;
                }
            }
            double rs = this.w * (Math.abs(nx) + Math.abs(nz));
            double rp = p.a * Math.abs(p.ux * nx + p.uz * nz) + p.b * Math.abs(-p.uz * nx + p.ux * nz);
            double r = rs + rp;
            double dist = (px - p.cx) * nx + (pz - p.cz) * nz;
            double vn = rx * nx + rz * nz;
            if (Math.abs(vn) < 1e-15) {
                if (Math.abs(dist) >= r - 1e-9) {
                    return Double.MAX_VALUE; // apart on this axis and not moving along it: never meets
                }
                continue;
            }
            double t1 = (-r - dist) / vn;
            double t2 = (r - dist) / vn;
            double a = Math.min(t1, t2);
            double b = Math.max(t1, t2);
            if (a > enter) {
                enter = a;
                double side = dist >= 0.0 ? 1.0 : -1.0;
                enx = nx * side;
                enz = nz * side;
                enterSpeed = Math.abs(vn);
            }
            if (b < exit) {
                exit = b;
            }
        }
        if (enter >= exit || enter > 1.0 || exit <= 0.0) {
            return Double.MAX_VALUE;
        }
        if (enter < 0.0) {
            // already overlapping at the start: touching (shallower than TOUCH, moving in) holds it now; deeper, it is inside: free
            if (-enter * enterSpeed > TOUCH || (enx * rx + enz * rz) >= 0.0) {
                return Double.MAX_VALUE;
            }
            enter = 0.0;
        }
        this.hitN[0] = enx;
        this.hitN[1] = enz;
        return enter;
    }

    /** The deepest any solid holds a box (feet x, y, z; half w; height h) inside it, 0 if none: the tests' check of no one in a wall. */
    public double penetration(ShipType t, double x, double y, double z, double w, double h) {
        this.w = w;
        this.h = h;
        this.gather(t, x - w - 1, z - w - 1, x + w + 1, z + w + 1);
        double worst = 0.0;
        for (int k = 0; k < this.count; k++) {
            Prism p = t.solids[this.cand[k]];
            double vy = Math.min(p.maxY - y, y + h - p.minY);
            if (vy <= 0) {
                continue;
            }
            double across = p.overlap(x, z, w);
            if (across <= 0) {
                continue;
            }
            worst = Math.max(worst, Math.min(vy, across));
        }
        return worst;
    }

    /**
     * As {@link #penetration}, counting only what rises above {@code above} or is a rail (5.0.1: her mob paths' room to stand, kept clear
     * of walls by a margin but not of the next stair tread, which a mob steps onto).
     */
    public double penetrationAbove(ShipType t, double x, double y, double z, double w, double h, double above) {
        this.w = w;
        this.h = h;
        this.gather(t, x - w - 1, z - w - 1, x + w + 1, z + w + 1);
        double worst = 0.0;
        for (int k = 0; k < this.count; k++) {
            Prism p = t.solids[this.cand[k]];
            if (p.maxY <= above && !p.rail) {
                continue;
            }
            double vy = Math.min(p.maxY - y, y + h - p.minY);
            if (vy <= 0) {
                continue;
            }
            double across = p.overlap(x, z, w);
            if (across <= 0) {
                continue;
            }
            worst = Math.max(worst, Math.min(vy, across));
        }
        return worst;
    }

    /** The top of her floor right under the feet (within {@code below} blocks), or NaN if none: the tests' "standing on her". */
    public double floorUnder(ShipType t, double x, double y, double z, double w, double below) {
        this.w = w;
        this.gather(t, x - w - 1, z - w - 1, x + w + 1, z + w + 1);
        double top = Double.NaN;
        for (int k = 0; k < this.count; k++) {
            Prism p = t.solids[this.cand[k]];
            if (p.maxY <= y + FLOOR_EPS && p.maxY >= y - below && p.overlap(x, z, w) > 1e-7) {
                if (Double.isNaN(top) || p.maxY > top) {
                    top = p.maxY;
                }
            }
        }
        return top;
    }
}
