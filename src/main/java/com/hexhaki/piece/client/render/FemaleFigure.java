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
package com.hexhaki.piece.client.render;

import com.hexhaki.piece.FemaleBody;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.LivingEntity;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

/**
 * The female body ({@link FemaleBody}) drawn on a humanoid model, ported from HexGhoul's: wider, deeper legs, a wide-armed skin's arms
 * slim, the bust (a wedge with a rounded tip on the torso's front, painted with the skin's own torso, the jacket layer over it) moving with her.
 */
public final class FemaleFigure {
    /** A body as last drawn: its bust's state (FemaleBody.sway), and where it was (height, facing, the walk's rise and shift, the clock). */
    private static final Map<Integer, double[]> SWAYS = new HashMap<>();
    /** At rest. */
    public static final float[] STILL = {0.0F, 0.0F};

    private FemaleFigure() {
    }

    static ModelPart[] legs(HumanoidModel<?> model) {
        if (model instanceof PlayerModel<?> player) {
            return new ModelPart[] {model.f_102813_, model.f_102814_, player.f_103377_, player.f_103376_};
        }
        return new ModelPart[] {model.f_102813_, model.f_102814_, null, null};
    }

    static ModelPart[] arms(HumanoidModel<?> model) {
        if (model instanceof PlayerModel<?> player) {
            return new ModelPart[] {model.f_102811_, model.f_102812_, player.f_103375_, player.f_103374_};
        }
        return new ModelPart[] {model.f_102811_, model.f_102812_, null, null};
    }

    static void shape(HumanoidModel<?> model, boolean slimArms) {
        for (ModelPart leg : legs(model)) {
            if (leg != null) {
                leg.f_233553_ *= FemaleBody.HIPS;
                leg.f_233555_ *= FemaleBody.THIGHS;
            }
        }
        if (slimArms) {
            for (ModelPart arm : arms(model)) {
                if (arm != null) {
                    arm.f_233553_ *= FemaleBody.ARMS;
                }
            }
        }
    }

    static void unshape(HumanoidModel<?> model, boolean slimArms) {
        for (ModelPart leg : legs(model)) {
            if (leg != null) {
                leg.f_233553_ /= FemaleBody.HIPS;
                leg.f_233555_ /= FemaleBody.THIGHS;
            }
        }
        if (slimArms) {
            for (ModelPart arm : arms(model)) {
                if (arm != null) {
                    arm.f_233553_ /= FemaleBody.ARMS;
                }
            }
        }
    }

    /**
     * The bust on {@code torso} as it is posed, {@code size} of the figure's own depth, its tip where {@code sway} has it ({@link #sway});
     * {@code jacket}: the skin's second layer over it.
     */
    public static void bust(ModelPart torso, PoseStack pose, VertexConsumer consumer, int light, float[] sway, float size, boolean jacket) {
        bust(torso, pose, consumer, light, sway, size, jacket, 0xFFFFFF);
    }

    /** The same, the texture in the colour {@code tint}. */
    public static void bust(ModelPart torso, PoseStack pose, VertexConsumer consumer, int light, float[] sway, float size, boolean jacket, int tint) {
        pose.m_85836_();
        torso.m_104299_(pose);
        Matrix4f m = pose.m_85850_().m_252922_();
        Matrix3f n = pose.m_85850_().m_252943_();
        float grow = jacket ? 0.25F : 0.0F;
        float x0 = -4.0F - grow;
        float x1 = 4.0F + grow;
        float front = FemaleBody.BUST_FRONT - grow;
        float deep = (FemaleBody.BUST_FRONT - FemaleBody.BUST_OUT) * size;
        float v0 = jacket ? 36.0F : 20.0F;
        float[][] profile = FemaleBody.bustProfile(sway[0]);
        for (int i = 0; i + 1 < profile.length; i++) {
            float ya = profile[i][0];
            float yb = profile[i + 1][0];
            float za = front - profile[i][1] * deep;
            float zb = front - profile[i + 1][1] * deep;
            float sa = sway[1] * profile[i][1];
            float sb = sway[1] * profile[i + 1][1];
            float ny = Math.max(-0.8F, Math.min(0.6F, (zb - za) / Math.max(0.01F, yb - ya)));
            quad(consumer, m, n, light, tint, v0, new float[][] {{x0 + sa, ya, za}, {x1 + sa, ya, za}, {x1 + sb, yb, zb}, {x0 + sb, yb, zb}}, 0.0F,
                ny, -1.0F);
            for (float x : new float[] {x0, x1}) {
                quad(consumer, m, n, light, tint, v0, new float[][] {{x, ya, front}, {x + sa, ya, za}, {x + sb, yb, zb}, {x, yb, front}},
                    Math.signum(x), 0.0F, 0.0F);
            }
        }
        pose.m_85849_();
    }

    /**
     * HexGhoul's belly, exactly: on {@code torso} as
     * it is posed, a woman's who is carrying, {@code swell} (0..1, family/Pregnancy.belly) of its fullest; painted with her own skin (the
     * shirt's front, {@code jacket}: its second layer over it). A rounded profile, under the bust to above the belt, out in front of the
     * torso as far as family/Pregnancy.BELLY_OUT at its fullest, with its sides.
     */
    public static void belly(ModelPart torso, PoseStack pose, VertexConsumer consumer, int light, float swell, boolean jacket) {
        belly(torso, pose, consumer, light, swell, jacket, 0xFFFFFF);
    }

    /** The same, the texture in the colour {@code tint}. */
    public static void belly(ModelPart torso, PoseStack pose, VertexConsumer consumer, int light, float swell, boolean jacket, int tint) {
        if (!(swell > 0.01F)) {
            return;
        }
        pose.m_85836_();
        torso.m_104299_(pose);
        Matrix4f m = pose.m_85850_().m_252922_();
        Matrix3f n = pose.m_85850_().m_252943_();
        float grow = jacket ? 0.25F : 0.0F;
        float x0 = -3.6F - grow;
        float x1 = 3.6F + grow;
        float front = -2.0F - grow;
        float out = com.hexhaki.piece.family.Pregnancy.BELLY_OUT * swell;
        float v0 = jacket ? 36.0F : 20.0F;
        float[][] profile = BELLY_PROFILE;
        for (int i = 0; i + 1 < profile.length; i++) {
            float ya = profile[i][0];
            float za = front - profile[i][1] * out - (profile[i][1] > 0 ? grow : 0);
            float yb = profile[i + 1][0];
            float zb = front - profile[i + 1][1] * out - (profile[i + 1][1] > 0 ? grow : 0);
            float ny = (zb - za) / Math.max(0.01F, yb - ya);
            quad(consumer, m, n, light, tint, v0, new float[][] {{x0, ya, za}, {x1, ya, za}, {x1, yb, zb}, {x0, yb, zb}}, 0.0F, ny, -1.0F);
            for (float x : new float[] {x0, x1}) {
                quad(consumer, m, n, light, tint, v0, new float[][] {{x, ya, front}, {x, ya, za}, {x, yb, zb}, {x, yb, front}}, Math.signum(x), 0.0F,
                    0.0F);
            }
        }
        pose.m_85849_();
    }

    /** HexGhoul's belly profile: down the torso (model pixels from the shoulders), how far out (of its fullest). */
    public static final float[][] BELLY_PROFILE = FemaleBody.BELLY_PROFILE;

    private static void quad(VertexConsumer consumer, Matrix4f m, Matrix3f n, int light, int tint, float v0, float[][] corners, float nx, float ny,
                             float nz) {
        for (float[] c : corners) {
            float across = Math.max(-4.0F, Math.min(4.0F, c[0]));
            float u = (24.0F + across - (nx != 0.0F ? Math.signum(across) * 0.25F : 0.0F)) / 64.0F;
            float v = (v0 + c[1]) / 64.0F;
            consumer.m_252986_(m, c[0] / 16.0F, c[1] / 16.0F, c[2] / 16.0F).m_6122_(tint >> 16 & 255, tint >> 8 & 255, tint & 255, 255).m_7421_(u, v)
                .m_86008_(OverlayTexture.f_118083_).m_85969_(light).m_252939_(n, nx, ny, nz).m_5752_();
        }
    }

    /**
     * Where the tip of {@code body}'s bust, {@code size} full, is off its rest this frame (model pixels: up, to her left): it follows her
     * height, her steps and her turns. Every layer of a frame is given the same.
     */
    public static float[] sway(LivingEntity body, float size, float partial) {
        double clock = body.f_19797_ + partial;
        double y = body.f_19791_ + (body.m_20186_() - body.f_19791_) * partial;
        double yaw = Math.toRadians(body.f_20884_ + Math.IEEEremainder(body.f_20883_ - body.f_20884_, 360.0) * partial);
        double swing = body.f_267362_.m_267590_(partial);
        double go = body.f_267362_.m_267711_(partial);
        double up = FemaleBody.gaitUp(swing, go);
        double side = FemaleBody.gaitSide(swing, go);
        double[] state = SWAYS.get(body.m_19879_());
        if (state == null || clock < state[8] - 5.0) { // new here, or its clock begun again
            if (SWAYS.size() > 512) {
                SWAYS.clear();
            }
            SWAYS.put(body.m_19879_(), new double[] {0.0, 0.0, 0.0, 0.0, y, yaw, up, side, clock});
            return STILL;
        }
        if (clock > state[8] && partial < 1.0F) { // (a menu's picture of her, drawn at a whole tick and turned its own way, only shows it)
            double turned = Math.IEEEremainder(yaw - state[5], Math.PI * 2.0);
            FemaleBody.sway(state, Math.abs(y - state[4]) > 1.0 ? 2.0 : (y - state[4]) * FemaleBody.FALL + up - state[6], side - state[7] - FemaleBody.TURN * Math.max(-0.5, Math.min(0.5, turned)),
                clock - state[8]);
            state[4] = y;
            state[5] = yaw;
            state[6] = up;
            state[7] = side;
            state[8] = clock;
        }
        return new float[] {FemaleBody.rise(state, size), FemaleBody.aside(state, size)};
    }
}
