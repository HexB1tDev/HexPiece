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

import com.hexhaki.fx.Impact;
import com.hexhaki.piece.boss.BossGuard;
import com.hexhaki.piece.network.PieceNetwork;
import com.hexhaki.piece.network.S2CLock;
import com.hexhaki.piece.network.S2CMire;
import com.hexhaki.piece.yami.Hoard;
import com.hexhaki.piece.yami.Mire;
import com.hexhaki.piece.yami.YamiClock;
import com.hexhaki.piece.yami.YamiSounds;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.Vec3;

/**
 * Those who stand in one Black Hole (server/YamiHole), which is quicksand to them ({@link Mire}). They sink where they stand: their place
 * stays on the ground, and every client draws them as deep as they are told to be (S2CMire), so nobody is ever inside a block. A body is in
 * one hole at a time, however many lie over each other.
 */
public final class YamiMire {
    static final float SUNK_DAMAGE = 28.0F;
    /** Clients hear how deep everyone is this often (ticks), this far away. */
    private static final int TELLS = 4;
    private static final double SEEN = 96.0;
    /** Longer than anybody is under, without a tick of the hole that has them. */
    private static final int ORPHAN = Mire.UNDER + 10;

    private static final class Stuck {
        YamiMire in;
        double depth;
        double pace = Mire.FAST;
        double x;
        double z;
        int pulls;
        double breath = Mire.SAVED;
        boolean fought;
        /** Since when it is all the way under; until when nothing catches it again (-1: neither). */
        long under = -1;
        long free = -1;
        long seen;
        long heard;

        /** Whether a hole may take it anew: its rest is up, or the hole that had it is no more (its eater gone from the world). */
        boolean over(long now) {
            return this.free >= 0 ? now >= this.free : now - this.seen > ORPHAN;
        }
    }

    private static final Map<Integer, Stuck> STUCK = WorldMemory.of(new HashMap<>());

    private final ServerPlayer player;
    private final ServerLevel level;
    private final Vec3 at;
    private final Set<Integer> told = new HashSet<>();

    YamiMire(ServerPlayer player, Vec3 at) {
        this.player = player;
        this.level = (ServerLevel) player.m_9236_();
        this.at = at;
    }

    /** {@code player} pulled at it so many times since the last word (network/C2SPull). */
    public static void pull(ServerPlayer player, int times) {
        Stuck s = STUCK.get(player.m_19879_());
        if (s != null && s.free < 0 && s.under < 0) {
            s.pulls = Math.min(4, s.pulls + Math.max(0, times));
        }
    }

    /** One tick of it, {@code r} wide. */
    void tick(double r, long now) {
        for (LivingEntity body : PikaMoves.foes(this.player, this.at.m_82520_(0.0, 1.0, 0.0), r + 1.5)) {
            Vec3 off = this.at.m_82546_(body.m_20182_());
            double flat = Math.hypot(off.f_82479_, off.f_82481_);
            if (flat > r || Math.abs(off.f_82480_) > 3.2) {
                continue;
            }
            Stuck s = STUCK.get(body.m_19879_());
            if (s != null && s.over(now)) {
                s = null;
            }
            if (s == null) {
                if (!body.m_20096_() && !body.m_20069_()) {
                    continue; // over it, in the air
                }
                s = new Stuck();
                s.in = this;
                s.x = body.m_20185_();
                s.z = body.m_20189_();
                STUCK.put(body.m_19879_(), s);
            } else if (s.in != this || s.free >= 0 || s.under >= 0) {
                continue;
            }
            this.sinks(body, s, flat, off, now);
        }
        this.keep(now);
        if (now % TELLS == 0) {
            this.tell();
        }
    }

    private void sinks(LivingEntity body, Stuck s, double flat, Vec3 off, long now) {
        s.seen = now;
        s.pace = 0.7 * s.pace + 0.3 * Math.hypot(body.m_20185_() - s.x, body.m_20189_() - s.z);
        s.x = body.m_20185_();
        s.z = body.m_20189_();
        YamiSeal.seal(this.player, body, 24);
        YamiMoves.feed(this.player, Hoard.SINKING);
        boolean boss = BossGuard.immovable(body);
        if (!(body instanceof ServerPlayer)) {
            s.pulls = body.m_217043_().m_188500_() < Mire.strength(body.m_21233_(), boss) ? 1 : 0;
        }
        s.breath = Math.min(Mire.SAVED, s.breath + Mire.PULLS);
        int pulls = Math.min(s.pulls, (int) s.breath);
        s.breath -= pulls;
        s.pulls = 0;
        s.fought |= pulls > 0;
        if (pulls > 0 && now - s.heard >= 4) {
            s.heard = now;
            YamiMoves.sound(this.player, body.m_20182_(), YamiSounds.PULL, 0.9F, (float) (1.15 - 0.3 * s.depth));
        }
        double was = s.depth;
        s.depth = Mire.step(was, s.pace, pulls);
        if (s.depth <= 0.0 && was > 0.0 && s.fought) {
            this.out(body, s, off, now);
            return;
        }
        if (s.depth >= 1.0) {
            this.under(body, s, now);
            return;
        }
        int drags = Mire.drags(s.depth);
        if (drags >= 0 && now % 3 == 0) {
            body.m_7292_(new MobEffectInstance(MobEffects.f_19597_, 6, drags, false, false, false));
        }
        if (body instanceof Mob) {
            Vec3 motion = body.m_20184_();
            double k = flat < 0.5 ? 0.0 : 0.012 / flat;
            JikiMoves.push(body, new Vec3(motion.f_82479_ + off.f_82479_ * k, Math.min(0.0, motion.f_82480_), motion.f_82481_ + off.f_82481_ * k));
        }
        body.f_19789_ = 0.0F;
    }

    /** Free of it by their own strength: a leap out, and a while in which it cannot take them again. */
    private void out(LivingEntity body, Stuck s, Vec3 off, long now) {
        s.free = now + Mire.FREE;
        Vec3 away = new Vec3(-off.f_82479_, 0.0, -off.f_82481_);
        away = away.m_82556_() < 1.0E-4 ? new Vec3(1.0, 0.0, 0.0) : away.m_82541_();
        JikiMoves.push(body, away.m_82490_(0.42).m_82520_(0.0, 0.42, 0.0));
        body.m_21195_(MobEffects.f_19597_);
        YamiMoves.fx(this.player, YamiClock.BURST, YamiMoves.seed(), body.m_20182_().m_82520_(0.0, 0.3, 0.0), new Vec3(0.0, 1.0, 0.0), 1.0, 0);
        YamiMoves.sound(this.player, body.m_20182_(), YamiSounds.RISE, 1.0F, 1.1F);
    }

    /** All the way under: it has them. */
    private void under(LivingEntity body, Stuck s, long now) {
        s.under = now;
        YamiSeal.seal(this.player, body, YamiClock.SEAL);
        Clashes.stagger(body, now, Mire.UNDER);
        if (body instanceof ServerPlayer sunk) {
            PieceNetwork.sendTo(sunk, new S2CLock(Mire.UNDER));
        }
        YamiMoves.sound(this.player, body.m_20182_(), YamiSounds.GULP, 1.6F, 0.85F);
    }

    /** Those who are under, and those who have left. */
    private void keep(long now) {
        for (Map.Entry<Integer, Stuck> e : List.copyOf(STUCK.entrySet())) {
            Stuck s = e.getValue();
            if (s.in != this) {
                if (s.in.level == this.level && s.over(now)) {
                    STUCK.remove(e.getKey());
                }
                continue;
            }
            LivingEntity body = this.level.m_6815_(e.getKey()) instanceof LivingEntity living && living.m_6084_() ? living : null;
            if (body == null || s.free >= 0 && now >= s.free || s.free < 0 && s.under < 0 && s.seen != now) {
                STUCK.remove(e.getKey());
            } else if (s.under >= 0 && s.free < 0) {
                if (now - s.under >= Mire.UNDER) {
                    this.thrown(body, s, now);
                } else if (body instanceof Mob) {
                    Pins.pin(body, now + 2);
                    JikiMoves.push(body, new Vec3(0.0, Math.min(0.0, body.m_20184_().f_82480_), 0.0));
                }
            }
        }
    }

    /** It gives them back: crushed, limp, stunned. */
    private void thrown(LivingEntity body, Stuck s, long now) {
        s.free = now + Mire.STUN + Mire.FREE;
        s.depth = 0.0;
        Vec3 from = body.m_20182_().m_82520_(0.0, 0.4, 0.0);
        YamiMoves.feed(this.player, Hoard.BODY);
        YamiMoves.fx(this.player, YamiClock.BURST, YamiMoves.seed(), from, new Vec3(0.0, 1.0, 0.0), 2.2, 0);
        YamiMoves.sound(this.player, from, YamiSounds.BURST, 1.5F, 1.0F);
        ConquerorAura.exploded(this.player, this.level, from, 2.2);
        Impact.quake(this.level, from, 14.0, 0.5F, 8);
        YamiMoves.strike(this.player, body, SUNK_DAMAGE, null, true);
        if (body.m_6084_() && !BossGuard.immovable(body)) {
            HakiFalls.knockDown(this.level, body, Mire.STUN, false, this.player, false);
            Vec3 away = new Vec3(body.m_20185_() - this.at.f_82479_, 0.0, body.m_20189_() - this.at.f_82481_);
            away = away.m_82556_() < 1.0E-4 ? Vec3.f_82478_ : away.m_82541_().m_82490_(0.3);
            JikiMoves.push(body, away.m_82520_(0.0, 0.5, 0.0));
        }
    }

    private void tell() {
        List<int[]> now = new ArrayList<>();
        Set<Integer> gone = new HashSet<>(this.told);
        this.told.clear();
        for (Map.Entry<Integer, Stuck> e : STUCK.entrySet()) {
            Stuck s = e.getValue();
            if (s.in == this && s.free < 0) {
                now.add(new int[] {e.getKey(), s.under >= 0 ? S2CMire.UNDER : (int) Math.round(s.depth * S2CMire.FULL)});
                this.told.add(e.getKey());
                gone.remove(e.getKey());
            }
        }
        gone.forEach(id -> now.add(new int[] {id, 0}));
        if (now.isEmpty()) {
            return;
        }
        S2CMire message = new S2CMire(now.stream().mapToInt(a -> a[0]).toArray(), now.stream().mapToInt(a -> a[1]).toArray());
        for (ServerPlayer near : this.level.m_6907_()) {
            if (near.m_20182_().m_82554_(this.at) < SEEN) {
                PieceNetwork.sendTo(near, message);
            }
        }
    }

    /** The hole is shut: whoever it has under comes out now, everyone else is let go of unhurt. */
    void end(long now) {
        for (Map.Entry<Integer, Stuck> e : List.copyOf(STUCK.entrySet())) {
            Stuck s = e.getValue();
            if (s.in != this || s.free >= 0) {
                continue;
            }
            if (s.under >= 0 && this.level.m_6815_(e.getKey()) instanceof LivingEntity body && body.m_6084_()) {
                this.thrown(body, s, now);
            } else {
                STUCK.remove(e.getKey());
            }
        }
        this.tell();
    }
}
