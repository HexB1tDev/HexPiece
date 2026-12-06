package com.hexhaki.piece.client.fleet;

import com.hexhaki.piece.fleet.ShipLight;
import com.mojang.blaze3d.vertex.VertexConsumer;
import org.joml.Matrix4f;
import org.joml.Vector3f;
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

    LitGeo(GeoModel<T> model) {
        super(model);
    }

    /** Her lights for what is drawn next ({@code shipPose}: her frame's matrix now, as the pose stack holds it), or none (null). */
    void light(ShipLight field, Matrix4f shipPose) {
        this.field = field;
        this.lastPose = null;
        this.combined = null;
        this.toShip = field == null ? null : new Matrix4f(shipPose).invert();
    }

    @Override
    public void createVerticesOfQuad(GeoQuad quad, Matrix4f pose, Vector3f normal, VertexConsumer buffer, int packedLight, int packedOverlay,
                                     float red, float green, float blue, float alpha) {
        GeoVertex[] v = quad.vertices();
        ShipLight f = this.field;
        if (f == null || v.length != 4) {
            for (GeoVertex vertex : v) {
                Vector3f q = pose.transformPosition(this.load(vertex.position()));
                buffer.m_5954_(q.x, q.y, q.z, red, green, blue, alpha, vertex.texU(), vertex.texV(), packedOverlay, packedLight, normal.x, normal.y,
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
        if (!f.reaches(minX - AROUND, minY - AROUND, minZ - AROUND, maxX + AROUND, maxY + AROUND, maxZ + AROUND)) {
            for (int c = 0; c < 4; c++) {
                buffer.m_5954_(cam[c * 3], cam[c * 3 + 1], cam[c * 3 + 2], red, green, blue, alpha, v[c].texU(), v[c].texV(), packedOverlay,
                    packedLight, normal.x, normal.y, normal.z);
            }
            return;
        }
        // her frame's normal: the face's as drawn, turned back
        Vector3f n = this.toShip.transformDirection(this.point.set(normal.x, normal.y, normal.z));
        double len = Math.sqrt(n.x * n.x + n.y * n.y + n.z * n.z);
        double nx = len > 1e-6 ? n.x / len : 0.0;
        double ny = len > 1e-6 ? n.y / len : 1.0;
        double nz = len > 1e-6 ? n.z / len : 0.0;
        int ns = Math.max(1, Math.min(MOST, (int) Math.ceil(dist(at, 0, 1) / STEP)));
        int nt = Math.max(1, Math.min(MOST, (int) Math.ceil(dist(at, 0, 3) / STEP)));
        int sky = packedLight & 0xFFFF0000;
        int block = packedLight & 0xFFFF;
        int w = ns + 1;
        if (this.lights.length < w * (nt + 1)) {
            this.lights = new int[w * (nt + 1)];
        }
        int[] lights = this.lights;
        double[] p = this.p;
        for (int j = 0; j <= nt; j++) {
            for (int i = 0; i <= ns; i++) {
                lerp(at, (double) i / ns, (double) j / nt, p);
                int lit = (int) Math.round(f.at(p[0], p[1], p[2], nx, ny, nz));
                lights[j * w + i] = sky | Math.max(block, Math.min(ShipLight.FULL, lit));
            }
        }
        float[] uv = this.uv;
        for (int c = 0; c < 4; c++) {
            uv[c * 2] = v[c].texU();
            uv[c * 2 + 1] = v[c].texV();
        }
        double[] q = p;
        for (int j = 0; j < nt; j++) {
            for (int i = 0; i < ns; i++) {
                // its corners in GeckoLib's own order (v0, v1, v2, v3)
                for (int c = 0; c < 4; c++) {
                    int ii = i + (c == 1 || c == 2 ? 1 : 0);
                    int jj = j + (c >= 2 ? 1 : 0);
                    double s = (double) ii / ns;
                    double t = (double) jj / nt;
                    lerpF(cam, s, t, q);
                    float u = (float) bilerp(uv[0], uv[2], uv[4], uv[6], s, t);
                    float vv = (float) bilerp(uv[1], uv[3], uv[5], uv[7], s, t);
                    buffer.m_5954_((float) q[0], (float) q[1], (float) q[2], red, green, blue, alpha, u, vv, packedOverlay, lights[jj * w + ii],
                        normal.x, normal.y, normal.z);
                }
            }
        }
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
