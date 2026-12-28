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
package com.hexhaki.piece.find;

import com.hexhaki.piece.FruitRanks.Rank;
import com.hexhaki.piece.server.FindsServer;
import com.hexhaki.piece.treasure.FoundItem;
import java.util.List;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

/**
 * The Vivre Card: a blank sheet until somebody uses it, then four pieces of it are theirs, to be given to friends. A piece crawls toward its
 * maker wherever they are, and burns while they are badly hurt (server/FindsServer.points writes both on it).
 */
public final class VivreCardItem extends FoundItem {
    public static final String MAKER = "maker";
    public static final String NAME = "name";
    public static final String MADE = "made";
    public static final String X = "x";
    public static final String Z = "z";
    public static final String BURNS = "burns";
    /** Whether its maker is nowhere it could crawl to: away, or in another world. */
    public static final String LOST = "lost";

    public VivreCardItem() {
        super(Rank.RARE);
    }

    @Override
    protected String kind() {
        return "Vivre Card";
    }

    @Override
    protected String label() {
        return "a sheet of paper that breathes";
    }

    /** Whose it is, or null for a blank sheet. */
    public static UUID maker(ItemStack stack) {
        CompoundTag tag = stack.m_41783_();
        if (tag == null || !tag.m_128441_(MAKER)) {
            return null;
        }
        try {
            return UUID.fromString(tag.m_128461_(MAKER));
        } catch (IllegalArgumentException other) {
            return null;
        }
    }

    @Override
    protected List<String> says() {
        return blank();
    }

    static List<String> blank() {
        return List.of("\u00a77Use it, and it is made of you: " + FindRules.PIECES + " pieces, one for each friend", "\u00a77A piece crawls toward you wherever you are",
            "\u00a77It burns while you are badly hurt", "\u00a78A new sheet makes the pieces of the last one crumble.");
    }

    static List<String> made(String of) {
        return List.of("\u00a77It crawls toward \u00a7f" + of, "\u00a77It burns while they are badly hurt", "\u00a78Spinning on the spot: they are not in this world now.");
    }

    @Override
    public Component m_7626_(ItemStack stack) {
        return maker(stack) == null ? super.m_7626_(stack)
            : Component.m_237113_(this.rank.code + stack.m_41783_().m_128461_(NAME) + "'s ").m_7220_(Component.m_237115_(this.m_5671_(stack)));
    }

    @Override
    public void m_7373_(ItemStack stack, Level level, List<Component> lines, TooltipFlag flag) {
        for (String line : maker(stack) == null ? blank() : made(stack.m_41783_().m_128461_(NAME))) {
            lines.add(Component.m_237113_(line));
        }
    }

    @Override
    public void m_6883_(ItemStack stack, Level level, Entity holder, int slot, boolean held) {
        super.m_6883_(stack, level, holder, slot, held);
        if (!level.f_46443_ && holder instanceof ServerPlayer p && (level.m_46467_() + slot) % FindRules.ASKS == 0L && maker(stack) != null) {
            FindsServer.points(p, stack);
        }
    }

    @Override
    public boolean shouldCauseReequipAnimation(ItemStack old, ItemStack now, boolean slotChanged) {
        return slotChanged; // it is told where its maker is over and over: the hand stays up
    }

    @Override
    public InteractionResultHolder<ItemStack> m_7203_(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.m_21120_(hand);
        if (maker(stack) != null) {
            return InteractionResultHolder.m_19098_(stack);
        }
        if (player instanceof ServerPlayer p) {
            FindsServer.tear(p, stack);
        }
        return InteractionResultHolder.m_19096_(player.m_21120_(hand));
    }
}
