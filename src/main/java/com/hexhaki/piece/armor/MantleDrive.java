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

/**
 * The one driver of a coat's or a cape's mantle (pure): its pitch from the pose, never a clip played over the limbs.
 *
 * <p>The walk: the Grand Fleet pack's own pose helper (GrandFleet/MantlePose.java): 11 degrees back at rest, 20 more as the wearer
 * walks, 6 more at the fullest stride, the stride read from the limbs' own angles (arms peaking at 38 degrees, legs at 51). The stride is
 * read from the limbs swung back, so a guard or a punch held out in front does not lift the coat while one thrown back does; in a walk
 * the limb swung back is as far out as the one in front, so a walk is the pack's own. When the torso leans forward (a crouch, a clip's
 * lean), the mantle is let down by as much, so it hangs as a coat hangs rather than standing out with the torso's tilt.
 *
 * <p>The clearance: whatever the pose (a kick thrown back, an arm wound up behind, a fall), the mantle is raised at least as far as it
 * takes to stay behind every limb that could reach it: each limb's box, laid as the frame shows it (ClothDrape.carry), into the torso's
 * frame, every corner that the mantle could touch (no farther from its pivot than the mantle reaches) giving the pitch at which the
 * mantle's inner face passes behind it. The clearance is never eased (it holds the coat up exactly while the limb is there); the walk is
 * eased, quickly up and slowly down, so the coat settles when the wearer stops.
 */
public final class MantleDrive {
    public static final double REST = 11.0;
    public static final double WALK = 20.0;
    public static final double STRIDE = 6.0;
    public static final double ARM_PEAK = Math.toRadians(38.0);
    public static final double LEG_PEAK = Math.toRadians(51.0);
    /** The most the mantle is ever raised (degrees). */
    public static final double MOST = 80.0;
    /** The least (degrees): never into the wearer's back. */
    public static final double LEAST = 0.0;
    /** The gap (pixels) the mantle's inner face keeps from a limb. */
    public static final double MARGIN = 0.3;
    /** Ticks the walk's pitch takes to rise and to settle (to 1/e). */
    public static final double RISE = 1.5;
    public static final double SETTLE = 5.0;

    private MantleDrive() {
    }

    static double clamp01(double x) {
        return Math.max(0.0, Math.min(1.0, x));
    }

    /** An angle into -pi..pi. */
    static double wrap(double a) {
        double r = Math.IEEEremainder(a, Math.PI * 2.0);
        return r;
    }

    /**
     * The walk's pitch (degrees): the pack's MantlePose.pitchDegrees, its stride from the limbs swung back ({@code walkAmount} 0..1, the
     * limbs' X turns in radians, + back).
     */
    public static double walk(double walkAmount, double rightArm, double leftArm, double rightLeg, double leftLeg) {
        double arm = Math.max(0.0, Math.max(wrap(rightArm), wrap(leftArm))) / ARM_PEAK;
        double leg = Math.max(0.0, Math.max(wrap(rightLeg), wrap(leftLeg))) / LEG_PEAK;
        double stride = clamp01(Math.max(arm, leg));
        double moving = Math.max(clamp01(walkAmount), stride);
        return REST + WALK * moving + STRIDE * stride * stride;
    }

    /** The walk's pitch for a pose (degrees), let down by the torso's forward lean. */
    public static double walk(ClothDrape.Pose pose, double walkAmount) {
        double base = walk(walkAmount, pose.part[ClothGeo.RIGHT_ARM][3], pose.part[ClothGeo.LEFT_ARM][3], pose.part[ClothGeo.RIGHT_LEG][3],
            pose.part[ClothGeo.LEFT_LEG][3]);
        double lean = Math.toDegrees(wrap(pose.part[ClothGeo.BODY][3]));
        return base - Math.max(0.0, lean);
    }

    /**
     * The mantle's faces as the clearance reads them: per face, its span across (model x), the nearest its corners below the shoulders
     * come to the wearer (z off the pivot's line) and how far its corners reach from the pivot. Faces wholly by the shoulders are left
     * out (the yoke's work).
     */
    static float[][] faces(ClothGeo geo) {
        float[] pivot = geo.mantlePivot;
        java.util.List<float[]> out = new java.util.ArrayList<>();
        for (int q = 0; q < geo.quads(); q++) {
            if (!geo.mantle[q]) {
                continue;
            }
            float x0 = Float.MAX_VALUE;
            float x1 = -Float.MAX_VALUE;
            float inner = Float.MAX_VALUE;
            float reach = 0.0F;
            for (int k = 0; k < 4; k++) {
                float x = geo.pos[q * 12 + k * 3];
                float dy = geo.pos[q * 12 + k * 3 + 1] - pivot[1];
                float dz = geo.pos[q * 12 + k * 3 + 2] - pivot[2];
                x0 = Math.min(x0, x);
                x1 = Math.max(x1, x);
                reach = Math.max(reach, (float) Math.sqrt(dy * dy + dz * dz));
                if (dy > 4.0F) {
                    inner = Math.min(inner, dz);
                }
            }
            if (inner != Float.MAX_VALUE) {
                out.add(new float[] {x0, x1, inner, reach});
            }
        }
        return out.toArray(new float[0][]);
    }

    private static final java.util.Map<ClothGeo, float[][]> FACES = java.util.Collections.synchronizedMap(new java.util.WeakHashMap<>());

    /** The least pitch (degrees) at which the mantle of {@code geo} stays behind every limb (and the hips) of the pose. */
    public static double clearance(ClothGeo geo, ClothDrape.Pose pose) {
        if (geo == null || geo.mantlePivot == null) {
            return LEAST;
        }
        float[][] faces = FACES.computeIfAbsent(geo, MantleDrive::faces);
        float[] pivot = geo.mantlePivot;
        double need = LEAST;
        float[] p = new float[3];
        float[] body = pose.part[ClothGeo.BODY];
        for (int part = ClothGeo.RIGHT_ARM; part <= ClothGeo.LEFT_LEG; part++) {
            boolean arm = part <= ClothGeo.LEFT_ARM;
            float x0;
            float x1;
            if (arm) {
                boolean right = part == ClothGeo.RIGHT_ARM;
                x0 = right ? (pose.slim ? -2.0F : -3.0F) : -1.0F;
                x1 = x0 + (pose.slim ? 3.0F : 4.0F);
            } else {
                x0 = -2.0F;
                x1 = 2.0F;
            }
            float top = arm ? -2.0F : 0.0F;
            float grow = 0.4F; // the sleeve or the trouser leg over the limb
            for (float y : new float[] {top + 6.0F, top + 9.0F, top + 12.0F + grow}) {
                for (float x : new float[] {x0 - grow, x1 + grow}) {
                    for (float z : new float[] {-2.0F - grow, 2.0F + grow}) {
                        p[0] = x;
                        p[1] = y;
                        p[2] = z;
                        ClothDrape.carry(p, part, pose);
                        ClothDrape.unplace(p, body);
                        need = Math.max(need, needed(p, pivot, faces));
                    }
                }
            }
        }
        // the hips' own back corners (the torso's box, its lower half)
        for (float y : new float[] {8.0F, 12.0F}) {
            for (float x : new float[] {-4.0F, 4.0F}) {
                p[0] = x;
                p[1] = y;
                p[2] = 2.3F;
                need = Math.max(need, needed(p, pivot, faces));
            }
        }
        return Math.min(MOST, need);
    }

    /** The pitch at which every mantle face across the point passes behind it (the point in the torso's frame). */
    static double needed(float[] p, float[] pivot, float[][] faces) {
        double y = p[1] - pivot[1];
        double z = p[2] - pivot[2];
        double r = Math.sqrt(y * y + z * z);
        if (y < 4.0 || r < 1.0E-3) {
            return LEAST; // by the shoulders: the yoke's
        }
        double alpha = Math.atan2(z, y);
        double need = LEAST;
        for (float[] f : faces) {
            if (p[0] < f[0] - 0.2F || p[0] > f[1] + 0.2F || r > f[3] + MARGIN) {
                continue; // not across it, or past its hem: it cannot reach the point
            }
            double k = Math.max(-1.0, Math.min(1.0, (f[2] - MARGIN) / r));
            need = Math.max(need, Math.toDegrees(alpha - Math.asin(k)));
        }
        return need;
    }

    /** One wearer's eased walk pitch. */
    public static final class State {
        public double pitch = Double.NaN;
        public double time;
    }

    /** The eased walk pitch toward {@code target} at {@code time} (ticks). */
    public static double ease(State state, double target, double time) {
        if (Double.isNaN(state.pitch)) {
            state.pitch = target;
            state.time = time;
            return target;
        }
        double dt = Math.max(0.0, Math.min(5.0, time - state.time));
        state.time = time;
        double tau = target > state.pitch ? RISE : SETTLE;
        state.pitch += (target - state.pitch) * (1.0 - Math.exp(-dt / tau));
        return state.pitch;
    }

    /** The mantle's pitch this frame: the eased walk, never under the clearance, within LEAST..MOST. */
    public static float pitch(ClothGeo geo, ClothDrape.Pose pose, double walkAmount, State state, double time) {
        double walk = ease(state, walk(pose, walkAmount), time);
        double clear = clearance(geo, pose);
        return (float) Math.max(LEAST, Math.min(MOST, Math.max(walk, clear)));
    }
}
