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
import com.hexhaki.piece.ruin.*;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.Arrays;
import java.util.stream.IntStream;
import javax.imageio.ImageIO;

/**
 * The album's pictures of the old world's finds (ui/FindsView): each one on an island of its own in the sea, drawn block by block (Vox), and
 * the same view as a dark shape in the mist for whoever has not found it yet. Album OUT KEY...: OUT/key.png and OUT/key_dark.png.
 */
public class Album {
    static final int W = 288, H = 216, FINE = 2;

    public static void main(String[] a) throws Exception {
        String[] keys = a.length > 1 ? Arrays.copyOfRange(a, 1, a.length) : Arrays.stream(Find.values()).map(Find::key).toArray(String[]::new);
        for (String key : keys) {
            Find f = Find.of(key);
            long seed = Long.getLong("seed", 11);
            Carving c = Carving.of(f.make(seed), Find.DEEP).plain();
            int margin = Integer.getInteger("margin", f.great() ? 26 : 16);
            Vox v = Vox.scene(c, margin, 5, false);
            Vox only = only(c, v);
            double yaw = Double.parseDouble(System.getProperty("yaw", String.valueOf(yaw(f)))), pitch = Double.parseDouble(System.getProperty("pitch", String.valueOf(pitch(f))));
            double[] at = {c.x0 + c.nx / 2.0, (c.y0 + c.ny) * 0.45, c.z0 + c.nz / 2.0};
            double dist = Math.max(c.y0 + c.ny, Math.max(c.nx, c.nz)) * 1.6 + 8;
            for (int k = 0; k < 4; k++) { // the camera brought to where the find fills its frame
                int w = 96, h = 72, x0 = w, x1 = 0, y0 = h, y1 = 0;
                boolean[] in = mask(only, w, h, yaw, pitch, dist, at);
                for (int j = 0; j < h; j++) for (int i = 0; i < w; i++) if (in[i + j * w]) { x0 = Math.min(x0, i); x1 = Math.max(x1, i); y0 = Math.min(y0, j); y1 = Math.max(y1, j); }
                double unit = 2 * dist * Math.tan(Math.toRadians(25)) / h, mx = ((x0 + x1 + 1) / 2.0 - w / 2.0) * unit, my = (h * 0.49 - (y0 + y1 + 1) / 2.0) * unit;
                double r = Math.toRadians(yaw);
                at[0] += Math.cos(r) * mx; at[2] -= Math.sin(r) * mx; at[1] += my;
                dist *= Math.max((x1 - x0 + 1) / (w * 0.80), (y1 - y0 + 1) / (h * 0.78));
                dist = Math.max(dist, 17);
            }
            int w = W * FINE, h = H * FINE;
            BufferedImage whole = v.draw(w, h, yaw, pitch, dist, at, 50);
            sea(v, whole, yaw, pitch, dist, at);
            ImageIO.write(small(whole, W, H), "png", new File(a[0], key + ".png"));
            boolean[] in = mask(only, w, h, yaw, pitch, dist, at);
            BufferedImage dark = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
            for (int j = 0; j < h; j++) for (int i = 0; i < w; i++) {
                double t = j / (double) h, mist = Math.max(0, (t - 0.55) / 0.45);
                double[] sky = {24 + 26 * t, 44 + 40 * t, 66 + 44 * t}, ink = {9 + 24 * mist, 17 + 38 * mist, 28 + 48 * mist};
                double[] q = in[i + j * w] ? ink : sky;
                dark.setRGB(i, j, (int) q[0] << 16 | (int) q[1] << 8 | (int) q[2]);
            }
            ImageIO.write(small(dark, W / 2, H / 2), "png", new File(a[0], key + "_dark.png"));
            System.out.println(key);
        }
    }

    /** Which side it is drawn from (degrees about it): most from their right, those that read better otherwise their own way. */
    static double yaw(Find f) {
        return switch (f) {
            case WRECK, SERPENT, BONES -> 38;
            case GATE, WORDS, AVENUE, CIRCLE -> 16;
            case PHOENIX, FALLEN_SUN, WATCHERS -> 12;
            default -> 26;
        };
    }

    /** How far from above (degrees): what lies flat from higher up. */
    static double pitch(Find f) {
        return switch (f) {
            case CAMP, GRAVES -> 24;
            case CIRCLE, FALLEN_SUN, OBELISK, CAVE, BONES -> 16;
            default -> 9;
        };
    }

    /** The find's own blocks above the ground, alone. */
    static Vox only(Carving c, Vox v) {
        Vox o = new Vox(v.ox, v.oy, v.oz, v.ox + v.bx - 1, v.oy + v.by - 1, v.oz + v.bz - 1);
        for (int x = c.x0; x < c.x0 + c.nx; x++) for (int z = c.z0; z < c.z0 + c.nz; z++) for (int y = 0; y < c.y0 + c.ny; y++) {
            String s = c.block(x, y, z);
            if (s != null && !s.isEmpty() && !s.startsWith("#") && !s.contains("vine")) o.set(x, y, z, s);
        }
        return o;
    }

    static double[][] camera(double yaw, double pitch) {
        double cy = Math.cos(Math.toRadians(yaw)), sy = Math.sin(Math.toRadians(yaw)), cp = Math.cos(Math.toRadians(pitch)), sp = Math.sin(Math.toRadians(pitch));
        return new double[][] {{-sy * cp, -sp, -cy * cp}, {cy, 0, -sy}, {-sy * sp, cp, -cy * sp}};
    }

    static double[] ray(double[][] m, double a, double b) {
        double[] d = new double[3];
        for (int i = 0; i < 3; i++) d[i] = m[0][i] + m[1][i] * a + m[2][i] * b;
        double l = Math.sqrt(d[0] * d[0] + d[1] * d[1] + d[2] * d[2]);
        for (int i = 0; i < 3; i++) d[i] /= l;
        return d;
    }

    static boolean[] mask(Vox v, int w, int h, double yaw, double pitch, double dist, double[] to) {
        double[][] m = camera(yaw, pitch);
        double[] e = new double[3];
        int[] o = {v.ox, v.oy, v.oz};
        for (int i = 0; i < 3; i++) e[i] = (to[i] - m[0][i] * dist - o[i]) * Vox.N;
        double k = Math.tan(Math.toRadians(25)) / (h / 2.0);
        boolean[] in = new boolean[w * h];
        IntStream.range(0, h).parallel().forEach(j -> {
            double[] hit = new double[5];
            for (int i = 0; i < w; i++) {
                double[] d = ray(m, (i - w / 2.0) * k, (h / 2.0 - j) * k);
                in[i + j * w] = v.cast(e[0], e[1], e[2], d[0], d[1], d[2], 1e7, hit);
            }
        });
        return in;
    }

    /** The sea round the ground it stands on, out to a pale line under the sky. */
    static void sea(Vox v, BufferedImage im, double yaw, double pitch, double dist, double[] to) {
        double[][] m = camera(yaw, pitch);
        double level = Double.parseDouble(System.getProperty("sea", "-1.7"));
        double[] e = new double[3];
        for (int i = 0; i < 3; i++) e[i] = to[i] - m[0][i] * dist;
        int w = im.getWidth(), h = im.getHeight();
        double k = Math.tan(Math.toRadians(25)) / (h / 2.0);
        IntStream.range(0, h).parallel().forEach(j -> {
            double[] hit = new double[5];
            for (int i = 0; i < w; i++) {
                double[] d = ray(m, (i - w / 2.0) * k, (h / 2.0 - j) * k);
                if (d[1] >= -1e-6) continue;
                double t = (level - e[1]) / d[1];
                if (t <= 0 || v.cast((e[0] - v.ox) * Vox.N, (e[1] - v.oy) * Vox.N, (e[2] - v.oz) * Vox.N, d[0], d[1], d[2], 1e7, hit) && hit[0] / Vox.N <= t) continue;
                double x = e[0] + d[0] * t, z = e[2] + d[2] * t, far = Math.min(1, t / (dist * 7));
                // shallow by the shore, a glint where a wave turns
                double out = Math.max(Math.max(v.ox - x, x - v.ox - v.bx), Math.max(v.oz - z, z - v.oz - v.bz)), shoal = Math.max(0, 1 - Math.max(0, out) / 9);
                double wave = Grain.at(3, (int) Math.floor(x / 3), 0, (int) Math.floor(z)) > 0.93 && far < 0.5 ? 1.16 : 1.0;
                double[] deep = {38, 96, 146}, near = {74, 158, 176}, sky = {176, 206, 234};
                int col = 0;
                for (int q = 0; q < 3; q++) {
                    double s = (deep[q] + (near[q] - deep[q]) * shoal) * wave;
                    col = col << 8 | (int) Math.max(0, Math.min(255, s + (sky[q] - s) * far * far * 0.9 + (sky[q] - s) * far * 0.1));
                }
                im.setRGB(i, j, col);
            }
        });
    }

    static BufferedImage small(BufferedImage im, int w, int h) {
        BufferedImage out = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = out.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        BufferedImage half = im;
        while (half.getWidth() > w * 2) {
            BufferedImage next = new BufferedImage(half.getWidth() / 2, half.getHeight() / 2, BufferedImage.TYPE_INT_RGB);
            Graphics2D n = next.createGraphics();
            n.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            n.drawImage(half, 0, 0, next.getWidth(), next.getHeight(), null);
            half = next;
        }
        g.drawImage(half, 0, 0, w, h, null);
        return out;
    }
}
