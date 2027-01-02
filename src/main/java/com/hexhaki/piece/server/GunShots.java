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

import com.hexhaki.piece.Loaded;
import com.hexhaki.piece.PieceSounds;
import com.hexhaki.piece.fleet.Hulls;
import com.hexhaki.piece.gun.Gun;
import com.hexhaki.piece.gun.GunRules;
import com.hexhaki.piece.gun.GunSounds;
import com.hexhaki.piece.gun.Shot;
import com.hexhaki.piece.network.PieceNetwork;
import com.hexhaki.piece.network.S2CGunShot;
import com.hexhaki.piece.style.Hit;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.server.ServerStoppingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * 3.8.8: the guns' balls, flown on the server (no entity: every client flies the same ball from {@link S2CGunShot}, client/gun/
 * GunBullets). The owner: "all weapons only shoot 1 bullet at a time ... when haki is on, bullets come out black (pure black), those
 * bullets are much much faster and go through blocks (10 blocks max)".
 * <ul>
 *   <li>A ball flies {@link GunRules#speed} blocks a tick from the muzzle along the aim, falling as {@link GunRules#drop} says, for
 *       {@link GunRules#RANGE} blocks at most. Each tick the line it flew is tested: the first body it passes (grown by the ball's size,
 *       never its shooter's) is hit and the ball stops in it; a plain ball stops at the first block in its way.</li>
 *   <li>With Armament Haki the ball flies straight and far faster, pure black, and goes through solid blocks, {@link GunRules#PIERCE} of
 *       them at most (each block once, however many ticks it spends in it), tearing each out of its way ({@link #punch}); the next one
 *       stops it, as does a block nothing breaks. It still stops in the first body.</li>
 *   <li>A ball never leaves loaded chunks, and every one is gone when the server stops.</li>
 *   <li>4.9.4: each gun's own ball (GunRules.Spec): the Marine Longarm's flies faster and flatter and goes through two blocks even
 *       without Haki (torn as a Haki ball tears them), twenty with it, much faster.</li>
 *   <li>a ball reaching a player whose Visual Haki is on is dodged at their chance (server/ObservationServer.dodgesBall: the part of the
 *       body it would strike moves out of its line); a dodged ball flies on past them, as if they were never there.</li>
 * </ul>
 */
@Mod.EventBusSubscriber(modid = "hexhaki")
public final class GunShots {
    private static final List<Ball> ACTIVE = WorldMemory.of(new ArrayList<>());
    private static int nextId = 1;
    /** How finely a Haki ball's line is walked for the blocks it goes through (blocks). */
    static final double WALK = 0.2;

    /** Whom a petal shot still cuts: who fired it, how many cuts are left, when the next falls (server ticks). One at a time to a body. */
    private static final java.util.Map<LivingEntity, Cuts> CUT = WorldMemory.of(new java.util.HashMap<>());

    static final class Cuts {
        LivingEntity by;
        int left;
        int in;
    }

    static final class Ball {
        int id;
        ServerLevel level;
        /** Its shooter: a player, or (5.6.7) a Marine with a gun. */
        LivingEntity owner;
        Gun gun;
        Vec3 start;
        Vec3 velocity;
        boolean haki;
        int age;
        int pierced;
        /** Already sent back once, by a Jiki fruit user's magnetism or a Nika fruit eater's rubber: it is never turned a second time. */
        boolean jikiReturned;
        /** At straw (server/AimServer): it hurts nobody and breaks nothing, and stops in the straw after so many ticks (never, if it missed). */
        boolean practice;
        double ends = Double.MAX_VALUE;
        final Set<Long> through = new HashSet<>();
        /** The bodies that dodged it (Observation): it flies on past them. */
        final Set<Integer> missed = new HashSet<>();
    }

    private GunShots() {
    }

    /**
     * The Jiki Jiki no Mi's magnetism. A native shot that reaches a Jiki fruit user turns back at its shooter's middle, at the
     * same speed, as the user's own shot from that point (a new id, so clients draw a fresh flight), once only. The live record is kept,
     * so the iterator in {@link #tick} stays valid. The Nika fruit's rubber body bounces a shot back the same way
     * (server/GomuMoves.rubber).
     */
    static boolean jikiTurn(Ball ball, ServerPlayer target, Vec3 point) {
        boolean rubber = GomuMoves.rubber(target);
        if (ball.jikiReturned || target == ball.owner || !ball.owner.m_6084_() || target.m_9236_() != ball.owner.m_9236_()
                || !rubber && !JikiMoves.ok(target)) {
            return false;
        }
        Vec3 delta = StyleCombat.middle(ball.owner).m_82546_(point);
        if (delta.m_82556_() < 1.0E-6) {
            return false;
        }
        Vec3 dir = delta.m_82541_();
        stop(ball, point, S2CGunShot.AIR);
        ball.jikiReturned = true;
        ball.id = nextId++;
        ball.owner = target;
        ball.age = 0;
        ball.start = point;
        ball.missed.clear();
        ball.velocity = dir.m_82490_(ball.velocity.m_82553_());
        PieceNetwork.around(target, new S2CGunShot(S2CGunShot.FLY, ball.id, target.m_19879_(), point.f_82479_, point.f_82480_,
            point.f_82481_, ball.velocity.f_82479_, ball.velocity.f_82480_, ball.velocity.f_82481_, ball.haki, ball.gun.ordinal()));
        if (rubber) {
            GomuMoves.bounced(target, point, dir);
        } else {
            JikiMoves.turned(target, point, dir);
        }
        return true;
    }

    public static void fire(LivingEntity owner, Gun gun, Vec3 from, Vec3 dir, boolean haki) {
        Ball ball = new Ball();
        ball.id = nextId++;
        ball.level = (ServerLevel) owner.m_9236_();
        ball.owner = owner;
        ball.gun = gun;
        ball.start = from;
        ball.velocity = dir.m_82490_(GunRules.speed(gun, haki));
        ball.haki = haki;
        ACTIVE.add(ball);
        PieceNetwork.around(owner, new S2CGunShot(S2CGunShot.FLY, ball.id, owner.m_19879_(), from.f_82479_, from.f_82480_, from.f_82481_,
            ball.velocity.f_82479_, ball.velocity.f_82480_, ball.velocity.f_82481_, haki, gun.ordinal()));
        // POINT ONE: with Ryou and the Conqueror's Haki, the shot throws the Conqueror's lightning out of the muzzle (visual only)
        if (owner instanceof ServerPlayer player) {
            ConquerorAura.mixed(player, from, 1.1, 4, 1.0);
        }
    }

    /** A ball at straw standing at {@code to}, its fall reckoned with: into it, or ({@code hits} false) past it. */
    static void practice(LivingEntity owner, Gun gun, Vec3 from, Vec3 to, boolean hits) {
        double ticks = Math.max(0.5, to.m_82554_(from) / GunRules.speed(gun, false));
        Ball ball = new Ball();
        ball.id = nextId++;
        ball.level = (ServerLevel) owner.m_9236_();
        ball.owner = owner;
        ball.gun = gun;
        ball.start = from;
        ball.velocity = to.m_82546_(from).m_82520_(0.0, GunRules.drop(gun, false, ticks), 0.0).m_82490_(1.0 / ticks);
        ball.practice = true;
        ball.ends = hits ? ticks : Double.MAX_VALUE;
        ACTIVE.add(ball);
        PieceNetwork.around(owner, new S2CGunShot(S2CGunShot.FLY, ball.id, owner.m_19879_(), from.f_82479_, from.f_82480_, from.f_82481_,
            ball.velocity.f_82479_, ball.velocity.f_82480_, ball.velocity.f_82481_, false, gun.ordinal()));
    }

    /** The balls of {@code player}'s foes that pass within {@code radius} of {@code at} now are gone (the darkness eats them); how many. */
    static int swallow(ServerPlayer player, Vec3 at, double radius) {
        int eaten = 0;
        for (Iterator<Ball> it = ACTIVE.iterator(); it.hasNext(); ) {
            Ball ball = it.next();
            if (ball.owner == player || ball.practice || ball.level != player.m_9236_() || !com.hexhaki.fruit.FruitUtil.foe(player, ball.owner)) {
                continue;
            }
            Vec3 from = at(ball, ball.age);
            Vec3 step = at(ball, ball.age + 1).m_82546_(from);
            double k = Math.max(0.0, Math.min(1.0, at.m_82546_(from).m_82526_(step) / Math.max(1.0E-9, step.m_82556_())));
            Vec3 near = from.m_82549_(step.m_82490_(k));
            if (near.m_82554_(at) <= radius) {
                stop(ball, near, S2CGunShot.AIR);
                it.remove();
                eaten++;
            }
        }
        return eaten;
    }

    static Vec3 at(Ball ball, double ticks) {
        return new Vec3(GunRules.at(ball.gun, ball.start.f_82479_, ball.velocity.f_82479_, ticks, ball.haki, false),
            GunRules.at(ball.gun, ball.start.f_82480_, ball.velocity.f_82480_, ticks, ball.haki, true),
            GunRules.at(ball.gun, ball.start.f_82481_, ball.velocity.f_82481_, ticks, ball.haki, false));
    }

    @SubscribeEvent
    public static void tick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        if (!CUT.isEmpty()) {
            try {
                CUT.entrySet().removeIf(e -> cut(e.getKey(), e.getValue()));
            } catch (RuntimeException failure) {
                com.hexhaki.piece.Guard.failed(failure, "GunShots.tick");
                CUT.clear();
            }
        }
        if (ACTIVE.isEmpty()) {
            return;
        }
        Iterator<Ball> it = ACTIVE.iterator();
        while (it.hasNext()) {
            Ball ball = it.next();
            try {
                if (step(ball)) {
                    it.remove();
                }
            } catch (RuntimeException failure) {
                com.hexhaki.piece.Guard.failed(failure, "GunShots.tick");
                it.remove(); // a ball never stops the server
            }
        }
    }

    /** The balls in the air that will reach {@code player} (Visual Haki sees them coming: {@link Foreseer}). */
    static void coming(ServerPlayer player, double range, int ahead, int lag, List<com.hexhaki.piece.network.S2CPerceive.Flight> out) {
        for (Ball ball : ACTIVE) {
            Vec3 at = at(ball, ball.age);
            if (ball.practice || ball.owner == player || ball.level != player.m_9236_() || at.m_82554_(player.m_20182_()) > range
                || ball.missed.contains(player.m_19879_())) {
                continue;
            }
            Vec3 v = at(ball, ball.age + 1).m_82546_(at);
            Vec3 then = at(ball, ball.age + 2).m_82546_(at(ball, ball.age + 1));
            Foreseer.flight(player, -1 - ball.id, at, v, v.f_82480_ - then.f_82480_, GunRules.BALL, ahead, lag, out);
        }
    }

    /** One tick of a ball's flight; true when it is done. */
    static boolean step(Ball ball) {
        if (ball.owner.m_213877_() || ball.age > GunRules.life(ball.gun, ball.haki)) {
            stop(ball, at(ball, ball.age), S2CGunShot.AIR);
            return true;
        }
        Vec3 a = at(ball, ball.age);
        Vec3 b = at(ball, ball.age + 1);
        ball.age++;
        if (ball.practice && ball.age >= ball.ends) {
            stop(ball, at(ball, ball.ends), S2CGunShot.BLOCK);
            return true;
        }
        // the blocks: a plain pistol ball stops at the first in its way, a Haki ball (and the Longarm's) after its gun's count of them
        Vec3 end = b;
        int struck = S2CGunShot.AIR;
        if (ball.practice || !GunRules.pierces(ball.gun, ball.haki)) {
            BlockHitResult block = Hulls.clip(ball.level, a, b, ball.owner);
            if (block.m_6662_() != HitResult.Type.MISS) {
                end = block.m_82450_();
                struck = S2CGunShot.BLOCK;
            }
        } else {
            double length = b.m_82546_(a).m_82553_();
            int samples = Math.max(1, (int) Math.ceil(length / WALK));
            for (int k = 1; k <= samples; k++) {
                Vec3 p = a.m_82549_(b.m_82546_(a).m_82490_(k / (double) samples));
                BlockPos pos = BlockPos.m_274561_(p.f_82479_, p.f_82480_, p.f_82481_);
                if (!Loaded.at(ball.level, pos)) {
                    end = p;
                    struck = S2CGunShot.AIR;
                    break;
                }
                long key = pos.m_121878_();
                if (ball.through.contains(key)) {
                    continue;
                }
                BlockState state = ball.level.m_8055_(pos);
                if (state.m_60795_() || state.m_60812_(ball.level, pos).m_83281_()) {
                    continue;
                }
                ball.through.add(key);
                if (!GunRules.through(ball.gun, ball.haki, ball.pierced) || state.m_60800_(ball.level, pos) < 0.0F) {
                    end = p;
                    struck = S2CGunShot.BLOCK; // the block past its count (the pistol's eleventh), or one nothing breaks (bedrock)
                    break;
                }
                ball.pierced++;
                punch(ball, pos, state);
            }
        }
        if (ball.practice) {
            if (struck != S2CGunShot.AIR) {
                stop(ball, end, struck);
                return true;
            }
            return false;
        }
        // 5.4.0: a ship's hull stops it as a block would (a Haki ball's piercing is the world's blocks, not a hull's planks), and takes it
        Vec3 hull = ShipStrikes.hull(ball.owner, a, end, GunRules.BALL);
        if (hull != null) {
            end = hull;
            struck = S2CGunShot.BLOCK;
        }
        // the first body on the line it flew (up to where the blocks stopped it); one that dodges it (Observation) lets it by
        AABB area = new AABB(Math.min(a.f_82479_, end.f_82479_), Math.min(a.f_82480_, end.f_82480_), Math.min(a.f_82481_, end.f_82481_),
            Math.max(a.f_82479_, end.f_82479_), Math.max(a.f_82480_, end.f_82480_), Math.max(a.f_82481_, end.f_82481_)).m_82400_(1.0);
        List<LivingEntity> bodies = ball.level.m_6443_(LivingEntity.class, area,
            e -> e != ball.owner && e.m_6084_() && !e.m_5833_() && !ball.missed.contains(e.m_19879_()) && !Kin.of(ball.owner, e) && !Kin.truce(ball.owner, e) && !Kin.ours(ball.owner, e));
        while (true) {
            LivingEntity hit = null;
            Vec3 hitAt = null;
            double best = Double.MAX_VALUE;
            for (LivingEntity other : bodies) {
                if (ball.missed.contains(other.m_19879_())) {
                    continue;
                }
                Optional<Vec3> on = other.m_20191_().m_82400_(GunRules.BALL).m_82371_(a, end);
                if (on.isPresent()) {
                    double d = on.get().m_82554_(a);
                    if (d < best) {
                        best = d;
                        hit = other;
                        hitAt = on.get();
                    }
                }
            }
            if (hit == null) {
                break;
            }
            if (hit instanceof ServerPlayer magnet && jikiTurn(ball, magnet, hitAt)) {
                return false; // sent back by the Jiki fruit's magnetism or the Nika fruit's rubber, it flies on from here
            }
            if (hit instanceof ServerPlayer target && ObservationServer.dodgesBall(target, a, b.m_82546_(a), ObservationServer.player(ball.owner))) {
                ball.missed.add(hit.m_19879_());
                continue;
            }
            strike(ball, hit, hitAt);
            stop(ball, hitAt, S2CGunShot.BODY);
            return true;
        }
        if (hull != null) {
            ShipStrikes.sphere(ball.owner, hull, GunRules.BALL + 0.5, GunRules.damage(ball.gun, ball.haki));
        }
        if (struck != S2CGunShot.AIR || end != b) {
            stop(ball, end, struck);
            return true;
        }
        return false;
    }

    /**
     * Each block a Haki ball goes through bursts (its own break, seen and
     * heard) and is torn out of its way as a crater's are (server/Scars: nothing dropped, protected and claimed blocks left, grown back
     * {@link Craters#REPAIR} later; the world's mobGriefing rule obeyed as Craters obeys it): the ball leaves a tunnel.
     */
    static void punch(Ball ball, BlockPos pos, BlockState state) {
        ball.level.m_46796_(2001, pos, net.minecraft.world.level.block.Block.m_49956_(state));
        if (ball.level.m_46469_().m_46207_(net.minecraft.world.level.GameRules.f_46132_)) {
            Scars scars = Scars.of(ball.level);
            if (scars.room()) {
                scars.tear(ball.owner, pos, java.util.List.of(), Craters.REPAIR);
            }
        }
    }

    static void strike(Ball ball, LivingEntity other, Vec3 at) {
        Footing.open(ball.owner, other);
        Vec3 dir = ball.velocity.m_82541_();
        boolean heavy = ball.gun.twoHanded();
        net.minecraft.world.damagesource.DamageSource source = ball.owner instanceof ServerPlayer player ? StyleCombat.plain(player)
            : ball.owner.m_269291_().m_269333_(ball.owner);
        Footing.Met met = Footing.meet(ball.owner, other, ball.haki || heavy ? Hit.Weight.MEDIUM : Hit.Weight.LIGHT, 0);
        if (other.m_6469_(source, GunRules.damage(ball.gun, ball.haki))) {
            met.land(ball.owner, dir.m_82490_((ball.haki ? 0.5 : 0.25) * (heavy ? 1.5 : 1.0)).m_82520_(0.0, 0.1, 0.0));
            if (other.m_6084_()) {
                Wounds.open(ball.owner, other);
                mark(ball.owner, other, ball.gun.shot(), dir);
            }
        }
    }

    /**
     * What a named gun's shot leaves on the body it has hurt ({@link Shot}): a boss burns, glows and is cut like anybody, but nothing slows or
     * throws it (boss/BossGuard).
     */
    static void mark(LivingEntity owner, LivingEntity other, Shot shot, Vec3 dir) {
        boolean firm = com.hexhaki.piece.boss.BossGuard.immovable(other);
        switch (shot) {
            case FIRE -> other.m_20254_(Shot.BURNS);
            case STARS -> other.m_7292_(new MobEffectInstance(MobEffects.f_19619_, Shot.GLOWS, 0, false, false, true));
            case DROPS -> {
                other.m_20095_();
                if (!firm) {
                    other.m_7292_(new MobEffectInstance(MobEffects.f_19597_, Shot.SLOWED, 1, false, false, true));
                }
            }
            case TIDE -> {
                other.m_20095_();
                if (!firm) {
                    thrown(other, new Vec3(dir.f_82479_ * Shot.SURGE, 0.32, dir.f_82481_ * Shot.SURGE));
                }
            }
            case CLOUD -> {
                if (!firm) {
                    thrown(other, new Vec3(dir.f_82479_ * 0.35, Shot.LIFT, dir.f_82481_ * 0.35));
                    other.m_7292_(new MobEffectInstance(MobEffects.f_19591_, Shot.DRIFTS, 0, false, false, true));
                }
            }
            case PETALS -> {
                Cuts cuts = CUT.computeIfAbsent(other, body -> new Cuts());
                cuts.by = owner;
                cuts.left = Shot.CUTS;
                cuts.in = Shot.CUT_EVERY;
            }
            default -> {
            }
        }
    }

    private static void thrown(LivingEntity body, Vec3 way) {
        body.m_20256_(way);
        body.f_19864_ = true;
    }

    /** A tick of the petals round {@code body}; true once they are done with it. */
    private static boolean cut(LivingEntity body, Cuts cuts) {
        if (!body.m_6084_() || body.m_213877_() || cuts.by.m_213877_() || cuts.by.m_9236_() != body.m_9236_()) {
            return true;
        }
        // (a cut waits until the body is no longer safe from its last blow, and leaves it no safer than it was: it neither opens the
        // way for another's hit nor stands in it)
        int safe = body.f_19802_;
        if (--cuts.in > 0 || safe > 10) {
            return false;
        }
        cuts.in = Shot.CUT_EVERY;
        if (body.m_21223_() <= Shot.CUT + 0.5F) {
            return true; // (the petals finish nobody)
        }
        body.m_6469_(cuts.by instanceof ServerPlayer player ? StyleCombat.plain(player) : body.m_269291_().m_269333_(cuts.by), Shot.CUT);
        body.f_19802_ = safe;
        return --cuts.left <= 0;
    }

    static void stop(Ball ball, Vec3 at, int struck) {
        PieceNetwork.around(ball.owner, new S2CGunShot(S2CGunShot.STOP, ball.id, ball.owner.m_19879_(), at.f_82479_, at.f_82480_, at.f_82481_,
            struck, 0.0, 0.0, ball.haki, ball.gun.ordinal()));
        if (struck != S2CGunShot.AIR) {
            PieceSounds.playAt(ball.owner, at.f_82479_, at.f_82480_, at.f_82481_, GunSounds.HIT, ball.haki ? 1.1F : 0.8F, ball.haki ? 0.8F : 1.2F);
            if (ball.haki) {
                // POINT ONE: a Haki ball's impact is its blast: the Conqueror's lightning out of it (with Ryou and the Conqueror's Haki)
                if (ball.owner instanceof ServerPlayer player) {
                    ConquerorAura.mixed(player, at, 1.6, 5, 1.5);
                }
            }
        }
    }

    @SubscribeEvent
    public static void stopping(ServerStoppingEvent event) {
        ACTIVE.clear();
    }
}
