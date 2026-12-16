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
package com.hexhaki.piece.client.ushi;

import com.hexhaki.piece.ushi.KakuRig;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.List;
import java.util.Map;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.cache.object.GeoQuad;
import software.bernie.geckolib.cache.object.GeoVertex;
import software.bernie.geckolib.core.animatable.GeoAnimatable;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoObjectRenderer;
import software.bernie.geckolib.util.GeckoLibUtil;

/**
 * The Kaku hybrid drawn with GeckoLib's object renderer (its model, clips and texture baked from HexB1tDev's own: assets/hexhaki/geo/ushi,
 * animations/ushi, textures/entity/ushi), posed by hand every frame from ushi/KakuRig's pose (as the wildlife are: client/wild
 * WildRenderer), each hybrid player its own stand-in ({@link Body}) so GeckoLib keeps their bones apart. The player's hurt flash is
 * laid on every vertex.
 */
final class KakuRenderer {
    static final ResourceLocation MODEL = new ResourceLocation("hexhaki", "geo/ushi/kaku.geo.json");
    static final ResourceLocation TEXTURE = new ResourceLocation("hexhaki", "textures/entity/ushi/kaku.png");
    static final ResourceLocation ANIMATIONS = new ResourceLocation("hexhaki", "animations/ushi/kaku.animation.json");

    private static Geo renderer;

    private KakuRenderer() {
    }

    /** One hybrid's stand-in: its pose this frame and the overlay (the hurt flash) it is drawn with. */
    static final class Body implements GeoAnimatable {
        Map<String, double[]> pose;
        int overlay;
        double tick;
        private AnimatableInstanceCache cache;

        @Override
        public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
            // none: posed by hand (setCustomAnimations)
        }

        @Override
        public AnimatableInstanceCache getAnimatableInstanceCache() {
            if (this.cache == null) {
                this.cache = GeckoLibUtil.createInstanceCache(this);
            }
            return this.cache;
        }

        @Override
        public double getTick(Object object) {
            return this.tick;
        }
    }

    /** {@code body} drawn at the pose's origin (its feet), turned already; GeoObjectRenderer's centring on a block undone. */
    static void draw(PoseStack pose, Body body, MultiBufferSource buffers, int light) {
        if (renderer == null) {
            renderer = new Geo(new Model());
        }
        pose.m_85836_();
        pose.m_85837_(-0.5, -0.51, -0.5);
        renderer.render(pose, body, buffers, null, null, light);
        pose.m_85849_();
    }

    static final class Model extends GeoModel<Body> {
        private GeoBone[] bones;
        private List<String> names;

        @Override
        public ResourceLocation getModelResource(Body body) {
            return MODEL;
        }

        @Override
        public ResourceLocation getTextureResource(Body body) {
            return TEXTURE;
        }

        @Override
        public ResourceLocation getAnimationResource(Body body) {
            return ANIMATIONS;
        }

        @Override
        public void setCustomAnimations(Body body, long instanceId, AnimationState<Body> animationState) {
            KakuRig rig = KakuRig.get();
            if (rig == null || body.pose == null) {
                return;
            }
            if (this.bones == null) {
                this.names = rig.boneNames();
                this.bones = new GeoBone[this.names.size()];
                for (int i = 0; i < this.names.size(); i++) {
                    this.bones[i] = this.getBone(this.names.get(i)).orElse(null);
                }
            }
            for (int i = 0; i < this.names.size(); i++) {
                GeoBone bone = this.bones[i];
                double[] p = body.pose.get(this.names.get(i));
                if (bone == null || p == null) {
                    continue;
                }
                bone.setRotX((float) p[0]);
                bone.setRotY((float) p[1]);
                bone.setRotZ((float) p[2]);
                bone.setPosX((float) p[3]);
                bone.setPosY((float) p[4]);
                bone.setPosZ((float) p[5]);
            }
        }
    }

    /** GeckoLib's object renderer with the body's hurt flash on every vertex. */
    static final class Geo extends GeoObjectRenderer<Body> {
        private final Vector3f point = new Vector3f();
        private Body current;

        Geo(Model model) {
            super(model);
        }

        @Override
        public void render(PoseStack poseStack, Body animatable, MultiBufferSource bufferSource, net.minecraft.client.renderer.RenderType renderType,
                           VertexConsumer buffer, int packedLight) {
            this.current = animatable;
            super.render(poseStack, animatable, bufferSource, renderType, buffer, packedLight);
        }

        @Override
        public void createVerticesOfQuad(GeoQuad quad, Matrix4f pose, Vector3f normal, VertexConsumer buffer, int packedLight, int packedOverlay,
                                         float red, float green, float blue, float alpha) {
            int overlay = this.current != null ? this.current.overlay : packedOverlay;
            for (GeoVertex vertex : quad.vertices()) {
                Vector3f v = vertex.position();
                Vector3f q = pose.transformPosition(this.point.set(v.x, v.y, v.z));
                buffer.m_5954_(q.x, q.y, q.z, red, green, blue, alpha, vertex.texU(), vertex.texV(), overlay, packedLight, normal.x, normal.y,
                    normal.z);
            }
        }
    }
}
