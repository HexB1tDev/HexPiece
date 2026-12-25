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
import com.hexhaki.piece.horo.AstralArt;
import com.hexhaki.piece.npc.Gesture;
import com.hexhaki.piece.npc.GesturePose;
import com.hexhaki.piece.npc.Kiss;
import com.hexhaki.piece.npc.KissArt;
import com.hexhaki.piece.style.StyleShow;
import java.awt.image.BufferedImage;

/**
 * The romance's scenes for two (npc/Kiss) for FxPreview, the player (art/user_skin.png) at the scene's middle facing +z, the partner in
 * front: {@code |kiss:NAME:t[:side]} through the scene's own camera, {@code |kissat:NAME:t} from the shot's own; NAME one of npc/Kiss, or
 * PARTED (the kiss on the lips let go).
 */
public final class KissShots {
    private KissShots() {
    }

    /** The partner of these pictures: a townsperson by number (PARTNER, civilian_1), a woman unless HIM is set. */
    static final boolean HER = System.getenv("HIM") == null;
    static final String WHO = System.getenv("PARTNER") == null ? "1" : System.getenv("PARTNER");

    static BufferedImage partner;
    static BufferedImage closed;

    static Kiss kiss(String[] move) {
        return move[1].equals("PARTED") ? Kiss.LIPS : Kiss.valueOf(move[1]);
    }

    /** The scene's own camera as an {@code e:} shot (its yaw 0 from +z). */
    static String camera(String[] move) {
        double[] cam = new double[3];
        double[] aim = new double[3];
        double t = GomuShots.arg(move, 2, 0.0) + (move[1].equals("PARTED") ? 90.0 : 0.0);
        kiss(move).camera(t, (int) GomuShots.arg(move, 3, 1.0), cam, aim);
        // the player's right is -x
        double dx = -(cam[0] - aim[0]);
        double dy = cam[1] - aim[1];
        double dz = cam[2] - aim[2];
        double dist = Math.sqrt(dx * dx + dy * dy + dz * dz);
        return String.format(java.util.Locale.ROOT, "e:%.3f:%.3f:%.3f:%.3f:%.3f:%.3f", Math.toDegrees(Math.atan2(dx, dz)),
            Math.toDegrees(Math.asin(dy / dist)), dist, -aim[0], aim[1], aim[2]);
    }

    static boolean shot(FireMesh.Sink sink, double[] eye, String[] move) {
        if (!move[0].startsWith("kiss")) {
            return false;
        }
        try {
            if (partner == null) {
                partner = javax.imageio.ImageIO.read(new java.io.File("src/main/resources/assets/hexhaki/textures/piece/npc/civilian_" + WHO + ".png"));
                closed = javax.imageio.ImageIO.read(new java.io.File("src/main/resources/assets/hexhaki/textures/piece/npc/civilian_" + WHO + "_closed.png"));
            }
        } catch (java.io.IOException failure) {
            throw new IllegalStateException(failure);
        }
        boolean parted = move[1].equals("PARTED");
        Kiss kiss = kiss(move);
        double t = GomuShots.arg(move, 2, 0.0);
        double at = kiss == Kiss.LIPS && !parted && t > Kiss.AGAIN + Kiss.ROUND ? Kiss.AGAIN + (t - Kiss.AGAIN) % Kiss.ROUND : t;
        // the bodies are drawn before every effect, as the game draws its entities
        double[] feet = {-eye[0], -eye[1], Kiss.FACE - eye[2]};
        double[] sized = {1.0, 1.0};
        AstralArt.Skin skin = NikaShots.skin((xyz, argb) -> {
            boolean was = BajrangShots.solid;
            BajrangShots.solid = true;
            // the partner at their own size about their feet (npc/Stature), the art's own being the player's
            var own = xyz.clone();
            for (int i = 0; i < own.length; i++) {
                double k = i % 3 == 1 ? sized[1] : sized[0];
                own[i] = (float) (feet[i % 3] + (xyz[i] - feet[i % 3]) * k);
            }
            sink.quad(own, argb);
            BajrangShots.solid = was;
        });
        AstralArt.slim = true; // (art/user_skin.png's arms)
        AstralArt.left(skin, BoltShots.pose(parted ? Kiss.parted(HER) : kiss.clip(HER), at), new StyleShow.Place(-eye[0], -eye[1], -eye[2], 0.0));
        float[][] theirs = GesturePose.pose(parted ? Gesture.PARTED : kiss.gesture, (float) t, HER);
        float[][] posed = new float[8][8];
        for (int part = 0; part < 8; part++) {
            for (int c = 0; c < 7; c++) {
                posed[part][c] = theirs[part][c] * theirs[part][7];
            }
            posed[part][7] = 1.0F;
        }
        BufferedImage mine = NikaShots.userSkin;
        StyleShow.Place place = new StyleShow.Place(-eye[0], -eye[1], Kiss.FACE - eye[2], Math.PI);
        try {
            NikaShots.userSkin = partner;
            sized[0] = com.hexhaki.piece.npc.Stature.width(HER) / com.hexhaki.piece.npc.Stature.MAN;
            sized[1] = com.hexhaki.piece.npc.Stature.height(HER) / com.hexhaki.piece.npc.Stature.MAN;
            AstralArt.slim = true;
            AstralArt.left(skin, posed, place);
            if (Kiss.shut(parted ? Gesture.PARTED : kiss.gesture, t)) {
                NikaShots.userSkin = closed;
                AstralArt.left(skin, posed, place);
            }
        } finally {
            AstralArt.slim = false;
            NikaShots.userSkin = mine;
            sized[0] = 1.0;
            sized[1] = 1.0;
        }
        if (!kiss.hearts()) {
            return true;
        }
        double[] lips = new double[3];
        kiss.lips(t, HER, lips);
        double into = parted ? 60.0 + t : t;
        KissArt.draw(sink, -lips[0] - eye[0], lips[1] - eye[1], lips[2] - eye[2], 0.0, into, kiss.touch, parted ? 63.0 : kiss == Kiss.LIPS ? 1.0E6 : kiss.apart,
            kiss == Kiss.HUG ? 0.6 : 1.0, kiss == Kiss.LIPS && !parted, 77);
        return true;
    }
}
