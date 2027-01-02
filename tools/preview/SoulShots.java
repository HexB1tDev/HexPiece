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
import com.hexhaki.piece.dragon.UoFire;
import com.hexhaki.piece.soru.HomieRig;
import com.hexhaki.piece.soru.IkokuMesh;
import com.hexhaki.piece.soru.IkokuRules;
import com.hexhaki.piece.soru.MaserMesh;
import com.hexhaki.piece.soru.MaserRules;
import com.hexhaki.piece.soru.NapoleonRules;
import com.hexhaki.piece.soru.SoruArt;
import com.hexhaki.piece.soru.SoruRules;
import com.hexhaki.piece.style.SoulView;

/**
 * The Soru Soru no Mi's moves in their own player's view (style/SoulView, the camera gliding as client/sword/SwordCamera has it, the
 * reticle where the look truly falls): {@code SoulShots MOVE OUT/ WxH FROM-TO:STEP}, MOVE: rest, beam, point, heaven, blitz, ride,
 * ikoku, maser, pocus, down (somebody at the feet).
 */
public class SoulShots extends MoveScene {
    public static void main(String[] args) throws Exception {
        run(args, SoulShots::new);
    }

    /** What the player looks at, and which way that is from their eyes. */
    double[] target;
    final double[] look = new double[3];
    double pitch;
    double hover;
    int from = IkokuRules.FROM_BLADE;

    static double clamp(double v) {
        return Math.max(0.0, Math.min(1.0, v));
    }

    static String clip(String move) {
        return switch (move) {
            case "rest", "down" -> null;
            case "pocus" -> "soru_pull";
            default -> "soru_" + move;
        };
    }

    @Override
    void set(String move, int t) {
        boolean ride = move.equals("ride");
        this.hover = ride ? SoruRules.RIDE_HOVER * clamp(t / 10.0) : 0.0;
        this.me = new double[] {0.0, this.hover, 0.0};
        double far = switch (move) {
            case "pocus" -> 2.0;
            case "down" -> 2.5;
            case "blitz" -> 24.0;
            case "heaven" -> 22.0;
            default -> 16.0;
        };
        // the aim swept over those it is held on
        double swing = move.equals("beam") || move.equals("rest") || ride ? Math.sin(Math.max(0, t - 36) * 0.045) : 0.0;
        this.target = new double[] {far * 0.55 * swing, move.equals("blitz") || move.equals("heaven") ? 0.0 : move.equals("down") ? 0.3 : 1.1, far};
        People.Body foe = this.somebody(0.0, far, "pirate_1", 180.0);
        if (!move.equals("pocus")) {
            this.somebody(far * 0.5, far * 1.0, "marine_1", 190.0);
            this.somebody(-far * 0.5, far * 1.05, "pirate_3", 170.0);
        }
        double launch = move.equals("ikoku") ? IkokuRules.LAUNCH : -1.0;
        if (launch >= 0) {
            double reach = far - IkokuRules.AHEAD;
            for (double a = 0.0; a < 40.0; a += 0.25) {
                if (IkokuRules.travelled(a, -1.0) >= reach) {
                    thrown(foe, 0.0, 1.0, t - launch - a, 1.0, 0.45);
                    break;
                }
            }
        }
        double dy = this.target[1] - this.me[1] - 1.62;
        double l = Math.sqrt(this.target[0] * this.target[0] + dy * dy + this.target[2] * this.target[2]);
        this.look[0] = this.target[0] / l;
        this.look[1] = dy / l;
        this.look[2] = this.target[2] / l;
        this.pitch = Math.toDegrees(Math.asin(-this.look[1]));
        this.myYaw = Math.toDegrees(Math.atan2(-this.look[0], this.look[2]));
        this.clip = t < 0 ? null : clip(move);
        this.tick = ride ? t % 40 : t;
        // the frame as the client glides it from tick to tick
        double[] f = {SoulView.REST.side(), SoulView.REST.up(), SoulView.REST.back()};
        for (int k = 1; k <= t; k++) {
            SoulView.Frame to = SoulView.of(clip(move), k, this.pitch, ride);
            f[0] += (to.side() - f[0]) * SoulView.GLIDE;
            f[1] += (to.up() - f[1]) * SoulView.GLIDE;
            f[2] += (to.back() - f[2]) * SoulView.GLIDE;
        }
        double[] cam = new double[5];
        SoulView.place(this.look[0], this.look[1], this.look[2], this.myYaw, new SoulView.Frame(f[0], f[1], f[2]), cam);
        this.eye = new double[] {this.me[0] + cam[0], Math.max(0.2, this.me[1] + 1.62 + cam[1]), this.me[2] + cam[2]};
        double yaw = Math.toRadians(this.myYaw + cam[3]);
        double down = Math.toRadians(this.pitch + cam[4]);
        this.at = new double[] {this.eye[0] - Math.sin(yaw) * Math.cos(down), this.eye[1] - Math.sin(down), this.eye[2] + Math.cos(yaw) * Math.cos(down)};
        this.wide = 70.0;
        if (System.getenv("ROUND") != null) {
            // from round them: degrees off the facing (0: from behind, 90: the right side), how far, how high, looking how far ahead of them
            double[] v = java.util.Arrays.stream(System.getenv("ROUND").split(",")).mapToDouble(Double::parseDouble).toArray();
            double r = Math.toRadians(this.myYaw + v[0]);
            double ahead = Math.toRadians(this.myYaw);
            this.at = new double[] {this.me[0] - Math.sin(ahead) * v[3], this.me[1] + 1.0, this.me[2] + Math.cos(ahead) * v[3]};
            this.eye = new double[] {this.at[0] + Math.sin(r) * v[1], this.me[1] + v[2], this.at[2] - Math.cos(r) * v[1]};
        }
        if (System.getenv("SIDE") != null) {
            double side = Double.parseDouble(System.getenv("SIDE"));
            this.eye = new double[] {this.me[0] + side, this.me[1] + 1.9, this.me[2] + 2.2};
            this.at = new double[] {this.me[0], this.me[1] + 1.4, this.me[2] + 2.2};
        }
        this.aim = this.target;
        this.met = Math.abs(swing) < 0.05 && this.target[1] > 0.5;
    }

    /** A homie's textured body into the scene, {@code pose} eye-centred as the game has it. */
    private void body(People.Canvas to, String form, SoruArt.Pose pose) {
        SoruArt.homie(RigShots.on(to, form, this.eye[0], this.eye[1], this.eye[2]), RigShots.rig().form(form), pose);
    }

    @Override
    void effects(String move, int t, People.Canvas to) {
        double ex = this.eye[0];
        double ey = this.eye[1];
        double ez = this.eye[2];
        double hx = this.me[0];
        double hy = this.me[1] + 1.62;
        double hz = this.me[2];
        boolean beam = move.equals("beam") && t >= 0 && t < 118;
        boolean rising = move.equals("heaven") && t >= 0 && t < SoruRules.HEAVEN_THROW;
        boolean maser = move.equals("maser") && t >= 0 && t < MaserRules.BACK;
        double storm = t - SoruRules.BLITZ_FLY;
        for (int k = 0; k < 2; k++) {
            boolean sun = k == 0;
            double[] at = new double[3];
            SoruRules.anchor(hx, this.me[1], hz, this.myYaw, sun, 0.0, at);
            double[] rest = at.clone();
            boolean angry = maser || sun && (beam || rising) || move.equals("blitz");
            double near = IkokuRules.ease(clamp(t / 8.0));
            double scale = sun ? SoruRules.PROMETHEUS_SCALE : SoruRules.ZEUS_SCALE;
            if (sun && beam) {
                SoruRules.beamHome(hx, hy, hz, this.myYaw, this.pitch, at);
            } else if (sun && rising) {
                SoruRules.heavenHome(hx, hy, hz, this.myYaw, at);
            } else if (maser) {
                MaserRules.homie(hx, hy, hz, this.myYaw, sun, t, at);
                scale *= MaserRules.DRAWN;
            } else if (move.equals("blitz")) {
                SoruRules.blitzSeat(this.target[0], 0.0, this.target[2], Math.max(0.0, storm), sun, at);
                near = SoruRules.blitzFlight(t);
            } else if (move.equals("ride") && !sun) {
                at[0] = hx;
                at[1] = this.me[1] - SoruRules.rideDrop(clamp(t / 10.0));
                at[2] = hz;
            } else if (move.equals("point") && !sun && t >= 0 && t < SoruRules.BARRAGE_LENGTH) {
                double[] left = {this.look[2], -this.look[0]};
                for (int j = 0; j < 3; j++) {
                    double side = j == 0 ? left[0] : j == 2 ? left[1] : 0.0;
                    at[j] = (j == 1 ? hy : this.me[j]) + this.look[j] * (this.gone ? SoruRules.FIRST_AHEAD : SoruRules.HELD_AHEAD)
                        + side * (this.gone ? SoruRules.FIRST_LEFT : SoruRules.HELD_LEFT) + (j == 1 ? this.gone ? SoruRules.FIRST_UP : SoruRules.HELD_UP : 0.0);
                }
                scale *= this.gone ? SoruRules.FIRST_SCALE : SoruRules.HELD_SCALE;
                angry = true;
            } else {
                near = 0.0;
            }
            if (sun && move.equals("heaven") && t >= SoruRules.HEAVEN_THROW) {
                continue;
            }
            for (int j = 0; j < 3; j++) {
                at[j] = rest[j] + (at[j] - rest[j]) * near;
            }
            SoruArt.Pose pose = new SoruArt.Pose();
            pose.x = at[0] - ex;
            pose.y = at[1] - ey;
            pose.z = at[2] - ez;
            pose.age = 1000.0 + t;
            pose.seed = 5;
            pose.alpha = 1.0;
            pose.yaw = this.myYaw;
            SoruArt.idle(pose, sun, 1000.0 + t);
            pose.scale = scale * (sun && rising ? SoruRules.heavenSwell(t) : angry ? SoruRules.ENRAGED_GROWTH : 1.0);
            if (move.equals("ride") && !sun) {
                pose.scale *= SoruRules.rideScale(clamp(t / 10.0));
            }
            if (move.equals("blitz")) {
                pose.scale *= 1.0 + (SoruRules.BLITZ_GROW - 1.0) * near;
                pose.yaw = Math.toDegrees(Math.atan2(at[0] - hx, hz - at[2]));
            }
            if (angry) {
                pose.fury = 1.0;
                pose.flare = 1.0;
                pose.gazeX = 0.0;
                pose.gazeY = 0.0;
                pose.glare = 1.0;
                pose.laugh = move.equals("blitz") ? SoruRules.blitzStrength(storm) : 0.0;
                pose.laughAt = t;
                pose.roar = maser ? MaserRules.fed(t) : sun && beam || !sun && move.equals("point") ? 1.0 : 0.0;
                pose.roarAt = 1000.0 + t;
            }
            if (move.equals("rest")) {
                double[] scene = new double[2];
                int act = SoruArt.scene(1000.0 + t, 5, scene);
                if (act != SoruArt.REST) {
                    SoruArt.act(pose, sun, act, scene[0], scene[1]);
                }
            }
            if (sun && (beam || rising)) {
                double tx = this.target[0] - at[0];
                double ty = this.target[1] - at[1];
                double tz = this.target[2] - at[2];
                pose.yaw = Math.toDegrees(Math.atan2(-tx, tz));
                pose.pitch = Math.max(-50.0, Math.min(50.0, Math.toDegrees(Math.atan2(-ty, Math.hypot(tx, tz)))));
            }
            if (maser) {
                // his face to the blade, to where on it he blasts
                this.napoleon(null, t, MaserRules.end(this.from));
                double[] on = new double[3];
                MaserRules.along(this.blade[0], this.blade[1], MaserMesh.struck(sun, t), on);
                double ty = on[1] - at[1];
                pose.yaw = Math.toDegrees(Math.atan2(at[0] - on[0], on[2] - at[2]));
                pose.pitch = Math.max(-50.0, Math.min(50.0, Math.toDegrees(Math.atan2(-ty, Math.hypot(on[0] - at[0], on[2] - at[2])))));
                double[] m = new double[6];
                SoruArt.mouth(RigShots.rig().form(sun ? HomieRig.PROMETHEUS_ENRAGED : HomieRig.ZEUS_ENRAGED), pose, m);
                if (sun) {
                    MaserMesh.blaze(this.sink, m[0], m[1], m[2], on[0] - ex, on[1] - ey, on[2] - ez, MaserRules.fed(t), t, 7);
                } else {
                    MaserMesh.thunder(this.sink, m[0], m[1], m[2], on[0] - ex, on[1] - ey, on[2] - ez, MaserRules.fed(t), t, 7);
                }
            }
            String name = sun ? angry ? HomieRig.PROMETHEUS_ENRAGED : HomieRig.PROMETHEUS_CALM : angry ? HomieRig.ZEUS_ENRAGED : HomieRig.ZEUS_CALM;
            HomieRig.Form form = RigShots.rig().form(name);
            this.body(to, name, pose);
            if (sun && rising) {
                SoruArt.sunAura(this.sink, pose.x, pose.y, pose.z, pose.yaw, pose.pitch, pose.scale * 1.9, clamp(t / (double) SoruRules.HEAVEN_RISE), pose.age, 5);
            }
            if (sun && beam && t >= 6) {
                double[] m = new double[6];
                SoruArt.mouth(form, pose, m);
                double dx = this.target[0] - ex - m[0];
                double dy = this.target[1] - ey - m[1];
                double dz = this.target[2] - ez - m[2];
                double l = Math.sqrt(dx * dx + dy * dy + dz * dz);
                double[] now = {m[0], m[1], m[2], dx / l, dy / l, dz / l, dx / l, dy / l, dz / l};
                UoFire.fireBeam(this.sink, (ago, out) -> System.arraycopy(now, 0, out, 0, 9), t - 6, 126, 1.1, Math.min(SoruRules.BEAM_RANGE, l), 7);
                com.hexhaki.piece.soru.SoulMotes.beam(this.sink, m[0], m[1], m[2], dx / l, dy / l, dz / l, Math.min(SoruRules.BEAM_RANGE, l), t - 6, 126, 7);
            }
        }
        switch (move) {
            case "heaven" -> this.thrownSun(t, to);
            case "blitz" -> SoruArt.firestorm(this.sink, this.target[0] - ex, -ey, this.target[2] - ez, SoruRules.BLITZ_RADIUS, SoruRules.BLITZ_TALL,
                storm, SoruRules.blitzStrength(storm), 7);
            case "ikoku" -> {
                this.napoleon(to, t, IkokuRules.end(this.from));
                double age = t - IkokuRules.LAUNCH;
                if (age >= 0.0 && age < IkokuRules.LIFE) {
                    double fade = clamp(Math.min(Math.min(1.0, age / 1.5 + 0.3), (IkokuRules.LIFE + 1 - age) / 3.0));
                    IkokuMesh.wave(this.sink, hx - ex, IkokuRules.HEIGHT - ey, IkokuRules.AHEAD + IkokuRules.travelled(age, -1.0) - ez, 0.0, 1.0,
                        IkokuRules.WIDTH, age, fade, 0.0, 7);
                }
            }
            case "maser" -> {
                this.napoleon(to, t, MaserRules.end(this.from));
                double[] hilt = {this.blade[0][0] - ex, this.blade[0][1] - ey, this.blade[0][2] - ez};
                double[] tip = {this.blade[1][0] - ex, this.blade[1][1] - ey, this.blade[1][2] - ez};
                MaserMesh.charge(this.sink, hilt, tip, MaserRules.charge(t) * (1.0 - clamp((t - MaserRules.CHARGE) / 3.0)), MaserRules.breath(t), t, 7);
                if (t >= MaserRules.CHARGE && MaserRules.strength(t) > 0.01) {
                    double dx = this.target[0] - ex - tip[0];
                    double dy = this.target[1] - ey - tip[1];
                    double dz = this.target[2] - ez - tip[2];
                    double l = Math.sqrt(dx * dx + dy * dy + dz * dz);
                    double fired = t - MaserRules.CHARGE + 0.5;
                    double reach = System.getenv("FAR") == null ? l : Double.parseDouble(System.getenv("FAR"));
                    MaserMesh.beam(this.sink, tip[0], tip[1], tip[2], dx / l, dy / l, dz / l, MaserRules.front(fired, reach), reach, fired, 1.0, 7);
                }
            }
            case "pocus" -> {
                double pull = clamp(t / 200.0);
                SoruArt.soulStrand(this.sink, -ex, 1.8 * 0.72 - ey, this.target[2] - ez, -0.33 - ex, hy - 0.3 - ey, 0.75 - ez, pull, 1000.0 + t, 4);
            }
            default -> {
            }
        }
    }

    /** Heavenly Fire once let go: the sun on its way, then its blast. */
    private void thrownSun(int t, People.Canvas to) {
        double[] from = new double[3];
        SoruRules.heavenHome(this.me[0], this.me[1] + 1.62, this.me[2], this.myYaw, from);
        double[] d = {this.target[0] - from[0], this.target[1] - from[1], this.target[2] - from[2]};
        double far = Math.sqrt(d[0] * d[0] + d[1] * d[1] + d[2] * d[2]);
        int ticks = SoruRules.heavenFlight(far);
        double since = t - SoruRules.HEAVEN_THROW;
        if (since < 0.0) {
            return;
        }
        double ex = this.eye[0];
        double ey = this.eye[1];
        double ez = this.eye[2];
        if (since > ticks) {
            UoFire.bomb(this.sink, this.target[0] - ex, this.target[1] - ey, this.target[2] - ez, SoruRules.HEAVEN_BOMB, since - ticks, 7);
            return;
        }
        double u = since / ticks;
        double a = SoruRules.heavenAlong(u);
        double b = SoruRules.heavenAlong(Math.min(1.0, u + 0.05));
        double lift = SoruRules.heavenBow(u, far);
        double[] v = {d[0] * (b - a), d[1] * (b - a) + SoruRules.heavenBow(Math.min(1.0, u + 0.05), far) - lift, d[2] * (b - a)};
        double l = Math.max(1.0E-6, Math.sqrt(v[0] * v[0] + v[1] * v[1] + v[2] * v[2]));
        SoruArt.Pose pose = new SoruArt.Pose();
        pose.x = from[0] + d[0] * a - ex;
        pose.y = from[1] + d[1] * a + lift - ey;
        pose.z = from[2] + d[2] * a - ez;
        pose.age = 1000.0 + t;
        pose.seed = 7;
        pose.scale = SoruRules.PROMETHEUS_SCALE * SoruRules.heavenSwell(SoruRules.HEAVEN_RISE + 1);
        pose.yaw = Math.toDegrees(Math.atan2(-v[0], v[2]));
        pose.pitch = Math.max(-60.0, Math.min(60.0, Math.toDegrees(Math.atan2(-v[1], Math.hypot(v[0], v[2])))));
        pose.fury = 1.0;
        pose.flare = 1.0;
        pose.alpha = 1.0;
        SoruArt.sunTrail(this.sink, pose.x, pose.y, pose.z, v[0] / l, v[1] / l, v[2] / l, pose.scale * 1.9, far * a, pose.age, 7);
        pose.laugh = 1.0;
        pose.laughAt = 1000.0 + t;
        this.body(to, HomieRig.PROMETHEUS_ENRAGED, pose);
        SoruArt.sunAura(this.sink, pose.x, pose.y, pose.z, pose.yaw, pose.pitch, pose.scale * 1.9, 1.0, pose.age, 7);
    }

    /** Napoleon in the right fist, as client/sword/SwordLayer.hand holds him (the arm, its bend, the wrist of the clip) and NapoleonDraw draws him. */
    /** His blade's foot and point in the world, as {@link #napoleon} last drew him (client/sword/NapoleonDraw.cannon). */
    final double[][] blade = new double[2][];

    void napoleon(People.Canvas to, int t, int end) {
        People.Frame arm = this.user.parts[2];
        double bend = this.user.bent[0];
        People.Frame g = Math.abs(bend) < 1.0 ? arm.copy() : arm.copy().move(0, 4 / 16.0, 0).turnDeg(0, bend).move(0, -4 / 16.0, 0);
        float[] wrist = BoltShots.pose(this.clip, Math.min(t, end))[6];
        g.move(-0.5 / 16.0, 8.5 / 16.0, 0.0).turnDeg(2, wrist[5]).turnDeg(1, wrist[4]).turnDeg(0, wrist[3]).turnDeg(2, -90.0).turnDeg(0, -90.0)
            .move(0.0, (2.4 + wrist[1]) / 16.0, 0.0).size(1.0 / 16.0, 1.0 / 16.0, 1.0 / 16.0);
        double[] held = new double[8];
        NapoleonRules.held(0.0, NapoleonRules.HAT_SCALE, held);
        g.move(held[0], held[1], held[2]);
        axis(g, held[3], held[4], held[5], held[6]);
        g.size(held[7], held[7], held[7]);
        SoruArt.Pose pose = new SoruArt.Pose();
        pose.scale = 1.0;
        pose.alpha = 1.0;
        pose.age = 1000.0 + t;
        pose.seed = 5;
        pose.dye = -1;
        pose.blade = 1.0;
        pose.grip = 1.0; // the fist is closed round it
        pose.glare = 1.0;
        this.blade[0] = g.at(NapoleonRules.FOOT_AT[0], NapoleonRules.FOOT_AT[1], 0.0);
        this.blade[1] = g.at(MaserRules.FRONT_AT[0], MaserRules.FRONT_AT[1], 0.0);
        if (to == null) {
            return; // only where his blade is
        }
        if (System.getenv("TIP") != null) {
            double r = Math.toRadians(this.myYaw);
            for (double[] p : this.blade) {
                double x = p[0] - this.me[0];
                double z = p[2] - this.me[2];
                System.out.printf(java.util.Locale.ROOT, "%d down %.3f ahead %.3f right %.3f%n", t, this.me[1] + 1.62 - p[1], -Math.sin(r) * x + Math.cos(r) * z,
                    -Math.cos(r) * x - Math.sin(r) * z);
            }
        }
        HomieRig.Sink drawn = RigShots.on(to, HomieRig.NAPOLEON_SWORD, 0.0, 0.0, 0.0);
        double[] world = new double[12];
        SoruArt.homie((xyz, uv, nx, ny, nz, argb, bright) -> {
            for (int k = 0; k < 4; k++) {
                System.arraycopy(g.at(xyz[k * 3], xyz[k * 3 + 1], xyz[k * 3 + 2]), 0, world, k * 3, 3);
            }
            drawn.quad(world, uv, nx, ny, nz, argb, bright);
        }, RigShots.rig().form(HomieRig.NAPOLEON_SWORD), pose);
    }

    /** {@code g} turned {@code a} radians about ({@code x}, {@code y}, {@code z}). */
    private static void axis(People.Frame g, double a, double x, double y, double z) {
        double l = Math.sqrt(x * x + y * y + z * z);
        x /= l;
        y /= l;
        z /= l;
        double c = Math.cos(a);
        double n = Math.sin(a);
        double k = 1.0 - c;
        double[][] r = {{k * x * x + c, k * x * y - n * z, k * x * z + n * y}, {k * x * y + n * z, k * y * y + c, k * y * z - n * x},
            {k * x * z - n * y, k * y * z + n * x, k * z * z + c}};
        double[] m = g.m.clone();
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                g.m[i * 4 + j] = m[i * 4] * r[0][j] + m[i * 4 + 1] * r[1][j] + m[i * 4 + 2] * r[2][j];
            }
        }
    }
}
