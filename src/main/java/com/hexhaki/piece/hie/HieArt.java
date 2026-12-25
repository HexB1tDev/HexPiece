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
package com.hexhaki.piece.hie;

import com.hexhaki.piece.dragon.FireMesh;

/**
 * The Hie Hie no Mi's crystal: the ice that holds. Bodies frozen solid, the Ice Ball's prison and the frost creeping over whoever the cold
 * has touched are cut crystal, with hard flat faces in the bands of {@link #ICE}, white edge lines and a highlight here and there; it
 * cracks before its end and shatters into shards. Everything that strikes, erupts or flies is hie/GlacierArt's, made of the same crystal.
 *
 * <p>Pure: every point relative to the eye (at the origin, as the game's level pass and tools/preview/FxPreview both have it), every quad
 * into a {@link FireMesh.Sink}; alpha blended, depth tested, never additive; no allocation per frame.
 */
public final class HieArt {
    private HieArt() {
    }

    /** The crystal's white edge, the cold glow round it. */
    public static final int RIM = 0xFFFFFF;
    public static final int GLOW = 0xA8E8FF;

    /** How fast Ice Age's freeze runs over the ground (blocks a tick): the server freezes the real ground at it, the clients draw its front at it. */
    public static final double SHEET_SPEED = 1.5;

    /** The light (unit): from above, a little from the left and the front. */
    static final double LX = -0.38;
    static final double LY = 0.82;
    static final double LZ = 0.43;

    static double clamp(double v) {
        return v < 0.0 ? 0.0 : v > 1.0 ? 1.0 : v;
    }

    static double ease(double t) {
        double u = clamp(t);
        return 1.0 - (1.0 - u) * (1.0 - u);
    }

    /** Overshooting a little, then settling (ice snapping into shape). */
    static double snap(double t) {
        double u = clamp(t) - 1.0;
        return 1.0 + u * u * (2.7 * u + 1.7);
    }

    // ------------------------------------------------------------------------------------------------------ the ball

    /** A unit icosahedron divided once: 42 corners, 80 faces. */
    static final double[] BALL_DIRS;
    static final int[] BALL_FACES;

    static {
        double t = (1.0 + Math.sqrt(5.0)) / 2.0;
        double[][] v = {{-1, t, 0}, {1, t, 0}, {-1, -t, 0}, {1, -t, 0}, {0, -1, t}, {0, 1, t}, {0, -1, -t}, {0, 1, -t}, {t, 0, -1},
            {t, 0, 1}, {-t, 0, -1}, {-t, 0, 1}};
        int[] f = {0, 11, 5, 0, 5, 1, 0, 1, 7, 0, 7, 10, 0, 10, 11, 1, 5, 9, 5, 11, 4, 11, 10, 2, 10, 7, 6, 7, 1, 8, 3, 9, 4, 3, 4, 2, 3, 2,
            6, 3, 6, 8, 3, 8, 9, 4, 9, 5, 2, 4, 11, 6, 2, 10, 8, 6, 7, 9, 8, 1};
        java.util.List<double[]> verts = new java.util.ArrayList<>();
        for (double[] p : v) {
            double l = Math.sqrt(p[0] * p[0] + p[1] * p[1] + p[2] * p[2]);
            verts.add(new double[] {p[0] / l, p[1] / l, p[2] / l});
        }
        java.util.Map<Long, Integer> mid = new java.util.HashMap<>();
        int[] faces = new int[f.length * 4];
        for (int i = 0; i < f.length; i += 3) {
            int ab = middle(verts, mid, f[i], f[i + 1]);
            int bc = middle(verts, mid, f[i + 1], f[i + 2]);
            int ca = middle(verts, mid, f[i + 2], f[i]);
            System.arraycopy(new int[] {f[i], ab, ca, f[i + 1], bc, ab, f[i + 2], ca, bc, ab, bc, ca}, 0, faces, i * 4, 12);
        }
        double[] dirs = new double[verts.size() * 3];
        for (int i = 0; i < verts.size(); i++) {
            System.arraycopy(verts.get(i), 0, dirs, i * 3, 3);
        }
        BALL_DIRS = dirs;
        BALL_FACES = faces;
    }

    static int middle(java.util.List<double[]> verts, java.util.Map<Long, Integer> mid, int a, int b) {
        long key = Math.min(a, b) * 100000L + Math.max(a, b);
        Integer known = mid.get(key);
        if (known != null) {
            return known;
        }
        double[] p = verts.get(a);
        double[] q = verts.get(b);
        double x = p[0] + q[0];
        double y = p[1] + q[1];
        double z = p[2] + q[2];
        double l = Math.sqrt(x * x + y * y + z * z);
        verts.add(new double[] {x / l, y / l, z / l});
        mid.put(key, verts.size() - 1);
        return verts.size() - 1;
    }

    static final double[] LP = new double[42 * 3];

    // ------------------------------------------------------------------------------------------------------ mist

    /** A puff of white frost mist: soft balls of white, clear at their edge (never a hard outline). */
    public static void mist(FireMesh.Sink sink, double x, double y, double z, double r, double alpha, double time, int seed) {
        double drift = time * 0.01;
        FireMesh.shell(sink, x, y, z, r, 0xF4FAFF, alpha * 0.55, 0.0);
        FireMesh.shell(sink, x + r * (0.35 + drift) * (FireMesh.rand(seed, 7) - 0.5), y + r * 0.2, z + r * 0.4 * (FireMesh.rand(seed, 8) - 0.5), r * 0.7,
            0xFFFFFF, alpha * 0.5, 0.0);
    }

    // ------------------------------------------------------------------------------------------------------ Partisan's fan

    /** A partisan's length (blocks). */
    public static final double SPEAR_LENGTH = 3.0;

    /**
     * Where Partisan's {@code k}th spear (0 to 7) hangs in the air round its user (a fan of them over the shoulders and out to
     * both sides): {right, up, back} from the feet in the user's own turned frame (right: the user's right, back: behind).
     */
    public static double[] slot(int k) {
        int side = k % 2 == 0 ? 1 : -1;
        int rank = k / 2;
        return new double[] {side * (0.9 + 0.55 * rank), 2.2 + 0.45 * (rank % 2) + 0.25 * rank, 0.35 + 0.15 * rank};
    }

    // ------------------------------------------------------------------------------------------------------ the crystal

    /**
     * Drawn cheaply (client/hie/HieFx sets it past the nearest few frozen, frosted or shattering bodies, so a crowd frozen by Ice Age stays
     * in the phone's budget): no mist, and fewer of the little crystals and shards.
     */
    public static boolean lite;

    /** The crystal by shade: deep blue, blue, cyan-blue, cyan, pale cyan, ice white, frost white, white. */
    public static final int[] ICE = {0x14507F, 0x2475AE, 0x3D9DD6, 0x67C2EE, 0x9BDDF8, 0xCBEFFD, 0xEEFBFF, 0xFFFFFF};

    /** A crystal face's colour: flat, by how much it looks up into the light, stepped into {@link #ICE}'s bands; now and then white. */
    static int facet(double nx, double ny, double nz, int seed, int face, double alpha) {
        double nl = Math.sqrt(nx * nx + ny * ny + nz * nz);
        double lit = nl < 1.0E-9 ? 0.0 : (nx * LX + ny * LY + nz * LZ) / nl;
        double value = 0.52 + 0.36 * lit + 0.16 * (FireMesh.rand(seed, 50 + face) - 0.5);
        int band = (int) Math.round(value * 6.0);
        band = band < 1 ? 1 : band > 6 ? 6 : band;
        if (FireMesh.rand(seed, 90 + face) > 0.88) {
            band = 7;
        }
        return FireMesh.argb(alpha, ICE[band]);
    }

    /** A line from A to B {@code width} wide, turned to face the eye (at the origin): a crystal's edge, a crack in it. */
    static void line(FireMesh.Sink sink, double ax, double ay, double az, double bx, double by, double bz, double width, int ca, int cb) {
        double dx = bx - ax;
        double dy = by - ay;
        double dz = bz - az;
        double mx = (ax + bx) * 0.5;
        double my = (ay + by) * 0.5;
        double mz = (az + bz) * 0.5;
        double wx = dy * mz - dz * my;
        double wy = dz * mx - dx * mz;
        double wz = dx * my - dy * mx;
        double wl = Math.sqrt(wx * wx + wy * wy + wz * wz);
        if (wl < 1.0E-9) {
            return;
        }
        double h = width * 0.5 / wl;
        wx *= h;
        wy *= h;
        wz *= h;
        FireMesh.quad(sink, ax - wx, ay - wy, az - wz, ca, ax + wx, ay + wy, az + wz, ca, bx + wx, by + wy, bz + wz, cb, bx - wx, by - wy, bz - wz, cb);
    }

    static double edgeWidth(double radius, double x, double y, double z) {
        return Math.max(radius * 0.07, Math.sqrt(x * x + y * y + z * z) * 0.0016);
    }

    static final double[] R0 = new double[8 * 3];
    static final double[] R1 = new double[8 * 3];
    static final double[] FOOT = new double[3];
    static final double[] TIP = new double[3];
    static final double[] KB = new double[6];

    /**
     * A cut crystal: from its foot ({@code x}, {@code y}, {@code z}) along ({@code ux}, {@code uy}, {@code uz}) (unit), {@code length} long,
     * {@code radius} round ({@code flat} its second axis's share), {@code sides} faces round (3 to 8), the last {@code tip} of it cut to a
     * point, the first {@code back} pointed back too (0: a flat foot); white lines along its edges when {@code edges}.
     */
    public static void crystal(FireMesh.Sink sink, double x, double y, double z, double ux, double uy, double uz, double length, double radius,
                               double flat, int sides, double tip, double back, double alpha, boolean edges, int seed) {
        if (alpha < 0.004 || length < 0.02 || radius < 0.004) {
            return;
        }
        int n = Math.max(3, Math.min(8, sides));
        FireMesh.basis(ux, uy, uz, KB);
        double t0 = back * length;
        double t1 = Math.max(t0, (1.0 - tip) * length);
        double turn = FireMesh.rand(seed, 1) * 6.283;
        for (int k = 0; k < n; k++) {
            double a = turn + k * 6.283185307 / n + (FireMesh.rand(seed, 10 + k) - 0.5) * 0.5;
            double ca = Math.cos(a);
            double sa = Math.sin(a) * flat;
            double r0 = radius * (0.9 + 0.2 * FireMesh.rand(seed, 20 + k));
            double r1 = radius * (0.78 + 0.18 * FireMesh.rand(seed, 30 + k));
            double ox = KB[0] * ca + KB[3] * sa;
            double oy = KB[1] * ca + KB[4] * sa;
            double oz = KB[2] * ca + KB[5] * sa;
            R0[k * 3] = x + ux * t0 + ox * r0;
            R0[k * 3 + 1] = y + uy * t0 + oy * r0;
            R0[k * 3 + 2] = z + uz * t0 + oz * r0;
            R1[k * 3] = x + ux * t1 + ox * r1;
            R1[k * 3 + 1] = y + uy * t1 + oy * r1;
            R1[k * 3 + 2] = z + uz * t1 + oz * r1;
        }
        double lean = radius * 0.25 * (FireMesh.rand(seed, 2) - 0.5);
        TIP[0] = x + ux * length + KB[0] * lean;
        TIP[1] = y + uy * length + KB[1] * lean;
        TIP[2] = z + uz * length + KB[2] * lean;
        FOOT[0] = x;
        FOOT[1] = y;
        FOOT[2] = z;
        double cx = x + ux * length * 0.5;
        double cy = y + uy * length * 0.5;
        double cz = z + uz * length * 0.5;
        for (int k = 0; k < n; k++) {
            int j = (k + 1) % n;
            if (t1 > t0 + 1.0E-6) {
                face4(sink, R0, k, R0, j, R1, j, R1, k, cx, cy, cz, seed, k, alpha);
            }
            face3(sink, R1, k, R1, j, TIP, 0, cx, cy, cz, seed, 20 + k, alpha);
            if (back > 0.0) {
                face3(sink, R0, j, R0, k, FOOT, 0, cx, cy, cz, seed, 40 + k, alpha);
            } else if (k > 0 && k < n - 1) {
                face3(sink, R0, 0, R0, j, R0, k, cx, cy, cz, seed, 60 + k, alpha);
            }
        }
        if (!edges) {
            return;
        }
        double w = edgeWidth(radius, x, y, z);
        int bright = FireMesh.argb(alpha * 0.95, RIM);
        int dim = FireMesh.argb(alpha * 0.55, RIM);
        for (int k = 0; k < n; k++) {
            line(sink, R1[k * 3], R1[k * 3 + 1], R1[k * 3 + 2], TIP[0], TIP[1], TIP[2], w, bright, bright);
            if (t1 > t0 + 1.0E-6) {
                line(sink, R0[k * 3], R0[k * 3 + 1], R0[k * 3 + 2], R1[k * 3], R1[k * 3 + 1], R1[k * 3 + 2], w, dim, bright);
            }
            if (back > 0.0) {
                line(sink, FOOT[0], FOOT[1], FOOT[2], R0[k * 3], R0[k * 3 + 1], R0[k * 3 + 2], w * 0.8, dim, dim);
            }
        }
    }

    static void face4(FireMesh.Sink sink, double[] pa, int a, double[] pb, int b, double[] pc, int c, double[] pd, int d, double cx, double cy,
                      double cz, int seed, int index, double alpha) {
        double ax = pa[a * 3];
        double ay = pa[a * 3 + 1];
        double az = pa[a * 3 + 2];
        double e1x = pb[b * 3] - ax;
        double e1y = pb[b * 3 + 1] - ay;
        double e1z = pb[b * 3 + 2] - az;
        double e2x = pd[d * 3] - ax;
        double e2y = pd[d * 3 + 1] - ay;
        double e2z = pd[d * 3 + 2] - az;
        double nx = e1y * e2z - e1z * e2y;
        double ny = e1z * e2x - e1x * e2z;
        double nz = e1x * e2y - e1y * e2x;
        if (nx * (ax - cx) + ny * (ay - cy) + nz * (az - cz) < 0.0) {
            nx = -nx;
            ny = -ny;
            nz = -nz;
        }
        int col = facet(nx, ny, nz, seed, index, alpha);
        FireMesh.quad(sink, ax, ay, az, col, pb[b * 3], pb[b * 3 + 1], pb[b * 3 + 2], col, pc[c * 3], pc[c * 3 + 1], pc[c * 3 + 2], col,
            pd[d * 3], pd[d * 3 + 1], pd[d * 3 + 2], col);
    }

    static void face3(FireMesh.Sink sink, double[] pa, int a, double[] pb, int b, double[] pc, int c, double cx, double cy, double cz, int seed,
                      int index, double alpha) {
        double ax = pa[a * 3];
        double ay = pa[a * 3 + 1];
        double az = pa[a * 3 + 2];
        double e1x = pb[b * 3] - ax;
        double e1y = pb[b * 3 + 1] - ay;
        double e1z = pb[b * 3 + 2] - az;
        double e2x = pc[c * 3] - ax;
        double e2y = pc[c * 3 + 1] - ay;
        double e2z = pc[c * 3 + 2] - az;
        double nx = e1y * e2z - e1z * e2y;
        double ny = e1z * e2x - e1x * e2z;
        double nz = e1x * e2y - e1y * e2x;
        if (nx * (ax - cx) + ny * (ay - cy) + nz * (az - cz) < 0.0) {
            nx = -nx;
            ny = -ny;
            nz = -nz;
        }
        int col = facet(nx, ny, nz, seed, index, alpha);
        FireMesh.quad(sink, ax, ay, az, col, pb[b * 3], pb[b * 3 + 1], pb[b * 3 + 2], col, pc[c * 3], pc[c * 3 + 1], pc[c * 3 + 2], col,
            pc[c * 3], pc[c * 3 + 1], pc[c * 3 + 2], col);
    }

    /** A little jagged white line: a crack running over ice ({@code steps} jags of {@code step}), {@code grown} 0 to 1 of it shown. */
    static void crackLine(FireMesh.Sink sink, double x, double y, double z, double dx, double dy, double dz, double step, int steps, double grown,
                          double width, double alpha, int seed) {
        double px = x;
        double py = y;
        double pz = z;
        int c = FireMesh.argb(alpha, RIM);
        int shown = (int) Math.ceil(steps * clamp(grown));
        for (int k = 0; k < shown; k++) {
            double jx = dx + (FireMesh.rand(seed, 200 + k * 3) - 0.5) * 0.9;
            double jy = dy + (FireMesh.rand(seed, 201 + k * 3) - 0.5) * 0.9;
            double jz = dz + (FireMesh.rand(seed, 202 + k * 3) - 0.5) * 0.9;
            double jl = Math.sqrt(jx * jx + jy * jy + jz * jz);
            double s = step / Math.max(1.0E-6, jl);
            double qx = px + jx * s;
            double qy = py + jy * s;
            double qz = pz + jz * s;
            line(sink, px, py, pz, qx, qy, qz, width, c, c);
            px = qx;
            py = qy;
            pz = qz;
        }
    }

    /** How long before its end a frozen crystal cracks (ticks). */
    public static final double CRACK_TIME = 24.0;

    /**
     * A body frozen solid in crystal its feet at ({@code x},
     * {@code y}, {@code z}), {@code half} its half width, {@code height} tall, {@code age} of {@code life} ticks: the crystal runs up the body
     * in a few ticks and snaps into shape, see-through enough to show who is inside, a second great crystal grown into it, crystals out of
     * its foot and shoulders, frost mist rolling off its foot; in its last {@link #CRACK_TIME} ticks white cracks run over it.
     */
    public static void block(FireMesh.Sink sink, double x, double y, double z, double half, double height, double age, double life, int seed) {
        if (age < 0.0 || age > life + 1.0) {
            return;
        }
        double grow = snap(age / 5.0);
        double up = clamp(age / 4.0);
        double r = half * 1.45 + 0.22;
        double tall = (height + 0.45) * (0.25 + 0.75 * up);
        double fade = clamp((life + 1.0 - age) / 2.0);
        crystal(sink, x, y - 0.12, z, 0, 1, 0, tall, r * grow, 1.0, 6, 0.24, 0.0, 0.52 * fade, true, seed);
        if (lite) {
            for (int k = 0; k < 3; k++) {
                double a = 6.283 * (k + FireMesh.rand(seed, 300 + k) * 0.6) / 3.0;
                double ox = Math.cos(a);
                double oz = Math.sin(a);
                crystal(sink, x + ox * r * 0.75, y - 0.1, z + oz * r * 0.75, ox * 0.55, 0.83, oz * 0.55, height * 0.4 * grow * up, r * 0.24, 1.0, 5, 0.4,
                    0.0, 0.85 * fade, true, seed + 7 + k);
            }
            blockCracks(sink, x, y, z, r, height, age, life, fade, seed);
            return;
        }
        double la = 6.283 * FireMesh.rand(seed, 290);
        double lx = Math.cos(la) * 0.32;
        double lz = Math.sin(la) * 0.32;
        double ll = Math.sqrt(lx * lx + 1.0 + lz * lz);
        crystal(sink, x + Math.cos(la) * r * 0.35, y - 0.12, z + Math.sin(la) * r * 0.35, lx / ll, 1.0 / ll, lz / ll, tall * 0.82, r * 0.72 * grow,
            1.0, 5, 0.3, 0.0, 0.5 * fade, true, seed + 3);
        for (int k = 0; k < 7; k++) {
            double a = 6.283 * (k + FireMesh.rand(seed, 300 + k) * 0.6) / 7.0;
            double tiltOut = 0.45 + 0.6 * FireMesh.rand(seed, 310 + k);
            double ox = Math.cos(a);
            double oz = Math.sin(a);
            double ul = Math.sqrt(1.0 + tiltOut * tiltOut);
            double len = (0.45 + 0.6 * FireMesh.rand(seed, 320 + k)) * height * 0.55 * grow * up;
            crystal(sink, x + ox * r * 0.75, y - 0.1, z + oz * r * 0.75, ox * tiltOut / ul, 1.0 / ul, oz * tiltOut / ul, len,
                r * (0.16 + 0.12 * FireMesh.rand(seed, 330 + k)), 1.0, 5, 0.4, 0.0, 0.85 * fade, true, seed + 7 + k);
        }
        for (int k = 0; k < 3; k++) {
            double a = 6.283 * (k + 0.3 + FireMesh.rand(seed, 340 + k) * 0.4) / 3.0;
            double ox = Math.cos(a);
            double oz = Math.sin(a);
            double len = (0.35 + 0.35 * FireMesh.rand(seed, 350 + k)) * height * 0.4 * grow * clamp((age - 2.0) / 3.0);
            crystal(sink, x + ox * r * 0.7, y + height * 0.62, z + oz * r * 0.7, ox * 0.75, 0.66, oz * 0.75, len, r * 0.14, 1.0, 5, 0.45, 0.0,
                0.85 * fade, true, seed + 20 + k);
        }
        for (int k = 0; k < 2; k++) {
            double a = 6.283 * FireMesh.rand(seed, 360 + k) + age * 0.02;
            double rr = r * (1.1 + 0.25 * k);
            mist(sink, x + Math.cos(a) * rr, y + 0.2, z + Math.sin(a) * rr, 0.4 + 0.1 * k + 0.003 * age, 0.3 * fade * clamp(age / 3.0), age, seed + 40 + k);
        }
        blockCracks(sink, x, y, z, r, height, age, life, fade, seed);
    }

    /** The white cracks running over a frozen body's crystal ({@code r} round) in its last {@link #CRACK_TIME} ticks. */
    static void blockCracks(FireMesh.Sink sink, double x, double y, double z, double r, double height, double age, double life, double fade, int seed) {
        double cracking = clamp((age - (life - CRACK_TIME)) / CRACK_TIME);
        if (cracking > 0.0) {
            double w = edgeWidth(r * 0.2, x, y + height * 0.5, z);
            for (int k = 0; k < 6; k++) {
                double a = 6.283 * FireMesh.rand(seed, 400 + k);
                double h = height * (0.2 + 0.6 * FireMesh.rand(seed, 410 + k));
                double grown = clamp(cracking * 1.6 - k * 0.1);
                crackLine(sink, x + Math.cos(a) * r * 1.02, y + h, z + Math.sin(a) * r * 1.02, -Math.sin(a) * (FireMesh.rand(seed, 420 + k) < 0.5 ? 1 : -1),
                    0.6 - 1.2 * FireMesh.rand(seed, 430 + k), Math.cos(a), r * 0.35, 6, grown, w, 0.95 * fade, seed + 50 + k);
            }
        }
    }

    /** How long a crystal's shattering lasts (ticks). */
    public static final double CRYSTAL_SHATTER_LIFE = 32.0;

    /**
     * A crystal shattering at ({@code x}, {@code y}, {@code z}) (a body's middle; {@code size} across): a white flash and a cold glow, crystal
     * shards spinning out on arcs and falling, a ring of frost racing out, mist billowing.
     */
    public static void crystalShatter(FireMesh.Sink sink, double x, double y, double z, double size, double age, int seed) {
        if (age < 0.0 || age > CRYSTAL_SHATTER_LIFE) {
            return;
        }
        double u = age / CRYSTAL_SHATTER_LIFE;
        if (age < 5.0) {
            double f = 1.0 - age / 5.0;
            FireMesh.shell(sink, x, y, z, size * (0.6 + 0.6 * age / 5.0), RIM, 0.65 * f, 0.0);
            FireMesh.shell(sink, x, y, z, size * (1.1 + 1.2 * age / 5.0), GLOW, 0.3 * f, 0.0);
            FireMesh.ring(sink, x, y, z, 0, 1, 0, size * (0.5 + 1.4 * age / 5.0), size * 0.3, size * 0.1, RIM, 0.7 * f);
        }
        int count = lite ? 8 : size > 1.5 ? 24 : 18;
        double fade = 1.0 - clamp((age - CRYSTAL_SHATTER_LIFE * 0.6) / (CRYSTAL_SHATTER_LIFE * 0.4));
        for (int k = 0; k < count; k++) {
            double a = 6.283 * FireMesh.rand(seed, 500 + k);
            double up = 0.1 + 0.9 * FireMesh.rand(seed, 510 + k);
            double speed = size * (0.12 + 0.2 * FireMesh.rand(seed, 520 + k));
            double vx = Math.cos(a) * speed;
            double vz = Math.sin(a) * speed;
            double vy = up * speed * 1.4;
            double px = x + vx * age + (FireMesh.rand(seed, 525 + k) - 0.5) * size * 0.5;
            double py = y + vy * age - 0.032 * age * age + (FireMesh.rand(seed, 526 + k) - 0.5) * size * 0.8;
            double pz = z + vz * age + (FireMesh.rand(seed, 527 + k) - 0.5) * size * 0.5;
            double spin = age * (0.25 + 0.3 * FireMesh.rand(seed, 530 + k));
            double dx = Math.cos(spin + a);
            double dy = Math.sin(spin * 1.3);
            double dz = Math.sin(spin + a);
            double dl = Math.sqrt(dx * dx + dy * dy + dz * dz);
            double len = size * (0.18 + 0.28 * FireMesh.rand(seed, 540 + k));
            crystal(sink, px - dx / dl * len * 0.5, py - dy / dl * len * 0.5, pz - dz / dl * len * 0.5, dx / dl, dy / dl, dz / dl, len, len * 0.3,
                0.7, 4, 0.4, 0.3, 0.95 * fade, k % 2 == 0, seed + 60 + k);
        }
        FireMesh.ring(sink, x, y - size * 0.45, z, 0, 1, 0, size * (0.5 + 2.2 * ease(u * 2.0)), 0.25 + size * 0.25, size * 0.12, RIM,
            0.55 * (1.0 - clamp(u * 2.0)));
        for (int k = 0; k < (lite ? 0 : 4); k++) {
            double a = 6.283 * (k + FireMesh.rand(seed, 560 + k)) / 4.0;
            double out = size * (0.3 + 1.0 * ease(u * 1.5));
            mist(sink, x + Math.cos(a) * out, y - size * 0.2 + 0.4 * u, z + Math.sin(a) * out, size * (0.35 + 0.4 * u), 0.42 * (1.0 - u), age,
                seed + 80 + k);
        }
    }

    /**
     * The frost a cold blow leaves, creeping further with each until the body is frozen solid: crystal crusting over the body (feet at {@code x}, {@code y}, {@code z}, {@code half} its half width, {@code height}
     * tall), {@code frost} 0 to 1 how far it has spread (its count of crystals and how high they reach), a cold blue cast over the body
     * deepening with it, a little mist; {@code age} for the mist and its shimmer.
     */
    public static void frost(FireMesh.Sink sink, double x, double y, double z, double half, double height, double frost, double age, int seed) {
        double f = clamp(frost);
        if (f <= 0.0) {
            return;
        }
        double r = half + 0.06;
        // the body turning blue, then seen through a thin skin of ice
        double cast = Math.min(height + 0.06, height * (0.45 + 0.6 * f));
        skin(sink, x, y - 0.02, z, cast, r * 1.08, 0.22 + 0.2 * f);
        crystal(sink, x, y - 0.02, z, 0, 1, 0, height * (0.45 + 0.6 * f), r * 1.15, 1.0, 8, 0.1, 0.0, 0.12 + 0.16 * f, false, seed);
        int count = (int) Math.round((4 + 14 * f) * (lite ? 0.5 : 1.0));
        for (int k = 0; k < count; k++) {
            double a = 6.283 * FireMesh.rand(seed, 700 + k);
            double h = height * FireMesh.rand(seed, 710 + k) * (0.35 + 0.65 * f);
            double ox = Math.cos(a);
            double oz = Math.sin(a);
            double outward = 0.4 + 0.5 * FireMesh.rand(seed, 720 + k);
            double ul = Math.sqrt(1.0 + outward * outward);
            double len = (0.14 + 0.22 * FireMesh.rand(seed, 730 + k)) * (0.6 + 0.6 * f);
            crystal(sink, x + ox * r * 0.95, y + h, z + oz * r * 0.95, ox * outward / ul, 1.0 / ul, oz * outward / ul, len, len * 0.32, 1.0, 4, 0.45,
                0.0, 0.85, true, seed + 100 + k);
        }
        if (!lite) {
            mist(sink, x, y + 0.2, z, r + 0.3, 0.12 + 0.15 * f, age, seed + 140);
        }
    }

    /** A cold blue skin: an upright eight-sided column from ({@code x}, {@code y}, {@code z}), {@code height} tall, {@code radius} round. */
    static void skin(FireMesh.Sink sink, double x, double y, double z, double height, double radius, double alpha) {
        int n = 8;
        int top = FireMesh.argb(alpha * 0.8, ICE[3]);
        for (int k = 0; k < n; k++) {
            double a0 = (k + 0.5) * 6.283185307 / n;
            double a1 = (k + 1.5) * 6.283185307 / n;
            double c0 = Math.cos(a0) * radius;
            double s0 = Math.sin(a0) * radius;
            double c1 = Math.cos(a1) * radius;
            double s1 = Math.sin(a1) * radius;
            double lit = (Math.cos((k + 1.0) * 6.283185307 / n) * LX + Math.sin((k + 1.0) * 6.283185307 / n) * LZ) * 0.5 + 0.5;
            int foot = FireMesh.argb(alpha, ICE[1 + (int) Math.round(lit * 1.4)]);
            int head = FireMesh.argb(alpha * 0.85, ICE[2 + (int) Math.round(lit * 1.6)]);
            FireMesh.quad(sink, x + c0, y, z + s0, foot, x + c1, y, z + s1, foot, x + c1, y + height, z + s1, head, x + c0, y + height, z + s0, head);
            if (k > 0 && k < n - 1) {
                double a2 = 0.5 * 6.283185307 / n;
                FireMesh.quad(sink, x + Math.cos(a2) * radius, y + height, z + Math.sin(a2) * radius, top, x + c0, y + height, z + s0, top, x + c1,
                    y + height, z + s1, top, x + c1, y + height, z + s1, top);
            }
        }
    }

    /**
     * The frost from the arm that struck the body of ice without Haki: a body (feet at {@code x}, {@code y}, {@code z}, its right side along ({@code rx}, {@code rz}), {@code half}
     * its half width, {@code height} tall) whose right arm (shoulder to hand) is crusted in crystal and cast blue first; past
     * {@code frost} 0.25 the frost spreads over the whole body as {@link #frost} draws it.
     */
    public static void armFrost(FireMesh.Sink sink, double x, double y, double z, double rx, double rz, double half, double height, double frost,
                                double age, int seed) {
        double f = clamp(frost);
        if (f <= 0.0) {
            return;
        }
        double arm = Math.max(0.09, half * 0.42);
        double ax = x + rx * (half + arm * 0.35);
        double az = z + rz * (half + arm * 0.35);
        double hand = y + height * 0.38;
        double shoulder = y + height * 0.74;
        double reach = (shoulder - hand) * clamp(0.55 + f * 1.8);
        // the arm turning blue from the hand up, under a thin crystal sleeve
        skin(sink, ax, hand - 0.03, az, reach + 0.06, arm * 1.15, 0.4 + 0.15 * f);
        crystal(sink, ax, hand - 0.03, az, 0, 1, 0, reach + 0.06, arm * 1.3, 1.0, 6, 0.08, 0.0, 0.2 + 0.12 * f, false, seed);
        int count = (int) Math.round((4 + 8 * f) * (lite ? 0.5 : 1.0));
        for (int k = 0; k < count; k++) {
            double a = 6.283 * FireMesh.rand(seed, 750 + k);
            double h = reach * FireMesh.rand(seed, 760 + k);
            double ox = Math.cos(a);
            double oz = Math.sin(a);
            double outward = 0.5 + 0.6 * FireMesh.rand(seed, 770 + k);
            double ul = Math.sqrt(1.0 + outward * outward);
            double len = (0.1 + 0.16 * FireMesh.rand(seed, 780 + k)) * (0.7 + 0.5 * f);
            crystal(sink, ax + ox * arm * 1.1, hand + h, az + oz * arm * 1.1, ox * outward / ul, 1.0 / ul, oz * outward / ul, len, len * 0.32, 1.0, 4,
                0.45, 0.0, 0.85, true, seed + 150 + k);
        }
        if (!lite && f <= 0.25) {
            mist(sink, ax, hand + reach * 0.4, az, arm * 2.2 + 0.15, 0.1 + 0.1 * f, age, seed + 190);
        }
        if (f > 0.25) {
            frost(sink, x, y, z, half, height, (f - 0.25) / 0.75, age, seed);
        }
    }

    /**
     * The Ice Ball's prison in crystal a faceted ball {@code radius} round snapping out in a few
     * ticks, see-through enough to show who is inside, crystals out of it, mist at its foot; cracks over its last {@link #CRACK_TIME} ticks.
     */
    public static void prison(FireMesh.Sink sink, double x, double y, double z, double radius, double age, double life, int seed) {
        if (age < 0.0 || age > life + 1.0) {
            return;
        }
        double r = radius * snap(age / 6.0);
        double fade = clamp((life + 1.0 - age) / 2.0);
        double[] dirs = BALL_DIRS;
        int[] faces = BALL_FACES;
        int n = dirs.length / 3;
        for (int i = 0; i < n; i++) {
            double rr = r * (0.9 + 0.2 * FireMesh.rand(seed, 100 + i));
            LP[i * 3] = x + dirs[i * 3] * rr;
            LP[i * 3 + 1] = y + dirs[i * 3 + 1] * rr;
            LP[i * 3 + 2] = z + dirs[i * 3 + 2] * rr;
        }
        double w = edgeWidth(r * 0.12, x, y, z);
        int edge = FireMesh.argb(0.85 * fade, RIM);
        for (int f = 0; f < faces.length; f += 3) {
            face3(sink, LP, faces[f], LP, faces[f + 1], LP, faces[f + 2], x, y, z, seed, f / 3, 0.42 * fade);
            for (int e = 0; e < 3; e++) {
                int a = faces[f + e];
                int b = faces[f + (e + 1) % 3];
                if (a < b) { // each edge once (its two faces list it both ways)
                    line(sink, LP[a * 3], LP[a * 3 + 1], LP[a * 3 + 2], LP[b * 3], LP[b * 3 + 1], LP[b * 3 + 2], w, edge, edge);
                }
            }
        }
        for (int k = 0; k < 12; k++) {
            double b = Math.max(-0.7, Math.min(1.0, (FireMesh.rand(seed, 800 + k) - 0.3) * 1.3));
            double a = 6.283 * (k + 0.5 * FireMesh.rand(seed, 810 + k)) / 12.0;
            double c = Math.sqrt(1.0 - b * b);
            double dx = Math.cos(a) * c;
            double dz = Math.sin(a) * c;
            double len = r * (0.35 + 0.45 * FireMesh.rand(seed, 820 + k)) * clamp((age - 2.0) / 4.0);
            crystal(sink, x + dx * r * 0.85, y + b * r * 0.85, z + dz * r * 0.85, dx, b, dz, len, r * (0.09 + 0.05 * FireMesh.rand(seed, 830 + k)),
                1.0, 5, 0.45, 0.0, 0.88 * fade, true, seed + 30 + k);
        }
        for (int k = 0; k < 3; k++) {
            double a = 6.283 * (k + FireMesh.rand(seed, 840 + k)) / 3.0 + age * 0.015;
            mist(sink, x + Math.cos(a) * r * 0.9, y - r * 0.85, z + Math.sin(a) * r * 0.9, r * 0.35 + 0.004 * age, 0.3 * fade * clamp(age / 4.0), age,
                seed + 60 + k);
        }
        double cracking = clamp((age - (life - CRACK_TIME)) / CRACK_TIME);
        if (cracking > 0.0) {
            double cw = edgeWidth(r * 0.05, x, y, z);
            for (int k = 0; k < 7; k++) {
                double b = (FireMesh.rand(seed, 860 + k) - 0.5) * 1.6;
                double a = 6.283 * FireMesh.rand(seed, 870 + k);
                double c = Math.sqrt(Math.max(0.0, 1.0 - b * b * 0.6));
                double px = Math.cos(a) * c;
                double py = b * 0.6;
                double pz = Math.sin(a) * c;
                crackLine(sink, x + px * r * 1.02, y + py * r * 1.02, z + pz * r * 1.02, -pz, 0.5 - FireMesh.rand(seed, 880 + k), px, r * 0.18, 7,
                    clamp(cracking * 1.5 - k * 0.08), cw, 0.95 * fade, seed + 70 + k);
            }
        }
    }
}
