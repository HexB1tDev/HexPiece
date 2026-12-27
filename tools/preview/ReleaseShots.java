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

import com.hexhaki.piece.cosy.CarryScene;
import com.hexhaki.piece.cosy.CosyScene;
import com.hexhaki.piece.cosy.CosyStand;
import com.hexhaki.piece.dragon.FireMesh;
import com.hexhaki.piece.haki.Bolt;
import com.hexhaki.piece.haki.BoltMesh;
import com.hexhaki.piece.haki.ConquerorStorm;
import com.hexhaki.piece.haki.ConquerorWill;
import com.hexhaki.piece.haki.GustArt;
import com.hexhaki.piece.haki.ReleaseArt;
import com.hexhaki.piece.haki.ReleaseRules;
import com.hexhaki.piece.haki.ReleaseView;
import com.hexhaki.piece.haki.StunFall;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import javax.imageio.ImageIO;

/**
 * A held Conqueror's release from its first stone to its last dust (haki/ReleaseArt, the holder in their own clips, those about thrown as
 * server/Hurls throws them, one of them against a wall): {@code ReleaseShots WILL OUT/ WxH FROM-TO:STEP}; tick 0 is G let go, before it the
 * hold (its 160 ticks run in {@value #HOLD}). Seen as the game shows it to whoever lets it out: the hold from the third person behind them
 * at the game's own 70 degrees, the release through its film (haki/ReleaseView, for the {@value #FILMED} ticks it lasts), the day going dark
 * as client/haki/ReleaseSky makes it, the storm of its lightning, and nothing the game does not draw.
 *
 * <p>-Dcarried=LOOK: whoever lets it out has somebody in their arms (cosy/CarryScene), and the hold runs at its own speed, from tick -160. -Dfront=true: the game's third person from ahead.
 */
public final class ReleaseShots {
    static final int HOLD = 70;
    static final int FILMED = ConquerorStorm.HOLD_FULL;
    /** Which way whoever lets it out looks (degrees). */
    static final double YAW = 25.0;
    private static final int[] GROUND = {0x7FA05A, 0x976D4D, 0x789954, 0x8A6245};
    /** Who stands about: x, z, look. */
    private static final Object[][] WHO = {{-4.4, -2.6, "marine_1"}, {5.0, 1.2, "pirate_1"}, {-0.2, -6.4, "marine_3"}, {3.6, -6.8, "civilian_12"},
        {-7.4, -0.6, "marine_2"}, {7.0, -2.6, "pirate_3"}, {-8.2, 6.0, "civilian_3"}, {3.4, 9.5, "marine_4"}};
    private static final double WALL = 13.0;

    private ReleaseShots() {
    }

    public static void main(String[] args) throws Exception {
        ConquerorWill will = ConquerorWill.valueOf(args[0]);
        String[] size = args[2].split("x");
        String[] span = args[3].split("(?<=\\d)[-:]");
        new File(args[1]).mkdirs();
        ExecutorService pool = Executors.newFixedThreadPool(2);
        List<Future<BufferedImage>> frames = new ArrayList<>();
        for (int t = Integer.parseInt(span[0]); t <= Integer.parseInt(span[1]); t += Integer.parseInt(span[2])) {
            int at = t;
            frames.add(pool.submit(() -> frame(at, will, Integer.parseInt(size[0]), Integer.parseInt(size[1]))));
        }
        pool.shutdown();
        for (int i = 0; i < frames.size(); i++) {
            ImageIO.write(frames.get(i).get(), "png", new File(args[1], String.format("%04d.png", i)));
        }
    }

    private static BufferedImage frame(int t, ConquerorWill will, int w, int h) throws Exception {
        People.Canvas to = new People.Canvas(w, h, 2);
        String carried = System.getProperty("carried");
        double held = carried != null ? Math.min(160.0, t + 160.0) : Math.min(160.0, (t + HOLD) * 160.0 / HOLD);
        double fill = ReleaseRules.fill(held, 160.0);
        double scene = ReleaseRules.scene(t);
        double dark = t < 0 ? ReleaseRules.gloom(fill) : ReleaseRules.dusk(scene, 1.0);
        to.sky(mix(0x7FB8E6, 0x2C3350, dark), mix(0xD6ECF5, 0x8C93A8, dark));
        to.bright = 1.0 - 0.35 * dark;
        double radius = 30.0;
        double[] eye;
        if (t >= 0 && t < FILMED) {
            double[] s = ReleaseView.shot(scene, radius, YAW, 0.0);
            eye = new double[] {s[0], s[1], s[2]};
            to.aim(eye, new double[] {s[3], s[4], s[5]}, s[6]);
        } else {
            double shake = t < 0 ? ReleaseRules.tremor(fill) : 0.0;
            double pitch = Math.toRadians(10.0);
            double yaw = Math.toRadians(YAW);
            eye = new double[] {4.0 * Math.sin(yaw) * Math.cos(pitch), 1.62 + 4.0 * Math.sin(pitch), -4.0 * Math.cos(yaw) * Math.cos(pitch)};
            double turned = 0.0;
            if (Boolean.getBoolean("front")) { // the game's other third person, from ahead of them
                turned = 180.0;
                eye[0] = -eye[0];
                eye[2] = -eye[2];
            }
            to.look(eye, YAW + turned + shake * 0.4 * Math.sin(t * 2.1 + 1.3), 10.0 + shake * 0.55 * Math.sin(t * 2.7), shake * Math.sin(t * 1.9 + 0.6),
                70.0 * (1.0 + (t < 0 ? ReleaseRules.narrows(fill) : 0.0)));
        }
        for (int x = -40; x < 34; x++) {
            for (int z = -44; z < 26; z++) {
                to.quad(new double[][] {{x, 0, z}, {x + 1, 0, z}, {x + 1, 0, z + 1}, {x, 0, z + 1}}, null, null, (x + z & 1) == 0 ? 0x7FA05A : 0x789954, false);
            }
        }
        for (int y = 0; y < 4; y++) {
            for (int z = -9; z < 7; z++) {
                to.box(new People.Frame(), WALL, y, z, WALL + 1, y + 1, z + 1, null, (y + z & 1) == 0 ? 0x8E8E8E : 0x828282);
            }
        }
        People.Body me = PeopleShots.body("pirate_2");
        me.file = "art/user_skin.png";
        me.woman = false;
        me.yaw = YAW;
        me.pose = t < 0 ? pose("conqueror_gear5_charge", held) : t <= 56 ? pose("supreme_conqueror_release", t) : null;
        if (carried == null) {
            me.draw(to);
        } else {
            two(to, carried, t);
        }
        for (Object[] one : WHO) {
            fallen((Double) one[0], (Double) one[1], one[2].equals(carried) ? "civilian_0" : (String) one[2], t, radius).draw(to);
        }
        to.bright = 1.0;
        List<double[]> quads = new ArrayList<>();
        List<int[]> colours = new ArrayList<>();
        FireMesh.Sink sink = (xyz, argb) -> {
            quads.add(xyz.clone());
            colours.add(argb.clone());
        };
        int rgb = will.haki.rim;
        int core = will.haki.body == 0 ? 0x0A0306 : will.haki.body;
        synchronized (ReleaseShots.class) { // (the meshes are built in shared arrays)
            if (t < 0) {
                ReleaseArt.gather(sink, -eye[0], -eye[1], -eye[2], 1.2, fill, held, rgb, GROUND, true, 5);
            } else {
                ReleaseArt.burst(sink, -eye[0], -eye[1], -eye[2], 1.2, scene, radius, 1.0, 1.0, 160.0, rgb, core, GROUND, true, 5);
                GustArt.releaseDust(sink, -eye[0], -eye[1], -eye[2], radius, 1.0, scene - ReleaseRules.DRAWN, 5);
                BoltMesh.light(0.4, 0.8, 0.3);
                BoltMesh.Frame frame = BoltMesh.Frame.at(-eye[0], -eye[1], -eye[2]);
                for (ConquerorStorm.Strand strand : ConquerorStorm.release(500, 17L, true)) {
                    for (Bolt quick : ConquerorStorm.bolts(strand)) {
                        Bolt bolt = quick.paced(ReleaseRules.PACE);
                        BoltMesh.build(bolt.tinted(rgb), frame, t - bolt.delay, 0.002, 1.0, (glow, xyz, argb) -> sink.quad(xyz, glow ? light(argb) : argb));
                    }
                }
            }
        }
        // far to near, each in its corners' mean colour
        Integer[] order = new Integer[quads.size()];
        double[] far = new double[order.length];
        for (int i = 0; i < order.length; i++) {
            order[i] = i;
            double[] q = quads.get(i);
            for (int k = 0; k < 4; k++) {
                far[i] += q[k * 3] * to.ahead[0] + q[k * 3 + 1] * to.ahead[1] + q[k * 3 + 2] * to.ahead[2];
            }
        }
        java.util.Arrays.sort(order, (a, b) -> Double.compare(far[b], far[a]));
        for (int i : order) {
            soft(to, quads.get(i), colours.get(i), eye);
        }
        to.alpha = 1.0;
        return to.image();
    }

    /** Whoever lets it out with {@code look} in their arms, G let go at tick 0 (client/cosy/CarryFx's clock). */
    private static void two(People.Canvas to, String look, int t) throws Exception {
        double close = 0.0;
        double see = 0.0;
        for (int k = -160; k <= t; k++) {
            int will = k < -148 ? CarryScene.CALM : k < 0 ? CarryScene.GATHERS : k < CarryScene.AFTER ? CarryScene.BURST : CarryScene.CALM;
            int since = will == CarryScene.BURST ? k : k + 148;
            close = CarryScene.eased(close, CarryScene.wantsClose(will, since));
            see = CarryScene.eased(see, CarryScene.wantsLook(will, since));
        }
        People.Body her = PeopleShots.body(look);
        double[] c = new double[CosyScene.CHANNELS];
        double[] legs = new double[CosyStand.LEGS];
        double time = 700.0 + t;
        CarryScene.at(time, 400.0 + t, -1.0, -1.0, close, see, 0.0, 0.0, false, her.seed, her.wide(), her.tall(), c, legs);
        to.couple = YAW;
        StandShots.carried(to, look, her, c, legs, time, 0.0, 0.0, 0.0, false);
        to.couple = Double.NaN;
    }

    /** A glow's colour is its light: its hue, as opaque as it is bright (client/haki/HakiBolts). */
    static int[] light(int[] argb) {
        int[] out = new int[4];
        int top = 1;
        int hue = 0xFFFFFF;
        for (int c : argb) {
            int bright = Math.max(c >> 16 & 255, Math.max(c >> 8 & 255, c & 255));
            if (bright > top) {
                top = bright;
                hue = c;
            }
        }
        if (top == 1) {
            return out; // no light at all
        }
        for (int k = 0; k < 4; k++) {
            int c = argb[k];
            int bright = Math.max(c >> 16 & 255, Math.max(c >> 8 & 255, c & 255));
            out[k] = (int) (bright * 0.9) << 24 | (hue >> 16 & 255) * 255 / top << 16 | (hue >> 8 & 255) * 255 / top << 8 | (hue & 255) * 255 / top;
        }
        return out;
    }

    /** A quad whose corners differ in colour, blended across it as the game's own shader does. */
    static void soft(People.Canvas to, double[] q, int[] c, double[] eye) {
        double[][] p = new double[4][3];
        for (int k = 0; k < 4; k++) {
            for (int j = 0; j < 3; j++) {
                p[k][j] = q[k * 3 + j] + eye[j];
            }
        }
        to.blended(p[0], p[1], p[2], c[0], c[1], c[2]);
        to.blended(p[0], p[2], p[3], c[0], c[2], c[3]);
    }

    private static final List<String> PARTS = List.of("body", "head", "rightArm", "leftArm");
    private static final List<String> CHANNELS = List.of("x", "y", "z", "pitch", "yaw", "roll", "bend");
    private static final java.util.regex.Pattern BEAT = java.util.regex.Pattern.compile("\\{\"tick\":([\\d.]+),\"easing\":\"(\\w+)\",(.*)\\}");
    private static final java.util.regex.Pattern PART = java.util.regex.Pattern.compile("\"(\\w+)\":\\{([^}]*)\\}");

    /** The Conqueror's own clips (tools/conqueror_anims.py: a beat a line, every part in it) at {@code tick}, in npc/GesturePose's order. */
    static float[][] pose(String clip, double tick) throws java.io.IOException {
        float[][] pose = new float[8][8];
        for (float[] part : pose) {
            part[7] = 1.0F;
        }
        pose[4][7] = 0.0F;
        pose[5][7] = 0.0F;
        double before = 0.0;
        boolean done = false;
        for (String line : java.nio.file.Files.readAllLines(java.nio.file.Path.of("src/main/resources/assets/hexhaki/player_animation", clip + ".json"))) {
            java.util.regex.Matcher beat = BEAT.matcher(line);
            if (!beat.find() || done) {
                continue;
            }
            double at = Double.parseDouble(beat.group(1));
            double k = at <= before ? 1.0 : Math.min(1.0, (tick - before) / (at - before));
            k = switch (beat.group(2)) {
                case "outquad" -> 1.0 - (1.0 - k) * (1.0 - k);
                case "inquad" -> k * k;
                case "outexpo" -> k >= 1.0 ? 1.0 : 1.0 - Math.pow(2.0, -10.0 * k);
                case "inoutsine" -> 0.5 - 0.5 * Math.cos(Math.PI * k);
                default -> k;
            };
            java.util.regex.Matcher part = PART.matcher(beat.group(3));
            while (part.find()) {
                int who = PARTS.indexOf(part.group(1));
                for (String one : who < 0 ? new String[0] : part.group(2).split(",")) {
                    String[] pair = one.replace("\"", "").split(":");
                    int c = CHANNELS.indexOf(pair[0].trim());
                    if (c < 0) {
                        continue; // (which way a body's bend leans: a few degrees to a side, not drawn here)
                    }
                    pose[who][c] += (Float.parseFloat(pair[1]) - pose[who][c]) * (float) k;
                }
            }
            before = at;
            done = at >= tick;
        }
        return pose;
    }

    /** One of those about at {@code t}: standing, thrown as the front reaches them, down. */
    private static People.Body fallen(double x, double z, String look, int t, double radius) {
        People.Body b = PeopleShots.body(look);
        double d = Math.hypot(x, z);
        double wait = ReleaseRules.ticks(ReleaseRules.arrives(d, radius));
        double force = ReleaseRules.force(1.0, d, radius);
        double along = ReleaseRules.speed(force);
        double up = ReleaseRules.lift(force);
        double go = 0.0;
        double y = 0.0;
        for (double k = wait; k < t && along > ReleaseRules.STOPS; k++) {
            if (x > 0 && x / d * (d + go + along) > WALL - 0.4 && Math.abs(z / d * (d + go)) < 7) {
                go = (WALL - 0.4) / (x / d) - d; // against the wall: no further, down along it
                along = 0.0;
                y = Math.max(0.0, y - 0.4);
                continue;
            }
            go += along;
            y = Math.max(0.0, y + up);
            along *= y > 0.0 ? ReleaseRules.AIR : ReleaseRules.GROUND;
            up = y > 0.0 ? ReleaseRules.falls(up) : 0.0;
        }
        b.x = x / d * (d + go);
        b.y = y;
        b.z = z / d * (d + go);
        b.yaw = Math.toDegrees(Math.atan2(x, -z)); // facing whoever let it out
        double tilt = t > wait ? Math.toDegrees(StunFall.at(t - wait, 300, 3L).angle()) : 0.0;
        if (tilt > 0.0) {
            b.base = new People.Frame().move(b.x, b.y, b.z).turnDeg(1, -b.yaw).turnDeg(0, -tilt).turnDeg(1, b.yaw);
        }
        return b;
    }

    private static int mix(int a, int b, double k) {
        int out = 0;
        for (int s = 16; s >= 0; s -= 8) {
            out |= (int) Math.round((a >> s & 255) + ((b >> s & 255) - (a >> s & 255)) * k) << s;
        }
        return out;
    }
}
