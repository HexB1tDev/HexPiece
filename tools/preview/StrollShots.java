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
import com.hexhaki.piece.family.Stroll;
import com.hexhaki.piece.npc.Child;
import com.hexhaki.piece.npc.CivilianRules;
import com.hexhaki.piece.npc.ShipLines;
import com.hexhaki.piece.ruin.Carving;
import com.hexhaki.piece.ruin.Find;
import com.hexhaki.piece.ruin.Groundwork;
import com.hexhaki.piece.ruin.OldWorld;
import com.hexhaki.piece.ruin.Weather;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import javax.imageio.ImageIO;

/**
 * A family out walking with their player (family/Stroll played as server/Ashore carries it out, the words of talk/ashore.txt), over made land up
 * to a find of the old world: {@code StrollShots OUT/ WxH FROM-TO:STEP FIND [SEED]}.
 */
public final class StrollShots {
    private static final int WALKS = 210;

    static final class One {
        Stroll.Pace pace;
        int place;
        int id;
        double speed;
        Kid kid;
        String look;
        double x;
        double y;
        double z;
        double yaw;
        double swing;
        double amount;
        double[] went;
        long next;
        boolean stopped;
        String says = "";
        int until;
    }

    private StrollShots() {
    }

    public static void main(String[] args) throws Exception {
        String[] size = args[1].split("x");
        String[] span = args[2].split("[-:]");
        int w = Integer.parseInt(size[0]);
        int h = Integer.parseInt(size[1]);
        long seed = args.length > 4 ? Long.parseLong(args[4]) : 11L;
        Find find = Find.of(args[3]);
        Carving c = find.carve(seed);
        MadeLand land = MadeLand.under(c, seed, Double.parseDouble(System.getProperty("rise", "4")), Weather.GREEN, 0.006, 52);
        OldWorld.Site site = land.site(find, c);
        land.work(Groundwork.What.RAISED, c, site);
        double ex = c.x0 + c.nx / 2.0;
        double ez = c.z0 + c.nz + 5.0;
        double sx = ex + 15.0;
        double sz = ez + 41.0;
        for (double k = -0.35; k <= 1.0; k += 0.02) {
            fells(land, sx + (ex - sx) * k, sz + (ez - sz) * k, 7);
        }
        Vox.c("birch_log", 216, 215, 210);
        Vox.c("birch_leaves", 108, 140, 72);
        Vox vox = Lie.drawn(land, 56);
        One player = one(null, "pirate_2", sx, sz, 0.0);
        One love = one(Stroll.Pace.GROWN, "civilian_12", sx + 1.8, sz, CivilianRules.SPEED);
        One big = one(Stroll.Pace.CHILD, null, sx, sz + 1.6, Child.SPEED);
        big.kid = new Kid(7, 6.5);
        One small = one(Stroll.Pace.TODDLER, null, sx + 1.4, sz + 1.8, Child.SPEED);
        small.kid = new Kid(2, 3.4);
        small.place = 1;
        List<One> own = List.of(love, big, small);
        int id = 1;
        while (!(Stroll.runs(id, 45) && !Stroll.runs(id, 34))) {
            id++;
        }
        love.id = 77;
        big.id = id;
        small.id = 91;
        ShipLines lines;
        try (var in = new java.io.FileInputStream("src/main/resources" + ShipLines.ASHORE)) {
            lines = ShipLines.read(in);
        }
        double vx = 0.0;
        double vz = 0.0;
        double front = Math.toDegrees(Math.atan2(sx - ex, ez - sz));
        double yaw = front;
        double[] eye = null;
        double[] at = null;
        player.yaw = front;
        own.forEach(o -> o.yaw = player.yaw);
        int moved = 0;
        new File(args[0]).mkdirs();
        int n = 0;
        for (int now = 0; now <= Integer.parseInt(span[1]); now++) {
            double left = Math.hypot(ex - player.x, ez - player.z);
            double bend = Math.toDegrees(Math.atan2(player.x - ex, ez - player.z)) + Math.sin(now * 0.035) * 22.0 * Math.min(1.0, left / 20.0);
            double dx = 0.0;
            double dz = 0.0;
            if (now < WALKS && left > 0.4) {
                yaw += Math.max(-4.0, Math.min(4.0, Math.IEEEremainder(bend - yaw, 360.0)));
                dx = -Math.sin(Math.toRadians(yaw)) * 0.2158;
                dz = Math.cos(Math.toRadians(yaw)) * 0.2158;
            }
            goes(player, player.x + dx, player.z + dz, land);
            player.yaw = yaw;
            vx += (dx - vx) * 0.25;
            vz += (dz - vz) * 0.25;
            front = Stroll.front(front, vx, vz);
            double speed = Math.hypot(vx, vz);
            moved = speed >= Stroll.WALKS ? now : moved;
            boolean walking = now - moved < Stroll.STANDS;
            for (int i = 0; i < own.size(); i++) {
                One o = own.get(i);
                boolean goes = o.pace == Stroll.Pace.CHILD && speed >= Stroll.WALKS;
                double r = Math.toRadians(front);
                double ahead = -(o.x - player.x) * Math.sin(r) + (o.z - player.z) * Math.cos(r);
                boolean stays = walking && goes && Stroll.lets(o.id, now, ahead);
                double[] spot = walking ? Stroll.walks(player.x, player.z, vx, vz, front, o.pace, o.place, goes && Stroll.runs(o.id, now))
                    : Stroll.stands(player.x, player.z, front, o.pace, i, own.size(), o.id, now);
                double off = Math.hypot(spot[0] - o.x, spot[1] - o.z);
                if (stays || off < (o.went == null ? 1.5 : 0.8) && speed < Stroll.WALKS) {
                    o.went = null;
                    o.amount *= 0.6;
                    int looks = stays ? 0 : Stroll.looks(o.id, now);
                    One other = looks == 1 ? own.get((i + 1) % own.size()) : player;
                    if (looks == 2) {
                        turns(o, o.x * 2 - player.x, o.z * 2 - player.z, 8.0);
                    } else {
                        turns(o, other.x, other.z, 8.0);
                    }
                    continue;
                }
                if (now >= o.next && (o.went == null || Math.hypot(o.went[0] - spot[0], o.went[1] - spot[1]) > 1.0 || Math.hypot(o.went[0] - o.x, o.went[1] - o.z) < 0.3)) {
                    o.went = spot;
                    o.next = now + Stroll.searches(off, walking);
                    o.swing += 0.0;
                    o.speed = o.pace == Stroll.Pace.GROWN ? CivilianRules.SPEED : Child.SPEED;
                    o.speed *= Stroll.haste(off, speed);
                }
                if (o.went != null) {
                    double step = o.speed * o.speed * 0.98 / 0.454;
                    double gx = o.went[0] - o.x;
                    double gz = o.went[1] - o.z;
                    double l = Math.hypot(gx, gz);
                    if (l > 0.12) {
                        turns(o, o.went[0], o.went[1], 24.0);
                        goes(o, o.x + gx / l * Math.min(l, step), o.z + gz / l * Math.min(l, step), land);
                    } else {
                        o.amount *= 0.6;
                    }
                }
            }
            if (now == 14) {
                says(love, lines, "partner", "everyone", 1, now + 60);
            } else if (now == 58) {
                says(big, lines, "child", "along", 1, now + 60);
            } else if (now == 175) {
                says(love, lines, "partner", find.key(), 0, now + 78);
            } else if (now == 175 + 80) {
                says(big, lines, "child", find.key(), 0, now + 78);
            }
            double r = Math.toRadians(front);
            double[] eyeTo = {player.x + Math.sin(r) * 6.6 - Math.cos(r) * -3.0, player.y + 3.4, player.z - Math.cos(r) * 6.6 - Math.sin(r) * -3.0};
            double[] atTo = {player.x - Math.sin(r) * 5.0, player.y + 1.7, player.z + Math.cos(r) * 5.0};
            eye = eye == null ? eyeTo : near(eye, eyeTo, 0.09);
            at = at == null ? atTo : near(at, atTo, 0.12);
            eye[1] = Math.max(eye[1], ground(land, eye[0], eye[2]) + 1.4);
            int from = Integer.parseInt(span[0]);
            if (now < from || (now - from) % Integer.parseInt(span[2]) != 0) {
                continue;
            }
            double lx = at[0] - eye[0];
            double ly = at[1] - eye[1];
            double lz = at[2] - eye[2];
            double dist = Math.sqrt(lx * lx + ly * ly + lz * lz);
            double way = Math.toDegrees(Math.atan2(-lx, lz));
            vox.deep = new float[w * 2 * h * 2];
            java.util.Arrays.fill(vox.deep, 1.0e9F);
            BufferedImage back = vox.draw(w * 2, h * 2, 180.0 - way, Math.toDegrees(Math.asin(-ly / dist)), dist, at, 52.0);
            People.Canvas to = new People.Canvas(w, h, 2);
            to.aim(eye, at, 52.0);
            for (int i = 0; i < to.w * to.h; i++) {
                int rgb = back.getRGB(i % to.w, i / to.w);
                to.depth[i] = vox.deep[i];
                to.rgb[i * 3] = rgb >> 16 & 255;
                to.rgb[i * 3 + 1] = rgb >> 8 & 255;
                to.rgb[i * 3 + 2] = rgb & 255;
            }
            List<Object[]> words = new ArrayList<>();
            for (One o : List.of(player, love)) {
                People.Body b = PeopleShots.body(o.look);
                b.x = o.x;
                b.y = o.y;
                b.z = o.z;
                b.yaw = o.yaw;
                b.swing = (float) o.swing;
                b.amount = (float) o.amount;
                b.draw(to);
            }
            for (One o : List.of(big, small)) {
                o.kid.yaw = o.yaw;
                o.kid.swing = (float) o.swing;
                o.kid.amount = (float) o.amount;
                o.kid.draw(to, new People.Frame().move(o.x, o.y, o.z), Kid.Does.STANDS, now, 0.0, null, 1.0);
            }
            for (One o : own) {
                if (now < o.until) {
                    words.add(new Object[] {o.x, o.y + (o.kid == null ? 2.05 : o.kid.tall() + 0.2), o.z, o.says});
                }
            }
            BufferedImage out = to.image();
            AweShots.words(out, to, words, w, h);
            ImageIO.write(out, "png", new File(args[0], String.format("%04d.png", n++)));
        }
    }

    /** No tree with its trunk within {@code r} of there: the way they go is clear of them. */
    private static void fells(MadeLand land, double x, double z, int r) {
        int bx = (int) Math.floor(x);
        int bz = (int) Math.floor(z);
        for (int i = bx - r; i <= bx + r; i++) {
            for (int k = bz - r; k <= bz + r; k++) {
                for (int y = land.top(i, k); y > 40 && land.in(i, y, k); y--) {
                    if (land.at(i, y, k).contains("_log")) {
                        java.util.ArrayDeque<int[]> next = new java.util.ArrayDeque<>(List.of(new int[] {i, y, k}));
                        while (!next.isEmpty()) {
                            int[] a = next.poll();
                            if (!land.in(a[0], a[1], a[2]) || Math.max(Math.abs(a[0] - i), Math.abs(a[2] - k)) > 5 || !land.at(a[0], a[1], a[2]).matches(".*_(log|leaves|wood).*")) {
                                continue;
                            }
                            land.set(a[0], a[1], a[2], "minecraft:air");
                            for (int[] d : new int[][] {{1, 0, 0}, {-1, 0, 0}, {0, 1, 0}, {0, -1, 0}, {0, 0, 1}, {0, 0, -1}}) {
                                next.add(new int[] {a[0] + d[0], a[1] + d[1], a[2] + d[2]});
                            }
                        }
                    }
                }
            }
        }
    }

    private static One one(Stroll.Pace pace, String look, double x, double z, double speed) {
        One o = new One();
        o.pace = pace;
        o.look = look;
        o.x = x;
        o.z = z;
        o.y = -1.0;
        o.speed = speed;
        return o;
    }

    private static double[] near(double[] a, double[] b, double k) {
        return new double[] {a[0] + (b[0] - a[0]) * k, a[1] + (b[1] - a[1]) * k, a[2] + (b[2] - a[2]) * k};
    }

    private static void says(One o, ShipLines lines, String who, String word, int roll, int until) {
        o.says = lines.pick(who, word, "none", roll, "Dad");
        o.until = until;
    }

    private static void goes(One o, double x, double z, MadeLand land) {
        double step = Math.hypot(x - o.x, z - o.z);
        o.x = x;
        o.z = z;
        double y = ground(land, x, z);
        o.y = o.y < 0.0 ? y : o.y + Math.max(-0.42, Math.min(0.42, y - o.y));
        o.swing += step * 4.0;
        o.amount += (Math.min(1.0, step * 4.0) - o.amount) * 0.4;
    }

    /** What one stands on there: the highest block a foot is stopped by. */
    private static double ground(MadeLand land, double x, double z) {
        int bx = (int) Math.floor(x);
        int bz = (int) Math.floor(z);
        for (int y = land.top(bx, bz) + 1; y > 0; y--) {
            if (land.bears(bx, y, bz)) {
                return y + 1.0;
            }
        }
        return 70.0;
    }

    private static void turns(One o, double tx, double tz, double most) {
        double to = Math.toDegrees(Math.atan2(o.x - tx, tz - o.z));
        o.yaw += Math.max(-most, Math.min(most, Math.IEEEremainder(to - o.yaw, 360.0)));
    }
}
