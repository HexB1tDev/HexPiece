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
package com.hexhaki.piece.client.render;

import com.hexhaki.piece.FemaleBody;
import com.hexhaki.piece.client.PieceClient;
import com.hexhaki.piece.client.sword.SwordLayer;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ArmorItem;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * A female player's bust, and her belly while she is carrying, painted with her own skin and folded with her torso as it bends. Not drawn
 * under armour, whose own front has her shape (client/armor/GrandFleetModel, client/armor/PlateBuffers), nor while she is unseen; a pair of
 * wings on her back hides nothing of it.
 */
public final class FigureLayer extends RenderLayer<AbstractClientPlayer, EntityModel<AbstractClientPlayer>> {
    public FigureLayer(RenderLayerParent<AbstractClientPlayer, EntityModel<AbstractClientPlayer>> parent) {
        super(parent);
    }

    @Override
    public void m_6494_(PoseStack pose, MultiBufferSource buffers, int light, AbstractClientPlayer player, float limbSwing, float limbSwingAmount,
                        float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
        try {
            if (!PieceClient.gender(player.m_19879_()).female() || player.m_20145_() || !(this.m_117386_() instanceof PlayerModel<?> model)
                || player.m_6844_(EquipmentSlot.CHEST).m_41720_() instanceof ArmorItem) {
                return;
            }
            float[] body = SwordLayer.bend(player, "body");
            float[] torso = SwordLayer.bend(player, "torso");
            float[] bend = {body[0] + torso[0], body[1] + torso[1]};
            float[] sway = FemaleFigure.sway(player, FemaleBody.PLAYER, partialTick);
            RenderType skin = RenderType.m_110473_(player.m_108560_());
            float swell = com.hexhaki.piece.client.family.FamilyClient.swell(player.m_20148_());
            pose.m_85836_();
            try {
                // the layer was given the upper body's bend, about the middle of a torso that stands straight: it is taken off, and what is on
                // the torso folds with the torso's own box, turned as it may be and with its own bend in it (FemaleFigure.bust)
                SwordLayer.bendAbout(pose, 0.375F, body[0], -body[1]);
                for (int layer = 0; layer < (model.f_103378_.f_104207_ ? 2 : 1); layer++) {
                    FemaleFigure.bust(model.f_102810_, pose, buffers.m_6299_(skin), light, sway, FemaleBody.PLAYER, layer == 1, 0xFFFFFF, bend);
                    FemaleFigure.belly(model.f_102810_, pose, buffers.m_6299_(skin), light, swell, layer == 1, 0xFFFFFF, bend);
                }
            } finally {
                pose.m_85849_();
            }
        } catch (RuntimeException failure) {
            com.hexhaki.piece.Guard.failed(failure, "FigureLayer.drawing");
            // a broken layer never stops the player from being drawn
        }
    }

    /** The bust layer on both player renderers (wide and slim arms) and any other player skin, as they are built. */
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
                    renderer.m_115326_(new FigureLayer(renderer));
                }
            }
        }
    }
}
