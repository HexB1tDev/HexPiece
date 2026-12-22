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
package com.hexhaki.piece.fleet;

import com.hexhaki.piece.Check;
import java.util.Random;

/** A ship's faces left undrawn (FaceCull): only ever ones that lie outside the picture or are turned away from the eye. */
public final class FaceCullTests {
    private static final int VIEWS = 400;

    public static void main(String[] args) {
        eye();
        edges();
        faces();
        flat();
        Check.done("FaceCullTests");
    }

    /** The eye found in the model's own frame, for a view from anywhere, the picture bobbing as a walk makes it. */
    static void eye() {
        Random random = new Random(1);
        double worst = 0.0;
        for (int i = 0; i < VIEWS; i++) {
            View v = new View(random);
            Check.that(v.cull.hasEye(), "a view into the world has an eye");
            double[] w = v.cull.where();
            worst = Math.max(worst, Math.hypot(Math.hypot(w[0] - v.eye[0], w[1] - v.eye[1]), w[2] - v.eye[2]));
        }
        Check.that(worst < 0.01, "the eye is where the view is from (off by " + worst + " blocks at most)");
    }

    /** A ball is hidden only when every point of it is off the screen; one straight behind the eye always is. */
    static void edges() {
        Random random = new Random(2);
        int hidden = 0;
        int wrong = 0;
        int behind = 0;
        for (int i = 0; i < VIEWS; i++) {
            View v = new View(random);
            for (int k = 0; k < 60; k++) {
                double[] c = {v.eye[0] + (random.nextDouble() - 0.5) * 80, v.eye[1] + (random.nextDouble() - 0.5) * 80,
                    v.eye[2] + (random.nextDouble() - 0.5) * 80};
                double r = random.nextDouble() * 6.0;
                if (!v.cull.hides(c[0], c[1], c[2], r)) {
                    continue;
                }
                hidden++;
                for (int n = 0; n < 40; n++) {
                    double a = random.nextDouble() * Math.PI * 2.0;
                    double y = random.nextDouble() * 2.0 - 1.0;
                    double s = Math.sqrt(1.0 - y * y) * r;
                    wrong += v.shows(c[0] + Math.cos(a) * s, c[1] + y * r, c[2] + Math.sin(a) * s) ? 1 : 0;
                }
            }
            double[] back = v.ahead(-30.0);
            behind += v.cull.hides(back[0], back[1], back[2], 2.0) ? 1 : 0;
            double[] front = v.ahead(30.0);
            Check.that(!v.cull.hides(front[0], front[1], front[2], 0.1), "what is straight ahead is drawn");
        }
        Check.that(hidden > VIEWS * 20, "most of what lies all round the eye is hidden (" + hidden + ")");
        Check.that(wrong == 0, "nothing hidden shows on the screen (" + wrong + " points did)");
        Check.that(behind == VIEWS, "what is straight behind the eye is hidden (" + behind + " of " + VIEWS + ")");
    }

    /** A box's face is left out only when the eye is behind its plane: a ray from the eye to it runs through the box first. */
    static void faces() {
        Random random = new Random(3);
        int left = 0;
        int wrong = 0;
        for (int i = 0; i < VIEWS; i++) {
            View v = new View(random);
            double[] at = {v.eye[0] + (random.nextDouble() - 0.5) * 20, v.eye[1] + (random.nextDouble() - 0.5) * 20,
                v.eye[2] + (random.nextDouble() - 0.5) * 20};
            double[] half = {0.05 + random.nextDouble() * 4, 0.05 + random.nextDouble() * 4, 0.05 + random.nextDouble() * 4};
            double[] ahead = new double[6];
            double most = -Double.MAX_VALUE;
            for (int f = 0; f < 6; f++) {
                int axis = f >> 1;
                double s = (f & 1) == 0 ? 1.0 : -1.0;
                ahead[f] = v.cull.ahead(axis == 0 ? s : 0, axis == 1 ? s : 0, axis == 2 ? s : 0, s * at[axis] + half[axis]);
                most = Math.max(most, ahead[f]);
            }
            boolean inside = most < 0.0;
            for (int f = 0; f < 6; f++) {
                if (FaceCull.sees(ahead[f], most)) {
                    continue;
                }
                left++;
                int axis = f >> 1;
                double s = (f & 1) == 0 ? 1.0 : -1.0;
                // the eye is on the box's side of this face's plane, and out of the box
                wrong += inside || (v.eye[axis] - at[axis]) * s > half[axis] + 0.01 ? 1 : 0;
            }
        }
        Check.that(left > VIEWS * 2, "about half of a box's faces are turned away (" + left + " of " + VIEWS * 6 + ")");
        Check.that(wrong == 0, "no face the eye is in front of is left out, and none from inside a box (" + wrong + ")");
    }

    /** A menu's flat picture has no eye: its faces are all drawn. */
    static void flat() {
        FaceCull cull = new FaceCull();
        float[] ortho = {0.01F, 0, 0, 0, 0, -0.01F, 0, 0, 0, 0, -0.001F, 0, -1, 1, -11, 1};
        float[] pose = {20, 0, 0, 0, 0, 20, 0, 0, 0, 0, 20, 0, 100, 60, 50, 1};
        cull.set(ortho, pose);
        Check.that(!cull.hasEye(), "a flat picture has no eye");
        Check.that(!cull.hides(0, 0, 0, 1), "and what is in it is drawn");
    }

    /** A view from anywhere, turned any way, at any field of view, its picture swaying; the model turned and placed too. */
    private static final class View {
        final FaceCull cull = new FaceCull();
        final double[] eye;
        final double[] m;
        private final double[] model;
        private final double[] turn;

        View(Random random) {
            double f = 1.0 / Math.tan(Math.toRadians(30 + random.nextDouble() * 80) / 2.0);
            double[] projection = {f / 1.78, 0, 0, 0, 0, f, 0, 0, 0, 0, -1.0001, -1, 0, 0, -0.1, 0};
            // (the walk's sway leaves the eye where it is here: a turn alone)
            projection = times(projection, turn(2, (random.nextDouble() - 0.5) * 0.1));
            this.turn = times(turn(0, (random.nextDouble() - 0.5) * 3.0), turn(1, random.nextDouble() * 6.28));
            double[] place = {1, 0, 0, 0, 0, 1, 0, 0, 0, 0, 1, 0, (random.nextDouble() - 0.5) * 60, (random.nextDouble() - 0.5) * 60,
                (random.nextDouble() - 0.5) * 60, 1};
            this.model = times(place, times(turn(1, random.nextDouble() * 6.28), turn(2, (random.nextDouble() - 0.5) * 0.4)));
            double[] pose = times(this.turn, this.model);
            this.m = times(projection, pose);
            this.cull.set(floats(projection), floats(pose));
            this.eye = back(0, 0, 0);
        }

        /** A point of the camera's own frame in the model's. */
        private double[] back(double x, double y, double z) {
            double[] w = inverse(this.turn, x, y, z);
            return inverse(this.model, w[0], w[1], w[2]);
        }

        double[] ahead(double far) {
            return this.back(0, 0, -far);
        }

        boolean shows(double x, double y, double z) {
            double[] m = this.m;
            double w = m[3] * x + m[7] * y + m[11] * z + m[15];
            double sx = m[0] * x + m[4] * y + m[8] * z + m[12];
            double sy = m[1] * x + m[5] * y + m[9] * z + m[13];
            return w > 0.0 && Math.abs(sx) <= w && Math.abs(sy) <= w;
        }

        private static double[] turn(int axis, double a) {
            double c = Math.cos(a);
            double s = Math.sin(a);
            double[] t = {1, 0, 0, 0, 0, 1, 0, 0, 0, 0, 1, 0, 0, 0, 0, 1};
            int i = (axis + 1) % 3;
            int j = (axis + 2) % 3;
            t[i * 4 + i] = c;
            t[i * 4 + j] = s;
            t[j * 4 + i] = -s;
            t[j * 4 + j] = c;
            return t;
        }

        private static double[] times(double[] a, double[] b) {
            double[] out = new double[16];
            for (int c = 0; c < 4; c++) {
                for (int r = 0; r < 4; r++) {
                    for (int k = 0; k < 4; k++) {
                        out[c * 4 + r] += a[k * 4 + r] * b[c * 4 + k];
                    }
                }
            }
            return out;
        }

        /** The point a turn and a move take to (x, y, z). */
        private static double[] inverse(double[] t, double x, double y, double z) {
            double dx = x - t[12];
            double dy = y - t[13];
            double dz = z - t[14];
            return new double[] {t[0] * dx + t[1] * dy + t[2] * dz, t[4] * dx + t[5] * dy + t[6] * dz, t[8] * dx + t[9] * dy + t[10] * dz};
        }

        private static float[] floats(double[] a) {
            float[] out = new float[a.length];
            for (int i = 0; i < a.length; i++) {
                out[i] = (float) a[i];
            }
            return out;
        }
    }
}
