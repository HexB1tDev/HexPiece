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
