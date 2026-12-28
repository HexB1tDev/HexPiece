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
package com.hexhaki.piece.jewel;

import com.hexhaki.piece.cosy.DuoProps.Paint;

/**
 * A goldsmith's bench (pure): what every worn jewel is made of, laid into a frame of its own (model pixels: x aside, y down, -z out of the body
 * towards whoever looks). Metal and stone are coloured by the way each face turns, as polished things are: five tones from the glint to the
 * shadow; the body's own light comes on top. A frame is never changed: {@link #at}, {@link #turn} and {@link #size} give another.
 */
final class Smith {
    static final double PX = 1.0 / 16.0;
    /** Tones from the glint to the shadow. */
    static final int[] GOLD = {0xFFF1AC, 0xFFD04A, 0xF2AE26, 0xC27E16, 0x7C450E};
    static final int[] OLD_GOLD = {0xFFE28A, 0xEDB53C, 0xCB8C20, 0x966014, 0x5A330A};
    static final int[] COPPER = {0xFFE0B8, 0xF0AE6C, 0xD5854A, 0xA45A2E, 0x6A361B};
    static final int[] SILVER = {0xFFFFFF, 0xE4EAF2, 0xB9C4D2, 0x8492A6, 0x515D70};
    static final int[] RUBY = {0xFFC4CC, 0xFF4A62, 0xDB1636, 0x96081F, 0x520310};
    static final int[] EMERALD = {0xCBFFD9, 0x3FE07E, 0x12A551, 0x066E36, 0x03411F};
    static final int[] SAPPHIRE = {0xCFE0FF, 0x5C8CFF, 0x2450E0, 0x12309C, 0x081A58};
    static final int[] AMETHYST = {0xF2D8FF, 0xC677FF, 0x9636E0, 0x611A9E, 0x360B60};
    static final int[] TURQUOISE = {0xDDFFF8, 0x5FE3D3, 0x25B4A6, 0x137C75, 0x0A4B49};
    static final int[] DIAMOND = {0xFFFFFF, 0xE6F4FF, 0xBAD5F2, 0x86A5CE, 0x5873A2};
    static final int[] PEARL = {0xFFFFFF, 0xFCF1EA, 0xEBD8D2, 0xC9B0AE, 0x9C8486};
    /** A pearl that hangs free: its underside glows rose, as the light within it does. */
    static final int[] PEARL_DROP = {0xFFFFFF, 0xFFFAF2, 0xFFEDE4, 0xF6D5CE, 0xE3B2B2};
    static final int[] ONYX = {0xC9D3E6, 0x55607A, 0x262C3C, 0x141824, 0x07090F};
    static final int[] VELVET = {0xE0405A, 0xB81D38, 0x8E1029, 0x64081B, 0x3E0410};
    /** Where the light on a jewel comes from: over the left shoulder of whoever looks. */
    private static final double[] LIGHT = {-0.42, -0.70, -0.58};

    /** The body's own frame, for asking where a point is. */
    static final Smith NOWHERE = new Smith(null);

    private static final double[] FRONT = {0, 0, -1};

    private final Paint to;
    /** The frame: its origin, then what a step along x, y and z is (model pixels). */
    private final double[] f;
    /** What every face's colour is marked with (JewelMesh.LIT), 0 none. */
    private final int mark;

    Smith(Paint to) {
        this(to, new double[] {0, 0, 0, 1, 0, 0, 0, 1, 0, 0, 0, 1}, 0);
    }

    private Smith(Paint to, double[] f, int mark) {
        this.to = to;
        this.f = f;
        this.mark = mark;
    }

    /** The same bench for what shines by itself. */
    Smith lit() {
        return new Smith(this.to, this.f, JewelMesh.LIT);
    }

    // ---------------------------------------------------------------------------------------------------------------- frames

    Smith at(double x, double y, double z) {
        double[] g = this.f.clone();
        for (int i = 0; i < 3; i++) {
            g[i] += this.f[3 + i] * x + this.f[6 + i] * y + this.f[9 + i] * z;
        }
        return new Smith(this.to, g, this.mark);
    }

    /** The same place with other ways along x, y and z (each three numbers of this frame). */
    Smith axes(double[] x, double[] y, double[] z) {
        double[] g = this.f.clone();
        double[][] all = {x, y, z};
        for (int k = 0; k < 3; k++) {
            for (int i = 0; i < 3; i++) {
                g[3 + k * 3 + i] = this.f[3 + i] * all[k][0] + this.f[6 + i] * all[k][1] + this.f[9 + i] * all[k][2];
            }
        }
        return new Smith(this.to, g, this.mark);
    }

    /** Turned by {@code a} radians about x (0), y (1) or z (2). */
    Smith turn(int axis, double a) {
        double c = Math.cos(a);
        double s = Math.sin(a);
        return axis == 0 ? this.axes(new double[] {1, 0, 0}, new double[] {0, c, s}, new double[] {0, -s, c})
            : axis == 1 ? this.axes(new double[] {c, 0, -s}, new double[] {0, 1, 0}, new double[] {s, 0, c})
            : this.axes(new double[] {c, s, 0}, new double[] {-s, c, 0}, new double[] {0, 0, 1});
    }

    Smith size(double by) {
        return this.size(by, by, by);
    }

    /** Scaled; less than 0 along x mirrors it. */
    Smith size(double x, double y, double z) {
        return this.axes(new double[] {x, 0, 0}, new double[] {0, y, 0}, new double[] {0, 0, z});
    }

    // ---------------------------------------------------------------------------------------------------------------- faces

    /** A face of one colour, its four corners in this frame, away from ({@code cx}, {@code cy}, {@code cz}) inside it. */
    void face(int rgb, double[] p, double cx, double cy, double cz) {
        double[] n = normal(p, cx, cy, cz);
        this.lay(rgb, p, n);
    }

    /** ... in the tone of {@code tones} its turn to the light gives it, {@code by} tones lighter (less than 0) or darker. */
    void tone(int[] tones, double by, double[] p, double cx, double cy, double cz) {
        double[] n = normal(p, cx, cy, cz);
        this.lay(tone(tones, by, n), p, n);
    }

    private static double[] normal(double[] p, double cx, double cy, double cz) {
        double ax = p[6] - p[0];
        double ay = p[7] - p[1];
        double az = p[8] - p[2];
        double bx = p[9] - p[3];
        double by = p[10] - p[4];
        double bz = p[11] - p[5];
        double nx = ay * bz - az * by;
        double ny = az * bx - ax * bz;
        double nz = ax * by - ay * bx;
        double l = Math.max(1.0E-9, Math.sqrt(nx * nx + ny * ny + nz * nz));
        double mx = (p[0] + p[3] + p[6] + p[9]) / 4.0 - cx;
        double my = (p[1] + p[4] + p[7] + p[10]) / 4.0 - cy;
        double mz = (p[2] + p[5] + p[8] + p[11]) / 4.0 - cz;
        double s = nx * mx + ny * my + nz * mz < 0.0 ? -1.0 / l : 1.0 / l;
        return new double[] {nx * s, ny * s, nz * s};
    }

    /** The tone a face turned {@code n} has: the nearer the light the brighter, in between mixed. */
    static int tone(int[] tones, double by, double[] n) {
        double lit = n[0] * LIGHT[0] + n[1] * LIGHT[1] + n[2] * LIGHT[2]; // -1 away .. 1 into it
        double at = Math.max(0.0, Math.min(tones.length - 1.001, 2.05 - lit * 1.65 + by));
        int i = (int) at;
        return com.hexhaki.piece.dragon.FireMesh.mix(tones[i], tones[i + 1], at - i) & 0xFFFFFF;
    }

    private void lay(int rgb, double[] p, double[] n) {
        double[] out = new double[12];
        double[] g = this.f;
        for (int k = 0; k < 12; k += 3) {
            for (int i = 0; i < 3; i++) {
                out[k + i] = (g[i] + g[3 + i] * p[k] + g[6 + i] * p[k + 1] + g[9 + i] * p[k + 2]) * PX;
            }
        }
        // (a frame may be stretched: the way a face looks goes by the other two of its axes)
        double x = this.cross(1, 2, 0) * n[0] + this.cross(2, 0, 0) * n[1] + this.cross(0, 1, 0) * n[2];
        double y = this.cross(1, 2, 1) * n[0] + this.cross(2, 0, 1) * n[1] + this.cross(0, 1, 1) * n[2];
        double z = this.cross(1, 2, 2) * n[0] + this.cross(2, 0, 2) * n[1] + this.cross(0, 1, 2) * n[2];
        double l = Math.max(1.0E-9, Math.sqrt(x * x + y * y + z * z)) * (this.mirrored() ? -1.0 : 1.0);
        this.to.face(rgb | this.mark, out, x / l, y / l, z / l);
    }

    private double cross(int a, int b, int i) {
        int u = (i + 1) % 3;
        int v = (i + 2) % 3;
        return this.f[3 + a * 3 + u] * this.f[3 + b * 3 + v] - this.f[3 + a * 3 + v] * this.f[3 + b * 3 + u];
    }

    private boolean mirrored() {
        return this.f[3] * this.cross(1, 2, 0) + this.f[4] * this.cross(1, 2, 1) + this.f[5] * this.cross(1, 2, 2) < 0.0;
    }

    // ---------------------------------------------------------------------------------------------------------------- solids

    /** A bar with square edges. */
    void box(int[] tones, double x0, double y0, double z0, double x1, double y1, double z1) {
        double cx = (x0 + x1) / 2;
        double cy = (y0 + y1) / 2;
        double cz = (z0 + z1) / 2;
        this.tone(tones, 0, new double[] {x0, y0, z0, x1, y0, z0, x1, y1, z0, x0, y1, z0}, cx, cy, cz);
        this.tone(tones, 0, new double[] {x0, y0, z1, x1, y0, z1, x1, y1, z1, x0, y1, z1}, cx, cy, cz);
        this.tone(tones, 0, new double[] {x0, y0, z0, x1, y0, z0, x1, y0, z1, x0, y0, z1}, cx, cy, cz);
        this.tone(tones, 0, new double[] {x0, y1, z0, x1, y1, z0, x1, y1, z1, x0, y1, z1}, cx, cy, cz);
        this.tone(tones, 0, new double[] {x0, y0, z0, x0, y1, z0, x0, y1, z1, x0, y0, z1}, cx, cy, cz);
        this.tone(tones, 0, new double[] {x1, y0, z0, x1, y1, z0, x1, y1, z1, x1, y0, z1}, cx, cy, cz);
    }

    /** A ball of radius {@code r}: {@code round} faces about, in three bands or, from seven faces on, five. */
    void bead(int[] tones, double x, double y, double z, double r, int round) {
        this.egg(tones, x, y, z, r, r, r, round);
    }

    /** ... as wide, tall and deep as {@code rx}, {@code ry} and {@code rz}. */
    void egg(int[] tones, double x, double y, double z, double rx, double ry, double rz, int round) {
        int bands = round < 7 ? 3 : 5;
        double[] v = new double[bands + 1];
        double[] w = new double[bands + 1];
        for (int b = 0; b <= bands; b++) {
            v[b] = -Math.cos(Math.PI * b / bands);
            w[b] = Math.sin(Math.PI * b / bands);
        }
        for (int b = 0; b < bands; b++) {
            for (int i = 0; i < round; i++) {
                double a = 2.0 * Math.PI * (i + 0.5) / round;
                double c = 2.0 * Math.PI * (i + 1.5) / round;
                this.tone(tones, 0, new double[] {x + rx * w[b] * Math.sin(a), y + ry * v[b], z - rz * w[b] * Math.cos(a), x + rx * w[b] * Math.sin(c), y + ry * v[b], z - rz * w[b] * Math.cos(c),
                    x + rx * w[b + 1] * Math.sin(c), y + ry * v[b + 1], z - rz * w[b + 1] * Math.cos(c), x + rx * w[b + 1] * Math.sin(a), y + ry * v[b + 1], z - rz * w[b + 1] * Math.cos(a)}, x, y, z);
            }
        }
    }

    /** A pearl that lies on something: the half of it that shows, round and smooth, with its spark. */
    void pearl(int[] tones, double x, double y, double z, double r) {
        double[] out = {1.0, 0.80, 0.42};
        double[] up = {0.10, 0.62, 0.92};
        for (int b = 0; b < 2; b++) {
            for (int i = 0; i < 8; i++) {
                double[] p = ROUND[i];
                double[] q = ROUND[(i + 1) % 8];
                this.tone(tones, b == 0 ? 0.25 : 0.0, new double[] {x + p[0] * r * out[b], y + p[1] * r * out[b], z - r * up[b], x + q[0] * r * out[b], y + q[1] * r * out[b], z - r * up[b],
                    x + q[0] * r * out[b + 1], y + q[1] * r * out[b + 1], z - r * up[b + 1], x + p[0] * r * out[b + 1], y + p[1] * r * out[b + 1], z - r * up[b + 1]}, x, y, z);
            }
        }
        double k = r * out[2];
        double d = z - r * up[2];
        for (int i = 0; i < 8; i += 4) {
            double[] a = ROUND[i];
            double[] b = ROUND[i + 2];
            double[] c = ROUND[(i + 4) % 8];
            this.lay(tone(tones, -0.2, FRONT), new double[] {x + a[0] * k, y + a[1] * k, d, x + b[0] * k * 1.02, y + b[1] * k * 1.02, d, x + c[0] * k, y + c[1] * k, d, x, y, d}, FRONT);
        }
        double e = r * 0.17;
        this.lay(tones[0], new double[] {x - r * 0.34 - e, y - r * 0.38 - e, d - 0.02, x - r * 0.34 + e, y - r * 0.38 - e, d - 0.02, x - r * 0.34 + e, y - r * 0.38 + e, d - 0.02, x - r * 0.34 - e, y - r * 0.38 + e, d - 0.02}, FRONT);
    }

    /**
     * A stone cut along {@code outline} (x, y about its middle, any star of points), {@code deep} out: its crown's facets round a flat table
     * {@code table} as wide, every facet in a tone of its own, as a cut stone breaks the light.
     */
    void stone(int[] tones, double[][] outline, double x, double y, double z, double wide, double tall, double deep, double table) {
        int n = outline.length;
        for (int i = 0; i < n; i++) {
            double[] a = outline[i];
            double[] b = outline[(i + 1) % n];
            this.tone(tones, i % 2 == 0 ? -0.35 : 0.75, new double[] {x + a[0] * wide, y + a[1] * tall, z, x + b[0] * wide, y + b[1] * tall, z,
                x + b[0] * wide * table, y + b[1] * tall * table, z - deep, x + a[0] * wide * table, y + a[1] * tall * table, z - deep}, x, y, z);
        }
        for (int i = 0; i < n; i += 2) {
            double[] a = outline[i];
            double[] b = outline[(i + 1) % n];
            double[] c = outline[(i + 2) % n];
                        // the table's own pieces: the light lies across it in a stripe
            double lie = (a[0] + b[0] + c[0]) - (a[1] + b[1] + c[1]) * -1.0;
            this.lay(tone(tones, lie < 0.0 ? -1.25 : 0.55, FRONT), new double[] {x, y, z - deep, x + a[0] * wide * table, y + a[1] * tall * table, z - deep,
                x + b[0] * wide * table, y + b[1] * tall * table, z - deep, x + c[0] * wide * table, y + c[1] * tall * table, z - deep}, FRONT);
        }
    }

    /** A stone in its setting: a rim of metal about it, {@code rim} broad. */
    void set(int[] metal, int[] tones, double[][] outline, double x, double y, double z, double wide, double tall, double deep, double rim) {
        this.plate(metal, outline, x, y, z, wide + rim, tall + rim, deep * 0.45);
        this.stone(tones, outline, x, y, z - deep * 0.45, wide, tall, deep * 0.75, 0.58);
    }

    /** A flat piece of metal cut along {@code outline}, {@code thick} deep, its edge bevelled. */
    void plate(int[] tones, double[][] outline, double x, double y, double z, double wide, double tall, double thick) {
        int n = outline.length;
        for (int i = 0; i < n; i++) {
            double[] a = outline[i];
            double[] b = outline[(i + 1) % n];
            this.tone(tones, 0, new double[] {x + a[0] * wide, y + a[1] * tall, z, x + b[0] * wide, y + b[1] * tall, z,
                x + b[0] * wide * 0.88, y + b[1] * tall * 0.88, z - thick, x + a[0] * wide * 0.88, y + a[1] * tall * 0.88, z - thick}, x, y, z + thick * 0.3);
        }
                int rgb = tone(tones, 0.2, FRONT);
        for (int i = 0; i < n; i += 2) {
            double[] a = outline[i];
            double[] b = outline[(i + 1) % n];
            double[] c = outline[(i + 2) % n];
            this.lay(rgb, new double[] {x, y, z - thick, x + a[0] * wide * 0.88, y + a[1] * tall * 0.88, z - thick, x + b[0] * wide * 0.88, y + b[1] * tall * 0.88, z - thick,
                x + c[0] * wide * 0.88, y + c[1] * tall * 0.88, z - thick}, FRONT);
        }
    }

    /** A rod along {@code way} (points), thick {@code r} there and {@code r1} at its end, four sided; {@code twist}: its tones wind round it like a rope's. */
    void rod(int[] tones, double[][] way, double r, double r1, boolean twist) {
        double[] side = null;
        double[][] before = null;
        for (int i = 0; i < way.length; i++) {
            double[] a = way[Math.max(0, i - 1)];
            double[] b = way[Math.min(way.length - 1, i + 1)];
            double[] u = unit(b[0] - a[0], b[1] - a[1], b[2] - a[2]);
            double[] s = side == null ? Math.abs(u[2]) < 0.8 ? new double[] {0, 0, -1} : new double[] {0, -1, 0} : side;
            double d = s[0] * u[0] + s[1] * u[1] + s[2] * u[2];
            s = unit(s[0] - u[0] * d, s[1] - u[1] * d, s[2] - u[2] * d);
            side = s;
            double[] t = {u[1] * s[2] - u[2] * s[1], u[2] * s[0] - u[0] * s[2], u[0] * s[1] - u[1] * s[0]};
            double k = way.length < 2 ? r : r + (r1 - r) * i / (way.length - 1);
            double[][] ring = new double[4][];
            for (int c = 0; c < 4; c++) {
                double cs = (c == 0 || c == 3 ? 1 : -1) * 0.72 * k;
                double ct = (c < 2 ? 1 : -1) * 0.72 * k;
                ring[c] = new double[] {way[i][0] + s[0] * cs + t[0] * ct, way[i][1] + s[1] * cs + t[1] * ct, way[i][2] + s[2] * cs + t[2] * ct};
            }
            if (before != null) {
                double[] p = way[i - 1];
                double[] q = way[i];
                for (int c = 0; c < 4; c++) {
                    double[] e = before[c];
                    double[] g = before[(c + 1) % 4];
                    double[] h = ring[(c + 1) % 4];
                    double[] j = ring[c];
                    this.tone(tones, twist ? (i + c) % 2 == 0 ? -0.5 : 0.8 : 0.0, new double[] {e[0], e[1], e[2], g[0], g[1], g[2], h[0], h[1], h[2], j[0], j[1], j[2]},
                        (p[0] + q[0]) / 2, (p[1] + q[1]) / 2, (p[2] + q[2]) / 2);
                }
            }
            before = ring;
        }
    }

    /**
     * A round hoop about (0, {@code middle}), {@code wide} and {@code tall} from its middle to its tube's: the tube {@code thin} at the top and {@code fat} at
     * the bottom, {@code n} pieces round and {@code m} about, a polished tone of its own on every one.
     */
    void hoop(int[] tones, double by, double middle, double wide, double tall, double thin, double fat, int n, int m) {
        double[][][] at = new double[n][m][];
        double[][] core = new double[n][];
        for (int i = 0; i < n; i++) {
            double a = 2.0 * Math.PI * i / n;
            double sin = Math.sin(a);
            double cos = Math.cos(a);
            double r = thin + (fat - thin) * Math.pow(0.5 - 0.5 * cos, 0.8);
            core[i] = new double[] {sin * wide, middle - cos * tall, 0.0};
            double[] out = unit(sin / wide, -cos / tall, 0.0);
            for (int k = 0; k < m; k++) {
                double b = 2.0 * Math.PI * (k + 0.5) / m;
                at[i][k] = new double[] {core[i][0] + out[0] * Math.cos(b) * r, core[i][1] + out[1] * Math.cos(b) * r, -Math.sin(b) * r};
            }
        }
        for (int i = 0; i < n; i++) {
            int j = (i + 1) % n;
            for (int k = 0; k < m; k++) {
                double[] a = at[i][k];
                double[] b = at[i][(k + 1) % m];
                double[] c = at[j][(k + 1) % m];
                double[] d = at[j][k];
                this.tone(tones, by, new double[] {a[0], a[1], a[2], b[0], b[1], b[2], c[0], c[1], c[2], d[0], d[1], d[2]},
                    (core[i][0] + core[j][0]) / 2, (core[i][1] + core[j][1]) / 2, 0.0);
            }
        }
    }

    /** A whole pearl, fine enough to look round: warm where the light falls, rose in its shadow, its spark towards whoever looks. */
    void orb(int[] tones, double by, double x, double y, double z, double r) {
        int round = 12;
        int bands = 7;
        Smith soft = new Smith(this.to == null ? null : (rgb, p, nx, ny, nz) -> this.to.face(rgb | JewelMesh.SOFT, p, nx, ny, nz), this.f, this.mark);
        for (int b = 0; b < bands; b++) {
            double v0 = -Math.cos(Math.PI * b / bands) * r;
            double v1 = -Math.cos(Math.PI * (b + 1) / bands) * r;
            double w0 = Math.sin(Math.PI * b / bands) * r;
            double w1 = Math.sin(Math.PI * (b + 1) / bands) * r;
            for (int i = 0; i < round; i++) {
                double a = 2.0 * Math.PI * (i + 0.5) / round;
                double c = 2.0 * Math.PI * (i + 1.5) / round;
                soft.tone(tones, by, new double[] {x + w0 * Math.sin(a), y + v0, z - w0 * Math.cos(a), x + w0 * Math.sin(c), y + v0, z - w0 * Math.cos(c),
                    x + w1 * Math.sin(c), y + v1, z - w1 * Math.cos(c), x + w1 * Math.sin(a), y + v1, z - w1 * Math.cos(a)}, x, y, z);
            }
        }
        // the spark: a small bright window high on the side, before and behind
        for (int s = -1; s <= 1; s += 2) {
            Smith at = soft.at(x, y, z).turn(1, s * 0.75).turn(0, -0.55);
            double e = r * 0.13;
            double d = -r * 1.004;
            at.lay(tones[0], new double[] {-e, -e * 1.3, d, e, -e * 1.3, d, e, e * 1.3, d, -e, e * 1.3, d}, new double[] {0, 1, 0});
        }
    }

    /** A cup of thin metal open downwards, {@code wide} below and {@code neck} above, {@code tall}, with {@code n} petals over the edge. */
    void cap(int[] tones, double by, double x, double y, double z, double neck, double wide, double tall, int n) {
        double[] h = {0.0, 0.45 * tall, tall};
        double[] w = {neck, 0.72 * wide, wide};
        for (int b = 0; b < 2; b++) {
            for (int i = 0; i < n; i++) {
                double a = 2.0 * Math.PI * i / n;
                double c = 2.0 * Math.PI * (i + 1) / n;
                this.tone(tones, by + (i % 2 == 0 ? -0.25 : 0.25), new double[] {x + w[b] * Math.sin(a), y + h[b], z - w[b] * Math.cos(a), x + w[b] * Math.sin(c), y + h[b], z - w[b] * Math.cos(c),
                    x + w[b + 1] * Math.sin(c), y + h[b + 1], z - w[b + 1] * Math.cos(c), x + w[b + 1] * Math.sin(a), y + h[b + 1], z - w[b + 1] * Math.cos(a)}, x, y + tall / 2, z);
            }
        }
        for (int i = 0; i < n; i++) {
            double a = 2.0 * Math.PI * i / n;
            double c = 2.0 * Math.PI * (i + 1) / n;
            double m = (a + c) / 2;
            double k = wide * 0.985;
            double[] tip = {x + k * 1.02 * Math.sin(m), y + tall * 1.75, z - k * 1.02 * Math.cos(m)};
            this.tone(tones, by + 0.1, new double[] {x + wide * Math.sin(a), y + tall, z - wide * Math.cos(a), x + wide * Math.sin(c), y + tall, z - wide * Math.cos(c),
                tip[0], tip[1], tip[2], tip[0], tip[1], tip[2]}, x, y + tall, z);
        }
    }

    /** A leaf, a feather or a flame's tongue: from (0, 0) {@code tall} up, {@code wide} at its broadest, folded along its middle. */
    void leaf(int[] tones, double wide, double tall, double fold) {
        for (int s = -1; s <= 1; s += 2) {
            this.tone(tones, s < 0 ? -0.5 : 0.6, new double[] {0, 0, 0, s * wide, -tall * 0.42, fold, 0, -tall, 0, 0, -tall * 0.42, -fold}, 0, -tall * 0.42, fold * 4.0);
        }
    }

    /** A crystal, a fang or a spike hanging {@code tall} down from (0, 0), {@code wide} to each side, drawn to a point; {@code bow}: how far it curves aside. */
    void fang(int[] tones, double wide, double tall, double bow) {
        double[][] at = {{0.0, 1.0}, {0.45, 0.82}, {1.0, 0.0}};
        for (int i = 0; i < 2; i++) {
            double y0 = at[i][0] * tall;
            double y1 = at[i + 1][0] * tall;
            double w0 = at[i][1] * wide;
            double w1 = at[i + 1][1] * wide;
            double b0 = bow * at[i][0] * at[i][0];
            double b1 = bow * at[i + 1][0] * at[i + 1][0];
            for (int s = -1; s <= 1; s += 2) {
                this.tone(tones, s < 0 ? -0.4 : 0.5, new double[] {b0 + s * w0, y0, 0, b0, y0, -w0 * 0.9, b1, y1, -w1 * 0.9, b1 + s * w1, y1, 0}, b0, (y0 + y1) / 2, w0);
            }
        }
    }

    /** Where {@code s} is (model pixels), into {@code out}. */
    static void where(Smith s, double[] out) {
        System.arraycopy(s.f, 0, out, 0, 3);
    }

    static double[] unit(double x, double y, double z) {
        double l = Math.max(1.0E-9, Math.sqrt(x * x + y * y + z * z));
        return new double[] {x / l, y / l, z / l};
    }

    // ---------------------------------------------------------------------------------------------------------------- outlines

    /** A circle of {@code n} points, the first at the top. */
    static double[][] round(int n) {
        double[][] out = new double[n][];
        for (int i = 0; i < n; i++) {
            double a = 2.0 * Math.PI * i / n;
            out[i] = new double[] {Math.sin(a), -Math.cos(a)};
        }
        return out;
    }

    static final double[][] ROUND = round(8);
    static final double[][] DISC = round(12);
    /** A link of a chain. */
    static final double[][] LINK = {{-0.55, -1}, {0.55, -1}, {1, -0.5}, {1, 0.5}, {0.55, 1}, {-0.55, 1}, {-1, 0.5}, {-1, -0.5}};
    static final double[][] LOZENGE = {{0, -1}, {0.5, -0.5}, {1, 0}, {0.5, 0.5}, {0, 1}, {-0.5, 0.5}, {-1, 0}, {-0.5, -0.5}};
    /** A square stone with its corners cut. */
    static final double[][] CUT = {{-0.62, -1}, {0.62, -1}, {1, -0.62}, {1, 0.62}, {0.62, 1}, {-0.62, 1}, {-1, 0.62}, {-1, -0.62}};
    static final double[][] PEAR = {{0, -1}, {0.42, -0.35}, {0.8, 0.25}, {0.62, 0.78}, {0, 1}, {-0.62, 0.78}, {-0.8, 0.25}, {-0.42, -0.35}};
    static final double[][] HEART = {{0, -0.55}, {0.42, -0.95}, {0.9, -0.72}, {0.95, -0.15}, {0.5, 0.45}, {0, 1}, {-0.5, 0.45}, {-0.95, -0.15}, {-0.9, -0.72}, {-0.42, -0.95}};
}
