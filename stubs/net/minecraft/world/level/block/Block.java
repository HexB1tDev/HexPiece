// Compile-only API stub (Minecraft 1.20.1 / Forge 47 / PlayerAnimator). Never packaged; see verify/api-allowlist.txt.
package net.minecraft.world.level.block;

public class Block extends net.minecraft.world.level.block.state.BlockBehaviour implements net.minecraft.world.level.ItemLike { // as in 1.20.1
    /** getId(state) */ public static int m_49956_(net.minecraft.world.level.block.state.BlockState state) { throw new UnsupportedOperationException(); }
    /** defaultBlockState */ public final net.minecraft.world.level.block.state.BlockState m_49966_() { throw new UnsupportedOperationException(); }
    /** 4.3.8: a block of HexPiece's own (ship/ShipHelmBlock) */
    protected Block() {
    }
    public Block(net.minecraft.world.level.block.state.BlockBehaviour.Properties properties) {
    }
    /** box(x0, y0, z0, x1, y1, z1) (in sixteenths) */ public static net.minecraft.world.phys.shapes.VoxelShape m_49796_(double x0, double y0, double z0, double x1, double y1, double z1) { throw new UnsupportedOperationException(); }
    /** createBlockStateDefinition(builder) (4.3.8) */ protected void m_7926_(net.minecraft.world.level.block.state.StateDefinition.Builder<Block, net.minecraft.world.level.block.state.BlockState> builder) { }
    /** getStateForPlacement(context) (4.3.8) */ public net.minecraft.world.level.block.state.BlockState m_5573_(net.minecraft.world.item.context.BlockPlaceContext context) { throw new UnsupportedOperationException(); }
    /** registerDefaultState(state) (4.3.8) */ protected final void m_49959_(net.minecraft.world.level.block.state.BlockState state) { }
    /** getStateDefinition (4.3.8) */ public net.minecraft.world.level.block.state.StateDefinition<Block, net.minecraft.world.level.block.state.BlockState> m_49965_() { throw new UnsupportedOperationException(); }
    /** getDrops(state, level, pos, blockEntity, breaker, tool) (4.4.0) */ public static java.util.List<net.minecraft.world.item.ItemStack> m_49874_(net.minecraft.world.level.block.state.BlockState state, net.minecraft.server.level.ServerLevel level, net.minecraft.core.BlockPos pos, net.minecraft.world.level.block.entity.BlockEntity blockEntity, net.minecraft.world.entity.Entity breaker, net.minecraft.world.item.ItemStack tool) { throw new UnsupportedOperationException(); }
    /** popResource(level, pos, stack) (4.4.0) */ public static void m_49840_(net.minecraft.world.level.Level level, net.minecraft.core.BlockPos pos, net.minecraft.world.item.ItemStack stack) { throw new UnsupportedOperationException(); }
    /** getExplosionResistance (4.4.3) */ public float m_7325_() { throw new UnsupportedOperationException(); }
    /** stateById */ public static net.minecraft.world.level.block.state.BlockState m_49803_(int id) { throw new UnsupportedOperationException(); }
}
