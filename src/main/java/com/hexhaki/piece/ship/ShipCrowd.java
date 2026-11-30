package com.hexhaki.piece.ship;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.WaterAnimal;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * 4.4.1 (the owner, of 4.3.8's "mobs, items and boats pass through her": "fucking fix it"): everything that is not a player meeting
 * her, on the server (players are their own clients': client/ship/ShipClient). Each tick of hers:
 * <ul>
 * <li>a mob or an item whose feet come onto one of her blocks' tops (it lands on her deck, walks up onto it, is dropped on it) comes
 * aboard: it rides her at its place in her frame (ship/ShipRider), as players do, and goes overboard off her edge;</li>
 * <li>anything else that meets her blocks (a mob, an item or a boat against her side, a fish under her keel, anything she sails into)
 * is pushed out of them across, the shortest way through an open face (ShipRider.meet), its way into her taken off.</li>
 * </ul>
 * Mobs aboard walk her deck by her frame: a hostile one closes on a player aboard it has as its target, the rest wander now and then,
 * never off an edge (the sneak guard); items lie where they fell.
 */
public final class ShipCrowd {
    private ShipCrowd() {
    }

    /** The largest mob that comes aboard (wider or taller ones are only pushed: she is no place for them). */
    static final double MOST_WIDE = 2.0;
    static final double MOST_TALL = 3.2;
    /** How close a hostile mob closes on its target before it stops (blocks), how hard mobs walk. */
    static final double CLOSE = 1.1;
    static final double CHASE = 0.9;
    static final double STROLL = 0.5;

    /** A mob's wander aboard: its heading (her frame), whether it walks, until when. */
    static final Map<Integer, double[]> WANDER = new HashMap<>();

    /** Her box in the world (her grid's corners where she lies now), a block wider all round. */
    static AABB box(ShipEntity ship) {
        ShipGrid g = ship.grid;
        double[] w = new double[3];
        double x0 = Double.MAX_VALUE;
        double y0 = Double.MAX_VALUE;
        double z0 = Double.MAX_VALUE;
        double x1 = -Double.MAX_VALUE;
        double y1 = -Double.MAX_VALUE;
        double z1 = -Double.MAX_VALUE;
        for (int k = 0; k < 8; k++) {
            ship.physics.toWorld((k & 1) == 0 ? 0 : g.sx, (k & 2) == 0 ? 0 : g.sy, (k & 4) == 0 ? 0 : g.sz, w);
            x0 = Math.min(x0, w[0]);
            y0 = Math.min(y0, w[1]);
            z0 = Math.min(z0, w[2]);
            x1 = Math.max(x1, w[0]);
            y1 = Math.max(y1, w[1]);
            z1 = Math.max(z1, w[2]);
        }
        return new AABB(x0 - 1.0, y0 - 1.0, z0 - 1.0, x1 + 1.0, y1 + 1.0, z1 + 1.0);
    }

    /** Whether a body may come aboard her. */
    static boolean boards(Entity e) {
        if (e instanceof ItemEntity) {
            return true;
        }
        return e instanceof Mob && !(e instanceof WaterAnimal) && !(e instanceof com.hexhaki.piece.npc.LordOfTheCoast)
            && e.m_20205_() <= MOST_WIDE && e.m_20206_() <= MOST_TALL;
    }

    /** A body aboard her at (x, y, z) of her frame, standing. */
    static void board(ShipEntity ship, Entity e, double x, double y, double z) {
        ShipRider r = new ShipRider(x, y, z);
        r.width = e.m_20205_();
        r.height = e.m_20206_();
        r.onGround = true;
        ship.riders.put(e.m_19879_(), r);
        e.m_7998_(ship, true);
    }

    /**
     * The top of hers its feet came down onto since the last tick (from the higher of where they were then and are now, plus a step, down
     * to just under them), not falling up: NaN if none. The way down is her own blocks' (ShipRider.collide).
     */
    static double landing(ShipEntity ship, Entity e, double[] local) {
        if (e.m_20184_().f_82480_ > 0.05) {
            return Double.NaN;
        }
        double[] was = new double[3];
        ship.physics.toLocal(e.f_19854_, e.f_19855_, e.f_19856_, was);
        double from = Math.max(local[1], was[1]) + ShipRider.STEP;
        double down = Math.min(8.0, from - local[1] + 0.1);
        ShipRider probe = new ShipRider(local[0], from, local[2]);
        probe.width = e.m_20205_();
        probe.height = Math.min(e.m_20206_(), 0.5);
        double[] d = probe.collide(ship.grid, local[0], from, local[2], 0.0, -down, 0.0);
        if (d[1] > -down + 1.0E-6) {
            return from + d[1];
        }
        return Double.NaN;
    }

    /**
     * 4.4.4: a follower catching up with whom it follows, who is aboard a ship: aboard her beside them, on her deck (a free place within
     * two blocks of them where its feet stand on her blocks and nothing of hers is in its way). False if they are not aboard or there
     * is no room (it is then put at their feet as before).
     */
    public static boolean boardBeside(Entity leader, Entity follower) {
        if (!(leader.m_20202_() instanceof ShipEntity ship) || ship.grid == null || ship.physics == null) {
            return false;
        }
        ShipRider at = ship.riders.get(leader.m_19879_());
        if (at == null) {
            return false;
        }
        double half = follower.m_20205_() * 0.5;
        double height = follower.m_20206_();
        for (int ring = 1; ring <= 4; ring++) {
            double rr = ring * 0.6;
            for (int k = 0; k < 8 * ring; k++) {
                double a = Math.PI * 2.0 * k / (8 * ring);
                double x = at.x + Math.cos(a) * rr;
                double z = at.z + Math.sin(a) * rr;
                ShipRider probe = new ShipRider(x, at.y + 1.0, z);
                probe.width = follower.m_20205_();
                probe.height = 0.5;
                double[] d = probe.collide(ship.grid, x, at.y + 1.0, z, 0.0, -2.2, 0.0);
                if (d[1] <= -2.2 + 1.0E-6) {
                    continue; // nothing of hers under it there
                }
                double top = at.y + 1.0 + d[1];
                if (ShipRider.meet(ship.grid, x, top + 1.0E-4, z, half, height) != null) {
                    continue; // something of hers in its way
                }
                if (follower.m_20159_()) {
                    follower.m_8127_();
                }
                double[] w = new double[3];
                ship.physics.toWorld(x, top, z, w);
                follower.m_6034_(w[0], w[1], w[2]);
                board(ship, follower, x, top, z);
                return true;
            }
        }
        return false;
    }

    /** Each tick of hers: everything not aboard that meets her blocks comes aboard or is pushed out. */
    static void tick(ShipEntity ship, ServerLevel level) {
        ShipGrid g = ship.grid;
        double[] local = new double[3];
        double[] w = new double[3];
        for (Entity e : level.m_45976_(Entity.class, box(ship))) {
            if (e == ship || e instanceof ShipEntity || e instanceof Player || e.m_20159_() || e.m_20160_() || !e.m_6084_()) {
                continue;
            }
            ship.physics.toLocal(e.m_20185_(), e.m_20186_(), e.m_20189_(), local);
            double[] m = ShipRider.meet(g, local[0], local[1], local[2], e.m_20205_() * 0.5, e.m_20206_());
            if (boards(e) && (m == null || Double.isNaN(m[2]))) {
                // 4.4.4: its feet came down onto one of her tops this tick (however fast it fell: from where they were a tick ago),
                // or rest right on one: aboard (it fell through her before, landing between two ticks' probes)
                double top = landing(ship, e, local);
                if (!Double.isNaN(top)) {
                    board(ship, e, local[0], top, local[2]);
                    continue;
                }
            }
            if (m == null) {
                continue;
            }
            if (!Double.isNaN(m[2]) && boards(e)) {
                board(ship, e, local[0], m[2], local[2]);
                continue;
            }
            if (Math.abs(m[0]) + Math.abs(m[1]) + Math.abs(m[3]) < 1.0E-9) {
                continue;
            }
            ship.physics.turn(m[0], m[3], m[1], w);
            e.m_6034_(e.m_20185_() + w[0], e.m_20186_() + w[1], e.m_20189_() + w[2]);
            // its way into her taken off (and her own way given it, so she pushes what she sails into)
            double len = Math.sqrt(w[0] * w[0] + w[2] * w[2]);
            if (len > 1.0E-9) {
                double nx = w[0] / len;
                double nz = w[2] / len;
                Vec3 v = e.m_20184_();
                double into = v.f_82479_ * nx + v.f_82481_ * nz;
                double shipInto = (ship.physics.vx * nx + ship.physics.vz * nz) * 0.05;
                double want = Math.max(into, shipInto);
                e.m_20334_(v.f_82479_ + (want - into) * nx, v.f_82480_, v.f_82481_ + (want - into) * nz);
                e.f_19864_ = true;
            }
        }
    }

    /**
     * One tick of a mob or an item aboard (not a player): it walks or lies in her frame (ShipRider: her blocks, a step up, gravity,
     * never off an edge for a mob); off her (fallen past her side or keel) it goes overboard with her way.
     */
    static void ride(ShipEntity ship, Entity e, ShipRider r) {
        double forward = 0.0;
        double heading = 0.0;
        boolean mob = e instanceof Mob;
        if (e instanceof Mob m) {
            double[] steer = steer(ship, m, r);
            forward = steer[0];
            heading = steer[1];
        }
        r.step(ship.grid, forward, 0.0, heading, false, mob, false);
        if (r.overboard(ship.grid)) {
            ship.letGo(e);
            e.m_20334_(ship.physics.vx * 0.05, 0.0, ship.physics.vz * 0.05);
            e.f_19864_ = true;
            WANDER.remove(e.m_19879_());
            return;
        }
        if (mob && forward > 0.0 && e instanceof LivingEntity living) {
            // it faces where it walks (her frame's heading back into the world's)
            float yaw = (float) (Math.toDegrees(heading) - Math.toDegrees(ship.physics.yaw));
            living.m_146922_(yaw);
            living.f_20883_ = yaw;
            living.f_20885_ = yaw;
        }
    }

    /** A mob's walk aboard: {forward, heading (her frame)}. */
    static double[] steer(ShipEntity ship, Mob mob, ShipRider r) {
        // 4.4.4: one who follows someone aboard with it walks after them (stopping beside them)
        if (mob instanceof Crew crew) {
            net.minecraft.world.entity.Entity leader = crew.crewLeader();
            ShipRider l = leader == null || leader.m_20202_() != ship ? null : ship.riders.get(leader.m_19879_());
            if (l != null) {
                double dx = l.x - r.x;
                double dz = l.z - r.z;
                double d = Math.sqrt(dx * dx + dz * dz);
                return new double[] {d > 2.0 ? CHASE : 0.0, Math.atan2(-dx, dz)};
            }
        }
        // 4.5.8: a fighter's own foe (a boarder's, or a crew's against a player who boarded her), else Minecraft's target
        LivingEntity target = mob instanceof Crew fighter && fighter.crewFoe() != null ? fighter.crewFoe() : mob.m_5448_();
        if (target != null && target.m_20202_() == ship && ship.riders.get(target.m_19879_()) != null) {
            ShipRider t = ship.riders.get(target.m_19879_());
            double dx = t.x - r.x;
            double dz = t.z - r.z;
            double d = Math.sqrt(dx * dx + dz * dz);
            return new double[] {d > CLOSE ? CHASE : 0.0, Math.atan2(-dx, dz)};
        }
        double[] w = WANDER.get(mob.m_19879_());
        long now = mob.m_9236_().m_46467_();
        if (w == null || now > w[2]) {
            java.util.Random rnd = new java.util.Random(now * 31 + mob.m_19879_());
            w = new double[] {rnd.nextDouble() * Math.PI * 2.0, rnd.nextBoolean() ? 1.0 : 0.0, now + 60 + rnd.nextInt(80)};
            WANDER.put(mob.m_19879_(), w);
        }
        return new double[] {w[1] > 0.5 ? STROLL : 0.0, w[0]};
    }
}
