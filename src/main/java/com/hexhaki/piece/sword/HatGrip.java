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
package com.hexhaki.piece.sword;

import com.hexhaki.piece.soru.IkokuRules;
import com.hexhaki.piece.soru.MaserRules;
import com.hexhaki.piece.soru.NapoleonRules;
import com.hexhaki.piece.style.HandMoves;
import java.util.ArrayList;
import java.util.List;

/**
 * Napoleon in one's own hand, in the first person. His moves are keyed by where he is seen: his guard's place in the view (x right, y up, the
 * eye at 0 looking along -z, blocks) and how he is turned (yaw, pitch, roll; none: upright, his face to the eye), and the hand's tracks
 * (style/HandMoves) are solved from those keys through the hold he is in at that tick ({@link NapoleonRules#held}), so he stands still in the
 * view while the hand moves from his brim to his handle. The forearm ({@link #forearm}) comes from the shoulder, under the view, to the fist
 * however he is turned.
 */
public final class HatGrip {
    /** Hidden by the raised hand: when he is in the fist after a call off the head, and when he is gone out of it again. */
    public static final int TAKEN = 3;
    public static final double GONE = IkokuRules.SHEATHE + 1.5;
    /** Where the forearm comes from (the view, blocks). */
    static final double[] SHOULDER = {0.45, -1.0, 0.2};
    /** The arm from its fist's middle to its top (blocks), and the longest it is drawn, reaching out from the shoulder. */
    static final double ARM = 0.64;
    static final double REACH = 2.3;
    /** The fist's middle and the arm's lean (radians) in the arm's own frame. */
    public static final double[] FIST = {-6.9 / 16.0, 10.2 / 16.0, 0.0};
    public static final double LEAN = 0.1;
    /** How far the hand's move has to turn him before the forearm is all the shoulder's (degrees). */
    static final double WRIST = 40.0;
    /** How close the solved rows stand (ticks). */
    private static final double STEP = 0.1;

    /** The frame of his blade in the hand at rest (rows of a 3x4), and that frame's own turn, scale taken out. */
    private static final double[] BLADE = steps(DrawView.held(Katana.NAPOLEON, false, 0.0F, 0.0F).blade(), Katana.NAPOLEON.size() / 16.0);
    /** Him at rest in the hand as a key: his guard's place, pitch, yaw, roll. */
    static final double[] REST = rest();

    private HatGrip() {
    }

    // ------------------------------------------------------------------------------------------------------ the tracks

    /** The empty hand on its way up to the head, and there, out of the view (the sleeve's end never in it on the way). */
    private static final double[] UP = {-0.115, 0.474, 0.204, 23.2, -2.2, 23.1};
    private static final double[] OVER = {0.026, 0.484, 0.427, 34.9, -23.1, 23.7};
    private static final double[] NONE = new double[6];
    /** Him beside the head, over the right edge of the view: off it, or on his way to it. */
    private static final double[] ABOVE = {1.85, 0.95, -0.95, 14, -26, -10};
    /** The empty hand drawn aside and let down out of the view, and him under it: called off the head he hops into the fist and back by himself. */
    private static final double[] ASIDE = {0.85, -0.12, 0.1, -10, -20, 0};
    private static final double[] DOWN = {0.06, -0.62, 0.0, -14, 0, 0};
    private static final double[] UNDER = {0.42, -1.55, -0.6, -50, 6, 0};
    private static final double[] LOOK = {0.12, -0.24, -1.05, 4, -14, 0};

    /**
     * The X: the hand up to the head, him brought down before the eyes and looked at (17), his face turning (ANGRY), the start as his blade
     * shoots out (SNAP), the hand from his brim to his handle while he stands there (GRIP), and turned over into the guard (STANCE).
     */
    public static double[][] out() {
        Track t = new Track(tick -> NapoleonRules.hold(NapoleonRules.DEPLOY, tick));
        t.hand(0, NONE).hand(7, UP).hand(10, OVER).hand(NapoleonRules.GRAB + NapoleonRules.LIFT / 2.0, OVER);
        t.him(NapoleonRules.GRAB + NapoleonRules.LIFT / 2.0, ABOVE).him(12, ABOVE).him(17, LOOK).him(NapoleonRules.ANGRY, 0.12, -0.22, -1.0, 2, -12, 0).him(NapoleonRules.SNAP, 0.12, -0.23, -0.96, 0, -10, 0)
            .him(NapoleonRules.SNAP + 1.5, 0.15, -0.36, -0.9, 9, -10, -5).him(33, 0.12, -0.26, -1.0, 2, -10, 0)
            .him(NapoleonRules.GRIP + NapoleonRules.REGRIP, 0.12, -0.26, -1.0, 2, -10, 0).him(48, REST);
        return t.rows();
    }

    /** The X again: him brought up before the eyes, taken by the brim, his blade drawn in with a jolt (SHEATHE), looked at, set on the head. */
    public static double[][] back() {
        Track t = new Track(tick -> NapoleonRules.hold(NapoleonRules.RETRACT, tick));
        t.him(0, REST).him(NapoleonRules.SHEATHE - NapoleonRules.REGRIP_BACK, 0.1, -0.24, -1.0, 2, -12, 0).him(NapoleonRules.SHEATHE, 0.1, -0.24, -1.0, 2, -12, 0)
            .him(NapoleonRules.SHEATHE + 1.5, 0.12, -0.33, -0.94, 8, -12, -4).him(NapoleonRules.CALM, LOOK).him(14, LOOK).him(18.5, ABOVE).him(NapoleonRules.SET - NapoleonRules.LIFT / 2.0, ABOVE);
        t.hand(NapoleonRules.SET - NapoleonRules.LIFT / 2.0, OVER).hand(NapoleonRules.SET, OVER).hand(24, UP).hand(NapoleonRules.RETRACT_TICKS, NONE);
        return t.rows();
    }

    /** Ikoku Sovereignty with him already the blade ({@code hat} false) or called off the head: swept level from the right to the left. */
    public static double[][] ikoku(boolean hat) {
        Track t = new Track(tick -> hat ? NapoleonRules.hold(IkokuRules.turn(IkokuRules.FROM_HEAD, tick), IkokuRules.turnAge(IkokuRules.FROM_HEAD, tick)) : 0.0);
        if (hat) {
            t.hand(0, NONE).hand(TAKEN - 0.5, ASIDE).hand(TAKEN, ASIDE);
            t.him(TAKEN, 2.2, -0.4, -0.9, -66, -92, 0);
        } else {
            t.him(0, REST);
        }
        t.him(6.5, 0.86, -0.5, -0.98, -66, -92, 0).him(12.5, -0.5, -0.52, -1.05, -78, 78, 0).him(IkokuRules.BACK, -0.52, -0.54, -1.03, -80, 82, 0);
        if (hat) {
            t.him(IkokuRules.BACK + GONE - 0.5, UNDER).him(IkokuRules.BACK + GONE, UNDER);
            t.hand(IkokuRules.BACK + GONE, DOWN).hand(IkokuRules.BACK + GONE + 4.5, NONE);
        } else {
            t.him(IkokuRules.SWING, REST);
        }
        return t.rows();
    }

    /** The Maser Cannon: levelled at the hip, his point where the look goes (GATHER), kicked back as the beam leaves (CHARGE), let down. */
    public static double[][] maser(boolean hat) {
        Track t = new Track(tick -> hat ? NapoleonRules.hold(MaserRules.turn(IkokuRules.FROM_HEAD, tick), MaserRules.turnAge(IkokuRules.FROM_HEAD, tick)) : 0.0);
        double[] level = {MaserRules.HILT_RIGHT, -MaserRules.HILT_DOWN, -MaserRules.HILT_AHEAD, -82.4, 7.6, 0};
        if (hat) {
            t.hand(0, NONE).hand(TAKEN - 0.5, DOWN).hand(TAKEN, DOWN);
            t.him(TAKEN, UNDER);
        } else {
            t.him(0, REST);
        }
        t.him(MaserRules.GATHER, level).him(MaserRules.CHARGE - 1, 0.24, -0.53, -0.7, -82.4, 7.6, 0).him(MaserRules.CHARGE + 1, 0.26, -0.44, -0.5, -72, 7, 0)
            .him(MaserRules.CHARGE + 6, level).him(MaserRules.BACK, level);
        if (hat) {
            t.him(MaserRules.BACK + GONE - 0.5, UNDER).him(MaserRules.BACK + GONE, UNDER);
            t.hand(MaserRules.BACK + GONE, DOWN).hand(MaserRules.BACK + GONE + 3.5, NONE);
        } else {
            t.him(MaserRules.STANCE_END, REST);
        }
        return t.rows();
    }

    /** Whether he is in the hand {@code age} ticks into the X (DEPLOY) or the X again (RETRACT): from halfway off the head, until halfway on it. */
    public static boolean inHand(int form, double age) {
        return form == NapoleonRules.DEPLOY ? age >= NapoleonRules.GRAB + NapoleonRules.LIFT / 2.0 : age < NapoleonRules.SET - NapoleonRules.LIFT / 2.0;
    }

    /** Whether he is drawn in the first person's hand {@code age} ticks into Ikoku Sovereignty (or the Maser Cannon) called {@code from}. */
    public static boolean inHand(int from, double age, boolean maser) {
        return from == IkokuRules.FROM_BLADE || age >= TAKEN && age < (maser ? MaserRules.BACK : IkokuRules.BACK) + GONE;
    }

    /** A hand's track being keyed: by the hand itself, or by where he is seen, the hand solved between the keys every {@link #STEP}. */
    private static final class Track {
        /** How far he is held by his brim at a tick. */
        private final java.util.function.DoubleUnaryOperator hold;
        private final List<double[]> rows = new ArrayList<>();
        private double[] last;

        Track(java.util.function.DoubleUnaryOperator hold) {
            this.hold = hold;
        }

        Track hand(double tick, double[] m) {
            this.last = null;
            return this.add(tick, m);
        }

        Track him(double tick, double... key) {
            double[] to = {tick, key[0], key[1], key[2], key[3], key[4], key[5]};
            if (this.last != null) {
                for (int k = 4; k < 7; k++) { // the short way round
                    to[k] = this.last[k] + Math.IEEEremainder(to[k] - this.last[k], 360.0);
                }
                double span = tick - this.last[0];
                int n = Math.max(1, (int) Math.round(span / STEP));
                for (int i = 1; i <= n; i++) {
                    double u = (double) i / n;
                    double s = u * u * (3.0 - 2.0 * u);
                    double[] at = new double[6];
                    for (int k = 0; k < 6; k++) {
                        at[k] = this.last[k + 1] + (to[k + 1] - this.last[k + 1]) * s;
                    }
                    this.solved(this.last[0] + span * u, at);
                }
            } else {
                this.solved(tick, key);
            }
            this.last = to;
            return this;
        }

        private void solved(double tick, double[] key) {
            // held by the brim or by the handle as he is at that tick, at his full size (he grows as his blade shoots out)
            double[] m = HatGrip.solve(this.hold.applyAsDouble(tick), key);
            if (!this.rows.isEmpty() && tick - this.rows.get(this.rows.size() - 1)[0] > 1.0E-6) {
                near(m, this.rows.get(this.rows.size() - 1));
            }
            this.add(tick, m);
        }

        private Track add(double tick, double[] m) {
            this.rows.add(new double[] {tick, m[0], m[1], m[2], m[3], m[4], m[5]});
            return this;
        }

        double[][] rows() {
            return this.rows.toArray(new double[0][]);
        }
    }

    /** The same turn written nearest to {@code before}'s (a row): each angle the short way round, and of the two ways a turn can be written. */
    public static void near(double[] m, double[] before) {
        double[] other = {180.0 - m[3], m[4] + 180.0, m[5] + 180.0};
        double far = 0.0;
        double otherFar = 0.0;
        for (int k = 0; k < 3; k++) {
            m[3 + k] = before[4 + k] + Math.IEEEremainder(m[3 + k] - before[4 + k], 360.0);
            other[k] = before[4 + k] + Math.IEEEremainder(other[k] - before[4 + k], 360.0);
            far += Math.abs(m[3 + k] - before[4 + k]);
            otherFar += Math.abs(other[k] - before[4 + k]);
        }
        if (otherFar < far) {
            System.arraycopy(other, 0, m, 3, 3);
        }
    }

    // ------------------------------------------------------------------------------------------------------ the solving

    /** The hand's move (style/HandMoves' dx, dy, dz, pitch, yaw, roll) that shows him at {@code key}, held {@code hold} of the way by his brim. */
    static double[] solve(double hold, double[] key) {
        double[] him = him(hold);
        double[] want = turn(key[4], key[3], key[5]);
        double k = Math.sqrt(him[0] * him[0] + him[4] * him[4] + him[8] * him[8]);
        double[] r = new double[9];
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                for (int c = 0; c < 3; c++) {
                    r[i * 3 + j] += want[i * 3 + c] * him[j * 4 + c] / k;
                }
            }
        }
        double[] m = new double[6];
        for (int i = 0; i < 3; i++) {
            double at = HandMoves.PIVOT[i];
            for (int j = 0; j < 3; j++) {
                at += r[i * 3 + j] * (him[j * 4 + 3] - HandMoves.PIVOT[j]);
            }
            m[i] = key[i] - at;
        }
        angles(r, m, 3);
        return m;
    }

    /** From his own units to the view, in the resting hand, held {@code hold} of the way by his brim, his blade out. */
    public static double[] him(double hold) {
        double[] h = new double[8];
        NapoleonRules.held(hold, NapoleonRules.size(NapoleonRules.BLADE, 0.0), h);
        double l = Math.sqrt(h[4] * h[4] + h[5] * h[5] + h[6] * h[6]);
        double[] m = times(BLADE, new double[] {1, 0, 0, h[0], 0, 1, 0, h[1], 0, 0, 1, h[2]});
        m = times(m, about(h[3], h[4] / l, h[5] / l, h[6] / l));
        for (int i = 0; i < 12; i++) {
            m[i] *= i % 4 == 3 ? 1.0 : h[7];
        }
        return m;
    }

    private static double[] rest() {
        double[] him = him(0.0);
        double k = Math.sqrt(him[0] * him[0] + him[4] * him[4] + him[8] * him[8]);
        double[] key = {him[3], him[7], him[11], 0, 0, 0};
        angles(new double[] {him[0] / k, him[1] / k, him[2] / k, him[4] / k, him[5] / k, him[6] / k, him[8] / k, him[9] / k, him[10] / k}, key, 3);
        return key;
    }

    // ------------------------------------------------------------------------------------------------------ the forearm

    /**
     * The turn of the arm about its fist, in the hand's own frame (before the move {@code move} of style/HandMoves), that brings the forearm in
     * from the shoulder: into {@code out} the fist's place, the angle (radians), its axis, and how much longer than itself the arm reaches (so
     * its top stays out of the view). {@code arm} is the arm's frame in the hand (DrawView's steps). None while the hand is at rest, all of
     * it once he is turned {@link #WRIST} degrees.
     */
    public static void forearm(float[][] arm, double[] move, double[] out) {
        double[] a = steps(arm, 1.0);
        // the right arm's part in its frame (its pivot, its lean): the fist's middle, and the way up the arm
        double[] fist = point(a, FIST[0], FIST[1], FIST[2]);
        double[] top = point(a, -5.0 / 16.0 - 0.8 / 16.0, 2.0 / 16.0 - 2.0 / 16.0, 0.0);
        double[] r = turn(move[4], move[3], move[5]);
        // the shoulder in the hand's frame
        double[] v = new double[3];
        for (int i = 0; i < 3; i++) {
            v[i] = SHOULDER[i] - HandMoves.PIVOT[i] - move[i];
        }
        double[] from = new double[3];
        double[] to = new double[3];
        for (int i = 0; i < 3; i++) {
            from[i] = top[i] - fist[i];
            to[i] = r[i] * v[0] + r[3 + i] * v[1] + r[6 + i] * v[2] + HandMoves.PIVOT[i] - fist[i];
        }
        double far = Math.sqrt(to[0] * to[0] + to[1] * to[1] + to[2] * to[2]);
        unit(from);
        unit(to);
        double[] axis = {from[1] * to[2] - from[2] * to[1], from[2] * to[0] - from[0] * to[2], from[0] * to[1] - from[1] * to[0]};
        double sin = Math.sqrt(axis[0] * axis[0] + axis[1] * axis[1] + axis[2] * axis[2]);
        double cos = from[0] * to[0] + from[1] * to[1] + from[2] * to[2];
        double turned = Math.toDegrees(Math.acos(Math.max(-1.0, Math.min(1.0, (r[0] + r[4] + r[8] - 1.0) / 2.0))));
        out[0] = fist[0];
        out[1] = fist[1];
        out[2] = fist[2];
        double all = IkokuRules.ease(Math.min(1.0, turned / WRIST));
        out[3] = Math.atan2(sin, cos) * all;
        out[4] = sin < 1.0E-9 ? 1.0 : axis[0] / sin;
        out[5] = sin < 1.0E-9 ? 0.0 : axis[1] / sin;
        out[6] = sin < 1.0E-9 ? 0.0 : axis[2] / sin;
        out[7] = 1.0 + all * (Math.max(1.0, Math.min(REACH, far / ARM)) - 1.0);
    }

    // ------------------------------------------------------------------------------------------------------ frames (3x4, rows)

    /** HolsterView's and DrawView's steps as one frame, scaled by {@code size}. */
    public static double[] steps(float[][] steps, double size) {
        double[] m = {1, 0, 0, 0, 0, 1, 0, 0, 0, 0, 1, 0};
        for (float[] s : steps) {
            m = times(m, switch ((int) s[0]) {
                case HolsterView.MOVE -> new double[] {1, 0, 0, s[1], 0, 1, 0, s[2], 0, 0, 1, s[3]};
                case HolsterView.TURN_X -> about(Math.toRadians(s[1]), 1, 0, 0);
                case HolsterView.TURN_Y -> about(Math.toRadians(s[1]), 0, 1, 0);
                case HolsterView.TURN_Z -> about(Math.toRadians(s[1]), 0, 0, 1);
                default -> {
                    double l = Math.sqrt(s[2] * s[2] + s[3] * s[3] + s[4] * s[4]);
                    yield about(Math.toRadians(s[1]), s[2] / l, s[3] / l, s[4] / l);
                }
            });
        }
        for (int i = 0; i < 12; i++) {
            m[i] *= i % 4 == 3 ? 1.0 : size;
        }
        return m;
    }

    public static double[] point(double[] m, double x, double y, double z) {
        return new double[] {m[0] * x + m[1] * y + m[2] * z + m[3], m[4] * x + m[5] * y + m[6] * z + m[7], m[8] * x + m[9] * y + m[10] * z + m[11]};
    }

    private static double[] times(double[] a, double[] b) {
        double[] o = new double[12];
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 4; j++) {
                o[i * 4 + j] = a[i * 4] * b[j] + a[i * 4 + 1] * b[4 + j] + a[i * 4 + 2] * b[8 + j] + (j == 3 ? a[i * 4 + 3] : 0.0);
            }
        }
        return o;
    }

    private static double[] about(double a, double x, double y, double z) {
        double c = Math.cos(a);
        double s = Math.sin(a);
        double k = 1.0 - c;
        return new double[] {k * x * x + c, k * x * y - s * z, k * x * z + s * y, 0, k * x * y + s * z, k * y * y + c, k * y * z - s * x, 0,
            k * x * z - s * y, k * y * z + s * x, k * z * z + c, 0};
    }

    /** Yaw, then pitch, then roll (degrees), as the hand is turned (client/FirstPersonHand): a 3x3. */
    static double[] turn(double yaw, double pitch, double roll) {
        double[] m = times(times(about(Math.toRadians(yaw), 0, 1, 0), about(Math.toRadians(pitch), 1, 0, 0)), about(Math.toRadians(roll), 0, 0, 1));
        return new double[] {m[0], m[1], m[2], m[4], m[5], m[6], m[8], m[9], m[10]};
    }

    /** A 3x3's pitch, yaw and roll as {@link #turn} takes them, into {@code out} from {@code at}. */
    private static void angles(double[] r, double[] out, int at) {
        out[at] = Math.toDegrees(Math.asin(Math.max(-1.0, Math.min(1.0, -r[5]))));
        out[at + 1] = Math.toDegrees(Math.atan2(r[2], r[8]));
        out[at + 2] = Math.toDegrees(Math.atan2(r[3], r[4]));
    }

    private static void unit(double[] v) {
        double l = Math.max(1.0E-9, Math.sqrt(v[0] * v[0] + v[1] * v[1] + v[2] * v[2]));
        v[0] /= l;
        v[1] /= l;
        v[2] /= l;
    }
}
