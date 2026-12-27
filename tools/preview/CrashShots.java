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
import com.hexhaki.piece.haki.ConquerorClashRules;
import com.hexhaki.piece.haki.CrashArt;
import com.hexhaki.piece.haki.CrashRules;
import com.hexhaki.piece.haki.StunFall;
import com.hexhaki.piece.matter.Matter;

/**
 * The loser of a clash thrown into a wall (haki/CrashRules, CrashArt, StunFall.slammed), as somebody standing by sees it, the shake with it:
 * {@code CrashShots VIEW_SPEED OUT/ WxH FROM-TO:STEP}, tick 0 the throw. VIEW: {@code side} or {@code behind} (the winner's own view), SPEED
 * the throw's in hundredths of a block a tick.
 */
public final class CrashShots extends MoveScene {
    private static final double FROM = 1.5;
    private static final double FACE = 13.0;
    private static final int DOWN = 60;
    private static final int[] STONE = {0xFF8E8E8E, 0xFF828282, 0xFF747476};

    private double met = Double.POSITIVE_INFINITY;
    private double hit;

    public static void main(String[] args) throws Exception {
        run(args, CrashShots::new);
    }

    @Override
    void set(String move, int t) {
        double speed = Integer.parseInt(move.substring(move.indexOf('_') + 1)) / 100.0;
        this.wall = FACE;
        this.me = new double[] {0.0, 0.0, FROM - 3.0};
        this.clip = null;
        double[] z = {FROM};
        CrashRules.Body body = new CrashRules.Body() {
            @Override
            public void move(double x, double y, double dz) {
                z[0] = Math.min(FACE - 0.3, z[0] + dz);
            }

            @Override
            public void back(double x, double y, double was) {
                z[0] = was;
            }

            @Override
            public double x() {
                return 0.0;
            }

            @Override
            public double y() {
                return 0.0;
            }

            @Override
            public double z() {
                return z[0];
            }
        };
        double v = speed;
        for (int k = 1; k <= t && v > ConquerorClashRules.PLOUGH_STOP; k++) {
            if (CrashRules.go(body, 0.0, 1.0, v).crashed()) {
                this.met = k;
                this.hit = v;
                break;
            }
            v *= ConquerorClashRules.PLOUGH_DRAG;
        }
        People.Body b = this.somebody(0.0, z[0], "pirate_1", 180.0);
        b.elbows = true;
        if (t > 0) {
            StunFall.Frame f = StunFall.slammed(t, t - this.met, DOWN, 3L);
            double way = StunFall.off(t - this.met) ? -1.0 : 1.0;
            double tilt = Math.toDegrees(f.angle());
            b.base = new People.Frame().move(b.x, 0.3 * f.flat(), b.z + way * f.slide()).turnDeg(1, -b.yaw).turnDeg(0, -way * tilt).turnDeg(1, b.yaw);
        }
        if (move.startsWith("behind")) {
            this.eye = new double[] {1.1, 2.3, FROM - 7.0};
            this.at = new double[] {0.0, 1.2, FACE};
        } else {
            this.eye = new double[] {-6.0, 1.62, 6.5};
            this.at = new double[] {0.4, 1.7, 11.8};
        }
        this.wide = 84.0;
        // the view shaken as the game shakes it
        double force = CrashRules.force(this.hit);
        double away = Math.sqrt(Math.pow(this.eye[0], 2) + Math.pow(this.eye[2] - FACE, 2));
        double shake = t < this.met || force <= 0.0 ? 0.0 : CrashRules.shake(force) * Math.max(0.0, 1.0 - away / CrashRules.shakeReach(force))
            * Math.pow(0.6, Math.max(0.0, t - this.met - CrashRules.shakeTicks(force)));
        if (shake > 0.01) {
            double yaw = Math.toRadians((Math.sin(t * 2.7) + 0.5 * Math.sin(t * 5.3 + 1.7)) * shake * 2.2 * 0.6);
            double pitch = Math.toRadians((Math.sin(t * 3.1 + 0.4) + 0.5 * Math.sin(t * 6.1)) * shake * 2.2 * 0.5);
            double dx = this.at[0] - this.eye[0];
            double dz = this.at[2] - this.eye[2];
            this.at = new double[] {this.eye[0] + dx * Math.cos(yaw) - dz * Math.sin(yaw), this.at[1] - pitch * Math.hypot(dx, dz),
                this.eye[2] + dx * Math.sin(yaw) + dz * Math.cos(yaw)};
        }
    }

    @Override
    void effects(String move, int t, People.Canvas to) {
        double age = t - this.met;
        double force = CrashRules.force(this.hit);
        if (age < 0.0 || force <= 0.0) {
            return;
        }
        Matter dust = CrashArt.dust(STONE[0]);
        CrashArt.crash(this.sink, -this.eye[0], 1.0 - this.eye[1], FACE - this.eye[2], 0.0, -1.0, 1.0, CrashRules.cloud(force), age, dust, STONE, this.seed);
    }
}
