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

/**
 * LimbSolve part body bend target [knee] [ranges]: the limb's angles (leg: pitch roll bend yaw as style_anims' leg(); arm: pitch yaw roll
 * bend as arm()) that put its end on target, given the body's channels. part: rl ll ra la. body: x,y,z,pitch,yaw,roll. target x,y,z.
 * Optional: knee=x,y,z (the joint pulled toward it, weight 0.5), p=lo:hi r=lo:hi y=lo:hi ranges.
 */
public class LimbSolve {
    public static void main(String[] a) {
        int part = switch (a[0]) { case "rl" -> 4; case "ll" -> 5; case "ra" -> 2; default -> 3; };
        String[] b = a[1].split(",");
        float bend = Float.parseFloat(a[2]);
        String[] t = a[3].split(",");
        double tx = Double.parseDouble(t[0]), ty = Double.parseDouble(t[1]), tz = Double.parseDouble(t[2]);
        double[] knee = null;
        float plo = -240, phi = 120, rlo = -200, rhi = 200, ylo = -60, yhi = 60;
        for (int i = 4; i < a.length; i++) {
            String[] kv = a[i].split("=");
            String[] v = kv[1].split("[:,]");
            switch (kv[0]) {
                case "knee" -> knee = new double[] {Double.parseDouble(v[0]), Double.parseDouble(v[1]), Double.parseDouble(v[2])};
                case "p" -> { plo = Float.parseFloat(v[0]); phi = Float.parseFloat(v[1]); }
                case "r" -> { rlo = Float.parseFloat(v[0]); rhi = Float.parseFloat(v[1]); }
                case "y" -> { ylo = Float.parseFloat(v[0]); yhi = Float.parseFloat(v[1]); }
                default -> { }
            }
        }
        float[][] p = new float[8][8];
        for (int i = 0; i < 6; i++) p[0][i] = Float.parseFloat(b[i]);
        p[0][7] = 1;
        p[part][7] = 1;
        p[part][6] = bend;
        boolean legPart = part >= 4;
        double best = 1e9; float[] sol = null;
        for (float pitch = plo; pitch <= phi; pitch += 2) for (float roll = rlo; roll <= rhi; roll += 2) for (float yaw = ylo; yaw <= yhi; yaw += 6) {
            p[part][3] = pitch; p[part][4] = yaw; p[part][5] = roll;
            double[] f = StyleRig.limb(p, part, 1.0, 0.0);
            double d = Math.hypot(Math.hypot(f[0] - tx, f[1] - ty), f[2] - tz);
            if (knee != null) {
                double[] k = StyleRig.limb(p, part, 0.5, 0.0);
                d += 0.5 * Math.hypot(Math.hypot(k[0] - knee[0], k[1] - knee[1]), k[2] - knee[2]);
            }
            d += (Math.abs(yaw) + Math.abs(roll) * 0.2 + Math.abs(pitch) * 0.1) * 0.0004;
            if (d < best) { best = d; sol = new float[] {pitch, roll, yaw}; }
        }
        p[part][3] = sol[0]; p[part][4] = sol[2]; p[part][5] = sol[1];
        double[] f = StyleRig.limb(p, part, 1.0, 0.0);
        double[] k = StyleRig.limb(p, part, 0.5, 0.0);
        double[] r = StyleRig.limb(p, part, 0.0, 0.0);
        String call = legPart ? String.format("leg(%.0f, %.0f, %.0f, %.0f)", sol[0], sol[1], bend, sol[2])
            : String.format("arm(%.0f, %.0f, %.0f, %.0f)", sol[0], sol[2], sol[1], bend);
        System.out.printf("%s  root %.2f %.2f %.2f  joint %.2f %.2f %.2f  end %.2f %.2f %.2f  (err %.3f)%n", call, r[0], r[1], r[2], k[0], k[1], k[2], f[0], f[1], f[2], best);
    }
}
