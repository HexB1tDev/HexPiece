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

import com.hexhaki.piece.server.HakiFalls;
import net.minecraft.world.entity.Mob;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * A mob that lies stunned does not think (Mob.serverAiStep, m_6140_: its senses, its goals, its path, its own mind): whatever mob it is,
 * the game's, HexPiece's or another mod's, it does nothing until it is up again (server/HakiFalls.still). Its body goes on as any body
 * does, so whatever strikes or throws it moves it.
 */
@Mixin(value = Mob.class, remap = false)
public abstract class MobMixin {
    @Inject(method = "m_6140_()V", at = @At("HEAD"), cancellable = true, remap = false)
    private void hexpiece$thinks(CallbackInfo ci) {
        if (HakiFalls.still((Mob) (Object) this)) {
            ci.cancel();
        }
    }
}
