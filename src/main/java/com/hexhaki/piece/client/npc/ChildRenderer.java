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
package com.hexhaki.piece.client.npc;

import com.hexhaki.piece.PieceEntities;
import com.hexhaki.piece.family.ChildRules;
import com.hexhaki.piece.npc.Child;
import com.hexhaki.piece.npc.Stature;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * 4.2.0: a player's child (npc/Child) on the player body, in its skin (textures/piece/npc/child_<look>.png, HexGhoul's own children's
 * skins: 0 to 5 daughters, 6 to 11 sons), blinking (its shut eyes over it), as big as it has grown (family/ChildRules.size: a toddler
 * under half a player's height, grown nearly a player's), smoothly from day to day.
 */
public final class ChildRenderer extends HumanoidMobRenderer<Child, PlayerModel<Child>> {
    static final ResourceLocation[] SKINS = new ResourceLocation[Child.LOOKS];
    static final ResourceLocation[] CLOSED = new ResourceLocation[Child.LOOKS];

    static {
        for (int i = 0; i < SKINS.length; i++) {
            SKINS[i] = ResourceLocation.m_214293_("hexhaki", "textures/piece/npc/child_" + i + ".png");
            CLOSED[i] = ResourceLocation.m_214293_("hexhaki", "textures/piece/npc/child_" + i + "_closed.png");
        }
    }

    public ChildRenderer(EntityRendererProvider.Context context) {
        super(context, new GestureModel<>(context.m_174023_(ModelLayers.f_171162_), false), 0.3F);
        this.m_115326_(new Blink(this));
        this.m_115326_(new BrushLayer<>(this));
    }

    @Override
    public ResourceLocation m_5478_(Child child) {
        return SKINS[Math.floorMod(child.look(), SKINS.length)];
    }

    /** Drawn as big as it has grown. */
    @Override
    public void m_7392_(Child child, float yaw, float partial, PoseStack pose, MultiBufferSource buffers, int light) {
        float size = ChildRules.size(child.days()) * Stature.height(child.female()); // grown, as big as its own people (npc/Stature)
        pose.m_85836_();
        pose.m_85841_(size, size, size);
        GestureModel.pose = GestureModel.of(child, child.gesture(), child.gestureStart(), partial);
        try {
            if (GestureModel.pose != null) {
                GestureModel.turn(pose, GestureModel.pose, child, partial); // what it makes of a power it sees (server/PowerTalk)
            }
            super.m_7392_(child, yaw, partial, pose, buffers, light);
        } finally {
            GestureModel.pose = null;
            pose.m_85849_();
        }
        Bubbles.draw(child, partial, pose, buffers, light); // 4.7.2: what it says out loud
    }

    static final class Blink extends RenderLayer<Child, PlayerModel<Child>> {
        Blink(RenderLayerParent<Child, PlayerModel<Child>> parent) {
            super(parent);
        }

        @Override
        public void m_6494_(PoseStack pose, MultiBufferSource buffers, int light, Child child, float limbSwing, float limbSwingAmount,
                            float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
            if (child.m_20145_() || !child.m_5803_() && !com.hexhaki.piece.npc.Blinks.shut(child.m_19879_() * 31 + 11, ageInTicks)) {
                return;
            }
            try {
                ResourceLocation shut = CLOSED[Math.floorMod(child.look(), CLOSED.length)];
                this.m_117386_().m_7695_(pose, buffers.m_6299_(RenderType.m_110473_(shut)), light, OverlayTexture.f_118083_, 1.0F, 1.0F, 1.0F, 1.0F);
            } catch (RuntimeException failure) {
                // a broken layer never stops the child from being drawn
            }
        }
    }

    @Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
    public static final class ChildRegistration {
        private ChildRegistration() {
        }

        @SubscribeEvent
        public static void childRenderers(EntityRenderersEvent.RegisterRenderers event) {
            event.registerEntityRenderer(PieceEntities.CHILD.get(), ChildRenderer::new);
        }
    }
}
