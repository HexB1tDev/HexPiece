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
package com.hexhaki.piece.client.soru;

import com.hexhaki.piece.Shelf;
import com.hexhaki.piece.client.render.Bulk;
import com.hexhaki.piece.soru.HomieRig;
import com.hexhaki.piece.soru.SoruArt;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;

/**
 * The homies' textured models (soru/homies.rig, textures/piece/homies) in the game's own entity buffers, lit as every entity is: Prometheus
 * and Zeus in the world (client/soru/SoruFx), Napoleon on a head, in a hand and in a slot (client/sword/NapoleonDraw). Prometheus and
 * the lightning are their own light.
 */
public final class HomieDraw {
    private static final Shelf<HomieRig> RIG = new Shelf<>("/assets/hexhaki/soru/homies.rig", HomieRig::read);
    private static final Map<String, ResourceLocation> SKINS = new HashMap<>();
    /** The game's brightest light, and no overlay (neither hurt nor lit by a creeper). */
    public static final int FULL = 0xF000F0;
    private static final int NO_OVERLAY = 10 << 16;

    private HomieDraw() {
    }

    /** The homies' models, or null until they are read (and if they cannot be). */
    public static HomieRig rig() {
        return RIG.get();
    }

    /** Reads them on another thread, before they are first drawn. */
    public static void ahead() {
        RIG.ahead();
    }

    static ResourceLocation skin(String form) {
        return SKINS.computeIfAbsent(form, f -> new ResourceLocation("hexhaki", "textures/piece/homies/" + f + ".png"));
    }

    private static final class Writer implements HomieRig.Sink {
        final float[] m = new float[12];
        final float[] n = new float[9];
        VertexConsumer buffer;
        int light;

        @Override
        public void quad(double[] xyz, float[] uv, double nx, double ny, double nz, int[] argb, boolean bright) {
            double len = Math.sqrt(nx * nx + ny * ny + nz * nz);
            if (len < 1.0E-9) {
                return;
            }
            float x = (float) (nx / len);
            float y = (float) (ny / len);
            float z = (float) (nz / len);
            for (int k = 0; k < 4; k++) {
                int c = argb[k];
                Bulk.vertex(this.buffer, this.m, this.n, (float) xyz[k * 3], (float) xyz[k * 3 + 1], (float) xyz[k * 3 + 2], (c >> 16 & 255) / 255.0F,
                    (c >> 8 & 255) / 255.0F, (c & 255) / 255.0F, (c >>> 24) / 255.0F, uv[k * 2], uv[k * 2 + 1], NO_OVERLAY, bright ? FULL : this.light,
                    x, y, z);
            }
        }
    }

    private static final Writer SINK = new Writer();

    /** {@code form} of the homies as {@code how} has it, at the pose, in {@code light} (the game's packed light); nothing if it is not read. */
    public static void draw(PoseStack pose, MultiBufferSource buffers, String form, SoruArt.Pose how, int light) {
        HomieRig rig = rig();
        HomieRig.Form shape = rig == null ? null : rig.form(form);
        if (shape == null) {
            return;
        }
        ResourceLocation skin = skin(form);
        SINK.buffer = buffers.m_6299_(how.alpha < 0.99 ? RenderType.m_110473_(skin) : RenderType.m_110458_(skin));
        SINK.light = form.startsWith("prometheus") ? FULL : light;
        Bulk.read(pose.m_85850_(), SINK.m, SINK.n);
        try {
            SoruArt.homie(SINK, shape, how);
        } finally {
            SINK.buffer = null;
        }
    }
}
