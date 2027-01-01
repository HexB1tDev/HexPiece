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

import com.hexhaki.piece.Guard;
import com.hexhaki.piece.haki.ForesightArt;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/**
 * Where a foe is about to be, as Visual Haki sees it: a pale blue image of them walking ahead of them, in the pose they are in, on the spot
 * they will stand on in a moment (Foreseen), and a fainter one halfway there when that is far. The image is the body itself as it is drawn
 * this frame, every corner of its model moved on: nothing is drawn of a body that is not drawn, and the level hides an image as it hides a
 * body.
 */
@Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT)
public final class Echoes<T extends LivingEntity, M extends EntityModel<T>> extends RenderLayer<T, M> {
    /** How strong the image at the end is, and the one halfway; the way from which that one is drawn (blocks). */
    static final float STRENGTH = 0.38F;
    static final float HALF = 0.17F;
    static final double FAR = 3.0;
    /** An image comes out of its body over this way (blocks): nearer than the first of the two it does not show. */
    static final double OUT = 0.5;
    static final double FULL = 1.5;
    /** The most bodies with an image at once. */
    private static final int MOST = 16;
    private static final int STRIDE = ModelCorners.STRIDE;

    /** One body as drawn this frame, and where its feet are from the eye. */
    private record Image(ResourceLocation skin, float[] corners, int count, Foreseen.Body of, double[] at) {
    }

    private static final List<Image> IMAGES = new ArrayList<>();
    /** The view of the level being drawn, undone; null outside the level's own bodies (an inventory's figure has no image). */
    private static Matrix4f back;
    private static Vec3 eye = Vec3.f_82478_;
    private static boolean broken;

    private final RenderLayerParent<T, M> parent;

    public Echoes(RenderLayerParent<T, M> parent) {
        super(parent);
        this.parent = parent;
    }

    @Override
    public void m_6494_(PoseStack pose, MultiBufferSource buffers, int light, T body, float limbSwing, float limbSwingAmount, float partialTick,
                        float ageInTicks, float netHeadYaw, float headPitch) {
        if (broken || back == null || IMAGES.size() >= MOST || body.m_20145_()) {
            return;
        }
        Foreseen.Body seen = Foreseen.BODIES.get(body.m_19879_());
        if (seen == null || seen.ghost <= 0.0F || way(seen, 3, partialTick) < OUT) {
            return;
        }
        try {
            ModelCorners taken = new ModelCorners(back);
            this.m_117386_().m_7695_(pose, taken, light, OverlayTexture.f_118083_, 1.0F, 1.0F, 1.0F, 1.0F);
            if (taken.count() >= 4) {
                Vec3 at = body.m_20318_(partialTick).m_82546_(eye);
                IMAGES.add(new Image(this.parent.m_5478_(body), taken.corners(), taken.count() / 4 * 4, seen,
                    new double[] {at.f_82479_, at.f_82480_ + body.m_20206_() * 0.5, at.f_82481_}));
            }
        } catch (RuntimeException | LinkageError failure) {
            broken = true;
            Guard.failed(failure, "Echoes.render");
        }
    }

    /** How far off an image is now: the one halfway ({@code k} 0) or at the end (3). */
    private static double way(Foreseen.Body b, int k, float partial) {
        double x = b.was[k] + (b.echo[k] - b.was[k]) * partial;
        double y = b.was[k + 1] + (b.echo[k + 1] - b.was[k + 1]) * partial;
        double z = b.was[k + 2] + (b.echo[k + 2] - b.was[k + 2]) * partial;
        return Math.sqrt(x * x + y * y + z * z);
    }

    @SubscribeEvent
    public static void stage(RenderLevelStageEvent event) {
        if (event.getStage() == RenderLevelStageEvent.Stage.AFTER_SKY) {
            IMAGES.clear();
            back = Foreseen.BODIES.isEmpty() ? null : new Matrix4f(event.getPoseStack().m_85850_().m_252922_()).invert();
            eye = event.getCamera().m_90583_();
        } else if (event.getStage() == RenderLevelStageEvent.Stage.AFTER_BLOCK_ENTITIES) {
            back = null;
        } else if (event.getStage() == RenderLevelStageEvent.Stage.AFTER_PARTICLES && !IMAGES.isEmpty()) {
            try {
                draw(event.getPoseStack().m_85850_().m_252922_(), Minecraft.m_91087_().m_91269_().m_110104_(), event.getPartialTick());
            } catch (RuntimeException | LinkageError failure) {
                broken = true;
                Guard.failed(failure, "Echoes.draw");
            }
            IMAGES.clear();
        }
    }

    private static void draw(Matrix4f view, MultiBufferSource.BufferSource buffers, float partial) {
        for (Image image : IMAGES) {
            Foreseen.Body b = image.of();
            float shown = b.ghostWas + (b.ghost - b.ghostWas) * partial;
            double far = way(b, 3, partial);
            double out = Math.max(0.0, Math.min(1.0, (far - OUT) / (FULL - OUT)));
            if (far > FAR) {
                image(view, buffers, image, 0, partial, (float) (HALF * shown * Math.min(1.0, far - FAR)));
            }
            image(view, buffers, image, 3, partial, (float) (STRENGTH * shown * out));
        }
    }

    private static void image(Matrix4f view, MultiBufferSource.BufferSource buffers, Image image, int k, float partial, float alpha) {
        Foreseen.Body b = image.of();
        float x = b.was[k] + (b.echo[k] - b.was[k]) * partial;
        float y = b.was[k + 1] + (b.echo[k + 1] - b.was[k + 1]) * partial;
        float z = b.was[k + 2] + (b.echo[k + 2] - b.was[k + 2]) * partial;
        double[] at0 = image.at();
        float strength = alpha * (float) ForesightArt.seen(at0, new double[] {at0[0] + x, at0[1] + y, at0[2] + z});
        if (strength < 0.02F) {
            return;
        }
        RenderType type = RenderType.m_234338_(image.skin());
        VertexConsumer out = buffers.m_6299_(type);
        Vector3f at = new Vector3f();
        float[] c = image.corners();
        for (int i = 0; i < image.count() * STRIDE; i += STRIDE) {
            view.transformPosition(at.set(c[i] + x, c[i + 1] + y, c[i + 2] + z));
            out.m_5954_(at.x, at.y, at.z, 0.56F, 0.8F, 1.0F, strength, c[i + 3], c[i + 4], OverlayTexture.f_118083_, 0xF000F0, 0.0F, 1.0F, 0.0F);
        }
        buffers.m_109912_(type);
    }

    /** The layer on every living body's renderer, the players' among them, as they are built. */
    @Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
    public static final class Registration {
        private Registration() {
        }

        @SubscribeEvent
        @SuppressWarnings({"rawtypes", "unchecked"})
        public static void addEchoes(EntityRenderersEvent.AddLayers event) {
            for (String skin : event.getSkins()) {
                add(event.getSkin(skin));
            }
            for (EntityType<?> type : ForgeRegistries.ENTITY_TYPES.getValues()) {
                try {
                    add(event.getRenderer((EntityType) type));
                } catch (RuntimeException | LinkageError failure) {
                    Guard.failed(failure, "Echoes.addEchoes"); // another mod's own renderer: no image of its bodies
                }
            }
        }

        @SuppressWarnings({"rawtypes", "unchecked"})
        private static void add(LivingEntityRenderer renderer) {
            if (renderer != null) {
                renderer.m_115326_(new Echoes(renderer));
            }
        }
    }
}
