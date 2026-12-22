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
import com.hexhaki.piece.haki.RageScene;
import com.hexhaki.piece.ui.RageView;

/**
 * The frame of the scene Rage begins with (ui/RageView, client/haki/RageFx) at a phone's GUI size (427 x 240) over a stand-in view.
 * Usage: java -cp build/preview:build/classes:<jar> RagePreview out-dir
 */
public class RagePreview {
    public static void main(String[] args) throws Exception {
        String dir = args[0];
        new java.io.File(dir).mkdirs();
        int w = 427;
        int h = 240;
        double[] moments = {4.0, 30.0, 72.0, 100.0, 125.0, 127.0, 130.0, 190.0, 260.0};
        for (int i = 0; i < moments.length; i++) {
            double t = moments[i];
            int who = i % 3;
            UiPreview.save(dir, String.format("rage-%05.1f", t), w * 2, h * 2, 1, c -> {
                c.scale(2.0F);
                c.gradient(0, 0, w, h * 6 / 10, 0xFF7FA6E0, 0xFFC4D8F0);
                c.gradient(0, h * 6 / 10, w, h, 0xFF4E8A3A, 0xFF2F5E22);
                c.fill(205, 112, 222, 150, 0xFFB04030);
                RageView.paint(c, w, h, t, "Tomas the Shipwright", RageScene.line(who, 3));
                c.text(String.format("t %.0f", t), 4, 4, 0xFFFFFF00, true);
            });
        }
    }
}
