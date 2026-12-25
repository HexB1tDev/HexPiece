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
package com.hexhaki.piece.mixin.client;

import com.hexhaki.piece.client.gear.RubberBody;
import com.hexhaki.piece.client.gear.StarBend;
import com.hexhaki.piece.client.render.CurvedBody;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/**
 * A living body's faces go through client/gear/RubberBody on their way to the screen (LivingEntityRenderer.render m_7392_, its buffers):
 * bent while a move has it open for the body being drawn, and the game's own buffers, untouched, at any other time; before that a grown
 * woman's skin through client/render/CurvedBody, laid in her curves.
 */
@Mixin(value = LivingEntityRenderer.class, remap = false)
public abstract class RubberBodyMixin {
    @ModifyVariable(method = "m_7392_(Lnet/minecraft/world/entity/LivingEntity;FFLcom/mojang/blaze3d/vertex/PoseStack;"
        + "Lnet/minecraft/client/renderer/MultiBufferSource;I)V", at = @At("HEAD"), argsOnly = true, remap = false)
    private MultiBufferSource hexpiece$rubber(MultiBufferSource buffers, LivingEntity body, float yaw, float partial, PoseStack pose,
                                              MultiBufferSource given, int light) {
        StarBend.open(body, pose, partial);
        return CurvedBody.wrap(RubberBody.wrap(buffers), body, (LivingEntityRenderer<?, ?>) (Object) this);
    }
}
