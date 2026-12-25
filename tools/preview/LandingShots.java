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
 * plank (close, along it), march (with the column as it comes on), shells (she lies off the shore and shells it: landing/BlockadeRules). MESHES: the folder tools/preview/landing_mesh.py wrote.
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
        boolean shells = args[4].equals("shells");
        Scene scene = new Scene(args[0], args[3], shells ? -62.0 : 0.0);
        List<List<People.Body>> played = shells ? null : scene.play(span[1]);
        if (shells) {
            scene.shell(span[1]);
        }
        ExecutorService pool = Executors.newFixedThreadPool(3);
        List<Future<BufferedImage>> shots = new ArrayList<>();
        List<Integer> times = new ArrayList<>();
        for (int t = span[0]; t <= span[1]; t += span[2]) {
            int now = t;
            times.add(t);
            shots.add(pool.submit((Callable<BufferedImage>) () -> scene.draw(now, shells ? List.of() : played.get(now), args[4], w, h)));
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

        /** The shells: the tick each is fired, its muzzle, where it goes each tick (x, y, z), and where it comes down. */
        final List<Shell> shells = new ArrayList<>();

        private record Shell(int at, double[] muzzle, double[] out, List<double[]> way) {
        }

        Scene(String meshes, String hull, double lies) throws Exception {
            ShipType bare = ShipTypes.get(hull);
            this.type = ShipTypes.fitted(bare, bare.slots.stream().map(ShipType.Slot::socket).toList());
            this.atlas = ImageIO.read(new File(meshes, hull + ".png"));
            for (String line : Files.readAllLines(Path.of(meshes, hull + ".mesh"))) {
                this.mesh.add(java.util.Arrays.stream(line.split(" ")).mapToDouble(Double::parseDouble).toArray());
            }
            this.frame.set(lies, SEA - 0.1, 0.0, 0.0); // her bow along +z, her port side to +x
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

        /** Her guns to landward throw one shell after another at a place on the beach, each flown as fleet/FleetShot flies it. */
        void shell(int last) {
            double shore = this.type.maxX + 6.5;
            com.hexhaki.piece.landing.Shelling s = new com.hexhaki.piece.landing.Shelling(shore + 9.0, SEA + 1, 1.0, 7, -100L);
            java.util.Random random = new java.util.Random(11);
            List<ShipType.Gun> port = this.type.guns.stream().filter(g -> g.forward()[0] < -0.5).toList();
            double[] l = new double[3];
            double[] aim = new double[2];
            double[] pos = new double[3];
            double[] dir = new double[3];
            double[] w = new double[3];
            for (int at = 8; at <= last && !s.over(0L); at += at % 100 < 50 ? 34 : 66) {
                ShipType.Gun gun = port.get(s.fired() % port.size());
                this.frame.toLocal(s.x, s.y, s.z, l);
                com.hexhaki.piece.fleet.GunAim.aim(gun, l[0], 100.0, l[2], aim);
                com.hexhaki.piece.fleet.GunAim.muzzle(this.type, gun, gun.muzzles().get(0), Math.toRadians(aim[0]), Math.toRadians(aim[1]), 0.0, pos, dir);
                this.frame.toWorld(pos[0], pos[1], pos[2], w);
                double[] out = new double[3];
                this.frame.vecToWorld(dir[0], dir[1], dir[2], out);
                double[] to = s.next(random.nextDouble(), random.nextDouble());
                double far = Math.hypot(to[0] - w[0], to[1] - w[2]);
                double speed = com.hexhaki.piece.landing.BlockadeRules.charge(far, s.y - w[1]);
                double a = Math.toRadians(com.hexhaki.piece.landing.BlockadeRules.LOB);
                double[] v = {(to[0] - w[0]) / far * Math.cos(a) * speed, Math.sin(a) * speed, (to[1] - w[2]) / far * Math.cos(a) * speed};
                List<double[]> way = new ArrayList<>();
                double[] p = w.clone();
                while (way.size() < 200) {
                    way.add(p.clone());
                    double y = ground(Math.floor(p[0]) + 0.5);
                    if (v[1] < 0.0 && p[1] <= (Double.isNaN(y) ? SEA : y)) {
                        break;
                    }
                    for (int k = 0; k < 3; k++) {
                        p[k] += v[k];
                        v[k] *= 0.995;
                    }
                    v[1] -= 0.035;
                }
                this.shells.add(new Shell(at, w.clone(), out, way));
                s.fires();
            }
        }

        /** The shells in the air at {@code t}, the smoke at the muzzles, the bursts ashore. */
        private void fire(People.Canvas to, int t) {
            for (int n = 0; n < this.shells.size(); n++) {
                Shell s = this.shells.get(n);
                int age = t - s.at;
                java.util.Random r = new java.util.Random(n * 91L + 7);
                if (age >= 0 && age < 46) {
                    for (int i = 0; i < 16; i++) {
                        double k = 0.4 + r.nextDouble() * 3.0 + age * 0.03;
                        puff(to, s.muzzle[0] + s.out[0] * k + (r.nextDouble() - 0.5) * (0.6 + age * 0.05), s.muzzle[1] + s.out[1] * k + age * 0.02 + (r.nextDouble() - 0.5),
                            s.muzzle[2] + s.out[2] * k + (r.nextDouble() - 0.5) * (0.6 + age * 0.05), 0.5 + age * 0.02, age < 3 ? 0xFFD27A : 0xD9D6D0, 0.75 * (1.0 - age / 46.0));
                    }
                }
                if (age >= 0 && age < s.way.size() - 1) {
                    double[] p = s.way.get(age);
                    cube(to, p[0], p[1], p[2], 0.42, 0x23252B);
                    for (int i = 1; i <= 9 && age - i >= 0; i++) {
                        double[] q = s.way.get(age - i);
                        puff(to, q[0], q[1], q[2], 0.16 + i * 0.03, 0x8E8E8E, 0.5 * (1.0 - i / 10.0));
                    }
                }
                int burst = age - (s.way.size() - 1);
                if (burst >= 0 && burst < 60) {
                    double[] p = s.way.get(s.way.size() - 1);
                    boolean wet = Double.isNaN(ground(Math.floor(p[0]) + 0.5));
                    if (burst < 7 && !wet) {
                        for (int i = 0; i < 10; i++) {
                            puff(to, p[0] + (r.nextDouble() - 0.5) * 3.4, p[1] + r.nextDouble() * 2.4, p[2] + (r.nextDouble() - 0.5) * 3.4, 1.5 - burst * 0.14, i % 3 == 0 ? 0xFFF3C4 : 0xF6F6F4,
                                0.95 - burst * 0.11);
                        }
                    }
                    if (burst < 26) {
                        for (int i = 0; i < 34; i++) {
                            double a = r.nextDouble() * Math.PI * 2.0;
                            double out = 0.05 + r.nextDouble() * 0.13;
                            double up = 0.28 + r.nextDouble() * 0.3;
                            double y = p[1] + up * burst - 0.02 * burst * burst;
                            if (y > p[1] - 0.2) {
                                cube(to, p[0] + Math.cos(a) * out * burst, y, p[2] + Math.sin(a) * out * burst, 0.13, wet ? 0xBFE0F6 : i % 3 == 0 ? 0xBFAF7C : 0xE0D29A);
                            }
                        }
                    }
                    if (!wet) {
                        for (int i = 0; i < 26; i++) {
                            double k = i / 26.0;
                            puff(to, p[0] + (r.nextDouble() - 0.5) * (0.8 + k * 2.4), p[1] + 0.6 + k * 5.4 + burst * 0.03, p[2] + (r.nextDouble() - 0.5) * (0.8 + k * 2.4), 0.55 + 0.3 * r.nextDouble(),
                                i % 2 == 0 ? 0x4A4744 : 0x6B6762, 0.7 * Math.pow(1.0 - burst / 60.0, 1.4));
                        }
                    }
                }
            }
            to.alpha = 1.0;
        }

        /** A square of smoke facing the eye. */
        private static void puff(People.Canvas to, double x, double y, double z, double size, int rgb, double alpha) {
            if (alpha <= 0.02) {
                return;
            }
            to.alpha = Math.min(1.0, alpha);
            double[][] p = new double[4][3];
            for (int i = 0; i < 4; i++) {
                double a = i == 0 || i == 3 ? -size : size;
                double b = i < 2 ? -size : size;
                p[i] = new double[] {x + to.right[0] * a + to.up[0] * b, y + to.right[1] * a + to.up[1] * b, z + to.right[2] * a + to.up[2] * b};
            }
            to.quad(p, null, null, rgb, false);
            to.alpha = 1.0;
        }

        private static void cube(People.Canvas to, double x, double y, double z, double h, int rgb) {
            to.alpha = 1.0;
            for (int axis = 0; axis < 3; axis++) {
                for (int side = -1; side <= 1; side += 2) {
                    double[][] p = new double[4][];
                    for (int i = 0; i < 4; i++) {
                        double[] c = new double[3];
                        c[axis] = side * h;
                        c[(axis + 1) % 3] = i == 0 || i == 3 ? -h : h;
                        c[(axis + 2) % 3] = i < 2 ? -h : h;
                        p[i] = new double[] {x + c[0], y + c[1], z + c[2]};
                    }
                    to.quad(p, null, null, rgb, true);
                }
            }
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
            } else if (view.equals("shells")) {
                double shore = this.type.maxX + 6.5;
                f[0] = shore;
                to.aim(new double[] {shore + 23.0, SEA + 6.5, -15.0}, new double[] {shore - 12.0, SEA + 6.8, 5.5}, 50);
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
            for (GangwayArt.Face face : view.equals("shells") ? List.<GangwayArt.Face>of() : GangwayArt.faces(this.gangway, Gangway.down(t))) {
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
            boolean far = view.equals("shells");
            for (int x = far ? -150 : -40; x < this.type.maxX + 8; x += 2) {
                for (int z = far ? -130 : -60; z < (far ? 170 : 60); z += 2) {
                    int n = (int) (3.5 + 3.5 * Math.sin(x * 0.9 + z * 0.55 + t * 0.09));
                    if (Math.abs(x + 1.0 - this.frame.x) < this.type.halfWidth(-(z + 1.0), 0.0) - 1.0) {
                        continue; // (her water mask)
                    }
                    to.quad(new double[][] {{x, SEA - 0.1, z}, {x + 2, SEA - 0.1, z}, {x + 2, SEA - 0.1, z + 2}, {x, SEA - 0.1, z + 2}}, null, null, shade(0x3F7FC4, n), false);
                }
            }
            to.alpha = 1.0;
            if (far) {
                for (int i = 0; i < 3; i++) { // the town runs
                    People.Body b = PeopleShots.body("civilian_" + (i * 4 + 1));
                    b.x = this.type.maxX + 6.5 + 6.0 + i * 2.1 + Math.max(0, t - 4 - i * 5) * 0.2;
                    b.z = 4.5 - i * 3.4 - Math.max(0, t - 4 - i * 5) * 0.03;
                    b.y = ground(Math.floor(b.x) + 0.5);
                    b.yaw = -98.0;
                    b.swing = Math.max(0, t - 4 - i * 5) * 0.2F * 4.0F;
                    b.amount = t > 4 + i * 5 ? 0.85F : 0.0F;
                    b.draw(to);
                }
                this.fire(to, t);
            }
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
