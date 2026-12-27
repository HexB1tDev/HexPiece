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
import com.hexhaki.piece.haki.Bolt;
import com.hexhaki.piece.haki.ConquerorStorm;
import com.hexhaki.piece.haki.ConquerorWill;
import com.hexhaki.piece.haki.StunFall;
import com.hexhaki.piece.mind.Awe;
import com.hexhaki.piece.npc.ConquerorLines;
import com.hexhaki.piece.npc.Gesture;
import com.hexhaki.piece.npc.GesturePose;
import com.hexhaki.piece.npc.SeaTalk;
import com.hexhaki.piece.ui.SpeechBubble;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import javax.imageio.ImageIO;

/**
 * A street under a player's Conqueror's Haki (mind/Awe played as server/HakiAwe carries it out, the words of npc/ConquerorLines): the
 * player's own behind them, two of the town and a Marine felled by it, three past its reach.
 * {@code AweShots WILL OUT/ WxH FROM-TO:STEP}, WILL one of haki/ConquerorWill's.
 */
public final class AweShots {
    private static final int LETS = 14;
    private static final int DOWN = 58;

    private static final class Actor {
        final String look;
        final Awe.Who who;
        final SeaTalk.Temper temper;
        final double z;
        final boolean felled;
        final boolean child;
        double x;
        double yaw;
        double swing;
        double amount;
        int seed;
        Awe awe;
        Gesture gesture = Gesture.NONE;
        int since;
        float[][] from;
        float[][] last;
        int crossed;
        double tilt;
        String says = "";
        int until;
        int wants = -1;

        Actor(String look, Awe.Who who, SeaTalk.Temper temper, double x, double z, boolean felled, boolean child) {
            this.look = look;
            this.who = who;
            this.temper = temper;
            this.x = x;
            this.z = z;
            this.felled = felled;
            this.child = child;
            this.yaw = x < 0 ? -90.0 : 90.0;
        }
    }

    private AweShots() {
    }

    public static void main(String[] args) throws Exception {
        ConquerorWill will = ConquerorWill.valueOf(args[0]);
        String[] size = args[2].split("x");
        String[] span = args[3].split("[-:]");
        int w = Integer.parseInt(size[0]);
        int h = Integer.parseInt(size[1]);
        List<Actor> all = new ArrayList<>();
        all.add(new Actor("civilian_9", Awe.Who.LOVE, SeaTalk.Temper.KIND, -3.4, -1.9, false, false));
        all.add(new Actor("civilian_40", Awe.Who.CHILD, SeaTalk.Temper.CHEEKY, -3.0, 0.9, false, true));
        all.add(new Actor("pirate_1", Awe.Who.CREW, SeaTalk.Temper.ROWDY, -4.5, -0.3, false, false));
        all.add(new Actor("civilian_12", Awe.Who.FOLK, SeaTalk.Temper.KIND, 1.9, -1.5, true, false));
        all.add(new Actor("marine_1", Awe.Who.MARINE, SeaTalk.Temper.EASY, 2.7, 1.1, true, false));
        all.add(new Actor("civilian_45", Awe.Who.FOLK, SeaTalk.Temper.TIMID, 4.6, -2.3, false, false));
        all.add(new Actor("civilian_30", Awe.Who.FOLK, SeaTalk.Temper.SHREWD, 5.3, -0.2, false, false));
        all.add(new Actor("pirate_3", Awe.Who.PIRATE, SeaTalk.Temper.CUNNING, 4.9, 2.1, false, false));
        // of all the people there are, those who do different things
        Awe.Stage[] does = {null, null, null, Awe.Stage.KNEEL, Awe.Stage.KNEEL, will == ConquerorWill.KING ? Awe.Stage.KNEEL : Awe.Stage.BACK, Awe.Stage.KNEEL,
            Awe.Stage.BACK};
        for (int i = 0; i < all.size(); i++) {
            Actor a = all.get(i);
            a.seed = i * 977 + 5;
            Awe.Stage want = will == ConquerorWill.FREEDOM && i > 3 ? Awe.Stage.LAUGH : does[i];
            if (will == ConquerorWill.FURY && i > 3) {
                want = i == 4 || i == 6 ? Awe.Stage.BACK : Awe.Stage.RUN; // (a Marine never runs)
            }
            while (want != null && Awe.after(a.who, a.temper, a.seed, will, 1.0, a.felled) != want || i == 0 && Awe.proud(a.who, a.temper, a.seed) != Gesture.SWOON) {
                a.seed++;
            }
        }
        List<Bolt> bolts = new ArrayList<>();
        for (ConquerorStorm.Strand strand : ConquerorStorm.release(260, 17L, false)) {
            for (Bolt bolt : ConquerorStorm.bolts(strand)) {
                bolts.add(bolt);
            }
        }
        new File(args[1]).mkdirs();
        ExecutorService pool = Executors.newFixedThreadPool(3);
        List<Future<BufferedImage>> frames = new ArrayList<>();
        int[] next = {0, 0, 0};
        for (int now = 0; now <= Integer.parseInt(span[1]); now++) {
            for (Actor a : all) {
                tick(a, will, now, next);
            }
            if (now >= Integer.parseInt(span[0]) && (now - Integer.parseInt(span[0])) % Integer.parseInt(span[2]) == 0) {
                List<People.Body> bodies = new ArrayList<>();
                List<Object[]> words = new ArrayList<>();
                bodies.add(player(now));
                for (Actor a : all) {
                    bodies.add(body(a, now));
                    if (now < a.until) {
                        words.add(new Object[] {a.x, a.child ? 1.35 : a.awe.stage() == Awe.Stage.KNEEL ? 1.65 : 2.05, a.z, a.says});
                    }
                }
                int at = now;
                frames.add(pool.submit(() -> frame(bodies, words, at < LETS ? List.of() : bolts, will.haki.rim, will.haki.body == 0 ? 0x300008 : will.haki.body, at - LETS, w, h)));
            }
        }
        pool.shutdown();
        for (int i = 0; i < frames.size(); i++) {
            ImageIO.write(frames.get(i).get(), "png", new File(args[1], String.format("%04d.png", i)));
        }
    }

    private static void act(Actor a, Gesture g, int now) {
        if (a.gesture != g) {
            a.from = a.gesture.flows() ? a.last : null;
            a.crossed = now;
            a.gesture = g;
            a.since = now;
        }
    }

    private static void tick(Actor a, ConquerorWill will, int now, int[] next) {
        a.amount *= 0.7;
        if (now == LETS) {
            a.awe = new Awe(a.who, a.temper, a.seed, will, 1.0, Math.abs(a.x + 1.4) + (a.x > 4 ? 6 : 0), false, now, ConquerorStorm.HOLD_FULL);
        }
        if (a.awe == null) {
            return;
        }
        int fell = LETS + 2;
        boolean down = a.felled && now >= fell && !StunFall.over(now - fell, DOWN);
        a.tilt = a.felled && now >= fell ? Math.toDegrees(StunFall.at(now - fell, DOWN, 3L).angle()) : 0.0;
        Awe.Stage was = a.awe.stage();
        Awe.Stage stage = a.awe.step(now, down);
        if (stage != was) {
            Gesture g = stage == Awe.Stage.PROUD ? Awe.proud(a.who, a.temper, a.seed) : stage.gesture;
            act(a, g == null ? Gesture.NONE : g, now);
            boolean own = a.who.own();
            if (stage == Awe.Stage.PROUD || was == Awe.Stage.STAGGER || was == Awe.Stage.BRACE || was == Awe.Stage.DAZED) {
                a.wants = now + 70;
            }
        }
        if (now <= a.wants && now >= next[2] && next[a.who.own() ? 0 : 1] < (a.who.own() ? 2 : 3)) {
            next[a.who.own() ? 0 : 1]++;
            next[2] = now + 46;
            a.wants = -1;
            a.says = ConquerorLines.pick(a.who, a.temper.name(), will, a.who.own() || a.awe.felled(), 512 + a.seed, a.child ? "Dad" : "Rei");
            a.until = now + 74;
        }
        if (stage == Awe.Stage.RUN) {
            act(a, Gesture.NONE, now);
            double r = Math.min(1.0, (now - a.crossed) / 6.0);
            a.yaw = 90.0 - 180.0 * r;
            a.x += 0.17 * r;
            a.swing += 0.75;
            a.amount += (0.95 - a.amount) * 0.6;
        }
        if (stage == Awe.Stage.BACK) {
            a.x += 0.045;
            a.swing -= 0.24;
            a.amount += (0.35 - a.amount) * 0.5;
        }
    }

    private static People.Body player(int now) {
        People.Body b = PeopleShots.body("pirate_2");
        b.x = -1.4;
        b.yaw = -90.0;
        b.pose = null; // calm in the middle of it
        return b;
    }

    private static People.Body body(Actor a, int now) {
        People.Body b = PeopleShots.body(a.look);
        b.x = a.x;
        b.z = a.z;
        b.yaw = a.yaw;
        b.swing = (float) a.swing;
        b.amount = (float) a.amount;
        float[][] pose = a.gesture == Gesture.NONE ? null : GesturePose.pose(a.gesture, now - a.since, b.woman);
        if (a.from != null && now - a.crossed < GesturePose.CROSS) {
            pose = GesturePose.cross(a.from, pose == null ? GesturePose.pose(Gesture.NONE, 0.0F) : pose, now - a.crossed);
        }
        a.last = pose;
        b.pose = pose;
        if (a.child) {
            b.base = new People.Frame().move(a.x, 0, a.z).size(0.62, 0.62, 0.62);
        } else if (a.tilt > 0.0) {
            b.base = new People.Frame().move(a.x, 0, a.z).turnDeg(1, -a.yaw).turnDeg(0, -a.tilt).turnDeg(1, a.yaw);
        }
        return b;
    }

    private static BufferedImage frame(List<People.Body> bodies, List<Object[]> words, List<Bolt> bolts, int rim, int core, int t, int w, int h) throws Exception {
        return frame(bodies, words, bolts, rim, core, t, w, h, new double[] {0.6, 3.7, 9.6, 0.7, 1.15, 0.0, 40}, to -> {
        });
    }

    /** One picture of a street, seen from {@code eye} (x, y, z, where it looks, how wide in degrees): {@code more} is drawn last, before the words. */
    static BufferedImage frame(List<People.Body> bodies, List<Object[]> words, List<Bolt> bolts, int rim, int core, int t, int w, int h,
        double[] eye, java.util.function.Consumer<People.Canvas> more) throws Exception {
        People.Canvas to = new People.Canvas(w, h, 2);
        boolean dark = !bolts.isEmpty() && t >= 0 && t < ConquerorStorm.HOLD_FULL;
        to.sky(dark ? 0x4F7396 : 0x7FB8E6, dark ? 0x9FB4C0 : 0xD6ECF5);
        to.aim(new double[] {eye[0], eye[1], eye[2]}, new double[] {eye[3], eye[4], eye[5]}, eye[6]);
        to.bright = dark ? 0.8 : 1.0;
        for (int x = -14; x < 15; x++) {
            for (int z = -14; z < 9; z++) {
                boolean road = z >= -3 && z < 3;
                to.quad(new double[][] {{x, 0, z}, {x + 1, 0, z}, {x + 1, 0, z + 1}, {x, 0, z + 1}}, null, null,
                    road ? (x + z & 1) == 0 ? 0xC9B184 : 0xC0A87B : (x + z & 1) == 0 ? 0x7FA05A : 0x789954, false);
            }
        }
        for (People.Body body : bodies) {
            body.draw(to);
        }
        to.bright = 1.0;
        // each stroke in its rim's colour first, its body over them all, as the tubes of the release read from afar
        for (int pass = 0; pass < 2; pass++) {
            for (Bolt bolt : bolts) {
                double age = t - bolt.delay;
                if (age < 0 || age > bolt.duration || bolt.kind == Bolt.AURA) {
                    continue;
                }
                to.alpha = Math.min(1.0, (bolt.duration - age) / 5.0) * (pass == 0 ? 0.75 : 1.0);
                for (int i = 0; i + 1 < bolt.widths.length; i++) {
                    double[] a = {bolt.points[i * 3] - 1.4, bolt.points[i * 3 + 1] + 1.1, bolt.points[i * 3 + 2]};
                    double[] b = {bolt.points[i * 3 + 3] - 1.4, bolt.points[i * 3 + 4] + 1.1, bolt.points[i * 3 + 5]};
                    double[] side = People.cross(People.sub(b, a), People.sub(a, to.eye));
                    double l = Math.sqrt(People.dot(side, side));
                    if (l < 1.0e-9 || a[1] < 0 && b[1] < 0) {
                        continue;
                    }
                    double most = pass == 0 ? 0.055 : 0.026;
                    double u = Math.min(most, bolt.widths[i] * most * 9) / l;
                    double v = Math.min(most, bolt.widths[i + 1] * most * 9) / l;
                    to.quad(new double[][] {{a[0] - side[0] * u, a[1] - side[1] * u, a[2] - side[2] * u}, {a[0] + side[0] * u, a[1] + side[1] * u, a[2] + side[2] * u},
                        {b[0] + side[0] * v, b[1] + side[1] * v, b[2] + side[2] * v}, {b[0] - side[0] * v, b[1] - side[1] * v, b[2] - side[2] * v}}, null, null,
                        pass == 0 ? rim : core, false);
                }
            }
        }
        to.alpha = 1.0;
        more.accept(to);
        BufferedImage out = to.image();
        words(out, to, words, w, h);
        return out;
    }

    /** What is said, in the release's bubbles over the heads: {x, y, z, words} each. */
    static void words(BufferedImage out, People.Canvas to, List<Object[]> words, int w, int h) {
        Graphics2D g = out.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setFont(new Font("SansSerif", Font.BOLD, 11));
        List<java.awt.Rectangle> taken = new ArrayList<>();
        for (Object[] one : words) {
            double[] d = People.sub(new double[] {(Double) one[0], (Double) one[1], (Double) one[2]}, to.eye);
            double z = People.dot(d, to.ahead);
            int x = (int) (w * 0.5 + People.dot(d, to.right) / z * to.focal / 2);
            int y = (int) (h * 0.5 - People.dot(d, to.up) / z * to.focal / 2);
            List<String> lines = SpeechBubble.wrap((String) one[3]);
            int wide = 0;
            for (String line : lines) {
                wide = Math.max(wide, g.getFontMetrics().stringWidth(line));
            }
            int x0 = Math.max(3, Math.min(w - wide - 15, x - wide / 2 - 6));
            int y0 = y - 12 - lines.size() * 13;
            java.awt.Rectangle box = new java.awt.Rectangle(x0, y0, wide + 12, lines.size() * 13 + 6);
            while (taken.stream().anyMatch(box::intersects)) {
                box.y -= 4;
            }
            taken.add(box);
            y0 = box.y;
            g.setColor(Color.WHITE);
            g.fillRoundRect(x0, y0, wide + 12, lines.size() * 13 + 6, 8, 8);
            g.fillPolygon(new int[] {x - 4, x + 4, x}, new int[] {y - 7, y - 7, y}, 3);
            g.setColor(new Color(0x1A1A1A));
            g.setStroke(new BasicStroke(1.4F));
            g.drawRoundRect(x0, y0, wide + 12, lines.size() * 13 + 6, 8, 8);
            for (int i = 0; i < lines.size(); i++) {
                g.drawString(lines.get(i), x0 + 6, y0 + 13 + i * 13);
            }
        }
        g.dispose();
    }
}
