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
package com.hexhaki.piece;

import com.hexhaki.piece.armor.ClothDrape;
import com.hexhaki.piece.armor.ClothGeo;
import com.hexhaki.piece.armor.GrandFleet;
import com.hexhaki.piece.client.armor.PlateBuffers;
import com.hexhaki.piece.npc.Build;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;
import java.util.stream.Stream;

/**
 * The body under the clothes. The skin is folded here by bendy-lib's own bend, written anew from its source (IBendable.applyBend,
 * BendableCuboid.Builder) and not by the mod's, then every coat, shirt and pair of trousers is laid on the same pose by the game's code: no
 * texel of skin a piece covers on somebody who stands still may show on somebody who bends. And a woman's own figure: a player's beside a
 * townswoman's, bare, on a torso that bends, and in a chestplate.
 */
public final class BodyTests {
    private static final Path SRC = Path.of("src/main/java/com/hexhaki/piece");
    private static final int TORSO = ClothGeo.BODY;
    /** The furthest any clip a player can play bends the torso (degrees); a body thrown about by a boss goes further, for a moment. */
    private static final double MOST = 80.0;

    public static void main(String[] args) throws Exception {
        folds();
        covered();
        figure();
        stoops();
        plate();
        wiring();
        Check.done("BodyTests");
    }

    // ------------------------------------------------------------------------------------------------ bendy-lib's bend

    /** A part's box: x, y, z of its near and its far corner. */
    static double[] box(int part, boolean slim) {
        return switch (part) {
            case ClothGeo.BODY -> new double[] {-4, 0, -2, 4, 12, 2};
            case ClothGeo.RIGHT_ARM -> new double[] {slim ? -2 : -3, -2, -2, 1, 10, 2};
            case ClothGeo.LEFT_ARM -> new double[] {-1, -2, -2, slim ? 2 : 3, 10, 2};
            default -> new double[] {-2, 0, -2, 2, 12, 2};
        };
    }

    /**
     * IBendable.applyBend on one point: the box's end toward {@code up} (Direction.UP: a limb's far end) or away from it (Direction.DOWN: the
     * torso's top) is turned about the box's middle, both halves sheared along the box so that they meet.
     */
    static double[] bend(double[] p, double[] box, boolean up, double axis, double angle) {
        if (Math.abs(angle) < 1.0E-4) {
            return p.clone();
        }
        double cx = (box[0] + box[3]) / 2;
        double cy = (box[1] + box[4]) / 2;
        double cz = (box[2] + box[5]) / 2;
        double dy = up ? 1 : -1;
        // (cos a, 0, sin a) turned by the direction's own turn: Direction.DOWN's is half a turn about x
        double ax = Math.cos(axis);
        double az = Math.sin(axis) * (up ? 1 : -1);
        // the bend's plane: its normal is the direction crossed with the axis
        double nx = dy * az;
        double nz = -dy * ax;
        double off = nx * (p[0] - cx) + nz * (p[2] - cz);
        if (up) {
            off = -off;
        }
        double base = dy * (p[1] - (up ? box[4] : box[1]));
        double other = dy * (p[1] - (up ? box[1] : box[4]));
        double half = dy * (box[4] - box[1]) / 2; // BendableCuboid.fullSize, signed by the direction
        double s = Math.tan(angle / 2) * off;
        double y = p[1] + dy * (Math.abs(base) < Math.abs(other) ? -base : -other) / half * s;
        if (Math.abs(base) >= Math.abs(other)) {
            return new double[] {p[0], y, p[2]};
        }
        double x = p[0] - cx;
        double z = p[2] - cz;
        y -= cy;
        double c = Math.cos(angle);
        double n = Math.sin(angle);
        double t = (ax * x + az * z) * (1 - c);
        return new double[] {x * c - az * y * n + ax * t + cx, y * c + (az * x - ax * z) * n + cy, z * c + ax * y * n + az * t + cz};
    }

    static double[] bend(double[] p, int part, boolean slim, double axis, double angle) {
        return bend(p, box(part, slim), part != TORSO, axis, angle);
    }

    /** The mod's own fold is that bend, on every part, whichever way it goes; and the bend has no step in it where its halves meet. */
    static void folds() {
        Random random = new Random(32);
        for (int i = 0; i < 4000; i++) {
            int part = random.nextInt(5);
            boolean slim = random.nextBoolean();
            double[] b = box(part, slim);
            double[] p = new double[3];
            for (int k = 0; k < 3; k++) {
                p[k] = b[k] - 0.5 + (b[k + 3] - b[k] + 1) * random.nextDouble();
            }
            double axis = (random.nextDouble() - 0.5) * 6.0;
            double angle = (random.nextDouble() - 0.5) * 3.0;
            ClothDrape.Pose pose = new ClothDrape.Pose().rest(slim);
            set(pose, part, axis, angle);
            double[] want = bend(p, part, slim, axis, angle);
            float[] at = {(float) p[0], (float) p[1], (float) p[2]};
            ClothDrape.carry(at, part, pose);
            for (int k = 0; k < 3; k++) {
                Check.near(at[k] - pose.part[part][k], want[k], 0.002, "the mod folds part " + part + " as bendy-lib does");
            }
            p[1] = (b[1] + b[4]) / 2 - 1.0E-7;
            double[] above = bend(p, part, slim, axis, angle);
            p[1] += 2.0E-7;
            double[] below = bend(p, part, slim, axis, angle);
            Check.that(Math.abs(above[0] - below[0]) + Math.abs(above[1] - below[1]) + Math.abs(above[2] - below[2]) < 1.0E-4, "a bend's halves meet");
        }
    }

    private static void set(ClothDrape.Pose pose, int part, double axis, double angle) {
        if (part == TORSO) {
            // (the two the torso's box takes, in two parts)
            pose.torsoAxis = (float) (axis * 0.25);
            pose.torsoBend = (float) (angle * 0.25);
            pose.bodyAxis = (float) (axis * 0.75);
            pose.bodyBend = (float) (angle * 0.75);
        } else {
            pose.limb[part - 1][0] = (float) axis;
            pose.limb[part - 1][1] = (float) angle;
        }
    }

    // ------------------------------------------------------------------------------------------------ the skin under the cloth

    /** A texel of a part's skin: its corners. */
    private static List<double[][]> texels(int part, boolean slim) {
        double[] b = box(part, slim);
        List<double[][]> out = new ArrayList<>();
        for (int side = 0; side < 6; side++) {
            int fixed = side / 2;
            int first = fixed == 0 ? 2 : 0;
            int second = fixed == 1 ? 2 : 1;
            double at = b[fixed + (side % 2) * 3];
            for (double i = b[first]; i < b[first + 3]; i++) {
                for (double j = b[second]; j < b[second + 3]; j++) {
                    double[][] c = new double[4][3];
                    for (int k = 0; k < 4; k++) {
                        c[k][fixed] = at;
                        c[k][first] = i + (k == 1 || k == 2 ? 1 : 0);
                        c[k][second] = j + (k >= 2 ? 1 : 0);
                    }
                    // outward by the corners' own turn, as it is before any bend
                    if ((cross(c)[fixed] > 0) != (side % 2 == 1)) {
                        double[] swap = c[1];
                        c[1] = c[3];
                        c[3] = swap;
                    }
                    out.add(c);
                }
            }
        }
        return out;
    }

    private static double[] cross(double[][] c) {
        double[] u = new double[3];
        double[] v = new double[3];
        for (int a = 0; a < 3; a++) {
            u[a] = c[2][a] - c[0][a];
            v[a] = c[3][a] - c[1][a];
        }
        return new double[] {u[1] * v[2] - u[2] * v[1], u[2] * v[0] - u[0] * v[2], u[0] * v[1] - u[1] * v[0]};
    }

    /** Whether cloth lies before each texel of the part's skin (within three pixels of it, straight out). */
    static boolean[] under(ClothGeo geo, boolean slim, boolean woman, int part, double axis, double angle) {
        ClothDrape.Pose pose = new ClothDrape.Pose().rest(slim);
        for (int p = 0; p < 5; p++) {
            pose.hidden[p] = p != part;
        }
        set(pose, part, axis, angle);
        if (woman) {
            pose.female = true;
            pose.full = FemaleBody.PLAYER;
            pose.curves = 1.0F;
            pose.shapeFemale(!slim);
        }
        ClothDrape.Out cloth = new ClothDrape.Out();
        ClothDrape.build(geo, pose, cloth);
        List<double[][]> texels = texels(part, slim);
        boolean[] out = new boolean[texels.size()];
        float[] g = new float[3];
        for (int i = 0; i < out.length; i++) {
            double[][] q = new double[4][];
            for (int k = 0; k < 4; k++) {
                double[] p = texels.get(i)[k];
                if (woman && part != ClothGeo.RIGHT_ARM && part != ClothGeo.LEFT_ARM) {
                    put(g, p);
                    if (part == TORSO) {
                        Curves.torso(g, 1.0);
                    } else {
                        Curves.leg(g, part == ClothGeo.RIGHT_LEG, 1.0);
                    }
                    p = new double[] {g[0], g[1], g[2]};
                }
                put(g, bend(p, part, slim, axis, angle));
                ClothDrape.place(g, pose.part[part]);
                q[k] = new double[] {g[0], g[1], g[2]};
            }
            double[] n = cross(q);
            double l = Math.sqrt(n[0] * n[0] + n[1] * n[1] + n[2] * n[2]);
            double[] m = new double[3];
            for (int a = 0; a < 3; a++) {
                m[a] = (q[0][a] + q[1][a] + q[2][a] + q[3][a]) / 4;
                n[a] /= Math.max(1.0E-9, l);
            }
            out[i] = l < 1.0E-6 || before(m, n, cloth);
        }
        return out;
    }

    private static void put(float[] g, double[] p) {
        for (int a = 0; a < 3; a++) {
            g[a] = (float) p[a];
        }
    }

    private static boolean before(double[] p, double[] n, ClothDrape.Out cloth) {
        float[] d = cloth.data;
        int s = ClothDrape.STRIDE;
        for (int c = 0; c < cloth.corners; c += 4) {
            for (int t = 1; t < 3; t++) {
                double h = hit(p, n, d, c * s, (c + t) * s, (c + t + 1) * s);
                if (h >= -0.02 && h <= 3.0) {
                    return true;
                }
            }
        }
        return false;
    }

    /** How far along {@code n} from {@code p} the triangle is; NaN: not at all. */
    private static double hit(double[] p, double[] n, float[] d, int a, int b, int c) {
        double ux = d[b] - d[a];
        double uy = d[b + 1] - d[a + 1];
        double uz = d[b + 2] - d[a + 2];
        double vx = d[c] - d[a];
        double vy = d[c + 1] - d[a + 1];
        double vz = d[c + 2] - d[a + 2];
        double px = n[1] * vz - n[2] * vy;
        double py = n[2] * vx - n[0] * vz;
        double pz = n[0] * vy - n[1] * vx;
        double det = ux * px + uy * py + uz * pz;
        if (Math.abs(det) < 1.0E-9) {
            return Double.NaN;
        }
        double tx = p[0] - d[a];
        double ty = p[1] - d[a + 1];
        double tz = p[2] - d[a + 2];
        double u = (tx * px + ty * py + tz * pz) / det;
        double qx = ty * uz - tz * uy;
        double qy = tz * ux - tx * uz;
        double qz = tx * uy - ty * ux;
        double v = (n[0] * qx + n[1] * qy + n[2] * qz) / det;
        return u < -1.0E-3 || v < -1.0E-3 || u + v > 1.001 ? Double.NaN : (vx * qx + vy * qy + vz * qz) / det;
    }

    /** No piece lets skin out that it covers at rest, on a man and on a woman, wide arms and slim, however far any part of them bends. */
    static void covered() {
        double[][] bends = {{0, 5}, {0, 20}, {0, 45}, {0, MOST}, {0, -20}, {0, -60}, {0.6, 35}, {1.2, -35}};
        List<String> shown = new ArrayList<>();
        int[] looked = new int[1];
        Arrays.stream(GrandFleet.Outfit.values()).parallel().forEach(outfit -> {
            for (GrandFleet.Fit fit : GrandFleet.Fit.values()) {
                boolean slim = fit == GrandFleet.Fit.ALEX;
                for (GrandFleet.Slot slot : new GrandFleet.Slot[] {GrandFleet.Slot.CHEST, GrandFleet.Slot.LEGS}) {
                    ClothGeo geo = ClothGeo.load(new GrandFleet.Piece(outfit, slot).geoPath(fit));
                    for (int part : slot == GrandFleet.Slot.CHEST ? new int[] {0, 1, 2} : new int[] {3, 4}) {
                        for (boolean woman : new boolean[] {false, true}) {
                            boolean[] still = under(geo, slim, woman, part, 0, 0);
                            for (double[] b : bends) {
                                if (part != TORSO && Math.abs(b[1]) > 50) {
                                    continue; // (an elbow's or a knee's inner corner folds into itself past there: nothing of it is seen)
                                }
                                boolean[] now = under(geo, slim, woman, part, b[0], Math.toRadians(b[1]));
                                int out = 0;
                                for (int i = 0; i < now.length; i++) {
                                    out += still[i] && !now[i] ? 1 : 0;
                                }
                                synchronized (shown) {
                                    looked[0]++;
                                    if (out > 0) {
                                        shown.add(outfit.key() + " " + fit.key() + (woman ? " on a woman" : "") + ", part " + part + " bent " + b[1] + ": " + out);
                                    }
                                }
                            }
                        }
                    }
                }
            }
        });
        Check.that(looked[0] >= 3840, "every piece was bent: " + looked[0]);
        Check.that(shown.isEmpty(), "skin shows through the clothes " + shown.size() + " times: " + shown.subList(0, Math.min(6, shown.size())));
    }

    // ------------------------------------------------------------------------------------------------ a woman's figure

    /** A player who is a woman has a townswoman's figure, of the size that stands in the middle of all of theirs. */
    static void figure() {
        Check.near(FemaleBody.PLAYER, (Build.CHEST_LEAST + Build.CHEST_MOST) / 2, 0.001, "her chest is the middle one of all the townswomen's");
        Random random = new Random(9);
        double hips = 0;
        double shoulders = 0;
        int n = 2000;
        for (int i = 0; i < n; i++) {
            Build b = Build.of(new java.util.UUID(random.nextLong(), random.nextLong()), true);
            hips += b.hips() / n;
            shoulders += b.shoulders() / n;
        }
        // a townswoman's leg hangs further out by what it is wider (client/npc/OwnBody.place); a player's stays on the game's own hip
        double theirs = 1.9 + 2.0 * (hips - 1.0);
        for (float y : new float[] {0.0F, 4.0F, 8.0F, 12.0F}) {
            float[] outer = {2.0F, y, 0.0F};
            Curves.leg(outer, false, 1.0);
            Check.near(1.9 + outer[0] * FemaleBody.HIPS, theirs + outer[0] * hips, 0.12, "her outline " + y + " pixels down her leg is a townswoman's");
        }
        Check.near(FemaleBody.THIGHS, 1.0, 1.0E-6, "her legs are as deep as theirs");
        Check.near(shoulders, 1.0, 0.01, "and her shoulders, the game's own, as broad");
    }

    /** What is on a bent torso is folded with it: the edges of a bust and of a belly stay on the skin, and the bust stands as far out of it as at rest. */
    static void stoops() {
        for (double[] b : new double[][] {{0, 20}, {0, 45}, {0, -40}, {0.7, 30}}) {
            float axis = (float) b[0];
            float angle = (float) Math.toRadians(b[1]);
            int edges = 0;
            for (float[][] f : FemaleBody.bustFaces(0.4F, 0.1F, FemaleBody.PLAYER, 0.0F)) {
                for (int k = 0; k < 4; k++) {
                    float[] at = {f[k][0], f[k][1], f[k][2]};
                    ClothDrape.stoop(at, axis, angle);
                    double[] want = bend(new double[] {f[k][0], f[k][1], f[k][2]}, TORSO, false, axis, angle);
                    Check.near(Math.abs(at[0] - want[0]) + Math.abs(at[1] - want[1]) + Math.abs(at[2] - want[2]), 0.0, 0.002, "her bust folds with her torso");
                    edges += f[k][2] == FemaleBody.BUST_FRONT ? 1 : 0;
                }
                float[] way = {f[4][0], f[4][1], f[4][2]};
                double was = Math.sqrt(way[0] * way[0] + way[1] * way[1] + way[2] * way[2]);
                ClothDrape.lean(way, 3.0F, axis, angle);
                Check.near(Math.sqrt(way[0] * way[0] + way[1] * way[1] + way[2] * way[2]), was, 1.0E-4, "a face's way is only turned");
            }
            Check.that(edges > 20, "her bust begins on the skin");
            // the way of a flat front turns as the front does
            float[] way = {0.0F, 0.0F, -1.0F};
            ClothDrape.lean(way, 3.0F, axis, angle);
            double[] a = bend(new double[] {-1, 2, -2}, TORSO, false, axis, angle);
            double[] c = bend(new double[] {1, 2, -2}, TORSO, false, axis, angle);
            double[] d = bend(new double[] {-1, 2.0, -2.001}, TORSO, false, axis, angle);
            Check.near(way[0] * (c[0] - a[0]) + way[1] * (c[1] - a[1]) + way[2] * (c[2] - a[2]), 0.0, Math.abs(Math.sin(axis)) + 1.0E-3, "it is square to the front");
            Check.that(way[0] * (d[0] - a[0]) + way[1] * (d[1] - a[1]) + way[2] * (d[2] - a[2]) > 0.0, "and faces out of it");
        }
    }

    // ------------------------------------------------------------------------------------------------ in a chestplate

    /** Keeps the faces it is given. */
    static final class Sheet implements VertexConsumer {
        final List<float[]> corners = new ArrayList<>();

        @Override
        public void m_5954_(float x, float y, float z, float r, float g, float b, float a, float u, float v, int over, int light, float nx, float ny, float nz) {
            this.corners.add(new float[] {x, y, z, u, v, nx, ny, nz});
        }

        @Override
        public VertexConsumer m_6122_(int r, int g, int b, int a) {
            return this;
        }

        @Override
        public VertexConsumer m_7421_(float u, float v) {
            return this;
        }

        @Override
        public VertexConsumer m_5483_(double x, double y, double z) {
            return this;
        }

        @Override
        public void m_5752_() {
        }

        @Override
        public VertexConsumer m_7122_(int u, int v) {
            return this;
        }

        @Override
        public VertexConsumer m_7120_(int u, int v) {
            return this;
        }

        @Override
        public VertexConsumer m_5601_(float x, float y, float z) {
            return this;
        }

        @Override
        public void m_7404_(int r, int g, int b, int a) {
        }

        @Override
        public void m_141991_() {
        }
    }

    /** The game's chestplate as its model draws it, its paint over a sheet of {@code sheet} texels begun at ({@code u}, {@code v}); {@code bent}: a face to a texel, folded. */
    static void plate(VertexConsumer to, double grow, double u, double v, double[] sheet, double angle) {
        double[] b = {-4 - grow, -grow, -2 - grow, 4 + grow, 12 + grow, 2 + grow};
        // its sides: right, front, left, back; each its paint's first column, its breadth, and which way its corners run
        double[][] sides = {{0, 4, b[0], b[5], b[0], b[2], -1, 0}, {4, 8, b[0], b[2], b[3], b[2], 0, -1}, {12, 4, b[3], b[2], b[3], b[5], 1, 0}, {16, 8, b[3], b[5], b[0], b[5], 0, 1}};
        for (double[] s : sides) {
            int across = angle == 0 ? 1 : (int) s[1];
            int down = angle == 0 ? 1 : 12;
            for (int i = 0; i < across; i++) {
                for (int j = 0; j < down; j++) {
                    double[][] st = {{i + 1.0, j}, {i, j}, {i, j + 1.0}, {i + 1.0, j + 1.0}}; // (the game's order: the right end of the top first)
                    for (double[] c : st) {
                        double f = c[0] / across;
                        double g = c[1] / down;
                        double[] p = {s[2] + (s[4] - s[2]) * f, b[1] + (b[4] - b[1]) * g, s[3] + (s[5] - s[3]) * f};
                        p = bend(p, b, false, 0, angle);
                        to.m_5954_((float) p[0], (float) p[1], (float) p[2], 1, 1, 1, 1, (float) ((u + s[0] + s[1] * f) / sheet[0]), (float) ((v + 4 + 12 * g) / sheet[1]), 0, 0,
                            (float) s[6], 0, (float) s[7]);
                    }
                }
            }
        }
    }

    /** A chestplate comes out over her bust and nowhere else, whole, the same in every pass, standing and bent; trousers under it stay as they are. */
    static void plate() {
        for (double angle : new double[] {0, 0.6}) {
            Sheet metal = new Sheet();
            Sheet gleam = new Sheet();
            Sheet trim = new Sheet();
            Sheet legs = new Sheet();
            Sheet[] each = {metal, gleam, trim, legs};
            int[] pass = {0};
            PlateBuffers buffers = new PlateBuffers(type -> each[pass[0]++], FemaleBody.PLAYER, 1.0);
            plate(buffers.m_6299_(null), 1.01, 16, 16, new double[] {64, 32}, angle);
            plate(buffers.m_6299_(null), 1.01, 16, 16, new double[] {64, 32}, angle);
            plate(buffers.m_6299_(null), 1.01, 416, 116, new double[] {1024, 512}, angle); // (a trim is painted from an atlas of its own)
            plate(buffers.m_6299_(null), 0.51, 16, 16, new double[] {64, 32}, angle);
            Check.that(metal.corners.size() == gleam.corners.size() && metal.corners.size() == trim.corners.size() && metal.corners.size() % 4 == 0, "every pass draws the same faces");
            double most = 0;
            for (int i = 0; i < metal.corners.size(); i++) {
                float[] a = metal.corners.get(i);
                for (int k = 0; k < 3; k++) {
                    Check.that(a[k] == gleam.corners.get(i)[k] && a[k] == trim.corners.get(i)[k], "to the last bit");
                }
                if (angle == 0) {
                    boolean front = a[7] < -0.2F;
                    double out = -a[2] - 3.01;
                    if (front) {
                        most = Math.max(most, out);
                        double x = a[3] * 64.0 - 24.0;
                        double y = a[4] * 32.0 - 20.0;
                        Check.near(out, PlateChest.pixels(x, y, FemaleBody.PLAYER), 1.0E-3, "the plate stands out by her shape");
                        Check.near(a[0], x * 5.01 / 4.0, 1.0E-3, "and its paint stays where it is");
                        if (Math.abs(x) > 3.999 || a[1] <= FemaleBody.BUST_TOP || a[1] >= FemaleBody.BUST_BOTTOM) {
                            Check.near(out, 0.0, 1.0E-3, "its edges are closed");
                        }
                    }
                    double l = Math.sqrt(a[5] * a[5] + a[6] * a[6] + a[7] * a[7]);
                    Check.near(l, 1.0, 1.0E-3, "every face has a way it faces");
                }
            }
            if (angle == 0) {
                double skin = (FemaleBody.BUST_FRONT - FemaleBody.BUST_OUT) * FemaleBody.PLAYER;
                Check.near(most, skin * PlateChest.FULL, 0.02, "as far as it should");
                Check.that(most + 1.01 > skin, "and never inside her: " + most);
            }
            Sheet plain = new Sheet();
            plate(plain, 0.51, 16, 16, new double[] {64, 32}, angle);
            Check.that(legs.corners.size() == plain.corners.size(), "what is not the chestplate keeps its faces");
            for (int i = 0; i < plain.corners.size(); i++) {
                Check.that(Arrays.equals(plain.corners.get(i), legs.corners.get(i)), "as they were");
            }
            Check.that(metal.corners.size() <= (angle == 0 ? 700 : 3200), "and it is not many faces: " + metal.corners.size() / 4);
        }
        Check.that(PlateChest.front(new double[][] {{0.1, 0.7}, {0.2, 0.7}, {0.2, 0.9}, {0.1, 0.9}}) == null, "a leg's paint is not the chest's");
    }

    // ------------------------------------------------------------------------------------------------ in the game

    static void wiring() throws Exception {
        String layer = Files.readString(SRC.resolve("client/render/FigureLayer.java"));
        Check.that(layer.contains("SwordLayer.bendAbout(pose, 0.375F, body[0], -body[1])") && layer.contains("body[1] + torso[1]"),
            "her bust is drawn without the layer's own bend and with the torso's");
        Check.that(layer.contains("instanceof ArmorItem"), "only armour covers it");
        Check.that(Files.readString(SRC.resolve("client/armor/ArmourFollowsBody.java")).contains("shaped(pose, buffers, entity)"), "a chestplate is drawn into her shape");
        String outer = Files.readString(SRC.resolve("client/render/OuterLayers.java"));
        Check.that(outer.contains("body.getY() + torso.getY()"), "a voxel jacket gives way to the flat one by all the torso's bend");
        int bent = 0;
        try (Stream<Path> clips = Files.list(Path.of("src/main/resources/assets/hexhaki/player_animation"))) {
            for (Path clip : (Iterable<Path>) clips::iterator) {
                String name = clip.getFileName().toString();
                String text = Files.readString(clip);
                double most = furthest(text, "torso") + furthest(text, "body");
                bent += most > 5.0 ? 1 : 0;
                Check.that(most <= MOST || name.startsWith("thragg_"), "the clothes were looked at as far as " + name + " bends: " + most);
            }
        }
        Check.that(bent > 300, "the clips' bends were read: " + bent);
    }

    /** The furthest {@code part} is bent in a clip (degrees). */
    private static double furthest(String clip, String part) {
        double most = 0.0;
        java.util.regex.Matcher m = java.util.regex.Pattern.compile("\"" + part + "\"\\s*:\\s*\\{[^}]*\"bend\"\\s*:\\s*(-?[0-9.]+)").matcher(clip);
        while (m.find()) {
            most = Math.max(most, Math.abs(Double.parseDouble(m.group(1))));
        }
        return most;
    }
}
