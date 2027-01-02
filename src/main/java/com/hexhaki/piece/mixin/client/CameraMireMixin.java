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

import com.hexhaki.piece.client.yami.MireFx;
import net.minecraft.client.Camera;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** The eyes of whoever sinks into the darkness go down with them (client/yami/MireFx): the camera's own place, once it has been set. */
@Mixin(value = Camera.class, remap = false)
public abstract class CameraMireMixin {
    @Shadow(remap = false)
    public abstract Vec3 m_90583_();

    @Shadow(remap = false)
    protected abstract void m_90581_(Vec3 at);

    @Inject(method = "m_90575_(Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/world/entity/Entity;ZZF)V", at = @At("TAIL"), remap = false)
    private void hexpiece$sunk(BlockGetter level, Entity entity, boolean detached, boolean mirrored, float partial, CallbackInfo ci) {
        double low = detached || entity == null ? 0.0 : MireFx.eyes(entity, partial);
        if (low > 0.0) {
            this.m_90581_(this.m_90583_().m_82520_(0.0, -low, 0.0));
        }
    }
}
