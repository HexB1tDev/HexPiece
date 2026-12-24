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
import com.hexhaki.piece.cosy.CosyArt;
import com.hexhaki.piece.cosy.CosyBlanket;
import com.hexhaki.piece.cosy.CosyBody;
import com.hexhaki.piece.cosy.CosyCovers;
import com.hexhaki.piece.cosy.CosyLimb;
import com.hexhaki.piece.cosy.CosyScene;
import com.hexhaki.piece.cosy.CosyView;
import com.hexhaki.piece.cosy.CosyGame;
import com.hexhaki.piece.npc.Blinks;
import com.hexhaki.piece.npc.SeaTalk;
import com.hexhaki.piece.ui.CosyHudView;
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
 * The scenes in bed as the player sees them (cosy/CosyScene through the player's own eyes): {@code CosyShots OUT COLUMNS WxH SHOT...}, OUT a
 * PNG, or a folder of frames when it ends in "/". A shot is {@code FROM>TO:since:ACT:age:time:LOOK[:yaw:pitch|over[:yaw:pitch]]}: lying as TO for {@code
 * since} ticks (FROM before), ACT begun {@code age} ticks ago, the look off the spouse by yaw and pitch, or seen from over the bed.
 * With {@code clip:...} in OUT's place see {@link #main}: {@code CosyShots clip OUT/ WxH STEP SKIN LOOK POSTURE:ticks[:ACT] ...} plays them
 * one after another.
 */
public final class CosyShots {
    private CosyShots() {
    }

    static final String COSY = "src/main/resources/assets/hexhaki/textures/piece/cosy/";
    static String mine = "art/user_skin.png";
    static int quilt = 0xB0384A;
    static double belly;
    /** Where the bed is looked at from, seen from outside. */
    static boolean front;

    record Moment(CosyScene.Posture from, CosyScene.Posture to, double since, CosyScene.Act act, double age, double gone, double time, String look, double yaw,
                  double pitch, boolean over, double warm, CosyHudView.State hud, double covers) {
        Moment(CosyScene.Posture from, CosyScene.Posture to, double since, CosyScene.Act act, double age, double gone, double time, String look, double yaw,
               double pitch, boolean over, double warm, CosyHudView.State hud) {
            this(from, to, since, act, age, gone, time, look, yaw, pitch, over, warm, hud, -1.0);
        }

        Moment(CosyScene.Posture from, CosyScene.Posture to, double since, CosyScene.Act act, double age, double gone, double time, String look, double yaw,
               double pitch, boolean over) {
            this(from, to, since, act, age, gone, time, look, yaw, pitch, over, 0.3, null);
        }
    }

    /**
     * An evening played by its keys: {@code play OUT/ WxH STEP SKIN LOOK[:over] TEMPER SEED TICKS KEY@tick[-tick]...}, KEY one of Z X C V B N M,
     * R (the right button) or W:WANT (they wish for it then); cosy/CosyGame runs it and ui/CosyHudView shows it, as in the game.
     */
    static List<Moment> play(String[] args) {
        List<Moment> shots = new ArrayList<>();
        int step = Integer.parseInt(args[3]);
        mine = args[4];
        boolean outside = args[5].endsWith(":over");
        String look = args[5].replace(":over", "");
        SeaTalk.Temper temper = SeaTalk.Temper.valueOf(args[6]);
        CosyGame game = new CosyGame(temper, CosyScene.Posture.BACK, Long.parseLong(args[7]));
        int ticks = Integer.parseInt(args[8]);
        CosyHudView.Row row = CosyHudView.Row.TOUCH;
        int turned = -100;
        String said = "";
        int saidAt = -1000;
        String pop = "";
        int popAt = -1000;
        double warm = 0.0;
        for (int t = 0; t < ticks; t++) {
            for (int i = 9; i < args.length; i++) {
                String[] a = args[i].split("@");
                String[] w = a[1].split("-");
                int from = Integer.parseInt(w[0]);
                int until = w.length > 1 ? Integer.parseInt(w[1]) : from;
                int key = "ZXCVBNM".indexOf(a[0].charAt(0));
                CosyHudView.Row was = row;
                if (t == from && a[0].startsWith("S:")) {
                    said = a[0].substring(2).replace('_', ' ');
                    saidAt = t;
                } else if (t == from && a[0].equals("R")) {
                    row = row == CosyHudView.Row.WORDS ? CosyHudView.Row.TOUCH : CosyHudView.Row.WORDS;
                } else if (t == from && a[0].startsWith("W:")) {
                    game.wish(CosyGame.Want.valueOf(a[0].substring(2)));
                } else if (t == from && key >= 0) {
                    if (row == CosyHudView.Row.TOUCH && CosyHudView.act(key) != null) {
                        game.begin(CosyHudView.act(key));
                    } else if (row == CosyHudView.Row.TOUCH && key == 5) {
                        row = CosyHudView.Row.LYING;
                    } else if (row == CosyHudView.Row.LYING && CosyHudView.lying(key) != null) {
                        game.lie(CosyHudView.lying(key));
                        row = CosyHudView.Row.TOUCH;
                    } else if (row == CosyHudView.Row.WORDS && key < 6) {
                        CosyGame.Word word = CosyGame.Word.byOrdinal(key);
                        game.say(word);
                        row = CosyHudView.Row.TOUCH;
                    } else {
                        row = CosyHudView.Row.TOUCH;
                    }
                }
                if (was != row) {
                    turned = t;
                }
                if (t == until && until > from) {
                    game.let();
                }
            }
            game.tick();
            for (CosyGame.Event e : game.events()) {
                if (e == CosyGame.Event.SWEET) {
                    pop = "Just right!";
                    popAt = t;
                } else if (e == CosyGame.Event.GRANTED) {
                    pop = "Wish granted!";
                    popAt = t;
                }
            }
            warm += (game.warmth() / CosyGame.FULL - warm) * 0.08;
            if (t % step != 0) {
                continue;
            }
            CosyHudView.State h = new CosyHudView.State();
            h.name = look.equals("civilian_21") ? "Kael" : "Mira";
            h.row = row;
            h.turned = Math.min(1.0, (t - turned) / 9.0);
            h.lying = game.lying();
            h.act = game.act();
            h.age = game.age();
            h.held = game.act() != CosyScene.Act.NONE && game.gone() < 0;
            h.warmth = warm;
            h.want = game.want();
            h.left = 1.0 - game.waited() / (double) CosyGame.WAITS;
            h.said = said;
            h.saidFor = t - saidAt;
            h.pop = pop;
            h.popFor = t - popAt;
            h.night = true;
            h.baby = true;
            h.time = t;
            shots.add(new Moment(game.before(), game.lying(), game.since(), game.act(), game.age(), game.gone(), 40 + t, look, 0, 0, outside, warm, outside ? null : h));
        }
        return shots;
    }

    public static void main(String[] args) throws Exception {
        List<Moment> shots = new ArrayList<>();
        boolean clip = args[0].equals("clip");
        String out = clip ? args[1] : args[0];
        String[] size = args[2].split("x");
        front = Boolean.getBoolean("front");
        if (args[0].equals("play")) {
            out = args[1];
            shots = play(args);
        } else if (clip) {
            double step = Double.parseDouble(args[3]);
            mine = args[4];
            boolean outside = args[5].endsWith(":over");
            String look = args[5].replace(":over", "");
            CosyScene.Posture was = null;
            double time = 40.0;
            double turned = -100.0;
            CosyScene.Act act = CosyScene.Act.NONE;
            double began = 0.0;
            double let = 0.0;
            for (int i = 6; i < args.length; i++) {
                String[] a = args[i].split(":");
                CosyScene.Posture p = CosyScene.Posture.valueOf(a[0]);
                CosyScene.Posture from = was == null ? p : was;
                if (was != p) {
                    turned = was == null ? time - 100.0 : time;
                }
                double until = time + Double.parseDouble(a[1]);
                if (a.length > 2) {
                    act = CosyScene.Act.valueOf(a[2]);
                    began = time;
                    let = until;
                }
                for (; time < until; time += step) {
                    shots.add(new Moment(from, p, time - turned, act, time - began, time < let ? -1.0 : time - let, time, look, 0, 0, outside));
                }
                if (was != p) {
                    was = p;
                }
            }
        } else {
            for (int i = 3; i < args.length; i++) {
                String[] a = args[i].split(":");
                if (a[0].equals("covers")) {
                    // covers:TICKS:LOOK[:SAID[:over]]: a baby wished for so long ago (cosy/CosyCovers), as the player sees it
                    double t = Double.parseDouble(a[1]);
                    CosyHudView.State h = new CosyHudView.State();
                    h.name = "Mira";
                    h.under = true;
                    h.said = a.length > 3 ? a[3].replace('_', ' ') : "";
                    h.saidFor = 30.0;
                    boolean done = t >= CosyCovers.DOWN;
                    shots.add(new Moment(CosyScene.Posture.SPOON, done ? CosyScene.Posture.CHEST : CosyScene.Posture.FACE, done ? 1000.0 : a.length > 4 ? -1.0 : t, CosyScene.Act.NONE, 0.0, -1.0, 40.0 + t, a[2], 0,
                        0, a.length > 4 || CosyCovers.outside(t) && !done, 0.6, h, done ? -1.0 : t));
                    continue;
                }
                String[] p = a[0].split(">");
                CosyScene.Posture to = CosyScene.Posture.valueOf(p[p.length - 1]);
                boolean over = a.length > 6 && a[6].equals("over");
                shots.add(new Moment(CosyScene.Posture.valueOf(p[0]), to, Double.parseDouble(a[1]), CosyScene.Act.valueOf(a[2]), Double.parseDouble(a[3]),
                    -1.0, Double.parseDouble(a[4]), a[5], a.length > (over ? 7 : 6) ? Double.parseDouble(a[over ? 7 : 6]) : 0,
                    a.length > (over ? 8 : 7) ? Double.parseDouble(a[over ? 8 : 7]) : 0, over));
            }
        }
        int w = Integer.parseInt(size[0]);
        int h = Integer.parseInt(size[1]);
        ExecutorService pool = Executors.newFixedThreadPool(4);
        List<Future<BufferedImage>> drawn = new ArrayList<>();
        for (Moment m : shots) {
            drawn.add(pool.submit((Callable<BufferedImage>) () -> draw(m, w, h)));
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

    /** A cosy face given to the canvas: the bed's frame is the world here (r x, u y, h z). */
    static CosyLimb.Sink sink(People.Canvas to, BufferedImage skin, int tint, boolean hem) {
        return (at, uv, nx, ny, nz) -> {
            double[][] p = new double[4][];
            double[][] t = new double[4][];
            boolean white = hem;
            for (int i = 0; i < 4; i++) {
                p[i] = new double[] {at[i * 3], at[i * 3 + 1], at[i * 3 + 2]};
                t[i] = new double[] {uv[i * 2], uv[i * 2 + 1]};
                white &= t[i][1] < 0.121;
            }
            to.quad(p, t, skin, white ? 0xFFFFFF : tint, true);
        };
    }

    static BufferedImage draw(Moment m, int w, int h) throws Exception {
        People.Canvas to = new People.Canvas(w, h, 2);
        to.sky(0x20242F, 0x20242F);
        People.Body her = PeopleShots.body(m.look());
        int seed = her.seed;
        double wide = her.wide();
        double tall = her.tall();
        double[] c = CosyScene.at(m.from(), m.to(), m.since() < 0.0 ? 1000.0 : m.since(), m.act(), m.age(), m.gone(), m.time(), m.warm(), seed, wide, tall, new double[CosyScene.CHANNELS]);
        CosyCovers.lie(c, m.covers());
        boolean hidden = CosyCovers.hidden(m.covers());
        String nudge = System.getProperty("nudge"); // r,u,h: the player's eyes moved, to try a view
        if (nudge != null && !m.over()) {
            for (int i = 0; i < 3; i++) {
                c[CosyScene.EYE + i] += Double.parseDouble(nudge.split(",")[i]);
            }
        }
        double[] eye = {c[CosyScene.EYE], c[CosyScene.EYE + 1], c[CosyScene.EYE + 2]};
        if (m.over()) {
            boolean covered = CosyCovers.outside(m.covers());
            to.aim(covered ? CosyView.over(m.yaw(), m.pitch(), new double[3]) : CosyView.beside(front, m.yaw(), m.pitch(), new double[3]), covered ? CosyView.BED : CosyView.MIDDLE, CosyView.BESIDE);
        } else {
            double dx = c[CosyScene.AIM] - eye[0];
            double dy = c[CosyScene.AIM + 1] - eye[1];
            double dz = c[CosyScene.AIM + 2] - eye[2];
            double yaw = Math.toDegrees(Math.atan2(-dx, dz)) + m.yaw();
            double pitch = Math.toDegrees(Math.atan2(-dy, Math.hypot(dx, dz))) + m.pitch();
            to.look(eye, yaw, pitch, -c[CosyScene.LEAN] * CosyView.tip(yaw, 0.0), CosyView.WITHIN);
        }
        room(to);
        to.lamps = CosyView.LAMPS;
        to.warm = new double[] {1.06, 0.96, 0.84};
        BufferedImage pillow = People.image(COSY + "pillow.png");
        CosyBlanket.pillow(0.50, 0.06, 0.44, c[CosyScene.HEAD], sink(to, pillow, 0xFFFFFF, false));
        CosyBlanket.pillow(-0.50, 0.06, 0.44, c[CosyScene.ME], sink(to, pillow, 0xFFFFFF, false));
        if (!hidden) {
        // the two of them, whole: heads, bodies, both arms each (cosy/CosyBody, as the game draws them)
        String file = People.SKINS + m.look();
        com.hexhaki.piece.npc.Build build = her.build();
        CosyLimb.Sink skin = sink(to, People.image(file + ".png"), 0xFFFFFF, false);
        CosyBody.draw(c, CosyScene.HEAD, new CosyBody.Figure(build.shoulders(), build.hips(), her.woman ? build.chest() : 0.0, belly, true), skin);
        CosyBody.head(c, CosyScene.HEAD, skin);
        if (c[CosyScene.SHUT] > 0.5 || Blinks.shut(seed, (float) m.time())) {
            CosyBody.head(c, CosyScene.HEAD, sink(to, People.image(file + "_closed.png"), 0xFFFFFF, false));
        }
        if (c[CosyScene.BLUSH] > 0.02) {
            to.alpha = 0.42 * c[CosyScene.BLUSH];
            CosyBody.blush(c, CosyScene.HEAD, PeopleShots.cheeks(m.look()), (at, uv, nx, ny, nz) -> to.quad(corners(at), null, null, 0xFF5A6E, false));
            to.alpha = 1.0;
        }
        CosyLimb.Sink own = sink(to, People.image(mine), 0xFFFFFF, false);
        if (m.over()) {
            CosyBody.draw(c, CosyScene.ME, new CosyBody.Figure(1.0, 1.0, 0.0, 0.0, true), own);
            CosyBody.head(c, CosyScene.ME, own);
        } else {
            CosyBody.own(c, new CosyBody.Figure(1.0, 1.0, 0.0, 0.0, true), own);
        }
        }
        CosyBlanket.draw(c, 1.0, her.woman ? her.build().chest() : 0.0, m.covers(), seed, sink(to, People.image(COSY + "blanket.png"), quilt, true));
        to.warm = new double[] {1, 1, 1};
        synchronized (CosyArt.class) { // (its scratch is one render thread's)
        com.hexhaki.piece.dragon.FireMesh.Sink air = (xyz, argb) -> {
            double[][] q = new double[4][];
            int[] mean = new int[3];
            for (int i = 0; i < 4; i++) {
                q[i] = new double[] {xyz[i * 3], xyz[i * 3 + 1], xyz[i * 3 + 2]};
                for (int k = 0; k < 3; k++) {
                    mean[k] += argb[i] >> 16 - 8 * k & 255;
                }
            }
            to.quad(q, null, null, mean[0] / 4 << 16 | mean[1] / 4 << 8 | mean[2] / 4, false);
        };
        CosyArt.draw(air, c, m.act(), m.age(), m.gone(), eye[0], eye[1], eye[2], seed);
        if (m.covers() >= 0.0) {
            CosyCovers.draw(air, m.covers(), m.over() ? CosyView.over(m.yaw(), m.pitch(), new double[3]) : eye, seed);
        }
        }
        BufferedImage out = to.image();
        lids(out, Math.max(m.since() < 0.0 ? 0.0 : CosyCovers.lids(m.covers()), m.over() ? 0.0 : c[CosyScene.LIDS]));
        if (m.hud() != null) {
            BufferedImage lit = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
            java.awt.Graphics2D g = lit.createGraphics();
            g.drawImage(out, 0, 0, null);
            double scale = w >= 800 ? 2.0 : 1.5;
            g.scale(scale, scale);
            CosyHudView.draw(new UiPreview.ImageCanvas(g), (int) (w / scale), (int) (h / scale), m.hud());
            double after = (m.time() - 40.0 - CosyCovers.DONE) / 20.0;
            if (m.hud().under && after > 0.0 && after < com.hexhaki.piece.ui.FamilyScene.length(com.hexhaki.piece.ui.FamilyScene.NIGHT)) {
                com.hexhaki.piece.ui.FamilyScene.draw(new UiPreview.ImageCanvas(g), (int) (w / scale), (int) (h / scale), com.hexhaki.piece.ui.FamilyScene.NIGHT,
                    "Later that night...", "Two under one blanket, and one big wish.", after);
            }
            g.dispose();
            return lit;
        }
        return out;
    }

    static double[][] corners(double[] at) {
        double[][] p = new double[4][];
        for (int i = 0; i < 4; i++) {
            p[i] = new double[] {at[i * 3], at[i * 3 + 1], at[i * 3 + 2]};
        }
        return p;
    }

    static void room(People.Canvas to) {
        double floor = -0.5625;
        to.warm = new double[] {1.0, 0.86, 0.66};
        for (int x = -5; x < 5; x++) {
            for (int z = -5; z < 3; z++) {
                to.quad(new double[][] {{x, floor, z}, {x + 1, floor, z}, {x + 1, floor, z + 1}, {x, floor, z + 1}}, null, null, (x + z & 1) == 0 ? 0x6E5434 : 0x66502F,
                    false);
                to.quad(new double[][] {{x, floor + 3, z}, {x + 1, floor + 3, z}, {x + 1, floor + 3, z + 1}, {x, floor + 3, z + 1}}, null, null,
                    (x & 1) == 0 ? 0x5E4830 : 0x57432C, false);
            }
        }
        for (int k = 0; k < 12; k++) {
            double y0 = floor + k * 0.25;
            int c = k % 2 == 0 ? 0x8A6A42 : 0x7F613C;
            to.quad(new double[][] {{-5, y0, 0.9}, {5, y0, 0.9}, {5, y0 + 0.25, 0.9}, {-5, y0 + 0.25, 0.9}}, null, null, c, false);
            to.quad(new double[][] {{3.2, y0, -6}, {3.2, y0, 0.9}, {3.2, y0 + 0.25, 0.9}, {3.2, y0 + 0.25, -6}}, null, null, c, false);
            to.quad(new double[][] {{-3.2, y0, -6}, {-3.2, y0, 0.9}, {-3.2, y0 + 0.25, 0.9}, {-3.2, y0 + 0.25, -6}}, null, null, c, false);
            to.quad(new double[][] {{-5, y0, -5}, {5, y0, -5}, {5, y0 + 0.25, -5}, {-5, y0 + 0.25, -5}}, null, null, c, false);
        }
        // a window onto the night, a lantern on a chest beside the bed
        to.quad(new double[][] {{3.18, 0.35, -1.9}, {3.18, 0.35, -0.7}, {3.18, 1.55, -0.7}, {3.18, 1.55, -1.9}}, null, null, 0x26365E, false);
        to.quad(new double[][] {{3.16, 0.93, -1.9}, {3.16, 0.93, -0.7}, {3.16, 0.98, -0.7}, {3.16, 0.98, -1.9}}, null, null, 0x5A432A, false);
        to.quad(new double[][] {{3.16, 0.35, -1.32}, {3.16, 0.35, -1.27}, {3.16, 1.55, -1.27}, {3.16, 1.55, -1.32}}, null, null, 0x5A432A, false);
        People.Frame f = new People.Frame();
        to.box(f, 1.35, floor, -0.35, 2.15, 0.15, 0.45, null, 0x7A5A32);
        to.box(f, 1.62, 0.15, -0.08, 1.88, 0.52, 0.18, null, 0xFFD98A);
        // the bed: two, side by side
        for (int side = -1; side <= 0; side++) {
            to.box(f, side, -0.375, -1.53, side + 1, 0.0, 0.47, null, 0xC9C4BC);
            to.box(f, side + 0.0, -0.40, -1.53, side + 1, -0.19, 0.47, null, 0x8A6A42);
        }
    }

    /** The player's own lids, coming down and up over the view. */
    static void lids(BufferedImage to, double k) {
        int w = to.getWidth();
        int h = to.getHeight();
        for (int x = 0; x < w; x++) {
            double[] at = CosyView.lids((x + 0.5) / w, k);
            for (int y = 0; y < h; y++) {
                double v = (y + 0.5) / h;
                double a = Math.max(CosyScene.smooth((at[0] - v) / 0.10 + 0.5), CosyScene.smooth((v - at[1]) / 0.10 + 0.5));
                if (k < 0.01 || a <= 0.0) {
                    continue;
                }
                int c = to.getRGB(x, y);
                int o = 0;
                int[] lid = {0x1C, 0x0D, 0x10};
                for (int i = 0; i < 3; i++) {
                    int s = 16 - 8 * i;
                    o = o << 8 | (int) ((c >> s & 255) * (1 - a) + lid[i] * a);
                }
                to.setRGB(x, y, o);
            }
        }
    }
}
