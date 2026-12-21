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
package com.hexhaki.piece.client.wild;

import com.hexhaki.piece.PieceEntities;
import com.hexhaki.piece.wild.WildBrain;
import com.hexhaki.piece.wild.WildKind;
import com.hexhaki.piece.wild.WildRules;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import java.util.List;
import java.util.Map;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.cache.object.GeoQuad;
import software.bernie.geckolib.cache.object.GeoVertex;
import software.bernie.geckolib.core.animatable.GeoAnimatable;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoObjectRenderer;

/**
 * 6.1.9: a wild animal drawn as the sea beasts are (client/npc/SeaBeastRenderer): its GeckoLib model (assets/hexhaki/geo/wild) turned
 * to its body's heading, a sea body pitched along its swim, laid by hand every frame from its state (WildPose), with the body's red
 * hurt flash; dead, a sea body rolls over as it sinks.
 */
public class WildRenderer<T extends PathfinderMob & GeoAnimatable & WildBrain.Body> extends EntityRenderer<T> {
    private final Geo<T> geo;
    private final ResourceLocation texture;
    private final WildKind kind;

    public WildRenderer(EntityRendererProvider.Context context, WildKind kind) {
        super(context);
        this.kind = kind;
        this.geo = new Geo<>(new Model<>(kind), WildRules.glowing(kind));
        this.texture = new ResourceLocation("hexhaki", "textures/entity/wild/" + kind.id + ".png");
        this.f_114477_ = kind.width * 0.45F;
    }

    @Override
    public void m_7392_(T body, float yaw, float partial, PoseStack pose, MultiBufferSource buffers, int light) {
        body.partial(partial);
        com.hexhaki.piece.client.FormHurt.of(body);
        float heading = body.f_20884_ + (float) wrap(body.f_20883_ - body.f_20884_) * partial;
        pose.m_85836_();
        pose.m_252781_(Axis.f_252436_.m_252977_(180.0F - heading));
        if (this.kind.sea) {
            // along its swim: nosing up or down as it rises or sinks, and its turn for the bank (WildPose), both followed smoothly
            // (anim/Gait.steer): the motion and heading a client is sent come in steps, and a nose or a lean set straight from them
            // jumps
            double vy = body.m_20184_().f_82480_;
            double vh = Math.sqrt(body.m_20184_().f_82479_ * body.m_20184_().f_82479_ + body.m_20184_().f_82481_ * body.m_20184_().f_82481_);
            double nose = Math.max(-35.0, Math.min(35.0, Math.toDegrees(Math.atan2(vy, Math.max(0.05, vh))) * 0.6));
            body.gait().steer(body.f_19797_, wrap(body.f_20883_ - body.f_20884_), nose);
            float pitch = (float) body.gait().pitch(partial);
            pose.m_252781_(Axis.f_252529_.m_252977_(pitch));
            if (body.f_20919_ > 0) {
                pose.m_252781_(Axis.f_252403_.m_252977_(Math.min(180.0F, (body.f_20919_ + partial) * 9.0F)));
            }
        }
        if (!this.kind.sea && this.kind.death == null && body.f_20919_ > 0) {
            // no death clip of its own: it falls on its side, as the game's own animals do
            float fall = Math.min(1.0F, (body.f_20919_ + partial - 1.0F) / 20.0F * 1.6F);
            pose.m_252781_(Axis.f_252403_.m_252977_((float) Math.sqrt(Math.max(0.0F, fall)) * 90.0F));
        }
        pose.m_85837_(-0.5, -0.51, -0.5); // GeoObjectRenderer centres a model on a block (0.5, 0.51, 0.5): undone, its feet on the ground
        this.geo.render(pose, body, buffers, null, null, light);
        pose.m_85849_();
        if (this.geo.lit > 0) {
            this.halo(buffers, body.m_9236_().m_46461_());
        }
    }

    /** The halo's rings (from its centre out) and their teal light, a pale core fading to nothing. */
    static final int HALO_SIDES = 20;
    static final float[] HALO_RADII = {0.0F, 1.8F, 3.8F, 8.0F};
    static final float[] HALO_ALPHA = {0.8F, 0.55F, 0.2F, 0.0F};
    static final float[][] HALO_COLOUR = {{0.9F, 1.0F, 0.95F}, {0.55F, 0.95F, 0.86F}, {0.35F, 0.86F, 0.79F}, {0.3F, 0.8F, 0.75F}};

    /**
     * A lantern's light in the water: a soft disc of its teal light facing the eye, round the glowing parts just drawn (their centre as
     * the frame's own space has it, Geo.lit), a little toward the eye so the lantern does not cut it; full at night, fading with
     * distance. Its see-through quads go to the one sorted effect pass after the water (client/fx/Glow): drawn here, with the entities
     * and ahead of the water, the disc's depth left the water undrawn wherever it overlapped it, the sea bed showing through.
     */
    void halo(MultiBufferSource buffers, boolean day) {
        float cx = this.geo.sx / this.geo.lit;
        float cy = this.geo.sy / this.geo.lit;
        float cz = this.geo.sz / this.geo.lit;
        this.geo.lit = 0;
        this.geo.sx = 0.0F;
        this.geo.sy = 0.0F;
        this.geo.sz = 0.0F;
        double dist = Math.sqrt(cx * cx + cy * cy + cz * cz);
        if (dist < 1.0E-3) {
            return;
        }
        float k = (float) WildRules.glowStrength(day, dist);
        float toward = (float) (Math.min(1.8, dist * 0.5) / dist);
        cx -= cx * toward;
        cy -= cy * toward;
        cz -= cz * toward;
        if (k <= 0.01F) {
            return;
        }
        VertexConsumer out = null;
        double[] xyz = new double[12];
        int[] argb = new int[4];
        for (int ring = 0; ring + 1 < HALO_RADII.length; ring++) {
            for (int i = 0; i < HALO_SIDES; i++) {
                double a0 = Math.PI * 2.0 * i / HALO_SIDES;
                double a1 = Math.PI * 2.0 * (i + 1) / HALO_SIDES;
                haloPoint(xyz, argb, 0, cx, cy, cz, a0, ring, k);
                haloPoint(xyz, argb, 1, cx, cy, cz, a0, ring + 1, k);
                haloPoint(xyz, argb, 2, cx, cy, cz, a1, ring + 1, k);
                haloPoint(xyz, argb, 3, cx, cy, cz, a1, ring, k);
                if (com.hexhaki.piece.client.fx.Glow.take(VIEW, xyz, argb)) {
                    continue;
                }
                if (out == null) {
                    out = buffers.m_6299_(RenderType.m_269166_());
                }
                for (int c = 0; c < 4; c++) {
                    int col = argb[c];
                    out.m_5483_(xyz[c * 3], xyz[c * 3 + 1], xyz[c * 3 + 2]).m_85950_(((col >> 16) & 255) / 255.0F, ((col >> 8) & 255) / 255.0F,
                        (col & 255) / 255.0F, ((col >>> 24) & 255) / 255.0F).m_5752_();
                }
            }
        }
    }

    /** The frame's own space (the halo's corners are already in it). */
    static final Matrix4f VIEW = new Matrix4f();

    static void haloPoint(double[] xyz, int[] argb, int corner, float cx, float cy, float cz, double angle, int ring, float k) {
        float r = HALO_RADII[ring];
        float[] c = HALO_COLOUR[ring];
        xyz[corner * 3] = cx + Math.cos(angle) * r;
        xyz[corner * 3 + 1] = cy + Math.sin(angle) * r;
        xyz[corner * 3 + 2] = cz;
        int a = Math.round(Math.max(0.0F, Math.min(1.0F, HALO_ALPHA[ring] * k)) * 255.0F);
        argb[corner] = a << 24 | Math.round(c[0] * 255.0F) << 16 | Math.round(c[1] * 255.0F) << 8 | Math.round(c[2] * 255.0F);
    }

    static double wrap(double degrees) {
        return com.hexhaki.piece.wild.WildRules.wrap(degrees);
    }

    @Override
    public ResourceLocation m_5478_(T body) {
        return this.texture;
    }

    /** Its model: the species' geo, texture and clips, its bones laid by WildPose from the body's state this frame. */
    static final class Model<T extends PathfinderMob & GeoAnimatable & WildBrain.Body> extends GeoModel<T> {
        private final ResourceLocation model;
        private final ResourceLocation texture;
        private final ResourceLocation animations;
        private final WildPose pose;
        private final WildPose.State state = new WildPose.State();
        private GeoBone[] bones;

        Model(WildKind kind) {
            this.model = new ResourceLocation("hexhaki", "geo/wild/" + kind.id + ".geo.json");
            this.texture = new ResourceLocation("hexhaki", "textures/entity/wild/" + kind.id + ".png");
            this.animations = new ResourceLocation("hexhaki", "animations/wild/" + kind.id + ".animation.json");
            this.pose = new WildPose(kind);
        }

        @Override
        public ResourceLocation getModelResource(T body) {
            return this.model;
        }

        @Override
        public ResourceLocation getTextureResource(T body) {
            return this.texture;
        }

        @Override
        public ResourceLocation getAnimationResource(T body) {
            return this.animations;
        }

        @Override
        public void setCustomAnimations(T body, long instanceId, AnimationState<T> animationState) {
            float partial = body.renderPartial();
            WildPose.State s = this.state;
            s.seconds = (body.f_19797_ + partial) / 20.0;
            double dx = body.m_20185_() - body.f_19790_;
            double dz = body.m_20189_() - body.f_19792_;
            // its cycles carried on tick by tick: a change of pace never throws its stride to another place in its clip
            com.hexhaki.piece.anim.Gait gait = body.gait();
            // a larger body's longer stride: the same ground in fewer, slower cycles (WildKind#stride)
            double pace = Math.max(1.0E-3, body.kind().pace);
            double k = body.kind().stride;
            gait.advance(body.f_19797_, Math.sqrt(dx * dx + dz * dz), pace * k, 0.7 / k, 1.4 / k, pace * 2.1 * k, 0.8 / k, 1.3 / k);
            s.speed = gait.speed(partial);
            s.walkTime = gait.walk(partial);
            s.runTime = gait.run(partial);
            s.turn = body.kind().sea ? gait.turn(partial) : wrap(body.f_20883_ - body.f_20884_);
            s.action = body.action();
            long now = body.m_9236_().m_46467_();
            s.actionSeconds = (((now & 0x3FFFFFFF) - body.actionStart()) & 0x3FFFFFFF) / 20.0 + partial / 20.0;
            s.hurtSeconds = body.f_20916_ > 0 ? (10 - body.f_20916_ + partial) / 20.0 : -1.0;
            s.deathSeconds = body.f_20919_ > 0 ? (body.f_20919_ + partial) / 20.0 : -1.0;
            Map<String, double[]> laid = this.pose.pose(s);
            List<String> names = this.pose.bones();
            if (this.bones == null) {
                this.bones = new GeoBone[names.size()];
                for (int i = 0; i < names.size(); i++) {
                    this.bones[i] = this.getBone(names.get(i)).orElse(null);
                }
            }
            for (int i = 0; i < names.size(); i++) {
                GeoBone bone = this.bones[i];
                if (bone == null) {
                    continue;
                }
                double[] p = laid.get(names.get(i));
                bone.setRotX((float) p[0]);
                bone.setRotY((float) p[1]);
                bone.setRotZ((float) p[2]);
                bone.setPosX((float) p[3]);
                bone.setPosY((float) p[4]);
                bone.setPosZ((float) p[5]);
            }
        }
    }

    /**
     * GeckoLib's object renderer with the body's red hurt flash on every vertex (it draws none of its own), and the parts that give
     * their own light (wild/WildRules.glowing: the angler's lantern) drawn at full light, their centre in the frame's space kept for
     * the halo ({@link #lit} quads' corners summed in {@link #sx}, {@link #sy}, {@link #sz}).
     */
    static final class Geo<T extends PathfinderMob & GeoAnimatable & WildBrain.Body> extends GeoObjectRenderer<T> {
        static final int FULL_BRIGHT = 0xF000F0;
        private final Vector3f point = new Vector3f();
        private final double[][] glowing;
        int lit;
        float sx;
        float sy;
        float sz;

        Geo(Model<T> model, double[][] glowing) {
            super(model);
            this.glowing = glowing;
        }

        /** Whether every corner of {@code quad} lies in a glowing part (its corners in blocks, the parts in model pixels). */
        boolean glows(GeoQuad quad) {
            if (this.glowing.length == 0) {
                return false;
            }
            for (GeoVertex vertex : quad.vertices()) {
                Vector3f v = vertex.position();
                if (!WildRules.glows(this.glowing, v.x * 16.0, v.y * 16.0, v.z * 16.0)) {
                    return false;
                }
            }
            return true;
        }

        @Override
        public void createVerticesOfQuad(GeoQuad quad, Matrix4f pose, Vector3f normal, VertexConsumer buffer, int packedLight, int packedOverlay,
                                         float red, float green, float blue, float alpha) {
            int overlay = com.hexhaki.piece.client.FormHurt.overlay();
            boolean glow = this.glows(quad);
            int light = glow ? FULL_BRIGHT : packedLight;
            for (GeoVertex vertex : quad.vertices()) {
                Vector3f v = vertex.position();
                Vector3f q = pose.transformPosition(this.point.set(v.x, v.y, v.z));
                if (glow) {
                    this.lit++;
                    this.sx += q.x;
                    this.sy += q.y;
                    this.sz += q.z;
                }
                buffer.m_5954_(q.x, q.y, q.z, red, green, blue, alpha, vertex.texU(), vertex.texV(), overlay, light, normal.x, normal.y,
                    normal.z);
            }
        }
    }

    @Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
    public static final class Registration {
        private Registration() {
        }

        @SubscribeEvent
        public static void wildRenderers(EntityRenderersEvent.RegisterRenderers event) {
            for (WildKind kind : WildKind.values()) {
                if (kind.sea) {
                    event.registerEntityRenderer(PieceEntities.WILD_FISH.get(kind).get(), c -> new WildRenderer<>(c, kind));
                } else {
                    event.registerEntityRenderer(PieceEntities.WILD.get(kind).get(), c -> new WildRenderer<>(c, kind));
                }
            }
        }
    }
}
