// Compile-only API stub (Minecraft 1.20.1 / Forge 47). Never packaged; see verify/api-allowlist.txt.
package net.minecraftforge.event.entity.living;

/** 2.7.0: a living body landing (@Cancelable: no fall damage); the dragon's flight never ends in one. */
public class LivingFallEvent extends LivingEvent {
    public void setCanceled(boolean cancel) { throw new UnsupportedOperationException(); }
    public float getDistance() { throw new UnsupportedOperationException(); }
    public void setDistance(float distance) { throw new UnsupportedOperationException(); }
    public float getDamageMultiplier() { throw new UnsupportedOperationException(); }
    public void setDamageMultiplier(float damageMultiplier) { throw new UnsupportedOperationException(); }
}
