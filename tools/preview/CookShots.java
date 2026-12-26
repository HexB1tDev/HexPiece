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
import com.hexhaki.piece.client.npc.StylePoser;
import com.hexhaki.piece.kuku.KukuArt;
import com.hexhaki.piece.server.KukuKit;
import com.hexhaki.piece.style.StyleRig;
import com.hexhaki.piece.style.StyleShow;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;

/**
 * The Kuku Kuku no Mi's moves whole ({@link MoveScene}): {@code CookShots MOVE …}, MOVE one of convert, sweep, meal, feast, own (the feast through
 * the cook's own eyes), dome (it alone, close by).
 */
public final class CookShots extends MoveScene {
    public static void main(String[] args) throws Exception {
        run(args, CookShots::new);
    }

    private static final String[] DISHES = {"sl_cooked_wolf_haunch", "sl_cooked_ram_chop", "sl_cooked_grizzly_shank", "sl_cooked_mountain_honeycomb", "sl_cooked_bison_ribs", "sl_cooked_polar_belly"};

    private void look(double ex, double ey, double ez, double ax, double ay, double az, double wide) {
        this.eye = new double[] {ex, ey, ez};
        this.at = new double[] {ax, ay, az};
        this.wide = wide;
    }

    @Override
    void set(String move, int t) {
        this.clip = "kuku_" + (move.equals("own") || move.equals("dome") ? "feast" : move);
        this.tick = t;
        switch (move) {
            case "convert" -> this.look(-2.6, 2.3, 3.6, 0.0, 1.6, 0.2, 52.0);
            case "sweep" -> {
                this.look(-5.4, 3.0, -2.6, 0.2, 1.2, 2.4, 58.0);
                People.Body b = this.somebody(-0.6, 3.4, "marine_1", 180.0);
                thrown(b, -0.1, 1.0, t - 6, 0.45, 0.15);
            }
            case "meal" -> this.look(-1.9, 1.9, 2.7, 0.0, 1.45, 0.1, 46.0);
            case "own" -> {
                this.gone = true;
                this.look(0.0, 1.62, 0.0, 0.0, 1.3, 3.0, 70.0);
            }
            case "dome" -> {
                this.gone = true;
                this.look(-2.4, 2.1, 0.0, 0.0, 0.7, 2.8, 52.0);
            }
            default -> {
                this.look(-6.4, 3.4, -1.6, 0.0, 1.4, 2.6, 58.0);
                People.Body b = this.somebody(0.9, 3.2, "marine_1", 200.0);
                thrown(b, 0.9, 0.4, t - KukuArt.FALL, 0.35, 0.2);
                People.Body c = this.somebody(-1.4, 5.4, "marine_2", 170.0);
                thrown(c, -0.5, 0.85, t - KukuArt.FALL - KukuArt.SHUT, 0.7, 0.4);
            }
        }
    }

    private double[] hand(boolean right) {
        float[][] pose = StylePoser.sample(this.clip, (float) this.tick);
        double[] out = new double[3];
        new StyleShow.Place(0.0, 0.0, 0.0, 0.0).put(StyleRig.limb(pose, right ? StyleRig.RIGHT_ARM : StyleRig.LEFT_ARM, 0.0, 1.12, 0.0), out);
        return out;
    }

    /** A dish at ({@code x}, ...), {@code size} across, facing the eye. */
    private void dish(People.Canvas to, int k, double x, double y, double z, double size) {
        BufferedImage picture = People.IMAGES.computeIfAbsent("dish/" + k, n -> {
            try (var in = CookShots.class.getResourceAsStream("/assets/hexhaki/textures/item/sea_living/" + DISHES[k % DISHES.length] + ".png")) {
                BufferedImage read = ImageIO.read(in);
                BufferedImage argb = new BufferedImage(read.getWidth(), read.getHeight(), BufferedImage.TYPE_INT_ARGB);
                argb.getGraphics().drawImage(read, 0, 0, null);
                return argb;
            } catch (Exception missing) {
                throw new IllegalStateException(DISHES[k % DISHES.length], missing);
            }
        });
        double h = size * 0.5;
        double[][] p = new double[4][3];
        for (int c = 0; c < 4; c++) {
            double r = c == 0 || c == 3 ? -h : h;
            double u = c < 2 ? h : -h;
            for (int a = 0; a < 3; a++) {
                p[c][a] = new double[] {x, y, z}[a] + to.right[a] * r + to.up[a] * u;
            }
        }
        to.quad(p, new double[][] {{0, 0}, {1, 0}, {1, 1}, {0, 1}}, picture, 0xFFFFFF, false);
    }

    @Override
    void effects(String move, int t, People.Canvas to) {
        double ex = -this.eye[0];
        double ey = -this.eye[1];
        double ez = -this.eye[2];
        switch (move) {
            case "convert" -> {
                double[] h = this.hand(true);
                KukuArt.flambe(this.sink, ex + h[0], ey + h[1] + 0.1, ez + h[2], 0.46, t - (KukuKit.TOSS - 3), this.seed);
                double age = t - KukuKit.TOSS;
                if (age >= 0) {
                    KukuArt.pop(this.sink, ex, ey + 1.5, ez + 0.6, 0.7, age, this.seed);
                    double[] at = new double[4];
                    for (int k = 0; k < 4; k++) {
                        KukuArt.dish(new double[] {0.0, 1.2, 0.6}, new double[] {0.0, 1.0, 0.0}, -1.0, 0.0, k, 4, age, at);
                        if (at[3] > 0.02 && age < KukuArt.HOME) {
                            this.dish(to, k, at[0], at[1], at[2], 0.55 * at[3]);
                        }
                    }
                }
            }
            case "sweep" -> KukuArt.sweep(this.sink, ex, ey + 1.27, ez, 0.0, 0.0, 1.0, KukuKit.FLARE_REACH, 7, t - KukuKit.FLARE_FROM, this.seed);
            case "meal" -> {
                double[] h = this.hand(false);
                double left = KukuArt.left(t, KukuKit.BITES);
                if (left > 0.03) {
                    this.dish(to, 1, h[0], h[1], h[2], 0.58 * left);
                }
                KukuArt.pop(this.sink, ex + h[0], ey + h[1], ez + h[2], 0.5, t - 1.0, this.seed);
                for (int k = 0; k < KukuKit.BITES.length; k++) {
                    KukuArt.crumbs(this.sink, ex + h[0], ey + h[1] + 0.05, ez + h[2], 0.0, 1.0, t - KukuKit.BITES[k], 0xD9A05A, this.seed + 11 * k);
                }
            }
            default -> {
                KukuArt.serve(this.sink, ex, ey, ez + KukuKit.FEAST_AHEAD, 0.0, 1.0, t, this.seed);
                double since = t - KukuArt.FALL - KukuArt.SHUT;
                if (since >= 0) {
                    for (int k = 0; k < 6; k++) {
                        double a = Math.PI * 2.0 * k / 6;
                        double y = 0.45;
                        double v = 0.33;
                        double d = 0.45;
                        for (int i = 0; i < since; i++) {
                            y = Math.max(0.25, y + v);
                            d += y > 0.25 ? 0.055 : 0.005;
                            v = (v - 0.04) * 0.98;
                        }
                        this.dish(to, k, Math.cos(a) * d, y, KukuKit.FEAST_AHEAD + Math.sin(a) * d, 0.45);
                    }
                }
            }
        }
    }
}
