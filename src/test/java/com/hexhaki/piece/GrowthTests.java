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
import com.hexhaki.piece.npc.SeaTalk;
import com.hexhaki.piece.town.Growth;
import com.hexhaki.piece.town.Town;
import java.io.File;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.UUID;

/** The towns' growth (town/Growth): its buildings, the room found for them round a town, their streets, their people, as they are saved. */
public final class GrowthTests {
    private GrowthTests() {
    }

    public static void main(String[] args) throws Exception {
        buildings();
        turns();
        for (String style : new String[] {"europe", "greece"}) {
            for (int seed = 0; seed < 6; seed++) {
                town(style, seed);
            }
            nowhere(style);
        }
        people();
        wiring();
        Check.done("GrowthTests");
    }

    static void buildings() {
        int great = 0;
        Set<String> names = new HashSet<>();
        for (Growth.Building b : Growth.buildings().values()) {
            Check.that(names.add(b.name()) && new File("src/main/resources/data/hexhaki/structures/growth/" + b.name() + ".nbt").isFile(),
                b.name() + ": its structure is there");
            Check.that(b.gate() > 0 && b.gate() < b.w() && b.w() <= 48 && b.d() <= 48 && b.under() >= 0 && b.over() > 3, b.name() + ": its size");
            for (Growth.Spot s : b.spots()) {
                Check.that(s.x() >= 0 && s.x() < b.w() && s.z() >= 0 && s.z() < b.d() && s.y() >= 1, b.name() + ": its people are in it");
            }
            great += b.row() ? 0 : 1;
            Check.that(b.row() || b.spots().stream().anyMatch(s -> s.who().equals(b.kind())), b.name() + ": its master has a place in it");
        }
        Check.that(great == 4, "a manor and an estate for either kind of town");
        for (String style : new String[] {"europe", "greece"}) {
            List<Growth.Building> order = Growth.order(style, 5);
            Check.that(order.size() == 2 + Growth.ROWS && order.get(0).kind().equals("mayor") && order.get(1).kind().equals("noble"),
                style + ": the great houses first");
            Check.that(order.stream().filter(Growth.Building::row).mapToInt(Growth.Building::houses).sum() >= 24, style + ": two dozen houses and more");
            Check.that(!order.equals(Growth.order(style, 6)), "no two towns alike");
        }
    }

    /** A turned building covers its rectangle, each cell once, its front on the side it is turned to. */
    static void turns() {
        Growth.Building b = Growth.buildings().get("europe_mayor");
        int[][] front = {{0, -1}, {1, 0}, {0, 1}, {-1, 0}};
        for (int turn = 0; turn < 4; turn++) {
            Growth.Plot p = new Growth.Plot(b, 100, 64, -50, turn, List.of(), 0);
            Set<Long> cells = new HashSet<>();
            for (int x = 0; x < b.w(); x++) {
                for (int z = 0; z < b.d(); z++) {
                    int[] at = p.at(x, z);
                    Check.that(p.holds(at[0], at[1], 0) && cells.add(at[0] * 100000L + at[1]), "turned " + turn + ": in its own ground, no cell twice");
                }
            }
            Check.that(cells.size() == p.wide() * p.deep(), "turned " + turn + ": all of its ground");
            int[] a = p.at(b.gate(), 0);
            int[] o = p.at(b.gate(), -1);
            Check.that(o[0] - a[0] == front[turn][0] && o[1] - a[1] == front[turn][1] && !p.holds(o[0], o[1], 0), "turned " + turn + ": its front");
            // the game turns a structure about its own corner: (-z, x), (-x, -z), (z, -x) for one, two and three quarters
            int[] c = p.corner();
            int[] far = p.at(3, 7);
            int[] t = turn == 1 ? new int[] {-7, 3} : turn == 2 ? new int[] {-3, -7} : turn == 3 ? new int[] {7, -3} : new int[] {3, 7};
            Check.that(far[0] == c[0] + t[0] && far[1] == c[1] + t[1], "turned " + turn + ": as the game turns it");
        }
    }

    private static Growth.Land land(int seed, boolean rough) {
        Random r = new Random(seed);
        Growth.Land land = new Growth.Land(1000, -2000);
        double p1 = r.nextDouble() * 6;
        double p2 = r.nextDouble() * 6;
        for (int x = 1000 - Growth.REACH; x <= 1000 + Growth.REACH; x++) {
            for (int z = -2000 - Growth.REACH; z <= -2000 + Growth.REACH; z++) {
                int dx = x - 1000;
                int dz = z + 2000;
                double h = 66 + (rough ? 14 : 4) * Math.sin(dx / (rough ? 9.0 : 38.0) + p1) * Math.cos(dz / (rough ? 8.0 : 45.0) + p2);
                boolean sea = Math.hypot(dx, dz) > 140 + 20 * Math.sin(3 * Math.atan2(dz, dx) + p1);
                boolean cross = Math.abs(dx) <= 1 && Math.abs(dz) < 60 || Math.abs(dz) <= 1 && Math.abs(dx) < 60;
                boolean house = !cross && Math.abs(dx) < 58 && Math.abs(dz) < 58 && (Math.abs(dx) < 14 || Math.abs(dz) < 14);
                land.set(x, z, (int) Math.round(h), sea || house ? Growth.TAKEN : cross ? Growth.STREET : Growth.FREE);
            }
        }
        return land;
    }

    static void town(String style, int seed) {
        Growth.Land land = land(seed, false);
        byte[] was = land.kind.clone();
        Growth.Planner planner = new Growth.Planner(land, style, 1000, -2000, seed);
        while (planner.step()) {
            // one building after another
        }
        List<Growth.Plot> plots = planner.plots();
        Check.that(plots.size() == 2 + Growth.ROWS, style + " " + seed + ": room for every one, " + plots.size());
        Set<Long> streets = new HashSet<>();
        for (Growth.Plot p : plots) {
            String what = style + " " + seed + " " + p.building.name();
            for (int x = p.x; x < p.x + p.wide(); x++) {
                for (int z = p.z; z < p.z + p.deep(); z++) {
                    int k = land.index(x, z);
                    Check.that(was[k] == Growth.FREE && Math.abs(land.top[k] - p.y) <= 8, what + ": free ground, near level");
                }
            }
            for (Growth.Plot o : plots) {
                Check.that(o == p || p.x + p.wide() <= o.x || o.x + o.wide() <= p.x || p.z + p.deep() <= o.z || o.z + o.deep() <= p.z,
                    what + ": clear of " + o.building.name());
            }
            int[] gate = p.at(p.building.gate(), -1);
            Check.that(p.street.isEmpty() || p.street.get(0)[0] == gate[0] && p.street.get(0)[1] == gate[1], what + ": its street begins at its gate");
            int[] last = p.street.isEmpty() ? gate : p.street.get(p.street.size() - 1);
            boolean joined = p.street.isEmpty();
            for (int[] s : Growth.paved(last)) {
                joined |= was[land.index(s[0], s[1])] == Growth.STREET || streets.contains(s[0] * 100000L + s[1]);
            }
            Check.that(joined, what + ": its street comes to the town's");
            for (int i = 1; i < p.street.size(); i++) {
                int[] a = p.street.get(i - 1);
                int[] b = p.street.get(i);
                Check.that(Math.abs(a[0] - b[0]) + Math.abs(a[1] - b[1]) == 1
                    && Math.abs(land.top[land.index(a[0], a[1])] - land.top[land.index(b[0], b[1])]) <= 1, what + ": a street one can walk");
            }
            for (int[] c : p.street) {
                for (Growth.Plot o : plots) {
                    Check.that(!o.holds(c[0], c[1], 0), what + ": its street crosses no one's ground");
                }
                for (int[] s : Growth.paved(c)) {
                    streets.add(s[0] * 100000L + s[1]);
                }
            }
        }
        plots.get(1).state = 1;
        plots.get(2).state = 2;
        List<Growth.Plot> back = Growth.read(Growth.text(plots));
        Check.that(Growth.text(back).equals(Growth.text(plots)) && back.size() == plots.size() && back.get(1).state == 1, style + ": kept as it was");
        Check.that(Growth.read("").isEmpty() && Growth.read("gone_house,1,2,3,0,0;europe_mayor,x").isEmpty(), "what cannot be read is left out");
    }

    /** Land all hills and dales, or none seen at all: nothing is forced onto it. */
    static void nowhere(String style) {
        Growth.Planner blind = new Growth.Planner(new Growth.Land(0, 0), style, 0, 0, 1);
        while (blind.step()) {
            // nothing known
        }
        Check.that(blind.plots().isEmpty(), "nothing is built on ground not seen");
        Growth.Land rough = land(3, true);
        Growth.Planner planner = new Growth.Planner(rough, style, 1000, -2000, 1);
        while (planner.step()) {
            // whatever there is room for
        }
        for (Growth.Plot p : planner.plots()) {
            int low = 999;
            int high = -999;
            for (int x = p.x; x < p.x + p.wide(); x += 3) {
                for (int z = p.z; z < p.z + p.deep(); z += 3) {
                    int y = rough.top[rough.index(x, z)];
                    low = Math.min(low, y);
                    high = Math.max(high, y);
                }
            }
            Check.that(high - low <= 8, style + ": no cliff is built on");
        }
    }

    static void people() {
        Town t = new Town();
        t.open(CivilianRules.lookOf(SeaTalk.Trade.COOK), 5, 70, 5);
        Check.that(!t.founded() && t.owed(100) == null && t.people() == 0, "an open home founds no town and counts for no one");
        for (int i = 0; i < Town.LEAST; i++) {
            t.settle(new UUID(1, i), 0, i, 70, 0, 100);
        }
        Check.that(t.owed(100).trade() == SeaTalk.Trade.MAYOR && t.owed(100).open() == null, "the mayor is owed first");
        Check.that(t.house(SeaTalk.Trade.MAYOR, 1, 2, 3) == null, "no mayor to move yet");
        t.open(CivilianRules.lookOf(SeaTalk.Trade.MAYOR), 50, 71, 50);
        t.open(CivilianRules.lookOf(SeaTalk.Trade.NOBLE), 90, 71, 50);
        Town.Owed next = t.owed(100);
        Check.that(next.open() != null && next.trade() == SeaTalk.Trade.COOK, "those with a home come at once");
        t.last(next.open());
        next = t.owed(100);
        Check.that(next.trade() == SeaTalk.Trade.MAYOR && next.open().x() == 50, "one who cannot come now lets the next go first: the mayor to the manor");
        UUID mayor = new UUID(9, 9);
        t.take(next.open(), mayor, next.open().look());
        Check.that(mayor.equals(t.house(SeaTalk.Trade.MAYOR, -7, 80, -9)) && t.home(mayor).x() == -7 && t.home(mayor).lost() < 0, "a mayor moves house");
        Town back = Town.read(t.text());
        Check.that(back.text().equals(t.text()), "kept as it was");
    }

    static void wiring() throws Exception {
        String s = java.nio.file.Files.readString(java.nio.file.Path.of("src/main/java/com/hexhaki/piece/server/TownGrowth.java"));
        Check.that(s.contains("untouched(level, p)") && s.contains("p.state = 2"), "ground a player has changed is left alone");
        Check.that(s.contains("log(level, x + 2, y + 1, z)"), "a hut of logs is no wood of trees");
        Check.that(s.contains("m_74402_(b.row())"), "the great houses' panes and fences are joined, the towns' own kept as drawn");
        for (String tag : new String[] {"natural", "grown", "under", "trees"}) {
            Check.that(new File("src/main/resources/data/hexhaki/tags/blocks/growth/" + tag + ".json").isFile() && s.contains("tag(\"" + tag + "\")"),
                "the tag " + tag);
        }
        String natural = java.nio.file.Files.readString(java.nio.file.Path.of("src/main/resources/data/hexhaki/tags/blocks/growth/natural.json"));
        Check.that(!natural.contains("planks") && !natural.contains("stone") && !natural.contains("terracotta"), "nothing a house is made of is natural ground");
    }
}
