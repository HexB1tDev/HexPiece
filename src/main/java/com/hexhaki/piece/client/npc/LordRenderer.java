package com.hexhaki.piece.client.npc;

import com.hexhaki.piece.PieceEntities;
import com.hexhaki.piece.lord.LordAnims;
import com.hexhaki.piece.lord.LordLook;
import com.hexhaki.piece.lord.LordModel;
import com.hexhaki.piece.lord.LordPose;
import com.hexhaki.piece.lord.LordRules;
import com.hexhaki.piece.lord.LordTrail;
import com.hexhaki.piece.npc.LordOfTheCoast;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/**
 * 4.2.4: the Lord of the Coast drawn: the owner's own mesh skinned on the CPU each frame by lord/LordPose (their armature, their weights)
 * and posed by their own animations, mixed as it moves: the swim's S-wave as it swims, the coiled idle as it slows, the bite, lunge and
 * jump (the one-shot the server says) over both, eased in and out. Its texture the owner's own or a colour variant (its seed), its size its
 * seed's; shaded by a light of its own over the world's light. The inside of the mouth (teeth, tongue, gums) is left out further than
 * {@link #INSIDE_WITHIN} blocks.
 * 4.2.5 (the owner: "The Lords of The Coast are stiff, they barely swim ... they're way too small"): the swim wave runs as long as it
 * moves at all, at the pace it swims (lord/LordRules.swimRate: the wave a little faster than the body, so it never slides), and its body
 * follows the way its head swam (lord/LordTrail: the head at the box, every part behind it where the head was, turned as the head was
 * there; the wave riding on that line), so it bends round its turns and its dives as a sea serpent does; coiled (slowing, striking) the
 * model is held as the owner posed it, turned to its heading.
 */
public final class LordRenderer extends EntityRenderer<LordOfTheCoast> {
    static final ResourceLocation[] TEXTURES = new ResourceLocation[LordRules.VARIANTS];
    /** A light of its own (model shading over the world's light): from above, a little ahead and to the side. */
    static final float[] LIGHT = {0.36F, 0.86F, 0.36F};
    static final float SHADE = 0.42F;
    static final double INSIDE_WITHIN = 128.0;
    private static final Map<Integer, State> STATES = new HashMap<>();

    static {
        for (int i = 0; i < LordRules.VARIANTS; i++) {
            TEXTURES[i] = ResourceLocation.m_214293_("hexhaki", "textures/piece/lord/lord_" + i + ".png");
        }
    }

    /** Each Lord's own on this client: how it looks as it moves (lord/LordLook: its swim, its swim clip's pace, its way), its posed mesh. */
    static final class State {
        final LordLook look = new LordLook();
        LordPose pose;
        float[] pos;
        float[] nrm;
        float[] out;
        float[] outN;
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
        com.hexhaki.piece.client.FormHurt.of(lord); // 4.9.2: its hurt flash for its triangles (emit)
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
            st.out = new float[model.vertices() * 3];
            st.outN = new float[model.vertices() * 3];
        }
        if (STATES.size() > 8) {
            STATES.keySet().removeIf(id -> lord.m_9236_().m_6815_(id) == null);
        }
        double size = lord.size();
        double lift = LordRules.HEIGHT * 0.5;
        int tick = lord.f_19797_;
        st.look.tick(tick, lord.m_20185_(), lord.m_20186_(), lord.m_20189_(), lord.f_19854_, lord.f_19855_, lord.f_19856_, lift, size,
            lord.m_20069_() && lord.shot() != LordAnims.JUMP);
        double swim = st.look.swim(partial);
        double seconds = (tick + partial) / 20.0;
        double swimSeconds = st.look.swimSeconds(partial);
        // the one-shot the server says: eased in over 3 ticks, out over its last 5
        int shot = lord.shot();
        double shotSeconds = 0.0;
        double weight = 0.0;
        double rear = 0.0;
        if (shot >= 0 && shot < anims.names.length) {
            long now = lord.m_9236_().m_46467_() & 0x3FFFFFFF;
            double age = ((now - lord.shotStart()) & 0x3FFFFFFF) + partial;
            double length = anims.seconds(shot) * 20.0;
            shotSeconds = age / 20.0;
            weight = smooth(age / 3.0) * smooth((length - age) / 5.0);
            rear = LordRules.rear(shot, age) * LordRules.REAR * size; // 4.3.2: the head rears and snaps as it strikes
        }
        LordPose pose = st.pose;
        pose.mix(anims, swim, seconds, swimSeconds, shot, shotSeconds, weight);
        pose.skin(st.pos, st.nrm);
        // its heading: turned to its yaw, tilted as it dives or climbs (coiled, mostly level)
        float bodyYaw = lord.f_20884_ + wrap(lord.f_20883_ - lord.f_20884_) * partial;
        float pitch = lord.f_19860_ + (lord.m_146909_() - lord.f_19860_) * partial;
        double yaw = Math.toRadians(bodyYaw);
        double tilt = Math.toRadians(pitch * (1.0 - pose.coil * 0.8));
        double fx = -Math.sin(yaw) * Math.cos(tilt);
        double fy = -Math.sin(tilt);
        double fz = Math.cos(yaw) * Math.cos(tilt);
        // 4.3.2: out of the water (a breach), its head points the way it flies, the neck following it up and back down
        double[] flight = LordRules.flight(fx, fy, fz, lord.m_20185_() - lord.f_19854_, lord.m_20186_() - lord.f_19855_, lord.m_20189_() - lord.f_19856_,
            !lord.m_20069_());
        fx = flight[0];
        fy = flight[1];
        fz = flight[2];
        double ox = lord.f_19854_ + (lord.m_20185_() - lord.f_19854_) * partial;
        double oy = lord.f_19855_ + (lord.m_20186_() - lord.f_19855_) * partial;
        double oz = lord.f_19856_ + (lord.m_20189_() - lord.f_19856_) * partial;
        double follow = swim; // 4.3.2: it strikes as it swims (the body stays on its way)
        st.look.trail.frame(ox, oy, oz, 0.0, lift, 0.0, fx, fy, fz, follow, LordRules.LENGTH * size + 4.0, LordTrail.SMOOTH * size, rear,
            LordRules.NECK * size, 3.0 * size);
        LordLook.lay(model, pose, size, st.pos, st.nrm, st.look.trail, st.out, st.outN);
        stack.m_85836_();
        float[] m = affine(stack.m_85850_().m_252922_());
        stack.m_85849_();
        boolean inside = Minecraft.m_91087_().f_91063_.m_109153_().m_90583_().m_82557_(lord.m_20182_()) < INSIDE_WITHIN * INSIDE_WITHIN;
        VertexConsumer out = buffers.m_6299_(RenderType.m_110458_(m_5478_(lord)));
        emit(model, st.out, st.outN, m, out, light, inside);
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
        // 4.9.2 (the owner: "they are not flashing red when hit, which keeps the player guessing"): the game's red hurt flash (FormHurt:
        // set from the Lord being drawn), never the plain no-overlay it always drew
        int overlay = com.hexhaki.piece.client.FormHurt.overlay();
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
                    shade, shade, shade, 1.0F, uv[k * 2], uv[k * 2 + 1], overlay, light, 0.0F, 1.0F, 0.0F);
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
