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
package com.hexhaki.piece.beri;

/**
 * The Beri Beri no Mi's body as the fifteen balls it comes apart into: the head, the chest and the belly, three to each arm and each leg.
 * Each ball wears the part of the body it is, wrapped from the user's own skin and the skin's outer layer, so the head ball has their face
 * and the hands their hands. Here is where every ball rests on a standing body, how it is wrapped, and how the loose balls move: hung on
 * springs round the user, swinging behind as they run, bouncing on the ground (pure: client/beri/BeriFx steps and draws them).
 */
public final class BodyBalls {
    private BodyBalls() {
    }

    public static final int COUNT = 15;
    public static final int HEAD = 0;
    /** The first ball of the right arm (shoulder, forearm, hand) and of the left; both arms' six are shot out by the Sphere Strike. */
    public static final int RIGHT_ARM = 3;
    public static final int LEFT_ARM = 6;
    public static final int RIGHT_LEG = 9;
    public static final int LEFT_LEG = 12;

    /** Each ball: which part of the body (0 head, 1 body, 2 right arm, 3 left arm, 4 right leg, 5 left leg), the skin's rows it wears (from, to). */
    private static final int[][] WEARS = {
        {0, 0, 8}, {1, 0, 6}, {1, 6, 12}, {2, 0, 4}, {2, 4, 8}, {2, 8, 12}, {3, 0, 4}, {3, 4, 8}, {3, 8, 12}, {4, 0, 4}, {4, 4, 8}, {4, 8, 12}, {5, 0, 4}, {5, 4, 8}, {5, 8, 12},
    };
    /** Where each rests on a standing body (right, up from the feet, ahead) and its radius (blocks). */
    private static final double[][] RESTS = {
        {0, 1.62, 0, 0.27}, {0, 1.20, 0, 0.235}, {0, 0.88, 0, 0.215}, {0.345, 1.29, 0, 0.13}, {0.375, 1.06, 0, 0.122}, {0.385, 0.83, 0.02, 0.118}, {-0.345, 1.29, 0, 0.13}, {-0.375, 1.06, 0, 0.122},
        {-0.385, 0.83, 0.02, 0.118}, {0.12, 0.60, 0, 0.135}, {0.12, 0.36, 0, 0.128}, {0.12, 0.125, 0.02, 0.125}, {-0.12, 0.60, 0, 0.135}, {-0.12, 0.36, 0, 0.128}, {-0.12, 0.125, 0.02, 0.125},
    };
    /** Each part in the skin's picture (64 by 64): its corner, its width, height and depth, and its outer layer's corner. */
    private static final int[][] SKIN = {{0, 0, 8, 8, 8, 32, 0}, {16, 16, 8, 12, 4, 16, 32}, {40, 16, 4, 12, 4, 40, 32}, {32, 48, 4, 12, 4, 48, 48}, {0, 16, 4, 12, 4, 0, 32}, {16, 48, 4, 12, 4, 0, 48}};

    /** Free of the body the balls swell: how much, floating loose, and shot out at somebody. */
    public static final double LOOSE_SWELL = 0.32;
    public static final double SHOT_SWELL = 0.75;

    /** The size of an arm's ball shot out ({@code stage} 0 out, 1 on to the next, 2 home), {@code flown} blocks into this part of its way, {@code t} of it done. */
    public static double shot(int stage, double flown, double t) {
        double u = stage == 0 ? Math.min(1.0, flown / 2.5) : stage == 1 ? 1.0 : 1.0 - t * t;
        return 1.0 + SHOT_SWELL * u;
    }

    /** How high over the feet a loose ball {@code up} blocks over them is drawn for the user's own eyes: round the waist, under what they look at. */
    public static double lowered(double up) {
        return up * 0.62;
    }

    public static double radius(int ball) {
        return RESTS[ball][3];
    }

    /** Where ball {@code i} rests on a body facing (fx, fz), from its feet: into {@code out} from {@code at}. */
    public static void rest(int i, double fx, double fz, double[] out, int at) {
        double[] r = RESTS[i];
        out[at] = -fz * r[0] + fx * r[2];
        out[at + 1] = r[1];
        out[at + 2] = fx * r[0] + fz * r[2];
    }

    /** Where the six arm balls hang while the arms are held out along the unit way (wx, wy, wz) of a body facing (fx, fz). */
    public static void aimed(int i, double fx, double fz, double wx, double wy, double wz, double[] out, int at) {
        int link = (i - RIGHT_ARM) % 3;
        double side = i < LEFT_ARM ? 0.33 : -0.33;
        double far = 0.06 + 0.245 * link;
        out[at] = -fz * side + wx * far;
        out[at + 1] = 1.29 + wy * far;
        out[at + 2] = fx * side + wz * far;
    }

    // ------------------------------------------------------------------------------------------------------ the wrapping

    /** Takes one textured face: four corners, their places in the picture (0 to 1), their unit normals. */
    public interface Skin {
        void face(double[] xyz, double[] uv, double[] normal);
    }

    private static final double[] XYZ = new double[12];
    private static final double[] UV = new double[8];
    private static final double[] NORMAL = new double[12];
    private static final double[] D = new double[3];
    /** A round ball by how fine it is (cells to a side): each face's four corners, each its unit way (right, up, ahead) and its place on its side (0 to 1). */
    private static final double[][] MESHES = new double[9][];

    private static double[] mesh(int cells) {
        double[] made = MESHES[cells];
        if (made != null) {
            return made;
        }
        made = new double[6 * cells * cells * 4 * 5];
        int at = 0;
        for (int side = 0; side < 6; side++) {
            for (int a = 0; a < cells; a++) {
                for (int b = 0; b < cells; b++) {
                    for (int k = 0; k < 4; k++) {
                        // across the side to the viewer's right, and down it
                        double s = (double) (a + (k == 1 || k == 2 ? 1 : 0)) / cells;
                        double t = (double) (b + (k >= 2 ? 1 : 0)) / cells;
                        direction(side, Math.tan((s - 0.5) * Math.PI / 2.0), Math.tan((t - 0.5) * Math.PI / 2.0));
                        made[at++] = D[0];
                        made[at++] = D[1];
                        made[at++] = D[2];
                        made[at++] = s;
                        made[at++] = t;
                    }
                }
            }
        }
        return MESHES[cells] = made;
    }

    /** How finely a ball {@code far} blocks from the eye is made. */
    public static int cells(double far) {
        return far < 7.0 ? 5 : far < 16.0 ? 4 : far < 32.0 ? 3 : 2;
    }

    /**
     * Ball {@code i} at (x, y, z), relative to the eye, on the body's axes ({@code axes}: right, up, ahead, unit), {@code cells} to each of its
     * six sides, its arms three pixels wide when {@code slim}; {@code outer} the skin's outer layer, a little proud of it. What faces away
     * from the eye is left out.
     */
    public static void ball(Skin sink, int i, double x, double y, double z, double radius, double[] axes, int cells, boolean slim, boolean outer) {
        int[] wears = WEARS[i];
        int[] skin = SKIN[wears[0]];
        double r = outer ? radius * 1.075 : radius;
        int u0 = outer ? skin[5] : skin[0];
        int v0 = outer ? skin[6] : skin[1];
        int w = slim && (wears[0] == 2 || wears[0] == 3) ? 3 : skin[2];
        double[] mesh = mesh(cells);
        int faces = 6 * cells * cells;
        for (int f = 0; f < faces; f++) {
            boolean seen = false;
            for (int k = 0; k < 4; k++) {
                int m = (f * 4 + k) * 5;
                double nx = axes[0] * mesh[m] + axes[3] * mesh[m + 1] + axes[6] * mesh[m + 2];
                double ny = axes[1] * mesh[m] + axes[4] * mesh[m + 1] + axes[7] * mesh[m + 2];
                double nz = axes[2] * mesh[m] + axes[5] * mesh[m + 1] + axes[8] * mesh[m + 2];
                double px = x + nx * r;
                double py = y + ny * r;
                double pz = z + nz * r;
                NORMAL[k * 3] = nx;
                NORMAL[k * 3 + 1] = ny;
                NORMAL[k * 3 + 2] = nz;
                XYZ[k * 3] = px;
                XYZ[k * 3 + 1] = py;
                XYZ[k * 3 + 2] = pz;
                seen |= nx * px + ny * py + nz * pz < 0.0;
            }
            if (seen) {
                for (int k = 0; k < 4; k++) {
                    int m = (f * 4 + k) * 5;
                    place(f / (cells * cells), mesh[m + 3], mesh[m + 4], u0, v0, w, skin[4], skin[3], wears[1], wears[2], k);
                }
                sink.face(XYZ, UV, NORMAL);
            }
        }
    }

    /** The unit way of a point on a side (0 ahead, 1 the right hand's, 2 the left hand's, 3 behind, 4 top, 5 bottom): right, up, ahead. */
    private static void direction(int side, double s, double t) {
        switch (side) {
            case 0 -> set(-s, -t, 1.0);
            case 1 -> set(1.0, -t, s);
            case 2 -> set(-1.0, -t, -s);
            case 3 -> set(s, -t, -1.0);
            case 4 -> set(-s, 1.0, t);
            default -> set(-s, -1.0, -t);
        }
    }

    private static void set(double right, double up, double ahead) {
        double l = Math.sqrt(right * right + up * up + ahead * ahead);
        D[0] = right / l;
        D[1] = up / l;
        D[2] = ahead / l;
    }

    /** Where that point is in the picture: the side's own part of it; a cut between two balls wears the row it was cut along. */
    private static void place(int side, double s, double t, int u0, int v0, int w, int d, int tall, int from, int to, int k) {
        double u;
        double v = v0 + d + from + (to - from) * t;
        switch (side) {
            case 0 -> u = u0 + d + w * s;
            case 1 -> u = u0 + d * s;
            case 2 -> u = u0 + d + w + d * s;
            case 3 -> u = u0 + 2.0 * d + w + w * s;
            case 4 -> {
                u = u0 + d + w * s;
                v = from == 0 ? v0 + d * t : v0 + d + from + 0.5;
            }
            default -> {
                u = to == tall ? u0 + d + w + w * s : u0 + d + w * s;
                v = to == tall ? v0 + d * t : v0 + d + to - 0.5;
            }
        }
        // (a hair inside, so that no seam takes the next side's pixels)
        double inside = 0.02;
        UV[k * 2] = (u + (s < 0.5 ? inside : -inside)) / 64.0;
        UV[k * 2 + 1] = (v + (t < 0.5 ? inside : -inside)) / 64.0;
    }

    /** The axes of a ball on a body facing (fx, fz), rolled {@code roll} radians ahead over itself and turned {@code spin} about its height. */
    public static void axes(double fx, double fz, double roll, double spin, double[] out) {
        double c = Math.cos(spin);
        double s = Math.sin(spin);
        double ax = fx * c - fz * s;
        double az = fz * c + fx * s;
        double cr = Math.cos(roll);
        double sr = Math.sin(roll);
        out[0] = -az;
        out[1] = 0.0;
        out[2] = ax;
        out[3] = ax * sr;
        out[4] = cr;
        out[5] = az * sr;
        out[6] = ax * cr;
        out[7] = -sr;
        out[8] = az * cr;
    }

    // ------------------------------------------------------------------------------------------------------ the loose balls

    /** The balls of one body come apart: where each is, was a tick ago, its speed and its turn, in the world. */
    public static final class Loose {
        public final double[] at = new double[COUNT * 3];
        public final double[] was = new double[COUNT * 3];
        public final double[] speed = new double[COUNT * 3];
        public final double[] roll = new double[COUNT];
        public final double[] rolled = new double[COUNT];
        /** How big the balls are (1: as on the body), now and a tick ago. */
        public double size = 1.0;
        public double sized = 1.0;
        /** How many balls struck the ground in the last tick, hard enough to be heard. */
        public int bounces;
        private long steps;

        /** Come apart at the feet (x, y, z) of a body facing (fx, fz): every ball thrown out from the middle, the faster the harder. */
        public void burst(double x, double y, double z, double fx, double fz, double hard, int seed) {
            for (int i = 0; i < COUNT; i++) {
                int p = i * 3;
                rest(i, fx, fz, this.at, p);
                double ox = this.at[p];
                double oy = this.at[p + 1] - 1.0;
                double oz = this.at[p + 2];
                double turn = i * 2.399963 + seed;
                ox += 0.25 * Math.cos(turn);
                oz += 0.25 * Math.sin(turn);
                double l = Math.max(0.15, Math.sqrt(ox * ox + oy * oy + oz * oz));
                this.speed[p] = ox / l * hard;
                this.speed[p + 1] = oy / l * hard * 0.6 + 0.12;
                this.speed[p + 2] = oz / l * hard;
                this.at[p] += x;
                this.at[p + 1] += y;
                this.at[p + 2] += z;
                System.arraycopy(this.at, p, this.was, p, 3);
                this.roll[i] = this.rolled[i] = 0.0;
            }
            this.steps = 0;
            this.size = this.sized = 1.0;
        }

        /**
         * A tick: each ball drawn to its place about the body at (x, y, z) facing (fx, fz), {@code together} 0 floating round it to 1 back where
         * it belongs; {@code ground} the height they bounce on (or far below).
         */
        public void step(double x, double y, double z, double fx, double fz, double together, double ground) {
            this.steps++;
            this.bounces = 0;
            this.sized = this.size;
            this.size += (1.0 + LOOSE_SWELL * (1.0 - together) - this.size) * 0.45;
            double pull = 0.1 + 0.55 * together;
            double keep = 0.8 - 0.42 * together;
            for (int i = 0; i < COUNT; i++) {
                int p = i * 3;
                System.arraycopy(this.at, p, this.was, p, 3);
                this.rolled[i] = this.roll[i];
                home(i, fx, fz, this.steps, HOME);
                rest(i, fx, fz, REST, 0);
                double tx = x + HOME[0] + (REST[0] - HOME[0]) * together;
                double ty = y + HOME[1] + (REST[1] - HOME[1]) * together;
                double tz = z + HOME[2] + (REST[2] - HOME[2]) * together;
                this.speed[p] = (this.speed[p] + (tx - this.at[p]) * pull) * keep;
                this.speed[p + 1] = (this.speed[p + 1] + (ty - this.at[p + 1]) * pull) * keep;
                this.speed[p + 2] = (this.speed[p + 2] + (tz - this.at[p + 2]) * pull) * keep;
                this.at[p] += this.speed[p];
                this.at[p + 1] += this.speed[p + 1];
                this.at[p + 2] += this.speed[p + 2];
                // (home for certain by the time they are together)
                double sure = together * together;
                this.at[p] += (tx - this.at[p]) * sure;
                this.at[p + 1] += (ty - this.at[p + 1]) * sure;
                this.at[p + 2] += (tz - this.at[p + 2]) * sure;
                double floor = ground + radius(i) * this.size;
                if (this.at[p + 1] < floor) {
                    this.at[p + 1] = floor;
                    if (this.speed[p + 1] < -0.12) {
                        this.bounces++;
                    }
                    this.speed[p + 1] = Math.abs(this.speed[p + 1]) * 0.7;
                }
                if (far(this.at, p, x, y + 1.0, z) > 36.0) {
                    // the body was carried off (a teleport): the balls with it
                    this.at[p] = this.was[p] = tx;
                    this.at[p + 1] = this.was[p + 1] = ty;
                    this.at[p + 2] = this.was[p + 2] = tz;
                    this.speed[p] = this.speed[p + 1] = this.speed[p + 2] = 0.0;
                }
                // each rolls over itself as fast as it goes ahead; the head keeps its face to the front
                double ahead = this.speed[p] * fx + this.speed[p + 2] * fz;
                if (i == HEAD || together > 0.0) {
                    double turns = Math.rint(this.roll[i] / (Math.PI * 2.0)) * Math.PI * 2.0;
                    this.roll[i] += (turns - this.roll[i]) * (0.3 + 0.5 * together);
                } else {
                    this.roll[i] += ahead / radius(i) * 0.35 + 0.02;
                }
            }
        }

        private static double far(double[] at, int p, double x, double y, double z) {
            double dx = at[p] - x;
            double dy = at[p + 1] - y;
            double dz = at[p + 2] - z;
            return dx * dx + dy * dy + dz * dz;
        }

        /** How far from where they belong the balls are on the whole (blocks). */
        public double apart(double x, double y, double z, double fx, double fz) {
            double sum = 0.0;
            for (int i = 0; i < COUNT; i++) {
                rest(i, fx, fz, REST, 0);
                sum += Math.sqrt(far(this.at, i * 3, x + REST[0], y + REST[1], z + REST[2]));
            }
            return sum / COUNT;
        }
    }

    private static final double[] HOME = new double[3];
    private static final double[] REST = new double[3];

    /** Where ball {@code i} floats while the body is apart, {@code tick} ticks in, from its feet: the head on top, the rest round it on three rings. */
    static void home(int i, double fx, double fz, double tick, double[] out) {
        double bob = 0.07 * Math.sin(tick * 0.17 + i * 1.7);
        if (i == HEAD) {
            out[0] = 0.05 * Math.sin(tick * 0.11);
            out[1] = 1.92 + bob;
            out[2] = 0.05 * Math.cos(tick * 0.09);
            return;
        }
        if (i < RIGHT_ARM) {
            out[0] = (i == 1 ? 0.12 : -0.14) * Math.sin(tick * 0.07 + i);
            out[1] = (i == 1 ? 1.38 : 0.86) + bob;
            out[2] = (i == 1 ? 0.12 : -0.14) * Math.cos(tick * 0.07 + i);
            return;
        }
        int ring = i % 3;
        double a = (i / 3) * Math.PI * 0.5 + ring * 0.55 + tick * (ring == 1 ? -0.05 : 0.045) + Math.atan2(fz, fx);
        double far = ring == 0 ? 0.82 : ring == 1 ? 1.02 : 0.74;
        out[0] = Math.cos(a) * far;
        out[1] = (ring == 0 ? 1.5 : ring == 1 ? 1.0 : 0.45) + bob;
        out[2] = Math.sin(a) * far;
    }

    // ------------------------------------------------------------------------------------------------------ the dodge

    /**
     * Where ball {@code i} is {@code t} (0 to 1) of its way through a Scatter Dodge from (0, 0, 0) to (dx, dy, dz), both at the feet: thrown out,
     * over in two bounces, the last of them back in its place last.
     */
    public static void dodge(int i, double t, double dx, double dy, double dz, double fx, double fz, int seed, double[] out) {
        rest(i, fx, fz, out, 0);
        double late = 0.3 * ((i * 7 + seed & 0x7FFFFFFF) % COUNT) / COUNT;
        double u = Math.max(0.0, Math.min(1.0, (t - late * 0.5) / (1.0 - late)));
        double go = u * u * (3.0 - 2.0 * u);
        double wide = Math.sin(Math.PI * u);
        double turn = i * 2.399963 + seed;
        double low = radius(i) * dodging(t);
        double hop = Math.abs(Math.sin(Math.PI * 2.0 * u)) * (0.4 + 0.75 * ((i * 5) % 7) / 7.0);
        double far = 0.55 + 0.6 * ((i * 11) % 5) / 5.0;
        out[0] += dx * go + Math.cos(turn) * far * wide;
        out[1] = dy * go + low + (out[1] - low) * (1.0 - wide * 0.85) + hop;
        out[2] += dz * go + Math.sin(turn) * far * wide;
    }

    /** The size of the balls {@code t} of the way through the dodge. */
    public static double dodging(double t) {
        return 1.0 + LOOSE_SWELL * Math.sin(Math.PI * Math.max(0.0, Math.min(1.0, t)));
    }
}
