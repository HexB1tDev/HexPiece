// Compile-only API stub (Minecraft 1.20.1 / Forge 47 / PlayerAnimator). Never packaged; see verify/api-allowlist.txt.
package com.mojang.math;

public interface Axis {
    /** YP (null is not a constant expression, so nothing is inlined) */ Axis f_252436_ = null;
    /** XP (joined.tsrg Axis b; the original HexHaki jar uses it) */ Axis f_252529_ = null;
    /** ZP (joined.tsrg Axis f; the original HexHaki jar uses it) */ Axis f_252403_ = null;

    /** rotationDegrees */ default org.joml.Quaternionf m_252977_(float degrees) { throw new UnsupportedOperationException(); }
    /** rotation(radians) (4.4.0: the interface's own method, joined.tsrg "rotation (F) m_252961_") */ org.joml.Quaternionf m_252961_(float radians);
}
