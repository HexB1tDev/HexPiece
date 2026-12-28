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

import com.hexhaki.piece.chat.RankTag;
import com.hexhaki.piece.fleet.CrateLoot;
import com.hexhaki.piece.jewel.Jewel;
import com.hexhaki.piece.jewel.JewelLoot;
import com.hexhaki.piece.market.Goods;
import com.hexhaki.piece.market.Market;
import com.hexhaki.piece.npc.SeaTalk;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

/** The sea's jewelry: every piece with its picture, its name and its worth; where it lies, what it brings, and the tags of the ranks. */
public final class JewelTests {
    private static final Path SRC = Path.of("src/main/java/com/hexhaki/piece");
    private static final Path ASSETS = Path.of("src/main/resources/assets/hexhaki");

    public static void main(String[] args) throws Exception {
        pieces();
        chests();
        sold();
        tags();
        wiring();
        Check.done("JewelTests");
    }

    static void pieces() throws Exception {
        String lang = Files.readString(ASSETS.resolve("lang/en_us.json"));
        Set<String> names = new HashSet<>();
        int best = 0;
        for (int rank = 0; rank < 5; rank++) {
            List<Jewel> all = Jewel.of(rank);
            Check.that(all.size() >= 4, "several of each rank: " + rank);
            int least = all.stream().mapToInt(j -> j.worth).min().getAsInt();
            Check.that(least > best * 1.4, "the least of a rank is worth more than the best under it: " + rank);
            best = all.stream().mapToInt(j -> j.worth).max().getAsInt();
        }
        Check.that(Jewel.values().length == 64, "all sixty-four: " + Jewel.values().length);
        for (Jewel j : Jewel.values()) {
            Check.that(names.add(j.label) && lang.contains("\"item.hexhaki." + j.item + "\": \"" + j.label + "\""), "named once, the same everywhere: " + j);
            java.awt.image.BufferedImage im = javax.imageio.ImageIO.read(ASSETS.resolve("textures/item/" + j.item + ".png").toFile());
            Check.that(im.getWidth() == 64 && im.getHeight() == 64 && im.getRGB(0, 0) >>> 24 == 0, "a picture of its own, on nothing: " + j);
            Check.that(Files.readString(ASSETS.resolve("models/item/" + j.item + ".json")).contains("hexhaki:item/" + j.item + "\""), "its model shows it: " + j);
            Check.that(Jewel.of("hexhaki:" + j.item) == j, "found by its item: " + j);
        }
        Check.that(Jewel.of("hexhaki:jewel_") == null && Jewel.of("minecraft:diamond") == null && Jewel.of((String) null) == null, "nothing else is one");
    }

    static void chests() {
        double before = 0.0;
        for (int rank = 0; rank < 5; rank++) {
            Random r = new Random(rank);
            double sum = 0.0;
            int myth = 0;
            int n = 60_000;
            for (int k = 0; k < n; k++) {
                List<Jewel> in = JewelLoot.of(rank, r::nextInt);
                Check.that(in.size() <= 2 && new HashSet<>(in).size() == in.size(), "two at most, never the same twice");
                for (Jewel j : in) {
                    sum += j.worth;
                    myth += j.rank.ordinal() == 4 ? 1 : 0;
                    Check.that(j.rank.ordinal() <= rank, "nothing finer than the chest looks");
                }
            }
            double each = sum / n;
            Check.near(each / JewelLoot.worth(rank), 1.0, 0.05, "what a chest is reckoned to hold: " + rank);
            Check.that(each > before * 2.0, "a finer chest is worth far more: " + rank + " " + Math.round(each));
            Check.that(rank == 4 ? Math.abs(myth / (double) n - 0.08) < 0.01 : myth == 0, "a mythical piece only in a mythical chest, seldom: " + myth);
            before = each;
        }
        // a hold is worth the fight for it by the ship's size, and none of them a fortune every time
        double last = 0.0;
        for (int tier = 1; tier <= 3; tier++) {
            double hold = 0.0;
            for (int rank = 0; rank < 5; rank++) {
                hold += CrateLoot.SHIP[tier - 1][rank] / 1000.0 * JewelLoot.worth(rank);
            }
            hold *= tier == 1 ? 2 : tier == 2 ? 3 : 4.5;
            Check.that(hold > last * 1.5 && hold < 15_000, "tier " + tier + " carries " + Math.round(hold) + " in jewels");
            last = hold;
        }
    }

    static void sold() {
        for (Jewel j : Jewel.values()) {
            Goods.Good g = Goods.of("hexhaki:" + j.item);
            Check.that(g != null && g.kind() == Goods.Kind.JEWELS && !g.sold() && g.noted() && g.lot() == 1 && g.base() == j.worth, "bought in the towns, never sold: " + j);
            // a town out of coin still pays for it, and gives less for the next one
            Market m = Market.usual(100, 0);
            int coin = m.coin();
            int first = Market.pays(g, 1.0, 0.0, 1);
            Check.that(m.affords(g, 1.0, 1) == 1 && first > j.worth * 0.6 && first < j.worth, "a fair part of its worth: " + j + " " + first);
            m.bought(g, 1, first);
            Check.that(m.coin() == coin && Market.pays(g, 1.0, m.over(g.id()), 1) < first * 0.9, "by a note on the bank, and less for another");
            Check.that(Market.takes(g, 40.0) == 0, "and no end of them to nobody");
            for (int seed = -50; seed < 50; seed++) {
                int p = JewelLoot.noble(j, seed * 7919);
                Check.that(j.rank.ordinal() < JewelLoot.NOBLE ? p == 0 : p >= j.worth && p <= j.worth * 1.3 + 100 && p > Market.pays(g, 1.0, 0.0, 1), "a noble outbids an ordinary town for the finest only: " + j);
            }
        }
        Check.that(Goods.kinds(SeaTalk.Trade.MERCHANT).contains(Goods.Kind.JEWELS) && !Goods.kinds(SeaTalk.Trade.FARMER).contains(Goods.Kind.JEWELS), "merchants buy it");
        Check.that(Goods.dealt(SeaTalk.Trade.MERCHANT, 3L, 4L, 5L).stream().noneMatch(g -> g.kind() == Goods.Kind.JEWELS), "and list none a player has not brought");
    }

    static void tags() throws Exception {
        String font = Files.readString(ASSETS.resolve("font/" + RankTag.FONT + ".json"));
        java.awt.image.BufferedImage im = javax.imageio.ImageIO.read(ASSETS.resolve("textures/font/tags.png").toFile());
        FruitRanks.Rank[] ranks = FruitRanks.Rank.values();
        int titles = 0;
        while (titles < 20 && RankTag.is(RankTag.pirate(0).charAt(0)) && RankTag.is((char) (RankTag.pirate(0).charAt(0) + titles))) {
            titles++;
        }
        Check.that(im.getHeight() == (ranks.length + 1 + titles) * 9 && im.getWidth() < 64, "a plate a rank");
        // every pirate's rank there is has one, in their order, and the picture names it
        Check.that(titles == com.hexhaki.piece.career.CareerRules.KING + 1, "a plate for each rank, to the King's: " + titles);
        String art = Files.readString(Path.of("tools/rank_tags.py"));
        int drawn = art.indexOf("RANKS = [");
        for (int rank = 0; rank < titles; rank++) {
            String name = rank == titles - 1 ? "PIRATE KING" : com.hexhaki.piece.PieceRules.rankName(com.hexhaki.piece.Faction.PIRATE, rank).toUpperCase(java.util.Locale.ROOT);
            int at = art.indexOf("(\"" + name + "\", ");
            Check.that(at > drawn && font.contains(String.format("\\u%04x", (int) RankTag.pirate(rank).charAt(0))), "drawn and in the font: " + name);
            drawn = at;
        }
        for (com.hexhaki.piece.chat.Glyph g : com.hexhaki.piece.chat.Glyph.values()) {
            Check.that(!RankTag.is(g.character), "no symbol is a plate: " + g);
        }
        int at = -1;
        for (FruitRanks.Rank rank : ranks) {
            int next = font.indexOf(String.format("\\u%04x", (int) RankTag.of(rank).charAt(0)));
            Check.that(next > at, "in the ranks' order: " + rank);
            at = next;
        }
        Check.that(RankTag.rank("hexhaki:jewel_trident_crown") == FruitRanks.Rank.MYTHICAL && RankTag.rank("hexhaki:treasure_map_rare") == FruitRanks.Rank.RARE
            && RankTag.rank("hexhaki:relic_sun_eye") == FruitRanks.Rank.LEGENDARY && RankTag.rank("minecraft:diamond") == null && RankTag.rank("hexhaki:cookbook") == null,
            "each by its name");
    }

    static void wiring() throws Exception {
        String loot = Files.readString(SRC.resolve("fleet/CrateLoot.java"));
        Check.that(loot.split("JewelLoot.stacks\\(", -1).length == 3, "in a ship's chests, the old world's and the warlords', and in a beast's");
        Check.that(Files.readString(SRC.resolve("treasure/BuriedChest.java")).contains("JewelLoot.of(this.rank()"), "beside a buried fruit");
        Check.that(Files.readString(SRC.resolve("server/VaultServer.java")).contains("JewelLoot.of("), "in a vault's hoard");
        String market = Files.readString(SRC.resolve("server/MarketServer.java"));
        int noble = market.indexOf("if (gives > 0) {");
        Check.that(noble > market.indexOf("if (boughtToday(level, npc)) {") && market.indexOf("Pack.take(pack, id, 1)") < market.indexOf("HexServer.earn(player, gives"),
            "a noble's one a day, taken before it is paid for");
        String siege = Files.readString(SRC.resolve("server/SiegeServer.java"));
        String realm = Files.readString(SRC.resolve("server/Realm.java"));
        Check.that(siege.indexOf("Realm.chest(player, level, island, price)") < siege.indexOf("WARS.put(island, s)"), "a flag is paid for before its siege begins");
        Check.that(siege.contains("Realm.spent(level, s.island, true, true)") && siege.contains("Realm.spent(level, s.island, false, true)")
            && siege.contains("Realm.spent(level, s.island, false, false)") && realm.contains("!SiegeServer.fought(island)"), "every way a siege ends settles its war chest");
        int chest = realm.indexOf("static boolean chest(");
        Check.that(realm.indexOf("unspent(level);", chest) < realm.indexOf("HexServer.draft(", chest), "one left from a stopped server is paid back before another is laid out");
        Check.that(realm.contains("DeedRules.price(tax(any, island, true)"), "a town laid waste is no cheaper");
    }
}
