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

import com.hexhaki.piece.FruitLore;
import com.hexhaki.piece.FruitRanks;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * 3.2.0: a fruit's rank (FruitRanks) on the line under its name in its tooltip: its stars and its name, in the rank's colour. 5.4.4:
 * whether it is the world's one (the ledger's, treasure/FruitLedger.SEEN) or a hollow copy.
 */
@Mod.EventBusSubscriber(modid = "hexhaki", value = Dist.CLIENT)
public final class FruitTooltip {
    private FruitTooltip() {
    }

    @SubscribeEvent
    public static void rank(ItemTooltipEvent event) {
        Item item = event.getItemStack().m_41720_();
        FruitRanks.Rank rank = null;
        String key = null;
        if (item instanceof com.hexhaki.fruit.FruitItem fruit) {
            rank = FruitRanks.of(fruit.fruit);
            key = fruit.fruit == null ? null : fruit.fruit.name();
        } else if (item == com.hexhaki.registry.ModItems.NIKA_FRUIT.get()) {
            rank = FruitRanks.NIKA;
            key = "NIKA";
        }
        if (rank != null && !event.getToolTip().isEmpty()) {
            java.util.List<Component> tip = event.getToolTip();
            tip.add(1, Component.m_237113_(rank.line()));
            // 5.0.6: its kind and English name, then a few words on what it gives
            FruitLore.Lore lore = FruitLore.of(key);
            if (lore != null) {
                int at = 2;
                tip.add(at++, Component.m_237113_(FruitLore.kindLine(lore)));
                for (String line : FruitLore.lines(lore)) {
                    tip.add(at++, Component.m_237113_("§7§o" + line));
                }
            }
            // 5.4.4: one of each in the world (treasure/FruitLedger, the server's as this client last heard it)
            int verdict = com.hexhaki.piece.treasure.FruitLedger.SEEN.mayEat(key,
                com.hexhaki.piece.server.TreasureServer.token(event.getItemStack()));
            if (verdict == com.hexhaki.piece.treasure.FruitLedger.ONE) {
                tip.add(Component.m_237113_("§6The world's one: there is no other."));
            } else if (verdict == com.hexhaki.piece.treasure.FruitLedger.REFUSE) {
                tip.add(Component.m_237113_("§8Hollow: the world's one is elsewhere."));
            }
        }
    }
}
