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

import com.hexhaki.piece.ancient.AncientArt;
import com.hexhaki.piece.ancient.AncientGun;

/** The ancient cannons at work, to judge: MOVE one of pluton, gaon, frost (from the side), their name and "near" (at the muzzle), "eye" (the gunner's own view), "gather" and "hit". */
public final class AncientShots extends MoveScene {
    public static void main(String[] args) throws Exception {
        run(args, AncientShots::new);
    }

    private static final double[] MUZZLE = {0.0, 1.7, 2.2};
    private static final double HIT = 30.0;

    @Override
    void set(String move, int t) {
        this.me = new double[] {0.0, 0.0, 0.0};
        this.wall = move.endsWith("open") ? 1000.0 : HIT;
        if (move.endsWith("near")) {
            this.eye = new double[] {-4.2, 2.6, 0.6};
            this.at = new double[] {0.0, 1.7, 4.0};
            this.wide = 55.0;
        } else if (move.endsWith("eye")) {
            this.eye = new double[] {0.0, 2.6, -0.6};
            this.at = new double[] {0.0, 1.8, 12.0};
            this.me = new double[] {0.0, -40.0, 0.0};
            this.wide = 70.0;
        } else if (move.endsWith("hit")) {
            this.eye = new double[] {-9.0, 4.0, 20.0};
            this.at = new double[] {0.0, 1.8, 29.0};
            this.wide = 55.0;
        } else {
            this.eye = new double[] {-22.0, 8.0, 6.0};
            this.at = new double[] {0.0, 1.0, 15.0};
            this.wide = 62.0;
        }
        this.somebody(-2.4, 17.0, "marine_1", 160.0);
        this.somebody(2.2, 23.0, "marine_2", 190.0);
    }

    @Override
    void effects(String move, int t, People.Canvas to) {
        AncientGun gun = move.startsWith("pluton") ? AncientGun.PLUTON : move.startsWith("gaon") ? AncientGun.GAON : AncientGun.FROST;
        double x = MUZZLE[0] - this.eye[0];
        double y = MUZZLE[1] - this.eye[1];
        double z = MUZZLE[2] - this.eye[2];
        boolean gathering = t < gun.gather;
        AncientArt.collar(this.sink, gun, x, y, z - 0.25, 0.0, 0.0, 1.0, 0.42, gathering ? 1.0 : 0.0, t, this.seed);
        if (gathering) {
            AncientArt.gather(this.sink, gun, x, y, z, 0.0, 0.0, 1.0, (double) t / gun.gather, t, this.seed);
        } else {
            boolean open = move.endsWith("open");
            AncientArt.shot(this.sink, gun, x, y, z, 0.0, 0.0, 1.0, open || gun == AncientGun.GAON ? gun.reach : HIT - MUZZLE[2], !open, t - gun.gather, t, this.seed);
        }
    }
}
