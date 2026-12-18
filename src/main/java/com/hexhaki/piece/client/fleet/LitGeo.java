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

import com.hexhaki.piece.fleet.LightCover;
import com.hexhaki.piece.fleet.SailBacks;
import com.hexhaki.piece.fleet.ShipLight;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.List;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.WeakHashMap;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.cache.object.GeoQuad;
import software.bernie.geckolib.cache.object.GeoVertex;
import software.bernie.geckolib.core.animatable.GeoAnimatable;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoObjectRenderer;

/**
 * 5.2.0 (the owner's list: "lanterns lighting the ship at night (no particles)"): GeckoLib's object renderer, each vertex of a ship's
 * model and furniture given her lights' block light (fleet/ShipLight, read just off its face, in her frame) over the light at her
 * origin Minecraft gives the whole ship. A face Minecraft's own shader would light only at its corners is cut into squares about a block
 * wide where her light reaches it (a long deck plank lit in its middle, not only at its ends), its texture and corners laid over them
 * as GeckoLib lays the whole face. Where no light of hers reaches, a face is drawn whole, exactly as GeckoLib draws it.
 *
 * <p>5.5.6 (the ships' lag, the parked 5.2.8 work finished): its squares drawn in as few stretches as show its light (fleet/LightCover:
 * a slope of light across many squares is one quad), and a face's cut kept ({@link Lit}) while her lights, the light about her and the
 * face's place in her frame stay as they were: her hull, decks and furniture are cut once, not every frame (a sail that moves is cut
 * again as it moves).</p>
 *
 * <p>On a flagship the back face of each banner sail (fleet/SailBacks) is kept aside as it is drawn, lit as any face, and put down
 * after her model in its leather ({@link #putBacks}): the leather is its own texture, and a second buffer is only asked for once hers
 * is done.</p>
 */
class LitGeo<T extends GeoAnimatable> extends GeoObjectRenderer<T> {
    /** A lit face's squares: about this wide (blocks), at most this many along a side. */
    static final double STEP = 1.0;
    static final int MOST = 48;

    /** How far about a face her light is looked for before it is cut (blocks): its cube's other faces cut alike, no seam between them. */
    static final double AROUND = 2.0;

    private ShipLight field;
    private Matrix4f toShip;
    private Matrix4f lastPose;
    private Matrix4f combined;
    /** Scratch (the render thread alone draws): a point, the corners as drawn and in her frame, a face's uvs, its squares' lights. */
    private final Vector3f point = new Vector3f();
    private final float[] cam = new float[12];
    private final double[] at = new double[12];
    private final float[] uv = new float[8];
    private final double[] p = new double[3];
    private int[] lights = new int[64];
    private int[] stretches = new int[256];

    /**
     * 5.5.6: a face as last cut: where it was (her frame), the light about her it was cut over ({@code block}: Minecraft's block light at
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
    private final Map<ShipLight, IdentityHashMap<GeoQuad, Lit[]>> cuts = new WeakHashMap<>();
    private IdentityHashMap<GeoQuad, Lit[]> faces;

    LitGeo(GeoModel<T> model) {
        super(model);
    }

    /** Her lights for what is drawn next ({@code shipPose}: her frame's matrix now, as the pose stack holds it), or none (null). */
    void light(ShipLight field, Matrix4f shipPose) {
        this.field = field;
        this.lastPose = null;
        this.combined = null;
        this.toShip = field == null ? null : new Matrix4f(shipPose).invert();
        this.faces = field == null ? null : this.cuts.computeIfAbsent(field, k -> new IdentityHashMap<>());
        if (this.faces != null && this.faces.size() > MOST_FACES) {
            this.faces.clear(); // (never grows without end: a model swinging through many places)
        }
    }

    /** A leather face's vertex as kept: position, colour, the leather's u and v, overlay and light (their bits), normal. */
    static final int BACK_FLOATS = 14;
    /** The flag tiles of the ship drawn now (fleet/SailBacks) and her atlas's size, or none (null): no face is backed. */
    private List<int[]> backTiles;
    private float atlasW;
    private float atlasH;
    /** The flag tile of the face being drawn if it is a backed one, else -1. */
    private int backTile = -1;
    /** The backed faces' vertices kept while her model is drawn, put down after it ({@link #putBacks}): another texture. */
    private float[] backs = new float[BACK_FLOATS * 256];
    private int backCount;

    /** The backs of {@code tiles} (her flag tiles; null: none) drawn in leather in what is drawn next; her atlas {@code w} x {@code h}. */
    void backs(List<int[]> tiles, int w, int h) {
        this.backTiles = tiles == null || tiles.isEmpty() ? null : tiles;
        this.atlasW = w;
        this.atlasH = h;
        this.backCount = 0;
        this.backTile = -1;
    }

    /** The flag tile {@code quad} lies in if it is a sail's backed face (its back side, its middle in a flag tile), else -1. */
    int backTile(GeoQuad quad) {
        if (this.backTiles == null || quad.direction() == null || quad.direction().m_122431_() != SailBacks.BACK_Z) {
            return -1;
        }
        GeoVertex[] v = quad.vertices();
        if (v.length == 0) {
            return -1;
        }
        float u = 0.0F;
        float w = 0.0F;
        for (GeoVertex vertex : v) {
            u += vertex.texU();
            w += vertex.texV();
        }
        return SailBacks.tile(this.backTiles, u / v.length * this.atlasW, w / v.length * this.atlasH);
    }

    /** One vertex: into {@code buffer}, or kept for the leather if the face being drawn is backed (its uv laid across the leather). */
    void put(VertexConsumer buffer, float x, float y, float z, float red, float green, float blue, float alpha, float u, float v,
             int overlay, int light, float nx, float ny, float nz) {
        if (this.backTile < 0) {
            buffer.m_5954_(x, y, z, red, green, blue, alpha, u, v, overlay, light, nx, ny, nz);
            return;
        }
        int[] tile = this.backTiles.get(this.backTile);
        int o = this.backCount * BACK_FLOATS;
        if (o + BACK_FLOATS > this.backs.length) {
            this.backs = java.util.Arrays.copyOf(this.backs, this.backs.length * 2);
        }
        float[] f = this.backs;
        f[o] = x;
        f[o + 1] = y;
        f[o + 2] = z;
        f[o + 3] = red;
        f[o + 4] = green;
        f[o + 5] = blue;
        f[o + 6] = alpha;
        f[o + 7] = SailBacks.across(u * this.atlasW, tile[0], tile[2]);
        f[o + 8] = SailBacks.across(v * this.atlasH, tile[1], tile[3]);
        f[o + 9] = Float.intBitsToFloat(overlay);
        f[o + 10] = Float.intBitsToFloat(light);
        f[o + 11] = nx;
        f[o + 12] = ny;
        f[o + 13] = nz;
        this.backCount++;
    }

    /** The backed faces kept while her model was drawn, put down in {@code leather}; none kept after. */
    void putBacks(MultiBufferSource buffers, ResourceLocation leather) {
        int n = this.backCount;
        this.backCount = 0;
        this.backTiles = null;
        this.backTile = -1;
        if (n == 0) {
            return;
        }
        VertexConsumer out = buffers.m_6299_(RenderType.m_110458_(leather));
        float[] f = this.backs;
        for (int i = 0; i < n; i++) {
            int o = i * BACK_FLOATS;
            out.m_5954_(f[o], f[o + 1], f[o + 2], f[o + 3], f[o + 4], f[o + 5], f[o + 6], f[o + 7], f[o + 8], Float.floatToRawIntBits(f[o + 9]),
                Float.floatToRawIntBits(f[o + 10]), f[o + 11], f[o + 12], f[o + 13]);
        }
    }

    @Override
    public void createVerticesOfQuad(GeoQuad quad, Matrix4f pose, Vector3f normal, VertexConsumer buffer, int packedLight, int packedOverlay,
                                     float red, float green, float blue, float alpha) {
        GeoVertex[] v = quad.vertices();
        this.backTile = this.backTiles == null ? -1 : this.backTile(quad);
        ShipLight f = this.field;
        if (f == null || v.length != 4) {
            for (GeoVertex vertex : v) {
                Vector3f q = pose.transformPosition(this.load(vertex.position()));
                this.put(buffer, q.x, q.y, q.z, red, green, blue, alpha, vertex.texU(), vertex.texV(), packedOverlay, packedLight, normal.x, normal.y,
                    normal.z);
            }
            return;
        }
        if (pose != this.lastPose) {
            this.lastPose = pose;
            this.combined = new Matrix4f(this.toShip).mul(pose);
        }
        // the four corners as drawn (camera space) and in her frame (where her light is read)
        float[] cam = this.cam;
        double[] at = this.at;
        double minX = Double.MAX_VALUE;
        double minY = Double.MAX_VALUE;
        double minZ = Double.MAX_VALUE;
        double maxX = -Double.MAX_VALUE;
        double maxY = -Double.MAX_VALUE;
        double maxZ = -Double.MAX_VALUE;
        for (int c = 0; c < 4; c++) {
            Vector3f q = pose.transformPosition(this.load(v[c].position()));
            cam[c * 3] = q.x;
            cam[c * 3 + 1] = q.y;
            cam[c * 3 + 2] = q.z;
            Vector3f s = this.combined.transformPosition(this.load(v[c].position()));
            at[c * 3] = s.x;
            at[c * 3 + 1] = s.y;
            at[c * 3 + 2] = s.z;
            minX = Math.min(minX, s.x);
            minY = Math.min(minY, s.y);
            minZ = Math.min(minZ, s.z);
            maxX = Math.max(maxX, s.x);
            maxY = Math.max(maxY, s.y);
            maxZ = Math.max(maxZ, s.z);
        }
        int sky = packedLight & 0xFFFF0000;
        int block = packedLight & 0xFFFF;
        Lit lit = this.kept(quad, at, block);
        if (lit == null) {
            lit = this.cut(quad, f, normal, at, block, minX, minY, minZ, maxX, maxY, maxZ);
        }
        if (lit.whole) {
            for (int c = 0; c < 4; c++) {
                this.put(buffer, cam[c * 3], cam[c * 3 + 1], cam[c * 3 + 2], red, green, blue, alpha, v[c].texU(), v[c].texV(), packedOverlay,
                    packedLight, normal.x, normal.y, normal.z);
            }
            return;
        }
        float[] uv = this.uv;
        for (int c = 0; c < 4; c++) {
            uv[c * 2] = v[c].texU();
            uv[c * 2 + 1] = v[c].texV();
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
                    normal.x, normal.y, normal.z);
            }
        }
    }

    /** 5.5.6: this face's cut as kept, if it is where it was (her frame) under the same light about her; else null. */
    Lit kept(GeoQuad quad, double[] at, int block) {
        Lit[] places = this.faces.get(quad);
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

    /** 5.5.6: the face cut where it is now (her light read at its squares' corners, then covered in stretches) and kept. */
    Lit cut(GeoQuad quad, ShipLight f, Vector3f normal, double[] at, int block, double minX, double minY, double minZ, double maxX,
            double maxY, double maxZ) {
        Lit lit = new Lit();
        System.arraycopy(at, 0, lit.at, 0, 12);
        lit.block = block;
        lit.whole = !f.reaches(minX - AROUND, minY - AROUND, minZ - AROUND, maxX + AROUND, maxY + AROUND, maxZ + AROUND);
        if (!lit.whole) {
            // her frame's normal: the face's as drawn, turned back
            Vector3f n = this.toShip.transformDirection(this.point.set(normal.x, normal.y, normal.z));
            double len = Math.sqrt(n.x * n.x + n.y * n.y + n.z * n.z);
            double nx = len > 1e-6 ? n.x / len : 0.0;
            double ny = len > 1e-6 ? n.y / len : 1.0;
            double nz = len > 1e-6 ? n.z / len : 0.0;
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
        Lit[] places = this.faces.get(quad);
        if (places == null) {
            places = new Lit[PLACES];
            this.faces.put(quad, places);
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
