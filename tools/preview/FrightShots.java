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
 * npc/Wits carry them out), somebody held up in the street and the player's own family laughing at it (mind/Holdup, as server/HoldupServer
 * carries it out), a whole street at the siren of a Buster Call: {@code FrightShots street|marine|holdup|own|buster OUT/ WxH FROM-TO:STEP ...}, a frame every STEP ticks.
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
        /** A gun in its hand; how far up it is (0..1). */
        boolean gun;
        double aims;
        long next;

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
        String scene = args[0];
        List<Actor> all = street ? street() : scene.equals("holdup") ? holdup() : scene.equals("own") ? own() : scene.equals("buster") ? buster() : marines();
        new File(args[1]).mkdirs();
        ExecutorService pool = Executors.newFixedThreadPool(3);
        List<Future<BufferedImage>> frames = new ArrayList<>();
        int last = ticks.get(ticks.size() - 1);
        for (int now = 0; now <= last; now++) {
            if (street) {
                streetTick(all, now);
            } else if (scene.equals("holdup")) {
                holdupTick(all, now);
            } else if (scene.equals("own")) {
                ownTick(all, now);
            } else if (scene.equals("buster")) {
                busterTick(all, now);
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
                List<double[]> flying = new ArrayList<>();
                for (double[] s : STONES) {
                    double[] one = java.util.Arrays.copyOf(s, 7);
                    one[6] = now - s[4];
                    flying.add(one);
                }
                java.util.Map<Integer, Double> up = new java.util.HashMap<>();
                for (Actor a : all) {
                    if (a.gun && a.fall < 1.6) {
                        up.put(all.indexOf(a), a.aims);
                    }
                }
                frames.add(pool.submit(() -> frame(bodies, w, h, scene, flying, up)));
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
        if (a.gun && a.gesture == Gesture.NONE) {
            float[][] p = new float[6][8];
            p[2][3] = (float) (-18.0 - 72.0 * a.aims);
            p[2][4] = (float) (-5.0 * a.aims);
            p[2][7] = 1.0F;
            b.pose = p;
        }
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

    /** A street about its day: women, men, children, and a Marine and a pirate who have nowhere to go. */
    private static List<Actor> buster() {
        List<Actor> all = new ArrayList<>();
        Object[][] who = {{"civilian_45", SeaTalk.Temper.CHATTY, -1.7, 1.4, -90.0, -3.5, true}, {"civilian_8", SeaTalk.Temper.KIND, -0.4, 1.5, 90.0, -3.5, false},
            {"civilian_40", SeaTalk.Temper.TIMID, 4.6, 0.7, 60.0, 4.5, true}, {"civilian_12", SeaTalk.Temper.GRUFF, 6.6, 2.4, 100.0, 4.5, false},
            {"child_4", SeaTalk.Temper.CHEERFUL, 1.7, 2.7, -60.0, 4.5, true}, {"child_7", SeaTalk.Temper.SHY, 2.6, 3.4, 120.0, 4.5, true},
            {"civilian_36", SeaTalk.Temper.SHREWD, -5.6, 2.8, -70.0, -3.5, true}, {"marine_1", SeaTalk.Temper.EASY, 9.0, 1.0, 90.0, 0.0, false},
            {"pirate_3", SeaTalk.Temper.ROWDY, -8.0, 1.0, -90.0, 0.0, false}};
        for (Object[] one : who) {
            Actor a = new Actor((String) one[0], (Double) one[2], (Double) one[3], (Double) one[4]);
            a.temper = (SeaTalk.Temper) one[1];
            a.fright = new Fright(Nature.of(a.temper), a.look.hashCode());
            a.door = (Double) one[5];
            a.flails = (Boolean) one[6];
            all.add(a);
        }
        return all;
    }

    /** The siren goes at 14; each understands it a moment later, as server/BusterServer has them do, and runs until it is over. */
    private static void busterTick(List<Actor> all, int now) {
        for (int i = 0; i < all.size(); i++) {
            Actor a = all.get(i);
            a.amount *= 0.7;
            boolean fighter = a.door == 0.0;
            if (now < 14 + i * 5 % 24) {
                continue;
            }
            if (fighter) {
                double turn = now / 22 % 2 == 0 ? 1.0 : -1.0;
                a.go(a.x + turn * 6.0 * (i % 2 == 0 ? 1.0 : -1.0), 1.0 + 1.3 * Math.sin(now / 9.0 + i), 0.27, true);
                continue;
            }
            a.fright.doom(900, now);
            if (a.keep == null) {
                List<double[]> taken = new ArrayList<>();
                for (Actor other : all) {
                    if (other.keep != null) {
                        taken.add(other.keep);
                    }
                }
                int dx = (int) Math.floor(a.door);
                double left = a.door < 0 ? -6.0 : 2.0;
                double right = a.door < 0 ? -1.0 : 7.0;
                int[] at = Room.pick(new int[] {dx, 0, -5}, new int[] {dx, 0, -3}, (x, y, z) -> y == 0 && z >= -7 && z <= -4 && x >= left && x < right, taken, a.look.hashCode());
                a.keep = new double[] {at[0] + 0.5, 0, at[2] + 0.5};
            }
            boolean home = a.z < WALL - 0.2 && Math.hypot(a.x - a.keep[0], a.z - a.keep[2]) < 0.5;
            Stage stage = now % 5 == 0 ? a.fright.step(new Fright.In(now, Fright.GONE, false, false, false, home ? Place.THERE : Place.WAY)) : a.fright.stage();
            switch (stage) {
                case START -> {
                    a.act(Gesture.GASP, now);
                    a.face(2.0, 30.0, 30.0);
                }
                case RUN -> {
                    a.act(a.flails ? Gesture.PANIC : Gesture.NONE, now);
                    in(a, a.keep[0], a.keep[2], 0.27);
                }
                default -> {
                    if (in(a, a.keep[0], a.keep[2], 0.1)) {
                        a.act(Gesture.HUDDLE, now);
                    }
                }
            }
        }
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

    /** Stones on their way: from, to, when they left. */
    private static final List<double[]> STONES = new ArrayList<>();
    private static com.hexhaki.piece.mind.Holdup.Held held;
    private static com.hexhaki.piece.mind.Holdup.Ward ward;

    private static List<Actor> holdup() {
        List<Actor> all = new ArrayList<>();
        Actor robber = new Actor("pirate_3", 2.9, 1.8, 90.0);
        robber.gun = true;
        all.add(robber);
        all.add(new Actor("civilian_30", -0.4, 1.8, -90.0));
        Object[][] who = {{"civilian_12", -5.6, -2.4, -60.0}, {"civilian_45", -5.8, 3.2, -100.0}, {"civilian_9", -2.4, -5.4, -30.0}, {"civilian_36", 3.0, -6.0, 0.0}};
        for (Object[] one : who) {
            all.add(new Actor((String) one[0], (Double) one[1], (Double) one[2], (Double) one[3]));
        }
        for (int i = 0; i < 2; i++) {
            Actor marine = new Actor("marine_" + (i + 1), 14.0 + i * 1.3, 0.2 + i * 2.6, 90.0);
            marine.gun = true;
            all.add(marine);
        }
        int seed = 0;
        while (com.hexhaki.piece.mind.Holdup.react(SeaTalk.Temper.TIMID, seed, 4.0) != com.hexhaki.piece.mind.Holdup.React.HANDS) {
            seed++;
        }
        held = new com.hexhaki.piece.mind.Holdup.Held(SeaTalk.Temper.TIMID, seed, 4.0, false, 12);
        return all;
    }

    /** The gun comes up; the hands go up; the street stands together and throws; two Marines, guns up, not a shot; it is put down, and whoever held it goes. */
    private static void holdupTick(List<Actor> all, int now) {
        Actor robber = all.get(0);
        Actor victim = all.get(1);
        for (Actor a : all) {
            a.amount *= 0.7;
        }
        boolean aimed = now >= 10 && now < 236;
        robber.aims += ((aimed ? 1.0 : 0.0) - robber.aims) * 0.3;
        if (now < 262) {
            if (now < 150) {
                robber.face(victim.x, victim.z, 20.0);
            }
        } else {
            robber.gun = now < 268;
            robber.go(6.0, 12.0, 0.15, true);
        }
        if (now >= 12) {
            switch (held.step(now, aimed)) {
                case START -> victim.act(Gesture.GASP, now);
                case UP, DOWN -> victim.act(Gesture.HANDS_UP, now);
                case RUN -> {
                    victim.act(Gesture.NONE, now);
                    victim.go(-9.0, -1.0, 0.2, true);
                }
                default -> {
                }
            }
        }
        for (int i = 2; i < 6; i++) {
            Actor a = all.get(i);
            if (now < 26 + i * 4) {
                continue;
            }
            if (now < 40 + i * 4) {
                a.act(Gesture.GASP, now);
                a.face(robber.x, robber.z, 24.0);
                continue;
            }
            double[][] spots = {{-3.0, 0.0}, {-2.6, 4.6}, {-0.9, -2.4}, {2.4, -3.0}};
            double[] at = spots[i - 2];
            if (a.gesture == Gesture.GASP) {
                a.act(Gesture.NONE, now);
                a.next = now + 26 + i * 7;
            }
            if (a.gesture == Gesture.THROW) {
                a.face(robber.x, robber.z, 20.0);
                if (now - a.since == 9) {
                    STONES.add(new double[] {a.x, a.z, robber.x, robber.z, now, i % 2 == 0 ? 0.0 : 0.5});
                }
                if (now - a.since >= Gesture.THROW.ticks) {
                    a.act(Gesture.NONE, now);
                }
            } else if (a.go(at[0], at[1], 0.12, true)) {
                a.face(robber.x, robber.z, 20.0);
                if (now >= 262) {
                    a.act(now > 285 ? Gesture.CHEER : Gesture.NONE, now);
                } else if (now >= a.next && now < 230) {
                    a.act(Gesture.THROW, now);
                    a.next = now + 62;
                }
            }
        }
        STONES.removeIf(s -> now - s[4] > 12);
        for (Actor marine : all.subList(6, 8)) {
            int i = all.indexOf(marine) - 6;
            if (now < 96) {
                continue;
            }
            boolean there = marine.go(6.2 + i * 0.7, -1.4 + i * 1.7, 0.16, true);
            marine.face(robber.x, robber.z, 30.0);
            marine.aims += ((there || now > 118 ? 1.0 : 0.0) - marine.aims) * 0.3;
            if (now > 290) {
                marine.aims *= 0.7;
            }
        }
        if (now > 150 && now < 262) {
            robber.face(now % 60 < 30 && now < 236 ? victim.x : 7.6, now % 60 < 30 && now < 236 ? victim.z : 1.9, 9.0);
        }
    }

    private static List<Actor> own() {
        List<Actor> all = new ArrayList<>();
        Actor player = new Actor("pirate_3", 2.6, 1.8, 90.0);
        player.gun = true;
        all.add(player);
        all.add(new Actor("civilian_9", -0.4, 1.0, -90.0));
        all.add(new Actor("civilian_30", -0.6, 2.7, -95.0));
        return all;
    }

    /** The player's own: two fingers back at it, and a good laugh. */
    private static void ownTick(List<Actor> all, int now) {
        Actor player = all.get(0);
        player.aims += ((now >= 6 && now < 70 ? 1.0 : 0.0) - player.aims) * 0.3;
        all.get(1).act(now < 14 ? Gesture.NONE : now < 14 + Gesture.FINGERS.ticks ? Gesture.FINGERS : Gesture.LAUGH, now);
        all.get(2).act(now < 22 ? Gesture.NONE : now < 60 ? Gesture.LAUGH : Gesture.CROSS, now);
    }

    /** A pistol in the hand of {@code body}: the barrel on along the arm, its grip in the fist. */
    private static void gun(People.Canvas to, People.Body body) {
        People.Frame f = body.parts[2].copy().move(-0.5 / 16, 9.2 / 16, 0).turnDeg(0, 90.0);
        double u = 1 / 16.0;
        to.box(f, -0.8 * u, -1.6 * u, -7.0 * u, 0.8 * u, 0.2 * u, 2.2 * u, null, 0x5B3A22);
        to.box(f, -0.55 * u, -2.3 * u, -9.0 * u, 0.55 * u, -1.2 * u, 0.6 * u, null, 0x8C8F98);
        to.box(f, -0.7 * u, -0.4 * u, 0.4 * u, 0.7 * u, 3.4 * u, 2.4 * u, null, 0x4A2E1A);
    }

    private static BufferedImage frame(List<People.Body> bodies, int w, int h, String scene, List<double[]> stones, java.util.Map<Integer, Double> guns)
        throws Exception {
        boolean street = scene.equals("street") || scene.equals("buster");
        People.Canvas to = new People.Canvas(w, h, 2);
        to.sky(0x7FB8E6, 0xD6ECF5);
        if (scene.equals("buster")) {
            to.aim(new double[] {0.6, 8.6, 9.6}, new double[] {0.6, 0.2, -1.2}, 47);
        } else if (street) {
            to.aim(new double[] {0.6, 8.2, 5.6}, new double[] {0.6, 0.0, -2.3}, 44);
        } else if (scene.equals("holdup")) {
            to.aim(new double[] {5.0, 4.3, 9.6}, new double[] {1.7, 0.7, 0.6}, 47);
        } else if (scene.equals("own")) {
            to.aim(new double[] {4.9, 2.6, 5.4}, new double[] {0.7, 0.95, 1.8}, 40);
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
        for (int i = 0; i < bodies.size(); i++) {
            bodies.get(i).draw(to);
            if (guns.containsKey(i)) {
                gun(to, bodies.get(i));
            }
        }
        for (double[] s : stones) {
            double k = s[6] / 12.0;
            double x = s[0] + (s[2] - s[0]) * k;
            double z = s[1] + (s[3] - s[1]) * k + s[5] * k;
            double y = 1.5 + 1.1 * Math.sin(Math.PI * k) - 0.4 * k;
            to.box(new People.Frame().move(x, y, z).turnDeg(0, s[6] * 40).turnDeg(1, s[6] * 25), -0.12, -0.12, -0.12, 0.12, 0.12, 0.12, null, 0x8A8A8A);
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
