// Compile-only API stub (Minecraft 1.20.1 / Forge 47 / PlayerAnimator). Never packaged; see verify/api-allowlist.txt.
package net.minecraft.world.level.block.state;

public abstract class BlockBehaviour {
    public abstract static class BlockStateBase extends StateHolder<net.minecraft.world.level.block.Block, BlockState> {
        /** randomTick(level, pos, random) (1.3.29: a watered crop may grow a step) */ public void m_222972_(net.minecraft.server.level.ServerLevel level, net.minecraft.core.BlockPos pos, net.minecraft.util.RandomSource random) { throw new UnsupportedOperationException(); }
        /** getDestroyProgress(player, level, pos) (4.4.0) */ public float m_60625_(net.minecraft.world.entity.player.Player player, net.minecraft.world.level.BlockGetter level, net.minecraft.core.BlockPos pos) { throw new UnsupportedOperationException(); }
        /** getSoundType (4.4.0) */ public net.minecraft.world.level.block.SoundType m_60827_() { throw new UnsupportedOperationException(); }
        /** canBeReplaced() (5.3.7: where a Block Homie turns back into its block) */ public boolean m_247087_() { throw new UnsupportedOperationException(); }
        /** updateShape(direction, neighbour, level, pos, neighbourPos) (4.4.0) */ public BlockState m_60728_(net.minecraft.core.Direction direction, BlockState neighbour, net.minecraft.world.level.LevelAccessor level, net.minecraft.core.BlockPos pos, net.minecraft.core.BlockPos neighbourPos) { throw new UnsupportedOperationException(); }
        /** isSolidRender(level, pos) (4.4.5) */ public boolean m_60804_(net.minecraft.world.level.BlockGetter level, net.minecraft.core.BlockPos pos) { throw new UnsupportedOperationException(); }
        /** getRenderShape (4.4.5) */ public net.minecraft.world.level.block.RenderShape m_60799_() { throw new UnsupportedOperationException(); }
        /** isAir */ public boolean m_60795_() { throw new UnsupportedOperationException(); }
        /** hasBlockEntity (2.2.0: a container the Haki slash cuts always drops what it holds) */ public boolean m_155947_() { throw new UnsupportedOperationException(); }
        /** getDestroySpeed(level, pos) */ public float m_60800_(net.minecraft.world.level.BlockGetter level, net.minecraft.core.BlockPos pos) { throw new UnsupportedOperationException(); }
        /** is(tag) */ public boolean m_204336_(net.minecraft.tags.TagKey<net.minecraft.world.level.block.Block> tag) { throw new UnsupportedOperationException(); }
        /** requiresCorrectToolForDrops */ public boolean m_60834_() { throw new UnsupportedOperationException(); }
        /** getMenuProvider (1.1.8) */ public net.minecraft.world.MenuProvider m_60750_(net.minecraft.world.level.Level level, net.minecraft.core.BlockPos pos) { throw new UnsupportedOperationException(); }
        /** getBlock */ public net.minecraft.world.level.block.Block m_60734_() { throw new UnsupportedOperationException(); }
        /** getFluidState */ public net.minecraft.world.level.material.FluidState m_60819_() { throw new UnsupportedOperationException(); }
        /** rotate(rotation) (4.3.8) */ public BlockState m_60717_(net.minecraft.world.level.block.Rotation rotation) { throw new UnsupportedOperationException(); }
        /** isCollisionShapeFullBlock(level, pos) (4.3.8; the original's) */ public boolean m_60838_(net.minecraft.world.level.BlockGetter level, net.minecraft.core.BlockPos pos) { throw new UnsupportedOperationException(); }
        /** canOcclude (4.3.8) */ public boolean m_60815_() { throw new UnsupportedOperationException(); }
        /** getMapColor(level, pos) (5.2.1: the land a ship's chart shows) */ public net.minecraft.world.level.material.MapColor m_284242_(net.minecraft.world.level.BlockGetter level, net.minecraft.core.BlockPos pos) { throw new UnsupportedOperationException(); }
        /** isFaceSturdy(level, pos, direction) (1.2.1: firm ground for a quilt) */ public boolean m_60783_(net.minecraft.world.level.BlockGetter level, net.minecraft.core.BlockPos pos, net.minecraft.core.Direction side) { throw new UnsupportedOperationException(); }
        /** getCollisionShape(level, pos) */ public net.minecraft.world.phys.shapes.VoxelShape m_60812_(net.minecraft.world.level.BlockGetter level, net.minecraft.core.BlockPos pos) { throw new UnsupportedOperationException(); }
    }

    /** use(state, level, pos, player, hand, hit) (4.3.8) */ public net.minecraft.world.InteractionResult m_6227_(BlockState state, net.minecraft.world.level.Level level, net.minecraft.core.BlockPos pos, net.minecraft.world.entity.player.Player player, net.minecraft.world.InteractionHand hand, net.minecraft.world.phys.BlockHitResult hit) { throw new UnsupportedOperationException(); }
    /** getShape(state, level, pos, context) (4.3.8) */ public net.minecraft.world.phys.shapes.VoxelShape m_5940_(BlockState state, net.minecraft.world.level.BlockGetter level, net.minecraft.core.BlockPos pos, net.minecraft.world.phys.shapes.CollisionContext context) { throw new UnsupportedOperationException(); }

    /** 4.3.8: BlockBehaviour.Properties */
    public static class Properties {
        /** of */ public static Properties m_284310_() { throw new UnsupportedOperationException(); }
        /** strength(both) */ public Properties m_60978_(float strength) { throw new UnsupportedOperationException(); }
        /** strength(to break, against explosions) (2.1.5) */ public Properties m_60913_(float strength, float resistance) { throw new UnsupportedOperationException(); }
        /** requiresCorrectToolForDrops (2.1.5) */ public Properties m_60999_() { throw new UnsupportedOperationException(); }
        /** mapColor(color) (2.1.5) */ public Properties m_284180_(net.minecraft.world.level.material.MapColor color) { throw new UnsupportedOperationException(); }
        /** noOcclusion */ public Properties m_60955_() { throw new UnsupportedOperationException(); }
        /** sound */ public Properties m_60918_(net.minecraft.world.level.block.SoundType sound) { throw new UnsupportedOperationException(); }
    }
}
