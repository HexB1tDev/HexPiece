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

import com.hexhaki.piece.server.Seals;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * The vaults' seal (server/Seals) where every change of a block passes: Level.setBlock with its depth (m_6933_, which the shorter one, the
 * removing and the breaking of a block all call) and Level.destroyBlock (m_7740_, which drops a block's pieces before it takes the block away).
 * Names are SRG (no refmap; proved in verify/srg-shapes.txt).
 */
@Mixin(value = Level.class, remap = false)
public abstract class LevelMixin {
    @Inject(method = "m_6933_(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;II)Z", at = @At("HEAD"), cancellable = true, remap = false)
    private void hexpiece$sealed(BlockPos pos, BlockState state, int flags, int depth, CallbackInfoReturnable<Boolean> cir) {
        if (Seals.refuses((Level) (Object) this, pos, state)) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "m_7740_(Lnet/minecraft/core/BlockPos;ZLnet/minecraft/world/entity/Entity;I)Z", at = @At("HEAD"), cancellable = true, remap = false)
    private void hexpiece$unbroken(BlockPos pos, boolean drops, Entity by, int depth, CallbackInfoReturnable<Boolean> cir) {
        if (Seals.refuses((Level) (Object) this, pos)) {
            cir.setReturnValue(false);
        }
    }
}
