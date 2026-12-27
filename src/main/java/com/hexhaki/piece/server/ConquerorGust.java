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
import com.hexhaki.gameplay.HakiProgression;
import com.hexhaki.piece.PieceSounds;
import com.hexhaki.piece.haki.GustRules;
import com.hexhaki.piece.network.PieceNetwork;
import com.hexhaki.piece.network.S2CUoFx;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * The tap of G: no lightning, a strong gust of wind in a cone before the player that pushes back and stuns for 2 seconds everyone whose
 * Conqueror's Haki is weaker. The releaser's own clip for it (each will's: haki/WillClips; no legs) gathers itself; {@link GustRules#AT} ticks
 * later the will blows out as wind:
 * a cone {@link GustRules#HALF} degrees either side of the look, as far as the releaser's Conqueror's mastery reaches
 * ({@link GustRules#range}). Every mob, NPC and player in it, in clear sight, whose Conqueror's Haki is weaker (or who has none:
 * {@link #strength}) is pushed straight back ({@link GustRules#push}) and, as the push ends, felled for 2 seconds
 * ({@link GustRules#STUN}); a stronger will stands in it. No lightning, no damage (its falls spared: ConquerorClash.spare). Two of them
 * let out against each other meet between their releasers in a small burst that shakes the ground ({@link #meet}): no clash. Every client
 * near draws the wind ({@link com.hexhaki.piece.server.ConquerorAura#GUST}: client/haki/GustFx, haki/GustArt) and hears it.
 */
@Mod.EventBusSubscriber(modid = "hexhaki")
public final class ConquerorGust {
    /** The tap's cooldown (ticks): GustRules', for ConquerorRelease.cooldown. */
    public static final long COOLDOWN = GustRules.COOLDOWN;
    private static final Map<UUID, Gust> GUSTS = WorldMemory.of(new HashMap<>());
    /** Bodies pushed, felled once the push has carried them ({@link GustRules#STUN_AFTER} ticks on). */
    private static final List<Pushed> PUSHED = WorldMemory.of(new ArrayList<>());

    /** The winds just let out: whom another's may still meet ({@link GustRules#MEET}). */
    private static final List<Wind> WINDS = WorldMemory.of(new ArrayList<>());

    /** One let out at {@code tick}, and whose winds it has met (their releasers' entity ids). */
    private record Wind(ServerPlayer player, ServerLevel level, Vec3 from, Vec3 look, double range, int mastery, long tick, java.util.Set<Integer> met) {
    }

    /** Winds on their way into each other: they meet {@code share} of the way from the first's releaser to the second's, at tick {@code at}. */
    private static final List<Burst> BURSTS = WorldMemory.of(new ArrayList<>());

    private record Burst(Wind first, Wind second, double share, long at) {
    }

    private record Gust(ServerPlayer player, long started, long seed) {
    }

    private record Pushed(ServerLevel level, LivingEntity body, long at, int stun) {
    }

    private ConquerorGust() {
    }

    /** G tapped (server/ConquerorRelease.visual): the pose begins; the wind blows {@link GustRules#AT} ticks on. */
    public static void begin(ServerPlayer player, long seed) {
        if (HakiGates.refuse(player, com.hexhaki.piece.quest.QuestBook.CONQUEROR)) {
            return; // 5.5.9: the Conqueror's Haki opens with its quest
        }
        GUSTS.put(player.m_20148_(), new Gust(player, player.m_9236_().m_46467_(), seed));
    }

    /** Whether {@code player}'s gust is on its way (G tapped, the wind not yet out). */
    public static boolean blowing(ServerPlayer player) {
        return GUSTS.containsKey(player.m_20148_());
    }

    /**
     * A body's Conqueror's Haki for the gust: 0 none (every mob, every NPC, a player whose Conqueror's has not awakened),
     * else 1 more than its mastery with its Legend ranks. The gust fells whoever is under the releaser's.
     */
    static int strength(LivingEntity body) {
        if (body instanceof ServerPlayer player) {
            boolean awakened;
            try {
                awakened = HakiProgression.conquerorAwakened(player);
            } catch (RuntimeException failure) {
                com.hexhaki.piece.Guard.failed(failure, "ConquerorGust.strength");
                awakened = false;
            }
            return awakened ? 1 + ConquerorClash.mastery(player) : 0;
        }
        return 0;
    }

    /** Whom the gust may take at all: alive, not a spectator, not in a clash, a mob or a player, not the releaser's mount or rider. */
    static boolean takes(ServerPlayer player, LivingEntity body) {
        // a sea beast is taken only to be spooked by a strong Haki (gustAt), never pushed; every other boss is passed by (ConquerorRelease.felled)
        return body.m_6084_() && !body.m_5833_() && !ConquerorClash.busy(body) && (SeaBeastServer.immune(body) || ConquerorRelease.felled(player, body));
    }

    @SubscribeEvent
    public static void gustTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || GUSTS.isEmpty() && PUSHED.isEmpty() && BURSTS.isEmpty()) {
            return;
        }
        Iterator<Gust> it = GUSTS.values().iterator();
        while (it.hasNext()) {
            Gust g = it.next();
            ServerPlayer player = g.player();
            if (player.m_213877_() || !player.m_6084_() || !(player.m_9236_() instanceof ServerLevel level)) {
                it.remove();
                continue;
            }
            long age = level.m_46467_() - g.started();
            if (age < 0) {
                it.remove(); // another world's clock
                continue;
            }
            if (age < GustRules.AT) {
                continue;
            }
            it.remove();
            try {
                blow(player, level, g.seed());
            } catch (RuntimeException failure) {
                com.hexhaki.piece.Guard.failed(failure, "ConquerorGust.gustTick");
                // a gust never stops the game
            }
        }
        Iterator<Burst> bursts = BURSTS.iterator();
        while (bursts.hasNext()) {
            Burst b = bursts.next();
            if (b.second().level().m_46467_() >= b.at()) {
                bursts.remove();
                burst(b);
            }
        }
        Iterator<Pushed> pushed = PUSHED.iterator();
        while (pushed.hasNext()) {
            Pushed p = pushed.next();
            if (!p.body().m_6084_() || p.body().m_213877_()) {
                pushed.remove();
            } else if (p.level().m_46467_() >= p.at()) {
                pushed.remove();
                ConquerorRelease.hold(p.level(), p.body(), p.stun());
            }
        }
    }

    /** The wind let out: drawn and heard by every client near, every weaker body in its cone pushed back, then felled. */
    static void blow(ServerPlayer player, ServerLevel level, long seed) {
        int mastery = HakiData.mastery(player, HakiType.CONQUEROR);
        double range = GustRules.range(mastery) * ConquerorRelease.range(player); // (Conqueror's points)
        Vec3 eye = player.m_146892_();
        Vec3 look = player.m_20154_();
        Vec3 from = eye.m_82520_(0.0, -GustRules.DROP, 0.0).m_82549_(look.m_82490_(GustRules.AHEAD));
        float strength = (float) GustRules.share(mastery);
        PieceNetwork.around(player, new S2CUoFx(ConquerorAura.GUST, (int) (seed & 0x7FFFFFFF), player.m_19879_(), from.f_82479_, from.f_82480_,
            from.f_82481_, (float) look.f_82479_, (float) look.f_82480_, (float) look.f_82481_, (float) range, (float) GustRules.HALF, 0.0F,
            strength, GustRules.LIFE));
        PieceSounds.playAt(player, from.f_82479_, from.f_82480_, from.f_82481_, GustRules.SOUND, GustRules.LOUD, GustRules.PITCH);
        java.util.Set<Integer> met = meet(new Wind(player, level, from, look, range, mastery, level.m_46467_(), new java.util.HashSet<>()));
        int mine = strength(player);
        double reach = range + 2.0;
        List<LivingEntity> near = new ArrayList<>(level.m_6443_(LivingEntity.class, player.m_20191_().m_82400_(reach), e -> e != player && takes(player, e)));
        near.sort(java.util.Comparator.comparingDouble(e -> e.m_20280_(player)));
        int seen = 0;
        for (LivingEntity body : near) {
            if (met.contains(body.m_19879_()) || !inCone(level, player, from, look, range, body)) {
                continue; // (whose own wind has met this one is not reached by it)
            }
            if (SeaBeastServer.immune(body)) {
                SeaBeastServer.awed(player, body); // 4.2.4: a sea beast is spooked by a strong Haki, never stunned
                continue;
            }
            if (strength(body) >= mine) {
                continue; // a will as strong or stronger stands in the wind
            }
            if (seen++ < GustRules.STRUCK_MOST) {
                burstsPast(player, from, look, range, body, (int) (seed & 0xFFFFFF) + seen);
            }
            push(player, level, body, mastery);
        }
    }

    /**
     * {@code wind} let out: another player's let out just before it against this one, or about to be (their pose has begun), meets it. The later
     * of the two sets off the burst between them. Returns the entity ids of the releasers whose winds it meets.
     */
    private static java.util.Set<Integer> meet(Wind wind) {
        WINDS.removeIf(w -> w.level() != wind.level() || wind.tick() - w.tick() > GustRules.MEET || wind.tick() < w.tick());
        for (Wind other : WINDS) {
            if (other.player() != wind.player() && against(wind, other.player(), other.from(), other.look(), other.range())) {
                wind.met().add(other.player().m_19879_());
                other.met().add(wind.player().m_19879_());
                double ahead = wind.tick() - other.tick();
                double dist = wind.from().m_82554_(other.from());
                BURSTS.add(new Burst(other, wind, GustRules.meetsAt(ahead, dist, other.range(), wind.range()),
                    wind.tick() + GustRules.meetsIn(ahead, dist, other.range(), wind.range())));
            }
        }
        for (Gust g : GUSTS.values()) { // (those whose wind is still in their hands)
            ServerPlayer them = g.player();
            if (them != wind.player() && them.m_6084_() && them.m_9236_() == wind.level()) {
                Vec3 look = them.m_20154_();
                double range = GustRules.range(HakiData.mastery(them, HakiType.CONQUEROR)) * ConquerorRelease.range(them);
                if (against(wind, them, them.m_146892_().m_82520_(0.0, -GustRules.DROP, 0.0).m_82549_(look.m_82490_(GustRules.AHEAD)), look, range)) {
                    wind.met().add(them.m_19879_());
                }
            }
        }
        WINDS.add(wind);
        return wind.met();
    }

    /** Whether {@code wind} and another's blow against each other, nothing solid between them. */
    private static boolean against(Wind wind, ServerPlayer them, Vec3 from, Vec3 look, double range) {
        Vec3 d = from.m_82546_(wind.from());
        Vec3 mine = wind.look();
        return GustRules.meets(d.f_82479_, d.f_82480_, d.f_82481_, mine.f_82479_, mine.f_82480_, mine.f_82481_, wind.range(), look.f_82479_, look.f_82480_,
            look.f_82481_, range) && wind.level().m_45547_(new ClipContext(wind.from(), from, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, them))
            .m_6662_() == HitResult.Type.MISS;
    }

    /** The two winds met: a small burst of air, its sound, and the ground shaking. Nobody is hurt or held. */
    private static void burst(Burst b) {
        Wind first = b.first();
        Wind second = b.second();
        if (first.player().m_213877_() || second.player().m_213877_()) {
            return;
        }
        Vec3 way = second.from().m_82546_(first.from());
        double dist = way.m_82553_();
        Vec3 at = first.from().m_82549_(way.m_82490_(b.share()));
        Vec3 unit = dist < 1.0E-3 ? first.look() : way.m_82490_(1.0 / dist);
        double radius = GustRules.met(first.mastery(), second.mastery());
        PieceNetwork.around(second.player(), new S2CUoFx(ConquerorAura.GUST_MET, (int) (second.tick() & 0xFFFFFF) + second.player().m_19879_(),
            first.player().m_19879_(), at.f_82479_, at.f_82480_, at.f_82481_, (float) unit.f_82479_, (float) unit.f_82480_, (float) unit.f_82481_,
            (float) second.player().m_19879_(), 0.0F, 0.0F, (float) radius, GustRules.MET_LIFE));
        PieceSounds.playAt(second.player(), at.f_82479_, at.f_82480_, at.f_82481_, GustRules.MET_SOUND, 1.1F, 1.25F);
        com.hexhaki.fx.Impact.quake(second.level(), at, 26.0, 0.65F, 12);
    }

    /** The air bursting past {@code body} as the wind reaches it: drawn by every client near. */
    private static void burstsPast(ServerPlayer player, Vec3 from, Vec3 look, double range, LivingEntity body, int seed) {
        Vec3 middle = body.m_20182_().m_82520_(0.0, body.m_20206_() * 0.55, 0.0);
        Vec3 way = middle.m_82546_(from);
        way = way.m_82556_() < 1.0E-4 ? look : way.m_82541_();
        PieceNetwork.around(player, new S2CUoFx(ConquerorAura.GUST_STRUCK, seed, player.m_19879_(), middle.f_82479_, middle.f_82480_, middle.f_82481_,
            (float) way.f_82479_, (float) way.f_82480_, (float) way.f_82481_, (float) GustRules.arrives(middle.m_82554_(from), range), 0.0F, 0.0F,
            body.m_20206_(), GustRules.STRUCK));
    }

    /**
     * Whether {@code body} is in the cone: any of its feet, middle or head within {@code range} (its width allowed), within
     * {@link GustRules#HALF} degrees of the look (its width's own angle allowed: a near wide body is caught at the cone's edge), and in
     * clear sight from the wind's start (no wall between).
     */
    static boolean inCone(ServerLevel level, ServerPlayer player, Vec3 from, Vec3 look, double range, LivingEntity body) {
        double width = body.m_20205_() * 0.5;
        double[] heights = {0.1, body.m_20206_() * 0.5, body.m_20206_() * 0.9};
        for (double h : heights) {
            Vec3 at = body.m_20182_().m_82520_(0.0, h, 0.0);
            Vec3 to = at.m_82546_(from);
            double dist = to.m_82553_();
            if (!GustRules.inside(to.f_82479_, to.f_82480_, to.f_82481_, look.f_82479_, look.f_82480_, look.f_82481_, range, width)) {
                continue;
            }
            if (dist < 1.0E-3) {
                return true;
            }
            BlockHitResult wall = level.m_45547_(new ClipContext(from, at, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
            if (wall.m_6662_() == HitResult.Type.MISS || wall.m_82450_().m_82554_(from) >= dist - 0.3) {
                return true;
            }
        }
        return false;
    }

    /** {@code body} pushed straight back from {@code player} (a little up with it), its falls spared, felled as the push ends. */
    static void push(ServerPlayer player, ServerLevel level, LivingEntity body, int mastery) {
        if (com.hexhaki.piece.boss.BossGuard.immovable(body)) {
            return; // never a boss
        }
        Vec3 away = body.m_20182_().m_82546_(player.m_20182_());
        away = new Vec3(away.f_82479_, 0.0, away.f_82481_);
        away = away.m_82556_() < 1.0E-6 ? new Vec3(player.m_20154_().f_82479_, 0.0, player.m_20154_().f_82481_) : away;
        away = away.m_82556_() < 1.0E-6 ? new Vec3(0.0, 0.0, 1.0) : away.m_82541_();
        double advanced = ConquerorRelease.advanced(player);
        double speed = GustRules.push(mastery) * Rage.times(player) * advanced;
        body.m_20256_(new Vec3(away.f_82479_ * speed, GustRules.LIFT, away.f_82481_ * speed));
        body.f_19864_ = true;
        ConquerorClash.spare(body, ConquerorClash.SPARE_AFTER);
        int stun = (int) Math.round(GustRules.STUN * Rage.times(player) * advanced * ConquerorRelease.holds(player));
        PUSHED.add(new Pushed(level, body, level.m_46467_() + GustRules.STUN_AFTER, stun));
    }

    @SubscribeEvent
    public static void stopping(net.minecraftforge.event.server.ServerStoppingEvent event) {
        GUSTS.clear();
        PUSHED.clear();
        WINDS.clear();
        BURSTS.clear();
    }
}
