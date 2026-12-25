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
import com.hexhaki.piece.mind.Awe;
import com.hexhaki.piece.mind.Bond;
import com.hexhaki.piece.npc.Gesture;
import com.hexhaki.piece.npc.GesturePose;
import com.hexhaki.piece.npc.KinLines;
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
 * A player's own as somebody comes for the player from behind (mind/Bond played as server/Bonds carries it out, the words of npc/KinLines):
 * their partner, a child and one who lives aboard their ship. {@code BondShots OUT/ WxH FROM-TO:STEP}.
 */
public final class BondShots {
    /** When the raider comes into sight, the player has turned round, the raider has had enough. */
    private static final int COMES = 14;
    private static final int TURNS = 58;
    private static final int LEAVES = 236;

    private static final class One {
        String look;
        double x;
        double z;
        double yaw;
        double swing;
        double amount;
        Gesture gesture = Gesture.NONE;
        int since;
        int crossed;
        float[][] from;
        float[][] last;
        Bond bond;
        Awe.Who who;
        SeaTalk.Temper temper;
        String says = "";
        int until;
        int next = 1 << 30;
        int loose = -1;
        boolean spoke;
        String say = "";
        int sayUntil;

        One(String look, double x, double z, double yaw) {
            this.look = look;
            this.x = x;
            this.z = z;
            this.yaw = yaw;
        }

        void act(Gesture g, int now) {
            if (this.gesture != g) {
                this.from = this.last;
                this.crossed = now;
                this.gesture = g;
                this.since = now;
            }
        }

        /** Toward (tx, tz) at {@code speed} a tick; true once there. */
        boolean walks(double tx, double tz, double speed) {
            double off = Math.hypot(tx - this.x, tz - this.z);
            if (off < 0.12) {
                this.amount *= 0.6;
                return true;
            }
            double step = Math.min(speed, off);
            this.x += (tx - this.x) / off * step;
            this.z += (tz - this.z) / off * step;
            this.swing += step * 3.2;
            this.amount += (Math.min(1.0, speed * 5.0) - this.amount) * 0.4;
            return false;
        }

        void turns(double tx, double tz, double most) {
            double to = Math.toDegrees(Math.atan2(this.x - tx, tz - this.z));
            double way = Math.IEEEremainder(to - this.yaw, 360.0);
            this.yaw += Math.max(-most, Math.min(most, way));
        }
    }

    private BondShots() {
    }

    public static void main(String[] args) throws Exception {
        String[] size = args[1].split("x");
        String[] span = args[2].split("[-:]");
        int w = Integer.parseInt(size[0]);
        int h = Integer.parseInt(size[1]);
        One player = new One("pirate_2", -0.6, 0.0, 90.0);
        One raider = new One("pirate_7", 15.0, 0.9, 90.0);
        One love = new One("civilian_9", -2.7, -0.9, -90.0);
        One child = new One("civilian_40", -2.4, 0.9, -90.0);
        One crew = new One("civilian_12", -3.7, -2.2, -90.0);
        love.who = Awe.Who.LOVE;
        love.temper = SeaTalk.Temper.TIMID;
        child.who = Awe.Who.CHILD;
        child.temper = SeaTalk.Temper.CHEEKY;
        crew.who = Awe.Who.CREW;
        crew.temper = SeaTalk.Temper.GRUFF;
        List<One> own = List.of(love, child, crew);
        for (One one : own) {
            one.bond = new Bond(one.who, one.temper);
        }
        double[][] stone = new double[1][];
        double[] fly = new double[3];
        int word = 0;
        new File(args[0]).mkdirs();
        ExecutorService pool = Executors.newFixedThreadPool(3);
        List<Future<BufferedImage>> frames = new ArrayList<>();
        for (int now = 0; now <= Integer.parseInt(span[1]); now++) {
            boolean there = now >= COMES && now < LEAVES + 34;
            if (now >= COMES && now < LEAVES) {
                raider.turns(player.x, player.z, 20.0);
                if (raider.walks(player.x + (now < 150 ? 7.0 : 5.2), 0.9, 0.12)) {
                    raider.act(Gesture.FISTS, now);
                } else {
                    raider.act(Gesture.NONE, now);
                }
            } else if (now >= LEAVES) {
                raider.act(Gesture.NONE, now);
                raider.turns(20.0, 0.9, 24.0);
                raider.walks(26.0, 0.9, 0.24);
            }
            if (now >= TURNS) {
                player.turns(now < LEAVES + 90 ? raider.x : love.x, now < LEAVES + 90 ? raider.z : love.z, 14.0);
            }
            double gap = Math.hypot(raider.x - player.x, raider.z - player.z);
            int behind = 0;
            int beside = 0;
            for (One one : own) {
                Bond.Stage was = one.bond.stage();
                if (now == COMES + 6) {
                    String way = Bond.way(player.yaw, raider.x - player.x, raider.z - player.z);
                    one.bond.alarm(one == love && Bond.worth(way, gap, 1, 6.0), now);
                    if (one == love) {
                        one.says = KinLines.pick(one.who, Bond.call(way, 1, 6.0), one.temper.name(), 0, "Rei");
                        one.until = now + 60;
                        word = now + 60;
                    }
                }
                double off = Math.hypot(player.x - one.x, player.z - one.z);
                Bond.Stage stage = now % 5 == 0 ? one.bond.step(new Bond.In(now, there ? 1 : 0, Math.hypot(raider.x - one.x, raider.z - one.z), off, 1.4, 1.0, 0.45,
                    false, one == love)) : one.bond.stage();
                if (stage != was) {
                    one.act(stage == Bond.Stage.WARN || stage == Bond.Stage.TEND ? stage.gesture : Gesture.NONE, now);
                    one.next = stage == Bond.Stage.BESIDE ? now + 40 : 1 << 30;
                    String say = stage == Bond.Stage.BEHIND ? "cover" : stage == Bond.Stage.BESIDE ? "stand" : stage == Bond.Stage.TEND ? "tend" : "";
                    one.say = say;
                    one.sayUntil = now + 90;
                }
                if (!one.say.isEmpty() && now >= word && now <= one.sayUntil) {
                    one.says = KinLines.pick(one.who, one.say, one.temper.name(), one == child ? 8 : one.say.equals("cover") ? 23 : 21, one == child ? "Mom" : "Rei");
                    one.say = "";
                    one.until = now + 64;
                    word = now + 56;
                }
                switch (stage) {
                    case START, WARN -> {
                        one.turns(raider.x, raider.z, 28.0);
                        one.amount *= 0.6;
                    }
                    case BEHIND, BESIDE -> {
                        boolean by = stage == Bond.Stage.BESIDE;
                        double[] spot = Bond.spot(player.x, player.z, List.of(new double[] {raider.x, raider.z}), by, by ? 1 + beside++ : behind++);
                        if (one.loose >= 0) {
                            if (now == one.loose) {
                                stone[0] = new double[] {one.x, 1.9, one.z};
                                double far = Math.hypot(raider.x - one.x, raider.z - one.z);
                                fly[0] = (raider.x - one.x) / far * 0.75;
                                fly[1] = 0.1;
                                fly[2] = (raider.z - one.z) / far * 0.75;
                            }
                            if (now > one.loose + 20) {
                                one.loose = -1;
                            }
                        } else if (one.walks(spot[0], spot[1], 0.17)) {
                            one.turns(raider.x, raider.z, 20.0);
                            one.act(stage.gesture, now);
                            if (now >= one.next && now < LEAVES) {
                                one.next = now + 90;
                                one.loose = now + 9;
                                one.act(Gesture.THROW, now);
                            }
                        } else {
                            one.act(Gesture.NONE, now);
                            one.turns(spot[0], spot[1], 24.0);
                        }
                    }
                    case AFTER, TEND -> {
                        double a = one == love ? 0.5 : one == child ? -1.4 : 2.4;
                        if (one.walks(player.x - Math.cos(a) * 1.35, player.z - Math.sin(a) * 1.35, stage == Bond.Stage.TEND ? 0.0 : 0.13)) {
                            one.amount *= 0.5;
                        }
                        one.turns(player.x, player.z, 20.0);
                        if (!one.spoke && now >= word && stage == Bond.Stage.AFTER) {
                            one.spoke = true;
                            one.says = KinLines.pick(one.who, one == love ? "hurt" : "after", one.temper.name(), 30, one == child ? "Mom" : "Rei");
                            one.until = now + 60;
                            word = now + 50;
                        }
                    }
                    default -> one.amount *= 0.6;
                }
            }
            if (stone[0] != null) {
                for (int i = 0; i < 3; i++) {
                    stone[0][i] += fly[i];
                }
                fly[1] -= 0.018;
                if (stone[0][0] > raider.x - 0.2 || stone[0][1] < 0.1) {
                    if (stone[0][1] > 0.3) {
                        raider.act(Gesture.STAGGER, now);
                    }
                    stone[0] = null;
                }
            }
            if (now >= Integer.parseInt(span[0]) && (now - Integer.parseInt(span[0])) % Integer.parseInt(span[2]) == 0) {
                List<People.Body> bodies = new ArrayList<>();
                List<Object[]> words = new ArrayList<>();
                for (One one : List.of(player, raider, love, child, crew)) {
                    bodies.add(body(one, one == child, now));
                    if (now < one.until) {
                        words.add(new Object[] {one.x, one == child ? 1.35 : 2.05, one.z, one.says});
                    }
                }
                double[] at = stone[0] == null ? null : stone[0].clone();
                int t = now;
                frames.add(pool.submit(() -> AweShots.frame(bodies, words, List.of(), 0, 0, t, w, h, new double[] {-0.4, 3.6, 10.4, 0.6, 1.05, 0.0, 40}, to -> {
                    if (at != null) {
                        for (int side = 0; side < 3; side++) {
                            double[][] q = new double[4][];
                            for (int i = 0; i < 4; i++) {
                                double u = (i == 0 || i == 3 ? -1 : 1) * 0.1;
                                double v = (i < 2 ? -1 : 1) * 0.1;
                                q[i] = side == 0 ? new double[] {at[0] + u, at[1] + v, at[2] + 0.1} : side == 1 ? new double[] {at[0] + u, at[1] + 0.1, at[2] - v}
                                    : new double[] {at[0] - 0.1, at[1] + v, at[2] + u};
                            }
                            to.quad(q, null, null, side == 0 ? 0x7A7A7A : side == 1 ? 0x9A9A9A : 0x666666, false);
                        }
                    }
                })));
            }
        }
        pool.shutdown();
        for (int i = 0; i < frames.size(); i++) {
            ImageIO.write(frames.get(i).get(), "png", new File(args[0], String.format("%04d.png", i)));
        }
    }

    private static People.Body body(One one, boolean child, int now) {
        People.Body b = PeopleShots.body(one.look);
        b.x = one.x;
        b.z = one.z;
        b.yaw = one.yaw;
        b.swing = (float) one.swing;
        b.amount = (float) one.amount;
        float[][] pose = one.gesture == Gesture.NONE ? null : GesturePose.pose(one.gesture, Math.min(now - one.since, one.gesture.ticks), b.woman);
        if (one.from != null && now - one.crossed < GesturePose.CROSS) {
            pose = GesturePose.cross(one.from, pose == null ? GesturePose.pose(Gesture.NONE, 0.0F) : pose, now - one.crossed);
        }
        one.last = pose;
        b.pose = pose;
        if (child) {
            b.base = new People.Frame().move(one.x, 0, one.z).size(0.62, 0.62, 0.62);
        }
        return b;
    }
}
