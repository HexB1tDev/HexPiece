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

import com.hexhaki.piece.ancient.AncientArt;
import com.hexhaki.piece.ancient.AncientFit;
import com.hexhaki.piece.ancient.AncientGun;
import com.hexhaki.piece.ancient.AncientMount;
import com.hexhaki.piece.ancient.Bore;
import com.hexhaki.piece.fleet.Frame;
import com.hexhaki.piece.fleet.GunAim;
import com.hexhaki.piece.fleet.ShipType;
import com.hexhaki.piece.fleet.ShipTypes;
import java.awt.image.BufferedImage;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import javax.imageio.ImageIO;

/**
 * An ancient cannon fired from a ship at another (ancient/): {@code AncientSeaShots MESHES OUT/ WxH HULL FOE CANNON FROM-TO:STEP}, the ships
 * by tools/preview/landing_mesh.py. The nearest gun abeam that can be laid on the foe fires, out of its own mouth and along its own way.
 * -Dwhich=gun: that gun; -Dgun=yaw,pitch: seen close, laid so; -Dgunner=true: through the eyes of who mans it; -Dshoulder=true: over the gun.
 */
public final class AncientSeaShots {
    private static final double SEA = 63.0;
    private static final double[] CLOSE = System.getProperty("gun") == null ? null
        : java.util.Arrays.stream(System.getProperty("gun").split(",")).mapToDouble(Double::parseDouble).toArray();

    private AncientSeaShots() {
    }

    private static final class Hull {
        final ShipType type;
        final BufferedImage atlas;
        final List<double[]> mesh = new ArrayList<>();
        final Frame frame = new Frame();

        Hull(String meshes, String id, double x, double z, double yaw) throws Exception {
            ShipType bare = ShipTypes.get(id);
            this.type = ShipTypes.fitted(bare, bare.slots.stream().map(ShipType.Slot::socket).toList());
            this.atlas = ImageIO.read(new File(meshes, id + ".png"));
            for (String line : Files.readAllLines(Path.of(meshes, id + ".mesh"))) {
                this.mesh.add(java.util.Arrays.stream(line.split(" ")).mapToDouble(Double::parseDouble).toArray());
            }
            this.frame.set(x, SEA - 0.1, z, yaw);
        }

        void draw(People.Canvas to) {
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
        }
    }

    /** How far off the other lies. */
    private static double away(AncientGun gun) {
        return gun == AncientGun.GAON ? 34.0 : 46.0;
    }

    public static void main(String[] args) throws Exception {
        String[] size = args[2].split("x");
        int[] span = java.util.Arrays.stream(args[6].split("[-:]")).mapToInt(Integer::parseInt).toArray();
        new File(args[1]).mkdirs();
        AncientGun gun = AncientGun.valueOf(args[5]);
        lines = Files.readAllLines(Path.of(args[0], gun.model + ".cannon"));
        skin = ImageIO.read(new File(args[0], gun.model + ".png"));
        double away = away(gun);
        int n = 0;
        for (int t = span[0]; t <= span[1]; t += span[2]) {
            double thrown = 0.0;
            for (int k = 0; gun == AncientGun.GAON && k < t - gun.gather - 1; k++) {
                thrown += 0.8 * Math.pow(0.94, k);
            }
            Hull ship = new Hull(args[0], args[3], 0.0, 0.0, 0.0);
            Hull foe = new Hull(args[0], args[4], away + thrown, 4.0, 0.5);
            ImageIO.write(draw(ship, foe, gun, t, Integer.parseInt(size[0]), Integer.parseInt(size[1])), "png", new File(args[1], String.format("%04d.png", n++)));
        }
    }

    private static List<String> lines;
    private static BufferedImage skin;

    /** Its model in the gun's place, as client/fleet/AncientGuns stands it. */
    private static void cannon(People.Canvas to, Hull ship, ShipType.Gun gun, AncientGun which, double[] laid, double back) {
        double[] foot = AncientMount.foot(ship.type, gun);
        double size = AncientMount.size(ship.type, gun);
        double a = Math.toRadians(AncientMount.heading(gun) + laid[0]);
        double up = Math.toRadians(laid[1]);
        double[] c = new double[3];
        for (String line : lines) {
            String[] part = line.split(" ");
            double[][] p = new double[4][];
            double[][] uv = new double[4][];
            for (int i = 0; i < 4; i++) {
                double x = Double.parseDouble(part[1 + i * 5]);
                double y = Double.parseDouble(part[2 + i * 5]);
                double z = Double.parseDouble(part[3 + i * 5]);
                if (part[0].equals("1")) {
                    double dy = y - AncientMount.TRUNNION;
                    double dz = z + back / size;
                    y = AncientMount.TRUNNION + dy * Math.cos(up) - dz * Math.sin(up);
                    z = dy * Math.sin(up) + dz * Math.cos(up);
                }
                ship.frame.toWorld(foot[0] + (x * Math.cos(a) + z * Math.sin(a)) * size, foot[1] + y * size, foot[2] + (z * Math.cos(a) - x * Math.sin(a)) * size, c);
                p[i] = c.clone();
                uv[i] = new double[] {Double.parseDouble(part[4 + i * 5]), Double.parseDouble(part[5 + i * 5])};
            }
            to.quad(p, uv, skin, 0xFFFFFF, true);
        }
    }

    private static BufferedImage draw(Hull ship, Hull foe, AncientGun gun, int t, int w, int h) {
        People.Canvas to = new People.Canvas(w, h, 2);
        to.sky(0x5E9BD6, 0xD6E8F2);
        double[] eye = {away(gun) * 0.42, SEA + 15.0, -44.0};
        to.aim(eye, new double[] {away(gun) * 0.5, SEA + 5.0, 0.0}, 50);
        double[] pos = new double[3];
        double[] dir = new double[3];
        double[] l = new double[3];
        double[] aim = new double[2];
        double[] laid = null;
        ShipType.Gun with = null;
        double best = Double.MAX_VALUE;
        for (ShipType.Gun g : ship.type.guns) { // the one that bears on her
            if (!AncientMount.takes(ship.type, g) || System.getProperty("which") != null && !g.id().equals(System.getProperty("which"))) {
                continue;
            }
            Bore.at(ship.type, g, gun, ship.frame, 0.0, 0.0, 0.0, null, pos, dir);
            ship.frame.vecToLocal(foe.frame.x - pos[0], SEA + foe.type.deckY * 0.45 - pos[1], foe.frame.z - pos[2], l);
            GunAim.aim(g, l[0], l[1], l[2], aim);
            Bore.at(ship.type, g, gun, ship.frame, aim[0], aim[1], 0.0, null, pos, dir);
            double off = Math.hypot(dir[0] * 40.0 + pos[0] - foe.frame.x, dir[2] * 40.0 + pos[2] - foe.frame.z) + Math.abs(pos[2]) * 0.1;
            if (off < best) {
                best = off;
                with = g;
                laid = aim.clone();
            }
        }
        if (CLOSE != null) {
            laid = new double[] {CLOSE[0], CLOSE[1]};
        }
        double back = GunAim.recoil((t - gun.gather) / 20.0);
        Bore.at(ship.type, with, gun, ship.frame, laid[0], laid[1], back, null, pos, dir);
        if (CLOSE != null || Boolean.getBoolean("shoulder")) {
            double side = Double.parseDouble(System.getProperty("side", "1"));
            eye[0] = pos[0] + dir[0] * 1.2 - dir[2] * 4.6 * side;
            eye[1] = pos[1] + 1.7;
            eye[2] = pos[2] + dir[2] * 1.2 + dir[0] * 4.6 * side;
            double[] look = {pos[0] + dir[0] * 1.2, pos[1] + dir[1] * 1.2, pos[2] + dir[2] * 1.2};
            if (Boolean.getBoolean("gunner")) { // (through the eyes of who mans it)
                ShipType.Point stands = ship.type.points.get(with.operator());
                ship.frame.toWorld(stands.x(), stands.y() + 1.62, stands.z(), eye);
                for (int k = 0; k < 3; k++) {
                    look[k] = eye[k] + dir[k];
                }
            }
            if (Boolean.getBoolean("shoulder")) { // (over the gun, at what it fires on)
                eye[0] = pos[0] - dir[0] * 4.4 - dir[2] * 3.1 * side;
                eye[1] = pos[1] + 1.5;
                eye[2] = pos[2] - dir[2] * 4.4 + dir[0] * 3.1 * side;
                look = new double[] {pos[0] + dir[0] * 7.0, pos[1] + dir[1] * 7.0 + 0.6, pos[2] + dir[2] * 7.0};
            }
            to.aim(eye, look, Boolean.getBoolean("gunner") ? 70 : 52);
        }
        ship.draw(to);
        foe.draw(to);
        cannon(to, ship, with, gun, laid, back);
        to.alpha = 0.78;
        for (int x = -60; x < 150; x += 2) {
            for (int z = -60; z < 150; z += 2) {
                double k = 0.95 + 0.04 * Math.sin(x * 0.9 + z * 0.55 + t * 0.09) + 0.03 * Math.sin(x * 0.31 - z * 0.7 + t * 0.05);
                int rgb = (int) (0x35 * k) << 16 | (int) (0x74 * k) << 8 | (int) (0xBA * k);
                boolean inside = false;
                for (Hull s : new Hull[] {ship, foe}) {
                    s.frame.toLocal(x + 1.0, SEA, z + 1.0, l);
                    inside |= Math.abs(l[0]) < s.type.halfWidth(l[2], 0.0) - 1.0;
                }
                if (!inside) {
                    to.quad(new double[][] {{x, SEA - 0.1, z}, {x + 2, SEA - 0.1, z}, {x + 2, SEA - 0.1, z + 2}, {x, SEA - 0.1, z + 2}}, null, null, rgb, false);
                }
            }
        }
        to.alpha = 1.0;
        List<double[]> quads = new ArrayList<>();
        List<int[]> colours = new ArrayList<>();
        com.hexhaki.piece.dragon.FireMesh.Sink sink = (xyz, argb) -> {
            quads.add(xyz.clone());
            colours.add(argb.clone());
        };
        double x = pos[0] - eye[0];
        double y = pos[1] - eye[1];
        double z = pos[2] - eye[2];
        AncientFit fit = new AncientFit(gun, 0L);
        AncientArt.collar(sink, gun, x, y, z, dir[0], dir[1], dir[2], AncientMount.size(ship.type, with), fit.full(t), t, 7);
        if (t < gun.gather) {
            AncientArt.gather(sink, gun, x, y, z, dir[0], dir[1], dir[2], (double) t / gun.gather, t, 7);
        } else if (t < gun.gather + gun.lasts) {
            double len = gun.reach;
            for (double k = 1.0; k < gun.reach && gun != AncientGun.GAON; k += 0.1) {
                foe.frame.toLocal(pos[0] + dir[0] * k, pos[1] + dir[1] * k, pos[2] + dir[2] * k, l);
                if (foe.type.inside(l[0], l[1], l[2], 0.0) && l[1] <= foe.type.deckY + 1.0) {
                    len = k;
                    break;
                }
            }
            AncientArt.shot(sink, gun, x, y, z, dir[0], dir[1], dir[2], len, len < gun.reach - 0.5, t - gun.gather, t, 7);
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
}
