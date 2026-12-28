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
 * SCENE one of rack:KEY,KEY…[:ACROSS] (blades side by side in the air, bared, turning; with ACROSS in as many columns, still), clip:NAME:KEY:VIEW (one plays a clip, VIEW three, side, front, back or near).
 */
public final class BladeShots extends MoveScene {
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
    static final double GRIP = -2.4;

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

    private String[] say = new String[0];
    private Katana katana;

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
        this.clip = this.say[1];
        this.tick = t;
        this.katana = Katana.byKey(this.say[2]);
        switch (this.say[3]) {
            case "side" -> this.look(-3.7, 1.5, 0.4, 0.0, 1.0, 0.4, 44.0);
            case "front" -> this.look(0.6, 1.5, 4.2, 0.0, 1.0, 0.0, 44.0);
            case "back" -> this.look(-0.5, 1.9, -3.6, 0.0, 1.1, 1.0, 50.0);
            case "near" -> this.look(-1.5, 1.45, 1.7, -0.3, 1.1, 0.5, 44.0);
            default -> this.look(-2.6, 1.7, 3.1, 0.0, 1.0, 0.3, 44.0);
        }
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
        this.blade(to, saya(this.user, this.katana), this.katana, true, 0.0, 0.0, t);
        this.blade(to, hand(this.user, this.katana), this.katana, false, 1.0, 0.0, t);
    }
}
