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
import com.hexhaki.piece.mind.Fright;
import com.hexhaki.piece.mind.Nature;
import com.hexhaki.piece.mind.Shield;
import com.hexhaki.piece.npc.Gesture;
import com.hexhaki.piece.npc.GesturePose;
import com.hexhaki.piece.npc.SeaLines;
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
 * A raider strikes a woman in the street, a child beside her, and two men of the town step in his way (mind/Shield and mind/Fright played as
 * server/Shields and server/Fear carry them out): {@code ShieldShots OUT/ WxH FROM-TO:STEP}.
 */
public final class ShieldShots {
    private static final int STRUCK = 26;

    /** One of the two men: whom he covers, how it goes with him. */
    private static final class Man {
        final BondShots.One one;
        BondShots.One charge;
        Shield shield;
        int next;
        int swung = -99;

        Man(BondShots.One one) {
            this.one = one;
        }
    }

    public static void main(String[] args) throws Exception {
        String[] size = args[1].split("x");
        String[] span = args[2].split("[-:]");
        int w = Integer.parseInt(size[0]);
        int h = Integer.parseInt(size[1]);
        BondShots.One raider = new BondShots.One("pirate_12", 7.4, 0.4, 90.0);
        BondShots.One woman = new BondShots.One("civilian_131", 0.6, 0.2, -90.0);
        BondShots.One child = new BondShots.One("civilian_40", -0.3, 1.3, -70.0);
        Man first = new Man(new BondShots.One("civilian_94", -5.6, -1.6, 0.0));
        Man second = new Man(new BondShots.One("civilian_100", -4.6, 3.4, 180.0));
        Kid kid = new Kid(8, 9);
        Fright hers = new Fright(Nature.of(SeaTalk.Temper.KIND), 3);
        Fright its = new Fright(Nature.of(SeaTalk.Temper.SHY), 4);
        boolean[] backed = new boolean[2];
        int thrown = -99;
        int swing = -99;
        boolean beaten = false;
        int blows = 0;
        ExecutorService pool = Executors.newFixedThreadPool(4);
        List<Future<BufferedImage>> frames = new ArrayList<>();
        for (int now = 0; now <= Integer.parseInt(span[1]); now++) {
            // the raider: up to her, a blow, on after them until he has had enough of the men's fists
            if (now < STRUCK) {
                raider.turns(woman.x, woman.z, 20.0);
                raider.walks(woman.x + 1.5, woman.z, 0.24);
            } else if (now < thrown + 5) {
                raider.x += 0.24;
                raider.act(Gesture.NONE, now);
            } else if (now < thrown + 5 + Gesture.STAGGER.ticks && blows > 0) {
                raider.act(Gesture.STAGGER, now);
            } else if (beaten) {
                raider.act(Gesture.NONE, now);
                raider.turns(30.0, 0.0, 24.0);
                raider.walks(30.0, 0.4, 0.25);
            } else if (now > STRUCK + 14) {
                raider.act(Gesture.NONE, now);
                raider.turns(first.one.x, first.one.z, 14.0);
                raider.walks(first.one.x + 1.7, first.one.z, now < STRUCK + 74 && blows == 0 ? 0.055 : 0.12);
            }
            if (now == STRUCK - 3) {
                swing = now;
            }
            if (now == STRUCK) {
                hers.alarm(Fright.BLOWS, 1.5, false, now);
                its.alarm(Fright.BLOWS, 2.5, false, now + 3);
            }
            if (now == STRUCK + 5) {
                first.shield = new Shield(now);
                second.shield = new Shield(now);
                first.charge = woman;
                second.charge = child;
                says(first.one, "shield", SeaTalk.Temper.GRUFF, 7, now + 70);
            }
            for (Man man : List.of(first, second)) {
                BondShots.One one = man.one;
                if (man.shield == null || man.charge == null) {
                    one.amount *= 0.6;
                    continue;
                }
                double far = beaten && now > thrown + 90 ? Fright.GONE : Math.hypot(raider.x - one.x, raider.z - one.z);
                if (now % 5 == 0 && man.shield.step(new Shield.In(now, far, true, 1.0, true, false)) == Shield.Stage.OVER) {
                    if (man == first) {
                        says(one, "safe", SeaTalk.Temper.GRUFF, 4, now + 70);
                        hers.safe(now, 25);
                        its.safe(now, 25);
                    }
                    one.act(Gesture.NONE, now);
                    man.charge = null;
                    continue;
                }
                if (far < 2.4 && now >= man.next && now > STRUCK + 70 && now > thrown + 5) {
                    man.next = now + 16;
                    man.swung = now;
                    thrown = now + 1;
                    beaten = ++blows >= 2;
                }
                boolean there = Shield.covers(one.x, one.z, man.charge.x, man.charge.z, raider.x, raider.z, 0);
                double[] spot = Shield.spot(man.charge.x, man.charge.z, raider.x, raider.z, 0);
                double off = Math.hypot(spot[0] - one.x, spot[1] - one.z);
                if (!there) {
                    one.turns(spot[0], spot[1], 30.0);
                    one.walks(spot[0], spot[1], off > 3.0 ? 0.3 : 0.2);
                } else {
                    one.amount *= 0.6;
                    one.turns(raider.x, raider.z, 24.0);
                }
                one.act(there && now - man.swung >= 9 ? Gesture.SHIELD : Gesture.NONE, now);
            }
            for (int i = 0; i < 2; i++) {
                BondShots.One one = i == 0 ? woman : child;
                Fright fright = i == 0 ? hers : its;
                Man man = i == 0 ? first : second;
                double far = Math.hypot(raider.x - one.x, raider.z - one.z);
                if (now % 5 == 0) {
                    fright.step(new Fright.In(now, far, true, false, false, backed[i] ? Fright.Place.BACKED : Fright.Place.NONE));
                }
                switch (fright.stage()) {
                    case START -> {
                        one.act(Gesture.GASP, now);
                        one.turns(raider.x, raider.z, 24.0);
                    }
                    case RUN, LOOK, COWER -> {
                        backed[i] = man.shield != null && man.charge != null && Math.hypot(man.one.x - one.x, man.one.z - one.z) < 8.0;
                        if (backed[i] && Shield.kept(one.x, one.z, man.one.x, man.one.z, raider.x, raider.z)) {
                            one.act(Gesture.SHELTER, now);
                            one.turns(raider.x, raider.z, 20.0);
                            one.amount *= 0.6;
                        } else {
                            double[] spot = backed[i] ? Shield.behind(man.one.x, man.one.z, raider.x, raider.z, 0) : new double[] {one.x - 6.0, one.z};
                            one.act(Gesture.NONE, now);
                            one.turns(spot[0], spot[1], 30.0);
                            one.walks(spot[0], spot[1], 0.2);
                        }
                    }
                    case OUT -> {
                        one.act(i == 0 ? Gesture.NONE : Gesture.CHEER, now);
                        one.turns(first.one.x, first.one.z, 14.0);
                        one.amount *= 0.6;
                    }
                    default -> one.amount *= 0.6;
                }
            }
            raider.amount *= now > STRUCK && !beaten && now < STRUCK + 14 ? 0.6 : 1.0;
            if (now >= Integer.parseInt(span[0]) && (now - Integer.parseInt(span[0])) % Integer.parseInt(span[2]) == 0) {
                List<People.Body> bodies = new ArrayList<>();
                List<Object[]> words = new ArrayList<>();
                for (BondShots.One one : List.of(raider, woman, first.one, second.one)) {
                    People.Body body = BondShots.body(one, false, now);
                    int since = now - (one == raider ? swing : one == first.one ? first.swung : one == second.one ? second.swung : -99);
                    if (since >= 0 && since < 6) {
                        body.pose = swings(since / 6.0);
                    }
                    bodies.add(body);
                    if (now < one.until) {
                        words.add(new Object[] {one.x, 2.05, one.z, one.says});
                    }
                }
                double[] at = {child.x, child.z, child.yaw, child.swing, child.amount};
                Gesture does = child.gesture;
                double age = Math.min(now - child.since, does == Gesture.NONE ? 0 : does.ticks);
                int t = now;
                frames.add(pool.submit(() -> AweShots.frame(bodies, words, List.of(), 0, 0, t, w, h, new double[] {3.6, 2.7, 6.4, -0.5, 0.95, 0.2, 44}, to -> {
                    synchronized (kid) {
                        kid.yaw = at[2];
                        kid.swing = (float) at[3];
                        kid.amount = (float) at[4];
                        kid.gesture = does == Gesture.NONE ? null : does;
                        try {
                            kid.draw(to, new People.Frame().move(at[0], 0, at[1]), Kid.Does.STANDS, does == Gesture.NONE ? t : age, 0.0, null, 1.0);
                        } catch (ReflectiveOperationException failure) {
                            throw new IllegalStateException(failure);
                        }
                    }
                })));
            }
        }
        pool.shutdown();
        new File(args[0]).mkdirs();
        for (int i = 0; i < frames.size(); i++) {
            ImageIO.write(frames.get(i).get(), "png", new File(args[0], String.format("%04d.png", i)));
        }
    }

    /** The game's own swing of an empty hand, {@code t} (0 to 1) along (HumanoidModel's attack). */
    private static float[][] swings(double t) {
        float[][] p = GesturePose.pose(Gesture.NONE, 0.0F);
        double f = 1.0 - Math.pow(1.0 - t, 4.0);
        double twist = Math.sin(Math.sqrt(t) * Math.PI * 2.0) * 0.2;
        p[2][3] = (float) Math.toDegrees(-(Math.sin(f * Math.PI) * 1.2 + Math.sin(t * Math.PI) * 0.7 * 0.75));
        p[2][4] = (float) Math.toDegrees(twist * 3.0);
        p[2][5] = (float) Math.toDegrees(-Math.sin(t * Math.PI) * 0.4);
        p[2][7] = 1.0F;
        return p;
    }

    private static void says(BondShots.One one, String event, SeaTalk.Temper temper, int roll, int until) {
        List<String> lines = SeaLines.get().find("civilian", event, "n", temper.name().toLowerCase(java.util.Locale.ROOT));
        one.says = lines.get(roll % lines.size());
        one.until = until;
    }
}
