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

import com.hexhaki.fruit.FruitMove;
import com.hexhaki.fx.Impact;
import com.hexhaki.piece.network.PieceNetwork;
import com.hexhaki.piece.network.S2CLock;
import com.hexhaki.piece.sandworm.WormForm;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.server.ServerStoppingEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * The SandWorm's moves. All damage, every pull and throw on the server, on the ticks the clips strike (WormForm's *_AT); drawn by
 * client/sandworm/WormMoveFx ({@link #VORTEX} to {@link #BOLT}). With the Conqueror's Haki and Ryou on, its lightning out of every strike
 * and burst (ConquerorAura.mixed), thrown outward from each eruption and shockwave.
 *
 * <p>As a human: X Abyssal Attraction, C Subterranean Rupture, V the Itsumade's Abyss Teleport (server/ItsuGates). In its form: X Abyssal
 * Devourer (held), C Subterranean Horror (C again to erupt), V Cataclysmic Body Slam, the lunge bite (LMB) and the tail lash (RMB).
 */
@Mod.EventBusSubscriber(modid = "hexhaki")
public final class WormMoves {
    /** S2CUoFx kinds (client/sandworm/WormMoveFx; 640 and 641 are server/WormServer's). */
    /**
     * A suction vortex on its user (drawn from the hand, or the maw in its form, along the look): id 0 the human's, 1 the form's, 2
     * stop the user's; bx the ticks it charges, size its reach, ticks its life.
     */
    public static final int VORTEX = 642;
    /** A repulsive blast: x, y, z its middle, a its way, size its reach. */
    public static final int BLAST = 643;
    /** One stretch of a rupture: x, y, z its middle on the ground, a its way, size its width, bx its length, ticks its life, id its seed. */
    public static final int CRACK = 644;
    /** The ground cracking over the worm under it: x, y, z, ticks its life. */
    public static final int FRACTURE = 645;
    /** An eruption out of the ground: x, y, z its middle, size its radius, ticks its life. */
    public static final int ERUPTION = 646;
    /** A shockwave over the ground: x, y, z its middle, size its reach, bx the ticks it takes, by 1 the body slam's (heavier). */
    public static final int WAVE = 647;
    /** Dark red energy gathering on a raised hand (x, y, z the user's feet; its own client follows the hand) for ticks. */
    public static final int GLOW = 648;
    /** Its lightning (black, crimson at its edge): x, y, z where it leaves, a where it strikes. */
    public static final int BOLT = 649;
    /** The colour its lightning is drawn in (haki/Bolt.tinted: a black body, this at its edge): crimson. */
    public static final int BOLT_COLOUR = 0xC0142C;

    // ---- the human's numbers
    public static final int ATTRACT_COOL = 300;
    static final int ATTRACT_CHARGE = 30;
    static final int ATTRACT_PULL = 30;
    public static final double ATTRACT_REACH = 20.0;
    static final double ATTRACT_CONE = 0.82; // cos 35 degrees
    static final double ATTRACT_BLAST = 6.0;
    static final float ATTRACT_DAMAGE = 10.0F;
    public static final int RUPTURE_COOL = 400;
    static final int RUPTURE_CHARGE = 40;
    public static final int RUPTURE_STEPS = 10;
    public static final double RUPTURE_STEP = 2.5;
    public static final double RUPTURE_WIDE = 5.0;
    static final int RUPTURE_LIFE = 70;
    static final float RUPTURE_DAMAGE = 9.0F;
    // ---- the form's
    public static final int DEVOUR_COOL = 600;
    public static final int DEVOUR_MOST = 120;
    static final int DEVOUR_LEAST = 10;
    public static final double DEVOUR_REACH = 40.0;
    static final double DEVOUR_CONE = 0.866; // cos 30 degrees
    static final double DEVOUR_JAWS = 7.5;
    static final float DEVOUR_DAMAGE = 26.0F;
    static final double DEVOUR_WAVE = 12.0;
    public static final int HORROR_COOL = 500;
    public static final int HORROR_MOST = 160;
    static final int HORROR_LEAST = 10;
    public static final double HORROR_RADIUS = 8.0;
    static final float HORROR_DAMAGE = 18.0F;
    public static final int SLAM_COOL = 800;
    public static final double SLAM_RADIUS = 15.0;
    static final int SLAM_SPREAD = 12;
    static final float SLAM_DAMAGE = 20.0F;
    public static final int SLAM_STUN = 40;
    static final float SWEEP_DAMAGE = 8.0F;
    static final float BITE_DAMAGE = 14.0F;
    static final float LASH_DAMAGE = 10.0F;
    static final double BITE_REACH = 4.5;
    static final double LASH_REACH = 9.0;

    static final class State {
        long busyUntil;
        /** Abyssal Devourer: when its charge began (-1 none), when its suction began (-1 not yet), whether X is still held. */
        long devourFrom = -1;
        long suckFrom = -1;
        boolean holding;
        /** Subterranean Horror: when it went under (-1 not under; the dive before it: diveFrom). */
        long diveFrom = -1;
        long underFrom = -1;
        /** The tail lash: which side next (true the left). */
        boolean left = true;
    }

    private static final Map<UUID, State> STATES = new HashMap<>();
    /** Who is under the ground now (Subterranean Horror): nothing reaches them, no creature keeps them as its target. */
    private static final Set<UUID> UNDER = new HashSet<>();
    private static int seeds = 1 << 27;

    private WormMoves() {
    }

    static State state(ServerPlayer player) {
        return STATES.computeIfAbsent(player.m_20148_(), id -> new State());
    }

    static long now(ServerPlayer player) {
        return player.m_9236_().m_46467_();
    }

    static boolean ready(ServerPlayer player, FruitMove move) {
        return UoMoves.ready(player, move);
    }

    static void cool(ServerPlayer player, FruitMove move, int ticks) {
        UoMoves.cool(player, move, ticks);
    }

    static void fx(ServerPlayer player, int kind, int id, Vec3 at, Vec3 a, double bx, double by, double bz, double size, int ticks) {
        HieMoves.fx(player, kind, id, at, a, bx, by, bz, size, ticks);
    }

    /** Whether {@code player} is under the ground now (Subterranean Horror). */
    public static boolean under(ServerPlayer player) {
        return !UNDER.isEmpty() && UNDER.contains(player.m_20148_());
    }

    // ------------------------------------------------------------------------------------------------------ the keys

    public static void press(ServerPlayer player, int slot) {
        int phase = WormServer.phase(player);
        if (phase != WormForm.HUMAN && phase != WormForm.WORM) {
            return;
        }
        State s = state(player);
        long now = now(player);
        boolean form = phase == WormForm.WORM;
        if (form && slot == WormKit.HORROR.slot() && s.underFrom >= 0) {
            if (now - s.underFrom >= HORROR_LEAST) {
                erupt(player, s, now); // C again: out of the ground
            }
            return;
        }
        if (now < s.busyUntil) {
            return;
        }
        if (slot == WormKit.ATTRACTION.slot()) {
            if (form) {
                devourer(player, s, now);
            } else {
                attraction(player, s, now);
            }
        } else if (slot == WormKit.RUPTURE.slot()) {
            if (form) {
                horror(player, s, now);
            } else {
                rupture(player, s, now);
            }
        } else if (slot == WormKit.TELEPORT.slot()) {
            if (form) {
                bodySlam(player, s, now);
            } else {
                ItsuGates.menu(player); // the Itsumade's Abyss Teleport, its very menu
            }
        }
    }

    /** A key let go: Abyssal Devourer's X. */
    public static void release(ServerPlayer player, int slot) {
        State s = STATES.get(player.m_20148_());
        if (s != null && slot == WormKit.DEVOURER.slot()) {
            s.holding = false;
        }
    }

    /** LMB in its form: the lunge bite. */
    public static void attack(ServerPlayer player) {
        if (!WormServer.inForm(player)) {
            return;
        }
        State s = state(player);
        long now = now(player);
        if (now < s.busyUntil || s.underFrom >= 0 || s.diveFrom >= 0) {
            return;
        }
        s.busyUntil = now + WormForm.TICKS[WormForm.BITE] - 6;
        WormServer.clip(player, WormForm.BITE);
        later(player, WormForm.BITE_AT - 6, () -> {
            // the head thrown forward: the body follows a little
            if (player.m_20096_()) {
                Vec3 f = MaguMoves.flat(player);
                player.m_20256_(player.m_20184_().m_82549_(f.m_82490_(0.55)));
                player.f_19864_ = true;
            }
        });
        later(player, WormForm.BITE_AT, () -> {
            Vec3 jaws = ahead(player, 6.5, 3.0);
            ItoMoves.sound(player, jaws, WormServer.BITE, 2.0F, 0.6F);
            ShipStrikes.sphere(player, jaws, BITE_REACH, BITE_DAMAGE);
            boolean any = false;
            for (LivingEntity body : PikaMoves.foes(player, jaws, BITE_REACH)) {
                MaguMoves.hurt(player, body, BITE_DAMAGE);
                any = true;
            }
            if (any) {
                ConquerorAura.mixed(player, jaws, 2.2, 6, -1.0);
            }
        });
    }

    /** RMB in its form: the tail lash, left then right. */
    public static void use(ServerPlayer player) {
        if (!WormServer.inForm(player)) {
            return;
        }
        State s = state(player);
        long now = now(player);
        if (now < s.busyUntil || s.underFrom >= 0 || s.diveFrom >= 0) {
            return;
        }
        boolean left = s.left;
        s.left = !left;
        int clip = left ? WormForm.TAIL_LEFT : WormForm.TAIL_RIGHT;
        s.busyUntil = now + WormForm.TICKS[clip] - 8;
        WormServer.clip(player, clip);
        later(player, WormForm.LASH_AT - 4, () -> ItoMoves.sound(player, player.m_20182_(), WormServer.SLITHER, 1.4F, 0.6F));
        later(player, WormForm.LASH_AT, () -> {
            Vec3 f = MaguMoves.flat(player);
            Vec3 side = new Vec3(-f.f_82481_, 0, f.f_82479_);
            // the tail's sweep: behind the body, toward the side it swings to
            Vec3 at = player.m_20182_().m_82549_(f.m_82490_(-13.0)).m_82520_(0, 1.0, 0);
            Vec3 way = left ? side.m_82490_(-1.0) : side;
            ItoMoves.sound(player, at, WormServer.LASH, 2.2F, 0.6F);
            ShipStrikes.sphere(player, at, LASH_REACH, LASH_DAMAGE);
            for (LivingEntity body : PikaMoves.foes(player, at, LASH_REACH)) {
                MaguMoves.hurt(player, body, LASH_DAMAGE);
                body.m_20256_(way.m_82490_(1.1).m_82549_(f.m_82490_(-0.3)).m_82520_(0, 0.45, 0));
                body.f_19864_ = true;
                ConquerorAura.mixed(player, StyleCombat.middle(body), 1.8, 5, -1.0);
            }
        });
    }

    // ------------------------------------------------------------------------------------------------------ X: Abyssal Attraction

    /** Right arm out, a charge of a second and a half, the vortex dragging the cone in for a second and a half, then the blast. */
    static void attraction(ServerPlayer player, State s, long now) {
        if (!ready(player, WormKit.ATTRACTION)) {
            return;
        }
        cool(player, WormKit.ATTRACTION, ATTRACT_COOL);
        s.busyUntil = now + ATTRACT_CHARGE + ATTRACT_PULL + 6;
        ItoMoves.animate(player, "worm_attract");
        WormServer.hold(player, ATTRACT_CHARGE + ATTRACT_PULL);
        fx(player, VORTEX, 0, player.m_20182_(), Vec3.f_82478_, ATTRACT_CHARGE, 0, 0, ATTRACT_REACH, ATTRACT_CHARGE + ATTRACT_PULL);
        ItoMoves.sound(player, player.m_20182_(), WormServer.SUCK, 1.2F, 0.8F);
        for (int t = ATTRACT_CHARGE; t < ATTRACT_CHARGE + ATTRACT_PULL; t++) {
            int k = t;
            later(player, t, () -> {
                Vec3 hand = MaguMoves.fist(player);
                pull(player, hand, ATTRACT_REACH, ATTRACT_CONE, 0.32, 2.2);
                if (k % 10 == 0) {
                    ItoMoves.sound(player, hand, WormServer.SUCK, 1.4F, 0.7F + 0.05F * (k / 10));
                }
            });
        }
        later(player, ATTRACT_CHARGE + ATTRACT_PULL, () -> {
            ServerLevel level = (ServerLevel) player.m_9236_();
            Vec3 f = MaguMoves.flat(player);
            Vec3 hand = MaguMoves.fist(player);
            Vec3 mid = hand.m_82549_(f.m_82490_(2.0));
            fx(player, BLAST, 0, mid, f, 0, 0, 0, ATTRACT_BLAST, 24);
            ItoMoves.sound(player, mid, WormServer.BOOM, 2.0F, 0.9F);
            Impact.quake(level, mid, 20.0, 0.35F, 8);
            ShipStrikes.sphere(player, mid, ATTRACT_BLAST, ATTRACT_DAMAGE);
            for (LivingEntity body : PikaMoves.foes(player, mid, ATTRACT_BLAST)) {
                MaguMoves.hurt(player, body, ATTRACT_DAMAGE);
                Vec3 out = flatAway(hand, body);
                // about 10 blocks out (a thrown body keeps 0.91 of its speed a tick)
                body.m_20256_(out.m_82490_(0.95).m_82520_(0, 0.45, 0));
                body.f_19864_ = true;
            }
            ConquerorAura.mixed(player, mid, 3.0, 9, -1.0);
        });
    }

    /**
     * One tick of suction: everyone in the cone of {@code reach} along the flat look from {@code at} (within {@code cone}: the cosine of
     * its half angle) drawn toward it at up to {@code speed} blocks a tick, harder the nearer they are, held once within {@code hold}.
     */
    static void pull(ServerPlayer player, Vec3 at, double reach, double cone, double speed, double hold) {
        Vec3 f = MaguMoves.flat(player);
        for (LivingEntity body : PikaMoves.foes(player, at.m_82549_(f.m_82490_(reach * 0.5)), reach * 0.5 + 2.0)) {
            Vec3 p = StyleCombat.middle(body).m_82546_(at);
            double d = p.m_82553_();
            if (d < 1.0E-3 || d > reach) {
                continue;
            }
            double along = (p.f_82479_ * f.f_82479_ + p.f_82481_ * f.f_82481_) / Math.max(1.0E-3, Math.sqrt(p.f_82479_ * p.f_82479_
                + p.f_82481_ * p.f_82481_));
            if (along < cone && d > 3.0) {
                continue;
            }
            Vec3 in = p.m_82490_(-1.0 / d);
            Vec3 v = body.m_20184_();
            if (d <= hold) {
                body.m_20256_(v.m_82490_(0.3)); // at the hand (or the maw): held there
            } else {
                double pace = speed * (0.55 + 0.45 * (1.0 - d / reach));
                body.m_20256_(new Vec3(in.f_82479_ * pace, Math.max(v.f_82480_ * 0.5, in.f_82480_ * pace + 0.04), in.f_82481_ * pace));
            }
            body.f_19864_ = true;
            body.f_19789_ = 0.0F;
        }
    }

    // ------------------------------------------------------------------------------------------------------ C: Subterranean Rupture

    /** Right arm raised for two seconds, then struck down: a rupture runs 25 blocks out, 5 wide, a stretch of it each tick. */
    static void rupture(ServerPlayer player, State s, long now) {
        if (!ready(player, WormKit.RUPTURE)) {
            return;
        }
        cool(player, WormKit.RUPTURE, RUPTURE_COOL);
        s.busyUntil = now + RUPTURE_CHARGE + 10;
        ItoMoves.animate(player, "worm_rupture");
        WormServer.hold(player, RUPTURE_CHARGE + 4);
        fx(player, GLOW, 0, player.m_20182_(), Vec3.f_82478_, 0, 0, 0, 0, RUPTURE_CHARGE);
        ItoMoves.sound(player, player.m_20182_(), WormServer.DIG_SOUND, 1.0F, 0.6F);
        later(player, RUPTURE_CHARGE - 10, () -> ItoMoves.sound(player, player.m_20182_(), WormServer.SUCK, 0.8F, 1.3F));
        later(player, RUPTURE_CHARGE, () -> {
            ServerLevel level = (ServerLevel) player.m_9236_();
            Vec3 from = player.m_20182_();
            Vec3 way = MaguMoves.flat(player);
            Set<Integer> struck = new HashSet<>();
            ItoMoves.sound(player, from, WormServer.EMERGE, 1.8F, 0.8F);
            Impact.quake(level, from, 24.0, 0.4F, 10);
            ConquerorAura.mixed(player, from.m_82549_(way.m_82490_(1.0)), 2.4, 6, -0.2);
            double y = from.f_82480_;
            for (int k = 1; k <= RUPTURE_STEPS; k++) {
                double out = RUPTURE_STEP * (k - 0.5);
                int step = k;
                later(player, k - 1, () -> {
                    Vec3 guess = new Vec3(from.f_82479_ + way.f_82479_ * out, y, from.f_82481_ + way.f_82481_ * out);
                    Vec3 ground = MaguMoves.ground(level, guess, 3.0, 5.0);
                    if (ground == null) {
                        return; // over a drop: no ground to break
                    }
                    int seed = player.m_19879_() * 977 + step * 131 + (int) (now & 0xFFFF);
                    fx(player, CRACK, seed, ground, way, RUPTURE_STEP, 0, 0, RUPTURE_WIDE, RUPTURE_LIFE);
                    if (step % 3 == 1) {
                        ItoMoves.sound(player, ground, WormServer.CRACK_SOUND, 1.4F, 0.7F + 0.03F * step);
                    }
                    for (LivingEntity body : inBox(player, ground.m_82546_(way.m_82490_(RUPTURE_STEP * 0.5)), way, 0.0, RUPTURE_STEP,
                        RUPTURE_WIDE * 0.5)) {
                        if (struck.add(body.m_19879_())) {
                            MaguMoves.hurt(player, body, RUPTURE_DAMAGE);
                            body.m_20256_(new Vec3(body.m_20184_().f_82479_ * 0.3, 0.95, body.m_20184_().f_82481_ * 0.3));
                            body.f_19864_ = true;
                        }
                    }
                    ShipStrikes.sphere(player, ground.m_82520_(0, 1.0, 0), RUPTURE_WIDE * 0.5, RUPTURE_DAMAGE);
                    if (step % 3 == 0 || step == RUPTURE_STEPS) {
                        ConquerorAura.mixed(player, ground.m_82520_(0, 1.0, 0), 2.4, 6, -0.2);
                    }
                });
            }
        });
    }

    // ------------------------------------------------------------------------------------------------------ X (form): Abyssal Devourer

    /** The jaws open for two and a half seconds; then the suction for as long as X is held (six seconds at most); then the bite. */
    static void devourer(ServerPlayer player, State s, long now) {
        if (!ready(player, WormKit.DEVOURER) || s.devourFrom >= 0 || s.underFrom >= 0 || s.diveFrom >= 0) {
            return;
        }
        s.devourFrom = now;
        s.suckFrom = -1;
        s.holding = true;
        s.busyUntil = Long.MAX_VALUE; // until the bite is over
        WormServer.clip(player, WormForm.DEVOUR_CHARGE);
        WormServer.hold(player, WormForm.TICKS[WormForm.DEVOUR_CHARGE] + 4);
        fx(player, VORTEX, 1, mouth(player), Vec3.f_82478_, WormForm.TICKS[WormForm.DEVOUR_CHARGE], 0, 0, DEVOUR_REACH,
            WormForm.TICKS[WormForm.DEVOUR_CHARGE] + DEVOUR_MOST);
        ItoMoves.sound(player, player.m_20182_(), WormServer.ROAR, 2.4F, 0.7F);
    }

    static void devourTick(ServerPlayer player, State s, long now) {
        if (s.suckFrom < 0) {
            if (now - s.devourFrom >= WormForm.TICKS[WormForm.DEVOUR_CHARGE]) {
                s.suckFrom = now;
                WormServer.clip(player, WormForm.DEVOUR_LOOP);
            }
            return;
        }
        long t = now - s.suckFrom;
        if (t >= DEVOUR_MOST || !s.holding && t >= DEVOUR_LEAST) {
            devourBite(player, s, now);
            return;
        }
        WormServer.hold(player, 4);
        Vec3 maw = mouth(player);
        pull(player, maw, DEVOUR_REACH, DEVOUR_CONE, 0.45, 3.0);
        if (t % 30 == 0) {
            ItoMoves.sound(player, maw, WormServer.SUCK, 2.4F, 0.6F);
        }
        if (t % 11 == 0) {
            // now and then the abyss's lightning through the vortex
            ServerLevel level = (ServerLevel) player.m_9236_();
            Vec3 f = MaguMoves.flat(player);
            double out = 8.0 + level.m_213780_().m_188500_() * (DEVOUR_REACH - 12.0);
            double side = (level.m_213780_().m_188500_() - 0.5) * out * 0.8;
            Vec3 spot = maw.m_82549_(f.m_82490_(out)).m_82520_(-f.f_82481_ * side, 0, f.f_82479_ * side);
            fx(player, BOLT, 0, spot.m_82520_(0, 5.0 + level.m_213780_().m_188500_() * 3.0, 0), spot.m_82520_(0, -2.0, 0), 0, 0, 0, 0, 0);
        }
    }

    /** X let go (or the six seconds up): the maw slams shut on whoever is in it, a shockwave out of it. */
    static void devourBite(ServerPlayer player, State s, long now) {
        s.devourFrom = -1;
        s.suckFrom = -1;
        s.busyUntil = now + WormForm.TICKS[WormForm.DEVOUR_BITE] - 4;
        cool(player, WormKit.DEVOURER, DEVOUR_COOL);
        WormServer.clip(player, WormForm.DEVOUR_BITE);
        fx(player, VORTEX, 2, player.m_20182_(), Vec3.f_82478_, 0, 0, 0, 0, 0);
        later(player, WormForm.DEVOUR_AT, () -> {
            ServerLevel level = (ServerLevel) player.m_9236_();
            Vec3 maw = mouth(player);
            ItoMoves.sound(player, maw, WormServer.BITE, 2.4F, 0.5F);
            ItoMoves.sound(player, maw, WormServer.BOOM, 2.4F, 0.7F);
            Impact.quake(level, maw, 32.0, 0.7F, 14);
            Vec3 g = MaguMoves.ground(level, maw, 1.0, 6.0);
            Vec3 centre = g != null ? g : player.m_20182_();
            fx(player, WAVE, 0, centre, Vec3.f_82478_, 8, 0, 0, DEVOUR_WAVE, 30);
            ShipStrikes.sphere(player, maw, DEVOUR_JAWS, DEVOUR_DAMAGE);
            for (LivingEntity body : PikaMoves.foes(player, maw, DEVOUR_JAWS)) {
                MaguMoves.hurt(player, body, DEVOUR_DAMAGE);
                body.m_20256_(flatAway(maw, body).m_82490_(0.4).m_82520_(0, 0.3, 0));
                body.f_19864_ = true;
            }
            wave(player, centre, DEVOUR_WAVE, 8, DEVOUR_DAMAGE * 0.25F, (body, out) -> {
                body.m_20256_(out.m_82490_(0.9).m_82520_(0, 0.4, 0));
                body.f_19864_ = true;
            });
            ConquerorAura.mixed(player, maw, 4.0, 12, -1.0);
        });
    }

    // ------------------------------------------------------------------------------------------------------ C (form): Subterranean Horror

    /** Into the ground (its dive), then under it for up to 8 seconds at twice a player's pace; C again to erupt. */
    static void horror(ServerPlayer player, State s, long now) {
        if (!ready(player, WormKit.HORROR) || s.devourFrom >= 0 || s.diveFrom >= 0) {
            return;
        }
        s.diveFrom = now;
        s.busyUntil = Long.MAX_VALUE; // until it is out again
        WormServer.clip(player, WormForm.HORROR_DIVE);
        WormServer.hold(player, WormForm.UNDER_AT);
        ItoMoves.sound(player, player.m_20182_(), WormServer.DIG_SOUND, 2.0F, 0.6F);
        later(player, 8, () -> ItoMoves.sound(player, player.m_20182_(), WormServer.DIG_SOUND, 2.0F, 0.5F));
    }

    static void horrorTick(ServerPlayer player, State s, long now) {
        if (s.underFrom < 0) {
            if (now - s.diveFrom >= WormForm.UNDER_AT) {
                s.underFrom = now;
                UNDER.add(player.m_20148_());
                WormServer.clip(player, WormForm.HORROR_TRAVEL);
                WormServer.digging(player, true);
                player.m_21195_(MobEffects.f_19597_);
                player.m_7292_(new MobEffectInstance(MobEffects.f_19609_, HORROR_MOST + 20, 0, false, false, false));
                Impact.quake((ServerLevel) player.m_9236_(), player.m_20182_(), 20.0, 0.3F, 8);
            }
            return;
        }
        long t = now - s.underFrom;
        if (t >= HORROR_MOST) {
            erupt(player, s, now);
            return;
        }
        Vec3 at = player.m_20182_();
        if (t % 3 == 0) {
            ServerLevel level = (ServerLevel) player.m_9236_();
            Vec3 g = MaguMoves.ground(level, at.m_82520_(0, 1.0, 0), 1.5, 3.0);
            fx(player, FRACTURE, ++seeds, g != null ? g : at, MaguMoves.flat(player), 0, 0, 0, 4.0, 50);
        }
        if (t % 12 == 0) {
            ItoMoves.sound(player, at, WormServer.DIG_SOUND, 1.2F, 0.5F + 0.1F * (t % 3));
        }
        if (t % 10 == 0) {
            Impact.quake((ServerLevel) player.m_9236_(), at, 14.0, 0.15F, 8); // the ground trembling over it
        }
        // nothing keeps it as its target while it is under
        if (t % 5 == 0) {
            for (Mob mob : player.m_9236_().m_6443_(Mob.class, player.m_20191_().m_82400_(40.0), m -> m.m_5448_() == player)) {
                mob.m_6710_(null);
            }
        }
    }

    /** C again (or the 8 seconds up): out of the ground, everyone within 8 crushed and thrown up. */
    static void erupt(ServerPlayer player, State s, long now) {
        s.underFrom = -1;
        s.diveFrom = -1;
        s.busyUntil = now + WormForm.TICKS[WormForm.HORROR_ERUPT] - 6;
        cool(player, WormKit.HORROR, HORROR_COOL);
        WormServer.digging(player, false);
        player.m_21195_(MobEffects.f_19609_);
        WormServer.clip(player, WormForm.HORROR_ERUPT);
        WormServer.hold(player, WormForm.ERUPT_AT + 4);
        ItoMoves.sound(player, player.m_20182_(), WormServer.DIG_SOUND, 2.4F, 0.7F);
        later(player, WormForm.ERUPT_AT, () -> {
            UNDER.remove(player.m_20148_());
            ServerLevel level = (ServerLevel) player.m_9236_();
            Vec3 at = player.m_20182_();
            Vec3 g = MaguMoves.ground(level, at.m_82520_(0, 1.0, 0), 1.5, 3.0);
            Vec3 centre = g != null ? g : at;
            fx(player, ERUPTION, ++seeds, centre, Vec3.f_82478_, 0, 0, 0, HORROR_RADIUS, 50);
            ItoMoves.sound(player, centre, WormServer.EMERGE, 3.0F, 0.7F);
            ItoMoves.sound(player, centre, WormServer.ROAR, 3.0F, 0.85F);
            Impact.quake(level, centre, 40.0, 0.8F, 18);
            ShipStrikes.sphere(player, centre, HORROR_RADIUS, HORROR_DAMAGE);
            for (LivingEntity body : PikaMoves.foes(player, centre.m_82520_(0, 1.0, 0), HORROR_RADIUS)) {
                MaguMoves.hurt(player, body, HORROR_DAMAGE);
                Vec3 out = flatAway(centre, body);
                body.m_20256_(new Vec3(out.f_82479_ * 0.35, 1.25, out.f_82481_ * 0.35));
                body.f_19864_ = true;
            }
            // the eruption's black lightning, thrown out of it
            for (int k = 0; k < 5; k++) {
                double a = k * Math.PI * 2.0 / 5 + level.m_213780_().m_188500_() * 0.6;
                double r = HORROR_RADIUS * (0.4 + 0.5 * level.m_213780_().m_188500_());
                Vec3 spot = centre.m_82520_(Math.cos(a) * r, 0.0, Math.sin(a) * r);
                fx(player, BOLT, 0, centre.m_82520_(0, 3.0, 0), spot, 0, 0, 0, 0, 0);
            }
            ConquerorAura.mixed(player, centre.m_82520_(0, 1.0, 0), 5.0, 12, -0.2);
        });
    }

    /** Nothing reaches the SandWorm while it is under the ground. */
    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void attacked(LivingAttackEvent event) {
        if (!UNDER.isEmpty() && event.getEntity() instanceof ServerPlayer player && UNDER.contains(player.m_20148_())) {
            event.setCanceled(true);
        }
    }

    // ------------------------------------------------------------------------------------------------------ V (form): Cataclysmic Body Slam

    /**
     * Rise and coil for three and a half seconds, black and crimson lightning gathering on the body; the slam (15 round, a stun of two
     * seconds); the tail's sweep (whoever still stands thrown 20 blocks).
     */
    static void bodySlam(ServerPlayer player, State s, long now) {
        if (!ready(player, WormKit.SLAM) || s.devourFrom >= 0 || s.diveFrom >= 0) {
            return;
        }
        cool(player, WormKit.SLAM, SLAM_COOL);
        s.busyUntil = now + WormForm.TICKS[WormForm.BODY_SLAM] - 10;
        WormServer.clip(player, WormForm.BODY_SLAM);
        WormServer.hold(player, WormForm.SWEEP_AT + 4);
        ItoMoves.sound(player, player.m_20182_(), WormServer.ROAR, 2.6F, 0.75F);
        ServerLevel level = (ServerLevel) player.m_9236_();
        // the charge: lightning about the body, more and more of it
        for (int t = 2; t < WormForm.SLAM_CHARGE; t += Math.max(2, 9 - t / 9)) {
            later(player, t, () -> {
                Vec3 at = player.m_20182_();
                Vec3 f = MaguMoves.flat(player);
                double along = -level.m_213780_().m_188500_() * 18.0 + 3.0;
                double side = (level.m_213780_().m_188500_() - 0.5) * 10.0;
                Vec3 spot = at.m_82549_(f.m_82490_(along)).m_82520_(-f.f_82481_ * side, 1.0 + level.m_213780_().m_188500_() * 6.0,
                    f.f_82479_ * side);
                fx(player, BOLT, level.m_213780_().m_188503_(2), spot.m_82520_((level.m_213780_().m_188500_() - 0.5) * 4.0,
                    4.0 + level.m_213780_().m_188500_() * 4.0, (level.m_213780_().m_188500_() - 0.5) * 4.0), spot, 0, 0, 0, 0, 0);
            });
        }
        later(player, 30, () -> Impact.quake(level, player.m_20182_(), 24.0, 0.2F, 20));
        later(player, 55, () -> Impact.quake(level, player.m_20182_(), 28.0, 0.35F, 20));
        later(player, WormForm.SLAM_AT, () -> {
            Vec3 at = ahead(player, 2.0, 0.0);
            Vec3 g = MaguMoves.ground(level, at.m_82520_(0, 1.0, 0), 1.0, 4.0);
            Vec3 centre = g != null ? g : at;
            fx(player, WAVE, 1, centre, Vec3.f_82478_, SLAM_SPREAD, 1, 0, SLAM_RADIUS, SLAM_SPREAD + 50);
            ItoMoves.sound(player, centre, WormServer.BOOM, 3.0F, 0.6F);
            ItoMoves.sound(player, centre, "piece.gura.quake", 2.6F, 0.7F);
            ItoMoves.sound(player, centre, WormServer.EMERGE, 2.4F, 0.6F);
            Impact.quake(level, centre, 64.0, 1.0F, 28);
            ConquerorAura.mixed(player, centre.m_82520_(0, 0.5, 0), 6.0, 14, -0.2);
            for (int k = 0; k < 8; k++) {
                double a = k * Math.PI * 2.0 / 8 + level.m_213780_().m_188500_() * 0.5;
                double r = SLAM_RADIUS * (0.3 + 0.55 * level.m_213780_().m_188500_());
                Vec3 spot = centre.m_82520_(Math.cos(a) * r, 0.0, Math.sin(a) * r);
                int tint = k % 2;
                later(player, (int) Math.round(SLAM_SPREAD * r / SLAM_RADIUS), () -> fx(player, BOLT, tint, spot.m_82520_(0,
                    7.0 + level.m_213780_().m_188500_() * 4.0, 0), spot, 0, 0, 0, 0, 0));
            }
            wave(player, centre, SLAM_RADIUS, SLAM_SPREAD, SLAM_DAMAGE, (body, out) -> {
                stun(body, SLAM_STUN);
                body.m_20256_(new Vec3(out.f_82479_ * 0.2, 0.35, out.f_82481_ * 0.2));
                body.f_19864_ = true;
            });
        });
        later(player, WormForm.SWEEP_AT, () -> {
            Vec3 centre = player.m_20182_();
            ItoMoves.sound(player, centre, WormServer.LASH, 2.6F, 0.5F);
            ItoMoves.sound(player, centre, "piece.uo.gust", 2.0F, 0.5F);
            ShipStrikes.sphere(player, centre, SLAM_RADIUS, SWEEP_DAMAGE);
            for (LivingEntity body : PikaMoves.foes(player, centre.m_82520_(0, 1.0, 0), SLAM_RADIUS)) {
                MaguMoves.hurt(player, body, SWEEP_DAMAGE);
                Vec3 out = flatAway(centre, body);
                // about 20 blocks out
                body.m_20256_(out.m_82490_(1.85).m_82520_(0, 0.55, 0));
                body.f_19864_ = true;
                ConquerorAura.mixed(player, StyleCombat.middle(body), 1.8, 5, -1.0);
            }
        });
    }

    /** Stunned {@code ticks}: no step of its own (slowed past walking), a creature's aim and path dropped, a player's keys held. */
    static void stun(LivingEntity body, int ticks) {
        body.m_7292_(new MobEffectInstance(MobEffects.f_19597_, ticks, 9, false, false, false));
        if (body instanceof Mob mob) {
            mob.m_6710_(null);
            mob.m_21573_().m_26573_();
        }
        if (body instanceof ServerPlayer player) {
            PieceNetwork.sendTo(player, new S2CLock(ticks));
        }
    }

    // ------------------------------------------------------------------------------------------------------ helpers

    /** What a shockwave does to a body it reaches ({@code out}: flat, away from its middle). */
    interface Reached {
        void hit(LivingEntity body, Vec3 out);
    }

    /** A shockwave out of {@code at} reaching {@code radius} over {@code ticks}: each body hurt once as its front passes it. */
    static void wave(ServerPlayer player, Vec3 at, double radius, int ticks, float damage, Reached reached) {
        Set<Integer> done = new HashSet<>();
        for (int k = 1; k <= ticks; k++) {
            double r = radius * k / ticks;
            later(player, k - 1, () -> {
                for (LivingEntity body : PikaMoves.foes(player, at.m_82520_(0, 1.0, 0), r)) {
                    if (done.add(body.m_19879_())) {
                        MaguMoves.hurt(player, body, damage);
                        reached.hit(body, flatAway(at, body));
                    }
                }
                ShipStrikes.sphere(player, at, r, damage * 0.5F);
            });
        }
    }

    /** Where its maw is in its form (its jaws' place in the model, turned with the body). */
    static Vec3 mouth(ServerPlayer player) {
        return ahead(player, (5.5 + WormForm.ANCHOR[2]) * WormForm.SCALE, 4.0 * WormForm.SCALE);
    }

    /** {@code out} blocks ahead of the player (flat) and {@code up} over its feet. */
    static Vec3 ahead(ServerPlayer player, double out, double up) {
        return player.m_20182_().m_82549_(MaguMoves.flat(player).m_82490_(out)).m_82520_(0, up, 0);
    }

    /** Flat, unit, from {@code at} toward {@code body} (the way it is thrown). */
    static Vec3 flatAway(Vec3 at, LivingEntity body) {
        Vec3 d = body.m_20182_().m_82546_(at);
        Vec3 f = new Vec3(d.f_82479_, 0, d.f_82481_);
        return f.m_82556_() < 1.0E-4 ? new Vec3(0, 0, 1) : f.m_82541_();
    }

    /** Foes in a box ahead of {@code at} along {@code f}: from {@code near} to {@code far} ahead, {@code half} each side. */
    static List<LivingEntity> inBox(ServerPlayer player, Vec3 at, Vec3 f, double near, double far, double half) {
        List<LivingEntity> out = new ArrayList<>();
        Vec3 mid = at.m_82549_(f.m_82490_((near + far) * 0.5)).m_82520_(0, 1.0, 0);
        for (LivingEntity body : PikaMoves.foes(player, mid, (far - near) * 0.5 + half + 1.0)) {
            Vec3 p = body.m_20182_().m_82546_(at);
            double along = p.f_82479_ * f.f_82479_ + p.f_82481_ * f.f_82481_;
            double side = -p.f_82479_ * f.f_82481_ + p.f_82481_ * f.f_82479_;
            if (along >= near - 0.3 && along <= far + body.m_20205_() * 0.5 && Math.abs(side) <= half + body.m_20205_() * 0.5
                && Math.abs(p.f_82480_) < 3.0) {
                out.add(body);
            }
        }
        return out;
    }

    static void later(ServerPlayer player, int ticks, Runnable action) {
        HieMoves.later(player, ticks, action);
    }

    // ------------------------------------------------------------------------------------------------------ the ticks

    public static void tick(ServerPlayer player) {
        State s = STATES.get(player.m_20148_());
        if (s == null) {
            return;
        }
        long now = now(player);
        boolean form = WormServer.inForm(player);
        if (s.devourFrom >= 0) {
            if (!form) {
                forget(player);
                return;
            }
            devourTick(player, s, now);
        }
        if (s.diveFrom >= 0) {
            if (!form) {
                forget(player);
                return;
            }
            horrorTick(player, s, now);
        }
    }

    /** Its moves cut short (the form gone, the fruit taken, Z pressed): out of the ground, the suction stopped. */
    public static void forget(ServerPlayer player) {
        State s = STATES.remove(player.m_20148_());
        UNDER.remove(player.m_20148_());
        if (s == null) {
            return;
        }
        if (s.devourFrom >= 0) {
            fx(player, VORTEX, 2, player.m_20182_(), Vec3.f_82478_, 0, 0, 0, 0, 0);
        }
        if (s.diveFrom >= 0) {
            WormServer.digging(player, false);
            player.m_21195_(MobEffects.f_19609_);
            WormServer.clip(player, -1);
        }
    }

    @SubscribeEvent
    public static void stopping(ServerStoppingEvent event) {
        STATES.clear();
        UNDER.clear();
    }
}
