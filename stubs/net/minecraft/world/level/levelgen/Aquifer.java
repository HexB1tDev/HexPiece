// Compile-only API stub (Minecraft 1.20.1 / Forge 47 / PlayerAnimator). Never packaged; see verify/api-allowlist.txt.
package net.minecraft.world.level.levelgen;

public interface Aquifer {
    /** What a cave is filled with at a place. */
    interface FluidPicker {
        /** computeFluid */ FluidStatus m_183538_(int x, int y, int z);
    }

    /** A fluid and the height it stands to. */
    final class FluidStatus {
        public FluidStatus(int level, net.minecraft.world.level.block.state.BlockState fluid) { throw new UnsupportedOperationException(); }
    }
}
