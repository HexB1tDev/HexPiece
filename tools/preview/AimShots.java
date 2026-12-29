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
import com.hexhaki.piece.aim.AimLines;
import com.hexhaki.piece.aim.Butt;
import com.hexhaki.piece.aim.Holding;
import com.hexhaki.piece.aim.Lesson;
import com.hexhaki.piece.aim.Marksman;
import com.hexhaki.piece.aim.Stances;
import com.hexhaki.piece.client.sword.KatanaMesh;
import com.hexhaki.piece.cosy.CosyLimb;
import com.hexhaki.piece.gun.Gun;
import com.hexhaki.piece.ui.AimHudView;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import javax.imageio.ImageIO;

/**
 * A townsperson with a gun as aim/Stances has them stand: {@code AimShots sheet OUT.png} every stance from three sides, right and wrong; {@code AimShots marines OUT/ WxH FROM-TO:STEP}
 * two Marines raise, aim, fire and lower theirs; {@code AimShots lesson OUT/ WxH FROM-TO:STEP[,FROM-TO:STEP]} a whole
 * lesson through the teacher's eyes, played by the rules of aim/Lesson, the hud over it.
 */
public final class AimShots {
    private AimShots() {
    }

    public static void main(String[] args) throws Exception {
        if (args[0].equals("sheet")) {
            sheet(args[1]);
        } else if (args[0].equals("marines")) {
            marines(args);
        } else {
            lesson(args);
        }
    }

    /** One with a gun: {@code right} her barrel's way in her own body, as client/npc/GunArms draws it. */
    static void draw(People.Canvas to, People.Body b, boolean two, float up, float yaw, float pitch, float[] wrong, float kick, float air)
        throws ReflectiveOperationException {
        draw(to, b, two, up, yaw, pitch, wrong, kick, air, 1.0F);
    }

    static void draw(People.Canvas to, People.Body b, boolean two, float up, float yaw, float pitch, float[] wrong, float kick, float air, float legs)
        throws ReflectiveOperationException {
        b.pose = Stances.pose(two, up, yaw, pitch, wrong, kick, air, legs);
        b.shut = wrong[Lesson.Fault.HEAD.ordinal()] > 0.4F;
        b.draw(to);
        float[] way = Stances.barrel(two, up, yaw, pitch, wrong, kick);
        float rad = (float) (Math.PI / 180.0);
        float[] arm = b.pose[2];
        // the fist's centre, the arm's turn undone (its roll, yaw, pitch in reverse), the barrel's way, the top up
        People.Frame f = b.parts[2].copy().move(-0.5 / 16, 8.5 / 16, 0).turn(0, -arm[3] * rad).turn(1, -arm[4] * rad).turn(2, -arm[5] * rad)
            .turnDeg(1, way[0]).turnDeg(0, way[1]).turnDeg(2, 180.0);
        gun(to, f, two ? Gun.LONGARM : Gun.FLINTLOCK, kick);
    }

    private static final Map<String, KatanaMesh> MESHES = new ConcurrentHashMap<>();

    /** The gun itself, held by its trigger at the frame's middle; {@code flash} above 0: it goes off. */
    private static void gun(People.Canvas to, People.Frame f, Gun gun, float flash) {
        KatanaMesh mesh = MESHES.computeIfAbsent(gun.key(), key -> {
            try {
                return KatanaMesh.read("/assets/hexhaki/gun/" + key + ".hkm", key);
            } catch (java.io.IOException missing) {
                throw new IllegalStateException(missing);
            }
        });
        double s = Gun.SCALE;
        float[] trigger = gun.trigger();
        f.move(-trigger[0] * s, -trigger[1] * s, -trigger[2] * s).size(s, s, s);
        mesh(to, f, mesh);
        if (flash > 0.75F) {
            float[] m = gun.muzzle();
            for (int i = 0; i < 3; i++) {
                double a = Math.PI * i / 3.0;
                double x = Math.cos(a) * 3.2;
                double y = Math.sin(a) * 3.2;
                to.quad(new double[][] {f.at(m[0], m[1], m[2] + 0.5), f.at(m[0] + x, m[1] + y, m[2] - 5.0), f.at(m[0], m[1], m[2] - 14.0), f.at(m[0] - x, m[1] - y, m[2] - 5.0)}, null, null,
                    0xFFD36B, false);
            }
        }
    }

    /** A gun's mesh in the frame of its own model px. */
    static void mesh(People.Canvas to, People.Frame f, KatanaMesh mesh) {
        mesh(to, f, mesh, "gun");
    }

    /** {@code mesh} in the colours of {@code atlas}: gun, or grand_line for the named guns. */
    static void mesh(People.Canvas to, People.Frame f, KatanaMesh mesh, String atlas) {
        BufferedImage skin = People.IMAGES.computeIfAbsent(atlas, key -> {
            try {
                return ImageIO.read(new File("art/gun/" + key + ".png"));
            } catch (java.io.IOException missing) {
                throw new IllegalStateException(missing);
            }
        });
        float[] p = mesh.positions();
        float[] t = mesh.uvs();
        int[] q = mesh.corners();
        for (int i = 0; i < q.length; i += 4) {
            double[][] at = new double[4][];
            double[][] uv = new double[4][];
            for (int k = 0; k < 4; k++) {
                int v = q[i + k];
                at[k] = f.at(p[v * 3], p[v * 3 + 1], p[v * 3 + 2]);
                uv[k] = new double[] {t[v * 2], t[v * 2 + 1]};
            }
            to.quad(at, uv, skin, 0xFFFFFF, true);
        }
    }

    /** Put away, as client/npc/GunArms carries it. */
    static void carried(People.Canvas to, People.Body b, boolean two) throws ReflectiveOperationException {
        b.draw(to);
        float[] at = Stances.carried(two);
        gun(to, b.parts[1].copy().move(at[0] / 16, at[1] / 16, at[2] / 16).turnDeg(2, at[4]).turnDeg(0, at[3]).turnDeg(2, at[5]), two ? Gun.LONGARM : Gun.FLINTLOCK, 0.0F);
    }

    private static float[] none() {
        return new float[4];
    }

    private static float[] one(Lesson.Fault... faults) {
        float[] out = new float[4];
        for (Lesson.Fault fault : faults) {
            out[fault.ordinal()] = 1.0F;
        }
        return out;
    }

    private static void sheet(String file) throws Exception {
        Object[][] rows = {
            {false, 0.0F, 0.0F, none(), 0.0F}, {false, 0.5F, 0.0F, none(), 0.0F}, {false, 1.0F, 0.0F, none(), 0.0F}, {false, 1.0F, -25.0F, none(), 0.0F},
            {false, 1.0F, 25.0F, none(), 0.0F}, {false, 1.0F, 0.0F, none(), 1.0F},
            {true, 0.0F, 0.0F, none(), 0.0F}, {true, 0.5F, 0.0F, none(), 0.0F}, {true, 1.0F, 0.0F, none(), 0.0F}, {true, 1.0F, -25.0F, none(), 0.0F},
            {true, 1.0F, 25.0F, none(), 0.0F}, {true, 1.0F, 0.0F, none(), 1.0F},
            {false, 1.0F, 0.0F, one(Lesson.Fault.FEET), 0.0F}, {false, 1.0F, 0.0F, one(Lesson.Fault.HIPS), 0.0F}, {false, 1.0F, 0.0F, one(Lesson.Fault.ARMS), 0.0F},
            {false, 1.0F, 0.0F, one(Lesson.Fault.HEAD), 0.0F}, {false, 1.0F, 0.0F, one(Lesson.Fault.values()), 0.0F}, {true, 1.0F, 0.0F, one(Lesson.Fault.values()), 0.0F},
            {false, -1.0F, 0.0F, none(), 0.0F}, {true, -1.0F, 0.0F, none(), 0.0F}};
        int w = 210;
        int h = 250;
        BufferedImage all = new BufferedImage(w * 9, h * 7, BufferedImage.TYPE_INT_RGB);
        for (int i = 0; i < rows.length; i++) {
            Object[] r = rows[i];
            for (int view = 0; view < 3; view++) {
                People.Canvas to = new People.Canvas(w, h, 2);
                to.sky(0x7FB8E6, 0xD6ECF5);
                double a = Math.toRadians(new double[] {90.0, 215.0, 330.0}[view]);
                to.aim(new double[] {Math.sin(a) * 4.2, 1.7, -Math.cos(a) * 4.2 + 0.2}, new double[] {0.0, 0.98, -0.25}, 34);
                People.Body b = PeopleShots.body(i % 2 == 0 ? "civilian_9" : "civilian_12");
                b.yaw = 180.0;
                if ((Float) r[1] < 0.0F) {
                    carried(to, b, (Boolean) r[0]);
                } else {
                    draw(to, b, (Boolean) r[0], (Float) r[1], 0.0F, (Float) r[2], (float[]) r[3], (Float) r[4], 0.0F);
                }
                all.getGraphics().drawImage(to.image(), (i % 3 * 3 + view) * w, i / 3 * h, null);
            }
        }
        ImageIO.write(all, "png", new File(file));
    }

    /** Two Marines (client/npc/SeaGuns): lowered, up and aimed, the look swept up and down, the shot, held a moment, down again. */
    private static void marines(String[] args) throws Exception {
        String[] size = args[2].split("x");
        int[] span = java.util.Arrays.stream(args[3].split("[-:]")).mapToInt(Integer::parseInt).toArray();
        new File(args[1]).mkdirs();
        for (int now = span[0]; now <= span[1]; now += span[2]) {
            People.Canvas to = new People.Canvas(Integer.parseInt(size[0]), Integer.parseInt(size[1]), 2);
            to.sky(0x7FB8E6, 0xD6ECF5);
            to.aim(new double[] {-2.6, 1.75, -4.6}, new double[] {0.15, 1.0, -0.2}, 34);
            double t = now < 74 ? Math.max(0.0, Math.min(1.0, (now - 16) / 5.0)) : Math.max(0.0, 1.0 - (now - 81) / 7.0);
            float up = (float) (Math.min(1.0, t) * Math.min(1.0, t) * (3.0 - 2.0 * Math.min(1.0, t)));
            float pitch = now < 24 || now > 64 ? 0.0F : (float) (-26.0 * Math.sin(Math.PI * (now - 24) / 20.0));
            float kick = now < 74 ? 0.0F : Stances.kick(now - 74);
            for (int i = 0; i < 2; i++) {
                People.Body b = PeopleShots.body(i == 0 ? "marine_3" : "marine_4");
                b.yaw = 180.0;
                b.x = i == 0 ? -0.75 : 0.85;
                draw(to, b, i == 1, up, 0.0F, pitch, Stances.upright(), kick, 0.0F, 0.0F);
            }
            ImageIO.write(to.image(), "png", new File(args[1], String.format("%04d.png", now)));
        }
    }

    // ------------------------------------------------------------------------------------------------------------------------- a lesson

    private static final double FROM = -7.0;
    private static final double FAR = 9.0;

    /** The learner at (0, FROM) facing down +z, the straw FAR blocks on; the teacher clicks what is wrong, then stands by their shoulder. */
    private static void lesson(String[] args) throws Exception {
        String[] size = args[2].split("x");
        int w = Integer.parseInt(size[0]);
        int h = Integer.parseInt(size[1]);
        List<int[]> spans = new ArrayList<>();
        int last = 0;
        for (String one : args[3].split(",")) {
            String[] span = one.split("[-:]");
            spans.add(new int[] {Integer.parseInt(span[0]), Integer.parseInt(span[1]), Integer.parseInt(span[2])});
            last = Integer.parseInt(span[1]);
        }
        new File(args[1]).mkdirs();
        long seed = 21L;
        int skill = 0;
        int faults = Lesson.Fault.FEET.bit() | Lesson.Fault.ARMS.bit() | Lesson.Fault.HEAD.bit();
        float[] wrong = new float[4];
        Lesson.Phase phase = Lesson.Phase.STANCE;
        int since = 0;
        int held = Holding.up(0);
        int shotAt = -1;
        List<double[]> marks = new ArrayList<>();
        int points = 0;
        Lesson.Sight sight = null;
        String says = AimLines.pick("ready", "TIMID", 0, "Rei");
        int until = 60;
        double beside = 0.0;
        double zoom = 0.0;
        double leadX = 0.0;
        double leadY = 0.0;
        ExecutorService pool = Executors.newFixedThreadPool(3);
        List<Future<BufferedImage>> frames = new ArrayList<>();
        for (int now = 0; now <= last; now++) {
            int t = now - since;
            boolean hold = false;
            Lesson.Fault under = null;
            switch (phase) {
                case STANCE -> {
                    for (Lesson.Fault fault : new Lesson.Fault[] {Lesson.Fault.FEET, Lesson.Fault.ARMS, Lesson.Fault.HEAD}) {
                        if (under == null && (faults & fault.bit()) != 0) {
                            under = fault;
                        }
                    }
                    if (t == 56) {
                        faults &= ~under.bit();
                        since = now;
                        says = AimLines.pick(faults == 0 ? "stands" : "fix_" + under.word(), "TIMID", 1, "Rei");
                        until = now + 50;
                        if (faults == 0) {
                            phase = Lesson.Phase.AIM;
                        }
                    }
                }
                case AIM -> {
                    if (sight == null) {
                        sight = new Lesson.Sight(seed, marks.size(), skill);
                    }
                    if (t > 24) {
                        // (the teacher's hand on the mouse: toward the middle, a little late)
                        leadX += (-sight.x() * 0.9 - leadX) * 0.1;
                        leadY += (-sight.y() * 0.9 - leadY) * 0.1;
                        hold = t > 40 && sight.left() > 0.12 && (sight.lungs() < 0.16 || sight.left() < 1.0);
                    }
                    sight.tick(leadX, leadY, hold);
                    if (t > 50 && hold && sight.left() < 0.6 && Math.hypot(sight.x(), sight.y()) < 0.16 || t > 150) {
                        double[] jerk = Lesson.flinch(seed, marks.size(), skill);
                        double[] hit = {sight.x() + jerk[0], sight.y() + jerk[1]};
                        int score = Lesson.score(hit[0], hit[1]);
                        marks.add(hit);
                        points += score;
                        shotAt = now;
                        says = AimLines.pick(marks.size() == 1 && score > 0 ? "first" : score == 10 ? "ten" : score == 0 ? "miss" : "hit", "TIMID", marks.size(), "Rei");
                        until = now + 50;
                        phase = Lesson.Phase.LOADS;
                        since = now;
                        sight = null;
                    }
                }
                case LOADS -> {
                    if (t == 14) {
                        held = Holding.low(now);
                    }
                    if (t >= 46) {
                        since = now;
                        phase = marks.size() < Lesson.SHOTS ? Lesson.Phase.AIM : Lesson.Phase.DONE;
                        held = phase == Lesson.Phase.AIM ? Holding.up(now) : held;
                        if (phase == Lesson.Phase.DONE) {
                            System.out.println("done at " + now + ": " + points);
                            says = AimLines.pick("well", "TIMID", 2, "Rei");
                            until = now + 70;
                        }
                    }
                }
                default -> {
                }
            }
            t = now - since;
            for (int i = 0; i < 4; i++) {
                wrong[i] += Math.max(-1.0F / 9.0F, Math.min(1.0F / 9.0F, (faults >> i & 1) - wrong[i]));
            }
            boolean aims = phase == Lesson.Phase.AIM || phase == Lesson.Phase.LOADS;
            beside = phase == Lesson.Phase.DONE ? 0.0 : beside + ((aims ? 1.0 : 0.0) - beside) * 0.09;
            zoom += ((aims && beside > 0.8 ? 1.0 : 0.0) - zoom) * 0.22;
            for (int[] span : spans) {
                if (now < span[0] || now > span[1] || (now - span[0]) % span[2] != 0) {
                    continue;
                }
                AimHudView.State hud = new AimHudView.State();
                hud.name = "Freya";
                hud.phase = phase;
                hud.faults = faults;
                hud.under = under;
                hud.scores = marks.stream().mapToInt(m -> Lesson.score(m[0], m[1])).toArray();
                hud.lungs = sight == null ? 0.5 : sight.lungs();
                hud.left = sight == null ? 1.0 : sight.left();
                hud.spent = sight != null && sight.spent();
                hud.holds = hold;
                hud.points = points;
                hud.skill = skill;
                hud.after = Marksman.taught(skill, Lesson.well(points, 0), 0);
                hud.time = t / 20.0;
                hud.bars = 50;
                float[] stands = wrong.clone();
                for (int i = 0; i < 4; i++) {
                    stands[i] = stands[i] * stands[i] * (3.0F - 2.0F * stands[i]);
                }
                float up = Holding.up(held, now, 0.0F);
                float kick = shotAt < 0 ? 0.0F : Stances.kick(now - shotAt);
                double sx = sight == null ? 0.0 : sight.x();
                double sy = sight == null ? 0.0 : sight.y();
                boolean seen = sight != null;
                float yaw = (float) Math.toDegrees(Math.atan2(sx, FAR));
                float pitch = (float) -Math.toDegrees(Math.atan2(Butt.HIGH + sy - 1.55, FAR));
                double air = sight == null ? 0.5 : sight.lungs();
                double steady = sight == null ? 1.0 : sight.steady();
                List<double[]> holes = new ArrayList<>(marks);
                double b = beside * beside * (3.0 - 2.0 * beside);
                double lookY = under == null ? 1.3 : under == Lesson.Fault.FEET ? 0.35 : under == Lesson.Fault.ARMS ? 1.2 : 1.62;
                double[] eye = {2.0 + (-0.85 - 2.0) * b, 1.62, FROM + 2.4 + (-1.0 - 2.4) * b, 0.0, lookY + (Butt.HIGH - lookY) * b, FROM + 0.1 + (FAR - 0.1) * b, 62 * (1.0 - 0.52 * zoom)};
                List<Object[]> words = now < until && b < 0.5 || now < until && phase == Lesson.Phase.LOADS ? List.<Object[]>of(new Object[] {b < 0.5 ? 0.0 : -0.1, 2.0, b < 0.5 ? FROM : FROM + 3.0, says}) : List.of();
                int when = now;
                frames.add(pool.submit(() -> {
                    BufferedImage out = AweShots.frame(List.of(), words, List.of(), 0, 0, when, w, h, eye, to -> {
                        try {
                            People.Body body = PeopleShots.body("civilian_9");
                            body.z = FROM;
                            draw(to, body, false, up, yaw, pitch, stands, kick, (float) air);
                        } catch (ReflectiveOperationException broken) {
                            throw new IllegalStateException(broken);
                        }
                        straw(to, holes, seen ? new double[] {sx, sy, 0.075 + 0.11 * Math.min(1.4, steady)} : null);
                    });
                    Graphics2D g = out.createGraphics();
                    g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_OFF);
                    g.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 8));
                    UiPreview.ImageCanvas c = new UiPreview.ImageCanvas(g);
                    c.fill(w / 2 - 4, h / 2, w / 2 + 5, h / 2 + 1, 0xC0FFFFFF);
                    c.fill(w / 2, h / 2 - 4, w / 2 + 1, h / 2 + 5, 0xC0FFFFFF);
                    c.fill(w / 2 - 91, h - 22, w / 2 + 91, h, 0xC0303030);
                    AimHudView.draw(c, w, h, hud);
                    g.dispose();
                    return out;
                }));
            }
        }
        pool.shutdown();
        for (int i = 0; i < frames.size(); i++) {
            ImageIO.write(frames.get(i).get(), "png", new File(args[1], String.format("%04d.png", i)));
        }
    }

    /** The straw FAR blocks before the learner, its holes, and the sight on it. */
    private static void straw(People.Canvas to, List<double[]> holes, double[] sight) {
        BufferedImage skin = People.IMAGES.computeIfAbsent("straw", key -> {
            try {
                return ImageIO.read(new File("src/main/resources/assets/hexhaki/" + Butt.TEXTURE));
            } catch (java.io.IOException missing) {
                throw new IllegalStateException(missing);
            }
        });
        // (the way of yaw 0 is +z, and what is right of one who looks along it is -x)
        CosyLimb.Sink sink = (at, uv, nx, ny, nz) -> {
            double[][] p = new double[4][];
            double[][] t = new double[4][];
            for (int i = 0; i < 4; i++) {
                p[i] = new double[] {-at[i * 3], at[i * 3 + 2], FROM + FAR + at[i * 3 + 1]};
                t[i] = new double[] {uv[i * 2], uv[i * 2 + 1]};
            }
            to.quad(p, t, skin, 0xFFFFFF, true);
        };
        Butt.draw(sink);
        for (int i = 0; i < holes.size(); i++) {
            if (Math.hypot(holes.get(i)[0], holes.get(i)[1]) < Lesson.FACE) {
                Butt.hole(sink, holes.get(i)[0], holes.get(i)[1], i);
            }
        }
        if (sight != null) {
            Butt.sight(sink, sight[0], sight[1], sight[2]);
        }
    }
}
