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
import com.hexhaki.piece.npc.CivilianRules;
import com.hexhaki.piece.npc.FaceTable;
import com.hexhaki.piece.npc.Gesture;
import com.hexhaki.piece.npc.GesturePose;
import com.hexhaki.piece.npc.SeaRules;
import com.hexhaki.piece.npc.Swim;
import com.hexhaki.piece.npc.Walk;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import javax.imageio.ImageIO;

/**
 * Sheets of the sea's people as the game draws them ({@link People}): {@code PeopleShots OUT.png COLUMNS WxH SHOT...}; OUT ending in "/":
 * a folder of frames, one a shot. A shot is {@code sun:GESTURE:t:LOOK:VIEW[:day]} (somebody on their towel), {@code walk:WALK:swing:LOOK:VIEW}
 * (somebody walking their own way), {@code act:GESTURE:t:LOOK:VIEW} (somebody at one of their gestures, on their feet),
 * {@code talk:GESTURE:t:LOOK:VIEW} (the same, seen by whoever they talk with),
 * {@code child:...} (one of a player's children: {@link Kid#shot}),
 * {@code stand:NONE:0:LOOK:VIEW[:day[:shut[:clock]]]} (somebody in swimwear, or in a stance), VIEW the camera's yaw about them.
 */
public final class PeopleShots {
    private PeopleShots() {
    }

    public static void main(String[] args) throws Exception {
        String[] size = args[2].split("x");
        int w = Integer.parseInt(size[0]);
        int h = Integer.parseInt(size[1]);
        ExecutorService pool = Executors.newFixedThreadPool(3);
        List<Future<BufferedImage>> shots = new ArrayList<>();
        for (int i = 3; i < args.length; i++) {
            String[] shot = args[i].split(":");
            shots.add(pool.submit((Callable<BufferedImage>) () -> draw(shot, w, h)));
        }
        pool.shutdown();
        if (args[0].endsWith("/")) {
            new File(args[0]).mkdirs();
            for (int i = 0; i < shots.size(); i++) {
                ImageIO.write(shots.get(i).get(), "png", new File(args[0], String.format("f%04d.png", i)));
            }
            return;
        }
        int columns = Math.min(Integer.parseInt(args[1]), shots.size());
        BufferedImage sheet = new BufferedImage(w * columns, h * ((shots.size() + columns - 1) / columns), BufferedImage.TYPE_INT_RGB);
        for (int i = 0; i < shots.size(); i++) {
            sheet.getGraphics().drawImage(shots.get(i).get(), i % columns * w, i / columns * h, null);
        }
        ImageIO.write(sheet, "png", new File(args[0]));
    }

    static double arg(String[] shot, int i, double or) {
        return shot.length > i ? Double.parseDouble(shot[i]) : or;
    }

    /** A body in {@code look} ("civilian_3", "pirate_2"), its size and bust its number's. */
    static People.Body body(String look) {
        People.Body b = new People.Body();
        b.look = look;
        int n = Integer.parseInt(look.substring(look.indexOf('_') + 1));
        b.woman = look.startsWith("civilian") ? CivilianRules.female(n) : SeaRules.LOOKS[n][1] == 1;
        b.seed = look.hashCode() * 0x9E3779B1;
        return b;
    }

    /** Where the cheeks of {@code look} are (npc/FaceTable). */
    static float[] cheeks(String look) {
        int n = Integer.parseInt(look.substring(look.indexOf('_') + 1));
        return look.startsWith("civilian") ? FaceTable.civilian(n) : FaceTable.fighter(look.startsWith("marine"), n);
    }

    static void ground(People.Canvas to, int a, int b) {
        for (int x = -6; x < 6; x++) {
            for (int z = -6; z < 6; z++) {
                to.quad(new double[][] {{x, 0, z}, {x + 1, 0, z}, {x + 1, 0, z + 1}, {x, 0, z + 1}}, null, null, (x + z & 1) == 0 ? a : b, false);
            }
        }
    }

    static BufferedImage draw(String[] shot, int w, int h) throws Exception {
        if (shot[0].equals("child")) {
            return Kid.shot(shot, w, h);
        }
        People.Canvas to = new People.Canvas(w, h, 2);
        to.sky(0x7FB8E6, 0xD6ECF5);
        People.Body body = body(shot[3]);
        double view = Math.toRadians(arg(shot, 4, 35.0));
        double t = arg(shot, 2, 0.0);
        if (shot[0].equals("sun")) {
            Gesture gesture = Gesture.valueOf(shot[1]);
            to.aim(new double[] {Math.sin(view) * 2.5, 1.5, Math.cos(view) * 2.5}, new double[] {0, 0.25, -0.1}, 45);
            ground(to, 0xE3D6A2, 0xDCCE97);
            body.outfit = Swim.outfit(body.woman, body.seed, (long) arg(shot, 5, 0.0));
            body.pose = GesturePose.pose(gesture, (float) t, body.woman);
            body.shut = gesture == Gesture.SUN && t > 44 && t < 860;
            towel(to, body, gesture, t);
        } else if (shot[0].equals("talk")) { // as the one they talk with sees them, the talk's box still to come (client/npc/TalkFx)
            to.aim(new double[] {Math.sin(view) * 1.9, 1.62, Math.cos(view) * 1.9}, new double[] {Math.cos(view) * 0.62, 1.22, -Math.sin(view) * 0.62}, 58);
            ground(to, 0x7FA05A, 0x789954);
            body.pose = GesturePose.pose(Gesture.valueOf(shot[1]), (float) t, body.woman);
        } else if (shot[0].equals("act")) {
            to.aim(new double[] {Math.sin(view) * 3.6, 1.45, Math.cos(view) * 3.6}, new double[] {0, 1.0, 0}, 38);
            Gesture gesture = Gesture.valueOf(shot[1]);
            if (gesture.abed()) {
                body.shut = gesture == Gesture.WAIT_UP && GesturePose.dozes(t);
                to.aim(new double[] {Math.sin(view) * 3.3 + 0.3, 1.75, Math.cos(view) * 3.3 + 0.35}, new double[] {0.3, 0.35, 0.35}, 38);
                bed(to);
            } else {
                ground(to, 0x7FA05A, 0x789954);
            }
            body.pose = GesturePose.pose(gesture, (float) t, body.woman);
        } else if (shot[0].equals("stun")) { // stun:AWAY:t:LOOK:VIEW[:down[:seed]]: down from a Haki stun t ticks ago, over AWAY degrees from straight back
            double away = Math.toRadians(180.0 + Double.parseDouble(shot[1]));
            double x = Math.sin(away);
            double z = Math.cos(away);
            int down = (int) arg(shot, 5, 60.0);
            long seed = (long) arg(shot, 6, 7.0);
            com.hexhaki.piece.haki.StunFall.Frame fall = com.hexhaki.piece.haki.StunFall.at(t, down, seed);
            to.aim(new double[] {Math.sin(view) * 3.4 + x, 2.3, Math.cos(view) * 3.4 + z}, new double[] {x, 0.35, z}, 42);
            ground(to, 0x7FA05A, 0x789954);
            body.pose = com.hexhaki.piece.haki.StunFall.limp(seed, fall.flat(), -x);
            body.pose[1][7] = 1.0F; // (client/fx/Tumbles turns the head itself)
            body.pose[1][4] = (float) Math.toDegrees(fall.head());
            body.shut = t >= 1.0 && t < down + com.hexhaki.piece.haki.StunFall.GETUP_TICKS * 0.5;
            double turn = Math.atan2(x, z); // client/fx/Tumbles.fallBefore
            body.base = new People.Frame().move(x * fall.slide(), 0.3 * fall.flat(), z * fall.slide()).turn(1, turn).turn(0, fall.angle()).turn(1, -turn);
        } else if (shot[0].equals("stand")) {
            to.aim(new double[] {Math.sin(view) * 3.6, 1.45, Math.cos(view) * 3.6}, new double[] {0, 1.0, 0}, 38);
            ground(to, 0xE3D6A2, 0xDCCE97);
            body.outfit = Swim.outfit(body.woman, body.seed, (long) arg(shot, 5, 0.0));
            body.shut = arg(shot, 6, 0.0) == 1; // (blinking)
            body.clock = arg(shot, 7, 0.0);
            for (com.hexhaki.piece.npc.Stance stance : com.hexhaki.piece.npc.Stance.values()) {
                if (shot[1].equals(stance.name())) { // stand:HIP:0:LOOK:VIEW:-1 (dressed), t past 0: how far into it
                    body.stance = new com.hexhaki.piece.npc.Stance.Now(stance, t < 0, t == 0 ? 1.0F : (float) Math.abs(t));
                    body.outfit = arg(shot, 5, 0.0) < 0 ? 0 : body.outfit;
                }
            }
            if (shot[1].endsWith(".png")) { // a skin of a file, on the figure of LOOK
                body.dress = shot[1];
                body.outfit = 0;
                body.shut |= t == 1;
            }
        } else {
            to.aim(new double[] {Math.sin(view) * 3.4, 1.3, Math.cos(view) * 3.4}, new double[] {0, 0.88, 0}, 38);
            ground(to, 0x7FA05A, 0x789954);
            body.walk = shot[1].equals("NONE") ? null : Walk.valueOf(shot[1]);
            body.swing = (float) t;
            body.amount = (float) arg(shot, 5, 0.75);
            double[] state = new double[4]; // a walk of its own up to here, as client/render/FemaleFigure.sway follows it
            double step = Math.max(0.05, body.amount) / 4.0;
            for (double at = t - 60.0; at < t; at += step) {
                com.hexhaki.piece.FemaleBody.sway(state, com.hexhaki.piece.FemaleBody.gaitUp(at + step, body.amount)
                    - com.hexhaki.piece.FemaleBody.gaitUp(at, body.amount), com.hexhaki.piece.FemaleBody.gaitSide(at + step, body.amount)
                    - com.hexhaki.piece.FemaleBody.gaitSide(at, body.amount), 0.25);
            }
            float full = body.build().chest();
            body.sway = new float[] {com.hexhaki.piece.FemaleBody.rise(state, full), com.hexhaki.piece.FemaleBody.aside(state, full)};
        }
        body.draw(to);
        return to.image();
    }

    /** A bed for two about somebody sitting on the right half of it (the empty half on their left): the wall, the pillows, the quilt. */
    static void bed(People.Canvas to) {
        for (int half = 0; half < 2; half++) {
            double x = half - 0.5;
            flat(to, x + 0.01, x + 0.99, -0.5, 1.5, 0.0, half == 0 ? 0xB0384A : 0xA83345);
            flat(to, x + 0.08, x + 0.92, -0.48, -0.02, 0.10, 0xF2EEE4);
            to.quad(new double[][] {{x + 0.08, 0.10, -0.02}, {x + 0.92, 0.10, -0.02}, {x + 0.92, 0.0, -0.02}, {x + 0.08, 0.0, -0.02}}, null, null, 0xDCD6C8, false);
        }
        to.quad(new double[][] {{-0.5, 0.0, 1.5}, {1.5, 0.0, 1.5}, {1.5, -0.45, 1.5}, {-0.5, -0.45, 1.5}}, null, null, 0x7E5A3A, false);
        to.quad(new double[][] {{-0.5, 0.55, -0.5}, {1.5, 0.55, -0.5}, {1.5, -0.45, -0.5}, {-0.5, -0.45, -0.5}}, null, null, 0x8C6643, false);
    }

    private static void flat(People.Canvas to, double x0, double x1, double z0, double z1, double y, int rgb) {
        to.quad(new double[][] {{x0, y, z0}, {x0, y, z1}, {x1, y, z1}, {x1, y, z0}}, null, null, rgb, false);
    }

    /** client/npc/SwimWear.towel's numbers. */
    static void towel(People.Canvas to, People.Body body, Gesture gesture, double age) {
        double out = gesture == Gesture.SETTLE ? age / 11 : gesture == Gesture.RISE ? (gesture.ticks - age) / 11 : 1;
        out = Math.max(0, Math.min(1, out));
        out = out * out * (3 - 2 * out);
        double far = -1.12 + 1.96 * out;
        double v = (16 + 32 * out) / 64;
        BufferedImage sheet = People.image(People.SKINS + "swim_" + Swim.sheet(body.outfit) + ".png");
        to.quad(new double[][] {{-0.4, 0.022, -1.12}, {-0.4, 0.022, far}, {0.4, 0.022, far}, {0.4, 0.022, -1.12}},
            new double[][] {{56 / 64.0, 0.25}, {56 / 64.0, v}, {1, v}, {1, 0.25}}, sheet, Swim.towel(body.outfit), true);
    }
}
