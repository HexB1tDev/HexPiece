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
import com.hexhaki.piece.lesser.LesserArt;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import javax.imageio.ImageIO;

/**
 * 5.0.8: the lesser fruits' drawings (lesser/LesserArt) on paper, to judge them: every quad projected from a camera, sorted far to near
 * and painted in its corners' mean colour over a sky and a grass floor, with a grey player's outline for scale. Usage: java -cp
 * build/preview:build/classes LesserShots OUT.png
 */
public final class LesserShots {
    record Quad(double[] p, int argb, double depth) {
    }

    static final List<Quad> QUADS = new ArrayList<>();
    static double camX;
    static double camY;
    static double camZ;
    static double yaw;
    static double pitch;

    static final FireMesh.Sink SINK = (xyz, argb) -> {
        double d = 0;
        long r = 0;
        long g = 0;
        long b = 0;
        long a = 0;
        for (int k = 0; k < 4; k++) {
            double dx = xyz[k * 3] - camX;
            double dy = xyz[k * 3 + 1] - camY;
            double dz = xyz[k * 3 + 2] - camZ;
            d += Math.sqrt(dx * dx + dy * dy + dz * dz);
            r += argb[k] >> 16 & 0xFF;
            g += argb[k] >> 8 & 0xFF;
            b += argb[k] & 0xFF;
            a += argb[k] >>> 24;
        }
        QUADS.add(new Quad(xyz.clone(), (int) (a / 4) << 24 | (int) (r / 4) << 16 | (int) (g / 4) << 8 | (int) (b / 4), d / 4));
    };

    static double[] project(double x, double y, double z, int w, int h) {
        double dx = x - camX;
        double dy = y - camY;
        double dz = z - camZ;
        double cy = Math.cos(yaw);
        double sy = Math.sin(yaw);
        double rx = dx * cy - dz * sy;
        double rz = dx * sy + dz * cy;
        double cp = Math.cos(pitch);
        double sp = Math.sin(pitch);
        double ry = dy * cp - rz * sp;
        double fz = dy * sp + rz * cp;
        double f = h * 1.2;
        return new double[] {w / 2.0 + rx / fz * f, h / 2.0 - ry / fz * f, fz};
    }

    static BufferedImage shot(int w, int h, Runnable scene, String label) {
        QUADS.clear();
        scene.run();
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setColor(new Color(0x9CC3E8));
        g.fillRect(0, 0, w, h);
        double[] horizon = project(0, 0, 60, w, h);
        g.setColor(new Color(0x6E9E4A));
        g.fillRect(0, (int) horizon[1], w, h);
        QUADS.sort((a, b) -> Double.compare(b.depth, a.depth));
        for (Quad q : QUADS) {
            int[] xs = new int[4];
            int[] ys = new int[4];
            boolean behind = false;
            for (int k = 0; k < 4; k++) {
                double[] s = project(q.p[k * 3], q.p[k * 3 + 1], q.p[k * 3 + 2], w, h);
                behind |= s[2] <= 0.05;
                xs[k] = (int) Math.round(s[0]);
                ys[k] = (int) Math.round(s[1]);
            }
            if (!behind) {
                g.setColor(new Color(q.argb, true));
                g.fillPolygon(xs, ys, 4);
            }
        }
        g.setColor(Color.BLACK);
        g.drawString(label, 8, 16);
        return img;
    }

    public static void main(String[] args) throws Exception {
        int w = 420;
        int h = 360;
        camX = 0;
        camY = 1.4;
        camZ = 4.2;
        yaw = Math.PI;
        pitch = -0.12;
        BufferedImage[] shots = {
            shot(w, h, () -> LesserArt.body(SINK, 0, 0, 0, 180, 0.0, 0, 1.0), "Beri: together (spread 0)"),
            shot(w, h, () -> LesserArt.body(SINK, 0, 0, 0, 180, 1.0, 7, 1.0), "Beri: Body Separation (spread 1)"),
            shot(w, h, () -> {
                for (int i = 0; i < 3; i++) {
                    LesserArt.berry(SINK, -0.6 + 0.6 * i, 1.3, -1.0 - i * 0.7, 0.22, LesserArt.BERRY, 1.0);
                }
            }, "Beri: Sphere Strike's spheres"),
            shot(w, h, () -> {
                double keep = yaw;
                com.hexhaki.piece.lesser.LimbArt.wheel(SINK, -0.15, 0.3, 0, new double[] {0, 0, 1}, new double[] {1, 0, 0}, 0.3, 0.15,
                    0.6, 0.0);
                com.hexhaki.piece.lesser.LimbArt.wheel(SINK, 0.15, 0.3, 0, new double[] {0, 0, 1}, new double[] {1, 0, 0}, 0.3, 0.15,
                    0.9, 0.0);
                LesserArt.berry(SINK, 0, 1.1, 0, 0.0, LesserArt.BERRY, 0.0);
            }, "Shari: Wheel Drive (legs), from the side"),
        };
        BufferedImage sheet = new BufferedImage(w * 2, h * 2, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = sheet.createGraphics();
        for (int i = 0; i < shots.length; i++) {
            g.drawImage(shots[i], (i % 2) * w, (i / 2) * h, null);
        }
        ImageIO.write(sheet, "png", new File(args[0]));
    }
}
