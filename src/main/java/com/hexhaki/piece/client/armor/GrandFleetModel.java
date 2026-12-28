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
import com.hexhaki.piece.armor.ClothDrape;
import com.hexhaki.piece.armor.ClothGeo;
import com.hexhaki.piece.armor.GrandFleet;
import com.hexhaki.piece.armor.MantleDrive;
import com.hexhaki.piece.client.ClientMemory;
import com.hexhaki.piece.client.PieceClient;
import com.hexhaki.piece.client.render.Bulk;
import com.hexhaki.piece.client.render.CurvedBody;
import com.hexhaki.piece.client.render.FemaleFigure;
import com.hexhaki.piece.client.sword.SwordLayer;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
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
 * A Grand Fleet piece drawn on its wearer: its geometry (armor/ClothGeo, the pack's own file for the wearer's fit) laid on the pose by
 * armor/ClothDrape, the same code the previews and tests run. Each frame it reads the pose as the armor layer hands it over (every part
 * as the wearer's model was posed: walking, crouching, swinging, riding, every PlayerAnimator clip), PlayerAnimator's bends of the
 * body, the torso and each limb (the armor layer's matrices carry no bend of their own), a woman's build (her bust bouncing as her skin's
 * does, her belly while she is carrying) and the mantle's pitch (armor/MantleDrive, eased per wearer). Drawn as cutout cloth (the armor
 * layer's cutout render type, nearest texels) in one pass of whole vertices.
 */
public final class GrandFleetModel extends HumanoidModel<LivingEntity> {
    private static final Map<Integer, MantleDrive.State> MANTLES = ClientMemory.of(new HashMap<>());
    /** Past this many wearers remembered, those not drawn for {@link #KEPT_FOR} ticks are let go; past {@link #MOST_KEPT}, all. */
    private static final int MANY_KEPT = 24;
    private static final int MOST_KEPT = 128;
    private static final long KEPT_FOR = 100L;
    /** Each wearer's own shape in this piece as last drawn, and the one all have who have none of their own (ClothDrape: only what changed is worked out again). */
    private final Map<Integer, ClothDrape.Kept> kept = ClientMemory.of(new HashMap<>());
    private final ClothDrape.Kept plain = new ClothDrape.Kept();
    private final GrandFleet.Piece piece;
    private final GrandFleet.Fit fit;
    private final ClothDrape.Pose pose = new ClothDrape.Pose();
    private final ClothDrape.Out out = new ClothDrape.Out();
    private final float[] m = new float[12];
    private final float[] n = new float[9];
    private LivingEntity wearer;
    private boolean failed;
    /** The armor layer's model left these parts out (skipDraw: client/armor/ArmourFollowsBody), by ClothGeo part. */
    private final boolean[] skipped = new boolean[5];

    public GrandFleetModel(GrandFleet.Piece piece, GrandFleet.Fit fit) {
        super(layer().m_171564_());
        this.piece = piece;
        this.fit = fit;
    }

    /** An empty part tree (the player's parts at their pivots): the cloth is laid on their poses, not built of their boxes. */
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

    /** The wearer's pose, as the armor layer prepared it, and who wears it this frame. */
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
        this.skipped[ClothGeo.BODY] = source.f_102810_.f_233556_;
        this.skipped[ClothGeo.RIGHT_ARM] = source.f_102811_.f_233556_;
        this.skipped[ClothGeo.LEFT_ARM] = source.f_102812_.f_233556_;
        this.skipped[ClothGeo.RIGHT_LEG] = source.f_102813_.f_233556_;
        this.skipped[ClothGeo.LEFT_LEG] = source.f_102814_.f_233556_;
        this.wearer = wearer;
    }

    static void read(ModelPart part, float[] into) {
        into[0] = part.f_104200_;
        into[1] = part.f_104201_;
        into[2] = part.f_104202_;
        into[3] = part.f_104203_;
        into[4] = part.f_104204_;
        into[5] = part.f_104205_;
        into[6] = part.f_233553_;
        into[7] = part.f_233554_;
        into[8] = part.f_233555_;
    }

    /** The frame's pose: the parts, the bends, her build, the mantle. */
    void pose(ClothGeo geo) {
        ClothDrape.Pose p = this.pose;
        boolean slim = this.fit == GrandFleet.Fit.ALEX;
        p.rest(slim);
        System.arraycopy(this.skipped, 0, p.hidden, 0, p.hidden.length);
        read(this.f_102810_, p.part[ClothGeo.BODY]);
        read(this.f_102811_, p.part[ClothGeo.RIGHT_ARM]);
        read(this.f_102812_, p.part[ClothGeo.LEFT_ARM]);
        read(this.f_102813_, p.part[ClothGeo.RIGHT_LEG]);
        read(this.f_102814_, p.part[ClothGeo.LEFT_LEG]);
        LivingEntity entity = this.wearer;
        if (entity instanceof AbstractClientPlayer player) {
            float[] body = SwordLayer.bend(player, "body");
            float[] torso = SwordLayer.bend(player, "torso");
            p.bodyAxis = body[0];
            p.bodyBend = body[1];
            p.torsoAxis = torso[0];
            p.torsoBend = torso[1];
            String[] limbs = {"rightArm", "leftArm", "rightLeg", "leftLeg"};
            for (int i = 0; i < 4; i++) {
                float[] bend = SwordLayer.bend(player, limbs[i]);
                p.limb[i][0] = bend[0];
                p.limb[i][1] = bend[1];
            }
            if (PieceClient.gender(player.m_19879_()).female()) {
                p.female = true;
                p.full = com.hexhaki.piece.FemaleBody.PLAYER;
                p.shapeFemale(!"slim".equals(player.m_108564_()));
            }
        } else if (entity instanceof com.hexhaki.piece.npc.SeaFighter fighter) {
            float near = CurvedBody.near(fighter);
            p.female = near > 0.0F && fighter.female();
            p.full = com.hexhaki.piece.npc.Build.of(fighter.m_20148_(), true).chest() * near;
        }
        p.curves = p.female ? CurvedBody.much(entity) : 0.0F;
        float partial = Minecraft.m_91087_().m_91296_();
        if (entity != null && this.piece.slot() == GrandFleet.Slot.CHEST) {
            float time = entity.f_19797_ + partial;
            if (p.female) {
                float[] sway = FemaleFigure.sway(entity, p.full, partial);
                p.bounce = sway[0];
                p.aside = sway[1];
            }
            p.swell = com.hexhaki.piece.client.family.FamilyClient.swell(entity.m_20148_());
            if (geo.hasMantle()) {
                MantleDrive.State state = MANTLES.computeIfAbsent(entity.m_19879_(), id -> new MantleDrive.State());
                if (MANTLES.size() > 512) {
                    MANTLES.clear();
                }
                p.mantlePitch = MantleDrive.pitch(geo, p, entity.f_267362_.m_267711_(partial), state, time);
                if (CurvedBody.near(entity) <= 0.0F) {
                    p.mantlePitch = Math.round(p.mantlePitch * 0.5F) * 2.0F; // far off, a coat's shape is kept until it has swung two degrees
                }
            }
        }
    }

    /** What is remembered of this wearer: a man's cloth has no shape but the piece's, unless a limb folds it or a mantle hangs from it. */
    private ClothDrape.Kept kept(ClothGeo geo) {
        if (this.wearer == null || !this.pose.female && !(this.pose.swell > 0.0F) && !geo.hasMantle()
            && !(this.wearer instanceof AbstractClientPlayer)) {
            return this.plain;
        }
        long now = this.wearer.m_9236_().m_46467_();
        ClothDrape.Kept theirs = this.kept.get(this.wearer.m_19879_());
        if (theirs == null) {
            if (this.kept.size() >= MANY_KEPT) {
                this.kept.values().removeIf(old -> Math.abs(now - old.drawn) > KEPT_FOR);
            }
            if (this.kept.size() >= MOST_KEPT) {
                this.kept.clear();
            }
            theirs = new ClothDrape.Kept();
            this.kept.put(this.wearer.m_19879_(), theirs);
        }
        theirs.drawn = now;
        return theirs;
    }

    @Override
    public void m_7695_(PoseStack stack, VertexConsumer buffer, int light, int overlay, float red, float green, float blue, float alpha) {
        if (this.failed) {
            return;
        }
        try {
            ClothGeo geo = ClothGeo.load(this.piece.geoPath(this.fit));
            if (geo == null) {
                this.failed = true;
                HexPiece.LOGGER.error("HexPiece could not read the Grand Fleet geometry {} ({})", this.piece.geoPath(this.fit), this.piece.itemId());
                return;
            }
            this.pose(geo);
            ClothDrape.build(geo, this.pose, this.out, this.kept(geo));
            Bulk.read(stack.m_85850_(), this.m, this.n);
            float[] d = this.out.data;
            float px = 1.0F / 16.0F;
            for (int c = 0; c < this.out.corners; c++) {
                int at = c * ClothDrape.STRIDE;
                Bulk.vertex(buffer, this.m, this.n, d[at] * px, d[at + 1] * px, d[at + 2] * px, red, green, blue, alpha, d[at + 3], d[at + 4], overlay,
                    light, d[at + 5], d[at + 6], d[at + 7]);
            }
        } catch (RuntimeException failure) {
            com.hexhaki.piece.Guard.failed(failure, "GrandFleetModel.drawing");
            // clothes that cannot be drawn never stop the wearer from being drawn
        }
    }
}
