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
package com.hexhaki.piece.client.buster;

import com.hexhaki.piece.buster.BusterArt;
import com.hexhaki.piece.client.ClientMemory;
import com.hexhaki.piece.client.fx.Glow;
import com.hexhaki.piece.client.fx.PieceFx;
import com.hexhaki.piece.dragon.FireMesh;
import com.hexhaki.piece.fleet.FleetShot;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix4f;

/** A Buster Call's shells in the world (buster/BusterArt): those coming down, as client/fleet/ShotRenderer meets them, and those that have burst. */
@Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT)
public final class BusterFx {
    /** As many bursts as are drawn at once; and from how far. */
    private static final int MOST = 36;
    private static final double SEEN = 190.0;

    private record Burst(double x, double y, double z, long at, int seed) {
    }

    private static final List<Burst> BURSTS = new ArrayList<>();
    /** The shells met this frame: where from the eye, how fast, and whose. */
    private static final List<double[]> FLYING = new ArrayList<>();
    private static ClientLevel of;

    static {
        ClientMemory.holds(() -> {
            BURSTS.clear();
            of = null;
        });
    }

    private BusterFx() {
    }

    /** One burst at (x, y, z) just now. */
    public static void burst(double x, double y, double z, int seed) {
        ClientLevel level = Minecraft.m_91087_().f_91073_;
        if (level == null) {
            return;
        }
        if (of != level) {
            BURSTS.clear();
            of = level;
        }
        if (BURSTS.size() >= MOST) {
            BURSTS.remove(0);
        }
        BURSTS.add(new Burst(x, y, z, level.m_46467_(), seed));
    }

    /** {@code shot} is being drawn: its fire is drawn with the frame's other effects. */
    public static void flying(FleetShot shot, float partial) {
        Vec3 cam = Minecraft.m_91087_().f_91063_.m_109153_().m_90583_();
        Vec3 v = shot.m_20184_();
        if (FLYING.size() < MOST) {
            FLYING.add(new double[] {shot.f_19854_ + (shot.m_20185_() - shot.f_19854_) * partial - cam.f_82479_, shot.f_19855_ + (shot.m_20186_() - shot.f_19855_) * partial - cam.f_82480_,
                shot.f_19856_ + (shot.m_20189_() - shot.f_19856_) * partial - cam.f_82481_, v.f_82479_, v.f_82480_, v.f_82481_, shot.m_19879_()});
        }
    }

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END || BURSTS.isEmpty()) {
            return;
        }
        ClientLevel level = Minecraft.m_91087_().f_91073_;
        if (level == null || level != of) {
            BURSTS.clear();
            return;
        }
        long now = level.m_46467_();
        BURSTS.removeIf(b -> now - b.at >= BusterArt.LASTS || now < b.at);
    }

    @SubscribeEvent
    public static void stage(RenderLevelStageEvent event) {
        ClientLevel level = Minecraft.m_91087_().f_91073_;
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES || BURSTS.isEmpty() && FLYING.isEmpty()) {
            return;
        }
        try {
            if (level != null) {
                draw(level, event.getPoseStack(), event.getCamera().m_90583_(), event.getPartialTick());
            }
        } catch (RuntimeException failure) {
            com.hexhaki.piece.Guard.failed(failure, "BusterFx.stage");
        } finally {
            FLYING.clear();
        }
    }

    private static void draw(ClientLevel level, PoseStack pose, Vec3 cam, float partial) {
        RenderType type = RenderType.m_269166_();
        MultiBufferSource.BufferSource buffers = Minecraft.m_91087_().m_91269_().m_110104_();
        SINK.matrix = pose.m_85850_().m_252922_();
        SINK.buffer = buffers.m_6299_(type);
        FireMesh.quality = BusterArt.detail(PieceFx.density(), BURSTS.size());
        long now = level.m_46467_();
        double time = now % 24000L + partial;
        try {
            for (Burst b : BURSTS) {
                double x = b.x - cam.f_82479_;
                double y = b.y - cam.f_82480_;
                double z = b.z - cam.f_82481_;
                if (level == of && x * x + y * y + z * z < SEEN * SEEN) {
                    BusterArt.burst(SINK, x, y, z, now - b.at + partial, time, b.seed);
                }
            }
            for (double[] f : FLYING) {
                BusterArt.falling(SINK, f[0], f[1], f[2], f[3], f[4], f[5], time, (int) f[6]);
            }
        } finally {
            FireMesh.palette(FireMesh.BAND);
            buffers.m_109912_(type);
            SINK.buffer = null;
        }
    }

    /** The meshes' faces, kept for the one sorted pass of effects. */
    private static final class Writer implements FireMesh.Sink {
        VertexConsumer buffer;
        Matrix4f matrix;

        @Override
        public void quad(double[] xyz, int[] argb) {
            if (Glow.take(this.matrix, xyz, argb)) {
                return;
            }
            for (int k = 0; k < 4; k++) {
                int c = argb[k];
                this.buffer.m_252986_(this.matrix, (float) xyz[k * 3], (float) xyz[k * 3 + 1], (float) xyz[k * 3 + 2])
                    .m_85950_(((c >>> 16) & 255) / 255.0F, ((c >>> 8) & 255) / 255.0F, (c & 255) / 255.0F, ((c >>> 24) & 255) / 255.0F).m_5752_();
            }
        }
    }

    private static final Writer SINK = new Writer();
}
