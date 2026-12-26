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

import com.hexhaki.piece.client.cosy.KneelFx;
import com.hexhaki.piece.cosy.KneelScene;
import com.hexhaki.piece.npc.Gesture;
import com.hexhaki.piece.npc.GesturePose;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.world.entity.LivingEntity;

/**
 * A townsperson's or a child's body with its gesture on it, posed as a pirate's or a Marine's is (SeaFighterRenderer.Model): the renderer
 * turns, leans and lifts the whole body about the hips ({@link #turn}), the model lays the head and the limbs out.
 */
class GestureModel<T extends LivingEntity> extends PlayerModel<T> {
    /** The pose of the body drawn now (the render thread's alone), or null. */
    static float[][] pose;

    GestureModel(ModelPart root, boolean slim) {
        super(root, slim);
    }

    /** {@code gesture}'s pose now, begun at {@code start} (game ticks mod 2^30); null when there is none on. */
    static float[][] of(LivingEntity body, Gesture gesture, int start, float partial) {
        if (gesture == Gesture.NONE) {
            return GestureFade.of(body, gesture, start, null, partial);
        }
        float age = (float) ((body.m_9236_().m_46467_() - start) & 0x3FFFFFFF) + partial;
        float at = gesture.shown(Math.max(0.0F, age));
        boolean grown = body instanceof com.hexhaki.piece.npc.Civilian;
        // (a grown-up goes down to the ground from their feet, as client/cosy/KneelFx draws them)
        float[][] now = at < 0.0F ? null : grown && KneelScene.is(gesture) ? GesturePose.pose(Gesture.NONE, 0.0F)
            : GesturePose.pose(gesture, at, grown && ((com.hexhaki.piece.npc.Civilian) body).female());
        float free = grown && now != null ? KneelFx.free(body, partial) : 1.0F;
        if (free < 1.0F) {
            for (float[] part : now) {
                part[StylePoser.WEIGHT] *= free;
            }
        }
        return GestureFade.of(body, gesture, start, now, partial);
    }

    /** The whole body's part of {@code p}, about the hips, in the frame {@code body} faces. */
    static void turn(PoseStack stack, float[][] p, LivingEntity body, float partial) {
        float[] all = p[0].clone();
        for (int channel = 0; channel < StylePoser.WEIGHT; channel++) {
            all[channel] *= p[0][StylePoser.WEIGHT];
        }
        float yaw = body.f_20884_ + (float) Math.IEEEremainder(body.f_20883_ - body.f_20884_, 360.0) * partial;
        stack.m_252781_(Axis.f_252436_.m_252977_(-yaw));
        stack.m_252880_(-all[0], all[1], -all[2]);
        stack.m_252880_(0.0F, 0.7F, 0.0F);
        stack.m_252781_(Axis.f_252403_.m_252977_(-all[5]));
        stack.m_252781_(Axis.f_252436_.m_252977_(all[4]));
        stack.m_252781_(Axis.f_252529_.m_252977_(-all[3] + all[6] * 0.5F));
        stack.m_252880_(0.0F, -0.7F, 0.0F);
        stack.m_252781_(Axis.f_252436_.m_252977_(yaw));
    }

    @Override
    public void m_6973_(T body, float limbSwing, float limbSwingAmount, float ageInTicks, float gameYaw, float headPitch) {
        float netHeadYaw = GesturePose.turned(gameYaw);
        super.m_6973_(body, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
        float[][] p = pose;
        if (p == null) {
            if (body instanceof com.hexhaki.piece.npc.Civilian) {
                OwnBody.limbs(this, body, limbSwing, limbSwingAmount, ageInTicks, true);
            }
            return;
        }
        float rad = (float) (Math.PI / 180.0);
        float weight = p[1][StylePoser.WEIGHT];
        this.f_102808_.f_104203_ += (p[1][3] * rad + headPitch * rad * 0.3F - this.f_102808_.f_104203_) * weight;
        this.f_102808_.f_104204_ += (p[1][4] * rad + GesturePose.look(netHeadYaw) * rad - this.f_102808_.f_104204_) * weight;
        this.f_102808_.f_104205_ += (p[1][5] * rad - this.f_102808_.f_104205_) * weight;
        SeaFighterRenderer.Model.apply(this.f_102811_, p[2], 0.45F);
        SeaFighterRenderer.Model.apply(this.f_102812_, p[3], 0.45F);
        SeaFighterRenderer.Model.apply(this.f_102813_, p[4], 0.45F);
        SeaFighterRenderer.Model.apply(this.f_102814_, p[5], 0.45F);
        this.f_102809_.m_104315_(this.f_102808_);
        this.f_103375_.m_104315_(this.f_102811_);
        this.f_103374_.m_104315_(this.f_102812_);
        this.f_103377_.m_104315_(this.f_102813_);
        this.f_103376_.m_104315_(this.f_102814_);
        if (body instanceof com.hexhaki.piece.npc.Civilian) {
            OwnBody.limbs(this, body, limbSwing, limbSwingAmount, ageInTicks, false);
        }
    }
}
