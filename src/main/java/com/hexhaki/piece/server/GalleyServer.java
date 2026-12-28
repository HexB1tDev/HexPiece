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

import com.hexhaki.piece.PieceItems;
import com.hexhaki.piece.cooking.Galley;
import com.hexhaki.piece.fleet.Shipwright;
import com.hexhaki.piece.hexes.HexRules;
import com.hexhaki.piece.network.PieceNetwork;
import com.hexhaki.piece.network.S2CGalley;
import com.hexhaki.piece.npc.Civilian;
import com.hexhaki.piece.npc.SeaTalk;
import java.util.List;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.RegistryObject;

/**
 * A cook's menu on the server. A townsperson of the cook's trade (npc/Civilian, server/SeaTalkServer's "What's cooking?") opens it: the
 * cookbook and the day's dishes (cooking/Galley.menu, the cook's own and the day's), each at its price in Hexes. Every word is checked here
 * again, whatever the menu showed: the same cook alive and within {@link Galley#REACH}, the day's menu found again, the dish on it, the
 * Hexes (a creative player pays nothing); what is bought goes into the pack, what does not fit dropped at one's feet.
 */
public final class GalleyServer {
    /** How long the cook stands by the player after each word at the menu (ticks). */
    static final long HOLD = 1200L;

    private GalleyServer() {
    }

    /** The day's menu of cook {@code npc} for {@code player} (opened, or told again after a purchase). */
    public static void open(ServerPlayer player, Civilian npc) {
        if (!(player.m_9236_() instanceof ServerLevel level)) {
            return;
        }
        List<String> menu = menu(level, npc);
        long hexes = player.m_150110_().f_35937_ ? -1L : HexServer.purse(player);
        PieceNetwork.sendTo(player, new S2CGalley(npc.m_19879_(), npc.title(), menu, hexes));
    }

    /** What {@code npc} sells: a cook's menu of the day, or a merchant of the merchant fleet's wares (phase 6). */
    static List<String> menu(ServerLevel level, Civilian npc) {
        return WorldEvents.merchant(npc) ? WorldEvents.wares(level) : Galley.menu(npc.seed(), Galley.day(level.m_46467_()));
    }

    /** {@code player}'s word at the menu of cook {@code npcId}: {@code action} (Galley.BUY, LEAVE; -1 refresh), the dish's place, how many lots. */
    public static void act(ServerPlayer player, int npcId, int action, int index, int times) {
        if (!(player.m_9236_() instanceof ServerLevel level)) {
            return;
        }
        if (action == Galley.LEAVE) {
            if (level.m_6815_(npcId) instanceof Civilian c) {
                c.letGo(player); // the menu closed: the cook back to their kitchen
            }
            return;
        }
        Civilian npc = cook(player, npcId);
        if (npc == null) {
            ShipyardServer.tell(player, "Stand by them to buy");
            return;
        }
        npc.talking(player, level.m_46467_() + HOLD);
        if (action == Galley.BUY) {
            buy(player, level, npc, index, times);
        }
        open(player, npc);
    }

    /** The cook {@code npcId} if {@code player} may buy from them now: a living cook within reach. */
    static Civilian cook(ServerPlayer player, int npcId) {
        if (player.m_9236_().m_6815_(npcId) instanceof Civilian c && c.m_6084_()
            && (c.trade() == SeaTalk.Trade.COOK || WorldEvents.merchant(c)) && c.m_20280_(player) <= Galley.REACH * Galley.REACH) {
            return c;
        }
        return null;
    }

    static void buy(ServerPlayer player, ServerLevel level, Civilian npc, int index, int asked) {
        List<String> menu = menu(level, npc);
        if (index < 0 || index >= menu.size()) {
            ShipyardServer.tell(player, "That is not on today's menu");
            return;
        }
        String id = menu.get(index);
        int[] price = Galley.price(id);
        Item item = item(id);
        if (price == null || item == null) {
            ShipyardServer.tell(player, "That is not on today's menu");
            return;
        }
        int times = Galley.times(id, asked);
        int cost = price[0] * times;
        int count = price[1] * times;
        ItemStack map = null;
        if (Galley.MAP.equals(id)) {
            // the merchant fleet's devil fruit map: drawn as it is sold (a fruit no one has found, its X on an island near), one to each
            // player from each fleet; never drawn for someone who cannot pay, so that no fruit is taken out of the sea for nothing
            if (!WorldEvents.mapFor(player)) {
                ShipyardServer.tell(player, "One map to each of you: ask the next fleet");
                return;
            }
            if (!player.m_150110_().f_35937_ && HexServer.purse(player) < cost) {
                ShipyardServer.tell(player, HexRules.say(cost - HexServer.purse(player)) + " short");
                return;
            }
            map = TreasureServer.draw(level, player.m_20185_(), player.m_20189_(), WorldEvents.MAP_RANK, level.m_213780_());
            if (map == null || map.m_41619_()) {
                ShipyardServer.tell(player, "Sold out: no devil fruit is left unfound");
                return;
            }
        }
        if (!HexServer.pay(player, cost, "Bought: " + (Galley.ware(id) != null ? Galley.ware(id).name() : Galley.COOKBOOK.equals(id) ? "Sea Living"
            : com.hexhaki.piece.cooking.Seafood.title(id)))) {
            TreasureServer.lost(level, map); // (a map drawn and not paid for leads nowhere)
            return; // what is missing told by pay
        }
        if (map != null) {
            WorldEvents.mapSold(player);
        }
        if (WorldEvents.merchant(npc)) {
            WorldEvents.bought(player, player.m_150110_().f_35937_ ? 0 : cost); // phase 6: the merchant fleet's goods bought
        }
        ItemStack bought = map != null ? map : new ItemStack(item, count);
        player.m_150109_().m_36054_(bought);
        if (!bought.m_41619_()) {
            player.m_36176_(bought, false); // what does not fit, at one's feet
        }
        Quests.post(player, com.hexhaki.piece.quest.Deed.TRADE, npc.m_20148_().toString(), 1);
    }

    /** The item of a dish on the menu (null: none). */
    static Item item(String id) {
        Galley.Ware ware = Galley.ware(id);
        if (ware != null) {
            return net.minecraftforge.registries.ForgeRegistries.ITEMS.getValue(new net.minecraft.resources.ResourceLocation(ware.item()));
        }
        RegistryObject<Item> item = Galley.COOKBOOK.equals(id) ? PieceItems.COOKBOOK : PieceItems.SEAFOOD.get(id);
        return item == null ? null : item.get();
    }
}
