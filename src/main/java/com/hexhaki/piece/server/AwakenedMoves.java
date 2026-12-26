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
import com.hexhaki.fruit.FruitUtil;
import com.hexhaki.piece.fleet.Hulls;
import com.hexhaki.piece.lucci.AwakenedRules;
import com.hexhaki.piece.lucci.LucciForm;
import com.hexhaki.piece.lucci.LucciScene;
import com.hexhaki.piece.lucci.LucciSounds;
import com.hexhaki.piece.style.Hit;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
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
 * The awakened leopard's own kit on the server (6.3.0; the numbers and paths lucci/AwakenedRules, the clips HexB1tDev's in
 * input/neko_v3): Six Styles on the attack button, Finger Pistol held on X, Sonic Kick on C, Infinity Drive on V and the ultimate,
 * Heaven's Demise, on B. The two cutscenes take a foe in sight, hold it where the clip puts it (a boss is never moved: its door asks the
 * guard), keep the user where it stands, and leave the one caught able to neither move nor use a power (server/Pins) until they end.
 * Effects go out as S2CUoFx 793 to 796 (client/lucci/LucciFx draws them with lucci/FangArt and lucci/DemiseArt); the blows are the fruit's own damage
 * through server/LucciMoves' helpers, with the Conqueror's lightning on every one and out of every burst.
 */
public final class AwakenedMoves {
    /** One of the moves' effects: bx which ({@link #SIX} on), id its seed, x, y, z where, a its way, by and size its own. */
    public static final int AWAKE = 793;
    /** Sonic Kick's bolt: id its seed, x, y, z where it leaves, a its flight, size its reach, ticks its flight. */
    public static final int BOLT = 794;
    /** A bolt burst: id its seed. */
    public static final int BOLT_END = 795;
    /** A cutscene: bx 1 Infinity Drive, 2 Heaven's Demise (0: over); id the one caught; x, y, z the user's feet; by its facing (yaw). */
    public static final int SCENE = 796;

    /** The effects ({@link #AWAKE}'s bx). */
    public static final int SIX = 0;
    public static final int JAB = 1;
    public static final int THRUST = 2;
    public static final int WALL = 3;
    public static final int KICK = 4;
    public static final int BLAST = 5;
    public static final int DASH = 6;
    public static final int FLASH = 7;
    public static final int STAR = 8;
    public static final int ORB = 9;
    public static final int STRIKE = 10;
    public static final int DEMISE = 11;
    /** Heaven's Demise's last flare: the blast at the foot of the beam. */
    public static final int FINALE = 12;
    /** One of Infinity Drive's blows: claw scratches and black fire (the leopard's own, never a cartoon star). */
    public static final int CLAW = 13;
    /** The hybrid's own, sent the same way: Leopard Barrage's fists of air down the lane, a kick of Fang Wheel swung round the body. */
    public static final int FLURRY = 14;
    public static final int SWEEP = 15;

    public static final int SCENE_DRIVE = 1;
    public static final int SCENE_DEMISE = 2;

    /** One user's awakened moves under way. */
    static final class State {
        int sixStep = -1;
        long sixAt;
        boolean sixQueued;
        long pistolFrom = -1;
        boolean pistolHeld;
        final Set<LivingEntity> caught = new LinkedHashSet<>();
        int scene;
        long sceneFrom;
        long sceneUntil;
        LivingEntity target;
        Vec3 feet;
        Vec3 targetFeet;
        float yaw;
    }

    private static final Map<UUID, State> STATES = WorldMemory.of(new HashMap<>());
    private static int seeds;

    private AwakenedMoves() {
    }

    static State state(ServerPlayer player) {
        return STATES.computeIfAbsent(player.m_20148_(), k -> new State());
    }

    /** A change of form, death or leaving: the chain, the barrage and the cutscene dropped, the one caught let go. */
    static void forget(ServerPlayer player) {
        State s = STATES.get(player.m_20148_());
        if (s == null) {
            return;
        }
        if (s.scene != 0) {
            endScene(player, s);
        }
        s.sixStep = -1;
        s.sixQueued = false;
        s.pistolFrom = -1;
        s.pistolHeld = false;
        s.caught.clear();
    }

    static void gone(ServerPlayer player) {
        forget(player);
        STATES.remove(player.m_20148_());
    }

    static void clear() {
        STATES.clear();
    }

    static void fx(ServerPlayer player, int effect, Vec3 at, Vec3 a, double by, double size) {
        ItoMoves.fx(player, AWAKE, ++seeds, at, a, effect, by, size, 0);
    }

    // ------------------------------------------------------------------------------------------------------ the keys

    /** X, C, V or B ({@code key} 0 to 3) in the awakened form. */
    static void press(ServerPlayer player, int key, long now) {
        State s = state(player);
        if (s.scene != 0 || s.pistolFrom >= 0) {
            return;
        }
        switch (key) {
            case 0 -> pistol(player, s, now);
            case 1 -> sonic(player, now);
            case 2 -> scene(player, s, now, SCENE_DRIVE);
            case 3 -> scene(player, s, now, SCENE_DEMISE);
            default -> {
            }
        }
    }

    static void release(ServerPlayer player) {
        State s = STATES.get(player.m_20148_());
        if (s != null && s.pistolHeld) {
            pistolRelease(player, s, LucciMoves.now(player));
        }
    }

    /** Each tick of the user: the chain's queued blow, the barrage's jabs and drag, the cutscene's hold. */
    static void tick(ServerPlayer player) {
        State s = STATES.get(player.m_20148_());
        if (s == null) {
            return;
        }
        long now = LucciMoves.now(player);
        if (s.sixStep >= 0) {
            long since = now - s.sixAt;
            int end = AwakenedRules.SIX_END[s.sixStep];
            if (s.sixQueued && since >= end && s.sixStep < AwakenedRules.SIX_END.length - 1) {
                sixBlow(player, s, s.sixStep + 1, now);
            } else if (since > end + AwakenedRules.SIX_WINDOW + AwakenedRules.SIX_REST) {
                s.sixStep = -1; // the chain let go
                s.sixQueued = false;
            }
        }
        if (s.pistolFrom >= 0 && s.pistolHeld) {
            pistolTick(player, s, now);
        }
        if (s.scene != 0) {
            sceneTick(player, s, now);
        }
    }

    // ------------------------------------------------------------------------------------------------------ M1: Six Styles

    static void click(ServerPlayer player) {
        if (Powers.off(player) || !FruitData.unlocked(player, LucciKit.SIX)) {
            return;
        }
        State s = state(player);
        long now = LucciMoves.now(player);
        if (s.scene != 0 || s.pistolFrom >= 0) {
            return;
        }
        if (s.sixStep < 0 && now < LucciMoves.state(player).busyUntil) {
            return; // another of the form's moves is under way
        }
        switch (AwakenedRules.click(s.sixStep, now - s.sixAt)) {
            case AwakenedRules.SIX_QUEUE -> s.sixQueued = true;
            case AwakenedRules.SIX_NEXT -> sixBlow(player, s, s.sixStep + 1, now);
            case AwakenedRules.SIX_START -> sixBlow(player, s, 0, now);
            default -> {
            }
        }
    }

    static void sixBlow(ServerPlayer player, State s, int step, long now) {
        s.sixStep = step;
        s.sixAt = now;
        s.sixQueued = false;
        LucciMoves.state(player).busyUntil = now + AwakenedRules.SIX_END[step];
        LucciMoves.clip(player, LucciForm.M1_1 + step);
        ItoMoves.sound(player, LucciMoves.chest(player, 0.0), LucciSounds.SWING, 0.7F, step == 4 ? 0.85F : 1.05F + 0.05F * step);
        stepIn(player, AwakenedRules.SIX_AT[step]);
        LucciMoves.later(player, AwakenedRules.SIX_AT[step], () -> sixLand(player, step));
    }

    /** A blow's own step in: with a foe ahead just out of the claws' reach, the body closes on it over the blow's {@code ticks}. */
    static void stepIn(ServerPlayer player, int ticks) {
        if (!player.m_20096_()) {
            return;
        }
        double near = Double.MAX_VALUE;
        for (LivingEntity body : LucciMoves.arc(player, AwakenedRules.SIX_REACH + AwakenedRules.SIX_STEP, AwakenedRules.SIX_ARC)) {
            double x = body.m_20185_() - player.m_20185_();
            double z = body.m_20189_() - player.m_20189_();
            near = Math.min(near, Math.sqrt(x * x + z * z) - body.m_20205_() * 0.5);
        }
        double by = AwakenedRules.stepIn(near);
        if (by <= 0.0) {
            return;
        }
        Vec3 d = StyleCombat.facing(player);
        for (int k = 0; k < ticks; k++) {
            LucciMoves.later(player, k, () -> Carry.along(player, d.f_82479_ * by / ticks, d.f_82481_ * by / ticks));
        }
    }

    /** Where a blow of {@code hand} (its place in the world) meets {@code body} struck along {@code d}: its near side, at the hand's height. */
    static Vec3 met(LivingEntity body, Vec3 hand, Vec3 d) {
        Vec3 c = StyleCombat.middle(body);
        double low = body.m_20186_() + body.m_20206_() * 0.35;
        double y = Math.max(low, Math.min(body.m_20186_() + body.m_20206_() * 0.95, hand.f_82480_));
        return new Vec3(c.f_82479_ - d.f_82479_ * body.m_20205_() * 0.5, y, c.f_82481_ - d.f_82481_ * body.m_20205_() * 0.5);
    }

    static void sixLand(ServerPlayer player, int step) {
        boolean last = step == AwakenedRules.SIX_END.length - 1;
        Vec3 d = StyleCombat.facing(player);
        Vec3 hand = LucciMoves.at(player, LucciScene.fist(true, LucciForm.M1_1 + step, AwakenedRules.SIX_AT[step], false));
        Vec3 at = hand;
        double nearest = Double.MAX_VALUE;
        Vec3 feet = player.m_20182_();
        for (LivingEntity body : LucciMoves.arc(player, AwakenedRules.SIX_REACH, AwakenedRules.SIX_ARC)) {
            Vec3 push = last ? new Vec3(d.f_82479_ * AwakenedRules.SIX_BACK, AwakenedRules.SIX_LIFT, d.f_82481_ * AwakenedRules.SIX_BACK)
                : d.m_82490_(0.25);
            boolean landed = LucciMoves.strike(player, body, AwakenedRules.SIX_DAMAGE[step], push, last ? Hit.Weight.HEAVY : Hit.Weight.MEDIUM,
                d, last, last ? LucciSounds.HIT : LucciSounds.CLAW);
            double far = body.m_20182_().m_82557_(feet);
            if (landed && far < nearest) {
                nearest = far;
                at = met(body, hand, d);
            }
            if (landed && last) {
                watch(player, body);
            }
        }
        fx(player, SIX, at, d, step, 0);
        ShipStrikes.sphere(player, at, 1.5, AwakenedRules.SIX_DAMAGE[step]);
        if (nearest == Double.MAX_VALUE) {
            ItoMoves.lightning(player, at); // the Conqueror's lightning off a blow into the air too
        }
    }

    // ------------------------------------------------------------------------------------------------------ X: Finger Pistol

    static void pistol(ServerPlayer player, State s, long now) {
        if (!LucciMoves.open(player, LucciKit.PISTOL)) {
            return;
        }
        ItoMoves.cool(player, LucciKit.PISTOL, AwakenedRules.PISTOL_COOL);
        s.sixStep = -1;
        s.pistolFrom = now;
        s.pistolHeld = true;
        s.caught.clear();
        LucciMoves.state(player).busyUntil = now + AwakenedRules.PISTOL_OPEN + AwakenedRules.PISTOL_MOST + AwakenedRules.PISTOL_RELEASE;
        LucciMoves.clip(player, LucciForm.X_START);
        ItoMoves.sound(player, LucciMoves.chest(player, 0.0), LucciSounds.GROWL, 0.7F, 1.0F);
        LucciMoves.later(player, AwakenedRules.PISTOL_OPEN, () -> {
            if (state(player).pistolHeld) {
                LucciMoves.hold(player, LucciForm.X_HOLD);
            }
        });
    }

    static void pistolTick(ServerPlayer player, State s, long now) {
        long t = now - s.pistolFrom;
        if (t >= AwakenedRules.PISTOL_OPEN + AwakenedRules.PISTOL_MOST) {
            pistolRelease(player, s, now);
            return;
        }
        if (t < AwakenedRules.PISTOL_OPEN) {
            return;
        }
        Vec3 f = StyleCombat.facing(player);
        Carry.along(player, f.f_82479_ * AwakenedRules.PISTOL_STEP, f.f_82481_ * AwakenedRules.PISTOL_STEP);
        Vec3 from = LucciMoves.chest(player, 0.3);
        s.caught.addAll(LucciMoves.lane(player, from, f, AwakenedRules.PISTOL_REACH, AwakenedRules.PISTOL_HALF));
        s.caught.removeIf(b -> !b.m_6084_() || b.m_9236_() != player.m_9236_() || b.m_20182_().m_82554_(player.m_20182_()) > 8.0);
        int k = 0;
        for (LivingEntity body : s.caught) {
            drag(player, body, AwakenedRules.PISTOL_HOLD, (k % 3 - 1) * 0.9 * (k / 3 + 1));
            k++;
        }
        if ((t - AwakenedRules.PISTOL_OPEN) % AwakenedRules.PISTOL_EVERY == 0) {
            Vec3 hand = LucciMoves.at(player, LucciScene.fist(true, LucciForm.X_HOLD, t - AwakenedRules.PISTOL_OPEN, true));
            // over a copy: a blow answered (thorns, a counter) can kill the striker, whose fruit then lets go of everyone caught
            for (LivingEntity body : List.copyOf(s.caught)) {
                if (s.pistolFrom < 0) {
                    return;
                }
                Vec3 at = met(body, hand, f);
                if (LucciMoves.hit(player, body, AwakenedRules.PISTOL_JAB, Vec3.f_82478_, null)) {
                    fx(player, JAB, at, f, 0, 0);
                    ItoMoves.lightning(player, at);
                }
            }
            if (s.caught.isEmpty() && (t - AwakenedRules.PISTOL_OPEN) % (AwakenedRules.PISTOL_EVERY * 3) == 0) {
                fx(player, JAB, hand, f, 0, 0); // jabs into the air
            }
            ItoMoves.sound(player, hand, LucciSounds.JAB, s.caught.isEmpty() ? 0.35F : 0.75F, 1.05F + player.m_217043_().m_188501_() * 0.15F);
        }
    }

    /** {@code body} held up on the fists in front of the user ({@code ahead} blocks, {@code side} to its left), its motion stilled. */
    static void drag(ServerPlayer player, LivingEntity body, double ahead, double side) {
        if (com.hexhaki.piece.boss.BossGuard.immovable(body) || !CrowdControl.allow(body, player, 4)) {
            return;
        }
        Vec3 f = StyleCombat.facing(player);
        Vec3 at = player.m_20182_().m_82549_(f.m_82490_(ahead + body.m_20205_() * 0.5)).m_82520_(-f.f_82481_ * side, 0.0, f.f_82479_ * side);
        place(player, body, new Vec3(at.f_82479_, player.m_20186_() + AwakenedRules.lifted(AwakenedRules.FISTS, body.m_20206_()), at.f_82481_));
    }

    /** A body put at {@code feet} unless a block is there, its motion and its fall stilled. */
    static void place(ServerPlayer player, LivingEntity body, Vec3 feet) {
        if (com.hexhaki.piece.boss.BossGuard.immovable(body)) {
            return;
        }
        if (player.m_9236_().m_45756_(body, body.m_20191_().m_82386_(feet.f_82479_ - body.m_20185_(), feet.f_82480_ - body.m_20186_(),
            feet.f_82481_ - body.m_20189_()))) {
            body.m_6021_(feet.f_82479_, feet.f_82480_, feet.f_82481_);
        }
        body.m_20256_(Vec3.f_82478_);
        body.f_19789_ = 0.0F;
    }

    static void pistolRelease(ServerPlayer player, State s, long now) {
        if (s.pistolFrom < 0 || !s.pistolHeld) {
            return;
        }
        s.pistolHeld = false;
        LucciMoves.hold(player, -1);
        LucciMoves.clip(player, LucciForm.X_RELEASE);
        LucciMoves.state(player).busyUntil = now + AwakenedRules.PISTOL_RELEASE;
        List<LivingEntity> held = new ArrayList<>(s.caught);
        LucciMoves.later(player, AwakenedRules.PISTOL_FINAL_AT, () -> {
            State t = state(player);
            Vec3 d = StyleCombat.facing(player);
            Vec3 from = LucciMoves.chest(player, 0.3);
            Set<LivingEntity> all = new LinkedHashSet<>(held);
            all.addAll(LucciMoves.lane(player, from, d, AwakenedRules.PISTOL_REACH, AwakenedRules.PISTOL_HALF));
            Vec3 hand = LucciMoves.at(player, LucciScene.fist(true, LucciForm.X_RELEASE, AwakenedRules.PISTOL_FINAL_AT, false));
            Vec3 at = hand;
            boolean first = true;
            for (LivingEntity body : all) {
                if (!body.m_6084_() || body.m_20182_().m_82554_(player.m_20182_()) > 8.0) {
                    continue;
                }
                Vec3 push = LucciMoves.thrown(d, AwakenedRules.PISTOL_THROW).m_82520_(0.0, 0.3, 0.0);
                Vec3 in = met(body, hand, d);
                if (LucciMoves.strike(player, body, AwakenedRules.PISTOL_FINAL, push, Hit.Weight.HEAVY, d, true, null)) {
                    watch(player, body);
                    if (first) {
                        at = in;
                        first = false;
                    }
                }
            }
            fx(player, THRUST, at, d, 0, 0);
            ItoMoves.sound(player, at, LucciSounds.BURST, 1.2F, 1.12F);
            ConquerorAura.exploded(player, (ServerLevel) player.m_9236_(), at, 1.8); // the Conqueror's lightning out of the burst
            ShipStrikes.line(player, from, from.m_82549_(d.m_82490_(AwakenedRules.PISTOL_REACH)), AwakenedRules.PISTOL_HALF,
                AwakenedRules.PISTOL_FINAL);
            t.pistolFrom = -1;
            t.caught.clear();
        });
    }

    // ------------------------------------------------------------------------------------------------------ C: Sonic Kick

    static void sonic(ServerPlayer player, long now) {
        if (!LucciMoves.open(player, LucciKit.SONIC)) {
            return;
        }
        ItoMoves.cool(player, LucciKit.SONIC, AwakenedRules.SONIC_COOL);
        state(player).sixStep = -1;
        LucciMoves.state(player).busyUntil = now + LucciMoves.length(player, LucciForm.RANKYAKU_KICK) - 2;
        LucciMoves.clip(player, LucciForm.RANKYAKU_KICK);
        LucciMoves.later(player, LucciForm.kickAt(true), () -> {
            Vec3 from = LucciMoves.at(player, LucciScene.foot(true, LucciForm.RANKYAKU_KICK, LucciForm.kickAt(true)));
            Vec3 d = LucciMoves.way(player, from, LucciMoves.aim(player, AwakenedRules.SONIC_RANGE + 6.0));
            fx(player, KICK, from, d, 0, 0);
            bolt(player, from, d);
        });
    }

    static void bolt(ServerPlayer player, Vec3 from, Vec3 d) {
        ServerLevel level = (ServerLevel) player.m_9236_();
        BlockHitResult wall = Hulls.clip(level, from, from.m_82549_(d.m_82490_(AwakenedRules.SONIC_RANGE)), player);
        double reach = wall.m_6662_() == HitResult.Type.BLOCK ? Math.max(0.5, wall.m_82450_().m_82554_(from)) : AwakenedRules.SONIC_RANGE;
        int flight = AwakenedRules.sonicFlight(reach);
        int seed = ++seeds;
        ItoMoves.fx(player, BOLT, seed, from, d, 0, 0, reach, flight);
        ItoMoves.sound(player, from, LucciSounds.BLADE, 1.4F, 0.8F);
        ItoMoves.lightning(player, from);
        // a clashable bolt (THE WILL OF BATTLE): it meets other projectiles and coated blows where they touch (server/ClashFlights) and,
        // much the stronger, goes on through a weaker one
        ClashFlights.Flight clash = ClashFlights.shot(player, false, com.hexhaki.piece.clash.Attack.Weight.HEAVY,
            com.hexhaki.piece.clash.ClashRules.Kind.KICK, com.hexhaki.piece.clash.Attack.Look.AIR, AwakenedRules.SONIC_RANGE,
            AwakenedRules.SONIC_HALF, 0.0, AwakenedRules.SONIC_DAMAGE, true, from, d.m_82490_(AwakenedRules.SONIC_SPEED), 0.0);
        boolean[] done = {false};
        for (int t = 1; t <= flight; t++) {
            int tick = t;
            LucciMoves.later(player, t, () -> {
                if (done[0]) {
                    return;
                }
                double a = Math.min(reach, AwakenedRules.SONIC_SPEED * (tick - 1));
                double b = Math.min(reach, AwakenedRules.SONIC_SPEED * tick);
                ClashFlights.Met met = ClashFlights.sweep(clash, from.m_82549_(d.m_82490_(a)), from.m_82549_(d.m_82490_(b)));
                if (met != null && met.stopped()) {
                    // met and spent in the clash: it bursts where they met, harming no one (the clash's residual is the clash's)
                    done[0] = true;
                    ClashFlights.close(clash);
                    ItoMoves.fx(player, BOLT_END, seed, met.at(), d, 0, 0, 0, 0);
                    fx(player, BLAST, met.at(), d, 0, AwakenedRules.SONIC_RADIUS * 0.6);
                    ItoMoves.sound(player, met.at(), LucciSounds.BURST, 1.4F, 1.15F);
                    ConquerorAura.exploded(player, level, met.at(), AwakenedRules.SONIC_RADIUS * 0.6);
                    return;
                }
                LivingEntity body = LucciMoves.first(player, from.m_82549_(d.m_82490_(a)), d, b - a, AwakenedRules.SONIC_HALF);
                if (body != null) {
                    done[0] = true;
                    ClashFlights.close(clash);
                    burst(player, seed, StyleCombat.middle(body), d, body);
                } else if (tick == flight) {
                    done[0] = true;
                    ClashFlights.close(clash);
                    burst(player, seed, from.m_82549_(d.m_82490_(reach)), d, null);
                }
            });
        }
    }

    /** The bolt bursts at {@code at}: the one it struck thrown on, everyone else within the burst thrown out of it. */
    static void burst(ServerPlayer player, int seed, Vec3 at, Vec3 d, LivingEntity struck) {
        ItoMoves.fx(player, BOLT_END, seed, at, d, 0, 0, 0, 0);
        fx(player, BLAST, at, d, 0, AwakenedRules.SONIC_RADIUS);
        ItoMoves.sound(player, at, LucciSounds.BURST, 2.0F, 1.0F);
        ServerLevel level = (ServerLevel) player.m_9236_();
        ConquerorAura.exploded(player, level, at, AwakenedRules.SONIC_RADIUS); // the Conqueror's lightning out of the burst
        ShipStrikes.sphere(player, at, AwakenedRules.SONIC_RADIUS, AwakenedRules.SONIC_BLAST);
        if (struck != null && LucciMoves.strike(player, struck, AwakenedRules.SONIC_DAMAGE,
            LucciMoves.thrown(d, AwakenedRules.SONIC_THROW).m_82520_(0.0, 0.35, 0.0), Hit.Weight.HEAVY, d, true, null)) {
            watch(player, struck);
        }
        for (LivingEntity body : ItoMoves.foes(player, at, AwakenedRules.SONIC_RADIUS + 1.0)) {
            if (body == struck || StyleCombat.middle(body).m_82554_(at) > AwakenedRules.SONIC_RADIUS + body.m_20205_() * 0.5) {
                continue;
            }
            Vec3 out = LucciMoves.way(player, at, StyleCombat.middle(body));
            LucciMoves.strike(player, body, AwakenedRules.SONIC_BLAST, LucciMoves.thrown(out, AwakenedRules.SONIC_THROW * 0.6).m_82520_(0.0, 0.25, 0.0),
                Hit.Weight.MEDIUM, out, false, null);
        }
    }

    // ------------------------------------------------------------------------------------------------------ V and B: the cutscenes

    /** The foe the user looks at within {@code range}, with no wall between (null: none in sight). */
    static LivingEntity sighted(ServerPlayer player, double range) {
        Vec3 eye = player.m_146892_();
        Vec3[] end = new Vec3[1];
        LivingEntity best = null;
        double bestD = Double.MAX_VALUE;
        for (LivingEntity body : StyleCombat.line(player, range, 0.7, other -> FruitUtil.foe(player, other), end)) {
            double d = StyleCombat.middle(body).m_82557_(eye);
            if (d < bestD) {
                bestD = d;
                best = body;
            }
        }
        if (best == null) {
            return null;
        }
        BlockHitResult wall = player.m_9236_().m_45547_(new ClipContext(eye, StyleCombat.middle(best), ClipContext.Block.COLLIDER,
            ClipContext.Fluid.NONE, player));
        return wall.m_6662_() == HitResult.Type.BLOCK ? null : best;
    }

    static void scene(ServerPlayer player, State s, long now, int kind) {
        boolean demise = kind == SCENE_DEMISE;
        if (!LucciMoves.open(player, demise ? LucciKit.DEMISE : LucciKit.DRIVE) || player.m_20159_()) {
            return;
        }
        LivingEntity target = sighted(player, demise ? AwakenedRules.DEMISE_RANGE : AwakenedRules.DRIVE_RANGE);
        if (target == null) {
            Say.hint(player, Say.Look.FRUIT, "No target in range");
            return;
        }
        int length = demise ? AwakenedRules.DEMISE_LENGTH : AwakenedRules.DRIVE_LENGTH;
        int held = demise ? AwakenedRules.DEMISE_HELD : AwakenedRules.DRIVE_SLAM;
        ItoMoves.cool(player, demise ? LucciKit.DEMISE : LucciKit.DRIVE, demise ? AwakenedRules.DEMISE_COOL : AwakenedRules.DRIVE_COOL);
        s.sixStep = -1;
        s.scene = kind;
        s.sceneFrom = now;
        s.sceneUntil = now + length;
        s.target = target;
        s.feet = player.m_20182_();
        s.targetFeet = target.m_20182_();
        Vec3 to = target.m_20182_().m_82546_(player.m_20182_());
        s.yaw = (float) Math.toDegrees(Math.atan2(-to.f_82479_, to.f_82481_));
        player.m_146922_(s.yaw);
        LucciMoves.state(player).busyUntil = now + length;
        Pins.pin(target, now + held);
        LucciMoves.stagger(player, target, held);
        if (target instanceof ServerPlayer caught) {
            // a player caught is locked on its own side too: no walking, no keys (client/BodyLock)
            com.hexhaki.piece.network.PieceNetwork.sendTo(caught, new com.hexhaki.piece.network.S2CLock(held));
        }
        LucciMoves.clip(player, demise ? LucciForm.DEMISE : LucciForm.INFINITY);
        LucciMoves.face(player, s.yaw, length);
        tellScene(player, s, now);
        ItoMoves.sound(player, LucciMoves.chest(player, 0.0), LucciSounds.GROWL, 1.1F, demise ? 0.8F : 0.9F);
        int dash = demise ? AwakenedRules.DEMISE_DASH : AwakenedRules.DRIVE_DASH;
        LucciMoves.later(player, dash, () -> dashIn(player));
        if (demise) {
            demiseBeats(player);
        } else {
            driveBeats(player);
        }
    }

    static void tellScene(ServerPlayer player, State s, long now) {
        ItoMoves.fx(player, SCENE, s.target == null ? -1 : s.target.m_19879_(), s.feet, Vec3.f_82478_, s.scene, s.yaw, 0,
            (int) Math.max(0, now - s.sceneFrom));
    }

    /** The dash in: the user put {@code STAND} blocks before the one caught, facing it, wherever there is room on the way. */
    static void dashIn(ServerPlayer player) {
        State s = state(player);
        if (s.scene == 0 || s.target == null) {
            return;
        }
        Vec3 from = player.m_20182_();
        Vec3 t = AlloMoves.ground(player, s.target.m_20182_()); // one caught in a leap is met where it comes down
        Vec3 flat = new Vec3(t.f_82479_ - from.f_82479_, 0.0, t.f_82481_ - from.f_82481_);
        double len = Math.sqrt(flat.m_82556_());
        Vec3 dir = len < 1.0E-4 ? StyleCombat.facing(player) : flat.m_82490_(1.0 / len);
        Vec3 stand = new Vec3(t.f_82479_ - dir.f_82479_ * AwakenedRules.STAND, t.f_82480_, t.f_82481_ - dir.f_82481_ * AwakenedRules.STAND);
        Vec3 to = from;
        for (int k = 0; k <= 8; k++) {
            Vec3 p = stand.m_82549_(from.m_82546_(stand).m_82490_(k / 8.0));
            if (player.m_9236_().m_45756_(player, player.m_20191_().m_82383_(p.m_82546_(from)))) {
                to = p;
                break;
            }
        }
        fx(player, DASH, from.m_82520_(0.0, 1.6, 0.0), to.m_82546_(from), 0, 0);
        ItoMoves.sound(player, from, LucciSounds.VANISH, 1.1F, 0.9F);
        player.m_6021_(to.f_82479_, to.f_82480_, to.f_82481_);
        s.feet = to;
        s.yaw = (float) Math.toDegrees(Math.atan2(-dir.f_82479_, dir.f_82481_));
        player.m_146922_(s.yaw);
        LucciMoves.face(player, s.yaw, (int) Math.max(1, s.sceneUntil - LucciMoves.now(player)));
        s.targetFeet = new Vec3(to.f_82479_ + dir.f_82479_ * AwakenedRules.STAND, t.f_82480_, to.f_82481_ + dir.f_82481_ * AwakenedRules.STAND);
        tellScene(player, s, LucciMoves.now(player));
    }

    /** The user's facing in the cutscene (flat, unit). */
    static Vec3 ahead(State s) {
        double a = Math.toRadians(s.yaw);
        return new Vec3(-Math.sin(a), 0.0, Math.cos(a));
    }

    /** A blow of the cutscene on the one caught (alive and still there), with its {@code effect} at it (-1: none). */
    static boolean blow(ServerPlayer player, float damage, Vec3 push, Hit.Weight weight, int effect, double size, boolean heavy) {
        State s = state(player);
        LivingEntity body = s.target;
        if (s.scene == 0 || body == null || !body.m_6084_() || body.m_9236_() != player.m_9236_()) {
            return false;
        }
        Vec3 d = ahead(s);
        Vec3 at = StyleCombat.middle(body);
        boolean landed = LucciMoves.strike(player, body, damage, push, weight, d, heavy, heavy ? null : effect == CLAW ? LucciSounds.CLAW : LucciSounds.HIT);
        if (landed && effect >= 0) {
            fx(player, effect, at, d, 0, size);
        }
        return landed;
    }

    static void driveBeats(ServerPlayer player) {
        for (int at : AwakenedRules.DRIVE_JABS) {
            LucciMoves.later(player, at, () -> blow(player, AwakenedRules.DRIVE_JAB, Vec3.f_82478_, null, CLAW, 1.0, false));
        }
        for (int at : AwakenedRules.DRIVE_SIDES) {
            LucciMoves.later(player, at, () -> {
                blow(player, AwakenedRules.DRIVE_SIDE, Vec3.f_82478_, null, CLAW, 1.6, false);
                State s = state(player);
                if (s.target != null) {
                    ItoMoves.sound(player, StyleCombat.middle(s.target), LucciSounds.VANISH, 0.6F, 1.25F);
                }
            });
        }
        LucciMoves.later(player, AwakenedRules.DRIVE_SLAM, () -> {
            State s = state(player);
            if (s.scene != SCENE_DRIVE) {
                return;
            }
            LivingEntity body = s.target;
            Vec3 d = ahead(s);
            // the slam lands whether its foe lived through the blows before it or not
            Vec3 at = body != null && body.m_6084_() ? StyleCombat.middle(body) : player.m_20182_().m_82549_(d.m_82490_(AwakenedRules.STAND)).m_82520_(0.0,
                1.0, 0.0);
            Pins.unpin(body);
            Vec3 push = LucciMoves.thrown(d, AwakenedRules.DRIVE_THROW).m_82520_(0.0, 0.45, 0.0);
            fx(player, STAR, at, d, 0, 0);
            ItoMoves.sound(player, at, LucciSounds.DOOM, 2.0F, 1.0F);
            com.hexhaki.fx.Impact.quake((ServerLevel) player.m_9236_(), at, 14.0, 0.6F, 12);
            if (blow(player, AwakenedRules.DRIVE_FINAL, push, Hit.Weight.HEAVY, -1, 0, true)) {
                watch(player, body);
            }
            wave(player, at, AwakenedRules.DRIVE_RADIUS, AwakenedRules.DRIVE_BLAST, 4.0);
            ShipStrikes.sphere(player, at, AwakenedRules.DRIVE_RADIUS, AwakenedRules.DRIVE_BLAST);
            s.target = null; // let go: thrown away
            ConquerorAura.exploded(player, (ServerLevel) player.m_9236_(), at, AwakenedRules.DRIVE_RADIUS);
        });
    }

    static void demiseBeats(ServerPlayer player) {
        LucciMoves.later(player, AwakenedRules.DEMISE_OPEN, () -> blow(player, AwakenedRules.DEMISE_OPEN_DAMAGE, Vec3.f_82478_, null, FLASH, 1.4,
            false));
        LucciMoves.later(player, AwakenedRules.DEMISE_LAUNCH, () -> {
            blow(player, AwakenedRules.DEMISE_LAUNCH_DAMAGE, Vec3.f_82478_, null, ORB, 0, true);
            ItoMoves.sound(player, LucciMoves.chest(player, 1.0), LucciSounds.HIT, 1.3F, 0.9F);
        });
        for (int at : AwakenedRules.DEMISE_STRIKES) {
            LucciMoves.later(player, at, () -> {
                blow(player, AwakenedRules.DEMISE_STRIKE, Vec3.f_82478_, null, STRIKE, 0, false);
                State s = state(player);
                if (s.target != null) {
                    ItoMoves.sound(player, StyleCombat.middle(s.target), LucciSounds.VANISH, 0.7F, 1.2F);
                }
            });
        }
        LucciMoves.later(player, AwakenedRules.DEMISE_CHARGE, () -> ItoMoves.sound(player, ground(player).m_82520_(0.0, 20.0, 0.0),
            LucciSounds.ROAR, 1.6F, 1.0F));
        LucciMoves.later(player, AwakenedRules.DEMISE_DIVE, () -> ItoMoves.sound(player, ground(player).m_82520_(0.0, 8.0, 0.0),
            LucciSounds.BURST, 2.0F, 0.85F));
        LucciMoves.later(player, AwakenedRules.DEMISE_IMPACT, () -> {
            Vec3 ground = ground(player);
            blow(player, AwakenedRules.DEMISE_IMPACT_DAMAGE, new Vec3(0.0, -0.4, 0.0), Hit.Weight.HEAVY, WALL, 0, true);
            fx(player, DEMISE, ground, ahead(state(player)), 0, AwakenedRules.DEMISE_RADIUS);
            ItoMoves.sound(player, ground, LucciSounds.DOOM, 2.4F, 0.9F);
            ServerLevel level = (ServerLevel) player.m_9236_();
            ConquerorAura.exploded(player, level, ground.m_82520_(0.0, 1.0, 0.0), AwakenedRules.DEMISE_RADIUS);
            ShipStrikes.sphere(player, ground, AwakenedRules.DEMISE_RADIUS, AwakenedRules.DEMISE_BLAST);
            wave(player, ground, AwakenedRules.DEMISE_RADIUS, AwakenedRules.DEMISE_BLAST, 4.0);
        });
        for (int at : AwakenedRules.DEMISE_SHOCKS) {
            LucciMoves.later(player, at, () -> {
                Vec3 ground = ground(player);
                blow(player, AwakenedRules.DEMISE_SHOCK, Vec3.f_82478_, null, FLASH, 1.2, false);
                ItoMoves.sound(player, ground, LucciSounds.BURST, 1.3F, 0.9F);
                wave(player, ground, AwakenedRules.DEMISE_SHOCK_RADIUS, AwakenedRules.DEMISE_SHOCK_BLAST, 1.5);
            });
        }
        LucciMoves.later(player, AwakenedRules.DEMISE_FLARE, () -> {
            Vec3 ground = ground(player);
            blow(player, AwakenedRules.DEMISE_FLARE_DAMAGE, Vec3.f_82478_, Hit.Weight.HEAVY, FLASH, 2.0, true);
            fx(player, FINALE, ground, ahead(state(player)), 0, AwakenedRules.DEMISE_RADIUS);
            ItoMoves.sound(player, ground, LucciSounds.DOOM, 2.6F, 0.8F);
            ServerLevel level = (ServerLevel) player.m_9236_();
            // the move ends in an explosion: the Conqueror's lightning is thrown out of it
            ConquerorAura.exploded(player, level, ground.m_82520_(0.0, 1.0, 0.0), AwakenedRules.DEMISE_RADIUS);
            ShipStrikes.sphere(player, ground, AwakenedRules.DEMISE_RADIUS, AwakenedRules.DEMISE_BLAST);
            wave(player, ground, AwakenedRules.DEMISE_RADIUS, AwakenedRules.DEMISE_BLAST, 4.0);
        });
        LucciMoves.later(player, AwakenedRules.DEMISE_THROW, () -> {
            State s = state(player);
            if (s.target != null) {
                ItoMoves.sound(player, StyleCombat.middle(s.target), LucciSounds.SWING, 1.0F, 0.75F);
            }
        });
        LucciMoves.later(player, AwakenedRules.DEMISE_HELD, () -> {
            State s = state(player);
            LivingEntity body = s.target;
            Pins.unpin(body);
            if (body != null && body.m_6084_() && !com.hexhaki.piece.boss.BossGuard.immovable(body)) {
                // let go as the scene throws it, still going back and out, and left lying there, ragdolled, for a moment: part of the
                // ultimate's own hold (its crowd control was counted when the scene took it)
                StyleCombat.push(body, LucciMoves.thrown(ahead(s), 1.0).m_82520_(0.0, 0.15, 0.0));
                HakiFalls.knockDown((ServerLevel) player.m_9236_(), body, AwakenedRules.DEMISE_DOWN, false, player, true);
            }
            s.target = null;
        });
        LucciMoves.later(player, AwakenedRules.DEMISE_LAND, () -> ItoMoves.sound(player, player.m_20182_(), LucciSounds.STOMP, 1.1F, 0.9F));
    }

    /** Where Heaven's Demise strikes the ground: under the one caught, where the scene drives it down. */
    static Vec3 ground(ServerPlayer player) {
        State s = state(player);
        Vec3 feet = s.feet == null ? player.m_20182_() : s.feet;
        double[] at = AwakenedRules.demiseHold(AwakenedRules.DEMISE_IMPACT);
        Vec3 d = ahead(s);
        return new Vec3(feet.f_82479_ + d.f_82479_ * at[0] - d.f_82481_ * at[2], feet.f_82480_, feet.f_82481_ + d.f_82481_ * at[0] + d.f_82479_ * at[2]);
    }

    /** A wave out of {@code at}: everyone else within {@code radius} struck and thrown out ({@code out} blocks). */
    static void wave(ServerPlayer player, Vec3 at, double radius, float damage, double out) {
        LivingEntity body = state(player).target;
        for (LivingEntity other : ItoMoves.foes(player, at, radius + 1.0)) {
            if (other == body || other.m_20182_().m_82554_(at) > radius + other.m_20205_() * 0.5) {
                continue;
            }
            Vec3 way = LucciMoves.way(player, at, StyleCombat.middle(other));
            LucciMoves.strike(player, other, damage, LucciMoves.thrown(way, out).m_82520_(0.0, 0.3, 0.0), Hit.Weight.HEAVY, way, true, null);
        }
    }

    /** Each tick of a cutscene: the user kept where it stands, the one caught where the clip puts it; its end. */
    static void sceneTick(ServerPlayer player, State s, long now) {
        if (now >= s.sceneUntil || !player.m_6084_()) {
            endScene(player, s);
            return;
        }
        long t = now - s.sceneFrom;
        if (player.m_20182_().m_82554_(s.feet) > 0.25) {
            player.m_6021_(s.feet.f_82479_, s.feet.f_82480_, s.feet.f_82481_);
        }
        Vec3 v = player.m_20184_();
        if (!player.m_20096_() || Math.abs(v.f_82479_) + Math.abs(v.f_82481_) > 1.0E-3 || v.f_82480_ > 0.0) {
            StyleCombat.push(player, Vec3.f_82478_); // no fall either: over a drop the scene plays out where it began
        }
        player.f_19789_ = 0.0F;
        LivingEntity body = s.target;
        if (body == null || !body.m_6084_() || body.m_9236_() != player.m_9236_()) {
            return;
        }
        if (s.scene == SCENE_DRIVE) {
            // held up on the fists, thrown up with the leap, driven down with the slam
            if (t < AwakenedRules.DRIVE_SLAM) {
                place(player, body, s.targetFeet.m_82520_(0.0, AwakenedRules.driveHold(t, body.m_20206_()), 0.0));
            }
            return;
        }
        if (t < AwakenedRules.DEMISE_DASH + 1) {
            place(player, body, s.targetFeet); // held where it stood
            return;
        }
        if (t > AwakenedRules.DEMISE_HELD) {
            return; // let go
        }
        double[] at = AwakenedRules.demiseHold(t);
        Vec3 d = ahead(s);
        // forward along the facing, up, and to the right of it ((-dz, dx) is the right of (dx, dz) in Minecraft's frame)
        place(player, body, new Vec3(s.feet.f_82479_ + d.f_82479_ * at[0] - d.f_82481_ * at[2], s.feet.f_82480_ + at[1],
            s.feet.f_82481_ + d.f_82481_ * at[0] + d.f_82479_ * at[2]));
    }

    static void endScene(ServerPlayer player, State s) {
        Pins.unpin(s.target);
        s.target = null;
        s.scene = 0;
        LucciMoves.face(player, 0.0F, 0);
        ItoMoves.fx(player, SCENE, -1, player.m_20182_(), Vec3.f_82478_, 0, 0, 0, 0);
    }

    /** A body thrown by a heavy blow: where it meets a wall within a second, a burst of shock there. */
    static void watch(ServerPlayer player, LivingEntity body) {
        boolean[] done = {false};
        for (int k = 2; k <= 22; k++) {
            LucciMoves.later(player, k, () -> {
                if (!done[0] && body.m_6084_() && body.f_19862_) {
                    done[0] = true;
                    Vec3 at = StyleCombat.middle(body);
                    fx(player, WALL, at, Vec3.f_82478_, 0, 0);
                    ItoMoves.sound(player, at, LucciSounds.STOMP, 0.9F, 1.15F);
                }
            });
        }
    }
}
