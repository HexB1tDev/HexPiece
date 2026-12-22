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
package com.hexhaki.piece.supa;

/**
 * The Supa Supa no Mi's steel: every blade it grows, modelled as solid geometry and shaded as polished metal. A blade ({@link Blade}) is
 * two curves in a plane, its back and its edge, with a thickness between them: a rounded back, a flat with a fuller running down it, a
 * ridge, and a bright bevel ground to the edge. The metal is shaded by what it would mirror (a pale sky, a dark horizon, a grey ground and
 * one hard light: {@link #shade}), worked out from each corner's normal as the eye sees it, so the glints run along the steel as a limb
 * moves. With Armament Haki on the same metal is a very dark purple with violet glints. Pure: client/supa/SupaClient draws it on the body,
 * tools/preview/SupaShots off-game.
 *
 * <p>Everything is given in a limb's own frame in model pixels (the right arm's: x out of its side is minus, y down the arm, z minus its
 * front; the left arm is the right one mirrored) and leaves through a {@link Frame}.
 */
public final class SupaSteel {
    private SupaSteel() {
    }

    /** Where the steel goes: four corners, their normals and colours (ARGB). The arrays are reused: copy them. */
    public interface Plates {
        void plate(double[] xyz, double[] normals, int[] argb);
    }

    /** How a limb's frame lies: from model pixels to where the plates go, and from there to the eye's own axes (x right, y up, z to the eye). */
    public static final class Frame {
        /** Row by row, 3 x 4: model pixels to where the plates go. Turned, scaled and mirrored only, never sheared. */
        public final double[] m = new double[12];
        /** Row by row, 3 x 3: a direction there to the eye's axes. */
        public final double[] view = {1, 0, 0, 0, 1, 0, 0, 0, 1};
        /** The user's Armament (0 to 1). */
        public double coat;
        /** Added to the steel's brightness everywhere (a charge gathering in it, a flash as it is drawn). */
        public double heat;

        void point(double x, double y, double z, double[] out, int at) {
            for (int r = 0; r < 3; r++) {
                out[at + r] = this.m[r * 4] * x + this.m[r * 4 + 1] * y + this.m[r * 4 + 2] * z + this.m[r * 4 + 3];
            }
        }

        void way(double x, double y, double z, double[] out, int at) {
            double a = this.m[0] * x + this.m[1] * y + this.m[2] * z;
            double b = this.m[4] * x + this.m[5] * y + this.m[6] * z;
            double c = this.m[8] * x + this.m[9] * y + this.m[10] * z;
            double l = Math.sqrt(a * a + b * b + c * c);
            l = l < 1.0E-9 ? 1.0 : l;
            out[at] = a / l;
            out[at + 1] = b / l;
            out[at + 2] = c / l;
        }
    }

    // ------------------------------------------------------------------------------------------------------ the metal

    /** What the steel mirrors, by how far up it looks (-1 straight down, 1 straight up): how bright. */
    static final double[][] MIRROR = {{-1.0, 0.44}, {-0.45, 0.62}, {-0.12, 0.50}, {-0.02, 0.27}, {0.10, 0.25}, {0.20, 0.84}, {0.45, 0.93}, {1.0, 0.72}};
    /** Its brightness to its colour: bare steel, and steel under Armament. */
    static final double[] STEP = {0.0, 0.30, 0.58, 0.84, 1.05};
    static final int[] BARE = {0x18212E, 0x4B5B72, 0x97A9C0, 0xDCE7F4, 0xFFFFFF};
    static final int[] COATED = {0x050309, 0x120A1E, 0x251539, 0x4B2F78, 0xB48CF5};
    /** Where the one hard light stands (the eye's axes). */
    static final double[] KEY = unit(-0.45, 0.72, 0.52);

    static double[] unit(double x, double y, double z) {
        double l = Math.sqrt(x * x + y * y + z * z);
        return new double[] {x / l, y / l, z / l};
    }

    /** How bright the metal is whose normal is ({@code x}, {@code y}, {@code z}) on the eye's axes. */
    static double mirrored(double x, double y, double z) {
        double ry = 2.0 * z * y;
        double rx = 2.0 * z * x;
        double rz = 2.0 * z * z - 1.0;
        double out = MIRROR[MIRROR.length - 1][1];
        for (int i = 1; i < MIRROR.length; i++) {
            if (ry <= MIRROR[i][0]) {
                double t = Math.max(0.0, (ry - MIRROR[i - 1][0]) / (MIRROR[i][0] - MIRROR[i - 1][0]));
                t = t * t * (3.0 - 2.0 * t);
                out = MIRROR[i - 1][1] + (MIRROR[i][1] - MIRROR[i - 1][1]) * t;
                break;
            }
        }
        double key = Math.max(0.0, rx * KEY[0] + ry * KEY[1] + rz * KEY[2]);
        double rim = 1.0 - Math.min(1.0, Math.abs(z));
        return out + Math.pow(key, 14.0) * 0.55 + rim * rim * rim * 0.22;
    }

    /** The colour of that metal, {@code tone} of its brightness (a fuller darker, an edge brighter), under {@code coat} of Armament. */
    static int shade(double x, double y, double z, double tone, double coat, double heat) {
        double light = mirrored(x, y, z) * tone + heat;
        int bare = ramp(BARE, light);
        return 0xFF000000 | (coat <= 0.0 ? bare : com.hexhaki.piece.dragon.FireMesh.mix(bare, ramp(COATED, light), Math.min(1.0, coat)));
    }

    static int ramp(int[] colours, double light) {
        for (int i = 1; i < STEP.length; i++) {
            if (light <= STEP[i]) {
                return com.hexhaki.piece.dragon.FireMesh.mix(colours[i - 1], colours[i], Math.max(0.0, (light - STEP[i - 1]) / (STEP[i] - STEP[i - 1])));
            }
        }
        return colours[colours.length - 1];
    }

    // ------------------------------------------------------------------------------------------------------ one plate

    private static final double[] XYZ = new double[12];
    private static final double[] NRM = new double[12];
    private static final int[] RGB = new int[4];

    /** One plate: four corners (x, y, z), their normals and tones, in the limb's frame. */
    private static void plate(Plates out, Frame f, double[][] p, double[][] n, double[] tone, double alpha) {
        double[] v = f.view;
        for (int k = 0; k < 4; k++) {
            f.point(p[k][0], p[k][1], p[k][2], XYZ, k * 3);
            f.way(n[k][0], n[k][1], n[k][2], NRM, k * 3);
            double a = NRM[k * 3];
            double b = NRM[k * 3 + 1];
            double c = NRM[k * 3 + 2];
            int rgb = shade(v[0] * a + v[1] * b + v[2] * c, v[3] * a + v[4] * b + v[5] * c, v[6] * a + v[7] * b + v[8] * c, tone[k], f.coat, f.heat);
            RGB[k] = alpha >= 1.0 ? rgb : (int) Math.round(255 * alpha) << 24 | rgb & 0xFFFFFF;
        }
        out.plate(XYZ, NRM, RGB);
    }

    // ------------------------------------------------------------------------------------------------------ a blade

    /**
     * A blade: {@code rows} of {along, across (its back), along, across (its edge), half its thickness}, in a plane of its own; between
     * them it is smooth ({@link #at}). {@code pieces} is how many it is drawn in.
     */
    public record Blade(double[][] rows, int pieces) {
        /** The row at {@code s} (0 its root, 1 its point) on the curves through the rows. */
        double[] at(double s) {
            double g = Math.max(0.0, Math.min(1.0, s)) * (this.rows.length - 1);
            int i = Math.min(this.rows.length - 2, (int) g);
            double t = g - i;
            double[] a = this.rows[Math.max(0, i - 1)];
            double[] b = this.rows[i];
            double[] c = this.rows[i + 1];
            double[] d = this.rows[Math.min(this.rows.length - 1, i + 2)];
            double[] out = new double[5];
            for (int k = 0; k < 5; k++) {
                out[k] = 0.5 * (2.0 * b[k] + (c[k] - a[k]) * t + (2.0 * a[k] - 5.0 * b[k] + 4.0 * c[k] - d[k]) * t * t
                    + (3.0 * b[k] - a[k] - 3.0 * c[k] + d[k]) * t * t * t);
            }
            out[4] = Math.max(0.0, out[4]);
            return out;
        }

        /** Its point, along and across. */
        public double[] tip() {
            double[] last = this.rows[this.rows.length - 1];
            return new double[] {last[0], last[1]};
        }
    }

    /** Where a blade stands on a limb: its plane's origin, the way it runs, the way its edge looks (both unit, square to each other). */
    public record Mount(double[] at, double[] along, double[] across) {
        double[] put(double u, double w, double h) {
            double[] a = this.along;
            double[] b = this.across;
            return new double[] {this.at[0] + a[0] * u + b[0] * w + (a[1] * b[2] - a[2] * b[1]) * h, this.at[1] + a[1] * u + b[1] * w + (a[2] * b[0] - a[0] * b[2]) * h,
                this.at[2] + a[2] * u + b[2] * w + (a[0] * b[1] - a[1] * b[0]) * h};
        }

        double[] turn(double u, double w, double h) {
            double[] a = this.along;
            double[] b = this.across;
            return new double[] {a[0] * u + b[0] * w + (a[1] * b[2] - a[2] * b[1]) * h, a[1] * u + b[1] * w + (a[2] * b[0] - a[0] * b[2]) * h,
                a[2] * u + b[2] * w + (a[0] * b[1] - a[1] * b[0]) * h};
        }
    }

    /** Where across a blade its lines run (0 its back, 1 its edge), how thick it is there, and which way its face leans to either side of them. */
    private static final double[] ACROSS = {0.0, 0.16, 0.30, 0.46, 1.0};
    private static final double[] THICK = {0.55, 1.0, 0.72, 1.0, 0.0};
    private static final double[][] LEAN = {{-0.95, -0.25}, {0.55, 0.15}, {-0.15, -0.55}, {0.28, 0.62}};
    private static final double[][] TONE = {{0.95, 1.0}, {0.70, 0.62}, {0.62, 0.72}, {1.02, 1.30}};

    /**
     * {@code blade} drawn at {@code mount}, {@code grown} of it out (0 none, 1 whole, a little more as it springs out): it comes out of its
     * root, thin first. {@code size} makes it longer and broader about its root.
     */
    public static void blade(Plates out, Frame f, Blade blade, Mount mount, double grown, double size) {
        if (grown <= 0.02) {
            return;
        }
        int n = blade.pieces;
        double[] root = blade.at(0.0);
        double[][] rows = new double[n + 1][];
        double broad = Math.min(1.0, 0.35 + 0.65 * grown) * size;
        for (int i = 0; i <= n; i++) {
            double[] r = blade.at(i / (double) n);
            double mid = (r[1] + r[3]) * 0.5;
            rows[i] = new double[] {root[0] + (r[0] - root[0]) * grown * size, mid * size + (r[1] - mid) * broad, root[0] + (r[2] - root[0]) * grown * size,
                mid * size + (r[3] - mid) * broad, r[4] * broad};
        }
        double[][] p = new double[4][];
        double[][] q = new double[4][];
        for (int i = 0; i < n; i++) {
            double[] a = rows[i];
            double[] b = rows[i + 1];
            // the glint runs along it: the face leans back at its root and forward at its point
            double la = (i / (double) n - 0.45) * 0.5;
            double lb = ((i + 1) / (double) n - 0.45) * 0.5;
            for (int side = -1; side <= 1; side += 2) {
                for (int k = 0; k + 1 < ACROSS.length; k++) {
                    p[0] = on(mount, a, k, side);
                    p[1] = on(mount, b, k, side);
                    p[2] = on(mount, b, k + 1, side);
                    p[3] = on(mount, a, k + 1, side);
                    q[0] = mount.turn(la, LEAN[k][0], side);
                    q[1] = mount.turn(lb, LEAN[k][0], side);
                    q[2] = mount.turn(lb, LEAN[k][1], side);
                    q[3] = mount.turn(la, LEAN[k][1], side);
                    plate(out, f, p, q, new double[] {TONE[k][0], TONE[k][0], TONE[k][1], TONE[k][1]}, 1.0);
                }
            }
            // its back
            p[0] = on(mount, a, 0, -1);
            p[1] = on(mount, b, 0, -1);
            p[2] = on(mount, b, 0, 1);
            p[3] = on(mount, a, 0, 1);
            q[0] = mount.turn(la, -1.0, -0.4);
            q[1] = mount.turn(lb, -1.0, -0.4);
            q[2] = mount.turn(lb, -1.0, 0.4);
            q[3] = mount.turn(la, -1.0, 0.4);
            plate(out, f, p, q, new double[] {0.9, 0.9, 0.9, 0.9}, 1.0);
        }
    }

    private static double[] on(Mount mount, double[] row, int line, int side) {
        double t = ACROSS[line];
        return mount.put(row[0] + (row[2] - row[0]) * t, row[1] + (row[3] - row[1]) * t, row[4] * THICK[line] * side);
    }

    // ------------------------------------------------------------------------------------------------------ the fruit's blades

    /** The arm blade: a broad sabre along the outside of the forearm, a spur back past the elbow, its point well past the fist. */
    public static final Blade ARM = new Blade(new double[][] {{-1.6, 5.4, -1.6, 5.4, 0.0}, {0.8, 2.3, 0.2, 5.2, 0.34}, {4.0, 0.9, 4.0, 5.3, 0.66},
        {8.0, 0.8, 8.8, 6.2, 0.74}, {12.5, 1.2, 13.8, 6.9, 0.64}, {17.0, 2.3, 18.4, 6.8, 0.48}, {21.5, 3.9, 22.4, 6.2, 0.28}, {26.0, 5.6, 26.0, 5.6, 0.0}}, 21);
    /** The way the arm blade's edge looks: out of the side of the arm and a little toward the back of the hand. */
    public static final Mount ARM_MOUNT = new Mount(new double[] {-1.0, 0.0, 0.0}, new double[] {0, 1, 0}, unit(-0.94, 0.0, 0.34));
    /** The same on a slim arm, a pixel narrower on its outer side. */
    public static final Mount ARM_MOUNT_SLIM = new Mount(new double[] {0.0, 0.0, 0.0}, new double[] {0, 1, 0}, unit(-0.94, 0.0, 0.34));

    /** A finger blade: a slim hooked claw, its edge on the inside. */
    public static final Blade CLAW = new Blade(new double[][] {{0.0, -1.0, 0.0, 0.9, 0.50}, {2.8, -1.3, 2.4, 1.15, 0.48}, {5.8, -1.0, 4.8, 1.5, 0.36},
        {8.6, 0.5, 6.9, 2.4, 0.20}, {9.8, 3.6, 9.8, 3.6, 0.0}}, 11);
    static final double[] CLAW_X = {-2.55, -1.5, -0.45, 0.6};
    static final double[] CLAW_FAN = {-0.20, -0.07, 0.07, 0.20};
    static final double[] CLAW_LONG = {0.86, 1.0, 1.0, 0.84};

    /** The skate blade under a foot: long and low, curled up over the toe, a spur behind the heel. */
    public static final Blade SKATE = new Blade(new double[][] {{-8.2, -2.6, -8.2, -2.6, 0.0}, {-5.2, -0.3, -5.6, 1.0, 0.34}, {-1.5, -0.1, -1.8, 2.4, 0.55},
        {2.5, -0.1, 2.5, 2.5, 0.55}, {6.0, -0.4, 6.6, 1.9, 0.44}, {8.6, -2.4, 10.0, -0.8, 0.28}, {9.2, -6.0, 9.2, -6.0, 0.0}}, 18);
    public static final Mount SKATE_MOUNT = new Mount(new double[] {0.0, 12.1, 0.0}, new double[] {0, 0, -1}, new double[] {0, 1, 0});

    /** A fin: a short curved blade standing off a limb (Spider's forearms, shins and shoulders). */
    public static final Blade FIN = new Blade(new double[][] {{0.0, 0.6, 0.0, 0.8, 0.0}, {2.0, 0.6, 1.6, 2.6, 0.40}, {5.0, 0.9, 4.6, 3.6, 0.42},
        {8.0, 1.9, 8.2, 3.9, 0.28}, {11.5, 4.4, 11.5, 4.4, 0.0}}, 12);

    /** Where Spider's fins stand: the forearm's outer side, the shin's front, the shoulder's outer side, each on its own half's frame. */
    public static final Mount FOREARM_FIN = new Mount(new double[] {-2.6, 11.0, 0.0}, new double[] {0, -1, 0}, unit(-1.0, 0.0, 0.25));
    public static final Mount SHIN_FIN = new Mount(new double[] {0.0, 12.2, -1.7}, new double[] {0, -1, 0}, new double[] {0, 0, -1});
    public static final Mount SHOULDER_FIN = new Mount(new double[] {-1.4, 4.6, 0.0}, new double[] {0, -1, 0}, unit(-1.0, 0.0, 0.15));

    /** The fin on box {@code part} of {@link #BOXES}, null for none. */
    public static Mount fin(int part) {
        return part == 3 || part == 5 ? SHOULDER_FIN : part == 4 || part == 6 ? FOREARM_FIN : part == 8 || part == 10 ? SHIN_FIN : null;
    }

    /** How far that fin is out when {@code grown} of the body is steel: once the steel has passed it. */
    public static double finned(int part, double grown) {
        double t = (Math.min(1.0, grown) * 32.6 - HIGH[part][1]) / 8.0 + (grown >= 1.0 ? 1.0 : 0.0);
        return SupaArt.spring(t);
    }

    /** The four finger blades out of the fist, {@code grown} out. */
    public static void claws(Plates out, Frame f, double grown, boolean slim) {
        for (int k = 0; k < 4; k++) {
            double c = Math.cos(CLAW_FAN[k]);
            double s = Math.sin(CLAW_FAN[k]);
            double x = slim ? (CLAW_X[k] + 0.98) * 0.76 - 0.5 : CLAW_X[k];
            blade(out, f, CLAW, new Mount(new double[] {x, 9.5, 0.2}, new double[] {s, c, 0}, new double[] {0, 0, 1}), grown * CLAW_LONG[k], 1.0);
        }
    }

    /**
     * The steel the forearm turns to where its blades grow: a close sleeve from the fist up, rounded, its upper rim drawn out into points
     * running up the arm. {@code grown}: how far up it has come.
     */
    public static void sleeve(Plates out, Frame f, double grown, boolean slim) {
        if (grown <= 0.02) {
            return;
        }
        double g = Math.min(1.0, grown);
        double x0 = (slim ? -2.0 : -3.0) - 0.30;
        double x1 = 1.0 + 0.30;
        double z0 = -2.30;
        double z1 = 2.30;
        double end = 10.30;
        double rim = end - 4.6 * g;
        double[][] corners = {{x0, z0}, {x1, z0}, {x1, z1}, {x0, z1}};
        double[][] face = {{0, -1}, {1, 0}, {0, 1}, {-1, 0}};
        for (int side = 0; side < 4; side++) {
            double[] a = corners[side];
            double[] b = corners[(side + 1) % 4];
            double tx = face[(side + 1) % 4][0];
            double tz = face[(side + 1) % 4][1];
            int cols = 4;
            for (int c = 0; c < cols; c++) {
                double s0 = c / (double) cols;
                double s1 = (c + 1) / (double) cols;
                double[] n0 = {face[side][0] + tx * (s0 * 2 - 1) * 0.55, 0.0, face[side][1] + tz * (s0 * 2 - 1) * 0.55};
                double[] n1 = {face[side][0] + tx * (s1 * 2 - 1) * 0.55, 0.0, face[side][1] + tz * (s1 * 2 - 1) * 0.55};
                double ax = a[0] + (b[0] - a[0]) * s0;
                double az = a[1] + (b[1] - a[1]) * s0;
                double bx = a[0] + (b[0] - a[0]) * s1;
                double bz = a[1] + (b[1] - a[1]) * s1;
                double[] top0 = {n0[0], -0.35, n0[2]};
                double[] top1 = {n1[0], -0.35, n1[2]};
                double[] low0 = {n0[0], 0.55, n0[2]};
                double[] low1 = {n1[0], 0.55, n1[2]};
                plate(out, f, new double[][] {{ax, rim, az}, {bx, rim, bz}, {bx, end, bz}, {ax, end, az}}, new double[][] {top0, top1, low1, low0},
                    new double[] {0.86, 0.86, 1.0, 1.0}, 1.0);
                // its rim: a point running up the arm out of every column
                double mx = (ax + bx) * 0.5;
                double mz = (az + bz) * 0.5;
                double up = rim - (c % 2 == 0 ? 2.6 : 1.5) * g;
                double[] nm = {(n0[0] + n1[0]) * 0.5, -0.5, (n0[2] + n1[2]) * 0.5};
                plate(out, f, new double[][] {{ax, rim, az}, {mx, up, mz}, {mx, up, mz}, {bx, rim, bz}}, new double[][] {top0, nm, nm, top1},
                    new double[] {0.86, 1.15, 1.15, 0.86}, 1.0);
            }
        }
        plate(out, f, new double[][] {{x0, end, z0}, {x1, end, z0}, {x1, end, z1}, {x0, end, z1}},
            new double[][] {{-0.5, 1, -0.5}, {0.5, 1, -0.5}, {0.5, 1, 0.5}, {-0.5, 1, 0.5}}, new double[] {0.95, 0.95, 0.95, 0.95}, 1.0);
    }

    /** What a forearm carries by {@code mask} (1 the arm blade, 2 the finger blades, 4 the drill), each so far out; the sleeve with whichever is out most. */
    public static void arm(Plates out, Frame f, int mask, double blade, double claws, double drill, double spin, boolean slim) {
        double most = Math.max((mask & 1) != 0 ? blade : 0.0, Math.max((mask & 2) != 0 ? claws : 0.0, (mask & 4) != 0 ? drill : 0.0));
        sleeve(out, f, most, slim);
        if ((mask & 1) != 0) {
            blade(out, f, ARM, slim ? ARM_MOUNT_SLIM : ARM_MOUNT, blade, 1.0);
        }
        if ((mask & 2) != 0) {
            claws(out, f, claws, slim);
        }
        if ((mask & 4) != 0) {
            drill(out, f, spin, drill, slim);
        }
    }

    // ------------------------------------------------------------------------------------------------------ the drill

    /** How far the drills turn a tick (radians). */
    public static final double DRILL_SPIN = 0.85;
    /** The drill round a forearm: from here down the arm to here, this wide at its root, its thread this many turns. */
    static final double DRILL_ROOT = 3.4;
    public static final double DRILL_POINT = 27.0;
    static final double DRILL_WIDE = 3.7;
    static final double DRILL_TURNS = 2.6;
    static final int DRILL_THREADS = 3;

    static double drillWide(double t) {
        return DRILL_WIDE * Math.pow(1.0 - t, 0.78);
    }

    /** Spiral Hollow's drill round the forearm, turned {@code spin} (radians), {@code grown} out: a tapering cone with blades for a thread. */
    public static void drill(Plates out, Frame f, double spin, double grown, boolean slim) {
        if (grown <= 0.02) {
            return;
        }
        double ax = slim ? -0.5 : -1.0;
        double length = (DRILL_POINT - DRILL_ROOT) * grown;
        int around = 12;
        int along = 6;
        for (int i = 0; i < along; i++) {
            double t0 = i / (double) along;
            double t1 = (i + 1) / (double) along;
            for (int k = 0; k < around; k++) {
                double a0 = k * Math.PI * 2 / around;
                double a1 = (k + 1) * Math.PI * 2 / around;
                plate(out, f, new double[][] {cone(ax, a0, t0, length, 0), cone(ax, a1, t0, length, 0), cone(ax, a1, t1, length, 0), cone(ax, a0, t1, length, 0)},
                    new double[][] {{Math.cos(a0), 0.2, Math.sin(a0)}, {Math.cos(a1), 0.2, Math.sin(a1)}, {Math.cos(a1), 0.2, Math.sin(a1)}, {Math.cos(a0), 0.2, Math.sin(a0)}},
                    new double[] {0.72, 0.72, 0.78, 0.78}, 1.0);
            }
        }
        int steps = 26;
        for (int thread = 0; thread < DRILL_THREADS; thread++) {
            double from = spin + thread * Math.PI * 2 / DRILL_THREADS;
            for (int i = 0; i < steps; i++) {
                double t0 = i / (double) steps * 0.97;
                double t1 = (i + 1) / (double) steps * 0.97;
                double a0 = from + t0 * DRILL_TURNS * Math.PI * 2;
                double a1 = from + t1 * DRILL_TURNS * Math.PI * 2;
                double h0 = fin(t0);
                double h1 = fin(t1);
                double[] r0 = cone(ax, a0, t0, length, -0.1);
                double[] r1 = cone(ax, a1, t1, length, -0.1);
                double[] e0 = cone(ax, a0 + 0.12, t0 + 0.025, length, h0);
                double[] e1 = cone(ax, a1 + 0.12, t1 + 0.025, length, h1);
                double c0 = Math.cos(a0);
                double s0 = Math.sin(a0);
                double c1 = Math.cos(a1);
                double s1 = Math.sin(a1);
                for (int side = -1; side <= 1; side += 2) {
                    double lift = side * 0.32;
                    double[] b0 = {r0[0], r0[1] + lift, r0[2]};
                    double[] b1 = {r1[0], r1[1] + lift, r1[2]};
                    plate(out, f, new double[][] {b0, b1, e1, e0}, new double[][] {{c0 * 0.5, side, s0 * 0.5}, {c1 * 0.5, side, s1 * 0.5},
                        {c1 * 0.9, side * 0.7, s1 * 0.9}, {c0 * 0.9, side * 0.7, s0 * 0.9}}, new double[] {0.80, 0.80, 1.30, 1.30}, 1.0);
                }
            }
        }
    }

    private static double fin(double t) {
        return (0.35 + 1.75 * Math.pow(1.0 - t, 0.8)) * Math.min(1.0, t * 6.0 + 0.25);
    }

    private static double[] cone(double ax, double a, double t, double length, double out) {
        double r = Math.max(0.0, drillWide(Math.min(1.0, t)) + out);
        return new double[] {ax + Math.cos(a) * r, DRILL_ROOT + length * t, Math.sin(a) * r};
    }

    // ------------------------------------------------------------------------------------------------------ Spider

    /** How far Spider's skin stands off the body (px). */
    static final double SKIN = 0.32;

    /**
     * The body's boxes in their own frames (px: from, to): the head, the torso's upper and lower halves, then each limb's upper and lower
     * half, the right arm, the left (mirrored onto the right's frame), the right leg, the left (mirrored). Last, where the box's top and
     * bottom lie on the whole limb (-1 its top, 1 its end): the metal is rounded along a limb, not along each half of it.
     */
    public static final double[][] BOXES = {{-4, -8, -4, 4, 0, 4, -1, 1}, {-4, 0, -2, 4, 6, 2, -1, 0}, {-4, 6, -2, 4, 12, 2, 0, 1}, {-3, -2, -2, 1, 4, 2, -1, 0},
        {-3, 4, -2, 1, 10, 2, 0, 1}, {-3, -2, -2, 1, 4, 2, -1, 0}, {-3, 4, -2, 1, 10, 2, 0, 1}, {-2, 0, -2, 2, 6, 2, -1, 0}, {-2, 6, -2, 2, 12, 2, 0, 1},
        {-2, 0, -2, 2, 6, 2, -1, 0}, {-2, 6, -2, 2, 12, 2, 0, 1}};
    /** How high each box's foot and head stand on the body (px above the ground). */
    private static final double[][] HIGH = {{24, 32}, {18, 24}, {12, 18}, {18, 24}, {12, 18}, {18, 24}, {12, 18}, {6, 12}, {0, 6}, {6, 12}, {0, 6}};

    /** Where the steel has climbed to on box {@code part} (its own y) when {@code grown} (0 to 1) of the body is steel: up from the feet. */
    public static double climbed(int part, double grown) {
        double line = Math.min(1.0, grown) * 32.6;
        double[] box = BOXES[part];
        double t = (line - HIGH[part][0]) / (HIGH[part][1] - HIGH[part][0]);
        return t >= 1.0 ? box[1] - 1.0 : box[4] + SKIN - (box[4] - box[1] + SKIN) * Math.max(0.0, t);
    }

    /**
     * A box of the body turned to steel ({@code box}: x, y, z from, x, y, z to), every face rounded; the steel has climbed up to {@code line}
     * (its y from there down is steel, a bright rim where it runs). {@code face}: how much of the front's own look shows through (a head).
     */
    public static void skin(Plates out, Frame f, double[] box, double line, double face) {
        double g = face > 0.0 ? 0.66 : SKIN; // over the skin's outer layer: a head's stands off it half a pixel
        double[] b = {box[0] - g, box[1] - g, box[2] - g, box[3] + g, box[4] + g, box[5] + g};
        double top = Math.max(b[1], line);
        if (top >= b[4] - 0.01) {
            return;
        }
        int rows = Math.max(2, (int) Math.round((b[4] - b[1]) / 2.4));
        double[][] corners = {{b[0], b[2]}, {b[3], b[2]}, {b[3], b[5]}, {b[0], b[5]}};
        double[][] way = {{0, -1}, {1, 0}, {0, 1}, {-1, 0}};
        for (int side = 0; side < 4; side++) {
            double[] a = corners[side];
            double[] c = corners[(side + 1) % 4];
            double tx = way[(side + 1) % 4][0];
            double tz = way[(side + 1) % 4][1];
            int cols = 4;
            for (int i = 0; i < cols; i++) {
                double s0 = i / (double) cols;
                double s1 = (i + 1) / (double) cols;
                for (int j = 0; j < rows; j++) {
                    double y0 = b[1] + (b[4] - b[1]) * j / rows;
                    double y1 = b[1] + (b[4] - b[1]) * (j + 1) / rows;
                    if (y1 <= top) {
                        continue;
                    }
                    boolean lip = y0 < top && top > b[1];
                    double u0 = Math.max(y0, top);
                    double v0 = box[6] + (u0 - b[1]) / (b[4] - b[1]) * (box[7] - box[6]);
                    double v1 = box[6] + (y1 - b[1]) / (b[4] - b[1]) * (box[7] - box[6]);
                    double alpha = face > 0.0 && side == 0 ? 1.0 - face : 1.0;
                    double rim = lip ? 1.5 : 1.0;
                    plate(out, f, new double[][] {{a[0] + (c[0] - a[0]) * s0, u0, a[1] + (c[1] - a[1]) * s0}, {a[0] + (c[0] - a[0]) * s1, u0, a[1] + (c[1] - a[1]) * s1},
                        {a[0] + (c[0] - a[0]) * s1, y1, a[1] + (c[1] - a[1]) * s1}, {a[0] + (c[0] - a[0]) * s0, y1, a[1] + (c[1] - a[1]) * s0}},
                        new double[][] {round(way[side], tx, tz, s0, v0), round(way[side], tx, tz, s1, v0), round(way[side], tx, tz, s1, v1), round(way[side], tx, tz, s0, v1)},
                        new double[] {rim, rim, 1.0, 1.0}, alpha);
                }
            }
        }
        for (int end = 0; end < 2; end++) {
            if (end == 0 && top > b[1]) {
                continue;
            }
            double y = end == 0 ? b[1] : b[4];
            double n = end == 0 ? -1 : 1;
            for (int i = 0; i < 2; i++) {
                double xa = b[0] + (b[3] - b[0]) * i / 2;
                double xb = b[0] + (b[3] - b[0]) * (i + 1) / 2;
                plate(out, f, new double[][] {{xa, y, b[2]}, {xb, y, b[2]}, {xb, y, b[5]}, {xa, y, b[5]}}, new double[][] {{(i - 1) * 0.6, n, -0.5}, {i * 0.6, n, -0.5},
                    {i * 0.6, n, 0.5}, {(i - 1) * 0.6, n, 0.5}}, new double[] {1, 1, 1, 1}, 1.0);
            }
        }
    }

    private static double[] round(double[] way, double tx, double tz, double s, double v) {
        double k = (s * 2 - 1) * 0.62;
        return new double[] {way[0] + tx * k, v * 0.34 - k * 0.22, way[1] + tz * k};
    }
}
