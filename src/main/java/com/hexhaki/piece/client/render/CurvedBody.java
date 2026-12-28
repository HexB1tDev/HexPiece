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

import com.hexhaki.piece.Curves;
import com.hexhaki.piece.FemaleBody;
import com.hexhaki.piece.FigureDetail;
import com.hexhaki.piece.client.PieceClient;
import com.hexhaki.piece.client.family.FamilyClient;
import com.hexhaki.piece.npc.Bathes;
import com.hexhaki.piece.npc.Build;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

/**
 * A grown woman's body drawn in her curves (piece/Curves): the faces of her skin, both its layers, cut across where her waist, her hips and
 * her legs change and laid as wide as they are there. mixin/client/RubberBodyMixin hands her renderer the buffers {@link #wrap} gives. Only
 * what is painted from a skin is reshaped ({@link #own}): the clothes follow by themselves (armor/ClothDrape), the bust and the belly are
 * drawn as they are ({@link #plain}). While she is carrying, her waist fills out as the belly grows.
 */
public final class CurvedBody {
    /** The render types that draw a person's skin, the same person's with the eyes shut, or swimwear on it. */
    private static final Set<RenderType> OWN = Collections.newSetFromMap(new IdentityHashMap<>());

    private CurvedBody() {
    }

    /** {@code type}, known from now on to draw a skin's own layout on the body. */
    public static RenderType own(RenderType type) {
        OWN.add(type);
        return type;
    }

    /** How much of a woman's curves {@code body} shows (0 to 1): less of them while she is carrying, none far off ({@link #near}). */
    public static float much(LivingEntity body) {
        float near = near(body);
        return near <= 0.0F ? 0.0F : near * (1.0F - Math.max(0.0F, Math.min(1.0F, FamilyClient.swell(body.m_20148_()))));
    }

    /**
     * How finely {@code body}, one of the world's people, is drawn from where the viewer and their camera are (piece/FigureDetail): 1 for
     * every player, and for everyone while the viewer looks through a glass or along a sight.
     */
    public static float near(LivingEntity body) {
        if (!(body instanceof Bathes)) {
            return 1.0F;
        }
        Minecraft minecraft = Minecraft.m_91087_();
        Entity eye = minecraft.m_91288_();
        if (eye == null || eye instanceof LivingEntity one && one.m_6117_()) {
            return 1.0F;
        }
        return FigureDetail.at(Math.min(eye.m_20280_(body), body.m_20238_(minecraft.f_91063_.m_109153_().m_90583_())));
    }

    /** The buffers {@code body} is drawn into: {@code buffers} itself, or with a grown woman's skin laid in her curves on its way in. */
    public static MultiBufferSource wrap(MultiBufferSource buffers, LivingEntity body, LivingEntityRenderer<?, ?> renderer) {
        if (buffers == null || body == null) {
            return buffers;
        }
        float torso;
        float hips;
        float deep;
        ResourceLocation skin;
        if (body instanceof Bathes one) {
            if (!one.female()) {
                return buffers;
            }
            if (near(body) <= 0.0F) {
                return buffers;
            }
            Build build = Build.of(body.m_20148_(), true);
            torso = build.shoulders();
            hips = build.hips();
            deep = 1.0F;
            skin = texture(renderer, body);
        } else if (body instanceof AbstractClientPlayer player && PieceClient.gender(player.m_19879_()).female()) {
            torso = 1.0F;
            hips = FemaleBody.HIPS;
            deep = FemaleBody.THIGHS;
            skin = player.m_108560_();
        } else {
            return buffers;
        }
        float much = much(body);
        if (skin == null || much <= 0.0F) {
            return buffers;
        }
        own(RenderType.m_110473_(skin));
        own(RenderType.m_110458_(skin));
        return type -> {
            VertexConsumer into = buffers.m_6299_(type);
            return OWN.contains(type) ? new Skin(into, much, torso, hips, deep) : into;
        };
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static ResourceLocation texture(LivingEntityRenderer renderer, LivingEntity body) {
        return renderer.m_5478_(body);
    }

    /** What {@code skin}'s faces go into as they are: what has a shape of its own on the body. */
    public static VertexConsumer plain(VertexConsumer skin) {
        return skin instanceof Skin curved ? curved.under() : skin;
    }

    /** Her skin on its way to the screen. */
    static final class Skin extends FaceGatherer {
        private final double much;
        private final double torso;
        private final double hips;
        private final double deep;
        private final double[][] place = new double[4][3];
        private final double[][] paint = new double[4][2];
        private boolean begun;
        /** A box over the chest alone, which starts with it (a whole body starts with the head): laid as it is. */
        private boolean chest;

        Skin(VertexConsumer into, float much, float torso, float hips, float deep) {
            super(into);
            this.much = much;
            this.torso = torso;
            this.hips = hips;
            this.deep = deep;
        }

        VertexConsumer under() {
            return this.into;
        }

        @Override
        protected void face() {
            for (int i = 0; i < 4; i++) {
                float[] c = this.corner[i];
                this.place[i][0] = c[X];
                this.place[i][1] = c[X + 1];
                this.place[i][2] = c[X + 2];
                this.paint[i][0] = c[U];
                this.paint[i][1] = c[U + 1];
            }
            if (!this.begun) {
                this.begun = true;
                this.chest = Curves.chest(this.paint);
            }
            if (this.chest || !Curves.lay(this.place, this.paint, this.much, this.torso, this.hips, this.deep, this::slice)) {
                for (int i = 0; i < 4; i++) {
                    float[] c = this.corner[i];
                    this.give(c[X], c[X + 1], c[X + 2], i == 1 || i == 2 ? 1.0 : 0.0, i >= 2 ? 1.0 : 0.0, 1.0F, 1.0F, 1.0F);
                }
            }
        }

        private void slice(double[][] corners) {
            for (double[] c : corners) {
                this.give((float) c[0], (float) c[1], (float) c[2], c[3], c[4], 1.0F, 1.0F, 1.0F);
            }
        }
    }
}
