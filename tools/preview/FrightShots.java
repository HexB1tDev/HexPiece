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
import com.hexhaki.piece.mind.Danger;
import com.hexhaki.piece.mind.Fright;
import com.hexhaki.piece.mind.Fright.Place;
import com.hexhaki.piece.mind.Fright.Stage;
import com.hexhaki.piece.mind.Nature;
import com.hexhaki.piece.mind.Nerve;
import com.hexhaki.piece.mind.Room;
import com.hexhaki.piece.npc.Gesture;
import com.hexhaki.piece.npc.GesturePose;
import com.hexhaki.piece.npc.SeaTalk;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import javax.imageio.ImageIO;

/**
 * A street in which somebody is cut down, and a lone Marine who meets one far too strong (mind/Fright, mind/Nerve played as server/Fear and
 * npc/Wits carry them out): {@code FrightShots street|marine OUT/ WxH FROM-TO:STEP ...}, a frame every STEP ticks.
 */
public final class FrightShots {
    /** Somebody on the street: where they are, which way they face, what they are at. */
    private static final class Actor {
        final String look;
        SeaTalk.Temper temper;
        Fright fright;
        double x;
        double z;
        double yaw;
        double swing;
        double amount;
        double door;
        double aside;
        /** Where it keeps down in its house. */
        double[] keep;
        Gesture gesture = Gesture.NONE;
        int since;
        double fall;
        Nerve.Stance stance;
        boolean flails;
        Stage act = Stage.CALM;

        Actor(String look, double x, double z, double yaw) {
            this.look = look;
            this.x = x;
            this.z = z;
            this.yaw = yaw;
        }

        void act(Gesture g, int now) {
            if (this.gesture != g) {
                this.gesture = g;
                this.since = now;
            }
        }

        void face(double tx, double tz, double most) {
            double to = Math.toDegrees(Math.atan2(this.x - tx, tz - this.z));
            double way = Math.IEEEremainder(to - this.yaw, 360.0);
            this.yaw += Math.max(-most, Math.min(most, way));
        }

        /** A step of {@code speed} blocks toward (tx, tz): true once there. */
        boolean go(double tx, double tz, double speed, boolean turns) {
            double dx = tx - this.x;
            double dz = tz - this.z;
            double l = Math.hypot(dx, dz);
            if (l < 0.12) {
                return true;
            }
            double step = Math.min(l, speed);
            this.x += dx / l * step;
            this.z += dz / l * step;
            this.swing += Math.min(1.0, step * 4.0);
            this.amount += (Math.min(1.0, step * 4.0) - this.amount) * 0.4;
            if (turns) {
                this.face(tx, tz, 24.0);
            }
            return false;
        }
    }

    private static final double WALL = -3.0;

    private FrightShots() {
    }

    public static void main(String[] args) throws Exception {
        String[] size = args[2].split("x");
        int w = Integer.parseInt(size[0]);
        int h = Integer.parseInt(size[1]);
        List<Integer> ticks = new ArrayList<>();
        for (int i = 3; i < args.length; i++) {
            String[] part = args[i].split("[-:]");
            for (int t = Integer.parseInt(part[0]); t <= Integer.parseInt(part[1]); t += Integer.parseInt(part[2])) {
                ticks.add(t);
            }
        }
        boolean street = args[0].equals("street");
        List<Actor> all = street ? street() : marines();
        new File(args[1]).mkdirs();
        ExecutorService pool = Executors.newFixedThreadPool(3);
        List<Future<BufferedImage>> frames = new ArrayList<>();
        int last = ticks.get(ticks.size() - 1);
        for (int now = 0; now <= last; now++) {
            if (street) {
                streetTick(all, now);
            } else {
                marineTick(all, now);
            }
            if (ticks.contains(now)) {
                List<People.Body> bodies = new ArrayList<>();
                for (Actor a : all) {
                    if (a.fall < 1.6) {
                        bodies.add(body(a, now));
                    }
                }
                frames.add(pool.submit(() -> frame(bodies, w, h, street)));
            }
        }
        pool.shutdown();
        for (int i = 0; i < frames.size(); i++) {
            ImageIO.write(frames.get(i).get(), "png", new File(args[1], String.format("%04d.png", i)));
        }
    }

    private static People.Body body(Actor a, int now) {
        People.Body b = PeopleShots.body(a.look);
        b.x = a.x;
        b.z = a.z;
        b.yaw = a.yaw;
        b.swing = (float) a.swing;
        b.amount = (float) a.amount;
        b.pose = a.gesture == Gesture.NONE ? null : GesturePose.pose(a.gesture, (float) (now - a.since), b.woman);
        if (a.fall > 0) { // as the game drops whoever dies
            b.base = new People.Frame().move(a.x, 0, a.z).turnDeg(1, -a.yaw).turnDeg(0, -90.0 * Math.min(1.0, a.fall)).turnDeg(1, a.yaw);
        }
        return b;
    }

    private static List<Actor> street() {
        List<Actor> all = new ArrayList<>();
        all.add(new Actor("pirate_1", 1.9, 1.6, 90.0));
        all.add(new Actor("civilian_8", 0.1, 1.6, -90.0));
        Object[][] who = {{"civilian_45", SeaTalk.Temper.CHATTY, -1.7, 0.6, -90.0, -3.5}, {"civilian_40", SeaTalk.Temper.TIMID, 4.3, 0.2, 90.0, 4.5},
            {"civilian_36", SeaTalk.Temper.KIND, -4.6, 2.4, -70.0, -3.5}, {"civilian_12", SeaTalk.Temper.GRUFF, 6.3, 2.2, 80.0, 4.5}};
        for (Object[] one : who) {
            Actor a = new Actor((String) one[0], (Double) one[2], (Double) one[3], (Double) one[4]);
            a.temper = (SeaTalk.Temper) one[1];
            a.fright = new Fright(Nature.of(a.temper), a.look.hashCode());
            a.door = (Double) one[5];
            a.flails = a.temper == SeaTalk.Temper.CHATTY;
            a.aside = all.size() % 2 == 0 ? -0.33 : 0.33;
            all.add(a);
        }
        return all;
    }

    /** Whoever stands at each door, and until when. */
    private static final java.util.Map<Double, Object[]> DOORS = new java.util.HashMap<>();

    private static boolean watched(Actor a, int now) {
        Object[] watch = DOORS.get(a.door);
        return watch != null && watch[0] != a && now < (Integer) watch[1];
    }

    private static void streetTick(List<Actor> all, int now) {
        Actor pirate = all.get(0);
        Actor victim = all.get(1);
        pirate.amount *= 0.7;
        if (now == 22) {
            for (Actor a : all.subList(2, all.size())) {
                a.fright.alarm(Fright.DEATH, Math.hypot(a.x - victim.x, a.z - victim.z) + 4.0, true, now);
            }
        }
        if (now > 22) {
            victim.fall += 0.09;
        }
        if (now > 150) {
            pirate.go(30.0, 3.0, 0.16, true);
        } else if (now > 40) {
            pirate.yaw += 1.4 * Math.sin(now / 16.0); // looking about
        }
        for (Actor a : all.subList(2, all.size())) {
            a.amount *= 0.7;
            boolean in = a.z < WALL - 0.2;
            Stage stage = a.fright.stage();
            double far = Math.hypot(a.x - pirate.x, a.z - pirate.z);
            if (a.keep == null) {
                List<double[]> taken = new ArrayList<>();
                for (Actor other : all.subList(2, all.size())) {
                    if (other.keep != null) {
                        taken.add(other.keep);
                    }
                }
                int dx = (int) Math.floor(a.door);
                double left = a.door < 0 ? -6.0 : 2.0;
                double right = a.door < 0 ? -1.0 : 7.0;
                int[] at = Room.pick(new int[] {dx, 0, -5}, new int[] {dx, 0, -3}, (x, y, z) -> y == 0 && z >= -7 && z <= -4 && x >= left && x < right, taken,
                    a.look.hashCode());
                a.keep = new double[] {at[0] + 0.5, 0, at[2] + 0.5};
            }
            boolean home = in && Math.hypot(a.x - a.keep[0], a.z - a.keep[2]) < 0.5;
            boolean door = in && Math.hypot(a.x - a.door, a.z - (WALL - 0.55)) < 0.3;
            if (now % 5 == 0 && stage == Stage.HIDE && watched(a, now)) {
                a.fright.waits(now);
            }
            if (now % 5 == 0) {
                Place place = stage == Stage.MOURN ? Math.hypot(a.x - victim.x, a.z - victim.z) < 1.9 ? Place.DOOR : Place.WAY
                    : stage == Stage.PEEK ? door ? Place.DOOR : Place.WAY : home ? Place.THERE : Place.WAY;
                stage = a.fright.step(new Fright.In(now, now > 150 ? far * 1.6 : far, !in && now < 200 || door && far < 18.0, false, false, place));
            }
            if (stage == Stage.PEEK) {
                DOORS.put(a.door, new Object[] {a, now + 40});
            } else if (a.act == Stage.PEEK) {
                DOORS.remove(a.door);
            }
            if (stage == Stage.OUT && a.act != Stage.OUT) {
                int after = 30;
                for (Actor other : all.subList(2, all.size())) {
                    if (other != a && other.door == a.door) {
                        other.fright.called(now, after);
                        after += 45;
                    }
                }
            }
            a.act = stage;
            switch (stage) {
                case START -> {
                    a.act(Gesture.GASP, now);
                    a.face(victim.x, victim.z, 30.0);
                }
                case RUN -> {
                    a.act(a.flails ? Gesture.PANIC : Gesture.NONE, now);
                    in(a, a.keep[0], a.keep[2], 0.27);
                }
                case LOOK -> {
                    a.act(Gesture.GLANCE, now);
                    a.face(pirate.x, pirate.z, 26.0);
                }
                case HIDE -> {
                    if (in(a, a.keep[0], a.keep[2], 0.1)) {
                        a.act(Gesture.HUDDLE, now);
                    } else {
                        a.act(Gesture.NONE, now);
                    }
                }
                case PEEK -> {
                    if (a.fright.arrived()) {
                        a.act(Gesture.PEEK, now);
                        a.face(a.x, 9.0, 18.0);
                    } else {
                        a.act(Gesture.NONE, now);
                        in(a, a.door, WALL - 0.55, 0.1);
                    }
                }
                case OUT -> {
                    boolean there = a.z >= WALL ? a.go(a.door + a.aside * 3.5, 0.0, 0.09, true) : a.go(a.door, WALL + 0.4, 0.09, true);
                    a.act(there && a.z > WALL + 1.0 ? Gesture.LOOKOUT : Gesture.NONE, now);
                }
                case MOURN -> {
                    if (a.fright.arrived()) {
                        a.act(Gesture.MOURN, now);
                        a.face(victim.x, victim.z, 14.0);
                    } else {
                        a.act(Gesture.NONE, now);
                        double turn = Math.PI * (0.25 + 0.5 * all.indexOf(a)); // (each at a side of their own)
                        a.go(victim.x + 1.5 * Math.cos(turn), victim.z + 1.5 * Math.sin(turn), 0.09, true);
                    }
                }
                default -> a.act(Gesture.NONE, now);
            }
        }
    }

    /** Through its door to (x, z) behind it. */
    private static boolean in(Actor a, double x, double z, double speed) {
        if (a.z > WALL + 0.35 || a.z > WALL - 0.5 && Math.abs(a.x - a.door) < 0.4 && a.z > z) {
            a.go(a.door, a.z > WALL + 0.35 ? WALL : WALL - 0.7, speed, true);
            return false;
        }
        return a.go(x, z, speed, true);
    }

    private static List<Actor> marines() {
        List<Actor> all = new ArrayList<>();
        all.add(new Actor("pirate_3", 4.6, 1.0, 90.0));
        all.add(new Actor("marine_1", -0.5, 1.0, -90.0));
        for (int i = 0; i < 4; i++) {
            all.add(new Actor("marine_" + (i + 2), -13.0 - i * 1.1, -1.0 + i * 1.3, -90.0));
        }
        return all;
    }

    /** One Marine, one Yonko; four more Marines come running to its call. */
    private static void marineTick(List<Actor> all, int now) {
        Actor yonko = all.get(0);
        Actor one = all.get(1);
        double recruit = Danger.fighter(1, 1.0, true, 1.0);
        yonko.amount *= 0.7;
        if (now > 10) {
            double near = 99;
            for (Actor a : all.subList(1, all.size())) {
                near = Math.min(near, Math.hypot(a.x - yonko.x, a.z - yonko.z));
            }
            if (near > 4.5) {
                yonko.go(-20.0, 1.0, 0.06, true);
            }
        }
        double beside = 0;
        for (Actor a : all.subList(2, all.size())) {
            a.amount *= 0.7;
            if (Math.hypot(a.x - one.x, a.z - one.z) < 5.0) {
                beside += recruit * 2.2;
            }
        }
        one.amount *= 0.7;
        if (now >= 12 && now % 20 == 12) {
            one.stance = Nerve.stance(Nerve.odds(recruit, beside, 62.0, SeaTalk.Temper.DUTIFUL), one.stance, beside == 0, false, false);
        }
        if (one.stance == null) {
            one.face(yonko.x, yonko.z, 20.0);
        } else if (one.stance == Nerve.Stance.RALLY) {
            boolean calls = now < 70;
            if (calls) {
                one.act(Gesture.CALL, now);
                one.face(-20, 1, 14.0);
            } else {
                one.act(Gesture.NONE, now);
            }
            one.go(-7.0, 1.0, calls ? 0.03 : 0.12, false);
        } else {
            one.act(Gesture.NONE, now);
            one.face(yonko.x, yonko.z, 20.0);
            if (one.x < yonko.x - 4.2) {
                one.go(yonko.x - 4.0, 1.0, 0.12, true);
            }
        }
        for (int i = 2; i < all.size(); i++) {
            Actor a = all.get(i);
            if (now > 60) {
                double side = Nerve.side(i - 1, 5);
                boolean near = beside > 0;
                double tx = near ? yonko.x - Math.cos(side) * 4.0 : one.x - 1.4;
                double tz = near ? yonko.z + Math.sin(side) * 3.4 : one.z + (i - 3.5) * 1.1;
                if (a.go(tx, tz, 0.17, true)) {
                    a.face(yonko.x, yonko.z, 20.0);
                }
            }
        }
    }

    private static BufferedImage frame(List<People.Body> bodies, int w, int h, boolean street) throws Exception {
        People.Canvas to = new People.Canvas(w, h, 2);
        to.sky(0x7FB8E6, 0xD6ECF5);
        if (street) {
            to.aim(new double[] {0.6, 8.2, 5.6}, new double[] {0.6, 0.0, -2.3}, 44);
        } else {
            to.aim(new double[] {-1.6, 3.2, 10.4}, new double[] {-1.6, 0.9, 0.6}, 40);
        }
        for (int x = -16; x < 16; x++) {
            for (int z = -12; z < 9; z++) {
                boolean road = z >= 0 && z < 4;
                int even = road ? 0xC9B184 : 0x7FA05A;
                int odd = road ? 0xC0A87B : 0x789954;
                to.quad(new double[][] {{x, 0, z}, {x + 1, 0, z}, {x + 1, 0, z + 1}, {x, 0, z + 1}}, null, null, (x + z & 1) == 0 ? even : odd, false);
            }
        }
        if (street) {
            house(to, -6.2, -0.8, -3.5, 0xE7DCC3);
            house(to, 1.8, 7.2, 4.5, 0xD8C6A6);
        }
        for (People.Body body : bodies) {
            body.draw(to);
        }
        return to.image();
    }

    /** A house from {@code x0} to {@code x1} with an open door about {@code door}, its roof off and its front cut low, so that one looks in. */
    private static void house(People.Canvas to, double x0, double x1, double door, int wall) {
        People.Frame f = new People.Frame();
        double back = WALL - 4.0;
        double low = 0.75;
        to.box(f, x0, 0, WALL - 0.12, door - 0.55, low, WALL + 0.12, null, wall);
        to.box(f, door + 0.55, 0, WALL - 0.12, x1, low, WALL + 0.12, null, wall);
        to.box(f, x0, 0, back - 0.1, x1, 2.4, back + 0.1, null, wall);
        for (int x = (int) Math.floor(x0); x < x1; x++) {
            for (int z = -7; z < -3; z++) {
                double a = Math.max(x0, x);
                double b = Math.min(x1, x + 1);
                to.quad(new double[][] {{a, 0.01, z}, {b, 0.01, z}, {b, 0.01, z + 1}, {a, 0.01, z + 1}}, null, null, (x + z & 1) == 0 ? 0xA9835A : 0x9F7A52, false);
            }
        }
        to.box(f, x0 - 0.1, 0, back, x0 + 0.1, 1.6, WALL, null, wall);
        to.box(f, x1 - 0.1, 0, back, x1 + 0.1, 1.6, WALL, null, wall);
        for (double x : new double[] {door - 0.6, door + 0.6}) {
            to.box(f, x - 0.09, 0, WALL - 0.16, x + 0.09, 2.1, WALL + 0.16, null, 0x6B4A2E);
        }
        to.box(f, door - 0.69, 2.05, WALL - 0.16, door + 0.69, 2.2, WALL + 0.16, null, 0x6B4A2E);
        to.box(f, door + 0.5, 0, WALL + 0.1, door + 0.6, 2.05, WALL + 1.0, null, 0x8C6643); // (the door, swung open)
    }
}
