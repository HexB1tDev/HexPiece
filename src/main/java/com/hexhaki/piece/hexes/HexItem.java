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
package com.hexhaki.piece.hexes;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * Hexes lying on the ground or in a chest: a pouch with its amount in its tag, looking as full as it is (its model's overrides read
 * CustomModelData, {@link HexRules#look}). It never stays in a pack: walked over, it goes into the purse at once, a full pack or not
 * (server/HexServer.pickedUp); taken out of a chest, on the next tick in the pack ({@link #m_6883_}).
 */
public final class HexItem extends Item {
    public static final String ID = "hexes";
    static final String AMOUNT = "Hexes";

    public HexItem() {
        super(new Item.Properties());
    }

    /** A pouch of {@code amount} Hexes. */
    public static ItemStack of(long amount) {
        ItemStack stack = new ItemStack(com.hexhaki.piece.PieceItems.HEXES.get(), 1);
        CompoundTag tag = new CompoundTag();
        tag.m_128356_(AMOUNT, Math.max(1L, Math.min(HexRules.MOST, amount)));
        tag.m_128405_("CustomModelData", HexRules.look(amount));
        stack.m_41751_(tag);
        return stack;
    }

    /** {@code count} of {@code item} in one stack: of Hexes, one pouch of that many. */
    public static ItemStack stack(Item item, int count) {
        return item instanceof HexItem ? of(count) : new ItemStack(item, count);
    }

    /** What {@code stack} holds in all (0: no pouch); one with nothing written on it is a single coin. */
    public static long amount(ItemStack stack) {
        if (stack.m_41619_() || !(stack.m_41720_() instanceof HexItem)) {
            return 0L;
        }
        CompoundTag tag = stack.m_41783_();
        long one = tag != null && tag.m_128441_(AMOUNT) ? Math.max(0L, Math.min(HexRules.MOST, tag.m_128454_(AMOUNT))) : 1L;
        return Math.min(HexRules.MOST, one * stack.m_41613_());
    }

    @Override
    public Component m_7626_(ItemStack stack) {
        return Component.m_237113_(HexRules.say(amount(stack)));
    }

    /** In a player's pack: into their purse. */
    @Override
    public void m_6883_(ItemStack stack, Level level, Entity holder, int slot, boolean held) {
        if (level.f_46443_ || !(holder instanceof ServerPlayer player)) {
            return;
        }
        long amount = amount(stack);
        stack.m_41764_(0);
        com.hexhaki.piece.server.HexServer.earn(player, amount, "Found");
    }
}
