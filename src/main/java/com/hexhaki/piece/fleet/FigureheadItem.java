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
 * 5.2.6: one of the owner's carvings as a thing one carries (hexhaki:figurehead_&lt;carving&gt;, fleet/Figureheads; carved at a crafting
 * table, data/hexhaki/recipes/figurehead, or from the shipwright's hammer's Figurehead tab): fitted to her bow from that tab ("Fit"),
 * and given back when another takes its place or it is taken off.
 */
public final class FigureheadItem extends Item {
    public final String carving;

    public FigureheadItem(String carving) {
        super(new Item.Properties().m_41487_(1));
        this.carving = carving;
    }

    @Override
    public void m_7373_(ItemStack stack, Level level, List<Component> lines, TooltipFlag flag) {
        Figureheads.Carving c = Figureheads.get(this.carving);
        if (c == null) {
            return;
        }
        lines.add(Component.m_237113_((c.colossal() ? "§6Colossal" : "§7" + c.groupName()) + " §7figurehead"));
        if (c.from() != null) {
            Figureheads.Carving from = Figureheads.get(c.from());
            lines.add(Component.m_237113_("§7Carved up from the " + (from == null ? c.from() : Figureheads.title(from))));
        } else if (c.upgradeTo() != null) {
            Figureheads.Carving to = Figureheads.get(c.upgradeTo());
            lines.add(Component.m_237113_("§7Upgrades to the colossal " + (to == null ? c.upgradeTo() : Figureheads.title(to))));
        }
        lines.add(Component.m_237113_("§7Fit it to her bow from the shipwright's hammer (its Figurehead tab)."));
    }
}
