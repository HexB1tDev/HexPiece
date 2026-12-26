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
package com.hexhaki.piece.armor;

import com.hexhaki.piece.fleet.MiniJson;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * One Grand Fleet piece's geometry (a Bedrock 1.12 {@code .geo.json}), read into quads on the player's body parts. Pure: the game, the
 * tests and the previews read it alike.
 *
 * <p>Each cube is built as GeckoLib builds it (its faces, their corners in GeckoLib's order, the per-face texture rectangles with their
 * flips, the cube's own turn about its pivot), then carried into the frame of Minecraft's player model: model pixels, x as the model's
 * (the right arm at -5), y down from the top of the body (24 minus the Bedrock height), z as the file's (the front toward -z). The file's
 * root bones are bound to the player's parts by name, their authored pivots kept: {@code armorBody} (and its {@code yoke} and
 * {@code mantle}) to the torso, {@code armorRightArm} and {@code armorLeftArm} to the arms, {@code armorRightLeg} and
 * {@code armorRightBoot} to the right leg, {@code armorLeftLeg} and {@code armorLeftBoot} to the left. A quad's corners are stored
 * relative to its root bone's pivot, which is where the part's own pivot is in the model's rest pose. The mantle's authored rest turn
 * is not baked: {@link ClothDrape} turns it about its pivot by the pitch the pose gives.
 */
public final class ClothGeo {
    public static final int BODY = 0;
    public static final int RIGHT_ARM = 1;
    public static final int LEFT_ARM = 2;
    public static final int RIGHT_LEG = 3;
    public static final int LEFT_LEG = 4;
    /** The bone whose turn the pose drives (and everything under it). */
    public static final String MANTLE = "mantle";

    private static final Map<String, ClothGeo> CACHE = new HashMap<>();

    public final int textureWidth;
    public final int textureHeight;
    /** Per quad: the part it is on (BODY to LEFT_LEG). */
    public final int[] part;
    /** Per quad: true if it hangs from the mantle. */
    public final boolean[] mantle;
    /** Per quad: 4 corners of x, y, z (model pixels, relative to the part's pivot). */
    public final float[] pos;
    /** Per quad: 4 corners of u, v (0 to 1 across the atlas). */
    public final float[] uv;
    /** Per quad: its outward normal (model frame). */
    public final float[] normal;
    /** Per quad: +1 if its corners wind so that (c2 - c0) x (c3 - c1) is outward, -1 if the other way, 0 if it has no area. */
    public final byte[] winding;
    /** The mantle's pivot in the torso's frame (model pixels), or null if the piece has none. */
    public final float[] mantlePivot;
    /** The mantle's authored rest turn about x (degrees, + leans it back), 0 if none. */
    public final float mantleRest;
    /** Its faces as a wearer's shape cuts them, each cut made once ({@link ClothDrape}; whoever draws it is alone in doing so). */
    final Map<Integer, ClothDrape.Cut> cuts = new HashMap<>();

    private ClothGeo(int textureWidth, int textureHeight, List<float[]> quads, float[] mantlePivot, float mantleRest) {
        this.textureWidth = textureWidth;
        this.textureHeight = textureHeight;
        int n = quads.size();
        this.part = new int[n];
        this.mantle = new boolean[n];
        this.pos = new float[n * 12];
        this.uv = new float[n * 8];
        this.normal = new float[n * 3];
        this.winding = new byte[n];
        for (int q = 0; q < n; q++) {
            float[] d = quads.get(q);
            this.part[q] = (int) d[0];
            this.mantle[q] = d[1] != 0.0F;
            System.arraycopy(d, 2, this.pos, q * 12, 12);
            System.arraycopy(d, 14, this.uv, q * 8, 8);
            System.arraycopy(d, 22, this.normal, q * 3, 3);
            float[] c = new float[3];
            cross(d, 2, c);
            float dot = c[0] * d[22] + c[1] * d[23] + c[2] * d[24];
            this.winding[q] = (byte) (Math.abs(dot) < 1.0E-6F ? 0 : dot > 0 ? 1 : -1);
        }
        this.mantlePivot = mantlePivot;
        this.mantleRest = mantleRest;
    }

    public int quads() {
        return this.part.length;
    }

    /** True if any quad hangs from the mantle. */
    public boolean hasMantle() {
        return this.mantlePivot != null;
    }

    /** The lowest point (model pixels below its part's pivot) any quad of {@code part} reaches; NaN if the part has none. */
    public float lowest(int part) {
        float low = Float.NaN;
        for (int q = 0; q < this.part.length; q++) {
            if (this.part[q] != part) {
                continue;
            }
            for (int k = 0; k < 4; k++) {
                float y = this.pos[q * 12 + k * 3 + 1];
                low = Float.isNaN(low) ? y : Math.max(low, y);
            }
        }
        return low;
    }

    /** (c2 - c0) x (c3 - c1) of the quad whose corners start at {@code at} in {@code d}. */
    static void cross(float[] d, int at, float[] out) {
        float ax = d[at + 6] - d[at];
        float ay = d[at + 7] - d[at + 1];
        float az = d[at + 8] - d[at + 2];
        float bx = d[at + 9] - d[at + 3];
        float by = d[at + 10] - d[at + 4];
        float bz = d[at + 11] - d[at + 5];
        out[0] = ay * bz - az * by;
        out[1] = az * bx - ax * bz;
        out[2] = ax * by - ay * bx;
    }

    /** The geometry at {@code classpath} (an /assets/... entry), read once; null if it is missing or cannot be read. */
    public static synchronized ClothGeo load(String classpath) {
        if (CACHE.containsKey(classpath)) {
            return CACHE.get(classpath);
        }
        ClothGeo geo = null;
        try (InputStream in = ClothGeo.class.getResourceAsStream(classpath)) {
            if (in != null) {
                geo = read(new String(in.readAllBytes(), StandardCharsets.UTF_8));
            }
        } catch (java.io.IOException | RuntimeException failure) {
            geo = null;
        }
        CACHE.put(classpath, geo);
        return geo;
    }

    /** The part a root bone is bound to (-1: none). */
    public static int partOf(String root) {
        return switch (root) {
            case "armorBody" -> BODY;
            case "armorRightArm" -> RIGHT_ARM;
            case "armorLeftArm" -> LEFT_ARM;
            case "armorRightLeg", "armorRightBoot" -> RIGHT_LEG;
            case "armorLeftLeg", "armorLeftBoot" -> LEFT_LEG;
            default -> -1;
        };
    }

    /** The geometry from a {@code .geo.json}'s text. */
    @SuppressWarnings("unchecked")
    public static ClothGeo read(String text) {
        Map<String, Object> root = (Map<String, Object>) MiniJson.parse(text);
        Map<String, Object> geometry = (Map<String, Object>) ((List<Object>) root.get("minecraft:geometry")).get(0);
        Map<String, Object> description = (Map<String, Object>) geometry.get("description");
        int width = number(description.get("texture_width"), 64);
        int height = number(description.get("texture_height"), 64);
        List<Object> bones = (List<Object>) geometry.get("bones");
        Map<String, Map<String, Object>> byName = new HashMap<>();
        for (Object o : bones) {
            Map<String, Object> bone = (Map<String, Object>) o;
            byName.put((String) bone.get("name"), bone);
        }
        List<float[]> quads = new ArrayList<>();
        float[] mantlePivot = null;
        float mantleRest = 0.0F;
        for (Object o : bones) {
            Map<String, Object> bone = (Map<String, Object>) o;
            String name = (String) bone.get("name");
            // the root it hangs from, whether the mantle is on the way, and the authored turns to bake (every bone's but the mantle's)
            List<Map<String, Object>> chain = new ArrayList<>();
            boolean underMantle = false;
            Map<String, Object> at = bone;
            int guard = 0;
            while (at != null && guard++ < 64) {
                chain.add(at);
                if (MANTLE.equals(at.get("name"))) {
                    underMantle = true;
                }
                Object parent = at.get("parent");
                at = parent == null ? null : byName.get((String) parent);
            }
            Map<String, Object> rootBone = chain.get(chain.size() - 1);
            int part = partOf((String) rootBone.get("name"));
            if (part < 0) {
                continue;
            }
            double[] rootPivot = vec(rootBone.get("pivot"));
            if (MANTLE.equals(name)) {
                double[] p = vec(bone.get("pivot"));
                mantlePivot = new float[] {(float) (p[0] - rootPivot[0]), (float) ((24.0 - p[1]) - (24.0 - rootPivot[1])),
                    (float) (p[2] - rootPivot[2])};
                mantleRest = (float) vec(bone.get("rotation"))[0];
            }
            Object cubes = bone.get("cubes");
            if (!(cubes instanceof List<?> list)) {
                continue;
            }
            for (Object c : list) {
                for (double[] quad : cube((Map<String, Object>) c, bone, width, height)) {
                    // the authored turns of the bones above it (the mantle's excepted), innermost first, in GeckoLib's frame
                    for (Map<String, Object> b : chain) {
                        if (!MANTLE.equals(b.get("name"))) {
                            double[] r = vec(b.get("rotation"));
                            if (r[0] != 0.0 || r[1] != 0.0 || r[2] != 0.0) {
                                double[] p = vec(b.get("pivot"));
                                turn(quad, new double[] {-p[0], p[1], p[2]}, new double[] {Math.toRadians(-r[0]), Math.toRadians(-r[1]),
                                    Math.toRadians(r[2])});
                            }
                        }
                    }
                    float[] out = new float[25];
                    out[0] = part;
                    out[1] = underMantle ? 1.0F : 0.0F;
                    // GeckoLib's frame (x mirrored, y up) into the model's (x as the model's, y down from the top of the body)
                    for (int k = 0; k < 4; k++) {
                        out[2 + k * 3] = (float) (-quad[k * 3] - rootPivot[0]);
                        out[3 + k * 3] = (float) ((24.0 - quad[k * 3 + 1]) - (24.0 - rootPivot[1]));
                        out[4 + k * 3] = (float) (quad[k * 3 + 2] - rootPivot[2]);
                        out[14 + k * 2] = (float) quad[12 + k * 2];
                        out[15 + k * 2] = (float) quad[13 + k * 2];
                    }
                    out[22] = (float) -quad[20];
                    out[23] = (float) -quad[21];
                    out[24] = (float) quad[22];
                    quads.add(out);
                }
            }
        }
        return new ClothGeo(width, height, quads, mantlePivot, mantleRest);
    }

    /**
     * One cube's faces in GeckoLib's frame (pixels): each {x,y,z x4, u,v x4, nx,ny,nz}. The corners and texture corners are GeckoLib's
     * (BakedModelFactory: the vertex set, verticesForQuad, GeoQuad.build), the cube's own turn applied about its pivot.
     */
    @SuppressWarnings("unchecked")
    static List<double[]> cube(Map<String, Object> cube, Map<String, Object> bone, int width, int height) {
        double[] size = vec(cube.get("size"));
        double[] origin = vec(cube.get("origin"));
        double inflate = cube.get("inflate") instanceof Number n ? n.doubleValue() : bone.get("inflate") instanceof Number b ? b.doubleValue()
            : 0.0;
        boolean mirror = Boolean.TRUE.equals(cube.get("mirror"));
        double x0 = -(origin[0] + size[0]) - inflate;
        double y0 = origin[1] - inflate;
        double z0 = origin[2] - inflate;
        double x1 = -(origin[0] + size[0]) + size[0] + inflate;
        double y1 = origin[1] + size[1] + inflate;
        double z1 = origin[2] + size[2] + inflate;
        // GeckoLib's VertexSet, by its names
        double[] bottomLeftBack = {x0, y0, z0};
        double[] bottomRightBack = {x0, y0, z1};
        double[] topLeftBack = {x0, y1, z0};
        double[] topRightBack = {x0, y1, z1};
        double[] topLeftFront = {x1, y1, z0};
        double[] topRightFront = {x1, y1, z1};
        double[] bottomLeftFront = {x1, y0, z0};
        double[] bottomRightFront = {x1, y0, z1};
        double[][] west = {topRightBack, topLeftBack, bottomLeftBack, bottomRightBack};
        double[][] east = {topLeftFront, topRightFront, bottomRightFront, bottomLeftFront};
        double[][] north = {topLeftBack, topLeftFront, bottomLeftFront, bottomLeftBack};
        double[][] south = {topRightFront, topRightBack, bottomRightBack, bottomRightFront};
        double[][] up = {topRightBack, topRightFront, topLeftFront, topLeftBack};
        double[][] down = {bottomLeftBack, bottomLeftFront, bottomRightFront, bottomRightBack};
        String[] names = {"west", "east", "north", "south", "up", "down"};
        double[][][] corners = {mirror ? east : west, mirror ? west : east, north, south, mirror ? down : up, mirror ? up : down};
        double[][] normals = {{-1, 0, 0}, {1, 0, 0}, {0, 0, -1}, {0, 0, 1}, {0, 1, 0}, {0, -1, 0}};
        List<double[]> out = new ArrayList<>();
        Object uvField = cube.get("uv");
        for (int f = 0; f < 6; f++) {
            double u;
            double v;
            double us;
            double vs;
            String rotation = null;
            if (uvField instanceof Map<?, ?> faces) {
                Object face = faces.get(names[f]);
                if (!(face instanceof Map<?, ?> fm)) {
                    continue;
                }
                double[] fuv = vec2(fm.get("uv"));
                double[] fsize = vec2(fm.get("uv_size"));
                u = fuv[0];
                v = fuv[1];
                us = fsize[0];
                vs = fsize[1];
                rotation = fm.get("uv_rotation") instanceof Number r ? String.valueOf(r.intValue()) : null;
            } else if (uvField instanceof List<?>) {
                // box UV (the classic skin layout), as GeckoLib lays it
                double[] box = vec2(uvField);
                double sx = Math.floor(size[0]);
                double sy = Math.floor(size[1]);
                double sz = Math.floor(size[2]);
                double[][] layout = {{box[0] + sz + sx, box[1] + sz, sz, sy}, {box[0], box[1] + sz, sz, sy}, {box[0] + sz, box[1] + sz, sx, sy},
                    {box[0] + sz + sx + sz, box[1] + sz, sx, sy}, {box[0] + sz, box[1], sx, sz}, {box[0] + sz + sx, box[1] + sz, sx, -sz}};
                u = layout[f][0];
                v = layout[f][1];
                us = layout[f][2];
                vs = layout[f][3];
                corners[4] = up;
                corners[5] = down;
            } else {
                continue;
            }
            double uA = (u + us) / width;
            double vB = (v + vs) / height;
            double uB = u / width;
            double vA = v / height;
            double nx = normals[f][0];
            if (!mirror) {
                double t = uA;
                uA = uB;
                uB = t;
            } else {
                nx = -nx;
            }
            // uA, vA: the first corner's; uB, vB: the opposite corner's (GeoQuad.build after its swap)
            double[] uvs = switch (rotation == null ? "0" : rotation) {
                case "90" -> new double[] {uB, vA, uB, vB, uA, vB, uA, vA};
                case "180" -> new double[] {uB, vB, uA, vB, uA, vA, uB, vA};
                case "270" -> new double[] {uA, vB, uA, vA, uB, vA, uB, vB};
                default -> new double[] {uA, vA, uB, vA, uB, vB, uA, vB};
            };
            double[] quad = new double[23];
            for (int k = 0; k < 4; k++) {
                quad[k * 3] = corners[f][k][0];
                quad[k * 3 + 1] = corners[f][k][1];
                quad[k * 3 + 2] = corners[f][k][2];
                quad[12 + k * 2] = uvs[k * 2];
                quad[13 + k * 2] = uvs[k * 2 + 1];
            }
            quad[20] = nx;
            quad[21] = normals[f][1];
            quad[22] = normals[f][2];
            double[] r = vec(cube.get("rotation"));
            if (r[0] != 0.0 || r[1] != 0.0 || r[2] != 0.0) {
                double[] p = vec(cube.get("pivot"));
                turn(quad, new double[] {-p[0], p[1], p[2]}, new double[] {Math.toRadians(-r[0]), Math.toRadians(-r[1]), Math.toRadians(r[2])});
            }
            out.add(quad);
        }
        return out;
    }

    /** Turns a quad's corners about {@code pivot} and its normal by Z, then Y, then X (JOML's rotationZYX: Rz Ry Rx). */
    static void turn(double[] quad, double[] pivot, double[] angles) {
        double[][] m = zyx(angles[0], angles[1], angles[2]);
        for (int k = 0; k < 4; k++) {
            double x = quad[k * 3] - pivot[0];
            double y = quad[k * 3 + 1] - pivot[1];
            double z = quad[k * 3 + 2] - pivot[2];
            quad[k * 3] = m[0][0] * x + m[0][1] * y + m[0][2] * z + pivot[0];
            quad[k * 3 + 1] = m[1][0] * x + m[1][1] * y + m[1][2] * z + pivot[1];
            quad[k * 3 + 2] = m[2][0] * x + m[2][1] * y + m[2][2] * z + pivot[2];
        }
        double x = quad[20];
        double y = quad[21];
        double z = quad[22];
        quad[20] = m[0][0] * x + m[0][1] * y + m[0][2] * z;
        quad[21] = m[1][0] * x + m[1][1] * y + m[1][2] * z;
        quad[22] = m[2][0] * x + m[2][1] * y + m[2][2] * z;
    }

    /** Rz(z) Ry(y) Rx(x). */
    static double[][] zyx(double x, double y, double z) {
        double cx = Math.cos(x);
        double sx = Math.sin(x);
        double cy = Math.cos(y);
        double sy = Math.sin(y);
        double cz = Math.cos(z);
        double sz = Math.sin(z);
        return new double[][] {
            {cz * cy, cz * sy * sx - sz * cx, cz * sy * cx + sz * sx},
            {sz * cy, sz * sy * sx + cz * cx, sz * sy * cx - cz * sx},
            {-sy, cy * sx, cy * cx}};
    }

    static int number(Object o, int fallback) {
        return o instanceof Number n ? n.intValue() : fallback;
    }

    static double[] vec(Object o) {
        if (!(o instanceof List<?> l) || l.size() < 3) {
            return new double[3];
        }
        return new double[] {((Number) l.get(0)).doubleValue(), ((Number) l.get(1)).doubleValue(), ((Number) l.get(2)).doubleValue()};
    }

    static double[] vec2(Object o) {
        if (!(o instanceof List<?> l) || l.size() < 2) {
            return new double[2];
        }
        return new double[] {((Number) l.get(0)).doubleValue(), ((Number) l.get(1)).doubleValue()};
    }
}
