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

import com.hexhaki.piece.ruin.Carving;
import com.hexhaki.piece.ruin.OldWorld;
import com.hexhaki.piece.ruin.Plot;
import com.hexhaki.piece.ruin.Weather;
import com.hexhaki.piece.wayside.Placing;
import com.hexhaki.piece.wayside.Wayside;
import com.hexhaki.piece.wayside.Waysides;
import com.hexhaki.piece.world.IslandField;
import com.hexhaki.piece.world.VillageGround;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.IntStream;

/** The tiny things by the way: what they are of, that they hold together, where they lie, what is buried near them, and that nobody's work is touched. */
public final class WaysideTests {
    public static void main(String[] args) throws Exception {
        RuinTests.blocks();
        made();
        lie();
        papers();
        set();
        woods();
        Check.done("WaysideTests");
    }

    // ------------------------------------------------------------------------------------------------------------------ what they are of
    private static boolean full(String s) {
        String n = s.replaceAll("\\[.*", "");
        return !s.isEmpty() && !n.matches(".*(_slab|_stairs|_fence|_wall|_trapdoor|_button|carpet|candle|_pane|chain|_bars|_banner|potted_.*|flower_pot|cauldron|ladder|lantern|_rod|_plate|cobweb|scaffolding|campfire|cake|grass|fern|bush|petals|poppy"
            + "|daisy|cornflower|dandelion|allium|bluet|leaves|water)");
    }

    private static long at(int x, int y, int z) {
        return ((x + 512L) * 1024L + y + 512L) * 1024L + z + 512L;
    }

    /** What of {@code c} nothing holds: a lamp without a hook, a flower on nothing, a block that hangs in the air. */
    private static List<String> loose(Carving c, boolean sand) {
        List<String> out = new ArrayList<>();
        Set<Long> held = new HashSet<>();
        java.util.ArrayDeque<int[]> next = new java.util.ArrayDeque<>();
        for (int x = c.x0; x < c.x0 + c.nx; x++) {
            for (int y = c.y0; y < c.y0 + c.ny; y++) {
                for (int z = c.z0; z < c.z0 + c.nz; z++) {
                    String s = c.block(x, y, z);
                    if (s.isEmpty() || s.startsWith("#")) {
                        continue;
                    }
                    String n = s.substring(10).replaceAll("\\[.*", "");
                    String under = c.block(x, y - 1, z);
                    boolean on = y == 0 && (under.isEmpty() || full(under)) || y < 0;
                    if (y <= 0) {
                        next.add(new int[] {x, y, z});
                        held.add(at(x, y, z));
                    }
                    if (n.matches(".*(carpet|candle|potted_.*|flower_pot|_plate|cake|grass|fern|dead_bush|petals|poppy|daisy|cornflower|dandelion|allium|bluet)") || n.endsWith("_banner") && !n.contains("wall") || s.contains("face=floor") || n.equals("lantern") && s.contains("hanging=false")) {
                        boolean soft = n.endsWith("carpet") || n.contains("pot");
                        if (!on && !full(under) && !(soft && !under.isEmpty()) && !((n.equals("lantern") || n.endsWith("banner")) && !under.isEmpty()) && !(under.contains("_slab[type=top") || under.contains("half=top"))) {
                            out.add(n + " at " + x + " " + y + " " + z + " on " + (under.isEmpty() ? "nothing" : under));
                        }
                    }
                    int k = s.contains("facing=north") ? 0 : s.contains("facing=east") ? 1 : s.contains("facing=south") ? 2 : 3;
                    if (s.contains("face=wall") || n.endsWith("_wall_banner") || n.equals("ladder")) {
                        String back = c.block(x + (k == 1 ? -1 : k == 3 ? 1 : 0), y, z + (k == 0 ? 1 : k == 2 ? -1 : 0));
                        if (!full(back)) {
                            out.add(n + " at " + x + " " + y + " " + z + " against " + (back.isEmpty() ? "nothing" : back));
                        }
                    }
                    if (n.equals("lantern") && s.contains("hanging=true") && c.block(x, y + 1, z).isEmpty()) {
                        out.add("a lantern on no hook at " + x + " " + y + " " + z);
                    }
                    if (sand && n.matches("grass|fern|poppy|oxeye_daisy|cornflower|dandelion|allium|azure_bluet|pink_petals")) {
                        out.add(n + " in the sand");
                    }
                }
            }
        }
        while (!next.isEmpty()) {
            int[] p = next.poll();
            for (int i = 0; i < 27; i++) {
                int x = p[0] + i % 3 - 1;
                int y = p[1] + i / 9 - 1;
                int z = p[2] + i / 3 % 3 - 1;
                // corner to corner nothing is held, edge to edge it looks so
                if (Math.abs(i % 3 - 1) + Math.abs(i / 9 - 1) + Math.abs(i / 3 % 3 - 1) < 3 && !c.block(x, y, z).isEmpty() && held.add(at(x, y, z))) {
                    next.add(new int[] {x, y, z});
                }
            }
        }
        for (int x = c.x0; x < c.x0 + c.nx; x++) {
            for (int y = 1; y < c.y0 + c.ny; y++) {
                for (int z = c.z0; z < c.z0 + c.nz; z++) {
                    if (!c.block(x, y, z).isEmpty() && !held.contains(at(x, y, z))) {
                        out.add(c.block(x, y, z) + " in the air at " + x + " " + y + " " + z);
                    }
                }
            }
        }
        return out;
    }

    static void made() {
        Set<String> labels = new HashSet<>();
        for (Wayside w : Wayside.values()) {
            Check.that(labels.add(w.label) && w.label.startsWith("the ") && w.label.length() < 48, w + " is named so that it can be asked for");
            Set<String> alike = new HashSet<>();
            for (long seed = 1; seed <= 40; seed++) {
                Carving c = w.carve(seed * 7919L);
                String who = w + " " + seed + ": ";
                Check.that(c.x0 >= -Wayside.WIDE && c.z0 >= -Wayside.WIDE && c.x0 + c.nx - 1 <= Wayside.WIDE && c.z0 + c.nz - 1 <= Wayside.WIDE && c.y0 >= -Wayside.DEEP && c.y0 + c.ny - 1 <= Wayside.TALL, who + "tiny");
                int stores = 0;
                StringBuilder all = new StringBuilder();
                for (int x = c.x0; x < c.x0 + c.nx; x++) {
                    for (int y = c.y0; y < c.y0 + c.ny; y++) {
                        for (int z = c.z0; z < c.z0 + c.nz; z++) {
                            String s = c.block(x, y, z);
                            all.append(s).append(',');
                            stores += s.startsWith("minecraft:barrel") || s.startsWith("minecraft:chest") ? 1 : 0;
                            if (!s.isEmpty() && !s.startsWith("#")) {
                                String wrong = RuinTests.wrong(s);
                                Check.that(wrong == null, who + s + ": " + wrong);
                                for (Weather sky : Weather.values()) {
                                    String here = sky.of(s);
                                    Check.that(here.isEmpty() || RuinTests.wrong(here) == null, who + here + " in " + sky);
                                }
                            }
                        }
                    }
                }
                Check.that(w.stores == stores > 0, who + "it has stores, or has not");
                List<String> loose = loose(c, w.beach);
                Check.that(loose.isEmpty(), who + loose);
                alike.add(all.toString());
            }
            Check.that(alike.size() > 1 || w == Wayside.PET, w + ": not all of them alike, " + alike.size());
        }
        Check.that(EnumSet.allOf(Wayside.class).stream().filter(w -> w.stores).count() >= 8, "enough of them keep something");
    }

    // ------------------------------------------------------------------------------------------------------------------ where they lie
    private static OldWorld.Land land(long world) {
        double a = world * 1.7;
        return (x, z) -> 69 + (int) Math.round(3.0 * Math.sin(x * 0.021 + a) * Math.cos(z * 0.017 - a) + Math.sin(x * 0.05 + z * 0.04));
    }

    static void lie() {
        int[] n = new int[5];
        Set<Wayside> kinds = EnumSet.noneOf(Wayside.class);
        long[] time = new long[1];
        IntStream.range(0, 4 * 49).parallel().forEach(cell -> {
            long world = 1 + cell / 49;
            long seed = world * 104729L;
            int i = cell % 49 / 7 - 3;
            int j = cell % 7 - 3;
            double[] held = IslandField.held(i, j, seed);
            if (held == null) {
                return;
            }
            double[] is = {held[0], held[1], held[2], held[3], held[4], held[5], i, j};
            // a beach lies low: the made-up land comes down to the sea with the island's own field
            OldWorld.Land hills = land(world);
            OldWorld.Land land = (x, z) -> {
                double f = IslandField.field(x, z, seed);
                return f < IslandField.COAST ? 58 : (int) Math.min(hills.height(x, z), 64 + Math.max(0.0, f - IslandField.COAST - 0.08) * 26.0);
            };
            List<int[]> taken = List.of(new int[] {(int) is[0] - 30, (int) is[1] - 30, (int) is[0] + 30, (int) is[1] + 30});
            long t = System.nanoTime();
            List<Waysides.Spot> all = Waysides.plan(is, seed, land, taken);
            t = System.nanoTime() - t;
            int[] village = VillageGround.chosen(is[0], is[1], seed);
            synchronized (n) {
                time[0] += t;
                n[0]++;
                n[1] += all.size();
                int chests = 0;
                int papers = 0;
                for (int k = 0; k < all.size(); k++) {
                    Waysides.Spot s = all.get(k);
                    String who = "world " + world + ", island " + i + " " + j + ", " + s.what + ": ";
                    kinds.add(s.what);
                    Check.that(s.state == Waysides.WAITS && s.y > 63, who + "dry, and not there yet");
                    Check.that(village == null || Math.hypot(village[0] * 16.0 + 8.0 - s.x, village[1] * 16.0 + 8.0 - s.z) >= 130.0, who + "off the town");
                    int[] f0 = taken.get(0);
                    double off = Math.min(off(f0, s.x, s.z) - Wayside.WIDE * 1.42, s.paces > 0 ? off(f0, s.chestX(), s.chestZ()) - 1.0 : 1000.0);
                    Check.that(off - Placing.ASIDE * 1.13 >= Carving.YARD, who + "off the ground a find works round itself, wherever it is set: " + off);
                    double f = IslandField.field(s.x, s.z, seed);
                    Check.that(s.what.beach ? f > IslandField.COAST && f < IslandField.COAST + 0.2 : f > IslandField.COAST + 0.2, who + "by the sea or inland as it should be, " + f);
                    for (int o = 0; o < k; o++) {
                        Check.that(all.get(o).what != s.what && Math.hypot(all.get(o).x - s.x, all.get(o).z - s.z) >= Waysides.APART, who + "once, and well away from the others");
                    }
                    if (s.paces > 0) {
                        chests++;
                        Check.that(s.paces >= Waysides.PACES_LEAST && s.paces <= Waysides.PACES_MOST && Math.abs(s.chestX() - s.x) + Math.abs(s.chestZ() - s.z) == s.paces, who + "so many paces off");
                        Check.that(IslandField.field(s.chestX(), s.chestZ(), seed) > IslandField.COAST, who + "its chest on dry land");
                        int me = k;
                        Check.that(all.stream().filter(o -> o.knows == me).count() == 1, who + "one paper speaks of it");
                    }
                    if (s.knows >= 0) {
                        papers++;
                        Waysides.Spot of = all.get(s.knows);
                        double d = Math.hypot(of.x - s.x, of.z - s.z);
                        Check.that(s.what.stores && of.paces > 0 && s.paces == 0 && d <= Waysides.KNOWN_MOST && d >= Waysides.KNOWN_LEAST, who + "its paper speaks of something not far off");
                    }
                }
                n[2] += chests;
                n[3] += chests > 0 ? 1 : 0;
                Check.that(chests == papers && chests <= 3, "as many papers as chests");
                Check.that(Waysides.text(Waysides.read(Waysides.text(all))).equals(Waysides.text(all)) && Waysides.read(Waysides.text(all)).size() == all.size(), "kept and read again as they were");
                Check.that(Waysides.text(Waysides.plan(is, seed, land, taken)).equals(Waysides.text(all)), "the same island, the same things");
            }
        });
        System.out.println("  " + n[0] + " islands: " + n[1] + " things by the way, " + n[2] + " chests on " + n[3] + " islands, " + kinds.size() + " kinds, " + time[0] / 1000000 / Math.max(1, n[0]) + " ms an island");
        Check.that(kinds.size() == Wayside.values().length, "every kind is somewhere");
        Check.that(n[1] >= n[0] * 4 && n[1] <= n[0] * 13 && n[3] > n[0] * 0.6, "a handful on an island, and mostly something buried");
    }

    private static double off(int[] land, double x, double z) {
        return Math.hypot(Math.max(0.0, Math.max(land[0] - x, x - land[2])), Math.max(0.0, Math.max(land[1] - z, z - land[3])));
    }

    // ------------------------------------------------------------------------------------------------------------------ what the papers say
    static void papers() {
        Set<String> said = new HashSet<>();
        for (Wayside w : Wayside.values()) {
            for (int way = 0; way < 4; way++) {
                for (int paces = Waysides.PACES_LEAST; paces <= Waysides.PACES_MOST; paces++) {
                    Waysides.Spot s = Waysides.read(w.name() + " " + (paces * 131L << 7) + " 100 70 -40 1 1 " + way + " " + paces + " 1 -1").get(0);
                    List<String> lines = Waysides.paper(s);
                    said.add(lines.get(2));
                    Check.that(lines.size() == 3 && lines.stream().allMatch(l -> l.length() < 62 && !l.contains("\"") && !l.contains("\\")), "a paper anybody can read: " + lines);
                    Check.that(lines.get(0).contains(w.label), "it names the thing");
                    Check.that(way != 0 || s.chestZ() == -40 - paces && s.chestX() == 100 && lines.get(1).contains("north"), "north is north");
                    Check.that(way != 1 || s.chestX() == 100 + paces && lines.get(1).contains("sunrise"), "the sun rises in the east");
                    Check.that(way != 2 || s.chestZ() == -40 + paces && lines.get(1).contains("south"), "south is south");
                    Check.that(way != 3 || s.chestX() == 100 - paces && lines.get(1).contains("sunset"), "and sets in the west");
                }
            }
        }
        Check.that(said.size() >= 5, "not everybody writes the same");
    }

    // ------------------------------------------------------------------------------------------------------------------ set on the land
    static void set() {
        int stood = 0;
        int asked = 0;
        for (Wayside w : Wayside.values()) {
            for (int k = 0; k < 9; k++) {
                Weather sky = Weather.values()[k % 3];
                long seed = 31L * k + w.ordinal();
                OldWorld.Land hills = (x, z) -> 70 + (int) Math.round(1.6 * Math.sin(x * 0.09 + seed) * Math.cos(z * 0.08));
                MadeLand land = new MadeLand(seed, -40, 50, -40, 81, 50, 81, 0, sky, 0.0, hills);
                Waysides.Spot s = Waysides.read(w.name() + " " + seed * 977L + " 0 70 0 " + k % 4 + " 0 " + k % 4 + " 9 0 -1").get(0);
                String[] was = land.at.clone();
                MadeLand before = new MadeLand(seed, -40, 50, -40, 81, 50, 81, 0, sky, 0.0, hills);
                Placing<String> work = new Placing<>(land, s);
                int level = work.level();
                asked++;
                Check.that(java.util.Arrays.equals(was, land.at), "looking changes nothing");
                if (level == Placing.REFUSED) {
                    continue;
                }
                stood++;
                List<int[]> stores = work.build(level);
                Check.that(w.stores == !stores.isEmpty(), w + ": its stores are told of");
                for (int[] c : stores) {
                    Check.that(land.at(c[0], c[1], c[2]).startsWith("minecraft:barrel"), w + ": a barrel where it is told of");
                }
                int grave = Placing.grave(land, s.chestX(), s.chestZ());
                Check.that(grave != Placing.REFUSED, w + " " + sky + ": a chest finds its ground");
                Placing.bury(land, s.chestX(), grave, s.chestZ(), k);
                Check.that(land.at(s.chestX(), grave, s.chestZ()).startsWith("minecraft:chest[") && land.ground(s.chestX(), s.chestZ()) == grave + Waysides.SPADES && land.kind(land.at(s.chestX(), grave + 1, s.chestZ())) == Plot.GROUND, "two spades of earth over it");
                int changed = 0;
                int beyond = 0;
                for (int i = 0; i < was.length; i++) {
                    changed += was[i].equals(land.at[i]) ? 0 : 1;
                }
                Check.that(changed > 5 && changed < 700, w + ": it changes no more than itself, " + changed);
                for (int x = -40; x <= 40; x++) {
                    for (int z = -40; z <= 40; z++) {
                        boolean near = Math.max(Math.abs(x), Math.abs(z)) <= Wayside.WIDE || Math.max(Math.abs(x - s.chestX()), Math.abs(z - s.chestZ())) <= 1;
                        for (int y = 50; y < 100 && !near; y++) {
                            beyond += land.at(x, y, z).equals(before.at(x, y, z)) ? 0 : 1;
                        }
                    }
                }
                Check.that(beyond == 0, w + ": nothing beyond it, " + beyond);
            }
            // somebody's fence, a tree, water: it goes elsewhere
            for (String theirs : new String[] {"minecraft:oak_planks", "minecraft:oak_log[axis=y]", "minecraft:water[level=0]"}) {
                MadeLand land = new MadeLand(5, -40, 50, -40, 81, 50, 81, 0, Weather.GREEN, 0.0, (x, z) -> 70);
                Waysides.Spot s = Waysides.read(w.name() + " 977 0 71 0 0 0 0 0 0 -1").get(0);
                int g = land.ground(0, 0);
                for (int x = -1; x <= 1; x++) {
                    for (int z = -1; z <= 1; z++) {
                        land.set(theirs.contains("planks") ? x + 9 : x, g + 1, z, theirs);
                    }
                }
                int level = new Placing<>(land, s).level();
                if (theirs.contains("planks")) {
                    Check.that(level == Placing.REFUSED, w + ": never near what a hand has made");
                } else {
                    Check.that(level != Placing.REFUSED && Math.hypot(s.x, s.z) >= 4.0, w + ": a few steps off " + theirs);
                    String[] was = land.at.clone();
                    new Placing<>(land, s).build(level);
                    for (int i = 0; i < was.length; i++) {
                        Check.that(!was[i].equals(theirs) || land.at[i].equals(theirs), w + ": " + theirs + " stays");
                    }
                }
            }
        }
        System.out.println("  " + stood + " of " + asked + " stood on rolling land");
        Check.that(stood > asked * 0.9, "nearly all find their ground");
    }

    /** Among trees: a few steps aside there is room for most of them, no tree is felled, and the chest goes with its thing. */
    static void woods() {
        double[] dense = {0.004, 0.009, 0.016};
        for (int d = 0; d < dense.length; d++) {
            int stood = 0;
            int asked = 0;
            int moved = 0;
            int graves = 0;
            for (int k = 0; k < 44; k++) {
                Wayside w = Wayside.values()[k % Wayside.values().length];
                if (w.beach) {
                    continue;
                }
                long seed = 71L * k + d;
                MadeLand land = new MadeLand(seed, -40, 50, -40, 81, 60, 81, 0, Weather.GREEN, dense[d], (x, z) -> 70 + (int) Math.round(1.6 * Math.sin(x * 0.09 + seed) * Math.cos(z * 0.08)));
                Waysides.Spot s = Waysides.read(w.name() + " " + seed * 977L + " 0 70 0 " + k % 4 + " 0 " + k % 4 + " 9 0 -1").get(0);
                long trees = java.util.Arrays.stream(land.at).filter(b -> b.contains("_log") || b.contains("_leaves")).count();
                Placing<String> work = new Placing<>(land, s);
                int level = work.level();
                asked++;
                Check.that(Math.abs(s.x) <= Placing.ASIDE && Math.abs(s.z) <= Placing.ASIDE && (level != Placing.REFUSED || s.x == 0 && s.z == 0), "a few steps aside at most");
                if (level == Placing.REFUSED) {
                    continue;
                }
                stood++;
                moved += s.x != 0 || s.z != 0 ? 1 : 0;
                graves += Placing.grave(land, s.chestX(), s.chestZ()) != Placing.REFUSED ? 1 : 0;
                MadeLand alone = new MadeLand(seed, -40, 50, -40, 81, 60, 81, 0, Weather.GREEN, 0.0, (x, z) -> 70);
                Waysides.Spot same = Waysides.read(Waysides.text(List.of(s))).get(0);
                new Placing<>(alone, same).build(71);
                long own = java.util.Arrays.stream(alone.at).filter(b -> b.contains("_log") || b.contains("_leaves")).count();
                work.build(level);
                Check.that(java.util.Arrays.stream(land.at).filter(b -> b.contains("_log") || b.contains("_leaves")).count() == trees + own, w + ": no tree is felled for it");
            }
            System.out.println("  woods of " + dense[d] + ": " + stood + " of " + asked + " stood, " + moved + " of them a few steps aside, " + graves + " with ground for a chest");
            Check.that(stood >= asked * (d == 0 ? 0.9 : d == 1 ? 0.7 : 0.4), "most find room among the trees");
        }
    }

    private WaysideTests() {
    }
}
