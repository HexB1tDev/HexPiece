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

import com.hexhaki.piece.fleet.Decks;
import java.util.Set;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.level.pathfinder.Path;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 5.0.0: a walking mob aboard a ship gets no path of Minecraft's own (PathNavigation.createPath m_148222_, where every createPath and
 * moveTo comes to): Minecraft's pathfinder sees only the sea's blocks under her decks and would walk it into her walls. Her own walking
 * graph walks it instead (fleet/FleetShip.steer, fleet/DeckNav); its goals still choose its target and strike when it is in reach.
 *
 * <p>Every search that is made is timed (server/Minds.searches): the searches of the mod's own people may take only so long a tick.
 */
@Mixin(value = PathNavigation.class, remap = false)
public abstract class PathNavigationMixin {
    @Shadow(remap = false)
    @Final
    protected Mob f_26494_;

    @Inject(method = "m_148222_(Ljava/util/Set;IZIF)Lnet/minecraft/world/level/pathfinder/Path;", at = @At("HEAD"), cancellable = true,
        remap = false)
    private void hexpiece$deckWalker(Set<?> targets, int region, boolean upward, int accuracy, float range, CallbackInfoReturnable<Path> cir) {
        if ((Object) this instanceof GroundPathNavigation && Decks.walksDeck(this.f_26494_)) {
            cir.setReturnValue(null);
            return;
        }
        com.hexhaki.piece.server.Minds.searches(true);
    }

    @Inject(method = "m_148222_(Ljava/util/Set;IZIF)Lnet/minecraft/world/level/pathfinder/Path;", at = @At("RETURN"), remap = false)
    private void hexpiece$searched(Set<?> targets, int region, boolean upward, int accuracy, float range, CallbackInfoReturnable<Path> cir) {
        com.hexhaki.piece.server.Minds.searches(false);
    }
}
