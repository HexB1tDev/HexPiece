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
package com.hexhaki.piece.fleet;

import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

/**
 * 5.1.5 (the owner: "We also need the item to be like furnaces to be placeable and craftable as well"): a piece of the owner's cabin
 * collection as a thing one carries (hexhaki:&lt;piece&gt;, crafted at a crafting table: data/hexhaki/recipes/furniture). Held aboard
 * one's ship, the empty place it fits that one looks at glows green (client/fleet/FurnitureAim) and a right-click sets it there
 * (server/FurnitureServer); taken up again (sneaking, an empty hand), it comes back as this item, with what it held.
 */
public final class FurnitureItem extends Item {
    public final String piece;

    public FurnitureItem(String piece) {
        super(new Item.Properties().m_41487_(16));
        this.piece = piece;
    }

    @Override
    public void m_7373_(ItemStack stack, Level level, List<Component> lines, TooltipFlag flag) {
        Dockyard.Piece p = Dockyard.piece(this.piece);
        if (p != null) {
            lines.add(Component.m_237113_("§7" + Dockyard.does(p)));
        }
        lines.add(Component.m_237113_("§7Hold it aboard your ship: the empty place it fits glows green."));
        lines.add(Component.m_237113_("§7Right-click to set it there; sneak and right-click it with an empty hand to take it up."));
    }
}
