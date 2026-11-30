package com.hexhaki.piece.ship;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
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
 * 4.4.3: the Ship's Cannon (a black iron barrel on a wooden carriage). Placed, its barrel points the way the one placing it looks. Used
 * with a cannonball and gunpowder in one's pack (ship/Cannons), it fires toward where one looks (within its swing), in the world or
 * aboard a ship (ship/ShipEdit, her cannons used at sea).
 */
public class ShipCannonBlock extends HorizontalDirectionalBlock {
    static final VoxelShape SHAPE = Block.m_49796_(1.5, 0.0, 0.0, 14.5, 10.5, 16.0);

    @SuppressWarnings("this-escape") // the game's own blocks set their default state so
    public ShipCannonBlock(Properties properties) {
        super(properties);
        this.m_49959_(this.m_49965_().m_61090_().m_61124_(HorizontalDirectionalBlock.f_54117_, Direction.NORTH));
    }

    @Override
    protected void m_7926_(StateDefinition.Builder<Block, BlockState> builder) {
        builder.m_61104_(HorizontalDirectionalBlock.f_54117_);
    }

    /** Placed: its barrel the way one looks. */
    @Override
    public BlockState m_5573_(BlockPlaceContext context) {
        return this.m_49966_().m_61124_(HorizontalDirectionalBlock.f_54117_, context.m_8125_());
    }

    @Override
    public InteractionResult m_6227_(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (!level.f_46443_ && level instanceof ServerLevel server && player instanceof ServerPlayer gunner) {
            Direction d = state.m_61143_(HorizontalDirectionalBlock.f_54117_);
            Cannons.fire(server, gunner, pos.m_123341_() + 0.5, pos.m_123342_() + Cannons.BORE, pos.m_123343_() + 0.5, d.m_122429_(),
                d.m_122431_(), null, "w" + pos.m_121878_());
        }
        return InteractionResult.m_19078_(level.f_46443_);
    }

    @Override
    public VoxelShape m_5940_(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }
}
