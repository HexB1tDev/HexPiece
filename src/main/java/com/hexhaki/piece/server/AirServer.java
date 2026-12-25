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
package com.hexhaki.piece.server;

import com.hexhaki.fx.Impact;
import com.hexhaki.piece.PieceRules;
import com.hexhaki.piece.network.PieceNetwork;
import com.hexhaki.piece.network.S2CWater;
import com.hexhaki.piece.style.Hit;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * 2.4.1: the Six Powers finger pistol with Armament Haki shoots: as the
 * finger is driven in, a bullet of Haki-hardened air leaves it along the look ({@link #shoot}), {@link #SPEED} blocks a tick for
 * {@link #RANGE} blocks; it strikes the first foe along its path (hurt, a light throw) or the first block, and is gone. Every client
 * near sees it fly and strike ({@link S2CWater#AIR_SHOT}, {@link S2CWater#AIR_HIT}; {@code client/fx/AirFx}).
 */
@Mod.EventBusSubscriber(modid = "hexhaki")
public final class AirServer {
    public static final double SPEED = 4.0;
    public static final double RANGE = 18.0;
    public static final float DAMAGE = 4.0F;
    /** How close (blocks, past the body) it passes to strike. */
    static final double STRIKES = 0.3;

    static final class Bullet {
        final LivingEntity user;
        final ServerLevel level;
        final int id;
        final float damage;
        final Predicate<LivingEntity> foe;
        final DamageSource source;
        final Vec3 velocity;
        Vec3 at;
        double flown;
        /** 6.2.6: its clash (server/ClashFlights), and what is left of it after one it won. */
        ClashFlights.Flight flight;
        double left = 1.0;

        Bullet(LivingEntity user, ServerLevel level, int id, float damage, Predicate<LivingEntity> foe, DamageSource source, Vec3 at,
               Vec3 velocity) {
            this.user = user;
            this.level = level;
            this.id = id;
            this.damage = damage;
            this.foe = foe;
            this.source = source;
            this.at = at;
            this.velocity = velocity;
        }
    }

    private static final List<Bullet> FLYING = WorldMemory.of(new ArrayList<>());
    private static int next;

    private AirServer() {
    }

    /** {@code user} shoots a bullet of hardened air from its finger along its look ({@code mastery} scales its damage). */
    public static void shoot(LivingEntity user, int mastery, Predicate<LivingEntity> foe, DamageSource source) {
        shoot(user, mastery, foe, source, 0.0, 1.0F, false);
    }

    /**
     * 6.0.2: a bullet turned {@code turn} degrees off the look (to the user's left), {@code scale} of the damage; {@code plain}: of air
     * alone, with no Haki in it (Flying Finger Pistol: Plectrum's), drawn clear instead of black.
     */
    public static void shoot(LivingEntity user, int mastery, Predicate<LivingEntity> foe, DamageSource source, double turn, float scale,
                             boolean plain) {
        if (!(user.m_9236_() instanceof ServerLevel level)) {
            return;
        }
        Vec3 look = user.m_20154_();
        double a = Math.toRadians(turn);
        look = new Vec3(look.f_82479_ * Math.cos(a) + look.f_82481_ * Math.sin(a), look.f_82480_,
            -look.f_82479_ * Math.sin(a) + look.f_82481_ * Math.cos(a));
        Vec3 from = user.m_146892_().m_82549_(look.m_82490_(0.7)).m_82520_(0.0, -0.2, 0.0);
        Vec3 velocity = look.m_82490_(SPEED);
        Bullet bullet = new Bullet(user, level, ++next, DAMAGE * scale * PieceRules.masteryDamage(mastery), foe, source, from, velocity);
        bullet.flight = ClashFlights.open(user, attack(user, bullet, plain), foe, from, velocity, 0.0);
        FLYING.add(bullet);
        PieceNetwork.around(user, new S2CWater(S2CWater.AIR_SHOT, bullet.id, user.m_19879_(), plain ? 1 : 0, -1, from.f_82479_, from.f_82480_,
            from.f_82481_, (float) velocity.f_82479_, (float) velocity.f_82480_, (float) velocity.f_82481_));
        // the crack of air off the finger (a fan's side bullets under its middle one: one shot heard, not three)
        com.hexhaki.piece.PieceSounds.play(user, com.hexhaki.piece.style.FightSounds.AIR_SHOT, turn == 0.0 ? 0.7F : 0.3F, 1.0F);
    }

    /**
     * 6.2.6 (THE WILL OF BATTLE): a bullet of air as its clash sees it: a quick projectile of the style, hardened by Armament unless it is
     * plain air (then a blade's flight comes through it), with the shooter's mastery and Strength; it never goes on through
     * what it meets.
     */
    static com.hexhaki.piece.clash.Attack attack(LivingEntity user, Bullet bullet, boolean plain) {
        double mastery = 0.0;
        int points = 0;
        if (user instanceof net.minecraft.server.level.ServerPlayer player) {
            try {
                mastery = ProfileServer.of(player).mastery(ProfileServer.of(player).style()) / 1000.0;
                points = ProgressServer.points(player, com.hexhaki.piece.progress.Attribute.STRENGTH);
            } catch (RuntimeException failure) {
                com.hexhaki.piece.Guard.failed(failure, "AirServer.attack");
                mastery = 0.0;
            }
        }
        Vec3 dir = bullet.velocity.m_82541_();
        return com.hexhaki.piece.clash.Attack.flight(false, com.hexhaki.piece.clash.Attack.Weight.QUICK,
            com.hexhaki.piece.clash.ClashRules.Kind.FIST, com.hexhaki.piece.clash.Attack.Look.AIR, bullet.level.m_46467_(), RANGE, STRIKES + 0.2,
            dir.f_82479_, dir.f_82480_, dir.f_82481_, 0.0, mastery, points, plain ? com.hexhaki.piece.clash.Attack.Haki.NONE
            : com.hexhaki.piece.clash.Attack.Haki.ARMAMENT, 0, bullet.damage, false);
    }

    @SubscribeEvent
    public static void airServerTick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.level instanceof ServerLevel level) || FLYING.isEmpty()) {
            return;
        }
        for (Iterator<Bullet> it = FLYING.iterator(); it.hasNext(); ) {
            Bullet bullet = it.next();
            if (bullet.level != level) {
                continue;
            }
            try {
                if (fly(bullet)) {
                    it.remove();
                }
            } catch (RuntimeException failure) {
                com.hexhaki.piece.Guard.failed(failure, "AirServer.airServerTick");
                it.remove();
            }
        }
    }

    /** One tick of a bullet's flight; true when it is gone. */
    static boolean fly(Bullet bullet) {
        Vec3 from = bullet.at;
        Vec3 to = from.m_82549_(bullet.velocity);
        // 6.2.6: what it meets on the way (a slash, another bullet, a coated blow), before it strikes anything past that
        ClashFlights.Met met = ClashFlights.sweep(bullet.flight, from, to);
        if (met != null && met.stopped()) {
            hit(bullet, met.at(), bullet.velocity.m_82541_());
            return true;
        }
        if (met != null) {
            bullet.left = met.left();
        }
        LivingEntity struck = null;
        double first = Double.MAX_VALUE;
        AABB around = new AABB(Math.min(from.f_82479_, to.f_82479_), Math.min(from.f_82480_, to.f_82480_), Math.min(from.f_82481_, to.f_82481_),
            Math.max(from.f_82479_, to.f_82479_), Math.max(from.f_82480_, to.f_82480_), Math.max(from.f_82481_, to.f_82481_)).m_82400_(STRIKES + 1.0);
        for (LivingEntity other : bullet.level.m_6443_(LivingEntity.class, around,
            e -> e != bullet.user && e.m_6084_() && !e.m_5833_() && bullet.foe.test(e))) {
            double along = WaterServer.closest(from, to, StyleCombat.middle(other));
            Vec3 point = from.m_82549_(to.m_82546_(from).m_82490_(along));
            if (other.m_20191_().m_82400_(STRIKES).m_82390_(point) && along < first) {
                first = along;
                struck = other;
            }
        }
        BlockHitResult wall = bullet.level.m_45547_(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, bullet.user));
        double wallAt = wall != null && wall.m_6662_() == HitResult.Type.BLOCK ? wall.m_82450_().m_82554_(from) / Math.max(1.0E-6, to.m_82554_(from))
            : Double.MAX_VALUE;
        Vec3 dir = bullet.velocity.m_82541_();
        // 5.4.0: a ship's hull stops it before a body or a block behind it, and takes it (Armament Haki's air)
        Vec3 hull = ShipStrikes.hull(bullet.user, from, to, STRIKES);
        if (hull != null) {
            double hullAt = hull.m_82554_(from) / Math.max(1.0E-6, to.m_82554_(from));
            if (hullAt <= wallAt && (struck == null || hullAt < first)) {
                ShipStrikes.sphere(bullet.user, hull, STRIKES + 0.5, bullet.damage);
                hit(bullet, hull, dir);
                return true;
            }
        }
        if (struck != null && first <= wallAt) {
            Vec3 at = from.m_82549_(to.m_82546_(from).m_82490_(first));
            struck.f_19802_ = 0;
            if (struck.m_6469_(bullet.source, (float) (bullet.damage * bullet.left))) {
                Vec3 launch = new Vec3(dir.f_82479_ * 0.3, 0.06, dir.f_82481_ * 0.3);
                Impact.hit(bullet.user, struck, StyleCombat.spec(Hit.Weight.LIGHT, launch));
                Blows.felt(bullet.user, struck, Hit.Weight.LIGHT, dir, launch); // 6.0.6: the body flinches from the shot
            }
            hit(bullet, at, dir);
            return true;
        }
        if (wallAt <= 1.0) {
            hit(bullet, wall.m_82450_(), dir);
            return true;
        }
        bullet.at = to;
        bullet.flown += SPEED;
        if (bullet.flown >= RANGE) {
            hit(bullet, to, dir);
            return true;
        }
        return false;
    }

    static void hit(Bullet bullet, Vec3 at, Vec3 dir) {
        ClashFlights.close(bullet.flight);
        PieceNetwork.around(bullet.user, new S2CWater(S2CWater.AIR_HIT, bullet.id, bullet.user.m_19879_(), 0, -1, at.f_82479_, at.f_82480_,
            at.f_82481_, (float) dir.f_82479_, (float) dir.f_82480_, (float) dir.f_82481_));
        com.hexhaki.piece.PieceSounds.playAt(bullet.user, at.f_82479_, at.f_82480_, at.f_82481_, com.hexhaki.piece.style.FightSounds.PUNCH,
            0.6F, 1.25F);
    }
}
