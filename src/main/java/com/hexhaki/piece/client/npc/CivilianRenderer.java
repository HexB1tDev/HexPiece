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
import com.hexhaki.piece.client.render.CurvedBody;
import com.hexhaki.piece.client.render.FemaleFigure;
import com.hexhaki.piece.npc.Civilian;
import com.hexhaki.piece.npc.CivilianRules;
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
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * 4.1.9: a townsperson (npc/Civilian) on the slim-armed player body, in the skin of its look (textures/piece/npc/civilian_<look>.png,
 * tools/npc_skins.py: dressed for its trade), blinking (its own shut eyes over it), a woman with the female body, as the pirates and
 * marines are drawn (SeaFighterRenderer).
 */
public final class CivilianRenderer extends HumanoidMobRenderer<Civilian, PlayerModel<Civilian>> {
    static final ResourceLocation[] SKINS = new ResourceLocation[CivilianRules.LOOKS.length];
    static final ResourceLocation[] CLOSED = new ResourceLocation[CivilianRules.LOOKS.length];
    /** The same people in clothes of their own: married, or with no trade any more (npc/Civilian.plain). */
    static final ResourceLocation[] OWN = new ResourceLocation[CivilianRules.LOOKS.length];

    static {
        for (int i = 0; i < SKINS.length; i++) {
            SKINS[i] = ResourceLocation.m_214293_("hexhaki", "textures/piece/npc/civilian_" + i + ".png");
            if (CivilianRules.trade(i) != com.hexhaki.piece.npc.SeaTalk.Trade.TOWNSFOLK) {
                OWN[i] = ResourceLocation.m_214293_("hexhaki", "textures/piece/npc/civilian_" + i + "_own.png");
            }
            CLOSED[i] = ResourceLocation.m_214293_("hexhaki", "textures/piece/npc/civilian_" + i + "_closed.png");
        }
    }

    public CivilianRenderer(EntityRendererProvider.Context context) {
        super(context, new GestureModel<>(context.m_174023_(ModelLayers.f_171166_), true), 0.5F);
        this.m_115326_(new Blink(this));
        this.m_115326_(new Bust(this));
        this.m_115326_(new SwimWear<>(this));
        this.m_115326_(new BrushLayer<>(this));
        this.m_115326_(new com.hexhaki.piece.client.jewel.JewelLayer.People<>(this)); // what they were given to wear
        this.m_115326_(new GunArms.Layer(this));
    }

    @Override
    public ResourceLocation m_5478_(Civilian civilian) {
        return skin(civilian);
    }

    /** What {@code civilian} goes in now: its trade's clothes, or its own. */
    static ResourceLocation skin(Civilian civilian) {
        int look = Math.floorMod(civilian.look(), SKINS.length);
        return SwimWear.skin(civilian, OWN[look] != null && civilian.plain() ? OWN[look] : SKINS[look], "civilian", look);
    }

    /** At their own size, in their own walk (npc/Build, npc/Walk). */
    @Override
    protected void m_7546_(Civilian civilian, PoseStack pose, float partial) {
        OwnBody.scale(civilian, pose, partial, civilian.gesture(), civilian.gestureStart(), GestureModel.pose == null);
    }

    @Override
    protected void m_7649_(Civilian civilian, Component name, PoseStack pose, MultiBufferSource buffers, int light) {
        super.m_7649_(civilian, name, pose, buffers, light);
        WedTag.over(civilian, pose, line -> super.m_7649_(civilian, line, pose, buffers, light));
    }

    /** 4.7.2: what it says out loud, in a speech bubble over its head (client/npc/Bubbles). */
    @Override
    public void m_7392_(Civilian civilian, float yaw, float partial, com.mojang.blaze3d.vertex.PoseStack pose,
                        net.minecraft.client.renderer.MultiBufferSource buffers, int light) {
        SwimWear.towel(civilian, partial, pose, buffers, light);
        if (!com.hexhaki.piece.client.cosy.SoloFx.draws(civilian, partial, pose, buffers, light)
            && !com.hexhaki.piece.client.cosy.KneelFx.draws(civilian, partial, pose, buffers, light)) {
            this.posed(civilian, yaw, partial, pose, buffers, light);
        } else if (this.m_6512_(civilian)) {
            this.m_7649_(civilian, civilian.m_5446_(), pose, buffers, light);
        }
        Bubbles.draw(civilian, partial, pose, buffers, light);
    }

    /**
     * 4.7.3: its gesture (a kiss, a hug: server/RomanceActs), posed as a pirate's or a marine's is (SeaFighterRenderer.drawn: npc/GesturePose,
     * the whole body turned, leaned and lifted about the hips, the limbs by the model).
     */
    void posed(Civilian civilian, float yaw, float partial, com.mojang.blaze3d.vertex.PoseStack pose,
               net.minecraft.client.renderer.MultiBufferSource buffers, int light) {
        GestureModel.pose = GestureModel.of(civilian, civilian.gesture(), civilian.gestureStart(), partial);
        if (civilian.gesture() == com.hexhaki.piece.npc.Gesture.NONE) {
            float[][] armed = GunArms.pose(civilian, partial);
            GestureModel.pose = armed != null ? armed : GestureModel.pose;
        }
        float[][] limp = com.hexhaki.piece.client.fx.Tumbles.limp(civilian, partial);
        GestureModel.pose = limp != null ? limp : GestureModel.pose; // down and stunned: its limbs as they fell
        pose.m_85836_();
        try {
            if (GestureModel.pose != null) {
                GestureModel.turn(pose, GestureModel.pose, civilian, partial);
            }
            super.m_7392_(civilian, yaw, partial, pose, buffers, light);
        } finally {
            GestureModel.pose = null;
            pose.m_85849_();
        }
    }

    static final class Blink extends RenderLayer<Civilian, PlayerModel<Civilian>> {
        Blink(RenderLayerParent<Civilian, PlayerModel<Civilian>> parent) {
            super(parent);
        }

        @Override
        public void m_6494_(PoseStack pose, MultiBufferSource buffers, int light, Civilian civilian, float limbSwing, float limbSwingAmount,
                            float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
            if (civilian.m_20145_() || !civilian.m_5803_() && !com.hexhaki.piece.client.fx.Tumbles.out(civilian.m_19879_(), partialTick) && !GunArms.shut(civilian) && !KissFx.shut(civilian.gesture(),
                ((civilian.m_9236_().m_46467_() - civilian.gestureStart()) & 0x3FFFFFFF) + partialTick) && !com.hexhaki.piece.npc.Blinks.shut(civilian.m_19879_() * 31 + 7, ageInTicks)) {
                return;
            }
            try {
                ResourceLocation shut = CLOSED[Math.floorMod(civilian.look(), CLOSED.length)];
                this.m_117386_().m_7695_(pose, buffers.m_6299_(CurvedBody.own(RenderType.m_110473_(shut))), light, OverlayTexture.f_118083_, 1.0F, 1.0F, 1.0F, 1.0F);
            } catch (RuntimeException failure) {
                com.hexhaki.piece.Guard.failed(failure, "CivilianRenderer.drawing");
                // a broken layer never stops the townsperson from being drawn
            }
        }
    }

    static final class Bust extends RenderLayer<Civilian, PlayerModel<Civilian>> {
        Bust(RenderLayerParent<Civilian, PlayerModel<Civilian>> parent) {
            super(parent);
        }

        @Override
        public void m_6494_(PoseStack pose, MultiBufferSource buffers, int light, Civilian civilian, float limbSwing, float limbSwingAmount,
                            float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
            if (!civilian.female() || civilian.m_20145_()) {
                return;
            }
            try {
                float near = CurvedBody.near(civilian);
                if (near <= 0.0F) {
                    return; // too far off for it to be seen
                }
                float size = OwnBody.of(civilian).build().chest() * near;
                float[] sway = FemaleFigure.sway(civilian, size, partialTick);
                RenderType skin = RenderType.m_110473_(skin(civilian));
                FemaleFigure.bust(this.m_117386_().f_102810_, pose, buffers.m_6299_(skin), light, sway, size, false);
                FemaleFigure.bust(this.m_117386_().f_102810_, pose, buffers.m_6299_(skin), light, sway, size, true);
                // 4.2.0: carrying, her belly (HexGhoul's)
                float swell = com.hexhaki.piece.client.family.FamilyClient.swell(civilian.m_20148_());
                FemaleFigure.belly(this.m_117386_().f_102810_, pose, buffers.m_6299_(skin), light, swell, false);
                FemaleFigure.belly(this.m_117386_().f_102810_, pose, buffers.m_6299_(skin), light, swell, true);
            } catch (RuntimeException failure) {
                com.hexhaki.piece.Guard.failed(failure, "CivilianRenderer.drawing");
                // a broken layer never stops the townsperson from being drawn
            }
        }
    }

    @Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
    public static final class CivilianRegistration {
        private CivilianRegistration() {
        }

        @SubscribeEvent
        public static void civilianRenderers(EntityRenderersEvent.RegisterRenderers event) {
            event.registerEntityRenderer(PieceEntities.CIVILIAN.get(), CivilianRenderer::new);
        }
    }
}
