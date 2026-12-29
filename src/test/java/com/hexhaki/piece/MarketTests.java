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
package com.hexhaki.piece;

import com.hexhaki.piece.cooking.Galley;
import com.hexhaki.piece.cooking.Seafood;
import com.hexhaki.piece.hexes.HexRules;
import com.hexhaki.piece.market.FruitTrade;
import com.hexhaki.piece.market.Goods;
import com.hexhaki.piece.market.Market;
import com.hexhaki.piece.network.S2CMarket;
import com.hexhaki.piece.npc.CivilianRules;
import com.hexhaki.piece.npc.Robbery;
import com.hexhaki.piece.npc.SeaTalk;
import com.hexhaki.piece.treasure.FruitLedger;
import com.hexhaki.piece.ui.MarketView;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;

/** The islands' markets: no order of buying and selling, holding or making turns a profit out of one town; what the sea between does. */
public final class MarketTests {
    private static final Path SRC = Path.of("src/main/java/com/hexhaki/piece");

    public static void main(String[] args) throws Exception {
        goods();
        circles();
        waiting();
        making();
        sailing();
        till();
        written();
        fruit();
        talk();
        page();
        wiring();
        Check.done("MarketTests");
    }

    static void goods() {
        Set<String> ids = new HashSet<>();
        for (Goods.Good g : Goods.all()) {
            Check.that(ids.add(g.id()), "one of each: " + g.id());
            Check.that(g.base() >= 4 && g.stock() >= 1 && g.lot() >= 1 && g.lot() <= 64, "a good in range: " + g);
            Check.that(Goods.of(g.id()) == g, "found again: " + g.id());
            // for one lot, at the best and the worst it can stand at, the town always asks more than it pays
            for (double over = -g.stock(); over <= g.stock() * 1.5; over += 0.37) {
                for (double f : new double[] {0.69, 1.0, 1.46}) {
                    Check.that(Market.asks(g, f, over, 1) > Market.pays(g, f, over, 1), "asks more than it pays: " + g.id() + " at " + over);
                    Check.that(Market.pays(g, f, over, 1) >= 0 && Market.asks(g, f, over, 1) >= 1, "no lot for nothing");
                }
            }
        }
        for (SeaTalk.Trade t : SeaTalk.Trade.values()) {
            for (Goods.Kind k : Goods.kinds(t)) {
                Check.that(Goods.all().stream().anyMatch(g -> g.kind() == k), "goods of each kind: " + k);
            }
            List<Goods.Good> a = Goods.dealt(t, 99L, 7L, 3L);
            Check.that(a.equals(Goods.dealt(t, 99L, 7L, 3L)), "the same goods for everyone: " + t);
            Check.that(a.size() <= 90 && new HashSet<>(a).size() == a.size(), "no good twice: " + t);
        }
        Check.that(Goods.dealt(SeaTalk.Trade.INNKEEPER, 1L, 1L, 1L).size() == Goods.DISHES, "an inn wants its dishes");
        Check.that(!Goods.dealt(SeaTalk.Trade.INNKEEPER, 1L, 1L, 1L).equals(Goods.dealt(SeaTalk.Trade.INNKEEPER, 1L, 1L, 2L)), "others tomorrow");
        Check.that(Goods.kinds(SeaTalk.Trade.MAYOR).isEmpty() && Goods.kinds(SeaTalk.Trade.NOBLE).isEmpty(), "neither keeps a stall");
    }

    /** Thousands of random days of buying and selling in one town, never ahead; the goods back where they were, the player is poorer. */
    static void circles() {
        Random r = new Random(5);
        List<Goods.Good> all = Goods.all();
        for (int round = 0; round < 4000; round++) {
            Goods.Good g = all.get(r.nextInt(all.size()));
            if (!g.sold()) {
                continue;
            }
            double f = Market.factor(r.nextLong(), r.nextInt(50), g.id(), r.nextInt(30));
            Market m = Market.usual(300, 0);
            int held = 0;
            long money = 0;
            for (int k = 0; k < 24; k++) {
                int lots = 1 + r.nextInt(Market.MOST);
                double over = m.over(g.id());
                if (r.nextBoolean()) {
                    if (Market.has(g, over) >= lots) {
                        int p = Market.asks(g, f, over, lots);
                        m.sold(g, lots, p, 300);
                        money -= p;
                        held += lots;
                    }
                } else if (held > 0) {
                    lots = m.affords(g, f, Math.min(held, lots));
                    int p = Market.pays(g, f, over, lots);
                    if (lots > 0) {
                        m.bought(g, lots, p);
                        money += p;
                        held -= lots;
                    }
                }
            }
            while (held > 0) {
                int p = Market.pays(g, f, m.over(g.id()), 1);
                m.bought(g, 1, p);
                money += p;
                held--;
            }
            Check.that(money <= 0, "no profit going round in one town: " + g.id() + " " + money);
        }
    }

    /** Buying a town out, waiting for any day, and selling it back never pays, whatever the days' prices do. */
    static void waiting() {
        for (Goods.Good g : Goods.all()) {
            if (!g.sold()) {
                continue;
            }
            for (int island = 0; island < 12; island++) {
                double low = 9;
                double high = 0;
                for (int day = 0; day < 60; day++) {
                    double f = Market.factor(31L, island, g.id(), day);
                    low = Math.min(low, f);
                    high = Math.max(high, f);
                }
                // the lots one by one: bought on the cheapest day from a town with its usual stock, sold on the dearest to one as usual
                int in = Market.asks(g, low, 0, 1);
                int out = Market.pays(g, high, 0, 1);
                Check.that(out < in, "holding a lot over never pays: " + g.id() + " " + in + " to " + out);
            }
        }
    }

    /** Nothing made of what a town sells brings more there than what went into it: every way of making one good of others. */
    static void making() {
        Map<String, Map<String, Double>> made = new HashMap<>();
        made.put("minecraft:golden_apple", Map.of("minecraft:gold_ingot", 8.0, "minecraft:apple", 1.0));
        made.put("minecraft:golden_carrot", Map.of("minecraft:gold_ingot", 8.0 / 9.0, "minecraft:carrot", 1.0));
        made.put("minecraft:white_wool", Map.of("minecraft:string", 4.0));
        made.put("minecraft:melon_slice", Map.of());
        double each = 1.0 / com.hexhaki.piece.gun.BulletItem.MADE;
        made.put(com.hexhaki.piece.gun.BulletItem.ITEM, Map.of("minecraft:iron_ingot", each, "minecraft:gunpowder", each));
        double least = Market.MADE * 0.92;
        double most = Market.WANTED * 1.08;
        for (Map.Entry<String, Map<String, Double>> one : made.entrySet()) {
            Goods.Good g = Goods.of(one.getKey());
            if (one.getValue().isEmpty()) {
                continue;
            }
            double cost = 0;
            for (Map.Entry<String, Double> part : one.getValue().entrySet()) {
                Goods.Good p = Goods.of(part.getKey());
                cost += Market.asks(p, least, 0, 1) * part.getValue() / p.lot();
            }
            double brings = Market.pays(g, most, 0, 1) / (double) g.lot();
            Check.that(brings < cost, "making " + g.id() + " to sell never pays: " + cost + " to " + brings);
        }
        // a dish or a catch bought from a cook or the merchant fleet at their fixed price never brings it back
        for (Seafood.Food f : Seafood.all()) {
            Goods.Good g = Goods.of("hexhaki:" + f.id());
            if (g != null) {
                double worst = g.sold() ? -g.stock() : 0;
                Check.that(Market.pays(g, most, worst, 1) < f.cost() * HexRules.GEM, "a cook's own price is never beaten: " + f.id());
            }
        }
        for (Galley.Ware w : Galley.WARES) {
            Goods.Good g = Goods.of(w.item());
            if (g != null) {
                Check.that(Market.pays(g, most, 0, 1) / (double) g.lot() < w.cost() / (double) w.lot(), "the fleet's wares neither: " + w.item());
            }
        }
    }

    /** What trade is for: goods from where they are made to where they are wanted. */
    static void sailing() {
        int made = 0;
        int wanted = 0;
        int all = 0;
        for (int island = 0; island < 400; island++) {
            for (Goods.Good g : Goods.all()) {
                double w = Market.ware(4711L, island, g.id());
                made += w == Market.MADE ? 1 : 0;
                wanted += w == Market.WANTED ? 1 : 0;
                all++;
            }
        }
        Check.that(Math.abs(made / (double) all - 0.27) < 0.02 && Math.abs(wanted / (double) all - 0.24) < 0.02, "goods made and wanted by share");
        int pays = 0;
        int of = 0;
        for (Goods.Good g : Goods.all()) {
            if (g.sold() && g.base() >= 18) {
                int in = Market.asks(g, Market.MADE, 0, 1);
                int out = Market.pays(g, Market.WANTED, 0, 1);
                of++;
                pays += out > in ? 1 : 0;
                Check.that(out < in * 1.6, "and no fortune in one hold: " + g.id());
            }
        }
        Check.that(pays >= of * 0.9, "a cargo from where it is made to where it is wanted pays: " + pays + " of " + of);
    }

    /** A town's coin: a farm run day and night earns what the town can spare and no more. */
    static void till() {
        double radius = 300;
        Market m = Market.usual(radius, 0);
        List<Goods.Good> farm = Goods.dealt(SeaTalk.Trade.MERCHANT, 1L, 1L, 1L);
        long earned = 0;
        int days = 10;
        for (long t = 0; t < 24_000L * days; t += 1200) {
            m.settle(t, radius);
            for (Goods.Good g : farm) {
                int n = m.affords(g, 1.0, Market.MOST);
                int p = Market.pays(g, 1.0, m.over(g.id()), n);
                m.bought(g, n, p);
                earned += p;
            }
            Check.that(m.coin() >= 0, "never paid with coin it has not");
        }
        double day = (earned - Market.till(radius)) / (double) days;
        Check.that(day <= Market.till(radius) * 2.3, "every good sold all day long brings what a town can spare: " + day);
        Check.that(day >= Market.till(radius), "and that much: " + day);
        // left alone, everything is as usual again
        m.settle(24_000L * (days + 8), radius);
        Check.that(Math.abs(m.coin() - Market.till(radius)) < 3, "the till fills");
        Check.that(farm.stream().allMatch(g -> Math.abs(m.over(g.id())) < 0.05), "the shelves are as usual");
        // and what players pay in does not pile up for ever
        for (int k = 0; k < 500; k++) {
            m.sold(farm.get(0), 0, 5000, radius);
        }
        Check.that(m.coin() <= Market.till(radius) * 4 + 1, "a till holds only so much");
        Goods.Good g = Goods.of("minecraft:wheat");
        Check.that(Market.has(g, -g.stock()) == 0 && Market.takes(g, g.stock() * 1.5) == 0, "sold out, and full");
        Check.that(Market.asks(g, 1, -4, 1) > Market.asks(g, 1, 0, 1) && Market.pays(g, 1, 4, 1) < Market.pays(g, 1, 0, 1), "scarce is dear, plenty cheap");
    }

    static void written() {
        Market m = Market.usual(220, 500);
        m.sold(Goods.of("minecraft:wheat"), 3, 70, 220);
        m.bought(Goods.of("minecraft:diamond"), 2, 160);
        Market back = Market.read(m.text());
        Check.that(back != null && back.text().equals(m.text()), "a market is read back as it was: " + m.text());
        Check.that(back.over("minecraft:wheat") == -3 && back.over("minecraft:diamond") == 2, "with its shelves");
        for (String bad : new String[] {"", ";", "1", "x;y", "1;2;wheat", "1;NaN;=;"}) {
            Market read = Market.read(bad);
            Check.that(read == null || read.coin() >= 0, "nonsense is refused or harmless: " + bad);
        }
    }

    /** What nobles pay: a fortune by rank, and less than the fleet's map to the same fruit with its chest. */
    static void fruit() {
        int last = 0;
        for (int rank = 0; rank < FruitTrade.ranks(); rank++) {
            Check.that(FruitTrade.most(rank) > last, "a rarer fruit brings more");
            last = FruitTrade.most(rank);
        }
        int priced = 0;
        for (String key : FruitLedger.keys()) {
            int rank = FruitLedger.rank(key);
            for (int seed = -5; seed < 200; seed += 7) {
                int p = FruitTrade.price(key, seed, false);
                Check.that(p > 0 && p <= FruitTrade.most(rank) && p >= FruitTrade.most(rank) * 0.76, "a noble's price for " + key + ": " + p);
                Check.that(p == FruitTrade.price(key, seed, false), "the same all day");
            }
            priced++;
        }
        Check.that(priced > 10, "every fruit has a price: " + priced);
        Check.that(FruitTrade.price("NO_SUCH", 3, false) == 0, "nothing else does");
        int before = 0;
        for (int rank = 0; rank < FruitTrade.ranks(); rank++) {
            int[] range = FruitTrade.range(rank);
            Check.that(range[0] > before && range[1] > range[0] * 1.3, "dealers differ, and none pays as little for a rarer fruit: " + rank);
            before = range[1];
        }
        for (String key : FruitLedger.keys()) {
            int[] range = FruitTrade.range(FruitLedger.rank(key));
            Set<Integer> prices = new HashSet<>();
            double sum = 0;
            int nobler = 0;
            for (int seed = -3000; seed < 3000; seed++) {
                int p = FruitTrade.price(key, seed * 7919, true);
                Check.that(p >= range[0] && p <= range[1], "a dealer's estimate for " + key + ": " + p);
                prices.add(p);
                sum += p / 6000.0;
                nobler += FruitTrade.price(key, seed * 7919 + 1, false) > p ? 1 : 0;
            }
            Check.that(prices.size() > 30, "every dealer his own estimate: " + prices.size() + " for " + key);
            Check.near(sum / ((range[0] + range[1]) / 2.0), 1.0, 0.02, "its worth in the middle of them");
            Check.that(nobler > 4200 && nobler < 6000, "a noble is seldom outbid: " + nobler);
        }
        // one dealer is dear for one fruit and cheap for another, not dear for all
        int mixed = 0;
        for (int seed = 0; seed < 200; seed++) {
            boolean over = false;
            boolean under = false;
            for (String key : FruitLedger.keys()) {
                int[] range = FruitTrade.range(FruitLedger.rank(key));
                int p = FruitTrade.price(key, seed * 104729, true);
                over |= p > (range[0] + range[1]) / 2;
                under |= p < (range[0] + range[1]) / 2;
            }
            mixed += over && under ? 1 : 0;
        }
        Check.that(mixed > 190, "a taste for each fruit: " + mixed);
        Check.that(FruitTrade.price("NO_SUCH", 1, true) == 0, "nothing else");
        // the only one of its kind: worth more than every lesser fruit together
        Check.that(FruitTrade.range(4)[0] > 60_000
            && FruitTrade.range(4)[0] > 1.5 * (FruitTrade.range(0)[1] + FruitTrade.range(1)[1] + FruitTrade.range(2)[1] + FruitTrade.range(3)[1]),
            "a mythical fruit is a fortune");
        Check.that(Galley.MAP_COST > FruitTrade.most(3) + HexRules.BURIED[3][1] + 1.3 * com.hexhaki.piece.jewel.JewelLoot.worth(3),
            "the fleet's map costs more than its fruit and chest bring, the jewels in it at a noble's price too");
    }

    static void talk() {
        for (SeaTalk.Trade t : SeaTalk.Trade.values()) {
            boolean deals = !Goods.kinds(t).isEmpty() || SeaTalk.fruits(t);
            String[] seen = {null};
            for (int look = 0; look < CivilianRules.LOOKS.length; look++) {
                if (CivilianRules.trade(look) == t) {
                    seen[0] = "yes";
                }
            }
            Check.that(seen[0] != null, "someone is dressed as a " + t.title);
            Check.that(!Robbery.loot(t, true, new Random(3)::nextInt).isEmpty(), "and has something on them");
            Check.that(deals == (t != SeaTalk.Trade.MAYOR && t != SeaTalk.Trade.SAILOR && t != SeaTalk.Trade.SHIPWRIGHT && t != SeaTalk.Trade.COOK
                && t != SeaTalk.Trade.TOWNSFOLK),
                "who trades: " + t);
        }
        for (int roll = 0; roll < 9; roll++) {
            Check.that(CivilianRules.trade(CivilianRules.lookOf(SeaTalk.Trade.NOBLE, roll)) == SeaTalk.Trade.NOBLE, "a noble is dressed as one");
        }
        for (int look = 0; look < CivilianRules.ORDINARY; look++) {
            SeaTalk.Trade t = CivilianRules.trade(look);
            Check.that(t != SeaTalk.Trade.NOBLE && t != SeaTalk.Trade.MAYOR, "no noble or mayor passes through");
        }
    }

    static MarketView.State shown(boolean noble) {
        List<S2CMarket.Row> rows = new ArrayList<>();
        if (noble) {
            rows.add(new S2CMarket.Row("hexhaki:gura_gura_no_mi", "Gura Gura no Mi", 26_100, 1, 0));
        } else {
            for (Goods.Good g : Goods.dealt(SeaTalk.Trade.MERCHANT, 5L, 9L, 2L)) {
                rows.add(new S2CMarket.Row(g.id(), "", 0, (float) Market.factor(5L, 9L, g.id(), 2L), 0));
            }
        }
        return new MarketView.State(new S2CMarket(4, "Ada the Merchant", noble, false, 900, 700, "", rows));
    }

    static void page() {
        int[][] sizes = {{320, 200}, {427, 240}, {480, 270}, {640, 360}, {960, 540}};
        for (int[] size : sizes) {
            MarketView.Layout l = MarketView.Layout.of(size[0], size[1]);
            Check.that(l.x0() >= 0 && l.y0() >= 0 && l.x1() <= size[0] && l.y1() <= size[1], "the page is on the screen");
            MarketView.State s = shown(false);
            s.have = id -> 40;
            Set<String> found = new HashSet<>();
            for (int y = 0; y < size[1]; y++) {
                for (int x = 0; x < size[0]; x++) {
                    String at = MarketView.at(l, s, x, y);
                    if (at != null) {
                        found.add(at);
                    }
                }
            }
            Check.that(found.containsAll(Set.of("close", "kind:-1", "kind:0", "kind:1", "kind:2", "kind:3", "row:0", "buy:1", "buy:5", "sell:1", "sell:5")),
                "everything can be pressed at " + size[0] + "x" + size[1] + ": " + found);
            MarketView.scroll(l, s, 500);
            Check.that(MarketView.rows(s).size() - s.scroll >= 1, "the list scrolls to its end");
        }
        MarketView.State s = shown(false);
        MarketView.Layout l = MarketView.Layout.of(640, 360);
        Check.that(MarketView.click(l, s, "kind:2") && MarketView.rows(s).stream().allMatch(r -> Goods.of(r.id()).kind() == Goods.Kind.YARD)
            && Goods.of(s.picked).kind() == Goods.Kind.YARD, "a tab shows its kind, and picks one of it");
        Check.that(MarketView.lots(s, false, 5) == 0 && !MarketView.blocked(s, false, 1).isEmpty(), "nothing in the pack, nothing to sell");
        s.have = id -> 1000;
        Check.that(MarketView.lots(s, false, 5) == 5 && MarketView.blocked(s, false, 5).isEmpty(), "five lots at once");
        Goods.Good g = Goods.of(s.picked);
        Check.that(MarketView.price(s, false, 2) == Market.pays(g, MarketView.row(s).factor(), 0, 2), "the price on the button is the market's");
        MarketView.State n = shown(true);
        Check.that(MarketView.price(n, false, 1) == 26_100 && MarketView.blocked(n, false, 1).isEmpty() && MarketView.lots(n, true, 1) == 0,
            "a noble buys and never sells");
        MarketView.State d = new MarketView.State(new S2CMarket(4, "Silas the Devil Fruit Dealer", true, true, 900, 0, "Nothing on you?",
            List.of(new S2CMarket.Row("hexhaki:gura_gura_no_mi", "Gura Gura no Mi", FruitTrade.price("GURA", 7, true), 1, 0))));
        Check.that(MarketView.price(d, false, 1) == FruitTrade.price("GURA", 7, true) && MarketView.blocked(d, false, 1).isEmpty() && MarketView.lots(d, true, 1) == 0,
            "the dealer buys, and has never had enough");
    }

    static void wiring() throws Exception {
        String server = Files.readString(SRC.resolve("server/MarketServer.java"));
        for (String need : new String[] {"Galley.REACH * Galley.REACH", "Goods.dealt(npc.trade()", "HexServer.pay(player, price", "Pack.take(",
            "market.coin()", "boughtToday(level, npc)", ".release(key, token)", "real(level, stack, key, npc)", "FruitLedger.SPARE && dealer(npc)", "return !dealer(npc) && data"}) {
            Check.that(server.contains(need), "the server checks: " + need);
        }
        // the fruit is out of the pack before it is paid for, the goods before theirs
        Check.that(server.indexOf("stack.m_41774_(1)") < server.indexOf("HexServer.earn(player, price, \"Sold: \" + name)"), "taken, then paid");
        String net = Files.readString(SRC.resolve("network/PieceNetwork.java"));
        Check.that(net.contains("registerMessage(82, S2CMarket.class") && net.contains("registerMessage(83, C2SMarket.class"), "both messages known");
        String talk = Files.readString(SRC.resolve("server/SeaTalkServer.java"));
        Check.that(talk.contains("SeaTalk.Effect.MARKET") && talk.contains("MarketServer.open(player, trader)"), "a talk opens it");
        Check.that(Files.readString(SRC.resolve("market/Pack.java")).contains("m_41783_() == null"), "only plain goods are taken");
    }
}
