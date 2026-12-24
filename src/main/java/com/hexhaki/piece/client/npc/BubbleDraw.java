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

import com.hexhaki.piece.ui.SpeechBubble;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

/**
 * A speech bubble over a speaker's head
 * (ui/SpeechBubble's shape), drawn in the world as Minecraft draws a name tag (a font pixel a fortieth of a block), turned to face the
 * camera about the up axis, popping in and fading out, the text in Minecraft's own font in front of the paper.
 */
public final class BubbleDraw {
    private static final float PX = 0.025F;

    private BubbleDraw() {
    }

    /** {@code text} over {@code who} (in the renderer's pose: its feet at the origin) {@code age} ticks into its {@code ticks}. */
    static void draw(Entity who, String text, float age, float ticks, float partial, PoseStack pose, MultiBufferSource buffers, int light) {
        draw(who.f_19790_ + (who.m_20185_() - who.f_19790_) * partial, who.f_19792_ + (who.m_20189_() - who.f_19792_) * partial, who.m_20206_() + 0.55F + WedTag.room(who),
            1.0F, text, age, ticks, pose, buffers, light);
    }

    /** ... {@code up} blocks over the pose's origin, which is at ({@code x}, {@code z}) in the world, {@code size} times as big. */
    static void draw(double x, double z, float up, float size, String text, float age, float ticks, PoseStack pose, MultiBufferSource buffers, int light) {
        float alpha = SpeechBubble.alpha(age, ticks);
        float pop = SpeechBubble.pop(age);
        if (alpha <= 0.02F || pop <= 0.02F) {
            return;
        }
        Minecraft minecraft = Minecraft.m_91087_();
        if (minecraft.f_91063_ == null) {
            return;
        }
        Vec3 camera = minecraft.f_91063_.m_109153_().m_90583_();
        // its +z away from the camera, as a name tag's (the camera's own forward), about the up axis
        float yaw = (float) Math.toDegrees(Math.atan2(x - camera.f_82479_, z - camera.f_82481_));
        List<SpeechBubble.Rect> rects = new ArrayList<>();
        List<SpeechBubble.Line> lines = new ArrayList<>();
        SpeechBubble.shape(SpeechBubble.wrap(text), rects, lines);
        pose.m_85836_();
        pose.m_252880_(0.0F, up, 0.0F);
        pose.m_252781_(Axis.f_252436_.m_252977_(yaw));
        pose.m_85841_(-PX * pop * size, -PX * pop * size, PX * pop * size);
        Matrix4f m = pose.m_85850_().m_252922_();
        VertexConsumer paper = buffers.m_6299_(RenderType.m_110497_(com.hexhaki.piece.client.sword.SwordFx.WHITE_TEXTURE));
        int a = Math.round(255 * alpha);
        float z0 = 0.0F;
        for (SpeechBubble.Rect r : rects) {
            quad(paper, m, r.x0(), r.y0(), r.x1(), r.y1(), z0, (r.argb() & 0xFFFFFF) | a << 24, light);
            z0 -= 0.01F; // each later piece a hair nearer (the paper over the outline)
        }
        Font font = minecraft.f_91062_;
        pose.m_252880_(0.0F, 0.0F, -0.4F); // the text in front of the paper
        Matrix4f t = pose.m_85850_().m_252922_();
        for (SpeechBubble.Line l : lines) {
            font.m_271703_(l.text(), l.x(), l.y(), (SpeechBubble.TEXT & 0xFFFFFF) | a << 24, false, t, buffers, Font.DisplayMode.NORMAL, 0, light);
        }
        pose.m_85849_();
    }

    static void quad(VertexConsumer out, Matrix4f m, float x0, float y0, float x1, float y1, float z, int argb, int light) {
        int r = (argb >> 16) & 255;
        int g = (argb >> 8) & 255;
        int b = argb & 255;
        int a = argb >>> 24;
        out.m_252986_(m, x0, y1, z).m_6122_(r, g, b, a).m_7421_(0.0F, 1.0F).m_85969_(light).m_5752_();
        out.m_252986_(m, x1, y1, z).m_6122_(r, g, b, a).m_7421_(1.0F, 1.0F).m_85969_(light).m_5752_();
        out.m_252986_(m, x1, y0, z).m_6122_(r, g, b, a).m_7421_(1.0F, 0.0F).m_85969_(light).m_5752_();
        out.m_252986_(m, x0, y0, z).m_6122_(r, g, b, a).m_7421_(0.0F, 0.0F).m_85969_(light).m_5752_();
    }
}
