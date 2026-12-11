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
package com.hexhaki.piece.client.armor;

import com.hexhaki.piece.HexPiece;
import com.hexhaki.piece.armor.PieceArmor;
import com.hexhaki.piece.client.sword.KatanaMesh;
import com.hexhaki.piece.client.sword.KatanaRenderer;
import com.hexhaki.piece.client.sword.SwordLayer;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.entity.LivingEntity;

/**
 * 3.8.9: an armor piece drawn as the owner's own clothes on the wearer. 4.8.3: the owner's wardrobe (input/wardrobe, baked by
 * tools/wardrobe_bake.py into {@code assets/hexhaki/clothes/<piece>.hkm}, its Alex fit {@code <piece>_slim}, one atlas): each group of
 * its faces on the body part that carries it, as the wearer's model is posed (copied from the armor layer's), with the bends
 * playerAnimator gives a player (a forearm's, a knee's; the body's bend, which the layer is given whole, undone for the hips and legs).
 * Static, as the owner wants them ("They're static, there's no animations, I don't want any animations in them. I just want them to
 * look good"): nothing of them moves but with the part it is on (the coats' wind and push of 3.8.9 are gone). tools/clothes_view.py
 * renders the same.
 */
public final class ClothesModel extends HumanoidModel<LivingEntity> {
    private static final Map<String, KatanaMesh> MESHES = new HashMap<>();
    private static final Set<String> FAILED = new HashSet<>();
    private final PieceArmor piece;
    private final boolean slim;
    private LivingEntity wearer;

    public ClothesModel(PieceArmor piece, boolean slim) {
        super(layer().m_171564_());
        this.piece = piece;
        this.slim = slim;
    }

    /** An empty part tree (the player's parts at their pivots): the clothes are drawn on them, not built of their boxes. */
    static LayerDefinition layer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.m_171576_();
        root.m_171599_("head", CubeListBuilder.m_171558_(), PartPose.m_171423_(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        root.m_171599_("hat", CubeListBuilder.m_171558_(), PartPose.m_171423_(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        root.m_171599_("body", CubeListBuilder.m_171558_(), PartPose.m_171423_(0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        root.m_171599_("right_arm", CubeListBuilder.m_171558_(), PartPose.m_171423_(-5.0F, 2.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        root.m_171599_("left_arm", CubeListBuilder.m_171558_(), PartPose.m_171423_(5.0F, 2.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        root.m_171599_("right_leg", CubeListBuilder.m_171558_(), PartPose.m_171423_(-1.9F, 12.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        root.m_171599_("left_leg", CubeListBuilder.m_171558_(), PartPose.m_171423_(1.9F, 12.0F, 0.0F, 0.0F, 0.0F, 0.0F));
        return LayerDefinition.m_171565_(mesh, 64, 64);
    }

    /** The wearer's pose, as the armor layer prepared it (attacks, swimming, riding, crouching), and who wears it this frame. */
    public void prepare(HumanoidModel<?> source, LivingEntity wearer) {
        this.f_102608_ = source.f_102608_;
        this.f_102609_ = source.f_102609_;
        this.f_102610_ = source.f_102610_;
        this.f_102817_ = source.f_102817_;
        this.f_102815_ = source.f_102815_;
        this.f_102816_ = source.f_102816_;
        this.f_102808_.m_104315_(source.f_102808_);
        this.f_102809_.m_104315_(source.f_102809_);
        this.f_102810_.m_104315_(source.f_102810_);
        this.f_102811_.m_104315_(source.f_102811_);
        this.f_102812_.m_104315_(source.f_102812_);
        this.f_102813_.m_104315_(source.f_102813_);
        this.f_102814_.m_104315_(source.f_102814_);
        this.wearer = wearer;
    }

    static KatanaMesh mesh(String name) {
        KatanaMesh mesh = MESHES.get(name);
        if (mesh == null && !FAILED.contains(name)) {
            try {
                mesh = KatanaMesh.read("/assets/hexhaki/clothes/" + name + ".hkm", name);
                MESHES.put(name, mesh);
            } catch (Exception failure) {
                FAILED.add(name);
                HexPiece.LOGGER.error("HexPiece could not read the clothes mesh {}", name, failure);
            }
        }
        return mesh;
    }

    @Override
    public void m_7695_(PoseStack pose, VertexConsumer buffer, int light, int overlay, float red, float green, float blue, float alpha) {
        try {
            // 3.9.3: always the whole mesh (the atlas is made of separate patches: a merged vertex would sample another's texels)
            KatanaMesh mesh = mesh(this.piece.mesh(this.slim));
            if (mesh == null) {
                return;
            }
            AbstractClientPlayer player = this.wearer instanceof AbstractClientPlayer p ? p : null;
            float[] bodyBend = player == null ? new float[2] : SwordLayer.bend(player, "body");
            for (int g = 0; g < mesh.groupNames.length; g++) {
                rigid(pose, buffer, light, mesh, g, mesh.groupNames[g], player, bodyBend);
            }
        } catch (RuntimeException failure) {
            // clothes that cannot be drawn never stop the wearer from being drawn
        }
    }

    ModelPart part(String name) {
        if (name.startsWith("head")) {
            return this.f_102808_;
        }
        if (name.startsWith("right_arm")) {
            return this.f_102811_;
        }
        if (name.startsWith("left_arm")) {
            return this.f_102812_;
        }
        if (name.startsWith("right_leg")) {
            return this.f_102813_;
        }
        if (name.startsWith("left_leg")) {
            return this.f_102814_;
        }
        return this.f_102810_;
    }

    /** One group on its part: the hips and legs out of the body's bend, a forearm's and a knee's own bend, a slim arm narrowed. */
    void rigid(PoseStack pose, VertexConsumer buffer, int light, KatanaMesh mesh, int g, String name, AbstractClientPlayer player,
               float[] bodyBend) {
        boolean leg = name.contains("_leg");
        boolean arm = name.contains("_arm");
        boolean lower = name.endsWith("_lower") || name.endsWith("_lower_in");
        pose.m_85836_();
        if (leg || name.startsWith("body_lower")) {
            SwordLayer.bendAbout(pose, 0.375F, bodyBend[0], -bodyBend[1]);
        }
        part(name).m_104299_(pose);
        if (lower && player != null && (arm || leg)) {
            String which = name.startsWith("right") ? (arm ? "rightArm" : "rightLeg") : (arm ? "leftArm" : "leftLeg");
            float[] bend = SwordLayer.bend(player, which);
            SwordLayer.bendAbout(pose, arm ? 0.25F : 0.375F, bend[0], bend[1]);
        }
        pose.m_85841_(1.0F / 16.0F, 1.0F / 16.0F, 1.0F / 16.0F);
        KatanaRenderer.quads(pose.m_85850_(), buffer, mesh, mesh.groupFirst[g], mesh.groupCount[g], light);
        pose.m_85849_();
    }
}
