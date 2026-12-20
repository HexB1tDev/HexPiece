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
import com.hexhaki.piece.dragon.FireMesh;
import com.hexhaki.piece.jiki.ForgeClock;
import com.hexhaki.piece.radiance.Prism;
import com.hexhaki.piece.jiki.ScrapArt;
import com.hexhaki.piece.style.HandMoves;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import javax.imageio.ImageIO;

/**
 * The Jiki Jiki no Mi's first person as client/jiki/JikiFx.arm draws it: the game's own right-arm chain (ItemInHandRenderer's
 * translations and turns, the arm part's pivot and idle sway), style/HandMoves' move for the clip on top (client/FirstPersonHand), and the
 * scrap arm laid on that frame (ScrapArt.hand), z-buffered and seen from the eye at 70 degrees tall. The game's own arm box is drawn
 * under it once the scrap arm is broken past the point where JikiFx stops hiding the real arm. A thin red line marks the beam as the
 * world draws it (from ScrapArt.muzzle along the look), so the cannon's mouth can be checked against it.
 * Usage: JikiHandPreview out.png [--scale s] [--slim] row ... where a row is kind:id:t0:t1[:broken0:broken1] (kind a ForgeClock
 * gesture or 0 idle), drawn in 6 moments from t0 to t1.
 */
public final class JikiHandPreview {
    static final int W = 400;
    static final int H = 225;
    static double scale = 0.85;
    static double cannon = 0.6;
    static boolean slim;
    static boolean game;
    static ScrapArt.V[] mouth;

    public static void main(String[] args) throws Exception {
        List<String> rows = new ArrayList<>();
        for (int i = 1; i < args.length; i++) {
            switch (args[i]) {
                case "--scale" -> scale = Double.parseDouble(args[++i]);
                case "--slim" -> slim = true;
                case "--cannon" -> cannon = Double.parseDouble(args[++i]);
                case "--game" -> game = true;
                default -> rows.add(args[i]);
            }
        }
        int cols = 6;
        BufferedImage img = new BufferedImage(cols * W, rows.size() * (H + 16), BufferedImage.TYPE_INT_RGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        for (int r = 0; r < rows.size(); r++) {
            String[] p = rows.get(r).split(":");
            int kind = Integer.parseInt(p[0]);
            int id = Integer.parseInt(p[1]);
            double t0 = Double.parseDouble(p[2]);
            double t1 = Double.parseDouble(p[3]);
            double b0 = p.length > 4 ? Double.parseDouble(p[4]) : 0;
            double b1 = p.length > 5 ? Double.parseDouble(p[5]) : b0;
            g.setColor(Color.WHITE);
            g.drawString(rows.get(r) + "  " + clip(kind, id), 4, r * (H + 16) + 12);
            for (int c = 0; c < cols; c++) {
                double f = c / (cols - 1.0);
                double t = t0 + (t1 - t0) * f;
                double broken = b0 + (b1 - b0) * f;
                BufferedImage cell = cell(kind, id, t, broken);
                g.drawImage(cell, c * W, r * (H + 16) + 16, null);
                g.setColor(Color.BLACK);
                g.drawString(String.format("t%.1f b%.2f", t, broken), c * W + 4, r * (H + 16) + 30);
            }
        }
        g.dispose();
        ImageIO.write(img, "png", new File(args[0]));
    }

    /** The clip the server plays with a gesture (server/JikiMoves.pose). */
    static String clip(int kind, int id) {
        String[] combo = {"ram", "swipe", "backhand", "crusher"};
        return switch (kind) {
            case ForgeClock.PUNCH -> "scrap_" + combo[id];
            case ForgeClock.OPEN -> "scrap_open";
            case ForgeClock.THROW -> "scrap_lob";
            case ForgeClock.LAUNCH -> "scrap_launch";
            case ForgeClock.FORM -> "scrap_form";
            case ForgeClock.FIRE, ForgeClock.RETURN -> "scrap_fire";
            case ForgeClock.BOOTS -> "scrap_boots";
            default -> null;
        };
    }

    // 4x4 matrices, row-major, acting on column vectors
    static double[] id() {
        return new double[] {1, 0, 0, 0, 0, 1, 0, 0, 0, 0, 1, 0, 0, 0, 0, 1};
    }

    static double[] mul(double[] a, double[] b) {
        double[] o = new double[16];
        for (int i = 0; i < 4; i++) {
            for (int j = 0; j < 4; j++) {
                double s = 0;
                for (int k = 0; k < 4; k++) {
                    s += a[i * 4 + k] * b[k * 4 + j];
                }
                o[i * 4 + j] = s;
            }
        }
        return o;
    }

    static double[] tr(double x, double y, double z) {
        double[] m = id();
        m[3] = x;
        m[7] = y;
        m[11] = z;
        return m;
    }

    static double[] rot(char axis, double degrees) {
        double a = Math.toRadians(degrees);
        double c = Math.cos(a);
        double s = Math.sin(a);
        double[] m = id();
        switch (axis) {
            case 'x' -> { m[5] = c; m[6] = -s; m[9] = s; m[10] = c; }
            case 'y' -> { m[0] = c; m[2] = s; m[8] = -s; m[10] = c; }
            default -> { m[0] = c; m[1] = -s; m[4] = s; m[5] = c; }
        }
        return m;
    }

    static ScrapArt.V at(double[] m, double x, double y, double z) {
        return new ScrapArt.V(m[0] * x + m[1] * y + m[2] * z + m[3], m[4] * x + m[5] * y + m[6] * z + m[7], m[8] * x + m[9] * y + m[10] * z + m[11]);
    }

    /** The pose matrix the game hands the arm event: the hand's move (FirstPersonHand.push), then renderPlayerArm's chain (no swing). */
    static double[] chain(String clip, double t) {
        double[] m = id();
        if (clip != null && HandMoves.moves(clip)) {
            double[] mv = new double[6];
            HandMoves.at(clip, t, mv);
            double[] p = HandMoves.PIVOT;
            m = mul(m, tr(p[0] + mv[0], p[1] + mv[1], p[2] + mv[2]));
            m = mul(m, rot('y', mv[4]));
            m = mul(m, rot('x', mv[3]));
            m = mul(m, rot('z', mv[5]));
            m = mul(m, tr(-p[0], -p[1], -p[2]));
        }
        m = mul(m, tr(0.64, -0.6, -0.72));
        m = mul(m, rot('y', 45));
        m = mul(m, tr(-1, 3.6, 3.5));
        m = mul(m, rot('z', 120));
        m = mul(m, rot('x', 200));
        m = mul(m, rot('y', -135));
        m = mul(m, tr(5.6, 0, 0));
        return m;
    }

    record Tri(double[] v, int[] c) {
    }

    static BufferedImage cell(int kind, int id, double t, double broken) {
        String clip = clip(kind, id);
        double[] m = chain(clip, kind == ForgeClock.RETURN ? t + ForgeClock.CHANNEL : t);
        double px = -5 / 16.0;
        double py = (slim ? 2.5 : 2) / 16.0;
        double c = Math.cos(0.1);
        double s = Math.sin(0.1);
        double ox = -px;
        double oy = 0.125 - py;
        double[] o = {px + ox * c - oy * s, py + ox * s + oy * c, 0};
        ScrapArt.V base = at(m, o[0], o[1], o[2]);
        ScrapArt.V right = at(m, o[0] - c, o[1] - s, o[2]).add(base, -1);
        ScrapArt.V up = at(m, o[0] + s, o[1] - c, o[2]).add(base, -1);
        ScrapArt.V ahead = at(m, o[0], o[1], o[2] - 1).add(base, -1);
        List<Tri> tris = new ArrayList<>();
        FireMesh.Sink sink = (xyz, argb) -> {
            tris.add(new Tri(new double[] {xyz[0], xyz[1], xyz[2], xyz[3], xyz[4], xyz[5], xyz[6], xyz[7], xyz[8]},
                new int[] {argb[0], argb[1], argb[2]}));
            tris.add(new Tri(new double[] {xyz[0], xyz[1], xyz[2], xyz[6], xyz[7], xyz[8], xyz[9], xyz[10], xyz[11]},
                new int[] {argb[0], argb[2], argb[3]}));
        };
        if (broken >= 0.35 || game) {
            gameArm(sink, m, px, py, c, s);
        }
        ScrapArt art = new ScrapArt(sink, 0.8);
        Prism.begin(JikiShots.cards(sink), 0.54);
        try {
            art.hand(base, right, up, ahead, slim, kind, id, t, 1, ScrapArt.handScale(kind, t, scale, cannon), broken);
        } finally {
            Prism.end();
        }
        if (kind == ForgeClock.FORM || kind == ForgeClock.FIRE) {
            ScrapArt.V[] mo = art.handMouth(base, right, up, ahead, slim, kind, t, ScrapArt.handScale(kind, t, scale, cannon));
            double[] sp = screen(mo[0]);
            System.out.printf("%s t%.1f mouth %.3f %.3f %.3f screen %.0f %.0f axis %.3f %.3f %.3f (%.1f deg off the look) ratio %.3f%n", clip, t,
                mo[0].x(), mo[0].y(), mo[0].z(), sp[0], sp[1], mo[1].x(), mo[1].y(), mo[1].z(), Math.toDegrees(Math.acos(-mo[1].z())),
                mo[0].y() / mo[0].x());
            mouth = mo;
        } else {
            mouth = null;
        }
        BufferedImage img = new BufferedImage(W, H, BufferedImage.TYPE_INT_RGB);
        float[] depth = new float[W * H];
        Arrays.fill(depth, Float.MAX_VALUE);
        for (int y = 0; y < H; y++) {
            int sky = y < H / 2 ? 0x9CC3E6 : 0x7A9A5A;
            for (int x = 0; x < W; x++) {
                img.setRGB(x, y, sky);
            }
        }
        List<Tri> glass = new ArrayList<>();
        for (Tri tri : tris) {
            if (((tri.c[0] >>> 24) & 255) >= 250 && ((tri.c[1] >>> 24) & 255) >= 250 && ((tri.c[2] >>> 24) & 255) >= 250) {
                raster(img, depth, tri, true);
            } else {
                glass.add(tri);
            }
        }
        glass.sort((a, b) -> Double.compare(a.v[2] + a.v[5] + a.v[8], b.v[2] + b.v[5] + b.v[8]));
        for (Tri tri : glass) {
            raster(img, depth, tri, false);
        }
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        // the beam as the world draws it, from the third person's muzzle along the look
        if (kind == ForgeClock.FORM || kind == ForgeClock.FIRE) {
            ScrapArt.V feet = new ScrapArt.V(0, -1.62, 0);
            ScrapArt.V dir = new ScrapArt.V(0, 0, -1);
            ScrapArt.V mz = ScrapArt.muzzle(feet, dir, slim, ForgeClock.FIRE, kind == ForgeClock.FIRE ? t : 0);
            ScrapArt.V far = mz.add(dir, 60);
            double[] a = screen(mz);
            double[] b = screen(far);
            g.setColor(new Color(255, 40, 40, 200));
            g.setStroke(new BasicStroke(1.5f));
            g.drawLine((int) a[0], (int) a[1], (int) b[0], (int) b[1]);
            g.fillOval((int) a[0] - 3, (int) a[1] - 3, 6, 6);
            if (mouth != null) {
                // the barrel's own line from the first-person mouth, in yellow
                double[] m0 = screen(mouth[0]);
                double[] m1 = screen(mouth[0].add(mouth[1], 40));
                g.setColor(new Color(255, 230, 0, 220));
                g.drawLine((int) m0[0], (int) m0[1], (int) m1[0], (int) m1[1]);
                g.fillOval((int) m0[0] - 3, (int) m0[1] - 3, 6, 6);
            }
        }
        g.setColor(Color.WHITE);
        g.drawLine(W / 2 - 6, H / 2, W / 2 + 6, H / 2);
        g.drawLine(W / 2, H / 2 - 6, W / 2, H / 2 + 6);
        g.dispose();
        return img;
    }

    /** The game's own right arm: the 4 by 12 by 4 box about the arm part's pivot, swayed 0.1 radian. */
    static void gameArm(FireMesh.Sink sink, double[] m, double px, double py, double c, double s) {
        double w = slim ? 3 : 4;
        double[][] corner = new double[8][];
        for (int k = 0; k < 8; k++) {
            double lx = ((k & 1) == 0 ? -3 : -3 + w) / 16;
            double ly = ((k & 2) == 0 ? -2 : 10) / 16.0;
            double lz = ((k & 4) == 0 ? -2 : 2) / 16.0;
            double x = px + lx * c - ly * s;
            double y = py + lx * s + ly * c;
            ScrapArt.V v = at(m, x, y, lz);
            corner[k] = new double[] {v.x(), v.y(), v.z()};
        }
        int[][] faces = {{0, 1, 3, 2}, {4, 5, 7, 6}, {0, 1, 5, 4}, {2, 3, 7, 6}, {0, 2, 6, 4}, {1, 3, 7, 5}};
        int[] shade = {0xFFC8A080, 0xFFB08867, 0xFFD6AD8C, 0xFF9A7458, 0xFFC09878, 0xFFB89070};
        for (int i = 0; i < 6; i++) {
            double[] xyz = new double[12];
            for (int k = 0; k < 4; k++) {
                System.arraycopy(corner[faces[i][k]], 0, xyz, k * 3, 3);
            }
            int col = shade[i];
            sink.quad(xyz, new int[] {col, col, col, col});
        }
    }

    static double[] screen(ScrapArt.V v) {
        double focal = (H / 2.0) / Math.tan(Math.toRadians(35));
        return new double[] {W / 2.0 + v.x() / -v.z() * focal, H / 2.0 - v.y() / -v.z() * focal, -v.z()};
    }

    static void raster(BufferedImage img, float[] depth, Tri tri, boolean solid) {
        double focal = (H / 2.0) / Math.tan(Math.toRadians(35));
        double[] sx = new double[3];
        double[] sy = new double[3];
        double[] sz = new double[3];
        for (int k = 0; k < 3; k++) {
            double z = -tri.v[k * 3 + 2];
            if (z < 0.05) {
                return;
            }
            sx[k] = W / 2.0 + tri.v[k * 3] / z * focal;
            sy[k] = H / 2.0 - tri.v[k * 3 + 1] / z * focal;
            sz[k] = z;
        }
        double area = (sx[1] - sx[0]) * (sy[2] - sy[0]) - (sx[2] - sx[0]) * (sy[1] - sy[0]);
        if (Math.abs(area) < 1e-9) {
            return;
        }
        int x0 = Math.max(0, (int) Math.floor(Math.min(sx[0], Math.min(sx[1], sx[2]))));
        int x1 = Math.min(W - 1, (int) Math.ceil(Math.max(sx[0], Math.max(sx[1], sx[2]))));
        int y0 = Math.max(0, (int) Math.floor(Math.min(sy[0], Math.min(sy[1], sy[2]))));
        int y1 = Math.min(H - 1, (int) Math.ceil(Math.max(sy[0], Math.max(sy[1], sy[2]))));
        for (int y = y0; y <= y1; y++) {
            for (int x = x0; x <= x1; x++) {
                double qx = x + 0.5;
                double qy = y + 0.5;
                double w0 = ((sx[1] - qx) * (sy[2] - qy) - (sx[2] - qx) * (sy[1] - qy)) / area;
                double w1 = ((sx[2] - qx) * (sy[0] - qy) - (sx[0] - qx) * (sy[2] - qy)) / area;
                double w2 = 1 - w0 - w1;
                if (w0 < 0 || w1 < 0 || w2 < 0) {
                    continue;
                }
                double z = w0 * sz[0] + w1 * sz[1] + w2 * sz[2];
                int i = y * W + x;
                if (z >= depth[i]) {
                    continue;
                }
                double a = 0;
                double r = 0;
                double gr = 0;
                double b = 0;
                double[] ws = {w0, w1, w2};
                for (int k = 0; k < 3; k++) {
                    int col = tri.c[k];
                    a += ws[k] * ((col >>> 24) & 255) / 255.0;
                    r += ws[k] * ((col >> 16) & 255);
                    gr += ws[k] * ((col >> 8) & 255);
                    b += ws[k] * (col & 255);
                }
                if (solid) {
                    depth[i] = (float) z;
                    img.setRGB(x, y, ((int) r << 16) | ((int) gr << 8) | (int) b);
                } else {
                    int under = img.getRGB(x, y);
                    int nr = (int) (((under >> 16) & 255) * (1 - a) + r * a);
                    int ng = (int) (((under >> 8) & 255) * (1 - a) + gr * a);
                    int nb = (int) ((under & 255) * (1 - a) + b * a);
                    img.setRGB(x, y, (Math.min(255, nr) << 16) | (Math.min(255, ng) << 8) | Math.min(255, nb));
                }
            }
        }
    }
}
