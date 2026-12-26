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

import com.hexhaki.piece.dragon.UoRules;
import com.hexhaki.piece.dragon.UoSounds;
import com.hexhaki.piece.fleet.Hulls;
import com.hexhaki.piece.network.PieceNetwork;
import com.hexhaki.piece.network.S2CUoFx;
import com.hexhaki.piece.suna.SandFloor;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * One of Dragon Embers' fireballs: thrown up out of the mouth, hanging over the sky for a moment, then down onto its mark, which it
 * follows until its last {@link UoRules#EMBER_LOCK} ticks; it bursts on the first thing in its way (a roof over them), and one that
 * still hangs can be sent elsewhere ({@link #send}). Its flight is worked out alike here and on the clients (dragon/UoRules.ember).
 */
final class DragonEmbers implements UoMoves.Live {
    final ServerPlayer user;
    final ServerLevel level;
    final int id;
    final double[] from;
    final double[] top;
    final double[] land;
    final double[] first;
    final int delay;
    final int rise;
    final int fall;
    final long born;
    /** Whom it comes down on, or null: a place. */
    LivingEntity mark;

    DragonEmbers(ServerPlayer user, int id, Vec3 from, Vec3 top, Vec3 land, LivingEntity mark, int delay, int rise, int fall, long born) {
        this.user = user;
        this.level = (ServerLevel) user.m_9236_();
        this.id = id;
        this.from = three(from);
        this.top = three(top);
        this.land = three(land);
        this.first = three(land);
        this.mark = mark;
        this.delay = delay;
        this.rise = rise;
        this.fall = fall;
        this.born = born;
    }

    private static double[] three(Vec3 v) {
        return new double[] {v.f_82479_, v.f_82480_, v.f_82481_};
    }

    @Override
    public ServerLevel level() {
        return this.level;
    }

    @Override
    public ServerPlayer user() {
        return this.user;
    }

    /** The embers thrown up out of {@code player}'s mouth: two to each foe near, the rest scattered round. */
    static void rain(ServerPlayer player, long now) {
        ServerLevel level = (ServerLevel) player.m_9236_();
        List<LivingEntity> near = ItoMoves.foes(player, player.m_20182_(), UoMoves.EMBER_RANGE);
        ThreadLocalRandom random = ThreadLocalRandom.current();
        Vec3 mouth = player.m_146892_().m_82520_(0.0, 0.1, 0.0);
        int count = UoRules.embers(near.size());
        for (int i = 0; i < count; i++) {
            LivingEntity mark = i < near.size() * 2 ? near.get(i % near.size()) : null;
            double a = random.nextDouble() * Math.PI * 2.0;
            Vec3 land;
            if (mark != null) {
                land = mark.m_20182_();
            } else {
                double r = 3.0 + random.nextDouble() * (UoMoves.EMBER_RANGE - 4.0);
                land = floor(level, player.m_20182_().m_82520_(Math.cos(a) * r, 0.0, Math.sin(a) * r));
            }
            double b = random.nextDouble() * Math.PI * 2.0;
            double out = random.nextDouble(1.0, 4.5);
            Vec3 top = mouth.m_82520_(Math.cos(b) * out, random.nextDouble(9.0, 13.0), Math.sin(b) * out);
            BlockHitResult roof = Hulls.clip(level, mouth, top, player);
            if (roof.m_6662_() == HitResult.Type.BLOCK) {
                top = roof.m_82450_().m_82549_(mouth.m_82546_(top).m_82541_().m_82490_(0.7)); // it hangs under a roof
            }
            int delay = i / 2;
            int rise = UoRules.EMBER_RISE + random.nextInt(5);
            int fall = UoRules.EMBER_FALL + random.nextInt(4);
            DragonEmbers ember = new DragonEmbers(player, UoMoves.number(), mouth, top, land, mark, delay, rise, fall, now);
            UoMoves.live(ember);
            PieceNetwork.around(player, new S2CUoFx(S2CUoFx.EMBER, ember.id, player.m_19879_(), mouth.f_82479_, mouth.f_82480_, mouth.f_82481_, (float) top.f_82479_,
                (float) top.f_82480_, (float) top.f_82481_, (float) land.f_82479_, (float) land.f_82480_, (float) land.f_82481_, mark == null ? -1.0F : mark.m_19879_(),
                UoRules.flight(delay, rise, fall)));
        }
    }

    /** The ground at {@code at}, a few steps up or down from it, or the place itself. */
    static Vec3 floor(ServerLevel level, Vec3 at) {
        double y = SandFloor.at(level, at.f_82479_, at.f_82480_ + 0.3, at.f_82481_, 6, 12);
        return Double.isNaN(y) ? at : new Vec3(at.f_82479_, y, at.f_82481_);
    }

    /** Whether {@code player} has embers that can still be sent elsewhere. */
    static boolean waiting(ServerPlayer player) {
        long now = player.m_9236_().m_46467_();
        for (DragonEmbers ember : UoMoves.up(player, DragonEmbers.class)) {
            if (!ember.falling(now)) {
                return true;
            }
        }
        return false;
    }

    /** Every ember of {@code player}'s still up sent onto the one place aimed at (the foe there, if any: they follow it). */
    static void send(ServerPlayer player) {
        long now = player.m_9236_().m_46467_();
        Vec3 at = UoMoves.aimed(player, UoRules.EMBER_AIM);
        LivingEntity mark = null;
        double best = 2.5;
        for (LivingEntity body : ItoMoves.foes(player, at, 2.5)) {
            double d = StyleCombat.middle(body).m_82554_(at);
            if (d < best) {
                best = d;
                mark = body;
            }
        }
        ServerLevel level = (ServerLevel) player.m_9236_();
        int k = 0;
        for (DragonEmbers ember : UoMoves.up(player, DragonEmbers.class)) {
            if (ember.falling(now)) {
                continue;
            }
            double a = k * 2.39996;
            double r = k == 0 ? 0.0 : UoRules.EMBER_SPREAD * Math.sqrt(k / 12.0);
            Vec3 land = (mark != null ? mark.m_20182_() : floor(level, at)).m_82520_(Math.cos(a) * r, 0.0, Math.sin(a) * r);
            ember.mark = k < 4 ? mark : null;
            for (int i = 0; i < 3; i++) {
                ember.land[i] = ember.first[i] = i == 0 ? land.f_82479_ : i == 1 ? land.f_82480_ : land.f_82481_;
            }
            PieceNetwork.around(player, new S2CUoFx(S2CUoFx.EMBER_AT, ember.id, player.m_19879_(), 0, 0, 0, 0, 0, 0, (float) land.f_82479_, (float) land.f_82480_,
                (float) land.f_82481_, ember.mark == null ? -1.0F : ember.mark.m_19879_(), 0));
            k++;
        }
        if (k > 0) {
            ItoMoves.sound(player, player.m_146892_(), UoSounds.FIREBALL, 1.8F, 1.15F);
        }
    }

    private double age(long now) {
        return now - this.born - this.delay;
    }

    boolean falling(long now) {
        return this.age(now) >= this.rise + UoRules.EMBER_HANG;
    }

    @Override
    public boolean tick(long now) {
        if (!this.user.m_6084_() || this.user.m_9236_() != this.level) {
            this.burst(null);
            return true;
        }
        double age = this.age(now);
        int over = UoRules.landing(this.rise, this.fall);
        if (this.mark != null && (!this.mark.m_6084_() || this.mark.m_9236_() != this.level)) {
            this.mark = null;
        }
        if (this.mark != null && age <= over - UoRules.EMBER_LOCK) {
            UoRules.follow(this.land, this.first, this.mark.m_20185_(), this.mark.m_20186_(), this.mark.m_20189_());
        }
        if (!this.falling(now)) {
            return false;
        }
        double[] a = UoRules.ember(this.from, this.top, this.land, this.rise, this.fall, age - 1.0, new double[3]);
        double[] b = UoRules.ember(this.from, this.top, this.land, this.rise, this.fall, age, new double[3]);
        Vec3 was = new Vec3(a[0], a[1], a[2]);
        Vec3 is = new Vec3(b[0], b[1], b[2]);
        BlockHitResult wall = Hulls.clip(this.level, was, is, this.user);
        if (wall.m_6662_() == HitResult.Type.BLOCK) {
            this.burst(wall.m_82450_());
            return true;
        }
        WindForce.light(this.user, was, is, 0.6);
        if (age >= over) {
            this.burst(is);
            return true;
        }
        return false;
    }

    /** It bursts {@code at} (null: it only goes out). */
    private void burst(Vec3 at) {
        double r = UoRules.EMBER_RADIUS;
        PieceNetwork.around(this.user, new S2CUoFx(S2CUoFx.BURST, this.id, this.user.m_19879_(), at == null ? 0 : at.f_82479_, at == null ? 0 : at.f_82480_,
            at == null ? 0 : at.f_82481_, 0, -1, 0, 0, 0, S2CUoFx.EMBER, at == null ? 0.0F : (float) r, 0));
        if (at == null) {
            return;
        }
        UoMoves.explode(this.user, this.level, at.m_82520_(0.0, 0.5, 0.0), new Vec3(0, -1, 0), r, UoRules.EMBER_DAMAGE, 5, 1.0);
        com.hexhaki.fx.Impact.quake(this.level, at, 12.0, 0.3F, 8);
        ItoMoves.sound(this.user, at, UoSounds.EMBER_HIT, 1.8F, 0.92F + 0.16F * (this.id % 3) / 2.0F);
    }
}
