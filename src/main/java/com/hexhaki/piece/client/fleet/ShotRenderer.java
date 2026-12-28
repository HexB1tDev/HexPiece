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

import com.hexhaki.piece.fleet.FleetShot;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

/**
 * 4.9.5: a ship gun's shot drawn: a cast-iron ball (a lit sphere, 0.36 blocks across, textures/piece/fleet/shot.png) where it flies.
 */
public class ShotRenderer extends EntityRenderer<FleetShot> {
    static final ResourceLocation TEXTURE = new ResourceLocation("hexhaki", "textures/piece/fleet/shot.png");
    static final float RADIUS = 0.18F;
    static final int SLICES = 10;
    static final int STACKS = 7;

    public ShotRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public void m_7392_(FleetShot shot, float yaw, float partial, PoseStack pose, MultiBufferSource buffers, int light) {
        if (shot.called()) {
            com.hexhaki.piece.client.buster.BusterFx.flying(shot, partial); // a Buster Call's: twice the ball, and fire behind it
            pose.m_85836_();
            pose.m_85841_(2.2F, 2.2F, 2.2F);
            ball(pose, buffers, light);
            pose.m_85849_();
            return;
        }
        ball(pose, buffers, light);
    }

    private static void ball(PoseStack pose, MultiBufferSource buffers, int light) {
        VertexConsumer vc = buffers.m_6299_(RenderType.m_110458_(TEXTURE));
        Matrix4f mat = pose.m_85850_().m_252922_();
        Matrix3f normal = pose.m_85850_().m_252943_();
        for (int i = 0; i < STACKS; i++) {
            double a0 = Math.PI * i / STACKS - Math.PI / 2;
            double a1 = Math.PI * (i + 1) / STACKS - Math.PI / 2;
            for (int j = 0; j < SLICES; j++) {
                double b0 = 2 * Math.PI * j / SLICES;
                double b1 = 2 * Math.PI * (j + 1) / SLICES;
                vertex(vc, mat, normal, a0, b0, (float) j / SLICES, (float) i / STACKS, light);
                vertex(vc, mat, normal, a0, b1, (float) (j + 1) / SLICES, (float) i / STACKS, light);
                vertex(vc, mat, normal, a1, b1, (float) (j + 1) / SLICES, (float) (i + 1) / STACKS, light);
                vertex(vc, mat, normal, a1, b0, (float) j / SLICES, (float) (i + 1) / STACKS, light);
            }
        }
    }

    static void vertex(VertexConsumer vc, Matrix4f mat, Matrix3f normal, double lat, double lon, float u, float v, int light) {
        float nx = (float) (Math.cos(lat) * Math.cos(lon));
        float ny = (float) Math.sin(lat);
        float nz = (float) (Math.cos(lat) * Math.sin(lon));
        vc.m_252986_(mat, nx * RADIUS, ny * RADIUS, nz * RADIUS).m_85950_(1.0F, 1.0F, 1.0F, 1.0F).m_7421_(u, v)
            .m_86008_(OverlayTexture.f_118083_).m_85969_(light).m_252939_(normal, nx, ny, nz).m_5752_();
    }

    @Override
    public ResourceLocation m_5478_(FleetShot shot) {
        return TEXTURE;
    }
}
