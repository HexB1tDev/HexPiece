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
package com.hexhaki.piece.client.magu;

import com.hexhaki.fruit.Fruit;
import com.hexhaki.fruit.FruitMove;
import com.hexhaki.fruit.client.ClientKit;
import com.hexhaki.piece.client.sword.SwordLayer;
import com.hexhaki.piece.magu.LavaArms;
import com.hexhaki.piece.magu.LavaRock;
import com.hexhaki.piece.server.MaguKit;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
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
 * The Magu Magu no Mi on the body (client/magu/MaguFx puts it in the original's ClientKits): its moves for the panel and the log, and the
 * arms of lava rock (magu/LavaArms), laid on the arms at the very pose the game draws them in, folded at the elbow with them, for everybody
 * who sees them and in one's own first person alike. The melt in the cracks glows in the dark; the crust takes the world's light. No stance
 * at all: between moves the body is the game's own.
 */
final class MaguClient implements ClientKit {
    private static final ResourceLocation WHITE = ResourceLocation.m_214293_("hexhaki", "textures/piece/white.png");
    private static final float PX = 1.0F / 16.0F;
    private static final int BRIGHT = 0xF000F0;

    @Override
    public Fruit fruit() {
        return Fruit.MAGU;
    }

    @Override
    public List<FruitMove> moves() {
        return MaguKit.MOVES;
    }

    @Override
    public String stance(AbstractClientPlayer player, CompoundTag state, long now) {
        return null;
    }

    /** The rock's faces into an entity buffer: placed and shaded already; lit as if they all looked at the sky. */
    private static final class Writer implements LavaRock.Faces {
        VertexConsumer buffer;
        int light;
        final float[] up = {0.0F, 1.0F, 0.0F};

        @Override
        public void face(double[] xyz, int[] argb, double[] normal, boolean glows) {
            int lit = glows ? BRIGHT : this.light;
            for (int k = 0; k < 4; k++) {
                int c = argb[k];
                this.buffer.m_5483_(xyz[k * 3], xyz[k * 3 + 1], xyz[k * 3 + 2]).m_6122_(c >> 16 & 255, c >> 8 & 255, c & 255, c >>> 24)
                    .m_7421_(0.5F, 0.5F).m_86008_(OverlayTexture.f_118083_).m_85969_(lit).m_5601_(this.up[0], this.up[1], this.up[2]).m_5752_();
            }
        }
    }

    private static final Writer OUT = new Writer();
    private static final LavaRock.Frame UPPER = new LavaRock.Frame();
    private static final LavaRock.Frame LOWER = new LavaRock.Frame();

    /** The world's light on the crust, never darker than the melt beside it makes it. */
    private static int light(int packed) {
        return packed & 0xFFFF0000 | Math.max(packed & 0xFFFF, 9 << 4);
    }

    /** The pose stack's frame into {@code out}, its unit a model pixel, mirrored for a left arm. */
    private static void frame(PoseStack pose, boolean mirrored, boolean inWorld, LavaRock.Frame out) {
        Matrix4f matrix = pose.m_85850_().m_252922_();
        Vector3f o = matrix.transformPosition(new Vector3f(0.0F, 0.0F, 0.0F));
        for (int c = 0; c < 3; c++) {
            Vector3f a = matrix.transformPosition(new Vector3f(c == 0 ? 1.0F : 0.0F, c == 1 ? 1.0F : 0.0F, c == 2 ? 1.0F : 0.0F));
            double sign = c == 0 && mirrored ? -PX : PX;
            out.m[c] = (a.x - o.x) * sign;
            out.m[4 + c] = (a.y - o.y) * sign;
            out.m[8 + c] = (a.z - o.z) * sign;
        }
        out.m[3] = o.x;
        out.m[7] = o.y;
        out.m[11] = o.z;
        out.cull = inWorld;
        for (int i = 0; i < 3; i++) {
            out.up[i] = OUT.up[i];
        }
    }

    @Override
    public void renderBody(PoseStack pose, MultiBufferSource buffers, int light, AbstractClientPlayer player, PlayerModel<AbstractClientPlayer> model,
                           CompoundTag state, float partial, boolean inWorld) {
        if (!MaguFx.arms(player, partial)) {
            return;
        }
        // the body's own up, as it is placed in the view
        Matrix4f matrix = pose.m_85850_().m_252922_();
        Vector3f o = matrix.transformPosition(new Vector3f(0.0F, 0.0F, 0.0F));
        Vector3f u = matrix.transformPosition(new Vector3f(0.0F, -1.0F, 0.0F));
        float l = (float) Math.max(1.0E-6, Math.sqrt((u.x - o.x) * (u.x - o.x) + (u.y - o.y) * (u.y - o.y) + (u.z - o.z) * (u.z - o.z)));
        OUT.up[0] = (u.x - o.x) / l;
        OUT.up[1] = (u.y - o.y) / l;
        OUT.up[2] = (u.z - o.z) / l;
        OUT.buffer = buffers.m_6299_(RenderType.m_110458_(WHITE));
        OUT.light = light(light);
        double time = MaguFx.time(partial);
        for (int side = 0; side < 2; side++) {
            boolean right = side == 0;
            ModelPart part = right ? model.f_102811_ : model.f_102812_;
            if (!part.f_104207_) {
                continue;
            }
            pose.m_85836_();
            part.m_104299_(pose);
            frame(pose, !right, inWorld, UPPER);
            float[] bend = SwordLayer.bend(player, right ? "rightArm" : "leftArm");
            SwordLayer.bendAbout(pose, 0.25F, bend[0], bend[1]);
            frame(pose, !right, inWorld, LOWER);
            LavaArms.draw(OUT, UPPER, LOWER, right ? MaguFx.RIGHT : MaguFx.LEFT, 99.0, time);
            pose.m_85849_();
        }
        OUT.buffer = null;
    }

    /** The game's hand stays: the rock is drawn on whichever arm is drawn ({@link #own}). */
    @Override
    public boolean firstPerson(PoseStack pose, MultiBufferSource buffers, int light, AbstractClientPlayer player, float partial) {
        return false;
    }

    /**
     * The rock on one's own arm in the first person, at the very pose the arm itself is drawn in (Forge's arm event: client/ArmsPass's arms, or
     * the game's own hand, its swing and its rise with it): the part's pivot and its sway, then the arm.
     */
    static void own(PoseStack pose, MultiBufferSource buffers, int light, AbstractClientPlayer player, boolean right, double[] arm, double time) {
        if (arm[LavaArms.FORE] <= 0.02) {
            return;
        }
        boolean slim = "slim".equals(player.m_108564_());
        pose.m_85836_();
        try {
            pose.m_85837_((right ? -5.0 : 5.0) * PX, (slim ? 2.5 : 2.0) * PX, 0.0);
            pose.m_252781_(Axis.f_252403_.m_252961_(right ? 0.1F : -0.1F));
            OUT.buffer = buffers.m_6299_(RenderType.m_110458_(WHITE));
            OUT.light = light(light);
            double look = Math.toRadians(player.m_146909_());
            OUT.up[0] = 0.0F;
            OUT.up[1] = (float) Math.cos(look);
            OUT.up[2] = (float) Math.sin(look);
            frame(pose, !right, true, LOWER);
            LavaArms.draw(OUT, LOWER, LOWER, arm, MaguFx.OWN, time);
        } finally {
            OUT.buffer = null;
            pose.m_85849_();
        }
    }
}
