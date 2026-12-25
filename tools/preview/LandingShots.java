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
import com.hexhaki.piece.aim.Stances;
import com.hexhaki.piece.fleet.Frame;
import com.hexhaki.piece.fleet.ShipType;
import com.hexhaki.piece.fleet.ShipTypes;
import com.hexhaki.piece.landing.Column;
import com.hexhaki.piece.landing.Gangway;
import com.hexhaki.piece.landing.GangwayArt;
import com.hexhaki.piece.npc.Walk;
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
import javax.imageio.ImageIO;

/**
 * A landing off the game (landing/, client/fleet/GangwayDraw, client/npc/Ranks): {@code LandingShots MESHES OUT/ WxH HULL VIEW FROM-TO:STEP}: a
 * warship at a beach puts her gangway down, a squad files down it, falls in and marches off in two files. VIEW: beach (from the shore),
 * plank (close, along it), march (with the column as it comes on). MESHES: the folder tools/preview/landing_mesh.py wrote.
 */
public final class LandingShots {
    private static final int SQUAD = 9;
    private static final double SEA = 63.0;

    private LandingShots() {
    }

    public static void main(String[] args) throws Exception {
        String[] size = args[2].split("x");
        int w = Integer.parseInt(size[0]);
        int h = Integer.parseInt(size[1]);
        int[] span = java.util.Arrays.stream(args[5].split("[-:]")).mapToInt(Integer::parseInt).toArray();
        new File(args[1]).mkdirs();
        Scene scene = new Scene(args[0], args[3]);
        List<List<People.Body>> played = scene.play(span[1]);
        ExecutorService pool = Executors.newFixedThreadPool(3);
        List<Future<BufferedImage>> shots = new ArrayList<>();
        List<Integer> times = new ArrayList<>();
        for (int t = span[0]; t <= span[1]; t += span[2]) {
            int now = t;
            times.add(t);
            shots.add(pool.submit((Callable<BufferedImage>) () -> scene.draw(now, played.get(now), args[4], w, h)));
        }
        pool.shutdown();
        for (int i = 0; i < shots.size(); i++) {
            ImageIO.write(shots.get(i).get(), "png", new File(args[1], String.format("%04d.png", times.get(i))));
        }
    }

    private static final class Scene {
        final ShipType type;
        final BufferedImage atlas;
        final List<double[]> mesh = new ArrayList<>();
        final Frame frame = new Frame();
        final Gangway gangway;
        /** Where the leader was at each tick once ashore. */
        final List<double[]> led = new ArrayList<>();

        Scene(String meshes, String hull) throws Exception {
            ShipType bare = ShipTypes.get(hull);
            this.type = ShipTypes.fitted(bare, bare.slots.stream().map(ShipType.Slot::socket).toList());
            this.atlas = ImageIO.read(new File(meshes, hull + ".png"));
            for (String line : Files.readAllLines(Path.of(meshes, hull + ".mesh"))) {
                this.mesh.add(java.util.Arrays.stream(line.split(" ")).mapToDouble(Double::parseDouble).toArray());
            }
            this.frame.set(0.0, SEA - 0.1, 0.0, 0.0); // her bow along +z, her port side to +x
            java.lang.reflect.Method rail = Class.forName("com.hexhaki.piece.server.LandingServer").getDeclaredMethod("rail", ShipType.class, int.class, double.class);
            rail.setAccessible(true);
            Gangway best = null;
            for (double z = -7.0; z <= 7.0; z += 0.5) {
                double top = (Double) rail.invoke(null, this.type, -1, z);
                if (!Double.isNaN(top) && (best == null || Math.abs(z) < Math.abs(best.headZ))) {
                    double x = -this.type.halfWidth(z, this.type.deckY);
                    double[] foot = Gangway.footing(d -> {
                        double y = ground(-x + d);
                        return Double.isNaN(y) ? Double.NaN : y - this.frame.y;
                    }, top + Gangway.THICK, 4.0, SEA - this.frame.y);
                    best = foot == null ? best : new Gangway(-1, x, top, z, x - foot[0], foot[1], z, this.type.deckY);
                }
            }
            this.gangway = best;
        }

        /** The beach: its height {@code x} blocks out from her keel (NaN: too deep to stand). */
        double ground(double x) {
            double shore = this.type.maxX + 6.5;
            return x < shore - 1.0 ? Double.NaN : x < shore ? SEA - 1 : SEA + Math.min(3, Math.floor((x - shore) / 5.0));
        }

        /** Everybody's place at every tick, by the rules the server plays it with. */
        List<List<People.Body>> play(int last) {
            List<List<People.Body>> out = new ArrayList<>();
            List<double[]> way = new ArrayList<>();
            double[] w = new double[3];
            for (double[] p : this.gangway.way()) {
                this.frame.toWorld(p[0], p[1], p[2], w);
                way.add(w.clone());
            }
            double length = Gangway.length(way);
            double[] along = new double[SQUAD];
            java.util.Arrays.fill(along, -1.0);
            double[][] at = new double[SQUAD][];
            Column column = new Column();
            double[] foot = way.get(way.size() - 1);
            double[] goal = {foot[0] + 9.0, foot[2]};
            int off = 0;
            int next = Gangway.LOWERS + 12;
            boolean marches = false;
            double pace = 0.0;
            for (int t = 0; t <= last; t++) {
                List<People.Body> all = new ArrayList<>();
                if (t >= next && off < SQUAD) {
                    along[off++] = 0.0;
                    next = t + Gangway.APART;
                }
                double[] here = new double[5];
                for (int i = 0; i < SQUAD; i++) {
                    double yaw;
                    boolean moves = true;
                    if (along[i] < 0.0) { // on deck, along her rail
                        double z = this.gangway.headZ + (i % 2 == 0 ? -1 : 1) * (1.9 + (i / 2) * 1.05);
                        this.frame.toWorld(this.gangway.side * (this.type.halfWidth(z, this.type.deckY) - 1.7), this.type.deckY, z, w);
                        at[i] = new double[] {w[0], w[1], w[2], -90.0};
                        moves = false;
                    } else if (along[i] < length) {
                        along[i] += Gangway.PACE;
                        Gangway.at(way, along[i], here);
                        at[i] = new double[] {here[0], here[1], here[2], Math.toDegrees(Math.atan2(-here[3], here[4]))};
                    } else if (i == 0) {
                        double dx = goal[0] - at[0][0];
                        double dz = goal[1] - at[0][2];
                        double l = Math.hypot(dx, dz);
                        boolean ready = marches || l > 0.4;
                        marches |= off == SQUAD && along[SQUAD - 1] >= length + 1.0;
                        if (marches && l < 0.6) {
                            goal[1] -= 6.0;
                            goal[0] += 1.2;
                        }
                        pace = ready ? Column.PACE : 0.0;
                        if (ready) {
                            double yawTo = Math.toDegrees(Math.atan2(-dx, dz));
                            double turn = Math.max(-7.0, Math.min(7.0, ((yawTo - at[0][3]) % 360 + 540) % 360 - 180));
                            double heading = Math.toRadians(at[0][3] + turn);
                            at[0] = new double[] {at[0][0] - Math.sin(heading) * pace, 0, at[0][2] + Math.cos(heading) * pace, at[0][3] + turn};
                        }
                        at[0][1] = ground(Math.floor(at[0][0]) + 0.5);
                        moves = ready;
                    } else {
                        along[i] += Gangway.PACE;
                        column.place(i - 1, at[0][0], at[0][1], at[0][2], here);
                        double dx = here[0] - at[i][0];
                        double dz = here[2] - at[i][2];
                        double l = Math.hypot(dx, dz);
                        double go = Math.min(l, l > 0.6 ? 0.2 : pace > 0 ? Math.max(0.1, l) : l > 0.1 ? 0.07 : 0.0);
                        double want = Math.toDegrees(l > 0.6 ? Math.atan2(-dx, dz) : Math.atan2(-here[3], here[4]));
                        double turn = Math.max(-12.0, Math.min(12.0, ((want - at[i][3]) % 360 + 540) % 360 - 180));
                        at[i] = new double[] {at[i][0] + (l > 1e-6 ? dx / l * go : 0), 0, at[i][2] + (l > 1e-6 ? dz / l * go : 0), at[i][3] + turn};
                        at[i][1] = ground(Math.floor(at[i][0]) + 0.5);
                        moves = go > 0.03;
                    }
                    People.Body b = PeopleShots.body("marine_" + (i == 0 ? 4 : new int[] {0, 2, 1, 3, 8, 9, 0, 2}[i - 1]));
                    b.seed += i * 77;
                    b.x = at[i][0];
                    b.y = at[i][1];
                    b.z = at[i][2];
                    b.yaw = at[i][3];
                    b.walk = Walk.MARCH;
                    b.swing = Column.stride(t);
                    b.amount = moves ? 0.52F : 0.0F;
                    all.add(b);
                }
                if (along[0] >= length) {
                    column.led(at[0][0], at[0][1], at[0][2]);
                }
                this.led.add(at[0].clone());
                out.add(all);
            }
            return out;
        }

        BufferedImage draw(int t, List<People.Body> bodies, String view, int w, int h) throws Exception {
            People.Canvas to = new People.Canvas(w, h, 2);
            to.sky(0x6FAEE4, 0xDCEFF7);
            double[] f = new double[3];
            this.frame.toWorld(this.gangway.footX, this.gangway.footY, this.gangway.footZ, f);
            if (view.equals("plank")) {
                to.aim(new double[] {f[0] + 1.5, f[1] + 2.6, f[2] + 6.4}, new double[] {f[0] - 4.2, f[1] + 1.4, f[2]}, 46);
            } else if (view.equals("march")) {
                double[] lead = this.led.get(t);
                double[] was = this.led.get(Math.max(0, t - 24));
                double z = (lead[2] + was[2]) * 0.5;
                to.aim(new double[] {f[0] + 15.0, SEA + 4.4, z - 8.0}, new double[] {(lead[0] + was[0]) * 0.5, lead[1] + 0.9, z + 1.6}, 40);
            } else {
                to.aim(new double[] {f[0] + 13.0, f[1] + 4.4, f[2] - 11.0}, new double[] {f[0] - 0.5, f[1] + 1.5, f[2] - 0.8}, 42);
            }
            // the beach, in blocks, and the grass behind it
            for (int x = (int) f[0] - 3; x < f[0] + 34; x++) {
                double y = ground(x + 0.5);
                if (Double.isNaN(y)) {
                    y = SEA - 2;
                }
                double before = ground(x - 0.5);
                for (int z = -34; z < 34; z++) {
                    int n = (x * 7349 ^ z * 9151) >>> 3 & 7;
                    int rgb = y > SEA + 2 ? shade(0x7FB052, n) : shade(0xE4D7A0, n);
                    to.quad(new double[][] {{x, y, z}, {x + 1, y, z}, {x + 1, y, z + 1}, {x, y, z + 1}}, null, null, rgb, false);
                    if (!Double.isNaN(before) && before < y) {
                        to.quad(new double[][] {{x, before, z}, {x, y, z}, {x, y, z + 1}, {x, before, z + 1}}, null, null, shade(0xBFAF7C, n), false);
                    }
                }
            }
            double[] c = new double[3];
            for (double[] q : this.mesh) {
                double[][] p = new double[4][];
                double[][] uv = new double[4][];
                for (int i = 0; i < 4; i++) {
                    this.frame.toWorld(q[i * 5], q[i * 5 + 1], q[i * 5 + 2], c);
                    p[i] = c.clone();
                    uv[i] = new double[] {q[i * 5 + 3], q[i * 5 + 4]};
                }
                to.quad(p, uv, this.atlas, 0xFFFFFF, true);
            }
            for (GangwayArt.Face face : GangwayArt.faces(this.gangway, Gangway.down(t))) {
                double[][] p = new double[4][];
                double[][] uv = new double[4][];
                for (int i = 0; i < 4; i++) {
                    float[] v = face.corners()[i];
                    this.frame.toWorld(v[0], v[1], v[2], c);
                    p[i] = c.clone();
                    uv[i] = new double[] {v[3], v[4]};
                }
                to.quad(p, uv, wood(), face.colour() & 0xFFFFFF, true);
            }
            for (int i = 0; i < bodies.size(); i++) {
                People.Body b = bodies.get(i);
                if (i % 4 == 1 || i % 4 == 2) {
                    AimShots.draw(to, b, i % 4 == 1, 0.0F, 0.0F, 0.0F, Stances.upright(), 0.0F, 0.0F, 0.0F);
                } else {
                    b.draw(to);
                }
            }
            to.alpha = 0.72;
            for (int x = -40; x < this.type.maxX + 8; x += 2) {
                for (int z = -60; z < 60; z += 2) {
                    int n = (int) (3.5 + 3.5 * Math.sin(x * 0.9 + z * 0.55 + t * 0.09));
                    if (Math.abs(x + 1.0) < this.type.halfWidth(-(z + 1.0), 0.0) - 1.0) {
                        continue; // (her water mask)
                    }
                    to.quad(new double[][] {{x, SEA - 0.1, z}, {x + 2, SEA - 0.1, z}, {x + 2, SEA - 0.1, z + 2}, {x, SEA - 0.1, z + 2}}, null, null, shade(0x3F7FC4, n), false);
                }
            }
            to.alpha = 1.0;
            return to.image();
        }

        private static int shade(int rgb, int n) {
            double k = 0.94 + n * 0.0085;
            return (int) ((rgb >> 16 & 255) * k) << 16 | (int) ((rgb >> 8 & 255) * k) << 8 | (int) ((rgb & 255) * k);
        }

        /** A stand-in for the game's spruce planks: four boards, their grain and their seams. */
        private static BufferedImage wood() {
            return People.IMAGES.computeIfAbsent("spruce", key -> {
                BufferedImage out = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
                java.util.Random r = new java.util.Random(4);
                for (int y = 0; y < 16; y++) {
                    int row = r.nextInt(10);
                    for (int x = 0; x < 16; x++) {
                        int d = y % 4 == 3 || x == (y / 4 * 7 + 3) % 16 ? -34 : row + r.nextInt(12) - 8;
                        out.setRGB(x, y, 0xFF000000 | 0x73 + d << 16 | 0x55 + d << 8 | 0x31 + d);
                    }
                }
                return out;
            });
        }
    }
}
