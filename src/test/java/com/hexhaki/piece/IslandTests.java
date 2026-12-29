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

import com.hexhaki.piece.island.Atlas;
import com.hexhaki.piece.island.Chart;
import com.hexhaki.piece.island.Isle;
import com.hexhaki.piece.ui.ChartView;
import com.hexhaki.piece.ui.ClashFont;
import com.hexhaki.piece.ui.LogbookView;
import com.hexhaki.piece.world.IslandField;
import com.hexhaki.piece.world.IslandNames;
import com.hexhaki.piece.world.Islands;
import com.hexhaki.piece.world.Seas;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/** The islands: their names, the chart everyone shares, and the Map page (dragged, zoomed, picked). */
public final class IslandTests {
    private static final Path SRC = Path.of("src/main/java/com/hexhaki/piece");

    public static void main(String[] args) throws Exception {
        names();
        atlas();
        page();
        seas();
        wiring();
        Check.done("IslandTests");
    }

    /** The seas: rings far apart, stronger the farther out and never a step back, an island whole in one of them. */
    static void seas() throws Exception {
        Seas.Sea[] all = Seas.Sea.values();
        Check.that(Seas.at(0, 0) == Seas.Sea.EAST_BLUE && Seas.at(9_999, 0) == Seas.Sea.EAST_BLUE && Seas.at(0, -10_000) == Seas.Sea.GRAND_LINE
            && Seas.at(-13_000, 13_000) == Seas.Sea.NEW_WORLD, "the East Blue, the Grand Line, the New World");
        double grand = Seas.Sea.GRAND_LINE.from;
        double beyond = Seas.Sea.NEW_WORLD.from;
        double pace = com.hexhaki.piece.fleet.ShipMotion.SAIL_SPEED[com.hexhaki.piece.fleet.ShipMotion.SAIL_SPEED.length - 1] * com.hexhaki.piece.fleet.TradeWind.MOST * 20 * 60;
        Check.that(grand > beyond - grand && grand / pace < 30 && beyond / pace < 45, "every sea within an evening's sail of the middle: " + grand / pace + ", " + beyond / pace + " minutes");
        int land = 0;
        int cells = (int) Math.ceil(grand / IslandField.CELL) + 1;
        for (int i = -cells; i <= cells; i++) {
            for (int j = -cells; j <= cells; j++) {
                double[] is = IslandField.held(i, j, 77L);
                land += is != null && Math.hypot(is[0], is[1]) < grand ? 1 : 0;
            }
        }
        Check.that(land >= 24 && land <= 40, "some thirty islands in it: " + land);
        for (int k = 1; k < all.length; k++) {
            Check.that(all[k].from - all[k - 1].from >= 8_000 && all[k].level > all[k - 1].level, "far apart, each for a higher level: " + all[k].label);
        }
        Check.that(Seas.FARTHEST > all[all.length - 1].from + 10_000, "stronger still for a long way out");
        double[] last = new double[7];
        for (double far = 0; far <= 80_000; far += 250) {
            double[] now = {Seas.health(far), Seas.damage(far), Seas.beast(far), Seas.legend(far), Seas.legendBlow(far), Seas.worth(far), Seas.beasts(far)};
            for (int k = 0; k < now.length; k++) {
                Check.that(now[k] >= last[k] && now[k] >= 1.0, "never weaker farther out, never under the middle's: " + k + " at " + far);
            }
            last = now;
        }
        for (double[] at : new double[][] {{Seas.health(0)}, {Seas.damage(0)}, {Seas.beast(0)}, {Seas.legend(0)}, {Seas.legendBlow(0)}, {Seas.worth(0)}, {Seas.beasts(0)}}) {
            Check.near(at[0], 1.0, 1.0E-9, "the world's middle is as it always was");
        }
        Check.that(com.hexhaki.piece.npc.SeaRules.HEALTH[2] * Seas.health(90_000) <= 1024.0, "the hardiest captain's health is one the game can hold");
        // a border walked along is crossed once
        double edge = Seas.Sea.GRAND_LINE.from;
        Check.that(Seas.crossed(null, edge + 1) == Seas.Sea.GRAND_LINE && Seas.crossed(Seas.Sea.EAST_BLUE, edge + 10) == Seas.Sea.EAST_BLUE
            && Seas.crossed(Seas.Sea.EAST_BLUE, edge + 60) == Seas.Sea.GRAND_LINE && Seas.crossed(Seas.Sea.GRAND_LINE, edge - 10) == Seas.Sea.GRAND_LINE
            && Seas.crossed(Seas.Sea.GRAND_LINE, edge - 60) == Seas.Sea.EAST_BLUE, "crossed well past it, either way");
        // an island is one sea's from shore to shore
        int split = 0;
        int isles = 0;
        for (int i = 0; i <= 12; i++) {
            for (int j = -6; j <= 6; j++) {
                for (double[] is : com.hexhaki.piece.treasure.TreasureRules.islands(i * IslandField.CELL, j * IslandField.CELL, 77L)) {
                    double far = Seas.far(is[0], is[1], 77L);
                    Check.near(far, Math.hypot(is[0], is[1]), 1.0E-6, "an island counts as its middle");
                    for (int a = 0; a < 6; a++) {
                        double x = is[0] + Math.cos(a) * is[2] * 0.5;
                        double z = is[1] + Math.sin(a) * is[2] * 0.5;
                        Check.near(Seas.far(x, z, 77L), far, 1.0E-6, "wherever on it someone stands");
                        split += Seas.at(x, z) != Seas.sea(far) ? 1 : 0;
                    }
                    isles++;
                }
            }
        }
        Check.that(isles > 100 && split > 0, "borders do run over islands: " + split + " of " + isles);
        int[] weights = {500, 300, 150, 45, 5};
        double before = -1;
        for (Seas.Sea sea : all) {
            int[] tilted = Seas.tilt(weights, sea);
            double sum = 0;
            double mean = 0;
            for (int k = 0; k < tilted.length; k++) {
                Check.that(tilted[k] >= weights[k] && (weights[k] > 0) == (tilted[k] > 0), "no rank goes, none comes");
                sum += tilted[k];
                mean += k * tilted[k];
            }
            Check.that(mean / sum > before, "finer farther out: " + sea.label);
            before = mean / sum;
            Check.that(!Seas.word(sea).isEmpty(), "a word as it is entered");
        }
        int[] plain = Seas.tilt(weights, Seas.Sea.EAST_BLUE);
        for (int k = 0; k < weights.length; k++) {
            Check.that(plain[k] * (long) weights[0] == weights[k] * (long) plain[0], "the East Blue's as they were: " + k);
        }
        // who has their sea's strength
        for (String who : new String[] {"npc/SeaFighter.java", "npc/SeaBeast.java", "npc/LegendBoss.java"}) {
            Check.that(Files.readString(SRC.resolve(who)).contains("Seas.Born"), who + " is born of a sea");
        }
        String server = Files.readString(SRC.resolve("server/SeasServer.java"));
        Check.that(server.contains("born.might()") && server.contains("S2CAlert.of(AlertView.Kind.SEA") && server.contains("Deed.SEA"),
            "blows as strong as the sea, a sea entered told and counted");
    }

    static void names() {
        Map<String, Integer> seen = new HashMap<>();
        int n = 0;
        int longest = 0;
        for (int i = -30; i <= 30; i++) {
            for (int j = -30; j <= 30; j++) {
                String name = IslandNames.name(77L, Islands.of(i, j));
                Check.that(name.equals(IslandNames.name(77L, Islands.of(i, j))), "an island keeps its name");
                Check.that(name.matches("[A-Z][A-Za-z' ]+") && !name.contains("  ") && name.length() >= 4, "a name to be read: " + name);
                longest = Math.max(longest, name.length());
                seen.merge(name, 1, Integer::sum);
                n++;
            }
        }
        Check.that(longest <= 22, "none too long for the screen: " + longest);
        Check.that(seen.size() > n * 0.6, "names are seldom shared: " + seen.size() + " of " + n);
        // no two near one another: within three cells every way
        int alike = 0;
        for (int i = -30; i <= 27; i++) {
            for (int j = -30; j <= 27; j++) {
                for (int d = 1; d < 16; d++) {
                    alike += IslandNames.name(77L, Islands.of(i, j)).equals(IslandNames.name(77L, Islands.of(i + d % 4, j + d / 4))) ? 1 : 0;
                }
            }
        }
        Check.that(alike < 40, "and hardly ever by neighbours: " + alike);
        Check.that(!IslandNames.name(77L, 5L).equals(IslandNames.name(78L, 5L)) || !IslandNames.name(77L, 6L).equals(IslandNames.name(78L, 6L)),
            "another world, other names");
        Check.that(ClashFont.width("Widow's Rest") > 0, "the alert's letters write them");
    }

    static void atlas() {
        Atlas a = new Atlas();
        Check.that(a.find(-7L, new Atlas.Found("Ada", 3, true, -400, 1200)), "the first finds it");
        Check.that(!a.find(-7L, new Atlas.Found("Bo", 4, false, 0, 0)) && a.of(-7L).by().equals("Ada"), "no one else does");
        for (long k = 0; k < 900; k++) {
            a.find(k * 0x100000001L, new Atlas.Found("P" + k, (int) k, k % 2 == 0, (int) k * 9, -(int) k));
        }
        Atlas back = Atlas.read(a.text());
        Check.that(back.text().equals(a.text()) && back.islands().equals(a.islands()) && back.of(-7L).equals(a.of(-7L)), "read back as it was");
        Check.that(Atlas.read("").islands().isEmpty() && Atlas.read("5,x;;7,Ada,1,1,2,3").islands().equals(List.of(7L)), "what cannot be read is left out");
    }

    static void page() {
        long seed = 9L;
        List<Isle> isles = new ArrayList<>();
        for (int i = -3; i <= 3; i++) {
            for (int j = -3; j <= 3; j++) {
                double[] is = IslandField.held(i, j, seed);
                if (is != null) {
                    long id = Islands.of(i, j);
                    isles.add(new Isle(id, IslandNames.name(seed, id), (int) is[0], (int) is[1], (float) is[2], (float) is[3], (float) is[4], (float) is[5],
                        0, true, (int) is[0], (int) is[1], 9, "Wheat", "Iron", "Ada", "", false, 0));
                }
            }
        }
        Chart.set(isles, true);
        Chart.here = true;
        Chart.x = isles.get(5).x();
        Chart.z = isles.get(5).z();
        Random r = new Random(3);
        for (int[] size : new int[][] {{320, 200}, {427, 240}, {640, 360}, {960, 540}}) {
            LogbookView.Layout l = LogbookView.Layout.of(size[0], size[1], LogbookView.MAP);
            LogbookView.State s = new LogbookView.State(LogbookView.MAP);
            LogbookView.Layout page = LogbookView.Layout.of(size[0], size[1], LogbookView.BANK);
            Check.that(l.x1() - l.x0() >= page.x1() - page.x0() && l.y1() - l.y0() >= page.y1() - page.y0(), "the map takes the whole screen");
            // in the middle: the player, on their island
            int mx = size[0] / 2;
            int first = -1;
            int last = -1;
            for (int y = 0; y < size[1]; y++) {
                if (("chart:isle:" + isles.get(5).id()).equals(ChartView.at(null, l, s, mx, y))) {
                    first = first < 0 ? y : first;
                    last = y;
                }
            }
            // the island's middle: its edge is a pixel or two wider than its land, whatever the zoom
            int my = (first + last) / 2;
            Check.that(first > 0 && last > first, "the island one stands on is under the arrow");
            ChartView.click(l, s, "chart:isle:" + isles.get(5).id());
            Check.that(s.chartPick == isles.get(5).id(), "an island is picked");
            boolean card = false;
            for (int x = size[0] / 2; x < size[0]; x++) {
                for (int y = 0; y < size[1]; y += 5) {
                    card |= "chart:card".equals(ChartView.at(null, l, s, x, y));
                }
            }
            Check.that(card, "its card lies over the sea");
            s.chartPick = null;
            // zoomed about the mouse: the island under it stays under it, in and out, never past the ends
            for (int k = 0; k < 200; k++) {
                ChartView.zoom(l, s, mx, my, r.nextBoolean() ? 1 : -1);
                Check.that(s.chartScale >= ChartView.CLOSEST && s.chartScale <= ChartView.FARTHEST, "within its ends");
            }
            Check.that(("chart:isle:" + isles.get(5).id()).equals(ChartView.at(null, l, s, mx, my)), "zooming holds what is under the mouse");
            ChartView.click(l, s, "chart:here");
            Check.that(Double.isNaN(s.chartX) && s.chartScale == ChartView.USUAL, "back to the arrow");
            ChartView.drag(s, 50, -30);
            Check.that(Math.abs(s.chartX - (Chart.x - 50 * ChartView.USUAL)) < 1.0E-6 && Math.abs(s.chartZ - (Chart.z + 30 * ChartView.USUAL)) < 1.0E-6,
                "drawn along by the hand");
            Check.that(ChartView.at(null, l, s, 0, 0) == null, "nothing outside the sea");
        }
        Chart.set(List.of(isles.get(0)), false);
        Check.that(Chart.isles().size() == isles.size(), "one drawn again is not one more");
        Chart.set(List.of(), true);
    }

    static void wiring() throws Exception {
        String server = Files.readString(SRC.resolve("server/IslandServer.java"));
        for (String need : new String[] {"AlertView.Kind.ISLAND", "Quests.explored(player)", "new S2CIslands(true, all)", "AWAY"}) {
            Check.that(server.contains(need), "the server: " + need);
        }
        Check.that(!server.contains("Say.to("), "an island found or reached: its card, and nothing in the chat");
        Check.that(Files.readString(SRC.resolve("network/PieceNetwork.java")).contains("registerMessage(84, S2CIslands.class"), "its message is known");
        Check.that(LogbookView.TABS[LogbookView.MAP].equals("Map"), "the log has its page");
    }
}
