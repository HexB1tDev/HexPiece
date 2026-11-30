import com.hexhaki.piece.ship.ShipBlocks;
import com.hexhaki.piece.ship.ShipGrid;
import com.hexhaki.piece.ship.ShipPhysics;
import com.hexhaki.piece.ship.ShipPlans;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

/**
 * 4.5.7 (the owner: "they're going sideways", the frigate in their picture lying over): the sides' ships as they lie at sea after a
 * minute's sailing (ship/ShipPhysics on a calm sea with the swell, as the server steps her), 4.5.6's (no ballast) beside 4.5.7's (stone
 * ballast on her hold's floor), seen from ahead, from her beam and from her quarter, the sea drawn over what lies under it.
 * Usage: ShipHeelShots out.png
 */
public final class ShipHeelShots {
    static ShipGrid grid(ShipPlans.Plan p) {
        String[] pal = p.palette();
        int[] ids = new int[pal.length];
        float[] mass = new float[pal.length];
        float[][] boxes = new float[pal.length][];
        boolean[] tight = new boolean[pal.length];
        for (int i = 1; i < pal.length; i++) {
            String path = pal[i].substring(pal[i].indexOf(':') + 1);
            ids[i] = i;
            mass[i] = ShipBlocks.mass(path);
            boolean fence = path.contains("fence");
            boxes[i] = fence ? new float[] {0.375F, 0, 0.375F, 0.625F, 1.5F, 0.625F} : new float[] {0, 0, 0, 1, 1, 1};
            tight[i] = !fence && !path.contains("helm") && !path.contains("cannon");
        }
        return new ShipGrid(p.sx(), p.sy(), p.sz(), p.cells().clone(), ids, mass, boxes, tight);
    }

    /** The plan without 4.5.7's ballast (her hold's floor planks again): 4.5.6's ship. */
    static ShipPlans.Plan unballasted(ShipPlans.Plan p) {
        int[] cells = p.cells().clone();
        int ballast = p.palette().length - 1;
        int hull = 1;
        for (int i = 0; i < cells.length; i++) {
            if (cells[i] == ballast) {
                cells[i] = hull;
            }
        }
        return new ShipPlans.Plan(p.sx(), p.sy(), p.sz(), cells, p.palette(), p.helm());
    }

    /** Her state after {@code seconds} of sailing on a calm sea (water at 63). */
    static ShipPhysics sailed(ShipPlans.Plan p, double seconds) {
        ShipGrid g = grid(p);
        ShipPhysics.World w = new ShipPhysics.World() {
            @Override
            public double water(double x, double y, double z) {
                return 63.0;
            }

            @Override
            public boolean solid(int x, int y, int z) {
                return y < 30;
            }
        };
        ShipPhysics s = new ShipPhysics(g, 1, 0);
        s.settle(w, 0, 63, 0);
        s.throttle = 0.45;
        for (int t = 0; t < seconds * 20; t++) {
            s.step(w, 0.05);
        }
        // drawn where she was put, her heading 0 (her bow +X): only how she lies matters here
        s.x = 0;
        s.z = 0;
        s.yaw = 0;
        return s;
    }

    static BufferedImage shot(ShipPlans.Plan p, ShipPhysics s, double[] eye, double[] target, int w, int h) {
        DragonPreview.fov = 40;
        DragonPreview.Raster r = new DragonPreview.Raster(w, h, eye, target);
        double[] light = {0.4, 0.85, 0.35};
        double[] n = new double[3];
        double[] q = new double[3];
        for (int y = 0; y < p.sy(); y++) {
            for (int z = 0; z < p.sz(); z++) {
                for (int x = 0; x < p.sx(); x++) {
                    int c = p.at(x, y, z);
                    if (c == 0) {
                        continue;
                    }
                    int rgb = ShipPlanShots.COLOURS.getOrDefault(p.palette()[c], 0x777777);
                    for (int[] f : ShipPlanShots.FACE) {
                        int nx = x + f[0];
                        int ny = y + f[1];
                        int nz = z + f[2];
                        if (nx >= 0 && ny >= 0 && nz >= 0 && nx < p.sx() && ny < p.sy() && nz < p.sz() && p.at(nx, ny, nz) != 0) {
                            continue;
                        }
                        s.turn(f[0], f[1], f[2], n);
                        double shade = 0.55 + 0.45 * Math.max(0, n[0] * light[0] + n[1] * light[1] + n[2] * light[2]);
                        int col = 0xFF000000 | (int) (((rgb >> 16) & 255) * shade) << 16 | (int) (((rgb >> 8) & 255) * shade) << 8
                            | (int) ((rgb & 255) * shade);
                        double[] v = ShipPlanShots.quad(x, y, z, f);
                        for (int k = 0; k < 12; k += 3) {
                            s.toWorld(v[k], v[k + 1], v[k + 2], q);
                            v[k] = q[0] - eye[0];
                            v[k + 1] = q[1] - eye[1];
                            v[k + 2] = q[2] - eye[2];
                        }
                        int[] cs = {col, col, col, col};
                        FxPreview.tri(r, eye, v, cs, 0, 1, 2);
                        FxPreview.tri(r, eye, v, cs, 0, 2, 3);
                    }
                }
            }
        }
        // the sea, over what lies under it
        // (in tiles, so that a tile behind the eye leaves out only itself)
        double sea = 63.0;
        int blue = 0xFF2B4FA8;
        int[] cs = {blue, blue, blue, blue};
        for (int tx = -60; tx < 60; tx++) {
            for (int tz = -60; tz < 60; tz++) {
                double x0 = tx * 2.0;
                double z0 = tz * 2.0;
                double[] v = {x0, sea, z0, x0 + 2, sea, z0, x0 + 2, sea, z0 + 2, x0, sea, z0 + 2};
                for (int k = 0; k < 12; k += 3) {
                    v[k] -= eye[0];
                    v[k + 1] -= eye[1];
                    v[k + 2] -= eye[2];
                }
                FxPreview.tri(r, eye, v, cs, 0, 1, 2);
                FxPreview.tri(r, eye, v, cs, 0, 2, 3);
            }
        }
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
        img.setRGB(0, 0, w, h, r.rgb, 0, w);
        return img;
    }

    public static void main(String[] args) throws Exception {
        ShipPlans.Plan[] plans = {unballasted(ShipPlans.marine()), ShipPlans.marine(), unballasted(ShipPlans.pirate()), ShipPlans.pirate()};
        String[] names = {"4.5.6 frigate", "4.5.7 frigate (ballast)", "4.5.6 brig", "4.5.7 brig (ballast)"};
        double[][][] cams = {{{40, 68, 0}, {0, 68, 0}}, {{0, 70, -42}, {0, 68, 0}}, {{-30, 74, 28}, {0, 68, 0}}};
        String[] views = {"from ahead", "from her beam", "from her quarter"};
        DragonPreview.texture = new BufferedImage(1, 1, BufferedImage.TYPE_INT_ARGB);
        int w = 360;
        int h = 280;
        BufferedImage sheet = new BufferedImage(w * cams.length, (h + 14) * plans.length, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = sheet.createGraphics();
        for (int p = 0; p < plans.length; p++) {
            ShipPhysics s = sailed(plans[p], 60);
            String heel = String.format("heel %.1f deg, trim %.1f deg", Math.toDegrees(s.pitch), Math.toDegrees(s.roll));
            for (int c = 0; c < cams.length; c++) {
                g.drawImage(shot(plans[p], s, cams[c][0], cams[c][1], w, h), c * w, p * (h + 14) + 14, null);
                g.setColor(Color.WHITE);
                g.drawString(names[p] + ", " + views[c] + ": " + heel, c * w + 4, p * (h + 14) + 11);
            }
        }
        ImageIO.write(sheet, "png", new File(args[0]));
    }
}
