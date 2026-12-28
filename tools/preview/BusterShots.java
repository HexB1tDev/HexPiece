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

import com.hexhaki.piece.MadeLand;
import com.hexhaki.piece.buster.BusterArt;
import com.hexhaki.piece.buster.BusterRules;
import com.hexhaki.piece.dragon.FireMesh;
import com.hexhaki.piece.fleet.FleetShot;
import com.hexhaki.piece.fleet.Frame;
import com.hexhaki.piece.fleet.GunAim;
import com.hexhaki.piece.fleet.ShipType;
import com.hexhaki.piece.fleet.ShipTypes;
import com.hexhaki.piece.ruin.Grain;
import com.hexhaki.piece.ruin.OldWorld;
import com.hexhaki.piece.ruin.Plot;
import com.hexhaki.piece.ruin.Surroundings;
import com.hexhaki.piece.ruin.Weather;
import com.hexhaki.piece.town.TownPlan;
import com.hexhaki.piece.town.TownWork;
import java.awt.image.BufferedImage;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import javax.imageio.ImageIO;

/**
 * A Buster Call on a town (buster/): {@code BusterShots MESHES OUT/ WxH SEED FROM-TO:STEP "x,z,up" "x,z,up" [fov]}: the two warships off its harbour, their
 * guns sending shells over the horizon and the shells coming down round somebody in its square, by BusterRules and FleetShot's flight. The two
 * places: the eye and what it looks at, from the middle of the square to its side, toward the sea, and over its paving.
 */
public final class BusterShots {
    private static final double SEA = 63.0;

    private BusterShots() {
    }

    private record Shell(int at, List<double[]> way, double[] last) {
    }

    private record Shot(int at, double[] from, double[] dir) {
    }

    public static void main(String[] a) throws Exception {
        String[] size = a[2].split("x");
        int w = Integer.parseInt(size[0]);
        int h = Integer.parseInt(size[1]);
        long seed = Long.parseLong(a[3]);
        int[] span = java.util.Arrays.stream(a[4].split("[-:]")).mapToInt(Integer::parseInt).toArray();
        new File(a[1]).mkdirs();
        Vox.c("birch_log", 216, 215, 210);
        Vox.c("birch_leaves", 108, 140, 72);
        Vox.c("spruce_leaves", 62, 98, 62);
        Vox.c("snow snow_block", 246, 250, 252);
        double shore = Double.parseDouble(System.getProperty("shore", "120"));
        OldWorld.Land land = TownShot.island(seed, Double.parseDouble(System.getProperty("rise", "10")), shore);
        TownPlan plan = new TownPlan(seed, 0, 0, land);
        int[] hb = plan.harbour == null ? new int[] {plan.midX, plan.midZ, plan.turn} : plan.harbour;
        int x0 = Math.min(plan.midX, hb[0]) - 100;
        int z0 = Math.min(plan.midZ, hb[1]) - 100;
        int x1 = Math.max(plan.midX, hb[0]) + 100;
        int z1 = Math.max(plan.midZ, hb[1]) + 100;
        MadeLand made = new MadeLand(seed, x0, 36, z0, x1 - x0 + 1, 90, z1 - z0 + 1, 0, Weather.valueOf(System.getProperty("weather", "GREEN")), 0.009, land);
        Surroundings<String> about = new Surroundings<>(made, (x, y, z) -> false, (x, z, name) -> false, seed);
        for (int x = plan.midX - 80; x < plan.midX + 80; x += 2) {
            for (int z = plan.midZ - 80; z < plan.midZ + 80; z += 2) {
                about.look(x, z);
            }
        }
        TownWork<String> work = new TownWork<>(made, plan, TownWork.Old.NONE, about);
        for (int x = x0; x <= x1; x++) {
            for (int z = z0; z <= z1; z++) {
                work.column(x, z);
            }
        }
        made.withered();
        Vox v = new Vox(x0, 40, z0, x1, 125, z1);
        for (int x = x0; x <= x1; x++) {
            for (int z = z0; z <= z1; z++) {
                for (int y = 40; y < 126; y++) {
                    String s = made.at(x, y, z);
                    if (!s.equals("minecraft:air")) {
                        v.set(x, y, z, s);
                    }
                }
            }
        }
        double level = plan.level(plan.midX, plan.midZ);
        double[] eye = place(plan, a[5], level);
        double[] at = place(plan, a[6], level);
        double fov = a.length > 7 ? Double.parseDouble(a[7]) : 55.0;
        int over = 2;
        double dx = at[0] - eye[0];
        double dy = at[1] - eye[1];
        double dz = at[2] - eye[2];
        double l = Math.sqrt(dx * dx + dy * dy + dz * dz);
        v.deep = new float[w * over * h * over];
        java.util.Arrays.fill(v.deep, 1.0E9F);
        BufferedImage town = v.draw(w * over, h * over, Math.toDegrees(Math.atan2(-dx, -dz)), Math.toDegrees(Math.asin(-dy / l)), 0.0, eye, fov);

        // the ships, off the harbour
        String hull = "g8_breakwater";
        ShipType bare = ShipTypes.get(hull);
        ShipType type = ShipTypes.fitted(bare, bare.slots.stream().map(ShipType.Slot::socket).toList());
        BufferedImage atlas = ImageIO.read(new File(a[0], hull + ".png"));
        List<double[]> mesh = new ArrayList<>();
        for (String line : Files.readAllLines(Path.of(a[0], hull + ".mesh"))) {
            mesh.add(java.util.Arrays.stream(line.split(" ")).mapToDouble(Double::parseDouble).toArray());
        }
        List<Frame> ships = new ArrayList<>();
        List<Shot> shots = new ArrayList<>();
        double sea = Double.parseDouble(System.getProperty("off", "150"));
        for (int i = 0; i < BusterRules.SHIPS; i++) {
            double side = i == 0 ? -1.0 : 1.0;
            double[] p = place(plan, side * Double.parseDouble(System.getProperty("apart", "44")) + "," + (sea + 6 * i) + ",0", 0.0);
            double[] q = place(plan, side * 60 + "," + (sea + 6 * i) + ",0", 0.0);
            Frame f = new Frame();
            f.set(p[0], SEA - 0.1, p[2], Math.atan2(-(p[0] - q[0]), p[2] - q[2]));
            ships.add(f);
            double[] mid = new double[3];
            f.toLocal(plan.midX, SEA + 20.0, plan.midZ, mid);
            List<ShipType.Gun> bear = type.guns.stream().filter(g -> g.forward()[0] * mid[0] > 0.5).limit(BusterRules.CREW - 1).toList();
            Random r = new Random(5 + i);
            for (int g = 0; g < bear.size(); g++) {
                double[] aim = new double[2];
                double[] pos = new double[3];
                double[] dir = new double[3];
                double[] from = new double[3];
                double[] way = new double[3];
                GunAim.aim(bear.get(g), mid[0], 100.0, mid[2], aim);
                GunAim.muzzle(type, bear.get(g), bear.get(g).muzzles().get(0), Math.toRadians(aim[0]), Math.toRadians(aim[1]), 0.0, pos, dir);
                f.toWorld(pos[0], pos[1], pos[2], from);
                f.vecToWorld(dir[0], dir[1], dir[2], way);
                for (int t = -60 + g * 8 + i * 5; t < span[1]; t += BusterRules.RELOAD + r.nextInt(6)) {
                    shots.add(new Shot(t, from.clone(), way.clone()));
                }
            }
        }

        // the shells, round the square
        List<Shell> shells = new ArrayList<>();
        Random r = new Random(Long.getLong("roll", 3L));
        double owed = 0.0;
        for (int t = -70; t < span[1]; t++) {
            owed += BusterRules.rate(1, 1.0);
            if (owed < 1.0) {
                continue;
            }
            owed -= 1.0;
            double[] off = BusterRules.falls(r.nextDouble(), r.nextDouble(), 200L);
            double x = plan.midX + off[0];
            double z = plan.midZ + off[1];
            if (x < x0 + 1 || x > x1 - 1 || z < z0 + 1 || z > z1 - 1) {
                continue;
            }
            double y = made.ground((int) Math.floor(x), (int) Math.floor(z), (yy, s) -> made.kind(s) == Plot.LEAVES) + 1.0;
            if (y < SEA) {
                continue;
            }
            Frame from = ships.get(shells.size() & 1);
            double far = Math.hypot(from.x - x, from.z - z);
            double[] p = {x + (from.x - x) / far * BusterRules.ACROSS, y + BusterRules.HIGH, z + (from.z - z) / far * BusterRules.ACROSS};
            double[] go = BusterRules.thrown(x - p[0], y - p[1], z - p[2]);
            List<double[]> way = new ArrayList<>();
            for (int k = 0; k < BusterRules.FALLS + 4; k++) {
                way.add(new double[] {p[0], p[1], p[2], go[0], go[1], go[2]});
                String s = made.at((int) Math.floor(p[0]), (int) Math.floor(p[1]), (int) Math.floor(p[2]));
                if (k > 3 && (p[1] <= y || !s.equals("minecraft:air") && made.kind(s) != Plot.LEAVES)) {
                    break;
                }
                for (int c = 0; c < 3; c++) {
                    p[c] += go[c];
                    go[c] *= FleetShot.DRAG;
                }
                go[1] -= FleetShot.GRAVITY;
            }
            double[] end = way.get(way.size() - 1);
            shells.add(new Shell(t, way, new double[] {end[0], Math.max(y, end[1]), end[2]}));
        }

        int n = 0;
        for (int t = span[0]; t <= span[1]; t += span[2]) {
            People.Canvas to = new People.Canvas(w, h, over);
            to.aim(eye, at, fov);
            sea(to, town, v.deep, t);
            for (Frame f : ships) {
                double[] c = new double[3];
                for (double[] q : mesh) {
                    double[][] p = new double[4][];
                    double[][] uv = new double[4][];
                    for (int i = 0; i < 4; i++) {
                        f.toWorld(q[i * 5], q[i * 5 + 1], q[i * 5 + 2], c);
                        p[i] = c.clone();
                        p[i][1] = Math.max(p[i][1], SEA - 0.05);
                        uv[i] = new double[] {q[i * 5 + 3], q[i * 5 + 4]};
                    }
                    to.quad(p, uv, atlas, 0xFFFFFF, true);
                }
            }
            effects(to, eye, shots, shells, t);
            ImageIO.write(to.image(), "png", new File(a[1], String.format("%04d.png", n++)));
        }
    }

    private static double[] place(TownPlan plan, String of, double level) {
        double[] p = java.util.Arrays.stream(of.split(",")).mapToDouble(Double::parseDouble).toArray();
        return new double[] {plan.midX + OldWorld.turnX(plan.turn, 0, 0) + turned(plan.turn, p[0], p[1], true), level + p[2], plan.midZ + turned(plan.turn, p[0], p[1], false)};
    }

    private static double turned(int turn, double x, double z, boolean first) {
        int one = 1000;
        double ax = (first ? OldWorld.turnX(turn, one, 0) : OldWorld.turnZ(turn, one, 0)) / (double) one;
        double az = (first ? OldWorld.turnX(turn, 0, one) : OldWorld.turnZ(turn, 0, one)) / (double) one;
        return Math.rint(ax) * x + Math.rint(az) * z;
    }

    /** The town as it was drawn, and the open sea to the horizon where nothing of it is. */
    private static void sea(People.Canvas to, BufferedImage town, float[] deep, int t) {
        for (int j = 0; j < to.h; j++) {
            for (int i = 0; i < to.w; i++) {
                double sx = (i + 0.5 - to.w * 0.5) / to.focal;
                double sy = (to.h * 0.5 - j - 0.5) / to.focal;
                double dy = to.ahead[1] + to.right[1] * sx + to.up[1] * sy;
                double z = dy < -1.0E-4 ? (SEA - 0.1 - to.eye[1]) / dy : 1.0E9;
                int rgb = town.getRGB(i, j);
                double d = deep[i + to.w * j];
                double[] c = {rgb >> 16 & 255, rgb >> 8 & 255, rgb & 255};
                if (z < d || to.eye[1] + dy * d < SEA + 0.1 && dy < -1.0E-4) {
                    double x = to.eye[0] + (to.ahead[0] + to.right[0] * sx + to.up[0] * sy) * z;
                    double y = to.eye[2] + (to.ahead[2] + to.right[2] * sx + to.up[2] * sy) * z;
                    double near = Math.max(0.0, 1.0 - z / 260.0);
                    double k = 0.95 + near * (0.05 * Math.sin(x * 0.42 + y * 0.27 + t * 0.09) + 0.04 * Math.sin(x * 0.17 - y * 0.5 + t * 0.05));
                    double fog = Math.min(0.85, Math.max(0.0, (z - 120.0) / 900.0));
                    double[] water = {54 * k, 112 * k, 176 * k};
                    double[] sky = {190, 214, 240};
                    for (int m = 0; m < 3; m++) {
                        c[m] = water[m] * (1 - fog) + sky[m] * fog;
                    }
                    d = z;
                }
                for (int m = 0; m < 3; m++) {
                    to.rgb[(j * to.w + i) * 3 + m] = c[m];
                }
                to.depth[j * to.w + i] = d;
            }
        }
    }

    private static void effects(People.Canvas to, double[] eye, List<Shot> shots, List<Shell> shells, int t) {
        List<double[]> quads = new ArrayList<>();
        List<int[]> colours = new ArrayList<>();
        FireMesh.Sink sink = (xyz, argb) -> {
            quads.add(xyz.clone());
            colours.add(argb.clone());
        };
        for (int i = 0; i < shots.size(); i++) {
            Shot s = shots.get(i);
            int age = t - s.at;
            Random r = new Random(i * 91L + 7);
            if (age >= 0 && age < 46) { // (Minecraft's own smoke, in squares)
                for (int k = 0; k < 16; k++) {
                    double u = 0.4 + r.nextDouble() * 3.0 + age * 0.03;
                    square(to, s.from[0] + s.dir[0] * u + (r.nextDouble() - 0.5) * (0.6 + age * 0.05), s.from[1] + s.dir[1] * u + age * 0.02 + (r.nextDouble() - 0.5),
                        s.from[2] + s.dir[2] * u + (r.nextDouble() - 0.5) * (0.6 + age * 0.05), 0.5 + age * 0.02, age < 3 ? 0xFFD27A : 0xD9D6D0, 0.75 * (1.0 - age / 46.0));
                }
            }
            if (age >= 0 && age < BusterRules.CLIMBS) {
                double flat = Math.hypot(s.dir[0], s.dir[2]);
                double lob = Math.toRadians(com.hexhaki.piece.landing.BlockadeRules.LOB);
                double[] p = s.from.clone();
                double[] go = {s.dir[0] / flat * Math.cos(lob) * BusterRules.CHARGE, Math.sin(lob) * BusterRules.CHARGE, s.dir[2] / flat * Math.cos(lob) * BusterRules.CHARGE};
                for (int k = 0; k < age; k++) {
                    for (int c = 0; c < 3; c++) {
                        p[c] += go[c];
                        go[c] *= FleetShot.DRAG;
                    }
                    go[1] -= FleetShot.GRAVITY;
                }
                square(to, p[0], p[1], p[2], 0.2, 0x23252B, 1.0);
            }
        }
        int bursts = 0;
        for (Shell s : shells) {
            int since = t - s.at - (s.way.size() - 1);
            bursts += since >= 0 && since < BusterArt.LASTS ? 1 : 0;
        }
        FireMesh.quality = BusterArt.detail(1.0, bursts);
        for (int i = 0; i < shells.size(); i++) {
            Shell s = shells.get(i);
            int age = t - s.at;
            if (age >= 0 && age < s.way.size() - 1) {
                double[] p = s.way.get(age);
                square(to, p[0], p[1], p[2], 0.4, 0x2A2624, 1.0);
                BusterArt.falling(sink, p[0] - eye[0], p[1] - eye[1], p[2] - eye[2], p[3], p[4], p[5], t, i * 37 + 5);
            } else if (age >= s.way.size() - 1) {
                BusterArt.burst(sink, s.last[0] - eye[0], s.last[1] - eye[1], s.last[2] - eye[2], age - (s.way.size() - 1), t, i * 37 + 5);
            }
        }
        System.out.println(t + ": " + quads.size() + " faces");
        Integer[] order = new Integer[quads.size()];
        double[] far = new double[order.length];
        for (int i = 0; i < order.length; i++) {
            order[i] = i;
            double[] q = quads.get(i);
            for (int k = 0; k < 4; k++) {
                far[i] += q[k * 3] * q[k * 3] + q[k * 3 + 1] * q[k * 3 + 1] + q[k * 3 + 2] * q[k * 3 + 2];
            }
        }
        java.util.Arrays.sort(order, (x, y) -> Double.compare(far[y], far[x]));
        for (int i : order) {
            ReleaseShots.soft(to, quads.get(i), colours.get(i), eye);
        }
        to.alpha = 1.0;
    }

    private static void square(People.Canvas to, double x, double y, double z, double size, int rgb, double alpha) {
        if (alpha <= 0.02) {
            return;
        }
        to.alpha = Math.min(1.0, alpha);
        double[][] p = new double[4][];
        for (int i = 0; i < 4; i++) {
            double a = i == 0 || i == 3 ? -size : size;
            double b = i < 2 ? -size : size;
            p[i] = new double[] {x + to.right[0] * a + to.up[0] * b, y + to.right[1] * a + to.up[1] * b, z + to.right[2] * a + to.up[2] * b};
        }
        to.quad(p, null, null, rgb, false);
        to.alpha = 1.0;
    }
}
