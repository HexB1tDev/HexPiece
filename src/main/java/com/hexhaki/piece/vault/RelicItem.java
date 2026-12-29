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
package com.hexhaki.piece.vault;

import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

/** One of the six relics that open the vaults (vault/Relic). */
public final class RelicItem extends Item {
    public final Relic relic;

    public RelicItem(Relic relic) {
        super(new Item.Properties().m_41487_(16).m_41497_(Rarity.RARE));
        this.relic = relic;
    }

    @Override
    public void m_7373_(ItemStack stack, Level level, List<Component> lines, TooltipFlag flag) {
        lines.add(Component.m_237113_("\u00a77Left on its stone by the first people."));
        lines.add(Component.m_237113_("\u00a77A sealed door on another island asks for it."));
        lines.add(Component.m_237113_("\u00a78Use it: it draws toward that door."));
        lines.add(Component.m_237113_("\u00a78Touch the door with it in your hand."));
    }

    /** Held up, it draws toward the vault that asks for it. */
    @Override
    public InteractionResultHolder<ItemStack> m_7203_(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.m_21120_(hand);
        if (player instanceof ServerPlayer p) {
            p.m_36335_().m_41524_(this, 30);
            com.hexhaki.piece.server.VaultServer.points(p, this.relic);
        }
        return InteractionResultHolder.m_19092_(stack, level.f_46443_);
    }
}
