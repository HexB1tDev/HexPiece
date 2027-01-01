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
package com.hexhaki.piece.yami;

import com.hexhaki.piece.dragon.FireMesh;
import com.hexhaki.piece.dragon.FireMesh.Sink;

/**
 * The darkness of the Yami Yami no Mi: a thing of pure black, drawn in eye-centred coordinates like every other effect.
 *
 * <p>It has one colour, black without any tint, so no light ever falls on it: what it is shows in its outline, in the gaps between its
 * arms, and in how thick it lies, as ink does in water: solid at its heart, thinning to nothing at its fringe.
 *
 * <p>That makes it light to draw as well. A solid in pure black looks like its outline and nothing else, so an arm of it is a band turned
 * to the eye and a billow a shallow dome turned to the eye, each a few dozen quads, where a shaded mesh takes hundreds. And layers of black
 * over black come out the same in whatever order they are drawn, so it never needs sorting.
 *
 * <p>It behaves like something alive. It breathes unevenly, leans toward what it wants ({@link Mood}), feels about with arms that roll up
 * and open again and never repeat, and sheds wisps that spread thin and are gone.
 */
public final class DarkArt {
    private DarkArt() {
    }

    /** The one colour there is. */
    public static final int BLACK = 0x000000;

    /**
     * How it feels: which way it leans ({@code x}, {@code y}, {@code z}: a direction, its length 0 to 1 how much it wants to go there),
     * and how stirred up it is ({@code stir}: 0 asleep, 1 raging).
     */
    public record Mood(double x, double y, double z, double stir) {
        public static final Mood CALM = new Mood(0.0, 0.0, 0.0, 0.25);
    }

    private static int black(double alpha) {
        return FireMesh.argb(alpha, BLACK);
    }

    private static double[] unit(double x, double y, double z) {
        double l = Math.max(1.0E-9, Math.sqrt(x * x + y * y + z * z));
        return new double[] {x / l, y / l, z / l};
    }

    private static double clamp(double v) {
        return Math.max(0.0, Math.min(1.0, v));
    }

    /** Its breath: never the same twice, a slow swell with a catch in it. */
    static double breath(double time, int seed) {
        double own = FireMesh.rand(seed, 77) * 90.0;
        return 1.0 + 0.07 * Math.sin((time + own) * 0.11) + 0.06 * FireMesh.noise(time * 0.06 + own, 0.3, 0.7, seed);
    }

    // ------------------------------------------------------------------------------------------------------ a billow

    /** Corners round a billow, at most, and the rings they stand on (scratch, render thread only, as every mesh is). */
    private static final int ROUND = 48;
    private static final double[] RING = new double[(ROUND + 1) * 3];
    private static final double[] NEXT = new double[(ROUND + 1) * 3];

    /**
     * A billow of it, {@code r} across its middle: a dome turned to the eye, its outline in round hills with narrow folds between them that
     * roll slowly up it ({@code boil}: 0 a perfect ball), solid to its outline and thinning over {@code fringe} of its size beyond.
     */
    public static void billow(Sink sink, double x, double y, double z, double r, double boil, double fringe, double time, int seed) {
        double off = Math.sqrt(x * x + y * y + z * z);
        if (r < 0.004 || off < r * 1.05) {
            return;
        }
        double size = r / off * FireMesh.quality;
        int n = boil == 0.0 ? size > 0.05 ? ROUND : 24 : size > 0.08 ? 36 : size > 0.02 ? 22 : 12;
        double[] to = {x / off, y / off, z / off};
        double[] u = Math.abs(to[1]) > 0.97 ? unit(1.0, 0.0, 0.0) : unit(to[2], 0.0, -to[0]);
        double[] v = {to[1] * u[2] - to[2] * u[1], to[2] * u[0] - to[0] * u[2], to[0] * u[1] - to[1] * u[0]};
        // from its crown, nearest the eye, out over its shoulder to its outline, and the fringe beyond
        double tip = r * 0.8;
        for (int band = 0; band < 3; band++) {
            double out = band == 0 ? 0.6 : 1.0 + (band == 2 ? fringe : 0.0);
            double near = band == 0 ? 0.55 : 0.0;
            for (int i = 0; i <= n; i++) {
                double a = Math.PI * 2.0 * i / n;
                double dx = u[0] * Math.cos(a) + v[0] * Math.sin(a);
                double dy = u[1] * Math.cos(a) + v[1] * Math.sin(a);
                double dz = u[2] * Math.cos(a) + v[2] * Math.sin(a);
                double edge = r * out * hills(dx, dy, dz, boil, time, seed);
                NEXT[i * 3] = x + dx * edge - to[0] * r * near;
                NEXT[i * 3 + 1] = y + dy * edge - to[1] * r * near;
                NEXT[i * 3 + 2] = z + dz * edge - to[2] * r * near;
            }
            int in = black(1.0);
            int at = black(band == 2 ? 0.0 : 1.0);
            for (int i = 0; i < n; i++) {
                int p = i * 3;
                if (band == 0) {
                    FireMesh.quad(sink, x - to[0] * tip, y - to[1] * tip, z - to[2] * tip, in, NEXT[p], NEXT[p + 1], NEXT[p + 2], in, NEXT[p + 3], NEXT[p + 4],
                        NEXT[p + 5], in, NEXT[p + 3], NEXT[p + 4], NEXT[p + 5], in);
                } else {
                    FireMesh.quad(sink, RING[p], RING[p + 1], RING[p + 2], in, NEXT[p], NEXT[p + 1], NEXT[p + 2], at, NEXT[p + 3], NEXT[p + 4], NEXT[p + 5], at,
                        RING[p + 3], RING[p + 4], RING[p + 5], in);
                }
            }
            System.arraycopy(NEXT, 0, RING, 0, (n + 1) * 3);
        }
    }

    private static double hills(double dx, double dy, double dz, double boil, double time, int seed) {
        if (boil <= 0.0) {
            return 1.0;
        }
        double own = FireMesh.rand(seed, 1) * 40.0;
        double roll = time * 0.03;
        double hill = Math.abs(FireMesh.noise(dx * 1.6 + own, dy * 1.6 - roll, dz * 1.6 + own * 0.7, seed));
        double small = Math.abs(FireMesh.noise(dx * 3.4 - own, dy * 3.4 - roll * 1.7, dz * 3.4, seed + 9));
        return 1.0 + boil * (0.8 * hill + 0.35 * small - 0.35);
    }

    /**
     * Light failing round it: the air within {@code r} dimmed by {@code alpha}, most near the middle, with no edge to be seen. Nothing of it
     * shows at {@code floor} (the height of the ground, relative to the eye) or below, where it would be cut off in a line.
     */
    public static void gloom(Sink sink, double x, double y, double z, double r, double alpha, double floor) {
        double off = Math.sqrt(x * x + y * y + z * z);
        if (off < r * 0.3) {
            return;
        }
        double[] to = {x / off, y / off, z / off};
        double[] u = Math.abs(to[1]) > 0.97 ? unit(1.0, 0.0, 0.0) : unit(to[2], 0.0, -to[0]);
        double[] v = {to[1] * u[2] - to[2] * u[1], to[2] * u[0] - to[0] * u[2], to[0] * u[1] - to[1] * u[0]};
        int n = 24;
        int rings = 6;
        for (int ring = 0; ring < rings; ring++) {
            double a0 = ring / (double) rings;
            double a1 = (ring + 1) / (double) rings;
            for (int i = 0; i < n; i++) {
                double t0 = Math.PI * 2.0 * i / n;
                double t1 = Math.PI * 2.0 * (i + 1) / n;
                shade(x, y, z, u, v, r, a0, t0, alpha, floor, 0);
                shade(x, y, z, u, v, r, a1, t0, alpha, floor, 1);
                shade(x, y, z, u, v, r, a1, t1, alpha, floor, 2);
                shade(x, y, z, u, v, r, a0, t1, alpha, floor, 3);
                sink.quad(Q, D);
            }
        }
    }

    private static final double[] MIST = {0.0, 0.34, 0.68, 1.0};
    private static final double[] DENSE = {1.0, 0.82, 0.34, 0.0};

    /** A breath of it, {@code r} across: thick in its middle ({@code alpha}) and thinning to an uneven, curling outline, never an edge. */
    public static void mist(Sink sink, double x, double y, double z, double r, double alpha, double time, int seed) {
        double off = Math.sqrt(x * x + y * y + z * z);
        if (r < 0.01 || alpha < 0.01 || off < r * 0.6) {
            return;
        }
        int n = r / off * FireMesh.quality > 0.05 ? 22 : 14;
        double[] to = {x / off, y / off, z / off};
        double[] u = Math.abs(to[1]) > 0.97 ? unit(1.0, 0.0, 0.0) : unit(to[2], 0.0, -to[0]);
        double[] v = {to[1] * u[2] - to[2] * u[1], to[2] * u[0] - to[0] * u[2], to[0] * u[1] - to[1] * u[0]};
        double bx = 0.0;
        double by = 0.0;
        double bz = 0.0;
        double was = 0.0;
        for (int i = 0; i <= n; i++) {
            double a = Math.PI * 2.0 * (i % n) / n;
            double dx = u[0] * Math.cos(a) + v[0] * Math.sin(a);
            double dy = u[1] * Math.cos(a) + v[1] * Math.sin(a);
            double dz = u[2] * Math.cos(a) + v[2] * Math.sin(a);
            double edge = r * (0.72 + 0.62 * Math.abs(FireMesh.noise(dx * 1.1 + seed * 0.31, dy * 1.1 - time * 0.02, dz * 1.1, seed)));
            for (int ring = 0; i > 0 && ring < 3; ring++) {
                for (int k = 0; k < 4; k++) {
                    double out = MIST[k == 0 || k == 3 ? ring : ring + 1] * (k < 2 ? was : edge);
                    Q[k * 3] = x + (k < 2 ? bx : dx) * out;
                    Q[k * 3 + 1] = y + (k < 2 ? by : dy) * out;
                    Q[k * 3 + 2] = z + (k < 2 ? bz : dz) * out;
                    D[k] = black(alpha * DENSE[k == 0 || k == 3 ? ring : ring + 1]);
                }
                sink.quad(Q, D);
            }
            bx = dx;
            by = dy;
            bz = dz;
            was = edge;
        }
    }

    private static final double[] Q = new double[12];
    private static final int[] D = new int[4];

    private static void shade(double x, double y, double z, double[] u, double[] v, double r, double out, double turn, double alpha, double floor, int k) {
        double c = Math.cos(turn) * out * r;
        double s = Math.sin(turn) * out * r;
        double py = y + u[1] * c + v[1] * s;
        Q[k * 3] = x + u[0] * c + v[0] * s;
        Q[k * 3 + 1] = py;
        Q[k * 3 + 2] = z + u[2] * c + v[2] * s;
        double thin = 1.0 - out * out;
        D[k] = black(alpha * thin * thin * clamp((py - floor) / (r * 0.5)));
    }

    // ------------------------------------------------------------------------------------------------------ an arm of it

    private static final int MOST = 64;
    /** The arm being drawn: its middle line (x, y, z) and how thick it is there. */
    private static final double[] LINE = new double[MOST * 3];
    private static final double[] THICK = new double[MOST];
    /** Across the arm: where its bands end, in its thickness, and how solid it is there: its haze (3), then the arm itself (6). */
    private static final double[] ACROSS = {-4.2, 0.0, 4.2, -2.0, -1.25, -0.7, 0.7, 1.25, 2.0};
    private static final double[] SOLID = {0.0, 1.0, 0.0, 0.0, 0.5, 1.0, 1.0, 0.5, 0.0};
    private static final double[] OLD = new double[27];
    private static final double[] NOW = new double[27];

    /**
     * The arm of {@code n} points in {@link #LINE} and {@link #THICK}, turned to the eye: its solid heart, its thinning edges, each uneven in
     * its own way with the unevenness running along it, and the haze round it ({@code haze}: how thick, 0 none).
     */
    private static void arm(Sink sink, int n, double uneven, double haze, double time, int seed) {
        double sx = 0.0;
        double sy = 0.0;
        double sz = 0.0;
        double own = FireMesh.rand(seed, 2) * 60.0;
        double along = 0.0;
        for (int i = 0; i < n; i++) {
            int a = Math.max(0, i - 1) * 3;
            int b = Math.min(n - 1, i + 1) * 3;
            double tx = LINE[b] - LINE[a];
            double ty = LINE[b + 1] - LINE[a + 1];
            double tz = LINE[b + 2] - LINE[a + 2];
            double px = LINE[i * 3];
            double py = LINE[i * 3 + 1];
            double pz = LINE[i * 3 + 2];
            double cx = ty * pz - tz * py;
            double cy = tz * px - tx * pz;
            double cz = tx * py - ty * px;
            double l = Math.sqrt(cx * cx + cy * cy + cz * cz);
            if (l > 1.0E-9) {
                double way = cx * sx + cy * sy + cz * sz < 0.0 ? -1.0 : 1.0; // (never turned over from one point to the next)
                sx = cx / l * way;
                sy = cy / l * way;
                sz = cz / l * way;
            }
            along += Math.sqrt(tx * tx + ty * ty + tz * tz) * 0.5;
            double run = along / Math.max(0.03, THICK[n / 3]) * 0.24 - time * 0.04 + own;
            double left = 1.0 + uneven * FireMesh.noise(run, 3.0, time * 0.015, seed);
            double right = 1.0 + uneven * FireMesh.noise(run, 9.0, time * 0.015, seed);
            double r = THICK[i];
            for (int k = 0; k < 9; k++) {
                double w = ACROSS[k] * r * (k < 3 ? 1.0 : k < 6 ? left : right);
                NOW[k * 3] = px + sx * w;
                NOW[k * 3 + 1] = py + sy * w;
                NOW[k * 3 + 2] = pz + sz * w;
            }
            if (i > 0) {
                for (int k = haze > 0.0 ? 0 : 3; k < 8; k++) {
                    if (k != 2) {
                        span(sink, k, black(SOLID[k] * (k < 3 ? haze : 1.0)), k + 1, black(SOLID[k + 1] * (k < 3 ? haze : 1.0)));
                    }
                }
            }
            System.arraycopy(NOW, 0, OLD, 0, 27);
        }
    }

    private static void span(Sink sink, int a, int ca, int b, int cb) {
        a *= 3;
        b *= 3;
        FireMesh.quad(sink, OLD[a], OLD[a + 1], OLD[a + 2], ca, OLD[b], OLD[b + 1], OLD[b + 2], cb, NOW[b], NOW[b + 1], NOW[b + 2], cb, NOW[a], NOW[a + 1],
            NOW[a + 2], ca);
    }

    /** How many points an arm {@code length} long and {@code off} from the eye needs. */
    private static int points(double length, double off) {
        return (int) Math.max(9, Math.min(44, 10 + 90.0 * length / Math.max(1.0, off) * FireMesh.quality));
    }

    /**
     * A tendril of it, rooted at ({@code x}, {@code y}, {@code z}), setting out along the unit ({@code dx}, {@code dy}, {@code dz}),
     * {@code length} long and {@code thick} at its root. It feels about: slow bends run along it from its root, and its tip rolls up into a
     * hook and opens again as it reaches the way {@code mood} leans. {@code frays} thin strands of it come loose along the way and go theirs.
     */
    public static void tendril(Sink sink, double x, double y, double z, double dx, double dy, double dz, double length, double thick, int frays, Mood mood,
                               double time, int seed) {
        double own = FireMesh.rand(seed, 11) * 200.0;
        double pace = 0.03 + 0.05 * mood.stir();
        // it curls in a plane of its own, which turns slowly round it
        double turn = FireMesh.rand(seed, 12) * 6.28 + 0.9 * Math.sin((time + own) * pace * 0.35);
        double[] across = Math.abs(dy) > 0.9 ? unit(1.0, 0.0, 0.0) : unit(dz, 0.0, -dx);
        double[] third = {dy * across[2] - dz * across[1], dz * across[0] - dx * across[2], dx * across[1] - dy * across[0]};
        double ax = across[0] * Math.cos(turn) + third[0] * Math.sin(turn);
        double ay = across[1] * Math.cos(turn) + third[1] * Math.sin(turn);
        double az = across[2] * Math.cos(turn) + third[2] * Math.sin(turn);
        double reach = length * (0.85 + 0.15 * Math.sin((time + own) * pace * 1.1));
        double off = Math.sqrt(x * x + y * y + z * z);
        for (int strand = 0; strand <= frays; strand++) {
            // the strands share its root and its first bends, then each leaves it in its own place and rolls up in its own way
            double leaves = strand == 0 ? 2.0 : 0.12 + 0.5 * FireMesh.rand(seed, 30 + strand);
            double lean = strand == 0 ? 0.0 : (FireMesh.rand(seed, 40 + strand) - 0.5) * 5.0;
            double side = strand == 0 ? 0.0 : (FireMesh.rand(seed, 50 + strand) - 0.5) * 3.4;
            double hook = (strand == 0 ? 4.4 : 3.2) + 2.2 * Math.sin((time + own) * pace * 0.9 + 1.0 + strand * 1.9);
            double far = reach * (strand == 0 ? 1.0 : 0.7 + 0.45 * FireMesh.rand(seed, 60 + strand));
            int n = points(far, off);
            double px = x;
            double py = y;
            double pz = z;
            double ux = dx;
            double uy = dy;
            double uz = dz;
            double step = far / (n - 1);
            for (int i = 0; i < n; i++) {
                double s = i / (double) (n - 1);
                LINE[i * 3] = px;
                LINE[i * 3 + 1] = py;
                LINE[i * 3 + 2] = pz;
                double swell = 1.0 + 0.2 * Math.sin(s * 9.0 - (time + own) * pace * 2.6); // what it has swallowed goes down it
                THICK[i] = thick * Math.pow(1.0 - s, 0.85) * swell * (strand == 0 ? 1.0 : 0.55);
                px += ux * step;
                py += uy * step;
                pz += uz * step;
                double gone = clamp((s - leaves) * 4.0);
                double bend = (1.1 * Math.sin(s * 4.2 - (time + own) * pace * 1.7) + hook * 3.2 * Math.pow(s, 2.2) + lean * gone) / (n - 1);
                double want = 1.3 * (1.0 - s) / (n - 1);
                double cx = ay * uz - az * uy;
                double cy = az * ux - ax * uz;
                double cz = ax * uy - ay * ux;
                double waft = (0.5 * FireMesh.noise(own + s * 2.0, time * pace * 0.6, strand, seed + 3) + side * gone) / (n - 1);
                double[] to = unit(ux + cx * bend + mood.x() * want + ax * waft, uy + cy * bend + mood.y() * want + ay * waft,
                    uz + cz * bend + mood.z() * want + az * waft);
                ux = to[0];
                uy = to[1];
                uz = to[2];
            }
            arm(sink, n, 0.35, 0.4, time, seed * 31 + strand);
            // smoke lies along it, thickest at its root
            for (int i = 2; strand == 0 && i < n * 2 / 3; i += Math.max(3, n / 8)) {
                double s = i / (double) (n - 1);
                mist(sink, LINE[i * 3], LINE[i * 3 + 1] + THICK[i] * 0.5, LINE[i * 3 + 2], THICK[i] * (3.4 + 1.6 * FireMesh.rand(seed, 80 + i)), 0.6 * (1.0 - s), time,
                    seed * 7 + i);
            }
        }
    }

    /**
     * Breaths of it coming off round ({@code x}, {@code y}, {@code z}) within {@code r}: {@code count} of them, each torn loose, carried up
     * ({@code rise} blocks) and the way it leans, its solid middle going first, the rest spreading thin and gone.
     */
    public static void wisps(Sink sink, double x, double y, double z, double r, double rise, int count, double size, Mood mood, double time, int seed) {
        for (int i = 0; i < count; i++) {
            double life = 34.0 + 30.0 * FireMesh.rand(seed, i * 5 + 1);
            double at = time / life + FireMesh.rand(seed, i * 5 + 2);
            int turn = (int) Math.floor(at);
            double k = at - turn;
            int own = seed * 131 + i * 17 + turn * 7;
            double a = FireMesh.rand(own, 1) * Math.PI * 2.0;
            double from = r * Math.sqrt(FireMesh.rand(own, 2));
            double go = rise * (0.6 + 0.8 * FireMesh.rand(own, 4)) * Math.pow(k, 0.8);
            double curl = k * 4.0 + FireMesh.rand(own, 6) * 6.28;
            double px = x + Math.cos(a) * from + Math.cos(curl) * size * 1.4 * k + mood.x() * go;
            double py = y + go * (1.0 - 0.3 * Math.abs(mood.y()));
            double pz = z + Math.sin(a) * from + Math.sin(curl) * size * 1.4 * k + mood.z() * go;
            double s = size * (0.6 + 0.8 * FireMesh.rand(own, 5)) * Math.min(1.0, k * 7.0);
            if (k < 0.5) {
                billow(sink, px, py, pz, s * 0.6 * (1.0 - k * 2.0), 0.9, 0.6, time, own);
            }
            mist(sink, px, py, pz, s * (1.3 + 2.4 * k), 0.75 * Math.pow(1.0 - k, 1.3), time, own + 3);
        }
    }

    /** Billows of it heaped round ({@code x}, {@code y}, {@code z}), {@code r} across in all. */
    public static void heap(Sink sink, double x, double y, double z, double r, int count, double time, int seed) {
        double b = breath(time, seed);
        for (int i = 0; i < count; i++) {
            double a = Math.PI * 2.0 * i / count + FireMesh.rand(seed, i + 20) * 1.5 + time * 0.01;
            double w = r * (0.35 + 0.3 * FireMesh.rand(seed, i + 25));
            double own = r * (0.42 + 0.22 * FireMesh.rand(seed, i + 30)) * b;
            double up = y + r * 0.4 * FireMesh.noise(time * 0.03, i * 3.1, 0.4, seed);
            billow(sink, x + Math.cos(a) * w, up, z + Math.sin(a) * w, own, 0.8, 0.35, time, seed + i * 3);
            mist(sink, x + Math.cos(a) * w * 1.3, up + own * 0.25, z + Math.sin(a) * w * 1.3, own * 2.1, 0.7, time, seed + i * 3 + 1);
        }
    }

    // ------------------------------------------------------------------------------------------------------ what it does

    /** It lies on a shoulder or a fist at ({@code x}, {@code y}, {@code z}), {@code r} across, breathing, with {@code tendrils} of it up and about. */
    public static void perch(Sink sink, double x, double y, double z, double r, double ux, double uy, double uz, int tendrils, double length, Mood mood,
                             double time, int seed) {
        double[] out = unit(ux, uy, uz);
        heap(sink, x, y, z, r * 0.8, 3, time, seed);
        for (int i = 0; i < tendrils; i++) {
            double a = Math.PI * 2.0 * (i + 0.5 * FireMesh.rand(seed, i + 40)) / tendrils;
            double[] d = unit(out[0] + Math.cos(a) * 0.6, out[1] + 0.2, out[2] + Math.sin(a) * 0.6);
            tendril(sink, x + d[0] * r * 0.3, y + d[1] * r * 0.3, z + d[2] * r * 0.3, d[0], d[1], d[2], length * (0.65 + 0.5 * FireMesh.rand(seed, i + 50)),
                r * (0.26 + 0.1 * FireMesh.rand(seed, i + 55)), 0, mood, time, seed + 100 + i * 7);
        }
    }

    /**
     * It is called into a hand at ({@code x}, {@code y}, {@code z}): a knot of it, {@code r} across, beating over the palm, {@code arms} of it
     * up out of the knot and out to every side, feeling for something to take.
     */
    public static void held(Sink sink, double x, double y, double z, double r, int arms, Mood mood, double floor, double time, int seed) {
        gloom(sink, x, y + r, z, r * 5.0, 0.5, floor);
        double beat = breath(time * 1.8, seed);
        billow(sink, x, y, z, r * 0.7 * beat, 0.7, 0.35, time * 1.5, seed);
        for (int i = 0; i < 4; i++) {
            double a = i * 1.6 + time * 0.06;
            mist(sink, x + Math.cos(a) * r * 0.5, y + r * (0.35 * i - 0.2), z + Math.sin(a) * r * 0.5, r * (1.5 - 0.2 * i) * beat, 0.62 - 0.1 * i, time, seed + 20 + i);
        }
        for (int k = 0; k < arms; k++) {
            int own = seed + 30 + k * 61;
            double a = Math.PI * 2.0 * (k + 0.4 * FireMesh.rand(own, 1)) / arms + 0.25 * Math.sin(time * 0.03 + k);
            double[] d = unit(Math.cos(a) * 0.95, 0.75, Math.sin(a) * 0.95);
            tendril(sink, x + d[0] * r * 0.3, y, z + d[2] * r * 0.3, d[0], d[1], d[2], r * (3.4 + 2.2 * FireMesh.rand(own, 2)), r * (0.24 + 0.08 * FireMesh.rand(own, 3)), 0,
                mood, time, own);
        }
        wisps(sink, x, y + r, z, r * 0.6, r * 5.5, 7, r * 0.34, mood, time, seed + 3);
    }

    /**
     * The vortex: its mouth {@code r} across at ({@code x}, {@code y}, {@code z}), open toward the unit ({@code nx}, {@code ny}, {@code nz}).
     * {@code arms} of it wind in from its rim to the hole in its middle with the world to be seen between them, and everything of it runs
     * inward all the time. {@code open}: 0 shut to 1 open; {@code floor}: the height of the ground, as {@link #gloom} takes it.
     */
    public static void vortex(Sink sink, double x, double y, double z, double nx, double ny, double nz, double r, int arms, double open, double floor,
                              double time, int seed) {
        if (open <= 0.0) {
            return;
        }
        double[] n = unit(nx, ny, nz);
        double[] u = Math.abs(n[1]) > 0.95 ? unit(1.0, 0.0, 0.0) : unit(n[2], 0.0, -n[0]);
        double[] v = {n[1] * u[2] - n[2] * u[1], n[2] * u[0] - n[0] * u[2], n[0] * u[1] - n[1] * u[0]};
        r *= open;
        gloom(sink, x, y, z, r * 1.7, 0.5 * open, floor);
        gloom(sink, x, y, z, r * 0.95, 0.9 * open, floor);
        billow(sink, x, y, z, r * 0.22 * breath(time, seed), 0.3, 0.5, time * 2.0, seed);
        int thin = arms * 2;
        for (int k = 0; k < arms + thin; k++) {
            boolean great = k < arms;
            int own = seed + 40 + k * 97;
            double from = great ? Math.PI * 2.0 * k / arms + 0.25 * FireMesh.rand(own, 1) : Math.PI * 2.0 * FireMesh.rand(own, 1);
            double rim = r * (great ? 0.9 + 0.2 * FireMesh.rand(own, 2) : 0.55 + 0.6 * FireMesh.rand(own, 2));
            double winds = great ? 3.7 : 2.2 + 1.5 * FireMesh.rand(own, 3);
            // a thin one runs all the way in and is followed by another; a great one only turns
            double run = great ? 0.0 : time * (0.02 + 0.012 * FireMesh.rand(own, 4)) + FireMesh.rand(own, 5);
            double at = run - Math.floor(run);
            int count = great ? 52 : 30;
            for (int i = 0; i < count; i++) {
                double s = i / (double) (count - 1);
                double in = great ? s : clamp(at * 1.25 - 0.25 + s * 0.42);
                double out = rim * Math.pow(1.0 - in, 1.15) + r * 0.1;
                double a = from + winds * Math.pow(in, 0.75) + time * 0.085;
                double wob = 1.0 + 0.05 * Math.sin(in * 14.0 - time * 0.2 + k);
                double front = r * 0.5 * Math.pow(out / r, 1.7) + r * 0.05 * Math.sin(k * 2.0 + in * 5.0);
                double px = Math.cos(a) * out * wob;
                double py = Math.sin(a) * out * wob;
                LINE[i * 3] = x + u[0] * px + v[0] * py + n[0] * front;
                LINE[i * 3 + 1] = y + u[1] * px + v[1] * py + n[1] * front;
                LINE[i * 3 + 2] = z + u[2] * px + v[2] * py + n[2] * front;
                THICK[i] = (great ? r * 0.084 * Math.pow(s, 0.7) : r * 0.036 * Math.sin(Math.PI * s) * Math.min(1.0, (1.0 - at) * 5.0) * Math.min(1.0, in * 9.0))
                    * clamp((LINE[i * 3 + 1] - floor) / (r * 0.45));
            }
            arm(sink, count, 0.3, great ? 0.45 : 0.3, time, own);
        }
        // and smoke dragged round and in between them
        for (int k = 0; k < 26; k++) {
            int own = seed + 2000 + k * 31;
            double at = time * (0.016 + 0.01 * FireMesh.rand(own, 1)) + FireMesh.rand(own, 2);
            double in = at - Math.floor(at);
            double out = r * 1.05 * Math.pow(1.0 - in, 1.1) + r * 0.08;
            double a = FireMesh.rand(own, 3) * 6.28 + 3.4 * Math.pow(in, 0.75) + time * 0.085;
            double front = r * 0.5 * Math.pow(out / r, 1.7);
            double px = Math.cos(a) * out;
            double py = Math.sin(a) * out;
            double high = y + u[1] * px + v[1] * py + n[1] * front;
            double wide = r * (0.12 + 0.16 * FireMesh.rand(own, 4));
            mist(sink, x + u[0] * px + v[0] * py + n[0] * front, high, z + u[2] * px + v[2] * py + n[2] * front, wide,
                0.62 * Math.min(1.0, in * 5.0) * clamp((high - floor - wide * 0.7) / (r * 0.25)), time, own);
        }
    }

    private static final int SPOKES = 44;
    private static final int RINGS = 7;

    /**
     * The black hole spread on the ground round ({@code x}, {@code y}, {@code z}), {@code r} across: a low body with slow swells going
     * through it, its edge creeping out in curls, tendrils standing up out of it.
     */
    public static void pool(Sink sink, double x, double y, double z, double r, int tendrils, Mood mood, double time, int seed) {
        for (int ring = 0; ring < RINGS + 2; ring++) {
            for (int i = 0; i < SPOKES; i++) {
                surface(x, y, z, r, ring, i, time, seed, 0);
                surface(x, y, z, r, ring + 1, i, time, seed, 1);
                surface(x, y, z, r, ring + 1, i + 1, time, seed, 2);
                surface(x, y, z, r, ring, i + 1, time, seed, 3);
                sink.quad(Q, D);
            }
        }
        // its edge: curls of it rolling out over the ground and back
        int curls = (int) Math.ceil(r * 3.2);
        for (int i = 0; i < curls; i++) {
            int own = seed + 300 + i * 19;
            double a = Math.PI * 2.0 * (i + 0.6 * FireMesh.rand(own, 1)) / curls;
            double out = r * (0.8 + 0.16 * lobe(a, time, seed));
            double[] d = unit(Math.cos(a), 0.3 + 0.9 * FireMesh.rand(own, 2), Math.sin(a));
            tendril(sink, x + Math.cos(a) * out, y + 0.05, z + Math.sin(a) * out, d[0], d[1], d[2], 1.0 + 0.9 * FireMesh.rand(own, 3),
                0.11 + 0.07 * FireMesh.rand(own, 4), 0, mood, time, own);
        }
        for (int i = 0; i < tendrils; i++) {
            int own = seed + 700 + i * 13;
            double a = Math.PI * 2.0 * (i + 0.7 * FireMesh.rand(own, 1)) / tendrils;
            double out = r * (0.25 + 0.6 * Math.sqrt(FireMesh.rand(own, 2)));
            double up = 0.5 + 0.5 * Math.sin(time * 0.04 + FireMesh.rand(own, 3) * 6.28);
            double[] d = unit(Math.cos(a) * 0.3, 1.0, Math.sin(a) * 0.3);
            tendril(sink, x + Math.cos(a) * out, y, z + Math.sin(a) * out, d[0], d[1], d[2], (1.9 + 1.9 * FireMesh.rand(own, 4)) * (0.35 + 0.65 * up)
                * Math.min(1.4, r * 0.4), 0.17 + 0.1 * FireMesh.rand(own, 5), 1, mood, time, own);
        }
        wisps(sink, x, y + 0.2, z, r * 0.9, 1.8, 18, 0.14, mood, time, seed + 5);
    }

    /** How far its edge has crept out toward {@code a} (-1 to 1). */
    private static double lobe(double a, double time, int seed) {
        return FireMesh.noise(Math.cos(a) * 1.7 + time * 0.012, Math.sin(a) * 1.7, time * 0.02, seed)
            + 0.5 * FireMesh.noise(Math.cos(a) * 4.5, Math.sin(a) * 4.5 - time * 0.02, time * 0.03, seed + 4);
    }

    private static void surface(double x, double y, double z, double r, int ring, int spoke, double time, int seed, int k) {
        double a = Math.PI * 2.0 * (spoke % SPOKES) / SPOKES;
        double edge = r * (0.9 + 0.13 * lobe(a, time, seed));
        double in = Math.min(1.0, ring / (double) RINGS);
        double out = edge * in + Math.max(0, ring - RINGS) * (0.1 + 0.04 * r);
        double px = Math.cos(a) * out;
        double pz = Math.sin(a) * out;
        double swell = 0.5 + 0.5 * FireMesh.noise(px * 0.75 - time * 0.03, pz * 0.75, time * 0.035, seed + 9);
        Q[k * 3] = x + px;
        Q[k * 3 + 1] = y + 0.03 + (0.1 + 0.6 * swell * swell) * Math.min(1.0, r * 0.4) * Math.pow(1.0 - in, 0.6);
        Q[k * 3 + 2] = z + pz;
        D[k] = black(ring <= RINGS ? 1.0 : ring == RINGS + 1 ? 0.45 : 0.0);
    }

    /**
     * All of it pressed into one ball, {@code r} across: a perfect, silent sphere, the light failing round it, and what is still outside
     * winding in round it.
     */
    public static void sphere(Sink sink, double x, double y, double z, double r, double time, int seed) {
        gloom(sink, x, y, z, r * 3.8, 0.6, -1000.0);
        gloom(sink, x, y, z, r * 1.9, 0.85, -1000.0);
        billow(sink, x, y, z, r, 0.0, 0.05, time, seed);
        for (int k = 0; k < 9; k++) {
            int own = seed + 60 + k * 83;
            double tilt = FireMesh.rand(own, 1) * Math.PI;
            double turn = FireMesh.rand(own, 2) * Math.PI * 2.0;
            double[] u = {Math.cos(turn), 0.0, Math.sin(turn)};
            double[] v = {-Math.sin(turn) * Math.cos(tilt), Math.sin(tilt), Math.cos(turn) * Math.cos(tilt)};
            double run = time * (0.011 + 0.008 * FireMesh.rand(own, 3)) + FireMesh.rand(own, 4);
            double at = run - Math.floor(run);
            int count = 40;
            for (int i = 0; i < count; i++) {
                double s = i / (double) (count - 1);
                double in = clamp(at * 1.5 - 0.5 + s * 0.6);
                double out = r * (1.02 + 1.7 * Math.pow(1.0 - in, 1.4));
                double a = k + in * 7.0 + time * 0.09;
                double px = Math.cos(a) * out;
                double py = Math.sin(a) * out;
                LINE[i * 3] = x + u[0] * px + v[0] * py;
                LINE[i * 3 + 1] = y + u[1] * px + v[1] * py;
                LINE[i * 3 + 2] = z + u[2] * px + v[2] * py;
                THICK[i] = r * (0.05 + 0.06 * FireMesh.rand(own, 6)) * Math.pow(Math.sin(Math.PI * clamp(0.02 + s * 0.96)), 0.8) * Math.min(1.0, (1.0 - at) * 6.0)
                    * Math.min(1.0, in * 9.0);
            }
            arm(sink, count, 0.3, 0.45, time, own);
        }
    }

    /**
     * It is awake: {@code arms} great arms of it stand up behind its master out of a seething heap at ({@code x}, {@code y}, {@code z}), on
     * the ground at the height {@code y}, {@code high} up, heaving, rolled over at their tips, leaning over them the way {@code mood}
     * goes.
     */
    public static void loom(Sink sink, double x, double y, double z, double high, int arms, Mood mood, double time, int seed) {
        gloom(sink, x, y + high * 0.5, z, high * 1.15, 0.6, y);
        // its body: smoke heaped up into a wave that leans over them
        int floors = 8;
        for (int i = 0; i < floors; i++) {
            double s = i / (double) (floors - 1);
            double wide = high * (0.17 + 0.07 * Math.sin(Math.PI * (0.1 + 0.8 * s))) * (1.0 - 0.35 * s);
            double sway = 0.09 * high * s * FireMesh.noise(s * 1.6 - time * 0.02, 0.4, 0.8, seed);
            heap(sink, x + mood.x() * high * 0.4 * s * s + sway, y + wide * 0.45 + high * 0.62 * s, z + mood.z() * high * 0.4 * s * s, wide, 4, time, seed + i * 41);
        }
        for (int i = 0; i < arms; i++) {
            int own = seed + 400 + i * 23;
            double side = arms == 1 ? 0.0 : i / (double) (arms - 1) * 2.0 - 1.0;
            double from = high * (0.12 + 0.4 * (1.0 - Math.abs(side)) * FireMesh.rand(own, 3));
            double[] d = unit(side * 1.1, 1.0 - 0.45 * Math.abs(side), 0.25 * (FireMesh.rand(own, 1) - 0.6));
            tendril(sink, x + side * high * 0.13, y + from, z, d[0], d[1], d[2], high * (0.75 + 0.35 * FireMesh.rand(own, 2)), high * (0.06 - 0.012 * Math.abs(side)),
                1, mood, time, own);
        }
        wisps(sink, x, y + high * 0.35, z, high * 0.28, high * 0.7, 18, high * 0.04, mood, time, seed + 7);
    }
}
