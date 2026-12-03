import com.hexhaki.piece.ship.ShipPlans;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import javax.imageio.ImageIO;

/**
 * 4.9.0: a side's ship sunk to the sea floor and laid there as her wreck, as ship/ShipWreck.settle lays her (her plan's blocks turned
 * as she lies when she reaches the floor: listed LIST_MOST to a side about her length, TRIM_MOST down by the head; each block at the
 * cell its middle falls in; TORN_SAILS of her sails and BROKEN of the rest lost, STREW of those strewn about her on the floor), on a
 * sand floor, from three sides. Usage: WreckShots out.png [list] [trim]
 */
public final class WreckShots {
    static final double TORN_SAILS = 0.45;
    static final double BROKEN = 0.15;
    static final double STREW = 0.4;

    record Block(int x, int y, int z, int rgb) {
    }

    static List<Block> wreck(ShipPlans.Plan p, double list, double trim, long seed) {
        double cx = 0;
        double cy = 0;
        double cz = 0;
        int n = 0;
        for (int y = 0; y < p.sy(); y++) {
            for (int z = 0; z < p.sz(); z++) {
                for (int x = 0; x < p.sx(); x++) {
                    if (p.at(x, y, z) != 0) {
                        cx += x + 0.5;
                        cy += y + 0.5;
                        cz += z + 0.5;
                        n++;
                    }
                }
            }
        }
        cx /= n;
        cy /= n;
        cz /= n;
        Random rnd = new Random(seed);
        Map<Long, Block> at = new HashMap<>();
        List<Integer> strew = new ArrayList<>();
        int low = Integer.MAX_VALUE;
        List<int[]> laid = new ArrayList<>();
        for (int y = 0; y < p.sy(); y++) {
            for (int z = 0; z < p.sz(); z++) {
                for (int x = 0; x < p.sx(); x++) {
                    int c = p.at(x, y, z);
                    if (c == 0) {
                        continue;
                    }
                    String id = p.palette()[c];
                    int rgb = ShipPlanShots.COLOURS.getOrDefault(id, 0xFF00FF);
                    boolean sail = id.endsWith("_wool");
                    if (sail && !byMast(p, x, y, z) || rnd.nextDouble() < (sail ? TORN_SAILS : BROKEN)) {
                        if (!sail && rnd.nextDouble() < STREW && strew.size() < 40) {
                            strew.add(rgb);
                        }
                        continue;
                    }
                    // ShipPhysics.turn: roll (about z: her bow up or down), then pitch (about x: her list), then yaw (0 here)
                    double dx = x + 0.5 - cx;
                    double dy = y + 0.5 - cy;
                    double dz = z + 0.5 - cz;
                    double cr = Math.cos(-trim);
                    double sr = Math.sin(-trim);
                    double x1 = dx * cr - dy * sr;
                    double y1 = dx * sr + dy * cr;
                    double cp = Math.cos(list);
                    double sp = Math.sin(list);
                    double y2 = y1 * cp - dz * sp;
                    double z2 = y1 * sp + dz * cp;
                    int bx = (int) Math.floor(x1 + cx);
                    int by = (int) Math.floor(y2 + cy);
                    int bz = (int) Math.floor(z2 + cz);
                    low = Math.min(low, by);
                    laid.add(new int[] {bx, by, bz, rgb});
                }
            }
        }
        for (int[] b : laid) {
            int y = b[1] - low + 1; // resting on the floor (its top at y 1)
            at.put(key(b[0], y, b[2]), new Block(b[0], y, b[2], b[3]));
        }
        for (int rgb : strew) {
            double a = rnd.nextDouble() * Math.PI * 2.0;
            double r = 2.0 + rnd.nextDouble() * 6.0 + ShipPlans.BEAM * 0.5;
            int x = (int) Math.floor(cx + Math.cos(a) * r * 1.6);
            int z = (int) Math.floor(cz + Math.sin(a) * r);
            int y = 1;
            while (at.containsKey(key(x, y, z))) {
                y++;
            }
            at.put(key(x, y, z), new Block(x, y, z, rgb));
        }
        // the sea floor: sand
        for (int x = -12; x < p.sx() + 12; x++) {
            for (int z = -14; z < p.sz() + 14; z++) {
                at.put(key(x, 0, z), new Block(x, 0, z, (x * 7 + z * 13) % 5 == 0 ? 0xC9B98A : 0xD8C894));
            }
        }
        return new ArrayList<>(at.values());
    }

    /** As ShipWreck.byMast: a log beside (x, y, z) on its level, across or on the slant. */
    static boolean byMast(ShipPlans.Plan p, int x, int y, int z) {
        for (int dx = -1; dx <= 1; dx++) {
            for (int dz = -1; dz <= 1; dz++) {
                int nx = x + dx;
                int nz = z + dz;
                if ((dx != 0 || dz != 0) && nx >= 0 && nz >= 0 && nx < p.sx() && nz < p.sz() && p.at(nx, y, nz) != 0
                    && p.palette()[p.at(nx, y, nz)].endsWith("_log")) {
                    return true;
                }
            }
        }
        return false;
    }

    static long key(int x, int y, int z) {
        return ((long) (x + 4096) << 40) | ((long) (y + 4096) << 20) | (z + 4096);
    }

    static BufferedImage shot(List<Block> blocks, double[] eye, double[] target, int w, int h) {
        DragonPreview.fov = 40;
        DragonPreview.Raster r = new DragonPreview.Raster(w, h, eye, target);
        for (int i = 0; i < r.rgb.length; i++) {
            r.rgb[i] = 0xFF1C4A6E; // the deep sea
        }
        double[] light = {0.4, 0.85, 0.35};
        java.util.Set<Long> filled = new java.util.HashSet<>();
        for (Block b : blocks) {
            filled.add(key(b.x(), b.y(), b.z()));
        }
        for (Block b : blocks) {
            for (int[] f : ShipPlanShots.FACE) {
                if (filled.contains(key(b.x() + f[0], b.y() + f[1], b.z() + f[2]))) {
                    continue;
                }
                double shade = 0.55 + 0.45 * Math.max(0, f[0] * light[0] + f[1] * light[1] + f[2] * light[2]);
                // seen through the sea: tinted blue and dimmed with distance
                double[] mid = {b.x() + 0.5 - eye[0], b.y() + 0.5 - eye[1], b.z() + 0.5 - eye[2]};
                double fog = Math.min(0.7, Math.sqrt(mid[0] * mid[0] + mid[1] * mid[1] + mid[2] * mid[2]) / 80.0);
                int rgb = b.rgb();
                int red = (int) ((((rgb >> 16) & 255) * shade) * (1 - fog) + 0x1C * fog);
                int grn = (int) ((((rgb >> 8) & 255) * shade) * (1 - fog) + 0x4A * fog);
                int blu = (int) (((rgb & 255) * shade) * (1 - fog) + 0x6E * fog);
                int col = 0xFF000000 | red << 16 | grn << 8 | blu;
                double[] v = ShipPlanShots.quad(b.x(), b.y(), b.z(), f);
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
        BufferedImage img = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
        img.setRGB(0, 0, w, h, r.rgb, 0, w);
        return img;
    }

    public static void main(String[] args) throws Exception {
        double list = args.length > 1 ? Double.parseDouble(args[1]) : 0.5;
        double trim = args.length > 2 ? Double.parseDouble(args[2]) : 0.15;
        ShipPlans.Plan[] plans = {ShipPlans.pirate(), ShipPlans.marine()};
        String[] names = {"pirate brig's wreck", "marine frigate's wreck"};
        double[][][] cams = {{{-14, 16, -26}, {13, 4, 4.5}}, {{40, 12, -22}, {13, 4, 4.5}}, {{13, 30, 26}, {13, 2, 4.5}}};
        int w = 420;
        int h = 300;
        BufferedImage sheet = new BufferedImage(w * cams.length, (h + 14) * plans.length, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = sheet.createGraphics();
        DragonPreview.texture = new BufferedImage(1, 1, BufferedImage.TYPE_INT_ARGB);
        for (int p = 0; p < plans.length; p++) {
            List<Block> blocks = wreck(plans[p], p == 0 ? list : -list, trim, 4242L + p);
            for (int c = 0; c < cams.length; c++) {
                g.drawImage(shot(blocks, cams[c][0], cams[c][1], w, h), c * w, p * (h + 14) + 14, null);
                g.setColor(Color.WHITE);
                g.drawString(names[p], c * w + 4, p * (h + 14) + 11);
            }
        }
        ImageIO.write(sheet, "png", new File(args[0]));
    }
}
