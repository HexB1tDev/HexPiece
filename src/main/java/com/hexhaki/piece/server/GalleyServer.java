package com.hexhaki.piece.server;

import com.hexhaki.piece.PieceItems;
import com.hexhaki.piece.cooking.Galley;
import com.hexhaki.piece.fleet.Shipwright;
import com.hexhaki.piece.network.PieceNetwork;
import com.hexhaki.piece.network.S2CGalley;
import com.hexhaki.piece.npc.Civilian;
import com.hexhaki.piece.npc.SeaTalk;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.RegistryObject;

/**
 * 5.4.7 (the owner: "They're going to be able to be bought from a cook in a village"): a cook's menu on the server. A townsperson of the
 * cook's trade (npc/Civilian, server/SeaTalkServer's "What's cooking?") opens it: the cookbook and the day's dishes (cooking/Galley.menu,
 * the cook's own and the day's), each at its price in emeralds. Every word is checked here again, whatever the menu showed: the same cook
 * alive and within {@link Galley#REACH}, the day's menu found again, the dish on it, the emeralds (a creative player pays nothing); what is
 * bought goes into the pack, what does not fit dropped at one's feet.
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
        List<String> menu = Galley.menu(npc.seed(), Galley.day(level.m_46467_()));
        int emeralds = player.m_150110_().f_35937_ ? -1 : ShipyardServer.count(player.m_150109_(), Galley.EMERALD);
        PieceNetwork.sendTo(player, new S2CGalley(npc.m_19879_(), npc.title(), menu, emeralds));
    }

    /** {@code player}'s word at the menu of cook {@code npcId}: {@code action} (Galley.BUY, LEAVE; -1 refresh), the dish's place, how many lots. */
    public static void act(ServerPlayer player, int npcId, int action, int index, int times) {
        if (!(player.m_9236_() instanceof ServerLevel level)) {
            return;
        }
        if (action == Galley.LEAVE) {
            if (level.m_6815_(npcId) instanceof Civilian c) {
                c.talking(null, -1); // the menu closed: the cook back to their kitchen
            }
            return;
        }
        Civilian npc = cook(player, npcId);
        if (npc == null) {
            ShipyardServer.tell(player, "Stand by the cook to buy from them");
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
        if (player.m_9236_().m_6815_(npcId) instanceof Civilian c && c.m_6084_() && c.trade() == SeaTalk.Trade.COOK
            && c.m_20280_(player) <= Galley.REACH * Galley.REACH) {
            return c;
        }
        return null;
    }

    static void buy(ServerPlayer player, ServerLevel level, Civilian npc, int index, int asked) {
        List<String> menu = Galley.menu(npc.seed(), Galley.day(level.m_46467_()));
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
        if (!ShipyardServer.pay(player, List.of(new Shipwright.Part(Galley.EMERALD, cost)))) {
            return; // what is missing told by pay
        }
        ItemStack bought = new ItemStack(item, count);
        player.m_150109_().m_36054_(bought);
        if (!bought.m_41619_()) {
            player.m_36176_(bought, false); // what does not fit, at one's feet
        }
        Quests.post(player, com.hexhaki.piece.quest.Deed.TRADE, npc.m_20148_().toString(), 1); // the owner's Progression list: a trade
        player.m_5661_(Component.m_237113_("§6" + npc.title() + ": §f" + Galley.receipt(id, count, player.m_150110_().f_35937_ ? 0 : cost)),
            true);
    }

    /** The item of a dish on the menu (null: none). */
    static Item item(String id) {
        RegistryObject<Item> item = Galley.COOKBOOK.equals(id) ? PieceItems.COOKBOOK : PieceItems.SEAFOOD.get(id);
        return item == null ? null : item.get();
    }
}
