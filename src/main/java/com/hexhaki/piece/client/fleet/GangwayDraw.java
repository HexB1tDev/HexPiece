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

import com.hexhaki.piece.fleet.FleetShip;
import com.hexhaki.piece.landing.Gangway;
import com.hexhaki.piece.landing.GangwayArt;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

/** A warship's gangway in the game (landing/GangwayArt), in her frame but not rocking with her: its foot stands on the ground. */
final class GangwayDraw {
    /** Minecraft's own spruce planks. */
    private static final ResourceLocation WOOD = new ResourceLocation("minecraft", "textures/block/spruce_planks.png");

    private GangwayDraw() {
    }

    static void draw(FleetShip ship, PoseStack pose, MultiBufferSource buffers, int light, float partial) {
        double down = ship.gangwayDown(partial);
        Gangway gangway = down < 0.0 ? null : ship.gangway();
        if (gangway == null) {
            return;
        }
        VertexConsumer out = buffers.m_6299_(RenderType.m_110458_(WOOD));
        Matrix4f at = pose.m_85850_().m_252922_();
        Matrix3f turn = pose.m_85850_().m_252943_();
        for (GangwayArt.Face face : GangwayArt.faces(gangway, down)) {
            int c = face.colour();
            for (float[] p : face.corners()) {
                out.m_252986_(at, p[0], p[1], p[2]).m_6122_(c >> 16 & 255, c >> 8 & 255, c & 255, 255).m_7421_(p[3], p[4])
                    .m_86008_(OverlayTexture.f_118083_).m_85969_(light).m_252939_(turn, face.nx(), face.ny(), face.nz()).m_5752_();
            }
        }
    }
}
