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
import com.hexhaki.piece.lucci.LucciForm;
import com.hexhaki.piece.lucci.LucciRules;
import com.hexhaki.piece.style.FightSounds;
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
    /** A blade of air: id its seed, a its flight, bx its width, by its tilt (degrees), size its reach, ticks its flight; bz Armament. */
    public static final int BLADE = 783;
    /** A blade stopped: id its seed, x, y, z where. */
    public static final int BLADE_END = 784;
    /** Rokuogan's shockwave: x, y, z the fists, a its way, size its reach, bx its half-angle, by 1 the awakened form's. */
    public static final int CONE = 785;
    /** Black Mane Breaker's burst: x, y, z the feet, size its radius. */
    public static final int BURST = 786;
    /** Tekkai Breaker's stomp: x, y, z the ground, size its radius. */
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
        long reversalUntil = -1;
        long guardFrom = -1;
        long guardUntil = -1;
        long counterUntil = -1;
        LivingEntity blocked;
        long soruUntil = -1;
        boolean soruStopped;
        /** A body held in front (the pounce's, the hunt's, the apex's) and until when. */
        LivingEntity held;
        long heldUntil = -1;
        double heldAhead;
    }

    private static final Map<UUID, State> STATES = new HashMap<>();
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
            s.kamieUntil = s.reversalUntil = s.guardUntil = s.counterUntil = s.soruUntil = s.heldUntil = -1;
            s.guardFrom = -1;
            s.held = null;
            s.blocked = null;
        }
    }

    static void gone(ServerPlayer player) {
        STATES.remove(player.m_20148_());
    }

    static void clear() {
        STATES.clear();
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

    static float haki(ServerPlayer player, float damage) {
        return IronFist.armament(player) ? damage * LucciRules.HAKI : damage;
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
                StyleCombat.push(player, new Vec3(v.f_82479_ * 0.1, Math.min(v.f_82480_, 0.0), v.f_82481_ * 0.1));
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
                case 0 -> barrage(player, s, now, false);
                case 1 -> rake(player, s, now);
                case 2 -> pounce(player, s, now);
                case 3 -> wheel(player, s, now);
                case 4 -> guard(player, s, now);
                case 5 -> rokuogan(player, s, now);
                default -> {
                }
            }
        } else if (LucciForm.awakened(phase)) {
            switch (key) {
                case 0 -> barrage(player, s, now, true);
                case 1 -> fangs(player, s, now);
                case 2 -> hunt(player, s, now);
                case 3 -> breaker(player, s, now);
                case 4 -> reversal(player, s, now);
                case 5 -> apex(player, s, now);
                default -> {
                }
            }
        }
    }

    /** A key let go: Iron Guard's brace ends with N. */
    static void release(ServerPlayer player, int key) {
        State s = STATES.get(player.m_20148_());
        if (s != null && key == 4 && s.guardUntil >= now(player)) {
            endGuard(player, s);
        }
    }

    /** Each tick of the user (server/LucciServer): the guard's end, the body held kept in front. */
    static void tick(ServerPlayer player) {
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
                hold(player, s.held, s.heldAhead);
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

    /** A blow with its ring of shock, its sound and the Conqueror's lightning where it lands. */
    static boolean strike(ServerPlayer player, LivingEntity body, float damage, Vec3 push, Hit.Weight weight, Vec3 d, boolean heavy, String sound) {
        Vec3 at = StyleCombat.middle(body).m_82549_(d.m_82490_(-body.m_20205_() * 0.5));
        boolean landed = hit(player, body, haki(player, damage), push, weight);
        if (landed) {
            ItoMoves.fx(player, RING, ++seeds, at, d, heavy ? 1 : 0, 0, heavy ? 1.3 : 0.7, 0);
            ItoMoves.sound(player, at, sound, 1.0F, 0.9F + player.m_217043_().m_188501_() * 0.15F);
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
        double up = phase(player) == LucciForm.HUMAN ? 1.3 : LucciForm.CHEST * (awakened(player) ? 1.12 : 1.0);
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

    /**
     * {@code body} held {@code ahead} blocks in front of the user's chest (a boss never: its door asks the guard; a player through the
     * shared crowd control), its own motion stilled.
     */
    static boolean seize(ServerPlayer player, State s, LivingEntity body, double ahead, int ticks) {
        if (com.hexhaki.piece.boss.BossGuard.immovable(body) || !CrowdControl.allow(body, player, ticks)) {
            return false;
        }
        s.held = body;
        s.heldUntil = now(player) + ticks;
        s.heldAhead = ahead;
        hold(player, body, ahead);
        return true;
    }

    static void hold(ServerPlayer player, LivingEntity body, double ahead) {
        if (com.hexhaki.piece.boss.BossGuard.immovable(body)) {
            return;
        }
        Vec3 at = player.m_20182_().m_82549_(StyleCombat.facing(player).m_82490_(ahead + body.m_20205_() * 0.5));
        Vec3 feet = new Vec3(at.f_82479_, player.m_20186_() + 0.3, at.f_82481_);
        if (player.m_9236_().m_45756_(body, body.m_20191_().m_82386_(feet.f_82479_ - body.m_20185_(), feet.f_82480_ - body.m_20186_(),
            feet.f_82481_ - body.m_20189_()))) {
            body.m_6021_(feet.f_82479_, feet.f_82480_, feet.f_82481_);
        }
        body.m_20256_(Vec3.f_82478_);
        body.f_19789_ = 0.0F;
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
        ItoMoves.sound(player, ItoMoves.chest(player), FightSounds.WHOOSH, 0.8F, 1.35F);
        later(player, LucciRules.SHIGAN_AT, () -> finger(player, player.m_146892_(), player.m_20154_(), LucciRules.SHIGAN_REACH,
            LucciRules.SHIGAN_DAMAGE, null));
    }

    /** One finger pistol from {@code from} along {@code d}: the first foe within {@code reach} struck, its wind-up broken. */
    static void finger(ServerPlayer player, Vec3 from, Vec3 d, double reach, float damage, LivingEntity at) {
        LivingEntity body = at != null && at.m_6084_() && StyleCombat.middle(at).m_82554_(from) <= reach + at.m_20205_() + 1.0 ? at
            : first(player, from, d, reach, 0.5);
        Vec3 way = body != null ? way(player, from, StyleCombat.middle(body)) : d;
        if (body != null && strike(player, body, damage, way.m_82490_(LucciRules.SHIGAN_PUSH), Hit.Weight.LIGHT, way, false,
            FightSounds.PUNCH_HEAVY)) {
            stagger(player, body, LucciRules.SHIGAN_INTERRUPT);
        } else {
            Vec3 air = from.m_82549_(d.m_82490_(1.6));
            ItoMoves.fx(player, RING, ++seeds, air, d, 0, 0, 0.4, 0);
            ItoMoves.lightning(player, air);
        }
        ItoMoves.sound(player, from, FightSounds.AIR_SHOT, 0.7F, 1.4F);
    }

    static void rankyaku(ServerPlayer player, State s, long now) {
        if (!open(player, LucciKit.RANKYAKU)) {
            return;
        }
        ItoMoves.cool(player, LucciKit.RANKYAKU, LucciRules.RANKYAKU_COOL);
        s.busyUntil = now + 14;
        ItoMoves.animate(player, "lucci_rankyaku");
        ItoMoves.sound(player, player.m_20182_(), FightSounds.WHOOSH, 0.9F, 0.85F);
        later(player, LucciRules.RANKYAKU_AT, () -> {
            Vec3 from = player.m_20182_().m_82520_(0.0, LucciRules.LAUNCH, 0.0).m_82549_(StyleCombat.facing(player).m_82490_(LucciRules.AHEAD));
            throwBlade(player, from, way(player, from, aim(player, 30.0)), LucciRules.RANKYAKU_WIDTH, LucciRules.RANKYAKU_RANGE,
                haki(player, LucciRules.RANKYAKU_DAMAGE), 0.0, null);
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
        ItoMoves.sound(player, feet, FightSounds.SHAVE, 1.0F, 0.95F);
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
                Vec3 v = player.m_20184_();
                StyleCombat.push(player, new Vec3(d.f_82479_ * 0.15, Math.min(v.f_82480_, 0.0), d.f_82481_ * 0.15)); // the short skid
                player.f_19789_ = 0.0F;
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
        ItoMoves.sound(player, ItoMoves.chest(player), FightSounds.WHOOSH_HEAVY, 0.7F, 0.6F);
        later(player, LucciRules.TEKKAI_AT, () -> stomp(player, player.m_20182_(), LucciRules.TEKKAI_RADIUS, LucciRules.TEKKAI_DAMAGE,
            LucciRules.TEKKAI_STAGGER));
    }

    /** A stomp at {@code at}: the ground's dust thrown up, every foe within {@code radius} struck and staggered. */
    static void stomp(ServerPlayer player, Vec3 at, double radius, float damage, int stagger) {
        ServerLevel level = (ServerLevel) player.m_9236_();
        Vec3 ground = ItoMoves.ground(level, at, 1.0, 3.0);
        Vec3 g = ground != null ? ground : at;
        ItoMoves.fx(player, STOMP, ++seeds, g, Vec3.f_82478_, 0, 0, radius, 0);
        ItoMoves.sound(player, g, "piece.iron.slam", 1.2F, 0.9F);
        ItoMoves.sound(player, g, FightSounds.KICK_HEAVY, 1.0F, 0.75F);
        ConquerorAura.exploded(player, level, g, radius); // the Conqueror's lightning out of the stomp
        ShipStrikes.sphere(player, g, radius, damage);
        for (LivingEntity body : ItoMoves.foes(player, g, radius + 1.0)) {
            Vec3 c = StyleCombat.middle(body);
            double flat = Math.hypot(c.f_82479_ - g.f_82479_, c.f_82481_ - g.f_82481_) - body.m_20205_() * 0.5;
            double dy = body.m_20186_() - g.f_82480_;
            if (flat > radius || dy > 2.0 || dy + body.m_20206_() < -1.0) {
                continue;
            }
            Vec3 out = way(player, g, c);
            if (hit(player, body, haki(player, damage), new Vec3(out.f_82479_ * 0.15, 0.25, out.f_82481_ * 0.15), Hit.Weight.MEDIUM)) {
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
        ItoMoves.fx(player, RING, ++seeds, player.m_20182_().m_82520_(0.0, 0.05, 0.0), new Vec3(0, 1, 0), 0, 0, 0.6, 0);
        ItoMoves.sound(player, ItoMoves.chest(player), FightSounds.WHOOSH, 0.5F, 1.6F);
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
        ItoMoves.sound(player, feet, FightSounds.SHAVE, 0.7F, 1.4F);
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

    static void cross(ServerPlayer player, State s, long now) {
        if (!open(player, LucciKit.CROSS)) {
            return;
        }
        ItoMoves.cool(player, LucciKit.CROSS, LucciRules.CROSS_COOL);
        s.busyUntil = now + LucciRules.CROSS_LENGTH;
        ItoMoves.animate(player, "lucci_cross_cut");
        ItoMoves.sound(player, player.m_20182_(), FightSounds.WHOOSH_HEAVY, 0.9F, 0.8F);
        Map<Integer, Float> dealt = new HashMap<>();
        for (int k = 0; k < 2; k++) {
            double tilt = k == 0 ? LucciRules.CROSS_TILT : -LucciRules.CROSS_TILT;
            later(player, k == 0 ? LucciRules.CROSS_FIRST : LucciRules.CROSS_SECOND, () -> {
                Vec3 from = player.m_20182_().m_82520_(0.0, LucciRules.LAUNCH + 0.25, 0.0)
                    .m_82549_(StyleCombat.facing(player).m_82490_(LucciRules.AHEAD));
                throwBlade(player, from, way(player, from, aim(player, 30.0)), LucciRules.CROSS_WIDTH, LucciRules.CROSS_RANGE,
                    haki(player, LucciRules.CROSS_DAMAGE), tilt, null);
            });
        }
        later(player, LucciRules.CROSS_SECOND + 6, () -> ItoMoves.sound(player, player.m_20182_(), FightSounds.KICK_HEAVY, 0.6F, 0.7F));
    }

    // ------------------------------------------------------------------------------------------------------ the hybrid and the awakened form

    /**
     * Leopard Barrage (the hybrid) and Black Mane Rush (awakened): twelve punches seen, landed as pulses (LucciForm.pulses) and a final
     * hit; the early pulses draw the foe in without a hit-stop (never a stun-lock), the last throws it. Awakened: a short step in, its aim
     * following the look through the first punches, then its facing locked.
     */
    static void barrage(ServerPlayer player, State s, long now, boolean awake) {
        FruitMove move = awake ? LucciKit.RUSH : LucciKit.BARRAGE;
        if (!open(player, move)) {
            return;
        }
        ItoMoves.cool(player, move, awake ? LucciRules.RUSH_COOL : LucciRules.BARRAGE_COOL);
        s.busyUntil = now + length(player, LucciForm.PUNCH_BARRAGE) - 2;
        clip(player, LucciForm.PUNCH_BARRAGE);
        ItoMoves.sound(player, chest(player, 0.0), FightSounds.WHOOSH, 0.8F, awake ? 1.2F : 1.0F);
        float[] beats = awake ? LucciForm.AWAKENED_PUNCHES : LucciForm.HYBRID_PUNCHES;
        int[] pulses = LucciForm.pulses(beats, LucciRules.PUNCHES_A_PULSE);
        Vec3[] locked = new Vec3[1];
        int track = Math.round(beats[LucciRules.RUSH_TRACKED - 1] * 20.0F);
        if (awake) {
            Vec3 f = StyleCombat.facing(player);
            for (int k = 0; k < LucciRules.RUSH_STEP_TICKS; k++) {
                later(player, k, () -> {
                    Vec3 v = player.m_20184_();
                    double step = LucciRules.RUSH_STEP / LucciRules.RUSH_STEP_TICKS;
                    StyleCombat.push(player, new Vec3(f.f_82479_ * step, Math.min(v.f_82480_, 0.0), f.f_82481_ * step));
                });
            }
            later(player, track, () -> {
                locked[0] = StyleCombat.facing(player);
                face(player, player.m_146908_(), length(player, LucciForm.PUNCH_BARRAGE) - track);
            });
        }
        for (int i = 0; i < pulses.length; i++) {
            boolean last = i == pulses.length - 1;
            later(player, pulses[i], () -> {
                Vec3 d = awake && locked[0] != null ? locked[0] : StyleCombat.facing(player);
                Vec3 from = chest(player, 0.3);
                for (LivingEntity body : lane(player, from, d, LucciRules.BARRAGE_REACH, LucciRules.BARRAGE_HALF)) {
                    if (last) {
                        strike(player, body, awake ? LucciRules.RUSH_FINAL : LucciRules.BARRAGE_FINAL, thrown(d,
                            awake ? LucciRules.RUSH_THROW : LucciRules.BARRAGE_THROW), Hit.Weight.HEAVY, d, true, FightSounds.PUNCH_HEAVY);
                    } else {
                        strike(player, body, awake ? LucciRules.RUSH_PULSE : LucciRules.BARRAGE_PULSE, d.m_82490_(-LucciRules.BARRAGE_DRAW),
                            null, d, false, FightSounds.PUNCH);
                    }
                }
                ShipStrikes.line(player, from, from.m_82549_(d.m_82490_(LucciRules.BARRAGE_REACH)), LucciRules.BARRAGE_HALF,
                    last ? LucciRules.BARRAGE_FINAL : LucciRules.BARRAGE_PULSE);
                ItoMoves.sound(player, from, last ? FightSounds.WHOOSH_HEAVY : FightSounds.WHOOSH, 0.6F, 1.2F + 0.05F * (pulses.length - 1));
            });
        }
    }

    static void rake(ServerPlayer player, State s, long now) {
        if (!open(player, LucciKit.RAKE)) {
            return;
        }
        ItoMoves.cool(player, LucciKit.RAKE, LucciRules.RAKE_COOL);
        s.busyUntil = now + length(player, LucciForm.RANKYAKU_KICK) - 2;
        clip(player, LucciForm.RANKYAKU_KICK);
        ItoMoves.sound(player, player.m_20182_(), FightSounds.WHOOSH_HEAVY, 0.9F, 0.7F);
        later(player, LucciForm.kickAt(false), () -> {
            Vec3 from = chest(player, 0.9).m_82520_(0.0, -0.7, 0.0);
            throwBlade(player, from, way(player, from, aim(player, 30.0)), LucciRules.RAKE_WIDTH, LucciRules.RAKE_RANGE,
                haki(player, LucciRules.RAKE_DAMAGE), 0.0, null);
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
                Vec3 v = player.m_20184_();
                StyleCombat.push(player, new Vec3(way.f_82479_ * speed, Math.min(v.f_82480_, 0.0), way.f_82481_ * speed));
                player.f_19789_ = 0.0F;
                LivingEntity body = first(player, chest(player, 0.0).m_82520_(0.0, -0.6, 0.0), way, reach + speed, 0.9);
                if (body != null) {
                    done[0] = true;
                    StyleCombat.push(player, new Vec3(0.0, Math.min(player.m_20184_().f_82480_, 0.0), 0.0));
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
        StyleCombat.push(player, new Vec3(v.f_82479_ * 0.35, Math.min(v.f_82480_, 0.0), v.f_82481_ * 0.35));
        ItoMoves.fx(player, DUST, ++seeds, player.m_20182_(), StyleCombat.facing(player), 0, 0, 1.0, 0);
        ItoMoves.sound(player, player.m_20182_(), FightSounds.SHAVE, 0.7F, 0.7F);
        State s = state(player);
        s.busyUntil = Math.max(s.busyUntil, now(player) + length(player, LucciForm.SKID) - 2);
    }

    static void pounce(ServerPlayer player, State s, long now) {
        if (!open(player, LucciKit.POUNCE) || player.m_20159_()) {
            return;
        }
        ItoMoves.cool(player, LucciKit.POUNCE, LucciRules.POUNCE_COOL);
        int ticks = LucciRules.rush(LucciRules.POUNCE_RANGE, LucciRules.POUNCE_SPEED);
        s.busyUntil = now + ticks + LucciForm.SLAM_AT + 6;
        Vec3 d = StyleCombat.facing(player);
        ItoMoves.sound(player, player.m_20182_(), FightSounds.SHAVE, 0.9F, 0.8F);
        rushing(player, d, LucciRules.POUNCE_RANGE, LucciRules.POUNCE_SPEED, LucciRules.CATCH, body -> {
            clip(player, LucciForm.POUNCE_GRAB_SLAM);
            State t = state(player);
            boolean seized = seize(player, t, body, 0.4, LucciForm.SLAM_AT);
            ItoMoves.sound(player, StyleCombat.middle(body), FightSounds.PUNCH, 0.8F, 0.7F);
            later(player, LucciForm.SLAM_AT, () -> {
                letGo(state(player));
                Vec3 down = seized ? new Vec3(d.f_82479_ * 0.2, -0.9, d.f_82481_ * 0.2) : thrown(d, 1.0);
                strike(player, body, LucciRules.POUNCE_DAMAGE, down, Hit.Weight.HEAVY, d, true, FightSounds.PUNCH_HEAVY);
                stomp(player, body.m_20182_(), 1.6, 0.0F, 0);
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
            later(player, Math.round(kicks[i] * 20.0F), () -> {
                Vec3 f = StyleCombat.facing(player);
                ItoMoves.sound(player, chest(player, 0.5), last ? FightSounds.WHOOSH_HEAVY : FightSounds.WHOOSH, 0.7F, last ? 0.8F : 1.15F);
                for (LivingEntity body : arc(player, LucciRules.WHEEL_REACH, LucciRules.WHEEL_ARC)) {
                    Vec3 d = way(player, player.m_20182_(), body.m_20182_());
                    if (last) {
                        strike(player, body, LucciRules.WHEEL_FINAL, thrown(d, LucciRules.WHEEL_THROW), Hit.Weight.HEAVY, d, true,
                            FightSounds.KICK_HEAVY);
                    } else {
                        strike(player, body, LucciRules.WHEEL_KICK, d.m_82490_(0.05), null, d, false, FightSounds.KICK);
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
        ItoMoves.sound(player, chest(player, 0.0), FightSounds.WHOOSH_HEAVY, 0.6F, 0.7F);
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
        ItoMoves.sound(player, chest(player, 0.0), FightSounds.WHOOSH, 0.8F, 1.3F);
        later(player, LucciForm.fingerAt(false), () -> {
            Vec3 from = chest(player, 0.5);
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
        ItoMoves.sound(player, chest(player, 0.0), FightSounds.WHOOSH_HEAVY, 0.9F, 0.55F);
        later(player, LucciForm.kingAt(false), () -> {
            Vec3 fists = chest(player, 0.9);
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
        ItoMoves.sound(player, from, "piece.iron.slam", 1.3F, 0.7F);
        ItoMoves.sound(player, from, FightSounds.AIR_SHOT, 1.2F, 0.5F);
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
            strike(player, body, share, thrown(d, LucciRules.ROKU_THROW), Hit.Weight.HEAVY, d, true, FightSounds.PUNCH_HEAVY);
        }
    }

    static void fangs(ServerPlayer player, State s, long now) {
        if (!open(player, LucciKit.FANGS)) {
            return;
        }
        ItoMoves.cool(player, LucciKit.FANGS, LucciRules.FANGS_COOL);
        s.busyUntil = now + length(player, LucciForm.KICK_BARRAGE) - 2;
        clip(player, LucciForm.KICK_BARRAGE);
        Map<Integer, Float> dealt = new HashMap<>();
        float[] kicks = LucciForm.AWAKENED_KICKS;
        for (int i = 0; i < kicks.length; i++) {
            double fan = LucciRules.FANGS_FAN[i];
            later(player, Math.round(kicks[i] * 20.0F), () -> {
                Vec3 from = chest(player, 0.9).m_82520_(0.0, -0.6, 0.0);
                Vec3 aim = way(player, from, aim(player, 30.0));
                double a = Math.toRadians(-fan);
                Vec3 d = new Vec3(aim.f_82479_ * Math.cos(a) - aim.f_82481_ * Math.sin(a), aim.f_82480_,
                    aim.f_82479_ * Math.sin(a) + aim.f_82481_ * Math.cos(a)).m_82541_();
                throwBlade(player, from, d, LucciRules.FANGS_WIDTH, LucciRules.FANGS_RANGE, haki(player, LucciRules.FANG_DAMAGE), fan * 0.6, dealt);
            });
        }
    }

    static void hunt(ServerPlayer player, State s, long now) {
        if (!open(player, LucciKit.HUNT) || player.m_20159_()) {
            return;
        }
        ItoMoves.cool(player, LucciKit.HUNT, LucciRules.HUNT_COOL);
        int ticks = LucciRules.rush(LucciRules.HUNT_RANGE, LucciRules.HUNT_SPEED);
        s.busyUntil = now + ticks + LucciForm.THROW_AT + 4;
        ItoMoves.sound(player, player.m_20182_(), FightSounds.SHAVE, 1.0F, 0.7F);
        rushing(player, null, LucciRules.HUNT_RANGE, LucciRules.HUNT_SPEED, 1.5, body -> {
            clip(player, LucciForm.HUNT_GRAB_THROW);
            State t = state(player);
            boolean seized = seize(player, t, body, LucciRules.HUNT_HOLD, LucciForm.THROW_AT);
            ItoMoves.sound(player, StyleCombat.middle(body), FightSounds.PUNCH, 0.9F, 0.6F);
            later(player, LucciForm.THROW_AT, () -> {
                letGo(state(player));
                Vec3 d = StyleCombat.facing(player);
                Vec3 push = seized ? thrown(d, LucciRules.HUNT_THROW).m_82520_(0.0, 0.25, 0.0) : thrown(d, 1.0);
                strike(player, body, LucciRules.HUNT_DAMAGE, push, Hit.Weight.HEAVY, d, true, FightSounds.PUNCH_HEAVY);
            });
        }, () -> skid(player));
    }

    static void breaker(ServerPlayer player, State s, long now) {
        if (!open(player, LucciKit.BREAKER)) {
            return;
        }
        ItoMoves.cool(player, LucciKit.BREAKER, LucciRules.BREAKER_COOL);
        int snap = LucciForm.SNARL_PEAK + LucciForm.kingAt(true);
        s.busyUntil = now + LucciForm.SNARL_PEAK + length(player, LucciForm.ROKUOGAN) - 2;
        Vec3 v = player.m_20184_();
        StyleCombat.push(player, new Vec3(0.0, Math.min(v.f_82480_, 0.0), 0.0)); // planted
        clip(player, LucciForm.SNARL);
        ItoMoves.sound(player, chest(player, 0.0), FightSounds.WHOOSH_HEAVY, 1.0F, 0.45F);
        later(player, LucciForm.SNARL_PEAK, () -> clip(player, LucciForm.ROKUOGAN));
        later(player, snap, () -> {
            ServerLevel level = (ServerLevel) player.m_9236_();
            Vec3 feet = player.m_20182_();
            ItoMoves.fx(player, BURST, ++seeds, feet, Vec3.f_82478_, 0, 0, LucciRules.BREAKER_RADIUS, 0);
            ItoMoves.sound(player, feet, "piece.iron.slam", 1.4F, 0.6F);
            ItoMoves.sound(player, feet, FightSounds.AIR_SHOT, 1.2F, 0.45F);
            ConquerorAura.exploded(player, level, feet.m_82520_(0.0, 1.6, 0.0), LucciRules.BREAKER_RADIUS);
            ShipStrikes.sphere(player, feet.m_82520_(0.0, 1.0, 0.0), LucciRules.BREAKER_RADIUS, LucciRules.BREAKER_DAMAGE);
            for (LivingEntity body : ItoMoves.foes(player, feet.m_82520_(0.0, 1.0, 0.0), LucciRules.BREAKER_RADIUS + 1.0)) {
                Vec3 c = StyleCombat.middle(body);
                double flat = Math.hypot(c.f_82479_ - feet.f_82479_, c.f_82481_ - feet.f_82481_) - body.m_20205_() * 0.5;
                if (flat > LucciRules.BREAKER_RADIUS || Math.abs(c.f_82480_ - feet.f_82480_ - 1.0) > 3.5) {
                    continue;
                }
                Vec3 out = way(player, feet, c);
                strike(player, body, LucciRules.BREAKER_DAMAGE, thrown(out, LucciRules.BREAKER_THROW), Hit.Weight.HEAVY, out, true,
                    FightSounds.PUNCH_HEAVY);
            }
        });
    }

    static void reversal(ServerPlayer player, State s, long now) {
        if (!open(player, LucciKit.REVERSAL)) {
            return;
        }
        ItoMoves.cool(player, LucciKit.REVERSAL, LucciRules.REVERSAL_COOL);
        s.reversalUntil = now + LucciRules.REVERSAL_WINDOW;
        s.busyUntil = now + LucciRules.REVERSAL_WINDOW;
        ItoMoves.fx(player, RING, ++seeds, player.m_20182_().m_82520_(0.0, 0.05, 0.0), new Vec3(0, 1, 0), 0, 0, 0.8, 0);
        ItoMoves.sound(player, chest(player, 0.0), FightSounds.WHOOSH, 0.6F, 1.5F);
        int generation = s.generation;
        later(player, LucciRules.REVERSAL_WINDOW + 1, () -> {
            State t = state(player);
            if (t.reversalUntil >= 0 && t.generation == generation) {
                t.reversalUntil = -1; // a whiff: no counter, a short recovery
                t.busyUntil = now(player) + LucciRules.REVERSAL_WHIFF;
            }
        });
    }

    /** Afterimage Reversal: an afterimage left, the body at the attacker's side (never through a wall), two Shigan into it. */
    static void reversalAnswer(ServerPlayer player, State s, LivingEntity attacker) {
        long now = now(player);
        s.reversalUntil = -1;
        s.generation++;
        int combo = LucciForm.SIDESTEP_AT + LucciForm.comboSecond(true);
        s.busyUntil = now + combo + 4;
        Vec3 feet = player.m_20182_();
        Vec3 to = beside(player, attacker);
        clip(player, LucciForm.SIDESTEP);
        if (to != null) {
            ItoMoves.fx(player, SLIP, ++seeds, feet, way(player, feet, to), 0, 0, player.m_20206_(), 0);
            player.m_6021_(to.f_82479_, to.f_82480_, to.f_82481_);
        }
        ItoMoves.sound(player, feet, FightSounds.SHAVE, 0.9F, 1.3F);
        later(player, LucciForm.SIDESTEP_AT, () -> clip(player, LucciForm.FINGER_COMBO));
        for (int k = 0; k < 2; k++) {
            int at = LucciForm.SIDESTEP_AT + (k == 0 ? LucciForm.comboFirst(true) : LucciForm.comboSecond(true));
            later(player, at, () -> {
                Vec3 from = chest(player, 0.3);
                finger(player, from, way(player, from, StyleCombat.middle(attacker)), LucciRules.SHIGAN_REACH + 1.0, LucciRules.REVERSAL_DAMAGE,
                    attacker);
            });
        }
    }

    /** Where at {@code attacker}'s side the body can stand, reached with no wall between (null: nowhere: it slips in place). */
    static Vec3 beside(ServerPlayer player, LivingEntity attacker) {
        Vec3 a = attacker.m_20182_();
        Vec3 d = player.m_20182_().m_82546_(a);
        Vec3 flat = new Vec3(d.f_82479_, 0.0, d.f_82481_);
        flat = flat.m_82556_() < 1.0E-6 ? StyleCombat.facing(attacker) : flat.m_82541_();
        Vec3 side = new Vec3(-flat.f_82481_, 0.0, flat.f_82479_);
        double out = attacker.m_20205_() * 0.5 + player.m_20205_() * 0.5 + LucciRules.REVERSAL_SIDE * 0.5;
        for (int k = 0; k < 2; k++) {
            Vec3 to = a.m_82549_(side.m_82490_(k == 0 ? out : -out));
            Vec3 mid = new Vec3(0.0, player.m_20206_() * 0.5, 0.0);
            BlockHitResult wall = player.m_9236_().m_45547_(new ClipContext(player.m_20182_().m_82549_(mid), to.m_82549_(mid),
                ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
            if (wall.m_6662_() != HitResult.Type.BLOCK
                && player.m_9236_().m_45756_(player, player.m_20191_().m_82383_(to.m_82546_(player.m_20182_())))) {
                return to;
            }
        }
        return null;
    }

    static void apex(ServerPlayer player, State s, long now) {
        if (!open(player, LucciKit.APEX) || player.m_20159_()) {
            return;
        }
        ItoMoves.cool(player, LucciKit.APEX, LucciRules.APEX_COOL);
        int lunge = LucciRules.rush(LucciRules.APEX_RANGE, LucciRules.APEX_SPEED);
        int barrage = length(player, LucciForm.PUNCH_BARRAGE);
        s.busyUntil = now + LucciRules.APEX_BRACE + lunge + barrage + LucciForm.kingAt(true) + 6;
        clip(player, LucciForm.RAISE_GUARD);
        ItoMoves.sound(player, chest(player, 0.0), FightSounds.WHOOSH_HEAVY, 0.9F, 0.5F);
        later(player, LucciRules.APEX_BRACE, () -> {
            Vec3 d = StyleCombat.facing(player);
            ItoMoves.sound(player, player.m_20182_(), FightSounds.SHAVE, 1.0F, 0.6F);
            rushing(player, d, LucciRules.APEX_RANGE, LucciRules.APEX_SPEED, 1.6, body -> apexCaught(player, body, d), () -> skid(player));
        });
    }

    /** Apex Rokuogan's catch: the barrage into the one caught (held in front), then the point-blank Rokuogan through whoever is behind. */
    static void apexCaught(ServerPlayer player, LivingEntity body, Vec3 d) {
        State s = state(player);
        int barrage = length(player, LucciForm.PUNCH_BARRAGE);
        clip(player, LucciForm.PUNCH_BARRAGE);
        seize(player, s, body, 0.6, barrage + LucciForm.kingAt(true));
        face(player, player.m_146908_(), barrage + LucciForm.kingAt(true) + 4);
        int[] pulses = LucciForm.pulses(LucciForm.AWAKENED_PUNCHES, LucciRules.PUNCHES_A_PULSE);
        for (int i = 0; i < pulses.length; i++) {
            boolean last = i == pulses.length - 1;
            later(player, pulses[i], () -> {
                if (body.m_6084_()) {
                    strike(player, body, last ? LucciRules.APEX_FINAL : LucciRules.APEX_PULSE, Vec3.f_82478_, last ? Hit.Weight.MEDIUM : null, d,
                        last, last ? FightSounds.PUNCH_HEAVY : FightSounds.PUNCH);
                }
                ItoMoves.sound(player, chest(player, 0.5), FightSounds.WHOOSH, 0.6F, 1.3F);
            });
        }
        later(player, barrage, () -> clip(player, LucciForm.ROKUOGAN));
        later(player, barrage + LucciForm.kingAt(true), () -> {
            letGo(state(player));
            Vec3 fists = chest(player, 0.9);
            if (body.m_6084_()) {
                strike(player, body, LucciRules.APEX_ROKU, thrown(d, LucciRules.ROKU_THROW + 1.0), Hit.Weight.HEAVY, d, true, FightSounds.PUNCH_HEAVY);
            }
            Vec3 behind = body.m_6084_() ? StyleCombat.middle(body) : fists;
            shockwave(player, behind, d, LucciRules.APEX_BEHIND, LucciRules.ROKU_HALF, LucciRules.APEX_WAVE, body, true);
        });
    }

    // ------------------------------------------------------------------------------------------------------ the blades

    /**
     * A blade of air from {@code from} along {@code d}: flown {@code range} (stopped at the first solid block), {@code width} across its
     * span, tilted {@code tilt} degrees, cutting every foe under its span once; {@code dealt} (Six Fangs): what each body has been dealt by
     * the cast's blades, never past its cap.
     */
    static void throwBlade(ServerPlayer player, Vec3 from, Vec3 d, double width, double range, float damage, double tilt, Map<Integer, Float> dealt) {
        ServerLevel level = (ServerLevel) player.m_9236_();
        BlockHitResult wall = level.m_45547_(new ClipContext(from, from.m_82549_(d.m_82490_(range)), ClipContext.Block.COLLIDER,
            ClipContext.Fluid.NONE, player));
        double reach = wall.m_6662_() == HitResult.Type.BLOCK ? Math.max(0.5, wall.m_82450_().m_82554_(from)) : range;
        int flight = LucciRules.flight(reach);
        int seed = ++seeds;
        ItoMoves.fx(player, BLADE, seed, from, d, width, tilt, reach, flight);
        ItoMoves.fx(player, LAUNCH, seed, from, d, 0, 0, width, 0);
        ItoMoves.sound(player, from, FightSounds.AIR_BLADE, 1.2F, width > 6.0 ? 0.7F : 0.9F);
        ItoMoves.sound(player, from, FightSounds.WHOOSH_HEAVY, 0.8F, 0.8F);
        ItoMoves.lightning(player, from);
        ShipStrikes.line(player, from, from.m_82549_(d.m_82490_(reach)), width * 0.5, damage);
        Set<Integer> struck = new HashSet<>();
        for (int t = 1; t <= flight; t++) {
            int tick = t;
            later(player, t, () -> {
                double a = Math.min(reach, LucciRules.BLADE_SPEED * (tick - 1));
                double b = Math.min(reach, LucciRules.BLADE_SPEED * tick);
                bladeTick(player, from.m_82549_(d.m_82490_(a)), d, b - a, width, tilt, damage, struck, dealt, seed);
                if (tick == flight) {
                    ItoMoves.fx(player, BLADE_END, seed, from.m_82549_(d.m_82490_(reach)), d, 0, 0, 0, 0);
                }
            });
        }
    }

    /** The blade's sweep this tick: every foe under its tilted span along {@code step} of its flight is cut, each once. */
    static void bladeTick(ServerPlayer player, Vec3 p, Vec3 d, double step, double width, double tilt, float damage, Set<Integer> struck,
                          Map<Integer, Float> dealt, int seed) {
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
            float deal = damage;
            if (dealt != null) {
                float before = dealt.getOrDefault(body.m_19879_(), 0.0F);
                deal = LucciRules.capped(before, damage);
                if (deal <= 0.05F) {
                    continue;
                }
                dealt.put(body.m_19879_(), before + deal);
            }
            Vec3 c = StyleCombat.middle(body);
            if (hit(player, body, deal, thrown(d, 1.4), Hit.Weight.MEDIUM)) {
                ItoMoves.fx(player, CUT, seed, c, d, 0, 0, 0, 0);
                ItoMoves.sound(player, c, "piece.supa.cut", 1.0F, 0.85F);
                ItoMoves.lightning(player, c);
            }
        }
    }

    // ------------------------------------------------------------------------------------------------------ the counters

    /** A melee blow at a user whose Kami-e or Afterimage Reversal window is open: slipped, and answered. */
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
        boolean reversal = now <= s.reversalUntil;
        if (!kamie && !reversal) {
            return;
        }
        LivingEntity attacker = melee(player, event.getSource());
        if (attacker == null) {
            return;
        }
        event.setCanceled(true);
        if (kamie && phase(player) == LucciForm.HUMAN) {
            kamieAnswer(player, s, attacker);
        } else if (reversal && awakened(player)) {
            reversalAnswer(player, s, attacker);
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
        ItoMoves.fx(player, RING, ++seeds, at, way(player, at, by.m_20182_().m_82520_(0.0, 1.0, 0.0)), 1, 0, 0.9, 0);
        ItoMoves.sound(player, at, "piece.iron.slam", 0.6F, 1.3F);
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
