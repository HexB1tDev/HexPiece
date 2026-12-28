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
package com.hexhaki.piece.buster;

import com.hexhaki.piece.FruitRanks.Rank;
import com.hexhaki.piece.server.BusterServer;
import com.hexhaki.piece.treasure.FoundItem;
import java.util.List;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;

/** The Golden Den Den Mushi: its button held down on an island calls a Buster Call down on it (server/BusterServer). It answers once. */
public final class GoldenDenDenItem extends FoundItem {
    public GoldenDenDenItem() {
        super(Rank.MYTHICAL);
    }

    @Override
    protected String kind() {
        return "Golden Den Den Mushi";
    }

    @Override
    protected String label() {
        return "a Buster Call";
    }

    @Override
    protected List<String> says() {
        return lines();
    }

    static List<String> lines() {
        return List.of("\u00a77Calls a \u00a7fBuster Call\u00a77 down on the island you stand on",
            "\u00a77Two warships shell all of it for \u00a7f" + BusterRules.FIRES / 20 + "\u00a77 seconds, you too",
            "\u00a77The siren leaves \u00a7f" + BusterRules.OPENS / 20 + "\u00a77 seconds to run, or to get under a roof",
            "\u00a78Hold its button down to call. It answers once.", "\u00a78No building comes to harm.");
    }

    @Override
    public UseAnim m_6164_(ItemStack stack) {
        return UseAnim.TOOT_HORN;
    }

    @Override
    public int m_8105_(ItemStack stack) {
        return BusterRules.PRESS;
    }

    @Override
    public InteractionResultHolder<ItemStack> m_7203_(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.m_21120_(hand);
        if (player instanceof ServerPlayer p && !BusterServer.may(p)) {
            return InteractionResultHolder.m_19100_(stack);
        }
        player.m_6672_(hand);
        return InteractionResultHolder.m_19096_(stack);
    }

    @Override
    public ItemStack m_5922_(ItemStack stack, Level level, LivingEntity holder) {
        if (holder instanceof ServerPlayer p && BusterServer.call(p) && !p.m_150110_().f_35937_) {
            stack.m_41774_(1);
        }
        return stack;
    }
}
