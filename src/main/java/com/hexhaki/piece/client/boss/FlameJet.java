package com.hexhaki.piece.client.boss;

import com.hexhaki.piece.boss.BossPose;
import com.mojang.blaze3d.vertex.VertexConsumer;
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
import software.bernie.geckolib.util.GeckoLibUtil;

/**
 * Pyrrhax's flame: the owner's red_dragon_flame model, its jets laid by its spit clip at {@link #seconds} into the breath (boss/BossPose),
 * drawn by client/boss/BossRenderer at the dragon's jaws, full bright.
 */
public final class FlameJet implements GeoAnimatable {
    /** Seconds into the breath, and the tick it is drawn at. */
    public double seconds;
    public double tick;
    private AnimatableInstanceCache cache;

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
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

    /** Its model: the flame's geo, the dragon's texture, the spit clip laid by hand. */
    static final class Model extends GeoModel<FlameJet> {
        private final ResourceLocation model = new ResourceLocation("hexpiece", "geo/red_dragon_flame.geo.json");
        private final ResourceLocation texture = new ResourceLocation("hexpiece", "textures/entity/red_dragon.png");
        private final ResourceLocation animations = new ResourceLocation("hexpiece", "animations/red_dragon_flame.animation.json");
        private BossPose pose;
        private GeoBone[] bones;

        @Override
        public ResourceLocation getModelResource(FlameJet jet) {
            return this.model;
        }

        @Override
        public ResourceLocation getTextureResource(FlameJet jet) {
            return this.texture;
        }

        @Override
        public ResourceLocation getAnimationResource(FlameJet jet) {
            return this.animations;
        }

        @Override
        public void setCustomAnimations(FlameJet jet, long instanceId, AnimationState<FlameJet> state) {
            if (this.pose == null) {
                this.pose = new BossPose("red_dragon_flame");
            }
            String[] names = this.pose.rig().names;
            if (this.bones == null) {
                this.bones = new GeoBone[names.length];
                for (int i = 0; i < names.length; i++) {
                    this.bones[i] = this.getBone(names[i]).orElse(null);
                }
            }
            BossModel.lay(this.bones, this.pose.compute("spit", jet.seconds, null, 0.0, -1.0));
        }
    }

    /** Its renderer: full bright, no hurt flash. */
    static final class Geo extends software.bernie.geckolib.renderer.GeoObjectRenderer<FlameJet> {
        private final Vector3f point = new Vector3f();

        Geo() {
            super(new Model());
        }

        @Override
        public void createVerticesOfQuad(GeoQuad quad, Matrix4f pose, Vector3f normal, VertexConsumer buffer, int packedLight, int packedOverlay,
                                         float red, float green, float blue, float alpha) {
            for (GeoVertex vertex : quad.vertices()) {
                Vector3f v = vertex.position();
                Vector3f q = pose.transformPosition(this.point.set(v.x, v.y, v.z));
                buffer.m_5954_(q.x, q.y, q.z, red, green, blue, alpha, vertex.texU(), vertex.texV(), 655360, 0xF000F0, normal.x, normal.y,
                    normal.z);
            }
        }
    }
}
