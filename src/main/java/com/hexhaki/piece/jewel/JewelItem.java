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
package com.hexhaki.piece.jewel;

import java.util.List;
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
 * A piece of the sea's jewelry (jewel/Jewel): its name in its rank's colour, and what it is worth. One made to be worn (jewel/Wear) goes on when it is
 * used, for everyone to see (server/JewelServer), and may be given to a partner (server/JewelGifts).
 */
public final class JewelItem extends Item {
    public final Jewel jewel;

    public JewelItem(Jewel jewel) {
        super(new Item.Properties().m_41487_(16));
        this.jewel = jewel;
    }

    @Override
    public Component m_7626_(ItemStack stack) {
        return Component.m_237113_(this.jewel.rank.code).m_7220_(Component.m_237115_(this.m_5671_(stack)));
    }

    @Override
    public InteractionResultHolder<ItemStack> m_7203_(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.m_21120_(hand);
        if (Wear.of(this.jewel) == null) {
            return InteractionResultHolder.m_19098_(stack);
        }
        if (player instanceof ServerPlayer p) {
            com.hexhaki.piece.server.JewelServer.wear(p, stack);
        }
        return InteractionResultHolder.m_19096_(stack);
    }

    @Override
    public void m_7373_(ItemStack stack, Level level, List<Component> lines, TooltipFlag flag) {
        lines.add(Component.m_237113_("\u00a77" + this.jewel.kind.title + ", worth about \u00a76" + com.hexhaki.piece.hexes.HexRules.say(this.jewel.worth)));
        lines.add(Component.m_237113_("\u00a78A town's jeweler buys it, a merchant pays less" + (this.jewel.rank.ordinal() >= JewelLoot.NOBLE ? ", a noble even more." : ".")));
        if (Wear.of(this.jewel) != null) {
            lines.add(Component.m_237113_("\u00a7eUse it to wear it, or give it to the one you love"));
        }
    }
}
