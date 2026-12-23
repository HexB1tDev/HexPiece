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
import com.hexhaki.piece.npc.WarlordArt;
import com.hexhaki.piece.npc.WarlordRules;

/**
 * The warlords' effects (npc/WarlordArt, the very quads client/npc/WarlordFx draws) in FxPreview, WHO a place in WarlordRules.Who:
 * {@code |wslam:age:WHO:radius}, {@code |wwhirl:age:WHO:radius}, {@code |wgust:age:WHO:far}, {@code |wpress:age:WHO:radius},
 * {@code |wstar:left:WHO:radius} (ticks before it lands).
 */
public final class WarlordShots {
    private WarlordShots() {
    }

    static boolean shot(FireMesh.Sink sink, double[] eye, String[] move) {
        if (!move[0].startsWith("w") || move.length < 4) {
            return false;
        }
        double x = -eye[0];
        double y = -eye[1];
        double z = -eye[2];
        double age = Double.parseDouble(move[1]);
        int glow = WarlordRules.Who.values()[Integer.parseInt(move[2])].glow;
        double size = Double.parseDouble(move[3]);
        switch (move[0]) {
            case "wslam" -> WarlordArt.slam(sink, x, y, z, size, glow, age, 5);
            case "wwhirl" -> WarlordArt.whirl(sink, x, y + 1.1, z, size, glow, age / 6.0, age - 6.0, 0.0, 5);
            case "wgust" -> WarlordArt.gust(sink, x, y + 1.2, z, 0, 0, 1, size, glow, age, 5);
            case "wpress" -> WarlordArt.press(sink, x, y, z, size, glow, age, 40.0, 5);
            case "wstar" -> WarlordArt.meteor(sink, x, y, z, 12, 40, 18, size, glow, age, 5);
            default -> {
                return false;
            }
        }
        return true;
    }
}
