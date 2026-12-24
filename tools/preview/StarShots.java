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
import com.hexhaki.piece.cosy.CosyGame;
import com.hexhaki.piece.cosy.CosyLimb;
import com.hexhaki.piece.cosy.CosyScene;
import com.hexhaki.piece.cosy.CosyView;
import com.hexhaki.piece.npc.Blinks;
import com.hexhaki.piece.stars.OwnStars;
import com.hexhaki.piece.stars.StarGame;
import com.hexhaki.piece.stars.StarSky;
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
 * Two under the stars as the player sees them (stars/StarSky, cosy/CosyScene), with the screen over them (ui/CosyHudView):
 * {@code StarShots OUT COLUMNS WxH SHOT...}; OUT ending in / writes one picture a shot. A shot is
 * {@code TICKS:LOOK[:YAW/UP or auto[:LYING[:ACT/AGE[:SAID[:over]]]]]}: a night played by a steady hand for so many ticks, seen where that
 * hand is ({@code auto}) or where told. {@code -Dseed}, {@code -Down} (they have a figure of their own already), {@code -Dher} (looking at them).
 */
public final class StarShots {
    private StarShots() {
    }

    record Shot(int ticks, String look, boolean auto, double yaw, double up, CosyScene.Posture lying, CosyScene.Act act, double age, String said, boolean over) {
    }

    static final byte[] STROKE = {0, 4, 1, 5, 8, 4, 6};
    static final OwnStars OURS = new OwnStars("The Two Fools", 77, STROKE);

    public static void main(String[] args) throws Exception {
        String[] size = args[2].split("x");
        int w = Integer.parseInt(size[0]);
        int h = Integer.parseInt(size[1]);
        ExecutorService pool = Executors.newFixedThreadPool(4);
        List<Future<BufferedImage>> drawn = new ArrayList<>();
        for (int i = 3; i < args.length; i++) {
            String[] a = args[i].split(":");
            boolean auto = a.length < 3 || a[2].equals("auto");
            String[] at = auto ? new String[] {"0", "0"} : a[2].split("/");
            String[] act = a.length > 4 ? a[4].split("/") : new String[] {"NONE", "0"};
            Shot s = new Shot(Integer.parseInt(a[0]), a[1], auto, Double.parseDouble(at[0]), Double.parseDouble(at[1]),
                CosyScene.Posture.valueOf(a.length > 3 ? a[3] : "BACK"), CosyScene.Act.valueOf(act[0]), Double.parseDouble(act[1]), a.length > 5 ? a[5].replace('_', ' ') : "",
                a.length > 6);
            drawn.add(pool.submit((Callable<BufferedImage>) () -> draw(s, w, h)));
        }
        pool.shutdown();
        if (args[0].endsWith("/")) {
            new File(args[0]).mkdirs();
            for (int i = 0; i < drawn.size(); i++) {
                ImageIO.write(drawn.get(i).get(), "png", new File(args[0], String.format("f%04d.png", i)));
            }
            return;
        }
        int columns = Math.min(Integer.parseInt(args[1]), drawn.size());
        BufferedImage sheet = new BufferedImage(w * columns, h * ((drawn.size() + columns - 1) / columns), BufferedImage.TYPE_INT_RGB);
        for (int i = 0; i < drawn.size(); i++) {
            sheet.getGraphics().drawImage(drawn.get(i).get(), i % columns * w, i / columns * h, null);
        }
        ImageIO.write(sheet, "png", new File(args[0]));
    }

    private static double[] angles(double[] at) {
        return new double[] {Math.toDegrees(Math.atan2(at[0], at[2])), Math.toDegrees(Math.asin(at[1]))};
    }

    /** The night after {@code ticks}, each star joined as the hand comes to it. */
    static StarSky.State played(int ticks) {
        StarSky.State s = new StarSky.State();
        boolean own = Boolean.getBoolean("own");
        StarGame g = new StarGame(Integer.getInteger("seed", 7), own);
        s.game = g;
        s.layout = OURS.seed();
        s.own = own ? OURS : OwnStars.NONE;
        double[] look = {0.0, StarSky.UP};
        for (int t = 0; t < ticks; t++) {
            g.tick();
            double[] to = {0.0, StarSky.UP};
            s.drawing = false;
            switch (g.phase()) {
                case SHOW, TOLD -> to = angles(middle(StarSky.figure(g.figure(), g.index())));
                case TRACE -> {
                    to = angles(StarSky.figure(g.figure(), g.index())[g.next()]);
                    s.drawing = g.reached() > 0;
                }
                case DRAW -> {
                    if (g.since() > 50) {
                        to = angles(StarSky.own(s.layout, true)[STROKE[Math.min(s.joined, STROKE.length - 1)]]);
                        s.drawing = s.joined > 0;
                    }
                }
                default -> {
                }
            }
            double was = look[0];
            double wasUp = look[1];
            double dx = Math.IEEEremainder(to[0] - look[0], 360.0);
            double dy = to[1] - look[1];
            double go = Math.min(1.0, 1.1 / Math.max(1.0E-6, Math.hypot(dx * Math.cos(Math.toRadians(look[1])), dy)));
            look[0] += dx * go;
            look[1] += dy * go;
            if (g.phase() == StarGame.Phase.TRACE && g.since() > 20) {
                int star = StarSky.under(StarSky.figure(g.figure(), g.index()), was, wasUp, look[0], look[1]);
                if (star >= 0) {
                    g.trace(star);
                }
            } else if (g.phase() == StarGame.Phase.DRAW && g.since() > 50) {
                int star = StarSky.under(StarSky.own(s.layout, true), was, wasUp, look[0], look[1]);
                if (s.joined < STROKE.length && star == STROKE[s.joined]) {
                    s.stroke[s.joined++] = (byte) star;
                    if (s.joined == STROKE.length) {
                        g.drawn(STROKE);
                        s.own = OURS;
                    }
                }
            }
        }
        s.yaw = look[0];
        s.up = look[1];
        s.time = ticks;
        return s;
    }

    private static double[] middle(double[][] at) {
        double[] m = new double[3];
        for (double[] p : at) {
            for (int i = 0; i < 3; i++) {
                m[i] += p[i] / at.length;
            }
        }
        double n = Math.sqrt(m[0] * m[0] + m[1] * m[1] + m[2] * m[2]);
        return new double[] {m[0] / n, m[1] / n, m[2] / n};
    }

    static BufferedImage draw(Shot m, int w, int h) throws Exception {
        People.Canvas to = new People.Canvas(w, h, 2);
        to.sky(0x070A1C, 0x141B3A);
        People.Body her = PeopleShots.body(m.look());
        int seed = her.seed;
        double[] c = CosyScene.at(m.lying(), m.lying(), 1000.0, m.act(), m.age(), -1.0, 40.0 + m.ticks(), 0.3, seed, her.wide(), her.tall(), new double[CosyScene.CHANNELS]);
        StarSky.State s = played(m.ticks());
        if (!m.auto()) {
            s.yaw = m.yaw();
            s.up = m.up();
        }
        double[] eye = {c[CosyScene.EYE], c[CosyScene.EYE + 1], c[CosyScene.EYE + 2]};
        if (m.over()) {
            eye = CosyView.over(m.yaw(), m.up(), new double[3]);
            to.aim(eye, CosyView.BED, CosyView.BESIDE);
        } else if (Boolean.getBoolean("her")) {
            double dx = c[CosyScene.AIM] - eye[0];
            double dy = c[CosyScene.AIM + 1] - eye[1];
            double dz = c[CosyScene.AIM + 2] - eye[2];
            double yaw = Math.toDegrees(Math.atan2(-dx, dz));
            to.look(eye, yaw, Math.toDegrees(Math.atan2(-dy, Math.hypot(dx, dz))), -c[CosyScene.LEAN] * CosyView.tip(yaw, 0.0), CosyView.WITHIN);
        } else {
            to.look(eye, 180.0 + s.yaw, -s.up, 0.0, CosyView.WITHIN);
        }
        double[] from = eye;
        com.hexhaki.piece.dragon.FireMesh.Sink sky = (xyz, argb) -> {
            double[][] p = new double[4][];
            double[] rgb = new double[3];
            double a = 0.0;
            for (int i = 0; i < 4; i++) {
                p[i] = new double[] {from[0] + xyz[i * 3], from[1] + xyz[i * 3 + 1], from[2] - xyz[i * 3 + 2]};
                a += (argb[i] >>> 24) / 255.0 / 4.0;
            }
            shaded(to, p, argb);
        };
        synchronized (CosyArt.class) {
            StarSky.draw(sky, s, 80.0, Boolean.getBoolean("her") ? 80.0 : 3.4);
        }
        // the ground, a hill or two
        to.warm = new double[] {0.52, 0.60, 0.92};
        double floor = -CosyBlanket.THICK;
        for (int x = -14; x < 14; x++) {
            for (int z = -16; z < 8; z++) {
                to.quad(new double[][] {{x, floor, z}, {x + 1, floor, z}, {x + 1, floor, z + 1}, {x, floor, z + 1}}, null, null, (x + z & 1) == 0 ? 0x2F4A2B : 0x2B4528, false);
            }
        }
        to.lamps = CosyView.LAMPS;
        to.warm = new double[] {1.0, 0.94, 0.86};
        BufferedImage pillow = People.image(CosyShots.COSY + "pillow.png");
        BufferedImage cloth = People.image(CosyShots.COSY + "blanket.png");
        CosyBlanket.quilt(CosyShots.sink(to, cloth, 0x4B5F9E, true));
        CosyBlanket.pillow(0.50, 0.06, 0.44, c[CosyScene.HEAD], CosyShots.sink(to, pillow, 0xFFFFFF, false));
        CosyBlanket.pillow(-0.50, 0.06, 0.44, c[CosyScene.ME], CosyShots.sink(to, pillow, 0xFFFFFF, false));
        String file = People.SKINS + m.look();
        com.hexhaki.piece.npc.Build build = her.build();
        CosyLimb.Sink skin = CosyShots.sink(to, People.image(file + ".png"), 0xFFFFFF, false);
        CosyBody.draw(c, CosyScene.HEAD, new CosyBody.Figure(build.shoulders(), build.hips(), her.woman ? build.chest() : 0.0, 0.0, true), skin);
        CosyBody.head(c, CosyScene.HEAD, skin);
        if (c[CosyScene.SHUT] > 0.5 || Blinks.shut(seed, m.ticks())) {
            CosyBody.head(c, CosyScene.HEAD, CosyShots.sink(to, People.image(file + "_closed.png"), 0xFFFFFF, false));
        }
        CosyLimb.Sink own = CosyShots.sink(to, People.image(CosyShots.mine), 0xFFFFFF, false);
        if (m.over()) {
            CosyBody.draw(c, CosyScene.ME, new CosyBody.Figure(1.0, 1.0, 0.0, 0.0, true), own);
            CosyBody.head(c, CosyScene.ME, own);
        } else {
            CosyBody.own(c, new CosyBody.Figure(1.0, 1.0, 0.0, 0.0, true), own);
        }
        CosyBlanket.draw(c, 1.0, her.woman ? build.chest() : 0.0, CosyShots.sink(to, cloth, 0xB0384A, true));
        BufferedImage out = to.image();
        if (m.over()) {
            return out;
        }
        BufferedImage lit = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
        java.awt.Graphics2D g = lit.createGraphics();
        g.drawImage(out, 0, 0, null);
        double scale = w >= 800 ? 2.0 : 1.5;
        g.scale(scale, scale);
        CosyHudView.State hud = new CosyHudView.State();
        StarGame game = s.game;
        hud.name = "Mira";
        hud.sky = true;
        hud.row = Boolean.getBoolean("her") ? CosyHudView.Row.TOUCH : CosyHudView.Row.STARS;
        hud.lying = m.lying();
        hud.act = m.act();
        hud.age = m.age();
        hud.held = m.act() != CosyScene.Act.NONE;
        hud.warmth = Math.min(1.0, m.ticks() / 3200.0);
        hud.draws = game.phase() == StarGame.Phase.TRACE || game.phase() == StarGame.Phase.DRAW;
        hud.another = game.phase() == StarGame.Phase.FREE;
        hud.wish = game.wishing() >= 0;
        hud.hand = hud.draws ? 1.0 : 0.0;
        hud.drawing = s.drawing;
        hud.hint = m.ticks() < 200;
        hud.time = m.ticks();
        hud.said = m.said();
        hud.saidFor = m.said().isEmpty() ? -1.0 : 30.0;
        boolean own2 = game.phase() == StarGame.Phase.NAMED || game.phase() == StarGame.Phase.REMEMBER;
        if (game.phase() == StarGame.Phase.TOLD || own2) {
            hud.title = own2 ? s.own.name() : game.figure().title;
            hud.below = own2 ? "yours and Mira's" : game.index() + 1 + " of " + StarGame.ROUNDS;
            hud.titleFor = game.since();
        }
        CosyHudView.draw(new UiPreview.ImageCanvas(g), (int) (w / scale), (int) (h / scale), hud);
        g.dispose();
        return lit;
    }

    /** A quad of light with a colour at each corner, in as many flat pieces as it takes. */
    static void shaded(People.Canvas to, double[][] p, int[] argb) {
        int n = 4;
        boolean flat = argb[0] == argb[1] && argb[1] == argb[2] && argb[2] == argb[3];
        if (flat) {
            n = 1;
        }
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                double[][] q = {mix(p, i / (double) n, j / (double) n), mix(p, (i + 1.0) / n, j / (double) n), mix(p, (i + 1.0) / n, (j + 1.0) / n),
                    mix(p, i / (double) n, (j + 1.0) / n)};
                double u = (i + 0.5) / n;
                double v = (j + 0.5) / n;
                double[] c = new double[4];
                double[] k = {(1 - u) * (1 - v), u * (1 - v), u * v, (1 - u) * v};
                for (int x = 0; x < 4; x++) {
                    for (int b = 0; b < 4; b++) {
                        c[b] += k[x] * (argb[x] >>> 24 - 8 * b & 255);
                    }
                }
                to.alpha = c[0] / 255.0;
                if (to.alpha > 0.004) {
                    to.quad(q, null, null, (int) c[1] << 16 | (int) c[2] << 8 | (int) c[3], false);
                }
            }
        }
        to.alpha = 1.0;
    }

    private static double[] mix(double[][] p, double u, double v) {
        double[] out = new double[3];
        for (int i = 0; i < 3; i++) {
            out[i] = p[0][i] * (1 - u) * (1 - v) + p[1][i] * u * (1 - v) + p[2][i] * u * v + p[3][i] * (1 - u) * v;
        }
        return out;
    }
}
