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
import com.hexhaki.piece.dragon.DragonModel;
import com.hexhaki.piece.dragon.DragonPose;
import com.hexhaki.piece.lucci.AwakenedArt;
import com.hexhaki.piece.lucci.AwakenedRules;
import com.hexhaki.piece.lucci.FangArt;
import com.hexhaki.piece.lucci.LeopardInk;
import com.hexhaki.piece.lucci.LucciForm;
import com.hexhaki.piece.lucci.LucciRules;
import com.hexhaki.piece.lucci.LucciScene;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import javax.imageio.ImageIO;

/**
 * The Neko Neko no Mi, Model: Leopard's moves whole ({@link MoveScene}), its forms drawn from the baked models in the game's own pose:
 * {@code CatShots MOVE …}, MOVE one of the human's shigan, rankyaku, soru, tekkai, kamie, cross; shift (the change); the hybrid's barrage,
 * rake, pounce, wheel, guard, king; awaken (the transformation); the awakened form's six, pistol, sonic, drive.
 */
public final class CatShots extends MoveScene {
    public static void main(String[] args) throws Exception {
        run(args, CatShots::new);
    }

    private static final int GRASS = 0x7FA05A;
    private static final String[] FILES = {"hybrid", "awakened", "awaken"};
    private static final Map<String, DragonModel> MODELS = new HashMap<>();
    private static BufferedImage atlas;

    /** The form drawn (-1 the human): 0 the hybrid, 1 the awakened form, 2 the transformation; its clips and where it stands. */
    private int form = -1;
    private int hold = -1;
    private double held;
    private int action = -1;
    private double acted;
    private double[] feet = {0.0, 0.0, 0.0};
    private double face;
    /** The form's pose this frame. */
    private DragonModel model;
    private DragonPose pose;

    private void look(double ex, double ey, double ez, double ax, double ay, double az, double wide) {
        this.eye = new double[] {ex, ey, ez};
        this.at = new double[] {ax, ay, az};
        this.wide = wide;
    }

    private static double clamp(double v) {
        return Math.max(0.0, Math.min(1.0, v));
    }

    private void act(int form, int clip, double ticks) {
        this.gone = true;
        this.form = form;
        this.action = clip;
        this.acted = ticks;
    }

    private void loop(int form, int clip, double ticks) {
        this.gone = true;
        this.form = form;
        this.hold = clip;
        this.held = ticks;
    }

    private void human(String clip, double ticks) {
        this.clip = "lucci_" + clip;
        this.tick = ticks;
    }

    @Override
    void set(String move, int t) {
        switch (move) {
            case "shigan" -> {
                this.human("shigan", t);
                this.look(-3.6, 1.9, 0.4, 0.1, 1.35, 1.4, 52.0);
                People.Body b = this.somebody(0.0, 2.6, "marine_1", 180.0);
                thrown(b, 0.0, 1.0, t - LucciRules.SHIGAN_AT, 0.12, 0.0);
                b.base = null;
            }
            case "rankyaku" -> {
                this.human("rankyaku", t);
                this.look(-8.0, 3.4, -2.6, 0.0, 1.2, 4.8, 58.0);
                People.Body b = this.somebody(0.0, 11.0, "marine_1", 180.0);
                thrown(b, 0.0, 1.0, t - LucciRules.RANKYAKU_AT - 4, 0.5, 0.35);
            }
            case "soru" -> {
                this.human("soru", t);
                this.me[2] = LucciRules.SORU_SPEED * Math.max(0, Math.min(LucciRules.SORU_TICKS, t - LucciRules.SORU_FROM));
                this.look(-8.5, 3.0, 2.0, 0.0, 1.0, 4.0, 58.0);
            }
            case "tekkai" -> {
                this.human("tekkai", t);
                this.look(-6.0, 3.6, 4.6, 0.0, 0.9, 0.0, 56.0);
                for (int k = 0; k < 3; k++) {
                    double a = k * 2.1 + 0.4;
                    People.Body b = this.somebody(Math.sin(a) * 2.2, Math.cos(a) * 2.2, "marine_" + (1 + k % 2), 180.0 - Math.toDegrees(a));
                    thrown(b, Math.sin(a), Math.cos(a), t - LucciRules.TEKKAI_AT, 0.12, 0.25);
                    b.base = null;
                }
            }
            case "kamie" -> {
                this.human("kamie", Math.max(0, t - 6));
                this.me[0] = -LucciRules.KAMIE_SLIP * clamp((t - 6) / 4.0);
                this.look(-4.8, 2.6, -2.8, 0.0, 1.2, 1.2, 54.0);
                this.somebody(0.0, 2.2, "marine_1", 180.0);
            }
            case "cross" -> {
                this.human("cross_cut", t);
                this.look(-9.0, 4.4, -4.6, 0.0, 1.5, 6.0, 60.0);
                for (int k = 0; k < 3; k++) {
                    People.Body b = this.somebody(k * 2.0 - 2.0, 13.0 + k % 2, "marine_" + (1 + k % 2), 180.0);
                    double l = Math.hypot(b.x, 1.4);
                    thrown(b, b.x / l, 1.4 / l, t - MET, 0.7, 0.45);
                }
            }
            case "shift" -> {
                this.look(-4.5, 2.6, 6.0, 0.0, 1.7, 0.0, 52.0);
                if (t >= LucciForm.SWAP) {
                    this.act(0, LucciForm.IDLE, t);
                }
            }
            case "barrage" -> {
                this.act(0, LucciForm.PUNCH_BARRAGE, t);
                this.look(-6.6, 3.0, 0.2, 0.0, 1.8, 2.4, 56.0);
                People.Body b = this.somebody(0.0, 3.4, "marine_1", 180.0);
                thrown(b, 0.0, 1.0, t - 23, 0.7, 0.4);
            }
            case "rake" -> {
                this.act(0, LucciForm.RANKYAKU_KICK, t);
                this.look(-9.5, 4.8, -4.6, 0.0, 1.5, 6.0, 60.0);
                for (int k = 0; k < 3; k++) {
                    People.Body b = this.somebody(k * 2.4 - 2.4, 11.0 + k % 2, "marine_" + (1 + k % 2), 180.0);
                    thrown(b, 0.0, 1.0, t - LucciForm.kickAt(false) - 5, 0.5, 0.35);
                }
            }
            case "pounce" -> {
                double z = 0.0;
                int stop = (int) Math.ceil(5.2 / LucciRules.POUNCE_SPEED);
                if (t < stop) {
                    this.loop(0, -1, t);
                    this.acted = t;
                    this.action = LucciForm.RUN;
                    z = LucciRules.POUNCE_SPEED * t;
                } else {
                    this.act(0, LucciForm.POUNCE_GRAB_SLAM, t - stop);
                    z = LucciRules.POUNCE_SPEED * stop;
                }
                this.feet[2] = z;
                this.look(-7.6, 3.4, 1.0, 0.0, 1.4, 4.6, 56.0);
                People.Body b = this.somebody(0.0, 7.2, "marine_1", 180.0);
                if (t >= stop) {
                    double k = t - stop;
                    double[] g = LucciScene.grip(false, LucciForm.POUNCE_GRAB_SLAM, Math.min(k, LucciForm.SLAM_AT));
                    b.z = z + g[0];
                    double down = clamp((k - LucciForm.SLAM_AT + 1) / 2.0);
                    double up = Math.max(0.02, g[1] - 0.9);
                    b.base = new People.Frame().move(b.x, up * (1.0 - down) + 0.12, b.z + 0.5 * down).turnDeg(1, -180.0).turnDeg(0, -88.0 * down);
                }
            }
            case "wheel" -> {
                this.act(0, LucciForm.KICK_BARRAGE, t);
                this.look(-6.6, 4.0, 5.4, 0.0, 1.5, 1.4, 58.0);
                for (int k = 0; k < 3; k++) {
                    double a = (k - 1) * 0.8;
                    People.Body b = this.somebody(Math.sin(a) * 3.6, Math.cos(a) * 3.6, "marine_" + (1 + k % 2), 180.0 - Math.toDegrees(a));
                    thrown(b, Math.sin(a), Math.cos(a), t - 24, 0.5, 0.35);
                }
            }
            case "guard" -> {
                if (t < 14) {
                    this.loop(0, LucciForm.GUARD_IDLE, t);
                } else {
                    this.act(0, LucciForm.FINGER_R, t - 14);
                }
                this.look(-5.6, 2.8, 1.0, 0.0, 1.7, 1.6, 54.0);
                this.somebody(0.0, 3.2, "marine_1", 180.0);
            }
            case "king" -> {
                this.act(0, LucciForm.ROKUOGAN, t);
                this.look(-8.0, 3.6, -1.2, 0.0, 1.7, 3.6, 58.0);
                for (int k = 0; k < 3; k++) {
                    People.Body b = this.somebody(k * 1.7 - 1.7, 3.0 + 1.5 * (k % 2), "marine_" + (1 + k % 2), 180.0);
                    double l = Math.hypot(b.x, b.z);
                    thrown(b, b.x / l, b.z / l, t - LucciForm.kingAt(false), 0.75, 0.4);
                }
            }
            case "awaken" -> {
                this.look(-7.6, 3.6, 8.6, 0.0, 2.4, 0.0, 54.0);
                if (t < LucciForm.AWAKEN_TICKS) {
                    this.act(2, 0, t);
                } else {
                    this.act(1, LucciForm.IDLE, t);
                }
            }
            case "six" -> {
                int step = 0;
                int from = 0;
                while (step < 4 && t >= from + AwakenedRules.SIX_END[step]) {
                    from += AwakenedRules.SIX_END[step++];
                }
                this.act(1, LucciForm.M1_1 + step, t - from);
                this.look(-7.4, 3.6, 0.6, 0.0, 2.0, 2.2, 56.0);
                People.Body b = this.somebody(0.0, 3.4, "marine_1", 180.0);
                thrown(b, 0.0, 1.0, t - 45, AwakenedRules.SIX_BACK, AwakenedRules.SIX_LIFT);
            }
            case "pistol" -> {
                this.look(-7.0, 3.4, 0.6, 0.0, 2.0, 2.6, 56.0);
                People.Body b = this.somebody(0.0, 3.0, "marine_1", 180.0);
                if (t < AwakenedRules.PISTOL_OPEN) {
                    this.act(1, LucciForm.X_START, t);
                } else if (t < LET) {
                    this.loop(1, LucciForm.X_HOLD, t - AwakenedRules.PISTOL_OPEN);
                    b.y = AwakenedRules.lifted(AwakenedRules.FISTS, 1.8);
                    b.z = AwakenedRules.PISTOL_HOLD + 0.3;
                } else {
                    this.act(1, LucciForm.X_RELEASE, t - LET);
                    b.y = AwakenedRules.lifted(AwakenedRules.FISTS, 1.8);
                    b.z = AwakenedRules.PISTOL_HOLD + 0.3;
                    thrown(b, 0.0, 1.0, t - LET - AwakenedRules.PISTOL_FINAL_AT, 1.1, 0.5);
                }
            }
            case "sonic" -> {
                this.act(1, LucciForm.RANKYAKU_KICK, t);
                this.look(-13.0, 6.0, -3.6, 0.0, 1.8, 8.0, 62.0);
                for (int k = 0; k < 3; k++) {
                    People.Body b = this.somebody(k * 2.6 - 2.6, 16.0 + k % 2, "marine_" + (1 + k % 2), 180.0);
                    double l = Math.hypot(b.x, 3.0);
                    thrown(b, b.x / l, 3.0 / l, t - SONIC_HIT, 0.7, 0.45);
                }
            }
            case "drive" -> {
                this.act(1, LucciForm.INFINITY, t);
                double go = clamp((t - AwakenedRules.DRIVE_DASH + 1) / 1.0);
                this.feet[2] = 8.0 * go;
                this.look(-8.4, 4.0, 5.4, 0.0, 2.0, 8.6, 58.0);
                People.Body b = this.somebody(0.0, 10.0, "marine_1", 180.0);
                b.y = AwakenedRules.driveHold(t, 1.8);
                thrown(b, 0.0, 1.0, t - AwakenedRules.DRIVE_SLAM, 1.0, 0.6);
            }
            default -> throw new IllegalArgumentException(move);
        }
    }

    private static final int LET = 40;
    /** Where Cross Cut's blades meet, and when. */
    private static final double MEET = LucciRules.crossing(12.2);
    private static final int MET = LucciRules.CROSS_SECOND + (int) Math.ceil(MEET / LucciRules.BLADE_SPEED);
    private static final int SONIC_LEFT = LucciForm.kickAt(true);
    private static final int SONIC_HIT = SONIC_LEFT + AwakenedRules.sonicFlight(14.5);

    /** A bone's place this frame (blocks). */
    private double[] bone(String name) {
        int b = this.model.bone(name);
        float[] o = new float[3];
        this.pose.origin(b, o);
        double[] q = place(o[0], o[1], o[2]);
        return new double[] {q[0] + this.feet[0], q[1] + this.feet[1], q[2] + this.feet[2]};
    }

    private static double[] place(float x, float y, float z) {
        double s = LucciForm.SCALE;
        return new double[] {-x * s, y * s, -z * s};
    }

    private void blade(double[] from, double width, double range, double tilt, boolean dark, boolean raked, int hang, double t, int seed) {
        if (t < 0.0) {
            return;
        }
        double end = Math.ceil(range / LucciRules.BLADE_SPEED) + hang;
        double far = Math.min(range, LucciRules.BLADE_SPEED * t);
        double a = Math.toRadians(tilt);
        FangArt.fang(this.sink, from[0] - this.eye[0], from[1] - this.eye[1], from[2] + far - this.eye[2], 0, 0, 1, -Math.cos(a), Math.sin(a), 0, width, t,
            Math.max(0.0, (t - end) / 5.0), false, dark, raked, seed);
        FangArt.launch(this.sink, from[0] - this.eye[0], from[1] - this.eye[1], from[2] - this.eye[2], 0, 0, 1, width, t, FangArt.STEEL, seed + 1);
    }

    /** A place of the form ({forward, up, right}) with the form at {@code z}. */
    private static double[] world(double[] fur, double z) {
        return new double[] {-fur[2], fur[1], z + fur[0]};
    }

    @Override
    void effects(String move, int t, People.Canvas to) {
        this.model(to);
        double ex = this.eye[0];
        double ey = this.eye[1];
        double ez = this.eye[2];
        switch (move) {
            case "shigan" -> FangArt.pierce(this.sink, -ex, 1.3 - ey, 2.3 - ez, 0, 0, 1, 0.8, t - LucciRules.SHIGAN_AT, FangArt.AMBER, 3);
            case "rankyaku" -> {
                this.blade(new double[] {0.0, LucciRules.LAUNCH, LucciRules.AHEAD}, LucciRules.RANKYAKU_WIDTH, LucciRules.RANKYAKU_RANGE, 0.0, false,
                    false, 0, t - LucciRules.RANKYAKU_AT, 5);
                FangArt.cut(this.sink, -ex, 1.0 - ey, 11.0 - ez, 0, 0, 1, 1, 0, 0, t - LucciRules.RANKYAKU_AT - 4, FangArt.STEEL, 6);
            }
            case "soru" -> FangArt.burst(this.sink, -ex, -ey, -ez, 0, 1, t, FangArt.STEEL, 4);
            case "tekkai" -> FangArt.quake(this.sink, -ex, -ey, -ez, LucciRules.TEKKAI_RADIUS, GRASS, t - LucciRules.TEKKAI_AT, FangArt.STEEL, 5);
            case "kamie" -> {
                FangArt.ring(this.sink, -ex, 0.05 - ey, -ez, 0, 1, 0, 0.6, t, FangArt.STEEL, 2);
                FangArt.slip(this.sink, -ex, -ey, -ez, 1.8, -1, 0, t - 6, FangArt.STEEL, 3);
                FangArt.pierce(this.sink, -ex, 1.3 - ey, 2.0 - ez, 0.5, 0, 0.86, 0.8, t - 6 - LucciRules.KAMIE_ANSWER, FangArt.AMBER, 4);
            }
            case "cross" -> {
                double[] from = {0.0, LucciRules.LAUNCH + 0.25, LucciRules.AHEAD};
                this.blade(from, LucciRules.CROSS_WIDTH, MEET, LucciRules.CROSS_TILT, false, false, LucciRules.crossHang(MEET), t - LucciRules.CROSS_FIRST, 5);
                this.blade(from, LucciRules.CROSS_WIDTH, MEET, -LucciRules.CROSS_TILT, false, false, 0, t - LucciRules.CROSS_SECOND, 9);
                FangArt.meet(this.sink, -ex, from[1] - ey, from[2] + MEET - ez, 0, 0, 1, LucciRules.CROSS_TILT, LucciRules.CROSS_BURST, t - MET,
                    FangArt.STEEL, 11);
            }
            case "shift" -> LeopardInk.smoke(this.sink, -ex, -ey, -ez, 3.1, t, 4);
            case "barrage" -> {
                int[] pulses = LucciForm.pulses(LucciForm.HYBRID_PUNCHES, LucciRules.PUNCHES_A_PULSE);
                for (int i = 0; i < pulses.length; i++) {
                    boolean last = i == pulses.length - 1;
                    FangArt.flurry(this.sink, -ex, LucciForm.CHEST - ey, 0.3 - ez, 0, 0, 1, LucciRules.BARRAGE_REACH, last, t - pulses[i], FangArt.STEEL, 5 + i);
                    if (last) {
                        FangArt.rend(this.sink, -ex, 1.0 - ey, 3.1 - ez, 0, 0, 1, 0.9, 1.0, t - pulses[i], FangArt.AMBER, 15);
                    } else {
                        FangArt.pierce(this.sink, -ex, 1.0 - ey, 3.1 - ez, 0, 0, 1, 0.8, t - pulses[i], FangArt.AMBER, 15 + i);
                    }
                }
            }
            case "rake" -> this.blade(world(LucciScene.foot(false, LucciForm.RANKYAKU_KICK, LucciForm.kickAt(false)), 0.0), LucciRules.RAKE_WIDTH,
                LucciRules.RAKE_RANGE, 0.0, false, true, 0, t - LucciForm.kickAt(false), 5);
            case "pounce" -> {
                int stop = (int) Math.ceil(5.2 / LucciRules.POUNCE_SPEED);
                double z = LucciRules.POUNCE_SPEED * stop + 1.8;
                FangArt.rend(this.sink, -ex, 0.9 - ey, z - ez, 0, 0, 1, 0.9, 1.0, t - stop - LucciForm.SLAM_AT, FangArt.AMBER, 7);
                FangArt.quake(this.sink, -ex, -ey, z - ez, LucciRules.POUNCE_QUAKE, GRASS, t - stop - LucciForm.SLAM_AT, FangArt.STEEL, 8);
            }
            case "wheel" -> {
                float[] kicks = LucciForm.HYBRID_KICKS;
                for (int i = 0; i < kicks.length; i++) {
                    boolean last = i == kicks.length - 1;
                    int at = Math.round(kicks[i] * 20.0F);
                    FangArt.sweep(this.sink, -ex, LucciScene.foot(false, LucciForm.KICK_BARRAGE, at)[1] - ey, -ez, 0, 1, LucciRules.WHEEL_REACH, FangArt.fan(i),
                        i % 2 == 0 ? 1 : -1, last, t - at, i % 2 == 0 ? FangArt.STEEL : FangArt.AMBER, 5 + i);
                }
            }
            case "guard" -> {
                FangArt.ward(this.sink, -ex, LucciForm.CHEST - ey, 0.6 - ez, 0, 0, 1, t - 5, FangArt.AMBER, 4);
                FangArt.pierce(this.sink, -ex, 1.3 - ey, 2.9 - ez, 0, 0, 1, 0.8, t - 14 - LucciForm.fingerAt(false), FangArt.AMBER, 5);
            }
            case "king" -> FangArt.king(this.sink, -ex, LucciScene.grip(false, LucciForm.ROKUOGAN, LucciForm.kingAt(false))[1] - ey, 1.3 - ez, 0, 0, 1, LucciRules.ROKU_REACH, LucciRules.ROKU_HALF,
                t - LucciForm.kingAt(false), false, 6);
            case "six" -> {
                int from = 0;
                for (int k = 0; k < 5; k++) {
                    FangArt.six(this.sink, -ex, 1.65 - ey, 3.1 - ez, 0, 0, 1, k, t - from - AwakenedRules.SIX_AT[k], 5 + k);
                    from += AwakenedRules.SIX_END[k];
                }
            }
            case "pistol" -> {
                for (int k = AwakenedRules.PISTOL_OPEN; k < LET; k += AwakenedRules.PISTOL_EVERY) {
                    double[] w = world(LucciScene.fist(true, LucciForm.X_HOLD, k - AwakenedRules.PISTOL_OPEN, true), 0.0);
                    FangArt.jab(this.sink, -ex, Math.min(3.1, w[1]) - ey, 1.7 - ez, 0, 0, 1, t - k, 5 + k);
                }
                FangArt.lance(this.sink, -ex, 2.9 - ey, 1.7 - ez, 0, 0, 1, t - LET - AwakenedRules.PISTOL_FINAL_AT, 6);
            }
            case "sonic" -> {
                double age = t - SONIC_LEFT;
                double y = LucciScene.foot(true, LucciForm.RANKYAKU_KICK, SONIC_LEFT)[1];
                FangArt.kick(this.sink, -ex, y - ey, 0.9 - ez, 0, 0, 1, age, 4);
                if (age >= 0.0 && t < SONIC_HIT + 4) {
                    double run = Math.min(14.5, AwakenedRules.SONIC_SPEED * age);
                    FangArt.sonic(this.sink, -ex, y - 0.06 * run - ey, 0.9 + run - ez, 0, 0, 1, 1, 0, 0, AwakenedRules.SONIC_WIDTH, run, age,
                        Math.max(0.0, (t - SONIC_HIT) / 4.0), 5);
                }
                FangArt.blast(this.sink, -ex, 1.4 - ey, 16.0 - ez, AwakenedRules.SONIC_RADIUS, t - SONIC_HIT, 6);
            }
            case "drive" -> {
                FangArt.dash(this.sink, -ex, 1.6 - ey, -ez, -ex, 1.6 - ey, 8.0 - ez, t - AwakenedRules.DRIVE_DASH, 3);
                for (int k : AwakenedRules.DRIVE_JABS) {
                    FangArt.cross(this.sink, -ex, AwakenedRules.driveHold(k, 1.8) + 1.2 - ey, 9.7 - ez, 0, 0, 1, 1.0, t - k, 5 + k);
                }
                for (int k : AwakenedRules.DRIVE_SIDES) {
                    FangArt.cross(this.sink, -ex, AwakenedRules.driveHold(k, 1.8) + 0.9 - ey, 9.7 - ez, 0, 0, 1, 1.6, t - k, 5 + k);
                }
                FangArt.doom(this.sink, -ex, 1.0 - ey, 9.7 - ez, 0, 1, t - AwakenedRules.DRIVE_SLAM, 9);
            }
            default -> {
            }
        }
    }

    private static InputStream open(String path) {
        return CatShots.class.getResourceAsStream(path);
    }

    /** The form itself onto the picture. */
    private void model(People.Canvas to) {
        if (this.form < 0) {
            return;
        }
        try {
            if (atlas == null) {
                try (InputStream in = open("/assets/hexhaki/textures/piece/lucci/atlas.png")) {
                    atlas = ImageIO.read(in);
                }
                for (String file : FILES) {
                    try (InputStream in = open("/assets/hexhaki/lucci/" + file + ".sry")) {
                        MODELS.put(file, DragonModel.read(in));
                    }
                }
            }
        } catch (java.io.IOException failure) {
            throw new IllegalStateException(failure);
        }
        DragonModel m = this.model = MODELS.get(FILES[this.form]);
        DragonPose p = this.pose = new DragonPose(m);
        if (this.form == 2) {
            p.rest();
            p.clip(m.clips.get("awaken"), (float) (this.acted / 20.0), false, 1.0F);
            p.solve();
        } else {
            LucciForm.Motion mo = new LucciForm.Motion();
            if (this.action == LucciForm.RUN) {
                mo.gaits[0] = 0.0F;
                mo.gaits[2] = 1.0F;
                mo.cycle = (float) (this.acted / 20.0 / 0.54 * LucciRules.POUNCE_SPEED / 0.6 % 1.0);
            } else if (this.hold >= 0) {
                mo.hold = this.hold;
                mo.holdTicks = (float) this.held;
                mo.holdWeight = 1.0F;
            } else if (this.action > LucciForm.IDLE) {
                mo.action = this.action;
                mo.actionTicks = (float) this.acted;
                mo.actionWeight = 1.0F;
            }
            LucciForm.pose(m, p, mo, (float) this.acted / 20.0F);
        }
        for (DragonModel.Part part : m.parts) {
            float[] pos = new float[part.vertices() * 3];
            float[] nrm = new float[part.vertices() * 3];
            p.skin(part, pos, nrm);
            for (int i = 0; i < part.quads.length; i += 4) {
                double[][] at = new double[4][];
                double[][] uv = new double[4][];
                for (int k = 0; k < 4; k++) {
                    int v = part.quads[i + k];
                    double[] q = place(pos[v * 3], pos[v * 3 + 1], pos[v * 3 + 2]);
                    at[k] = new double[] {q[0] + this.feet[0], q[1] + this.feet[1], q[2] + this.feet[2]};
                    uv[k] = new double[] {part.uv[v * 2], part.uv[v * 2 + 1]};
                }
                to.quad(at, uv, atlas, 0xFFFFFF, part.kind != DragonModel.GLOW);
            }
        }
    }
}
