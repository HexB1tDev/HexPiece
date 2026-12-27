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
package com.hexhaki.piece.ruin;

/**
 * A solid shape as its distance (pure): negative inside, positive outside, about the length of the way to its skin. Shapes are joined, cut
 * and blended into the sculptures of the old world ({@link Sculpture}); each knows the box it lies in, so that a block asks only the shapes
 * near it. x east, y up, z south, in blocks.
 */
public abstract class Shape {
    /** The box it lies in: least x, y, z, then most. */
    public final double[] box;

    protected Shape(double x0, double y0, double z0, double x1, double y1, double z1) {
        this.box = new double[] {x0, y0, z0, x1, y1, z1};
    }

    /** The distance of (x, y, z) from its skin, negative inside. */
    public abstract double at(double x, double y, double z);

    /** Whether (x, y, z) is within {@code more} blocks of its box. */
    public final boolean near(double x, double y, double z, double more) {
        double[] b = this.box;
        return x > b[0] - more && x < b[3] + more && y > b[1] - more && y < b[4] + more && z > b[2] - more && z < b[5] + more;
    }

    private interface At {
        double at(double x, double y, double z);
    }

    private static Shape of(double x0, double y0, double z0, double x1, double y1, double z1, At at) {
        return new Shape(x0, y0, z0, x1, y1, z1) {
            @Override
            public double at(double x, double y, double z) {
                return at.at(x, y, z);
            }
        };
    }

    // ------------------------------------------------------------------------------------------------------------------- the solids

    public static Shape ball(double cx, double cy, double cz, double r) {
        return of(cx - r, cy - r, cz - r, cx + r, cy + r, cz + r, (x, y, z) -> Math.sqrt(sq(x - cx) + sq(y - cy) + sq(z - cz)) - r);
    }

    /** An egg of radii (rx, ry, rz). */
    public static Shape egg(double cx, double cy, double cz, double rx, double ry, double rz) {
        return of(cx - rx, cy - ry, cz - rz, cx + rx, cy + ry, cz + rz, (x, y, z) -> {
            double a = (x - cx) / rx;
            double b = (y - cy) / ry;
            double c = (z - cz) / rz;
            double k0 = Math.sqrt(a * a + b * b + c * c);
            double k1 = Math.sqrt(sq(a / rx) + sq(b / ry) + sq(c / rz));
            return k1 < 1.0E-9 ? -Math.min(rx, Math.min(ry, rz)) : k0 * (k0 - 1.0) / k1;
        });
    }

    /** A limb: round, from a (radius ra) to b (radius rb). */
    public static Shape limb(double[] a, double ra, double[] b, double rb) {
        double r = Math.max(ra, rb);
        double bx = b[0] - a[0];
        double by = b[1] - a[1];
        double bz = b[2] - a[2];
        double l2 = Math.max(1.0E-9, bx * bx + by * by + bz * bz);
        return of(Math.min(a[0], b[0]) - r, Math.min(a[1], b[1]) - r, Math.min(a[2], b[2]) - r, Math.max(a[0], b[0]) + r, Math.max(a[1], b[1]) + r,
            Math.max(a[2], b[2]) + r, (x, y, z) -> {
                double t = Math.max(0.0, Math.min(1.0, ((x - a[0]) * bx + (y - a[1]) * by + (z - a[2]) * bz) / l2));
                return Math.sqrt(sq(x - a[0] - bx * t) + sq(y - a[1] - by * t) + sq(z - a[2] - bz * t)) - (ra + (rb - ra) * t);
            });
    }

    /** A box of half sizes (hx, hy, hz), its edges rounded by r. */
    public static Shape block(double cx, double cy, double cz, double hx, double hy, double hz, double r) {
        return of(cx - hx, cy - hy, cz - hz, cx + hx, cy + hy, cz + hz, (x, y, z) -> {
            double a = Math.abs(x - cx) - hx + r;
            double b = Math.abs(y - cy) - hy + r;
            double c = Math.abs(z - cz) - hz + r;
            return Math.sqrt(sq(Math.max(a, 0.0)) + sq(Math.max(b, 0.0)) + sq(Math.max(c, 0.0))) + Math.min(Math.max(a, Math.max(b, c)), 0.0) - r;
        });
    }

    /** An upright drum from y0 to y1, its radius r0 at the foot and r1 at the top. */
    public static Shape drum(double cx, double cz, double y0, double y1, double r0, double r1) {
        double r = Math.max(r0, r1);
        return of(cx - r, y0, cz - r, cx + r, y1, cz + r, (x, y, z) -> {
            double t = Math.max(0.0, Math.min(1.0, (y - y0) / (y1 - y0)));
            double d = Math.sqrt(sq(x - cx) + sq(z - cz)) - (r0 + (r1 - r0) * t);
            double h = Math.max(y0 - y, y - y1);
            return Math.min(Math.max(d, h), 0.0) + Math.sqrt(sq(Math.max(d, 0.0)) + sq(Math.max(h, 0.0)));
        });
    }

    /** An upright drum turned to a profile: for each step {top y, radius}, from {@code y0} up. In halves of a block it comes out as mouldings. */
    public static Shape lathe(double cx, double cz, double y0, double[]... steps) {
        Shape[] all = new Shape[steps.length];
        double y = y0;
        for (int i = 0; i < steps.length; i++) {
            all[i] = drum(cx, cz, y, steps[i][0], steps[i][1], steps[i][1]);
            y = steps[i][0];
        }
        return join(0.0, all);
    }

    /** A square one: for each step {top y, half its width}. */
    public static Shape tiers(double cx, double cz, double y0, double[]... steps) {
        Shape[] all = new Shape[steps.length];
        double y = y0;
        for (int i = 0; i < steps.length; i++) {
            double x = steps[i][1];
            double z = steps[i].length > 2 ? steps[i][2] : x;
            all[i] = block(cx, (y + steps[i][0]) * 0.5, cz, x, (steps[i][0] - y) * 0.5, z, 0.0);
            y = steps[i][0];
        }
        return join(0.0, all);
    }

    /** An upright ring lying flat: radius {@code r}, {@code t} thick. */
    public static Shape ring(double cx, double cy, double cz, double r, double t) {
        return of(cx - r - t, cy - t, cz - r - t, cx + r + t, cy + t, cz + r + t, (x, y, z) -> {
            double q = Math.sqrt(sq(x - cx) + sq(z - cz)) - r;
            return Math.sqrt(q * q + sq(y - cy)) - t;
        });
    }

    /** A rope through points {@code p} (each x, y, z, radius), smooth through them: a body, a tail, a branch. */
    public static Shape rope(double[][] p, int steps) {
        int n = (p.length - 1) * steps + 1;
        double[][] q = new double[n][4];
        for (int i = 0; i < n; i++) {
            int s = Math.min(p.length - 2, i / steps);
            double t = i == n - 1 ? 1.0 : (i % steps) / (double) steps;
            double[] a = p[Math.max(0, s - 1)];
            double[] b = p[s];
            double[] c = p[s + 1];
            double[] d = p[Math.min(p.length - 1, s + 2)];
            for (int k = 0; k < 4; k++) {
                q[i][k] = 0.5 * (2.0 * b[k] + (c[k] - a[k]) * t + (2.0 * a[k] - 5.0 * b[k] + 4.0 * c[k] - d[k]) * t * t
                    + (3.0 * b[k] - a[k] - 3.0 * c[k] + d[k]) * t * t * t);
            }
        }
        double[] box = {1.0E9, 1.0E9, 1.0E9, -1.0E9, -1.0E9, -1.0E9};
        for (double[] a : q) {
            for (int k = 0; k < 3; k++) {
                box[k] = Math.min(box[k], a[k] - a[3]);
                box[k + 3] = Math.max(box[k + 3], a[k] + a[3]);
            }
        }
        return of(box[0], box[1], box[2], box[3], box[4], box[5], (x, y, z) -> {
            double best = 1.0E9;
            for (int i = 0; i + 1 < n; i++) {
                double[] a = q[i];
                double[] b = q[i + 1];
                double bx = b[0] - a[0];
                double by = b[1] - a[1];
                double bz = b[2] - a[2];
                double l2 = Math.max(1.0E-9, bx * bx + by * by + bz * bz);
                double t = Math.max(0.0, Math.min(1.0, ((x - a[0]) * bx + (y - a[1]) * by + (z - a[2]) * bz) / l2));
                best = Math.min(best, Math.sqrt(sq(x - a[0] - bx * t) + sq(y - a[1] - by * t) + sq(z - a[2] - bz * t)) - (a[3] + (b[3] - a[3]) * t));
            }
            return best;
        });
    }

    // ------------------------------------------------------------------------------------------------------------- what is made of them

    /** All of them, blended into one another over {@code k} blocks (0: only joined). */
    public static Shape join(double k, Shape... all) {
        double[] b = {1.0E9, 1.0E9, 1.0E9, -1.0E9, -1.0E9, -1.0E9};
        for (Shape s : all) {
            for (int i = 0; i < 3; i++) {
                b[i] = Math.min(b[i], s.box[i]);
                b[i + 3] = Math.max(b[i + 3], s.box[i + 3]);
            }
        }
        double g = k * 0.25;
        return of(b[0] - g, b[1] - g, b[2] - g, b[3] + g, b[4] + g, b[5] + g, (x, y, z) -> {
            double d = 1.0E9;
            for (Shape s : all) {
                if (!s.near(x, y, z, 2.0 + k)) {
                    continue;
                }
                double e = s.at(x, y, z);
                if (k <= 0.0) {
                    d = Math.min(d, e);
                } else {
                    double h = Math.max(k - Math.abs(d - e), 0.0) / k;
                    d = Math.min(d, e) - h * h * k * 0.25;
                }
            }
            return d;
        });
    }

    /** This with {@code gone} cut out of it, the edge rounded over {@code k}. */
    public final Shape cut(double k, Shape... gone) {
        Shape me = this;
        return of(this.box[0], this.box[1], this.box[2], this.box[3], this.box[4], this.box[5], (x, y, z) -> {
            double d = me.at(x, y, z);
            for (Shape s : gone) {
                if (!s.near(x, y, z, 1.5 + k)) {
                    continue;
                }
                double e = -s.at(x, y, z);
                double h = k <= 0.0 ? 0.0 : Math.max(k - Math.abs(d - e), 0.0) / k;
                d = Math.max(d, e) + h * h * k * 0.25;
            }
            return d;
        });
    }

    /** Only what of this lies in {@code within} too. */
    public final Shape and(Shape within) {
        Shape me = this;
        return of(Math.max(this.box[0], within.box[0]), Math.max(this.box[1], within.box[1]), Math.max(this.box[2], within.box[2]), Math.min(this.box[3],
            within.box[3]), Math.min(this.box[4], within.box[4]), Math.min(this.box[5], within.box[5]), (x, y, z) -> Math.max(me.at(x, y, z), within.at(x, y, z)));
    }

    /** Only what of this lies under the plane through {@code p} whose outward side is {@code n} (a unit). */
    public final Shape below(double[] p, double[] n) {
        Shape me = this;
        return of(this.box[0], this.box[1], this.box[2], this.box[3], this.box[4], this.box[5], (x, y, z) -> Math.max(me.at(x, y, z), (x - p[0]) * n[0] + (y - p[1]) * n[1]
            + (z - p[2]) * n[2]));
    }

    /** This hollowed: a skin {@code t} thick. */
    public final Shape shell(double t) {
        Shape me = this;
        return of(this.box[0], this.box[1], this.box[2], this.box[3], this.box[4], this.box[5], (x, y, z) -> {
            double d = me.at(x, y, z);
            return Math.max(d, -d - t);
        });
    }

    /** This made rough as a hillside: up to {@code far} blocks out or in, in lumps {@code size} wide; left smooth where {@code smooth} (null: nowhere) is near. */
    public final Shape rough(long seed, double far, double size, Shape smooth) {
        Shape me = this;
        double[] b = this.box;
        return of(b[0] - far, b[1] - far, b[2] - far, b[3] + far, b[4] + far, b[5] + far, (x, y, z) -> {
            double d = me.at(x, y, z);
            if (Math.abs(d) > far * 1.2) {
                return d;
            }
            double k = smooth == null ? 1.0 : Math.max(0.0, Math.min(1.0, smooth.at(x, y, z) / 4.0));
            // steps and ledges: more along the height than across
            return d + k * far * (0.7 * Grain.soft(seed, x / size, y / (size * 0.6), z / size) + 0.3 * Grain.soft(seed + 7, x / size * 2.6, y / size * 3.2, z / size * 2.6));
        });
    }

    /** This moved, turned and sized by {@code m}. */
    public final Shape placed(Turn m) {
        Shape me = this;
        double[] b = {1.0E9, 1.0E9, 1.0E9, -1.0E9, -1.0E9, -1.0E9};
        for (int c = 0; c < 8; c++) {
            double[] p = m.out(this.box[(c & 1) == 0 ? 0 : 3], this.box[(c & 2) == 0 ? 1 : 4], this.box[(c & 4) == 0 ? 2 : 5]);
            for (int i = 0; i < 3; i++) {
                b[i] = Math.min(b[i], p[i]);
                b[i + 3] = Math.max(b[i + 3], p[i]);
            }
        }
        return of(b[0], b[1], b[2], b[3], b[4], b[5], (x, y, z) -> {
            double[] p = m.in(x, y, z);
            return me.at(p[0], p[1], p[2]) * m.size;
        });
    }

    /** This and itself in a mirror at x 0. */
    public final Shape both() {
        Shape me = this;
        double most = Math.max(Math.abs(this.box[0]), Math.abs(this.box[3]));
        return of(-most, this.box[1], this.box[2], most, this.box[4], this.box[5], (x, y, z) -> Math.min(me.at(x, y, z), me.at(-x, y, z)));
    }

    static double sq(double v) {
        return v * v;
    }
}
