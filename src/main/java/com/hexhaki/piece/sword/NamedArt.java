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
package com.hexhaki.piece.sword;

import com.hexhaki.piece.dragon.FireMesh;

/**
 * How each named edge looks (pure, drawn by client/sword/SwordFx; the rules: {@link NamedEdge}): solid bodies in the air round whoever it is
 * for, grown, held and gone within {@link NamedEdge#SEEN} ticks. Nothing of it runs along the floor, and only the phoenix and the dragon burn.
 */
public final class NamedArt {
    /** Blocks round the eye that stay clear of it. */
    static final double NEAR = 0.95;

    private NamedArt() {
    }

    /** Where it stands: the feet of whoever it is for (from the eye), half their breadth, their height, and the way the cut went (level, unit). */
    public record Body(double x, double y, double z, double half, double high, double dx, double dz) {
        double chest() {
            return this.y + this.high * 0.55;
        }
    }

    public static void draw(FireMesh.Sink all, NamedEdge edge, Body b, double age, int seed) {
        if (age < 0.0 || age >= NamedEdge.SEEN) {
            return;
        }
        FireMesh.Sink out = (xyz, argb) -> {
            for (int i = 0; i < 12; i += 3) {
                if (xyz[i] * xyz[i] + xyz[i + 1] * xyz[i + 1] + xyz[i + 2] * xyz[i + 2] < NEAR * NEAR) {
                    return; // whoever it stands round sees past it: nothing of it lies on their own eye
                }
            }
            all.quad(xyz, argb);
        };
        switch (edge) {
            case ECLIPSE -> eclipse(out, b, age, seed);
            case SHATTERGLASS -> glass(out, b, age, seed);
            case RED_MOON -> moon(out, b, age, seed);
            case FALLING_STARS -> stars(out, b, age, seed);
            case RIBCAGE -> ribs(out, b, age, seed);
            case REBIRTH -> wings(out, b, age, seed);
            case BLACK_CROSS -> cross(out, b, age, seed);
            case CRIMSON_WAKE -> wake(out, b, age, seed);
            case BAMBOO_GROVE -> bamboo(out, b, age, seed);
            case SEA_KINGS_COIL -> coil(out, b, age, seed);
            case A_THOUSAND_WISHES -> petals(out, b, age, seed);
            case DAYBREAK -> sun(out, b, age, seed);
            case KNEEL -> crown(out, b, age, seed);
            case DRAGONS_JAWS -> jaws(out, b, age, seed);
            case CLOUDBREAK -> compass(out, b, age, seed);
            case TALONS -> talons(out, b, age, seed);
            case IRON_THORNS -> thorns(out, b, age, seed);
            case GATHERING_CLOUDS -> clouds(out, b, age, seed);
            case LATE_BLOSSOM -> blossom(out, b, age, seed);
        }
    }

    // ------------------------------------------------------------------------------------------------------------- the solids
    private static double clamp(double v) {
        return Math.max(0.0, Math.min(1.0, v));
    }

    private static double smooth(double from, double to, double v) {
        double u = clamp((v - from) / (to - from));
        return u * u * (3.0 - 2.0 * u);
    }

    /** Out fast, slowing into its place. */
    private static double out(double from, double to, double v) {
        double u = 1.0 - clamp((v - from) / (to - from));
        return 1.0 - u * u * u;
    }

    private static double r(int seed, int i) {
        return FireMesh.rand(seed, i);
    }

    /** The light on a face that looks to (nx, ny, nz): from above and a little from one side. */
    private static double lit(double nx, double ny, double nz) {
        return clamp(0.5 + 0.38 * ny + 0.2 * nx - 0.14 * nz);
    }

    /**
     * A spike with {@code sides} flat faces, its foot at (x, y, z), its point {@code length} along (ux, uy, uz), widest ({@code wide}) at
     * {@code belly} of its length: crystal, bone, thorn, ray or claw.
     */
    private static void spike(FireMesh.Sink out, double x, double y, double z, double ux, double uy, double uz, double length, double wide, double belly, int sides, int light, int dark,
                              double alpha) {
        double l = Math.sqrt(ux * ux + uy * uy + uz * uz);
        if (alpha < 0.01 || length < 0.01 || l < 1.0E-6) {
            return;
        }
        ux /= l;
        uy /= l;
        uz /= l;
        double[] b = new double[6];
        FireMesh.basis(ux, uy, uz, b);
        double mx = x + ux * length * belly;
        double my = y + uy * length * belly;
        double mz = z + uz * length * belly;
        double tx = x + ux * length;
        double ty = y + uy * length;
        double tz = z + uz * length;
        for (int i = 0; i < sides; i++) {
            double p = Math.PI * 2.0 * i / sides;
            double q = Math.PI * 2.0 * (i + 1) / sides;
            double h = (p + q) * 0.5;
            double nx = b[0] * Math.cos(h) + b[3] * Math.sin(h);
            double ny = b[1] * Math.cos(h) + b[4] * Math.sin(h);
            double nz = b[2] * Math.cos(h) + b[5] * Math.sin(h);
            int c = FireMesh.argb(alpha, FireMesh.mix(dark, light, lit(nx, ny, nz)));
            int tip = FireMesh.argb(alpha, FireMesh.mix(dark, light, clamp(lit(nx, ny, nz) + 0.25)));
            double ax = mx + (b[0] * Math.cos(p) + b[3] * Math.sin(p)) * wide;
            double ay = my + (b[1] * Math.cos(p) + b[4] * Math.sin(p)) * wide;
            double az = mz + (b[2] * Math.cos(p) + b[5] * Math.sin(p)) * wide;
            double cx = mx + (b[0] * Math.cos(q) + b[3] * Math.sin(q)) * wide;
            double cy = my + (b[1] * Math.cos(q) + b[4] * Math.sin(q)) * wide;
            double cz = mz + (b[2] * Math.cos(q) + b[5] * Math.sin(q)) * wide;
            FireMesh.quad(out, ax, ay, az, c, cx, cy, cz, c, tx, ty, tz, tip, tx, ty, tz, tip);
            FireMesh.quad(out, cx, cy, cz, c, ax, ay, az, c, x, y, z, c, x, y, z, c);
        }
    }

    /** A leaf, a petal or a feather: two halves folded a little along its rib, from (x, y, z) along (ux, uy, uz), {@code (sx, sy, sz)} its breadth's way. */
    private static void leaf(FireMesh.Sink out, double x, double y, double z, double ux, double uy, double uz, double sx, double sy, double sz, double length, double wide, int light, int dark,
                             double alpha) {
        if (alpha < 0.01 || length < 0.01) {
            return;
        }
        double nx = uy * sz - uz * sy;
        double ny = uz * sx - ux * sz;
        double nz = ux * sy - uy * sx;
        double mx = x + ux * length * 0.45 + nx * wide * 0.22;
        double my = y + uy * length * 0.45 + ny * wide * 0.22;
        double mz = z + uz * length * 0.45 + nz * wide * 0.22;
        for (int e = -1; e <= 1; e += 2) {
            int c = FireMesh.argb(alpha, FireMesh.mix(dark, light, e > 0 ? 0.95 : 0.45));
            int d = FireMesh.argb(alpha, FireMesh.mix(dark, light, e > 0 ? 0.7 : 0.2));
            FireMesh.quad(out, x, y, z, d, x + ux * length * 0.5 + sx * wide * e, y + uy * length * 0.5 + sy * wide * e, z + uz * length * 0.5 + sz * wide * e, c, x + ux * length, y + uy * length, z + uz * length,
                c, mx, my, mz, d);
        }
    }

    /** A bent bar through {@code p} ({x, y, z, half its thickness}), {@code sides} faces round it. */
    private static void bar(FireMesh.Sink out, double[][] p, int sides, int light, int dark, double alpha) {
        if (alpha < 0.01 || p.length < 2) {
            return;
        }
        double[][] was = null;
        double[][] ways = null;
        for (int i = 0; i < p.length; i++) {
            double[] a = p[Math.max(0, i - 1)];
            double[] c = p[Math.min(p.length - 1, i + 1)];
            double ux = c[0] - a[0];
            double uy = c[1] - a[1];
            double uz = c[2] - a[2];
            double l = Math.sqrt(ux * ux + uy * uy + uz * uz);
            double[] b = new double[6];
            if (l < 1.0E-5) {
                FireMesh.basis(0.0, 1.0, 0.0, b); // not grown yet: all of it in one place, with no way of its own
            } else {
                FireMesh.basis(ux / l, uy / l, uz / l, b);
            }
            double[][] now = new double[sides][];
            double[][] way = new double[sides][];
            for (int k = 0; k < sides; k++) {
                double t = Math.PI * 2.0 * k / sides;
                double nx = b[0] * Math.cos(t) + b[3] * Math.sin(t);
                double ny = b[1] * Math.cos(t) + b[4] * Math.sin(t);
                double nz = b[2] * Math.cos(t) + b[5] * Math.sin(t);
                way[k] = new double[] {nx, ny, nz};
                now[k] = new double[] {p[i][0] + nx * p[i][3], p[i][1] + ny * p[i][3], p[i][2] + nz * p[i][3]};
            }
            if (was != null) {
                for (int k = 0; k < sides; k++) {
                    int n = (k + 1) % sides;
                    int ca = FireMesh.argb(alpha, FireMesh.mix(dark, light, lit(ways[k][0], ways[k][1], ways[k][2])));
                    int cb = FireMesh.argb(alpha, FireMesh.mix(dark, light, lit(ways[n][0], ways[n][1], ways[n][2])));
                    int cc = FireMesh.argb(alpha, FireMesh.mix(dark, light, lit(way[n][0], way[n][1], way[n][2])));
                    int cd = FireMesh.argb(alpha, FireMesh.mix(dark, light, lit(way[k][0], way[k][1], way[k][2])));
                    FireMesh.quad(out, was[k][0], was[k][1], was[k][2], ca, was[n][0], was[n][1], was[n][2], cb, now[n][0], now[n][1], now[n][2], cc, now[k][0], now[k][1], now[k][2], cd);
                }
            }
            was = now;
            ways = way;
        }
    }

    /** A star with four long points and four short. */
    private static void star(FireMesh.Sink out, double x, double y, double z, double size, double turn, int light, int dark, double alpha) {
        for (int i = 0; i < 8; i++) {
            double a = turn + Math.PI * i / 4.0;
            double s = i % 2 == 0 ? size : size * 0.45;
            spike(out, x, y, z, Math.cos(a), Math.sin(a), Math.sin(a * 2.0) * 0.12, s, size * 0.13, 0.12, 4, light, dark, alpha);
        }
        spike(out, x, y, z, 0, 0, 1, size * 0.4, size * 0.13, 0.12, 4, light, dark, alpha);
        spike(out, x, y, z, 0, 0, -1, size * 0.4, size * 0.13, 0.12, 4, light, dark, alpha);
    }

    /** What is left of something solid: {@code n} pieces of it thrown out from its middle and falling, {@code t} ticks after it broke. */
    private static void pieces(FireMesh.Sink out, double x, double y, double z, double wide, double high, int n, double size, double t, int seed, int rgb, double speed) {
        if (t <= 0.0) {
            return;
        }
        double alpha = 1.0 - smooth(5.0, 11.0, t);
        for (int i = 0; i < n; i++) {
            double a = Math.PI * 2.0 * (i + r(seed, 300 + i)) / n;
            double far = wide * (0.6 + 0.6 * r(seed, 340 + i)) + speed * (0.6 + 0.8 * r(seed, 380 + i)) * (1.0 - Math.pow(0.8, t)) / 0.2;
            double up = (r(seed, 420 + i) - 0.5) * high + 0.12 * (r(seed, 460 + i) + 0.2) * t - 0.022 * t * t;
            FireMesh.shard(out, x + Math.cos(a) * far, y + up, z + Math.sin(a) * far, size * (0.5 + 0.9 * r(seed, 500 + i)), t * (0.2 + 0.3 * r(seed, 540 + i)), seed + i, rgb, alpha);
        }
    }

    /** Which way is to whoever looks, level; for the one it stands round, the way the cut came from. */
    private static double[] facing(Body b) {
        double l = Math.hypot(b.x, b.z);
        return l < 0.8 ? new double[] {-b.dx, -b.dz} : new double[] {-b.x / l, -b.z / l};
    }

    // ------------------------------------------------------------------------------------------------------------- one to a blade
    private static void eclipse(FireMesh.Sink out, Body b, double age, int seed) {
        double open = out(0.0, 6.0, age) * (1.0 - smooth(23.0, 30.0, age));
        double[] f = facing(b);
        double size = (0.5 + b.high * 0.3) * open;
        double x = b.x - f[0] * (b.half + 0.35 + size);
        double y = b.y + b.high * 0.8;
        double z = b.z - f[1] * (b.half + 0.35 + size);
        // the corona behind, long and short rays by turns, the dark disc before them
        for (int i = 0; i < 18; i++) {
            double a = Math.PI * 2.0 * i / 18 + age * 0.012;
            double far = size * (i % 3 == 0 ? 0.95 : 0.5) * (0.85 + 0.15 * Math.sin(age * 0.5 + i * 2.0));
            double wx = -f[1] * Math.cos(a);
            double wz = f[0] * Math.cos(a);
            double wy = Math.sin(a);
            spike(out, x + wx * size * 0.9, y + wy * size * 0.9, z + wz * size * 0.9, wx, wy, wz, far, size * 0.09, 0.15, 4, 0xFFF4DC, i % 3 == 0 ? 0xC99AF0 : 0x8E5BC4, 0.9 * open);
        }
        FireMesh.ring(out, x, y, z, f[0], 0, f[1], size * 1.02, size * 0.2, 0.0, 0xF3E2FF, 0.9 * open);
        FireMesh.cloud(out, x, y, z, size, 0.0, 0x1A1424, 0x0D0A14, 0x040306, open, 0.0, seed);
        for (int i = 0; i < 14; i++) {
            double t = (age * 0.06 + r(seed, i)) % 1.0;
            double a = Math.PI * 2.0 * r(seed, 40 + i);
            double far = size * 2.6 * (1.0 - t) + size * 0.8;
            double px = -f[1] * Math.cos(a);
            double pz = f[0] * Math.cos(a);
            FireMesh.streak(out, x + px * far, y + Math.sin(a) * far, z + pz * far, -px, -Math.sin(a), -pz, 0.34, 0.022, 0xC9A6EE, Math.sin(Math.PI * t) * open);
        }
    }

    private static void glass(FireMesh.Sink out, Body b, double age, int seed) {
        double broke = age - 17.0;
        double y = b.chest();
        if (broke < 0.0) {
            // the cut itself, a crescent pane of glass standing across the breast on the side it came from, in facets
            double grown = out(0.0, 3.0, age);
            double cx = b.x - b.dx * (b.half + 0.3);
            double cz = b.z - b.dz * (b.half + 0.3);
            int n = 10;
            double[][] outer = new double[n + 1][];
            double[][] inner = new double[n + 1][];
            for (int i = 0; i <= n; i++) {
                double a = Math.toRadians(-78 + 156.0 * i / n * grown);
                double wide = Math.sin(Math.PI * i / n);
                double across = 1.75 * Math.sin(a);
                double bow = 0.95 * Math.cos(a) - 0.35;
                double q = bow - 0.62 * wide;
                double lean = 0.5; // the way a cut from the shoulder falls
                outer[i] = pane(b, cx, cz, across * (1.0 + 0.05 * r(seed, i)), bow * (1.0 + 0.08 * r(seed, 10 + i)), lean, y);
                inner[i] = pane(b, cx, cz, across * 0.94, q, lean, y);
            }
            for (int i = 0; i < n; i++) {
                int c = FireMesh.argb(0.6, FireMesh.mix(0x6EBDE6, 0xF4FCFF, r(seed, 20 + i)));
                int d = FireMesh.argb(0.8, FireMesh.mix(0xBCE6F8, 0xFFFFFF, r(seed, 40 + i)));
                double[] p = outer[i];
                double[] q = outer[i + 1];
                double[] u = inner[i + 1];
                double[] t = inner[i];
                FireMesh.quad(out, p[0], p[1], p[2], d, q[0], q[1], q[2], d, u[0], u[1], u[2], c, u[0], u[1], u[2], c);
                FireMesh.quad(out, p[0], p[1], p[2], c, u[0], u[1], u[2], d, t[0], t[1], t[2], c, t[0], t[1], t[2], c);
            }
            bar(out, outer, 4, 0xFFFFFF, 0xA6DCF4, 0.95);
            // and ice shut round whoever it met
            for (int i = 0; i < 13; i++) {
                double a = Math.PI * 2.0 * (i + 0.5 * r(seed, 60 + i)) / 13;
                double grow = out(1.0 + 0.25 * i % 3, 6.0, age);
                double tall = b.high * (0.45 + 0.6 * r(seed, 80 + i)) * grow;
                double foot = b.half + 0.16 + 0.12 * (i % 2);
                spike(out, b.x + Math.cos(a) * foot, b.y - 0.05, b.z + Math.sin(a) * foot, Math.cos(a) * (0.12 + 0.3 * r(seed, 100 + i)), 1.0, Math.sin(a) * (0.12 + 0.3 * r(seed, 100 + i)), tall,
                    0.12 + 0.1 * r(seed, 120 + i), 0.3, 6, 0xF6FDFF, 0x58A9D8, 0.8);
            }
        } else {
            // splinters, long and flat, turning as they fall
            for (int i = 0; i < 34; i++) {
                double a = Math.PI * 2.0 * (i + r(seed, 200 + i)) / 34;
                double far = b.half + 0.2 + 0.16 * (0.6 + 0.9 * r(seed, 240 + i)) * (1.0 - Math.pow(0.82, broke)) / 0.18;
                double up = b.high * (r(seed, 280 + i) * 1.1 - 0.1) + 0.1 * broke * r(seed, 320 + i) - 0.024 * broke * broke;
                double t = broke * (0.25 + 0.35 * r(seed, 360 + i)) + i;
                leaf(out, b.x + Math.cos(a) * far, b.y + up, b.z + Math.sin(a) * far, Math.cos(t), Math.sin(t), 0.3 * Math.sin(i), -Math.sin(t), Math.cos(t), 0.3, 0.2 + 0.36 * r(seed, 400 + i),
                    0.05 + 0.07 * r(seed, 440 + i), 0xFFFFFF, 0x74BFE6, 0.9 * (1.0 - smooth(6.0, 12.0, broke)));
            }
            for (int i = 0; i < 16; i++) {
                double a = Math.PI * 2.0 * r(seed, 140 + i);
                double up = r(seed, 160 + i) * 2.0 - 0.8;
                double far = b.half + 0.3 + broke * 0.22 * (0.6 + r(seed, 180 + i));
                FireMesh.streak(out, b.x + Math.cos(a) * far, y + up * far * 0.6, b.z + Math.sin(a) * far, Math.cos(a), up * 0.6, Math.sin(a), 0.36, 0.024, 0xDDF4FF, 1.0 - smooth(3.0, 9.0, broke));
            }
            FireMesh.ring(out, b.x, y, b.z, b.dx, 0, b.dz, b.half + 0.4 + 1.6 * out(0.0, 8.0, broke), 0.2, 0.05, 0xE6F8FF, 0.7 * (1.0 - smooth(2.0, 8.0, broke)));
        }
    }

    /** A place on the glass: so far across the cut and up in it, leaned. */
    private static double[] pane(Body b, double x, double z, double across, double up, double lean, double y) {
        double c = Math.cos(lean);
        double w = Math.sin(lean);
        double side = across * c + up * w;
        return new double[] {x - b.dz * side, y + up * c - across * w, z + b.dx * side, 0.022};
    }

    private static void moon(FireMesh.Sink out, Body b, double age, int seed) {
        double[] f = facing(b);
        double rise = out(0.0, 9.0, age);
        double gone = 1.0 - smooth(23.0, 30.0, age);
        double size = (0.75 + 0.35 * b.high) * (0.55 + 0.45 * rise);
        double x = b.x - f[0] * (b.half + 0.6 + size);
        double y = b.y + b.high * (0.35 + 0.65 * rise);
        double z = b.z - f[1] * (b.half + 0.6 + size);
        FireMesh.shell(out, x, y, z, size * 1.65, 0xE02A2A, 0.34 * gone, 0.0);
        FireMesh.cloud(out, x, y, z, size, 0.14, 0xF05A48, 0xC22A2C, 0x741420, gone, 2.0, seed);
        for (int i = 0; i < 3; i++) {
            double t = out(2.0 + 2.0 * i, 12.0 + 3.0 * i, age);
            FireMesh.ring(out, x, y, z, f[0], 0, f[1], size * (1.05 + 0.7 * t), size * 0.09, 0.0, 0xFF8A78, 0.7 * (1.0 - t) * gone);
        }
        for (int i = 0; i < 12; i++) {
            double a = Math.PI * 2.0 * i / 12 + r(seed, i);
            double far = size * (1.25 + 0.5 * r(seed, 20 + i));
            double fall = ((age * 0.03 + r(seed, 40 + i)) % 1.0) * 1.2;
            double px = -f[1] * Math.cos(a) * far;
            double pz = f[0] * Math.cos(a) * far;
            spike(out, x + px, y + Math.sin(a) * far * 0.8 + 0.4 - fall, z + pz, 0, -1, 0, 0.2, 0.045, 0.7, 5, 0xFF6A5A, 0x8E1420, gone * rise * Math.sin(Math.PI * Math.min(1.0, fall / 1.2)));
        }
    }

    private static void stars(FireMesh.Sink out, Body b, double age, int seed) {
        for (int i = 0; i < 8; i++) {
            double t = age - i * 1.5;
            if (t < 0.0) {
                continue;
            }
            double a = Math.PI * 2.0 * (i * 0.382 + 0.2 * r(seed, i));
            double far = b.half + 0.5 + 0.5 * r(seed, 20 + i);
            double fall = clamp(t / 6.0);
            double lean = 1.6 * (1.0 - fall);
            double x = b.x + Math.cos(a) * far - b.dx * lean;
            double z = b.z + Math.sin(a) * far - b.dz * lean;
            double y = b.y + b.high * (0.25 + 0.6 * r(seed, 90 + i)) + (b.high + 2.4) * (1.0 - fall * fall);
            double size = 0.34 + 0.16 * r(seed, 40 + i);
            if (fall < 1.0) {
                star(out, x, y, z, size, t * 0.5, 0xFFFFFF, 0x8FC4FF, 1.0);
                FireMesh.streak(out, x - b.dx * 0.4, y + 0.75, z - b.dz * 0.4, b.dx * 0.4, -1.0, b.dz * 0.4, 1.5, 0.06, 0x9CD0FF, 0.9);
            } else {
                double q = t - 6.0;
                star(out, x, y, z, size * (1.0 + 0.7 * out(0.0, 4.0, q)) * (1.0 - smooth(4.0, 11.0, q)), 0.4 * i, 0xFFFFFF, 0x8FC4FF, 1.0 - smooth(6.0, 11.0, q));
                FireMesh.ring(out, x, y, z, 0, 1, 0, 0.15 + 0.85 * out(0.0, 6.0, q), 0.12, 0.08, 0xBFE0FF, 0.8 * (1.0 - smooth(1.0, 7.0, q)));
                for (int k = 0; k < 5; k++) {
                    double w = Math.PI * 2.0 * (k + r(seed, 60 + i * 5 + k)) / 5;
                    double go = 0.2 + 0.14 * q;
                    FireMesh.streak(out, x + Math.cos(w) * go, y + 0.16 * q - 0.02 * q * q, z + Math.sin(w) * go, Math.cos(w), 1.0 - 0.25 * q, Math.sin(w), 0.22, 0.018, 0xBFE0FF, 1.0 - smooth(3.0, 8.0, q));
                }
            }
        }
    }

    private static void ribs(FireMesh.Sink out, Body b, double age, int seed) {
        double broke = age - 20.0;
        if (broke >= 0.0) {
            pieces(out, b.x, b.y + b.high * 0.6, b.z, b.half + 0.55, b.high * 1.2, 30, 0.2, broke, seed, 0xE8DCC0, 0.1);
            return;
        }
        double shut = out(0.0, 6.0, age);
        for (int row = 0; row < 4; row++) {
            double base = b.y + b.high * (0.06 + 0.27 * row);
            double wide = b.half + (0.62 - 0.05 * row);
            for (int e = -1; e <= 1; e += 2) {
                double[][] p = new double[9][];
                for (int i = 0; i <= 8; i++) {
                    double t = i / 8.0 * shut;
                    double a = Math.PI * (1.0 - 0.94 * t); // from the spine at the back round to the breast
                    double fx = -Math.cos(a) * b.dx * 1.0 - e * Math.sin(a) * b.dz;
                    double fz = -Math.cos(a) * b.dz * 1.0 + e * Math.sin(a) * b.dx;
                    p[i] = new double[] {b.x - fx * wide, base + 0.34 * Math.sin(Math.PI * t) + 0.16 * t, b.z - fz * wide, 0.085 * (1.0 - 0.72 * i / 8.0) + 0.012};
                }
                bar(out, p, 6, 0xFBF4E2, 0x9C8660, 1.0);
            }
        }
        // the spine they hang from, with its knots
        double sx = b.x + b.dx * (b.half + 0.62);
        double sz = b.z + b.dz * (b.half + 0.62);
        for (int i = 0; i < 9; i++) {
            double y = b.y + b.high * 0.13 * i;
            double g = out(0.4 * i, 4.0 + 0.4 * i, age);
            spike(out, sx, y, sz, 0, 1, 0, 0.3 * g, 0.12, 0.5, 6, 0xFBF4E2, 0x8A7450, 1.0);
            spike(out, sx, y + 0.12, sz, b.dx, 0.35, b.dz, 0.34 * g, 0.06, 0.2, 5, 0xF4E9CC, 0x8A7450, 1.0);
        }
    }

    private static void wings(FireMesh.Sink out, Body b, double age, int seed) {
        double open = out(0.0, 9.0, age);
        double gone = 1.0 - smooth(22.0, 30.0, age);
        double beat = 0.16 * Math.sin(Math.max(0.0, age - 8.0) * 0.32);
        double y = b.y + b.high * 0.72;
        for (int e = -1; e <= 1; e += 2) {
            double sx = -b.dz * e;
            double sz = b.dx * e;
            // the arm of the wing, an arch of full flames from the shoulder to the tip, and under each of them its feathers: broad flames
            // whose tongues hang down, the longest in the middle
            for (int i = 0; i < 5; i++) {
                double t = (i + 0.6) / 5.0;
                double far = b.half * 0.8 + 1.95 * t * open;
                double up = (0.95 * Math.sin(t * 2.25) + beat * 2.2 * t) * open;
                double back = 0.34 + 0.4 * t;
                double px = b.x + sx * far - b.dx * back;
                double pz = b.z + sz * far - b.dz * back;
                double size = (0.36 - 0.16 * Math.abs(t - 0.35)) * gone * (0.35 + 0.65 * open);
                FireMesh.puff(out, px, y + up, pz, size, -sx, 0.4, -sz, 0.35, 0.35, 0.9 - 0.12 * t, 0.9, true, gone, age, seed + i + e * 20);
                double hang = (0.42 + 0.5 * Math.sin(Math.PI * Math.min(1.0, 0.2 + t * 0.75))) * open;
                FireMesh.puff(out, px + sx * 0.1, y + up - hang * 0.75, pz + sz * 0.1, size * 0.92, -sx * 0.25, 1.0, -sz * 0.25, 1.5, 0.45, 0.68 - 0.08 * t, 0.85, true, gone, age, seed + 60 + i + e * 40);
                if (i > 0 && i < 4) {
                    FireMesh.puff(out, px + sx * 0.18, y + up - hang * 1.5, pz + sz * 0.18, size * 0.66, -sx * 0.25, 1.0, -sz * 0.25, 1.7, 0.5, 0.48 - 0.06 * t, 0.85, true, gone, age, seed + 90 + i + e * 40);
                }
            }
        }
        for (int i = 0; i < 10; i++) {
            double t = (age * 0.045 + r(seed, i)) % 1.0;
            double a = Math.PI * 2.0 * r(seed, 20 + i);
            FireMesh.puff(out, b.x + Math.cos(a) * (b.half + 0.3), b.y + 0.3 + t * (b.high + 0.9), b.z + Math.sin(a) * (b.half + 0.3), 0.1 * (1.0 - t) * gone, 0, 1, 0, 0.8, 0.5, 0.75, 0.8, false, gone, age, seed + 200 + i);
        }
    }

    private static void cross(FireMesh.Sink out, Body b, double age, int seed) {
        double[] f = facing(b);
        double go = out(0.0, 2.6, age);
        double go2 = out(1.6, 4.4, age);
        double part = smooth(17.0, 30.0, age);
        double alpha = 1.0 - smooth(21.0, 30.0, age);
        double x = b.x + f[0] * (b.half + 0.25);
        double y = b.chest() + 0.15;
        double z = b.z + f[1] * (b.half + 0.25);
        double[][] ways = {{0.0, 1.0, 1.75 * go}, {1.0, 0.0, 1.2 * go2}};
        for (int layer = 0; layer < 2; layer++) {
            for (double[] w : ways) {
                for (int e = -1; e <= 1; e += 2) {
                    // the two halves of each stroke drift from each other as it fades
                    double wx = -f[1] * w[0] * e;
                    double wz = f[0] * w[0] * e;
                    double wy = w[1] * e;
                    double off = 0.35 * part;
                    double back = layer == 0 ? -0.06 : 0.0;
                    spike(out, x + wx * off + f[0] * back, y + wy * off, z + wz * off + f[1] * back, wx, wy, wz, w[2] * (layer == 0 ? 1.12 : 1.0), layer == 0 ? 0.2 : 0.115, 0.1, 6,
                        layer == 0 ? 0x86F2B4 : 0x24303A, layer == 0 ? 0x1FA063 : 0x020305, alpha * (layer == 0 ? 0.62 : 1.0));
                }
            }
        }
        for (int i = 0; i < 14; i++) {
            double a = Math.PI * 2.0 * i / 14 + 0.3 * r(seed, i);
            double q = Math.max(0.0, age - 3.0);
            double far = 0.25 + 1.5 * out(0.0, 9.0, q) * (0.6 + 0.6 * r(seed, 20 + i));
            FireMesh.streak(out, x - f[1] * Math.cos(a) * far, y + Math.sin(a) * far, z + f[0] * Math.cos(a) * far, -f[1] * Math.cos(a), Math.sin(a), f[0] * Math.cos(a), 0.4, 0.024, 0x4ADB90,
                age < 3.0 ? 0.0 : 1.0 - smooth(4.0, 11.0, q));
        }
    }

    private static void wake(FireMesh.Sink out, Body b, double age, int seed) {
        // a breaking wave of red water: it rears up behind the body, curls over it and falls toward the wielder
        double gone = 1.0 - smooth(10.0, 14.5, age);
        double rear = out(0.0, 7.0, age);
        double fall = smooth(5.0, 15.0, age);
        double tall = (b.high + 0.75) * rear * (1.0 - 0.45 * fall);
        int n = 12;
        int m = 9;
        double[][][] at = new double[n + 1][m + 1][];
        for (int k = 0; k <= n; k++) {
            double side = k / (double) n * 2.0 - 1.0;
            double crest = 1.0 - 0.5 * side * side + 0.05 * Math.sin(k * 2.1 + age * 0.4);
            for (int i = 0; i <= m; i++) {
                double t = i / (double) m;
                // the wave's own line: its foot, its hollow face, its lip curling over
                double turn = Math.toRadians(90.0 + (70.0 + 120.0 * fall) * Math.max(0.0, t - 0.42) / 0.58);
                double back = b.half + 0.75 - 0.35 * Math.sin(Math.PI * Math.min(1.0, t / 0.5)) - (t > 0.42 ? (1.0 - Math.sin(turn)) * 0.8 + (t - 0.42) * 1.5 * fall : 0.0);
                double up = tall * crest * (t <= 0.42 ? t / 0.42 * 0.8 : 0.8 + 0.2 * Math.sin((t - 0.42) / 0.58 * Math.PI * (0.55 + 0.5 * fall)) - 0.55 * fall * Math.max(0.0, t - 0.75) / 0.25);
                double wide = side * (1.75 + 0.12 * Math.sin(i * 1.3));
                at[k][i] = new double[] {b.x + b.dx * back - b.dz * wide, b.y + Math.max(0.02, up), b.z + b.dz * back + b.dx * wide};
            }
        }
        for (int k = 0; k < n; k++) {
            for (int i = 0; i < m; i++) {
                double t = i / (double) m;
                double band = 0.5 + 0.5 * Math.sin(k * 1.9 + i * 0.9 - age * 0.7);
                int low = FireMesh.argb(gone * 0.93, FireMesh.mix(0x7E0F20, 0xD92B38, t * 0.8 + 0.2 * band));
                int high = FireMesh.argb(gone * 0.93, FireMesh.mix(0x94142A, 0xFF6A66, Math.min(1.0, t * 0.8 + 0.12 + 0.2 * band)));
                double[] p = at[k][i];
                double[] q = at[k + 1][i];
                double[] u = at[k + 1][i + 1];
                double[] v = at[k][i + 1];
                FireMesh.quad(out, p[0], p[1], p[2], low, q[0], q[1], q[2], low, u[0], u[1], u[2], high, v[0], v[1], v[2], high);
            }
        }
        for (int k = 0; k <= n * 2; k++) {
            // foam along the lip, in small torn heads
            double[] p = at[k / 2][m];
            double[] q = at[Math.min(n, (k + 1) / 2)][m];
            double w = 0.09 + 0.09 * r(seed, k);
            FireMesh.cloud(out, (p[0] + q[0]) / 2, (p[1] + q[1]) / 2 + 0.04, (p[2] + q[2]) / 2, w * gone * rear, 0.5, 0xFFFFFF, 0xFFD6D2, 0xEE8C90, gone, age, seed + k);
        }
        for (int i = 0; i < 54; i++) {
            // where it breaks: drops and heads of foam thrown up all along it
            double t = age - 9.0 - 3.5 * r(seed, i);
            double side = (r(seed, 60 + i) * 2.0 - 1.0) * 1.7;
            double back = b.half + 0.7 - 2.1 * r(seed, 120 + i) - (0.05 + 0.06 * r(seed, 180 + i)) * t;
            double up = b.high * 0.5 * (1.0 - 0.4 * Math.abs(side) / 1.7) + (0.1 + 0.16 * r(seed, 240 + i)) * t - 0.018 * t * t;
            if (t <= 0.0 || up < 0.0) {
                continue;
            }
            double x = b.x + b.dx * back - b.dz * side;
            double z = b.z + b.dz * back + b.dx * side;
            double alpha = Math.min(1.0, t / 2.0) * (1.0 - smooth(10.0, 17.0, t));
            if (i % 3 == 0) {
                FireMesh.cloud(out, x, b.y + up, z, 0.13 + 0.09 * r(seed, 300 + i), 0.5, 0xFFFFFF, 0xFFD6D2, 0xEE8C90, alpha, age, seed + i);
            } else {
                spike(out, x, b.y + up, z, 0, 1, 0, 0.2 + 0.18 * r(seed, 300 + i), 0.07, 0.35, 6, 0xFF8A88, 0xA8182A, alpha);
            }
        }
    }

    private static void bamboo(FireMesh.Sink out, Body b, double age, int seed) {
        double sink = smooth(22.0, 30.0, age);
        for (int i = 0; i < 9; i++) {
            double a = Math.PI * 2.0 * (i + 0.35 * r(seed, i)) / 9;
            double far = b.half + 0.38 + 0.3 * (i % 2) + 0.1 * r(seed, 20 + i);
            double grow = out(0.5 * (i % 4), 5.0 + 0.5 * (i % 4), age) * (1.0 - sink);
            double tall = (b.high * 1.15 + 0.8 * r(seed, 40 + i)) * grow;
            double thick = 0.075 + 0.03 * r(seed, 60 + i);
            double lx = Math.cos(a) * 0.1 + 0.08 * (r(seed, 80 + i) - 0.5);
            double lz = Math.sin(a) * 0.1 + 0.08 * (r(seed, 100 + i) - 0.5);
            double x = b.x + Math.cos(a) * far;
            double z = b.z + Math.sin(a) * far;
            int light = i % 3 == 0 ? 0xB9E27A : 0x8ED35E;
            int dark = i % 3 == 0 ? 0x55883A : 0x2F7A3C;
            int joints = Math.max(1, (int) Math.ceil(tall / 0.45));
            for (int k = 0; k < joints; k++) {
                double y0 = k * 0.45;
                double y1 = Math.min(tall, y0 + 0.45);
                bar(out, new double[][] {{x + lx * y0, b.y + y0, z + lz * y0, thick}, {x + lx * (y1 - 0.05), b.y + y1 - 0.05, z + lz * (y1 - 0.05), thick * 0.94}, {x + lx * y1, b.y + y1, z + lz * y1, thick * 1.22}},
                    7, light, dark, 1.0);
                if (k >= 1 && (k + i) % 2 == 0) {
                    for (int l = 0; l < 3; l++) {
                        double w = a + (l - 1) * 0.9 + 0.5 * k;
                        leaf(out, x + lx * y1, b.y + y1, z + lz * y1, Math.cos(w) * 0.9, 0.25 - 0.2 * l, Math.sin(w) * 0.9, -Math.sin(w), 0.0, Math.cos(w), 0.55 * grow, 0.075, 0xA6E36C, 0x2E7D3A, 1.0);
                    }
                }
            }
            // its cut end, sharp
            spike(out, x + lx * tall, b.y + tall, z + lz * tall, lx, 1, lz, 0.26 * grow, thick, 0.05, 7, 0xF1F6C8, 0x93B868, 1.0);
        }
        for (int i = 0; i < 14; i++) {
            double t = Math.max(0.0, age - 3.0);
            double a = Math.PI * 2.0 * r(seed, 120 + i) + 0.08 * t;
            double far = b.half + 0.4 + 0.07 * t;
            double y = b.high * (0.6 + 0.7 * r(seed, 140 + i)) + 0.05 * t - 0.006 * t * t;
            double s = t * 0.3 + i;
            leaf(out, b.x + Math.cos(a) * far, b.y + y, b.z + Math.sin(a) * far, Math.cos(s), 0.3 * Math.sin(s * 1.7), Math.sin(s), -Math.sin(s), 0.2, Math.cos(s), 0.32, 0.055, 0xB6EC7E, 0x3C8C44,
                t <= 0.0 ? 0.0 : 1.0 - smooth(16.0, 26.0, t));
        }
    }

    private static void coil(FireMesh.Sink out, Body b, double age, int seed) {
        double broke = age - 21.0;
        if (broke >= 0.0) {
            for (int i = 0; i < 40; i++) {
                double a = Math.PI * 2.0 * i / 13.0;
                double up = b.high * 1.15 * i / 40.0;
                double far = b.half + 0.5 + 0.1 * broke * (0.5 + r(seed, i));
                double y = up + 0.06 * broke * r(seed, 60 + i) - 0.024 * broke * broke;
                spike(out, b.x + Math.cos(a) * far, b.y + Math.max(0.05, y), b.z + Math.sin(a) * far, 0, 1, 0, 0.26 * (1.0 - smooth(3.0, 9.0, broke)), 0.09, 0.35, 5, 0xCFF7F2, 0x1D8E9E, 0.9);
            }
            return;
        }
        double wound = out(0.0, 9.0, age);
        double tight = 0.62 - 0.14 * smooth(6.0, 12.0, age) + 0.03 * Math.sin(age * 0.8);
        double from = Math.atan2(b.dz, b.dx);
        int n = 46;
        int upTo = Math.max(3, (int) Math.round(n * wound));
        double[][] p = new double[upTo + 1][];
        for (int i = 0; i <= upTo; i++) {
            double t = i / (double) n;
            double a = from + Math.PI * 2.0 * 2.6 * t + age * 0.03;
            double far = b.half + tight + 0.05 * Math.sin(t * 40.0 - age * 0.7);
            p[i] = new double[] {b.x + Math.cos(a) * far, b.y + 0.12 + b.high * 1.08 * t, b.z + Math.sin(a) * far, 0.04 + 0.15 * Math.min(1.0, t * 4.0) * (1.0 - 0.25 * t)};
        }
        bar(out, p, 9, 0x8FF0E4, 0x0E6E86, 0.92);
        // the fin along its back, its head with open jaws
        for (int i = 4; i < upTo; i += 2) {
            double[] q = p[i];
            double ox = q[0] - b.x;
            double oz = q[2] - b.z;
            double l = Math.hypot(ox, oz);
            spike(out, q[0], q[1] + q[3] * 0.6, q[2], ox / l * 0.6, 1.0, oz / l * 0.6, 0.26, 0.045, 0.1, 4, 0xE4FFFA, 0x2BB3B0, 0.95);
        }
        double[] h = p[upTo];
        double[] g = p[upTo - 2];
        double wx = h[0] - g[0];
        double wy = h[1] - g[1];
        double wz = h[2] - g[2];
        double l = Math.max(1.0E-4, Math.sqrt(wx * wx + wy * wy + wz * wz));
        wx /= l;
        wy /= l;
        wz /= l;
        FireMesh.cloud(out, h[0], h[1], h[2], 0.215, 0.05, 0x9AF4E8, 0x3CC0C2, 0x0E6E86, 0.95, 0.0, seed);
        spike(out, h[0], h[1] + 0.07, h[2], wx, wy + 0.16, wz, 0.72, 0.19, 0.18, 6, 0x9AF4E8, 0x1488A0, 0.95);
        spike(out, h[0], h[1] - 0.09, h[2], wx, wy - 0.38, wz, 0.58, 0.14, 0.2, 6, 0x7CE4DC, 0x0E6E86, 0.95);
        for (int e = -1; e <= 1; e += 2) {
            spike(out, h[0] - wz * 0.13 * e, h[1] + 0.2, h[2] + wx * 0.13 * e, -wx + -wz * 0.5 * e, 0.8, -wz + wx * 0.5 * e, 0.42, 0.05, 0.1, 5, 0xE4FFFA, 0x2BB3B0, 0.95);
            spike(out, h[0] + wx * 0.12 - wz * 0.17 * e, h[1] + 0.13, h[2] + wz * 0.12 + wx * 0.17 * e, wx, 0.1, wz, 0.1, 0.05, 0.5, 5, 0xFFF4A8, 0xE0A020, 1.0);
        }
    }

    private static void petals(FireMesh.Sink out, Body b, double age, int seed) {
        int n = (int) Math.round(64 * Math.max(0.5, FireMesh.quality));
        for (int i = 0; i < n; i++) {
            double t = age - 3.0 * r(seed, i);
            if (t <= 0.0) {
                continue;
            }
            double a = Math.PI * 2.0 * r(seed, 100 + i) + 0.085 * t;
            double far = b.half * 0.5 + (0.9 + 1.3 * r(seed, 200 + i)) * out(0.0, 14.0, t);
            double y = b.high * 0.55 + (r(seed, 300 + i) - 0.35) * 1.9 * out(0.0, 12.0, t) - 0.0016 * t * t;
            double s = t * (0.2 + 0.2 * r(seed, 400 + i)) + i;
            double c = Math.cos(s);
            double w = Math.sin(s);
            leaf(out, b.x + Math.cos(a) * far, b.y + y, b.z + Math.sin(a) * far, c, 0.5 * Math.sin(s * 1.6), w, -w, 0.5 * Math.cos(s * 1.3), c, 0.24 + 0.1 * r(seed, 500 + i), 0.085,
                i % 5 == 0 ? 0xFFFFFF : 0xFFD3E2, i % 5 == 0 ? 0xF4C6D6 : 0xEE7FA6, 1.0 - smooth(19.0, 29.0, t));
        }
        // the flower that opened in the cut
        double open = out(0.0, 6.0, age) * (1.0 - smooth(12.0, 20.0, age));
        double[] f = facing(b);
        for (int i = 0; i < 10; i++) {
            // a double blossom: five broad petals, five smaller ones standing up between them
            boolean inner = i >= 5;
            double a = Math.PI * 2.0 * (i + (inner ? 0.5 : 0.0)) / 5 + age * 0.03;
            double lean = inner ? 0.75 : 0.22;
            double ux = -f[1] * Math.cos(a) + f[0] * lean;
            double uz = f[0] * Math.cos(a) + f[1] * lean;
            double uy = Math.sin(a);
            leaf(out, b.x + f[0] * (b.half + 0.2), b.chest(), b.z + f[1] * (b.half + 0.2), ux, uy, uz, f[1] * Math.sin(a), Math.cos(a), -f[0] * Math.sin(a), (inner ? 0.36 : 0.76) * open, (inner ? 0.15 : 0.29) * open, inner ? 0xFFFFFF : 0xFFE3EC, inner ? 0xF7B8CE : 0xEE82AA, 0.96);
        }
        star(out, b.x + f[0] * (b.half + 0.3), b.chest(), b.z + f[1] * (b.half + 0.3), 0.26 * open, 0.3, 0xFFFFF0, 0xF6C84A, 1.0);
    }

    private static void sun(FireMesh.Sink out, Body b, double age, int seed) {
        double[] f = facing(b);
        double rise = out(0.0, 8.0, age);
        double gone = 1.0 - smooth(22.0, 30.0, age);
        double size = 0.75 + 0.22 * b.high;
        double x = b.x - f[0] * (b.half + 0.35 + size);
        double z = b.z - f[1] * (b.half + 0.35 + size);
        double y = b.y + b.high * (0.25 + 0.5 * rise);
        FireMesh.shell(out, x, y, z, size * 1.7 * rise, 0xFFD870, 0.42 * gone, 0.0);
        FireMesh.cloud(out, x, y, z, size * rise, 0.0, 0xFFFBE0, 0xFFE68A, 0xF7B733, gone, 0.0, seed);
        for (int i = 0; i < 24; i++) {
            double a = Math.PI * 2.0 * i / 24 + age * 0.018;
            double far = (i % 2 == 0 ? 1.35 : 0.75) * size * out(2.0, 9.0, age) * (0.94 + 0.06 * Math.sin(age * 0.7 + i));
            double wx = -f[1] * Math.cos(a);
            double wz = f[0] * Math.cos(a);
            double wy = Math.sin(a);
            spike(out, x + wx * size * 1.06 * rise, y + wy * size * 1.06 * rise, z + wz * size * 1.06 * rise, wx, wy, wz, far, 0.1 * size, 0.12, 4, 0xFFFBE0, i % 2 == 0 ? 0xF2A62A : 0xE05A4A, gone);
        }
        FireMesh.ring(out, x, y, z, f[0], 0, f[1], size * (1.1 + 2.0 * out(4.0, 14.0, age)), 0.2, 0.0, 0xFFF0B4, 0.75 * (1.0 - smooth(6.0, 14.0, age)));
    }

    private static void crown(FireMesh.Sink out, Body b, double age, int seed) {
        double fall = clamp(age / 7.0);
        double hit = age - 7.0;
        double gone = 1.0 - smooth(22.0, 30.0, age);
        double wide = b.half + 0.24;
        double y = b.y + b.high - 0.02 + 2.4 * (1.0 - fall * fall) + (hit > 0.0 ? 0.12 * Math.exp(-hit * 0.4) * Math.sin(hit * 1.4) : 0.0);
        double turn = age * 0.02;
        int n = 24;
        double[][] low = new double[n + 1][];
        double[][] high = new double[n + 1][];
        for (int i = 0; i <= n; i++) {
            double a = Math.PI * 2.0 * i / n + turn;
            low[i] = new double[] {b.x + Math.cos(a) * wide, y, b.z + Math.sin(a) * wide, 0.05};
            high[i] = new double[] {b.x + Math.cos(a) * wide * 1.03, y + 0.24, b.z + Math.sin(a) * wide * 1.03, 0.035};
        }
        for (int i = 0; i < n; i++) {
            double a = Math.PI * 2.0 * (i + 0.5) / n + turn;
            int c = FireMesh.argb(gone, FireMesh.mix(0xB07A18, 0xFFE07A, lit(Math.cos(a), 0.2, Math.sin(a))));
            FireMesh.quad(out, low[i][0], low[i][1], low[i][2], c, low[i + 1][0], low[i + 1][1], low[i + 1][2], c, high[i + 1][0], high[i + 1][1], high[i + 1][2], c, high[i][0], high[i][1], high[i][2], c);
        }
        bar(out, low, 6, 0xFFEFA8, 0xA86E14, gone);
        bar(out, high, 6, 0xFFEFA8, 0xA86E14, gone);
        for (int i = 0; i < 8; i++) {
            double a = Math.PI * 2.0 * i / 8 + turn;
            double tall = i % 2 == 0 ? 0.48 : 0.3;
            double px = b.x + Math.cos(a) * wide * 1.04;
            double pz = b.z + Math.sin(a) * wide * 1.04;
            spike(out, px, y + 0.2, pz, Math.cos(a) * 0.22, 1, Math.sin(a) * 0.22, tall, 0.09, 0.25, 5, 0xFFF0B0, 0xB07A18, gone);
            FireMesh.cloud(out, px + Math.cos(a) * 0.22 * tall, y + 0.2 + tall, pz + Math.sin(a) * 0.22 * tall, 0.055, 0.0, 0xFFFFFF, 0xF4F0E4, 0xCBBFA0, gone, 0.0, seed);
            spike(out, px + Math.cos(a) * 0.02, y + 0.05, pz + Math.sin(a) * 0.02, 0, 1, 0, 0.16, 0.06, 0.5, 4, i % 2 == 0 ? 0xFF6A6A : 0xB8FFF2, i % 2 == 0 ? 0x9E1426 : 0x1E9C94, gone);
        }
        if (hit > 0.0) {
            FireMesh.ring(out, b.x, y + 0.05, b.z, 0, 1, 0, wide + 1.7 * out(0.0, 9.0, hit), 0.26, -0.2, 0xFFE49A, 0.85 * (1.0 - smooth(2.0, 9.0, hit)));
            for (int i = 0; i < 14; i++) {
                double a = Math.PI * 2.0 * (i + r(seed, i)) / 14;
                double far = wide + 0.13 * hit * (0.7 + 0.6 * r(seed, 20 + i));
                FireMesh.streak(out, b.x + Math.cos(a) * far, y + 0.1 + 0.05 * hit - 0.02 * hit * hit, b.z + Math.sin(a) * far, Math.cos(a), 0.4 - 0.1 * hit, Math.sin(a), 0.32, 0.022, 0xFFD76A, 1.0 - smooth(4.0, 10.0, hit));
            }
        }
    }

    private static void jaws(FireMesh.Sink out, Body b, double age, int seed) {
        double shut = smooth(2.0, 7.0, age);
        double q = Math.max(0.0, age - 8.0);
        double here = Math.min(1.0, age / 3.0);
        double gone = 1.0 - smooth(3.0, 13.0, q);
        double sx = -b.dz;
        double sz = b.dx;
        double back = b.half + 0.95; // the hinge behind the body, the muzzle on the wielder's side
        double mid = b.y + b.high * 0.55;
        double reach = 2.0 * b.half + 1.75;
        for (int jaw = -1; jaw <= 1; jaw += 2) {
            double open = Math.toRadians(8.0 + 40.0 * (1.0 - shut));
            double c = Math.cos(open);
            double w = Math.sin(open);
            for (int i = 0; i < 6; i++) {
                double t = i / 5.0;
                double along = reach * t * c;
                double up = jaw * (0.3 + b.high * 0.24 * (1.0 - 0.55 * t) + reach * t * w);
                double half = (0.5 + b.half * 0.5) * (1.0 - 0.45 * t);
                for (int e = -1; e <= 1; e++) {
                    double lift = e == 0 ? jaw * (jaw > 0 ? 0.34 * (1.0 - 0.5 * t) : 0.1) : 0.0;
                    double px = b.x + b.dx * (back - along) + sx * half * e;
                    double pz = b.z + b.dz * (back - along) + sz * half * e;
                    double size = ((jaw > 0 ? 0.46 : 0.34) * (1.0 - 0.36 * t) + (i == 5 && jaw > 0 ? 0.08 : 0.0)) * here * (0.35 + 0.65 * gone);
                    FireMesh.puff(out, px, mid + up + lift, pz, size, b.dx, 0.35, b.dz, 0.9, 0.45, 0.66 - 0.26 * t + (e == 0 ? 0.14 : 0.0), 0.85, true, gone, age, seed + i + 10 * (e + 1) + 40 * (jaw + 1));
                    if (e != 0 && i > 0) {
                        double fang = (i == 5 ? 0.62 : 0.34 + 0.08 * (i % 2)) * here;
                        spike(out, px - b.dx * 0.05, mid + up - jaw * size * 0.7, pz - b.dz * 0.05, 0, -jaw, 0, fang, i == 5 ? 0.1 : 0.075, 0.1, 6, 0xFFF9E4, 0xD98A2E, 1.0 - smooth(1.0, 6.0, q));
                    }
                }
            }
        }
        // the skull the jaws hang from
        for (int i = 0; i < 5; i++) {
            double a = Math.PI * (i / 4.0 - 0.5);
            double px = b.x + b.dx * (back + 0.28 * Math.cos(a));
            double pz = b.z + b.dz * (back + 0.28 * Math.cos(a));
            FireMesh.puff(out, px, mid + Math.sin(a) * (0.35 + b.high * 0.26), pz, (0.5 + b.half * 0.3) * here * (0.35 + 0.65 * gone), b.dx, 0.35, b.dz, 0.7, 0.45, 0.5, 0.85, true, gone, age, seed + 150 + i);
        }
        // its brow, eyes and horns over the upper jaw
        double brow = mid + 0.74 + b.high * 0.24 + reach * 0.4 * Math.sin(Math.toRadians(8.0 + 40.0 * (1.0 - shut)));
        double alpha = here * (1.0 - smooth(1.0, 8.0, q));
        for (int e = -1; e <= 1; e += 2) {
            double px = b.x + b.dx * (back - reach * 0.36) + sx * 0.44 * e;
            double pz = b.z + b.dz * (back - reach * 0.36) + sz * 0.44 * e;
            spike(out, px, brow, pz, -b.dx + sx * 0.2 * e, 0.28, -b.dz + sz * 0.2 * e, 0.4, 0.12, 0.45, 6, 0xFFFFFF, 0xFFD23E, alpha);
            spike(out, px + b.dx * 0.55, brow + 0.12, pz + b.dz * 0.55, b.dx + sx * 0.4 * e, 0.85, b.dz + sz * 0.4 * e, 1.15, 0.13, 0.08, 6, 0x6B4A3E, 0x1C100E, alpha);
            spike(out, px + b.dx * 0.95 + sx * 0.1 * e, brow - 0.1, pz + b.dz * 0.95 + sz * 0.1 * e, b.dx + sx * 0.7 * e, 0.35, b.dz + sz * 0.7 * e, 0.7, 0.09, 0.08, 6, 0x6B4A3E, 0x1C100E, alpha);
        }
        if (q > 0.0) {
            FireMesh.ring(out, b.x, mid, b.z, 0, 1, 0, b.half + 2.6 * out(0.0, 8.0, q), 0.3, 0.1, 0xFFB14A, 0.8 * (1.0 - smooth(2.0, 9.0, q)));
        }
    }

    private static void compass(FireMesh.Sink out, Body b, double age, int seed) {
        double open = out(0.0, 6.0, age);
        double gone = 1.0 - smooth(22.0, 30.0, age);
        double turn = 2.6 * out(0.0, 16.0, age);
        double y = b.y + b.high * 0.35 + 0.35 * out(3.0, 14.0, age);
        double size = b.half + 1.1;
        // the dial leans to whoever looks, as an armillary's ring does: (f, up) is its second way
        double[] f = facing(b);
        double c = Math.cos(0.72);
        double w = Math.sin(0.72);
        for (int i = 0; i < 16; i++) {
            double a = turn + Math.PI * 2.0 * i / 16;
            double p = Math.cos(a);
            double q = Math.sin(a);
            double ux = -f[1] * p + f[0] * c * q;
            double uy = -w * q;
            double uz = f[0] * p + f[1] * c * q;
            double far = size * (i % 4 == 0 ? 0.98 : i % 2 == 0 ? 0.62 : 0.34) * open;
            double from = b.half + 0.12;
            spike(out, b.x + ux * from, y + uy * from, b.z + uz * from, ux, uy, uz, far, i % 4 == 0 ? 0.15 : 0.085, 0.16, 4, i % 4 == 0 ? 0xFFF3B4 : 0xFFFFFF, i % 4 == 0 ? 0xCF8620 : 0x6FA8E4, gone);
        }
        for (int k = 0; k < 2; k++) {
            double wide = size * (k == 0 ? 1.02 : 1.18) * open;
            double[][] ring = new double[37][];
            for (int i = 0; i <= 36; i++) {
                double a = Math.PI * 2.0 * i / 36;
                double p = Math.cos(a) * wide;
                double q = Math.sin(a) * wide;
                ring[i] = new double[] {b.x - f[1] * p + f[0] * c * q, y - w * q, b.z + f[0] * p + f[1] * c * q, k == 0 ? 0.045 : 0.025};
            }
            bar(out, ring, 5, 0xFFF0B0, 0xB98222, gone);
        }
        for (int i = 0; i < 10; i++) {
            double a = Math.PI * 2.0 * (i + 0.4 * r(seed, i)) / 10 - age * 0.05;
            double far = b.half + 0.35 + 0.9 * out(2.0, 16.0, age);
            FireMesh.cloud(out, b.x + Math.cos(a) * far, b.y + 0.05 + 0.12 * r(seed, 20 + i), b.z + Math.sin(a) * far, (0.17 + 0.1 * r(seed, 40 + i)) * open * gone, 0.35, 0xFFFFFF, 0xDCEBFA, 0x9EBEE0, gone, age, seed + i);
        }
        for (int i = 0; i < 16; i++) {
            double t = (age * 0.07 + r(seed, 60 + i)) % 1.0;
            double a = Math.PI * 2.0 * r(seed, 80 + i) + 2.0 * t;
            double far = b.half + 0.25 + 0.4 * r(seed, 100 + i);
            FireMesh.streak(out, b.x + Math.cos(a) * far, b.y + t * (b.high + 1.2), b.z + Math.sin(a) * far, -Math.sin(a) * 0.5, 1.0, Math.cos(a) * 0.5, 0.75, 0.026, 0xCFE6FF, Math.sin(Math.PI * t) * gone);
        }
    }

    private static void talons(FireMesh.Sink out, Body b, double age, int seed) {
        double[] f = facing(b);
        double x = b.x + f[0] * (b.half + 0.2);
        double y = b.chest() + 0.1;
        double z = b.z + f[1] * (b.half + 0.2);
        double gone = 1.0 - smooth(15.0, 25.0, age);
        for (int k = -1; k <= 1; k++) {
            double go = out(1.2 * (k + 1), 1.2 * (k + 1) + 4.0, age);
            double[][] p = new double[13][];
            for (int i = 0; i <= 12; i++) {
                double t = i / 12.0 * go;
                double along = 1.5 - 3.0 * t;
                double bow = 0.55 * Math.sin(Math.PI * t);
                double across = k * 0.42 + bow * 0.4;
                double w = 0.70710678;
                double side = along * w + across * w;
                double up = along * w - across * w;
                p[i] = new double[] {x - f[1] * side + f[0] * bow * 0.5, y + up, z + f[0] * side + f[1] * bow * 0.5, 0.012 + 0.115 * Math.sin(Math.PI * Math.min(1.0, i / 12.0 * 0.94 + 0.03)) * (k == 0 ? 1.15 : 0.9)};
            }
            bar(out, p, 6, 0xFFFBE8, 0xD99C2E, gone);
        }
        for (int i = 0; i < 16; i++) {
            double t = Math.max(0.0, age - 3.0 - 3.0 * r(seed, i));
            double a = Math.PI * 2.0 * r(seed, 20 + i);
            double far = b.half + (0.3 + 1.1 * r(seed, 40 + i)) * out(0.0, 10.0, t);
            double px = b.x + Math.cos(a) * far + 0.14 * Math.sin(t * 0.35 + i);
            double py = b.y + b.high * (0.55 + 0.5 * r(seed, 60 + i)) + 0.45 * out(0.0, 8.0, t) - 0.035 * t;
            double pz = b.z + Math.sin(a) * far;
            double s = Math.sin(t * 0.35 + i) * 0.7;
            leaf(out, px, py, pz, Math.cos(a) * Math.cos(s), Math.sin(s), Math.sin(a) * Math.cos(s), -Math.sin(a), 0.1, Math.cos(a), 0.46, 0.085, 0xFFFFFF, i % 2 == 0 ? 0xC9D6EE : 0xE8C878,
                t <= 0.0 ? 0.0 : 1.0 - smooth(17.0, 25.0, t));
        }
    }

    private static void thorns(FireMesh.Sink out, Body b, double age, int seed) {
        double go = out(0.0, 3.5, age);
        double back = smooth(17.0, 27.0, age);
        double y = b.y + b.high * 0.42;
        for (int i = 0; i < 26; i++) {
            double t = (i + 0.5) / 26.0;
            double up = 1.0 - 1.25 * t; // from straight up to a little under the level
            double a = i * 2.39996;
            double flat = Math.sqrt(Math.max(0.0, 1.0 - up * up));
            double far = (0.95 + 0.75 * r(seed, i)) * go * (1.0 - back);
            double in = b.half * 0.7;
            spike(out, b.x + Math.cos(a) * flat * in, y + up * b.high * 0.35, b.z + Math.sin(a) * flat * in, Math.cos(a) * flat, up, Math.sin(a) * flat, b.half + far, 0.15, 0.22, 6, 0xAAB2C0, 0x14161C,
                1.0 - smooth(23.0, 28.0, age));
        }
        FireMesh.ring(out, b.x, y, b.z, 0, 1, 0, b.half + 2.9 * out(0.0, 8.0, age), 0.34, 0.1, 0xF2F4F8, 0.8 * (1.0 - smooth(2.0, 9.0, age)));
        pieces(out, b.x, y, b.z, b.half + 0.3, b.high * 0.8, 20, 0.2, age, seed, 0x4A505C, 0.24);
        for (int i = 0; i < 18; i++) {
            double a = Math.PI * 2.0 * r(seed, 60 + i);
            double far = b.half + 0.3 + 0.24 * age * (0.6 + 0.7 * r(seed, 80 + i));
            FireMesh.streak(out, b.x + Math.cos(a) * far, y + (r(seed, 100 + i) - 0.2) * 0.22 * age - 0.012 * age * age, b.z + Math.sin(a) * far, Math.cos(a), 0.4, Math.sin(a), 0.4, 0.026, 0xFFD28A, 1.0 - smooth(3.0, 9.0, age));
        }
    }

    private static void clouds(FireMesh.Sink out, Body b, double age, int seed) {
        double come = out(0.0, 9.0, age);
        double gone = 1.0 - smooth(22.0, 30.0, age);
        double y = b.y + b.high * 0.78;
        // they close in from all sides round the head, dark underneath, their crests lit gold as the blade's shaft
        for (int i = 0; i < 15; i++) {
            double a = Math.PI * 2.0 * i / 15 * 2.0 + 0.5 * r(seed, i);
            int ring = i % 3;
            double far = (b.half + 0.5 + 0.18 * ring) + 2.4 * (1.0 - come);
            double px = b.x + Math.cos(a + 0.05 * age) * far;
            double pz = b.z + Math.sin(a + 0.05 * age) * far;
            double py = y + (ring - 1) * 0.42 + 0.12 * Math.sin(age * 0.2 + i);
            FireMesh.cloud(out, px, py, pz, (0.32 + 0.14 * r(seed, 20 + i)) * Math.min(1.0, age / 4.0) * gone, 0.42, ring == 2 ? 0xFFE9B0 : 0xC9C2D8, ring == 2 ? 0xA99CB8 : 0x74698A, 0x342C46, 1.0, age, seed + i);
        }
        // the hook of its blade seen through them: one bright crescent turning
        double t = smooth(8.0, 20.0, age);
        double s = 2.0 * Math.PI * t;
        for (int k = 0; k < 2; k++) {
            FireMesh.arc(out, b.x, y + 0.1 * k, b.z, 0.12, 0.9857, 0.12, b.half + 1.35, 0.3 - 0.12 * k, s, 2.3, 0.18, k == 0 ? 0xF7C65A : 0xFFFFFF, Math.sin(Math.PI * t) * 0.95);
        }
    }

    private static void blossom(FireMesh.Sink out, Body b, double age, int seed) {
        double[] f = facing(b);
        double x = b.x + f[0] * (b.half + 0.15);
        double y = b.chest() + 0.1;
        double z = b.z + f[1] * (b.half + 0.15);
        double line = out(0.0, 2.0, age) * (1.0 - smooth(9.0, 15.0, age));
        double c = Math.cos(0.42);
        double w = Math.sin(0.42);
        for (int e = -1; e <= 1; e += 2) {
            spike(out, x, y, z, -f[1] * c * e, w * e, f[0] * c * e, 1.9 * line, 0.035, 0.1, 4, 0xFFFFFF, 0xA9C4E0, line);
        }
        // a moment later: chrysanthemums along the line, one after another from its near end
        for (int k = 0; k < 5; k++) {
            double t = age - 7.0 - 1.3 * k;
            if (t <= 0.0) {
                continue;
            }
            double open = out(0.0, 6.0, t);
            double gone = 1.0 - smooth(11.0, 17.0, t);
            double along = -1.35 + 0.675 * k;
            double px = x - f[1] * c * along + f[0] * 0.05;
            double py = y + w * along - 0.012 * t * smooth(8.0, 14.0, t);
            double pz = z + f[0] * c * along + f[1] * 0.05;
            double size = (k % 2 == 0 ? 0.52 : 0.38) * open;
            for (int ring = 0; ring < 3; ring++) {
                int n = 13 - 3 * ring;
                for (int i = 0; i < n; i++) {
                    double a = Math.PI * 2.0 * (i + 0.5 * ring) / n + 0.06 * t;
                    double lean = 0.25 + 0.55 * ring;
                    double ux = -f[1] * Math.cos(a) + f[0] * lean;
                    double uz = f[0] * Math.cos(a) + f[1] * lean;
                    double uy = Math.sin(a);
                    leaf(out, px, py, pz, ux, uy, uz, f[1] * Math.sin(a), Math.cos(a), -f[0] * Math.sin(a), size * (1.0 - 0.24 * ring), 0.075 * open, 0xFFFFFF, ring == 0 ? 0xC2D2EA : 0xDFE8F6, gone);
                }
            }
            star(out, px + f[0] * 0.16 * open, py, pz + f[1] * 0.16 * open, 0.12 * open, 0.2, 0xFFF8D8, 0xE8B848, gone);
        }
        for (int i = 0; i < 22; i++) {
            double t = Math.max(0.0, age - 11.0 - 5.0 * r(seed, i));
            double a = Math.PI * 2.0 * r(seed, 40 + i);
            double far = 0.2 + 0.9 * out(0.0, 12.0, t) * (0.5 + r(seed, 60 + i));
            double s = t * 0.35 + i;
            leaf(out, x - f[1] * Math.cos(a) * far + f[0] * 0.3 * r(seed, 80 + i), y + Math.sin(a) * far * 0.7 - 0.004 * t * t, z + f[0] * Math.cos(a) * far + f[1] * 0.3 * r(seed, 80 + i), Math.cos(s), Math.sin(s), 0.3,
                -Math.sin(s), Math.cos(s), 0.2, 0.2, 0.045, 0xFFFFFF, 0xC8D6EC, t <= 0.0 ? 0.0 : 1.0 - smooth(10.0, 18.0, t));
        }
    }
}
