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

import com.hexhaki.piece.npc.CivilianRules;
import com.hexhaki.piece.npc.SeaRules;
import com.hexhaki.piece.npc.SeaTalk;
import com.hexhaki.piece.town.Town;
import com.hexhaki.piece.world.IslandSide;
import com.hexhaki.piece.world.Islands;
import com.hexhaki.piece.world.VillageGround;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import java.util.UUID;

/** The towns' people: a town is founded, filled and refilled, never past what it is owed; who patrols where; who passes through. */
public final class TownTests {
    private static final Path SRC = Path.of("src/main/java/com/hexhaki/piece");

    public static void main(String[] args) throws Exception {
        founding();
        years();
        strolls();
        written();
        patrols();
        islands();
        wiring();
        Check.done("TownTests");
    }

    private static Map<SeaTalk.Trade, Integer> count(Town t) {
        Map<SeaTalk.Trade, Integer> out = new HashMap<>();
        for (Town.Home h : t.homes()) {
            if (h.lost() < 0) {
                out.merge(h.trade(), 1, Integer::sum);
            }
        }
        return out;
    }

    static void founding() {
        Town t = new Town();
        for (int i = 0; i < Town.LEAST - 1; i++) {
            t.settle(new UUID(1, i), i, i, 64, 0, 100);
            Check.that(!t.founded() && t.owed(1_000_000) == null, "a few people are no town");
        }
        t.settle(new UUID(1, 50), 6, 9, 64, 0, 100);
        Check.that(t.founded(), "enough are");
        Check.that(t.owed(101).trade() == SeaTalk.Trade.MAYOR, "a mayor comes first");
        t.settle(new UUID(2, 1), CivilianRules.lookOf(SeaTalk.Trade.MAYOR), 0, 64, 0, 101);
        Check.that(t.owed(102).trade() == SeaTalk.Trade.NOBLE, "then a noble");
        t.settle(new UUID(2, 2), CivilianRules.lookOf(SeaTalk.Trade.NOBLE), 0, 64, 0, 102);
        Check.that(t.owed(103) == null, "the rest wait until the town's own have all been met");
        Check.that(t.owed(102 + 1200) != null, "and no longer");
        Town.Home again = t.settle(new UUID(2, 2), 17, 40, 70, 40, 5000);
        Check.that(again.x() == 0 && t.homes().size() == Town.LEAST + 2, "one who lives here keeps the home they had");
    }

    /** Years of deaths and departures: the posts are always filled again, and a town never grows past what it had and is owed. */
    static void years() {
        Random r = new Random(8);
        Town t = new Town();
        int built = 30;
        for (int i = 0; i < built; i++) {
            t.settle(new UUID(3, i), r.nextInt(CivilianRules.ORDINARY), i, 64, 0, 0);
        }
        int most = 0;
        int id = 0;
        for (long now = 0; now < 24_000L * 60; now += 200) {
            Town.Owed owed = t.owed(now);
            if (owed != null) {
                int look = CivilianRules.lookOf(owed.trade(), r.nextInt(16));
                UUID who = new UUID(4, id++);
                if (owed.open() != null) {
                    Check.that(owed.trade() == owed.open().trade() && now - owed.open().lost() >= Town.OPEN, "one of the trade, after a day");
                    t.take(owed.open(), who, look);
                } else {
                    t.settle(who, look, 1, 64, 1, now);
                }
            }
            if (r.nextInt(60) == 0) {
                var homes = t.homes();
                t.lose(homes.get(r.nextInt(homes.size())).who(), now);
            }
            most = Math.max(most, t.homes().size());
        }
        Check.that(most <= built + 13, "never more than its own and its posts: " + most);
        for (long now = 24_000L * 60; now < 24_000L * 70; now += 200) {
            Town.Owed owed = t.owed(now);
            if (owed != null) {
                UUID who = new UUID(5, id++);
                int look = CivilianRules.lookOf(owed.trade(), id);
                if (owed.open() != null) {
                    t.take(owed.open(), who, look);
                } else {
                    t.settle(who, look, 1, 64, 1, now);
                }
            }
        }
        Map<SeaTalk.Trade, Integer> now = count(t);
        Check.that(t.people() == t.homes().size() && t.people() == most, "left in peace, everyone is back: " + t.people() + " of " + most);
        Check.that(now.get(SeaTalk.Trade.MAYOR) == 1 && now.get(SeaTalk.Trade.NOBLE) == 1, "one mayor, one noble, ever: " + now);
        Check.that(now.get(SeaTalk.Trade.DEALER) == 1, "one Devil Fruit Dealer to a town: " + now);
        Check.that(now.get(SeaTalk.Trade.JEWELER) == 1, "and one jeweler: " + now);
        for (SeaTalk.Trade trade : SeaTalk.Trade.values()) {
            Check.that(trade == SeaTalk.Trade.SAILOR || trade == SeaTalk.Trade.TRAVELER || now.getOrDefault(trade, 0) >= 1, "someone of every trade: " + trade);
        }
        Check.that(!t.lose(new UUID(9, 9), 3), "a stranger's death is no loss to it");
    }

    static void strolls() {
        Random r = new Random(4);
        for (boolean night : new boolean[] {false, true}) {
            double range = Town.about(SeaTalk.Trade.FARMER, night);
            double x = 0;
            double z = 0;
            for (int k = 0; k < 20_000; k++) {
                double[] to = Town.stroll(x, z, range, r.nextDouble(), r.nextDouble());
                x = to[0];
                z = to[1];
                Check.that(Math.hypot(x, z) <= range + 1.0E-9, "never farther from home than they go about");
            }
        }
        double x = 60;
        double z = -45;
        int legs = 0;
        while (Math.hypot(x, z) > 24 && legs++ < 20) {
            double[] to = Town.stroll(x, z, 24, r.nextDouble(), r.nextDouble());
            Check.that(Math.hypot(to[0], to[1]) < Math.hypot(x, z) && Math.hypot(to[0] - x, to[1] - z) <= 75, "one far off turns for home");
            x = to[0];
            z = to[1];
        }
        Check.that(legs < 20, "and gets there");
        Check.that(Town.about(SeaTalk.Trade.MAYOR, false) < Town.about(SeaTalk.Trade.FARMER, false), "a mayor stays by the square");
    }

    static void written() {
        Town t = new Town();
        for (int i = 0; i < 9; i++) {
            t.settle(new UUID(7, i), i, -i * 100, 60 + i, i * 31, 400 + i);
        }
        t.lose(new UUID(7, 3), 999);
        Town back = Town.read(t.text());
        Check.that(back != null && back.text().equals(t.text()) && back.homes().equals(t.homes()) && back.founded(), "read back as it was");
        for (String bad : new String[] {"", "1", "x,y", "1,2;who"}) {
            Check.that(Town.read(bad) == null, "nonsense is refused: " + bad);
        }
    }

    static void patrols() {
        int[] marines = new int[3];
        for (int k = 0; k < 1000; k++) {
            for (int side : new int[] {IslandSide.FREE, IslandSide.MARINE, IslandSide.PIRATE}) {
                marines[side] += SeaRules.patrolSide(side, Faction.PIRATE, k / 1000.0) == Faction.MARINE ? 1 : 0;
            }
        }
        Check.that(marines[IslandSide.MARINE] > 800 && marines[IslandSide.PIRATE] < 200, "an island's holders patrol it");
        Check.that(marines[IslandSide.FREE] > 700, "free land: a pirate meets the Marines first");
        Check.that(SeaRules.patrolSide(IslandSide.FREE, Faction.MARINE, 0.1) == Faction.PIRATE, "and a Marine pirates");
        Check.that(SeaRules.patrolChance(IslandSide.FREE) < SeaRules.patrolChance(IslandSide.MARINE), "fewer on free land");
    }

    /** The number of an island is the same all over it. */
    static void islands() {
        long seed = 20261222L;
        int seen = 0;
        for (int i = -6; i <= 6; i++) {
            for (int j = -6; j <= 6; j++) {
                double[] is = com.hexhaki.piece.world.IslandField.held(i, j, seed);
                if (is == null) {
                    continue;
                }
                long id = Islands.id(is[0], is[1], seed);
                Check.that(id == Islands.of(i, j), "an island is its cell's: " + i + "," + j);
                for (int k = 0; k < 16; k++) {
                    double a = Math.PI * k / 8;
                    double x = is[0] + Math.cos(a) * is[2] * 0.7;
                    double z = is[1] + Math.sin(a) * is[2] * 0.7;
                    double[] on = VillageGround.island(x, z, seed);
                    if (on != null && on[6] == i && on[7] == j) {
                        Check.that(Islands.id(x, z, seed) == id, "one number all over the island");
                        seen++;
                    }
                }
            }
        }
        Check.that(seen > 200, "islands looked at: " + seen);
    }

    /** Fifty people come to a village one after another: nobody looks like anybody else there, each keeps their trade and their sex. */
    static void village() {
        java.util.Set<Integer> worn = new java.util.HashSet<>();
        SeaTalk.Trade[] trades = SeaTalk.Trade.values();
        int men = 0;
        for (int i = 0; i < 50; i++) {
            SeaTalk.Trade trade = i % 3 == 0 ? trades[i / 3 % 9] : SeaTalk.Trade.TOWNSFOLK;
            int first = CivilianRules.lookOf(trade, i * 31 + 7);
            int look = CivilianRules.fresh(first, i * 7919 + 13, worn::contains);
            Check.that(CivilianRules.trade(look) == CivilianRules.trade(first) && CivilianRules.female(look) == CivilianRules.female(first), "their trade: " + look);
            Check.that(look == CivilianRules.fresh(first, i * 7919 + 13, worn::contains), "the same one every time");
            Check.that(worn.add(look), "nobody looks like anybody else in one village: " + look);
            men += CivilianRules.female(look) ? 0 : 1;
        }
        Check.that(men > 15 && men < 36, "as many men as women, about: " + men);
        java.util.Set<Integer> met = new java.util.HashSet<>();
        for (int seed = 0; seed < 4000; seed++) {
            met.add(CivilianRules.fresh(CivilianRules.plainLook(false), seed * 7919 + 13, l -> false));
            met.add(CivilianRules.fresh(CivilianRules.plainLook(true), seed * 7919 + 13, l -> false));
        }
        long plain = java.util.stream.IntStream.range(0, CivilianRules.LOOKS.length).filter(l -> CivilianRules.trade(l) == SeaTalk.Trade.TOWNSFOLK).count();
        Check.that(met.size() == plain, "every one with no trade is met: " + met.size() + " of " + plain);
        Check.that(CivilianRules.fresh(40, 5, l -> true) >= 0, "with every look worn, theirs all the same");
    }

    static void wiring() throws Exception {
        String towns = Files.readString(SRC.resolve("server/Towns.java"));
        Check.that(towns.contains("Arrivals.unseen(level, x, z, UNSEEN)") && towns.contains("Math.abs(y - h.y()) <= 1"),
            "no one appears before anyone's eyes, or on a roof");
        Check.that(towns.contains("ShipFamily.homeOf(c).isEmpty()") && towns.contains("WorldEvents.TAG"), "a partner aboard is no resident");
        String c = Files.readString(SRC.resolve("npc/Civilian.java"));
        Check.that(c.contains("Towns.beat(this, level, now)") && c.contains("Town.stroll("), "townsfolk keep near home");
        // townsfolk belong to villages: only a traveling merchant comes by anywhere else, about one a day, alone
        String spawner = Files.readString(SRC.resolve("server/CivilianSpawner.java"));
        Check.that(spawner.contains("CivilianRules.lookOf(SeaTalk.Trade.TRAVELER") && !spawner.contains("ORDINARY"), "only merchants on the road");
        double day = CivilianRules.CHANCE * 13_000.0 / CivilianRules.EVERY;
        Check.that(day > 0.5 && day < 2.0 && CivilianRules.APART > CivilianRules.FAR, "about one a day: " + day);
        for (int look = 0; look < CivilianRules.LOOKS.length; look++) {
            Check.that((look == 18 || look == 19) == (CivilianRules.trade(look) == SeaTalk.Trade.TRAVELER), "a traveling merchant is dressed as nobody else: " + look);
            for (String end : new String[] {"", "_closed", "_swim"}) {
                Check.that(Files.exists(Path.of("src/main/resources/assets/hexhaki/textures/piece/npc/civilian_" + look + end + ".png")), "painted: " + look + end);
            }
            boolean trade = CivilianRules.trade(look) != SeaTalk.Trade.TOWNSFOLK;
            Check.that(trade == Files.exists(Path.of("src/main/resources/assets/hexhaki/textures/piece/npc/civilian_" + look + "_own.png")),
                "clothes of their own for one with a trade: " + look);
        }
        for (int bits = 0; bits < 64; bits++) {
            boolean stays = (bits & 1) != 0;
            boolean aboard = (bits & 2) != 0;
            boolean event = (bits & 4) != 0;
            boolean village = (bits & 8) != 0;
            boolean traveler = (bits & 16) != 0;
            boolean light = (bits & 32) != 0;
            boolean goes = CivilianRules.stray(stays, aboard, event, village, traveler, light);
            Check.that(!goes || !stays && !aboard && !event && !village, "no one with a place of their own goes");
            Check.that(stays || aboard || event || village || goes == !(traveler && light), "anyone else but a merchant by day does");
        }
        Check.that(towns.contains("if (stray(c, level, now)) {") && towns.contains("Arrivals.unseen(level, c.m_20185_(), c.m_20189_(), CivilianRules.GOES)"),
            "a stray goes unseen");
        Check.that(towns.contains("VillageGround.chosen(c.m_20185_(), c.m_20189_(), seed) == null"), "no town where no village stands");
        String ships = Files.readString(SRC.resolve("server/SeaShipsServer.java"));
        Check.that(c.contains("SeaShipsServer.crewCheck(this, level)") && c.contains("!com.hexhaki.piece.server.SeaShipsServer.sails(this) && super.m_142391_()")
            && ships.contains("s.signOff(fighter)"), "a passenger goes with their ship; one won over by a player is hers no longer");
        Check.that(Files.readString(SRC.resolve("fleet/FleetShip.java")).contains("if (e != null && com.hexhaki.piece.server.SeaShipsServer.sails(e)) {"),
            "a ship gone from the sea takes no one a player won over");
        for (int look = 0; look < CivilianRules.PLAIN; look++) {
            Check.that(CivilianRules.trade(look) != SeaTalk.Trade.TOWNSFOLK
                && Files.exists(Path.of("src/main/resources/assets/hexhaki/textures/piece/npc/civilian_" + look + "_own.png")),
                "clothes of their own for a married one: " + look);
        }
        for (int look = CivilianRules.PLAIN; look < CivilianRules.PLAIN + CivilianRules.PLAINS; look++) {
            Check.that(CivilianRules.trade(look) == SeaTalk.Trade.TOWNSFOLK, "no trade: " + look);
        }
        Check.that(!CivilianRules.female(CivilianRules.plainLook(false)) && CivilianRules.female(CivilianRules.plainLook(true)), "a man's and a woman's");
        Check.that(CivilianRules.MEN == CivilianRules.GIRLS + CivilianRules.GIRL_COUNT && CivilianRules.REMADE == CivilianRules.MEN + CivilianRules.MEN_COUNT
            && CivilianRules.TRADES == CivilianRules.REMADE + CivilianRules.REMADE_COUNT && CivilianRules.JEWELERS == CivilianRules.TRADES + 32
            && CivilianRules.LOOKS.length == CivilianRules.JEWELERS + 4,
            "everybody has their number");
        for (int look = CivilianRules.MEN; look < CivilianRules.TRADES; look++) {
            Check.that(CivilianRules.female(look) == look >= CivilianRules.REMADE && CivilianRules.trade(look) == SeaTalk.Trade.TOWNSFOLK, "no trade: " + look);
        }
        village();
        java.util.Set<Integer> hers = new java.util.TreeSet<>();
        for (int seed = 0; seed < 4000; seed++) {
            int own = CivilianRules.own(CivilianRules.plainLook(true), seed * 7919 + 13);
            Check.that(own == CivilianRules.own(own, seed * 7919 + 13), "the same one every time");
            hers.add(own);
            Check.that(CivilianRules.own(seed % CivilianRules.PLAIN, seed) == seed % CivilianRules.PLAIN, "one with a trade keeps her look");
        }
        Check.that(c.contains("LOOK, taken || before.m_128471_(\"Dressed\") ? Math.floorMod(look, CivilianRules.LOOKS.length) : this.dressed(look, before)"),
            "a player's partner keeps the look they were met in, and so does everybody once they have one of their own");
        Check.that(hers.size() == CivilianRules.PLAINS / 2 + CivilianRules.GIRL_COUNT, "every one of them is met: " + hers.size());
        for (int look : hers) {
            Check.that(CivilianRules.female(look) && CivilianRules.trade(look) == SeaTalk.Trade.TOWNSFOLK, "a woman with no trade: " + look);
        }
        for (int look = CivilianRules.PLAIN + CivilianRules.PLAINS; look < CivilianRules.GIRLS; look++) {
            Check.that(CivilianRules.trade(look) == SeaTalk.Trade.DEALER && !CivilianRules.female(look)
                && Files.exists(Path.of("src/main/resources/assets/hexhaki/textures/piece/npc/civilian_" + look + "_own.png")), "a dealer: " + look);
        }
        String tag = Files.readString(SRC.resolve("client/npc/WedTag.java"));
        Check.that(SeaTalk.Trade.DEALER.title.equals("Devil Fruit Dealer") && tag.contains("SeaTalk.Trade.DEALER.title")
            && c.contains("this.m_20340_(dealer)"), "his title over his name, seen from afar");
        // a village has more people than trades, and never loses one it needs
        for (SeaTalk.Trade t : SeaTalk.Trade.values()) {
            int plain = 0;
            for (int seed = 0; seed < 4000; seed++) {
                plain += CivilianRules.plain(t, seed * 7919 + 13) ? 1 : 0;
            }
            boolean spare = t == SeaTalk.Trade.COOK || t == SeaTalk.Trade.SAILOR || t == SeaTalk.Trade.FARMER || t == SeaTalk.Trade.FISHER
                || t == SeaTalk.Trade.DOCKHAND || t == SeaTalk.Trade.MERCHANT;
            Check.that(spare ? plain > 1000 && plain < 2900 : plain == 0, t + " going plain: " + plain + " of 4000");
        }
        for (int look = 14; look < CivilianRules.LOOKS.length; look++) {
            for (String end : new String[] {"", "_closed"}) {
                Check.that(Files.exists(Path.of("src/main/resources/assets/hexhaki/textures/piece/npc/civilian_" + look + end + ".png")), "painted: " + look);
            }
        }
    }
}
