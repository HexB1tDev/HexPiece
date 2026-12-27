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
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import javax.imageio.ImageIO;

/**
 * A fruit's move whole, frame by frame: the user in their own clip, those struck, the ground and what stands on it, and the effects drawn as
 * the clients draw them. A fruit's own shots (IceShots, QuakeShots) fill one of these for a tick: {@code MOVE OUT/ WxH FROM-TO:STEP}; tick 0
 * is the key. The user stands at the origin looking along +z.
 */
abstract class MoveScene {
    /** The camera and what it looks at. */
    double[] eye = {-9.0, 4.2, -5.0};
    double[] at = {0.5, 1.4, 6.0};
    double wide = 58.0;
    /** The user: their clip, how far into it, where they are; no clip: standing. */
    String clip;
    double tick;
    double[] me = {0.0, 0.0, 0.0};
    double myYaw;
    /** The user's body is not drawn (it is something else now), or their arms are not. */
    boolean gone;
    boolean armless;
    /** Only their right arm is not drawn. */
    boolean rightless;
    /** The user as drawn (their parts' frames), once the effects are asked for. */
    People.Body user;
    /** How far along the game's own walk the user's legs are, and how much of it. */
    float swing;
    float amount;
    /** Everybody else, drawn as they stand. */
    final List<People.Body> others = new ArrayList<>();
    /** A wall this far ahead, or none. */
    double wall = 1000.0;
    final int seed = 7;
    /** The drawn effects, relative to the eye. */
    private final List<double[]> quads = new ArrayList<>();
    private final List<int[]> colours = new ArrayList<>();
    final FireMesh.Sink sink = (xyz, argb) -> {
        this.quads.add(xyz.clone());
        this.colours.add(argb.clone());
    };

    /** The scene {@code t} ticks after the key: everything but the effects. */
    abstract void set(String move, int t);

    /** The effects {@code t} ticks after the key, into {@link #sink}; solid things onto {@code to}. */
    abstract void effects(String move, int t, People.Canvas to);

    /** What the ground is at block ({@code x}, {@code z}): its colour, or -1 for a hole. */
    int ground(String move, int t, int x, int z) {
        return (x + z & 1) == 0 ? 0x7FA05A : 0x789954;
    }

    /** The clip {@code clip} at {@code tick}, as the body is drawn in it. */
    float[][] pose(String clip, double tick) throws java.io.IOException {
        return BoltShots.pose(clip, tick);
    }

    /** Somebody at ({@code x}, {@code z}) turned {@code yaw}, looking {@code look}. */
    People.Body somebody(double x, double z, String look, double yaw) {
        People.Body b = PeopleShots.body(look);
        b.x = x;
        b.z = z;
        b.yaw = yaw;
        this.others.add(b);
        return b;
    }

    /** Thrown off their feet along ({@code dx}, {@code dz}) since {@code since} ticks at {@code speed} blocks a tick, {@code up} at first; they land on their back. */
    static void thrown(People.Body b, double dx, double dz, double since, double speed, double up) {
        if (since <= 0.0) {
            return;
        }
        double y = 0.0;
        double go = 0.0;
        double v = up;
        double s = speed;
        for (int k = 0; k < since; k++) {
            y = Math.max(0.0, y + v);
            go += s;
            v = y > 0.0 ? (v - 0.08) * 0.98 : 0.0;
            s *= y > 0.0 ? 0.95 : 0.55;
        }
        b.x += dx * go;
        b.y += y;
        b.z += dz * go;
        double tilt = Math.min(90.0, since * 15.0);
        double face = Math.toDegrees(Math.atan2(dx, -dz));
        b.yaw = face;
        b.base = new People.Frame().move(b.x, b.y, b.z).turnDeg(1, -b.yaw).turnDeg(0, -tilt).turnDeg(1, b.yaw);
    }

    interface Maker {
        MoveScene make();
    }

    static void run(String[] args, Maker maker) throws Exception {
        String[] size = args[2].split("x");
        String[] span = args[3].split("(?<=\\d)[-:]");
        new File(args[1]).mkdirs();
        ExecutorService pool = Executors.newFixedThreadPool(2);
        List<Future<BufferedImage>> frames = new ArrayList<>();
        for (int t = Integer.parseInt(span[0]); t <= Integer.parseInt(span[1]); t += Integer.parseInt(span[2])) {
            int at = t;
            frames.add(pool.submit(() -> maker.make().frame(args[0], at, Integer.parseInt(size[0]), Integer.parseInt(size[1]))));
        }
        pool.shutdown();
        for (int i = 0; i < frames.size(); i++) {
            ImageIO.write(frames.get(i).get(), "png", new File(args[1], String.format("%04d.png", i)));
        }
    }

    private BufferedImage frame(String move, int t, int w, int h) throws Exception {
        People.Canvas to = new People.Canvas(w, h, 2);
        to.sky(0x7FB8E6, 0xD6ECF5);
        this.set(move, t);
        to.aim(this.eye, this.at, this.wide);
        for (int x = -34; x < 34; x++) {
            for (int z = -20; z < 70; z++) {
                int rgb = this.ground(move, t, x, z);
                if (rgb >= 0) {
                    to.quad(new double[][] {{x, 0, z}, {x + 1, 0, z}, {x + 1, 0, z + 1}, {x, 0, z + 1}}, null, null, rgb, false);
                }
            }
        }
        if (this.wall < 100.0) {
            for (int y = 0; y < 7; y++) {
                for (int x = -8; x < 9; x++) {
                    to.box(new People.Frame(), x, y, this.wall, x + 1, y + 1, this.wall + 1, null, (y + x & 1) == 0 ? 0x8E8E8E : 0x828282);
                }
            }
        }
        People.Body user = this.user = PeopleShots.body("pirate_2");
        user.file = "art/user_skin.png";
        user.woman = false;
        user.elbows = true;
        user.x = this.me[0];
        user.y = this.me[1];
        user.z = this.me[2];
        user.yaw = this.myYaw;
        user.pose = this.clip == null ? null : this.pose(this.clip, this.tick);
        user.swing = this.swing;
        user.amount = this.amount;
        user.armless = this.armless;
        user.rightless = this.rightless;
        if (!this.gone) {
            user.draw(to);
        }
        for (People.Body b : this.others) {
            b.draw(to);
        }
        synchronized (MoveScene.class) { // (the meshes are built in shared arrays)
            this.effects(move, t, to);
        }
        Integer[] order = new Integer[this.quads.size()];
        double[] far = new double[order.length];
        for (int i = 0; i < order.length; i++) {
            order[i] = i;
            double[] q = this.quads.get(i);
            for (int k = 0; k < 4; k++) {
                far[i] += q[k * 3] * to.ahead[0] + q[k * 3 + 1] * to.ahead[1] + q[k * 3 + 2] * to.ahead[2];
            }
        }
        java.util.Arrays.sort(order, (a, b) -> Double.compare(far[b], far[a]));
        for (int i : order) {
            ReleaseShots.soft(to, this.quads.get(i), this.colours.get(i), this.eye);
        }
        to.alpha = 1.0;
        return to.image();
    }
}
