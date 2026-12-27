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
import com.hexhaki.piece.magu.MaguArt;
import com.hexhaki.piece.magu.MeigoArt;
import com.hexhaki.piece.server.MaguMoves;

/** The Magma fruit's moves whole ({@link MoveScene}): {@code LavaShots MOVE …}, MOVE one of tap, funka, meigo, ownmeigo, ryusei, hound, erupt, flow. */
public final class LavaShots extends MoveScene {
    private static final double[] FIST = {-0.4, 1.35, 1.0};
    /** Dai Funka let go; Ryusei Kazan let go. */
    private static final int LET_GO = 40;
    private static final int RAINS = 34;
    /** Meigo's blow. */
    private static final int STRIKES = 8;

    public static void main(String[] args) throws Exception {
        run(args, LavaShots::new);
    }

    @Override
    void set(String move, int t) {
        this.tick = t;
        switch (move) {
            case "tap" -> {
                this.eye = new double[] {-6.0, 2.8, -2.6};
                this.at = new double[] {0.0, 1.3, 4.4};
                this.clip = "magu_punch";
                thrown(this.somebody(-0.4, 9.0, "marine_1", 180.0), 0, 1, t - 5, 0.7, 0.4);
            }
            case "funka" -> {
                this.eye = new double[] {-8.4, 3.4, -3.4};
                this.at = new double[] {0.6, 2.0, 7.6};
                this.wide = 62.0;
                this.clip = t < LET_GO ? "magu_charge" : "magu_release";
                this.tick = t < LET_GO ? t : t - LET_GO;
                thrown(this.somebody(-0.4, 15.0, "marine_1", 180.0), 0, 1, t - LET_GO - 9, 1.8, 0.8);
                thrown(this.somebody(-4.0, 17.0, "marine_3", 180.0), -0.7, 0.7, t - LET_GO - 9, 1.2, 0.8);
                thrown(this.somebody(3.0, 14.0, "marine_2", 180.0), 0.9, 0.2, t - LET_GO - 9, 1.2, 0.8);
            }
            case "meigo" -> {
                double u = Math.max(0.0, Math.min(1.0, (t - MeigoArt.WIND) / (double) (STRIKES - MeigoArt.WIND)));
                this.me = new double[] {0.0, 0.0, 8.0 * u};
                this.eye = new double[] {-4.9, 2.4, -1.0 + 7.2 * u};
                this.at = new double[] {-0.3, 1.25, 1.0 + 8.4 * u};
                this.clip = t < STRIKES - 1 ? "magu_meigo_wind" : "magu_meigo";
                this.tick = t < STRIKES - 1 ? t : t - STRIKES + 1;
                this.struck(this.somebody(-0.3, 9.2, "marine_1", 180.0), 1.0, t);
            }
            case "ownmeigo" -> {
                // the first person: the view's own axes, ahead is -z
                this.eye = new double[] {0.0, 1.62, 0.0};
                this.at = new double[] {0.0, 1.62, -8.0};
                this.wide = 70.0;
                this.gone = true;
                double u = Math.max(0.0, Math.min(1.0, (t - MeigoArt.WIND) / (double) (STRIKES - MeigoArt.WIND)));
                this.struck(this.somebody(0.0, -9.2 + 8.0 * u, "marine_1", 0.0), -1.0, t);
            }
            case "ryusei" -> {
                this.eye = new double[] {-10.5, 4.6, -5.0};
                this.at = new double[] {1.0, 4.4, 9.0};
                this.wide = 70.0;
                this.clip = t < RAINS ? "magu_sky" : "magu_sky_end";
                this.tick = t < RAINS ? t : t - RAINS;
                thrown(this.somebody(0.0, 14.0, "marine_1", 180.0), 0.2, 1, t - RAINS - 17, 0.8, 0.8);
                thrown(this.somebody(-4.0, 17.0, "marine_2", 180.0), -1, 0.2, t - RAINS - 20, 0.8, 0.8);
            }
            case "hound" -> {
                this.eye = new double[] {-9.6, 3.6, -5.6};
                this.at = new double[] {1.6, 2.0, 9.0};
                this.wide = 70.0;
                this.clip = "magu_hound";
                People.Body bitten = this.somebody(-0.2, 12.0, "marine_1", 180.0);
                double front = 2.6 + (t - 3) * MaguMoves.HOUND_SPEED;
                if (t < 27 && front > 10.0) {
                    bitten.z = front + 1.4;
                    bitten.y = 0.9;
                } else if (t >= 27) {
                    bitten.z = 2.6 + 24 * MaguMoves.HOUND_SPEED + 1.4;
                    thrown(bitten, 0, 1, t - 26, 0.7, 0.6);
                }
            }
            case "erupt" -> {
                this.eye = new double[] {-11.0, 6.4, -9.0};
                this.at = new double[] {0.6, 1.8, 1.4};
                this.wide = 66.0;
                this.clip = "magu_erupt";
                double[][] who = {{4.0, 3.0}, {-3.0, 6.0}, {2.0, -6.0}};
                for (int k = 0; k < who.length; k++) {
                    thrown(this.somebody(who[k][0], who[k][1], "marine_" + (k + 1), 180.0), 0.1, 0.1, t - 9 - 5 * k, 0.4, 1.3);
                }
            }
            default -> {
                this.eye = new double[] {-9.0, 3.6, 3.0};
                this.at = new double[] {0.5, 1.0, 9.6};
                this.wide = 64.0;
                double u = Math.max(0.0, Math.min(1.0, t / 11.0));
                this.me = t > 0 && t < 11 ? new double[] {0.0, -60.0, 0.0} : new double[] {0.0, 0.0, 18.0 * u};
                this.clip = t < 11 ? "magu_melt" : "magu_rise";
                this.tick = t < 11 ? t : t - 11;
                thrown(this.somebody(0.2, 9.0, "marine_1", 180.0), 0.4, 1, t - 5, 0.5, 0.5);
                thrown(this.somebody(1.8, 19.0, "marine_3", 180.0), 0.9, 0.2, t - 11, 0.5, 1.2);
            }
        }
    }

    private static double[] moved(double[] m, double[] v) {
        double[] out = new double[3];
        com.hexhaki.piece.style.HandMoves.apply(m, v, out);
        return out;
    }

    /** Whom Meigo strikes: hanging on the arm a little off the ground, then thrown on {@code way}. */
    private void struck(People.Body b, double way, int t) {
        if (t >= STRIKES) {
            b.y = 0.3 * Math.min(1.0, (t - STRIKES) / 2.0);
        }
        thrown(b, 0, way, t - STRIKES - MeigoArt.HOLD, 1.7, 0.45);
    }

    /** A point of the posed right arm: 0 the shoulder, 1 the fist. */
    private double[] rightArm(double along) {
        People.Frame arm = along <= 0.5 ? this.user.parts[2] : this.user.parts[2].copy().move(0, 4 / 16.0, 0).turnDeg(0, this.user.bent[0]).move(0, -4 / 16.0, 0);
        return arm.at(-0.5 / 16, (-1.0 + 10.5 * along) / 16, 0.0);
    }

    /** Meigo's arm from {@code from} by way of the hand at {@code hand}, and what it does, as client/magu/MaguFx draws them; {@code way} 1 toward +z. */
    private void meigo(double[] from, double[] elbow, double[] hand, double x, double z, double way, int t) {
        double ey = this.eye[1];
        double ez = this.eye[2];
        double since = t < STRIKES ? -1.0 : t - STRIKES;
        double[] struck = {x, 0.95, z};
        double out = MeigoArt.out(since);
        double[] tip = {hand[0] + (struck[0] - hand[0]) * out, hand[1] + (struck[1] - hand[1]) * out, hand[2] + (struck[2] + way * MeigoArt.THROUGH - hand[2]) * out};
        if (from != null && since <= MeigoArt.HOLD + MeigoArt.COOL) {
            double lit = since <= MeigoArt.HOLD ? 1.0 : Math.max(0.0, 1.0 - (since - MeigoArt.HOLD) / 4.0);
            MeigoArt.arm(this.sink, from[0] - this.eye[0], from[1] - ey, from[2] - ez, elbow[0] - this.eye[0], elbow[1] - ey, elbow[2] - ez, tip[0] - this.eye[0], tip[1] - ey, tip[2] - ez, MeigoArt.grown(t, since), 1.0, MeigoArt.size(since),
                MeigoArt.hot(since), lit, t, 8);
        }
        MeigoArt.pierce(this.sink, struck[0] - this.eye[0], struck[1] - ey, struck[2] - ez, 0, 0, way, 1.0, since, -ey, 8);
        MeigoArt.blast(this.sink, struck[0] - this.eye[0], struck[1] - ey, struck[2] + way * MeigoArt.THROUGH - ez, 0, 0, way, 3.6, since - MeigoArt.HOLD, -ey, 9);
    }

    private void burst(double x, double y, double z, double radius, double age, int s) {
        MaguArt.burst(this.sink, x - this.eye[0], y - this.eye[1], z - this.eye[2], radius, Math.min(1.0, radius / 8.0), age, s, -this.eye[1]);
    }

    private void pool(double x, double z, double radius, double age, double life, int s) {
        MaguArt.pool(this.sink, x - this.eye[0], -this.eye[1], z - this.eye[2], radius, age, life, s, null);
    }

    private void fist(double z, double size, double age) {
        MaguArt.fist(this.sink, FIST[0] - this.eye[0], FIST[1] - this.eye[1], z - this.eye[2], 0, 0, 1, size, age, 9);
    }

    @Override
    void effects(String move, int t, People.Canvas to) {
        double ex = this.eye[0];
        double ey = this.eye[1];
        double ez = this.eye[2];
        switch (move) {
            case "tap" -> {
                if (t >= 2 && t < 5) {
                    this.fist(1.2 + (t - 2) * 2.4, 0.42, t - 2);
                }
                this.burst(-0.4, 1.1, 8.6, 2.4, t - 5, 11);
                this.pool(-0.4, 8.6, 1.4, t - 5, 70, 12);
            }
            case "funka" -> {
                if (t < LET_GO) {
                    MaguArt.swell(this.sink, -0.62 - ex, 1.1 - ey, -0.2 - ez, 0, 0, 1, MaguArt.swollen(t), t, 3);
                }
                int out = t - LET_GO - 1;
                if (out >= 0 && out < 8) {
                    this.fist(1.6 + out * 1.7, 2.2, out);
                }
                this.burst(-0.4, 1.2, 15.0, 8.0, out - 8, 11);
                this.pool(-0.4, 15.0, 4.5, out - 8, 160, 12);
                for (int k = 0; k < 4; k++) {
                    double a = Math.PI * 2.0 * k / 4.0 + 0.6;
                    this.pool(-0.4 + Math.cos(a) * 5.4, 15.0 + Math.sin(a) * 5.4, 2.4, out - 9, 120, 13 + k);
                }
            }
            case "meigo" -> this.meigo(this.rightArm(0.05), this.rightArm(0.5), this.rightArm(1.0), -0.3, 9.2, 1.0, t);
            case "ownmeigo" -> {
                double since = t < STRIKES ? -1.0 : t - STRIKES;
                double[] m = new double[6];
                com.hexhaki.piece.style.HandMoves.at(t < STRIKES - 1 ? "magu_meigo_wind" : "magu_meigo", t < STRIKES - 1 ? t : t - STRIKES + 1, m);
                double[] v = moved(m, com.hexhaki.piece.pika.LightArt.firstPersonFingertip(-0.02));
                double[] back = moved(m, com.hexhaki.piece.pika.LightArt.firstPersonFingertip(-0.95));
                if (since <= MeigoArt.HOLD + MeigoArt.COOL) {
                    double lit = since <= MeigoArt.HOLD ? 1.0 : Math.max(0.0, 1.0 - (since - MeigoArt.HOLD) / 4.0);
                    MeigoArt.arm(this.sink, back[0], back[1], back[2], (back[0] + v[0]) * 0.5, (back[1] + v[1]) * 0.5, (back[2] + v[2]) * 0.5, v[0], v[1], v[2], MeigoArt.grown(t, since), 0.72, 0.44 * MeigoArt.size(Math.min(since, 2.0)), MeigoArt.hot(since), lit, t, 8);
                }
                double[] world = {v[0], v[1] + ey, v[2]};
                this.meigo(MeigoArt.out(since) < 0.05 ? null : world, world, world, 0.0, -1.2, -1.0, t);
            }
            case "ryusei" -> {
                for (int k = 0; k < 6; k++) {
                    int age = t - 3 - 6 * k;
                    if (age >= 0 && age < 12) {
                        MaguArt.meteor(this.sink, -0.5 - ex, 2.45 + 2.6 * age - ey, 0.1 - ez, 0, 2.6, 0, 0.6, age, 5 + k, 2.6 * age);
                    }
                    double a = 2.4 * k;
                    double x = Math.cos(a) * 1.7 * Math.sqrt(k + 0.4);
                    double z = 14.0 + Math.sin(a) * 1.9 * Math.sqrt(k + 0.4);
                    double falls = t - RAINS - 4 - 2 * k;
                    if (falls >= 0 && falls < MaguMoves.METEOR_FALL) {
                        double left = 1.0 - falls / MaguMoves.METEOR_FALL;
                        double sx = 3.0 - k;
                        double sz = 1.5 * k - 3.0;
                        MaguArt.meteor(this.sink, x + sx * left - ex, 28.0 * left - ey, z + sz * left - ez, -sx / 12, -28.0 / 12, -sz / 12, 0.9, falls, 30 + k);
                    }
                    this.burst(x, 0.4, z, 2.8, falls - MaguMoves.METEOR_FALL, 40 + k);
                    this.pool(x, z, 1.6, falls - MaguMoves.METEOR_FALL, 60, 50 + k);
                }
            }
            case "hound" -> {
                int age = t - 3;
                double z = 2.6 + age * MaguMoves.HOUND_SPEED;
                if (age >= 0 && age <= MaguMoves.HOUND_LIFE) {
                    MaguArt.hound(this.sink, -ex, 1.9 - ey, z - ez, 0, 0, 1, MaguMoves.HOUND_SCALE, age, 11);
                }
                this.burst(0.0, 1.9, 2.6 + 24 * MaguMoves.HOUND_SPEED, 4.5, age - 25, 12);
                this.pool(0.0, 2.6 + 24 * MaguMoves.HOUND_SPEED, 3.0, age - 25, 100, 13);
            }
            case "erupt" -> {
                this.pool(0.0, 0.0, MaguMoves.ERUPT_RADIUS, t - 4, MaguMoves.ERUPT_LIFE, 12);
                double[][] at = {{4.0, 3.0}, {-3.0, 6.0}, {2.0, -6.0}, {-6.0, 0.0}, {6.0, -3.0}, {0.0, 4.0}, {-4.0, -5.0}, {5.0, 5.0}};
                for (int k = 0; k < at.length; k++) {
                    MaguArt.geyser(this.sink, at[k][0] - ex, -ey, at[k][1] - ez, MaguMoves.GEYSER_HEIGHT, t - 9 - 5 * k, 3 + k);
                }
            }
            default -> {
                if (t > 0 && t < 11) {
                    int count = Math.min(14, t + 1);
                    double[] points = new double[14 * 3];
                    for (int i = 0; i < count; i++) {
                        points[i * 3] = -ex;
                        points[i * 3 + 1] = -ey;
                        points[i * 3 + 2] = 18.0 / 11.0 * (t - i) - ez;
                    }
                    MaguArt.stream(this.sink, points, count, t, 6);
                }
                this.burst(0.0, 0.3, 18.0, 3.5, t - 11, 12);
                this.pool(0.0, 18.0, 2.2, t - 11, 80, 13);
            }
        }
    }
}
