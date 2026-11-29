package com.hexhaki.piece.client.npc;

import com.hexhaki.piece.PieceEntities;
import com.hexhaki.piece.lord.LordAnims;
import com.hexhaki.piece.lord.LordModel;
import com.hexhaki.piece.lord.LordPose;
import com.hexhaki.piece.lord.LordRules;
import com.hexhaki.piece.npc.LordOfTheCoast;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/**
 * 4.2.4: the Lord of the Coast drawn: the owner's own mesh skinned on the CPU each frame by lord/LordPose (their armature, their weights)
 * and posed by their own animations, mixed as it moves: the swim's S-wave as fast as it swims, the coiled idle as it slows, the bite,
 * lunge and jump (the one-shot the server says) over both, eased in and out. Its texture the owner's own or a colour variant (its seed),
 * its size its seed's (1 to 1.5 times the owner's 18 blocks); turned to its heading and tilted as it dives or climbs; shaded by a light of
 * its own over the world's light. The inside of the mouth (teeth, tongue, gums) is left out further than {@link #INSIDE_WITHIN} blocks.
 */
public final class LordRenderer extends EntityRenderer<LordOfTheCoast> {
    static final ResourceLocation[] TEXTURES = new ResourceLocation[LordRules.VARIANTS];
    /** A light of its own (model shading over the world's light): from above, a little ahead and to the side. */
    static final float[] LIGHT = {0.36F, 0.86F, 0.36F};
    static final float SHADE = 0.42F;
    static final double INSIDE_WITHIN = 40.0;
    private static final Map<Integer, State> STATES = new HashMap<>();

    static {
        for (int i = 0; i < LordRules.VARIANTS; i++) {
            TEXTURES[i] = ResourceLocation.m_214293_("hexhaki", "textures/piece/lord/lord_" + i + ".png");
        }
    }

    /** Each Lord's own on this client: how much it swims (eased from its speed each tick), its posed mesh. */
    static final class State {
        int tick = Integer.MIN_VALUE;
        double swim;
        double swimO;
        LordPose pose;
        float[] pos;
        float[] nrm;
    }

    public LordRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public ResourceLocation m_5478_(LordOfTheCoast lord) {
        return TEXTURES[Math.floorMod(lord.variant(), TEXTURES.length)];
    }

    static double smooth(double t) {
        t = Math.max(0.0, Math.min(1.0, t));
        return t * t * (3.0 - 2.0 * t);
    }

    @Override
    public void m_7392_(LordOfTheCoast lord, float yaw, float partial, PoseStack stack, MultiBufferSource buffers, int light) {
        try {
            draw(lord, partial, stack, buffers, light);
        } catch (RuntimeException failure) {
            // a sea king that cannot be drawn never stops the frame
        }
    }

    void draw(LordOfTheCoast lord, float partial, PoseStack stack, MultiBufferSource buffers, int light) {
        LordModel model = LordModel.get();
        LordAnims anims = LordAnims.get();
        if (model == null || anims == null || lord.m_9236_() == null) {
            return;
        }
        State st = STATES.computeIfAbsent(lord.m_19879_(), id -> new State());
        if (st.pose == null) {
            st.pose = new LordPose(model);
            st.pos = new float[model.vertices() * 3];
            st.nrm = new float[model.vertices() * 3];
        }
        if (STATES.size() > 8) {
            STATES.keySet().removeIf(id -> lord.m_9236_().m_6815_(id) == null);
        }
        int tick = lord.f_19797_;
        if (tick != st.tick) {
            // how much it swims: its speed through the water, eased (the coiled idle when it slows, the S-wave at speed)
            double dx = lord.m_20185_() - lord.f_19854_;
            double dz = lord.m_20189_() - lord.f_19856_;
            double speed = Math.sqrt(dx * dx + dz * dz);
            double want = smooth((speed - 0.03) / 0.09);
            st.swimO = st.tick == Integer.MIN_VALUE ? want : st.swim;
            st.swim = st.tick == Integer.MIN_VALUE ? want : st.swim + (want - st.swim) * 0.15;
            st.tick = tick;
        }
        double swim = st.swimO + (st.swim - st.swimO) * partial;
        double seconds = (tick + partial) / 20.0;
        // the one-shot the server says: eased in over 3 ticks, out over its last 5
        int shot = lord.shot();
        double shotSeconds = 0.0;
        double weight = 0.0;
        if (shot >= 0 && shot < anims.names.length) {
            long now = lord.m_9236_().m_46467_() & 0x3FFFFFFF;
            double age = ((now - lord.shotStart()) & 0x3FFFFFFF) + partial;
            double length = anims.seconds(shot) * 20.0;
            shotSeconds = age / 20.0;
            weight = smooth(age / 3.0) * smooth((length - age) / 5.0);
        }
        LordPose pose = st.pose;
        pose.mix(anims, swim, seconds, seconds, shot, shotSeconds, weight);
        pose.skin(st.pos, st.nrm);
        stack.m_85836_();
        float bodyYaw = lord.f_20884_ + wrap(lord.f_20883_ - lord.f_20884_) * partial;
        float pitch = lord.f_19860_ + (lord.m_146909_() - lord.f_19860_) * partial;
        stack.m_252781_(Axis.f_252436_.m_252977_(-bodyYaw));
        stack.m_252880_(0.0F, LordRules.HEIGHT * 0.5F, 0.0F);
        stack.m_252781_(Axis.f_252529_.m_252977_(pitch * (1.0F - (float) pose.coil * 0.8F)));
        stack.m_252781_(Axis.f_252436_.m_252977_((float) Math.toDegrees(pose.yaw())));
        float s = (float) (lord.size() / 16.0);
        stack.m_85841_(s, s, s);
        double[] mid = pose.middle();
        stack.m_252880_((float) -mid[0], (float) -mid[1], (float) -mid[2]);
        Matrix4f matrix = stack.m_85850_().m_252922_();
        float[] m = affine(matrix);
        stack.m_85849_();
        boolean inside = Minecraft.m_91087_().f_91063_.m_109153_().m_90583_().m_82557_(lord.m_20182_()) < INSIDE_WITHIN * INSIDE_WITHIN;
        VertexConsumer out = buffers.m_6299_(RenderType.m_110458_(m_5478_(lord)));
        emit(model, st.pos, st.nrm, m, out, light, inside);
    }

    static float wrap(float degrees) {
        float d = degrees % 360.0F;
        if (d >= 180.0F) {
            d -= 360.0F;
        }
        if (d < -180.0F) {
            d += 360.0F;
        }
        return d;
    }

    /** The pose matrix as 12 floats (3 rows: x, y, z, then the move), read through transformPosition. */
    static float[] affine(Matrix4f matrix) {
        Vector3f o = matrix.transformPosition(new Vector3f(0.0F, 0.0F, 0.0F));
        Vector3f x = matrix.transformPosition(new Vector3f(1.0F, 0.0F, 0.0F));
        Vector3f y = matrix.transformPosition(new Vector3f(0.0F, 1.0F, 0.0F));
        Vector3f z = matrix.transformPosition(new Vector3f(0.0F, 0.0F, 1.0F));
        return new float[] {x.x - o.x, y.x - o.x, z.x - o.x, o.x, x.y - o.y, y.y - o.y, z.y - o.y, o.y, x.z - o.z, y.z - o.z, z.z - o.z, o.z};
    }

    /** Every triangle as a quad (its last corner twice), each corner its uv, its shade by its turned normal, the world's light. */
    static void emit(LordModel model, float[] pos, float[] nrm, float[] m, VertexConsumer out, int light, boolean inside) {
        // the normal's turn: the matrix's rows normalised (it is a rotation times one scale)
        float sx = (float) Math.sqrt(m[0] * m[0] + m[4] * m[4] + m[8] * m[8]);
        float inv = sx < 1.0E-9F ? 1.0F : 1.0F / sx;
        int[] tris = model.triangles;
        float[] uv = model.uv;
        int count = model.triangleCount();
        for (int t = 0; t < count; t++) {
            if (!inside && model.part[t] == LordModel.INSIDE) {
                continue;
            }
            for (int c = 0; c < 4; c++) {
                int k = tris[t * 3 + Math.min(c, 2)];
                float x = pos[k * 3];
                float y = pos[k * 3 + 1];
                float z = pos[k * 3 + 2];
                float nx = nrm[k * 3];
                float ny = nrm[k * 3 + 1];
                float nz = nrm[k * 3 + 2];
                float wx = (m[0] * nx + m[1] * ny + m[2] * nz) * inv;
                float wy = (m[4] * nx + m[5] * ny + m[6] * nz) * inv;
                float wz = (m[8] * nx + m[9] * ny + m[10] * nz) * inv;
                float d = Math.abs(wx * LIGHT[0] + wy * LIGHT[1] + wz * LIGHT[2]);
                float shade = SHADE + (1.0F - SHADE) * Math.min(1.0F, d);
                out.m_5954_(m[0] * x + m[1] * y + m[2] * z + m[3], m[4] * x + m[5] * y + m[6] * z + m[7], m[8] * x + m[9] * y + m[10] * z + m[11],
                    shade, shade, shade, 1.0F, uv[k * 2], uv[k * 2 + 1], OverlayTexture.f_118083_, light, 0.0F, 1.0F, 0.0F);
            }
        }
    }

    @Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
    public static final class Registration {
        private Registration() {
        }

        @SubscribeEvent
        public static void lordRenderers(EntityRenderersEvent.RegisterRenderers event) {
            event.registerEntityRenderer(PieceEntities.LORD.get(), LordRenderer::new);
        }
    }
}
