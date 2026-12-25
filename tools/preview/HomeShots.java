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
import com.hexhaki.piece.family.Homeward;
import com.hexhaki.piece.mind.Awe;
import com.hexhaki.piece.npc.Gesture;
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
 * A family as the island turns on their player (family/Homeward played as server/Homefront carries it out, the words of npc/KinLines): they
 * gather, the Marines come up, they are told to go home and run. {@code HomeShots OUT/ WxH FROM-TO:STEP}.
 */
public final class HomeShots {
    /** When the island turns hot, the Marines come up, the partner insists, the player says so, they go. */
    private static final int HOT = 22;
    private static final int MARINES = 74;
    private static final int INSISTS = 112;
    private static final int SAYS = 178;
    private static final int GOES = 204;

    private HomeShots() {
    }

    public static void main(String[] args) throws Exception {
        String[] size = args[1].split("x");
        String[] span = args[2].split("[-:]");
        int w = Integer.parseInt(size[0]);
        int h = Integer.parseInt(size[1]);
        BondShots.One player = new BondShots.One("pirate_2", 0.6, -0.2, -90.0);
        BondShots.One love = new BondShots.One(args.length > 3 ? args[3] : "civilian_12", -3.2, 2.1, 40.0);
        BondShots.One first = new BondShots.One("civilian_40", -4.4, -0.6, 120.0);
        BondShots.One second = new BondShots.One("civilian_9", -1.9, -2.4, 10.0);
        List<BondShots.One> marines = List.of(new BondShots.One("marine_3", 13.5, 0.9, 90.0), new BondShots.One("marine_4", 14.8, -1.0, 90.0),
            new BondShots.One("marine_10", 15.6, 1.9, 90.0));
        List<BondShots.One> own = List.of(love, first, second);
        List<BondShots.One> all = new ArrayList<>(List.of(player));
        all.addAll(own);
        all.addAll(marines);
        new File(args[0]).mkdirs();
        ExecutorService pool = Executors.newFixedThreadPool(3);
        List<Future<BufferedImage>> frames = new ArrayList<>();
        for (int now = 0; now <= Integer.parseInt(span[1]); now++) {
            for (int i = 0; i < own.size(); i++) {
                BondShots.One one = own.get(i);
                if (now < HOT + i * 5) {
                    one.amount *= 0.6;
                } else if (now < GOES + i * 6) {
                    double[] spot = Homeward.spot(player.x, player.z, -90.0, i > 0, Math.max(0, i - 1));
                    if (one.walks(spot[0], spot[1], 0.19)) {
                        one.turns(now > SAYS ? player.x : player.x + 12.0, now > SAYS ? player.z : player.z, 14.0);
                        one.act(i == 0 ? now >= MARINES + 6 ? Gesture.FISTS : Gesture.NONE : now >= MARINES + 6 ? Gesture.SHELTER : Gesture.NONE, now);
                    } else {
                        one.act(Gesture.NONE, now);
                        one.turns(spot[0], spot[1], 24.0);
                    }
                } else {
                    one.act(Gesture.NONE, now);
                    one.turns(-20.0, i * 0.7 - 0.4, 26.0);
                    one.walks(-20.0, i * 0.7 - 0.4, i == 0 ? 0.25 : 0.27);
                }
            }
            for (int i = 0; i < marines.size(); i++) {
                BondShots.One one = marines.get(i);
                if (now >= MARINES) {
                    one.turns(player.x, player.z, 12.0);
                    if (one.walks(player.x + 5.4 + i * 0.8, one.z, 0.13)) {
                        one.act(Gesture.FISTS, now);
                    }
                }
            }
            if (now >= SAYS - 8 && now < GOES + 8) {
                player.turns(love.x, love.z, 12.0);
            } else {
                player.turns(player.x + 10.0, player.z, 12.0);
            }
            if (now == HOT + 26) {
                says(love, Awe.Who.LOVE, "rally", SeaTalk.Temper.KIND, 1, "Rei", now + 40);
            } else if (now == MARINES + 6) {
                says(first, Awe.Who.CHILD, "insist", SeaTalk.Temper.CHEEKY, 0, "Mom", now + 30);
            } else if (now == INSISTS) {
                says(love, Awe.Who.LOVE, "insist", SeaTalk.Temper.KIND, 0, "Rei", now + 62);
            } else if (now == SAYS) {
                player.says = SeaTalk.Choice.ALL_HOME.text();
                player.until = now + 44;
            } else if (now == GOES + 4) {
                says(love, Awe.Who.LOVE, "gohome", SeaTalk.Temper.KIND, 0, "Rei", now + 60);
            }
            if (now >= Integer.parseInt(span[0]) && (now - Integer.parseInt(span[0])) % Integer.parseInt(span[2]) == 0) {
                List<People.Body> bodies = new ArrayList<>();
                List<Object[]> words = new ArrayList<>();
                for (BondShots.One one : all) {
                    boolean child = one == first || one == second;
                    if (one.x < -8.5) {
                        continue;
                    }
                    bodies.add(BondShots.body(one, child, now));
                    if (now < one.until) {
                        words.add(new Object[] {one.x, child ? 1.35 : 2.05, one.z, one.says});
                    }
                }
                int t = now;
                frames.add(pool.submit(() -> AweShots.frame(bodies, words, List.of(), 0, 0, t, w, h, new double[] {5.2, 3.5, 9.4, 0.9, 1.0, 0.2, 44}, to -> {
                })));
            }
        }
        pool.shutdown();
        for (int i = 0; i < frames.size(); i++) {
            ImageIO.write(frames.get(i).get(), "png", new File(args[0], String.format("%04d.png", i)));
        }
    }

    private static void says(BondShots.One one, Awe.Who who, String word, SeaTalk.Temper temper, int roll, String called, int until) {
        one.says = KinLines.pick(who, word, temper.name(), roll, called);
        one.until = until;
    }
}
