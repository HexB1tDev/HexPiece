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
import com.hexhaki.piece.ui.DazeView;

/**
 * The owner's daze (ui/DazeView, client/haki/DazeBlink) at a phone's GUI size (427 x 240) over a stand-in view (sky, ground, a few block
 * shapes) with a stand-in hotbar drawn on top, as the HUD is: moments through a stun of {@code length} ticks.
 * Usage: java -cp build/preview:build/classes:<jar> DazePreview out-dir [length]
 */
public class DazePreview {
    public static void main(String[] args) throws Exception {
        String dir = args[0];
        new java.io.File(dir).mkdirs();
        double length = args.length > 1 ? Double.parseDouble(args[1]) : 60.0;
        int w = 427;
        int h = 240;
        double[] moments = {1.5, 3.0, 5.0, 8.0, 11.0, 14.0, 17.0, 19.0, 22.0, 30.0, 44.0, 52.0};
        for (double t : moments) {
            double closed = DazeView.lids(t, length);
            UiPreview.save(dir, String.format("daze-%04.1f", t), w * 2, h * 2, 1, c -> {
                c.scale(2.0F);
                c.gradient(0, 0, w, h * 6 / 10, 0xFF7FA6E0, 0xFFC4D8F0);
                c.gradient(0, h * 6 / 10, w, h, 0xFF4E8A3A, 0xFF2F5E22);
                c.fill(60, 104, 110, 150, 0xFF8A6A44);
                c.fill(300, 96, 360, 150, 0xFF7C7C7C);
                c.fill(205, 112, 222, 150, 0xFFB04030);
                DazeView.paint(c, w, h, closed);
                // the HUD on top: a hotbar and the crosshair (never darkened nor moved)
                c.fill(w / 2 - 91, h - 22, w / 2 + 91, h, 0xC0303030);
                for (int i = 0; i < 9; i++) {
                    c.fill(w / 2 - 89 + i * 20, h - 20, w / 2 - 73 + i * 20, h - 4, 0xFF8B8B8B);
                }
                c.fill(w / 2 - 4, h / 2, w / 2 + 5, h / 2 + 1, 0xFFFFFFFF);
                c.fill(w / 2, h / 2 - 4, w / 2 + 1, h / 2 + 5, 0xFFFFFFFF);
                c.text(String.format("t %.1f  shut %.2f", t, closed), 4, 4, 0xFFFFFF00, true);
            });
        }
    }
}
