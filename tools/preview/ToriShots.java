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

import com.hexhaki.piece.dragon.FireMesh;
import com.hexhaki.piece.phoenix.PhoenixArt;
import com.hexhaki.piece.phoenix.PhoenixRig;
import com.hexhaki.piece.phoenix.PhoenixRules;

/**
 * The Phoenix fruit's moves whole ({@link MoveScene}), the bird drawn from its own model as client/phoenix/PhoenixRenderer poses it: {@code
 * ToriShots MOVE …}, MOVE one of bullets (scattered, bent to their marks), flames (the vortex, carrying somebody), chain (set off), rush, twister
 * (gathering, risen, bursting), sun (gathering in the beak, thrown, bursting, the phoenix rising out of it), pool (the fire left on a slope),
 * ownflames, ownchain (the user's own view), regen.
 */
public final class ToriShots extends MoveScene {
    public static void main(String[] args) throws Exception {
        run(args, ToriShots::new);
    }

    /** The bird: where its feet are, its clip and how far into it, whether it is drawn. */
    private boolean bird;
    private double[] feet = {0.0, 0.0, 0.0};
    private String action;
    private double acted;
    private double weight = 1.0;
    private double seconds;
    private double[][] matrices;

    private void look(double ex, double ey, double ez, double ax, double ay, double az, double wide) {
        this.eye = new double[] {ex, ey, ez};
        this.at = new double[] {ax, ay, az};
        this.wide = wide;
    }

    private static double clamp(double v) {
        return Math.max(0.0, Math.min(1.0, v));
    }

    private static final int CHAIN = 20;
    private static final int RISE = PhoenixRules.TWISTER_CHARGE;
    private static final int ENDS = RISE + 46;
    private static final int THROWN = 58;
    private static final double[] SUN_AT = {0.0, 1.2, 25.0};

    @Override
    void set(String move, int t) {
        this.clip = null;
        this.tick = t;
        this.seconds = t / 20.0;
        switch (move) {
            case "bullets" -> {
                this.look(-6.5, 3.4, -3.4, 0.6, 1.3, 6.5, 60.0);
                this.clip = "phoenix_bullets";
                this.somebody(-2.5, 11.0, "marine_1", 180.0);
                this.somebody(3.0, 12.5, "marine_2", 180.0);
            }
            case "flames", "chain" -> {
                this.look(-10.5, 4.4, -2.0, 0.4, 1.4, 7.6, 62.0);
                if (move.equals("chain") && t >= CHAIN) {
                    this.clip = "phoenix_burst";
                    this.tick = t - CHAIN;
                } else {
                    this.clip = "phoenix_blue_flames";
                }
                this.carried(move, t, 5.0, 0.4, "marine_1");
                this.carried(move, t, 9.0, 2.6, "marine_2");
            }
            case "ownflames", "ownchain" -> {
                this.look(0.0, 1.62, 0.0, 0.0, 1.5, 5.0, 70.0);
                this.gone = true;
                this.carried(move.equals("ownchain") ? "chain" : "flames", t, 5.0, 0.4, "marine_1");
                this.carried(move.equals("ownchain") ? "chain" : "flames", t, 9.0, 2.6, "marine_2");
            }
            case "rush" -> {
                this.bird();
                double went = 14.0 * PhoenixRules.rushAt(t);
                this.feet = new double[] {0.0, 2.0, went};
                this.act(PhoenixRig.BEAT, Math.min(0.95, 0.5 + t / 20.0), 1.0 - clamp((t - 9) / 4.0));
                this.look(-9.0, 5.0, -3.0 + went * 0.5, 0.0, 3.2, 1.0 + went * 0.75, 60.0);
                People.Body b = this.somebody(0.2, 9.0, "marine_1", 180.0);
                thrown(b, 0.2, 0.98, t - 5, 0.5, 0.35);
            }
            case "twister" -> {
                this.bird();
                double z = PhoenixRules.TWISTER_DRIFT * Math.max(0, Math.min(t, ENDS) - RISE);
                this.feet = new double[] {0.0, 1.0, z};
                this.act(PhoenixRig.BEAT, this.seconds % 1.4, t > ENDS ? 1.0 - clamp((t - ENDS) / 4.0) : 1.0);
                this.look(-13.0, 7.5, -10.0 + z * 0.6, 0.0, 4.0, z * 0.8, 66.0);
                for (int k = 0; k < 3; k++) {
                    double turn = 1.0 + k * 2.1;
                    double out = 7.4 - 0.05 * Math.min(t, RISE);
                    People.Body b = this.somebody(Math.cos(turn) * out, Math.sin(turn) * out, "marine_" + (1 + k % 2), 0.0);
                    int up = t - RISE - 6 - 3 * k;
                    if (up > 0) {
                        double a = turn + Math.min(up, ENDS - RISE - 6 - 3 * k) * 0.3;
                        double h = Math.min(7.5, Math.min(up, ENDS - RISE - 6 - 3 * k) * 0.24);
                        double r = PhoenixRules.twisterRadius(h) * 0.8;
                        b.x = Math.cos(a) * r;
                        b.z = z + Math.sin(a) * r;
                        b.y = 1.0 + h;
                        b.yaw = Math.toDegrees(a);
                        if (t > ENDS) {
                            double since = t - ENDS;
                            b.x += Math.cos(a) * since * 0.8;
                            b.z += Math.sin(a) * since * 0.8;
                            b.y = Math.max(0.0, b.y + 0.45 * since - 0.04 * since * since);
                        }
                    }
                }
            }
            case "sun" -> {
                this.bird();
                this.feet = new double[] {0.0, 2.0, 0.0};
                double held = Math.min(t, THROWN);
                this.act(PhoenixRig.BEAK, t < THROWN ? Math.min(0.7, t / 20.0) : Math.min(1.4, 0.7 + (t - THROWN) / 20.0),
                    1.0 - clamp((t - THROWN - 14) / 4.0));
                double boom = clamp((t - THROWN - 4.0) / 10.0);
                double s = boom * boom * (3.0 - 2.0 * boom);
                this.look(-11.0 - 9.0 * s, 5.0 + 3.0 * s, -2.0 + 10.0 * s, 0.4, 3.4 + 2.6 * s, 3.5 + 20.0 * s, 58.0);
                People.Body b = this.somebody(1.6, 24.0, "marine_1", 180.0);
                thrown(b, 0.8, 0.6, t - THROWN - 14, 1.0, 0.7);
                People.Body c = this.somebody(-2.6, 26.0, "marine_2", 180.0);
                thrown(c, -0.8, 0.6, t - THROWN - 14, 1.0, 0.7);
            }
            case "pool" -> this.look(-5.0, 4.0, -1.0, 0.0, 0.6, 5.0, 52.0);
            default -> this.look(-3.4, 2.2, 3.6, 0.0, 1.1, 0.0, 46.0);
        }
    }

    private void bird() {
        this.gone = true;
        this.bird = true;
    }

    private void act(String action, double at, double weight) {
        this.action = action;
        this.acted = at;
        this.weight = weight;
    }

    /** Somebody at ({@code side}, {@code z}) taken along by the vortex, let go at its end or blown out of it. */
    private void carried(String move, int t, double z, double turn, String look) {
        People.Body b = this.somebody(z == 5.0 ? 0.3 : -0.4, z, look, 180.0);
        double met = PhoenixRules.FLAMES_AT + 3.0;
        double until = move.equals("chain") ? CHAIN + 1 : 200.0;
        double since = Math.min(t, until) - met;
        if (since <= 0.0) {
            return;
        }
        double along = Math.min(PhoenixRules.FLAMES_REACH, z - 1.1 + since * PhoenixRules.FLAMES_DRAG);
        double a = turn + since * PhoenixRules.FLAMES_SPIN;
        double r = PhoenixRules.flamesRadius(along) * 0.5;
        b.x = Math.cos(a) * r;
        b.y = Math.max(0.0, 1.27 + Math.sin(a) * r - 0.9);
        b.z = 1.1 + along;
        b.yaw = 180.0 + Math.toDegrees(a) * 0.3;
        if (t > until) {
            double off = t - until;
            b.x += (b.x < 0 ? -0.4 : 0.4) * off;
            b.z += 0.7 * off;
            b.y = Math.max(0.0, b.y + 0.42 * off - 0.04 * off * off);
        }
    }

    @Override
    void effects(String move, int t, People.Canvas to) {
        double ex = this.eye[0];
        double ey = this.eye[1];
        double ez = this.eye[2];
        FireMesh.quality = 1.0;
        if (this.bird) {
            this.bird(t);
        }
        switch (move) {
            case "bullets" -> this.bullets(t);
            case "flames", "chain", "ownflames", "ownchain" -> {
                double age = t - PhoenixRules.FLAMES_AT;
                boolean lit = (move.equals("chain") || move.equals("ownchain")) && t >= CHAIN;
                if (age >= 0.0 && !lit) {
                    PhoenixArt.vortex(this.sink, -ex, 1.27 - ey, 1.1 - ez, 0, 0, 1, 1, 0, 0, 0, 1, 0,
                        PhoenixRules.flamesLength(age, PhoenixRules.FLAMES_REACH), age, 7);
                }
                if (lit) {
                    PhoenixArt.chain(this.sink, -ex, 1.27 - ey, 1.1 - ez, 0, 0, 1, PhoenixRules.FLAMES_REACH, t - CHAIN, 21);
                }
            }
            case "rush" -> {
                double[] chest = this.point("torso", PhoenixRig.CHEST);
                PhoenixArt.rush(this.sink, chest[0], chest[1], chest[2], 0, 0, 1, PhoenixRules.FULL_SCALE * 1.8, t, 13);
                if (t >= 5) {
                    PhoenixArt.burst(this.sink, 0.2 - ex, 1.2 - ey, 9.0 - ez, 0, 0, 1, 0.8, t - 5, 12);
                }
            }
            case "twister" -> {
                double[] f = {this.feet[0] - ex, this.feet[1] - 0.4 - ey, this.feet[2] - ez};
                if (t < RISE) {
                    PhoenixArt.gathering(this.sink, f[0], f[1], f[2], t, 15);
                } else {
                    double over = t >= ENDS ? t - ENDS : -1.0;
                    if (over <= PhoenixRules.TWISTER_FALL_TICKS) {
                        PhoenixArt.twister(this.sink, f[0], f[1], f[2], t - RISE, over, 14);
                    }
                    if (over >= 0.0) {
                        PhoenixArt.scatter(this.sink, f[0], f[1], f[2], 1.0, over, 22);
                    }
                }
            }
            case "sun" -> {
                double charge = PhoenixRules.sunCharge(Math.min(t, THROWN));
                double ball = PhoenixRules.sunBall(charge) * clamp(Math.min(t, THROWN) / 4.0);
                double[] beak = this.point("head", PhoenixRig.BEAK_TIP);
                double z = beak[2] + PhoenixRules.sunAhead(ball);
                double age = t - THROWN;
                double go = (SUN_AT[2] - ez - z) / PhoenixRules.SUN_SPEED;
                if (age < 0.0) {
                    PhoenixArt.sunBall(this.sink, beak[0], beak[1], z, ball, t, 9);
                } else if (age < go) {
                    double u = age / go;
                    PhoenixArt.sunFlight(this.sink, beak[0], beak[1] + (SUN_AT[1] - ey - beak[1]) * u, z + age * PhoenixRules.SUN_SPEED, 0, -0.05,
                        PhoenixRules.SUN_SPEED, ball, age, 9);
                } else {
                    double radius = PhoenixRules.sunBlast(charge);
                    PhoenixArt.boom(this.sink, SUN_AT[0] - ex, SUN_AT[1] - ey, SUN_AT[2] - ez, radius, age - go, 3);
                    PhoenixArt.pool(this.sink, SUN_AT[0] - ex, -ey, SUN_AT[2] - ez, PhoenixRules.poolRadius(radius), age - go, 4, null);
                }
            }
            case "pool" -> PhoenixArt.pool(this.sink, -ex, -ey, 5.0 - ez, 4.0, t, 4, null);
            default -> PhoenixArt.regen(this.sink, -ex, -ey, -ez, 1.8, t, PhoenixRules.REGEN_BURN, 5);
        }
    }

    /** The volley as the server flies it. */
    private void bullets(int t) {
        double[][] marks = {{-2.5, 0.95, 11.0}, {3.0, 0.95, 12.5}};
        double[] off = new double[3];
        for (int k = 0; k < PhoenixRules.BULLETS; k++) {
            double age = t - PhoenixRules.BULLETS_AT - k;
            if (age < 0.0) {
                continue;
            }
            PhoenixRules.bullet(1234, k, off);
            double yaw = Math.toRadians(off[0]);
            double pitch = Math.toRadians(off[1]);
            double speed = PhoenixRules.BULLET_SPEED * off[2];
            double[] v = {-Math.sin(yaw) * Math.cos(pitch) * speed, -Math.sin(pitch) * speed, Math.cos(yaw) * Math.cos(pitch) * speed};
            double[] at = {-0.3, 1.3, 0.85};
            double[] mark = marks[k % 2];
            for (int i = 0; i < Math.min(age, PhoenixRules.BULLET_LIFE); i++) {
                double[] to = {mark[0] - at[0], mark[1] - at[1], mark[2] - at[2]};
                if (i >= PhoenixRules.BULLET_FREE) {
                    PhoenixRules.bend(v, to[0], to[1], to[2], PhoenixRules.BULLET_TURN);
                }
                if (Math.sqrt(to[0] * to[0] + to[1] * to[1] + to[2] * to[2]) < 0.7) {
                    PhoenixArt.burst(this.sink, at[0] - this.eye[0], at[1] - this.eye[1], at[2] - this.eye[2], v[0] / speed, v[1] / speed, v[2] / speed, 0.5,
                        age - i, 40 + k);
                    at = null;
                    break;
                }
                for (int c = 0; c < 3; c++) {
                    at[c] += v[c];
                }
            }
            if (at != null && age <= PhoenixRules.BULLET_LIFE) {
                PhoenixArt.bullet(this.sink, at[0] - this.eye[0], at[1] - this.eye[1], at[2] - this.eye[2], v[0], v[1], v[2], age, 40 + k);
            }
        }
    }

    private void bird(int t) {
        if (KickShots.faces == null) {
            KickShots.load();
        }
        PhoenixRig rig = PhoenixRig.get();
        PhoenixRig.State s = new PhoenixRig.State();
        s.seconds = this.seconds;
        s.air = 1.0;
        s.action = this.action;
        s.actionTime = this.acted;
        s.actionWeight = this.weight;
        this.matrices = rig.matrices(rig.pose(s));
        KickShots.draw(this.sink, this.matrices, rig, null, p -> this.placed(p));
    }

    private double[] placed(double[] p) {
        double[] w = PhoenixRig.place(p, 0.0F, PhoenixRules.FULL_SCALE);
        return new double[] {this.feet[0] + w[0] - this.eye[0], this.feet[1] + w[1] - this.eye[1], this.feet[2] + w[2] - this.eye[2]};
    }

    private double[] point(String bone, double[] px) {
        return this.placed(PhoenixRig.get().point(this.matrices, bone, px));
    }
}
