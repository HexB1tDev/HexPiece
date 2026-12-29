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
import com.hexhaki.piece.ruin.Grain;
import com.hexhaki.piece.ruin.OldWorld;
import com.hexhaki.piece.ruin.Plot;
import com.hexhaki.piece.ruin.Surroundings;
import com.hexhaki.piece.ruin.Weather;
import com.hexhaki.piece.town.Folk;
import com.hexhaki.piece.town.Town;
import com.hexhaki.piece.town.TownLoot;
import com.hexhaki.piece.town.TownPlan;
import com.hexhaki.piece.town.TownWork;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * The towns as the server and the land's making build them (server/TownWorks): chunk by chunk in any order, each seeing no more than the chunks beside
 * it, the same town comes out as in one go; the chunks a plan calls its own are all it touches; what is somebody's is left alone; the people
 * who lived in the first town move into the new one.
 */
public final class TownWorksTests {
    private TownWorksTests() {
    }

    public static void main(String[] args) {
        chunks(21L, 7.0, Weather.GREEN);
        chunks(4906L, 10.0, Weather.SNOW);
        kept();
        people();
        loot();
        bare();
        Check.done("TownWorksTests");
    }

    /** A town built where one was never made: it stands round what players have put up there, and not at all where they have taken its square or most of it. */
    private static void bare() {
        TownPlan p = new TownPlan(21L, 0, 0, TownPlanTests.island(21L, 7.0, 150.0)::height);
        java.util.Set<Long> keep = new java.util.HashSet<>();
        Check.that(TownWork.full(p, keep).isEmpty(), "bare land takes the whole town");
        keep.add(Plot.key(p.midX + 3, p.midZ - 5));
        Check.that(!TownWork.full(p, keep).isEmpty(), "a square built on takes none");
        keep.clear();
        TownPlan.Lot hut = p.lots.stream().filter(l -> Math.abs((l.x0 + l.x1) / 2 - p.midX) > 24).findFirst().orElseThrow();
        keep.add(Plot.key((hut.x0 + hut.x1) / 2, (hut.z0 + hut.z1) / 2));
        Check.that(TownWork.full(p, keep).isEmpty(), "a hut on one of its lots leaves the rest to be built");
        for (int x = p.x0; x < p.x0 + p.nx; x++) {
            for (int z = p.z0; z < p.z0 + p.nz; z++) {
                if (Math.abs(x - p.midX) > 8 || Math.abs(z - p.midZ) > 8) {
                    keep.add(Plot.key(x, z));
                }
            }
        }
        Check.that(!TownWork.full(p, keep).isEmpty(), "a town players have built all over stays theirs");
    }

    /** A piece of {@code of}: the chunks about (cx, cz), nothing beyond them. */
    private record Part(MadeLand of, int cx, int cz) implements Plot<String> {
        @Override
        public boolean known(int x, int z) {
            return Math.abs((x >> 4) - this.cx) <= 1 && Math.abs((z >> 4) - this.cz) <= 1;
        }

        @Override
        public String at(int x, int y, int z) {
            return this.known(x, z) ? this.of.at(x, y, z) : MadeLand.AIR;
        }

        @Override
        public void set(int x, int y, int z, String to) {
            if (this.known(x, z)) {
                this.of.set(x, y, z, to);
            }
        }

        @Override
        public int top(int x, int z) {
            return this.known(x, z) ? this.of.top(x, z) : 0;
        }

        @Override
        public int kind(String state) {
            return this.of.kind(state);
        }

        @Override
        public String name(String state) {
            return this.of.name(state);
        }

        @Override
        public String of(String text, int turn) {
            return this.of.of(text, turn);
        }

        @Override
        public String turned(String state, int turn) {
            return this.of.turned(state, turn);
        }

        @Override
        public boolean bears(int x, int y, int z) {
            return this.known(x, z) && this.of.bears(x, y, z);
        }
    }

    private static MadeLand land(TownPlan p, long seed, Weather sky, OldWorld.Land shape) {
        int x0 = p.x0 >> 4 << 4;
        int z0 = p.z0 >> 4 << 4;
        return new MadeLand(seed, x0, 34, z0, (p.nx + 47) / 16 * 16, 110, (p.nz + 47) / 16 * 16, 0, sky, 0.008, shape);
    }

    private static void chunks(long seed, double rise, Weather sky) {
        int[] asked = {0};
        OldWorld.Land shape = TownPlanTests.island(seed, rise, 150.0);
        long from = System.nanoTime();
        TownPlan p = new TownPlan(seed, 0, 0, (x, z) -> {
            asked[0]++;
            return shape.height(x, z);
        });
        System.out.println("  town " + seed + ": planned in " + (System.nanoTime() - from) / 1_000_000L + " ms, " + asked[0] + " heights asked, " + p.chunks().size() + " chunks, " + p.lots.size() + " lots");
        Check.that(asked[0] < 16000, "a plan asks for " + asked[0] + " heights");
        MadeLand wild = land(p, seed, sky, shape);
        MadeLand w = land(p, seed, sky, shape);
        List<int[]> all = new ArrayList<>();
        for (int cx = w.x0 >> 4; cx < w.x0 + w.nx >> 4; cx++) {
            for (int cz = w.z0 >> 4; cz < w.z0 + w.nz >> 4; cz++) {
                all.add(new int[] {cx, cz});
            }
        }
        java.util.Collections.shuffle(all, new java.util.Random(seed));
        int asIt = asked[0];
        int works = 0;
        long most = 0L;
        for (int[] c : all) {
            if (!p.in(c[0], c[1])) {
                continue;
            }
            long start = System.nanoTime();
            Part part = new Part(w, c[0], c[1]);
            Surroundings<String> about = new Surroundings<>(part, (x, y, z) -> false, (x, z, name) -> false, seed);
            for (int k = 0; k < 256; k++) {
                about.look(c[0] * 16 + (k & 15), c[1] * 16 + (k >> 4));
            }
            TownWork<String> work = new TownWork<>(part, p, TownWork.Old.NONE, about, sky, TownWork.Keep.NONE);
            Check.that(work.stands(c[0], c[1]) != 1, "nothing of the town stands before it is built");
            for (int k = 0; k < 256; k++) {
                work.column(c[0] * 16 + (k & 15), c[1] * 16 + (k >> 4));
            }
            Check.that(work.stands(c[0], c[1]) != 0, "the chunk " + c[0] + " " + c[1] + " is known for the town's once it is built");
            works++;
            most = Math.max(most, System.nanoTime() - start);
        }
        Check.that(asked[0] == asIt, "the threads that make the land never ask the plan's own heights");
        Check.that(works > 60, "chunks of a town: " + works);
        // what lies outside the plan's chunks is as it was, but for the trees that reached in among the houses
        int other = 0;
        String one = "";
        for (int x = w.x0; x < w.x0 + w.nx; x++) {
            for (int z = w.z0; z < w.z0 + w.nz; z++) {
                if (p.in(x >> 4, z >> 4)) {
                    continue;
                }
                Check.that(p.what(x, z) == TownPlan.WILD && p.over(x, z).isEmpty(), "a street or a house out of the plan's chunks at " + x + " " + z);
                for (int y = w.y0; y < w.y0 + w.ny; y++) {
                    int kind = wild.kind(wild.at(x, y, z));
                    if (!w.at(x, y, z).equals(wild.at(x, y, z)) && kind != Plot.TRUNK && kind != Plot.LEAVES && kind != Plot.SNOW) {
                        other++;
                        one = wild.at(x, y, z) + " is " + w.at(x, y, z) + " at " + x + " " + y + " " + z;
                    }
                }
            }
        }
        Check.that(other == 0, "land that is none of the town's changed: " + other + ", " + one);
        // every house as it was drawn, whatever chunk it lies in
        int wrong = 0;
        for (TownPlan.Lot l : p.lots) {
            for (int x = l.x0; x <= l.x1; x++) {
                for (int z = l.z0; z <= l.z1; z++) {
                    if (p.over(x, z).size() > 1) {
                        continue;
                    }
                    for (int y = l.y + l.of.y0; y < l.y + l.of.y0 + l.of.ny; y++) {
                        String s = l.block(x, y, z);
                        String here = s.isEmpty() || s.startsWith("#") ? "" : sky.of(s);
                        if (!here.isEmpty() && !w.name(w.at(x, y, z)).equals(w.name(w.of(here, l.turn))) && w.in(x, y, z)) {
                            wrong++;
                            one = here + " is " + w.at(x, y, z) + " at " + x + " " + y + " " + z + " in " + l.what;
                        }
                    }
                }
            }
        }
        Check.that(wrong == 0, wrong + " blocks of the houses come out otherwise chunk by chunk: " + one);
        System.out.println("  " + works + " chunks, the slowest in " + most / 1_000_000L + " ms");
    }

    /** A block of somebody's by the road: that place and every house that would stand on it is left out, whole. */
    private static void kept() {
        long seed = 21L;
        OldWorld.Land shape = TownPlanTests.island(seed, 4.0, 150.0);
        TownPlan p = new TownPlan(seed, 0, 0, shape);
        TownPlan.Lot shed = p.lots.stream().filter(l -> l.what.equals("WAREHOUSE")).findFirst().orElseThrow();
        TownWork.Keep keep = (x, z) -> Math.abs(x - shed.x0) <= 3 && Math.abs(z - shed.z0) <= 3;
        MadeLand w = land(p, seed, Weather.GREEN, shape);
        MadeLand wild = land(p, seed, Weather.GREEN, shape);
        Surroundings<String> about = new Surroundings<>(w, (x, y, z) -> false, (x, z, name) -> false, seed);
        about.look(p.midX, p.midZ + 100);
        TownWork<String> work = new TownWork<>(w, p, TownWork.Old.NONE, about, Weather.GREEN, keep);
        for (int x = shed.x0 - 6; x <= shed.x1 + 6; x++) {
            for (int z = shed.z0 - 6; z <= shed.z1 + 6; z++) {
                work.column(x, z);
            }
        }
        for (int x = shed.x0 - 3; x <= shed.x0 + 3; x++) {
            for (int z = shed.z0 - 3; z <= shed.z0 + 3; z++) {
                for (int y = w.y0; y < w.y0 + w.ny; y++) {
                    Check.that(w.at(x, y, z).equals(wild.at(x, y, z)) || wild.kind(wild.at(x, y, z)) == Plot.TRUNK || wild.kind(wild.at(x, y, z)) == Plot.LEAVES, "left alone at " + x + " " + y + " " + z);
                }
            }
        }
        int left = 0;
        for (int x = shed.x0; x <= shed.x1; x++) {
            for (int z = shed.z0; z <= shed.z1; z++) {
                for (int y = shed.y + 4; y < shed.y + shed.of.y0 + shed.of.ny; y++) {
                    left += !shed.block(x, y, z).isEmpty() && !shed.block(x, y, z).equals("#air") && w.kind(w.at(x, y, z)) == Plot.MADE && p.over(x, z).size() == 1 ? 1 : 0;
                }
            }
        }
        Check.that(left == 0, "no part of a house that is left out stands: " + left);
        Check.that(Folk.of(p, keep).size() < Folk.of(p, TownWork.Keep.NONE).size() || Folk.of(p, keep).stream().noneMatch(o -> shed.over(o.x(), o.z())), "and nobody lives there");
    }

    private static void people() {
        TownPlan p = new TownPlan(21L, 0, 0, TownPlanTests.island(21L, 4.0, 150.0));
        List<Folk.One> homes = Folk.of(p, TownWork.Keep.NONE);
        for (int seed = 0; seed < 40; seed++) {
            Town t = new Town();
            List<UUID> all = new ArrayList<>();
            int n = seed % 5 * 9;
            for (int k = 0; k < n; k++) {
                UUID who = new UUID(seed, k);
                all.add(who);
                SeaTalk.Trade trade = SeaTalk.Trade.values()[(int) (Grain.at(seed, k, 3, 0) * SeaTalk.Trade.values().length)];
                t.settle(who, CivilianRules.lookOf(trade), 900 + k, 70, 900, 100L);
            }
            if (n > 3) {
                t.lose(all.get(2), 200L);
            }
            List<Town.Home> before = t.homes();
            t.anew(homes);
            for (Town.Home h : before) {
                Town.Home now = t.home(h.who());
                if (h.lost() >= 0) {
                    Check.that(now == null, "who is gone has no home in it");
                    continue;
                }
                Check.that(now != null && now.look() == h.look() && now.lost() < 0, "everybody who lived there still does, and at the same trade");
                Check.that(homes.stream().anyMatch(o -> o.x() == now.x() && o.y() == now.y() && o.z() == now.z()), "in a home of the new town");
            }
            Check.that(t.people() == Math.max(0, n - (n > 3 ? 1 : 0)), "nobody is lost, nobody is made up");
            Check.that(t.founded(), "a town");
            for (Folk.One o : homes) {
                Check.that(t.homes().stream().anyMatch(h -> h.x() == o.x() && h.y() == o.y() && h.z() == o.z()) , "no home stands forgotten: " + o);
            }
            int open = 0;
            while (t.fresh(open) != null && open < 100) {
                Town.Home h = t.fresh(open);
                t.take(h, new UUID(7L, open), h.look());
                open++;
            }
            Check.that(open < 60 && t.fresh(0) == null, "all of them come, one after another: " + open);
            Town again = Town.read(t.text());
            Check.that(again != null && again.homes().size() == t.homes().size(), "kept with the world");
        }
    }

    private static void loot() {
        java.util.Random r = new java.util.Random(5L);
        for (String what : new String[] {"MAYOR", "NOBLE", "STORE", "STALL", "SMITHY", "DOCTOR", "SHIPWRIGHT", "WAREHOUSE", "PIER", "FARM", "INN", "BAKERY", "HOME", "WINDMILL"}) {
            for (int k = 0; k < 400; k++) {
                List<String[]> in = TownLoot.of(what, k % 2 == 0, r::nextInt);
                Check.that(k % 2 == 1 || !in.isEmpty() && in.size() <= 5, "a chest of the " + what + " holds something");
                for (String[] one : in) {
                    Check.that(one[0].matches("minecraft:[a-z_]+") && Integer.parseInt(one[1]) >= 1 && Integer.parseInt(one[1]) <= 24, one[0] + " " + one[1]);
                }
            }
        }
    }
}
