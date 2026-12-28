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
package com.hexhaki.piece.cosy;

import com.hexhaki.piece.Curves;
import com.hexhaki.piece.FemaleBody;
import com.hexhaki.piece.family.Pregnancy;

/**
 * The two bodies in bed (pure): a head on its neck, a torso with its figure, the legs of whoever sits up, both arms ({@link CosyLimb}), laid
 * where {@link CosyScene} has them and wrapped in a player skin as the game wraps it. The game and the previews draw them with this, so both
 * show the same two people. The legs of whoever lies under the blanket are left out: only the blanket shows them.
 */
public final class CosyBody {
    /**
     * A body's own figure: shoulders and hips (1: a player's), the chest's depth (0: none), how far a belly is out (0..1), arms three pixels wide
     * or four; and how far the chest is off its rest just now, as {@code FemaleBody.sway} has it (model pixels: up, to her left).
     */
    public record Figure(double shoulders, double hips, double chest, double belly, boolean slim, float rise, float aside) {
        public static final Figure PLAIN = new Figure(1.0, 1.0, 0.0, 0.0, false);

        public Figure(double shoulders, double hips, double chest, double belly, boolean slim) {
            this(shoulders, hips, chest, belly, slim, 0.0F, 0.0F);
        }

        /** The same, moving: {@code sway} is {up, to her left}. */
        public Figure swayed(float[] sway) {
            return new Figure(this.shoulders, this.hips, this.chest, this.belly, this.slim, sway[0], sway[1]);
        }
    }

    /** Sitting up this far (degrees) the legs are out in front, on the blanket. */
    static final double SITS = 45.0;
    /** The player's eyes this far before the middle of their body (the model's pixels) look down their own chest. */
    static final double OVER = 2.0;

    private CosyBody() {
    }

    /** Whether body {@code at} of the moment {@code c} sits up. */
    public static boolean sits(double[] c, int at) {
        return c[at + CosyScene.PITCH] >= SITS;
    }

    /** A place on a part, as the bed has it. */
    private interface Place {
        void at(double x, double y, double z, double[] out);
    }

    /** The head, its hair over it: drawn once more with the skin's shut eyes when they are ({@link #shut}). */
    public static void head(double[] c, int body, CosyLimb.Sink to) {
        Place on = (x, y, z, out) -> CosyScene.head(c, body, x, y, z, out);
        cube(on, 0, 0, -4, -8, -4, 8, 8, 8, 0.0, to);
        cube(on, 32, 0, -4, -8, -4, 8, 8, 8, 0.5, to);
    }

    /** The torso and its figure, both layers of the skin; the legs, if they sit up; both arms. */
    public static void draw(double[] c, int body, Figure f, CosyLimb.Sink to) {
        torso(c, body, f, to);
        if (sits(c, body)) {
            lap(c, body, f, to);
        }
        arms(c, body, f, to);
    }

    /** What goes into it goes to {@code to}, a woman's torso and legs laid in her curves (piece/Curves): less of them the further her belly is out. */
    static CosyLimb.Sink curved(Figure f, CosyLimb.Sink to) {
        double much = f.chest > 0.0 ? 1.0 - Math.max(0.0, Math.min(1.0, f.belly)) : 0.0;
        if (much <= 0.0) {
            return to;
        }
        return (at, uv, nx, ny, nz) -> {
            double[][] p = new double[4][];
            double[][] paint = new double[4][];
            for (int i = 0; i < 4; i++) {
                p[i] = new double[] {at[i * 3], at[i * 3 + 1], at[i * 3 + 2]};
                paint[i] = new double[] {uv[i * 2], uv[i * 2 + 1]};
            }
            boolean laid = Curves.lay(p, paint, much, f.shoulders, f.hips, 1.0, slice -> {
                double[] where = new double[12];
                double[] painted = new double[8];
                for (int i = 0; i < 4; i++) {
                    System.arraycopy(slice[i], 0, where, i * 3, 3);
                    painted[i * 2] = Curves.mix(paint, 0, slice[i][3], slice[i][4]);
                    painted[i * 2 + 1] = Curves.mix(paint, 1, slice[i][3], slice[i][4]);
                }
                to.quad(where, painted, nx, ny, nz);
            });
            if (!laid) {
                to.quad(at, uv, nx, ny, nz);
            }
        };
    }

    /** The torso and its figure, both layers of the skin. */
    public static void torso(double[] c, int body, Figure f, CosyLimb.Sink to) {
        CosyLimb.Sink shape = curved(f, to);
        Place torso = (x, y, z, out) -> CosyScene.body(c, body, x * f.shoulders, y, z, out);
        for (int over = 0; over < 2; over++) {
            double g = over * 0.25;
            cube(torso, 16, 16 + 16 * over, -4, 0, -2, 8, 12, 4, g, shape);
            if (f.chest > 0.0) {
                bust(torso, f, over == 1, to);
            }
            if (f.belly > 0.01) {
                belly(torso, f.belly, over == 1, to);
            }
        }
    }

    /** The legs of whoever sits up, out in front of them. */
    private static void lap(double[] c, int body, Figure f, CosyLimb.Sink to) {
        boolean mine = body == CosyScene.ME;
        double curl = c[mine ? CosyScene.MY_CURL : CosyScene.CURL];
        double more = mine ? curl * 0.3 : c[CosyScene.CURL_MORE];
        boolean left = c[body + CosyScene.ROLL] > 0.0;
        CosyLimb.Sink shape = curved(f, to);
        for (int side = -1; side <= 1; side += 2) {
            double a = Math.toRadians(-(curl + (side < 0 == left ? more : 0.0)));
            double hip = side * (1.9 + 2.0 * (f.hips - 1.0));
            Place leg = (x, y, z, out) -> CosyScene.body(c, body, hip + x * f.hips, 12.0 + y * Math.cos(a) - z * Math.sin(a), y * Math.sin(a) + z * Math.cos(a), out);
            for (int over = 0; over < 2; over++) {
                cube(leg, side < 0 ? 0 : 16 - 16 * over, side < 0 ? 16 + 16 * over : 48, -2, 0, -2, 4, 12, 4, over * 0.25, shape);
            }
        }
    }

    /** Both arms, to where the moment has the hands. */
    public static void arms(double[] c, int body, Figure f, CosyLimb.Sink to) {
        double wide = (body == CosyScene.ME ? CosyScene.MINE : c[CosyScene.WIDE]) / 16.0;
        double[][] a = new double[3][3];
        for (int side = 0; side < 2; side++) {
            arm(c, body, side, f.shoulders, a);
            for (int sleeve = 0; sleeve < 2; sleeve++) {
                CosyLimb.arm(a[0], a[1], a[2], wide, side == 0, f.slim, sleeve == 1, to);
            }
        }
    }

    /** How far an arm goes on past the shoulder to the player's own eyes (pixels of the skin). */
    static final double JOINED = 6.0;

    /**
     * What the player's own eyes see of themselves: both arms, where everybody else sees them, and their chest once they look down over it at
     * the head that lies there; never a neck or a collar right before the view.
     */
    public static void mine(double[] c, Figure f, CosyLimb.Sink to) {
        double[] o = new double[3];
        double[] back = new double[3];
        CosyScene.body(c, CosyScene.ME, 0.0, 0.0, 0.0, o);
        CosyScene.body(c, CosyScene.ME, 0.0, 0.0, 1.0, back);
        double ahead = 0.0;
        double px = CosyScene.MINE / 16.0;
        for (int i = 0; i < 3; i++) {
            ahead -= (c[CosyScene.EYE + i] - o[i]) * (back[i] - o[i]) / (px * px);
        }
        if (ahead > OVER) {
            torso(c, CosyScene.ME, f, to);
        }
        double veil = CosyScene.smooth(c[CosyScene.VEIL]);
        if (veil > 0.0) {
            own(c, f, to);
        }
        if (veil >= 1.0) {
            return;
        }
        CosyLimb.Sink arms = veil > 0.0 ? lower(c, 0.9 * veil, to) : to; // (on their way out of the view, or into it)
        arms(c, CosyScene.ME, f, arms);
        double[][] a = new double[3][3];
        for (int side = 0; side < 2; side++) {
            arm(c, CosyScene.ME, side, f.shoulders, a);
            if (!aside(c, a, px)) {
                continue;
            }
            for (int sleeve = 0; sleeve < 2; sleeve++) {
                CosyLimb.shoulder(a[0], a[1], a[2], px, side == 0, f.slim, sleeve == 1, JOINED, arms);
            }
        }
    }

    /** What is drawn into it goes to {@code to}, {@code by} blocks further down in the player's own view. */
    private static CosyLimb.Sink lower(double[] c, double by, CosyLimb.Sink to) {
        double[] axes = CosyScene.sight(c);
        return (at, uv, nx, ny, nz) -> {
            double[] moved = at.clone();
            for (int i = 0; i < moved.length; i++) {
                moved[i] -= axes[3 + i % 3] * by;
            }
            to.quad(moved, uv, nx, ny, nz);
        };
    }

    /** Whether arm {@code a}, gone on past its shoulder, leaves the player's view, and does not come up into it. */
    static boolean aside(double[] c, double[][] a, double px) {
        double[] elbow = CosyLimb.bend(a[0], a[1], a[2], px);
        double[] on = {a[0][0] - elbow[0], a[0][1] - elbow[1], a[0][2] - elbow[2]};
        CosyLimb.unit(on);
        double[] ahead = {c[CosyScene.AIM] - c[CosyScene.EYE], c[CosyScene.AIM + 1] - c[CosyScene.EYE + 1], c[CosyScene.AIM + 2] - c[CosyScene.EYE + 2]};
        CosyLimb.unit(ahead);
        double[] near = new double[3];
        double[] far = new double[3];
        for (int i = 0; i < 3; i++) {
            near[i] = a[0][i] - c[CosyScene.EYE + i];
            far[i] = near[i] + on[i] * (2.0 + JOINED) * px;
        }
        CosyLimb.unit(near);
        CosyLimb.unit(far);
        return CosyLimb.dot(far, ahead) < Math.min(0.5, CosyLimb.dot(near, ahead) - 0.05);
    }

    /** An arm of {@code body} ({@code side} 0: the right one) now: its shoulder, its hand, and the way its elbow points, as an elbow does ({@link CosyLimb#elbow}). */
    public static void arm(double[] c, int body, int side, double shoulders, double[][] out) {
        boolean mine = body == CosyScene.ME;
        int hand = side == 0 ? mine ? CosyScene.MY_RIGHT : CosyScene.RIGHT_HAND : mine ? CosyScene.MY_LEFT : CosyScene.LEFT_HAND;
        CosyScene.body(c, body, (side == 0 ? -5.5 : 5.5) * shoulders, 2.5, 0.0, out[0]);
        System.arraycopy(c, hand, out[1], 0, 3);
        double[] o = new double[3];
        double[][] axes = new double[3][3];
        CosyScene.body(c, body, 0.0, 0.0, 0.0, o);
        CosyScene.body(c, body, side == 0 ? -1.0 : 1.0, 0.0, 0.0, axes[0]);
        CosyScene.body(c, body, 0.0, 1.0, 0.0, axes[1]);
        CosyScene.body(c, body, 0.0, 0.0, 1.0, axes[2]);
        for (double[] axis : axes) {
            for (int i = 0; i < 3; i++) {
                axis[i] -= o[i];
            }
            CosyLimb.unit(axis);
        }
        System.arraycopy(CosyLimb.elbow(out[0], out[1], new double[] {c[hand + 3], c[hand + 4], c[hand + 5]}, axes[1], axes[2], axes[0], CosyScene.up(c),
            (mine ? CosyScene.MINE : c[CosyScene.WIDE]) / 16.0), 0, out[2], 0, 3);
    }

    /**
     * The player's own arms as their own eyes have them, and nothing else of them: a hand comes in from the lower edge of the view to what it
     * touches, as far as the moment shows it ({@link CosyScene#SHOWN}), and goes again.
     */
    public static void own(double[] c, Figure f, CosyLimb.Sink to) {
        double px = CosyScene.MINE / 16.0;
        double[][] a = new double[3][3];
        for (int side = 0; side < 2; side++) {
            for (int sleeve = 0; ownArm(c, side, a) && sleeve < 2; sleeve++) {
                CosyLimb.reach(a[0], a[1], a[2], px, side == 0, f.slim, sleeve == 1, to);
            }
        }
    }

    /** ... where such an arm comes from, where its hand is and the way its elbow points; false: it is not in the view. */
    static boolean ownArm(double[] c, int side, double[][] a) {
        double shown = c[CosyScene.SHOWN + side];
        if (shown < 0.02) {
            return false;
        }
        double[] axes = CosyScene.sight(c);
        int hand = CosyScene.SEEN + 3 * side;
        double out = side == 0 ? 1.0 : -1.0;
        double across = 0.0;
        for (int i = 0; i < 3; i++) {
            across += (c[hand + i] - c[CosyScene.EYE + i]) * axes[i];
        }
        // it reaches over from its own side, or up past the middle to the other one
        double wide = 0.34 * Math.max(0.0, Math.min(1.0, 0.7 + out * across / 0.3));
        for (int i = 0; i < 3; i++) {
            double eye = c[CosyScene.EYE + i];
            a[0][i] = eye + axes[i] * wide * out - axes[3 + i] * 0.62 + axes[6 + i] * 0.02;
            double away = eye + axes[i] * 0.30 * out - axes[3 + i] * 0.60 + axes[6 + i] * 0.34;
            a[1][i] = away + (c[hand + i] - away) * shown;
            a[2][i] = axes[i] * out - axes[3 + i] * 0.6;
        }
        return true;
    }

    /** The two patches a blush colours, on the head of {@code body}, right under the eyes ({@code cheeks}: a row of npc/FaceTable); no texture ({@code uv} is nothing). */
    public static void blush(double[] c, int body, float[] cheeks, CosyLimb.Sink to) {
        Place on = (x, y, z, out) -> CosyScene.head(c, body, x, y, z, out);
        double top = cheeks[0] - 8.0;
        double low = Math.min(-0.02, top + 1.0);
        for (int side = 1; side < 5; side += 2) {
            double x0 = cheeks[side];
            double x1 = cheeks[side + 1];
            if (x1 > x0) {
                put(on, new double[][] {{x0, top, -4.03}, {x1, top, -4.03}, {x1, low, -4.03}, {x0, low, -4.03}}, new double[8], to);
            }
        }
    }

    /** client/render/FemaleFigure's: rounded, on the torso's front, painted with the skin's own. */
    private static void bust(Place on, Figure figure, boolean jacket, CosyLimb.Sink to) {
        double g = jacket ? 0.25 : 0.0;
        for (float[][] f : FemaleBody.bustFaces(figure.rise, figure.aside, (float) figure.chest, (float) g)) {
            boolean turned = f[4][0] > 0.0F && f[4][2] == 0.0F; // her left side, wound the other way about
            double[][] corners = new double[4][];
            for (int i = 0; i < 4; i++) {
                float[] at = f[turned ? 3 - i : i];
                corners[i] = new double[] {at[0], at[1], at[2]};
            }
            front(on, jacket ? 36.0 : 20.0, corners, to);
        }
    }

    /** ... and a belly that carries. */
    private static void belly(Place on, double swell, boolean jacket, CosyLimb.Sink to) {
        double g = jacket ? 0.25 : 0.0;
        double x0 = -3.6 - g;
        double x1 = 3.6 + g;
        double front = -2.0 - g;
        double v = jacket ? 36.0 : 20.0;
        float[][] p = FemaleBody.BELLY_PROFILE;
        for (int i = 0; i + 1 < p.length; i++) {
            double ya = p[i][0];
            double za = front - p[i][1] * Pregnancy.BELLY_OUT * swell - (p[i][1] > 0 ? g : 0);
            double yb = p[i + 1][0];
            double zb = front - p[i + 1][1] * Pregnancy.BELLY_OUT * swell - (p[i + 1][1] > 0 ? g : 0);
            front(on, v, new double[][] {{x0, ya, za}, {x1, ya, za}, {x1, yb, zb}, {x0, yb, zb}}, to);
            front(on, v, new double[][] {{x0, ya, front}, {x0, ya, za}, {x0, yb, zb}, {x0, yb, front}}, to);
            front(on, v, new double[][] {{x1, yb, front}, {x1, yb, zb}, {x1, ya, za}, {x1, ya, front}}, to);
        }
    }

    /** A face of the figure, on the skin where it stands out from the torso's front. */
    private static void front(Place on, double v, double[][] p, CosyLimb.Sink to) {
        double[] uv = new double[8];
        for (int i = 0; i < 4; i++) {
            uv[i * 2] = (24.0 + Math.max(-3.98, Math.min(3.98, p[i][0]))) / 64.0;
            uv[i * 2 + 1] = (v + p[i][1]) / 64.0;
        }
        put(on, p, uv, to);
    }

    /** A cube of the player's model, its faces on the skin as Minecraft unwraps them. */
    private static void cube(Place on, int u, int v, double x, double y, double z, int w, int h, int d, double g, CosyLimb.Sink to) {
        double x0 = x - g;
        double y0 = y - g;
        double z0 = z - g;
        double x1 = x + w + g;
        double y1 = y + h + g;
        double z1 = z + d + g;
        face(on, new double[][] {{x0, y0, z0}, {x1, y0, z0}, {x1, y1, z0}, {x0, y1, z0}}, u + d, v + d, u + d + w, v + d + h, to);
        face(on, new double[][] {{x1, y0, z1}, {x0, y0, z1}, {x0, y1, z1}, {x1, y1, z1}}, u + 2 * d + w, v + d, u + 2 * d + 2 * w, v + d + h, to);
        face(on, new double[][] {{x0, y0, z1}, {x0, y0, z0}, {x0, y1, z0}, {x0, y1, z1}}, u, v + d, u + d, v + d + h, to);
        face(on, new double[][] {{x1, y0, z0}, {x1, y0, z1}, {x1, y1, z1}, {x1, y1, z0}}, u + d + w, v + d, u + 2 * d + w, v + d + h, to);
        face(on, new double[][] {{x0, y0, z1}, {x1, y0, z1}, {x1, y0, z0}, {x0, y0, z0}}, u + d, v, u + d + w, v + d, to);
        face(on, new double[][] {{x0, y1, z0}, {x1, y1, z0}, {x1, y1, z1}, {x0, y1, z1}}, u + d + w, v, u + d + 2 * w, v + d, to);
    }

    private static void face(Place on, double[][] p, double u0, double v0, double u1, double v1, CosyLimb.Sink to) {
        double e = 0.01;
        put(on, p, new double[] {(u0 + e) / 64, (v0 + e) / 64, (u1 - e) / 64, (v0 + e) / 64, (u1 - e) / 64, (v1 - e) / 64, (u0 + e) / 64, (v1 - e) / 64}, to);
    }

    /** The face where the bed has it, and the way it looks: out of the body, as its corners go round. */
    private static void put(Place on, double[][] p, double[] uv, CosyLimb.Sink to) {
        double[] at = new double[12];
        double[] q = new double[3];
        for (int i = 0; i < 4; i++) {
            on.at(p[i][0], p[i][1], p[i][2], q);
            System.arraycopy(q, 0, at, i * 3, 3);
        }
        double[] a = {at[3] - at[0], at[4] - at[1], at[5] - at[2]};
        double[] b = {at[6] - at[0], at[7] - at[1], at[8] - at[2]};
        double[] n = CosyLimb.cross(a, b);
        CosyLimb.unit(n);
        to.quad(at, uv, n[0], n[1], n[2]);
    }
}
