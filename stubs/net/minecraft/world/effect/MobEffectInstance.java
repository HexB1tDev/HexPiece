// Compile-only API stub (Minecraft 1.20.1 / Forge 47 / PlayerAnimator). Never packaged; see verify/api-allowlist.txt.
package net.minecraft.world.effect;

public class MobEffectInstance {
    public MobEffectInstance(MobEffect effect, int duration, int amplifier, boolean ambient, boolean visible, boolean showIcon) { throw new UnsupportedOperationException(); }
    /** 2.4.9: as the original's Conqueror release makes them */
    public MobEffectInstance(MobEffect effect, int duration, int amplifier, boolean ambient, boolean visible) { throw new UnsupportedOperationException(); }
    /** getEffect (5.4.9: the original's Haki effects gated, server/RyouServer.hakiEffect) */ public MobEffect m_19544_() { throw new UnsupportedOperationException(); }
    /** getDuration */ public int m_19557_() { throw new UnsupportedOperationException(); }
    /** isAmbient (2.2.6: the halo's own light) */ public boolean m_19571_() { throw new UnsupportedOperationException(); }
    /** getAmplifier */ public int m_19564_() { throw new UnsupportedOperationException(); }
}
