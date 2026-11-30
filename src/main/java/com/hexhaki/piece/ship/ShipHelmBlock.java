package com.hexhaki.piece.ship;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * 4.3.8: the Ship's Helm (a ship's wheel on its pedestal). Built into a boat on the water, used: the boat is launched (ship/ShipAssembly:
 * every block joined to it becomes the ship); aboard, used again: its pilot takes it (client/ship/ShipClient), and docks her there.
 *
 * <p>It faces whoever places it (its FACING: the side its wheel faces, where the helmsman stands); her bow is the other way, past the
 * pedestal: the way the one who placed it looked ({@link #bow}).
 */
public class ShipHelmBlock extends HorizontalDirectionalBlock {
    static final VoxelShape SHAPE = Block.m_49796_(2.0, 0.0, 2.0, 14.0, 16.0, 14.0);

    @SuppressWarnings("this-escape") // the game's own blocks set their default state so
    public ShipHelmBlock(Properties properties) {
        super(properties);
        this.m_49959_(this.m_49965_().m_61090_().m_61124_(HorizontalDirectionalBlock.f_54117_, Direction.NORTH));
    }

    @Override
    protected void m_7926_(StateDefinition.Builder<Block, BlockState> builder) {
        builder.m_61104_(HorizontalDirectionalBlock.f_54117_);
    }

    /** Placed: its wheel toward the one placing it. */
    @Override
    public BlockState m_5573_(BlockPlaceContext context) {
        return this.m_49966_().m_61124_(HorizontalDirectionalBlock.f_54117_, context.m_8125_().m_122424_());
    }

    /** The way her bow points when this helm launches her: away from the wheel's face, past the pedestal. */
    public static Direction bow(BlockState state) {
        return state.m_61143_(HorizontalDirectionalBlock.f_54117_).m_122424_();
    }

    @Override
    public InteractionResult m_6227_(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (!level.f_46443_ && level instanceof ServerLevel server) {
            // 4.6.1: a side's ship at anchor weighs anchor (her own crew's ship still), any other helm launches its ship
            if (NpcShips.helmUsed(server, pos)) {
                return InteractionResult.m_19078_(level.f_46443_);
            }
            ShipAssembly.launch(server, pos, player);
        }
        return InteractionResult.m_19078_(level.f_46443_);
    }

    @Override
    public VoxelShape m_5940_(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }
}
