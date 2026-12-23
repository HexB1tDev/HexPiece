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

import com.hexhaki.data.HakiData;
import com.hexhaki.data.HakiType;
import com.hexhaki.devilfruit.data.AbilityMode;
import com.hexhaki.devilfruit.data.GearAbility;
import com.hexhaki.devilfruit.data.GearData;
import com.hexhaki.devilfruit.data.GearUpgrade;
import com.hexhaki.devilfruit.gameplay.GearServerController;
import com.hexhaki.fx.Impact;
import com.hexhaki.gameplay.HakiServerController;
import com.hexhaki.piece.OwnerSounds;
import com.hexhaki.piece.PieceSounds;
import com.hexhaki.piece.boss.BossGuard;
import com.hexhaki.piece.gear.GearSounds;
import com.hexhaki.piece.gear.StarClock;
import com.hexhaki.piece.gomu.GomuClock;
import com.hexhaki.piece.pika.PikaSounds;
import com.hexhaki.piece.style.Hit;
import com.hexhaki.registry.ModSounds;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Star Gun (Gear 5's N), HexPiece's own: patch/PiecePatch has the original's {@code DonGunServer.start} come here, so none of the
 * original's own shots ever begin. The arm is drawn back behind its user while the fist swells ({@link StarClock#WIND}), then thrown at
 * what they look at. The first body it meets, and no other, is held where it stands and folds round the fist, deeper and deeper
 * ({@link StarClock#BEND}), until the fist goes through: the whole of the blow lands then, and it is flung along the punch, knocked
 * off its feet as by Haki. A wall it meets instead is broken in (and repairs itself). The user stands still from the throw until the
 * arm is back. With Armament or Ryou on the fist is coated and shines (client/gomu/GomuFx, gear/StarArt), and with the Conqueror's
 * Haki on Ryou its lightning breaks outward from where the fist goes through (visual only).
 */
@Mod.EventBusSubscriber(modid = "hexhaki")
public final class StarGun {
    private static final int DRAWN = 0;
    private static final int THROWN = 1;
    private static final int PRESSING = 2;
    private static final int BACK = 3;
    /** From one Star Gun to the next, before the fruit's Tempo (as the original's). */
    static final int REST = 7200;
    /** How far off the look a body may stand and still be aimed at (blocks a block out). */
    static final double SLACK = 0.09;
    /** What the body is given as the fist goes through it (blocks a tick), along the punch and up. */
    static final double FLING = 6.5;
    static final double LIFT = 0.7;

    static final class Shot {
        int stage = DRAWN;
        long since;
        boolean left;
        boolean haki;
        float damage;
        Vec3 from;
        Vec3 way;
        double reach;
        double fist;
        boolean wall;
        LivingEntity body;
        Vec3 held;
    }

    private static final Map<UUID, Shot> SHOTS = WorldMemory.of(new HashMap<>());

    private StarGun() {
    }

    public static boolean busy(ServerPlayer player) {
        return SHOTS.containsKey(player.m_20148_());
    }

    /** In place of the original's {@code DonGunServer.start(player)}. */
    public static void start(ServerPlayer player) {
        if (busy(player) || GomuMoves.busy(player) || GomuMoves.gathering(player) || GiantRules.giant(player) || !able(player)
            || !GomuMoves.learnt(player, GearAbility.STAR_GUN) || !GomuMoves.rested(player, "cd_starGun", "Star Gun")) {
            return;
        }
        long now = GomuMoves.now(player);
        GearData.longValue(player, "cd_starGun", now + Math.max(1, Math.round(REST * (1.0F - 0.32F * GearData.rank01(player, GearUpgrade.TEMPO)))));
        GomuMoves.resting(player, GomuClock.STAR, "cd_starGun");
        Shot s = new Shot();
        s.since = now;
        s.left = GomuMoves.freeLeft(player);
        s.haki = GomuMoves.haki(player);
        // the original's own strength: Impact, the fruit's mastery, Armament's and the Ryou
        s.damage = 14.0F * (1.0F + 0.4F * GearData.rank01(player, GearUpgrade.IMPACT)) * (1.0F + 0.55F * GearData.mastery(player) / 1000.0F) * 1.3F
            * ((HakiData.flag(player, "acocOn") ? 1.75F : 1.4F) + 0.45F * HakiData.mastery(player, HakiType.ARMAMENT) / 1000.0F);
        SHOTS.put(player.m_20148_(), s);
        HakiServerController.animate(player, s.left ? "nika_star_wind_left" : "nika_star_wind", 3);
        GomuMoves.fx(player, GomuClock.STAR_WIND, s.left ? 1 : 0, player.m_20182_(), Vec3.f_82478_, 0, s.haki ? 1 : 0, 0, 0, StarClock.WIND);
        Vec3 mid = player.m_20182_().m_82520_(0, 1.2, 0);
        PieceSounds.playAt(player, mid.f_82479_, mid.f_82480_, mid.f_82481_, OwnerSounds.STRETCH, 1.2F, 0.8F);
        GomuMoves.sound(player, mid, ModSounds.GEAR5_BAJRANG_CHARGE.get(), 1.2F, 1.1F);
        if (s.haki) {
            PieceSounds.playAt(player, mid.f_82479_, mid.f_82480_, mid.f_82481_, PikaSounds.CHARGE, 0.7F, 0.8F);
        }
        ConquerorAura.mixed(player, mid, 1.2, 3, -1.2);
    }

    /** Whether {@code player} may throw it, or go on with it: in Gear 5 with its powers on, standing free of any hold or mount. */
    static boolean able(ServerPlayer player) {
        return player.m_6084_() && !player.m_5833_() && GearData.hasFruit(player) && GearData.mode(player) == AbilityMode.DEVIL_FRUIT
            && GearData.flag(player, "gear5") && !Powers.off(player) && !Knockdowns.down(player) && !Pins.pinned(player, GomuMoves.now(player))
            && !player.m_20159_();
    }

    // ------------------------------------------------------------------------------------------------------ the throw

    static Vec3 contact(LivingEntity body) {
        return body.m_20182_().m_82520_(0.0, Math.max(0.4, body.m_20206_() * 0.64), 0.0);
    }

    static void shoot(ServerPlayer player, Shot s, long now) {
        ServerLevel level = (ServerLevel) player.m_9236_();
        s.haki = GomuMoves.haki(player);
        Vec3 eye = player.m_146892_();
        LivingEntity aimed = PikaMoves.aimed(player, StarClock.RANGE, SLACK);
        Vec3 end = eye.m_82549_(player.m_20154_().m_82490_(StarClock.RANGE));
        if (aimed != null && PikaMoves.seen(player, eye, contact(aimed))) {
            Vec3 line = contact(aimed).m_82546_(eye);
            end = eye.m_82549_(line.m_82490_(StarClock.RANGE / Math.max(0.5, line.m_82553_())));
        }
        BlockHitResult block = level.m_45547_(new ClipContext(eye, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
        s.wall = block.m_6662_() == HitResult.Type.BLOCK;
        Vec3 to = s.wall ? block.m_82450_() : end;
        Vec3 hull = ShipStrikes.hull(player, eye, to, StarClock.FULL);
        if (hull != null) {
            to = hull;
            s.wall = true;
        }
        s.from = GomuMoves.shoulder(player, s.left);
        Vec3 line = to.m_82546_(s.from);
        double far = Math.max(1.2, line.m_82553_());
        s.way = line.m_82490_(1.0 / Math.max(1.0E-6, line.m_82553_()));
        s.reach = Math.max(1.0, far - (s.wall ? StarClock.FULL * 0.8 : 0.0));
        s.stage = THROWN;
        s.since = now;
        s.fist = 0.0;
        HakiServerController.animate(player, s.left ? "nika_star_throw_left" : "nika_star_throw", 1);
        PowerTalk.great(player, "stargun", 2);
        GomuMoves.fx(player, GomuClock.STAR_FIRE, s.left ? 1 : 0, s.from, s.way, 0, s.haki ? 1 : 0, s.wall ? 1 : 0, s.reach, 0);
        Vec3 mid = player.m_20182_().m_82520_(0, 1.2, 0);
        GomuMoves.sound(player, mid, ModSounds.GEAR5_PISTOL.get(), 1.4F, 0.8F);
        GomuMoves.sound(player, mid, ModSounds.GEAR5_BAJRANG_SLAM.get(), 0.9F, 1.35F);
        if (s.haki) {
            PieceSounds.playAt(player, mid.f_82479_, mid.f_82480_, mid.f_82481_, PikaSounds.BEAM, 0.8F, 0.85F);
        }
        ConquerorAura.mixed(player, s.from.m_82549_(s.way), 1.1, 3, -1.2);
        GearServerController.award(player, 8);
    }

    static void fly(ServerPlayer player, Shot s, long now) {
        double t = now - s.since;
        double out = StarClock.out(s.reach);
        double fist = StarClock.fist(Math.min(t, out), s.reach);
        double r = StarClock.thrown(t, s.reach);
        Vec3 a = s.from.m_82549_(s.way.m_82490_(Math.max(0.0, s.fist - 0.4)));
        Vec3 b = s.from.m_82549_(s.way.m_82490_(fist + r * 0.8));
        List<LivingEntity> met = NikaRules.nearestFirst(PikaMoves.crossed(player, a, b, r * 0.9 + 0.2), a);
        s.fist = fist;
        if (!met.isEmpty()) {
            press(player, s, met.get(0), now);
        } else if (t >= out) {
            if (s.wall) {
                crash(player, s);
            }
            through(player, s, now);
        }
    }

    // ------------------------------------------------------------------------------------------------------ the body

    static void press(ServerPlayer player, Shot s, LivingEntity body, long now) {
        s.stage = PRESSING;
        s.since = now;
        s.body = body;
        s.held = body.m_20182_();
        Vec3 line = contact(body).m_82546_(s.from);
        double far = Math.max(1.0, line.m_82553_());
        s.way = line.m_82490_(1.0 / far);
        s.reach = Math.max(1.0, far - StarClock.FULL * 0.9 - body.m_20205_() * 0.25);
        body.m_8127_(); // off whatever it rides
        hold(s, now);
        Vec3 at = contact(body);
        HakiServerController.animate(player, s.left ? "nika_star_press_left" : "nika_star_press", 1);
        GomuMoves.fx(player, GomuClock.STAR_HOLD, body.m_19879_(), at, s.way, 0, s.haki ? 1 : 0, BossGuard.immovable(body) ? 1 : 0, s.reach, StarClock.BEND);
        PieceSounds.playAt(player, at.f_82479_, at.f_82480_, at.f_82481_, GearSounds.DAWN_PISTOL, 1.5F, 0.75F);
        GomuMoves.sound(player, at, ModSounds.GEAR5_IMPACT.get(), 1.5F, 0.75F);
        ConquerorAura.mixed(player, at, 2.0, 4, 1.0);
        Impact.quake((ServerLevel) player.m_9236_(), at, 18.0, 0.5F, 9);
    }

    /** The body stays where the fist met it, stunned (a boss is never held: it only takes the blow). */
    static void hold(Shot s, long now) {
        LivingEntity body = s.body;
        if (BossGuard.immovable(body)) {
            return;
        }
        body.m_20256_(Vec3.f_82478_);
        body.f_19864_ = true;
        body.f_19789_ = 0.0F;
        Clashes.stagger(body, now, 4);
        if (body instanceof Mob mob) {
            mob.m_21573_().m_26573_();
        }
        if (body.m_20182_().m_82557_(s.held) > 0.12 * 0.12) {
            body.m_6021_(s.held.f_82479_, s.held.f_82480_, s.held.f_82481_);
        }
    }

    static void pressing(ServerPlayer player, Shot s, long now) {
        LivingEntity body = s.body;
        if (!body.m_6084_() || body.m_213877_() || body.m_9236_() != player.m_9236_()) {
            through(player, s, now); // it is gone: the fist goes on alone
            return;
        }
        int t = (int) (now - s.since);
        hold(s, now);
        if (t >= StarClock.BEND) {
            strike(player, s);
            through(player, s, now);
            return;
        }
        // the ground trembles harder and harder under the press
        if (t > 6 && t % 8 == 0) {
            float u = t / (float) StarClock.BEND;
            Vec3 at = contact(body);
            Impact.quake((ServerLevel) player.m_9236_(), at, 14.0 + 10.0 * u, 0.12F + 0.4F * u, 8);
            GomuMoves.sound(player, at, ModSounds.GEAR5_COIL.get(), 0.7F + 0.6F * u, 0.7F + 0.6F * u);
            ConquerorAura.mixed(player, at, 1.6 + 1.2 * u, 2, 1.0);
        }
    }

    /** The whole blow, and the body flung. */
    static void strike(ServerPlayer player, Shot s) {
        LivingEntity body = s.body;
        Vec3 thrown = s.way.m_82490_(FLING);
        thrown = new Vec3(thrown.f_82479_, Math.max(LIFT, thrown.f_82480_ + LIFT), thrown.f_82481_);
        body.f_19802_ = 0;
        boolean struck = body.m_6469_(StyleCombat.of(player), s.damage);
        if (!struck || !body.m_6084_() || BossGuard.immovable(body)) {
            return;
        }
        Impact.hit(player, body, StyleCombat.spec(Hit.Weight.HEAVY, thrown));
        body.m_20256_(thrown);
        body.f_19864_ = true;
        Knockdowns.knocked(body, thrown);
    }

    // ------------------------------------------------------------------------------------------------------ gone through

    static void crash(ServerPlayer player, Shot s) {
        ServerLevel level = (ServerLevel) player.m_9236_();
        Vec3 at = s.from.m_82549_(s.way.m_82490_(s.reach + StarClock.FULL * 0.8));
        Craters.open(level, player, at, s.haki ? 3.0 : 2.4);
        ShipStrikes.sphere(player, at, StarClock.FULL + 1.4, s.damage);
        GomuMoves.sound(player, at, ModSounds.GEAR5_BAJRANG_IMPACT.get(), 1.1F, 1.1F);
    }

    static void through(ServerPlayer player, Shot s, long now) {
        ServerLevel level = (ServerLevel) player.m_9236_();
        boolean body = s.stage == PRESSING;
        Vec3 at = s.from.m_82549_(s.way.m_82490_(s.reach + (body ? StarClock.DEEP : 0.0) + StarClock.FULL));
        s.stage = BACK;
        s.since = now;
        s.body = null;
        HakiServerController.animate(player, s.left ? "nika_star_through_left" : "nika_star_through", 1);
        GomuMoves.fx(player, GomuClock.STAR_OFF, body ? 1 : 0, at, s.way, s.wall ? 1 : 0, s.haki ? 1 : 0, 0, s.reach, 0);
        PieceSounds.playAt(player, at.f_82479_, at.f_82480_, at.f_82481_, GearSounds.DAWN_PISTOL, body ? 1.8F : 1.0F, 0.6F);
        GomuMoves.sound(player, at, ModSounds.GEAR5_BAJRANG_IMPACT.get(), body ? 1.5F : 0.6F, body ? 0.95F : 1.3F);
        if (s.haki) {
            PieceSounds.playAt(player, at.f_82479_, at.f_82480_, at.f_82481_, PikaSounds.EXPLODE, body ? 1.0F : 0.5F, 0.9F);
        }
        Impact.quake(level, at, body ? 34.0 : 18.0, body ? 1.1F : 0.5F, body ? 16 : 9);
        ConquerorAura.exploded(player, level, at, body ? 4.5 : 2.6);
    }

    // ------------------------------------------------------------------------------------------------------ the ticks

    /** Coming back, one's own board shows again how long Star Gun and the Bajrang Gun still rest. */
    @SubscribeEvent
    public static void loggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player && GearData.hasFruit(player)) {
            GomuMoves.resting(player, GomuClock.STAR, "cd_starGun");
            GomuMoves.resting(player, GomuClock.BAJRANG, "cd_bajrang");
        }
    }

    @SubscribeEvent
    public static void tick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || SHOTS.isEmpty() || !(event.player instanceof ServerPlayer player)) {
            return;
        }
        Shot s = SHOTS.get(player.m_20148_());
        if (s == null) {
            return;
        }
        try {
            if (!able(player)) {
                end(player);
                return;
            }
            long now = GomuMoves.now(player);
            if (now < s.since) {
                end(player);
                return;
            }
            if (s.stage != DRAWN) {
                player.f_19789_ = 0.0F;
            }
            switch (s.stage) {
                case DRAWN -> {
                    if (now - s.since >= StarClock.WIND) {
                        shoot(player, s, now);
                    }
                }
                case THROWN -> fly(player, s, now);
                case PRESSING -> pressing(player, s, now);
                default -> {
                    if (now - s.since >= StarClock.off(s.reach)) {
                        SHOTS.remove(player.m_20148_());
                        HakiServerController.animate(player, NikaJump.idle(player), 5);
                    }
                }
            }
        } catch (RuntimeException failure) {
            com.hexhaki.piece.HexPiece.LOGGER.error("HexPiece: Star Gun failed", failure);
            end(player);
        }
    }

    /** Cut off at once: the body it held is free again. */
    public static void end(ServerPlayer player) {
        if (SHOTS.remove(player.m_20148_()) == null) {
            return;
        }
        GomuMoves.fx(player, GomuClock.END, 1, player.m_20182_(), Vec3.f_82478_, 0, 0, 0, 0, 0);
        HakiServerController.animate(player, NikaJump.idle(player), 3);
    }

    @SubscribeEvent
    public static void loggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        SHOTS.remove(event.getEntity().m_20148_());
    }

    @SubscribeEvent
    public static void changedWorld(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            end(player);
        }
    }

    @SubscribeEvent
    public static void died(LivingDeathEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            end(player);
        }
    }
}
