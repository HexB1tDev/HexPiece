// Compile-only API stub (Minecraft 1.20.1 / Forge 47 / PlayerAnimator). Never packaged; see verify/api-allowlist.txt.
package net.minecraftforge.event.entity.living;

/** 6.9.8: a living body's effects. */
public class MobEffectEvent extends LivingEvent {
    /** Whether an effect may take hold (a result: DENY keeps it off). */
    public static class Applicable extends MobEffectEvent {
        public net.minecraft.world.effect.MobEffectInstance getEffectInstance() { throw new UnsupportedOperationException(); }
    }
}
