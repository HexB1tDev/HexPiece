package com.hexhaki.piece.ship;

/**
 * 4.3.8: someone walking aboard a ship, in the ship's own frame (ship/ShipGrid's cells: axis-aligned, so its blocks are plain boxes
 * and walking on them is exact: no rotated polygons, no seams to catch on, nothing for a turning deck to slide out from under). Pure
 * (no Minecraft API): the client moves its own player with it (client/ship), the server checks it, the tests run it.
 *
 * <p>Vanilla's own walking, number for number (LivingEntity.travel, 1.20.1): each tick the input (x0.98, made unit) times the speed
 * (0.1 on the ground, x1.3 sprinting, 0.02 in the air) is added along the heading (the input as the game's Input gives it: already
 * x0.3 while sneaking, so it is not slowed again here); the move is made against the boxes
 * (up and down first, then the longer of the two across), stepping up 0.6 onto a block's top from the ground; then gravity (-0.08,
 * x0.98) and the friction (x0.546 on the ground, x0.91 in the air). A jump is 0.42 up (+0.2 ahead sprinting). Sneaking on the ground it
 * never walks off an edge. Units: blocks and ticks, the ship's frame.
 */
public final class ShipRider {
    /** Its feet's middle (ship-local cell units) and its velocity (blocks a tick, ship-local). */
    public double x;
    public double y;
    public double z;
    public double vx;
    public double vy;
    public double vz;
    public boolean onGround;
    public boolean horizontal;
    /** Its box: width and height (a player's). */
    public double width = 0.6;
    public double height = 1.8;

    public static final double STEP = 0.6;
    public static final double JUMP = 0.42;
    public static final double GRAVITY = 0.08;

    public ShipRider(double x, double y, double z) {
        this.x = x;
        this.y = y;
        this.z = z;
    }

    /**
     * One tick: {@code forward} and {@code strafe} (-1 to 1: W/S, A/D as Minecraft's Input has them, x0.3 sneaking: + strafe is to the
     * left), its {@code heading}
     * in the ship's frame (radians, Minecraft's sense: 0 looks along +Z, + turns toward -X), jumping, sneaking, sprinting.
     */
    public void step(ShipGrid g, double forward, double strafe, double heading, boolean jump, boolean sneak, boolean sprint) {
        // the input as Minecraft's Input hands it over: already slowed (x0.3) while sneaking (4.3.8: it was slowed a second time here)
        double f = forward * 0.98;
        double s = strafe * 0.98;
        double len = f * f + s * s;
        if (len > 1.0) {
            len = Math.sqrt(len);
            f /= len;
            s /= len;
        }
        double speed = this.onGround ? 0.1 : 0.02;
        if (sprint && !sneak) {
            speed *= 1.3;
        }
        double sin = Math.sin(heading);
        double cos = Math.cos(heading);
        this.vx += (s * cos - f * sin) * speed;
        this.vz += (f * cos + s * sin) * speed;
        if (jump && this.onGround) {
            this.vy = JUMP;
            if (sprint && f > 0.0) {
                this.vx += -sin * 0.2;
                this.vz += cos * 0.2;
            }
        }
        double mx = this.vx;
        double my = this.vy;
        double mz = this.vz;
        if (sneak && this.onGround) {
            // never off an edge: each way taken back while it would leave the feet over nothing (vanilla's backOff, 0.05 a try)
            while (mx != 0.0 && !supported(g, mx, 0.0)) {
                mx = Math.abs(mx) < 0.05 ? 0.0 : mx - Math.signum(mx) * 0.05;
            }
            while (mz != 0.0 && !supported(g, 0.0, mz)) {
                mz = Math.abs(mz) < 0.05 ? 0.0 : mz - Math.signum(mz) * 0.05;
            }
            while (mx != 0.0 && mz != 0.0 && !supported(g, mx, mz)) {
                mx = Math.abs(mx) < 0.05 ? 0.0 : mx - Math.signum(mx) * 0.05;
                mz = Math.abs(mz) < 0.05 ? 0.0 : mz - Math.signum(mz) * 0.05;
            }
        }
        double[] moved = collide(g, this.x, this.y, this.z, mx, my, mz);
        // step up onto a block's top: from the ground, when blocked across
        boolean blocked = moved[0] != mx || moved[2] != mz;
        if (blocked && (this.onGround || my < 0.0 && moved[1] != my)) {
            double[] up = collide(g, this.x, this.y, this.z, mx, STEP, mz);
            double[] down = collide(g, this.x + up[0], this.y + up[1], this.z + up[2], 0.0, -(up[1]) + Math.min(0.0, my), 0.0);
            double sx = up[0];
            double sz = up[2];
            double sy = up[1] + down[1];
            if (sx * sx + sz * sz > moved[0] * moved[0] + moved[2] * moved[2] + 1.0E-7) {
                moved = new double[] {sx, sy, sz};
            }
        }
        this.horizontal = moved[0] != mx || moved[2] != mz;
        boolean hitBelow = my < 0.0 && moved[1] > my + 1.0E-9;
        boolean hitAbove = my > 0.0 && moved[1] < my - 1.0E-9;
        this.x += moved[0];
        this.y += moved[1];
        this.z += moved[2];
        this.onGround = hitBelow || (my <= 0.0 && resting(g));
        if (moved[0] != mx) {
            this.vx = 0.0;
        }
        if (moved[2] != mz) {
            this.vz = 0.0;
        }
        if (hitBelow || hitAbove) {
            this.vy = 0.0;
        }
        // gravity and friction (after the move, as vanilla)
        this.vy = (this.vy - GRAVITY) * 0.98;
        double friction = this.onGround ? 0.546 : 0.91;
        this.vx *= friction;
        this.vz *= friction;
        if (this.onGround && this.vy < 0.0) {
            this.vy = -GRAVITY * 0.98;
        }
    }

    /** Whether it stands on something now (a box just under its feet). */
    public boolean resting(ShipGrid g) {
        double[] d = collide(g, this.x, this.y, this.z, 0.0, -0.01, 0.0);
        return d[1] > -0.01 + 1.0E-9;
    }

    /** Whether its feet would still be over something after moving by (dx, dz) (within a step below). */
    boolean supported(ShipGrid g, double dx, double dz) {
        double[] d = collide(g, this.x + dx, this.y, this.z + dz, 0.0, -STEP, 0.0);
        return d[1] > -STEP + 1.0E-9;
    }

    /**
     * Whether it has gone overboard: off the ship's box by more than a block across, or more than two blocks under its keel (it fell
     * past the hull into the sea).
     */
    public boolean overboard(ShipGrid g) {
        double h = this.width * 0.5;
        return this.x + h < -1.0 || this.z + h < -1.0 || this.x - h > g.sx + 1.0 || this.z - h > g.sz + 1.0 || this.y < -2.0;
    }

    /**
     * The move (dx, dy, dz) of its box from feet (px, py, pz), as far as the ship's blocks let it: up and down first, then the longer
     * of the two across, then the other (vanilla's order).
     */
    public double[] collide(ShipGrid g, double px, double py, double pz, double dx, double dy, double dz) {
        double h = this.width * 0.5;
        double[] box = {px - h, py, pz - h, px + h, py + this.height, pz + h};
        java.util.List<double[]> near = boxes(g, box, dx, dy, dz);
        dy = clip(near, box, 1, dy);
        box[1] += dy;
        box[4] += dy;
        if (Math.abs(dx) >= Math.abs(dz)) {
            dx = clip(near, box, 0, dx);
            box[0] += dx;
            box[3] += dx;
            dz = clip(near, box, 2, dz);
        } else {
            dz = clip(near, box, 2, dz);
            box[2] += dz;
            box[5] += dz;
            dx = clip(near, box, 0, dx);
        }
        return new double[] {dx, dy, dz};
    }

    /** The ship's block boxes (ship-local) near a box swept by (dx, dy, dz). */
    static java.util.List<double[]> boxes(ShipGrid g, double[] box, double dx, double dy, double dz) {
        java.util.List<double[]> out = new java.util.ArrayList<>();
        int x0 = (int) Math.floor(Math.min(box[0], box[0] + dx)) - 1;
        int y0 = (int) Math.floor(Math.min(box[1], box[1] + dy)) - 1;
        int z0 = (int) Math.floor(Math.min(box[2], box[2] + dz)) - 1;
        int x1 = (int) Math.floor(Math.max(box[3], box[3] + dx)) + 1;
        int y1 = (int) Math.floor(Math.max(box[4], box[4] + dy)) + 1;
        int z1 = (int) Math.floor(Math.max(box[5], box[5] + dz)) + 1;
        for (int y = Math.max(0, y0); y <= Math.min(g.sy - 1, y1); y++) {
            for (int z = Math.max(0, z0); z <= Math.min(g.sz - 1, z1); z++) {
                for (int x = Math.max(0, x0); x <= Math.min(g.sx - 1, x1); x++) {
                    int p = g.cells[g.index(x, y, z)];
                    if (p == 0 || g.boxes[p] == null) {
                        continue;
                    }
                    float[] b = g.boxes[p];
                    for (int k = 0; k + 5 < b.length; k += 6) {
                        out.add(new double[] {x + b[k], y + b[k + 1], z + b[k + 2], x + b[k + 3], y + b[k + 4], z + b[k + 5]});
                    }
                }
            }
        }
        return out;
    }

    /** How far a box may move along one axis (0 x, 1 y, 2 z) by d without entering any of the boxes. */
    static double clip(java.util.List<double[]> near, double[] box, int axis, double d) {
        if (d == 0.0) {
            return 0.0;
        }
        int a = axis;
        int b = (axis + 1) % 3;
        int c = (axis + 2) % 3;
        for (double[] o : near) {
            // overlapping on the other two axes (strictly)
            if (o[b + 3] <= box[b] + 1.0E-7 || o[b] >= box[b + 3] - 1.0E-7 || o[c + 3] <= box[c] + 1.0E-7 || o[c] >= box[c + 3] - 1.0E-7) {
                continue;
            }
            if (d > 0.0 && o[a] >= box[a + 3] - 1.0E-7) {
                d = Math.min(d, o[a] - box[a + 3]);
            } else if (d < 0.0 && o[a + 3] <= box[a] + 1.0E-7) {
                d = Math.max(d, o[a + 3] - box[a]);
            }
        }
        return d;
    }
}
