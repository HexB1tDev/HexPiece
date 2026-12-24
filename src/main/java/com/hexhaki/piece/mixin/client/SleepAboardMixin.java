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

import com.hexhaki.piece.fleet.Decks;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * A sleeper in a ship's bed drawn lying along it: with no bed block under it Forge's getBedOrientation (m_21259_) says UP and Minecraft
 * would lay it one fixed way. Here it says none, so that it is turned by its own body's yaw (setupRotations m_7523_; fleet/Beds.bodyYaw, kept
 * as the ship turns); the shift that brings its head to where it is, which Minecraft makes along the bed's own direction (render m_7392_),
 * is made along that yaw. Not required (require = 0).
 */
@Mixin(value = LivingEntityRenderer.class, remap = false)
public abstract class SleepAboardMixin {
    @Redirect(method = "m_7523_(Lnet/minecraft/world/entity/LivingEntity;Lcom/mojang/blaze3d/vertex/PoseStack;FFF)V",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;m_21259_()Lnet/minecraft/core/Direction;", remap = false),
        remap = false, require = 0)
    private Direction hexpiece$lyingTurn(LivingEntity sleeper) {
        return Decks.sleepsAboard(sleeper) ? null : sleeper.m_21259_();
    }

    @Redirect(method = "m_7392_(Lnet/minecraft/world/entity/LivingEntity;FFLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;m_21259_()Lnet/minecraft/core/Direction;", remap = false),
        remap = false, require = 0)
    private Direction hexpiece$lyingPlace(LivingEntity sleeper, LivingEntity drawn, float yaw, float partial, PoseStack pose, MultiBufferSource buffers,
                                          int light) {
        if (!Decks.sleepsAboard(sleeper)) {
            return sleeper.m_21259_();
        }
        double lies = Math.toRadians(sleeper.f_20884_ + Math.IEEEremainder(sleeper.f_20883_ - sleeper.f_20884_, 360.0) * partial);
        double by = sleeper.m_20236_(Pose.STANDING) - 0.1;
        pose.m_85837_(Math.cos(lies) * by, 0.0, -Math.sin(lies) * by);
        return null;
    }
}
