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
package com.hexhaki.piece.client.yami;

import com.hexhaki.piece.client.fx.Dusk;
import com.hexhaki.piece.yami.Ink;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.util.Arrays;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix4f;

/**
 * How the darkness is laid into the world. Its ink writes the depth it stands at: under Fabulous graphics the game lays water, glass,
 * particles and clouds over one another by their depth, pixel by pixel, and ink without one counted as lying behind all of them, so the sea
 * was painted over darkness that stood before it. The soft shade round it ({@link Ink#soft}) comes after the ink, with no cut-off at its
 * faint rim (the entities' shader drops what is fainter than a tenth, which drew a hard circle round every shade). It writes no depth, or the
 * clouds and the lights behind it would be cut out; under Fabulous graphics the water, a picture of its own, is dimmed with it ({@link Dusk#DIMS}).
 */
final class DarkPass extends RenderType {
    private static final ResourceLocation PICTURE = ResourceLocation.m_214293_("hexhaki", Ink.PICTURE);
    private static final RenderStateShard.TextureStateShard PAINTED = new RenderStateShard.TextureStateShard(PICTURE, false, false);
    /** The ink in the world: unlit, sorted far to near, colour and depth. */
    static final RenderType INK = RenderType.m_173215_("hexpiece_ink", DefaultVertexFormat.f_85812_, VertexFormat.Mode.QUADS, 1536, false, true,
        RenderType.CompositeState.m_110628_()
            .m_173292_(RenderStateShard.f_234323_)
            .m_173290_(PAINTED)
            .m_110685_(RenderStateShard.f_110139_)
            .m_110661_(RenderStateShard.f_110110_)
            .m_110677_(RenderStateShard.f_110154_)
            .m_110675_(RenderStateShard.f_110126_)
            .m_110687_(RenderStateShard.f_110114_)
            .m_110691_(false));
    private static final RenderType SHADE = shade("hexpiece_ink_shade", RenderStateShard.f_110139_, RenderStateShard.f_110126_);
    private static final RenderType SHADE_WATER = shade("hexpiece_ink_shade_water", Dusk.DIMS, RenderStateShard.f_110125_);

    /** The frame's shades: four corners (x, y, z, u, v each) and how much of it is there. */
    private static final int STRIDE = 21;
    private static double[] shades = new double[STRIDE * 16];
    private static int count;

    private DarkPass() {
        super("hexpiece_ink", DefaultVertexFormat.f_85812_, VertexFormat.Mode.QUADS, 256, false, true, null, null);
    }

    private static RenderType shade(String name, RenderStateShard.TransparencyStateShard blend, RenderStateShard.OutputStateShard target) {
        return RenderType.m_173215_(name, DefaultVertexFormat.f_85819_, VertexFormat.Mode.QUADS, 256, false, true, RenderType.CompositeState.m_110628_()
            .m_173292_(new RenderStateShard.ShaderStateShard(net.minecraft.client.renderer.GameRenderer::m_172820_))
            .m_173290_(PAINTED)
            .m_110685_(blend)
            .m_110661_(RenderStateShard.f_110110_)
            .m_110675_(target)
            .m_110687_(RenderStateShard.f_110115_)
            .m_110691_(false));
    }

    /** A shade kept until the ink of the frame is drawn. */
    static void keep(double[] xyz, float[] uv, double alpha) {
        if (alpha < 0.004) {
            return;
        }
        int at = count * STRIDE;
        if (at + STRIDE > shades.length) {
            shades = Arrays.copyOf(shades, shades.length * 2);
        }
        for (int k = 0; k < 4; k++) {
            shades[at + k * 5] = xyz[k * 3];
            shades[at + k * 5 + 1] = xyz[k * 3 + 1];
            shades[at + k * 5 + 2] = xyz[k * 3 + 2];
            shades[at + k * 5 + 3] = uv[k * 2];
            shades[at + k * 5 + 4] = uv[k * 2 + 1];
        }
        shades[at + 20] = Math.min(1.0, alpha);
        count++;
    }

    /** The frame's shades, over its ink. */
    static void shades(Matrix4f matrix, MultiBufferSource.BufferSource buffers) {
        if (count == 0) {
            return;
        }
        if (Minecraft.m_91085_()) {
            lay(matrix, buffers, SHADE_WATER);
        }
        lay(matrix, buffers, SHADE);
        count = 0;
    }

    static void forget() {
        count = 0;
    }

    private static void lay(Matrix4f matrix, MultiBufferSource.BufferSource buffers, RenderType type) {
        VertexConsumer out = buffers.m_6299_(type);
        for (int i = 0; i < count; i++) {
            int at = i * STRIDE;
            for (int k = 0; k < 4; k++) {
                int c = at + k * 5;
                out.m_252986_(matrix, (float) shades[c], (float) shades[c + 1], (float) shades[c + 2]).m_7421_((float) shades[c + 3], (float) shades[c + 4])
                    .m_85950_(1.0F, 1.0F, 1.0F, (float) shades[at + 20]).m_5752_();
            }
        }
        buffers.m_109912_(type);
    }
}
