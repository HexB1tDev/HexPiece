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
package com.hexhaki.piece.bajrang;

/**
 * The Bajrang Gun's fist as one solid shape: a distance field of a clenched right hand, meshed once into quads (surface nets) in the
 * fist's own frame and drawn from that mesh at any size. Pure, previewable (tools/preview/BajrangShots).
 * <p>Its parts melt into each other where flesh meets (the back of the hand over its four long bones, the palm, the wrist, the thumb's
 * ball) and stay creased where the fingers press against each other: the four knuckles stand out along the front edge of the back of
 * the hand, the first bones of the fingers fold straight down into the flat face a punch lands with, their middle bones turn back under
 * the hand and the tips curl into the palm; the middle finger reaches furthest, the little finger is set back, lower and thinner; the
 * thumb wraps across the front under the first two fingers.
 * <p>The frame: {@code a} along the knuckles' way, {@code b} toward the back of the hand, {@code c} toward the thumb's side; lengths
 * are times the fist's radius.
 */
public final class BajrangHand {
    private BajrangHand() {
    }

    /** The front of the fist (the face a punch lands with) and the wrist's end, along the knuckles' way. */
    public static final double FRONT = 0.8;
    public static final double WRIST = -1.12;
    /** The wrist's radius where the arm comes into it (the wrist's end is rounded off; the arm flares into it). */
    public static final double WRIST_RADIUS = 0.42;

    /** A meshed fist: each vertex's place and outward way (a, b, c), the quads' four vertices each. */
    public static final class Mesh {
        public final double[] points;
        public final double[] normals;
        /** Four vertex indices a quad, counter-clockwise seen from outside in the (a, b, c) frame. */
        public final int[] quads;

        Mesh(double[] points, double[] normals, int[] quads) {
            this.points = points;
            this.normals = normals;
            this.quads = quads;
        }

        private byte[] sides;

        /**
         * Which side of the hand each face is on, as a box round it would have it: 0 the little finger's side, 1 the back, 2 the thumb's
         * side, 3 the palm, 4 the knuckles' front.
         */
        public synchronized byte[] sides() {
            if (this.sides == null) {
                byte[] out = new byte[this.faces()];
                for (int q = 0; q < out.length; q++) {
                    double a = 0.0;
                    double b = 0.0;
                    double c = 0.0;
                    for (int k = 0; k < 4; k++) {
                        int v = this.quads[q * 4 + k] * 3;
                        a += this.normals[v];
                        b += this.normals[v + 1];
                        c += this.normals[v + 2];
                    }
                    if (a > Math.abs(b) && a > Math.abs(c)) {
                        out[q] = 4;
                    } else if (Math.abs(b) > Math.abs(c)) {
                        out[q] = (byte) (b > 0.0 ? 1 : 3);
                    } else {
                        out[q] = (byte) (c > 0.0 ? 2 : 0);
                    }
                }
                this.sides = out;
            }
            return this.sides;
        }

        public int vertices() {
            return this.points.length / 3;
        }

        public int faces() {
            return this.quads.length / 4;
        }
    }

    /** The grid's step for the near (fine) and the far mesh. */
    static final double FINE_STEP = 0.045;
    static final double COARSE_STEP = 0.075;
    static final double SMALL_STEP = 0.115;
    private static volatile Mesh fine;
    private static volatile Mesh coarse;
    private static volatile Mesh small;
    private static final Object FINE_LOCK = new Object();
    private static final Object COARSE_LOCK = new Object();
    private static volatile boolean warming;

    /** Builds both meshes once on a background thread (about half a second), so the move never waits for them. */
    public static synchronized void warm() {
        if (warming) {
            return;
        }
        warming = true;
        Thread thread = new Thread(() -> {
            small();
            coarse();
            fine();
        }, "HexPiece Bajrang fist");
        thread.setDaemon(true);
        thread.setPriority(Thread.MIN_PRIORITY);
        thread.start();
    }

    /** The near (fine) or the far mesh; a near one still being built in the background: the far one meanwhile. */
    public static Mesh mesh(boolean near) {
        if (!near) {
            return coarse();
        }
        Mesh m = fine;
        if (m != null) {
            return m;
        }
        return warming ? coarse() : fine();
    }

    /** A third mesh with fewer faces still, for many fists at once (the Gatling) and fists far away. */
    public static synchronized Mesh small() {
        Mesh m = small;
        if (m == null) {
            m = build(SMALL_STEP);
            small = m;
        }
        return m;
    }

    static Mesh coarse() {
        Mesh m = coarse;
        if (m == null) {
            synchronized (COARSE_LOCK) {
                m = coarse;
                if (m == null) {
                    m = build(COARSE_STEP);
                    coarse = m;
                }
            }
        }
        return m;
    }

    static Mesh fine() {
        Mesh m = fine;
        if (m == null) {
            synchronized (FINE_LOCK) {
                m = fine;
                if (m == null) {
                    m = build(FINE_STEP);
                    fine = m;
                }
            }
        }
        return m;
    }

    // ------------------------------------------------------------------------------------------------------ the shape

    /** The four fingers, index (on the thumb's side) to little: across, how far forward, how far down, how thick, how long. */
    static final double[] ACROSS = {0.56, 0.19, -0.18, -0.53};
    static final double[] OUT = {-0.02, 0.03, 0.0, -0.08};
    static final double[] DOWN = {0.0, 0.0, -0.02, -0.07};
    static final double[] THICK = {1.0, 1.04, 0.98, 0.86};
    static final double[] LONG = {0.94, 1.0, 0.96, 0.84};

    /** The distance from (a, b, c) to the fist's skin: negative inside. */
    public static double distance(double a, double b, double c) {
        // the back of the hand: its four long bones fanning from the wrist to the knuckles, melted into one gently ridged dome
        double hand = Double.MAX_VALUE;
        for (int k = 0; k < 4; k++) {
            double s = ACROSS[k];
            double bone = cone(a, b, c, -0.7, 0.12, s * 0.62, 0.3 + OUT[k], 0.27 + DOWN[k], s * 0.98, 0.2, 0.17 * THICK[k]);
            hand = smin(hand, bone, 0.24);
        }
        // the palm under it, full and soft, its pad on the little finger's side, and the wrist behind
        hand = smin(hand, ellipsoid(a, b, c, -0.2, -0.13, 0.02, 0.66, 0.34, 0.66), 0.2);
        hand = smin(hand, ellipsoid(a, b, c, -0.22, -0.24, -0.4, 0.58, 0.28, 0.3), 0.2);
        hand = smin(hand, wrist(a, b, c), 0.3);
        // the thumb's ball, swelling out of the palm on its side, and the thumb's long bone out of it
        hand = smin(hand, ellipsoid(a, b, c, -0.32, -0.27, 0.5, 0.5, 0.3, 0.3), 0.2);
        hand = smin(hand, cone(a, b, c, -0.45, -0.22, 0.62, 0.04, -0.4, 0.8, 0.25, 0.2), 0.16);
        // the web between the thumb and the index finger, bunched up as the fist closes
        hand = smin(hand, ellipsoid(a, b, c, -0.02, -0.1, 0.66, 0.36, 0.26, 0.17), 0.15);
        // the four fingers: each melted along its own joints, pressed against the next with a shallow crease between
        double fingers = Double.MAX_VALUE;
        for (int k = 0; k < 4; k++) {
            fingers = smin(fingers, finger(a, b, c, k), 0.06);
        }
        double fist = smin(hand, fingers, 0.11);
        // the thumb: its first bone forward round the index finger's side, its last across the front under the first two fingers
        double thumb = cone(a, b, c, 0.04, -0.4, 0.8, 0.47, -0.5, 0.68, 0.19, 0.165);
        thumb = smin(thumb, cone(a, b, c, 0.47, -0.5, 0.68, 0.56, -0.47, 0.16, 0.16, 0.13), 0.06);
        return smin(fist, thumb, 0.05);
    }

    /** One finger: the knuckle, the first bone folded down into the fist's front, the middle bone turned back under, the tip curled in. */
    static double finger(double a, double b, double c, int k) {
        double s = ACROSS[k];
        double f = OUT[k];
        double t = THICK[k];
        // the joint between the first and the middle bone: lower the longer the finger
        double top = 0.31 + DOWN[k];
        double joint = top - 0.6 * LONG[k];
        double knuckle = sphere(a, b, c, 0.42 + f, 0.32 + DOWN[k], s, 0.2 * t);
        // the first bone: its back the flattish face of the punch, its sides squared where it presses on the next finger, its ends round
        double first = bar(a, b, c, 0.55 + f, top - 0.04, s, 0.57 + f, joint + 0.08, s, 0.185 * t, 0.2 * t);
        double middle = cone(a, b, c, 0.53 + f, joint - 0.04, s, 0.14 + f * 0.5, joint - 0.17, s * 0.97, 0.19 * t, 0.165 * t);
        double tip = cone(a, b, c, 0.14 + f * 0.5, joint - 0.17, s * 0.97, 0.22, joint + 0.08, s * 0.95, 0.15 * t, 0.13 * t);
        double d = smin(knuckle, first, 0.1);
        d = smin(d, middle, 0.09);
        return smin(d, tip, 0.06);
    }

    /** The wrist: a little wider than it is thick, rounded off where the arm comes into it. */
    static double wrist(double a, double b, double c) {
        return cone(a, b * 1.2, c / 1.06, -0.5, 0.0, 0.03, WRIST, -0.02, 0.0, 0.55, WRIST_RADIUS * 1.2) / 1.2;
    }

    static double smin(double d1, double d2, double k) {
        double h = Math.max(k - Math.abs(d1 - d2), 0.0) / k;
        return Math.min(d1, d2) - h * h * k * 0.25;
    }

    static double sphere(double a, double b, double c, double x, double y, double z, double r) {
        double dx = a - x;
        double dy = b - y;
        double dz = c - z;
        return Math.sqrt(dx * dx + dy * dy + dz * dz) - r;
    }

    /** A rounded cone from (x1, y1, z1), radius r1, to (x2, y2, z2), radius r2 (close enough to a distance for the blends). */
    static double cone(double a, double b, double c, double x1, double y1, double z1, double x2, double y2, double z2, double r1,
                       double r2) {
        double bx = x2 - x1;
        double by = y2 - y1;
        double bz = z2 - z1;
        double px = a - x1;
        double py = b - y1;
        double pz = c - z1;
        double h = Math.max(0.0, Math.min(1.0, (px * bx + py * by + pz * bz) / (bx * bx + by * by + bz * bz)));
        double dx = px - bx * h;
        double dy = py - by * h;
        double dz = pz - bz * h;
        return Math.sqrt(dx * dx + dy * dy + dz * dz) - (r1 + (r2 - r1) * h);
    }

    /** An ellipsoid's distance, closely estimated. */
    static double ellipsoid(double a, double b, double c, double x, double y, double z, double ra, double rb, double rc) {
        double px = (a - x) / ra;
        double py = (b - y) / rb;
        double pz = (c - z) / rc;
        double k0 = Math.sqrt(px * px + py * py + pz * pz);
        double qx = px / ra;
        double qy = py / rb;
        double qz = pz / rc;
        double k1 = Math.sqrt(qx * qx + qy * qy + qz * qz);
        return k1 < 1.0E-12 ? -Math.min(ra, Math.min(rb, rc)) : k0 * (k0 - 1.0) / k1;
    }

    /**
     * A bone with square sides and rounded edges from (x1, y1, z1) to (x2, y2, z2): {@code depth} its half thickness square to the
     * bone and across the fist's {@code c}, {@code width} its half width along {@code c}, {@code round} its edges' radius.
     */
    static double flat(double a, double b, double c, double x1, double y1, double z1, double x2, double y2, double z2, double depth,
                       double width, double round) {
        double tx = x2 - x1;
        double ty = y2 - y1;
        double tz = z2 - z1;
        double len = Math.sqrt(tx * tx + ty * ty + tz * tz);
        tx /= len;
        ty /= len;
        tz /= len;
        // the width's way: the fist's c made square to the bone; the depth's way square to both
        double wx = -tz * tx;
        double wy = -tz * ty;
        double wz = 1.0 - tz * tz;
        double wl = Math.sqrt(wx * wx + wy * wy + wz * wz);
        if (wl < 1.0E-6) {
            wx = 1.0;
            wy = 0.0;
            wz = 0.0;
            wl = 1.0;
        }
        wx /= wl;
        wy /= wl;
        wz /= wl;
        double nx = ty * wz - tz * wy;
        double ny = tz * wx - tx * wz;
        double nz = tx * wy - ty * wx;
        double px = a - (x1 + x2) * 0.5;
        double py = b - (y1 + y2) * 0.5;
        double pz = c - (z1 + z2) * 0.5;
        double qa = Math.abs(px * tx + py * ty + pz * tz) - (len * 0.5 + Math.min(depth, width) - round);
        double qb = Math.abs(px * nx + py * ny + pz * nz) - (depth - round);
        double qc = Math.abs(px * wx + py * wy + pz * wz) - (width - round);
        double ox = Math.max(qa, 0.0);
        double oy = Math.max(qb, 0.0);
        double oz = Math.max(qc, 0.0);
        return Math.sqrt(ox * ox + oy * oy + oz * oz) + Math.min(Math.max(qa, Math.max(qb, qc)), 0.0) - round;
    }

    /**
     * A bone from (x1, y1, z1) to (x2, y2, z2) whose section is a rounded square ({@code depth} its half thickness square to the bone and
     * to the fist's {@code c}, {@code width} its half width along {@code c}), its ends rounded the same way. The field is not a true
     * distance, but its zero is the skin and its gradient there the skin's way, which is all the mesh needs.
     */
    static double bar(double a, double b, double c, double x1, double y1, double z1, double x2, double y2, double z2, double depth,
                      double width) {
        double tx = x2 - x1;
        double ty = y2 - y1;
        double tz = z2 - z1;
        double len = Math.sqrt(tx * tx + ty * ty + tz * tz);
        tx /= len;
        ty /= len;
        tz /= len;
        double wx = -tz * tx;
        double wy = -tz * ty;
        double wz = 1.0 - tz * tz;
        double wl = Math.sqrt(wx * wx + wy * wy + wz * wz);
        wx /= wl;
        wy /= wl;
        wz /= wl;
        double nx = ty * wz - tz * wy;
        double ny = tz * wx - tx * wz;
        double nz = tx * wy - ty * wx;
        double px = a - x1;
        double py = b - y1;
        double pz = c - z1;
        double along = px * tx + py * ty + pz * tz;
        double over = along - Math.max(0.0, Math.min(len, along));
        double u = Math.abs(px * nx + py * ny + pz * nz) / depth;
        double v = Math.abs(px * wx + py * wy + pz * wz) / width;
        double e = Math.abs(over) / depth;
        double k = Math.pow(Math.pow(u, 3.0) + Math.pow(v, 3.0) + Math.pow(e, 3.0), 1.0 / 3.0);
        return (k - 1.0) * Math.min(depth, width);
    }

    /** The outward way at (a, b, c): the field's gradient, unit long, into {@code out}. */
    static void normal(double a, double b, double c, double[] out) {
        double e = 0.004;
        double x = distance(a + e, b, c) - distance(a - e, b, c);
        double y = distance(a, b + e, c) - distance(a, b - e, c);
        double z = distance(a, b, c + e) - distance(a, b, c - e);
        double l = Math.sqrt(x * x + y * y + z * z);
        if (l < 1.0E-12) {
            out[0] = 1.0;
            out[1] = 0.0;
            out[2] = 0.0;
            return;
        }
        out[0] = x / l;
        out[1] = y / l;
        out[2] = z / l;
    }

    // ------------------------------------------------------------------------------------------------------ the mesh

    /** The box the fist fits in (a, b, c from, then to). */
    static final double[] BOX = {WRIST - WRIST_RADIUS - 0.1, -0.9, -0.85, FRONT + 0.15, 0.72, 1.12};

    /**
     * Surface nets over a grid {@code step} wide: a vertex in every cell the skin passes through, pulled onto the skin, and a quad round
     * every grid edge the skin crosses.
     */
    static Mesh build(double step) {
        int nx = (int) Math.ceil((BOX[3] - BOX[0]) / step) + 1;
        int ny = (int) Math.ceil((BOX[4] - BOX[1]) / step) + 1;
        int nz = (int) Math.ceil((BOX[5] - BOX[2]) / step) + 1;
        double[] field = new double[nx * ny * nz];
        for (int i = 0; i < nx; i++) {
            for (int j = 0; j < ny; j++) {
                for (int k = 0; k < nz; k++) {
                    field[(i * ny + j) * nz + k] = distance(BOX[0] + i * step, BOX[1] + j * step, BOX[2] + k * step);
                }
            }
        }
        int[] index = new int[(nx - 1) * (ny - 1) * (nz - 1)];
        java.util.Arrays.fill(index, -1);
        double[] points = new double[3 * 4096];
        double[] normals = new double[3 * 4096];
        int count = 0;
        double[] n = new double[3];
        for (int i = 0; i < nx - 1; i++) {
            for (int j = 0; j < ny - 1; j++) {
                for (int k = 0; k < nz - 1; k++) {
                    // where the skin crosses the cell's twelve edges, averaged
                    double sa = 0.0;
                    double sb = 0.0;
                    double sc = 0.0;
                    int crossings = 0;
                    for (int e = 0; e < 12; e++) {
                        int[] p = EDGES[e];
                        double d0 = field[((i + p[0]) * ny + j + p[1]) * nz + k + p[2]];
                        double d1 = field[((i + p[3]) * ny + j + p[4]) * nz + k + p[5]];
                        if ((d0 < 0.0) == (d1 < 0.0)) {
                            continue;
                        }
                        double t = d0 / (d0 - d1);
                        sa += p[0] + (p[3] - p[0]) * t;
                        sb += p[1] + (p[4] - p[1]) * t;
                        sc += p[2] + (p[5] - p[2]) * t;
                        crossings++;
                    }
                    if (crossings == 0) {
                        continue;
                    }
                    double va = BOX[0] + (i + sa / crossings) * step;
                    double vb = BOX[1] + (j + sb / crossings) * step;
                    double vc = BOX[2] + (k + sc / crossings) * step;
                    // pulled onto the skin along its way, kept near its cell
                    for (int pull = 0; pull < 3; pull++) {
                        double d = distance(va, vb, vc);
                        normal(va, vb, vc, n);
                        va -= n[0] * d;
                        vb -= n[1] * d;
                        vc -= n[2] * d;
                    }
                    va = clamp(va, BOX[0] + (i - 0.5) * step, BOX[0] + (i + 1.5) * step);
                    vb = clamp(vb, BOX[1] + (j - 0.5) * step, BOX[1] + (j + 1.5) * step);
                    vc = clamp(vc, BOX[2] + (k - 0.5) * step, BOX[2] + (k + 1.5) * step);
                    normal(va, vb, vc, n);
                    if (count * 3 == points.length) {
                        points = java.util.Arrays.copyOf(points, points.length * 2);
                        normals = java.util.Arrays.copyOf(normals, normals.length * 2);
                    }
                    points[count * 3] = va;
                    points[count * 3 + 1] = vb;
                    points[count * 3 + 2] = vc;
                    normals[count * 3] = n[0];
                    normals[count * 3 + 1] = n[1];
                    normals[count * 3 + 2] = n[2];
                    index[(i * (ny - 1) + j) * (nz - 1) + k] = count++;
                }
            }
        }
        int[] quads = new int[4 * 4096];
        int faces = 0;
        for (int i = 0; i < nx; i++) {
            for (int j = 0; j < ny; j++) {
                for (int k = 0; k < nz; k++) {
                    boolean inside = field[(i * ny + j) * nz + k] < 0.0;
                    for (int axis = 0; axis < 3; axis++) {
                        int i2 = i + (axis == 0 ? 1 : 0);
                        int j2 = j + (axis == 1 ? 1 : 0);
                        int k2 = k + (axis == 2 ? 1 : 0);
                        if (i2 >= nx || j2 >= ny || k2 >= nz) {
                            continue;
                        }
                        if (inside == field[(i2 * ny + j2) * nz + k2] < 0.0) {
                            continue;
                        }
                        // the four cells round this edge, in turn round the axis
                        int[] around = new int[4];
                        boolean whole = true;
                        for (int q = 0; q < 4; q++) {
                            int du = q == 1 || q == 2 ? 0 : -1;
                            int dv = q >= 2 ? 0 : -1;
                            int ci = i;
                            int cj = j;
                            int ck = k;
                            if (axis == 0) {
                                cj += du;
                                ck += dv;
                            } else if (axis == 1) {
                                ck += du;
                                ci += dv;
                            } else {
                                ci += du;
                                cj += dv;
                            }
                            if (ci < 0 || cj < 0 || ck < 0 || ci >= nx - 1 || cj >= ny - 1 || ck >= nz - 1) {
                                whole = false;
                                break;
                            }
                            around[q] = index[(ci * (ny - 1) + cj) * (nz - 1) + ck];
                            if (around[q] < 0) {
                                whole = false;
                                break;
                            }
                        }
                        if (!whole) {
                            continue;
                        }
                        if (faces * 4 == quads.length) {
                            quads = java.util.Arrays.copyOf(quads, quads.length * 2);
                        }
                        // counter-clockwise from outside: the inside end of the edge is behind the quad
                        if (inside) {
                            quads[faces * 4] = around[0];
                            quads[faces * 4 + 1] = around[1];
                            quads[faces * 4 + 2] = around[2];
                            quads[faces * 4 + 3] = around[3];
                        } else {
                            quads[faces * 4] = around[0];
                            quads[faces * 4 + 1] = around[3];
                            quads[faces * 4 + 2] = around[2];
                            quads[faces * 4 + 3] = around[1];
                        }
                        faces++;
                    }
                }
            }
        }
        return new Mesh(java.util.Arrays.copyOf(points, count * 3), java.util.Arrays.copyOf(normals, count * 3),
            java.util.Arrays.copyOf(quads, faces * 4));
    }

    /** A cell's twelve edges, each from one corner (a, b, c offsets) to another. */
    static final int[][] EDGES = {
        {0, 0, 0, 1, 0, 0}, {0, 1, 0, 1, 1, 0}, {0, 0, 1, 1, 0, 1}, {0, 1, 1, 1, 1, 1},
        {0, 0, 0, 0, 1, 0}, {1, 0, 0, 1, 1, 0}, {0, 0, 1, 0, 1, 1}, {1, 0, 1, 1, 1, 1},
        {0, 0, 0, 0, 0, 1}, {1, 0, 0, 1, 0, 1}, {0, 1, 0, 0, 1, 1}, {1, 1, 0, 1, 1, 1}};

    static double clamp(double v, double lo, double hi) {
        return Math.max(lo, Math.min(hi, v));
    }
}
