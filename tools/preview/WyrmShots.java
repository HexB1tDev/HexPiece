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
import com.hexhaki.piece.dragon.DragonForm;
import com.hexhaki.piece.dragon.DragonModel;
import com.hexhaki.piece.dragon.DragonPose;
import com.hexhaki.piece.dragon.DragonSight;
import com.hexhaki.piece.dragon.UoFire;
import com.hexhaki.piece.dragon.UoRules;
import com.hexhaki.piece.dragon.WyrmArt;
import com.hexhaki.piece.gura.QuakeArt;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import javax.imageio.ImageIO;

/**
 * The Uo Uo no Mi's moves whole ({@link MoveScene}), the dragon drawn from its baked model in the game's own pose ({@link DragonForm}):
 * {@code WyrmShots MOVE OUT/ WxH FROM-TO:STEP}; the human's: air, breath, wind, windfire, embers; the change: form, unform; the dragon's:
 * flame, wallflame, blast, bite; its player's own view (dragon/DragonSight, the crosshair the middle of the picture): sight (its fire from
 * foe to foe, near and far), sightblast (the charge and the beam), and stills to judge by: still_FLIGHT_PITCH_HEIGHT.
 */
public final class WyrmShots extends MoveScene {
    public static void main(String[] args) throws Exception {
        run(args, WyrmShots::new);
    }

    /** The dragon's change and how far into it (seconds), its flight, its jaw and bite, its look down (degrees). */
    private int phase;
    private float seconds;
    private float flight;
    private float mouth;
    private float bite = -1.0F;
    private float look;
    /** Which way it faces, and whether this is its own player's view: the camera's own place then. */
    private float turn;
    private boolean own;
    /** What its player aims at. */
    private double[] target;
    /** The inside of its mouth and the mouth's way, as last drawn. */
    private double[] jaws;

    private static DragonModel model;
    private static DragonForm.Shape shape;
    private static BufferedImage atlas;

    private void look(double ex, double ey, double ez, double ax, double ay, double az, double wide) {
        this.eye = new double[] {ex, ey, ez};
        this.at = new double[] {ax, ay, az};
        this.wide = wide;
    }

    private static double clamp(double v) {
        return Math.max(0.0, Math.min(1.0, v));
    }

    private void dragon(double at) {
        this.phase = DragonForm.DRAGON;
        this.seconds = 3.0F + (float) at / 20.0F;
        this.gone = true;
    }

    @Override
    void set(String move, int t) {
        this.clip = null;
        this.tick = t;
        this.phase = DragonForm.HUMAN;
        this.mouth = 0.0F;
        this.bite = -1.0F;
        this.flight = 0.0F;
        this.look = 0.0F;
        switch (move) {
            case "air" -> {
                this.look(-7.5, 3.4, -3.0, 0.6, 1.3, 6.0, 60.0);
                this.clip = "uo_air_pressure";
                People.Body b = this.somebody(0.4, 11.0, "marine_1", 180.0);
                if (t < 14) {
                    b.z += 0.35 * clamp((t - 7) / 2.0) + 0.35 * clamp((t - 10) / 2.0);
                } else {
                    thrown(b, 0.1, 1.0, t - 14, 1.0, 0.5);
                }
            }
            case "breath" -> {
                this.look(-10.5, 4.4, -3.0, 0.4, 1.4, 8.6, 62.0);
                this.clip = "uo_blast_breath";
                this.wall = 24.0;
                People.Body b = this.somebody(0.4, 13.0, "marine_1", 180.0);
                thrown(b, 0.1, 1.0, t - 12, 0.5, 0.3);
            }
            case "wind", "windfire" -> {
                double z = 0.55 * Math.max(0, Math.min(t, WIND_END) - 8);
                this.look(-15.0, 7.5, -6.0 + z * 0.5, 0.0, 4.0, 4.0 + z * 0.8, 62.0);
                this.clip = t < 30 || move.equals("wind") ? "uo_wind_force" : "uo_blast_breath";
                this.tick = move.equals("windfire") && t >= 30 ? t - 30 : t;
                People.Body b = this.somebody(0.4, 9.0, "marine_1", 180.0);
                int up = t - 21;
                if (up > 0) {
                    double at = Math.min(up, WIND_END - 21);
                    double a = -at * UoRules.WIND_SPIN;
                    double h = Math.min(7.5, at * UoRules.WIND_RISE);
                    double r = UoRules.windRadius(h) * 0.8;
                    b.x = Math.cos(a) * r;
                    b.z = 2.5 + z + Math.sin(a) * r;
                    b.y = h;
                    b.yaw = Math.toDegrees(a);
                    if (t > WIND_END) {
                        thrown(b, Math.cos(a), Math.sin(a), t - WIND_END, 1.0, 0.5);
                    }
                }
            }
            case "embers" -> {
                this.look(-19.0, 9.0, -14.0, 0.0, 4.0, 1.0, 66.0);
                this.clip = "uo_embers";
                this.somebody(6.0 - 0.12 * Math.min(t, 40), 7.0, "marine_1", 200.0);
                this.somebody(-7.0, 5.0, "marine_2", 140.0);
                this.somebody(3.0, -9.0, "marine_1", 10.0);
            }
            case "form", "unform" -> {
                this.look(-26.0, 12.0, 20.0, 0.0, 6.0, -6.0, 62.0);
                this.phase = move.equals("form") ? t >= DragonForm.FORM_TICKS ? DragonForm.DRAGON : DragonForm.FORMING
                    : t >= DragonForm.UNFORM_TICKS ? DragonForm.HUMAN : DragonForm.UNFORMING;
                this.seconds = this.phase == DragonForm.DRAGON ? (t - DragonForm.FORM_TICKS) / 20.0F : t / 20.0F;
                this.gone = this.phase != DragonForm.HUMAN && DragonForm.humanHidden(this.phase, this.seconds);
            }
            case "flame", "wallflame" -> {
                this.dragon(t);
                this.look(-24.0, 12.0, -6.0, 0.0, 6.0, 16.0, 62.0);
                this.mouth = DragonForm.smooth(t / 4.0F) * (t > 44 ? 1.0F - DragonForm.smooth((t - 44) / 6.0F) : 1.0F);
                this.look = 12.0F;
                if (move.equals("wallflame")) {
                    this.wall = 22.0;
                } else {
                    this.somebody(-1.0, 24.0, "marine_1", 180.0);
                    this.somebody(2.0, 26.0, "marine_2", 180.0);
                }
            }
            case "blast" -> {
                this.dragon(t);
                this.look(-34.0, 17.0, -12.0, 0.0, 8.0, 26.0, 66.0);
                this.mouth = t < 60 ? 0.6F + 0.4F * DragonForm.smooth(t / 30.0F) : 1.0F - DragonForm.smooth((t - 130 + 4) / 6.0F);
                this.look = 6.0F;
                this.wall = 56.0;
            }
            case "bite" -> {
                this.dragon(t);
                double z = 9.0 * clamp(t / 7.0) + 0.35 * clamp((t - 7) / 30.0) * 30.0;
                this.look(-17.0, 11.0, -2.0 + z * 0.8, 0.0, 6.5, 7.0 + z * 0.9, 58.0);
                this.me = new double[] {0.0, 0.0, z};
                this.bite = t <= 14 ? t / 14.0F : -1.0F;
                this.mouth = (float) (t < SPIT ? 0.3 * clamp((t - 9) / 3.0) : clamp((t - SPIT) / 2.0) * (1.0 - clamp((t - SPIT - 8) / 6.0)));
                this.flight = 0.5F;
                People.Body b = this.somebody(0.4, 12.6, "marine_1", 180.0);
                b.y = 6.2;
                this.held = b;
                if (t >= SPIT) {
                    b.y = 7.0;
                    b.z = z + 3.6;
                    thrown(b, 0.0, 1.0, t - SPIT, UoRules.SPIT_SPEED, 0.4);
                }
            }
            case "sight", "oldsight" -> {
                this.dragon(t);
                this.me = new double[] {0.0, 9.0 + Math.sin(t * 0.12) * 0.5, 0.0};
                // from one foe to the next, each held a while
                double[][] foes = {{-9.0, 1.0, 34.0}, {8.0, 1.0, 22.0}, {-3.0, 1.0, 13.0}, {3.0, 11.0, 48.0}};
                String[] who = {"marine_1", "marine_2", "pirate_3", "marine_1"};
                for (int i = 0; i < foes.length; i++) {
                    People.Body b = this.somebody(foes[i][0], foes[i][2], who[i], 180.0);
                    b.y = foes[i][1] - 1.0;
                }
                int each = 30;
                int i = Math.min(foes.length - 1, t / each);
                double k = i == 0 ? 1.0 : DragonForm.smooth((t - i * each) / 9.0F);
                double[] a = foes[Math.max(0, i - 1)];
                this.target = new double[] {a[0] + (foes[i][0] - a[0]) * k, a[1] + (foes[i][1] - a[1]) * k, a[2] + (foes[i][2] - a[2]) * k};
                this.mouth = (float) clamp((t - 6) / 4.0);
                this.watch(move.startsWith("old"));
            }
            case "sightblast", "oldsightblast" -> {
                this.dragon(t);
                this.me = new double[] {0.0, 12.0, 0.0};
                this.somebody(6.0, 44.0, "marine_1", 180.0);
                this.somebody(8.0, 46.0, "marine_2", 180.0);
                double k = DragonForm.smooth(t / 50.0F);
                this.target = new double[] {-14.0 + 21.0 * k, 0.4, 36.0 + 9.0 * k};
                this.mouth = t < 60 ? 0.6F + 0.4F * DragonForm.smooth(t / 30.0F) : 1.0F - DragonForm.smooth((t - 130 + 4) / 6.0F);
                this.watch(move.startsWith("old"));
            }
            default -> {
                if (!move.contains("still_")) {
                    throw new IllegalArgumentException(move);
                }
                String[] by = move.split("_");
                this.dragon(t);
                this.flight = Float.parseFloat(by[1]);
                this.me = new double[] {0.0, Double.parseDouble(by[3]), 0.0};
                for (int i = 0; i < 6; i++) {
                    this.somebody(-10.0 + 4.0 * i, 16.0 + 7.0 * i, i % 2 == 0 ? "marine_1" : "marine_2", 180.0);
                }
                this.target = null;
                this.look = Float.parseFloat(by[2]);
                this.watch(move.startsWith("old"));
            }
        }
        if (this.phase != DragonForm.HUMAN) {
            this.pose();
            if (move.equals("bite") && t >= 7 && t < SPIT) {
                this.held.x = this.jaws[0] + this.jaws[3];
                this.held.y = this.jaws[1] + this.jaws[4] - 0.95;
                this.held.z = this.jaws[2] + this.jaws[5];
            }
        }
    }

    /** Its player's own view: the look that puts the crosshair on what they aim at, and the camera there ({@code old}: over the right shoulder). */
    private void watch(boolean old) {
        this.own = !old;
        this.wide = 70.0;
        double pitch = Math.toRadians(this.look);
        double[] dir = {0.0, -Math.sin(pitch), Math.cos(pitch)};
        double[] from = this.stand(dir, old);
        for (int i = 0; this.target != null && i < 200; i++) {
            double l = 0.0;
            double[] to = new double[3];
            for (int k = 0; k < 3; k++) {
                to[k] = this.target[k] - (old ? this.me[k] + (k == 1 ? 1.62 : 0.0) : from[k]);
                l += to[k] * to[k];
            }
            double n = 0.0;
            for (int k = 0; k < 3; k++) {
                dir[k] += (to[k] / Math.sqrt(l) - dir[k]) * 0.3;
                n += dir[k] * dir[k];
            }
            for (int k = 0; k < 3; k++) {
                dir[k] /= Math.sqrt(n);
            }
            from = this.stand(dir, old);
        }
        this.look = (float) Math.toDegrees(Math.asin(-dir[1]));
        this.turn = (float) Math.toDegrees(Math.atan2(-dir[0], dir[2]));
        this.eye = from;
        this.at = this.target != null ? this.target : new double[] {from[0] + dir[0], from[1] + dir[1], from[2] + dir[2]};
        if (old && this.target == null) {
            for (int k = 0; k < 3; k++) {
                this.at[k] = this.me[k] + (k == 1 ? 1.62 : 0.0) + dir[k] * 40.0;
            }
        }
    }

    /** Where the camera stands for the look {@code dir}, kept over the ground. */
    private double[] stand(double[] dir, boolean old) {
        if (old) {
            double flat = Math.max(1.0E-6, Math.hypot(dir[0], dir[2]));
            return new double[] {this.me[0] - dir[2] / flat * 6.0 - dir[0] * 15.0, Math.max(0.4, this.me[1] + 6.62 - dir[1] * 15.0),
                this.me[2] + dir[0] / flat * 6.0 - dir[2] * 15.0};
        }
        double[] p = new double[6];
        DragonSight.place(dir[0], dir[1], dir[2], Math.toDegrees(Math.atan2(-dir[0], dir[2])), p);
        return new double[] {this.me[0] + p[0] + p[3], this.me[1] + p[1] + p[4], this.me[2] + p[2] + p[5]};
    }

    /** The one in the jaws. */
    private People.Body held;
    private DragonPose posed;
    private final float[] place = new float[12];

    /** The tick the filmed tornado bursts at, the one its fire reaches it at, and the one the jaws spit whom they hold. */
    private static final int WIND_END = 52;
    private static final int WIND_LIT = 40;
    private static final int SPIT = 34;
    private static final int[] GRASS = {0x7FA850, 0x8A6444, 0x78A04B, 0x7E5A3C};

    /** Where the fire leaves from and goes: straight on from the mouth. */
    private UoFire.Aim aim(double dx, double dy, double dz) {
        double l = Math.sqrt(dx * dx + dy * dy + dz * dz);
        return (ago, out) -> {
            out[0] = this.jaws[0] - this.eye[0];
            out[1] = this.jaws[1] - this.eye[1];
            out[2] = this.jaws[2] - this.eye[2];
            out[3] = dx / l;
            out[4] = dy / l;
            out[5] = dz / l;
            out[6] = this.jaws[3];
            out[7] = this.jaws[4];
            out[8] = this.jaws[5];
        };
    }

    @Override
    void effects(String move, int t, People.Canvas to) {
        double ex = this.eye[0];
        double ey = this.eye[1];
        double ez = this.eye[2];
        if (this.phase != DragonForm.HUMAN) {
            this.model(to);
        } else {
            this.jaws = new double[] {0.0, 1.5, 0.5, 0.0, 0.0, 1.0};
        }
        switch (move) {
            case "air" -> {
                for (int k = 0; k < 3; k++) {
                    double age = t - UoRules.AIR_BEATS[k] - 0.6;
                    if (age < 0) {
                        continue;
                    }
                    double hit = 2.3 + 0.1 * k;
                    if (age <= hit) {
                        WyrmArt.gale(this.sink, 0.35 - ex, 1.3 - ey, 0.9 + 4.2 * age - ez, 0, 0, 4.2, UoRules.AIR_SIZE[k], age, 4.2 * age, k);
                    } else {
                        WyrmArt.gust(this.sink, 0.35 - ex, 1.3 - ey, 0.9 + 4.2 * hit - ez, 0, 0, 1, UoRules.AIR_RADIUS[k], age - hit, k);
                    }
                }
            }
            case "breath" -> {
                double age = t - 11;
                if (age >= 0) {
                    WyrmArt.beam(this.sink, this.aim(0, 0, 1), age, 30, 1.4, this.wall - 0.5, 3);
                    this.boom(0.0, 1.5, this.wall, 4.1 * 0.8, age - 1, false, 4);
                    this.boom(0.0, 1.5, this.wall, 4.0 * 0.9, age - 31, true, 5);
                }
            }
            case "wind", "windfire" -> {
                double age = t - 8;
                double z = 2.5 + 0.55 * (Math.min(t, WIND_END) - 8);
                double lit = move.equals("windfire") ? clamp((t - WIND_LIT) / 5.0) : 0.0;
                if (age >= 0 && t < WIND_END) {
                    WyrmArt.cyclone(this.sink, -ex, -ey, z - ez, age, UoRules.windShare(age, 60.0), lit, 0x7E8A52, 4);
                } else if (t >= WIND_END) {
                    WyrmArt.unwound(this.sink, -ex, -ey, z - ez, lit > 0 ? UoRules.WIND_FIRE_BURST : UoRules.WIND_BURST, t - WIND_END, lit, 4);
                    if (lit > 0) {
                        this.boom(0.0, 1.4, z, UoRules.WIND_FIRE_BURST * 0.7, t - WIND_END, true, 6);
                    }
                }
                if (move.equals("windfire") && t >= 37 && t < 52) {
                    WyrmArt.beam(this.sink, this.aim(0, 0, 1), t - 37, 15, 1.4, 40.0, 3);
                }
            }
            case "embers" -> {
                double[][] land = {{1.4, 0, 7}, {-7, 0, 5}, {3, 0, -9}, {1.8, 0, 7.4}, {-7.3, 0, 4.6}, {2.6, 0, -8.6}, {-9, 0, -4}, {10, 0, -2}, {0, 0, 12}, {-3, 0, 9}};
                for (int i = 0; i < land.length; i++) {
                    double age = t - 10 - i / 2;
                    if (age < 0) {
                        continue;
                    }
                    double a = i * 2.4;
                    double[] from = {0, 1.7, 0.3};
                    double[] apex = {Math.cos(a) * 4.0, 11.0 + i % 3, Math.sin(a) * 4.0};
                    int rise = UoRules.EMBER_RISE + i % 4;
                    int fall = UoRules.EMBER_FALL + i % 3;
                    double over = UoRules.landing(rise, fall);
                    if (age <= over) {
                        double[] p = UoRules.ember(from, apex, land[i], rise, fall, age, new double[3]);
                        double[] q = UoRules.ember(from, apex, land[i], rise, fall, Math.max(0.0, age - 1.0), new double[3]);
                        WyrmArt.comet(this.sink, p[0] - ex, p[1] - ey, p[2] - ez, p[0] - q[0], p[1] - q[1] + 1.0E-3, p[2] - q[2], 0.55, age, age * 1.2, i);
                    } else {
                        this.boom(land[i][0], 0.4, land[i][2], UoRules.EMBER_RADIUS * 0.8, age - over, true, 30 + i);
                    }
                }
            }
            case "form" -> {
                if (t < UoRules.FORM_WIND) {
                    WyrmArt.cyclone(this.sink, -ex, -ey, -ez, t + 4, UoRules.windShare(t + 3, UoRules.FORM_WIND - t), 0.0, 0x7E8A52, 4);
                }
                QuakeArt.blow(this.sink, -ex, -ey, -ez, UoRules.FORM_RADIUS * 0.8, 0.9, t, 9, null, GRASS);
                WyrmArt.gust(this.sink, -ex, 1.0 - ey, -ez, 0, 1, 0, UoRules.FORM_RADIUS * 0.7, t, 12);
            }
            case "unform" -> {
                double left = DragonForm.UNFORM_TICKS + 4 - t;
                double age = UoRules.UNFORM_WIND - left;
                if (age > 0 && left > 0) {
                    WyrmArt.cyclone(this.sink, -ex, -ey, -ez, age, UoRules.windShare(age, left * 0.6) * 0.7, 0.0, 0x7E8A52, 4);
                }
                WyrmArt.gust(this.sink, -ex, 1.0 - ey, -ez, 0, 1, 0, 4.0, t - DragonForm.UNFORM_TICKS, 12);
            }
            case "flame", "wallflame" -> {
                boolean walled = move.equals("wallflame");
                WyrmArt.breath(this.sink, this.aim(0, -0.22, 1), t, t > 44 ? t - 44 : -1.0, walled ? (this.wall - this.jaws[2]) * 1.02 : 27.0, walled, 3);
            }
            case "sight", "oldsight" -> {
                double[] w = this.onto();
                WyrmArt.breath(this.sink, this.aim(w[0], w[1], w[2]), t - 6, -1.0, w[3], false, 3);
            }
            case "sightblast", "oldsightblast" -> {
                double[] w = this.onto();
                if (t < 60) {
                    UoFire.orb(this.sink, this.aim(w[0], w[1], w[2]), t, Math.min(1.0, t / 60.0), 3);
                } else {
                    WyrmArt.beam(this.sink, this.aim(w[0], w[1], w[2]), t - 60, 70, 14.0, w[3], 3);
                    WyrmArt.blast(this.sink, this.target[0] - ex, 0.4 - ey, this.target[2] - ez, 23.0 * 0.6, t - 62, false, 4);
                }
            }
            case "blast" -> {
                if (t < 60) {
                    UoFire.orb(this.sink, this.aim(0, -0.1, 1), t, Math.min(1.0, t / 60.0), 3);
                } else {
                    double age = t - 60;
                    double reach = this.wall - this.jaws[2];
                    double y = this.jaws[1] - 0.1 * reach;
                    WyrmArt.beam(this.sink, this.aim(0, -0.1, 1), age, 70, 14.0, reach, 3);
                    WyrmArt.blast(this.sink, -ex, y - ey, this.wall - ez, 23.0 * 0.6, age - 2, false, 4);
                    if (age >= 70) {
                        WyrmArt.bomb(this.sink, -ex, -ey, this.wall - ez, 13.0, age - 70, null, 5);
                        QuakeArt.blow(this.sink, -ex, -ey, this.wall - ez, 13.0 * 1.3, 1.0, age - 70, 9, null, GRASS);
                    }
                }
            }
            case "bite" -> {
                WyrmArt.lunge(this.sink, this.jaws[0] - ex, this.jaws[1] - ey, this.jaws[2] - ez, 0, 0, 1, 1.5, t / 8.0, 3);
                WyrmArt.snap(this.sink, this.jaws[0] - ex + this.jaws[3] * 1.2, this.jaws[1] - ey + this.jaws[4] * 1.2, this.jaws[2] - ez + this.jaws[5] * 1.2, 0, 0, 1, 2.6, t - 7, 4);
                if (t >= SPIT) {
                    WyrmArt.breath(this.sink, this.aim(0, 0, 1), t - SPIT, t - SPIT > 5 ? t - SPIT - 5 : -1.0, 13.0, false, 8);
                    this.boom(this.jaws[0], this.jaws[1], this.jaws[2] + 3.0, UoRules.SPIT_RADIUS * 0.7, t - SPIT, false, 5);
                }
            }
            default -> {
            }
        }
    }

    /** The way (unit) from the mouth onto what is aimed at, and how far off it is. */
    private double[] onto() {
        double[] w = new double[4];
        for (int k = 0; k < 3; k++) {
            w[k] = this.target[k] - this.jaws[k];
            w[3] += w[k] * w[k];
        }
        w[3] = Math.sqrt(w[3]);
        for (int k = 0; k < 3; k++) {
            w[k] /= w[3];
        }
        return w;
    }

    /** Fire bursting, the ground broken under it when it is {@code low}. */
    private void boom(double x, double y, double z, double radius, double age, boolean low, int seed) {
        if (age < 0.0) {
            return;
        }
        if (low) {
            QuakeArt.blow(this.sink, x - this.eye[0], -this.eye[1], z - this.eye[2], radius * 1.15, 0.6, age, seed, null, GRASS);
        }
        WyrmArt.blast(this.sink, x - this.eye[0], (low ? 0.1 : y) - this.eye[1], z - this.eye[2], radius, age, low, seed);
    }

    /** The dragon posed, and where its mouth is. */
    private void pose() {
        try {
            if (model == null) {
                try (InputStream in = WyrmShots.class.getResourceAsStream("/assets/hexhaki/dragon/seiryu.sry")) {
                    model = DragonModel.read(in);
                }
                shape = new DragonForm.Shape(model);
                try (InputStream in = WyrmShots.class.getResourceAsStream("/assets/hexhaki/textures/piece/dragon/seiryu.png")) {
                    atlas = ImageIO.read(in);
                }
            }
        } catch (java.io.IOException failure) {
            throw new IllegalStateException(failure);
        }
        DragonPose pose = this.posed = new DragonPose(model);
        float[] anchor = new float[3];
        DragonForm.pose(model, shape, pose, this.phase, this.seconds, this.phase == DragonForm.UNFORMING ? 1.0F : this.seconds, this.flight, this.seconds, this.mouth,
            this.bite, anchor);
        float[] shift = new float[3];
        DragonForm.shift(shape, this.phase, this.seconds, shift);
        DragonForm.placement(anchor, shift, DragonForm.grow(this.phase, this.seconds), this.turn, this.look * 0.85F * this.flight, 0.0F, this.place);
        this.place[7] += DragonForm.lift(pose, this.place, DragonForm.grow(this.phase, this.seconds), (gx, gz) -> (float) -this.me[1]);
        for (int k = 0; k < 3; k++) {
            this.place[k * 4 + 3] += (float) this.me[k];
        }
        float[] in = new float[6];
        this.jaws = new double[] {this.me[0], this.me[1] + DragonForm.HEAD_HEIGHT, this.me[2] + 2.6, 0.0, 0.0, 1.0};
        if (DragonForm.mouth(shape, pose, DragonForm.jawAngle(this.mouth, this.bite), in)) {
            double l = 0.0;
            for (int k = 0; k < 3; k++) {
                this.jaws[k] = place[k * 4] * in[0] + place[k * 4 + 1] * in[1] + place[k * 4 + 2] * in[2] + place[k * 4 + 3];
                this.jaws[3 + k] = place[k * 4] * in[3] + place[k * 4 + 1] * in[4] + place[k * 4 + 2] * in[5];
                l += this.jaws[3 + k] * this.jaws[3 + k];
            }
            for (int k = 3; k < 6; k++) {
                this.jaws[k] /= Math.sqrt(l);
            }
        }
    }

    /** The dragon itself onto the picture. */
    private void model(People.Canvas to) {
        DragonPose pose = this.posed;
        float[] place = this.place;
        if (!DragonForm.shown(this.phase, this.seconds)) {
            return;
        }
        float[] view = this.view(to);
        float[] shown = new float[model.parts.length];
        Integer[] order = new Integer[shown.length];
        for (int i = 0; i < shown.length; i++) {
            order[i] = i;
            float[] pos = new float[model.parts[i].vertices() * 3];
            pose.skin(model.parts[i], pos, new float[pos.length]);
            shown[i] = this.own ? DragonSight.shown(pos, model.parts[i].quads, view) : 1.0F;
        }
        java.util.Arrays.sort(order, (a, b) -> Boolean.compare(shown[a] < 1.0F, shown[b] < 1.0F));
        for (int at : order) {
            DragonModel.Part part = model.parts[at];
            to.alpha = shown[at];
            float[] pos = new float[part.vertices() * 3];
            float[] nrm = new float[part.vertices() * 3];
            pose.skin(part, pos, nrm);
            for (int i = 0; i < part.quads.length; i += 4) {
                double[][] p = new double[4][];
                double[][] uv = new double[4][];
                for (int k = 0; k < 4; k++) {
                    int v = part.quads[i + k];
                    p[k] = new double[3];
                    for (int c = 0; c < 3; c++) {
                        p[k][c] = place[c * 4] * pos[v * 3] + place[c * 4 + 1] * pos[v * 3 + 1] + place[c * 4 + 2] * pos[v * 3 + 2] + place[c * 4 + 3];
                    }
                    uv[k] = new double[] {part.uv[v * 2], part.uv[v * 2 + 1]};
                }
                to.quad(p, uv, atlas, 0xFFFFFF, part.kind != DragonModel.GLOW);
            }
        }
        to.alpha = 1.0;
    }

    /** The dragon's place into the view's space (the eye at the origin looking along -z), as the renderer has it. */
    private float[] view(People.Canvas to) {
        double[] a = to.ahead;
        double fl = Math.max(1.0E-6, Math.hypot(a[0], a[2]));
        double[] r = {-a[2] / fl, 0.0, a[0] / fl};
        double[] u = {r[1] * a[2] - r[2] * a[1], r[2] * a[0] - r[0] * a[2], r[0] * a[1] - r[1] * a[0]};
        double[][] rows = {r, u, {-a[0], -a[1], -a[2]}};
        float[] m = new float[12];
        for (int i = 0; i < 3; i++) {
            for (int c = 0; c < 4; c++) {
                double v = 0.0;
                for (int k = 0; k < 3; k++) {
                    v += rows[i][k] * (this.place[k * 4 + c] - (c == 3 ? this.eye[k] : 0.0));
                }
                m[i * 4 + c] = (float) v;
            }
        }
        return m;
    }
}
