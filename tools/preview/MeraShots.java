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
import com.hexhaki.piece.mera.MeraArt;

/**
 * The Mera Mera no Mi's fire off-game (mera/MeraArt) for tools/preview/FxPreview: a shot {@code <move>:<age>[:<size>]}, a body standing
 * at the origin for scale where the move has one (HieShots.body).
 */
public final class MeraShots {
    private MeraShots() {
    }

    static boolean shot(FireMesh.Sink sink, double[] eye, String[] move) {
        double ex = eye[0];
        double ey = eye[1];
        double ez = eye[2];
        double a = move.length > 1 ? Double.parseDouble(move[1]) : 0.0;
        double size = move.length > 2 ? Double.parseDouble(move[2]) : 1.0;
        switch (move[0]) {
            case "mearm" -> {
                // Flaming Fist charging: the right arm out ahead, burning; size: how ready (0 to 1)
                HieShots.body(sink, -ex, -ey, -ez);
                MeraArt.arm(sink, -0.38 - ex, 1.38 - ey, -ez, -0.38 - ex, 1.3 - ey, 0.7 - ez, 1.0, size, a, 3);
            }
            case "mefist" -> MeraArt.fist(sink, -ex, 1.6 - ey, 5.0 + a * 2.2 - ez, 0, 0, 1, size, 20.0, a, 7);
            case "mefistside" -> MeraArt.fist(sink, -3.0 + a * 2.2 - ex, 1.6 - ey, 8.0 - ez, 1, 0, 0, size, 20.0, a, 7);
            case "meburst" -> MeraArt.burst(sink, -ex, 0.5 - ey, 8.0 - ez, size, a, 9);
            case "mefly" -> {
                // ten fireflies spread out in the air; size: how lit (0 lime, 1 orange)
                for (int i = 0; i < 10; i++) {
                    double ang = i * 2.39996;
                    double r = 0.6 + 0.35 * i;
                    MeraArt.firefly(sink, Math.cos(ang) * r - ex, 1.4 + Math.sin(ang) * r * 0.5 - ey, 5.0 + (i % 3) - ez, 0, 0, 0, size, a, i + 1);
                }
            }
            case "meflying" -> {
                for (int i = 0; i < 6; i++) {
                    MeraArt.firefly(sink, -2.5 + i * 1.0 - ex, 1.2 + (i % 2) * 0.6 - ey, 5.0 - ez, 0.5, 0.05, 0.25, size, a, i + 1);
                }
            }
            case "melance" -> {
                MeraArt.lance(sink, -0.5 - ex, 1.5 - ey, 6.0 + a * 3.0 - ez, 0, 0, 1, 2.6, true, 0.0, a, 5);
                MeraArt.lance(sink, 0.5 - ex, 1.5 - ey, 6.4 + a * 3.0 - ez, 0, 0, 1, 2.6, true, 0.0, a, 6);
            }
            case "melanceside" -> {
                MeraArt.lance(sink, -2.0 + a * 3.0 - ex, 1.5 - ey, 7.0 - ez, 1, 0, 0, 2.6, true, 0.0, a, 5);
                MeraArt.lance(sink, -2.4 + a * 3.0 - ex, 1.1 - ey, 7.4 - ez, 1, 0, 0, 2.6, true, 0.0, a, 6);
            }
            case "mestuck" -> {
                // two lances in a body; size: how near their burst (0 to 1)
                HieShots.body(sink, -ex, -ey, 6.0 - ez);
                MeraArt.lance(sink, 0.1 - ex, 1.25 - ey, 6.0 - ez, 0.6, 0.05, 0.8, 1.5, false, size, a, 5);
                MeraArt.lance(sink, -0.1 - ex, 0.95 - ey, 6.0 - ez, 0.4, -0.1, 0.9, 1.5, false, size, a, 6);
            }
            case "mevanish" -> {
                MeraArt.vanish(sink, -ex, -ey, 6.0 - ez, a, 4);
                MeraArt.streak(sink, -ex, 1.1 - ey, 6.0 - ez, 9.0 - ex, 1.6 - ey, 14.0 - ez, a, 5);
                HieShots.body(sink, 9.0 - ex, 0.5 - ey, 14.0 - ez);
                MeraArt.appear(sink, 9.0 - ex, 0.5 - ey, 14.0 - ez, a, a, 6);
            }
            case "meappear" -> {
                HieShots.body(sink, -ex, -ey, 5.0 - ez);
                MeraArt.appear(sink, -ex, -ey, 5.0 - ez, a, a, 6);
            }
            case "mepillar" -> MeraArt.vanish(sink, -ex, -ey, 5.0 - ez, a, 4);
            case "mesun" -> {
                // the Sun over a raised hand; size: its radius
                HieShots.body(sink, -ex, -ey, -ez);
                MeraArt.sun(sink, -0.3 - ex, 2.3 + 6.0 - ey, -ez, size, a, 8);
            }
            case "mesunfly" -> MeraArt.sun(sink, -ex, 6.0 - ey, 22.0 - ez, size, a, 8);
            case "menova" -> {
                MeraArt.nova(sink, -ex, -ey, 20.0 - ez, size, a, 3);
                MeraArt.field(sink, -ex, -ey, 20.0 - ez, size * 0.8, a, 200, a, 3);
            }
            case "mefield" -> MeraArt.field(sink, -ex, -ey, 10.0 - ez, size, a, 200, a, 3);
            case "mehole" -> {
                HieShots.body(sink, -ex, -ey, 3.0 - ez);
                MeraArt.hole(sink, -ex, 1.1 - ey, 2.84 - ez, 0, 0, -1, size * 0.35, a, a, 2);
            }
            default -> {
                return false;
            }
        }
        return true;
    }
}
