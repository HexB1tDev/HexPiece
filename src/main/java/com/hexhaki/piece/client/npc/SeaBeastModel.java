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

import com.hexhaki.piece.npc.SeaBeast;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.model.GeoModel;

/**
 * 5.4.6: a giant sea beast as the owner's GeckoLib model (assets/hexpiece/geo/&lt;model&gt;.geo.json, textures/entity/&lt;model&gt;.png,
 * animations/&lt;model&gt;.animation.json: the pack's own resource ids), its bones laid every frame by beast/BeastPose from what it is
 * doing between its last two ticks (npc/SeaBeast.posed: the server's own pose, so its body is drawn where it is hit and where it bites).
 */
public class SeaBeastModel extends GeoModel<SeaBeast> {
    private final ResourceLocation model;
    private final ResourceLocation texture;
    private final ResourceLocation animations;
    private GeoBone[] bones;

    public SeaBeastModel(String id) {
        this.model = new ResourceLocation("hexpiece", "geo/" + id + ".geo.json");
        this.texture = new ResourceLocation("hexpiece", "textures/entity/" + id + ".png");
        this.animations = new ResourceLocation("hexpiece", "animations/" + id + ".animation.json");
    }

    @Override
    public ResourceLocation getModelResource(SeaBeast beast) {
        return this.model;
    }

    @Override
    public ResourceLocation getTextureResource(SeaBeast beast) {
        return this.texture;
    }

    @Override
    public ResourceLocation getAnimationResource(SeaBeast beast) {
        return this.animations;
    }

    @Override
    public void setCustomAnimations(SeaBeast beast, long instanceId, AnimationState<SeaBeast> state) {
        double[][] pose = beast.posed(beast.renderPartial);
        String[] names = beast.rigNames();
        if (this.bones == null || this.bones.length != names.length) {
            this.bones = new GeoBone[names.length];
            for (int i = 0; i < names.length; i++) {
                this.bones[i] = this.getBone(names[i]).orElse(null);
            }
        }
        for (int i = 0; i < names.length; i++) {
            GeoBone bone = this.bones[i];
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
