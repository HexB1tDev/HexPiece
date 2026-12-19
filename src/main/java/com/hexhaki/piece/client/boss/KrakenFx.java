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
package com.hexhaki.piece.client.boss;

import com.hexhaki.piece.boss.KrakenInk;
import com.hexhaki.piece.dragon.FireMesh;
import com.hexhaki.piece.npc.Kraken;
import com.hexhaki.piece.npc.KrakenBubble;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix4f;

/**
 * 5.6.7: the Kraken's bubbles (npc/KrakenBubble: a clear shell with a bright rim, a deeper sea-blue skin within, a sheen, wobbling as it
 * drifts) and its ink (6.6.0, boss/KrakenInk: its jet thrown up from its ink socket into a dark cloud high over its foe, the column
 * pouring slowly down out of it, its shadow on the sea), drawn as the fruits' effects are (dragon/FireMesh's shapes, unlit, blended),
 * within {@link #FAR} of the view.
 */
@Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT)
public final class KrakenFx {
    static final double FAR = 160.0;
    static final Writer SINK = new Writer();

    private KrakenFx() {
    }

    @SubscribeEvent
    public static void stage(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES || BossWatch.none()) {
            return; // 5.7.6: no search at all with no boss or bubble loaded
        }
        Minecraft minecraft = Minecraft.m_91087_();
        ClientLevel level = minecraft.f_91073_;
        if (level == null || minecraft.f_91074_ == null) {
            return;
        }
        Vec3 cam = event.getCamera().m_90583_();
        AABB near = new AABB(cam.f_82479_ - FAR, cam.f_82480_ - FAR, cam.f_82481_ - FAR, cam.f_82479_ + FAR, cam.f_82480_ + FAR, cam.f_82481_ + FAR);
        java.util.List<KrakenBubble> bubbles = level.m_6443_(KrakenBubble.class, near, e -> true);
        java.util.List<Kraken> krakens = level.m_6443_(Kraken.class, near, e -> true);
        if (bubbles.isEmpty() && krakens.isEmpty()) {
            return;
        }
        PoseStack pose = event.getPoseStack();
        MultiBufferSource.BufferSource buffers = minecraft.m_91269_().m_110104_();
        RenderType type = RenderType.m_269166_();
        SINK.buffer = buffers.m_6299_(type);
        SINK.matrix = pose.m_85850_().m_252922_();
        float partial = event.getPartialTick();
        try {
            for (Kraken k : krakens) {
                if (k.risen()) {
                    ink(level, k, partial, cam);
                }
            }
            for (KrakenBubble b : bubbles) {
                double x = b.f_19790_ + (b.m_20185_() - b.f_19790_) * partial;
                double y = b.f_19791_ + (b.m_20186_() - b.f_19791_) * partial;
                double z = b.f_19792_ + (b.m_20189_() - b.f_19792_) * partial;
                bubble(x - cam.f_82479_, y - cam.f_82480_, z - cam.f_82481_, b.age + partial, b.m_19879_());
            }
        } catch (RuntimeException failure) {
            com.hexhaki.piece.HexPiece.LOGGER.error("HexPiece: the Kraken's ink or bubbles could not be drawn", failure);
        }
        buffers.m_109912_(type);
        SINK.buffer = null;
    }

    static void bubble(double x, double y, double z, double age, int seed) {
        com.hexhaki.piece.boss.KrakenArt.bubble(SINK, x, y, z, age, seed);
    }

    /**
     * 6.6.0: its ink (boss/KrakenInk, npc/Kraken.inkSpot): the jet from its ink socket up into its cloud while its ink_beam clip
     * expels it (and its tail flying after for a moment), the cloud high over the spot, the column pouring down out of it, its
     * shadow on the sea darkening as the column comes down.
     */
    static void ink(ClientLevel level, Kraken k, float partial, Vec3 cam) {
        double[] spot = k.inkSpot();
        double age = k.inkAge(partial);
        if (spot == null || age < 0.0) {
            return;
        }
        double sea = level.m_5736_();
        double x = spot[0] - cam.f_82479_;
        double z = spot[1] - cam.f_82481_;
        double high = sea + KrakenInk.HIGH - cam.f_82480_;
        double seconds = age / 20.0;
        int seed = k.m_19879_();
        if ("ink_beam".equals(k.clip())) {
            double t = k.clipSeconds(partial);
            double tail = Math.max(0.0, (t - com.hexhaki.piece.boss.BossMotion.INK_TO) / 0.4);
            if (t >= com.hexhaki.piece.boss.BossMotion.INK_FROM && tail < 1.0) {
                Vec3 mouth = k.bonesWorldNow(partial, "ink_socket")[0];
                com.hexhaki.piece.boss.KrakenArt.jet(SINK, mouth.f_82479_ - cam.f_82479_, mouth.f_82480_ - cam.f_82480_,
                    mouth.f_82481_ - cam.f_82481_, x, high, z, tail, Math.min(1.0, age / KrakenInk.JET), seconds, seed);
            }
        }
        if (age < KrakenInk.down() + KrakenInk.POUR) {
            com.hexhaki.piece.boss.KrakenArt.mark(SINK, x, sea - 0.08 - cam.f_82480_, z, KrakenInk.near(age), seconds);
        }
        com.hexhaki.piece.boss.KrakenArt.cloud(SINK, x, high, z, KrakenInk.cloud(age), seconds, seed);
        if (KrakenInk.pours(age)) {
            com.hexhaki.piece.boss.KrakenArt.column(SINK, x, sea + KrakenInk.top(age) - cam.f_82480_, z, sea + KrakenInk.bottom(age) - cam.f_82480_,
                KrakenInk.onSea(age), age > KrakenInk.down() + KrakenInk.POUR, seconds, seed);
        }
    }

    /** Writes FireMesh's quads straight into the game's buffer, through the view. */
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
}
