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
package com.hexhaki.piece.magu;

import com.hexhaki.piece.dragon.FireMesh;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Lava rock, what everything solid of the Magu Magu no Mi is made of: a stone whose crust is cracked into uneven five- and six-sided plates,
 * the melt glowing yellow and orange in the cracks between them and dark red under each plate's rim. A {@link Stone} is one rounded, slightly
 * lumpy block of it; a fist, an arm, a hound's head are several of them ({@link #FIST}, {@link #SLEEVE}, MaguArt.hound). A stone is worked out
 * once and only placed, heated and cooled afterwards; what faces away from the eye is not drawn. Pure: client/magu puts it on the arms and in
 * the world, tools/preview shows it off-game.
 */
public final class LavaRock {
    private LavaRock() {
    }

    /** Where the rock goes: four corners and their colours (ARGB), the way the face looks, whether it glows by itself. The arrays are reused. */
    public interface Faces {
        void face(double[] xyz, int[] argb, double[] normal, boolean glows);
    }

    /** From a model's own axes to where its faces go (the eye at the origin there). */
    public static final class Frame {
        /** Row by row, 3 x 4: turned, scaled and mirrored only, never sheared. */
        public final double[] m = {1, 0, 0, 0, 0, 1, 0, 0, 0, 0, 1, 0};
        /** The way up there (unit): the crust is lit from it. */
        public final double[] up = {0, 1, 0};
        /** Whether what faces away from the eye is left out (a figure on a screen has no such eye). */
        public boolean cull = true;

        /** The model's x, y and z axes there (unit), its middle and its scale. */
        public Frame set(double x, double y, double z, double ax, double ay, double az, double bx, double by, double bz, double cx, double cy, double cz, double scale) {
            this.m[0] = ax * scale;
            this.m[1] = bx * scale;
            this.m[2] = cx * scale;
            this.m[3] = x;
            this.m[4] = ay * scale;
            this.m[5] = by * scale;
            this.m[6] = cy * scale;
            this.m[7] = y;
            this.m[8] = az * scale;
            this.m[9] = bz * scale;
            this.m[10] = cz * scale;
            this.m[11] = z;
            return this;
        }

        /** Looking along ({@code ux}, {@code uy}, {@code uz}) (unit) from ({@code x}, {@code y}, {@code z}): the model's x ahead, its y up, its z right. */
        public Frame along(double x, double y, double z, double ux, double uy, double uz, double scale) {
            double rx = -uz;
            double rz = ux;
            double l = Math.sqrt(rx * rx + rz * rz);
            if (l < 1.0E-4) {
                rx = 1.0;
                rz = 0.0;
                l = 1.0;
            }
            rx /= l;
            rz /= l;
            return this.set(x, y, z, ux, uy, uz, -rz * uy, rz * ux - rx * uz, rx * uy, rx, 0.0, rz, scale);
        }

        /** The model's point ({@code x}, {@code y}, {@code z}) there, into {@code out} from {@code at}. */
        public void point(double x, double y, double z, double[] out, int at) {
            for (int r = 0; r < 3; r++) {
                out[at + r] = this.m[r * 4] * x + this.m[r * 4 + 1] * y + this.m[r * 4 + 2] * z + this.m[r * 4 + 3];
            }
        }

        /** This frame turned and moved within itself: {@code in}'s axes and middle are given in this one. */
        public Frame inner(Frame in, Frame out) {
            for (int r = 0; r < 3; r++) {
                for (int c = 0; c < 4; c++) {
                    double v = c == 3 ? this.m[r * 4 + 3] : 0.0;
                    for (int k = 0; k < 3; k++) {
                        v += this.m[r * 4 + k] * in.m[k * 4 + c];
                    }
                    out.m[r * 4 + c] = v;
                }
            }
            System.arraycopy(this.up, 0, out.up, 0, 3);
            out.cull = this.cull;
            return out;
        }

        double scale() {
            return Math.sqrt(this.m[0] * this.m[0] + this.m[4] * this.m[4] + this.m[8] * this.m[8]);
        }
    }

    // ------------------------------------------------------------------------------------------------------ the plates of a ball

    /** The ball cut into plates: 12 of five sides, and 42 of five and six. Each plate its corners' ways, going round. */
    private static final double[][][] FEW = plates(0);
    private static final double[][][] MANY = plates(1);

    private static double[] unit(double x, double y, double z) {
        double l = Math.max(1.0E-9, Math.sqrt(x * x + y * y + z * z));
        return new double[] {x / l, y / l, z / l};
    }

    private static double[][][] plates(int level) {
        double g = (1.0 + Math.sqrt(5.0)) / 2.0;
        List<double[]> points = new ArrayList<>();
        for (double[] p : new double[][] {{-1, g, 0}, {1, g, 0}, {-1, -g, 0}, {1, -g, 0}, {0, -1, g}, {0, 1, g}, {0, -1, -g}, {0, 1, -g}, {g, 0, -1}, {g, 0, 1}, {-g, 0, -1}, {-g, 0, 1}}) {
            points.add(unit(p[0], p[1], p[2]));
        }
        List<int[]> faces = new ArrayList<>(List.of(new int[] {0, 11, 5}, new int[] {0, 5, 1}, new int[] {0, 1, 7}, new int[] {0, 7, 10}, new int[] {0, 10, 11}, new int[] {1, 5, 9},
            new int[] {5, 11, 4}, new int[] {11, 10, 2}, new int[] {10, 7, 6}, new int[] {7, 1, 8}, new int[] {3, 9, 4}, new int[] {3, 4, 2}, new int[] {3, 2, 6}, new int[] {3, 6, 8},
            new int[] {3, 8, 9}, new int[] {4, 9, 5}, new int[] {2, 4, 11}, new int[] {6, 2, 10}, new int[] {8, 6, 7}, new int[] {9, 8, 1}));
        for (int n = 0; n < level; n++) {
            Map<Long, Integer> halves = new HashMap<>();
            List<int[]> finer = new ArrayList<>();
            for (int[] f : faces) {
                int a = half(points, halves, f[0], f[1]);
                int b = half(points, halves, f[1], f[2]);
                int c = half(points, halves, f[2], f[0]);
                finer.add(new int[] {f[0], a, c});
                finer.add(new int[] {f[1], b, a});
                finer.add(new int[] {f[2], c, b});
                finer.add(new int[] {a, b, c});
            }
            faces = finer;
        }
        double[][][] out = new double[points.size()][][];
        for (int p = 0; p < out.length; p++) {
            double[] way = points.get(p);
            double[] side = new double[6];
            FireMesh.basis(way[0], way[1], way[2], side);
            List<double[]> round = new ArrayList<>();
            for (int[] f : faces) {
                if (f[0] == p || f[1] == p || f[2] == p) {
                    double[] a = points.get(f[0]);
                    double[] b = points.get(f[1]);
                    double[] c = points.get(f[2]);
                    double[] m = unit(a[0] + b[0] + c[0], a[1] + b[1] + c[1], a[2] + b[2] + c[2]);
                    round.add(new double[] {m[0], m[1], m[2], Math.atan2(m[0] * side[3] + m[1] * side[4] + m[2] * side[5], m[0] * side[0] + m[1] * side[1] + m[2] * side[2])});
                }
            }
            round.sort((a, b) -> Double.compare(a[3], b[3]));
            out[p] = round.toArray(new double[0][]);
        }
        return out;
    }

    private static int half(List<double[]> points, Map<Long, Integer> halves, int a, int b) {
        return halves.computeIfAbsent((long) Math.min(a, b) << 32 | Math.max(a, b), k -> {
            double[] p = points.get(a);
            double[] q = points.get(b);
            points.add(unit(p[0] + q[0], p[1] + q[1], p[2] + q[2]));
            return points.size() - 1;
        });
    }

    // ------------------------------------------------------------------------------------------------------ a stone

    /** One plate of a stone: its corners going round, its middle, the way it looks. */
    private record Plate(double[] corners, double[] middle, double[] way, int seed) {
    }

    /** A rounded block of lava rock. */
    public static final class Stone {
        final Plate[] plates;
        /** Its size, for how far its plates stand off the melt. */
        final double size;

        /**
         * @param middle where it is; {@code half} its halves; {@code square} how blocky it is (2 a ball, 6 nearly a box)
         * @param turn   how it is turned about its x, y and z (degrees), after it is shaped
         * @param fine   42 plates, or 12
         * @param rough  how uneven it is (0 to 0.2)
         */
        public Stone(double[] middle, double[] half, double square, double[] turn, boolean fine, double rough, int seed) {
            double[][][] cut = fine ? MANY : FEW;
            this.plates = new Plate[cut.length];
            this.size = Math.cbrt(half[0] * half[1] * half[2]);
            Map<String, double[]> moved = new HashMap<>();
            double[] t = {Math.toRadians(turn[0]), Math.toRadians(turn[1]), Math.toRadians(turn[2])};
            for (int p = 0; p < cut.length; p++) {
                int n = cut[p].length;
                double[] corners = new double[n * 3];
                double[] mid = new double[3];
                for (int k = 0; k < n; k++) {
                    double[] d = cut[p][k];
                    // a corner is pushed about the same for the three plates that meet there
                    String name = Math.round(d[0] * 1.0E4) + "," + Math.round(d[1] * 1.0E4) + "," + Math.round(d[2] * 1.0E4);
                    double[] at = moved.computeIfAbsent(name, key -> {
                        int s = seed * 31 + name.hashCode();
                        double push = fine ? 0.2 : 0.3;
                        double[] w = unit(d[0] + push * (MaguArt.rand(s, 1) - 0.5), d[1] + push * (MaguArt.rand(s, 2) - 0.5), d[2] + push * (MaguArt.rand(s, 3) - 0.5));
                        double far = Math.pow(Math.pow(Math.abs(w[0]), square) + Math.pow(Math.abs(w[1]), square) + Math.pow(Math.abs(w[2]), square), -1.0 / square);
                        far *= 1.0 + rough * (2.0 * MaguArt.rand(s, 4) - 1.0);
                        double[] v = {w[0] * far * half[0], w[1] * far * half[1], w[2] * far * half[2]};
                        turned(v, t);
                        return new double[] {v[0] + middle[0], v[1] + middle[1], v[2] + middle[2]};
                    });
                    for (int i = 0; i < 3; i++) {
                        corners[k * 3 + i] = at[i];
                        mid[i] += at[i] / n;
                    }
                }
                double[] way = new double[3];
                for (int k = 0; k < n; k++) {
                    int a = k * 3;
                    int b = (k + 1) % n * 3;
                    way[0] += (corners[a + 1] - mid[1]) * (corners[b + 2] - mid[2]) - (corners[a + 2] - mid[2]) * (corners[b + 1] - mid[1]);
                    way[1] += (corners[a + 2] - mid[2]) * (corners[b] - mid[0]) - (corners[a] - mid[0]) * (corners[b + 2] - mid[2]);
                    way[2] += (corners[a] - mid[0]) * (corners[b + 1] - mid[1]) - (corners[a + 1] - mid[1]) * (corners[b] - mid[0]);
                }
                way = unit(way[0], way[1], way[2]);
                if (way[0] * (mid[0] - middle[0]) + way[1] * (mid[1] - middle[1]) + way[2] * (mid[2] - middle[2]) < 0.0) {
                    way = new double[] {-way[0], -way[1], -way[2]};
                }
                this.plates[p] = new Plate(corners, mid, way, seed * 57 + p * 7);
            }
        }

        private static void turned(double[] v, double[] t) {
            double y = v[1] * Math.cos(t[0]) - v[2] * Math.sin(t[0]);
            double z = v[1] * Math.sin(t[0]) + v[2] * Math.cos(t[0]);
            double x = v[0] * Math.cos(t[1]) + z * Math.sin(t[1]);
            z = z * Math.cos(t[1]) - v[0] * Math.sin(t[1]);
            v[0] = x * Math.cos(t[2]) - y * Math.sin(t[2]);
            v[1] = x * Math.sin(t[2]) + y * Math.cos(t[2]);
            v[2] = z;
        }
    }

    // ------------------------------------------------------------------------------------------------------ drawing it

    /** The crust, from its shaded side to its lit one, and the same with the heat coming through it. */
    private static final int[] CRUST = {0x120907, 0x2A1610, 0x4A2B1E, 0x714833};
    private static final int BAKED = 0x9A2A0C;
    private static final double[] V = new double[4 * 3];
    private static final int[] T = new int[4];
    private static final double[] N = new double[3];
    private static final double[] ALL = new double[6 * 3];
    private static final double[] EDGE = new double[6 * 3];
    private static final int[] HOT = new int[6];
    private static final int[] FLAT = new int[6];

    /**
     * One stone in {@code f}: {@code heat} its melt (0 set, 1 white-hot), {@code crust} how much of it the plates cover (0 bare melt, 1 closed),
     * {@code alpha} 0 to 1, {@code time} (ticks) moves the heat about in its cracks.
     */
    public static void stone(Faces out, Frame f, Stone stone, double heat, double crust, double alpha, double time) {
        if (alpha <= 0.01) {
            return;
        }
        double scale = f.scale();
        double lift = stone.size * 0.075;
        // far off, the red rims are left out: narrower than a dot there
        boolean near = stone.size * scale > 0.02 * Math.sqrt(f.m[3] * f.m[3] + f.m[7] * f.m[7] + f.m[11] * f.m[11]);
        for (Plate p : stone.plates) {
            double[] w = p.way;
            for (int r = 0; r < 3; r++) {
                N[r] = (f.m[r * 4] * w[0] + f.m[r * 4 + 1] * w[1] + f.m[r * 4 + 2] * w[2]) / scale;
            }
            double mx = f.m[0] * p.middle[0] + f.m[1] * p.middle[1] + f.m[2] * p.middle[2] + f.m[3];
            double my = f.m[4] * p.middle[0] + f.m[5] * p.middle[1] + f.m[6] * p.middle[2] + f.m[7];
            double mz = f.m[8] * p.middle[0] + f.m[9] * p.middle[1] + f.m[10] * p.middle[2] + f.m[11];
            if (f.cull && N[0] * mx + N[1] * my + N[2] * mz > 0.0) {
                continue;
            }
            int n = p.corners.length / 3;
            // the melt under the plate, brightest in the cracks: a slow pulse runs through the stone
            double breathes = 0.07 * Math.sin(time * 0.22 + p.middle[0] * 1.7 + p.middle[1] * 1.1 + p.seed % 7);
            for (int k = 0; k < n; k++) {
                f.point(p.corners[k * 3], p.corners[k * 3 + 1], p.corners[k * 3 + 2], ALL, k * 3);
                HOT[k] = FireMesh.argb(alpha, MaguArt.melt(heat + breathes + 0.16 * (MaguArt.rand(p.seed, 20 + k) - 0.4)));
            }
            fan(out, ALL, HOT, n, true);
            boolean gone = MaguArt.rand(p.seed, 1) > crust;
            double shrink = 0.93 - 0.13 * MaguArt.rand(p.seed, 2) - 0.1 * Math.max(0.0, heat - 0.6);
            double tone = 0.36 + 0.42 * (N[0] * f.up[0] + N[1] * f.up[1] + N[2] * f.up[2]) + 0.42 * (MaguArt.rand(p.seed, 3) - 0.5);
            // its rim still red-hot, then the plate itself, thicker over the middle
            int red = FireMesh.argb(alpha, MaguArt.melt(Math.max(0.04, heat * (gone ? 0.86 : 0.5) + breathes)));
            if (gone || near) {
                ring(f, p, n, gone ? 0.7 : shrink + 0.07, lift * 0.4, FLAT, red);
                fan(out, EDGE, FLAT, n, true);
            }
            if (gone) {
                continue;
            }
            int plate = crust(tone);
            plate = FireMesh.mix(plate, BAKED, Math.max(0.0, Math.min(0.7, (heat - 0.62) * 1.6)));
            ring(f, p, n, shrink, lift, FLAT, FireMesh.argb(alpha, plate));
            fan(out, EDGE, FLAT, n, false);
        }
    }

    private static int crust(double tone) {
        double t = Math.max(0.0, Math.min(2.999, tone * 3.0));
        int i = (int) t;
        return FireMesh.mix(CRUST[i], CRUST[i + 1], t - i);
    }

    /** The plate drawn in to {@code in} of its size and lifted off by {@code lift}, each corner a little its own, in one colour. */
    private static void ring(Frame f, Plate p, int n, double in, double lift, int[] colour, int argb) {
        for (int k = 0; k < n; k++) {
            double own = in * (1.0 - 0.17 * MaguArt.rand(p.seed, 30 + k));
            f.point(p.middle[0] + (p.corners[k * 3] - p.middle[0]) * own + p.way[0] * lift, p.middle[1] + (p.corners[k * 3 + 1] - p.middle[1]) * own + p.way[1] * lift,
                p.middle[2] + (p.corners[k * 3 + 2] - p.middle[2]) * own + p.way[2] * lift, EDGE, k * 3);
            colour[k] = argb;
        }
    }

    /** A five- or six-sided face as two of four corners. */
    private static void fan(Faces out, double[] p, int[] c, int n, boolean glows) {
        corner(p, c, 0, 0);
        corner(p, c, 1, 1);
        corner(p, c, 2, 2);
        corner(p, c, 3, 3);
        out.face(V, T, N, glows);
        corner(p, c, 0, 0);
        corner(p, c, 3, 1);
        corner(p, c, 4, 2);
        corner(p, c, n - 1, 3);
        out.face(V, T, N, glows);
    }

    private static void corner(double[] p, int[] c, int from, int to) {
        System.arraycopy(p, from * 3, V, to * 3, 3);
        T[to] = c[from];
    }

    // ------------------------------------------------------------------------------------------------------ the fist

    private static final double[] NO = {0, 0, 0};

    /**
     * A right fist: x ahead, y out of the back of the hand, z to the right; its middle at the origin, 1 from there to its knuckles, the wrist
     * behind it. Four fingers folded down under their knuckles, the thumb across them.
     */
    public static final Stone[] FIST = fist();

    private static Stone[] fist() {
        List<Stone> all = new ArrayList<>();
        all.add(new Stone(new double[] {-0.98, 0.0, 0.02}, new double[] {0.42, 0.40, 0.44}, 2.6, NO, false, 0.1, 1));
        all.add(new Stone(new double[] {-0.22, 0.02, 0.0}, new double[] {0.70, 0.50, 0.68}, 3.6, NO, true, 0.06, 2));
        double[] far = {0.03, 0.07, 0.03, -0.06};
        double[] wide = {0.17, 0.18, 0.175, 0.155};
        for (int k = 0; k < 4; k++) {
            double r = (k - 1.5) * 0.335;
            all.add(new Stone(new double[] {0.44 + far[k], 0.30 + 0.4 * far[k], r}, new double[] {0.30, 0.235, wide[k]}, 3.0, new double[] {0, 0, -14}, false, 0.06, 10 + k));
            all.add(new Stone(new double[] {0.64 + far[k], -0.10, r}, new double[] {0.215, 0.34, wide[k] * 0.96}, 3.4, new double[] {0, 0, 6}, false, 0.06, 20 + k));
        }
        all.add(new Stone(new double[] {0.10, -0.26, -0.66}, new double[] {0.46, 0.21, 0.19}, 2.8, new double[] {0, -16, -10}, false, 0.07, 31));
        all.add(new Stone(new double[] {0.74, -0.34, -0.36}, new double[] {0.17, 0.17, 0.36}, 2.8, new double[] {0, 8, 0}, false, 0.07, 32));
        return all.toArray(new Stone[0]);
    }

    /** An open hand's stones, the fingers spread ahead (Inugami Guren's jaws): laid out as {@link #FIST}. */
    public static final Stone[] CLAW = claw();

    private static Stone[] claw() {
        List<Stone> all = new ArrayList<>();
        all.add(new Stone(new double[] {-0.98, 0.0, 0.02}, new double[] {0.42, 0.40, 0.44}, 2.6, NO, false, 0.1, 1));
        all.add(new Stone(new double[] {-0.24, 0.02, 0.0}, new double[] {0.66, 0.36, 0.66}, 3.4, NO, true, 0.06, 2));
        for (int k = 0; k < 4; k++) {
            double r = (k - 1.5);
            double long1 = k == 0 || k == 3 ? -0.05 : 0.04;
            all.add(new Stone(new double[] {0.62 + long1, 0.16, r * 0.36}, new double[] {0.36, 0.17, 0.155}, 2.8, new double[] {0, -r * 6.0, 14}, false, 0.06, 40 + k));
            all.add(new Stone(new double[] {1.12 + long1 * 2.0, 0.08, r * 0.41}, new double[] {0.32, 0.13, 0.13}, 2.4, new double[] {0, -r * 7.0, -28}, false, 0.06, 50 + k));
        }
        all.add(new Stone(new double[] {0.12, -0.10, -0.76}, new double[] {0.46, 0.18, 0.17}, 2.6, new double[] {0, 38, -8}, false, 0.07, 61));
        return all.toArray(new Stone[0]);
    }

    /**
     * The forearm in rock, in model pixels: x down the arm from the wrist, y out of the back of the hand, z to the right, from the elbow to the
     * hand, each stone running over the next; and the upper arm, the same from the elbow up.
     */
    public static final Stone[] SLEEVE = {
        new Stone(new double[] {-5.3, 0.0, 0.0}, new double[] {1.9, 2.55, 2.55}, 4.4, NO, true, 0.05, 71),
        new Stone(new double[] {-3.0, 0.05, 0.0}, new double[] {2.0, 2.95, 2.9}, 3.8, NO, true, 0.05, 72),
        new Stone(new double[] {-0.6, 0.0, 0.0}, new double[] {1.9, 2.65, 2.65}, 4.0, NO, true, 0.05, 73),
    };
    public static final Stone[] UPPER = {
        new Stone(new double[] {-9.6, 0.05, 0.1}, new double[] {2.1, 2.75, 2.75}, 3.6, NO, true, 0.05, 75),
        new Stone(new double[] {-7.0, 0.0, 0.0}, new double[] {2.0, 2.6, 2.6}, 4.2, NO, true, 0.05, 76),
    };

    /** Loose pieces, about 1 across from their middles. */
    public static final Stone[] CHUNKS = {
        new Stone(NO, new double[] {1.0, 0.8, 0.9}, 2.6, NO, false, 0.16, 81),
        new Stone(NO, new double[] {0.8, 1.0, 0.75}, 3.0, NO, false, 0.18, 82),
        new Stone(NO, new double[] {1.15, 0.7, 0.8}, 2.4, NO, false, 0.14, 83),
        new Stone(NO, new double[] {0.9, 0.9, 0.9}, 3.4, NO, false, 0.2, 84),
    };

    /** All of {@code model}. */
    public static void all(Faces out, Frame f, Stone[] model, double heat, double crust, double alpha, double time) {
        for (Stone stone : model) {
            stone(out, f, stone, heat, crust, alpha, time);
        }
    }

    // ------------------------------------------------------------------------------------------------------ in the world

    /** The world's effects draw it as they draw everything: one colour a corner, no light of the world's. */
    static final class InFire implements Faces {
        FireMesh.Sink sink;

        @Override
        public void face(double[] xyz, int[] argb, double[] normal, boolean glows) {
            this.sink.quad(xyz, argb);
        }
    }

    private static final InFire FIRE = new InFire();
    private static final Frame AT = new Frame();

    /** A fist of lava rock flying along ({@code ux}, {@code uy}, {@code uz}) (unit) at ({@code x}, {@code y}, {@code z}) off the eye, {@code size} from its middle to its knuckles. */
    public static void fist(FireMesh.Sink sink, double x, double y, double z, double ux, double uy, double uz, double size, double heat, double time) {
        FIRE.sink = sink;
        all(FIRE, AT.along(x, y, z, ux, uy, uz, size), FIST, heat, 0.93, 1.0, time);
    }

    /** A loose piece {@code r} across from its middle, tumbling about an axis of its own by {@code turn} (radians). */
    public static void chunk(FireMesh.Sink sink, double x, double y, double z, double r, double turn, double heat, double crust, double alpha, double time, int seed) {
        if (r < 0.015 || x * x + y * y + z * z < r * r * 1.4) {
            return;
        }
        double lean = MaguArt.rand(seed, 7) * 6.28;
        double ca = Math.cos(turn);
        double sa = Math.sin(turn);
        double cl = Math.cos(lean);
        double sl = Math.sin(lean);
        // the axes turned by turn about z, then all of it by lean about y
        AT.set(x, y, z, ca * cl, sa, -ca * sl, -sa * cl, ca, sa * sl, sl, 0.0, cl, r);
        FIRE.sink = sink;
        stone(FIRE, AT, CHUNKS[Math.floorMod(seed, CHUNKS.length)], heat, crust, alpha, time);
    }

    /** Faces of rock into the world's effects. */
    static Faces into(FireMesh.Sink sink) {
        FIRE.sink = sink;
        return FIRE;
    }

    /** Any model in the frame {@code f} into the world's effects. */
    static void all(FireMesh.Sink sink, Frame f, Stone[] model, double heat, double crust, double time) {
        FIRE.sink = sink;
        all(FIRE, f, model, heat, crust, 1.0, time);
    }
}
