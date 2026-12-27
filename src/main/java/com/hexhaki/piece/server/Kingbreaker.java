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
import com.hexhaki.fruit.FruitUtil;
import com.hexhaki.fx.Impact;
import com.hexhaki.piece.boss.BossGuard;
import com.hexhaki.piece.fist.KingRules;
import com.hexhaki.piece.fist.KingRules.Coat;
import com.hexhaki.piece.fist.MeetRules;
import com.hexhaki.piece.ironfist.IronSounds;
import com.hexhaki.piece.network.PieceNetwork;
import com.hexhaki.piece.network.S2CUoFx;
import com.hexhaki.piece.progress.Attribute;
import com.hexhaki.piece.progress.ProgressRules;
import com.hexhaki.piece.quest.QuestBook;
import com.hexhaki.piece.style.Hit;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.server.ServerStoppingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Kingbreaker (fist/KingRules has its numbers): one punch, tapped or held, whose force goes on through the air in a cone. It hurts and
 * throws back everybody under it, breaks the ground beneath it and whatever wall stops it, and works through a ship's hull. The Haki that is
 * on goes with it for its Energy: the coat, and Ryou further yet. It belongs to no fighting style and no fruit; its quest chain opens it
 * (quest/QuestBook). Two of them thrown at each other never pass: the fists meet (server/FistClash).
 */
@Mod.EventBusSubscriber(modid = "hexhaki")
public final class Kingbreaker {
    /** C2SStyleAction's codes: the key down, and let go of. */
    public static final int DOWN = 48;
    public static final int UP = 49;
    /** S2CUoFx's kinds (client/fist/KingFx). The fist held: id the seed, bx the coat, by 1 begun, 0 let go of. */
    public static final int HOLD = 1060;
    /** The force: x, y, z the fist, a the way, bx its reach, by its cone, bz the coat, size its strength, id the seed, ticks 1 a tap. */
    public static final int PUNCH = 1061;
    /** Somebody it takes: x, y, z their middle, a the way, bx when it reaches them, bz the coat, size how tall. */
    public static final int STRUCK = 1062;
    /** The most bodies the force is drawn bursting past. */
    static final int STRUCK_MOST = 14;
    private static final UUID WEIGHT = UUID.fromString("5b0c1a1e-6f0f-4c3e-9a55-6f7a2d1c8e41");

    /** One player's punch. */
    static final class State {
        long ready;
        long busyUntil;
        /** When the key went down (-1: not held). */
        long since = -1;
        int seed;
        /** When the last one was let go of, and that of the punch on its way (-1: none) and when its force goes. */
        long last = Long.MIN_VALUE / 4;
        long thrown = -1;
        long strikes;
        boolean tap;
        double charge;
        Coat coat = Coat.BARE;
        boolean slowed;
    }

    private static final Map<UUID, State> STATES = WorldMemory.of(new HashMap<>());

    private Kingbreaker() {
    }

    static State state(ServerPlayer player) {
        return STATES.computeIfAbsent(player.m_20148_(), id -> new State());
    }

    /** Whether {@code player} holds the fist or is throwing it (nothing else is thrown meanwhile). */
    static boolean committed(ServerPlayer player, long now) {
        State s = STATES.get(player.m_20148_());
        return s != null && (s.since >= 0 || s.thrown >= 0 || now < s.busyUntil);
    }

    /** What is on the fist: Ryou, the coat, or nothing. */
    static Coat coat(ServerPlayer player) {
        return ConquerorAura.ryou(player) ? Coat.RYOU : IronFist.armament(player) ? Coat.ARMAMENT : Coat.BARE;
    }

    /** The key ({@link #DOWN}, {@link #UP}). */
    static void press(ServerPlayer player, int code) {
        long now = player.m_9236_().m_46467_();
        if (code == UP) {
            State s = STATES.get(player.m_20148_());
            if (s != null && s.since >= 0) {
                letGo(player, s, now);
            }
            return;
        }
        State s = state(player);
        if (s.since >= 0 || s.thrown >= 0 || now < s.busyUntil || now < s.ready && !OpMode.on(player) || !may(player, now)) {
            return;
        }
        s.since = now;
        s.seed = player.m_217043_().m_188503_(0x7FFFFFF);
        FruitUtil.animate(player, "fist_hold", 3);
        hold(player, s, true);
        slow(player, s, true);
    }

    /** Whether the punch may be wound up now: an empty hand, nothing else going on. */
    private static boolean may(ServerPlayer player, long now) {
        return player.m_6084_() && !player.m_5833_() && !player.m_20159_() && player.m_21205_().m_41619_() && !ConquerorClash.busy(player)
            && !Clashes.staggered(player, now) && !HakiFalls.down(player) && !CarryServer.carrying(player) && !StyleServer.busy(player)
            && !IronFist.committed(player, now) && !SixPowers.busy(player) && !SwordServer.committed(player)
            && !HakiData.flag(player, "conquerorCharging");
    }

    /** The punch let go of: thrown a few ticks on, or met by another's. */
    private static void letGo(ServerPlayer player, State s, long now) {
        long held = now - s.since;
        s.since = -1;
        slow(player, s, false);
        hold(player, s, false);
        if (held < 0) {
            return; // the clock was set back
        }
        s.tap = KingRules.tapped(held);
        s.charge = s.tap ? 0.0 : KingRules.charge(held);
        s.coat = coat(player);
        if (s.coat != Coat.BARE && !EnergyServer.pay(player, KingRules.energy(s.tap))) {
            s.coat = Coat.BARE;
        }
        s.thrown = now;
        s.last = now;
        s.strikes = now + (s.tap ? KingRules.TAP_AT : KingRules.HELD_AT);
        s.busyUntil = s.strikes + KingRules.AFTER;
        s.ready = s.strikes + KingRules.cooldown(s.tap);
        LivingEntity foe = against(player, s, now);
        if (foe != null && FistClash.begin(player, foe)) {
            return;
        }
        FruitUtil.animate(player, s.tap ? "fist_tap" : "fist_throw", 1);
        IronFist.sound(player, player.m_146892_(), IronSounds.SWING, s.tap ? 1.0F : 1.3F, s.tap ? 1.05F : 0.8F);
    }

    /** Whoever answers {@code player}'s punch with their own: a player throwing or winding theirs up at them, or a warlord. */
    private static LivingEntity against(ServerPlayer player, State s, long now) {
        ServerLevel level = (ServerLevel) player.m_9236_();
        double range = KingRules.range(s.tap, s.charge, s.coat);
        LivingEntity best = null;
        double nearest = Double.MAX_VALUE;
        for (Map.Entry<UUID, State> e : STATES.entrySet()) {
            State o = e.getValue();
            if (o == s || o.since < 0 && (now < o.last || now - o.last > MeetRules.MEET)) {
                continue;
            }
            ServerPlayer other = Hearts.find(level, e.getKey());
            if (other == null || other == player || !other.m_6084_() || other.m_5833_() || ConquerorClash.busy(other)
                || !ConquerorClash.hostile(player, other)) {
                continue;
            }
            Coat coat = o.since < 0 ? o.coat : coat(other);
            double theirs = o.since < 0 ? KingRules.range(o.tap, o.charge, coat) : KingRules.range(KingRules.tapped(now - o.since), KingRules.charge(now - o.since), coat);
            double far = other.m_20182_().m_82554_(player.m_20182_());
            if (far < nearest && far <= Math.min(MeetRules.FURTHEST, range + theirs) && meets(level, player, other, true)) {
                best = other;
                nearest = far;
            }
        }
        if (best == null && !s.tap && s.charge >= WarlordHaki.FIST_ANSWERS) {
            best = WarlordHaki.fist(level, player, Math.min(MeetRules.FURTHEST, range * 1.25), now);
        }
        return best;
    }

    /** Whether the two are turned to each other ({@code both}: the other too), nothing solid between them. */
    static boolean meets(ServerLevel level, ServerPlayer player, LivingEntity other, boolean both) {
        Vec3 from = player.m_146892_();
        Vec3 d = other.m_146892_().m_82546_(from);
        Vec3 look = player.m_20154_();
        Vec3 theirs = other.m_20154_();
        return MeetRules.faces(d.f_82479_, d.f_82480_, d.f_82481_, look.f_82479_, look.f_82480_, look.f_82481_)
            && (!both || MeetRules.faces(-d.f_82479_, -d.f_82480_, -d.f_82481_, theirs.f_82479_, theirs.f_82480_, theirs.f_82481_))
            && level.m_45547_(new ClipContext(from, other.m_146892_(), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player)).m_6662_()
                == HitResult.Type.MISS;
    }

    /** The strongest Haki {@code player} has for a meeting of fists, on or not (fist/MeetRules' tiers). */
    static int tier(ServerPlayer player) {
        try {
            if (HakiGates.open(player, QuestBook.RYOU) && HakiGates.open(player, QuestBook.ARMAMENT)) {
                return ConquerorAura.conqueror(player) && HakiGates.open(player, QuestBook.CONQUEROR) ? MeetRules.CONQUEROR : MeetRules.RYOU;
            }
            return HakiGates.open(player, QuestBook.ARMAMENT) || IronFist.armament(player) ? MeetRules.ARMAMENT : MeetRules.NONE;
        } catch (RuntimeException failure) {
            com.hexhaki.piece.Guard.failed(failure, "Kingbreaker.tier");
            return MeetRules.NONE;
        }
    }

    /** What {@code player}'s Armament weighs in a meeting of fists, at {@code tier}. */
    static int strength(ServerPlayer player, int tier) {
        return MeetRules.strength(tier, HakiData.mastery(player, HakiType.ARMAMENT),
            ProgressRules.legendary(Attribute.ARMAMENT, ProgressServer.points(player, Attribute.ARMAMENT)));
    }

    // ------------------------------------------------------------------------------------------------------ the force

    private static void strike(ServerPlayer player, State s) {
        ServerLevel level = (ServerLevel) player.m_9236_();
        Vec3 look = player.m_20154_();
        Vec3 from = player.m_146892_().m_82520_(0.0, -0.3, 0.0).m_82549_(look.m_82490_(0.8));
        double range = KingRules.range(s.tap, s.charge, s.coat);
        double half = KingRules.half(s.tap, s.charge, s.coat);
        double strength = KingRules.strength(s.tap, s.charge, s.coat);
        double damage = KingRules.damage(s.tap, s.charge, s.coat);
        PieceNetwork.around(player, new S2CUoFx(PUNCH, s.seed, player.m_19879_(), from.f_82479_, from.f_82480_, from.f_82481_, (float) look.f_82479_,
            (float) look.f_82480_, (float) look.f_82481_, (float) range, (float) half, s.coat.ordinal(), (float) strength, s.tap ? 1 : 0));
        IronFist.sound(player, from, IronSounds.HEAVY, (float) (1.0 + 0.4 * strength), s.tap ? 1.1F : 0.85F);
        if (!s.tap) {
            IronFist.sound(player, from, IronSounds.BOOM, (float) (0.8 + 0.7 * strength), (float) (0.95 - 0.2 * strength));
        }
        if (s.coat != Coat.BARE) {
            IronFist.sound(player, from, IronSounds.HAKI, (float) (0.7 + 0.3 * strength), s.coat == Coat.RYOU ? 0.8F : 1.0F);
        }
        ShipStrikes.cone(player, from, look, range, half, (float) damage);
        int shown = 0;
        for (LivingEntity body : new ArrayList<>(level.m_6443_(LivingEntity.class, player.m_20191_().m_82400_(range + 2.0),
            e -> e != player && takes(player, e)))) {
            double far = under(level, player, from, look, range, half, body);
            if (far < 0.0) {
                continue;
            }
            double after = KingRules.arrives(far, range);
            Vec3 middle = StyleCombat.middle(body);
            Vec3 way = middle.m_82546_(from);
            Vec3 thrown = way.m_82556_() < 1.0E-4 ? look : way.m_82541_();
            if (shown++ < STRUCK_MOST) {
                PieceNetwork.around(player, new S2CUoFx(STRUCK, s.seed + shown, player.m_19879_(), middle.f_82479_, middle.f_82480_, middle.f_82481_,
                    (float) thrown.f_82479_, (float) thrown.f_82480_, (float) thrown.f_82481_, (float) after, 0.0F, s.coat.ordinal(), body.m_20206_(), 0));
            }
            float deals = (float) KingRules.damageAt(damage, far, range);
            boolean tap = s.tap;
            double push = KingRules.push(s.tap, s.charge, s.coat) * (1.0 - 0.35 * far / range);
            double lift = KingRules.lift(s.tap, s.charge);
            int down = s.tap ? 0 : (int) (16 + 18 * s.charge);
            IronFist.later(player, (int) Math.round(after), () -> land(player, level, body, deals, thrown, push, lift, tap, down));
        }
        ground(player, level, s, look, range, half, strength);
        wall(player, level, from, look, range, strength);
        ConquerorAura.lightning(player, level, from.m_82549_(look.m_82490_(Math.min(range * 0.6, s.tap ? 4.5 : 9.0))), s.tap ? 4.0 : 5.0 + 3.0 * s.charge);
        Impact.quake(level, from.m_82549_(look.m_82490_(range * 0.4)), range * 2.0, (float) (0.35 + 0.65 * strength), s.tap ? 7 : 10 + (int) (10 * strength));
    }

    /** Whom the punch may take: alive, a foe, not in a clash of their own, not one's own family. */
    private static boolean takes(ServerPlayer player, LivingEntity body) {
        return body.m_6084_() && !body.m_5833_() && !ConquerorClash.busy(body) && FruitUtil.foe(player, body) && !BlockHomieServer.mine(player, body)
            && !Kin.of(player, body);
    }

    /** How far out of the cone's point {@code body} is (its nearest part in clear sight), or -1 out of it. */
    private static double under(ServerLevel level, ServerPlayer player, Vec3 from, Vec3 look, double range, double half, LivingEntity body) {
        double width = body.m_20205_() * 0.5;
        double best = -1.0;
        for (double share : new double[] {0.05, 0.5, 0.9}) {
            Vec3 at = body.m_20182_().m_82520_(0.0, body.m_20206_() * share, 0.0);
            Vec3 to = at.m_82546_(from);
            double far = to.m_82553_();
            if (best >= 0.0 && far >= best
                || !KingRules.inside(to.f_82479_, to.f_82480_, to.f_82481_, look.f_82479_, look.f_82480_, look.f_82481_, range, half, width)) {
                continue;
            }
            BlockHitResult wall = level.m_45547_(new ClipContext(player.m_146892_(), at, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
            if (wall.m_6662_() == HitResult.Type.MISS || wall.m_82450_().m_82554_(at) <= width + 0.4) {
                best = Math.max(0.0, far - width);
            }
        }
        return best;
    }

    private static void land(ServerPlayer player, ServerLevel level, LivingEntity body, float damage, Vec3 way, double push, double lift, boolean tap, int down) {
        if (!takes(player, body) || body.m_9236_() != level) {
            return;
        }
        boolean stands = BossGuard.immovable(body);
        Vec3 flat = new Vec3(way.f_82479_, 0.0, way.f_82481_);
        flat = flat.m_82556_() < 1.0E-4 ? IronFist.flat(player) : flat.m_82541_();
        Vec3 thrown = stands ? Vec3.f_82478_ : new Vec3(flat.f_82479_ * push, lift + Math.max(0.0, way.f_82480_) * push * 0.6, flat.f_82481_ * push);
        if (!IronFist.hit(player, body, damage, thrown, 0, tap ? Hit.Weight.MEDIUM : Hit.Weight.HEAVY)) {
            return;
        }
        if (down > 0 && !stands && body.m_6084_()) {
            HakiFalls.knockDown(level, body, down, false, player, false);
        }
    }

    /** The ground under the cone breaks as the force passes over it, wherever there is ground close enough under it. */
    private static void ground(ServerPlayer player, ServerLevel level, State s, Vec3 look, double range, double half, double strength) {
        Vec3 flat = IronFist.flat(player);
        double level0 = Math.sqrt(look.f_82479_ * look.f_82479_ + look.f_82481_ * look.f_82481_);
        Vec3 foot = player.m_20182_();
        if (level0 < 0.35 || look.f_82480_ > 0.45 || MaguMoves.ground(level, foot.m_82549_(flat.m_82490_(2.0)), 1.2, KingRules.FLOOR) == null) {
            return; // thrown at the sky, or up in the air: no ground to break
        }
        double deep = s.tap ? KingRules.TAP_DEEP : KingRules.TAP_DEEP + (KingRules.HELD_DEEP - KingRules.TAP_DEEP) * s.charge;
        double end = range * 0.66;
        Vec3 side = new Vec3(-flat.f_82481_, 0.0, flat.f_82479_);
        double wide = 1.5 + end * Math.tan(Math.toRadians(half)) * 0.8;
        List<int[]> cells = new ArrayList<>();
        int r = (int) Math.ceil(Math.hypot(end, wide)) + 1;
        int cx = (int) Math.floor(foot.f_82479_);
        int cz = (int) Math.floor(foot.f_82481_);
        for (int x = cx - r; x <= cx + r; x++) {
            for (int z = cz - r; z <= cz + r; z++) {
                double dx = x + 0.5 - foot.f_82479_;
                double dz = z + 0.5 - foot.f_82481_;
                double along = dx * flat.f_82479_ + dz * flat.f_82481_;
                double d = KingRules.breaks(along, dx * side.f_82479_ + dz * side.f_82481_, range, half, deep, Craters.noise(x, 0, z));
                if (d <= 0.0) {
                    continue;
                }
                Vec3 top = MaguMoves.ground(level, new Vec3(x + 0.5, foot.f_82480_, z + 0.5), 1.6, KingRules.FLOOR);
                if (top == null) {
                    continue;
                }
                int order = (int) KingRules.arrives(along, range);
                int y = (int) Math.floor(top.f_82480_ - 0.01);
                for (int k = 0; k < Math.max(1, (int) Math.round(d)); k++) {
                    cells.add(new int[] {x, y - k, z, order});
                }
            }
        }
        IronFist.dig(level, player, cells, 1.0, Craters.REPAIR, s.tap ? 6 : 14);
        for (int k = 0; k < KingRules.bursts(s.tap); k++) {
            double along = KingRules.burst(k, s.tap, range);
            Vec3 out = MaguMoves.ground(level, foot.m_82549_(flat.m_82490_(along)).m_82549_(side.m_82490_(KingRules.aside(k, along, half))), 1.6,
                KingRules.FLOOR);
            if (out != null) {
                int chunks = KingRules.chunks(s.tap, strength);
                IronFist.later(player, (int) KingRules.arrives(along, range), () -> IronFist.debris(player, out, 2.5 + along * 0.55, 0.45 + 0.6 * strength, chunks));
            }
        }
    }

    /** What stands in the middle of its way is broken open. */
    private static void wall(ServerPlayer player, ServerLevel level, Vec3 from, Vec3 look, double range, double strength) {
        BlockHitResult hit = level.m_45547_(new ClipContext(player.m_146892_(), from.m_82549_(look.m_82490_(range)), ClipContext.Block.COLLIDER,
            ClipContext.Fluid.NONE, player));
        if (hit.m_6662_() != HitResult.Type.BLOCK) {
            return;
        }
        Vec3 at = hit.m_82450_();
        double far = at.m_82554_(from);
        double radius = (1.1 + 2.3 * strength) * (1.0 - 0.45 * far / range);
        IronFist.later(player, (int) Math.round(KingRules.arrives(far, range)), () -> {
            Craters.open(level, player, at, radius);
            IronFist.sound(player, at, IronSounds.SMASH, (float) (0.8 + 0.5 * strength), 0.9F);
        });
    }

    // ------------------------------------------------------------------------------------------------------ the hold

    private static void hold(ServerPlayer player, State s, boolean on) {
        Vec3 at = player.m_20182_();
        PieceNetwork.around(player, new S2CUoFx(HOLD, s.seed, player.m_19879_(), at.f_82479_, at.f_82480_, at.f_82481_, 0, 0, 0,
            coat(player).ordinal(), on ? 1.0F : 0.0F, 0, 0, 0));
        if (on) {
            IronFist.sound(player, player.m_146892_(), IronSounds.CHARGE, 0.7F, 1.2F);
        }
    }

    private static void slow(ServerPlayer player, State s, boolean on) {
        if (s.slowed == on) {
            return;
        }
        s.slowed = on;
        AttributeInstance pace = player.m_21051_(Attributes.f_22279_);
        if (pace == null) {
            return;
        }
        if (!on) {
            pace.m_22120_(WEIGHT);
        } else if (pace.m_22111_(WEIGHT) == null) {
            pace.m_22118_(new AttributeModifier(WEIGHT, "HexPiece held fist", -KingRules.SLOWED, AttributeModifier.Operation.MULTIPLY_TOTAL));
        }
    }

    /** Taken into a meeting of fists: the punch goes into it, its rest still to come. */
    static void taken(ServerPlayer player) {
        State s = state(player);
        long now = player.m_9236_().m_46467_();
        if (s.since >= 0) {
            s.since = -1;
            slow(player, s, false);
            hold(player, s, false);
        }
        s.thrown = -1;
        s.last = Long.MIN_VALUE / 4;
        s.busyUntil = now;
        s.ready = now + KingRules.cooldown(false);
    }

    /** The hold ends with nothing thrown: death, a log out, a fall, the powers put away. */
    public static void forget(ServerPlayer player) {
        State s = STATES.get(player.m_20148_());
        if (s == null) {
            return;
        }
        s.thrown = -1;
        if (s.since >= 0) {
            s.since = -1;
            slow(player, s, false);
            hold(player, s, false);
            if (player.m_6084_()) {
                FruitUtil.animate(player, "__clear__", 3);
            }
        }
    }

    @SubscribeEvent
    public static void tick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || STATES.isEmpty() || !(event.player instanceof ServerPlayer player)) {
            return;
        }
        State s = STATES.get(player.m_20148_());
        if (s == null) {
            return;
        }
        long now = player.m_9236_().m_46467_();
        if (s.since >= 0) {
            if (HakiFalls.down(player) || Clashes.staggered(player, now) || Pins.pinned(player, now) || !player.m_21205_().m_41619_()
                || Powers.off(player) || player.m_5833_() || player.m_20159_() || now < s.since) {
                forget(player); // knocked down, held, or something taken in hand: the fist is let go of
            } else if (now - s.since >= KingRules.MOST) {
                letGo(player, s, now);
            }
        }
        if (s.thrown >= 0 && now >= s.strikes) {
            s.thrown = -1;
            if (!HakiFalls.down(player) && player.m_6084_()) {
                strike(player, s);
            }
        }
    }

    @SubscribeEvent
    public static void died(LivingDeathEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            forget(player);
        }
    }

    @SubscribeEvent
    public static void changedDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            forget(player);
        }
    }

    @SubscribeEvent
    public static void loggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            forget(player);
            STATES.remove(player.m_20148_());
        }
    }

    @SubscribeEvent
    public static void stopping(ServerStoppingEvent event) {
        STATES.clear();
    }
}
