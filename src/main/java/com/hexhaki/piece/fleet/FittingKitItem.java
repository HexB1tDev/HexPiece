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
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

/**
 * 5.1.1 (the fleet pack's notes: a cannon bought as an item, carried to an empty mount, previewed there and fitted with a right-click):
 * a fitting as a thing one carries: a deck cannon, a triple turret, a berth or a cargo chest. Made at the shipwright's
 * hammer (server/ShipyardServer.install); held aboard, the empty slot of its kind one looks at glows green (client/fleet/KitAim) and a
 * right-click fits it (ShipyardServer.place); taken off, it comes back as the kit.
 */
public final class FittingKitItem extends Item {
    public final String kind;

    public FittingKitItem(String kind) {
        super(new Item.Properties().m_41487_(16).m_41497_(Rarity.UNCOMMON));
        this.kind = kind;
    }

    /**
     * 5.1.5: a berth kit or a cargo chest kit (the cabin collection made beds and chests furniture) turns into its piece in the inventory
     * that holds it, as many as there were.
     */
    @Override
    public void m_6883_(ItemStack stack, Level level, net.minecraft.world.entity.Entity holder, int slot, boolean selected) {
        String piece = Shipwright.OLD_KITS.get(this.kind);
        if (piece == null || level.f_46443_ || !(holder instanceof net.minecraft.world.entity.player.Player p)) {
            return;
        }
        net.minecraft.world.item.Item item = com.hexhaki.piece.PieceItems.furniture(piece);
        if (item != null && slot >= 0 && slot < p.m_150109_().m_6643_() && p.m_150109_().m_8020_(slot) == stack) {
            p.m_150109_().m_6836_(slot, new ItemStack(item, stack.m_41613_()));
        }
    }

    @Override
    public void m_7373_(ItemStack stack, Level level, List<Component> lines, TooltipFlag flag) {
        if (GunPlaces.gunKind(this.kind)) { // 1.8.8: client/fleet/GunHand
            lines.add(Component.m_237113_("§7Hold it aboard your ship and right-click any open spot of her deck."));
            lines.add(Component.m_237113_("§7Shift and the wheel turn it. Sneak and right-click a gun with empty hands to take it up."));
        } else {
            lines.add(Component.m_237113_("§7Hold it aboard your ship: the empty " + Shipwright.kindName(this.kind).toLowerCase(java.util.Locale.ROOT)
                + " slot you look at glows green."));
            lines.add(Component.m_237113_("§7Right-click it to fit it there."));
        }
        lines.add(Component.m_237113_("§8Made with the Shipwright's Hammer; taken off, it comes back as this kit."));
    }
}
