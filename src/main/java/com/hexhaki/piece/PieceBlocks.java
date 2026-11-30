package com.hexhaki.piece;

import com.hexhaki.piece.ship.ShipHelmBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/** 4.3.8: HexPiece's blocks: the Ship's Helm (ship/ShipHelmBlock), its item in PieceItems. */
public final class PieceBlocks {
    private static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, HexPiece.MODID);
    public static final RegistryObject<Block> SHIP_HELM = BLOCKS.register("ship_helm", () -> new ShipHelmBlock(
        BlockBehaviour.Properties.m_284310_().m_60978_(2.0F).m_60955_().m_60918_(SoundType.f_56736_)));

    /** 4.4.3: the Ship's Cannon (ship/ShipCannonBlock), its item in PieceItems. */
    public static final RegistryObject<Block> SHIP_CANNON = BLOCKS.register("ship_cannon", () -> new com.hexhaki.piece.ship.ShipCannonBlock(
        BlockBehaviour.Properties.m_284310_().m_60978_(3.0F).m_60955_().m_60918_(SoundType.f_56736_)));

    private PieceBlocks() {
    }

    static void register(IEventBus modBus) {
        BLOCKS.register(modBus);
    }
}
