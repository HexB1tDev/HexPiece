package com.hexhaki.piece.client.lesser;

import com.hexhaki.piece.client.fx.PieceFx;
import com.hexhaki.piece.dragon.FireMesh;
import com.hexhaki.piece.lesser.LesserArt;
import com.hexhaki.piece.network.S2CUoFx;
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
 * where they come together) and its Sphere Strike (three spheres out and back), and the Shari Shari no Mi's wheels (on the legs, or
 * spinning on the punching arm). Drawn once a frame after the particles (lesser/LesserArt through the game's debugQuads, as the Noro
 * fruit's are).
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

    record Wheels(long born, long until, boolean arm) {
    }

    private static final Map<Integer, Split> SPLITS = new HashMap<>();
    private static final Map<Integer, Scatter> SCATTERS = new HashMap<>();
    private static final List<Spheres> SPHERES = new ArrayList<>();
    private static final Map<Integer, Wheels> WHEELS = new HashMap<>();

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
            case ShariKit.WHEELS -> WHEELS.put(m.user(), new Wheels(clock, clock + m.ticks(), m.bx() > 0.5F));
            default -> {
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
        WHEELS.values().removeIf(w -> clock > w.until);
        if (Minecraft.m_91087_().f_91073_ == null) {
            SPLITS.clear();
            SCATTERS.clear();
            SPHERES.clear();
            WHEELS.clear();
        }
    }

    static final class Writer implements FireMesh.Sink {
        VertexConsumer buffer;
        Matrix4f matrix;

        @Override
        public void quad(double[] xyz, int[] argb) {
            for (int k = 0; k < 4; k++) {
                int c = argb[k];
                this.buffer.m_252986_(this.matrix, (float) xyz[k * 3], (float) xyz[k * 3 + 1], (float) xyz[k * 3 + 2])
                    .m_85950_(((c >>> 16) & 255) / 255.0F, ((c >>> 8) & 255) / 255.0F, (c & 255) / 255.0F, ((c >>> 24) & 255) / 255.0F).m_5752_();
            }
        }
    }

    static final Writer SINK = new Writer();
    static final double FAR = 96.0;

    @SubscribeEvent
    public static void stage(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES || SPLITS.isEmpty() && SCATTERS.isEmpty() && SPHERES.isEmpty()
            && WHEELS.isEmpty()) {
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
        } catch (RuntimeException failure) {
            com.hexhaki.piece.HexPiece.LOGGER.error("HexPiece: a lesser fruit's move could not be drawn", failure);
            SPLITS.clear();
            SCATTERS.clear();
            SPHERES.clear();
            WHEELS.clear();
        }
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
        for (Map.Entry<Integer, Wheels> e : WHEELS.entrySet()) {
            Entity body = level.m_6815_(e.getKey());
            Wheels w = e.getValue();
            if (body == null || now > w.until) {
                continue;
            }
            double[] p = at(body, partial, cam);
            double a = Math.toRadians(body.m_146908_());
            double fx = -Math.sin(a);
            double fz = Math.cos(a);
            double rx = -Math.cos(a);
            double rz = -Math.sin(a);
            double spin = -(now - w.born) * 0.9;
            if (w.arm) {
                // a whirling wheel at the punching (right) fist
                LesserArt.wheel(SINK, p[0] + rx * 0.35 + fx * 0.6, p[1] + 1.25, p[2] + rz * 0.35 + fz * 0.6, rx, rz, 0.28, spin * 2.0);
            } else {
                // a wheel at each foot, rolling the way the body faces
                for (int side = -1; side <= 1; side += 2) {
                    LesserArt.wheel(SINK, p[0] + rx * 0.16 * side, p[1] + 0.26, p[2] + rz * 0.16 * side, rx, rz, 0.26, spin);
                }
            }
        }
    }
}
