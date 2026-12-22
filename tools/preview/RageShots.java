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
import com.hexhaki.piece.haki.Bolt;
import com.hexhaki.piece.haki.BoltMesh;
import com.hexhaki.piece.haki.HakiColour;
import com.hexhaki.piece.haki.RageArt;
import com.hexhaki.piece.haki.RageScene;
import com.hexhaki.piece.horo.AstralArt;
import com.hexhaki.piece.style.StyleShow;
import java.awt.image.BufferedImage;

/** haki/RageScene seen by its own camera: {@code rage:tick[:size of the lost one[:how far off they lie[:the will's ordinal]]]}. */
public final class RageShots {
    private RageShots() {
    }

    static BufferedImage lost;

    static double away(String[] move) {
        return GomuShots.arg(move, 3, 2.6);
    }

    /** The scene's own camera as an {@code e:} shot (its yaw 0 from +z). */
    static String camera(String[] move) {
        double[] cam = new double[3];
        double[] aim = new double[3];
        RageScene.camera(GomuShots.arg(move, 1, 0.0), away(move), cam, aim);
        // the player's right is -x
        double dx = -(cam[0] - aim[0]);
        double dy = cam[1] - aim[1];
        double dz = cam[2] - aim[2];
        double dist = Math.sqrt(dx * dx + dy * dy + dz * dz);
        return String.format(java.util.Locale.ROOT, "e:%.3f:%.3f:%.3f:%.3f:%.3f:%.3f", Math.toDegrees(Math.atan2(dx, dz)),
            Math.toDegrees(Math.asin(dy / dist)), dist, -aim[0], aim[1], aim[2]);
    }

    /** The skins as the game draws them: all of them before any light, each face as see-through as it is given. */
    static AstralArt.Skin clear(FireMesh.Sink sink) {
        int[] alpha = {255};
        AstralArt.Skin texels = NikaShots.skin((xyz, argb) -> {
            boolean was = BajrangShots.solid;
            BajrangShots.solid = true;
            int[] faded = argb.clone();
            for (int k = 0; k < 4; k++) {
                faded[k] = alpha[0] << 24 | faded[k] & 0xFFFFFF;
            }
            sink.quad(xyz, faded);
            BajrangShots.solid = was;
        });
        return (xyz, uv, argb, nx, ny, nz) -> {
            alpha[0] = argb >>> 24;
            texels.quad(xyz, uv, argb, nx, ny, nz);
        };
    }

    static boolean shot(FireMesh.Sink sink, double[] eye, String[] move) {
        if (!move[0].startsWith("rage")) {
            return false;
        }
        try {
            if (lost == null) {
                lost = javax.imageio.ImageIO.read(new java.io.File("src/main/resources/assets/hexhaki/textures/piece/npc/civilian_1.png"));
            }
        } catch (java.io.IOException failure) {
            throw new IllegalStateException(failure);
        }
        double t = GomuShots.arg(move, 1, 0.0);
        double size = GomuShots.arg(move, 2, 1.0);
        double away = away(move);
        int rim = HakiColour.values()[(int) GomuShots.arg(move, 4, 0.0)].rim;
        AstralArt.Skin skin = clear(sink);
        double x = -eye[0];
        double y = -eye[1];
        double z = -eye[2];
        AstralArt.left(skin, BoltShots.pose("rage_grief", t), new StyleShow.Place(x, y, z, 0.0));
        float[][] pose = new float[8][8];
        BufferedImage mine = NikaShots.userSkin;
        try {
            NikaShots.userSkin = lost;
            AstralArt.slim = true;
            RageArt.lost(skin, new StyleShow.Place(x, y, z + away, Math.PI), t, size, pose);
            RageArt.memory(skin, null, new StyleShow.Place(x, y, z + RageArt.before(size), Math.PI), t, size, pose);
            RageArt.memory(null, sink, new StyleShow.Place(x, y, z + RageArt.before(size), Math.PI), t, size, pose);
        } finally {
            AstralArt.slim = false;
            NikaShots.userSkin = mine;
        }
        RageArt.motes(sink, x, y, z + away, Math.PI, x, y, z + RageArt.before(size), t, size, 5);
        RageArt.tears(sink, x, y, z, 0.0, t, 5);
        RageArt.rocks(sink, x, y, z, t, 0x7A6A55, 5);
        RageArt.wind(sink, x, y, z, t, RageScene.wind(t), 5);
        RageArt.burst(sink, x, y, z, t - RageScene.SCREAM, 0.7, 5);
        RageArt.burst(sink, x, y, z, t - RageScene.SURGE, 1.0, 6);
        for (int i = 0; i < RageScene.BOLTS.length; i++) {
            double age = t - RageScene.BOLTS[i][0];
            if (age >= 0.0 && age < 14.0) {
                for (Bolt bolt : RageScene.bolts(i, away, 0.0, 5)) {
                    BoltMesh.build(new Bolt(bolt.points, bolt.widths, (bolt.color & 0xFF000000) | (bolt.kind == Bolt.BODY ? bolt.color & 0xFFFFFF : rim), bolt.kind,
                        bolt.delay, bolt.duration, bolt.crawl, bolt.seed, bolt.dance), BoltMesh.Frame.at(x, y + RageScene.CHEST, z), age - bolt.delay, 0.002, 1.0,
                        (glow, xyz, argb) -> sink.quad(xyz, argb));
                }
            }
        }
        return true;
    }
}
