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
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 4.9.5: a sneaking player on a ship's deck keeps to its edges as she would on blocks (Player.maybeBackOffFromEdge m_5763_ with her
 * floors under the feet as well, fleet/Decks.backOff); off the ships Minecraft's own.
 */
@Mixin(value = Player.class, remap = false)
public abstract class PlayerMixin {
    @Inject(method = "m_5763_(Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/entity/MoverType;)Lnet/minecraft/world/phys/Vec3;",
        at = @At("HEAD"), cancellable = true, remap = false)
    private void hexpiece$backOff(Vec3 move, MoverType type, CallbackInfoReturnable<Vec3> cir) {
        if (type != MoverType.SELF && type != MoverType.PLAYER) {
            return;
        }
        Vec3 kept = Decks.backOff((Player) (Object) this, move);
        if (kept != null) {
            cir.setReturnValue(kept);
        }
    }
}
