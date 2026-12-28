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
package com.hexhaki.piece.client.find;

import com.hexhaki.piece.client.haki.ClashPortrait;
import com.hexhaki.piece.client.sword.SwordLayer;
import com.hexhaki.piece.cosy.DuoProps;
import com.hexhaki.piece.find.CuffArt;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import dev.kosmx.playerAnim.api.firstPerson.FirstPersonMode;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RenderArmEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/**
 * The Seastone Cuffs on whoever is bound (find/CuffArt), a player or one of the sea's fighters: a band on each wrist as the arm is posed and bent
 * this frame, and the chain from one to the other, hung before the trunk. In the first person the band is on the hand the game draws.
 */
public final class CuffLayer<T extends LivingEntity> extends RenderLayer<T, PlayerModel<T>> {
    private static final ResourceLocation WHITE = ResourceLocation.m_214293_("hexhaki", "textures/piece/white.png");
    private static final float PX = 1.0F / 16.0F;

    public CuffLayer(RenderLayerParent<T, PlayerModel<T>> parent) {
        super(parent);
    }

    @Override
    public void m_6494_(PoseStack pose, MultiBufferSource buffers, int light, T body, float limbSwing, float limbSwingAmount, float partialTick,
                        float ageInTicks, float netHeadYaw, float headPitch) {
        double[] on = FindFx.cuffs(body, partialTick);
        if (on == null || body.m_20145_() || ClashPortrait.hiding() || body instanceof AbstractClientPlayer && FirstPersonMode.isFirstPersonPass()) {
            return;
        }
        try {
            draw(pose, buffers, light, body, this.m_117386_(), on);
        } catch (RuntimeException failure) {
            com.hexhaki.piece.Guard.failed(failure, "CuffLayer.drawing");
        }
    }

    private static <T extends LivingEntity> void draw(PoseStack pose, MultiBufferSource buffers, int light, T body, PlayerModel<T> model, double[] on) {
        AbstractClientPlayer player = body instanceof AbstractClientPlayer p ? p : null;
        boolean slim = player == null || "slim".equals(player.m_108564_());
        double open = CuffArt.open(on[0], on[1]);
        double stays = CuffArt.stays(on[1]);
        VertexConsumer out = buffers.m_6299_(RenderType.m_110458_(WHITE));
        pose.m_85836_();
        model.f_102810_.m_104299_(pose);
        Matrix4f trunk = new Matrix4f(pose.m_85850_().m_252922_());
        Matrix3f trunkNormal = new Matrix3f(pose.m_85850_().m_252943_());
        pose.m_85849_();
        Matrix4f home = new Matrix4f(trunk).invert();
        double[][] ends = new double[2][];
        for (int side = 0; side < 2; side++) {
            boolean right = side == 0;
            double half = (slim ? 1.5 : 2.0) * PX;
            double mid = (right ? -1 : 1) * (slim ? 0.5 : 1.0) * PX;
            pose.m_85836_();
            (right ? model.f_102811_ : model.f_102812_).m_104299_(pose);
            if (player != null) {
                float[] forearm = SwordLayer.bend(player, right ? "rightArm" : "leftArm");
                SwordLayer.bendAbout(pose, 0.25F, forearm[0], forearm[1]);
            }
            Matrix4f arm = pose.m_85850_().m_252922_();
            CuffArt.cuff(paint(out, arm, pose.m_85850_().m_252943_(), light), mid, half, right, open, stays);
            double[] at = CuffArt.shackle(mid, half, right);
            Vector3f to = home.transformPosition(arm.transformPosition(new Vector3f((float) at[0], (float) at[1], (float) at[2])));
            ends[side] = new double[] {to.x, to.y, to.z};
            pose.m_85849_();
        }
        float bent = model.f_102810_.f_104203_;
        CuffArt.chain(paint(out, trunk, trunkNormal, light), ends[0], ends[1], model.f_102813_.f_104203_ - bent, model.f_102814_.f_104203_ - bent, stays);
    }

    /** A face of one colour at a time into {@code out}, where {@code at} has it, lit as the body is. */
    private static DuoProps.Paint paint(VertexConsumer out, Matrix4f at, Matrix3f normal, int light) {
        return (rgb, xyz, nx, ny, nz) -> {
            for (int i = 0; i < 4; i++) {
                out.m_252986_(at, (float) xyz[i * 3], (float) xyz[i * 3 + 1], (float) xyz[i * 3 + 2]).m_85950_((rgb >> 16 & 255) / 255.0F, (rgb >> 8 & 255) / 255.0F, (rgb & 255) / 255.0F, 1.0F)
                    .m_7421_(0.5F, 0.5F).m_86008_(OverlayTexture.f_118083_).m_85969_(light).m_252939_(normal, (float) nx, (float) ny, (float) nz).m_5752_();
            }
        };
    }

    /** The own hand in the first person: the band on it, where the game turns that arm. */
    @Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT)
    public static final class Hand {
        private Hand() {
        }

        @SubscribeEvent(priority = EventPriority.HIGHEST)
        public static void cuffedHand(RenderArmEvent event) {
            AbstractClientPlayer player = event.getPlayer();
            double[] on = player == null ? null : FindFx.cuffs(player, Minecraft.m_91087_().m_91296_());
            if (on == null) {
                return;
            }
            boolean right = event.getArm().ordinal() == 1;
            boolean slim = "slim".equals(player.m_108564_());
            PoseStack pose = event.getPoseStack();
            pose.m_85836_();
            try {
                pose.m_252880_((right ? -5.0F : 5.0F) * PX, (slim ? 2.5F : 2.0F) * PX, 0.0F);
                pose.m_252781_(Axis.f_252403_.m_252977_((float) Math.toDegrees(right ? 0.1 : -0.1)));
                CuffArt.cuff(paint(event.getMultiBufferSource().m_6299_(RenderType.m_110458_(WHITE)), pose.m_85850_().m_252922_(), pose.m_85850_().m_252943_(), event.getPackedLight()),
                    (right ? -1 : 1) * (slim ? 0.5 : 1.0) * PX, (slim ? 1.5 : 2.0) * PX, right, CuffArt.open(on[0], on[1]), CuffArt.stays(on[1]));
            } catch (RuntimeException failure) {
                com.hexhaki.piece.Guard.failed(failure, "CuffLayer.hand");
            } finally {
                pose.m_85849_();
            }
        }
    }

    /** The layer on both player renderers, as they are built (client/npc/SeaFighterRenderer adds its own). */
    @Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
    public static final class Registration {
        private Registration() {
        }

        @SubscribeEvent
        @SuppressWarnings({"rawtypes", "unchecked"})
        public static void addLayers(EntityRenderersEvent.AddLayers event) {
            for (String skin : event.getSkins()) {
                LivingEntityRenderer renderer = event.getSkin(skin);
                if (renderer != null) {
                    renderer.m_115326_(new CuffLayer(renderer));
                }
            }
        }
    }
}
