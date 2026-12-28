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

import com.hexhaki.piece.server.TownWorks;
import com.hexhaki.piece.world.KeepSeek;
import com.mojang.datafixers.util.Pair;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.structure.Structure;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * The towns in a land that is being made (server/TownWorks): once a chunk has all the game's own in it, its trees last (ChunkGenerator.applyBiomeDecoration
 * m_213609_), it is given what the plan of a town on its island has there. A town is whole before anybody has seen its shore.
 */
@Mixin(value = ChunkGenerator.class, remap = false)
public abstract class ChunkGeneratorMixin {
    @Inject(method = "m_213609_(Lnet/minecraft/world/level/WorldGenLevel;Lnet/minecraft/world/level/chunk/ChunkAccess;Lnet/minecraft/world/level/StructureManager;)V",
        at = @At("RETURN"), remap = false)
    private void hexpiece$townInANewLand(WorldGenLevel level, ChunkAccess chunk, StructureManager structures, CallbackInfo ci) {
        TownWorks.made(level, chunk);
    }

    /** A stronghold looked for (ChunkGenerator.findNearestMapStructure m_223037_: /locate asks it) is found wherever it is (world/KeepSeek). */
    @Inject(method = "m_223037_(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/core/HolderSet;Lnet/minecraft/core/BlockPos;IZ)Lcom/mojang/datafixers/util/Pair;",
        at = @At("HEAD"), cancellable = true, remap = false)
    private void hexpiece$strongholdFromAnywhere(ServerLevel level, HolderSet<Structure> wanted, BlockPos from, int steps, boolean unseen,
        CallbackInfoReturnable<Pair<BlockPos, Holder<Structure>>> cir) {
        Optional<Pair<BlockPos, Holder<Structure>>> found = KeepSeek.find(level, wanted, from);
        if (found != null) {
            cir.setReturnValue(found.orElse(null));
        }
    }
}
