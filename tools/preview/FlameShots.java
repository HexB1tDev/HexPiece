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
import com.hexhaki.piece.mera.MeraArt;
import com.hexhaki.piece.server.MeraMoves;

/** The Flame fruit's moves whole ({@link MoveScene}): {@code FlameShots MOVE …}, MOVE one of fist, flies, ace, lances, sun, body, charge. */
public final class FlameShots extends MoveScene {
    /** The fist lands, the Sun is let go and lands. */
    private static final int FIST_LANDS = MeraMoves.FIST_CHARGE + 7;
    private static final int SUN_GOES = 70;
    private static final double[][] FOES = {{0.6, 11.0}, {-3.2, 13.0}, {3.6, 14.5}};

    public static void main(String[] args) throws Exception {
        run(args, FlameShots::new);
    }

    /** Where the Sun's middle is over the raised hand. */
    private static double[] sunAt() {
        return MeraMoves.sunPoint(0.0, 0.0, 0.0, 0.0);
    }

    /** How long the Sun flies: from over the hand to the ground 26 blocks ahead. */
    private static double[] sunFlight(double t) {
        double[] from = sunAt();
        double dx = 0.4 - from[0];
        double dy = 1.0 - from[1];
        double dz = 26.0;
        double far = Math.sqrt(dx * dx + dy * dy + dz * dz);
        double u = t * MeraMoves.SUN_SPEED / far;
        return new double[] {from[0] + dx * u, from[1] + dy * u, from[2] + dz * u, dx / far, dy / far, dz / far, far / MeraMoves.SUN_SPEED};
    }

    private static int sunLands() {
        double radius = MeraMoves.sunRadius(SUN_GOES);
        double[] f = sunFlight(0);
        return SUN_GOES + (int) Math.floor((f[6] * MeraMoves.SUN_SPEED - radius * 1.4) / MeraMoves.SUN_SPEED);
    }

    @Override
    void set(String move, int t) {
        this.tick = t;
        switch (move) {
            case "fist" -> {
                this.eye = new double[] {-7.6, 3.0, -3.0};
                this.at = new double[] {0.6, 1.8, 7.0};
                this.wide = 62.0;
                this.clip = t < MeraMoves.FIST_CHARGE ? "mera_fist_charge" : "mera_fist";
                this.tick = t < MeraMoves.FIST_CHARGE ? t : t - MeraMoves.FIST_CHARGE;
                thrown(this.somebody(-0.3, 15.0, "marine_1", 180.0), 0, 1, t - FIST_LANDS, 1.6, 0.5);
                thrown(this.somebody(-3.0, 16.0, "marine_3", 180.0), -0.8, 0.6, t - FIST_LANDS, 1.0, 0.6);
            }
            case "charge" -> {
                this.eye = new double[] {-2.9, 2.0, 2.6};
                this.at = new double[] {-0.3, 1.3, 0.6};
                this.wide = 46.0;
                this.clip = "mera_fist_charge";
            }
            case "flies" -> {
                this.eye = new double[] {-8.6, 4.0, -4.6};
                this.at = new double[] {0.8, 1.6, 7.0};
                this.wide = 64.0;
                this.clip = "mera_fireflies";
                for (int k = 0; k < FOES.length; k++) {
                    thrown(this.somebody(FOES[k][0], FOES[k][1], "marine_" + (k + 1), 180.0), 0.1, 1, t - MeraMoves.FLY_LIT - 14, 0.3, 0.3);
                }
            }
            case "ace" -> {
                this.eye = new double[] {-9.0, 3.6, 1.0};
                this.at = new double[] {0.6, 1.4, 8.0};
                this.wide = 62.0;
                this.me = t < 1 ? new double[] {0.0, 0.0, 0.0} : new double[] {0.6, 0.0, 15.0};
                this.clip = t < 1 ? null : "mera_ace";
                this.tick = t - 1;
                thrown(this.somebody(-1.2, 1.6, "marine_1", 0.0), -0.5, 0.8, t - 1, 0.6, 0.45);
            }
            case "lances" -> {
                this.eye = new double[] {-7.6, 3.0, -2.4};
                this.at = new double[] {0.6, 1.5, 6.4};
                this.wide = 60.0;
                this.clip = "mera_lances";
                thrown(this.somebody(-0.1, 11.0, "marine_2", 180.0), 0, 1, t - 50, 0.5, 0.7);
            }
            case "sun" -> {
                double back = Math.max(0.0, Math.min(1.0, (t - SUN_GOES) / 12.0));
                this.eye = new double[] {-15.0 - 7.0 * back, 5.0 + 3.0 * back, -10.0 - 8.0 * back};
                this.at = new double[] {1.6, 5.4 + 5.0 * back, 10.0 + 6.0 * back};
                this.wide = 70.0;
                this.clip = t < SUN_GOES ? "mera_sun" : "mera_sun_throw";
                this.tick = t < SUN_GOES ? t : t - SUN_GOES;
                int lands = sunLands();
                thrown(this.somebody(0.0, 24.0, "marine_1", 180.0), 0.1, 1, t - lands, 2.2, 1.1);
                thrown(this.somebody(-5.0, 22.0, "marine_2", 180.0), -1, 0.2, t - lands, 1.8, 0.9);
                thrown(this.somebody(5.0, 27.0, "marine_3", 180.0), 1, 0.4, t - lands, 1.8, 0.9);
            }
            case "own" -> {
                // one's own arm in the first person, as client/HandPass draws it (the view's own axes: ahead is -z)
                this.eye = new double[] {0.0, 1.62, 0.0};
                this.at = new double[] {0.0, 1.62, -8.0};
                this.wide = 70.0;
                this.me = new double[] {0.0, 0.0, 30.0};
                this.clip = null;
            }
            default -> {
                this.eye = new double[] {-2.6, 2.0, 3.4};
                this.at = new double[] {0.0, 1.15, 0.0};
                this.wide = 50.0;
                this.clip = null;
            }
        }
    }

    private void burst(double x, double y, double z, double radius, double age, int s) {
        MeraArt.burst(this.sink, x - this.eye[0], y - this.eye[1], z - this.eye[2], radius, age, s);
    }

    private void field(double x, double z, double radius, double age, double life, double time, int s) {
        MeraArt.field(this.sink, x - this.eye[0], -this.eye[1], z - this.eye[2], radius, age, life, time, s);
    }

    /** A point of the posed right arm: 0 the shoulder, 1 the fist. */
    private double[] rightArm(double along) {
        return this.user.parts[2].at(-0.5 / 16, (-1.0 + 10.5 * along) / 16, 0.0);
    }

    @Override
    void effects(String move, int t, People.Canvas to) {
        double ex = this.eye[0];
        double ey = this.eye[1];
        double ez = this.eye[2];
        switch (move) {
            case "fist", "charge" -> {
                if (t < MeraMoves.FIST_CHARGE) {
                    double ready = Math.max(0.0, Math.min(1.0, (t - MeraMoves.FIST_CHARGE * 0.66) / (MeraMoves.FIST_CHARGE * 0.34)));
                    double[] a = this.rightArm(0.08);
                    double[] b = this.rightArm(1.0);
                    MeraArt.arm(this.sink, a[0] - ex, a[1] - ey, a[2] - ez, b[0] - ex, b[1] - ey, b[2] - ez, Math.min(1.0, 0.25 + t / 10.0), ready, t, 3);
                }
                int out = t - MeraMoves.FIST_CHARGE;
                double z = 1.6 + out * MeraMoves.FIST_SPEED;
                if (out >= 0 && z < 14.6) {
                    MeraArt.fist(this.sink, -0.3 - ex, 1.37 - ey, z - ez, 0, 0, 1, MeraMoves.FIST_SIZE, out * MeraMoves.FIST_SPEED, t, 9);
                }
                this.burst(-0.3, 1.0, 15.0, MeraMoves.FIST_BLAST, t - FIST_LANDS, 11);
                this.field(-0.3, 15.0, 2.2, t - FIST_LANDS, 80, t, 12);
            }
            case "own" -> {
                double[] fist = com.hexhaki.piece.pika.LightArt.firstPersonFingertip(-0.05);
                double[] back = com.hexhaki.piece.pika.LightArt.firstPersonFingertip(-0.95);
                double ready = Math.max(0.0, Math.min(1.0, (t - MeraMoves.FIST_CHARGE * 0.66) / (MeraMoves.FIST_CHARGE * 0.34)));
                if (t < MeraMoves.FIST_CHARGE) {
                    MeraArt.arm(this.sink, back[0], back[1], back[2], fist[0], fist[1], fist[2], Math.min(1.0, 0.25 + t / 10.0), ready, 0.42, t, 3);
                }
                double gone = (t - MeraMoves.FIST_CHARGE) * MeraMoves.FIST_SPEED;
                if (gone >= 0.0 && gone < 20.0) {
                    MeraArt.fist(this.sink, 0.3, -0.25, -1.6 - gone, 0, 0, -1, MeraMoves.FIST_SIZE, gone, t, 9);
                }
            }
            case "flies" -> {
                java.util.Random random = new java.util.Random(4);
                for (int i = 0; i < MeraMoves.FLIES; i++) {
                    double a = Math.toRadians(70.0) * (random.nextDouble() * 2.0 - 1.0);
                    double b = Math.toRadians(31.5) * (random.nextDouble() * 2.0 - 0.6);
                    double speed = 0.55 + 0.55 * random.nextDouble();
                    double vx = Math.sin(a) * speed;
                    double vy = Math.sin(b) * Math.cos(a) * speed;
                    double vz = Math.cos(a) * Math.cos(b) * speed;
                    double age = t - 3;
                    if (age < 0) {
                        continue;
                    }
                    double[] p = MeraMoves.flyAt(-0.3, 1.4, 1.0, vx, vy, vz, Math.min(age, MeraMoves.FLY_LIT));
                    double[] q = MeraMoves.flyAt(-0.3, 1.4, 1.0, vx, vy, vz, Math.min(age, MeraMoves.FLY_LIT) - 1.0);
                    double[] v = {p[0] - q[0], p[1] - q[1], p[2] - q[2]};
                    double home = age - MeraMoves.FLY_LIT;
                    double[] foe = FOES[i % FOES.length];
                    boolean struck = false;
                    double hit = 0.0;
                    for (int k = 0; k < home && !struck; k++) {
                        double dx = foe[0] - p[0];
                        double dy = 0.95 - p[1];
                        double dz = foe[1] - p[2];
                        double d = Math.sqrt(dx * dx + dy * dy + dz * dz);
                        double go = MeraMoves.homeSpeed(k);
                        struck = d <= Math.max(0.8, go);
                        hit = k;
                        v = new double[] {dx / d * go, dy / d * go, dz / d * go};
                        for (int c = 0; c < 3 && !struck; c++) {
                            p[c] += v[c];
                        }
                    }
                    if (struck) {
                        this.burst(foe[0], 0.95, foe[1], 0.7, home - hit, 30 + i);
                    } else {
                        MeraArt.firefly(this.sink, p[0] - ex, p[1] - ey, p[2] - ez, v[0], v[1], v[2], Math.max(0.0, Math.min(1.0, home / 4.0 + 0.5)), t, i + 1);
                    }
                }
            }
            case "ace" -> {
                double age = t - 1;
                if (age >= 0) {
                    MeraArt.vanish(this.sink, -ex, -ey, -ez, age, 4);
                    MeraArt.streak(this.sink, -ex, 1.1 - ey, -ez, 0.6 - ex, 1.1 - ey, 15.0 - ez, age, 5);
                    MeraArt.appear(this.sink, 0.6 - ex, -ey, 15.0 - ez, age, t, 6);
                    this.burst(0.0, 1.0, 0.0, 2.5, age, 7);
                }
            }
            case "lances" -> {
                for (int k = 0; k < 2; k++) {
                    double age = t - 3 - 2 * k;
                    double x = k == 0 ? -0.3 : 0.3;
                    double z = 1.0 + age * MeraMoves.LANCE_SPEED;
                    if (age >= 0 && z < 10.6) {
                        MeraArt.lance(this.sink, x - ex, 1.35 - ey, z - ez, 0, 0, 1, Math.min(MeraMoves.LANCE_LENGTH, 0.7 + age * MeraMoves.LANCE_SPEED), true, 0.0, t, 5 + k);
                    } else if (age >= 0 && t < 50) {
                        double heat = Math.min(1.0, (t - 7) / 43.0);
                        MeraArt.lance(this.sink, x * 0.5 - 0.1 - ex, 1.25 - 0.25 * k - ey, 11.6 - ez, 0.1 * (k * 2 - 1), 0.02, 0.99, 1.5, false, heat * heat, t, 5 + k);
                    }
                }
                this.burst(-0.1, 0.95, 11.0, 2.5, t - 50, 8);
            }
            case "sun" -> {
                double radius = MeraMoves.sunRadius(Math.min(t, SUN_GOES));
                int lands = sunLands();
                if (t < SUN_GOES) {
                    double[] p = sunAt();
                    MeraArt.sun(this.sink, p[0] - ex, p[1] - ey, p[2] - ez, radius, t, 8);
                    double[] a = this.rightArm(0.08);
                    double[] b = this.rightArm(1.0);
                    MeraArt.gather(this.sink, p[0] - ex, p[1] - ey, p[2] - ez, radius, b[0] - ex, b[1] - ey, b[2] - ez, t, 8);
                    MeraArt.arm(this.sink, a[0] - ex, a[1] - ey, a[2] - ez, b[0] - ex, b[1] - ey, b[2] - ez, 0.6 * Math.min(1.0, 0.25 + t / 10.0), 0.0, t, 3);
                } else if (t < lands) {
                    double[] f = sunFlight(t - SUN_GOES);
                    MeraArt.sun(this.sink, f[0] - ex, f[1] - ey, f[2] - ez, radius, t, 8);
                }
                double c = SUN_GOES / (double) MeraMoves.SUN_FULL;
                double[] f = sunFlight(lands - SUN_GOES);
                MeraArt.nova(this.sink, f[0] - ex, f[1] - ey, f[2] - ez, 5.0 + 11.0 * c, t - lands, 9);
                this.field(f[0], f[2], (5.0 + 11.0 * c) * 0.7, t - lands, 216, t, 12);
            }
            default -> MeraArt.hole(this.sink, -0.02 - ex, 1.2 - ey, 0.16 - ez, 0, 0, 1, 0.32, t, t, 6);
        }
    }
}
