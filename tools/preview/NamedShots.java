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
import com.hexhaki.piece.sword.NamedArt;
import com.hexhaki.piece.sword.NamedEdge;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Path2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import javax.imageio.ImageIO;

/**
 * The named edges (sword/NamedArt) round a body, sorted and blended as the game's one effect pass does.
 * Usage: NamedShots sheet OUT.png FROM TO (a row to a blade, by its place in the list) | NamedShots film OUT_DIR SIZE FROM TO
 */
public final class NamedShots {
    private record Face(double[] xyz, int[] argb, double far) {
    }

    public static void main(String[] a) throws Exception {
        NamedEdge[] all = NamedEdge.values();
        int from = Integer.parseInt(a[a.length - 2]);
        int to = Math.min(all.length, Integer.parseInt(a[a.length - 1]));
        if (a[0].equals("sheet")) {
            double[] ages = {2, 5, 9, 14, 19, 24};
            int w = 300;
            BufferedImage sheet = new BufferedImage(w * ages.length, w * (to - from), BufferedImage.TYPE_INT_RGB);
            for (int i = from; i < to; i++) {
                for (int k = 0; k < ages.length; k++) {
                    sheet.getGraphics().drawImage(shot(all[i], ages[k], w), w * k, w * (i - from), null);
                }
            }
            ImageIO.write(sheet, "png", new File(a[1]));
            return;
        }
        int size = Integer.parseInt(a[2]);
        new File(a[1]).mkdirs();
        for (int i = from; i < to; i++) {
            for (int t = 0; t < 30; t += 1) {
                ImageIO.write(shot(all[i], t + 0.5, size), "png", new File(a[1], String.format("%02d_%02d.png", i, t)));
            }
        }
    }

    private static BufferedImage shot(NamedEdge edge, double age, int size) {
        List<Face> faces = new ArrayList<>();
        FireMesh.Sink sink = (xyz, argb) -> faces.add(new Face(xyz.clone(), argb.clone(), far(xyz)));
        // the eye 5.6 blocks off and a little over the head; the cut goes across the picture and away
        double x = 0.0;
        double y = -2.0;
        double z = 5.6;
        body(faces, x, y, z);
        NamedArt.draw(sink, edge, new NamedArt.Body(x, y, z, 0.3, 1.8, 0.6, 0.8), age, 4711);
        faces.sort((p, q) -> Double.compare(q.far, p.far));
        int w = size * 2;
        BufferedImage image = new BufferedImage(w, w, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = image.createGraphics();
        g.setPaint(new java.awt.GradientPaint(0, 0, new Color(0x7E93AE), 0, w * 0.62F, new Color(0xB9C6D2)));
        g.fillRect(0, 0, w, w);
        g.setColor(new Color(0x6E8E5A));
        g.fillRect(0, (int) (w * 0.60), w, w);
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
        double tilt = Math.toRadians(11);
        double c = Math.cos(tilt);
        double s = Math.sin(tilt);
        double scale = w * 1.05;
        for (Face f : faces) {
            Path2D path = new Path2D.Double();
            long al = 0;
            long r = 0;
            long gr = 0;
            long b = 0;
            boolean behind = false;
            for (int k = 0; k < 4; k++) {
                double py = f.xyz[k * 3 + 1] * c + f.xyz[k * 3 + 2] * s;
                double pz = f.xyz[k * 3 + 2] * c - f.xyz[k * 3 + 1] * s;
                if (pz < 0.1) {
                    behind = true;
                    break;
                }
                double sx = w * 0.5 - f.xyz[k * 3] / pz * scale;
                double sy = w * 0.52 - py / pz * scale;
                if (k == 0) {
                    path.moveTo(sx, sy);
                } else {
                    path.lineTo(sx, sy);
                }
                int v = f.argb[k];
                al += v >>> 24;
                r += v >> 16 & 255;
                gr += v >> 8 & 255;
                b += v & 255;
            }
            if (behind || al < 4) {
                continue;
            }
            path.closePath();
            g.setColor(new Color((int) (r / 4), (int) (gr / 4), (int) (b / 4), (int) (al / 4)));
            g.fill(path);
        }
        BufferedImage small = new BufferedImage(size, size, BufferedImage.TYPE_INT_RGB);
        Graphics2D h = small.createGraphics();
        h.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        h.drawImage(image, 0, 0, size, size, null);
        h.setColor(Color.WHITE);
        h.setFont(h.getFont().deriveFont(java.awt.Font.BOLD, size / 22.0F));
        h.drawString(edge.blade.display() + ": " + edge.label + (size < 400 ? "  " + age : ""), 8, size / 18);
        return small;
    }

    private static double far(double[] q) {
        double x = (q[0] + q[3] + q[6] + q[9]) / 4;
        double y = (q[1] + q[4] + q[7] + q[10]) / 4;
        double z = (q[2] + q[5] + q[8] + q[11]) / 4;
        return x * x + y * y + z * z;
    }

    /** Someone, in the game's own measure, their back a little turned. */
    private static void body(List<Face> out, double x, double y, double z) {
        box(out, x, y, z, -0.24, 0.0, -0.12, 0.0, 0.7, 0.12, 0x3C4660);
        box(out, x, y, z, 0.0, 0.0, -0.12, 0.24, 0.7, 0.12, 0x3C4660);
        box(out, x, y, z, -0.24, 0.7, -0.12, 0.24, 1.4, 0.12, 0x8A4A3C);
        box(out, x, y, z, -0.48, 0.72, -0.12, -0.24, 1.4, 0.12, 0xC89A78);
        box(out, x, y, z, 0.24, 0.72, -0.12, 0.48, 1.4, 0.12, 0xC89A78);
        box(out, x, y, z, -0.24, 1.4, -0.24, 0.24, 1.88, 0.24, 0xD8AC88);
        box(out, x, y, z, -0.26, 1.66, -0.26, 0.26, 1.92, 0.26, 0x4A3020);
    }

    private static void box(List<Face> out, double x, double y, double z, double x0, double y0, double z0, double x1, double y1, double z1, int rgb) {
        int n = 5;
        double c = Math.cos(0.5);
        double s = Math.sin(0.5);
        for (int side = 0; side < 6; side++) {
            double shade = side == 0 ? 1.0 : side == 1 ? 0.45 : side < 4 ? 0.8 : 0.62;
            int col = 0xFF000000 | FireMesh.mix(0, rgb, shade);
            for (int i = 0; i < n; i++) {
                for (int j = 0; j < n; j++) {
                    double[] q = new double[12];
                    for (int k = 0; k < 4; k++) {
                        double u = (i + (k == 1 || k == 2 ? 1 : 0)) / (double) n;
                        double v = (j + (k >= 2 ? 1 : 0)) / (double) n;
                        double px = side < 2 ? x0 + (x1 - x0) * u : side < 4 ? x0 + (x1 - x0) * u : side == 4 ? x0 : x1;
                        double py = side == 0 ? y1 : side == 1 ? y0 : y0 + (y1 - y0) * v;
                        double pz = side < 2 ? z0 + (z1 - z0) * v : side == 2 ? z0 : side == 3 ? z1 : z0 + (z1 - z0) * u;
                        q[k * 3] = x + px * c - pz * s;
                        q[k * 3 + 1] = y + py;
                        q[k * 3 + 2] = z + px * s + pz * c;
                    }
                    out.add(new Face(q, new int[] {col, col, col, col}, far(q)));
                }
            }
        }
    }
}
