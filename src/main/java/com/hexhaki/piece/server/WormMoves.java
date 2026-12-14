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
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.server.ServerStoppingEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * The SandWorm's moves: an ambush predator, quick to strike and hard to escape. All damage, every pull and throw on the server, on the
 * ticks the clips strike (WormForm's *_AT, most clips entered past their slow opening so a key strikes at once); drawn by
 * client/sandworm/WormMoveFx ({@link #VORTEX} to {@link #BOLT}). Bodies its jaws close on are swallowed whole (server/WormBelly). With the
 * Conqueror's Haki and Ryou on, its lightning out of every strike and burst (ConquerorAura.mixed), thrown outward from each eruption and
 * shockwave. Nothing is drawn along the ground behind a move: every effect stands where it strikes.
 *
 * <p>As a human: X Abyssal Attraction, C Sandworm Fangs, V the Itsumade's Abyss Teleport (server/ItsuGates). In its form: X Abyssal
 * Devourer (held), C Sand Dive (C again to breach), V Cataclysmic Body Slam, B Abyssal Ambush, the lunge bite (LMB) and the tail lash
 * (RMB).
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
    /** Sandworm Fangs: x, y, z the middle of the ring on the ground, size its radius, ticks its life, id its seed. */
    public static final int FANGS = 644;
    /** The Abyssal Ambush's whirlpool: x, y, z its middle on the ground, size its radius, bx the ticks it pulls, ticks its life. */
    public static final int PIT = 645;
    /** An eruption out of the ground: x, y, z its middle, size its radius, ticks its life. */
    public static final int ERUPTION = 646;
    /** A shockwave over the ground: x, y, z its middle, size its reach, bx the ticks it takes, by 1 the body slam's (heavier). */
    public static final int WAVE = 647;
    /** Dark red energy gathering on a raised hand (x, y, z the user's feet; its own client follows the hand) for ticks. */
    public static final int GLOW = 648;
    /** Its lightning (black, crimson at its edge): x, y, z where it leaves, a where it strikes. */
    public static final int BOLT = 649;
    /**
     * The jaws slamming shut in its form: x, y, z where (its own client draws it at the maw it sees), a its facing, size the maw's
     * radius, ticks its life.
     */
    public static final int SNAP = 650;
    /**
     * The tail lash: x, y, z the feet, a the facing (flat), bx the side it lashes toward (1 the left, -1 the right), ticks its life (the
     * tail's whip across behind, then the sheet of sand off that flank).
     */
    public static final int LASH = 651;
    /** The gust of the body slam's sweep: x, y, z the feet, size its reach, ticks its life. */
    public static final int GUST = 652;
    /** The colour its lightning is drawn in (haki/Bolt.tinted: a black body, this at its edge): crimson. */
    public static final int BOLT_COLOUR = 0xC0142C;

    // ---- the human's numbers
    public static final int ATTRACT_COOL = 140;
    static final int ATTRACT_CHARGE = 8;
    static final int ATTRACT_PULL = 20;
    public static final double ATTRACT_REACH = 20.0;
    static final double ATTRACT_CONE = 0.82; // cos 35 degrees
    static final double ATTRACT_BLAST = 6.0;
    static final float ATTRACT_DAMAGE = 10.0F;
    public static final int FANGS_COOL = 160;
    public static final double FANGS_RANGE = 28.0;
    /** The arm comes down {@link #FANGS_STRIKE} ticks after the key; the fangs snap shut {@link #FANGS_SNAP} ticks after that. */
    static final int FANGS_STRIKE = 6;
    public static final int FANGS_SNAP = 5;
    public static final double FANGS_RADIUS = 4.5;
    static final int FANGS_LIFE = 44;
    static final float FANGS_DAMAGE = 12.0F;
    // ---- the form's
    public static final int DEVOUR_COOL = 240;
    /** Devourer's clip entered this far in: its jaws open in {@code TICKS[DEVOUR_CHARGE] - DEVOUR_FROM} ticks. */
    public static final int DEVOUR_FROM = 38;
    public static final int DEVOUR_MOST = 100;
    static final int DEVOUR_LEAST = 10;
    public static final double DEVOUR_REACH = 40.0;
    static final double DEVOUR_CONE = 0.866; // cos 30 degrees
    static final double DEVOUR_JAWS = 7.5;
    static final float DEVOUR_DAMAGE = 22.0F;
    static final double DEVOUR_WAVE = 12.0;
    /** The dive's clip entered this far in: under the ground {@code UNDER_AT - DIVE_FROM} ticks after the key. */
    public static final int DIVE_FROM = 10;
    public static final int DIVE_COOL = 120;
    public static final int DIVE_MOST = 200;
    static final int DIVE_LEAST = 6;
    public static final double BREACH_RADIUS = 8.0;
    static final double BREACH_SWALLOW = 4.0;
    static final float BREACH_DAMAGE = 18.0F;
    /** The eruption's clip entered this far in: out of the ground {@code ERUPT_AT - ERUPT_FROM} ticks after the key. */
    static final int ERUPT_FROM = 5;
    public static final int SLAM_COOL = 280;
    /** The body slam's clip entered this far in: a coil of {@code SLAM_AT - SLAM_FROM} ticks. */
    public static final int SLAM_FROM = 48;
    public static final double SLAM_RADIUS = 15.0;
    static final int SLAM_SPREAD = 12;
    static final float SLAM_DAMAGE = 20.0F;
    public static final int SLAM_STUN = 40;
    static final float SWEEP_DAMAGE = 8.0F;
    public static final int AMBUSH_COOL = 600;
    public static final double AMBUSH_RANGE = 32.0;
    public static final double AMBUSH_RADIUS = 12.0;
    public static final int AMBUSH_PULL = 30;
    static final double AMBUSH_BURST = 9.0;
    static final float AMBUSH_DAMAGE = 22.0F;
    static final float BITE_DAMAGE = 14.0F;
    static final float LASH_DAMAGE = 10.0F;
    static final double BITE_REACH = 4.5;
    static final double LASH_REACH = 9.0;
    /** The tail lash's flank: from {@link #LASH_AHEAD} ahead of the feet to {@link #LASH_BACK} behind, {@link #LASH_OUT} out to the side. */
    static final double LASH_AHEAD = 5.0;
    static final double LASH_BACK = 22.0;
    public static final double LASH_OUT = 11.0;
    /** The lunge bite's jaws (the snap's size) and Abyssal Devourer's. */
    static final double BITE_SNAP = 3.2;
    static final double DEVOUR_SNAP = 4.0;
    /** The bite's and the lash's clips entered this far in, and how long each holds the keys. */
    public static final int BITE_FROM = 6;
    public static final int BITE_LOCK = 14;
    public static final int LASH_FROM = 6;
    public static final int LASH_LOCK = 18;

    static final class State {
        long busyUntil;
        /** Abyssal Devourer: when its charge began (-1 none), when its suction began (-1 not yet), whether X is still held. */
        long devourFrom = -1;
        long suckFrom = -1;
        boolean holding;
        /** The Sand Dive (and the Ambush's): when it went in (-1 none), when it went under (-1 not yet). */
        long diveFrom = -1;
        long underFrom = -1;
        /** The Abyssal Ambush: where its whirlpool opens (null: a plain dive), when it began pulling (-1 not yet). */
        Vec3 pit;
        long pitFrom = -1;
        /** The tail lash: which side next (true the left). */
        boolean left = true;
    }

    private static final Map<UUID, State> STATES = new HashMap<>();
    /** Who is under the ground now (the Sand Dive, the Ambush): nothing reaches them, no creature keeps them as its target. */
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

    /** Whether {@code player} is under the ground now (the Sand Dive, the Ambush). */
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
        if (form && slot == WormKit.DIVE.slot() && s.underFrom >= 0 && s.pit == null) {
            if (now - s.underFrom >= DIVE_LEAST) {
                breach(player, s, now); // C again: out of the ground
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
        } else if (slot == WormKit.FANGS.slot()) {
            if (form) {
                dive(player, s, now, null);
            } else {
                fangs(player, s, now);
            }
        } else if (slot == WormKit.TELEPORT.slot()) {
            if (form) {
                bodySlam(player, s, now);
            } else {
                ItsuGates.menu(player); // the Itsumade's Abyss Teleport, its very menu
            }
        } else if (slot == WormKit.AMBUSH.slot() && form) {
            ambush(player, s, now);
        }
    }

    /** A key let go: Abyssal Devourer's X. */
    public static void release(ServerPlayer player, int slot) {
        State s = STATES.get(player.m_20148_());
        if (s != null && slot == WormKit.DEVOURER.slot()) {
            s.holding = false;
        }
    }

    /** LMB in its form: the lunge bite, its clip entered at the head's throw. */
    public static void attack(ServerPlayer player) {
        if (!WormServer.inForm(player)) {
            return;
        }
        State s = state(player);
        long now = now(player);
        if (now < s.busyUntil || s.underFrom >= 0 || s.diveFrom >= 0) {
            return;
        }
        int hit = WormForm.BITE_AT - BITE_FROM;
        s.busyUntil = now + BITE_LOCK;
        WormServer.clip(player, WormForm.BITE, BITE_FROM);
        later(player, Math.max(0, hit - 4), () -> {
            // the head thrown forward: the body follows
            if (player.m_20096_()) {
                Vec3 f = MaguMoves.flat(player);
                player.m_20256_(player.m_20184_().m_82549_(f.m_82490_(0.9)));
                player.f_19864_ = true;
            }
        });
        later(player, hit, () -> {
            Vec3 jaws = ahead(player, 6.5, 3.0);
            fx(player, SNAP, 0, jaws, MaguMoves.flat(player), 0, 0, 0, BITE_SNAP, 16);
            ItoMoves.sound(player, jaws, WormServer.BITE, 2.0F, 0.6F);
            ShipStrikes.sphere(player, jaws, BITE_REACH, BITE_DAMAGE);
            boolean any = false;
            for (LivingEntity body : PikaMoves.foes(player, jaws, BITE_REACH)) {
                MaguMoves.hurt(player, body, BITE_DAMAGE);
                body.m_20256_(body.m_20184_().m_82549_(MaguMoves.flat(player).m_82490_(0.5)).m_82520_(0, 0.3, 0));
                body.f_19864_ = true;
                any = true;
            }
            if (any) {
                ConquerorAura.mixed(player, jaws, 2.2, 6, -1.0);
            }
        });
    }

    /**
     * RMB in its form: the tail lash, its clip entered at the swing. The tail winds up to one side and whips across to the other
     * (tail_left whips to the right, tail_right to the left), and the whip flings a sheet of sand off the whole flank on that side:
     * whoever stands along it, from a little ahead of the skull to the tail and out to {@link #LASH_OUT}, is struck and thrown out that way.
     */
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
        int hit = WormForm.LASH_AT - LASH_FROM;
        double toward = left ? -1.0 : 1.0; // 1 its left, -1 its right
        s.busyUntil = now + LASH_LOCK;
        WormServer.clip(player, clip, LASH_FROM);
        later(player, Math.max(0, hit - 4), () -> {
            ItoMoves.sound(player, player.m_20182_(), WormServer.SLITHER, 1.4F, 0.6F);
            fx(player, LASH, 0, player.m_20182_(), MaguMoves.flat(player), toward, 0, 0, 0, 26);
        });
        later(player, hit, () -> lash(player, toward, LASH_DAMAGE, 1.3));
    }

    /**
     * The tail's whip and the sand it flings off the flank on its {@code toward} side (1 its left, -1 its right): {@code damage} to
     * whoever stands along that flank, thrown out that way at {@code throwOut}.
     */
    static void lash(ServerPlayer player, double toward, float damage, double throwOut) {
        Vec3 f = MaguMoves.flat(player);
        Vec3 way = new Vec3(f.f_82481_ * toward, 0, -f.f_82479_ * toward);
        Vec3 feet = player.m_20182_();
        Vec3 mid = feet.m_82549_(f.m_82490_(-8.0)).m_82549_(way.m_82490_(LASH_OUT * 0.5)).m_82520_(0, 1.0, 0);
        ItoMoves.sound(player, mid, WormServer.LASH, 2.2F, 0.6F);
        ShipStrikes.sphere(player, mid, LASH_REACH, damage);
        for (LivingEntity body : inBox(player, feet, f, -LASH_BACK, LASH_AHEAD, LASH_OUT)) {
            Vec3 p = body.m_20182_().m_82546_(feet);
            if (p.f_82479_ * way.f_82479_ + p.f_82481_ * way.f_82481_ < -2.5) {
                continue; // the far side of the body is left alone
            }
            MaguMoves.hurt(player, body, damage);
            body.m_20256_(way.m_82490_(throwOut).m_82520_(0, 0.45, 0));
            body.f_19864_ = true;
            ConquerorAura.mixed(player, StyleCombat.middle(body), 1.8, 5, -1.0);
        }
    }

    // ------------------------------------------------------------------------------------------------------ X: Abyssal Attraction

    /** Right arm out: the vortex opens almost at once, drags the cone in for a second, then the blast throws them away. */
    static void attraction(ServerPlayer player, State s, long now) {
        if (!ready(player, WormKit.ATTRACTION)) {
            return;
        }
        cool(player, WormKit.ATTRACTION, ATTRACT_COOL);
        s.busyUntil = now + ATTRACT_CHARGE + ATTRACT_PULL + 4;
        ItoMoves.animate(player, "worm_attract");
        WormServer.hold(player, ATTRACT_CHARGE + ATTRACT_PULL);
        fx(player, VORTEX, 0, player.m_20182_(), Vec3.f_82478_, ATTRACT_CHARGE, 0, 0, ATTRACT_REACH, ATTRACT_CHARGE + ATTRACT_PULL);
        ItoMoves.sound(player, player.m_20182_(), WormServer.SUCK, 1.4F, 0.8F);
        for (int t = ATTRACT_CHARGE; t < ATTRACT_CHARGE + ATTRACT_PULL; t++) {
            int k = t;
            later(player, t, () -> {
                Vec3 hand = MaguMoves.fist(player);
                pull(player, hand, ATTRACT_REACH, ATTRACT_CONE, 0.42, 2.2);
                if (k % 8 == 0) {
                    ItoMoves.sound(player, hand, WormServer.SUCK, 1.4F, 0.75F + 0.06F * (k / 8));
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
            if (WormBelly.swallowed(body)) {
                continue;
            }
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

    // ------------------------------------------------------------------------------------------------------ C: Sandworm Fangs

    /**
     * The arm raised and struck down: where the crosshair meets the ground, a ring of stone fangs bursts out and snaps shut on whoever
     * stands in it (bitten, thrown up). Nothing runs along the ground to it: the ground only opens where it strikes.
     */
    static void fangs(ServerPlayer player, State s, long now) {
        if (!ready(player, WormKit.FANGS)) {
            return;
        }
        ServerLevel level = (ServerLevel) player.m_9236_();
        Vec3 at = groundAt(player, FANGS_RANGE);
        cool(player, WormKit.FANGS, FANGS_COOL);
        s.busyUntil = now + FANGS_STRIKE + 6;
        ItoMoves.animate(player, "worm_fangs");
        WormServer.hold(player, FANGS_STRIKE + 2);
        fx(player, GLOW, 0, player.m_20182_(), Vec3.f_82478_, 0, 0, 0, 0, FANGS_STRIKE + 2);
        ItoMoves.sound(player, player.m_20182_(), WormServer.SUCK, 0.9F, 1.4F);
        int seed = ++seeds;
        later(player, FANGS_STRIKE, () -> {
            fx(player, FANGS, seed, at, Vec3.f_82478_, 0, 0, 0, FANGS_RADIUS, FANGS_LIFE);
            ItoMoves.sound(player, at, WormServer.DIG_SOUND, 2.0F, 0.8F);
            ItoMoves.sound(player, at, WormServer.CRACK_SOUND, 1.6F, 0.7F);
        });
        later(player, FANGS_STRIKE + FANGS_SNAP, () -> {
            ItoMoves.sound(player, at, WormServer.BITE, 2.4F, 0.55F);
            ItoMoves.sound(player, at, WormServer.EMERGE, 2.0F, 0.9F);
            Impact.quake(level, at, 22.0, 0.45F, 10);
            ShipStrikes.sphere(player, at.m_82520_(0, 1.0, 0), FANGS_RADIUS, FANGS_DAMAGE);
            for (LivingEntity body : PikaMoves.foes(player, at.m_82520_(0, 1.0, 0), FANGS_RADIUS + 0.5)) {
                if (Math.abs(body.m_20186_() - at.f_82480_) > 4.0) {
                    continue;
                }
                MaguMoves.hurt(player, body, FANGS_DAMAGE);
                Vec3 in = flatAway(at, body).m_82490_(-0.15);
                body.m_20256_(new Vec3(in.f_82479_, 1.1, in.f_82481_));
                body.f_19864_ = true;
            }
            ConquerorAura.mixed(player, at.m_82520_(0, 1.2, 0), 3.4, 10, -0.2);
        });
    }

    /**
     * The ground under the crosshair within {@code range} (under the foe aimed at, or where the look meets a block), from the camera's
     * line in the form; failing that, the ground a little ahead, or under the feet.
     */
    static Vec3 groundAt(ServerPlayer player, double range) {
        ServerLevel level = (ServerLevel) player.m_9236_();
        Vec3 at;
        if (WormServer.inForm(player)) {
            at = aimed(player, range);
        } else {
            LivingEntity foe = PikaMoves.aimed(player, range, 0.2);
            at = foe != null ? foe.m_20182_() : PikaMoves.point(player, range);
        }
        Vec3 g = MaguMoves.ground(level, at, 1.5, 12.0);
        if (g == null) {
            g = MaguMoves.ground(level, ahead(player, 8.0, 0.0), 4.0, 8.0);
        }
        return g != null ? g : player.m_20182_();
    }

    /** Along the look from the form's aim eye (WormForm.aimEye, the camera's line, kept off any block before it): the block it meets. */
    static Vec3 aimed(ServerPlayer player, double range) {
        ServerLevel level = (ServerLevel) player.m_9236_();
        Vec3 feet = player.m_20182_();
        double[] a = new double[3];
        WormForm.aimEye(feet.f_82479_, feet.f_82480_, feet.f_82481_, player.m_146908_(), a);
        Vec3 origin = BakoMoves.off(player, player.m_20299_(1.0F), new Vec3(a[0], a[1], a[2]));
        Vec3 end = origin.m_82549_(player.m_20154_().m_82490_(range + WormForm.AIM_UP));
        BlockHitResult wall = level.m_45547_(new ClipContext(origin, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
        Vec3 to = wall.m_6662_() == HitResult.Type.BLOCK ? wall.m_82450_() : end;
        // no farther out (flat) than the range from the feet
        Vec3 flat = new Vec3(to.f_82479_ - feet.f_82479_, 0, to.f_82481_ - feet.f_82481_);
        if (flat.m_82553_() > range) {
            Vec3 cut = flat.m_82490_(range / flat.m_82553_());
            return new Vec3(feet.f_82479_ + cut.f_82479_, to.f_82480_, feet.f_82481_ + cut.f_82481_);
        }
        return to;
    }

    // ------------------------------------------------------------------------------------------------------ X (form): Abyssal Devourer

    /** The jaws gape at once; then the suction for as long as X is held (five seconds at most); then the bite that swallows. */
    static void devourer(ServerPlayer player, State s, long now) {
        if (!ready(player, WormKit.DEVOURER) || s.devourFrom >= 0 || s.underFrom >= 0 || s.diveFrom >= 0) {
            return;
        }
        int charge = WormForm.TICKS[WormForm.DEVOUR_CHARGE] - DEVOUR_FROM;
        s.devourFrom = now;
        s.suckFrom = -1;
        s.holding = true;
        s.busyUntil = Long.MAX_VALUE; // until the bite is over
        WormServer.clip(player, WormForm.DEVOUR_CHARGE, DEVOUR_FROM);
        WormServer.hold(player, charge + 4);
        fx(player, VORTEX, 1, mouth(player), Vec3.f_82478_, charge, 0, 0, DEVOUR_REACH, charge + DEVOUR_MOST);
        ItoMoves.sound(player, player.m_20182_(), WormServer.ROAR, 2.4F, 0.7F);
    }

    static void devourTick(ServerPlayer player, State s, long now) {
        if (s.suckFrom < 0) {
            if (now - s.devourFrom >= WormForm.TICKS[WormForm.DEVOUR_CHARGE] - DEVOUR_FROM) {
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
        pull(player, maw, DEVOUR_REACH, DEVOUR_CONE, 0.55, 3.0);
        if (t % 24 == 0) {
            ItoMoves.sound(player, maw, WormServer.SUCK, 2.4F, 0.6F);
        }
        if (t % 9 == 0) {
            // now and then the abyss's lightning through the vortex
            ServerLevel level = (ServerLevel) player.m_9236_();
            Vec3 f = MaguMoves.flat(player);
            double out = 8.0 + level.m_213780_().m_188500_() * (DEVOUR_REACH - 12.0);
            double side = (level.m_213780_().m_188500_() - 0.5) * out * 0.8;
            Vec3 spot = maw.m_82549_(f.m_82490_(out)).m_82520_(-f.f_82481_ * side, 0, f.f_82479_ * side);
            fx(player, BOLT, 0, spot.m_82520_(0, 5.0 + level.m_213780_().m_188500_() * 3.0, 0), spot.m_82520_(0, -2.0, 0), 0, 0, 0, 0, 0);
        }
    }

    /** X let go (or the time up): the maw slams shut, the nearest in it swallowed whole, the rest bitten and thrown by its shockwave. */
    static void devourBite(ServerPlayer player, State s, long now) {
        s.devourFrom = -1;
        s.suckFrom = -1;
        s.busyUntil = now + WormForm.TICKS[WormForm.DEVOUR_BITE] - 8;
        cool(player, WormKit.DEVOURER, DEVOUR_COOL);
        WormServer.clip(player, WormForm.DEVOUR_BITE);
        fx(player, VORTEX, 2, player.m_20182_(), Vec3.f_82478_, 0, 0, 0, 0, 0);
        later(player, WormForm.DEVOUR_AT, () -> {
            ServerLevel level = (ServerLevel) player.m_9236_();
            Vec3 maw = mouth(player);
            fx(player, SNAP, 1, maw, MaguMoves.flat(player), 0, 0, 0, DEVOUR_SNAP, 18);
            ItoMoves.sound(player, maw, WormServer.BITE, 2.4F, 0.5F);
            ItoMoves.sound(player, maw, WormServer.BOOM, 2.4F, 0.7F);
            Impact.quake(level, maw, 32.0, 0.7F, 14);
            Vec3 g = MaguMoves.ground(level, maw, 1.0, 6.0);
            Vec3 centre = g != null ? g : player.m_20182_();
            fx(player, WAVE, 0, centre, Vec3.f_82478_, 8, 0, 0, DEVOUR_WAVE, 30);
            ShipStrikes.sphere(player, maw, DEVOUR_JAWS, DEVOUR_DAMAGE);
            List<LivingEntity> bitten = PikaMoves.foes(player, maw, DEVOUR_JAWS);
            for (LivingEntity body : bitten) {
                MaguMoves.hurt(player, body, DEVOUR_DAMAGE);
                body.m_20256_(flatAway(maw, body).m_82490_(0.4).m_82520_(0, 0.3, 0));
                body.f_19864_ = true;
            }
            LivingEntity eaten = WormBelly.swallow(player, maw, bitten);
            wave(player, centre, DEVOUR_WAVE, 8, DEVOUR_DAMAGE * 0.25F, (body, out) -> {
                if (body != eaten) {
                    body.m_20256_(out.m_82490_(0.9).m_82520_(0, 0.4, 0));
                    body.f_19864_ = true;
                }
            });
            ConquerorAura.mixed(player, maw, 4.0, 12, -1.0);
        });
    }

    // ------------------------------------------------------------------------------------------------------ C (form): the Sand Dive

    /**
     * Into the ground at once (its dive clip entered at the plunge), then through it for up to ten seconds at three times a player's
     * pace; C again to breach. With {@code pit} (the Abyssal Ambush) it comes up under that spot instead, and its whirlpool opens there.
     */
    static void dive(ServerPlayer player, State s, long now, Vec3 pit) {
        FruitMove move = pit != null ? WormKit.AMBUSH : WormKit.DIVE;
        if (!ready(player, move) || s.devourFrom >= 0 || s.diveFrom >= 0 || WormBelly.full(player)) {
            return;
        }
        s.diveFrom = now;
        s.underFrom = -1;
        s.pit = pit;
        s.pitFrom = -1;
        s.busyUntil = Long.MAX_VALUE; // until it is out again
        WormServer.clip(player, WormForm.HORROR_DIVE, DIVE_FROM);
        WormServer.hold(player, WormForm.UNDER_AT - DIVE_FROM);
        ItoMoves.sound(player, player.m_20182_(), WormServer.DIG_SOUND, 2.2F, 0.6F);
        ItoMoves.sound(player, player.m_20182_(), WormServer.ROAR, 1.6F, 1.1F);
        later(player, 5, () -> ItoMoves.sound(player, player.m_20182_(), WormServer.DIG_SOUND, 2.0F, 0.5F));
    }

    static void diveTick(ServerPlayer player, State s, long now) {
        if (s.underFrom < 0) {
            if (now - s.diveFrom >= WormForm.UNDER_AT - DIVE_FROM) {
                s.underFrom = now;
                UNDER.add(player.m_20148_());
                WormServer.clip(player, WormForm.HORROR_TRAVEL);
                player.m_21195_(MobEffects.f_19597_);
                player.m_7292_(new MobEffectInstance(MobEffects.f_19609_, DIVE_MOST + 20, 0, false, false, false));
                Impact.quake((ServerLevel) player.m_9236_(), player.m_20182_(), 20.0, 0.3F, 8);
                if (s.pit != null) {
                    surfaceUnder(player, s);
                } else {
                    WormServer.digging(player, true);
                }
            }
            return;
        }
        long t = now - s.underFrom;
        if (s.pit != null) {
            pitTick(player, s, now);
            return;
        }
        if (t >= DIVE_MOST) {
            breach(player, s, now);
            return;
        }
        Vec3 at = player.m_20182_();
        if (t % 10 == 0) {
            ItoMoves.sound(player, at, WormServer.DIG_SOUND, 1.2F, 0.5F + 0.1F * (t % 3));
        }
        if (t % 10 == 5) {
            Impact.quake((ServerLevel) player.m_9236_(), at, 14.0, 0.15F, 8); // the ground trembling over it
        }
        forgotten(player, t);
    }

    /** Nothing keeps it as its target while it is under. */
    static void forgotten(ServerPlayer player, long t) {
        if (t % 5 == 0) {
            for (Mob mob : player.m_9236_().m_6443_(Mob.class, player.m_20191_().m_82400_(40.0), m -> m.m_5448_() == player)) {
                mob.m_6710_(null);
            }
        }
    }

    /** C again (or the ten seconds up): out of the ground, everyone within 8 crushed and thrown up, the one right over it swallowed. */
    static void breach(ServerPlayer player, State s, long now) {
        cool(player, WormKit.DIVE, DIVE_COOL);
        erupt(player, s, now, BREACH_RADIUS, BREACH_DAMAGE, BREACH_SWALLOW);
    }

    /** Out of the ground at its feet: the eruption ({@code radius}, {@code damage}), the nearest within {@code swallow} swallowed whole. */
    static void erupt(ServerPlayer player, State s, long now, double radius, float damage, double swallow) {
        s.underFrom = -1;
        s.diveFrom = -1;
        s.pit = null;
        s.pitFrom = -1;
        int hit = WormForm.ERUPT_AT - ERUPT_FROM;
        s.busyUntil = now + WormForm.TICKS[WormForm.HORROR_ERUPT] - ERUPT_FROM - 14;
        WormServer.digging(player, false);
        player.m_21195_(MobEffects.f_19609_);
        WormServer.clip(player, WormForm.HORROR_ERUPT, ERUPT_FROM);
        WormServer.hold(player, hit + 4);
        ItoMoves.sound(player, player.m_20182_(), WormServer.DIG_SOUND, 2.4F, 0.7F);
        later(player, hit, () -> {
            UNDER.remove(player.m_20148_());
            ServerLevel level = (ServerLevel) player.m_9236_();
            Vec3 at = player.m_20182_();
            Vec3 g = MaguMoves.ground(level, at.m_82520_(0, 1.0, 0), 1.5, 3.0);
            Vec3 centre = g != null ? g : at;
            fx(player, ERUPTION, ++seeds, centre, Vec3.f_82478_, 0, 0, 0, radius, 50);
            ItoMoves.sound(player, centre, WormServer.EMERGE, 3.0F, 0.7F);
            ItoMoves.sound(player, centre, WormServer.ROAR, 3.0F, 0.85F);
            Impact.quake(level, centre, 40.0, 0.8F, 18);
            ShipStrikes.sphere(player, centre, radius, damage);
            List<LivingEntity> struck = PikaMoves.foes(player, centre.m_82520_(0, 1.0, 0), radius);
            for (LivingEntity body : struck) {
                MaguMoves.hurt(player, body, damage);
                Vec3 out = flatAway(centre, body);
                body.m_20256_(new Vec3(out.f_82479_ * 0.35, 1.25, out.f_82481_ * 0.35));
                body.f_19864_ = true;
            }
            List<LivingEntity> near = new ArrayList<>();
            for (LivingEntity body : struck) {
                if (body.m_20182_().m_82554_(centre) <= swallow + body.m_20205_() * 0.5) {
                    near.add(body);
                }
            }
            WormBelly.swallow(player, centre.m_82520_(0, 1.0, 0), near);
            // the eruption's black lightning, thrown out of it
            for (int k = 0; k < 5; k++) {
                double a = k * Math.PI * 2.0 / 5 + level.m_213780_().m_188500_() * 0.6;
                double r = radius * (0.4 + 0.5 * level.m_213780_().m_188500_());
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

    // ------------------------------------------------------------------------------------------------------ B (form): Abyssal Ambush

    /** Into the ground; up under the spot the crosshair is on (32 blocks at most), its whirlpool dragging all in; then out, maw first. */
    static void ambush(ServerPlayer player, State s, long now) {
        dive(player, s, now, groundAt(player, AMBUSH_RANGE));
    }

    /** Under the ground, under the whirlpool's spot (where it fits; else where it is), and the whirlpool opening there. */
    static void surfaceUnder(ServerPlayer player, State s) {
        ServerLevel level = (ServerLevel) player.m_9236_();
        cool(player, WormKit.AMBUSH, AMBUSH_COOL);
        Vec3 to = s.pit;
        Vec3 fit = null;
        for (int up = 0; up <= 3 && fit == null; up++) {
            Vec3 at = to.m_82520_(0, up, 0);
            if (level.m_45756_(player, player.m_20191_().m_82386_(at.f_82479_ - player.m_20185_(), at.f_82480_ - player.m_20186_(),
                at.f_82481_ - player.m_20189_()))) {
                fit = at;
            }
        }
        if (fit != null) {
            player.m_6021_(fit.f_82479_, fit.f_82480_, fit.f_82481_);
        } else {
            Vec3 g = MaguMoves.ground(level, player.m_20182_().m_82520_(0, 1.0, 0), 1.5, 3.0);
            s.pit = g != null ? g : player.m_20182_();
        }
        s.pitFrom = player.m_9236_().m_46467_();
        WormServer.hold(player, AMBUSH_PULL + 2);
        fx(player, PIT, ++seeds, s.pit, Vec3.f_82478_, AMBUSH_PULL, 0, 0, AMBUSH_RADIUS, AMBUSH_PULL + 14);
        ItoMoves.sound(player, s.pit, WormServer.DIG_SOUND, 3.0F, 0.45F);
        ItoMoves.sound(player, s.pit, WormServer.SUCK, 2.6F, 0.55F);
    }

    /** The whirlpool's pull, a tick of it: everyone on it dragged round and in to its pit; then the eruption out of its middle. */
    static void pitTick(ServerPlayer player, State s, long now) {
        long t = now - s.pitFrom;
        Vec3 c = s.pit;
        if (t >= AMBUSH_PULL) {
            erupt(player, s, now, AMBUSH_BURST, AMBUSH_DAMAGE, 3.0);
            return;
        }
        WormServer.hold(player, 3);
        for (LivingEntity body : PikaMoves.foes(player, c.m_82520_(0, 1.0, 0), AMBUSH_RADIUS)) {
            Vec3 p = body.m_20182_().m_82546_(c);
            double d = Math.sqrt(p.f_82479_ * p.f_82479_ + p.f_82481_ * p.f_82481_);
            if (d > AMBUSH_RADIUS || Math.abs(p.f_82480_) > 5.0 || WormBelly.swallowed(body)) {
                continue;
            }
            Vec3 v = body.m_20184_();
            if (d < 1.2) {
                body.m_20256_(new Vec3(v.f_82479_ * 0.2, Math.min(v.f_82480_, 0.0), v.f_82481_ * 0.2));
            } else {
                double inX = -p.f_82479_ / d;
                double inZ = -p.f_82481_ / d;
                double pace = 0.16 + 0.22 * (1.0 - d / AMBUSH_RADIUS);
                // round and in, as sand runs into a pit
                body.m_20256_(new Vec3(inX * pace - inZ * pace * 0.6, Math.min(v.f_82480_, 0.0), inZ * pace + inX * pace * 0.6));
            }
            body.f_19864_ = true;
            body.f_19789_ = 0.0F;
            body.m_7292_(new MobEffectInstance(MobEffects.f_19597_, 4, 3, false, false, false));
        }
        if (t % 8 == 0) {
            ItoMoves.sound(player, c, WormServer.SUCK, 2.2F, 0.5F + 0.04F * (t / 8));
        }
        if (t % 6 == 0) {
            Impact.quake((ServerLevel) player.m_9236_(), c, 24.0, 0.25F, 8);
        }
        forgotten(player, t);
    }

    // ------------------------------------------------------------------------------------------------------ V (form): Cataclysmic Body Slam

    /**
     * Rear up and coil for a second (its clip entered at the coil), black and crimson lightning gathering on the body; the slam (15
     * round, a stun of two seconds); the tail's sweep (whoever still stands thrown 20 blocks).
     */
    static void bodySlam(ServerPlayer player, State s, long now) {
        if (!ready(player, WormKit.SLAM) || s.devourFrom >= 0 || s.diveFrom >= 0) {
            return;
        }
        int slamAt = WormForm.SLAM_AT - SLAM_FROM;
        int sweepAt = WormForm.SWEEP_AT - SLAM_FROM;
        cool(player, WormKit.SLAM, SLAM_COOL);
        s.busyUntil = now + WormForm.TICKS[WormForm.BODY_SLAM] - SLAM_FROM - 14;
        WormServer.clip(player, WormForm.BODY_SLAM, SLAM_FROM);
        WormServer.hold(player, sweepAt + 4);
        ItoMoves.sound(player, player.m_20182_(), WormServer.ROAR, 2.6F, 0.75F);
        ServerLevel level = (ServerLevel) player.m_9236_();
        // the coil: lightning about the body, more and more of it
        for (int t = 1; t < slamAt; t += Math.max(1, 4 - t / 8)) {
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
        later(player, 6, () -> Impact.quake(level, player.m_20182_(), 24.0, 0.25F, 14));
        later(player, 18, () -> Impact.quake(level, player.m_20182_(), 28.0, 0.4F, 12));
        later(player, slamAt, () -> {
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
        // the tail's whip across behind it (body_slam's tail whips to the right), then the gust of it all round
        later(player, sweepAt - 4, () -> fx(player, LASH, 1, player.m_20182_(), MaguMoves.flat(player), -1.0, 0, 0, 0, 26));
        later(player, sweepAt, () -> {
            Vec3 centre = player.m_20182_();
            fx(player, GUST, 0, centre, Vec3.f_82478_, 0, 0, 0, SLAM_RADIUS, 18);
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
        if (com.hexhaki.piece.boss.BossGuard.immovable(body)) {
            return; // a boss is never stunned
        }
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
            diveTick(player, s, now);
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
