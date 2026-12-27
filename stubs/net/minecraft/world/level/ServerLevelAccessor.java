// Compile-only API stub (Minecraft 1.20.1 / Forge 47 / PlayerAnimator). Never packaged; see verify/api-allowlist.txt.
package net.minecraft.world.level;

/** What a structure is placed in; ServerLevel is one. */
public interface ServerLevelAccessor extends LevelAccessor {
    /** getLevel (2.1.2) */ default net.minecraft.server.level.ServerLevel m_6018_() { throw new UnsupportedOperationException(); }
}
