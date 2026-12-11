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

import com.hexhaki.fruit.Fruit;
import com.hexhaki.fruit.FruitData;
import com.hexhaki.fruit.FruitServer;
import com.hexhaki.fruit.FruitUtil;
import com.hexhaki.piece.soru.HomieTalk;
import com.hexhaki.piece.soru.SoruRules;
import com.hexhaki.piece.soru.SoruSounds;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingFallEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * 5.2.8: the Soru Soru no Mi's moves (the owner's input/soru spec; server/SoruKit). The server decides every blow, the homies' state (calm
 * or their attack models, synced in the fruit's view: soru/SoruRules.pack) and the souls (kept with the player's persisted data: they
 * survive death and relogging); every client draws it all from the view and small messages (S2CUoFx kinds 520 to 523:
 * client/soru/SoruFx). The Conqueror's lightning out of every blow (POINT ONE). Each move clears its own player animation the tick it ends
 * (the owner: "There must be absolutely no delay between the ability ending and its animation ending").
 */
@Mod.EventBusSubscriber(modid = "hexhaki")
public final class SoruMoves {
    /** M1's fire: user; bx 1 on (ticks the longest), 0 off. */
    public static final int BEAM = 520;
    /** The right click's barrage: user; bx BARRAGE_GRAB (ticks the move), BARRAGE_BOLT (id the foe, -1 none; x, y, z where it strikes, a
     * where it left: Zeus's mouth as the server reckons it), BARRAGE_END. */
    public static final int BARRAGE = 521;
    public static final int BARRAGE_GRAB = 0;
    public static final int BARRAGE_BOLT = 1;
    public static final int BARRAGE_END = 2;
    /** Soul Pocus: user; id the body; bx POCUS_SEIZE (ticks the grab), POCUS_PULL (ticks the pull), POCUS_SNAP (the soul slipped back),
     * POCUS_TAKEN (x, y, z where the soul leaves the body, ticks its flight home), POCUS_MISS (the hand closed on nothing). */
    public static final int POCUS = 522;
    public static final int POCUS_SEIZE = 0;
    public static final int POCUS_PULL = 1;
    public static final int POCUS_SNAP = 2;
    public static final int POCUS_TAKEN = 3;
    public static final int POCUS_MISS = 4;
    /** A homie's own strike: user; id the foe; bx STRIKE_PROMETHEUS or STRIKE_ZEUS; x, y, z the foe's middle; ticks the lunge. */
    public static final int STRIKE = 523;
    public static final int STRIKE_PROMETHEUS = 0;
    public static final int STRIKE_ZEUS = 1;

    /** 5.2.9, Heavenly Fire: user; bx HEAVEN_RISE (ticks to the throw), HEAVEN_THROW (x, y, z where he lands, a where he leaves, ticks his
     * flight), HEAVEN_BOOM (x, y, z the blast, size the bomb's), HEAVEN_STOP (broken off before the throw). */
    public static final int HEAVENLY = 524;
    public static final int HEAVEN_RISE = 0;
    public static final int HEAVEN_THROW = 1;
    public static final int HEAVEN_BOOM = 2;
    public static final int HEAVEN_STOP = 3;
    /** 5.3.1, Heavenly Feuer Blitz: user; bx BLITZ_START (x, y, z the storm's foot, ticks the whole move), BLITZ_BOLT (x, y, z where it
     * strikes, id the foe or -1), BLITZ_END (both homies home, calm). */
    public static final int BLITZ = 525;
    public static final int BLITZ_START = 0;
    public static final int BLITZ_BOLT = 1;
    public static final int BLITZ_END = 2;
    /** 5.3.3, Zeus's storm while ridden (BARRAGE's kind): a bolt from Zeus under the rider (where he is drawn) to x, y, z; id the foe or -1. */
    public static final int BARRAGE_RIDE_BOLT = 3;
    /** Conquest of the Sea (Napoleon's, server/ConquestServer): id the vortex; bx CONQUEST_GO (x, y, z where it leaves the blade, a its
     * way, size its girth, ticks its life: its point bores on and it unwinds as soru/ConquestRules says), CONQUEST_END (gone now: its
     * owner gone). */
    public static final int CONQUEST = 526;
    public static final int CONQUEST_GO = 0;
    public static final int CONQUEST_END = 3;
    /** 5.3.5, Ikoku Sovereignty (server/IkokuServer): id the move; bx IKOKU_START (a.x Napoleon's dye, size where he was: soru/IkokuRules
     * FROM_*, ticks the move's), IKOKU_WAVE (x, y, z the shockwave's middle, a its way, size its width, ticks its life), IKOKU_HIT (x, y, z
     * the middle of one it cut, size their height), IKOKU_STOP (x, y, z where the shockwave broke on a wall, or its thrower gone), IKOKU_END
     * (the move broken off: Napoleon back where he was at once). */
    public static final int IKOKU = 527;
    public static final int IKOKU_START = 0;
    public static final int IKOKU_WAVE = 1;
    public static final int IKOKU_HIT = 2;
    public static final int IKOKU_STOP = 3;
    public static final int IKOKU_END = 4;
    /** 5.3.6, Maser Cannon (server/MaserServer): id the move; bx MASER_START (a.x Napoleon's dye, size where he was: soru/IkokuRules
     * FROM_*, ticks the move's), MASER_BEAM (x, y, z his point, a the beam's way, size how far it strikes, ticks since it left: every other
     * tick while it pours), MASER_IMPACT (x, y, z where it struck, size the blast's radius), MASER_DONE (it stopped pouring: the homies
     * home at once), MASER_END (the move broken off: Napoleon back where he was, the homies home, the beam gone at once). */
    public static final int MASER = 528;
    public static final int MASER_START = 0;
    public static final int MASER_BEAM = 1;
    public static final int MASER_IMPACT = 2;
    public static final int MASER_DONE = 3;
    public static final int MASER_END = 4;
    /** 5.3.7, the Block Homies (server/BlockHomieServer): id the homie; bx INFUSE_GIVE (x, y, z the block's middle, a where the soul
     * leaves the sword, ticks its flight), INFUSE_GONE (user the homie; x, y, z where its soul leaves it, ticks its rise). */
    public static final int INFUSE = 529;
    public static final int INFUSE_GIVE = 0;
    public static final int INFUSE_GONE = 1;

    /** Where the souls are kept (ProfileServer.root: Forge's persisted player data, copied over on respawn). */
    static final String SOULS = "SoruSouls";

    static final class State {
        int prometheus = SoruRules.CALM;
        int zeus = SoruRules.CALM;
        int sent = -1;
        /** The move going on (null: none): a Beam, Barrage or Pocus. */
        Object move;
        Strike strike;
        long graceUntil = Long.MIN_VALUE / 4;
        long nextWeigh = Long.MIN_VALUE / 4;
        /** 5.2.9: Prometheus on his way home after Heavenly Fire (no strike of his own till then). */
        long homeUntil = Long.MIN_VALUE / 4;
        /** 5.3.0: riding Zeus (Thundercloud Rider; null: not). Not a move of its own: Prometheus's moves and Soul Pocus go on from it. */
        Ride ride;
        /** 5.3.3: who struck at the player and when (the homies defend them: {@link #threat}), the last idle strike's weighing, and which
         * homie struck last (they take turns defending). */
        final Map<LivingEntity, Long> threats = new java.util.WeakHashMap<>();
        long nextIdle = Long.MIN_VALUE / 4;
        boolean lastPrometheus;
    }

    /** 5.3.0: Thundercloud Rider going on: since when, and the flight the player had before it (given back after). */
    static final class Ride {
        final long since;
        final boolean hadMayfly;
        final float oldSpeed;
        /** 5.3.3: Zeus's storm (right click while ridden): since when (-1: none), and when his next bolt falls. */
        long storm = -1;
        long nextBolt;

        Ride(long since, boolean hadMayfly, float oldSpeed) {
            this.since = since;
            this.hadMayfly = hadMayfly;
            this.oldSpeed = oldSpeed;
        }
    }

    /** The player data's mark while Zeus carries the player: a crash with it on gives the flight back at the next login. */
    static final String RIDE_MARK = "HexPieceSoruRide";
    /** No fall damage on the first landing after getting off, for this long at most (ticks). */
    static final int RIDE_SOFT = 600;
    private static final Map<UUID, Long> SOFT = new HashMap<>();

    private static final Map<UUID, State> STATES = new HashMap<>();

    private SoruMoves() {
    }

    static State state(ServerPlayer player) {
        return STATES.computeIfAbsent(player.m_20148_(), k -> new State());
    }

    static long now(ServerPlayer player) {
        return player.m_9236_().m_46467_();
    }

    /** 5.3.3: whether a move of the fruit is under way for the player (its clip playing). */
    static boolean moving(ServerPlayer player) {
        State s = STATES.get(player.m_20148_());
        return s != null && s.move != null;
    }

    /** 5.3.5: whether Ikoku Sovereignty (5.3.6: or Maser Cannon) is under way for the player (Napoleon's blade fights with nothing else
     * meanwhile). */
    static boolean ikoku(ServerPlayer player) {
        State s = STATES.get(player.m_20148_());
        return s != null && (s.move instanceof IkokuServer.Ikoku || s.move instanceof MaserServer.Maser);
    }

    static void fx(ServerPlayer player, int kind, int id, Vec3 at, Vec3 a, double bx, double size, int ticks) {
        ItoMoves.fx(player, kind, id, at, a, bx, 0, size, ticks);
    }

    /** Whether the homies are out: the fruit's, in fruit mode, the powers on, alive and out of the sea (the owner: "only on fruit mode"). */
    static boolean out(ServerPlayer player) {
        return FruitData.owns(player, Fruit.SORU) && player.m_6084_() && !player.m_5833_() && !Powers.off(player)
            && !StyleServer.inCombat(player) && !FruitServer.inSea(player);
    }

    // ------------------------------------------------------------------------------------------------------ the souls

    public static int souls(ServerPlayer player) {
        return SoruRules.clamp(ProfileServer.root(player).m_128451_(SOULS));
    }

    static void souls(ServerPlayer player, int souls) {
        ProfileServer.root(player).m_128405_(SOULS, SoruRules.clamp(souls));
        FruitServer.sync(player);
    }

    /** One soul more (none past a full bar). */
    static void gain(ServerPlayer player) {
        souls(player, SoruRules.gained(souls(player)));
    }

    /** Pays {@code cost} souls: false (nothing taken) when there are too few (the moves that spend them: next versions). */
    static boolean pay(ServerPlayer player, int cost) {
        int have = souls(player);
        if (!SoruRules.affords(have, cost)) {
            return false;
        }
        souls(player, SoruRules.spent(have, cost));
        return true;
    }

    /** The fruit lost: its souls go with it. */
    static void clearSouls(ServerPlayer player) {
        ProfileServer.root(player).m_128473_(SOULS);
    }

    static void view(ServerPlayer player, CompoundTag tag) {
        State s = STATES.get(player.m_20148_());
        tag.m_128405_("soruSouls", souls(player));
        tag.m_128405_("soruHomies", packed(player, s));
    }

    static int packed(ServerPlayer player, State s) {
        return SoruRules.pack(s == null ? SoruRules.CALM : s.prometheus, s == null ? SoruRules.CALM : s.zeus, out(player),
            s != null && s.ride != null);
    }

    /** A homie into its attack model or out of it (the owner: "Automatically switch to the corresponding attack model immediately before
     * executing any offensive ability ... When an attack ends or is cancelled, immediately restore the normal model"), told at once. */
    static void rage(ServerPlayer player, State s, boolean prometheus, boolean angry) {
        int to = angry ? SoruRules.ENRAGED : SoruRules.CALM;
        if (prometheus) {
            s.prometheus = to;
        } else {
            s.zeus = to;
        }
        settle(player, s);
    }

    /** The homies' state told to everyone who sees the player, if it changed. */
    static void settle(ServerPlayer player, State s) {
        int packed = packed(player, s);
        if (packed != s.sent) {
            s.sent = packed;
            FruitServer.sync(player);
        }
    }

    // ------------------------------------------------------------------------------------------------------ the keys

    /**
     * 5.3.3 (the owner: "Heavenly Feuer Blitz ... It's not working ... I can't get it to work"): a key's ability number to its move
     * ({@link SoruKit#pressed}). Until 5.3.2 N was compared with BLITZ.slot(), which is -1 (the original's nine quick slots have no N:
     * N is HexPiece's own key, sent as 40), so N never started anything.
     */
    static void press(ServerPlayer player, int ability) {
        com.hexhaki.fruit.FruitMove move = SoruKit.pressed(ability);
        if (move == SoruKit.POCUS) {
            pocus(player);
        } else if (move == SoruKit.HEAVENLY) {
            heavenly(player);
        } else if (move == SoruKit.RIDER) {
            ride(player);
        } else if (move == SoruKit.BLITZ) {
            blitz(player);
        } else if (move == SoruKit.NAPOLEON) {
            NapoleonServer.x(player);
        } else if (move == SoruKit.IKOKU) {
            IkokuServer.press(player);
        } else if (move == SoruKit.MASER) {
            MaserServer.press(player);
        }
    }

    /** Whether a move can start now: the homies out, no other move of the fruit's, not riding. */
    static boolean free(ServerPlayer player, State s) {
        return out(player) && s.move == null && !player.m_20159_();
    }

    /** A move begins: a homie's own strike breaks off (the owner: "Never interrupt an active Devil Fruit ability"). */
    static void begin(ServerPlayer player, State s, Object move) {
        if (s.strike != null) {
            Strike strike = s.strike;
            s.strike = null;
            rage(player, s, strike.prometheus, false);
        }
        s.move = move;
        // 5.4.5: now and then a homie answers ("Yes mama!": server/HomieTalkServer)
        HomieTalk.Moment said = move instanceof Beam ? HomieTalk.Moment.BEAM : move instanceof Barrage ? HomieTalk.Moment.BARRAGE
            : move instanceof Pocus ? HomieTalk.Moment.POCUS : move instanceof Heavenly ? HomieTalk.Moment.HEAVENLY
            : move instanceof Blitz ? HomieTalk.Moment.BLITZ : move instanceof IkokuServer.Ikoku ? HomieTalk.Moment.IKOKU
            : move instanceof MaserServer.Maser ? HomieTalk.Moment.MASER : null;
        if (said != null) {
            HomieTalkServer.moment(player, said);
        }
    }

    static void end(ServerPlayer player, State s) {
        s.move = null;
        FruitUtil.animate(player, "__clear__", 1);
        if (s.ride != null) {
            ItoMoves.animate(player, "soru_ride"); // still riding Zeus: back to standing on him
        }
    }

    // ------------------------------------------------------------------------------------------------------ M1: Prometheus's fire

    /** M1 held down or let go (network/C2SDragon, client/soru/SoruClient). */
    public static void beam(ServerPlayer player, boolean on) {
        State s = STATES.get(player.m_20148_());
        if (!on) {
            if (s != null && s.move instanceof Beam beam) {
                beam.held = false;
            }
            return;
        }
        if (!FruitData.owns(player, Fruit.SORU)) {
            return;
        }
        s = state(player);
        if (!free(player, s) || !ItoMoves.ready(player, SoruKit.BEAM)) {
            return;
        }
        Beam beam = new Beam(now(player));
        begin(player, s, beam);
        FruitEnergy.spend(player, SoruKit.BEAM, 0);
        rage(player, s, true, true);
        ItoMoves.animate(player, "soru_beam");
        fx(player, BEAM, 0, player.m_20182_(), Vec3.f_82478_, 1, 0, SoruRules.BEAM_MAX);
        ItoMoves.sound(player, mouth(player), SoruSounds.BEAM_START, 1.6F, 1.0F);
    }

    static final class Beam {
        final long born;
        boolean held = true;

        Beam(long born) {
            this.born = born;
        }
    }

    /** Where Prometheus breathes from while he breathes (soru/SoruRules.beamHome, his mouth a little ahead of his middle). */
    static Vec3 mouth(ServerPlayer player) {
        double[] at = new double[3];
        Vec3 eye = player.m_146892_();
        SoruRules.beamHome(eye.f_82479_, eye.f_82480_, eye.f_82481_, player.m_146908_(), player.m_146909_(), at);
        Vec3 home = new Vec3(at[0], at[1], at[2]);
        return home.m_82549_(player.m_20154_().m_82490_(0.6)).m_82520_(0.0, -0.15, 0.0);
    }

    static void beamTick(ServerPlayer player, State s, Beam beam, long now) {
        long t = now - beam.born;
        boolean dry = t >= 6 && !FruitEnergy.drain(player, SoruRules.BEAM_DRAIN);
        if (!out(player) || t > SoruRules.BEAM_MAX || !beam.held && t >= SoruRules.BEAM_LEAST || dry) {
            beamEnd(player, s);
            return;
        }
        if (t >= 6 && (t - 6) % SoruRules.BEAM_EVERY == 0) {
            burn(player);
        }
        if (t >= 20 && (t - 20) % 40 == 0) {
            ItoMoves.sound(player, mouth(player), SoruSounds.BEAM_LOOP, 1.4F, 1.0F); // his roar held while he burns
        }
    }

    static void beamEnd(ServerPlayer player, State s) {
        end(player, s);
        fx(player, BEAM, 0, player.m_20182_(), Vec3.f_82478_, 0, 0, 0);
        rage(player, s, true, false);
        FruitData.cooldown(player, SoruKit.BEAM.cooldown(), SoruRules.BEAM_COOL);
        FruitServer.sync(player);
    }

    /** One burn along the beam: from his mouth to where the player aims (the first wall stops it). */
    static void burn(ServerPlayer player) {
        ServerLevel level = (ServerLevel) player.m_9236_();
        Vec3 from = mouth(player);
        Vec3 aim = UoMoves.aimed(player, SoruRules.BEAM_RANGE + 4.0).m_82546_(from);
        Vec3 way = aim.m_82556_() < 1.0E-6 ? player.m_20154_() : aim.m_82541_();
        Vec3 to = from.m_82549_(way.m_82490_(SoruRules.BEAM_RANGE));
        BlockHitResult wall = level.m_45547_(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
        boolean blocked = wall.m_6662_() == HitResult.Type.BLOCK;
        double reach = blocked ? wall.m_82450_().m_82554_(from) : SoruRules.BEAM_RANGE;
        AABB box = UoMoves.box(from, from.m_82549_(way.m_82490_(reach))).m_82400_(SoruRules.BEAM_WIDTH + 1.0);
        ShipStrikes.line(player, from, from.m_82549_(way.m_82490_(reach)), SoruRules.BEAM_WIDTH, SoruRules.BEAM_HURT); // 5.4.0: on a hull
        boolean struck = false;
        for (LivingEntity body : level.m_6443_(LivingEntity.class, box, e -> e != player && e.m_6084_() && !e.m_5833_()
            && FruitUtil.foe(player, e))) {
            Vec3 rel = StyleCombat.middle(body).m_82546_(from);
            double along = rel.m_82526_(way);
            if (along < 0.0 || along > reach) {
                continue;
            }
            double off = rel.m_82546_(way.m_82490_(along)).m_82553_();
            if (off <= SoruRules.BEAM_WIDTH + body.m_20205_() * 0.5) {
                if (MaguMoves.hurt(player, body, ItoMoves.coated(player) ? SoruRules.BEAM_HURT * 1.25F : SoruRules.BEAM_HURT)) {
                    body.m_20254_(SoruRules.BEAM_FIRE);
                }
                ItoMoves.lightning(player, StyleCombat.middle(body)); // POINT ONE
                struck = true;
            }
        }
        if (!struck && blocked) {
            ItoMoves.lightning(player, wall.m_82450_()); // the Conqueror's lightning where the fire strikes
        }
    }

    // ------------------------------------------------------------------------------------------------------ the right click: Zeus

    static void barrage(ServerPlayer player) {
        State s = state(player);
        if (weaponFirst(player)) {
            return; // 5.3.2 / 5.3.3: the weapon's right click, never Zeus's
        }
        BlockHitResult aimed = homieGesture(player);
        if (aimed != null) {
            // 5.4.5: sneaking at a block is the Block Homies' gesture (server/BlockHomieServer.gesture), never Zeus's; 5.4.8: with an
            // empty hand this click is the only word of it (the original's fruit keys keep it from Minecraft), so it gives the soul here
            BlockHomieServer.infuse(player, aimed.m_82425_());
            return;
        }
        if (s.ride != null) {
            rideStorm(player, s); // 5.3.3: Zeus is under the feet: his storm instead
            return;
        }
        if (!free(player, s) || !ItoMoves.ready(player, SoruKit.BARRAGE)) {
            return;
        }
        Barrage barrage = new Barrage(now(player));
        begin(player, s, barrage);
        ItoMoves.cool(player, SoruKit.BARRAGE, SoruRules.BARRAGE_COOL);
        rage(player, s, false, true);
        ItoMoves.animate(player, "soru_point");
        fx(player, BARRAGE, 0, player.m_20182_(), Vec3.f_82478_, BARRAGE_GRAB, 0, SoruRules.BARRAGE_LENGTH);
        ItoMoves.sound(player, player.m_146892_(), SoruSounds.GRAB_ZEUS, 1.0F, 1.0F);
    }

    /**
     * 5.3.2 (the owner's spec: "When Napoleon is actively held in weapon form, his M1 and M2 attacks take priority over Prometheus and
     * Zeus") and 5.3.3 (the owner: "If the user is holding Napoleon or another sword that takes priority in the M2 ... the right click is
     * cancelled, and only the sword keeps doing what it's doing, and the Zeus thing does not happen"): Napoleon in the hand or turning,
     * any blade (a katana, a saber, a Kanabo, Yoru) or a gun in the main hand: the right click is the weapon's, never Zeus's.
     */
    static boolean weaponFirst(ServerPlayer player) {
        net.minecraft.world.item.ItemStack held = player.m_21205_();
        return NapoleonServer.inHand(player) || com.hexhaki.piece.sword.NapoleonItem.is(held)
            || com.hexhaki.piece.sword.KatanaItem.of(held) != null || com.hexhaki.piece.gun.GunItem.of(held) != null;
    }

    // ------------------------------------------------------------------------------------------------------ riding: Zeus's storm

    /**
     * 5.3.3 (the owner: "in the B mode of Thundercloud Rider ... he doesn't do anything while he's flying in this mode ... a tap right
     * click turns him into the dark variant, and he starts shooting lightning everywhere, not repeatedly, just occasionally, from place to
     * place. If it hits someone, it does damage ... Something simple ... it lasts about 15 seconds and goes on cooldown"): while ridden,
     * a tap of the right click turns Zeus into his black thundercloud for {@link SoruRules#STORM_LENGTH} ticks; now and then
     * ({@link SoruRules#stormGap}) he throws a deep-purple bolt at a foe near, or at the ground somewhere around; it cools down once over.
     */
    static void rideStorm(ServerPlayer player, State s) {
        Ride ride = s.ride;
        if (ride == null || ride.storm >= 0 || !out(player) || !ItoMoves.ready(player, SoruKit.RIDE_STORM)) {
            return;
        }
        long now = now(player);
        ride.storm = now;
        ride.nextBolt = now + SoruRules.STORM_FIRST;
        FruitEnergy.spend(player, SoruKit.RIDE_STORM, SoruRules.STORM_COOL);
        rage(player, s, false, true);
        ItoMoves.sound(player, player.m_20182_(), SoruSounds.STORM_ON, 1.0F, 1.0F);
        HomieTalkServer.moment(player, HomieTalk.Moment.STORM);
    }

    static void stormTick(ServerPlayer player, State s, Ride ride, long now) {
        if (ride.storm < 0) {
            return;
        }
        if (now - ride.storm >= SoruRules.STORM_LENGTH) {
            stormEnd(player, s, ride);
            return;
        }
        if (now >= ride.nextBolt) {
            ride.nextBolt = now + SoruRules.stormGap(player.m_217043_().m_188500_());
            stormBolt(player, s);
        }
    }

    /** One of Zeus's bolts from under the rider: at a foe in reach he can see (most often), else at the ground somewhere around. */
    static void stormBolt(ServerPlayer player, State s) {
        Vec3 from = player.m_20182_().m_82520_(0.0, -SoruRules.rideDrop(1.0) * 0.5, 0.0);
        List<LivingEntity> foes = new ArrayList<>();
        for (LivingEntity body : PikaMoves.foes(player, player.m_20182_(), SoruRules.STORM_RANGE)) {
            if (player.m_142582_(body) && !taking(s, body)) {
                foes.add(body);
            }
        }
        net.minecraft.util.RandomSource random = player.m_217043_();
        if (!foes.isEmpty() && random.m_188500_() < SoruRules.STORM_FOE_CHANCE) {
            LivingEntity body = foes.get(random.m_188503_(foes.size()));
            Vec3 at = StyleCombat.middle(body);
            fx(player, BARRAGE, body.m_19879_(), at, from, BARRAGE_RIDE_BOLT, 1.0, 0);
            MaguMoves.hurt(player, body, ItoMoves.coated(player) ? SoruRules.STORM_HURT * 1.25F : SoruRules.STORM_HURT);
            ItoMoves.lightning(player, at); // POINT ONE
            ItoMoves.sounds(player, at, SoruSounds.BOLT, 1.0F, 0.85F + 0.3F * random.m_188501_(), 2, 3);
            return;
        }
        double angle = random.m_188500_() * Math.PI * 2.0;
        double far = SoruRules.STORM_SPOT_NEAR + (SoruRules.STORM_SPOT_FAR - SoruRules.STORM_SPOT_NEAR) * random.m_188500_();
        Vec3 spot = ground(player.m_9236_(), player.m_20182_().m_82520_(Math.cos(angle) * far, -2.0, Math.sin(angle) * far));
        fx(player, BARRAGE, -1, spot, from, BARRAGE_RIDE_BOLT, 1.0, 0);
        ItoMoves.lightning(player, spot);
        ItoMoves.sounds(player, spot, SoruSounds.BOLT, 1.0F, 0.85F + 0.3F * random.m_188501_(), 2, 3);
    }

    /** The storm over (its time up, or the ride over): Zeus white again, the move cooling. */
    static void stormEnd(ServerPlayer player, State s, Ride ride) {
        if (ride.storm < 0) {
            return;
        }
        ride.storm = -1;
        rage(player, s, false, false);
        FruitData.cooldown(player, SoruKit.RIDE_STORM.cooldown(), SoruRules.STORM_COOL);
        FruitServer.sync(player);
    }

    static final class Barrage {
        final long born;
        final List<LivingEntity> stunned = new ArrayList<>();

        Barrage(long born) {
            this.born = born;
        }
    }

    /**
     * The block a right click gives a soul to, or null when it is no Block Homie's infusion: sneaking, the gesture's hand, a block within
     * reach in sight (Minecraft's own reach: 4.5 blocks, 5 in creative).
     */
    static BlockHitResult homieGesture(ServerPlayer player) {
        if (!BlockHomieServer.gesture(player)) {
            return null;
        }
        Vec3 eye = player.m_146892_();
        Vec3 to = eye.m_82549_(player.m_20154_().m_82490_(player.m_7500_() ? 5.0 : 4.5));
        BlockHitResult hit = player.m_9236_().m_45547_(new ClipContext(eye, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
        return hit.m_6662_() == HitResult.Type.BLOCK ? hit : null;
    }

    /** Where Zeus is held out (soru/SoruRules.HELD_*): ahead of the eyes, out to the left. */
    static Vec3 held(ServerPlayer player) {
        Vec3 look = player.m_20154_();
        Vec3 flat = new Vec3(look.f_82479_, 0.0, look.f_82481_);
        Vec3 left = flat.m_82556_() < 1.0E-6 ? Vec3.f_82478_ : new Vec3(flat.f_82481_, 0.0, -flat.f_82479_).m_82541_();
        return player.m_146892_().m_82549_(look.m_82490_(SoruRules.HELD_AHEAD)).m_82549_(left.m_82490_(SoruRules.HELD_LEFT))
            .m_82520_(0.0, SoruRules.HELD_UP, 0.0);
    }

    static void barrageTick(ServerPlayer player, State s, Barrage barrage, long now) {
        long t = now - barrage.born;
        if (!out(player) || t >= SoruRules.BARRAGE_LENGTH) {
            barrageEnd(player, s);
            return;
        }
        for (int k = 0; k < SoruRules.BOLT_TICKS.length; k++) {
            if (t == SoruRules.BOLT_TICKS[k]) {
                bolt(player, barrage, k);
            }
        }
    }

    static void barrageEnd(ServerPlayer player, State s) {
        end(player, s);
        fx(player, BARRAGE, 0, player.m_20182_(), Vec3.f_82478_, BARRAGE_END, 0, 0);
        rage(player, s, false, false);
    }

    /** The foes Zeus can strike: in front within the barrage's reach and cone, seen, the nearest to the aim first. */
    static List<LivingEntity> targets(ServerPlayer player, Vec3 from) {
        Vec3 look = player.m_20154_();
        double cos = Math.cos(Math.toRadians(SoruRules.BARRAGE_CONE));
        List<LivingEntity> out = new ArrayList<>();
        for (LivingEntity body : PikaMoves.foes(player, player.m_146892_(), SoruRules.BARRAGE_RANGE)) {
            Vec3 d = StyleCombat.middle(body).m_82546_(player.m_146892_());
            double l = d.m_82553_();
            if (l > 1.0E-3 && d.m_82526_(look) / l >= cos && player.m_142582_(body)) {
                out.add(body);
            }
        }
        out.sort((a, b) -> Double.compare(angle(player, a), angle(player, b)));
        while (out.size() > SoruRules.BARRAGE_MOST) {
            out.remove(out.size() - 1);
        }
        return out;
    }

    static double angle(ServerPlayer player, LivingEntity body) {
        Vec3 d = StyleCombat.middle(body).m_82546_(player.m_146892_());
        double l = d.m_82553_();
        return l < 1.0E-3 ? 0.0 : -d.m_82526_(player.m_20154_()) / l;
    }

    /** Bolt {@code k}: each foe in turn (one foe takes them all), at the aim if there is none. */
    static void bolt(ServerPlayer player, Barrage barrage, int k) {
        Vec3 from = held(player);
        List<LivingEntity> foes = targets(player, from);
        if (foes.isEmpty()) {
            Vec3 at = ItoMoves.looked(player, SoruRules.BARRAGE_RANGE);
            fx(player, BARRAGE, -1, at, from, BARRAGE_BOLT, 1.0, 0);
            ItoMoves.lightning(player, at);
            ItoMoves.sounds(player, at, SoruSounds.BOLT, 1.0F, 1.0F, 2, 3);
            return;
        }
        LivingEntity body = foes.get(k % foes.size());
        Vec3 at = StyleCombat.middle(body);
        fx(player, BARRAGE, body.m_19879_(), at, from, BARRAGE_BOLT, 1.0, 0);
        if (MaguMoves.hurt(player, body, ItoMoves.coated(player) ? SoruRules.BOLT_HURT * 1.25F : SoruRules.BOLT_HURT)
            && !barrage.stunned.contains(body)) {
            barrage.stunned.add(body);
            PhoenixMoves.stun(body, SoruRules.BOLT_STUN);
        }
        ItoMoves.lightning(player, at); // POINT ONE
        ItoMoves.sounds(player, at, SoruSounds.BOLT, 1.0F, 0.9F + 0.05F * k, 2, 3);
    }

    // ------------------------------------------------------------------------------------------------------ Z: Soul Pocus

    static void pocus(ServerPlayer player) {
        State s = state(player);
        if (!free(player, s) || !ItoMoves.ready(player, SoruKit.POCUS)) {
            return;
        }
        LivingEntity target = grabbed(player);
        if (target == null) {
            // the hand closes on nothing: a short wait, nothing spent
            ItoMoves.animate(player, "soru_grab");
            fx(player, POCUS, -1, player.m_20182_(), Vec3.f_82478_, POCUS_MISS, 0, SoruRules.POCUS_GRAB);
            FruitData.cooldown(player, SoruKit.POCUS.cooldown(), SoruRules.POCUS_COOL_MISSED);
            FruitServer.sync(player);
            ItoMoves.later(player, SoruRules.POCUS_GRAB, () -> {
                if (s.move == null) {
                    FruitUtil.animate(player, "__clear__", 1);
                }
            });
            return;
        }
        Pocus pocus = new Pocus(target, now(player));
        begin(player, s, pocus);
        FruitEnergy.spend(player, SoruKit.POCUS, 0);
        ItoMoves.animate(player, "soru_grab");
        fx(player, POCUS, target.m_19879_(), StyleCombat.middle(target), Vec3.f_82478_, POCUS_SEIZE, 0, SoruRules.POCUS_GRAB);
        ItoMoves.sound(player, target.m_146892_(), SoruSounds.SEIZE, 1.0F, 1.0F);
        hold(target);
    }

    /** Whoever the hand closes on: the nearest foe within {@link SoruRules#POCUS_REACH} blocks, the ones in front first. */
    static LivingEntity grabbed(ServerPlayer player) {
        Vec3 middle = StyleCombat.middle(player);
        Vec3 look = FruitUtil.flat(player.m_20154_());
        LivingEntity best = null;
        double bestScore = Double.MAX_VALUE;
        for (LivingEntity body : PikaMoves.foes(player, middle, SoruRules.POCUS_REACH + 1.0)) {
            Vec3 d = StyleCombat.middle(body).m_82546_(middle);
            double reach = d.m_82553_() - body.m_20205_() * 0.5;
            if (reach > SoruRules.POCUS_REACH) {
                continue;
            }
            Vec3 f = new Vec3(d.f_82479_, 0.0, d.f_82481_);
            double ahead = f.m_82556_() < 1.0E-6 ? 1.0 : f.m_82541_().m_82526_(look);
            double score = reach - ahead * 1.5;
            if (score < bestScore) {
                bestScore = score;
                best = body;
            }
        }
        return best;
    }

    static final class Pocus {
        final LivingEntity target;
        final long born;
        final int pull;
        boolean pulling;

        Pocus(LivingEntity target, long born) {
            this.target = target;
            this.born = born;
            this.pull = SoruRules.pull(target instanceof net.minecraft.world.entity.player.Player);
        }
    }

    /** Slow and blind while the soul comes (the owner: "slowness 5 and blindness (only while extracting)"), refreshed. */
    static void hold(LivingEntity target) {
        target.m_7292_(new MobEffectInstance(MobEffects.f_19597_, 15, 4, false, false, true));
        target.m_7292_(new MobEffectInstance(MobEffects.f_19610_, 30, 0, false, false, true));
    }

    static void unhold(LivingEntity target) {
        target.m_21195_(MobEffects.f_19597_);
        target.m_21195_(MobEffects.f_19610_);
    }

    static void pocusTick(ServerPlayer player, State s, Pocus pocus, long now) {
        long t = now - pocus.born;
        LivingEntity target = pocus.target;
        if (!out(player)) {
            pocusEnd(player, s, pocus, SoruRules.POCUS_COOL_SNAPPED, true);
            return;
        }
        if (!target.m_6084_() || target.m_213877_() || target.m_9236_() != player.m_9236_()) {
            // gone some other way (killed, unloaded, through a portal): nothing to take
            pocusEnd(player, s, pocus, SoruRules.POCUS_COOL, true);
            return;
        }
        if (StyleCombat.middle(target).m_82554_(StyleCombat.middle(player)) > SoruRules.POCUS_BREAK) {
            snap(player, s, pocus);
            return;
        }
        if (t % 10 == 0) {
            hold(target);
        }
        if (!pocus.pulling && t >= SoruRules.POCUS_GRAB) {
            pocus.pulling = true;
            s.graceUntil = now + SoruRules.POCUS_GRACE; // the owner: "1 second of pure immortality for the user"
            ItoMoves.animate(player, "soru_pull");
            fx(player, POCUS, target.m_19879_(), StyleCombat.middle(target), Vec3.f_82478_, POCUS_PULL, 0, pocus.pull);
            ItoMoves.sound(player, target.m_146892_(), SoruSounds.PULL, 1.2F, 1.0F);
        }
        if (pocus.pulling && t > SoruRules.POCUS_GRAB && (t - SoruRules.POCUS_GRAB) % 40 == 0) {
            // rising over the whole pull (5.3.7: a pull twice as long rises no higher)
            ItoMoves.sound(player, target.m_146892_(), SoruSounds.PULL, 0.8F, 0.8F + 0.8F * (t - SoruRules.POCUS_GRAB) / (float) pocus.pull);
        }
        if (pocus.pulling && t >= SoruRules.POCUS_GRAB + pocus.pull) {
            reap(player, s, pocus);
        }
    }

    /** The soul slipped back (struck, or got away): the longer cooldown. */
    static void snap(ServerPlayer player, State s, Pocus pocus) {
        ItoMoves.sound(player, pocus.target.m_146892_(), SoruSounds.SNAP, 1.2F, 1.0F);
        pocusEnd(player, s, pocus, SoruRules.POCUS_COOL_SNAPPED, true);
    }

    static void pocusEnd(ServerPlayer player, State s, Pocus pocus, int cooldown, boolean snapped) {
        end(player, s);
        s.graceUntil = Long.MIN_VALUE / 4;
        if (snapped) {
            fx(player, POCUS, pocus.target.m_19879_(), StyleCombat.middle(pocus.target), Vec3.f_82478_, POCUS_SNAP, 0, 0);
        }
        if (pocus.target.m_6084_()) {
            unhold(pocus.target);
        }
        FruitData.cooldown(player, SoruKit.POCUS.cooldown(), cooldown);
        FruitServer.sync(player);
    }

    /**
     * The soul out (the owner: "Whoever gets their soul stolen, it's an instantaneous death. No excuses whatsoever ... Just make sure that
     * they die no matter what they have or whatever resistance"): a touch of the user's first (the kill is theirs: its loot and
     * experience), then Minecraft's own /kill blow (past armour, resistance, totems and invulnerability), and if anything still held them
     * up, the death itself. The soul flies home and fills one segment (none past a full bar).
     */
    static void reap(ServerPlayer player, State s, Pocus pocus) {
        LivingEntity target = pocus.target;
        Vec3 from = StyleCombat.middle(target);
        pocusEnd(player, s, pocus, SoruRules.POCUS_COOL, false);
        fx(player, POCUS, target.m_19879_(), from, Vec3.f_82478_, POCUS_TAKEN, 0, SoruRules.POCUS_FLIGHT);
        ItoMoves.sound(player, from, SoruSounds.TAKEN, 1.4F, 1.0F);
        MaguMoves.hurt(player, target, 1.0F);
        kill(target);
        ItoMoves.lightning(player, from); // POINT ONE
        HomieTalkServer.moment(player, HomieTalk.Moment.SOUL);
        ItoMoves.later(player, SoruRules.POCUS_FLIGHT, () -> {
            if (FruitData.owns(player, Fruit.SORU)) {
                gain(player);
                ItoMoves.sound(player, StyleCombat.middle(player), SoruSounds.KEPT, 1.0F, 1.0F);
            }
        });
    }

    /** Dead, whatever they wear or drink: Minecraft's /kill blow, then the death itself if something cancelled it. */
    static void kill(LivingEntity target) {
        if (!target.m_6084_()) {
            return;
        }
        DamageSource soul = target.m_269291_().m_287172_();
        target.f_19802_ = 0;
        target.m_6469_(soul, Float.MAX_VALUE);
        if (target.m_6084_()) {
            target.m_21153_(0.0F);
            target.m_6667_(soul);
        }
    }

    /** Whether {@code player} is in Soul Pocus's first second (nothing harms them). */
    public static boolean graced(ServerPlayer player) {
        State s = STATES.get(player.m_20148_());
        return s != null && now(player) < s.graceUntil;
    }

    /**
     * Every blow at anyone: nothing reaches a Soul Pocus user in its grace; a blow from the body whose soul is coming out, at its user, lets
     * the soul slip back (the owner: "If the entity manages to hit the player ... then the soul is removed, is cancelled").
     */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void attacked(LivingAttackEvent event) {
        if (STATES.isEmpty() || !(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        State s = STATES.get(player.m_20148_());
        if (s == null) {
            return;
        }
        // 5.3.3 (the owner: the homies "are very rarely attacking entities ... that are openly attacking the user ... They should be
        // protecting the user"): whoever strikes at the player is remembered, and the homies go for them at once
        Entity attacker = event.getSource().m_7639_();
        if (attacker instanceof LivingEntity living && living != player && living.m_6084_()) {
            if (s.threats.size() < SoruRules.THREATS_MOST || s.threats.containsKey(living)) {
                s.threats.put(living, now(player));
            }
            s.nextWeigh = Math.min(s.nextWeigh, now(player));
        }
        if (now(player) < s.graceUntil) {
            event.setCanceled(true);
            return;
        }
        if (s.move instanceof Pocus pocus) {
            Entity by = event.getSource().m_7639_();
            if (by != null && by == pocus.target) {
                snap(player, s, pocus);
            }
        }
    }

    // ------------------------------------------------------------------------------------------------------ V: Heavenly Fire

    /**
     * 5.2.9 (the owner: "Prometheus flies above the player, switches to his aggressive attack model and grows into a massive, furious sun
     * ... The player launches Prometheus towards the targeted location, creating a massive fiery explosion"): the arm raised, Prometheus
     * up over the head in his attack model swelling into the sun (soru/SoruRules.heavenSwell), at {@link SoruRules#HEAVEN_THROW} hurled
     * at what the player aims at; where he lands the Dragon's bomb (its fire, its mushroom cloud, the ground left burning), every foe near
     * it burnt and thrown, the Conqueror's lightning out of the blast (UoMoves.explode: POINT ONE), the ground burning for
     * {@link SoruRules#HEAVEN_BURN} ticks. The player's part (and its pose) ends with the blast; Prometheus floats home calm and small.
     */
    static void heavenly(ServerPlayer player) {
        State s = state(player);
        if (!free(player, s) || !ItoMoves.ready(player, SoruKit.HEAVENLY)) {
            return;
        }
        Heavenly heaven = new Heavenly(now(player));
        begin(player, s, heaven);
        ItoMoves.cool(player, SoruKit.HEAVENLY, SoruRules.HEAVEN_COOL);
        rage(player, s, true, true);
        ItoMoves.animate(player, "soru_heaven");
        fx(player, HEAVENLY, 0, player.m_20182_(), Vec3.f_82478_, HEAVEN_RISE, 0, SoruRules.HEAVEN_THROW);
        ItoMoves.sound(player, heavenHome(player), SoruSounds.HEAVEN_RISE, 2.0F, 0.5F);
    }

    static final class Heavenly {
        final long born;
        /** Thrown: where from, where to, the tick he lands (0: not yet). */
        Vec3 from;
        Vec3 to;
        long lands;

        Heavenly(long born) {
            this.born = born;
        }
    }

    /** Where Prometheus hangs over his owner's head (soru/SoruRules.heavenHome). */
    static Vec3 heavenHome(ServerPlayer player) {
        double[] at = new double[3];
        Vec3 eye = player.m_146892_();
        SoruRules.heavenHome(eye.f_82479_, eye.f_82480_, eye.f_82481_, player.m_146908_(), at);
        return new Vec3(at[0], at[1], at[2]);
    }

    static void heavenTick(ServerPlayer player, State s, Heavenly heaven, long now) {
        long t = now - heaven.born;
        if (heaven.to == null) {
            if (!out(player)) {
                // broken off before the throw (fruit mode left, the powers off): he calms down where he hangs and comes home
                end(player, s);
                fx(player, HEAVENLY, 0, player.m_20182_(), Vec3.f_82478_, HEAVEN_STOP, 0, 0);
                rage(player, s, true, false);
                return;
            }
            if (t >= SoruRules.HEAVEN_THROW) {
                throwSun(player, heaven, now);
            }
            return;
        }
        if (now >= heaven.lands) {
            boom(player, s, heaven.to);
        }
    }

    /** Hurled at the aim: the first foe or block along the look within {@link SoruRules#HEAVEN_RANGE}, its end in the air. */
    static void throwSun(ServerPlayer player, Heavenly heaven, long now) {
        Vec3 from = heavenHome(player);
        Vec3 to = UoMoves.aimed(player, SoruRules.HEAVEN_RANGE);
        int flight = SoruRules.heavenFlight(to.m_82554_(from));
        heaven.from = from;
        heaven.to = to;
        heaven.lands = now + flight;
        fx(player, HEAVENLY, 0, to, from, HEAVEN_THROW, 0, flight);
        ItoMoves.sound(player, from, SoruSounds.HEAVEN_THROW, 2.2F, 0.55F);
    }

    /** He lands: the blast, the crater, the quake, the burning ground; the player's part over, Prometheus calm again on his way home. */
    static void boom(ServerPlayer player, State s, Vec3 at) {
        ServerLevel level = (ServerLevel) player.m_9236_();
        end(player, s);
        rage(player, s, true, false);
        s.homeUntil = now(player) + SoruRules.HEAVEN_HOME;
        float hurt = ItoMoves.coated(player) ? SoruRules.HEAVEN_HURT * 1.25F : SoruRules.HEAVEN_HURT;
        UoMoves.explode(player, level, at, new Vec3(0, 1, 0), SoruRules.HEAVEN_RADIUS, hurt, SoruRules.HEAVEN_FIRE, 1.8);
        Craters.open(level, player, at, SoruRules.HEAVEN_CRATER);
        com.hexhaki.fx.Impact.quake(level, at, SoruRules.HEAVEN_RADIUS * 5.0 + 16.0, 0.85F, 30);
        fx(player, HEAVENLY, 0, at, Vec3.f_82478_, HEAVEN_BOOM, SoruRules.HEAVEN_BOMB, SoruRules.HEAVEN_BURN);
        com.hexhaki.piece.PieceSounds.playAt(player, at.f_82479_, at.f_82480_, at.f_82481_, com.hexhaki.piece.dragon.UoSounds.BLAST, 4.0F,
            0.85F);
        burning(player, level, at);
    }

    /** The ground left burning: whoever stands in it is burnt every {@link SoruRules#HEAVEN_BURN_EVERY} ticks, for its life. */
    static void burning(ServerPlayer player, ServerLevel level, Vec3 at) {
        UoMoves.live(new UoMoves.Live() {
            int age;

            @Override
            public boolean tick(long now) {
                this.age++;
                if (this.age > SoruRules.HEAVEN_BURN || !player.m_6084_() || player.m_9236_() != level) {
                    return true;
                }
                if (this.age % SoruRules.HEAVEN_BURN_EVERY == 0) {
                    for (LivingEntity body : level.m_6443_(LivingEntity.class, UoMoves.box(at, at).m_82400_(SoruRules.HEAVEN_BURN_RADIUS + 1.0),
                        e -> e != player && e.m_6084_() && !e.m_5833_() && FruitUtil.foe(player, e))) {
                        if (body.m_20182_().m_82554_(at) <= SoruRules.HEAVEN_BURN_RADIUS + body.m_20205_() * 0.5
                            && Math.abs(body.m_20186_() - at.f_82480_) < 3.0) {
                            MaguMoves.hurt(player, body, SoruRules.HEAVEN_BURN_HURT);
                            body.m_20254_(4);
                        }
                    }
                }
                return false;
            }

            @Override
            public ServerLevel level() {
                return level;
            }
        });
    }

    // ------------------------------------------------------------------------------------------------------ N: Heavenly Feuer Blitz

    /**
     * 5.3.1, N (the owner: "Prometheus and Zeus fly towards the targeted location. Both Homies simultaneously switch to their provided
     * attack models ... a devastating elemental storm consisting of swirling flames, repeated deep-purple lightning strikes and powerful
     * wind ... Consumes two stored souls ... Player animation: Extend both arms forward. When the storm ends, both Homies immediately
     * switch back to their normal models and return to the player"): two souls paid, both homies enraged and flown to the aim; then
     * the storm (soru/SoruRules.BLITZ_*): everyone inside burnt now and then and dragged round by its wind, and Zeus's bolts down
     * through the fire onto them (each stunning, each throwing the Conqueror's lightning out of where it lands, POINT ONE); the arms
     * held out the whole time, cleared the tick it ends.
     */
    static final class Blitz {
        final long born;
        final Vec3 at;

        Blitz(long born, Vec3 at) {
            this.born = born;
            this.at = at;
        }
    }

    static void blitz(ServerPlayer player) {
        State s = state(player);
        if (!free(player, s) || s.ride != null || !ItoMoves.ready(player, SoruKit.BLITZ)) { // Zeus is under the feet: get off first
            return;
        }
        if (!SoruRules.affords(souls(player), SoruRules.BLITZ_SOULS)) {
            return;
        }
        if (!FruitEnergy.afford(player, SoruKit.BLITZ) || !pay(player, SoruRules.BLITZ_SOULS)) {
            return;
        }
        Vec3 at = ground(player.m_9236_(), UoMoves.aimed(player, SoruRules.BLITZ_RANGE));
        Blitz blitz = new Blitz(now(player), at);
        begin(player, s, blitz);
        ItoMoves.cool(player, SoruKit.BLITZ, SoruRules.BLITZ_COOL);
        rage(player, s, true, true);
        rage(player, s, false, true);
        ItoMoves.animate(player, "soru_blitz");
        fx(player, BLITZ, 0, at, Vec3.f_82478_, BLITZ_START, 0, SoruRules.blitzLength());
        ItoMoves.sound(player, at, SoruSounds.BLITZ, 3.0F, 0.8F);
    }

    /** The ground under {@code at} (within a few blocks down), or {@code at} itself over a drop: where the storm stands. */
    static Vec3 ground(net.minecraft.world.level.Level level, Vec3 at) {
        BlockHitResult hit = level.m_45547_(new ClipContext(at.m_82520_(0.0, 1.0, 0.0), at.m_82520_(0.0, -12.0, 0.0), ClipContext.Block.COLLIDER,
            ClipContext.Fluid.ANY, null));
        return hit.m_6662_() == HitResult.Type.BLOCK ? hit.m_82450_() : at;
    }

    static void blitzTick(ServerPlayer player, State s, Blitz blitz, long now) {
        long t = now - blitz.born;
        if (!out(player) || t >= SoruRules.blitzLength()) {
            stopBlitz(player, s);
            return;
        }
        long storm = t - SoruRules.BLITZ_FLY;
        if (storm < 0) {
            return;
        }
        ServerLevel level = (ServerLevel) player.m_9236_();
        double strength = SoruRules.blitzStrength(storm);
        Vec3 at = blitz.at;
        List<LivingEntity> inside = new ArrayList<>();
        if (strength > 0.2) {
            // 5.4.0: the storm's column on a hull
            ShipStrikes.line(player, at, at.m_82520_(0.0, SoruRules.BLITZ_TALL, 0.0), SoruRules.BLITZ_RADIUS, SoruRules.BLITZ_HURT);
        }
        for (LivingEntity body : PikaMoves.foes(player, at, SoruRules.BLITZ_RADIUS)) {
            double dx = body.m_20185_() - at.f_82479_;
            double dz = body.m_20189_() - at.f_82481_;
            double dy = body.m_20186_() - at.f_82480_;
            if (dx * dx + dz * dz <= SoruRules.BLITZ_RADIUS * SoruRules.BLITZ_RADIUS && dy > -3.0 && dy < SoruRules.BLITZ_TALL + 2.0) {
                inside.add(body);
            }
        }
        // the wind: everyone in it dragged round, drawn in, lifted a little
        double[] wind = new double[3];
        for (LivingEntity body : inside) {
            SoruRules.blitzWind(body.m_20185_() - at.f_82479_, body.m_20189_() - at.f_82481_, strength, wind);
            Vec3 v = body.m_20184_();
            body.m_20334_(v.f_82479_ * 0.5 + wind[0], Math.max(v.f_82480_, wind[1]), v.f_82481_ * 0.5 + wind[2]);
            body.f_19864_ = true;
            body.f_19789_ = 0.0F;
        }
        // the fire: a burn now and then
        if (storm % SoruRules.BLITZ_EVERY == 0 && strength > 0.2) {
            for (LivingEntity body : inside) {
                if (MaguMoves.hurt(player, body, SoruRules.BLITZ_HURT)) {
                    body.m_20254_(SoruRules.BLITZ_FIRE);
                }
            }
        }
        // the bolts: down through the fire onto someone in it, else onto the ground inside it
        if (storm % SoruRules.BLITZ_BOLT_EVERY == 3 && strength > 0.3) {
            LivingEntity foe = inside.isEmpty() ? null : inside.get(player.m_217043_().m_188503_(inside.size()));
            Vec3 hit;
            if (foe != null) {
                hit = StyleCombat.middle(foe);
                if (MaguMoves.hurt(player, foe, SoruRules.BLITZ_BOLT_HURT)) {
                    PhoenixMoves.stun(foe, SoruRules.BLITZ_STUN);
                }
            } else {
                double a = player.m_217043_().m_188500_() * Math.PI * 2.0;
                double r = Math.sqrt(player.m_217043_().m_188500_()) * SoruRules.BLITZ_RADIUS * 0.85;
                hit = ground(level, at.m_82520_(Math.cos(a) * r, 3.0, Math.sin(a) * r));
            }
            fx(player, BLITZ, foe == null ? -1 : foe.m_19879_(), hit, Vec3.f_82478_, BLITZ_BOLT, 0, 0);
            ItoMoves.sound(player, hit, SoruSounds.BOLT, 1.4F, 0.9F + 0.2F * player.m_217043_().m_188501_());
            ItoMoves.lightning(player, hit); // POINT ONE
        }
    }

    /** The storm over (or broken off): both homies calm at once and home, the arms let down. */
    static void stopBlitz(ServerPlayer player, State s) {
        fx(player, BLITZ, 0, player.m_20182_(), Vec3.f_82478_, BLITZ_END, 0, 0);
        rage(player, s, true, false);
        rage(player, s, false, false);
        s.homeUntil = now(player) + SoruRules.HEAVEN_HOME;
        end(player, s);
    }

    // ------------------------------------------------------------------------------------------------------ B: Thundercloud Rider

    /**
     * 5.3.0, B (the owner: "Zeus enlarges and moves underneath the player, allowing them to ride him as a flying mount ... Fully
     * controllable flight. Smooth acceleration and deceleration ... Gradually consumes Devil Fruit energy. Press B again to dismount ...
     * Automatically deactivates when energy is depleted. Restore Zeus's original size and position after dismounting"): B mounts him,
     * B again gets off. The flight is Minecraft's own (creative's: its smooth speeding up and slowing down, sprint, jump and sneak), at
     * its own speed; the client keeps it on and hovers the rider clear of the ground (client/soru/SoruClient), everyone's client draws
     * Zeus swollen under the rider (client/soru/SoruFx) from the synced state. Not a move of its own: M1, V and Z go on from his back;
     * Zeus's right click and his own strikes wait (he is under the feet).
     */
    static void ride(ServerPlayer player) {
        State s = state(player);
        if (s.ride != null) {
            dismount(player, s);
            return;
        }
        if (!out(player) || s.move != null || player.m_20159_() || !ItoMoves.ready(player, SoruKit.RIDER)
            || !FruitEnergy.afford(player, SoruKit.RIDER)) {
            return;
        }
        if (s.strike != null && !s.strike.prometheus) {
            s.strike = null; // Zeus's own lunge breaks off: he goes under the feet
            rage(player, s, false, false);
        }
        FruitEnergy.spend(player, SoruKit.RIDER, 0);
        net.minecraft.world.entity.player.Abilities abilities = player.m_150110_();
        s.ride = new Ride(now(player), FlightBack.own(player), abilities.m_35942_()); // 5.3.3: only a survival flight of their own
        player.getPersistentData().m_128379_(RIDE_MARK, true);
        rideFlight(player);
        if (!abilities.f_35935_) {
            abilities.f_35935_ = true;
            player.m_6885_();
        }
        player.f_19789_ = 0.0F;
        SOFT.remove(player.m_20148_());
        settle(player, s);
        ItoMoves.animate(player, "soru_ride");
        ItoMoves.sound(player, player.m_20182_(), SoruSounds.RIDE_ON, 1.0F, 1.0F);
        HomieTalkServer.moment(player, HomieTalk.Moment.RIDE);
    }

    /** Off Zeus (B again, out of energy, the homies gone): the flight given back, Zeus back to his size and his place, a soft landing. */
    static void dismount(ServerPlayer player, State s) {
        Ride ride = s.ride;
        if (ride == null) {
            return;
        }
        stormEnd(player, s, ride); // 5.3.3: his storm ends with the ride
        s.ride = null;
        giveBack(player, ride);
        ItoMoves.cool(player, SoruKit.RIDER, SoruRules.RIDE_COOL);
        settle(player, s);
        if (s.move == null) {
            FruitUtil.animate(player, "__clear__", 1);
        }
        ItoMoves.sound(player, player.m_20182_(), SoruSounds.RIDE_OFF, 1.0F, 1.0F);
    }

    /** Zeus's flight: allowed, at his speed (told the player's client when it changes). */
    static void rideFlight(ServerPlayer player) {
        net.minecraft.world.entity.player.Abilities abilities = player.m_150110_();
        if (!abilities.f_35936_ || abilities.m_35942_() != SoruRules.RIDE_SPEED) {
            abilities.f_35936_ = true;
            abilities.m_35943_(SoruRules.RIDE_SPEED);
            player.m_6885_();
        }
    }

    /** The flight as it was before (a creative or spectator player keeps theirs; {@code ride} null: a crash's leftover), no fall counted. */
    static void giveBack(ServerPlayer player, Ride ride) {
        // 5.3.3 (the owner: "the player even in survival keeps flying ... instead of ... just dropping to the floor"): FlightBack
        FlightBack.giveBack(player, ride != null && ride.hadMayfly, ride == null ? 0.05F : ride.oldSpeed);
        player.getPersistentData().m_128473_(RIDE_MARK);
        SOFT.put(player.m_20148_(), now(player) + RIDE_SOFT);
    }

    static void rideTick(ServerPlayer player, State s, Ride ride, long now) {
        if (!out(player) || player.m_20159_() || !FruitEnergy.drain(player, SoruRules.RIDE_DRAIN)) {
            dismount(player, s); // the owner: "Automatically deactivates when energy is depleted"
            return;
        }
        rideFlight(player); // something else took the flight (a game mode change): Zeus's again
        player.f_19789_ = 0.0F;
        stormTick(player, s, ride, now);
    }

    /** No fall damage while riding Zeus, nor on the first landing after getting off. */
    @SubscribeEvent
    public static void fell(LivingFallEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        State s = STATES.get(player.m_20148_());
        if (s != null && s.ride != null) {
            event.setCanceled(true);
            return;
        }
        Long until = SOFT.remove(player.m_20148_());
        if (until != null && now(player) < until) {
            event.setCanceled(true);
        }
    }

    /** The server stopped while Zeus carried the player (a crash): the flight is not theirs. */
    @SubscribeEvent
    public static void loggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player && player.getPersistentData().m_128471_(RIDE_MARK)) {
            giveBack(player, null);
        }
    }

    @SubscribeEvent
    public static void loggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            SOFT.remove(player.m_20148_());
        }
    }

    // ------------------------------------------------------------------------------------------------------ the homies' own strikes

    static final class Strike {
        final LivingEntity foe;
        final boolean prometheus;
        final long born;

        Strike(LivingEntity foe, boolean prometheus, long born) {
            this.foe = foe;
            this.prometheus = prometheus;
            this.born = born;
        }
    }

    /**
     * One homie lunges at a foe (never during a move, never both at once). 5.3.3 (the owner: "They should be protecting the user"): first
     * whoever threatens the player ({@link #threat}: struck at them lately, or a creature after them), at once and again every
     * {@link SoruRules#DEFEND_EVERY} ticks while one is near, the two taking turns; with no threat, as before, every five seconds one chance
     * in ten at a hostile creature near.
     */
    static void weigh(ServerPlayer player, State s, long now) {
        if (now < s.nextWeigh) {
            return;
        }
        s.nextWeigh = now + SoruRules.DEFEND_EVERY;
        if (s.move != null || s.strike != null || now < s.homeUntil || !out(player)) {
            return;
        }
        LivingEntity best = threat(player, s, now);
        boolean defending = best != null;
        if (best == null) {
            if (now < s.nextIdle) {
                return;
            }
            s.nextIdle = now + SoruRules.STRIKE_EVERY;
            if (player.m_217043_().m_188500_() >= SoruRules.STRIKE_CHANCE) {
                return;
            }
            double nearest = Double.MAX_VALUE;
            Vec3 middle = StyleCombat.middle(player);
            for (LivingEntity body : PikaMoves.foes(player, middle, SoruRules.STRIKE_RANGE)) {
                double d = StyleCombat.middle(body).m_82554_(middle);
                if (d < nearest && ItoMoves.hostile(player, body) && player.m_142582_(body) && !taking(s, body)) {
                    nearest = d;
                    best = body;
                }
            }
        }
        if (best == null) {
            return;
        }
        // Zeus carries his rider, never leaves him; defending, they take turns
        boolean prometheus = s.ride != null || (defending ? !s.lastPrometheus : player.m_217043_().m_188500_() < 0.5);
        s.lastPrometheus = prometheus;
        s.strike = new Strike(best, prometheus, now);
        rage(player, s, prometheus, true);
        HomieTalkServer.moment(player, HomieTalk.Moment.GUARD, prometheus ? HomieTalk.Homie.PROMETHEUS : HomieTalk.Homie.ZEUS);
        fx(player, STRIKE, best.m_19879_(), StyleCombat.middle(best), Vec3.f_82478_, prometheus ? STRIKE_PROMETHEUS : STRIKE_ZEUS, 0,
            SoruRules.STRIKE_LENGTH);
    }

    /**
     * 5.3.3 (the owner: "if the user is stealing someone's soul ... the buddies should never attack that entity"): whether {@code body}'s
     * soul is being pulled out by the player now (Soul Pocus): no homie and no bolt of Zeus's goes for it.
     */
    static boolean taking(State s, LivingEntity body) {
        return s != null && s.move instanceof Pocus pocus && pocus.target == body;
    }

    /**
     * 5.3.3: the nearest foe in reach that threatens the player and can be seen: one that struck at them in the last
     * {@link SoruRules#THREAT_MEMORY} ticks, or a creature whose target they are. Null if none.
     */
    static LivingEntity threat(ServerPlayer player, State s, long now) {
        s.threats.entrySet().removeIf(e -> !e.getKey().m_6084_() || now - e.getValue() > SoruRules.THREAT_MEMORY
            || e.getKey().m_9236_() != player.m_9236_());
        LivingEntity best = null;
        double nearest = Double.MAX_VALUE;
        Vec3 middle = StyleCombat.middle(player);
        for (LivingEntity body : PikaMoves.foes(player, middle, SoruRules.STRIKE_RANGE)) {
            if (taking(s, body)) {
                continue;
            }
            boolean after = s.threats.containsKey(body)
                || body instanceof net.minecraft.world.entity.Mob mob && mob.m_5448_() == player;
            double d = StyleCombat.middle(body).m_82554_(middle);
            if (after && d < nearest && player.m_142582_(body)) {
                nearest = d;
                best = body;
            }
        }
        return best;
    }

    static void strikeTick(ServerPlayer player, State s, Strike strike, long now) {
        long t = now - strike.born;
        if (t == SoruRules.STRIKE_AT && strike.foe.m_6084_() && out(player) && !taking(s, strike.foe)) {
            Vec3 at = StyleCombat.middle(strike.foe);
            if (MaguMoves.hurt(player, strike.foe, SoruRules.STRIKE_HURT)) {
                if (strike.prometheus) {
                    strike.foe.m_20254_(SoruRules.STRIKE_FIRE);
                } else {
                    PhoenixMoves.stun(strike.foe, SoruRules.STRIKE_STUN);
                }
            }
            ItoMoves.lightning(player, at); // POINT ONE
            ItoMoves.sound(player, at, strike.prometheus ? SoruSounds.SPIT : SoruSounds.BOLT, 1.0F, 1.1F);
        }
        if (t >= SoruRules.STRIKE_LENGTH || !out(player)) {
            s.strike = null;
            rage(player, s, strike.prometheus, false); // back to his normal model the moment it is over
        }
    }

    // ------------------------------------------------------------------------------------------------------ the clock

    static void tick(ServerPlayer player) {
        State s = state(player);
        long now = now(player);
        if (s.move instanceof Beam beam) {
            beamTick(player, s, beam, now);
        } else if (s.move instanceof Barrage barrage) {
            barrageTick(player, s, barrage, now);
        } else if (s.move instanceof Pocus pocus) {
            pocusTick(player, s, pocus, now);
        } else if (s.move instanceof Heavenly heaven) {
            heavenTick(player, s, heaven, now);
        } else if (s.move instanceof Blitz blitz) {
            blitzTick(player, s, blitz, now);
        } else if (s.move instanceof IkokuServer.Ikoku ikoku) {
            IkokuServer.tick(player, s, ikoku, now);
        } else if (s.move instanceof MaserServer.Maser maser) {
            MaserServer.tick(player, s, maser, now);
        }
        if (s.ride != null) {
            rideTick(player, s, s.ride, now);
        }
        if (s.strike != null) {
            strikeTick(player, s, s.strike, now);
        }
        weigh(player, s, now);
        settle(player, s);
        HomieTalkServer.tick(player, out(player), s.move != null || s.ride != null || s.strike != null);
    }

    /** Everything stopped at once (death, a new dimension, logging out, the powers off, the fruit lost): calm homies, no pose left. */
    static void forget(ServerPlayer player) {
        HomieTalkServer.forget(player);
        State s = STATES.remove(player.m_20148_());
        if (s == null) {
            if (player.getPersistentData().m_128471_(RIDE_MARK)) {
                giveBack(player, null); // a flight left over (a crash) is not the player's
            }
            return;
        }
        if (s.ride != null) {
            Ride ride = s.ride;
            s.ride = null;
            if (ride.storm >= 0) {
                FruitData.cooldown(player, SoruKit.RIDE_STORM.cooldown(), SoruRules.STORM_COOL); // 5.3.3
            }
            giveBack(player, ride);
            ItoMoves.sound(player, player.m_20182_(), SoruSounds.RIDE_OFF, 0.8F, 1.0F);
            if (s.move == null) {
                FruitUtil.animate(player, "__clear__", 1);
            }
        }
        if (s.move instanceof Beam) {
            fx(player, BEAM, 0, player.m_20182_(), Vec3.f_82478_, 0, 0, 0);
            FruitData.cooldown(player, SoruKit.BEAM.cooldown(), SoruRules.BEAM_COOL);
        } else if (s.move instanceof Barrage) {
            fx(player, BARRAGE, 0, player.m_20182_(), Vec3.f_82478_, BARRAGE_END, 0, 0);
        } else if (s.move instanceof Pocus pocus) {
            fx(player, POCUS, pocus.target.m_19879_(), StyleCombat.middle(pocus.target), Vec3.f_82478_, POCUS_SNAP, 0, 0);
            if (pocus.target.m_6084_()) {
                unhold(pocus.target);
            }
            FruitData.cooldown(player, SoruKit.POCUS.cooldown(), SoruRules.POCUS_COOL_SNAPPED);
        } else if (s.move instanceof Heavenly) {
            fx(player, HEAVENLY, 0, player.m_20182_(), Vec3.f_82478_, HEAVEN_STOP, 0, 0);
        } else if (s.move instanceof Blitz) {
            fx(player, BLITZ, 0, player.m_20182_(), Vec3.f_82478_, BLITZ_END, 0, 0);
        } else if (s.move instanceof IkokuServer.Ikoku ikoku) {
            IkokuServer.forgotten(player, ikoku);
        } else if (s.move instanceof MaserServer.Maser maser) {
            MaserServer.forgotten(player, maser);
        }
        if (s.move != null) {
            FruitUtil.animate(player, "__clear__", 1);
        }
    }

    static void clear() {
        STATES.clear();
        SOFT.clear();
        HomieTalkServer.clear();
    }
}
