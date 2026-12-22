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

import com.hexhaki.piece.client.bajrang.BajrangFx;
import com.hexhaki.piece.client.gear.BoltFx;
import com.hexhaki.piece.client.phoenix.PhoenixFx;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * A body the size of a player's is no longer drawn past some 64 to 100 blocks (EntityRenderDispatcher.shouldRender m_114397_ asks it how
 * far it is seen). The Bajrang Gun's user hangs 120 blocks up, filmed from as far off: drawn all the same while the move lasts.
 * So is the body swung round the storm's lightning, drawn up to twenty blocks from its own place,
 * and the full phoenix, ten blocks from wing to wing round a player's own small box.
 */
@Mixin(value = EntityRenderDispatcher.class, remap = false)
public abstract class FarBodyMixin {
    @Inject(method = "m_114397_(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/client/renderer/culling/Frustum;DDD)Z", at = @At("HEAD"),
        cancellable = true, remap = false)
    private void hexpiece$farBody(Entity entity, Frustum frustum, double x, double y, double z, CallbackInfoReturnable<Boolean> cir) {
        if (BajrangFx.inOne(entity) || BoltFx.inOne(entity) || PhoenixFx.wide(entity)) {
            cir.setReturnValue(true);
        }
    }
}
