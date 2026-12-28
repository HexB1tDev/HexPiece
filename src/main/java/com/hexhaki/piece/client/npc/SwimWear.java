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
package com.hexhaki.piece.client.npc;

import com.hexhaki.piece.client.render.CurvedBody;
import com.hexhaki.piece.client.render.FemaleFigure;
import com.hexhaki.piece.npc.Bathes;
import com.hexhaki.piece.npc.Gesture;
import com.hexhaki.piece.npc.Swim;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

/**
 * Swimwear on whoever wears it (npc/Swim): the renderer takes the person's skin without clothes ({@link #skin}, the same face and hair), and
 * this layer lays the suit over it in its colour, a woman's top over her bust as the bust itself is shaped, so it sits where the chest is on
 * every figure. {@link #towel} is what they lie on.
 */
final class SwimWear<T extends LivingEntity & Bathes> extends RenderLayer<T, PlayerModel<T>> {
    private static final ResourceLocation[] SHEETS = new ResourceLocation[Swim.WOMEN + Swim.MEN];
    private static final Map<ResourceLocation, ResourceLocation> BARE = new HashMap<>();
    /** The towel: how wide it is, how far it reaches ahead of the hips and behind them, how thick it is (blocks); its weave on the sheets. */
    private static final float WIDE = 0.40F;
    private static final float AHEAD = 0.84F;
    private static final float BEHIND = 1.12F;
    private static final float THICK = 0.022F;
    private static final float U0 = 56.0F / 64.0F;
    private static final float V0 = 16.0F / 64.0F;
    private static final float V1 = 48.0F / 64.0F;
    /** It is rolled out in this many ticks as one gets down, and rolled up again as one rises. */
    private static final float ROLLS = 11.0F;

    static {
        for (int i = 0; i < SHEETS.length; i++) {
            SHEETS[i] = ResourceLocation.m_214293_("hexhaki", "textures/piece/npc/swim_" + i + ".png");
        }
    }

    SwimWear(RenderLayerParent<T, PlayerModel<T>> parent) {
        super(parent);
    }

    /** {@code body}'s skin: {@code clothed}, or the same person's under swimwear ({@code look}: "pirate_3"). */
    static ResourceLocation skin(Bathes body, ResourceLocation clothed, String side, int look) {
        return body.swimwear() == 0 ? clothed
            : BARE.computeIfAbsent(clothed, k -> ResourceLocation.m_214293_("hexhaki", "textures/piece/npc/" + side + "_" + look + "_swim.png"));
    }

    /** The sheet {@code outfit} is drawn from. */
    static ResourceLocation sheet(int outfit) {
        return SHEETS[Swim.sheet(outfit)];
    }

    @Override
    public void m_6494_(PoseStack pose, MultiBufferSource buffers, int light, T body, float limbSwing, float limbSwingAmount, float partialTick,
                        float ageInTicks, float netHeadYaw, float headPitch) {
        int outfit = body.swimwear();
        if (outfit == 0 || body.m_20145_()) {
            return;
        }
        try {
            int colour = Swim.colour(outfit);
            RenderType sheet = CurvedBody.own(RenderType.m_110473_(SHEETS[Swim.sheet(outfit)]));
            PlayerModel<T> model = this.m_117386_();
            model.m_7695_(pose, buffers.m_6299_(sheet), light, OverlayTexture.f_118083_, (colour >> 16 & 255) / 255.0F, (colour >> 8 & 255) / 255.0F,
                (colour & 255) / 255.0F, 1.0F);
            float near = body.female() ? CurvedBody.near(body) : 0.0F;
            if (near > 0.0F) {
                float full = OwnBody.of(body).build().chest() * near;
                float[] sway = FemaleFigure.sway(body, full, partialTick);
                float swell = com.hexhaki.piece.client.family.FamilyClient.swell(body.m_20148_());
                for (boolean over : new boolean[] {false, true}) {
                    FemaleFigure.bust(model.f_102810_, pose, buffers.m_6299_(sheet), light, sway, full, over, colour);
                    FemaleFigure.belly(model.f_102810_, pose, buffers.m_6299_(sheet), light, swell, over, colour);
                }
            }
        } catch (RuntimeException failure) {
            com.hexhaki.piece.Guard.failed(failure, "SwimWear.drawing");
            // a broken layer never stops its bearer from being drawn
        }
    }

    /** The towel under {@code body} on the ground, in the frame the body is drawn in (feet at the origin, the world's axes). */
    static <T extends LivingEntity & Bathes> void towel(T body, float partial, PoseStack pose, MultiBufferSource buffers, int light) {
        Gesture gesture = body.gesture();
        int outfit = body.swimwear();
        if (!gesture.sun() || outfit == 0 || body.m_20145_()) {
            return;
        }
        float age = (float) ((body.m_9236_().m_46467_() - body.gestureStart()) & 0x3FFFFFFF) + partial;
        float out = gesture == Gesture.SETTLE ? age / ROLLS : gesture == Gesture.RISE ? (gesture.ticks - age) / ROLLS : 1.0F;
        out = Math.max(0.0F, Math.min(1.0F, out));
        if (out <= 0.02F) {
            return;
        }
        out = out * out * (3.0F - 2.0F * out);
        int colour = Swim.towel(outfit);
        float yaw = body.f_20884_ + (body.f_20883_ - body.f_20884_) * partial;
        pose.m_85836_();
        try {
            pose.m_252781_(Axis.f_252436_.m_252977_(-yaw));
            Matrix4f m = pose.m_85850_().m_252922_();
            Matrix3f n = pose.m_85850_().m_252943_();
            VertexConsumer to = buffers.m_6299_(RenderType.m_110473_(SHEETS[Swim.sheet(outfit)]));
            float far = -BEHIND + (AHEAD + BEHIND) * out;
            float v = V0 + (V1 - V0) * out;
            face(to, m, n, light, colour, new float[][] {{-WIDE, THICK, -BEHIND, U0, V0}, {-WIDE, THICK, far, U0, v}, {WIDE, THICK, far, 1.0F, v},
                {WIDE, THICK, -BEHIND, 1.0F, V0}}, 0.0F, 1.0F, 0.0F);
            float hem = U0 + 0.5F / 64.0F;
            for (float side : new float[] {-WIDE, WIDE}) {
                face(to, m, n, light, colour, new float[][] {{side, THICK, -BEHIND, U0, V0}, {side, 0.0F, -BEHIND, hem, V0}, {side, 0.0F, far, hem, v},
                    {side, THICK, far, U0, v}}, Math.signum(side), 0.0F, 0.0F);
            }
            for (float end : new float[] {-BEHIND, far}) {
                face(to, m, n, light, colour, new float[][] {{-WIDE, THICK, end, U0, V0}, {-WIDE, 0.0F, end, U0, V0 + 0.5F / 64.0F},
                    {WIDE, 0.0F, end, 1.0F, V0 + 0.5F / 64.0F}, {WIDE, THICK, end, 1.0F, V0}}, 0.0F, 0.0F, end == far ? 1.0F : -1.0F);
            }
            if (out < 1.0F) { // the roll of what is not laid out yet
                float r = 0.03F + 0.07F * (1.0F - out);
                float[][] ring = {{0.0F, far - r}, {2.0F * r, far - r}, {2.0F * r, far + r}, {0.0F, far + r}};
                for (int i = 0; i < 4; i++) {
                    float[] a = ring[i];
                    float[] b = ring[(i + 1) % 4];
                    face(to, m, n, light, colour, new float[][] {{-WIDE, a[0], a[1], U0, V0}, {-WIDE, b[0], b[1], U0, V0 + 3.0F / 64.0F},
                        {WIDE, b[0], b[1], 1.0F, V0 + 3.0F / 64.0F}, {WIDE, a[0], a[1], 1.0F, V0}}, 0.0F, i == 1 ? 1.0F : 0.4F, i == 0 ? -1.0F : 1.0F);
                }
            }
        } catch (RuntimeException failure) {
            com.hexhaki.piece.Guard.failed(failure, "SwimWear.towel");
            // a broken towel never stops its owner from being drawn
        } finally {
            pose.m_85849_();
        }
    }

    private static void face(VertexConsumer to, Matrix4f m, Matrix3f n, int light, int tint, float[][] corners, float nx, float ny, float nz) {
        for (float[] c : corners) {
            to.m_252986_(m, c[0], c[1], c[2]).m_6122_(tint >> 16 & 255, tint >> 8 & 255, tint & 255, 255).m_7421_(c[3], c[4])
                .m_86008_(OverlayTexture.f_118083_).m_85969_(light).m_252939_(n, nx, ny, nz).m_5752_();
        }
    }
}
