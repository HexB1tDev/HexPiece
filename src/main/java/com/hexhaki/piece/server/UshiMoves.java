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
import com.hexhaki.piece.fleet.Hulls;
import com.hexhaki.piece.lucci.LucciRules;
import com.hexhaki.piece.style.Hit;
import com.hexhaki.piece.ushi.KakuRig;
import com.hexhaki.piece.ushi.UshiRules;
import com.hexhaki.piece.ushi.UshiSounds;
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
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * The Ushi Ushi no Mi's moves on the server (ushi/UshiRules holds every number). The human's are thrown on player clips (tools/
 * ushi_anims.py): X Shigan, C Rankyaku, V Soru, B Heavy One-Two. The hybrid's play the model's own clips on every client (S2CUoFx
 * {@link #CLIP}) and land on the clips' moments, struck from where the model's fist, nose, head or hoof is at that moment
 * (ushi/KakuRig carries the point through the pose as GeckoLib draws it) toward what the player aims at: M1 the jab and the cross,
 * X Bigan, C the neck sweep, V Sky Slicer, B the axe kick. Most go on when their key is pressed again, held or pressed in the air: more
 * fingers, the other leg, a second dash; the Giraffe Cannon, the neck swung back, the blade opened in flight, the heel brought down out of the
 * sky. A key pressed just before the body is free is kept ({@link #keep}). Effects go out as S2CUoFx kinds 760 to 772 (client/ushi/UshiFx draws
 * them). Turning back (Z) clears a queued punch and every blow still to land ({@link #forget}); cooldowns are the fruit's own and stay.
 */
public final class UshiMoves {
    /** A hybrid clip begun: id its number (UshiRules.CLIPS), bx from (seconds), by to (seconds). */
    public static final int CLIP = 761;
    /** A blow of the body landing: a its way, size its strength, bx 1 a heavy blow (the air breaks with it). */
    public static final int RING = 762;
    /** A blade of air thrown: id its seed, x, y, z where it leaves, a its flight (unit), bx its span, by its tilt (degrees from level), size its reach, ticks its flight. */
    public static final int BLADE = 763;
    /** A blade stopped (terrain, or its flight's end): id its seed, x, y, z where. */
    public static final int BLADE_END = 764;
    /** Soru: the air left bursting where the dash began (x, y, z the feet), a its way. */
    public static final int DASH = 765;
    /** What the nose fires: x, y, z the nose, a the shot's way, bx its half width, size how far it flies. */
    public static final int PRESSURE = 766;
    /** The axe kick's landing: x, y, z where, size its radius, bx 1 on the ground (0: in the air, nothing to break). */
    public static final int SLAM = 767;
    /** A body cut by a blade: x, y, z its middle, a the blade's flight, bx its tilt. */
    public static final int CUT = 768;
    /** The clip under way waits in one pose: id the clip, bx its moment (seconds); by 1: the neck is drawn in as it waits. */
    public static final int HOLD = 769;
    /** The wind of the neck's sweep flying on: x, y, z the height of the head, a the facing, bx the way it went (1 to its left), size its reach. */
    public static final int GALE = 770;
    /** The Giraffe Cannon going off where it struck: x, y, z where, a its way, size the explosion's radius. */
    public static final int BURST = 771;
    /** The Sky Slicer opened: id the blade's seed. */
    public static final int OPEN = 772;

    static final class State {
        /** Changes whenever the form does: a blow scheduled before it never lands. */
        int generation;
        long busyUntil;
        int step = UshiRules.NONE;
        long stepAt;
        boolean queued;
        /** The key pressed just before the body was free, kept for the moment it is ({@link #CLICK} the attack button), and when. */
        int wanted = -1;
        long wantedAt;
        /** The keys held down (a bit each). */
        int down;
        /** Shigan's fingers thrown one after another, and until when another may follow. */
        int fingers;
        long fingerUntil;
        /** Until when the other leg, the second dash and the swing back may follow; 0 once spent. */
        long kickUntil;
        long soruUntil;
        long backUntil;
        /** The Sky Slicer in flight, while it can still be opened. */
        Sky sky;
    }

    /** One Sky Slicer in flight: the blade it is, and the tick of its flight it was opened on (-1: not). */
    static final class Sky {
        int seed;
        int tick;
        int opened = -1;
    }

    /** How far off its own plane a blade still cuts (blocks). */
    private static final double BLADE_THICK = 0.5;
    /** The attack button among the kept presses. */
    private static final int CLICK = 99;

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
            s.wanted = -1;
            s.fingerUntil = 0;
            s.kickUntil = 0;
            s.soruUntil = 0;
            s.backUntil = 0;
            s.sky = null;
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

    // ------------------------------------------------------------------------------------------------------ the keys

    /** A quick key ({@code slot}) down: the human's move on it, or the hybrid's (pressed again: what follows it). */
    static void press(ServerPlayer player, int slot) {
        state(player).down |= 1 << slot;
        go(player, slot);
    }

    /** A quick key up. */
    static void release(ServerPlayer player, int slot) {
        state(player).down &= ~(1 << slot);
    }

    static boolean held(ServerPlayer player, int slot) {
        return (state(player).down & 1 << slot) != 0;
    }

    /** A press the body is not free for yet: kept if it is about to be, and carried out then (the last one pressed counts). */
    static void keep(ServerPlayer player, State s, long now, int key) {
        if (s.busyUntil - now <= UshiRules.BUFFER) {
            hold(player, s, now, key);
        }
    }

    /** {@code key} carried out as soon as the body is free. */
    private static void hold(ServerPlayer player, State s, long now, int key) {
        s.wanted = key;
        s.wantedAt = now;
        later(player, (int) (s.busyUntil - now), () -> {
            if (s.wanted == key && s.wantedAt == now) {
                s.wanted = -1;
                if (key == CLICK) {
                    click(player);
                } else {
                    go(player, key);
                }
            }
        });
    }

    private static void go(ServerPlayer player, int slot) {
        State s = state(player);
        long now = now(player);
        boolean hybrid = UshiServer.hybrid(player);
        if (hybrid && slot == UshiKit.SKY.slot() && s.sky != null) {
            open(player, s); // the blade in flight, whatever the body is doing
            return;
        }
        if (now < s.busyUntil) {
            keep(player, s, now, slot);
            return;
        }
        if (hybrid) {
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
            keep(player, s, now, CLICK); // another of the hybrid's moves is under way
            return;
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
        best = near(player, range);
        return best != null ? StyleCombat.middle(best) : block;
    }

    /** The foe nearest the look within {@code reach} of the eye and a few degrees of it, in sight; null if none. */
    static LivingEntity near(ServerPlayer player, double reach) {
        Vec3 eye = player.m_146892_();
        Vec3 look = player.m_20154_();
        double[] o = {eye.f_82479_, eye.f_82480_, eye.f_82481_};
        double[] d = {look.f_82479_, look.f_82480_, look.f_82481_};
        LivingEntity best = null;
        double bestA = Double.MAX_VALUE;
        for (LivingEntity body : ItoMoves.foes(player, eye.m_82549_(look.m_82490_(reach * 0.5)), reach * 0.5 + 2.0)) {
            Vec3 c = StyleCombat.middle(body);
            double a = UshiRules.aimed(o, d, new double[] {c.f_82479_, c.f_82480_, c.f_82481_}, Math.max(body.m_20205_(), body.m_20206_() * 0.6) * 0.5, reach);
            if (a >= 0.0 && a < bestA && NoroMoves.seen((ServerLevel) player.m_9236_(), player, eye, c)) {
                bestA = a;
                best = body;
            }
        }
        return best;
    }

    /** Whom a blow of the human's own reaches: the first foe on the look's line, or the one it would only just miss. */
    static LivingEntity reached(ServerPlayer player, double reach, double half) {
        LivingEntity body = first(player, player.m_146892_(), player.m_20154_(), reach, half, null);
        return body != null ? body : near(player, reach);
    }

    /** A short step toward whoever a blow is about to be struck at, if they stand just out of its {@code reach}. */
    static void stepIn(ServerPlayer player, double reach, int ticks) {
        LivingEntity body = near(player, reach + 2.0);
        if (body == null || player.m_20159_() || StyleCombat.middle(body).m_82554_(player.m_146892_()) <= reach - 0.6) {
            return;
        }
        Vec3 d = way(player, player.m_20182_(), body.m_20182_());
        for (int k = 0; k < ticks; k++) {
            later(player, k, () -> Carry.along(player, d.f_82479_ * 0.55, d.f_82481_ * 0.55));
        }
    }

    /** A point of the hybrid's model ({@code px}, on {@code bone}) at {@code time} of {@code clip}, in the world. */
    static Vec3 model(ServerPlayer player, String clip, double time, String bone, double[] px) {
        return model(player, clip, time, bone, px, false);
    }

    /** As above; {@code mirrored}: the clip played as in a mirror. */
    static Vec3 model(ServerPlayer player, String clip, double time, String bone, double[] px, boolean mirrored) {
        KakuRig rig = KakuRig.get();
        Vec3 feet = player.m_20182_();
        if (rig == null) {
            return feet.m_82520_(0.0, UshiRules.EYE * 0.55, 0.0).m_82549_(StyleCombat.facing(player).m_82490_(1.5));
        }
        double[] o = KakuRig.place(mirrored ? rig.mirrored(clip, time, bone, px) : rig.point(clip, time, bone, px), player.m_146908_(), 1.0);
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
        boolean landed = IronFist.hit(player, body, damage, push, 0, weight);
        if (landed) {
            ItoMoves.fx(player, RING, ++seeds, at, d, heavy ? 1 : 0, 0, heavy ? 1.25 : 0.8, 0);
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
        clip(player, clip, from, to, false);
    }

    /** As above; {@code mirrored}: its left the right. */
    static void clip(ServerPlayer player, int clip, double from, double to, boolean mirrored) {
        ItoMoves.fx(player, CLIP, clip, player.m_20182_(), new Vec3(mirrored ? 1.0 : 0.0, 0.0, 0.0), from, to, 0, 0);
    }

    static double length(String clip) {
        KakuRig rig = KakuRig.get();
        return rig == null ? 1.5 : rig.length(clip);
    }

    // ------------------------------------------------------------------------------------------------------ the human

    static void shigan(ServerPlayer player, State s, long now) {
        boolean more = s.fingers > 0 && s.fingers <= UshiRules.SHIGAN_MORE && now <= s.fingerUntil && !Powers.off(player);
        if (!more) {
            if (!open(player, UshiKit.SHIGAN)) {
                return;
            }
            ItoMoves.cool(player, UshiKit.SHIGAN, UshiRules.SHIGAN_COOL);
            s.fingers = 0;
        }
        s.fingers++;
        s.busyUntil = now + UshiRules.SHIGAN_BUSY;
        s.fingerUntil = now + UshiRules.SHIGAN_AT + UshiRules.SHIGAN_WINDOW;
        ItoMoves.animate(player, s.fingers % 2 == 1 ? "ushi_shigan" : "ushi_shigan_l");
        stepIn(player, UshiRules.SHIGAN_REACH, UshiRules.SHIGAN_AT - 1);
        later(player, UshiRules.SHIGAN_AT, () -> {
            Vec3 eye = player.m_146892_();
            LivingEntity body = reached(player, UshiRules.SHIGAN_REACH, 0.45);
            Vec3 d = body != null ? way(player, eye, StyleCombat.middle(body)) : player.m_20154_();
            Vec3 at = body != null ? StyleCombat.middle(body).m_82549_(d.m_82490_(-body.m_20205_() * 0.5)) : eye.m_82549_(d.m_82490_(1.6));
            if (body == null || !strike(player, body, more ? UshiRules.SHIGAN_MORE_DAMAGE : UshiRules.SHIGAN_DAMAGE, d.m_82490_(UshiRules.SHIGAN_PUSH),
                Hit.Weight.LIGHT, at, d, false, UshiSounds.FINGER)) {
                ItoMoves.fx(player, RING, ++seeds, at, d, 0, 0, 0.5, 0); // the finger into the air: a small breath all the same
                ItoMoves.sound(player, at, UshiSounds.FINGER, 0.7F, 1.2F);
                ItoMoves.lightning(player, at);
            }
        });
    }

    static void rankyaku(ServerPlayer player, State s, long now) {
        boolean more = now <= s.kickUntil && !Powers.off(player);
        if (!more) {
            if (!open(player, UshiKit.RANKYAKU)) {
                return;
            }
            ItoMoves.cool(player, UshiKit.RANKYAKU, UshiRules.RANKYAKU_COOL);
        }
        s.kickUntil = more ? 0 : now + UshiRules.RANKYAKU_AT + UshiRules.RANKYAKU_WINDOW;
        s.busyUntil = now + UshiRules.RANKYAKU_BUSY;
        ItoMoves.animate(player, more ? "ushi_rankyaku_l" : "ushi_rankyaku");
        later(player, UshiRules.RANKYAKU_AT - 3, () -> ItoMoves.sound(player, player.m_20182_(), UshiSounds.SWING, 0.8F, more ? 1.15F : 1.0F));
        later(player, UshiRules.RANKYAKU_AT, () -> {
            Vec3 from = player.m_20182_().m_82520_(0.0, UshiRules.RANKYAKU_LAUNCH, 0.0).m_82549_(StyleCombat.facing(player).m_82490_(UshiRules.RANKYAKU_AHEAD));
            throwBlade(player, from, way(player, from, aim(player, 24.0)), UshiRules.RANKYAKU_WIDTH, more ? UshiRules.RANKYAKU_TILT : 0.0,
                UshiRules.RANKYAKU_RANGE, more ? UshiRules.RANKYAKU_MORE_DAMAGE : UshiRules.RANKYAKU_DAMAGE, null);
        });
    }

    static void soru(ServerPlayer player, State s, long now) {
        boolean more = now <= s.soruUntil && !Powers.off(player);
        if (!more && !open(player, UshiKit.SORU) || player.m_20159_()) {
            return;
        }
        if (!more) {
            ItoMoves.cool(player, UshiKit.SORU, UshiRules.SORU_COOL);
        }
        int over = UshiRules.SORU_FROM + UshiRules.SORU_TICKS;
        s.soruUntil = more ? 0 : now + over + UshiRules.SORU_WINDOW;
        s.busyUntil = now + over + 1;
        // the way the body moves (the last tick's step), or the way it faces standing still
        double mx = player.m_20185_() - player.f_19790_;
        double mz = player.m_20189_() - player.f_19792_;
        Vec3 d = Math.sqrt(mx * mx + mz * mz) > UshiRules.SORU_MOVING ? new Vec3(mx, 0.0, mz).m_82541_() : StyleCombat.facing(player);
        ItoMoves.animate(player, "ushi_soru");
        Vec3 feet = player.m_20182_();
        ItoMoves.fx(player, DASH, ++seeds, feet, d, 0, 0, 1.0, 0);
        ItoMoves.sound(player, feet, UshiSounds.SORU, 1.0F, more ? 1.12F : 1.0F);
        ItoMoves.lightning(player, feet.m_82520_(0.0, 1.0, 0.0));
        for (int k = 0; k < UshiRules.SORU_TICKS; k++) {
            later(player, UshiRules.SORU_FROM + k, () -> Carry.along(player, d.f_82479_ * UshiRules.SORU_SPEED, d.f_82481_ * UshiRules.SORU_SPEED));
        }
        later(player, over, () -> Carry.along(player, d.f_82479_ * 0.15, d.f_82481_ * 0.15)); // the short skid
    }

    static void oneTwo(ServerPlayer player, State s, long now) {
        if (!open(player, UshiKit.ONE_TWO)) {
            return;
        }
        ItoMoves.cool(player, UshiKit.ONE_TWO, UshiRules.ONE_TWO_COOL);
        s.busyUntil = now + UshiRules.JAB_AT + UshiRules.CROSS_GAP + 4;
        ItoMoves.animate(player, "ushi_one_two");
        stepIn(player, UshiRules.ONE_TWO_REACH, UshiRules.JAB_AT);
        LivingEntity[] target = new LivingEntity[1];
        later(player, UshiRules.JAB_AT, () -> {
            LivingEntity body = reached(player, UshiRules.ONE_TWO_REACH, 0.5);
            target[0] = body;
            fist(player, body, UshiRules.JAB_DAMAGE, false);
        });
        later(player, UshiRules.JAB_AT + 2, () -> stepIn(player, UshiRules.ONE_TWO_REACH, 2));
        later(player, UshiRules.JAB_AT + UshiRules.CROSS_GAP, () -> {
            LivingEntity body = target[0];
            if (body == null || !body.m_6084_()
                || StyleCombat.middle(body).m_82554_(player.m_146892_()) > UshiRules.ONE_TWO_REACH + body.m_20205_() + 0.5) {
                body = reached(player, UshiRules.ONE_TWO_REACH, 0.5);
            }
            fist(player, body, UshiRules.CROSS_DAMAGE, true);
        });
    }

    /** One of the Heavy One-Two's fists: into {@code body}, or through the air ahead. */
    static void fist(ServerPlayer player, LivingEntity body, float damage, boolean heavy) {
        Vec3 eye = player.m_146892_();
        ItoMoves.sound(player, eye, UshiSounds.SWING, heavy ? 0.8F : 0.55F, heavy ? 0.95F : 1.3F);
        if (body == null) {
            Vec3 at = eye.m_82549_(player.m_20154_().m_82490_(1.4)).m_82520_(0.0, -0.2, 0.0);
            ItoMoves.fx(player, RING, ++seeds, at, player.m_20154_(), 0, 0, heavy ? 0.7 : 0.4, 0);
            return;
        }
        Vec3 d = way(player, eye, StyleCombat.middle(body));
        Vec3 at = StyleCombat.middle(body).m_82549_(d.m_82490_(-body.m_20205_() * 0.5));
        strike(player, body, damage, heavy ? thrown(d, UshiRules.CROSS_THROW) : d.m_82490_(UshiRules.JAB_PUSH), heavy ? Hit.Weight.HEAVY : null, at, d,
            heavy, heavy ? UshiSounds.HEAVY : UshiSounds.HIT);
    }

    // ------------------------------------------------------------------------------------------------------ the hybrid

    static void jab(ServerPlayer player, State s, long now) {
        s.step = UshiRules.JAB;
        s.stepAt = now;
        s.queued = false;
        clip(player, UshiRules.CLIP_PUNCH, 0.0, UshiRules.JAB_END);
        ItoMoves.sound(player, player.m_146892_(), UshiSounds.SWING, 0.7F, 0.85F);
        later(player, UshiRules.jabHit(), () -> punch(player, UshiRules.JAB_HIT, "hand_l", KakuRig.FIST_L, UshiRules.PUNCH_DAMAGE, false));
    }

    static void cross(ServerPlayer player, State s, long now) {
        s.step = UshiRules.CROSS;
        s.stepAt = now;
        s.queued = false;
        clip(player, UshiRules.CLIP_PUNCH, UshiRules.JAB_END, UshiRules.PUNCH_END);
        ItoMoves.sound(player, player.m_146892_(), UshiSounds.SWING, 0.8F, 0.75F);
        later(player, UshiRules.crossHit(), () -> punch(player, UshiRules.CROSS_HIT, "hand_r", KakuRig.FIST_R, UshiRules.CROSS_M1_DAMAGE, true));
    }

    /** One long-reach punch: from the fist toward the aim, a narrow line reaching {@link UshiRules#PUNCH_REACH} from the body's axis. */
    static void punch(ServerPlayer player, double time, String bone, double[] px, float damage, boolean cross) {
        Vec3 fist = model(player, UshiRules.PUNCH, time, bone, px);
        Vec3 d = way(player, fist, aim(player, 12.0));
        Vec3 feet = player.m_20182_();
        double out = Math.sqrt((fist.f_82479_ - feet.f_82479_) * (fist.f_82479_ - feet.f_82479_) + (fist.f_82481_ - feet.f_82481_) * (fist.f_82481_ - feet.f_82481_));
        double length = Math.max(0.8, UshiRules.PUNCH_REACH - out + 0.6);
        ShipStrikes.line(player, fist, fist.m_82549_(d.m_82490_(length)), UshiRules.PUNCH_HALF, damage);
        LivingEntity body = first(player, fist, d, length, UshiRules.PUNCH_HALF, null);
        if (body != null) {
            Vec3 at = StyleCombat.middle(body).m_82549_(d.m_82490_(-body.m_20205_() * 0.5));
            strike(player, body, damage, thrown(d, cross ? 1.0 : 0.6), Hit.Weight.MEDIUM, at, d, cross, cross ? UshiSounds.HEAVY : UshiSounds.HIT);
        } else {
            ItoMoves.fx(player, RING, ++seeds, fist.m_82549_(d.m_82490_(0.5)), d, 0, 0, 0.7, 0);
            ItoMoves.lightning(player, fist);
        }
    }

    /** A move of the hybrid's begun: its cooldown, its clip on every client, the body free again {@code blow} ticks from now and a little. */
    static boolean begin(ServerPlayer player, State s, long now, FruitMove move, int cool, String clip, int clipId, int blow) {
        long jab = s.stepAt + UshiRules.ticks(UshiRules.JAB_END);
        if (s.step != UshiRules.NONE && now < jab) {
            if (open(player, move)) {
                s.busyUntil = jab; // the punch under way first, and no other behind it
                s.queued = false;
                hold(player, s, now, move.slot());
            }
            return false;
        }
        if (!open(player, move)) {
            return false;
        }
        ItoMoves.cool(player, move, cool);
        s.step = UshiRules.NONE;
        s.queued = false;
        s.busyUntil = now + blow + UshiRules.RECOVER;
        clip(player, clipId, 0.0, length(clip));
        return true;
    }

    /** X: the head drawn back and the nose fired; held in that pose the neck is drawn into the body, and let go it is the Giraffe Cannon. */
    static void bigan(ServerPlayer player, State s, long now) {
        int blow = UshiRules.ticks(UshiRules.BIGAN_AT);
        if (!begin(player, s, now, UshiKit.BIGAN, UshiRules.BIGAN_COOL, UshiRules.BIGAN, UshiRules.CLIP_BIGAN, blow)) {
            return;
        }
        int wait = UshiRules.ticks(UshiRules.CANNON_HOLD);
        later(player, wait, () -> {
            if (held(player, UshiKit.BIGAN.slot())) {
                s.busyUntil = now(player) + UshiRules.CANNON_MOST + 20;
                ItoMoves.fx(player, HOLD, UshiRules.CLIP_BIGAN, player.m_20182_(), Vec3.f_82478_, UshiRules.CANNON_HOLD, 1, 0, 0);
                draw(player, s, 0);
            } else {
                later(player, blow - wait, () -> shoot(player, 0.0));
            }
        });
    }

    /** The neck drawn in for {@code held} ticks now: let go as the key is, or once it can be held no longer. */
    static void draw(ServerPlayer player, State s, int held) {
        if (held == UshiRules.CANNON_LEAST) {
            ItoMoves.sound(player, player.m_20182_().m_82520_(0.0, 3.6, 0.0), UshiSounds.DRAW, 0.9F, 1.0F);
        }
        if (held < UshiRules.CANNON_MOST && held(player, UshiKit.BIGAN.slot()) && !Powers.off(player)) {
            later(player, 1, () -> draw(player, s, held + 1));
            return;
        }
        double c = UshiRules.cannon(held);
        int at = UshiRules.ticks(UshiRules.BIGAN_AT - UshiRules.CANNON_FROM);
        ItoMoves.cool(player, UshiKit.BIGAN, (int) UshiRules.lerp(UshiRules.BIGAN_COOL, UshiRules.CANNON_COOL, c));
        s.busyUntil = now(player) + at + UshiRules.RECOVER + (int) (4.0 * c);
        clip(player, UshiRules.CLIP_BIGAN, UshiRules.CANNON_FROM, length(UshiRules.BIGAN));
        later(player, at, () -> shoot(player, c));
    }

    /** The nose fired: {@code c} how much of a cannon it is. The plain shot stops in the first foe; the cannon goes through all, up to a wall. */
    static void shoot(ServerPlayer player, double c) {
        ServerLevel level = (ServerLevel) player.m_9236_();
        double range = UshiRules.lerp(UshiRules.BIGAN_RANGE, UshiRules.CANNON_RANGE, c);
        double half = UshiRules.lerp(UshiRules.BIGAN_HALF, UshiRules.CANNON_HALF, c);
        float damage = (float) UshiRules.lerp(UshiRules.BIGAN_DAMAGE, UshiRules.CANNON_DAMAGE, c);
        Vec3 nose = model(player, UshiRules.BIGAN, UshiRules.BIGAN_AT, "head", KakuRig.NOSE);
        Vec3 d = way(player, nose, aim(player, range + 7.0));
        BlockHitResult wall = Hulls.clip(level, nose, nose.m_82549_(d.m_82490_(range)), player);
        double reach = wall.m_6662_() == HitResult.Type.BLOCK ? Math.max(0.5, wall.m_82450_().m_82554_(nose)) : range;
        Set<Integer> struck = new HashSet<>();
        double far = reach;
        for (int k = 0; k < (c > 0.0 ? 24 : 1); k++) {
            LivingEntity body = first(player, nose, d, reach, half, struck);
            if (body == null) {
                break;
            }
            struck.add(body.m_19879_());
            Vec3 at = StyleCombat.middle(body).m_82549_(d.m_82490_(-body.m_20205_() * 0.5));
            strike(player, body, damage, thrown(d, UshiRules.lerp(UshiRules.BIGAN_THROW, UshiRules.CANNON_THROW, c)), Hit.Weight.HEAVY, at, d, true,
                UshiSounds.HEAVY);
            if (c <= 0.0) {
                far = Math.max(1.0, Math.min(reach, at.m_82554_(nose) + 0.4));
            }
        }
        ItoMoves.fx(player, PRESSURE, ++seeds, nose, d, half, 0, far, 0);
        ItoMoves.sound(player, nose, c > 0.35 ? UshiSounds.CANNON : UshiSounds.NOSE, 1.2F, c > 0.35 ? 1.08F - (float) (0.12 * c) : 1.0F);
        ItoMoves.lightning(player, nose);
        ShipStrikes.line(player, nose, nose.m_82549_(d.m_82490_(reach)), half, damage);
        if (c <= 0.0) {
            return;
        }
        Vec3 end = nose.m_82549_(d.m_82490_(Math.max(0.4, reach - 0.4)));
        double radius = UshiRules.lerp(1.2, UshiRules.CANNON_BURST, c);
        later(player, (int) Math.round(com.hexhaki.piece.ushi.UshiArt.flight(reach)), () -> {
            ItoMoves.fx(player, BURST, ++seeds, end, d, 0, 0, radius, 0);
            ConquerorAura.exploded(player, level, end, radius);
            for (LivingEntity body : ItoMoves.foes(player, end, radius)) {
                if (struck.add(body.m_19879_())) {
                    Vec3 out = way(player, end, StyleCombat.middle(body));
                    IronFist.hit(player, body, (float) (UshiRules.CANNON_BURST_DAMAGE * c), new Vec3(out.f_82479_ * 0.4, 0.25, out.f_82481_ * 0.4), 0,
                        Hit.Weight.MEDIUM);
                }
            }
        });
        Carry.along(player, -d.f_82479_ * 0.4 * c, -d.f_82481_ * 0.4 * c); // the gun's kick
    }

    /** C: the neck swung through its arc, and, pressed again, back the other way. */
    static void sweep(ServerPlayer player, State s, long now) {
        int from = UshiRules.ticks(UshiRules.SWEEP_FROM);
        int to = UshiRules.ticks(UshiRules.SWEEP_TO);
        boolean back = now <= s.backUntil && s.step == UshiRules.NONE && !Powers.off(player);
        int skip = back ? UshiRules.ticks(UshiRules.BACK_FROM) : 0;
        if (back) {
            s.busyUntil = now + to - skip + UshiRules.RECOVER;
            clip(player, UshiRules.CLIP_SWEEP, UshiRules.BACK_FROM, length(UshiRules.SWEEP), true);
        } else if (!begin(player, s, now, UshiKit.SWEEP, UshiRules.SWEEP_COOL, UshiRules.SWEEP, UshiRules.CLIP_SWEEP, to)) {
            return;
        }
        s.backUntil = back ? 0 : now + to + UshiRules.BACK_WINDOW;
        Set<Integer> struck = new HashSet<>();
        later(player, Math.max(0, from - skip - 2), () -> ItoMoves.sound(player, player.m_146892_(), UshiSounds.NECK, 1.1F, back ? 1.1F : 1.0F));
        for (int t = from; t <= to; t++) {
            double a = Math.max(UshiRules.SWEEP_FROM, (t - 1) / 20.0);
            double b = Math.min(UshiRules.SWEEP_TO, t / 20.0);
            later(player, t - skip, () -> sweepTick(player, a, b, struck, back));
        }
        later(player, (from + to) / 2 - skip, () -> ItoMoves.fx(player, GALE, ++seeds, player.m_20182_().m_82520_(0.0, 3.4, 0.0), StyleCombat.facing(player),
            back ? -1 : 1, 0, UshiRules.SWEEP_REACH, 0));
    }

    /** The bearing of the hybrid's head (degrees, + to its left) at {@code time} of the neck sweep, or of the swing back. */
    static double headBearing(double time, boolean back) {
        KakuRig rig = KakuRig.get();
        double bearing;
        if (rig == null) {
            bearing = -90.0 + 180.0 * (time - UshiRules.SWEEP_FROM) / (UshiRules.SWEEP_TO - UshiRules.SWEEP_FROM);
        } else {
            double[] p = rig.point(UshiRules.SWEEP, time, "head", KakuRig.NOSE);
            bearing = Math.toDegrees(Math.atan2(-p[0], -p[2]));
        }
        return back ? -bearing : bearing;
    }

    /** One tick of the neck sweep: every foe the head passes between {@code a} and {@code b} seconds is struck once, thrown its way. */
    static void sweepTick(ServerPlayer player, double a, double b, Set<Integer> struck, boolean back) {
        double from = headBearing(a, back);
        double to = headBearing(b, back);
        Vec3 feet = player.m_20182_();
        Vec3 f = StyleCombat.facing(player);
        Vec3 left = new Vec3(f.f_82481_, 0.0, -f.f_82479_);
        Vec3 head = model(player, UshiRules.SWEEP, b, "head", KakuRig.NOSE, back);
        Vec3 chest = feet.m_82520_(0.0, 3.0, 0.0);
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
            if (!UshiRules.swept(bearing, flat, from, to) || !NoroMoves.seen((ServerLevel) player.m_9236_(), player, chest, c)) {
                continue;
            }
            struck.add(body.m_19879_());
            double r = Math.toRadians(bearing);
            double sign = to >= from ? 1.0 : -1.0;
            // the tangent of the swing at the body's bearing: sideways, the way the head goes
            Vec3 side = f.m_82490_(-Math.sin(r) * sign).m_82549_(left.m_82490_(Math.cos(r) * sign));
            strike(player, body, back ? UshiRules.BACK_DAMAGE : UshiRules.SWEEP_DAMAGE, thrown(side, UshiRules.SWEEP_THROW), Hit.Weight.HEAVY, c, side, true,
                UshiSounds.HEAVY);
        }
    }

    /** V: a blade of air off the kicking hoof; pressed again while it flies, it opens. */
    static void sky(ServerPlayer player, State s, long now) {
        int blow = UshiRules.ticks(UshiRules.SKY_AT);
        if (!begin(player, s, now, UshiKit.SKY, UshiRules.SKY_COOL, UshiRules.SKY, UshiRules.CLIP_SKY, blow)) {
            return;
        }
        later(player, blow - 4, () -> ItoMoves.sound(player, player.m_20182_(), UshiSounds.SWING, 0.9F, 0.7F));
        later(player, blow, () -> {
            Vec3 hoof = model(player, UshiRules.SKY, UshiRules.SKY_AT, "foot_r", KakuRig.HOOF_R);
            Vec3 d = way(player, hoof, aim(player, 24.0));
            s.sky = new Sky();
            throwBlade(player, hoof, d, UshiRules.SKY_WIDTH, 0.0, UshiRules.SKY_RANGE, UshiRules.SKY_DAMAGE, s.sky);
        });
    }

    /** The Sky Slicer in flight opened to its full span. */
    static void open(ServerPlayer player, State s) {
        Sky sky = s.sky;
        if (sky.opened < 0) {
            sky.opened = sky.tick;
            ItoMoves.fx(player, OPEN, sky.seed, player.m_20182_(), Vec3.f_82478_, 0, 0, 0, 0);
            ItoMoves.sound(player, player.m_146892_(), UshiSounds.OPEN, 1.0F, 1.0F);
        }
    }

    /** B: the heel brought down; high in the air the whole body comes down on it, the harder the further it fell. */
    static void axe(ServerPlayer player, State s, long now) {
        Vec3 feet = player.m_20182_();
        boolean high = !player.m_20096_() && !player.m_20159_() && !player.m_20069_()
            && ItoMoves.ground((ServerLevel) player.m_9236_(), feet, 0.5, UshiRules.DIVE_LEAST) == null;
        int blow = UshiRules.ticks(UshiRules.AXE_AT);
        if (!begin(player, s, now, UshiKit.AXE, UshiRules.AXE_COOL, UshiRules.AXE, UshiRules.CLIP_AXE, blow)) {
            return;
        }
        if (high) {
            s.busyUntil = now + UshiRules.DIVE_MOST + 20;
            clip(player, UshiRules.CLIP_AXE, UshiRules.DIVE_HOLD - 0.3, length(UshiRules.AXE));
            ItoMoves.fx(player, HOLD, UshiRules.CLIP_AXE, feet, Vec3.f_82478_, UshiRules.DIVE_HOLD, 0, 0, 0);
            dive(player, s, feet.f_82480_, 0);
            return;
        }
        later(player, blow - 4, () -> ItoMoves.sound(player, player.m_20182_(), UshiSounds.NECK, 0.8F, 1.3F));
        later(player, blow, () -> heel(player, 0.0));
    }

    /** The body coming down {@code t} ticks after it began at the height {@code top}, steered a little by the look, until something is under it. */
    static void dive(ServerPlayer player, State s, double top, int t) {
        Vec3 feet = player.m_20182_();
        boolean down = t > 3 && (player.m_20096_() || player.m_20069_()
            || ItoMoves.ground((ServerLevel) player.m_9236_(), feet, 0.3, 0.9) != null);
        if (down || t >= UshiRules.DIVE_MOST) {
            int at = UshiRules.ticks(UshiRules.AXE_AT - 0.9);
            s.busyUntil = now(player) + at + UshiRules.RECOVER + 3;
            clip(player, UshiRules.CLIP_AXE, 0.9, length(UshiRules.AXE));
            later(player, at, () -> heel(player, top - player.m_20186_()));
            return;
        }
        Vec3 f = StyleCombat.facing(player);
        // hung for a moment with the leg up, then down
        StyleCombat.push(player, new Vec3(f.f_82479_ * 0.25, t < 4 ? 0.12 : -UshiRules.DIVE_SPEED * Math.min(1.0, (t - 3) / 3.0), f.f_82481_ * 0.25));
        player.f_19789_ = 0.0F;
        if (t == 4) {
            ItoMoves.sound(player, feet, UshiSounds.NECK, 1.0F, 0.85F);
        }
        later(player, 1, () -> dive(player, s, top, t + 1));
    }

    /** The heel landing 2 blocks ahead after a fall of {@code fallen} blocks: the blast, the ground broken if it is there, those at its middle staggered. */
    static void heel(ServerPlayer player, double fallen) {
        ServerLevel level = (ServerLevel) player.m_9236_();
        double radius = UshiRules.diveRadius(fallen);
        float damage = UshiRules.diveDamage(fallen);
        Vec3 ahead = player.m_20182_().m_82549_(StyleCombat.facing(player).m_82490_(UshiRules.AXE_AHEAD));
        Vec3 ground = AlloMoves.close(player, ahead);
        Vec3 at = ground != null ? ground : ahead;
        player.f_19789_ = 0.0F;
        ItoMoves.fx(player, SLAM, ++seeds, at, Vec3.f_82478_, ground != null ? 1 : 0, 0, radius, 0);
        ItoMoves.sound(player, at, UshiSounds.HEEL, 1.3F, 1.05F - (float) (0.05 * Math.min(4.0, radius - 2.0)));
        if (ground != null) {
            com.hexhaki.fx.Impact.quake(level, at, radius * 3.0, (float) Math.min(0.8, 0.3 + 0.05 * fallen), 8);
        }
        ConquerorAura.exploded(player, level, at, radius); // the Conqueror's lightning out of the landing
        ShipStrikes.sphere(player, at, radius, damage);
        double[] centre = {at.f_82479_, at.f_82480_, at.f_82481_};
        for (LivingEntity body : ItoMoves.foes(player, at, radius + 1.0)) {
            Vec3 c = StyleCombat.middle(body);
            if (!UshiRules.blasted(centre, new double[] {c.f_82479_, c.f_82480_, c.f_82481_}, body.m_20205_() * 0.5, radius)) {
                continue;
            }
            Vec3 out = way(player, at, c);
            Vec3 push = new Vec3(out.f_82479_ * 0.35, 0.42 + Math.min(0.35, 0.03 * fallen), out.f_82481_ * 0.35);
            if (IronFist.hit(player, body, damage, push, 0, Hit.Weight.HEAVY)) {
                double flat = Math.sqrt((c.f_82479_ - at.f_82479_) * (c.f_82479_ - at.f_82479_) + (c.f_82481_ - at.f_82481_) * (c.f_82481_ - at.f_82481_));
                if (flat <= UshiRules.AXE_CENTRE + body.m_20205_() * 0.5) {
                    int ticks = CrowdControl.hard(body, player, UshiRules.AXE_STAGGER);
                    if (ticks > 0) {
                        Clashes.stagger(body, now(player), ticks); // a boss is never staggered (BossGuard, at its door)
                    }
                }
            }
        }
    }

    // ------------------------------------------------------------------------------------------------------ the blades

    /**
     * A blade of air from {@code from} along {@code d}: flown {@code range} at Storm Leg's speed, stopped at the first solid block (it
     * cuts no terrain), its span tilted {@code tilt} degrees from level, cutting every foe under it once; {@code sky}: the Sky Slicer, which may
     * be opened on the way (null: the human's).
     */
    static void throwBlade(ServerPlayer player, Vec3 from, Vec3 d, double width, double tilt, double range, float damage, Sky sky) {
        boolean hybrid = sky != null;
        ServerLevel level = (ServerLevel) player.m_9236_();
        BlockHitResult wall = Hulls.clip(level, from, from.m_82549_(d.m_82490_(range)), player);
        double reach = wall.m_6662_() == HitResult.Type.BLOCK ? Math.max(0.5, wall.m_82450_().m_82554_(from)) : range;
        int flight = UshiRules.flight(reach);
        int seed = ++seeds;
        if (hybrid) {
            sky.seed = seed;
        }
        ItoMoves.fx(player, BLADE, seed, from, d, width, tilt, reach, flight);
        ItoMoves.sound(player, from, UshiSounds.BLADE, hybrid ? 1.2F : 0.9F, hybrid ? 0.85F : 1.1F);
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
                if (hybrid) {
                    sky.tick = tick;
                    if (tick == flight && state(player).sky == sky) {
                        state(player).sky = null;
                    }
                }
                double a = Math.min(reach, UshiRules.BLADE_SPEED * (tick - 1));
                double b = Math.min(reach, UshiRules.BLADE_SPEED * tick);
                Vec3 p = from.m_82549_(d.m_82490_(a));
                ClashFlights.Met met = ClashFlights.sweep(clash, p, from.m_82549_(d.m_82490_(b)));
                if (met != null && met.stopped()) {
                    // met and spent in the clash: it breaks up where they met, harming no one
                    spent[0] = true;
                    if (hybrid && state(player).sky == sky) {
                        state(player).sky = null;
                    }
                    ItoMoves.fx(player, BLADE_END, seed, met.at(), d, 0, 0, 0, 0);
                    ConquerorAura.exploded(player, level, met.at(), 1.2);
                    ClashFlights.close(clash);
                    return;
                }
                if (met != null) {
                    left[0] = (float) met.left();
                }
                double span = hybrid && sky.opened >= 0 ? UshiRules.skyWidth(tick - sky.opened) : width;
                bladeTick(player, p, d, b - a, span, tilt, damage * left[0], struck, seed);
                if (tick == flight) {
                    ItoMoves.fx(player, BLADE_END, seed, from.m_82549_(d.m_82490_(reach)), d, 0, 0, 0, 0);
                    ClashFlights.close(clash);
                }
            });
        }
    }

    /** The blade's sweep this tick: from {@code p} along {@code d} for {@code step}; every foe within its span is cut, each once. */
    static void bladeTick(ServerPlayer player, Vec3 p, Vec3 d, double step, double width, double tilt, float damage, Set<Integer> struck, int seed) {
        Vec3 flat = new Vec3(d.f_82479_, 0.0, d.f_82481_);
        Vec3 side = flat.m_82556_() < 1.0E-6 ? new Vec3(1, 0, 0) : new Vec3(-flat.f_82481_, 0.0, flat.f_82479_).m_82541_();
        Vec3 up = side.m_82537_(d).m_82541_();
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
            Vec3 off = c.m_82546_(p);
            if (UshiRules.along(o, dd, step, half, new double[] {c.f_82479_, c.f_82480_, c.f_82481_}, r) >= 0.0
                && LucciRules.underBlade(off.m_82526_(side), off.m_82526_(up), width + r * 2.0, tilt, BLADE_THICK + r)) {
                cut.add(body);
            }
        }
        for (LivingEntity body : cut) {
            struck.add(body.m_19879_());
            Vec3 c = StyleCombat.middle(body);
            if (IronFist.hit(player, body, damage, thrown(d, 1.2), 0, Hit.Weight.MEDIUM)) {
                ItoMoves.fx(player, CUT, seed, c, d, tilt, 0, 0, 0);
                ItoMoves.sound(player, c, UshiSounds.CUT, 1.0F, 1.0F);
                ItoMoves.lightning(player, c);
            }
        }
    }
}
