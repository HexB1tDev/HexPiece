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

import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * An arrow standing in something (AbstractArrow.inGround, SRG f_36703_, protected) and the block it stands in (lastState, f_36696_, private): one
 * in a ship's planks stands in no block, and is kept standing by both (fleet/ShipShots).
 */
@Mixin(value = AbstractArrow.class, remap = false)
public interface ArrowAccessor {
    @Accessor(value = "f_36703_", remap = false)
    boolean hexpiece$inGround();

    @Accessor(value = "f_36703_", remap = false)
    void hexpiece$inGround(boolean standing);

    @Accessor(value = "f_36696_", remap = false)
    void hexpiece$lastState(BlockState state);
}
