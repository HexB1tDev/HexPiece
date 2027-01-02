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

import com.hexhaki.piece.client.fx.Shaders;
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
 * faint rim ({@link TremorPass} has the game's one shader that drops nothing; most leave out what is fainter than a tenth, which draws a hard
 * circle round every shade). It writes no depth, or the clouds and the lights behind it would be cut out; under Fabulous graphics the water, a
 * picture of its own, is dimmed with it.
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
    private static final RenderType SHADE = TremorPass.made("hexpiece_ink_shade", true, TremorPass.SOFT, RenderStateShard.f_110126_, PAINTED, true);
    private static final RenderType SHADE_PACK = TremorPass.made("hexpiece_ink_shade_pack", false, TremorPass.SOFT, RenderStateShard.f_110126_, PAINTED, true);
    private static final RenderType SHADE_WATER = TremorPass.made("hexpiece_ink_shade_water", true, TremorPass.DIMS, RenderStateShard.f_110125_, PAINTED, true);
    private static final RenderType SHADE_HAND = TremorPass.made("hexpiece_ink_shade_hand", true, TremorPass.SOFT, null, PAINTED, true);
    private static final RenderType SHADE_HAND_PACK = TremorPass.made("hexpiece_ink_shade_hand_pack", false, TremorPass.SOFT, null, PAINTED, true);

    /** The frame's shades: four corners (x, y, z, u, v each) and how much of it is there. */
    private static final int STRIDE = 21;
    private static double[] shades = new double[STRIDE * 16];
    private static int count;

    private DarkPass() {
        super("hexpiece_ink", DefaultVertexFormat.f_85812_, VertexFormat.Mode.QUADS, 256, false, true, null, null);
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

    /** The frame's shades, over its ink: in the world, or in the hand's own pass. */
    static void shades(Matrix4f matrix, MultiBufferSource.BufferSource buffers, boolean world) {
        if (count == 0) {
            return;
        }
        boolean faint = !Shaders.inUse();
        if (world && faint && Minecraft.m_91085_()) {
            lay(matrix, buffers, SHADE_WATER, true);
        }
        lay(matrix, buffers, world ? faint ? SHADE : SHADE_PACK : faint ? SHADE_HAND : SHADE_HAND_PACK, faint);
        count = 0;
    }

    static void forget() {
        count = 0;
    }

    private static void lay(Matrix4f matrix, MultiBufferSource.BufferSource buffers, RenderType type, boolean faint) {
        VertexConsumer out = buffers.m_6299_(type);
        for (int i = 0; i < count; i++) {
            int at = i * STRIDE;
            for (int k = 0; k < 4; k++) {
                int c = at + k * 5;
                TremorPass.corner(out, matrix, faint, (float) shades[c], (float) shades[c + 1], (float) shades[c + 2], (float) shades[c + 3], (float) shades[c + 4], 1.0F, 1.0F, 1.0F,
                    (float) shades[at + 20]);
            }
        }
        buffers.m_109912_(type);
    }
}
