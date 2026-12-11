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
package com.hexhaki.piece.wanted;

import java.util.List;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

/**
 * 4.5.2: the wanted poster a seagull brings a pirate when their bounty is published (server/BountyPosters): one a poster, its words in
 * its tag (whose, their title, the bounty) and in its tooltip, as the posters print them.
 */
public final class WantedPosterItem extends Item {
    public static final String ITEM = "wanted_poster";
    static final String NAME = "WantedName";
    static final String TITLE = "WantedTitle";
    static final String BOUNTY = "WantedBounty";

    public WantedPosterItem() {
        super(new Item.Properties().m_41487_(1).m_41497_(Rarity.UNCOMMON));
    }

    /** A poster of {@code name}, {@code title}, {@code bounty} berries. */
    public static ItemStack of(Item item, String name, String title, long bounty) {
        ItemStack stack = new ItemStack(item, 1);
        CompoundTag tag = new CompoundTag();
        tag.m_128359_(NAME, name);
        tag.m_128359_(TITLE, title);
        tag.m_128356_(BOUNTY, bounty);
        stack.m_41751_(tag);
        return stack;
    }

    /** Whose poster it is ("" if none). */
    public static String name(ItemStack stack) {
        CompoundTag tag = stack.m_41783_();
        return tag == null ? "" : tag.m_128461_(NAME);
    }

    /** 4.6.2: the rank printed on it (its title when posted). */
    public static String title(ItemStack stack) {
        CompoundTag tag = stack.m_41783_();
        return tag == null ? "" : tag.m_128461_(TITLE);
    }

    /** Its bounty in berries (0 if none). */
    public static long bounty(ItemStack stack) {
        CompoundTag tag = stack.m_41783_();
        return tag == null ? 0L : tag.m_128454_(BOUNTY);
    }

    @Override
    public void m_7373_(ItemStack stack, Level level, List<Component> lines, TooltipFlag flag) {
        CompoundTag tag = stack.m_41783_();
        if (tag == null || !tag.m_128441_(BOUNTY)) {
            return;
        }
        for (String line : BountyPosting.tooltip(tag.m_128461_(NAME), tag.m_128461_(TITLE), tag.m_128454_(BOUNTY))) {
            lines.add(Component.m_237113_(line));
        }
    }
}
