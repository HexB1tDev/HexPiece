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
package com.hexhaki.piece.client.haki;

import com.hexhaki.piece.dragon.FireMesh;
import com.hexhaki.piece.haki.ObservationFlame;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/**
 * While Visual Haki is on everyone the player feels (network/S2CPerceive, server/ObservationServer) is a tiny flame at their middle
 * (haki/ObservationFlame), red if hostile and green if not, seen through the walls (drawn over everything, after the particles), each
 * turned to the view, fading in as it is first felt. With Future Sight the flame of whoever is about to strike the player leaps up,
 * a moment before the blow.
 */
@Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT)
public final class ObservationFlames {
    static final class Seen {
        double x;
        double y;
        double z;
        boolean hostile;
        /** Future Sight: about to strike (0 not, 1 fully leapt up), eased a tick at a time. */
        boolean striking;
        float leap;
        long since;
    }

    static final Map<Integer, Seen> SEEN = new HashMap<>();

    private ObservationFlames() {
    }

    public static void accept(boolean on, int[] ids, float[] xyz, byte[] marks) {
        ObservationClient.told(on);
        if (!on || ids.length == 0) {
            SEEN.clear();
            return;
        }
        Minecraft minecraft = Minecraft.m_91087_();
        long now = minecraft.f_91073_ == null ? 0L : minecraft.f_91073_.m_46467_();
        Map<Integer, Seen> was = new HashMap<>(SEEN);
        SEEN.clear();
        for (int i = 0; i < ids.length; i++) {
            Seen s = was.get(ids[i]);
            if (s == null) {
                s = new Seen();
                s.since = now;
            }
            s.x = xyz[i * 3];
            s.y = xyz[i * 3 + 1];
            s.z = xyz[i * 3 + 2];
            s.hostile = (marks[i] & com.hexhaki.piece.network.S2CPerceive.HOSTILE) != 0;
            s.striking = (marks[i] & com.hexhaki.piece.network.S2CPerceive.STRIKING) != 0;
            SEEN.put(ids[i], s);
        }
    }

    static void clear() {
        SEEN.clear();
    }

    /** Ticks a newly felt flame takes to come in. */
    static final float FADE_IN = 5.0F;

    @SubscribeEvent
    public static void render(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES || SEEN.isEmpty() || !ObservationClient.on()) {
            return;
        }
        Minecraft minecraft = Minecraft.m_91087_();
        ClientLevel level = minecraft.f_91073_;
        if (level == null || minecraft.f_91074_ == null) {
            return;
        }
        Camera camera = event.getCamera();
        Vec3 cam = camera.m_90583_();
        Vector3f left = camera.m_252775_();
        Vector3f up = camera.m_253028_();
        double[] right = {-left.x, -left.y, -left.z};
        double[] upward = {up.x, up.y, up.z};
        float partial = event.getPartialTick();
        long now = level.m_46467_();
        double seconds = (now % 24000L + partial) / 20.0;
        Matrix4f matrix = event.getPoseStack().m_85850_().m_252922_();
        BufferBuilder buffer = Tesselator.m_85913_().m_85915_();
        buffer.m_166779_(VertexFormat.Mode.QUADS, DefaultVertexFormat.f_85815_);
        FireMesh.Sink sink = (xyz, argb) -> {
            for (int k = 0; k < 4; k++) {
                int c = argb[k];
                buffer.m_252986_(matrix, (float) xyz[k * 3], (float) xyz[k * 3 + 1], (float) xyz[k * 3 + 2])
                    .m_6122_((c >> 16) & 255, (c >> 8) & 255, c & 255, (c >>> 24) & 255).m_5752_();
            }
        };
        int self = minecraft.f_91074_.m_19879_();
        for (Map.Entry<Integer, Seen> e : SEEN.entrySet()) {
            if (e.getKey() == self) {
                continue;
            }
            Seen s = e.getValue();
            double x = s.x;
            double y = s.y;
            double z = s.z;
            Entity body = level.m_6815_(e.getKey());
            if (body != null) {
                Vec3 at = body.m_20318_(partial);
                x = at.f_82479_;
                y = at.f_82480_ + body.m_20206_() * 0.55;
                z = at.f_82481_;
            }
            x -= cam.f_82479_;
            y -= cam.f_82480_;
            z -= cam.f_82481_;
            double distance = Math.sqrt(x * x + y * y + z * z);
            s.leap += ((s.striking ? 1.0F : 0.0F) - s.leap) * 0.2F;
            double size = ObservationFlame.size(distance) * (1.0 + 1.6 * s.leap);
            float fade = Math.min(1.0F, (now - s.since + partial) / FADE_IN);
            // the flame's foot a little under the middle, so the flame stands round it
            ObservationFlame.flame(sink, x, y - size * 0.35, z, right, upward, size, seconds, e.getKey(), s.hostile, fade);
        }
        RenderSystem.disableDepthTest();
        RenderSystem.disableCull();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShader(GameRenderer::m_172811_);
        try {
            BufferUploader.m_231202_(buffer.m_231175_());
        } finally {
            RenderSystem.enableCull();
            RenderSystem.disableBlend();
            RenderSystem.enableDepthTest();
        }
    }
}
