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
import com.hexhaki.piece.mochi.MochiDraw;
import com.hexhaki.piece.mochi.MochiV2;

/**
 * The Mochi fruit's moves whole ({@link MoveScene}): {@code DoughShots MOVE …}, MOVE one of fist, muddle, claw, clawhaki, chestnut, anemone,
 * buzz, slam, awaken, power, lance, lasso, oblivion, storm, scorch, scorchslam. The effects are {@link MochiShots}' own.
 */
public final class DoughShots extends MoveScene {
    public static void main(String[] args) throws Exception {
        MochiShots.bare = true;
        run(args, DoughShots::new);
    }

    /** The tick the wheel meets whoever stands in its way. */
    private static final int CAUGHT = 15;

    private void view(double ex, double ey, double ez, double ax, double ay, double az, double wide) {
        this.eye = new double[] {ex, ey, ez};
        this.at = new double[] {ax, ay, az};
        this.wide = wide;
    }

    @Override
    void set(String move, int t) {
        this.tick = t;
        this.myYaw = 0.0;
        switch (move) {
            case "punch" -> {
                this.view(-6.5, 2.6, 1.0, 0.0, 1.3, 5.0, 60);
                this.clip = "mochi_punch_1";
                this.rightless = t <= MochiDraw.PUNCH_LIFE;
                thrown(this.somebody(0.0, 9.6, "marine_1", 180.0), 0, 1, t - 7, 0.4, 0.25);
            }
            case "fist" -> {
                this.view(-9.5, 3.4, 2.0, 0.0, 1.9, 9.0, 62);
                this.clip = t < 14 ? "mochi_yaki_charge" : "mochi_yaki_fire";
                this.tick = t < 14 ? t + 40 : t - 14;
                this.rightless = t < 14;
                thrown(this.somebody(0.0, 14.0, "marine_1", 180.0), 0.1, 1, t - 20, 0.75, 0.5);
            }
            case "muddle" -> {
                this.view(-7.5, 5.2, -4.2, 0.0, 0.5, 4.0, 56);
                this.clip = "mochi_muddle";
                this.somebody(0.4, 6.0, "marine_1", 180.0);
            }
            case "claw", "clawhaki" -> {
                this.view(-10.5, 4.4, -1.0, 0.4, 3.6, 7.0, 64);
                this.clip = "mochi_claw";
                People.Body b = this.somebody(1.2, 8.6, "marine_1", 180.0);
                thrown(b, 0.5, 0.86, t - 9, 0.35, 0.75);
            }
            case "chestnut" -> {
                this.view(-7.5, 3.6, -4.5, 0.0, 3.0, 3.0, 62);
                this.clip = "mochi_chestnut";
                this.somebody(1.0, 8.0, "marine_1", 180.0);
            }
            case "anemone" -> {
                this.view(-13.0, 6.5, -3.0, 0.0, 2.2, 7.0, 60);
                this.clip = "mochi_donuts";
                this.somebody(0.5, 8.2, "marine_1", 180.0);
                this.somebody(-1.6, 7.2, "marine_2", 160.0);
            }
            case "buzz", "slam", "scorch", "scorchslam" -> {
                boolean slam = move.endsWith("slam");
                if (slam) {
                    this.view(-19.0, 9.0, 6.0, 1.0, 6.0, 16.0, 66);
                } else {
                    this.view(-17.0, 7.5, -6.0, 0.0, 2.0, 9.0, 66);
                }
                int c = t - CAUGHT;
                this.gone = c < 2;
                this.clip = c < 2 ? null : "mochi_buzz";
                this.tick = c;
                this.me = new double[] {0.0, 0.0, rolled(Math.min(t, CAUGHT))};
                boolean hot = move.startsWith("scorch");
                double turns = hot ? MochiDraw.SCORCH_TURNS : MochiDraw.BUZZ_TURNS;
                this.myYaw = c < 2 ? 0.0 : MochiDraw.buzzBodyYaw(c, 0.0F, turns);
                this.rightless = c >= 2 && c < MochiDraw.BUZZ_END;
                double[] st = {0.0, 0.0, 10.5};
                if (c >= MochiDraw.BUZZ_HIT) {
                    MochiDraw.buzzStuck(c, 0, 0, 0, this.me[2], 0.0, st, turns, hot ? MochiDraw.LEAN_GIRTH : 1.0);
                }
                People.Body b = this.somebody(st[0], st[2], "marine_1", 180.0);
                b.y = Math.max(0.0, st[1]);
            }
            case "awaken" -> {
                this.view(-3.4, 2.0, 4.6, 0.0, 1.2, 0.0, 56);
                this.clip = "mochi_awaken";
            }
            case "power" -> {
                this.view(-5.6, 2.6, -2.4, 0.0, 1.3, 3.0, 58);
                this.clip = t < 24 ? "mochi_power" : (t - 24) / 12 % 2 == 0 ? "mochi_power_1" : "mochi_power_2";
                this.tick = t < 24 ? t : (t - 24) % 12;
                thrown(this.somebody(0.3, 5.5, "marine_1", 180.0), 0.05, 1, t - 38, 0.3, 0.2);
            }
            case "lance" -> {
                this.view(-8.0, 3.2, 0.5, 0.0, 1.6, 5.0, 60);
                int full = (int) MochiV2.LANCE_FULL;
                this.clip = t < full ? "mochi_lance_charge" : "mochi_lance_fire";
                this.tick = t < full ? t : t - full;
                this.rightless = t < full;
                thrown(this.somebody(0.0, 6.0, "marine_1", 180.0), 0.1, 1, t - full - 2 - (int) MochiV2.LANCE_BOOM, 0.5, 0.45);
            }
            case "lasso" -> {
                this.view(-6.5, 5.0, -2.6, 0.0, 1.7, 3.6, 60);
                double thrown = 40.0;
                double pull = thrown + MochiV2.LASSO_SHOOT + MochiV2.LASSO_HOLD;
                double there = pull + MochiV2.LASSO_PULL;
                this.clip = t < thrown ? "mochi_lasso_hold" : "mochi_lasso";
                this.tick = t < thrown ? t : t - thrown;
                this.rightless = t < there + 3;
                double z = t <= pull ? 9.0 : t >= there ? 1.6 : 9.0 - 7.4 * (t - pull) / (there - pull);
                People.Body b = this.somebody(0.2, z, "marine_1", 180.0);
                b.y = t > pull && t < there ? 0.5 * Math.sin(Math.PI * (t - pull) / (there - pull)) : 0.0;
            }
            case "oblivion" -> {
                this.view(-6.6, 3.0, 0.4, 0.2, 1.2, 4.2, 58);
                this.clip = "mochi_oblivion";
                People.Body b = this.somebody(0.2, 5.0, "marine_1", 180.0);
                thrown(b, 0.1, 1, t - (int) MochiV2.OBL_BURST, 0.45, 0.5);
            }
            default -> {
                this.view(-9.0, 4.2, -3.4, 0.0, 1.6, 4.5, 60);
                this.clip = "mochi_storm";
                thrown(this.somebody(0.0, 8.0, "marine_1", 180.0), 0.1, 1, t - (int) MochiV2.STORM_BOOM, 0.6, 0.5);
            }
        }
    }

    private static double rolled(int age) {
        double r = 0.0;
        for (int t = 0; t < age; t++) {
            r += MochiDraw.BUZZ_SPEED * Math.min(1.0, (t + 2) / 12.0);
        }
        return r;
    }

    @Override
    void effects(String move, int t, People.Canvas to) {
        String[] shot = switch (move) {
            case "punch" -> new String[] {"mpunch", "" + t};
            case "fist" -> t < 14 ? new String[] {"myaki", "" + (t - 14)} : new String[] {"myaki", "" + (t - 14)};
            case "muddle" -> new String[] {"mmuddle", "" + t};
            case "claw" -> new String[] {"mclaw", "" + t};
            case "clawhaki" -> new String[] {"mclaw", "" + t, "c"};
            case "chestnut" -> new String[] {"mchestnut", "" + t};
            case "anemone" -> t < 70 ? new String[] {"marea", "" + t} : new String[] {"marea", "" + t, "-", "" + (t - 70)};
            case "buzz", "slam" -> new String[] {"mbuzz", "" + t};
            case "scorch", "scorchslam" -> new String[] {"mscorch", "" + t};
            case "awaken" -> new String[] {"mawaken", "" + t};
            case "power" -> t < 24 ? new String[] {"mpower", "" + t} : new String[] {"mpower", "" + t, "" + (t - 24) % 12, "" + (t - 24) / 12 % 2};
            case "lance" -> new String[] {"mlance", "" + t};
            case "lasso" -> new String[] {"mlasso", "" + t};
            case "oblivion" -> new String[] {"mobliv", "" + t};
            default -> new String[] {"mstorm", "" + t};
        };
        MochiShots.shot(this.sink, this.eye, shot);
    }
}
