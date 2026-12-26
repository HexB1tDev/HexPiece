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
import com.hexhaki.piece.allo.AlloArt;
import com.hexhaki.piece.allo.AlloForm;
import com.hexhaki.piece.allo.AlloRules;
import com.hexhaki.piece.allo.AlloScene;
import com.hexhaki.piece.dragon.DragonModel;
import com.hexhaki.piece.dragon.DragonPose;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.InputStream;
import javax.imageio.ImageIO;

/**
 * The Ryu Ryu no Mi's moves whole ({@link MoveScene}), its forms drawn from the baked models in the game's own pose: {@code DinoShots MOVE …},
 * MOVE one of shift (the change), bites, combo (the tail's return, the leap, the shake, the throw and its crash), calibur, roar, grow,
 * crush (the beast's bite and slam), twin, quake, stampede.
 */
public final class DinoShots extends MoveScene {
    public static void main(String[] args) throws Exception {
        run(args, DinoShots::new);
    }

    private static final int GRASS = 0x7FA05A;
    private static final int[] FIELD = AlloShots.meadow(512);
    private static BufferedImage atlas;
    private static BufferedImage skin;

    /** The form drawn: 0 the hybrid, 1 the beast, 2 the changes' rig (its phase), the clips over one another and where it stands. */
    private int form;
    private int phase;
    private int hold = -1;
    private double held;
    private int action = -1;
    private double acted;
    private double[] feet = {0.0, 0.0, 0.0};

    private void look(double ex, double ey, double ez, double ax, double ay, double az, double wide) {
        this.eye = new double[] {ex, ey, ez};
        this.at = new double[] {ax, ay, az};
        this.wide = wide;
    }

    private static double clamp(double v) {
        return Math.max(0.0, Math.min(1.0, v));
    }

    private void act(int form, int clip, double ticks) {
        this.form = form;
        this.action = clip;
        this.acted = ticks;
    }

    private void loop(int form, int clip, double ticks) {
        this.form = form;
        this.hold = clip;
        this.held = ticks;
    }

    /** Somebody held in the jaws of {@code clip}: their middle at the socket. */
    private void bitten(People.Body b, boolean beast, int clip, double ticks, boolean loops, double low) {
        double[] j = AlloScene.bite(beast, clip, ticks, loops);
        b.x = this.feet[0] - j[2];
        b.y = Math.max(0.0, this.feet[1] + j[1] - low);
        b.z = this.feet[2] + j[0];
        b.yaw = 90.0;
        b.base = new People.Frame().move(b.x, b.y + 0.9, b.z).turnDeg(1, 90.0).turnDeg(0, -80.0).move(0.0, -0.9, 0.0);
    }

    // the combo's beats
    private static final int RETURN = 12;
    private static final int UP = RETURN + AlloForm.RETURN_AT;
    private static final int GRAB = UP + 9;
    private static final int CATCH = GRAB + AlloForm.GRAB_AT;
    private static final int SHAKE = GRAB + 17;
    private static final int THROW = SHAKE + 19;
    private static final int LOOSE = THROW + AlloForm.THROW_AT;
    private static final int CRASH = LOOSE + 15;
    // the crush's
    private static final int SLAM = 21;
    // the charge's
    private static final int GO = 12;
    private static final int STOP = GO + 36;

    @Override
    void set(String move, int t) {
        this.clip = null;
        this.gone = true;
        switch (move) {
            case "shift" -> {
                this.form = 2;
                this.phase = AlloForm.SHIFT;
                this.acted = t;
                this.look(-5.5, 2.6, 7.0, 0.0, 1.9, 0.3, 50.0);
                if (t >= AlloForm.length(AlloForm.SHIFT)) {
                    this.act(0, AlloForm.IDLE, t);
                }
            }
            case "grow" -> {
                this.form = 2;
                this.phase = AlloForm.GROW;
                this.acted = t;
                this.look(-15.0, 5.0, 17.0, 0.0, 5.6, 1.0, 56.0);
                if (t >= AlloForm.length(AlloForm.GROW)) {
                    this.act(1, AlloForm.IDLE, t);
                }
            }
            case "bites" -> {
                int step = Math.min(3, t / 9);
                this.act(0, AlloForm.M1_1 + step, t - step * 9);
                this.look(-7.0, 3.2, 2.4, 0.2, 2.0, 1.8, 54.0);
                People.Body b = this.somebody(0.0, 3.2 + 0.25 * step, "marine_1", 180.0);
                thrown(b, 0.0, 1.0, t - 34, 0.7, 0.35);
            }
            case "combo" -> this.combo(t);
            case "calibur" -> {
                double[] p = AlloScene.path(AlloScene.CALIBUR, t);
                this.act(0, AlloForm.B_X_CALIBUR, t);
                this.feet = new double[] {-p[2], p[1], p[0]};
                double go = AlloScene.path(AlloScene.CALIBUR, AlloForm.CALIBUR_AT[0])[0];
                this.look(-8.5, 4.4, go - 2.6, 0.0, 1.6, go + 1.4, 58.0);
                People.Body b = this.somebody(0.0, go + 2.2, "marine_1", 180.0);
                if (t >= AlloForm.CALIBUR_AT[2]) {
                    double down = clamp((t - AlloForm.CALIBUR_AT[2]) / 3.0);
                    b.base = new People.Frame().move(b.x, 0.12, b.z).turnDeg(1, -180.0).turnDeg(0, -88.0 * down);
                }
            }
            case "roar" -> {
                this.act(0, AlloForm.V_ROAR, t);
                this.look(-10.5, 4.0, -3.4, 0.0, 2.0, 6.5, 60.0);
                for (int k = 0; k < 3; k++) {
                    double x = k * 2.6 - 2.6;
                    People.Body b = this.somebody(x, 7.0 + k % 2, "marine_" + (1 + k % 2), 180.0);
                    double l = Math.hypot(b.x, b.z);
                    thrown(b, b.x / l, b.z / l, t - AlloForm.ROAR_AT - 3, 0.55, 0.38);
                }
            }
            case "crush" -> {
                if (t < SLAM) {
                    this.act(1, AlloForm.X_BITE, t);
                } else {
                    this.act(1, AlloForm.X_SLAM, t - SLAM);
                }
                this.feet[2] = 3.5 * clamp((t - 2) / 7.0);
                this.look(-17.0, 6.6, 4.0, 0.0, 3.8, 9.0, 60.0);
                People.Body b = this.somebody(0.0, 11.5, "marine_1", 180.0);
                if (t >= SLAM + AlloForm.SLAM_AT) {
                    double[] j = AlloScene.bite(true, AlloForm.X_SLAM, AlloForm.SLAM_AT, false);
                    b.z = this.feet[2] + j[0];
                    b.base = new People.Frame().move(b.x, 0.12, b.z).turnDeg(1, 90.0).turnDeg(0, -88.0);
                } else if (t >= SLAM) {
                    this.bitten(b, true, AlloForm.X_SLAM, t - SLAM, false, 1.4);
                } else if (t >= AlloForm.BITE_AT) {
                    this.bitten(b, true, AlloForm.X_BITE, t, false, 1.4);
                }
                for (int k = 0; k < 2; k++) {
                    People.Body o = this.somebody(k == 0 ? -3.2 : 3.0, 13.6, "marine_2", 180.0);
                    double dz = o.z - 11.5;
                    double l = Math.hypot(o.x, dz);
                    thrown(o, o.x / l, dz / l, t - SLAM - AlloForm.SLAM_AT, 0.6, 0.4);
                }
            }
            case "twin" -> {
                this.act(1, AlloForm.C_DOUBLE, t);
                this.look(-19.0, 9.5, -12.0, 0.0, 2.4, 2.0, 62.0);
                for (int k = 0; k < 5; k++) {
                    double a = k * 1.2566;
                    double out = 8.0 + k % 2;
                    People.Body b = this.somebody(Math.sin(a) * out, Math.cos(a) * out, "marine_" + (1 + k % 2), 180.0 - Math.toDegrees(a));
                    thrown(b, Math.sin(a), Math.cos(a), t - AlloForm.DOUBLE_AT[0], 0.75, 0.42);
                }
            }
            case "quake" -> {
                if (t < 15) {
                    this.act(1, AlloForm.V_INHALE, t);
                } else if (t < QUAKE) {
                    this.loop(1, AlloForm.V_CHARGE, t - 15);
                } else {
                    this.act(1, AlloForm.V_ROAR, t - QUAKE + AlloForm.ROAR_AT);
                }
                this.look(-23.0, 11.0, 19.0, 0.0, 2.6, 2.0, 62.0);
                for (int k = 0; k < 6; k++) {
                    double a = k * 1.0472 + 0.4;
                    double out = 8.5 + k % 3 * 2.0;
                    People.Body b = this.somebody(Math.sin(a) * out, Math.cos(a) * out, "marine_" + (1 + k % 2), 180.0 - Math.toDegrees(a));
                    thrown(b, Math.sin(a), Math.cos(a), t - QUAKE - out / AlloArt.QUAKE_SPEED, 0.7, 0.42);
                }
            }
            case "stampede" -> {
                double went = AlloRules.STAMPEDE_SPEED * Math.max(0, Math.min(t, STOP) - GO);
                this.feet = new double[] {0.0, 0.0, went};
                if (t < GO) {
                    this.act(1, AlloForm.B_WINDUP, t);
                } else if (t < STOP) {
                    this.loop(1, AlloForm.STAMPEDE, t - GO);
                } else {
                    this.act(1, AlloForm.B_TOSS, t - STOP);
                }
                this.look(-17.0, 7.0, 6.0 + went * 0.96, 0.0, 3.4, 5.0 + went, 62.0);
                People.Body b = this.somebody(0.3, 21.0, "marine_1", 180.0);
                double[] o = AlloScene.bite(true, AlloForm.STAMPEDE, Math.max(0, t - GO), true);
                if (t >= STOP + AlloForm.TOSS_AT) {
                    double[] j = AlloScene.bite(true, AlloForm.B_TOSS, AlloForm.TOSS_AT, false);
                    b.z = went + j[0];
                    thrown(b, 0.0, 1.0, t - STOP - AlloForm.TOSS_AT, 0.3, 1.5);
                    b.base = new People.Frame().move(b.x, Math.max(0.0, j[1] - 3.0) + b.y, b.z).turnDeg(1, -b.yaw)
                        .turnDeg(0, -Math.min(90.0, (t - STOP - AlloForm.TOSS_AT) * 15.0)).turnDeg(1, b.yaw);
                } else if (t >= STOP) {
                    this.bitten(b, true, AlloForm.B_TOSS, t - STOP, false, 3.0);
                } else if (t >= GO && went + o[0] + 0.6 > b.z) {
                    this.bitten(b, true, AlloForm.STAMPEDE, t - GO, true, 3.2);
                }
            }
            default -> throw new IllegalArgumentException(move);
        }
    }

    private static final int QUAKE = 26;

    private double high(int t) {
        double y = 0.0;
        double v = AlloRules.LAUNCH_UP;
        for (int k = UP; k < t; k++) {
            y = Math.max(0.0, y + v);
            v = (v - 0.08) * 0.98;
        }
        return y;
    }

    private void combo(int t) {
        this.look(-9.0, 4.0, 0.2, 0.0, 3.2, 5.2, 62.0);
        People.Body b = this.somebody(0.0, 3.0, "marine_1", 180.0);
        People.Body o = this.somebody(0.3, 13.5, "marine_2", 180.0);
        double[] jaw = AlloScene.bite(false, AlloForm.X_GRAB, AlloForm.GRAB_AT, false);
        double top = this.high(CATCH);
        double rise = Math.max(0.0, top + 0.9 - jaw[1]);
        if (t < RETURN) {
            this.act(0, AlloForm.C_SWEEP, t + 4);
        } else if (t < GRAB) {
            this.act(0, AlloForm.C_RETURN, t - RETURN);
            b.y = this.high(t);
        } else {
            double up = clamp((t - GRAB - 1) / (AlloForm.GRAB_AT - 1.0));
            double y = rise * up;
            double v = 0.0;
            for (int k = CATCH; k < t; k++) {
                v = AlloRules.falling(v, y <= 0.0);
                y = Math.max(0.0, y + v);
            }
            this.feet[1] = y;
            this.feet[2] = (b.z - jaw[0]) * up;
            if (t < CATCH) {
                b.y = this.high(t);
            }
            if (t < SHAKE) {
                this.act(0, AlloForm.X_GRAB, t - GRAB);
                if (t >= CATCH) {
                    this.bitten(b, false, AlloForm.X_GRAB, t - GRAB, false, 0.9);
                }
            } else if (t < THROW) {
                this.act(0, AlloForm.X_SHAKE, t - SHAKE);
                this.bitten(b, false, AlloForm.X_SHAKE, t - SHAKE, false, 0.9);
            } else {
                this.act(0, AlloForm.X_THROW, t - THROW);
                if (t < LOOSE) {
                    this.bitten(b, false, AlloForm.X_THROW, t - THROW, false, 0.9);
                } else {
                    double[] j = AlloScene.bite(false, AlloForm.X_THROW, AlloForm.THROW_AT, false);
                    double u = Math.min(1.0, (t - LOOSE) / (double) (CRASH - LOOSE));
                    b.z = this.feet[2] + j[0] + 10.5 * u;
                    b.y = Math.max(0.1, (j[1] - 0.9) * (1.0 - u) + 4.0 * u * (1.0 - u) * 1.3);
                    b.base = new People.Frame().move(b.x, b.y + 0.4 * (1.0 - u), b.z).turnDeg(0, -80.0);
                    thrown(o, 0.3, 0.95, t - CRASH + 1, 0.6, 0.35);
                }
            }
        }
    }

    @Override
    void effects(String move, int t, People.Canvas to) {
        this.model(to);
        double ex = this.eye[0];
        double ey = this.eye[1];
        double ez = this.eye[2];
        switch (move) {
            case "shift" -> {
                AlloArt.kick(this.sink, -ex, -ey, -ez, 2.6, GRASS, t - AlloForm.SHIFT_BURST, 3);
                AlloArt.howl(this.sink, -ex, 3.2 - ey, 0.8 - ez, 0, 0, 1, 2.5, t - AlloForm.SHIFT_ROAR, 5);
            }
            case "grow" -> {
                AlloArt.kick(this.sink, -ex, -ey, -ez, 6.0, GRASS, t - AlloForm.GROW_BURST, 3);
                AlloArt.slam(this.sink, -ex, -ey, -ez, AlloRules.BURST, 0.8, t - AlloForm.GROW_BURST, 12, null, FIELD);
                AlloArt.howl(this.sink, -ex, 8.0 - ey, 4.0 - ez, 0, 0, 1, 6.0, t - AlloForm.GROW_ROAR, 5);
            }
            case "bites" -> {
                for (int k = 0; k < 4; k++) {
                    int at = k * 9 + AlloForm.BITES[k];
                    double[] j = AlloScene.bite(false, AlloForm.M1_1 + k, AlloForm.BITES[k], false);
                    AlloArt.bite(this.sink, -j[2] - ex, j[1] - ey, j[0] - ez, 0, 1, AlloRules.HYBRID_JAWS, t - at, k);
                    AlloArt.impact(this.sink, -ex, 1.1 - ey, 3.0 + 0.25 * k - ez, 0, 0, 1, k == 3 ? 1.4 : 0.8, t - at, k);
                }
            }
            case "combo" -> {
                AlloArt.sweep(this.sink, -ex, -ey, -ez, 0, 1, AlloRules.HYBRID_SWEEP_RADIUS, 0.7, false, false, GRASS, t - AlloForm.SWEEP_AT + 4, 5);
                AlloArt.sweep(this.sink, -ex, -ey, -ez, 0, 1, AlloRules.RETURN_REACH, 1.0, true, false, GRASS, t - UP, 6);
                AlloArt.impact(this.sink, -ex, 1.2 - ey, 3.0 - ez, 0, 1, 0, 1.4, t - UP, 7);
                AlloArt.kick(this.sink, -ex, -ey, -ez, 2.0, GRASS, t - GRAB, 8);
                double[] j = AlloScene.bite(false, AlloForm.X_GRAB, AlloForm.GRAB_AT, false);
                double up = Math.max(0.0, this.high(CATCH) + 0.9 - j[1]);
                AlloArt.bite(this.sink, -ex, up + j[1] - ey, 3.0 - ez, 0, 1, AlloRules.HYBRID_JAWS * 1.15, t - CATCH, 9);
                double[] j2 = AlloScene.bite(false, AlloForm.X_THROW, AlloForm.THROW_AT, false);
                AlloArt.impact(this.sink, -ex, j2[1] - ey, 3.0 - j[0] + j2[0] - ez, 0, 0, 1, 1.4, t - LOOSE, 10);
                AlloArt.slam(this.sink, -ex, -ey, 3.0 - j[0] + j2[0] + 10.5 - ez, AlloRules.CRASH_RADIUS, 0.35, t - CRASH, 11, null, FIELD);
            }
            case "calibur" -> {
                for (int k = 0; k < 3; k++) {
                    double[] p = AlloScene.path(AlloScene.CALIBUR, AlloForm.CALIBUR_AT[k]);
                    boolean last = k == 2;
                    AlloArt.claw(this.sink, -p[2] - ex, (last ? 2.0 : 2.4) + p[1] - ey, p[0] + (last ? 2.0 : 1.8) - ez, 0, 0, 1,
                        k == 0 ? 40 : k == 1 ? 140 : 90, AlloRules.CALIBUR_CLAW, 1.0, t - AlloForm.CALIBUR_AT[k], 3 + k);
                }
                double go = AlloScene.path(AlloScene.CALIBUR, AlloForm.CALIBUR_AT[0])[0];
                AlloArt.kick(this.sink, -ex, -ey, -ez, 1.2, GRASS, t, 8);
                AlloArt.scar(this.sink, -ex, -ey, go + 2.2 - ez, Math.PI * 0.5, AlloRules.CALIBUR_SCAR, 1.0, t - AlloForm.CALIBUR_AT[2], 9, null, null, FIELD);
            }
            case "roar" -> {
                double[] j = AlloScene.bite(false, AlloForm.V_ROAR, AlloForm.ROAR_AT, false);
                AlloArt.roar(this.sink, -j[2] - ex, j[1] - ey, j[0] - ez, 0, 0, 1, AlloRules.roarReach(1.0), AlloRules.ROAR_HALF, 1.0,
                    AlloRules.ROAR_SUSTAIN_CHARGED, t - AlloForm.ROAR_AT, 7);
            }
            case "crush" -> {
                double[] j = AlloScene.bite(true, AlloForm.X_BITE, AlloForm.BITE_AT, false);
                AlloArt.bite(this.sink, -j[2] - ex, j[1] - ey, 3.5 + j[0] - ez, 0, 1, AlloRules.BEAST_JAWS * 1.15, t - AlloForm.BITE_AT, 4);
                double[] s = AlloScene.bite(true, AlloForm.X_SLAM, AlloForm.SLAM_AT, false);
                AlloArt.slam(this.sink, -s[2] - ex, -ey, 3.5 + s[0] - ez, AlloRules.BEAST_SLAM_RADIUS, 0.9, t - SLAM - AlloForm.SLAM_AT, 12, null, FIELD);
            }
            case "twin" -> {
                for (int k = 0; k < 2; k++) {
                    AlloArt.sweep(this.sink, -ex, -ey, -ez, 0, 1, AlloRules.BEAST_SWEEP_RADIUS, AlloRules.TWIN_HEIGHT[k], false, k == 1, GRASS, t - AlloForm.DOUBLE_AT[k], 5 + k);
                }
            }
            case "quake" -> AlloArt.quake(this.sink, -ex, -ey, -ez, AlloRules.beastRoarRadius(1.0), 1.0, AlloRules.ROAR_SUSTAIN_CHARGED, t - QUAKE, 8,
                null, FIELD);
            case "stampede" -> {
                AlloArt.kick(this.sink, -ex, -ey, -ez, 4.0, GRASS, t, 3);
                for (int k = 0; GO + k * AlloRules.STOMP_EVERY < STOP; k++) {
                    int at = GO + k * AlloRules.STOMP_EVERY;
                    boolean first = k % 2 == 0;
                    double[] f = AlloScene.foot(AlloForm.STAMPEDE, first ? 0.0 : AlloRules.STOMP_EVERY, first);
                    AlloArt.stomp(this.sink, -f[2] - ex, -ey, AlloRules.STAMPEDE_SPEED * (at - GO) + f[0] + 0.5 - ez, AlloRules.STOMP, t - at, 20 + k,
                        null, FIELD);
                }
                double power = clamp((t - GO) / 4.0) * clamp((STOP + 4 - t) / 4.0);
                if (power > 0.0) {
                    double[] j = AlloScene.bite(true, AlloForm.STAMPEDE, Math.max(0, t - GO), true);
                    AlloArt.bow(this.sink, -ex, j[1] - 0.8 - ey, this.feet[2] + j[0] + 1.0 - ez, 0, 1, AlloRules.BOW, power, t, 16);
                }
                double[] j = AlloScene.bite(true, AlloForm.STAMPEDE, 0, true);
                AlloArt.impact(this.sink, -ex, 1.4 - ey, 21.0 - ez, 0, 0, 1, 2.6, t - GO - Math.ceil((21.0 - j[0] - 0.6) / AlloRules.STAMPEDE_SPEED), 17);
            }
            default -> {
            }
        }
    }

    private static BufferedImage read(String path) {
        try (InputStream in = DinoShots.class.getResourceAsStream(path)) {
            return ImageIO.read(in);
        } catch (java.io.IOException failure) {
            throw new IllegalStateException(path, failure);
        }
    }

    /** The form itself, its skin and the stand-in's, onto the picture. */
    private void model(People.Canvas to) {
        try {
            if (atlas == null) {
                atlas = read("/assets/hexhaki/textures/piece/allo/atlas.png");
                skin = ImageIO.read(new File("art/user_skin.png"));
            }
        } catch (java.io.IOException failure) {
            throw new IllegalStateException(failure);
        }
        DragonModel m = AlloScene.model(this.form == 2 ? AlloScene.SHIFT : this.form == 1 ? AlloScene.BEAST : AlloScene.HYBRID);
        DragonPose pose = new DragonPose(m);
        if (this.form == 2) {
            AlloForm.shift(m, pose, this.phase, (float) this.acted);
        } else {
            boolean beast = this.form == 1;
            AlloForm.Motion mo = new AlloForm.Motion();
            if (this.hold >= 0) {
                mo.hold = this.hold;
                mo.holdTicks = (float) this.held;
                mo.holdWeight = 1.0F;
            } else if (this.action > AlloForm.IDLE) {
                mo.action = this.action;
                mo.actionTicks = (float) this.acted;
                mo.actionWeight = AlloForm.actionWeight(this.action, (float) this.acted, beast);
            }
            AlloForm.pose(m, pose, mo, (float) this.acted / 20.0F);
        }
        for (DragonModel.Part part : m.parts) {
            boolean stand = part.name.startsWith("p_");
            if (stand && !AlloPreview.wears(part.name)) {
                continue;
            }
            float[] pos = new float[part.vertices() * 3];
            float[] nrm = new float[part.vertices() * 3];
            pose.skin(part, pos, nrm);
            for (int i = 0; i < part.quads.length; i += 4) {
                double[][] p = new double[4][];
                double[][] uv = new double[4][];
                for (int k = 0; k < 4; k++) {
                    int v = part.quads[i + k];
                    double[] q = AlloPreview.place(pos[v * 3], pos[v * 3 + 1], pos[v * 3 + 2]);
                    p[k] = new double[] {q[0] + this.feet[0], q[1] + this.feet[1], q[2] + this.feet[2]};
                    uv[k] = new double[] {part.uv[v * 2], part.uv[v * 2 + 1]};
                }
                to.quad(p, uv, stand ? skin : atlas, 0xFFFFFF, part.kind != DragonModel.GLOW);
            }
        }
    }
}
