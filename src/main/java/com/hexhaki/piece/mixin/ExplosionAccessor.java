package com.hexhaki.piece.mixin;

import net.minecraft.world.level.Explosion;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * 4.9.8: an explosion's size (Explosion.radius, SRG f_46017_, private; Forge gives its place and its source but not its size), for how
 * hard it hits a ship's hull (fleet/FleetServer.exploded).
 */
@Mixin(value = Explosion.class, remap = false)
public interface ExplosionAccessor {
    @Accessor(value = "f_46017_", remap = false)
    float hexpiece$radius();
}
