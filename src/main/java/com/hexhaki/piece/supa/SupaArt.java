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
import com.hexhaki.piece.style.StyleShow;

/**
 * The Supa Supa no Mi's cuts in the air, as meshes (dragon/FireMesh's sink): the trail a blade's edge leaves ({@link #trail}, from the
 * clip's own keyframes, so it is one smooth arc at any frame rate), the flying slash ({@link #crescent}: a solid lens of light with a
 * white cutting edge), the gash that opens where a blow lands ({@link #gash}), Sparkling Daisy's flower of gashes ({@link #bloom}), the
 * corkscrew behind Spiral Hollow's drills ({@link #corkscrew}), the ring of blades thrown off by Spar Break and Spider ({@link #burst}) and
 * the sparks and splinters steel throws ({@link #sparks}). Every cut is the same three lights, a white edge, a pale body and a blue
 * afterglow; under Armament a white edge, a violet body and a near-black afterglow. Pure: positions are relative to the eye, ages in ticks.
 */
public final class SupaArt {
    private SupaArt() {
    }

    /** How long each lasts (ticks). */
    public static final double SPARK_LIFE = 9.0;
    public static final double GASH_LIFE = 8.0;
    public static final double BLOOM_LIFE = 20.0;
    public static final double BURST_LIFE = 11.0;
    public static final double GLANCE_LIFE = 6.0;
    /** How long a flying slash takes to thin away at the end of its flight. */
    public static final double FADE = 4.0;

    static final int WHITE = 0xFFFFFF;
    private static final int[] BARE = {0xFFFFFF, 0xCFE4FF, 0x6FA6F5, 0x2C5FC4};
    private static final int[] COATED = {0xF6ECFF, 0xB98BFF, 0x6A35C9, 0x160A26};

    /** Light {@code k} of a cut (0 its edge, 3 the last of its afterglow) under {@code coat}, {@code alpha} of it (0 to 1). */
    static int light(int k, double coat, double alpha) {
        int rgb = FireMesh.mix(BARE[k], COATED[k], Math.max(0.0, Math.min(1.0, coat)));
        return (int) Math.round(255 * Math.max(0.0, Math.min(1.0, alpha))) << 24 | rgb & 0xFFFFFF;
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

    // ------------------------------------------------------------------------------------------------------ a blade's trail

    /** A clip: where the body is at a tick of it (client/npc/StylePoser.sample). */
    public interface Clip {
        float[][] at(double tick);
    }

    /** The fruit's clips, by the number a client is told one by (server/SupaMoves.CLIP). */
    public static final java.util.List<String> CLIPS = java.util.List.of("supa_claw_1", "supa_claw_2", "supa_claw_3", "supa_claw_4", "supa_slash_r",
        "supa_slash_l", "supa_draw", "supa_release", "supa_spar", "supa_drill", "supa_drill_end", "supa_skate", "supa_stride", "supa_spider",
        "supa_burst", "supa_daisy", "supa_daisy_cut", "supa_break");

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
            case "supa_break" -> new Cut(6, 30.9, 3, false);
            default -> null;
        };
    }

    /** How long a trail hangs behind its edge (ticks), and in how many pieces. */
    static final double TRAIL = 3.4;
    static final int TRAIL_STEPS = 40;
    /** The arm blade's cutting edge in the arm's frame (px): from here to its point. */
    static final double[] EDGE_ROOT = {-6.2, 12.0, 1.8};
    static final double[] EDGE_TIP = {-6.3, 26.0, 1.9};

    /**
     * What a blade's edge has just swept, {@code age} ticks into {@code clip}: the arm blade's one broad arc, or ({@code claws}) the finger
     * blades' four thin ones. Only a fast edge leaves one: it fades in and out with the edge's speed.
     */
    public static void trail(FireMesh.Sink out, Clip clip, Cut cut, double age, boolean right, StyleShow.Place place, double coat, double alpha) {
        double head = Math.min(age, cut.to);
        double span = Math.min(TRAIL, age - cut.from);
        if (span <= 0.05 || head <= age - TRAIL) {
            return;
        }
        boolean claws = cut.claws;
        int n = (int) Math.max(14, Math.round(TRAIL_STEPS * Math.min(1.0, FireMesh.quality + 0.2)));
        int blades = claws ? 4 : 1;
        double[][][] in = new double[blades][n + 1][3];
        double[][][] tip = new double[blades][n + 1][3];
        double[] when = new double[n + 1];
        for (int i = 0; i <= n; i++) {
            when[i] = Math.min(head, age - span * i / n);
            float[][] pose = clip.at(Math.min(head, age - span * i / n));
            for (int k = 0; k < blades; k++) {
                if (claws) {
                    double s = Math.sin(SupaSteel.CLAW_FAN[k]);
                    double x = SupaSteel.CLAW_X[k];
                    place.put(SupaRig.arm(pose, right, x + s * 6.6, 9.5 + 6.6 * SupaSteel.CLAW_LONG[k], 2.1), in[k][i]);
                    place.put(SupaRig.arm(pose, right, x + s * 9.8, 9.5 + 9.8 * SupaSteel.CLAW_LONG[k], 3.8), tip[k][i]);
                } else {
                    place.put(SupaRig.arm(pose, right, EDGE_ROOT[0], EDGE_ROOT[1], EDGE_ROOT[2]), in[k][i]);
                    place.put(SupaRig.arm(pose, right, EDGE_TIP[0], EDGE_TIP[1], EDGE_TIP[2]), tip[k][i]);
                }
            }
        }
        double per = n / span;
        for (int k = 0; k < blades; k++) {
            double[] show = new double[n + 1];
            for (int i = 0; i <= n; i++) {
                int a = Math.max(0, i - 1);
                int b = Math.min(n, i + 1);
                double dx = tip[k][a][0] - tip[k][b][0];
                double dy = tip[k][a][1] - tip[k][b][1];
                double dz = tip[k][a][2] - tip[k][b][2];
                double speed = Math.sqrt(dx * dx + dy * dy + dz * dz) * per / (b - a);
                double old = i / (double) n * span / TRAIL;
                show[i] = smooth(0.18, 0.75, speed) * (1.0 - old) * (1.0 - old * 0.5) * smooth(cut.from, cut.from + 0.7, when[i]) * alpha;
            }
            for (int i = 0; i < n; i++) {
                if (show[i] + show[i + 1] < 0.01) {
                    continue;
                }
                // the older, the thinner: the ribbon closes toward the edge's own line
                double wa = 1.0 - i / (double) n * span / TRAIL * 0.8;
                double wb = 1.0 - (i + 1) / (double) n * span / TRAIL * 0.8;
                double[] a0 = tip[k][i];
                double[] b0 = tip[k][i + 1];
                double[] a1 = toward(tip[k][i], in[k][i], 0.09 * wa);
                double[] b1 = toward(tip[k][i + 1], in[k][i + 1], 0.09 * wb);
                double[] a2 = toward(tip[k][i], in[k][i], 0.42 * wa);
                double[] b2 = toward(tip[k][i + 1], in[k][i + 1], 0.42 * wb);
                double[] a3 = toward(tip[k][i], in[k][i], wa);
                double[] b3 = toward(tip[k][i + 1], in[k][i + 1], wb);
                double p = show[i];
                double q = show[i + 1];
                quad(out, a0, b0, b1, a1, light(0, coat, p), light(0, coat, q), light(1, coat, q * 0.85), light(1, coat, p * 0.85));
                quad(out, a1, b1, b2, a2, light(1, coat, p * 0.85), light(1, coat, q * 0.85), light(2, coat, q * 0.45), light(2, coat, p * 0.45));
                quad(out, a2, b2, b3, a3, light(2, coat, p * 0.45), light(2, coat, q * 0.45), light(3, coat, 0), light(3, coat, 0));
            }
        }
    }

    private static double[] toward(double[] a, double[] b, double t) {
        return new double[] {a[0] + (b[0] - a[0]) * t, a[1] + (b[1] - a[1]) * t, a[2] + (b[2] - a[2]) * t};
    }

    // ------------------------------------------------------------------------------------------------------ a flying slash

    /** Half the arc a crescent spans. */
    static final double SPAN = Math.toRadians(82.0);

    /**
     * A flying slash: a crescent at ({@code x}, {@code y}, {@code z}) flying along ({@code dx}, {@code dy}, {@code dz}), rolled {@code tilt}
     * (radians; 0 level) about its way, {@code scale} its size (1: its horns 1.3 blocks out), {@code age} ticks old, {@code show} of it left
     * (1 whole). A solid lens: a white cutting edge ahead, a pale ridge above and below, its afterglow drawn out behind.
     */
    public static void crescent(FireMesh.Sink out, double x, double y, double z, double dx, double dy, double dz, double tilt, double scale,
                                double age, double show, double coat) {
        double born = spring(Math.min(1.0, (age + 0.6) / 2.2));
        double thin = smooth(0.0, 1.0, show);
        if (thin <= 0.0) {
            return;
        }
        double[][] b = rolled(basis(dx, dy, dz), tilt);
        double[] o = {x, y, z};
        double radius = 1.32 * scale * (0.55 + 0.45 * born);
        double deep = 0.46 * scale * born * (0.35 + 0.65 * thin);
        double tall = 0.105 * Math.sqrt(scale) * born * thin;
        int n = Math.max(12, (int) Math.round(22 * FireMesh.quality));
        double[][] lead = new double[n + 1][];
        double[][] top = new double[n + 1][];
        double[][] low = new double[n + 1][];
        double[][] tail = new double[n + 1][];
        double[][] far = new double[n + 1][];
        double[] fade = new double[n + 1];
        for (int i = 0; i <= n; i++) {
            double s = i / (double) n * 2.0 - 1.0;
            double a = s * SPAN;
            double full = Math.pow(Math.max(0.0, Math.cos(s * Math.PI / 2)), 0.75);
            double r = Math.sin(a) * radius;
            double d = Math.cos(a) * radius * 0.86 - radius * 0.42;
            double w = deep * full;
            // the afterglow streams back unevenly
            double stream = w * (1.9 + 0.7 * Math.sin(i * 2.3 + age * 1.4)) + 0.05 * scale;
            lead[i] = to(o, b, d, r, 0);
            top[i] = to(o, b, d - w * 0.42, r * 0.985, tall * full);
            low[i] = to(o, b, d - w * 0.42, r * 0.985, -tall * full);
            tail[i] = to(o, b, d - w, r * 0.96, 0);
            far[i] = to(o, b, d - w - stream, r * 0.93, 0);
            fade[i] = Math.min(1.0, full * 2.4) * thin;
        }
        for (int i = 0; i < n; i++) {
            double p = fade[i];
            double q = fade[i + 1];
            for (int side = 0; side < 2; side++) {
                double[][] ridge = side == 0 ? top : low;
                double[] ma = toward(lead[i], ridge[i], 0.4);
                double[] mb = toward(lead[i + 1], ridge[i + 1], 0.4);
                quad(out, lead[i], lead[i + 1], mb, ma, light(0, coat, p), light(0, coat, q), light(0, coat, q), light(0, coat, p));
                quad(out, ma, mb, ridge[i + 1], ridge[i], light(0, coat, p), light(0, coat, q), light(0, coat, q), light(0, coat, p));
                double[] ba = toward(ridge[i], tail[i], 0.45);
                double[] bb = toward(ridge[i + 1], tail[i + 1], 0.45);
                quad(out, ridge[i], ridge[i + 1], bb, ba, light(0, coat, p), light(0, coat, q), light(1, coat, q * 0.95), light(1, coat, p * 0.95));
                quad(out, ba, bb, tail[i + 1], tail[i], light(1, coat, p * 0.95), light(1, coat, q * 0.95), light(2, coat, q * 0.75), light(2, coat, p * 0.75));
            }
            quad(out, tail[i], tail[i + 1], far[i + 1], far[i], light(2, coat, p * 0.75), light(2, coat, q * 0.75), light(3, coat, 0), light(3, coat, 0));
        }
    }

    /** Atomic Spar's X: two crescents crossed on one way. */
    public static void crossed(FireMesh.Sink out, double x, double y, double z, double dx, double dy, double dz, double scale, double age, double show,
                               double coat) {
        crescent(out, x, y, z, dx, dy, dz, Math.PI / 4, scale, age, show, coat);
        crescent(out, x, y, z, dx, dy, dz, -Math.PI / 4, scale, age, show, coat);
    }

    // ------------------------------------------------------------------------------------------------------ a cut opening

    /**
     * A gash of light at ({@code x}, {@code y}, {@code z}), seen face on: a long spindle at {@code angle} (radians from level), run from one
     * end to the other in a tick and a half, then thinning to a line and gone. {@code length} from its middle to its point.
     */
    public static void gash(FireMesh.Sink out, double x, double y, double z, double angle, double length, double width, double age, double life, double coat) {
        if (age < 0.0 || age >= life) {
            return;
        }
        double[][] b = rolled(basis(-x, -y, -z), angle);
        double[] o = {x + b[0][0] * 0.12, y + b[0][1] * 0.12, z + b[0][2] * 0.12};
        double run = 1.0 - Math.pow(1.0 - Math.min(1.0, (age + 0.5) / 1.8), 3.0);
        double left = 1.0 - smooth(0.25, 1.0, age / life);
        double thick = width * left * (0.7 + 0.3 * run);
        double from = -length;
        double end = -length + 2.0 * length * run;
        int n = 10;
        double fade = Math.min(1.0, left * 1.6);
        for (int i = 0; i < n; i++) {
            double[][] rows = new double[2][];
            double[][][] at = new double[2][5][];
            for (int e = 0; e < 2; e++) {
                double t = (i + e) / (double) n;
                double r = from + (end - from) * t;
                double s = t * 2.0 - 1.0;
                double w = thick * Math.pow(Math.max(0.0, 1.0 - s * s), 0.9);
                double bow = length * 0.10 * (1.0 - s * s);
                rows[e] = new double[] {w};
                at[e][0] = to(o, b, 0, r, bow + w * 2.4);
                at[e][1] = to(o, b, 0.01, r, bow + w);
                at[e][2] = to(o, b, 0.05, r, bow);
                at[e][3] = to(o, b, 0.01, r, bow - w);
                at[e][4] = to(o, b, 0, r, bow - w * 2.4);
            }
            int glow = light(2, coat, 0.55 * fade);
            int none = light(3, coat, 0);
            int pale = light(1, coat, 0.95 * fade);
            int core = light(0, coat, fade);
            quad(out, at[0][0], at[1][0], at[1][1], at[0][1], none, none, glow, glow);
            quad(out, at[0][1], at[1][1], at[1][2], at[0][2], pale, pale, core, core);
            quad(out, at[0][2], at[1][2], at[1][3], at[0][3], core, core, pale, pale);
            quad(out, at[0][3], at[1][3], at[1][4], at[0][4], glow, glow, none, none);
        }
    }

    /** Atomic Spar's mark on whoever its X met: an X glowing on them ({@code age} below 0: it waits, brighter and brighter), then burst open. */
    public static void brand(FireMesh.Sink out, double x, double y, double z, double size, double wait, double age, double coat) {
        if (age < wait) {
            double t = age / wait;
            double throb = 0.05 + 0.025 * Math.sin(age * 2.6) + 0.05 * t;
            for (int k = -1; k <= 1; k += 2) {
                gash(out, x, y, z, k * Math.PI / 4, size * 0.72, size * throb, 1.6, GASH_LIFE, coat);
            }
            return;
        }
        for (int k = -1; k <= 1; k += 2) {
            gash(out, x, y, z, k * Math.PI / 4, size * 1.7, size * 0.17, age - wait, GASH_LIFE, coat);
        }
    }

    /** Sparkling Daisy's petals. */
    static final int PETALS = 8;

    /** Sparkling Daisy: one gash through them, a held breath, then a flower of cuts opening round it, one petal after another. */
    public static void bloom(FireMesh.Sink out, double x, double y, double z, double size, double age, double coat, int seed) {
        gash(out, x, y, z, 0.12, size * 1.25, size * 0.075, age, 7.0, coat);
        double open = age - 6.0;
        if (open < 0.0) {
            return;
        }
        double[][] b = basis(-x, -y, -z);
        double turn = seed * 0.7;
        for (int k = 0; k < PETALS; k++) {
            double t = open - k * 0.45;
            if (t < 0.0) {
                continue;
            }
            double a = turn + k * Math.PI * 2 * 3 / PETALS;
            double r = size * (0.72 + 0.25 * smooth(0, 6, t));
            double[] at = to(new double[] {x, y, z}, b, 0.1, Math.cos(a) * r, Math.sin(a) * r);
            gash(out, at[0], at[1], at[2], a, size * 0.74, size * 0.105, t, 10.0, coat);
        }
        ring(out, x, y, z, -x, -y, -z, size * 1.9 * (1.0 - Math.pow(1.0 - Math.min(1.0, open / 8.0), 3.0)), 0.10 * size, 0.7 * (1.0 - smooth(2.0, 9.0, open)), coat);
    }

    // ------------------------------------------------------------------------------------------------------ rings and bursts

    /** A thin ring of light of {@code radius} round ({@code nx}, {@code ny}, {@code nz}), {@code wide} from its bright line to where it ends inside. */
    public static void ring(FireMesh.Sink out, double x, double y, double z, double nx, double ny, double nz, double radius, double wide, double alpha,
                            double coat) {
        if (alpha <= 0.01 || radius <= 0.01) {
            return;
        }
        double[][] b = basis(nx, ny, nz);
        double[] o = {x, y, z};
        int n = Math.max(20, (int) Math.round(36 * FireMesh.quality));
        for (int i = 0; i < n; i++) {
            double a0 = i * Math.PI * 2 / n;
            double a1 = (i + 1) * Math.PI * 2 / n;
            double[] p0 = to(o, b, 0, Math.cos(a0) * radius, Math.sin(a0) * radius);
            double[] p1 = to(o, b, 0, Math.cos(a1) * radius, Math.sin(a1) * radius);
            double mid = Math.max(0.0, radius - wide * 0.35);
            double in = Math.max(0.0, radius - wide * 2.6);
            double[] q0 = to(o, b, wide * 0.3, Math.cos(a0) * mid, Math.sin(a0) * mid);
            double[] q1 = to(o, b, wide * 0.3, Math.cos(a1) * mid, Math.sin(a1) * mid);
            double[] r0 = to(o, b, 0, Math.cos(a0) * in, Math.sin(a0) * in);
            double[] r1 = to(o, b, 0, Math.cos(a1) * in, Math.sin(a1) * in);
            quad(out, p0, p1, q1, q0, light(0, coat, alpha), light(0, coat, alpha), light(1, coat, alpha * 0.8), light(1, coat, alpha * 0.8));
            quad(out, q0, q1, r1, r0, light(1, coat, alpha * 0.8), light(1, coat, alpha * 0.8), light(3, coat, 0), light(3, coat, 0));
        }
    }

    /** Blades flung out level all round ({@code count} crescents out to {@code reach}), a ring of light with them. */
    public static void burst(FireMesh.Sink out, double x, double y, double z, double reach, int count, double age, double coat, int seed) {
        if (age < 0.0 || age >= BURST_LIFE) {
            return;
        }
        double t = age / BURST_LIFE;
        double far = 0.5 + (reach - 0.5) * (1.0 - Math.pow(1.0 - t, 2.4));
        double show = 1.0 - smooth(0.45, 1.0, t);
        for (int k = 0; k < count; k++) {
            double a = seed * 0.37 + k * Math.PI * 2 / count;
            double c = Math.cos(a);
            double s = Math.sin(a);
            double up = 0.05 * ((k * 7 + seed) % 5 - 2);
            crescent(out, x + c * far, y + up * far, z + s * far, c, up, s, (k % 2 == 0 ? 0.32 : -0.32), 0.62 + reach * 0.07, age + 1.0, show, coat);
        }
        ring(out, x, y, z, 0, 1, 0, far * 1.02, 0.16, 0.8 * show, coat);
    }

    // ------------------------------------------------------------------------------------------------------ the drill's corkscrew

    /**
     * Spiral Hollow's wake: three ribbons corkscrewed round the line from ({@code ax}, {@code ay}, {@code az}) to the drills' point
     * ({@code bx}, {@code by}, {@code bz}), turning, open behind and closed at the point, {@code show} of it left.
     */
    public static void corkscrew(FireMesh.Sink out, double ax, double ay, double az, double bx, double by, double bz, double age, double show, double coat) {
        double dx = bx - ax;
        double dy = by - ay;
        double dz = bz - az;
        double whole = Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (whole < 0.4 || show <= 0.01) {
            return;
        }
        double[][] b = basis(dx, dy, dz);
        double[] o = {bx, by, bz};
        double length = Math.min(whole + 1.0, 9.0);
        int n = Math.max(24, (int) Math.round(length * 9 * FireMesh.quality));
        for (int k = 0; k < 3; k++) {
            double[][] prev = null;
            double was = 0.0;
            for (int i = 0; i <= n; i++) {
                double t = i / (double) n;
                double back = t * length;
                double a = k * Math.PI * 2 / 3 + back * 2.1 - age * 1.9;
                double r = 0.12 + 0.95 * (1.0 - Math.exp(-back * 0.85));
                double wide = 0.08 + 0.52 * Math.min(1.0, back * 0.6) * (1.0 - t * 0.6);
                double c = Math.cos(a);
                double s = Math.sin(a);
                double[][] row = {to(o, b, -back, c * r, s * r), to(o, b, -back - wide * 0.25, c * r * 0.97, s * r * 0.97),
                    to(o, b, -back - wide, c * r * 0.86, s * r * 0.86)};
                double p = show * Math.min(1.0, back * 3.0) * Math.pow(1.0 - t, 1.3);
                if (prev != null) {
                    quad(out, prev[0], row[0], row[1], prev[1], light(0, coat, was), light(0, coat, p), light(1, coat, p * 0.8), light(1, coat, was * 0.8));
                    quad(out, prev[1], row[1], row[2], prev[2], light(1, coat, was * 0.8), light(1, coat, p * 0.8), light(3, coat, 0), light(3, coat, 0));
                }
                prev = row;
                was = p;
            }
        }
    }

    /** A straight dash's wake: a few thin streaks of light along the way come, closing on ({@code bx}, {@code by}, {@code bz}). */
    public static void streaks(FireMesh.Sink out, double ax, double ay, double az, double bx, double by, double bz, double show, double coat, int seed) {
        double dx = bx - ax;
        double dy = by - ay;
        double dz = bz - az;
        double whole = Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (whole < 0.4 || show <= 0.01) {
            return;
        }
        double[][] b = basis(dx, dy, dz);
        double[] o = {bx, by, bz};
        for (int k = 0; k < 7; k++) {
            double r = 0.75 * Math.sin(seed + k * 2.4);
            double u = 0.62 * Math.cos(seed * 1.7 + k * 1.9);
            double from = 0.3 + 0.5 * ((k * 5 + seed) % 7) / 7.0;
            double length = Math.min(whole, 3.2 + 2.6 * ((k * 3 + seed) % 5) / 5.0);
            double w = k == 0 ? 0.075 : 0.038;
            double[] tip = to(o, b, -from, r, u);
            double[] end = to(o, b, -from - length, r * 1.15, u * 1.15);
            double[] m0 = to(o, b, -from - length * 0.25, r, u + w);
            double[] m1 = to(o, b, -from - length * 0.25, r, u - w);
            double[] n0 = to(o, b, -from - length * 0.25, r + w, u);
            double[] n1 = to(o, b, -from - length * 0.25, r - w, u);
            int core = light(0, coat, show);
            int none = light(2, coat, 0);
            quad(out, tip, m0, end, m1, core, light(1, coat, show * 0.8), none, light(1, coat, show * 0.8));
            quad(out, tip, n0, end, n1, core, light(1, coat, show * 0.8), none, light(1, coat, show * 0.8));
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

    /**
     * Sparks and splinters of steel off a blow at ({@code x}, {@code y}, {@code z}), thrown along ({@code dx}, {@code dy}, {@code dz})
     * and round it; {@code size} (0 to 1) how many.
     */
    public static void sparks(FireMesh.Sink out, double x, double y, double z, double dx, double dy, double dz, double size, double age, int seed) {
        if (age < 0.0 || age >= SPARK_LIFE) {
            return;
        }
        double t = age / SPARK_LIFE;
        int n = 7 + (int) Math.round(11 * size);
        double[] way = unit(new double[] {dx, dy, dz + 1.0E-6});
        for (int k = 0; k < n; k++) {
            double[] v = {random(seed, k * 5) * 2 - 1 + way[0] * 0.9, random(seed, k * 5 + 1) * 2 - 0.7 + way[1] * 0.9, random(seed, k * 5 + 2) * 2 - 1 + way[2] * 0.9};
            v = unit(v);
            double speed = (0.10 + 0.22 * random(seed, k * 5 + 3)) * (0.8 + size * 0.5);
            double gone = (1.0 - Math.pow(1.0 - t, 1.8)) * SPARK_LIFE * 0.62;
            double px = x + v[0] * speed * gone;
            double py = y + v[1] * speed * gone - 0.010 * age * age;
            double pz = z + v[2] * speed * gone;
            double show = 1.0 - smooth(0.35 + 0.3 * random(seed, k * 5 + 4), 1.0, t);
            double[][] b = basis(v[0] * speed, v[1] * speed - 0.02 * age, v[2] * speed);
            double[] o = {px, py, pz};
            boolean shard = k % 4 == 3;
            double length = shard ? 0.15 : (0.24 + 0.8 * speed) * (1.0 - t * 0.7);
            double w = shard ? 0.045 : 0.021;
            if (shard) {
                b = rolled(b, age * 1.3 + k);
            }
            int head = shard ? light(0, 0, show) : (int) Math.round(255 * show) << 24 | 0xFFF7DC;
            int mid = shard ? light(1, 0, show) : (int) Math.round(230 * show) << 24 | 0xFFC65A;
            int end = shard ? light(2, 0, show) : (int) Math.round(40 * show) << 24 | 0xF0702A;
            double[] tip = to(o, b, length * 0.35, 0, 0);
            double[] tail = to(o, b, -length, 0, 0);
            quad(out, tip, to(o, b, 0, w, 0), tail, to(o, b, 0, -w, 0), head, mid, end, mid);
            quad(out, tip, to(o, b, 0, 0, w), tail, to(o, b, 0, 0, -w), head, mid, end, mid);
        }
    }

    /** A blow glancing off the steel body: a short bright star of two thin gashes and the sparks off it. */
    public static void glance(FireMesh.Sink out, double x, double y, double z, double wx, double wz, double age, int seed) {
        double a = 0.5 + random(seed, 1) * 0.8;
        gash(out, x, y, z, a, 0.55, 0.045, age, GLANCE_LIFE, 0.0);
        gash(out, x, y, z, a + Math.PI / 2, 0.24, 0.035, age, GLANCE_LIFE * 0.7, 0.0);
        sparks(out, x, y, z, wx, 0.35, wz, 0.55, age, seed);
    }
}
