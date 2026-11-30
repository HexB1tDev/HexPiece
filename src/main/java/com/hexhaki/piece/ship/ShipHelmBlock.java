package com.hexhaki.piece.ship;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * 4.4.0: the Ship's Helm (a ship's wheel on its post). Built into a boat on the water, used: the boat is launched (ship/ShipAssembly:
 * every block joined to it becomes the ship); aboard, used again: its pilot takes it (client/ship/ShipClient), and docks her there.
 */
public class ShipHelmBlock extends Block {
    static final VoxelShape SHAPE = Block.m_49796_(3.0, 0.0, 3.0, 13.0, 16.0, 13.0);

    public ShipHelmBlock(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult m_6227_(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (!level.f_46443_ && level instanceof ServerLevel server) {
            ShipAssembly.launch(server, pos, player);
        }
        return InteractionResult.m_19078_(level.f_46443_);
    }

    @Override
    public VoxelShape m_5940_(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }
}
