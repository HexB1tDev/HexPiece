// Compile-only API stub (Minecraft 1.20.1 / Forge 47 / PlayerAnimator). Never packaged; see verify/api-allowlist.txt.
package net.minecraft.world.level.block.entity;

public abstract class BlockEntity {
    /** loadStatic(pos, state, tag) (4.4.0) */ public static BlockEntity m_155241_(net.minecraft.core.BlockPos pos, net.minecraft.world.level.block.state.BlockState state, net.minecraft.nbt.CompoundTag tag) { throw new UnsupportedOperationException(); }
    /** saveWithFullMetadata */ public final net.minecraft.nbt.CompoundTag m_187480_() { throw new UnsupportedOperationException(); }
    /** load */ public void m_142466_(net.minecraft.nbt.CompoundTag tag) { throw new UnsupportedOperationException(); }
    /** setChanged */ public void m_6596_() { throw new UnsupportedOperationException(); }
    /** getPersistentData (Forge's IForgeBlockEntity) */ public net.minecraft.nbt.CompoundTag getPersistentData() { throw new UnsupportedOperationException(); }
    /** getType */ public BlockEntityType<?> m_58903_() { throw new UnsupportedOperationException(); }
}
