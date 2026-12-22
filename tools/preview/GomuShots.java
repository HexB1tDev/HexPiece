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
import com.hexhaki.piece.gomu.GomuArm;
import com.hexhaki.piece.gomu.GomuArt;
import com.hexhaki.piece.gomu.GomuClock;
import com.hexhaki.piece.gomu.GomuScene;
import java.awt.image.BufferedImage;

/**
 * The Nika fruit's base form for FxPreview, the user's own skin (art/user_skin.png) standing at the scene's middle facing +z, its struck or
 * grabbed body down the way. Shots after the camera: {@code |gwind:t[:haki]} Jet Pistol wound up for t; {@code |gjet:t:charge[:haki]} let
 * go t ticks ago; {@code |gbang:age:size[:haki]}; {@code |gjab:age:size[:haki]} a Gatling fist landing; {@code |grock:t:reach[:haki]} the Rocket's hands; {@code |gfly:t[:haki]} its flight;
 * {@code |ggat:t[:haki[:ending]]} the Gatling; {@code |gswing:t:reach} the Swing's arm to a grip up ahead; {@code |gbounce:age} a bullet
 * off the rubber; {@code |gribbon:n} Gear 5's cloud ribbon as it is drawn (n 2: with the original's inner strand). A name ending in 1 ("gjet1") draws the first person's arm (the shoulder by the camera, no body).
 */
public final class GomuShots {
    private GomuShots() {
    }

    static final int SEED = 77;
    static BufferedImage skin;
    static final double[][] UPRIGHT = {{0, 1, 0}, {-1, 0, 0}, {0, 0, 1}};

    static boolean shot(FireMesh.Sink sink, double[] eye, String[] move) {
        if (!move[0].startsWith("g") || move[0].length() < 4) {
            return false;
        }
        boolean fp = move[0].endsWith("1");
        String name = fp ? move[0].substring(0, move[0].length() - 1) : move[0];
        double t = arg(move, 1, 0.0);
        GomuArm.thickness = fp && !name.equals("ggat") ? GomuArm.NEAR : 1.0;
        FireMesh.Sink air = !fp ? sink : (xyz, argb) -> {
            int[] c = new int[4];
            for (int k = 0; k < 4; k++) {
                double d = Math.sqrt(xyz[k * 3] * xyz[k * 3] + xyz[k * 3 + 1] * xyz[k * 3 + 1] + xyz[k * 3 + 2] * xyz[k * 3 + 2]);
                c[k] = (int) ((argb[k] >>> 24) * GomuClock.clamp(0.2 + 0.8 * (d - 0.8) / 6.0, 0.2, 1.0)) << 24 | argb[k] & 0xFFFFFF;
            }
            sink.quad(xyz, c);
        };
        switch (name) {
            case "gwind" -> {
                double coat = arg(move, 2, 0.0) * Math.min(1.0, t / 8.0);
                double[] s = shoulder(eye, false, fp);
                if (!fp) {
                    body(sink, eye, true, false);
                }
                double[] w = aim(s, eye, 0.0);
                double d = GomuClock.pulled(t);
                double[] m = {s[0] + w[0] * d, s[1] + w[1] * d, s[2] + w[2] * d};
                GomuScene.limb(out(sink), s, m, w[0], w[1], w[2], UPRIGHT[0], -1.4, GomuClock.woundRadius(t), new GomuArm.Shape(), false, true, coat,
                    coat > 0 ? 0xFF2A1A : 0, 2);
                GomuArt.wound(air, m[0], m[1], m[2], w[0], w[1], w[2], t, 0.8, SEED);
            }
            case "gjet" -> {
                double charge = arg(move, 2, 0.5);
                double coat = arg(move, 3, 0.0);
                double reach = GomuClock.range(charge);
                double[] s = shoulder(eye, false, fp);
                if (!fp) {
                    body(sink, eye, true, false);
                }
                double[] w = aim(s, eye, reach);
                double d = GomuClock.fist(t, reach);
                double[] m = {s[0] + w[0] * d, s[1] + w[1] * d, s[2] + w[2] * d};
                GomuArm.Shape shape = new GomuArm.Shape();
                GomuClock.shape(t, reach, shape);
                double r = GomuClock.radius(t, reach, charge);
                GomuScene.limb(out(sink), s, m, w[0], w[1], w[2], UPRIGHT[0], GomuClock.twist(t, reach), r, shape, false, true, coat,
                    coat > 0 ? 0xFF2A1A : 0, 2);
                if (!fp) {
                    GomuArt.pop(sink, s[0], s[1], s[2], w[0], w[1], w[2], t, 0.42, SEED);
                }
                GomuArt.torn(air, s[0], s[1], s[2], w[0], w[1], w[2], t, reach, GomuClock.size(charge));
                double hit = t - GomuClock.out(reach);
                double at = reach + GomuClock.size(charge) * 0.8;
                HieShots.body(sink, s[0] + w[0] * (at + 0.2), -eye[1], s[2] + w[2] * (at + 0.2));
                GomuArt.bang(sink, s[0] + w[0] * at, s[1] + w[1] * at, s[2] + w[2] * at, w[0], w[1], w[2], hit, GomuClock.size(charge),
                    coat > 0 ? 0xFF2A1A : 0, SEED);
            }
            case "gbang" -> GomuArt.bang(sink, -eye[0], 1.3 - eye[1], -eye[2], 0, 0, 1, t, arg(move, 2, 0.6), arg(move, 3, 0) > 0 ? 0xFF2A1A : 0, SEED);
            case "grock", "gfly" -> {
                boolean fly = name.equals("gfly");
                double reach = fly ? Math.max(2.2, 14.0 - 2.6 * t) : arg(move, 2, 12.0);
                double coat = arg(move, fly ? 2 : 3, 0.0);
                if (!fp) {
                    body(sink, eye, true, true);
                }
                double k = fly ? 1.0 : GomuClock.reached(t, reach);
                for (int side = 0; side < 2; side++) {
                    boolean left = side == 1;
                    double[] s = shoulder(eye, left, fp);
                    double[] grip = {(left ? 0.3 : -0.3) - eye[0], 1.15 - eye[1], reach - eye[2]};
                    double[] m = new double[3];
                    for (int c = 0; c < 3; c++) {
                        m[c] = s[c] + (grip[c] - s[c]) * Math.max(0.03, k);
                    }
                    double[] w = unit(m, s);
                    GomuArm.Shape shape = new GomuArm.Shape();
                    shape.wave = fly ? 0.0 : 0.12 * (1.0 - k);
                    shape.phase = t * 2.2;
                    shape.by = fly ? 0.0 : -0.02 * reach * k;
                    GomuScene.limb(out(sink), s, m, w[0], w[1], w[2], UPRIGHT[0], left ? 0.35 : -0.35, 0.17 + 0.1 * k, shape, left, true, coat,
                        coat > 0 ? 0xFF2A1A : 0, 2);
                }
                HieShots.body(sink, -eye[0], -eye[1], reach + 0.25 - eye[2]);
                if (fly) {
                    GomuArt.dash(sink, -eye[0], 0.95 - eye[1], -eye[2], 0, 0, 1, t, 0.9, SEED);
                }
            }
            case "ggat" -> {
                double coat = arg(move, 2, 0.0);
                if (!fp) {
                    body(sink, eye, true, true);
                }
                double[] ey = {-eye[0], 1.62 - eye[1], -eye[2]};
                if (fp) {
                    GomuScene.gatlingNear(out(sink), ey, UPRIGHT[2], UPRIGHT[1], UPRIGHT[0], t, arg(move, 4, 10.0), SEED, arg(move, 3, -1.0), true, coat,
                        coat > 0 ? 0xFF2A1A : 0, air);
                } else {
                    GomuScene.gatling(out(sink), shoulder(eye, false, false), shoulder(eye, true, false), ey, UPRIGHT[2], UPRIGHT[1], UPRIGHT[0], t,
                        arg(move, 4, 10.0), SEED, arg(move, 3, -1.0), true, coat, coat > 0 ? 0xFF2A1A : 0, sink);
                }
                HieShots.body(sink, -eye[0], -eye[1], arg(move, 4, 10.0) + 0.5 - eye[2]);
            }
            case "gswing" -> {
                double reach = arg(move, 2, 14.0);
                if (!fp) {
                    body(sink, eye, true, false);
                }
                double[] s = shoulder(eye, false, fp);
                double k = Math.min(1.0, t / GomuClock.rope(reach));
                double[] w = unit(new double[] {0.1, 0.62, 0.72}, new double[3]);
                double[] m = {s[0] + w[0] * reach * k, s[1] + w[1] * reach * k, s[2] + w[2] * reach * k};
                GomuArm.Shape shape = new GomuArm.Shape();
                shape.wave = 0.25 * (1.0 - k);
                shape.phase = t * 2.0;
                GomuScene.limb(out(sink), s, m, w[0], w[1], w[2], UPRIGHT[0], 0.0, 0.2, shape, false, true, 0.0, 0, 2);
            }
            case "gjab" -> GomuArt.jab(sink, -eye[0], 1.3 - eye[1], -eye[2], 0, 0, 1, t, arg(move, 2, 0.3), arg(move, 3, 0) > 0 ? 0xFF2A1A : 0, SEED);
            case "gbounce" -> {
                body(sink, eye, false, false);
                GomuArt.bounce(sink, 0.05 - eye[0], 1.15 - eye[1], 0.16 - eye[2], 0, 0, 1, t, SEED);
            }
            case "gribbon" -> {
                body(sink, eye, false, false);
                java.util.List<com.hexhaki.devilfruit.data.GearCloudShape.Strand> strands = t > 1.5
                    ? com.hexhaki.devilfruit.data.GearCloudShape.build(1.0F, 3.0F, 0.0F, 0.0F, 0.0F)
                    : com.hexhaki.piece.gear.NikaRibbon.build(1.0F, 3.0F, 0.0F, 0.0F, 0.0F);
                for (com.hexhaki.devilfruit.data.GearCloudShape.Strand strand : strands) {
                    for (com.hexhaki.devilfruit.data.GearCloudShape.Sample at : strand.samples()) {
                        // the torso's own frame: y down from the neck, z behind the back
                        FireMesh.cloud(sink, -at.x() - eye[0], 1.41 - at.y() * 0.9375 - eye[1], -at.z() - eye[2], at.radius(), 0.0, 0xFFFFFF, 0xE8EEF6,
                            0xBFCBDD, 1.0, 0.0, 3);
                    }
                }
            }
            case "gturn" -> {
                // Gear 5's burst out of the body t ticks after its key (the body's own clip: tools/anim_preview.py on nika_turn.json)
                body(sink, eye, false, false);
                GomuArt.turned(sink, -eye[0], -eye[1], -eye[2], t - com.hexhaki.piece.gear.NikaWake.OPEN, SEED);
            }
            default -> {
                return false;
            }
        }
        return true;
    }

    /** The way from the shoulder to the point the eye looks at {@code reach} blocks out (0: far away). */
    static double[] aim(double[] s, double[] eye, double reach) {
        double far = reach <= 0.0 ? 40.0 : reach;
        return unit(new double[] {-eye[0], 1.62 - eye[1], far - eye[2]}, s);
    }

    static double[] unit(double[] to, double[] from) {
        double x = to[0] - from[0];
        double y = to[1] - from[1];
        double z = to[2] - from[2];
        double l = Math.sqrt(x * x + y * y + z * z);
        return new double[] {x / l, y / l, z / l};
    }

    /** The shoulder, relative to the camera: the body's, or the first person's by the eye at (0, 1.62, 0). */
    static double[] shoulder(double[] eye, boolean left, boolean fp) {
        double side = left ? 1.0 : -1.0;
        return fp ? new double[] {0.34 * side - eye[0], 1.62 - 0.3 - eye[1], 0.12 - eye[2]} : new double[] {0.29 * side - eye[0], 1.29 - eye[1], -eye[2]};
    }

    /** The user's body without the arms the move draws itself. */
    static void body(FireMesh.Sink sink, double[] eye, boolean right, boolean left) {
        com.hexhaki.piece.horo.AstralArt.Skin all = NikaShots.skin(sink);
        com.hexhaki.piece.horo.AstralArt.left((xyz, uv, argb, nx, ny, nz) -> {
            int u = (int) Math.floor(Math.min(uv[0], uv[2]) * 64 + 0.01);
            int v = (int) Math.floor(Math.min(uv[1], uv[5]) * 64 + 0.01);
            if (right && u >= 40 && u < 56 && v >= 16 && v < 48 || left && u >= 32 && u < 64 && v >= 48) {
                return;
            }
            all.quad(xyz, uv, argb, nx, ny, nz);
        }, com.hexhaki.piece.client.npc.StylePoser.sample("none", 0.0F), new com.hexhaki.piece.style.StyleShow.Place(-eye[0], -eye[1], -eye[2], 0.0));
    }

    /** The arms in the skin's own texels, the coat as it is. */
    static GomuScene.Out out(FireMesh.Sink sink) {
        if (skin == null) {
            try {
                skin = javax.imageio.ImageIO.read(new java.io.File("art/user_skin.png"));
            } catch (java.io.IOException failure) {
                throw new IllegalStateException(failure);
            }
        }
        GomuArm.Skin arm = (xyz, n, uv, rgb) -> texels(sink, xyz, n, uv, rgb);
        return new GomuScene.Out() {
            @Override
            public GomuArm.Skin arm() {
                return arm;
            }

            @Override
            public GomuArm.Skin sleeve() {
                return arm;
            }

            @Override
            public FireMesh.Sink coat() {
                return sink;
            }
        };
    }

    static int times(int a, int b, double k) {
        return (int) (((a >> 16) & 255) * ((b >> 16) & 255) / 255 * k) << 16 | (int) (((a >> 8) & 255) * ((b >> 8) & 255) / 255 * k) << 8
            | (int) ((a & 255) * (b & 255) / 255 * k);
    }

    static void texels(FireMesh.Sink sink, double[] p, double[] n, float[] uv, int[] rgb) {
        int across = 2;
        int down = Math.max(1, Math.min(8, (int) Math.ceil(Math.abs(uv[5] - uv[1]))));
        for (int i = 0; i < across; i++) {
            for (int j = 0; j < down; j++) {
                double s0 = i / (double) across;
                double s1 = (i + 1.0) / across;
                double t0 = j / (double) down;
                double t1 = (j + 1.0) / down;
                double sm = (s0 + s1) * 0.5;
                double tm = (t0 + t1) * 0.5;
                int u = (int) Math.floor(at(uv[0], uv[2], uv[4], uv[6], sm, tm));
                int v = (int) Math.floor(at(uv[1], uv[3], uv[5], uv[7], sm, tm));
                int texel = skin.getRGB(Math.max(0, Math.min(63, u)), Math.max(0, Math.min(63, v)));
                if (texel >>> 24 < 26) {
                    continue;
                }
                double nx = at(n[0], n[3], n[6], n[9], sm, tm);
                double ny = at(n[1], n[4], n[7], n[10], sm, tm);
                double nz = at(n[2], n[5], n[8], n[11], sm, tm);
                double shade = Math.min(1.0, 0.4 + 0.6 * (Math.max(0, nx * 0.2 + ny - nz * 0.7) / 1.24 + Math.max(0, -nx * 0.2 + ny + nz * 0.7) / 1.24));
                int c = 0xFF000000 | times(texel, FireMesh.mix(rgb[0], rgb[3], tm), shade);
                double[] q = new double[12];
                double[][] st = {{s0, t0}, {s1, t0}, {s1, t1}, {s0, t1}};
                for (int k = 0; k < 4; k++) {
                    for (int a = 0; a < 3; a++) {
                        q[k * 3 + a] = at(p[a], p[3 + a], p[6 + a], p[9 + a], st[k][0], st[k][1]);
                    }
                }
                // the skin is drawn before every effect, as the game draws its entities
                boolean was = BajrangShots.solid;
                BajrangShots.solid = true;
                sink.quad(q, new int[] {c, c, c, c});
                BajrangShots.solid = was;
            }
        }
    }

    /** Between a quad's corners (0 the start, 1 across, 2 across and down, 3 down). */
    static double at(double a, double b, double c, double d, double s, double t) {
        double top = a + (b - a) * s;
        double low = d + (c - d) * s;
        return top + (low - top) * t;
    }

    static double arg(String[] move, int i, double fallback) {
        return move.length > i ? Double.parseDouble(move[i]) : fallback;
    }
}
