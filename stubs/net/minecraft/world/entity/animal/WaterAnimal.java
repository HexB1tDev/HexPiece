// Compile-only API stub (Minecraft 1.20.1 / Forge 47 / PlayerAnimator). Never packaged; see verify/api-allowlist.txt.
package net.minecraft.world.entity.animal;

/** 4.4.1: fish, squid, dolphins: they swim under a ship, never come aboard. */
public abstract class WaterAnimal extends net.minecraft.world.entity.PathfinderMob {
    protected WaterAnimal(net.minecraft.world.entity.EntityType<? extends WaterAnimal> type, net.minecraft.world.level.Level level) {
        super(type, level);
    }
}
