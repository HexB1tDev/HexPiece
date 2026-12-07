// Compile-only API stub (Minecraft 1.20.1 / Forge 47 / PlayerAnimator). Never packaged; see verify/api-allowlist.txt.
package net.minecraftforge.common.util;

/** 5.3.7: a block as it was before something is placed over it (a Block Homie turning back asks the place's protection). */
public class BlockSnapshot {
    /** create(dimension, level, pos): Forge 1.20.1 common/util/BlockSnapshot.java line 59 */
    public static BlockSnapshot create(net.minecraft.resources.ResourceKey<net.minecraft.world.level.Level> dim, net.minecraft.world.level.LevelAccessor level,
                                       net.minecraft.core.BlockPos pos) { throw new UnsupportedOperationException(); }
    /** getReplacedBlock: line 93 */ public net.minecraft.world.level.block.state.BlockState getReplacedBlock() { throw new UnsupportedOperationException(); }
}
