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
import com.hexhaki.piece.PieceSounds;
import com.hexhaki.piece.haki.CrashRules;
import com.hexhaki.piece.ironfist.IronSounds;
import com.hexhaki.piece.network.PieceNetwork;
import com.hexhaki.piece.network.S2CUoFx;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Bodies thrown into walls. Whoever a clash throws crashes into what stops them (haki/CrashRules): a cloud of dust rolls out of the wall
 * (client/haki/CrashFx), chips of it fly, everybody near feels the shake, and the body, flat against the wall for a moment, comes down
 * off it (haki/StunFall.slammed). The wall stands, and nobody is hurt by it.
 */
final class Crashes {
    /** How far past a body's side a wall is looked for (blocks). */
    private static final double TOUCH = 0.3;

    private Crashes() {
    }

    /** {@code body} as a throw moves it: stopped by blocks and by ships' hulls as walking is, at no edge held back. */
    record Thrown(Entity body) implements CrashRules.Body {
        @Override
        public void move(double x, double y, double z) {
            float walked = this.body.f_19788_;
            this.body.f_19788_ = walked - 2.0F; // it flies: no footsteps are heard of it
            this.body.m_6478_(MoverType.SHULKER_BOX, new Vec3(x, y, z));
            this.body.f_19788_ = walked;
        }

        @Override
        public void back(double x, double y, double z) {
            this.body.m_6034_(x, y, z);
        }

        @Override
        public double x() {
            return this.body.m_20185_();
        }

        @Override
        public double y() {
            return this.body.m_20186_();
        }

        @Override
        public double z() {
            return this.body.m_20189_();
        }
    }

    /** The way out of the wall {@code body}, going ({@code ux}, {@code uz}), stands against: square off its face, or back the way it came. */
    static double[] out(Entity body, double ux, double uz) {
        AABB box = body.m_20191_().m_82400_(-0.02);
        boolean x = Math.abs(ux) > 0.05 && !body.m_9236_().m_45756_(body, box.m_82386_(Math.signum(ux) * TOUCH, 0.0, 0.0));
        boolean z = Math.abs(uz) > 0.05 && !body.m_9236_().m_45756_(body, box.m_82386_(0.0, 0.0, Math.signum(uz) * TOUCH));
        if (x && (!z || Math.abs(ux) >= Math.abs(uz))) {
            return new double[] {-Math.signum(ux), 0.0};
        }
        return z ? new double[] {0.0, -Math.signum(uz)} : new double[] {-ux, -uz};
    }

    /** {@code body}, going ({@code ux}, {@code uz}) at {@code speed} (blocks a tick), has crashed into what is before it. */
    static void into(ServerLevel level, Entity body, double ux, double uz, double speed) {
        double[] out = out(body, ux, uz);
        double force = CrashRules.force(speed);
        double half = body.m_20205_() * 0.5;
        double tall = body.m_20206_() * 0.55;
        Vec3 at = new Vec3(body.m_20185_() - out[0] * half, body.m_20186_() + tall, body.m_20189_() - out[1] * half);
        met(level, body, out, at, tall, force <= 0.0 ? 0.0F : (float) CrashRules.cloud(force));
        if (force <= 0.0 || !(body instanceof LivingEntity living)) {
            return;
        }
        chips(level, body, at, out, 24 + (int) (36.0 * force), 0.12 + 0.14 * force);
        Impact.quake(level, at, CrashRules.shakeReach(force), CrashRules.shake(force), CrashRules.shakeTicks(force));
        PieceSounds.playAt(living, at.f_82479_, at.f_82480_, at.f_82481_, IronSounds.SLAM, (float) (0.8 + 0.8 * force), 0.85F);
        PieceSounds.playAt(living, at.f_82479_, at.f_82480_, at.f_82481_, IronSounds.SMASH, (float) (0.4 + 0.8 * force), 0.8F);
    }

    /** {@code body}, going ({@code ux}, {@code uz}), is stopped by a wall with nothing more to it: only how it lies is told. */
    static void against(ServerLevel level, Entity body, double ux, double uz) {
        met(level, body, out(body, ux, uz), body.m_20182_(), 0.0, 0.0F);
    }

    /** {@code body} came to a wall: it is seen against it from here on ({@code cloud}: the dust, 0 none), and by whoever comes near later. */
    static void met(ServerLevel level, Entity body, double[] out, Vec3 at, double tall, float cloud) {
        if (body instanceof LivingEntity living) {
            HakiFalls.turned(living, out[0], out[1]);
        }
        PieceNetwork.around(body, new S2CUoFx(CrashRules.FX, level.m_213780_().m_188503_(0x10000), body.m_19879_(), at.f_82479_, at.f_82480_, at.f_82481_,
            (float) out[0], 0.0F, (float) out[1], 0.0F, (float) tall, 0.0F, cloud, 0));
    }

    /** Chips of the wall before {@code body} (none of a ship's side) flying off it. */
    private static void chips(ServerLevel level, Entity body, Vec3 at, double[] out, int count, double pace) {
        for (double share : new double[] {0.55, 0.15, 0.95}) {
            double y = body.m_20186_() + body.m_20206_() * share;
            BlockState wall = level.m_8055_(BlockPos.m_274561_(at.f_82479_ - out[0] * TOUCH, y, at.f_82481_ - out[1] * TOUCH));
            if (!wall.m_60795_() && wall.m_60819_().m_76178_()) {
                level.m_8767_(new BlockParticleOption(ParticleTypes.f_123794_, wall), at.f_82479_ + out[0] * 0.25, y, at.f_82481_ + out[1] * 0.25, count,
                    0.45, 0.55, 0.45, pace);
                return;
            }
        }
    }
}
