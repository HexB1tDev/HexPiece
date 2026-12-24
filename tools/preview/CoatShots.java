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
import com.hexhaki.piece.haki.HandCoat;
import com.hexhaki.piece.horo.AstralArt;
import com.hexhaki.piece.style.StyleShow;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import javax.imageio.ImageIO;

/**
 * The Armament Haki coming on, on the player (art/user_skin.png): {@code CoatShots OUT COLUMNS WxH SHOT...}, OUT a PNG, or a folder of
 * frames when it ends in "/". A shot is {@code CLIP:t:VIEW}: {@code t} ticks into the clip, the black as far up the arms as it is by then,
 * seen from VIEW ("35/6", degrees round from ahead of them and up), or from their own eyes ("own/PITCH", the arms alone, as the game draws
 * a clip's in the first person).
 */
public final class CoatShots {
    /** How long the black takes over it (client/haki/HakiSkin.ON_NANOS, in ticks). */
    static final double SPREADS = 20.0;

    private CoatShots() {
    }

    public static void main(String[] args) throws Exception {
        int w = Integer.parseInt(args[2].split("x")[0]);
        int h = Integer.parseInt(args[2].split("x")[1]);
        BufferedImage skin = ImageIO.read(new File("art/user_skin.png"));
        List<BufferedImage> drawn = new ArrayList<>();
        for (int i = 3; i < args.length; i++) {
            String[] shot = args[i].split(":");
            drawn.add(shot(skin, shot[0], Double.parseDouble(shot[1]), shot[2].split("/"), w, h));
        }
        if (args[0].endsWith("/")) {
            new File(args[0]).mkdirs();
            for (int i = 0; i < drawn.size(); i++) {
                ImageIO.write(drawn.get(i), "png", new File(args[0], String.format("f%04d.png", i)));
            }
            return;
        }
        int columns = Math.min(Integer.parseInt(args[1]), drawn.size());
        BufferedImage sheet = new BufferedImage(w * columns, h * ((drawn.size() + columns - 1) / columns), BufferedImage.TYPE_INT_RGB);
        for (int i = 0; i < drawn.size(); i++) {
            sheet.getGraphics().drawImage(drawn.get(i), i % columns * w, i / columns * h, null);
        }
        ImageIO.write(sheet, "png", new File(args[0]));
    }

    static BufferedImage shot(BufferedImage skin, String clip, double t, String[] view, int w, int h) {
        boolean own = view[0].equals("own");
        double pitch = Math.toRadians(Double.parseDouble(view[1]));
        double yaw = own ? 0.0 : Math.toRadians(Double.parseDouble(view[0]));
        double[] eye = own ? new double[] {0.0, 1.62, 0.0}
            : new double[] {Math.sin(yaw) * Math.cos(pitch) * 3.3, 1.02 + Math.sin(pitch) * 3.3, Math.cos(yaw) * Math.cos(pitch) * 3.3};
        double[] aim = own ? new double[] {0.0, 1.62 - Math.sin(pitch), Math.cos(pitch)} : new double[] {0.0, 1.02, 0.0};
        People.Canvas to = new People.Canvas(w, h, 2);
        to.sky(0x7FA8E0, 0xC4DAF2);
        // (the eye is where every face is measured from)
        to.aim(new double[3], new double[] {aim[0] - eye[0], aim[1] - eye[1], aim[2] - eye[2]}, own ? 70.0 : 40.0);
        for (int x = -6; x < 6; x++) {
            for (int z = -6; z < 6; z++) {
                to.quad(new double[][] {{x - eye[0], -eye[1], z - eye[2]}, {x + 1 - eye[0], -eye[1], z - eye[2]}, {x + 1 - eye[0], -eye[1], z + 1 - eye[2]},
                    {x - eye[0], -eye[1], z + 1 - eye[2]}}, null, null, (x + z & 1) == 0 ? 0xD8C48E : 0xCCB680, false);
            }
        }
        AstralArt.slim = true; // (the skin's arms are three pixels wide)
        BufferedImage coated = coated(skin, (float) Math.max(0.0, Math.min(1.0, t / SPREADS)));
        AstralArt.left((xyz, uv, argb, nx, ny, nz) -> {
            if (own && !arm(uv)) {
                return;
            }
            double[][] p = new double[4][];
            double[][] on = new double[4][];
            for (int i = 0; i < 4; i++) {
                p[i] = new double[] {xyz[i * 3], xyz[i * 3 + 1], xyz[i * 3 + 2]};
                on[i] = new double[] {uv[i * 2], uv[i * 2 + 1]};
            }
            to.quad(p, on, coated, 0xFFFFFF, true);
        }, BoltShots.pose(clip, t), new StyleShow.Place(-eye[0], -eye[1], -eye[2], 0.0));
        return to.image();
    }

    /** Whether a face's texels are an arm's or a sleeve's. */
    static boolean arm(float[] uv) {
        double u = (uv[0] + uv[2] + uv[4] + uv[6]) * 16.0;
        double v = (uv[1] + uv[3] + uv[5] + uv[7]) * 16.0;
        return u >= 40.0 && u < 56.0 && v >= 16.0 && v < 48.0 || u >= 32.0 && v >= 48.0;
    }

    /** The skin with the black {@code progress} of the way on (kept a shade off black, for the shape of the arms to show in a picture). */
    static BufferedImage coated(BufferedImage skin, float progress) {
        BufferedImage out = new BufferedImage(64, 64, BufferedImage.TYPE_INT_ARGB);
        for (int x = 0; x < 64; x++) {
            for (int y = 0; y < 64; y++) {
                float black = HandCoat.at(x, y, 64, 64, true, progress);
                int c = HandCoat.coat(skin.getRGB(x, y), black);
                int lift = Math.round(34 * black);
                out.setRGB(x, y, c >>> 24 == 0 ? 0 : c + (lift << 16 | lift << 8 | lift));
            }
        }
        return out;
    }
}
