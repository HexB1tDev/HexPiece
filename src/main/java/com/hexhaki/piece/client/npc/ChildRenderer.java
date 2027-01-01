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
import com.hexhaki.piece.client.cosy.CarryFx;
import com.hexhaki.piece.family.ChildPose;
import com.hexhaki.piece.family.ChildRules;
import com.hexhaki.piece.fleet.Decks;
import com.hexhaki.piece.npc.Child;
import com.hexhaki.piece.npc.Stature;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Pose;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * A player's child (npc/Child) on the player body made as it has grown (client/npc/ChildModel), in its skin (textures/piece/npc/
 * child_<look>.png: 0 to 5 daughters, 6 to 11 sons), blinking (its shut eyes over it), as tall as family/ChildRules.height has it, smoothly
 * from day to day. A baby sits where it is, lies in its bed, or is put where its parent's arms have it (client/cosy/CarryFx).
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
        super(context, new ChildModel(context.m_174023_(ModelLayers.f_171162_), false), 0.3F);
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
        ChildModel model = (ChildModel) this.f_115290_;
        CarryFx.Held held = CarryFx.held(child, partial);
        boolean asleep = child.m_5803_();
        model.limbs = ChildRules.limbs(child.days());
        model.size = size;
        model.does = held != null ? ChildModel.Does.HELD : asleep ? ChildModel.Does.LIES : child.age().walks() ? ChildModel.Does.STANDS : ChildModel.Does.SITS;
        model.mood = held != null ? (float) held.rock() : model.does == ChildModel.Does.SITS ? child.reaching(partial) : 0.0F;
        this.f_114477_ = held != null ? 0.0F : 0.3F * size * (0.5F + 0.5F * model.limbs);
        pose.m_85836_();
        if (held != null) {
            // where its parent's arms are now, whatever lag its own place has
            pose.m_85837_(held.x(), held.y(), held.z());
            float faces = held.yaw();
            child.f_20883_ = child.f_20884_ = child.f_20885_ = child.f_20886_ = faces;
            pose.m_252781_(Axis.f_252436_.m_252977_(-faces));
            pose.m_252781_(Axis.f_252403_.m_252977_(held.roll()));
            pose.m_252781_(Axis.f_252529_.m_252977_(held.lean()));
            pose.m_252781_(Axis.f_252436_.m_252977_(faces));
        } else if (asleep) {
            lie(pose, child, size);
        } else if (model.does == ChildModel.Does.STANDS && model.limbs < 1.0F) {
            // a toddler's roll from foot to foot
            float go = Math.min(1.0F, child.f_267362_.m_267711_(partial));
            float stride = 1.0F / Math.max(0.2F, model.limbs * size);
            double roll = ChildPose.waddles(child.f_267362_.m_267590_(partial) * stride, go, ChildPose.little(model.limbs), new float[ChildPose.PARTS
                * ChildPose.CHANNELS]);
            float faces = child.f_20884_ + (float) Math.IEEEremainder(child.f_20883_ - child.f_20884_, 360.0) * partial;
            pose.m_252781_(Axis.f_252436_.m_252977_(-faces));
            pose.m_252781_(Axis.f_252403_.m_252977_((float) Math.toDegrees(roll)));
            pose.m_252781_(Axis.f_252436_.m_252977_(faces));
        }
        if (model.does == ChildModel.Does.SITS || held != null) {
            pose.m_85837_(0.0, -ChildPose.seat(model.limbs) * size, 0.0); // sat down, its legs before it
        }
        pose.m_85841_(size, size, size);
        GestureModel.pose = GestureModel.of(child, child.gesture(), child.gestureStart(), partial);
        float[][] limp = model.does == ChildModel.Does.STANDS ? com.hexhaki.piece.client.fx.Tumbles.limp(child, partial) : null;
        GestureModel.pose = limp != null ? limp : GestureModel.pose; // down and stunned: its limbs as they fell
        try {
            if (GestureModel.pose != null) {
                if (GestureModel.pose[0][1] < 0.0F) {
                    GestureModel.pose[0][1] *= model.limbs; // let down no further than its own legs are long
                }
                GestureModel.turn(pose, GestureModel.pose, child, partial); // what it makes of a power it sees (server/PowerTalk)
            }
            super.m_7392_(child, yaw, partial, pose, buffers, light);
        } finally {
            GestureModel.pose = null;
            pose.m_85849_();
        }
        if (held == null) {
            Bubbles.draw(child, partial, pose, buffers, light); // what it says out loud (held: client/cosy/CarryFx)
        }
    }

    /** In bed, whatever its height: the top of its head on the pillow (Minecraft lays a sleeper out by the height of its eyes). */
    private static void lie(PoseStack pose, Child child, float size) {
        double x;
        double z;
        if (Decks.sleepsAboard(child)) {
            double lies = Math.toRadians(child.f_20883_); // (as mixin/client/SleepAboardMixin has it)
            x = -Math.cos(lies);
            z = Math.sin(lies);
        } else {
            Direction way = child.m_21259_();
            if (way == null || way.m_122429_() == 0 && way.m_122431_() == 0) {
                return;
            }
            x = way.m_122429_();
            z = way.m_122431_();
        }
        double tall = ChildRules.height(child.days()) * Stature.height(child.female());
        double by = tall - PILLOW - (child.m_20236_(Pose.STANDING) - 0.1) * size;
        pose.m_85837_(-x * by, -ChildPose.sinks(ChildRules.limbs(child.days())) * size, -z * by);
    }

    /** How far beyond the middle of a bed's head end the top of a sleeper's head is (blocks). */
    static final double PILLOW = 0.40;

    static final class Blink extends RenderLayer<Child, PlayerModel<Child>> {
        Blink(RenderLayerParent<Child, PlayerModel<Child>> parent) {
            super(parent);
        }

        @Override
        public void m_6494_(PoseStack pose, MultiBufferSource buffers, int light, Child child, float limbSwing, float limbSwingAmount,
                            float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
            if (child.m_20145_() || !child.m_5803_() && !com.hexhaki.piece.client.fx.Tumbles.out(child.m_19879_(), partialTick)
                && !com.hexhaki.piece.npc.Blinks.shut(child.m_19879_() * 31 + 11, ageInTicks)) {
                return;
            }
            try {
                ResourceLocation shut = CLOSED[Math.floorMod(child.look(), CLOSED.length)];
                this.m_117386_().m_7695_(pose, buffers.m_6299_(RenderType.m_110473_(shut)), light, OverlayTexture.f_118083_, 1.0F, 1.0F, 1.0F, 1.0F);
            } catch (RuntimeException failure) {
                com.hexhaki.piece.Guard.failed(failure, "ChildRenderer.drawing");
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
