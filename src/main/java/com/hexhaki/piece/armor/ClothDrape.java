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
        /** Corners between two steps. */
        private float[] scratch = new float[0];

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
            if (Math.abs(angle) >= FLAT) {
                new Fold(this, axis, angle).put(p, 0);
            }
        }
    }

    /** A bend smaller than this (radians) is none. */
    static final float FLAT = 1.0E-4F;

    /** One fold of a box, worked out once for all the corners it carries. */
    private static final class Fold {
        private final Box box;
        private final float ax;
        private final float az;
        private final float nx;
        private final float nz;
        private final float half;
        private final float tan;
        private final float cos;
        private final float sin;

        Fold(Box box, float axis, float angle) {
            this.box = box;
            // the axis: (cos a, 0, sin a), turned by the direction's rotation (Direction.DOWN: half a turn about x)
            this.ax = (float) Math.cos(axis);
            this.az = (float) Math.sin(axis) * (box.dir > 0 ? 1.0F : -1.0F);
            // the bend plane: normal (direction x axis) through the middle
            float x = box.dir * this.az;
            float z = -box.dir * this.ax;
            float l = (float) Math.sqrt(x * x + z * z);
            this.nx = x / l;
            this.nz = z / l;
            // the end planes: normal the direction; the base is the end that folds
            this.half = (box.dir > 0 ? box.yMax - box.yMin : box.yMin - box.yMax) / 2.0F;
            this.tan = (float) Math.tan(angle / 2.0);
            this.cos = (float) Math.cos(angle);
            this.sin = (float) Math.sin(angle);
        }

        /** The corner at {@code i} of {@code p} folded. */
        void put(float[] p, int i) {
            float dy = this.box.dir;
            boolean inverted = this.box.dir > 0;
            float bendDist = this.nx * (p[i] - this.box.cx) + this.nz * (p[i + 2] - this.box.cz);
            if (inverted) {
                bendDist = -bendDist;
            }
            float aPlane = dy * (p[i + 1] - this.box.yMax);
            float bPlane = dy * (p[i + 1] - this.box.yMin);
            float base = inverted ? aPlane : bPlane;
            float other = inverted ? bPlane : aPlane;
            float s = this.tan * bendDist;
            if (Math.abs(base) < Math.abs(other)) {
                p[i + 1] += dy * (-base / this.half * s);
                turn(p, i, this.box.cx, this.box.cy, this.box.cz, this.ax, 0.0F, this.az, this.cos, this.sin);
            } else {
                p[i + 1] += dy * (-other / this.half * s);
            }
        }
    }

    /** {@code p} (the torso's frame, model pixels) where a torso bent by {@code angle} about {@code axis} has it (radians, the torso's and the body's together). */
    public static void stoop(float[] p, float axis, float angle) {
        TORSO.fold(p, axis, angle);
    }

    /** The direction {@code n} of a face whose middle is at height {@code y} of the torso, turned as that bend turns the torso's upper half. */
    public static void lean(float[] n, float y, float axis, float angle) {
        if (y < TORSO.cy && Math.abs(angle) >= FLAT) {
            turn(n, 0, 0.0F, 0.0F, 0.0F, (float) Math.cos(axis), 0.0F, -(float) Math.sin(axis), (float) Math.cos(angle), (float) Math.sin(angle));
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
        turn(p, 0, cx, cy, cz, ax, ay, az, (float) Math.cos(angle), (float) Math.sin(angle));
    }

    /** ... the corner at {@code i} of {@code p}, by the angle whose cosine is {@code c} and sine {@code s}. */
    private static void turn(float[] p, int i, float cx, float cy, float cz, float ax, float ay, float az, float c, float s) {
        float x = p[i] - cx;
        float y = p[i + 1] - cy;
        float z = p[i + 2] - cz;
        float t = 1.0F - c;
        float dot = ax * x + ay * y + az * z;
        p[i] = x * c + (ay * z - az * y) * s + ax * dot * t + cx;
        p[i + 1] = y * c + (az * x - ax * z) * s + ay * dot * t + cy;
        p[i + 2] = z * c + (ax * y - ay * x) * s + az * dot * t + cz;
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

    /**
     * The way from a part's own frame to where the pose has it, worked out once for all that is laid on that part (jewel/JewelMesh): the fold of
     * a bent torso, elbow or knee, the part's place, and the body's bend on the head and the arms.
     */
    public static final class Way {
        private final float[] m = new float[16];
        private final Fold fold;

        /** ... of {@code part} (ClothGeo.BODY to LEFT_LEG). */
        public Way(Pose pose, int part) {
            part(pose, part, this.m);
            boolean torso = part == ClothGeo.BODY;
            float axis = torso ? pose.torsoAxis + pose.bodyAxis : pose.limb[part - 1][0];
            float angle = torso ? pose.torsoBend + pose.bodyBend : pose.limb[part - 1][1];
            Box box = torso ? TORSO : part >= ClothGeo.RIGHT_LEG ? LEG : arm(part == ClothGeo.RIGHT_ARM, pose.slim);
            this.fold = Math.abs(angle) < FLAT ? null : new Fold(box, axis, angle);
        }

        /** ... of the head, posed {@code head} (as {@link Pose#part} has a part). */
        public Way(Pose pose, float[] head) {
            part(pose, head, true, this.m);
            this.fold = null;
        }

        /** The corner at {@code i} of {@code p} (model pixels) carried. */
        public void put(float[] p, int i) {
            if (this.fold != null) {
                this.fold.put(p, i);
            }
            float x = p[i];
            float y = p[i + 1];
            float z = p[i + 2];
            p[i] = this.m[0] * x + this.m[1] * y + this.m[2] * z + this.m[3];
            p[i + 1] = this.m[4] * x + this.m[5] * y + this.m[6] * z + this.m[7];
            p[i + 2] = this.m[8] * x + this.m[9] * y + this.m[10] * z + this.m[11];
        }

        /** The direction ({@code x}, {@code y}, {@code z}) out in the model, as the part's own frame has it (of any length; a part's scale left out of it). */
        public double[] into(double x, double y, double z) {
            double[] out = new double[3];
            for (int c = 0; c < 3; c++) {
                double l = Math.sqrt(this.m[c] * this.m[c] + this.m[4 + c] * this.m[4 + c] + this.m[8 + c] * this.m[8 + c]);
                out[c] = (this.m[c] * x + this.m[4 + c] * y + this.m[8 + c] * z) / Math.max(1.0E-6, l);
            }
            return out;
        }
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

    /*
     * A crowd in uniform is drawn every frame, so nothing is worked out twice. A piece goes through three steps, each kept for as long as
     * what it depends on stays the same:
     *   Cut    its faces cut where the wearer's shape can fold them, and all that is known of a corner beforehand; for every wearer alike
     *          (ClothGeo.cuts), the front of a woman's top once for each thirty-second of a pixel the tip of her bust can stand at;
     *   Layer  the cut faces in one wearer's shape: carried over the bust or the belly, drawn in at the waist, folded at elbow, knee and
     *          torso. The front of a top is a layer of its own: a walk moves only that;
     *   lay    each part's faces set where the part is this frame, by one matrix a part.
     */

    /** What a corner of a {@link Cut} is known by: its place, its paint, how much of the bust, of its shift aside and of the belly it takes, and what the curves do there. */
    private static final int KNOWN = 10;
    /** The steps (model pixels) of a bust's rise a top's front is cut for. */
    static final float RISE_STEP = 0.03125F;
    /** How many cuts of one piece are kept. */
    static final int MOST_CUTS = 192;

    /** A piece's faces (convex, three corners or more), cut where a shape folds them. */
    static final class Cut {
        int faces;
        /** Where each face's corners begin; one more, the end. */
        int[] start = new int[65];
        /** Per face: its part, its winding, whether its pieces are drawn as a fan (cut) or as the one quad it was, and what is done to it. */
        byte[] part = new byte[64];
        byte[] winding = new byte[64];
        boolean[] fan = new boolean[64];
        boolean[] swells = new boolean[64];
        boolean[] curves = new boolean[64];
        boolean[] mantle = new boolean[64];
        float[] corner = new float[KNOWN * 256];

        void add(float[][] poly, int n, int part, int winding, boolean fan, boolean swells, boolean curves, boolean mantle) {
            int f = this.faces;
            if (f == this.part.length) {
                int more = f * 2;
                this.start = java.util.Arrays.copyOf(this.start, more + 1);
                this.part = java.util.Arrays.copyOf(this.part, more);
                this.winding = java.util.Arrays.copyOf(this.winding, more);
                this.fan = java.util.Arrays.copyOf(this.fan, more);
                this.swells = java.util.Arrays.copyOf(this.swells, more);
                this.curves = java.util.Arrays.copyOf(this.curves, more);
                this.mantle = java.util.Arrays.copyOf(this.mantle, more);
            }
            int at = this.start[f] * KNOWN;
            if (at + n * KNOWN > this.corner.length) {
                this.corner = java.util.Arrays.copyOf(this.corner, Math.max(at + n * KNOWN, this.corner.length * 2));
            }
            float[] one = new float[3];
            for (int k = 0; k < n; k++, at += KNOWN) {
                float[] c = this.corner;
                float x = poly[k][0];
                float y = poly[k][1];
                float z = poly[k][2];
                System.arraycopy(poly[k], 0, c, at, 5);
                if (swells && z < FRONT_START) {
                    float front = Math.min(1.0F, (FRONT_START - z) / (FRONT_START - FRONT_FULL));
                    float side = ramp(x, SIDE_FULL, SIDE_END);
                    c[at + 5] = FemaleBody.bustAcross(x) * side * front;
                    c[at + 6] = side * front;
                    c[at + 7] = belly(y, 1.0F) * ramp(x, BELLY_SIDE_FULL, BELLY_SIDE_END) * front;
                }
                if (curves) {
                    one[0] = part != ClothGeo.BODY && x < 0.0F ? -1.0F : 1.0F;
                    one[1] = y;
                    one[2] = 1.0F;
                    if (part == ClothGeo.BODY) {
                        Curves.torso(one, 1.0);
                    } else {
                        Curves.leg(one, part == ClothGeo.RIGHT_LEG, 1.0);
                    }
                    c[at + 8] = Math.abs(one[0]) - 1.0F;
                    c[at + 9] = one[2] - 1.0F;
                }
            }
            this.part[f] = (byte) part;
            this.winding[f] = (byte) winding;
            this.fan[f] = fan;
            this.swells[f] = swells;
            this.curves[f] = curves;
            this.mantle[f] = mantle;
            this.start[++this.faces] = at / KNOWN;
        }
    }

    /** Whether limb {@code limb} (0 to 3) is folded this frame. */
    private static boolean bent(Pose pose, int limb) {
        return Math.abs(pose.limb[limb][1]) > FLAT;
    }

    /** Whether the torso is folded at its middle this frame. */
    private static boolean stooped(Pose pose) {
        return Math.abs(pose.torsoBend + pose.bodyBend) >= FLAT;
    }

    /** The cut of {@code geo} for this pose: the front of a shaped top ({@code front}), or all else of it. */
    private static Cut cut(ClothGeo geo, Pose pose, boolean front) {
        boolean shaped = pose.female || pose.swell > 0.0F;
        int key = (front ? 1 : 0) | (pose.female ? 2 : 0) | (pose.swell > 0.0F ? 4 : 0) | (pose.curves > 0.0F ? 8 : 0)
            | (stooped(pose) ? 256 : 0);
        int step = 0;
        if (front) {
            step = pose.female ? Math.round(pose.bounce / RISE_STEP) : 0;
            key |= step + 1024 << 9;
        } else {
            for (int limb = 0; limb < 4; limb++) {
                key |= bent(pose, limb) ? 16 << limb : 0;
            }
        }
        Cut kept = geo.cuts.get(key);
        if (kept != null) {
            return kept;
        }
        Cut out = new Cut();
        float[] cuts = shaped ? cuts(pose, step * RISE_STEP) : null;
        float[] waist = pose.curves > 0.0F ? Curves.heights(true) : NONE;
        float[] thigh = pose.curves > 0.0F ? Curves.heights(false) : NONE;
        float[][] poly = new float[4][5];
        for (int q = 0; q < geo.quads(); q++) {
            if (geo.winding[q] == 0) {
                continue; // a face with no area draws nothing
            }
            int part = geo.part[q];
            for (int k = 0; k < 4; k++) {
                System.arraycopy(geo.pos, q * 12 + k * 3, poly[k], 0, 3);
                System.arraycopy(geo.uv, q * 8 + k * 2, poly[k], 3, 2);
            }
            // what hangs free of the body keeps its own cut, and hangs behind the bust's reach
            boolean mantle = geo.mantle[q] && geo.mantlePivot != null;
            boolean curves = pose.curves > 0.0F && !geo.mantle[q] && part != ClothGeo.RIGHT_ARM && part != ClothGeo.LEFT_ARM;
            boolean swells = shaped && part == ClothGeo.BODY && !mantle && reaches(poly, 4, cuts);
            if (swells != front) {
                continue;
            }
            java.util.List<float[][]> pieces = new java.util.ArrayList<>();
            pieces.add(new float[][] {poly[0].clone(), poly[1].clone(), poly[2].clone(), poly[3].clone()});
            if (swells) {
                int ny = (int) cuts[0];
                for (int i = 1; i < cuts.length; i++) {
                    pieces = cut(pieces, poly, i <= ny ? 1 : 0, cuts[i]);
                }
            }
            if (curves) {
                for (float y : part == ClothGeo.BODY ? waist : thigh) {
                    pieces = cut(pieces, poly, 1, y);
                }
            }
            if (part == ClothGeo.BODY ? stooped(pose) : bent(pose, part - 1)) {
                // a face from the hip to the ankle, or from the shoulders to the belt, folded at its corners alone would stay a straight
                // slab while the skin under it bends at the knee or the waist and comes out through it: cut there, each half follows its
                // own half of the limb or the torso, as the skin's box does
                pieces = cut(pieces, poly, 1, part == ClothGeo.BODY ? TORSO.cy() : kneeLine(part, pose));
            }
            boolean fan = swells || pieces.size() > 1;
            for (float[][] piece : pieces) {
                out.add(piece, piece.length, part, geo.winding[q], fan, swells, curves, mantle);
            }
        }
        if (geo.cuts.size() >= MOST_CUTS) {
            geo.cuts.clear();
        }
        geo.cuts.put(key, out);
        return out;
    }

    /** {@code pieces} of the face {@code of} cut at {@code axis} = {@code at}, if it reaches across there. */
    private static java.util.List<float[][]> cut(java.util.List<float[][]> pieces, float[][] of, int axis, float at) {
        return spans(of, 4, axis, at) ? cut(pieces, axis, at) : pieces;
    }

    /** Cut faces in one wearer's shape, in the frame of the part each is on: four corners a face, the last one twice for a triangle. */
    private static final class Layer {
        private Cut cut;
        /** The shape they are in. */
        private float[] shape = new float[0];
        private float[] asked = new float[0];
        private int faces;
        private byte[] part = new byte[0];
        private float[] at = new float[0];
        private float[] uv = new float[0];
        private float[] normal = new float[0];
        /** The cut's corners as shaped, while they are being made into faces (Out's scratch). */
        private float[] shaped;

        /** The faces of {@code cut} brought into the pose's shape, unless they are in it already. */
        void fit(ClothGeo geo, Cut cut, Pose pose, boolean front, Out out) {
            float[] now = this.asked.length == 0 ? this.asked = new float[front ? 8 : 12] : this.asked;
            int i = 0;
            now[i++] = pose.curves;
            now[i++] = pose.torsoAxis + pose.bodyAxis;
            now[i++] = pose.torsoBend + pose.bodyBend;
            if (front) {
                now[i++] = pose.female ? pose.bounce : 0.0F;
                now[i++] = pose.female ? pose.aside : 0.0F;
                now[i++] = pose.female ? pose.full : 0.0F;
                now[i++] = pose.swell;
            } else {
                now[i++] = geo.mantlePivot == null ? 0.0F : Float.isNaN(pose.mantlePitch) ? geo.mantleRest : pose.mantlePitch;
                for (float[] limb : pose.limb) {
                    now[i++] = limb[0];
                    now[i++] = limb[1];
                }
            }
            if (cut == this.cut && java.util.Arrays.equals(now, this.shape)) {
                return;
            }
            this.cut = cut;
            this.asked = this.shape.length == now.length ? this.shape : new float[now.length];
            this.shape = now;
            int corners = cut.start[cut.faces];
            if (out.scratch.length < corners * 3) {
                out.scratch = new float[corners * 3];
            }
            this.shaped = out.scratch;
            this.shape(geo, pose, now[3]);
            this.faces();
            this.shaped = null;
        }

        private void shape(ClothGeo geo, Pose pose, float pitch) {
            Cut c = this.cut;
            float[] to = this.shaped;
            Fold[] folds = new Fold[5];
            if (stooped(pose)) {
                folds[ClothGeo.BODY] = new Fold(TORSO, pose.torsoAxis + pose.bodyAxis, pose.torsoBend + pose.bodyBend);
            }
            for (int limb = 0; limb < 4; limb++) {
                if (Math.abs(pose.limb[limb][1]) >= FLAT) {
                    folds[limb + 1] = new Fold(limb < 2 ? arm(limb == 0, pose.slim) : LEG, pose.limb[limb][0], pose.limb[limb][1]);
                }
            }
            float[][] down = pose.female ? FemaleBody.bustProfile(pose.bounce) : null;
            float deep = FemaleBody.BUST_FRONT - FemaleBody.BUST_OUT;
            float much = pose.curves;
            float cos = (float) Math.cos(Math.toRadians(pitch));
            float sin = (float) Math.sin(Math.toRadians(pitch));
            for (int f = 0; f < c.faces; f++) {
                Fold fold = folds[c.part[f]];
                boolean swells = c.swells[f];
                boolean curves = c.curves[f];
                for (int k = c.start[f]; k < c.start[f + 1]; k++) {
                    int from = k * KNOWN;
                    int at = k * 3;
                    float x = c.corner[from];
                    float y = c.corner[from + 1];
                    float z = c.corner[from + 2];
                    if (swells) {
                        float out = down == null ? 0.0F : outAt(down, y);
                        x += pose.aside * out * c.corner[from + 6];
                        z -= Math.max(deep * out * pose.full * c.corner[from + 5], pose.swell * c.corner[from + 7]);
                    }
                    if (curves) {
                        x *= 1.0F + much * c.corner[from + 8];
                        z *= 1.0F + much * c.corner[from + 9];
                    }
                    to[at] = x;
                    to[at + 1] = y;
                    to[at + 2] = z;
                    if (c.mantle[f]) {
                        turn(to, at, geo.mantlePivot[0], geo.mantlePivot[1], geo.mantlePivot[2], 1.0F, 0.0F, 0.0F, cos, sin);
                    }
                    if (fold != null) {
                        fold.put(to, at);
                    }
                }
            }
        }

        /** The faces as they are drawn: a flat piece of four corners as one, any other as a fan of triangles, each with its own normal. */
        private void faces() {
            Cut c = this.cut;
            int most = 0;
            for (int f = 0; f < c.faces; f++) {
                most += c.fan[f] ? c.start[f + 1] - c.start[f] - 2 : 1;
            }
            if (this.part.length < most) {
                this.part = new byte[most];
                this.at = new float[most * 12];
                this.uv = new float[most * 8];
                this.normal = new float[most * 3];
            }
            this.faces = 0;
            for (int f = 0; f < c.faces; f++) {
                int a = c.start[f];
                int n = c.start[f + 1] - a;
                if (!c.fan[f]) {
                    this.face(f, a, a + 1, a + 2, a + 3, false);
                    continue;
                }
                for (int k = 1; k + 1 < n; k++) {
                    boolean whole = n == 4 && k == 2 && this.flat();
                    if (whole) {
                        // both halves lie in one plane: the second's last corner makes the first one the whole piece
                        this.corner(this.faces - 1, 3, a + 3);
                    } else {
                        this.face(f, a, a + k, a + k + 1, a + k + 1, true);
                    }
                }
            }
        }

        /** Whether the fourth corner of the piece last begun lies in the plane of its first three, and its own half of it faces as theirs. */
        private boolean flat() {
            return this.last >= 0 && this.last == this.faces - 1 && this.nearly;
        }

        /** The face last written, and whether what is left of its piece lies in its plane. */
        private int last = -1;
        private boolean nearly;

        private void corner(int face, int k, int from) {
            System.arraycopy(this.shaped, from * 3, this.at, face * 12 + k * 3, 3);
            System.arraycopy(this.cut.corner, from * KNOWN + 3, this.uv, face * 8 + k * 2, 2);
        }

        private void face(int f, int a, int b, int c, int d, boolean triangle) {
            float[] p = this.shaped;
            int i = a * 3;
            int j = b * 3;
            int k = c * 3;
            int l = d * 3;
            float ux = triangle ? p[j] - p[i] : p[k] - p[i];
            float uy = triangle ? p[j + 1] - p[i + 1] : p[k + 1] - p[i + 1];
            float uz = triangle ? p[j + 2] - p[i + 2] : p[k + 2] - p[i + 2];
            float vx = triangle ? p[k] - p[i] : p[l] - p[j];
            float vy = triangle ? p[k + 1] - p[i + 1] : p[l + 1] - p[j + 1];
            float vz = triangle ? p[k + 2] - p[i + 2] : p[l + 2] - p[j + 2];
            float nx = uy * vz - uz * vy;
            float ny = uz * vx - ux * vz;
            float nz = ux * vy - uy * vx;
            float len = (float) Math.sqrt(nx * nx + ny * ny + nz * nz);
            this.last = -1;
            if (len < 1.0E-7F) {
                return; // folded to nothing: drawn as nothing
            }
            float scale = this.cut.winding[f] / len;
            int at = this.faces++;
            this.part[at] = this.cut.part[f];
            this.normal[at * 3] = nx * scale;
            this.normal[at * 3 + 1] = ny * scale;
            this.normal[at * 3 + 2] = nz * scale;
            this.corner(at, 0, a);
            this.corner(at, 1, b);
            this.corner(at, 2, c);
            this.corner(at, 3, d);
            if (triangle && this.cut.start[f + 1] - this.cut.start[f] == 4 && b == a + 1) {
                int m = (a + 3) * 3;
                float wx = p[m] - p[i];
                float wy = p[m + 1] - p[i + 1];
                float wz = p[m + 2] - p[i + 2];
                // the second half: (c - a) x (d - a), as this one is (b - a) x (c - a)
                float ox = vy * wz - vz * wy;
                float oy = vz * wx - vx * wz;
                float oz = vx * wy - vy * wx;
                float other = (float) Math.sqrt(ox * ox + oy * oy + oz * oz);
                this.last = at;
                this.nearly = other >= 1.0E-7F && nx * ox + ny * oy + nz * oz > len * other * 0.99999F;
            }
        }

        private int bytes() {
            return this.part.length + 4 * (this.at.length + this.uv.length + this.normal.length);
        }

        /** Every face set where its part is this frame, after what {@code out} has. */
        void lay(float[][] parts, Pose pose, Out out) {
            out.ensure(this.faces * 4);
            float[] d = out.data;
            int to = out.corners * STRIDE;
            int begun = to;
            for (int f = 0; f < this.faces; f++) {
                int part = this.part[f];
                if (pose.hidden[part]) {
                    continue;
                }
                float[] m = parts[part];
                float nx = this.normal[f * 3] * m[12];
                float ny = this.normal[f * 3 + 1] * m[13];
                float nz = this.normal[f * 3 + 2] * m[14];
                float x = m[0] * nx + m[1] * ny + m[2] * nz;
                float y = m[4] * nx + m[5] * ny + m[6] * nz;
                float z = m[8] * nx + m[9] * ny + m[10] * nz;
                if (m[15] != 0.0F) {
                    float len = (float) Math.sqrt(x * x + y * y + z * z);
                    x /= len;
                    y /= len;
                    z /= len;
                }
                for (int k = 0; k < 4; k++, to += STRIDE) {
                    int at = f * 12 + k * 3;
                    float px = this.at[at];
                    float py = this.at[at + 1];
                    float pz = this.at[at + 2];
                    d[to] = m[0] * px + m[1] * py + m[2] * pz + m[3];
                    d[to + 1] = m[4] * px + m[5] * py + m[6] * pz + m[7];
                    d[to + 2] = m[8] * px + m[9] * py + m[10] * pz + m[11];
                    d[to + 3] = this.uv[f * 8 + k * 2];
                    d[to + 4] = this.uv[f * 8 + k * 2 + 1];
                    d[to + 5] = x;
                    d[to + 6] = y;
                    d[to + 7] = z;
                }
            }
            out.corners += (to - begun) / STRIDE;
        }
    }

    /** How far out of its depth a bust is at height {@code y}, down its profile this frame ({@link FemaleBody#bustProfile}). */
    private static float outAt(float[][] down, float y) {
        if (y <= down[0][0] || y >= down[down.length - 1][0]) {
            return 0.0F;
        }
        int i = 1;
        while (y > down[i][0]) {
            i++;
        }
        float[] a = down[i - 1];
        float[] b = down[i];
        return b[0] - a[0] < 1.0E-6F ? b[1] : a[1] + (b[1] - a[1]) * (y - a[0]) / (b[0] - a[0]);
    }

    /** One wearer's piece as last drawn: what of it is still so is not worked out again. */
    public static final class Kept {
        private final Layer rest = new Layer();
        private final Layer front = new Layer();
        private final float[][] parts = new float[5][16];
        /** When it was last drawn (its keeper's clock): one not drawn for long is let go. */
        public long drawn;

        /** What it holds (bytes). */
        public int bytes() {
            return this.rest.bytes() + this.front.bytes();
        }
    }

    /** The piece laid on the pose into {@code out} (cleared first). */
    public static void build(ClothGeo geo, Pose pose, Out out) {
        build(geo, pose, out, new Kept());
    }

    /** ... for a wearer whose piece was drawn before ({@code kept}: theirs alone, of this piece alone). */
    public static void build(ClothGeo geo, Pose pose, Out out, Kept kept) {
        out.corners = 0;
        for (int part = 0; part < 5; part++) {
            part(pose, part, kept.parts[part]);
        }
        kept.rest.fit(geo, cut(geo, pose, false), pose, false, out);
        kept.rest.lay(kept.parts, pose, out);
        if (pose.female || pose.swell > 0.0F) {
            Cut front = cut(geo, pose, true);
            if (front.faces > 0) {
                kept.front.fit(geo, front, pose, true, out);
                kept.front.lay(kept.parts, pose, out);
            }
        }
    }

    /**
     * Where a part is this frame: {@link #place} as a matrix (three rows of four), the body's bend on an arm in it ({@link #bodyCarry}), then
     * what a normal is divided by (the part's own scale, turned over) and whether that takes its length off it.
     */
    private static void part(Pose pose, int part, float[] m) {
        part(pose, pose.part[part], part == ClothGeo.RIGHT_ARM || part == ClothGeo.LEFT_ARM, m);
    }

    /** ... of the part posed {@code at}, {@code carried} by the body's bend or not. */
    private static void part(Pose pose, float[] at, boolean carried, float[] m) {
        float cx = (float) Math.cos(at[3]);
        float sx = (float) Math.sin(at[3]);
        float cy = (float) Math.cos(at[4]);
        float sy = (float) Math.sin(at[4]);
        float cz = (float) Math.cos(at[5]);
        float sz = (float) Math.sin(at[5]);
        m[0] = cy * cz;
        m[1] = sx * sy * cz - cx * sz;
        m[2] = cx * sy * cz + sx * sz;
        m[3] = at[0];
        m[4] = cy * sz;
        m[5] = sx * sy * sz + cx * cz;
        m[6] = cx * sy * sz - sx * cz;
        m[7] = at[1];
        m[8] = -sy;
        m[9] = sx * cy;
        m[10] = cx * cy;
        m[11] = at[2];
        if (carried && Math.abs(pose.bodyBend) >= FLAT) {
            float ax = (float) Math.cos(-pose.bodyAxis);
            float az = (float) Math.sin(-pose.bodyAxis);
            float[] p = new float[3];
            for (int column = 0; column < 4; column++) {
                p[0] = m[column];
                p[1] = m[4 + column];
                p[2] = m[8 + column];
                rotate(p, 0.0F, column == 3 ? 6.0F : 0.0F, 0.0F, ax, 0.0F, az, pose.bodyBend);
                m[column] = p[0];
                m[4 + column] = p[1];
                m[8 + column] = p[2];
            }
        }
        boolean scaled = at[6] != 1.0F || at[7] != 1.0F || at[8] != 1.0F;
        // (a normal is turned over by the scale, twice: once because the matrix has it in, once because a surface leans the other way)
        for (int row = 0; row < 12; row += 4) {
            m[row] *= at[6];
            m[row + 1] *= at[7];
            m[row + 2] *= at[8];
        }
        m[12] = 1.0F / (at[6] * at[6]);
        m[13] = 1.0F / (at[7] * at[7]);
        m[14] = 1.0F / (at[8] * at[8]);
        m[15] = scaled ? 1.0F : 0.0F;
    }

    /** The heights and widths the torso's front folds at (the bust's profile; the belly's; the sides' fades). */
    static float[] cuts(Pose pose, float rise) {
        float[] ys = new float[pose.female ? FemaleBody.BUST_POINTS : 0];
        if (pose.female) {
            float[][] profile = FemaleBody.bustProfile(rise);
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

    /** Whether a face reaches across the plane {@code axis} = {@code y} (some corner before it, some past it). */
    static boolean spans(float[][] poly, int n, int axis, float y) {
        boolean above = false;
        boolean below = false;
        for (int k = 0; k < n; k++) {
            above |= poly[k][axis] < y - 1.0E-4F;
            below |= poly[k][axis] > y + 1.0E-4F;
        }
        return above && below;
    }

    /** Every one of {@code pieces} cut by the plane {@code axis} = {@code at}. */
    private static java.util.List<float[][]> cut(java.util.List<float[][]> pieces, int axis, float at) {
        java.util.List<float[][]> next = new java.util.ArrayList<>();
        for (float[][] piece : pieces) {
            split(piece, axis, at, next);
        }
        return next;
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
}
