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

import com.hexhaki.piece.fleet.ChestArt;
import com.hexhaki.piece.fleet.FloatingCrate;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;

/**
 * 5.4.3: a sunk ship's floating chest of provisions (fleet/FloatingCrate) drawn: a chest in its rank's materials (fleet/ChestArt, the
 * fruits' meshes' way: lit quads in Minecraft's debug quads; the owner: "depending on their rarity, the stuff that is inside, they have
 * a different color"), its lid shut, rocking on the swell where it floats (a slow bob and a roll and pitch out of step, each chest its
 * own), a gold or diamond one glinting.
 */
public class CrateRenderer extends EntityRenderer<FloatingCrate> {
    /** Its half height (blocks): its middle over its foot. */
    static final double MIDDLE = 0.4375;
    /** Minecraft's chest's texture (any: the chest is drawn untextured; made on first use, the rocking below is tested without the game). */
    private static ResourceLocation texture;
    private final CrateHookRenderer.Writer writer = new CrateHookRenderer.Writer();

    public CrateRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public void m_7392_(FloatingCrate crate, float yaw, float partial, PoseStack pose, MultiBufferSource buffers, int light) {
        double t = crate.f_19797_ + partial;
        double[] rock = rock(t, crate.m_19879_(), crate.reeling());
        this.writer.buffer = buffers.m_6299_(RenderType.m_269166_());
        this.writer.matrix = pose.m_85850_().m_252922_();
        ChestArt.chest(this.writer, crate.rank(), ChestArt.rotation(-crate.m_146908_(), rock[1], rock[2]), 0.0, rock[0] + MIDDLE, 0.0,
            CrateHookRenderer.brightness(light), t);
        this.writer.buffer = null;
    }

    /**
     * Its rocking at {@code t} ticks: a bob (blocks), a roll and a pitch (degrees), slow and out of step, its phase its own ({@code id});
     * still while it is reeled in.
     */
    public static double[] rock(double t, int id, boolean reeled) {
        if (reeled) {
            return new double[] {0.0, 0.0, 0.0};
        }
        double phase = (id * 0.618034) % 1.0 * Math.PI * 2.0;
        double bob = Math.sin(t * 0.09 + phase) * 0.045;
        double roll = Math.sin(t * 0.07 + phase * 1.3) * 5.0;
        double pitch = Math.sin(t * 0.055 + phase * 0.7 + 1.1) * 3.5;
        return new double[] {bob, roll, pitch};
    }

    @Override
    public ResourceLocation m_5478_(FloatingCrate crate) {
        if (texture == null) {
            texture = new ResourceLocation("minecraft", "textures/entity/chest/normal.png");
        }
        return texture;
    }
}
