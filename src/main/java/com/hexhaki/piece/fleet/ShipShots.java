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
package com.hexhaki.piece.fleet;

import com.hexhaki.piece.mixin.ArrowAccessor;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.AbstractHurtingProjectile;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.ProjectileImpactEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Minecraft's own shots (arrows, tridents, whatever is thrown, fireballs) and a ship: her planks stop them as a wall of blocks does
 * (ShipType.shotMet), from the sea under her keel as from her own hold. A ship is an entity, so Minecraft's flight knows nothing of them:
 * <ul>
 *   <li>every tick of a flight, both sides, the way flown in the last one is looked over (mixin/ProjectileMixin); where it met her the shot is
 *       set back and does there what it does on a block: a snowball bursts, a fireball blows up, an arrow or a trident sticks;</li>
 *   <li>whom a shot reaches only through her planks it does not hit ({@link #shielded});</li>
 *   <li>one that sticks in her sails along with her, can be taken out again and goes when any arrow does;</li>
 *   <li>a monster off her sees nobody through her hull ({@link #hidden}), so nothing is thrown at them from under her.</li>
 * </ul>
 */
@Mod.EventBusSubscriber(modid = "hexhaki")
public final class ShipShots {
    /** How deep in her planks a point stands that was stopped (blocks back along its way, so that it is seen to stand in them). */
    private static final double BACK = 0.02;

    private ShipShots() {
    }

    /** A tick of {@code shot}'s flight begins: where on a hull its last one ended, or null. One stuck in her is kept in its place. */
    public static BlockHitResult met(Projectile shot) {
        Level level = shot.m_9236_();
        if (Decks.ships(level).isEmpty() || !(shot instanceof AbstractArrow || shot instanceof ThrowableProjectile
            || shot instanceof AbstractHurtingProjectile)) {
            return null;
        }
        DeckState st = Decks.state(shot);
        if (shot instanceof AbstractArrow arrow) {
            if (arrow.m_36797_()) { // a trident on its way back to its owner's hand: nothing stops it
                st.stuckTo = -1;
                st.shotSeen = false;
                return null;
            }
            if (st.stuckTo >= 0) {
                ride(arrow, st);
                return null;
            }
            if (((ArrowAccessor) arrow).hexpiece$inGround()) {
                st.shotSeen = false;
                return null;
            }
        }
        Vec3 now = shot.m_20182_();
        Vec3 was = st.shotSeen ? new Vec3(st.shotX, st.shotY, st.shotZ) : null;
        st.shotSeen = true;
        st.shotX = now.f_82479_;
        st.shotY = now.f_82480_;
        st.shotZ = now.f_82481_;
        if (was == null || was.m_82557_(now) < 1e-8 || was.m_82557_(now) > 400.0) {
            return null; // (just let go; at rest; or put somewhere else altogether)
        }
        FleetShip[] ship = new FleetShip[1];
        double u = first(level, was, now, true, ship);
        if (u < 0.0) {
            return null;
        }
        double back = Math.max(0.0, u - BACK / Math.max(BACK, Math.sqrt(was.m_82557_(now))));
        Vec3 at = was.m_82549_(now.m_82546_(was).m_82490_(back));
        shot.m_6034_(at.f_82479_, at.f_82480_, at.f_82481_);
        st.shotSeen = false;
        st.stuckTo = ship[0].m_19879_();
        return new BlockHitResult(at, Direction.UP, BlockPos.m_274561_(at.f_82479_, at.f_82480_, at.f_82481_), false);
    }

    /** {@code shot} has done on her planks what it does on a block (Projectile.onHit): it flies no further, and an arrow stands in her. */
    public static void struck(Projectile shot, BlockHitResult hit) {
        shot.m_20256_(Vec3.f_82478_);
        DeckState st = Decks.state(shot);
        FleetShip ship = Decks.ship(shot.m_9236_(), st.stuckTo);
        if (ship == null || !(shot instanceof AbstractArrow arrow)) {
            st.stuckTo = -1;
            return;
        }
        double[] l = new double[3];
        ship.frame.toLocal(hit.m_82450_().f_82479_, hit.m_82450_().f_82480_, hit.m_82450_().f_82481_, l);
        st.stuckX = l[0];
        st.stuckY = l[1];
        st.stuckZ = l[2];
        double yaw = Math.toRadians(shot.m_146908_());
        ship.frame.vecToLocal(Math.sin(yaw), 0.0, Math.cos(yaw), l);
        st.stuckYaw = Math.atan2(l[0], l[2]);
        ride(arrow, st);
    }

    /** An arrow in her planks: where she has carried it, still in the ground to Minecraft (picked up, and gone in a minute, as any). */
    private static void ride(AbstractArrow arrow, DeckState st) {
        FleetShip ship = Decks.ship(arrow.m_9236_(), st.stuckTo);
        ArrowAccessor held = (ArrowAccessor) arrow;
        if (ship == null || !ship.solid() || !ship.m_6084_()) {
            st.stuckTo = -1;
            st.shotSeen = false;
            held.hexpiece$inGround(false); // she is gone: it falls
            return;
        }
        double[] w = new double[3];
        ship.frame.toWorld(st.stuckX, st.stuckY, st.stuckZ, w);
        arrow.m_6034_(w[0], w[1], w[2]);
        ship.frame.vecToWorld(Math.sin(st.stuckYaw), 0.0, Math.cos(st.stuckYaw), w);
        arrow.m_146922_((float) Math.toDegrees(Math.atan2(w[0], w[2])));
        arrow.m_20256_(Vec3.f_82478_);
        held.hexpiece$inGround(true);
        held.hexpiece$lastState(arrow.m_9236_().m_8055_(arrow.m_20183_())); // (the block it stands in is the one it struck: it does not fall)
    }

    /** What a shot reaches only through her planks it does not hit. Asked before anybody else hears of the blow. */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void shielded(ProjectileImpactEvent event) {
        if (event.getRayTraceResult().m_6662_() != HitResult.Type.ENTITY) {
            return;
        }
        Projectile shot = event.getProjectile();
        if (Decks.ships(shot.m_9236_()).isEmpty()) {
            return;
        }
        Vec3 from = shot.m_20182_();
        if (first(shot.m_9236_(), from, event.getRayTraceResult().m_82450_(), false, new FleetShip[1]) >= 0.0) {
            event.setImpactResult(ProjectileImpactEvent.ImpactResult.SKIP_ENTITY);
            event.setCanceled(true);
        }
    }

    /** How far along (0 to 1) the way from a to b the first ship's planks are met, or -1. {@code flown}: a way flown while she moved on. */
    private static double first(Level level, Vec3 a, Vec3 b, boolean flown, FleetShip[] who) {
        AABB box = new AABB(Math.min(a.f_82479_, b.f_82479_), Math.min(a.f_82480_, b.f_82480_), Math.min(a.f_82481_, b.f_82481_),
            Math.max(a.f_82479_, b.f_82479_), Math.max(a.f_82480_, b.f_82480_), Math.max(a.f_82481_, b.f_82481_)).m_82400_(0.5);
        double best = -1.0;
        double[] s = null;
        double[] e = null;
        for (FleetShip ship : Decks.ships(level)) {
            if (!ship.solid() || !ship.m_6084_() || !ship.near(box, 1.0)) {
                continue;
            }
            if (s == null) {
                s = new double[3];
                e = new double[3];
            }
            // (as she lay when it set out and as she lies now: a hull under way neither runs past a shot nor is run through)
            (flown ? ship.before : ship.frame).toLocal(a.f_82479_, a.f_82480_, a.f_82481_, s);
            ship.frame.toLocal(b.f_82479_, b.f_82480_, b.f_82481_, e);
            double u = ship.met().shotMet(s[0], s[1], s[2], e[0], e[1], e[2]);
            if (u >= 0.0 && (best < 0.0 || u < best)) {
                best = u;
                who[0] = ship;
            }
        }
        return best;
    }

    /** Whether a hull hides {@code whom} from {@code watcher}, a monster that is not aboard her itself (mixin/LivingEntityMixin). */
    public static boolean hidden(LivingEntity watcher, Entity whom) {
        return watcher instanceof Enemy && !Decks.ships(watcher.m_9236_()).isEmpty()
            && HullRay.blocks(watcher.m_9236_(), watcher.m_146892_(), whom.m_146892_()) && Decks.aboard(watcher) == null;
    }
}
