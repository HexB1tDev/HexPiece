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

import com.hexhaki.piece.client.fleet.ShipLights;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 5.2.0 (the owner's list: "lanterns lighting the ship at night (no particles)"): what stands aboard a ship (a player, a mob, a dropped
 * thing; one's own hands in first person) takes her lanterns' and lamps' light as its block light where it is brighter than the world's
 * (EntityRenderer.getBlockLightLevel, m_6086_: the block light Minecraft draws every entity with): client/fleet/ShipLights.block.
 */
@Mixin(value = EntityRenderer.class, remap = false)
public abstract class ShipLightMixin {
    @Inject(method = "m_6086_(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/core/BlockPos;)I", at = @At("RETURN"), cancellable = true,
        remap = false)
    private void hexpiece$shipLight(Entity entity, BlockPos pos, CallbackInfoReturnable<Integer> cir) {
        int was = cir.getReturnValue();
        int now = ShipLights.block(entity, was);
        if (now != was) {
            cir.setReturnValue(now);
        }
    }
}
