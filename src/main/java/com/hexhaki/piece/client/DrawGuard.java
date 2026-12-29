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
package com.hexhaki.piece.client;

import com.hexhaki.piece.Guard;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraftforge.client.event.RenderArmEvent;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.client.event.RenderHandEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.client.event.RenderLivingEvent;
import net.minecraftforge.client.event.RenderNameTagEvent;
import net.minecraftforge.client.event.RenderPlayerEvent;

/**
 * The guard of everything that is drawn: every renderer, layer, screen, overlay and drawing handler of the mod runs inside a catch that the
 * build writes round it (patch/Guarded). A picture given up half way leaves the pose stack deeper than it was and a buffer half filled, and
 * either stops the game a moment later; so where a picture began is marked, and one that fails is put back to its mark, its buffers closed
 * and the renderer's settings as they usually are. The one picture is missing for that frame; the game goes on.
 */
public final class DrawGuard {
    /** The deepest a picture is unwound: past it the stack was never this picture's. */
    static final int DEEPEST = 256;
    /** No vertex has more parts than this. */
    static final int PARTS = 16;

    /** Where a picture began: its own stack's pose and the view's (null: none). */
    private record Mark(PoseStack.Pose pose, PoseStack.Pose view) {
    }

    private DrawGuard() {
    }

    /** Before a picture on {@code canvas}: a pose stack, a screen's graphics or a drawing event. Null when there is nothing to go back to. */
    public static Object mark(Object canvas) {
        try {
            PoseStack stack = stack(canvas);
            return new Mark(stack == null ? null : stack.m_85850_(), RenderSystem.getModelViewStack().m_85850_());
        } catch (RuntimeException | LinkageError unmarked) {
            Guard.failed(unmarked, "the mark of where a picture began");
            return null;
        }
    }

    /** The picture {@code where} on {@code canvas}, begun at {@code mark}, failed: reported, and everything it left open closed. */
    public static void failed(Throwable failure, String where, Object canvas, Object mark) {
        Guard.failed(failure, where);
        try {
            if (mark instanceof Mark was) {
                PoseStack stack = stack(canvas);
                if (stack != null && was.pose != null) {
                    back(stack, was.pose);
                }
                back(RenderSystem.getModelViewStack(), was.view);
                RenderSystem.applyModelViewMatrix();
            }
            closed(canvas instanceof GuiGraphics graphics ? graphics.m_280091_() : null);
            RenderSystem.disableScissor();
            RenderSystem.enableDepthTest();
            RenderSystem.depthMask(true);
            RenderSystem.enableCull();
            RenderSystem.defaultBlendFunc();
            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        } catch (RuntimeException | LinkageError worse) {
            Guard.failed(worse, "the clearing up after " + where);
        }
    }

    /** The pose stack {@code canvas} is drawn with, or null. */
    static PoseStack stack(Object canvas) {
        if (canvas instanceof PoseStack stack) {
            return stack;
        }
        if (canvas instanceof GuiGraphics graphics) {
            return graphics.m_280168_();
        }
        if (canvas instanceof RenderLevelStageEvent event) {
            return event.getPoseStack();
        }
        if (canvas instanceof RenderHandEvent event) {
            return event.getPoseStack();
        }
        if (canvas instanceof RenderPlayerEvent event) {
            return event.getPoseStack();
        }
        if (canvas instanceof RenderLivingEvent<?, ?> event) {
            return event.getPoseStack();
        }
        if (canvas instanceof RenderArmEvent event) {
            return event.getPoseStack();
        }
        if (canvas instanceof RenderNameTagEvent event) {
            return event.getPoseStack();
        }
        if (canvas instanceof RenderGuiOverlayEvent event) {
            return event.getGuiGraphics().m_280168_();
        }
        return null;
    }

    /** {@code stack} as deep as it was when {@code pose} was its last. */
    static void back(PoseStack stack, PoseStack.Pose pose) {
        for (int k = 0; k < DEEPEST && stack.m_85850_() != pose && !stack.m_85851_(); k++) {
            stack.m_85849_();
        }
    }

    /** Every buffer a vertex was left unfinished in: finished, and what is in them drawn, so the next to use them begins afresh. */
    private static void closed(MultiBufferSource.BufferSource own) {
        BufferBuilder plain = Tesselator.m_85913_().m_85915_();
        if (plain.m_85732_()) {
            whole(plain);
            BufferBuilder.RenderedBuffer drawn = plain.m_231168_();
            if (drawn != null) {
                drawn.m_231200_();
            }
        }
        MultiBufferSource.BufferSource shared = Minecraft.m_91087_().m_91269_().m_110104_();
        emptied(shared);
        if (own != null && own != shared) {
            emptied(own);
        }
    }

    /** {@code source}'s buffers drawn, each vertex whole. */
    static void emptied(MultiBufferSource.BufferSource source) {
        for (Field field : MultiBufferSource.BufferSource.class.getDeclaredFields()) {
            if (field.getType() != Set.class || Modifier.isStatic(field.getModifiers())) {
                continue;
            }
            try {
                field.setAccessible(true);
                for (Object started : (Set<?>) field.get(source)) {
                    if (started instanceof BufferBuilder buffer && buffer.m_85732_()) {
                        whole(buffer);
                    }
                }
            } catch (ReflectiveOperationException | RuntimeException closed) {
                Guard.failed(closed, "the buffers of a picture that failed");
            }
        }
        source.m_109911_();
    }

    /** The vertex {@code buffer} is in the middle of, brought to its end. */
    static void whole(BufferBuilder buffer) {
        if (buffer.m_6297_() == DefaultVertexFormat.f_85804_) {
            return;
        }
        for (int k = 0; k < PARTS && buffer.m_6297_() != DefaultVertexFormat.f_85804_; k++) {
            buffer.m_5751_();
        }
        buffer.m_5752_();
    }
}
