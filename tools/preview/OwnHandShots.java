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
import com.hexhaki.piece.soru.HomieModel;
import com.hexhaki.piece.soru.IkokuMesh;
import com.hexhaki.piece.soru.IkokuRules;
import com.hexhaki.piece.soru.MaserMesh;
import com.hexhaki.piece.soru.MaserRules;
import com.hexhaki.piece.soru.NapoleonRules;
import com.hexhaki.piece.soru.SoruArt;
import com.hexhaki.piece.soru.SoruRules;
import com.hexhaki.piece.style.HandMoves;
import com.hexhaki.piece.sword.DrawView;
import com.hexhaki.piece.sword.HatView;
import com.hexhaki.piece.sword.Katana;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import javax.imageio.ImageIO;

/**
 * The game's own first-person hand through a clip's move (style/HandMoves, client/FirstPersonHand): the game's arm where the game draws it, in
 * the player's skin, and Napoleon in it in his moves (client/sword/HolsterHand, NapoleonItemRenderer). {@code OwnHandShots CLIP OUT/ WxH
 * FROM-TO:STEP [LENGTH]}: LENGTH the clip's (the hand comes back after it). The view's own axes: x right, y up, ahead is -z.
 */
public final class OwnHandShots {
    private static final int SKY = 0x8FBCE8;

    private OwnHandShots() {
    }

    public static void main(String[] args) throws Exception {
        String clip = args[0];
        String[] size = args[2].split("x");
        String[] span = args[3].split("(?<=\\d)[-:]");
        double length = args.length > 4 ? Double.parseDouble(args[4]) : 1.0E9;
        new File(args[1]).mkdirs();
        BufferedImage skin = ImageIO.read(new File("art/user_skin.png"));
        int n = 0;
        for (double t = Double.parseDouble(span[0]); t <= Double.parseDouble(span[1]) + 1.0E-6; t += Double.parseDouble(span[2])) {
            ImageIO.write(frame(clip, t, length, skin, Integer.parseInt(size[0]), Integer.parseInt(size[1])), "png", new File(args[1], String.format("%04d.png", n++)));
        }
    }

    /** The hand's move {@code t} into the clip, eased in and, once it is over, back (client/FirstPersonHand.current). */
    static double[] moved(String clip, double t, double length) {
        double[] m = new double[6];
        if (System.getProperty("pose") != null) { // one pose tried by hand: dx,dy,dz,pitch,yaw,roll
            String[] by = System.getProperty("pose").split(",");
            for (int k = 0; k < 6; k++) {
                m[k] = Double.parseDouble(by[k]);
            }
            return m;
        }
        double[] none = new double[6];
        if (t > length) {
            double[] last = new double[6];
            HandMoves.at(clip, length, last);
            HandMoves.blend(last, none, (t - length) / 4.0, m);
            return m;
        }
        double[] to = new double[6];
        HandMoves.at(clip, t, to);
        HandMoves.blend(none, to, t / 2.0, m);
        return m;
    }

    private static final int FROM = Integer.getInteger("from", IkokuRules.FROM_BLADE);

    private static People.Frame hand(double[] m) {
        double[] p = HandMoves.PIVOT;
        return new People.Frame().move(p[0] + m[0], p[1] + m[1], p[2] + m[2]).turnDeg(1, m[4]).turnDeg(0, m[3]).turnDeg(2, m[5]).move(-p[0], -p[1], -p[2]);
    }

    private static BufferedImage frame(String clip, double t, double length, BufferedImage skin, int w, int h) throws Exception {
        People.Canvas to = new People.Canvas(w, h, 2);
        to.sky(0x7FB8E6, 0xD6ECF5);
        to.aim(new double[] {0, 0, 0}, new double[] {0, 0, -1}, 70.0);
        for (int x = -20; x < 20; x++) {
            for (int z = 0; z < 40; z++) {
                to.quad(new double[][] {{x, -1.62, -z}, {x + 1, -1.62, -z}, {x + 1, -1.62, -z - 1}, {x, -1.62, -z - 1}}, null, null, (x + z & 1) == 0 ? 0x7FA05A : 0x789954, false);
            }
        }
        around(to, clip, t);
        java.util.Arrays.fill(to.depth, Double.MAX_VALUE); // the game clears it before the hand
        People.Frame f = hand(moved(clip, t, length));
        switch (clip) {
            case "soru_ikoku", "soru_maser" -> {
                boolean maser = clip.equals("soru_maser");
                if (t >= (maser ? MaserRules.end(FROM) : IkokuRules.end(FROM))) {
                    if (FROM == IkokuRules.FROM_BLADE) {
                        holding(to, skin, HatView.held(false, 0.0F, (float) t), NapoleonRules.BLADE, 1000.0);
                    } else {
                        arm(to, f, skin);
                    }
                } else if (HatView.inHand(FROM, t, maser)) {
                    holding(to, skin, maser ? HatView.maser(FROM, t, false, (float) t) : HatView.ikoku(FROM, t, false, (float) t),
                        maser ? MaserRules.turn(FROM, t) : IkokuRules.turn(FROM, t), maser ? MaserRules.turnAge(FROM, t) : IkokuRules.turnAge(FROM, t));
                } else {
                    arm(to, new People.Frame().move(0, -HatView.down(t, maser), 0), skin);
                }
            }
            case "soru_napoleon" -> {
                // the empty hand goes down as the game changes what it holds (2.5 ticks), then he comes up in it
                if (t < 2.5) {
                    arm(to, new People.Frame().move(0, -0.6 * t / 2.5, 0), skin);
                } else if (t >= NapoleonRules.DEPLOY_TICKS) {
                    holding(to, skin, HatView.held(false, 0.0F, (float) t), NapoleonRules.BLADE, 1000.0);
                } else if (HatView.inHand(NapoleonRules.DEPLOY, t)) {
                    holding(to, skin, HatView.turn(NapoleonRules.DEPLOY, t, false, (float) t), NapoleonRules.DEPLOY, t);
                }
            }
            case "soru_napoleon_back" -> {
                if (HatView.inHand(NapoleonRules.RETRACT, t)) {
                    holding(to, skin, HatView.turn(NapoleonRules.RETRACT, t, false, (float) t), NapoleonRules.RETRACT, t);
                } else if (t > NapoleonRules.SET + 2.5) {
                    arm(to, new People.Frame().move(0, -0.6 * Math.max(0.0, 1.0 - (t - NapoleonRules.SET - 2.5) / 2.5), 0), skin);
                }
            }
            default -> arm(to, f, skin);
        }
        return to.image();
    }

    /** What the move draws in the world before the eye: Ikoku Sovereignty's wave; the Maser Cannon's charge, its beam and the pair by the blade. */
    private static void around(People.Canvas to, String clip, double t) {
        double[] none = {0, 0, 0};
        FireMesh.Sink sink = (xyz, argb) -> {
            if ((argb[0] >>> 24) == 255 && (argb[1] >>> 24) == 255 && argb[0] == argb[2]) {
                double[][] p = new double[4][3];
                for (int k = 0; k < 4; k++) {
                    System.arraycopy(xyz, k * 3, p[k], 0, 3);
                }
                to.quad(p, null, null, argb[0] & 0xFFFFFF, false);
            } else {
                ReleaseShots.soft(to, xyz, argb, none);
            }
        };
        if (clip.equals("soru_ikoku") && t >= IkokuRules.LAUNCH && t < IkokuRules.LAUNCH + IkokuRules.LIFE) {
            double age = t - IkokuRules.LAUNCH;
            double fade = Math.max(0.0, Math.min(Math.min(1.0, age / 1.5 + 0.3), (IkokuRules.LIFE + 1 - age) / 3.0));
            IkokuMesh.wave(sink, 0.0, IkokuRules.HEIGHT - 1.62, -IkokuRules.AHEAD - IkokuRules.travelled(age, -1.0), 0.0, -1.0, IkokuRules.WIDTH, age, fade, 0.0, 7);
        }
        if (clip.equals("soru_maser")) {
            double[] hilt = new double[3];
            double[] tip = new double[3];
            MaserRules.blade(0, 0, 0, 180.0, 0.0, hilt);
            MaserRules.blade(0, 0, 0, 180.0, 1.0, tip);
            if (t < MaserRules.BACK) {
                for (int k = 0; k < 2; k++) {
                    double[] at = new double[3];
                    MaserRules.homie(0, 0, 0, 180.0, k == 0, t, at);
                    double[] rest = new double[3];
                    SoruRules.anchor(0, -1.62, 0, 180.0, k == 0, 1.0, rest);
                    double near = IkokuRules.ease(Math.min(1.0, t / 8.0));
                    for (int j = 0; j < 3; j++) {
                        at[j] = rest[j] + (at[j] - rest[j]) * near;
                    }
                    SoruArt.Pose pose = new SoruArt.Pose();
                    pose.x = at[0];
                    pose.y = at[1];
                    pose.z = at[2];
                    pose.age = t + 40;
                    pose.yaw = 180.0;
                    pose.scale = (k == 0 ? SoruRules.PROMETHEUS_SCALE : SoruRules.ZEUS_SCALE) * SoruRules.ENRAGED_GROWTH;
                    pose.light = 1.0;
                    pose.alpha = 1.0;
                    pose.seed = 5 + k;
                    SoruArt.homie(sink, SoruShots.model().form(k == 0 ? HomieModel.PROMETHEUS_ENRAGED : HomieModel.ZEUS_ENRAGED), pose);
                }
            }
            if (t < MaserRules.CHARGE + 4) {
                MaserMesh.charge(sink, hilt[0], hilt[1], hilt[2], tip[0], tip[1], tip[2], MaserRules.charge(t), t, 1.0 - Math.max(0.0, Math.min(1.0, (t - MaserRules.CHARGE) / 4.0)), 7);
            }
            double fired = t - MaserRules.CHARGE;
            if (fired >= 0.0 && MaserRules.strength(t) > 0.01) {
                MaserMesh.beam(sink, tip[0], tip[1], tip[2], 0.0, 0.0, -1.0, MaserRules.front(fired, 40.0), 40.0, MaserRules.strength(t), fired, 7);
            }
        }
    }

    /** The game's bare arm (ItemInHandRenderer.renderPlayerArm, at rest). */
    private static void arm(People.Canvas to, People.Frame f, BufferedImage skin) {
        People.Frame g = f.copy().move(0.64, -0.6, -0.72).turnDeg(1, 45.0).move(-1.0, 3.6, 3.5).turnDeg(2, 120.0).turnDeg(0, 200.0).turnDeg(1, -135.0).move(5.6, 0.0, 0.0);
        part(to, g, skin);
    }

    /** The arm and the blade as client/sword/HolsterHand draws them held. */
    private static void holding(People.Canvas to, BufferedImage skin, DrawView.Pose pose, int form, double age) {
        double px = Katana.NAPOLEON.size() * HatView.SIZE / 16.0;
        napoleon(to, steps(new People.Frame(), pose.blade()).size(px, px, px), form, age);
        part(to, steps(new People.Frame(), pose.right()), skin);
    }

    private static People.Frame steps(People.Frame f, float[][] steps) {
        People.Frame g = f.copy();
        for (float[] s : steps) {
            switch ((int) s[0]) {
                case 0 -> g.move(s[1], s[2], s[3]);
                case 1 -> g.turnDeg(0, s[1]);
                case 2 -> g.turnDeg(1, s[1]);
                case 3 -> g.turnDeg(2, s[1]);
                default -> axis(g, Math.toRadians(s[1]), s[2], s[3], s[4]);
            }
        }
        return g;
    }

    private static void axis(People.Frame g, double a, double x, double y, double z) {
        double l = Math.sqrt(x * x + y * y + z * z);
        x /= l;
        y /= l;
        z /= l;
        double c = Math.cos(a);
        double n = Math.sin(a);
        double k = 1.0 - c;
        double[][] r = {{k * x * x + c, k * x * y - n * z, k * x * z + n * y}, {k * x * y + n * z, k * y * y + c, k * y * z - n * x}, {k * x * z - n * y, k * y * z + n * x, k * z * z + c}};
        double[] m = g.m.clone();
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                g.m[i * 4 + j] = m[i * 4] * r[0][j] + m[i * 4 + 1] * r[1][j] + m[i * 4 + 2] * r[2][j];
            }
        }
    }

    /** The right arm's box at its pivot (model px), its faces off the skin. */
    private static void part(People.Canvas to, People.Frame f, BufferedImage skin) {
        People.Frame g = f.copy().move(-5.0 / 16.0, 2.0 / 16.0, 0.0).turn(2, 0.1).size(1 / 16.0, 1 / 16.0, 1 / 16.0);
        for (double grow : new double[] {0.0, 0.25}) {
            int v = grow == 0.0 ? 16 : 32;
            double x0 = -3 - grow;
            double x1 = 1 + grow;
            double y0 = -2 - grow;
            double y1 = 10 + grow;
            double z0 = -2 - grow;
            double z1 = 2 + grow;
            face(to, g, skin, 40, v + 4, 4, 12, x0, y0, z1, x0, y0, z0, x0, y1, z0, x0, y1, z1);
            face(to, g, skin, 44, v + 4, 4, 12, x0, y0, z0, x1, y0, z0, x1, y1, z0, x0, y1, z0);
            face(to, g, skin, 48, v + 4, 4, 12, x1, y0, z0, x1, y0, z1, x1, y1, z1, x1, y1, z0);
            face(to, g, skin, 52, v + 4, 4, 12, x1, y0, z1, x0, y0, z1, x0, y1, z1, x1, y1, z1);
            face(to, g, skin, 48, v, 4, 4, x0, y1, z0, x1, y1, z0, x1, y1, z1, x0, y1, z1);
        }
    }

    private static void face(People.Canvas to, People.Frame f, BufferedImage skin, int u, int v, int w, int h, double... c) {
        double[][] p = new double[4][];
        for (int k = 0; k < 4; k++) {
            p[k] = f.at(c[k * 3], c[k * 3 + 1], c[k * 3 + 2]);
        }
        int s = skin.getWidth() / 64;
        to.quad(p, new double[][] {{0, 0}, {1, 0}, {1, 1}, {0, 1}}, skin.getSubimage(u * s, v * s, w * s, h * s), 0xFFFFFF, true);
    }

    /** Napoleon in the katanas' frame (client/sword/NapoleonDraw.inKatanaFrame). */
    private static void napoleon(People.Canvas to, People.Frame f, int form, double age) {
        double[] held = new double[8];
        NapoleonRules.held(0.0, NapoleonRules.HAT_SCALE, held);
        People.Frame g = f.copy().move(held[0], held[1], held[2]);
        axis(g, held[3], held[4], held[5], held[6]);
        g.size(held[7], held[7], held[7]);
        SoruArt.Pose pose = new SoruArt.Pose();
        pose.scale = 1.0;
        pose.light = 1.0;
        pose.alpha = 1.0;
        pose.age = age;
        pose.seed = 5;
        pose.dye = -1;
        HomieModel.Form shape;
        if (NapoleonRules.angry(form, age)) {
            pose.blade = NapoleonRules.blade(form, age);
            shape = SoruShots.model().form(HomieModel.NAPOLEON_SWORD);
        } else {
            g.move(0.0, NapoleonRules.hatLift(), 0.0).size(NapoleonRules.GUARD, NapoleonRules.GUARD, NapoleonRules.GUARD);
            shape = SoruShots.model().form(HomieModel.NAPOLEON_HAT);
        }
        List<double[][]> quads = new ArrayList<>();
        List<Integer> tints = new ArrayList<>();
        FireMesh.Sink sink = (xyz, argb) -> {
            double[][] p = new double[4][];
            for (int k = 0; k < 4; k++) {
                p[k] = g.at(xyz[k * 3], xyz[k * 3 + 1], xyz[k * 3 + 2]);
            }
            quads.add(p);
            tints.add(argb[0] & 0xFFFFFF);
        };
        SoruArt.homie(sink, shape, pose);
        for (int i = 0; i < quads.size(); i++) {
            to.quad(quads.get(i), null, null, tints.get(i), false);
        }
    }
}
