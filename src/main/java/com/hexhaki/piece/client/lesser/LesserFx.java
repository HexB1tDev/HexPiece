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
package com.hexhaki.piece.client.lesser;

import com.hexhaki.piece.client.fx.PieceFx;
import com.hexhaki.piece.dragon.FireMesh;
import com.hexhaki.piece.lesser.LesserBursts;
import com.hexhaki.piece.network.S2CUoFx;
import com.hexhaki.piece.server.BaneKit;
import com.hexhaki.piece.server.BeriKit;
import com.hexhaki.piece.server.KukuKit;
import com.hexhaki.piece.server.ShariKit;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix4f;

/**
 * What the lesser fruits draw on every client (S2CUoFx kinds 480 to 499, handed here by client/dragon/UoFx): the Beri Beri no Mi's messages go
 * on to client/beri/BeriFx, the Kuku Kuku's to client/kuku/KukuFx, the Shari Shari's wheels and the Bane Bane's springs to client/lesser/LesserLimbs; every lesser fruit's bursts
 * (lesser/LesserBursts: one kind, its style in the message's id) are kept here for their life and drawn once a frame after the particles, the
 * user's own in first person thinned away toward the eye (LesserBursts.EyeClip).
 */
@Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT)
public final class LesserFx {
    private static long clock;

    record Burst(int style, int user, Vec3 at, Vec3 way, double size, int rgb, long born, int life, int seed) {
    }

    private static final List<Burst> BURSTS = new ArrayList<>();
    /** The most bursts kept at once (the oldest let go first). */
    static final int MOST = 160;
    /** How often (ticks) a wheel leaves dust behind it, and how fast it must be rolling to (blocks a tick). */
    static final int DUST_EVERY = 2;
    static final double DUST_SPEED = 0.12;

    private LesserFx() {
    }

    /** One of the lesser fruits' messages. */
    public static void accept(S2CUoFx m) {
        Vec3 at = new Vec3(m.x(), m.y(), m.z());
        Vec3 a = new Vec3(m.ax(), m.ay(), m.az());
        switch (m.kind()) {
            case BeriKit.SPLIT_FX, BeriKit.JOIN, BeriKit.SCATTER_FX, BeriKit.VOLLEY, BeriKit.LEG, BeriKit.KNOCK, BeriKit.BOUNCED ->
                com.hexhaki.piece.client.beri.BeriFx.accept(m);
            case KukuKit.COOK_FX, KukuKit.SWEEP_FX, KukuKit.DISH_FX, KukuKit.MEAL_FX, KukuKit.FEAST_FX, KukuKit.POP_FX -> com.hexhaki.piece.client.kuku.KukuFx.accept(m);
            case ShariKit.WHEELS, BaneKit.SPRINGS, BaneKit.SPRING_ARM -> LesserLimbs.accept(m);
            case LesserBursts.KIND -> burst(m.id(), m.user(), at, a, m.size(), (int) m.bx(), m.ticks());
            default -> {
            }
        }
    }

    /** A burst of {@code style} by {@code user} (a blast takes the bomb that burst out of the air). */
    static void burst(int style, int user, Vec3 at, Vec3 way, double size, int rgb, int ticks) {
        if (style == LesserBursts.BOMU_BLAST) {
            BURSTS.removeIf(b -> b.style == LesserBursts.BOMU_BOMB && b.user == user && bomb(b, clock).m_82557_(at) < 16.0);
        }
        if (BURSTS.size() >= MOST) {
            BURSTS.remove(0);
        }
        int life = ticks > 0 ? ticks : LesserBursts.life(style, size);
        BURSTS.add(new Burst(style, user, at, way, size, rgb, clock, life, (int) (clock * 31L + user * 17L + style * 7L)));
    }

    /** Where a Bomb Shot's bomb is at {@code time}. */
    static Vec3 bomb(Burst b, double time) {
        double[] p = LesserBursts.bombAt(b.at.f_82479_, b.at.f_82480_, b.at.f_82481_, b.way.f_82479_, b.way.f_82480_, b.way.f_82481_,
            time - b.born);
        return new Vec3(p[0], p[1], p[2]);
    }

    /** Dust behind every wheel rolling fast along the ground. */
    static void wheelDust(ClientLevel level) {
        List<Burst> dust = null;
        for (Burst b : BURSTS) {
            if (b.style != LesserBursts.SHARI_TRAIL || (clock + b.user) % DUST_EVERY != 0) {
                continue;
            }
            Entity e = level.m_6815_(b.user);
            if (e == null || !e.m_20096_()) {
                continue;
            }
            double dx = e.m_20185_() - e.f_19790_;
            double dz = e.m_20189_() - e.f_19792_;
            double speed = Math.sqrt(dx * dx + dz * dz);
            if (speed < DUST_SPEED) {
                continue;
            }
            if (dust == null) {
                dust = new ArrayList<>();
            }
            Vec3 way = new Vec3(dx / speed, 0.0, dz / speed);
            Vec3 side = new Vec3(-way.f_82481_, 0.0, way.f_82479_);
            for (int k = -1; k <= 1; k += 2) {
                Vec3 at = e.m_20182_().m_82546_(way.m_82490_(0.35)).m_82549_(side.m_82490_(0.22 * k));
                dust.add(new Burst(LesserBursts.SHARI_DUST, b.user, at, way, Math.min(1.4, 0.7 + speed), 0, clock,
                    LesserBursts.life(LesserBursts.SHARI_DUST, 1.0), (int) (clock * 13L + b.user + k)));
            }
        }
        if (dust != null) {
            for (Burst d : dust) {
                if (BURSTS.size() >= MOST) {
                    BURSTS.remove(0);
                }
                BURSTS.add(d);
            }
        }
    }

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        clock++;
        BURSTS.removeIf(b -> clock > b.born + b.life + 1);
        ClientLevel level = Minecraft.m_91087_().f_91073_;
        if (level == null) {
            BURSTS.clear();
        } else if (!BURSTS.isEmpty()) {
            wheelDust(level);
        }
    }

    static final class Writer implements FireMesh.Sink {
        VertexConsumer buffer;
        Matrix4f matrix;

        @Override
        public void quad(double[] xyz, int[] argb) {
            if (com.hexhaki.piece.client.fx.Glow.take(this.matrix, xyz, argb)) {
                return; // kept for the one sorted effect pass
            }
            for (int k = 0; k < 4; k++) {
                int c = argb[k];
                this.buffer.m_252986_(this.matrix, (float) xyz[k * 3], (float) xyz[k * 3 + 1], (float) xyz[k * 3 + 2])
                    .m_85950_(((c >>> 16) & 255) / 255.0F, ((c >>> 8) & 255) / 255.0F, (c & 255) / 255.0F, ((c >>> 24) & 255) / 255.0F).m_5752_();
            }
        }
    }

    static final Writer SINK = new Writer();
    static final double FAR = 96.0;

    /** The user's own bursts in first person, thinned away toward the eye (lesser/LesserBursts.EyeClip). */
    static final LesserBursts.EyeClip CLIP = new LesserBursts.EyeClip(SINK);

    @SubscribeEvent
    public static void stage(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES || BURSTS.isEmpty()) {
            return;
        }
        Minecraft minecraft = Minecraft.m_91087_();
        ClientLevel level = minecraft.f_91073_;
        if (level == null) {
            return;
        }
        PoseStack pose = event.getPoseStack();
        MultiBufferSource.BufferSource buffers = minecraft.m_91269_().m_110104_();
        RenderType type = RenderType.m_269166_();
        SINK.matrix = pose.m_85850_().m_252922_();
        FireMesh.quality = Math.max(0.35, PieceFx.density());
        Vec3 cam = event.getCamera().m_90583_();
        float partial = event.getPartialTick();
        try {
            SINK.buffer = buffers.m_6299_(type);
            bursts(minecraft, level, cam, partial);
        } catch (RuntimeException failure) {
            com.hexhaki.piece.Guard.failed(failure, "LesserFx.stage");
            BURSTS.clear();
        }
        FireMesh.palette(FireMesh.BAND);
        if (SINK.buffer != null) {
            buffers.m_109912_(type);
        }
        SINK.buffer = null;
    }

    /** {@code e}'s place now (between its last two ticks), less the camera. */
    static double[] at(Entity e, float partial, Vec3 cam) {
        return new double[] {e.f_19790_ + (e.m_20185_() - e.f_19790_) * partial - cam.f_82479_,
            e.f_19791_ + (e.m_20186_() - e.f_19791_) * partial - cam.f_82480_, e.f_19792_ + (e.m_20189_() - e.f_19792_) * partial - cam.f_82481_};
    }

    static void bursts(Minecraft minecraft, ClientLevel level, Vec3 cam, float partial) {
        double now = clock + partial;
        boolean firstPerson = minecraft.f_91066_ != null && minecraft.f_91066_.m_92176_().m_90612_();
        for (Burst b : BURSTS) {
            double age = now - b.born;
            if (age < 0.0 || age > b.life) {
                continue;
            }
            Entity user = level.m_6815_(b.user);
            double[] u = user != null ? at(user, partial, cam) : null;
            double x = b.at.f_82479_ - cam.f_82479_;
            double y = b.at.f_82480_ - cam.f_82480_;
            double z = b.at.f_82481_ - cam.f_82481_;
            if (u != null && LesserBursts.follows(b.style)) {
                x = u[0];
                y = u[1];
                z = u[2];
            }
            if (x * x + y * y + z * z > FAR * FAR) {
                continue;
            }
            boolean own = firstPerson && user != null && user == minecraft.f_91074_;
            FireMesh.Sink sink = own ? CLIP.of(b.style) : SINK;
            LesserBursts.draw(sink, b.style, x, y, z, b.way.f_82479_, b.way.f_82480_, b.way.f_82481_, b.size, b.rgb, age, b.life,
                u != null ? u[0] : x, u != null ? u[1] : y, u != null ? u[2] : z, b.seed);
        }
    }
}
