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

import com.hexhaki.piece.ruin.Grain;
import com.hexhaki.piece.ruin.OldWorld;
import com.hexhaki.piece.ruin.Plot;
import com.hexhaki.piece.ruin.Surroundings;
import com.hexhaki.piece.ruin.Weather;
import com.hexhaki.piece.town.BoardSpot;
import com.hexhaki.piece.town.House;
import com.hexhaki.piece.npc.SeaTalk;
import com.hexhaki.piece.town.Folk;
import com.hexhaki.piece.town.TownPlan;
import com.hexhaki.piece.town.TownWork;
import com.hexhaki.piece.town.Works;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.BitSet;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/**
 * The towns (town/TownPlan, town/TownWork) on islands made up for them, flat and steep: nothing missing in any, nothing in the air, every door, every chest and the end of the pier walked to
 * from the square, no ground made in the sea, the same whatever order its columns come in, and nothing of it left of what stood there before.
 */
public final class TownPlanTests {
    private TownPlanTests() {
    }

    /** An island about (0, 0), its shore {@code shore} off, its hills {@code rise} high. */
    static OldWorld.Land island(long seed, double rise, double shore) {
        return (x, z) -> {
            double a = Math.atan2(z, x);
            double coast = shore * (1.0 + 0.16 * Math.sin(a * 3 + seed) + 0.1 * Math.sin(a * 5 + seed * 1.7)) + 9.0 * Grain.soft(seed + 1, x / 19.0, 0, z / 19.0);
            double in = coast - Math.hypot(x, z);
            double hill = rise * (0.9 * Grain.soft(seed + 2, x / 61.0, 0, z / 61.0) + 0.35 * Grain.soft(seed + 3, x / 23.0, 0, z / 23.0));
            double land = 64.0 + Math.min(1.0, in / 90.0) * (9.0 + hill) + 0.7 * Grain.soft(seed + 4, x / 9.0, 0, z / 9.0);
            return (int) Math.floor(in > 0 ? Math.max(63.3, land) : Math.max(38.0, 63.0 + in * 0.42 + 1.5 * Grain.soft(seed + 5, x / 14.0, 0, z / 14.0)));
        };
    }

    public static void main(String[] args) {
        List<String> wrong = Collections.synchronizedList(new ArrayList<>());
        double[] rises = {4.0, 10.0, 18.0, 28.0};
        // what every town has, on forty islands
        IntStream.range(0, 40).parallel().forEach(i -> {
            long seed = i * 131L + 5;
            TownPlan p = new TownPlan(seed, 0, 0, island(seed, rises[i % 4], 175 + i * 37 % 160));
            Set<String> has = p.lots.stream().map(l -> l.what).collect(Collectors.toSet());
            List<String> all = new ArrayList<>();
            Arrays.stream(House.Kind.values()).forEach(k -> all.add(k.name()));
            Arrays.stream(Works.values()).forEach(k -> all.add(k.name()));
            all.removeAll(has);
            all.removeIf(k -> rises[i % 4] > 20.0 && (k.equals("FIELD") || k.equals("FARM") || k.equals("WINDMILL") || k.equals("GARDEN")));
            if (!all.isEmpty()) {
                wrong.add("town " + seed + " on hills of " + rises[i % 4] + " has no " + all);
            }
            if (p.lots.stream().filter(l -> l.what.equals("TOWER")).count() != 5 || p.lots.stream().filter(l -> l.what.equals("WALL")).count() < 56) {
                wrong.add("town " + seed + ": its wall is open");
            }
            for (TownPlan.Lot a : p.lots) {
                for (TownPlan.Lot b : p.lots) {
                    if (a != b && !a.what.equals("TOWER") && !b.what.equals("TOWER") && !a.what.equals("GATE") && !b.what.equals("GATE") && a.x0 <= b.x1 && a.x1 >= b.x0 && a.z0 <= b.z1 && a.z1 >= b.z0) {
                        wrong.add("town " + seed + ": " + a.what + " and " + b.what + " stand in each other");
                    }
                }
            }
        });
        int towns = Integer.getInteger("towns", 6);
        IntStream.range(0, towns).parallel().forEach(i -> built(i * 977L + 21, rises[i % 4], 176 + i * 13, Weather.values()[i % 3], wrong));
        Collections.sort(wrong);
        wrong.stream().limit(40).forEach(w -> System.out.println("  " + w));
        Check.that(wrong.isEmpty(), wrong.size() + " things wrong with the towns");
        Check.done("TownPlanTests");
    }

    private static MadeLand land(TownPlan p, long seed, Weather sky, OldWorld.Land shape) {
        int x0 = Math.min(p.midX - 100, p.harbour == null ? 0 : p.harbour[0] - 70);
        int z0 = Math.min(p.midZ - 100, p.harbour == null ? 0 : p.harbour[1] - 70);
        int x1 = Math.max(p.midX + 100, p.harbour == null ? 0 : p.harbour[0] + 70);
        int z1 = Math.max(p.midZ + 100, p.harbour == null ? 0 : p.harbour[1] + 70);
        return new MadeLand(seed, x0, 34, z0, x1 - x0 + 1, 110, z1 - z0 + 1, 0, sky, 0.008, shape);
    }

    private static TownWork<String> work(MadeLand w, TownPlan p, TownWork.Old old) {
        Surroundings<String> about = new Surroundings<>(w, (x, y, z) -> false, (x, z, name) -> false, p.seed);
        for (int x = p.midX - 96; x < p.midX + 96; x += 2) {
            for (int z = p.midZ - 96; z < p.midZ + 96; z += 2) {
                if (!old.within(x, z)) {
                    about.look(x, z);
                }
            }
        }
        return new TownWork<>(w, p, old, about);
    }

    /** Every column of {@code w}, {@code over} times over the land in an order of its own. */
    private static void all(MadeLand w, TownWork<String> work, long order) {
        int n = w.nx * w.nz;
        long step = order == 0 ? 1 : 7919L;
        while (n % step == 0) {
            step += 2;
        }
        for (long k = 0; k < n; k++) {
            int at = (int) (k * step % n);
            work.column(w.x0 + at / w.nz, w.z0 + at % w.nz);
        }
    }

    private static void built(long seed, double rise, double shore, Weather sky, List<String> wrong) {
        String who = "town " + seed + " (hills " + rise + ", " + sky + "): ";
        OldWorld.Land shape = island(seed, rise, shore);
        TownPlan p = new TownPlan(seed, 0, 0, shape);
        MadeLand w = land(p, seed, sky, shape);
        all(w, work(w, p, TownWork.Old.NONE), 0);
        // no ground made in the sea but the quay's, no water in the town
        for (int x = w.x0; x < w.x0 + w.nx; x++) {
            for (int z = w.z0; z < w.z0 + w.nz; z++) {
                boolean sea = shape.height(x, z) <= 60;
                if (sea && p.what(x, z) == TownPlan.WILD && p.over(x, z).isEmpty() && (!w.at(x, 62, z).equals("minecraft:water") || !w.at(x, 63, z).equals(MadeLand.AIR))) {
                    wrong.add(who + "the sea at " + x + " " + z + " is " + w.at(x, 62, z));
                }
                byte what = p.what(x, z);
                if (what != TownPlan.WILD && what != TownPlan.BRIDGE && w.kind(w.at(x, p.level(x, z) - 1, z)) == Plot.AIR && p.over(x, z).isEmpty()) {
                    wrong.add(who + "nothing under the street at " + x + " " + z);
                }
            }
        }
        floats(w, p, who, wrong);
        walks(w, p, who, wrong);
        board(w, p, who, wrong);
        // the same, its columns come in another order: all that it is itself, plants and trees aside
        MadeLand v = land(p, seed, sky, shape);
        all(v, work(v, p, TownWork.Old.NONE), 1);
        int other = 0;
        String one = "";
        for (int x = w.x0; x < w.x0 + w.nx; x++) {
            for (int z = w.z0; z < w.z0 + w.nz; z++) {
                for (TownPlan.Lot l : p.over(x, z)) {
                    for (int y = l.y + l.of.y0; y < l.y + l.of.y0 + l.of.ny; y++) {
                        if (!w.at(x, y, z).equals(v.at(x, y, z)) && w.kind(w.at(x, y, z)) != Plot.SNOW && v.kind(v.at(x, y, z)) != Plot.SNOW) {
                            other++;
                            one = w.at(x, y, z) + " and " + v.at(x, y, z) + " at " + x + " " + y + " " + z + " in " + l.what;
                        }
                    }
                }
            }
        }
        if (other > 0) {
            wrong.add(who + other + " blocks come out otherwise in another order: " + one);
        }
        // where another town stood, nothing of it is left
        MadeLand o = land(p, seed, sky, shape);
        int r = 90;
        TownWork.Old old = new TownWork.Old() {
            @Override
            public boolean within(int x, int z) {
                return Math.abs(x - p.midX - 6) <= r && Math.abs(z - p.midZ + 4) <= r;
            }

            @Override
            public int lies(int x, int z) {
                return shape.height(x, z) - 1;
            }

            @Override
            public int low(int x, int z) {
                return 54;
            }
        };
        for (int x = p.midX - r + 6; x <= p.midX + r + 6; x++) {
            for (int z = p.midZ - r - 4; z <= p.midZ + r - 4; z++) {
                for (int y = 55; y < 90; y++) {
                    if (o.kind(o.at(x, y, z)) != Plot.TRUNK && o.kind(o.at(x, y, z)) != Plot.LEAVES) {
                        o.set(x, y, z, Grain.at(seed + 9, x / 3, y / 3, z / 3) < 0.5 ? "minecraft:purpur_block" : MadeLand.AIR);
                    }
                }
            }
        }
        all(o, work(o, p, old), 0);
        for (int k = 0; k < o.at.length; k++) {
            if (o.at[k].equals("minecraft:purpur_block")) {
                int x = o.x0 + k / o.ny / o.nz;
                wrong.add(who + "something of the old town is left at " + x + " " + (o.y0 + k % o.ny) + " " + (o.z0 + k / o.ny % o.nz));
                break;
            }
        }
        floats(o, p, who + "in the old one's place: ", wrong);
        walks(o, p, who + "in the old one's place: ", wrong);
        board(o, p, who + "in the old one's place: ", wrong);
    }

    /** Whatever of the town no block holds, one block to the next, down to the ground. */
    private static void floats(MadeLand w, TownPlan p, String who, List<String> wrong) {
        BitSet held = new BitSet(w.at.length);
        ArrayDeque<Integer> next = new ArrayDeque<>();
        for (int k = 0; k < w.at.length; k += w.ny) {
            held.set(k);
            next.add(k);
        }
        int[] ways = {1, -1, w.ny, -w.ny, w.ny * w.nz, -w.ny * w.nz};
        while (!next.isEmpty()) {
            int k = next.poll();
            for (int step : ways) {
                int to = k + step;
                if (to >= 0 && to < w.at.length && !held.get(to) && !w.at[to].equals(MadeLand.AIR)) {
                    held.set(to);
                    next.add(to);
                }
            }
        }
        int loose = 0;
        String one = "";
        for (int k = 0; k < w.at.length; k++) {
            if (!held.get(k) && !w.at[k].equals(MadeLand.AIR) && w.kind(w.at[k]) != Plot.LEAVES && w.kind(w.at[k]) != Plot.SNOW) { // cut leaves wither, and the snow on them goes with them
                loose++;
                int x = w.x0 + k / w.ny / w.nz;
                int z = w.z0 + k / w.ny % w.nz;
                one = w.at[k] + " at " + x + " " + (w.y0 + k % w.ny) + " " + z + " of " + p.over(x, z).stream().map(l -> l.what).toList();
            }
        }
        if (loose > 0) {
            wrong.add(who + loose + " blocks hang in the air: " + one);
        }
    }

    /** The quest board has its place on the square: on firm ground, nothing in it, nobody's door at it, the fountain before it, and room to read it. */
    private static void board(MadeLand w, TownPlan p, String who, List<String> wrong) {
        BoardSpot.Land land = new BoardSpot.Land() {
            private String at(int x, int y, int z) {
                String s = w.at(x, y, z);
                int end = s.indexOf('[');
                return end < 0 ? s : s.substring(0, end);
            }

            @Override
            public int top(int x, int z) {
                int y = w.y0 + w.ny - 1;
                while (y > w.y0 && (this.open(x, y, z) || w.kind(w.at(x, y, z)) == Plot.LEAVES)) {
                    y--;
                }
                return y + 1;
            }

            @Override
            public boolean open(int x, int y, int z) {
                String s = this.at(x, y, z);
                return s.equals(MadeLand.AIR) || s.endsWith("grass") || s.endsWith("fern") || s.endsWith("carpet") || s.equals("minecraft:snow")
                    || w.kind(w.at(x, y, z)) == Plot.PLANT;
            }

            @Override
            public boolean firm(int x, int y, int z) {
                String s = this.at(x, y, z);
                return !this.open(x, y, z) && w.kind(w.at(x, y, z)) != Plot.LEAVES && !s.matches(".*(water|stairs|slab|fence|wall|gate|pane|lantern|chain)$");
            }

            @Override
            public boolean door(int x, int y, int z) {
                return this.at(x, y, z).endsWith("_door");
            }
        };
        BoardSpot.Spot s = BoardSpot.on(land, p);
        if (s == null) {
            wrong.add(who + "no place for its quest board");
            return;
        }
        int away = Math.max(Math.abs(s.x() - p.midX), Math.abs(s.z() - p.midZ));
        if (!BoardSpot.stands(land, s) || away > 14) {
            wrong.add(who + "its quest board is " + away + " blocks from the fountain, " + s);
        }
        double before = Math.hypot(s.x() + BoardSpot.X[s.facing()] * 3 - p.midX, s.z() + BoardSpot.Z[s.facing()] * 3 - p.midZ);
        if (before >= Math.hypot(s.x() - p.midX, s.z() - p.midZ)) {
            wrong.add(who + "its quest board turns its back on the square, " + s);
        }
        if (!s.equals(BoardSpot.on(land, p))) {
            wrong.add(who + "its quest board has two places");
        }
    }

    /** From the square on foot: to the front of every house, to every chest, along the road to the quay and out to the end of the pier. */
    private static void walks(MadeLand w, TownPlan p, String who, List<String> wrong) {
        RuinTests.Cells cells = new RuinTests.Cells() {
            @Override
            public String get(int x, int y, int z) {
                String s = w.at(x, y, z);
                return s.equals(MadeLand.AIR) ? "#air" : s;
            }

            @Override
            public boolean in(int x, int y, int z) {
                return w.in(x, y, z);
            }
        };
        BitSet been = new BitSet(w.at.length);
        ArrayDeque<int[]> next = new ArrayDeque<>();
        int sx = p.midX + 8;
        int sz = p.midZ;
        next.add(new int[] {sx, p.level(sx, sz) + 1, sz});
        while (!next.isEmpty()) {
            int[] c = next.poll();
            for (int[] to : RuinTests.steps(cells, c)) {
                int k = to[1] - w.y0 + w.ny * (to[2] - w.z0 + w.nz * (to[0] - w.x0));
                if (!been.get(k) && !w.at(to[0], to[1], to[2]).equals("minecraft:water")) {
                    been.set(k);
                    next.add(to);
                }
            }
        }
        Set<String> said = new HashSet<>();
        for (TownPlan.Lot l : p.lots) {
            if (l.what.equals("WALL") || l.what.equals("LAMP")) {
                continue;
            }
            int[] at = l.what.equals("PIER") ? new int[] {l.x + OldWorld.turnX(l.turn, 0, 26), l.z + OldWorld.turnZ(l.turn, 0, 26)} : l.front(l.what.equals("LIGHTHOUSE") ? 0 : 2);
            if (l.what.equals("LIGHTHOUSE") || l.what.equals("GARDEN")) {
                continue;
            }
            boolean near = false;
            for (int dx = -2; dx <= 2; dx++) {
                for (int dz = -2; dz <= 2; dz++) {
                    for (int dy = -3; dy <= 3; dy++) {
                        int k = l.y + dy - w.y0 + w.ny * (at[1] + dz - w.z0 + w.nz * (at[0] + dx - w.x0));
                        near |= k >= 0 && been.get(k);
                    }
                }
            }
            if (!near && Boolean.getBoolean("towns.why")) {
                for (int dz = -9; dz <= 9; dz++) {
                    StringBuilder row = new StringBuilder("    ");
                    for (int dx = -9; dx <= 9; dx++) {
                        int x = l.x + dx;
                        int z = l.z + dz;
                        int y = w.ground(x, z, (h, q) -> w.kind(q) == Plot.LEAVES);
                        int k = y + 1 - w.y0 + w.ny * (z - w.z0 + w.nz * (x - w.x0));
                        row.append(String.format("%3d%s%s", y, been.get(k) || been.get(k + 1) ? "+" : " ", p.over(x, z).isEmpty() ? p.what(x, z) == TownPlan.WILD ? "  " : "= " : p.over(x, z).get(0).what.substring(0, 2)));
                    }
                    System.out.println(row);
                }
            }
            if (!near && said.add(l.what)) {
                wrong.add(who + "nobody gets to the " + l.what + " at " + l.x + " " + l.y + " " + l.z);
            }
        }
        int chests = 0;
        for (int k = 0; k < w.at.length; k++) {
            if (!w.at[k].startsWith("minecraft:chest")) {
                continue;
            }
            chests++;
            int x = w.x0 + k / w.ny / w.nz;
            int z = w.z0 + k / w.ny % w.nz;
            int y = w.y0 + k % w.ny;
            boolean near = false;
            for (int dx = -3; dx <= 3; dx++) {
                for (int dz = -3; dz <= 3; dz++) {
                    for (int dy = -2; dy <= 1; dy++) {
                        near |= w.in(x + dx, y + dy, z + dz) && been.get(k + dy + dz * w.ny + dx * w.ny * w.nz);
                    }
                }
            }
            if (!near) {
                wrong.add(who + "nobody gets to the chest at " + x + " " + y + " " + z + " in " + p.over(x, z).stream().map(l -> l.what + " " + l.x + " " + l.y + " " + l.z + " turned " + l.turn).toList());
            }
        }
        if (chests < 30) {
            wrong.add(who + "only " + chests + " chests");
        }
        folk(w, p, who, been, wrong);
    }

    /** Everybody the town needs lives in it, stands on something with room for a head, and is walked up to. */
    private static void folk(MadeLand w, TownPlan p, String who, BitSet been, List<String> wrong) {
        List<Folk.One> all = Folk.of(p, TownWork.Keep.NONE);
        java.util.Map<SeaTalk.Trade, Integer> many = new java.util.EnumMap<>(SeaTalk.Trade.class);
        for (Folk.One o : all) {
            many.merge(o.trade(), 1, Integer::sum);
            boolean room = w.kind(w.at(o.x(), o.y(), o.z())) != Plot.MADE && w.kind(w.at(o.x(), o.y() + 1, o.z())) != Plot.MADE || w.at(o.x(), o.y(), o.z()).endsWith("_carpet");
            int under = w.kind(w.at(o.x(), o.y() - 1, o.z()));
            if (!room || under != Plot.MADE && under != Plot.GROUND && under != Plot.WILD) {
                wrong.add(who + "no room for the " + o.trade() + " of the " + o.at() + " at " + o.x() + " " + o.y() + " " + o.z() + ": " + w.at(o.x(), o.y(), o.z()) + " on " + w.at(o.x(), o.y() - 1, o.z()));
            }
            boolean near = false;
            for (int k = 0; k < 9; k++) {
                int cell = o.y() - w.y0 + w.ny * (o.z() + k % 3 - 1 - w.z0 + w.nz * (o.x() + k / 3 - 1 - w.x0));
                near |= been.get(cell) || w.kind(w.at(o.x(), o.y(), o.z())) == Plot.SNOW && been.get(cell + 1); // a layer of snow is walked on
            }
            if (!near) {
                wrong.add(who + "nobody gets to the " + o.trade() + " of the " + o.at() + " at " + o.x() + " " + o.y() + " " + o.z());
            }
        }
        for (SeaTalk.Trade t : new SeaTalk.Trade[] {SeaTalk.Trade.MAYOR, SeaTalk.Trade.NOBLE, SeaTalk.Trade.INNKEEPER, SeaTalk.Trade.COOK, SeaTalk.Trade.DOCTOR, SeaTalk.Trade.DEALER, SeaTalk.Trade.JEWELER}) {
            if (many.getOrDefault(t, 0) != 1) {
                wrong.add(who + many.getOrDefault(t, 0) + " of the trade " + t);
            }
        }
        if (many.getOrDefault(SeaTalk.Trade.MERCHANT, 0) != 2 || all.size() < 14 || all.size() > 30) {
            wrong.add(who + many.getOrDefault(SeaTalk.Trade.MERCHANT, 0) + " merchants, " + all.size() + " people");
        }
        if (p.harbour != null && (many.getOrDefault(SeaTalk.Trade.SHIPWRIGHT, 0) != 1 || many.getOrDefault(SeaTalk.Trade.DOCKHAND, 0) == 0)) {
            wrong.add(who + "nobody at the harbour's work: " + many);
        }
        if (all.stream().filter(Folk.One::within).count() < 6) {
            wrong.add(who + "only " + all.stream().filter(Folk.One::within).count() + " of them within their houses: " + all.stream().filter(o -> !o.within()).map(o -> o.trade() + " " + o.at()).toList());
        }
    }
}
