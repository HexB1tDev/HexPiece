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
package com.hexhaki.piece.client.phoenix;

import com.hexhaki.piece.phoenix.PhoenixRig;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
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
 * HexB1tDev's phoenix drawn with GeckoLib's object renderer (its model, clips and texture as the pack has them: assets/hexpiece/geo,
 * animations and textures/entity, marco_phoenix), posed by hand every frame from phoenix/PhoenixRig's pose, each player its own stand-in
 * ({@link Body}) so GeckoLib keeps their bones apart. The full phoenix draws every bone; the half form only the wings and the tails
 * (one part at a time, PhoenixRig.RIGHT_WING, LEFT_WING or TAILS: every other bone hidden, the bones holding it keeping their children). The pack's full-bright mask is laid over
 * it as a second pass at full light, so its fire, crest and tail beads glow in the dark. The player's hurt flash is laid on every vertex.
 */
final class PhoenixRenderer {
    static final ResourceLocation MODEL = new ResourceLocation("hexpiece", "geo/marco_phoenix.geo.json");
    static final ResourceLocation TEXTURE = new ResourceLocation("hexpiece", "textures/entity/marco_phoenix.png");
    static final ResourceLocation GLOW = new ResourceLocation("hexpiece", "textures/entity/marco_phoenix_glowmask.png");
    static final ResourceLocation ANIMATIONS = new ResourceLocation("hexpiece", "animations/marco_phoenix.animation.json");
    /** Full light (sky and block) for the glow pass. */
    static final int BRIGHT = 0xF000F0;

    private static Geo renderer;

    private PhoenixRenderer() {
    }

    /** One player's stand-in: its pose this frame, whether it is the half form's wings and tails, and its overlay (the hurt flash). */
    static final class Body implements GeoAnimatable {
        Map<String, double[]> pose;
        boolean semi;
        /** In the half form, which part is drawn: {@link #RIGHT}, {@link #LEFT} or {@link #TAILS}. */
        int part;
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

    /** The half form's parts: the right wing on the right arm, the left on the left arm, the tails on the lower back. */
    static final int RIGHT = 0;
    static final int LEFT = 1;
    static final int TAILS = 2;

    /** {@code body} drawn at the pose's origin (its feet), turned already, then its glow; GeoObjectRenderer's centring on a block undone. */
    static void draw(PoseStack pose, Body body, MultiBufferSource buffers, int light) {
        if (renderer == null) {
            renderer = new Geo(new Model());
        }
        pose.m_85836_();
        pose.m_85837_(-0.5, -0.51, -0.5);
        renderer.render(pose, body, buffers, null, null, light);
        // its glow unlit and colour-only, as the game's own glowing layers (the Warden's) are drawn: a translucent pass that wrote depth
        // here, in the entity pass ahead of the water and ice, left the water undrawn wherever a faint flame overlapped it
        renderer.render(pose, body, buffers, RenderType.m_234338_(GLOW), null, BRIGHT);
        pose.m_85849_();
    }

    static final class Model extends GeoModel<Body> {
        private GeoBone[] bones;
        private List<String> names;
        /**
         * Per half-form part, per bone: 0 drawn, 1 hidden but its children drawn (the root, the torso, holding the part), 2 hidden with all
         * under it.
         */
        private int[][] semiMode;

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
            PhoenixRig rig = PhoenixRig.get();
            if (rig == null || body.pose == null) {
                return;
            }
            if (this.bones == null) {
                this.names = rig.boneNames();
                this.bones = new GeoBone[this.names.size()];
                for (int i = 0; i < this.names.size(); i++) {
                    this.bones[i] = this.getBone(this.names.get(i)).orElse(null);
                }
                List<List<String>> parts = List.of(PhoenixRig.RIGHT_WING, PhoenixRig.LEFT_WING, PhoenixRig.TAILS);
                this.semiMode = new int[parts.size()][this.names.size()];
                for (int k = 0; k < parts.size(); k++) {
                    Set<String> drawn = rig.drawn(parts.get(k));
                    for (int i = 0; i < this.names.size(); i++) {
                        String name = this.names.get(i);
                        boolean holds = false;
                        for (String d : drawn) {
                            for (String q = rig.parent(d); q != null; q = rig.parent(q)) {
                                holds |= q.equals(name);
                            }
                        }
                        this.semiMode[k][i] = drawn.contains(name) ? 0 : holds ? 1 : 2;
                    }
                }
            }
            for (int i = 0; i < this.names.size(); i++) {
                GeoBone bone = this.bones[i];
                if (bone == null) {
                    continue;
                }
                // the bones are the model's, shared by every stand-in: shown or hidden again on every draw
                int mode = body.semi ? this.semiMode[Math.max(0, Math.min(this.semiMode.length - 1, body.part))][i] : 0;
                bone.setHidden(mode != 0);
                if (mode == 1) {
                    bone.setChildrenHidden(false);
                }
                double[] p = body.pose.get(this.names.get(i));
                if (p == null) {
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
        public void render(PoseStack poseStack, Body animatable, MultiBufferSource bufferSource, RenderType renderType, VertexConsumer buffer,
                           int packedLight) {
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
