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

import com.hexhaki.piece.FemaleBody;
import com.hexhaki.piece.family.Pregnancy;

/**
 * The two bodies in bed (pure): a head on its neck, a torso with its figure, the legs of whoever sits up, both arms ({@link CosyLimb}), laid
 * where {@link CosyScene} has them and wrapped in a player skin as the game wraps it. The game and the previews draw them with this, so both
 * show the same two people. The legs of whoever lies under the blanket are left out: only the blanket shows them.
 */
public final class CosyBody {
    /** A body's own figure: shoulders and hips (1: a player's), the chest's depth (0: none), how far a belly is out (0..1), arms three pixels wide or four. */
    public record Figure(double shoulders, double hips, double chest, double belly, boolean slim) {
        public static final Figure PLAIN = new Figure(1.0, 1.0, 0.0, 0.0, false);
    }

    /** Sitting up this far (degrees) the legs are out in front, on the blanket. */
    static final double SITS = 45.0;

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
        Place torso = (x, y, z, out) -> CosyScene.body(c, body, x * f.shoulders, y, z, out);
        boolean mine = body == CosyScene.ME;
        for (int over = 0; over < 2; over++) {
            double g = over * 0.25;
            cube(torso, 16, 16 + 16 * over, -4, 0, -2, 8, 12, 4, g, to);
            if (f.chest > 0.0) {
                bust(torso, f.chest, over == 1, to);
            }
            if (f.belly > 0.01) {
                belly(torso, f.belly, over == 1, to);
            }
        }
        if (sits(c, body)) {
            double curl = c[mine ? CosyScene.MY_CURL : CosyScene.CURL];
            double more = mine ? curl * 0.3 : c[CosyScene.CURL_MORE];
            boolean left = c[body + CosyScene.ROLL] > 0.0;
            for (int side = -1; side <= 1; side += 2) {
                double a = Math.toRadians(-(curl + (side < 0 == left ? more : 0.0)));
                double hip = side * (1.9 + 2.0 * (f.hips - 1.0));
                Place leg = (x, y, z, out) -> CosyScene.body(c, body, hip + x * f.hips, 12.0 + y * Math.cos(a) - z * Math.sin(a), y * Math.sin(a) + z * Math.cos(a), out);
                for (int over = 0; over < 2; over++) {
                    cube(leg, side < 0 ? 0 : 16 - 16 * over, side < 0 ? 16 + 16 * over : 48, -2, 0, -2, 4, 12, 4, over * 0.25, to);
                }
            }
        }
        double wide = (mine ? CosyScene.MINE : c[CosyScene.WIDE]) / 16.0;
        double[] shoulder = new double[3];
        for (int side = 0; side < 2; side++) {
            CosyScene.body(c, body, (side == 0 ? -5.5 : 5.5) * f.shoulders, 2.5, 0.0, shoulder);
            int hand = side == 0 ? mine ? CosyScene.MY_RIGHT : CosyScene.RIGHT_HAND : mine ? CosyScene.MY_LEFT : CosyScene.LEFT_HAND;
            double[] h = {c[hand], c[hand + 1], c[hand + 2]};
            double[] pole = {c[hand + 3], c[hand + 4], c[hand + 5]};
            for (int sleeve = 0; sleeve < 2; sleeve++) {
                CosyLimb.arm(shoulder, h, pole, wide, side == 0, f.slim, sleeve == 1, to);
            }
        }
    }

    /** The two patches a blush colours, on the head of {@code body}; no texture ({@code uv} is nothing). */
    public static void blush(double[] c, int body, CosyLimb.Sink to) {
        Place on = (x, y, z, out) -> CosyScene.head(c, body, x, y, z, out);
        for (int side = -1; side <= 1; side += 2) {
            double x0 = side < 0 ? -3.6 : 1.6;
            put(on, new double[][] {{x0, -2.9, -4.03}, {x0 + 2.0, -2.9, -4.03}, {x0 + 2.0, -1.9, -4.03}, {x0, -1.9, -4.03}}, new double[8], to);
        }
    }

    /** client/render/FemaleFigure's: a wedge on the torso's front, painted with the skin's own. */
    private static void bust(Place on, double size, boolean jacket, CosyLimb.Sink to) {
        double g = jacket ? 0.25 : 0.0;
        double front = FemaleBody.BUST_FRONT - g;
        double out = FemaleBody.BUST_FRONT + (FemaleBody.BUST_OUT - FemaleBody.BUST_FRONT) * size - g;
        double top = FemaleBody.BUST_TOP;
        double tip = FemaleBody.BUST_TIP;
        double low = FemaleBody.BUST_BOTTOM;
        double x0 = -4.0 - g;
        double x1 = 4.0 + g;
        double v = jacket ? 36.0 : 20.0;
        front(on, v, new double[][] {{x0, top, front}, {x1, top, front}, {x1, tip, out}, {x0, tip, out}}, to);
        front(on, v, new double[][] {{x0, tip, out}, {x1, tip, out}, {x1, low, front}, {x0, low, front}}, to);
        front(on, v, new double[][] {{x0, top, front}, {x0, tip, out}, {x0, low, front}, {x0, low, front}}, to);
        front(on, v, new double[][] {{x1, low, front}, {x1, tip, out}, {x1, top, front}, {x1, top, front}}, to);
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
