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
package com.hexhaki.piece.client.fleet;

import com.hexhaki.piece.fleet.WhirlArt;
import com.hexhaki.piece.fleet.Whirlpool;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

/**
 * A whirlpool (fleet/Whirlpool) drawn: fleet/WhirlArt's opaque mesh in Minecraft's debug quads (the fruits' effects' way), at the sea's
 * surface where it stands, as strong as its age makes it, darkened with the sky (night, rain and thunder) unless a light is near.
 */
public class WhirlpoolRenderer extends EntityRenderer<Whirlpool> {
    /** Any texture (the whirlpool is drawn untextured; made on first use). */
    private static ResourceLocation texture;
    private final CrateHookRenderer.Writer writer = new CrateHookRenderer.Writer();

    public WhirlpoolRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public void m_7392_(Whirlpool whirlpool, float yaw, float partial, PoseStack pose, MultiBufferSource buffers, int light) {
        double strength = whirlpool.strength(partial);
        if (strength <= 0.01) {
            return;
        }
        this.writer.buffer = buffers.m_6299_(RenderType.m_269166_());
        this.writer.matrix = pose.m_85850_().m_252922_();
        WhirlArt.draw(this.writer, 0.0, 0.0, 0.0, strength, whirlpool.age + partial, whirlpool.turn(), whirlpool.seed(),
            light(whirlpool, light, partial));
        this.writer.buffer = null;
    }

    /** How lit it is (0 to 1): the sky's light as the sky is now (dark at night and under a storm), or a light's near it. */
    static double light(Whirlpool whirlpool, int packed, float partial) {
        double block = (packed >> 4 & 15) / 15.0;
        double sky = (packed >> 20 & 15) / 15.0;
        if (whirlpool.m_9236_() instanceof ClientLevel level) {
            sky *= Math.max(0.2, Math.min(1.0, level.m_104805_(partial)));
        }
        return 0.25 + 0.75 * Math.max(block, sky);
    }

    @Override
    public ResourceLocation m_5478_(Whirlpool whirlpool) {
        if (texture == null) {
            texture = new ResourceLocation("minecraft", "textures/misc/underwater.png");
        }
        return texture;
    }
}
