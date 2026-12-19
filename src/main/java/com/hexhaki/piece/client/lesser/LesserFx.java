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
import com.hexhaki.piece.lesser.LesserArt;
import com.hexhaki.piece.lesser.LesserBursts;
import com.hexhaki.piece.network.S2CUoFx;
import com.hexhaki.piece.server.BaneKit;
import com.hexhaki.piece.server.BeriKit;
import com.hexhaki.piece.server.ShariKit;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.client.event.RenderPlayerEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix4f;

/**
 * 5.0.8: what the lesser fruits draw on every client (S2CUoFx kinds 480 to 499, handed here by client/dragon/UoFx): the Beri Beri no
 * Mi's body apart (the player not drawn, their spheres floating in their place), its scatter (the spheres flying from where they were to
 * where they come together) and its Sphere Strike (three spheres out and back). Drawn once a frame after the particles
 * (lesser/LesserArt through the game's debugQuads, as the Noro fruit's are). 5.8.6: the Shari Shari's wheels and the Bane Bane's springs
 * are client/lesser/LesserLimbs' (handed on from here). 5.9.3: every lesser fruit's bursts (lesser/LesserBursts: one kind, its style
 * in the message's id) kept here for their life and drawn with the rest; the user's own bursts in first person thin away toward
 * the eye (LesserBursts.EyeClip).
 */
@Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT)
public final class LesserFx {
    private static long clock;

    record Split(long born, long until) {
    }

    record Scatter(Vec3 from, Vec3 to, long born, int ticks) {
    }

    record Spheres(int user, Vec3 way, double reach, long born, int ticks) {
    }

    private static final Map<Integer, Split> SPLITS = new HashMap<>();
    private static final Map<Integer, Scatter> SCATTERS = new HashMap<>();
    private static final List<Spheres> SPHERES = new ArrayList<>();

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
            case BeriKit.SPLIT_FX -> SPLITS.put(m.user(), new Split(clock, clock + m.ticks()));
            case BeriKit.JOIN -> SPLITS.remove(m.user());
            case BeriKit.SCATTER_FX -> SCATTERS.put(m.user(), new Scatter(at, a, clock, Math.max(1, m.ticks())));
            case BeriKit.SPHERES -> SPHERES.add(new Spheres(m.user(), a, m.size(), clock, Math.max(2, m.ticks())));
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

    /** Whether the player {@code id} is apart now (not drawn: only their spheres). */
    static boolean apart(int id) {
        Split s = SPLITS.isEmpty() ? null : SPLITS.get(id);
        if (s != null && clock < s.until) {
            return true;
        }
        Scatter sc = SCATTERS.isEmpty() ? null : SCATTERS.get(id);
        return sc != null && clock < sc.born + sc.ticks + 1;
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void hide(RenderPlayerEvent.Pre event) {
        if ((!SPLITS.isEmpty() || !SCATTERS.isEmpty()) && apart(event.getEntity().m_19879_())) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        clock++;
        SPLITS.values().removeIf(s -> clock > s.until + 4);
        SCATTERS.values().removeIf(s -> clock > s.born + s.ticks + 4);
        SPHERES.removeIf(s -> clock > s.born + s.ticks + 1);
        BURSTS.removeIf(b -> clock > b.born + b.life + 1);
        ClientLevel level = Minecraft.m_91087_().f_91073_;
        if (level == null) {
            SPLITS.clear();
            SCATTERS.clear();
            SPHERES.clear();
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
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES || SPLITS.isEmpty() && SCATTERS.isEmpty() && SPHERES.isEmpty()
            && BURSTS.isEmpty()) {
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
            draw(level, cam, partial);
            bursts(minecraft, level, cam, partial);
        } catch (RuntimeException failure) {
            com.hexhaki.piece.HexPiece.LOGGER.error("HexPiece: a lesser fruit's move could not be drawn", failure);
            SPLITS.clear();
            SCATTERS.clear();
            SPHERES.clear();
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

    static void draw(ClientLevel level, Vec3 cam, float partial) {
        double now = clock + partial;
        for (Map.Entry<Integer, Split> e : SPLITS.entrySet()) {
            Entity body = level.m_6815_(e.getKey());
            Split s = e.getValue();
            if (body == null || now > s.until + 4) {
                continue;
            }
            double[] p = at(body, partial, cam);
            if (p[0] * p[0] + p[1] * p[1] + p[2] * p[2] > FAR * FAR) {
                continue;
            }
            // apart over 4 ticks, together again over the last 4
            double spread = Math.max(0.0, Math.min(1.0, Math.min((now - s.born) / 4.0, (s.until - now) / 4.0)));
            if (now >= s.until) {
                spread = 0.0;
            }
            LesserArt.body(SINK, p[0], p[1], p[2], body.m_146908_(), spread, now, now < s.until ? 1.0 : Math.max(0.0, 1.0 - (now - s.until) / 4.0));
        }
        for (Map.Entry<Integer, Scatter> e : SCATTERS.entrySet()) {
            Scatter s = e.getValue();
            Entity body = level.m_6815_(e.getKey());
            double t = Math.max(0.0, Math.min(1.0, (now - s.born) / s.ticks));
            // the spheres burst out from where they were, fly over in an arc and gather where they come together
            Vec3 mid = s.from.m_82549_(s.to.m_82546_(s.from).m_82490_(t)).m_82520_(0, Math.sin(t * Math.PI) * 0.8, 0);
            double yaw = body != null ? body.m_146908_() : 0.0;
            LesserArt.body(SINK, mid.f_82479_ - cam.f_82479_, mid.f_82480_ - cam.f_82480_, mid.f_82481_ - cam.f_82481_, yaw + 360.0 * t,
                Math.sin(t * Math.PI) * 1.3, now, 1.0);
        }
        for (Spheres s : SPHERES) {
            Entity user = level.m_6815_(s.user);
            if (user == null) {
                continue;
            }
            double age = now - s.born;
            double half = s.ticks / 2.0;
            double out = age <= half ? age / half : Math.max(0.0, 1.0 - (age - half) / half);
            double[] p = at(user, partial, cam);
            double eyeY = user.m_20192_() - 0.35;
            Vec3 way = s.way.m_82541_();
            Vec3 side = new Vec3(-way.f_82481_, 0, way.f_82479_);
            double sl = Math.max(1e-6, side.m_82553_());
            for (int i = -1; i <= 1; i++) {
                double d = s.reach * out;
                double sx = side.f_82479_ / sl * (0.3 * i + 0.08 * i * d);
                double sz = side.f_82481_ / sl * (0.3 * i + 0.08 * i * d);
                LesserArt.berry(SINK, p[0] + way.f_82479_ * d + sx, p[1] + eyeY + way.f_82480_ * d, p[2] + way.f_82481_ * d + sz, 0.22,
                    LesserArt.BERRY, 1.0);
            }
        }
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
