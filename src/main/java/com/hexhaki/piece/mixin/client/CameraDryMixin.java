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
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.world.level.material.FogType;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 4.9.5: the camera in a ship's hold is in the open air (Camera.getFluidInCamera m_167685_ gives FogType.NONE there): no underwater fog
 * or colour, though the sea's blocks are there under her deck.
 */
@Mixin(value = Camera.class, remap = false)
public abstract class CameraDryMixin {
    @Shadow(remap = false)
    public abstract Vec3 m_90583_();

    @Inject(method = "m_167685_()Lnet/minecraft/world/level/material/FogType;", at = @At("HEAD"), cancellable = true, remap = false)
    private void hexpiece$dryHold(CallbackInfoReturnable<FogType> cir) {
        Minecraft mc = Minecraft.m_91087_();
        if (mc.f_91073_ == null) {
            return;
        }
        Vec3 at = this.m_90583_();
        if (Decks.inHold(mc.f_91073_, at.f_82479_, at.f_82480_, at.f_82481_)) {
            cir.setReturnValue(FogType.NONE);
        }
    }
}
