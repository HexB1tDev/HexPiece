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
import com.hexhaki.piece.haki.ObservationFlame;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

/**
 * The owner's Observation rework: the tiny flames (haki/ObservationFlame) drawn off-game to judge them: a row of the red (hostile) and
 * one of the green (not) through a second, close up, then both at their game size on a dark wall (as the owner's picture) and on a bright
 * one. Alpha blended as the game draws them.
 *
 * <p>java -cp build/preview:build/classes ObservationFlameShots out.png
 */
public final class ObservationFlameShots {
    static int[] px;
    static int w;
    static int h;

    public static void main(String[] args) throws Exception {
        int cell = 180;
        int cols = 6;
        w = cell * cols;
        h = cell * 2 + 260;
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
        px = new int[w * h];
        for (int i = 0; i < px.length; i++) {
            px[i] = 0x101216;
        }
        double[] right = {1, 0, 0};
        double[] up = {0, 1, 0};
        for (int r = 0; r < 2; r++) {
            for (int c = 0; c < cols; c++) {
                double t = c * 0.17;
                double cx = c * cell + cell / 2.0;
                double cy = r * cell + cell * 0.78;
                double scale = cell * 0.55; // pixels a block
                FireMesh.Sink sink = sinkAt(cx, cy, scale);
                ObservationFlame.flame(sink, 0, 0, 0, right, up, 1.0 * ObservationFlame.BASE / ObservationFlame.BASE, t, 7, r == 0, 1.0);
            }
        }
        // the game size: two flames 10 and 25 blocks off on a dark wall (the owner's picture), then on a bright one
        int top = cell * 2;
        fill(0, top, w / 2, h, 0x1A1C1F);
        fill(w / 2, top, w, h, 0x8DB4D8);
        double fov = Math.toRadians(70);
        double focal = 540.0 / Math.tan(fov / 2); // a 1080p screen at the game's 70 degrees
        for (int half = 0; half < 2; half++) {
            double[][] at = {{-2.2, 10, 0}, {0.4, 25, 1}, {2.6, 14, 0}};
            for (double[] a : at) {
                double d = a[1];
                double size = ObservationFlame.size(d);
                double scale = focal / d;
                double cx = half * w / 2.0 + w / 4.0 + a[0] * scale;
                double cy = top + (h - top) * 0.6;
                ObservationFlame.flame(sinkAt(cx, cy, scale), 0, 0, 0, right, up, size, 0.4 + a[0], (int) (d * 3), a[2] == 0, 1.0);
            }
        }
        img.setRGB(0, 0, w, h, px, 0, w);
        Graphics2D g = img.createGraphics();
        g.setColor(Color.WHITE);
        g.drawString("red (hostile) and green (not): 0 to 0.85 s, close up", 6, 14);
        g.drawString("at game size on a 1080p screen (10, 25, 14 blocks off): dark wall | bright", 6, top + 14);
        g.dispose();
        ImageIO.write(img, "png", new File(args[0]));
    }

    static void fill(int x0, int y0, int x1, int y1, int rgb) {
        for (int y = y0; y < y1; y++) {
            for (int x = x0; x < x1; x++) {
                px[y * w + x] = rgb;
            }
        }
    }

    /** Quads in blocks round (cx, cy) on the image, {@code scale} pixels a block, y up. */
    static FireMesh.Sink sinkAt(double cx, double cy, double scale) {
        return (xyz, argb) -> {
            double[][] p = new double[4][];
            for (int k = 0; k < 4; k++) {
                p[k] = new double[] {cx + xyz[k * 3] * scale, cy - xyz[k * 3 + 1] * scale};
            }
            tri(p[0], p[1], p[2], argb[0], argb[1], argb[2]);
            if (p[3][0] != p[2][0] || p[3][1] != p[2][1]) {
                tri(p[0], p[2], p[3], argb[0], argb[2], argb[3]);
            }
        };
    }

    static void tri(double[] a, double[] b, double[] c, int ca, int cb, int cc) {
        double area = (b[0] - a[0]) * (c[1] - a[1]) - (b[1] - a[1]) * (c[0] - a[0]);
        if (Math.abs(area) < 1e-9) {
            return;
        }
        int x0 = (int) Math.max(0, Math.floor(Math.min(a[0], Math.min(b[0], c[0]))));
        int x1 = (int) Math.min(w - 1, Math.ceil(Math.max(a[0], Math.max(b[0], c[0]))));
        int y0 = (int) Math.max(0, Math.floor(Math.min(a[1], Math.min(b[1], c[1]))));
        int y1 = (int) Math.min(h - 1, Math.ceil(Math.max(a[1], Math.max(b[1], c[1]))));
        for (int y = y0; y <= y1; y++) {
            for (int x = x0; x <= x1; x++) {
                double qx = x + 0.5;
                double qy = y + 0.5;
                double w0 = ((b[0] - qx) * (c[1] - qy) - (b[1] - qy) * (c[0] - qx)) / area;
                double w1 = ((c[0] - qx) * (a[1] - qy) - (c[1] - qy) * (a[0] - qx)) / area;
                double w2 = 1 - w0 - w1;
                if (w0 < 0 || w1 < 0 || w2 < 0) {
                    continue;
                }
                double al = (ch(ca, 24) * w0 + ch(cb, 24) * w1 + ch(cc, 24) * w2) / 255.0;
                int i = y * w + x;
                int d = px[i];
                int out = 0;
                for (int s = 0; s <= 16; s += 8) {
                    double src = ch(ca, s) * w0 + ch(cb, s) * w1 + ch(cc, s) * w2;
                    double dst = (d >> s) & 255;
                    out |= ((int) Math.round(src * al + dst * (1 - al)) & 255) << s;
                }
                px[i] = out;
            }
        }
    }

    static double ch(int c, int shift) {
        return (c >>> shift) & 255;
    }
}
