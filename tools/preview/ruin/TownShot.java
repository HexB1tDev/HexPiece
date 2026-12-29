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
import com.hexhaki.piece.ruin.*;
import com.hexhaki.piece.town.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.*;
import javax.imageio.ImageIO;

/**
 * A whole town on an island made up for it, by the works that put it up in the game (town/TownWork): TownShot SEED OUT "yaw,pitch,size,x,z[,height] ..." (x, z from the middle of the
 * square towards its side and towards the sea; size: how far off it is seen, 0: from there, through somebody's eyes). -Drise=10 -Dweather=GREEN|SAND|SNOW -Dpx=1400 -Dshore=190 -Dplan=true (from above, plain)
 */
public class TownShot {
    static OldWorld.Land island(long seed, double rise, double shore) {
        return (x, z) -> {
            double a = Math.atan2(z, x);
            double r = Math.hypot(x, z);
            double coast = shore * (1.0 + 0.16 * Math.sin(a * 3 + seed) + 0.1 * Math.sin(a * 5 + seed * 1.7)) + 9.0 * Grain.soft(seed + 1, x / 19.0, 0, z / 19.0);
            double in = coast - r;
            double hill = rise * (0.9 * Grain.soft(seed + 2, x / 61.0, 0, z / 61.0) + 0.35 * Grain.soft(seed + 3, x / 23.0, 0, z / 23.0));
            double land = 64.0 + Math.min(1.0, in / 90.0) * (9.0 + hill) + 0.7 * Grain.soft(seed + 4, x / 9.0, 0, z / 9.0);
            return (int) Math.floor(in > 0 ? Math.max(63.3, land) : Math.max(38.0, 63.0 + in * 0.42 + 1.5 * Grain.soft(seed + 5, x / 14.0, 0, z / 14.0)));
        };
    }

    /** The made land as a board's place is looked for on it. */
    static BoardSpot.Land ground(MadeLand w) {
        return new BoardSpot.Land() {
            private String at(int x, int y, int z) { return w.at(x, y, z).replaceAll("\\[.*", "").replace("minecraft:", ""); }
            private boolean leaf(String s) { return s.endsWith("leaves"); }
            public boolean open(int x, int y, int z) { String s = at(x, y, z); return s.equals("air") || s.endsWith("grass") || s.equals("fern") || s.endsWith("carpet") || s.equals("snow") || s.equals("poppy") || s.equals("dandelion") || s.equals("cornflower") || s.equals("azure_bluet"); }
            public int top(int x, int z) { int y = 125; while (y > 40 && (open(x, y, z) || leaf(at(x, y, z)))) y--; return y + 1; }
            public boolean firm(int x, int y, int z) { String s = at(x, y, z); return !open(x, y, z) && !leaf(s) && !s.equals("water") && !s.contains("stairs") && !s.contains("slab") && !s.contains("fence") && !s.contains("wall"); }
            public boolean door(int x, int y, int z) { return at(x, y, z).endsWith("_door"); }
        };
    }

    public static void main(String[] a) throws Exception {
        Vox.c("birch_log", 216, 215, 210); Vox.c("birch_leaves", 108, 140, 72); Vox.c("spruce_leaves", 62, 98, 62); Vox.c("snow snow_block", 246, 250, 252);
        long seed = Long.parseLong(a[0]);
        double shore = Double.parseDouble(System.getProperty("shore", "190"));
        OldWorld.Land land = island(seed, Double.parseDouble(System.getProperty("rise", "10")), shore);
        long t0 = System.nanoTime();
        TownPlan plan = new TownPlan(seed, 0, 0, land);
        long t1 = System.nanoTime();
        int x0 = Math.min(plan.midX - 100, plan.harbour == null ? 0 : plan.harbour[0] - 70), z0 = Math.min(plan.midZ - 100, plan.harbour == null ? 0 : plan.harbour[1] - 70);
        int x1 = Math.max(plan.midX + 100, plan.harbour == null ? 0 : plan.harbour[0] + 70), z1 = Math.max(plan.midZ + 100, plan.harbour == null ? 0 : plan.harbour[1] + 70);
        MadeLand w = new MadeLand(seed, x0, 36, z0, x1 - x0 + 1, 90, z1 - z0 + 1, 0, Weather.valueOf(System.getProperty("weather", "GREEN")), Double.parseDouble(System.getProperty("woods", "0.009")), land);
        Surroundings<String> about = new Surroundings<>(w, (x, y, z) -> false, (x, z, name) -> false, seed);
        for (int x = plan.midX - 80; x < plan.midX + 80; x += 2) for (int z = plan.midZ - 80; z < plan.midZ + 80; z += 2) about.look(x, z);
        TownWork<String> work = new TownWork<>(w, plan, TownWork.Old.NONE, about);
        long t2 = System.nanoTime();
        int n = 0;
        for (int x = x0; x <= x1; x++) for (int z = z0; z <= z1; z++) n += work.column(x, z) ? 1 : 0;
        w.withered();
        long t3 = System.nanoTime();
        Map<String, Integer> has = new TreeMap<>();
        for (TownPlan.Lot l : plan.lots) has.merge(l.what, 1, Integer::sum);
        System.out.printf("%s level %d turn %d mid %d %d harbour %s: plan %d ms, %d columns in %d ms, %s%n", plan.look, plan.level(plan.midX, plan.midZ), plan.turn, plan.midX, plan.midZ, Arrays.toString(plan.harbour), (t1 - t0) / 1000000, n, (t3 - t2) / 1000000, has);
        Vox v = new Vox(x0, 40, z0, x1, 125, z1);
        for (int x = x0; x <= x1; x++) for (int z = z0; z <= z1; z++) for (int y = 40; y < 126; y++) { String s = w.at(x, y, z); if (!s.equals("minecraft:air")) v.set(x, y, z, s); }
        BoardSpot.Spot spot = Boolean.getBoolean("board") ? BoardSpot.on(ground(w), plan) : null;
        System.out.println("board " + spot);
        int k = 0, px = Integer.getInteger("px", 1400);
        for (String shot : a[2].split(" +")) {
            double[] p = Arrays.stream(shot.split(",")).mapToDouble(Double::parseDouble).toArray();
            boolean by = p.length > 6 && plan.harbour != null;
            int turn = by ? plan.harbour[2] : plan.turn;
            double cx = (by ? plan.harbour[0] : plan.midX) + OldWorld.turnX(turn, (int) p[3], (int) p[4]), cz = (by ? plan.harbour[1] : plan.midZ) + OldWorld.turnZ(turn, (int) p[3], (int) p[4]);
            double cy = p.length > 5 && p[5] > 0 ? p[5] : plan.level(plan.midX, plan.midZ) + 6;
            if (p[2] < 1.0) cy = w.ground((int) Math.floor(cx), (int) Math.floor(cz), (y, q) -> w.kind(q) == Plot.LEAVES) + 2.8; // through somebody's eyes
            double yaw = p[0] + 90.0 * turn;
            if (spot != null && p[3] == 999) { // before the board itself, wherever it is
                cx = spot.x() + 0.5;
                cy = spot.y() + 1.8;
                cz = spot.z() + 0.5;
                yaw = p[0] - 90.0 * spot.facing();
            }
            int py = px * 9 / 16;
            double fov = p[2] < 1.0 ? 66 : 50;
            v.deep = spot == null ? null : new float[px * py];
            if (v.deep != null) Arrays.fill(v.deep, Float.MAX_VALUE);
            BufferedImage im = v.draw(px, py, yaw, p[1], p[2], new double[] {cx, cy, cz}, fov);
            if (spot != null) { // the quest board among the houses
                Small d = new Small(px, py, 0).look(new double[] {cx, cy, cz}, p[2], yaw, p[1], fov);
                d.light = 1.0;
                im.getRGB(0, 0, px, py, d.rgb, 0, px);
                System.arraycopy(v.deep, 0, d.deep, 0, v.deep.length);
                BoardArt.draw(spot.facing(), 0.0, d.out(new double[] {1, 0, 0, spot.x() + 0.5, 0, 1, 0, spot.y(), 0, 0, 1, spot.z() + 0.5}));
                d.glow();
                im = d.image();
            }
            ImageIO.write(im, "png", new File(a[1] + "-" + k++ + ".png"));
        }
    }
}
