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

import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ArmorMaterials;
import net.minecraft.world.item.crafting.Ingredient;

/**
 * 4.8.3 (the owner: "custom armor, like, you decide how much armor they get"): a wardrobe piece's own armour material, its protection
 * as PieceArmor gives it (one piece, one slot: the same whatever slot the game asks for). Cloth: it is put on with leather's sound and
 * mended with leather.
 */
final class PieceMaterial implements ArmorMaterial {
    private final PieceArmor piece;

    PieceMaterial(PieceArmor piece) {
        this.piece = piece;
    }

    /** getDurabilityForType. */
    @Override
    public int m_266425_(ArmorItem.Type type) {
        return this.piece.durability();
    }

    /** getDefenseForType. */
    @Override
    public int m_7366_(ArmorItem.Type type) {
        return this.piece.defense();
    }

    /** getEnchantmentValue. */
    @Override
    public int m_6646_() {
        return PieceArmor.ENCHANTABILITY;
    }

    /** getEquipSound: leather's. */
    @Override
    public SoundEvent m_7344_() {
        ArmorMaterial leather = ArmorMaterials.LEATHER;
        return leather.m_7344_();
    }

    /** getRepairIngredient: leather's. */
    @Override
    public Ingredient m_6230_() {
        ArmorMaterial leather = ArmorMaterials.LEATHER;
        return leather.m_6230_();
    }

    /** getName (the game names the armour's default texture after it; PieceArmorItem gives its own). */
    @Override
    public String m_6082_() {
        return "hexhaki:" + this.piece.key();
    }

    /** getToughness. */
    @Override
    public float m_6651_() {
        return this.piece.toughness();
    }

    /** getKnockbackResistance. */
    @Override
    public float m_6649_() {
        return this.piece.knockback();
    }
}
