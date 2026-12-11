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

import com.hexhaki.piece.FormBubble;
import com.hexhaki.piece.dragon.FireMesh;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.HashMap;
import java.util.Map;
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
 * The yokai forms' change on every client (FormBubble: the Itsumade's, client/itsumade/ItsuFx, and the Bakotsu's,
 * client/bakotsu/BakoFx): the black bubble over each player changing, drawn after the particles round their feet as it rises, closes,
 * churns, swells or shrinks from one body's size to the other's, and bursts. Each form's renderer starts it when its phase changes and
 * hides the bodies by the bubble's own times.
 */
@Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT)
public final class FormBubbleFx {
    /** One change under way: from which size to which (radii, blocks), when it began (this class's clock) and its seed. */
    record Change(double from, double to, long start, int seed) {
    }

    static final Map<Integer, Change> CHANGES = new HashMap<>();
    static long clock;

    private FormBubbleFx() {
    }

    /**
     * Starts the bubble over player {@code id}: {@code forming} (round the human, bursting round the creature) or back, {@code size} the
     * creature's bubble radius, {@code ticksIn} ticks already into it (a player seen changing as it came near).
     */
    public static void start(int id, boolean forming, double size, long ticksIn) {
        double human = FormBubble.HUMAN_RADIUS;
        CHANGES.put(id, new Change(forming ? human : size, forming ? size : human, clock - Math.max(0L, ticksIn), id * 7919));
    }

    /** No bubble over {@code id} (it is back in the human, gone or logged out). */
    public static void stop(int id) {
        CHANGES.remove(id);
    }

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        clock++;
        if (!CHANGES.isEmpty()) {
            CHANGES.values().removeIf(c -> clock - c.start() > FormBubble.TICKS + 2);
        }
    }

    /** The house's quads (alpha blended, depth tested), camera-relative, through the game's own debugQuads type. */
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

    @SubscribeEvent
    public static void draw(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES || CHANGES.isEmpty()) {
            return;
        }
        Minecraft minecraft = Minecraft.m_91087_();
        ClientLevel level = minecraft.f_91073_;
        if (level == null) {
            return;
        }
        float partial = event.getPartialTick();
        Vec3 cam = event.getCamera().m_90583_();
        MultiBufferSource.BufferSource buffers = minecraft.m_91269_().m_110104_();
        RenderType type = RenderType.m_269166_();
        SINK.matrix = event.getPoseStack().m_85850_().m_252922_();
        FireMesh.quality = Math.max(0.35, com.hexhaki.piece.client.fx.PieceFx.density());
        try {
            SINK.buffer = buffers.m_6299_(type);
            for (Map.Entry<Integer, Change> e : CHANGES.entrySet()) {
                Entity body = level.m_6815_(e.getKey());
                if (body == null) {
                    continue;
                }
                Change c = e.getValue();
                double t = clock - c.start() + partial;
                Vec3 feet = body.m_20318_(partial);
                double radius = FormBubble.radius(t, c.from(), c.to());
                FormBubble.draw(SINK, feet.f_82479_ - cam.f_82479_, feet.f_82480_ - cam.f_82480_, feet.f_82481_ - cam.f_82481_, radius, t,
                    c.seed());
            }
        } catch (RuntimeException failure) {
            com.hexhaki.piece.HexPiece.LOGGER.error("HexPiece: a form's change could not be drawn", failure);
            CHANGES.clear();
        }
        FireMesh.palette(FireMesh.BAND);
        if (SINK.buffer != null) {
            buffers.m_109912_(type);
        }
        SINK.buffer = null;
    }

    @SubscribeEvent
    public static void loggedOut(ClientPlayerNetworkEvent.LoggingOut event) {
        CHANGES.clear();
    }
}
