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
package com.hexhaki.piece.client.boss;

import com.hexhaki.piece.npc.LegendBoss;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.model.GeoModel;

/**
 * A legendary boss as the owner's GeckoLib model (assets/hexpiece/geo/&lt;model&gt;.geo.json, its texture, its clips: the pack's own resource
 * ids), its bones laid every frame from its clip playing now (npc/LegendBoss.posed: boss/BossPose, the same pose the server strikes by).
 */
public class BossModel extends GeoModel<LegendBoss> {
    private final ResourceLocation model;
    private final ResourceLocation texture;
    private final ResourceLocation animations;
    private GeoBone[] bones;

    public BossModel(String model, String texture) {
        this.model = new ResourceLocation("hexpiece", "geo/" + model + ".geo.json");
        this.texture = new ResourceLocation("hexpiece", "textures/entity/" + texture + ".png");
        this.animations = new ResourceLocation("hexpiece", "animations/" + model + ".animation.json");
    }

    @Override
    public ResourceLocation getModelResource(LegendBoss boss) {
        return this.model;
    }

    @Override
    public ResourceLocation getTextureResource(LegendBoss boss) {
        return this.texture;
    }

    @Override
    public ResourceLocation getAnimationResource(LegendBoss boss) {
        return this.animations;
    }

    @Override
    public void setCustomAnimations(LegendBoss boss, long instanceId, AnimationState<LegendBoss> state) {
        double[][] pose = boss.posed(boss.renderPartial);
        String[] names = boss.rigNames();
        if (this.bones == null || this.bones.length != names.length) {
            this.bones = new GeoBone[names.length];
            for (int i = 0; i < names.length; i++) {
                this.bones[i] = this.getBone(names[i]).orElse(null);
            }
        }
        lay(this.bones, pose);
    }

    /** A pose (one 9-array a bone: rotation radians, position pixels, scale) on {@code bones}. */
    static void lay(GeoBone[] bones, double[][] pose) {
        for (int i = 0; i < bones.length && i < pose.length; i++) {
            GeoBone bone = bones[i];
            if (bone == null) {
                continue;
            }
            double[] p = pose[i];
            bone.setRotX((float) p[0]);
            bone.setRotY((float) p[1]);
            bone.setRotZ((float) p[2]);
            bone.setPosX((float) p[3]);
            bone.setPosY((float) p[4]);
            bone.setPosZ((float) p[5]);
            bone.setScaleX((float) p[6]);
            bone.setScaleY((float) p[7]);
            bone.setScaleZ((float) p[8]);
        }
    }
}
