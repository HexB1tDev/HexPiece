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

    static {
        for (int i = 0; i < SKINS.length; i++) {
            SKINS[i] = ResourceLocation.m_214293_("hexhaki", "textures/piece/npc/civilian_" + i + ".png");
            CLOSED[i] = ResourceLocation.m_214293_("hexhaki", "textures/piece/npc/civilian_" + i + "_closed.png");
        }
    }

    public CivilianRenderer(EntityRendererProvider.Context context) {
        super(context, new Model(context.m_174023_(ModelLayers.f_171166_), true), 0.5F);
        this.m_115326_(new Blink(this));
        this.m_115326_(new Bust(this));
    }

    @Override
    public ResourceLocation m_5478_(Civilian civilian) {
        return SKINS[Math.floorMod(civilian.look(), SKINS.length)];
    }

    /** 4.7.2: what it says out loud, in a speech bubble over its head (client/npc/Bubbles). */
    @Override
    public void m_7392_(Civilian civilian, float yaw, float partial, com.mojang.blaze3d.vertex.PoseStack pose,
                        net.minecraft.client.renderer.MultiBufferSource buffers, int light) {
        this.posed(civilian, yaw, partial, pose, buffers, light);
        Bubbles.draw(civilian, partial, pose, buffers, light);
    }

    /**
     * 4.7.3: its gesture (a kiss, a hug: server/RomanceActs), posed as a pirate's or a marine's is (SeaFighterRenderer.drawn: npc/GesturePose,
     * the whole body turned, leaned and lifted about the hips, the limbs by the model).
     */
    void posed(Civilian civilian, float yaw, float partial, com.mojang.blaze3d.vertex.PoseStack pose,
               net.minecraft.client.renderer.MultiBufferSource buffers, int light) {
        com.hexhaki.piece.npc.Gesture gesture = civilian.gesture();
        float age = gesture == com.hexhaki.piece.npc.Gesture.NONE ? -1.0F
            : (float) ((civilian.m_9236_().m_46467_() - civilian.gestureStart()) & 0x3FFFFFFF) + partial;
        if (age < 0.0F || age > gesture.ticks) {
            Model.pose = null;
            super.m_7392_(civilian, yaw, partial, pose, buffers, light);
            return;
        }
        float[][] p = com.hexhaki.piece.npc.GesturePose.pose(gesture, age);
        float[] body = p[0].clone();
        for (int channel = 0; channel < StylePoser.WEIGHT; channel++) {
            body[channel] *= p[0][StylePoser.WEIGHT];
        }
        float bodyYaw = civilian.f_20884_ + (civilian.f_20883_ - civilian.f_20884_) * partial;
        pose.m_85836_();
        pose.m_252781_(com.mojang.math.Axis.f_252436_.m_252977_(-bodyYaw));
        pose.m_252880_(-body[0], body[1], -body[2]);
        pose.m_252880_(0.0F, 0.7F, 0.0F);
        pose.m_252781_(com.mojang.math.Axis.f_252403_.m_252977_(-body[5]));
        pose.m_252781_(com.mojang.math.Axis.f_252436_.m_252977_(body[4]));
        pose.m_252781_(com.mojang.math.Axis.f_252529_.m_252977_(-body[3] + body[6] * 0.5F));
        pose.m_252880_(0.0F, -0.7F, 0.0F);
        pose.m_252781_(com.mojang.math.Axis.f_252436_.m_252977_(bodyYaw));
        Model.pose = p;
        try {
            super.m_7392_(civilian, yaw, partial, pose, buffers, light);
        } finally {
            Model.pose = null;
            pose.m_85849_();
        }
    }

    /** 4.7.3: the slim body, posed by its gesture as SeaFighterRenderer.Model poses a fighter's. */
    static final class Model extends PlayerModel<Civilian> {
        /** The pose of the townsperson drawn now (the render thread's alone), or null. */
        static float[][] pose;

        Model(net.minecraft.client.model.geom.ModelPart root, boolean slim) {
            super(root, slim);
        }

        @Override
        public void m_6973_(Civilian civilian, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
            super.m_6973_(civilian, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
            float[][] p = pose;
            if (p == null) {
                return;
            }
            float rad = (float) (Math.PI / 180.0);
            float headWeight = p[1][StylePoser.WEIGHT];
            this.f_102808_.f_104203_ += (p[1][3] * rad + headPitch * rad * 0.3F - this.f_102808_.f_104203_) * headWeight;
            this.f_102808_.f_104204_ += (p[1][4] * rad + netHeadYaw * rad * 0.3F - this.f_102808_.f_104204_) * headWeight;
            this.f_102808_.f_104205_ += (p[1][5] * rad - this.f_102808_.f_104205_) * headWeight;
            SeaFighterRenderer.Model.apply(this.f_102811_, p[2], 0.45F);
            SeaFighterRenderer.Model.apply(this.f_102812_, p[3], 0.45F);
            SeaFighterRenderer.Model.apply(this.f_102813_, p[4], 0.45F);
            SeaFighterRenderer.Model.apply(this.f_102814_, p[5], 0.45F);
            this.f_102809_.m_104315_(this.f_102808_);
            this.f_103375_.m_104315_(this.f_102811_);
            this.f_103374_.m_104315_(this.f_102812_);
            this.f_103377_.m_104315_(this.f_102813_);
            this.f_103376_.m_104315_(this.f_102814_);
        }
    }

    static final class Blink extends RenderLayer<Civilian, PlayerModel<Civilian>> {
        Blink(RenderLayerParent<Civilian, PlayerModel<Civilian>> parent) {
            super(parent);
        }

        @Override
        public void m_6494_(PoseStack pose, MultiBufferSource buffers, int light, Civilian civilian, float limbSwing, float limbSwingAmount,
                            float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
            if (civilian.m_20145_() || !civilian.m_5803_() && !KissFx.shut(civilian.gesture(),
                ((civilian.m_9236_().m_46467_() - civilian.gestureStart()) & 0x3FFFFFFF) + partialTick) && !com.hexhaki.piece.npc.Blinks.shut(civilian.m_19879_() * 31 + 7, ageInTicks)) {
                return;
            }
            try {
                ResourceLocation shut = CLOSED[Math.floorMod(civilian.look(), CLOSED.length)];
                this.m_117386_().m_7695_(pose, buffers.m_6299_(RenderType.m_110473_(shut)), light, OverlayTexture.f_118083_, 1.0F, 1.0F, 1.0F, 1.0F);
            } catch (RuntimeException failure) {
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
                double y = civilian.f_19791_ + (civilian.m_20186_() - civilian.f_19791_) * partialTick;
                float bounce = FemaleFigure.jiggle(civilian.m_19879_(), y, ageInTicks);
                RenderType skin = RenderType.m_110473_(SKINS[Math.floorMod(civilian.look(), SKINS.length)]);
                FemaleFigure.bust(this.m_117386_().f_102810_, pose, buffers.m_6299_(skin), light, bounce, false);
                FemaleFigure.bust(this.m_117386_().f_102810_, pose, buffers.m_6299_(skin), light, bounce, true);
                // 4.2.0: carrying, her belly (HexGhoul's)
                float swell = com.hexhaki.piece.client.family.FamilyClient.swell(civilian.m_20148_());
                FemaleFigure.belly(this.m_117386_().f_102810_, pose, buffers.m_6299_(skin), light, swell, false);
                FemaleFigure.belly(this.m_117386_().f_102810_, pose, buffers.m_6299_(skin), light, swell, true);
            } catch (RuntimeException failure) {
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
