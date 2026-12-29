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
import com.hexhaki.piece.magu.LavaRock;

/** Lava rock up close: {@code RockEyes fist|claw|chunks OUT/ WxH FROM-TO:STEP}, turned a little further every tick. */
public final class RockEyes extends MoveScene {
    public static void main(String[] args) throws Exception {
        run(args, RockEyes::new);
    }

    @Override
    void set(String move, int t) {
        this.gone = true;
        this.eye = new double[] {0, 1.6, 0};
        this.at = new double[] {0, 1.6, -4};
        this.wide = 50;
    }

    @Override
    void effects(String move, int t, People.Canvas to) {
        double a = Math.toRadians(t * 5.0);
        if (move.equals("chunks")) {
            for (int k = 0; k < 6; k++) {
                LavaRock.chunk(this.sink, -1.5 + k * 0.6, 0.0, -4, 0.28, t * 0.2, 0.9 - 0.16 * k, 0.95, 1.0, t, k);
            }
            return;
        }
        LavaRock.Frame f = new LavaRock.Frame().along(0, 0, -4, Math.sin(a), -0.25, Math.cos(a), 0.85);
        LavaRock.Faces out = (xyz, argb, n, glows) -> this.sink.quad(xyz, argb);
        LavaRock.all(out, f, move.equals("claw") ? LavaRock.CLAW : LavaRock.FIST, 0.72, 0.94, 1.0, t);
    }
}
