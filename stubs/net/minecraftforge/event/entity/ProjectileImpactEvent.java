// Compile-only API stub (Minecraft 1.20.1 / Forge 47 / PlayerAnimator). Never packaged; see verify/api-allowlist.txt.
package net.minecraftforge.event.entity;

/** The Observation rework: the original's shot hook (HakiEvents.observationProjectileImpact) calls into HexPiece; every member the original uses. */
public class ProjectileImpactEvent extends EntityEvent {
    public net.minecraft.world.phys.HitResult getRayTraceResult() { throw new UnsupportedOperationException(); }
    public net.minecraft.world.entity.projectile.Projectile getProjectile() { throw new UnsupportedOperationException(); }
    public void setImpactResult(ImpactResult result) { throw new UnsupportedOperationException(); }

    public enum ImpactResult {
        DEFAULT, SKIP_ENTITY, STOP_AT_CURRENT, STOP_AT_CURRENT_NO_DAMAGE
    }
}
