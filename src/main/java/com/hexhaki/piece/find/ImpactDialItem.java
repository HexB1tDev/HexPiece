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

/** The Impact Dial: held up, it takes in one blow; used again, it gives it back (server/FindsServer). It keeps the blow on its own stack. */
public final class ImpactDialItem extends FoundItem {
    static final String BLOW = "blow";
    static final String UNTIL = "until";

    public ImpactDialItem() {
        super(Rank.LEGENDARY);
    }

    @Override
    protected String kind() {
        return "Impact Dial";
    }

    @Override
    protected String label() {
        return "a shell of the sky islands";
    }

    @Override
    protected List<String> says() {
        return lines();
    }

    static List<String> lines() {
        return List.of("\u00a77Held up just before a blow from in front, it swallows it whole",
            "\u00a77Used again, it gives back up to \u00a7f" + (int) FindRules.MOST / 2 + "\u00a77 hearts of it as a blast",
            "\u00a78It keeps a blow for a minute, then rests " + FindRules.DIAL_REST / 20 + " seconds.", "\u00a78The blast breaks no block.");
    }

    /** The blow {@code stack} keeps at {@code now} (0: none). */
    public static float blow(ItemStack stack, long now) {
        CompoundTag tag = stack.m_41783_();
        return tag == null || !tag.m_128441_(BLOW) || tag.m_128454_(UNTIL) <= now || tag.m_128454_(UNTIL) > now + FindRules.KEEPS ? 0.0F : tag.m_128457_(BLOW);
    }

    /** Whether {@code stack} shows a blow in it: what its picture and its colour go by. */
    public static boolean full(ItemStack stack) {
        CompoundTag tag = stack.m_41783_();
        return tag != null && tag.m_128441_(BLOW);
    }

    /** {@code stack} keeps {@code blow} from {@code now}, or nothing any more (0). */
    public static void keep(ItemStack stack, float blow, long now) {
        CompoundTag tag = stack.m_41783_() == null ? new CompoundTag() : stack.m_41783_();
        if (blow > 0.0F) {
            tag.m_128350_(BLOW, blow);
            tag.m_128356_(UNTIL, now + FindRules.KEEPS);
        } else {
            tag.m_128473_(BLOW);
            tag.m_128473_(UNTIL);
        }
        stack.m_41751_(tag);
    }

    @Override
    public void m_7373_(ItemStack stack, Level level, List<Component> lines, TooltipFlag flag) {
        super.m_7373_(stack, level, lines, flag);
        if (full(stack)) {
            lines.add(Component.m_237113_(String.format(java.util.Locale.ROOT, "\u00a76A blow of %.1f hearts is in it", stack.m_41783_().m_128457_(BLOW) / 2.0F)));
        }
    }

    @Override
    public void m_6883_(ItemStack stack, Level level, Entity holder, int slot, boolean held) {
        super.m_6883_(stack, level, holder, slot, held);
        if (!level.f_46443_ && full(stack) && blow(stack, level.m_46467_()) <= 0.0F) {
            keep(stack, 0.0F, 0L); // kept too long
        }
    }

    @Override
    public boolean shouldCauseReequipAnimation(ItemStack old, ItemStack now, boolean slotChanged) {
        return slotChanged; // a blow going in or out is no other shell
    }

    @Override
    public InteractionResultHolder<ItemStack> m_7203_(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.m_21120_(hand);
        if (player instanceof ServerPlayer p) {
            FindsServer.dial(p, stack, hand);
        }
        return InteractionResultHolder.m_19096_(stack);
    }
}
