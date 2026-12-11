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
import com.hexhaki.piece.boss.KrakenArt;
import com.hexhaki.piece.dragon.FireMesh;

/**
 * 5.6.7: the Kraken's bubbles and ink beam (boss/KrakenArt) for FxPreview, round the scene's middle. Shots after the camera:
 * {@code |kbubble:age} one bubble 2 blocks up, {@code |kbubbles:age} five drifting at the middle, {@code |kink:seconds} the ink beam
 * from 16 blocks up and away, poured down past the middle, with a body standing there.
 */
public final class KrakenShots {
    private KrakenShots() {
    }

    static boolean shot(FireMesh.Sink sink, double[] eye, String[] move) {
        double ex = eye[0];
        double ey = eye[1];
        double ez = eye[2];
        double age = move.length > 1 ? Double.parseDouble(move[1]) : 20;
        switch (move[0]) {
            case "kbubble" -> {
                HieShots.body(sink, 2.0 - ex, -ey, -ez);
                KrakenArt.bubble(sink, -ex, 2.0 - ey, -ez, age, 3);
            }
            case "kbubbles" -> {
                HieShots.body(sink, -ex, -ey, -ez);
                for (int k = 0; k < 5; k++) {
                    double a = k * 1.1;
                    KrakenArt.bubble(sink, Math.cos(a) * (3.0 + k) - ex, 1.0 + 0.6 * k - ey, 4.0 + Math.sin(a) * (2.0 + k) - ez, age + k * 7, k);
                }
            }
            case "kink" -> {
                HieShots.body(sink, -ex, -ey, -ez);
                double ax = -2.0;
                double ay = 12.0;
                double az = 26.0;
                double ux = 2.0;
                double uy = -11.0;
                double uz = -26.0;
                double l = Math.sqrt(ux * ux + uy * uy + uz * uz);
                KrakenArt.ink(sink, ax - ex, ay - ey, az - ez, ux / l, uy / l, uz / l, l, age, 11);
            }
            default -> {
                return false;
            }
        }
        return true;
    }
}
