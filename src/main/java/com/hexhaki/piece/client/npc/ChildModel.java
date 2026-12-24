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

import com.hexhaki.piece.family.ChildPose;
import com.hexhaki.piece.npc.Child;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;

/**
 * A child's body as it has grown (family/ChildRules.limbs): a little one's head is a player's, the body and the limbs under it smaller, its
 * feet on the ground. A baby sits, or lies in bed, or is held in its parent's arms; a toddler waddles, its short legs stepping as often as
 * the way asks (family/ChildPose, which the previews draw too).
 */
final class ChildModel extends GestureModel<Child> {
    /** What the renderer has it do this frame. */
    enum Does { STANDS, SITS, HELD, LIES }

    Does does = Does.STANDS;
    /** How big its limbs are, and how big it is drawn. */
    float limbs = 1.0F;
    float size = 1.0F;
    /** A baby's arms up to its parent, or how much it is rocked (0 to 1). */
    float mood;
    private final float[] p = new float[ChildPose.PARTS * ChildPose.CHANNELS];

    ChildModel(ModelPart root, boolean slim) {
        super(root, slim);
    }

    @Override
    public void m_6973_(Child child, float limbSwing, float limbSwingAmount, float ageInTicks, float netHeadYaw, float headPitch) {
        float stride = 1.0F / Math.max(0.2F, this.limbs * this.size);
        super.m_6973_(child, limbSwing * stride, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
        int seed = child.seed();
        switch (this.does) {
            case SITS -> ChildPose.sits(ageInTicks, seed, this.mood, this.p);
            case HELD -> ChildPose.held(ageInTicks, seed, this.mood, this.p);
            case LIES -> ChildPose.lies(ageInTicks, seed, this.limbs, this.p);
            default -> ChildPose.waddles(limbSwing * stride, limbSwingAmount, ChildPose.little(this.limbs), this.p);
        }
        pose(this, this.p);
        lay(this, this.limbs);
    }

    /** {@code p} (family/ChildPose) onto the parts. */
    static void pose(PlayerModel<?> model, float[] p) {
        ModelPart[] parts = {model.f_102808_, model.f_102810_, model.f_102811_, model.f_102812_, model.f_102813_, model.f_102814_};
        for (int i = 0; i < parts.length; i++) {
            int at = i * ChildPose.CHANNELS;
            float own = 1.0F - p[at + 3];
            parts[i].f_104203_ = parts[i].f_104203_ * own + p[at];
            parts[i].f_104204_ = parts[i].f_104204_ * own + p[at + 1];
            parts[i].f_104205_ = parts[i].f_104205_ * own + p[at + 2];
        }
    }

    /** The parts where a body with limbs of {@code limbs} has them, and that big; what is worn over them the same. */
    static void lay(PlayerModel<?> model, float limbs) {
        float[] at = new float[6];
        ChildPose.lay(limbs, at);
        model.f_102808_.f_104201_ = at[0];
        model.f_102810_.f_104201_ = at[1];
        model.f_102811_.f_104200_ = -at[2];
        model.f_102812_.f_104200_ = at[2];
        model.f_102811_.f_104201_ = at[3];
        model.f_102812_.f_104201_ = at[3];
        model.f_102813_.f_104200_ = -at[4];
        model.f_102814_.f_104200_ = at[4];
        model.f_102813_.f_104201_ = at[5];
        model.f_102814_.f_104201_ = at[5];
        ModelPart[] parts = {model.f_102810_, model.f_102811_, model.f_102812_, model.f_102813_, model.f_102814_};
        ModelPart[] over = {model.f_103378_, model.f_103375_, model.f_103374_, model.f_103377_, model.f_103376_};
        model.f_102809_.m_104315_(model.f_102808_);
        for (int i = 0; i < parts.length; i++) {
            over[i].m_104315_(parts[i]);
            for (ModelPart part : new ModelPart[] {parts[i], over[i]}) {
                part.f_233553_ = limbs;
                part.f_233554_ = limbs;
                part.f_233555_ = limbs;
            }
        }
    }
}
