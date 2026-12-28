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
package com.hexhaki.piece.client.armor;

import com.hexhaki.piece.FemaleBody;
import com.hexhaki.piece.client.PieceClient;
import com.hexhaki.piece.client.render.Bulk;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.resources.model.ModelManager;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.util.ObfuscationReflectionHelper;

/**
 * Worn armour follows the body it is worn on, in every pose and every animation.
 *
 * <p>Bending: worn armour is the game's own armour layer, drawn exactly as PlayerAnimator and bendy-lib draw it for every other
 * animation mod. The armour models take the body's whole pose when the layer copies the player's model onto them (bendy-lib copies each
 * limb's elbow or knee fold with it), and PlayerAnimator turns their arms and head with the torso's bend inside the armour model itself,
 * because it marks the armour layer as no upper part (its ArmorFeatureRendererMixin, on HumanoidArmorLayer's constructor). This layer
 * IS a HumanoidArmorLayer, built through that same constructor, so PlayerAnimator marks it the same way and the torso's bend is applied
 * once, never twice: a plain layer wrapped round the armour layer would count as an upper part, the whole armour layer would be turned
 * by the torso's bend before the armour models turned their own upper parts again (the arms and the helmet twice, the trousers and
 * boots once), and the body would show through the armour in every bent pose.
 *
 * <p>Hidden limbs: a part of the player that a power leaves out of the frame (the Jiki eater's right arm under the magnet arm, the Suna
 * eater's legs turned to sand, a body scattered into sand, any power that takes a limb's place) takes its armour with it. The armour
 * layer sets which of its own parts it draws every time it draws, whatever the body hides, so just before it draws, its models' parts
 * are left out where the body's own part is hidden (skipDraw, which the layer never touches), and put back as they were after it. Armour
 * drawn on a model of its own reads the same flags from the layer's model it is handed (client/armor/GrandFleetModel, the Grand Fleet's
 * cloth).
 */
public final class ArmourFollowsBody<T extends LivingEntity, M extends HumanoidModel<T>, A extends HumanoidModel<T>>
    extends HumanoidArmorLayer<T, M, A> {
    private final List<HumanoidModel<?>> models = new ArrayList<>();
    private final List<ModelPart> left = new ArrayList<>();
    private final List<Boolean> was = new ArrayList<>();

    ArmourFollowsBody(RenderLayerParent<T, M> parent, A inner, A outer, ModelManager manager) {
        super(parent, inner, outer, manager);
        this.models.add(inner);
        this.models.add(outer);
    }

    /** The armour model's parts worn over each of the body's own: the head (the helmet's head and hat), the body, the arms, the legs. */
    private static ModelPart[][] worn(HumanoidModel<?> m) {
        return new ModelPart[][] {{m.f_102808_, m.f_102809_}, {m.f_102810_}, {m.f_102811_}, {m.f_102812_}, {m.f_102813_}, {m.f_102814_}};
    }

    @Override
    public void m_6494_(PoseStack pose, MultiBufferSource buffers, int light, T entity, float limbSwing, float limbSwingAmount, float partial,
                        float age, float headYaw, float headPitch) {
        M body = this.m_117386_();
        ModelPart[] own = {body.f_102808_, body.f_102810_, body.f_102811_, body.f_102812_, body.f_102813_, body.f_102814_};
        boolean hidden = false;
        for (ModelPart part : own) {
            hidden |= !part.f_104207_;
        }
        if (hidden) {
            for (HumanoidModel<?> model : this.models) {
                ModelPart[][] worn = worn(model);
                for (int i = 0; i < own.length; i++) {
                    if (own[i].f_104207_) {
                        continue;
                    }
                    for (ModelPart part : worn[i]) {
                        this.left.add(part);
                        this.was.add(part.f_233556_);
                        part.f_233556_ = true;
                    }
                }
            }
        }
        try {
            super.m_6494_(pose, shaped(pose, buffers, entity), light, entity, limbSwing, limbSwingAmount, partial, age, headYaw, headPitch);
        } finally {
            for (int i = this.left.size() - 1; i >= 0; i--) {
                this.left.get(i).f_233556_ = this.was.get(i);
            }
            this.left.clear();
            this.was.clear();
        }
    }

    /** What the armour is drawn into: {@code buffers}, or for a woman in a plain chestplate those that bring its front into her shape. */
    private static MultiBufferSource shaped(PoseStack pose, MultiBufferSource buffers, LivingEntity wearer) {
        if (!(wearer instanceof AbstractClientPlayer player) || !PieceClient.gender(player.m_19879_()).female()
            || !PlateBuffers.shaped(player.m_6844_(EquipmentSlot.CHEST))) {
            return buffers;
        }
        float[] m = new float[12];
        Bulk.read(pose.m_85850_(), m, new float[9]);
        return new PlateBuffers(buffers, FemaleBody.PLAYER, Math.sqrt(m[2] * m[2] + m[6] * m[6] + m[10] * m[10]) / 16.0);
    }

    /**
     * Each player renderer's own armour layer (the game's, exactly that class) replaced in its place among the layers by this one, built
     * on the same two armour models (the inner one for the trousers, the outer one for the rest).
     */
    @SuppressWarnings({"rawtypes", "unchecked"})
    static void replace(LivingEntityRenderer renderer, ModelManager manager) {
        try {
            List layers = ObfuscationReflectionHelper.getPrivateValue(LivingEntityRenderer.class, renderer, "f_115291_");
            if (layers == null || manager == null) {
                return;
            }
            for (int i = 0; i < layers.size(); i++) {
                if (layers.get(i) == null || layers.get(i).getClass() != HumanoidArmorLayer.class) {
                    continue;
                }
                HumanoidArmorLayer layer = (HumanoidArmorLayer) layers.get(i);
                Object inner = ObfuscationReflectionHelper.getPrivateValue(HumanoidArmorLayer.class, layer, "f_117071_");
                Object outer = ObfuscationReflectionHelper.getPrivateValue(HumanoidArmorLayer.class, layer, "f_117072_");
                if (inner instanceof HumanoidModel<?> in && outer instanceof HumanoidModel<?> out) {
                    layers.set(i, new ArmourFollowsBody(renderer, in, out, manager));
                }
            }
        } catch (RuntimeException unreadable) {
            // a renderer whose layers cannot be read keeps its armour layer as it is
        }
    }

    /** Both player renderers (wide and slim arms), as they are built. */
    @Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
    public static final class Registration {
        private Registration() {
        }

        @SubscribeEvent
        @SuppressWarnings("rawtypes")
        public static void addLayers(EntityRenderersEvent.AddLayers event) {
            ModelManager manager = event.getContext().m_266367_();
            for (String skin : event.getSkins()) {
                LivingEntityRenderer renderer = event.getSkin(skin);
                if (renderer != null) {
                    replace(renderer, manager);
                }
            }
        }
    }
}
