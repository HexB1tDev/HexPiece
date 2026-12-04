package com.hexhaki.piece.mixin.client;

import com.hexhaki.piece.fleet.Decks;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * 5.0.1: a sleeper in a ship's bed drawn lying along it: with no bed block under it Forge's getBedOrientation (m_21259_) says UP and
 * Minecraft would lay it one fixed way; here it says none, so it lies by its own body's yaw (fleet/Beds.bodyYaw, kept as the ship turns)
 * with its head where it is (setupRotations m_7523_; render m_7392_'s shift toward the pillow). Not required (require = 0).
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
    private Direction hexpiece$lyingPlace(LivingEntity sleeper) {
        return Decks.sleepsAboard(sleeper) ? null : sleeper.m_21259_();
    }
}
