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
import com.hexhaki.piece.lucci.LucciForm;
import com.hexhaki.piece.lucci.LucciRules;
import com.hexhaki.piece.lucci.LucciScene;
import com.hexhaki.piece.lucci.LucciSounds;
import com.hexhaki.piece.style.Hit;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * The Neko Neko no Mi's moves on the server (lucci/LucciRules holds the numbers, lucci/LucciForm the clips and their moments). The
 * human's are thrown on player clips (tools/lucci_anims.py); the forms' play the models' own clips on every client (S2CUoFx
 * {@link #CLIP}) and land on the moments their pose beats give. Blows are the fruit's own damage (the PvP layer counts them by the Fruit
 * attribute), felt through the original's impact; every hold, stagger and throw asks the bosses' guard at its door and goes through the
 * shared crowd control. Effects go out as S2CUoFx 781 to 799 (client/lucci/LucciFx draws them). A change of form drops every blow still
 * to land ({@link #forget}); cooldowns are the fruit's own and stay.
 */
@Mod.EventBusSubscriber(modid = "hexhaki")
public final class LucciMoves {
    /** A form's clip: id its number (LucciForm.CLIPS), bx 1 held looping (id -1: the hold let go). */
    public static final int CLIP = 781;
    /** A ring of shock where a blow lands: a its way, size its radius, bx 1 heavy. */
    public static final int RING = 782;
    /** What a {@link #RING} is: a light blow through a body, a heavy one torn through it, the air alone, a blow stopped on Iron Guard. */
    public static final int LIGHT = 0;
    public static final int HEAVY = 1;
    public static final int AIR = 2;
    public static final int WARD = 3;
    /** A blade of air: id its seed, a its flight, bx its width, by its tilt (degrees), size its reach, ticks how long it is there (it hangs where its reach ends). */
    public static final int BLADE = 783;
    /** A blade stopped: id its seed, x, y, z where. */
    public static final int BLADE_END = 784;
    /** Rokuogan's shockwave: x, y, z the fists, a its way, size its reach, bx its half-angle, by 1 the awakened form's. */
    public static final int CONE = 785;
    /** Cross Cut's blades meeting: x, y, z where, a their flight, bx their tilt either side of level, size the explosion's radius. */
    public static final int MEET = 786;
    /** Tekkai Breaker's stomp: x, y, z the ground, size its radius; bx 1 no ground there: the blow bursts in the air. */
    public static final int STOMP = 787;
    /** A slip's afterimage: x, y, z where the feet were, a the way it went, size the body's height. */
    public static final int SLIP = 788;
    /** A body cut by a blade: x, y, z its middle, a the blade's flight. */
    public static final int CUT = 789;
    /** Soru's two puffs of dust where it began: x, y, z the feet, a its way. */
    public static final int DUST = 790;
    /** The form drawn facing bx (degrees of yaw) for {@code ticks} (its facing locked), or free again (ticks 0). */
    public static final int FACE = 791;
    /** The launch of a blade: a burst of air at the kicking foot, a its way, size the blade's width. */
    public static final int LAUNCH = 792;

    /** One user's moves under way. */
    static final class State {
        /** Changes whenever the form does or a move is dropped: a blow scheduled before it never lands. */
        int generation;
        long busyUntil;
        long kamieUntil = -1;
        long guardFrom = -1;
        long guardUntil = -1;
        long counterUntil = -1;
        LivingEntity blocked;
        long soruUntil = -1;
        boolean soruStopped;
        /** A body held in the paws, until when, and the clip whose paws hold it since when. */
        LivingEntity held;
        long heldUntil = -1;
        int heldClip;
        long heldFrom;
    }

    private static final Map<UUID, State> STATES = WorldMemory.of(new HashMap<>());
    private static int seeds;

    private LucciMoves() {
    }

    static State state(ServerPlayer player) {
        return STATES.computeIfAbsent(player.m_20148_(), k -> new State());
    }

    static long now(ServerPlayer player) {
        return player.m_9236_().m_46467_();
    }

    /** A change of form, death or leaving: every blow still to land dropped, the windows shut, the body held let go. */
    static void forget(ServerPlayer player) {
        State s = STATES.get(player.m_20148_());
        if (s != null) {
            s.generation++;
            s.busyUntil = 0;
            s.kamieUntil = s.guardUntil = s.counterUntil = s.soruUntil = s.heldUntil = -1;
            s.guardFrom = -1;
            s.held = null;
            s.blocked = null;
        }
        AwakenedMoves.forget(player);
    }

    static void gone(ServerPlayer player) {
        STATES.remove(player.m_20148_());
        AwakenedMoves.gone(player);
    }

    static void clear() {
        STATES.clear();
        AwakenedMoves.clear();
    }

    /** {@code action} {@code ticks} from now, unless the move is dropped first. */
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

    static int phase(ServerPlayer player) {
        return LucciServer.phase(player);
    }

    static boolean awakened(ServerPlayer player) {
        return LucciForm.awakened(phase(player));
    }

    // ------------------------------------------------------------------------------------------------------ the keys

    /** One of the six keys ({@code key} 0 X to 5 M) down: the move of the form the user is in. */
    static void press(ServerPlayer player, int key) {
        if (key < 0) {
            return;
        }
        State s = state(player);
        long now = now(player);
        int phase = phase(player);
        if (LucciForm.hybrid(phase) && key == 0 && now <= s.counterUntil) {
            guardShigan(player, s, now); // Iron Guard's answer instead of the barrage
            return;
        }
        if (phase == LucciForm.HUMAN && key == 0 && now <= s.soruUntil && !s.soruStopped) {
            if (open(player, LucciKit.SHIGAN)) {
                s.soruStopped = true; // Soru stopped short into the Shigan
                Vec3 v = player.m_20184_();
                Carry.along(player, v.f_82479_ * 0.1, v.f_82481_ * 0.1);
                s.busyUntil = 0;
                shigan(player, s, now);
            }
            return;
        }
        if (now < s.busyUntil) {
            return;
        }
        if (phase == LucciForm.HUMAN) {
            switch (key) {
                case 0 -> shigan(player, s, now);
                case 1 -> rankyaku(player, s, now);
                case 2 -> soru(player, s, now);
                case 3 -> tekkai(player, s, now);
                case 4 -> kamie(player, s, now);
                case 5 -> cross(player, s, now);
                default -> {
                }
            }
        } else if (LucciForm.hybrid(phase)) {
            switch (key) {
                case 0 -> barrage(player, s, now);
                case 1 -> rake(player, s, now);
                case 2 -> pounce(player, s, now);
                case 3 -> wheel(player, s, now);
                case 4 -> guard(player, s, now);
                case 5 -> rokuogan(player, s, now);
                default -> {
                }
            }
        } else if (LucciForm.awakened(phase)) {
            AwakenedMoves.press(player, key, now); // HexB1tDev's own kit for the awakened form (server/AwakenedMoves)
        }
    }

    /** A key let go: Iron Guard's brace ends with N. */
    static void release(ServerPlayer player, int key) {
        State s = STATES.get(player.m_20148_());
        if (s != null && key == 4 && s.guardUntil >= now(player)) {
            endGuard(player, s);
        }
        if (key == 0) {
            AwakenedMoves.release(player); // Finger Pistol let go
        }
    }

    /** The attack button: the awakened form's Six Styles (server/AwakenedMoves). */
    static void click(ServerPlayer player) {
        if (awakened(player)) {
            AwakenedMoves.click(player);
        }
    }

    /** Each tick of the user (server/LucciServer): the guard's end, the body held kept in front. */
    static void tick(ServerPlayer player) {
        AwakenedMoves.tick(player);
        State s = STATES.get(player.m_20148_());
        if (s == null) {
            return;
        }
        long now = now(player);
        if (s.guardUntil >= 0 && now > s.guardUntil) {
            endGuard(player, s);
        }
        if (s.held != null) {
            if (now > s.heldUntil || !s.held.m_6084_() || s.held.m_9236_() != player.m_9236_()) {
                s.held = null;
            } else {
                grip(player, s);
            }
        }
    }

    // ------------------------------------------------------------------------------------------------------ the helpers

    /** The fruit's blow: its damage (the Fruit attribute's in PvP), then the original's impact of {@code weight} (null: a nudge). */
    static boolean hit(ServerPlayer player, LivingEntity body, float damage, Vec3 push, Hit.Weight weight) {
        body.f_19802_ = 0;
        if (!body.m_6469_(StyleCombat.of(player), damage)) {
            return false;
        }
        if (weight == null) {
            StyleCombat.push(body, body.m_20184_().m_82490_(0.2).m_82549_(push));
        } else {
            com.hexhaki.fx.Impact.hit(player, body, StyleCombat.spec(weight, push));
            Blows.felt(player, body, weight, IronFist.flat(player), push);
        }
        return true;
    }

    /** A blow with its front of struck air, its sound (null: the move's own is enough) and the Conqueror's lightning where it lands. */
    static boolean strike(ServerPlayer player, LivingEntity body, float damage, Vec3 push, Hit.Weight weight, Vec3 d, boolean heavy, String sound) {
        Vec3 at = StyleCombat.middle(body).m_82549_(d.m_82490_(-body.m_20205_() * 0.5));
        boolean landed = hit(player, body, damage, push, weight);
        if (landed) {
            ItoMoves.fx(player, RING, ++seeds, at, d, heavy ? HEAVY : LIGHT, 0, heavy ? 1.0 : 0.8, 0);
            if (sound != null) {
                ItoMoves.sound(player, at, sound, 1.0F, 0.93F + player.m_217043_().m_188501_() * 0.14F);
            }
            ItoMoves.lightning(player, at);
        }
        return landed;
    }

    /** A throw of {@code blocks} along the flat of {@code d}. */
    static Vec3 thrown(Vec3 d, double blocks) {
        double[] t = LucciRules.throwing(blocks);
        Vec3 flat = new Vec3(d.f_82479_, 0.0, d.f_82481_);
        flat = flat.m_82556_() < 1.0E-6 ? Vec3.f_82478_ : flat.m_82541_();
        return new Vec3(flat.f_82479_ * t[0], t[1], flat.f_82481_ * t[0]);
    }

    /** A brief stagger through the shared crowd control (a boss never: Clashes.stagger asks the guard). */
    static void stagger(ServerPlayer player, LivingEntity body, int ticks) {
        int t = CrowdControl.hard(body, player, ticks);
        if (t > 0) {
            Clashes.stagger(body, now(player), t);
        }
    }

    /** What the user aims at within {@code range}: the first foe along the look, else the first block, else the look's end. */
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
        return best != null && bestD <= block.m_82557_(eye) + 1.0 ? StyleCombat.middle(best) : block;
    }

    static Vec3 way(ServerPlayer player, Vec3 from, Vec3 to) {
        Vec3 d = to.m_82546_(from);
        return d.m_82556_() < 1.0E-6 ? StyleCombat.facing(player) : d.m_82541_();
    }

    /** The form's chest (its shoulders' height of the form, the human's chest), {@code ahead} blocks out along the facing. */
    static Vec3 chest(ServerPlayer player, double ahead) {
        double up = phase(player) == LucciForm.HUMAN ? 1.3 : awakened(player) ? LucciForm.AWAKENED_CHEST : LucciForm.CHEST;
        return player.m_20182_().m_82520_(0.0, up, 0.0).m_82549_(StyleCombat.facing(player).m_82490_(ahead));
    }

    /** The first foe along a line from {@code from} along {@code d} (unit), {@code length} long and {@code half} wide. */
    static LivingEntity first(ServerPlayer player, Vec3 from, Vec3 d, double length, double half) {
        List<LivingEntity> all = lane(player, from, d, length, half);
        return all.isEmpty() ? null : all.get(0);
    }

    /** Every foe in a lane from {@code from} along {@code d}, nearest first. */
    static List<LivingEntity> lane(ServerPlayer player, Vec3 from, Vec3 d, double length, double half) {
        Vec3 mid = from.m_82549_(d.m_82490_(length * 0.5));
        double[] o = {from.f_82479_, from.f_82480_, from.f_82481_};
        double[] dd = {d.f_82479_, d.f_82480_, d.f_82481_};
        List<double[]> found = new ArrayList<>();
        List<LivingEntity> bodies = new ArrayList<>();
        for (LivingEntity body : ItoMoves.foes(player, mid, length * 0.5 + half + 1.5)) {
            Vec3 c = StyleCombat.middle(body);
            double r = Math.max(body.m_20205_() * 0.5, body.m_20206_() * 0.35);
            double a = LucciRules.along(o, dd, length, half, new double[] {c.f_82479_, c.f_82480_, c.f_82481_}, r);
            if (a >= 0.0) {
                found.add(new double[] {a, bodies.size()});
                bodies.add(body);
            }
        }
        found.sort((x, y) -> Double.compare(x[0], y[0]));
        List<LivingEntity> out = new ArrayList<>();
        for (double[] f : found) {
            out.add(bodies.get((int) f[1]));
        }
        return out;
    }

    /** Foes within a frontal arc ({@code arc} degrees each side of the facing) {@code reach} blocks out at the body's height. */
    static List<LivingEntity> arc(ServerPlayer player, double reach, double arc) {
        List<LivingEntity> out = new ArrayList<>();
        Vec3 feet = player.m_20182_();
        Vec3 f = StyleCombat.facing(player);
        for (LivingEntity body : ItoMoves.foes(player, feet.m_82520_(0.0, 1.0, 0.0), reach + 2.0)) {
            Vec3 c = StyleCombat.middle(body);
            double x = c.f_82479_ - feet.f_82479_;
            double z = c.f_82481_ - feet.f_82481_;
            double flat = Math.max(0.0, Math.sqrt(x * x + z * z) - body.m_20205_() * 0.5);
            double y = body.m_20186_() - feet.f_82480_;
            if (y > player.m_20206_() + 0.5 || y + body.m_20206_() < -1.0) {
                continue;
            }
            if (flat < 0.6 || LucciRules.inArc(LucciRules.bearing(x, z, f.f_82479_, f.f_82481_), flat, reach, arc)) {
                out.add(body);
            }
        }
        return out;
    }

    /** A form's clip, played on every client near. */
    static void clip(ServerPlayer player, int clip) {
        ItoMoves.fx(player, CLIP, clip, player.m_20182_(), Vec3.f_82478_, 0, 0, 0, 0);
    }

    /** A clip held looping over the gait ({@code clip} -1: let go). */
    static void hold(ServerPlayer player, int clip) {
        ItoMoves.fx(player, CLIP, clip, player.m_20182_(), Vec3.f_82478_, 1, 0, 0, 0);
    }

    /** The form drawn facing {@code yaw} for {@code ticks} (0: free). */
    static void face(ServerPlayer player, float yaw, int ticks) {
        ItoMoves.fx(player, FACE, 0, player.m_20182_(), Vec3.f_82478_, yaw, 0, 0, ticks);
    }

    /** The clip's length in the user's form. */
    static int length(ServerPlayer player, int clip) {
        return LucciForm.ticks(clip, awakened(player));
    }

    /** A place of the form's body ({@code fur}: {forward, up, right} from its feet, lucci/LucciScene) in the world. */
    static Vec3 at(ServerPlayer player, double[] fur) {
        return AlloMoves.at(player.m_20182_(), player.m_146908_(), fur);
    }

    /**
     * {@code body} held in the paws as {@code clip} (begun now) moves them, for {@code ticks} (a boss never: its door asks the guard; a player
     * through the shared crowd control), its own motion stilled.
     */
    static boolean seize(ServerPlayer player, State s, LivingEntity body, int clip, int ticks) {
        if (com.hexhaki.piece.boss.BossGuard.immovable(body) || !CrowdControl.allow(body, player, ticks)) {
            return false;
        }
        s.held = body;
        s.heldUntil = now(player) + ticks;
        s.heldClip = clip;
        s.heldFrom = now(player);
        grip(player, s);
        return true;
    }

    /** The one held kept between the paws, by its middle, its feet never under the user's. */
    private static void grip(ServerPlayer player, State s) {
        LivingEntity body = s.held;
        Vec3 paws = at(player, LucciScene.grip(awakened(player), s.heldClip, now(player) - s.heldFrom));
        AwakenedMoves.place(player, body, new Vec3(paws.f_82479_, Math.max(player.m_20186_() + 0.02, paws.f_82480_ - body.m_20206_() * 0.5), paws.f_82481_));
    }

    /** The ground close under {@code at} (within two blocks; null: none, a blow struck there breaks nothing). */
    static Vec3 floor(ServerPlayer player, Vec3 at) {
        return AlloMoves.close(player, at);
    }

    static void letGo(State s) {
        s.held = null;
        s.heldUntil = -1;
    }

    // ------------------------------------------------------------------------------------------------------ the human

    static void shigan(ServerPlayer player, State s, long now) {
        if (!open(player, LucciKit.SHIGAN)) {
            return;
        }
        ItoMoves.cool(player, LucciKit.SHIGAN, LucciRules.SHIGAN_COOL);
        s.busyUntil = now + 8;
        ItoMoves.animate(player, "lucci_shigan");
        later(player, LucciRules.SHIGAN_AT, () -> finger(player, player.m_146892_(), player.m_20154_(), LucciRules.SHIGAN_REACH,
            LucciRules.SHIGAN_DAMAGE, null));
    }

    /** One finger pistol from {@code from} along {@code d}: the first foe within {@code reach} struck, its wind-up broken. */
    static void finger(ServerPlayer player, Vec3 from, Vec3 d, double reach, float damage, LivingEntity at) {
        LivingEntity body = at != null && at.m_6084_() && StyleCombat.middle(at).m_82554_(from) <= reach + at.m_20205_() + 1.0 ? at
            : first(player, from, d, reach, 0.5);
        Vec3 way = body != null ? way(player, from, StyleCombat.middle(body)) : d;
        if (body != null && strike(player, body, damage, way.m_82490_(LucciRules.SHIGAN_PUSH), Hit.Weight.LIGHT, way, false,
            null)) {
            stagger(player, body, LucciRules.SHIGAN_INTERRUPT);
        } else {
            Vec3 air = from.m_82549_(d.m_82490_(1.6));
            ItoMoves.fx(player, RING, ++seeds, air, d, LIGHT, 0, 0.6, 0);
            ItoMoves.lightning(player, air);
        }
        ItoMoves.sound(player, body != null ? StyleCombat.middle(body) : from, LucciSounds.FINGER, 1.0F, 0.95F + player.m_217043_().m_188501_() * 0.1F);
    }

    static void rankyaku(ServerPlayer player, State s, long now) {
        if (!open(player, LucciKit.RANKYAKU)) {
            return;
        }
        ItoMoves.cool(player, LucciKit.RANKYAKU, LucciRules.RANKYAKU_COOL);
        s.busyUntil = now + 14;
        ItoMoves.animate(player, "lucci_rankyaku");
        later(player, LucciRules.RANKYAKU_AT, () -> {
            Vec3 from = player.m_20182_().m_82520_(0.0, LucciRules.LAUNCH, 0.0).m_82549_(StyleCombat.facing(player).m_82490_(LucciRules.AHEAD));
            throwBlade(player, from, way(player, from, aim(player, 30.0)), LucciRules.RANKYAKU_WIDTH, LucciRules.RANKYAKU_RANGE,
                LucciRules.RANKYAKU_DAMAGE, 0.0);
        });
    }

    static void soru(ServerPlayer player, State s, long now) {
        if (!open(player, LucciKit.SORU) || player.m_20159_()) {
            return;
        }
        ItoMoves.cool(player, LucciKit.SORU, LucciRules.SORU_COOL);
        s.busyUntil = now + LucciRules.SORU_FROM + LucciRules.SORU_TICKS + 1;
        s.soruUntil = now + LucciRules.SORU_CANCEL;
        s.soruStopped = false;
        double mx = player.m_20185_() - player.f_19790_;
        double mz = player.m_20189_() - player.f_19792_;
        Vec3 d = Math.sqrt(mx * mx + mz * mz) > LucciRules.SORU_MOVING ? new Vec3(mx, 0.0, mz).m_82541_() : StyleCombat.facing(player);
        ItoMoves.animate(player, "lucci_soru");
        Vec3 feet = player.m_20182_();
        ItoMoves.fx(player, DUST, ++seeds, feet, d, 0, 0, 1.0, 0);
        ItoMoves.sound(player, feet, LucciSounds.VANISH, 1.0F, 1.0F);
        ItoMoves.lightning(player, feet.m_82520_(0.0, 1.0, 0.0));
        for (int k = 0; k < LucciRules.SORU_TICKS; k++) {
            later(player, LucciRules.SORU_FROM + k, () -> {
                if (!state(player).soruStopped) {
                    Vec3 v = player.m_20184_();
                    StyleCombat.push(player, new Vec3(d.f_82479_ * LucciRules.SORU_SPEED, Math.min(v.f_82480_, 0.05), d.f_82481_ * LucciRules.SORU_SPEED));
                    player.f_19789_ = 0.0F;
                }
            });
        }
        later(player, LucciRules.SORU_FROM + LucciRules.SORU_TICKS, () -> {
            if (!state(player).soruStopped) {
                Carry.along(player, d.f_82479_ * 0.15, d.f_82481_ * 0.15); // the short skid
            }
        });
    }

    static void tekkai(ServerPlayer player, State s, long now) {
        if (!open(player, LucciKit.TEKKAI)) {
            return;
        }
        ItoMoves.cool(player, LucciKit.TEKKAI, LucciRules.TEKKAI_COOL);
        s.busyUntil = now + LucciRules.TEKKAI_AT + 6;
        ItoMoves.animate(player, "lucci_tekkai");
        ItoMoves.sound(player, ItoMoves.chest(player), LucciSounds.SWING, 0.7F, 0.75F);
        later(player, LucciRules.TEKKAI_AT, () -> stomp(player, player.m_20182_(), LucciRules.TEKKAI_RADIUS, LucciRules.TEKKAI_DAMAGE,
            LucciRules.TEKKAI_STAGGER, null));
    }

    /** A stomp at {@code at}: the ground broken (in the air, the air alone), every foe within {@code radius} (but {@code spare}) struck and staggered. */
    static void stomp(ServerPlayer player, Vec3 at, double radius, float damage, int stagger, LivingEntity spare) {
        ServerLevel level = (ServerLevel) player.m_9236_();
        Vec3 ground = floor(player, at);
        Vec3 g = ground != null ? ground : at;
        ItoMoves.fx(player, STOMP, ++seeds, g, Vec3.f_82478_, ground == null ? 1 : 0, 0, radius, 0);
        ItoMoves.sound(player, g, ground == null ? LucciSounds.HIT : LucciSounds.STOMP, 1.3F, 0.95F + player.m_217043_().m_188501_() * 0.1F);
        if (ground != null) {
            com.hexhaki.fx.Impact.quake(level, g, radius * 3.0, 0.35F, 8);
        }
        ConquerorAura.exploded(player, level, g, radius); // the Conqueror's lightning out of the stomp
        ShipStrikes.sphere(player, g, radius, damage);
        for (LivingEntity body : damage <= 0.0F ? List.<LivingEntity>of() : ItoMoves.foes(player, g, radius + 1.0)) {
            Vec3 c = StyleCombat.middle(body);
            double flat = Math.hypot(c.f_82479_ - g.f_82479_, c.f_82481_ - g.f_82481_) - body.m_20205_() * 0.5;
            double dy = body.m_20186_() - g.f_82480_;
            if (flat > radius || dy > 2.0 || dy + body.m_20206_() < -1.0) {
                continue;
            }
            if (body == spare) {
                continue;
            }
            Vec3 out = way(player, g, c);
            if (hit(player, body, damage, new Vec3(out.f_82479_ * 0.15, 0.25, out.f_82481_ * 0.15), Hit.Weight.MEDIUM)) {
                stagger(player, body, stagger);
                ItoMoves.lightning(player, c);
            }
        }
    }

    static void kamie(ServerPlayer player, State s, long now) {
        if (!open(player, LucciKit.KAMIE)) {
            return;
        }
        ItoMoves.cool(player, LucciKit.KAMIE, LucciRules.KAMIE_COOL);
        s.kamieUntil = now + LucciRules.KAMIE_WINDOW;
        s.busyUntil = now + LucciRules.KAMIE_WINDOW;
        ItoMoves.fx(player, RING, ++seeds, player.m_20182_().m_82520_(0.0, 0.05, 0.0), new Vec3(0, 1, 0), AIR, 0, 0.6, 0);
        ItoMoves.sound(player, ItoMoves.chest(player), LucciSounds.SWING, 0.35F, 1.5F);
        int generation = s.generation;
        later(player, LucciRules.KAMIE_WINDOW + 1, () -> {
            State t = state(player);
            if (t.kamieUntil >= 0 && t.generation == generation) {
                t.kamieUntil = -1; // a whiff: a short recovery
                t.busyUntil = now(player) + LucciRules.KAMIE_WHIFF;
            }
        });
    }

    /** Kami-e: the blow slipped, the body stepped off its line, a Shigan answered. */
    static void kamieAnswer(ServerPlayer player, State s, LivingEntity attacker) {
        long now = now(player);
        s.kamieUntil = -1;
        s.generation++; // the whiff's recovery never comes
        s.busyUntil = now + LucciRules.KAMIE_ANSWER + 8;
        Vec3 side = slipSide(player, attacker, LucciRules.KAMIE_SLIP);
        Vec3 feet = player.m_20182_();
        ItoMoves.fx(player, SLIP, ++seeds, feet, side, 0, 0, player.m_20206_(), 0);
        StyleCombat.push(player, new Vec3(side.f_82479_ * LucciRules.KAMIE_SLIP * 0.55, 0.05, side.f_82481_ * LucciRules.KAMIE_SLIP * 0.55));
        ItoMoves.animate(player, "lucci_kamie");
        ItoMoves.sound(player, feet, LucciSounds.VANISH, 0.8F, 1.2F);
        later(player, LucciRules.KAMIE_ANSWER, () -> {
            Vec3 eye = player.m_146892_();
            finger(player, eye, way(player, eye, StyleCombat.middle(attacker)), LucciRules.SHIGAN_REACH + 0.5, LucciRules.KAMIE_DAMAGE, attacker);
        });
    }

    /** The flat way to slip aside from {@code attacker}'s line: the free side, square to the line. */
    static Vec3 slipSide(ServerPlayer player, LivingEntity attacker, double blocks) {
        Vec3 d = player.m_20182_().m_82546_(attacker.m_20182_());
        Vec3 flat = new Vec3(d.f_82479_, 0.0, d.f_82481_);
        flat = flat.m_82556_() < 1.0E-6 ? StyleCombat.facing(player) : flat.m_82541_();
        Vec3 right = new Vec3(-flat.f_82481_, 0.0, flat.f_82479_);
        Vec3 left = right.m_82490_(-1.0);
        Vec3 first = player.m_217043_().m_188499_() ? right : left;
        Vec3 second = first == right ? left : right;
        return free(player, player.m_20182_(), first, blocks) ? first : free(player, player.m_20182_(), second, blocks) ? second : first;
    }

    /** Whether the body can move {@code blocks} from {@code from} along {@code d} with nothing solid in the way or where it ends. */
    static boolean free(ServerPlayer player, Vec3 from, Vec3 d, double blocks) {
        Vec3 to = from.m_82549_(d.m_82490_(blocks));
        Vec3 mid = new Vec3(0.0, player.m_20206_() * 0.5, 0.0);
        BlockHitResult wall = player.m_9236_().m_45547_(new ClipContext(from.m_82549_(mid), to.m_82549_(mid), ClipContext.Block.COLLIDER,
            ClipContext.Fluid.NONE, player));
        if (wall.m_6662_() == HitResult.Type.BLOCK) {
            return false;
        }
        return player.m_9236_().m_45756_(player, player.m_20191_().m_82383_(to.m_82546_(from)));
    }

    /**
     * Rankyaku: Cross Cut. The first blade flies to what is aimed at and hangs there, biting; the second is thrown through the same place, tilted
     * the other way: where they cross they burst, and whoever is near is thrown out of the X.
     */
    static void cross(ServerPlayer player, State s, long now) {
        if (!open(player, LucciKit.CROSS)) {
            return;
        }
        ItoMoves.cool(player, LucciKit.CROSS, LucciRules.CROSS_COOL);
        s.busyUntil = now + LucciRules.CROSS_LENGTH;
        ItoMoves.animate(player, "lucci_cross_cut");
        Vec3[] meet = new Vec3[1];
        Vec3[] way = new Vec3[1];
        later(player, LucciRules.CROSS_FIRST, () -> {
            Vec3 from = kicked(player);
            Vec3 aimed = aim(player, LucciRules.CROSS_RANGE);
            Vec3 d = way(player, from, aimed);
            double far = LucciRules.crossing(aimed.m_82554_(from));
            BlockHitResult wall = Hulls.clip((ServerLevel) player.m_9236_(), from, from.m_82549_(d.m_82490_(far)), player);
            far = wall.m_6662_() == HitResult.Type.BLOCK ? Math.max(0.5, wall.m_82450_().m_82554_(from) - 0.3) : far;
            meet[0] = from.m_82549_(d.m_82490_(far));
            way[0] = d;
            throwBlade(player, from, d, LucciRules.CROSS_WIDTH, far, LucciRules.CROSS_DAMAGE, LucciRules.CROSS_TILT,
                LucciRules.crossHang(far), LucciRules.CROSS_KEEP, null);
        });
        later(player, LucciRules.CROSS_SECOND, () -> {
            if (meet[0] == null) {
                return;
            }
            Vec3 from = kicked(player);
            Vec3 d = way(player, from, meet[0]);
            double far = Math.max(0.5, meet[0].m_82554_(from));
            throwBlade(player, from, d, LucciRules.CROSS_WIDTH, far, LucciRules.CROSS_DAMAGE, -LucciRules.CROSS_TILT, 0, LucciRules.CROSS_KEEP,
                at -> met(player, at, d));
        });
    }

    /** Where a human's kicked blade leaves. */
    private static Vec3 kicked(ServerPlayer player) {
        return player.m_20182_().m_82520_(0.0, LucciRules.LAUNCH + 0.25, 0.0).m_82549_(StyleCombat.facing(player).m_82490_(LucciRules.AHEAD));
    }

    /** Cross Cut's blades met at {@code at}: the X bursts, everyone within its reach thrown out of it. */
    static void met(ServerPlayer player, Vec3 at, Vec3 d) {
        ServerLevel level = (ServerLevel) player.m_9236_();
        double radius = LucciRules.CROSS_BURST;
        ItoMoves.fx(player, MEET, ++seeds, at, d, LucciRules.CROSS_TILT, 0, radius, 0);
        ItoMoves.sound(player, at, LucciSounds.MEET, 2.0F, 1.0F);
        ConquerorAura.exploded(player, level, at, radius); // the Conqueror's lightning out of the X
        ShipStrikes.sphere(player, at, radius, LucciRules.CROSS_MEET);
        for (LivingEntity body : ItoMoves.foes(player, at, radius + 1.0)) {
            Vec3 c = StyleCombat.middle(body);
            if (c.m_82554_(at) > radius + body.m_20205_() * 0.5) {
                continue;
            }
            Vec3 out = c.m_82546_(at).m_82549_(d.m_82490_(1.2));
            out = out.m_82556_() < 1.0E-6 ? d : out.m_82541_();
            strike(player, body, LucciRules.CROSS_MEET, thrown(out, LucciRules.CROSS_THROW).m_82520_(0.0, 0.25, 0.0), Hit.Weight.HEAVY, out, true, null);
        }
    }

    // ------------------------------------------------------------------------------------------------------ the hybrid

    /**
     * Leopard Barrage (the hybrid): twelve punches seen, landed as pulses (LucciForm.pulses) and a final
     * hit; the early pulses draw the foe in without a hit-stop (never a stun-lock), the last throws it.
     */
    static void barrage(ServerPlayer player, State s, long now) {
        if (!open(player, LucciKit.BARRAGE)) {
            return;
        }
        ItoMoves.cool(player, LucciKit.BARRAGE, LucciRules.BARRAGE_COOL);
        s.busyUntil = now + length(player, LucciForm.PUNCH_BARRAGE) - 2;
        clip(player, LucciForm.PUNCH_BARRAGE);
        int[] pulses = LucciForm.pulses(LucciForm.HYBRID_PUNCHES, LucciRules.PUNCHES_A_PULSE);
        for (int i = 0; i < pulses.length; i++) {
            boolean last = i == pulses.length - 1;
            later(player, pulses[i], () -> {
                Vec3 d = StyleCombat.facing(player);
                Vec3 from = chest(player, 0.3);
                AwakenedMoves.fx(player, AwakenedMoves.FLURRY, from, d, last ? 1 : 0, LucciRules.BARRAGE_REACH);
                for (LivingEntity body : lane(player, from, d, LucciRules.BARRAGE_REACH, LucciRules.BARRAGE_HALF)) {
                    if (last) {
                        strike(player, body, LucciRules.BARRAGE_FINAL, thrown(d, LucciRules.BARRAGE_THROW), Hit.Weight.HEAVY, d, true, null);
                    } else {
                        strike(player, body, LucciRules.BARRAGE_PULSE, d.m_82490_(-LucciRules.BARRAGE_DRAW), null, d, false, null);
                    }
                }
                ShipStrikes.line(player, from, from.m_82549_(d.m_82490_(LucciRules.BARRAGE_REACH)), LucciRules.BARRAGE_HALF,
                    last ? LucciRules.BARRAGE_FINAL : LucciRules.BARRAGE_PULSE);
                if (last) {
                    ItoMoves.sound(player, from, LucciSounds.HIT, 1.1F, 1.0F);
                }
            });
        }
        for (float beat : LucciForm.HYBRID_PUNCHES) {
            // every fist seen is heard, once
            if (Math.round(beat * 20.0F) < pulses[pulses.length - 1]) {
                later(player, Math.round(beat * 20.0F), () -> ItoMoves.sound(player, chest(player, 0.8), LucciSounds.JAB, 0.7F,
                    0.85F + player.m_217043_().m_188501_() * 0.12F));
            }
        }
    }

    static void rake(ServerPlayer player, State s, long now) {
        if (!open(player, LucciKit.RAKE)) {
            return;
        }
        ItoMoves.cool(player, LucciKit.RAKE, LucciRules.RAKE_COOL);
        s.busyUntil = now + length(player, LucciForm.RANKYAKU_KICK) - 2;
        clip(player, LucciForm.RANKYAKU_KICK);
        later(player, LucciForm.kickAt(false), () -> {
            Vec3 from = at(player, LucciScene.foot(false, LucciForm.RANKYAKU_KICK, LucciForm.kickAt(false)));
            throwBlade(player, from, way(player, from, aim(player, 30.0)), LucciRules.RAKE_WIDTH, LucciRules.RAKE_RANGE,
                LucciRules.RAKE_DAMAGE, 0.0);
        });
    }

    /** A rush on all fours along {@code d} (null: steered by the look each tick), ending in {@code caught} or {@code missed}. */
    static void rushing(ServerPlayer player, Vec3 d, double range, double speed, double reach, java.util.function.Consumer<LivingEntity> caught,
                        Runnable missed) {
        int ticks = LucciRules.rush(range, speed);
        boolean[] done = {false};
        for (int t = 0; t < ticks; t++) {
            boolean end = t == ticks - 1;
            later(player, t, () -> {
                if (done[0]) {
                    return;
                }
                Vec3 way = d != null ? d : StyleCombat.facing(player);
                Carry.along(player, way.f_82479_ * speed, way.f_82481_ * speed);
                LivingEntity body = first(player, chest(player, 0.0).m_82520_(0.0, -0.6, 0.0), way, reach + speed, 0.9);
                if (body != null) {
                    done[0] = true;
                    Carry.along(player, 0.0, 0.0);
                    caught.accept(body);
                } else if (end || player.f_19862_) {
                    done[0] = true;
                    missed.run();
                }
            });
        }
    }

    /** A miss: the body skids to a stop. */
    static void skid(ServerPlayer player) {
        clip(player, LucciForm.SKID);
        Vec3 v = player.m_20184_();
        Carry.along(player, v.f_82479_ * 0.35, v.f_82481_ * 0.35);
        ItoMoves.fx(player, DUST, ++seeds, player.m_20182_(), StyleCombat.facing(player), 0, 0, 1.0, 0);
        State s = state(player);
        s.busyUntil = Math.max(s.busyUntil, now(player) + length(player, LucciForm.SKID) - 2);
    }

    /** Predatory Pounce: a rush steered by the look, the first one met seized in both paws, raised and driven into the ground. */
    static void pounce(ServerPlayer player, State s, long now) {
        if (!open(player, LucciKit.POUNCE) || player.m_20159_()) {
            return;
        }
        ItoMoves.cool(player, LucciKit.POUNCE, LucciRules.POUNCE_COOL);
        int ticks = LucciRules.rush(LucciRules.POUNCE_RANGE, LucciRules.POUNCE_SPEED);
        s.busyUntil = now + ticks + LucciForm.SLAM_AT + 6;
        ItoMoves.sound(player, player.m_20182_(), LucciSounds.GROWL, 0.8F, 1.3F);
        ItoMoves.fx(player, DUST, ++seeds, player.m_20182_(), StyleCombat.facing(player), 0, 0, 1.0, 0);
        rushing(player, null, LucciRules.POUNCE_RANGE, LucciRules.POUNCE_SPEED, LucciRules.CATCH, body -> {
            clip(player, LucciForm.POUNCE_GRAB_SLAM);
            boolean seized = seize(player, state(player), body, LucciForm.POUNCE_GRAB_SLAM, LucciForm.SLAM_AT);
            ItoMoves.sound(player, StyleCombat.middle(body), LucciSounds.CLAW, 0.9F, 0.9F);
            later(player, LucciForm.SLAM_AT, () -> {
                letGo(state(player));
                if (!body.m_6084_() || body.m_9236_() != player.m_9236_()) {
                    return;
                }
                Vec3 d = StyleCombat.facing(player);
                Vec3 down = seized ? new Vec3(d.f_82479_ * 0.2, -0.9, d.f_82481_ * 0.2) : thrown(d, 1.0);
                strike(player, body, LucciRules.POUNCE_DAMAGE, down, Hit.Weight.HEAVY, d, true, null);
                // the ground breaks under the one driven into it, and shakes whoever stands near
                stomp(player, body.m_20182_(), LucciRules.POUNCE_QUAKE, LucciRules.POUNCE_SHOCK, LucciRules.POUNCE_STAGGER, body);
            });
        }, () -> skid(player));
    }

    static void wheel(ServerPlayer player, State s, long now) {
        if (!open(player, LucciKit.WHEEL)) {
            return;
        }
        ItoMoves.cool(player, LucciKit.WHEEL, LucciRules.WHEEL_COOL);
        s.busyUntil = now + length(player, LucciForm.KICK_BARRAGE) - 2;
        clip(player, LucciForm.KICK_BARRAGE);
        float[] kicks = LucciForm.HYBRID_KICKS;
        for (int i = 0; i < kicks.length; i++) {
            boolean last = i == kicks.length - 1;
            int turn = i;
            int at = Math.round(kicks[i] * 20.0F);
            later(player, at, () -> {
                Vec3 f = StyleCombat.facing(player);
                double foot = LucciScene.foot(false, LucciForm.KICK_BARRAGE, at)[1];
                AwakenedMoves.fx(player, AwakenedMoves.SWEEP, player.m_20182_().m_82520_(0.0, foot, 0.0), f, turn, LucciRules.WHEEL_REACH);
                ItoMoves.sound(player, chest(player, 0.5), last ? LucciSounds.BLADE : LucciSounds.SWING, last ? 0.9F : 0.8F, last ? 0.95F : 1.0F + 0.04F * turn);
                for (LivingEntity body : arc(player, LucciRules.WHEEL_REACH, LucciRules.WHEEL_ARC)) {
                    Vec3 d = way(player, player.m_20182_(), body.m_20182_());
                    if (last) {
                        strike(player, body, LucciRules.WHEEL_FINAL, thrown(d, LucciRules.WHEEL_THROW), Hit.Weight.HEAVY, d, true, LucciSounds.HIT);
                    } else {
                        strike(player, body, LucciRules.WHEEL_KICK, d.m_82490_(0.05), null, d, false, LucciSounds.JAB);
                    }
                }
                Vec3 c = chest(player, 0.0);
                ShipStrikes.line(player, c, c.m_82549_(f.m_82490_(LucciRules.WHEEL_REACH)), 2.0, last ? LucciRules.WHEEL_FINAL : LucciRules.WHEEL_KICK);
            });
        }
    }

    static void guard(ServerPlayer player, State s, long now) {
        if (!open(player, LucciKit.GUARD)) {
            return;
        }
        ItoMoves.cool(player, LucciKit.GUARD, LucciRules.GUARD_COOL);
        s.guardFrom = now;
        s.guardUntil = now + LucciRules.GUARD_HOLD;
        s.busyUntil = now + LucciRules.GUARD_HOLD;
        clip(player, LucciForm.RAISE_GUARD);
        later(player, LucciForm.ticks(LucciForm.RAISE_GUARD, false) - 2, () -> {
            if (state(player).guardUntil >= now(player)) {
                hold(player, LucciForm.GUARD_IDLE);
            }
        });
        ItoMoves.sound(player, chest(player, 0.0), LucciSounds.SWING, 0.6F, 0.8F);
    }

    static void endGuard(ServerPlayer player, State s) {
        s.guardUntil = -1;
        s.guardFrom = -1;
        s.busyUntil = Math.min(s.busyUntil, now(player));
        hold(player, -1);
    }

    /** Iron Guard's answer: a single finger pistol at the one whose blow it stopped. */
    static void guardShigan(ServerPlayer player, State s, long now) {
        LivingEntity at = s.blocked;
        s.counterUntil = -1;
        s.blocked = null;
        endGuard(player, s);
        s.busyUntil = now + LucciForm.ticks(LucciForm.FINGER_R, false);
        clip(player, LucciForm.FINGER_R);
        later(player, LucciForm.fingerAt(false), () -> {
            Vec3 from = at(player, LucciScene.fist(false, LucciForm.FINGER_R, LucciForm.fingerAt(false), false)).m_82549_(
                StyleCombat.facing(player).m_82490_(-0.8));
            Vec3 d = at != null && at.m_6084_() ? way(player, from, StyleCombat.middle(at)) : StyleCombat.facing(player);
            finger(player, from, d, LucciRules.SHIGAN_REACH + 0.8, LucciRules.GUARD_SHIGAN, at);
        });
    }

    static void rokuogan(ServerPlayer player, State s, long now) {
        if (!open(player, LucciKit.ROKUOGAN)) {
            return;
        }
        ItoMoves.cool(player, LucciKit.ROKUOGAN, LucciRules.ROKUOGAN_COOL);
        s.busyUntil = now + length(player, LucciForm.ROKUOGAN) - 2;
        clip(player, LucciForm.ROKUOGAN);
        ItoMoves.sound(player, chest(player, 0.0), LucciSounds.GROWL, 0.9F, 0.85F);
        later(player, LucciForm.kingAt(false), () -> {
            Vec3 fists = at(player, LucciScene.grip(false, LucciForm.ROKUOGAN, LucciForm.kingAt(false)));
            Vec3 d = way(player, fists, aim(player, 20.0));
            shockwave(player, fists, d, LucciRules.ROKU_REACH, LucciRules.ROKU_HALF, LucciRules.ROKU_DAMAGE, null, false);
        });
    }

    /**
     * A shockwave from {@code from} along {@code d} through a cone: each foe in it (but {@code spare}) struck by its share of {@code damage}
     * (all of it point-blank, less further out) and thrown along the cone; the Conqueror's lightning out of it.
     */
    static void shockwave(ServerPlayer player, Vec3 from, Vec3 d, double reach, double half, float damage, LivingEntity spare, boolean dark) {
        ServerLevel level = (ServerLevel) player.m_9236_();
        ItoMoves.fx(player, CONE, ++seeds, from, d, half, dark || awakened(player) ? 1 : 0, reach, 0);
        ItoMoves.sound(player, from, LucciSounds.KING, 2.0F, 1.0F);
        ConquerorAura.exploded(player, level, from.m_82549_(d.m_82490_(1.5)), 3.0);
        ShipStrikes.line(player, from, from.m_82549_(d.m_82490_(reach)), Math.tan(Math.toRadians(half)) * reach * 0.5, damage);
        for (LivingEntity body : ItoMoves.foes(player, from.m_82549_(d.m_82490_(reach * 0.5)), reach * 0.5 + 3.0)) {
            if (body == spare) {
                continue;
            }
            Vec3 c = StyleCombat.middle(body).m_82546_(from);
            double along = c.m_82526_(d);
            double off = c.m_82546_(d.m_82490_(along)).m_82553_();
            if (!LucciRules.inCone(along, off, reach, half, body.m_20205_() * 0.5)) {
                continue;
            }
            float share = (float) (damage * LucciRules.falloff(Math.max(0.0, along), reach));
            strike(player, body, share, thrown(d, LucciRules.ROKU_THROW), Hit.Weight.HEAVY, d, true, null);
        }
    }

    // ------------------------------------------------------------------------------------------------------ the blades

    /** A blade of air that goes when it has flown its {@code range}, throwing on whom it cuts. */
    static void throwBlade(ServerPlayer player, Vec3 from, Vec3 d, double width, double range, float damage, double tilt) {
        throwBlade(player, from, d, width, range, damage, tilt, 0, LucciRules.BLADE_THROW, null);
    }

    /**
     * A blade of air from {@code from} along {@code d}: flown {@code range} (stopped at the first solid block), {@code width} across its
     * span, tilted {@code tilt} degrees, cutting every foe under its span once and pushing it {@code blocks} on; it hangs {@code hang} ticks where
     * its way ends, cutting who walks into it; {@code ended} is told where that was (not when a clash broke it up before).
     */
    static void throwBlade(ServerPlayer player, Vec3 from, Vec3 d, double width, double range, float damage, double tilt, int hang, double blocks,
                           java.util.function.Consumer<Vec3> ended) {
        ServerLevel level = (ServerLevel) player.m_9236_();
        BlockHitResult wall = Hulls.clip(level, from, from.m_82549_(d.m_82490_(range)), player);
        double reach = wall.m_6662_() == HitResult.Type.BLOCK ? Math.max(0.5, wall.m_82450_().m_82554_(from)) : range;
        int flight = LucciRules.flight(reach);
        int seed = ++seeds;
        int there = flight + hang;
        ItoMoves.fx(player, BLADE, seed, from, d, width, tilt, reach, there);
        ItoMoves.fx(player, LAUNCH, seed, from, d, 0, 0, width, 0);
        ItoMoves.sound(player, from, LucciSounds.BLADE, 1.2F, (width > 6.0 ? 0.88F : 1.0F) * (0.96F + player.m_217043_().m_188501_() * 0.08F));
        ItoMoves.lightning(player, from);
        ShipStrikes.line(player, from, from.m_82549_(d.m_82490_(reach)), width * 0.5, damage);
        Set<Integer> struck = new HashSet<>();
        // a clashable flying slash of air (THE WILL OF BATTLE): it meets other projectiles and coated blows where they touch
        // (server/ClashFlights); the vast ones (Cross Cut, Rake) may go on through a much weaker one, weaker
        ClashFlights.Flight clash = ClashFlights.shot(player, false, null, com.hexhaki.piece.clash.ClashRules.Kind.BLADE,
            com.hexhaki.piece.clash.Attack.Look.AIR, range, Math.min(2.2, 0.3 * width), 0.0, damage, width > 6.0, from,
            d.m_82490_(LucciRules.BLADE_SPEED), 0.0);
        boolean[] spent = {false};
        float[] left = {1.0F};
        for (int t = 1; t <= there; t++) {
            int tick = t;
            later(player, t, () -> {
                if (spent[0]) {
                    return;
                }
                double a = Math.min(reach, LucciRules.BLADE_SPEED * (tick - 1));
                double b = Math.min(reach, LucciRules.BLADE_SPEED * tick);
                ClashFlights.Met met = ClashFlights.sweep(clash, from.m_82549_(d.m_82490_(a)), from.m_82549_(d.m_82490_(b)));
                if (met != null && met.stopped()) {
                    // met and spent in the clash: it breaks up where they met, harming no one
                    spent[0] = true;
                    ItoMoves.fx(player, BLADE_END, seed, met.at(), d, 0, 0, 0, 0);
                    ItoMoves.fx(player, RING, ++seeds, met.at(), d, AIR, 0, 1.3, 0);
                    ConquerorAura.exploded(player, level, met.at(), 1.5);
                    ClashFlights.close(clash);
                    return;
                }
                if (met != null) {
                    left[0] = (float) met.left();
                }
                bladeTick(player, from.m_82549_(d.m_82490_(a)), d, b - a, width, tilt, damage * left[0], struck, blocks, seed);
                if (tick == there) {
                    Vec3 end = from.m_82549_(d.m_82490_(reach));
                    ItoMoves.fx(player, BLADE_END, seed, end, d, 0, 0, 0, 0);
                    ClashFlights.close(clash);
                    if (ended != null) {
                        ended.accept(end);
                    }
                }
            });
        }
    }

    /** The blade's sweep this tick: every foe under its tilted span along {@code step} of its flight is cut, each once, and pushed {@code blocks} on. */
    static void bladeTick(ServerPlayer player, Vec3 p, Vec3 d, double step, double width, double tilt, float damage, Set<Integer> struck,
                          double blocks, int seed) {
        Vec3 mid = p.m_82549_(d.m_82490_(step * 0.5));
        Vec3 flat = new Vec3(d.f_82479_, 0.0, d.f_82481_);
        Vec3 side = flat.m_82556_() < 1.0E-6 ? new Vec3(1, 0, 0) : new Vec3(-flat.f_82481_, 0.0, flat.f_82479_).m_82541_();
        Vec3 up = side.m_82537_(d).m_82541_();
        List<LivingEntity> cut = new ArrayList<>();
        for (LivingEntity body : ItoMoves.foes(player, mid, step * 0.5 + width * 0.5 + 2.0)) {
            if (struck.contains(body.m_19879_())) {
                continue;
            }
            Vec3 c = StyleCombat.middle(body).m_82546_(p);
            double along = c.m_82526_(d);
            double r = Math.max(body.m_20205_() * 0.5, body.m_20206_() * 0.4);
            if (along < -r || along > step + r) {
                continue;
            }
            if (LucciRules.underBlade(c.m_82526_(side), c.m_82526_(up), width + r * 2.0, tilt, LucciRules.BLADE_THICK + r)) {
                cut.add(body);
            }
        }
        for (LivingEntity body : cut) {
            struck.add(body.m_19879_());
            Vec3 c = StyleCombat.middle(body);
            if (hit(player, body, damage, thrown(d, blocks), Hit.Weight.MEDIUM)) {
                ItoMoves.fx(player, CUT, seed, c, d, 0, 0, 0, 0);
                ItoMoves.sound(player, c, LucciSounds.CUT, 1.0F, 0.94F + player.m_217043_().m_188501_() * 0.12F);
                ItoMoves.lightning(player, c);
            }
        }
    }

    // ------------------------------------------------------------------------------------------------------ the counters

    /** A melee blow at a user whose Kami-e window is open: slipped, and answered. */
    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void attacked(LivingAttackEvent event) {
        if (STATES.isEmpty() || !(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        State s = STATES.get(player.m_20148_());
        if (s == null) {
            return;
        }
        long now = now(player);
        boolean kamie = now <= s.kamieUntil;
        if (!kamie) {
            return;
        }
        LivingEntity attacker = melee(player, event.getSource());
        if (attacker == null) {
            return;
        }
        event.setCanceled(true);
        if (phase(player) == LucciForm.HUMAN) {
            kamieAnswer(player, s, attacker);
        }
    }

    /** Iron Guard: a blow from the front keeps only its share; a melee one stopped opens the answer's window. */
    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void hurt(LivingHurtEvent event) {
        if (STATES.isEmpty() || !(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        State s = STATES.get(player.m_20148_());
        long now = now(player);
        if (s == null || s.guardUntil < now || !LucciForm.hybrid(phase(player))) {
            return;
        }
        Entity by = event.getSource().m_7640_() != null ? event.getSource().m_7640_() : event.getSource().m_7639_();
        if (by == null || event.getSource().m_269533_(net.minecraft.tags.DamageTypeTags.f_268738_)) {
            return;
        }
        Vec3 f = StyleCombat.facing(player);
        if (!LucciRules.front(f.f_82479_, f.f_82481_, player.m_20185_(), player.m_20189_(), by.m_20185_(), by.m_20189_())) {
            return;
        }
        event.setAmount(event.getAmount() * LucciRules.GUARD_KEEPS);
        Vec3 at = chest(player, 0.6);
        ItoMoves.fx(player, RING, ++seeds, at, way(player, at, by.m_20182_().m_82520_(0.0, 1.0, 0.0)), WARD, 0, 0.9, 0);
        ItoMoves.sound(player, at, LucciSounds.GUARD, 1.0F, 0.95F + player.m_217043_().m_188501_() * 0.1F);
        LivingEntity attacker = melee(player, event.getSource());
        if (attacker != null) {
            s.counterUntil = now + LucciRules.GUARD_COUNTER;
            s.blocked = attacker;
        }
    }

    /** The one who struck {@code player} hand to hand (null: a shot, a spell, nobody, or from too far). */
    static LivingEntity melee(ServerPlayer player, DamageSource source) {
        Entity by = source.m_7639_();
        Entity direct = source.m_7640_();
        if (!(by instanceof LivingEntity attacker) || by == player || direct instanceof Projectile || direct != null && direct != by
            || source.m_269533_(net.minecraft.tags.DamageTypeTags.f_268738_)) {
            return null;
        }
        return attacker.m_20182_().m_82554_(player.m_20182_()) <= LucciRules.MELEE + attacker.m_20205_() ? attacker : null;
    }
}
