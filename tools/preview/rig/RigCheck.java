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
package com.hexhaki.piece.style;

import com.hexhaki.piece.client.npc.StylePoser;

/**
 * A clip's key points tick by tick on the rig (style/StyleRig): the feet, the right knee, the hands, the head, the lowest corner of the
 * body and its yaw and pitch, in the player's frame (x to the left, y up from the feet, z ahead; blocks). Usage, after
 * python3 tools/style_anims.py and compiling client/npc/StylePoses: RigCheck clip [from to step]; a bare name is a Black Leg clip.
 */
public class RigCheck {
    public static void main(String[] a) {
        String n = a[0].startsWith("style_") ? a[0] : "style_black_leg_" + a[0];
        float from = a.length > 1 ? Float.parseFloat(a[1]) : 0, to = a.length > 2 ? Float.parseFloat(a[2]) : 30, step = a.length > 3 ? Float.parseFloat(a[3]) : 1;
        System.out.println(n + "   (x: + left, y: up from the feet, z: + forward; blocks)");
        System.out.println("   t |   right foot      |   right knee      |   left foot       |   right hand      |   left hand       |   head            | lowest | yaw pitch");
        for (float t = from; t <= to + 1e-4; t += step) {
            float[][] p = StylePoser.sample(n, t);
            double[] rf = StyleRig.limb(p, StyleRig.RIGHT_LEG, 1.0, 0.0);
            double[] lf = StyleRig.limb(p, StyleRig.LEFT_LEG, 1.0, 0.0);
            double[] rh = StyleRig.limb(p, StyleRig.RIGHT_ARM, 1.0, 0.0);
            double[] lh = StyleRig.limb(p, StyleRig.LEFT_ARM, 1.0, 0.0);
            double[] rk = StyleRig.limb(p, StyleRig.RIGHT_LEG, 0.5, 0.0);
            double[] hd = StyleRig.place(p, new double[] {0, -4, 0});
            double low = 9;
            for (int part = 2; part <= 5; part++) {
                for (int lower = 0; lower < 2; lower++) {
                    double[] c = StyleRig.half(p, part, lower == 1, 0);
                    for (int k = 0; k < 8; k++) low = Math.min(low, c[k * 3 + 1]);
                }
            }
            System.out.printf("%4.1f | %5.2f %5.2f %5.2f | %5.2f %5.2f %5.2f | %5.2f %5.2f %5.2f | %5.2f %5.2f %5.2f | %5.2f %5.2f %5.2f | %5.2f %5.2f %5.2f | %6.2f | %4.0f %4.0f%n", t,
                rf[0], rf[1], rf[2], rk[0], rk[1], rk[2], lf[0], lf[1], lf[2], rh[0], rh[1], rh[2], lh[0], lh[1], lh[2], hd[0], hd[1], hd[2], low, p[0][4] * p[0][7], p[0][3] * p[0][7]);
        }
    }
}
