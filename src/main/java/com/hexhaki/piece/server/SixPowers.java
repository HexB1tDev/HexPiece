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

import com.hexhaki.fruit.FruitUtil;
import com.hexhaki.piece.sixpowers.Geppo;
import com.hexhaki.piece.sixpowers.Rankyaku;
import com.hexhaki.piece.style.FightSounds;
import com.hexhaki.piece.style.Slot;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * The Six Powers' own moves on the server. Moon Walk (Geppo), the air step Black Leg shares: with the style the active preset (never
 * passively), a fighter presses jump in the air and kicks off the air itself, up to {@link Geppo#STEPS} times before touching the ground again (the client moves the body, as it moves every
 * jump; the server keeps count, clears the fall and shows the step to everyone). Storm Leg (Rankyaku) is charged on its key: held, the
 * fighter springs into the air and hangs there upside down, the legs split and spun round faster and faster, the blade to come growing;
 * let go, one sweep of the leg throws it. The blade flies straight along the look, cuts
 * away the blocks it passes through (each grows back in time, server/Scars) and cuts every body it meets once. The other Six Powers moves
 * stay on StyleServer's shared path. Effects go out as S2CUoFx kinds 680 to 684 (client/sixpowers/SixFx draws them).
 */
@Mod.EventBusSubscriber(modid = "hexhaki")
public final class SixPowers {
    /** A step off the air: x, y, z the feet, bx the step (0 the first). */
    public static final int GEPPO = 680;
    /** Storm Leg's charge: bx 1 begun (x, y, z the feet, ticks its longest), 0 ended (by the charge reached, -1 cut short). */
    public static final int CHARGE = 681;
    /** The blade thrown: id its seed, x, y, z where it leaves, a its flight (unit), bx its charge, size its span, ticks its flight. */
    public static final int BLADE = 682;
    /** The blade spent before its range (it cut all it could): id its seed, x, y, z where it ended. */
    public static final int BLADE_END = 683;
    /** A body cut: x, y, z its middle, a the blade's flight. */
    public static final int CUT = 684;

    /** C2SStyleAction: a step off the air ({@code GEPPO_KEY} + the step), sent by the client as it makes it. */
    public static final int GEPPO_KEY = 96;

    /** How many blocks one blade cuts at its least charge, and how many more at its fullest, before it is spent. */
    static final int CUTS_LEAST = 40;
    static final int CUTS_MORE = 160;
    /** How near (blocks) a body's middle must pass the blade's face to be cut, past its edge and through its plane. */
    static final double REACH_EDGE = 0.7;
    static final double REACH_FACE = 1.1;

    static final class State {
        long chargeSince = -1;
        long busyUntil;
        long ready;
        int steps;
        long stepAt = Long.MIN_VALUE / 2;
        /** How much of the fall since the last kick has been forgiven ({@link Geppo#CUSHION} at most). */
        float forgiven;
    }

    private static final Map<UUID, State> STATES = WorldMemory.of(new HashMap<>());
    private static final List<UoMoves.Live> LIVE = WorldMemory.of(new ArrayList<>());
    private static int seeds;

    private SixPowers() {
    }

    static State state(ServerPlayer player) {
        return STATES.computeIfAbsent(player.m_20148_(), k -> new State());
    }

    static long now(ServerPlayer player) {
        return player.m_9236_().m_46467_();
    }

    /** True while the fighter spins on Storm Leg's charge or sweeps the leg: no other move of the style starts then. */
    public static boolean busy(ServerPlayer player) {
        State s = STATES.get(player.m_20148_());
        return s != null && (s.chargeSince >= 0 || now(player) < s.busyUntil);
    }

    // ------------------------------------------------------------------------------------------------------ the keys

    /** server/StyleServer: Storm Leg's key pressed in combat mode, the move open to the fighter. */
    public static void hold(ServerPlayer player) {
        State s = state(player);
        long now = now(player);
        if (s.chargeSince >= 0 || now < s.busyUntil || player.m_20159_() || now < s.ready && !OpMode.on(player)) {
            return;
        }
        if (player.m_20069_()) {
            throwBlade(player, s, now, 0.0); // in the water there is no spinning: the leg swept at once
            return;
        }
        s.chargeSince = now;
        // 6.6.1: on the ground it backflips onto one hand where it stands (its clip lifts the body; the body itself stays put); in the
        // air it is caught where it is, its hand on the air, and held up there while the key is (tick(), client/sixpowers/SixFx)
        Vec3 v = player.m_20184_();
        player.m_20334_(v.f_82479_ * 0.3, player.m_20096_() ? Math.min(v.f_82480_, 0.0) : Math.max(v.f_82480_, 0.25), v.f_82481_ * 0.3);
        player.f_19864_ = true;
        FruitUtil.animate(player, Rankyaku.CHARGE_CLIP, 2);
        Vec3 feet = player.m_20182_();
        ItoMoves.fx(player, CHARGE, 0, feet, Vec3.f_82478_, 1, 0, 0, Rankyaku.MOST);
        ItoMoves.sound(player, feet, "piece.supa.spin", 0.6F, 1.2F);
    }

    /** server/StyleServer: a Six Powers code past the slots (Storm Leg's key let go, or a step off the air). */
    public static void input(ServerPlayer player, int code) {
        if (code >= GEPPO_KEY) {
            geppo(player, code - GEPPO_KEY);
        } else if (code == IronFist.RELEASE + Slot.SPECIAL_A.ordinal()) {
            release(player);
        }
    }

    static void release(ServerPlayer player) {
        State s = STATES.get(player.m_20148_());
        if (s == null || s.chargeSince < 0) {
            return;
        }
        long now = now(player);
        double charge = Rankyaku.charge(now - s.chargeSince);
        s.chargeSince = -1;
        ItoMoves.fx(player, CHARGE, 0, player.m_20182_(), Vec3.f_82478_, 0, charge, 0, 0);
        throwBlade(player, s, now, charge);
    }

    static void throwBlade(ServerPlayer player, State s, long now, double charge) {
        boolean haki = IronFist.armament(player);
        s.busyUntil = now + Rankyaku.RELEASE;
        s.ready = now + Rankyaku.cooldown(charge);
        FruitUtil.animate(player, Rankyaku.RELEASE_CLIP, 2);
        ItoMoves.sound(player, player.m_20182_(), FightSounds.WHOOSH_HEAVY, 0.9F, 1.0F);
        ServerLevel level = (ServerLevel) player.m_9236_();
        LIVE.add(new UoMoves.Later(level, now + Rankyaku.KICK, () -> {
            if (player.m_6084_() && !player.m_213877_()) {
                launch(player, charge, haki);
            }
        }));
    }

    static void launch(ServerPlayer player, double charge, boolean haki) {
        ServerLevel level = (ServerLevel) player.m_9236_();
        Vec3 look = player.m_20154_();
        Vec3 from = player.m_20182_().m_82520_(0, Rankyaku.LAUNCH, 0).m_82549_(look.m_82490_(1.0));
        double width = Rankyaku.width(charge, haki);
        double speed = Rankyaku.speed(charge);
        int flight = Rankyaku.flight(Rankyaku.RANGE, speed);
        int seed = ++seeds;
        ItoMoves.fx(player, BLADE, seed, from, look, charge, 0, width, flight);
        ItoMoves.sound(player, from, FightSounds.AIR_BLADE, 0.9F + 0.5F * (float) charge, 1.05F - 0.15F * (float) charge);
        ItoMoves.lightning(player, from); // the Conqueror's lightning off the sweeping leg (Conqueror's Haki and Ryou on)
        int cuts = (int) Math.round(CUTS_LEAST + CUTS_MORE * charge);
        LIVE.add(new Blade(level, player, from, look, width, Rankyaku.damage(charge), speed, flight, cuts, seed, now(player)));
    }

    // ------------------------------------------------------------------------------------------------------ Moon Walk

    static void geppo(ServerPlayer player, int step) {
        geppo(player, step, false);
    }

    /**
     * Black Leg's kick off the air: the Six Powers' own Moon Walk (6.2.9: one air step for both styles), its burning leg leaving fire
     * under the sole (server/StyleServer).
     */
    public static void blackLeg(ServerPlayer player, int step) {
        geppo(player, step, BlackLeg.burning(player));
    }

    /** A kick off the air, counted, shown and its fall forgiven; the message's b.y whether a burning leg kicked it (fire, not air). */
    static void geppo(ServerPlayer player, int step, boolean fire) {
        if (player.m_20159_() || player.m_20069_() || player.m_21255_() || player.m_20096_()) {
            return;
        }
        State s = state(player);
        long now = now(player);
        int most = Geppo.STEPS;
        // two ticks short of the client's own gap: the two clocks need not agree to the tick, and packets can arrive bunched
        if (s.steps >= most || now - s.stepAt < Geppo.GAP - 2) {
            return;
        }
        s.steps++;
        s.stepAt = now;
        player.f_19789_ = 0.0F;
        s.forgiven = 0.0F;
        Vec3 feet = player.m_20182_();
        ItoMoves.fx(player, GEPPO, 0, feet, Vec3.f_82478_, Math.max(0, Math.min(most, step)), fire ? 1 : 0, 0, Geppo.LIFE);
        ItoMoves.sound(player, feet, FightSounds.AIR_STEP, 0.9F, 1.05F + 0.04F * s.steps);
        if (fire) {
            ItoMoves.sound(player, feet, FightSounds.FLAME_WHOOSH, 0.5F, 1.1F + 0.04F * s.steps);
        }
        ItoMoves.lightning(player, feet); // the Conqueror's lightning off the kicked air (Conqueror's Haki and Ryou on)
    }

    // ------------------------------------------------------------------------------------------------------ the blade in flight

    static final class Blade implements UoMoves.Live {
        final ServerLevel level;
        final ServerPlayer owner;
        final Vec3 from;
        final Vec3 d;
        final double[] frame;
        final double width;
        final float damage;
        final int flight;
        final int seed;
        final long born;
        /** How fast it flies (blocks a tick: the longer the charge, the faster: Rankyaku.speed). */
        final double speed;
        final Set<Integer> struck = new HashSet<>();
        final Set<Long> cut = new HashSet<>();
        int cuts;
        /** Its flight in the clashes (THE WILL OF BATTLE): a flying slash of air that meets other projectiles and coated blows. */
        final ClashFlights.Flight clash;
        float left = 1.0F;

        Blade(ServerLevel level, ServerPlayer owner, Vec3 from, Vec3 d, double width, float damage, double speed, int flight, int cuts, int seed,
              long born) {
            this.level = level;
            this.speed = speed;
            this.owner = owner;
            this.from = from;
            this.d = d;
            this.frame = Rankyaku.frame(d.f_82479_, d.f_82480_, d.f_82481_);
            this.width = width;
            this.damage = damage;
            this.flight = flight;
            this.cuts = cuts;
            this.seed = seed;
            this.born = born;
            this.clash = ClashFlights.shot(owner, true, null, com.hexhaki.piece.clash.ClashRules.Kind.BLADE,
                com.hexhaki.piece.clash.Attack.Look.AIR, speed * flight, Math.min(1.8, 0.35 * width), 0.0, damage, false, from,
                d.m_82490_(speed), 0.0);
        }

        @Override
        public ServerLevel level() {
            return this.level;
        }

        @Override
        public boolean tick(long now) {
            if (!this.owner.m_6084_() || this.owner.m_213877_()) {
                ClashFlights.close(this.clash);
                return true;
            }
            long age = now - this.born;
            Vec3 at = this.from.m_82549_(this.d.m_82490_(this.speed * age));
            double w = this.width * Rankyaku.open(age + 0.5);
            ClashFlights.Met met = ClashFlights.sweep(this.clash, at, at.m_82549_(this.d.m_82490_(this.speed)));
            if (met != null && met.stopped()) {
                // met and spent in the clash: it breaks up where they met, harming no one
                ItoMoves.fx(this.owner, BLADE_END, this.seed, met.at(), this.d, 0, 0, 0, 0);
                ConquerorAura.exploded(this.owner, this.level, met.at(), 1.2);
                ClashFlights.close(this.clash);
                return true;
            }
            if (met != null) {
                this.left = (float) met.left();
            }
            Vec3 next = at.m_82549_(this.d.m_82490_(this.speed));
            Vec3 hull = ShipStrikes.hull(this.owner, at, next, 0.3);
            if (hull != null) {
                // it cuts into a hull and breaks up there, as on stone
                ShipStrikes.sphere(this.owner, hull, Math.min(3.0, 0.6 + w * 0.3), this.damage * this.left);
                strike(at, w);
                ItoMoves.fx(this.owner, BLADE_END, this.seed, hull, this.d, 0, 0, 0, 0);
                ClashFlights.close(this.clash);
                return true;
            }
            boolean spent = cutBlocks(at, w);
            strike(at, w);
            if (spent) {
                ItoMoves.fx(this.owner, BLADE_END, this.seed, at, this.d, 0, 0, 0, 0);
                ClashFlights.close(this.clash);
                return true;
            }
            if (age >= this.flight) {
                ClashFlights.close(this.clash);
                return true;
            }
            return false;
        }

        /**
         * Cuts the soft blocks the blade's body sweeps through this tick (from {@code at} one tick's flight on): wood, dirt, gravel,
         * grass and the like ({@link #soft}). Stone, ores and whatever else a pickaxe is the tool for stop it where it meets them, as
         * does a block nothing breaks. True once it is spent.
         */
        boolean cutBlocks(Vec3 at, double w) {
            double[] f = this.frame;
            List<double[]> body = Rankyaku.body(w, 0.6);
            int sub = (int) Math.ceil(this.speed / 0.5);
            List<int[]> cells = new ArrayList<>();
            boolean griefing = IronFist.griefing(this.level);
            boolean stopped = false;
            for (int k = 0; k < sub && cells.size() < this.cuts && !stopped; k++) {
                double run = this.speed * k / sub;
                double cx = at.f_82479_ + this.d.f_82479_ * run;
                double cy = at.f_82480_ + this.d.f_82480_ * run;
                double cz = at.f_82481_ + this.d.f_82481_ * run;
                for (double[] p : body) {
                    int x = (int) Math.floor(cx + f[0] * p[0] + f[3] * p[1]);
                    int y = (int) Math.floor(cy + f[1] * p[0] + f[4] * p[1]);
                    int z = (int) Math.floor(cz + f[2] * p[0] + f[5] * p[1]);
                    if (!this.cut.add(((long) x & 0x3FFFFFFL) << 38 | ((long) y & 0xFFFL) << 26 | (long) z & 0x3FFFFFFL)) {
                        continue;
                    }
                    BlockPos pos = new BlockPos(x, y, z);
                    net.minecraft.world.level.block.state.BlockState state = this.level.m_8055_(pos);
                    if (state.m_60795_() || state.m_60812_(this.level, pos).m_83281_()) {
                        continue; // air, and what has nothing to meet (grass, flowers, water): flown through
                    }
                    if (!soft(state, this.level, pos)) {
                        stopped = true; // stone or ore: it breaks up on it
                        break;
                    }
                    if (griefing) {
                        cells.add(new int[] {x, y, z, 0});
                        if (cells.size() >= this.cuts) {
                            break;
                        }
                    }
                }
            }
            if (!cells.isEmpty()) {
                this.cuts -= cells.size();
                IronFist.dig(this.level, this.owner, cells, 0.0, Craters.REPAIR + Rankyaku.REGROW, 6);
            }
            return stopped || this.cuts <= 0;
        }

        /** Cuts every body whose middle the blade's face passes this tick (each once). */
        void strike(Vec3 at, double w) {
            double[] f = this.frame;
            double nx = f[1] * this.d.f_82481_ - f[2] * this.d.f_82480_;
            double ny = f[2] * this.d.f_82479_ - f[0] * this.d.f_82481_;
            double nz = f[0] * this.d.f_82480_ - f[1] * this.d.f_82479_;
            Vec3 mid = at.m_82549_(this.d.m_82490_(this.speed * 0.5));
            for (LivingEntity body : PikaMoves.foes(this.owner, mid, w * 0.5 + this.speed + 2.0)) {
                if (this.struck.contains(body.m_19879_())) {
                    continue;
                }
                Vec3 m = StyleCombat.middle(body);
                Vec3 rel = m.m_82546_(at);
                double along = rel.m_82526_(this.d);
                double across = Math.abs(rel.f_82479_ * f[0] + rel.f_82480_ * f[1] + rel.f_82481_ * f[2]);
                double off = Math.abs(rel.f_82479_ * nx + rel.f_82480_ * ny + rel.f_82481_ * nz);
                double reach = body.m_20205_() * 0.5;
                if (along < -Rankyaku.moon(0, w) - REACH_EDGE || along > this.speed + Rankyaku.lead(0, w) + REACH_EDGE
                    || across > w * 0.5 + reach + REACH_EDGE || off > body.m_20206_() * 0.5 + REACH_FACE) {
                    continue;
                }
                this.struck.add(body.m_19879_());
                if (IronFist.hit(this.owner, body, this.damage * this.left, this.d.m_82490_(0.9).m_82520_(0, 0.25, 0), 0)) {
                    ItoMoves.fx(this.owner, CUT, this.seed, m, this.d, 0, 0, 0, 0);
                    ItoMoves.sound(this.owner, m, "piece.supa.cut", 1.0F, 0.9F);
                    ItoMoves.lightning(this.owner, m);
                }
            }
        }
    }

    /**
     * 6.6.1: whether Storm Leg's blade cuts through a block: wood, dirt, gravel, grass, sand, leaves and the like; never what a pickaxe
     * is the tool for (stone, ores, bricks, metal) or what nothing breaks.
     */
    static boolean soft(net.minecraft.world.level.block.state.BlockState state, ServerLevel level, BlockPos pos) {
        return !state.m_204336_(net.minecraft.tags.BlockTags.f_144282_) && state.m_60800_(level, pos) >= 0.0F;
    }

    // ------------------------------------------------------------------------------------------------------ the tick

    static void tick(ServerPlayer player) {
        State s = STATES.get(player.m_20148_());
        if (s == null) {
            return;
        }
        if (player.m_20096_() || player.m_20069_() || player.m_20159_()) {
            s.steps = 0;
        } else if (s.steps > 0) {
            // the fall after the air steps is forgiven by as much as a kick lifts (a kick is a landing on the air itself); a longer
            // fall hurts as any other
            float off = Math.min(player.f_19789_, Geppo.CUSHION - s.forgiven);
            if (off > 0.0F) {
                player.f_19789_ -= off;
                s.forgiven += off;
            }
        }
        if (s.chargeSince < 0) {
            return;
        }
        long now = now(player);
        if (!player.m_6084_() || player.m_20159_() || player.m_20069_()) {
            forget(player); // mounted, in the water or dead: the spin is cut short
            return;
        }
        // held up in the air while it spins (its own client hangs the body there, client/sixpowers/SixFx): no fall counted
        player.f_19789_ = 0.0F;
        if (now - s.chargeSince >= Rankyaku.MOST) {
            release(player); // held its longest: it goes by itself
        } else {
            long held = now - s.chargeSince;
            float charge = (float) Rankyaku.charge(held);
            if (held == Rankyaku.FLIP) {
                ItoMoves.sound(player, player.m_20182_(), FightSounds.PUNCH, 0.6F, 0.7F); // the hand slapped down on the ground
            }
            if (Rankyaku.turned(held)) {
                // a whoosh each whole turn of the wind round the hand, coming quicker and higher as the spin gathers speed
                ItoMoves.sound(player, player.m_20182_(), FightSounds.WHOOSH, 0.35F + 0.35F * charge, 0.8F + 0.6F * charge);
            }
            if (Rankyaku.tornado(charge) > 0.0 && held % 8 == 0) {
                // the tornado's own roar once it closes round the body
                ItoMoves.sound(player, player.m_20182_(), "piece.supa.spin", 0.3F + 0.4F * (float) Rankyaku.tornado(charge), 0.9F + 0.3F * charge);
            }
        }
    }

    /** The spin cut short (combat mode off, the powers taken away, mounted or in the water): nothing is thrown. */
    public static void forget(ServerPlayer player) {
        State s = STATES.get(player.m_20148_());
        if (s == null || s.chargeSince < 0) {
            return;
        }
        s.chargeSince = -1;
        ItoMoves.fx(player, CHARGE, 0, player.m_20182_(), Vec3.f_82478_, 0, -1, 0, 0);
        FruitUtil.animate(player, "__clear__", 4);
    }

    @SubscribeEvent
    public static void playerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase == TickEvent.Phase.END && event.player instanceof ServerPlayer player && STATES.containsKey(player.m_20148_())) {
            tick(player);
        }
    }

    @SubscribeEvent
    public static void sixTick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.level instanceof ServerLevel level) || LIVE.isEmpty()) {
            return;
        }
        long now = level.m_46467_();
        List<UoMoves.Live> due = new ArrayList<>();
        for (UoMoves.Live live : LIVE) {
            if (live.level() == level) {
                due.add(live);
            }
        }
        for (UoMoves.Live live : due) {
            boolean done;
            try {
                done = live.tick(now);
            } catch (RuntimeException failure) {
                com.hexhaki.piece.Guard.failed(failure, "SixPowers.sixTick");
                done = true;
            }
            if (done) {
                LIVE.remove(live);
            }
        }
    }

    @SubscribeEvent
    public static void stopping(net.minecraftforge.event.server.ServerStoppingEvent event) {
        LIVE.clear();
        STATES.clear();
    }

    @SubscribeEvent
    public static void loggedOut(net.minecraftforge.event.entity.player.PlayerEvent.PlayerLoggedOutEvent event) {
        STATES.remove(event.getEntity().m_20148_());
    }
}
