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
package com.hexhaki.piece.clash;

/**
 * 6.2.6 (THE WILL OF BATTLE, stage 5): where two attacks actually meet, in three dimensions (pure; tested in ClashTests). Every shape is
 * a capsule: a line with a radius round it. A melee strike is the line from its user's chest along the full 3D look (pitch kept, so a
 * fighter diving from above meets one looking up at it) to its reach ({@link #strike}); a beam is its line from its origin to its tip; a
 * projectile is a sphere swept along the step it takes in a tick, so a fast one never passes through another between two server ticks
 * ({@link #spheres}, {@link #sphereCapsule}). Each test answers with a {@link Contact}: when in the tick they first touch (0 to 1) and
 * the point they touch at (where the clash is drawn, never simply halfway between their users).
 */
public final class ClashSweep {
    /** First contact: {@code t} (0 to 1 through the tick, 0 for two still shapes) and the point (world). */
    public record Contact(double t, double x, double y, double z) {
        public double[] point() {
            return new double[] {this.x, this.y, this.z};
        }
    }

    /** A strike's line starts this far along the look from its user's chest (the shoulder and the first of the arm). */
    public static final double START = 0.25;
    /** The body's half width taken off a melee attack's reach for its strike line (its reach is to a struck body's middle). */
    public static final double BODY = 0.3;
    /** How square a striker must face the other: the cosine of the most its 3D look may be off the line to them (60 degrees). */
    public static final double FACING = 0.5;
    static final double EPS = 1.0E-9;

    private ClashSweep() {
    }

    /** A melee strike's line: from {@code chest} along {@code look} (unit) for {@code reach} less the body's half width. */
    public static double[][] strike(double[] chest, double[] look, double reach) {
        double[] u = unit(look);
        double end = Math.max(START + 0.1, reach - BODY);
        return new double[][] {add(chest, u, START), add(chest, u, end)};
    }

    /** Whether one at {@code from} looking along {@code look} faces {@code to}, in 3D (within 60 degrees; a point on it always does). */
    public static boolean faces(double[] look, double[] from, double[] to) {
        double[] d = sub(to, from);
        double dl = len(d);
        if (dl < 1.0E-6) {
            return true;
        }
        double ll = len(look);
        if (ll < 1.0E-6) {
            return false;
        }
        return dot(look, d) / (ll * dl) >= FACING;
    }

    /**
     * Two melee strikes, A's from {@code chestA} along {@code lookA} reaching {@code reachA} (radius {@code ra}) and B's likewise: they
     * meet only when each faces the other in 3D and their lines come within both radii; the contact is where they meet (the middle of
     * the stretch where they overlap, when they come straight at each other).
     */
    public static Contact strikes(double[] chestA, double[] lookA, double reachA, double ra, double[] chestB, double[] lookB, double reachB,
                                  double rb) {
        if (!faces(lookA, chestA, chestB) || !faces(lookB, chestB, chestA)) {
            return null;
        }
        double[][] a = strike(chestA, lookA, reachA);
        double[][] b = strike(chestB, lookB, reachB);
        return capsules(a[0], a[1], ra, b[0], b[1], rb);
    }

    /**
     * Two capsules held still this tick (two beams, two strikes): null if they do not touch, else the contact between their nearest
     * points, the radii's shares apart.
     */
    public static Contact capsules(double[] p0, double[] p1, double rp, double[] q0, double[] q1, double rq) {
        double[] c = closest(p0, p1, q0, q1);
        double r = rp + rq;
        if (c[2] > r * r + EPS) {
            return null;
        }
        double[] pa = lerp(p0, p1, c[0]);
        double[] pb = lerp(q0, q1, c[1]);
        double share = r < EPS ? 0.5 : rp / r;
        double[] at = lerp(pa, pb, share);
        return new Contact(0.0, at[0], at[1], at[2]);
    }

    /**
     * Two spheres moving through a tick, A's from {@code a0} to {@code a1} (radius {@code ra}), B's from {@code b0} to {@code b1}: the
     * first moment they touch and where, or null if they do not (two fast projectiles crossing between ticks are caught here).
     */
    public static Contact spheres(double[] a0, double[] a1, double ra, double[] b0, double[] b1, double rb) {
        double[] d = sub(a0, b0);
        double[] v = sub(sub(a1, a0), sub(b1, b0));
        double r = ra + rb;
        double c = dot(d, d) - r * r;
        double t;
        if (c <= 0.0) {
            t = 0.0;
        } else {
            double a = dot(v, v);
            double b = dot(d, v);
            if (a < EPS || b >= 0.0) {
                return null; // not moving toward each other
            }
            double disc = b * b - a * c;
            if (disc < 0.0) {
                return null;
            }
            t = (-b - Math.sqrt(disc)) / a;
            if (t < 0.0 || t > 1.0) {
                return null;
            }
        }
        double[] pa = lerp(a0, a1, t);
        double[] pb = lerp(b0, b1, t);
        double[] at = lerp(pa, pb, r < EPS ? 0.5 : ra / r);
        return new Contact(t, at[0], at[1], at[2]);
    }

    /**
     * A sphere moving from {@code a0} to {@code a1} (radius {@code ra}) through a tick against a capsule held still (a beam, a strike;
     * radius {@code rq}): the first moment it touches and where, or null.
     */
    public static Contact sphereCapsule(double[] a0, double[] a1, double ra, double[] q0, double[] q1, double rq) {
        double r = ra + rq;
        double[] c = closest(a0, a1, q0, q1);
        if (c[2] > r * r + EPS) {
            return null;
        }
        double lo = 0.0;
        double hi = c[0];
        if (distSq(a0, q0, q1) <= r * r) {
            hi = 0.0;
        } else {
            for (int i = 0; i < 30; i++) {
                double mid = (lo + hi) * 0.5;
                if (distSq(lerp(a0, a1, mid), q0, q1) <= r * r) {
                    hi = mid;
                } else {
                    lo = mid;
                }
            }
        }
        double[] pa = lerp(a0, a1, hi);
        double[] pq = lerp(q0, q1, along(pa, q0, q1));
        double[] at = lerp(pa, pq, r < EPS ? 0.5 : ra / r);
        return new Contact(hi, at[0], at[1], at[2]);
    }

    /**
     * Two upright columns moving through a tick (a sword's flying slash is a wall of air standing up, {@code ha} and {@code hb} its half
     * heights; a ball is a column as tall as it is wide): their circles across the ground sweep into each other while their heights
     * overlap. The contact sits where they touch across the ground, in the middle of the heights both share.
     */
    public static Contact columns(double[] a0, double[] a1, double ra, double ha, double[] b0, double[] b1, double rb, double hb) {
        Contact flat = spheres(flat(a0), flat(a1), ra, flat(b0), flat(b1), rb);
        if (flat == null) {
            return null;
        }
        double ya = a0[1] + (a1[1] - a0[1]) * flat.t();
        double yb = b0[1] + (b1[1] - b0[1]) * flat.t();
        double lo = Math.max(ya - ha, yb - hb);
        double hi = Math.min(ya + ha, yb + hb);
        if (lo > hi + EPS) {
            return null;
        }
        return new Contact(flat.t(), flat.x(), (lo + hi) * 0.5, flat.z());
    }

    /**
     * An upright column moving from {@code a0} to {@code a1} (radius {@code ra} across, half height {@code ha}) against a capsule held
     * still (a strike, a beam): its circle sweeping into the capsule's shadow on the ground while the capsule passes within its height.
     */
    public static Contact columnCapsule(double[] a0, double[] a1, double ra, double ha, double[] q0, double[] q1, double rq) {
        Contact flat = sphereCapsule(flat(a0), flat(a1), ra, flat(q0), flat(q1), rq);
        if (flat == null) {
            return null;
        }
        double[] pa = lerp(a0, a1, flat.t());
        double[] pq = lerp(q0, q1, along(flat(pa), flat(q0), flat(q1)));
        if (Math.abs(pq[1] - pa[1]) > ha + rq + EPS) {
            return null;
        }
        return new Contact(flat.t(), flat.x(), Math.max(pa[1] - ha, Math.min(pa[1] + ha, pq[1])), flat.z());
    }

    static double[] flat(double[] p) {
        return new double[] {p[0], 0.0, p[2]};
    }

    /**
     * The nearest points of segments P (p0 to p1) and Q (q0 to q1): {s, t, squared distance}, s along P and t along Q (0 to 1). Two
     * parallel segments meet in the middle of the stretch where they overlap (two strikes coming straight at each other meet between
     * them, not at either fist).
     */
    public static double[] closest(double[] p0, double[] p1, double[] q0, double[] q1) {
        double[] d1 = sub(p1, p0);
        double[] d2 = sub(q1, q0);
        double[] r = sub(p0, q0);
        double a = dot(d1, d1);
        double e = dot(d2, d2);
        double f = dot(d2, r);
        double s;
        double t;
        if (a <= EPS && e <= EPS) {
            s = 0.0;
            t = 0.0;
        } else if (a <= EPS) {
            s = 0.0;
            t = clamp(f / e);
        } else {
            double c = dot(d1, r);
            if (e <= EPS) {
                t = 0.0;
                s = clamp(-c / a);
            } else {
                double b = dot(d1, d2);
                double denom = a * e - b * b;
                if (denom <= 1.0E-7 * a * e) {
                    // parallel: the middle of Q's shadow on P, within P
                    double sq0 = clamp(dot(sub(q0, p0), d1) / a);
                    double sq1 = clamp(dot(sub(q1, p0), d1) / a);
                    s = (sq0 + sq1) * 0.5;
                } else {
                    s = clamp((b * f - c * e) / denom);
                }
                t = (b * s + f) / e;
                if (t < 0.0) {
                    t = 0.0;
                    s = clamp(-c / a);
                } else if (t > 1.0) {
                    t = 1.0;
                    s = clamp((b - c) / a);
                }
            }
        }
        double[] cp = lerp(p0, p1, s);
        double[] cq = lerp(q0, q1, t);
        double[] g = sub(cp, cq);
        return new double[] {s, t, dot(g, g)};
    }

    /** How far along segment Q (0 to 1) the point nearest {@code p} lies. */
    static double along(double[] p, double[] q0, double[] q1) {
        double[] d = sub(q1, q0);
        double l = dot(d, d);
        return l < EPS ? 0.0 : clamp(dot(sub(p, q0), d) / l);
    }

    /** Squared distance from {@code p} to segment Q. */
    static double distSq(double[] p, double[] q0, double[] q1) {
        double[] c = lerp(q0, q1, along(p, q0, q1));
        double[] g = sub(p, c);
        return dot(g, g);
    }

    static double[] lerp(double[] a, double[] b, double t) {
        return new double[] {a[0] + (b[0] - a[0]) * t, a[1] + (b[1] - a[1]) * t, a[2] + (b[2] - a[2]) * t};
    }

    static double[] add(double[] a, double[] u, double k) {
        return new double[] {a[0] + u[0] * k, a[1] + u[1] * k, a[2] + u[2] * k};
    }

    static double[] sub(double[] a, double[] b) {
        return new double[] {a[0] - b[0], a[1] - b[1], a[2] - b[2]};
    }

    static double dot(double[] a, double[] b) {
        return a[0] * b[0] + a[1] * b[1] + a[2] * b[2];
    }

    static double len(double[] a) {
        return Math.sqrt(dot(a, a));
    }

    static double[] unit(double[] a) {
        double l = len(a);
        return l < EPS ? new double[] {0.0, 0.0, 1.0} : new double[] {a[0] / l, a[1] / l, a[2] / l};
    }

    static double clamp(double v) {
        return Math.max(0.0, Math.min(1.0, v));
    }
}
