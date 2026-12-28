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

import com.hexhaki.piece.Faction;
import com.hexhaki.piece.island.DeedRules;
import com.hexhaki.piece.island.Deeds;
import com.hexhaki.piece.island.Isle;
import com.hexhaki.piece.island.VoyageRules;
import com.hexhaki.piece.npc.Gesture;
import com.hexhaki.piece.npc.GesturePose;
import com.hexhaki.piece.npc.RoyalLines;
import com.hexhaki.piece.npc.SeaTalk;
import com.hexhaki.piece.ui.DeedView;
import com.hexhaki.piece.ui.VoyageView;
import com.hexhaki.piece.world.IslandField;
import com.hexhaki.piece.world.Islands;
import com.hexhaki.piece.world.VillageGround;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/** Islands of one's own: their price and tax, whose they are, the deed's page, what their people say, and the voyage to them by ship. */
public final class RealmTests {
    private static final Path SRC = Path.of("src/main/java/com/hexhaki/piece");

    public static void main(String[] args) throws Exception {
        money();
        deeds();
        people();
        deedPage();
        places();
        course();
        crossing();
        wiring();
        Check.done("RealmTests");
    }

    static void money() {
        // a town's day: worth the fight for it, never a fortune overnight
        SeaTalk.Trade[] trades = SeaTalk.Trade.values();
        for (int homes = 12; homes <= 34; homes += 2) {
            int sum = DeedRules.tax(SeaTalk.Trade.NOBLE) + DeedRules.tax(SeaTalk.Trade.MAYOR);
            for (int n = 2; n < homes; n++) {
                sum += DeedRules.tax(trades[n % 9]);
            }
            Check.that(sum > 900 && sum < 6_000, homes + " homes pay " + sum + " a day");
            // a war chest: a small fortune, back in sixty days, dearer for each island held, never less for a small town than the least
            long one = DeedRules.price(sum, 0);
            Check.that(one >= 50_000 && one <= 400_000 && one % 1000 == 0 && one >= 59L * sum, homes + " homes, a flag for " + one);
            for (int held = 0; held < 12; held++) {
                Check.that(DeedRules.price(sum, held + 1) - DeedRules.price(sum, held) >= one / 2 - 1000, "each island dearer than the last");
            }
        }
        Check.that(DeedRules.tax(SeaTalk.Trade.MAYOR) == 0, "the mayor works for the owner");
        for (SeaTalk.Trade t : trades) {
            Check.that(t == SeaTalk.Trade.MAYOR || DeedRules.tax(t) > 0, t + " pays");
        }
        Check.that(DeedRules.due(10, 10) == 0 && DeedRules.due(10, 9) == 0 && DeedRules.due(10, 11) == 1 && DeedRules.due(10, 400) == DeedRules.KEPT,
            "a day's tax a day, a week's at most, never one twice");
        for (long price : new long[] {0L, 1L, 50_000L, 135_000L, 2_000_001L}) {
            Check.that(DeedRules.saved(price) <= price && DeedRules.saved(price) >= price * 3 / 4, "a quarter is lost with the flag");
            // two friends who take one island from each other again and again lose by it every time
            Check.that(DeedRules.consoled(price) * 2 <= price, "never more than half goes to who lost it");
        }
    }

    static void deeds() {
        UUID ada = new UUID(1, 2);
        UUID bo = new UUID(3, 4);
        Deeds all = new Deeds();
        Check.that(all.of(5L) == null && all.of(ada).isEmpty() && !all.free(5L) && all.text().isEmpty(), "no one's at first");
        all.put(Islands.of(-3, 8), new Deeds.Deed(ada, "Ada", 12, 41_500, 12, 0, -1));
        all.put(Islands.of(2, 2), new Deeds.Deed(bo, "Bo;,", 13, 30_000, 13, 0, -1));
        all.put(Islands.of(0, -1), new Deeds.Deed(ada, "Ada", 20, 60_000, 20, 0, -1));
        all.put(Islands.of(-3, 8), all.of(Islands.of(-3, 8)).taxed(14, 2_240).gifted(14));
        Deeds back = Deeds.read(all.text());
        Check.that(back.text().equals(all.text()) && back.of(ada).equals(List.of(Islands.of(-3, 8), Islands.of(0, -1))), "kept as it was, in order");
        Deeds.Deed one = back.of(Islands.of(-3, 8));
        Check.that(one.paid() == 14 && one.earned() == 2_240 && one.gift() == 14 && one.price() == 41_500 && one.bought() == 12, "every part of it");
        Check.that(back.of(Islands.of(2, 2)).name().equals("Bo"), "no name breaks the page");
        Check.that(one.called("Ava").owner().equals(ada) && one.called("Ava").name().equals("Ava"), "a new name, the same owner");
        Check.that(back.free(Islands.of(2, 2)) && back.of(bo).isEmpty() && back.of(ada).size() == 2, "given up");
        Deeds torn = Deeds.read("nonsense;" + all.text() + ";1,2,3");
        Check.that(torn.of(ada).size() == 2 && torn.of(bo).size() == 1, "a torn entry costs only itself");
        Check.that(Deeds.read("").text().isEmpty(), "an empty page");
    }

    static void people() {
        for (String[] set : RoyalLines.all()) {
            for (String line : set) {
                Check.that(line.length() <= 90, "short enough for a bubble: " + line);
            }
        }
        for (int roll = 0; roll < 4000; roll += 13) {
            for (boolean lady : new boolean[] {false, true}) {
                for (SeaTalk.Trade t : new SeaTalk.Trade[] {null, SeaTalk.Trade.MAYOR, SeaTalk.Trade.NOBLE, SeaTalk.Trade.COOK}) {
                    String said = RoyalLines.passing(t, roll % 2 == 0 ? SeaTalk.Temper.TIMID : null, roll % 3 == 0, roll, "Ada", lady);
                    Check.that(!said.contains("{") && !said.contains("}"), "every word filled in: " + said);
                    Check.that(!lady || !said.contains("lord") && !said.contains("Lord"), "a lady is no lord: " + said);
                }
                Check.that(!RoyalLines.hello(roll, "Ada", lady).contains("{") && !RoyalLines.gift(roll, "Ada", lady).contains("{"), "nor in a talk or a gift");
            }
        }
        Check.that(!Gesture.BOW.idle() && !Gesture.BOW.together() && !Gesture.BOW.follows(), "a bow is no idle habit and no scene for two");
        float[][] low = GesturePose.pose(Gesture.BOW, 26.0F);
        Check.that(low[0][3] < -30.0F && low[4][3] < -20.0F && low[5][3] < -20.0F && low[1][3] > 10.0F,
            "bent forward from the hips over straight legs, the eyes down");
        // the mayor's word: only a mayor has a deed to show
        List<SeaTalk.Choice> all = List.of(SeaTalk.Choice.values());
        Check.that(all.indexOf(SeaTalk.Choice.HEART) == all.indexOf(SeaTalk.Choice.DEED) + 1 && all.subList(all.indexOf(SeaTalk.Choice.HEART_NEXT), all.size()).equals(List.of(SeaTalk.Choice.HEART_NEXT, SeaTalk.Choice.BED,
            SeaTalk.Choice.US_LIKES, SeaTalk.Choice.US_QUIZ, SeaTalk.Choice.DANCE, SeaTalk.Choice.STARS, SeaTalk.Choice.STARE, SeaTalk.Choice.PLAY, SeaTalk.Choice.TICKLE, SeaTalk.Choice.PICK_UP, SeaTalk.Choice.CLOSE, SeaTalk.Choice.TALK,
            SeaTalk.Choice.ASK_1, SeaTalk.Choice.ASK_2, SeaTalk.Choice.ASK_3, SeaTalk.Choice.ASK_4, SeaTalk.Choice.ASK_5, SeaTalk.Choice.ASK_6,
            SeaTalk.Choice.ANSWER_1, SeaTalk.Choice.ANSWER_2, SeaTalk.Choice.ANSWER_3, SeaTalk.Choice.ANSWER_4, SeaTalk.Choice.ANSWER_5, SeaTalk.Choice.ANSWER_6, SeaTalk.Choice.GUN, SeaTalk.Choice.GO_HOME, SeaTalk.Choice.ALL_HOME, SeaTalk.Choice.SET_HOME,
            SeaTalk.Choice.ALL_COME, SeaTalk.Choice.ALL_WAIT, SeaTalk.Choice.JEWELS, SeaTalk.Choice.HELP)),
            "the newest answers last: they are sent by number");
    }

    static Isle isle(int i, int j, long seed, boolean mine) {
        double[] is = IslandField.held(i, j, seed);
        int[] town = VillageGround.chosen(is[0], is[1], seed);
        return new Isle(Islands.of(i, j), "Hermit's Haven", (int) is[0], (int) is[1], (float) is[2], (float) is[3], (float) is[4], (float) is[5], 1, town != null,
            town == null ? 0 : town[0] * 16, town == null ? 0 : town[1] * 16, 24, "", "", "Ada", mine ? "Ada" : "", mine, 1120);
    }

    static List<Isle> isles(boolean mine) {
        List<Isle> out = new ArrayList<>();
        for (int i = -5; i <= 5; i++) {
            for (int j = -5; j <= 5; j++) {
                if (IslandField.held(i, j, 99L) != null) {
                    out.add(isle(i, j, 99L, mine));
                }
            }
        }
        return out;
    }

    static void deedPage() {
        Isle i = isles(false).get(0);
        for (int[] size : new int[][] {{320, 200}, {427, 240}, {640, 360}, {960, 540}}) {
            DeedView.Layout l = DeedView.Layout.of(size[0], size[1]);
            Check.that(l.x0() >= 0 && l.y0() >= 0 && l.x1() <= size[0] && l.y1() <= size[1], "on the screen at " + size[0]);
            for (String refused : new String[] {"", "Its people have only just seen the last flag come down: 4 min"}) {
                com.hexhaki.piece.network.S2CDeed d = new com.hexhaki.piece.network.S2CDeed(4, i, Faction.MARINE, refused, 0, 0, 135_000);
                Check.that(DeedView.ready(d) == refused.isEmpty(), "raised only when nothing keeps the player from it");
                DeedView.draw(new MenuTests.Measure(), l, d, "raise", 1.0);
                boolean found = false;
                for (int x = l.x0(); x < l.x1(); x += 3) {
                    found |= "raise".equals(DeedView.at(l, d, x, l.y1() - 14));
                }
                Check.that(found, "a button to raise it with");
            }
            com.hexhaki.piece.network.S2CDeed sold = new com.hexhaki.piece.network.S2CDeed(4, isles(true).get(0), Faction.UNSET, "", 1, 2_000, 0);
            Check.that(!DeedView.ready(sold), "one's own needs no flag");
            for (int x = l.x0(); x < l.x1(); x += 3) {
                Check.that(!"raise".equals(DeedView.at(l, sold, x, l.y1() - 14)), "and has no button");
            }
            DeedView.draw(new MenuTests.Measure(), l, sold, null, 1.0);
        }
    }

    static void places() {
        for (Isle i : isles(true)) {
            for (double reach : new double[] {14, 32, 58}) {
                List<VoyageRules.Place> all = VoyageRules.places(i, reach);
                Check.that(all.size() >= 12, "all the way round");
                for (VoyageRules.Place p : all) {
                    for (double out : VoyageRules.OUT) {
                        double x = p.x() + p.outX() * out;
                        double z = p.z() + p.outZ() * out;
                        Check.that(IslandField.field(x, z, 99L) < IslandField.COAST && VillageGround.island(x, z, 99L) == null, "at sea, off every island");
                        Check.that(VoyageRules.there(i, x, z), "and off this one: there");
                    }
                    double yaw = p.yaw();
                    Check.that(-Math.sin(yaw) * p.outX() + Math.cos(yaw) * p.outZ() < -0.999, "her bow to the land");
                }
                if (i.town()) {
                    double best = Double.MAX_VALUE;
                    for (VoyageRules.Place p : all) {
                        best = Math.min(best, Math.hypot(p.x() - i.townX(), p.z() - i.townZ()));
                    }
                    double first = Math.hypot(all.get(0).x() - i.townX(), all.get(0).z() - i.townZ());
                    Check.that(first < best + 160, "her town's own waters first: " + first + " against " + best);
                }
            }
            Check.that(!VoyageRules.there(i, i.x() + 3000, i.z() + 900), "far off is not there");
        }
        Check.that(VoyageRules.left(2400).equals("2:00") && VoyageRules.left(1).equals("0:01") && VoyageRules.left(1190).equals("1:00"), "a time to read");
        Check.that(VoyageRules.LEAST < VoyageRules.EACH && VoyageRules.EACH * 2 < VoyageRules.MOST, "more than one place gets its turn");
    }

    static void course() {
        List<Isle> known = isles(true);
        known.addAll(isles(false));
        Isle home = known.get(3);
        VoyageView.State s = new VoyageView.State(known, home.x() + home.radius() + 90, home.z());
        Check.that(s.isles.size() == isles(true).size() && s.isles.stream().allMatch(Isle::mine), "one's own alone");
        double far = -1;
        for (Isle i : s.isles) {
            double d = Math.hypot(i.x() - s.x, i.z() - s.z);
            Check.that(d >= far, "the nearest first");
            far = d;
        }
        Check.that(s.there(0) && s.picked == 1 && s.ready(), "off one already: the next is picked");
        s.picked = 0;
        Check.that(!s.ready(), "no sailing to where she is");
        VoyageView.State none = new VoyageView.State(isles(false), 0, 0);
        Check.that(none.isles.isEmpty() && !none.ready(), "no island, no course");
        for (int[] size : new int[][] {{320, 200}, {427, 240}, {640, 360}}) {
            VoyageView.Layout l = VoyageView.Layout.of(size[0], size[1], s.isles.size());
            Check.that(l.x0() >= 0 && l.y0() >= 0 && l.x1() <= size[0] && l.y1() <= size[1], "on the screen");
            VoyageView.scroll(l, s, 1000);
            String last = "";
            boolean sail = false;
            for (int y = l.y0(); y < l.y1(); y++) {
                String at = VoyageView.at(l, s, l.x0() + 40, y);
                last = at != null && at.startsWith("isle:") ? at : last;
                sail |= "sail".equals(VoyageView.at(l, s, l.x1() - 40, y));
            }
            Check.that(last.equals("isle:" + (s.isles.size() - 1)) && sail, "scrolled to the last of them, the button in reach: " + last);
            VoyageView.scroll(l, s, -1000);
            Check.that(s.scroll == 0, "and back");
            VoyageView.draw(new MenuTests.Measure(), l, s, "sail");
            VoyageView.draw(new MenuTests.Measure(), VoyageView.Layout.of(size[0], size[1], 0), none, null);
        }
    }

    static void crossing() {
        List<Isle> known = isles(true);
        VoyageView.Crossing v = new VoyageView.Crossing(known.get(0).x() + 4000, known.get(0).z() - 2500, known.get(0), known);
        for (double age = 0; age < 20; age += 0.21) {
            Check.that(VoyageView.crossing(new MenuTests.Measure(), 640, 360, v, age, -1, false, -1), "on for as long as she sails");
        }
        for (boolean in : new boolean[] {true, false}) {
            for (double over = 0; over < VoyageView.closed(in) + 3; over += 0.11) {
                Check.that(VoyageView.crossing(new MenuTests.Measure(), 640, 360, v, 6 + over, over, in, -1), "and until she may be seen");
            }
            Check.that(!VoyageView.crossing(new MenuTests.Measure(), 640, 360, v, 12, 3, in, VoyageView.DARK * 2), "then gone");
        }
        // she and the island at the same spot of the chart, right beside it, a very long way off: always something to draw
        for (double[] from : new double[][] {{0, 0}, {300, 20}, {0, 900}, {90_000, -40_000}}) {
            Check.that(VoyageView.crossing(new MenuTests.Measure(), 427, 240,
                new VoyageView.Crossing(known.get(0).x() + from[0], known.get(0).z() + from[1], known.get(0), known), 3, -1, false, -1), "from anywhere");
        }
    }

    static void wiring() throws Exception {
        String realm = Files.readString(SRC.resolve("server/Realm.java"));
        Check.that(realm.contains("SiegeServer.raise(player, level, island, mayor.m_20182_())") && realm.contains("mayor.trade() != SeaTalk.Trade.MAYOR")
            && realm.indexOf("HexServer.draft(") == realm.lastIndexOf("HexServer.draft("), "the mayor raises the flag, and money alone buys no island: only a war chest is paid");
        Check.that(realm.contains("if (Activity.active(player)) {\n                paid(player"), "someone who only left their body standing is away: no tax through the night");
        Check.that(realm.contains("saved.deeds.put(island, d.taxed(today, amount));"), "a day taxed is written down as it is paid");
        Check.that(Files.readString(SRC.resolve("server/SeaSpawner.java")).contains("Realm.deed(level, island) != null"), "no patrol comes ashore");
        Check.that(Files.readString(SRC.resolve("server/WorldEvents.java")).contains("FIGHT.contains(e) && Realm.deed("), "no raid, blockade or manhunt");
        String wanted = Files.readString(SRC.resolve("server/WantedServer.java"));
        Check.that(wanted.contains("|| Realm.lord(player)") && wanted.contains("if (on && lord)"), "no crime and no heat at home");
        String voyage = Files.readString(SRC.resolve("server/Voyage.java"));
        Check.that(voyage.indexOf("p.m_6915_();") > 0 && voyage.indexOf("p.m_6915_();") < voyage.indexOf("ship.again(level)"),
            "every chest shut before she is written down: nothing is taken twice");
        Check.that(voyage.indexOf("m_142687_(Entity.RemovalReason.CHANGED_DIMENSION)") < voyage.indexOf("level.m_7967_(next)"),
            "gone from there before she is anywhere else, under the one id");
        Check.that(Files.readString(SRC.resolve("fleet/FleetShip.java")).contains("next.m_20084_(this.m_20148_());"), "the same ship to her crew, her berth and her homes");
        Check.that(Files.readString(SRC.resolve("client/PieceKeys.java")).contains("\"key.hexpiece.course\", InputConstants.Type.KEYSYM, 89"), "Y, free elsewhere");
    }
}
