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
package com.hexhaki.piece.fleet;

/**
 * 4.9.5: one of a ship's solids (the pack's definitions, {@code solids[]}: an oriented box, centre and half extent in local blocks,
 * {@code rotation_xyz} in degrees applied X then Y then Z about its centre, docs/Coordinates.md "Collision") as the deck solver uses it:
 * a vertical prism, a rectangle in the ship's XZ plane between two heights. Every solid of both ships has one of its own axes along the
 * ship's up (most are turned about Y alone; the bow's cap rails, turned about X then Z 90 degrees, are horizontal rods whose own X is
 * up), so it is exact. A box with no axis up (none in the pack) is taken as the upright box around its corners (never smaller).
 *
 * <p>The rectangle: centre (cx, cz), unit axes u = (ux, uz) and v = (-uz, ux), half extents a along u and b along v. {@link #aligned}
 * when u is the ship's X or Z: then it is the plain box [minX, maxX] x [minZ, maxZ].
 */
public final class Prism {
    public final String id;
    public final double minY;
    public final double maxY;
    public final double cx;
    public final double cz;
    public final double ux;
    public final double uz;
    public final double a;
    public final double b;
    public final boolean aligned;
    public final double minX;
    public final double maxX;
    public final double minZ;
    public final double maxZ;
    /**
     * 5.0.1: a rail (the definition's {@code rail_bones}, her {@code railings} unless it names others): never stepped up onto (DeckSolver).
     * Walking into her rail stops at it, as at a wall; a jump still gets onto it or over her side. The 5.0.1 fleet models' rail caps
     * are half a block over her deck, under a step: walking into one went over her side.
     */
    public final boolean rail;

    Prism(String id, double minY, double maxY, double cx, double cz, double ux, double uz, double a, double b) {
        this(id, minY, maxY, cx, cz, ux, uz, a, b, false);
    }

    private Prism(String id, double minY, double maxY, double cx, double cz, double ux, double uz, double a, double b, boolean rail) {
        this.id = id;
        this.rail = rail;
        this.minY = minY;
        this.maxY = maxY;
        double len = Math.sqrt(ux * ux + uz * uz);
        ux /= len;
        uz /= len;
        // an axis within a hundred-thousandth of the ship's X or Z is that axis (90, 180 or 0 degrees as written in the files)
        if (Math.abs(uz) < 1e-5 || Math.abs(ux) < 1e-5) {
            double hx = Math.abs(ux) > Math.abs(uz) ? a : b;
            double hz = Math.abs(ux) > Math.abs(uz) ? b : a;
            ux = 1.0;
            uz = 0.0;
            a = hx;
            b = hz;
            this.aligned = true;
        } else {
            this.aligned = false;
        }
        this.cx = cx;
        this.cz = cz;
        this.ux = ux;
        this.uz = uz;
        this.a = a;
        this.b = b;
        double ex = Math.abs(ux) * a + Math.abs(uz) * b;
        double ez = Math.abs(uz) * a + Math.abs(ux) * b;
        this.minX = cx - ex;
        this.maxX = cx + ex;
        this.minZ = cz - ez;
        this.maxZ = cz + ez;
    }

    /** This solid as a rail (see {@link #rail}). */
    public Prism asRail() {
        return new Prism(this.id, this.minY, this.maxY, this.cx, this.cz, this.ux, this.uz, this.a, this.b, true);
    }

    /** The bone a solid's id names: "railings/continuous cap_454" is railings'. */
    public String bone() {
        int slash = this.id.indexOf('/');
        return slash < 0 ? this.id : this.id.substring(0, slash);
    }

    /** An upright box (the ship's axes). */
    public static Prism box(String id, double minX, double minY, double minZ, double maxX, double maxY, double maxZ) {
        return new Prism(id, minY, maxY, (minX + maxX) * 0.5, (minZ + maxZ) * 0.5, 1.0, 0.0, (maxX - minX) * 0.5, (maxZ - minZ) * 0.5);
    }

    /**
     * A solid as the pack writes it: centre, half extents (local blocks) and rotation_xyz (degrees, X then Y then Z: M = Rz Ry Rx,
     * right-handed, about the centre).
     */
    public static Prism of(String id, double[] c, double[] half, double[] rotDeg) {
        double[][] m = rotation(rotDeg[0], rotDeg[1], rotDeg[2]);
        // the box's own axes in the ship's frame: the columns of M
        int up = -1;
        for (int k = 0; k < 3; k++) {
            if (Math.abs(m[1][k]) > 1.0 - 1e-6) {
                up = k;
            }
        }
        if (up < 0) {
            double[] lo = {Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE};
            double[] hi = {-Double.MAX_VALUE, -Double.MAX_VALUE, -Double.MAX_VALUE};
            for (int corner = 0; corner < 8; corner++) {
                double[] p = new double[3];
                for (int k = 0; k < 3; k++) {
                    double s = ((corner >> k) & 1) == 0 ? -half[k] : half[k];
                    for (int r = 0; r < 3; r++) {
                        p[r] += m[r][k] * s;
                    }
                }
                for (int r = 0; r < 3; r++) {
                    lo[r] = Math.min(lo[r], c[r] + p[r]);
                    hi[r] = Math.max(hi[r], c[r] + p[r]);
                }
            }
            return box(id, lo[0], lo[1], lo[2], hi[0], hi[1], hi[2]);
        }
        int h1 = up == 0 ? 1 : 0;
        int h2 = up == 2 ? 1 : 2;
        double hy = half[up];
        return new Prism(id, c[1] - hy, c[1] + hy, c[0], c[2], m[0][h1], m[2][h1], half[h1], half[h2]);
    }

    /** M = Rz(z) Ry(y) Rx(x), degrees, right-handed: a box's point p goes to M p. */
    static double[][] rotation(double xDeg, double yDeg, double zDeg) {
        double ax = Math.toRadians(xDeg);
        double ay = Math.toRadians(yDeg);
        double az = Math.toRadians(zDeg);
        double[][] rx = {{1, 0, 0}, {0, Math.cos(ax), -Math.sin(ax)}, {0, Math.sin(ax), Math.cos(ax)}};
        double[][] ry = {{Math.cos(ay), 0, Math.sin(ay)}, {0, 1, 0}, {-Math.sin(ay), 0, Math.cos(ay)}};
        double[][] rz = {{Math.cos(az), -Math.sin(az), 0}, {Math.sin(az), Math.cos(az), 0}, {0, 0, 1}};
        return mul(rz, mul(ry, rx));
    }

    static double[][] mul(double[][] p, double[][] q) {
        double[][] r = new double[3][3];
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                for (int k = 0; k < 3; k++) {
                    r[i][j] += p[i][k] * q[k][j];
                }
            }
        }
        return r;
    }

    /**
     * How far along (0 to 1) the way from (x, y, z) by (dx, dy, dz) something {@code margin} thick first meets this solid: 0 when it
     * starts in it, -1 when it never does.
     */
    public double met(double x, double y, double z, double dx, double dy, double dz, double margin) {
        double u = (x - this.cx) * this.ux + (z - this.cz) * this.uz;
        double v = -(x - this.cx) * this.uz + (z - this.cz) * this.ux;
        double[] from = {u, y - (this.minY + this.maxY) * 0.5, v};
        double[] way = {dx * this.ux + dz * this.uz, dy, -dx * this.uz + dz * this.ux};
        double[] half = {this.a + margin, (this.maxY - this.minY) * 0.5 + margin, this.b + margin};
        double in = 0.0;
        double out = 1.0;
        for (int k = 0; k < 3; k++) {
            if (Math.abs(way[k]) < 1e-12) {
                if (Math.abs(from[k]) > half[k]) {
                    return -1.0;
                }
                continue;
            }
            double t0 = (-half[k] - from[k]) / way[k];
            double t1 = (half[k] - from[k]) / way[k];
            in = Math.max(in, Math.min(t0, t1));
            out = Math.min(out, Math.max(t0, t1));
            if (in > out) {
                return -1.0;
            }
        }
        return in;
    }

    /** The rectangle's four corners (x, z pairs), counter-clockwise seen from above. */
    public double[] corners() {
        double vx = -this.uz;
        double vz = this.ux;
        return new double[] {
            this.cx + this.ux * this.a + vx * this.b, this.cz + this.uz * this.a + vz * this.b,
            this.cx - this.ux * this.a + vx * this.b, this.cz - this.uz * this.a + vz * this.b,
            this.cx - this.ux * this.a - vx * this.b, this.cz - this.uz * this.a - vz * this.b,
            this.cx + this.ux * this.a - vx * this.b, this.cz + this.uz * this.a - vz * this.b,
        };
    }

    /**
     * How deep a square (centre x, z; half width w) and this rectangle overlap: the least overlap of their projections on the four
     * separating axes (X, Z, u, v); at most 0 when they do not overlap (minus the gap on the axis that separates them most).
     */
    public double overlap(double x, double z, double w) {
        double best = Double.MAX_VALUE;
        // X and Z: the square's own axes
        double rx = Math.abs(this.ux) * this.a + Math.abs(this.uz) * this.b;
        double rz = Math.abs(this.uz) * this.a + Math.abs(this.ux) * this.b;
        best = Math.min(best, w + rx - Math.abs(x - this.cx));
        best = Math.min(best, w + rz - Math.abs(z - this.cz));
        if (!this.aligned) {
            double su = w * (Math.abs(this.ux) + Math.abs(this.uz));
            double du = (x - this.cx) * this.ux + (z - this.cz) * this.uz;
            best = Math.min(best, su + this.a - Math.abs(du));
            double dv = -(x - this.cx) * this.uz + (z - this.cz) * this.ux;
            best = Math.min(best, su + this.b - Math.abs(dv));
        }
        return best;
    }
}
