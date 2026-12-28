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

import com.hexhaki.piece.jewel.Jewel;
import com.hexhaki.piece.jewel.JewelMesh;
import com.hexhaki.piece.jewel.Trove;
import com.hexhaki.piece.jewel.TroveArt;
import com.hexhaki.piece.jewel.Wear;
import com.hexhaki.piece.jewel.Worn;
import com.hexhaki.piece.jewel.WornArt;

/**
 * The jewels of two who dance, are carried, kneel or play (pure): laid on the bodies of {@link CosyBody}, which no model of the game poses: the necklace on
 * the chest as it moves, the crown and the earrings on the head as it is turned on its neck, the bracelet and the rings on the forearm that reaches for
 * the other's hand. In bed nobody wears any.
 */
public final class CosyJewels {
    /** What the player's own eyes see on themselves: the arms' only. */
    public static final int OWN = Worn.bit(Wear.HEAD) | Worn.bit(Wear.EARS) | Worn.bit(Wear.NECK);

    private CosyJewels() {
    }

    private interface Place {
        void at(double x, double y, double z, double[] out);
    }

    /** {@code worn} (jewel/Wear.pack) without the places of {@code but} (Worn.bit), on body {@code body} of the moment {@code c}, whose figure is {@code f}. */
    public static void draw(int worn, int but, double[] c, int body, CosyBody.Figure f, DuoProps.Paint to) {
        for (Wear place : Wear.values()) {
            Jewel jewel = (but & Worn.bit(place)) != 0 ? null : Wear.at(worn, place);
            if (jewel == null) {
                continue;
            }
            switch (place) {
                case HEAD -> on((x, y, z, out) -> CosyScene.head(c, body, x, y, z, out), JewelMesh.head(jewel, 0.0), to);
                case EARS -> on((x, y, z, out) -> CosyScene.head(c, body, x, y, z, out), JewelMesh.ears(jewel, down(c, body), 0.0), to);
                case NECK -> on((x, y, z, out) -> CosyScene.body(c, body, x * f.shoulders(), y, z, out), JewelMesh.neck(jewel,
                    new WornArt.Chest(WornArt.Chest.SHIRT.over(), f.chest(), f.rise(), f.aside(), f.chest() > 0.0 ? f.belly() : 0.0)), to);
                default -> {
                    boolean right = place != Wear.LEFT_HAND;
                    double[][] a = new double[3][3];
                    CosyBody.arm(c, body, right ? 0 : 1, f.shoulders(), a);
                    double px = (body == CosyScene.ME ? CosyScene.MINE : c[CosyScene.WIDE]) / 16.0;
                    arm(CosyLimb.bend(a[0], a[1], a[2], px), px, jewel, place, right, f.slim(), to);
                }
            }
        }
    }

    /** The named treasure {@code trove} (null: none) of body {@code body}, at {@code time} seconds, if it is one that stays on (jewel/TroveArt.close). */
    public static void trove(Trove trove, double time, double[] c, int body, CosyBody.Figure f, DuoProps.Paint to) {
        if (trove == null || !TroveArt.close(trove)) {
            return;
        }
        boolean head = trove.spot == Trove.Spot.HEAD;
        Place part = head ? (x, y, z, out) -> CosyScene.head(c, body, x, y, z, out) : (x, y, z, out) -> CosyScene.body(c, body, x * f.shoulders(), y, z, out);
        WornArt.Chest chest = new WornArt.Chest(WornArt.Chest.SHIRT.over(), f.chest(), f.rise(), f.aside(), f.chest() > 0.0 ? f.belly() : 0.0);
        give(part, sink -> TroveArt.plain(trove, time, chest, behind(c, body), sink), to);
    }

    /** How far behind the chest's middle the hindmost corner of the head reaches as it is turned on its neck, and a little more (model pixels). */
    static double behind(double[] c, int body) {
        double nod = Math.toRadians(c[body + CosyScene.NOD]);
        double turn = Math.toRadians(c[body + CosyScene.TURN]);
        double out = 5.4;
        for (int i = 0; i < 8; i++) {
            double x = (i & 1) == 0 ? -4.5 : 4.5;
            double y = (i & 2) == 0 ? -8.5 : 0.0;
            double z = (i & 4) == 0 ? -4.5 : 4.5;
            out = Math.max(out, -x * Math.sin(turn) + (y * Math.sin(nod) + z * Math.cos(nod)) * Math.cos(turn) + 0.7);
        }
        return Math.min(11.0, out);
    }

    /** ... on the arms the player sees come in from below in a scene through their own eyes ({@link CosyBody#own}). */
    public static void own(int worn, double[] c, CosyBody.Figure f, DuoProps.Paint to) {
        double[][] a = new double[3][3];
        for (Wear place : Wear.values()) {
            Jewel jewel = (OWN & Worn.bit(place)) != 0 ? null : Wear.at(worn, place);
            boolean right = place != Wear.LEFT_HAND;
            if (jewel != null && CosyBody.ownArm(c, right ? 0 : 1, a)) {
                double px = CosyScene.MINE / 16.0;
                arm(CosyLimb.reached(a[0], a[1], a[2], px), px, jewel, place, right, f.slim(), to);
            }
        }
    }

    /** A jewel on a forearm bent as {@code b} has it (CosyLimb.bend): as far from the finger tips as on any arm, however far that one stretches. */
    private static void arm(double[] b, double px, Jewel jewel, Wear place, boolean right, boolean slim, DuoProps.Paint to) {
        double[] y = {b[3] - b[0], b[4] - b[1], b[5] - b[2]};
        CosyLimb.unit(y);
        double[] x = {b[6], b[7], b[8]};
        double[] z = CosyLimb.cross(x, y);
        double mid = (right ? -1.0 : 1.0) * (slim ? 0.5 : 1.0);
        on((mx, my, mz, out) -> {
            for (int i = 0; i < 3; i++) {
                out[i] = b[3 + i] + (x[i] * (mx - mid) + y[i] * (my - 10.0) + z[i] * mz) * px;
            }
        }, JewelMesh.arm(jewel, place, right, slim), to);
    }

    /** Which way is down, in the head's own frame. */
    private static double[] down(double[] c, int body) {
        double[] up = CosyScene.up(c);
        double[] o = new double[3];
        double[] p = new double[3];
        double[] down = new double[3];
        CosyScene.head(c, body, 0.0, 0.0, 0.0, o);
        for (int k = 0; k < 3; k++) {
            CosyScene.head(c, body, k == 0 ? 1.0 : 0.0, k == 1 ? 1.0 : 0.0, k == 2 ? 1.0 : 0.0, p);
            double[] axis = {p[0] - o[0], p[1] - o[1], p[2] - o[2]};
            CosyLimb.unit(axis);
            down[k] = -CosyLimb.dot(axis, up);
        }
        return down;
    }

    private static void on(Place part, JewelMesh mesh, DuoProps.Paint to) {
        give(part, mesh::plain, to);
    }

    private static void give(Place part, java.util.function.Consumer<JewelMesh.Sink> faces, DuoProps.Paint to) {
        double[] p = new double[3];
        double[] o = new double[3];
        faces.accept((at, nx, ny, nz, rgb) -> {
            double[] q = new double[12];
            for (int i = 0; i < 12; i += 3) {
                part.at(at[i], at[i + 1], at[i + 2], p);
                System.arraycopy(p, 0, q, i, 3);
            }
            part.at(at[0] + nx, at[1] + ny, at[2] + nz, o);
            double[] n = {o[0] - q[0], o[1] - q[1], o[2] - q[2]};
            CosyLimb.unit(n);
            to.face(rgb, q, n[0], n[1], n[2]);
        });
    }
}
