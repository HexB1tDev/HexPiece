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
package com.hexhaki.piece.client.fx;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.util.Arrays;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/**
 * The one pass every glowing move effect is drawn in.
 *
 * <p>Each effect class used to draw its own batch of translucent quads, writing depth, at whatever point of the frame it ran. Three
 * faults came of it. A glow drawn before the water and ice (in the entity pass, or into the main target under Fabulous graphics,
 * where an earlier draw in the particle stage can leave the main target bound) wrote a depth that the water then failed against:
 * the water vanished wherever a glow overlapped it and the sea bed showed through, which read as a reflection. Two moves' batches
 * knew nothing of each other: the later one's quads behind the earlier one's translucent quads failed the depth test and were cut
 * out. And a glow that wrote no depth would have been drawn over by the clouds and rain that come after it.
 *
 * <p>Now the quads the effect writers give between the sky and the end of the particle stage (before the particle stage only the
 * see-through ones: an opaque quad drawn with the entities is right where it is) are kept here, already in the view's space, and
 * drawn once, at the very end of the particle stage, as a single batch sorted far to near: after the water and ice in
 * every graphics mode; under Fabulous graphics into the particles' own target, which the game composites against water, glass and
 * clouds pixel by pixel by depth (a glow under the sea reads under it, one above it over it); depth tested and depth written, so
 * the clouds and rain drawn after it stay behind it, and sorted, so one move never cuts another. Shader packs see one plain
 * translucent position-and-colour type. A writer called outside that window (the hand, the menus) draws directly, as before.
 */
@Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT)
public final class Glow {
    /** Floats kept per vertex: the position in the view's space, then red, green, blue and alpha. */
    static final int STRIDE = 7;
    /** The most quads one frame keeps; past it the writers draw directly, as they did before this pass. */
    static final int MOST_QUADS = 200_000;

    private static float[] data = new float[STRIDE * 4 * 4096];
    private static int vertices;
    private static boolean open;
    /** Whether the window has reached the particle stage (the water and ice are drawn). */
    private static boolean late;
    private static final Vector3f V = new Vector3f(0.0F, 0.0F, 0.0F);

    private Glow() {
    }

    /** Whether the writers are being collected now (between the sky and the end of the particle stage). */
    public static boolean on() {
        return open;
    }

    /**
     * Keeps one whole quad: four corners as {@code xyz} (x, y, z each) in {@code matrix}'s space, their colours as ARGB. Before the
     * particle stage (an effect drawn with the entities) only a see-through quad is kept: an opaque one is right where it is, with
     * the solid things, ahead of the water.
     *
     * @return false when the quad is not kept: the caller draws it itself
     */
    public static boolean take(Matrix4f matrix, double[] xyz, int[] argb) {
        if (!open || vertices + 4 > MOST_QUADS * 4 || !late && (argb[0] & argb[1] & argb[2] & argb[3]) >>> 24 == 255) {
            return false;
        }
        room(4);
        for (int k = 0; k < 4; k++) {
            int c = argb[k];
            put(matrix, (float) xyz[k * 3], (float) xyz[k * 3 + 1], (float) xyz[k * 3 + 2],
                ((c >>> 16) & 255) / 255.0F, ((c >>> 8) & 255) / 255.0F, (c & 255) / 255.0F, ((c >>> 24) & 255) / 255.0F);
        }
        return true;
    }

    /**
     * Keeps one corner of a quad; a writer gives the four corners of each quad in a row. The limit is judged on a quad's first
     * corner only, so a quad is always kept whole or drawn whole by its writer.
     *
     * @return false when nothing is collected now: the caller draws the corner itself
     */
    public static boolean vertex(Matrix4f matrix, float x, float y, float z, float r, float g, float b, float a) {
        if (!open || (vertices & 3) == 0 && vertices + 4 > MOST_QUADS * 4) {
            return false;
        }
        room(1);
        put(matrix, x, y, z, r, g, b, a);
        return true;
    }

    private static void room(int more) {
        int need = (vertices + more) * STRIDE;
        if (need > data.length) {
            data = Arrays.copyOf(data, Math.max(need, data.length * 2));
        }
    }

    private static void put(Matrix4f matrix, float x, float y, float z, float r, float g, float b, float a) {
        // the same sum VertexConsumer.vertex(Matrix4f, x, y, z) makes: the matrix times (x, y, z, 1)
        matrix.transformPosition(V.set(x, y, z));
        int i = vertices * STRIDE;
        data[i] = V.x;
        data[i + 1] = V.y;
        data[i + 2] = V.z;
        data[i + 3] = r;
        data[i + 4] = g;
        data[i + 5] = b;
        data[i + 6] = a;
        vertices++;
    }

    /** Opens the window at the sky, before anything that draws effects; a frame whose particle stage never came is dropped. */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void glowOpen(RenderLevelStageEvent event) {
        RenderLevelStageEvent.Stage stage = event.getStage();
        if (stage == RenderLevelStageEvent.Stage.AFTER_SKY || stage == RenderLevelStageEvent.Stage.AFTER_PARTICLES && !open) {
            vertices = 0;
            open = true;
        }
        late = stage == RenderLevelStageEvent.Stage.AFTER_PARTICLES;
    }

    /** Closes the window last of all in the particle stage and draws what it kept as one sorted batch. */
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void glowClose(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES || !open) {
            return;
        }
        open = false;
        late = false;
        if (vertices == 0) {
            return;
        }
        try {
            MultiBufferSource.BufferSource buffers = Minecraft.m_91087_().m_91269_().m_110104_();
            VertexConsumer out = buffers.m_6299_(Types.GLOW);
            for (int v = 0, i = 0; v < vertices; v++, i += STRIDE) {
                out.m_5483_(data[i], data[i + 1], data[i + 2]).m_85950_(data[i + 3], data[i + 4], data[i + 5], data[i + 6]).m_5752_();
            }
            buffers.m_109912_(Types.GLOW);
        } catch (RuntimeException failure) {
            // one frame's effects never stop the game
        } finally {
            vertices = 0;
            if (data.length > STRIDE * 4 * 65536) {
                data = new float[STRIDE * 4 * 4096]; // a rare huge frame does not keep its memory
            }
        }
    }

    /** Holds the render type; a subclass of RenderType only to reach the shared state shards, never made. */
    abstract static class Types extends RenderType {
        /**
         * Position and colour with the plain position_color shader (unlit, as the game's debug quads), alpha blended, both faces,
         * depth tested and written, sorted far to near on upload, into the particles' target (the main target unless Fabulous).
         */
        static final RenderType GLOW = RenderType.m_173215_("hexpiece_glow", DefaultVertexFormat.f_85815_, VertexFormat.Mode.QUADS, 256, false,
            true, RenderType.CompositeState.m_110628_()
                .m_173292_(RenderStateShard.f_173104_)
                .m_110685_(RenderStateShard.f_110139_)
                .m_110661_(RenderStateShard.f_110110_)
                .m_110675_(RenderStateShard.f_110126_)
                .m_110691_(false));

        private Types() {
            super("hexpiece_glow", DefaultVertexFormat.f_85815_, VertexFormat.Mode.QUADS, 256, false, true, null, null);
        }
    }
}
