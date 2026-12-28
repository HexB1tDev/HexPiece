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
import com.hexhaki.piece.cosy.CarryScene;
import com.hexhaki.piece.cosy.CosyBody;
import com.hexhaki.piece.cosy.CosyLimb;
import com.hexhaki.piece.cosy.CosyScene;
import com.hexhaki.piece.cosy.CosyStand;
import com.hexhaki.piece.cosy.CosyView;
import com.hexhaki.piece.npc.Blinks;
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
 * Two on their feet (cosy/CosyStand): {@code StandShots OUT COLUMNS WxH LOOK SHOT...}, OUT a PNG, or a folder of frames when it ends in "/".
 * A shot of one carried is {@code carry:time:age:gone:kiss:swing:amount:VIEW}, VIEW the yaw and pitch it is seen from ("30/10"; 0 from
 * ahead of them), or "own" for the player's own eyes ("own/yaw/pitch"), then the ticks since the player leapt, if they did. A moment of a dance is {@code dance:...} ({@link #dance}), one of a
 * whole song danced with its screen {@code play:...} ({@link #play}).
 */
public final class StandShots {
    private StandShots() {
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
        for (int i = 4; i < args.length; i++) {
            String[] shot = args[i].split(":");
            drawn.add(pool.submit((Callable<BufferedImage>) () -> shot[0].equals("play") ? play(args[3], shot, w, h) : shot[0].equals("solo") ? solo(args[3], shot, w, h) : shot[0].equals("kneel") ? kneel(args[3], shot, w, h) : shot[0].equals("duo") ? duo(args[3], shot, w, h) : shot[0].equals("film") ? film(args[3], shot, w, h) : shot[0].equals("dance") ? dance(args[3], shot, w, h) : shot[0].equals("cradle") ? cradle(shot, w, h) : carry(args[3], shot, w, h)));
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

    /** The stood-up frame on the canvas: r is its x, h its height, u goes into its negative z. */
    static CosyLimb.Sink sink(People.Canvas to, BufferedImage skin) {
        return sink(to, skin, 0xFFFFFF);
    }

    static CosyLimb.Sink sink(People.Canvas to, BufferedImage skin, int tint) {
        return (at, uv, nx, ny, nz) -> {
            double[][] p = new double[4][];
            double[][] t = new double[4][];
            for (int i = 0; i < 4; i++) {
                if (Double.isNaN(to.couple)) {
                    p[i] = new double[] {at[i * 3], at[i * 3 + 2], -at[i * 3 + 1]};
                } else { // (client/cosy/CarryFx's axes)
                    double sin = Math.sin(Math.toRadians(to.couple));
                    double cos = Math.cos(Math.toRadians(to.couple));
                    p[i] = new double[] {-cos * at[i * 3] - sin * at[i * 3 + 1], at[i * 3 + 2], -sin * at[i * 3] + cos * at[i * 3 + 1]};
                }
                t[i] = new double[] {uv[i * 2], uv[i * 2 + 1]};
            }
            to.quad(p, skin == null ? null : t, skin, skin == null && tint == 0xFFFFFF ? 0xFF5A6E : tint, skin != null);
        };
    }

    /**
     * A whole song as the player sees it: {@code play:SONG:tick:MISSED:LEAD}, every move danced a little off its beat, the MISSED-th (from 0; -1
     * none) not at all, LEAD where the choice is the player's ({@code +card}: so many ticks after its end, the card).
     */
    static BufferedImage play(String look, String[] a, int w, int h) throws Exception {
        com.hexhaki.piece.dance.DanceSong song = com.hexhaki.piece.dance.DanceSong.valueOf(a[1]);
        double until = Double.parseDouble(a[2]);
        int missed = Integer.parseInt(a[3]);
        com.hexhaki.piece.dance.DanceMove lead = com.hexhaki.piece.dance.DanceMove.valueOf(a[4]);
        com.hexhaki.piece.dance.DanceGame game = new com.hexhaki.piece.dance.DanceGame(song, lead, 0);
        com.hexhaki.piece.ui.DanceHudView.State hud = new com.hexhaki.piece.ui.DanceHudView.State();
        double turn = 0.0;
        double right = -1000.0;
        double loved = -1000.0;
        int ticks = Math.min((int) until, song.ticks());
        for (int t = 0; t <= ticks; t++) {
            if (t > 0) {
                turn += com.hexhaki.piece.cosy.DanceScene.turning(song.beat, game.move(), game.age(), game.end());
                game.tick();
            }
            int n = game.next();
            if (n < song.cues.size() && n != missed) {
                int off = new int[] {0, 1, -1, 4, 0, 2}[n % 6];
                if (t == song.cues.get(n).beat() * song.beat + off) {
                    game.press(song.cues.get(n).move() == null ? lead : song.cues.get(n).move(), t);
                }
            }
            if (game.holding() && game.age() >= game.end() - 2) {
                game.let(t);
            }
            for (com.hexhaki.piece.dance.DanceGame.Event e : game.events()) {
                if (com.hexhaki.piece.cosy.DanceArt.blooms(e)) {
                    right = t;
                }
                if (e == com.hexhaki.piece.dance.DanceGame.Event.FAVOURITE) {
                    loved = t;
                }
                String pop = com.hexhaki.piece.ui.DanceHudView.pop(e);
                if (!pop.isEmpty()) {
                    hud.pop = pop;
                    hud.popInk = com.hexhaki.piece.ui.DanceHudView.popInk(e);
                    hud.popFor = -t;
                }
            }
        }
        double partial = until - Math.floor(until);
        double facing = 180.0 + turn;
        double age = game.age() + partial;
        double k = game.move() == com.hexhaki.piece.dance.DanceMove.NONE ? 0.0 : com.hexhaki.piece.cosy.DanceScene.weight(age, game.end());
        double[] v = com.hexhaki.piece.cosy.DanceView.at(until, 180.0, facing, game.move(), k, 0.0, 0.0, new double[4]);
        double yaw = Math.toRadians(facing);
        double way = Math.toRadians(v[0]);
        double down = Math.toRadians(v[1]);
        double[] cam = {-Math.sin(way) * Math.cos(down) * v[2], v[3] + Math.sin(down) * v[2], Math.cos(way) * Math.cos(down) * v[2]};
        People.Canvas to = new People.Canvas(w, h, 2);
        to.sky(0x141B3A, 0x6A5A8E);
        // (the couple's own frame stays as it is, the world turns under them)
        java.util.function.Function<double[], double[]> seen = p -> new double[] {-p[0] * Math.cos(yaw) - p[2] * Math.sin(yaw), p[1],
            p[0] * Math.sin(yaw) - p[2] * Math.cos(yaw) - com.hexhaki.piece.cosy.DanceScene.MIDDLE};
        to.aim(seen.apply(cam), seen.apply(new double[] {0.0, v[3], 0.0}), com.hexhaki.piece.cosy.DanceView.FOV);
        for (int x = -7; x < 7; x++) {
            for (int z = -7; z < 7; z++) {
                to.quad(new double[][] {seen.apply(new double[] {x, 0, z}), seen.apply(new double[] {x + 1, 0, z}), seen.apply(new double[] {x + 1, 0, z + 1}),
                    seen.apply(new double[] {x, 0, z + 1})}, null, null, (x + z & 1) == 0 ? 0x8E7450 : 0x846A48, false);
            }
        }
        People.Body her = PeopleShots.body(look);
        double[] c = new double[CosyScene.CHANNELS];
        double[] legs = new double[CosyStand.LEGS];
        com.hexhaki.piece.cosy.DanceScene.at(until / song.beat, game.move(), age, game.end(), her.seed, her.wide(), her.tall(), c, legs);
        couple(to, look, her, c, legs, until);
        double[] eye = {cam[0], cam[1], cam[2]};
        com.hexhaki.piece.cosy.DanceArt.draw((xyz, argb) -> {
            double[][] p = new double[4][];
            int[] mean = new int[4];
            for (int i = 0; i < 4; i++) {
                p[i] = seen.apply(new double[] {xyz[i * 3], xyz[i * 3 + 1], xyz[i * 3 + 2]});
                for (int j = 0; j < 4; j++) {
                    mean[j] += argb[i] >>> 24 - 8 * j & 255;
                }
            }
            to.alpha = mean[0] / 1020.0;
            to.quad(p, null, null, mean[1] / 4 << 16 | mean[2] / 4 << 8 | mean[3] / 4, false);
            to.alpha = 1.0;
        }, until, game.move(), age, k, until - right, until - loved, eye, her.seed);
        BufferedImage lit = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
        java.awt.Graphics2D g = lit.createGraphics();
        g.drawImage(to.image(), 0, 0, null);
        double scale = w >= 800 ? 2.0 : 1.5;
        g.scale(scale, scale);
        hud.name = "Nadia";
        hud.song = song;
        hud.tick = until;
        hud.next = game.next();
        hud.move = game.move();
        hud.age = age;
        hud.end = game.end();
        hud.holding = game.holding();
        hud.row = game.row();
        hud.best = game.best();
        hud.grace = game.grace();
        hud.time = until;
        hud.shown = Math.min(1.0, until / 14.0);
        hud.popFor = hud.pop.isEmpty() ? -1.0 : hud.popFor + until;
        if (until > song.ticks()) {
            hud.cardFor = until - song.ticks();
            hud.result = game.soFar();
        }
        com.hexhaki.piece.ui.DanceHudView.draw(new UiPreview.ImageCanvas(g), (int) (w / scale), (int) (h / scale), hud);
        g.dispose();
        return lit;
    }

    /**
     * Two at a decoration: {@code duo:SCENE:MOVE:since:age:end:YAW/PITCH[:side[:gone[:flags]]]}, the camera's way as {@code carry} has it, from
     * the middle of the two of them.
     */
    static BufferedImage duo(String look, String[] a, int w, int h) throws Exception {
        People.Canvas to = new People.Canvas(w, h, 2);
        to.sky(0x8FBCE6, 0xDDEBF3);
        People.Body her = PeopleShots.body(look);
        com.hexhaki.piece.duo.Duo scene = com.hexhaki.piece.duo.Duo.valueOf(a[1]);
        int side = a.length > 7 ? Integer.parseInt(a[7]) : 1;
        com.hexhaki.piece.duo.DuoGame g = new com.hexhaki.piece.duo.DuoGame(scene, her.seed, side);
        double since = Double.parseDouble(a[3]);
        double age = Double.parseDouble(a[4]);
        g.put((int) since, a.length > 8 ? Integer.parseInt(a[8]) : -1, com.hexhaki.piece.duo.DuoMove.valueOf(a[2]), (int) age, Integer.parseInt(a[5]),
            a.length > 9 ? Integer.parseInt(a[9]) : 0, 0.0);
        return duo(to, look, her, g, since - Math.floor(since), a[6], since);
    }

    /** A tick of a whole scene played: {@code film:SCENE:TICK:YAW/PITCH:SIDE:MOVE@FROM-UNTIL,...:LOOK}, the moves by when their keys are pressed and let go. */
    static BufferedImage film(String look, String[] a, int w, int h) throws Exception {
        People.Canvas to = new People.Canvas(w, h, 2);
        to.sky(0x8FBCE6, 0xDDEBF3);
        String who = a.length > 6 ? a[6] : look;
        People.Body her = PeopleShots.body(who);
        double tick = Double.parseDouble(a[2]);
        com.hexhaki.piece.duo.DuoGame g = new com.hexhaki.piece.duo.DuoGame(com.hexhaki.piece.duo.Duo.valueOf(a[1]), her.seed, Integer.parseInt(a[4]));
        for (int t = 0; t < (int) tick; t++) {
            for (String m : a[5].split(",")) {
                String[] p = m.split("[@-]");
                if (Integer.parseInt(p[1]) == t) {
                    if (p[0].equals("LEAVE")) {
                        g.leave();
                    } else {
                        g.press(com.hexhaki.piece.duo.DuoMove.valueOf(p[0]));
                    }
                }
                if (p.length > 2 && Integer.parseInt(p[2]) == t) {
                    g.let(com.hexhaki.piece.duo.DuoMove.valueOf(p[0]));
                }
            }
            g.tick();
        }
        return duo(to, who, her, g, tick - Math.floor(tick), a[3], tick);
    }

    static BufferedImage duo(People.Canvas to, String look, People.Body her, com.hexhaki.piece.duo.DuoGame g, double partial, String way, double time) throws Exception {
        double[] c = new double[CosyScene.CHANNELS];
        double[] legs = new double[CosyStand.LEGS];
        com.hexhaki.piece.cosy.DuoScene.at(g, partial, her.wide(), her.tall(), c, legs);
        String[] view = way.split("/");
        double y = Math.toRadians(Double.parseDouble(view[0]));
        double p = Math.toRadians(Double.parseDouble(view[1]));
        boolean low = g.scene == com.hexhaki.piece.duo.Duo.RUG;
        double off = view.length > 2 ? Double.parseDouble(view[2]) : 2.9;
        double high = low ? 0.45 : 1.02;
        double mid = com.hexhaki.piece.cosy.DuoScene.middle(g.scene);
        double across = low ? 0.1 : 0.0;
        to.aim(new double[] {across + Math.sin(y) * Math.cos(p) * off, high + Math.sin(p) * off, -Math.cos(y) * Math.cos(p) * off - mid}, new double[] {across, high, -mid}, 42.0);
        for (int x = -6; x < 6; x++) {
            for (int z = -6; z < 6; z++) {
                to.quad(new double[][] {{x, 0, z}, {x + 1, 0, z}, {x + 1, 0, z + 1}, {x, 0, z + 1}}, null, null, (x + z & 1) == 0 ? 0xA98A5E : 0x9F8055, false);
            }
        }
        couple(to, look, her, c, legs, time);
        com.hexhaki.piece.cosy.DuoProps.draw(g, partial, c, props(to));
        return to.image();
    }

    /** One at a decoration by themselves: {@code solo:WHAT:TICK:YAW/PITCH[/OFF][:LOOK]}. */
    static BufferedImage solo(String look, String[] a, int w, int h) throws Exception {
        People.Canvas to = new People.Canvas(w, h, 2);
        to.sky(0x8FBCE6, 0xDDEBF3);
        String who = a.length > 4 ? a[4] : look;
        People.Body her = PeopleShots.body(who);
        com.hexhaki.piece.duo.Solo what = com.hexhaki.piece.duo.Solo.valueOf(a[1]);
        double t = Double.parseDouble(a[2]);
        double[] c = new double[CosyScene.CHANNELS];
        double[] legs = new double[CosyStand.LEGS];
        com.hexhaki.piece.duo.Solo pick = com.hexhaki.piece.duo.Solo.PICK;
        String tree = what == pick ? System.getProperty("tree") : null; // (a piece's faces: "bone rgb x y z ..." a line)
        boolean chest = what == com.hexhaki.piece.duo.Solo.TIDY; // (one ashore, as high as the world's)
        double far = what == pick ? com.hexhaki.piece.duo.Solo.UNDER : chest ? com.hexhaki.piece.duo.Solo.farthest(0.62) : 0.72;
        double[][] hangs = tree == null ? null : hanging(tree);
        double high = what == pick ? hangs == null ? 1.8 : hangs[0][1] : chest ? 0.62 : 0.92;
        com.hexhaki.piece.cosy.SoloScene.at(what, t, her.seed, far, high, her.wide(), her.tall(), c, legs);
        String[] view = a[3].split("/");
        double y = Math.toRadians(Double.parseDouble(view[0]));
        double p = Math.toRadians(Double.parseDouble(view[1]));
        double off = view.length > 2 ? Double.parseDouble(view[2]) : 2.6;
        to.aim(new double[] {Math.sin(y) * Math.cos(p) * off, 1.02 + Math.sin(p) * off, -Math.cos(y) * Math.cos(p) * off - 0.15}, new double[] {0.0, 1.02, -0.15}, 42.0);
        for (int x = -6; x < 6; x++) {
            for (int z = -6; z < 6; z++) {
                to.quad(new double[][] {{x, 0, z}, {x + 1, 0, z}, {x + 1, 0, z + 1}, {x, 0, z + 1}}, null, null, (x + z & 1) == 0 ? 0xA98A5E : 0x9F8055, false);
            }
        }
        com.hexhaki.piece.cosy.DuoProps.Paint paint = props(to);
        if (what == com.hexhaki.piece.duo.Solo.WRITE || what == com.hexhaki.piece.duo.Solo.TRIM || what == com.hexhaki.piece.duo.Solo.WATER) {
            com.hexhaki.piece.cosy.DuoProps.stand(far, high - 0.02, paint);
        }
        if (hangs != null) {
            tree(to, tree, hangs, far, t);
        }
        if (chest) {
            chest(to, t);
        }
        one(to, who, her, c, legs, t);
        com.hexhaki.piece.cosy.DuoProps.draw(what, t, her.seed, far, high, c, com.hexhaki.piece.fleet.Orchard.ink("grove_mango_tree"), paint);
        return to.image();
    }

    /** The world's chest before them, as far off as server/ChoreServer stands them, its lid up from tick 12 to 81 (a tenth of the way a tick, as the world's). */
    private static void chest(People.Canvas to, double t) {
        double up = Math.max(0.0, Math.min(1.0, Math.min((t - 12.0) * 0.1, 1.0 - (t - 81.0) * 0.1)));
        double open = (1.0 - Math.pow(1.0 - up, 3.0)) * Math.PI / 2.0;
        double w = 7.0 / 16.0;
        double front = -0.94 + w;
        double back = -0.94 - w;
        double y = 10.0 / 16.0;
        side(to, new double[][] {{-w, 0, front}, {w, 0, front}, {w, y, front}, {-w, y, front}}, 0x8A5F2B);
        side(to, new double[][] {{-w, 0, back}, {w, 0, back}, {w, y, back}, {-w, y, back}}, 0x7A5325);
        side(to, new double[][] {{-w, 0, front}, {-w, 0, back}, {-w, y, back}, {-w, y, front}}, 0x7F5727);
        side(to, new double[][] {{w, 0, front}, {w, 0, back}, {w, y, back}, {w, y, front}}, 0x7F5727);
        side(to, new double[][] {{-w, y - 0.12, front}, {w, y - 0.12, front}, {w, y - 0.12, back}, {-w, y - 0.12, back}}, 0x2E1F10);
        double[][] low = new double[4][];
        double[][] top = new double[4][];
        double[][] at = {{-w, 0.0}, {w, 0.0}, {w, 2.0 * w}, {-w, 2.0 * w}}; // (across, and out from the hinge)
        for (int i = 0; i < 4; i++) {
            double out = at[i][1];
            double h = 5.0 / 16.0;
            low[i] = new double[] {at[i][0], y + out * Math.sin(open), back + out * Math.cos(open)};
            top[i] = new double[] {at[i][0], y + out * Math.sin(open) + h * Math.cos(open), back + out * Math.cos(open) - h * Math.sin(open)};
        }
        side(to, low, 0x5E401C);
        side(to, top, 0x9A6B31);
        for (int i = 0; i < 4; i++) {
            int n = (i + 1) % 4;
            side(to, new double[][] {low[i], low[n], top[n], top[i]}, i == 2 ? 0x8A5F2B : 0x80582A);
        }
    }

    private static void side(People.Canvas to, double[][] at, int colour) {
        to.quad(at, null, null, colour, false);
    }

    /** The middles of a tree's fruits, "fruit_1" first. */
    private static double[][] hanging(String file) throws Exception {
        double[][] at = new double[6][4];
        for (String line : java.nio.file.Files.readAllLines(java.nio.file.Path.of(file))) {
            if (line.startsWith("fruit_")) {
                String[] v = line.split(" ");
                double[] f = at[line.charAt(6) - '1'];
                for (int i = 2; i < v.length; i++) {
                    f[(i - 2) % 3] += Double.parseDouble(v[i]);
                }
                f[3] += (v.length - 2) / 3;
            }
        }
        for (double[] f : at) {
            for (int i = 0; i < 3; i++) {
                f[i] /= f[3];
            }
        }
        return at;
    }

    /** The tree of {@code file}, its first fruit {@code far} before them: that one gone once it is picked, two more a little later. */
    private static void tree(People.Canvas to, String file, double[][] hangs, double far, double t) throws Exception {
        double r = Math.hypot(hangs[0][0], hangs[0][2]);
        double ex = hangs[0][0] / r;
        double ez = hangs[0][2] / r;
        for (String line : java.nio.file.Files.readAllLines(java.nio.file.Path.of(file))) {
            String[] v = line.split(" ");
            if (v[0].equals("fruit_1") && t >= com.hexhaki.piece.duo.Solo.PLUCKED || (v[0].equals("fruit_2") || v[0].equals("fruit_6")) && t >= com.hexhaki.piece.duo.Solo.GATHERED) {
                continue;
            }
            double[][] p = new double[(v.length - 2) / 3][];
            for (int i = 0; i < p.length; i++) {
                double x = Double.parseDouble(v[2 + i * 3]);
                double y = Double.parseDouble(v[3 + i * 3]);
                double z = Double.parseDouble(v[4 + i * 3]);
                // (the first fruit toward them, who look along -z)
                p[i] = new double[] {x * ez - z * ex, y, x * ex + z * ez - r - far};
            }
            to.quad(p.length == 4 ? p : new double[][] {p[0], p[1], p[2], p[2]}, null, null, Integer.parseInt(v[1]), false);
        }
    }

    /** One down on the ground (cosy/KneelScene): {@code kneel:GESTURE:tick:YAW/PITCH/OFF:LOOK}. */
    static BufferedImage kneel(String look, String[] a, int w, int h) throws Exception {
        People.Canvas to = new People.Canvas(w, h, 2);
        to.sky(0x8FBCE6, 0xDDEBF3);
        String who = a.length > 4 ? a[4] : look;
        People.Body her = PeopleShots.body(who);
        double[] c = new double[CosyScene.CHANNELS];
        double[] legs = new double[CosyStand.LEGS];
        com.hexhaki.piece.npc.Gesture what = com.hexhaki.piece.npc.Gesture.valueOf(a[1]);
        com.hexhaki.piece.cosy.KneelScene.at(what, her.woman, Double.parseDouble(a[2]), 1.0, her.seed, her.wide(), her.tall(), c, legs);
        String[] view = a[3].split("/");
        double y = Math.toRadians(Double.parseDouble(view[0]));
        double p = Math.toRadians(Double.parseDouble(view[1]));
        double off = view.length > 2 ? Double.parseDouble(view[2]) : 3.0;
        to.aim(new double[] {Math.sin(y) * Math.cos(p) * off, 0.7 + Math.sin(p) * off, -Math.cos(y) * Math.cos(p) * off}, new double[] {0.0, 0.7, 0.0}, 42.0);
        for (int x = -6; x < 6; x++) {
            for (int z = -6; z < 6; z++) {
                to.quad(new double[][] {{x, 0, z}, {x + 1, 0, z}, {x + 1, 0, z + 1}, {x, 0, z + 1}}, null, null, (x + z & 1) == 0 ? 0xA98A5E : 0x9F8055, false);
            }
        }
        one(to, who, her, c, legs, Double.parseDouble(a[2]));
        return to.image();
    }

    /** What they hold, in the stood-up frame on the canvas. */
    static com.hexhaki.piece.cosy.DuoProps.Paint props(People.Canvas to) {
        return (rgb, at, nx, ny, nz) -> {
            double[][] p = new double[4][];
            for (int i = 0; i < 4; i++) {
                p[i] = new double[] {at[i * 3], at[i * 3 + 2], -at[i * 3 + 1]};
            }
            to.quad(p, null, null, rgb, true);
        };
    }

    /** Both of them, skins, blink and blush. */
    private static void couple(People.Canvas to, String look, People.Body her, double[] c, double[] legs, double time) throws Exception {
        bodies(to, look, her, c, legs, time, CosyScene.HEAD, CosyScene.ME);
    }

    /** ... the partner alone. */
    private static void one(People.Canvas to, String look, People.Body her, double[] c, double[] legs, double time) throws Exception {
        bodies(to, look, her, c, legs, time, CosyScene.HEAD);
    }

    private static void bodies(People.Canvas to, String look, People.Body her, double[] c, double[] legs, double time, int... who) throws Exception {
        String file = People.SKINS + look;
        com.hexhaki.piece.npc.Build build = her.build();
        CosyBody.Figure f = new CosyBody.Figure(build.shoulders(), build.hips(), her.woman ? build.chest() : 0.0, 0.0, true);
        for (int body : who) {
            CosyLimb.Sink skin = sink(to, People.image(body == CosyScene.ME ? mine : file + ".png"));
            CosyBody.Figure g = body == CosyScene.ME ? new CosyBody.Figure(1.0, 1.0, 0.0, 0.0, false) : f;
            CosyBody.torso(c, body, g, skin);
            CosyBody.arms(c, body, g, skin);
            CosyStand.legs(c, legs, body, g, skin);
            CosyBody.head(c, body, skin);
            jewels(to, c, body, g);
        }
        if (c[CosyScene.SHUT] > 0.5 || Blinks.shut(her.seed, (float) time)) {
            CosyBody.head(c, CosyScene.HEAD, sink(to, People.image(file + "_closed.png")));
        }
        to.alpha = 0.42 * c[CosyScene.BLUSH];
        CosyBody.blush(c, CosyScene.HEAD, PeopleShots.cheeks(look), sink(to, null));
        to.alpha = 1.0;
    }

    /** What both wear (-Djewels=ruby_crown,pearl_earrings...). */
    private static void jewels(People.Canvas to, double[] c, int body, CosyBody.Figure f) {
        com.hexhaki.piece.jewel.Jewel[] on = new com.hexhaki.piece.jewel.Jewel[com.hexhaki.piece.jewel.Wear.PLACES];
        for (String name : System.getProperty("jewels", "").split(",")) {
            if (!name.isEmpty()) {
                com.hexhaki.piece.jewel.Jewel j = com.hexhaki.piece.jewel.Jewel.valueOf(name.toUpperCase(java.util.Locale.ROOT));
                int at = com.hexhaki.piece.jewel.Wear.of(j).ordinal();
                on[on[at] == null ? at : at + 1] = j;
            }
        }
        com.hexhaki.piece.cosy.CosyJewels.draw(com.hexhaki.piece.jewel.Wear.pack(on), 0, c, body, f, (rgb, at, nx, ny, nz) -> sink(to, null, rgb).quad(at, new double[8], nx, ny, nz));
    }

    /** A moment of a dance: {@code dance:beats:MOVE:age:end:turn:YAW/PITCH}, the two of them turned by {@code turn} degrees. */
    static BufferedImage dance(String look, String[] a, int w, int h) throws Exception {
        People.Canvas to = new People.Canvas(w, h, 2);
        to.sky(0x232B4E, 0x6B5B8C);
        People.Body her = PeopleShots.body(look);
        double[] c = new double[CosyScene.CHANNELS];
        double[] legs = new double[CosyStand.LEGS];
        com.hexhaki.piece.cosy.DanceScene.at(Double.parseDouble(a[1]), com.hexhaki.piece.dance.DanceMove.valueOf(a[2]), Double.parseDouble(a[3]), Double.parseDouble(a[4]), her.seed,
            her.wide(), her.tall(), c, legs);
        String[] view = a[6].split("/");
        double y = Math.toRadians(Double.parseDouble(view[0]) + Double.parseDouble(a[5]));
        double p = Math.toRadians(Double.parseDouble(view[1]));
        double off = 3.3;
        to.aim(new double[] {Math.sin(y) * Math.cos(p) * off, 1.0 + Math.sin(p) * off, -Math.cos(y) * Math.cos(p) * off - 0.26}, new double[] {0.0, 1.0, -0.26}, 42.0);
        for (int x = -6; x < 6; x++) {
            for (int z = -6; z < 6; z++) {
                to.quad(new double[][] {{x, 0, z}, {x + 1, 0, z}, {x + 1, 0, z + 1}, {x, 0, z + 1}}, null, null, (x + z & 1) == 0 ? 0xA98A5E : 0x9F8055, false);
            }
        }
        couple(to, look, her, c, legs, Double.parseDouble(a[1]) * 14.0);
        return to.image();
    }

    /**
     * A little one in the player's arms: {@code cradle:time:age:gone:rock:swing:amount:VIEW:LOOK:days}, the rest as {@code carry} has it, LOOK
     * the number of its skin.
     */
    static BufferedImage cradle(String[] a, int w, int h) throws Exception {
        People.Canvas to = new People.Canvas(w, h, 2);
        to.sky(0x8FBCE6, 0xDDEBF3);
        Kid kid = new Kid(Integer.parseInt(a[8]), Double.parseDouble(a[9]));
        double[] c = new double[CosyScene.CHANNELS];
        double[] at = new double[com.hexhaki.piece.cosy.CradleScene.PLACE];
        double time = Double.parseDouble(a[1]);
        double rock = Double.parseDouble(a[4]);
        double swing = Double.parseDouble(a[5]);
        double amount = Double.parseDouble(a[6]);
        String[] view = a[7].split("/");
        boolean own = view[0].equals("own");
        com.hexhaki.piece.cosy.CradleScene.at(time, Double.parseDouble(a[2]), Double.parseDouble(a[3]), rock, Double.parseDouble(System.getProperty("close", "0")), swing, amount, kid.size, com.hexhaki.piece.cosy.CradleScene.sit(kid.days, com.hexhaki.piece.npc.Stature.height(kid.girl)), own, 5, at, c);
        if (own) {
            to.look(new double[] {0.0, 1.62, 0.0}, 180.0 + (view.length > 1 ? Double.parseDouble(view[1]) : 0.0), view.length > 2 ? Double.parseDouble(view[2]) : 0.0, 0.0,
                70.0);
        } else {
            double y = Math.toRadians(Double.parseDouble(view[0]));
            double p = Math.toRadians(Double.parseDouble(view[1]));
            double off = 2.6;
            to.aim(new double[] {Math.sin(y) * Math.cos(p) * off, 1.15 + Math.sin(p) * off, -Math.cos(y) * Math.cos(p) * off - 0.15}, new double[] {0.0, 1.15, -0.15}, 42.0);
        }
        for (int x = -6; x < 6; x++) {
            for (int z = -6; z < 6; z++) {
                to.quad(new double[][] {{x, 0, z}, {x + 1, 0, z}, {x + 1, 0, z + 1}, {x, 0, z + 1}}, null, null, (x + z & 1) == 0 ? 0xE4D3A2 : 0xDCCA97, false);
            }
        }
        // (the player looks along -z here: right is +x; the child faces back at them)
        People.Frame f = new People.Frame().move(at[0], at[2], -at[1]).turnDeg(2, at[3]).turnDeg(0, at[4]);
        kid.yaw = 0.0;
        kid.draw(to, f, Kid.Does.HELD, time, com.hexhaki.piece.cosy.CradleScene.rocks(rock), null, 0.0);
        CosyLimb.Sink me = sink(to, People.image(mine));
        CosyBody.Figure g = new CosyBody.Figure(1.0, 1.0, 0.0, 0.0, false);
        CosyBody.arms(c, CosyScene.ME, g, me);
        if (!own) {
            double[] legs = new double[CosyStand.LEGS];
            CosyBody.torso(c, CosyScene.ME, g, me);
            CosyBody.head(c, CosyScene.ME, me);
            for (int side = 0; side < 2; side++) {
                double s = 1.4 * amount * Math.cos(swing * 0.6662 + (side == 0 ? 0.0 : Math.PI));
                int at6 = CosyStand.MINE + side * 6;
                legs[at6] = side == 0 ? 0.111 : -0.111;
                legs[at6 + 1] = -Math.sin(s) * 0.703;
                legs[at6 + 2] = 0.703 - Math.cos(s) * 0.703;
                legs[at6 + 4] = 1.0;
            }
            CosyStand.legs(c, legs, CosyScene.ME, g, me);
        }
        return to.image();
    }

    /** How high a player is {@code t} ticks after they leapt (blocks). */
    private static double leap(double t) {
        double y = 0.0;
        double up = 0.42;
        for (double k = 0.0; k < t && y >= 0.0; k += 0.25) {
            y += up * 0.25;
            up -= 0.0205;
        }
        return Math.max(0.0, y);
    }

    /** The chest of one carried by a player who walked and, {@code leapt} ticks ago, leapt: client/render/FemaleFigure.sway's. */
    private static float[] swayed(double swing, double amount, double leapt, float size) {
        double[] state = new double[4];
        for (double back = 40.0; back > 0.0; back -= 0.5) {
            double was = swing - back * amount;
            double is = was + 0.5 * amount;
            double up = (leap(leapt - back + 0.5) - leap(leapt - back)) * com.hexhaki.piece.FemaleBody.FALL + com.hexhaki.piece.FemaleBody.gaitUp(is, amount)
                - com.hexhaki.piece.FemaleBody.gaitUp(was, amount);
            com.hexhaki.piece.FemaleBody.sway(state, up, com.hexhaki.piece.FemaleBody.gaitSide(is, amount) - com.hexhaki.piece.FemaleBody.gaitSide(was, amount), 0.5);
        }
        return new float[] {com.hexhaki.piece.FemaleBody.rise(state, size), com.hexhaki.piece.FemaleBody.aside(state, size)};
    }

    static BufferedImage carry(String look, String[] a, int w, int h) throws Exception {
        People.Canvas to = new People.Canvas(w, h, 2);
        to.sky(0x8FBCE6, 0xDDEBF3);
        People.Body her = PeopleShots.body(look);
        double[] c = new double[CosyScene.CHANNELS];
        double[] legs = new double[CosyStand.LEGS];
        double time = Double.parseDouble(a[1]);
        double swing = Double.parseDouble(a[5]);
        double amount = Double.parseDouble(a[6]);
        String[] view = a[7].split("/");
        boolean own = view[0].equals("own");
        double leapt = a.length > 8 ? Double.parseDouble(a[8]) : 0.0;
        double high = own ? 0.0 : leap(leapt);
        // (-Dclose=0..1, -Dlook=0..1: the player's Conqueror's Haki gathering, and what it did looked at)
        CarryScene.at(time, Double.parseDouble(a[2]), Double.parseDouble(a[3]), Double.parseDouble(a[4]), Double.parseDouble(System.getProperty("close", "0")),
            Double.parseDouble(System.getProperty("look", "0")), swing, amount, own, her.seed, her.wide(), her.tall(), c, legs);
        if (own) {
            double yaw = view.length > 1 ? Double.parseDouble(view[1]) : 0.0;
            double pitch = view.length > 2 ? Double.parseDouble(view[2]) : 0.0;
            double by = CarryScene.nearer(pitch, 35.0) * CarryScene.up(Double.parseDouble(a[2]), Double.parseDouble(a[3]));
            to.look(new double[] {0.0, 1.62, -by}, 180.0 + yaw, pitch, 0.0, 70.0);
        } else {
            double y = Math.toRadians(Double.parseDouble(view[0]));
            double p = Math.toRadians(Double.parseDouble(view[1]));
            double off = 3.1;
            to.aim(new double[] {Math.sin(y) * Math.cos(p) * off, 1.05 - high + Math.sin(p) * off, -Math.cos(y) * Math.cos(p) * off - 0.15}, new double[] {0.0, 1.05 - high, -0.15}, 42.0);
        }
        for (int x = -6; x < 6; x++) {
            for (int z = -6; z < 6; z++) {
                to.quad(new double[][] {{x, -high, z}, {x + 1, -high, z}, {x + 1, -high, z + 1}, {x, -high, z + 1}}, null, null, (x + z & 1) == 0 ? 0xE4D3A2 : 0xDCCA97, false);
            }
        }
        carried(to, look, her, c, legs, time, swing, amount, leapt, own);
        return to.image();
    }

    /** ... the two of them as {@code c} and {@code legs} have them; {@code own}: no more of the player than their arms. */
    static void carried(People.Canvas to, String look, People.Body her, double[] c, double[] legs, double time, double swing, double amount, double leapt, boolean own)
        throws Exception {
        String file = People.SKINS + look;
        com.hexhaki.piece.npc.Build build = her.build();
        int outfit = Integer.getInteger("swim", 0); // (-Dswim=1: carried in swimwear)
        CosyLimb.Sink skin = sink(to, People.image(file + (outfit == 0 ? ".png" : "_swim.png")));
        CosyBody.Figure f = new CosyBody.Figure(build.shoulders(), build.hips(), her.woman ? build.chest() : 0.0, 0.0, true)
            .swayed(swayed(swing, amount, leapt, her.build().chest()));
        CosyBody.torso(c, CosyScene.HEAD, f, skin);
        CosyBody.arms(c, CosyScene.HEAD, f, skin);
        CosyStand.legs(c, legs, CosyScene.HEAD, f, skin);
        CosyBody.head(c, CosyScene.HEAD, skin);
        jewels(to, c, CosyScene.HEAD, f);
        if (outfit != 0) {
            CosyLimb.Sink suit = sink(to, People.image(People.SKINS + "swim_" + com.hexhaki.piece.npc.Swim.sheet(outfit) + ".png"), com.hexhaki.piece.npc.Swim.colour(outfit));
            CosyBody.torso(c, CosyScene.HEAD, f, suit);
            CosyStand.legs(c, legs, CosyScene.HEAD, f, suit);
        }
        if (c[CosyScene.SHUT] > 0.5 || Blinks.shut(her.seed, (float) time)) {
            CosyBody.head(c, CosyScene.HEAD, sink(to, People.image(file + "_closed.png")));
        }
        if (c[CosyScene.BLUSH] > 0.02) {
            to.alpha = 0.42 * c[CosyScene.BLUSH];
            CosyBody.blush(c, CosyScene.HEAD, PeopleShots.cheeks(look), sink(to, null));
            to.alpha = 1.0;
        }
        CosyLimb.Sink me = sink(to, People.image(mine));
        CosyBody.Figure g = new CosyBody.Figure(1.0, 1.0, 0.0, 0.0, false);
        CosyBody.arms(c, CosyScene.ME, g, me);
        if (!own) {
            CosyBody.torso(c, CosyScene.ME, g, me);
            CosyBody.head(c, CosyScene.ME, me);
            for (int side = 0; side < 2; side++) { // (the game's own stiff legs, striding)
                double s = 1.4 * amount * Math.cos(swing * 0.6662 + (side == 0 ? 0.0 : Math.PI));
                int at = CosyStand.MINE + side * 6;
                double hip = 0.703;
                legs[at] = side == 0 ? 0.111 : -0.111;
                legs[at + 1] = -Math.sin(s) * hip;
                legs[at + 2] = hip - Math.cos(s) * hip;
                legs[at + 4] = 1.0;
            }
            CosyStand.legs(c, legs, CosyScene.ME, g, me);
        }
    }
}
