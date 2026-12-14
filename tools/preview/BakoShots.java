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
import com.hexhaki.piece.bakotsu.BakoArt;
import com.hexhaki.piece.dragon.FireMesh;

/**
 * 6.1.3: the Bakotsu's human moves for FxPreview (chained after WormShots), drawn as client/bakotsu/BakoMoveFx places them: the user
 * a figure at the origin facing +z.
 * <ul>
 *   <li>{@code bslash:age[:pitch[:roll]]}: Glacial Slash thrown from in front of the chest along a look {@code pitch} degrees up
 *       (negative: down), rolled {@code roll} radians (BakoMoves.glacialSlash's 0.18 if left out), at {@code age} ticks of its flight
 *       (2.4 blocks a tick);</li>
 *   <li>{@code bcut:age[:side]}: the cut landing on a figure 5 blocks ahead, the dash gone across along +x ({@code side} 1: along +z,
 *       away from the eye);</li>
 *   <li>{@code bchill:age[:pitch]}: Frozen Impact's blast of frost from the fist along the look.</li>
 * </ul>
 */
public final class BakoShots {
    private BakoShots() {
    }

    static boolean shot(FireMesh.Sink sink, double[] eye, String[] move) {
        double ex = eye[0];
        double ey = eye[1];
        double ez = eye[2];
        double a = move.length > 1 ? Double.parseDouble(move[1]) : 0.0;
        double b = move.length > 2 ? Double.parseDouble(move[2]) : 0.0;
        double c = move.length > 3 ? Double.parseDouble(move[3]) : 0.18;
        switch (move[0]) {
            case "bslash" -> {
                HieShots.body(sink, -ex, -ey, -ez);
                double p = Math.toRadians(b);
                double lx = 0.0;
                double ly = Math.sin(p);
                double lz = Math.cos(p);
                // BakoMoves.glacialSlash: from the eye, 0.35 under it, 1.2 along the look
                double fx = 0.0 + lx * 1.2;
                double fy = 1.62 - 0.35 + ly * 1.2;
                double fz = 0.0 + lz * 1.2;
                double flown = a * 2.4;
                BakoArt.slash(sink, fx + lx * flown - ex, fy + ly * flown - ey, fz + lz * flown - ez, lx, ly, lz, 3.4, c, a, 14 + 4, 91);
            }
            case "bcut" -> {
                HieShots.body(sink, -ex, -ey, 5.0 - ez);
                boolean along = b > 0.5;
                BakoArt.cut(sink, -ex, 0.95 - ey, 5.0 - ez, along ? 0 : 1, 0, along ? 1 : 0, 1.8, a, 14, 92);
            }
            case "bchill" -> {
                HieShots.body(sink, -ex, -ey, -ez);
                double p = Math.toRadians(b);
                BakoArt.chill(sink, -0.35 - ex, 1.3 - ey, 0.9 - ez, 0, Math.sin(p), Math.cos(p), 10.0, a, 22, 93);
            }
            default -> {
                return false;
            }
        }
        return true;
    }
}
