package com.hexhaki.piece.mixin.client;

import com.hexhaki.piece.fleet.Decks;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.WaterFluid;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 5.1.4 (the owner: "When you're at the lowest floor of the ships, there's water particles all around you non-stop. It still feels like
 * you're in water"): the sea's own drifting specks and ripples (WaterFluid.animateTick, m_213811_: Minecraft's client spawns them in
 * water blocks about the player) are not made in the water blocks a ship's hold stands in: her hold is dry.
 */
@Mixin(value = WaterFluid.class, remap = false)
public abstract class HoldWaterMixin {
    @Inject(method = "m_213811_(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/material/FluidState;Lnet/minecraft/util/RandomSource;)V",
        at = @At("HEAD"), cancellable = true, remap = false)
    private void hexpiece$dryHold(Level level, BlockPos pos, FluidState state, RandomSource random, CallbackInfo ci) {
        if (Decks.inHold(level, pos.m_123341_() + 0.5, pos.m_123342_() + 0.5, pos.m_123343_() + 0.5)) {
            ci.cancel();
        }
    }
}
