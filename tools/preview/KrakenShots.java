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
import com.hexhaki.piece.boss.KrakenInk;
import com.hexhaki.piece.dragon.FireMesh;

/**
 * 5.6.7: the Kraken's bubbles and ink beam (boss/KrakenArt) for FxPreview, round the scene's middle. Shots after the camera:
 * {@code |kbubble:age} one bubble 2 blocks up, {@code |kbubbles:age} five drifting at the middle, {@code |kink:age} its ink (6.6.0:
 * boss/KrakenInk) {@code age} ticks after its jet left its beak: the jet, the cloud over the middle, the column, its shadow, with a body
 * standing under it.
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
                // its ink age ticks after its jet left its beak (boss/KrakenInk): its mouth 30 blocks off and 4 up, the spot under a
                // body standing on the sea at the middle, its cloud KrakenInk.HIGH over it
                HieShots.body(sink, -ex, -ey, -ez);
                double mx = -30.0;
                double my = 4.0;
                double mz = 12.0;
                double high = KrakenInk.HIGH;
                double seconds = age / 20.0;
                if (age >= 0 && age <= 36 + 8) {
                    double tail = Math.max(0.0, (age - 36) / 8.0);
                    KrakenArt.jet(sink, mx - ex, my - ey, mz - ez, -ex, high - ey, -ez, tail, Math.min(1.0, age / KrakenInk.JET), seconds, 11);
                }
                if (age < KrakenInk.down() + KrakenInk.POUR) {
                    KrakenArt.mark(sink, -ex, 0.02 - ey, -ez, KrakenInk.near(age), seconds);
                }
                KrakenArt.cloud(sink, -ex, high - ey, -ez, KrakenInk.cloud(age), seconds, 11);
                if (KrakenInk.pours(age)) {
                    KrakenArt.column(sink, -ex, KrakenInk.top(age) - ey, -ez, KrakenInk.bottom(age) - ey, KrakenInk.onSea(age),
                        age > KrakenInk.down() + KrakenInk.POUR, seconds, 11);
                }
            }
            default -> {
                return false;
            }
        }
        return true;
    }
}
