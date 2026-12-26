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

import com.hexhaki.piece.gura.GuraArt;
import com.hexhaki.piece.gura.Heave;
import com.hexhaki.piece.gura.QuakeArt;
import com.hexhaki.piece.server.GuraMoves;

/** The Gura fruit's moves whole ({@link MoveScene}): {@code QuakeShots MOVE …}, MOVE one of tap, kaishin, shima, kabutowari, gekishin, split, tsunami, ultimate. */
public final class QuakeShots extends MoveScene {
    private static final double[] FIST = {-0.4, 1.35, 1.0};

    public static void main(String[] args) throws Exception {
        run(args, QuakeShots::new);
    }

    @Override
    void set(String move, int t) {
        this.tick = t;
        switch (move) {
            case "tap" -> {
                this.eye = new double[] {-5.6, 2.8, -3.6};
                this.at = new double[] {0.0, 1.3, 3.0};
                this.clip = "gura_punch";
                thrown(this.somebody(0.2, 6.0, "marine_1", 180.0), 0, 1, t - 4, 0.8, 0.45);
            }
            case "noon", "night" -> {
                this.eye = new double[] {-6.4, 5.2, -5.6};
                this.at = new double[] {0.4, 0.6, 5.0};
                this.clip = "gura_punch";
            }
            case "kaishin" -> {
                this.eye = new double[] {-6.4, 2.6, -1.6};
                this.at = new double[] {0.6, 1.9, 6.4};
                this.clip = t < 24 ? "gura_charge" : "gura_release";
                this.tick = t < 24 ? t : t - 24;
                thrown(this.somebody(0.6, 8.0, "marine_1", 180.0), 0.1, 1, t - 28, 1.6, 0.7);
                thrown(this.somebody(-1.6, 12.0, "marine_3", 180.0), -0.1, 1, t - 29, 1.6, 0.7);
            }
            case "shima" -> {
                this.eye = new double[] {-5.6, 3.6, 6.4};
                this.at = new double[] {0.5, 1.2, -0.6};
                this.clip = t < 60 ? "gura_shake" : "gura_tilt";
                this.tick = t < 60 ? t : t - 60;
                double[][] who = {{5.0, 2.0}, {-4.0, -4.0}, {3.0, -6.0}};
                for (int k = 0; k < who.length; k++) {
                    double d = Math.hypot(who[k][0], who[k][1]);
                    thrown(this.somebody(who[k][0], who[k][1], "marine_" + (k + 1), Math.toDegrees(Math.atan2(who[k][0], -who[k][1]))), who[k][0] / d, who[k][1] / d,
                        t - 60 - d / GuraMoves.SHOCK_SPEED, 1.2, 0.8);
                }
            }
            case "kabutowari" -> {
                this.eye = new double[] {-7.4, 3.6, 1.0};
                this.at = new double[] {0.5, 2.5, 7.6};
                double u = Math.min(1.0, t / 14.0);
                this.me = new double[] {0.0, 40.0 * u * (1.0 - u), 9.0 * u};
                this.clip = t < 11 ? "gura_leap" : "gura_slam";
                this.tick = t < 11 ? t : t - 11;
                thrown(this.somebody(1.0, 12.0, "marine_2", 180.0), 0.3, 0.9, t - 15, 0.5, 0.9);
                thrown(this.somebody(-3.0, 11.5, "marine_1", 180.0), -0.8, 0.5, t - 15, 0.5, 0.9);
            }
            case "gekishin" -> {
                this.eye = new double[] {-6.0, 2.8, 1.0};
                this.at = new double[] {0.6, 1.4, 6.4};
                double u = Math.max(0.0, Math.min(1.0, (t - 20) / 3.0));
                this.me = new double[] {0.0, 0.0, 5.0 * u};
                this.clip = t < 22 ? "gura_fist_charge" : "gura_gekishin";
                this.tick = t < 22 ? t : t - 22;
                thrown(this.somebody(0.0, 6.4, "marine_1", 180.0), 0, 1, t - 23, 2.2, 0.4);
            }
            case "split" -> {
                this.eye = new double[] {-6.6, 2.7, -2.6};
                this.at = new double[] {0.7, 1.7, 7.2};
                this.clip = "gura_split";
                this.wall = 26.0;
                thrown(this.somebody(0.9, 11.0, "marine_1", 180.0), 0.95, 0.2, t - 4 - 10.0 / GuraMoves.SPLIT_SPEED, 0.9, 0.6);
                thrown(this.somebody(-0.9, 13.0, "marine_2", 180.0), -0.95, 0.2, t - 4 - 12.0 / GuraMoves.SPLIT_SPEED, 0.9, 0.6);
            }
            case "tsunami" -> {
                this.eye = new double[] {-3.0, 9.0, -17.0};
                this.at = new double[] {0.0, 3.4, 12.0};
                this.wide = 66.0;
                this.clip = "gura_tsunami";
                this.somebody(1.0, 14.0, "marine_1", 180.0);
                this.somebody(-2.0, 18.0, "marine_2", 180.0);
            }
            default -> {
                this.eye = new double[] {-9.0, 8.4, -11.0};
                this.at = new double[] {1.0, 1.4, 11.0};
                this.clip = t < 20 ? "gura_ult_charge" : "gura_ult_release";
                this.tick = t < 20 ? t + 40 : t - 20;
                double[][] who = {{1.0, 9.0}, {-5.0, 14.0}, {5.0, 17.0}};
                for (int k = 0; k < who.length; k++) {
                    double d = Math.hypot(who[k][0], who[k][1]);
                    thrown(this.somebody(who[k][0], who[k][1], "marine_" + (k + 1), 180.0), who[k][0] / d, who[k][1] / d, t - 22 - d / Heave.WAVE, 1.0, 1.1);
                }
            }
        }
    }

    private static int dim(int rgb, double k) {
        return (int) ((rgb >> 16 & 255) * k) << 16 | (int) ((rgb >> 8 & 255) * k) << 8 | (int) ((rgb & 255) * k);
    }

    @Override
    int ground(String move, int t, int x, int z) {
        return move.equals("night") ? dim((x + z & 1) == 0 ? 0x536D33 : 0x4B642E, com.hexhaki.piece.client.fx.GroundTone.light(0.0, 1.0, 0.2))
            : move.equals("noon") ? (x + z & 1) == 0 ? 0x536D33 : 0x4B642E : super.ground(move, t, x, z);
    }

    private void glass(double x, double y, double z, double nx, double ny, double nz, double radius, double age, int s) {
        QuakeArt.glass(this.sink, x - this.eye[0], y - this.eye[1], z - this.eye[2], nx, ny, nz, radius, age, s);
    }

    private void shock(double x, double y, double z, double reach, double half, double strength, double age) {
        GuraArt.shock(this.sink, x - this.eye[0], y - this.eye[1], z - this.eye[2], 0, 0, 1, reach, half, strength, GuraMoves.SHOCK_SPEED, age, 5);
    }

    private void bubble(double radius, int t) {
        double[] at = this.clip.contains("ult") ? new double[] {-0.75, 1.75, -0.1} : new double[] {-0.62, 1.1, -0.34};
        GuraArt.bubble(this.sink, this.me[0] + at[0] - this.eye[0], this.me[1] + at[1] - this.eye[1], this.me[2] + at[2] - this.eye[2], radius, t, 3);
    }

    @Override
    void effects(String move, int t, People.Canvas to) {
        double ex = this.eye[0];
        double ey = this.eye[1];
        double ez = this.eye[2];
        switch (move) {
            case "tap" -> {
                this.glass(FIST[0], FIST[1], FIST[2] + 0.5, 0, 0, 1, 0.9, t - 2, 11);
                this.shock(FIST[0], FIST[1], FIST[2], 14.0, 0.45, 0.35, t - 2);
            }
            case "kaishin" -> {
                if (t < 24) {
                    this.bubble(0.2 + 0.26 * Math.min(1.0, t / 24.0), t);
                }
                this.glass(FIST[0], FIST[1], FIST[2] + 0.7, 0, 0, 1, 2.6, t - 25, 11);
                this.shock(FIST[0], FIST[1], FIST[2], 40.0, 0.48, 1.0, t - 25);
            }
            case "noon", "night" -> {
                // the ground broken by a tap aimed down at it, in the light there (client/fx/GroundTone)
                double light = move.equals("noon") ? 1.0 : com.hexhaki.piece.client.fx.GroundTone.light(0.0, 1.0, 0.2);
                int[] lit = {0x536D33, 0x866043, 0x4E6830, 0x7E5A3E, 0x587236, 0x8A6547};
                for (int k = 0; k < lit.length; k++) {
                    lit[k] = (int) Math.round(light * 255.0) << 24 | dim(lit[k], light);
                }
                this.glass(FIST[0], FIST[1], FIST[2] + 0.5, 0, -0.55, 0.83, 2.0, t - 2, 11);
                QuakeArt.blow(this.sink, -ex, -ey, 5.0 - ez, 5.6, 0.9, t - 3, this.seed, null, lit);
            }
            case "shima" -> {
                if (t < 60) {
                    QuakeArt.held(this.sink, -ex, -ey, -ez, GuraMoves.SHAKE_RADIUS, t, 10, this.seed, null, GuraShots.GROUND);
                } else {
                    QuakeArt.tilted(this.sink, -ex, -ey, -ez, GuraMoves.SHAKE_RADIUS, 1.0, GuraMoves.SHOCK_SPEED, t - 60, this.seed, null, GuraShots.GROUND);
                }
                double age = t < 60 ? Math.min(t - 4, GuraArt.CRACK_HOLD - 0.5) : GuraArt.CRACK_HOLD + t - 60;
                this.glass(1.25, 1.45, 0.25, 1, 0, 0, 1.0, age, 12);
                this.glass(-1.25, 1.45, 0.25, -1, 0, 0, 1.0, age, 13);
            }
            case "kabutowari" -> {
                QuakeArt.land(this.sink, -ex, -ey, -ez, 2.6, t, 4, null, GuraShots.GROUND);
                if (t < 14) {
                    GuraArt.bubble(this.sink, -0.35 - ex, this.me[1] + 2.1 - ey, this.me[2] - ez, 0.42, t, 3);
                }
                QuakeArt.blow(this.sink, -ex, -ey, 9.0 - ez, 7.0, 1.0, t - 14, this.seed, null, GuraShots.GROUND);
            }
            case "gekishin" -> {
                if (t < 23) {
                    this.bubble(0.26 + 0.34 * Math.min(1.0, t / 20.0), t);
                }
                this.glass(0.0, 1.1, 7.6, 0, 0, 1, 2.3, t - 23, 16);
                this.shock(0.0, 1.1, 6.4, 18.0, 0.28, 1.0, t - 23);
            }
            case "split" -> {
                double length = 24.0;
                QuakeArt.blade(this.sink, -ex, 1.07 - ey, 1.3 - ez, 0, 0, 1, length, GuraMoves.SPLIT_HALF, GuraMoves.SPLIT_SPEED, t - 4, this.seed);
                this.glass(0.0, 1.07, 1.3, 0, 0, 1, 2.2, t - 4, 17);
            }
            case "tsunami" -> {
                this.glass(1.3, 1.3, 0.0, 1, 0, 0, 0.9, t - 4, 12);
                this.glass(-1.3, 1.3, 0.0, -1, 0, 0, 0.9, t - 4, 13);
                for (int side = -1; side <= 1; side += 2) {
                    GuraArt.tsunami(this.sink, -side * GuraMoves.TSUNAMI_SIDE - ex, -ey, GuraMoves.TSUNAMI_AHEAD - ez, side * GuraMoves.TSUNAMI_SPEED, 0,
                        GuraMoves.TSUNAMI_LENGTH, GuraMoves.TSUNAMI_HEIGHT, GuraMoves.TSUNAMI_LIFE, GuraMoves.TSUNAMI_RISE, GuraMoves.TSUNAMI_RISE, t - 4, 11 + side);
                }
            }
            default -> {
                if (t < 22) {
                    this.bubble(0.8, t);
                } else {
                    GuraShots.ultimate(this.sink, ex, ey, ez, t - 22, 1.0);
                }
            }
        }
    }
}
