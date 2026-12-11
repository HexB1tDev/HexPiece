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
package com.hexhaki.piece.server;

import com.hexhaki.piece.Faction;
import com.hexhaki.piece.fleet.FleetShip;
import com.hexhaki.piece.fleet.SeaShips;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * 5.4.9 (the owner: "As a marine, you shouldn't be able to rob people, but you should be able to gain money by sinking pirate ships. I
 * mean, not money, like ores"): the Marine whose blow sends a pirate ship of the sea's down (fleet/FleetShip.damage: a ball they fired, a
 * fruit's or a blade's blow, an explosion of theirs) is paid by the Navy in iron, gold and diamonds by her size (fleet/SeaShips.navyPay),
 * into their pack (what does not fit at their feet). Only the sea's own pirate ships; never a player's ship, never a Marine one.
 */
public final class NavyPay {
    private NavyPay() {
    }

    /** {@code ship} going down from {@code by}'s blow. */
    public static void sunk(FleetShip ship, Entity by) {
        if (!ship.natural || !"pirate".equals(ship.type.side) || !(by instanceof ServerPlayer player)) {
            return;
        }
        if (ProfileServer.of(player).faction() != Faction.MARINE) {
            return;
        }
        int[] pay = SeaShips.navyPay(ship.type.tier, player.m_217043_()::m_188503_);
        give(player, "minecraft:iron_ingot", pay[0]);
        give(player, "minecraft:gold_ingot", pay[1]);
        give(player, "minecraft:diamond", pay[2]);
        player.m_5661_(Component.m_237113_("§9The Navy's purse for sinking the pirate " + (ship.name.isBlank() ? ship.type.name : ship.name)
            + ": §f" + pay[0] + " iron, " + pay[1] + " gold" + (pay[2] > 0 ? ", " + pay[2] + (pay[2] == 1 ? " diamond" : " diamonds") : "")),
            false);
    }

    static void give(ServerPlayer player, String id, int count) {
        Item item = RobberyServer.item(id);
        if (count <= 0 || item == null) {
            return;
        }
        ItemStack stack = new ItemStack(item, count);
        if (!player.m_150109_().m_36054_(stack)) {
            player.m_36176_(stack, false);
        }
    }
}
