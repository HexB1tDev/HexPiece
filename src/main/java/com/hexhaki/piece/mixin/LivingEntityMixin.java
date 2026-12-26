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
package com.hexhaki.piece.mixin;

import com.hexhaki.piece.fleet.Decks;
import com.hexhaki.piece.fleet.ShipShots;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 4.9.5: a creature or another player a ship places on the client (client/fleet/FleetClient) takes no position update of Minecraft's own
 * (LivingEntity's lerpTo m_6453_ and lerpHeadTo m_6541_ override Entity's): the ship's word puts it on her deck where it stands in her
 * frame, Minecraft's would put it where the server's ship was, a little ahead of the ship this client draws.
 */
@Mixin(value = LivingEntity.class, remap = false)
public abstract class LivingEntityMixin {
    @Inject(method = "m_6453_(DDDFFIZ)V", at = @At("HEAD"), cancellable = true, remap = false)
    private void hexpiece$lerpTo(double x, double y, double z, float yaw, float pitch, int steps, boolean teleport, CallbackInfo ci) {
        if (Decks.placed((Entity) (Object) this)) {
            ci.cancel();
        }
    }

    /** Nobody is seen through a ship's hull by a monster off her (fleet/ShipShots.hidden). */
    @Inject(method = "m_142582_(Lnet/minecraft/world/entity/Entity;)Z", at = @At("RETURN"), cancellable = true, remap = false)
    private void hexpiece$sees(Entity whom, CallbackInfoReturnable<Boolean> cir) {
        if (cir.getReturnValue() && ShipShots.hidden((LivingEntity) (Object) this, whom)) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "m_6541_(FI)V", at = @At("HEAD"), cancellable = true, remap = false)
    private void hexpiece$lerpHeadTo(float yaw, int steps, CallbackInfo ci) {
        if (Decks.placed((Entity) (Object) this)) {
            ci.cancel();
        }
    }
}
