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

import com.hexhaki.piece.Curves;
import com.hexhaki.piece.FemaleBody;

/**
 * A Grand Fleet piece laid on the wearer as the frame shows them (pure: the game draws what this returns, and the previews and tests run
 * the same code). The clothes follow the body exactly as Minecraft, PlayerAnimator and bendy-lib draw the skin under them:
 * <ul>
 *   <li>every quad is carried by its part as the part is posed this frame (ModelPart's own order: moved to its pivot, turned Z, Y, X,
 *       scaled), so a vanilla walk, a crouch, a swing and every PlayerAnimator clip move the clothes with the limbs;</li>
 *   <li>the torso's clothes bend with the torso's mesh (bendy-lib's own fold: the upper half turned about the middle of the torso by the
 *       torso's and the body's bend, the two halves meeting in a mitre), and both arms' clothes are turned with the upper body by the
 *       body's bend, as PlayerAnimator turns the skin's arms and head;</li>
 *   <li>a sleeve or a trouser leg folds at the elbow or the knee with the limb's own bend (the same fold on the limb's box);</li>
 *   <li>on a woman, the front of the torso's clothes is carried over her bust (FemaleBody's wedge, its tip bouncing as hers does) and,
 *       while she is carrying, over her belly (FemaleFigure's profile), the cloth keeping its thickness, the faces it crosses cut at
 *       every fold so the cloth takes the shape exactly;</li>
 *   <li>... and round her waist, her hips and her legs as they are drawn (piece/Curves), the faces cut where those change;</li>
 *   <li>the mantle (a coat's or a cape's hanging panels, empty sleeves and hem) turns about its own pivot by the pitch the pose gives
 *       ({@link MantleDrive}).</li>
 * </ul>
 * The armor layer draws without the body's bend on its matrices (PlayerAnimator leaves it out for armour), so every bend is applied
 * here. Out: corners in model pixels (the model's frame: y down from the top of the body), texture coordinates and normals, four
 * corners a face (a triangle repeats its last corner).
 */
public final class ClothDrape {
    /** Floats a corner: x, y, z, u, v, nx, ny, nz. */
    public static final int STRIDE = 8;
    /** Where the torso's clothes start to be carried over the bust or belly (model z), and from where they are carried fully. */
    public static final float FRONT_START = -1.0F;
    public static final float FRONT_FULL = -1.8F;
    /** Across the torso: carried fully this far out (model x), not at all past {@link #SIDE_END}. */
    public static final float SIDE_FULL = 4.5F;
    public static final float SIDE_END = 5.5F;
    /** The belly's sides (FemaleFigure.belly: 3.6 out), with the same fade. */
    public static final float BELLY_SIDE_FULL = 3.8F;
    public static final float BELLY_SIDE_END = 4.6F;

    private ClothDrape() {
    }

    /** What the frame shows: each part's pose, the bends, the wearer's build and the mantle's pitch. */
    public static final class Pose {
        /** Per part (ClothGeo.BODY to LEFT_LEG): x, y, z (pixels), xRot, yRot, zRot (radians), xScale, yScale, zScale. */
        public final float[][] part = new float[5][9];
        /** The body's bend (PlayerAnimator "body": axis, angle, radians): the torso's mesh and both arms. */
        public float bodyAxis;
        public float bodyBend;
        /** The torso's own bend (its mesh only). */
        public float torsoAxis;
        public float torsoBend;
        /** Per limb (right arm, left arm, right leg, left leg): axis, angle (radians). */
        public final float[][] limb = new float[4][2];
        /** The wearer's arms are three pixels wide (where an arm's box, and so its elbow's fold, is). */
        public boolean slim;
        /** A woman's bust, and where its tip is off its rest (pixels up, pixels to her left: FemaleFigure.sway). */
        public boolean female;
        public float bounce;
        public float aside;
        /** How full the bust is, of FemaleBody's own (npc/Build.chest). */
        public float full = 1.0F;
        /** How far she is carrying (0 to 1: the belly's swell). */
        public float swell;
        /** How much of a woman's curves the wearer has (0 to 1: piece/Curves). */
        public float curves;
        /** The mantle's pitch (degrees, + leans it back from the torso); NaN: the authored rest. */
        public float mantlePitch = Float.NaN;
        /**
         * Per part (ClothGeo.BODY to LEFT_LEG): left out of the frame, as the wearer's own part is (a power that takes a limb's place:
         * client/armor/ArmourFollowsBody).
         */
        public final boolean[] hidden = new boolean[5];

        public Pose() {
            this.rest(false);
        }

        /** The model's rest pose for a fit ({@code slim}: the arms' pivots half a pixel lower), nothing bent. */
        public Pose rest(boolean slim) {
            float[][] pivots = {{0, 0, 0}, {-5, slim ? 2.5F : 2.0F, 0}, {5, slim ? 2.5F : 2.0F, 0}, {-1.9F, 12, 0}, {1.9F, 12, 0}};
            for (int p = 0; p < 5; p++) {
                this.part[p][0] = pivots[p][0];
                this.part[p][1] = pivots[p][1];
                this.part[p][2] = pivots[p][2];
                this.part[p][3] = 0.0F;
                this.part[p][4] = 0.0F;
                this.part[p][5] = 0.0F;
                this.part[p][6] = 1.0F;
                this.part[p][7] = 1.0F;
                this.part[p][8] = 1.0F;
            }
            this.slim = slim;
            this.bodyAxis = 0.0F;
            this.bodyBend = 0.0F;
            this.torsoAxis = 0.0F;
            this.torsoBend = 0.0F;
            for (float[] l : this.limb) {
                l[0] = 0.0F;
                l[1] = 0.0F;
            }
            this.female = false;
            this.bounce = 0.0F;
            this.aside = 0.0F;
            this.full = 1.0F;
            this.swell = 0.0F;
            this.curves = 0.0F;
            this.mantlePitch = Float.NaN;
            java.util.Arrays.fill(this.hidden, false);
            return this;
        }

        /**
         * A woman player's build as client/render/FemalePlayers draws her (her legs wider and deeper by FemaleBody.HIPS and THIGHS, a
         * wide-armed skin's arms FemaleBody.ARMS as wide), set on the parts' scales whatever the armour model was handed.
         */
        public void shapeFemale(boolean wideArms) {
            for (int p = ClothGeo.RIGHT_LEG; p <= ClothGeo.LEFT_LEG; p++) {
                this.part[p][6] = FemaleBody.HIPS;
                this.part[p][8] = FemaleBody.THIGHS;
            }
            for (int p = ClothGeo.RIGHT_ARM; p <= ClothGeo.LEFT_ARM; p++) {
                this.part[p][6] = wideArms ? FemaleBody.ARMS : 1.0F;
            }
        }
    }

    /** A growable list of corners. */
    public static final class Out {
        public float[] data = new float[STRIDE * 4 * 256];
        public int corners;

        void ensure(int more) {
            int need = (this.corners + more) * STRIDE;
            if (need > this.data.length) {
                this.data = java.util.Arrays.copyOf(this.data, Math.max(need, this.data.length * 2));
            }
        }
    }

    // ------------------------------------------------------------------------------------------------ bendy-lib's fold, as a cuboid

    /**
     * A part's box as bendy-lib folds it: its middle, its direction (+1: Direction.UP, the far end of +y folds; -1: Direction.DOWN, the
     * top folds), the two end planes (model y) and the half height (signed as bendy-lib's).
     */
    record Box(float cx, float cy, float cz, int dir, float yMin, float yMax) {
        /** The fold of {@code p} (x, y, z in the part's frame) by {@code angle} about the axis turned {@code axis} from x. */
        void fold(float[] p, float axis, float angle) {
            if (Math.abs(angle) < 1.0E-4F) {
                return;
            }
            float dy = this.dir;
            // the axis: (cos a, 0, sin a), turned by the direction's rotation (Direction.DOWN: half a turn about x)
            float ax = (float) Math.cos(axis);
            float az = (float) Math.sin(axis) * (this.dir > 0 ? 1.0F : -1.0F);
            // the bend plane: normal (direction x axis) through the middle
            float nx = dy * az;
            float nz = -dy * ax;
            float nl = (float) Math.sqrt(nx * nx + nz * nz);
            nx /= nl;
            nz /= nl;
            boolean inverted = this.dir > 0;
            float bendDist = nx * (p[0] - this.cx) + nz * (p[2] - this.cz);
            if (inverted) {
                bendDist = -bendDist;
            }
            // the end planes: normal the direction; the base is the end that folds
            float fullSize = this.dir > 0 ? this.yMax - this.yMin : this.yMin - this.yMax;
            float half = fullSize / 2.0F;
            float aPlane = dy * (p[1] - this.yMax);
            float bPlane = dy * (p[1] - this.yMin);
            float base = inverted ? aPlane : bPlane;
            float other = inverted ? bPlane : aPlane;
            float s = (float) Math.tan(angle / 2.0) * bendDist;
            if (Math.abs(base) < Math.abs(other)) {
                p[1] += dy * (-base / half * s);
                rotate(p, this.cx, this.cy, this.cz, ax, 0.0F, az, angle);
            } else {
                p[1] += dy * (-other / half * s);
            }
        }
    }

    static final Box TORSO = new Box(0.0F, 6.0F, 0.0F, -1, 0.0F, 12.0F);
    static final Box LEG = new Box(0.0F, 6.0F, 0.0F, 1, 0.0F, 12.0F);

    /** An arm's box ({@code right}, {@code slim}: three pixels wide). */
    static Box arm(boolean right, boolean slim) {
        float x0 = right ? (slim ? -2.0F : -3.0F) : -1.0F;
        float w = slim ? 3.0F : 4.0F;
        return new Box(x0 + w / 2.0F, 4.0F, 0.0F, 1, -2.0F, 10.0F);
    }

    /** Rodrigues: {@code p} turned by {@code angle} about the unit axis (ax, ay, az) through (cx, cy, cz). */
    static void rotate(float[] p, float cx, float cy, float cz, float ax, float ay, float az, float angle) {
        float x = p[0] - cx;
        float y = p[1] - cy;
        float z = p[2] - cz;
        float c = (float) Math.cos(angle);
        float s = (float) Math.sin(angle);
        float t = 1.0F - c;
        float dot = ax * x + ay * y + az * z;
        float rx = x * c + (ay * z - az * y) * s + ax * dot * t;
        float ry = y * c + (az * x - ax * z) * s + ay * dot * t;
        float rz = z * c + (ax * y - ay * x) * s + az * dot * t;
        p[0] = rx + cx;
        p[1] = ry + cy;
        p[2] = rz + cz;
    }

    /** ModelPart.translateAndRotate on a point: scaled, turned X, Y, Z (rotationZYX), moved to the part's place. */
    public static void place(float[] p, float[] part) {
        float x = p[0] * part[6];
        float y = p[1] * part[7];
        float z = p[2] * part[8];
        float cx = (float) Math.cos(part[3]);
        float sx = (float) Math.sin(part[3]);
        float cy = (float) Math.cos(part[4]);
        float sy = (float) Math.sin(part[4]);
        float cz = (float) Math.cos(part[5]);
        float sz = (float) Math.sin(part[5]);
        // Rx
        float y1 = y * cx - z * sx;
        float z1 = y * sx + z * cx;
        // Ry
        float x2 = x * cy + z1 * sy;
        float z2 = -x * sy + z1 * cy;
        // Rz
        float x3 = x2 * cz - y1 * sz;
        float y3 = x2 * sz + y1 * cz;
        p[0] = x3 + part[0];
        p[1] = y3 + part[1];
        p[2] = z2 + part[2];
    }

    /** The inverse of {@link #place}. */
    public static void unplace(float[] p, float[] part) {
        float x = p[0] - part[0];
        float y = p[1] - part[1];
        float z = p[2] - part[2];
        float cx = (float) Math.cos(part[3]);
        float sx = (float) Math.sin(part[3]);
        float cy = (float) Math.cos(part[4]);
        float sy = (float) Math.sin(part[4]);
        float cz = (float) Math.cos(part[5]);
        float sz = (float) Math.sin(part[5]);
        float x1 = x * cz + y * sz;
        float y1 = -x * sz + y * cz;
        float x2 = x1 * cy - z * sy;
        float z2 = x1 * sy + z * cy;
        float y3 = y1 * cx + z2 * sx;
        float z3 = -y1 * sx + z2 * cx;
        p[0] = x2 / part[6];
        p[1] = y3 / part[7];
        p[2] = z3 / part[8];
    }

    /** The body's bend on an arm (PlayerAnimator's rotateMatrixStack): about the mid-torso, 6 pixels down, axis (cos -a, 0, sin -a). */
    static void bodyCarry(float[] p, Pose pose) {
        if (Math.abs(pose.bodyBend) < 1.0E-4F) {
            return;
        }
        rotate(p, 0.0F, 6.0F, 0.0F, (float) Math.cos(-pose.bodyAxis), 0.0F, (float) Math.sin(-pose.bodyAxis), pose.bodyBend);
    }

    /** A point of part {@code part} (its frame, before any fold) where the frame shows it, in model pixels. */
    public static void carry(float[] p, int part, Pose pose) {
        switch (part) {
            case ClothGeo.BODY -> {
                TORSO.fold(p, pose.torsoAxis + pose.bodyAxis, pose.torsoBend + pose.bodyBend);
                place(p, pose.part[ClothGeo.BODY]);
            }
            case ClothGeo.RIGHT_ARM, ClothGeo.LEFT_ARM -> {
                float[] limb = pose.limb[part - 1];
                arm(part == ClothGeo.RIGHT_ARM, pose.slim).fold(p, limb[0], limb[1]);
                place(p, pose.part[part]);
                bodyCarry(p, pose);
            }
            default -> {
                float[] limb = pose.limb[part - 1];
                LEG.fold(p, limb[0], limb[1]);
                place(p, pose.part[part]);
            }
        }
    }

    // ------------------------------------------------------------------------------------------------ the bust and the belly

    /** How far forward (pixels) the bust stands off the torso's front at height {@code y} (FemaleFigure.bust's). */
    public static float bust(float y, float bounce) {
        return (FemaleBody.BUST_FRONT - FemaleBody.BUST_OUT) * FemaleBody.bustAt(y, bounce);
    }

    /** How far forward the belly stands at height {@code y} with {@code swell} (FemaleBody.BELLY_PROFILE, family/Pregnancy.BELLY_OUT). */
    public static float belly(float y, float swell) {
        if (!(swell > 0.0F)) {
            return 0.0F;
        }
        float[][] profile = FemaleBody.BELLY_PROFILE;
        for (int i = 0; i + 1 < profile.length; i++) {
            if (y >= profile[i][0] && y <= profile[i + 1][0]) {
                float t = (y - profile[i][0]) / (profile[i + 1][0] - profile[i][0]);
                return (profile[i][1] + (profile[i + 1][1] - profile[i][1]) * t) * com.hexhaki.piece.family.Pregnancy.BELLY_OUT * swell;
            }
        }
        return 0.0F;
    }

    static float ramp(float a, float full, float end) {
        float d = Math.abs(a);
        return d <= full ? 1.0F : d >= end ? 0.0F : (end - d) / (end - full);
    }

    /** How far forward the torso's cloth at (x, y, z) is carried (pixels, toward -z): the bust or the belly, whichever stands out. */
    public static float swellAt(float x, float y, float z, Pose pose) {
        if (z >= FRONT_START) {
            return 0.0F;
        }
        float front = Math.min(1.0F, (FRONT_START - z) / (FRONT_START - FRONT_FULL));
        float bust = pose.female ? bust(y, pose.bounce) * pose.full * FemaleBody.bustAcross(x) * ramp(x, SIDE_FULL, SIDE_END) : 0.0F;
        float belly = belly(y, pose.swell) * ramp(x, BELLY_SIDE_FULL, BELLY_SIDE_END);
        return Math.max(bust, belly) * front;
    }

    /** How far to her left the torso's cloth there goes with the bust under it. */
    public static float asideAt(float x, float y, float z, Pose pose) {
        if (!pose.female || pose.aside == 0.0F || z >= FRONT_START) {
            return 0.0F;
        }
        float front = Math.min(1.0F, (FRONT_START - z) / (FRONT_START - FRONT_FULL));
        return pose.aside * bust(y, pose.bounce) / (FemaleBody.BUST_FRONT - FemaleBody.BUST_OUT) * ramp(x, SIDE_FULL, SIDE_END) * front;
    }

    // ------------------------------------------------------------------------------------------------ the whole piece

    /** The piece laid on the pose into {@code out} (cleared first). */
    public static void build(ClothGeo geo, Pose pose, Out out) {
        out.corners = 0;
        float pitch = Float.isNaN(pose.mantlePitch) ? geo.mantleRest : pose.mantlePitch;
        boolean shaped = pose.female || pose.swell > 0.0F;
        float[] waist = pose.curves > 0.0F ? Curves.heights(true) : null;
        float[] thigh = pose.curves > 0.0F ? Curves.heights(false) : null;
        float[] cuts = shaped ? cuts(pose) : null;
        float[][] poly = new float[16][5];
        float[] p = new float[3];
        for (int q = 0; q < geo.quads(); q++) {
            if (geo.winding[q] == 0) {
                continue; // a face with no area draws nothing
            }
            int part = geo.part[q];
            if (part >= 0 && pose.hidden[part]) {
                continue;
            }
            int n = 4;
            for (int k = 0; k < 4; k++) {
                poly[k][0] = geo.pos[q * 12 + k * 3];
                poly[k][1] = geo.pos[q * 12 + k * 3 + 1];
                poly[k][2] = geo.pos[q * 12 + k * 3 + 2];
                poly[k][3] = geo.uv[q * 8 + k * 2];
                poly[k][4] = geo.uv[q * 8 + k * 2 + 1];
            }
            if (geo.mantle[q] && geo.mantlePivot != null) {
                float[] mp = geo.mantlePivot;
                float angle = (float) Math.toRadians(pitch);
                for (int k = 0; k < 4; k++) {
                    p[0] = poly[k][0];
                    p[1] = poly[k][1];
                    p[2] = poly[k][2];
                    rotate(p, mp[0], mp[1], mp[2], 1.0F, 0.0F, 0.0F, angle);
                    poly[k][0] = p[0];
                    poly[k][1] = p[1];
                    poly[k][2] = p[2];
                }
            }
            // what hangs free of the body keeps its own cut
            float much = geo.mantle[q] || part == ClothGeo.RIGHT_ARM || part == ClothGeo.LEFT_ARM ? 0.0F : pose.curves;
            boolean bent = part != ClothGeo.BODY && Math.abs(pose.limb[part - 1][1]) > 1.0E-4F && spans(poly, n, kneeLine(part, pose));
            if (part == ClothGeo.BODY && shaped && reaches(poly, n, cuts)) {
                emitShaped(poly, geo.winding[q], pose, cuts, much > 0.0F ? waist : NONE, much, out);
            } else if (much > 0.0F && spansAny(poly, n, part == ClothGeo.BODY ? waist : thigh)) {
                float[] lines = part == ClothGeo.BODY ? waist : thigh;
                if (bent) {
                    lines = java.util.Arrays.copyOf(lines, lines.length + 1);
                    lines[lines.length - 1] = kneeLine(part, pose);
                }
                emitFolded(poly, n, part, geo.winding[q], pose, lines, much, out);
            } else if (bent) {
                emitFolded(poly, n, part, geo.winding[q], pose, new float[] {kneeLine(part, pose)}, much, out);
            } else {
                emit(poly, n, part, geo.winding[q], pose, much, out, false);
            }
        }
    }

    /** The heights and widths the torso's front folds at (the bust's profile; the belly's; the sides' fades). */
    static float[] cuts(Pose pose) {
        float[] ys = new float[pose.female ? FemaleBody.BUST_POINTS : 0];
        if (pose.female) {
            float[][] profile = FemaleBody.bustProfile(pose.bounce);
            for (int i = 0; i < ys.length; i++) {
                ys[i] = profile[i][0];
            }
        }
        float[] belly = new float[0];
        if (pose.swell > 0.0F) {
            float[][] profile = FemaleBody.BELLY_PROFILE;
            belly = new float[profile.length];
            for (int i = 0; i < profile.length; i++) {
                belly[i] = profile[i][0];
            }
        }
        float[] xs = pose.swell > 0.0F ? new float[] {-SIDE_END, -SIDE_FULL, -BELLY_SIDE_END, -BELLY_SIDE_FULL, BELLY_SIDE_FULL, BELLY_SIDE_END,
            SIDE_FULL, SIDE_END} : new float[] {-SIDE_END, -SIDE_FULL, SIDE_FULL, SIDE_END};
        if (pose.female) { // and where the bust's sides round off
            float[][] across = FemaleBody.BUST_ACROSS;
            int had = xs.length;
            xs = java.util.Arrays.copyOf(xs, had + across.length);
            for (int i = 0; i < across.length; i++) {
                xs[had + i] = across[i][0];
            }
        }
        float[] out = new float[1 + ys.length + belly.length + xs.length];
        out[0] = ys.length + belly.length;
        System.arraycopy(ys, 0, out, 1, ys.length);
        System.arraycopy(belly, 0, out, 1 + ys.length, belly.length);
        System.arraycopy(xs, 0, out, 1 + ys.length + belly.length, xs.length);
        return out;
    }

    /** Does the face reach where the front is carried (ahead of FRONT_START, within the swell's heights and widths)? */
    static boolean reaches(float[][] poly, int n, float[] cuts) {
        int ny = (int) cuts[0];
        if (ny == 0) {
            return false;
        }
        float yLo = Float.MAX_VALUE;
        float yHi = -Float.MAX_VALUE;
        for (int i = 1; i <= ny; i++) {
            yLo = Math.min(yLo, cuts[i]);
            yHi = Math.max(yHi, cuts[i]);
        }
        float minY = Float.MAX_VALUE;
        float maxY = -Float.MAX_VALUE;
        float minZ = Float.MAX_VALUE;
        float minX = Float.MAX_VALUE;
        float maxX = -Float.MAX_VALUE;
        for (int k = 0; k < n; k++) {
            minX = Math.min(minX, poly[k][0]);
            maxX = Math.max(maxX, poly[k][0]);
            minY = Math.min(minY, poly[k][1]);
            maxY = Math.max(maxY, poly[k][1]);
            minZ = Math.min(minZ, poly[k][2]);
        }
        return minZ < FRONT_START && maxY > yLo && minY < yHi && maxX > -SIDE_END && minX < SIDE_END;
    }

    /** Where a sleeve or a trouser leg folds (its part's frame, pixels down): the elbow or the knee, the middle of the limb's box. */
    static float kneeLine(int part, Pose pose) {
        return part == ClothGeo.RIGHT_ARM || part == ClothGeo.LEFT_ARM ? arm(part == ClothGeo.RIGHT_ARM, pose.slim).cy() : LEG.cy();
    }

    private static final float[] NONE = {};

    /** Whether a face reaches across any of the heights {@code ys}. */
    static boolean spansAny(float[][] poly, int n, float[] ys) {
        for (float y : ys) {
            if (spans(poly, n, y)) {
                return true;
            }
        }
        return false;
    }

    /** Whether a face reaches across height {@code y} (some corner above it, some below). */
    static boolean spans(float[][] poly, int n, float y) {
        return spans(poly, n, 1, y);
    }

    /** ... across the plane {@code axis} = {@code y}. */
    static boolean spans(float[][] poly, int n, int axis, float y) {
        boolean above = false;
        boolean below = false;
        for (int k = 0; k < n; k++) {
            above |= poly[k][axis] < y - 1.0E-4F;
            below |= poly[k][axis] > y + 1.0E-4F;
        }
        return above && below;
    }

    /**
     * A sleeve's or a trouser leg's face that reaches across the elbow or the knee, cut there into the piece above and the piece below
     * before it is folded: folded at its corners alone, a face from the hip to the ankle would stay a straight slab while the skin under
     * it bends at the knee (the leg showing through); cut, each half follows its own half of the limb, as the skin's box does. So is any
     * face across the heights a woman's waist, hips or legs change at ({@code lines}: all of them it is cut at).
     */
    static void emitFolded(float[][] quad, int n, int part, int winding, Pose pose, float[] lines, float much, Out out) {
        float[][] face = new float[n][];
        for (int k = 0; k < n; k++) {
            face[k] = quad[k].clone();
        }
        java.util.List<float[][]> pieces = new java.util.ArrayList<>();
        pieces.add(face);
        for (float line : lines) {
            if (spans(quad, n, line)) {
                pieces = cut(pieces, 1, line);
            }
        }
        for (float[][] piece : pieces) {
            for (int k = 1; k + 1 < piece.length; k++) {
                float[][] tri = {piece[0], piece[k], piece[k + 1], piece[k + 1]};
                emit(tri, 4, part, winding, pose, much, out, true);
            }
        }
    }

    /** Every one of {@code pieces} cut by the plane {@code axis} = {@code at}. */
    private static java.util.List<float[][]> cut(java.util.List<float[][]> pieces, int axis, float at) {
        java.util.List<float[][]> next = new java.util.ArrayList<>();
        for (float[][] piece : pieces) {
            split(piece, axis, at, next);
        }
        return next;
    }

    /** A torso face cut at every fold of the swell and where the waist changes ({@code waist}), each piece carried forward, then laid on the pose. */
    static void emitShaped(float[][] quad, int winding, Pose pose, float[] cuts, float[] waist, float much, Out out) {
        java.util.List<float[][]> pieces = new java.util.ArrayList<>();
        float[][] first = new float[4][];
        for (int k = 0; k < 4; k++) {
            first[k] = quad[k].clone();
        }
        pieces.add(first);
        int ny = (int) cuts[0];
        for (int i = 1; i < cuts.length; i++) {
            int axis = i <= ny ? 1 : 0;
            if (!spans(quad, 4, axis, cuts[i])) {
                continue; // all of the face on one side of it
            }
            pieces = cut(pieces, axis, cuts[i]);
        }
        for (float y : waist) {
            if (spans(quad, 4, y)) {
                pieces = cut(pieces, 1, y);
            }
        }
        for (float[][] cut : pieces) {
            // the pieces share corners: each carried forward once, into a piece of its own
            float[][] piece = new float[cut.length][];
            for (int k = 0; k < cut.length; k++) {
                piece[k] = cut[k].clone();
                piece[k][0] += asideAt(cut[k][0], cut[k][1], cut[k][2], pose);
                piece[k][2] -= swellAt(cut[k][0], cut[k][1], cut[k][2], pose);
            }
            // a convex piece as a fan of triangles, each a face of its own
            for (int k = 1; k + 1 < piece.length; k++) {
                float[][] tri = {piece[0], piece[k], piece[k + 1], piece[k + 1]};
                emit(tri, 4, ClothGeo.BODY, winding, pose, much, out, true);
            }
        }
    }

    /** {@code poly} (corners x, y, z, u, v) cut by the plane {@code axis} = {@code at}: the pieces (each with 3 corners or more) into {@code out}. */
    static void split(float[][] poly, int axis, float at, java.util.List<float[][]> out) {
        java.util.List<float[]> below = new java.util.ArrayList<>();
        java.util.List<float[]> above = new java.util.ArrayList<>();
        int n = poly.length;
        for (int k = 0; k < n; k++) {
            float[] a = poly[k];
            float[] b = poly[(k + 1) % n];
            float da = a[axis] - at;
            float db = b[axis] - at;
            if (da <= 0.0F) {
                below.add(a);
            }
            if (da >= 0.0F) {
                above.add(a);
            }
            if ((da < 0.0F && db > 0.0F) || (da > 0.0F && db < 0.0F)) {
                float t = da / (da - db);
                float[] c = new float[5];
                for (int j = 0; j < 5; j++) {
                    c[j] = a[j] + (b[j] - a[j]) * t;
                }
                below.add(c);
                above.add(c);
            }
        }
        if (below.size() >= 3 && area(below, axis) > 1.0E-6F) {
            out.add(below.toArray(new float[0][]));
        }
        if (above.size() >= 3 && area(above, axis) > 1.0E-6F) {
            out.add(above.toArray(new float[0][]));
        }
    }

    /** Twice the area of a polygon (any orientation). */
    static float area(java.util.List<float[]> poly, int axis) {
        float sx = 0.0F;
        float sy = 0.0F;
        float sz = 0.0F;
        for (int k = 1; k + 1 < poly.size(); k++) {
            float[] a = poly.get(0);
            float[] b = poly.get(k);
            float[] c = poly.get(k + 1);
            float ux = b[0] - a[0];
            float uy = b[1] - a[1];
            float uz = b[2] - a[2];
            float vx = c[0] - a[0];
            float vy = c[1] - a[1];
            float vz = c[2] - a[2];
            sx += uy * vz - uz * vy;
            sy += uz * vx - ux * vz;
            sz += ux * vy - uy * vx;
        }
        return (float) Math.sqrt(sx * sx + sy * sy + sz * sz);
    }

    /** One face (4 corners, the last repeated for a triangle) carried by its part and written out, its normal from where it lands. */
    static void emit(float[][] face, int n, int part, int winding, Pose pose, float much, Out out, boolean triangle) {
        out.ensure(4);
        float[] p = new float[3];
        int at = out.corners * STRIDE;
        for (int k = 0; k < 4; k++) {
            p[0] = face[k][0];
            p[1] = face[k][1];
            p[2] = face[k][2];
            if (much > 0.0F && part == ClothGeo.BODY) {
                Curves.torso(p, much);
            } else if (much > 0.0F) {
                Curves.leg(p, part == ClothGeo.RIGHT_LEG, much);
            }
            carry(p, part, pose);
            out.data[at + k * STRIDE] = p[0];
            out.data[at + k * STRIDE + 1] = p[1];
            out.data[at + k * STRIDE + 2] = p[2];
            out.data[at + k * STRIDE + 3] = face[k][3];
            out.data[at + k * STRIDE + 4] = face[k][4];
        }
        // the normal: (c2 - c0) x (c3 - c1) for a quad, (c1 - c0) x (c2 - c0) for a triangle, by the face's own winding
        float[] d = out.data;
        int c0 = at;
        int c1 = at + STRIDE;
        int c2 = at + 2 * STRIDE;
        int c3 = at + 3 * STRIDE;
        float ax;
        float ay;
        float az;
        float bx;
        float by;
        float bz;
        if (triangle) {
            ax = d[c1] - d[c0];
            ay = d[c1 + 1] - d[c0 + 1];
            az = d[c1 + 2] - d[c0 + 2];
            bx = d[c2] - d[c0];
            by = d[c2 + 1] - d[c0 + 1];
            bz = d[c2 + 2] - d[c0 + 2];
        } else {
            ax = d[c2] - d[c0];
            ay = d[c2 + 1] - d[c0 + 1];
            az = d[c2 + 2] - d[c0 + 2];
            bx = d[c3] - d[c1];
            by = d[c3 + 1] - d[c1 + 1];
            bz = d[c3 + 2] - d[c1 + 2];
        }
        float nx = ay * bz - az * by;
        float ny = az * bx - ax * bz;
        float nz = ax * by - ay * bx;
        float len = (float) Math.sqrt(nx * nx + ny * ny + nz * nz);
        if (len < 1.0E-7F) {
            return; // folded to nothing: drawn as nothing
        }
        float scale = winding / len;
        for (int k = 0; k < 4; k++) {
            d[at + k * STRIDE + 5] = nx * scale;
            d[at + k * STRIDE + 6] = ny * scale;
            d[at + k * STRIDE + 7] = nz * scale;
        }
        out.corners += 4;
    }
}
