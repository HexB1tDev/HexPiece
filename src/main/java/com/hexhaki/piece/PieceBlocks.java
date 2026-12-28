/*
 * HexPiece: a One Piece fan mod for Minecraft Forge 1.20.1.
 * Copyright (c) 2026 HexB1tDev. All rights reserved. Created, designed and maintained by HexB1tDev.
 *
 * HexPiece is an unofficial, non-commercial fan work based on ONE PIECE by Eiichiro Oda. ONE PIECE and all related names,
 * characters and elements are the property of Eiichiro Oda, Shueisha and Toei Animation. HexB1tDev does not own the source
 * material and claims no rights to it.
 * NOT AN OFFICIAL MINECRAFT PRODUCT. NOT APPROVED BY OR ASSOCIATED WITH MOJANG OR MICROSOFT.
 * See LICENSE, LEGAL.md and CREDITS.md.
 */
package com.hexhaki.piece;

import com.hexhaki.piece.ruin.Gilt;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * HexPiece's blocks: the gilded stone the old world's statues shine with ({@link Gilt}; faces and drops by tools/gilt_textures.py). It is mined as
 * any stone and gives cobblestone, seldom a nugget; silk touch keeps it whole for whoever builds with it.
 */
public final class PieceBlocks {
    private static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, HexPiece.MODID);
    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, HexPiece.MODID);

    static {
        for (String id : new String[] {Gilt.LEAF, Gilt.WORN}) {
            String name = id.substring(HexPiece.MODID.length() + 1);
            var block = BLOCKS.register(name, () -> new Block(BlockBehaviour.Properties.m_284310_().m_284180_(MapColor.f_283757_).m_60918_(SoundType.f_56742_).m_60999_().m_60913_(1.5F, 6.0F)));
            ITEMS.register(name, () -> new BlockItem(block.get(), new Item.Properties()));
        }
    }

    private PieceBlocks() {
    }

    static void register(IEventBus bus) {
        BLOCKS.register(bus);
        ITEMS.register(bus);
    }
}
