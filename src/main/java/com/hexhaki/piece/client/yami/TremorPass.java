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
import com.hexhaki.piece.client.fx.Shaders;
import com.hexhaki.piece.yami.Glass;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.util.Arrays;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix4f;

/**
 * How the stolen tremor's glass, cracks and lightning ({@link Glass}) are laid over the world and over the ink that burns round them. Their
 * colours are multiplied by their own alpha already: a pixel covers what is behind it by its alpha and shines over it by the rest, in one
 * pass, sorted far to near. The game's shader for textured, tinted quads leaves out whatever is fainter than a tenth, which would cut every
 * light off at a hard rim; the one it lays the shadows of bodies with leaves out nothing, and is used with the fog held off (a fog's colour
 * would be added to what is clear). Under a shader pack, which draws that one its own way, the former stays. Under Fabulous graphics what is
 * strong in it also leaves the depth it stands at, or the water, the glass and the clouds behind it would be laid over it.
 */
final class TremorPass extends RenderType implements Glass {
    private static final ResourceLocation PAINTING = ResourceLocation.m_214293_("hexhaki", Glass.PICTURE);
    private static final RenderStateShard.TextureStateShard PAINTED = new RenderStateShard.TextureStateShard(PAINTING, true, false);
    private static final float NEVER = 1.0E9F;
    private static float fog;

    /** Multiplied by its alpha already; no fog. */
    private static final RenderStateShard.TransparencyStateShard COVERS_AND_SHINES = new RenderStateShard.TransparencyStateShard("hexpiece_glass", () -> {
        RenderSystem.enableBlend();
        RenderSystem.blendFuncSeparate(GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA, GlStateManager.SourceFactor.ONE,
            GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
        clear();
    }, TremorPass::fogged);

    /** Blended as anything seen through is; no fog. */
    static final RenderStateShard.TransparencyStateShard SOFT = new RenderStateShard.TransparencyStateShard("hexpiece_soft", () -> {
        RenderSystem.enableBlend();
        RenderSystem.blendFuncSeparate(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA, GlStateManager.SourceFactor.ONE,
            GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
        clear();
    }, TremorPass::fogged);

    /** {@link Dusk#DIMS}, with no fog. */
    static final RenderStateShard.TransparencyStateShard DIMS = new RenderStateShard.TransparencyStateShard("hexpiece_soft_dims", () -> {
        RenderSystem.enableBlend();
        RenderSystem.blendFuncSeparate(GlStateManager.SourceFactor.ZERO, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA, GlStateManager.SourceFactor.ZERO,
            GlStateManager.DestFactor.ONE);
        clear();
    }, TremorPass::fogged);

    private static final RenderType WORLD = type("hexpiece_glass", true, COVERS_AND_SHINES, true, PAINTED, true);
    private static final RenderType WORLD_PACK = type("hexpiece_glass_pack", false, COVERS_AND_SHINES, true, PAINTED, true);
    private static final RenderType HAND = type("hexpiece_glass_hand", true, COVERS_AND_SHINES, false, PAINTED, true);
    private static final RenderType HAND_PACK = type("hexpiece_glass_hand_pack", false, COVERS_AND_SHINES, false, PAINTED, true);
    private static final RenderType DEPTH = type("hexpiece_glass_depth", false, COVERS_AND_SHINES, true, PAINTED, false);

    /** What the world is drawn into it with, and what one's own hands carry. */
    static final TremorPass SINK = new TremorPass();

    private static final int STRIDE = 24;
    private double[] kept = new double[STRIDE * 64];
    private int count;

    private TremorPass() {
        super("hexpiece_glass", DefaultVertexFormat.f_85812_, VertexFormat.Mode.QUADS, 256, false, true, null, null);
    }

    private static void clear() {
        fog = RenderSystem.getShaderFogStart();
        RenderSystem.setShaderFogStart(NEVER);
    }

    private static void fogged() {
        RenderSystem.setShaderFogStart(fog);
        RenderSystem.disableBlend();
        RenderSystem.defaultBlendFunc();
    }

    /**
     * Quads of one picture, unlit, both faces, sorted. {@code faint}: nothing is left out however faint it is (written by {@link #corner} with
     * all an entity's corner has); {@code world}: kept with the particles under Fabulous graphics, else drawn where it is; {@code colour}: its
     * colour, else its depth.
     */
    static RenderType type(String name, boolean faint, RenderStateShard.TransparencyStateShard blend, boolean world, RenderStateShard.TextureStateShard picture, boolean colour) {
        return made(name, faint, blend, world ? RenderStateShard.f_110126_ : null, picture, colour);
    }

    static RenderType made(String name, boolean faint, RenderStateShard.TransparencyStateShard blend, RenderStateShard.OutputStateShard target,
                           RenderStateShard.TextureStateShard picture, boolean colour) {
        RenderType.CompositeState.CompositeStateBuilder state = RenderType.CompositeState.m_110628_()
            .m_173292_(faint ? RenderStateShard.f_173071_ : new RenderStateShard.ShaderStateShard(GameRenderer::m_172820_))
            .m_173290_(picture)
            .m_110685_(blend)
            .m_110661_(RenderStateShard.f_110110_)
            .m_110687_(colour ? RenderStateShard.f_110115_ : RenderStateShard.f_110116_);
        if (target != null) {
            state = state.m_110675_(target);
        }
        return RenderType.m_173215_(name, faint ? DefaultVertexFormat.f_85812_ : DefaultVertexFormat.f_85819_, VertexFormat.Mode.QUADS, 1024, false, colour, state.m_110691_(false));
    }

    /** One corner of a quad, as the two kinds of {@link #type} have it. */
    static void corner(VertexConsumer out, Matrix4f matrix, boolean faint, float x, float y, float z, float u, float v, float r, float g, float b, float a) {
        out.m_252986_(matrix, x, y, z);
        if (faint) {
            out.m_85950_(r, g, b, a).m_7421_(u, v).m_86008_(OverlayTexture.f_118083_).m_85969_(0xF000F0).m_5601_(0.0F, 1.0F, 0.0F).m_5752_();
        } else {
            out.m_7421_(u, v).m_85950_(r, g, b, a).m_5752_();
        }
    }

    @Override
    public void quad(double[] xyz, float[] uv, int rgb, double alpha) {
        if (alpha < 0.004) {
            return;
        }
        int at = this.count * STRIDE;
        if (at + STRIDE > this.kept.length) {
            this.kept = Arrays.copyOf(this.kept, this.kept.length * 2);
        }
        for (int k = 0; k < 4; k++) {
            this.kept[at + k * 5] = xyz[k * 3];
            this.kept[at + k * 5 + 1] = xyz[k * 3 + 1];
            this.kept[at + k * 5 + 2] = xyz[k * 3 + 2];
            this.kept[at + k * 5 + 3] = uv[k * 2];
            this.kept[at + k * 5 + 4] = uv[k * 2 + 1];
        }
        this.kept[at + 20] = rgb;
        this.kept[at + 21] = Math.min(1.0, alpha);
        this.count++;
    }

    void forget() {
        this.count = 0;
    }

    /** All that was kept, over what is drawn: in the world, or in the hand's own pass. */
    void lay(Matrix4f matrix, MultiBufferSource.BufferSource buffers, boolean world) {
        if (this.count == 0) {
            return;
        }
        boolean faint = !Shaders.inUse();
        this.put(matrix, buffers, world ? faint ? WORLD : WORLD_PACK : faint ? HAND : HAND_PACK, faint);
        if (world && Minecraft.m_91085_()) {
            this.put(matrix, buffers, DEPTH, false);
        }
        this.count = 0;
    }

    private void put(Matrix4f matrix, MultiBufferSource.BufferSource buffers, RenderType type, boolean faint) {
        VertexConsumer out = buffers.m_6299_(type);
        for (int i = 0; i < this.count; i++) {
            int at = i * STRIDE;
            int rgb = (int) this.kept[at + 20];
            float a = (float) this.kept[at + 21];
            float r = (rgb >> 16 & 255) / 255.0F * a;
            float g = (rgb >> 8 & 255) / 255.0F * a;
            float b = (rgb & 255) / 255.0F * a;
            for (int k = 0; k < 4; k++) {
                int c = at + k * 5;
                corner(out, matrix, faint, (float) this.kept[c], (float) this.kept[c + 1], (float) this.kept[c + 2], (float) this.kept[c + 3], (float) this.kept[c + 4], r, g, b, a);
            }
        }
        buffers.m_109912_(type);
    }
}
