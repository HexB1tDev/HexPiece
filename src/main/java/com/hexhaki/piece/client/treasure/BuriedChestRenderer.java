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
package com.hexhaki.piece.client.treasure;

import com.hexhaki.piece.client.fleet.CrateHookRenderer;
import com.hexhaki.piece.fleet.ChestArt;
import com.hexhaki.piece.treasure.BuriedChest;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

/**
 * 5.4.4: the chest under a treasure map's X (treasure/BuriedChest) drawn: fleet/ChestArt in its fruit's rank (the owner: "legendaries ...
 * golden, or like the mythical being like diamond"), still in the ground, its lid swinging back on its hinge once its finder opens it
 * (BuriedChest.open: fast out of the latch, settling at its stop), its gold or diamond glinting.
 */
public class BuriedChestRenderer extends EntityRenderer<BuriedChest> {
    /** Its half height (blocks): its middle over its foot. */
    static final double MIDDLE = 0.4375;
    private static ResourceLocation texture;
    private final CrateHookRenderer.Writer writer = new CrateHookRenderer.Writer();

    public BuriedChestRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public void m_7392_(BuriedChest chest, float yaw, float partial, PoseStack pose, MultiBufferSource buffers, int light) {
        double t = chest.f_19797_ + partial;
        this.writer.buffer = buffers.m_6299_(RenderType.m_269166_());
        this.writer.matrix = pose.m_85850_().m_252922_();
        ChestArt.chest(this.writer, chest.rank(), ChestArt.rotation(-chest.m_146908_(), 0.0, 0.0), 0.0, MIDDLE, 0.0,
            CrateHookRenderer.brightness(light), t, chest.open(t));
        this.writer.buffer = null;
    }

    @Override
    public ResourceLocation m_5478_(BuriedChest chest) {
        if (texture == null) {
            texture = new ResourceLocation("minecraft", "textures/entity/chest/normal.png");
        }
        return texture;
    }
}
