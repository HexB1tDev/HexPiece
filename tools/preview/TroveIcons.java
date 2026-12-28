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
import com.hexhaki.piece.cosy.DuoProps;
import com.hexhaki.piece.jewel.JewelMesh;
import com.hexhaki.piece.jewel.Trove;
import com.hexhaki.piece.jewel.TroveArt;
import com.hexhaki.piece.jewel.WornArt;
import java.io.File;
import javax.imageio.ImageIO;

/**
 * The named treasures' own models, large and on nothing, for their icons (tools/trove_icons.py): {@code TroveIcons OUT/}. Drawn twice, on black and on
 * white: what differs is not the treasure.
 */
public final class TroveIcons {
    private static final double PX = 1.0 / 16.0;

    private TroveIcons() {
    }

    public static void main(String[] args) throws Exception {
        int size = 768;
        new File(args[0]).mkdirs();
        for (Trove t : Trove.values()) {
            // the way round it and how high the eye is (degrees), the middle it looks at (pixels: aside, up, before)
            double[] at = switch (t) {
                case HALO -> new double[] {0, 0, 0, 4.4, 0};
                case EYE -> new double[] {0, 0, 0, -4.2, 2.6};
                case TIDE -> new double[] {18, 20, 0, 8.6, 0};
                case KASA -> new double[] {20, 14, 0, 6.2, 0};
                case STAR -> new double[] {12, 8, -0.5, 1.6, 0};
                case PELT -> new double[] {-22, 6, 0, -0.4, 0};
                case MASK -> new double[] {0, 34, 0.7, 9.0, 4.4};
                case WINGS -> new double[] {0, 0, 0, 1.8, 0};
                case KRAKENLING -> new double[] {16, 6, 0, 9.4, 0};
                case HORNS -> new double[] {14, 8, 0, 10.0, 0};
            };
            double yaw = Math.toRadians(at[0]);
            double up = Math.toRadians(at[1]);
            double far = 6.0;
            double[] mid = {at[2] * PX, at[3] * PX, at[4] * PX};
            double[] eye = {mid[0] + Math.sin(yaw) * Math.cos(up) * far, mid[1] + Math.sin(up) * far, mid[2] + Math.cos(yaw) * Math.cos(up) * far};
            for (int ground : new int[] {0x000000, 0xFFFFFF}) {
                People.Canvas to = new People.Canvas(size, size, 1);
                to.sky(ground, ground);
                to.aim(eye, mid, 24);
                DuoProps.Paint paint = (rgb, c, nx, ny, nz) -> {
                    double[][] p = new double[4][];
                    for (int i = 0; i < 4; i++) { // the model's y is down and its front -z
                        p[i] = new double[] {-c[i * 3], -c[i * 3 + 1], -c[i * 3 + 2]};
                    }
                    to.quad(p, null, null, rgb & 0xFFFFFF, (rgb & JewelMesh.LIT) == 0);
                };
                switch (t.spot) {
                    case HEAD -> TroveArt.head(paint, t, 0.0, 0.3);
                    case NECK -> TroveArt.neck(paint, WornArt.Chest.SHIRT, 1.0);
                    case BACK -> TroveArt.back(paint, t, 0.1);
                    case SHOULDERS -> {
                        if (t == Trove.PELT) {
                            TroveArt.ruff(paint, 0.32);
                            for (int side = 0; side < 2; side++) {
                                double by = side == 0 ? -5 : 5;
                                TroveArt.shoulder((rgb, c, nx, ny, nz) -> paint.face(rgb, moved(c, by), nx, ny, nz), t, side == 0, false, 0.0, 0.05);
                            }
                        } else {
                            TroveArt.shoulder(paint, t, false, false, 0.0, 0.62);
                        }
                    }
                }
                ImageIO.write(to.image(), "png", new File(args[0], t.key + (ground == 0 ? "_dark.png" : "_light.png")));
            }
        }
    }

    private static double[] moved(double[] c, double by) {
        double[] out = c.clone();
        for (int i = 0; i < 12; i += 3) {
            out[i] += by * PX;
            out[i + 1] += 2 * PX;
        }
        return out;
    }
}
