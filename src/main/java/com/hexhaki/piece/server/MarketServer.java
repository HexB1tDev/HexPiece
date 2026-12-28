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

import com.hexhaki.piece.cooking.Galley;
import com.hexhaki.piece.hexes.HexRules;
import com.hexhaki.piece.jewel.Jewel;
import com.hexhaki.piece.jewel.JewelItem;
import com.hexhaki.piece.jewel.JewelLoot;
import com.hexhaki.piece.market.FruitTrade;
import com.hexhaki.piece.market.Goods;
import com.hexhaki.piece.market.Market;
import com.hexhaki.piece.market.Pack;
import com.hexhaki.piece.network.C2SMarket;
import com.hexhaki.piece.network.PieceNetwork;
import com.hexhaki.piece.network.S2CMarket;
import com.hexhaki.piece.npc.Civilian;
import com.hexhaki.piece.npc.SeaTalk;
import com.hexhaki.piece.treasure.FruitLedger;
import com.hexhaki.piece.world.Islands;
import com.hexhaki.piece.world.VillageGround;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.saveddata.SavedData;

/**
 * The islands' markets on the server (market/Market, one to an island, kept with the world) and those who buy Devil Fruits,
 * a town's dealer and its noble (market/FruitTrade). A talk with a tradesperson opens it (server/SeaTalkServer); every word from the screen is checked here again:
 * the tradesperson alive and within reach, the good theirs to deal in, the price no worse than the player was shown, the Hexes and the
 * goods both there. Nothing changes hands unless the whole lot can.
 */
public final class MarketServer {
    static final String DATA = "hexhaki_markets";
    /** How long the tradesperson stands by after each word (ticks). */
    static final long HOLD = 1200L;
    /** The day a noble last bought a fruit, on themselves. */
    static final String BOUGHT = "HexPieceFruitDay";

    static final class Saved extends SavedData {
        final Map<Long, Market> markets = new HashMap<>();

        static Saved load(CompoundTag tag) {
            Saved saved = new Saved();
            int n = tag.m_128451_("Count");
            for (int i = 0; i < n; i++) {
                Market m = Market.read(tag.m_128461_("Market" + i));
                if (m != null) {
                    saved.markets.put(tag.m_128454_("Island" + i), m);
                }
            }
            return saved;
        }

        @Override
        public CompoundTag m_7176_(CompoundTag tag) {
            int i = 0;
            for (Map.Entry<Long, Market> one : this.markets.entrySet()) {
                tag.m_128356_("Island" + i, one.getKey());
                tag.m_128359_("Market" + i, one.getValue().text());
                i++;
            }
            tag.m_128405_("Count", i);
            return tag;
        }
    }

    private MarketServer() {
    }

    private static Saved saved(ServerLevel any) {
        return any.m_7654_().m_129783_().m_8895_().m_164861_(Saved::load, Saved::new, DATA);
    }

    /** The radius of the island at (x, z), or a small one's where there is none. */
    static double radius(ServerLevel level, double x, double z) {
        double[] is = VillageGround.island(x, z, level.m_7328_());
        return is == null ? 100.0 : is[2];
    }

    /** The market where {@code npc} stands, brought up to now. */
    private static Market market(ServerLevel level, Civilian npc) {
        Saved saved = saved(level);
        double radius = radius(level, npc.m_20185_(), npc.m_20189_());
        long now = level.m_46467_();
        Market m = saved.markets.computeIfAbsent(island(npc), id -> Market.usual(radius, now));
        m.settle(now, radius);
        return m;
    }

    private static long island(Civilian npc) {
        return Islands.id(npc.m_20185_(), npc.m_20189_(), ((ServerLevel) npc.m_9236_()).m_7328_());
    }

    /** Whether {@code npc} has anything to do with a market. */
    static boolean deals(Civilian npc) {
        return !Goods.kinds(npc.trade()).isEmpty() || SeaTalk.fruits(npc.trade());
    }

    /** {@code npc}'s goods for {@code player} (opened, or told again after a word). */
    public static void open(ServerPlayer player, Civilian npc) {
        if (!(player.m_9236_() instanceof ServerLevel level) || !deals(npc)) {
            return;
        }
        long purse = player.m_150110_().f_35937_ ? -1L : HexServer.purse(player);
        if (SeaTalk.fruits(npc.trade())) {
            PieceNetwork.sendTo(player, new S2CMarket(npc.m_19879_(), npc.title(), true, dealer(npc), purse, 0, word(level, npc), fruits(player, level, npc)));
            return;
        }
        Market m = market(level, npc);
        long seed = level.m_7328_();
        long day = HexServer.day(level);
        long island = island(npc);
        List<S2CMarket.Row> rows = new ArrayList<>();
        for (Goods.Good g : Goods.dealt(npc.trade(), seed, island, day)) {
            rows.add(new S2CMarket.Row(g.id(), "", 0, (float) Market.factor(seed, island, g.id(), day), (float) m.over(g.id())));
        }
        if (Goods.kinds(npc.trade()).contains(Goods.Kind.JEWELS)) {
            for (Goods.Good g : Goods.all()) {
                if (g.kind() == Goods.Kind.JEWELS && Pack.count(player.m_150109_(), g.id()) > 0) {
                    rows.add(new S2CMarket.Row(g.id(), "", 0, (float) factor(npc, seed, island, g, day), (float) m.over(g.id())));
                }
            }
        }
        PieceNetwork.sendTo(player, new S2CMarket(npc.m_19879_(), npc.title(), false, false, purse, m.coin(), npc.trade() == SeaTalk.Trade.JEWELER
            ? "Nothing that glitters on you? Rings, chains, earrings, crowns: bring me one, I pay better than any merchant." : "", rows));
    }

    /** What {@code npc} reckons {@code g} at today, against its worth: the island's day, and their own share of it. */
    private static double factor(Civilian npc, long seed, long island, Goods.Good g, long day) {
        return Market.factor(seed, island, g.id(), day) * Goods.share(npc.trade(), g);
    }

    private static boolean dealer(Civilian npc) {
        return npc.trade() == SeaTalk.Trade.DEALER;
    }

    /** What {@code npc} says when there is nothing to offer for. */
    private static String word(ServerLevel level, Civilian npc) {
        if (dealer(npc)) {
            return "No fruit on you? A pity. I buy every kind there is, at my own price. The dealer on the next island has his.";
        }
        return boughtToday(level, npc) ? "One a day is quite enough excitement. Come back tomorrow."
            : "I pay handsomely for Devil Fruits, and for truly fine jewelry. Bring me one, and we shall talk.";
    }

    /** Whether a noble has had their one fruit or jewel of the day; a dealer never has enough. */
    private static boolean boughtToday(ServerLevel level, Civilian npc) {
        CompoundTag data = npc.getPersistentData();
        return !dealer(npc) && data.m_128441_(BOUGHT) && data.m_128451_(BOUGHT) == HexServer.day(level);
    }

    /** The Devil Fruits {@code player} carries, for a noble the finest jewelry too (jewel/JewelLoot.noble), and what {@code npc} gives for each (0: not today). */
    private static List<S2CMarket.Row> fruits(ServerPlayer player, ServerLevel level, Civilian npc) {
        List<S2CMarket.Row> out = new ArrayList<>();
        Inventory pack = player.m_150109_();
        boolean done = boughtToday(level, npc);
        for (int i = 0; i < pack.m_6643_(); i++) {
            ItemStack stack = pack.m_8020_(i);
            if (!dealer(npc) && stack.m_41720_() instanceof JewelItem piece && JewelLoot.noble(piece.jewel, npc.seed()) > 0) {
                if (out.stream().noneMatch(r -> r.id().equals("hexhaki:" + piece.jewel.item))) {
                    out.add(new S2CMarket.Row("hexhaki:" + piece.jewel.item, piece.jewel.label, done ? 0 : JewelLoot.noble(piece.jewel, npc.seed()), 1.0F, 0.0F));
                }
                continue;
            }
            String key = stack.m_41619_() ? null : TreasureServer.key(stack);
            if (key == null || !real(level, stack, key, npc)) {
                continue;
            }
            String id = net.minecraftforge.registries.ForgeRegistries.ITEMS.getKey(stack.m_41720_()).toString();
            if (out.stream().noneMatch(r -> r.id().equals(id))) {
                out.add(new S2CMarket.Row(id, stack.m_41786_().getString(), done ? 0 : price(key, npc), 1.0F, 0.0F));
            }
        }
        return out;
    }

    private static int price(String key, Civilian npc) {
        return FruitTrade.price(key, npc.seed(), dealer(npc));
    }

    /**
     * Whether {@code stack} is the world's one fruit {@code key} (or a free one's first). The dealer takes one from outside the ledger too (the
     * creative menu's, a command's); a stale copy, whose power has passed on, is worth nothing to anyone.
     */
    private static boolean real(ServerLevel level, ItemStack stack, String key, Civilian npc) {
        UUID token = TreasureServer.token(stack);
        int may = TreasureServer.ledger(level).mayEat(key, token);
        return may == FruitLedger.ONE || may == FruitLedger.CLAIM || may == FruitLedger.SPARE && dealer(npc);
    }

    /** {@code player}'s word at the screen. */
    public static void asked(ServerPlayer player, C2SMarket m) {
        if (!(player.m_9236_() instanceof ServerLevel level)) {
            return;
        }
        if (m.op() == C2SMarket.LEAVE) {
            if (level.m_6815_(m.npc()) instanceof Civilian c) {
                c.letGo(player);
            }
            return;
        }
        if (!(level.m_6815_(m.npc()) instanceof Civilian npc) || !npc.m_6084_() || !player.m_6084_() || player.m_5833_() || !deals(npc)
            || npc.m_20280_(player) > Galley.REACH * Galley.REACH) {
            ShipyardServer.tell(player, "Stand by them to trade");
            return;
        }
        npc.talking(player, level.m_46467_() + HOLD);
        if (SeaTalk.fruits(npc.trade())) {
            if (m.op() == C2SMarket.SELL) {
                fruit(player, level, npc, m.id());
            }
        } else {
            trade(player, level, npc, m);
        }
        open(player, npc);
    }

    private static void trade(ServerPlayer player, ServerLevel level, Civilian npc, C2SMarket m) {
        long seed = level.m_7328_();
        long day = HexServer.day(level);
        long island = island(npc);
        Goods.Good g = Goods.of(m.id());
        if (g == null || !(g.kind() == Goods.Kind.JEWELS ? Goods.kinds(npc.trade()).contains(g.kind()) : Goods.dealt(npc.trade(), seed, island, day).contains(g)) || m.lots() < 1 || m.lots() > Market.MOST) {
            ShipyardServer.tell(player, "Not dealt in here today");
            return;
        }
        Market market = market(level, npc);
        // the figures as the screen had them (floats), so both sides reckon the same price
        double factor = (float) factor(npc, seed, island, g, day);
        double over = (float) market.over(g.id());
        int slack = 1 + m.price() / 25;
        Item item = Pack.item(g.id());
        if (item == null) {
            return;
        }
        if (m.op() == C2SMarket.BUY) {
            int price = Market.asks(g, factor, over, m.lots());
            if (!g.sold() || Market.has(g, over) < m.lots()) {
                ShipyardServer.tell(player, "Sold out");
            } else if (price > m.price() + slack) {
                ShipyardServer.tell(player, "The price has moved");
            } else if (HexServer.pay(player, price, "Bought: " + g.name())) {
                market.sold(g, m.lots(), player.m_150110_().f_35937_ ? 0 : price, radius(level, npc.m_20185_(), npc.m_20189_()));
                saved(level).m_77762_();
                hand(player, item, m.lots() * g.lot());
                Quests.post(player, com.hexhaki.piece.quest.Deed.TRADE, npc.m_20148_().toString(), 1);
            }
            return;
        }
        if (m.op() != C2SMarket.SELL) {
            return;
        }
        int price = Market.pays(g, factor, over, m.lots());
        if (Market.takes(g, over) < m.lots()) {
            ShipyardServer.tell(player, "They have more than enough");
        } else if (!g.noted() && price > market.coin()) {
            ShipyardServer.tell(player, "The town is out of coin for today");
        } else if (price < m.price() - slack) {
            ShipyardServer.tell(player, "The price has moved");
        } else if (Pack.take(player.m_150109_(), g.id(), m.lots() * g.lot())) {
            market.bought(g, m.lots(), price);
            saved(level).m_77762_();
            HexServer.earn(player, price, "Sold: " + g.name());
            Quests.post(player, com.hexhaki.piece.quest.Deed.TRADE, npc.m_20148_().toString(), 1);
        }
    }

    /** {@code count} of {@code item} into the pack, what does not fit at the player's feet. */
    private static void hand(ServerPlayer player, Item item, int count) {
        int most = Math.max(1, new ItemStack(item, 1).m_41741_());
        for (int left = count; left > 0; left -= most) {
            ItemStack stack = new ItemStack(item, Math.min(most, left));
            player.m_150109_().m_36054_(stack);
            if (!stack.m_41619_()) {
                player.m_36176_(stack, false);
            }
        }
    }

    /** The fruit or the jewel {@code id} sold to a noble or a dealer: out of the pack and paid for, a fruit free again in the sea. */
    private static void fruit(ServerPlayer player, ServerLevel level, Civilian npc, String id) {
        if (boughtToday(level, npc)) {
            ShipyardServer.tell(player, "One a day");
            return;
        }
        Inventory pack = player.m_150109_();
        Jewel jewel = dealer(npc) ? null : Jewel.of(id);
        int gives = JewelLoot.noble(jewel, npc.seed());
        if (gives > 0) {
            if (Pack.take(pack, id, 1)) {
                npc.getPersistentData().m_128405_(BOUGHT, HexServer.day(level));
                HexServer.earn(player, gives, "Sold: " + jewel.label);
                Quests.post(player, com.hexhaki.piece.quest.Deed.TRADE, npc.m_20148_().toString(), 1);
                Say.to(player, Say.Look.TREASURE, jewel.label, HexRules.say(gives) + " from " + npc.title());
            } else {
                ShipyardServer.tell(player, "Not in the pack");
            }
            return;
        }
        for (int i = 0; i < pack.m_6643_(); i++) {
            ItemStack stack = pack.m_8020_(i);
            String key = stack.m_41619_() ? null : TreasureServer.key(stack);
            if (key == null || !real(level, stack, key, npc)
                || !net.minecraftforge.registries.ForgeRegistries.ITEMS.getKey(stack.m_41720_()).toString().equals(id)) {
                continue;
            }
            int price = price(key, npc);
            String name = stack.m_41786_().getString();
            UUID token = TreasureServer.token(stack);
            stack.m_41774_(1);
            if (token != null) {
                TreasureServer.ledger(level).release(key, token);
            }
            if (!dealer(npc)) {
                npc.getPersistentData().m_128405_(BOUGHT, HexServer.day(level));
            }
            HexServer.earn(player, price, "Sold: " + name);
            Quests.post(player, com.hexhaki.piece.quest.Deed.TRADE, npc.m_20148_().toString(), 1);
            Bubbles.say(npc, SeaTalk.fruitBought(npc.trade(), npc.seed() + HexServer.day(level)));
            Say.to(player, Say.Look.TREASURE, name, HexRules.say(price) + " from " + npc.title() + ". The fruit is back in the sea");
            return;
        }
        ShipyardServer.tell(player, "Not in the pack");
    }
}
