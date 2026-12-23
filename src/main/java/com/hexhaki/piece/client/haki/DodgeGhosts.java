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
    /** Floats a corner takes: where it is, its place on the skin. */
    private static final int STRIDE = 5;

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

    /** Every corner the model writes, turned into the world. */
    private static final class Taken implements VertexConsumer {
        float[] corners = new float[STRIDE * 700];
        int count;
        private final Vector3f at = new Vector3f();
        private float x;
        private float y;
        private float z;
        private float u;
        private float v;

        @Override
        public void m_5954_(float x, float y, float z, float r, float g, float b, float a, float u, float v, int overlay, int light, float nx,
                            float ny, float nz) {
            this.x = x;
            this.y = y;
            this.z = z;
            this.u = u;
            this.v = v;
            this.m_5752_();
        }

        @Override
        public VertexConsumer m_5483_(double x, double y, double z) {
            this.x = (float) x;
            this.y = (float) y;
            this.z = (float) z;
            return this;
        }

        @Override
        public VertexConsumer m_7421_(float u, float v) {
            this.u = u;
            this.v = v;
            return this;
        }

        @Override
        public void m_5752_() {
            if (this.count * STRIDE + STRIDE > this.corners.length) {
                this.corners = Arrays.copyOf(this.corners, this.corners.length * 2);
            }
            back.transformPosition(this.at.set(this.x, this.y, this.z));
            int i = this.count++ * STRIDE;
            this.corners[i] = this.at.x;
            this.corners[i + 1] = this.at.y;
            this.corners[i + 2] = this.at.z;
            this.corners[i + 3] = this.u;
            this.corners[i + 4] = this.v;
        }

        @Override
        public VertexConsumer m_6122_(int r, int g, int b, int a) {
            return this;
        }

        @Override
        public VertexConsumer m_7122_(int u, int v) {
            return this;
        }

        @Override
        public VertexConsumer m_7120_(int u, int v) {
            return this;
        }

        @Override
        public VertexConsumer m_5601_(float x, float y, float z) {
            return this;
        }

        @Override
        public void m_7404_(int r, int g, int b, int a) {
        }

        @Override
        public void m_141991_() {
        }
    }

    private static final Taken TAKEN = new Taken();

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
            TAKEN.count = 0;
            this.m_117386_().m_7695_(pose, TAKEN, light, OverlayTexture.f_118083_, 1.0F, 1.0F, 1.0F, 1.0F);
            if (TAKEN.count >= 4) {
                GHOSTS.add(new Ghost(player.m_108560_(), eye, Arrays.copyOf(TAKEN.corners, TAKEN.count / 4 * 4 * STRIDE), clock + partialTick));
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
