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
import com.hexhaki.piece.lucci.LucciArt;
import com.hexhaki.piece.lucci.LucciForm;
import com.hexhaki.piece.lucci.LucciRules;
import com.hexhaki.piece.ushi.UshiArt;

/**
 * The Neko Neko no Mi's art in LucciPreview's shots (lucci/LucciArt, the very quads client/lucci/LucciFx draws), the form at the origin
 * facing +z: {@code |fang:age:width[:tilt][:d][:h]} a blade of air in flight (d the awakened form's black flame, h Armament), {@code
 * |cone:age[:d]} Rokuogan's shockwave from the fists, {@code |burst:age} Black Mane Breaker's, {@code |after:age} a slip's afterimage,
 * {@code |halo} the black flame ribbon round the awakened head (sized as the game sizes it), {@code |stomp:age} Tekkai Breaker's dust, {@code |ring:age} a
 * blow's ring of shock.
 */
public final class LucciShots {
    private LucciShots() {
    }

    static boolean shot(FireMesh.Sink sink, double[] eye, String[] move, float seconds) {
        double ex = eye[0];
        double ey = eye[1];
        double ez = eye[2];
        double age = move.length > 1 ? Double.parseDouble(move[1]) : 2;
        boolean dark = java.util.Arrays.asList(move).contains("d");
        boolean haki = java.util.Arrays.asList(move).contains("h");
        switch (move[0]) {
            case "fang" -> {
                double width = move.length > 2 ? Double.parseDouble(move[2]) : LucciRules.RANKYAKU_WIDTH;
                double tilt = move.length > 3 && !move[3].equals("d") && !move[3].equals("h") ? Math.toRadians(Double.parseDouble(move[3])) : 0.0;
                double z = 1.2 + LucciRules.BLADE_SPEED * age;
                LucciArt.fang(sink, -ex, 1.5 - ey, z - ez, 0, 0, 1, -Math.cos(tilt), Math.sin(tilt), 0, width, age, 0.0, haki, dark, 5);
            }
            case "cone" -> LucciArt.cone(sink, -ex, 1.9 - ey, 1.0 - ez, 0, 0, 1, LucciRules.ROKU_REACH, LucciRules.ROKU_HALF, age, dark, 6);
            case "burst" -> LucciArt.burst(sink, -ex, -ey, -ez, LucciRules.BREAKER_RADIUS, age, 7);
            case "after" -> LucciArt.afterimage(sink, -1.6 - ex, -ey, -ez, LucciRules.AWAKENED_HEIGHT, 1, 0, age, 8);
            case "halo" -> {
                // as client/lucci/LucciFx sizes it: measured against the skinned body this frame
                com.hexhaki.piece.dragon.DragonModel m = LucciPreview.lastModel;
                com.hexhaki.piece.dragon.DragonPose pose = LucciPreview.lastPose;
                float[][] pos = new float[m.parts.length][];
                for (int i = 0; i < m.parts.length; i++) {
                    pos[i] = new float[m.parts[i].vertices() * 3];
                    pose.skin(m.parts[i], pos[i], new float[m.parts[i].vertices() * 3]);
                }
                float[] c = new float[3];
                float[] u = new float[3];
                LucciForm.haloPlace(m, pose, c, u);
                float r = LucciForm.haloRadius(m, pos, c, u);
                double[] at = LucciPreview.place(c[0], c[1], c[2]);
                double s = LucciForm.SCALE * LucciPreview.lastGrow;
                LucciArt.halo(sink, at[0] - ex, at[1] - ey, at[2] - ez, -u[0], u[1], -u[2], r * s, seconds, LucciForm.haloAlpha(r), 9);
            }
            case "stomp" -> UshiArt.slam(sink, -ex, -ey, -ez, LucciRules.TEKKAI_RADIUS, 0x7FB238, age, 10);
            case "ring" -> UshiArt.ring(sink, -ex, 1.4 - ey, 1.5 - ez, 0, 0, 1, 1.3, age, 11);
            default -> {
                return false;
            }
        }
        return true;
    }
}
