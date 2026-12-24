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
        int glow = WarlordRules.Who.values()[Math.min(7, Integer.parseInt(move[2]))].glow;
        double size = Double.parseDouble(move[3]);
        switch (move[0]) {
            case "wslam" -> WarlordArt.slam(sink, x, y, z, size, glow, age, 5);
            case "wwhirl" -> WarlordArt.whirl(sink, x, y + 1.1, z, size, glow, age / 6.0, age - 6.0, 0.0, 5);
            case "wgust" -> WarlordArt.gust(sink, x, y + 1.2, z, 0, 0, 1, size, glow, age, 5);
            case "wpress" -> WarlordArt.press(sink, x, y, z, size, glow, age, 40.0, 5);
            case "wflag" -> com.hexhaki.piece.siege.FlagArt.flag(sink0(sink, x, y, z), glowing(move[2]), size, 100.0, 1.0, age);
            case "wstar" -> WarlordArt.meteor(sink, x, y, z, 12, 40, 18, size, glow, age, 5);
            default -> {
                return false;
            }
        }
        return true;
    }

    /** A siege's flag stands at its own place: {@code sink} moved to (x, y, z). */
    private static com.hexhaki.piece.dragon.FireMesh.Sink sink0(com.hexhaki.piece.dragon.FireMesh.Sink sink, double x, double y, double z) {
        return (xyz, argb) -> {
            double[] to = xyz.clone();
            for (int i = 0; i + 2 < to.length; i += 3) {
                to[i] += x;
                to[i + 1] += y;
                to[i + 2] += z;
            }
            sink.quad(to, argb);
        };
    }

    /** A pirate's flag by an even number, a Marine's by an odd one. */
    private static byte[] glowing(String seed) {
        int n = Integer.parseInt(seed);
        return n % 2 == 0 ? com.hexhaki.piece.fleet.SeaFlags.pirate(n * 77L) : com.hexhaki.piece.fleet.SeaFlags.marine(n * 77L);
    }
}
