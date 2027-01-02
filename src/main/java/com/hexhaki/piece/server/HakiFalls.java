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

import com.hexhaki.piece.haki.StunFall;
import com.hexhaki.piece.network.PieceNetwork;
import com.hexhaki.fruit.FruitUtil;
import com.hexhaki.piece.network.S2CFall;
import com.hexhaki.piece.npc.Acts;
import com.hexhaki.piece.npc.Gesture;
import com.hexhaki.piece.npc.SeaFighter;
import java.util.HashMap;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * 2.4.4: every Haki stun's knockdown ({@link StunFall}; the original's {@code HakiServerController.knockDown}, which every stun goes
 * through: the Conqueror's release, its tap, its full charge, running into a charging user, is replaced by
 * {@link #knockDown}: {@code patch/PiecePatch} TRAMPOLINES). The original forced the swimming pose on the body (on anything but a player:
 * its head tipped back, "look up weird", the owner) and played a player its knockdown animations; now every body, players and every
 * mob, modded or not, falls down and lies there stunned: it is kept in the original's forced stun (frozen, its aim and path dropped)
 * for as long as it lies there ({@link StunFall#down}), and every client near sees it fall ({@link S2CFall}, drawn by
 * {@code client/fx/Tumbles}).
 *
 * <p>The way it falls: away from whoever let the Haki out, as best the knockdown can tell (it is not told): the push the stun just gave
 * it (the tap throws it back from the user), else the last release near it ({@link #released}), else the nearest other player, else
 * any way; {@link StunFall#direction} then sends most falls about straight away, some to one side.
 */
@Mod.EventBusSubscriber(modid = "hexhaki")
public final class HakiFalls {
    /** The original's forced stun: the game tick it ends (the body's own data; its tick handler freezes the body until then). */
    static final String STUN = "HexHakiForcedConquerorStunUntil";
    /** A release counts as the one that knocked a body down this long after (ticks) and this near (blocks). */
    static final long RELEASE_FRESH = 60L;
    static final double RELEASE_NEAR = 64.0;
    /** The nearest other player within this (blocks) counts as the Haki user. */
    static final double USER_NEAR = 32.0;
    /** A push faster than this (blocks a tick, along the ground) tells the way the stun came from. */
    static final double PUSHED = 0.03;

    /**
     * A body down: when it falls and until when it lies there (game ticks), the way it falls, its seed, and whether the clients have been
     * told: one a release's front has yet to reach is stunned already and falls as the front gets there ({@link ConquerorRelease#wait}).
     */
    record Down(ServerLevel level, long start, long until, float dx, float dz, long seed, boolean told) {
        Down till(long later) {
            return new Down(this.level, this.start, later, this.dx, this.dz, this.seed, this.told);
        }

        Down fallen() {
            return new Down(this.level, this.start, this.until, this.dx, this.dz, this.seed, true);
        }

        Down turned(double x, double z) {
            return new Down(this.level, this.start, this.until, (float) x, (float) z, this.seed, this.told);
        }

        S2CFall message(int body) {
            return new S2CFall(body, this.dx, this.dz, (int) (this.until - this.start), this.seed);
        }
    }

    private static final Map<Integer, Down> DOWN = WorldMemory.of(new HashMap<>());
    /** Each level's last Haki release: where (x, z) and when. */
    private static final Map<ServerLevel, double[]> RELEASES = new WeakHashMap<>();

    private HakiFalls() {
    }

    /** {@code player} let its Haki out (ConquerorRelease.visual): the bodies it knocks down fall away from it. */
    public static void released(ServerPlayer player) {
        if (player.m_9236_() instanceof ServerLevel level) {
            RELEASES.put(level, new double[] {player.m_20185_(), player.m_20189_(), level.m_46467_()});
        }
    }

    /**
     * The original's knockdown ({@code ticks} long; {@code lastStand}: the last stand's blast did it): {@code body} falls down and lies
     * there stunned. Called again while it is down, it only stays down longer.
     */
    public static void knockDown(ServerLevel level, LivingEntity body, int ticks, boolean lastStand) {
        knockDown(level, body, ticks, lastStand, null, false);
    }

    /**
     * The same by {@code by} (null: not known). A player knocked down by a player takes the shared hard-control ladder's share of
     * {@code ticks} (server/CrowdControl; none while immune), unless {@code counted} (the caller asked the ladder already).
     */
    public static void knockDown(ServerLevel level, LivingEntity body, int ticks, boolean lastStand, net.minecraft.world.entity.Entity by,
                                 boolean counted) {
        if (level == null || body == null || !body.m_6084_() || body.m_213877_() || com.hexhaki.piece.boss.BossGuard.immovable(body)
            || Kin.of(by, body) || Kin.truce(by, body) || Kin.shielded(body)) {
            return; // a boss (a legend or a sea beast) never falls; nor does a player's family to that player
        }
        if (!counted) {
            int asked = ticks;
            ticks = CrowdControl.hard(body, by, ticks);
            if (ticks < asked) {
                clamp(level, body, ticks); // the original's forced stun, set before it calls here, no longer than the ladder's share
            }
            if (ticks <= 0) {
                return; // immune for now: the knock-down does not land
            }
        }
        long now = level.m_46467_();
        int down = StunFall.down(ticks);
        cutOff(level, body, now);
        // kept in the original's forced stun while it lies there (frozen, sprinting stopped, a mob's aim and path dropped each tick)
        CompoundTag data = body.getPersistentData();
        data.m_128356_(STUN, Math.max(data.m_128454_(STUN), now + down));
        body.m_7292_(new MobEffectInstance(MobEffects.f_19597_, down + 5, 10, false, false, false));
        if (body instanceof Mob mob) {
            mob.m_6710_(null);
            mob.m_21573_().m_26573_();
        }
        if (body instanceof net.minecraft.server.level.ServerPlayer player) {
            // 4.6.9 (the owner: "the stun clearly isn't a stun. Players can still move"): their client locked while they lie there
            PieceNetwork.sendTo(player, new com.hexhaki.piece.network.S2CLock(
                (int) Math.max(down, data.m_128454_(STUN) - now) + StunFall.GETUP_TICKS));
        }
        int id = body.m_19879_();
        Down was = DOWN.get(id);
        if (was != null && was.level() == level && now < was.until() + StunFall.GETUP_TICKS) {
            long until = Math.max(was.until(), now + down);
            if (until > was.until()) {
                Down longer = was.till(until);
                DOWN.put(id, longer);
                if (was.told()) {
                    PieceNetwork.around(body, longer.message(id));
                }
            }
            return;
        }
        double[] away = away(level, body, now);
        double[] way = StunFall.direction(away[0], away[1], body.m_217043_().m_188500_(), body.m_217043_().m_188500_());
        long seed = body.m_217043_().m_188505_();
        int waits = Math.min(ConquerorRelease.wait(body), down - 1);
        Down fall = new Down(level, now + waits, now + down, (float) way[0], (float) way[1], seed, waits <= 0);
        DOWN.put(id, fall);
        if (fall.told()) {
            PieceNetwork.around(body, fall.message(id));
        }
    }

    /**
     * Whatever {@code body} is doing ends as it goes down: it lets go of a helm, a gun, a seat or a mount, its move, its aim and its
     * gesture are over, a player's charge too, and nothing of it goes off afterwards.
     */
    private static void cutOff(ServerLevel level, LivingEntity body, long now) {
        if (body.m_5803_()) {
            body.m_5796_();
        }
        if (body.m_20159_()) {
            body.m_8127_();
        }
        body.m_5810_();
        Clashes.stop(body, now, false);
        if (body instanceof ServerPlayer player) {
            CombatActions.cut(player);
            IronFist.forget(player);
            Kingbreaker.forget(player);
            SixPowers.forget(player);
            SwordServer.felled(player, now);
            FruitUtil.animate(player, "__clear__", 2);
        }
        if (body instanceof SeaFighter fighter) {
            fighter.felled(now);
        } else if (body instanceof Acts acts && acts.gesture() != Gesture.NONE) {
            acts.act(Gesture.NONE, now);
        }
        if (body instanceof Mob) {
            body.m_20153_(); // whoever rides it is off it
        }
        LAY.putIfAbsent(body.m_19879_(), body.m_20186_());
    }

    /** How high each body that is down last lay on something: a push lifts it only so far from there ({@link StunFall#rise}). */
    private static final Map<Integer, Double> LAY = WorldMemory.of(new HashMap<>());

    /**
     * patch/PiecePatch, in the original's tick of a stunned body, in place of stopping it dead ({@code x}, {@code y}, {@code z}: what it
     * was given there, each tick): a body that lies stunned is a body like any other to whatever strikes, throws or pulls it. It keeps
     * every push and comes to rest by its own weight and the ground's hold; it is only never sent up high, and sinks where nothing would
     * bring it down. One in the air of a throw that moves it by hand (server/Hurls, server/ConquerorClash) is moved by that alone.
     */
    public static void pushed(LivingEntity body, double x, double y, double z) {
        if (Hurls.flying(body) || ConquerorClash.flying(body)) {
            body.m_20334_(x, y, z);
            return;
        }
        Vec3 push = body.m_20184_();
        double up = rises(body, push.f_82480_);
        if (!body.m_20096_() && up < 0.02) {
            up = Math.min(up, -StunFall.SINK);
        }
        if (up != push.f_82480_) {
            body.m_20334_(push.f_82479_, up, push.f_82481_);
        }
    }

    /** Whether {@code body} can do nothing now: down and stunned, or held in a move that has it. */
    public static boolean helpless(LivingEntity body) {
        return down(body) || Pins.pinned(body, body.m_9236_().m_46467_());
    }

    /** A mob that lies stunned hurts nobody: no touch, blow or blade of its own begun before it fell still lands. */
    @SubscribeEvent
    public static void strikes(net.minecraftforge.event.entity.living.LivingAttackEvent event) {
        if (!DOWN.isEmpty() && event.getSource().m_7640_() instanceof Mob mob && !mob.m_9236_().f_46443_ && down(mob)) {
            event.setCanceled(true);
        }
    }

    private static double rises(LivingEntity body, double up) {
        int id = body.m_19879_();
        double y = body.m_20186_();
        if (body.m_20096_() || !LAY.containsKey(id)) {
            LAY.put(id, y);
        }
        return StunFall.rise(up, y - LAY.get(id));
    }

    /**
     * mixin/MobMixin, before {@code mob} thinks: true while it is down, or held in a move that has it (server/Pins: WiFi Haki, a finisher),
     * and then it does not think at all: it sees no foe, goes nowhere, strikes and shoots at nothing, whatever mob it is. The awe of a
     * Conqueror's Haki alone goes on counting (server/HakiAwe: it shows once it is up again).
     */
    public static boolean still(Mob mob) {
        if (!(mob.m_9236_() instanceof ServerLevel level)) {
            return false;
        }
        boolean down = DOWN.containsKey(mob.m_19879_());
        if (!down && (com.hexhaki.piece.boss.BossGuard.immovable(mob) || !Pins.pinned(mob, level.m_46467_()))) {
            return false;
        }
        mob.m_7910_(0.0F);
        mob.m_21570_(0.0F);
        mob.m_6862_(false);
        if (mob instanceof Creeper creeper) {
            creeper.m_32283_(-1);
        }
        if (down && mob instanceof PathfinderMob body && mob instanceof Acts) {
            HakiAwe.drives(body, level, level.m_46467_());
        }
        return true;
    }

    /**
     * The original's forced stun on {@code body} (its full charge sets it before it knocks down) cut to end {@code ticks} from now at the
     * latest, its long slows with it (server/CrowdControl gave a player a shorter hard control than the original asked for).
     */
    static void clamp(ServerLevel level, LivingEntity body, int ticks) {
        long now = level.m_46467_();
        CompoundTag data = body.getPersistentData();
        long until = now + Math.max(0, ticks);
        if (data.m_128454_(STUN) > until) {
            data.m_128356_(STUN, until);
        }
        if (ticks <= 0) {
            body.m_21195_(MobEffects.f_19597_);
            body.m_21195_(MobEffects.f_19613_);
        }
    }

    /** The way away from whoever knocked {@code body} down (x, z; zero: not known). */
    static double[] away(ServerLevel level, LivingEntity body, long now) {
        Vec3 push = body.m_20184_();
        if (Math.hypot(push.f_82479_, push.f_82481_) > PUSHED) {
            return new double[] {push.f_82479_, push.f_82481_};
        }
        double[] release = RELEASES.get(level);
        if (release != null && now - (long) release[2] <= RELEASE_FRESH) {
            double dx = body.m_20185_() - release[0];
            double dz = body.m_20189_() - release[1];
            if (Math.hypot(dx, dz) <= RELEASE_NEAR && Math.hypot(dx, dz) > 1.0E-3) {
                return new double[] {dx, dz};
            }
        }
        Player nearest = null;
        double best = USER_NEAR * USER_NEAR;
        for (Player player : level.m_6907_()) {
            if (player == body || !player.m_6084_()) {
                continue;
            }
            double d = player.m_20280_(body);
            if (d < best) {
                best = d;
                nearest = player;
            }
        }
        if (nearest != null) {
            return new double[] {body.m_20185_() - nearest.m_20185_(), body.m_20189_() - nearest.m_20189_()};
        }
        return new double[] {0.0, 0.0};
    }

    /** {@code body} lifted out of its knockdown at once (a hold has caught it): the original's forced stun ended, every client near told. */
    public static void lift(ServerLevel level, LivingEntity body) {
        if (DOWN.remove(body.m_19879_()) == null) {
            return;
        }
        body.getPersistentData().m_128356_(STUN, 0L);
        PieceNetwork.around(body, new S2CFall(body.m_19879_(), 0.0F, 0.0F, -1, 0L));
    }

    /** {@code body}, down, came to a wall: it lies the way ({@code x}, {@code z}) out of it from here on, not into it (server/Crashes). */
    static void turned(LivingEntity body, double x, double z) {
        DOWN.computeIfPresent(body.m_19879_(), (id, down) -> down.turned(x, z));
    }

    /** True while {@code body} lies stunned (or is getting up). */
    public static boolean down(LivingEntity body) {
        return body != null && DOWN.containsKey(body.m_19879_());
    }

    @SubscribeEvent
    public static void fallTick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.level instanceof ServerLevel level) || DOWN.isEmpty()) {
            return;
        }
        long now = level.m_46467_();
        DOWN.values().removeIf(down -> down.level() == level && (now >= down.until() + StunFall.GETUP_TICKS || now < down.start() - 100L));
        LAY.keySet().retainAll(DOWN.keySet());
        DOWN.replaceAll((id, down) -> down.told() || down.level() != level || now < down.start() ? down : falls(level, id, down));
        // whatever throws a body that is down may lift it off the ground, never high (StunFall.rise)
        for (java.util.Map.Entry<Integer, Down> e : DOWN.entrySet()) {
            if (e.getValue().level() != level) {
                continue;
            }
            net.minecraft.world.entity.Entity body = level.m_6815_(e.getKey());
            if (body instanceof LivingEntity living && living.m_6084_() && !Hurls.flying(living)) {
                Vec3 motion = living.m_20184_();
                double up = rises(living, motion.f_82480_);
                if (up < motion.f_82480_) {
                    living.m_20256_(new Vec3(motion.f_82479_, up, motion.f_82481_));
                    living.f_19864_ = true;
                }
            }
        }
    }

    /** The front has reached {@code id}: every client near sees it fall. */
    private static Down falls(ServerLevel level, int id, Down down) {
        net.minecraft.world.entity.Entity body = level.m_6815_(id);
        if (body != null) {
            PieceNetwork.around(body, down.message(id));
        }
        return down.fallen();
    }
}
