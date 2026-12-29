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
package com.hexhaki.piece.client.supa;

import com.hexhaki.fruit.Fruit;
import com.hexhaki.fruit.FruitMove;
import com.hexhaki.fruit.client.ClientKit;
import com.hexhaki.piece.client.sword.BladeCoatClient;
import com.hexhaki.piece.client.sword.SwordLayer;
import com.hexhaki.piece.server.SupaKit;
import com.hexhaki.piece.supa.SupaSteel;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/**
 * The Supa Supa no Mi on the body: its moves for the panel and the log, and its steel (supa/SupaSteel) drawn on the limbs as the game poses
 * them. Every blade stands on the bent half of its limb, the forearm or the shin, so it follows the elbow and the knee; it grows out of the
 * limb and slides back into it (client/supa/SupaFx keeps how far each is out). The metal is shaded for the eye that sees it, then lit by the
 * world like any other thing the player wears.
 */
final class SupaClient implements ClientKit {
    private static final ResourceLocation WHITE = ResourceLocation.m_214293_("hexhaki", "textures/piece/white.png");
    private static final float PX = 1.0F / 16.0F;
    /** The body's box each of SupaSteel.BOXES is on: 0 the head, 1 the torso, 2 the right arm, 3 the left, 4 the right leg, 5 the left. */
    private static final int[] LIMB = {0, 1, 1, 2, 2, 3, 3, 4, 4, 5, 5};
    private static final String[] BEND = {null, null, "rightArm", "leftArm", "rightLeg", "leftLeg"};

    @Override
    public Fruit fruit() {
        return Fruit.SUPA;
    }

    @Override
    public List<FruitMove> moves() {
        return SupaKit.MOVES;
    }

    @Override
    public String stance(AbstractClientPlayer player, CompoundTag state, long now) {
        return null;
    }

    /** SupaSteel's plates into an entity buffer: placed already, shaded already; only the world's light is still to come. */
    static final class Writer implements SupaSteel.Plates {
        VertexConsumer buffer;
        int light;
        /** The world's up on the eye's axes: the metal's own shading stands, so its faces are lit as if they all looked at the sky. */
        final float[] up = {0.0F, 1.0F, 0.0F};
        /** Plates seen through (a steel head's face), kept for {@link #end}: the solid metal's buffer does not blend. */
        private final List<double[]> thin = new ArrayList<>();
        private final List<int[]> tints = new ArrayList<>();

        /** The see-through plates, after all the solid ones. */
        void end(MultiBufferSource buffers) {
            if (!this.thin.isEmpty()) {
                this.buffer = buffers.m_6299_(RenderType.m_110473_(WHITE));
                for (int i = 0; i < this.thin.size(); i++) {
                    double[] p = this.thin.get(i);
                    this.write(java.util.Arrays.copyOfRange(p, 0, 12), java.util.Arrays.copyOfRange(p, 12, 24), this.tints.get(i));
                }
                this.thin.clear();
                this.tints.clear();
            }
            this.buffer = null;
        }

        @Override
        public void plate(double[] xyz, double[] normals, int[] argb) {
            if (argb[0] >>> 24 < 255) {
                double[] p = java.util.Arrays.copyOf(xyz, 24);
                System.arraycopy(normals, 0, p, 12, 12);
                this.thin.add(p);
                this.tints.add(argb.clone());
                return;
            }
            this.write(xyz, normals, argb);
        }

        private void write(double[] xyz, double[] normals, int[] argb) {
            for (int k = 0; k < 4; k++) {
                int c = argb[k];
                float nx = (float) normals[k * 3] * 0.2F + this.up[0];
                float ny = (float) normals[k * 3 + 1] * 0.2F + this.up[1];
                float nz = (float) normals[k * 3 + 2] * 0.2F + this.up[2];
                float l = (float) Math.max(1.0E-4, Math.sqrt(nx * nx + ny * ny + nz * nz));
                this.buffer.m_5483_(xyz[k * 3], xyz[k * 3 + 1], xyz[k * 3 + 2]).m_6122_(c >> 16 & 255, c >> 8 & 255, c & 255, c >>> 24)
                    .m_7421_(0.5F, 0.5F).m_86008_(OverlayTexture.f_118083_).m_85969_(this.light).m_5601_(nx / l, ny / l, nz / l).m_5752_();
            }
        }
    }

    private static final Writer OUT = new Writer();
    private static final SupaSteel.Frame FRAME = new SupaSteel.Frame();

    /** The pose stack's frame into {@link #FRAME} (its unit a block: the steel is given in model pixels). */
    private static void frame(PoseStack pose, boolean mirrored) {
        Matrix4f matrix = pose.m_85850_().m_252922_();
        Vector3f o = matrix.transformPosition(new Vector3f(0.0F, 0.0F, 0.0F));
        for (int c = 0; c < 3; c++) {
            Vector3f a = matrix.transformPosition(new Vector3f(c == 0 ? 1.0F : 0.0F, c == 1 ? 1.0F : 0.0F, c == 2 ? 1.0F : 0.0F));
            double sign = c == 0 && mirrored ? -PX : PX;
            FRAME.m[c] = (a.x - o.x) * sign;
            FRAME.m[4 + c] = (a.y - o.y) * sign;
            FRAME.m[8 + c] = (a.z - o.z) * sign;
        }
        FRAME.m[3] = o.x;
        FRAME.m[7] = o.y;
        FRAME.m[11] = o.z;
    }

    /** The limb's own frame, its lower half's when {@code lower}: turned as the game turns the part, folded where it folds it. */
    private static void limb(PoseStack pose, AbstractClientPlayer player, ModelPart part, int limb, boolean lower) {
        part.m_104299_(pose);
        if (lower && BEND[limb] != null) {
            float[] bend = SwordLayer.bend(player, BEND[limb]);
            SwordLayer.bendAbout(pose, limb < 4 ? 0.25F : 0.375F, bend[0], bend[1]);
        }
    }

    /** The layer is handed the upper body's lean: what stands on the hips and the legs does not lean with it. */
    private static void upright(PoseStack pose, AbstractClientPlayer player) {
        float[] body = SwordLayer.bend(player, "body");
        SwordLayer.bendAbout(pose, 0.375F, body[0], -body[1]);
    }

    @Override
    public void renderBody(PoseStack pose, MultiBufferSource buffers, int light, AbstractClientPlayer player, PlayerModel<AbstractClientPlayer> model,
                           CompoundTag state, float partial, boolean inWorld) {
        SupaFx.Body body = SupaFx.body(player.m_19879_());
        if (body == null || !body.any()) {
            return;
        }
        boolean slim = "slim".equals(player.m_108564_());
        OUT.buffer = buffers.m_6299_(RenderType.m_110458_(WHITE));
        OUT.light = light;
        // a figure on a screen has its y running down
        FRAME.view[4] = inWorld ? 1.0 : -1.0;
        frame(pose, false);
        float l = (float) Math.sqrt(FRAME.m[1] * FRAME.m[1] + FRAME.m[5] * FRAME.m[5] + FRAME.m[9] * FRAME.m[9]);
        OUT.up[0] = (float) -FRAME.m[1] / l;
        OUT.up[1] = (float) -FRAME.m[5] / l;
        OUT.up[2] = (float) -FRAME.m[9] / l;
        FRAME.coat = BladeCoatClient.progress(player);
        ModelPart[] parts = {model.f_102808_, model.f_102810_, model.f_102811_, model.f_102812_, model.f_102813_, model.f_102814_};
        double steel = body.steel(partial);
        if (steel > 0.0) {
            FRAME.heat = body.stored * 0.16;
            for (int i = 0; i < SupaSteel.BOXES.length; i++) {
                int limb = LIMB[i];
                if (!parts[limb].f_104207_) {
                    continue;
                }
                pose.m_85836_();
                if (limb > 3 || i == 2) {
                    upright(pose, player);
                }
                limb(pose, player, parts[limb], limb, i > 2 && i % 2 == 0);
                boolean left = limb == 3 || limb == 5;
                frame(pose, left);
                double[] box = SupaSteel.BOXES[i];
                if (slim && (limb == 2 || limb == 3)) {
                    box = box.clone();
                    box[0] += 1.0;
                }
                SupaSteel.skin(OUT, FRAME, box, SupaSteel.climbed(i, steel), i == 0 ? 0.45 : 0.0);
                SupaSteel.Mount fin = SupaSteel.fin(i);
                if (fin != null) {
                    SupaSteel.blade(OUT, FRAME, SupaSteel.FIN, fin, SupaSteel.finned(i, steel), 1.0);
                }
                pose.m_85849_();
            }
        }
        FRAME.heat = body.heat(partial);
        for (int side = 0; side < 2; side++) {
            boolean right = side == 0;
            if (body.arms() && parts[2 + side].f_104207_) {
                pose.m_85836_();
                limb(pose, player, parts[2 + side], 2 + side, true);
                frame(pose, !right);
                arm(body, partial, right, slim);
                pose.m_85849_();
            }
            double skates = body.out(3, partial);
            if (skates > 0.0 && parts[4 + side].f_104207_) {
                pose.m_85836_();
                upright(pose, player);
                limb(pose, player, parts[4 + side], 4 + side, true);
                frame(pose, !right);
                SupaSteel.blade(OUT, FRAME, SupaSteel.SKATE, SupaSteel.SKATE_MOUNT, skates, 1.0);
                pose.m_85849_();
            }
        }
        OUT.end(buffers);
        FRAME.heat = 0.0;
    }

    /** What the forearm whose frame is set carries now. */
    private static void arm(SupaFx.Body body, float partial, boolean right, boolean slim) {
        double blade = body.out(0, partial);
        double claws = body.out(1, partial);
        double drill = body.out(2, partial);
        double grown = right ? body.grown(partial) : 1.0;
        SupaSteel.sleeve(OUT, FRAME, Math.max(blade, Math.max(claws, drill)), slim);
        SupaSteel.blade(OUT, FRAME, SupaSteel.ARM, slim ? SupaSteel.ARM_MOUNT_SLIM : SupaSteel.ARM_MOUNT, blade, grown);
        SupaSteel.claws(OUT, FRAME, claws, slim);
        SupaSteel.drill(OUT, FRAME, SupaFx.time(partial) * SupaSteel.DRILL_SPIN * (right ? 1.0 : -1.0), drill, slim);
    }

    /** The game's hand stays: the steel is drawn on whichever arm is drawn ({@link #own}). */
    @Override
    public boolean firstPerson(PoseStack pose, MultiBufferSource buffers, int light, AbstractClientPlayer player, float partial) {
        return false;
    }

    /**
     * The steel on one's own arm in the first person, at the very pose the arm itself is drawn in (Forge's arm event: client/ArmsPass's arms, or
     * the game's own hand, its swing and its rise with it): the part's pivot and its sway, then the forearm's blades, and Spider's skin.
     */
    static void own(PoseStack pose, MultiBufferSource buffers, int light, AbstractClientPlayer player, boolean right, float partial) {
        SupaFx.Body body = SupaFx.body(player.m_19879_());
        if (body == null || !body.any()) {
            return;
        }
        boolean slim = "slim".equals(player.m_108564_());
        double steel = body.steel(partial);
        if (!body.arms() && steel <= 0.0) {
            return;
        }
        pose.m_85836_();
        try {
            pose.m_85837_((right ? -5.0 : 5.0) * PX, (slim ? 2.5 : 2.0) * PX, 0.0);
            pose.m_252781_(Axis.f_252403_.m_252961_(right ? 0.1F : -0.1F));
            OUT.buffer = buffers.m_6299_(RenderType.m_110458_(WHITE));
            OUT.light = light;
            double look = Math.toRadians(player.m_146909_());
            OUT.up[0] = 0.0F;
            OUT.up[1] = (float) Math.cos(look);
            OUT.up[2] = (float) Math.sin(look);
            FRAME.view[4] = 1.0;
            FRAME.coat = BladeCoatClient.progress(player);
            frame(pose, !right);
            if (steel > 0.0) {
                FRAME.heat = body.stored * 0.16;
                for (int half = 0; half < 2; half++) {
                    int part = (right ? 3 : 5) + half;
                    double[] box = SupaSteel.BOXES[part];
                    if (slim) {
                        box = box.clone();
                        box[0] += 1.0;
                    }
                    SupaSteel.skin(OUT, FRAME, box, SupaSteel.climbed(part, steel), 0.0);
                }
            }
            if (body.arms()) {
                FRAME.heat = body.heat(partial);
                arm(body, partial, right, slim);
            }
        } finally {
            FRAME.heat = 0.0;
            OUT.end(buffers);
            pose.m_85849_();
        }
    }
}
