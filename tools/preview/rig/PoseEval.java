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

/** PoseEval body=x,y,z,pitch,yaw,roll ra=pitch,yaw,roll,bend la=.. rl=pitch,roll,bend,yaw(leg() order) ll=..: the key points. */
public class PoseEval {
    public static void main(String[] a) {
        float[][] p = new float[8][8];
        p[0][7] = 1;
        for (String arg : a) {
            String[] kv = arg.split("=");
            String[] v = kv[1].split(",");
            float[] f = new float[v.length];
            for (int i = 0; i < v.length; i++) f[i] = Float.parseFloat(v[i]);
            switch (kv[0]) {
                case "body" -> { for (int i = 0; i < 6; i++) p[0][i] = f[i]; }
                case "head" -> { p[1][3] = f[0]; p[1][4] = f[1]; p[1][5] = f[2]; p[1][7] = 1; }
                case "ra", "la" -> { int part = kv[0].equals("ra") ? 2 : 3; p[part][3] = f[0]; p[part][4] = f[1]; p[part][5] = f[2]; p[part][6] = f[3]; p[part][7] = 1; }
                default -> { int part = kv[0].equals("rl") ? 4 : 5; p[part][3] = f[0]; p[part][5] = f[1]; p[part][6] = f[2]; p[part][4] = f.length > 3 ? f[3] : 0; p[part][7] = 1; }
            }
        }
        String[] names = {"", "", "right hand", "left hand", "right foot", "left foot"};
        for (int part = 2; part <= 5; part++) {
            double[] r = StyleRig.limb(p, part, 0.0, 0.0), j = StyleRig.limb(p, part, 0.5, 0.0), e = StyleRig.limb(p, part, 1.0, 0.0);
            System.out.printf("%-10s root %5.2f %5.2f %5.2f  joint %5.2f %5.2f %5.2f  end %5.2f %5.2f %5.2f%n", names[part], r[0], r[1], r[2], j[0], j[1], j[2], e[0], e[1], e[2]);
        }
        double[] hd = StyleRig.place(p, new double[] {0, -4, 0});
        double headLow = 9;
        for (int k = 0; k < 8; k++) {
            double[] c = StyleRig.place(p, new double[] {(k & 1) == 0 ? -4 : 4, (k & 2) == 0 ? -8 : 0, (k & 4) == 0 ? -4 : 4});
            headLow = Math.min(headLow, c[1]);
        }
        double[] hip = StyleRig.place(p, new double[] {0, 12, 0});
        double low = 9;
        for (int part = 2; part <= 5; part++) for (int lower = 0; lower < 2; lower++) {
            double[] c = StyleRig.half(p, part, lower == 1, 0);
            for (int k = 0; k < 8; k++) low = Math.min(low, c[k * 3 + 1]);
        }
        System.out.printf("head %5.2f %5.2f %5.2f  hips %5.2f %5.2f %5.2f  lowest %5.2f  head lowest %5.2f%n", hd[0], hd[1], hd[2], hip[0], hip[1], hip[2], low, headLow);
    }
}
