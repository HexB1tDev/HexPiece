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
package com.hexhaki.piece.client;

import com.hexhaki.piece.dragon.FireMesh;
import com.hexhaki.piece.wanted.GullArt;
import com.hexhaki.piece.wanted.GullFlight;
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
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix4f;

/**
 * 4.5.2: the wanted poster seagull as every client that sees the pirate draws it (network/S2CGull): it flies over them
 * (wanted/GullFlight, keeping over them as they move), drawn after the particles through the game's own debugQuads type (alpha
 * blended, depth tested), eye-centred (wanted/GullArt), holding the poster until the server lets it fall, then fading away.
 */
@Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT)
public final class WantedGull {
    record Flight(int entity, int seed, long born) {
    }

    private static final List<Flight> FLIGHTS = new ArrayList<>();
    private static long clock;

    private WantedGull() {
    }

    public static void accept(int entity, int seed) {
        FLIGHTS.removeIf(f -> f.entity() == entity);
        FLIGHTS.add(new Flight(entity, seed, clock));
    }

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        clock++;
        FLIGHTS.removeIf(f -> clock - f.born() > GullFlight.FLIGHT);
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

    @SubscribeEvent
    public static void stage(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES || FLIGHTS.isEmpty()) {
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
        Vec3 cam = event.getCamera().m_90583_();
        float partial = event.getPartialTick();
        try {
            SINK.buffer = buffers.m_6299_(type);
            for (Flight f : FLIGHTS) {
                Entity who = level.m_6815_(f.entity());
                if (who == null) {
                    continue;
                }
                double t = clock - f.born() + partial;
                Vec3 feet = who.m_20318_(partial);
                double[] at = GullFlight.at(t, f.seed());
                GullArt.draw(SINK, feet.f_82479_ + at[0] - cam.f_82479_, feet.f_82480_ + at[1] - cam.f_82480_, feet.f_82481_ + at[2] - cam.f_82481_,
                    at[3], at[4], GullFlight.flap(t), GullFlight.holding(t), GullFlight.alpha(t));
            }
        } catch (RuntimeException failure) {
            com.hexhaki.piece.HexPiece.LOGGER.error("HexPiece: the wanted poster seagull could not be drawn", failure);
            FLIGHTS.clear();
        }
        if (SINK.buffer != null) {
            buffers.m_109912_(type);
        }
        SINK.buffer = null;
    }

    @SubscribeEvent
    public static void loggedOut(ClientPlayerNetworkEvent.LoggingOut event) {
        FLIGHTS.clear();
    }
}
