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

import java.util.List;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

/**
 * Hexes lying on the ground or in a chest: a pouch with its amount in its tag, looking as full as it is (its model's overrides read
 * CustomModelData, {@link HexRules#look}). It is carried as any item is, and goes into the purse only when its owner right-clicks with it in
 * the hand ({@link #m_7203_}). Pouches picked up are poured into the one already carried (server/HexServer.pickedUp), so they never fill a
 * pack.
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

    @Override
    public void m_7373_(ItemStack stack, Level level, List<Component> lines, TooltipFlag flag) {
        lines.add(Component.m_237113_("\u00a77Right click with it in your hand: into your purse."));
    }

    /** Right click: all of the held stack into its owner's purse. */
    @Override
    public InteractionResultHolder<ItemStack> m_7203_(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.m_21120_(hand);
        if (player instanceof ServerPlayer owner) {
            long amount = amount(stack);
            stack.m_41764_(0);
            com.hexhaki.piece.server.HexServer.earn(owner, amount, "Put away");
        }
        return InteractionResultHolder.m_19092_(stack, level.f_46443_);
    }
}
