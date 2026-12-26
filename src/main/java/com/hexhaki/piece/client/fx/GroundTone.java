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

import com.hexhaki.piece.Guard;
import com.hexhaki.piece.client.ClientMemory;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.client.model.data.ModelData;

/**
 * The colour of the ground a blow breaks (its slabs, its rubble): the block's own texture seen from above, averaged, in its biome's tint, in the
 * light that falls on it. Minecraft's map colours are a map's: far too vivid for a thing standing in the world, and the same at midnight as at
 * noon. The colour's top byte says how light it is there (gura/QuakeArt.light: the dust of that ground stands in the same light).
 */
public final class GroundTone {
    /** A block's top: the mean of its texture's pixels, and whether its biome tints it. */
    record Face(int rgb, boolean tinted) {
    }

    private static final Map<BlockState, Face> FACES = ClientMemory.of(new HashMap<>());
    private static final Face NONE = new Face(0, false);

    private GroundTone() {
    }

    /** The colour of the block at {@code pos} in the light over {@code lit}, or 0 where there is no block. */
    public static int of(ClientLevel level, BlockPos pos, BlockPos lit) {
        BlockState state = level.m_8055_(pos);
        if (state.m_60795_()) {
            return 0;
        }
        Face face = FACES.computeIfAbsent(state, GroundTone::face);
        int rgb = face.rgb;
        if (rgb == 0) {
            int map = state.m_284242_(level, pos).f_283871_;
            if (map == 0) {
                return 0;
            }
            rgb = scaled(map, 0.75);
        } else if (face.tinted) {
            int tint = Minecraft.m_91087_().m_91298_().m_92577_(state, level, pos, 0);
            rgb = tint == -1 ? rgb : (rgb >> 16 & 255) * (tint >> 16 & 255) / 255 << 16 | (rgb >> 8 & 255) * (tint >> 8 & 255) / 255 << 8
                | (rgb & 255) * (tint & 255) / 255;
        }
        double light = light(level, new BlockPos(lit.m_123341_(), lit.m_123342_() + 1, lit.m_123343_()));
        return (int) Math.max(1, Math.round(light * 255.0)) << 24 | scaled(rgb, light);
    }

    /** How light it is at {@code pos} (0 to 1): the brighter of the sky's light, dimmed by the hour and the weather, and the lamps'. */
    static double light(ClientLevel level, BlockPos pos) {
        int packed = LevelRenderer.m_109541_(level, pos);
        return light((packed >> 4 & 15) / 15.0, (packed >> 20 & 15) / 15.0, level.m_104805_(1.0F));
    }

    /** As Minecraft's own light map has it: {@code block}, {@code sky} 0 to 1, {@code day} 1 at noon to 0.2 at midnight. */
    public static double light(double block, double sky, double day) {
        return 0.1 + 0.9 * Math.max(curve(block), curve(sky) * Math.max(0.0, Math.min(1.0, day)));
    }

    private static double curve(double level) {
        double l = Math.max(0.0, Math.min(1.0, level));
        return l / (4.0 - 3.0 * l);
    }

    private static int scaled(int rgb, double k) {
        return (int) ((rgb >> 16 & 255) * k + 0.5) << 16 | (int) ((rgb >> 8 & 255) * k + 0.5) << 8 | (int) ((rgb & 255) * k + 0.5);
    }

    private static Face face(BlockState state) {
        try {
            BakedModel model = Minecraft.m_91087_().m_91289_().m_110910_(state);
            RandomSource random = RandomSource.m_216335_(42L);
            for (Direction side : new Direction[] {Direction.UP, null, Direction.NORTH}) {
                List<BakedQuad> quads = model.getQuads(state, side, random, ModelData.EMPTY, null);
                if (!quads.isEmpty()) {
                    int rgb = mean(quads.get(0).m_173410_());
                    return rgb == 0 ? NONE : new Face(rgb, quads.get(0).m_111304_());
                }
            }
        } catch (RuntimeException failure) {
            Guard.failed(failure, "GroundTone.face");
        }
        return NONE;
    }

    /** The mean colour of a texture's first picture, its clear pixels left out (0: all clear). */
    private static int mean(TextureAtlasSprite sprite) {
        int wide = sprite.m_245424_().m_246492_();
        int high = sprite.m_245424_().m_245330_();
        int step = Math.max(1, wide / 16);
        long r = 0;
        long g = 0;
        long b = 0;
        int n = 0;
        for (int y = 0; y < high; y += step) {
            for (int x = 0; x < wide; x += step) {
                int c = sprite.getPixelRGBA(0, x, y); // (alpha, blue, green, red)
                if (c >>> 24 >= 128) {
                    r += c & 255;
                    g += c >> 8 & 255;
                    b += c >> 16 & 255;
                    n++;
                }
            }
        }
        return n == 0 ? 0 : (int) (r / n) << 16 | (int) (g / n) << 8 | (int) (b / n);
    }
}
