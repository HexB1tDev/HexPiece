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
import com.hexhaki.piece.hie.GlacierArt;
import com.hexhaki.piece.hie.HieArt;
import com.hexhaki.piece.server.HieMoves;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import javax.imageio.ImageIO;

/**
 * The Ice fruit's moves whole, as server/HieMoves times them and client/hie/HieFx draws them: the user in their own clips, those struck
 * frozen in their crystal, the ground turned to ice. {@code IceShots MOVE OUT/ WxH FROM-TO:STEP}, MOVE one of partisan, ball, pheasant, age,
 * glove, road; tick 0 is the key.
 */
public final class IceShots {
    private IceShots() {
    }

    /** One of those about: where, their look, when they freeze and shatter (ticks; -1 never). */
    record Foe(double x, double z, String look, double frozen, double shatter) {
    }

    public static void main(String[] args) throws Exception {
        String[] size = args[2].split("x");
        String[] span = args[3].split("[-:]");
        new File(args[1]).mkdirs();
        ExecutorService pool = Executors.newFixedThreadPool(2);
        List<Future<BufferedImage>> frames = new ArrayList<>();
        for (int t = Integer.parseInt(span[0]); t <= Integer.parseInt(span[1]); t += Integer.parseInt(span[2])) {
            int at = t;
            frames.add(pool.submit(() -> frame(args[0], at, Integer.parseInt(size[0]), Integer.parseInt(size[1]))));
        }
        pool.shutdown();
        for (int i = 0; i < frames.size(); i++) {
            ImageIO.write(frames.get(i).get(), "png", new File(args[1], String.format("%04d.png", i)));
        }
    }

    private static BufferedImage frame(String move, int t, int w, int h) throws Exception {
        People.Canvas to = new People.Canvas(w, h, 2);
        to.sky(0x7FB8E6, 0xD6ECF5);
        double[] eye = {-9.0, 4.2, -5.0};
        double[] at = {0.5, 1.4, 6.0};
        String clip = null;
        double tick = t;
        double myZ = 0.0;
        double wall = 1000.0;
        List<Foe> foes = new ArrayList<>();
        double front = -1.0;
        switch (move) {
            case "partisan" -> {
                eye = new double[] {-5.0, 3.0, -6.4};
                at = new double[] {0.6, 1.9, 4.0};
                clip = t < 32 ? "hie_partisan_raise" : "hie_partisan_launch";
                tick = t < 32 ? t : t - 32;
                foes.add(new Foe(1.6, 13.0, "marine_1", 40.0, -1.0));
            }
            case "ball" -> {
                eye = new double[] {-8.5, 3.6, -1.5};
                clip = t < 7 ? "hie_ball_gather" : "hie_ball_throw";
                tick = t < 7 ? t : t - 7;
                foes.add(new Foe(0.0, 11.0, "marine_2", 11.0, 91.0));
            }
            case "pheasant" -> {
                eye = new double[] {-12.0, 5.0, 2.0};
                at = new double[] {1.5, 2.2, 9.5};
                clip = "hie_pheasant";
                wall = 21.0;
                foes.add(new Foe(0.4, 9.0, "marine_1", 7.0, 67.0));
                foes.add(new Foe(-2.0, 14.0, "marine_3", 9.0, 69.0));
            }
            case "age" -> {
                eye = new double[] {-7.5, 6.6, -7.5};
                at = new double[] {1.0, 0.8, 9.0};
                clip = "hie_ice_age";
                front = (t - 5) * HieArt.SHEET_SPEED;
                double[][] who = {{0.6, 6.0}, {-4.6, 9.5}, {5.4, 11.0}, {1.8, 15.0}, {-5.0, 18.0}};
                for (int k = 0; k < who.length; k++) {
                    double at0 = 5.0 + Math.hypot(who[k][0], who[k][1]) / HieArt.SHEET_SPEED;
                    foes.add(new Foe(who[k][0], who[k][1], "marine_" + (k % 3 + 1), at0, at0 + 80.0));
                }
            }
            case "glove" -> {
                eye = new double[] {-6.6, 3.0, -2.6};
                at = new double[] {0.4, 1.3, 3.4};
                clip = "hie_glove";
                foes.add(new Foe(0.2, 3.2, "marine_2", 6.0, 66.0));
            }
            default -> {
                clip = t < 30 ? "hie_road_slide" : "hie_road_punch";
                tick = t < 30 ? t : t - 30;
                for (int k = 0; k < Math.min(t, 30); k++) {
                    double go = Math.min(1.0, (k + 1.0) / HieMoves.SKATE_EASE);
                    myZ += HieMoves.SKATE_SPEED * (0.4 + 0.6 * go * (2.0 - go));
                }
                eye = new double[] {-5.4, 2.6, myZ + 4.2};
                at = new double[] {0.0, 1.0, myZ - 0.4};
                foes.add(new Foe(0.0, 38.6, "marine_1", -1.0, -1.0));
                front = myZ + 2.0;
            }
        }
        to.aim(eye, at, 58.0);
        int seed = 7;
        for (int x = -34; x < 34; x++) {
            for (int z = -20; z < 70; z++) {
                double cx = x + 0.5;
                double cz = z + 0.5;
                boolean ice = move.equals("age") ? front > 0.0 && Math.hypot(cx, cz) < Math.min(26.0, front) && Math.abs(Math.atan2(cx, cz)) < HieMoves.AGE_HALF
                    : move.equals("road") && Math.abs(cx) < 1.6 && cz > -1.0 && cz < front;
                int green = (x + z & 1) == 0 ? 0x7FA05A : 0x789954;
                to.quad(new double[][] {{x, 0, z}, {x + 1, 0, z}, {x + 1, 0, z + 1}, {x, 0, z + 1}}, null, null, ice ? (x + z & 1) == 0 ? 0x9CC3F0 : 0x92BAEA : green, false);
            }
        }
        if (wall < 100.0) {
            for (int y = 0; y < 7; y++) {
                for (int x = -8; x < 9; x++) {
                    to.box(new People.Frame(), x, y, wall, x + 1, y + 1, wall + 1, null, (y + x & 1) == 0 ? 0x8E8E8E : 0x828282);
                }
            }
        }
        List<double[]> quads = new ArrayList<>();
        List<int[]> colours = new ArrayList<>();
        FireMesh.Sink sink = (xyz, argb) -> {
            quads.add(xyz.clone());
            colours.add(argb.clone());
        };
        synchronized (IceShots.class) { // (the meshes are built in shared arrays)
            People.Body me = PeopleShots.body("pirate_2");
            me.file = "art/user_skin.png";
            me.woman = false;
            me.z = myZ;
            me.pose = BoltShots.pose(clip, tick);
            me.draw(to);
            for (Foe foe : foes) {
                People.Body b = PeopleShots.body(foe.look);
                b.x = foe.x;
                b.z = foe.z;
                b.yaw = 180.0;
                b.draw(to);
                if (foe.frozen >= 0.0 && t >= foe.frozen) {
                    double age = t - foe.frozen;
                    double x = foe.x - eye[0];
                    double z = foe.z - eye[2];
                    if (move.equals("ball")) {
                        HieArt.prison(sink, x, HieMoves.BALL_RADIUS * 0.72 - eye[1], z, HieMoves.BALL_RADIUS, age, 80.0, seed);
                        GlacierArt.mark(sink, x, HieMoves.BALL_RADIUS * 0.72 - eye[1], z, HieMoves.BALL_RADIUS * 2.7, age, seed);
                        GlacierArt.fog(sink, x, -eye[1], z, 0.4, HieMoves.BALL_RADIUS * 1.35, 12, age, 20.0, seed);
                        GlacierArt.snow(sink, x, HieMoves.BALL_RADIUS * 0.72 - eye[1], z, 4.0, 34, age, 24.0, seed);
                    } else if (!move.equals("partisan")) {
                        HieArt.block(sink, x, -eye[1], z, 0.3, 1.9, age, 80.0, seed + (int) foe.z);
                        GlacierArt.mark(sink, x, 1.05 - eye[1], z, 2.6, age, seed + (int) foe.z);
                        GlacierArt.fog(sink, x, -eye[1], z, 0.24, 1.05, 8, age, 16.0, seed + (int) foe.z);
                    }
                }
            }
            effects(sink, move, t, eye, myZ, wall, front, seed, to);
        }
        Integer[] order = new Integer[quads.size()];
        double[] far = new double[order.length];
        for (int i = 0; i < order.length; i++) {
            order[i] = i;
            double[] q = quads.get(i);
            for (int k = 0; k < 4; k++) {
                far[i] += q[k * 3] * to.ahead[0] + q[k * 3 + 1] * to.ahead[1] + q[k * 3 + 2] * to.ahead[2];
            }
        }
        java.util.Arrays.sort(order, (a, b) -> Double.compare(far[b], far[a]));
        for (int i : order) {
            ReleaseShots.soft(to, quads.get(i), colours.get(i), eye);
        }
        to.alpha = 1.0;
        return to.image();
    }

    private static void effects(FireMesh.Sink sink, String move, int t, double[] eye, double myZ, double wall, double front, int seed, People.Canvas to) {
        double ex = eye[0];
        double ey = eye[1];
        double ez = eye[2];
        switch (move) {
            case "partisan" -> {
                for (int k = 0; k < HieMoves.SPEARS_MOST; k++) {
                    double[] s = HieArt.slot(k);
                    double x = -s[0];
                    double y = s[1];
                    double z = -s[2];
                    double dx = 1.6 - x;
                    double dy = 1.1 - y;
                    double dz = 13.0 - z;
                    double l = Math.sqrt(dx * dx + dy * dy + dz * dz);
                    double grown = (t - HieMoves.FORM_FIRST - k * HieMoves.FORM_EVERY) / 4.0;
                    double flown = (t - 33 - k) * 3.2;
                    if (flown < 0.0) {
                        GlacierArt.partisan(sink, x - ex, y - ey, z - ez, dx / l, dy / l, dz / l, HieArt.SPEAR_LENGTH, Math.min(1.0, grown), 0.4 + k * 0.7, 1.0, 40 + k);
                    } else if (flown < l) {
                        GlacierArt.partisan(sink, x + dx / l * flown - ex, y + dy / l * flown - ey, z + dz / l * flown - ez, dx / l, dy / l, dz / l, HieArt.SPEAR_LENGTH, 1.0,
                            t * 0.5, 1.0, 40 + k);
                        GlacierArt.wake(sink, x + dx / l * (flown - 1.2) - ex, y + dy / l * (flown - 1.2) - ey, z + dz / l * (flown - 1.2) - ez, dx / l, dy / l, dz / l, 0.14,
                            5.5, flown / 3.2, 40 + k);
                    } else {
                        GlacierArt.blow(sink, 1.6 - ex, 1.1 - ey, 13.0 - ez, dx / l, dy / l, dz / l, 1.25, 0.45, (flown - l) / 3.2, 50 + k);
                    }
                }
            }
            case "ball" -> {
                if (t < 7) {
                    GlacierArt.gather(sink, -ex, 1.2 - ey, 0.62 - ez, 0.5, t, seed);
                } else if (t < 11) {
                    double z = 1.0 + (t - 7) * 2.2;
                    GlacierArt.orb(sink, -ex, 1.3 - ey, z - ez, 0.5, t, seed);
                    GlacierArt.wake(sink, -ex, 1.3 - ey, z - 0.2 - ez, 0, 0, 1, 0.5, 3.0, t - 7, seed);
                }
            }
            case "pheasant" -> {
                double z = 2.9 + (t - 4) * HieMoves.PHEASANT_SPEED;
                double ends = Math.ceil((wall - HieMoves.PHEASANT_SCALE * 1.5 - 2.9) / HieMoves.PHEASANT_SPEED) + 4.0;
                if (t >= 4 && t < ends) {
                    GlacierArt.pheasant(sink, -ex, 1.45 - ey, z - ez, 0, 0, 1, HieMoves.PHEASANT_SCALE, t - 4, seed);
                    GlacierArt.wake(sink, -ex, 1.45 - ey, z - 1.4 - ez, 0, 0, 1, 1.2, 4.9, t - 4, seed);
                } else if (t >= ends) {
                    GlacierArt.blow(sink, -ex, 1.45 - ey, wall - 0.5 - ez, 0, 0, -1, 5.0, 0.85, t - ends, seed);
                }
            }
            case "age" -> {
                double base = Math.PI / 2.0;
                if (front > 0.0 && front < 27.0) {
                    double[] row = new double[27];
                    for (int i = 0; i < 9; i++) {
                        double ang = base - HieMoves.AGE_HALF + 2.0 * HieMoves.AGE_HALF * i / 8.0;
                        row[i * 3] = Math.cos(ang) * front - ex;
                        row[i * 3 + 1] = -ey;
                        row[i * 3 + 2] = Math.sin(ang) * front - ez;
                    }
                    GlacierArt.ageFront(sink, row, 9, base, HieMoves.AGE_HALF, 1.0 - front / 28.0, t - 5, seed);
                }
                for (int k = 0; k < GlacierArt.AGE_SPIRES; k++) {
                    double[] p = GlacierArt.ageSpire(seed, k, HieMoves.AGE_HALF, HieMoves.AGE_REACH);
                    double ox = Math.cos(base + p[0]);
                    double oz = Math.sin(base + p[0]);
                    double x = Math.floor(ox * p[1]) + 0.5;
                    double z = Math.floor(oz * p[1]) + 0.5;
                    double age = t - 5 - p[1] / HieArt.SHEET_SPEED;
                    int core = GlacierArt.ageCore(k, p[1]);
                    if (age > 0.0) {
                        for (int y = 0; y < core; y++) {
                            to.box(new People.Frame(), x - 0.5, y, z - 0.5, x + 0.5, y + 1, z + 0.5, null, y == core - 1 ? 0x74A8FD : 0x8DB4FA);
                        }
                        GlacierArt.ageCluster(sink, x - ex, -ey, z - ez, ox, oz, p[2], p[3], core > 0, age, seed + k * 31);
                    }
                }
            }
            case "glove" -> {
                if (t < 6) {
                    double x = -0.42;
                    double[] hand = t < 1 ? new double[] {x, 0.8, 0.1} : new double[] {x - 0.1, 0.85, -0.45};
                    double g = Math.min(1.0, t / 4.0);
                    FireMesh.Sink turned = (xyz, argb) -> {
                        double[] q = new double[12];
                        for (int k = 0; k < 4; k++) {
                            q[k * 3] = xyz[k * 3] + hand[0] - ex;
                            q[k * 3 + 1] = xyz[k * 3 + 2] + hand[1] - ey;
                            q[k * 3 + 2] = -xyz[k * 3 + 1] + hand[2] - ez;
                        }
                        sink.quad(q, argb);
                    };
                    GlacierArt.glove(turned, g, t * 0.05);
                } else {
                    GlacierArt.gloveBlow(sink, -0.3 - ex, 1.35 - ey, 1.0 - ez, 0, 0, 1, HieMoves.GLOVE_BLAST, t - 6, seed);
                }
            }
            default -> {
                if (t < 30) {
                    GlacierArt.skate(sink, -ex, -ey, myZ - ez, 0, HieMoves.SKATE_SPEED, 1.8, t, seed);
                    GlacierArt.coat(sink, -0.45 - ex, 1.0 - ey, myZ - 0.35 - ez, 0, 0, 1, 1.0, t, seed);
                } else {
                    GlacierArt.blow(sink, -ex, 1.0 - ey, 38.6 - ez, 0, 0.12, 0.99, 3.2, 0.55, t - 31, seed);
                }
            }
        }
    }
}
