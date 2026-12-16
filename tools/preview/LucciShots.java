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
import com.hexhaki.piece.lucci.AwakenedArt;
import com.hexhaki.piece.lucci.AwakenedRules;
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

    /** The striking hand of Six Styles' {@code step} as its blow lands (placed, blocks). */
    static double[] hand(int step) {
        String[] clips = {"m1_1_rising_r", "m1_2_cross_l", "m1_3_sweep_r", "m1_4_falling_l", "m1_5_launcher"};
        double[] h = at(clips[step], AwakenedRules.SIX_AT[step] / 20.0F, step % 2 == 0 ? "hand_r" : "hand_l");
        return h;
    }

    /** A bone of the awakened form at {@code seconds} into {@code clip} (placed, blocks); the preview's pose is left at it. */
    static double[] at(String clip, float seconds, String bone) {
        LucciPreview.lastPose = LucciPreview.posed("awakened", clip, Math.max(0.0F, seconds), 1.0F);
        LucciPreview.lastModel = LucciPreview.MODELS.get("awakened");
        return LucciPreview.bone(bone);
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
            case "after" -> LucciArt.afterimage(sink, -1.6 - ex, -ey, -ez, LucciRules.AWAKENED_HEIGHT, 1, 0, age, 8);
            // 6.3.0: the awakened leopard's own moves (lucci/AwakenedArt), the one caught as the figure (LucciPreview's third part)
            case "six" -> {
                int step = move.length > 2 ? Integer.parseInt(move[2]) : 0;
                double[] h = hand(step);
                AwakenedArt.six(sink, h[0] - ex, h[1] - ey, h[2] + 0.4 - ez, 0, 0, 1, step, age, 20 + step);
            }
            case "jab" -> AwakenedArt.jab(sink, 0.2 - ex, 1.6 - ey, 1.9 - ez, 0, 0, 1, age, 21);
            case "thrust" -> AwakenedArt.thrust(sink, -ex, 1.5 - ey, 2.0 - ez, 0, 0, 1, age, 22);
            case "wall" -> AwakenedArt.wall(sink, -ex, 1.0 - ey, 3.0 - ez, age, 23);
            case "kick" -> AwakenedArt.kick(sink, -ex, 1.4 - ey, 1.2 - ez, 0, 0, 1, age, 24);
            case "bolt" -> {
                double z = 1.5 + AwakenedRules.SONIC_SPEED * age;
                AwakenedArt.bolt(sink, -ex, 1.6 - ey, z - ez, 0, 0, 1, age, 0.0, 25);
            }
            case "blast" -> AwakenedArt.blast(sink, -ex, 1.4 - ey, 3.0 - ez, AwakenedRules.SONIC_RADIUS, age, 26);
            case "dash" -> AwakenedArt.dash(sink, -ex, 1.6 - ey, -9.0 - ez, -ex, 1.6 - ey, -0.5 - ez, age, 27);
            case "flash" -> AwakenedArt.flash(sink, -ex, 1.5 - ey, 1.7 - ez, 0, 0, 1, 1.4, age, 28);
            case "star" -> AwakenedArt.starburst(sink, -ex, 1.2 - ey, 2.0 - ez, age, 29);
            case "orb" -> AwakenedArt.orb(sink, -ex, 1.4 - ey, 2.0 - ez, age, 30);
            case "strike" -> AwakenedArt.strike(sink, -ex, 1.2 - ey, -ez, 0.7, 0, 0.7, age, 31 + (int) (move.length > 2 ? Double.parseDouble(move[2]) : 0));
            case "step" -> {
                double[] f = LucciPreview.bone("foot_r");
                AwakenedArt.step(sink, f[0] - ex, f[1] - 0.1 - ey, f[2] - ez, age);
            }
            case "crown" -> {
                double[] c = LucciPreview.bone("hips");
                AwakenedArt.crown(sink, c[0] - ex, c[1] + 0.6 - ey, c[2] - ez, 0, 1, age);
            }
            case "gather" -> {
                double[] a = LucciPreview.bone("hand_r");
                double[] b = LucciPreview.bone("hand_l");
                AwakenedArt.gather(sink, (a[0] + b[0]) * 0.5 - ex, (a[1] + b[1]) * 0.5 + 0.3 - ey, (a[2] + b[2]) * 0.5 - ez, age, seconds * 20.0, 32);
            }
            case "pillar" -> {
                double after = move.length > 2 ? Double.parseDouble(move[2]) : -1.0;
                double[] c = LucciPreview.bone("hips");
                AwakenedArt.pillar(sink, c[0] - ex, 9.0 - ey, c[2] - ez, c[0] - ex, -ey, c[2] + 1.1 - ez, age, after, 33);
            }
            case "demise" -> AwakenedArt.demise(sink, -ex, -ey, 1.15 - ez, age, 34);
            case "trail" -> {
                // the limbs' last ticks, as client/lucci/LucciFx keeps them
                String clip = move.length > 2 ? move[2] : "b_heavens_demise";
                String[] limbs = {"hand_r", "hand_l", "foot_r", "foot_l"};
                int n = 9;
                for (int l = 0; l < limbs.length; l++) {
                    double[] pts = new double[n * 3];
                    for (int i = 0; i < n; i++) {
                        double[] q = LucciShots.at(clip, seconds - i * 0.05F, limbs[l]);
                        pts[i * 3] = q[0] - ex;
                        pts[i * 3 + 1] = q[1] - ey;
                        pts[i * 3 + 2] = q[2] - ez;
                    }
                    AwakenedArt.trail(sink, pts, n, 0.22, l % 2 == 0 ? AwakenedArt.GOLD : 0xEAF4FF, 0.95);
                }
                LucciShots.at(clip, seconds, "hips");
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
