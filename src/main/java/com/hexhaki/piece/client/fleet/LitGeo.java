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
package com.hexhaki.piece.client.fleet;

import com.hexhaki.piece.client.fx.Shaders;
import com.hexhaki.piece.fleet.FaceCull;
import com.hexhaki.piece.fleet.LightCover;
import com.hexhaki.piece.fleet.SailBacks;
import com.hexhaki.piece.fleet.SailPaint;
import com.hexhaki.piece.fleet.ShipLight;
import com.hexhaki.piece.fleet.ShipPose;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.cache.object.GeoCube;
import software.bernie.geckolib.cache.object.GeoQuad;
import software.bernie.geckolib.cache.object.GeoVertex;
import software.bernie.geckolib.core.animatable.GeoAnimatable;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoObjectRenderer;

/**
 * GeckoLib's object renderer for the ships, their furniture and their carvings, with two things of its own.
 *
 * <p>Only what can be seen is laid down ({@link #renderCubesOfBone}, fleet/FaceCull): a bone or a cube past the picture's edges is
 * passed over whole, and of a cube closed and solid on all six sides (its texture has no hole there: client/fleet/SolidPixels) only the
 * faces turned to the viewer, the others lying behind them. Each cube's corners are kept with its own turn already in them
 * ({@link Cube}), so a frame turns only bones. A shader pack's shadow pass, seen from the sun, and a menu's flat view draw everything.
 *
 * <p>Each vertex is given her lights' block light (fleet/ShipLight, read just off its face, in her frame) over the light at her origin
 * Minecraft gives the whole ship. A face Minecraft's own shader would light only at its corners is cut into squares about a block wide
 * where her light reaches it (a long deck plank lit in its middle, not only at its ends), its texture and corners laid over them as
 * GeckoLib lays the whole face. The squares are drawn in as few stretches as show the light (fleet/LightCover), and a face's cut is kept
 * ({@link Lit}) while her lights, the light about her and the face's place in her frame stay as they were. Where no light of hers
 * reaches, a face is drawn whole, exactly as GeckoLib draws it.
 *
 * <p>On a flagship the back face of each banner sail (fleet/SailBacks) is kept aside as it is drawn, lit as any face, and put down
 * after her model in its leather ({@link #putBacks}): the leather is its own texture, and a second buffer is only asked for once hers
 * is done.
 */
class LitGeo<T extends GeoAnimatable> extends GeoObjectRenderer<T> {
    /** A lit face's squares: about this wide (blocks), at most this many along a side. */
    static final double STEP = 1.0;
    static final int MOST = 48;

    /** How far about a face her light is looked for before it is cut (blocks): its cube's other faces cut alike, no seam between them. */
    static final double AROUND = 2.0;

    /** A face as it is laid down: its corners, texture and normal in its bone's frame, its cube's own turn in them. */
    static final class Face {
        final float[] at = new float[12];
        final float[] uv = new float[8];
        final Vector3f normal;
        /** Whether it is turned as a sail's back is, and the flag tile it lies in among {@code tiles} (-1 none). */
        final boolean aft;
        List<int[]> tiles;
        int tile;
        /** Its plane, out of its cube: {@code ox x + oy y + oz z = od} (closed cubes only). */
        double ox;
        double oy;
        double oz;
        double od;

        Face(Vector3f normal, boolean aft) {
            this.normal = normal;
            this.aft = aft;
        }
    }

    /** A cube as it is laid down, in a ball about its middle; {@code odd}: left to GeckoLib (a sheet with no thickness). */
    static final class Cube {
        GeoCube odd;
        Face[] faces;
        /** Six solid sides with room between them: a face turned away has another before it. */
        boolean closed;
        double x;
        double y;
        double z;
        double radius;
        /** The tile its faces were last looked for in ({@link LitGeo#cloth}), and whether one of them is of it. */
        int[] tile;
        boolean cloth;
    }

    /** A bone's cubes, in a ball about them all. */
    static final class Cubes {
        Cube[] all;
        double x;
        double y;
        double z;
        double radius;
    }

    private ShipLight field;
    /** Her hull's bone in her frame (live: posed as her model is, just before its first cube), and whether it is undone yet ({@link #settle}). */
    private double[] hull;
    private boolean toHull;
    /** Whether only what is seen is drawn now, the projection and view it is judged by, and the judge. */
    private boolean culls;
    private final float[] picture = new float[16];
    private final FaceCull cull = new FaceCull();
    /** The texture whose holes are looked for when a model's cubes are first met (null: none known, no cube counts as closed). */
    private SolidPixels solid;
    /** Every bone met, its cubes as laid down (a reload of the resources makes new bones: the old are let go past {@link #MOST_BONES}). */
    private final Map<GeoBone, Cubes> bones = new IdentityHashMap<>();
    private final Map<GeoQuad, Face> odd = new IdentityHashMap<>();
    static final int MOST_BONES = 8_192;
    /** Scratch (the render thread alone draws): the pose now and into her frame, a point, the corners as drawn and in her frame. */
    private final float[] mat = new float[16];
    private final float[] shipMat = new float[16];
    private final float[] toShipMat = new float[16];
    private final Vector3f point = new Vector3f();
    private final float[] cam = new float[12];
    private final double[] at = new double[12];
    private final double[] p = new double[3];
    private int[] lights = new int[64];
    private int[] stretches = new int[256];

    /**
     * A face as last cut: where it was (her frame), the light about her it was cut over ({@code block}: Minecraft's block light at
     * her origin), drawn whole (her light far from it), or its stretches (i0, j0, i1, j1 and the four corners' lights, each) on its
     * {@code ns} by {@code nt} squares.
     */
    static final class Lit {
        final double[] at = new double[12];
        int block;
        boolean whole;
        int ns;
        int nt;
        int count;
        int[] data;
    }

    /** How far (blocks) a face's corner may have moved in her frame and keep its cut (a float's wobble, not a sail's swing). */
    static final double SAME = 1e-3;
    /** The places of one face kept (one model's furniture set about her in several places), and the faces kept a field. */
    static final int PLACES = 8;
    static final int MOST_FACES = 60_000;
    /** Each field's cut faces (a field is her lights as laid, immutable: new lights, a new field; an old one goes with its cuts). */
    private final Map<ShipLight, IdentityHashMap<Face, Lit[]>> cuts = new WeakHashMap<>();
    private IdentityHashMap<Face, Lit[]> faces;

    LitGeo(GeoModel<T> model) {
        super(model);
    }

    /**
     * Her lights for what is drawn next ({@code shipPose}: her frame's matrix now, as the pose stack holds it), or none (null). With a
     * frame she is drawn in the world, only what is seen of her; with none (null) in a menu, whole.
     *
     * <p>{@code hull}: her hull's bone (fleet/ShipPose.HULL), read as the first cube is laid down. Her lights hang on her hull and rock
     * with it, so a face's place is taken in the hull's own frame: a plank stays where it is however she rocks and keeps its cut. (In
     * the frame outside that bone every plank near a lantern moved at every frame and was cut anew at every one.)
     */
    void light(ShipLight field, Matrix4f shipPose, double[] hull) {
        this.field = field;
        this.hull = hull;
        this.toHull = false;
        if (field != null) {
            new Matrix4f(shipPose).invert().get(this.toShipMat);
        }
        this.faces = field == null ? null : this.cuts.computeIfAbsent(field, k -> new IdentityHashMap<>());
        if (this.faces != null && this.faces.size() > MOST_FACES) {
            this.faces.clear(); // (never grows without end: a model swinging through many places)
        }
        this.culls = shipPose != null && !Shaders.shadowPass();
        if (this.culls) {
            new Matrix4f(RenderSystem.getProjectionMatrix()).mul(RenderSystem.getModelViewMatrix()).get(this.picture);
        }
    }

    /** The colour and the strength what is drawn next is laid down with, times its own (null: as it is). */
    private float[] tint;

    void tint(float... rgba) {
        this.tint = rgba.length == 0 ? null : rgba;
    }

    /** The bones drawn next, by name; null: all of them. */
    private java.util.Set<String> only;

    void only(java.util.Set<String> bones) {
        this.only = bones;
    }

    /** The pack's own texture of what is drawn next ("textures/entity/ship/x.png" of hexpiece): where it has holes. */
    void solid(ResourceLocation texture) {
        this.solid = SolidPixels.of(texture);
    }

    @Override
    public void renderCubesOfBone(PoseStack pose, GeoBone bone, VertexConsumer buffer, int packedLight, int packedOverlay, float red, float green,
                                  float blue, float alpha) {
        if (bone.isHidden() || this.only != null && !this.only.contains(bone.getName())) {
            return;
        }
        if (this.tint != null) {
            red *= this.tint[0];
            green *= this.tint[1];
            blue *= this.tint[2];
            alpha *= this.tint[3];
        }
        this.sail = this.sails == null ? null : this.sails.cells().get(bone.getName());
        Cubes cubes = this.bones.get(bone);
        if (cubes == null) {
            if (this.bones.size() > MOST_BONES) {
                this.bones.clear();
                this.odd.clear();
            }
            cubes = laid(bone, this.solid);
            this.bones.put(bone, cubes);
        }
        if (cubes.all.length == 0) {
            return;
        }
        this.settle();
        PoseStack.Pose now = pose.m_85850_();
        this.pose(now.m_252922_());
        boolean eye = false;
        if (this.culls) {
            this.cull.set(this.picture, this.mat);
            if (this.cull.hides(cubes.x, cubes.y, cubes.z, cubes.radius)) {
                return;
            }
            eye = this.cull.hasEye();
        }
        for (Cube cube : cubes.all) {
            if (this.culls && this.cull.hides(cube.x, cube.y, cube.z, cube.radius)) {
                continue;
            }
            this.edges = this.sail != null && this.cloth(cube);
            if (cube.odd != null) {
                pose.m_85836_();
                this.renderCube(pose, cube.odd, buffer, packedLight, packedOverlay, red, green, blue, alpha);
                pose.m_85849_();
                this.pose(now.m_252922_());
                continue;
            }
            boolean some = eye && cube.closed;
            double most = 0.0;
            if (some) {
                most = -Double.MAX_VALUE;
                for (Face face : cube.faces) {
                    most = Math.max(most, this.cull.ahead(face.ox, face.oy, face.oz, face.od));
                }
            }
            for (Face face : cube.faces) {
                if (some && !FaceCull.sees(this.cull.ahead(face.ox, face.oy, face.oz, face.od), most)) {
                    continue;
                }
                Vector3f n = now.m_252943_().transform(this.point.set(face.normal.x, face.normal.y, face.normal.z));
                this.face(face, n.x, n.y, n.z, buffer, packedLight, packedOverlay, red, green, blue, alpha);
            }
        }
    }

    /** The way back into her hull's own frame, from her frame and her hull's bone as posed for this drawing (once a drawing). */
    private void settle() {
        if (this.toHull) {
            return;
        }
        this.toHull = true;
        if (this.field != null) {
            ShipPose.still(this.hull, this.toShipMat);
        }
    }

    /** The pose the faces to come are drawn in, and the same into her frame if she has lights. */
    private void pose(Matrix4f pose) {
        pose.get(this.mat);
        if (this.field != null) {
            for (int c = 0; c < 4; c++) {
                for (int r = 0; r < 4; r++) {
                    this.shipMat[c * 4 + r] = this.toShipMat[r] * this.mat[c * 4] + this.toShipMat[4 + r] * this.mat[c * 4 + 1]
                        + this.toShipMat[8 + r] * this.mat[c * 4 + 2] + this.toShipMat[12 + r] * this.mat[c * 4 + 3];
                }
            }
        }
    }

    /** {@code bone}'s cubes with their own turns in their corners. */
    static Cubes laid(GeoBone bone, SolidPixels solid) {
        List<GeoCube> cubes = bone.getCubes();
        Cubes out = new Cubes();
        out.all = new Cube[cubes.size()];
        double[] box = none();
        for (int k = 0; k < out.all.length; k++) {
            Cube cube = laid(cubes.get(k), solid);
            out.all[k] = cube;
            widen(box, cube.x - cube.radius, cube.y - cube.radius, cube.z - cube.radius);
            widen(box, cube.x + cube.radius, cube.y + cube.radius, cube.z + cube.radius);
        }
        out.x = (box[0] + box[3]) / 2.0;
        out.y = (box[1] + box[4]) / 2.0;
        out.z = (box[2] + box[5]) / 2.0;
        for (Cube cube : out.all) {
            out.radius = Math.max(out.radius, cube.radius
                + Math.sqrt(square(cube.x - out.x) + square(cube.y - out.y) + square(cube.z - out.z)));
        }
        return out;
    }

    /** GeckoLib's own turn of a cube: about its pivot, by z, then y, then x (RenderUtils.rotateMatrixAroundCube). */
    static Cube laid(GeoCube cube, SolidPixels solid) {
        Cube out = new Cube();
        Vec3 turn = cube.rotation();
        double cx = Math.cos(turn.f_82479_);
        double sx = Math.sin(turn.f_82479_);
        double cy = Math.cos(turn.f_82480_);
        double sy = Math.sin(turn.f_82480_);
        double cz = Math.cos(turn.f_82481_);
        double sz = Math.sin(turn.f_82481_);
        double[] r = {cz * cy, cz * sy * sx - sz * cx, cz * sy * cx + sz * sx, sz * cy, sz * sy * sx + cz * cx, sz * sy * cx - cz * sx,
            -sy, cy * sx, cy * cx};
        double px = cube.pivot().f_82479_ / 16.0;
        double py = cube.pivot().f_82480_ / 16.0;
        double pz = cube.pivot().f_82481_ / 16.0;
        GeoQuad[] quads = cube.quads();
        List<Face> faces = new ArrayList<>(6);
        double[] box = none();
        boolean plain = true;
        int sides = 0;
        boolean closed = solid != null;
        for (GeoQuad quad : quads) {
            if (quad == null) {
                continue;
            }
            GeoVertex[] v = quad.vertices();
            plain &= v.length == 4;
            for (GeoVertex vertex : v) {
                Vector3f p = vertex.position();
                double x = p.x - px;
                double y = p.y - py;
                double z = p.z - pz;
                widen(box, px + r[0] * x + r[1] * y + r[2] * z, py + r[3] * x + r[4] * y + r[5] * z, pz + r[6] * x + r[7] * y + r[8] * z);
            }
            if (v.length != 4) {
                continue;
            }
            Vector3f n = quad.normal();
            Face face = new Face(new Vector3f((float) (r[0] * n.x + r[1] * n.y + r[2] * n.z), (float) (r[3] * n.x + r[4] * n.y + r[5] * n.z),
                (float) (r[6] * n.x + r[7] * n.y + r[8] * n.z)), quad.direction() != null && quad.direction().m_122431_() == SailBacks.BACK_Z);
            for (int c = 0; c < 4; c++) {
                Vector3f p = v[c].position();
                double x = p.x - px;
                double y = p.y - py;
                double z = p.z - pz;
                face.at[c * 3] = (float) (px + r[0] * x + r[1] * y + r[2] * z);
                face.at[c * 3 + 1] = (float) (py + r[3] * x + r[4] * y + r[5] * z);
                face.at[c * 3 + 2] = (float) (pz + r[6] * x + r[7] * y + r[8] * z);
                face.uv[c * 2] = v[c].texU();
                face.uv[c * 2 + 1] = v[c].texV();
            }
            faces.add(face);
            sides |= quad.direction() == null ? 0 : 1 << quad.direction().ordinal();
            closed = closed && solid.whole(face.uv);
        }
        out.x = (box[0] + box[3]) / 2.0;
        out.y = (box[1] + box[4]) / 2.0;
        out.z = (box[2] + box[5]) / 2.0;
        out.radius = quads.length == 0 || box[0] > box[3] ? 0.0
            : Math.sqrt(square(box[3] - box[0]) + square(box[4] - box[1]) + square(box[5] - box[2])) / 2.0;
        Vec3 size = cube.size();
        if (!plain || size.f_82479_ == 0.0 || size.f_82480_ == 0.0 || size.f_82481_ == 0.0) {
            out.odd = cube; // GeckoLib turns a sheet's normal as it sees fit
            return out;
        }
        out.faces = faces.toArray(new Face[0]);
        out.closed = closed && faces.size() == 6 && sides == 63;
        if (out.closed) {
            double mx = 0.0;
            double my = 0.0;
            double mz = 0.0;
            for (Face face : out.faces) {
                for (int c = 0; c < 4; c++) {
                    mx += face.at[c * 3] / 24.0;
                    my += face.at[c * 3 + 1] / 24.0;
                    mz += face.at[c * 3 + 2] / 24.0;
                }
            }
            for (Face face : out.faces) {
                out.closed &= plane(face, mx, my, mz);
            }
        }
        return out;
    }

    /** {@code face}'s plane turned out of its cube, whose middle is (mx, my, mz); false if the cube has no room behind it. */
    private static boolean plane(Face face, double mx, double my, double mz) {
        float[] a = face.at;
        double ux = a[3] - a[0];
        double uy = a[4] - a[1];
        double uz = a[5] - a[2];
        double vx = a[9] - a[0];
        double vy = a[10] - a[1];
        double vz = a[11] - a[2];
        double nx = uy * vz - uz * vy;
        double ny = uz * vx - ux * vz;
        double nz = ux * vy - uy * vx;
        double len = Math.sqrt(nx * nx + ny * ny + nz * nz);
        if (!(len > 1.0E-9)) {
            return false;
        }
        double deep = (nx * (a[0] - mx) + ny * (a[1] - my) + nz * (a[2] - mz)) / len;
        double out = deep < 0.0 ? -1.0 / len : 1.0 / len;
        face.ox = nx * out;
        face.oy = ny * out;
        face.oz = nz * out;
        face.od = face.ox * a[0] + face.oy * a[1] + face.oz * a[2];
        return Math.abs(deep) > 1.0E-4;
    }

    private static double[] none() {
        return new double[] {Double.MAX_VALUE, Double.MAX_VALUE, Double.MAX_VALUE, -Double.MAX_VALUE, -Double.MAX_VALUE, -Double.MAX_VALUE};
    }

    private static void widen(double[] box, double x, double y, double z) {
        box[0] = Math.min(box[0], x);
        box[1] = Math.min(box[1], y);
        box[2] = Math.min(box[2], z);
        box[3] = Math.max(box[3], x);
        box[4] = Math.max(box[4], y);
        box[5] = Math.max(box[5], z);
    }

    private static double square(double a) {
        return a * a;
    }

    /**
     * Faces kept aside while her model is drawn, for they are of another texture than hers, and put down after it: a vertex is its
     * position, its colour, its u and v in that texture, its overlay and light (their bits) and its normal.
     */
    static final class Kept {
        static final int FLOATS = 14;
        private float[] all = new float[FLOATS * 256];
        private int count;

        void clear() {
            this.count = 0;
        }

        void add(float x, float y, float z, float red, float green, float blue, float alpha, float u, float v, int overlay, int light, float nx,
                 float ny, float nz) {
            int o = this.count * FLOATS;
            if (o + FLOATS > this.all.length) {
                this.all = java.util.Arrays.copyOf(this.all, this.all.length * 2);
            }
            float[] f = this.all;
            f[o] = x;
            f[o + 1] = y;
            f[o + 2] = z;
            f[o + 3] = red;
            f[o + 4] = green;
            f[o + 5] = blue;
            f[o + 6] = alpha;
            f[o + 7] = u;
            f[o + 8] = v;
            f[o + 9] = Float.intBitsToFloat(overlay);
            f[o + 10] = Float.intBitsToFloat(light);
            f[o + 11] = nx;
            f[o + 12] = ny;
            f[o + 13] = nz;
            this.count++;
        }

        /** All of them put down in {@code texture}; none kept after. */
        void put(MultiBufferSource buffers, ResourceLocation texture) {
            int n = this.count;
            this.count = 0;
            if (n == 0) {
                return;
            }
            VertexConsumer out = buffers.m_6299_(RenderType.m_110458_(texture));
            float[] f = this.all;
            for (int i = 0; i < n; i++) {
                int o = i * FLOATS;
                out.m_5954_(f[o], f[o + 1], f[o + 2], f[o + 3], f[o + 4], f[o + 5], f[o + 6], f[o + 7], f[o + 8], Float.floatToRawIntBits(f[o + 9]),
                    Float.floatToRawIntBits(f[o + 10]), f[o + 11], f[o + 12], f[o + 13]);
            }
        }
    }

    /** The flag tiles of the ship drawn now (fleet/SailBacks) and her atlas's size, or none (null): no face is backed. */
    private List<int[]> backTiles;
    private float atlasW;
    private float atlasH;
    /** The flag tile of the face being drawn if it is a backed one, else -1. */
    private int backTile = -1;
    /** The backed faces, put down in leather after her model ({@link #putBacks}). */
    private final Kept backs = new Kept();
    /** Her sails with a colour of their own (fleet/SailPaint; null: none), their faces kept, put down in their sheet ({@link #putSails}). */
    private ShipTextures.Sails sails;
    private final Kept sewn = new Kept();
    /** The cell and tile of the bone being drawn if it is such a sail (null: not), and whether its cube is of its cloth. */
    private int[] sail;
    private boolean edges;
    /** What the face being drawn is of such a sail: nothing, its cloth, or that cloth's edge. */
    private int part;
    static final int CLOTH = 1;
    static final int EDGE = 2;

    /** The backs of {@code tiles} (her flag tiles; null: none) drawn in leather in what is drawn next; her atlas {@code w} x {@code h}. */
    void backs(List<int[]> tiles, int w, int h) {
        this.backTiles = tiles == null || tiles.isEmpty() ? null : tiles;
        this.atlasW = w;
        this.atlasH = h;
        this.backs.clear();
        this.backTile = -1;
    }

    /** Her sails that have a colour of their own, in what is drawn next (null: none). */
    void sails(ShipTextures.Sails sails) {
        this.sails = sails;
        this.sail = null;
        this.edges = false;
        this.part = 0;
        this.sewn.clear();
    }

    /** Whether {@code face}'s middle lies in the tile of the sail being drawn. */
    private boolean ofSail(Face face) {
        float u = 0.0F;
        float v = 0.0F;
        for (int c = 0; c < 4; c++) {
            u += face.uv[c * 2] / 4.0F;
            v += face.uv[c * 2 + 1] / 4.0F;
        }
        float x = u * this.sails.atlasW();
        float y = v * this.sails.atlasH();
        return x >= this.sail[1] && x <= this.sail[3] && y >= this.sail[2] && y <= this.sail[4];
    }

    /** Whether {@code cube} is of the cloth of the sail being drawn (a rope or a spar is not). */
    private boolean cloth(Cube cube) {
        if (cube.odd != null) {
            return false;
        }
        if (cube.tile != this.sail) {
            cube.tile = this.sail;
            cube.cloth = false;
            for (Face face : cube.faces) {
                cube.cloth |= this.ofSail(face);
            }
        }
        return cube.cloth;
    }

    /** The flag tile {@code face} lies in if it is a sail's backed face (its back side, its middle in a flag tile), else -1. */
    int backTile(Face face) {
        if (this.backTiles == null || !face.aft) {
            return -1;
        }
        if (face.tiles != this.backTiles) {
            float u = 0.0F;
            float w = 0.0F;
            for (int c = 0; c < 4; c++) {
                u += face.uv[c * 2];
                w += face.uv[c * 2 + 1];
            }
            face.tile = SailBacks.tile(this.backTiles, u / 4 * this.atlasW, w / 4 * this.atlasH);
            face.tiles = this.backTiles;
        }
        return face.tile;
    }

    /**
     * One vertex: into {@code buffer}, or kept for the leather if the face being drawn is backed (its uv laid across the leather), or for
     * the sheet of her coloured sails if it is of one of them.
     */
    void put(VertexConsumer buffer, float x, float y, float z, float red, float green, float blue, float alpha, float u, float v,
             int overlay, int light, float nx, float ny, float nz) {
        if (this.backTile >= 0) {
            int[] tile = this.backTiles.get(this.backTile);
            this.backs.add(x, y, z, red, green, blue, alpha, SailBacks.across(u * this.atlasW, tile[0], tile[2]),
                SailBacks.across(v * this.atlasH, tile[1], tile[3]), overlay, light, nx, ny, nz);
        } else if (this.part == CLOTH) {
            int[] at = this.sail;
            this.sewn.add(x, y, z, red, green, blue, alpha,
                SailPaint.u(at[0], this.sails.count(), SailBacks.across(u * this.sails.atlasW(), at[1], at[3])),
                SailPaint.v(SailBacks.across(v * this.sails.atlasH(), at[2], at[4])), overlay, light, nx, ny, nz);
        } else if (this.part == EDGE) {
            this.sewn.add(x, y, z, red, green, blue, alpha, SailPaint.u(this.sail[0], this.sails.count(), 0.5), SailPaint.edge(), overlay, light,
                nx, ny, nz);
        } else {
            buffer.m_5954_(x, y, z, red, green, blue, alpha, u, v, overlay, light, nx, ny, nz);
        }
    }

    /** The backed faces kept while her model was drawn, put down in {@code leather}; none kept after. */
    void putBacks(MultiBufferSource buffers, ResourceLocation leather) {
        this.backTiles = null;
        this.backTile = -1;
        this.backs.put(buffers, leather);
    }

    /** Her coloured sails' faces kept while her model was drawn, put down in their sheet; none kept after. */
    void putSails(MultiBufferSource buffers) {
        if (this.sails != null) {
            this.sewn.put(buffers, this.sails.sheet());
        }
        this.sails(null);
    }

    /** A cube left to GeckoLib: its face as GeckoLib has turned it. */
    @Override
    public void createVerticesOfQuad(GeoQuad quad, Matrix4f pose, Vector3f normal, VertexConsumer buffer, int packedLight, int packedOverlay,
                                     float red, float green, float blue, float alpha) {
        GeoVertex[] v = quad.vertices();
        if (v.length != 4) {
            this.backTile = -1;
            this.part = 0;
            for (GeoVertex vertex : v) {
                Vector3f q = pose.transformPosition(this.load(vertex.position()));
                this.put(buffer, q.x, q.y, q.z, red, green, blue, alpha, vertex.texU(), vertex.texV(), packedOverlay, packedLight, normal.x, normal.y,
                    normal.z);
            }
            return;
        }
        Face face = this.odd.get(quad);
        if (face == null) {
            face = new Face(normal, quad.direction() != null && quad.direction().m_122431_() == SailBacks.BACK_Z);
            for (int c = 0; c < 4; c++) {
                Vector3f p = v[c].position();
                face.at[c * 3] = p.x;
                face.at[c * 3 + 1] = p.y;
                face.at[c * 3 + 2] = p.z;
                face.uv[c * 2] = v[c].texU();
                face.uv[c * 2 + 1] = v[c].texV();
            }
            this.odd.put(quad, face);
        }
        this.pose(pose);
        this.face(face, normal.x, normal.y, normal.z, buffer, packedLight, packedOverlay, red, green, blue, alpha);
    }

    /** One face in the pose last told ({@link #pose}), {@code (nx, ny, nz)} its normal as drawn. */
    private void face(Face face, float nx, float ny, float nz, VertexConsumer buffer, int packedLight, int packedOverlay, float red, float green,
                      float blue, float alpha) {
        this.backTile = this.backTile(face);
        this.part = this.sail == null ? 0 : this.ofSail(face) ? CLOTH : this.edges ? EDGE : 0;
        // the four corners as drawn (camera space) and in her frame (where her light is read)
        float[] cam = this.cam;
        float[] uv = face.uv;
        turn(this.mat, face.at, cam);
        ShipLight f = this.field;
        if (f == null) {
            for (int c = 0; c < 4; c++) {
                this.put(buffer, cam[c * 3], cam[c * 3 + 1], cam[c * 3 + 2], red, green, blue, alpha, uv[c * 2], uv[c * 2 + 1], packedOverlay,
                    packedLight, nx, ny, nz);
            }
            return;
        }
        double[] at = this.at;
        turn(this.shipMat, face.at, at);
        int sky = packedLight & 0xFFFF0000;
        int block = packedLight & 0xFFFF;
        Lit lit = this.kept(face, at, block);
        if (lit == null) {
            lit = this.cut(face, f, nx, ny, nz, at, block);
        }
        if (lit.whole) {
            for (int c = 0; c < 4; c++) {
                this.put(buffer, cam[c * 3], cam[c * 3 + 1], cam[c * 3 + 2], red, green, blue, alpha, uv[c * 2], uv[c * 2 + 1], packedOverlay,
                    packedLight, nx, ny, nz);
            }
            return;
        }
        double[] q = this.p;
        int[] d = lit.data;
        for (int k = 0; k < lit.count; k++) {
            int o = k * 8;
            // its corners in GeckoLib's own order (v0, v1, v2, v3): (i0, j0), (i1, j0), (i1, j1), (i0, j1)
            for (int c = 0; c < 4; c++) {
                int ii = c == 1 || c == 2 ? d[o + 2] : d[o];
                int jj = c >= 2 ? d[o + 3] : d[o + 1];
                double s = (double) ii / lit.ns;
                double t = (double) jj / lit.nt;
                lerpF(cam, s, t, q);
                float u = (float) bilerp(uv[0], uv[2], uv[4], uv[6], s, t);
                float vv = (float) bilerp(uv[1], uv[3], uv[5], uv[7], s, t);
                this.put(buffer, (float) q[0], (float) q[1], (float) q[2], red, green, blue, alpha, u, vv, packedOverlay, sky | d[o + 4 + c],
                    nx, ny, nz);
            }
        }
    }

    /** This face's cut as kept, if it is where it was (her frame) under the same light about her; else null. */
    Lit kept(Face face, double[] at, int block) {
        Lit[] places = this.faces.get(face);
        if (places == null) {
            return null;
        }
        for (Lit lit : places) {
            if (lit != null && lit.block == block && same(lit.at, at)) {
                return lit;
            }
        }
        return null;
    }

    static boolean same(double[] a, double[] b) {
        for (int k = 0; k < 12; k++) {
            if (Math.abs(a[k] - b[k]) > SAME) {
                return false;
            }
        }
        return true;
    }

    /** The face cut where it is now (her light read at its squares' corners, then covered in stretches) and kept. */
    Lit cut(Face face, ShipLight f, float fx, float fy, float fz, double[] at, int block) {
        double minX = Double.MAX_VALUE;
        double minY = Double.MAX_VALUE;
        double minZ = Double.MAX_VALUE;
        double maxX = -Double.MAX_VALUE;
        double maxY = -Double.MAX_VALUE;
        double maxZ = -Double.MAX_VALUE;
        for (int c = 0; c < 4; c++) {
            minX = Math.min(minX, at[c * 3]);
            minY = Math.min(minY, at[c * 3 + 1]);
            minZ = Math.min(minZ, at[c * 3 + 2]);
            maxX = Math.max(maxX, at[c * 3]);
            maxY = Math.max(maxY, at[c * 3 + 1]);
            maxZ = Math.max(maxZ, at[c * 3 + 2]);
        }
        Lit lit = new Lit();
        System.arraycopy(at, 0, lit.at, 0, 12);
        lit.block = block;
        lit.whole = !f.reaches(minX - AROUND, minY - AROUND, minZ - AROUND, maxX + AROUND, maxY + AROUND, maxZ + AROUND);
        if (!lit.whole) {
            // its normal in her hull's frame: the face's as drawn, turned back
            float[] m = this.toShipMat;
            double nx = m[0] * fx + m[4] * fy + m[8] * fz;
            double ny = m[1] * fx + m[5] * fy + m[9] * fz;
            double nz = m[2] * fx + m[6] * fy + m[10] * fz;
            double len = Math.sqrt(nx * nx + ny * ny + nz * nz);
            nx = len > 1e-6 ? nx / len : 0.0;
            ny = len > 1e-6 ? ny / len : 1.0;
            nz = len > 1e-6 ? nz / len : 0.0;
            int ns = Math.max(1, Math.min(MOST, (int) Math.ceil(dist(at, 0, 1) / STEP)));
            int nt = Math.max(1, Math.min(MOST, (int) Math.ceil(dist(at, 0, 3) / STEP)));
            int w = ns + 1;
            if (this.lights.length < w * (nt + 1)) {
                this.lights = new int[w * (nt + 1)];
            }
            int[] lights = this.lights;
            double[] p = this.p;
            for (int j = 0; j <= nt; j++) {
                for (int i = 0; i <= ns; i++) {
                    lerp(at, (double) i / ns, (double) j / nt, p);
                    int light = (int) Math.round(f.at(p[0], p[1], p[2], nx, ny, nz));
                    lights[j * w + i] = Math.max(block, Math.min(ShipLight.FULL, light));
                }
            }
            if (this.stretches.length < 4 * ns * nt) {
                this.stretches = new int[4 * ns * nt];
            }
            int count = LightCover.cover(lights, ns, nt, LightCover.TOL, this.stretches);
            lit.ns = ns;
            lit.nt = nt;
            lit.count = count;
            lit.data = new int[count * 8];
            for (int k = 0; k < count; k++) {
                int i0 = this.stretches[k * 4];
                int j0 = this.stretches[k * 4 + 1];
                int i1 = this.stretches[k * 4 + 2];
                int j1 = this.stretches[k * 4 + 3];
                int o = k * 8;
                lit.data[o] = i0;
                lit.data[o + 1] = j0;
                lit.data[o + 2] = i1;
                lit.data[o + 3] = j1;
                lit.data[o + 4] = lights[j0 * w + i0];
                lit.data[o + 5] = lights[j0 * w + i1];
                lit.data[o + 6] = lights[j1 * w + i1];
                lit.data[o + 7] = lights[j1 * w + i0];
            }
        }
        Lit[] places = this.faces.get(face);
        if (places == null) {
            places = new Lit[PLACES];
            this.faces.put(face, places);
        }
        int free = -1;
        for (int k = 0; k < places.length && free < 0; k++) {
            free = places[k] == null ? k : -1;
        }
        if (free < 0) {
            System.arraycopy(places, 1, places, 0, places.length - 1); // the oldest place goes
            free = places.length - 1;
        }
        places[free] = lit;
        return lit;
    }

    /** A vertex's place copied into the scratch point (GeckoLib's own is never changed). */
    Vector3f load(Vector3f v) {
        return this.point.set(v.x, v.y, v.z);
    }

    /** Four corners through a matrix as JOML writes it out. */
    static void turn(float[] m, float[] at, float[] out) {
        for (int c = 0; c < 12; c += 3) {
            float x = at[c];
            float y = at[c + 1];
            float z = at[c + 2];
            out[c] = m[0] * x + m[4] * y + m[8] * z + m[12];
            out[c + 1] = m[1] * x + m[5] * y + m[9] * z + m[13];
            out[c + 2] = m[2] * x + m[6] * y + m[10] * z + m[14];
        }
    }

    static void turn(float[] m, float[] at, double[] out) {
        for (int c = 0; c < 12; c += 3) {
            float x = at[c];
            float y = at[c + 1];
            float z = at[c + 2];
            out[c] = m[0] * x + m[4] * y + m[8] * z + m[12];
            out[c + 1] = m[1] * x + m[5] * y + m[9] * z + m[13];
            out[c + 2] = m[2] * x + m[6] * y + m[10] * z + m[14];
        }
    }

    static double dist(double[] at, int a, int b) {
        double dx = at[a * 3] - at[b * 3];
        double dy = at[a * 3 + 1] - at[b * 3 + 1];
        double dz = at[a * 3 + 2] - at[b * 3 + 2];
        return Math.sqrt(dx * dx + dy * dy + dz * dz);
    }

    /** A point of the face: (1 - t)((1 - s) v0 + s v1) + t((1 - s) v3 + s v2), GeckoLib's corners going round. */
    static double bilerp(double v0, double v1, double v2, double v3, double s, double t) {
        return (1.0 - t) * ((1.0 - s) * v0 + s * v1) + t * ((1.0 - s) * v3 + s * v2);
    }

    static void lerp(double[] c, double s, double t, double[] out) {
        for (int k = 0; k < 3; k++) {
            out[k] = bilerp(c[k], c[3 + k], c[6 + k], c[9 + k], s, t);
        }
    }

    static void lerpF(float[] c, double s, double t, double[] out) {
        for (int k = 0; k < 3; k++) {
            out[k] = bilerp(c[k], c[3 + k], c[6 + k], c[9 + k], s, t);
        }
    }
}
