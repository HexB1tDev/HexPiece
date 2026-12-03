package com.hexhaki.piece.lord;

/**
 * 4.2.5 (the owner: "The Lords of The Coast are stiff, they barely swim"): the way a Lord of the Coast swam, and its body laid along it.
 * Its head (the box's middle, LordRules.ANCHOR) leads; every part of the body behind it goes where the head went, as a snake's or an
 * eel's does: a point of the posed model {@code u} blocks behind the head is put where the head was {@code u} blocks back along its way,
 * turned to the way it was going there; the owner's swim wave (the posed model's sideways and up-down) rides on that line. Ahead of the
 * head (the jaws) and wherever the way is not known yet, the model goes straight on along its facing. {@code follow} blends this with
 * the model held straight (0: the whole model turned and pitched as one, as the coiled clips are drawn).
 * Pure (client/npc/LordRenderer keeps one per Lord and feeds it each tick; LordTests).
 */
public final class LordTrail {
    /** Where the way is kept (blocks between points at least), a jump this long clears it (a teleport, a chunk loaded again). */
    public static final double STEP = 0.3;
    public static final double JUMP = 16.0;
    /** The table's spacing along the body (blocks) and how far round each point its heading is taken (blocks, times the size). */
    public static final double SAMPLE = 0.5;
    public static final double SMOOTH = 1.2;
    static final int MOST = 1024;

    /** The way it swam, newest first (world). */
    private final double[] way = new double[MOST * 3];
    private int count;
    /** This frame's table: at each SAMPLE along the body behind the head, the place and its frame (sideways S, up U, ahead T). */
    private double[] place = new double[0];
    private double[] side = new double[0];
    private double[] up = new double[0];
    private double[] ahead = new double[0];
    private int samples;
    /** 4.3.2: where the table starts (blocks behind the head: under 0, ahead of it). */
    private double from;
    private double ax;
    private double ay;
    private double az;
    private final double[] f = new double[3];

    public int count() {
        return this.count;
    }

    public void clear() {
        this.count = 0;
    }

    /**
     * 4.9.2: the point {@code u} blocks back along the way from its newest (world) into {@code out}; past the way's end straight on from
     * its last stretch (or, with no way yet, from the newest point along (-fx, -fz): behind the head). False if there is no way at all.
     */
    public boolean back(double u, double fx, double fz, double[] out) {
        if (this.count == 0) {
            return false;
        }
        double left = u;
        for (int i = 1; i < this.count; i++) {
            double x0 = this.way[i * 3 - 3];
            double y0 = this.way[i * 3 - 2];
            double z0 = this.way[i * 3 - 1];
            double x1 = this.way[i * 3];
            double y1 = this.way[i * 3 + 1];
            double z1 = this.way[i * 3 + 2];
            double d = dist(x0, y0, z0, x1, y1, z1);
            if (d >= left && d > 1.0E-9) {
                double t = left / d;
                out[0] = x0 + (x1 - x0) * t;
                out[1] = y0 + (y1 - y0) * t;
                out[2] = z0 + (z1 - z0) * t;
                return true;
            }
            left -= d;
        }
        int last = this.count - 1;
        double dx;
        double dy;
        double dz;
        if (this.count >= 2) {
            dx = this.way[last * 3] - this.way[last * 3 - 3];
            dy = this.way[last * 3 + 1] - this.way[last * 3 - 2];
            dz = this.way[last * 3 + 2] - this.way[last * 3 - 1];
        } else {
            dx = -fx;
            dy = 0.0;
            dz = -fz;
        }
        double dl = Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (dl < 1.0E-9) {
            dx = -fx;
            dy = 0.0;
            dz = -fz;
            dl = Math.max(1.0E-9, Math.sqrt(dx * dx + dz * dz));
        }
        out[0] = this.way[last * 3] + dx / dl * left;
        out[1] = this.way[last * 3 + 1] + dy / dl * left;
        out[2] = this.way[last * 3 + 2] + dz / dl * left;
        return true;
    }

    /** The head was at (x, y, z) (world): kept as the newest of the way if it moved STEP from the last; the way is kept {@code keep} long. */
    public void add(double x, double y, double z, double keep) {
        if (this.count > 0) {
            double d = dist(x, y, z, this.way[0], this.way[1], this.way[2]);
            if (d < STEP) {
                return;
            }
            if (d > JUMP) {
                this.count = 0;
            }
        }
        int n = Math.min(this.count, MOST - 1);
        System.arraycopy(this.way, 0, this.way, 3, n * 3);
        this.way[0] = x;
        this.way[1] = y;
        this.way[2] = z;
        this.count = n + 1;
        // only as much as the body needs
        double length = 0.0;
        for (int i = 1; i < this.count; i++) {
            length += dist(this.way[i * 3], this.way[i * 3 + 1], this.way[i * 3 + 2], this.way[i * 3 - 3], this.way[i * 3 - 2], this.way[i * 3 - 1]);
            if (length > keep) {
                this.count = i + 1;
                break;
            }
        }
    }

    /**
     * This frame's table: the head at (hx, hy, hz) (relative to the world point (ox, oy, oz), as drawn), facing (fx, fy, fz) (made
     * unit), {@code follow} (0..1) of the way swum over the straight model, the body {@code length} blocks behind the head, its heading
     * taken over {@code smooth} blocks.
     */
    public void frame(double ox, double oy, double oz, double hx, double hy, double hz, double fx, double fy, double fz, double follow,
                      double length, double smooth) {
        frame(ox, oy, oz, hx, hy, hz, fx, fy, fz, follow, length, smooth, 0.0, 1.0, 4.0);
    }

    /**
     * As above, and 4.3.2: the head reared {@code rear} blocks up (down if under 0), the front of the body ({@code neck} blocks) bending
     * with it; the table reaching {@code ahead} blocks before the head (the jaws). Past the way's end it goes on level (with the way kept
     * only in the water, LordLook, no body stands up out of the sea: the owner's "what the fuck is this").
     */
    public void frame(double ox, double oy, double oz, double hx, double hy, double hz, double fx, double fy, double fz, double follow,
                      double length, double smooth, double rear, double neck, double ahead) {
        double fl = Math.sqrt(fx * fx + fy * fy + fz * fz);
        if (fl < 1.0E-9) {
            fx = 0.0;
            fy = 0.0;
            fz = 1.0;
            fl = 1.0;
        }
        this.f[0] = fx / fl;
        this.f[1] = fy / fl;
        this.f[2] = fz / fl;
        this.ax = hx;
        this.ay = hy;
        this.az = hz;
        this.from = -Math.max(0.0, ahead);
        double w = Math.max(0.0, Math.min(1.0, follow));
        int n = Math.max(3, (int) Math.ceil((Math.max(0.0, length) - this.from) / SAMPLE) + 2);
        if (this.place.length < n * 3) {
            this.place = new double[n * 3];
            this.side = new double[n * 3];
            this.up = new double[n * 3];
            this.ahead = new double[n * 3];
        }
        this.samples = n;
        // the way, relative, the head first: its points, the length along it to each
        int m = this.count + 1;
        double[] q = new double[m * 3];
        double[] along = new double[m];
        q[0] = hx;
        q[1] = hy;
        q[2] = hz;
        for (int i = 1; i < m; i++) {
            q[i * 3] = this.way[(i - 1) * 3] - ox;
            q[i * 3 + 1] = this.way[(i - 1) * 3 + 1] - oy;
            q[i * 3 + 2] = this.way[(i - 1) * 3 + 2] - oz;
            along[i] = along[i - 1] + dist(q[i * 3], q[i * 3 + 1], q[i * 3 + 2], q[i * 3 - 3], q[i * 3 - 2], q[i * 3 - 1]);
        }
        double[] a = new double[3];
        for (int i = 0; i < n; i++) {
            double u = this.from + i * SAMPLE;
            on(q, along, m, u, a); // (between its points the way is never higher than they are; past its end it goes on level)
            double lift = rear * rearing(u, neck);
            for (int k = 0; k < 3; k++) {
                double straight = (k == 0 ? hx : k == 1 ? hy : hz) - u * this.f[k];
                this.place[i * 3 + k] = straight + (a[k] - straight) * (u > 0.0 ? w : 1.0) + (k == 1 ? lift : 0.0);
            }
        }
        // the heading at each: along the laid way (toward the head), taken over smooth blocks
        int span = Math.max(1, (int) Math.round(Math.max(SAMPLE, smooth) / SAMPLE));
        double[] t = new double[3];
        double[] prevSide = null;
        for (int i = 0; i < n; i++) {
            int i0 = Math.max(0, i - span);
            int i1 = Math.min(n - 1, i + span);
            for (int k = 0; k < 3; k++) {
                t[k] = this.place[i0 * 3 + k] - this.place[i1 * 3 + k];
            }
            double l = Math.sqrt(t[0] * t[0] + t[1] * t[1] + t[2] * t[2]);
            if (l < 1.0E-6) {
                System.arraycopy(this.f, 0, t, 0, 3);
            } else {
                t[0] /= l;
                t[1] /= l;
                t[2] /= l;
            }
            double[] sd = new double[3];
            double[] up3 = new double[3];
            basis(t, prevSide, sd, up3);
            prevSide = sd;
            System.arraycopy(t, 0, this.ahead, i * 3, 3);
            System.arraycopy(sd, 0, this.side, i * 3, 3);
            System.arraycopy(up3, 0, this.up, i * 3, 3);
        }
    }

    /** 4.3.2: how much of the rear a point {@code u} behind the head takes: all of it at and before the head, none past the neck. */
    static double rearing(double u, double neck) {
        if (u <= 0.0) {
            return 1.0;
        }
        double t = Math.min(1.0, u / Math.max(1.0E-6, neck));
        double e = t * t * (3.0 - 2.0 * t);
        return 1.0 - e;
    }

    /** The point {@code u} blocks back along the way from the head (u under 0: straight on ahead; past its end: on along its last bit, level). */
    private void on(double[] q, double[] along, int m, double u, double[] out) {
        if (u <= 0.0 || m < 2) {
            // ahead of the head, or no way yet: straight along the facing
            out[0] = q[0] - u * this.f[0];
            out[1] = q[1] - u * this.f[1];
            out[2] = q[2] - u * this.f[2];
            return;
        }
        int i = 1;
        while (i < m - 1 && along[i] < u) {
            i++;
        }
        double seg = along[i] - along[i - 1];
        if (u > along[i]) {
            // past its end: on along the last bit of the way, level (never climbing out of the water)
            double over = u - along[i];
            double dx = seg > 1.0E-9 ? q[i * 3] - q[(i - 1) * 3] : -this.f[0];
            double dz = seg > 1.0E-9 ? q[i * 3 + 2] - q[(i - 1) * 3 + 2] : -this.f[2];
            double l = Math.sqrt(dx * dx + dz * dz);
            if (l < 1.0E-9) {
                dx = -this.f[0];
                dz = -this.f[2];
                l = Math.max(1.0E-9, Math.sqrt(dx * dx + dz * dz));
            }
            out[0] = q[i * 3] + dx / l * over;
            out[1] = q[i * 3 + 1];
            out[2] = q[i * 3 + 2] + dz / l * over;
            return;
        }
        double c = seg < 1.0E-9 ? 0.0 : (u - along[i - 1]) / seg;
        for (int k = 0; k < 3; k++) {
            out[k] = q[(i - 1) * 3 + k] + (q[i * 3 + k] - q[(i - 1) * 3 + k]) * c;
        }
    }

    /**
     * A point of the posed model in the Lord's own frame (blocks from the head; +X its left, +Y up, +Z ahead) and its normal, laid on
     * this frame's table: into {@code pos} and {@code nrm} at {@code index} (relative to the world point the table was made from).
     */
    public void bend(double lx, double ly, double lz, double nx, double ny, double nz, float[] pos, float[] nrm, int index) {
        double x = (-lz - this.from) / SAMPLE;
        int last = this.samples - 1;
        int i = (int) Math.floor(x);
        double px;
        double py;
        double pz;
        int o;
        if (i < 0 || i >= last) {
            // past the table either end: on along its end's heading
            int e = i < 0 ? 0 : last;
            double over = (x - e) * SAMPLE;
            px = this.place[e * 3] - over * this.ahead[e * 3];
            py = this.place[e * 3 + 1] - over * this.ahead[e * 3 + 1];
            pz = this.place[e * 3 + 2] - over * this.ahead[e * 3 + 2];
            o = e * 3;
        } else {
            double c = x - i;
            int a = i * 3;
            int b = a + 3;
            px = this.place[a] + (this.place[b] - this.place[a]) * c;
            py = this.place[a + 1] + (this.place[b + 1] - this.place[a + 1]) * c;
            pz = this.place[a + 2] + (this.place[b + 2] - this.place[a + 2]) * c;
            o = c < 0.5 ? a : b; // the nearer sample's frame (SAMPLE apart: the turn between two is small)
        }
        double[] s = this.side;
        double[] up3 = this.up;
        double[] t = this.ahead;
        pos[index * 3] = (float) (px + lx * s[o] + ly * up3[o]);
        pos[index * 3 + 1] = (float) (py + lx * s[o + 1] + ly * up3[o + 1]);
        pos[index * 3 + 2] = (float) (pz + lx * s[o + 2] + ly * up3[o + 2]);
        if (nrm != null) {
            nrm[index * 3] = (float) (nx * s[o] + ny * up3[o] + nz * t[o]);
            nrm[index * 3 + 1] = (float) (nx * s[o + 1] + ny * up3[o + 1] + nz * t[o + 1]);
            nrm[index * 3 + 2] = (float) (nx * s[o + 2] + ny * up3[o + 2] + nz * t[o + 2]);
        }
    }

    /**
     * The frame round heading {@code t} (unit): sideways (+X when t is +Z: up x t) and up (t x side); straight up or down, the last
     * sideways kept ({@code before}, or +X).
     */
    static void basis(double[] t, double[] before, double[] side, double[] up) {
        double sx = t[2];
        double sz = -t[0];
        double l = Math.sqrt(sx * sx + sz * sz);
        if (l < 1.0E-4) {
            if (before != null) {
                side[0] = before[0];
                side[1] = before[1];
                side[2] = before[2];
            } else {
                side[0] = 1.0;
                side[1] = 0.0;
                side[2] = 0.0;
            }
        } else {
            side[0] = sx / l;
            side[1] = 0.0;
            side[2] = sz / l;
        }
        up[0] = t[1] * side[2] - t[2] * side[1];
        up[1] = t[2] * side[0] - t[0] * side[2];
        up[2] = t[0] * side[1] - t[1] * side[0];
        double ul = Math.sqrt(up[0] * up[0] + up[1] * up[1] + up[2] * up[2]);
        if (ul > 1.0E-9) {
            up[0] /= ul;
            up[1] /= ul;
            up[2] /= ul;
        }
    }

    static double dist(double x0, double y0, double z0, double x1, double y1, double z1) {
        double dx = x0 - x1;
        double dy = y0 - y1;
        double dz = z0 - z1;
        return Math.sqrt(dx * dx + dy * dy + dz * dz);
    }
}
