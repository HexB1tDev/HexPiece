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
import com.hexhaki.piece.ui.GalaxyKeysView;

/**
 * The Bajrang Gun's keys (ui/GalaxyKeysView) rendered as the game draws them, over a dusk sky, at a phone's GUI size (427 x 240) scaled
 * up 3x and a desktop's (640 x 360) scaled up 2x, at six moments: rising in, the first key, a key just hit midway, the time nearly out,
 * a perfect run and a broken one.
 * Usage: java -cp build/preview:build/classes GalaxyKeysPreview out-dir
 */
public class GalaxyKeysPreview {
    public static void main(String[] args) throws Exception {
        String dir = args[0];
        new java.io.File(dir).mkdirs();
        int[] keys = com.hexhaki.piece.ironfist.GalaxyKeys.sequence(23);
        // name, shown, hits, missed, left, sinceHit, age, since, perfect
        Object[][] shots = {{"rising", 0.45, 0, -1, 1.0, 1.0E9, 4.0, -1.0, false}, {"first", 1.0, 0, -1, 0.8, 1.0E9, 12.0, -1.0, false},
            {"hit", 1.0, 5, -1, 0.95, 1.5, 37.0, -1.0, false}, {"late", 1.0, 8, -1, 0.22, 25.0, 71.0, -1.0, false},
            {"perfect", 1.0, 10, -1, 1.0, 3.0, 80.0, 3.0, true}, {"broken", 1.0, 6, 6, 0.0, 12.0, 60.0, 3.0, false}};
        int[][] screens = {{427, 240, 3}, {640, 360, 2}};
        for (int[] screen : screens) {
            int w = screen[0];
            int h = screen[1];
            int up = screen[2];
            for (Object[] shot : shots) {
                GalaxyKeysView.State s = new GalaxyKeysView.State();
                s.keys = keys;
                s.shown = (Double) shot[1];
                s.hits = (Integer) shot[2];
                s.missed = (Integer) shot[3];
                s.left = (Double) shot[4];
                s.sinceHit = (Double) shot[5];
                s.age = (Double) shot[6];
                s.since = (Double) shot[7];
                s.perfect = (Boolean) shot[8];
                UiPreview.save(dir, "galaxy-keys-" + w + "-" + shot[0], w * up, h * up, 1, c -> {
                    c.gradient(0, 0, w * up, h * up * 2 / 3, 0xFF2A2350, 0xFF8E6A9A);
                    c.gradient(0, h * up * 2 / 3, w * up, h * up, 0xFF5A4A6E, 0xFF2A2236);
                    c.scale(up);
                    c.fill(w / 2 - 1, h / 2 - 4, w / 2 + 1, h / 2 + 4, 0xC0FFFFFF);
                    c.fill(w / 2 - 4, h / 2 - 1, w / 2 + 4, h / 2 + 1, 0xC0FFFFFF);
                    GalaxyKeysView.draw(c, w, h, s);
                });
            }
        }
    }
}
