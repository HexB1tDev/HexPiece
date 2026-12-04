package com.hexhaki.piece.fleet;

import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;

/**
 * 5.0.4 (the owner: "make at least like a hammer to change the upgrades like with a custom menu"): the shipwright's hammer. Used on or
 * near one's ship it opens her shipwright's menu (client/fleet/ShipyardScreen): her fittings, her hull and rig, her look. Everything it
 * asks is checked by the server (server/ShipyardServer).
 */
public final class ShipwrightHammerItem extends Item {
    public ShipwrightHammerItem() {
        super(new Item.Properties().m_41487_(1).m_41497_(Rarity.RARE));
    }

    @Override
    public InteractionResultHolder<ItemStack> m_7203_(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.m_21120_(hand);
        if (level.f_46443_) {
            DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> com.hexhaki.piece.client.fleet.ShipyardScreen.open());
        }
        return InteractionResultHolder.m_19090_(stack);
    }

    @Override
    public void m_7373_(ItemStack stack, Level level, List<Component> lines, TooltipFlag flag) {
        lines.add(Component.m_237113_("Use on or near your ship to open her shipwright's menu."));
        lines.add(Component.m_237113_("Fit cannons, berths and chests, change her rig, trade up her hull, choose her fittings."));
    }
}
