import com.hexhaki.piece.ship.CannonAim;
import com.hexhaki.piece.ship.Cannons;
import com.hexhaki.piece.ship.NpcShips;
import com.hexhaki.piece.ship.ShipDuel;
import com.hexhaki.piece.ship.ShipGrid;
import com.hexhaki.piece.ship.ShipPhysics;
import com.hexhaki.piece.ship.ShipPlans;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import javax.imageio.ImageIO;

/**
 * 4.5.8: two sides' ships dueling, seen from above (ship/ShipDuel's course, NpcShips.rudder, ShipPhysics on a calm sea; the shots laid
 * as NpcShips.fire lays them: the broadside cannon that bears, ShipDuel.elevation on where the foe will be, the scatter; each shot
 * flown as Cannonball flies until it reaches the sea or the foe's hull): their tracks, where each shot fell, how near they came.
 * Usage: DuelTracks out.png [seed]
 */
public final class DuelTracks {
    static final class Ship {
        ShipPhysics s;
        ShipPlans.Plan plan;
        Color colour;
        double course;
        long nextShot;
        List<double[]> track = new ArrayList<>();
        int shots;
        int hits;
    }

    public static void main(String[] args) throws Exception {
        long seed = args.length > 1 ? Long.parseLong(args[1]) : 5L;
        Random rnd = new Random(seed);
        ShipPhysics.World w = new ShipPhysics.World() {
            @Override
            public double water(double x, double y, double z) {
                return 63.0;
            }

            @Override
            public boolean solid(int x, int y, int z) {
                return y < 30;
            }
        };
        Ship a = make(ShipPlans.pirate(), w, 0, 0, rnd.nextDouble() * 6.28, new Color(30, 30, 30));
        Ship b = make(ShipPlans.marine(), w, 55, 20, rnd.nextDouble() * 6.28, new Color(40, 70, 200));
        Ship[] ships = {a, b};
        List<double[]> falls = new ArrayList<>();
        double nearest = Double.MAX_VALUE;
        int inBand = 0;
        int boarding = 0;
        int touching = 0;
        int[] met = new int[8];
        int samples = 0;
        int ticks = 20 * 240;
        for (int t = 0; t < ticks; t++) {
            for (int k = 0; k < 2; k++) {
                Ship me = ships[k];
                Ship foe = ships[1 - k];
                if (t % 20 == 0) {
                    double d = Math.hypot(foe.s.x - me.s.x, foe.s.z - me.s.z);
                    me.course = ShipDuel.course(ShipDuel.bearing(foe.s.x - me.s.x, foe.s.z - me.s.z), me.s.yaw, d, ShipDuel.way(foe.s.vx, foe.s.vz));
                    me.s.rudder = NpcShips.rudder(me.course, me.s.yaw);
                    me.s.throttle = 0.45; // NpcShips.THROTTLE
                    if (t >= me.nextShot) {
                        double[] fall = fire(me, foe, rnd, t);
                        me.nextShot = t + (fall != null ? ShipDuel.SHOT_LEAST + rnd.nextInt(ShipDuel.SHOT_MOST - ShipDuel.SHOT_LEAST + 1) : 20);
                        if (fall != null) {
                            falls.add(fall);
                        }
                    }
                }
                me.s.step(w, 0.05);
                if (t % 10 == 0) {
                    me.track.add(new double[] {me.s.x, me.s.z});
                }
            }
            double d = Math.hypot(a.s.x - b.s.x, a.s.z - b.s.z);
            nearest = Math.min(nearest, d);
            if (d < 30 && ShipPhysics.meeting(a.s, b.s, met) > 0) {
                touching++;
            }
            if (t > 20 * 30) {
                samples++;
                inBand += d >= ShipDuel.NEAR - 4 && d <= ShipDuel.FAR + 6 ? 1 : 0;
                boarding += d <= ShipDuel.BOARD ? 1 : 0;
            }
        }
        // the picture: tracks from above, shots where they fell (a ring: in the sea; a dot: on her hull)
        double minX = Double.MAX_VALUE;
        double maxX = -Double.MAX_VALUE;
        double minZ = Double.MAX_VALUE;
        double maxZ = -Double.MAX_VALUE;
        for (Ship s : ships) {
            for (double[] p : s.track) {
                minX = Math.min(minX, p[0]);
                maxX = Math.max(maxX, p[0]);
                minZ = Math.min(minZ, p[1]);
                maxZ = Math.max(maxZ, p[1]);
            }
        }
        double pad = 20;
        double span = Math.max(maxX - minX, maxZ - minZ) + pad * 2;
        int size = 900;
        double scale = size / span;
        BufferedImage img = new BufferedImage(size, size + 60, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setColor(new Color(43, 79, 168));
        g.fillRect(0, 0, size, size + 60);
        g.setColor(new Color(60, 100, 190));
        for (int k = 0; k * 16 * scale < size; k++) {
            g.drawLine((int) (k * 16 * scale), 0, (int) (k * 16 * scale), size);
            g.drawLine(0, (int) (k * 16 * scale), size, (int) (k * 16 * scale));
        }
        double ox = minX - pad;
        double oz = minZ - pad;
        for (Ship s : ships) {
            g.setColor(s.colour.brighter());
            g.setStroke(new BasicStroke(2f));
            for (int i = 1; i < s.track.size(); i++) {
                double[] p = s.track.get(i - 1);
                double[] q = s.track.get(i);
                g.drawLine((int) ((p[0] - ox) * scale), (int) ((p[1] - oz) * scale), (int) ((q[0] - ox) * scale), (int) ((q[1] - oz) * scale));
            }
            // where she ended, as a hull outline 27 by 9 along her bow
            double[] bow = s.s.bow();
            double[] side = {-bow[1], bow[0]};
            int[] xs = new int[4];
            int[] ys = new int[4];
            double[][] c = {{13.5, 4.5}, {13.5, -4.5}, {-13.5, -4.5}, {-13.5, 4.5}};
            for (int k = 0; k < 4; k++) {
                xs[k] = (int) ((s.s.x + bow[0] * c[k][0] + side[0] * c[k][1] - ox) * scale);
                ys[k] = (int) ((s.s.z + bow[1] * c[k][0] + side[1] * c[k][1] - oz) * scale);
            }
            g.setColor(s.colour);
            g.fillPolygon(xs, ys, 4);
            g.setColor(Color.WHITE);
            g.drawPolygon(xs, ys, 4);
        }
        for (double[] f : falls) {
            int x = (int) ((f[0] - ox) * scale);
            int y = (int) ((f[1] - oz) * scale);
            if (f[2] > 0.5) {
                g.setColor(new Color(255, 150, 40));
                g.fillOval(x - 4, y - 4, 8, 8);
            } else {
                g.setColor(new Color(220, 235, 255));
                g.drawOval(x - 4, y - 4, 8, 8);
            }
        }
        g.setColor(Color.BLACK);
        g.fillRect(0, size, size, 60);
        g.setColor(Color.WHITE);
        g.drawString(String.format("4 minutes. Nearest %.1f blocks (centres); %d%% of the time %d-%d apart, %d%% within boarding (%d).",
            nearest, samples == 0 ? 0 : 100 * inBand / samples, (int) ShipDuel.NEAR - 4, (int) ShipDuel.FAR + 6,
            samples == 0 ? 0 : 100 * boarding / samples, (int) ShipDuel.BOARD), 8, size + 16);
        g.drawString(String.format("Pirate (black) %d shots, %d on her hull; Marine (blue) %d shots, %d on her hull.", a.shots, a.hits, b.shots,
            b.hits), 8, size + 32);
        g.drawString("Lines: their tracks. Orange dots: shots that struck the other's hull; white rings: into the sea.", 8, size + 48);
        ImageIO.write(img, "png", new File(args[0]));
        System.out.printf("hulls touching %d ticks; nearest %.1f, in band %d%%, boarding range %d%%, pirate %d/%d, marine %d/%d%n", touching, nearest,
            samples == 0 ? 0 : 100 * inBand / samples, samples == 0 ? 0 : 100 * boarding / samples, a.hits, a.shots, b.hits, b.shots);
    }

    static Ship make(ShipPlans.Plan p, ShipPhysics.World w, double x, double z, double yaw, Color colour) {
        Ship s = new Ship();
        s.plan = p;
        ShipGrid g = ShipHeelShots.grid(p);
        s.s = new ShipPhysics(g, 1, 0);
        s.s.settle(w, x, 63, z);
        s.s.yaw = yaw;
        s.colour = colour;
        return s;
    }

    /** One shot as NpcShips.fire lays it, flown until the sea or her hull: {x, z, struck}, or null if no cannon bears. */
    static double[] fire(Ship me, Ship foe, Random rnd, int t) {
        ShipPhysics s = me.s;
        ShipPhysics f = foe.s;
        double best = Math.cos(CannonAim.TURN);
        double[] bestO = null;
        double[] bestW = null;
        ShipPlans.Plan p = me.plan;
        for (int cell = 0; cell < p.cells().length; cell++) {
            String id = p.cells()[cell] == 0 ? "" : p.palette()[p.cells()[cell]];
            if (!id.startsWith("hexhaki:ship_cannon")) {
                continue;
            }
            // the plan's cannons: "[facing=south]" toward +Z, the rest north (-Z)
            int facing = id.endsWith("[facing=south]") ? 1 : -1;
            int cx = cell % p.sx();
            int cz = (cell / p.sx()) % p.sz();
            int cy = cell / (p.sx() * p.sz());
            double[] o = new double[3];
            s.toWorld(cx + 0.5, cy + Cannons.BORE, cz + 0.5, o);
            double[] wv = new double[3];
            s.turn(0, 0, facing, wv);
            double tx = f.x - o[0];
            double tz = f.z - o[2];
            double dot = (tx * wv[0] + tz * wv[2]) / Math.hypot(tx, tz);
            if (dot > best) {
                best = dot;
                bestO = o;
                bestW = wv;
            }
        }
        if (bestO == null) {
            return null;
        }
        double tx = f.x - bestO[0];
        double tz = f.z - bestO[2];
        double d = Math.hypot(tx, tz);
        double e = ShipDuel.elevation(d, f.y - bestO[1]);
        if (Double.isNaN(e) || d > ShipDuel.FIRE_RANGE) {
            return null;
        }
        int ticks = ShipDuel.flight(e, d);
        tx += (f.vx - s.vx) * 0.05 * ticks;
        tz += (f.vz - s.vz) * 0.05 * ticks;
        d = Math.hypot(tx, tz);
        e = ShipDuel.elevation(d, f.y - bestO[1]);
        if (Double.isNaN(e)) {
            return null;
        }
        double across = rnd.nextGaussian() * ShipDuel.SCATTER;
        e += rnd.nextGaussian() * ShipDuel.SCATTER_UP;
        double cs = Math.cos(across);
        double sn = Math.sin(across);
        double lx = (tx * cs - tz * sn) / d;
        double lz = (tx * sn + tz * cs) / d;
        double[] way = CannonAim.aim(bestW[0], bestW[2], lx * Math.cos(e), Math.sin(e), lz * Math.cos(e));
        me.shots++;
        // flown (her way added, as Cannons.shoot adds it); the foe moves on meanwhile as she was going
        double x = bestO[0];
        double y = bestO[1];
        double z = bestO[2];
        double vx = way[0] * Cannons.SPEED + s.vx * 0.05;
        double vy = way[1] * Cannons.SPEED;
        double vz = way[2] * Cannons.SPEED + s.vz * 0.05;
        double fx = f.x;
        double fz = f.z;
        double[] local = new double[3];
        ShipPhysics ghost = new ShipPhysics(f.grid, 1, 0);
        ghost.y = f.y;
        ghost.yaw = f.yaw;
        ghost.pitch = f.pitch;
        ghost.roll = f.roll;
        for (int k = 0; k < 240; k++) {
            vx *= 0.996;
            vy = (vy - 0.03) * 0.996;
            vz *= 0.996;
            x += vx;
            y += vy;
            z += vz;
            fx += f.vx * 0.05;
            fz += f.vz * 0.05;
            ghost.x = fx;
            ghost.z = fz;
            ghost.toLocal(x, y, z, local);
            int cx = (int) Math.floor(local[0]);
            int cy = (int) Math.floor(local[1]);
            int cz = (int) Math.floor(local[2]);
            if (f.grid.inside(cx, cy, cz) && f.grid.cells[f.grid.index(cx, cy, cz)] != 0) {
                me.hits++;
                return new double[] {x, z, 1};
            }
            if (y < 63.0) {
                return new double[] {x, z, 0};
            }
        }
        return new double[] {x, z, 0};
    }
}
