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

/**
 * 4.9.5: walking on a ship, in her own frame (no glitches, no mob floating over her, normal walking on deck at all times). Minecraft can only stand an entity on blocks; a ship here is one model, so her decks, stairs and walls are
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
    /** 1.8.7: a design's rail stands a block high: with {@link #RAIL_HEAD} over it no jump cleared it, so nobody could leave her by her side. */
    public static final double HIGH_RAIL_HEAD = 0.1;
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
                this.railAbove = this.onRail(x, z, y0) ? Double.MAX_VALUE : y0 + FLOOR_EPS - railHead(t);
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

    /** How far over its top a rail of {@code t} still holds whoever walks into it. */
    private static double railHead(ShipType t) {
        return t.design ? HIGH_RAIL_HEAD : RAIL_HEAD;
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
                boolean rail = p.rail && !this.type.open(px, pz);
                double top = rail ? p.maxY + railHead(this.type) : p.maxY;
                if ((top <= lo && !(rail && p.maxY > this.railAbove)) || p.minY >= hi) {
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

    /** 5.8.3: the farthest {@link #pushOut} moves a body in one tick (blocks): her fastest sweep (under half a block) and room to spare. */
    public static final double PUSH_REACH = 1.0;
    /** 5.8.3: how far up or down along her side {@link #pushOut} looks for room when no way across has any (blocks), and its step. */
    public static final double SQUEEZE_REACH = PUSH_REACH;
    public static final double SQUEEZE_STEP = 0.05;
    /** 5.8.3: the step by which {@link #pushOut} takes a way on along its line to bring a body out of her space (blocks). */
    static final double RING_STEP = 0.05;

    /**
     * 5.8.3: how far a body (feet's middle x, y, z in her frame; half width w) is in her space across, as Aboard.find tells who is aboard
     * her (ShipType.inside: under her bulwarks' foot its middle in her hull, over it its box over her plan): her half width there and
     * the margin less its distance from her middle line (blocks; 0 or more is in her space, aboard; very low outside her length or
     * height). Her outline is sampled each half block along her: where she narrows fast (her bow, her stern) one just off her planks can
     * read a little in.
     */
    static double inness(ShipType t, double x, double y, double z, double w) {
        double margin = y >= t.deckY - ShipType.BAND_BELOW ? w + Aboard.MARGIN : Aboard.MARGIN;
        if (y < t.minY - margin || y > t.maxY + 3.0 || z < t.minZ - margin || z > t.maxZ + margin) {
            return -1e9;
        }
        double half = t.halfWidth(z, y);
        return half < 0.0 ? -1e9 : half + margin - Math.abs(x);
    }

    /** 5.8.3: whether a way out puts a body deeper in her space than it is ({@code was}: its inness now): in it, and deeper. */
    private static boolean deeper(double now, double was) {
        return now >= 0.0 && now > was + 1e-9;
    }

    /** 5.8.3: whether a place (her frame: a box's feet's middle) has room for it apart from her: no other ship's solids hold it there. */
    public interface Room {
        boolean free(double x, double y, double z);
    }

    /**
     * 5.8.3: a box (feet's middle x, y, z in her frame; half width {@code w}; height {@code h}) that her own move has put inside her
     * solids though it is not aboard her (a swimmer at her side, someone on a dock as she comes alongside, a jumper pressed against her
     * tall side as she turns): the least move out of them (her frame, into out[0..2]), as a shulker box or a piston pushes. Each step
     * takes it out of the solid it is deepest in, the shortest way of that solid's that clears it (along each of its sides' axes, either
     * way; up onto its top; down under its bottom); never into her (no deeper in her space than it is, {@link #inness}: it is not
     * aboard her, so it is kept out of her), except up onto a top at her weather deck's foot or higher (it comes to stand on her); and
     * only where {@code room} (if any) has room for it (another ship's side beside it: squeezed between two hulls, out the way they leave
     * it). A way that clears her solids with it still in her space (her outline sampled each half block: her bow or her swinging stern
     * sweeping fast) is taken on along its line until it is out, within {@link #PUSH_REACH} of where it was: one in her space is aboard
     * her and carried, dragged along at her side. With no way across, up or down along her side to the nearest height with room
     * ({@link #SQUEEZE_REACH}: a gap between two hulls too narrow for it there, it goes where the gap is wider). False (out zero) when
     * it is not inside her deeper than {@link #TOUCH}, or nothing gets it clear.
     */
    public boolean pushOut(ShipType t, double x, double y, double z, double w, double h, Room room, double[] out) {
        out[0] = 0.0;
        out[1] = 0.0;
        out[2] = 0.0;
        double pen = this.penetration(t, x, y, z, w, h);
        if (pen <= TOUCH) {
            return false;
        }
        double cx = x;
        double cy = y;
        double cz = z;
        // never deeper into her space than it is (out of it if it was out: in it, it is aboard her)
        double in = inness(t, x, y, z, w);
        double[] moves = new double[10 * 4]; // dx, dy, dz, length
        for (int iter = 0; iter < 4 && pen > TOUCH; iter++) {
            // the solid it is deepest in
            this.gather(t, cx - w - 1, cz - w - 1, cx + w + 1, cz + w + 1);
            Prism p = null;
            double deepest = TOUCH;
            for (int k = 0; k < this.count; k++) {
                Prism q = t.solids[this.cand[k]];
                double d = Math.min(Math.min(q.maxY - cy, cy + h - q.minY), q.overlap(cx, cz, w));
                if (d > deepest) {
                    deepest = d;
                    p = q;
                }
            }
            if (p == null) {
                break;
            }
            int n = 0;
            int axes = p.aligned ? 2 : 4;
            for (int i = 0; i < axes; i++) {
                double nx = i == 0 ? 1.0 : i == 1 ? 0.0 : i == 2 ? p.ux : -p.uz;
                double nz = i == 0 ? 0.0 : i == 1 ? 1.0 : i == 2 ? p.uz : p.ux;
                double r = w * (Math.abs(nx) + Math.abs(nz)) + p.a * Math.abs(p.ux * nx + p.uz * nz) + p.b * Math.abs(-p.uz * nx + p.ux * nz);
                double dist = (cx - p.cx) * nx + (cz - p.cz) * nz;
                double side = dist >= 0.0 ? 1.0 : -1.0;
                double near = r - Math.abs(dist) + SKIN; // out on the side it is on
                double far = r + Math.abs(dist) + SKIN; // through to the other
                n = add(moves, n, nx * side * near, 0.0, nz * side * near, near);
                n = add(moves, n, -nx * side * far, 0.0, -nz * side * far, far);
            }
            n = add(moves, n, 0.0, p.maxY - cy, 0.0, p.maxY - cy);
            n = add(moves, n, 0.0, p.minY - h - SKIN - cy, 0.0, cy + h + SKIN - p.minY);
            // the shortest that clears her with it out of her space (taken on along its line as far as that needs), else the shortest
            // that clears her, else the shortest that gets it less deep (then the next solid)
            double pickX = 0.0;
            double pickY = 0.0;
            double pickZ = 0.0;
            boolean pickClear = false;
            boolean pickOut = false;
            boolean any = false;
            double pickPen = pen;
            boolean[] tried = new boolean[n];
            for (int round = 0; round < n && !pickOut; round++) {
                int m = -1;
                for (int j = 0; j < n; j++) {
                    if (!tried[j] && (m < 0 || moves[j * 4 + 3] < moves[m * 4 + 3])) {
                        m = j;
                    }
                }
                tried[m] = true;
                double mx = moves[m * 4];
                double my = moves[m * 4 + 1];
                double mz = moves[m * 4 + 2];
                double len = moves[m * 4 + 3];
                if (Math.hypot(Math.hypot(cx + mx - x, cy + my - y), cz + mz - z) > PUSH_REACH) {
                    continue;
                }
                double nx = cx + mx;
                double ny = cy + my;
                double nz = cz + mz;
                boolean onTop = my > 0.0 && mx == 0.0 && mz == 0.0 && ny >= t.deckY - ShipType.BAND_BELOW;
                double inNow = inness(t, nx, ny, nz, w);
                if (!onTop && deeper(inNow, in)) {
                    continue; // into her
                }
                if (room != null && !room.free(nx, ny, nz)) {
                    continue; // into another ship
                }
                double after = this.penetration(t, nx, ny, nz, w, h);
                if (after <= TOUCH) {
                    if (onTop || inNow < 0.0) {
                        pickX = mx;
                        pickY = my;
                        pickZ = mz;
                        pickPen = after;
                        pickClear = true;
                        pickOut = true;
                        any = true;
                        break;
                    }
                    // on along its line until it is out of her space
                    boolean out2 = false;
                    for (double k = len + RING_STEP; k <= len + 2.0 * PUSH_REACH; k += RING_STEP) {
                        double ex = cx + mx / len * k;
                        double ey = cy + my / len * k;
                        double ez = cz + mz / len * k;
                        if (Math.hypot(Math.hypot(ex - x, ey - y), ez - z) > PUSH_REACH) {
                            break;
                        }
                        if (inness(t, ex, ey, ez, w) < 0.0 && this.penetration(t, ex, ey, ez, w, h) <= TOUCH
                            && (room == null || room.free(ex, ey, ez))) {
                            pickX = ex - cx;
                            pickY = ey - cy;
                            pickZ = ez - cz;
                            pickPen = 0.0;
                            pickClear = true;
                            pickOut = true;
                            any = true;
                            out2 = true;
                            break;
                        }
                    }
                    if (out2) {
                        break;
                    }
                    if (!pickClear) {
                        pickX = mx;
                        pickY = my;
                        pickZ = mz;
                        pickPen = after;
                        pickClear = true;
                        any = true;
                    }
                } else if (!any && after < pickPen - 1e-9) {
                    pickX = mx;
                    pickY = my;
                    pickZ = mz;
                    pickPen = after;
                    any = true;
                }
            }
            if (!any) {
                return this.squeezed(t, x, y, z, w, h, room, in, out); // no way across out of her that keeps it out of her
            }
            cx += pickX;
            cy += pickY;
            cz += pickZ;
            pen = pickPen;
            if (pickOut) {
                break;
            }
        }
        if (pen > TOUCH) {
            return this.squeezed(t, x, y, z, w, h, room, in, out);
        }
        out[0] = cx - x;
        out[1] = cy - y;
        out[2] = cz - z;
        return true;
    }

    /**
     * 5.8.3: {@link #pushOut} with no way across: the nearest height, down or up along her side (by {@link #SQUEEZE_STEP} to
     * {@link #SQUEEZE_REACH}), where it is clear of her, no deeper in her outline (or on one of her tops at her weather deck's foot or
     * over: standing on her) and has room.
     */
    private boolean squeezed(ShipType t, double x, double y, double z, double w, double h, Room room, double in, double[] out) {
        for (double d = SQUEEZE_STEP; d <= SQUEEZE_REACH + 1e-9; d += SQUEEZE_STEP) {
            for (int sign = -1; sign <= 1; sign += 2) {
                double ny = y + sign * d;
                if (this.penetration(t, x, ny, z, w, h) > TOUCH) {
                    continue;
                }
                double top = this.floorUnder(t, x, ny, z, w, 0.0);
                if (sign > 0 && !Double.isNaN(top) && top >= t.deckY - ShipType.BAND_BELOW) {
                    ny = top; // on her top: standing on her
                } else if (deeper(inness(t, x, ny, z, w), in)) {
                    continue;
                }
                if (room != null && !room.free(x, ny, z)) {
                    continue;
                }
                out[0] = 0.0;
                out[1] = ny - y;
                out[2] = 0.0;
                return true;
            }
        }
        out[0] = 0.0;
        out[1] = 0.0;
        out[2] = 0.0;
        return false;
    }

    private static int add(double[] moves, int n, double dx, double dy, double dz, double length) {
        moves[n * 4] = dx;
        moves[n * 4 + 1] = dy;
        moves[n * 4 + 2] = dz;
        moves[n * 4 + 3] = length;
        return n + 1;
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
