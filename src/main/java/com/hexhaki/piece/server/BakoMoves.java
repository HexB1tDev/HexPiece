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
import com.hexhaki.piece.bakotsu.BakoForm;
import com.hexhaki.piece.hie.HieSounds;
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
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.server.ServerStoppingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * 5.8.8: the Bakotsu's moves (docs/handoff/owner-requests-5.8.3.md section 2; its numbers are starting values, to be
 * tuned). Every dash, all damage and every collision here on the server, on the ticks the clips strike (BakoForm's *_AT); the ice the
 * Ice fruit's own (its freezing: HieFreeze, its bursts, sheets and roads: HieMoves' messages, drawn by client/hie/HieFx), the rest drawn
 * by client/bakotsu/BakoMoveFx ({@link #CIRCLE} to {@link #DOMAIN}); a dash carried by the player's own client as the Ice fruit's slide
 * is. With the Conqueror's Haki and Ryou on, its lightning out of every strike and burst (ConquerorAura.mixed).
 *
 * <p>As a human: X the Itsumade's Abyss Teleport (server/ItsuGates), C Frozen Impact, V Phantom Rush, B Glacial Rupture, N Underworld
 * Pulse. In its form: X the same gates (its arrival bigger), C Absolute Zero, V Death's Gallop, B Hell's Stomp, N Frozen Underworld, the
 * bite (LMB) and the hoof slam (RMB), both chilling more with each blow ("Frozen Strikes": slowness that stacks), both half again as
 * hard as a blow of its size would be ("Enhanced Physique").
 */
@Mod.EventBusSubscriber(modid = "hexhaki")
public final class BakoMoves {
    /** S2CUoFx kinds (client/bakotsu/BakoMoveFx; 600 and 601 are server/BakoServer's). */
    /** A black summoning circle: x, y, z its middle (on the ground), size its radius, ticks its life. */
    public static final int CIRCLE = 602;
    /** Phantom Rush: x, y, z where it ends, a where it began, ticks it takes. */
    public static final int RUSH = 603;
    /** Ice erupting out of the ground: x, y, z its foot, bx its height, size its width, ticks before it shatters, id its seed. */
    public static final int ERUPT = 604;
    /** Underworld Pulse gathering on the user for ticks. */
    public static final int GATHER = 605;
    /** A shockwave over the ground: x, y, z its middle, size its reach, bx the ticks it takes to get there, by 1 Hell's Stomp's. */
    public static final int WAVE = 606;
    /** Absolute Zero breathed (id 1) and stopped (id 0): ticks its life. */
    public static final int STREAM = 607;
    /** Death's Gallop: the user's own client drives it along its look for ticks at bx blocks a tick (others see it run). */
    public static final int GALLOP = 608;
    /** Its trail of frost: x, y, z a patch of it, ticks its life. */
    public static final int FROST = 609;
    /** Frozen Underworld's domain: x, y, z its middle, size its radius, ticks its life. */
    public static final int DOMAIN = 610;
    /** The lightning of the underworld (black, purple at its edge): x, y, z where it leaves, a where it strikes. */
    public static final int BOLT = 611;
    /** The colour its lightning is drawn in (haki/Bolt.tinted: a black body, this at its edge): the underworld's violet. */
    public static final int BOLT_COLOUR = 0x8A3FD8;

    // ---- the human's numbers
    static final int IMPACT_COOL = 200;
    static final int IMPACT_SWING = 4;
    static final double IMPACT_DASH = 3.0;
    static final int IMPACT_HOLD = 50;
    static final float IMPACT_DAMAGE = 8.0F;
    static final int RUSH_COOL = 240;
    static final double RUSH_LENGTH = 18.0;
    static final int RUSH_TICKS = 8;
    static final int RUSH_FROM = 4;
    static final double RUSH_REACH = 1.5;
    static final float RUSH_DAMAGE = 10.0F;
    static final int RUPTURE_COOL = 400;
    static final int RUPTURE_FROM = 8;
    static final int RUPTURE_STEPS = 12;
    static final double RUPTURE_GAP = 2.0;
    static final int RUPTURE_ICE = 60;
    static final float RUPTURE_DAMAGE = 7.0F;
    static final int PULSE_COOL = 700;
    static final int PULSE_GATHER = 20;
    static final double PULSE_RADIUS = 12.0;
    static final int PULSE_SPREAD = 10;
    static final int PULSE_HOLD = 60;
    static final float PULSE_DAMAGE = 9.0F;
    // ---- the form's
    static final int ZERO_COOL = 300;
    static final double ZERO_LENGTH = 20.0;
    static final double ZERO_WIDE = 8.0;
    static final float ZERO_DAMAGE = 4.0F;
    static final int ZERO_FREEZE_AFTER = 10;
    static final int ZERO_HOLD = 60;
    static final int GALLOP_COOL = 240;
    static final double GALLOP_SPEED = 40.0 / BakoForm.GALLOP_TICKS;
    static final double GALLOP_WIDE = 2.5;
    static final float GALLOP_DAMAGE = 12.0F;
    static final int TRAIL_LIFE = 80;
    static final int STOMP_COOL = 440;
    static final double STOMP_RADIUS = 15.0;
    static final int STOMP_SPREAD = 12;
    static final int STOMP_HOLD = 60;
    static final float STOMP_DAMAGE = 10.0F;
    static final int UNDERWORLD_COOL = 1200;
    static final double UNDERWORLD_RADIUS = 25.0;
    static final int UNDERWORLD_TICKS = 240;
    static final float UNDERWORLD_DAMAGE = 3.0F;
    static final int UNDERWORLD_FREEZE_AFTER = 60;
    static final int UNDERWORLD_HOLD = 40;
    static final int UNDERWORLD_AGAIN = 80;
    static final float BITE_DAMAGE = 9.0F;
    static final float SLAM_DAMAGE = 11.0F;

    static final class State {
        long busyUntil;
        long zeroUntil = -1;
        final Map<Integer, Integer> inStream = new HashMap<>();
        final Set<Integer> streamFrozen = new HashSet<>();
        long gallopFrom = -1;
        final Set<Integer> trampled = new HashSet<>();
    }

    private static final Map<UUID, State> STATES = new HashMap<>();
    /** Its frost on the ground: x, z, y, until (the gallop's trail, slowing who walks it). */
    private static final List<double[]> TRAIL = new ArrayList<>();
    private static final List<Domain> DOMAINS = new ArrayList<>();
    private static int seeds = 1 << 28;

    private BakoMoves() {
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

    // ------------------------------------------------------------------------------------------------------ the keys

    public static void press(ServerPlayer player, int slot) {
        int phase = BakoServer.phase(player);
        if (phase != BakoForm.HUMAN && phase != BakoForm.BAKO) {
            return;
        }
        State s = state(player);
        long now = now(player);
        if (now < s.busyUntil) {
            return;
        }
        boolean form = phase == BakoForm.BAKO;
        if (slot == BakoKit.TELEPORT.slot()) {
            ItsuGates.menu(player); // the Itsumade's Abyss Teleport, its very menu
        } else if (slot == BakoKit.IMPACT.slot()) {
            if (form) {
                absoluteZero(player, s, now);
            } else {
                frozenImpact(player, s, now);
            }
        } else if (slot == BakoKit.RUSH.slot()) {
            if (form) {
                deathsGallop(player, s, now);
            } else {
                phantomRush(player, s, now);
            }
        } else if (slot == BakoKit.RUPTURE.slot()) {
            if (form) {
                hellsStomp(player, s, now);
            } else {
                glacialRupture(player, s, now);
            }
        } else if (slot == ItsuSaint.N_SLOT) {
            if (form) {
                frozenUnderworld(player, s, now);
            } else {
                underworldPulse(player, s, now);
            }
        }
    }

    /** LMB in its form: the bite. */
    public static void attack(ServerPlayer player) {
        if (!BakoServer.inForm(player)) {
            return;
        }
        State s = state(player);
        long now = now(player);
        if (now < s.busyUntil) {
            return;
        }
        s.busyUntil = now + BakoForm.TICKS[BakoForm.BITE] - 4;
        BakoServer.clip(player, BakoForm.BITE);
        later(player, BakoForm.BITE_AT, () -> {
            Vec3 jaws = ahead(player, 2.9, 1.6);
            ItoMoves.sound(player, jaws, BakoServer.BITE, 1.4F, 0.8F);
            boolean any = false;
            for (LivingEntity body : PikaMoves.foes(player, jaws, 2.0)) {
                MaguMoves.hurt(player, body, BITE_DAMAGE);
                chill(body);
                any = true;
            }
            if (any) {
                HieMoves.burst(player, jaws, 0.9, 0.4, 0);
                ConquerorAura.mixed(player, jaws, 2.0, 6, -1.0);
            }
        });
    }

    /** RMB in its form: the hoof slam. */
    public static void use(ServerPlayer player) {
        if (!BakoServer.inForm(player)) {
            return;
        }
        State s = state(player);
        long now = now(player);
        if (now < s.busyUntil) {
            return;
        }
        s.busyUntil = now + BakoForm.TICKS[BakoForm.HOOF_SLAM] - 4;
        BakoServer.clip(player, BakoForm.HOOF_SLAM);
        BakoServer.hold(player, BakoForm.SLAM_AT + 4);
        later(player, BakoForm.SLAM_AT, () -> {
            Vec3 hooves = ahead(player, 2.4, 0.1);
            ServerLevel level = (ServerLevel) player.m_9236_();
            HieMoves.burst(player, hooves.m_82520_(0, 0.3, 0), 1.6, 0.7, 0);
            ItoMoves.sound(player, hooves, BakoServer.HOOF, 2.0F, 0.6F);
            ItoMoves.sound(player, hooves, HieSounds.CRACK, 1.2F, 0.8F);
            Impact.quake(level, hooves, 18.0, 0.35F, 8);
            ShipStrikes.sphere(player, hooves, 2.6, SLAM_DAMAGE);
            for (LivingEntity body : PikaMoves.foes(player, hooves.m_82520_(0, 0.8, 0), 2.6)) {
                MaguMoves.hurt(player, body, SLAM_DAMAGE);
                chill(body);
                Vec3 out = flatAway(hooves, body);
                body.m_20256_(body.m_20184_().m_82549_(out.m_82490_(0.5)).m_82520_(0, 0.35, 0));
                body.f_19864_ = true;
            }
            ConquerorAura.mixed(player, hooves.m_82520_(0, 0.4, 0), 3.0, 8, -0.2);
        });
    }

    /** Frozen Strikes: a bite or a slam chills a little more (slowness one stronger, up to IV, three seconds). */
    static void chill(LivingEntity body) {
        MobEffectInstance had = body.m_21124_(MobEffects.f_19597_);
        int amp = had == null ? 0 : Math.min(3, had.m_19564_() + 1);
        body.m_7292_(new MobEffectInstance(MobEffects.f_19597_, 60, amp, false, true, true));
    }

    // ------------------------------------------------------------------------------------------------------ C: Frozen Impact

    /** Right arm back, a 3-block dash, the swing: everyone 4 ahead and 2 wide frozen solid; frost and ice off the arm's end. */
    static void frozenImpact(ServerPlayer player, State s, long now) {
        if (!ready(player, BakoKit.IMPACT)) {
            return;
        }
        cool(player, BakoKit.IMPACT, IMPACT_COOL);
        s.busyUntil = now + 15;
        ItoMoves.animate(player, "bako_impact");
        ItoMoves.sound(player, player.m_20182_(), HieSounds.FORM, 0.9F, 0.8F);
        later(player, IMPACT_SWING, () -> {
            Vec3 from = player.m_20182_();
            Vec3 way = MaguMoves.flat(player);
            Vec3 to = PikaMoves.room(player, from, from.m_82549_(way.m_82490_(IMPACT_DASH)));
            fx(player, HieMoves.SLIDE, -1, to, from, 4, 0, 0, 0, 2);
            ItoMoves.sound(player, from, "piece.uo.gust", 0.8F, 1.3F);
            later(player, 2, () -> {
                Vec3 at = player.m_20182_();
                Vec3 f = MaguMoves.flat(player);
                Vec3 hand = MaguMoves.fist(player).m_82549_(f.m_82490_(0.4));
                HieMoves.burst(player, hand, 1.0, 0.6, 0);
                ItoMoves.sound(player, hand, HieSounds.FREEZE, 1.2F, 0.9F);
                ItoMoves.sound(player, hand, HieSounds.HIT, 1.0F, 0.8F);
                ShipStrikes.sphere(player, at.m_82549_(f.m_82490_(2.0)).m_82520_(0, 1.0, 0), 2.0, IMPACT_DAMAGE);
                boolean any = false;
                for (LivingEntity body : inBox(player, at, f, 0.0, 4.0, 1.0)) {
                    MaguMoves.hurt(player, body, IMPACT_DAMAGE);
                    HieFreeze.freeze(player, body, IMPACT_HOLD, false);
                    HieMoves.fx(player, HieMoves.SHATTER, 0, StyleCombat.middle(body), Vec3.f_82478_, 0, 0, 0, 0.8, 0);
                    any = true;
                }
                ConquerorAura.mixed(player, hand, any ? 2.5 : 1.6, any ? 8 : 5, -1.0);
            });
        });
    }

    // ------------------------------------------------------------------------------------------------------ V: Phantom Rush

    /** Arms swept back, 18 blocks along the look in 8 ticks: everyone within 1.5 of the path struck once; afterimages, smoke, streaks. */
    static void phantomRush(ServerPlayer player, State s, long now) {
        if (!ready(player, BakoKit.RUSH)) {
            return;
        }
        cool(player, BakoKit.RUSH, RUSH_COOL);
        s.busyUntil = now + RUSH_FROM + RUSH_TICKS + 8;
        ItoMoves.animate(player, "bako_rush");
        later(player, RUSH_FROM, () -> {
            Vec3 from = player.m_20182_();
            Vec3 way = MaguMoves.flat(player);
            Vec3 to = PikaMoves.room(player, from, from.m_82549_(way.m_82490_(RUSH_LENGTH)));
            int ticks = Math.max(2, (int) Math.round(RUSH_TICKS * to.m_82554_(from) / RUSH_LENGTH));
            fx(player, HieMoves.SLIDE, -1, to, from, 6, 0, 0, 0, ticks);
            fx(player, RUSH, 0, to, from, 0, 0, 0, 0, ticks);
            ItoMoves.sound(player, from, "piece.uo.gust", 1.6F, 0.6F);
            ItoMoves.sound(player, from, ItsuServer.VANISH, 1.0F, 1.1F);
            player.f_19789_ = 0.0F;
            Set<Integer> struck = new HashSet<>();
            for (int k = 1; k <= ticks; k++) {
                Vec3 at = from.m_82549_(to.m_82546_(from).m_82490_(k / (double) ticks)).m_82520_(0, 1.0, 0);
                later(player, k, () -> {
                    ShipStrikes.sphere(player, at, RUSH_REACH, RUSH_DAMAGE);
                    for (LivingEntity body : PikaMoves.foes(player, at, RUSH_REACH)) {
                        if (struck.add(body.m_19879_())) {
                            MaguMoves.hurt(player, body, RUSH_DAMAGE);
                            Vec3 out = flatAway(at, body);
                            body.m_20256_(out.m_82490_(0.6).m_82549_(way.m_82490_(0.4)).m_82520_(0, 0.3, 0));
                            body.f_19864_ = true;
                            ConquerorAura.mixed(player, StyleCombat.middle(body), 1.8, 5, -1.0);
                        }
                    }
                });
            }
            later(player, ticks, () -> {
                ItoMoves.animate(player, "bako_rush_end");
                Vec3 end = player.m_20182_().m_82520_(0, 1.0, 0);
                ItoMoves.sound(player, end, HieSounds.FROST, 1.0F, 0.9F);
                ConquerorAura.mixed(player, end.m_82549_(way.m_82490_(0.8)), 2.2, 6, -1.0);
            });
        });
    }

    // ------------------------------------------------------------------------------------------------------ B: Glacial Rupture

    /** The arm raised and brought down: twelve eruptions of jagged ice out along the ground, every 2 blocks, one every 2 ticks. */
    static void glacialRupture(ServerPlayer player, State s, long now) {
        if (!ready(player, BakoKit.RUPTURE)) {
            return;
        }
        cool(player, BakoKit.RUPTURE, RUPTURE_COOL);
        s.busyUntil = now + RUPTURE_FROM + 12;
        ItoMoves.animate(player, "bako_rupture");
        later(player, RUPTURE_FROM, () -> {
            ServerLevel level = (ServerLevel) player.m_9236_();
            Vec3 from = player.m_20182_();
            Vec3 way = MaguMoves.flat(player);
            Set<Integer> struck = new HashSet<>();
            ItoMoves.sound(player, from, HieSounds.AGE, 1.6F, 1.1F);
            double y = from.f_82480_;
            for (int k = 1; k <= RUPTURE_STEPS; k++) {
                double out = RUPTURE_GAP * k;
                int step = k;
                later(player, (k - 1) * 2, () -> {
                    Vec3 guess = new Vec3(from.f_82479_ + way.f_82479_ * out, y, from.f_82481_ + way.f_82481_ * out);
                    Vec3 ground = MaguMoves.ground(level, guess, 3.0, 5.0);
                    if (ground == null) {
                        return; // over a drop: no ground to break
                    }
                    double tall = 2.0 + 2.0 * level.m_213780_().m_188500_();
                    int seed = player.m_19879_() * 977 + step * 131 + (int) (now & 0xFFFF);
                    fx(player, ERUPT, seed, ground, way, tall, 0, 0, 3.0, RUPTURE_ICE);
                    if (step % 3 == 1) {
                        ItoMoves.sound(player, ground, HieSounds.CRACK, 1.3F, 0.8F + 0.04F * step);
                    }
                    Vec3 mid = ground.m_82520_(0, 1.0, 0);
                    ShipStrikes.sphere(player, mid, 1.8, RUPTURE_DAMAGE);
                    for (LivingEntity body : PikaMoves.foes(player, mid, 1.8)) {
                        if (struck.add(body.m_19879_())) {
                            MaguMoves.hurt(player, body, RUPTURE_DAMAGE);
                            body.m_20256_(new Vec3(body.m_20184_().f_82479_ * 0.3, 0.78, body.m_20184_().f_82481_ * 0.3));
                            body.f_19864_ = true;
                            body.m_7292_(new MobEffectInstance(MobEffects.f_19597_, 80, 2, false, true, true));
                        }
                    }
                    if (step % 4 == 0 || step == RUPTURE_STEPS) {
                        ConquerorAura.mixed(player, ground.m_82520_(0, tall * 0.6, 0), 2.4, 6, -0.2);
                    }
                });
            }
        });
    }

    // ------------------------------------------------------------------------------------------------------ N: Underworld Pulse

    /** Arms out, a second's gathering standing still, then a white shockwave 12 round: thrown back, frozen for 3 seconds. */
    static void underworldPulse(ServerPlayer player, State s, long now) {
        if (!ready(player, BakoKit.PULSE)) {
            return;
        }
        cool(player, BakoKit.PULSE, PULSE_COOL);
        s.busyUntil = now + PULSE_GATHER + PULSE_SPREAD + 6;
        ItoMoves.animate(player, "bako_pulse");
        BakoServer.hold(player, PULSE_GATHER + 4);
        fx(player, GATHER, 0, player.m_20182_(), Vec3.f_82478_, 0, 0, 0, 0, PULSE_GATHER);
        ItoMoves.sound(player, player.m_20182_(), HieSounds.FROST, 1.4F, 0.6F);
        ItoMoves.sound(player, player.m_20182_(), ItsuServer.GATE_HUM, 1.2F, 0.7F);
        later(player, PULSE_GATHER, () -> {
            ServerLevel level = (ServerLevel) player.m_9236_();
            Vec3 at = player.m_20182_();
            fx(player, WAVE, 0, at, Vec3.f_82478_, PULSE_SPREAD, 0, 0, PULSE_RADIUS, PULSE_SPREAD + 24);
            ItoMoves.sound(player, at, ItsuServer.THROWN, 2.4F, 0.7F);
            ItoMoves.sound(player, at, HieSounds.FREEZE, 2.0F, 0.6F);
            Impact.quake(level, at, 36.0, 0.6F, 14);
            ConquerorAura.mixed(player, at.m_82520_(0, 1.0, 0), 4.0, 10, -1.0);
            // the underworld's lightning onto the shockwave's way
            for (int k = 0; k < 4; k++) {
                double a = k * Math.PI * 0.5 + level.m_213780_().m_188500_() * 1.2;
                double r = PULSE_RADIUS * (0.4 + 0.45 * level.m_213780_().m_188500_());
                Vec3 spot = at.m_82520_(Math.cos(a) * r, 0.2, Math.sin(a) * r);
                later(player, (int) Math.round(PULSE_SPREAD * r / PULSE_RADIUS), () -> HieMoves.fx(player, BOLT, 0,
                    spot.m_82520_(0, 7.0 + level.m_213780_().m_188500_() * 4.0, 0), spot, 0, 0, 0, 0, 0));
            }
            wave(player, at, PULSE_RADIUS, PULSE_SPREAD, PULSE_DAMAGE, (body, out) -> {
                body.m_20256_(out.m_82490_(1.15).m_82520_(0, 0.42, 0));
                body.f_19864_ = true;
                later(player, 10, () -> HieFreeze.freeze(player, body, PULSE_HOLD, false));
            });
        });
    }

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

    // ------------------------------------------------------------------------------------------------------ C (form): Absolute Zero

    /** The jaws open and breathe a freezing stream along the look: turned with the look, the body held where it stands. */
    static void absoluteZero(ServerPlayer player, State s, long now) {
        if (!ready(player, BakoKit.ZERO)) {
            return;
        }
        cool(player, BakoKit.ZERO, ZERO_COOL);
        s.busyUntil = now + BakoForm.TICKS[BakoForm.ABSOLUTE_ZERO] - 6;
        s.zeroUntil = now + BakoForm.ZERO_FROM + BakoForm.ZERO_TICKS;
        s.inStream.clear();
        s.streamFrozen.clear();
        BakoServer.clip(player, BakoForm.ABSOLUTE_ZERO);
        BakoServer.hold(player, BakoForm.TICKS[BakoForm.ABSOLUTE_ZERO] - 8);
        ItoMoves.sound(player, player.m_20182_(), HieSounds.FROST, 1.4F, 0.7F);
        later(player, BakoForm.ZERO_FROM, () -> {
            fx(player, STREAM, 1, mouth(player), Vec3.f_82478_, 0, 0, 0, ZERO_LENGTH, BakoForm.ZERO_TICKS);
            ItoMoves.sound(player, mouth(player), HieSounds.AGE, 2.0F, 0.8F);
            ItoMoves.sound(player, mouth(player), HieSounds.FREEZE, 1.6F, 0.6F);
            Vec3 feet = player.m_20182_();
            Vec3 g = MaguMoves.ground((ServerLevel) player.m_9236_(), feet.m_82520_(0, 0.2, 0), 0.5, 3.0);
            fx(player, HieMoves.SHEET, ++seeds, g != null ? g : feet, MaguMoves.flat(player), Math.atan2(ZERO_WIDE * 0.5, ZERO_LENGTH), 0, 0,
                ZERO_LENGTH, 120);
        });
    }

    /** One tick of the stream: a cone from the jaws along the look, 1 wide at them and 8 at its end. */
    static void streamTick(ServerPlayer player, State s, long now) {
        long t = now - (s.zeroUntil - BakoForm.ZERO_TICKS);
        Vec3 from = mouth(player);
        Vec3 look = player.m_20154_();
        Vec3 way = new Vec3(look.f_82479_, Math.max(-0.6, Math.min(0.25, look.f_82480_)), look.f_82481_).m_82541_();
        boolean hurts = t % 5 == 0;
        Vec3 end = from.m_82549_(way.m_82490_(ZERO_LENGTH));
        Vec3 mid = from.m_82549_(way.m_82490_(ZERO_LENGTH * 0.5));
        for (LivingEntity body : PikaMoves.foes(player, mid, ZERO_LENGTH * 0.5 + ZERO_WIDE * 0.5)) {
            Vec3 p = StyleCombat.middle(body).m_82546_(from);
            double along = p.m_82526_(way);
            if (along < 0.0 || along > ZERO_LENGTH) {
                continue;
            }
            double wide = 0.5 + (ZERO_WIDE * 0.5 - 0.5) * along / ZERO_LENGTH;
            if (p.m_82546_(way.m_82490_(along)).m_82553_() > wide + body.m_20205_() * 0.5) {
                continue;
            }
            int id = body.m_19879_();
            int in = s.inStream.merge(id, 1, Integer::sum);
            if (hurts) {
                MaguMoves.hurt(player, body, ZERO_DAMAGE);
            }
            if (in >= ZERO_FREEZE_AFTER && s.streamFrozen.add(id)) {
                HieFreeze.freeze(player, body, ZERO_HOLD, false);
                ConquerorAura.mixed(player, StyleCombat.middle(body), 2.0, 6, -1.0);
            }
        }
        if (hurts) {
            ShipStrikes.sphere(player, end, 2.5, ZERO_DAMAGE);
        }
        if (t % 6 == 0) {
            ConquerorAura.mixed(player, end, 2.4, 5, -0.4);
        }
    }

    // ------------------------------------------------------------------------------------------------------ V (form): Death's Gallop

    /** Rear back and gallop 40 blocks in 30 ticks along the look (its own client drives it): whoever is in the way thrown aside. */
    static void deathsGallop(ServerPlayer player, State s, long now) {
        if (!ready(player, BakoKit.GALLOP)) {
            return;
        }
        cool(player, BakoKit.GALLOP, GALLOP_COOL);
        s.busyUntil = now + BakoForm.TICKS[BakoForm.DEATHS_GALLOP] - 4;
        s.gallopFrom = now + BakoForm.GALLOP_FROM;
        s.trampled.clear();
        BakoServer.clip(player, BakoForm.DEATHS_GALLOP);
        BakoServer.hold(player, BakoForm.GALLOP_FROM);
        ItoMoves.sound(player, player.m_20182_(), BakoServer.ROAR, 1.6F, 1.2F);
        later(player, BakoForm.GALLOP_FROM, () -> {
            player.m_21195_(MobEffects.f_19597_);
            fx(player, GALLOP, 0, player.m_20182_(), Vec3.f_82478_, GALLOP_SPEED, 0, 0, 0, BakoForm.GALLOP_TICKS);
            ItoMoves.sound(player, player.m_20182_(), "piece.uo.gust", 1.8F, 0.55F);
        });
    }

    static void gallopTick(ServerPlayer player, State s, long now) {
        long t = now - s.gallopFrom;
        Vec3 at = player.m_20182_();
        Vec3 way = MaguMoves.flat(player);
        if (t % 3 == 0) {
            TRAIL.add(new double[] {at.f_82479_, at.f_82481_, at.f_82480_, now + TRAIL_LIFE});
            fx(player, FROST, 0, at, Vec3.f_82478_, 0, 0, 0, 1.6, TRAIL_LIFE);
        }
        if (t % 4 == 0) {
            ItoMoves.sound(player, at, BakoServer.HOOF, 1.6F, 0.7F + 0.05F * (t % 3));
        }
        ShipStrikes.sphere(player, at.m_82520_(0, 1.5, 0), GALLOP_WIDE, GALLOP_DAMAGE);
        for (LivingEntity body : PikaMoves.foes(player, at.m_82520_(0, 1.2, 0), GALLOP_WIDE)) {
            if (s.trampled.add(body.m_19879_())) {
                MaguMoves.hurt(player, body, GALLOP_DAMAGE);
                // thrown aside, about 5 blocks, to whichever side of its way it stood
                Vec3 side = new Vec3(-way.f_82481_, 0, way.f_82479_);
                Vec3 rel = body.m_20182_().m_82546_(at);
                if (rel.m_82526_(side) < 0) {
                    side = side.m_82490_(-1.0);
                }
                body.m_20256_(side.m_82490_(1.2).m_82549_(way.m_82490_(0.3)).m_82520_(0, 0.4, 0));
                body.f_19864_ = true;
                ConquerorAura.mixed(player, StyleCombat.middle(body), 2.0, 6, -1.0);
            }
        }
    }

    // ------------------------------------------------------------------------------------------------------ B (form): Hell's Stomp

    /** Rear up and slam both front hooves down: a shockwave 15 round over 12 ticks, thrown 6 up, slowed, frozen on landing. */
    static void hellsStomp(ServerPlayer player, State s, long now) {
        if (!ready(player, BakoKit.STOMP)) {
            return;
        }
        cool(player, BakoKit.STOMP, STOMP_COOL);
        s.busyUntil = now + BakoForm.TICKS[BakoForm.HELLS_STOMP] - 4;
        BakoServer.clip(player, BakoForm.HELLS_STOMP);
        BakoServer.hold(player, BakoForm.TICKS[BakoForm.HELLS_STOMP] - 6);
        later(player, BakoForm.STOMP_AT - 14, () -> ItoMoves.sound(player, player.m_20182_(), BakoServer.ROAR, 2.0F, 0.85F));
        later(player, BakoForm.STOMP_AT, () -> {
            ServerLevel level = (ServerLevel) player.m_9236_();
            Vec3 at = ahead(player, 2.0, 0.0);
            Vec3 g = MaguMoves.ground(level, at.m_82520_(0, 1.0, 0), 1.0, 4.0);
            Vec3 centre = g != null ? g : at;
            fx(player, WAVE, 1, centre, Vec3.f_82478_, STOMP_SPREAD, 1, 0, STOMP_RADIUS, STOMP_SPREAD + 40);
            ItoMoves.sound(player, centre, "piece.gura.quake", 2.4F, 0.8F);
            ItoMoves.sound(player, centre, HieSounds.SHATTER, 2.0F, 0.6F);
            ItoMoves.sound(player, centre, BakoServer.HOOF, 2.4F, 0.5F);
            Impact.quake(level, centre, 48.0, 0.9F, 22);
            ConquerorAura.mixed(player, centre.m_82520_(0, 0.5, 0), 5.0, 12, -0.2);
            // spikes of ice thrust up in a ring as the shockwave passes, and the underworld's lightning onto it
            for (int k = 0; k < 10; k++) {
                double a = k * Math.PI * 2.0 / 10 + level.m_213780_().m_188500_() * 0.4;
                double r = STOMP_RADIUS * (0.35 + 0.3 * level.m_213780_().m_188500_());
                Vec3 spot = centre.m_82520_(Math.cos(a) * r, 0.0, Math.sin(a) * r);
                Vec3 ground = MaguMoves.ground(level, spot.m_82520_(0, 2.0, 0), 1.0, 5.0);
                int delay = (int) Math.round(STOMP_SPREAD * r / STOMP_RADIUS);
                Vec3 out = new Vec3(Math.cos(a), 0.0, Math.sin(a));
                if (ground != null) {
                    later(player, delay, () -> fx(player, ERUPT, ++seeds, ground, out, 1.8 + level.m_213780_().m_188500_() * 1.2, 0, 0, 2.2,
                        40));
                }
                if (k % 2 == 0) {
                    Vec3 strike = ground != null ? ground : spot;
                    later(player, delay, () -> HieMoves.fx(player, BOLT, 0, strike.m_82520_(0, 8.0 + level.m_213780_().m_188500_() * 4.0, 0),
                        strike, 0, 0, 0, 0, 0));
                }
            }
            List<LivingEntity> flying = new ArrayList<>();
            wave(player, centre, STOMP_RADIUS, STOMP_SPREAD, STOMP_DAMAGE, (body, out) -> {
                body.m_20256_(new Vec3(out.f_82479_ * 0.25, 1.25, out.f_82481_ * 0.25));
                body.f_19864_ = true;
                body.m_7292_(new MobEffectInstance(MobEffects.f_19597_, 120, 2, false, true, true));
                flying.add(body);
            });
            // frozen where each lands (looked for over the next three seconds)
            for (int k = 6; k <= 60; k += 2) {
                later(player, k, () -> flying.removeIf(body -> {
                    if (!body.m_6084_()) {
                        return true;
                    }
                    if (body.m_20096_()) {
                        HieFreeze.freeze(player, body, STOMP_HOLD, false);
                        HieMoves.fx(player, HieMoves.SHATTER, 0, body.m_20182_().m_82520_(0, 0.2, 0), Vec3.f_82478_, 0, 0, 0, 0.9, 0);
                        return true;
                    }
                    return false;
                }));
            }
        });
    }

    // ------------------------------------------------------------------------------------------------------ N (form): Frozen Underworld

    /** The head raised, a roar, and the underworld opens where it stands: a domain 25 round for 12 seconds. */
    static void frozenUnderworld(ServerPlayer player, State s, long now) {
        if (!ready(player, BakoKit.UNDERWORLD)) {
            return;
        }
        cool(player, BakoKit.UNDERWORLD, UNDERWORLD_COOL);
        s.busyUntil = now + BakoForm.TICKS[BakoForm.FROZEN_UNDERWORLD] - 6;
        BakoServer.clip(player, BakoForm.FROZEN_UNDERWORLD);
        BakoServer.hold(player, BakoForm.UNDERWORLD_AT + 4);
        circle(player, player.m_20182_(), BakoForm.UNDERWORLD_AT + 6);
        ItoMoves.sound(player, player.m_20182_(), ItsuServer.GATE_FORM, 1.6F, 0.6F);
        later(player, BakoForm.UNDERWORLD_AT, () -> {
            Vec3 at = player.m_20182_();
            ItoMoves.sound(player, at, BakoServer.ROAR, 3.0F, 0.9F);
            ItoMoves.sound(player, at, ItsuServer.GATE_GO, 2.4F, 0.6F);
            Impact.quake((ServerLevel) player.m_9236_(), at, 40.0, 0.5F, 16);
            fx(player, DOMAIN, 0, at, Vec3.f_82478_, 0, 0, 0, UNDERWORLD_RADIUS, UNDERWORLD_TICKS);
            ConquerorAura.mixed(player, at.m_82520_(0, 3.0, 0), 5.0, 12, -1.0);
            DOMAINS.add(new Domain(player, (ServerLevel) player.m_9236_(), at, now(player)));
        });
    }

    /** One Frozen Underworld: whoever is in it hurt every second, slowed more the longer, frozen after three seconds in it. */
    static final class Domain {
        final ServerPlayer user;
        final ServerLevel level;
        final Vec3 at;
        final long from;
        final Map<Integer, Integer> inside = new HashMap<>();
        final Map<Integer, Long> again = new HashMap<>();

        Domain(ServerPlayer user, ServerLevel level, Vec3 at, long from) {
            this.user = user;
            this.level = level;
            this.at = at;
            this.from = from;
        }

        /** One tick; false once it is over. */
        boolean tick(long now) {
            long t = now - this.from;
            if (t > UNDERWORLD_TICKS || !this.user.m_6084_() || this.user.m_9236_() != this.level) {
                return false;
            }
            Set<Integer> seen = new HashSet<>();
            for (LivingEntity body : PikaMoves.foes(this.user, this.at, UNDERWORLD_RADIUS)) {
                if (Math.abs(body.m_20186_() - this.at.f_82480_) > 12.0) {
                    continue;
                }
                int id = body.m_19879_();
                seen.add(id);
                int in = this.inside.merge(id, 1, Integer::sum);
                if (t % 20 == 0) {
                    MaguMoves.hurt(this.user, body, UNDERWORLD_DAMAGE);
                }
                // slowness that grows: I, then II after a second, III after two
                body.m_7292_(new MobEffectInstance(MobEffects.f_19597_, 25, Math.min(2, in / 20), false, true, true));
                Long next = this.again.get(id);
                if (in >= UNDERWORLD_FREEZE_AFTER && (next == null || now >= next)) {
                    HieFreeze.freeze(this.user, body, UNDERWORLD_HOLD, false);
                    this.again.put(id, now + UNDERWORLD_HOLD + UNDERWORLD_AGAIN);
                    this.inside.put(id, 0);
                    ConquerorAura.mixed(this.user, StyleCombat.middle(body), 1.8, 5, -1.0);
                }
            }
            this.inside.keySet().retainAll(seen); // three seconds in a row: leaving it starts the count again
            if (t % 9 == 0) {
                double a = this.level.m_213780_().m_188500_() * Math.PI * 2.0;
                double r = 4.0 + this.level.m_213780_().m_188500_() * (UNDERWORLD_RADIUS - 5.0);
                Vec3 to = this.at.m_82520_(Math.cos(a) * r, 0.2, Math.sin(a) * r);
                HieMoves.fx(this.user, BOLT, 0, to.m_82520_(0, 7.0 + this.level.m_213780_().m_188500_() * 5.0, 0), to, 0, 0, 0, 0, 0);
            }
            return true;
        }
    }

    // ------------------------------------------------------------------------------------------------------ helpers

    /** The black summoning circle under {@code at} for {@code ticks} (the Awakening's, Frozen Underworld's while it gathers). */
    static void circle(ServerPlayer player, Vec3 at, int ticks) {
        ServerLevel level = (ServerLevel) player.m_9236_();
        Vec3 g = MaguMoves.ground(level, at.m_82520_(0, 0.5, 0), 0.5, 3.0);
        fx(player, CIRCLE, 0, g != null ? g : at, Vec3.f_82478_, 0, 0, 0, 3.0, ticks);
    }

    /** Where its jaws are in its form (the skull's place in its model, turned with the body). */
    static Vec3 mouth(ServerPlayer player) {
        Vec3 f = MaguMoves.flat(player);
        return player.m_20182_().m_82549_(f.m_82490_(2.6 * BakoForm.SCALE / 0.62)).m_82520_(0, 3.6 * BakoForm.SCALE / 0.62, 0);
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
        if (s.zeroUntil >= 0) {
            if (now >= s.zeroUntil || !BakoServer.inForm(player)) {
                s.zeroUntil = -1;
                fx(player, STREAM, 0, player.m_20182_(), Vec3.f_82478_, 0, 0, 0, 0, 0);
            } else if (now >= s.zeroUntil - BakoForm.ZERO_TICKS) {
                streamTick(player, s, now);
            }
        }
        if (s.gallopFrom >= 0 && now >= s.gallopFrom) {
            if (now >= s.gallopFrom + BakoForm.GALLOP_TICKS || !BakoServer.inForm(player)) {
                s.gallopFrom = -1;
            } else {
                gallopTick(player, s, now);
            }
        }
    }

    /** The gallop's trail slowing whoever walks it, and the domains, every tick. */
    @SubscribeEvent
    public static void levelTick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.level instanceof ServerLevel level) || TRAIL.isEmpty() && DOMAINS.isEmpty()) {
            return;
        }
        long now = level.m_46467_();
        DOMAINS.removeIf(d -> d.level == level && !d.tick(now));
        if (!TRAIL.isEmpty() && now % 5 == 0) {
            TRAIL.removeIf(p -> now >= p[3]);
            for (double[] p : TRAIL) {
                for (LivingEntity body : level.m_6443_(LivingEntity.class, UoMoves.box(new Vec3(p[0], p[2], p[1]), new Vec3(p[0], p[2], p[1]))
                    .m_82400_(1.6), e -> e.m_6084_() && !(e instanceof ServerPlayer sp && BakoServer.inForm(sp)))) {
                    body.m_7292_(new MobEffectInstance(MobEffects.f_19597_, 30, 1, false, true, true));
                }
            }
        }
    }

    /** Its moves cut short (the form gone, the fruit taken, Z pressed). */
    public static void forget(ServerPlayer player) {
        State s = STATES.remove(player.m_20148_());
        if (s != null && s.zeroUntil >= 0) {
            fx(player, STREAM, 0, player.m_20182_(), Vec3.f_82478_, 0, 0, 0, 0, 0);
        }
    }

    @SubscribeEvent
    public static void stopping(ServerStoppingEvent event) {
        STATES.clear();
        TRAIL.clear();
        DOMAINS.clear();
    }
}
