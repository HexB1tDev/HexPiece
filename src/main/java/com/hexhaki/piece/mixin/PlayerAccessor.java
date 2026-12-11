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

import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * 5.0.1: a player's sleep counter (Player.sleepCounter, SRG f_36110_, private), set to nothing as she lies down in a ship's bed
 * (fleet/FleetServer.sleep: Minecraft's own lying down there is LivingEntity.startSleeping, which a bed block's ServerPlayer.startSleepInBed
 * would have reset it with): the night passes only after she has slept as long as in any bed.
 */
@Mixin(value = Player.class, remap = false)
public interface PlayerAccessor {
    @Accessor(value = "f_36110_", remap = false)
    void hexpiece$setSleepCounter(int ticks);
}
