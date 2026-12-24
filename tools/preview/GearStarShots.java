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
import com.hexhaki.piece.dragon.FireMesh;
import com.hexhaki.piece.gear.StarArt;
import com.hexhaki.piece.gear.StarClock;
import com.hexhaki.piece.gomu.GomuArm;
import com.hexhaki.piece.gomu.GomuClock;
import com.hexhaki.piece.gomu.GomuScene;
import com.hexhaki.piece.radiance.Prism;
import java.util.ArrayList;
import java.util.List;

/**
 * Star Gun for FxPreview, the user at the scene's middle facing +z, the body it strikes {@code reach} blocks down the way:
 * {@code |xgun:t:reach[:haki]} the whole move at t ticks (wound up from 0, thrown at StarClock.WIND, the body flung after it bent);
 * {@code |xgun1:...} from the user's own eye.
 */
public final class GearStarShots {
    private GearStarShots() {
    }

    static final int SEED = 41;

    static boolean shot(FireMesh.Sink sink, double[] eye, String[] move) {
        if (!move[0].startsWith("xgun")) {
            return false;
        }
        boolean fp = move[0].endsWith("1");
        double t = GomuShots.arg(move, 1, 0.0);
        double reach = GomuShots.arg(move, 2, 12.0);
        boolean haki = GomuShots.arg(move, 3, 0.0) > 0.0;
        // everything behind the solid things, sorted by what is light and what is not, as the game's passes are
        List<double[]> quads = new ArrayList<>();
        List<int[]> colours = new ArrayList<>();
        FireMesh.Sink light = (xyz, argb) -> {
            quads.add(xyz.clone());
            colours.add(argb.clone());
        };
        Prism.begin(JikiShots.cards(sink), 1);
        try {
            gun(sink, light, eye, fp, t, reach, haki);
        } finally {
            Prism.end();
        }
        for (int k = 0; k < quads.size(); k++) {
            sink.quad(quads.get(k), colours.get(k));
        }
        return true;
    }

    static void gun(FireMesh.Sink sink, FireMesh.Sink light, double[] eye, boolean fp, double t, double reach, boolean haki) {
        int rim = haki ? 0xFF2A1A : 0;
        double[] s = GomuShots.shoulder(eye, false, fp);
        if (!fp) {
            GomuShots.body(sink, eye, true, false);
        }
        double[] at = {-eye[0], 1.8 * 0.64 - eye[1], reach - eye[2]};
        double[] w = GomuShots.unit(at, s);
        double far = Math.sqrt(Math.pow(at[0] - s[0], 2) + Math.pow(at[1] - s[1], 2) + Math.pow(at[2] - s[2], 2)) - StarClock.FULL * 0.9 - 0.15;
        double[] up = {0, 1, 0};
        double[] m = new double[3];
        GomuArm.Shape shape = new GomuArm.Shape();
        double coat = haki ? GomuClock.smooth(t / 14.0) : 0.0;
        double thrown = t - StarClock.WIND;
        double out = StarClock.out(far);
        double struck = thrown - out;
        double gone = struck - StarClock.BEND;
        GomuArm.thickness = fp ? GomuArm.NEAR : 1.0;
        double[] feet = {0.0, 0.0, reach};
        if (thrown < 0.0) {
            double r = StarClock.swelling(t);
            double[] d = new double[3];
            StarClock.drawn(t, d);
            double k = 1.0;
            if (fp) {
                k = 0.45;
                r *= 0.42;
                m[0] = s[0] - 0.1;
                m[1] = s[1] - 0.04;
                m[2] = s[2] + 0.66 + 0.02 * Math.sin(t * 2.7);
            } else {
                m[0] = s[0] - w[0] * d[0] - d[1];
                m[1] = s[1] - w[1] * d[0] + d[2];
                m[2] = s[2] - w[2] * d[0];
            }
            double[] f = fp ? w : GomuShots.unit(m, s);
            GomuScene.limb(GomuShots.out(sink), s, m, f[0], f[1], f[2], up, -0.6, r, shape, false, true, coat, rim, 2);
            StarArt.gather(light, m[0], m[1], m[2], f[0], f[1], f[2], t, r, k, haki, SEED);
            target(sink, eye, feet, -1.0, -1.0);
            return;
        }
        if (struck < 0.0) {
            double d = StarClock.fist(thrown, far);
            double turn = fp ? 0.0 : StarClock.turning(thrown);
            along(m, s, w, fp ? Math.max(0.6, d) : d);
            double[] p = new double[3];
            StarClock.drawn(StarClock.WIND, p);
            m[0] -= p[1] * turn;
            m[1] += p[2] * turn;
            double a = Math.PI * turn;
            double[] f = {w[0] * Math.cos(a) - Math.sin(a), w[1] * Math.cos(a), w[2] * Math.cos(a)};
            GomuScene.limb(GomuShots.out(sink), s, m, f[0], f[1], f[2], up, -0.6 + 0.6 * thrown / out, StarClock.thrown(thrown, far), shape, false, true, coat,
                rim, 2);
            target(sink, eye, feet, -1.0, -1.0);
        } else if (gone < 0.0) {
            along(m, s, w, far + StarClock.pressed(struck));
            StarClock.taut(struck, far, shape);
            GomuScene.limb(GomuShots.out(sink), s, m, w[0], w[1], w[2], up, 0.4 * struck / StarClock.BEND, StarClock.FULL * (1.0 + 0.03 * Math.sin(struck * 2.6)),
                shape, false, true, coat, rim, 2);
            target(sink, eye, feet, struck, -1.0);
            StarArt.press(light, at[0], at[1], at[2], w[0], w[1], w[2], struck, haki, SEED);
        } else {
            double from = far + StarClock.DEEP;
            along(m, s, w, StarClock.gone(gone, from, StarClock.PAST));
            StarClock.slack(gone, from, StarClock.PAST, shape);
            GomuScene.limb(GomuShots.out(sink), s, m, w[0], w[1], w[2], up, 0.4, StarClock.shrinking(gone, from), shape, false, true, coat, rim, 2);
            double[] line = new double[3 * 14];
            for (int k = 0; k < 14; k++) {
                double a = Math.max(0.0, gone - k);
                double z = 6.5 * (1.0 - Math.pow(0.91, a)) / 0.09;
                double y = 0.7 * (1.0 - Math.pow(0.98, a)) / 0.02 - 0.04 * a * a;
                line[k * 3] = feet[0] - eye[0];
                line[k * 3 + 1] = feet[1] + y + 0.9 - eye[1];
                line[k * 3 + 2] = feet[2] + 1.5 + z - eye[2];
            }
            target(sink, eye, new double[] {line[0] + eye[0], line[1] - 0.9 + eye[1], line[2] + eye[2]}, -1.0, gone);
            StarArt.trail(light, line, 14, 0.4, 1.0, haki, SEED);
            StarArt.burst(light, at[0] + w[0] * 1.5, at[1] + w[1] * 1.5, at[2] + w[2] * 1.5, w[0], w[1], w[2], gone, true, haki, SEED);
        }
        StarArt.flight(light, s[0], s[1], s[2], w[0], w[1], w[2], thrown, far, haki, SEED);
        GomuArm.thickness = 1.0;
    }

    static void along(double[] m, double[] s, double[] w, double d) {
        for (int k = 0; k < 3; k++) {
            m[k] = s[k] + w[k] * d;
        }
    }

    /** The body struck, facing the user, its skin cut small and moved as client/gear/RubberBody does. */
    static void target(FireMesh.Sink sink, double[] eye, double[] feet, double bent, double flung) {
        double[] from = new double[3];
        FireMesh.Sink fine = (xyz, argb) -> {
            double[] q = new double[12];
            double[] p = new double[3];
            for (int k = 0; k < 4; k++) {
                p[0] = xyz[k * 3] - from[0];
                p[1] = xyz[k * 3 + 1] - from[1];
                p[2] = xyz[k * 3 + 2] - from[2];
                if (bent >= 0.0) {
                    StarClock.fold(bent, 1.8 * 0.64, 1.8, p);
                } else if (flung >= 0.0) {
                    StarClock.wobble(flung, 1.8, p);
                }
                q[k * 3] = p[0] + feet[0] - eye[0];
                q[k * 3 + 1] = p[1] + feet[1] - eye[1];
                q[k * 3 + 2] = p[2] + feet[2] - eye[2];
            }
            sink.quad(q, argb);
        };
        // every face of it, whichever way it is turned once bent: only those turned to the eye are given, so it is looked at from all sides
        for (int k = 0; k < 6; k++) {
            java.util.Arrays.fill(from, 0.0);
            from[k / 2] = k % 2 == 0 ? 60.0 : -60.0;
            com.hexhaki.piece.horo.AstralArt.left(NikaShots.skin(fine), com.hexhaki.piece.client.npc.StylePoser.sample("none", 0.0F),
                new com.hexhaki.piece.style.StyleShow.Place(from[0], from[1], from[2], 180.0));
        }
    }
}
