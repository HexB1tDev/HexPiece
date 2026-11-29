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
    private double ax;
    private double ay;
    private double az;
    private final double[] f = new double[3];
    private final double[] fs = new double[3];
    private final double[] fu = new double[3];

    public int count() {
        return this.count;
    }

    public void clear() {
        this.count = 0;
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
        basis(this.f, null, this.fs, this.fu);
        this.ax = hx;
        this.ay = hy;
        this.az = hz;
        double w = Math.max(0.0, Math.min(1.0, follow));
        int n = Math.max(2, (int) Math.ceil(Math.max(0.0, length) / SAMPLE) + 2);
        if (this.place.length < n * 3) {
            this.place = new double[n * 3];
            this.side = new double[n * 3];
            this.up = new double[n * 3];
            this.ahead = new double[n * 3];
        }
        this.samples = n;
        // the way, relative, the head first: its points and the length along it to each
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
        double h = Math.max(SAMPLE, smooth);
        double[] a = new double[3];
        double[] b = new double[3];
        double[] t = new double[3];
        double[] prevSide = null;
        for (int i = 0; i < n; i++) {
            double u = i * SAMPLE;
            on(q, along, m, u, a);
            // straight on: the head's facing; along the way: where the head was
            for (int k = 0; k < 3; k++) {
                double straight = (k == 0 ? hx : k == 1 ? hy : hz) - u * this.f[k];
                this.place[i * 3 + k] = straight + (a[k] - straight) * w;
            }
            on(q, along, m, u - h, a);
            on(q, along, m, u + h, b);
            double tl = dist(a[0], a[1], a[2], b[0], b[1], b[2]);
            for (int k = 0; k < 3; k++) {
                double wayT = tl < 1.0E-6 ? this.f[k] : (a[k] - b[k]) / tl;
                t[k] = this.f[k] + (wayT - this.f[k]) * w;
            }
            double l = Math.sqrt(t[0] * t[0] + t[1] * t[1] + t[2] * t[2]);
            if (l < 1.0E-6) {
                System.arraycopy(this.f, 0, t, 0, 3);
            } else {
                t[0] /= l;
                t[1] /= l;
                t[2] /= l;
            }
            double[] s = new double[3];
            double[] up3 = new double[3];
            basis(t, prevSide, s, up3);
            prevSide = s;
            System.arraycopy(t, 0, this.ahead, i * 3, 3);
            System.arraycopy(s, 0, this.side, i * 3, 3);
            System.arraycopy(up3, 0, this.up, i * 3, 3);
        }
    }

    /** The point {@code u} blocks back along the way from the head (u under 0: straight on ahead; past its end: on along its last bit). */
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
        if (u > along[i] && seg > 1.0E-9) {
            // past its end: on along the last bit of the way
            double over = (u - along[i]) / seg;
            for (int k = 0; k < 3; k++) {
                out[k] = q[i * 3 + k] + (q[i * 3 + k] - q[(i - 1) * 3 + k]) * over;
            }
            return;
        }
        if (u > along[i]) {
            out[0] = q[i * 3] - (u - along[i]) * this.f[0];
            out[1] = q[i * 3 + 1] - (u - along[i]) * this.f[1];
            out[2] = q[i * 3 + 2] - (u - along[i]) * this.f[2];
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
        double u = -lz;
        double px;
        double py;
        double pz;
        double[] s;
        double[] up3;
        double[] t;
        int o = 0;
        if (u <= 0.0) {
            px = this.ax - u * this.f[0];
            py = this.ay - u * this.f[1];
            pz = this.az - u * this.f[2];
            s = this.fs;
            up3 = this.fu;
            t = this.f;
        } else {
            double x = u / SAMPLE;
            int i = (int) x;
            if (i >= this.samples - 1) {
                // past the table: on along its last heading
                int last = this.samples - 1;
                double over = u - last * SAMPLE;
                px = this.place[last * 3] - over * this.ahead[last * 3];
                py = this.place[last * 3 + 1] - over * this.ahead[last * 3 + 1];
                pz = this.place[last * 3 + 2] - over * this.ahead[last * 3 + 2];
                s = this.side;
                up3 = this.up;
                t = this.ahead;
                o = last * 3;
            } else {
                double c = x - i;
                int a = i * 3;
                int b = a + 3;
                px = this.place[a] + (this.place[b] - this.place[a]) * c;
                py = this.place[a + 1] + (this.place[b + 1] - this.place[a + 1]) * c;
                pz = this.place[a + 2] + (this.place[b + 2] - this.place[a + 2]) * c;
                // the nearer sample's frame (SAMPLE apart: the turn between two is small)
                o = c < 0.5 ? a : b;
                s = this.side;
                up3 = this.up;
                t = this.ahead;
            }
        }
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
