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

import com.hexhaki.piece.dragon.FireMesh;

/**
 * 5.4.9: the boarding hook (fleet/BoardingHook) as a 3D mesh, made as the crate spear's is (fleet/SpearArt: FireMesh quads, faceted, shaded
 * by a fixed sun and the world's light), pure. A forged iron grapnel: its crown at the origin (it flies crown first), its shank running
 * back {@link #SHANK}, an eye at its end where its rope is tied ({@link #tie}), and {@link #PRONGS} prongs swept out and back from its
 * crown to sharp, upturned points, as an anchor's flukes. Built about its crown along its flight's yaw and pitch (an arrow's: forward is
 * (sin yaw cos pitch, sin pitch, cos yaw cos pitch)) and turned about its shank by {@code roll}, so the caller draws it with no turn of its
 * own. Drawn by client/fleet/BoardingHookRenderer and tools/crate_preview.py --hook.
 */
public final class HookArt {
    /** Crown to the eye's middle (blocks), the eye's radius, and where its rope is tied (the eye's far side), back from its crown. */
    public static final double SHANK = 0.6;
    public static final double EYE = 0.06;
    public static final double TIED = SHANK + EYE * 2.0;
    /** Its prongs, and their curve: (back from the crown, out from its shank) from the crown to their points, and their half widths. */
    static final int PRONGS = 3;
    static final double[][] PRONG = {{0.02, 0.03}, {0.05, 0.1}, {0.11, 0.17}, {0.2, 0.215}, {0.3, 0.225}, {0.38, 0.2}, {0.43, 0.15}};
    static final double PRONG_ROOT = 0.03;
    static final double PRONG_TIP = 0.003;
    static final double SHANK_HALF = 0.03;
    static final double CROWN_HALF = 0.055;
    static final double EYE_HALF = 0.016;
    static final int SIDES = 6;
    /** Its forged iron: the shank and crown darker, the prongs worn bright toward their points. */
    static final int IRON = 0x8E959E;
    static final int IRON_DARK = 0x4E545C;
    static final int IRON_BRIGHT = 0xD0D6DD;

    private HookArt() {
    }

    /** Where its rope is tied, from its crown (blocks). */
    public static double[] tie(double yaw, double pitch) {
        double[] f = SpearArt.forward(yaw, pitch);
        return new double[] {-f[0] * TIED, -f[1] * TIED, -f[2] * TIED};
    }

    /**
     * The hook about its crown at yaw and pitch (degrees, an arrow's) turned {@code roll} degrees about its shank, into {@code sink}, lit by
     * {@code light} (0 to 1) and faded by {@code alpha}.
     */
    public static void hook(FireMesh.Sink sink, double yaw, double pitch, double roll, double light, double alpha) {
        double[] f = SpearArt.forward(yaw, pitch);
        double[] b = new double[6];
        FireMesh.basis(f[0], f[1], f[2], b);
        double r = Math.toRadians(roll);
        double cr = Math.cos(r);
        double sr = Math.sin(r);
        double[] s = {b[0] * cr + b[3] * sr, b[1] * cr + b[4] * sr, b[2] * cr + b[5] * sr};
        double[] u = {b[3] * cr - b[0] * sr, b[4] * cr - b[1] * sr, b[5] * cr - b[2] * sr};
        SpearArt.Mesh m = new SpearArt.Mesh(sink, f, s, u, light, alpha);
        // the crown: a forged knob the prongs spring from
        m.disc(0.0, CROWN_HALF * 0.6, IRON_DARK);
        m.tube(0.0, 0.1, CROWN_HALF * 0.6, CROWN_HALF, IRON_DARK, IRON, 1);
        m.tube(0.1, 0.14, CROWN_HALF, SHANK_HALF, IRON, IRON_DARK, 1);
        // the shank
        m.tube(0.14, SHANK - EYE, SHANK_HALF, SHANK_HALF * 0.85, IRON, IRON_DARK, 4);
        // the eye: a ring in the shank's plane, its rope through its far side
        int around = 12;
        for (int i = 0; i < around; i++) {
            double a0 = Math.PI * 2.0 * i / around;
            double a1 = Math.PI * 2.0 * (i + 1) / around;
            rod(m, m.p(SHANK - Math.cos(a0) * EYE, Math.sin(a0) * EYE, 0.0), m.p(SHANK - Math.cos(a1) * EYE, Math.sin(a1) * EYE, 0.0),
                EYE_HALF, EYE_HALF, IRON_DARK, IRON_DARK);
        }
        // the prongs, swept out and back from the crown to their points
        for (int k = 0; k < PRONGS; k++) {
            double phi = Math.PI * 2.0 * k / PRONGS;
            double ca = Math.cos(phi);
            double sa = Math.sin(phi);
            for (int j = 0; j + 1 < PRONG.length; j++) {
                double t0 = (double) j / (PRONG.length - 1);
                double t1 = (double) (j + 1) / (PRONG.length - 1);
                double[] a = m.p(PRONG[j][0], PRONG[j][1] * ca, PRONG[j][1] * sa);
                double[] c = m.p(PRONG[j + 1][0], PRONG[j + 1][1] * ca, PRONG[j + 1][1] * sa);
                double ra = PRONG_ROOT + (PRONG_TIP - PRONG_ROOT) * t0 * t0;
                double rc = PRONG_ROOT + (PRONG_TIP - PRONG_ROOT) * t1 * t1;
                rod(m, a, c, ra, rc, FireMesh.mix(IRON, IRON_BRIGHT, t0), FireMesh.mix(IRON, IRON_BRIGHT, t1));
            }
        }
    }

    /** A round rod from {@code a} to {@code c} (its half width {@code ra} to {@code rc}, its colour {@code ca} to {@code cc}), capped. */
    static void rod(SpearArt.Mesh m, double[] a, double[] c, double ra, double rc, int ca, int cc) {
        double dx = c[0] - a[0];
        double dy = c[1] - a[1];
        double dz = c[2] - a[2];
        double length = Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (length < 1e-9) {
            return;
        }
        double[] b = new double[6];
        FireMesh.basis(dx / length, dy / length, dz / length, b);
        int col = FireMesh.mix(ca, cc, 0.5);
        double[][] ringA = new double[SIDES][];
        double[][] ringC = new double[SIDES][];
        for (int i = 0; i < SIDES; i++) {
            double t = Math.PI * 2.0 * (i + 0.5) / SIDES;
            double ox = b[0] * Math.cos(t) + b[3] * Math.sin(t);
            double oy = b[1] * Math.cos(t) + b[4] * Math.sin(t);
            double oz = b[2] * Math.cos(t) + b[5] * Math.sin(t);
            ringA[i] = new double[] {a[0] + ox * ra, a[1] + oy * ra, a[2] + oz * ra};
            ringC[i] = new double[] {c[0] + ox * rc, c[1] + oy * rc, c[2] + oz * rc};
        }
        for (int i = 0; i < SIDES; i++) {
            int n = (i + 1) % SIDES;
            m.face(new double[][] {ringA[i], ringA[n], ringC[n], ringC[i]}, col);
        }
        if (rc > PRONG_TIP * 1.5) {
            for (int i = 0; i < SIDES; i++) {
                m.face(new double[][] {c, ringC[i], ringC[(i + 1) % SIDES]}, cc);
            }
        }
    }
}
