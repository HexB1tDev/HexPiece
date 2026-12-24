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
import com.hexhaki.piece.cosy.CosyBody;
import com.hexhaki.piece.cosy.CosyLimb;
import com.hexhaki.piece.cosy.CosyScene;
import com.hexhaki.piece.cosy.CosyStand;
import com.hexhaki.piece.cosy.CosyView;
import com.hexhaki.piece.cosy.StareArt;
import com.hexhaki.piece.cosy.StareFace;
import com.hexhaki.piece.cosy.StareScene;
import com.hexhaki.piece.npc.Blinks;
import com.hexhaki.piece.stare.StareGame;
import com.hexhaki.piece.stare.StareMoment;
import com.hexhaki.piece.stare.StareTrick;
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
 * A staring contest (cosy/StareScene): {@code StareShots OUT COLUMNS WxH SHOT...}, OUT a PNG, or a folder of frames when it ends in "/". A
 * shot is {@code key=value,...} of look, phase, since, theirs, ta (its age), answer, mine, ma, waver, nerve, blinked, prize, time, and view:
 * "own" for the player's own eyes, or YAW/PITCH from beside them. {@code play=TEMPER,tick=N} (seed, loses, prize) is the N-th tick of a whole
 * match as somebody quick plays it, with the screen; with {@code off} the look that far off (tenths of a degree).
 */
public final class StareShots {
    private StareShots() {
    }

    static String mine = "art/user_skin.png";

    public static void main(String[] args) throws Exception {
        String out = args[0];
        String[] size = args[2].split("x");
        int w = Integer.parseInt(size[0]);
        int h = Integer.parseInt(size[1]);
        mine = System.getProperty("mine", mine);
        ExecutorService pool = Executors.newFixedThreadPool(3);
        List<Future<BufferedImage>> drawn = new ArrayList<>();
        for (int i = 3; i < args.length; i++) {
            java.util.Map<String, String> shot = new java.util.HashMap<>();
            for (String pair : args[i].split(",")) {
                shot.put(pair.substring(0, pair.indexOf('=')), pair.substring(pair.indexOf('=') + 1));
            }
            drawn.add(pool.submit((Callable<BufferedImage>) () -> shot.containsKey("play") ? play(shot, w, h) : draw(shot, w, h)));
        }
        pool.shutdown();
        if (out.endsWith("/")) {
            new File(out).mkdirs();
            for (int i = 0; i < drawn.size(); i++) {
                ImageIO.write(drawn.get(i).get(), "png", new File(out, String.format("f%04d.png", i)));
            }
            return;
        }
        int columns = Math.min(Integer.parseInt(args[1]), drawn.size());
        BufferedImage sheet = new BufferedImage(w * columns, h * ((drawn.size() + columns - 1) / columns), BufferedImage.TYPE_INT_RGB);
        for (int i = 0; i < drawn.size(); i++) {
            sheet.getGraphics().drawImage(drawn.get(i).get(), i % columns * w, i / columns * h, null);
        }
        ImageIO.write(sheet, "png", new File(out));
    }

    private static int number(java.util.Map<String, String> shot, String key, int none) {
        return shot.containsKey(key) ? Integer.parseInt(shot.get(key)) : none;
    }

    static BufferedImage draw(java.util.Map<String, String> shot, int w, int h) throws Exception {
        StareMoment m = new StareMoment();
        m.phase = StareGame.Phase.valueOf(shot.getOrDefault("phase", "STARE"));
        m.since = number(shot, "since", 100);
        m.theirs = StareTrick.valueOf(shot.getOrDefault("theirs", "NONE"));
        m.theirsAge = number(shot, "ta", 30);
        m.answer = number(shot, "answer", 0);
        m.mine = StareTrick.valueOf(shot.getOrDefault("mine", "NONE"));
        m.mineAge = number(shot, "ma", 14);
        m.waver = number(shot, "waver", -1);
        m.blinked = number(shot, "blinked", 0) == 1;
        m.prize = StareGame.Prize.valueOf(shot.getOrDefault("prize", "KISS"));
        m.nerve = Double.parseDouble(shot.getOrDefault("nerve", "1"));
        return scene(shot.getOrDefault("look", "civilian_5"), m, 0.0, number(shot, "time", 200), shot.getOrDefault("view", "own"), 0.0, 0.0, w, h);
    }

    /** A whole match up to a tick of it, and the screen over it. */
    static BufferedImage play(java.util.Map<String, String> shot, int w, int h) throws Exception {
        com.hexhaki.piece.npc.SeaTalk.Temper temper = com.hexhaki.piece.npc.SeaTalk.Temper.valueOf(shot.get("play"));
        int seed = number(shot, "seed", 3);
        int until = number(shot, "tick", 300);
        boolean loses = number(shot, "loses", 0) == 1;
        StareGame game = new StareGame(temper, seed);
        com.hexhaki.piece.ui.StareHudView.State hud = new com.hexhaki.piece.ui.StareHudView.State();
        java.util.Random luck = new java.util.Random(seed);
        int due = 0;
        StareTrick seen = StareTrick.NONE;
        StareMoment m = hud.moment;
        for (int t = 1; t <= until; t++) {
            game.moment(m);
            int key = -1;
            if (m.phase == StareGame.Phase.STARE && !loses) {
                if (m.theirs != StareTrick.NONE && m.answer == 0) {
                    if (seen != m.theirs) {
                        seen = m.theirs;
                        due = 20 + luck.nextInt(12);
                    }
                    key = m.theirsAge >= due ? m.theirs.key() : -1;
                } else {
                    seen = StareTrick.NONE;
                    if (game.ready() >= 1.0 && (m.waver > 8 || m.since > 40 && luck.nextInt(40) == 0)) {
                        key = 3 + luck.nextInt(3);
                    }
                }
            } else if (m.phase == StareGame.Phase.CHOOSE && m.since == 40) {
                key = number(shot, "prize", 0);
            }
            game.tick(loses ? 60 : 10, key);
            for (StareGame.Event e : game.events()) {
                String pop = com.hexhaki.piece.ui.StareHudView.pop(e);
                if (!pop.isEmpty()) {
                    hud.pop = pop;
                    hud.popInk = com.hexhaki.piece.ui.StareHudView.popInk(e);
                    hud.popFor = -t;
                }
            }
        }
        game.moment(m);
        double yaw = 1.5 * Math.sin(until * 0.045) + 0.7 * Math.sin(until * 0.11);
        double pitch = 0.9 * Math.sin(until * 0.06 + 1.0);
        double far = number(shot, "off", 0) / 10.0;
        BufferedImage out = scene(shot.getOrDefault("look", "civilian_5"), m, 0.0, until, "own", yaw * (far > 0 ? 0 : 1) + far, pitch, w, h);
        java.awt.Graphics2D g = out.createGraphics();
        double scale = w >= 800 ? 2.0 : 1.5;
        g.scale(scale, scale);
        hud.name = shot.getOrDefault("name", "Nadia");
        hud.off = Math.hypot(yaw * (far > 0 ? 0 : 1) + far, pitch) * 10.0;
        hud.wins = game.wins();
        hud.theirWins = game.theirWins();
        hud.counts = game.counts();
        hud.ready = game.ready();
        for (int i = 0; i < 3; i++) {
            hud.fresh[i] = game.fresh(3 + i);
            hud.found[i] = game.found(3 + i);
        }
        hud.said = shot.getOrDefault("said", "").replace('_', ' ');
        hud.saidFor = hud.said.isEmpty() ? -1.0 : 30.0;
        hud.time = until;
        hud.shown = Math.min(1.0, until / 14.0);
        hud.popFor = hud.pop.isEmpty() ? -1.0 : hud.popFor + until;
        com.hexhaki.piece.ui.StareHudView.draw(new UiPreview.ImageCanvas(g), (int) (w / scale), (int) (h / scale), hud);
        g.dispose();
        return out;
    }

    static BufferedImage scene(String look, StareMoment m, double partial, double time, String view, double yaw, double pitch, int w, int h) throws Exception {
        People.Canvas to = new People.Canvas(w, h, 2);
        to.sky(0x86BCE8, 0xE4F0F4);
        People.Body her = PeopleShots.body(look);
        double[] c = new double[CosyScene.CHANNELS];
        double[] legs = new double[CosyStand.LEGS];
        StareScene.at(time, m, partial, her.seed, her.wide(), her.tall(), c, legs);
        boolean own = view.equals("own");
        double[] eye = {c[CosyScene.EYE], c[CosyScene.EYE + 2], -c[CosyScene.EYE + 1]};
        if (own) {
            double dr = c[CosyScene.AIM] - c[CosyScene.EYE];
            double du = c[CosyScene.AIM + 1] - c[CosyScene.EYE + 1];
            double dh = c[CosyScene.AIM + 2] - c[CosyScene.EYE + 2];
            to.look(eye, 180.0 + Math.toDegrees(Math.atan2(dr, du)) + yaw, Math.toDegrees(Math.atan2(-dh, Math.hypot(dr, du))) + pitch, StareScene.roll(m, partial, time), StareScene.view(m, partial));
        } else {
            String[] v = view.split("/");
            double y = Math.toRadians(Double.parseDouble(v[0]));
            double p = Math.toRadians(Double.parseDouble(v[1]));
            double off = 2.9;
            eye = new double[] {Math.sin(y) * Math.cos(p) * off, 0.62 + Math.sin(p) * off, -StareScene.MIDDLE + Math.cos(y) * Math.cos(p) * off};
            to.aim(eye, new double[] {0.0, 0.62, -StareScene.MIDDLE}, 42.0);
        }
        for (int x = -7; x < 7; x++) {
            for (int z = -9; z < 6; z++) {
                to.quad(new double[][] {{x, 0, z}, {x + 1, 0, z}, {x + 1, 0, z + 1}, {x, 0, z + 1}}, null, null, (x + z & 1) == 0 ? 0x7DA85C : 0x769F56, false);
            }
        }
        String file = People.SKINS + look;
        com.hexhaki.piece.npc.Build build = her.build();
        CosyLimb.Sink skin = StandShots.sink(to, People.image(file + ".png"));
        CosyBody.Figure f = new CosyBody.Figure(build.shoulders(), build.hips(), her.woman ? build.chest() : 0.0, 0.0, true);
        CosyBody.torso(c, CosyScene.HEAD, f, skin);
        CosyBody.arms(c, CosyScene.HEAD, f, skin);
        CosyStand.legs(c, legs, CosyScene.HEAD, f, skin);
        CosyBody.head(c, CosyScene.HEAD, skin);
        if (c[CosyScene.SHUT] > 0.5 || m.phase != StareGame.Phase.STARE && Blinks.shut(her.seed, (float) time)) {
            CosyBody.head(c, CosyScene.HEAD, StandShots.sink(to, People.image(file + "_closed.png")));
        }
        to.alpha = 0.42 * c[CosyScene.BLUSH];
        CosyBody.blush(c, CosyScene.HEAD, PeopleShots.cheeks(look), StandShots.sink(to, null));
        to.alpha = 1.0;
        synchronized (StareFace.class) {
            StareFace.draw(c, PeopleShots.cheeks(look), m, partial, time, (at, nx, ny, nz, rgb, alpha) -> {
                double[][] p = new double[4][];
                for (int i = 0; i < 4; i++) {
                    p[i] = new double[] {at[i * 3], at[i * 3 + 2], -at[i * 3 + 1]};
                }
                to.alpha = alpha;
                to.quad(p, null, null, rgb, false);
                to.alpha = 1.0;
            });
        }
        CosyLimb.Sink me = StandShots.sink(to, People.image(mine));
        CosyBody.Figure g = new CosyBody.Figure(1.0, 1.0, 0.0, 0.0, false);
        if (own) {
            CosyBody.own(c, g, me);
        } else {
            CosyBody.torso(c, CosyScene.ME, g, me);
            CosyBody.arms(c, CosyScene.ME, g, me);
            CosyStand.legs(c, legs, CosyScene.ME, g, me);
            CosyBody.head(c, CosyScene.ME, me);
        }
        synchronized (StareArt.class) {
        StareArt.draw((xyz, argb) -> {
            double[][] p = new double[4][];
            for (int i = 0; i < 4; i++) {
                p[i] = new double[] {xyz[i * 3], xyz[i * 3 + 1], xyz[i * 3 + 2]};
            }
            StarShots.shaded(to, p, argb);
        }, c, m, partial, eye, her.seed);
        }
        BufferedImage out = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
        out.createGraphics().drawImage(to.image(), 0, 0, null);
        if (own) {
            lids(out, m, partial, time);
        }
        return out;
    }

    /** The player's own eyelids over the picture. */
    static void lids(BufferedImage to, StareMoment m, double partial, double time) {
        int w = to.getWidth();
        int h = to.getHeight();
        double k = StareScene.lids(m, partial, time);
        double soft = h / 10.0;
        for (int x = 0; x < w && k > 0.01; x++) {
            double[] at = CosyView.lids((x + 0.5) / w, k);
            for (int y = 0; y < h; y++) {
                double up = (at[0] * h + soft / 2 - y) / soft;
                double low = (y - at[1] * h + soft / 2) / soft;
                double a = Math.max(0.0, Math.min(1.0, Math.max(up, low)));
                int rgb = to.getRGB(x, y);
                int r = (int) ((rgb >> 16 & 255) * (1 - a) + 0x1C * a);
                int g = (int) ((rgb >> 8 & 255) * (1 - a) + 0x0D * a);
                int b = (int) ((rgb & 255) * (1 - a) + 0x10 * a);
                to.setRGB(x, y, r << 16 | g << 8 | b);
            }
        }
    }
}
