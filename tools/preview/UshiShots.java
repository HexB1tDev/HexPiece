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
import com.hexhaki.piece.sixpowers.Rankyaku;
import com.hexhaki.piece.sixpowers.SixArt;
import com.hexhaki.piece.ushi.KakuRig;
import com.hexhaki.piece.ushi.UshiArt;
import com.hexhaki.piece.ushi.UshiRules;

/**
 * The Ushi Ushi no Mi's previews (ushi/UshiArt and sixpowers/SixArt's Yoru blades, the very quads client/ushi/UshiFx draws), in FxPreview, the
 * user's feet at the origin facing +z: {@code |upuff:age[:radius]} the dust as the form changes, {@code |uring:age[:size]} Shigan's ring
 * (the finger thrown), {@code |udash:age} Soru's two puffs, {@code |upress:age} Bigan's pressure ring at the muzzle, {@code |uslam:age} the
 * axe kick's landing 2 blocks ahead, {@code |ublade:age[:hybrid][:h]} Rankyaku's or Sky Slicer's Yoru blade in flight (h: Armament), {@code
 * |utrail:seconds} the neck sweep's amber trail at that moment of its clip (the baked model on the class path). The human figure is
 * posed by the Six Powers clips the fruit's own copy (the preview's poser knows the styles' clips).
 */
public final class UshiShots {
    private UshiShots() {
    }

    static boolean shot(FireMesh.Sink sink, double[] eye, String[] move) {
        double ex = eye[0];
        double ey = eye[1];
        double ez = eye[2];
        double age = move.length > 1 ? Double.parseDouble(move[1]) : 2;
        switch (move[0]) {
            case "upuff" -> {
                double radius = move.length > 2 ? Double.parseDouble(move[2]) : 1.7;
                IronShots.user(sink, "ushi_soru", 0, ex, ey, ez);
                UshiArt.puff(sink, -ex, -ey, -ez, radius, age, 3);
            }
            case "uring" -> {
                double size = move.length > 2 ? Double.parseDouble(move[2]) : 0.75;
                IronShots.user(sink, "style_six_powers_finger_r", UshiRules.SHIGAN_AT + age, ex, ey, ez);
                UshiArt.ring(sink, -ex, 1.45 - ey, 1.6 - ez, 0, 0, 1, size, age, 4);
            }
            case "udash" -> {
                IronShots.user(sink, "ushi_soru", UshiRules.SORU_FROM + age, ex, ey, ez - Math.min(UshiRules.SORU_DASH, age * UshiRules.SORU_SPEED));
                UshiArt.dash(sink, -ex, -ey, -ez, 0, 1, age, 5);
            }
            case "upress" -> UshiArt.pressure(sink, -ex, 3.5 - ey, 3.0 - ez, 0, -0.1, 0.995, age, 6);
            case "uslam" -> UshiArt.slam(sink, -ex, -ey, UshiRules.AXE_AHEAD - ez, UshiRules.AXE_RADIUS, 0x7FB238, age, 7);
            case "ublade" -> {
                boolean hybrid = move.length > 2 && move[2].equals("1");
                boolean haki = move[move.length - 1].equals("h");
                double width = hybrid ? UshiRules.SKY_WIDTH : UshiRules.RANKYAKU_WIDTH;
                double y = hybrid ? 3.0 : UshiRules.RANKYAKU_LAUNCH;
                if (!hybrid) {
                    IronShots.user(sink, "style_six_powers_blade", UshiRules.RANKYAKU_AT + age, ex, ey, ez);
                }
                double[] f = Rankyaku.frame(0, 0, 1);
                double z = UshiRules.RANKYAKU_AHEAD + UshiRules.BLADE_SPEED * age;
                SixArt.yoru(sink, -ex, y - ey, z - ez, 0, 0, 1, f[0], f[1], f[2], width, age, 0.0, haki, 8);
            }
            case "utrail" -> {
                KakuRig rig = KakuRig.get();
                if (rig == null) {
                    throw new IllegalStateException("the baked Kaku model is not on the class path");
                }
                int n = 8;
                double[] pts = new double[n * 3];
                double t = age;
                for (int i = 0; i < n; i++) {
                    double ti = Math.max(UshiRules.SWEEP_FROM - 0.02, Math.min(UshiRules.SWEEP_TO, t) - i * 0.025);
                    double[] p = KakuRig.place(rig.point(UshiRules.SWEEP, ti, "head", KakuRig.NOSE), 0.0, 1.0);
                    pts[i * 3] = p[0] - ex;
                    pts[i * 3 + 1] = p[1] - ey;
                    pts[i * 3 + 2] = p[2] - ez;
                }
                double alpha = t > UshiRules.SWEEP_TO ? 1.0 - (t - UshiRules.SWEEP_TO) / 0.15 : Math.min(1.0, (t - UshiRules.SWEEP_FROM) / 0.05);
                UshiArt.trail(sink, pts, n, 0.9, 0.85 * alpha);
            }
            default -> {
                return false;
            }
        }
        return true;
    }
}
