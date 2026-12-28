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

import com.hexhaki.piece.gun.Gun;
import com.hexhaki.piece.gun.GunRules;
import com.hexhaki.piece.gun.Shot;
import com.hexhaki.piece.gun.ShotArt;

/**
 * The named guns' shots, to judge: MOVE a gun's key (from the side), its key and "eye" (the shooter's own view), "hit" (close on whom it strikes) or "wall"
 * (a miss, into the stone behind). Tick 0 is the shot.
 */
public final class GunShotShots extends MoveScene {
    public static void main(String[] args) throws Exception {
        run(args, GunShotShots::new);
    }

    private static final double[] MUZZLE = {-0.2, 1.45, 1.3};
    private static final double BODY = 11.0;
    private static final double WALL = 15.0;

    @Override
    void set(String move, int t) {
        boolean wide = move.endsWith("wall");
        this.wall = WALL;
        if (move.endsWith("eye")) {
            this.eye = new double[] {0.0, 1.62, 0.0};
            this.at = new double[] {-0.1, 1.45, 10.0};
            this.me = new double[] {0.0, -40.0, 0.0};
            this.wide = 58.0;
        } else if (move.endsWith("hit") || wide) {
            this.eye = new double[] {-4.2, 2.5, (wide ? WALL : BODY) - 5.0};
            this.at = new double[] {-0.2, 1.4, (wide ? WALL : BODY) - 0.5};
            this.wide = 46.0;
        } else {
            this.eye = new double[] {-6.6, 2.7, 4.6};
            this.at = new double[] {0.0, 1.3, 6.4};
            this.wide = 68.0;
        }
        this.somebody(wide ? 2.4 : 0.0, BODY, "marine_1", 180.0);
    }

    @Override
    void effects(String move, int t, People.Canvas to) {
        Gun gun = null;
        for (Gun one : Gun.values()) {
            gun = move.startsWith(one.key()) ? one : gun;
        }
        Shot shot = gun.shot();
        double speed = GunRules.of(gun).speed();
        double end = (move.endsWith("wall") ? WALL : BODY - 0.3) - MUZZLE[2];
        double stop = end / speed;
        double x = MUZZLE[0] - this.eye[0];
        double y = MUZZLE[1] - this.eye[1];
        double z = MUZZLE[2] - this.eye[2];
        ShotArt.along(0.0, 0.0, 1.0);
        ShotArt.trail(this.sink, shot, (ticks, out) -> {
            out[0] = x;
            out[1] = y;
            out[2] = z + ticks * speed;
        }, speed, t + 0.6, stop, 1.0, t, this.seed);
        if (t + 0.6 > stop) {
            ShotArt.burst(this.sink, shot, x, y, z + end, 0.0, 0.0, 1.0, !move.endsWith("wall"), 1.0, t + 0.6 - stop, t, this.seed);
        }
    }
}
