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
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

/** A piece of the sea's jewelry (jewel/Jewel): its name in its rank's colour, and what it is worth. */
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
    public void m_7373_(ItemStack stack, Level level, List<Component> lines, TooltipFlag flag) {
        lines.add(Component.m_237113_("\u00a77" + this.jewel.kind.title + ", worth about \u00a76" + com.hexhaki.piece.hexes.HexRules.say(this.jewel.worth)));
        lines.add(Component.m_237113_("\u00a78Merchants buy it, each island at its own price" + (this.jewel.rank.ordinal() >= JewelLoot.NOBLE ? "; nobles pay more." : ".")));
    }
}
