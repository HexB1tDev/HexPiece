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
import com.hexhaki.piece.client.sword.KatanaMesh;
import com.hexhaki.piece.sword.BladeCoat;
import com.hexhaki.piece.sword.BladeGlint;
import com.hexhaki.piece.sword.Katana;
import com.hexhaki.piece.sword.SayaSlide;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import javax.imageio.ImageIO;

/**
 * The blades in the hand and at the hip ({@link MoveScene}), their meshes, their light and their clips the game's own: {@code BladeShots SCENE …},
 * SCENE one of rack:KEY,KEY…[:ACROSS] (blades side by side in the air, bared, turning; with ACROSS in as many columns, still), clip:NAME:KEY:VIEW (one plays a clip, ticks in tenths with a T
 * after the clip's name), string:GROUND|MOVING|AIR|FLURRY|IAI|REST:KEY:VIEW (the cuts of a string one out of the other as they are pressed, the
 * right click, or a blade drawn, left to rest and sheathed), VIEW three, side, front, back or near).
 */
public class BladeShots extends MoveScene {
    public static void main(String[] args) throws Exception {
        run(args, BladeShots::new);
    }

    private static final Map<String, KatanaMesh> MESHES = new ConcurrentHashMap<>();
    private static final Map<String, BufferedImage> SKINS = new ConcurrentHashMap<>();

    static KatanaMesh mesh(String name) {
        return MESHES.computeIfAbsent(name, key -> {
            try {
                return KatanaMesh.read("/assets/hexhaki/katana/" + key + ".hkm", key);
            } catch (java.io.IOException missing) {
                throw new IllegalStateException(missing);
            }
        });
    }

    static BufferedImage skin(Katana katana) {
        return SKINS.computeIfAbsent(katana.key(), key -> {
            try (InputStream in = BladeShots.class.getResourceAsStream("/assets/hexhaki/textures/katana/" + key + ".png")) {
                BufferedImage read = ImageIO.read(in);
                BufferedImage argb = new BufferedImage(read.getWidth(), read.getHeight(), BufferedImage.TYPE_INT_ARGB);
                argb.getGraphics().drawImage(read, 0, 0, null);
                return argb;
            } catch (java.io.IOException missing) {
                throw new IllegalStateException(missing);
            }
        });
    }

    /** Where the fist's centre grips the handle (client/sword/KatanaRenderer.GRIP), and a model pixel in blocks. */
    static final double GRIP = -2.4 - (System.getenv("SLIDE") == null ? 0.0 : Double.parseDouble(System.getenv("SLIDE")));

    static double px(Katana katana) {
        return katana.size() / 16.0;
    }

    private void look(double ex, double ey, double ez, double ax, double ay, double az, double wide) {
        this.eye = new double[] {ex, ey, ez};
        this.at = new double[] {ax, ay, az};
        this.wide = wide;
    }

    /** The drawn blade's frame in {@code b}'s right hand, as client/sword/SwordLayer.hand has it; model pixels. */
    static People.Frame hand(People.Body b, Katana katana) {
        double px = px(katana);
        float[] item = b.pose == null ? new float[8] : b.pose[6];
        return b.parts[2].copy().move(0, 4 / 16.0, 0).turnDeg(0, b.bent[0]).move(0, -4 / 16.0, 0).move(-0.5 / 16, 8.5 / 16, 0).turnDeg(2, item[5]).turnDeg(1, item[4])
            .turnDeg(0, item[3]).turnDeg(2, -90).turnDeg(0, -90).move(0, -(GRIP - item[1]) * px, 0).size(px, px, px);
    }

    /** The saya's frame at {@code b}'s hip (SwordLayer.saya). */
    static People.Frame saya(People.Body b, Katana katana) {
        double px = px(katana);
        float[] item = b.pose == null ? new float[8] : b.pose[7];
        return b.parts[1].copy().move((3.4 + item[0]) / 16, (10.0 + item[1]) / 16, (-4.2 + item[2]) / 16).turnDeg(2, item[5]).turnDeg(1, item[4]).turnDeg(0, item[3])
            .turnDeg(2, 95.6825).turnDeg(1, 22.4011).turnDeg(0, 114.953).size(px, px, px);
    }

    /** The blade drawn {@code out} model px out of its saya. */
    static People.Frame slid(People.Frame saya, Katana katana, double out) {
        float[] r = SayaSlide.at(katana, (float) out);
        return saya.copy().move(r[1], r[2], 0).turnDeg(2, r[0]);
    }

    /** With Ryou up: what crackles on the blade in the hand (client/sword/HakiDraw.held), in the environment's HAKI, a colour (hex). */
    static final String HAKI = System.getenv("HAKI");
    static final double HAKI_STRENGTH = System.getenv("HAKI_STRENGTH") == null ? 0.345 : Double.parseDouble(System.getenv("HAKI_STRENGTH"));

    private void crackle(People.Frame f, Katana katana, double time) {
        double px = px(katana);
        double[] at = f.at(0, 0, 0);
        double[][] by = {People.sub(f.at(1, 0, 0), at), People.sub(f.at(0, 1, 0), at), People.sub(f.at(0, 0, 1), at)};
        double[] off = People.sub(this.eye, at);
        double[] eye = new double[3];
        for (int i = 0; i < 3; i++) {
            eye[i] = People.dot(off, by[i]) / People.dot(by[i], by[i]) * px;
        }
        long window = (long) Math.floor(time / com.hexhaki.piece.haki.DrawCrackle.WINDOW);
        for (long w = Math.max(0, window - 2); w <= window; w++) {
            for (com.hexhaki.piece.haki.Bolt straight : com.hexhaki.piece.haki.DrawCrackle.held(77L, w, 0.0, 20.5 * px, HAKI_STRENGTH, Integer.parseInt(HAKI, 16))) {
                com.hexhaki.piece.haki.Bolt bolt = com.hexhaki.piece.haki.DrawCrackle.laid(straight, katana.bow() * px);
                double age = time - w * com.hexhaki.piece.haki.DrawCrackle.WINDOW - bolt.delay;
                if (age < 0.0 || age > bolt.duration) {
                    continue;
                }
                com.hexhaki.piece.haki.BoltMesh.build(bolt, com.hexhaki.piece.haki.BoltMesh.Frame.at(-eye[0], -eye[1], -eye[2]), age, 2.0 * Math.tan(Math.toRadians(35.0)) / 1080.0, 1.0,
                    (glow, xyz, argb) -> {
                        double[] out = new double[12];
                        for (int k = 0; k < 12; k += 3) {
                            double[] p = f.at((xyz[k] + eye[0]) / px, (xyz[k + 1] + eye[1]) / px, (xyz[k + 2] + eye[2]) / px);
                            for (int j = 0; j < 3; j++) {
                                out[k + j] = p[j] - this.eye[j];
                            }
                        }
                        this.sink.quad(out, glow ? ReleaseShots.light(argb) : argb);
                    });
            }
        }
    }

    /** A blade or its saya; {@code shine} above 0: bared, its light and its glint with it, as client/sword/KatanaRenderer draws them. */
    void blade(People.Canvas to, People.Frame f, Katana katana, boolean saya, double shine, double coat, double time) {
        KatanaMesh mesh = mesh(katana.key() + (saya ? "_sheath" : ""));
        BufferedImage skin = skin(katana);
        float[] p = mesh.positions();
        float[] t = mesh.uvs();
        float[] n = mesh.normals();
        int[] q = mesh.corners();
        int[] steel = steel(mesh);
        for (int i = 0; i < q.length; i += 4) {
            double[][] at = new double[4][];
            double[][] uv = new double[4][];
            boolean of = !saya && i / 4 >= steel[0] && i / 4 < steel[0] + steel[1];
            double black = 0.0;
            for (int k = 0; k < 4; k++) {
                int v = q[i + k];
                at[k] = f.at(p[v * 3], p[v * 3 + 1], p[v * 3 + 2]);
                uv[k] = new double[] {t[v * 2], t[v * 2 + 1]};
                if (of && coat > 0.0) {
                    black += 0.25 * BladeCoat.at((p[v * 3 + 1] - katana.heel()) / (katana.tip() - katana.heel()), v, (float) coat);
                }
            }
            int tint = black <= 0.0 ? 0xFFFFFF : com.hexhaki.piece.dragon.FireMesh.mix(0xFFFFFF, 0x3E2258, black);
            to.quad(at, uv, skin, tint, true);
        }
        if (saya || shine <= 0.0) {
            return;
        }
        if (HAKI != null) {
            this.crackle(f, katana, time);
        }
        int gleam = BladeGlint.gleaming(katana, time);
        double[] zero = f.at(0, 0, 0);
        for (int i = steel[0] * 4; i < (steel[0] + steel[1]) * 4; i += 4) {
            double[] white = new double[12];
            int[] of = new int[4];
            double[] over = new double[12];
            int[] tint = new int[4];
            for (int k = 0; k < 4; k++) {
                int v = q[i + k] * 3;
                double[] at = f.at(p[v], p[v + 1], p[v + 2]);
                double[] m = People.sub(f.at(n[v], n[v + 1], n[v + 2]), zero);
                double[] e = People.sub(at, this.eye);
                float light = BladeGlint.sky((float) People.dot(m, to.right), (float) People.dot(m, to.up), (float) -People.dot(m, to.ahead), (float) People.dot(e, to.right),
                    (float) People.dot(e, to.up), (float) -People.dot(e, to.ahead));
                double[] up = f.at(p[v] + n[v] * 0.06, p[v + 1] + n[v + 1] * 0.06, p[v + 2] + n[v + 2] * 0.06);
                for (int a = 0; a < 3; a++) {
                    white[k * 3 + a] = e[a] * 0.9985;
                    over[k * 3 + a] = (up[a] - this.eye[a]) * 0.998;
                }
                of[k] = (int) (255 * Math.min(0.85, light * shine * (1.0 - 0.75 * coat))) << 24 | 0xFFFFF7;
                tint[k] = (int) (255 * BladeGlint.gleam(katana, p[v + 1], time)) << 24 | gleam;
            }
            this.sink.quad(white, of);
            if (BladeGlint.of(katana)) {
                this.sink.quad(over, tint);
            }
        }
        if (BladeGlint.of(katana)) {
            BladeGlint.stars(katana, time, (a, b, c, d, rgb, ta, tb, tc, td) -> {
                double[] xyz = new double[12];
                int[] argb = new int[4];
                double[][] in = {a, b, c, d};
                double[] by = {ta, tb, tc, td};
                for (int k = 0; k < 4; k++) {
                    double[] at = f.at(in[k][0], in[k][1], in[k][2]);
                    for (int j = 0; j < 3; j++) {
                        xyz[k * 3 + j] = at[j] - this.eye[j];
                    }
                    argb[k] = (int) (255 * by[k]) << 24 | rgb;
                }
                this.sink.quad(xyz, argb);
            });
        }
    }

    /** The first quad of the steel and how many there are. */
    private static int[] steel(KatanaMesh mesh) {
        for (int i = 0; i < mesh.groupNames.length; i++) {
            if (mesh.groupNames[i].startsWith("01_Blade")) {
                return new int[] {mesh.groupFirst[i], mesh.groupCount[i]};
            }
        }
        return new int[] {0, mesh.quadCount()};
    }

    String[] say = new String[0];
    Katana katana;

    @Override
    void set(String move, int t) {
        this.say = move.split(":");
        if (this.say[0].equals("rack")) {
            this.gone = true;
            this.dusk = 0.85;
            int rows = -Math.floorDiv(-this.say[1].split(",").length, this.across());
            boolean still = this.say.length > 2; // (a sheet: seen from far off, every blade from the same side)
            this.look(0.0, 3.0, still ? 7.6 * rows * 0.5 : 0.3 + 1.32 * rows, 0.0, 3.0, 0.0, still ? 12.0 : 34.0);
            return;
        }
        this.katana = Katana.byKey(this.say[2]);
        this.now = t;
        if (this.say[0].equals("string")) {
            this.string();
        } else {
            this.now = this.say[1].endsWith("T") ? t / 10.0 : t;
            String name = this.say[1].endsWith("T") ? this.say[1].substring(0, this.say[1].length() - 1) : this.say[1];
            this.beats.add(new Beat(name, of(name), 0.0));
        }
        this.clip = this.beats.get(0).clip;
        this.tick = this.now;
        switch (this.say[3]) {
            case "side" -> this.look(-3.7, 1.5, 0.4, 0.0, 1.0, 0.4, 44.0);
            case "front" -> this.look(0.6, 1.5, 4.2, 0.0, 1.0, 0.0, 44.0);
            case "wide" -> this.look(-2.9, 1.9, 4.3, -0.1, 1.15, 0.4, 50.0);
            case "play" -> this.look(0.0, 3.2, -4.2, 0.0, 1.2, 4.0, 70.0);
            case "back" -> this.look(-0.5, 1.9, -3.6, 0.0, 1.1, 1.0, 50.0);
            case "grip" -> this.look(-1.55, 1.25, 1.25, -0.42, 0.86, 0.36, 24.0);
            case "near" -> this.look(-1.5, 1.45, 1.7, -0.3, 1.1, 0.5, 44.0);
            default -> this.look(-2.6, 1.7, 3.1, 0.0, 1.0, 0.3, 44.0);
        }
    }

    /** One clip of what is played: its name, its number (sword/SwordAnims), since when. */
    record Beat(String clip, int anim, double from) {
    }

    /** The pace walked at (the game's own measure, 0.86 a walk), or 0: standing. */
    private static final float WALK = Float.parseFloat(System.getProperty("walk", "0"));

    final java.util.List<Beat> beats = new java.util.ArrayList<>();
    double now;

    /** The number of clip {@code name}, or none. */
    private static int of(String name) {
        for (com.hexhaki.piece.sword.SwordMove move : com.hexhaki.piece.sword.SwordMove.values()) {
            if (name.equals(move.animation()) || name.equals(move.animation() + "_saber")) {
                return com.hexhaki.piece.sword.SwordAnims.of(move);
            }
        }
        for (int anim : new int[] {1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, com.hexhaki.piece.sword.SwordAnims.FLURRY, com.hexhaki.piece.sword.SwordAnims.FLURRY_END}) {
            String is = com.hexhaki.piece.sword.SwordAnims.name(anim);
            if (name.equals(is) || name.equals(is + "_saber")) {
                return anim;
            }
        }
        return com.hexhaki.piece.sword.SwordAnims.NONE;
    }

    private double add(int anim, double from) {
        this.beats.add(new Beat(com.hexhaki.piece.sword.SwordAnims.name(anim, this.katana), anim, from));
        return from;
    }

    /** The clips of a string, each since the tick the server would begin it. */
    private void string() {
        String of = this.say[1];
        int guard = com.hexhaki.piece.sword.SwordAnims.GUARD;
        double t = 0.0;
        switch (of) {
            case "FLURRY" -> {
                this.add(guard, -40.0);
                t = this.add(com.hexhaki.piece.sword.SwordAnims.FLURRY, 6.0) + 28.0;
                t = this.add(com.hexhaki.piece.sword.SwordAnims.FLURRY_END, t) + 13.0;
            }
            case "CLASH", "RELEASE" -> {
                this.add(guard, -40.0);
                int one = of.equals("CLASH") ? com.hexhaki.piece.sword.SwordAnims.CLASH : com.hexhaki.piece.sword.SwordAnims.RELEASE;
                t = this.add(one, 6.0) + com.hexhaki.piece.sword.SwordAnims.duration(one, this.katana);
            }
            case "IAI" -> {
                t = this.add(com.hexhaki.piece.sword.SwordAnims.IAI, 0.0) + 26.0;
                t = this.add(com.hexhaki.piece.sword.SwordAnims.QUICK_DRAW, t) + 13.0;
                this.add(com.hexhaki.piece.sword.SwordAnims.SHEATHE, t);
                return;
            }
            case "REST" -> {
                t = this.add(com.hexhaki.piece.sword.SwordAnims.DRAW, 0.0) + 28.0;
                this.beats.add(new Beat(com.hexhaki.piece.sword.SwordAnims.idle(this.katana), guard, t));
                this.add(com.hexhaki.piece.sword.SwordAnims.SHEATHE, t + 108.0);
                return;
            }
            default -> {
                this.add(guard, -40.0);
                t = 6.0;
                for (com.hexhaki.piece.sword.SwordMove move : com.hexhaki.piece.sword.SwordCombo.string(com.hexhaki.piece.sword.SwordMove.Branch.valueOf(of))) {
                    this.add(com.hexhaki.piece.sword.SwordAnims.of(move), t);
                    // (a mace's cuts take twice as long as a blade's, and the next one waits for them)
                    int pace = com.hexhaki.piece.sword.SwordAnims.pace(com.hexhaki.piece.sword.SwordAnims.name(com.hexhaki.piece.sword.SwordAnims.of(move), this.katana));
                    t += pace * (move == com.hexhaki.piece.sword.SwordMove.MAKKO || move == com.hexhaki.piece.sword.SwordMove.PLUNGE ? move.duration() : move.cancel());
                }
                Beat last = this.beats.get(this.beats.size() - 1);
                t = last.from + com.hexhaki.piece.sword.SwordAnims.duration(last.anim)
                    * com.hexhaki.piece.sword.SwordAnims.pace(com.hexhaki.piece.sword.SwordAnims.name(last.anim, this.katana));
            }
        }
        this.beats.add(new Beat(com.hexhaki.piece.sword.SwordAnims.idle(this.katana), guard, t));
    }

    /** The beat playing at {@link #now}. */
    int playing() {
        int at = 0;
        for (int i = 0; i < this.beats.size(); i++) {
            if (this.beats.get(i).from <= this.now) {
                at = i;
            }
        }
        return at;
    }

    double into(Beat beat) {
        double t = this.now - beat.from;
        return beat.anim == com.hexhaki.piece.sword.SwordAnims.NONE ? t : com.hexhaki.piece.sword.SwordAnims.frame(beat.anim, (float) t);
    }

    /** The pose as the game has it: the clip playing, the one before it fading out under it for two ticks (three into the guard). */
    @Override
    float[][] pose(String clip, double tick) throws java.io.IOException {
        int i = this.playing();
        Beat is = this.beats.get(i);
        float[][] pose = super.pose(is.clip, this.idles(is) ? (this.now - is.from) % 100.0 : this.into(is));
        double fade = is.anim == com.hexhaki.piece.sword.SwordAnims.GUARD ? 3.0 : 2.0;
        double u = (this.now - is.from) / fade;
        if (i > 0 && u < 1.0) {
            float[][] was = super.pose(this.beats.get(i - 1).clip, this.into(this.beats.get(i - 1)));
            double e = u < 0.5 ? 2.0 * u * u : 1.0 - Math.pow(-2.0 * u + 2.0, 2.0) / 2.0;
            for (int p = 0; p < pose.length; p++) {
                for (int c = 0; c < pose[p].length; c++) {
                    pose[p][c] = (float) (was[p][c] + (pose[p][c] - was[p][c]) * e);
                }
            }
        }
        if (WALK > 0.0F) {
            float share = com.hexhaki.piece.style.WalkLegs.yields(is.clip) ? com.hexhaki.piece.style.WalkLegs.share(WALK) : 0.0F;
            boolean set = pose[4][7] + pose[5][7] > 0.0F;
            for (int leg = 4; leg <= 5; leg++) {
                float swing = (float) Math.toDegrees(Math.cos(this.now * WALK * 0.6662 + (leg == 4 ? 0.0 : Math.PI)) * 1.4 * WALK);
                float mine = set ? share : 1.0F;
                for (int c = 0; c < 7; c++) {
                    pose[leg][c] = com.hexhaki.piece.style.WalkLegs.mix(pose[leg][c], c == 3 ? swing : 0.0F, mine);
                }
                pose[leg][7] = 1.0F;
            }
            pose[0][1] *= pose[0][1] < 0.0F ? 1.0F - share : 1.0F;
        }
        if (this.katana.category() != Katana.Category.MACE && this.katana.category() != Katana.Category.NAGINATA) {
            pose[1][4] += pose[0][4]; // the head keeps looking ahead (client/sword/SteadyHead)
        }
        return pose;
    }

    private boolean idles(Beat beat) {
        return beat.clip.startsWith("sword_idle");
    }

    /** How many blades of a rack hang side by side. */
    private int across() {
        return this.say.length > 2 ? Integer.parseInt(this.say[2]) : 2;
    }

    @Override
    int ground(String move, int t, int x, int z) {
        return move.startsWith("rack") ? -1 : super.ground(move, t, x, z);
    }

    @Override
    void effects(String move, int t, People.Canvas to) {
        if (this.say[0].equals("rack")) {
            String[] keys = this.say[1].split(",");
            int across = this.across();
            int rows = -Math.floorDiv(-keys.length, across);
            boolean still = this.say.length > 2;
            for (int i = 0; i < keys.length; i++) {
                Katana k = Katana.byKey(keys[i]);
                double px = px(k);
                People.Frame f = new People.Frame().move((i % across - (across - 1) * 0.5) * 2.5 - 0.66, 3.0 + ((rows - 1) * 0.5 - i / across) * 0.74, 0.0)
                    .turnDeg(1, still ? 0.0 : 14.0 * Math.sin(t * Math.PI / 74.0)).turnDeg(2, -90).turnDeg(1, still ? 168.0 : 180.0 + 10.0 * Math.sin(t * Math.PI / 37.0)).size(px, px, px);
                this.blade(to, f, k, false, 1.0, 0.0, t);
            }
            return;
        }
        if (this.katana.carry() == Katana.Carry.BACK) {
            this.blade(to, hand(this.user, this.katana), this.katana, false, 1.0, 0.0, t); // (no sheath: worn bare on the back)
            return;
        }
        this.blade(to, saya(this.user, this.katana), this.katana, true, 0.0, 0.0, t);
        Beat is = this.beats.get(this.playing());
        double into = this.into(is);
        float[] noto = com.hexhaki.piece.sword.BladePaths.notoOut(is.clip);
        boolean drawn = com.hexhaki.piece.sword.SwordAnims.drawn(is.anim, (float) into, this.katana);
        Double out = noto == null || !drawn && into < noto[0] ? null : along(noto, into);
        if (!drawn && out == null) {
            this.blade(to, saya(this.user, this.katana), this.katana, false, 0.0, 0.0, t);
        } else if (out != null && (drawn || out > 0.0)) {
            this.blade(to, slid(saya(this.user, this.katana), this.katana, out), this.katana, false, 1.0, 0.0, t);
        } else {
            this.blade(to, drawn ? hand(this.user, this.katana) : saya(this.user, this.katana), this.katana, false, drawn ? 1.0 : 0.0, 0.0, t);
        }
    }

    /** How far out of the saya the blade is at {@code t} (its beats: tick, model px), null when it is not on that line. */
    private static Double along(float[] noto, double t) {
        for (int i = 0; i + 3 < noto.length; i += 2) {
            if (t >= noto[i] && t <= noto[i + 2]) {
                double u = (t - noto[i]) / Math.max(1.0E-6, noto[i + 2] - noto[i]);
                return noto[i + 1] + (noto[i + 3] - noto[i + 1]) * u;
            }
        }
        return null;
    }
}
