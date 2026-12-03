package com.hexhaki.piece.ship;

import com.hexhaki.piece.npc.CrewOrders;
import com.hexhaki.piece.npc.SeaFighter;
import java.util.Iterator;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * 4.9.0 (the owner: "it will spawn with the same NPCS but when Npcs spot enemies on the coast (If the cannons are lined up they'll go
 * up to it and fire). if the cannons cannot hit, they'll each jump in the water, and instantly spawn a small minecraft boat and head to
 * shore"): what the crew of a side's ship lying as the world's blocks do about an enemy ({@link #watch}, every 20 ticks with a player
 * near).
 * <ul>
 *   <li>Her enemy ({@link #target}): the nearest within {@link #SPOT} of a player of the other side or who struck her lately, a fighter
 *   of the other side, or (for her guns only) a ship of the other side within ShipDuel.FIRE_RANGE.</li>
 *   <li>A cannon of hers lined up on them ({@link #bestGun}: its barrel's swing bears, the shot reaches, nothing of the land in the
 *   way): one of her crew walks to it ({@link Gunner}: the deck behind its breech), lays it ({@link #AIM} ticks) and fires it, a shot
 *   every ShipDuel.SHOT_LEAST to SHOT_MOST ticks while it bears.</li>
 *   <li>None can hit them and they stand on the land: her crew, one after another {@link #LEAP_GAP} ticks apart, leap over her side
 *   into the sea ({@link Ashore}), a small boat (the game's own) under each where it comes down, and row for the shore at them; aground
 *   (or near them) they jump out and fight. The boats are left on the beach a while, then gone.</li>
 * </ul>
 */
final class ShipCrew {
    static final double SPOT = 80.0;
    /** Within this of the place behind its breech, the gunner is at the gun. */
    static final double AT_GUN = 0.9;
    /** Ticks to reach the gun before another of her crew is sent. */
    static final int GUN_WALK = 160;
    /** Ticks laying the gun before the first shot. */
    static final int AIM = 15;
    static final double BOAT_SPEED = 0.3;
    static final int LEAP_GAP = 6;
    /** How far out past her side (blocks) a leaper comes down in the sea. */
    static final double OUTBOARD = 3.5;
    static final int ROW_MOST = 1200;
    static final double LAND_NEAR = 3.5;
    /** Ticks a beached boat is left before it is gone. */
    static final int BOAT_KEPT = 200;

    private ShipCrew() {
    }

    /** What she fires on or goes ashore against: a body, or (her guns only) an enemy ship lying as the world's blocks. */
    static final class Target {
        final LivingEntity entity;
        final NpcShips.Npc ship;

        Target(LivingEntity entity, NpcShips.Npc ship) {
            this.entity = entity;
            this.ship = ship;
        }

        Vec3 point() {
            return this.entity != null ? this.entity.m_20182_().m_82520_(0.0, this.entity.m_20206_() * 0.5, 0.0) : this.ship.at();
        }

        boolean valid() {
            return this.entity != null ? this.entity.m_6084_() && !this.entity.m_213877_() : !this.ship.wrecked && this.ship.moored != null;
        }

        double vx() {
            return this.entity != null ? this.entity.m_20184_().f_82479_ : 0.0;
        }

        double vz() {
            return this.entity != null ? this.entity.m_20184_().f_82481_ : 0.0;
        }
    }

    // ------------------------------------------------------------------------------------------------------------------ the watch

    static void watch(ServerLevel level, NpcShips.Npc n, long now) {
        Target t = target(level, n, now);
        if (t == null) {
            if (n.gunner != null && now - n.gunSince > GUN_WALK) {
                release(n);
            }
            return;
        }
        Vec3 aim = t.point();
        BlockPos gun = bestGun(level, n, aim, t.vx(), t.vz());
        if (gun != null) {
            n.gunTarget = t;
            if (!gun.equals(n.gunAt)) {
                n.gunAt = gun;
                n.gunSince = now;
                if (n.gunner != null && n.gunner.orders instanceof Gunner g) {
                    g.arrived = -1L;
                }
            }
            if (n.gunner == null || !n.gunner.m_6084_() || !(n.gunner.orders instanceof Gunner)) {
                SeaFighter g = pickGunner(n, gun);
                if (g == null) {
                    return;
                }
                n.gunner = g;
                n.gunSince = now;
                g.orders = new Gunner(n);
            }
            return;
        }
        // none of her cannons can hit them
        release(n);
        if (t.entity == null || n.ashore || !onShore(n, t.entity)) {
            return;
        }
        n.ashore = true;
        int k = 0;
        for (SeaFighter f : n.crew) {
            if (f.m_6084_() && f.orders == null && NpcShips.aboard(n, f)) {
                f.orders = new Ashore(n, t.entity, now + (long) k * LEAP_GAP);
                k++;
            }
        }
    }

    /** Her gunner stood down (back to his own brain). */
    static void release(NpcShips.Npc n) {
        if (n.gunner != null && n.gunner.orders instanceof Gunner) {
            n.gunner.orders = null;
        }
        n.gunner = null;
        n.gunAt = null;
        n.gunTarget = null;
    }

    /** Her nearest enemy within SPOT (and FIRE_RANGE for a ship), not aboard her and not too near to shoot. */
    static Target target(ServerLevel level, NpcShips.Npc n, long now) {
        Vec3 from = n.at();
        Target best = null;
        double near = SPOT * SPOT;
        for (ServerPlayer p : level.m_6907_()) {
            double d = p.m_20182_().m_82557_(from);
            if (d >= near || p.m_7500_() || p.m_5833_() || !p.m_6084_() || NpcShips.aboard(n, p)) {
                continue;
            }
            boolean struckUs = p.m_20148_().equals(n.striker) && now - n.struck < 2400L;
            if (struckUs || NpcShips.enemyPlayer(n, p)) {
                near = d;
                best = new Target(p, null);
            }
        }
        AABB around = new AABB(from.f_82479_ - SPOT, from.f_82480_ - 32.0, from.f_82481_ - SPOT, from.f_82479_ + SPOT, from.f_82480_ + 32.0,
            from.f_82481_ + SPOT);
        for (SeaFighter f : level.m_6443_(SeaFighter.class, around, f -> f.m_6084_() && f.faction() == n.side.enemy())) {
            double d = f.m_20182_().m_82557_(from);
            if (d < near && !NpcShips.aboard(n, f)) {
                near = d;
                best = new Target(f, null);
            }
        }
        for (NpcShips.Npc other : NpcShips.SHIPS) {
            if (other == n || other.side != n.side.enemy() || other.wrecked || other.moored == null) {
                continue;
            }
            double d = other.at().m_82557_(from);
            if (d < near && d < ShipDuel.FIRE_RANGE * ShipDuel.FIRE_RANGE) {
                near = d;
                best = new Target(null, other);
            }
        }
        if (best != null && best.entity != null && near < NpcShips.NEAR_SHOT * NpcShips.NEAR_SHOT) {
            return null; // at hand: her crew fight them themselves
        }
        return best;
    }

    /** Whether {@code e} stands on the land (the coast), not on her and not in the sea. */
    static boolean onShore(NpcShips.Npc n, LivingEntity e) {
        return e.m_20096_() && !e.m_20069_() && !NpcShips.aboard(n, e) && e.m_20202_() == null;
    }

    /**
     * Her cannon lined up on {@code aim} (moving vx, vz blocks a tick): its barrel's swing bears (CannonAim.TURN), the shot reaches
     * (NpcShips.lay), and the straight line from its muzzle to them is clear of the land; the best bearing of those, or null.
     */
    static BlockPos bestGun(ServerLevel level, NpcShips.Npc n, Vec3 aim, double vx, double vz) {
        BlockPos best = null;
        double bestDot = Math.cos(CannonAim.TURN);
        int deck = n.dock == null ? Integer.MIN_VALUE : n.dock.by() + n.plan.deck() + 1;
        for (BlockPos p : n.guns) {
            if (!level.m_46805_(p) || p.m_123342_() < deck) {
                continue; // 4.9.1: a gun port in her hull under her deck (the flagship's) is out of her crew's reach
            }
            BlockState state = level.m_8055_(p);
            if (!(state.m_60734_() instanceof ShipCannonBlock)) {
                continue; // broken off
            }
            Direction facing = state.m_61143_(HorizontalDirectionalBlock.f_54117_);
            double dot = NpcShips.bears(facing.m_122429_(), facing.m_122431_(), aim.f_82479_ - (p.m_123341_() + 0.5), aim.f_82481_ - (p.m_123343_() + 0.5));
            if (dot <= bestDot) {
                continue;
            }
            double[] o = {p.m_123341_() + 0.5, p.m_123342_() + Cannons.BORE, p.m_123343_() + 0.5};
            if (NpcShips.lay(level, n, o, new double[] {facing.m_122429_(), facing.m_122431_()}, aim.f_82479_, aim.f_82480_, aim.f_82481_, vx, vz)
                == null) {
                continue;
            }
            Vec3 muzzle = new Vec3(o[0] + facing.m_122429_() * 0.9, o[1], o[2] + facing.m_122431_() * 0.9);
            BlockHitResult hit = level.m_45547_(new ClipContext(muzzle, aim, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, null));
            if (hit.m_6662_() == HitResult.Type.BLOCK && hit.m_82450_().m_82554_(aim) > 1.5) {
                continue; // the land between: it cannot hit
            }
            bestDot = dot;
            best = p;
        }
        return best;
    }

    /** The place on her deck behind {@code gun}'s breech (one block inboard of it, on its level). */
    static Vec3 stand(BlockPos gun, Direction facing) {
        return new Vec3(gun.m_123341_() + 0.5 - facing.m_122429_(), gun.m_123342_(), gun.m_123343_() + 0.5 - facing.m_122431_());
    }

    /** Of her crew on her deck with nothing else to do, the nearest to the place behind {@code gun}. */
    static SeaFighter pickGunner(NpcShips.Npc n, BlockPos gun) {
        SeaFighter best = null;
        double near = Double.MAX_VALUE;
        Vec3 at = new Vec3(gun.m_123341_() + 0.5, gun.m_123342_(), gun.m_123343_() + 0.5);
        for (SeaFighter f : n.crew) {
            if (!f.m_6084_() || f.orders != null || f.faction() != n.side || !NpcShips.aboard(n, f)) {
                continue;
            }
            double d = f.m_20182_().m_82557_(at);
            if (d < near) {
                near = d;
                best = f;
            }
        }
        return best;
    }

    static void face(LivingEntity f, double x, double z) {
        float yaw = (float) Math.toDegrees(Math.atan2(-(x - f.m_20185_()), z - f.m_20189_()));
        f.m_146922_(yaw);
        f.f_20883_ = yaw;
        f.f_20885_ = yaw;
    }

    // ------------------------------------------------------------------------------------------------------------------ the gunner

    /** One of her crew at her cannon: walks to the deck behind its breech, lays it, fires it while it bears. */
    static final class Gunner implements CrewOrders {
        final NpcShips.Npc n;
        long arrived = -1L;

        Gunner(NpcShips.Npc n) {
            this.n = n;
        }

        @Override
        public boolean drive(SeaFighter f, ServerLevel level, long now) {
            if (this.n.gunner != f || this.n.gunAt == null || this.n.gunTarget == null || this.n.wrecked || !this.n.gunTarget.valid()) {
                if (f.orders == this) {
                    f.orders = null;
                }
                return false;
            }
            LivingEntity foe = f.crewFoe();
            if (foe != null && foe.m_6084_() && foe.m_20280_(f) < 16.0) {
                release(this.n); // an enemy at hand on her deck: he fights
                return false;
            }
            BlockState state = level.m_8055_(this.n.gunAt);
            if (!(state.m_60734_() instanceof ShipCannonBlock)) {
                release(this.n);
                return false;
            }
            Direction facing = state.m_61143_(HorizontalDirectionalBlock.f_54117_);
            Vec3 stand = stand(this.n.gunAt, facing);
            double dx = f.m_20185_() - stand.f_82479_;
            double dz = f.m_20189_() - stand.f_82481_;
            if (dx * dx + dz * dz > AT_GUN * AT_GUN || Math.abs(f.m_20186_() - stand.f_82480_) > 1.5) {
                this.arrived = -1L;
                if (now - this.n.gunSince > GUN_WALK) {
                    release(this.n); // he cannot get to it: another is sent at the next look
                    return false;
                }
                if (now % 10 == 0 || f.m_21573_().m_26571_()) {
                    f.m_21573_().m_26519_(stand.f_82479_, stand.f_82480_, stand.f_82481_, 1.15);
                }
                return true;
            }
            f.m_21573_().m_26573_();
            Vec3 aim = this.n.gunTarget.point();
            face(f, aim.f_82479_, aim.f_82481_);
            if (this.arrived < 0) {
                this.arrived = now;
            }
            if (now - this.arrived >= AIM && now >= this.n.nextShot) {
                boolean fired = NpcShips.fireGun(level, this.n, this.n.gunAt, aim.f_82479_, aim.f_82480_, aim.f_82481_, this.n.gunTarget.vx(),
                    this.n.gunTarget.vz(), f.m_19879_());
                this.n.nextShot = now + (fired ? ShipDuel.SHOT_LEAST + level.m_213780_().m_188503_(ShipDuel.SHOT_MOST - ShipDuel.SHOT_LEAST + 1) : 20);
            }
            return true;
        }
    }

    // ------------------------------------------------------------------------------------------------------------------ ashore

    /** One of her crew going ashore: waits its turn, leaps over her side into the sea, rows a boat to the shore, jumps out and fights. */
    static final class Ashore implements CrewOrders {
        final NpcShips.Npc n;
        final LivingEntity target;
        final long startAt;
        int phase;
        int tick;
        double[] from;
        double[] to;
        Boat boat;
        long rowSince;
        Vec3 goal;

        Ashore(NpcShips.Npc n, LivingEntity target, long startAt) {
            this.n = n;
            this.target = target;
            this.startAt = startAt;
            this.goal = target.m_20182_();
        }

        @Override
        public boolean drive(SeaFighter f, ServerLevel level, long now) {
            if (this.target.m_6084_() && !this.target.m_213877_()) {
                this.goal = this.target.m_20182_();
            }
            if (this.phase == 0) {
                f.m_21573_().m_26573_();
                face(f, this.goal.f_82479_, this.goal.f_82481_);
                if (this.n.dock == null) {
                    f.orders = null;
                    return false;
                }
                if (now < this.startAt) {
                    return true;
                }
                // over her side toward them, out into the sea past her hull
                double[] at = this.n.dock.local(f.m_20185_(), f.m_20186_(), f.m_20189_());
                double[] them = this.n.dock.local(this.goal.f_82479_, this.goal.f_82480_, this.goal.f_82481_);
                double lx = Math.max(4.0, Math.min(this.n.plan.length() - 5.0, at[0]));
                double lz = them[2] > this.n.plan.sz() / 2.0 ? this.n.plan.sz() + OUTBOARD : -OUTBOARD;
                double[] w = this.n.dock.world(lx, 0.0, lz);
                this.from = new double[] {f.m_20185_(), f.m_20186_(), f.m_20189_()};
                this.to = new double[] {w[0], level.m_5736_() - 0.1, w[2]};
                f.keepWithin = null;
                this.phase = 1;
                this.tick = 0;
            }
            if (this.phase == 1) {
                this.tick++;
                double[] at = ShipDuel.leap(this.from, this.to, this.tick / (double) ShipDuel.LEAP_TICKS);
                f.m_6034_(at[0], at[1], at[2]);
                f.m_20334_(0.0, 0.0, 0.0);
                f.f_19789_ = 0.0F;
                face(f, this.to[0] + (this.to[0] - this.from[0]), this.to[2] + (this.to[2] - this.from[2]));
                if (this.tick < ShipDuel.LEAP_TICKS) {
                    return true;
                }
                // in the sea: a small boat under them at once
                Boat b = new Boat(level, this.to[0], this.to[1], this.to[2]);
                b.m_146922_((float) Math.toDegrees(Math.atan2(-(this.goal.f_82479_ - this.to[0]), this.goal.f_82481_ - this.to[2])));
                level.m_7967_(b);
                f.m_7998_(b, true);
                this.boat = b;
                this.n.boats.put(b, -1L);
                this.rowSince = now;
                this.phase = 2;
                return true;
            }
            // rowing for the shore at them
            Boat b = this.boat;
            if (b == null || !b.m_6084_() || f.m_20202_() != b) {
                return this.ashore(f, now, 0.0, 0.0);
            }
            double dx = this.goal.f_82479_ - b.m_20185_();
            double dz = this.goal.f_82481_ - b.m_20189_();
            double d = Math.max(1.0E-3, Math.hypot(dx, dz));
            double ux = dx / d;
            double uz = dz / d;
            if (b.f_19862_ || d < LAND_NEAR || now - this.rowSince > ROW_MOST || !sea(level, b.m_20185_() + ux * 1.6, b.m_20189_() + uz * 1.6)) {
                f.m_8127_();
                return this.ashore(f, now, ux, uz);
            }
            b.m_146922_((float) Math.toDegrees(Math.atan2(-dx, dz)));
            b.m_20256_(new Vec3(ux * BOAT_SPEED, b.m_20184_().f_82480_, uz * BOAT_SPEED));
            return true;
        }

        /** Aground: out of the boat with a hop toward them, its boat left on the beach a while; then the fighter's own brain fights. */
        boolean ashore(SeaFighter f, long now, double ux, double uz) {
            if (this.boat != null) {
                this.n.boats.put(this.boat, now);
            }
            f.m_20256_(new Vec3(ux * 0.35, 0.42, uz * 0.35));
            f.f_19864_ = true;
            f.orders = null;
            if (this.target.m_6084_()) {
                f.hunt(this.target);
            }
            return true;
        }
    }

    /** Whether the sea is under (x, z): the block just under the sea's level is water. */
    static boolean sea(ServerLevel level, double x, double z) {
        BlockState st = level.m_8055_(BlockPos.m_274561_(x, level.m_5736_() - 1, z));
        return st.m_60734_() == Blocks.f_49990_;
    }

    /** Every 20 ticks: her boats left on the beach long enough gone; a boat whose rower is gone counted as beached. */
    static void boats(ServerLevel level, NpcShips.Npc n, long now) {
        for (Iterator<Map.Entry<Boat, Long>> it = n.boats.entrySet().iterator(); it.hasNext(); ) {
            Map.Entry<Boat, Long> e = it.next();
            Boat b = e.getKey();
            if (!b.m_6084_() || b.m_213877_()) {
                it.remove();
                continue;
            }
            if (e.getValue() < 0 && b.m_20197_().isEmpty()) {
                e.setValue(now);
            }
            if (e.getValue() >= 0 && now - e.getValue() > BOAT_KEPT && b.m_20197_().isEmpty()) {
                b.m_146870_();
                it.remove();
            }
        }
    }
}
