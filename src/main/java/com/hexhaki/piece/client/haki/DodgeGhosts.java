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
package com.hexhaki.piece.client.haki;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/**
 * The images a dodge leaves along its way: the body as it was drawn a moment ago, in its own skin, pale and gone within half a second. A
 * layer on the players' renderers takes them down while DodgeFx has the player on its way (the pose, bends and all, as the model gives it
 * to its buffer), turned back out of the view into the world; they are drawn once the level's entities are. Colour only, never depth, so
 * nothing behind one goes missing.
 */
@Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT)
public final class DodgeGhosts extends RenderLayer<AbstractClientPlayer, EntityModel<AbstractClientPlayer>> {
    /** How long one lasts, how far apart they are left (ticks), and how strong it is as it is left. */
    static final float LIFE = 9.0F;
    static final double APART = 1.6;
    static final float STRENGTH = 0.42F;
    /** The most there are at once. */
    static final int MOST = 40;
    private static final int STRIDE = ModelCorners.STRIDE;

    private record Ghost(ResourceLocation skin, Vec3 at, float[] corners, double born) {
    }

    private static final List<Ghost> GHOSTS = new ArrayList<>();
    private static int clock;
    /** The view of the level being drawn, undone, and where it is from; null outside the level's entities. */
    private static Matrix4f back;
    private static Vec3 eye = Vec3.f_82478_;
    /** Something failed: no more images this session. */
    private static boolean broken;

    public DodgeGhosts(RenderLayerParent<AbstractClientPlayer, EntityModel<AbstractClientPlayer>> parent) {
        super(parent);
    }

    static void tick() {
        clock++;
        if (!GHOSTS.isEmpty()) {
            GHOSTS.removeIf(g -> clock - g.born() > LIFE + 1.0);
        }
    }

    static void clear() {
        GHOSTS.clear();
        back = null;
    }

    @Override
    public void m_6494_(PoseStack pose, MultiBufferSource buffers, int light, AbstractClientPlayer player, float limbSwing, float limbSwingAmount,
                        float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
        if (broken || back == null || DodgeFx.RUNS.isEmpty() || GHOSTS.size() >= MOST || player.m_20145_()) {
            return;
        }
        DodgeFx.Run run = DodgeFx.RUNS.get(player.m_19879_());
        if (run == null || run.dodge.part() || run.age > run.dodge.ticks) {
            return;
        }
        double t = run.age + partialTick;
        if (t - run.ghost < APART) {
            return;
        }
        run.ghost = t;
        try {
            ModelCorners taken = new ModelCorners(back);
            this.m_117386_().m_7695_(pose, taken, light, OverlayTexture.f_118083_, 1.0F, 1.0F, 1.0F, 1.0F);
            if (taken.count() >= 4) {
                GHOSTS.add(new Ghost(player.m_108560_(), eye, Arrays.copyOf(taken.corners(), taken.count() / 4 * 4 * STRIDE), clock + partialTick));
            }
        } catch (RuntimeException | LinkageError failure) {
            broken = true;
        }
    }

    @SubscribeEvent
    public static void stage(RenderLevelStageEvent event) {
        if (event.getStage() == RenderLevelStageEvent.Stage.AFTER_SKY) {
            // (nothing to take down: nothing to work out)
            back = DodgeFx.RUNS.isEmpty() ? null : new Matrix4f(event.getPoseStack().m_85850_().m_252922_()).invert();
            eye = event.getCamera().m_90583_();
        } else if (event.getStage() == RenderLevelStageEvent.Stage.AFTER_BLOCK_ENTITIES) {
            back = null;
        } else if (event.getStage() == RenderLevelStageEvent.Stage.AFTER_PARTICLES && !GHOSTS.isEmpty() && !broken) {
            try {
                draw(event.getPoseStack().m_85850_().m_252922_(), Minecraft.m_91087_().m_91269_().m_110104_(), event.getCamera().m_90583_(),
                    event.getPartialTick());
            } catch (RuntimeException | LinkageError failure) {
                broken = true;
                GHOSTS.clear();
            }
        }
    }

    private static void draw(Matrix4f view, MultiBufferSource.BufferSource buffers, Vec3 cam, float partial) {
        Vector3f at = new Vector3f();
        for (Ghost g : GHOSTS) {
            float left = 1.0F - (float) ((clock + partial - g.born()) / LIFE);
            if (left <= 0.0F || left > 1.0F) {
                continue;
            }
            float alpha = STRENGTH * left * left;
            RenderType type = RenderType.m_234338_(g.skin());
            VertexConsumer out = buffers.m_6299_(type);
            float ox = (float) (g.at().f_82479_ - cam.f_82479_);
            float oy = (float) (g.at().f_82480_ - cam.f_82480_);
            float oz = (float) (g.at().f_82481_ - cam.f_82481_);
            float[] c = g.corners();
            for (int i = 0; i < c.length; i += STRIDE) {
                view.transformPosition(at.set(c[i] + ox, c[i + 1] + oy, c[i + 2] + oz));
                out.m_5954_(at.x, at.y, at.z, 0.74F, 0.87F, 1.0F, alpha, c[i + 3], c[i + 4], OverlayTexture.f_118083_, 0xF000F0, 0.0F, 1.0F, 0.0F);
            }
            buffers.m_109912_(type);
        }
    }

    /** The layer on both player renderers (wide and slim arms) and any other player skin, as they are built. */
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
                    renderer.m_115326_(new DodgeGhosts(renderer));
                }
            }
        }
    }
}
