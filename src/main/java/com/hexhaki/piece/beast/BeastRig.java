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
package com.hexhaki.piece.beast;

import com.hexhaki.piece.fleet.MiniJson;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 5.4.6: a sea beast's bones as GeckoLib bakes and moves them (the owner's geo, assets/hexpiece/geo/&lt;model&gt;.geo.json), so the
 * server knows where its jaws and its body are as every client draws them: its hitbox along the whole body (npc/SeaBeastPart), the bite
 * landing where the jaws close (Integration.txt: "Trigger damage server-side at jaw contact"). GeckoLib's own math: a bone's pivot baked
 * as (-x, y, z), its rotation (-x, -y, z), its cubes mirrored in x; RenderUtils.prepMatrixForBone: moved by (-pos.x, pos.y, pos.z),
 * turned about its pivot (z, then y, then x), scaled; a child inside its parent. Model frame: blocks, +Y up, the head toward -Z. Pure.
 */
public final class BeastRig {
    /** Bone names, parents (-1 none: root), baked pivots (blocks), and each bone's own cubes' bounds (baked, blocks; null if none). */
    public final String[] names;
    public final int[] parent;
    public final double[][] pivot;
    public final double[][] lo;
    public final double[][] hi;
    private final Map<String, Integer> index = new HashMap<>();

    private static final Map<String, BeastRig> LOADED = new HashMap<>();

    BeastRig(List<String> names, List<String> parents, List<double[]> pivots, List<double[]> lo, List<double[]> hi) {
        int n = names.size();
        this.names = names.toArray(new String[0]);
        this.parent = new int[n];
        this.pivot = pivots.toArray(new double[0][]);
        this.lo = lo.toArray(new double[0][]);
        this.hi = hi.toArray(new double[0][]);
        for (int i = 0; i < n; i++) {
            this.index.put(this.names[i], i);
        }
        for (int i = 0; i < n; i++) {
            String p = parents.get(i);
            this.parent[i] = p == null ? -1 : this.index.getOrDefault(p, -1);
        }
    }

    /** A beast's bones, loaded from the jar once. */
    public static synchronized BeastRig get(String model) {
        BeastRig rig = LOADED.get(model);
        if (rig == null) {
            try (InputStream in = BeastRig.class.getResourceAsStream("/assets/hexpiece/geo/" + model + ".geo.json")) {
                if (in == null) {
                    throw new IllegalStateException("the jar has no assets/hexpiece/geo/" + model + ".geo.json");
                }
                rig = parse(new String(in.readAllBytes(), StandardCharsets.UTF_8));
            } catch (IOException failure) {
                throw new IllegalStateException("cannot read the sea beast " + model, failure);
            }
            LOADED.put(model, rig);
        }
        return rig;
    }

    @SuppressWarnings("unchecked")
    public static BeastRig parse(String json) {
        Map<String, Object> root = (Map<String, Object>) MiniJson.parse(json);
        Map<String, Object> geo = (Map<String, Object>) ((List<Object>) root.get("minecraft:geometry")).get(0);
        List<String> names = new ArrayList<>();
        List<String> parents = new ArrayList<>();
        List<double[]> pivots = new ArrayList<>();
        List<double[]> los = new ArrayList<>();
        List<double[]> his = new ArrayList<>();
        for (Object o : (List<Object>) geo.get("bones")) {
            Map<String, Object> bone = (Map<String, Object>) o;
            names.add((String) bone.get("name"));
            parents.add((String) bone.get("parent"));
            double[] p = vec(bone.get("pivot"));
            pivots.add(new double[] {-p[0] / 16.0, p[1] / 16.0, p[2] / 16.0});
            double[] lo = null;
            double[] hi = null;
            if (bone.get("cubes") instanceof List<?> cubes) {
                for (Object c : cubes) {
                    Map<String, Object> cube = (Map<String, Object>) c;
                    double[] origin = vec(cube.get("origin"));
                    double[] size = vec(cube.get("size"));
                    double inflate = cube.get("inflate") instanceof Double d ? d : 0.0;
                    // baked: x mirrored
                    double[] a = {-(origin[0] + size[0]) - inflate, origin[1] - inflate, origin[2] - inflate};
                    double[] b = {-origin[0] + inflate, origin[1] + size[1] + inflate, origin[2] + size[2] + inflate};
                    if (lo == null) {
                        lo = new double[] {a[0] / 16.0, a[1] / 16.0, a[2] / 16.0};
                        hi = new double[] {b[0] / 16.0, b[1] / 16.0, b[2] / 16.0};
                    } else {
                        for (int k = 0; k < 3; k++) {
                            lo[k] = Math.min(lo[k], a[k] / 16.0);
                            hi[k] = Math.max(hi[k], b[k] / 16.0);
                        }
                    }
                }
            }
            los.add(lo);
            his.add(hi);
        }
        return new BeastRig(names, parents, pivots, los, his);
    }

    static double[] vec(Object o) {
        if (!(o instanceof List<?> list) || list.size() < 3) {
            return new double[3];
        }
        double[] v = new double[3];
        for (int i = 0; i < 3; i++) {
            v[i] = list.get(i) instanceof Double d ? d : 0.0;
        }
        return v;
    }

    /** The bone named {@code name}'s index, or -1. */
    public int index(String name) {
        Integer i = this.index.get(name);
        return i == null ? -1 : i;
    }

    public int size() {
        return this.names.length;
    }

    /**
     * Each bone's matrix (3 by 4, row-major: m[0..3] the x row) in the model frame for {@code pose} (per bone, as BeastPose lays it:
     * rotation x, y, z in radians as GeckoLib's bone holds it, position x, y, z in model pixels as the clip keys it, scale x, y, z),
     * into {@code out} (one 12-array a bone; bones in the geo's order, every parent before its children).
     */
    public void solve(double[][] pose, double[][] out) {
        double[] local = new double[12];
        for (int i = 0; i < this.names.length; i++) {
            double[] p = pose[i];
            double[] piv = this.pivot[i];
            // T(-pos.x, pos.y, pos.z) T(pivot) Rz Ry Rx S T(-pivot)
            double cx = Math.cos(p[0]);
            double sx = Math.sin(p[0]);
            double cy = Math.cos(p[1]);
            double sy = Math.sin(p[1]);
            double cz = Math.cos(p[2]);
            double sz = Math.sin(p[2]);
            // R = Rz * Ry * Rx
            double r00 = cz * cy;
            double r01 = cz * sy * sx - sz * cx;
            double r02 = cz * sy * cx + sz * sx;
            double r10 = sz * cy;
            double r11 = sz * sy * sx + cz * cx;
            double r12 = sz * sy * cx - cz * sx;
            double r20 = -sy;
            double r21 = cy * sx;
            double r22 = cy * cx;
            // with the scale on the columns
            r00 *= p[6];
            r10 *= p[6];
            r20 *= p[6];
            r01 *= p[7];
            r11 *= p[7];
            r21 *= p[7];
            r02 *= p[8];
            r12 *= p[8];
            r22 *= p[8];
            double tx = -p[3] / 16.0 + piv[0] - (r00 * piv[0] + r01 * piv[1] + r02 * piv[2]);
            double ty = p[4] / 16.0 + piv[1] - (r10 * piv[0] + r11 * piv[1] + r12 * piv[2]);
            double tz = p[5] / 16.0 + piv[2] - (r20 * piv[0] + r21 * piv[1] + r22 * piv[2]);
            local[0] = r00;
            local[1] = r01;
            local[2] = r02;
            local[3] = tx;
            local[4] = r10;
            local[5] = r11;
            local[6] = r12;
            local[7] = ty;
            local[8] = r20;
            local[9] = r21;
            local[10] = r22;
            local[11] = tz;
            int up = this.parent[i];
            if (up < 0) {
                System.arraycopy(local, 0, out[i], 0, 12);
            } else {
                mul(out[up], local, out[i]);
            }
        }
    }

    /** a * b (3 by 4 affine matrices) into out. */
    static void mul(double[] a, double[] b, double[] out) {
        for (int r = 0; r < 3; r++) {
            double a0 = a[r * 4];
            double a1 = a[r * 4 + 1];
            double a2 = a[r * 4 + 2];
            double a3 = a[r * 4 + 3];
            out[r * 4] = a0 * b[0] + a1 * b[4] + a2 * b[8];
            out[r * 4 + 1] = a0 * b[1] + a1 * b[5] + a2 * b[9];
            out[r * 4 + 2] = a0 * b[2] + a1 * b[6] + a2 * b[10];
            out[r * 4 + 3] = a0 * b[3] + a1 * b[7] + a2 * b[11] + a3;
        }
    }

    /** The point (x, y, z) of the model moved by bone matrix {@code m}, into out. */
    public static void apply(double[] m, double x, double y, double z, double[] out) {
        out[0] = m[0] * x + m[1] * y + m[2] * z + m[3];
        out[1] = m[4] * x + m[5] * y + m[6] * z + m[7];
        out[2] = m[8] * x + m[9] * y + m[10] * z + m[11];
    }

    /** The middle of bone {@code i}'s own cubes (baked, blocks), at rest; its pivot when it has none. */
    public double[] centre(int i) {
        if (this.lo[i] == null) {
            return this.pivot[i].clone();
        }
        return new double[] {(this.lo[i][0] + this.hi[i][0]) / 2.0, (this.lo[i][1] + this.hi[i][1]) / 2.0, (this.lo[i][2] + this.hi[i][2]) / 2.0};
    }

    /** Where the mouth is at rest (baked, blocks): the jaw's cubes' middle, a third of the way from their tip (the head toward -Z). */
    public double[] mouth() {
        int jaw = index("jaw");
        if (jaw < 0 || this.lo[jaw] == null) {
            return new double[3];
        }
        double[] lo = this.lo[jaw];
        double[] hi = this.hi[jaw];
        return new double[] {(lo[0] + hi[0]) / 2.0, hi[1], lo[2] + (hi[2] - lo[2]) / 3.0};
    }

    /** The whole model's bounds at rest (baked, blocks): {minX, minY, minZ, maxX, maxY, maxZ}. */
    public double[] bounds() {
        double[] b = {Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, -Double.MAX_VALUE, -Double.MAX_VALUE, -Double.MAX_VALUE};
        for (int i = 0; i < this.names.length; i++) {
            if (this.lo[i] == null) {
                continue;
            }
            for (int k = 0; k < 3; k++) {
                b[k] = Math.min(b[k], this.lo[i][k]);
                b[k + 3] = Math.max(b[k + 3], this.hi[i][k]);
            }
        }
        return b;
    }
}
