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
import com.hexhaki.piece.Loaded;
import com.hexhaki.piece.fleet.Hulls;
import com.hexhaki.piece.hie.GlacierArt;
import com.hexhaki.piece.hie.HieArt;
import com.hexhaki.piece.hie.HieSounds;
import com.hexhaki.piece.network.PieceNetwork;
import com.hexhaki.piece.network.S2CClash;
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
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * The Hie Hie no Mi's moves (server/HieKit), after Kuzan's. Every hit and freeze is
 * worked out here on the server's ticks, in step with its animation (tools/hie_anims.py keeps the same beats); what everyone sees is one
 * small {@link S2CUoFx} (kinds {@link #FREEZE} to {@link #CHILL}, 120 to 159) and every client builds the ice from it (client/hie/HieFx,
 * hie/HieArt, hie/GlacierArt). The ground under Ice Age and the road turns to real ice for a while (server/Scars puts it back); the bodies frozen solid
 * (server/HieFreeze) and the Ice Ball are drawn crystal.
 */
@Mod.EventBusSubscriber(modid = "hexhaki")
public final class HieMoves {
    // ---- what the client draws (S2CUoFx kinds 120 to 139 are the Ice fruit's)
    /** A body frozen solid (id: the body; user: whose ice): x, y, z its feet, bx its height, by 1 inside an Ice Ball, size its half width, ticks held. */
    public static final int FREEZE = 120;
    /** A frozen body let go (id: the body): x, y, z its middle, by 1 shattered, bz 1 it was inside a ball, size the shatter's. */
    public static final int THAW = 121;
    /** A spear of ice flying: x, y, z from (its middle), a its step a tick, bz the slot it left + 1 (0 none), ticks its flight, id its seed. */
    public static final int SPEAR = 122;
    /** Partisan's spear number id formed in the air round the user. */
    public static final int FORM = 123;
    /** Every spear still round the user gone (let go of, or cut short). */
    public static final int FORM_OFF = 124;
    /**
     * Ice bursting out of what was struck: x, y, z, a the way it is driven (none: straight up), size how long its spires are, bx how wide they
     * splay (0 a lance, 1 all round), by the seed of what burst here (the clients stop drawing it), id its seed.
     */
    public static final int BURST = 125;
    /** The Ice Ball's orb gathering between the user's hands for ticks. */
    public static final int GATHER = 126;
    /** The Ice Ball's orb flying: x, y, z from, a its step a tick, size its radius, ticks its flight, id its seed. */
    public static final int ORB = 127;
    /** The Ice Ball's prison: x, y, z its middle, size its radius, ticks its life, by the orb's seed, id its seed. */
    public static final int BALL = 128;
    /** Pheasant Beak: x, y, z its start, a its step a tick, size its scale, ticks its life, id its seed. */
    public static final int PHEASANT = 129;
    /** Ice Age: x, y, z where it started on the ground, a its way (level), size its reach, bx its half width (radians), ticks its life, id. */
    public static final int SHEET = 130;
    /** The Ice Road's skate: id 1 begun (x, y, z the feet, a the way, ticks the most it lasts), 0 over. */
    public static final int ROAD = 131;
    /** The user sliding (its own client carries it): x, y, z where the feet arrive, a where they left, id whom it follows, ticks, bx the hold. */
    public static final int SLIDE = 132;
    /** The user's fist coated in ice, and the ice gone. */
    public static final int COAT_ON = 133;
    public static final int COAT_OFF = 134;
    /** The Ice Glove's gauntlet on the user's right fist for ticks, and gone. */
    public static final int GLOVE_ON = 135;
    public static final int GLOVE_OFF = 136;
    /** The Ice Glove's blow: x, y, z the fist, a the look, size the cone's reach, ticks its life, id its seed. */
    public static final int GLOVE_HIT = 137;
    /** The Logia dodge: the user's body of ice shattering and coming back: x, y, z its middle, size its height. */
    public static final int SCATTER = 138;
    /** Ice shattering where no body is (the Ice Ball's end): x, y, z, size. */
    public static final int SHATTER = 139;
    /**
     * The frost on a body (id: the body, user: whose cold): x, y, z its feet, bx 1 from the arm (an attacker's own blow), by its
     * height, size how far the frost has spread (0 to 1), ticks how long it stays without another hit. Kinds 140 to 159 are the Ice
     * fruit's too.
     */
    public static final int CHILL = 140;

    // ---- numbers
    /** The N key's ability number (client/FruitKeyN.ABILITY, as GuraUltimate.SLOT: out of the original's quick slots 0 to 8). */
    static final int N_SLOT = 40;
    /** Partisan: a tap shorter than this (ticks); the first spear formed this many ticks in, then one every so many, at most so many. */
    static final int TAP = 6;
    public static final int FORM_FIRST = 4;
    public static final int FORM_EVERY = 3;
    public static final int SPEARS_MOST = 8;
    static final int PARTISAN_HOLD_MOST = 140;
    static final double SPEAR_SPEED = 3.2;
    static final double SPEAR_RANGE = 48.0;
    /** Ice Time: reach, the lunge's speed (blocks a tick), how long they stay frozen. */
    static final double TIME_RANGE = 12.0;
    static final double TIME_SPEED = 2.4;
    /** Ice Time holds 3.5 s, then it shatters. */
    static final int TIME_HOLD = 70;
    /** Ice Ball: the gathering (ticks), the orb's speed and reach, the prison's radius and how long it holds. */
    public static final int GATHER_TICKS = 7;
    static final double ORB_SPEED = 2.2;
    static final double ORB_RANGE = 36.0;
    public static final double ORB_RADIUS = 0.5;
    public static final double BALL_RADIUS = 2.6;
    public static final int BALL_HOLD = 80;
    /** Pheasant Beak: its speed (blocks a tick), size and life (ticks). */
    public static final double PHEASANT_SPEED = 2.2;
    public static final double PHEASANT_SCALE = 2.4;
    public static final int PHEASANT_LIFE = 30;
    /** Ice Age: its reach, half its width (radians), how long the ice lies there, how long it holds those it freezes. */
    public static final double AGE_REACH = 26.0;
    public static final double AGE_HALF = Math.toRadians(50.0);
    public static final int AGE_LIFE = 240;
    static final int AGE_HOLD = 80;
    /** Ice Road held: the most it lasts (ticks), its speed (blocks a tick), how near ahead a foe meets the fist. */
    public static final int SKATE_MOST = 70;
    public static final double SKATE_SPEED = 1.35;
    /** The skate gathers its speed over so many ticks. */
    public static final int SKATE_EASE = 8;
    static final double SKATE_MEET = 2.4;
    /**
     * How long the real ice (Ice Age's ground, the Ice Road's) stays before every block is put back as it was (ticks): 8 s, a field
     * that lasts long enough to fight on and never too long (it was 20 s, found too long).
     */
    public static final int GROUND_BACK = 160;
    /**
     * While Ice Age's
     * ground lies there, every so many ticks everyone in its cone who is not frozen (and did not just thaw) freezes for so long.
     */
    static final int AGE_FIELD_EVERY = 4;
    static final int AGE_FIELD_HOLD = 60;
    /** Whoever stands within this of a frozen body smashed, or of the Ice Ball breaking, is struck by its shards, and for how much. */
    static final double SHARDS = 3.0;
    static final float SHARD_DAMAGE = 3.0F;
    /**
     * The Ice Glove: when the blow lands after the key (ticks), how far the fist reaches the one it strikes, the cone of freezing shock
     * out of it (its reach, degrees each side), the blows, how long the one struck stays frozen, its cooldown.
     */
    public static final int GLOVE_AT = 6;
    public static final double GLOVE_REACH = 4.6;
    public static final double GLOVE_BLAST = 9.0;
    static final double GLOVE_HALF = Math.toRadians(32.0);
    static final float GLOVE_DAMAGE = 14.0F;
    static final float GLOVE_SPLASH = 7.0F;
    static final int GLOVE_HOLD = 60;
    static final int GLOVE_COOL = 120;

    /** Each player's state of the kit. */
    static final class State {
        long busyUntil;
        long chargeSince = -1;
        int formed;
        long moveUntil;
        long scatterNext;
        /** The Ice Road's skate: since when (-1: not skating). */
        long skateFrom = -1;
    }

    private static final Map<UUID, State> STATES = WorldMemory.of(new HashMap<>());
    private static final List<UoMoves.Live> LIVE = WorldMemory.of(new ArrayList<>());
    private static int seeds;
    private static int frames = (1 << 30) + (1 << 29) + (1 << 27);

    private HieMoves() {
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

    /** A blow on purpose on {@code body}: a body {@code player} froze is smashed; any other is frosted {@code hits}. */
    static void cold(ServerPlayer player, LivingEntity body, int hits) {
        if (!HieFreeze.smash(player, body)) {
            HieFreeze.frost(player, body, hits, false);
        }
    }

    static boolean busy(State s, long now) {
        return s.chargeSince >= 0 || now < s.busyUntil || now < s.moveUntil;
    }

    static Vec3 flat(ServerPlayer player) {
        return MaguMoves.flat(player);
    }

    static Vec3 fist(ServerPlayer player) {
        return MaguMoves.fist(player, false);
    }

    static boolean hurt(ServerPlayer player, LivingEntity body, float damage) {
        return MaguMoves.hurt(player, body, damage);
    }

    /** Where the aim is: the middle of the foe under the crosshair, or where the look meets a block, within {@code range}. */
    static Vec3 aim(ServerPlayer player, double range) {
        LivingEntity target = PikaMoves.aimed(player, range, 0.05);
        return target != null ? StyleCombat.middle(target) : PikaMoves.point(player, range);
    }

    /** Where Partisan's {@code k}th spear hangs round {@code player} (hie/HieArt.slot, turned with the player's look). */
    static Vec3 slot(ServerPlayer player, int k) {
        double[] s = HieArt.slot(k);
        Vec3 f = flat(player);
        Vec3 right = new Vec3(-f.f_82481_, 0, f.f_82479_);
        return player.m_20182_().m_82549_(right.m_82490_(s[0])).m_82520_(0, s[1], 0).m_82549_(f.m_82490_(-s[2]));
    }

    /**
     * Ice bursting out of {@code at} along {@code way} (zero: straight up), its spires {@code size} long, {@code splay} how wide (0 to 1);
     * {@code ended} the seed of what burst there (0 none). Seen by everyone near.
     */
    static void burst(ServerPlayer player, Vec3 at, Vec3 way, double size, double splay, int ended) {
        fx(player, BURST, ++seeds, at, way, splay, ended, 0, size, 0);
    }

    /** The way a face of a block looks (out of it). */
    static Vec3 face(BlockHitResult hit) {
        net.minecraft.core.Direction face = hit.m_82434_();
        return new Vec3(face.m_122429_(), face.m_122430_(), face.m_122431_());
    }

    /** Shards of breaking ice flying off {@code from}: whoever else stands within {@code reach} is struck and frosted once. */
    static void shards(ServerPlayer player, Vec3 from, double reach, Entity but) {
        for (LivingEntity body : PikaMoves.foes(player, from, reach)) {
            if (body != but && !HieFreeze.frozen(body)) {
                hurt(player, body, SHARD_DAMAGE);
                HieFreeze.frost(player, body, 1, false);
            }
        }
    }

    // ------------------------------------------------------------------------------------------------------ the keys

    static void press(ServerPlayer player, int slot) {
        State s = state(player);
        long now = now(player);
        if (busy(s, now) || player.m_20159_()) {
            return;
        }
        if (slot == N_SLOT) {
            glove(player, s, now);
            return;
        }
        if (slot == HieKit.ICE_TIME.slot()) {
            iceTime(player, s, now);
        } else if (slot == HieKit.ICE_BALL.slot()) {
            iceBall(player, s, now);
        } else if (slot == HieKit.PHEASANT.slot()) {
            pheasant(player, s, now);
        } else if (slot == HieKit.ICE_AGE.slot()) {
            iceAge(player, s, now);
        } else if (slot == HieKit.ICE_ROAD.slot()) {
            iceRoad(player, s, now);
        }
    }

    static void release(ServerPlayer player, int slot) {
        State s = STATES.get(player.m_20148_());
        if (s != null && slot == HieKit.ICE_ROAD.slot() && s.skateFrom >= 0) {
            skateEnd(player, s); // B let go: the skate ends in the punch
        }
    }

    /** A move began (ready: off its cooldown, with the energy for it). */
    static boolean begin(ServerPlayer player, State s, FruitMove move) {
        return ready(player, move);
    }

    // ------------------------------------------------------------------------------------------------------ RMB: Ice Block: Partisan

    static void use(ServerPlayer player) {
        State s = state(player);
        long now = now(player);
        if (busy(s, now) || !begin(player, s, HieKit.PARTISAN)) {
            return;
        }
        s.chargeSince = now;
        s.formed = 0;
        animate(player, "hie_partisan_raise");
    }

    /** While the use button is held: one more spear of ice in the air round the user every {@link #FORM_EVERY} ticks. */
    static void partisanTick(ServerPlayer player, State s, long now) {
        long held = now - s.chargeSince;
        if (held > PARTISAN_HOLD_MOST) {
            useUp(player);
            return;
        }
        if (s.formed < SPEARS_MOST && held >= FORM_FIRST && (held - FORM_FIRST) % FORM_EVERY == 0) {
            fx(player, FORM, s.formed);
            sound(player, slot(player, s.formed), HieSounds.FORM, 0.55F, 1.25F + 0.04F * s.formed);
            s.formed++;
        }
    }

    static void useUp(ServerPlayer player) {
        State s = state(player);
        if (s.chargeSince < 0) {
            return;
        }
        long held = now(player) - s.chargeSince;
        int formed = s.formed;
        s.chargeSince = -1;
        s.formed = 0;
        if (held < TAP || formed == 0) {
            // a tap (or nothing formed yet): one spear thrown out of the hand
            fx(player, FORM_OFF, 0);
            cool(player, HieKit.PARTISAN, 11);
            s.busyUntil = now(player) + 5;
            animate(player, "hie_partisan_throw");
            later(player, 2, () -> {
                Vec3 from = fist(player).m_82549_(player.m_20154_().m_82490_(0.6));
                spear(player, from, aim(player, SPEAR_RANGE), 0, 6.0F);
                sound(player, from, HieSounds.THROW, 0.9F, 0.95F + 0.1F * player.m_217043_().m_188501_());
            });
            return;
        }
        // held: every spear formed flies, one a tick, each at whatever is aimed at as it leaves
        cool(player, HieKit.PARTISAN, 40 + 8 * formed);
        s.busyUntil = now(player) + 8;
        animate(player, "hie_partisan_launch");
        for (int k = 0; k < formed; k++) {
            int slot = k;
            later(player, 1 + k, () -> {
                Vec3 from = slot(player, slot);
                spear(player, from, aim(player, SPEAR_RANGE), slot + 1, 4.0F);
                if (slot % 2 == 0) {
                    sound(player, from, HieSounds.THROW, 0.7F, 1.0F + 0.03F * slot);
                }
            });
        }
        later(player, 1 + formed, () -> fx(player, FORM_OFF, 0));
    }

    /**
     * One spear of ice from {@code from} at {@code target} ({@link #SPEAR_SPEED} blocks a tick): it strikes the first body on its way
     * ({@code damage}, a little thrown, the frost left in them: HieFreeze.frost; a body he froze shatters) or bursts on the first block; {@code slot} the spear that
     * left the air round him (+1; 0 one out of the hand).
     */
    static void spear(ServerPlayer player, Vec3 from, Vec3 target, int slot, float damage) {
        ServerLevel level = (ServerLevel) player.m_9236_();
        Vec3 way = target.m_82546_(from);
        way = way.m_82556_() < 1.0E-6 ? player.m_20154_() : way.m_82541_();
        Vec3 step = way.m_82490_(SPEAR_SPEED);
        int flight = (int) Math.ceil(SPEAR_RANGE / SPEAR_SPEED);
        int seed = ++seeds;
        fx(player, SPEAR, seed, from, step, 0, 0, slot, HieArt.SPEAR_LENGTH, flight);
        Vec3 dir = way;
        // a clashable spear (THE WILL OF BATTLE): it meets other projectiles and coated blows where they touch (server/ClashFlights)
        ClashFlights.Flight clash = ClashFlights.shot(player, false, com.hexhaki.piece.clash.Attack.Weight.QUICK,
            com.hexhaki.piece.clash.ClashRules.Kind.BLADE, com.hexhaki.piece.clash.Attack.Look.ICE, SPEAR_RANGE, 0.5, 0.0, damage, false, from,
            step, 0.0);
        LIVE.add(new UoMoves.Live() {
            int age;
            Vec3 at = from;
            float left = 1.0F;

            @Override
            public boolean tick(long now) {
                this.age++;
                if (!player.m_6084_() || this.age > flight) {
                    ClashFlights.close(clash);
                    return true;
                }
                Vec3 to = this.at.m_82549_(step);
                ClashFlights.Met met = ClashFlights.sweep(clash, this.at, to);
                if (met != null && met.stopped()) {
                    // met and spent in the clash: it shatters where they met, harming no one
                    burst(player, met.at(), dir.m_82490_(-1.0), 0.8, 0.9, seed);
                    ConquerorAura.exploded(player, level, met.at(), 1.0);
                    ClashFlights.close(clash);
                    return true;
                }
                if (met != null) {
                    this.left = (float) met.left();
                }
                BlockHitResult wall = Hulls.clip(level, this.at, to.m_82549_(dir.m_82490_(HieArt.SPEAR_LENGTH * 0.5)), player);
                Vec3 end = wall.m_6662_() == HitResult.Type.BLOCK ? wall.m_82450_() : to;
                Vec3 hull = ShipStrikes.hull(player, this.at, end, 0.5); // the spear breaks on a hull as on a wall
                if (hull != null) {
                    end = hull;
                }
                LivingEntity first = null;
                double nearest = Double.MAX_VALUE;
                for (LivingEntity body : PikaMoves.crossed(player, this.at, end, 0.5)) {
                    double d = body.m_20182_().m_82557_(this.at);
                    if (d < nearest) {
                        nearest = d;
                        first = body;
                    }
                }
                if (first != null) {
                    ClashFlights.close(clash);
                    Vec3 struck = StyleCombat.middle(first);
                    cold(player, first, 1);
                    PikaMoves.hit(player, first, damage * this.left, dir.m_82490_(0.4).m_82520_(0, 0.15, 0), false);
                    burst(player, struck, dir, 1.25, 0.45, seed); // out of the far side of whoever it ran through
                    ConquerorAura.exploded(player, level, struck, 1.2);
                    sound(player, struck, HieSounds.HIT, 0.9F, 1.0F + level.m_213780_().m_188501_() * 0.2F);
                    return true;
                }
                if (hull != null) {
                    ShipStrikes.sphere(player, end, 0.9, damage);
                }
                if (wall.m_6662_() == HitResult.Type.BLOCK || hull != null) {
                    ClashFlights.close(clash);
                    burst(player, end, hull != null ? dir.m_82490_(-1.0) : face(wall), 1.0, 0.6, seed);
                    sound(player, end, HieSounds.HIT, 0.6F, 1.2F);
                    return true;
                }
                this.at = to;
                return false;
            }

            @Override
            public ServerLevel level() {
                return level;
            }
        });
    }

    // ------------------------------------------------------------------------------------------------------ Z: Ice Time

    /**
     * Ice Time: a lunge to just in front of the one looked at (the player's own client carries the body,
     * client/hie/HieFx) and he takes hold of them: they freeze solid in an instant ({@link #TIME_HOLD} ticks). No one there: a short lunge
     * and whoever is within reach of the hand freezes.
     */
    static void iceTime(ServerPlayer player, State s, long now) {
        if (!begin(player, s, HieKit.ICE_TIME)) {
            return;
        }
        cool(player, HieKit.ICE_TIME, 120);
        LivingEntity target = PikaMoves.aimed(player, TIME_RANGE, 0.06);
        Vec3 from = player.m_20182_();
        Vec3 way;
        Vec3 to;
        if (target != null) {
            Vec3 t = target.m_20182_();
            way = new Vec3(t.f_82479_ - from.f_82479_, 0, t.f_82481_ - from.f_82481_);
            way = way.m_82556_() < 1.0E-6 ? flat(player) : way.m_82541_();
            to = PikaMoves.room(player, t, t.m_82546_(way.m_82490_(target.m_20205_() * 0.5 + 0.85)));
        } else {
            way = flat(player);
            to = PikaMoves.room(player, from, from.m_82549_(way.m_82490_(6.0)));
        }
        int ticks = Math.max(2, (int) Math.ceil(to.m_82554_(from) / TIME_SPEED));
        int hold = 8;
        s.moveUntil = now + ticks + hold;
        s.busyUntil = now + ticks + hold + 2;
        player.f_19789_ = 0.0F;
        fx(player, SLIDE, target != null ? target.m_19879_() : -1, to, from, hold, 0, 0, 0, ticks);
        animate(player, "hie_grab_reach");
        sound(player, from, HieSounds.FORM, 0.9F, 1.1F);
        Vec3 aim = way;
        later(player, ticks - 1, () -> animate(player, "hie_grab"));
        later(player, ticks, () -> {
            ServerLevel level = (ServerLevel) player.m_9236_();
            if (target != null && target.m_6084_() && target.m_20182_().m_82554_(player.m_20182_()) < 4.0) {
                Vec3 struck = StyleCombat.middle(target);
                hurt(player, target, 5.0F);
                HieFreeze.freeze(player, target, TIME_HOLD, false);
                ConquerorAura.mixed(player, struck, 2.5, 7, -1.0);
                sound(player, struck, HieSounds.SNAP, 1.4F, 0.85F);
                Impact.quake(level, struck, 16.0, 0.35F, 8);
            } else {
                Vec3 hand = fist(player).m_82549_(aim.m_82490_(0.6));
                burst(player, hand, aim, 1.1, 0.5, 0);
                ShipStrikes.sphere(player, hand, 2.2, 4.0F); // the grab on a hull
                for (LivingEntity body : PikaMoves.foes(player, hand, 2.2)) {
                    hurt(player, body, 4.0F);
                    HieFreeze.freeze(player, body, TIME_HOLD - 15, false);
                }
                sound(player, hand, HieSounds.FREEZE, 0.8F, 1.2F);
            }
        });
    }

    // ------------------------------------------------------------------------------------------------------ X: Ice Ball

    /**
     * Ice Ball: an orb of ice gathered between the hands for
     * {@link #GATHER_TICKS} ticks and thrown along the look; where it meets a body or a block a ball of ice {@link #BALL_RADIUS} round
     * swallows everyone near, frozen inside it for {@link #BALL_HOLD} ticks, until it cracks and shatters (the Conqueror's lightning out of
     * that shattering, with Haki).
     */
    static void iceBall(ServerPlayer player, State s, long now) {
        if (!begin(player, s, HieKit.ICE_BALL)) {
            return;
        }
        cool(player, HieKit.ICE_BALL, 160);
        s.busyUntil = now + GATHER_TICKS + 8;
        animate(player, "hie_ball_gather");
        fx(player, GATHER, 0, Vec3.f_82478_, Vec3.f_82478_, 0, 0, 0, ORB_RADIUS, GATHER_TICKS);
        sound(player, player.m_146892_(), HieSounds.FORM, 0.8F, 0.8F);
        later(player, GATHER_TICKS, () -> {
            animate(player, "hie_ball_throw");
            ServerLevel level = (ServerLevel) player.m_9236_();
            Vec3 look = player.m_20154_();
            Vec3 from = player.m_146892_().m_82520_(0, -0.45, 0).m_82549_(look.m_82490_(1.0));
            Vec3 step = look.m_82490_(ORB_SPEED);
            int flight = (int) Math.ceil(ORB_RANGE / ORB_SPEED);
            int seed = ++seeds;
            fx(player, ORB, seed, from, step, 0, 0, 0, ORB_RADIUS, flight);
            sound(player, from, HieSounds.THROW, 1.2F, 0.75F);
            LIVE.add(new UoMoves.Live() {
                int age;
                Vec3 at = from;

                @Override
                public boolean tick(long t) {
                    this.age++;
                    if (!player.m_6084_()) {
                        return true;
                    }
                    Vec3 to = this.at.m_82549_(step);
                    BlockHitResult wall = Hulls.clip(level, this.at, to, player);
                    Vec3 end = wall.m_6662_() == HitResult.Type.BLOCK ? wall.m_82450_() : to;
                    Vec3 hull = ShipStrikes.hull(player, this.at, end, ORB_RADIUS); // the orb lands on a hull as on a wall
                    if (hull != null) {
                        end = hull;
                    }
                    boolean met = hull != null || !PikaMoves.crossed(player, this.at, end, ORB_RADIUS + 0.5).isEmpty();
                    this.at = end;
                    if (met || wall.m_6662_() == HitResult.Type.BLOCK || this.age >= flight) {
                        prison(player, level, end, seed);
                        return true;
                    }
                    return false;
                }

                @Override
                public ServerLevel level() {
                    return level;
                }
            });
        });
    }

    /**
     * The ball of ice where the orb landed: a ball of cut crystal {@link #BALL_RADIUS} round, sat on the ground under it, drawn by every client (hie/HieArt.prison),
     * everyone in it frozen inside; its cracks run over it before it shatters (the Conqueror's lightning out of that shattering, with Haki).
     * No block of the world changes.
     */
    static void prison(ServerPlayer player, ServerLevel level, Vec3 at, int orb) {
        Vec3 g = MaguMoves.ground(level, at, 1.0, 4.0);
        Vec3 centre = g != null ? g.m_82520_(0, BALL_RADIUS * 0.72, 0) : at;
        ShipStrikes.sphere(player, centre, BALL_RADIUS + 0.4, 9.0F); // the crystal through a hull
        for (LivingEntity body : PikaMoves.foes(player, centre, BALL_RADIUS + 0.4)) {
            hurt(player, body, 9.0F);
            HieFreeze.freeze(player, body, BALL_HOLD, true);
        }
        int seed = ++seeds;
        fx(player, BALL, seed, centre, Vec3.f_82478_, 0, orb, 0, BALL_RADIUS, BALL_HOLD);
        Impact.quake(level, centre, 20.0, 0.45F, 10);
        sound(player, centre, HieSounds.ERUPT, 1.5F, 0.85F);
        sound(player, centre, HieSounds.SNAP, 1.4F, 0.7F);
        later(player, BALL_HOLD - HieFreeze.CRACK_TICKS, () -> sound(player, centre, HieSounds.CRACK, 1.4F, 0.85F));
        later(player, BALL_HOLD, () -> {
            fx(player, SHATTER, seed, centre, Vec3.f_82478_, 0, 0, 0, BALL_RADIUS * 1.2, 0);
            ConquerorAura.exploded(player, level, centre, BALL_RADIUS * 1.6);
            Impact.quake(level, centre, 24.0, 0.5F, 10);
            sound(player, centre, HieSounds.SMASH, 1.7F, 0.9F);
            shards(player, centre, BALL_RADIUS + SHARDS * 0.6, null);
        });
    }

    // ------------------------------------------------------------------------------------------------------ the frozen ground

    /**
     * Real ice ground: the column of ground at
     * ({@code x}, {@code z}) near height {@code y} frozen: its top block (the first solid block or still water from 5 over {@code y} to 9
     * under) swapped to packed ice (the sea's surface frozen into ice to walk on; a plant on it torn out first; trees' leaves left) and put
     * back after {@code back} ticks (server/Scars), then {@code core} blocks of ice stacked on it where no one stands, gone after
     * {@code stands} ticks as the spire round them breaks. Returns the
     * frozen top's height (the block's top), or NaN where nothing froze.
     */
    static double freezeColumn(ServerPlayer owner, ServerLevel level, Scars scars, int x, double y, int z, int core, int stands, long back) {
        if (!Loaded.chunk(level, x >> 4, z >> 4)) {
            return Double.NaN;
        }
        BlockHitResult hit = level.m_45547_(new ClipContext(new Vec3(x + 0.5, y + 5.0, z + 0.5), new Vec3(x + 0.5, y - 9.0, z + 0.5),
            ClipContext.Block.COLLIDER, ClipContext.Fluid.ANY, null));
        if (hit.m_6662_() != HitResult.Type.BLOCK || !scars.room()) {
            return Double.NaN;
        }
        net.minecraft.core.BlockPos pos = hit.m_82425_();
        net.minecraft.world.level.block.state.BlockState state = level.m_8055_(pos);
        if (state.m_60734_() instanceof net.minecraft.world.level.block.LeavesBlock) {
            return Double.NaN;
        }
        boolean sea = state.m_60734_() == net.minecraft.world.level.block.Blocks.f_49990_;
        net.minecraft.world.level.block.state.BlockState packed = net.minecraft.world.level.block.Blocks.f_50354_.m_49966_();
        if (!sea) {
            net.minecraft.core.BlockPos above = new net.minecraft.core.BlockPos(pos.m_123341_(), pos.m_123342_() + 1, pos.m_123343_());
            if (!level.m_8055_(above).m_60795_() && level.m_8055_(above).m_60819_().m_76178_()) {
                scars.tear(owner, above, List.of(), back);
            }
        }
        if (scars.swap(owner, pos, packed, List.of(), back, sea) != Scars.TORN) {
            return Double.NaN;
        }
        if (core > 0) {
            net.minecraft.world.level.block.state.BlockState blue = net.minecraft.world.level.block.Blocks.f_50568_.m_49966_();
            for (int k = 1; k <= core; k++) {
                net.minecraft.core.BlockPos up = new net.minecraft.core.BlockPos(pos.m_123341_(), pos.m_123342_() + k, pos.m_123343_());
                if (!level.m_8055_(up).m_60795_() || !level.m_6443_(LivingEntity.class, new net.minecraft.world.phys.AABB(up.m_123341_(), up.m_123342_(),
                    up.m_123343_(), up.m_123341_() + 1.0, up.m_123342_() + 1.0, up.m_123343_() + 1.0), LivingEntity::m_6084_).isEmpty()) {
                    break;
                }
                scars.swap(owner, up, k == core ? blue : packed, List.of(), stands);
            }
        }
        return pos.m_123342_() + 1.0;
    }

    // ------------------------------------------------------------------------------------------------------ C: Ice Block: Pheasant Beak

    /**
     * Ice Block: Pheasant Beak: a great pheasant of ice ({@link #PHEASANT_SCALE}) flies along the aim ({@link #PHEASANT_SPEED} blocks a tick
     * for {@link #PHEASANT_LIFE} ticks), freezing everyone it passes through, and bursts into a crown of great spires where its beak meets a
     * block or at the end of its flight: everyone in the burst frozen too, the Conqueror's lightning out of it with Haki.
     */
    static void pheasant(ServerPlayer player, State s, long now) {
        if (!begin(player, s, HieKit.PHEASANT)) {
            return;
        }
        cool(player, HieKit.PHEASANT, 140);
        s.busyUntil = now + 10;
        animate(player, "hie_pheasant");
        later(player, 4, () -> {
            ServerLevel level = (ServerLevel) player.m_9236_();
            Vec3 look = player.m_20154_();
            Vec3 chest = player.m_146892_().m_82520_(0, -0.2, 0);
            Vec3 start = chest.m_82549_(look.m_82490_(PHEASANT_SCALE * 1.2));
            BlockHitResult near = Hulls.clip(level, chest, start, player);
            if (near.m_6662_() == HitResult.Type.BLOCK) {
                start = chest.m_82549_(look.m_82490_(Math.max(0.5, near.m_82450_().m_82554_(chest) - 0.6)));
            }
            Vec3 step = look.m_82490_(PHEASANT_SPEED);
            int seed = ++seeds;
            fx(player, PHEASANT, seed, start, step, 0, 0, 0, PHEASANT_SCALE, PHEASANT_LIFE);
            sound(player, start, HieSounds.BIRD, 1.6F, 0.95F);
            Vec3 origin = start;
            Set<Integer> struck = new HashSet<>();
            LIVE.add(new UoMoves.Live() {
                int age;

                @Override
                public boolean tick(long t) {
                    this.age++;
                    Vec3 was = origin.m_82549_(step.m_82490_(this.age - 1));
                    Vec3 body = origin.m_82549_(step.m_82490_(this.age));
                    Vec3 beak = body.m_82549_(look.m_82490_(PHEASANT_SCALE * 1.5));
                    BlockHitResult hit = Hulls.clip(level, was.m_82549_(look.m_82490_(PHEASANT_SCALE * 1.5)), beak, player);
                    boolean met = hit.m_6662_() == HitResult.Type.BLOCK;
                    if (ShipStrikes.hull(player, was, beak, PHEASANT_SCALE * 0.6) != null) {
                        met = true; // the pheasant bursts on a hull as on a wall
                    }
                    for (LivingEntity foe : PikaMoves.foes(player, body, PHEASANT_SCALE * 1.15)) {
                        if (struck.add(foe.m_19879_())) {
                            hurt(player, foe, 7.0F);
                            HieFreeze.freeze(player, foe, 60, false);
                        }
                    }
                    if (met || this.age >= PHEASANT_LIFE || !player.m_6084_()) {
                        Vec3 at = met ? hit.m_82450_().m_82546_(look.m_82490_(0.5)) : beak;
                        UoMoves.explode(player, level, at, look, 4.5, 8.0F, 0, 0.6);
                        Vec3 out = met && hit.m_6662_() == HitResult.Type.BLOCK ? face(hit).m_82549_(look.m_82490_(-0.35)) : look;
                        burst(player, at, out, 5.0, 0.85, seed);
                        for (LivingEntity foe : PikaMoves.foes(player, at, 4.5)) {
                            HieFreeze.freeze(player, foe, 50, false);
                        }
                        Impact.quake(level, at, 30.0, 0.7F, 14);
                        sound(player, at, HieSounds.ERUPT, 2.0F, 0.75F);
                        sound(player, at, HieSounds.SMASH, 1.2F, 0.8F);
                        return true;
                    }
                    return false;
                }

                @Override
                public ServerLevel level() {
                    return level;
                }
            });
        });
    }

    // ------------------------------------------------------------------------------------------------------ V: Ice Age

    private static final int[] NO_CORE = {0, 0};

    /** A column of the world as one number. */
    public static long cell(int x, int z) {
        return (long) x << 32 ^ z & 0xFFFFFFFFL;
    }

    /**
     * Ice Age: the palm brought down, and the freeze runs out ahead in a wide cone ({@link #AGE_REACH} blocks, {@link #AGE_HALF} each side)
     * at HieArt.SHEET_SPEED blocks a tick: the ground and the sea turn to real ice, spires erupt out of it as the front passes (the
     * great ones round a core of real ice), everyone it reaches is frozen solid ({@link #AGE_HOLD} ticks), the Conqueror's lightning at the first
     * of them with Haki. Every block goes back as it was ({@link #GROUND_BACK}).
     */
    static void iceAge(ServerPlayer player, State s, long now) {
        if (!begin(player, s, HieKit.ICE_AGE)) {
            return;
        }
        cool(player, HieKit.ICE_AGE, 200);
        s.busyUntil = now + 16;
        animate(player, "hie_ice_age");
        later(player, 5, () -> {
            ServerLevel level = (ServerLevel) player.m_9236_();
            Vec3 feet = player.m_20182_();
            Vec3 g = MaguMoves.ground(level, feet.m_82520_(0, 0.2, 0), 0.5, 3.0);
            Vec3 origin = g != null ? g : feet;
            Vec3 way = flat(player);
            int seed = ++seeds;
            fx(player, SHEET, seed, origin, way, AGE_HALF, 0, 0, AGE_REACH, AGE_LIFE);
            ConquerorAura.mixed(player, origin.m_82549_(way.m_82490_(0.8)).m_82520_(0, 0.2, 0), 3.0, 8, -0.2);
            Impact.quake(level, origin, 40.0, 0.6F, 20);
            sound(player, origin, HieSounds.WAVE, 1.8F, 0.95F);
            sound(player, origin.m_82549_(way.m_82490_(6.0)), HieSounds.ERUPT, 1.6F, 0.7F);
            later(player, 9, () -> sound(player, origin.m_82549_(way.m_82490_(16.0)), HieSounds.ERUPT, 1.6F, 0.8F));
            double cos = Math.cos(AGE_HALF);
            Set<Integer> frozen = new HashSet<>();
            boolean griefing = level.m_46469_().m_46207_(net.minecraft.world.level.GameRules.f_46132_);
            // where the spires rise (hie/GlacierArt.ageSpire: the clients draw them there), the great ones round a core of real ice
            Map<Long, int[]> cores = new HashMap<>();
            double base = Math.atan2(way.f_82481_, way.f_82479_);
            for (int k = 0; k < GlacierArt.AGE_SPIRES; k++) {
                double[] spire = GlacierArt.ageSpire(seed, k, AGE_HALF, AGE_REACH);
                int core = GlacierArt.ageCore(k, spire[1]);
                if (core > 0) {
                    cores.put(cell((int) Math.floor(origin.f_82479_ + Math.cos(base + spire[0]) * spire[1]),
                        (int) Math.floor(origin.f_82481_ + Math.sin(base + spire[0]) * spire[1])), new int[] {core, (int) GlacierArt.ageStands(seed + k * 31)});
                }
            }
            // every column of ground in the cone (its middle within the reach and the half width), nearest first, with its core
            List<int[]> columns = new ArrayList<>();
            int reach = (int) Math.ceil(AGE_REACH);
            int ox = (int) Math.floor(origin.f_82479_);
            int oz = (int) Math.floor(origin.f_82481_);
            for (int dx = -reach; dx <= reach && griefing; dx++) {
                for (int dz = -reach; dz <= reach; dz++) {
                    double cx = ox + dx + 0.5 - origin.f_82479_;
                    double cz = oz + dz + 0.5 - origin.f_82481_;
                    double d = Math.sqrt(cx * cx + cz * cz);
                    if (d > AGE_REACH || d > 1.2 && (cx * way.f_82479_ + cz * way.f_82481_) / d < cos) {
                        continue;
                    }
                    int[] core = cores.getOrDefault(cell(ox + dx, oz + dz), NO_CORE);
                    columns.add(new int[] {ox + dx, oz + dz, (int) Math.round(d * 100), core[0], core[1]});
                }
            }
            columns.sort((a, b) -> Integer.compare(a[2], b[2]));
            Scars scars = Scars.of(level);
            LIVE.add(new UoMoves.Live() {
                int age;
                int next;

                @Override
                public boolean tick(long t) {
                    this.age++;
                    double front = Math.min(AGE_REACH + 1.0, this.age * HieArt.SHEET_SPEED);
                    if (this.age > GROUND_BACK || !player.m_6084_()) {
                        return true;
                    }
                    boolean running = this.age * HieArt.SHEET_SPEED <= AGE_REACH + 2.0;
                    if (!running && this.age % AGE_FIELD_EVERY != 0) {
                        return false;
                    }
                    // the ground freezing as the wave runs over it (at most so many columns a tick: the rest the next)
                    int done = 0;
                    while (this.next < columns.size() && columns.get(this.next)[2] <= front * 100 && done < 140 && scars.room()) {
                        int[] c = columns.get(this.next++);
                        freezeColumn(player, level, scars, c[0], origin.f_82480_, c[1], c[3], c[4], GROUND_BACK);
                        done++;
                    }
                    int sparks = 0;
                    // the wave's front freezing the hulls it reaches
                    ShipStrikes.cone(player, origin, new Vec3(way.f_82479_, 0.0, way.f_82481_), front, Math.toDegrees(Math.acos(cos)), 6.0F);
                    for (LivingEntity body : PikaMoves.foes(player, origin, front + 1.0)) {
                        Vec3 p = body.m_20182_();
                        double dx = p.f_82479_ - origin.f_82479_;
                        double dz = p.f_82481_ - origin.f_82481_;
                        double d = Math.sqrt(dx * dx + dz * dz);
                        if (d > front || Math.abs(p.f_82480_ - origin.f_82480_) > 6.0) {
                            continue;
                        }
                        if (d > 1.0 && (dx * way.f_82479_ + dz * way.f_82481_) / d < cos) {
                            continue;
                        }
                        if (frozen.add(body.m_19879_())) {
                            // the wave reaching them: struck and frozen (the lightning out of the first two, with Haki)
                            hurt(player, body, 16.0F);
                            HieFreeze.freeze(player, body, AGE_HOLD, false);
                            if (sparks < 2 && ConquerorAura.mixed(player, StyleCombat.middle(body), 2.2, 6, -1.0)) {
                                sparks++;
                            }
                        } else if (this.age % AGE_FIELD_EVERY == 0 && !HieFreeze.frozen(body) && !HieFreeze.graced(body, t)) {
                            // still in the frozen world (or come into it): frozen again while it lasts
                            HieFreeze.freeze(player, body, AGE_FIELD_HOLD, false);
                        }
                    }
                    return false;
                }

                @Override
                public ServerLevel level() {
                    return level;
                }
            });
        });
    }

    // ------------------------------------------------------------------------------------------------------ B: Ice Road and the ice fist

    /**
     * B held, the Ice Road: the user skates along the look at
     * {@link #SKATE_SPEED} blocks a tick (its own client carries it, steered by the look) for as long as B is held (at most
     * {@link #SKATE_MOST} ticks), on real ice that freezes under the skates as they go (packed ice three blocks wide, the sea frozen to walk
     * on; every block put back {@link #GROUND_BACK} ticks later, server/Scars), freezing wind streaming off the body (every client draws it:
     * hie/GlacierArt.skate). Let go, the time out, or a foe met ahead, and the ice-coated fist is driven in (an impact frame, thrown back, the
     * cold left in them, a burst of ice; the Conqueror's lightning out of it with Haki). Nothing is drawn shooting out along the ground.
     */
    static void iceRoad(ServerPlayer player, State s, long now) {
        if (!begin(player, s, HieKit.ICE_ROAD)) {
            return;
        }
        s.skateFrom = now;
        s.moveUntil = now + SKATE_MOST + 8;
        player.f_19789_ = 0.0F;
        fx(player, ROAD, 1, player.m_20182_(), flat(player), 0, 0, 0, 0, SKATE_MOST);
        fx(player, COAT_ON, 0);
        animate(player, "hie_road_slide");
        sound(player, player.m_20182_(), HieSounds.SNAP, 1.2F, 0.9F);
    }

    /** One tick of the skate: the ice under the skates, a foe met ahead or the time out ends it with the punch. */
    static void skateTick(ServerPlayer player, State s, long now) {
        long t = now - s.skateFrom;
        ServerLevel level = (ServerLevel) player.m_9236_();
        Vec3 feet = player.m_20182_();
        Vec3 f = flat(player);
        Vec3 side = new Vec3(-f.f_82481_, 0, f.f_82479_);
        player.f_19789_ = 0.0F;
        if (level.m_46469_().m_46207_(net.minecraft.world.level.GameRules.f_46132_)) {
            Scars scars = Scars.of(level);
            for (int w = -1; w <= 1; w++) {
                for (double ahead : new double[] {0.0, 1.0}) {
                    Vec3 q = feet.m_82549_(side.m_82490_(w)).m_82549_(f.m_82490_(ahead));
                    freezeColumn(player, level, scars, (int) Math.floor(q.f_82479_), feet.f_82480_, (int) Math.floor(q.f_82481_), 0, 0, GROUND_BACK);
                }
            }
        }
        boolean met = !PikaMoves.foes(player, feet.m_82549_(f.m_82490_(1.6)).m_82520_(0, 1.0, 0), SKATE_MEET).isEmpty();
        if (met || t >= SKATE_MOST) {
            skateEnd(player, s);
        }
    }

    /** The skate over (let go, the time out, a foe met): the ice-coated fist driven into the one ahead, or into the air before the user. */
    static void skateEnd(ServerPlayer player, State s) {
        long now = now(player);
        s.skateFrom = -1;
        s.moveUntil = now + 6;
        s.busyUntil = now + 8;
        fx(player, ROAD, 0, player.m_20182_(), Vec3.f_82478_, 0, 0, 0, 0, 0);
        cool(player, HieKit.ICE_ROAD, 140);
        animate(player, "hie_road_punch");
        ServerLevel level = (ServerLevel) player.m_9236_();
        Vec3 aim = flat(player);
        LivingEntity aimed = PikaMoves.aimed(player, 4.0, 0.2);
        if (aimed == null) {
            java.util.List<LivingEntity> near = PikaMoves.foes(player, player.m_20182_().m_82549_(aim.m_82490_(1.8)).m_82520_(0, 1.0, 0), 2.6);
            aimed = near.isEmpty() ? null : near.get(0);
        }
        LivingEntity target = aimed;
        later(player, 1, () -> {
            if (target != null && target.m_6084_() && target.m_20182_().m_82554_(player.m_20182_()) < 4.5) {
                Vec3 struck = StyleCombat.middle(target);
                if (PikaMoves.hit(player, target, 12.0F, aim.m_82490_(2.2).m_82520_(0, 0.5, 0), true)) {
                    PieceNetwork.around(player, new S2CClash(++frames, struck.f_82479_, struck.f_82480_, struck.f_82481_, (float) aim.f_82479_,
                        (float) aim.f_82481_, 2.0F, 0, 0, player.m_19879_(), target.m_19879_(), 0));
                }
                HieFreeze.frost(player, target, 2, false);
                UoMoves.explode(player, level, struck, aim, 2.4, 4.0F, 0, 1.0);
                burst(player, struck, aim.m_82520_(0, 0.25, 0), 3.2, 0.55, 0);
                Impact.quake(level, struck, 24.0, 0.7F, 12);
                sound(player, struck, HieSounds.ERUPT, 1.6F, 0.9F);
                sound(player, struck, HieSounds.HIT, 1.2F, 0.75F);
            } else {
                Vec3 hand = fist(player).m_82549_(aim.m_82490_(0.8));
                burst(player, hand, aim, 1.9, 0.45, 0);
                ShipStrikes.sphere(player, hand, 2.0, 8.0F); // the punch on a hull
                for (LivingEntity body : PikaMoves.foes(player, hand, 2.0)) {
                    PikaMoves.hit(player, body, 8.0F, aim.m_82490_(1.2).m_82520_(0, 0.3, 0), true);
                    HieFreeze.frost(player, body, 1, false);
                }
                sound(player, hand, HieSounds.ERUPT, 1.1F, 1.1F);
            }
        });
        later(player, 7, () -> fx(player, COAT_OFF, 0));
    }

    // ------------------------------------------------------------------------------------------------------ N: Ice Glove

    /**
     * N: the Ice Glove, from Aokiji's fight with Garp at Hachinosu, where the two traded blows and his fist came sheathed in ice. The right
     * fist swells into a great gauntlet of ice as it is drawn back, and {@link #GLOVE_AT} ticks after the key it is driven along the look:
     * the one in front of it (within {@link #GLOVE_REACH}) takes the blow and freezes solid for {@link #GLOVE_HOLD} ticks, and a cone of
     * freezing shock bursts out of the fist ({@link #GLOVE_BLAST} blocks, {@link #GLOVE_HALF} each side), frosting and throwing back
     * everyone in it, as the gauntlet bursts into shards. With the Conqueror's Haki and Ryou on, its lightning out of the blow.
     */
    static void glove(ServerPlayer player, State s, long now) {
        if (!begin(player, s, HieKit.GLOVE)) {
            return;
        }
        cool(player, HieKit.GLOVE, GLOVE_COOL);
        s.busyUntil = now + GLOVE_AT + 6;
        fx(player, GLOVE_ON, 0, Vec3.f_82478_, Vec3.f_82478_, 0, 0, 0, 0, GLOVE_AT + 4);
        animate(player, "hie_glove");
        sound(player, fist(player), HieSounds.FORM, 1.3F, 0.75F);
        later(player, GLOVE_AT, () -> {
            ServerLevel level = (ServerLevel) player.m_9236_();
            Vec3 look = player.m_20154_();
            Vec3 hand = fist(player).m_82549_(flat(player).m_82490_(0.6));
            fx(player, GLOVE_HIT, ++seeds, hand, look, 0, 0, 0, GLOVE_BLAST, (int) GlacierArt.GLOVE_LIFE);
            fx(player, GLOVE_OFF, 0);
            sound(player, hand, HieSounds.ERUPT, 1.8F, 0.85F);
            sound(player, hand, HieSounds.HIT, 1.4F, 0.6F);
            later(player, 9, () -> sound(player, hand.m_82549_(look.m_82490_(4.0)), HieSounds.SMASH, 1.1F, 1.1F));
            Impact.quake(level, hand, 20.0, 0.5F, 10);
            ShipStrikes.ahead(player, GLOVE_REACH, 40.0, GLOVE_DAMAGE); // the blow on a hull
            LivingEntity struck = PikaMoves.aimed(player, GLOVE_REACH, 0.25);
            if (struck != null) {
                Vec3 mid = StyleCombat.middle(struck);
                if (PikaMoves.hit(player, struck, GLOVE_DAMAGE, look.m_82490_(1.6).m_82520_(0, 0.4, 0), true)) {
                    PieceNetwork.around(player, new S2CClash(++frames, mid.f_82479_, mid.f_82480_, mid.f_82481_, (float) look.f_82479_,
                        (float) look.f_82481_, 2.0F, 0, 0, player.m_19879_(), struck.m_19879_(), 0));
                }
                HieFreeze.freeze(player, struck, GLOVE_HOLD, false);
            }
            // the cone of freezing shock out of the fist
            for (LivingEntity body : PikaMoves.foes(player, hand.m_82549_(look.m_82490_(GLOVE_BLAST * 0.5)), GLOVE_BLAST * 0.6)) {
                if (body == struck) {
                    continue;
                }
                Vec3 d = StyleCombat.middle(body).m_82546_(hand);
                double along = d.m_82526_(look);
                double off = d.m_82546_(look.m_82490_(along)).m_82553_();
                if (along < 0.2 || along > GLOVE_BLAST + 1.0 || Math.atan2(off, along) > GLOVE_HALF) {
                    continue;
                }
                PikaMoves.hit(player, body, GLOVE_SPLASH, look.m_82490_(1.0).m_82520_(0, 0.3, 0), false);
                HieFreeze.frost(player, body, 2, false);
            }
            ConquerorAura.mixed(player, hand, 2.6, 8, -1.0);
            later(player, 2, () -> ConquerorAura.mixed(player, hand.m_82549_(look.m_82490_(GLOVE_BLAST * 0.6)), 3.0, 8, -1.0));
        });
    }

    // ------------------------------------------------------------------------------------------------------ the body of ice

    /**
     * The passive: a blow passed through the body of ice without Haki (the original's Logia): the body shatters into shards and
     * comes back together (seen by everyone near, at most every 10 ticks), and whoever struck it bare-handed is frostbitten.
     */
    static void dodged(ServerPlayer player, DamageSource source) {
        State s = state(player);
        long now = now(player);
        if (now >= s.scatterNext) {
            s.scatterNext = now + 10;
            fx(player, SCATTER, ++seeds, StyleCombat.middle(player), Vec3.f_82478_, 0, 0, 0, player.m_20206_(), 0);
            sound(player, StyleCombat.middle(player), HieSounds.SHATTER, 0.6F, 1.4F);
        }
        if (!(source.m_7639_() instanceof LivingEntity attacker) || source.m_7640_() != attacker || attacker.m_20182_().m_82554_(player.m_20182_()) > 5.0) {
            return;
        }
        hurt(player, attacker, 3.0F);
        // whoever strikes the ice without Haki has the limb that struck turn blue:
        // the frost starts at the arm that struck
        HieFreeze.frost(player, attacker, 1, true);
        Vec3 at = StyleCombat.middle(attacker).m_82549_(StyleCombat.middle(player)).m_82490_(0.5);
        burst(player, at, StyleCombat.middle(attacker).m_82546_(StyleCombat.middle(player)), 0.7, 0.7, 0);
        sound(player, at, HieSounds.HIT, 0.8F, 1.2F);
    }

    // ------------------------------------------------------------------------------------------------------ the clock

    static void tick(ServerPlayer player) {
        walkOnWater(player);
        State s = STATES.get(player.m_20148_());
        if (s == null) {
            return;
        }
        long now = now(player);
        if (now < s.moveUntil) {
            player.f_19789_ = 0.0F;
        }
        if (s.chargeSince >= 0) {
            partisanTick(player, s, now);
        }
        if (s.skateFrom >= 0) {
            skateTick(player, s, now);
        }
    }

    /**
     * The passive: still
     * water under the feet (stepped onto, or fallen onto from a little height) freezes into the game's own frosted ice in a small disc
     * round them, as the Frost Walker's does, and melts back into water a few seconds later (server/Scars puts the water back). Sneaking
     * lets him sink in; already in the water, nothing freezes round him.
     */
    static void walkOnWater(ServerPlayer player) {
        if ((player.f_19797_ & 1) != 0 || player.m_6047_() || player.m_20159_()) {
            return;
        }
        ServerLevel level = (ServerLevel) player.m_9236_();
        Vec3 p = player.m_20182_();
        int bx = (int) Math.floor(p.f_82479_);
        int by = (int) Math.floor(p.f_82480_ - 0.5);
        int bz = (int) Math.floor(p.f_82481_);
        net.minecraft.world.level.block.state.BlockState under = level.m_8055_(new net.minecraft.core.BlockPos(bx, by, bz));
        if (under.m_60734_() != net.minecraft.world.level.block.Blocks.f_49990_) {
            under = level.m_8055_(new net.minecraft.core.BlockPos(bx, by - 1, bz));
            by--;
            if (under.m_60734_() != net.minecraft.world.level.block.Blocks.f_49990_) {
                return;
            }
        }
        double top = by + 1.0;
        if (p.f_82480_ < top - 0.02 || p.f_82480_ > top + 1.6) {
            return;
        }
        Scars scars = Scars.of(level);
        net.minecraft.world.level.block.state.BlockState frost = net.minecraft.world.level.block.Blocks.f_50449_.m_49966_();
        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                if (dx * dx + dz * dz > 5) {
                    continue;
                }
                net.minecraft.core.BlockPos pos = new net.minecraft.core.BlockPos(bx + dx, by, bz + dz);
                net.minecraft.world.level.block.state.BlockState state = level.m_8055_(pos);
                if (state.m_60734_() != net.minecraft.world.level.block.Blocks.f_49990_ || !state.m_60819_().m_76170_()
                    || !level.m_8055_(new net.minecraft.core.BlockPos(bx + dx, by + 1, bz + dz)).m_60795_()) {
                    continue;
                }
                scars.swap(player, pos, frost, List.of(), 60L + ((bx + dx) * 7 + (bz + dz) * 13 & 31), true);
            }
        }
    }

    static void forget(ServerPlayer player) {
        State s = STATES.remove(player.m_20148_());
        if (s == null) {
            return;
        }
        if (s.chargeSince >= 0) {
            fx(player, FORM_OFF, 0);
        }
        if (s.skateFrom >= 0) {
            fx(player, ROAD, 0, player.m_20182_(), Vec3.f_82478_, 0, 0, 0, 0, 0);
        }
        fx(player, COAT_OFF, 0);
    }

    static void clear() {
        STATES.clear();
        LIVE.clear();
        HieFreeze.clear();
    }

    /** The world's tick: every move's lives. */
    @SubscribeEvent
    public static void hieTick(TickEvent.LevelTickEvent event) {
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
                com.hexhaki.piece.Guard.failed(failure, "HieMoves.hieTick");
                done = true;
            }
            if (done) {
                LIVE.remove(live);
            }
        }
    }
}
