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
 * 5.1.8 (the owner's list: craftable cannonballs, loaded by right-clicking a gun): an iron ball with its powder charge (hexhaki:fleet_cannonball,
 * crafted from an iron ingot and gunpowder: four). Held, a right-click on a ship's gun loads one into it (fleet/Gunnery,
 * client/fleet/FleetClient, FleetServer.load); the gun's next shot spends it.
 */
public final class CannonballItem extends Item {
    public static final String ID = "fleet_cannonball";

    public CannonballItem() {
        super(new Item.Properties().m_41487_(64));
    }

    @Override
    public void m_7373_(ItemStack stack, Level level, List<Component> lines, TooltipFlag flag) {
        lines.add(Component.m_237113_("§7Right-click a ship's gun with it to load it, one ball a click."));
        lines.add(Component.m_237113_("§7A deck cannon takes one, a triple turret three."));
        lines.add(Component.m_237113_("§8A gun fires only what is loaded. In creative, guns fire unloaded."));
    }
}
