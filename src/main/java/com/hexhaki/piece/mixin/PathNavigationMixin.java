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
        }
    }
}
