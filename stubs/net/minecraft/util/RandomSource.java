// Compile-only API stub (Minecraft 1.20.1 / Forge 47 / PlayerAnimator). Never packaged; see verify/api-allowlist.txt.
package net.minecraft.util;

public interface RandomSource {
    /** nextLong (2.1.4) */ default long m_188505_() { throw new UnsupportedOperationException(); }
    /** create(seed) (4.4.5) */ static RandomSource m_216335_(long seed) { throw new UnsupportedOperationException(); }
    /** setSeed (4.4.5) */ default void m_188584_(long seed) { throw new UnsupportedOperationException(); }
    /** nextFloat */ float m_188501_();
    /** nextDouble */ double m_188500_();
    /** nextInt(bound) */ int m_188503_(int bound);
    /** nextBoolean */ boolean m_188499_();
}
