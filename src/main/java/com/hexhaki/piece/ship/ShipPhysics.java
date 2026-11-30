package com.hexhaki.piece.ship;

/**
 * 4.3.8: a boat on the sea (ship/ShipGrid's blocks): where it is, how it lies and moves, stepped at the game's 20 ticks a second on the
 * server (ship/ShipEntity) and drawn between ticks on the client. Pure (no Minecraft API): the world is asked through {@link World}.
 *
 * <p>Its frame: the grid's cells ({@link ShipGrid}) about its centre of mass; world = position + R (cell - centre), R a turn by
 * {@link #yaw} about +Y (right-handed: radians, + turns +Z toward +X), after a {@link #pitch} about +X and a {@link #roll} about +Z
 * (small: the waves and its load).
 *
 * <p>The forces (SI-like: blocks are metres, its mass in blocks of water, seconds): its weight at its centre of mass; the sea's lift up
 * each column of its hull, as much as the water it keeps out under the waterline there (ShipGrid.displaced: an open boat's dry inside,
 * a hull's enclosed air), at the middle of what it keeps out: so it settles at its draft, heaves and rocks on the swell and rights
 * itself (more lift on the side that dips), lists when loaded to one side; the water's drag on its heave and rocking; the helm's thrust
 * along its bow toward a top speed that falls with its size, little drag ahead and much sideways (its keel: it holds its course and
 * carves its turns), a turn rate by the rudder that falls with its length and needs way on it; the land: its shell never goes into a
 * solid block (it runs aground and stops; it rests on the seabed).
 */
public final class ShipPhysics {
    /** What the ship asks of the world. */
    public interface World {
        /** The sea's surface height at world (x, z), looking near height y (NaN: no water there). */
        double water(double x, double y, double z);

        /** Whether the world block at (x, y, z) is solid ground (it stops a hull). */
        boolean solid(int x, int y, int z);
    }

    public final ShipGrid grid;
    /** Where its bow points in its own frame (unit, x and z): the helm's facing at launch. */
    public final double bowX;
    public final double bowZ;
    /** Its centre of mass in the world, its velocity (blocks a second). */
    public double x;
    public double y;
    public double z;
    public double vx;
    public double vy;
    public double vz;
    /** Its turns (radians) and their rates (radians a second). */
    public double yaw;
    public double pitch;
    public double roll;
    public double yawRate;
    public double pitchRate;
    public double rollRate;
    /** The helm: throttle and rudder (-1 to 1; rudder + turns to starboard, the right), anchored (holds it where it is). */
    public double throttle;
    public double rudder;
    public boolean anchored;
    /**
     * 4.4.2: the wind where she is (Wind: where it blows toward, as a yaw; how hard, 0 to 1; NaN angle: no wind, her throttle drives
     * her straight, as the tests' sea) and her sail against what she needs (ShipBlocks.sail over Wind.SAIL_PER_MASS of her mass).
     */
    public double windAngle = Double.NaN;
    public double windStrength = 1.0;
    public double sailCover = 1.0;
    /** Seconds it has been afloat (the swell's clock). */
    public double time;
    /** How much of its weight the sea carries now (0 to over 1), how far it is from land (whether it hit anything last step). */
    public double afloat;
    public boolean aground;

    /** Gravity (blocks a second squared) and the swell (blocks, seconds). */
    public static final double G = 9.81;
    public static double SWELL = 0.12;
    public static double SWELL_PERIOD = 7.0;
    /** How the water slows its heave and its rocking (a second), and the water that moves with it (a share of its mass). */
    public static double HEAVE_DRAG = 1.6;
    public static double ROCK_DRAG = 1.4;
    public static double ADDED_MASS = 0.6;
    /** The tilt it never passes (radians). */
    public static double MOST_TILT = 0.45;
    /** Its top speed (blocks a second) for a small boat and how it falls with its mass; how quickly it reaches it; drag. */
    public static double TOP_SPEED = 9.0;
    public static double SPEED_MASS = 2500.0;
    public static double LEAST_SPEED = 4.0;
    public static double ACCELERATE = 0.35;
    public static double COAST = 0.18;
    public static double KEEL = 2.6;
    /** Its turn (radians a second) for a ten-block boat, how it falls with length, how quickly the rudder takes, the share at rest. */
    public static double TURN = 0.55;
    public static double TURN_EASE = 1.6;
    public static double TURN_STILL = 0.3;

    public ShipPhysics(ShipGrid grid, double bowX, double bowZ) {
        this.grid = grid;
        double l = Math.sqrt(bowX * bowX + bowZ * bowZ);
        this.bowX = l > 0.0 ? bowX / l : 0.0;
        this.bowZ = l > 0.0 ? bowZ / l : -1.0;
    }

    /**
     * 4.4.0: the same ship on a changed grid (a block set or taken at sea; {@code ox, oy, oz}: how far her old cells moved in the new
     * grid, when it grew below or behind her old box): her state kept, her position set so that every old cell is where it was in the
     * world (her centre of mass moves with what changed).
     */
    public ShipPhysics regrid(ShipGrid ng, int ox, int oy, int oz) {
        ShipPhysics p = new ShipPhysics(ng, this.bowX, this.bowZ);
        double[] w = new double[3];
        toWorld(ng.comX - ox, ng.comY - oy, ng.comZ - oz, w);
        p.x = w[0];
        p.y = w[1];
        p.z = w[2];
        p.vx = this.vx;
        p.vy = this.vy;
        p.vz = this.vz;
        p.yaw = this.yaw;
        p.pitch = this.pitch;
        p.roll = this.roll;
        p.yawRate = this.yawRate;
        p.pitchRate = this.pitchRate;
        p.rollRate = this.rollRate;
        p.throttle = this.throttle;
        p.rudder = this.rudder;
        p.anchored = this.anchored;
        p.time = this.time;
        p.windAngle = this.windAngle;
        p.windStrength = this.windStrength;
        p.sailCover = this.sailCover;
        p.afloat = this.afloat;
        p.aground = this.aground;
        return p;
    }

    // ------------------------------------------------------------------------------------------------------------------ the frame

    /** The world point of a ship-local point (cell units, the grid's corner at 0): into {@code out}. */
    public void toWorld(double lx, double ly, double lz, double[] out) {
        double dx = lx - this.grid.comX;
        double dy = ly - this.grid.comY;
        double dz = lz - this.grid.comZ;
        turn(dx, dy, dz, out);
        out[0] += this.x;
        out[1] += this.y;
        out[2] += this.z;
    }

    /** The ship-local point (cell units) of a world point: into {@code out}. */
    public void toLocal(double wx, double wy, double wz, double[] out) {
        unturn(wx - this.x, wy - this.y, wz - this.z, out);
        out[0] += this.grid.comX;
        out[1] += this.grid.comY;
        out[2] += this.grid.comZ;
    }

    /** A ship-local direction turned into the world's (R: roll, then pitch, then yaw). */
    public void turn(double dx, double dy, double dz, double[] out) {
        double cr = Math.cos(this.roll);
        double sr = Math.sin(this.roll);
        double x1 = dx * cr - dy * sr;
        double y1 = dx * sr + dy * cr;
        double cp = Math.cos(this.pitch);
        double sp = Math.sin(this.pitch);
        double y2 = y1 * cp - dz * sp;
        double z2 = y1 * sp + dz * cp;
        double cy = Math.cos(this.yaw);
        double sy = Math.sin(this.yaw);
        out[0] = x1 * cy + z2 * sy;
        out[1] = y2;
        out[2] = -x1 * sy + z2 * cy;
    }

    /** A world direction turned into the ship's (R transposed). */
    public void unturn(double wx, double wy, double wz, double[] out) {
        double cy = Math.cos(this.yaw);
        double sy = Math.sin(this.yaw);
        double x1 = wx * cy - wz * sy;
        double z1 = wx * sy + wz * cy;
        double cp = Math.cos(this.pitch);
        double sp = Math.sin(this.pitch);
        double y2 = wy * cp + z1 * sp;
        double z2 = -wy * sp + z1 * cp;
        double cr = Math.cos(this.roll);
        double sr = Math.sin(this.roll);
        out[0] = x1 * cr + y2 * sr;
        out[1] = -x1 * sr + y2 * cr;
        out[2] = z2;
    }

    // ------------------------------------------------------------------------------------------------------------------ the sea

    /** The swell's rise (blocks) at world (x, z) at time t: two long, low waves crossing. */
    public static double swell(double x, double z, double t) {
        double w = 2.0 * Math.PI / SWELL_PERIOD;
        return SWELL * (0.6 * Math.sin(w * t + x * 0.09 + z * 0.05) + 0.4 * Math.sin(w * 0.73 * t - x * 0.04 + z * 0.11 + 1.7));
    }

    /**
     * Puts it at its draft at (x, z) with the sea under it (the height at which the sea carries its weight: found by halving), level,
     * still: so it starts afloat, not dropping into the water.
     */
    public void settle(World world, double atX, double atY, double atZ) {
        this.x = atX;
        this.z = atZ;
        this.yaw = 0.0;
        this.pitch = 0.0;
        this.roll = 0.0;
        this.vx = 0.0;
        this.vy = 0.0;
        this.vz = 0.0;
        double lo = atY - this.grid.sy - 4.0;
        double hi = atY + this.grid.sy + 4.0;
        for (int i = 0; i < 40; i++) {
            this.y = (lo + hi) * 0.5;
            double lift = buoyancy(world, null);
            if (lift > this.grid.totalMass * G) {
                lo = this.y;
            } else {
                hi = this.y;
            }
        }
        this.y = (lo + hi) * 0.5;
        if (Double.isNaN(this.afloat) || this.afloat <= 0.0) {
            this.y = atY;
        }
    }

    /**
     * The sea's lift on it now (newtons-like: blocks of water x G), every column's at its point; their torques about its centre of
     * mass (world axes) into {@code torque} (3), if given.
     */
    double buoyancy(World world, double[] torque) {
        ShipGrid g = this.grid;
        double[] up = new double[3];
        turn(0.0, 1.0, 0.0, up);
        double upY = Math.max(0.2, up[1]);
        double[] p = new double[3];
        double[] mid = new double[1];
        double total = 0.0;
        if (torque != null) {
            torque[0] = 0.0;
            torque[1] = 0.0;
            torque[2] = 0.0;
        }
        for (int c = 0; c < g.columnX.length; c++) {
            double lx = g.columnX[c] + 0.5;
            double lz = g.columnZ[c] + 0.5;
            // the column's line in the world: its point at the centre of mass's height, and its up
            toWorld(lx, g.comY, lz, p);
            double sea = world.water(p[0], p[1], p[2]);
            if (Double.isNaN(sea)) {
                continue;
            }
            sea += swell(p[0], p[2], this.time);
            double w = g.comY + (sea - p[1]) / upY;
            if (w <= g.columnLow[c]) {
                continue;
            }
            double v = g.displaced(c, w, mid);
            if (v <= 0.0) {
                continue;
            }
            double f = v * G;
            total += f;
            if (torque != null) {
                double[] at = new double[3];
                toWorld(lx, mid[0], lz, at);
                double rx = at[0] - this.x;
                double ry = at[1] - this.y;
                double rz = at[2] - this.z;
                // r x (0, f, 0)
                torque[0] += -rz * f;
                torque[2] += rx * f;
                torque[1] += 0.0 * ry;
            }
        }
        this.afloat = total / (g.totalMass * G);
        return total;
    }

    // ------------------------------------------------------------------------------------------------------------------ a step

    /** One step of {@code dt} seconds. */
    public void step(World world, double dt) {
        ShipGrid g = this.grid;
        double m = g.totalMass;
        double[] torque = new double[3];
        double lift = buoyancy(world, torque);
        double wet = Math.min(1.0, this.afloat);
        // ---- heave: the sea's lift against its weight, the water's drag on it
        double heaveMass = m * (1.0 + ADDED_MASS * wet);
        double ay = (lift - m * G) / heaveMass;
        this.vy += ay * dt;
        this.vy *= Math.exp(-HEAVE_DRAG * wet * dt);
        // ---- rocking: the lift's torque about its own axes (pitch about its +X, roll about its +Z)
        double[] local = new double[3];
        unturn(torque[0], torque[1], torque[2], local);
        double rockMass = 1.0 + ADDED_MASS * wet;
        this.pitchRate += local[0] / (g.inertiaPitch * rockMass) * dt;
        this.rollRate += local[2] / (g.inertiaRoll * rockMass) * dt;
        double rockDrag = Math.exp(-ROCK_DRAG * Math.max(0.3, wet) * dt);
        this.pitchRate *= rockDrag;
        this.rollRate *= rockDrag;
        // ---- way: the helm's thrust along the bow, the keel's grip across it, the rudder
        double bx = this.bowX * Math.cos(this.yaw) + this.bowZ * Math.sin(this.yaw);
        double bz = -this.bowX * Math.sin(this.yaw) + this.bowZ * Math.cos(this.yaw);
        double ahead = this.vx * bx + this.vz * bz;
        double across = this.vx * -bz + this.vz * bx;
        double top = topSpeed();
        double aAhead;
        double aAcross = -across * KEEL * wet;
        if (this.anchored) {
            aAhead = -ahead * 3.0;
            aAcross = -across * 3.0;
        } else if (Math.abs(this.throttle) > 1.0E-3) {
            aAhead = (drive(bx, bz) * top - ahead) * ACCELERATE * wet;
        } else {
            aAhead = -ahead * COAST * wet;
        }
        ahead += aAhead * dt;
        across += aAcross * dt;
        this.vx = bx * ahead - bz * across;
        this.vz = bz * ahead + bx * across;
        double turnTop = turnRate() * (TURN_STILL + (1.0 - TURN_STILL) * Math.min(1.0, Math.abs(ahead) / 3.0)) * wet;
        // + rudder is starboard: clockwise seen from above, a negative yaw here (+ yaw turns +Z toward +X)
        double wantTurn = this.anchored ? 0.0 : -this.rudder * turnTop;
        this.yawRate += (wantTurn - this.yawRate) * (1.0 - Math.exp(-TURN_EASE * dt));
        // ---- moved: the land stops it (each axis on its own, so it slides along a shore instead of sticking)
        double ox = this.x;
        double oy = this.y;
        double oz = this.z;
        double oyaw = this.yaw;
        double opitch = this.pitch;
        double oroll = this.roll;
        this.aground = false;
        this.pitch = clamp(this.pitch + this.pitchRate * dt, -MOST_TILT, MOST_TILT);
        this.roll = clamp(this.roll + this.rollRate * dt, -MOST_TILT, MOST_TILT);
        if (Math.abs(this.pitch) >= MOST_TILT) {
            this.pitchRate = 0.0;
        }
        if (Math.abs(this.roll) >= MOST_TILT) {
            this.rollRate = 0.0;
        }
        if (hits(world)) {
            this.pitch = opitch;
            this.roll = oroll;
            this.pitchRate = 0.0;
            this.rollRate = 0.0;
        }
        this.impact = 0.0;
        this.contacts = 0;
        this.yaw = oyaw + this.yawRate * dt;
        if (hits(world)) {
            struck(Math.abs(this.yawRate) * 0.5 * Math.max(g.sx, g.sz));
            this.yaw = oyaw;
            this.yawRate = 0.0;
            this.aground = true;
        }
        this.y = oy + this.vy * dt;
        if (hits(world)) {
            struck(Math.max(0.0, -this.vy));
            this.y = oy;
            this.vy = Math.max(0.0, this.vy);
            this.aground = true;
        }
        this.x = ox + this.vx * dt;
        if (hits(world)) {
            struck(Math.abs(this.vx));
            this.x = ox;
            this.vx = 0.0;
            this.aground = true;
        }
        this.z = oz + this.vz * dt;
        if (hits(world)) {
            struck(Math.abs(this.vz));
            this.z = oz;
            this.vz = 0.0;
            this.aground = true;
        }
        this.time += dt;
    }

    /** 4.4.2: her drive now (the share of her top speed): her sails in the wind (Wind.drive), or her throttle alone with no wind. */
    public double drive(double bx, double bz) {
        if (Double.isNaN(this.windAngle)) {
            return this.throttle;
        }
        return Wind.drive(this.throttle, this.sailCover, this.windStrength, offWind(bx, bz));
    }

    /** The angle between where the wind blows and her bow (world, bx bz: her bow's way): 0 running before it, pi into it. */
    public double offWind(double bx, double bz) {
        double wx = Math.sin(this.windAngle);
        double wz = Math.cos(this.windAngle);
        double l = Math.sqrt(bx * bx + bz * bz);
        if (l < 1.0E-9) {
            return 0.0;
        }
        return Math.acos(Math.max(-1.0, Math.min(1.0, (bx * wx + bz * wz) / l)));
    }

    /** Her bow's way in the world now (x, z). */
    public double[] bow() {
        return new double[] {this.bowX * Math.cos(this.yaw) + this.bowZ * Math.sin(this.yaw), -this.bowX * Math.sin(this.yaw) + this.bowZ * Math.cos(this.yaw)};
    }

    /** Its top speed now (blocks a second): a small boat's, falling with its mass. */
    public double topSpeed() {
        return Math.max(LEAST_SPEED, TOP_SPEED / (1.0 + this.grid.totalMass / SPEED_MASS));
    }

    /** Its quickest turn (radians a second): a ten-block boat's, falling with the square root of its length. */
    public double turnRate() {
        double length = Math.max(Math.abs(this.bowX) > 0.5 ? this.grid.sx : this.grid.sz, 2);
        return TURN * Math.sqrt(10.0 / length);
    }

    /**
     * 4.4.4: what she struck in her last step: the speed it took off her (blocks a second: her way into the land on the axis it stopped,
     * the sweep of her turn at her ends, her fall onto the seabed), and the cells of hers that struck (grid indices, at most
     * {@link #MOST_CONTACTS}).
     */
    public double impact;
    public final int[] contact = new int[MOST_CONTACTS];
    public int contacts;
    public static final int MOST_CONTACTS = 48;
    /** The cells of hers found in the land by the last hits() (its own, copied by struck()). */
    final int[] found = new int[MOST_CONTACTS];
    int founds;

    /** A move stopped by the land at {@code speed}: it and the cells that struck kept. */
    void struck(double speed) {
        if (speed > this.impact) {
            this.impact = speed;
        }
        for (int k = 0; k < this.founds && this.contacts < MOST_CONTACTS; k++) {
            this.contact[this.contacts++] = this.found[k];
        }
    }

    /** Whether any cell of its shell lies in solid ground now (each shell cell's middle, a little in from its faces): those cells kept. */
    boolean hits(World world) {
        ShipGrid g = this.grid;
        double[] p = new double[3];
        int[] s = g.shell;
        this.founds = 0;
        for (int i = 0; i < s.length; i += 3) {
            boolean in = false;
            toWorld(s[i] + 0.5, s[i + 1] + 0.5, s[i + 2] + 0.5, p);
            if (world.solid((int) Math.floor(p[0]), (int) Math.floor(p[1]), (int) Math.floor(p[2]))) {
                in = true;
            } else if (s[i + 1] == 0 || !g.solid(s[i], s[i + 1] - 1, s[i + 2])) {
                // the bottom of a cell on the hull's underside, at its four corners (it rests on the seabed by its keel, tilted or not)
                for (int k = 0; k < 4 && !in; k++) {
                    toWorld(s[i] + ((k & 1) == 0 ? 0.1 : 0.9), s[i + 1] + 0.01, s[i + 2] + ((k & 2) == 0 ? 0.1 : 0.9), p);
                    in = world.solid((int) Math.floor(p[0]), (int) Math.floor(p[1]), (int) Math.floor(p[2]));
                }
            }
            if (in) {
                if (this.founds < MOST_CONTACTS) {
                    this.found[this.founds++] = g.index(s[i], s[i + 1], s[i + 2]);
                }
                if (this.founds >= 8) {
                    return true; // enough to know where she struck
                }
            }
        }
        return this.founds > 0;
    }

    // ------------------------------------------------------------------------------------------------------------------ two ships

    /**
     * 4.4.4: where two ships meet: the cells of {@code a}'s shell whose middles lie in {@code b}'s blocks (grid indices of a's into
     * {@code out}, at most out's length); how many.
     */
    public static int meeting(ShipPhysics a, ShipPhysics b, int[] out) {
        int n = 0;
        int[] s = a.grid.shell;
        double[] w = new double[3];
        double[] l = new double[3];
        for (int i = 0; i < s.length && n < out.length; i += 3) {
            a.toWorld(s[i] + 0.5, s[i + 1] + 0.5, s[i + 2] + 0.5, w);
            b.toLocal(w[0], w[1], w[2], l);
            if (b.grid.solid((int) Math.floor(l[0]), (int) Math.floor(l[1]), (int) Math.floor(l[2]))) {
                out[n++] = a.grid.index(s[i], s[i + 1], s[i + 2]);
            }
        }
        return n;
    }

    /**
     * 4.4.4: two ships that met pushed apart: across the line between their centres of mass (level), the speed with which they close on
     * each other turned back by their masses (a little lost: {@code bounce} 0 to 1), and each stepped apart by {@code step} blocks shared
     * by mass. Returns the speed they met at (0 if they were already parting).
     */
    public static double bump(ShipPhysics a, ShipPhysics b, double bounce, double step) {
        double nx = a.x - b.x;
        double nz = a.z - b.z;
        double l = Math.sqrt(nx * nx + nz * nz);
        if (l < 1.0E-6) {
            nx = 1.0;
            nz = 0.0;
        } else {
            nx /= l;
            nz /= l;
        }
        double ma = a.grid.totalMass;
        double mb = b.grid.totalMass;
        double closing = (a.vx - b.vx) * nx + (a.vz - b.vz) * nz;
        double met = 0.0;
        if (closing < 0.0) {
            met = -closing;
            double j = -(1.0 + bounce) * closing / (1.0 / ma + 1.0 / mb);
            a.vx += j / ma * nx;
            a.vz += j / ma * nz;
            b.vx -= j / mb * nx;
            b.vz -= j / mb * nz;
        }
        double share = mb / (ma + mb);
        a.x += nx * step * share;
        a.z += nz * step * share;
        b.x -= nx * step * (1.0 - share);
        b.z -= nz * step * (1.0 - share);
        return met;
    }

    static double clamp(double v, double lo, double hi) {
        return v < lo ? lo : v > hi ? hi : v;
    }
}
