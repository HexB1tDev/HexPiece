// Compile-only API stub (Minecraft 1.20.1 / Forge 47 / PlayerAnimator). Never packaged; see verify/api-allowlist.txt.
package net.minecraft.world.level;

/** 2.1.4: the world's rules (the original's SupremeHakiDestruction reads mobGriefing). */
public class GameRules {
    /** RULE_MOBGRIEFING */ public static final Key<BooleanValue> f_46132_ = null;
    /** RULE_KEEPINVENTORY (7.0.7) */ public static final Key<BooleanValue> f_46133_ = null;
    /** RULE_NATURAL_REGENERATION */ public static final Key<BooleanValue> f_46139_ = null;
    /** RULE_DOMOBSPAWNING (5.3.8: the sea's own ships come only where mobs do) */ public static final Key<BooleanValue> f_46134_ = null;

    /** getBoolean */ public boolean m_46207_(Key<BooleanValue> key) { throw new UnsupportedOperationException(); }

    public static final class Key<T> {
    }

    public static class BooleanValue {
    }
}
