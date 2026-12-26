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
import com.hexhaki.fruit.FruitServer;
import com.hexhaki.fx.Impact;
import com.hexhaki.gameplay.HakiServerController;
import com.hexhaki.piece.fleet.Hulls;
import com.hexhaki.piece.mera.MeraSounds;
import com.hexhaki.piece.network.PieceNetwork;
import com.hexhaki.piece.network.S2CUoFx;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * The Mera Mera no Mi's moves (server/MeraKit). Every hit, burn and throw is worked out here on the server's ticks, in step with its
 * animation (tools/mera_anims.py keeps the same beats); what everyone sees is one small {@link S2CUoFx} (kinds {@link #ARM_ON} to
 * {@link #LIT}, 800 to 829) and every client builds the fire from it (client/mera/MeraFx, mera/MeraArt). The fireflies' scatter and
 * hover are one formula both sides share ({@link #flyAt}), so a firefly is told once and only again when it sets off after a foe. Nothing
 * becomes a real fire block: the burning ground is drawn and its burns are worked out here; the Sun's crater repairs itself (Craters).
 */
@Mod.EventBusSubscriber(modid = "hexhaki")
public final class MeraMoves {
    // ---- what the client draws (S2CUoFx kinds 800 to 829 are the Mera fruit's)
    /** Flaming Fist: the user's arm set alight, ready in ticks. */
    public static final int ARM_ON = 800;
    /** The arm's fire gone (the fist shot, or the move cut short). */
    public static final int ARM_OFF = 801;
    /** The fist of fire flying: x, y, z from, a its step a tick, size its size, ticks its flight, id its seed. */
    public static final int FIST = 802;
    /** Fire bursting: x, y, z, size its radius, by the seed of what burst here (the clients stop drawing it), id its seed. */
    public static final int BURST = 803;
    /** One firefly scattered: x, y, z from, a its first step, ticks until it is lit (from now), id its seed. */
    public static final int FLY = 804;
    /** A lit firefly set off after a body: x, y, z where it is, ticks the body's entity id, id its seed. */
    public static final int HOME = 805;
    /** A firefly gone: x, y, z where, bx 1 it struck (a little burst) or 0 it burned out, id its seed. */
    public static final int POP = 806;
    /** A lance of fire flying: x, y, z from, a its step a tick, ticks its flight, id its seed. */
    public static final int LANCE = 807;
    /**
     * A lance left in a body: id the lance's seed, ticks the body's entity id, x, y, z its tip from the body's feet, a its way, bx the
     * ticks until it bursts, bz the body's facing (degrees) when it went in (the lance turns with the body).
     */
    public static final int STUCK = 808;
    /** A body's lances gone: ticks the body's entity id, bx 1 put out by water (steam) or 0 burst. */
    public static final int UNSTUCK = 809;
    /** Ace: x, y, z where the feet left, a where they arrived. */
    public static final int VANISH = 810;
    /** The Sun gathering over the user's raised hand (user), and let go or cut short. */
    public static final int SUN_ON = 811;
    public static final int SUN_OFF = 812;
    /** The Sun thrown: x, y, z from (its middle), a its step a tick, size its radius, ticks its flight, id its seed. */
    public static final int SUN = 813;
    /** The Sun bursting: x, y, z, size the blast's radius, by the Sun's seed, id its seed. */
    public static final int NOVA = 814;
    /** Fire left burning on the ground: x, y, z on the ground, size its radius, ticks its life, id its seed. */
    public static final int FIELD = 815;
    /** A blow through the Logia body: id the body's entity id, x, y, z the hole, a its face (toward the blow), size its radius. */
    public static final int HOLE = 816;
    /** All of the user's fireflies catching alight at once, now (user). */
    public static final int LIT = 817;

    // ---- numbers
    /**
     * Flaming Fist: the least it burns before it goes and its full charge (ticks), then at its full: the fist's speed (blocks a tick),
     * reach, size, its burst, its damage, the burn, its cooldown. Let go sooner it goes sooner, smaller and is back sooner ({@link #fistPower}).
     */
    public static final int FIST_LEAST = 8;
    public static final int FIST_CHARGE = 40;
    public static final double FIST_SPEED = 2.0;
    public static final double FIST_RANGE = 35.0;
    public static final double FIST_SIZE = 1.1;
    public static final double FIST_BLAST = 4.0;
    static final float FIST_DAMAGE = 12.0F;
    static final float FIST_SPLASH = 10.0F;
    static final int FIST_FIRE = 6;
    static final int FIST_COOL = 160;
    /** Fireflies: how many, how wide they scatter (degrees each side), their speed out and how it dies away each tick, for how long. */
    public static final int FLIES = 10;
    static final double FLY_HALF = 70.0;
    static final double FLY_SPEED_MIN = 0.55;
    static final double FLY_SPEED_MAX = 1.1;
    public static final double FLY_DRAG = 0.84;
    public static final int FLY_SCATTER = 16;
    /** When they light (ticks after the scatter), how far they look for a foe, how fast they fly at it, how long a lit one lasts. */
    public static final int FLY_LIT = 60;
    static final double FLY_SEEK = 24.0;
    public static final double FLY_HOME_SPEED = 0.7;
    public static final double FLY_HOME_MOST = 1.4;
    public static final int FLY_LIFE = 140;
    static final int FLY_COOL = 240;
    /** Ace: how far, the blast where the user was, its cooldown. */
    public static final double ACE_RANGE = 64.0;
    static final double ACE_BLAST = 2.5;
    static final int ACE_COOL = 100;
    /** Flaming Lances: speed, reach, how many bodies each goes through, the hit, how long they stay in, their burst, the cooldown. */
    public static final double LANCE_SPEED = 3.0;
    public static final double LANCE_RANGE = 40.0;
    public static final double LANCE_LENGTH = 2.6;
    static final int LANCE_PIERCE = 3;
    static final float LANCE_DAMAGE = 6.0F;
    public static final int LANCE_STAY = 200;
    static final float LANCE_BURST = 12.0F;
    static final int LANCE_COOL = 240;
    /** The Sun: how high over the hand, its radius from a tap to a full charge, the full charge and the most it is held (ticks). */
    public static final double SUN_HIGH = 6.0;
    public static final double SUN_SMALL = 0.6;
    public static final double SUN_BIG = 5.8;
    public static final int SUN_FULL = 100;
    static final int SUN_HOLD_MOST = 200;
    public static final double SUN_SPEED = 1.1;
    static final double SUN_RANGE = 60.0;
    /** The fire left burning: how often it burns those in it (ticks), the most patches at once. */
    static final int FIELD_EVERY = 10;
    static final int MOST_FIELDS = 12;
    /** At most one hole of fire a body this often (ticks). */
    static final int HOLE_EVERY = 4;

    /** Each player's state of the kit. */
    static final class State {
        long busyUntil;
        long fistSince = -1;
        boolean fistLet;
        long sunSince = -1;
        long holeNext;
    }

    /** Fire left burning on the ground: where, how wide, until when. */
    record Field(ServerLevel level, ServerPlayer owner, Vec3 at, double radius, long until) {
    }

    /** A lance left in a body: whose, the body, its seed, when it bursts. */
    record Stuck(ServerPlayer owner, LivingEntity body, int seed, long until) {
    }

    private static final Map<UUID, State> STATES = WorldMemory.of(new HashMap<>());
    private static final List<UoMoves.Live> LIVE = WorldMemory.of(new ArrayList<>());
    private static final List<Field> FIELDS = WorldMemory.of(new ArrayList<>());
    private static final List<Stuck> LODGED = WorldMemory.of(new ArrayList<>());
    private static int seeds;
    private static int frames = (1 << 30) + (1 << 29) + (1 << 26);

    private MeraMoves() {
    }

    static State state(ServerPlayer player) {
        return STATES.computeIfAbsent(player.m_20148_(), k -> new State());
    }

    static long now(ServerPlayer player) {
        return player.m_9236_().m_46467_();
    }

    static void fx(ServerPlayer player, int kind, int id, Vec3 at, Vec3 a, double bx, double by, double bz, double size, int ticks) {
        PieceNetwork.around(player, new S2CUoFx(kind, id, player.m_19879_(), at.f_82479_, at.f_82480_, at.f_82481_, (float) a.f_82479_,
            (float) a.f_82480_, (float) a.f_82481_, (float) bx, (float) by, (float) bz, (float) size, ticks));
    }

    static void fx(ServerPlayer player, int kind, int id) {
        PieceNetwork.around(player, S2CUoFx.of(kind, id, player.m_19879_()));
    }

    static void sound(ServerPlayer player, Vec3 at, String name, float volume, float pitch) {
        SoundEvent event = com.hexhaki.piece.PieceSounds.event(name);
        if (event != null) {
            player.m_9236_().m_6263_(null, at.f_82479_, at.f_82480_, at.f_82481_, event, SoundSource.PLAYERS, volume, pitch);
        }
    }

    static boolean ready(ServerPlayer player, FruitMove move) {
        return MoveRests.ready(player, move);
    }

    static void cool(ServerPlayer player, FruitMove move, int ticks) {
        MoveRests.start(player, move, ticks);
        FruitServer.sync(player);
    }

    static void animate(ServerPlayer player, String name) {
        HakiServerController.animate(player, name, 1);
    }

    static void later(ServerPlayer player, int ticks, Runnable action) {
        ServerLevel level = (ServerLevel) player.m_9236_();
        LIVE.add(new UoMoves.Later(level, now(player) + Math.max(0, ticks), () -> {
            if (player.m_6084_()) {
                action.run();
            }
        }));
    }

    static boolean busy(State s, long now) {
        return s.fistSince >= 0 || s.sunSince >= 0 || now < s.busyUntil;
    }

    static Vec3 side(Vec3 look) {
        Vec3 side = look.m_82537_(new Vec3(0, 1, 0));
        return side.m_82556_() < 1.0E-6 ? new Vec3(1, 0, 0) : side.m_82541_();
    }

    /** The right fist, out in front of the right shoulder at about the eye's height. */
    static Vec3 fist(ServerPlayer player) {
        Vec3 look = player.m_20154_();
        return player.m_146892_().m_82549_(look.m_82490_(1.0)).m_82549_(side(look).m_82490_(0.3)).m_82520_(0.0, -0.25, 0.0);
    }

    /** The left hand (the second lance's), out in front of the left shoulder. */
    static Vec3 leftHand(ServerPlayer player) {
        Vec3 look = player.m_20154_();
        return player.m_146892_().m_82549_(look.m_82490_(0.9)).m_82549_(side(look).m_82490_(-0.3)).m_82520_(0.0, -0.3, 0.0);
    }

    /** The middle of a body. */
    static Vec3 middle(LivingEntity body) {
        return body.m_20182_().m_82520_(0.0, body.m_20206_() * 0.5, 0.0);
    }

    /** The solid ground under {@code at} (from {@code up} over it to {@code down} under it), or null. */
    static Vec3 ground(ServerLevel level, Vec3 at, double up, double down) {
        BlockHitResult hit = level.m_45547_(new ClipContext(at.m_82520_(0, up, 0), at.m_82520_(0, -down, 0), ClipContext.Block.COLLIDER,
            ClipContext.Fluid.NONE, null));
        return hit.m_6662_() == HitResult.Type.BLOCK ? hit.m_82450_() : null;
    }

    /** Where the user's look meets a block within {@code range} (or the end of the range). */
    static Vec3 aim(ServerPlayer player, double range) {
        Vec3 eye = player.m_146892_();
        Vec3 end = eye.m_82549_(player.m_20154_().m_82490_(range));
        BlockHitResult hit = Hulls.clip(player.m_9236_(), eye, end, player);
        return hit.m_6662_() == HitResult.Type.BLOCK ? hit.m_82450_() : end;
    }

    /** Burned: damage and set alight for {@code seconds}. */
    static boolean burn(ServerPlayer player, LivingEntity body, float damage, Vec3 thrown, boolean heavy, int seconds) {
        body.m_20254_(seconds);
        if (thrown != null) {
            return PikaMoves.hit(player, body, damage, thrown, heavy);
        }
        body.f_19802_ = 0;
        return body.m_6469_(StyleCombat.of(player), damage);
    }

    /** Fire bursting at {@code at}: the blast (fire, a throw, the Conqueror's lightning out of it), and what is seen. */
    static void burst(ServerPlayer player, Vec3 at, Vec3 way, double radius, float damage, int fire, double knock, int ended) {
        ServerLevel level = (ServerLevel) player.m_9236_();
        UoMoves.explode(player, level, at, way, radius, damage, fire, knock);
        fx(player, BURST, ++seeds, at, way, 0, ended, 0, radius, 0);
    }

    /** Fire left burning on the ground under {@code at} (if there is ground within a few blocks): drawn, and burning whoever stands in it. */
    static void field(ServerPlayer player, Vec3 at, double radius, int life) {
        ServerLevel level = (ServerLevel) player.m_9236_();
        Vec3 g = ground(level, at, 1.0, 5.0);
        if (g == null || !level.m_6425_(net.minecraft.core.BlockPos.m_274561_(g.f_82479_, g.f_82480_ + 0.3, g.f_82481_)).m_76178_()) {
            return; // nothing burns under water
        }
        if (FIELDS.size() >= MOST_FIELDS) {
            FIELDS.remove(0);
        }
        FIELDS.add(new Field(level, player, g, radius, level.m_46467_() + life));
        fx(player, FIELD, ++seeds, g, Vec3.f_82478_, 0, 0, 0, radius, life);
    }

    // ------------------------------------------------------------------------------------------------------ the keys

    static void press(ServerPlayer player, int slot) {
        State s = state(player);
        long now = now(player);
        if (busy(s, now) || player.m_20159_()) {
            return;
        }
        if (slot == MeraKit.FLAMING_FIST.slot()) {
            charge(player, s, now);
        } else if (slot == MeraKit.FIREFLIES.slot()) {
            fireflies(player, s, now);
        } else if (slot == MeraKit.ACE.slot()) {
            ace(player, s, now);
        } else if (slot == MeraKit.FLAMING_LANCES.slot()) {
            lances(player, s, now);
        } else if (slot == MeraKit.THE_SUN.slot()) {
            gather(player, s, now);
        }
    }

    static void release(ServerPlayer player, int slot) {
        State s = state(player);
        if (slot == MeraKit.THE_SUN.slot() && s.sunSince >= 0) {
            throwSun(player, s);
        } else if (slot == MeraKit.FLAMING_FIST.slot() && s.fistSince >= 0) {
            s.fistLet = true; // it goes on the clock, once the arm is alight
        }
    }

    // ------------------------------------------------------------------------------------------------------ Z: Flaming Fist

    /**
     * The arm points ahead and catches fire; the fist goes when Z is let go (never before {@link #FIST_LEAST} ticks), or on its own at its
     * full ({@link #FIST_CHARGE}, the clock).
     */
    static void charge(ServerPlayer player, State s, long now) {
        if (!ready(player, MeraKit.FLAMING_FIST)) {
            return;
        }
        s.fistSince = now;
        s.fistLet = false;
        animate(player, "mera_fist_charge");
        fx(player, ARM_ON, 0, player.m_20182_(), Vec3.f_82478_, 0, 0, 0, 0, FIST_CHARGE);
        sound(player, fist(player), MeraSounds.IGNITE, 1.0F, 0.9F);
    }

    /** How much of the full fist one let go {@code held} ticks into its charge is, from 0 (a tap) to 1. */
    public static double fistPower(double held) {
        return Math.max(0.0, Math.min(1.0, (held - FIST_LEAST) / (FIST_CHARGE - FIST_LEAST)));
    }

    /** {@code full} of a full fist's, {@code tap} of it for a tap. */
    static double of(double power, double tap, double full) {
        return full * (tap + (1.0 - tap) * power);
    }

    /** Its size, and its burst's radius, at {@code power}. */
    public static double fistSize(double power) {
        return of(power, 0.6, FIST_SIZE);
    }

    public static double fistBlast(double power) {
        return of(power, 0.62, FIST_BLAST);
    }

    /**
     * The fist of fire shot where the user looks: a giant fist flying {@link #FIST_SPEED} blocks a tick up to {@link #FIST_RANGE}, clashable
     * (server/ClashFlights) as every flying blow; it bursts into flame on the first body or block it meets, everyone caught burned and
     * thrown, the Conqueror's lightning out of the burst, a little fire left burning where it landed.
     */
    static void shoot(ServerPlayer player, State s) {
        double power = fistPower(now(player) - s.fistSince);
        s.fistSince = -1;
        cool(player, MeraKit.FLAMING_FIST, (int) Math.round(of(power, 0.45, FIST_COOL)));
        s.busyUntil = now(player) + 8;
        animate(player, "mera_fist");
        fx(player, ARM_OFF, 0);
        ServerLevel level = (ServerLevel) player.m_9236_();
        Vec3 look = player.m_20154_();
        Vec3 from = fist(player).m_82549_(look.m_82490_(0.6));
        Vec3 step = look.m_82490_(FIST_SPEED);
        int flight = (int) Math.ceil(FIST_RANGE / FIST_SPEED);
        int seed = ++seeds;
        double size = fistSize(power);
        double blast = fistBlast(power);
        float damage = (float) of(power, 0.55, FIST_DAMAGE);
        float splash = (float) of(power, 0.55, FIST_SPLASH);
        fx(player, FIST, seed, from, step, 0, 0, 0, size, flight);
        sound(player, from, MeraSounds.FIST, (float) (1.0 + 0.6 * power), (float) (1.25 - 0.25 * power));
        ConquerorAura.mixed(player, from, 1.6, 5, -1.0, true);
        ClashFlights.Flight clash = ClashFlights.open(player, com.hexhaki.piece.clash.Attack.flight(false,
            com.hexhaki.piece.clash.Attack.Weight.HEAVY, com.hexhaki.piece.clash.ClashRules.Kind.FIST, com.hexhaki.piece.clash.Attack.Look.FIRE,
            level.m_46467_(), FIST_RANGE, size, look.f_82479_, look.f_82480_, look.f_82481_, 1.0, ClashFlights.fruitMastery(player),
            ClashFlights.strength(player), com.hexhaki.piece.clash.Attack.Haki.NONE, 0, damage, true),
            other -> com.hexhaki.fruit.FruitUtil.foe(player, other), from, step, 0.0);
        LIVE.add(new UoMoves.Live() {
            int age;
            Vec3 at = from;
            double left = 1.0;

            @Override
            public boolean tick(long now) {
                this.age++;
                if (!player.m_6084_()) {
                    ClashFlights.close(clash);
                    return true;
                }
                Vec3 to = this.at.m_82549_(step);
                ClashFlights.Met met = ClashFlights.sweep(clash, this.at, to);
                if (met != null && met.stopped()) {
                    fx(player, BURST, ++seeds, met.at(), look, 0, seed, 0, 2.0, 0);
                    sound(player, met.at(), MeraSounds.BLAST, 1.4F, 1.2F);
                    ConquerorAura.exploded(player, level, met.at(), 2.5);
                    return true;
                }
                if (met != null) {
                    this.left = met.left();
                }
                BlockHitResult wall = Hulls.clip(level, this.at, to, player);
                Vec3 end = wall.m_6662_() == HitResult.Type.BLOCK ? wall.m_82450_() : to;
                Vec3 hull = ShipStrikes.hull(player, this.at, end, size * 0.5);
                if (hull != null) {
                    end = hull;
                }
                LivingEntity first = null;
                double nearest = Double.MAX_VALUE;
                for (LivingEntity body : PikaMoves.crossed(player, this.at, end, size + 0.4)) {
                    double d = body.m_20182_().m_82557_(this.at);
                    if (d < nearest) {
                        nearest = d;
                        first = body;
                    }
                }
                boolean done = first != null || hull != null || wall.m_6662_() == HitResult.Type.BLOCK || this.age >= flight;
                this.at = first != null ? middle(first) : end;
                if (!done) {
                    return false;
                }
                ClashFlights.close(clash);
                if (first != null) {
                    burn(player, first, (float) (damage * this.left), look.m_82490_(1.0 + 0.6 * power).m_82520_(0, 0.5, 0), true, FIST_FIRE);
                    Vec3 flat = new Vec3(look.f_82479_, 0, look.f_82481_);
                    flat = flat.m_82556_() < 1.0E-6 ? new Vec3(0, 0, 1) : flat.m_82541_();
                    PieceNetwork.around(player, new com.hexhaki.piece.network.S2CClash(++frames, this.at.f_82479_, this.at.f_82480_,
                        this.at.f_82481_, (float) flat.f_82479_, (float) flat.f_82481_, 1.8F, 0, 0, player.m_19879_(), first.m_19879_(), 0));
                }
                burst(player, this.at, look, blast, (float) (splash * this.left), FIST_FIRE, 1.0 + 0.6 * power, seed);
                field(player, this.at, blast * 0.55, (int) (50 + 40 * power));
                Impact.quake(level, this.at, 24.0, (float) (0.3 + 0.35 * power), 12);
                sound(player, this.at, MeraSounds.BLAST, (float) (1.5 + 0.7 * power), (float) (1.18 - 0.2 * power));
                return true;
            }

            @Override
            public ServerLevel level() {
                return level;
            }
        });
    }

    // ------------------------------------------------------------------------------------------------------ X: Fireflies

    /**
     * Where a firefly scattered from {@code from} with the first step {@code v} is {@code age} ticks later: slowing by {@link #FLY_DRAG}
     * each tick for {@link #FLY_SCATTER} ticks, then hanging still. The clients draw it from the same formula.
     */
    public static double[] flyAt(double fx, double fy, double fz, double vx, double vy, double vz, double age) {
        double t = Math.max(0.0, Math.min(age, FLY_SCATTER));
        double gone = (1.0 - Math.pow(FLY_DRAG, t)) / (1.0 - FLY_DRAG);
        return new double[] {fx + vx * gone, fy + vy * gone, fz + vz * gone};
    }

    /** A firefly's step a tick {@code age} ticks into its scatter (nothing once it hangs still). */
    public static double flySpeed(double age) {
        return age >= FLY_SCATTER ? 0.0 : Math.pow(FLY_DRAG, Math.max(0.0, age));
    }

    /** How fast a lit firefly flies at its foe {@code age} ticks after it set off. */
    public static double homeSpeed(double age) {
        return Math.min(FLY_HOME_MOST, FLY_HOME_SPEED + 0.05 * age);
    }

    /**
     * The user points ahead and {@link #FLIES} small flames of lime-green fire scatter far and wide; one that touches a body burns it and
     * goes out, the rest hang in the air; {@link #FLY_LIT} ticks later they catch alight orange and each flies at a foe near (shared out
     * among them), bursting on it, and X again lights them at once. One with no foe burns out.
     */
    static void fireflies(ServerPlayer player, State s, long now) {
        if (light(player, now)) {
            return; // they hang there already: X again sets them alight now
        }
        if (!ready(player, MeraKit.FIREFLIES)) {
            return;
        }
        cool(player, MeraKit.FIREFLIES, FLY_COOL);
        s.busyUntil = now + 10;
        animate(player, "mera_fireflies");
        sound(player, fist(player), MeraSounds.SCATTER, 1.2F, 1.0F);
        ServerLevel level = (ServerLevel) player.m_9236_();
        Vec3 look = player.m_20154_();
        Vec3 side = side(look);
        Vec3 up = side.m_82537_(look).m_82541_();
        later(player, 3, () -> {
            Vec3 hand = fist(player);
            ConquerorAura.mixed(player, hand, 1.4, 5, -1.0, true);
            for (int i = 0; i < FLIES; i++) {
                double a = Math.toRadians(FLY_HALF) * (player.m_217043_().m_188500_() * 2.0 - 1.0);
                double b = Math.toRadians(FLY_HALF * 0.45) * (player.m_217043_().m_188500_() * 2.0 - 0.6);
                Vec3 way = look.m_82490_(Math.cos(a) * Math.cos(b)).m_82549_(side.m_82490_(Math.sin(a))).m_82549_(up.m_82490_(Math.sin(b)
                    * Math.cos(a))).m_82541_();
                double speed = FLY_SPEED_MIN + (FLY_SPEED_MAX - FLY_SPEED_MIN) * player.m_217043_().m_188500_();
                Vec3 v = way.m_82490_(speed);
                int seed = ++seeds;
                fx(player, FLY, seed, hand, v, 0, 0, 0, 0, FLY_LIT);
                LIVE.add(new Fly(player, level, seed, hand, v, now(player)));
            }
        });
    }

    /** The user's fireflies that hang unlit all catch alight now, with a sweep of the hand; false when there are none. */
    static boolean light(ServerPlayer player, long now) {
        Fly one = null;
        for (UoMoves.Live live : LIVE) {
            if (live instanceof Fly fly && fly.owner == player && now - fly.born > FLY_SCATTER && now < fly.lit) {
                fly.lit = now;
                one = fly;
            }
        }
        if (one == null) {
            return false;
        }
        animate(player, "mera_fireflies");
        fx(player, LIT, 0);
        state(player).busyUntil = now + 6;
        return true;
    }

    /** Which foe each lit firefly of a user flies at: shared out, the nearest first. */
    static final Map<UUID, Map<Integer, Integer>> CHOSEN = WorldMemory.of(new HashMap<>());

    /** One firefly. */
    static final class Fly implements UoMoves.Live {
        final ServerPlayer owner;
        final ServerLevel level;
        final int seed;
        final Vec3 from;
        final Vec3 v;
        final long born;
        long lit;
        boolean heard;
        Vec3 at;
        LivingEntity target;
        long homeFrom = -1;
        long seekNext;

        Fly(ServerPlayer owner, ServerLevel level, int seed, Vec3 from, Vec3 v, long born) {
            this.owner = owner;
            this.level = level;
            this.seed = seed;
            this.from = from;
            this.v = v;
            this.born = born;
            this.lit = born + FLY_LIT;
            this.at = from;
        }

        @Override
        public ServerLevel level() {
            return this.level;
        }

        @Override
        public boolean tick(long now) {
            long age = now - this.born;
            if (!this.owner.m_6084_() || age > FLY_LIT + FLY_LIFE) {
                return out(false);
            }
            if (age <= FLY_SCATTER) {
                double[] p = flyAt(this.from.f_82479_, this.from.f_82480_, this.from.f_82481_, this.v.f_82479_, this.v.f_82480_, this.v.f_82481_,
                    age);
                Vec3 to = new Vec3(p[0], p[1], p[2]);
                for (LivingEntity body : PikaMoves.crossed(this.owner, this.at, to, 0.5)) {
                    this.at = middle(body);
                    burn(this.owner, body, 3.0F, null, false, 4);
                    return out(true);
                }
                Vec3 hull = ShipStrikes.hull(this.owner, this.at, to, 0.3);
                if (hull != null) {
                    this.at = hull; // scattered onto a hull: it bursts there
                    ShipStrikes.sphere(this.owner, hull, 0.8, 3.0F);
                    return out(true);
                }
                BlockHitResult wall = Hulls.clip(this.level, this.at, to, this.owner);
                if (wall.m_6662_() == HitResult.Type.BLOCK) {
                    // it stops short of the block and hangs there (the clients' formula keeps it on: it is told again when it sets off)
                    return false;
                }
                this.at = to;
                return false;
            }
            if (now < this.lit) {
                // it hangs there, burning whoever walks into it
                if ((now + this.seed) % 4 == 0) {
                    for (LivingEntity body : PikaMoves.foes(this.owner, this.at, 0.8)) {
                        this.at = middle(body);
                        burn(this.owner, body, 3.0F, null, false, 4);
                        return out(true);
                    }
                }
                return false;
            }
            if (!this.heard) {
                this.heard = true;
                lit(this);
            }
            if (this.target == null || !this.target.m_6084_()) {
                if (now < this.seekNext) {
                    return false;
                }
                this.seekNext = now + 10;
                this.target = choose();
                if (this.target == null) {
                    return false;
                }
                this.homeFrom = now;
                PieceNetwork.around(this.owner, new S2CUoFx(HOME, this.seed, this.owner.m_19879_(), this.at.f_82479_, this.at.f_82480_,
                    this.at.f_82481_, 0, 0, 0, 0, 0, 0, 0, this.target.m_19879_()));
            }
            Vec3 aim = middle(this.target).m_82546_(this.at);
            double d = aim.m_82553_();
            double speed = homeSpeed(now - this.homeFrom);
            if (d <= Math.max(0.8, speed)) {
                this.at = middle(this.target);
                burn(this.owner, this.target, 5.0F, aim.m_82541_().m_82490_(0.4).m_82520_(0, 0.2, 0), false, 5);
                return out(true);
            }
            Vec3 to = this.at.m_82549_(aim.m_82490_(speed / d));
            BlockHitResult wall = Hulls.clip(this.level, this.at, to, this.owner);
            if (wall.m_6662_() == HitResult.Type.BLOCK) {
                this.at = wall.m_82450_();
                ShipStrikes.sphere(this.owner, this.at, 0.8, 5.0F); // a hull in its way
                return out(false);
            }
            this.at = to;
            return false;
        }

        /** The first of its owner's to catch alight is heard, once for all of them. */
        static void lit(Fly first) {
            for (UoMoves.Live live : LIVE) {
                if (live instanceof Fly fly && fly.owner == first.owner && fly.lit == first.lit) {
                    fly.heard = true;
                }
            }
            sound(first.owner, first.at, MeraSounds.LIT, 1.1F, 1.0F);
        }

        /** The nearest foe of the owner's not yet taken by as many of its fireflies as the others. */
        LivingEntity choose() {
            List<LivingEntity> near = PikaMoves.foes(this.owner, this.at, FLY_SEEK);
            if (near.isEmpty()) {
                return null;
            }
            Map<Integer, Integer> taken = CHOSEN.computeIfAbsent(this.owner.m_20148_(), k -> new HashMap<>());
            LivingEntity best = null;
            double score = Double.MAX_VALUE;
            for (LivingEntity body : near) {
                double v = taken.getOrDefault(body.m_19879_(), 0) * 1000.0 + body.m_20182_().m_82554_(this.at);
                if (v < score) {
                    score = v;
                    best = body;
                }
            }
            taken.merge(best.m_19879_(), 1, Integer::sum);
            return best;
        }

        boolean out(boolean struck) {
            PieceNetwork.around(this.owner, new S2CUoFx(POP, this.seed, this.owner.m_19879_(), this.at.f_82479_, this.at.f_82480_,
                this.at.f_82481_, 0, 0, 0, struck ? 1 : 0, 0, 0, 0, 0));
            if (struck) {
                sound(this.owner, this.at, MeraSounds.SCORCH, 0.6F, 1.3F);
            }
            return true;
        }
    }

    // ------------------------------------------------------------------------------------------------------ C: Ace

    /**
     * The user goes up in flame and comes back where they look, up to {@link #ACE_RANGE} blocks (just short of the block the look meets,
     * on the ground under it when there is ground near, wherever the body has room); the place left bursts into a small blast of fire.
     */
    static void ace(ServerPlayer player, State s, long now) {
        if (!ready(player, MeraKit.ACE)) {
            return;
        }
        ServerLevel level = (ServerLevel) player.m_9236_();
        Vec3 look = player.m_20154_();
        Vec3 from = player.m_20182_();
        Vec3 hit = aim(player, ACE_RANGE);
        Vec3 point = hit.m_82546_(look.m_82490_(0.7));
        Vec3 g = ground(level, point, 0.5, 3.0);
        Vec3 feet = g != null ? g : point.m_82520_(0.0, -0.9, 0.0);
        Vec3 to = room(player, feet, look);
        if (to == null || to.m_82554_(from) < 2.0) {
            return;
        }
        cool(player, MeraKit.ACE, ACE_COOL);
        s.busyUntil = now + 4;
        animate(player, "mera_ace");
        fx(player, VANISH, ++seeds, from, to, 0, 0, 0, 0, 0);
        player.m_6021_(to.f_82479_, to.f_82480_, to.f_82481_);
        player.f_19789_ = 0.0F;
        sound(player, to, MeraSounds.VANISH, 1.2F, 1.0F);
        Vec3 left = from.m_82520_(0.0, 1.0, 0.0);
        burst(player, left, look, ACE_BLAST, 6.0F, 4, 0.8, 0);
        sound(player, left, MeraSounds.BLAST, 1.0F, 1.3F);
        ConquerorAura.mixed(player, to.m_82520_(0.0, 1.0, 0.0), 1.6, 5, -1.0);
    }

    /** A place for the body's feet near {@code feet} (up a little, or back along the look), or null. */
    static Vec3 room(ServerPlayer player, Vec3 feet, Vec3 look) {
        Vec3 here = player.m_20182_();
        Vec3 back = new Vec3(look.f_82479_, 0.0, look.f_82481_);
        back = back.m_82556_() < 1.0E-6 ? Vec3.f_82478_ : back.m_82541_();
        for (int b = 0; b <= 6; b++) {
            for (double up : new double[] {0.0, 0.5, 1.0, 1.5}) {
                Vec3 p = feet.m_82546_(back.m_82490_(b)).m_82520_(0.0, up, 0.0);
                if (player.m_9236_().m_45756_(player, player.m_20191_().m_82383_(p.m_82546_(here)))) {
                    return p;
                }
            }
        }
        return null;
    }

    // ------------------------------------------------------------------------------------------------------ V: Flaming Lances

    /**
     * Both arms swipe forward and hurl two lances of fire where the user looks; each goes through up to {@link #LANCE_PIERCE} bodies and
     * stays in every one it pierces: {@link #LANCE_STAY} ticks later, unless that body has been in water, they burst, burning it; V again
     * sets them off at once.
     */
    static void lances(ServerPlayer player, State s, long now) {
        if (blow(player, now)) {
            animate(player, "mera_lances");
            s.busyUntil = now + 8;
            return; // there are lances in bodies: V again sets them off now
        }
        if (!ready(player, MeraKit.FLAMING_LANCES)) {
            return;
        }
        cool(player, MeraKit.FLAMING_LANCES, LANCE_COOL);
        s.busyUntil = now + 12;
        animate(player, "mera_lances");
        later(player, 3, () -> lance(player, false));
        later(player, 5, () -> lance(player, true));
    }

    /** Every lance of the user's that has been in a body for a moment bursts now; false when there are none. */
    static boolean blow(ServerPlayer player, long now) {
        boolean any = false;
        for (int i = 0; i < LODGED.size(); i++) {
            Stuck stuck = LODGED.get(i);
            if (stuck.owner() == player && stuck.body().m_6084_() && stuck.until() - now < LANCE_STAY - 5) {
                LODGED.set(i, new Stuck(player, stuck.body(), stuck.seed(), now));
                any = true;
            }
        }
        return any;
    }

    static void lance(ServerPlayer player, boolean left) {
        ServerLevel level = (ServerLevel) player.m_9236_();
        Vec3 from = left ? leftHand(player) : fist(player);
        Vec3 target = aim(player, LANCE_RANGE);
        Vec3 way = target.m_82546_(from);
        way = way.m_82556_() < 1.0E-6 ? player.m_20154_() : way.m_82541_();
        Vec3 step = way.m_82490_(LANCE_SPEED);
        int flight = (int) Math.ceil(LANCE_RANGE / LANCE_SPEED);
        int seed = ++seeds;
        fx(player, LANCE, seed, from, step, 0, 0, 0, 0, flight);
        sound(player, from, MeraSounds.LANCE, 1.0F, left ? 1.08F : 1.0F);
        ConquerorAura.mixed(player, from, 1.2, 4, -1.0, true);
        Vec3 look = way;
        LIVE.add(new UoMoves.Live() {
            int age;
            Vec3 at = from;
            final Set<LivingEntity> pierced = new HashSet<>();

            @Override
            public boolean tick(long now) {
                this.age++;
                if (!player.m_6084_()) {
                    return true;
                }
                Vec3 to = this.at.m_82549_(step);
                BlockHitResult wall = Hulls.clip(level, this.at, to, player);
                Vec3 end = wall.m_6662_() == HitResult.Type.BLOCK ? wall.m_82450_() : to;
                for (LivingEntity body : PikaMoves.crossed(player, this.at, end, 0.45)) {
                    if (this.pierced.size() >= LANCE_PIERCE || !this.pierced.add(body)) {
                        continue;
                    }
                    impale(player, body, seed, look);
                }
                this.at = end;
                ShipStrikes.sphere(player, end, 0.9, LANCE_DAMAGE); // the lance driven into a hull
                if (wall.m_6662_() == HitResult.Type.BLOCK || this.age >= flight || this.pierced.size() >= LANCE_PIERCE) {
                    fx(player, BURST, ++seeds, this.at, look, 0, seed, 0, 0.8, 0);
                    return true;
                }
                return false;
            }

            @Override
            public ServerLevel level() {
                return level;
            }
        });
    }

    /** A lance driven into {@code body}: the hit, and the lance left in it (its tip a little out of the far side). */
    static void impale(ServerPlayer player, LivingEntity body, int seed, Vec3 way) {
        burn(player, body, LANCE_DAMAGE, way.m_82490_(0.25), false, 3);
        long until = now(player) + LANCE_STAY;
        LODGED.add(new Stuck(player, body, seed + 7919 * LODGED.size(), until));
        Vec3 tip = middle(body).m_82549_(way.m_82490_(body.m_20205_() * 0.5 + 0.3)).m_82546_(body.m_20182_());
        PieceNetwork.around(player, new S2CUoFx(STUCK, seed, player.m_19879_(), tip.f_82479_, tip.f_82480_, tip.f_82481_, (float) way.f_82479_,
            (float) way.f_82480_, (float) way.f_82481_, LANCE_STAY, 0, body.m_146908_(), 0, body.m_19879_()));
        sound(player, middle(body), MeraSounds.IMPALE, 1.0F, 1.0F);
    }

    // ------------------------------------------------------------------------------------------------------ B: The Sun

    /** One arm raised: a ball of fire gathers {@link #SUN_HIGH} blocks above the hand, growing while B is held. */
    static void gather(ServerPlayer player, State s, long now) {
        if (!ready(player, MeraKit.THE_SUN)) {
            return;
        }
        s.sunSince = now;
        animate(player, "mera_sun");
        fx(player, SUN_ON, 0, player.m_20182_(), Vec3.f_82478_, 0, 0, 0, 0, SUN_FULL);
        sound(player, player.m_146892_(), MeraSounds.IGNITE, 1.4F, 0.6F);
    }

    /** The Sun's radius {@code held} ticks into its gathering. */
    public static double sunRadius(double held) {
        double c = Math.min(1.0, Math.max(0.0, held / SUN_FULL));
        return SUN_SMALL + (SUN_BIG - SUN_SMALL) * c * (2.0 - c);
    }

    /** The middle of the Sun over the raised right hand: the hand up by the head, the ball {@link #SUN_HIGH} above it. */
    public static Vec3 sunAt(Vec3 feet, double yawDegrees, double radius) {
        double[] p = sunPoint(feet.f_82479_, feet.f_82480_, feet.f_82481_, yawDegrees);
        return new Vec3(p[0], p[1], p[2]);
    }

    /** {@link #sunAt} as numbers: the right hand raised beside the head (its right is (-cos yaw, -sin yaw)), the Sun's middle over it. */
    public static double[] sunPoint(double x, double y, double z, double yawDegrees) {
        double yaw = Math.toRadians(yawDegrees);
        return new double[] {x - Math.cos(yaw) * 0.38, y + 2.35 + SUN_HIGH, z - Math.sin(yaw) * 0.38};
    }

    /**
     * B let go (or held to the most): the Sun thrown where the user looks, {@link #SUN_SPEED} blocks a tick; it bursts on the first block
     * or body it touches: a gigantic explosion of fire (5 to 16 blocks with the charge), a self-repairing crater, the ground left burning,
     * the Conqueror's lightning out of it. The cooldown grows with the charge: 20 to 60 seconds.
     */
    static void throwSun(ServerPlayer player, State s) {
        long now = now(player);
        long held = now - s.sunSince;
        s.sunSince = -1;
        fx(player, SUN_OFF, 0);
        double c = Math.min(1.0, held / (double) SUN_FULL);
        double radius = sunRadius(held);
        cool(player, MeraKit.THE_SUN, 400 + (int) (800 * c));
        s.busyUntil = now + 10;
        animate(player, "mera_sun_throw");
        ServerLevel level = (ServerLevel) player.m_9236_();
        Vec3 from = sunAt(player.m_20182_(), player.m_146908_(), radius);
        Vec3 target = aim(player, SUN_RANGE + SUN_HIGH);
        Vec3 way = target.m_82546_(from);
        way = way.m_82556_() < 1.0E-6 ? player.m_20154_() : way.m_82541_();
        Vec3 step = way.m_82490_(SUN_SPEED);
        int flight = (int) Math.ceil(SUN_RANGE / SUN_SPEED);
        int seed = ++seeds;
        fx(player, SUN, seed, from, step, 0, 0, 0, radius, flight);
        sound(player, from, MeraSounds.FIST, 2.4F, 0.72F);
        double blast = 5.0 + 11.0 * c;
        float damage = (float) (14.0 + 22.0 * c);
        Vec3 look = way;
        LIVE.add(new UoMoves.Live() {
            int age;
            Vec3 at = from;

            @Override
            public boolean tick(long now) {
                this.age++;
                if (!player.m_6084_()) {
                    return true;
                }
                Vec3 to = this.at.m_82549_(step);
                // its body touching: the line its front sweeps, and anyone inside it
                Vec3 front = to.m_82549_(look.m_82490_(radius * 0.8));
                BlockHitResult wall = Hulls.clip(level, this.at, front, player);
                Vec3 under = ground(level, to, 0.0, radius * 0.85);
                boolean body = !PikaMoves.foes(player, to, radius * 0.9).isEmpty();
                boolean done = wall.m_6662_() == HitResult.Type.BLOCK || under != null || body || this.age >= flight;
                this.at = wall.m_6662_() == HitResult.Type.BLOCK ? wall.m_82450_().m_82546_(look.m_82490_(radius * 0.4)) : to;
                if (!done) {
                    return false;
                }
                Vec3 at = this.at;
                UoMoves.explode(player, level, at, look, blast, damage, 10, 1.5 + 2.5 * c);
                fx(player, NOVA, ++seeds, at, look, 0, seed, 0, blast, 0);
                Vec3 g = ground(level, at, 2.0, radius + 6.0);
                if (g != null) {
                    Craters.open(level, player, g, 2.0 + 4.0 * c);
                    field(player, g.m_82520_(0.0, 0.5, 0.0), blast * 0.7, 160 + (int) (80 * c));
                }
                Impact.quake(level, at, 40.0 + 40.0 * c, 0.7F + 0.6F * (float) c, 20);
                sound(player, at, MeraSounds.NOVA, 3.0F, 1.15F - 0.2F * (float) c);
                return true;
            }

            @Override
            public ServerLevel level() {
                return level;
            }
        });
    }

    // ------------------------------------------------------------------------------------------------------ the Logia body

    /** Fire cannot hurt the body of fire (burning, fire blocks, fireballs); lava still can. */
    static boolean fireproof(DamageSource source) {
        return source.m_269533_(net.minecraft.tags.DamageTypeTags.f_268745_)
            && !source.m_276093_(net.minecraft.world.damagesource.DamageTypes.f_268546_);
    }

    /**
     * A blow passed through the body of fire (the original's Logia dodge: no Haki on it): a hole of fire opens where it struck, facing the
     * blow, and closes again; an attacker within reach who struck bare-handed is burned.
     */
    static void dodged(ServerPlayer player, DamageSource source) {
        State s = state(player);
        long now = now(player);
        net.minecraft.world.entity.Entity direct = source.m_7640_();
        Vec3 mid = middle(player);
        Vec3 toward = direct != null ? direct.m_20182_().m_82520_(0.0, direct.m_20206_() * 0.5, 0.0).m_82546_(mid) : player.m_20154_();
        toward = new Vec3(toward.f_82479_, toward.f_82480_ * 0.3, toward.f_82481_);
        toward = toward.m_82556_() < 1.0E-6 ? player.m_20154_() : toward.m_82541_();
        if (now >= s.holeNext) {
            s.holeNext = now + HOLE_EVERY;
            Vec3 at = mid.m_82549_(toward.m_82490_(player.m_20205_() * 0.5 + 0.02)).m_82520_(0.0, 0.1, 0.0);
            PieceNetwork.around(player, new S2CUoFx(HOLE, player.m_19879_(), player.m_19879_(), at.f_82479_, at.f_82480_, at.f_82481_,
                (float) toward.f_82479_, (float) toward.f_82480_, (float) toward.f_82481_, 0, 0, 0, 0.32F, 0));
        }
        if (!(source.m_7639_() instanceof LivingEntity attacker) || direct != attacker || !attacker.m_21205_().m_41619_()
            || attacker.m_20182_().m_82554_(player.m_20182_()) > 5.0) {
            return; // only a bare fist (or claw, or jaw) touches the fire
        }
        burn(player, attacker, 3.0F, null, false, 4);
        sound(player, mid, MeraSounds.SCORCH, 0.9F, 1.1F);
    }

    // ------------------------------------------------------------------------------------------------------ the clock

    static void tick(ServerPlayer player) {
        net.minecraft.world.entity.Entity entity = player;
        if (entity.m_6060_()) {
            LivingEntity body = player;
            body.m_20095_(); // the body is fire: no flame holds on it
        }
        State s = STATES.get(player.m_20148_());
        if (s == null) {
            return;
        }
        long now = now(player);
        if (s.fistSince >= 0 && now - s.fistSince >= (s.fistLet ? FIST_LEAST : FIST_CHARGE)) {
            shoot(player, s);
        }
        if (s.sunSince >= 0) {
            long held = now - s.sunSince;
            if (held > 0 && held % 25 == 0) {
                // the Conqueror's lightning crackling round the gathering Sun, with Haki
                ConquerorAura.mixed(player, sunAt(player.m_20182_(), player.m_146908_(), sunRadius(held)), sunRadius(held) * 1.2, 5, -1.0);
            }
            if (held >= SUN_HOLD_MOST) {
                throwSun(player, s);
            }
        }
    }

    static void forget(ServerPlayer player) {
        State s = STATES.remove(player.m_20148_());
        CHOSEN.remove(player.m_20148_());
        if (s == null) {
            return;
        }
        if (s.fistSince >= 0) {
            fx(player, ARM_OFF, 0);
        }
        if (s.sunSince >= 0) {
            fx(player, SUN_OFF, 0);
        }
    }

    static void clear() {
        STATES.clear();
        LIVE.clear();
        FIELDS.clear();
        LODGED.clear();
        CHOSEN.clear();
    }

    /** The world's tick: every move's lives, the lances in bodies, and the burning ground burning whoever stands in it. */
    @SubscribeEvent
    public static void meraTick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.level instanceof ServerLevel level) || LIVE.isEmpty() && FIELDS.isEmpty()
            && LODGED.isEmpty()) {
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
                com.hexhaki.piece.Guard.failed(failure, "MeraMoves.meraTick");
                done = true;
            }
            if (done) {
                LIVE.remove(live);
            }
        }
        if (!LODGED.isEmpty()) {
            lancesIn(level, now);
        }
        if (now % FIELD_EVERY == 0 && !FIELDS.isEmpty()) {
            for (Field f : new ArrayList<>(FIELDS)) {
                if (f.level() != level) {
                    continue;
                }
                if (now >= f.until() || !f.owner().m_6084_()) {
                    FIELDS.remove(f);
                    continue;
                }
                ShipStrikes.sphere(f.owner(), f.at(), f.radius(), 2.0F); // the fire on a hull's planks
                for (LivingEntity body : PikaMoves.foes(f.owner(), f.at(), f.radius())) {
                    if (Math.abs(body.m_20186_() - f.at().f_82480_) < 2.0) {
                        burn(f.owner(), body, 2.0F, null, false, 4);
                    }
                }
            }
        }
        if (LIVE.isEmpty()) {
            CHOSEN.clear();
        }
    }

    /**
     * The lances in bodies: a body in water puts all of its lances out (steam, no burst); otherwise, when the first of a body's lances
     * is due, it bursts and sets off every other lance in the same body with it (each adding to the blast's damage, at most two counted).
     */
    static void lancesIn(ServerLevel level, long now) {
        Map<LivingEntity, Stuck> wet = new HashMap<>();
        Map<LivingEntity, Stuck> due = new HashMap<>();
        Map<LivingEntity, Stuck> gone = new HashMap<>();
        for (Stuck stuck : LODGED) {
            LivingEntity body = stuck.body();
            if (body.m_9236_() != level) {
                continue;
            }
            if (!body.m_6084_() || !stuck.owner().m_6084_()) {
                gone.putIfAbsent(body, stuck);
            } else if (body.m_20069_()) {
                wet.putIfAbsent(body, stuck);
            } else if (now >= stuck.until()) {
                due.putIfAbsent(body, stuck);
            }
        }
        for (Map.Entry<LivingEntity, Stuck> e : gone.entrySet()) {
            unstick(e.getKey(), e.getValue().owner(), 0);
        }
        for (Map.Entry<LivingEntity, Stuck> e : wet.entrySet()) {
            if (gone.containsKey(e.getKey())) {
                continue;
            }
            unstick(e.getKey(), e.getValue().owner(), 1);
            sound(e.getValue().owner(), middle(e.getKey()), MeraSounds.HISS, 1.0F, 1.0F);
        }
        for (Map.Entry<LivingEntity, Stuck> e : due.entrySet()) {
            LivingEntity body = e.getKey();
            if (gone.containsKey(body) || wet.containsKey(body)) {
                continue;
            }
            ServerPlayer owner = e.getValue().owner();
            int count = unstick(body, owner, 0);
            Vec3 at = middle(body);
            burn(owner, body, LANCE_BURST * (1.0F + 0.5F * Math.min(2, count - 1)), new Vec3(0.0, 0.4, 0.0), true, 6);
            burst(owner, at, new Vec3(0, 1, 0), 2.5, 5.0F, 4, 0.6, 0);
            sound(owner, at, MeraSounds.BLAST, 1.5F, 1.15F);
        }
    }

    /** Every lance in {@code body} taken out (the clients told: {@code wet} 1 steam, 0 a burst or nothing); how many there were. */
    static int unstick(LivingEntity body, ServerPlayer owner, int wet) {
        int count = 0;
        for (Stuck stuck : new ArrayList<>(LODGED)) {
            if (stuck.body() == body) {
                LODGED.remove(stuck);
                count++;
            }
        }
        PieceNetwork.around(owner, new S2CUoFx(UNSTUCK, 0, owner.m_19879_(), body.m_20185_(), body.m_20186_(), body.m_20189_(), 0, 0, 0, wet,
            0, 0, 0, body.m_19879_()));
        return count;
    }
}
