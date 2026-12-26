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
import com.hexhaki.piece.pika.LightArt;
import com.hexhaki.piece.suna.DuneArt;
import com.hexhaki.piece.suna.Suna;

/** The Sand fruit's moves whole ({@link MoveScene}): {@code SandShots MOVE …}, MOVE one of spada, laspada, barjan, sables, pesado, girasole, death, flight, dodge. */
public final class SandShots extends MoveScene {
    private static final int HOLD = 22;

    public static void main(String[] args) throws Exception {
        run(args, SandShots::new);
    }

    @Override
    void set(String move, int t) {
        this.tick = t;
        switch (move) {
            case "spada", "laspada" -> {
                boolean big = move.equals("laspada");
                this.eye = new double[] {-8.6, 4.0, -4.6};
                this.at = new double[] {0.8, 1.8, 8.0};
                this.wide = 64.0;
                this.clip = t < HOLD ? "suna_gather" : big ? "suna_la_spada" : "suna_spada";
                this.tick = t < HOLD ? t : t - HOLD;
                thrown(this.somebody(0.0, 12.0, "marine_1", 180.0), 0.3, 1, t - HOLD - 13, 0.3, 0.3);
                thrown(this.somebody(-3.4, 15.0, "marine_2", 180.0), -0.3, 1, big ? t - HOLD - 15 : 0, 0.3, 0.3);
            }
            case "barjan" -> {
                this.eye = new double[] {-8.0, 5.0, -5.0};
                this.at = new double[] {0.0, 1.0, 3.0};
                this.wide = 62.0;
                this.clip = "suna_barjan";
                for (int k = 0; k < 4; k++) {
                    double a = Math.PI * (k + 0.5) / 4.0;
                    this.somebody(Math.cos(a) * 5.2, Math.sin(a) * 5.2, "marine_" + (k % 3 + 1), 180.0);
                }
            }
            case "sables" -> {
                this.eye = new double[] {-15.0, 6.0, -8.0};
                this.at = new double[] {1.0, 4.4, 12.0};
                this.wide = 64.0;
                this.clip = t < 14 ? "suna_sables" : "suna_throw";
                this.tick = t < 14 ? t : t - 14;
                People.Body b = this.somebody(0.0, 11.0, "marine_1", 180.0);
                int in = t - 14 - 22;
                if (in > 0) {
                    double u = Math.min(1.0, in / 38.0);
                    double r = Suna.stormRadius(t - 20) * (0.25 + 0.41 * u);
                    double a = in * 0.27;
                    b.x = Math.cos(a) * r;
                    b.z = 1.0 + 0.395 * (t - 20) + Math.sin(a) * r;
                    b.y = 0.48 + u * Suna.stormRadius(t - 20) * 1.46;
                }
            }
            case "pesado" -> {
                this.eye = new double[] {-9.6, 4.0, -4.0};
                this.at = new double[] {1.0, 2.6, 9.0};
                this.wide = 66.0;
                this.clip = t < 34 ? "suna_sables" : "suna_pesado";
                this.tick = t < 34 ? t : t - 34;
                thrown(this.somebody(0.0, 16.0, "marine_1", 180.0), 0, 1, t - 52, 1.03, 0.6);
                thrown(this.somebody(-4.0, 18.0, "marine_2", 180.0), -0.8, 0.6, t - 52, 1.0, 0.5);
                thrown(this.somebody(4.0, 15.0, "marine_3", 180.0), 1, 0.1, t - 52, 1.0, 0.5);
            }
            case "girasole" -> {
                this.eye = new double[] {-15.0, 10.0, -5.0};
                this.at = new double[] {0.5, 0.0, 12.0};
                this.wide = 62.0;
                this.clip = "suna_girasole";
                for (int k = 0; k < 4; k++) {
                    double a = k * 1.7 + 0.4;
                    double u = Math.min(1.0, Math.max(0.0, (t - 12) / 80.0));
                    double r = 9.0 * (1.0 - u * u);
                    People.Body b = this.somebody(Math.cos(a + u) * r, 14.0 + Math.sin(a + u) * r, "marine_" + (k % 3 + 1), 180.0 + k * 40);
                    b.y = -1.0 * u;
                }
            }
            case "death" -> {
                this.eye = new double[] {-20.0, 13.0, -22.0};
                this.at = new double[] {2.0, 0.5, 6.0};
                this.wide = 70.0;
                this.clip = "suna_ground_death";
                thrown(this.somebody(3.0, 18.0, "marine_1", 180.0), 0, 1, t - 80, 0.2, 0.3);
                thrown(this.somebody(-9.0, 14.0, "marine_2", 160.0), 0, 1, t - 80, 0.2, 0.3);
                thrown(this.somebody(12.0, 3.0, "marine_3", 100.0), 1, 0, t - 80, 0.2, 0.3);
            }
            case "air" -> {
                this.eye = new double[] {-9.0, 9.0, -9.0};
                this.at = new double[] {1.0, 7.0, 8.0};
                this.wide = 66.0;
                this.me = new double[] {0.0, 5.0, 0.0};
                this.clip = t < HOLD ? "suna_gather" : "suna_spada";
                this.tick = t < HOLD ? t : t - HOLD;
            }
            case "loose" -> {
                this.eye = new double[] {-15.0, 6.0, -8.0};
                this.at = new double[] {1.0, 5.4, 14.0};
                this.wide = 64.0;
                this.clip = null;
                People.Body b = this.somebody(1.5, 16.0, "marine_1", 180.0);
                b.y = 5.0;
                thrown(b, 0.5, 1, t - 10, 0.6, 1.0);
            }
            case "erupt" -> {
                this.eye = new double[] {-15.0, 10.0, -5.0};
                this.at = new double[] {0.5, 3.0, 12.0};
                this.wide = 62.0;
                this.clip = null;
                for (int k = 0; k < 4; k++) {
                    double a = k * 1.7 + 0.4;
                    thrown(this.somebody(Math.cos(a) * 2.5, 14.0 + Math.sin(a) * 2.5, "marine_" + (k % 3 + 1), 180.0 + k * 40), Math.cos(a), Math.sin(a), t - 10, 0.3, 1.25);
                }
            }
            case "own", "ownpalm" -> {
                // one's own arm in the first person, as client/HandPass draws it (the view's own axes: ahead is -z)
                this.eye = new double[] {0.0, 1.62, 0.0};
                this.at = new double[] {0.0, 1.62, -8.0};
                this.wide = 70.0;
                this.me = new double[] {0.0, 0.0, 30.0};
                this.clip = null;
            }
            case "flight" -> {
                this.eye = new double[] {-5.0, 4.2, 4.0};
                this.at = new double[] {0.0, 2.6, -1.0};
                this.wide = 58.0;
                this.me = new double[] {0.0, 2.4, 0.0};
                this.clip = "suna_flight";
            }
            default -> {
                this.eye = new double[] {-3.4, 2.2, 3.4};
                this.at = new double[] {0.0, 1.15, 0.0};
                this.wide = 50.0;
                this.clip = "suna_reform";
            }
        }
    }

    private double[] rightArm(double along) {
        return this.user.parts[2].at(-0.5 / 16, (-1.0 + 10.5 * along) / 16, 0.0);
    }

    private void arm(double power, double ready, double time) {
        double[] a = this.rightArm(0.08);
        double[] b = this.rightArm(1.0);
        DuneArt.arm(this.sink, a[0] - this.eye[0], a[1] - this.eye[1], a[2] - this.eye[2], b[0] - this.eye[0], b[1] - this.eye[1], b[2] - this.eye[2], power, ready, 1.0, time, 3);
    }

    @Override
    void effects(String move, int t, People.Canvas to) {
        double ex = this.eye[0];
        double ey = this.eye[1];
        double ez = this.eye[2];
        DuneArt.Ground flat = (x, z) -> -ey;
        switch (move) {
            case "spada", "laspada" -> {
                boolean big = move.equals("laspada");
                double age = t - HOLD - Suna.STRIKE[0] - (big ? 1 : 0);
                if (age < 0) {
                    this.arm(Math.min(1.0, 0.25 + t / 8.0), Math.min(1.0, Math.max(0.0, (t - 4.0) / 10.0)), t);
                    return;
                }
                for (double a : big ? Suna.FAN_ANGLES : new double[] {0}) {
                    double dx = -Math.sin(a);
                    double dz = Math.cos(a);
                    double r = Suna.blade(age) + DuneArt.lead(age);
                    DuneArt.blade(this.sink, dx * r - ex, -ey, dz * r - ez, dx, 0, dz, 1.0, false, age, 24, t, 5);
                }
            }
            case "barjan" -> {
                double age = t - Suna.STRIKE[1];
                if (age < 0) {
                    this.arm(Math.min(1.0, 0.3 + t / 5.0), 0.0, t);
                } else {
                    DuneArt.sweep(this.sink, -ex, 1.1 - ey, -ez, 0, 1, 6.5, age, 15, t, 5);
                }
            }
            case "sables", "pesado" -> {
                boolean big = move.equals("pesado");
                int let = big ? 34 : 14;
                double age = t - let - Suna.STRIKE[2] - (big ? 1 : 0);
                if (age < 0) {
                    double[] b = this.rightArm(1.05);
                    DuneArt.palm(this.sink, b[0] - ex, b[1] - ey, b[2] - ez, t < let ? t : big ? Suna.CHARGE : 9, 1.0, t, 5);
                } else if (!big) {
                    double r = Suna.stormRadius(age);
                    DuneArt.vortex(this.sink, -ex, -ey, 1.0 + 0.395 * age - ez, r, r * 2.46, Math.max(0.0, (age - 80) / 8.0), t, 5);
                } else {
                    double z = 1.0 + 1.28 * age;
                    if (z < 15.4) {
                        DuneArt.orb(this.sink, -0.3 - ex, 1.4 - ey, z - ez, 1.13, 0, 0, 1, z - 1.0, t, 5);
                    } else {
                        DuneArt.burst(this.sink, -ex, 1.4 - ey, 15.6 - ez, 8.5, 0.15, 1.0, 0, t - 52, 7);
                    }
                }
            }
            case "girasole" -> DuneArt.pit(this.sink, flat, -ex, 14 - ez, 12, t - Suna.STRIKE[3], Suna.PIT_LIFE, t, 5);
            case "death" -> {
                double front = Suna.front(t);
                double[] hand = this.rightArm(1.0);
                if (t >= 4 && t < 80) {
                    DuneArt.pour(this.sink, hand[0] - ex, hand[1] - ey, hand[2] - ez, -ey, Math.min(1.0, (t - 4) / 6.0), t, 5);
                }
                if (t >= 13 && t < 84) {
                    DuneArt.cracks(this.sink, flat, -ex, -ez, Suna.secco(t), front, 1.0, 5);
                }
                if (t > 20 && t < 84) {
                    DuneArt.wave(this.sink, flat, -ex, -ez, front, 2.6, Math.max(0.0, (t - 72) / 12.0), t, 5);
                }
                if (t >= 78) {
                    DuneArt.collapse(this.sink, flat, -ex, -ez, 35, t - 78, 9);
                }
            }
            case "air" -> {
                double age = t - HOLD - Suna.STRIKE[0];
                if (age < 0) {
                    this.arm(Math.min(1.0, 0.25 + t / 8.0), Math.min(1.0, Math.max(0.0, (t - 4.0) / 10.0)), t);
                } else {
                    double r = Suna.blade(age) + DuneArt.lead(age);
                    DuneArt.blade(this.sink, -ex, 6.2 + 0.25 * r - ey, 0.8 + 0.968 * r - ez, 0, 0.25, 0.968, 1.0, true, age, 24, t, 5);
                    if (age > 20) {
                        DuneArt.burst(this.sink, -ex, 6.2 + 0.25 * 30 - ey, 0.8 + 0.968 * 30 - ez, 3.4, 0, 0.4, 0, age - 20, 8);
                    }
                }
            }
            case "loose" -> {
                double z = 14.5;
                double r = Suna.stormRadius(40);
                if (t < 18) {
                    DuneArt.vortex(this.sink, -ex, -ey, z - ez, r, r * 2.46, Math.max(0, (t - 10) / 8.0), 40 + t, 5);
                }
                if (t >= 10) {
                    DuneArt.burst(this.sink, -ex, r * 0.8 - ey, z - ez, r + 2.4, 0.5, 1, 0, t - 10, 9);
                }
            }
            case "erupt" -> {
                if (t < 18) {
                    DuneArt.pit(this.sink, flat, -ex, 14 - ez, 12, 50 + t, 68, 50 + t, 5);
                }
                if (t >= 10) {
                    DuneArt.burst(this.sink, -ex, 0.4 - ey, 14 - ez, 9, 1, 0.8, 0, t - 10, 9);
                }
            }
            case "own" -> {
                double[] fist = LightArt.firstPersonFingertip(-0.05);
                double[] back = LightArt.firstPersonFingertip(-0.95);
                DuneArt.arm(this.sink, back[0], back[1], back[2], fist[0], fist[1], fist[2], Math.min(1.0, 0.25 + t / 8.0), Math.min(1.0, Math.max(0.0, (t - 5.6) / 8.4)), 0.45, t, 7);
            }
            case "ownpalm" -> {
                double[] fist = LightArt.firstPersonFingertip(-0.05);
                DuneArt.palm(this.sink, fist[0], fist[1] + 0.05, fist[2], t, 0.45, t, 7);
            }
            case "flight" -> DuneArt.tail(this.sink, -ex, 2.4 + 0.75 - ey, -ez, 0, 0, t < 20 ? 0.0 : 0.6, t, 5);
            default -> DuneArt.scatter(this.sink, -ex, 1.12 - ey, -ez, 0, -1, t, t, 5);
        }
    }

    @Override
    int ground(String move, int t, int x, int z) {
        boolean even = (x + z & 1) == 0;
        if (move.equals("death")) {
            double d = Math.hypot(x, z);
            if (d <= Suna.front(t)) {
                return even ? 0xDBCF9C : 0xD6C996;
            }
            if (d <= Suna.secco(t)) {
                return even ? 0x7A5638 : 0x745133;
            }
        }
        return super.ground(move, t, x, z);
    }
}
