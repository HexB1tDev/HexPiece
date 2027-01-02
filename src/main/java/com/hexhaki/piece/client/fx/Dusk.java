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

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix4f;

/**
 * The day going dark round a great move while its own light stays as bright as it is: a thin shade laid close about the eye over all that
 * is drawn so far ({@link #world}, before the frame's glows are), and one on the sky alone, before the ground is there ({@link #sky}: none
 * at the horizon, which takes the fog's colour, all of it overhead).
 */
public final class Dusk {
    /** The shade's half side (blocks): past the nearest the game draws at all, nearer than anything stands to the eye. */
    static final float NEAR = 0.22F;
    /** The sky's rings: how high (degrees) and how much of the shade there. */
    private static final double[][] RINGS = {{0.0, 0.0}, {12.0, 0.45}, {34.0, 1.0}, {90.0, 1.0}};
    private static final int ROUND = 12;
    private static final int[][] CUBE = {
        {-1, -1, -1, 1, -1, -1, 1, 1, -1, -1, 1, -1}, {-1, -1, 1, -1, 1, 1, 1, 1, 1, 1, -1, 1},
        {-1, -1, -1, -1, 1, -1, -1, 1, 1, -1, -1, 1}, {1, -1, -1, 1, -1, 1, 1, 1, 1, 1, 1, -1},
        {-1, -1, -1, -1, -1, 1, 1, -1, 1, 1, -1, -1}, {-1, 1, -1, 1, 1, -1, 1, 1, 1, -1, 1, 1}};

    private Dusk() {
    }

    /**
     * What is there dimmed by how much is laid over it, and nothing of its own: for the picture Fabulous graphics keep the water and the glass
     * in until the frame is put together, where a shade laid as colour would stand before the land wherever there is no water.
     */
    public static final RenderStateShard.TransparencyStateShard DIMS = new RenderStateShard.TransparencyStateShard("hexpiece_dims", () -> {
        RenderSystem.enableBlend();
        RenderSystem.blendFuncSeparate(GlStateManager.SourceFactor.ZERO, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA, GlStateManager.SourceFactor.ZERO,
            GlStateManager.DestFactor.ONE);
    }, () -> {
        RenderSystem.disableBlend();
        RenderSystem.defaultBlendFunc();
    });

    /** All that is drawn so far, {@code alpha} of the way to {@code rgb}; the water under Fabulous graphics as well. */
    public static void world(Matrix4f matrix, int rgb, double alpha) {
        if (alpha <= 0.004 || Shaders.shadowPass()) {
            return;
        }
        if (Minecraft.m_91085_()) {
            cube(matrix, rgb, alpha, Types.WATER, false);
        }
        boolean textured = Shaders.plainQuadsDimmed();
        cube(matrix, rgb, alpha, textured ? Types.TEXTURED : Types.PLAIN, textured);
    }

    private static void cube(Matrix4f matrix, int rgb, double alpha, RenderType type, boolean textured) {
        MultiBufferSource.BufferSource buffers = Minecraft.m_91087_().m_91269_().m_110104_();
        VertexConsumer out = buffers.m_6299_(type);
        for (int[] face : CUBE) {
            for (int k = 0; k < 4; k++) {
                corner(out, matrix, face[k * 3] * NEAR, face[k * 3 + 1] * NEAR, face[k * 3 + 2] * NEAR, rgb, alpha, textured);
            }
        }
        buffers.m_109912_(type);
    }

    /** The sky overhead {@code alpha} of the way to {@code rgb}, less and less down to the horizon. */
    public static void sky(Matrix4f matrix, int rgb, double alpha) {
        if (alpha <= 0.004 || Shaders.inUse()) {
            return; // a shader pack draws a sky of its own over it
        }
        MultiBufferSource.BufferSource buffers = Minecraft.m_91087_().m_91269_().m_110104_();
        VertexConsumer out = buffers.m_6299_(Types.PLAIN);
        for (int r = 0; r + 1 < RINGS.length; r++) {
            for (int i = 0; i < ROUND; i++) {
                ring(out, matrix, RINGS[r], i, rgb, alpha);
                ring(out, matrix, RINGS[r], i + 1, rgb, alpha);
                ring(out, matrix, RINGS[r + 1], i + 1, rgb, alpha);
                ring(out, matrix, RINGS[r + 1], i, rgb, alpha);
            }
        }
        buffers.m_109912_(Types.PLAIN);
    }

    private static void ring(VertexConsumer out, Matrix4f matrix, double[] ring, int i, int rgb, double alpha) {
        double up = Math.toRadians(ring[0]);
        double a = Math.PI * 2.0 * i / ROUND;
        double flat = Math.cos(up) * NEAR * 2.0;
        corner(out, matrix, (float) (Math.cos(a) * flat), (float) (Math.sin(up) * NEAR * 2.0), (float) (Math.sin(a) * flat), rgb, alpha * ring[1], false);
    }

    private static void corner(VertexConsumer out, Matrix4f matrix, float x, float y, float z, int rgb, double alpha, boolean textured) {
        out.m_252986_(matrix, x, y, z);
        if (textured) {
            out.m_7421_(0.5F, 0.5F);
        }
        out.m_85950_((rgb >> 16 & 255) / 255.0F, (rgb >> 8 & 255) / 255.0F, (rgb & 255) / 255.0F, (float) Math.min(1.0, alpha)).m_5752_();
    }

    /** Plain quads over what is there: blended, both faces, no depth written, into the main target (what the glows are laid over). */
    abstract static class Types extends RenderType {
        static final RenderType PLAIN = RenderType.m_173215_("hexpiece_dusk", DefaultVertexFormat.f_85815_, VertexFormat.Mode.QUADS, 256, false, false,
            RenderType.CompositeState.m_110628_().m_173292_(RenderStateShard.f_173104_).m_110685_(RenderStateShard.f_110139_)
                .m_110661_(RenderStateShard.f_110110_).m_110687_(RenderStateShard.f_110115_).m_110691_(false));
        /** The same over the water's own picture. */
        static final RenderType WATER = RenderType.m_173215_("hexpiece_dusk_water", DefaultVertexFormat.f_85815_, VertexFormat.Mode.QUADS, 256, false, false,
            RenderType.CompositeState.m_110628_().m_173292_(RenderStateShard.f_173104_).m_110685_(DIMS)
                .m_110661_(RenderStateShard.f_110110_).m_110675_(RenderStateShard.f_110125_).m_110687_(RenderStateShard.f_110115_).m_110691_(false));
        /** The same with a white texture, for a shader pack that reads plain coloured quads as overlays. */
        static final RenderType TEXTURED = RenderType.m_173215_("hexpiece_dusk_textured", DefaultVertexFormat.f_85819_, VertexFormat.Mode.QUADS, 256, false,
            false, RenderType.CompositeState.m_110628_().m_173292_(new RenderStateShard.ShaderStateShard(GameRenderer::m_172820_))
                .m_173290_(new RenderStateShard.TextureStateShard(ResourceLocation.m_214293_("hexhaki", "textures/piece/white.png"), false, false))
                .m_110685_(RenderStateShard.f_110139_).m_110661_(RenderStateShard.f_110110_).m_110687_(RenderStateShard.f_110115_).m_110691_(false));

        private Types() {
            super("hexpiece_dusk", DefaultVertexFormat.f_85815_, VertexFormat.Mode.QUADS, 256, false, true, null, null);
        }
    }
}
