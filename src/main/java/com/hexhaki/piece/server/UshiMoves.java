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

import com.hexhaki.fruit.FruitData;
import com.hexhaki.fruit.FruitMove;
import com.hexhaki.fruit.FruitUtil;
import com.hexhaki.piece.style.FightSounds;
import com.hexhaki.piece.style.Hit;
import com.hexhaki.piece.ushi.KakuRig;
import com.hexhaki.piece.ushi.UshiRules;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * The Ushi Ushi no Mi's moves on the server (ushi/UshiRules holds every number). The human's are thrown on player clips (tools/
 * ushi_anims.py): X Shigan, C Rankyaku, V Soru, B Heavy One-Two. The hybrid's play the model's own clips on every client (S2CUoFx
 * {@link #CLIP}) and land on the clips' moments, struck from where the model's fist, nose, head or hoof is at that moment
 * (ushi/KakuRig carries the point through the pose as GeckoLib draws it) toward what the player aims at: M1 the jab and the cross,
 * X Bigan, C the neck sweep, V Sky Slicer, B the axe kick. Effects go out as S2CUoFx kinds 760 to 769 (client/ushi/UshiFx draws them).
 * Turning back (Z) clears a queued punch and every blow still to land ({@link #forget}); cooldowns are the fruit's own and stay.
 */
public final class UshiMoves {
    /** A hybrid clip begun: id its number (UshiRules.CLIPS), bx from (seconds), by to (seconds). */
    public static final int CLIP = 761;
    /** A white ring of shock where a blow lands: a its way, size its radius, bx 1 a heavy blow. */
    public static final int RING = 762;
    /** A blade of air thrown: id its seed, x, y, z where it leaves, a its flight (unit), bx its span, by 1 the hybrid's, ticks its flight. */
    public static final int BLADE = 763;
    /** A blade stopped (terrain, or its flight's end): id its seed, x, y, z where. */
    public static final int BLADE_END = 764;
    /** Soru: two short puffs of dust where the dash began (x, y, z the feet), a its way. */
    public static final int DASH = 765;
    /** Bigan's pressure ring at the muzzle: x, y, z the nose, a the shot's way. */
    public static final int PRESSURE = 766;
    /** The axe kick's landing: x, y, z the ground, size its radius. */
    public static final int SLAM = 767;
    /** A body cut by a blade: x, y, z its middle, a the blade's flight. */
    public static final int CUT = 768;

    static final class State {
        /** Changes whenever the form does: a blow scheduled before it never lands. */
        int generation;
        long busyUntil;
        int step = UshiRules.NONE;
        long stepAt;
        boolean queued;
    }

    private static final Map<UUID, State> STATES = WorldMemory.of(new HashMap<>());
    private static int seeds;

    private UshiMoves() {
    }

    static State state(ServerPlayer player) {
        return STATES.computeIfAbsent(player.m_20148_(), k -> new State());
    }

    static long now(ServerPlayer player) {
        return player.m_9236_().m_46467_();
    }

    /** Turned back, dead or gone: the queued punch and every blow still to land are dropped. */
    static void forget(ServerPlayer player) {
        State s = STATES.get(player.m_20148_());
        if (s != null) {
            s.generation++;
            s.busyUntil = 0;
            s.step = UshiRules.NONE;
            s.queued = false;
        }
    }

    static void clear() {
        STATES.clear();
    }

    /** {@code action} {@code ticks} from now, unless the form changes first. */
    static void later(ServerPlayer player, int ticks, Runnable action) {
        State s = state(player);
        int generation = s.generation;
        ItoMoves.later(player, ticks, () -> {
            if (state(player).generation == generation) {
                action.run();
            }
        });
    }

    static boolean open(ServerPlayer player, FruitMove move) {
        return FruitData.unlocked(player, move) && ItoMoves.ready(player, move) && !Powers.off(player);
    }

    static float haki(ServerPlayer player, float damage) {
        return PvpDamage.ownHaki(player, damage, UshiRules.HAKI, IronFist.armament(player));
    }

    // ------------------------------------------------------------------------------------------------------ the keys

    /** A quick key ({@code slot}) down: the human's move on it, or the hybrid's. */
    static void press(ServerPlayer player, int slot) {
        State s = state(player);
        long now = now(player);
        if (now < s.busyUntil) {
            return;
        }
        if (UshiServer.hybrid(player)) {
            if (slot == UshiKit.BIGAN.slot()) {
                bigan(player, s, now);
            } else if (slot == UshiKit.SWEEP.slot()) {
                sweep(player, s, now);
            } else if (slot == UshiKit.SKY.slot()) {
                sky(player, s, now);
            } else if (slot == UshiKit.AXE.slot()) {
                axe(player, s, now);
            }
            return;
        }
        if (slot == UshiKit.SHIGAN.slot()) {
            shigan(player, s, now);
        } else if (slot == UshiKit.RANKYAKU.slot()) {
            rankyaku(player, s, now);
        } else if (slot == UshiKit.SORU.slot()) {
            soru(player, s, now);
        } else if (slot == UshiKit.ONE_TWO.slot()) {
            oneTwo(player, s, now);
        }
    }

    /** The attack button (the original's fruit keys: each click, and again every few ticks while held): the hybrid's M1. */
    static void click(ServerPlayer player) {
        if (!UshiServer.hybrid(player) || Powers.off(player) || !FruitData.unlocked(player, UshiKit.PUNCHES)) {
            return;
        }
        State s = state(player);
        long now = now(player);
        if (s.step == UshiRules.NONE && now < s.busyUntil) {
            return; // another of the hybrid's moves is under way
        }
        int did = UshiRules.click(s.step, now - s.stepAt);
        if (did == UshiRules.QUEUE) {
            s.queued = true;
        } else if (did == UshiRules.START_CROSS) {
            cross(player, s, now);
        } else {
            jab(player, s, now);
        }
    }

    /** Each tick of the hybrid (server/UshiServer): a queued punch thrown once the one under way allows it, the chain let go after. */
    static void tick(ServerPlayer player) {
        State s = STATES.get(player.m_20148_());
        if (s == null || s.step == UshiRules.NONE) {
            return;
        }
        long now = now(player);
        long elapsed = now - s.stepAt;
        if (s.queued) {
            if (s.step == UshiRules.JAB && elapsed >= UshiRules.ticks(UshiRules.JAB_END)) {
                s.queued = false;
                cross(player, s, now);
            } else if (s.step == UshiRules.CROSS && elapsed >= UshiRules.CROSS_RECOVERED) {
                s.queued = false;
                jab(player, s, now);
            }
            return;
        }
        int jab = UshiRules.ticks(UshiRules.JAB_END);
        if (s.step == UshiRules.JAB && elapsed > jab + UshiRules.FOLLOW_WINDOW
            || s.step == UshiRules.CROSS && elapsed > UshiRules.ticks(UshiRules.PUNCH_END - UshiRules.JAB_END)) {
            s.step = UshiRules.NONE; // the chain over: blended back to idle by now
        }
    }

    // ------------------------------------------------------------------------------------------------------ aiming

    /** What the player aims at within {@code range}: the first foe along the look, else the first block, else the look's end. */
    static Vec3 aim(ServerPlayer player, double range) {
        Vec3[] end = new Vec3[1];
        Vec3 eye = player.m_146892_();
        LivingEntity best = null;
        double bestD = Double.MAX_VALUE;
        for (LivingEntity body : StyleCombat.line(player, range, 0.35, other -> FruitUtil.foe(player, other), end)) {
            double d = StyleCombat.middle(body).m_82557_(eye);
            if (d < bestD) {
                bestD = d;
                best = body;
            }
        }
        Vec3 block = ItoMoves.looked(player, range);
        if (best != null && bestD <= block.m_82557_(eye) + 1.0) {
            return StyleCombat.middle(best);
        }
        return block;
    }

    /** A point of the hybrid's model ({@code px}, on {@code bone}) at {@code time} of {@code clip}, in the world. */
    static Vec3 model(ServerPlayer player, String clip, double time, String bone, double[] px) {
        KakuRig rig = KakuRig.get();
        Vec3 feet = player.m_20182_();
        if (rig == null) {
            return feet.m_82520_(0.0, UshiRules.EYE * 0.55, 0.0).m_82549_(StyleCombat.facing(player).m_82490_(1.5));
        }
        double[] o = KakuRig.place(rig.point(clip, time, bone, px), player.m_146908_(), 1.0);
        return feet.m_82520_(o[0], o[1], o[2]);
    }

    /** The unit way from {@code from} to {@code to} (the facing if they meet). */
    static Vec3 way(ServerPlayer player, Vec3 from, Vec3 to) {
        Vec3 d = to.m_82546_(from);
        return d.m_82556_() < 1.0E-6 ? StyleCombat.facing(player) : d.m_82541_();
    }

    /** The first foe along a narrow line from {@code from} along {@code d} (unit), {@code length} long and {@code half} wide. */
    static LivingEntity first(ServerPlayer player, Vec3 from, Vec3 d, double length, double half, Set<Integer> skip) {
        Vec3 mid = from.m_82549_(d.m_82490_(length * 0.5));
        double[] o = {from.f_82479_, from.f_82480_, from.f_82481_};
        double[] dd = {d.f_82479_, d.f_82480_, d.f_82481_};
        LivingEntity best = null;
        double bestA = Double.MAX_VALUE;
        for (LivingEntity body : ItoMoves.foes(player, mid, length * 0.5 + half + 1.0)) {
            if (skip != null && skip.contains(body.m_19879_())) {
                continue;
            }
            Vec3 c = StyleCombat.middle(body);
            // a tall body is caught anywhere from its feet to its head: the line's nearest point is tested against the body's own span
            double r = Math.max(body.m_20205_() * 0.5, body.m_20206_() * 0.35);
            double a = UshiRules.along(o, dd, length, half, new double[] {c.f_82479_, c.f_82480_, c.f_82481_}, r);
            if (a >= 0.0 && a < bestA) {
                bestA = a;
                best = body;
            }
        }
        return best;
    }

    /** A blow: damage (Armament adds), the throw, the felt weight; the ring of shock, the sound, the Conqueror's lightning. */
    static boolean strike(ServerPlayer player, LivingEntity body, float damage, Vec3 push, Hit.Weight weight, Vec3 at, Vec3 d, boolean heavy,
                          String sound) {
        boolean landed = IronFist.hit(player, body, haki(player, damage), push, 0, weight);
        if (landed) {
            ItoMoves.fx(player, RING, ++seeds, at, d, heavy ? 1 : 0, 0, heavy ? 1.3 : 0.75, 0);
            ItoMoves.sound(player, at, sound, 1.0F, 0.9F + player.m_217043_().m_188501_() * 0.15F);
            ItoMoves.lightning(player, at);
        }
        return landed;
    }

    /** A throw of {@code blocks} along the flat of {@code d}. */
    static Vec3 thrown(Vec3 d, double blocks) {
        double[] t = UshiRules.throwing(blocks);
        Vec3 flat = new Vec3(d.f_82479_, 0.0, d.f_82481_);
        flat = flat.m_82556_() < 1.0E-6 ? Vec3.f_82478_ : flat.m_82541_();
        return new Vec3(flat.f_82479_ * t[0], t[1], flat.f_82481_ * t[0]);
    }

    /** The hybrid's clip on every client, from {@code from} to {@code to} seconds of its own timeline. */
    static void clip(ServerPlayer player, int clip, double from, double to) {
        ItoMoves.fx(player, CLIP, clip, player.m_20182_(), Vec3.f_82478_, from, to, 0, 0);
    }

    // ------------------------------------------------------------------------------------------------------ the human

    static void shigan(ServerPlayer player, State s, long now) {
        if (!open(player, UshiKit.SHIGAN)) {
            return;
        }
        ItoMoves.cool(player, UshiKit.SHIGAN, UshiRules.SHIGAN_COOL);
        s.busyUntil = now + 8;
        ItoMoves.animate(player, "ushi_shigan");
        ItoMoves.sound(player, ItoMoves.chest(player), FightSounds.WHOOSH, 0.8F, 1.3F);
        later(player, UshiRules.SHIGAN_AT, () -> {
            Vec3 eye = player.m_146892_();
            Vec3 look = player.m_20154_();
            LivingEntity body = first(player, eye, look, UshiRules.SHIGAN_REACH, 0.45, null);
            Vec3 at = body != null ? StyleCombat.middle(body).m_82549_(look.m_82490_(-body.m_20205_() * 0.5)) : eye.m_82549_(look.m_82490_(1.6));
            if (body == null || !strike(player, body, UshiRules.SHIGAN_DAMAGE, look.m_82490_(UshiRules.SHIGAN_PUSH), Hit.Weight.LIGHT, at, look,
                false, FightSounds.PUNCH_HEAVY)) {
                ItoMoves.fx(player, RING, ++seeds, at, look, 0, 0, 0.4, 0); // the finger into the air: a small ring all the same
                ItoMoves.lightning(player, at);
            }
            ItoMoves.sound(player, at, FightSounds.AIR_SHOT, 0.7F, 1.4F);
        });
    }

    static void rankyaku(ServerPlayer player, State s, long now) {
        if (!open(player, UshiKit.RANKYAKU)) {
            return;
        }
        ItoMoves.cool(player, UshiKit.RANKYAKU, UshiRules.RANKYAKU_COOL);
        s.busyUntil = now + 14;
        ItoMoves.animate(player, "ushi_rankyaku");
        ItoMoves.sound(player, player.m_20182_(), FightSounds.WHOOSH, 0.8F, 0.9F);
        later(player, UshiRules.RANKYAKU_AT, () -> {
            Vec3 look = player.m_20154_();
            Vec3 from = player.m_20182_().m_82520_(0.0, UshiRules.RANKYAKU_LAUNCH, 0.0).m_82549_(StyleCombat.facing(player).m_82490_(UshiRules.RANKYAKU_AHEAD));
            throwBlade(player, from, look, UshiRules.RANKYAKU_WIDTH, UshiRules.RANKYAKU_RANGE, haki(player, UshiRules.RANKYAKU_DAMAGE), false);
        });
    }

    static void soru(ServerPlayer player, State s, long now) {
        if (!open(player, UshiKit.SORU) || player.m_20159_()) {
            return;
        }
        ItoMoves.cool(player, UshiKit.SORU, UshiRules.SORU_COOL);
        s.busyUntil = now + UshiRules.SORU_FROM + UshiRules.SORU_TICKS + 1;
        // the way the body moves (the last tick's step), or the way it faces standing still
        double mx = player.m_20185_() - player.f_19790_;
        double mz = player.m_20189_() - player.f_19792_;
        Vec3 d = Math.sqrt(mx * mx + mz * mz) > UshiRules.SORU_MOVING ? new Vec3(mx, 0.0, mz).m_82541_() : StyleCombat.facing(player);
        ItoMoves.animate(player, "ushi_soru");
        Vec3 feet = player.m_20182_();
        ItoMoves.fx(player, DASH, ++seeds, feet, d, 0, 0, 1.0, 0);
        ItoMoves.sound(player, feet, FightSounds.SHAVE, 1.0F, 1.0F);
        ItoMoves.lightning(player, feet.m_82520_(0.0, 1.0, 0.0));
        for (int k = 0; k < UshiRules.SORU_TICKS; k++) {
            later(player, UshiRules.SORU_FROM + k, () -> {
                Vec3 v = player.m_20184_();
                StyleCombat.push(player, new Vec3(d.f_82479_ * UshiRules.SORU_SPEED, Math.min(v.f_82480_, 0.05), d.f_82481_ * UshiRules.SORU_SPEED));
                player.f_19789_ = 0.0F;
            });
        }
        later(player, UshiRules.SORU_FROM + UshiRules.SORU_TICKS, () -> {
            Vec3 v = player.m_20184_();
            StyleCombat.push(player, new Vec3(d.f_82479_ * 0.15, Math.min(v.f_82480_, 0.0), d.f_82481_ * 0.15));
            player.f_19789_ = 0.0F;
        });
    }

    static void oneTwo(ServerPlayer player, State s, long now) {
        if (!open(player, UshiKit.ONE_TWO)) {
            return;
        }
        ItoMoves.cool(player, UshiKit.ONE_TWO, UshiRules.ONE_TWO_COOL);
        s.busyUntil = now + UshiRules.JAB_AT + UshiRules.CROSS_GAP + 6;
        ItoMoves.animate(player, "ushi_one_two");
        LivingEntity[] target = new LivingEntity[1];
        later(player, UshiRules.JAB_AT, () -> {
            Vec3 eye = player.m_146892_();
            Vec3 look = player.m_20154_();
            LivingEntity body = first(player, eye, look, UshiRules.ONE_TWO_REACH, 0.5, null);
            target[0] = body;
            ItoMoves.sound(player, eye, FightSounds.WHOOSH, 0.6F, 1.4F);
            if (body != null) {
                Vec3 at = StyleCombat.middle(body).m_82549_(look.m_82490_(-body.m_20205_() * 0.5));
                strike(player, body, UshiRules.JAB_DAMAGE, look.m_82490_(UshiRules.JAB_PUSH), null, at, look, false, FightSounds.PUNCH);
            }
        });
        later(player, UshiRules.JAB_AT + UshiRules.CROSS_GAP, () -> {
            Vec3 eye = player.m_146892_();
            Vec3 look = player.m_20154_();
            LivingEntity body = target[0];
            if (body == null || !body.m_6084_() || StyleCombat.middle(body).m_82554_(eye) > UshiRules.ONE_TWO_REACH + body.m_20205_() + 0.5) {
                body = first(player, eye, look, UshiRules.ONE_TWO_REACH, 0.5, null);
            }
            ItoMoves.sound(player, eye, FightSounds.WHOOSH_HEAVY, 0.8F, 1.1F);
            if (body != null) {
                Vec3 at = StyleCombat.middle(body).m_82549_(look.m_82490_(-body.m_20205_() * 0.5));
                strike(player, body, UshiRules.CROSS_DAMAGE, thrown(StyleCombat.facing(player), UshiRules.CROSS_THROW), Hit.Weight.HEAVY, at, look,
                    true, FightSounds.PUNCH_HEAVY);
            }
        });
    }

    // ------------------------------------------------------------------------------------------------------ the hybrid

    static void jab(ServerPlayer player, State s, long now) {
        s.step = UshiRules.JAB;
        s.stepAt = now;
        s.queued = false;
        clip(player, UshiRules.CLIP_PUNCH, 0.0, UshiRules.JAB_END);
        ItoMoves.sound(player, player.m_146892_(), FightSounds.WHOOSH, 0.7F, 0.8F);
        later(player, UshiRules.jabHit(), () -> punch(player, UshiRules.JAB_HIT, "hand_l", KakuRig.FIST_L, UshiRules.PUNCH_DAMAGE));
    }

    static void cross(ServerPlayer player, State s, long now) {
        s.step = UshiRules.CROSS;
        s.stepAt = now;
        s.queued = false;
        clip(player, UshiRules.CLIP_PUNCH, UshiRules.JAB_END, UshiRules.PUNCH_END);
        ItoMoves.sound(player, player.m_146892_(), FightSounds.WHOOSH_HEAVY, 0.7F, 0.8F);
        later(player, UshiRules.crossHit(), () -> punch(player, UshiRules.CROSS_HIT, "hand_r", KakuRig.FIST_R, UshiRules.CROSS_M1_DAMAGE));
    }

    /** One long-reach punch: from the fist toward the aim, a narrow line reaching {@link UshiRules#PUNCH_REACH} from the body's axis. */
    static void punch(ServerPlayer player, double time, String bone, double[] px, float damage) {
        Vec3 fist = model(player, UshiRules.PUNCH, time, bone, px);
        Vec3 d = way(player, fist, aim(player, 12.0));
        Vec3 feet = player.m_20182_();
        double out = Math.sqrt((fist.f_82479_ - feet.f_82479_) * (fist.f_82479_ - feet.f_82479_) + (fist.f_82481_ - feet.f_82481_) * (fist.f_82481_ - feet.f_82481_));
        double length = Math.max(0.8, UshiRules.PUNCH_REACH - out + 0.6);
        ShipStrikes.line(player, fist, fist.m_82549_(d.m_82490_(length)), UshiRules.PUNCH_HALF, damage);
        LivingEntity body = first(player, fist, d, length, UshiRules.PUNCH_HALF, null);
        if (body != null) {
            Vec3 at = StyleCombat.middle(body).m_82549_(d.m_82490_(-body.m_20205_() * 0.5));
            strike(player, body, damage, thrown(d, 0.6), Hit.Weight.MEDIUM, at, d, false, FightSounds.PUNCH);
        } else {
            ItoMoves.lightning(player, fist);
        }
    }

    static boolean begin(ServerPlayer player, State s, long now, FruitMove move, int cool, String clip, int clipId) {
        if (s.step != UshiRules.NONE && now - s.stepAt < UshiRules.ticks(UshiRules.JAB_END) || !open(player, move)) {
            return false; // the punch under way first
        }
        KakuRig rig = KakuRig.get();
        ItoMoves.cool(player, move, cool);
        s.step = UshiRules.NONE;
        s.queued = false;
        s.busyUntil = now + UshiRules.ticks(rig == null ? 1.5 : rig.length(clip)) - 2;
        clip(player, clipId, 0.0, rig == null ? 1.5 : rig.length(clip));
        return true;
    }

    static void bigan(ServerPlayer player, State s, long now) {
        if (!begin(player, s, now, UshiKit.BIGAN, UshiRules.BIGAN_COOL, UshiRules.BIGAN, UshiRules.CLIP_BIGAN)) {
            return;
        }
        ItoMoves.sound(player, player.m_146892_(), FightSounds.WHOOSH_HEAVY, 0.8F, 0.6F);
        later(player, UshiRules.ticks(UshiRules.BIGAN_AT), () -> {
            Vec3 nose = model(player, UshiRules.BIGAN, UshiRules.BIGAN_AT, "head", KakuRig.NOSE);
            Vec3 d = way(player, nose, aim(player, 14.0));
            ItoMoves.fx(player, PRESSURE, ++seeds, nose, d, 0, 0, 1.0, 0);
            ItoMoves.sound(player, nose, FightSounds.AIR_SHOT, 1.2F, 0.6F);
            ShipStrikes.line(player, nose, nose.m_82549_(d.m_82490_(UshiRules.BIGAN_RANGE)), UshiRules.BIGAN_HALF, UshiRules.BIGAN_DAMAGE);
            LivingEntity body = first(player, nose, d, UshiRules.BIGAN_RANGE, UshiRules.BIGAN_HALF, null);
            if (body != null) {
                Vec3 at = StyleCombat.middle(body).m_82549_(d.m_82490_(-body.m_20205_() * 0.5));
                strike(player, body, UshiRules.BIGAN_DAMAGE, thrown(d, UshiRules.BIGAN_THROW), Hit.Weight.HEAVY, at, d, true, FightSounds.PUNCH_HEAVY);
            } else {
                ItoMoves.lightning(player, nose);
            }
        });
    }

    static void sweep(ServerPlayer player, State s, long now) {
        if (!begin(player, s, now, UshiKit.SWEEP, UshiRules.SWEEP_COOL, UshiRules.SWEEP, UshiRules.CLIP_SWEEP)) {
            return;
        }
        ItoMoves.sound(player, player.m_146892_(), FightSounds.WHOOSH, 0.8F, 0.6F);
        Set<Integer> struck = new HashSet<>();
        int from = UshiRules.ticks(UshiRules.SWEEP_FROM);
        int to = UshiRules.ticks(UshiRules.SWEEP_TO);
        later(player, from, () -> ItoMoves.sound(player, player.m_146892_(), FightSounds.WHOOSH_HEAVY, 1.1F, 0.55F));
        for (int t = from; t <= to; t++) {
            double a = Math.max(UshiRules.SWEEP_FROM, (t - 1) / 20.0);
            double b = Math.min(UshiRules.SWEEP_TO, t / 20.0);
            later(player, t, () -> sweepTick(player, a, b, struck));
        }
    }

    /** The bearing of the hybrid's head (degrees, + to its left) at {@code time} of the neck sweep. */
    static double headBearing(double time) {
        KakuRig rig = KakuRig.get();
        if (rig == null) {
            return -90.0 + 180.0 * (time - UshiRules.SWEEP_FROM) / (UshiRules.SWEEP_TO - UshiRules.SWEEP_FROM);
        }
        double[] p = rig.point(UshiRules.SWEEP, time, "head", KakuRig.NOSE);
        return Math.toDegrees(Math.atan2(-p[0], -p[2]));
    }

    /** One tick of the neck sweep: every foe the head passes between {@code a} and {@code b} seconds is struck once, thrown its way. */
    static void sweepTick(ServerPlayer player, double a, double b, Set<Integer> struck) {
        double from = headBearing(a);
        double to = headBearing(b);
        Vec3 feet = player.m_20182_();
        Vec3 f = StyleCombat.facing(player);
        Vec3 left = new Vec3(f.f_82481_, 0.0, -f.f_82479_);
        Vec3 head = model(player, UshiRules.SWEEP, b, "head", KakuRig.NOSE);
        ItoMoves.lightning(player, head);
        for (LivingEntity body : ItoMoves.foes(player, feet.m_82520_(0.0, 2.0, 0.0), UshiRules.SWEEP_REACH + 2.0)) {
            if (struck.contains(body.m_19879_())) {
                continue;
            }
            Vec3 c = StyleCombat.middle(body);
            double x = c.f_82479_ - feet.f_82479_;
            double z = c.f_82481_ - feet.f_82481_;
            double flat = Math.max(0.0, Math.sqrt(x * x + z * z) - body.m_20205_() * 0.5);
            double y = body.m_20186_() - feet.f_82480_;
            if (y > UshiRules.HEIGHT - 1.0 || y + body.m_20206_() < -1.0) {
                continue;
            }
            double bearing = UshiRules.bearing(x, z, f.f_82479_, f.f_82481_);
            if (!UshiRules.swept(bearing, flat, from, to)) {
                continue;
            }
            struck.add(body.m_19879_());
            double r = Math.toRadians(bearing);
            double sign = to >= from ? 1.0 : -1.0;
            // the tangent of the swing at the body's bearing: sideways, the way the head goes
            Vec3 side = f.m_82490_(-Math.sin(r) * sign).m_82549_(left.m_82490_(Math.cos(r) * sign));
            strike(player, body, UshiRules.SWEEP_DAMAGE, thrown(side, UshiRules.SWEEP_THROW), Hit.Weight.HEAVY, c, side, true, FightSounds.PUNCH_HEAVY);
        }
    }

    static void sky(ServerPlayer player, State s, long now) {
        if (!begin(player, s, now, UshiKit.SKY, UshiRules.SKY_COOL, UshiRules.SKY, UshiRules.CLIP_SKY)) {
            return;
        }
        ItoMoves.sound(player, player.m_20182_(), FightSounds.WHOOSH, 0.8F, 0.7F);
        later(player, UshiRules.ticks(UshiRules.SKY_AT), () -> {
            Vec3 hoof = model(player, UshiRules.SKY, UshiRules.SKY_AT, "foot_r", KakuRig.HOOF_R);
            Vec3 d = way(player, hoof, aim(player, 24.0));
            throwBlade(player, hoof, d, UshiRules.SKY_WIDTH, UshiRules.SKY_RANGE, haki(player, UshiRules.SKY_DAMAGE), true);
        });
    }

    static void axe(ServerPlayer player, State s, long now) {
        if (!begin(player, s, now, UshiKit.AXE, UshiRules.AXE_COOL, UshiRules.AXE, UshiRules.CLIP_AXE)) {
            return;
        }
        ItoMoves.sound(player, player.m_20182_(), FightSounds.WHOOSH_HEAVY, 0.9F, 0.6F);
        later(player, UshiRules.ticks(UshiRules.AXE_AT), () -> {
            ServerLevel level = (ServerLevel) player.m_9236_();
            Vec3 ahead = player.m_20182_().m_82549_(StyleCombat.facing(player).m_82490_(UshiRules.AXE_AHEAD));
            Vec3 ground = ItoMoves.ground(level, ahead, 2.0, 4.0);
            Vec3 at = ground != null ? ground : ahead;
            ItoMoves.fx(player, SLAM, ++seeds, at, Vec3.f_82478_, 0, 0, UshiRules.AXE_RADIUS, 0);
            ItoMoves.sound(player, at, "piece.iron.slam", 1.3F, 0.85F);
            ItoMoves.sound(player, at, FightSounds.KICK_HEAVY, 1.0F, 0.7F);
            ConquerorAura.exploded(player, level, at, UshiRules.AXE_RADIUS); // the Conqueror's lightning out of the landing
            ShipStrikes.sphere(player, at, UshiRules.AXE_RADIUS, UshiRules.AXE_DAMAGE);
            double[] centre = {at.f_82479_, at.f_82480_, at.f_82481_};
            for (LivingEntity body : ItoMoves.foes(player, at, UshiRules.AXE_RADIUS + 1.0)) {
                Vec3 c = StyleCombat.middle(body);
                if (!UshiRules.blasted(centre, new double[] {c.f_82479_, c.f_82480_, c.f_82481_}, body.m_20205_() * 0.5)) {
                    continue;
                }
                Vec3 out = way(player, at, c);
                Vec3 push = new Vec3(out.f_82479_ * 0.3, 0.32, out.f_82481_ * 0.3);
                if (IronFist.hit(player, body, haki(player, UshiRules.AXE_DAMAGE), push, 0, Hit.Weight.HEAVY)) {
                    double flat = Math.sqrt((c.f_82479_ - at.f_82479_) * (c.f_82479_ - at.f_82479_) + (c.f_82481_ - at.f_82481_) * (c.f_82481_ - at.f_82481_));
                    if (flat <= UshiRules.AXE_CENTRE + body.m_20205_() * 0.5) {
                        int ticks = CrowdControl.hard(body, player, UshiRules.AXE_STAGGER);
                        if (ticks > 0) {
                            Clashes.stagger(body, now(player), ticks); // a boss is never staggered (BossGuard, at its door)
                        }
                    }
                }
            }
        });
    }

    // ------------------------------------------------------------------------------------------------------ the blades

    /**
     * A blade of air from {@code from} along {@code d}: flown {@code range} at Storm Leg's speed, stopped at the first solid block (it
     * cuts no terrain), cutting every foe its span meets once.
     */
    static void throwBlade(ServerPlayer player, Vec3 from, Vec3 d, double width, double range, float damage, boolean hybrid) {
        ServerLevel level = (ServerLevel) player.m_9236_();
        BlockHitResult wall = level.m_45547_(new ClipContext(from, from.m_82549_(d.m_82490_(range)), ClipContext.Block.COLLIDER,
            ClipContext.Fluid.NONE, player));
        double reach = wall.m_6662_() == HitResult.Type.BLOCK ? Math.max(0.5, wall.m_82450_().m_82554_(from)) : range;
        int flight = UshiRules.flight(reach);
        int seed = ++seeds;
        ItoMoves.fx(player, BLADE, seed, from, d, width, hybrid ? 1 : 0, reach, flight);
        ItoMoves.sound(player, from, FightSounds.AIR_BLADE, hybrid ? 1.2F : 0.9F, hybrid ? 0.85F : 1.1F);
        ItoMoves.lightning(player, from);
        ShipStrikes.line(player, from, from.m_82549_(d.m_82490_(reach)), width * 0.5, damage);
        Set<Integer> struck = new HashSet<>();
        // a clashable flying slash of air (THE WILL OF BATTLE): it meets other projectiles and coated blows where they touch
        ClashFlights.Flight clash = ClashFlights.shot(player, false, null, com.hexhaki.piece.clash.ClashRules.Kind.BLADE,
            com.hexhaki.piece.clash.Attack.Look.AIR, range, Math.min(2.0, 0.3 * width), 0.0, damage, hybrid, from,
            d.m_82490_(UshiRules.BLADE_SPEED), 0.0);
        boolean[] spent = {false};
        float[] left = {1.0F};
        for (int t = 1; t <= flight; t++) {
            int tick = t;
            later(player, t, () -> {
                if (spent[0]) {
                    return;
                }
                double a = Math.min(reach, UshiRules.BLADE_SPEED * (tick - 1));
                double b = Math.min(reach, UshiRules.BLADE_SPEED * tick);
                Vec3 p = from.m_82549_(d.m_82490_(a));
                ClashFlights.Met met = ClashFlights.sweep(clash, p, from.m_82549_(d.m_82490_(b)));
                if (met != null && met.stopped()) {
                    // met and spent in the clash: it breaks up where they met, harming no one
                    spent[0] = true;
                    ItoMoves.fx(player, BLADE_END, seed, met.at(), d, 0, 0, 0, 0);
                    ConquerorAura.exploded(player, level, met.at(), 1.2);
                    ClashFlights.close(clash);
                    return;
                }
                if (met != null) {
                    left[0] = (float) met.left();
                }
                bladeTick(player, p, d, b - a, width, damage * left[0], struck, seed);
                if (tick == flight) {
                    ItoMoves.fx(player, BLADE_END, seed, from.m_82549_(d.m_82490_(reach)), d, 0, 0, 0, 0);
                    ClashFlights.close(clash);
                }
            });
        }
    }

    /** The blade's sweep this tick: from {@code p} along {@code d} for {@code step}; every foe within its span is cut, each once. */
    static void bladeTick(ServerPlayer player, Vec3 p, Vec3 d, double step, double width, float damage, Set<Integer> struck, int seed) {
        double half = width * 0.5;
        List<LivingEntity> cut = new ArrayList<>();
        Vec3 mid = p.m_82549_(d.m_82490_(step * 0.5));
        double[] o = {p.f_82479_, p.f_82480_, p.f_82481_};
        double[] dd = {d.f_82479_, d.f_82480_, d.f_82481_};
        for (LivingEntity body : ItoMoves.foes(player, mid, step * 0.5 + half + 1.5)) {
            if (struck.contains(body.m_19879_())) {
                continue;
            }
            Vec3 c = StyleCombat.middle(body);
            double r = Math.max(body.m_20205_() * 0.5, body.m_20206_() * 0.4);
            if (UshiRules.along(o, dd, step, half, new double[] {c.f_82479_, c.f_82480_, c.f_82481_}, r) >= 0.0) {
                cut.add(body);
            }
        }
        for (LivingEntity body : cut) {
            struck.add(body.m_19879_());
            Vec3 c = StyleCombat.middle(body);
            if (IronFist.hit(player, body, damage, thrown(d, 1.2), 0, Hit.Weight.MEDIUM)) {
                ItoMoves.fx(player, CUT, seed, c, d, 0, 0, 0, 0);
                ItoMoves.sound(player, c, "piece.supa.cut", 1.0F, 0.9F);
                ItoMoves.lightning(player, c);
            }
        }
    }
}
