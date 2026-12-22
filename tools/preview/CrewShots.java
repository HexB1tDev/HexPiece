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
import com.hexhaki.piece.horo.AstralArt;
import com.hexhaki.piece.dragon.FireMesh;
import com.hexhaki.piece.npc.DeckBrush;
import com.hexhaki.piece.npc.Gesture;
import com.hexhaki.piece.npc.GesturePose;
import com.hexhaki.piece.npc.Stature;
import com.hexhaki.piece.style.StyleShow;
import java.awt.image.BufferedImage;

/**
 * A townswoman at a gesture of her own for FxPreview, facing +z at the middle, at her own size (npc/Stature), the deck brush in her hands
 * where the game's layer has it (npc/DeckBrush): {@code |crew:GESTURE:t}.
 */
public final class CrewShots {
    private CrewShots() {
    }

    static BufferedImage skin;

    static boolean shot(FireMesh.Sink sink, double[] eye, String[] move) {
        if (!move[0].equals("crew")) {
            return false;
        }
        try {
            if (skin == null) {
                skin = javax.imageio.ImageIO.read(new java.io.File("src/main/resources/assets/hexhaki/textures/piece/npc/civilian_1.png"));
            }
        } catch (java.io.IOException failure) {
            throw new IllegalStateException(failure);
        }
        Gesture gesture = Gesture.valueOf(move[1]);
        float t = (float) GomuShots.arg(move, 2, 0.0);
        double wide = Stature.width(true) / Stature.MAN;
        double tall = Stature.height(true) / Stature.MAN;
        double[] feet = {-eye[0], -eye[1], -eye[2]};
        FireMesh.Sink solid = (xyz, argb) -> {
            boolean was = BajrangShots.solid;
            BajrangShots.solid = true;
            sink.quad(xyz, argb);
            BajrangShots.solid = was;
        };
        FireMesh.Sink sized = (xyz, argb) -> {
            double[] own = xyz.clone();
            for (int i = 0; i < own.length; i++) {
                own[i] = feet[i % 3] + (xyz[i] - feet[i % 3]) * (i % 3 == 1 ? tall : wide);
            }
            solid.quad(own, argb);
        };
        float[][] pose = GesturePose.pose(gesture, t, true);
        float[][] posed = new float[8][8];
        for (int part = 0; part < 8; part++) {
            for (int c = 0; c < 7; c++) {
                posed[part][c] = pose[part][c] * pose[part][7];
            }
            posed[part][7] = 1.0F;
        }
        BufferedImage mine = NikaShots.userSkin;
        try {
            NikaShots.userSkin = skin;
            AstralArt.slim = true;
            AstralArt.left(NikaShots.skin(sized), posed, new StyleShow.Place(-eye[0], -eye[1], -eye[2], 0.0));
        } finally {
            AstralArt.slim = false;
            NikaShots.userSkin = mine;
        }
        if (DeckBrush.held(gesture)) {
            double[] right = {Math.toRadians(posed[2][3]), Math.toRadians(posed[2][4]), Math.toRadians(posed[2][5])};
            double lean = Math.toRadians(-posed[0][3]);
            double yaw = Math.toRadians(posed[0][4]);
            DeckBrush.draw((xyz, argb) -> {
                double[] out = new double[xyz.length];
                for (int i = 0; i < xyz.length; i += 3) {
                    double y = (xyz[i + 1] - 12.0) * Math.cos(lean) - xyz[i + 2] * Math.sin(lean);
                    double z = (xyz[i + 1] - 12.0) * Math.sin(lean) + xyz[i + 2] * Math.cos(lean);
                    double x = xyz[i] * Math.cos(yaw) - z * Math.sin(yaw);
                    z = xyz[i] * Math.sin(yaw) + z * Math.cos(yaw);
                    out[i] = feet[0] + x * 0.9375 / 16.0;
                    out[i + 1] = feet[1] + (12.0 - y) * 0.9375 / 16.0;
                    out[i + 2] = feet[2] - z * 0.9375 / 16.0;
                }
                sized.quad(out, argb);
            }, DeckBrush.lies(gesture, t, right), 1.0);
        }
        return true;
    }
}
