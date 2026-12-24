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
package com.hexhaki.piece.client.siege;

import com.hexhaki.piece.client.fleet.CrateHookRenderer;
import com.hexhaki.piece.siege.FlagArt;
import com.hexhaki.piece.siege.IslandFlag;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

/** The flag over an island (siege/IslandFlag) drawn as siege/FlagArt has it, in the world's light. */
public final class IslandFlagRenderer extends EntityRenderer<IslandFlag> {
    private static ResourceLocation texture;
    private final CrateHookRenderer.Writer writer = new CrateHookRenderer.Writer();

    public IslandFlagRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public void m_7392_(IslandFlag flag, float yaw, float partial, PoseStack pose, MultiBufferSource buffers, int light) {
        this.writer.buffer = buffers.m_6299_(RenderType.m_269166_());
        this.writer.matrix = pose.m_85850_().m_252922_();
        FlagArt.flag(this.writer, flag.cells(), flag.drawn(partial), flag.m_146908_(), CrateHookRenderer.brightness(light), flag.f_19797_ + partial);
        this.writer.buffer = null;
    }

    @Override
    public ResourceLocation m_5478_(IslandFlag flag) {
        if (texture == null) {
            texture = new ResourceLocation("minecraft", "textures/entity/chest/normal.png"); // it is drawn untextured
        }
        return texture;
    }
}
