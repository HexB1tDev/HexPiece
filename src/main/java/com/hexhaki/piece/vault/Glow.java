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
package com.hexhaki.piece.vault;

/** Light as the vaults show it (pure): rays, specks, rings of shock and the swing of a weapon, all of them bodies made of see-through faces. */
public final class Glow {
    /** Takes a face: its four corners (x, y, z each) and the colour of each (alpha, red, green, blue). */
    public interface Faces {
        void face(double[] xyz, int a, int b, int c, int d);
    }

    private Glow() {
    }

    public static int argb(int colour, double alpha) {
        return (int) Math.round(255.0 * Math.max(0.0, Math.min(1.0, alpha))) << 24 | colour & 0xFFFFFF;
    }

    /** {@code colour} drawn towards white. */
    static int pale(int colour, double q) {
        int r = colour >> 16 & 255;
        int g = colour >> 8 & 255;
        int b = colour & 255;
        return (int) (r + (255 - r) * q) << 16 | (int) (g + (255 - g) * q) << 8 | (int) (b + (255 - b) * q);
    }

    private static final double[][] LAYER = {{1.0, 0.16, 0.0}, {0.62, 0.3, 0.35}, {0.3, 0.8, 0.85}};

    /** A ray from {@code a} to {@code b}, {@code half} thick each way: three sleeves in one another, the inmost all but white. */
    public static void ray(Faces out, double[] a, double[] b, double half, int colour, double strength) {
        double dx = b[0] - a[0];
        double dy = b[1] - a[1];
        double dz = b[2] - a[2];
        double l = Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (l < 1.0E-4) {
            return;
        }
        dx /= l;
        dy /= l;
        dz /= l;
        double[] u = Math.abs(dy) > 0.9 ? new double[] {1, 0, 0} : new double[] {dz / Math.hypot(dx, dz), 0, -dx / Math.hypot(dx, dz)};
        double[] v = {dy * u[2] - dz * u[1], dz * u[0] - dx * u[2], dx * u[1] - dy * u[0]};
        int n = half > 1.0 ? 12 : 8;
        for (int k = 0; k < LAYER.length; k++) {
            double r = half * LAYER[k][0];
            int c = argb(pale(colour, LAYER[k][2]), LAYER[k][1] * strength);
            for (int i = 0; i < n; i++) {
                double p = Math.PI * 2.0 * i / n;
                double q = Math.PI * 2.0 * (i + 1) / n;
                double[] s = {(u[0] * Math.cos(p) + v[0] * Math.sin(p)) * r, (u[1] * Math.cos(p) + v[1] * Math.sin(p)) * r, (u[2] * Math.cos(p) + v[2] * Math.sin(p)) * r};
                double[] t = {(u[0] * Math.cos(q) + v[0] * Math.sin(q)) * r, (u[1] * Math.cos(q) + v[1] * Math.sin(q)) * r, (u[2] * Math.cos(q) + v[2] * Math.sin(q)) * r};
                out.face(new double[] {a[0] + s[0], a[1] + s[1], a[2] + s[2], a[0] + t[0], a[1] + t[1], a[2] + t[2], b[0] + t[0], b[1] + t[1], b[2] + t[2], b[0] + s[0], b[1] + s[1], b[2] + s[2]}, c, c, c, c);
            }
        }
    }

    /** A speck: a small lit block in a larger faint one, {@code size} its half breadth. */
    public static void mote(Faces out, double x, double y, double z, double size, int colour, double strength) {
        if (strength <= 0.02 || size <= 0.002) {
            return;
        }
        cube(out, x, y, z, size, argb(colour, 0.35 * strength));
        cube(out, x, y, z, size * 0.55, argb(pale(colour, 0.7), 0.95 * strength));
    }

    private static void cube(Faces out, double x, double y, double z, double r, int c) {
        for (int w = 0; w < 6; w++) {
            double s = (w & 1) == 0 ? -r : r;
            double[] q = switch (w >> 1) {
                case 0 -> new double[] {x - r, y + s, z - r, x + r, y + s, z - r, x + r, y + s, z + r, x - r, y + s, z + r};
                case 1 -> new double[] {x - r, y - r, z + s, x + r, y - r, z + s, x + r, y + r, z + s, x - r, y + r, z + s};
                default -> new double[] {x + s, y - r, z - r, x + s, y - r, z + r, x + s, y + r, z + r, x + s, y + r, z - r};
            };
            out.face(q, c, c, c, c);
        }
    }

    /** A ring of shock about (x, y, z), {@code r} wide, standing {@code high} over it and leaning outwards: bright at its foot, gone at its top. */
    public static void ring(Faces out, double x, double y, double z, double r, double high, int colour, double strength) {
        if (strength <= 0.02) {
            return;
        }
        int foot = argb(pale(colour, 0.5), 0.75 * strength);
        int top = argb(colour, 0.0);
        for (int i = 0; i < 40; i++) {
            double p = Math.PI * 2.0 * i / 40;
            double q = Math.PI * 2.0 * (i + 1) / 40;
            double sp = Math.sin(p);
            double cp = Math.cos(p);
            double sq = Math.sin(q);
            double cq = Math.cos(q);
            double h = high * (0.75 + 0.25 * Math.sin(i * 2.4));
            double g = high * (0.75 + 0.25 * Math.sin((i + 1) % 40 * 2.4));
            double far = r + high * 0.35;
            out.face(new double[] {x + sp * r, y, z + cp * r, x + sq * r, y, z + cq * r, x + sq * far, y + g, z + cq * far, x + sp * far, y + h, z + cp * far}, foot, foot, top, top);
            double in = Math.max(0.0, r - high * 0.6);
            out.face(new double[] {x + sp * r, y, z + cp * r, x + sq * r, y, z + cq * r, x + sq * in, y + 0.02, z + cq * in, x + sp * in, y + 0.02, z + cp * in}, foot, foot, top, top);
        }
    }

    /** The way of a weapon's head through the air: from place to place along {@code path} ({inner x, y, z, outer x, y, z}), the newest last, fading back along it. */
    public static void swing(Faces out, java.util.List<double[]> path, int colour, double strength) {
        int n = path.size() - 1;
        for (int i = 0; i < n; i++) {
            double[] a = path.get(i);
            double[] b = path.get(i + 1);
            double p = strength * i / n;
            double q = strength * (i + 1) / n;
            int in = 0xFFFFFF & colour;
            out.face(new double[] {a[0], a[1], a[2], b[0], b[1], b[2], b[3], b[4], b[5], a[3], a[4], a[5]}, argb(in, 0.1 * p), argb(in, 0.1 * q), argb(pale(in, 0.6), 0.75 * q), argb(pale(in, 0.6), 0.75 * p));
        }
    }
}
