// Compile-only API stub (Minecraft 1.20.1 / Forge 47 / PlayerAnimator). Never packaged; see verify/api-allowlist.txt.
package net.minecraftforge.event.entity;

/** 5.4.4: posted by ServerLevel's EntityCallbacks.onTrackingEnd (and the client's) as an entity leaves its level, for whatever reason. */
public class EntityLeaveLevelEvent extends EntityEvent {
    public net.minecraft.world.level.Level getLevel() { throw new UnsupportedOperationException(); }
}
