package com.hexhaki.piece.fleet;

import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

/**
 * 5.1.1 (the owner's pack prompt: "They purchase a cannon as an inventory item, walk it to an empty mount, preview it and right-click to
 * install it"): a fitting as a thing one carries: a deck cannon, a triple turret, a berth or a cargo chest. Made at the shipwright's
 * hammer (server/ShipyardServer.install); held aboard, the empty slot of its kind one looks at glows green (client/fleet/KitAim) and a
 * right-click fits it (ShipyardServer.place); taken off, it comes back as the kit.
 */
public final class FittingKitItem extends Item {
    public final String kind;

    public FittingKitItem(String kind) {
        super(new Item.Properties().m_41487_(16).m_41497_(Rarity.UNCOMMON));
        this.kind = kind;
    }

    @Override
    public void m_7373_(ItemStack stack, Level level, List<Component> lines, TooltipFlag flag) {
        lines.add(Component.m_237113_("§7Hold it aboard your ship: the empty " + Shipwright.kindName(this.kind).toLowerCase(java.util.Locale.ROOT)
            + " slot you look at glows green."));
        lines.add(Component.m_237113_("§7Right-click it to fit it there."));
        lines.add(Component.m_237113_("§8Made with the Shipwright's Hammer; taken off, it comes back as this kit."));
    }
}
