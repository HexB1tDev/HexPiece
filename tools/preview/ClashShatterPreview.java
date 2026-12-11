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
import com.hexhaki.piece.ui.ClashBarView;

/**
 * 4.4.6: the Conqueror's clash bar shattering (ui/ClashBarView.shatter) as the game draws it, over a night backdrop at a phone's GUI
 * size (427 x 240), one image a moment after the bar reached a side (ticks), won by one's own side (red) against the foe (blue).
 * Usage: java -cp build/preview:build/classes ClashShatterPreview out-dir
 */
public class ClashShatterPreview {
    public static void main(String[] args) throws Exception {
        String dir = args[0];
        new java.io.File(dir).mkdirs();
        int w = 427;
        int h = 240;
        double[] moments = {0.5, 2.0, 3.5, 4.5, 6.0, 8.0, 11.0, 15.0, 19.0};
        for (double t : moments) {
            ClashBarView.State s = new ClashBarView.State();
            s.mine = 1.0;
            s.won = 1;
            s.since = t;
            s.age = 300 + t;
            s.myName = "HexB1t";
            s.foeName = "Kaido_Fan";
            s.myColor = 0xFFE0242C;
            s.foeColor = 0xFF2A7BFF;
            UiPreview.save(dir, String.format("shatter-%04.1f", t), w * 2, h * 2, 1, c -> {
                c.gradient(0, 0, w * 2, h * 2, 0xFF141A2E, 0xFF3A2E48);
                c.scale(2.0F);
                ClashBarView.draw(c, w, h, s);
            });
        }
    }
}
