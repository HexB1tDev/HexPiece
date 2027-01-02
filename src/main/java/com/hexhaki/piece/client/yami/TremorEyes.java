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
package com.hexhaki.piece.client.yami;

import com.hexhaki.piece.client.fx.Shaders;
import com.hexhaki.piece.client.haki.HakiSkin;
import com.hexhaki.piece.yami.SkinEyes;
import com.hexhaki.piece.yami.TremorArt;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/**
 * The eyes of whoever has both powers, alight and red as long as they use the tremor ({@link TremorFx#eyes}). As the body is drawn this notes
 * where its eyes are, on the head as it is turned that very frame and where its own skin has them painted; their light is drawn with the rest
 * of the tremor's, after everything that could stand before it.
 */
@Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT)
public final class TremorEyes extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {
    private static final float PX = 1.0F / 16.0F;
    /** Where a skin has its eyes ({@link SkinEyes#of}), and how far before the head's middle their light stands. */
    private record Face(double[] eyes, double before) {
    }

    /** A face: a corner of it and the way a pixel goes across and down it, as it lies in the view; where its eyes are on it; how brightly they burn. */
    private record Seen(float[] face, double[] eyes, double lit) {
    }

    private static final List<Seen> SEEN = new ArrayList<>();
    private static final Map<ResourceLocation, Face> FACES = new HashMap<>();
    /** How often a skin that could not be read yet is asked for again. */
    private static final int TRIES = 6;
    private static final Map<ResourceLocation, Integer> TRIED = new HashMap<>();
    /** Only while the world itself is drawn: a body in a menu or a picture is drawn elsewhere. */
    private static boolean world;

    public TremorEyes(RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> parent) {
        super(parent);
    }

    @SubscribeEvent
    public static void stage(RenderLevelStageEvent event) {
        if (event.getStage() == RenderLevelStageEvent.Stage.AFTER_SKY) {
            world = true;
            SEEN.clear();
        } else if (event.getStage() == RenderLevelStageEvent.Stage.AFTER_PARTICLES) {
            world = false;
        }
    }

    @Override
    public void m_6494_(PoseStack pose, MultiBufferSource buffers, int light, AbstractClientPlayer player, float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks,
                        float netHeadYaw, float headPitch) {
        if (!world || TremorFx.idle() && YamiFx.EATERS.isEmpty() || player.m_20145_() || Shaders.shadowPass()) {
            return;
        }
        double lit = TremorFx.eyes(player, partialTick);
        if (lit < 0.02) {
            return;
        }
        Face face = face(player.m_108560_());
        pose.m_85836_();
        try {
            this.m_117386_().f_102808_.m_104299_(pose);
            Matrix4f at = pose.m_85850_().m_252922_();
            Vector3f corner = at.transformPosition(new Vector3f(-4.0F * PX, -8.0F * PX, (float) -face.before * PX));
            Vector3f across = at.transformDirection(new Vector3f(PX, 0.0F, 0.0F));
            Vector3f down = at.transformDirection(new Vector3f(0.0F, PX, 0.0F));
            SEEN.add(new Seen(new float[] {corner.x, corner.y, corner.z, across.x, across.y, across.z, down.x, down.y, down.z}, face.eyes, lit));
        } finally {
            pose.m_85849_();
        }
    }

    /** The frame's eyes: noted in the view's own space, put back into the world's by {@code matrix}, which everything else is drawn through. */
    static void draw(TremorPass glass, Matrix4f matrix, double time) {
        if (SEEN.isEmpty()) {
            return;
        }
        Matrix4f back = new Matrix4f(matrix).invert();
        for (Seen seen : SEEN) {
            double[] face = new double[9];
            for (int i = 0; i < 9; i += 3) {
                Vector3f p = new Vector3f(seen.face[i], seen.face[i + 1], seen.face[i + 2]);
                p = i == 0 ? back.transformPosition(p) : back.transformDirection(p);
                face[i] = p.x;
                face[i + 1] = p.y;
                face[i + 2] = p.z;
            }
            TremorArt.eyes(glass, face, seen.eyes, seen.lit, time);
        }
        SEEN.clear();
    }

    /** Where {@code skin} has its eyes, read off it once. */
    private static Face face(ResourceLocation skin) {
        Face known = FACES.get(skin);
        if (known != null) {
            return known;
        }
        Face read = null;
        try (NativeImage image = HakiSkin.read(Minecraft.m_91087_().m_91097_().m_118506_(skin))) {
            if (image != null) {
                int k = image.m_84982_() / 64;
                int[] face = new int[SkinEyes.FACE * SkinEyes.FACE];
                boolean[] over = new boolean[face.length];
                for (int i = 0; i < face.length; i++) {
                    int x = i % SkinEyes.FACE;
                    int y = (8 + i / SkinEyes.FACE) * k + k / 2;
                    int abgr = image.m_84985_((8 + x) * k + k / 2, y);
                    face[i] = (abgr & 255) << 16 | (abgr >> 8 & 255) << 8 | abgr >> 16 & 255;
                    over[i] = (image.m_84985_((40 + x) * k + k / 2, y) >>> 24) > 25;
                }
                double[] eyes = SkinEyes.of(face);
                read = new Face(eyes, SkinEyes.before(eyes, over));
            }
        } catch (RuntimeException failure) {
            com.hexhaki.piece.Guard.failed(failure, "TremorEyes.face");
        }
        if (FACES.size() > 256) {
            FACES.clear();
            TRIED.clear();
        }
        if (read == null) { // (a skin still on its way)
            read = new Face(SkinEyes.usual(), SkinEyes.WORN);
            if (TRIED.merge(skin, 1, Integer::sum) < TRIES) {
                return read;
            }
        }
        FACES.put(skin, read);
        return read;
    }

    /** On both player bodies. */
    @Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
    public static final class TremorEyesLayers {
        private TremorEyesLayers() {
        }

        @SubscribeEvent
        @SuppressWarnings({"unchecked", "rawtypes"})
        public static void tremorEyesLayers(EntityRenderersEvent.AddLayers event) {
            for (String skin : event.getSkins()) {
                LivingEntityRenderer renderer = event.getSkin(skin);
                if (renderer != null) {
                    renderer.m_115326_(new TremorEyes(renderer));
                }
            }
        }
    }
}
