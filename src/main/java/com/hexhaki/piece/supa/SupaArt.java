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

import com.hexhaki.piece.dragon.FireMesh;
import com.hexhaki.piece.lucci.FangArt;
import com.hexhaki.piece.style.StyleShow;

/**
 * The Supa Supa no Mi's cuts, as meshes (dragon/FireMesh's sink): steel, never a petal of light. What flies is a blade of the same mirrored
 * metal as those on the body (supa/SupaSteel's own shading, worked out for the eye that sees it) with a white razor along its edge and torn air
 * behind it: the flying slash ({@link #crescent}), Atomic Spar's X ({@link #crossed}) and the saw it can be stopped into ({@link #saw}), the
 * daggers of a burst ({@link #burst}). Round the body: the trail an edge leaves ({@link #trail}, from the clip's own keyframes, so it is one
 * smooth arc at any frame rate), Spar Break's whirl of blades ({@link #whirl}), the great drill of Spiral Hollow ({@link #bore}), the pass of
 * Sparkling Daisy ({@link #pass}) and its flower ({@link #bloom}). Where a blow lands: the cut opening ({@link #gash}) and the sparks steel
 * throws ({@link #sparks}). Under Armament all of it is the katanas' dark purple. Pure: positions are relative to the eye, ages in ticks.
 */
public final class SupaArt {
    private SupaArt() {
    }

    /** How long each lasts (ticks). */
    public static final double SPARK_LIFE = 12.0;
    public static final double GASH_LIFE = 8.0;
    public static final double BLOOM_LIFE = 24.0;
    public static final double BURST_LIFE = 15.0;
    public static final double GLANCE_LIFE = 6.0;
    /** How long a flying slash takes to thin away at the end of its flight. */
    public static final double FADE = 4.0;

    private static final int[] BARE = {0xFFFFFF, 0xDCE8F5, 0x93AECB, 0x3E5877};
    private static final int[] COATED = {0xF3E6FF, 0xAE84EA, 0x4F2C80, 0x140922};

    /** Light {@code k} of a cut (0 its edge, 3 the last of its afterglow) under {@code coat}, {@code alpha} of it (0 to 1). */
    static int light(int k, double coat, double alpha) {
        return FireMesh.argb(alpha, tint(k, coat));
    }

    static int tint(int k, double coat) {
        return FireMesh.mix(BARE[k], COATED[k], Math.max(0.0, Math.min(1.0, coat)));
    }

    private static int[] lit(double coat) {
        return new int[] {tint(0, coat), tint(1, coat), tint(2, coat), tint(3, coat)};
    }

    public static double smooth(double from, double to, double v) {
        double t = Math.max(0.0, Math.min(1.0, (v - from) / (to - from)));
        return t * t * (3.0 - 2.0 * t);
    }

    /** Out past 1 and back to it (a blade springing out). */
    public static double spring(double t) {
        if (t <= 0.0) {
            return 0.0;
        }
        if (t >= 1.0) {
            return 1.0;
        }
        double u = t - 1.0;
        return 1.0 + 2.2 * u * u * u + 1.2 * u * u;
    }

    private static int many(double n, int least) {
        return Math.max(least, (int) Math.round(n * (0.35 + 0.65 * FireMesh.quality)));
    }

    private static final double[] Q = new double[12];
    private static final int[] C = new int[4];

    private static void quad(FireMesh.Sink out, double[] a, double[] b, double[] c, double[] d, int ca, int cb, int cc, int cd) {
        if ((ca | cb | cc | cd) >>> 24 == 0) {
            return;
        }
        System.arraycopy(a, 0, Q, 0, 3);
        System.arraycopy(b, 0, Q, 3, 3);
        System.arraycopy(c, 0, Q, 6, 3);
        System.arraycopy(d, 0, Q, 9, 3);
        C[0] = ca;
        C[1] = cb;
        C[2] = cc;
        C[3] = cd;
        out.quad(Q, C);
    }

    private static double[] cross(double[] a, double[] b) {
        return new double[] {a[1] * b[2] - a[2] * b[1], a[2] * b[0] - a[0] * b[2], a[0] * b[1] - a[1] * b[0]};
    }

    private static double[] unit(double[] a) {
        double l = Math.max(1.0E-9, Math.sqrt(a[0] * a[0] + a[1] * a[1] + a[2] * a[2]));
        return new double[] {a[0] / l, a[1] / l, a[2] / l};
    }

    /** A direction's right and up (level unless it runs straight up or down). */
    static double[][] basis(double x, double y, double z) {
        double[] d = unit(new double[] {x, y, z});
        double[] up = Math.abs(d[1]) > 0.97 ? new double[] {0, 0, 1} : new double[] {0, 1, 0};
        double[] r = unit(cross(d, up));
        return new double[][] {d, r, cross(r, d)};
    }

    static double[] to(double[] o, double[][] b, double d, double r, double u) {
        return new double[] {o[0] + b[0][0] * d + b[1][0] * r + b[2][0] * u, o[1] + b[0][1] * d + b[1][1] * r + b[2][1] * u,
            o[2] + b[0][2] * d + b[1][2] * r + b[2][2] * u};
    }

    static double[][] rolled(double[][] b, double turn) {
        double c = Math.cos(turn);
        double s = Math.sin(turn);
        double[] r = {b[1][0] * c + b[2][0] * s, b[1][1] * c + b[2][1] * s, b[1][2] * c + b[2][2] * s};
        double[] u = {b[2][0] * c - b[1][0] * s, b[2][1] * c - b[1][1] * s, b[2][2] * c - b[1][2] * s};
        return new double[][] {b[0], r, u};
    }

    private static double[] toward(double[] a, double[] b, double t) {
        return new double[] {a[0] + (b[0] - a[0]) * t, a[1] + (b[1] - a[1]) * t, a[2] + (b[2] - a[2]) * t};
    }

    private static final double[] NONE = new double[3];

    /**
     * The mirrored metal at {@code p} (from the eye) on a face looking along {@code d}, {@code r}, {@code u} of {@code b}, {@code tone} of its
     * brightness: SupaSteel's own, on the axes of the eye that sees it from there (either side of the face shines).
     */
    private static int metal(double[] p, double[][] b, double d, double r, double u, double tone, double coat, double alpha) {
        double[] n = unit(to(NONE, b, d, r, u));
        double[] z = unit(new double[] {-p[0], -p[1], -p[2]});
        double h = Math.max(1.0E-6, Math.hypot(z[0], z[2]));
        double[] x = {z[2] / h, 0.0, -z[0] / h};
        double[] y = cross(z, x);
        double nz = n[0] * z[0] + n[1] * z[1] + n[2] * z[2];
        double side = nz < 0.0 ? -1.0 : 1.0;
        return FireMesh.argb(alpha, SupaSteel.shade(side * (n[0] * x[0] + n[2] * x[2]), side * (n[0] * y[0] + n[1] * y[1] + n[2] * y[2]), side * nz, tone, coat, 0.0));
    }

    // ------------------------------------------------------------------------------------------------------ a blade's trail

    /** A clip: where the body is at a tick of it (client/npc/StylePoser.sample). */
    public interface Clip {
        float[][] at(double tick);
    }

    /** The fruit's clips, by the number a client is told one by (server/SupaMoves.CLIP). */
    public static final java.util.List<String> CLIPS = java.util.List.of("supa_claw_1", "supa_claw_2", "supa_claw_3", "supa_claw_4", "supa_slash_r",
        "supa_slash_l", "supa_draw", "supa_release", "supa_spar", "supa_drill", "supa_drill_end", "supa_skate", "supa_stride", "supa_spider",
        "supa_burst", "supa_daisy", "supa_daisy_cut", "supa_break", "supa_spin", "supa_daisy_back", "supa_break_end");

    /** When a clip's edges cut: from this tick to that, on which side (1 the right arm's, 2 the left's, 3 both), with the finger blades or the arm's. */
    public record Cut(double from, double to, int sides, boolean claws) {
    }

    /** The cut in {@code clip}, null where it has none: only a strike leaves a trail, never the arm drawn back for it. */
    public static Cut cut(String clip) {
        return switch (clip) {
            case "supa_claw_1" -> new Cut(1, 6, 1, true);
            case "supa_claw_2" -> new Cut(1, 6, 2, true);
            case "supa_claw_3" -> new Cut(1, 6, 3, true);
            case "supa_claw_4" -> new Cut(1, 7.9, 3, true);
            case "supa_slash_r", "supa_release" -> new Cut(1, 7, 1, false);
            case "supa_slash_l" -> new Cut(1, 7, 2, false);
            case "supa_spar" -> new Cut(4, 9, 3, false);
            case "supa_burst" -> new Cut(3, 7, 3, false);
            case "supa_daisy_cut" -> new Cut(0, 5, 1, false);
            case "supa_spin" -> new Cut(1, 8.9, 3, false);
            case "supa_daisy_back" -> new Cut(2, 9.9, 1, false);
            default -> null;
        };
    }

    /** How long a trail hangs behind its edge (ticks), and in how many pieces. */
    static final double TRAIL = 2.4;
    static final int TRAIL_STEPS = 34;
    /** And no longer than this behind it (blocks): a body whirling round draws sweeps, never whole hoops. */
    static final double TRAIL_LONG = 3.0;
    /** The arm blade's cutting edge in the arm's frame (px): from here to its point. */
    static final double[] EDGE_ROOT = {-6.0, 9.0, 1.6};
    static final double[] EDGE_TIP = {-6.3, 26.0, 1.9};
    /** The rows across a trail: how far in from the edge's point each is, and how much of the trail's light it has. */
    private static final double[] TRAIL_IN = {0.0, 0.16, 0.55, 1.0};
    private static final double[] TRAIL_LIGHT = {0.8, 1.0, 0.55, 0.0};

    /**
     * What a blade's edge has just swept, {@code age} ticks into {@code clip}: the arm blade's one broad arc, or ({@code claws}) the finger
     * blades' four. Only a fast edge leaves one: it comes and goes with the edge's speed, its inner side torn into streaks.
     */
    public static void trail(FireMesh.Sink out, Clip clip, Cut cut, double age, boolean right, StyleShow.Place place, double coat, double alpha) {
        double head = Math.min(age, cut.to);
        double span = Math.min(TRAIL, age - cut.from);
        if (span <= 0.05 || head <= age - TRAIL) {
            return;
        }
        boolean claws = cut.claws;
        int n = many(TRAIL_STEPS, 14);
        int blades = claws ? 4 : 1;
        double[][][] in = new double[blades][n + 1][3];
        double[][][] tip = new double[blades][n + 1][3];
        double[] when = new double[n + 1];
        for (int i = 0; i <= n; i++) {
            when[i] = Math.min(head, age - span * i / n);
            float[][] pose = clip.at(when[i]);
            for (int k = 0; k < blades; k++) {
                if (claws) {
                    double s = Math.sin(SupaSteel.CLAW_FAN[k]);
                    double x = SupaSteel.CLAW_X[k];
                    place.put(SupaRig.arm(pose, right, x + s * 3.4, 9.5 + 3.4 * SupaSteel.CLAW_LONG[k], 1.2), in[k][i]);
                    place.put(SupaRig.arm(pose, right, x + s * 9.8, 9.5 + 9.8 * SupaSteel.CLAW_LONG[k], 3.8), tip[k][i]);
                } else {
                    place.put(SupaRig.arm(pose, right, EDGE_ROOT[0], EDGE_ROOT[1], EDGE_ROOT[2]), in[k][i]);
                    place.put(SupaRig.arm(pose, right, EDGE_TIP[0], EDGE_TIP[1], EDGE_TIP[2]), tip[k][i]);
                }
            }
        }
        double per = n / span;
        double[][][] at = new double[2][TRAIL_IN.length][];
        double[][] show = new double[2][TRAIL_IN.length];
        for (int k = 0; k < blades; k++) {
            double gone = 0.0;
            for (int i = 0; i <= n; i++) {
                int a = Math.max(0, i - 1);
                int b = Math.min(n, i + 1);
                double dx = tip[k][a][0] - tip[k][b][0];
                double dy = tip[k][a][1] - tip[k][b][1];
                double dz = tip[k][a][2] - tip[k][b][2];
                double far = Math.sqrt(dx * dx + dy * dy + dz * dz) / (b - a);
                double speed = far * per;
                double old = Math.min(1.0, Math.max(i / (double) n * span / TRAIL, gone / TRAIL_LONG));
                gone += far;
                double p = smooth(0.16, 0.7, speed) * (1.0 - old) * smooth(cut.from, cut.from + 0.7, when[i]) * alpha;
                // the older, the thinner, and the more it is torn
                double torn = 0.75 + 0.45 * FireMesh.noise(when[i] * 2.6, k * 3.1, 0.7, 5);
                double wide = (1.0 - old * 0.7) * torn;
                for (int r = 0; r < TRAIL_IN.length; r++) {
                    at[1][r] = toward(tip[k][i], in[k][i], TRAIL_IN[r] * (r < 2 ? 1.0 - old * 0.6 : wide));
                    show[1][r] = p * TRAIL_LIGHT[r] * (r == 2 ? 0.55 + 0.9 * torn * 0.5 : 1.0);
                }
                if (i > 0 && show[0][0] + show[1][0] > 0.01) {
                    for (int r = 0; r + 1 < TRAIL_IN.length; r++) {
                        quad(out, at[0][r], at[1][r], at[1][r + 1], at[0][r + 1], light(r, coat, show[0][r]), light(r, coat, show[1][r]),
                            light(r + 1, coat, show[1][r + 1]), light(r + 1, coat, show[0][r + 1]));
                    }
                }
                System.arraycopy(at[1], 0, at[0], 0, TRAIL_IN.length);
                System.arraycopy(show[1], 0, show[0], 0, TRAIL_IN.length);
            }
        }
    }

    // ------------------------------------------------------------------------------------------------------ a flying slash

    /** Half the arc a crescent spans. */
    static final double SPAN = Math.toRadians(80.0);

    /**
     * A flying slash: a blade of steel at ({@code x}, {@code y}, {@code z}) flying along ({@code dx}, {@code dy}, {@code dz}), rolled {@code tilt}
     * (radians; 0 level) about its way, {@code scale} its size (1: its horns 1.3 blocks out), {@code age} ticks old, {@code show} of it left
     * (1 whole). Two bevels of mirrored metal meeting in a ridge, a white razor ahead of them, the air it has split torn out behind it.
     */
    public static void crescent(FireMesh.Sink out, double x, double y, double z, double dx, double dy, double dz, double tilt, double scale,
                                double age, double show, double coat) {
        double born = spring(Math.min(1.0, (age + 0.8) / 2.4));
        double thin = smooth(0.0, 1.0, show);
        if (thin <= 0.0) {
            return;
        }
        double[][] b = rolled(basis(dx, dy, dz), tilt);
        double[] o = {x, y, z};
        double radius = 1.34 * scale * (0.5 + 0.5 * born);
        double deep = 0.6 * Math.pow(scale, 0.85) * born * (0.3 + 0.7 * thin);
        double tall = 0.13 * Math.pow(scale, 0.7) * born * thin;
        int n = many(24, 12);
        double[][] was = null;
        double[] shone = null;
        for (int i = 0; i <= n; i++) {
            double s = i / (double) n * 2.0 - 1.0;
            double a = s * SPAN;
            double full = Math.pow(Math.max(0.0, Math.cos(s * Math.PI / 2)), 0.7);
            double r = Math.sin(a) * radius;
            double d = Math.cos(a) * radius * 0.9 - radius * 0.44;
            double w = deep * full;
            double t = tall * full;
            double torn = 0.5 + 0.5 * FireMesh.noise(s * 5.0, age * 0.35, scale, 11);
            double far = w * (0.5 + 2.6 * torn * torn) + 0.04 * scale;
            double side = r / Math.max(0.01, radius) * 0.35;
            double[][] row = {to(o, b, d, r, 0), to(o, b, d - w * 0.13, r * 0.995, t * 0.42), to(o, b, d - w * 0.13, r * 0.995, -t * 0.42),
                to(o, b, d - w * 0.42, r * 0.985, t), to(o, b, d - w * 0.42, r * 0.985, -t), to(o, b, d - w, r * 0.965, 0),
                to(o, b, d - w - far * 0.45, r * 0.95, t * 0.3), to(o, b, d - w - far, r * 0.93, 0), {side}};
            double p = Math.min(1.0, full * 3.0) * thin;
            if (was != null) {
                double q = shone[0];
                double wasSide = was[8][0];
                for (int k = 0; k < 2; k++) {
                    double up = k == 0 ? 1.0 : -1.0;
                    // the razor, the bevel up to the ridge, the long hollow behind it
                    quad(out, was[0], row[0], row[1 + k], was[1 + k], light(0, coat, q), light(0, coat, p), light(0, coat, p), light(0, coat, q));
                    quad(out, was[1 + k], row[1 + k], row[3 + k], was[3 + k], metal(was[1 + k], b, 0.45, wasSide, up, 1.18, coat, q),
                        metal(row[1 + k], b, 0.45, side, up, 1.18, coat, p), metal(row[3 + k], b, 0.2, side, up, 1.05, coat, p),
                        metal(was[3 + k], b, 0.2, wasSide, up, 1.05, coat, q));
                    quad(out, was[3 + k], row[3 + k], row[5], was[5], metal(was[3 + k], b, -0.5, wasSide, up, 0.86, coat, q),
                        metal(row[3 + k], b, -0.5, side, up, 0.86, coat, p), metal(row[5], b, -0.85, side, up, 0.95, coat, p * 0.85),
                        metal(was[5], b, -0.85, wasSide, up, 0.95, coat, q * 0.85));
                }
                quad(out, was[5], row[5], row[6], was[6], light(1, coat, q * 0.7), light(1, coat, p * 0.7), light(2, coat, p * 0.42 * (0.4 + torn)),
                    light(2, coat, q * 0.42 * (0.4 + shone[1])));
                quad(out, was[6], row[6], row[7], was[7], light(2, coat, q * 0.42 * (0.4 + shone[1])), light(2, coat, p * 0.42 * (0.4 + torn)), light(3, coat, 0),
                    light(3, coat, 0));
            }
            was = row;
            shone = new double[] {p, torn};
        }
    }

    /** Atomic Spar's X: two blades crossed on one way, rolled {@code turn}. */
    public static void crossed(FireMesh.Sink out, double x, double y, double z, double dx, double dy, double dz, double turn, double scale, double age,
                               double show, double coat) {
        crescent(out, x, y, z, dx, dy, dz, turn + Math.PI / 4, scale, age, show, coat);
        crescent(out, x, y, z, dx, dy, dz, turn - Math.PI / 4, scale, age, show, coat);
    }

    /** The saw's teeth. */
    static final int TEETH = 4;

    /**
     * Atomic Spar's X stopped in the air: a saw of four hooked blades spinning square to ({@code dx}, {@code dy}, {@code dz}), {@code radius}
     * from its middle to their points, {@code turn} (radians) how far round, {@code show} of it there; what its points sweep is torn round it.
     */
    public static void saw(FireMesh.Sink out, double x, double y, double z, double dx, double dy, double dz, double radius, double turn, double show,
                           double coat, int seed) {
        double thin = smooth(0.0, 1.0, show);
        if (thin <= 0.01) {
            return;
        }
        double[][] b = basis(dx, dy, dz);
        double[] o = {x, y, z};
        int n = many(12, 7);
        for (int k = 0; k < TEETH; k++) {
            double from = turn + k * Math.PI * 2.0 / TEETH;
            double[][] was = null;
            for (int i = 0; i <= n; i++) {
                double s = i / (double) n;
                double r = radius * (0.06 + 0.94 * s);
                double back = from - 1.15 * Math.pow(s, 1.4);
                double half = (0.34 * Math.pow(Math.sin(Math.PI * Math.min(1.0, 0.14 + 0.86 * s)), 0.8) + 0.02) / (0.35 + s) * (0.55 + 0.45 * thin);
                double t = 0.055 * radius * (1.0 - s * 0.8);
                double[][] row = {round(o, b, back + half * 0.62, r, 0), round(o, b, back + half * 0.1, r, t), round(o, b, back + half * 0.1, r, -t),
                    round(o, b, back - half * 0.62, r, 0), {back}};
                if (was != null) {
                    for (int side = 0; side < 2; side++) {
                        double up = side == 0 ? 1.0 : -1.0;
                        quad(out, was[0], row[0], row[1 + side], was[1 + side], light(0, coat, thin), light(0, coat, thin), facet(row[1 + side], b, back, 0.55, up, 1.15, coat, thin),
                            facet(was[1 + side], b, was[4][0], 0.55, up, 1.15, coat, thin));
                        quad(out, was[1 + side], row[1 + side], row[3], was[3], facet(was[1 + side], b, was[4][0], -0.45, up, 0.9, coat, thin),
                            facet(row[1 + side], b, back, -0.45, up, 0.9, coat, thin), facet(row[3], b, back, -0.8, up, 0.8, coat, thin),
                            facet(was[3], b, was[4][0], -0.8, up, 0.8, coat, thin));
                    }
                }
                was = row;
            }
            sweep(out, x, y, z, b, radius * 1.03, from - 1.1, 1.0, radius * 0.75, 0.0, 0.75 * thin, coat, seed + k);
        }
    }

    /** The point {@code r} out at angle {@code a} round {@code b}'s way, {@code d} along it. */
    private static double[] round(double[] o, double[][] b, double a, double r, double d) {
        return to(o, b, d, Math.cos(a) * r, Math.sin(a) * r);
    }

    /** The metal of a blade that lies across the ring at angle {@code a}: {@code on} how far its face leans round it, {@code up} along the way. */
    private static int facet(double[] p, double[][] b, double a, double on, double up, double tone, double coat, double alpha) {
        return metal(p, b, up, -Math.sin(a) * on, Math.cos(a) * on, tone, coat, alpha);
    }

    /**
     * What a fast point tears out of the air on its way round: an arc round {@code b}'s way at ({@code x}, {@code y}, {@code z}), {@code radius}
     * out, its head at the angle {@code head} and {@code span} radians of it behind (turning toward greater angles), bright along its outer
     * side by the head, torn {@code deep} in toward the middle, sagging {@code sag} along the way by its end.
     */
    public static void sweep(FireMesh.Sink out, double x, double y, double z, double[][] b, double radius, double head, double span, double deep, double sag,
                             double alpha, double coat, int seed) {
        if (alpha <= 0.01) {
            return;
        }
        double[] o = {x, y, z};
        int n = many(16, 8);
        double[][] was = null;
        double[] shone = null;
        for (int i = 0; i <= n; i++) {
            double s = i / (double) n;
            double a = head - span * s;
            double torn = 0.5 + 0.5 * FireMesh.noise(a * 3.0, radius, seed * 0.37, seed);
            double in = Math.min(radius * 0.85, deep * (0.3 + 0.7 * torn) * (1.0 - 0.5 * s) * smooth(0.0, 0.16, s));
            double low = -sag * s;
            double lean = 0.10 * radius * (1.0 - s);
            double p = alpha * smooth(0.0, 0.05, s) * Math.pow(1.0 - s, 1.1);
            double[][] row = {round(o, b, a, radius, low), round(o, b, a, radius - in * 0.16, low + lean * 0.3), round(o, b, a, radius - in * 0.5, low + lean * 0.15),
                round(o, b, a, radius - in, low)};
            double[] now = {p * 0.3 * (1.0 - s), p, p * (0.25 + 0.45 * torn)};
            if (was != null) {
                quad(out, was[0], row[0], row[1], was[1], light(1, coat, shone[0]), light(1, coat, now[0]), light(0, coat, now[1]), light(0, coat, shone[1]));
                quad(out, was[1], row[1], row[2], was[2], light(0, coat, shone[1]), light(0, coat, now[1]), light(2, coat, now[2]), light(2, coat, shone[2]));
                quad(out, was[2], row[2], row[3], was[3], light(2, coat, shone[2]), light(2, coat, now[2]), light(3, coat, 0), light(3, coat, 0));
            }
            was = row;
            shone = now;
        }
    }

    // ------------------------------------------------------------------------------------------------------ a cut opening

    /**
     * A cut opening at ({@code x}, {@code y}, {@code z}), seen face on: drawn from one end to the other in a tick and a half at {@code angle}
     * (radians from level), wide open for a moment, then closing to a line and gone. {@code length} from its middle to its point.
     */
    public static void gash(FireMesh.Sink out, double x, double y, double z, double angle, double length, double width, double age, double life, double coat) {
        if (age < 0.0 || age >= life) {
            return;
        }
        double[][] b = rolled(basis(-x, -y, -z), angle);
        double[] o = {x + b[0][0] * 0.12, y + b[0][1] * 0.12, z + b[0][2] * 0.12};
        double run = 1.0 - Math.pow(1.0 - Math.min(1.0, (age + 0.5) / 1.8), 3.0);
        double left = 1.0 - smooth(0.2, 1.0, age / life);
        double thick = width * left * (0.7 + 0.3 * run);
        double end = -length + 2.0 * length * run;
        int n = 12;
        double fade = Math.min(1.0, left * 1.8);
        double[][] was = null;
        for (int i = 0; i <= n; i++) {
            double t = i / (double) n;
            double r = -length + (end + length) * t;
            // full toward the end it was drawn to, a needle at the other
            double w = thick * Math.pow(Math.max(0.0, Math.sin(Math.PI * Math.pow(t, 1.35))), 1.15);
            double bow = length * 0.09 * (1.0 - (2.0 * t - 1.0) * (2.0 * t - 1.0));
            double[][] row = {to(o, b, 0, r, bow + w * 2.8), to(o, b, 0.01, r, bow + w), to(o, b, 0.05, r, bow), to(o, b, 0.01, r, bow - w * 0.8), to(o, b, 0, r, bow - w * 2.0)};
            if (was != null) {
                int glow = light(2, coat, 0.5 * fade);
                int none = light(3, coat, 0);
                int pale = light(1, coat, fade);
                int core = light(0, coat, fade);
                quad(out, was[0], row[0], row[1], was[1], none, none, glow, glow);
                quad(out, was[1], row[1], row[2], was[2], pale, pale, core, core);
                quad(out, was[2], row[2], row[3], was[3], core, core, pale, pale);
                quad(out, was[3], row[3], row[4], was[4], glow, glow, none, none);
            }
            was = row;
        }
    }

    /** Atomic Spar's mark on whoever its X met: an X glowing on them ({@code age} up to {@code wait}, brighter and brighter), then burst open. */
    public static void brand(FireMesh.Sink out, double x, double y, double z, double size, double wait, double age, double coat, int seed) {
        if (age < wait) {
            double t = age / wait;
            double throb = 0.05 + 0.02 * Math.sin(age * 2.6) + 0.07 * t * t;
            for (int k = -1; k <= 1; k += 2) {
                gash(out, x, y, z, k * Math.PI / 4, size * (0.72 + 0.12 * t), size * throb, 1.6, GASH_LIFE, coat);
            }
            return;
        }
        double open = age - wait;
        for (int k = -1; k <= 1; k += 2) {
            gash(out, x, y, z, k * Math.PI / 4, size * 2.2, size * 0.2, open, GASH_LIFE, coat);
        }
        flash(out, x, y, z, size * 1.25, open, coat);
        FangArt.needles(out, x, y, z, 0, 1, 0, Math.PI, 14, size * 2.6, size * 0.55, size * 0.034, lit(coat), open / 9.0, seed + 3);
        sparks(out, x, y, z, 0, 0.5, 0, 1.0, open, seed + 5);
    }

    /** The light something bursts in: gone in four ticks, a ball of shock running out of it. */
    static void flash(FireMesh.Sink out, double x, double y, double z, double radius, double age, double coat) {
        if (age < 0.0 || age >= 8.0) {
            return;
        }
        if (age < 3.5) {
            double f = 1.0 - age / 3.5;
            FireMesh.shell(out, x, y, z, radius * (0.3 + 0.4 * (1.0 - f)), tint(0, coat), 0.95 * f, 0.3 * f);
        }
        double run = age / 8.0;
        FireMesh.shell(out, x, y, z, radius * (0.4 + 1.05 * FangArt.ease(run)), tint(2, coat), 0.02 * (1.0 - run), 0.5 * (1.0 - run));
    }

    /** Sparkling Daisy's cuts through the body: each is two petals. */
    static final int CUTS = 4;
    /** How long the flower is held shut after the pass (ticks). */
    public static final double BREATH = 8.0;

    /**
     * Sparkling Daisy on whoever was passed, {@code size} its petals' scale, {@code wait} ticks before it opens: the one cut the blade made in
     * passing, held shut and shining; then cut after cut through the same middle, and the flower of them bursting outward.
     */
    public static void bloom(FireMesh.Sink out, double x, double y, double z, double size, double wait, double age, double coat, int seed) {
        double shut = age < wait ? 0.045 + 0.02 * Math.sin(age * 2.2) + 0.05 * age / wait : 0.0;
        if (age < wait) {
            gash(out, x, y, z, 0.12, size * 1.2, size * shut, Math.min(age, 1.6), 7.0, coat);
        }
        double open = age - wait;
        double turn = 0.12 + (seed % 7) * 0.05;
        for (int k = 0; k < CUTS; k++) {
            double a = turn + k * Math.PI * 3 / CUTS;
            gash(out, x, y, z, a, size * 2.1, size * 0.15, open + 2.0 - k * 0.65, 9.0, coat);
        }
        if (open < 0.6) {
            return;
        }
        double[][] b = basis(-x, -y, -z);
        double fly = open - 0.6;
        double far = 1.0 - Math.pow(1.0 - Math.min(1.0, fly / 12.0), 2.6);
        double left = 1.0 - smooth(0.35, 1.0, fly / 12.0);
        for (int k = 0; k < CUTS * 2 && left > 0.0; k++) {
            double a = turn + k * Math.PI / CUTS + Math.PI / CUTS / 2;
            double r = size * (0.5 + 1.75 * far);
            double[] at = to(new double[] {x, y, z}, b, 0.1, Math.cos(a) * r, Math.sin(a) * r);
            double[] way = unit(to(NONE, b, 0.15, Math.cos(a), Math.sin(a)));
            dagger(out, at, way, b[0], size * (0.72 - 0.2 * far), size * 0.17, left, coat);
        }
        flash(out, x, y, z, size * 1.7, fly, coat);
        FangArt.needles(out, x, y, z, 0, 1, 0, Math.PI, 20, size * 3.0, size * 0.6, size * 0.035, lit(coat), fly / 10.0, seed + 3);
        sparks(out, x, y, z, 0, 0.7, 0, 1.0, fly, seed + 7);
    }

    // ------------------------------------------------------------------------------------------------------ blades thrown out

    /**
     * A dagger of steel at {@code at} flying along {@code way}, its flat facing {@code face}, {@code length} from its middle to its point,
     * {@code half} its half breadth, {@code show} of it left; the light it draws after it.
     */
    static void dagger(FireMesh.Sink out, double[] at, double[] way, double[] face, double length, double half, double show, double coat) {
        double[] r = unit(cross(way, face));
        double[][] b = {way, r, cross(r, way)};
        double p = Math.min(1.0, show * 1.6);
        double[] tip = to(at, b, length, 0, 0);
        double[] tail = to(at, b, -length * 0.42, 0, 0);
        double[] left = to(at, b, -length * 0.08, -half, 0);
        double[] right = to(at, b, -length * 0.08, half, 0);
        for (int k = 0; k < 2; k++) {
            double up = k == 0 ? 1.0 : -1.0;
            double[] ridge = to(at, b, 0, 0, up * half * 0.42);
            quad(out, tip, tip, ridge, left, light(0, coat, p), light(0, coat, p), metal(ridge, b, 0.15, -0.55, up, 1.1, coat, p), light(0, coat, p));
            quad(out, tip, tip, right, ridge, light(0, coat, p), light(0, coat, p), light(1, coat, p), metal(ridge, b, 0.15, 0.55, up, 0.8, coat, p));
            quad(out, tail, tail, left, ridge, metal(tail, b, -0.5, 0, up, 0.7, coat, p), metal(tail, b, -0.5, 0, up, 0.7, coat, p), light(1, coat, p),
                metal(ridge, b, -0.3, -0.4, up, 0.9, coat, p));
            quad(out, tail, tail, ridge, right, metal(tail, b, -0.5, 0, up, 0.7, coat, p), metal(tail, b, -0.5, 0, up, 0.7, coat, p),
                metal(ridge, b, -0.3, 0.4, up, 0.75, coat, p), light(2, coat, p));
        }
        double[] end = to(at, b, -length * (0.42 + 2.2 * show), 0, 0);
        quad(out, left, right, end, end, light(1, coat, 0.55 * show), light(1, coat, 0.55 * show), light(2, coat, 0), light(2, coat, 0));
    }

    /**
     * Blades thrown out all round ({@code count} of them out to {@code reach}): the flash they leave in, the shock that runs before them, two
     * tiers of daggers, needles and sparks.
     */
    public static void burst(FireMesh.Sink out, double x, double y, double z, double reach, int count, double age, double coat, int seed) {
        if (age < 0.0 || age >= BURST_LIFE) {
            return;
        }
        double t = age / BURST_LIFE;
        double far = 0.45 + (reach - 0.45) * (1.0 - Math.pow(1.0 - t, 2.6));
        double show = 1.0 - smooth(0.42, 0.95, t);
        double[] up = {0, 1, 0};
        int n = Math.min(24, count);
        for (int k = 0; k < n; k++) {
            double a = seed * 0.37 + k * Math.PI * 2 / n;
            double tilt = k % 2 == 0 ? 0.06 : 0.42 + 0.1 * (k % 3);
            double c = Math.cos(tilt);
            double[] way = {Math.cos(a) * c, Math.sin(tilt), Math.sin(a) * c};
            double go = far * (k % 2 == 0 ? 1.0 : 0.82) * (0.92 + 0.16 * random(seed, k));
            dagger(out, new double[] {x + way[0] * go, y + way[1] * go, z + way[2] * go}, way, k % 2 == 0 ? up : cross(unit(cross(way, up)), way),
                0.5 + 0.055 * reach, 0.13 + 0.012 * reach, show, coat);
        }
        flash(out, x, y, z, reach * 0.55, age, coat);
        double run = Math.min(1.0, age / 9.0);
        double[][] level = {{0, 1, 0}, {1, 0, 0}, {0, 0, -1}};
        for (int k = 0; k < 4; k++) {
            sweep(out, x, y - 0.12 + 0.12 * k, z, level, (0.4 + reach * (0.95 - 0.09 * k) * FangArt.ease(run)), seed + k * 1.7 + age * 0.12, 2.1, 0.32 * reach, 0.1, 0.75 * (1.0 - run),
                coat, seed + k);
        }
        FangArt.needles(out, x, y, z, 0, 1, 0, 1.75, 22, reach * 1.05, 0.55 + 0.05 * reach, 0.035, lit(coat), age / 11.0, seed + 60);
        sparks(out, x, y, z, 0, 0.8, 0, 1.0, age, seed + 9);
        sparks(out, x, y, z, 0, 0.2, 0, 1.0, age, seed + 21);
    }

    // ------------------------------------------------------------------------------------------------------ the whirl

    /** How fast the whirl's blades go round (radians a tick), and when in its clip they are out. */
    public static final double WHIRLS = 1.15;

    /** How strong the whirl is {@code age} ticks into its clip (0 to 1). */
    public static double whirling(double age) {
        return smooth(4.0, 9.0, age) * (1.0 - smooth(30.0, 32.0, age));
    }

    /** Spar Break's tiers of blades: how high over the chest each is, how far out, how it lags. */
    private static final double[][] TIERS = {{-0.85, 1.35, 0.4}, {-0.45, 2.1, 1.5}, {-0.05, 2.85, 0.0}, {0.32, 3.15, 2.3}, {0.75, 2.6, 3.4}, {1.15, 1.8, 5.0}};

    /**
     * Spar Break: a body whirled so fast that its blades are everywhere at once: tiers of them round ({@code x}, {@code y}, {@code z}) (the chest),
     * each a pair of steel blades with the air they have torn drawn out behind them, wide at the shoulders, close at the feet and over the head,
     * {@code turned} (radians) how far the body has gone round, {@code power} (0 to 1) how fast it goes, {@code reach} the widest tier's.
     */
    public static void whirl(FireMesh.Sink out, double x, double y, double z, double reach, double turned, double power, double time, double coat, int seed,
                             double alpha) {
        if (power <= 0.02) {
            return;
        }
        for (int k = 0; k < TIERS.length; k++) {
            double r = TIERS[k][1] / 3.15 * reach * (0.55 + 0.45 * power);
            double wob = 0.07 * Math.sin(time * 0.5 + k * 1.9);
            double wab = 0.07 * Math.cos(time * 0.43 + k * 2.6);
            double[] up = unit(new double[] {wob, 1, wab});
            double[] side = unit(cross(up, new double[] {0, 0, 1}));
            double[][] b = {up, side, cross(up, side)};
            double[] o = {x, y + TIERS[k][0], z};
            for (int e = 0; e < 2; e++) {
                double a = turned * (k % 2 == 0 ? 1.0 : 0.86) + TIERS[k][2] + e * Math.PI;
                double[] at = round(o, b, a, r * 0.86, 0);
                double[] on = unit(to(NONE, b, 0, Math.cos(a) * 0.5 - Math.sin(a), Math.sin(a) * 0.5 + Math.cos(a)));
                dagger(out, at, on, up, 0.34 + 0.2 * r, 0.13 + 0.03 * r, 0.7 * power * alpha, coat);
                sweep(out, o[0], o[1], o[2], b, r, a, 0.9 + 0.8 * power, 0.5 * r, 0.3, 0.95 * power * alpha, coat, seed + k * 2 + e);
                sweep(out, o[0], o[1] + 0.16, o[2], b, r * 0.93, a - 0.25, 0.7 + 0.5 * power, 0.3 * r, 0.3, 0.6 * power * alpha, coat, seed + k * 2 + e + 40);
            }
        }
        FangArt.needles(out, x, y - 0.6, z, 0, 1, 0, 0.9, 9, reach * 0.9, 0.5, 0.03, lit(coat), (time * 0.11) % 1.0, seed % 1000 + (int) (time * 0.11) * 7);
    }

    // ------------------------------------------------------------------------------------------------------ the great drill

    /** How long the great drill's steel is, how wide at its shoulder, and how far its flutes tear out into the air behind that. */
    static final double BORE = 1.75;
    static final double BORE_WIDE = 0.66;
    private static final double BORE_TORN = 0.9;
    /** How far ahead of the body its point is. */
    public static final double POINT = 2.7;
    private static final int FLUTES = 3;

    /**
     * Spiral Hollow: the drill the whole charge has become: its point at ({@code x}, {@code y}, {@code z}), boring along ({@code dx}, {@code dy},
     * {@code dz}): solid steel, three deep flutes wound round a cone, each with a razor of light along its ridge, turning; behind its
     * shoulder the flutes tear out into the air and thin away, and torn arcs fly off it. {@code show} of it there.
     */
    public static void bore(FireMesh.Sink out, double x, double y, double z, double dx, double dy, double dz, double age, double show, double coat, int seed) {
        if (show <= 0.01) {
            return;
        }
        double[][] b = basis(dx, dy, dz);
        double[] o = {x, y, z};
        int rows = many(18, 10);
        double turn = age * 1.25;
        double whole = BORE + BORE_TORN;
        double gap = Math.PI * 2.0 / FLUTES;
        for (int f = 0; f < FLUTES; f++) {
            double[][] was = null;
            int[] shone = null;
            for (int i = 0; i <= rows; i++) {
                double back = whole * i / rows * (0.35 + 0.65 * show);
                double t = Math.min(1.0, back / BORE);
                double torn = Math.max(0.0, (back - BORE) / BORE_TORN);
                double r = BORE_WIDE * Math.pow(t, 0.85) * (1.0 + 0.55 * torn) + 0.004;
                double deep = 0.34 * smooth(0.0, 0.35, t);
                double a = f * gap + 5.6 * Math.pow(back / BORE, 0.8) - turn;
                // (clear of an eye it passes close by: one's own, in the first person)
                double p = show * (1.0 - torn) * (1.0 - torn) * smooth(0.9, 1.9, Math.sqrt(sq(x - b[0][0] * back) + sq(y - b[0][1] * back) + sq(z - b[0][2] * back)));
                // round one flute: the ridge, its razor, the long face down into the groove, the wall up to the next ridge
                double[][] row = {bored(o, b, back, a, r), bored(o, b, back + 0.01, a - 0.10, r * (1.0 - 0.12 * deep)), bored(o, b, back, a - gap * 0.45, r * (1.0 - 0.55 * deep)),
                    bored(o, b, back, a - gap * 0.86, r * (1.0 - deep)), bored(o, b, back, a - gap, r)};
                int[] now = {light(0, coat, p), light(0, coat, p), flute(row[1], b, a, 1.15, coat, p), flute(row[2], b, a - gap * 0.45 + 0.35, 1.05, coat, p),
                    flute(row[3], b, a - gap * 0.86 + 0.75, 0.62, coat, p), flute(row[4], b, a - gap - 0.9, 0.8, coat, p)};
                if (was != null) {
                    quad(out, was[0], row[0], row[1], was[1], shone[0], now[0], now[1], shone[1]);
                    quad(out, was[1], row[1], row[2], was[2], shone[2], now[2], now[3], shone[3]);
                    quad(out, was[2], row[2], row[3], was[3], shone[3], now[3], now[4], shone[4]);
                    quad(out, was[3], row[3], row[4], was[4], shone[4], now[4], now[5], shone[5]);
                }
                was = row;
                shone = now;
            }
            // the air flung off its shoulder
            double[][] turned = {{-b[0][0], -b[0][1], -b[0][2]}, b[1], b[2]};
            double off = BORE * (0.75 + 0.3 * f);
            sweep(out, x - b[0][0] * off, y - b[0][1] * off, z - b[0][2] * off, turned, BORE_WIDE * (1.35 + 0.28 * f), f * 2.1 + age * 0.9, 1.5, 0.42, -0.7, 0.7 * show, coat, seed + f);
        }
    }

    private static double sq(double v) {
        return v * v;
    }

    private static double[] bored(double[] o, double[][] b, double back, double a, double r) {
        return to(o, b, -back, Math.cos(a) * r, Math.sin(a) * r);
    }

    private static int flute(double[] p, double[][] b, double a, double tone, double coat, double alpha) {
        return metal(p, b, 0.35, Math.cos(a), Math.sin(a), tone, coat, alpha);
    }

    /** A drill's thrust landing at ({@code x}, {@code y}, {@code z}) along its way: the spiral it was let go in, opening, a flash, needles ahead of it. */
    public static void thrust(FireMesh.Sink out, double x, double y, double z, double dx, double dy, double dz, double size, double age, double coat, int seed) {
        if (age < 0.0 || age >= 12.0) {
            return;
        }
        double u = age / 12.0;
        double[][] b = basis(dx, dy, dz);
        double[] d = b[0];
        for (int k = 0; k < 6; k++) {
            double go = (0.35 * k - 0.4 + 1.5 * FangArt.ease(u)) * size;
            sweep(out, x + d[0] * go, y + d[1] * go, z + d[2] * go, b, size * (0.45 + 0.17 * k) * (0.5 + 1.1 * FangArt.ease(u * 1.3)), k * 2.2 + age * 0.7, 2.2, 0.55 * size,
                0.15 * size, 0.95 * (1.0 - u) * (1.0 - u), coat, seed + k);
        }
        flash(out, x, y, z, size * 1.2, age, coat);
        FangArt.needles(out, x, y, z, d[0], d[1], d[2], 0.75, 20, size * 3.2, size * 0.7, size * 0.035, lit(coat), age / 10.0, seed + 3);
        sparks(out, x, y, z, d[0], d[1] + 0.3, d[2], 1.0, age, seed + 5);
        sparks(out, x, y, z, d[0] * 2, d[1] * 2 + 0.2, d[2] * 2, 1.0, age, seed + 15);
    }

    /**
     * Sparkling Daisy's pass from ({@code ax}, {@code ay}, {@code az}) to the body at ({@code bx}, {@code by}, {@code bz}): the one flat cut the
     * blade held out to the body's right has made all along its way, its outer side the edge, torn on the inner, closing from where it began.
     */
    public static void pass(FireMesh.Sink out, double ax, double ay, double az, double bx, double by, double bz, double show, double coat, int seed) {
        double dx = bx - ax;
        double dy = by - ay;
        double dz = bz - az;
        double whole = Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (whole < 0.4 || show <= 0.01) {
            return;
        }
        double[][] b = rolled(basis(dx, dy, dz), 0.62);
        double[] o = {bx, by, bz};
        double length = Math.min(whole, 6.5) * (0.35 + 0.65 * show);
        int n = many(16, 8);
        double[][] was = null;
        double[] shone = null;
        for (int i = 0; i <= n; i++) {
            double t = i / (double) n;
            double torn = 0.5 + 0.5 * FireMesh.noise(t * 7.0, seed, 0.3, seed);
            double edge = 1.18 - 0.5 * t;
            double wide = 1.05 * (1.0 - 0.7 * t) * (0.45 + 0.85 * torn);
            double[][] row = {to(o, b, -t * length, edge, 0), to(o, b, -t * length, edge - 0.07, 0.035), to(o, b, -t * length, edge - 0.07, -0.035),
                to(o, b, -t * length, edge - wide * 0.45, 0), to(o, b, -t * length, edge - wide, 0)};
            double p = show * Math.pow(1.0 - t, 0.8) * smooth(0.0, 0.05, t);
            double[] now = {p, p * (0.25 + 0.4 * torn)};
            if (was != null) {
                for (int k = 0; k < 2; k++) {
                    quad(out, was[0], row[0], row[1 + k], was[1 + k], light(0, coat, shone[0]), light(0, coat, now[0]), light(0, coat, now[0]), light(0, coat, shone[0]));
                    quad(out, was[1 + k], row[1 + k], row[3], was[3], light(1, coat, shone[0] * 0.9), light(1, coat, now[0] * 0.9), light(2, coat, now[1]), light(2, coat, shone[1]));
                }
                quad(out, was[3], row[3], row[4], was[4], light(2, coat, shone[1]), light(2, coat, now[1]), light(3, coat, 0), light(3, coat, 0));
            }
            was = row;
            shone = now;
        }
    }

    // ------------------------------------------------------------------------------------------------------ sparks

    private static double random(int seed, int k) {
        long h = seed * 0x9E3779B97F4A7C15L + k * 0xC2B2AE3D27D4EB4FL;
        h ^= h >>> 31;
        h *= 0xBF58476D1CE4E5B9L;
        h ^= h >>> 27;
        return (h >>> 11) / (double) (1L << 53);
    }

    /** The colours a grinding spark cools through: white hot, yellow, orange, red. */
    private static final int[] HOT = {0xFFFBEA, 0xFFD166, 0xFF9A2E, 0xD9481C};

    /**
     * The sparks steel throws off a blow at ({@code x}, {@code y}, {@code z}): hot grains flung along ({@code dx}, {@code dy}, {@code dz}) and
     * round it, falling as they cool; {@code size} (0 to 1) how many and how fast.
     */
    public static void sparks(FireMesh.Sink out, double x, double y, double z, double dx, double dy, double dz, double size, double age, int seed) {
        if (age < 0.0 || age >= SPARK_LIFE) {
            return;
        }
        int n = many(6 + 14 * size, 4);
        for (int k = 0; k < n; k++) {
            double life = SPARK_LIFE * (0.5 + 0.5 * random(seed, k * 5 + 4));
            double t = age / life;
            if (t >= 1.0) {
                continue;
            }
            double[] v = unit(new double[] {random(seed, k * 5) * 2 - 1 + dx * 0.9, random(seed, k * 5 + 1) * 2 - 0.6 + dy * 0.9, random(seed, k * 5 + 2) * 2 - 1 + dz * 0.9});
            double speed = (0.16 + 0.34 * random(seed, k * 5 + 3)) * (0.7 + size * 0.5);
            double slow = 0.86;
            double gone = (1.0 - Math.pow(slow, age)) / (1.0 - slow);
            double now = speed * Math.pow(slow, age);
            double fall = 0.018 * age * age;
            double vy = v[1] * now - 0.036 * age;
            double l = Math.max(1.0E-6, Math.sqrt(v[0] * v[0] * now * now + vy * vy + v[2] * v[2] * now * now));
            int c = Math.min(2, (int) (t * 3.0));
            int rgb = FireMesh.mix(HOT[c], HOT[c + 1], t * 3.0 - c);
            FireMesh.streak(out, x + v[0] * speed * gone, y + v[1] * speed * gone - fall, z + v[2] * speed * gone, v[0] * now / l, vy / l, v[2] * now / l,
                (0.12 + 1.1 * now) * (1.0 - 0.6 * t), (0.016 + 0.012 * size) * (1.0 - 0.6 * t), rgb, 1.0 - t * t);
        }
    }

    /** A blow glancing off the steel body: a short bright star of two thin cuts, a wink of light and the sparks off it. */
    public static void glance(FireMesh.Sink out, double x, double y, double z, double wx, double wz, double age, int seed) {
        double a = 0.5 + random(seed, 1) * 0.8;
        gash(out, x, y, z, a, 0.62, 0.05, age, GLANCE_LIFE, 0.0);
        gash(out, x, y, z, a + Math.PI / 2, 0.3, 0.04, age, GLANCE_LIFE * 0.7, 0.0);
        if (age >= 0.0 && age < 2.5) {
            FireMesh.shell(out, x, y, z, 0.12 + 0.05 * age, 0xFFFFFF, 0.9 * (1.0 - age / 2.5), 0.0);
        }
        sparks(out, x, y, z, wx * 1.4, 0.45, wz * 1.4, 0.7, age, seed);
    }

    /** How long the sparks under a skate last (ticks): gone at the skater's heel, never a line along the ground. */
    public static final double SPRAY_LIFE = 4.6;

    /** The wink of sparks a skate's edge strikes biting the ground at ({@code x}, {@code y}, {@code z}), the skater going ({@code dx}, {@code dz}). */
    public static void spray(FireMesh.Sink out, double x, double y, double z, double dx, double dz, double size, double age, int seed) {
        sparks(out, x, y + 0.04, z, dx * 1.2, 0.8, dz * 1.2, size, age * 2.6, seed);
    }
}
