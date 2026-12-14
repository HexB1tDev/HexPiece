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

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.server.ServerStoppingEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * The SandWorm's swallow: a body its jaws close on (Abyssal Devourer's bite, the Sand Dive's breach, the Abyssal Ambush's eruption) is
 * taken whole into the worm. Held inside it for {@link #HELD} ticks, moving with it, unseen, blind, ground down {@link #GRIND} every
 * {@link #EVERY} ticks; it strikes nothing and the walls round it do not choke it. Then the worm spits it out of its maw, thrown far
 * ahead in a burst of sand. One body at a time per worm; only what fits a maw ({@link #WIDE}, {@link #TALL}, {@link #HEALTH}).
 */
@Mod.EventBusSubscriber(modid = "hexhaki")
public final class WormBelly {
    public static final int HELD = 60;
    static final int EVERY = 10;
    static final float GRIND = 3.0F;
    static final float SPIT = 6.0F;
    /** What fits: no wider, no taller, no hardier than this. */
    public static final double WIDE = 2.0;
    public static final double TALL = 3.5;
    public static final double HEALTH = 250.0;

    /** One swallowed body: its worm, since when, until when. */
    static final class Meal {
        final ServerPlayer worm;
        final LivingEntity body;
        final long since;
        final boolean floated;

        Meal(ServerPlayer worm, LivingEntity body, long since, boolean floated) {
            this.worm = worm;
            this.body = body;
            this.since = since;
            this.floated = floated;
        }
    }

    /** By the worm's entity id. */
    private static final Map<Integer, Meal> MEALS = new HashMap<>();

    private WormBelly() {
    }

    /** Whether {@code body} fits a maw. */
    public static boolean fits(LivingEntity body) {
        return body.m_20205_() <= WIDE && body.m_20206_() <= TALL && body.m_21233_() <= HEALTH;
    }

    /** Whether {@code worm} holds a body now. */
    public static boolean full(ServerPlayer worm) {
        return !MEALS.isEmpty() && MEALS.containsKey(worm.m_19879_());
    }

    /** Whether {@code body} is inside a worm now. */
    static boolean swallowed(Entity body) {
        if (MEALS.isEmpty()) {
            return false;
        }
        for (Meal meal : MEALS.values()) {
            if (meal.body == body) {
                return true;
            }
        }
        return false;
    }

    /**
     * Of {@code bodies}, the nearest to {@code at} that fits and is not already held, swallowed whole by {@code worm}; returns it (null:
     * none, or the worm is full).
     */
    static LivingEntity swallow(ServerPlayer worm, Vec3 at, List<LivingEntity> bodies) {
        if (full(worm)) {
            return null;
        }
        LivingEntity best = null;
        double near = Double.MAX_VALUE;
        for (LivingEntity body : bodies) {
            if (!body.m_6084_() || !fits(body) || swallowed(body) || body == worm || com.hexhaki.piece.boss.BossGuard.immovable(body)) {
                continue;
            }
            double d = StyleCombat.middle(body).m_82557_(at);
            if (d < near) {
                near = d;
                best = body;
            }
        }
        if (best == null) {
            return null;
        }
        MEALS.put(worm.m_19879_(), new Meal(worm, best, worm.m_9236_().m_46467_(), best.m_20068_()));
        best.m_20242_(true);
        best.m_20256_(Vec3.f_82478_);
        best.f_19864_ = true;
        if (best instanceof Mob mob) {
            mob.m_6710_(null);
            mob.m_21573_().m_26573_();
        }
        ItoMoves.sound(worm, at, WormServer.BITE, 2.2F, 0.45F);
        ConquerorAura.mixed(worm, at, 2.6, 8, -1.0);
        return best;
    }

    /** Where a swallowed body is kept: inside the worm, on its axis, so neither pushes the other. */
    static Vec3 inside(ServerPlayer worm) {
        return worm.m_20182_().m_82520_(0, 0.6, 0);
    }

    @SubscribeEvent
    public static void tick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || MEALS.isEmpty()) {
            return;
        }
        List<Meal> done = new ArrayList<>();
        for (Meal meal : MEALS.values()) {
            ServerPlayer worm = meal.worm;
            LivingEntity body = meal.body;
            if (!worm.m_6084_() || worm.m_213877_() || !body.m_6084_() || body.m_213877_() || body.m_9236_() != worm.m_9236_()) {
                done.add(meal);
                continue;
            }
            long t = worm.m_9236_().m_46467_() - meal.since;
            if (t >= HELD) {
                done.add(meal);
                continue;
            }
            Vec3 in = inside(worm);
            body.m_6021_(in.f_82479_, in.f_82480_, in.f_82481_);
            body.m_20256_(Vec3.f_82478_);
            body.f_19789_ = 0.0F;
            body.m_7292_(new MobEffectInstance(MobEffects.f_19609_, 4, 0, false, false, false));
            body.m_7292_(new MobEffectInstance(MobEffects.f_19610_, 30, 0, false, false, false));
            body.m_7292_(new MobEffectInstance(MobEffects.f_19597_, 4, 9, false, false, false));
            if (body instanceof Mob mob) {
                mob.m_6710_(null);
                mob.m_21573_().m_26573_();
            }
            if (t > 0 && t % EVERY == 0) {
                MaguMoves.hurt(worm, body, GRIND);
                if (t % (EVERY * 2) == 0) {
                    ItoMoves.sound(worm, worm.m_20182_(), WormServer.BITE, 1.2F, 0.4F);
                }
            }
        }
        for (Meal meal : done) {
            MEALS.remove(meal.worm.m_19879_());
            spit(meal, meal.worm.m_6084_() && !meal.worm.m_213877_());
        }
    }

    /** Out of the maw: thrown far ahead in a burst of sand ({@code thrown}), or only let go where it is (the worm gone). */
    static void spit(Meal meal, boolean thrown) {
        LivingEntity body = meal.body;
        body.m_20242_(meal.floated);
        body.m_21195_(MobEffects.f_19609_);
        if (!thrown || !body.m_6084_() || body.m_213877_()) {
            return;
        }
        ServerPlayer worm = meal.worm;
        boolean form = WormServer.inForm(worm);
        Vec3 f = MaguMoves.flat(worm);
        Vec3 from = form ? WormMoves.mouth(worm) : worm.m_20182_().m_82549_(f.m_82490_(1.5)).m_82520_(0, 1.0, 0);
        if (body.m_9236_() instanceof ServerLevel level && !level.m_45756_(body, body.m_20191_().m_82386_(from.f_82479_ - body.m_20185_(),
            from.f_82480_ - body.m_20186_(), from.f_82481_ - body.m_20189_()))) {
            from = worm.m_20182_().m_82520_(0, Math.min(3.0, worm.m_20206_()), 0); // the maw in a wall: out over the worm instead
        }
        body.m_6021_(from.f_82479_, from.f_82480_, from.f_82481_);
        body.m_20256_(f.m_82490_(1.6).m_82520_(0, 0.5, 0));
        body.f_19864_ = true;
        MaguMoves.hurt(worm, body, SPIT);
        WormMoves.fx(worm, WormMoves.BLAST, 0, from, f, 0, 0, 0, 5.0, 22);
        ItoMoves.sound(worm, from, WormServer.BOOM, 2.0F, 0.8F);
        ItoMoves.sound(worm, from, WormServer.ROAR, 1.8F, 1.1F);
        ConquerorAura.mixed(worm, from, 2.6, 8, -1.0);
    }

    /** Whatever {@code worm} holds let go at once (the form ended, the fruit lost, the worm gone). */
    public static void release(ServerPlayer worm) {
        Meal meal = MEALS.remove(worm.m_19879_());
        if (meal != null) {
            spit(meal, false);
        }
    }

    /** A swallowed body strikes nothing; nothing but the worm reaches it, and the ground round it does not choke it. */
    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void attacked(LivingAttackEvent event) {
        if (MEALS.isEmpty()) {
            return;
        }
        Entity striker = event.getSource().m_7639_();
        if (striker != null && striker != event.getEntity() && swallowed(striker)) {
            event.setCanceled(true);
            return;
        }
        if (swallowed(event.getEntity())) {
            String id = event.getSource().m_19385_();
            boolean worm = false;
            for (Meal meal : MEALS.values()) {
                if (meal.body == event.getEntity() && striker == meal.worm) {
                    worm = true;
                }
            }
            if (!worm || "inWall".equals(id)) {
                event.setCanceled(true);
            }
        }
    }

    @SubscribeEvent
    public static void stopping(ServerStoppingEvent event) {
        for (Meal meal : MEALS.values()) {
            meal.body.m_20242_(meal.floated);
        }
        MEALS.clear();
    }
}
