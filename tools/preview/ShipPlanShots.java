import com.hexhaki.piece.ship.ShipPlans;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.Map;
import javax.imageio.ImageIO;

/**
 * 4.5.4: the pirate brig and the marine frigate (ship/ShipPlans) drawn as blocks (each block's visible faces, its colour shaded by one
 * light) from three sides: to judge their hulls, decks, masts, sails and flags. Usage: ShipPlanShots out.png
 */
public final class ShipPlanShots {
    static final Map<String, Integer> COLOURS = Map.ofEntries(Map.entry("minecraft:spruce_planks", 0x6B4F2E), Map.entry("minecraft:dark_oak_planks",
        0x42301C), Map.entry("minecraft:oak_planks", 0xB08A55), Map.entry("minecraft:spruce_fence", 0x5E4428), Map.entry("minecraft:spruce_log",
        0x4A3420), Map.entry("minecraft:black_wool", 0x1C1C20), Map.entry("minecraft:white_wool", 0xEDEDED), Map.entry("minecraft:blue_wool",
        0x35399D), Map.entry("hexhaki:ship_helm", 0xC09050), Map.entry("hexhaki:ship_cannon", 0x2E2E33), Map.entry("minecraft:cobblestone", 0x7A7A7A),
        Map.entry("hexhaki:ship_cannon[facing=south]", 0x2E2E33), Map.entry("hexhaki:ship_helm[facing=west]", 0xC09050));
    static final int[][] FACE = {{1, 0, 0}, {-1, 0, 0}, {0, 1, 0}, {0, -1, 0}, {0, 0, 1}, {0, 0, -1}};

    static BufferedImage shot(ShipPlans.Plan p, double[] eye, double[] target, int w, int h) {
        DragonPreview.fov = 40;
        DragonPreview.Raster r = new DragonPreview.Raster(w, h, eye, target);
        double[] light = {0.4, 0.85, 0.35};
        for (int y = 0; y < p.sy(); y++) {
            for (int z = 0; z < p.sz(); z++) {
                for (int x = 0; x < p.sx(); x++) {
                    int c = p.at(x, y, z);
                    if (c == 0) {
                        continue;
                    }
                    int rgb = COLOURS.getOrDefault(p.palette()[c], 0xFF00FF);
                    for (int[] f : FACE) {
                        int nx = x + f[0];
                        int ny = y + f[1];
                        int nz = z + f[2];
                        if (nx >= 0 && ny >= 0 && nz >= 0 && nx < p.sx() && ny < p.sy() && nz < p.sz() && p.at(nx, ny, nz) != 0) {
                            continue;
                        }
                        double shade = 0.55 + 0.45 * Math.max(0, f[0] * light[0] + f[1] * light[1] + f[2] * light[2]);
                        int col = 0xFF000000 | (int) (((rgb >> 16) & 255) * shade) << 16 | (int) (((rgb >> 8) & 255) * shade) << 8
                            | (int) ((rgb & 255) * shade);
                        double[] v = quad(x, y, z, f);
                        for (int k = 0; k < 12; k += 3) {
                            v[k] -= eye[0];
                            v[k + 1] -= eye[1];
                            v[k + 2] -= eye[2];
                        }
                        int[] cs = {col, col, col, col};
                        FxPreview.tri(r, eye, v, cs, 0, 1, 2);
                        FxPreview.tri(r, eye, v, cs, 0, 2, 3);
                    }
                }
            }
        }
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
        img.setRGB(0, 0, w, h, r.rgb, 0, w);
        return img;
    }

    static double[] quad(int x, int y, int z, int[] f) {
        double x0 = x;
        double y0 = y;
        double z0 = z;
        if (f[0] != 0) {
            double fx = f[0] > 0 ? x + 1 : x;
            return new double[] {fx, y0, z0, fx, y0 + 1, z0, fx, y0 + 1, z0 + 1, fx, y0, z0 + 1};
        }
        if (f[1] != 0) {
            double fy = f[1] > 0 ? y + 1 : y;
            return new double[] {x0, fy, z0, x0 + 1, fy, z0, x0 + 1, fy, z0 + 1, x0, fy, z0 + 1};
        }
        double fz = f[2] > 0 ? z + 1 : z;
        return new double[] {x0, y0, fz, x0 + 1, y0, fz, x0 + 1, y0 + 1, fz, x0, y0 + 1, fz};
    }

    public static void main(String[] args) throws Exception {
        ShipPlans.Plan[] plans = {ShipPlans.pirate(), ShipPlans.marine()};
        String[] names = {"pirate brig", "marine frigate"};
        double[][][] cams = {{{-14, 14, -26}, {13, 7, 4.5}}, {{40, 10, -22}, {13, 7, 4.5}}, {{13, 9, -34}, {13, 7, 4.5}}};
        int w = 420;
        int h = 300;
        BufferedImage sheet = new BufferedImage(w * cams.length, (h + 14) * plans.length, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = sheet.createGraphics();
        DragonPreview.texture = new BufferedImage(1, 1, BufferedImage.TYPE_INT_ARGB);
        for (int p = 0; p < plans.length; p++) {
            for (int c = 0; c < cams.length; c++) {
                g.drawImage(shot(plans[p], cams[c][0], cams[c][1], w, h), c * w, p * (h + 14) + 14, null);
                g.setColor(Color.WHITE);
                g.drawString(names[p] + " (" + plans[p].blocks() + " blocks)", c * w + 4, p * (h + 14) + 11);
            }
        }
        ImageIO.write(sheet, "png", new File(args[0]));
    }
}
