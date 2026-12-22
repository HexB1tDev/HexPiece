// Compile-only API stub (Minecraft 1.20.1 / Forge 47 / PlayerAnimator). Never packaged; see verify/api-allowlist.txt.
package net.minecraftforge.event.entity;

/** 4.3.8: Forge's (cancelable) mount and dismount */
public class EntityMountEvent extends EntityEvent {
    public net.minecraft.world.entity.Entity getEntityMounting() { throw new UnsupportedOperationException(); }
    public net.minecraft.world.entity.Entity getEntityBeingMounted() { throw new UnsupportedOperationException(); }
    public boolean isDismounting() { throw new UnsupportedOperationException(); }
    public boolean isMounting() { throw new UnsupportedOperationException(); }
}
