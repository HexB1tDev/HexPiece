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
import com.hexhaki.piece.family.Landfall;
import com.hexhaki.piece.fleet.DeckNav;
import com.hexhaki.piece.fleet.Frame;
import com.hexhaki.piece.fleet.ShipType;
import com.hexhaki.piece.fleet.ShipTypes;
import com.hexhaki.piece.npc.Gesture;
import com.hexhaki.piece.npc.GesturePose;
import com.hexhaki.piece.npc.Walk;
import com.hexhaki.piece.ui.SpeechBubble;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.function.IntPredicate;
import javax.imageio.ImageIO;

/**
 * Land called out from a ship's deck (family/Landfall, fleet/Lookout) as the captain beside them sees it: {@code HailShots MESHES OUT/ WxH
 * HULL LOOK OFF FROM-TO:STEP LINE1 LINE2}: OFF how far to starboard of her bow the island lies (degrees), LINE1 the shout, LINE2 what
 * land it is. MESHES: the folder tools/preview/landing_mesh.py wrote.
 */
public final class HailShots {
    private static final double SEA = 63.0;
    /** They come running, turn to it, and call. */
    private static final int RUNS = 20;
    private static final int CALLS = 27;
    private static final double AWAY = 186.0;

    private HailShots() {
    }

    public static void main(String[] args) throws Exception {
        String[] size = args[2].split("x");
        int w = Integer.parseInt(size[0]);
        int h = Integer.parseInt(size[1]);
        String hull = args[3];
        double off = Math.toRadians(Double.parseDouble(args[5]));
        int[] span = java.util.Arrays.stream(args[6].split("[-:]")).mapToInt(Integer::parseInt).toArray();
        ShipType bare = ShipTypes.get(hull);
        ShipType type = ShipTypes.fitted(bare, bare.slots.stream().map(ShipType.Slot::socket).toList());
        BufferedImage atlas = ImageIO.read(new File(args[0], hull + ".png"));
        List<double[]> mesh = new ArrayList<>();
        for (String line : Files.readAllLines(Path.of(args[0], hull + ".mesh"))) {
            mesh.add(java.util.Arrays.stream(line.split(" ")).mapToDouble(Double::parseDouble).toArray());
        }
        DeckNav nav = DeckNav.of(type);
        while (nav == null) { // (built off to the side)
            Thread.sleep(50);
            nav = DeckNav.of(type);
        }
        DeckNav decks = nav;
        double dx = Math.sin(off);
        double dz = -Math.cos(off);
        ShipType.Point helm = type.points.get("helm_control");
        java.lang.reflect.Method spot = Class.forName("com.hexhaki.piece.fleet.Lookout").getDeclaredMethod("spot", ShipType.class, DeckNav.class, double.class, int.class,
            double.class, double.class, IntPredicate.class, java.util.Random.class);
        spot.setAccessible(true);
        int at = (Integer) spot.invoke(null, type, nav, type.deckY, nav.nearest(helm.x(), helm.y(), helm.z(), 3.0), dx, dz, (IntPredicate) n -> false, new java.util.Random(4));
        System.out.println("stands at " + nav.nx[at] + " " + nav.ny[at] + " " + nav.nz[at] + ", land " + Landfall.where(dx, dz));
        new File(args[1]).mkdirs();
        ExecutorService pool = Executors.newFixedThreadPool(3);
        List<Future<BufferedImage>> shots = new ArrayList<>();
        for (int t = span[0]; t <= span[1]; t += span[2]) {
            int now = t;
            shots.add(pool.submit((Callable<BufferedImage>) () -> draw(now, w, h, type, atlas, mesh, new double[] {decks.nx[at], decks.ny[at], decks.nz[at]}, dx, dz, args[4], args[7], args[8])));
        }
        pool.shutdown();
        for (int i = 0; i < shots.size(); i++) {
            ImageIO.write(shots.get(i).get(), "png", new File(args[1], String.format("f%04d.png", i)));
        }
    }

    private static BufferedImage draw(int t, int w, int h, ShipType type, BufferedImage atlas, List<double[]> mesh, double[] spot, double dx, double dz, String look,
        String shout, String named) throws Exception {
        Frame frame = new Frame();
        frame.set(0.0, SEA - 0.1 + 0.05 * Math.sin(t * 0.06), 0.35 * t, 0.0);
        double[] s = new double[3];
        double[] d = new double[3];
        frame.toWorld(spot[0], spot[1], spot[2], s);
        frame.vecToWorld(dx, 0.0, dz, d);
        // the land stands still in the world, she comes on
        Frame first = new Frame();
        first.set(0.0, SEA - 0.1, 0.0, 0.0);
        double[] land = new double[3];
        first.toWorld(spot[0] + dx * AWAY, 0.0, spot[2] + dz * AWAY, land);
        People.Canvas to = new People.Canvas(w, h, 2);
        to.sky(0x6FAEE4, 0xDCEFF7);
        double sideX = -d[2]; // (to the right of one who faces it)
        double sideZ = d[0];
        double k0 = dx < 0.0 ? 1.0 : -1.0; // (the captain inboard of them)
        double[] eye = {s[0] - d[0] * 2.5 + sideX * 2.3 * k0, s[1] + 1.62, s[2] - d[2] * 2.5 + sideZ * 2.3 * k0};
        to.aim(eye, new double[] {eye[0] + d[0] * 0.95 - sideX * 0.33 * k0, eye[1] - 0.02, eye[2] + d[2] * 0.95 - sideZ * 0.33 * k0}, 62);
        for (int gx = -34; gx < 34; gx++) {
            for (int gz = -34; gz < 34; gz++) {
                double r = Math.hypot(gx + 0.5, gz + 0.5) / 34.0;
                double top = 9.0 * Math.max(0.0, 1.0 - r * r) * (0.75 + 0.35 * Math.sin(gx * 0.31 + 1.0) * Math.cos(gz * 0.27));
                if (top <= 0.4) {
                    continue;
                }
                double y = SEA + Math.floor(top * 1.6);
                double x0 = land[0] + gx * 2.0;
                double z0 = land[2] + gz * 2.0;
                int rgb = haze(y > SEA + 2 ? shade(0x74A64C, (gx * 7349 ^ gz * 9151) >>> 3 & 7) : 0xE4D7A0, 0.25);
                int wall = haze(y > SEA + 2 ? 0x8A7A55 : 0xCFC08C, 0.25);
                to.quad(new double[][] {{x0, y, z0}, {x0 + 2, y, z0}, {x0 + 2, y, z0 + 2}, {x0, y, z0 + 2}}, null, null, rgb, false);
                to.quad(new double[][] {{x0, SEA - 1, z0}, {x0, y, z0}, {x0 + 2, y, z0}, {x0 + 2, SEA - 1, z0}}, null, null, wall, false);
                to.quad(new double[][] {{x0, SEA - 1, z0}, {x0, y, z0}, {x0, y, z0 + 2}, {x0, SEA - 1, z0 + 2}}, null, null, wall, false);
                if (y > SEA + 4 && ((gx * 31 + gz * 17) & 15) == 0) {
                    box(to, x0 + 1, y + 2.0, z0 + 1, 0.5, 2.0, haze(0x6B4F2E, 0.25));
                    box(to, x0 + 1, y + 5.4, z0 + 1, 2.4, 1.8, haze(0x4E8A3C, 0.25));
                }
            }
        }
        double[] c = new double[3];
        for (double[] q : mesh) {
            double[][] p = new double[4][];
            double[][] uv = new double[4][];
            for (int i = 0; i < 4; i++) {
                frame.toWorld(q[i * 5], q[i * 5 + 1], q[i * 5 + 2], c);
                p[i] = c.clone();
                uv[i] = new double[] {q[i * 5 + 3], q[i * 5 + 4]};
            }
            to.quad(p, uv, atlas, 0xFFFFFF, true);
        }
        People.Body b = PeopleShots.body(look);
        double left = Math.max(0.0, 1.0 - t / (double) RUNS) * 3.4;
        double[] from = new double[3];
        // (from aft along her deck)
        frame.toWorld(spot[0], spot[1], spot[2] + left * 0.75, from);
        b.x = from[0];
        b.y = from[1];
        b.z = from[2];
        double run = 0.0;
        double to2 = Math.toDegrees(Math.atan2(-d[0], d[2]));
        double turn = ((to2 - run) % 360.0 + 540.0) % 360.0 - 180.0;
        b.yaw = t < RUNS ? run : run + Math.signum(turn) * Math.min(Math.abs(turn), (t - RUNS + 1) * 12.0);
        int into = t - CALLS;
        if (into >= Gesture.CALLS && into < Gesture.NAMED) { // round to the captain (the eye), and back
            double me = Math.toDegrees(Math.atan2(b.x - eye[0], eye[2] - b.z));
            double way = ((me - to2) % 360.0 + 540.0) % 360.0 - 180.0;
            double gone = into < Gesture.CALLED ? Math.min(Math.abs(way), (into - Gesture.CALLS + 1) * 12.0)
                : Math.max(0.0, Math.abs(way) - (into - Gesture.CALLED + 1) * 12.0);
            b.yaw = to2 + Math.signum(way) * gone;
        }
        b.swing = t < RUNS ? t * 0.85F : 0.0F;
        b.amount = t < RUNS ? 0.8F : 0.0F;
        if (t >= CALLS && t < CALLS + Gesture.HAIL.ticks) {
            b.pose = GesturePose.pose(Gesture.HAIL, t - CALLS, b.woman);
        }
        b.draw(to);
        to.alpha = 0.78;
        int cx = (int) Math.floor(s[0] / 4.0) * 4;
        int cz = (int) Math.floor(s[2] / 4.0) * 4;
        for (int x = cx - 260; x < cx + 260; x += 4) {
            for (int z = cz - 260; z < cz + 260; z += 4) {
                double hz = Math.min(0.55, Math.hypot(x - s[0], z - s[2]) / 420.0);
                int n = (int) (3.5 + 3.5 * Math.sin(x * 0.45 + z * 0.3 + t * 0.09));
                double lx = -(x + 2.0 - frame.x);
                double lz = -(z + 2.0 - frame.z);
                if (Math.abs(lx) < type.halfWidth(lz, 0.0) + 1.5 && lz > type.minZ - 2 && lz < type.maxZ + 2) {
                    continue; // (her water mask)
                }
                to.quad(new double[][] {{x, SEA - 0.1, z}, {x + 4, SEA - 0.1, z}, {x + 4, SEA - 0.1, z + 4}, {x, SEA - 0.1, z + 4}}, null, null, haze(shade(0x3F7FC4, n), hz), false);
            }
        }
        to.alpha = 1.0;
        BufferedImage image = to.image();
        double[] over = {b.x, b.y + (b.woman ? 1.95 : 2.1) + 0.12, b.z};
        int age = t - CALLS;
        if (age >= 0) {
            boolean second = age >= Gesture.NAMED;
            String text = second ? named : shout;
            int since = second ? age - Gesture.NAMED : age;
            if (since < SpeechBubble.ticks(text)) {
                double[] v = {over[0] - eye[0], over[1] - eye[1], over[2] - eye[2]};
                double ahead = v[0] * to.ahead[0] + v[1] * to.ahead[1] + v[2] * to.ahead[2];
                double focal = image.getHeight() * 0.5 / Math.tan(Math.toRadians(62) * 0.5);
                double px = image.getWidth() * 0.5 + (v[0] * to.right[0] + v[1] * to.right[1] + v[2] * to.right[2]) / ahead * focal;
                double py = image.getHeight() * 0.5 - (v[0] * to.up[0] + v[1] * to.up[1] + v[2] * to.up[2]) / ahead * focal;
                Graphics2D g = image.createGraphics();
                synchronized (HailShots.class) {
                    PosterShots.g2 = g;
                    g.translate(px, py);
                    double k = 0.025 * focal / ahead;
                    g.scale(k, k);
                    BubblePreview.draw(g, text, 0, 0, 1, SpeechBubble.pop(since));
                }
                g.dispose();
            }
        }
        return image;
    }

    private static void box(People.Canvas to, double x, double y, double z, double r, double up, int rgb) {
        for (int k = 0; k < 4; k++) {
            double a = Math.PI / 2.0 * k;
            double ax = Math.round(Math.cos(a));
            double az = Math.round(Math.sin(a));
            to.quad(new double[][] {{x + ax * r - az * r, y - up, z + az * r + ax * r}, {x + ax * r - az * r, y + up, z + az * r + ax * r},
                {x + ax * r + az * r, y + up, z + az * r - ax * r}, {x + ax * r + az * r, y - up, z + az * r - ax * r}}, null, null, shade(rgb, k * 2), false);
        }
        to.quad(new double[][] {{x - r, y + up, z - r}, {x + r, y + up, z - r}, {x + r, y + up, z + r}, {x - r, y + up, z + r}}, null, null, rgb, false);
    }

    private static int shade(int rgb, int n) {
        double k = 0.94 + n * 0.0085;
        return (int) ((rgb >> 16 & 255) * k) << 16 | (int) ((rgb >> 8 & 255) * k) << 8 | (int) ((rgb & 255) * k);
    }

    private static int haze(int rgb, double k) {
        int out = 0;
        for (int i = 16; i >= 0; i -= 8) {
            out |= (int) ((rgb >> i & 255) * (1.0 - k) + (0xDCEFF7 >> i & 255) * k) << i;
        }
        return out;
    }
}
