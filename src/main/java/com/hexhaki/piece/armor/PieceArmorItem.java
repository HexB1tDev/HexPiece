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
package com.hexhaki.piece.armor;

import java.util.function.Consumer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import net.minecraftforge.fml.DistExecutor;

/**
 * 2.3.1: one piece of the owner's One Piece armor, worn in its slot. 4.8.3: the owner's wardrobe, each piece its own protection
 * (PieceMaterial, as PieceArmor gives it); drawn as its own mesh through Forge's armor-model hook ({@code client/armor/ArmorClient}) on
 * the wardrobe's one atlas.
 */
public final class PieceArmorItem extends ArmorItem {
    private final PieceArmor piece;

    public PieceArmorItem(PieceArmor piece) {
        super(new PieceMaterial(piece), type(piece.slot()), new Item.Properties());
        this.piece = piece;
    }

    public PieceArmor piece() {
        return this.piece;
    }

    static ArmorItem.Type type(PieceArmor.Slot slot) {
        return switch (slot) {
            case HEAD -> ArmorItem.Type.HELMET;
            case CHEST -> ArmorItem.Type.CHESTPLATE;
            case LEGS -> ArmorItem.Type.LEGGINGS;
            case FEET -> ArmorItem.Type.BOOTS;
        };
    }

    /**
     * Forge calls this from Item's constructor (on a client only), before {@link #piece} is set: the hook asks for the piece when it
     * first draws it.
     */
    @Override
    public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> consumer.accept(new com.hexhaki.piece.client.armor.ArmorClient(this::piece)));
    }

    @Override
    public String getArmorTexture(ItemStack stack, Entity entity, EquipmentSlot slot, String type) {
        // 4.8.3: the owner's wardrobe: one atlas for every piece (tools/wardrobe_bake.py)
        return PieceArmor.CLOTHES_TEXTURE;
    }
}
