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
import com.hexhaki.piece.event.EventRules;
import com.hexhaki.piece.event.WorldEvent;
import com.hexhaki.piece.progress.ProgressConfig;
import com.hexhaki.piece.quest.Deed;
import com.hexhaki.piece.ui.EventInfo;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Phase 6 (the owner's timed world events): the eleven events, their rules (event/EventRules: the clock, the pick, difficulty, counts,
 * a deed's worth, the rewards by contribution), their settings in the config, the merchant fleet's wares (cooking/Galley), the client's
 * words (ui/EventInfo) and the wiring of server/WorldEvents into the game.
 */
public final class EventTests {
    private EventTests() {
    }

    public static void main(String[] args) throws Exception {
        events();
        clock();
        rewards();
        deeds();
        config();
        wares();
        info();
        wiring();
        cargo();
        ships();
        Check.done("EventTests");
    }

    /**
     * 5.8.9: an event's ships never multiply: each event that sails ships has a ceiling, three times its ships and two more; every
     * launch counts against it; a merchant ship sunk is taken off the fleet (before, one was sent in her place every second she was
     * sunk); the count starts again with each event.
     */
    static void ships() throws Exception {
        for (WorldEvent e : WorldEvent.values()) {
            for (int players = 1; players <= 40; players++) {
                int most = EventRules.mostShips(e, players);
                boolean sails = e == WorldEvent.BLOCKADE || e == WorldEvent.MERCHANT_FLEET || e == WorldEvent.NAVAL_BATTLE
                    || e == WorldEvent.TREASURE_FLEET || e == WorldEvent.RESCUE;
                Check.that(sails ? most >= 5 && most <= 3 * 8 + 2 : most == 0, e + " with " + players + ": its ceiling of ships (" + most + ")");
                if (e == WorldEvent.BLOCKADE || e == WorldEvent.MERCHANT_FLEET) {
                    Check.that(most == 3 * EventRules.count(e, players) + 2, e + ": three times its ships and two");
                }
            }
        }
        Check.that(EventRules.mostShips(WorldEvent.NAVAL_BATTLE, 1) == 3 * 2 * EventRules.count(WorldEvent.NAVAL_BATTLE, 1) + 2,
            "the naval battle: both its fleets");
        String events = Files.readString(Path.of("src/main/java/com/hexhaki/piece/server/WorldEvents.java"));
        String launch = events.substring(events.indexOf("static FleetShip ship(ServerLevel level, State s"));
        launch = launch.substring(0, launch.indexOf("\n    }\n"));
        Check.that(launch.contains("s.launched >= EventRules.mostShips(e, s.players)") && launch.contains("return null;")
            && launch.contains("s.launched++"), "every ship launched counted against its ceiling");
        String sunk = events.substring(events.indexOf("public static void shipSunk(FleetShip ship, Entity by)"));
        sunk = sunk.substring(0, sunk.indexOf("\n    }\n"));
        Check.that(sunk.contains("} else if (role == MERCHANT) {") && sunk.contains("s.leftA = Math.max(0, s.leftA - 1);"),
            "a merchant ship sunk is lost to the fleet");
        Check.that(events.contains("int need = s.leftA - alive(s, MERCHANT);"), "the fleet sends only the merchants still to come");
        Check.that(events.contains("s.done = 0;\n        s.launched = 0;"), "the count starts again with each event");
    }

    /** The treasure ship's cargo: a chest of one's own for every real hand in it, none for a passer-by, and never fewer chests than before. */
    static void cargo() throws Exception {
        java.util.Map<java.util.UUID, Double> points = new java.util.LinkedHashMap<>();
        java.util.UUID[] who = new java.util.UUID[6];
        for (int i = 0; i < who.length; i++) {
            who[i] = new java.util.UUID(7L, i);
        }
        Check.that(EventRules.hands(points).isEmpty(), "sunk by no one: nobody's");
        points.put(who[0], 40.0);
        Check.that(EventRules.hands(points).equals(List.of(who[0])), "alone: all of it");
        points.put(who[1], 200.0);
        points.put(who[2], 60.0);
        points.put(who[3], 55.0);
        points.put(who[4], 9.0);
        points.put(who[5], 12.0);
        Check.that(EventRules.hands(points).equals(List.of(who[1], who[2], who[3], who[0])), "the four who fought, not the two who came by: " + EventRules.hands(points));
        points.replaceAll((id, p) -> 50.0);
        Check.that(EventRules.hands(points).size() == 6, "six who did as much as one another: six");
        String events = Files.readString(Path.of("src/main/java/com/hexhaki/piece/server/WorldEvents.java"));
        String spill = events.substring(events.indexOf("static void spill("));
        spill = spill.substring(0, spill.indexOf("\n    }\n"));
        Check.that(spill.contains("Math.max(EventRules.CARGO, hands.size())") && spill.contains("FloatingCrate.share(") && spill.contains("hands.get(k % hands.size())"),
            "her chests are dealt out, whoever is quickest");
        String sunk = events.substring(events.indexOf("role == TARGET && e == WorldEvent.TREASURE_FLEET"));
        Check.that(sunk.indexOf("give(level, s, p") < sunk.indexOf("spill(level, s, ship)"), "whoever sank her is counted first");
        String galley = Files.readString(Path.of("src/main/java/com/hexhaki/piece/server/GalleyServer.java"));
        Check.that(galley.indexOf("WorldEvents.mapFor(player)") < galley.indexOf("TreasureServer.draw(") && galley.indexOf("HexServer.purse(player) < cost") < galley.indexOf("TreasureServer.draw(")
            && galley.contains("WorldEvents.mapSold(player)"), "one map to a player from each fleet, and no fruit drawn for someone who cannot pay");
    }

    /** The owner's eleven, each with its words, place, goal and defaults. */
    static void events() {
        String[] titles = {"Sea Beast Invasion", "Marine Blockade", "Pirate Raid", "Treasure Fleet", "Devil Fruit Expedition", "Manhunt",
            "Cooking Festival", "Emergency Rescue", "Naval Battle", "Island Festival", "Merchant Fleet"};
        Check.that(WorldEvent.values().length == titles.length, "the owner's eleven events");
        for (int i = 0; i < titles.length; i++) {
            WorldEvent e = WorldEvent.values()[i];
            Check.that(e.title.equals(titles[i]), "named as the owner did: " + titles[i]);
            Check.that(!e.about.isEmpty() && !e.objective(5).isEmpty() && !e.how().isEmpty()
                && !(e.about + e.how()).contains("Marines:"), e + ": its words, a pirate's");
            Check.that(e.minutes >= 5 && e.minutes <= 30 && e.xp > 0 && e.hexes > 0 && e.level >= 1 && e.prizeCount >= 1
                && e.prize.contains(":"), e + ": its defaults");
            Check.that(WorldEvent.of(e.ordinal()) == e, e + ": by its number");
        }
        Check.that(WorldEvent.of(-1) == null && WorldEvent.of(99) == null, "no event of a wrong number");
        Check.that(WorldEvent.SEA_BEASTS.where == WorldEvent.Where.SEA && WorldEvent.RAID.where == WorldEvent.Where.ISLAND
            && WorldEvent.COOKING.where == WorldEvent.Where.ANYWHERE && WorldEvent.MERCHANT_FLEET.where == WorldEvent.Where.COAST, "places");
    }

    /** The gap between events, the pick (never the same twice running), the countdown words, the compass. */
    static void clock() {
        Check.that(EventRules.gap(0.0, 20, 40) == 20 * EventRules.MINUTE && EventRules.gap(1.0, 20, 40) == 40 * EventRules.MINUTE
            && EventRules.gap(0.5, 20, 40) == 30 * EventRules.MINUTE, "20 to 40 minutes apart");
        Check.that(EventRules.gap(0.5, 40, 20) == 30 * EventRules.MINUTE && EventRules.gap(0.0, 0, 0) == EventRules.MINUTE, "bad bounds held sane");
        List<WorldEvent> all = List.of(WorldEvent.values());
        for (double r = 0.0; r < 1.0; r += 0.01) {
            Check.that(EventRules.pick(r, WorldEvent.RAID, all) != WorldEvent.RAID, "never the same event twice running");
        }
        Check.that(EventRules.pick(0.7, WorldEvent.RAID, List.of(WorldEvent.RAID)) == WorldEvent.RAID, "the only one open may come again");
        Check.that(EventRules.pick(0.3, null, List.of()) == null, "none open: none");
        Check.that(EventRules.clock(179).equals("2:59") && EventRules.clock(5).equals("0:05") && EventRules.clock(3840).equals("1h 04m"), "clock");
        Check.that(EventRules.compass(0, 0, 0, -10).equals("north") && EventRules.compass(0, 0, 10, 0).equals("east")
            && EventRules.compass(0, 0, 10, -10).equals("north-east") && EventRules.compass(0, 0, -10, 10).equals("south-west"), "compass");
    }

    /** Rewards by contribution: an average share the event's own, more for more (capped), the bonus, crewmates, none under the bar. */
    static void rewards() {
        long[] average = EventRules.reward(100, 400, 4, 1000, 10, 1.0, false, 0);
        Check.that(average[0] == 1000 && average[1] == 10, "an average share: the event's XP and Hexes");
        long[] top = EventRules.reward(1000, 1100, 10, 1000, 10, 1.0, false, 0);
        Check.that(top[0] == Math.round(1000 * EventRules.MOST_SHARE), "the top share capped at " + EventRules.MOST_SHARE + " times the average");
        long[] small = EventRules.reward(10, 1000, 2, 1000, 10, 1.0, false, 0);
        Check.that(small[0] == Math.round(1000 * EventRules.LEAST_SHARE) && small[1] >= 1, "a small share: the least, never nothing");
        Check.that(EventRules.reward(9, 100, 2, 1000, 10, 1.0, false, 0)[0] == 0, "under the bar: nothing (no reward for showing up)");
        Check.that(EventRules.reward(100, 400, 4, 1000, 10, 1.0, true, 0)[0] == 1500, "the objective met: half again");
        Check.that(EventRules.reward(100, 400, 4, 1000, 10, 1.0, false, 2)[0] == 1200
            && EventRules.reward(100, 400, 4, 1000, 10, 1.0, false, 9)[0] == 1300, "crewmates: a tenth each, three tenths at most");
        Check.that(EventRules.reward(100, 400, 4, 1000, 10, 9.0, false, 0)[0] == Math.round(1000 * EventRules.HARDEST), "difficulty capped");
        // more points never pay less
        long last = 0;
        for (int p = 10; p < 2000; p += 7) {
            long xp = EventRules.reward(p, 1000, 5, 1000, 10, 1.5, false, 0)[0];
            Check.that(xp >= last, "more points, never less: " + p);
            last = xp;
        }
        Check.that(EventRules.difficulty(1, 0) == 1.0 && EventRules.difficulty(5, 200) == 3.0 && EventRules.difficulty(40, 500) == EventRules.HARDEST,
            "difficulty by hands and levels");
        Check.that(EventRules.tier(10) == 1 && EventRules.tier(100) == 2 && EventRules.tier(300) == 3, "ships' tier by level");
        for (WorldEvent e : WorldEvent.values()) {
            for (int p = 0; p <= 40; p++) {
                int n = EventRules.count(e, p);
                int t = EventRules.target(e, p);
                Check.that(n >= 1 && n <= 24 && t >= 1 && t <= 1500, e + ": counts held for " + p + " hands");
                Check.that(EventRules.count(e, p + 1) >= n && EventRules.target(e, p + 1) >= t, e + ": more hands, never fewer foes");
            }
        }
        // the goals' bonus
        for (WorldEvent e : new WorldEvent[] {WorldEvent.BLOCKADE, WorldEvent.RAID}) {
            Check.that(EventRules.bonus(e, "PIRATE", true, "") && !EventRules.bonus(e, "PIRATE", false, ""), e + ": the bonus for its objective met, and only then");
        }
        Check.that(EventRules.bonus(WorldEvent.NAVAL_BATTLE, "PIRATE", true, "PIRATE") && !EventRules.bonus(WorldEvent.NAVAL_BATTLE, "PIRATE", true, "MARINE")
            && !EventRules.bonus(WorldEvent.NAVAL_BATTLE, "PIRATE", false, ""), "the battle: the winning fleet's side");
        Check.that(EventRules.bonus(WorldEvent.SEA_BEASTS, "", true, "") && !EventRules.bonus(WorldEvent.SEA_BEASTS, "PIRATE", false, ""), "everyone's");
        Check.near(EventRules.hurt(50, 200, 100), 25.0, 1e-9, "a quarter of a foe hurt: a quarter of its worth");
        Check.near(EventRules.hurt(999, 200, 100), 100.0, 1e-9, "never more than its whole");
        Check.that(EventRules.hurt(-5, 200, 100) == 0.0 && EventRules.hurt(5, 0, 100) == 0.0, "nothing for nothing");
    }

    /** What a deed is worth to each event. */
    static void deeds() {
        List<String> dishes = List.of("hexhaki:salmon_nigiri", "hexhaki:fish_stew");
        Check.that(EventRules.deed(WorldEvent.COOKING, Deed.COOK, "hexhaki:salmon_nigiri", 2, "", true, dishes) == 30.0, "a festival dish");
        Check.that(EventRules.deed(WorldEvent.COOKING, Deed.COOK, "new:hexhaki:fish_stew", 1, "", true, dishes) == 45.0, "a first ever: double");
        Check.that(EventRules.deed(WorldEvent.COOKING, Deed.COOK, "hexhaki:bread", 5, "", true, dishes) == 0.0, "another dish: nothing");
        Check.that(EventRules.deed(WorldEvent.FESTIVAL, Deed.TRADE, "x", 1, "", true, dishes) == 15.0
            && EventRules.deed(WorldEvent.FESTIVAL, Deed.TRADE, "x", 1, "", false, dishes) == 0.0, "the festival: on its island only");
        Check.that(EventRules.deed(WorldEvent.FESTIVAL, Deed.ROB, "x", 1, "PIRATE", true, dishes) < 0.0, "robbing at the festival costs");
        Check.that(EventRules.deed(WorldEvent.RAID, Deed.ROB, "x", 1, "PIRATE", true, dishes) == 60.0
            && EventRules.deed(WorldEvent.RAID, Deed.ROB, "x", 1, "", true, dishes) == 0.0, "the raid's plunder: a pirate's");
        Check.that(EventRules.deed(WorldEvent.BLOCKADE, Deed.KILL, "npc:pirate:grunt", 1, "PIRATE", true, dishes) == 0.0, "no one holds the line for the Marines");
        Check.that(EventRules.deed(WorldEvent.TREASURE_FLEET, Deed.CRATE, "", 1, "", true, dishes) == 25.0
            && EventRules.deed(WorldEvent.TREASURE_FLEET, Deed.CRATE, "", 1, "", false, dishes) == 0.0, "her crates, reeled in there");
        Check.that(EventRules.deed(WorldEvent.SEA_BEASTS, Deed.KILL, "beast:LORD", 1, "", true, dishes) == 0.0,
            "a beast's points come from its own hurt and fall, not the deed (never twice)");
    }

    /** The events' settings in the config: written, read back, bad values held. */
    static void config() {
        ProgressConfig d = new ProgressConfig();
        Check.that(d.events.size() == WorldEvent.values().length, "every event in the config");
        String json = d.write();
        Check.that(json.contains("\"events\"") && json.contains("\"sea_beasts\"") && json.contains("\"merchant_fleet\""), "written");
        Object parsed = com.hexhaki.piece.fleet.MiniJson.parse(json);
        ProgressConfig back = ProgressConfig.read(parsed);
        for (WorldEvent e : WorldEvent.values()) {
            Check.that(back.event(e).equals(d.event(e)), e + ": read back as written");
        }
        Object edited = com.hexhaki.piece.fleet.MiniJson.parse("{\"version\": 5, \"events\": {\"every_least_minutes\": 5, \"every_most_minutes\": 2, "
            + "\"countdown_seconds\": 30, \"raid\": {\"on\": false, \"minutes\": 999, \"xp\": 50, \"emeralds\": -3, \"min_level\": 7}}}");
        ProgressConfig c = ProgressConfig.read(edited);
        Check.that(c.eventsEveryMin == 5 && c.eventsEveryMax == 5 && c.eventsCountdown == 30, "the clock's settings, held in order");
        ProgressConfig old = ProgressConfig.read(com.hexhaki.piece.fleet.MiniJson.parse(
            "{\"version\": 4, \"events\": {\"every_least_minutes\": 20, \"every_most_minutes\": 40}}"));
        Check.that(old.eventsEveryMin == d.eventsEveryMin && old.eventsEveryMax == d.eventsEveryMax && d.eventsEveryMin >= 60 && old.stale,
            "a file with the clock it was written with takes the calmer one");
        ProgressConfig.EventSetting raid = c.event(WorldEvent.RAID);
        Check.that(!raid.on() && raid.minutes() == 240 && raid.xp() == 50 && raid.hexes() == 0 && raid.level() == 7, "an event's settings, held");
        Check.that(c.event(WorldEvent.COOKING).equals(d.event(WorldEvent.COOKING)), "the rest at their defaults");
    }

    /** The merchant fleet's wares: fittings, stores, furniture, catches, grand dishes, one map; priced; the same for one fleet. */
    static void wares() {
        List<String> a = Galley.wares(7);
        Check.that(a.equals(Galley.wares(7)), "one fleet, one set of wares");
        Check.that(!a.equals(Galley.wares(8)), "another fleet, others");
        Check.that(a.contains(Galley.MAP) && a.contains("ware:hexhaki:deck_cannon_kit") && a.contains("ware:hexhaki:triple_turret_kit"),
            "a devil fruit map and ship fittings");
        int furniture = 0;
        int foods = 0;
        for (String id : a) {
            int[] p = Galley.price(id);
            Check.that(p != null && p[0] > 0 && p[1] > 0, "priced: " + id);
            Galley.Ware w = Galley.ware(id);
            if (w != null) {
                Check.that(!w.name().isEmpty() && !w.about().isEmpty() && w.item().contains(":"), "a ware's words: " + id);
                furniture += id.startsWith("ware:hexhaki:") && com.hexhaki.piece.fleet.Dockyard.piece(id.substring(13)) != null ? 1 : 0;
            } else {
                foods += com.hexhaki.piece.cooking.Seafood.of(id) != null ? 1 : 0;
            }
        }
        Check.that(furniture == 2 && foods == 6, "two pieces of furniture, six of the sea's foods: " + furniture + " " + foods);
        Check.that(Galley.times(Galley.MAP, 8) == 1 && Galley.times("ware:minecraft:gunpowder", 8) == 8, "the map one at a time");
        Check.that(Galley.receipt(Galley.MAP, 1, 64).startsWith("Devil Fruit Map"), "its receipt");
        Check.that(Galley.ware("cookbook") == null && Galley.ware("ware:minecraft:dirt") == null, "nothing else is a ware");
    }

    /** The client's words for the event. */
    static void info() {
        EventInfo on = EventInfo.sample(EventInfo.ON);
        EventInfo.received(on, 1_000L);
        Check.that(on.live() && on.secondsLeft(1_000L) == 670 && on.secondsLeft(11_000L) == 660, "its countdown, from when it came");
        Check.that(on.countdown(1_000L).equals("11:10 left") && EventInfo.sample(EventInfo.COMING).countdown(1_000L).equals("Starts in 2:20"),
            "its words");
        Check.that(on.where(820, -640).equals("You're there") && on.where(820, -1240).equals("400 blocks south"), "where it is");
        Check.that(on.mine().equals("Your points 120 (2nd of 5)") && on.objective().equals("Sea beasts beaten  2 / 4"), "the player's line");
        EventInfo blocked = new EventInfo(0, EventInfo.ON, 10, 0, 0, 0, 0, 1, 0, 0, 0, "Opens at level 20", List.of(), List.of(), "");
        Check.that(blocked.mine().equals("Opens at level 20") && blocked.where(5, 5).equals("Anywhere"), "kept out, and anywhere");
        Check.that(!EventInfo.EMPTY.live(), "none");
    }

    /** Every hook in place. */
    static void wiring() throws Exception {
        String src = "src/main/java/com/hexhaki/piece/";
        String quests = Files.readString(Path.of(src + "server/Quests.java"));
        Check.that(quests.contains("WorldEvents.deed(player, deed, detail, count);"), "every deed handed to the event");
        String ship = Files.readString(Path.of(src + "fleet/FleetShip.java"));
        Check.that(ship.contains("WorldEvents.shipHit(this, by, amount);") && ship.contains("WorldEvents.shipSunk(this, by);")
            && ship.contains("WorldEvents.shipSunk(this, null);") && ship.contains("if (this.adrift) {"), "ships hit, sunk, foundered, held");
        Check.that(Files.readString(Path.of(src + "fleet/FleetServer.java")).contains("WorldEvents.mendable(ship)")
            && Files.readString(Path.of(src + "fleet/FleetServer.java")).contains("WorldEvents.mended(p, ship"), "the rescue mended");
        Check.that(Files.readString(Path.of(src + "treasure/BuriedChest.java")).contains("WorldEvents.dug(finder, this.token);"), "the fruit dug");
        String galley = Files.readString(Path.of(src + "server/GalleyServer.java"));
        Check.that(galley.contains("WorldEvents.merchant(npc) ? WorldEvents.wares(level)") && galley.contains("WorldEvents.bought(player"),
            "the merchants' wares sold");
        Check.that(Files.readString(Path.of(src + "server/SeaTalkServer.java")).contains("WorldEvents.merchant(merchant)"), "a merchant's wares open");
        String net = Files.readString(Path.of(src + "network/PieceNetwork.java"));
        Check.that(net.contains("registerMessage(68, S2CEvent.class"), "its packet");
        String hud = Files.readString(Path.of(src + "client/QuestHud.java"));
        Check.that(hud.contains("EventInfo.latest"), "its HUD card");
        Check.that(Files.readString(Path.of(src + "server/PieceCommands.java")).contains("WorldEvents.start(player, e)"), "/hp event");
        String server = Files.readString(Path.of(src + "server/WorldEvents.java"));
        for (WorldEvent e : WorldEvent.values()) {
            Check.that(server.contains("WorldEvent." + e.name()) || e == WorldEvent.COOKING || e == WorldEvent.FESTIVAL
                || e == WorldEvent.SEA_BEASTS, e + ": run by the server");
        }
        List<String> kinds = new ArrayList<>();
        for (WorldEvent e : WorldEvent.values()) {
            kinds.add(e.key());
        }
        Check.that(kinds.size() == kinds.stream().distinct().count(), "keys unique");
    }
}
