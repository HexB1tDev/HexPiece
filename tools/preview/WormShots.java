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
import com.hexhaki.piece.sandworm.WormArt;

/**
 * The SandWorm's drawn effects (sandworm/WormArt) for tools/preview/FxPreview: {@code |wvortex:age[:form]}, {@code |wblast:age},
 * {@code |weruption:age[:radius]}, {@code |wwave:age[:slam]}, {@code |wfangs:age}, {@code |wpit:age}, {@code |wmound:time},
 * {@code |wglow:age}, each about the world's origin, a player-sized body beside it for scale.
 */
public final class WormShots {
    private WormShots() {
    }

    static boolean shot(FireMesh.Sink sink, double[] eye, String[] move) {
        double ex = eye[0];
        double ey = eye[1];
        double ez = eye[2];
        double a = move.length > 1 ? Double.parseDouble(move[1]) : 0.0;
        double b = move.length > 2 ? Double.parseDouble(move[2]) : 0.0;
        switch (move[0]) {
            case "wvortex" -> {
                HieShots.body(sink, -ex, -ey, -ez);
                boolean form = b > 0.5;
                // the game's hand (WormMoveFx.hand): the right hand, out ahead of the eye and under it, the body facing +z
                WormArt.vortex(sink, -0.35 - ex, 1.22 - ey, 0.85 - ez, 0, 0, 1, form ? 40.0 : 20.0, form ? 0.866 : 0.82, -ey, a, form ? 12 : 8,
                    1.0, 77);
            }
            case "wblast" -> {
                HieShots.body(sink, -ex, -ey, -ez);
                WormArt.blast(sink, -ex, 1.3 - ey, 2.5 - ez, 0, 1, 6.0, a, 24, 78);
            }
            case "weruption" -> {
                HieShots.body(sink, 3.0 - ex, -ey, -ez);
                WormArt.eruption(sink, -ex, -ey, -ez, b > 0 ? b : 8.0, a, 50, 79);
            }
            case "wwave" -> {
                HieShots.body(sink, 6.0 - ex, -ey, -ez);
                WormArt.wave(sink, -ex, -ey, -ez, 15.0, 12, a, 62, b > 0.5, 80);
            }
            case "wfangs" -> {
                HieShots.body(sink, 6.0 - ex, -ey, -ez);
                WormArt.fangs(sink, -ex, -ey, -ez, 4.5, 5, a, 44, 82);
            }
            case "wpit" -> {
                HieShots.body(sink, 8.0 - ex, -ey, -ez);
                WormArt.pit(sink, -ex, -ey, -ez, 12.0, 30, a, 44, 83);
            }
            case "wmound" -> {
                HieShots.body(sink, 3.0 - ex, -ey, -ez);
                WormArt.mound(sink, -ex, -ey, -ez, 0, 1, a, 84);
            }
            case "wglow" -> {
                HieShots.body(sink, -ex, -ey, -ez);
                WormArt.glow(sink, 0.35 - ex, 2.35 - ey, -ez, -ey, a, 40, 81);
            }
            default -> {
                return false;
            }
        }
        return true;
    }
}
