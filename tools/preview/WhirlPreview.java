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
import com.hexhaki.piece.fleet.WhirlArt;
import com.hexhaki.piece.fleet.WhirlRules;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import javax.imageio.ImageIO;

/**
 * 6.0.8: renders a whirlpool (fleet/WhirlArt) off-game as the game draws it, for judging by eye: the sky and the sea floor, a ship's
 * hull as a box for its size, the whirlpool's quads sorted far to near and blended (debugQuads: depth tested and written), then the
 * sea's translucent surface over all of it, as the game draws its water after its entities: what lies under the surface is seen
 * through the water, and a see-through quad over the water would show the sea floor through it (so the whirlpool's are opaque).
 *
 * <p>After python3 build.py: javac -cp build/classes -d OUT tools/preview/WhirlPreview.java; java -cp OUT:build/classes WhirlPreview
 * out.png W H shot... ; a shot: camX,camY,camZ,yawDeg,pitchDeg,age,ticks[,light] (the whirlpool at the origin, the sea's surface at
 * y 0).
 */
public final class WhirlPreview {
    static int W;
    static int H;
    static double[] zbuf;
    static int[] img;
    static double cx, cy, cz, cyaw, cpitch, f;

    public static void main(String[] args) throws Exception {
        W = Integer.parseInt(args[1]);
        H = Integer.parseInt(args[2]);
        int n = args.length - 3;
        int cols = Math.min(3, n);
        int rows = (n + cols - 1) / cols;
        BufferedImage sheet = new BufferedImage(cols * W, rows * H, BufferedImage.TYPE_INT_RGB);
        for (int i = 0; i < n; i++) {
            String[] p = args[3 + i].split(",");
            BufferedImage one = shot(Double.parseDouble(p[0]), Double.parseDouble(p[1]), Double.parseDouble(p[2]), Double.parseDouble(p[3]),
                Double.parseDouble(p[4]), Integer.parseInt(p[5]), Double.parseDouble(p[6]), p.length > 7 ? Double.parseDouble(p[7]) : 1.0);
            sheet.getGraphics().drawImage(one, (i % cols) * W, (i / cols) * H, null);
        }
        ImageIO.write(sheet, "png", new File(args[0]));
    }

    record Quad(double[] xyz, int[] argb, double far) {
    }

    static BufferedImage shot(double x, double y, double z, double yaw, double pitch, int age, double t, double light) {
        cx = x;
        cy = y;
        cz = z;
        cyaw = Math.toRadians(yaw);
        cpitch = Math.toRadians(pitch);
        f = 1.0 / Math.tan(Math.toRadians(70.0) / 2.0) * H / 2.0;
        zbuf = new double[W * H];
        img = new int[W * H];
        for (int j = 0; j < H; j++) {
            double s = j / (double) H;
            int sky = FireMesh.mix(0x8FB7E8, 0xC9DDF2, s);
            for (int i = 0; i < W; i++) {
                img[j * W + i] = sky;
                zbuf[j * W + i] = Double.MAX_VALUE;
            }
        }
        // the sea floor, 24 under
        List<Quad> solid = new ArrayList<>();
        int floor = 0x2A3B33;
        for (int a = -12; a < 12; a++) {
            for (int b = -12; b < 12; b++) {
                double x0 = a * 16.0;
                double z0 = b * 16.0;
                solid.add(new Quad(new double[] {x0, -24, z0, x0 + 16, -24, z0, x0 + 16, -24, z0 + 16, x0, -24, z0 + 16},
                    new int[] {0xFF000000 | floor, 0xFF000000 | floor, 0xFF000000 | floor, 0xFF000000 | floor}, 0));
            }
        }
        // a ship's hull for its size: 6 wide, 2.5 tall over the water, 18 long, at 40 out
        box(solid, 34, -1.5, -9, 40, 2.5, 9, 0xFF6B4A2E);
        box(solid, 36.5, 2.5, -1, 37.5, 14, 0, 0xFF4A3420);
        for (Quad q : solid) {
            raster(q, false);
        }
        List<Quad> fx = new ArrayList<>();
        double s = WhirlRules.strength(age);
        WhirlArt.draw((xyz, argb) -> {
            double mx = (xyz[0] + xyz[3] + xyz[6] + xyz[9]) / 4.0;
            double my = (xyz[1] + xyz[4] + xyz[7] + xyz[10]) / 4.0;
            double mz = (xyz[2] + xyz[5] + xyz[8] + xyz[11]) / 4.0;
            double[] w = new double[12];
            for (int k = 0; k < 4; k++) {
                w[k * 3] = xyz[k * 3] + cx;
                w[k * 3 + 1] = xyz[k * 3 + 1] + cy;
                w[k * 3 + 2] = xyz[k * 3 + 2] + cz;
            }
            fx.add(new Quad(w, argb.clone(), mx * mx + my * my + mz * mz));
        }, -cx, -cy, -cz, s, t, 1, 1234, light);
        fx.sort((a, b) -> Double.compare(b.far, a.far));
        for (Quad q : fx) {
            raster(q, true);
        }
        // the sea's surface over all, translucent, depth tested
        int sea = 0xA02F6E9C;
        for (int a = -12; a < 12; a++) {
            for (int b = -12; b < 12; b++) {
                double x0 = a * 16.0;
                double z0 = b * 16.0;
                raster(new Quad(new double[] {x0, 0, z0, x0 + 16, 0, z0, x0 + 16, 0, z0 + 16, x0, 0, z0 + 16}, new int[] {sea, sea, sea, sea}, 0),
                    true);
            }
        }
        BufferedImage out = new BufferedImage(W, H, BufferedImage.TYPE_INT_RGB);
        out.setRGB(0, 0, W, H, img, 0, W);
        System.out.println("quads " + fx.size());
        return out;
    }

    static void box(List<Quad> out, double x0, double y0, double z0, double x1, double y1, double z1, int c) {
        double[][] f = {
            {x0, y0, z0, x1, y0, z0, x1, y1, z0, x0, y1, z0}, {x0, y0, z1, x1, y0, z1, x1, y1, z1, x0, y1, z1},
            {x0, y0, z0, x0, y0, z1, x0, y1, z1, x0, y1, z0}, {x1, y0, z0, x1, y0, z1, x1, y1, z1, x1, y1, z0},
            {x0, y1, z0, x1, y1, z0, x1, y1, z1, x0, y1, z1}};
        int[] shades = {0, 0, 1, 1, 2};
        for (int i = 0; i < f.length; i++) {
            int cc = FireMesh.mix(c, 0, shades[i] * 0.15) | 0xFF000000;
            out.add(new Quad(f[i], new int[] {cc, cc, cc, cc}, 0));
        }
    }

    /** World to screen: {sx, sy, depth}, or null behind the eye. */
    static double[] project(double x, double y, double z) {
        double dx = x - cx;
        double dy = y - cy;
        double dz = z - cz;
        // the game's yaw: 0 looks to +z, growing to -x
        double fx = -Math.sin(cyaw) * Math.cos(cpitch);
        double fy = -Math.sin(cpitch);
        double fz = Math.cos(cyaw) * Math.cos(cpitch);
        double rx = -Math.cos(cyaw);
        double rz = -Math.sin(cyaw);
        // up = right x forward
        double ux = -rz * fy;
        double uy = rz * fx - rx * fz;
        double uz = rx * fy;
        double depth = dx * fx + dy * fy + dz * fz;
        if (depth < 0.05) {
            return null;
        }
        double sx = (dx * rx + dz * rz) / depth * f + W / 2.0;
        double sy = -(dx * ux + dy * uy + dz * uz) / depth * f + H / 2.0;
        return new double[] {sx, sy, depth};
    }

    static void raster(Quad q, boolean blend) {
        double[][] p = new double[4][];
        for (int k = 0; k < 4; k++) {
            p[k] = project(q.xyz[k * 3], q.xyz[k * 3 + 1], q.xyz[k * 3 + 2]);
            if (p[k] == null) {
                return;
            }
        }
        tri(p[0], p[1], p[2], q.argb[0], q.argb[1], q.argb[2], blend);
        tri(p[0], p[2], p[3], q.argb[0], q.argb[2], q.argb[3], blend);
    }

    static void tri(double[] a, double[] b, double[] c, int ca, int cb, int cc, boolean blend) {
        int minx = (int) Math.max(0, Math.floor(Math.min(a[0], Math.min(b[0], c[0]))));
        int maxx = (int) Math.min(W - 1, Math.ceil(Math.max(a[0], Math.max(b[0], c[0]))));
        int miny = (int) Math.max(0, Math.floor(Math.min(a[1], Math.min(b[1], c[1]))));
        int maxy = (int) Math.min(H - 1, Math.ceil(Math.max(a[1], Math.max(b[1], c[1]))));
        double area = (b[0] - a[0]) * (c[1] - a[1]) - (b[1] - a[1]) * (c[0] - a[0]);
        if (Math.abs(area) < 1e-9) {
            return;
        }
        for (int y = miny; y <= maxy; y++) {
            for (int x = minx; x <= maxx; x++) {
                double px = x + 0.5;
                double py = y + 0.5;
                double w0 = ((b[0] - px) * (c[1] - py) - (b[1] - py) * (c[0] - px)) / area;
                double w1 = ((c[0] - px) * (a[1] - py) - (c[1] - py) * (a[0] - px)) / area;
                double w2 = 1.0 - w0 - w1;
                if (w0 < 0 || w1 < 0 || w2 < 0) {
                    continue;
                }
                double iz = w0 / a[2] + w1 / b[2] + w2 / c[2];
                double depth = 1.0 / iz;
                int i = y * W + x;
                if (depth >= zbuf[i]) {
                    continue;
                }
                double pa = w0 / a[2] / iz;
                double pb = w1 / b[2] / iz;
                double pc = w2 / c[2] / iz;
                double al = (((ca >>> 24) & 255) * pa + ((cb >>> 24) & 255) * pb + ((cc >>> 24) & 255) * pc) / 255.0;
                double r = ((ca >> 16) & 255) * pa + ((cb >> 16) & 255) * pb + ((cc >> 16) & 255) * pc;
                double g = ((ca >> 8) & 255) * pa + ((cb >> 8) & 255) * pb + ((cc >> 8) & 255) * pc;
                double bl = (ca & 255) * pa + (cb & 255) * pb + (cc & 255) * pc;
                if (!blend) {
                    al = 1.0;
                }
                if (al <= 0.003) {
                    continue;
                }
                int dst = img[i];
                int nr = (int) Math.round(r * al + ((dst >> 16) & 255) * (1 - al));
                int ng = (int) Math.round(g * al + ((dst >> 8) & 255) * (1 - al));
                int nb = (int) Math.round(bl * al + (dst & 255) * (1 - al));
                img[i] = nr << 16 | ng << 8 | nb;
                zbuf[i] = depth;
            }
        }
    }
}
