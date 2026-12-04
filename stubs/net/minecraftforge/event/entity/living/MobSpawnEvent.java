// Compile-only API stub (Minecraft 1.20.1 / Forge 47 / PlayerAnimator). Never packaged; see verify/api-allowlist.txt.
package net.minecraftforge.event.entity.living;

/** 4.9.5: Forge's mob spawn flow (event/entity/living/MobSpawnEvent.java). */
public abstract class MobSpawnEvent extends net.minecraftforge.event.entity.EntityEvent {
    @Override public net.minecraft.world.entity.Mob getEntity() { throw new UnsupportedOperationException(); }
    public double getX() { throw new UnsupportedOperationException(); }
    public double getY() { throw new UnsupportedOperationException(); }
    public double getZ() { throw new UnsupportedOperationException(); }

    public static class FinalizeSpawn extends MobSpawnEvent {
        public net.minecraft.world.entity.MobSpawnType getSpawnType() { throw new UnsupportedOperationException(); }
        public void setSpawnCancelled(boolean cancel) { throw new UnsupportedOperationException(); }
    }
}
