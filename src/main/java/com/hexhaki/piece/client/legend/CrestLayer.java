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
package com.hexhaki.piece.client.legend;

import com.hexhaki.piece.client.PieceClient;
import com.hexhaki.piece.client.fx.Glow;
import com.hexhaki.piece.client.fx.Shaders;
import com.hexhaki.piece.client.haki.ClashPortrait;
import com.hexhaki.piece.network.S2CProfile;
import com.mojang.blaze3d.vertex.PoseStack;
import dev.kosmx.playerAnim.api.firstPerson.FirstPersonMode;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.PlayerItemInHandLayer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/**
 * Where a player's head is, frame by frame, for whoever wears an effect about it (legend/Crest): the model's own head as every animation,
 * pose and size has just placed it. It draws nothing: {@link AuraFx} does, at the end of the frame, with everything else that glows. Only
 * in the level's own pass: not in a menu's picture, a shadow map or the first person's body.
 */
public final class CrestLayer extends PlayerItemInHandLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {
    private static final Vector3f NECK = new Vector3f();
    private static final Vector3f CROWN = new Vector3f();
    private static final Vector3f FACE = new Vector3f();
    /** The level's turning this frame (the camera's), or null outside the level's drawing. */
    private static Matrix4f view;

    public CrestLayer(RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> parent) {
        super(parent, null);
    }

    @Override
    public void m_6494_(PoseStack pose, MultiBufferSource buffers, int light, AbstractClientPlayer player, float limbSwing, float limbSwingAmount,
                        float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
        S2CProfile told = PieceClient.seen(player.m_19879_());
        if (told == null || told.head().isEmpty() || view == null || !Glow.on() || player.m_20145_() || ClashPortrait.hiding() || Shaders.shadowPass()
            || FirstPersonMode.isFirstPersonPass()) {
            return;
        }
        pose.m_85836_();
        this.m_117386_().f_102808_.m_104299_(pose);
        Matrix4f at = pose.m_85850_().m_252922_();
        at.transformPosition(NECK.set(0.0F, 0.0F, 0.0F)); // a head is half a block up from the point it turns on, its face toward -z
        at.transformPosition(CROWN.set(0.0F, -0.5F, 0.0F));
        at.transformPosition(FACE.set(0.0F, 0.0F, -0.5F));
        pose.m_85849_();
        AuraFx.head(player.m_19879_(), NECK, CROWN, FACE, view);
    }

    /** The level begins to be drawn: its turning is kept until the particles are done. */
    @Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT)
    public static final class Frame {
        private Frame() {
        }

        @SubscribeEvent(priority = EventPriority.HIGHEST)
        public static void crestFrame(RenderLevelStageEvent event) {
            if (event.getStage() == RenderLevelStageEvent.Stage.AFTER_SKY) {
                view = event.getPoseStack().m_85850_().m_252922_();
            } else if (event.getStage() == RenderLevelStageEvent.Stage.AFTER_PARTICLES) {
                view = null;
            }
        }
    }

    /** The layer on both player renderers (wide and slim arms), as they are built. */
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
                    renderer.m_115326_(new CrestLayer(renderer));
                }
            }
        }
    }
}
