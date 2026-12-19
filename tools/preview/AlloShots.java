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

import com.hexhaki.piece.allo.AlloArt;
import com.hexhaki.piece.allo.AlloRules;
import com.hexhaki.piece.dragon.FireMesh;
import com.hexhaki.piece.lucci.LucciArt;
import com.hexhaki.piece.ushi.UshiArt;

/**
 * The Ryu Ryu no Mi's effects for tools/preview/AlloPreview (after a "|" in a shot: name:age[:more]), drawn where the form's clip
 * puts them (the form facing +z): claw (X Calibur's blow: 0, 1 or 2), bite (at the jaws' socket), sweep (0 the hybrid's, 1 the
 * beast's), ret (the upward return), cone (the hybrid's roar), quake (the beast's), scar, crater, ring, slam.
 */
public final class AlloShots {
    private AlloShots() {
    }

    static void shot(FireMesh.Sink sink, double[] eye, String[] move) {
        double ex = eye[0];
        double ey = eye[1];
        double ez = eye[2];
        double age = move.length > 1 ? Double.parseDouble(move[1]) : 2;
        int more = move.length > 2 ? Integer.parseInt(move[2]) : 0;
        switch (move[0]) {
            case "claw" -> {
                double tilt = more == 0 ? 40 : more == 1 ? 140 : 90;
                AlloArt.claw(sink, -ex, (more == 2 ? 2.0 : 2.4) - ey, (more == 2 ? 2.0 : 1.8) - ez, 0, 0, 1, tilt, AlloRules.CALIBUR_CLAW, 0.6,
                    age, 3);
            }
            case "bite" -> {
                double[] j = AlloPreview.bone("bite_socket");
                AlloArt.bite(sink, j[0] - ex, j[1] - ey, j[2] + 0.2 - ez, 0, 1, more == 1 ? 2.8 : 1.0, age, 4);
            }
            case "sweep" -> AlloArt.sweep(sink, -ex, -ey, -ez, 0, 1, more == 1 ? AlloRules.BEAST_SWEEP_RADIUS : AlloRules.HYBRID_SWEEP_RADIUS,
                more == 1 ? 3.0 : 0.7, more == 1 ? 2 : 1, false, age, 5);
            case "ret" -> AlloArt.sweep(sink, -ex, -ey, -ez, 0, 1, AlloRules.RETURN_REACH, 1.0, 1, true, age, 6);
            case "cone" -> {
                for (int k = 0; k * 4 <= AlloRules.ROAR_SUSTAIN_CHARGED; k++) {
                    LucciArt.cone(sink, -ex, 3.1 - ey, 1.6 - ez, 0, 0, 1, AlloRules.roarReach(1.0), AlloRules.ROAR_HALF, age - 4 * k, false, 7 + k);
                }
            }
            case "quake" -> AlloArt.quake(sink, -ex, -ey, -ez, AlloRules.beastRoarRadius(1.0), 1.0, AlloRules.ROAR_SUSTAIN_CHARGED, age, 8);
            case "scar" -> AlloArt.scar(sink, -ex, -ey, 2.4 - ez, 0, 1, AlloRules.CALIBUR_SCAR, 0.6, age, 9);
            case "crater" -> AlloArt.crater(sink, -ex, -ey, 4.0 - ez, AlloRules.CRATER, age, 200, 10);
            case "ring" -> UshiArt.ring(sink, -ex, 1.2 - ey, 2.2 - ez, 0, 0, 1, 1.4, age, 11);
            case "slam" -> UshiArt.slam(sink, -ex, -ey, 2.4 - ez, more > 0 ? more : 2.2, 0x8A7054, age, 12);
            default -> {
            }
        }
    }
}
