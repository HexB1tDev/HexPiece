// Compile-only API stub (Minecraft 1.20.1 / Forge 47 / PlayerAnimator). Never packaged; see verify/api-allowlist.txt.
package net.minecraft.tags;

public interface DamageTypeTags {
    /** IS_FIRE (the original reads it) */ TagKey<Object> f_268745_ = null;
    /** BYPASSES_INVULNERABILITY (the original's FruitServer.physical reads it; 3.3.6: the astral spirit untouchable but by the void) */
    TagKey<Object> f_268738_ = null;
    /** IS_EXPLOSION (a guard never turns a blast aside entirely: pvp/GuardRules) */ TagKey<Object> f_268415_ = null;
    /** IS_FREEZING (3.1.9: the Ice fruit's body takes no cold; verify/api-allowlist.txt) */ TagKey<Object> f_268419_ = null;
}
