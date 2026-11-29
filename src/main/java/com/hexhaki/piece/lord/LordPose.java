package com.hexhaki.piece.lord;

/**
 * 4.2.4: the Lord of the Coast posed (pure; the same math as tools/lord_view.py, Blockbench's own): each bone's rotation is its rest
 * plus the animation's (degrees, Euler ZYX: R = Rz Ry Rx), its origin its parent's plus its offset (plus the animation's move) turned by
 * the parent; a vertex is skinned by its bones' weights (linear blend: its rest offset from each bone's rest origin, turned and moved
 * with that bone). {@link #mix} blends the two loops (coiled idle, the swim's S-wave) and a one-shot (bite, lunge, jump) from the
 * owner's animations; {@link #place} sets the posed model in the entity's own frame (blocks; +Z the way it faces, +Y up): the swim's
 * forward or the coiled poses' (the lunge's strike) turned to +Z as the body is more swimming or more coiled, its middle at the box's.
 */
public final class LordPose {
    public final double[] added;
    public final double[] rot;
    public final double[] origin;
    /** How coiled the pose is (0 the swim, 1 the coiled clips): its facing and middle follow. */
    public double coil = 1.0;
    final LordModel model;

    /** 4.3.2: the head's bones (the skull and what hangs from it), the only ones a strike moves, and a strike's channels. */
    final int[] headBones;
    final double[] shotScratch;

    public LordPose(LordModel model) {
        this.model = model;
        this.shotScratch = new double[model.bones() * 6];
        java.util.List<Integer> head = new java.util.ArrayList<>();
        int skull = model.bone("skull");
        for (int b = 0; b < model.bones(); b++) {
            for (int p = b; p >= 0; p = model.parent[p]) {
                if (p == skull) {
                    head.add(b);
                    break;
                }
            }
        }
        this.headBones = head.stream().mapToInt(Integer::intValue).toArray();
        this.added = new double[model.bones() * 6];
        this.rot = new double[model.bones() * 9];
        this.origin = new double[model.bones() * 3];
    }

    /**
     * The owner's clips mixed: {@code swim} (0..1) of the swim loop at {@code swimSeconds} over the coiled idle at {@code idleSeconds};
     * over both the one-shot {@code shot} (LordAnims.BITE, LUNGE, JUMP; -1 none) at {@code shotSeconds} by {@code shotWeight}: 4.3.2,
     * added to the head alone (the skull, the jaw), the body swimming on.
     */
    public void mix(LordAnims anims, double swim, double idleSeconds, double swimSeconds, int shot, double shotSeconds, double shotWeight) {
        java.util.Arrays.fill(added, 0.0);
        double s = Math.max(0.0, Math.min(1.0, swim));
        double w = shot >= 0 ? Math.max(0.0, Math.min(1.0, shotWeight)) : 0.0;
        anims.sample(LordAnims.IDLE, idleSeconds, 1.0 - s, added);
        anims.sample(LordAnims.SWIM, swimSeconds, s, added);
        if (w > 0.0) {
            // 4.3.2 (the owner: "horrible shit attack animation"): the strike over the swim, not a coil: the owner's clips move the skull
            // and the jaw (the jump the whole body too: only its head is taken), added to what the body does
            java.util.Arrays.fill(shotScratch, 0.0);
            anims.sample(shot, shotSeconds, w, shotScratch);
            for (int b : headBones) {
                for (int k = 0; k < 6; k++) {
                    added[b * 6 + k] += shotScratch[b * 6 + k];
                }
            }
        }
        coil = 1.0 - s;
        solve();
    }

    /** Every bone's world frame (model px) from {@link #added}. */
    public void solve() {
        int n = model.bones();
        double[] r = new double[9];
        for (int i = 0; i < n; i++) {
            euler(model.restRotation[i * 3] + added[i * 6], model.restRotation[i * 3 + 1] + added[i * 6 + 1],
                model.restRotation[i * 3 + 2] + added[i * 6 + 2], r);
            double ox = model.offset[i * 3] + added[i * 6 + 3];
            double oy = model.offset[i * 3 + 1] + added[i * 6 + 4];
            double oz = model.offset[i * 3 + 2] + added[i * 6 + 5];
            int p = model.parent[i];
            if (p < 0) {
                System.arraycopy(r, 0, rot, i * 9, 9);
                origin[i * 3] = ox;
                origin[i * 3 + 1] = oy;
                origin[i * 3 + 2] = oz;
            } else {
                mul(rot, p * 9, r, rot, i * 9);
                origin[i * 3] = origin[p * 3] + rot[p * 9] * ox + rot[p * 9 + 1] * oy + rot[p * 9 + 2] * oz;
                origin[i * 3 + 1] = origin[p * 3 + 1] + rot[p * 9 + 3] * ox + rot[p * 9 + 4] * oy + rot[p * 9 + 5] * oz;
                origin[i * 3 + 2] = origin[p * 3 + 2] + rot[p * 9 + 6] * ox + rot[p * 9 + 7] * oy + rot[p * 9 + 8] * oz;
            }
        }
    }

    /** Every vertex skinned (model px) into {@code pos}, its normal into {@code nrm} (either may be null). */
    public void skin(float[] pos, float[] nrm) {
        LordModel m = model;
        int n = m.vertices();
        for (int v = 0; v < n; v++) {
            double px = 0;
            double py = 0;
            double pz = 0;
            double nx = 0;
            double ny = 0;
            double nz = 0;
            double rx = m.position[v * 3];
            double ry = m.position[v * 3 + 1];
            double rz = m.position[v * 3 + 2];
            double qx = m.normal[v * 3];
            double qy = m.normal[v * 3 + 1];
            double qz = m.normal[v * 3 + 2];
            int c = m.count[v];
            for (int k = 0; k < c; k++) {
                int b = m.bone[v * 4 + k];
                double w = m.weight[v * 4 + k];
                // the rest rotations are the identity in the owner's rig (every bone's rest rotation 0): its rest frame is its origin
                double lx = rx - m.restOrigin[b * 3];
                double ly = ry - m.restOrigin[b * 3 + 1];
                double lz = rz - m.restOrigin[b * 3 + 2];
                int o = b * 9;
                px += w * (rot[o] * lx + rot[o + 1] * ly + rot[o + 2] * lz + origin[b * 3]);
                py += w * (rot[o + 3] * lx + rot[o + 4] * ly + rot[o + 5] * lz + origin[b * 3 + 1]);
                pz += w * (rot[o + 6] * lx + rot[o + 7] * ly + rot[o + 8] * lz + origin[b * 3 + 2]);
                nx += w * (rot[o] * qx + rot[o + 1] * qy + rot[o + 2] * qz);
                ny += w * (rot[o + 3] * qx + rot[o + 4] * qy + rot[o + 5] * qz);
                nz += w * (rot[o + 6] * qx + rot[o + 7] * qy + rot[o + 8] * qz);
            }
            if (pos != null) {
                pos[v * 3] = (float) px;
                pos[v * 3 + 1] = (float) py;
                pos[v * 3 + 2] = (float) pz;
            }
            if (nrm != null) {
                double l = Math.sqrt(nx * nx + ny * ny + nz * nz);
                l = l < 1.0E-9 ? 1.0 : l;
                nrm[v * 3] = (float) (nx / l);
                nrm[v * 3 + 1] = (float) (ny / l);
                nrm[v * 3 + 2] = (float) (nz / l);
            }
        }
    }

    /** A point given in bone {@code bone}'s rest frame (px from its origin) where the pose puts it (model px). */
    public double[] point(int bone, double[] local) {
        int o = bone * 9;
        return new double[] {rot[o] * local[0] + rot[o + 1] * local[1] + rot[o + 2] * local[2] + origin[bone * 3],
            rot[o + 3] * local[0] + rot[o + 4] * local[1] + rot[o + 5] * local[2] + origin[bone * 3 + 1],
            rot[o + 6] * local[0] + rot[o + 7] * local[1] + rot[o + 8] * local[2] + origin[bone * 3 + 2]};
    }

    /** Between the jaws (model px). */
    public double[] mouth() {
        return point(model.bone("skull"), model.bitePoint);
    }

    /**
     * Model px to the entity's own frame (blocks; +Z ahead, +Y up, the box's middle at (0, {@code lift}, 0)): the forward of the pose
     * (swim's or coiled, by {@link #coil}) turned to +Z, the pose's middle at the origin, {@code size} times the owner's size (16 px a
     * block), then pitched {@code pitch} degrees (nose up +) about its middle.
     */
    public double[] place(double[] p, double size, double pitch, double lift) {
        double[] mid = middle();
        double a = lerpAngle(Math.atan2(model.swimForward[0], model.swimForward[2]), Math.atan2(model.coilForward[0], model.coilForward[2]), coil);
        double x = (p[0] - mid[0]) * size / 16.0;
        double y = (p[1] - mid[1]) * size / 16.0;
        double z = (p[2] - mid[2]) * size / 16.0;
        // turned by -a about +Y: the forward onto +Z
        double c = Math.cos(-a);
        double s = Math.sin(-a);
        double tx = x * c + z * s;
        double tz = -x * s + z * c;
        // pitched about +X (nose up for a positive pitch: +Z toward +Y)
        double pr = Math.toRadians(-pitch);
        double cy = Math.cos(pr);
        double sy = Math.sin(pr);
        double ty = y * cy - tz * sy;
        double tz2 = y * sy + tz * cy;
        return new double[] {tx, ty + lift, tz2};
    }

    /** The turn {@link #place} gives the model about +Y (radians), for drawing it with a pose stack. */
    public double yaw() {
        return -lerpAngle(Math.atan2(model.swimForward[0], model.swimForward[2]), Math.atan2(model.coilForward[0], model.coilForward[2]), coil);
    }

    /**
     * The point {@link #place} puts at the origin (model px): swimming, LordRules.ANCHOR ahead of the body's middle (its head and neck,
     * 4.2.5); coiled, the coil's middle.
     */
    public double[] middle() {
        double ahead = LordRules.ANCHOR * 16.0;
        double[] swim = {model.swimMiddle[0] + model.swimForward[0] * ahead, model.swimMiddle[1] + model.swimForward[1] * ahead,
            model.swimMiddle[2] + model.swimForward[2] * ahead};
        return lerp(swim, model.coilMiddle, coil);
    }

    static double[] lerp(double[] a, double[] b, double t) {
        return new double[] {a[0] + (b[0] - a[0]) * t, a[1] + (b[1] - a[1]) * t, a[2] + (b[2] - a[2]) * t};
    }

    static double lerpAngle(double a, double b, double t) {
        double d = b - a;
        while (d > Math.PI) {
            d -= 2 * Math.PI;
        }
        while (d < -Math.PI) {
            d += 2 * Math.PI;
        }
        return a + d * t;
    }

    /** R = Rz Ry Rx of degrees (x, y, z), row-major into {@code out}. */
    static void euler(double xd, double yd, double zd, double[] out) {
        double x = Math.toRadians(xd);
        double y = Math.toRadians(yd);
        double z = Math.toRadians(zd);
        double cx = Math.cos(x);
        double sx = Math.sin(x);
        double cy = Math.cos(y);
        double sy = Math.sin(y);
        double cz = Math.cos(z);
        double sz = Math.sin(z);
        // Rz * Ry
        double a00 = cz * cy;
        double a01 = -sz;
        double a02 = cz * sy;
        double a10 = sz * cy;
        double a11 = cz;
        double a12 = sz * sy;
        double a20 = -sy;
        double a21 = 0.0;
        double a22 = cy;
        // (Rz Ry) * Rx
        out[0] = a00;
        out[1] = a01 * cx + a02 * sx;
        out[2] = -a01 * sx + a02 * cx;
        out[3] = a10;
        out[4] = a11 * cx + a12 * sx;
        out[5] = -a11 * sx + a12 * cx;
        out[6] = a20;
        out[7] = a21 * cx + a22 * sx;
        out[8] = -a21 * sx + a22 * cx;
    }

    /** out[o..o+9] = a[ia..] * b (3 x 3, row-major). */
    static void mul(double[] a, int ia, double[] b, double[] out, int o) {
        double[] r = new double[9];
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                r[i * 3 + j] = a[ia + i * 3] * b[j] + a[ia + i * 3 + 1] * b[3 + j] + a[ia + i * 3 + 2] * b[6 + j];
            }
        }
        System.arraycopy(r, 0, out, o, 9);
    }
}
