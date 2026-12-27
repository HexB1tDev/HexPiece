// Compile-only API stub (Minecraft 1.20.1 / Forge 47 / PlayerAnimator). Never packaged; see verify/api-allowlist.txt.
package net.minecraft.world.level;

/** Real hierarchy: BlockGetter -> LevelHeightAccessor. */
public interface BlockGetter extends LevelHeightAccessor {
    /** getBlockState (4.1.42: the foundation) */ net.minecraft.world.level.block.state.BlockState m_8055_(net.minecraft.core.BlockPos pos);
    /** getBlockEntity(pos) (2.1.2: in a land being made) */ default net.minecraft.world.level.block.entity.BlockEntity m_7702_(net.minecraft.core.BlockPos pos) { throw new UnsupportedOperationException(); }
}
