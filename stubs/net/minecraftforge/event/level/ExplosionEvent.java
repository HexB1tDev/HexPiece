// Compile-only API stub (Minecraft 1.20.1 / Forge 47 / PlayerAnimator). Never packaged; see verify/api-allowlist.txt.
package net.minecraftforge.event.level;

/** 4.4.3 */
public class ExplosionEvent extends net.minecraftforge.eventbus.api.Event {
    public net.minecraft.world.level.Level getLevel() { throw new UnsupportedOperationException(); }
    public net.minecraft.world.level.Explosion getExplosion() { throw new UnsupportedOperationException(); }

    public static class Detonate extends ExplosionEvent {
        /** 1.5.1 */
        public java.util.List<net.minecraft.world.entity.Entity> getAffectedEntities() { throw new UnsupportedOperationException(); }
        public java.util.List<net.minecraft.core.BlockPos> getAffectedBlocks() { throw new UnsupportedOperationException(); }
    }
}
