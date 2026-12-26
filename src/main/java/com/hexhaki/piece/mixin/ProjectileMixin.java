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

import com.hexhaki.piece.fleet.ShipShots;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * A shot in flight and the ships (fleet/ShipShots): as each of its ticks begins (Projectile.tick m_8119_, which every arrow, thrown thing and
 * fireball calls first), a hull its last one flew into is a block it has hit (Projectile.onHit m_6532_).
 */
@Mixin(value = Projectile.class, remap = false)
public abstract class ProjectileMixin {
    @Shadow(remap = false)
    protected abstract void m_6532_(HitResult hit);

    @Inject(method = "m_8119_()V", at = @At("HEAD"), remap = false)
    private void hexpiece$hull(CallbackInfo ci) {
        Projectile self = (Projectile) (Object) this;
        BlockHitResult hit = ShipShots.met(self);
        if (hit != null) {
            this.m_6532_(hit);
            ShipShots.struck(self, hit);
        }
    }
}
