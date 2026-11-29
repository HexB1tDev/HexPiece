package com.hexhaki.piece.family;

import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

/** 4.2.6: the Love Kibble (family/KibbleRules): a plain item; what it does when fed is server/KibbleServer's. */
public final class KibbleItem extends Item {
    public KibbleItem() {
        super(new Item.Properties().m_41487_(KibbleRules.STACK).m_41497_(Rarity.RARE));
    }

    @Override
    public void m_7373_(ItemStack stack, Level level, List<Component> lines, TooltipFlag flag) {
        for (String line : KibbleRules.tooltip()) {
            lines.add(Component.m_237113_(line));
        }
    }
}
