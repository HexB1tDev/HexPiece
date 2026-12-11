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

import com.hexhaki.piece.world.VillageGround;
import java.util.Optional;
import net.minecraft.world.level.levelgen.structure.Structure;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 5.5.0, Village 2.0 (the owner: "Never on the water, always on islands"): a village's start the game finds (Structure.
 * findValidGenerationPoint m_262864_, declared in Structure: world generation and /locate both ask it) is dropped where its heart is not
 * dry island ground (world/VillageGround). Every other structure as it was.
 */
@Mixin(value = Structure.class, remap = false)
public abstract class StructureMixin {
    @Inject(method = "m_262864_(Lnet/minecraft/world/level/levelgen/structure/Structure$GenerationContext;)Ljava/util/Optional;",
        at = @At("RETURN"), cancellable = true, remap = false)
    private void hexpiece$villageOnDryGround(Structure.GenerationContext context,
        CallbackInfoReturnable<Optional<Structure.GenerationStub>> cir) {
        Optional<Structure.GenerationStub> stub = cir.getReturnValue();
        if (stub != null && stub.isPresent() && VillageGround.refused((Structure) (Object) this, context, stub.get().f_226669_())) {
            cir.setReturnValue(Optional.empty());
        }
    }
}
