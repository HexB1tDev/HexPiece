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
package com.hexhaki.piece.client;

import com.hexhaki.piece.FruitRanks;
import com.hexhaki.piece.FruitRanks.Rank;
import com.hexhaki.piece.chat.RankTag;
import com.hexhaki.piece.fleet.ShipCrateItem;
import com.hexhaki.piece.sword.KatanaItem;
import com.hexhaki.piece.treasure.TreasureBlades;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** How rare a thing is, on a little tag beside its name (chat/RankTag): Devil Fruits, blades, jewelry, relics, maps and chests. */
@Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT)
public final class RankTooltip {
    private static final ResourceLocation FONT = new ResourceLocation("hexhaki", RankTag.FONT);

    private RankTooltip() {
    }

    /** {@code plate} as a component, in its own colours whatever it stands in. */
    private static Component tag(String plate) {
        return Component.m_237113_(plate).m_6270_(Style.f_131099_.m_131150_(FONT).m_178520_(0xFFFFFF).m_131136_(false).m_131155_(false));
    }

    /** How rare {@code stack} is, or null. */
    static Rank rank(ItemStack stack) {
        Item item = stack.m_41720_();
        if (item instanceof com.hexhaki.fruit.FruitItem fruit) {
            return FruitRanks.of(fruit.fruit);
        }
        if (item == com.hexhaki.registry.ModItems.NIKA_FRUIT.get()) {
            return FruitRanks.NIKA;
        }
        if (item instanceof KatanaItem blade) {
            return Rank.values()[Math.max(0, Math.min(4, TreasureBlades.rank(blade.katana())))];
        }
        if (item instanceof ShipCrateItem) {
            return Rank.values()[ShipCrateItem.rank(stack)];
        }
        ResourceLocation id = net.minecraftforge.registries.ForgeRegistries.ITEMS.getKey(item);
        return id == null ? null : RankTag.rank(id.toString());
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void named(ItemTooltipEvent event) {
        Rank rank = event.getToolTip().isEmpty() ? null : rank(event.getItemStack());
        String plate = rank == null ? null : RankTag.behind(event.getToolTip().get(0).getString(), rank);
        if (plate != null) {
            event.getToolTip().set(0, Component.m_237113_("").m_7220_(event.getToolTip().get(0)).m_7220_(Component.m_237113_("  ")).m_7220_(tag(plate)));
        }
    }
}
