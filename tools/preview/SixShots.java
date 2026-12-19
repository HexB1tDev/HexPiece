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
import com.hexhaki.piece.sixpowers.Geppo;
import com.hexhaki.piece.sixpowers.Rankyaku;
import com.hexhaki.piece.sixpowers.SixArt;

/**
 * Six Powers' previews (sixpowers/SixArt, the very quads client/sixpowers/SixFx draws), in FxPreview: {@code |sgeppo:age[:step[:h]]}
 * a Moon Walk kick in the air (the user two blocks up), {@code |scharge:time:charge[:h]} Storm Leg charged (the breakdance and its
 * wind), {@code |srel:tick} its release, {@code |sblade:age:charge[:h]} the blade in flight along +z, {@code |scut:age} where it cut a
 * body ({@code h}: Armament Haki on).
 */
public final class SixShots {
    private SixShots() {
    }

    static boolean shot(FireMesh.Sink sink, double[] eye, String[] move) {
        double ex = eye[0];
        double ey = eye[1];
        double ez = eye[2];
        double age = move.length > 1 ? Double.parseDouble(move[1]) : 2;
        boolean haki = move[move.length - 1].equals("h");
        switch (move[0]) {
            case "sgeppo" -> {
                int step = move.length > 2 && !move[2].equals("h") ? Integer.parseInt(move[2]) : 0;
                double up = 2.0;
                IronShots.user(sink, Geppo.CLIPS[step % 2], age, ex, ey - up, ez);
                SixArt.geppo(sink, -ex, up - ey, -ez, age, step, haki, 11 + step);
            }
            case "scharge" -> {
                double charge = move.length > 2 && !move[2].equals("h") ? Double.parseDouble(move[2]) : 0.5;
                // 6.6.1: spun upside down on one hand where it stands
                double up = 0.0;
                float[][] pose = com.hexhaki.piece.client.npc.StylePoser.sample(Rankyaku.CHARGE_CLIP, (float) age);
                // turned round its hand as the renderer turns it (client/sixpowers/SixFx: Rankyaku.spin, against the game's yaw)
                double turn = age > Rankyaku.FLIP ? Math.toRadians(Rankyaku.spin(age) % 360.0) : 0.0;
                com.hexhaki.piece.horo.AstralArt.left(NikaShots.skin(sink), pose, new com.hexhaki.piece.style.StyleShow.Place(-ex, up - ey, -ez,
                    -turn));
                double legs = 0.5 * (com.hexhaki.piece.style.StyleRig.limb(pose, 4, 0.0, 1.0, 0.0)[1]
                    + com.hexhaki.piece.style.StyleRig.limb(pose, 5, 0.0, 1.0, 0.0)[1]);
                SixArt.charge(sink, -ex, up - ey, -ez, charge, age, haki, 7, legs);
            }
            case "srel" -> IronShots.user(sink, Rankyaku.RELEASE_CLIP, age, ex, ey, ez);
            case "sblade" -> {
                double charge = move.length > 2 && !move[2].equals("h") ? Double.parseDouble(move[2]) : 1.0;
                double width = Rankyaku.width(charge, haki);
                IronShots.user(sink, Rankyaku.RELEASE_CLIP, Rankyaku.KICK + age, ex, ey, ez);
                double z = 1.0 + age * Rankyaku.SPEED;
                double tilt = Math.toRadians(Rankyaku.TILT);
                // the span: the body's right (-x) rising by the tilt
                double ax = -Math.cos(tilt);
                double ay = Math.sin(tilt);
                SixArt.blade(sink, -ex, Rankyaku.LAUNCH - ey, z - ez, 0, 0, 1, ax, ay, 0, width, age, 0.0, haki, 5);
            }
            case "syoru" -> {
                // 6.2.2: the blade in Yoru's shape, laid flat and made of air
                double charge = move.length > 2 && !move[2].equals("h") ? Double.parseDouble(move[2]) : 1.0;
                double width = Rankyaku.width(charge, haki);
                double z = 1.0 + age * Rankyaku.SPEED;
                SixArt.yoru(sink, -ex, Rankyaku.LAUNCH - ey, z - ez, 0, 0, 1, -1, 0, 0, width, age, 0.0, haki, 5);
            }
            case "scut" -> {
                HieShots.body(sink, -ex, -ey, 2.5 - ez);
                double tilt = Math.toRadians(Rankyaku.TILT);
                SixArt.cut(sink, -ex, 1.1 - ey, 2.5 - ez, 0, 0, 1, -Math.cos(tilt), Math.sin(tilt), 0, age, haki, 3);
            }
            default -> {
                return false;
            }
        }
        return true;
    }
}
